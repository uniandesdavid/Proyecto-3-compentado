package torneos;

// Normalizer: convierte texto Unicode a una forma normalizada; se usa para quitar tildes ("fútbol" -> "futbol").
import java.text.Normalizer;
// LocalDate: fecha sin hora; LocalDateTime: fecha con hora (para los partidos).
import java.time.LocalDate;
import java.time.LocalDateTime;
// Colecciones de Java: listas, arreglos, mapas y conjuntos.
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Equipo permanente del club.
import equipos.Equipo;
// Excepciones propias del proyecto (chequeadas).
import excepciones.BonoNoDisponibleException;
import excepciones.CuposAgotadosException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EstadoTorneoException;
import excepciones.InscripcionTorneoException;
import excepciones.ValorInvalidoException;
// Registro de jugadores del club (con su nivel y su ELO por deporte).
import jugadores.CentralJugadores;
import jugadores.Jugador;
import jugadores.JugadorIndividual;
// Partidos: Partido es la base; PartidoInterno = entre equipos del club; PartidoTorneo = dentro de un torneo; Partidos = registro central.
import partidos.Partido;
import partidos.PartidoInterno;
import partidos.PartidoTorneo;
import partidos.Partidos;
// Premios.
import premios.BonoDescuento;
import premios.Premio;
// Tipos de usuario.
import usuarios.Empleado;
import usuarios.Socio;
import usuarios.Usuario;

/**
 * Central de torneos: crea los torneos, inscribe participantes, registra
 * partidos y posiciones, los finaliza y lleva el registro de los bonos de descuento ganados.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b> que actúa como <b>fachada / coordinador</b>
 * del paquete de torneos. La interfaz gráfica y los controladores le piden todo a
 * ella en vez de manipular los {@link Torneo} directamente. Colabora con
 * {@link CentralJugadores} (niveles y ELO) y {@link Partidos} (partidos internos
 * para el ranking de equipos), que recibe en el constructor (<b>asociación</b>).
 * <p>
 * Reglas de negocio principales:
 * <ul>
 * <li>el 20 % de los cupos (redondeado hacia arriba) son preferenciales;</li>
 * <li>un cupo preferencial es para los mejores: los N mejores por ELO (individuales;
 * en parejas, los dos deben estar en ese grupo) o los N equipos con más puntos
 * en partidos internos (3 por victoria, 1 por empate);</li>
 * <li>un empleado no puede inscribirse si tiene turno el día del torneo;</li>
 * <li>el nivel de un socio sale de su ficha de jugador; los demás lo declaran;</li>
 * <li>un equipo debe tener el mínimo de jugadores del deporte y todos deben ser socios jugadores de ese equipo.</li>
 * </ul>
 * <p>
 * Conceptos de POO: trabaja con la clase abstracta {@link Torneo} y con
 * {@link ParticipanteTorneo} sin saber la subclase concreta (<b>polimorfismo</b>);
 * usa <i>pattern matching</i> con {@code instanceof} para las reglas que dependen del tipo real.
 */
public class CentralTorneos {

	/** Estados válidos de un torneo. List.of crea una lista inmutable (no se puede modificar). */
	private static final List<String> ESTADOS = List.of("Inscripciones abiertas", "En curso", "Finalizado");
	/** Niveles de juego válidos para torneos individuales. */
	private static final List<String> NIVELES = List.of("Principiante", "Intermedio", "Avanzado");

	/** Torneos registrados; clave = id del torneo. LinkedHashMap conserva el orden de creación. */
	private LinkedHashMap<String, Torneo> torneos;
	/** Bonos de descuento ganados en torneos recreativos y que se pueden usar en tienda/cafetería. */
	private List<BonoDescuento> bonos;
	/** Fracción de los cupos que se reserva como preferencial (0.20 = 20 %). */
	private float porcentajePreferencial = 0.20f;
	/** Contador compartido para generar ids (de torneos, participantes y partidos). */
	private int contador;
	/** Registro de jugadores del club, para consultar niveles y ELO. */
	private CentralJugadores jugadores;
	/** Registro de partidos del club, para el ranking de equipos y el mínimo de jugadores. */
	private Partidos partidos;

	/**
	 * Crea la central de torneos vacía.
	 *
	 * @param jugadores registro de jugadores del club
	 * @param partidos registro de partidos del club
	 */
	public CentralTorneos(CentralJugadores jugadores, Partidos partidos) {
		this.torneos = new LinkedHashMap<>();
		this.bonos = new ArrayList<>();
		// Se guardan referencias a los otros registros del club (no copias).
		this.jugadores = jugadores;
		this.partidos = partidos;
	}

	/**
	 * Crea un torneo competitivo o recreativo y lo registra.
	 *
	 * @param tipo "competitivo" o "recreativo"
	 * @param nombre nombre del torneo
	 * @param deporte deporte
	 * @param participante "individual" o "equipo"
	 * @param modalidad "sencillos" o "dobles" (individuales); vacía o null para equipos
	 * @param categoriaONivel categoría (equipos) o nivel (individuales)
	 * @param cupos cupos totales
	 * @param valor tarifa (competitivo) o porcentaje del bono (recreativo)
	 * @param fecha fecha del torneo
	 * @return el torneo creado
	 * @throws ValorInvalidoException si algún dato no es válido
	 */
	public Torneo crearTorneo(String tipo, String nombre, String deporte, String participante, String modalidad,
			String categoriaONivel, int cupos, float valor, LocalDate fecha) throws ValorInvalidoException {
		// Nombre y fecha son obligatorios; isBlank() detecta texto vacío o solo espacios.
		if (nombre == null || nombre.isBlank() || fecha == null) {
			throw new ValorInvalidoException("El torneo debe tener nombre y fecha");
		}
		// El resto de validaciones está en un método aparte para que este se lea mejor.
		validarDatosTorneo(tipo, deporte, participante, modalidad, categoriaONivel, cupos, valor);
		String idTorneo = "T-" + generarId();
		// Math.ceil redondea hacia arriba (20 % de 7 = 1.4 -> 2); el cast (int) convierte el double resultante a entero.
		int cuposPreferenciales = (int) Math.ceil(porcentajePreferencial * cupos);
		boolean deEquipo = participante.equalsIgnoreCase("equipo");
		// Según el tipo de participante, el dato recibido es la categoría o el nivel; el otro queda vacío.
		String categoria = deEquipo ? categoriaONivel : "";
		String nivel = deEquipo ? "" : categoriaONivel;
		// Se normalizan a minúsculas; trim() quita espacios al principio y al final.
		String tipoParticipante = participante.toLowerCase();
		String modalidadTorneo = modalidad == null ? "" : modalidad.trim().toLowerCase();
		// Ternario que elige qué subclase crear; la variable es del tipo abstracto Torneo (polimorfismo).
		Torneo torneo = tipo.equalsIgnoreCase("competitivo")
				? new TorneoCompetitivo(idTorneo, nombre, deporte, tipoParticipante, modalidadTorneo, categoria, nivel, cupos,
						cuposPreferenciales, fecha, valor)
				: new TorneoRecreativo(idTorneo, nombre, deporte, tipoParticipante, modalidadTorneo, categoria, nivel, cupos,
						cuposPreferenciales, fecha, valor);
		torneos.put(idTorneo, torneo);
		return torneo;
	}

	/**
	 * Valida los datos de un torneo nuevo.
	 *
	 * @param tipo "competitivo" o "recreativo"
	 * @param deporte deporte
	 * @param participante "individual" o "equipo"
	 * @param modalidad modalidad
	 * @param categoriaONivel categoría o nivel
	 * @param cupos cupos totales
	 * @param valor tarifa o porcentaje del bono
	 * @throws ValorInvalidoException con el primer problema encontrado
	 */
	private void validarDatosTorneo(String tipo, String deporte, String participante, String modalidad, String categoriaONivel,
			int cupos, float valor) throws ValorInvalidoException {
		// Debe haber al menos un cupo.
		if (cupos <= 0) {
			throw new ValorInvalidoException("Los cupos deben ser mayores que cero");
		}
		// Solo hay dos tipos de torneo.
		if (tipo == null || (!tipo.equalsIgnoreCase("competitivo") && !tipo.equalsIgnoreCase("recreativo"))) {
			throw new ValorInvalidoException("El tipo debe ser competitivo o recreativo");
		}
		// Solo hay dos tipos de participante.
		if (participante == null || (!participante.equalsIgnoreCase("individual") && !participante.equalsIgnoreCase("equipo"))) {
			throw new ValorInvalidoException("El participante debe ser individual o equipo");
		}
		if (deporte == null || deporte.isBlank()) {
			throw new ValorInvalidoException("El torneo debe tener deporte");
		}
		if (categoriaONivel == null || categoriaONivel.isBlank()) {
			throw new ValorInvalidoException("Debe indicar la categoría o el nivel del torneo");
		}
		// Un competitivo debe cobrar algo.
		if (tipo.equalsIgnoreCase("competitivo") && valor <= 0) {
			throw new ValorInvalidoException("Un torneo competitivo debe tener tarifa");
		}
		// En un recreativo "valor" es el porcentaje del bono: debe estar entre 1 y 100.
		if (tipo.equalsIgnoreCase("recreativo") && (valor <= 0 || valor > 100)) {
			throw new ValorInvalidoException("Un torneo recreativo debe tener un porcentaje de bono entre 1 y 100, sin tarifa");
		}
		String modo = modalidad == null ? "" : modalidad.trim();
		if (participante.equalsIgnoreCase("equipo")) {
			// Los equipos no juegan dobles.
			if (modo.equalsIgnoreCase("dobles")) {
				throw new ValorInvalidoException("Un torneo de equipos no puede ser de dobles");
			}
			// Si el dato coincide con un nivel (p. ej. "Avanzado"), es un error: los equipos usan categoría.
			for (String nivel : NIVELES) {
				if (nivel.equalsIgnoreCase(categoriaONivel.trim())) {
					throw new ValorInvalidoException("Un torneo de equipos lleva categoría, no nivel");
				}
			}
		} else if (!modo.equalsIgnoreCase("sencillos") && !modo.equalsIgnoreCase("dobles")) {
			// Los individuales deben indicar sencillos o dobles.
			throw new ValorInvalidoException("La modalidad debe ser sencillos o dobles");
		}
	}

	/**
	 * Busca un torneo por id.
	 *
	 * @param idTorneo id del torneo
	 * @return el torneo
	 * @throws ElementoNoEncontradoException si no existe
	 */
	public Torneo getTorneo(String idTorneo) throws ElementoNoEncontradoException {
		// Map.get devuelve null si la clave no existe.
		Torneo torneo = torneos.get(idTorneo);
		if (torneo == null) {
			throw new ElementoNoEncontradoException("No existe el torneo " + idTorneo);
		}
		return torneo;
	}

	/**
	 * Devuelve todos los torneos.
	 *
	 * @return copia de la lista de torneos
	 */
	public List<Torneo> getTorneos() {
		return new ArrayList<>(torneos.values());
	}

	/**
	 * Filtra los torneos por deporte y por estado. Un filtro vacío o null no filtra.
	 *
	 * @param deporte deporte buscado, o null/vacío para todos
	 * @param estado estado buscado, o null/vacío para todos
	 * @return torneos que cumplen ambos filtros
	 * @throws ValorInvalidoException si el estado no es uno de los válidos
	 */
	public List<Torneo> consultarTorneos(String deporte, String estado) throws ValorInvalidoException {
		// null se cambia por "" para tratarlo igual que "sin filtro".
		String filtroDeporte = deporte == null ? "" : deporte.trim();
		String filtroEstado = estado == null ? "" : estado.trim();
		// Stream: noneMatch devuelve true si NINGÚN elemento cumple la lambda; es decir, el estado no está en la lista.
		if (!filtroEstado.isEmpty() && ESTADOS.stream().noneMatch(e -> e.equalsIgnoreCase(filtroEstado))) {
			throw new ValorInvalidoException("El estado " + filtroEstado + " no existe");
		}
		List<Torneo> resultado = new ArrayList<>();
		for (Torneo torneo : torneos.values()) {
			// Cada filtro se cumple si está vacío o si coincide.
			if ((filtroDeporte.isEmpty() || torneo.getDeporte().equalsIgnoreCase(filtroDeporte))
					&& (filtroEstado.isEmpty() || torneo.getEstado().equalsIgnoreCase(filtroEstado))) {
				resultado.add(torneo);
			}
		}
		return resultado;
	}

	/**
	 * Inscribe a una persona en un torneo individual de sencillos.
	 *
	 * @param idTorneo id del torneo
	 * @param usuario usuario que se inscribe
	 * @param nivelDeclarado nivel que declara (solo se usa si no es socio)
	 * @return la inscripción creada
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si las inscripciones no están abiertas
	 * @throws InscripcionTorneoException si es empleado con turno ese día, si no juega ese deporte o si el torneo no admite individuales / el nivel no corresponde
	 * @throws ElementoDuplicadoException si ya está inscrito
	 * @throws CuposAgotadosException si no quedan cupos
	 * @throws ValorInvalidoException si no es socio y no declaró nivel
	 */
	public InscripcionTorneo inscribirIndividual(String idTorneo, Usuario usuario, String nivelDeclarado)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException,
			CuposAgotadosException, ValorInvalidoException {
		Torneo torneo = getTorneo(idTorneo);
		torneo.verificarEstado("Inscripciones abiertas");
		// Pattern matching + "&&": un empleado con turno el día del torneo no puede participar.
		if (usuario instanceof Empleado empleado && tieneTurno(empleado, torneo.getFecha())) {
			throw new InscripcionTorneoException(usuario.getUsername() + " tiene turno el " + torneo.getFecha());
		}
		String nivel = nivelDe(usuario, torneo, nivelDeclarado);
		// Se crea el participante con un id nuevo; "usuario instanceof Empleado" da directamente el boolean esEmpleado.
		ParticipanteIndividual participante = new ParticipanteIndividual("P-" + generarId(), usuario.getUsername(), nivel,
				usuario instanceof Empleado);
		// Reglas del torneo (tipo, nivel, duplicados, cupos).
		torneo.verificarInscripcion(participante);
		// Decide si ocupa cupo preferencial o regular.
		String tipoCupo = tipoCupo(torneo, participante);
		// calcularTarifa es polimórfico: depende de si el torneo es competitivo o recreativo.
		float tarifa = torneo.calcularTarifa(usuario);
		return torneo.inscribir(participante, tipoCupo, tarifa);
	}

	/**
	 * Inscribe a una pareja en un torneo de dobles. Los dos deben tener el mismo nivel.
	 *
	 * @param idTorneo id del torneo
	 * @param usuario1 primer integrante
	 * @param usuario2 segundo integrante
	 * @param nivelDeclarado nivel declarado (para quienes no son socios)
	 * @return la inscripción creada
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si las inscripciones no están abiertas
	 * @throws InscripcionTorneoException si algún empleado tiene turno, si los niveles difieren o si el torneo no es de dobles
	 * @throws ElementoDuplicadoException si alguno ya está inscrito
	 * @throws CuposAgotadosException si no quedan cupos
	 * @throws ValorInvalidoException si falta el nivel declarado
	 */
	public InscripcionTorneo inscribirPareja(String idTorneo, Usuario usuario1, Usuario usuario2, String nivelDeclarado)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException,
			CuposAgotadosException, ValorInvalidoException {
		Torneo torneo = getTorneo(idTorneo);
		torneo.verificarEstado("Inscripciones abiertas");
		// Se crea un arreglo temporal con los dos usuarios para revisar a ambos con el mismo ciclo.
		for (Usuario integrante : new Usuario[] { usuario1, usuario2 }) {
			if (integrante instanceof Empleado empleado && tieneTurno(empleado, torneo.getFecha())) {
				throw new InscripcionTorneoException(integrante.getUsername() + " tiene turno el " + torneo.getFecha());
			}
		}
		// Nivel de cada integrante.
		String nivel1 = nivelDe(usuario1, torneo, nivelDeclarado);
		String nivel2 = nivelDe(usuario2, torneo, nivelDeclarado);
		// Regla: la pareja debe ser del mismo nivel.
		if (!nivel1.equalsIgnoreCase(nivel2)) {
			throw new InscripcionTorneoException("Los integrantes de la pareja tienen niveles distintos");
		}
		ParejaTorneo pareja = new ParejaTorneo("P-" + generarId(), usuario1.getUsername(), usuario2.getUsername(), nivel1);
		torneo.verificarInscripcion(pareja);
		String tipoCupo = tipoCupo(torneo, pareja);
		// La tarifa se calcula con el primer integrante.
		float tarifa = torneo.calcularTarifa(usuario1);
		return torneo.inscribir(pareja, tipoCupo, tarifa);
	}

	/**
	 * Inscribe un equipo del club en un torneo de equipos.
	 *
	 * @param idTorneo id del torneo
	 * @param equipoClub equipo del club
	 * @param integrantes usuarios que jugarán el torneo
	 * @return la inscripción creada
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si las inscripciones no están abiertas
	 * @throws InscripcionTorneoException si el equipo o sus integrantes no cumplen las reglas
	 * @throws ElementoDuplicadoException si el equipo o algún integrante ya está inscrito
	 * @throws CuposAgotadosException si no quedan cupos
	 */
	public InscripcionTorneo inscribirEquipo(String idTorneo, Equipo equipoClub, Usuario[] integrantes)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException,
			CuposAgotadosException {
		Torneo torneo = getTorneo(idTorneo);
		torneo.verificarEstado("Inscripciones abiertas");
		// Reglas propias de equipos (deporte, categoría, mínimo de jugadores, que sean socios del equipo).
		verificarEquipoClub(torneo, equipoClub, integrantes);
		EquipoTorneo equipo = new EquipoTorneo("P-" + generarId(), equipoClub);
		// Se agregan los usernames de los integrantes al participante.
		for (Usuario integrante : integrantes) {
			equipo.agregarIntegrante(integrante.getUsername());
		}
		torneo.verificarInscripcion(equipo);
		String tipoCupo = tipoCupo(torneo, equipo);
		// La tarifa se calcula con el primer integrante (integrantes[0]).
		float tarifa = torneo.calcularTarifa(integrantes[0]);
		return torneo.inscribir(equipo, tipoCupo, tarifa);
	}

	/**
	 * Decide qué tipo de cupo ocupa un participante:
	 * preferencial si es elegible y quedan; si no, regular; si ya no hay
	 * regulares pero sí preferenciales, se le da uno preferencial.
	 *
	 * @param torneo torneo
	 * @param participante participante que se inscribe
	 * @return "preferencial" o "regular"
	 * @throws CuposAgotadosException si no queda ningún cupo
	 */
	private String tipoCupo(Torneo torneo, ParticipanteTorneo participante) throws CuposAgotadosException {
		boolean elegible = esElegiblePreferencial(torneo, participante);
		// 1) Elegible y con preferenciales libres.
		if (elegible && torneo.getPreferencialesLibres() > 0) {
			return "preferencial";
		}
		// 2) Si no, un cupo regular.
		if (torneo.getRegularesLibres() > 0) {
			return "regular";
		}
		// 3) Si los regulares se acabaron, se usa un preferencial que haya quedado libre.
		if (torneo.getPreferencialesLibres() > 0) {
			return "preferencial";
		}
		throw new CuposAgotadosException("No quedan cupos en el torneo " + torneo.getIdTorneo());
	}

	/**
	 * Retira a un usuario de un torneo.
	 *
	 * @param idTorneo id del torneo
	 * @param username usuario que se retira
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si las inscripciones ya no están abiertas
	 * @throws InscripcionTorneoException si el usuario no estaba inscrito
	 */
	public void retirar(String idTorneo, String username)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException {
		// Delegación: la central busca el torneo y él hace el trabajo.
		getTorneo(idTorneo).retirar(username);
	}

	/**
	 * Inicia un torneo (cierra inscripciones).
	 *
	 * @param idTorneo id del torneo
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si no estaba con inscripciones abiertas
	 * @throws InscripcionTorneoException si hay menos de 2 inscritos
	 */
	public void iniciarTorneo(String idTorneo) throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException {
		getTorneo(idTorneo).iniciar();
	}

	/**
	 * Finaliza un torneo y guarda en la central los bonos de descuento que se
	 * pueden usar después en la tienda o la cafetería.
	 *
	 * @param idTorneo id del torneo
	 * @return premios entregados
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si no está en curso o faltan las posiciones
	 */
	public List<Premio> finalizarTorneo(String idTorneo) throws ElementoNoEncontradoException, EstadoTorneoException {
		Torneo torneo = getTorneo(idTorneo);
		// finalizar() crea los premios según el tipo de torneo (polimorfismo).
		List<Premio> premios = torneo.finalizar();
		// Se puede leer "posiciones" (protected) porque esta clase está en el mismo paquete que Torneo.
		ParticipanteTorneo ganador = torneo.posiciones.get(0);
		for (Premio premio : premios) {
			// Solo interesan los bonos (los premios en efectivo no se guardan aquí).
			if (premio instanceof BonoDescuento bono) {
				// Jugadores (fichas) del beneficiario del bono.
				List<Jugador> deUsuario = jugadores.getJugadoresDeUsuario(bono.getBeneficiario());
				boolean guarda;
				if (!deUsuario.isEmpty()) {
					// Si tiene ficha de jugador, se guarda el bono solo si ese usuario es socio o empleado.
					guarda = puedeGuardarBonos(deUsuario.get(0).getUsuario());
				} else {
					// Sin ficha: solo se guarda si el ganador es un empleado individual.
					guarda = ganador instanceof ParticipanteIndividual individual && individual.getEsEmpleado();
				}
				if (guarda) {
					bonos.add(bono);
				}
			}
		}
		return premios;
	}

	/**
	 * Registra un partido (enfrentamiento entre dos participantes) con su marcador.
	 *
	 * @param idTorneo id del torneo
	 * @param idParticipante1 id del primer participante
	 * @param idParticipante2 id del segundo participante
	 * @param fecha fecha y hora del partido
	 * @param puntuacion1 puntos del primero
	 * @param puntuacion2 puntos del segundo
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException si el torneo no está en curso
	 * @throws InscripcionTorneoException si algún participante no está inscrito
	 * @throws ValorInvalidoException si los participantes son el mismo o hay puntuaciones negativas
	 */
	public void registrarPartido(String idTorneo, String idParticipante1, String idParticipante2, LocalDateTime fecha,
			int puntuacion1, int puntuacion2)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ValorInvalidoException {
		Torneo torneo = getTorneo(idTorneo);
		torneo.verificarEstado("En curso");
		// Busca a los dos participantes entre los inscritos (null si no están).
		ParticipanteTorneo participante1 = torneo.getParticipante(idParticipante1);
		ParticipanteTorneo participante2 = torneo.getParticipante(idParticipante2);
		if (participante1 == null || participante2 == null) {
			throw new InscripcionTorneoException("Los dos participantes deben estar inscritos en el torneo " + idTorneo);
		}
		// Un participante no juega contra sí mismo y no hay marcadores negativos.
		if (idParticipante1.equals(idParticipante2) || puntuacion1 < 0 || puntuacion2 < 0) {
			throw new ValorInvalidoException("El partido debe tener dos participantes distintos y puntuaciones no negativas");
		}
		// El partido se clasifica por categoría (equipos) o nivel (individuales); son atributos protected accesibles en el paquete.
		String categoria = torneo.tipoParticipante.equalsIgnoreCase("equipo") ? torneo.categoria : torneo.nivel;
		PartidoTorneo partido = new PartidoTorneo("PT-" + generarId(), idTorneo, participante1, participante2, fecha,
				torneo.getDeporte(), categoria);
		partido.registrarMarcador(puntuacion1, puntuacion2);
		torneo.registrarPartido(partido);
	}

	/**
	 * Registra la tabla de posiciones final de un torneo.
	 *
	 * @param idTorneo id del torneo
	 * @param idsParticipantes ids de los participantes en orden (el primero es el campeón)
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws ValorInvalidoException si hay ids repetidos o no están todos los inscritos
	 * @throws InscripcionTorneoException si algún id no está inscrito
	 * @throws EstadoTorneoException si el torneo no está en curso
	 */
	public void registrarPosiciones(String idTorneo, String[] idsParticipantes) throws ElementoNoEncontradoException,
			ValorInvalidoException, InscripcionTorneoException, EstadoTorneoException {
		Torneo torneo = getTorneo(idTorneo);
		// Truco para detectar repetidos: un HashSet elimina duplicados; si queda más pequeño que el arreglo, había repetidos.
		if (new HashSet<>(Arrays.asList(idsParticipantes)).size() != idsParticipantes.length) {
			throw new ValorInvalidoException("Dos participantes no pueden tener la misma posición");
		}
		// Convierte cada id en el objeto participante.
		List<ParticipanteTorneo> lista = new ArrayList<>();
		for (String id : idsParticipantes) {
			ParticipanteTorneo participante = torneo.getParticipante(id);
			if (participante == null) {
				throw new InscripcionTorneoException("El participante " + id + " no está inscrito en el torneo " + idTorneo);
			}
			lista.add(participante);
		}
		torneo.registrarPosiciones(lista);
	}

	/**
	 * Bonos que tiene un usuario (usados o no).
	 *
	 * @param username usuario
	 * @return sus bonos
	 */
	public List<BonoDescuento> getBonos(String username) {
		List<BonoDescuento> resultado = new ArrayList<>();
		for (BonoDescuento bono : bonos) {
			if (bono.getBeneficiario().equals(username)) {
				resultado.add(bono);
			}
		}
		return resultado;
	}

	/**
	 * Busca un bono y comprueba que se pueda usar. No lo marca como usado: eso
	 * lo hace quien llama (con {@code bono.usar()}) cuando la venta se completa.
	 *
	 * @param idBono id del bono
	 * @param username usuario que quiere usarlo
	 * @return el bono, listo para aplicarse
	 * @throws BonoNoDisponibleException si no existe, no es de ese usuario o ya fue usado
	 */
	public BonoDescuento usarBono(String idBono, String username) throws BonoNoDisponibleException {
		for (BonoDescuento bono : bonos) {
			if (bono.getIdPremio().equals(idBono)) {
				// Regla: solo el beneficiario puede usar su bono.
				if (!bono.getBeneficiario().equals(username)) {
					throw new BonoNoDisponibleException("El bono " + idBono + " no es de " + username);
				}
				// Regla: un bono se usa una sola vez.
				if (!bono.estaDisponible()) {
					throw new BonoNoDisponibleException("El bono " + idBono + " ya fue usado");
				}
				return bono;
			}
		}
		throw new BonoNoDisponibleException("No existe el bono " + idBono);
	}

	/**
	 * Decide si un participante merece cupo preferencial (está entre los N mejores, con N = cupos preferenciales).
	 * Equipos: los N con más puntos en partidos internos de su deporte y categoría.
	 * Individuales: alguno de los N mejores ELO del deporte y nivel. Parejas: los dos deben estar entre esos N.
	 *
	 * @param torneo torneo
	 * @param participante participante a evaluar
	 * @return true si es elegible
	 */
	private Boolean esElegiblePreferencial(Torneo torneo, ParticipanteTorneo participante) {
		int n = torneo.cuposPreferenciales;
		// Si el torneo no tiene cupos preferenciales, nadie es elegible.
		if (n <= 0) {
			return false;
		}
		if (participante instanceof EquipoTorneo equipo) {
			// Puntos de cada equipo (id -> puntos) hasta la fecha del torneo.
			HashMap<String, Integer> puntos = calcularPuntosInternos(torneo.getDeporte(), torneo.categoria, torneo.getFecha());
			// Se pasan las entradas del mapa a una lista para poder ordenarlas.
			List<Map.Entry<String, Integer>> orden = new ArrayList<>(puntos.entrySet());
			// sort con un comparador lambda: "b - a" ordena de mayor a menor puntaje.
			orden.sort((a, b) -> b.getValue() - a.getValue());
			// Revisa los N primeros (o menos, si hay menos equipos): Math.min evita salirse de la lista.
			for (int i = 0; i < Math.min(n, orden.size()); i++) {
				if (orden.get(i).getKey().equals(equipo.getEquipoClub().getIdEquipo())) {
					return true;
				}
			}
			return false;
		}
		// Conjunto con los usernames de los N mejores por ELO; un Set permite buscar rápido con contains.
		Set<String> mejores = new HashSet<>();
		for (JugadorIndividual jugador : getMejoresElo(torneo.getDeporte(), torneo.nivel, n)) {
			mejores.add(jugador.getUsuario().getUsername());
		}
		// Pareja: ambos deben estar entre los mejores.
		if (participante instanceof ParejaTorneo) {
			for (String username : participante.getUsernames()) {
				if (!mejores.contains(username)) {
					return false;
				}
			}
			return true;
		}
		// Individual: basta con que esté entre los mejores.
		for (String username : participante.getUsernames()) {
			if (mejores.contains(username)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Devuelve los N jugadores individuales con mayor ELO en un deporte y nivel.
	 *
	 * @param disciplina deporte
	 * @param nivel nivel
	 * @param n cuántos devolver como máximo
	 * @return los mejores, de mayor a menor ELO
	 */
	private List<JugadorIndividual> getMejoresElo(String disciplina, String nivel, int n) {
		List<JugadorIndividual> lista = new ArrayList<>();
		for (Jugador jugador : jugadores.getJugadores()) {
			// Pattern matching: solo jugadores individuales de ese deporte y nivel.
			if (jugador instanceof JugadorIndividual individual && individual.getDisciplina().equalsIgnoreCase(disciplina)
					&& individual.getNivel().equalsIgnoreCase(nivel)) {
				lista.add(individual);
			}
		}
		// Float.compare(b, a) ordena de mayor a menor ELO (compare devuelve negativo, 0 o positivo).
		lista.sort((a, b) -> Float.compare(b.getElo(), a.getElo()));
		// subList(0, k) es una "vista" de los primeros k elementos; se copia en un ArrayList nuevo e independiente.
		return new ArrayList<>(lista.subList(0, Math.min(n, lista.size())));
	}

	/**
	 * Calcula la tabla de puntos de los equipos según los partidos internos cerrados
	 * de un deporte y categoría, hasta una fecha. Victoria = 3, empate = 1, derrota = 0.
	 *
	 * @param deporte deporte
	 * @param categoria categoría
	 * @param fin última fecha a considerar
	 * @return mapa id de equipo -> puntos
	 */
	private HashMap<String, Integer> calcularPuntosInternos(String deporte, String categoria, LocalDate fin) {
		HashMap<String, Integer> puntos = new HashMap<>();
		// LocalDate.MIN es la fecha más antigua posible: así se toman todos los partidos hasta "fin".
		for (Partido partido : partidos.getPartidosEntre(LocalDate.MIN, fin)) {
			// Solo partidos internos, ya cerrados (con marcador), del mismo deporte y categoría.
			if (partido instanceof PartidoInterno interno && interno.getCerrado() && interno.getDeporte().equalsIgnoreCase(deporte)
					&& interno.getCategoria().equalsIgnoreCase(categoria)) {
				int p1 = interno.getPuntuacionEquipo1();
				int p2 = interno.getPuntuacionEquipo2();
				String id1 = interno.getEquipo1().getIdEquipo();
				String id2 = interno.getEquipo2().getIdEquipo();
				// Ternario anidado: gana -> 3, empata -> 1, pierde -> 0; merge con Integer::sum acumula los puntos de cada equipo.
				puntos.merge(id1, p1 > p2 ? 3 : p1 == p2 ? 1 : 0, Integer::sum);
				puntos.merge(id2, p2 > p1 ? 3 : p1 == p2 ? 1 : 0, Integer::sum);
			}
		}
		return puntos;
	}

	/**
	 * Determina el nivel con el que se inscribe un usuario: el de su ficha de
	 * jugador si es socio, o el que declare si no lo es.
	 *
	 * @param usuario usuario
	 * @param torneo torneo (para saber el deporte)
	 * @param nivelDeclarado nivel declarado por quien no es socio
	 * @return el nivel
	 * @throws InscripcionTorneoException si es socio pero no es jugador de ese deporte
	 * @throws ValorInvalidoException si no es socio y no declaró nivel
	 */
	private String nivelDe(Usuario usuario, Torneo torneo, String nivelDeclarado)
			throws InscripcionTorneoException, ValorInvalidoException {
		if (usuario instanceof Socio) {
			// El nivel de un socio no se declara: sale de su ficha de jugador en ese deporte.
			JugadorIndividual jugador = jugadores.getJugadorIndividual(usuario.getUsername(), torneo.getDeporte());
			if (jugador == null) {
				throw new InscripcionTorneoException(usuario.getUsername() + " no es jugador de " + torneo.getDeporte());
			}
			return jugador.getNivel();
		}
		// Los no socios (p. ej. empleados) deben declarar su nivel.
		if (nivelDeclarado == null || nivelDeclarado.isBlank()) {
			throw new ValorInvalidoException("Debe declarar su nivel");
		}
		return nivelDeclarado.trim();
	}

	/**
	 * Revisa las reglas para inscribir un equipo del club.
	 *
	 * @param torneo torneo
	 * @param equipoClub equipo del club
	 * @param integrantes usuarios que jugarán
	 * @throws InscripcionTorneoException si el torneo no es de equipos, el equipo no es del deporte/categoría,
	 *         faltan integrantes, o alguno no es socio o no juega en ese equipo
	 */
	private void verificarEquipoClub(Torneo torneo, Equipo equipoClub, Usuario[] integrantes) throws InscripcionTorneoException {
		if (!torneo.tipoParticipante.equalsIgnoreCase("equipo")) {
			throw new InscripcionTorneoException("El torneo " + torneo.getIdTorneo() + " no es de equipos");
		}
		// El equipo debe ser del mismo deporte y categoría que el torneo.
		if (!equipoClub.getDeporte().equalsIgnoreCase(torneo.getDeporte())
				|| !equipoClub.getCategoria().equalsIgnoreCase(torneo.categoria)) {
			throw new InscripcionTorneoException("El equipo " + equipoClub.getNombre() + " no es del deporte o la categoría del torneo");
		}
		// Normalizer.normalize con Form.NFD separa la letra de su tilde ("ú" -> "u" + tilde); replaceAll("\\p{M}", "") borra las marcas (tildes).
		String deporteSinTildes = Normalizer.normalize(torneo.getDeporte(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		// Stream: convierte cada Usuario en su username (map con referencia a método) y lo junta en un String[] (toArray con String[]::new).
		String[] usernames = Arrays.stream(integrantes).map(Usuario::getUsername).toArray(String[]::new);
		// Regla: mínimo de jugadores por deporte (fútbol 7, baloncesto 5, voleibol 6).
		if (!partidos.verificarMinimoJugadores(deporteSinTildes, usernames)) {
			throw new InscripcionTorneoException("El equipo " + equipoClub.getNombre() + " no tiene el mínimo de integrantes para "
					+ torneo.getDeporte() + " (fútbol 7, baloncesto 5, voleibol 6)");
		}
		// Ids de los jugadores que pertenecen al equipo del club, como lista para usar contains.
		List<String> idsEquipo = Arrays.asList(equipoClub.getJugadoresIds());
		for (Usuario integrante : integrantes) {
			// Regla: todos los integrantes deben ser socios.
			if (!integrante.getTipo().equals("Socio")) {
				throw new InscripcionTorneoException(integrante.getUsername() + " no es socio del club");
			}
			// Regla: cada integrante debe tener una ficha de jugador que esté en ese equipo.
			boolean juega = false;
			for (Jugador jugador : jugadores.getJugadoresDeUsuario(integrante.getUsername())) {
				if (idsEquipo.contains(jugador.getIdJugador())) {
					juega = true;
				}
			}
			if (!juega) {
				throw new InscripcionTorneoException(integrante.getUsername() + " no es jugador de " + equipoClub.getNombre());
			}
		}
	}

	/**
	 * Indica si un empleado trabaja en alguna hora de una fecha.
	 *
	 * @param empleado empleado
	 * @param fecha fecha a revisar
	 * @return true si tiene al menos una hora de turno ese día
	 */
	private Boolean tieneTurno(Empleado empleado, LocalDate fecha) {
		// getTurno(fecha) devuelve un arreglo de 24 Boolean, uno por hora del día (true = trabaja).
		for (Boolean hora : empleado.getTurno(fecha)) {
			// Boolean.TRUE.equals(hora) es seguro aunque "hora" sea null (no lanza NullPointerException).
			if (Boolean.TRUE.equals(hora)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Indica si un usuario puede conservar bonos de descuento (socios y empleados).
	 *
	 * @param usuario usuario
	 * @return true si es socio o empleado
	 */
	private Boolean puedeGuardarBonos(Usuario usuario) {
		return usuario instanceof Socio || usuario instanceof Empleado;
	}

	/**
	 * Genera el siguiente número de id como texto.
	 *
	 * @return el número siguiente
	 */
	private String generarId() {
		// String.valueOf convierte el entero a texto; ++contador incrementa antes de usarlo.
		return String.valueOf(++contador);
	}

	/**
	 * Agrega un torneo ya existente (lo usa la persistencia al cargar).
	 *
	 * @param torneo torneo guardado
	 */
	public void agregarTorneo(Torneo torneo) {
		torneos.put(torneo.getIdTorneo(), torneo);
	}

	/**
	 * Agrega un bono ya existente (lo usa la persistencia al cargar).
	 *
	 * @param bono bono guardado
	 */
	public void agregarBono(BonoDescuento bono) {
		bonos.add(bono);
	}

	/**
	 * Devuelve todos los bonos registrados.
	 *
	 * @return copia de la lista de bonos
	 */
	public List<BonoDescuento> getBonos() {
		return new ArrayList<>(bonos);
	}

	/**
	 * Devuelve el valor actual del contador de ids (para guardarlo).
	 *
	 * @return el contador
	 */
	public int getContador() {
		return contador;
	}

	/**
	 * Restaura el contador de ids (al cargar), para no repetir ids ya usados.
	 *
	 * @param contador valor guardado
	 */
	public void setContador(int contador) {
		this.contador = contador;
	}
}

package torneos;

// LocalDate (API java.time): fecha sin hora; LocalDate.now() da la fecha de hoy.
import java.time.LocalDate;
// ArrayList y List: listas de Java.
import java.util.ArrayList;
import java.util.List;

// Excepciones propias del proyecto (chequeadas): cada una describe un motivo de rechazo distinto.
import excepciones.CuposAgotadosException;
import excepciones.ElementoDuplicadoException;
import excepciones.EstadoTorneoException;
import excepciones.InscripcionTorneoException;
import excepciones.ValorInvalidoException;
// Partido jugado dentro de un torneo.
import partidos.PartidoTorneo;
// Premios: BonoDescuento y PremioEfectivo son subclases de Premio.
import premios.BonoDescuento;
import premios.Premio;
import premios.PremioEfectivo;
import usuarios.Usuario;

/**
 * Un torneo del club: sus datos (deporte, nivel o categoría, cupos, fecha), su
 * estado, sus inscripciones, los partidos jugados, la tabla de posiciones y los premios.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. Contiene las reglas que valen
 * para cualquier torneo:
 * <ul>
 * <li>ciclo de vida: "Inscripciones abiertas" → "En curso" → "Finalizado";</li>
 * <li>torneos de equipo solo aceptan equipos; los de dobles solo parejas; los de sencillos solo individuales;</li>
 * <li>el nivel del participante debe coincidir con el del torneo;</li>
 * <li>nadie puede estar inscrito dos veces, ni el mismo equipo del club;</li>
 * <li>se necesitan al menos 2 inscritos para iniciar;</li>
 * <li>los cupos se dividen en preferenciales y regulares.</li>
 * </ul>
 * <p>
 * Concepto de POO: <b>clase abstracta</b> con <b>métodos abstractos</b>
 * ({@link #asignarPremios()} y {@link #calcularTarifa(Usuario)}): cada tipo de
 * torneo los implementa a su manera. Las subclases son {@link TorneoCompetitivo}
 * (cobra tarifa, premio en efectivo) y {@link TorneoRecreativo} (gratis, bonos de
 * descuento). Es un ejemplo del patrón "método plantilla": {@link #finalizar()}
 * está escrito aquí y llama a {@code asignarPremios()}, cuya versión depende de la
 * subclase (<b>polimorfismo</b>).
 * <p>
 * La usan {@link CentralTorneos} (que la crea y coordina), la persistencia, los
 * reportes y la interfaz gráfica.
 */
public abstract class Torneo {

	/** Identificador del torneo (p. ej. "T-3"). */
	protected String idTorneo;
	/** Nombre del torneo. */
	protected String nombre;
	/** Deporte que se juega. */
	protected String deporte;
	/** Tipo de participante admitido: "individual" o "equipo" (en minúsculas). */
	protected String tipoParticipante;
	/** Modalidad para torneos individuales: "sencillos" o "dobles"; vacía para equipos. */
	protected String modalidad;
	/** Categoría del torneo (solo torneos de equipos); vacía en los individuales. */
	protected String categoria;
	/** Nivel del torneo (solo torneos individuales): "Principiante", "Intermedio" o "Avanzado"; vacío en los de equipos. */
	protected String nivel;
	/** Número total de cupos. */
	protected int cupos;
	/** Cuántos de esos cupos están reservados como preferenciales. */
	protected int cuposPreferenciales;
	/** Fecha en que se juega el torneo. */
	protected LocalDate fecha;
	/** Estado actual: "Inscripciones abiertas", "En curso" o "Finalizado". */
	protected String estado;
	/** Tabla de posiciones final: el índice 0 es el primer puesto. */
	protected List<ParticipanteTorneo> posiciones;
	/** Premios entregados al finalizar. */
	protected List<Premio> premios;
	/** Inscripciones (cupos ocupados). */
	protected List<InscripcionTorneo> inscripciones;
	/** Partidos jugados en el torneo. */
	protected List<PartidoTorneo> partidos;

	/**
	 * Constructor común que usan las subclases con {@code super(...)}. El torneo
	 * empieza con inscripciones abiertas y sin inscritos, partidos, posiciones ni premios.
	 *
	 * @param idTorneo identificador
	 * @param nombre nombre
	 * @param deporte deporte
	 * @param tipoParticipante "individual" o "equipo"
	 * @param modalidad "sencillos", "dobles" o null/vacío
	 * @param categoria categoría (equipos) o null/vacío
	 * @param nivel nivel (individuales) o null/vacío
	 * @param cupos cupos totales
	 * @param cuposPreferenciales cupos preferenciales
	 * @param fecha fecha del torneo
	 */
	protected Torneo(String idTorneo, String nombre, String deporte, String tipoParticipante, String modalidad, String categoria,
			String nivel, int cupos, int cuposPreferenciales, LocalDate fecha) {
		this.idTorneo = idTorneo;
		this.nombre = nombre;
		this.deporte = deporte;
		this.tipoParticipante = tipoParticipante;
		// Ternarios: si llega null se guarda "" (texto vacío), así luego se puede llamar equalsIgnoreCase/isEmpty sin NullPointerException.
		this.modalidad = modalidad == null ? "" : modalidad;
		this.categoria = categoria == null ? "" : categoria;
		this.nivel = nivel == null ? "" : nivel;
		this.cupos = cupos;
		this.cuposPreferenciales = cuposPreferenciales;
		this.fecha = fecha;
		// Todo torneo nace con las inscripciones abiertas.
		this.estado = "Inscripciones abiertas";
		// Listas vacías listas para usarse.
		this.posiciones = new ArrayList<>();
		this.premios = new ArrayList<>();
		this.inscripciones = new ArrayList<>();
		this.partidos = new ArrayList<>();
	}

	/**
	 * Devuelve el identificador.
	 *
	 * @return el id del torneo
	 */
	public String getIdTorneo() {
		return idTorneo;
	}

	/**
	 * Devuelve el nombre.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Devuelve el deporte.
	 *
	 * @return el deporte
	 */
	public String getDeporte() {
		return deporte;
	}

	/**
	 * Devuelve la fecha del torneo.
	 *
	 * @return la fecha
	 */
	public LocalDate getFecha() {
		return fecha;
	}

	/**
	 * Devuelve el estado actual.
	 *
	 * @return el estado
	 */
	public String getEstado() {
		return estado;
	}

	/**
	 * Cupos que quedan libres en total.
	 *
	 * @return cupos totales − inscripciones
	 */
	public int getCuposDisponibles() {
		// size() da cuántos elementos tiene la lista (cupos ocupados).
		return cupos - inscripciones.size();
	}

	/**
	 * Cupos preferenciales que quedan libres.
	 *
	 * @return preferenciales − preferenciales ocupados (nunca negativo)
	 */
	public int getPreferencialesLibres() {
		// Cuenta las inscripciones que ocupan un cupo preferencial.
		int ocupados = 0;
		for (InscripcionTorneo inscripcion : inscripciones) {
			if (inscripcion.esPreferencial()) {
				ocupados++;
			}
		}
		// Math.max(0, x) evita devolver un número negativo.
		return Math.max(0, cuposPreferenciales - ocupados);
	}

	/**
	 * Cupos regulares que quedan libres.
	 *
	 * @return (cupos − preferenciales) − regulares ocupados (nunca negativo)
	 */
	public int getRegularesLibres() {
		// Cuenta las inscripciones que NO son preferenciales ("!" niega la condición).
		int ocupados = 0;
		for (InscripcionTorneo inscripcion : inscripciones) {
			if (!inscripcion.esPreferencial()) {
				ocupados++;
			}
		}
		// Los cupos regulares son los totales menos los reservados como preferenciales.
		return Math.max(0, (cupos - cuposPreferenciales) - ocupados);
	}

	/**
	 * Comprueba que el torneo esté en el estado esperado antes de una operación.
	 *
	 * @param esperado estado requerido
	 * @throws EstadoTorneoException si el estado actual es otro
	 */
	public void verificarEstado(String esperado) throws EstadoTorneoException {
		// equalsIgnoreCase compara textos sin distinguir mayúsculas/minúsculas.
		if (!estado.equalsIgnoreCase(esperado)) {
			throw new EstadoTorneoException("El torneo está " + estado);
		}
	}

	/**
	 * Revisa todas las reglas para aceptar a un participante (sin inscribirlo todavía):
	 * tipo de participante compatible, nivel, duplicados y cupos.
	 *
	 * @param participante participante que quiere inscribirse
	 * @throws InscripcionTorneoException si el tipo o el nivel no corresponden al torneo
	 * @throws ElementoDuplicadoException si alguno de sus integrantes, o el equipo, ya está inscrito
	 * @throws CuposAgotadosException si no quedan cupos
	 */
	public void verificarInscripcion(ParticipanteTorneo participante)
			throws InscripcionTorneoException, ElementoDuplicadoException, CuposAgotadosException {
		// Variables auxiliares para no repetir las comparaciones.
		boolean deEquipo = tipoParticipante.equalsIgnoreCase("equipo");
		boolean dobles = modalidad.equalsIgnoreCase("dobles");
		// instanceof (sin variable) solo pregunta el tipo: un individual no entra a torneos de equipo ni de dobles.
		if (participante instanceof ParticipanteIndividual && (deEquipo || dobles)) {
			throw new InscripcionTorneoException("El torneo " + idTorneo + " no admite inscripciones individuales");
		}
		// Una pareja solo entra a torneos de dobles.
		if (participante instanceof ParejaTorneo && !dobles) {
			throw new InscripcionTorneoException("El torneo " + idTorneo + " no es de dobles");
		}
		// Un equipo solo entra a torneos de equipos.
		if (participante instanceof EquipoTorneo && !deEquipo) {
			throw new InscripcionTorneoException("El torneo " + idTorneo + " no es de equipos");
		}
		// Nivel del participante (los equipos no tienen nivel, se quedan en null).
		String nivelParticipante = null;
		// Pattern matching: si es individual, se obtiene ya convertido en "individual" para leer su nivel.
		if (participante instanceof ParticipanteIndividual individual) {
			nivelParticipante = individual.getNivel();
		} else if (participante instanceof ParejaTorneo pareja) {
			nivelParticipante = pareja.getNivel();
		}
		// Regla: el nivel del participante debe ser el del torneo.
		if (nivelParticipante != null && !nivelParticipante.equalsIgnoreCase(nivel)) {
			throw new InscripcionTorneoException("El nivel " + nivelParticipante + " no corresponde al nivel " + nivel + " del torneo");
		}
		// Regla: ninguna persona puede estar inscrita dos veces (ni sola, ni en pareja, ni en equipo).
		for (String username : participante.getUsernames()) {
			if (estaInscrito(username)) {
				throw new ElementoDuplicadoException(username + " ya está inscrito en el torneo " + idTorneo);
			}
		}
		// Regla: el mismo equipo del club no puede inscribirse dos veces (aunque cambie de integrantes).
		if (participante instanceof EquipoTorneo equipo) {
			for (InscripcionTorneo inscripcion : inscripciones) {
				// Se compara el id del equipo del club de cada inscripción de equipo con el del nuevo.
				if (inscripcion.getParticipante() instanceof EquipoTorneo otro
						&& otro.getEquipoClub().getIdEquipo().equals(equipo.getEquipoClub().getIdEquipo())) {
					throw new ElementoDuplicadoException("El equipo " + equipo.getNombre() + " ya está inscrito en el torneo " + idTorneo);
				}
			}
		}
		// Regla: debe quedar al menos un cupo.
		if (getCuposDisponibles() == 0) {
			throw new CuposAgotadosException("No quedan cupos en el torneo " + idTorneo);
		}
	}

	/**
	 * Crea y guarda la inscripción. No valida nada: se espera que antes se haya
	 * llamado a {@link #verificarInscripcion} (lo hace {@link CentralTorneos}).
	 *
	 * @param participante participante a inscribir
	 * @param tipoCupo "preferencial" o "regular"
	 * @param tarifa valor pagado
	 * @return la inscripción creada
	 */
	public InscripcionTorneo inscribir(ParticipanteTorneo participante, String tipoCupo, float tarifa) {
		// El id de la inscripción se arma con el del participante; la fecha es hoy (LocalDate.now()).
		InscripcionTorneo inscripcion = new InscripcionTorneo("I-" + participante.getIdParticipante(), participante, tipoCupo, tarifa,
				LocalDate.now());
		inscripciones.add(inscripcion);
		return inscripcion;
	}

	/**
	 * Retira del torneo la inscripción a la que pertenece un usuario (si es de
	 * una pareja o equipo, sale el participante completo).
	 *
	 * @param username usuario que se retira
	 * @throws EstadoTorneoException si las inscripciones ya no están abiertas
	 * @throws InscripcionTorneoException si el usuario no está inscrito
	 */
	public void retirar(String username) throws EstadoTorneoException, InscripcionTorneoException {
		// Solo se puede retirar mientras las inscripciones estén abiertas.
		verificarEstado("Inscripciones abiertas");
		if (!estaInscrito(username)) {
			throw new InscripcionTorneoException(username + " no está inscrito en el torneo " + idTorneo);
		}
		// removeIf borra de la lista todos los elementos que cumplan la condición; la lambda "inscripcion -> ..." es esa condición.
		inscripciones.removeIf(inscripcion -> inscripcion.getParticipante().contiene(username));
	}

	/**
	 * Indica si un usuario ya está inscrito (solo, en pareja o en equipo).
	 *
	 * @param username usuario a buscar
	 * @return true si está inscrito
	 */
	public Boolean estaInscrito(String username) {
		for (InscripcionTorneo inscripcion : inscripciones) {
			// contiene() funciona igual para cualquier tipo de participante (polimorfismo).
			if (inscripcion.getParticipante().contiene(username)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Busca un participante inscrito por su id.
	 *
	 * @param idParticipante id del participante
	 * @return el participante, o null si no está inscrito
	 */
	public ParticipanteTorneo getParticipante(String idParticipante) {
		for (InscripcionTorneo inscripcion : inscripciones) {
			if (inscripcion.getParticipante().getIdParticipante().equals(idParticipante)) {
				return inscripcion.getParticipante();
			}
		}
		return null;
	}

	/**
	 * Cierra las inscripciones y pone el torneo "En curso".
	 *
	 * @throws EstadoTorneoException si el torneo no tenía las inscripciones abiertas
	 * @throws InscripcionTorneoException si hay menos de 2 inscritos
	 */
	public void iniciar() throws EstadoTorneoException, InscripcionTorneoException {
		verificarEstado("Inscripciones abiertas");
		// Regla: un torneo necesita al menos dos participantes.
		if (inscripciones.size() < 2) {
			throw new InscripcionTorneoException("El torneo " + idTorneo + " necesita al menos 2 inscritos para iniciar");
		}
		// Cambio de estado del ciclo de vida.
		estado = "En curso";
	}

	/**
	 * Agrega un partido jugado al torneo.
	 *
	 * @param partido partido ya creado con su marcador
	 * @throws EstadoTorneoException si el torneo no está en curso
	 */
	public void registrarPartido(PartidoTorneo partido) throws EstadoTorneoException {
		// Solo se registran partidos mientras el torneo se juega.
		verificarEstado("En curso");
		partidos.add(partido);
	}

	/**
	 * Guarda la tabla de posiciones final (índice 0 = campeón).
	 *
	 * @param posiciones participantes en orden de llegada
	 * @throws EstadoTorneoException si el torneo no está en curso
	 * @throws ValorInvalidoException si no vienen todos los inscritos
	 */
	public void registrarPosiciones(List<ParticipanteTorneo> posiciones) throws EstadoTorneoException, ValorInvalidoException {
		verificarEstado("En curso");
		// Regla: hay que dar la posición de todos los inscritos, ni más ni menos.
		if (posiciones.size() != inscripciones.size()) {
			throw new ValorInvalidoException("Debe registrar la posición de los " + inscripciones.size() + " participantes");
		}
		// Se guarda una copia, para que cambios posteriores en la lista recibida no afecten al torneo.
		this.posiciones = new ArrayList<>(posiciones);
	}

	/**
	 * Arma la tabla de posiciones como texto ("1. nombre", "2. nombre"...).
	 *
	 * @return la tabla como texto
	 */
	public String getTablaPosiciones() {
		// StringBuilder: concatenación eficiente; append se puede encadenar porque devuelve el mismo StringBuilder.
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < posiciones.size(); i++) {
			// i + 1 porque las posiciones se numeran desde 1 y los índices desde 0.
			texto.append(i + 1).append(". ").append(posiciones.get(i).getNombre()).append("\n");
		}
		return texto.toString();
	}

	/**
	 * Termina el torneo: asigna los premios (según el tipo de torneo) y lo pone "Finalizado".
	 *
	 * @return la lista de premios del torneo
	 * @throws EstadoTorneoException si el torneo no está en curso o faltan las posiciones
	 */
	public List<Premio> finalizar() throws EstadoTorneoException {
		verificarEstado("En curso");
		// Sin posiciones no se sabe quién ganó.
		if (posiciones.isEmpty()) {
			throw new EstadoTorneoException("Faltan las posiciones");
		}
		// asignarPremios() es abstracto: se ejecuta la versión de TorneoCompetitivo o TorneoRecreativo (polimorfismo). addAll añade todos los resultados.
		premios.addAll(asignarPremios());
		estado = "Finalizado";
		return premios;
	}

	/**
	 * Arma un historial completo del torneo: datos, participantes, partidos, posiciones y premios.
	 *
	 * @return el historial como texto
	 */
	public String getHistorial() {
		// toString() aquí es polimórfico: incluye la parte de la subclase (tarifa o bono).
		StringBuilder texto = new StringBuilder(toString()).append("\nParticipantes:\n");
		// Una línea por inscripción, con id, nombre, tipo de cupo y tarifa (String.format %.0f = sin decimales).
		for (InscripcionTorneo inscripcion : inscripciones) {
			texto.append("- ").append(inscripcion.getParticipante().getIdParticipante()).append(" ")
					.append(inscripcion.getParticipante().getNombre()).append(" | cupo ").append(inscripcion.getTipoCupo())
					.append(String.format(" | tarifa %.0f", inscripcion.getTarifaPagada())).append("\n");
		}
		// Una línea por partido con su resumen.
		texto.append("Partidos:\n");
		for (PartidoTorneo partido : partidos) {
			texto.append("- ").append(partido.getResumen()).append("\n");
		}
		// La tabla de posiciones.
		texto.append("Posiciones:\n").append(getTablaPosiciones());
		// Una línea por premio; getDescripcion() es polimórfico (efectivo o bono).
		texto.append("Premios:\n");
		for (Premio premio : premios) {
			texto.append("- ").append(premio.getDescripcion()).append("\n");
		}
		return texto.toString();
	}

	/**
	 * Resumen del torneo en una línea.
	 *
	 * @return descripción del torneo
	 */
	@Override
	public String toString() {
		// Los torneos de equipo se agrupan por categoría y los individuales por nivel.
		String grupo = tipoParticipante.equalsIgnoreCase("equipo") ? "categoría " + categoria : "nivel " + nivel;
		// String.format: %s inserta textos y %d números enteros; si no hay modalidad no se agrega nada.
		return String.format("%s | %s | %s | %s%s | %s | %s | %s | cupos libres %d/%d", idTorneo, nombre, deporte, tipoParticipante,
				modalidad.isEmpty() ? "" : " " + modalidad, grupo, fecha, estado, getCuposDisponibles(), cupos);
	}

	/**
	 * Crea los premios según la tabla de posiciones. Método abstracto: lo implementa cada tipo de torneo.
	 *
	 * @return premios creados
	 */
	public abstract List<Premio> asignarPremios();

	/**
	 * Calcula cuánto paga un usuario por inscribirse. Método abstracto: lo implementa cada tipo de torneo.
	 *
	 * @param usuario usuario que se inscribe
	 * @return tarifa a pagar
	 */
	public abstract float calcularTarifa(Usuario usuario);

	/**
	 * Devuelve el tipo de participante admitido.
	 *
	 * @return "individual" o "equipo"
	 */
	public String getTipoParticipante() {
		return tipoParticipante;
	}

	/**
	 * Devuelve la modalidad.
	 *
	 * @return "sencillos", "dobles" o vacío
	 */
	public String getModalidad() {
		return modalidad;
	}

	/**
	 * Devuelve la categoría.
	 *
	 * @return la categoría (vacía si es individual)
	 */
	public String getCategoria() {
		return categoria;
	}

	/**
	 * Devuelve el nivel.
	 *
	 * @return el nivel (vacío si es de equipos)
	 */
	public String getNivel() {
		return nivel;
	}

	/**
	 * Devuelve los cupos totales.
	 *
	 * @return número de cupos
	 */
	public int getCupos() {
		return cupos;
	}

	/**
	 * Devuelve los cupos preferenciales.
	 *
	 * @return número de cupos preferenciales
	 */
	public int getCuposPreferenciales() {
		return cuposPreferenciales;
	}

	/**
	 * Devuelve las inscripciones.
	 *
	 * @return copia de la lista (protege la lista interna)
	 */
	public List<InscripcionTorneo> getInscripciones() {
		// new ArrayList<>(lista) crea una copia: quien la reciba no puede alterar las inscripciones del torneo.
		return new ArrayList<>(inscripciones);
	}

	/**
	 * Devuelve los partidos.
	 *
	 * @return copia de la lista
	 */
	public List<PartidoTorneo> getPartidos() {
		return new ArrayList<>(partidos);
	}

	/**
	 * Devuelve la tabla de posiciones.
	 *
	 * @return copia de la lista
	 */
	public List<ParticipanteTorneo> getPosiciones() {
		return new ArrayList<>(posiciones);
	}

	/**
	 * Devuelve los premios.
	 *
	 * @return copia de la lista
	 */
	public List<Premio> getPremios() {
		return new ArrayList<>(premios);
	}

	/**
	 * Suma lo pagado por todos los inscritos. {@link TorneoCompetitivo} lo sobrescribe para además guardarlo.
	 *
	 * @return el recaudo
	 */
	public float calcularRecaudo() {
		float total = 0;
		for (InscripcionTorneo inscripcion : inscripciones) {
			total += inscripcion.getTarifaPagada();
		}
		return total;
	}

	/**
	 * Suma el valor de los premios en efectivo entregados (para reportes de egresos).
	 *
	 * @return total entregado en efectivo
	 */
	public float calcularPremiosEfectivo() {
		float total = 0;
		for (Premio premio : premios) {
			// Pattern matching: solo los PremioEfectivo tienen valor en dinero.
			if (premio instanceof PremioEfectivo efectivo) {
				total += efectivo.getValor();
			}
		}
		return total;
	}

	/**
	 * Lista los ids de los bonos de descuento entregados en este torneo.
	 *
	 * @return ids de los bonos
	 */
	public List<String> getIdsBonos() {
		List<String> ids = new ArrayList<>();
		for (Premio premio : premios) {
			// Solo se toman los premios que son BonoDescuento.
			if (premio instanceof BonoDescuento bono) {
				ids.add(bono.getIdPremio());
			}
		}
		return ids;
	}

	/**
	 * Restaura el estado guardado sin validar transiciones (lo usa la persistencia al cargar).
	 *
	 * @param estado estado guardado
	 */
	public void restaurarEstado(String estado) {
		this.estado = estado;
	}

	/**
	 * Agrega una inscripción cargada desde archivo, sin validar reglas.
	 *
	 * @param inscripcion inscripción guardada
	 */
	public void agregarInscripcion(InscripcionTorneo inscripcion) {
		inscripciones.add(inscripcion);
	}

	/**
	 * Agrega un partido cargado desde archivo, sin verificar el estado.
	 *
	 * @param partido partido guardado
	 */
	public void agregarPartidoCargado(PartidoTorneo partido) {
		partidos.add(partido);
	}

	/**
	 * Agrega un premio cargado desde archivo.
	 *
	 * @param premio premio guardado
	 */
	public void agregarPremio(Premio premio) {
		premios.add(premio);
	}

	/**
	 * Reemplaza la tabla de posiciones sin validar (lo usa la persistencia).
	 *
	 * @param posiciones posiciones guardadas
	 */
	public void setPosiciones(List<ParticipanteTorneo> posiciones) {
		// Se guarda una copia de la lista recibida.
		this.posiciones = new ArrayList<>(posiciones);
	}

	/**
	 * Cambia el número de cupos preferenciales (lo usa la persistencia).
	 *
	 * @param cuposPreferenciales nuevo número de cupos preferenciales
	 */
	public void setCuposPreferenciales(int cuposPreferenciales) {
		this.cuposPreferenciales = cuposPreferenciales;
	}
}

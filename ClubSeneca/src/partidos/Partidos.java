// Paquete del modelo de partidos.
package partidos;

// LocalDate: fecha sin hora (para filtrar partidos por rango de días).
import java.time.LocalDate;
// LocalDateTime: fecha y hora de un partido.
import java.time.LocalDateTime;
// ArrayList / List: listas de resultados.
import java.util.ArrayList;
// Arrays: utilidades para arreglos (asList, stream).
import java.util.Arrays;
// Comparator: objeto que define cómo ordenar (aquí, por fecha).
import java.util.Comparator;
// HashMap: diccionario idPartido -> Partido con búsqueda rápida.
import java.util.HashMap;
import java.util.List;

// Amonestaciones: la genérica y la de fútbol (con amarillas y rojas).
import amonestaciones.Amonestacion;
import amonestaciones.AmonestacionFutbol;
// Clases de las competencias externas.
import competencia.Competencia;
import competencia.EquipoAfueraCompetencia;
import competencia.EquipoCompetencia;
import competencia.EquipoPropioCompetencia;
// Equipo del club.
import equipos.Equipo;
// Estadística de un jugador en un partido.
import estadisticas.Estadistica;
// Excepciones propias (comprobadas) que describen cada regla incumplida.
// No existe el partido (o el jugador no estuvo en él).
import excepciones.ElementoNoEncontradoException;
// Los dos equipos no pueden enfrentarse (son el mismo o de distinto deporte/categoría).
import excepciones.EquiposIncompatiblesException;
// Un jugador habilitado no pertenece al equipo o a la nómina de la competencia.
import excepciones.JugadorNoInscritoException;
// Un jugador habilitado está cumpliendo una suspensión.
import excepciones.JugadorSuspendidoException;
// Marcador no permitido (negativo, empate donde no se puede, sets de voleibol imposibles...).
import excepciones.MarcadorInvalidoException;
// No hay suficientes jugadores habilitados para el deporte.
import excepciones.MinimoJugadoresException;
// Central de jugadores: para buscar jugadores por ID y gestionar sus suspensiones.
import jugadores.CentralJugadores;
import jugadores.Jugador;
// Reserva de instalación de la que nacen los partidos de práctica.
import reservas.Reserva;

/**
 * Central de partidos del club (capa de modelo / lógica de negocio).
 * <p>
 * Responsabilidades:
 * <ul>
 * <li><b>programar</b> partidos internos y de competencia comprobando las reglas: equipos
 * compatibles, jugadores que pertenecen al equipo y no están suspendidos, y un
 * <b>mínimo de jugadores</b> según el deporte (7 fútbol, 5 baloncesto, 6 voleibol, 1 en otros);</li>
 * <li>crear partidos de práctica a partir de reservas y cancelarlos si se cancela la reserva;</li>
 * <li><b>registrar resultados</b>: validar el marcador (sin negativos, sin empates salvo en
 * fútbol, voleibol a 3 sets), cerrar el partido y descontar un partido de suspensión a los
 * jugadores suspendidos del equipo;</li>
 * <li>registrar <b>amonestaciones</b> y suspender al jugador cuando corresponde;</li>
 * <li>consultar partidos por fechas y sumar estadísticas para las gráficas;</li>
 * <li>anonimizar jugadores y equipos eliminados en el historial.</li>
 * </ul>
 * Conceptos de POO: <b>polimorfismo</b> (guarda todos los partidos como {@link Partido});
 * <b>pattern matching</b> con {@code instanceof} para tratar cada subclase;
 * <b>composición/colaboración</b> con {@link CentralJugadores}; <b>excepciones propias</b>
 * para comunicar errores de negocio. Usa también <b>streams</b> y <b>lambdas</b>.
 * <p>
 * La crea {@code CentralClubSeneca}; la usan los controladores, las gráficas y la persistencia.
 */
public class Partidos {

	/** Amarillas que provocan suspensión en partidos internos (static final = constante de clase). */
	private static final int MAXIMO_AMARILLAS_INTERNO = 2;

	/** Todos los partidos, indexados por su ID. */
	private HashMap<String, Partido> partidos;
	/** Central de jugadores, para consultar y modificar suspensiones. */
	private CentralJugadores jugadores;
	/** Contador para generar IDs "PAR-1", "PAR-2"... */
	private int contador;

	/**
	 * Crea una central de partidos vacía.
	 *
	 * @param jugadores central de jugadores con la que colabora
	 */
	public Partidos(CentralJugadores jugadores) {
		this.partidos = new HashMap<>();
		this.jugadores = jugadores;
	}

	/**
	 * Programa un partido entre dos equipos del club tras validar todas las reglas.
	 *
	 * @param equipo1 primer equipo
	 * @param equipo2 segundo equipo
	 * @param fecha fecha y hora del partido
	 * @param habilitados1 IDs de jugadores habilitados del equipo 1
	 * @param habilitados2 IDs de jugadores habilitados del equipo 2
	 * @return el partido creado y guardado
	 * @throws EquiposIncompatiblesException si los equipos son el mismo o difieren en deporte o categoría
	 * @throws MinimoJugadoresException si algún equipo no llega al mínimo de habilitados de su deporte
	 * @throws JugadorNoInscritoException si un habilitado no pertenece a su equipo
	 * @throws JugadorSuspendidoException si un habilitado está suspendido
	 */
	public PartidoInterno programarPartidoInterno(Equipo equipo1, Equipo equipo2, LocalDateTime fecha, String[] habilitados1,
			String[] habilitados2) throws EquiposIncompatiblesException, MinimoJugadoresException, JugadorNoInscritoException,
			JugadorSuspendidoException {
		// Regla 1: equipos distintos (== compara referencias: el mismo objeto) y del mismo deporte y
		// categoría (equalsIgnoreCase ignora mayúsculas/minúsculas).
		if (equipo1 == equipo2 || !equipo1.getDeporte().equalsIgnoreCase(equipo2.getDeporte())
				|| !equipo1.getCategoria().equalsIgnoreCase(equipo2.getCategoria())) {
			throw new EquiposIncompatiblesException("Los equipos deben ser distintos y del mismo deporte y categoría");
		}
		// Regla 2: cada habilitado pertenece a su equipo y no está suspendido (lanza excepción si no).
		verificarJugadoresHabilitados(equipo1, habilitados1);
		verificarJugadoresHabilitados(equipo2, habilitados2);
		// Regla 3: mínimo de jugadores según el deporte, para los dos equipos.
		if (!verificarMinimoJugadores(equipo1.getDeporte(), habilitados1)
				|| !verificarMinimoJugadores(equipo2.getDeporte(), habilitados2)) {
			throw new MinimoJugadoresException("No se alcanza el mínimo de jugadores habilitados (7 fútbol, 5 baloncesto, 6 voleibol)");
		}
		// Todo válido: se crea con un ID nuevo y se guarda.
		PartidoInterno partido = new PartidoInterno(generarId(), equipo1, equipo2, fecha, habilitados1, habilitados2);
		agregarPartido(partido);
		return partido;
	}

	/**
	 * Crea un partido de una competencia externa para el equipo del club que tiene inscritos
	 * a todos los habilitados.
	 *
	 * @param competencia competencia a la que pertenece el partido
	 * @param fecha fecha y hora
	 * @param equipoAfuera equipo rival
	 * @param escenario lugar del partido
	 * @param habilitados IDs de los jugadores del club habilitados
	 * @return el partido creado y guardado
	 * @throws MinimoJugadoresException si no se alcanza el mínimo de jugadores del deporte
	 * @throws JugadorNoInscritoException si no hay equipo del club con todos esos jugadores o
	 *         alguno no puede jugar en la competencia
	 * @throws JugadorSuspendidoException si algún habilitado está suspendido
	 */
	public PartidoCompetencia crearPartidoCompetencia(Competencia competencia, LocalDateTime fecha,
			EquipoAfueraCompetencia equipoAfuera, String escenario, String[] habilitados)
			throws MinimoJugadoresException, JugadorNoInscritoException, JugadorSuspendidoException {
		// Se busca entre los equipos de la competencia el equipo propio que tenga inscritos a todos.
		EquipoPropioCompetencia equipoPropio = null;
		for (EquipoCompetencia equipo : competencia.getEquiposParticipantes()) {
			// Pattern matching: solo interesan los equipos propios (no los de afuera). Luego un stream:
			// Arrays.stream recorre los habilitados y allMatch devuelve true si la lambda
			// (id -> propio.estaInscrito(id)) es cierta para TODOS ellos.
			if (equipo instanceof EquipoPropioCompetencia propio
					&& Arrays.stream(habilitados).allMatch(id -> propio.estaInscrito(id))) {
				equipoPropio = propio;
			}
		}
		// Cada habilitado debe poder jugar (estar en la nómina) y no estar suspendido.
		for (String idJugador : habilitados) {
			// Si no se encontró equipo propio, el primer habilitado ya provoca el error.
			if (equipoPropio == null || !competencia.jugadorPuedeJugar(idJugador)) {
				throw new JugadorNoInscritoException("El jugador " + idJugador + " no está en la nómina de la competencia");
			}
			verificarNoSuspendido(idJugador);
		}
		// Mínimo de jugadores para el deporte de la competencia.
		if (!verificarMinimoJugadores(competencia.getDeporte(), habilitados)) {
			throw new MinimoJugadoresException("No se alcanza el mínimo de jugadores habilitados");
		}
		// El máximo de amarillas del partido es la "equivalencia de suspensión" de la competencia.
		PartidoCompetencia partido = new PartidoCompetencia(generarId(), competencia.getIdCompetencia(), fecha,
				competencia.getDeporte(), competencia.getCategoria(), equipoPropio, equipoAfuera, escenario, habilitados,
				competencia.getEquivalenciaSuspension());
		agregarPartido(partido);
		return partido;
	}

	/**
	 * Crea un partido de práctica a partir de una reserva (sin validaciones extra: la reserva
	 * ya se validó antes).
	 *
	 * @param reservador username de quien reservó
	 * @param reserva reserva de la instalación
	 * @param equipo1 IDs de jugador del primer lado
	 * @param equipo2 IDs de jugador del segundo lado
	 * @param disciplina disciplina que se juega
	 * @return el partido creado y guardado
	 */
	public PartidoPractica crearPartidoPractica(String reservador, Reserva reserva, String[] equipo1, String[] equipo2,
			String disciplina) {
		PartidoPractica partido = new PartidoPractica(generarId(), reservador, reserva, equipo1, equipo2, disciplina);
		agregarPartido(partido);
		return partido;
	}

	/**
	 * Guarda un partido ya construido (lo usan los métodos de creación y la persistencia al cargar).
	 * Si ya había uno con el mismo ID, lo reemplaza.
	 *
	 * @param partido partido a guardar
	 */
	public void agregarPartido(Partido partido) {
		partidos.put(partido.getIdPartido(), partido);
	}

	/**
	 * Busca un partido por ID.
	 *
	 * @param idPartido ID buscado
	 * @return el partido, o {@code null} si no existe
	 */
	public Partido getPartido(String idPartido) {
		return partidos.get(idPartido);
	}

	/**
	 * Devuelve todos los partidos (sin un orden garantizado, porque HashMap no lo conserva).
	 *
	 * @return lista nueva con los partidos
	 */
	public List<Partido> getPartidos() {
		return new ArrayList<>(partidos.values());
	}

	/**
	 * Devuelve los partidos jugados entre dos fechas (ambas incluidas), ordenados por fecha.
	 *
	 * @param inicio primer día del rango
	 * @param fin último día del rango
	 * @return lista nueva y ordenada de partidos
	 */
	public List<Partido> getPartidosEntre(LocalDate inicio, LocalDate fin) {
		List<Partido> lista = new ArrayList<>();
		for (Partido partido : partidos.values()) {
			// toLocalDate() se queda solo con el día (descarta la hora).
			LocalDate dia = partido.getFecha().toLocalDate();
			// "no es antes del inicio y no es después del fin" = está dentro del rango, extremos incluidos.
			if (!dia.isBefore(inicio) && !dia.isAfter(fin)) {
				lista.add(partido);
			}
		}
		// List.sort ordena la lista en el sitio. Comparator.comparing(Partido::getFecha) crea un
		// comparador que ordena por el valor de getFecha(); Partido::getFecha es una referencia a
		// método (equivale a la lambda p -> p.getFecha()).
		lista.sort(Comparator.comparing(Partido::getFecha));
		return lista;
	}

	/**
	 * Suma el valor de una estadística concreta de un jugador en los partidos de un rango de
	 * fechas, opcionalmente filtrando por tipo de partido. Lo usan las gráficas.
	 *
	 * @param idJugador ID del jugador
	 * @param nombreEstadistica nombre de la estadística (p. ej. "goles")
	 * @param inicio primer día del rango
	 * @param fin último día del rango
	 * @param tipoCompetencia "interno", "competencia", "práctica", "torneo", o null/vacío/"todos"
	 *        para no filtrar
	 * @return la suma total
	 */
	public int sumarEstadistica(String idJugador, String nombreEstadistica, LocalDate inicio, LocalDate fin, String tipoCompetencia) {
		// Esta variable local "partidos" oculta (shadowing) al atributo del mismo nombre dentro del método.
		List<Partido> partidos = getPartidosEntre(inicio, fin);
		int total = 0;
		for (Partido partido : partidos) {
			// getTipoCompetencia() es polimórfico: cada subclase devuelve su tipo.
			String tipo = partido.getTipoCompetencia();
			// Se cuenta el partido si no hay filtro o si su tipo coincide con el pedido.
			if (tipoCompetencia == null || tipoCompetencia.isBlank() || tipoCompetencia.equalsIgnoreCase("todos")
					|| tipoCompetencia.equalsIgnoreCase(tipo)) {
				for (Estadistica estadistica : partido.getEstadisticas()) {
					// getUsuarioUsername() guarda el ID del jugador dueño de la estadística.
					if (estadistica.getUsuarioUsername().equals(idJugador)) {
						// getValor(nombre) devuelve el valor de esa estadística concreta.
						total += estadistica.getValor(nombreEstadistica);
					}
				}
			}
		}
		return total;
	}

	/**
	 * Cancela y elimina el partido de práctica asociado a una reserva que se ha cancelado.
	 *
	 * @param idReserva ID de la reserva cancelada
	 */
	public void cancelarPartidoPorReserva(String idReserva) {
		// Se recorre getPartidos(), que es una COPIA: así se puede borrar del mapa original dentro
		// del bucle sin provocar ConcurrentModificationException.
		for (Partido partido : getPartidos()) {
			// Pattern matching + comprobación de que tenga reserva y sea la buscada.
			if (partido instanceof PartidoPractica practica && practica.getReserva() != null
					&& practica.getReserva().getIdReserva().equals(idReserva)) {
				practica.cancelar();
				// HashMap.remove borra la entrada con ese ID.
				partidos.remove(practica.getIdPartido());
			}
		}
	}

	/**
	 * Sustituye un equipo eliminado por el equipo anónimo en todos los partidos internos.
	 *
	 * @param idEquipo ID del equipo eliminado
	 * @param anonimo equipo anónimo
	 */
	public void reemplazarEquipoEnHistorial(String idEquipo, Equipo anonimo) {
		for (Partido partido : partidos.values()) {
			// Solo los partidos internos guardan objetos Equipo.
			if (partido instanceof PartidoInterno interno) {
				interno.reemplazarEquipo(idEquipo, anonimo);
			}
		}
	}

	/**
	 * Sustituye un jugador eliminado por el jugador anónimo en todo el historial.
	 *
	 * @param idJugador ID del jugador eliminado
	 * @param anonimo jugador anónimo
	 */
	public void reemplazarJugadorEnHistorial(String idJugador, Jugador anonimo) {
		for (Partido partido : partidos.values()) {
			// Llamada polimórfica: cada tipo de partido sabe en qué listas está el jugador.
			partido.reemplazarJugador(idJugador, anonimo.getIdJugador());
		}
	}

	/**
	 * Regla del mínimo de jugadores habilitados según el deporte: fútbol 7, baloncesto 5,
	 * voleibol 6 y cualquier otro deporte 1.
	 *
	 * @param deporte deporte del partido (se ignoran tildes y mayúsculas)
	 * @param habilitados IDs habilitados
	 * @return {@code true} si hay suficientes
	 */
	public Boolean verificarMinimoJugadores(String deporte, String[] habilitados) {
		// Se normaliza para que "Fútbol", "futbol" y "FUTBOL" se traten igual.
		String nombre = normalizar(deporte);
		// Ternario encadenado que elige el mínimo. matches("futbol") comprueba si TODO el texto encaja
		// con esa expresión regular (aquí equivale a equals("futbol")).
		int minimo = nombre.matches("futbol") ? 7 : nombre.equals("baloncesto") ? 5 : nombre.equals("voleibol") ? 6 : 1;
		return habilitados.length >= minimo;
	}

	/**
	 * Quita tildes y pasa a minúsculas un texto ("Fútbol" → "futbol").
	 *
	 * @param texto texto a normalizar
	 * @return el texto sin tildes y en minúsculas
	 */
	private static String normalizar(String texto) {
		// Normalizer.normalize con Form.NFD separa cada letra acentuada en letra base + marca
		// ("ú" -> "u" + "´"). replaceAll("\\p{M}", "") borra todas las marcas (la expresión regular
		// \p{M} significa "cualquier marca diacrítica"). toLowerCase pasa todo a minúsculas.
		// Se escribe java.text.Normalizer con el nombre completo porque no está importado.
		return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
	}

	/**
	 * Registra el marcador de un partido interno o de competencia, lo cierra y descuenta una
	 * fecha de suspensión a los jugadores suspendidos del club que no fueron amonestados en él.
	 *
	 * @param idPartido ID del partido
	 * @param puntuacion1 puntuación del equipo 1 (o del equipo propio en competencia)
	 * @param puntuacion2 puntuación del equipo 2 (o del rival en competencia)
	 * @throws MarcadorInvalidoException si el marcador es negativo, el partido ya tenía marcador,
	 *         hay empate en un deporte distinto de fútbol, el resultado de voleibol no es a 3 sets
	 *         o el partido es de práctica
	 * @throws ElementoNoEncontradoException si no existe el partido
	 */
	public void registrarMarcador(String idPartido, int puntuacion1, int puntuacion2)
			throws MarcadorInvalidoException, ElementoNoEncontradoException {
		// Regla: no hay puntuaciones negativas.
		if (puntuacion1 < 0 || puntuacion2 < 0) {
			throw new MarcadorInvalidoException("El marcador no puede ser negativo");
		}
		// Busca el partido o lanza ElementoNoEncontradoException.
		Partido partido = buscarPartido(idPartido);
		// Regla: el marcador solo se registra una vez.
		if (partido.getCerrado()) {
			throw new MarcadorInvalidoException("El partido " + idPartido + " ya tiene marcador");
		}
		// Regla: solo el fútbol admite empate.
		if (puntuacion1 == puntuacion2 && !normalizar(partido.getDeporte()).matches("futbol")) {
			throw new MarcadorInvalidoException("En " + partido.getDeporte() + " no hay empates");
		}
		// Regla de voleibol: el ganador tiene exactamente 3 sets y el perdedor entre 0 y 2.
		// Math.max/Math.min devuelven el mayor y el menor de dos números.
		if (normalizar(partido.getDeporte()).equals("voleibol")
				&& (Math.max(puntuacion1, puntuacion2) != 3 || Math.min(puntuacion1, puntuacion2) > 2)) {
			throw new MarcadorInvalidoException("En voleibol gana quien llega a 3 sets y el perdedor tiene de 0 a 2");
		}
		// Según el tipo real del partido (pattern matching) se guarda el marcador y se cierra.
		if (partido instanceof PartidoInterno interno) {
			interno.registrarMarcador(puntuacion1, puntuacion2);
			interno.setCerrado();
			// Ambos equipos son del club: los suspendidos de los dos "cumplen" esta fecha.
			cumplirSuspensiones(interno.getEquipo1().getJugadoresIds(), interno);
			cumplirSuspensiones(interno.getEquipo2().getJugadoresIds(), interno);
		} else if (partido instanceof PartidoCompetencia competencia) {
			competencia.registrarMarcador(puntuacion1, puntuacion2);
			competencia.setCerrado();
			// Solo el equipo propio es del club.
			cumplirSuspensiones(competencia.getEquipoPropio().getEquipo().getJugadoresIds(), competencia);
		} else {
			// Práctica y torneo no usan este método.
			throw new MarcadorInvalidoException("El resultado de un partido de práctica se registra con estadísticas");
		}
	}

	/**
	 * Descuenta una fecha de suspensión a cada jugador suspendido de la lista que no haya sido
	 * amonestado en este mismo partido.
	 *
	 * @param idsJugadores IDs de los jugadores del equipo
	 * @param partido partido que acaba de cerrarse
	 */
	private void cumplirSuspensiones(String[] idsJugadores, Partido partido) {
		for (String id : idsJugadores) {
			Jugador jugador = jugadores.getJugadorPorId(id);
			// Stream sobre las amonestaciones del partido: anyMatch devuelve true si al menos una
			// cumple la lambda (es de este jugador). Así una suspensión recién puesta en este partido
			// no se descuenta en el mismo partido.
			boolean amonestadoAqui = partido.getAmonestaciones().stream().anyMatch(a -> a.getIdJugador().equals(id));
			if (jugador != null && jugador.estaSuspendido() && !amonestadoAqui) {
				jugador.cumplirFechaSuspension();
			}
		}
	}

	/**
	 * Registra una amonestación de un jugador en un partido, la suma a su contador y, si con
	 * ella alcanza el límite, lo suspende un partido.
	 *
	 * @param idPartido ID del partido
	 * @param jugador jugador amonestado
	 * @param amonestacion amonestación (p. ej. {@link AmonestacionFutbol} con amarillas y rojas)
	 * @throws ElementoNoEncontradoException si no existe el partido o el jugador no estuvo
	 *         habilitado en él (o el partido no es interno ni de competencia)
	 */
	public void registrarAmonestacion(String idPartido, Jugador jugador, Amonestacion amonestacion)
			throws ElementoNoEncontradoException {
		Partido partido = buscarPartido(idPartido);
		String idJugador = jugador.getIdJugador();
		// Competencia: la propia clase la guarda también en el equipo de la competencia (método sobrescrito).
		if (partido instanceof PartidoCompetencia competencia && competencia.estaHabilitado(idJugador)) {
			competencia.agregarAmonestacion(idJugador, amonestacion);
		} else if (partido instanceof PartidoInterno interno && interno.estaHabilitado(idJugador)) {
			// Interno: se averigua con un ternario en qué equipo jugaba para anotarla también allí.
			Equipo equipo = Arrays.asList(interno.getHabilitadosEquipo1()).contains(idJugador) ? interno.getEquipo1()
					: interno.getEquipo2();
			interno.agregarAmonestacion(idJugador, amonestacion);
			equipo.agregarAmonestacion(idJugador, amonestacion);
		} else {
			throw new ElementoNoEncontradoException("El jugador " + idJugador + " no estuvo habilitado en el partido " + idPartido);
		}
		// Contador total de amonestaciones del jugador.
		jugador.aumentarAmonestaciones();
		// ¿La amonestación recién añadida provoca suspensión?
		aplicarSuspensiones(partido);
	}

	/**
	 * Comprueba que todos los habilitados pertenecen al equipo y no están suspendidos.
	 *
	 * @param equipo equipo del club
	 * @param habilitados IDs a comprobar
	 * @return siempre {@code true} si no lanza excepción
	 * @throws JugadorNoInscritoException si un ID no pertenece al equipo
	 * @throws JugadorSuspendidoException si un jugador está suspendido
	 */
	private Boolean verificarJugadoresHabilitados(Equipo equipo, String[] habilitados)
			throws JugadorNoInscritoException, JugadorSuspendidoException {
		for (String idJugador : habilitados) {
			if (!Arrays.asList(equipo.getJugadoresIds()).contains(idJugador)) {
				throw new JugadorNoInscritoException("El jugador " + idJugador + " no pertenece a " + equipo.getNombre());
			}
			verificarNoSuspendido(idJugador);
		}
		return true;
	}

	/**
	 * Lanza una excepción si el jugador está suspendido.
	 *
	 * @param idJugador ID del jugador
	 * @throws JugadorSuspendidoException si tiene partidos de suspensión pendientes
	 */
	private void verificarNoSuspendido(String idJugador) throws JugadorSuspendidoException {
		Jugador jugador = jugadores.getJugadorPorId(idJugador);
		// Si el jugador no existe en la central (null) no se considera suspendido.
		if (jugador != null && jugador.estaSuspendido()) {
			throw new JugadorSuspendidoException("El jugador " + idJugador + " está suspendido");
		}
	}

	/**
	 * Decide si la última amonestación registrada en el partido suspende al jugador.
	 * <p>
	 * Regla general: lo dice {@link Amonestacion#generaSuspension(int)} de la propia
	 * amonestación (polimorfismo). Regla de fútbol: las amarillas se <b>acumulan</b> (en el
	 * partido interno, o en toda la competencia para partidos de competencia) y cada vez que
	 * se completa un nuevo bloque de {@code maximo} amarillas, o hay una roja, hay suspensión.
	 *
	 * @param partido partido donde se acaba de añadir la amonestación
	 */
	private void aplicarSuspensiones(Partido partido) {
		List<Amonestacion> lista = partido.getAmonestaciones();
		// La última de la lista es la que se acaba de registrar.
		Amonestacion ultima = lista.get(lista.size() - 1);
		String idJugador = ultima.getIdJugador();
		int maximo = MAXIMO_AMARILLAS_INTERNO;
		// Stream: filter deja solo las amonestaciones de este jugador y toList() (Java 16+) las
		// junta en una lista inmutable.
		List<Amonestacion> acumuladas = lista.stream().filter(a -> a.getIdJugador().equals(idJugador)).toList();
		// En competencia el límite y el historial salen de la competencia, no del partido suelto.
		if (partido instanceof PartidoCompetencia competencia) {
			maximo = competencia.getMaximoAmarillas();
			acumuladas = competencia.getEquipoPropio().getAmonestaciones(idJugador);
		}
		// Caso general: la amonestación decide por sí sola (método abstracto implementado por cada deporte).
		boolean suspende = ultima.generaSuspension(maximo);
		// Caso fútbol (pattern matching) con un máximo válido: se tiene en cuenta la acumulación.
		if (ultima instanceof AmonestacionFutbol futbol && maximo > 0) {
			// mapToInt convierte cada amonestación en su número de amarillas (0 si no es de fútbol,
			// otro pattern matching dentro de un ternario) y sum() las suma.
			int total = acumuladas.stream().mapToInt(a -> a instanceof AmonestacionFutbol f ? f.getAmarillas() : 0).sum();
			// Amarillas que había antes de esta amonestación.
			int previas = total - futbol.getAmarillas();
			// (previas / maximo) es división entera: cuántos bloques completos ya se "pagaron" con
			// suspensiones anteriores. Se restan y se crea una amonestación temporal con las amarillas
			// del bloque actual (y las rojas de la última) para preguntar si suspende.
			suspende = new AmonestacionFutbol(idJugador, total - (previas / maximo) * maximo, futbol.getRojas())
					.generaSuspension(maximo);
		}
		Jugador jugador = jugadores.getJugadorPorId(idJugador);
		// Si corresponde, se suspende al jugador un partido.
		if (suspende && jugador != null) {
			jugador.suspender(1);
		}
	}

	/**
	 * Busca un partido y falla si no existe.
	 *
	 * @param idPartido ID buscado
	 * @return el partido
	 * @throws ElementoNoEncontradoException si no existe
	 */
	private Partido buscarPartido(String idPartido) throws ElementoNoEncontradoException {
		Partido partido = getPartido(idPartido);
		if (partido == null) {
			throw new ElementoNoEncontradoException("No existe el partido " + idPartido);
		}
		return partido;
	}

	/**
	 * Genera un ID de partido libre ("PAR-1", "PAR-2"...).
	 *
	 * @return un ID que no está en uso
	 */
	private String generarId() {
		String id;
		// do-while: incrementa el contador y repite mientras el ID ya exista (p. ej. tras cargar datos).
		do {
			id = "PAR-" + (++contador);
		} while (partidos.containsKey(id));
		return id;
	}
}

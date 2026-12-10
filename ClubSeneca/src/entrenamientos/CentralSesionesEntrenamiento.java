// Paquete del modelo de entrenamientos.
package entrenamientos;

// LocalDate: fecha sin hora (año-mes-día) de la API java.time.
import java.time.LocalDate;
// ArrayList: lista dinámica.
import java.util.ArrayList;
// Comparator: define un criterio de ordenamiento.
import java.util.Comparator;
// LinkedHashMap: mapa que conserva el orden de inserción.
import java.util.LinkedHashMap;
// List y Map: interfaces generales.
import java.util.List;
import java.util.Map;

// Excepciones propias del proyecto.
import excepciones.ElementoNoEncontradoException;
import excepciones.EstadoAsistenciaInvalidoException;
import excepciones.EvaluacionInvalidaException;
import excepciones.JugadorNoConvocadoException;
import excepciones.SesionIncompletaException;
// Jugador del club (clase abstracta con subclases de conjunto e individual).
import jugadores.Jugador;
// Reserva de la instalación donde se entrena.
import reservas.Reserva;
// Entrenador que dirige la sesión.
import usuarios.Entrenador;

/**
 * Central (registro) de las sesiones de entrenamiento del club.
 * <p>
 * Responsabilidad (modelo): crear sesiones de equipo (deportes de conjunto) o de raqueta
 * (jugadores individuales convocados), consultarlas por rango de fechas, registrar la
 * asistencia y la evaluación de cada jugador y cancelar sesiones cuando se cancela su
 * reserva.
 * <p>
 * Reglas de dominio: solo un jugador convocado puede tener asistencia; la asistencia debe
 * ser "asistió", "llegó tarde" o "faltó" (se aceptan sin tilde); solo se evalúa (1 a 5) a
 * quien no faltó.
 * <p>
 * Conceptos de POO: <b>polimorfismo</b> (guarda {@link SesionEntrenamiento} abstractas que son
 * {@link SesionEntrenamientoConjunto} o {@link SesionEntrenamientoIndividual}) y
 * <b>encapsulamiento</b>. La usan CentralClubSeneca y CentralGraficas.
 */
public class CentralSesionesEntrenamiento {

	/**
	 * Tabla constante para normalizar el estado de asistencia: cada forma escrita (con o sin
	 * tilde) apunta a la forma oficial con tilde. {@code static final}: una sola copia para
	 * toda la clase y no se puede reasignar. {@code Map.of} crea un mapa inmutable a partir de
	 * pares clave, valor.
	 */
	private static final Map<String, String> ESTADOS = Map.of("asistió", "asistió", "asistio", "asistió", "llegó tarde",
			"llegó tarde", "llego tarde", "llegó tarde", "faltó", "faltó", "falto", "faltó");

	/** Sesiones registradas por su id ("SES-n"), en orden de creación. */
	private LinkedHashMap<String, SesionEntrenamiento> sesiones;
	/** Contador para generar ids consecutivos. */
	private int contador;

	/**
	 * Crea una central sin sesiones.
	 */
	public CentralSesionesEntrenamiento() {
		sesiones = new LinkedHashMap<>();
	}

	/**
	 * Crea una sesión para un equipo de deporte de conjunto y la registra.
	 *
	 * @param entrenador entrenador que dirige
	 * @param fecha      día de la sesión
	 * @param horaInicio hora de inicio (0-23)
	 * @param duracion   duración en minutos
	 * @param reserva    reserva de la instalación
	 * @param idEquipo   id del equipo convocado
	 * @return la sesión creada
	 */
	public SesionEntrenamiento crearSesionEquipo(Entrenador entrenador, LocalDate fecha, int horaInicio, int duracion,
			Reserva reserva, String idEquipo) {
		// Se crea la subclase de conjunto pero se guarda en una variable del tipo abstracto (polimorfismo).
		SesionEntrenamiento sesion = new SesionEntrenamientoConjunto(generarId(), fecha, horaInicio, duracion,
				entrenador.getUsername(), reserva, idEquipo);
		// Se registra bajo su id.
		sesiones.put(sesion.getIdSesion(), sesion);
		// Se devuelve para que el llamador pueda usarla (p. ej. mostrarla).
		return sesion;
	}

	/**
	 * Crea una sesión de deportes de raqueta con una lista de jugadores convocados.
	 *
	 * @param entrenador entrenador que dirige
	 * @param fecha      día de la sesión
	 * @param horaInicio hora de inicio
	 * @param duracion   duración en minutos
	 * @param reserva    reserva de la instalación
	 * @param jugadores  ids de los jugadores convocados
	 * @return la sesión creada
	 */
	public SesionEntrenamiento crearSesionRaqueta(Entrenador entrenador, LocalDate fecha, int horaInicio, int duracion,
			Reserva reserva, String[] jugadores) {
		// Igual que la anterior, pero con la subclase individual.
		SesionEntrenamiento sesion = new SesionEntrenamientoIndividual(generarId(), fecha, horaInicio, duracion,
				entrenador.getUsername(), reserva, jugadores);
		sesiones.put(sesion.getIdSesion(), sesion);
		return sesion;
	}

	/**
	 * Registra una sesión ya construida (p. ej. cargada desde archivo).
	 *
	 * @param sesion sesión a registrar
	 */
	public void agregarSesion(SesionEntrenamiento sesion) {
		sesiones.put(sesion.getIdSesion(), sesion);
	}

	/**
	 * @param idSesion id de la sesión
	 * @return la sesión, o {@code null} si no existe
	 */
	public SesionEntrenamiento getSesion(String idSesion) {
		return sesiones.get(idSesion);
	}

	/**
	 * @return copia en lista de todas las sesiones
	 */
	public List<SesionEntrenamiento> getSesiones() {
		return new ArrayList<>(sesiones.values());
	}

	/**
	 * Devuelve las sesiones cuya fecha está entre {@code inicio} y {@code fin} (ambos
	 * incluidos), ordenadas por fecha y hora.
	 *
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return lista ordenada
	 */
	public List<SesionEntrenamiento> getSesionesEntre(LocalDate inicio, LocalDate fin) {
		// Lista resultado.
		List<SesionEntrenamiento> lista = new ArrayList<>();
		// Se revisa cada sesión.
		for (SesionEntrenamiento sesion : sesiones.values()) {
			// isBefore / isAfter comparan fechas; "no antes de inicio y no después de fin" = dentro del rango, incluyendo los extremos.
			if (!sesion.getFecha().isBefore(inicio) && !sesion.getFecha().isAfter(fin)) {
				lista.add(sesion);
			}
		}
		// Comparator.comparing ordena por fecha; thenComparingInt desempata por hora de inicio.
		lista.sort(Comparator.comparing(SesionEntrenamiento::getFecha).thenComparingInt(SesionEntrenamiento::getHoraInicio));
		return lista;
	}

	/**
	 * Devuelve las sesiones de un equipo en un rango de fechas.
	 *
	 * @param idEquipo id del equipo
	 * @param inicio   primer día
	 * @param fin      último día
	 * @return sesiones de conjunto de ese equipo, ordenadas
	 */
	public List<SesionEntrenamiento> getSesionesDeEquipo(String idEquipo, LocalDate inicio, LocalDate fin) {
		// Lista resultado.
		List<SesionEntrenamiento> lista = new ArrayList<>();
		// Se parte de las sesiones del rango, que ya vienen ordenadas.
		for (SesionEntrenamiento sesion : getSesionesEntre(inicio, fin)) {
			// Pattern matching: solo las sesiones de conjunto tienen equipo; se evita el null antes de llamar a equals.
			if (sesion instanceof SesionEntrenamientoConjunto conjunto && conjunto.getEquipoConvocadoId() != null
					&& conjunto.getEquipoConvocadoId().equals(idEquipo)) {
				lista.add(sesion);
			}
		}
		return lista;
	}

	/**
	 * Registra (o corrige) la asistencia de un jugador a una sesión.
	 *
	 * @param idSesion id de la sesión
	 * @param jugador  jugador
	 * @param asistio  estado escrito por el entrenador (con o sin tilde, mayúsculas o minúsculas)
	 * @throws ElementoNoEncontradoException     si la sesión no existe
	 * @throws JugadorNoConvocadoException       si el jugador es null o no fue convocado
	 * @throws EstadoAsistenciaInvalidoException si el estado no es asistió, llegó tarde o faltó
	 */
	public void registrarAsistencia(String idSesion, Jugador jugador, String asistio)
			throws ElementoNoEncontradoException, JugadorNoConvocadoException, EstadoAsistenciaInvalidoException {
		// Se busca la sesión o se lanza excepción.
		SesionEntrenamiento sesion = buscarSesion(idSesion);
		// esConvocado es polimórfico: cada tipo de sesión decide quién está convocado.
		if (jugador == null || !sesion.esConvocado(jugador)) {
			throw new JugadorNoConvocadoException("El jugador no fue convocado a la sesión " + idSesion);
		}
		// toLowerCase pasa el texto a minúsculas y ESTADOS.get lo traduce a la forma oficial (o null si no es válido).
		String estado = ESTADOS.get(asistio.toLowerCase());
		if (estado == null) {
			throw new EstadoAsistenciaInvalidoException("La asistencia debe ser asistió, llegó tarde o faltó");
		}
		// Si ya había asistencia registrada para el jugador, solo se actualiza el estado.
		AsistenciaJugador existente = sesion.getAsistencia(jugador.getIdJugador());
		if (existente != null) {
			existente.setAsistio(estado);
			return;
		}
		// Si no, se crea el registro y se guarda en ambos lados de la asociación: la sesión y el jugador.
		AsistenciaJugador asistencia = new AsistenciaJugador(jugador.getIdJugador(), estado, sesion);
		sesion.agregarAsistencia(asistencia);
		jugador.agregarAsistencia(asistencia);
	}

	/**
	 * Registra la evaluación (1 a 5) y el comentario de un jugador que asistió a una sesión.
	 *
	 * @param idSesion   id de la sesión
	 * @param idJugador  id del jugador
	 * @param evaluacion nota de 1 a 5
	 * @param comentario comentario del entrenador
	 * @throws ElementoNoEncontradoException si la sesión no existe
	 * @throws SesionIncompletaException     si el jugador no tiene asistencia o faltó
	 * @throws EvaluacionInvalidaException   si la nota no está entre 1 y 5
	 */
	public void registrarEvaluacion(String idSesion, String idJugador, int evaluacion, String comentario)
			throws ElementoNoEncontradoException, SesionIncompletaException, EvaluacionInvalidaException {
		// Se obtiene la asistencia del jugador en la sesión (null si no se registró).
		AsistenciaJugador asistencia = buscarSesion(idSesion).getAsistencia(idJugador);
		// No se evalúa a quien no tiene registro o faltó.
		if (asistencia == null || asistencia.getAsistio().equals("faltó")) {
			throw new SesionIncompletaException("Solo se evalúa a jugadores que asistieron a la sesión");
		}
		// La nota debe estar en el rango 1..5 (aquí el 0 no se acepta).
		if (evaluacion < 1 || evaluacion > 5) {
			throw new EvaluacionInvalidaException("La evaluación debe estar entre 1 y 5");
		}
		// Se guardan nota y comentario.
		asistencia.setEvaluacion(evaluacion);
		asistencia.setComentario(comentario);
	}

	/**
	 * Elimina las sesiones que usaban una reserva que fue cancelada.
	 *
	 * @param idReserva id de la reserva cancelada
	 */
	public void cancelarSesionPorReserva(String idReserva) {
		// values() es una vista del mapa: removeIf borra del mapa cada sesión para la que la lambda devuelve true.
		sesiones.values().removeIf(sesion -> sesion.getReserva().getIdReserva().equals(idReserva));
	}

	/**
	 * Busca una sesión y lanza excepción si no existe.
	 *
	 * @param idSesion id de la sesión
	 * @return la sesión
	 * @throws ElementoNoEncontradoException si no existe
	 */
	private SesionEntrenamiento buscarSesion(String idSesion) throws ElementoNoEncontradoException {
		SesionEntrenamiento sesion = getSesion(idSesion);
		// Se transforma el null en una excepción con mensaje.
		if (sesion == null) {
			throw new ElementoNoEncontradoException("No existe la sesión " + idSesion);
		}
		return sesion;
	}

	/**
	 * Genera un id "SES-n" libre.
	 *
	 * @return id no usado
	 */
	private String generarId() {
		String id;
		// Se incrementa el contador hasta dar con un id que no esté en el mapa.
		do {
			id = "SES-" + (++contador);
		} while (sesiones.containsKey(id));
		return id;
	}
}

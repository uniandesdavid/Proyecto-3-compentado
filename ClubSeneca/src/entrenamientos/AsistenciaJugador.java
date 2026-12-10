// Paquete del modelo de entrenamientos: sesiones, convocatorias y asistencia.
package entrenamientos;

/**
 * Registro de la asistencia de un jugador a una sesión de entrenamiento, con la evaluación
 * y el comentario que deja el entrenador.
 * <p>
 * Reglas de dominio: el estado de asistencia es "asistió", "llegó tarde" o "faltó"; la
 * evaluación va de 1 a 5, o vale 0 cuando todavía no se ha evaluado.
 * <p>
 * Concepto de POO: <b>asociación bidireccional</b> entre la sesión y el jugador: la
 * sesión guarda sus asistencias y el jugador también guarda las suyas, y cada asistencia
 * recuerda a qué sesión pertenece. La crea {@link CentralSesionesEntrenamiento} y la
 * persistencia; la leen las gráficas y las pantallas del entrenador y del jugador.
 */
public class AsistenciaJugador {

	/** Estado de asistencia: "asistió", "llegó tarde" o "faltó". */
	private String asistio;
	/** Evaluación del entrenador de 1 a 5; 0 significa "sin evaluar". */
	private int evaluacion;
	/** Comentario del entrenador sobre el desempeño. */
	private String comentario;
	/** Id del jugador. */
	private String jugadorId;
	/** Sesión a la que corresponde esta asistencia. */
	private SesionEntrenamiento sesion;

	/**
	 * Crea el registro de asistencia, sin evaluación y con comentario vacío.
	 *
	 * @param jugadorId id del jugador
	 * @param asistio   estado de asistencia ya normalizado
	 * @param sesion    sesión de entrenamiento
	 */
	public AsistenciaJugador(String jugadorId, String asistio, SesionEntrenamiento sesion) {
		this.jugadorId = jugadorId;
		this.asistio = asistio;
		this.sesion = sesion;
		// Comentario vacío en vez de null, para poder mostrarlo sin comprobaciones; evaluacion queda en 0 por defecto.
		this.comentario = "";
	}

	/** @return id del jugador */
	public String getJugadorId() {
		return jugadorId;
	}

	/** @return estado de asistencia */
	public String getAsistio() {
		return asistio;
	}

	/**
	 * @param asistio nuevo estado de asistencia
	 */
	public void setAsistio(String asistio) {
		this.asistio = asistio;
	}

	/** @return evaluación (0 si no se ha evaluado) */
	public int getEvaluacion() {
		return evaluacion;
	}

	/**
	 * Cambia la evaluación del jugador.
	 *
	 * @param evaluacion valor entre 0 y 5 (0 = sin evaluar)
	 * @throws IllegalArgumentException si el valor está fuera de 0..5; es una excepción no
	 *                                  comprobada (de Java), por eso no se declara con throws
	 */
	public void setEvaluacion(int evaluacion) {

		// "||" es el o lógico: basta que el valor sea menor que 0 o mayor que 5 para que sea inválido.
		if (evaluacion < 0 || evaluacion > 5) {
			// IllegalArgumentException es la excepción estándar de Java para "argumento no válido".
			throw new IllegalArgumentException(
					"La evaluacion debe estar entre 1 y 5, o ser 0");
		}

		// Valor válido: se guarda.
		this.evaluacion = evaluacion;
	}

	/** @return comentario del entrenador */
	public String getComentario() {
		return comentario;
	}

	/**
	 * @param comentario nuevo comentario
	 */
	public void setComentario(String comentario) {
		this.comentario = comentario;
	}

	/** @return sesión a la que pertenece la asistencia */
	public SesionEntrenamiento getSesion() {
		return sesion;
	}

	/**
	 * Texto con el jugador, su estado y, si fue evaluado, la evaluación y el comentario.
	 *
	 * @return por ejemplo {@code J-1: asistió | evaluación 4 "Buen trabajo"}
	 */
	@Override
	public String toString() {
		// El ternario agrega la parte de evaluación solo si evaluacion > 0; \" escribe comillas dentro del texto.
		return jugadorId + ": " + asistio + (evaluacion > 0 ? " | evaluación " + evaluacion + " \"" + comentario + "\"" : "");
	}
}

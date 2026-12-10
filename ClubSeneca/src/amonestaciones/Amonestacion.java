// Paquete del modelo de amonestaciones (sanciones disciplinarias a jugadores).
package amonestaciones;

/**
 * Amonestación que recibe un jugador en un partido.
 * <p>
 * Responsabilidad (modelo): guardar a quién se amonestó y una descripción, y decidir si la
 * amonestación provoca una suspensión (el jugador no puede jugar el siguiente partido).
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> con el método abstracto
 * {@link #generaSuspension(int)}, porque cada deporte tiene sus propias reglas de sanción.
 * Hoy su única subclase es {@link AmonestacionFutbol}; el diseño permite añadir otros
 * deportes sin cambiar a quien la usa (Equipo, EquipoPropioCompetencia, Partidos).
 */
public abstract class Amonestacion {

	/** Texto que describe la amonestación (p. ej. "1 amarilla(s), 0 roja(s)"). */
	protected String descripcion;
	/** Id del jugador amonestado. */
	protected String idJugador;

	/**
	 * Inicializa la amonestación. Lo llaman las subclases con {@code super(...)}.
	 *
	 * @param idJugador   id del jugador
	 * @param descripcion descripción
	 */
	public Amonestacion(String idJugador, String descripcion) {
		this.idJugador = idJugador;
		this.descripcion = descripcion;
	}

	/** @return descripción */
	public String getDescripcion() {
		return descripcion;
	}

	/** @return id del jugador amonestado */
	public String getIdJugador() {
		return idJugador;
	}

	/**
	 * Indica si la amonestación provoca suspensión. Método abstracto: lo decide cada subclase.
	 *
	 * @param maximoAmarillas número de amarillas que equivale a una suspensión
	 * @return {@code true} si el jugador queda suspendido
	 */
	public abstract Boolean generaSuspension(int maximoAmarillas);
}

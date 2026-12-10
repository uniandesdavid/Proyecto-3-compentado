// Paquete del modelo de amonestaciones.
package amonestaciones;

/**
 * Amonestación de fútbol: tarjetas amarillas y rojas de un jugador.
 * <p>
 * Regla de dominio: hay suspensión si el jugador acumula al menos {@code maximoAmarillas}
 * amarillas o recibe una roja.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Amonestacion} e
 * <b>implementa</b> {@link #generaSuspension(int)}. Mantiene sincronizada la descripción
 * heredada cada vez que cambian las tarjetas. La crean Partidos, ControladorAdministrador y
 * PersistenciaPartidos.
 */
public class AmonestacionFutbol extends Amonestacion {

	/** Tarjetas amarillas. */
	private int amarillas;
	/** Tarjetas rojas. */
	private int rojas;

	/**
	 * Crea la amonestación con su descripción calculada.
	 *
	 * @param idJugador id del jugador
	 * @param amarillas tarjetas amarillas
	 * @param rojas     tarjetas rojas
	 */
	public AmonestacionFutbol(String idJugador, int amarillas, int rojas) {
		// La descripción se arma concatenando los números con texto y se pasa al constructor del padre.
		super(idJugador, amarillas + " amarilla(s), " + rojas + " roja(s)");
		this.amarillas = amarillas;
		this.rojas = rojas;
	}

	/** @return tarjetas amarillas */
	public int getAmarillas() {
		return amarillas;
	}

	/** @return tarjetas rojas */
	public int getRojas() {
		return rojas;
	}

	/**
	 * Cambia las amarillas y actualiza la descripción.
	 *
	 * @param amarillas nuevas amarillas
	 */
	public void setAmarillas(int amarillas) {
		this.amarillas = amarillas;
		// "descripcion" es protected en la clase padre, por eso la subclase puede modificarla directamente.
		this.descripcion = amarillas + " amarilla(s), " + rojas + " roja(s)";
	}

	/**
	 * Cambia las rojas y actualiza la descripción.
	 *
	 * @param rojas nuevas rojas
	 */
	public void setRojas(int rojas) {
		this.rojas = rojas;
		// Se reconstruye la descripción con los valores actuales.
		this.descripcion = amarillas + " amarilla(s), " + rojas + " roja(s)";
	}

	/**
	 * @param maximoAmarillas amarillas que equivalen a una suspensión
	 * @return {@code true} si hay suficientes amarillas o al menos una roja
	 */
	@Override
	public Boolean generaSuspension(int maximoAmarillas) {
		// "||": basta con una de las dos condiciones; el boolean resultante se convierte a Boolean (autoboxing).
		return amarillas >= maximoAmarillas || rojas >= 1;
	}
}

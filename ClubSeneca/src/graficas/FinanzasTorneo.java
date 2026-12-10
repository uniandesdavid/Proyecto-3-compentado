// Paquete de las gráficas: calcula los datos que luego dibuja la interfaz.
package graficas;

/**
 * Resumen financiero de un torneo: cuánto se recaudó en inscripciones, cuánto se pagó en premios en efectivo,
 * cuánto se descontó con los bonos de descuento que el torneo entregó como premio, y el impacto neto.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b> que solo guarda datos. La crea
 * {@link CentralGraficas#calcularFinanzasTorneos} y la usa para armar la gráfica de finanzas de torneos.
 * <p>
 * Conceptos de POO: <b>encapsulamiento</b> (atributos privados y solo getters, así que el objeto no cambia
 * después de crearse) y un <b>valor calculado</b> ({@link #getImpactoNeto()}) que no se guarda como atributo.
 */
public class FinanzasTorneo {

	/** Identificador del torneo. */
	private String idTorneo;
	/** Nombre del torneo (se usa como categoría en la gráfica). */
	private String nombre;
	/** Dinero recibido por las inscripciones. */
	private float recaudo;
	/** Dinero entregado en premios en efectivo. */
	private float premiosEfectivo;
	/** Dinero descontado en ventas pagadas con bonos de este torneo. */
	private float descuentosBonos;

	/**
	 * Crea el resumen financiero de un torneo.
	 *
	 * @param idTorneo        identificador del torneo
	 * @param nombre          nombre del torneo
	 * @param recaudo         dinero recaudado por inscripciones
	 * @param premiosEfectivo dinero pagado en premios en efectivo
	 * @param descuentosBonos dinero descontado con los bonos del torneo
	 */
	public FinanzasTorneo(String idTorneo, String nombre, float recaudo, float premiosEfectivo, float descuentosBonos) {
		// Copia cada parámetro en su atributo.
		this.idTorneo = idTorneo;
		this.nombre = nombre;
		this.recaudo = recaudo;
		this.premiosEfectivo = premiosEfectivo;
		this.descuentosBonos = descuentosBonos;
	}

	/** @return el identificador del torneo */
	public String getIdTorneo() {
		return idTorneo;
	}

	/** @return el nombre del torneo */
	public String getNombre() {
		return nombre;
	}

	/** @return el dinero recaudado por inscripciones */
	public float getRecaudo() {
		return recaudo;
	}

	/** @return el dinero pagado en premios en efectivo */
	public float getPremiosEfectivo() {
		return premiosEfectivo;
	}

	/** @return el dinero descontado con los bonos del torneo */
	public float getDescuentosBonos() {
		return descuentosBonos;
	}

	/**
	 * Calcula el impacto neto del torneo para el club: lo que entró menos lo que costó.
	 *
	 * @return recaudo − premios en efectivo − descuentos por bonos (puede ser negativo si el torneo dio pérdida)
	 */
	public float getImpactoNeto() {
		return recaudo - premiosEfectivo - descuentosBonos;
	}
}

// Paquete del modelo de premios.
package premios;

// LocalDate: fecha sin hora.
import java.time.LocalDate;

/**
 * Premio en dinero (efectivo) para quien queda en un puesto de un torneo competitivo.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Premio} e <b>implementa</b>
 * {@link #getDescripcion()}. Lo crean los torneos competitivos y la persistencia de torneos.
 */
public class PremioEfectivo extends Premio {

	/** Valor en dinero del premio. */
	private float valor;

	/**
	 * Crea el premio en efectivo.
	 *
	 * @param idPremio       id del premio
	 * @param idTorneoOrigen id del torneo
	 * @param posicion       puesto premiado
	 * @param beneficiario   quién lo recibe
	 * @param fecha          fecha de entrega
	 * @param valor          monto en dinero
	 */
	public PremioEfectivo(String idPremio, String idTorneoOrigen, int posicion, String beneficiario, LocalDate fecha, float valor) {
		// Los datos comunes los guarda el constructor de Premio.
		super(idPremio, idTorneoOrigen, posicion, beneficiario, fecha);
		this.valor = valor;
	}

	/** @return monto del premio */
	public float getValor() {
		return valor;
	}

	/**
	 * @return descripción, p. ej. "PRE-1: premio en efectivo de 50000 para ana (puesto 1, torneo TOR-2)"
	 */
	@Override
	public String getDescripcion() {
		// String.format arma un texto con marcadores: %s = texto, %.0f = número decimal sin decimales, %d = entero.
		return String.format("%s: premio en efectivo de %.0f para %s (puesto %d, torneo %s)", idPremio, valor, beneficiario, posicion,
				idTorneoOrigen);
	}
}

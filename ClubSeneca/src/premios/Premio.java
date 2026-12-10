// Paquete del modelo de premios que se entregan en los torneos del club.
package premios;

// LocalDate: fecha sin hora (día en que se otorgó el premio).
import java.time.LocalDate;

/**
 * Premio otorgado a quien queda en una posición de un torneo del club.
 * <p>
 * Responsabilidad (modelo): guardar de qué torneo viene, qué puesto se premió, quién lo
 * recibe y cuándo. Cada tipo de premio sabe describirse a sí mismo.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> con el método abstracto
 * {@link #getDescripcion()}. Sus subclases son {@link PremioEfectivo} (dinero, en torneos
 * competitivos) y {@link BonoDescuento} (descuento en la tienda o cafetería, en torneos
 * recreativos). Su constructor es {@code protected}: solo las subclases (y el paquete) pueden
 * llamarlo. Lo usan los torneos, la persistencia de torneos y el controlador de usuario.
 */
public abstract class Premio {

	/** Id del premio. */
	protected String idPremio;
	/** Id del torneo en el que se ganó. */
	protected String idTorneoOrigen;
	/** Puesto premiado (1 = primero, 2 = segundo...). */
	protected int posicion;
	/** Quién recibe el premio (username o nombre del equipo). */
	protected String beneficiario;
	/** Fecha en que se otorgó. */
	protected LocalDate fecha;

	/**
	 * Inicializa los datos comunes del premio. Lo llaman las subclases con {@code super(...)}.
	 *
	 * @param idPremio       id del premio
	 * @param idTorneoOrigen id del torneo
	 * @param posicion       puesto premiado
	 * @param beneficiario   quién lo recibe
	 * @param fecha          fecha de entrega
	 */
	protected Premio(String idPremio, String idTorneoOrigen, int posicion, String beneficiario, LocalDate fecha) {
		this.idPremio = idPremio;
		this.idTorneoOrigen = idTorneoOrigen;
		this.posicion = posicion;
		this.beneficiario = beneficiario;
		this.fecha = fecha;
	}

	/** @return id del premio */
	public String getIdPremio() {
		return idPremio;
	}

	/** @return id del torneo de origen */
	public String getTorneoOrigen() {
		return idTorneoOrigen;
	}

	/** @return beneficiario */
	public String getBeneficiario() {
		return beneficiario;
	}

	/** @return puesto premiado */
	public int getPosicion() {
		return posicion;
	}

	/** @return fecha de entrega */
	public LocalDate getFecha() {
		return fecha;
	}

	/**
	 * Texto que describe el premio. Método abstracto: cada subclase lo implementa según su tipo.
	 *
	 * @return descripción legible del premio
	 */
	public abstract String getDescripcion();
}

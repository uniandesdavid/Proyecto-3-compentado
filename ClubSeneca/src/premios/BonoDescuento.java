// Paquete del modelo de premios.
package premios;

// LocalDate: fecha sin hora.
import java.time.LocalDate;

// Excepción propia que se lanza al intentar usar un bono ya usado.
import excepciones.BonoNoDisponibleException;

/**
 * Bono de descuento (porcentaje) que se gana en un torneo recreativo y se puede usar una
 * sola vez al pagar en la tienda o la cafetería del club.
 * <p>
 * Regla de dominio: el bono empieza "disponible" y pasa a "usado" la primera vez que se
 * aplica; usarlo de nuevo lanza {@link BonoNoDisponibleException}.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Premio} e <b>implementa</b>
 * {@link #getDescripcion()}; <b>encapsulamiento</b> del estado (solo cambia con
 * {@link #usar()} o {@link #restaurarEstado(String)}). Lo usan los torneos, Tienda,
 * Cafeteria, ControladorUsuario y la persistencia de torneos.
 */
public class BonoDescuento extends Premio {

	/** Porcentaje de descuento (p. ej. 10 = 10 %). */
	private float porcentaje;
	/** Estado del bono: "disponible" o "usado". */
	private String estado;
	/** Usuario dueño del bono (el mismo que el beneficiario). */
	private String titularUsername;

	/**
	 * Crea un bono disponible.
	 *
	 * @param idPremio       id del premio
	 * @param idTorneoOrigen id del torneo
	 * @param posicion       puesto premiado
	 * @param username       usuario que recibe el bono
	 * @param fecha          fecha de entrega
	 * @param porcentaje     porcentaje de descuento
	 */
	public BonoDescuento(String idPremio, String idTorneoOrigen, int posicion, String username, LocalDate fecha, float porcentaje) {
		// El usuario se pasa como beneficiario a la clase padre.
		super(idPremio, idTorneoOrigen, posicion, username, fecha);
		this.porcentaje = porcentaje;
		// Todo bono nuevo está disponible.
		this.estado = "disponible";
		this.titularUsername = username;
	}

	/** @return porcentaje de descuento */
	public float getPorcentaje() {
		return porcentaje;
	}

	/**
	 * @return {@code true} si el bono no se ha usado
	 */
	public Boolean estaDisponible() {
		// Se compara sin importar mayúsculas y poniendo el literal primero para evitar errores si estado fuera null.
		return "disponible".equalsIgnoreCase(estado);
	}

	/**
	 * Calcula cuánto dinero descuenta el bono sobre un subtotal.
	 *
	 * @param subtotal valor de la compra
	 * @return el descuento (no el total a pagar)
	 */
	public float calcularDescuento(float subtotal) {
		// Regla de tres: subtotal * porcentaje / 100.
		return subtotal * porcentaje / 100;
	}

	/**
	 * Marca el bono como usado.
	 *
	 * @throws BonoNoDisponibleException si ya se había usado
	 */
	public void usar() throws BonoNoDisponibleException {
		// Un bono solo se puede usar una vez.
		if (!estaDisponible()) {
			throw new BonoNoDisponibleException("El bono " + idPremio + " ya fue usado");
		}
		// Cambio de estado.
		estado = "usado";
	}

	/**
	 * @return descripción, p. ej. "PRE-3: bono de descuento del 10% para ana (puesto 1, torneo TOR-1, disponible)"
	 */
	@Override
	public String getDescripcion() {
		// String.format: %s texto, %.0f decimal sin decimales, %% escribe un signo "%" literal, %d entero.
		return String.format("%s: bono de descuento del %.0f%% para %s (puesto %d, torneo %s, %s)", idPremio, porcentaje,
				titularUsername, posicion, idTorneoOrigen, estado);
	}

	/** @return estado del bono */
	public String getEstado() {
		return estado;
	}

	/**
	 * Vuelve a poner un estado guardado (lo usa la persistencia al cargar los bonos).
	 *
	 * @param estado "disponible" o "usado"
	 */
	public void restaurarEstado(String estado) {
		this.estado = estado;
	}
}

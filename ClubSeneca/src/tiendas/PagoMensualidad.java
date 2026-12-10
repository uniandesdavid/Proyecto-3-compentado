package tiendas;

// LocalDate (API java.time): una fecha sin hora (año-mes-día).
import java.time.LocalDate;

// Usuario: clase base de todos los usuarios del club (socio, empleado, administrador...).
import usuarios.Usuario;

/**
 * Pago de la mensualidad (cuota) de un socio en un periodo dado.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. Se trata como una "venta" más para
 * que los reportes de ingresos del club sumen en un solo lugar tienda, cafetería
 * y mensualidades. La crean los controladores/servicios de pagos y la guarda la persistencia.
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link Venta} e
 * <b>implementa</b> su método abstracto {@link #getRubro()}; además
 * <b>sobrescribe</b> {@link #calcularTotal()}, porque una mensualidad no tiene
 * descuentos, puntos ni impuestos: el total es simplemente el valor.
 */
public class PagoMensualidad extends Venta {

	/** Periodo que se paga, como texto (por ejemplo "2026-03"). */
	private String periodo;

	/**
	 * Registra el pago de una mensualidad.
	 * El identificador se arma como "MEN-usuario-periodo", así cada pago de un
	 * socio en un periodo tiene un id fácil de reconocer.
	 *
	 * @param socio usuario que paga
	 * @param valor valor pagado
	 * @param fecha fecha del pago
	 * @param periodo periodo que se cubre
	 */
	public PagoMensualidad(Usuario socio, float valor, LocalDate fecha, String periodo) {
		// super(...) llama al constructor de Venta: id, comprador, fecha, valor y 0 de descuento, 0 puntos redimidos y 0 de IVA.
		super("MEN-" + socio.getUsername() + "-" + periodo, socio, fecha, valor, 0, 0, 0);
		this.periodo = periodo;
	}

	/**
	 * Devuelve el periodo pagado.
	 *
	 * @return el periodo
	 */
	public String getPeriodo() {
		return periodo;
	}

	/**
	 * El total de una mensualidad es su valor, sin descuentos ni impuestos.
	 *
	 * @return el valor pagado
	 */
	@Override
	public float calcularTotal() {
		return valor;
	}

	/**
	 * Rubro contable con el que se agrupa este ingreso en los reportes.
	 *
	 * @return "mensualidades"
	 */
	@Override
	public String getRubro() {
		return "mensualidades";
	}
}

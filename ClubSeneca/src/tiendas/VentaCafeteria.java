package tiendas;

// LocalDate (API java.time): fecha de la venta.
import java.time.LocalDate;
// List: interfaz de las listas ordenadas de Java.
import java.util.List;

// Excepción propia del proyecto para valores no permitidos (aquí, una propina negativa).
import excepciones.ValorInvalidoException;
// Usuario: quien compra.
import usuarios.Usuario;

/**
 * Venta hecha en la cafetería del club: varios artículos con sus cantidades, más una propina opcional.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea {@link Cafeteria#registrarVenta}
 * y la leen los reportes de ingresos y la persistencia.
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link Venta}, <b>implementa</b>
 * el método abstracto {@link #getRubro()} y <b>sobrescribe</b> {@link #calcularTotal()}
 * para sumar la propina. Tiene dos constructores (<b>sobrecarga</b>): con y sin descuento.
 * <p>
 * Regla de negocio: la propina va al personal, por eso no entra en la base del
 * impuesto ni en los puntos, pero sí en el total que paga el comprador.
 */
public class VentaCafeteria extends Venta {

	/** Propina voluntaria en pesos. */
	private float propina;
	/** Artículos comprados; la posición i se corresponde con cantidades[i]. */
	private List<ArticuloCafeteria> articulo;
	/** Unidades compradas de cada artículo, en el mismo orden que la lista de artículos (listas paralelas). */
	private int[] cantidades;

	/**
	 * Crea una venta de cafetería sin descuento. El valor bruto se calcula a partir
	 * de los artículos y sus cantidades.
	 *
	 * @param idVenta identificador único
	 * @param comprador usuario que compra
	 * @param articulo artículos comprados
	 * @param cantidades unidades de cada artículo (mismo orden)
	 * @param fecha fecha de la venta
	 * @param propina propina en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @param iva impuesto en pesos
	 */
	public VentaCafeteria(String idVenta, Usuario comprador, List<ArticuloCafeteria> articulo, int[] cantidades, LocalDate fecha,
			float propina, float puntosRedimidos, float iva) {
		// Constructor del padre con valor 0 y descuento 0: el valor real se acumula abajo.
		super(idVenta, comprador, fecha, 0, 0, puntosRedimidos, iva);
		this.articulo = articulo;
		this.cantidades = cantidades;
		this.propina = propina;
		// Recorre las listas paralelas: suma precio × cantidad de cada artículo al atributo heredado "valor".
		for (int i = 0; i < articulo.size(); i++) {
			// List.get(i) devuelve el elemento en la posición i.
			valor += articulo.get(i).getPrecio() * cantidades[i];
		}
	}

	/**
	 * Crea una venta de cafetería con un descuento (por ejemplo, de un bono).
	 * Es una <b>sobrecarga</b> del constructor anterior: mismo nombre, un parámetro más.
	 *
	 * @param idVenta identificador único
	 * @param comprador usuario que compra
	 * @param articulo artículos comprados
	 * @param cantidades unidades de cada artículo (mismo orden)
	 * @param fecha fecha de la venta
	 * @param propina propina en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @param iva impuesto en pesos
	 * @param descuento descuento en pesos
	 */
	public VentaCafeteria(String idVenta, Usuario comprador, List<ArticuloCafeteria> articulo, int[] cantidades, LocalDate fecha,
			float propina, float puntosRedimidos, float iva, float descuento) {
		// Igual que el otro constructor, pero pasando el descuento al padre.
		super(idVenta, comprador, fecha, 0, descuento, puntosRedimidos, iva);
		this.articulo = articulo;
		this.cantidades = cantidades;
		this.propina = propina;
		// Acumula el valor bruto: precio × cantidad de cada artículo.
		for (int i = 0; i < articulo.size(); i++) {
			valor += articulo.get(i).getPrecio() * cantidades[i];
		}
	}

	/**
	 * Devuelve la propina.
	 *
	 * @return la propina en pesos
	 */
	public float getPropina() {
		return propina;
	}

	/**
	 * Cambia la propina.
	 *
	 * @param propina nueva propina en pesos
	 * @throws ValorInvalidoException si la propina es negativa
	 */
	public void setPropina(float propina) throws ValorInvalidoException {
		// Regla: una propina no puede ser negativa (sería un descuento escondido).
		if (propina < 0) {
			throw new ValorInvalidoException("La propina no puede ser negativa");
		}
		this.propina = propina;
	}

	/**
	 * Devuelve los artículos comprados.
	 *
	 * @return lista de artículos
	 */
	public List<ArticuloCafeteria> getArticulos() {
		return articulo;
	}

	/**
	 * Devuelve las cantidades compradas, en el mismo orden que los artículos.
	 *
	 * @return arreglo de cantidades
	 */
	public int[] getCantidades() {
		return cantidades;
	}

	/**
	 * Total a pagar en la cafetería: base + impuesto + propina.
	 *
	 * @return total de la venta
	 */
	@Override
	public float calcularTotal() {
		// Misma fórmula que Venta, pero sumando la propina al final.
		return calcularSubtotal() - descuento - puntosRedimidos + iva + propina;
	}

	/**
	 * Rubro de este ingreso.
	 *
	 * @return "cafeteria"
	 */
	@Override
	public String getRubro() {
		return "cafeteria";
	}

	/**
	 * Resumen de la venta: el de {@link Venta} más la propina.
	 *
	 * @return descripción de la venta
	 */
	@Override
	public String toString() {
		// super.toString() reutiliza el formato del padre; String.format con %.0f muestra la propina sin decimales.
		return super.toString() + String.format(" | propina: %.0f", propina);
	}
}

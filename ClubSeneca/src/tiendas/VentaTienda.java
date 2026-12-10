package tiendas;

// LocalDate (API java.time): fecha de la venta.
import java.time.LocalDate;
// List: interfaz de las listas ordenadas de Java.
import java.util.List;

// Usuario: quien compra.
import usuarios.Usuario;

/**
 * Venta hecha en la tienda del club: varios productos con sus cantidades y un posible descuento.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea {@link Tienda#registrarVenta}
 * y la leen los reportes de ingresos y la persistencia.
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link Venta}, <b>implementa</b>
 * su método abstracto {@link #getRubro()} y <b>sobrescribe</b> {@link #calcularTotal()}.
 */
public class VentaTienda extends Venta {

	/** Descuento en pesos aplicado a la compra (por código de descuento o por bono; ver Tienda.registrarVenta). */
	private float descuentoPorCodigo;
	/** Productos comprados; la posición i se corresponde con cantidades[i]. */
	private List<ArticuloTienda> articulo;
	/** Unidades compradas de cada producto, en el mismo orden que la lista (listas paralelas). */
	private int[] cantidades;

	/**
	 * Crea una venta de tienda. El valor bruto se calcula a partir de los productos y sus cantidades.
	 *
	 * @param idVenta identificador único
	 * @param comprador usuario que compra
	 * @param articulo productos comprados
	 * @param cantidades unidades de cada producto (mismo orden)
	 * @param fecha fecha de la venta
	 * @param descuentoPorCodigo descuento en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @param iva impuesto en pesos
	 */
	public VentaTienda(String idVenta, Usuario comprador, List<ArticuloTienda> articulo, int[] cantidades, LocalDate fecha,
			float descuentoPorCodigo, float puntosRedimidos, float iva) {
		// El padre recibe valor 0 (se acumula abajo) y el descuento, que queda guardado también en el atributo heredado "descuento".
		super(idVenta, comprador, fecha, 0, descuentoPorCodigo, puntosRedimidos, iva);
		this.articulo = articulo;
		this.cantidades = cantidades;
		this.descuentoPorCodigo = descuentoPorCodigo;
		// Suma precio × cantidad de cada producto al valor bruto heredado.
		for (int i = 0; i < articulo.size(); i++) {
			// List.get(i) devuelve el elemento de la posición i.
			valor += articulo.get(i).getPrecio() * cantidades[i];
		}
	}

	/**
	 * Devuelve el descuento aplicado.
	 *
	 * @return descuento en pesos
	 */
	public float getDescuentoPorCodigo() {
		return descuentoPorCodigo;
	}

	/**
	 * Devuelve los productos comprados.
	 *
	 * @return lista de productos
	 */
	public List<ArticuloTienda> getArticulos() {
		return articulo;
	}

	/**
	 * Devuelve las cantidades, en el mismo orden que los productos.
	 *
	 * @return arreglo de cantidades
	 */
	public int[] getCantidades() {
		return cantidades;
	}

	/**
	 * Total a pagar en la tienda: subtotal − descuento − puntos + IVA.
	 *
	 * @return total de la venta
	 */
	@Override
	public float calcularTotal() {
		// Igual que Venta, pero usando descuentoPorCodigo (que tiene el mismo valor que el "descuento" heredado).
		return calcularSubtotal() - descuentoPorCodigo - puntosRedimidos + iva;
	}

	/**
	 * Rubro de este ingreso.
	 *
	 * @return "tienda"
	 */
	@Override
	public String getRubro() {
		return "tienda";
	}
}

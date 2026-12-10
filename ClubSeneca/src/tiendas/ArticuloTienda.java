package tiendas;

/**
 * Producto que se vende en la tienda del club (uniformes, implementos deportivos, recuerdos...).
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La administra {@link Tienda} y la
 * incluyen las ventas {@link VentaTienda}; también la usan la persistencia y la interfaz.
 * <p>
 * Concepto de POO: es una clase <b>concreta</b> (sí se puede instanciar) que
 * <b>hereda</b> de la clase abstracta {@link Articulo}: recibe nombre, precio e
 * inventario y solo agrega lo propio, la categoría. Además <b>sobrescribe</b>
 * {@code toString} reutilizando el de la clase padre con {@code super.toString()}.
 */
public class ArticuloTienda extends Articulo {

	/** Categoría del producto (por ejemplo "ropa" o "implementos"); sirve para agruparlo. */
	private String categoria;

	/**
	 * Crea un producto de tienda.
	 *
	 * @param nombre nombre del producto
	 * @param precio precio unitario
	 * @param categoria categoría a la que pertenece
	 */
	public ArticuloTienda(String nombre, float precio, String categoria) {
		// Primero se inicializa la parte heredada (nombre, precio, inventario vacío) con el constructor del padre.
		super(nombre, precio);
		// Luego el atributo propio de esta subclase.
		this.categoria = categoria;
	}

	/**
	 * Devuelve la categoría del producto.
	 *
	 * @return la categoría
	 */
	public String getCategoria() {
		return categoria;
	}

	/**
	 * Texto del producto: el del artículo genérico más la categoría.
	 *
	 * @return descripción del producto
	 */
	@Override
	public String toString() {
		// super.toString() ejecuta la versión de Articulo y aquí solo se le concatena la categoría.
		return super.toString() + " | categoria: " + categoria;
	}
}

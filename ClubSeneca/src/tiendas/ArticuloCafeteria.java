package tiendas;

/**
 * Artículo que se vende en la cafetería del club (bebidas y snacks).
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>, nivel intermedio de la jerarquía
 * de artículos: {@link Articulo} → {@code ArticuloCafeteria} → {@link Bebida} / {@link Snack}.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link Articulo} (palabra {@code extends})
 * todo el manejo de precio e inventario, y es también <b>abstracta</b>: no se
 * crean "artículos de cafetería" genéricos, sino bebidas o snacks concretos.
 * Define dos métodos con un comportamiento por defecto ({@link #getEsCaliente()}
 * y {@link #getAlergenos()}) que las subclases <b>sobrescriben</b> cuando les
 * aplica; esto permite <b>polimorfismo</b>: la {@link Cafeteria} puede preguntar a
 * cualquier artículo si es caliente o qué alérgenos tiene sin saber su clase exacta.
 * <p>
 * La usan {@link Cafeteria}, {@link VentaCafeteria}, la persistencia y la interfaz gráfica.
 */
public abstract class ArticuloCafeteria extends Articulo {

	/**
	 * Crea el artículo de cafetería delegando en el constructor de {@link Articulo}.
	 *
	 * @param nombre nombre del artículo
	 * @param precio precio unitario
	 */
	public ArticuloCafeteria(String nombre, float precio) {
		// super(...) llama al constructor de la clase padre (Articulo) para inicializar los atributos heredados.
		super(nombre, precio);
	}

	/**
	 * Indica si el artículo se sirve caliente. Por defecto no; {@link Bebida} lo sobrescribe.
	 *
	 * @return false por defecto
	 */
	public Boolean getEsCaliente() {
		return false;
	}

	/**
	 * Lista de alérgenos del artículo. Por defecto ninguno; {@link Snack} lo sobrescribe.
	 *
	 * @return arreglo vacío por defecto
	 */
	public String[] getAlergenos() {
		// new String[0] crea un arreglo de longitud cero: "ningún alérgeno", y evita devolver null.
		return new String[0];
	}
}

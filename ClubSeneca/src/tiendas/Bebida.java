package tiendas;

/**
 * Bebida que se vende en la cafetería (café, jugo, agua...), que puede ser caliente o fría.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>; la usan {@link Cafeteria}, la
 * persistencia (para guardar si es caliente) y la interfaz gráfica.
 * <p>
 * Concepto de POO: <b>hereda</b> de {@link ArticuloCafeteria} (y por tanto también
 * de {@link Articulo}) y <b>sobrescribe</b> {@link #getEsCaliente()}: cuando alguien
 * llama a ese método sobre un {@code ArticuloCafeteria} que en realidad es una
 * Bebida, Java ejecuta esta versión y no la del padre (<b>polimorfismo</b>, o
 * "enlace dinámico").
 */
public class Bebida extends ArticuloCafeteria {

	/** true si la bebida se sirve caliente, false si es fría. */
	private Boolean esCaliente;

	/**
	 * Crea una bebida.
	 *
	 * @param nombre nombre de la bebida
	 * @param precio precio unitario
	 * @param esCaliente true si es caliente
	 */
	public Bebida(String nombre, float precio, Boolean esCaliente) {
		// Se inicializa la parte heredada con el constructor de ArticuloCafeteria.
		super(nombre, precio);
		this.esCaliente = esCaliente;
	}

	/**
	 * Indica si la bebida es caliente (sobrescribe el valor por defecto "false" del padre).
	 *
	 * @return true si es caliente
	 */
	@Override
	public Boolean getEsCaliente() {
		return esCaliente;
	}

	/**
	 * Texto de la bebida: el del artículo más si es caliente o fría.
	 *
	 * @return descripción de la bebida
	 */
	@Override
	public String toString() {
		// Ternario: según esCaliente se escribe "caliente" o "fría" (el Boolean se "desenvuelve" automáticamente a boolean).
		return super.toString() + " | bebida " + (esCaliente ? "caliente" : "fría");
	}
}

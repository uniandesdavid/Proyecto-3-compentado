package tiendas;

/**
 * Comida ligera de la cafetería (galletas, sándwich, barra de cereal...) que puede contener alérgenos.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. {@link Cafeteria#consultarAlergenos(String[])}
 * la reconoce con {@code instanceof} para reunir los alérgenos de un pedido; también la usan la
 * persistencia y la interfaz gráfica.
 * <p>
 * Concepto de POO: <b>hereda</b> de {@link ArticuloCafeteria} y <b>sobrescribe</b>
 * {@link #getAlergenos()}, que en el padre devuelve un arreglo vacío (<b>polimorfismo</b>).
 */
public class Snack extends ArticuloCafeteria {

	/** Lista de alérgenos que contiene (por ejemplo "gluten", "maní", "lactosa"). */
	private String[] alergenos;

	/**
	 * Crea un snack.
	 *
	 * @param nombre nombre del snack
	 * @param precio precio unitario
	 * @param alergenos alérgenos que contiene
	 */
	public Snack(String nombre, float precio, String[] alergenos) {
		// Inicializa la parte heredada (nombre, precio, inventario) con el constructor del padre.
		super(nombre, precio);
		// Se guarda la referencia al arreglo recibido (no se copia).
		this.alergenos = alergenos;
	}

	/**
	 * Devuelve los alérgenos del snack.
	 *
	 * @return arreglo de alérgenos
	 */
	@Override
	public String[] getAlergenos() {
		return alergenos;
	}

	/**
	 * Texto del snack: el del artículo más sus alérgenos.
	 *
	 * @return descripción del snack
	 */
	@Override
	public String toString() {
		// String.join une los elementos del arreglo en un solo texto, separados por ", ".
		return super.toString() + " | alérgenos: " + String.join(", ", alergenos);
	}
}

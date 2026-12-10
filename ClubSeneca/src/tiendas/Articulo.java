// Paquete "tiendas": agrupa todo lo que el club vende (artículos de la tienda y de la cafetería) y los registros de venta.
package tiendas;

// HashMap: diccionario clave -> valor basado en una tabla hash (no garantiza orden de recorrido).
import java.util.HashMap;
// LinkedHashMap: como HashMap, pero recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// Map: interfaz general de los diccionarios; aquí se usa por su tipo interno Map.Entry (pareja clave-valor).
import java.util.Map;

// Excepción propia del proyecto que se lanza cuando se piden más unidades de las que hay.
import excepciones.InventarioInsuficienteException;

/**
 * Artículo genérico que el club puede vender y guardar en inventario.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. Guarda el nombre, el precio, cuántas
 * unidades hay en total (disponibilidad) y en qué lugares están guardadas esas
 * unidades (ubicaciones, por ejemplo "Bodega" o un estante).
 * <p>
 * Concepto de POO: es una <b>clase abstracta</b> ({@code abstract}): no se puede
 * hacer {@code new Articulo(...)}; solo sirve como "molde común" para sus
 * subclases. De ella heredan {@link ArticuloTienda} (productos de la tienda) y
 * {@link ArticuloCafeteria} (productos de la cafetería, que a su vez es abstracta
 * y tiene como hijas a {@link Bebida} y {@link Snack}). Así toda la lógica de
 * inventario (abastecer, descontar, mover unidades) se escribe una sola vez aquí
 * y la reutilizan todas las subclases (herencia).
 * <p>
 * La usan {@link Tienda} y {@link Cafeteria} (que administran el inventario), las
 * ventas ({@link VentaTienda}, {@link VentaCafeteria}), la persistencia en JSON y
 * la interfaz gráfica.
 */
public abstract class Articulo {

	/** Nombre de la ubicación por defecto: toda mercancía nueva entra primero a la bodega. "static final" la vuelve una constante compartida por toda la clase. */
	public static final String UBICACION_BODEGA = "Bodega";

	/** Nombre del artículo; también sirve (en minúsculas) como clave en los inventarios. "protected" deja que las subclases lo lean directamente. */
	protected String nombre;
	/** Precio unitario de venta, en pesos. */
	protected float precio;
	/** Total de unidades disponibles, sumando todas las ubicaciones. */
	protected int disponibilidad;
	/** Unidades por ubicación: clave = nombre del lugar (p. ej. "Bodega"), valor = cuántas unidades hay allí. */
	protected HashMap<String, Integer> ubicaciones;
	/** Nombre de usuario de quien sugirió el artículo (si llegó como sugerencia); puede ser null. */
	protected String sugeridoPor;

	/**
	 * Constructor común para todas las subclases (se invoca con {@code super(nombre, precio)}).
	 * El artículo empieza sin unidades y sin ubicaciones.
	 *
	 * @param nombre nombre del artículo
	 * @param precio precio unitario
	 */
	public Articulo(String nombre, float precio) {
		// "this.nombre" es el atributo; "nombre" a secas es el parámetro.
		this.nombre = nombre;
		this.precio = precio;
		// Un artículo recién creado no tiene unidades: hay que abastecerlo.
		this.disponibilidad = 0;
		// Se usa LinkedHashMap (que es un HashMap, por herencia) para que las ubicaciones se recorran en el orden en que se agregaron.
		this.ubicaciones = new LinkedHashMap<>();
	}

	/**
	 * Devuelve quién sugirió el artículo.
	 *
	 * @return nombre de usuario del que lo sugirió, o null si nadie
	 */
	public String getSugeridoPor() {
		return sugeridoPor;
	}

	/**
	 * Guarda quién sugirió el artículo.
	 *
	 * @param sugeridoPor nombre de usuario de quien lo sugiere
	 */
	public void setSugeridoPor(String sugeridoPor) {
		this.sugeridoPor = sugeridoPor;
	}

	/**
	 * Devuelve el nombre del artículo.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Devuelve el precio unitario.
	 *
	 * @return el precio
	 */
	public float getPrecio() {
		return precio;
	}

	/**
	 * Devuelve el total de unidades disponibles (sumando todas las ubicaciones).
	 *
	 * @return unidades disponibles
	 */
	public int getDisponibilidad() {
		return disponibilidad;
	}

	/**
	 * Indica si el artículo se quedó sin unidades.
	 *
	 * @return true si la disponibilidad es 0
	 */
	public Boolean estaAgotado() {
		// La comparación da un boolean primitivo; Java lo "envuelve" automáticamente en Boolean (autoboxing).
		return disponibilidad == 0;
	}

	/**
	 * Agrega unidades nuevas al inventario. Toda unidad nueva entra a la bodega.
	 *
	 * @param cantidad unidades que llegan
	 * @throws IllegalArgumentException si la cantidad es cero o negativa
	 */
	public void abastecer(int cantidad) {

		// Regla de negocio: no tiene sentido abastecer 0 o menos unidades.
		if (cantidad <= 0) {
			// IllegalArgumentException es una excepción estándar de Java (no chequeada) para argumentos inválidos.
			throw new IllegalArgumentException(
					"La cantidad debe ser positiva");
		}

		// Map.merge: si "Bodega" no existe la crea con "cantidad"; si existe, combina el valor viejo y el nuevo con Integer::sum (los suma).
		// Integer::sum es una referencia a método: equivale a la lambda (a, b) -> a + b.
		ubicaciones.merge(
				UBICACION_BODEGA, cantidad, Integer::sum);

		// El total también crece en la misma cantidad.
		disponibilidad += cantidad;
	}

	/**
	 * Saca unidades del inventario (por ejemplo, al venderlas). Las unidades se
	 * van tomando de las ubicaciones en orden: primero de la primera ubicación
	 * registrada, y si no alcanza, de la siguiente, y así sucesivamente.
	 *
	 * @param cantidad unidades que se retiran
	 * @throws IllegalArgumentException si la cantidad es cero o negativa
	 * @throws InventarioInsuficienteException si se piden más unidades de las disponibles
	 */
	public void descontar(int cantidad)
			throws InventarioInsuficienteException {

		// Validación: la cantidad debe ser positiva.
		if (cantidad <= 0) {
			throw new IllegalArgumentException(
					"La cantidad debe ser positiva");
		}

		// Regla de stock: no se puede vender más de lo que hay. Es una excepción chequeada: quien llame debe atenderla.
		if (cantidad > disponibilidad) {
			throw new InventarioInsuficienteException(
					"Inventario insuficiente de " + nombre);
		}

		// Unidades que todavía falta sacar.
		int pendiente = cantidad;

		// entrySet() devuelve las parejas (ubicación, unidades); Map.Entry permite leer la clave/valor y modificar el valor en el mapa.
		for (Map.Entry<String, Integer> ubicacion
				: ubicaciones.entrySet()) {

			// Math.min devuelve el menor de dos números: se saca lo que falta o, si no alcanza, todo lo que hay en esta ubicación.
			int sacar = Math.min(
					pendiente, ubicacion.getValue());

			// setValue cambia el valor de esa entrada directamente dentro del mapa.
			ubicacion.setValue(
					ubicacion.getValue() - sacar);

			// Ya se sacaron "sacar" unidades; falta el resto.
			pendiente -= sacar;

			// Si ya no falta nada, "break" termina el ciclo antes de recorrer las demás ubicaciones.
			if (pendiente == 0) {
				break;
			}
		}

		// Se actualiza el total de unidades.
		disponibilidad -= cantidad;
	}

	/**
	 * Cuenta cuántas unidades hay en una ubicación concreta.
	 *
	 * @param ubicacion nombre del lugar
	 * @return unidades en ese lugar (0 si el lugar no está registrado)
	 */
	public int getUnidadesEn(String ubicacion) {
		// getOrDefault devuelve el valor de la clave o, si la clave no existe, el valor por defecto (0).
		return ubicaciones.getOrDefault(ubicacion, 0);
	}

	/**
	 * Traslada unidades de un lugar a otro (por ejemplo, de la bodega a un
	 * estante). La disponibilidad total no cambia, solo su distribución.
	 *
	 * @param origen lugar del que salen las unidades
	 * @param destino lugar al que llegan (se crea si no existía)
	 * @param cantidad unidades que se mueven
	 * @throws InventarioInsuficienteException si la cantidad no es positiva o si en el origen no hay suficientes unidades
	 */
	public void moverUnidades(String origen, String destino, int cantidad) throws InventarioInsuficienteException {
		// "||" (o lógico) es de cortocircuito: si la primera condición es verdadera ya no evalúa la segunda.
		if (cantidad <= 0 || getUnidadesEn(origen) < cantidad) {
			throw new InventarioInsuficienteException("Solo hay " + getUnidadesEn(origen) + " unidades de " + nombre + " en " + origen);
		}
		// put reemplaza el valor de la clave (o la crea): el origen pierde unidades...
		ubicaciones.put(origen, getUnidadesEn(origen) - cantidad);
		// ...y el destino las gana (si no existía, getUnidadesEn da 0 y se crea con "cantidad").
		ubicaciones.put(destino, getUnidadesEn(destino) + cantidad);
	}

	/**
	 * Devuelve el mapa de ubicaciones (la referencia real, no una copia).
	 *
	 * @return mapa ubicación -> unidades
	 */
	public HashMap<String, Integer> getUbicaciones() {
		return ubicaciones;
	}

	/**
	 * Reemplaza todas las ubicaciones (lo usa sobre todo la persistencia al
	 * cargar los datos guardados) y recalcula la disponibilidad total.
	 *
	 * @param ubicaciones mapa ubicación -> unidades
	 */
	public void setUbicaciones(HashMap<String, Integer> ubicaciones) {
		// Se guarda una copia en un LinkedHashMap nuevo, para no compartir el mapa que llegó por parámetro.
		this.ubicaciones = new LinkedHashMap<>(ubicaciones);
		// Stream: values() da las cantidades; mapToInt las pasa de Integer a int (Integer::intValue) y sum() las suma todas.
		this.disponibilidad = ubicaciones.values().stream().mapToInt(Integer::intValue).sum();
	}

	/**
	 * Texto legible del artículo con precio, disponibilidad y ubicaciones.
	 * {@code @Override} indica que se sobrescribe el {@code toString} heredado de Object.
	 *
	 * @return descripción del artículo
	 */
	@Override
	public String toString() {
		// Operador ternario "condición ? a : b": si está agotado añade " (AGOTADO)", si no, nada. El mapa se imprime con su propio toString ({Bodega=5}).
		return nombre + " | precio: " + precio + " | disponibilidad: " + disponibilidad + (estaAgotado() ? " (AGOTADO)" : "")
				+ " | ubicaciones: " + ubicaciones;
	}
}

// Paquete de las gráficas: calcula los datos que luego dibuja la interfaz con JFreeChart.
package graficas;

// ArrayList: lista que crece según se agregan elementos.
import java.util.ArrayList;
// LinkedHashMap: mapa (clave → valor) que recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// List: interfaz de colección ordenada.
import java.util.List;

/**
 * Datos listos para dibujar una gráfica de barras o de líneas: título, nombres de los ejes, categorías del eje X
 * y una o varias series de valores.
 * <p>
 * Estructura: {@code categorias} es la lista de etiquetas del eje X (por ejemplo "Victorias", "Derrotas" o las
 * semanas). {@code series} asocia el nombre de cada serie (por ejemplo "Recaudo") con su lista de valores; el
 * valor en la posición {@code i} de cada serie corresponde a la categoría {@code i}. Se usa un
 * {@link LinkedHashMap} para que las series salgan en la leyenda en el mismo orden en que se agregaron.
 * <p>
 * Papel en el diseño: es una clase del <b>modelo</b> que sirve de "paquete de datos" entre {@link CentralGraficas}
 * (que la llena) y la interfaz (paquete {@code interfazgrafica.graficas}, que la convierte en un dataset de
 * JFreeChart). Así el modelo no depende de la biblioteca de gráficas.
 * <p>
 * Conceptos de POO: <b>encapsulamiento</b>; los getters de colecciones devuelven <b>copias</b> para que nadie
 * pueda modificar los datos internos desde fuera.
 */
public class DatosGrafica {

	/** Título que se muestra encima de la gráfica. */
	private String titulo;
	/** Texto del eje horizontal (X). */
	private String etiquetaEjeX;
	/** Texto del eje vertical (Y). */
	private String etiquetaEjeY;
	/** Etiquetas del eje X, en orden. */
	private List<String> categorias;
	/** Nombre de cada serie → lista de valores (uno por categoría), en orden de inserción. */
	private LinkedHashMap<String, List<Double>> series;

	/**
	 * Crea una gráfica vacía (sin categorías ni series) con su título y sus ejes.
	 *
	 * @param titulo       título de la gráfica
	 * @param etiquetaEjeX texto del eje X
	 * @param etiquetaEjeY texto del eje Y
	 */
	public DatosGrafica(String titulo, String etiquetaEjeX, String etiquetaEjeY) {
		// Guarda los textos recibidos.
		this.titulo = titulo;
		this.etiquetaEjeX = etiquetaEjeX;
		this.etiquetaEjeY = etiquetaEjeY;
		// Empieza sin categorías y sin series.
		this.categorias = new ArrayList<>();
		this.series = new LinkedHashMap<>();
	}

	/** @return el título de la gráfica */
	public String getTitulo() {
		return titulo;
	}

	/** @return el texto del eje X */
	public String getEtiquetaEjeX() {
		return etiquetaEjeX;
	}

	/** @return el texto del eje Y */
	public String getEtiquetaEjeY() {
		return etiquetaEjeY;
	}

	/**
	 * @return una copia de la lista de categorías (modificarla no cambia esta gráfica)
	 */
	public List<String> getCategorias() {
		// new ArrayList<>(lista) crea una lista nueva con los mismos elementos.
		return new ArrayList<>(categorias);
	}

	/**
	 * @return una copia "profunda" de las series: mapa nuevo y listas nuevas, en el mismo orden
	 */
	public LinkedHashMap<String, List<Double>> getSeries() {
		// Mapa nuevo que mantendrá el orden de inserción.
		LinkedHashMap<String, List<Double>> copia = new LinkedHashMap<>();
		// keySet devuelve las claves (nombres de las series); en un LinkedHashMap salen en orden de inserción.
		for (String serie : series.keySet()) {
			// put guarda en la copia una lista nueva con los valores de la serie (get devuelve la lista original).
			copia.put(serie, new ArrayList<>(series.get(serie)));
		}
		return copia;
	}

	/**
	 * Agrega una etiqueta al final del eje X.
	 *
	 * @param categoria etiqueta de la categoría
	 */
	public void agregarCategoria(String categoria) {
		categorias.add(categoria);
	}

	/**
	 * Agrega un valor al final de una serie; si la serie no existe todavía, la crea.
	 *
	 * @param serie nombre de la serie
	 * @param valor valor numérico (se guarda como Double)
	 */
	public void agregarValor(String serie, double valor) {
		// computeIfAbsent: si la clave no está, ejecuta la lambda (clave -> new ArrayList<>()) para crear la lista y
		// la guarda; en ambos casos devuelve la lista de esa serie, a la que add le agrega el valor.
		// El double se convierte solo en Double (autoboxing) al guardarlo en la lista.
		series.computeIfAbsent(serie, clave -> new ArrayList<>()).add(valor);
	}

	/**
	 * Indica si la gráfica no tiene datos; la interfaz lo usa para mostrar un mensaje en vez de una gráfica vacía.
	 *
	 * @return {@code true} si no hay ninguna categoría
	 */
	public Boolean estaVacia() {
		return categorias.isEmpty();
	}
}

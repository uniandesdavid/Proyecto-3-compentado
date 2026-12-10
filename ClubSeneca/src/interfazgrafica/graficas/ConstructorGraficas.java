// Paquete de la parte gráfica (Swing + JFreeChart) de la sección de gráficas estadísticas.
package interfazgrafica.graficas;

// BasicStroke define el grosor del trazo de líneas y contornos.
import java.awt.BasicStroke;
// Color representa un color RGB.
import java.awt.Color;
// Font describe un tipo de letra.
import java.awt.Font;
// Paint es la interfaz de todo lo que puede "pintar" un área (un Color es un Paint).
import java.awt.Paint;
// Rectangle es un rectángulo; aquí sirve como forma del cuadrito de la leyenda.
import java.awt.Rectangle;
// Ellipse2D es una elipse geométrica; aquí, el círculo de cada punto en la gráfica de líneas.
import java.awt.geom.Ellipse2D;
// DecimalFormat da formato a números con un patrón (por ejemplo "0.#": como máximo un decimal).
import java.text.DecimalFormat;
// NumberFormat da formato a números según el país (separador de miles, porcentajes...).
import java.text.NumberFormat;
// HashMap es un diccionario clave -> valor sin orden garantizado.
import java.util.HashMap;
// LinkedHashMap es un diccionario que recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// List es la interfaz de listas ordenadas.
import java.util.List;
// Locale identifica un idioma y país (por ejemplo "es-CO", español de Colombia).
import java.util.Locale;
// Map es la interfaz general de los diccionarios clave -> valor.
import java.util.Map;

// ChartFactory: métodos estáticos de JFreeChart que crean gráficas completas (pastel, barras, líneas) con un estilo por defecto.
import org.jfree.chart.ChartFactory;
// JFreeChart es el objeto "gráfica": contiene título, leyenda y el plot (la zona de dibujo).
import org.jfree.chart.JFreeChart;
// CategoryAxis es el eje de categorías (eje X de barras y líneas: meses, equipos...).
import org.jfree.chart.axis.CategoryAxis;
// NumberAxis es el eje numérico (eje Y: valores).
import org.jfree.chart.axis.NumberAxis;
// BlockBorder es el borde de los bloques de la gráfica, como el marco de la leyenda.
import org.jfree.chart.block.BlockBorder;
// StandardCategoryItemLabelGenerator genera el texto que aparece sobre cada barra o punto.
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
// StandardPieSectionLabelGenerator genera el texto de cada porción del pastel y de su leyenda.
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
// CategoryPlot es la zona de dibujo de gráficas por categorías (barras y líneas), con sus ejes.
import org.jfree.chart.plot.CategoryPlot;
// PiePlot es la zona de dibujo de una gráfica de pastel.
import org.jfree.chart.plot.PiePlot;
// BarRenderer es el "renderizador" que dibuja cada barra de un CategoryPlot.
import org.jfree.chart.renderer.category.BarRenderer;
// CategoryItemRenderer es la interfaz común de los renderizadores de categorías.
import org.jfree.chart.renderer.category.CategoryItemRenderer;
// LineAndShapeRenderer dibuja líneas que unen puntos (y las formas de esos puntos).
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
// StandardBarPainter pinta las barras con color plano (sin el degradado brillante por defecto).
import org.jfree.chart.renderer.category.StandardBarPainter;
// LegendTitle es la leyenda de la gráfica (qué color corresponde a cada serie).
import org.jfree.chart.title.LegendTitle;
// RectangleInsets son márgenes (arriba, izquierda, abajo, derecha) en JFreeChart.
import org.jfree.chart.ui.RectangleInsets;
// CategoryDataset es la interfaz de datos por categorías: filas = series, columnas = categorías.
import org.jfree.data.category.CategoryDataset;
// DefaultCategoryDataset es la implementación estándar de CategoryDataset, donde se agregan valores.
import org.jfree.data.category.DefaultCategoryDataset;
// DefaultPieDataset guarda los datos de un pastel: una clave (nombre de porción) y su valor.
import org.jfree.data.general.DefaultPieDataset;
// PieDataset es la interfaz de datos de pastel.
import org.jfree.data.general.PieDataset;

// DatosGrafica (paquete del modelo de gráficas) trae título, etiquetas de ejes, categorías y series ya calculadas.
import graficas.DatosGrafica;

/**
 * Convierte los datos calculados por el modelo ({@link DatosGrafica}) en gráficas de JFreeChart
 * (pastel, barras, líneas y barras agrupadas) y les aplica el estilo visual del proyecto.
 * <p>
 * Rol en el diseño: puente entre el modelo y la vista. El modelo de gráficas no sabe nada de
 * JFreeChart; esta clase traduce sus categorías y series a los "datasets" de la librería. La usa
 * {@link PantallaGraficas}.
 * <p>
 * Conceptos de POO: <b>encapsulamiento</b> del estilo en un método privado; <b>clases anónimas</b>
 * que heredan de clases de JFreeChart y <b>sobrescriben</b> métodos ({@code BarRenderer},
 * {@code StandardPieSectionLabelGenerator}); <b>pattern matching</b> con {@code instanceof} para
 * tratar distinto cada tipo de plot (<b>polimorfismo</b>: {@code getPlot()} devuelve el tipo general).
 */
public class ConstructorGraficas {

	/**
	 * Crea una gráfica de pastel con la primera serie de los datos.
	 *
	 * @param datos título, categorías (porciones) y series; solo se usa la primera serie
	 * @return la gráfica de pastel con el estilo del proyecto
	 */
	public JFreeChart crearPastel(DatosGrafica datos) {
		// Se leen los datos del modelo mediante sus getters (encapsulamiento).
		String titulo = datos.getTitulo();
		List<String> categorias = datos.getCategorias();
		// Cada serie es un nombre -> lista de valores, uno por categoría.
		LinkedHashMap<String, List<Double>> series = datos.getSeries();
		// Dataset de pastel cuyas claves son textos; el operador diamante <> deduce <String>.
		DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
		// Un pastel muestra una sola serie: se toma la primera (values().iterator().next()).
		// Si no hay series, List.of() da una lista inmutable vacía para no fallar.
		List<Double> valores = series.isEmpty() ? List.of() : series.values().iterator().next();
		// Una porción por categoría.
		for (int i = 0; i < categorias.size(); i++) {
			// setValue(clave, valor) agrega la porción; si faltan valores se usa 0 (ternario).
			dataset.setValue(categorias.get(i), i < valores.size() ? valores.get(i) : 0);
		}
		// createPieChart(título, datos, ¿leyenda?, ¿tooltips?, ¿URLs?) crea la gráfica completa.
		JFreeChart grafica = ChartFactory.createPieChart(titulo, dataset, true, true, false);
		// Se aplican colores y fuentes del proyecto.
		aplicarEstilo(grafica);
		return grafica;
	}

	/**
	 * Crea una gráfica de barras verticales.
	 *
	 * @param datos título, etiquetas de ejes, categorías y series
	 * @return la gráfica de barras con el estilo del proyecto
	 */
	public JFreeChart crearBarras(DatosGrafica datos) {
		// Datos del modelo: título, nombres de los ejes, categorías y series.
		String titulo = datos.getTitulo();
		String ejeX = datos.getEtiquetaEjeX();
		String ejeY = datos.getEtiquetaEjeY();
		List<String> categorias = datos.getCategorias();
		LinkedHashMap<String, List<Double>> series = datos.getSeries();
		// Dataset de categorías: cada valor se identifica por (serie, categoría).
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();
		// keySet devuelve los nombres de las series en el orden de inserción (porque es LinkedHashMap).
		for (String serie : series.keySet()) {
			// get(serie) devuelve la lista de valores de esa serie.
			List<Double> valores = series.get(serie);
			// Se recorre mientras haya categoría Y valor, para no salirse de ninguna de las dos listas.
			for (int i = 0; i < categorias.size() && i < valores.size(); i++) {
				// addValue(valor, fila = serie, columna = categoría).
				dataset.addValue(valores.get(i), serie, categorias.get(i));
			}
		}
		// createBarChart(título, etiqueta eje X, etiqueta eje Y, datos) crea una gráfica de barras verticales.
		JFreeChart grafica = ChartFactory.createBarChart(titulo, ejeX, ejeY, dataset);
		aplicarEstilo(grafica);
		return grafica;
	}

	/**
	 * Crea una gráfica de líneas (una línea por serie).
	 *
	 * @param datos título, etiquetas de ejes, categorías y series
	 * @return la gráfica de líneas con el estilo del proyecto
	 */
	public JFreeChart crearLineas(DatosGrafica datos) {
		// Datos del modelo.
		String titulo = datos.getTitulo();
		String ejeX = datos.getEtiquetaEjeX();
		String ejeY = datos.getEtiquetaEjeY();
		List<String> categorias = datos.getCategorias();
		LinkedHashMap<String, List<Double>> series = datos.getSeries();
		// Mismo llenado del dataset que en crearBarras: (valor, serie, categoría).
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();
		for (String serie : series.keySet()) {
			List<Double> valores = series.get(serie);
			for (int i = 0; i < categorias.size() && i < valores.size(); i++) {
				dataset.addValue(valores.get(i), serie, categorias.get(i));
			}
		}
		// createLineChart crea una gráfica de líneas; usa un LineAndShapeRenderer.
		JFreeChart grafica = ChartFactory.createLineChart(titulo, ejeX, ejeY, dataset);
		aplicarEstilo(grafica);
		return grafica;
	}

	/**
	 * Crea una gráfica de barras agrupadas: en cada categoría aparece una barra por serie, una al lado de la otra.
	 *
	 * @param datos título, etiquetas de ejes, categorías y varias series
	 * @return la gráfica de barras agrupadas con el estilo del proyecto
	 */
	public JFreeChart crearBarrasAgrupadas(DatosGrafica datos) {
		// Datos del modelo.
		String titulo = datos.getTitulo();
		String ejeX = datos.getEtiquetaEjeX();
		String ejeY = datos.getEtiquetaEjeY();
		List<String> categorias = datos.getCategorias();
		LinkedHashMap<String, List<Double>> series = datos.getSeries();
		// Llenado del dataset igual que en las otras gráficas de categorías.
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();
		for (String serie : series.keySet()) {
			List<Double> valores = series.get(serie);
			for (int i = 0; i < categorias.size() && i < valores.size(); i++) {
				dataset.addValue(valores.get(i), serie, categorias.get(i));
			}
		}
		// createBarChart con varias series dibuja las barras de cada categoría agrupadas lado a lado.
		JFreeChart grafica = ChartFactory.createBarChart(titulo, ejeX, ejeY, dataset);
		aplicarEstilo(grafica);
		return grafica;
	}

	/**
	 * Aplica el estilo visual del proyecto a cualquier gráfica: fondo blanco, fuentes, leyenda sin
	 * marco, colores fijos por nombre de serie o categoría, etiquetas de valor y formato de números.
	 * Distingue entre pastel, líneas y barras.
	 *
	 * @param grafica gráfica recién creada por {@link ChartFactory}; se modifica en el lugar
	 */
	private void aplicarEstilo(JFreeChart grafica) {
		// Paleta de colores local de las gráficas.
		Color fondo = new Color(0xFFFFFF);
		Color cuadricula = new Color(0xE2E8F0);
		Color ejes = new Color(0x94A3B8);
		Color texto = new Color(0x0F172A);
		Color etiquetasEjes = new Color(0x475569);
		Color marcas = new Color(0x64748B);
		Color azul = new Color(0x2563EB);
		// Diccionario nombre -> color: así una misma serie (por ejemplo "Victorias") siempre sale del mismo color.
		Map<String, Color> colores = new HashMap<>();
		// Verde para lo positivo.
		colores.put("Victorias", new Color(0x16A34A));
		colores.put("Mensualidades", new Color(0x16A34A));
		colores.put("Impacto neto", new Color(0x16A34A));
		// Rojo para derrotas.
		colores.put("Derrotas", new Color(0xDC2626));
		// Gris para empates y descuentos.
		colores.put("Empates", new Color(0x8A97AB));
		colores.put("Descuentos de bonos", new Color(0x8A97AB));
		// Azul para tienda y recaudo.
		colores.put("Tienda", azul);
		colores.put("Recaudo", azul);
		// Morado para cafetería, asistencia y premios.
		colores.put("Cafetería", new Color(0x7C3AED));
		colores.put("Asistencia (%)", new Color(0x7C3AED));
		colores.put("Premios en efectivo", new Color(0x7C3AED));
		// getIntegerInstance da un formato de números enteros; con Locale "es-CO" usa el punto como separador de miles (1.234.567).
		NumberFormat miles = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
		// Fondo blanco de toda la gráfica, suavizado activado y 6 px de margen alrededor.
		grafica.setBackgroundPaint(fondo);
		grafica.setAntiAlias(true);
		grafica.setPadding(new RectangleInsets(6, 6, 6, 6));
		// getTitle devuelve el título (TextTitle) o null si la gráfica no tiene; se comprueba antes de usarlo.
		if (grafica.getTitle() != null) {
			grafica.getTitle().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			// setPaint fija el color del texto del título.
			grafica.getTitle().setPaint(texto);
		}
		// getLegend devuelve la leyenda o null si se creó sin leyenda.
		LegendTitle leyenda = grafica.getLegend();
		if (leyenda != null) {
			// Fuente y color de cada elemento de la leyenda, fondo blanco y sin marco (BlockBorder.NONE).
			leyenda.setItemFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			leyenda.setItemPaint(texto);
			leyenda.setBackgroundPaint(fondo);
			leyenda.setFrame(BlockBorder.NONE);
		}
		// Pattern matching con instanceof: si el plot es un PiePlot, además de comprobarlo lo guarda ya convertido
		// en la variable "pastel". <?> es un comodín: no importa el tipo de las claves.
		if (grafica.getPlot() instanceof PiePlot<?> pastel) {
			// Fondo blanco, sin contorno del área de dibujo y sin sombra bajo el pastel.
			pastel.setBackgroundPaint(fondo);
			pastel.setOutlineVisible(false);
			pastel.setShadowPaint(null);
			// setIgnoreZeroValues(false): las porciones con valor 0 siguen apareciendo en la leyenda.
			pastel.setIgnoreZeroValues(false);
			// getKeys devuelve las claves (nombres de porción) del dataset.
			for (Object clave : pastel.getDataset().getKeys()) {
				// setSectionPaint asigna el color de la porción. getOrDefault devuelve el color del diccionario o azul si no está.
				// El cast a Comparable<?> se necesita porque getKeys devuelve una lista sin tipo concreto.
				pastel.setSectionPaint((Comparable<?>) clave, colores.getOrDefault(clave.toString(), azul));
			}
			// Contorno blanco de 1.5 px entre porciones, para separarlas visualmente.
			pastel.setSectionOutlinesVisible(true);
			pastel.setDefaultSectionOutlinePaint(fondo);
			pastel.setDefaultSectionOutlineStroke(new BasicStroke(1.5f));
			// setSimpleLabels(true) dibuja las etiquetas dentro de las porciones, sin líneas que las conecten.
			pastel.setSimpleLabels(true);
			// Generador de etiquetas: "{2}" es el porcentaje de la porción. Se usa una clase anónima que hereda
			// del generador estándar y sobrescribe generateSectionLabel para ocultar las porciones con valor 0.
			pastel.setLabelGenerator(new StandardPieSectionLabelGenerator("{2}") {
				/**
				 * Devuelve el texto de la porción, o {@code null} (sin etiqueta) si su valor es cero o no existe.
				 *
				 * @param dataset datos del pastel
				 * @param clave   nombre de la porción
				 * @return el porcentaje como texto, o {@code null}
				 */
				@Override
				public String generateSectionLabel(PieDataset dataset, Comparable clave) {
					// getValue devuelve el número de esa porción (Number es la superclase de Double, Integer...).
					Number valor = dataset.getValue(clave);
					// Si no hay valor o es 0 no se dibuja etiqueta; si no, se usa el comportamiento del padre (super).
					return valor == null || valor.doubleValue() == 0 ? null : super.generateSectionLabel(dataset, clave);
				}
			});
			// Etiquetas en negrita blanca, sin fondo, sin contorno y sin sombra (null desactiva cada uno).
			pastel.setLabelFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			pastel.setLabelPaint(Color.WHITE);
			pastel.setLabelBackgroundPaint(null);
			pastel.setLabelOutlinePaint(null);
			pastel.setLabelShadowPaint(null);
			// Cuadrito de 9x9 px como símbolo de cada elemento de la leyenda.
			pastel.setLegendItemShape(new Rectangle(0, 0, 9, 9));
			// Texto de la leyenda: "{0} ({1})" = nombre (valor). El valor usa el formato de miles y el porcentaje
			// (que aquí no se muestra) usa getPercentInstance.
			pastel.setLegendLabelGenerator(new StandardPieSectionLabelGenerator("{0} ({1})", miles, NumberFormat.getPercentInstance()));
			// return termina el método: el resto es solo para barras y líneas.
			return;
		}
		// Pattern matching negado: si el plot NO es un CategoryPlot se sale; si lo es, queda disponible como "plano".
		if (!(grafica.getPlot() instanceof CategoryPlot plano)) {
			return;
		}
		// Fondo blanco, sin contorno, líneas horizontales de la cuadrícula grises de 1 px y sin líneas verticales.
		plano.setBackgroundPaint(fondo);
		plano.setOutlineVisible(false);
		plano.setRangeGridlinePaint(cuadricula);
		plano.setRangeGridlineStroke(new BasicStroke(1f));
		plano.setDomainGridlinesVisible(false);
		// getDomainAxis es el eje de categorías (X) y getRangeAxis el de valores (Y). Este último se convierte
		// (cast) a NumberAxis para acceder a sus métodos numéricos.
		CategoryAxis ejeX = plano.getDomainAxis();
		NumberAxis ejeY = (NumberAxis) plano.getRangeAxis();
		// Deja un 12% de espacio libre arriba para que quepan las etiquetas sobre las barras más altas.
		ejeY.setUpperMargin(0.12);
		// Se recorren ambos ejes como su superclase común Axis (polimorfismo) para darles el mismo estilo.
		for (org.jfree.chart.axis.Axis eje : new org.jfree.chart.axis.Axis[] { ejeX, ejeY }) {
			// Fuente y color del nombre del eje.
			eje.setLabelFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			eje.setLabelPaint(etiquetasEjes);
			// Fuente y color de las marcas (los valores o categorías junto al eje).
			eje.setTickLabelFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
			eje.setTickLabelPaint(marcas);
			// Color de la línea del eje y de las rayitas de cada marca.
			eje.setAxisLinePaint(ejes);
			eje.setTickMarkPaint(ejes);
		}
		// Datos y renderizador actuales del plot.
		CategoryDataset dataset = plano.getDataset();
		CategoryItemRenderer renderer = plano.getRenderer();
		// Si el renderizador es de líneas (gráfica de líneas), se configura y se termina.
		if (renderer instanceof LineAndShapeRenderer lineas) {
			// Formato con como máximo un decimal ("0.#": 3 -> "3", 3.25 -> "3.3").
			DecimalFormat formato = new DecimalFormat("0.#");
			ejeY.setNumberFormatOverride(formato);
			// Si el eje es de porcentaje de asistencia, el rango va de 0 a 105 (un poco más de 100 para las etiquetas).
			// Se escribe "texto".equals(variable) para evitar NullPointerException si la etiqueta fuera null.
			if ("Asistencia (%)".equals(ejeY.getLabel())) {
				ejeY.setRange(0, 105);
			} else {
				// En otros casos el eje no está obligado a empezar en 0: se ajusta a los datos.
				ejeY.setAutoRangeIncludesZero(false);
			}
			// Muestra la forma de cada punto con contorno blanco de 1.5 px.
			lineas.setDefaultShapesVisible(true);
			lineas.setDrawOutlines(true);
			lineas.setUseOutlinePaint(true);
			lineas.setDefaultOutlinePaint(Color.WHITE);
			lineas.setDefaultOutlineStroke(new BasicStroke(1.5f));
			// getRowCount es el número de series (filas del dataset). Se configura cada serie.
			for (int i = 0; i < dataset.getRowCount(); i++) {
				// Color según el nombre de la serie (getRowKey), azul por defecto.
				lineas.setSeriesPaint(i, colores.getOrDefault(dataset.getRowKey(i).toString(), azul));
				// Línea de 2 px.
				lineas.setSeriesStroke(i, new BasicStroke(2f));
				// Círculo de 9 px centrado en el punto (por eso empieza en -4.5, -4.5).
				lineas.setSeriesShape(i, new Ellipse2D.Double(-4.5, -4.5, 9, 9));
				lineas.setSeriesShapesFilled(i, true);
			}
			// Etiqueta sobre cada punto: "{2}" es el valor, con el formato de un decimal.
			lineas.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", formato));
			lineas.setDefaultItemLabelsVisible(true);
			lineas.setDefaultItemLabelFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
			lineas.setDefaultItemLabelPaint(texto);
			return;
		}
		// A partir de aquí se trata de una gráfica de barras.
		// createIntegerTickUnits hace que el eje Y solo muestre marcas en números enteros; los números usan separador de miles.
		ejeY.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		ejeY.setNumberFormatOverride(miles);
		// Indica si la gráfica tiene una sola serie (una barra por categoría).
		boolean unaSerie = dataset.getRowCount() == 1;
		// Renderizador propio: clase anónima que hereda de BarRenderer y sobrescribe getItemPaint, que JFreeChart
		// llama para saber de qué color pintar cada barra. Usa unaSerie, colores y dataset (variables locales
		// efectivamente finales capturadas por la clase anónima).
		BarRenderer barras = new BarRenderer() {
			/**
			 * Elige el color de una barra: con una sola serie, por el nombre de la categoría (si tiene color
			 * asignado); en otro caso, por el nombre de la serie.
			 *
			 * @param fila    índice de la serie
			 * @param columna índice de la categoría
			 * @return el color de la barra
			 */
			@Override
			public Paint getItemPaint(int fila, int columna) {
				// getColumnKey devuelve la categoría; containsKey pregunta si el diccionario tiene color para ella.
				if (unaSerie && colores.containsKey(dataset.getColumnKey(columna).toString())) {
					return colores.get(dataset.getColumnKey(columna).toString());
				}
				// Si no, color de la serie o azul por defecto.
				return colores.getOrDefault(dataset.getRowKey(fila).toString(), azul);
			}
		};
		// Barras planas, sin sombra ni contorno.
		barras.setBarPainter(new StandardBarPainter());
		barras.setShadowVisible(false);
		barras.setDrawBarOutline(false);
		// setItemMargin: 4% de espacio entre barras de una misma categoría; setMaximumBarWidth: como máximo 12% del ancho.
		barras.setItemMargin(0.04);
		barras.setMaximumBarWidth(0.12);
		// Color por serie (lo usa la leyenda; el color real de cada barra lo decide getItemPaint).
		for (int i = 0; i < dataset.getRowCount(); i++) {
			barras.setSeriesPaint(i, colores.getOrDefault(dataset.getRowKey(i).toString(), azul));
		}
		// Etiqueta con el valor sobre cada barra, formateado con separador de miles.
		barras.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", miles));
		barras.setDefaultItemLabelsVisible(true);
		barras.setDefaultItemLabelFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
		barras.setDefaultItemLabelPaint(texto);
		// setRenderer reemplaza el renderizador por defecto por el nuestro.
		plano.setRenderer(barras);
		// Con una sola serie la leyenda sobra (no hay nada que distinguir), así que se quita.
		if (unaSerie && leyenda != null) {
			grafica.removeLegend();
		}
	}
}

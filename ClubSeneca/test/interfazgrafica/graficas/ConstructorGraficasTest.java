package interfazgrafica.graficas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import graficas.DatosGrafica;
import interfazgrafica.BuscadorComponentes;

class ConstructorGraficasTest {

	private final ConstructorGraficas constructor = new ConstructorGraficas();

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	private DatosGrafica datos(String titulo, List<String> categorias, String serie, double... valores) {
		DatosGrafica datos = new DatosGrafica(titulo, "Eje X", "Eje Y");
		for (String categoria : categorias) {
			datos.agregarCategoria(categoria);
		}
		for (double valor : valores) {
			datos.agregarValor(serie, valor);
		}
		return datos;
	}

	@Test
	void pastelTieneUnaPorcionPorCategoriaConSuValor() {
		JFreeChart grafica = constructor.crearPastel(datos("Resultados", List.of("Victorias", "Derrotas", "Empates"), "Partidos", 2, 1, 1));
		PiePlot<?> plot = assertInstanceOf(PiePlot.class, grafica.getPlot());
		PieDataset<?> dataset = plot.getDataset();
		assertEquals(List.of("Victorias", "Derrotas", "Empates"), dataset.getKeys());
		assertEquals(2.0, dataset.getValue(0).doubleValue());
		assertEquals(1.0, dataset.getValue(1).doubleValue());
		assertEquals(1.0, dataset.getValue(2).doubleValue());
		assertEquals("Resultados", grafica.getTitle().getText());
	}

	@Test
	void barrasUsanUnRendererDeBarrasConUnValorPorCategoria() {
		JFreeChart grafica = constructor.crearBarras(datos("Goles por jugador", List.of("Ana", "Luis"), "goles", 5, 1));
		CategoryPlot plot = assertInstanceOf(CategoryPlot.class, grafica.getPlot());
		assertInstanceOf(BarRenderer.class, plot.getRenderer());
		CategoryDataset dataset = plot.getDataset();
		assertEquals(List.of("Ana", "Luis"), dataset.getColumnKeys());
		assertEquals(5.0, dataset.getValue("goles", "Ana").doubleValue());
		assertEquals(1.0, dataset.getValue("goles", "Luis").doubleValue());
		assertEquals("Eje X", plot.getDomainAxis().getLabel());
		assertEquals("Eje Y", plot.getRangeAxis().getLabel());
	}

	@Test
	void lineasUsanUnRendererDeLineasEnElOrdenDeLasSemanas() {
		JFreeChart grafica = constructor.crearLineas(datos("ELO semanal", List.of("Sem 1", "Sem 2", "Sem 3"), "ELO", 1000, 1016, 1008));
		CategoryPlot plot = assertInstanceOf(CategoryPlot.class, grafica.getPlot());
		assertInstanceOf(LineAndShapeRenderer.class, plot.getRenderer());
		CategoryDataset dataset = plot.getDataset();
		assertEquals(List.of("Sem 1", "Sem 2", "Sem 3"), dataset.getColumnKeys());
		assertEquals(1016.0, dataset.getValue("ELO", "Sem 2").doubleValue());
	}

	@Test
	void valoresEnCeroSeDibujanComoCeroYNoSeOmiten() {
		JFreeChart grafica = constructor.crearLineas(datos("Asistencia", List.of("Sem 1", "Sem 2"), "Asistencia (%)", 0, 0));
		CategoryDataset dataset = ((CategoryPlot) grafica.getPlot()).getDataset();
		assertEquals(2, dataset.getColumnCount());
		assertEquals(0.0, dataset.getValue("Asistencia (%)", "Sem 1").doubleValue());
		assertEquals(0.0, dataset.getValue("Asistencia (%)", "Sem 2").doubleValue());
	}

	@Test
	void barrasAgrupadasTienenUnaSeriePorRubroYUnaCategoriaPorTorneo() {
		DatosGrafica datos = new DatosGrafica("Finanzas de torneos", "Torneo", "Pesos");
		datos.agregarCategoria("Copa A");
		datos.agregarCategoria("Copa B");
		String[] series = { "Recaudo", "Premios en efectivo", "Descuentos de bonos", "Impacto neto" };
		double[][] valores = { { 140000, 60000 }, { 98000, 0 }, { 6000, 0 }, { 36000, 60000 } };
		for (int i = 0; i < series.length; i++) {
			for (double valor : valores[i]) {
				datos.agregarValor(series[i], valor);
			}
		}
		JFreeChart grafica = constructor.crearBarrasAgrupadas(datos);
		CategoryPlot plot = assertInstanceOf(CategoryPlot.class, grafica.getPlot());
		assertInstanceOf(BarRenderer.class, plot.getRenderer());
		CategoryDataset dataset = plot.getDataset();
		assertEquals(List.of(series), dataset.getRowKeys());
		assertEquals(List.of("Copa A", "Copa B"), dataset.getColumnKeys());
		assertEquals(36000.0, dataset.getValue("Impacto neto", "Copa A").doubleValue());
		assertEquals(0.0, dataset.getValue("Premios en efectivo", "Copa B").doubleValue());
	}
}

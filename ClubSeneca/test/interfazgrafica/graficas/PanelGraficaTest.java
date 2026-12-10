package interfazgrafica.graficas;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import graficas.DatosGrafica;
import interfazgrafica.BuscadorComponentes;
import interfazgrafica.componentes.EstadoVacio;

class PanelGraficaTest {

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	private JFreeChart grafica() {
		DatosGrafica datos = new DatosGrafica("Ingresos (sin impuestos)", "Día", "Pesos");
		datos.agregarCategoria("Lun");
		datos.agregarValor("Tienda", 50000);
		return new ConstructorGraficas().crearBarras(datos);
	}

	@Test
	void empiezaOcultoHastaQueHayaUnaGrafica() {
		assertFalse(new PanelGrafica().isVisible());
	}

	@Test
	void mostrarPoneLaGraficaEnPantallaConSuTitulo() {
		PanelGrafica panel = new PanelGrafica();
		JFreeChart grafica = grafica();
		panel.mostrar(grafica);
		assertTrue(panel.isVisible());
		assertSame(grafica, BuscadorComponentes.uno(panel, ChartPanel.class).getChart());
		assertTrue(BuscadorComponentes.textos(panel).contains("Ingresos"));
	}

	@Test
	void mostrarVacioCambiaLaGraficaPorElEstadoVacio() {
		PanelGrafica panel = new PanelGrafica();
		panel.mostrar(grafica());
		panel.mostrarVacio("Sin datos para los filtros elegidos");
		assertTrue(panel.isVisible());
		assertTrue(BuscadorComponentes.todos(panel, ChartPanel.class).isEmpty());
		EstadoVacio vacio = BuscadorComponentes.uno(panel, EstadoVacio.class);
		List<String> textos = BuscadorComponentes.textos(vacio);
		assertTrue(textos.contains("Sin datos para los filtros elegidos"));
		assertTrue(textos.contains("Intenta cambiar los filtros."));
	}

	@Test
	void unaNuevaGraficaReemplazaElEstadoVacio() {
		PanelGrafica panel = new PanelGrafica();
		panel.mostrarVacio("Sin datos para los filtros elegidos");
		panel.mostrar(grafica());
		assertTrue(BuscadorComponentes.todos(panel, EstadoVacio.class).isEmpty());
		assertTrue(BuscadorComponentes.todos(panel, ChartPanel.class).size() == 1);
	}
}

package interfazgrafica.graficas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JRadioButton;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import equipos.Equipo;
import estadisticas.EstadisticaFutbol;
import estadisticas.EstadisticaTenisPadel;
import graficas.DatosGrafica;
import interfazgrafica.BuscadorComponentes;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.EstadoVacio;
import interfazgrafica.componentes.TarjetaOpcion;
import interfazgrafica.paneles.PanelAdministrador;
import jugadores.JugadorConjunto;
import jugadores.JugadorIndividual;
import partidos.PartidoInterno;
import partidos.PartidoPractica;
import usuarios.Socio;

class PantallaGraficasTest {

	private static final LocalDate OCT_1 = LocalDate.of(2026, 10, 1);
	private static final LocalDate OCT_31 = LocalDate.of(2026, 10, 31);

	private ControladorAdministrador controlador;
	private PantallaGraficas pantalla;

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	@BeforeEach
	void preparar() throws Exception {
		CentralClubSeneca club = new CentralClubSeneca("sin-datos-pantalla-graficas");
		Socio ana = new Socio("ana", "pw", "Ana", "20");
		Socio luis = new Socio("luis", "pw", "Luis", "21");
		Socio sofia = new Socio("sofia", "pw", "Sofía", "22");
		Socio pedro = new Socio("pedro", "pw", "Pedro", "23");
		Equipo a = new Equipo("EQ-1", "Fútbol A", "Fútbol", "Mayores", 20);
		Equipo b = new Equipo("EQ-2", "Fútbol B", "Fútbol", "Mayores", 20);
		club.getEquipos().agregarEquipo(a);
		club.getEquipos().agregarEquipo(b);
		club.getEquipos().agregarEquipo(new Equipo("EQ-9", "Básquet", "Baloncesto", "Mayores", 20));
		JugadorConjunto jug1 = new JugadorConjunto("JUG-1", ana, "Delantera", 9, a);
		JugadorConjunto jug2 = new JugadorConjunto("JUG-2", luis, "Volante", 8, a);
		a.inscribirJugador(jug1);
		a.inscribirJugador(jug2);
		club.getJugadores().agregarJugador(jug1);
		club.getJugadores().agregarJugador(jug2);
		club.getJugadores().agregarJugador(new JugadorIndividual("JUG-3", sofia, "tenis", "Intermedio", 1000));
		club.getJugadores().agregarJugador(new JugadorIndividual("JUG-4", pedro, "tenis", "Intermedio", 1000));
		String[] habilitados = { "JUG-1", "JUG-2" };
		PartidoInterno p1 = new PartidoInterno("P1", a, b, LocalDateTime.of(2026, 10, 5, 10, 0), habilitados, new String[0]);
		p1.registrarMarcador(3, 1);
		p1.setCerrado();
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-1", 2, 1));
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-2", 1, 0));
		PartidoInterno p2 = new PartidoInterno("P2", b, a, LocalDateTime.of(2026, 10, 12, 10, 0), new String[0], habilitados);
		p2.registrarMarcador(2, 2);
		p2.setCerrado();
		PartidoInterno p3 = new PartidoInterno("P3", a, b, LocalDateTime.of(2026, 10, 19, 10, 0), habilitados, new String[0]);
		p3.registrarMarcador(0, 1);
		p3.setCerrado();
		PartidoPractica p4 = new PartidoPractica("P4", LocalDateTime.of(2026, 10, 10, 9, 0), "sofia", null, new String[] { "JUG-3" },
				new String[] { "JUG-4" }, "tenis");
		p4.registrarResultado(List.of(new EstadisticaTenisPadel("JUG-3", 2, 12, 3, 1), new EstadisticaTenisPadel("JUG-4", 1, 9, 0, 4)));
		for (var partido : List.of(p1, p2, p3, p4)) {
			club.getPartidos().agregarPartido(partido);
		}
		controlador = new ControladorAdministrador(club);
		pantalla = new PantallaGraficas(new PanelAdministrador(null, controlador), controlador);
	}

	private CampoSeleccion seleccion(String filtro) {
		return BuscadorComponentes.porNombre(pantalla, filtro, CampoSeleccion.class);
	}

	private List<String> opciones(String filtro) {
		CampoSeleccion campo = seleccion(filtro);
		List<String> opciones = new ArrayList<>();
		for (int i = 0; i < campo.getItemCount(); i++) {
			opciones.add(campo.getItemAt(i));
		}
		return opciones;
	}

	private void generarEnOctubre() {
		BuscadorComponentes.porNombre(pantalla, "Fecha de inicio", CampoTexto.class).setText(OCT_1.toString());
		List<CampoTexto> fin = BuscadorComponentes.todos(pantalla, CampoTexto.class).stream()
				.filter(campo -> "Fecha de fin".equals(campo.getName())).toList();
		for (CampoTexto campo : fin) {
			campo.setText(OCT_31.toString());
		}
		BuscadorComponentes.boton(pantalla, "Generar").doClick();
	}

	private JFreeChart graficaMostrada() {
		assertTrue(BuscadorComponentes.todos(pantalla, EstadoVacio.class).isEmpty());
		return BuscadorComponentes.uno(pantalla, ChartPanel.class).getChart();
	}

	private List<String> textosDelEstadoVacio() {
		assertTrue(BuscadorComponentes.todos(pantalla, ChartPanel.class).isEmpty());
		return BuscadorComponentes.textos(BuscadorComponentes.uno(pantalla, EstadoVacio.class));
	}

	private void elegirVariante(String texto) {
		for (JRadioButton radio : BuscadorComponentes.todos(pantalla, JRadioButton.class)) {
			if (texto.equals(radio.getText())) {
				radio.doClick();
				return;
			}
		}
		throw new AssertionError("No está la opción " + texto);
	}

	@Test
	void laSeccionOfreceLasCuatroGraficasYCadaTarjetaLaAbre() {
		pantalla.mostrarSeccion();
		List<TarjetaOpcion> tarjetas = BuscadorComponentes.todos(pantalla, TarjetaOpcion.class);
		assertEquals(4, tarjetas.size());
		TarjetaOpcion barras = tarjetas.get(1);
		barras.dispatchEvent(new MouseEvent(barras, MouseEvent.MOUSE_CLICKED, 0, 0, 1, 1, 1, false));
		assertTrue(BuscadorComponentes.textos(pantalla).contains("Gráfica de barras"));
		assertTrue(opciones("Deporte").contains("Fútbol"));
	}

	@Test
	void pastelDeUnEquipoMuestraLosResultadosDelControlador() throws Exception {
		pantalla.mostrarGraficaResultados();
		assertEquals(List.of("EQ-1 · Fútbol A", "EQ-2 · Fútbol B", "EQ-9 · Básquet"), opciones("Equipo"));
		generarEnOctubre();
		PiePlot<?> plot = assertInstanceOf(PiePlot.class, graficaMostrada().getPlot());
		PieDataset<?> dataset = plot.getDataset();
		DatosGrafica esperado = controlador.obtenerGraficaResultados("equipo", "EQ-1", OCT_1, OCT_31, "todos");
		assertEquals(esperado.getCategorias(), dataset.getKeys());
		List<Double> valores = esperado.getSeries().values().iterator().next();
		for (int i = 0; i < valores.size(); i++) {
			assertEquals(valores.get(i), dataset.getValue(i).doubleValue());
		}
		assertEquals(List.of(1.0, 1.0, 1.0), valores);
	}

	@Test
	void pastelDeUnJugadorUsaLaListaDeJugadoresIndividuales() {
		pantalla.mostrarGraficaResultados();
		elegirVariante("Jugador");
		assertEquals(List.of("JUG-3 · sofia", "JUG-4 · pedro"), opciones("Jugador").stream().sorted().toList());
		generarEnOctubre();
		assertInstanceOf(PiePlot.class, graficaMostrada().getPlot());
	}

	@Test
	void pastelSinPartidosEnElRangoMuestraElEstadoVacio() {
		pantalla.mostrarGraficaResultados();
		seleccion("Equipo").setSelectedItem("EQ-9 · Básquet");
		generarEnOctubre();
		assertTrue(textosDelEstadoVacio().contains("Sin datos para los filtros elegidos"));
	}

	@Test
	void barrasDeUnaEstadisticaMuestranUnaBarraPorJugador() throws Exception {
		pantalla.mostrarGraficaBarras();
		seleccion("Deporte").setSelectedItem("Fútbol");
		assertEquals(List.of("EQ-1 · Fútbol A", "EQ-2 · Fútbol B"), opciones("Equipo"));
		assertEquals(List.of("goles", "asistencias"), opciones("Estadistica"));
		generarEnOctubre();
		CategoryPlot plot = assertInstanceOf(CategoryPlot.class, graficaMostrada().getPlot());
		assertInstanceOf(BarRenderer.class, plot.getRenderer());
		DatosGrafica esperado = controlador.obtenerGraficaEstadisticaEquipo("EQ-1", "goles", OCT_1, OCT_31, "todos");
		CategoryDataset dataset = plot.getDataset();
		assertEquals(esperado.getCategorias(), dataset.getColumnKeys());
		assertEquals(esperado.getSeries().get("goles").get(0), dataset.getValue("goles", esperado.getCategorias().get(0)).doubleValue());
	}

	@Test
	void unDeporteSinEquiposVaciaLaListaYDesactivaGenerar() {
		pantalla.mostrarGraficaBarras();
		seleccion("Deporte").setSelectedItem("tenis");
		assertTrue(opciones("Equipo").isEmpty());
		assertFalse(BuscadorComponentes.boton(pantalla, "Generar").isEnabled());
		assertTrue(textosDelEstadoVacio().contains("No hay equipos de este deporte"));
		seleccion("Deporte").setSelectedItem("Baloncesto");
		assertEquals(List.of("EQ-9 · Básquet"), opciones("Equipo"));
		assertTrue(BuscadorComponentes.boton(pantalla, "Generar").isEnabled());
	}

	@Test
	void ingresosDeCincoDiasSoloPidenLaFechaDeInicio() {
		pantalla.mostrarGraficaBarras();
		elegirVariante("Ingresos de 5 dias");
		assertTrue(BuscadorComponentes.todos(pantalla, CampoSeleccion.class).isEmpty());
		BuscadorComponentes.porNombre(pantalla, "Fecha de inicio", CampoTexto.class).setText("2026-01-01");
		BuscadorComponentes.boton(pantalla, "Generar").doClick();
		assertTrue(textosDelEstadoVacio().contains("Sin datos para los filtros elegidos"));
	}

	@Test
	void lineasDeEloMuestranUnPuntoPorSemana() throws Exception {
		pantalla.mostrarGraficaLineas();
		seleccion("Jugador").setSelectedItem(opciones("Jugador").stream().filter(o -> o.startsWith("JUG-3")).findFirst().get());
		generarEnOctubre();
		CategoryPlot plot = assertInstanceOf(CategoryPlot.class, graficaMostrada().getPlot());
		assertInstanceOf(LineAndShapeRenderer.class, plot.getRenderer());
		DatosGrafica esperado = controlador.obtenerGraficaElo("JUG-3", OCT_1, OCT_31);
		assertEquals(esperado.getCategorias(), plot.getDataset().getColumnKeys());
	}

	@Test
	void asistenciaSinSesionesMuestraElEstadoVacio() {
		pantalla.mostrarGraficaLineas();
		elegirVariante("Asistencia semanal");
		assertEquals(List.of("EQ-1 · Fútbol A", "EQ-2 · Fútbol B", "EQ-9 · Básquet"), opciones("Equipo"));
		generarEnOctubre();
		assertTrue(textosDelEstadoVacio().contains("Sin datos para los filtros elegidos"));
	}

	@Test
	void finanzasDeTorneosTienenSusFiltrosYSinTorneosQuedanVacias() {
		pantalla.mostrarFinanzasTorneos();
		assertEquals(List.of("Todos", "competitivo", "recreativo"), opciones("Tipo de torneo"));
		assertTrue(opciones("Deporte").contains("tenis"));
		generarEnOctubre();
		assertTrue(textosDelEstadoVacio().contains("Sin datos para los filtros elegidos"));
	}
}

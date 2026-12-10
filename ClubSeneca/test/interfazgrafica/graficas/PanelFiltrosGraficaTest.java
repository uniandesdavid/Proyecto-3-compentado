package interfazgrafica.graficas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interfazgrafica.BuscadorComponentes;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;

class PanelFiltrosGraficaTest {

	private PanelFiltrosGrafica filtros;
	private AtomicInteger actualizaciones;

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	@BeforeEach
	void preparar() {
		filtros = new PanelFiltrosGrafica();
		actualizaciones = new AtomicInteger();
		filtros.setAlCambiar(actualizaciones::incrementAndGet);
	}

	private CampoSeleccion seleccion(String filtro) {
		return BuscadorComponentes.porNombre(filtros, filtro, CampoSeleccion.class);
	}

	private CampoTexto fecha(String nombre) {
		return BuscadorComponentes.porNombre(filtros, nombre, CampoTexto.class);
	}

	@Test
	void getFiltroDevuelveElIdSinElNombre() {
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · Fútbol A", "EQ-2 · Fútbol B" });
		assertEquals("EQ-1", filtros.getFiltro("Equipo"));
		filtros.setOpciones("Tipo de competencia", new String[] { "todos", "interno" });
		assertEquals("todos", filtros.getFiltro("Tipo de competencia"));
		assertEquals("", filtros.getFiltro("Jugador"));
	}

	@Test
	void cambiarUnFiltroRefrescaLaGrafica() {
		filtros.mostrarSoloFiltros(new String[] { "Equipo" });
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · Fútbol A", "EQ-2 · Fútbol B" });
		assertEquals(0, actualizaciones.get());
		seleccion("Equipo").setSelectedIndex(1);
		assertEquals(1, actualizaciones.get());
		assertEquals("EQ-2", filtros.getFiltro("Equipo"));
	}

	@Test
	void llenarLasOpcionesNoRefrescaYConservaLaSeleccionAnterior() {
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · A", "EQ-2 · B", "EQ-3 · C" });
		filtros.mostrarSoloFiltros(new String[] { "Equipo" });
		seleccion("Equipo").setSelectedIndex(1);
		actualizaciones.set(0);
		filtros.setOpciones("Equipo", new String[] { "EQ-3 · C", "EQ-2 · B" });
		assertEquals(0, actualizaciones.get());
		assertEquals("EQ-2", filtros.getFiltro("Equipo"));
		filtros.setOpciones("Equipo", new String[] { "EQ-7 · X" });
		assertEquals("EQ-7", filtros.getFiltro("Equipo"));
	}

	@Test
	void elFiltroDeDeporteEjecutaSuPropiaAccion() {
		AtomicInteger cambiosDeDeporte = new AtomicInteger();
		filtros.mostrarSoloFiltros(new String[] { "Deporte", "Equipo" });
		filtros.setOpciones("Deporte", new String[] { "todos", "Fútbol", "tenis" });
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · A", "EQ-2 · B" });
		filtros.setAlCambiarFiltro("Deporte", cambiosDeDeporte::incrementAndGet);
		seleccion("Deporte").setSelectedItem("tenis");
		assertEquals(1, cambiosDeDeporte.get());
		assertEquals(0, actualizaciones.get());
		seleccion("Equipo").setSelectedIndex(1);
		assertEquals(1, actualizaciones.get());
	}

	@Test
	void generarSeDesactivaSiUnFiltroVisibleNoTieneOpciones() {
		filtros.setOpciones("Deporte", new String[] { "todos", "tenis" });
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · A" });
		filtros.mostrarSoloFiltros(new String[] { "Deporte", "Equipo", "Fecha inicio", "Fecha fin" });
		assertTrue(BuscadorComponentes.boton(filtros, "Generar").isEnabled());
		filtros.setOpciones("Equipo", new String[0]);
		assertFalse(BuscadorComponentes.boton(filtros, "Generar").isEnabled());
		filtros.setOpciones("Equipo", new String[] { "EQ-2 · B" });
		assertTrue(BuscadorComponentes.boton(filtros, "Generar").isEnabled());
	}

	@Test
	void generarRefrescaLaGrafica() {
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · A" });
		filtros.mostrarSoloFiltros(new String[] { "Equipo" });
		BuscadorComponentes.boton(filtros, "Generar").doClick();
		assertEquals(1, actualizaciones.get());
	}

	@Test
	void lasFechasTienenValoresPorDefectoYSeLeen() {
		filtros.mostrarSoloFiltros(new String[] { "Fecha inicio", "Fecha fin" });
		assertEquals(LocalDate.now().minusMonths(3).withDayOfMonth(1), filtros.getFechaInicio());
		assertEquals(LocalDate.now(), filtros.getFechaFin());
		fecha("Fecha de inicio").setText("2026-10-01");
		fecha("Fecha de fin").setText(" 2026-10-31 ");
		assertEquals(LocalDate.of(2026, 10, 1), filtros.getFechaInicio());
		assertEquals(LocalDate.of(2026, 10, 31), filtros.getFechaFin());
	}

	@Test
	void unaFechaConFormatoInvalidoExplicaElFormato() {
		filtros.mostrarSoloFiltros(new String[] { "Fecha inicio", "Fecha fin" });
		fecha("Fecha de inicio").setText("01/10/2026");
		DateTimeParseException error = assertThrows(DateTimeParseException.class, filtros::getFechaInicio);
		assertEquals("La fecha de inicio debe tener el formato AAAA-MM-DD", error.getMessage());
		fecha("Fecha de fin").setText("mañana");
		error = assertThrows(DateTimeParseException.class, filtros::getFechaFin);
		assertEquals("La fecha de fin debe tener el formato AAAA-MM-DD", error.getMessage());
	}

	@Test
	void cambiarUnaFechaYPresionarEnterRefrescaLaGrafica() {
		filtros.mostrarSoloFiltros(new String[] { "Fecha inicio", "Fecha fin" });
		fecha("Fecha de inicio").setText("2026-10-01");
		fecha("Fecha de inicio").postActionEvent();
		assertEquals(1, actualizaciones.get());
	}

	@Test
	void limpiarVuelveALaPrimeraOpcionYALasFechasPorDefecto() {
		AtomicInteger limpiezas = new AtomicInteger();
		filtros.putClientProperty("alLimpiar", (Runnable) limpiezas::incrementAndGet);
		filtros.setOpciones("Equipo", new String[] { "EQ-1 · A", "EQ-2 · B" });
		filtros.mostrarSoloFiltros(new String[] { "Equipo", "Fecha inicio", "Fecha fin" });
		seleccion("Equipo").setSelectedIndex(1);
		fecha("Fecha de inicio").setText("2020-01-01");
		actualizaciones.set(0);
		BuscadorComponentes.boton(filtros, "Limpiar").doClick();
		assertEquals("EQ-1", filtros.getFiltro("Equipo"));
		assertEquals(LocalDate.now().minusMonths(3).withDayOfMonth(1), filtros.getFechaInicio());
		assertEquals(LocalDate.now(), filtros.getFechaFin());
		assertEquals(1, limpiezas.get());
		assertEquals(0, actualizaciones.get());
	}
}

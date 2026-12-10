package interfazgrafica.componentes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JRadioButton;
import javax.swing.JTable;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import interfazgrafica.BuscadorComponentes;

class ComponentesTest {

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	@Test
	void campoTextoConSoloEspaciosEstaVacio() {
		CampoTexto campo = new CampoTexto("Ingrese su usuario");
		assertTrue(campo.estaVacio());
		campo.setText("   ");
		assertTrue(campo.estaVacio());
		campo.setText(" ana ");
		assertFalse(campo.estaVacio());
	}

	@Test
	void grupoRadioEmpiezaEnLaPrimeraOpcionYCambiaAlElegirOtra() {
		GrupoRadio grupo = new GrupoRadio(new String[] { "Estudiante", "Externo" });
		assertEquals("Estudiante", grupo.getSeleccion());
		List<JRadioButton> radios = BuscadorComponentes.todos(grupo, JRadioButton.class);
		assertEquals(2, radios.size());
		radios.get(1).doClick();
		assertEquals("Externo", grupo.getSeleccion());
		assertFalse(radios.get(0).isSelected());
	}

	@Test
	void campoSeleccionDevuelveLaOpcionElegidaOVacio() {
		assertEquals("", new CampoSeleccion(new String[0]).getSeleccion());
		CampoSeleccion campo = new CampoSeleccion(new String[] { "tienda", "cafetería" });
		assertEquals("tienda", campo.getSeleccion());
		campo.setSelectedIndex(1);
		assertEquals("cafetería", campo.getSeleccion());
	}

	@Test
	void tablaSimpleMuestraLasFilasYNoSePuedeEditar() {
		TablaSimple tabla = new TablaSimple(new String[] { "ID", "Nombre" });
		JTable interna = (JTable) tabla.getViewport().getView();
		assertEquals(0, interna.getRowCount());
		tabla.setFilas(List.of(new String[] { "EQ-1", "Fútbol A" }, new String[] { "EQ-2", "Fútbol B" }));
		assertEquals(2, interna.getRowCount());
		assertEquals("Nombre", interna.getColumnName(1));
		assertEquals("Fútbol B", interna.getValueAt(1, 1));
		assertFalse(interna.isCellEditable(0, 0));
		tabla.setFilas(List.of());
		assertEquals(0, interna.getRowCount());
	}

	@Test
	void tarjetaResumenMuestraSusFilasYElEstado() {
		TarjetaResumen resumen = new TarjetaResumen();
		resumen.agregarFila("Torneo", "Copa de Tenis");
		resumen.agregarFila("Cupos", "8");
		resumen.setEstado("Abierto");
		List<String> textos = BuscadorComponentes.textos(resumen);
		assertTrue(textos.containsAll(List.of("Torneo", "Copa de Tenis", "Cupos", "8", "Estado", "Abierto")));
		resumen.limpiar();
		assertTrue(BuscadorComponentes.textos(resumen).isEmpty());
	}

	@Test
	void estadoVacioMuestraSuTituloYSuTexto() {
		EstadoVacio vacio = new EstadoVacio("No hay reservas", "Reserva una instalación para verla aquí.");
		List<String> textos = BuscadorComponentes.textos(vacio);
		assertTrue(textos.contains("No hay reservas"));
		assertTrue(textos.contains("Reserva una instalación para verla aquí."));
	}

	@Test
	void tarjetaOpcionEjecutaSuAccionAlHacerClic() {
		AtomicInteger clics = new AtomicInteger();
		TarjetaOpcion tarjeta = new TarjetaOpcion("Gráficas", "Visualiza datos deportivos y financieros", clics::incrementAndGet);
		assertTrue(BuscadorComponentes.textos(tarjeta).contains("Gráficas"));
		assertEquals("Visualiza datos deportivos y financieros", tarjeta.getToolTipText());
		tarjeta.dispatchEvent(new MouseEvent(tarjeta, MouseEvent.MOUSE_CLICKED, 0, 0, 5, 5, 1, false));
		assertEquals(1, clics.get());
	}
}

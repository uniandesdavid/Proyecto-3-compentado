package interfazgrafica.acceso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import interfazgrafica.BuscadorComponentes;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;

class AccesoTest {

	private static final String ENLACE_REGISTRO = "¿No tienes cuenta? Regístrate";

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	private boolean tieneBoton(PanelLogin login, String texto) {
		return BuscadorComponentes.todos(login, AbstractButton.class).stream().anyMatch(boton -> texto.equals(boton.getText()));
	}

	@Test
	void elLoginDeLaAplicacionConRegistroOfreceCrearCuenta() {
		PanelLogin login = new PanelLogin(null, true);
		assertTrue(tieneBoton(login, "Ingresar"));
		assertTrue(tieneBoton(login, ENLACE_REGISTRO));
	}

	@Test
	void elLoginDeLasDemasAplicacionesNoOfreceCrearCuenta() {
		PanelLogin login = new PanelLogin(null, false);
		assertTrue(tieneBoton(login, "Ingresar"));
		assertFalse(tieneBoton(login, ENLACE_REGISTRO));
	}

	@Test
	void crearCuentaPermiteElegirEstudianteOExterno() {
		PanelCrearCuenta crear = new PanelCrearCuenta(null);
		GrupoRadio tipo = BuscadorComponentes.uno(crear, GrupoRadio.class);
		List<String> opciones = BuscadorComponentes.todos(tipo, JRadioButton.class).stream().map(JRadioButton::getText).toList();
		assertEquals(List.of("Estudiante", "Externo"), opciones);
		assertEquals("Estudiante", tipo.getSeleccion());
		assertTrue(BuscadorComponentes.todos(crear, AbstractButton.class).stream().anyMatch(b -> "Registrarse".equals(b.getText())));
	}

	@Test
	void limpiarCrearCuentaBorraLosCamposYVuelveAEstudiante() {
		PanelCrearCuenta crear = new PanelCrearCuenta(null);
		for (CampoTexto campo : BuscadorComponentes.todos(crear, CampoTexto.class)) {
			campo.setText("dato");
		}
		BuscadorComponentes.uno(crear, JPasswordField.class).setText("secreto");
		BuscadorComponentes.todos(crear, JRadioButton.class).get(1).doClick();
		crear.limpiar();
		for (CampoTexto campo : BuscadorComponentes.todos(crear, CampoTexto.class)) {
			assertTrue(campo.estaVacio());
		}
		assertEquals(0, BuscadorComponentes.uno(crear, JPasswordField.class).getPassword().length);
		assertEquals("Estudiante", BuscadorComponentes.uno(crear, GrupoRadio.class).getSeleccion());
	}
}

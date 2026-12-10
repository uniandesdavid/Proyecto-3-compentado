package interfazgrafica;

import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JLabel;

public final class BuscadorComponentes {

	static {
		System.setProperty("java.awt.headless", "true");
	}

	private BuscadorComponentes() {
	}

	public static void sinVentana() {
		System.setProperty("java.awt.headless", "true");
	}

	public static <T> List<T> todos(Container raiz, Class<T> tipo) {
		List<T> encontrados = new ArrayList<>();
		buscar(raiz, tipo, encontrados);
		return encontrados;
	}

	private static <T> void buscar(Component actual, Class<T> tipo, List<T> encontrados) {
		if (tipo.isInstance(actual)) {
			encontrados.add(tipo.cast(actual));
		}
		if (actual instanceof Container contenedor) {
			for (Component hijo : contenedor.getComponents()) {
				buscar(hijo, tipo, encontrados);
			}
		}
	}

	public static <T> T uno(Container raiz, Class<T> tipo) {
		List<T> encontrados = todos(raiz, tipo);
		if (encontrados.isEmpty()) {
			fail("No se encontró ningún " + tipo.getSimpleName());
		}
		return encontrados.get(0);
	}

	public static AbstractButton boton(Container raiz, String texto) {
		for (AbstractButton boton : todos(raiz, AbstractButton.class)) {
			if (texto.equals(boton.getText())) {
				return boton;
			}
		}
		fail("No se encontró el botón " + texto);
		return null;
	}

	public static <T extends Component> T porNombre(Container raiz, String nombre, Class<T> tipo) {
		for (T componente : todos(raiz, tipo)) {
			if (nombre.equals(componente.getName())) {
				return componente;
			}
		}
		fail("No se encontró el componente " + nombre);
		return null;
	}

	public static List<String> textos(Container raiz) {
		List<String> textos = new ArrayList<>();
		for (JLabel etiqueta : todos(raiz, JLabel.class)) {
			if (etiqueta.getText() != null) {
				textos.add(etiqueta.getText());
			}
		}
		return textos;
	}
}

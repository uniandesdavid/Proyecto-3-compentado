// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// ActionListener es la interfaz que escucha el evento "botón pulsado".
import java.awt.event.ActionListener;

/**
 * Botón gris claro con borde para acciones secundarias (cancelar, volver, limpiar...).
 * <p>
 * Rol en el diseño: componente de la interfaz que acompaña al {@link BotonPrincipal}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link BotonRedondeado}.
 */
public class BotonSecundario extends BotonRedondeado {

	/**
	 * Crea el botón secundario con fondo gris claro, borde gris y texto gris oscuro.
	 *
	 * @param texto  texto visible del botón
	 * @param accion acción que se ejecuta al pulsarlo; puede ser {@code null}
	 */
	public BotonSecundario(String texto, ActionListener accion) {
		// Configuración común heredada de BotonRedondeado.
		super(texto, accion);
		// Colores escritos en hexadecimal RGB (0xRRGGBB).
		fondo = new Color(0xF1F5F9);
		borde = new Color(0x64748B);
		colorTexto = new Color(0x475569);
		// Aplica el color del texto.
		setForeground(colorTexto);
	}
}

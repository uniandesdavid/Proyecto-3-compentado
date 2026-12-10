// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Font describe un tipo de letra.
import java.awt.Font;

// JComboBox es la lista desplegable de Swing: muestra una opción y al pulsarla despliega las demás.
import javax.swing.JComboBox;

/**
 * Lista desplegable de textos con el estilo del proyecto, usada en los formularios para elegir
 * una opción entre varias (por ejemplo, un deporte, un rol o una sede).
 * <p>
 * Rol en el diseño: componente de la interfaz.
 * <p>
 * Conceptos de POO: <b>herencia</b> de una clase <b>genérica</b>: {@code JComboBox<String>} fija
 * que los elementos de la lista son textos.
 */
public class CampoSeleccion extends JComboBox<String> {

	/**
	 * Crea la lista desplegable con las opciones dadas; la primera queda seleccionada.
	 *
	 * @param opciones textos que se pueden elegir
	 */
	public CampoSeleccion(String[] opciones) {
		// Constructor de JComboBox que recibe el arreglo de opciones.
		super(opciones);
		// Letra normal de 11 puntos.
		setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		// Fondo gris muy claro y color de texto común del proyecto.
		setBackground(new Color(0xF8FAFC));
		setForeground(Colores.TEXTO);
	}

	/**
	 * Devuelve la opción elegida como texto.
	 *
	 * @return el texto seleccionado, o cadena vacía si no hay ninguna selección
	 */
	public String getSeleccion() {
		// getSelectedItem devuelve Object (puede ser null si no hay nada seleccionado).
		Object seleccion = getSelectedItem();
		// Ternario: si es null se devuelve "" para evitar NullPointerException; si no, su texto con toString().
		return seleccion == null ? "" : seleccion.toString();
	}
}

// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// ActionListener es la interfaz que escucha el evento "botón pulsado".
import java.awt.event.ActionListener;

/**
 * Botón rojo para acciones peligrosas o irreversibles (por ejemplo, eliminar o dar de baja).
 * <p>
 * Rol en el diseño: componente de la interfaz usado por los paneles que confirman borrados.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link BotonRedondeado}; solo
 * cambia los colores (atributos {@code protected} heredados) y reutiliza todo el dibujo del padre.
 */
public class BotonDestructivo extends BotonRedondeado {

	/**
	 * Crea el botón destructivo con fondo rojo y texto blanco.
	 *
	 * @param texto  texto visible del botón
	 * @param accion acción que se ejecuta al pulsarlo; puede ser {@code null} si se asigna después
	 */
	public BotonDestructivo(String texto, ActionListener accion) {
		// super llama al constructor de BotonRedondeado, que configura el estilo común.
		super(texto, accion);
		// Atributos protected heredados: la subclase puede asignarlos directamente.
		fondo = Colores.DESTRUCTIVO;
		borde = Colores.DESTRUCTIVO;
		colorTexto = Color.WHITE;
		// setForeground aplica el color del texto al botón.
		setForeground(colorTexto);
	}
}

// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// ActionListener es la interfaz que escucha el evento "botón pulsado".
import java.awt.event.ActionListener;

/**
 * Botón oscuro (casi negro) para la acción principal de una pantalla (guardar, ingresar, confirmar...).
 * <p>
 * Rol en el diseño: componente de la interfaz usado por casi todos los formularios.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link BotonRedondeado}; solo define
 * sus colores y reutiliza el dibujo redondeado del padre.
 */
public class BotonPrincipal extends BotonRedondeado {

	/**
	 * Crea el botón principal con fondo casi negro y texto blanco.
	 *
	 * @param texto  texto visible del botón
	 * @param accion acción que se ejecuta al pulsarlo; puede ser {@code null}
	 */
	public BotonPrincipal(String texto, ActionListener accion) {
		// Configuración común heredada de BotonRedondeado.
		super(texto, accion);
		// Colores propios de este tipo de botón (atributos protected del padre).
		fondo = Colores.BOTON_PRINCIPAL;
		borde = Colores.BOTON_PRINCIPAL;
		colorTexto = Color.WHITE;
		// Aplica el color del texto.
		setForeground(colorTexto);
	}
}

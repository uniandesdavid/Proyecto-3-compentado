// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Cursor permite cambiar la forma del puntero del ratón.
import java.awt.Cursor;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;
// ActionListener es la interfaz que escucha el evento "botón pulsado".
import java.awt.event.ActionListener;

// JButton es el botón estándar de Swing.
import javax.swing.JButton;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Botón con forma de "píldora" (esquinas totalmente redondeadas) que sirve de base común a
 * {@link BotonPrincipal}, {@link BotonSecundario} y {@link BotonDestructivo}.
 * <p>
 * Rol en el diseño: componente de la interfaz. Centraliza el estilo y el dibujo; cada subclase
 * solo elige sus colores.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> (no se puede instanciar con {@code new BotonRedondeado});
 * <b>herencia</b> de {@link JButton}; atributos {@code protected} para que las subclases los
 * asignen; y <b>polimorfismo</b> al sobrescribir {@code paintComponent}.
 */
public abstract class BotonRedondeado extends JButton {

	/** Color de relleno del botón; lo asigna cada subclase. */
	protected Color fondo;
	/** Color del contorno del botón; lo asigna cada subclase. */
	protected Color borde;
	/** Color del texto del botón; lo asigna cada subclase. */
	protected Color colorTexto;

	/**
	 * Configura el estilo común: fuente, sin aspecto estándar de Swing, márgenes y cursor de mano.
	 * Solo lo llaman las subclases mediante {@code super(texto, accion)}.
	 *
	 * @param texto  texto visible del botón
	 * @param accion acción al pulsar; si es {@code null} no se registra ninguna
	 */
	public BotonRedondeado(String texto, ActionListener accion) {
		// Llama al constructor de JButton que recibe el texto.
		super(texto);
		// Fuente común de los botones, definida en la clase Fuentes.
		setFont(Fuentes.BOTON);
		// Se desactiva el dibujo estándar de JButton (relleno, borde, marco de foco y fondo opaco)
		// porque el fondo redondeado lo dibuja paintComponent.
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		// Márgenes internos: 8 px arriba/abajo y 22 px a los lados.
		setBorder(new EmptyBorder(8, 22, 8, 22));
		// Cursor de "manita" al pasar el ratón.
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		// Solo se registra la acción si llegó una; así se evita un NullPointerException al pulsar.
		if (accion != null) {
			// addActionListener registra el oyente que se ejecuta cuando el usuario pulsa el botón.
			addActionListener(accion);
		}
	}

	/**
	 * Dibuja el fondo redondeado (más oscuro mientras está presionado), el contorno y luego el texto.
	 *
	 * @param g contexto gráfico entregado por Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// Copia del pincel como Graphics2D y suavizado activado.
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Se resta 1 para que el contorno quepa dentro del área del botón.
		int alto = getHeight() - 1;
		// Operador ternario: si el modelo del botón dice que está presionado, se usa el fondo oscurecido
		// (darker() devuelve un color más oscuro); si no, el fondo normal.
		g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
		// Arco igual al alto: las esquinas forman semicírculos (forma de píldora).
		g2.fillRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
		// Contorno con el color de borde.
		g2.setColor(borde);
		g2.drawRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
		// Libera la copia del pincel.
		g2.dispose();
		// super.paintComponent dibuja el texto del botón encima del fondo (como el relleno está desactivado, no tapa el fondo).
		super.paintComponent(g);
	}
}

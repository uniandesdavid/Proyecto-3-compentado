// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// JLabel muestra un texto no editable.
import javax.swing.JLabel;
// SwingConstants agrupa constantes de alineación.
import javax.swing.SwingConstants;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Caja de aviso: un texto en negrita sobre un fondo beige redondeado, usada para advertencias o
 * mensajes informativos dentro de un formulario.
 * <p>
 * Rol en el diseño: componente de la interfaz usado por los paneles que necesitan mostrar un aviso.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JLabel} y <b>polimorfismo</b> al sobrescribir
 * {@code paintComponent} para dibujar el fondo redondeado.
 */
public class CajaAviso extends JLabel {

	/**
	 * Crea la caja de aviso con el texto centrado.
	 *
	 * @param texto mensaje que se muestra dentro de la caja
	 */
	public CajaAviso(String texto) {
		// Constructor de JLabel que recibe el texto y la alineación horizontal (centrado).
		super(texto, SwingConstants.CENTER);
		// No opaco: JLabel no pinta su fondo rectangular; el fondo redondeado lo pinta paintComponent.
		setOpaque(false);
		// Letra negrita de 11 puntos en color marrón.
		setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		setForeground(new Color(0x8B5A14));
		// Márgenes internos para que el texto no toque el borde de la caja.
		setBorder(new EmptyBorder(9, 12, 9, 12));
	}

	/**
	 * Cambia el mensaje de la caja.
	 *
	 * @param texto nuevo mensaje
	 */
	public void setTexto(String texto) {
		// setText es el método heredado de JLabel que reemplaza el texto mostrado.
		setText(texto);
	}

	/**
	 * Dibuja el fondo beige con esquinas redondeadas y luego el texto de la etiqueta.
	 *
	 * @param g contexto gráfico entregado por Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// Copia del pincel como Graphics2D, con suavizado.
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Fondo beige que ocupa toda la etiqueta, con esquinas de 6 px.
		g2.setColor(new Color(0xEBDCC8));
		g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
		g2.dispose();
		// El JLabel original pinta el texto encima del fondo.
		super.paintComponent(g);
	}
}

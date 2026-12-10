// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// Insets guarda los márgenes (arriba, izquierda, abajo, derecha) de un componente.
import java.awt.Insets;
// RenderingHints permite activar el suavizado de bordes y de texto.
import java.awt.RenderingHints;

// JTextField es la caja de texto de una sola línea de Swing.
import javax.swing.JTextField;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Caja de texto redondeada con "placeholder": un texto gris de ayuda (por ejemplo "Correo")
 * que se ve mientras el campo está vacío y desaparece al escribir.
 * <p>
 * Rol en el diseño: componente de la interfaz usado por todos los formularios (login, crear
 * cuenta, registrar socios...).
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JTextField}, <b>encapsulamiento</b> del texto de
 * ayuda en un atributo privado y <b>polimorfismo</b> al sobrescribir {@code paintComponent}.
 */
public class CampoTexto extends JTextField {

	/** Texto de ayuda que se dibuja en gris cuando el campo está vacío; nunca es {@code null}. */
	private String placeholder;

	/**
	 * Crea el campo de texto con su texto de ayuda.
	 *
	 * @param placeholder texto de ayuda; si es {@code null} se guarda como cadena vacía
	 */
	public CampoTexto(String placeholder) {
		// Constructor de JTextField con 12 columnas, que sirve para calcular su ancho preferido.
		super(12);
		// Ternario que evita guardar null: así más adelante se puede llamar placeholder.isEmpty() sin error.
		this.placeholder = placeholder == null ? "" : placeholder;
		// No opaco: el fondo redondeado lo dibuja paintComponent.
		setOpaque(false);
		// Fuente escrita con su nombre completo (java.awt.Font) porque la clase Font no está importada en este archivo.
		setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 11));
		// Color del texto escrito por el usuario.
		setForeground(Colores.TEXTO);
		// Márgenes internos: el texto empieza 14 px a la derecha del borde.
		setBorder(new EmptyBorder(6, 14, 6, 14));
	}

	/**
	 * Indica si el usuario no escribió nada útil.
	 *
	 * @return {@code true} si el texto está vacío o solo tiene espacios
	 */
	public boolean estaVacio() {
		// trim quita espacios al inicio y al final; isEmpty dice si quedó la cadena vacía.
		return getText().trim().isEmpty();
	}

	/**
	 * Dibuja el fondo redondeado, el texto escrito y, si está vacío, el texto de ayuda en gris.
	 *
	 * @param g contexto gráfico entregado por Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// Copia del pincel como Graphics2D, con suavizado de formas.
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Se resta 1 para que el contorno entre completo en el área del componente.
		int alto = getHeight() - 1;
		// Relleno gris muy claro con forma de píldora (arco igual al alto).
		g2.setColor(new Color(0xF8FAFC));
		g2.fillRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
		// Contorno gris azulado.
		g2.setColor(new Color(0xD0D8E4));
		g2.drawRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
		g2.dispose();
		// JTextField pinta el texto escrito y el cursor de escritura encima del fondo.
		super.paintComponent(g);
		// Solo se dibuja la ayuda si el campo está vacío y hay un texto de ayuda configurado.
		if (getText().isEmpty() && !placeholder.isEmpty()) {
			// Segunda copia del pincel, ahora con suavizado de texto.
			Graphics2D g3 = (Graphics2D) g.create();
			g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			// Color gris secundario y la misma fuente que el campo.
			g3.setColor(Colores.TEXTO_SECUNDARIO);
			g3.setFont(getFont());
			// getInsets devuelve los márgenes del borde; margen.left es donde empieza el texto.
			Insets margen = getInsets();
			// getFontMetrics da medidas de la fuente: getHeight es el alto de línea y getAscent la parte sobre la línea base.
			// La fórmula centra verticalmente el texto: calcula la línea base (donde "se apoyan" las letras).
			int base = (getHeight() - g3.getFontMetrics().getHeight()) / 2 + g3.getFontMetrics().getAscent();
			// drawString escribe el texto de ayuda en la posición calculada.
			g3.drawString(placeholder, margen.left, base);
			g3.dispose();
		}
	}
}

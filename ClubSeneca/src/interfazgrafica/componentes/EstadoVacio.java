// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Component es la superclase de los elementos visuales; aporta las constantes de alineación.
import java.awt.Component;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// BoxLayout apila los componentes en una fila o columna.
import javax.swing.BoxLayout;
// Icon es la interfaz para imágenes pequeñas.
import javax.swing.Icon;
// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Mensaje de "no hay resultados": una lupa, un título y un texto explicativo centrados. Se muestra
 * en lugar de una tabla o lista cuando una búsqueda o consulta no devuelve nada.
 * <p>
 * Rol en el diseño: componente de la interfaz usado por los paneles de consulta.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel} y <b>clase anónima</b> que
 * <b>implementa la interfaz</b> {@link Icon}.
 */
public class EstadoVacio extends JPanel {

	/**
	 * Construye el mensaje de estado vacío.
	 *
	 * @param titulo texto principal en negrita (por ejemplo "Sin resultados")
	 * @param texto  explicación o sugerencia en gris
	 */
	public EstadoVacio(String titulo, String texto) {
		// Transparente: deja ver el fondo del contenedor.
		setOpaque(false);
		// BoxLayout vertical: icono, título y texto uno debajo del otro.
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(new EmptyBorder(6, 0, 6, 0));
		// Icono de lupa hecho con una clase anónima.
		JLabel icono = new JLabel(new Icon() {
			/**
			 * Dibuja una lupa: un círculo y un mango diagonal.
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda
			 * @param y coordenada vertical de la esquina superior izquierda
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel como Graphics2D, con suavizado.
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				// Color gris y trazo de 2 px (BasicStroke se escribe con su nombre completo porque no está importado).
				g2.setColor(Colores.TEXTO_SECUNDARIO);
				g2.setStroke(new java.awt.BasicStroke(2f));
				// Círculo del cristal de la lupa y línea del mango.
				g2.drawOval(x + 2, y + 2, 13, 13);
				g2.drawLine(x + 13, y + 13, x + 19, y + 19);
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 22
			 */
			@Override
			public int getIconWidth() {
				return 22;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 22
			 */
			@Override
			public int getIconHeight() {
				return 22;
			}
		});
		// Título en negrita de 12 puntos.
		JLabel etiquetaTitulo = new JLabel(titulo);
		etiquetaTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
		etiquetaTitulo.setForeground(Colores.TEXTO);
		etiquetaTitulo.setBorder(new EmptyBorder(8, 0, 6, 0));
		// Texto explicativo en gris de 10 puntos.
		JLabel etiquetaTexto = new JLabel(texto);
		etiquetaTexto.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		etiquetaTexto.setForeground(Colores.TEXTO_SECUNDARIO);
		// Se centran horizontalmente y se agregan las tres etiquetas.
		for (JLabel etiqueta : new JLabel[] { icono, etiquetaTitulo, etiquetaTexto }) {
			etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
			add(etiqueta);
		}
	}
}

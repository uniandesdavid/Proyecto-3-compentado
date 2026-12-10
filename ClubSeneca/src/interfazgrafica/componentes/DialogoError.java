// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// BasicStroke define el grosor del trazo de las líneas.
import java.awt.BasicStroke;
// Color representa un color RGB.
import java.awt.Color;
// Component es la superclase de los elementos visuales; aporta las constantes de alineación.
import java.awt.Component;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// BorderFactory es una "fábrica" con métodos estáticos para crear bordes (líneas, márgenes, compuestos).
import javax.swing.BorderFactory;
// Box ofrece espacios invisibles para BoxLayout.
import javax.swing.Box;
// BoxLayout apila los componentes en una fila o columna.
import javax.swing.BoxLayout;
// Icon es la interfaz para imágenes pequeñas que se dibujan junto a un texto.
import javax.swing.Icon;
// JDialog es una ventana secundaria (diálogo) que depende de una ventana principal.
import javax.swing.JDialog;
// JFrame es la ventana principal de una aplicación Swing.
import javax.swing.JFrame;
// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// SwingConstants agrupa constantes de alineación.
import javax.swing.SwingConstants;

/**
 * Ventana emergente de error: muestra una "X" roja en un círculo, un título, el mensaje dentro de
 * una caja rosada y un botón "Aceptar" que la cierra.
 * <p>
 * Rol en el diseño: componente de la interfaz. Los paneles lo abren cuando el modelo o el
 * controlador lanzan una excepción (por ejemplo, datos inválidos), mostrando el mensaje de esa
 * excepción al usuario.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JDialog}; <b>clase anónima</b> que
 * <b>implementa la interfaz</b> {@link Icon}; y uso de una <b>lambda</b> como {@code ActionListener}.
 */
public class DialogoError extends JDialog {

	/**
	 * Construye el diálogo de error, centrado sobre la ventana padre.
	 *
	 * @param padre   ventana principal sobre la que aparece el diálogo
	 * @param titulo  título en negrita (por ejemplo "No se pudo guardar")
	 * @param mensaje explicación del error; puede tener saltos de línea {@code \n}
	 */
	public DialogoError(JFrame padre, String titulo, String mensaje) {
		// super(padre, titulo, true): el último true hace el diálogo MODAL; mientras esté abierto bloquea
		// la ventana padre y setVisible(true) no regresa hasta que el diálogo se cierra.
		super(padre, titulo, true);
		// setUndecorated(true) quita la barra de título y los botones del sistema operativo.
		setUndecorated(true);
		// Panel que contendrá todo el diálogo.
		JPanel contenido = new JPanel();
		contenido.setBackground(Color.WHITE);
		// BoxLayout vertical: icono, título, mensaje y botón uno debajo del otro.
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		// createCompoundBorder combina dos bordes: uno exterior (línea oscura de 1 px)
		// y uno interior (márgenes vacíos de 22 y 28 px).
		contenido.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x1E293B)),
				BorderFactory.createEmptyBorder(22, 28, 22, 28)));
		// Etiqueta que solo contiene un icono; el icono se define con una clase anónima que implementa Icon.
		JLabel icono = new JLabel(new Icon() {
			/**
			 * Dibuja un círculo rosado con una "X" roja encima.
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
				// fillOval rellena un círculo rosado de 56 px.
				g2.setColor(new Color(0xF2D4D6));
				g2.fillOval(x, y, 56, 56);
				// Trazo rojo de 2.5 px para la "X".
				g2.setColor(Colores.ERROR);
				g2.setStroke(new BasicStroke(2.5f));
				// Dos diagonales cruzadas forman la "X".
				g2.drawLine(x + 18, y + 18, x + 38, y + 38);
				g2.drawLine(x + 38, y + 18, x + 18, y + 38);
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 56
			 */
			@Override
			public int getIconWidth() {
				return 56;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 56
			 */
			@Override
			public int getIconHeight() {
				return 56;
			}
		});
		// Título centrado, negrita de 17 puntos.
		JLabel etiquetaTitulo = new JLabel(titulo, SwingConstants.CENTER);
		etiquetaTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
		etiquetaTitulo.setForeground(Colores.TEXTO);
		// createEmptyBorder crea márgenes vacíos (arriba 14, abajo 10).
		etiquetaTitulo.setBorder(BorderFactory.createEmptyBorder(14, 0, 10, 0));
		// JLabel entiende HTML si el texto empieza con <html>; el div de 250 px hace que el texto salte de línea solo.
		// String.valueOf convierte null en el texto "null" para no fallar. Las llamadas a replace escapan los
		// caracteres especiales de HTML (&, <, >) para que se muestren tal cual, y cambian "\n" por <br> (salto de línea en HTML).
		JLabel caja = new JLabel("<html><div style='width:250px'>"
				+ String.valueOf(mensaje).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>")
				+ "</div></html>");
		// Texto rojo oscuro en negrita.
		caja.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		caja.setForeground(new Color(0xB91C1C));
		// setOpaque(true) hace que la etiqueta pinte su fondo (por defecto JLabel es transparente).
		caja.setOpaque(true);
		caja.setBackground(new Color(0xF0D8DA));
		caja.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
		// Se recorre un arreglo creado en el momento con las tres etiquetas, para centrarlas y agregarlas con el mismo código.
		for (JLabel etiqueta : new JLabel[] { icono, etiquetaTitulo, caja }) {
			// CENTER_ALIGNMENT centra horizontalmente el componente dentro del BoxLayout vertical.
			etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
			contenido.add(etiqueta);
		}
		// Botón "Aceptar": la lambda "e -> dispose()" cierra el diálogo y libera sus recursos.
		BotonPrincipal aceptar = new BotonPrincipal("Aceptar", e -> dispose());
		aceptar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		aceptar.setAlignmentX(Component.CENTER_ALIGNMENT);
		// Ancho máximo ilimitado: el botón ocupa todo el ancho del diálogo; alto máximo 38 px.
		aceptar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		// Espacio vertical fijo antes del botón.
		contenido.add(Box.createVerticalStrut(18));
		contenido.add(aceptar);
		// setContentPane reemplaza el contenido del diálogo por nuestro panel.
		setContentPane(contenido);
		// setDefaultButton hace que pulsar Enter equivalga a pulsar "Aceptar".
		getRootPane().setDefaultButton(aceptar);
		// pack ajusta el tamaño de la ventana al tamaño preferido de su contenido.
		pack();
		// Se fija el ancho en 400 px conservando el alto calculado por pack.
		setSize(new Dimension(400, getHeight()));
		// setLocationRelativeTo centra el diálogo sobre la ventana padre.
		setLocationRelativeTo(padre);
	}

	/**
	 * Muestra el diálogo. Como es modal, este método no regresa hasta que el usuario pulsa "Aceptar".
	 */
	public void mostrar() {
		// setVisible(true) muestra la ventana; en un diálogo modal bloquea aquí hasta que se cierra.
		setVisible(true);
	}
}

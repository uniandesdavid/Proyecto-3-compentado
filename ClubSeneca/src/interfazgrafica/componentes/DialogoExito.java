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

// BorderFactory crea bordes mediante métodos estáticos.
import javax.swing.BorderFactory;
// Box ofrece espacios invisibles para BoxLayout.
import javax.swing.Box;
// BoxLayout apila los componentes en una fila o columna.
import javax.swing.BoxLayout;
// Icon es la interfaz para imágenes pequeñas dibujadas junto a un texto.
import javax.swing.Icon;
// JDialog es una ventana secundaria que depende de la principal.
import javax.swing.JDialog;
// JFrame es la ventana principal de la aplicación.
import javax.swing.JFrame;
// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// JSeparator dibuja una línea divisoria.
import javax.swing.JSeparator;
// SwingConstants agrupa constantes de alineación.
import javax.swing.SwingConstants;

/**
 * Ventana emergente de éxito: muestra un círculo verde con una marca de verificación, un título,
 * un mensaje y, opcionalmente, una lista de detalles (por ejemplo, los datos del socio o de la
 * reserva recién creada), más un botón "Aceptar".
 * <p>
 * Rol en el diseño: componente de la interfaz. Los paneles lo abren cuando una operación del
 * controlador termina bien.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JDialog}; <b>clase anónima</b> que
 * <b>implementa la interfaz</b> {@link Icon}; <b>lambda</b> como {@code ActionListener}.
 */
public class DialogoExito extends JDialog {

	/**
	 * Construye el diálogo de éxito centrado sobre la ventana padre.
	 *
	 * @param padre    ventana principal sobre la que aparece el diálogo
	 * @param titulo   título en negrita (por ejemplo "Socio registrado")
	 * @param mensaje  texto explicativo; no debe ser {@code null}
	 * @param detalles líneas adicionales a mostrar bajo un separador; puede ser {@code null} o vacío
	 */
	public DialogoExito(JFrame padre, String titulo, String mensaje, String[] detalles) {
		// Diálogo MODAL (true): bloquea la ventana padre hasta que se cierre.
		super(padre, titulo, true);
		// Sin barra de título ni botones del sistema operativo.
		setUndecorated(true);
		// Panel blanco con BoxLayout vertical que contiene todo.
		JPanel contenido = new JPanel();
		contenido.setBackground(Color.WHITE);
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		// Borde compuesto: línea exterior oscura + margen interior vacío.
		contenido.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x1E293B)),
				BorderFactory.createEmptyBorder(22, 28, 22, 28)));
		// Icono de éxito creado con una clase anónima que implementa Icon.
		JLabel icono = new JLabel(new Icon() {
			/**
			 * Dibuja un círculo verde claro con un círculo verde y una marca de verificación dentro.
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
				// Círculo de fondo verde claro de 56 px.
				g2.setColor(new Color(0xDCFCE7));
				g2.fillOval(x, y, 56, 56);
				// Trazo verde de 2 px.
				g2.setColor(Colores.EXITO);
				g2.setStroke(new BasicStroke(2f));
				// Contorno de un círculo interior de 24 px.
				g2.drawOval(x + 16, y + 16, 24, 24);
				// drawPolyline une varios puntos con líneas: recibe las x, las y y cuántos puntos (3 forman la "palomita").
				g2.drawPolyline(new int[] { x + 22, x + 27, x + 35 }, new int[] { y + 28, y + 33, y + 23 }, 3);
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
		// Título centrado en negrita de 17 puntos.
		JLabel etiquetaTitulo = new JLabel(titulo, SwingConstants.CENTER);
		etiquetaTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
		etiquetaTitulo.setForeground(Colores.TEXTO);
		etiquetaTitulo.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));
		// Mensaje en HTML centrado con 300 px de ancho para que el texto salte de línea solo;
		// replace escapa &, < y > para que el texto no se interprete como etiquetas HTML.
		JLabel etiquetaMensaje = new JLabel("<html><div style='text-align:center;width:300px'>"
				+ mensaje.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</div></html>", SwingConstants.CENTER);
		etiquetaMensaje.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		etiquetaMensaje.setForeground(Colores.TEXTO);
		// Se centran y agregan las tres etiquetas con un mismo bucle sobre un arreglo creado en el momento.
		for (JLabel etiqueta : new JLabel[] { icono, etiquetaTitulo, etiquetaMensaje }) {
			etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
			contenido.add(etiqueta);
		}
		// Solo si hay detalles se agrega el separador y la lista. Se comprueba null primero:
		// && es de "cortocircuito", así que si detalles es null no se evalúa detalles.length.
		if (detalles != null && detalles.length > 0) {
			// Línea divisoria gris de 1 px de alto.
			JSeparator separador = new JSeparator();
			separador.setForeground(new Color(0xCBD5E1));
			separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
			contenido.add(Box.createVerticalStrut(10));
			contenido.add(separador);
			// Panel transparente con BoxLayout vertical para las líneas de detalle.
			JPanel lista = new JPanel();
			lista.setOpaque(false);
			lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
			lista.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
			// Una etiqueta por cada detalle.
			for (String detalle : detalles) {
				// Ternario: una línea vacía se cambia por un espacio para que la etiqueta conserve su altura.
				JLabel linea = new JLabel(detalle.isEmpty() ? " " : detalle);
				linea.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10).deriveFont(10.5f));
				linea.setForeground(new Color(0x475569));
				linea.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
				lista.add(linea);
			}
			// Contenedor con BorderLayout (escrito con nombre completo porque no está importado):
			// poner la lista en WEST la deja alineada a la izquierda en vez de centrada.
			JPanel contenedor = new JPanel(new java.awt.BorderLayout());
			contenedor.setOpaque(false);
			contenedor.add(lista, java.awt.BorderLayout.WEST);
			contenedor.setAlignmentX(Component.CENTER_ALIGNMENT);
			contenido.add(contenedor);
		}
		// Botón "Aceptar" que cierra el diálogo con dispose (lambda como ActionListener).
		BotonPrincipal aceptar = new BotonPrincipal("Aceptar", e -> dispose());
		aceptar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		aceptar.setAlignmentX(Component.CENTER_ALIGNMENT);
		aceptar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		contenido.add(Box.createVerticalStrut(16));
		contenido.add(aceptar);
		// El panel pasa a ser el contenido del diálogo; Enter pulsa "Aceptar".
		setContentPane(contenido);
		getRootPane().setDefaultButton(aceptar);
		// pack calcula el tamaño ideal; luego se fija el ancho en 400 px y el alto en como máximo 640 px (Math.min).
		pack();
		setSize(new Dimension(400, Math.min(getHeight(), 640)));
		// Centra el diálogo sobre la ventana padre.
		setLocationRelativeTo(padre);
	}

	/**
	 * Muestra el diálogo. Al ser modal, no regresa hasta que el usuario lo cierra.
	 */
	public void mostrar() {
		// setVisible(true) hace visible el diálogo y bloquea aquí mientras esté abierto.
		setVisible(true);
	}
}

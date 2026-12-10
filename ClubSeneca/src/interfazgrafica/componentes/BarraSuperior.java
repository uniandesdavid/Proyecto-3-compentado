// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// BasicStroke define el trazo de las líneas (su grosor).
import java.awt.BasicStroke;
// BorderLayout reparte el panel en cinco zonas: NORTH, SOUTH, EAST, WEST y CENTER.
import java.awt.BorderLayout;
// Color representa un color RGB.
import java.awt.Color;
// Component es la superclase de todos los elementos visuales; paintIcon lo recibe como parámetro.
import java.awt.Component;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado (grosor de trazo, suavizado...).
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// Icon es la interfaz de Swing para cualquier imagen pequeña que se dibuja junto a un texto.
import javax.swing.Icon;
// JLabel muestra texto e icono no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing.
import javax.swing.JPanel;
// SwingConstants agrupa constantes de alineación (LEFT, RIGHT...).
import javax.swing.SwingConstants;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Barra superior de la ventana principal: muestra a la izquierda la marca "Club Séneca" con un
 * icono de trofeo y a la derecha el nombre del usuario que inició sesión con un icono de persona.
 * <p>
 * Rol en el diseño: componente de la interfaz (vista), usado por la ventana principal.
 * <p>
 * Conceptos de POO: <b>herencia</b> (hereda de {@link JPanel}), <b>clases anónimas</b> que
 * <b>implementan la interfaz</b> {@link Icon} para dibujar los iconos a mano, y
 * <b>polimorfismo</b> al sobrescribir {@code paintComponent}.
 */
public class BarraSuperior extends JPanel {

	/** Etiqueta de la derecha que muestra el nombre del usuario conectado. */
	private JLabel etiquetaUsuario;

	/**
	 * Construye la barra con la marca del club y una etiqueta de usuario vacía.
	 */
	public BarraSuperior() {
		// super(...) llama al constructor de JPanel indicándole que use un BorderLayout.
		super(new BorderLayout());
		// Alto preferido de 48 px; el ancho 0 deja que el contenedor padre lo estire.
		setPreferredSize(new Dimension(0, 48));
		// Márgenes: 16 px a la izquierda y 60 px a la derecha.
		setBorder(new EmptyBorder(0, 16, 0, 60));
		// Etiqueta de la marca: texto + icono. "new Icon() { ... }" es una clase anónima:
		// se implementa la interfaz Icon en el mismo lugar, sin crear un archivo aparte.
		JLabel marca = new JLabel("Club Séneca", new Icon() {
			/**
			 * Dibuja un trofeo con líneas blancas.
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda del icono
			 * @param y coordenada vertical de la esquina superior izquierda del icono
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel convertida a Graphics2D para poder cambiar trazo y suavizado sin afectar al original.
				Graphics2D g2 = (Graphics2D) g.create();
				// Suavizado de bordes activado.
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				// Color blanco y trazo de 1.8 px de grosor.
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(1.8f));
				// drawArc dibuja un arco (x, y, ancho, alto, ángulo inicial, ángulo recorrido): la copa del trofeo.
				g2.drawArc(x + 4, y - 6, 12, 18, 180, 180);
				// drawLine dibuja una recta entre dos puntos: el borde superior de la copa.
				g2.drawLine(x + 4, y + 3, x + 16, y + 3);
				// Dos arcos pequeños para las asas izquierda y derecha.
				g2.drawArc(x, y + 3, 6, 6, 90, 180);
				g2.drawArc(x + 14, y + 3, 6, 6, 270, 180);
				// Línea vertical del pie del trofeo.
				g2.drawLine(x + 10, y + 12, x + 10, y + 16);
				// fillRect rellena un rectángulo: la base del trofeo.
				g2.fillRect(x + 5, y + 16, 11, 3);
				// Libera la copia del pincel.
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 21
			 */
			@Override
			public int getIconWidth() {
				return 21;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 19
			 */
			@Override
			public int getIconHeight() {
				return 19;
			}
			// SwingConstants.LEFT indica la alineación horizontal del contenido de la etiqueta.
		}, SwingConstants.LEFT);
		// Fuente de la barra definida en la clase Fuentes.
		marca.setFont(Fuentes.BARRA);
		marca.setForeground(Color.WHITE);
		// setIconTextGap fija la separación en píxeles entre el icono y el texto.
		marca.setIconTextGap(9);
		// Etiqueta del usuario: empieza sin texto y con otro icono hecho con una clase anónima.
		etiquetaUsuario = new JLabel("", new Icon() {
			/**
			 * Dibuja el icono de una persona: una cabeza (círculo) y un torso (rectángulo redondeado).
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda del icono
			 * @param y coordenada vertical de la esquina superior izquierda del icono
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel, suavizado, color blanco y trazo de 1.8 px.
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(1.8f));
				// drawOval dibuja el contorno de un óvalo; con ancho y alto iguales es un círculo (la cabeza).
				g2.drawOval(x + 5, y + 1, 8, 8);
				// drawRoundRect dibuja el contorno de un rectángulo con esquinas redondeadas (el torso).
				g2.drawRoundRect(x + 2, y + 11, 14, 8, 8, 8);
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 18
			 */
			@Override
			public int getIconWidth() {
				return 18;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 20
			 */
			@Override
			public int getIconHeight() {
				return 20;
			}
			// Contenido alineado a la derecha.
		}, SwingConstants.RIGHT);
		// Nombre del usuario en negrita, 13 puntos, color blanco.
		etiquetaUsuario.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		etiquetaUsuario.setForeground(Color.WHITE);
		etiquetaUsuario.setIconTextGap(7);
		// Con BorderLayout, WEST coloca la marca a la izquierda y EAST el usuario a la derecha.
		add(marca, BorderLayout.WEST);
		add(etiquetaUsuario, BorderLayout.EAST);
	}

	/**
	 * Muestra el nombre del usuario conectado en la parte derecha de la barra.
	 *
	 * @param nombre nombre que se mostrará; una cadena vacía lo oculta visualmente
	 */
	public void setUsuario(String nombre) {
		// setText cambia el texto de la etiqueta; Swing la repinta solo.
		etiquetaUsuario.setText(nombre);
	}

	/**
	 * Pinta el fondo de la barra con su color propio. Sobrescribe el método de {@link JPanel}.
	 *
	 * @param g contexto gráfico entregado por Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// Rellena todo el panel con el color de la barra superior.
		g.setColor(Colores.BARRA_SUPERIOR);
		g.fillRect(0, 0, getWidth(), getHeight());
	}
}

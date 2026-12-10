// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Component es la superclase de los elementos visuales.
import java.awt.Component;
// FlowLayout coloca los componentes en fila, uno tras otro, como palabras en un renglón.
import java.awt.FlowLayout;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// ButtonGroup agrupa botones para que solo uno pueda estar seleccionado a la vez.
import javax.swing.ButtonGroup;
// Icon es la interfaz para imágenes pequeñas.
import javax.swing.Icon;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// JRadioButton es el botón de opción redondo (selección única dentro de un grupo).
import javax.swing.JRadioButton;

/**
 * Grupo horizontal de botones de opción ("radio") donde solo se puede elegir una opción, con
 * círculos dibujados a mano. Se usa en formularios para elegir, por ejemplo, el tipo de cuenta.
 * <p>
 * Rol en el diseño: componente de la interfaz.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel}, <b>encapsulamiento</b> del
 * {@link ButtonGroup} en un atributo privado y dos <b>clases anónimas</b> que
 * <b>implementan la interfaz</b> {@link Icon}.
 */
public class GrupoRadio extends JPanel {

	/** Grupo que garantiza que solo un botón de opción esté marcado a la vez. */
	private ButtonGroup grupo;

	/**
	 * Crea un botón de opción por cada texto recibido; el primero queda marcado.
	 *
	 * @param opciones textos de las opciones, en orden
	 */
	public GrupoRadio(String[] opciones) {
		// FlowLayout alineado a la izquierda sin separación (0, 0); la separación la da el borde de cada botón.
		super(new FlowLayout(FlowLayout.LEFT, 0, 0));
		// Transparente para dejar ver el fondo del formulario.
		setOpaque(false);
		grupo = new ButtonGroup();
		// Icono de la opción NO seleccionada: un círculo vacío (clase anónima que implementa Icon).
		Icon vacio = new Icon() {
			/**
			 * Dibuja el contorno de un círculo.
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda
			 * @param y coordenada vertical de la esquina superior izquierda
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel con suavizado.
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				// drawOval dibuja solo el contorno del círculo.
				g2.setColor(Colores.TEXTO);
				g2.drawOval(x + 1, y + 1, 14, 14);
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 17
			 */
			@Override
			public int getIconWidth() {
				return 17;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 17
			 */
			@Override
			public int getIconHeight() {
				return 17;
			}
		};
		// Icono de la opción seleccionada: círculo relleno oscuro con un punto blanco en el centro.
		Icon lleno = new Icon() {
			/**
			 * Dibuja un círculo relleno con un punto blanco en el centro.
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda
			 * @param y coordenada vertical de la esquina superior izquierda
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel con suavizado.
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				// fillOval rellena el círculo exterior.
				g2.setColor(Colores.TEXTO);
				g2.fillOval(x + 1, y + 1, 15, 15);
				// Punto blanco central (Color escrito con nombre completo porque no está importado).
				g2.setColor(java.awt.Color.WHITE);
				g2.fillOval(x + 6, y + 6, 5, 5);
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return 17
			 */
			@Override
			public int getIconWidth() {
				return 17;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return 17
			 */
			@Override
			public int getIconHeight() {
				return 17;
			}
		};
		// for clásico con índice porque se necesita saber cuál es la primera opción (i == 0).
		for (int i = 0; i < opciones.length; i++) {
			// Un botón de opción con el texto correspondiente.
			JRadioButton radio = new JRadioButton(opciones[i]);
			// setActionCommand guarda un texto asociado al botón; getSeleccion lo lee después.
			radio.setActionCommand(opciones[i]);
			// Sin fondo y sin el marco que Swing dibuja al tener el foco.
			radio.setOpaque(false);
			radio.setFocusPainted(false);
			// setIcon fija el icono normal y setSelectedIcon el que se ve cuando está marcado.
			radio.setIcon(vacio);
			radio.setSelectedIcon(lleno);
			radio.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
			radio.setForeground(Colores.TEXTO);
			// 6 px entre el círculo y el texto.
			radio.setIconTextGap(6);
			// Margen derecho de 26 px para separar una opción de la siguiente.
			radio.setBorder(new javax.swing.border.EmptyBorder(2, 0, 2, 26));
			// La expresión booleana i == 0 marca solo la primera opción.
			radio.setSelected(i == 0);
			// Se agrega al grupo (lógica de selección única) y al panel (para que se vea).
			grupo.add(radio);
			add(radio);
		}
	}

	/**
	 * Devuelve el texto de la opción marcada.
	 *
	 * @return texto de la opción seleccionada, o cadena vacía si no hay ninguna
	 */
	public String getSeleccion() {
		// getSelection devuelve el modelo del botón marcado (o null); getActionCommand recupera el texto guardado.
		return grupo.getSelection() == null ? "" : grupo.getSelection().getActionCommand();
	}
}

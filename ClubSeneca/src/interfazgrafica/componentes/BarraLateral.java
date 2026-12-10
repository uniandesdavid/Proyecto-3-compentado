// Paquete de los componentes visuales reutilizables de la interfaz gráfica (botones, campos, tarjetas, barras...).
package interfazgrafica.componentes;

// Color representa un color RGB de AWT (la librería gráfica sobre la que se apoya Swing).
import java.awt.Color;
// Component es la superclase de todo elemento visual de AWT/Swing; aquí se usan sus constantes de alineación.
import java.awt.Component;
// Cursor permite cambiar la forma del puntero del ratón (por ejemplo, la "manita").
import java.awt.Cursor;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// Font describe un tipo de letra (familia, estilo y tamaño).
import java.awt.Font;
// Graphics es el "pincel" básico que Swing entrega para dibujar un componente.
import java.awt.Graphics;
// Graphics2D es la versión avanzada de Graphics (suavizado, grosores, formas redondeadas...).
import java.awt.Graphics2D;
// Rectangle guarda la posición (x, y) y el tamaño (ancho, alto) de una zona.
import java.awt.Rectangle;
// RenderingHints son "pistas" de dibujo, como activar el suavizado de bordes (antialiasing).
import java.awt.RenderingHints;
// ArrayList es la implementación de lista basada en un arreglo que crece solo.
import java.util.ArrayList;
// List es la interfaz de colecciones ordenadas; se programa contra la interfaz y no contra la implementación.
import java.util.List;
// Consumer es una interfaz funcional: recibe un valor y no devuelve nada (se usa con lambdas).
import java.util.function.Consumer;

// Box ofrece "rellenos" invisibles (espacios fijos o elásticos) para BoxLayout.
import javax.swing.Box;
// BoxLayout coloca los componentes uno tras otro en una sola fila o columna.
import javax.swing.BoxLayout;
// JButton es el botón de Swing que dispara eventos de acción al pulsarlo.
import javax.swing.JButton;
// JLabel muestra un texto (y opcionalmente un icono) que el usuario no puede editar.
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing donde se agregan otros componentes.
import javax.swing.JPanel;
// JSeparator dibuja una línea divisoria.
import javax.swing.JSeparator;
// SwingConstants agrupa constantes comunes como LEFT, RIGHT o CENTER.
import javax.swing.SwingConstants;
// EmptyBorder es un borde invisible que solo añade márgenes interiores.
import javax.swing.border.EmptyBorder;

/**
 * Barra lateral izquierda de la ventana principal: muestra el título del menú del rol
 * (socio, empleado, administrador...) y una lista vertical de opciones como botones planos,
 * resaltando la opción activa y, al final, el botón "Cerrar sesión".
 * <p>
 * Rol en el diseño: componente de la interfaz (vista). No conoce la lógica del club; solo avisa,
 * mediante un {@link Consumer} recibido desde fuera, qué opción eligió el usuario. Así la vista
 * queda desacoplada del controlador.
 * <p>
 * La usan la ventana principal y los paneles de cada rol para construir su menú.
 * <p>
 * Conceptos de POO: <b>herencia</b> (hereda de {@link JPanel}, así que "es un" panel de Swing),
 * <b>encapsulamiento</b> (atributos privados que solo se modifican con sus métodos) y
 * <b>polimorfismo</b> al sobrescribir {@code paintComponent} para dibujar su propio fondo.
 */
public class BarraLateral extends JPanel {

	/** Etiqueta con el título del menú que se muestra arriba de las opciones. */
	private JLabel titulo;
	/** Botones de las opciones del menú, en el mismo orden en que se muestran. */
	private List<JButton> opciones;
	/** Botón de la opción seleccionada ahora; se pinta resaltado. Es {@code null} si no hay ninguna. */
	private JButton opcionActiva;

	// Bloque inicializador de instancia: se ejecuta en cada "new BarraLateral()", antes del cuerpo del constructor.
	// Como la clase no declara constructor, Java crea uno por defecto vacío y este bloque hace la configuración.
	{
		// Ancho preferido de 220 px; el alto 0 deja que el layout del padre decida la altura.
		setPreferredSize(new Dimension(220, 0));
		// BoxLayout en el eje Y apila los componentes de arriba hacia abajo, uno debajo del otro.
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		// Margen interior: arriba 14, izquierda 8, abajo 12, derecha 8 píxeles.
		setBorder(new EmptyBorder(14, 8, 12, 8));
		// Se crea la etiqueta del título, todavía sin texto.
		titulo = new JLabel();
		// Letra sans serif normal de 12 puntos.
		titulo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		// setForeground fija el color del texto; 0x8CA4CF es un azul grisáceo en hexadecimal RGB.
		titulo.setForeground(new Color(0x8CA4CF));
		// Margen para separar el título de la primera opción.
		titulo.setBorder(new EmptyBorder(0, 8, 10, 0));
		// En BoxLayout, setAlignmentX indica cómo alinear horizontalmente el componente (aquí a la izquierda).
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		// Lista vacía de botones; el operador diamante <> deduce el tipo JButton.
		opciones = new ArrayList<>();
	}

	/**
	 * Reconstruye el menú completo: borra lo anterior, pone el título y crea un botón por opción.
	 *
	 * @param titulo   texto que aparece arriba del menú (por ejemplo, el nombre del rol)
	 * @param opciones textos de las opciones, en el orden en que se mostrarán
	 * @param alElegir acción que se ejecuta al pulsar una opción; recibe el texto de la opción elegida
	 */
	public void setMenu(String titulo, String[] opciones, Consumer<String> alElegir) {
		// removeAll quita todos los componentes hijos del panel para empezar de cero.
		removeAll();
		// this.opciones es el atributo; "opciones" sin this es el parámetro (sombreado de nombres).
		this.opciones.clear();
		// Al reconstruir el menú no queda ninguna opción seleccionada.
		opcionActiva = null;
		// Se cambia el texto de la etiqueta del título y se vuelve a agregar al panel.
		this.titulo.setText(titulo);
		add(this.titulo);
		// for-each: recorre cada texto del arreglo de opciones.
		for (String opcion : opciones) {
			// Se crea un botón con el texto de la opción.
			JButton boton = new JButton(opcion);
			// deriveFont crea una copia de la fuente con otro tamaño (12.5 puntos, por eso el float).
			boton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12).deriveFont(12.5f));
			// Texto en blanco porque el fondo de la barra es oscuro.
			boton.setForeground(Color.WHITE);
			// El texto del botón se alinea a la izquierda, como en un menú.
			boton.setHorizontalAlignment(SwingConstants.LEFT);
			// Las cuatro llamadas siguientes quitan el aspecto estándar del botón (relleno, borde, marco de foco y fondo)
			// para que parezca un elemento plano de menú; el resaltado lo dibuja paintComponent de la barra.
			boton.setContentAreaFilled(false);
			boton.setBorderPainted(false);
			boton.setFocusPainted(false);
			boton.setOpaque(false);
			// Márgenes internos del botón.
			boton.setBorder(new EmptyBorder(6, 12, 6, 8));
			// Alineado a la izquierda dentro del BoxLayout.
			boton.setAlignmentX(Component.LEFT_ALIGNMENT);
			// Tamaño máximo: tan ancho como se pueda (Integer.MAX_VALUE) y 30 px de alto, para que ocupe toda la barra.
			boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
			// Cursor de "manita" al pasar el ratón, para indicar que se puede pulsar.
			boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			// addActionListener registra qué hacer al pulsar; la lambda "e -> ..." implementa ActionListener.
			// Consumer.accept entrega el texto de la opción a quien construyó el menú (normalmente un controlador).
			boton.addActionListener(e -> alElegir.accept(opcion));
			// Se guarda el botón en la lista (para poder resaltarlo después) y se agrega al panel.
			this.opciones.add(boton);
			add(boton);
			// createVerticalStrut crea un espacio vertical fijo de 2 px entre botones.
			add(Box.createVerticalStrut(2));
		}
		// revalidate le pide al layout que recalcule posiciones porque cambiaron los hijos.
		revalidate();
		// repaint solicita volver a dibujar el panel en pantalla.
		repaint();
	}

	/**
	 * Marca como activa (resaltada) la opción cuyo texto coincide con el recibido.
	 *
	 * @param opcion texto de la opción que se debe resaltar; si no existe, no queda ninguna resaltada
	 */
	public void marcarActiva(String opcion) {
		// Se parte de "ninguna activa".
		opcionActiva = null;
		// Se busca el botón cuyo texto sea igual al pedido.
		for (JButton boton : opciones) {
			// equals compara el contenido de los textos (== compararía referencias, no el texto).
			if (boton.getText().equals(opcion)) {
				opcionActiva = boton;
			}
		}
		// Se vuelve a dibujar para que paintComponent pinte el resaltado en el nuevo botón.
		repaint();
	}

	/**
	 * Agrega al final de la barra un separador y el botón "Cerrar sesión".
	 * Debe llamarse después de {@link #setMenu(String, String[], Consumer)}.
	 *
	 * @param accion código que se ejecuta al pulsar "Cerrar sesión" ({@link Runnable}: sin parámetros ni retorno)
	 */
	public void setAlCerrarSesion(Runnable accion) {
		// createVerticalGlue es un "pegamento" elástico que ocupa todo el espacio libre y empuja lo siguiente al fondo.
		add(Box.createVerticalGlue());
		// Línea divisoria entre las opciones y el botón de cerrar sesión.
		JSeparator separador = new JSeparator();
		separador.setForeground(new Color(0x47516E));
		// El fondo del separador usa la constante de color de la barra lateral (definida en la clase Colores).
		separador.setBackground(Colores.BARRA_LATERAL);
		// Máximo 1 px de alto para que el BoxLayout no lo estire.
		separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		separador.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(separador);
		// Espacio fijo de 8 px bajo el separador.
		add(Box.createVerticalStrut(8));
		// Botón de cerrar sesión con el mismo estilo plano que las opciones del menú.
		JButton cerrar = new JButton("Cerrar sesión");
		cerrar.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12).deriveFont(12.5f));
		cerrar.setForeground(Color.WHITE);
		cerrar.setHorizontalAlignment(SwingConstants.LEFT);
		// Se quita el aspecto estándar de botón para que se vea plano.
		cerrar.setContentAreaFilled(false);
		cerrar.setBorderPainted(false);
		cerrar.setFocusPainted(false);
		cerrar.setOpaque(false);
		cerrar.setBorder(new EmptyBorder(8, 12, 8, 8));
		cerrar.setAlignmentX(Component.LEFT_ALIGNMENT);
		cerrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		cerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		// Al pulsar se ejecuta el Runnable recibido con run(); la lambda ignora el evento "e".
		cerrar.addActionListener(e -> accion.run());
		add(cerrar);
		// Se recalcula la distribución y se redibuja.
		revalidate();
		repaint();
	}

	/**
	 * Vacía la barra lateral por completo (sin título ni opciones), por ejemplo al cerrar sesión.
	 */
	public void limpiar() {
		// Quita todos los componentes y vacía la lista de botones.
		removeAll();
		opciones.clear();
		// No queda opción activa y el título queda en blanco.
		opcionActiva = null;
		titulo.setText("");
		// Se recalcula y se redibuja el panel vacío.
		revalidate();
		repaint();
	}

	/**
	 * Dibuja el fondo oscuro de la barra y, si hay opción activa, un rectángulo redondeado detrás de ella.
	 * Sobrescribe (polimorfismo) el método de {@link JPanel} que Swing llama cada vez que hay que pintar.
	 *
	 * @param g contexto gráfico que entrega Swing para dibujar
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// g.create() hace una copia del pincel para no alterar el original; el cast lo convierte a Graphics2D.
		Graphics2D g2 = (Graphics2D) g.create();
		// Activa el suavizado para que las esquinas redondeadas no se vean dentadas.
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Pinta todo el panel con el color de fondo de la barra lateral.
		g2.setColor(Colores.BARRA_LATERAL);
		g2.fillRect(0, 0, getWidth(), getHeight());
		// Solo si hay una opción activa se dibuja el resaltado.
		if (opcionActiva != null) {
			// getBounds devuelve la posición y tamaño del botón dentro de este panel.
			Rectangle zona = opcionActiva.getBounds();
			g2.setColor(Colores.OPCION_ACTIVA);
			// fillRoundRect rellena un rectángulo con esquinas redondeadas de 10 px de diámetro.
			g2.fillRoundRect(zona.x, zona.y, zona.width, zona.height, 10, 10);
		}
		// dispose libera la copia del pincel creada con create().
		g2.dispose();
	}
}

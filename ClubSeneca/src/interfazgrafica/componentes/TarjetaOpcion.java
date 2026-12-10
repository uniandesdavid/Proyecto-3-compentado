// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Cursor permite cambiar la forma del puntero del ratón.
import java.awt.Cursor;
// Font describe un tipo de letra.
import java.awt.Font;
// MouseAdapter es una clase con todos los métodos de ratón vacíos; se hereda y se sobrescribe solo el que interesa.
import java.awt.event.MouseAdapter;
// MouseEvent describe un evento del ratón (clic, movimiento...).
import java.awt.event.MouseEvent;

// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// SwingConstants agrupa constantes de alineación.
import javax.swing.SwingConstants;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta pulsable que representa una opción de un menú en forma de cuadrícula (por ejemplo,
 * "Gráfica de pastel" o "Registrar socio"). Muestra un icono opcional y un título; al hacer clic
 * ejecuta una acción.
 * <p>
 * Rol en el diseño: componente de la interfaz usado por las pantallas de inicio de cada rol y
 * por la pantalla de gráficas.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Tarjeta} (reutiliza su dibujo y layout);
 * <b>sobrecarga de constructores</b>; <b>clase anónima</b> que hereda de {@link MouseAdapter}.
 */
public class TarjetaOpcion extends Tarjeta {

	/** Texto principal de la tarjeta. */
	private String titulo;
	/** Explicación de la opción; se muestra como globo de ayuda (tooltip) al pasar el ratón. */
	private String descripcion;
	/** Nombre del icono de {@link Iconos} a mostrar, o {@code null} si no lleva icono. */
	private String icono;

	/**
	 * Crea una tarjeta de opción sin icono.
	 *
	 * @param titulo      texto principal
	 * @param descripcion texto de ayuda al pasar el ratón; puede ser {@code null}
	 * @param accion      código a ejecutar al hacer clic
	 */
	public TarjetaOpcion(String titulo, String descripcion, Runnable accion) {
		// Delega en el constructor de 4 parámetros pasando null como icono (encadenamiento con this(...)).
		this(titulo, descripcion, null, accion);
	}

	/**
	 * Crea una tarjeta de opción con icono.
	 *
	 * @param titulo      texto principal
	 * @param descripcion texto de ayuda al pasar el ratón; puede ser {@code null} o vacío
	 * @param icono       nombre del icono para {@link Iconos#crear(String, int, java.awt.Color)}, o {@code null}
	 * @param accion      código a ejecutar al hacer clic ({@link Runnable}: sin parámetros ni retorno)
	 */
	public TarjetaOpcion(String titulo, String descripcion, String icono, Runnable accion) {
		// super() construye la parte de Tarjeta (borde, layout apilado, transparencia).
		super();
		// this.x distingue el atributo del parámetro con el mismo nombre.
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.icono = icono;
		// Solo si se pidió un icono se agrega su etiqueta.
		if (this.icono != null) {
			// Iconos.crear fabrica el dibujo vectorial de 16 px; JLabel lo muestra.
			JLabel imagen = new JLabel(Iconos.crear(this.icono, 16, Colores.TEXTO));
			// setName pone un nombre interno al componente (no se ve en pantalla); sirve para encontrarlo, por ejemplo en pruebas.
			imagen.setName("icono:" + this.icono);
			imagen.setHorizontalAlignment(SwingConstants.LEFT);
			imagen.setBorder(new EmptyBorder(4, 2, 0, 0));
			add(imagen);
		}
		// Etiqueta del título; "estilo" = TRUE evita que el layout de Tarjeta le ponga la fuente de formulario.
		JLabel etiqueta = new JLabel(this.titulo);
		etiqueta.putClientProperty("estilo", Boolean.TRUE);
		etiqueta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		etiqueta.setForeground(Colores.TEXTO);
		// Ternario: sin icono se deja más espacio arriba (30 px) para que la tarjeta tenga una altura parecida.
		etiqueta.setBorder(new EmptyBorder(this.icono == null ? 30 : 10, 2, 4, 0));
		add(etiqueta);
		// Si hay descripción, setToolTipText la muestra en un globo al dejar el ratón sobre la tarjeta.
		if (this.descripcion != null && !this.descripcion.isEmpty()) {
			setToolTipText(this.descripcion);
		}
		// Cursor de "manita" para indicar que la tarjeta se puede pulsar.
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		// addMouseListener registra un oyente de ratón. Se usa una clase anónima que hereda de MouseAdapter
		// y sobrescribe solo mouseClicked (MouseListener es una interfaz con 5 métodos; el adaptador evita escribirlos todos).
		addMouseListener(new MouseAdapter() {
			/**
			 * Ejecuta la acción de la tarjeta al hacer clic sobre ella.
			 *
			 * @param e datos del clic (no se usan)
			 */
			@Override
			public void mouseClicked(MouseEvent e) {
				// run() ejecuta el código que pasó quien creó la tarjeta.
				accion.run();
			}
		});
	}
}

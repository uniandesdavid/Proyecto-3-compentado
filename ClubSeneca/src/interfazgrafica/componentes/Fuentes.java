// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Font describe un tipo de letra: familia, estilo (normal, negrita...) y tamaño en puntos.
import java.awt.Font;

/**
 * Tipos de letra comunes de la interfaz, reunidos en un solo lugar para que todas las pantallas
 * se vean iguales.
 * <p>
 * Rol en el diseño: clase de constantes de la interfaz; la usan componentes y paneles.
 * <p>
 * Conceptos de POO: atributos <b>{@code static final}</b> (constantes de clase, se usan como
 * {@code Fuentes.TITULO} sin crear objetos).
 */
public class Fuentes {

	/** Títulos de las pantallas: sans serif normal de 20 puntos. */
	public static final Font TITULO = new Font(Font.SANS_SERIF, Font.PLAIN, 20);
	/** Subtítulos bajo el título: 12 puntos. */
	public static final Font SUBTITULO = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
	/** Etiquetas de los campos de formulario: deriveFont crea una copia de 10.5 puntos. */
	public static final Font ETIQUETA = new Font(Font.SANS_SERIF, Font.PLAIN, 11).deriveFont(10.5f);
	/** Texto de los botones: negrita de 11 puntos. */
	public static final Font BOTON = new Font(Font.SANS_SERIF, Font.BOLD, 11);
	/** Marca "Club Séneca" de la barra superior: negrita de 15 puntos. */
	public static final Font BARRA = new Font(Font.SANS_SERIF, Font.BOLD, 15);
}

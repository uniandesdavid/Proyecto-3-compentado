// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;

/**
 * Paleta de colores de toda la interfaz gráfica, reunida en un solo lugar para que todas las
 * pantallas usen exactamente los mismos tonos y se puedan cambiar desde aquí.
 * <p>
 * Rol en el diseño: clase de constantes de la interfaz; la usan casi todos los componentes y paneles.
 * <p>
 * Conceptos de POO: atributos <b>{@code static final}</b>: pertenecen a la clase (no a un objeto),
 * se usan como {@code Colores.TEXTO} sin crear instancias, y no pueden reasignarse.
 */
public class Colores {

	/** Fondo de la barra superior (azul casi negro). */
	public static final Color BARRA_SUPERIOR = new Color(0x0D1424);
	/** Fondo de la barra lateral (azul marino oscuro). */
	public static final Color BARRA_LATERAL = new Color(0x16203B);
	/** Resaltado de la opción seleccionada en la barra lateral. */
	public static final Color OPCION_ACTIVA = new Color(0x47516E);
	/** Fondo general del área de contenido (gris azulado muy claro). */
	public static final Color FONDO = new Color(0xF0F3F9);
	/** Color del texto principal. */
	public static final Color TEXTO = new Color(0x0F172A);
	/** Color del texto secundario o de ayuda (gris). */
	public static final Color TEXTO_SECUNDARIO = new Color(0x64748B);
	/** Fondo del botón principal (casi negro). */
	public static final Color BOTON_PRINCIPAL = new Color(0x0A0A0A);
	/** Rojo de las acciones destructivas (eliminar, dar de baja). */
	public static final Color DESTRUCTIVO = new Color(0xEF3340);
	/** Verde de los mensajes de éxito. */
	public static final Color EXITO = new Color(0x16A34A);
	/** Rojo de los mensajes de error. */
	public static final Color ERROR = new Color(0xD9534F);
}

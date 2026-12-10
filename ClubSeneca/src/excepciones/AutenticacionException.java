// Paquete que reúne todas las excepciones propias del club.
package excepciones;

/**
 * Excepción abstracta que agrupa los errores de autenticación y de permisos: credenciales incorrectas al iniciar sesión o un usuario que intenta una acción que no le corresponde.
 * <p>
 * Hereda de {@link ClubSenecaException}, así que también es una excepción comprobada (checked):
 * los métodos que lanzan alguna de sus subclases deben declararla con {@code throws}.
 * <p>
 * Para qué sirve agrupar: permite capturar con un solo
 * {@code catch (AutenticacionException e)} todos los errores de este tema, o declarar
 * {@code throws AutenticacionException} en lugar de listar cada subclase.
 * <p>
 * Concepto de POO: clase abstracta y herencia. No se instancia directamente; se lanzan
 * sus subclases concretas, que indican el error exacto.
 */
public abstract class AutenticacionException extends ClubSenecaException {

	// serialVersionUID es el número de versión que Java usa al serializar (convertir a bytes) un objeto.
	// Exception implementa Serializable, así que se declara para evitar el aviso del compilador.
	private static final long serialVersionUID = 1L;

	/**
	 * Crea la excepción con un mensaje que explica el error.
	 * Solo lo usan las subclases mediante {@code super(mensaje)}, porque la clase es abstracta.
	 *
	 * @param mensaje texto legible que describe el error; se recupera con {@code getMessage()}
	 */
	public AutenticacionException(String mensaje) {
		// super(mensaje) pasa el mensaje hacia arriba en la jerarquía hasta Exception, que lo guarda
		super(mensaje);
	}
}

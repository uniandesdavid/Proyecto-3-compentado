// Paquete que reúne todas las excepciones propias del club.
package excepciones;

/**
 * Excepción abstracta que agrupa los errores de los turnos de los empleados y entrenadores: horas fuera del turno o turnos que dejan horas sin cobertura.
 * <p>
 * Hereda de {@link ClubSenecaException}, así que también es una excepción comprobada (checked):
 * los métodos que lanzan alguna de sus subclases deben declararla con {@code throws}.
 * <p>
 * Para qué sirve agrupar: permite capturar con un solo
 * {@code catch (TurnoException e)} todos los errores de este tema, o declarar
 * {@code throws TurnoException} en lugar de listar cada subclase.
 * <p>
 * Concepto de POO: clase abstracta y herencia. No se instancia directamente; se lanzan
 * sus subclases concretas, que indican el error exacto.
 */
public abstract class TurnoException extends ClubSenecaException {

	// serialVersionUID es el número de versión que Java usa al serializar (convertir a bytes) un objeto.
	// Exception implementa Serializable, así que se declara para evitar el aviso del compilador.
	private static final long serialVersionUID = 1L;

	/**
	 * Crea la excepción con un mensaje que explica el error.
	 * Solo lo usan las subclases mediante {@code super(mensaje)}, porque la clase es abstracta.
	 *
	 * @param mensaje texto legible que describe el error; se recupera con {@code getMessage()}
	 */
	public TurnoException(String mensaje) {
		// super(mensaje) pasa el mensaje hacia arriba en la jerarquía hasta Exception, que lo guarda
		super(mensaje);
	}
}

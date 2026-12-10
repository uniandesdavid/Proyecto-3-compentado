// Paquete que reúne todas las excepciones propias del club.
package excepciones;

/**
 * Excepción que se lanza cuando un dato recibido no es válido: un tipo de competencia desconocido, una estadística inexistente, fechas vacías o al revés, cantidades, cupos, puntos o propinas fuera de rango, datos obligatorios de un torneo que faltan, etc..
 * <p>
 * La lanzan: muchas clases Central* y los controladores al validar las entradas. Normalmente llega hasta la interfaz gráfica, que la captura como
 * {@link ClubSenecaException} y muestra su mensaje al usuario.
 * <p>
 * Hereda de {@link TiendaException}, por lo que es una excepción comprobada (checked): todo método
 * que la lance debe declararla con {@code throws} y quien lo llame debe capturarla o
 * declararla también. El tipo de la clase ya dice qué regla falló; el mensaje da los detalles
 * (qué equipo, qué jugador, qué cantidad...).
 * <p>
 * Concepto de POO: herencia. Es una clase concreta (se puede hacer {@code new}) que
 * especializa a su clase padre sin añadir atributos ni métodos nuevos.
 */
public class ValorInvalidoException extends TiendaException {

	// serialVersionUID es el número de versión que Java usa al serializar (convertir a bytes) un objeto.
	// Exception implementa Serializable, así que se declara para evitar el aviso del compilador.
	private static final long serialVersionUID = 1L;

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 * Se usa así: {@code throw new ValorInvalidoException("...detalle del error...");}
	 *
	 * @param mensaje texto que explica qué pasó; se recupera con {@code getMessage()}
	 */
	public ValorInvalidoException(String mensaje) {
		// super(mensaje) llama al constructor de TiendaException, que lo sube hasta Exception para guardarlo
		super(mensaje);
	}
}

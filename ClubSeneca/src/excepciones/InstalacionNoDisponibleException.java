// Paquete que reúne todas las excepciones propias del club.
package excepciones;

/**
 * Excepción que se lanza cuando la instalación no está libre en las horas pedidas, la reserva se cruza con otra o no se indicó ninguna hora.
 * <p>
 * La lanzan: Instalacion, CentralReservas, ControladorSocio y ControladorEntrenador. Normalmente llega hasta la interfaz gráfica, que la captura como
 * {@link ClubSenecaException} y muestra su mensaje al usuario.
 * <p>
 * Hereda de {@link InstalacionException}, por lo que es una excepción comprobada (checked): todo método
 * que la lance debe declararla con {@code throws} y quien lo llame debe capturarla o
 * declararla también. El tipo de la clase ya dice qué regla falló; el mensaje da los detalles
 * (qué equipo, qué jugador, qué cantidad...).
 * <p>
 * Concepto de POO: herencia. Es una clase concreta (se puede hacer {@code new}) que
 * especializa a su clase padre sin añadir atributos ni métodos nuevos.
 */
public class InstalacionNoDisponibleException extends InstalacionException {

	// serialVersionUID es el número de versión que Java usa al serializar (convertir a bytes) un objeto.
	// Exception implementa Serializable, así que se declara para evitar el aviso del compilador.
	private static final long serialVersionUID = 1L;

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 * Se usa así: {@code throw new InstalacionNoDisponibleException("...detalle del error...");}
	 *
	 * @param mensaje texto que explica qué pasó; se recupera con {@code getMessage()}
	 */
	public InstalacionNoDisponibleException(String mensaje) {
		// super(mensaje) llama al constructor de InstalacionException, que lo sube hasta Exception para guardarlo
		super(mensaje);
	}
}

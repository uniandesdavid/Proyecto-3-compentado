// Paquete que reúne todas las excepciones propias del club.
package excepciones;

/**
 * Excepción raíz (la "madre") de todas las excepciones propias del Club Deportivo Séneca.
 * <p>
 * Por qué existen excepciones propias: Java trae excepciones genéricas (IOException,
 * IllegalArgumentException...), pero no dicen nada de las reglas del club. Al crear una
 * clase por cada regla de negocio que puede fallar (camiseta repetida, cupos agotados,
 * puntos insuficientes...), el código que llama puede reconocer exactamente qué pasó y
 * la interfaz puede mostrar al usuario un mensaje claro.
 * <p>
 * Checked vs unchecked: esta clase hereda de {@link Exception} y NO de
 * {@link RuntimeException}, así que es una excepción <b>comprobada</b> (checked). El
 * compilador obliga a que todo método que pueda lanzarla lo declare con
 * {@code throws} y a que quien lo llame la capture con try/catch o la vuelva a declarar.
 * Así ningún error de negocio queda olvidado. Las unchecked (RuntimeException) no tienen
 * esa obligación y se reservan para errores de programación.
 * <p>
 * Jerarquía: de esta clase heredan familias abstractas por tema (AutenticacionException,
 * CompetenciaException, EntrenamientoException, EquipoException, InstalacionException,
 * PartidoException, TiendaException, TorneoException, TurnoException) y algunas
 * excepciones generales concretas (ElementoDuplicadoException, ElementoNoEncontradoException,
 * PersistenciaException). Gracias al polimorfismo, un solo
 * {@code catch (ClubSenecaException e)} atrapa cualquiera de ellas; así lo hacen las
 * pantallas de la interfaz gráfica, que muestran {@code e.getMessage()} en un diálogo.
 * <p>
 * Concepto de POO: herencia y clase abstracta. Es {@code abstract}, por lo que no se
 * puede hacer {@code new ClubSenecaException(...)}: siempre se lanza una subclase concreta
 * que dice qué tipo de error ocurrió.
 */
public abstract class ClubSenecaException extends Exception {

	// serialVersionUID es el número de versión que Java usa al serializar (convertir a bytes) un objeto.
	// Exception implementa Serializable, así que se declara para evitar el aviso del compilador.
	private static final long serialVersionUID = 1L;

	/**
	 * Crea la excepción con un mensaje que explica el error.
	 * Solo lo usan las subclases mediante {@code super(mensaje)}, porque la clase es abstracta.
	 *
	 * @param mensaje texto legible para el usuario que describe qué regla se incumplió;
	 *                después se recupera con {@code getMessage()}
	 */
	public ClubSenecaException(String mensaje) {
		// super(mensaje) llama al constructor de Exception, que guarda el mensaje para getMessage()
		super(mensaje);
	}
}

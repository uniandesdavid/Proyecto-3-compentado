// Paquete del modelo de usuarios.
package usuarios;

/**
 * Entrenador del club: un tipo de {@link Empleado} (capa de modelo).
 * <p>
 * Hereda turnos, código de descuento y puntos de {@link Empleado}; solo concreta su tipo.
 * El tipo importa en la regla de cobertura de {@link CentralCambioTurno}: en cada hora de
 * atención del club debe haber al menos 2 entrenadores trabajando.
 * <p>
 * Concepto de POO: <b>herencia de varios niveles</b> (Entrenador → Empleado → Usuario) y
 * <b>sobrescritura</b> de {@link #getTipo()}, el único método abstracto que le faltaba
 * implementar para poder ser una clase concreta.
 */
public class Entrenador extends Empleado {

	/**
	 * Crea un entrenador.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param codigoDescuentoTienda código de descuento propio del entrenador
	 */
	public Entrenador(String username, String password, String codigoDescuentoTienda) {
		// Llama al constructor de Empleado, que a su vez llama al de Usuario.
		super(username, password, codigoDescuentoTienda);
	}

	/**
	 * Implementa el método abstracto heredado de {@link Usuario}.
	 *
	 * @return siempre {@code "Entrenador"}
	 */
	@Override
	public String getTipo() {
		return "Entrenador";
	}
}

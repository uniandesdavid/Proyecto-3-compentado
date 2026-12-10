// Paquete del modelo de usuarios.
package usuarios;

/**
 * Fisioterapeuta del club: otro tipo de {@link Empleado} (capa de modelo).
 * <p>
 * Igual que {@link Entrenador}, solo concreta su tipo. En la regla de cobertura de
 * {@link CentralCambioTurno} debe haber al menos 1 fisioterapeuta en cada hora de atención.
 * <p>
 * Concepto de POO: <b>herencia</b> (Fisioterapeuta → Empleado → Usuario) y
 * <b>sobrescritura</b> de {@link #getTipo()}.
 */
public class Fisioterapeuta extends Empleado {

	/**
	 * Crea un fisioterapeuta.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param codigoDescuentoTienda código de descuento propio del fisioterapeuta
	 */
	public Fisioterapeuta(String username, String password, String codigoDescuentoTienda) {
		// Llama al constructor de Empleado, que a su vez llama al de Usuario.
		super(username, password, codigoDescuentoTienda);
	}

	/**
	 * Implementa el método abstracto heredado de {@link Usuario}.
	 *
	 * @return siempre {@code "Fisioterapeuta"}
	 */
	@Override
	public String getTipo() {
		return "Fisioterapeuta";
	}
}

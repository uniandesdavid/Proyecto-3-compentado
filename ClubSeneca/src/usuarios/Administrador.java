// Paquete del modelo de usuarios.
package usuarios;

/**
 * Administrador del club: el usuario con más permisos (gestiona instalaciones, torneos,
 * jugadores, aprueba o rechaza solicitudes de cambio de turno...).
 * <p>
 * No añade atributos ni comportamiento propio: lo que puede hacer lo decide la capa de
 * controladores ({@code ControladorAdministrador}) y la interfaz, que reconocen su tipo
 * mediante {@link #getTipo()}.
 * <p>
 * Concepto de POO: <b>herencia</b> directa de {@link Usuario} y <b>sobrescritura</b> de su
 * método abstracto. Es una clase concreta (se puede instanciar).
 */
public class Administrador extends Usuario {

	/**
	 * Crea un administrador con sus credenciales.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 */
	public Administrador(String username, String password) {
		// Delega todo en el constructor del padre Usuario.
		super(username, password);
	}

	/**
	 * Implementa el método abstracto de {@link Usuario}.
	 *
	 * @return siempre {@code "Administrador"}
	 */
	@Override
	public String getTipo() {
		return "Administrador";
	}
}

// Paquete del modelo de usuarios.
package usuarios;

/**
 * Persona externa al club, ni socio ni estudiante (capa de modelo). Como
 * {@link EstudianteNoSocio}, solo puede participar en torneos mediante un
 * {@code ControladorParticipante}.
 * <p>
 * Su estructura es idéntica a {@link EstudianteNoSocio}; existen como clases separadas
 * para que el sistema pueda distinguirlas por su tipo y aplicarles reglas distintas.
 * <p>
 * Concepto de POO: <b>herencia</b> de {@link Usuario} y <b>sobrescritura</b> de
 * {@link #getTipo()}.
 */
public class PersonaExterna extends Usuario {

	/** Nombre real de la persona. */
	private String nombre;

	/**
	 * Crea una persona externa.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param nombre nombre real de la persona
	 */
	public PersonaExterna(String username, String password, String nombre) {
		// Inicializa la parte común (Usuario) y luego el atributo propio.
		super(username, password);
		this.nombre = nombre;
	}

	/**
	 * Devuelve el nombre real de la persona.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Implementa el método abstracto de {@link Usuario}.
	 *
	 * @return siempre {@code "PersonaExterna"}
	 */
	@Override
	public String getTipo() {
		return "PersonaExterna";
	}
}

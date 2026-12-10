// Paquete del modelo de usuarios.
package usuarios;

/**
 * Estudiante que no es socio del club (capa de modelo). Se registra él mismo desde la
 * ventana de inicio y su único permiso es participar en torneos: la central le asigna un
 * {@code ControladorParticipante} (inscribirse solo, en pareja o retirarse), sin reservas,
 * puntos ni descuentos de socio.
 * <p>
 * Concepto de POO: <b>herencia</b> de {@link Usuario}, añadiendo un atributo propio
 * ({@link #nombre}) y <b>sobrescribiendo</b> {@link #getTipo()}.
 */
public class EstudianteNoSocio extends Usuario {

	/** Nombre real del estudiante. */
	private String nombre;

	/**
	 * Crea un estudiante no socio.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param nombre nombre real del estudiante
	 */
	public EstudianteNoSocio(String username, String password, String nombre) {
		// Inicializa la parte común (Usuario) y luego el atributo propio.
		super(username, password);
		this.nombre = nombre;
	}

	/**
	 * Devuelve el nombre real del estudiante.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Implementa el método abstracto de {@link Usuario}.
	 *
	 * @return siempre {@code "EstudianteNoSocio"}
	 */
	@Override
	public String getTipo() {
		return "EstudianteNoSocio";
	}
}

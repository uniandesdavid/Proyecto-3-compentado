package torneos;

/**
 * Una sola persona inscrita en un torneo individual de modalidad "sencillos".
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea
 * {@link CentralTorneos#inscribirIndividual} y la revisan {@link Torneo}
 * (nivel, duplicados) y {@link TorneoCompetitivo} (los empleados no reciben premio en efectivo).
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link ParticipanteTorneo}
 * e <b>implementa</b> sus métodos abstractos devolviendo un solo integrante.
 */
public class ParticipanteIndividual extends ParticipanteTorneo {

	/** Nombre de usuario de la persona inscrita. */
	private String username;
	/** Nivel de juego con el que se inscribe ("Principiante", "Intermedio" o "Avanzado"). */
	private String nivel;
	/** true si la persona es empleado del club (afecta la tarifa y los premios). */
	private Boolean esEmpleado;

	/**
	 * Crea un participante individual. Su nombre para mostrar es el mismo username.
	 *
	 * @param idParticipante identificador único
	 * @param username nombre de usuario
	 * @param nivel nivel de juego
	 * @param esEmpleado true si es empleado del club
	 */
	public ParticipanteIndividual(String idParticipante, String username, String nivel, Boolean esEmpleado) {
		// El constructor del padre recibe el username como "nombre".
		super(idParticipante, username);
		this.username = username;
		this.nivel = nivel;
		this.esEmpleado = esEmpleado;
	}

	/**
	 * Devuelve el nombre de usuario.
	 *
	 * @return el username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Devuelve el nivel de juego.
	 *
	 * @return el nivel
	 */
	public String getNivel() {
		return nivel;
	}

	/**
	 * Indica si el participante es empleado del club.
	 *
	 * @return true si es empleado
	 */
	public Boolean getEsEmpleado() {
		return esEmpleado;
	}

	/**
	 * Devuelve el único integrante.
	 *
	 * @return arreglo con un solo username
	 */
	@Override
	public String[] getUsernames() {
		// "new String[] { ... }" crea e inicializa un arreglo en una sola expresión.
		return new String[] { username };
	}

	/**
	 * Un participante individual siempre tiene un integrante.
	 *
	 * @return 1
	 */
	@Override
	public int getNumeroIntegrantes() {
		return 1;
	}
}

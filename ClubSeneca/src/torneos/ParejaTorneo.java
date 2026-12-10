package torneos;

/**
 * Dos personas que juegan juntas en un torneo de modalidad "dobles".
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea
 * {@link CentralTorneos#inscribirPareja}, que antes comprueba que los dos tengan
 * el mismo nivel; {@link Torneo#verificarInscripcion} solo la acepta en torneos de dobles.
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link ParticipanteTorneo}
 * e <b>implementa</b> sus métodos abstractos con dos integrantes.
 */
public class ParejaTorneo extends ParticipanteTorneo {

	/** Nombre de usuario del primer integrante. */
	private String username1;
	/** Nombre de usuario del segundo integrante. */
	private String username2;
	/** Nivel común de la pareja (los dos deben tener el mismo). */
	private String nivel;

	/**
	 * Crea una pareja. Su nombre para mostrar es "usuario1 / usuario2".
	 *
	 * @param idParticipante identificador único
	 * @param username1 primer integrante
	 * @param username2 segundo integrante
	 * @param nivel nivel común de la pareja
	 */
	public ParejaTorneo(String idParticipante, String username1, String username2, String nivel) {
		// Se arma el nombre para mostrar concatenando los dos usernames.
		super(idParticipante, username1 + " / " + username2);
		this.username1 = username1;
		this.username2 = username2;
		this.nivel = nivel;
	}

	/**
	 * Devuelve el nivel de la pareja.
	 *
	 * @return el nivel
	 */
	public String getNivel() {
		return nivel;
	}

	/**
	 * Devuelve los dos integrantes.
	 *
	 * @return arreglo con los dos usernames
	 */
	@Override
	public String[] getUsernames() {
		return new String[] { username1, username2 };
	}

	/**
	 * Una pareja siempre tiene dos integrantes.
	 *
	 * @return 2
	 */
	@Override
	public int getNumeroIntegrantes() {
		return 2;
	}
}

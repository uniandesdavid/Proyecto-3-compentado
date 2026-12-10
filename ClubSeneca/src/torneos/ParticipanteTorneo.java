// Paquete "torneos": torneos del club, sus participantes (individuales, parejas, equipos) y sus inscripciones.
package torneos;

/**
 * Cualquier "competidor" que se puede inscribir en un torneo: una persona, una pareja o un equipo.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. {@link Torneo} guarda sus
 * inscritos, partidos y posiciones como {@code ParticipanteTorneo}, sin
 * importarle si son personas, parejas o equipos.
 * <p>
 * Concepto de POO: <b>clase abstracta</b> con dos <b>métodos abstractos</b>
 * ({@link #getUsernames()} y {@link #getNumeroIntegrantes()}) que cada subclase
 * implementa a su manera: {@link ParticipanteIndividual}, {@link ParejaTorneo} y
 * {@link EquipoTorneo}. El método {@link #contiene(String)} está escrito una sola
 * vez aquí y funciona para todas gracias al <b>polimorfismo</b>: llama a
 * {@code getUsernames()} y Java ejecuta la versión de la subclase real.
 * <p>
 * La usan {@link Torneo}, {@link InscripcionTorneo}, {@link CentralTorneos},
 * los partidos de torneo (PartidoTorneo), la persistencia y la interfaz gráfica.
 */
public abstract class ParticipanteTorneo {

	/** Identificador único del participante dentro del sistema (p. ej. "P-4"). */
	protected String idParticipante;
	/** Nombre para mostrar: el usuario, "usuario1 / usuario2" o el nombre del equipo. */
	protected String nombre;

	/**
	 * Constructor que usan las subclases. Es {@code protected}: solo lo pueden
	 * llamar las subclases (con {@code super(...)}) y las clases del mismo paquete.
	 *
	 * @param idParticipante identificador único
	 * @param nombre nombre para mostrar
	 */
	protected ParticipanteTorneo(String idParticipante, String nombre) {
		this.idParticipante = idParticipante;
		this.nombre = nombre;
	}

	/**
	 * Devuelve el identificador del participante.
	 *
	 * @return el id
	 */
	public String getIdParticipante() {
		return idParticipante;
	}

	/**
	 * Devuelve el nombre para mostrar.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Indica si un usuario forma parte de este participante (por ejemplo, si es
	 * uno de los dos de la pareja o un integrante del equipo).
	 *
	 * @param username nombre de usuario a buscar
	 * @return true si el usuario es integrante
	 */
	public Boolean contiene(String username) {
		// getUsernames() es abstracto aquí: en tiempo de ejecución se usa la versión de la subclase (polimorfismo).
		for (String integrante : getUsernames()) {
			// equals compara el contenido de los textos.
			if (integrante.equals(username)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Nombres de usuario de todos los integrantes. Cada subclase lo implementa.
	 *
	 * @return arreglo de nombres de usuario
	 */
	public abstract String[] getUsernames();

	/**
	 * Cuántas personas forman este participante (1, 2 o las del equipo). Cada subclase lo implementa.
	 *
	 * @return número de integrantes
	 */
	public abstract int getNumeroIntegrantes();
}

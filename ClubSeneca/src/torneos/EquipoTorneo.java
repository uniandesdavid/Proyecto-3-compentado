package torneos;

// Arrays: utilidades para arreglos (copyOf copia un arreglo a uno nuevo de otro tamaño).
import java.util.Arrays;

// Equipo: un equipo permanente del club (paquete equipos), con deporte, categoría y jugadores.
import equipos.Equipo;

/**
 * Un equipo del club inscrito en un torneo de equipos, con los integrantes que lo representan en ese torneo.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea
 * {@link CentralTorneos#inscribirEquipo}; {@link Torneo#verificarInscripcion}
 * evita que el mismo equipo del club se inscriba dos veces.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link ParticipanteTorneo}
 * e <b>implementa</b> sus métodos abstractos. Además tiene una <b>asociación</b>
 * con {@link Equipo}: no copia el equipo, guarda una referencia al equipo real del club.
 */
public class EquipoTorneo extends ParticipanteTorneo {

	/** Usernames de los integrantes que juegan este torneo (puede ser solo una parte de la plantilla del equipo). */
	private String[] integrantes;
	/** Equipo del club al que representa. */
	private Equipo equipoClub;

	/**
	 * Crea el participante a partir de un equipo del club, todavía sin integrantes.
	 * Su nombre para mostrar es el nombre del equipo.
	 *
	 * @param idParticipante identificador único
	 * @param equipoClub equipo del club que se inscribe
	 */
	public EquipoTorneo(String idParticipante, Equipo equipoClub) {
		// El nombre para mostrar es el nombre del equipo del club.
		super(idParticipante, equipoClub.getNombre());
		this.equipoClub = equipoClub;
		// Arreglo vacío: los integrantes se agregan después con agregarIntegrante.
		this.integrantes = new String[0];
	}

	/**
	 * Devuelve el equipo del club representado.
	 *
	 * @return el equipo
	 */
	public Equipo getEquipoClub() {
		return equipoClub;
	}

	/**
	 * Agrega un integrante a la lista de los que juegan el torneo.
	 *
	 * @param username nombre de usuario del integrante
	 */
	public void agregarIntegrante(String username) {
		// Los arreglos no crecen: Arrays.copyOf crea uno nuevo con una casilla más y copia los anteriores.
		integrantes = Arrays.copyOf(integrantes, integrantes.length + 1);
		// El nuevo integrante va en la última casilla.
		integrantes[integrantes.length - 1] = username;
	}

	/**
	 * Devuelve los integrantes del equipo en el torneo.
	 *
	 * @return una copia del arreglo (modificarla no altera el equipo)
	 */
	@Override
	public String[] getUsernames() {
		// Copia defensiva: Arrays.copyOf con el mismo tamaño devuelve un arreglo nuevo con los mismos elementos.
		return Arrays.copyOf(integrantes, integrantes.length);
	}

	/**
	 * Número de integrantes inscritos.
	 *
	 * @return cantidad de integrantes
	 */
	@Override
	public int getNumeroIntegrantes() {
		return integrantes.length;
	}
}

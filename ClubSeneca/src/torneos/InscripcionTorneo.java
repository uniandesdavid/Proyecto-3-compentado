package torneos;

// LocalDate (API java.time): fecha sin hora; aquí, el día de la inscripción.
import java.time.LocalDate;

/**
 * Registro de que un participante ocupó un cupo en un torneo: qué tipo de cupo, cuánto pagó y cuándo.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. {@link Torneo} guarda una lista de
 * inscripciones y con ella cuenta los cupos libres y el recaudo. La crea
 * {@link Torneo#inscribir} y la usan {@link CentralTorneos}, la persistencia y la interfaz.
 * <p>
 * Concepto de POO: <b>composición/asociación</b>: la inscripción "tiene un"
 * {@link ParticipanteTorneo}; gracias al polimorfismo ese participante puede ser
 * individual, pareja o equipo.
 * <p>
 * Regla de negocio: hay dos tipos de cupo, "preferencial" (reservado a los
 * mejores clasificados) y "regular".
 */
public class InscripcionTorneo {

	/** Identificador de la inscripción ("I-" + id del participante). */
	private String idInscripcion;
	/** Tipo de cupo ocupado: "preferencial" o "regular". */
	private String tipoCupo;
	/** Valor que pagó el participante al inscribirse (0 en torneos recreativos o para empleados). */
	private float tarifaPagada;
	/** Fecha de la inscripción. */
	private LocalDate fecha;
	/** Participante inscrito (individual, pareja o equipo). */
	private ParticipanteTorneo participante;

	/**
	 * Crea una inscripción.
	 *
	 * @param idInscripcion identificador
	 * @param participante participante inscrito
	 * @param tipoCupo "preferencial" o "regular"
	 * @param tarifaPagada valor pagado
	 * @param fecha fecha de la inscripción
	 */
	public InscripcionTorneo(String idInscripcion, ParticipanteTorneo participante, String tipoCupo, float tarifaPagada,
			LocalDate fecha) {
		this.idInscripcion = idInscripcion;
		this.participante = participante;
		this.tipoCupo = tipoCupo;
		this.tarifaPagada = tarifaPagada;
		this.fecha = fecha;
	}

	/**
	 * Devuelve el id de la inscripción.
	 *
	 * @return el id
	 */
	public String getIdInscripcion() {
		return idInscripcion;
	}

	/**
	 * Devuelve el participante inscrito.
	 *
	 * @return el participante
	 */
	public ParticipanteTorneo getParticipante() {
		return participante;
	}

	/**
	 * Devuelve el tipo de cupo.
	 *
	 * @return "preferencial" o "regular"
	 */
	public String getTipoCupo() {
		return tipoCupo;
	}

	/**
	 * Devuelve lo que se pagó al inscribirse.
	 *
	 * @return tarifa pagada
	 */
	public float getTarifaPagada() {
		return tarifaPagada;
	}

	/**
	 * Indica si la inscripción ocupa un cupo preferencial.
	 *
	 * @return true si el cupo es preferencial
	 */
	public Boolean esPreferencial() {
		// Se escribe el literal primero ("preferencial".equals...) para que no falle si tipoCupo fuera null; equalsIgnoreCase ignora mayúsculas.
		return "preferencial".equalsIgnoreCase(tipoCupo);
	}

	/**
	 * Devuelve la fecha de inscripción.
	 *
	 * @return la fecha
	 */
	public LocalDate getFecha() {
		return fecha;
	}
}

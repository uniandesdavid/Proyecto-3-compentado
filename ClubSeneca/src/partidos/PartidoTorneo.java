// Paquete del modelo de partidos.
package partidos;

// LocalDateTime: fecha y hora del partido.
import java.time.LocalDateTime;

// Jugador del que se pide el resultado.
import jugadores.Jugador;
// EquipoTorneo: participante de torneo que es un equipo (puede estar ligado a un equipo del club).
import torneos.EquipoTorneo;
// ParticipanteTorneo: clase abstracta de quien compite en un torneo (individuo, pareja o equipo).
import torneos.ParticipanteTorneo;

/**
 * Enfrentamiento entre dos participantes dentro de un torneo del club (capa de modelo).
 * <p>
 * A diferencia de los demás partidos, aquí registrar el marcador <b>cierra el partido</b>
 * en el mismo momento ({@link #registrarMarcador(int, int)}), y el ganador se usa para
 * avanzar en el torneo ({@link #getGanador()}).
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Partido}; <b>polimorfismo</b> con
 * {@link ParticipanteTorneo} (los participantes pueden ser de distintas subclases) y
 * <b>pattern matching</b> {@code instanceof EquipoTorneo equipo} para tratar solo a los equipos.
 * <p>
 * Lo crean y usan las clases del paquete torneos.
 */
public class PartidoTorneo extends Partido {

	/** ID del torneo al que pertenece. */
	private String idTorneo;
	/** Puntuación del participante 1. */
	private int marcador1;
	/** Puntuación del participante 2. */
	private int marcador2;
	/** Primer participante. */
	private ParticipanteTorneo participante1;
	/** Segundo participante. */
	private ParticipanteTorneo participante2;

	/**
	 * Crea un partido de torneo abierto.
	 *
	 * @param idPartido identificador único
	 * @param idTorneo ID del torneo
	 * @param participante1 primer participante
	 * @param participante2 segundo participante
	 * @param fecha fecha y hora
	 * @param deporte deporte
	 * @param categoria categoría
	 */
	public PartidoTorneo(String idPartido, String idTorneo, ParticipanteTorneo participante1, ParticipanteTorneo participante2,
			LocalDateTime fecha, String deporte, String categoria) {
		super(idPartido, fecha, deporte, categoria);
		this.idTorneo = idTorneo;
		this.participante1 = participante1;
		this.participante2 = participante2;
	}

	/**
	 * Devuelve el ID del torneo.
	 *
	 * @return ID del torneo
	 */
	public String getIdTorneo() {
		return idTorneo;
	}

	/**
	 * Devuelve el primer participante.
	 *
	 * @return participante 1
	 */
	public ParticipanteTorneo getParticipante1() {
		return participante1;
	}

	/**
	 * Devuelve el segundo participante.
	 *
	 * @return participante 2
	 */
	public ParticipanteTorneo getParticipante2() {
		return participante2;
	}

	/**
	 * Guarda el marcador y cierra el partido.
	 *
	 * @param marcador1 puntuación del participante 1
	 * @param marcador2 puntuación del participante 2
	 */
	public void registrarMarcador(int marcador1, int marcador2) {
		// "this." distingue los atributos de los parámetros con el mismo nombre.
		this.marcador1 = marcador1;
		this.marcador2 = marcador2;
		// Método heredado: el partido queda con resultado.
		setCerrado();
	}

	/**
	 * Devuelve la puntuación del participante 1.
	 *
	 * @return marcador 1
	 */
	public int getMarcador1() {
		return marcador1;
	}

	/**
	 * Devuelve la puntuación del participante 2.
	 *
	 * @return marcador 2
	 */
	public int getMarcador2() {
		return marcador2;
	}

	/**
	 * Devuelve el ganador según el marcador.
	 *
	 * @return el participante con más puntos, o {@code null} si hay empate (también antes de
	 *         registrar el marcador, porque ambos valen 0)
	 */
	public ParticipanteTorneo getGanador() {
		if (marcador1 == marcador2) {
			return null;
		}
		// Ternario: si el 1 tiene más puntos gana el 1; si no, el 2.
		return marcador1 > marcador2 ? participante1 : participante2;
	}

	/**
	 * Resumen corto: "A vs B: 2-1 (fecha)". No usa el encabezado del padre.
	 *
	 * @return el resumen del partido
	 */
	@Override
	public String getResumen() {
		// Al concatenar "fecha" (LocalDateTime) se usa su toString(), con formato AAAA-MM-DDTHH:MM.
		return participante1.getNombre() + " vs " + participante2.getNombre() + ": " + marcador1 + "-" + marcador2 + " (" + fecha + ")";
	}

	/**
	 * Tipo de este partido para los filtros de estadísticas.
	 *
	 * @return siempre {@code "torneo"}
	 */
	@Override
	public String getTipoCompetencia() {
		return "torneo";
	}

	/**
	 * Resultado para un equipo del club que participó en el torneo como {@link EquipoTorneo}.
	 *
	 * @param idEquipo ID del equipo del club
	 * @return "victoria", "derrota", "empate" o {@code null} si no está cerrado o el equipo no jugó
	 */
	@Override
	public String getResultadoParaEquipo(String idEquipo) {
		if (!cerrado) {
			return null;
		}
		// Pattern matching: solo si el participante 1 es un EquipoTorneo se crea la variable "equipo".
		// Además debe estar ligado a un equipo del club (getEquipoClub() no null) con ese ID.
		if (participante1 instanceof EquipoTorneo equipo && equipo.getEquipoClub() != null
				&& equipo.getEquipoClub().getIdEquipo().equals(idEquipo)) {
			// Resultado desde el punto de vista del participante 1.
			return marcador1 > marcador2 ? "victoria" : marcador1 < marcador2 ? "derrota" : "empate";
		}
		// Lo mismo para el participante 2 (la variable "equipo" de arriba ya no existe aquí).
		if (participante2 instanceof EquipoTorneo equipo && equipo.getEquipoClub() != null
				&& equipo.getEquipoClub().getIdEquipo().equals(idEquipo)) {
			return marcador2 > marcador1 ? "victoria" : marcador2 < marcador1 ? "derrota" : "empate";
		}
		return null;
	}

	/**
	 * Resultado para un jugador: se busca su username dentro de los participantes.
	 *
	 * @param jugador jugador consultado
	 * @return "victoria", "derrota", "empate" o {@code null} si no está cerrado, el jugador no
	 *         tiene usuario o no participó
	 */
	@Override
	public String getResultadoParaJugador(Jugador jugador) {
		// Comprobaciones previas: partido cerrado, jugador y su usuario existentes.
		if (!cerrado || jugador == null || jugador.getUsuario() == null) {
			return null;
		}
		// En torneos los participantes se identifican por username (no por ID de jugador).
		String username = jugador.getUsuario().getUsername();
		// contiene(...) pregunta al participante (individuo, pareja o equipo) si incluye a ese usuario.
		if (!participante1.contiene(username) && !participante2.contiene(username)) {
			return null;
		}
		ParticipanteTorneo ganador = getGanador();
		// Sin ganador (marcadores iguales) es empate.
		if (ganador == null) {
			return "empate";
		}
		return ganador.contiene(username) ? "victoria" : "derrota";
	}
}

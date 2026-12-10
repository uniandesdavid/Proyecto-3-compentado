// Paquete del modelo de partidos.
package partidos;

// LocalDateTime: fecha y hora del partido.
import java.time.LocalDateTime;
// Arrays.asList permite buscar dentro de un arreglo como si fuera una lista.
import java.util.Arrays;

// Amonestación recibida por un jugador.
import amonestaciones.Amonestacion;
// Equipo rival (externo al club) de la competencia.
import competencia.EquipoAfueraCompetencia;
// Equipo del club inscrito en la competencia (con su nómina y sus amonestaciones acumuladas).
import competencia.EquipoPropioCompetencia;

/**
 * Partido de una competencia externa: un equipo del club contra un rival de fuera
 * (capa de modelo).
 * <p>
 * Guarda el marcador propio y el del rival, el escenario, los jugadores habilitados y el
 * máximo de amarillas que provoca suspensión en esa competencia. El resultado se registra
 * con {@link #registrarMarcador(int, int)}; el cierre y las suspensiones los gestiona
 * {@link Partidos#registrarMarcador}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Partido}; <b>sobrescritura</b> con
 * {@code @Override} y reutilización del padre mediante {@code super.metodo(...)};
 * <b>asociación</b> con los objetos de equipo de la competencia.
 */
public class PartidoCompetencia extends Partido {

	/** Goles/puntos del equipo del club. Un int sin asignar vale 0. */
	private int puntuacionEquipoPropio;
	/** Goles/puntos del equipo rival. */
	private int puntuacionEquipoAfuera;
	/** ID de la competencia a la que pertenece el partido. */
	private String competenciaId;
	/** Lugar (estadio, cancha) donde se juega. */
	private String escenario;
	/** IDs de los jugadores del club convocados/habilitados para este partido. */
	private String[] jugadoresHabilitados;
	/** Amarillas acumuladas que generan suspensión en esta competencia. */
	private int maximoAmarillas;
	/** Equipo rival. */
	private EquipoAfueraCompetencia equipoAfuera;
	/** Equipo del club en la competencia. */
	private EquipoPropioCompetencia equipoPropio;

	/**
	 * Crea un partido de competencia abierto (sin marcador).
	 *
	 * @param idPartido identificador único
	 * @param competenciaId ID de la competencia
	 * @param fecha fecha y hora
	 * @param deporte deporte
	 * @param categoria categoría
	 * @param equipoPropio equipo del club
	 * @param equipoAfuera equipo rival
	 * @param escenario lugar del partido
	 * @param jugadoresHabilitados IDs de los jugadores habilitados
	 * @param maximoAmarillas amarillas que provocan suspensión
	 */
	public PartidoCompetencia(String idPartido, String competenciaId, LocalDateTime fecha, String deporte, String categoria,
			EquipoPropioCompetencia equipoPropio, EquipoAfueraCompetencia equipoAfuera, String escenario,
			String[] jugadoresHabilitados, int maximoAmarillas) {
		// Datos comunes en el constructor del padre Partido.
		super(idPartido, fecha, deporte, categoria);
		// Datos propios de un partido de competencia.
		this.competenciaId = competenciaId;
		this.equipoPropio = equipoPropio;
		this.equipoAfuera = equipoAfuera;
		this.escenario = escenario;
		this.jugadoresHabilitados = jugadoresHabilitados;
		this.maximoAmarillas = maximoAmarillas;
	}

	/**
	 * Guarda el marcador. No cierra el partido ni valida: eso lo hace {@link Partidos}.
	 *
	 * @param propio puntuación del equipo del club
	 * @param afuera puntuación del rival
	 */
	public void registrarMarcador(int propio, int afuera) {
		this.puntuacionEquipoPropio = propio;
		this.puntuacionEquipoAfuera = afuera;
	}

	/**
	 * Registra la amonestación en el partido y también en el equipo de la competencia,
	 * que acumula las amarillas de cada jugador a lo largo de toda la competencia.
	 *
	 * @param jugadorId ID del jugador amonestado
	 * @param amonestacion amonestación
	 */
	@Override
	public void agregarAmonestacion(String jugadorId, Amonestacion amonestacion) {
		// super.agregarAmonestacion ejecuta la versión del padre (añadir a la lista del partido)...
		super.agregarAmonestacion(jugadorId, amonestacion);
		// ...y después se añade el comportamiento extra de esta subclase.
		equipoPropio.agregarAmonestacion(jugadorId, amonestacion);
	}

	/**
	 * Devuelve la puntuación del equipo del club.
	 *
	 * @return puntuación propia
	 */
	public int getPuntuacionEquipoPropio() {
		return puntuacionEquipoPropio;
	}

	/**
	 * Devuelve la puntuación del rival.
	 *
	 * @return puntuación del rival
	 */
	public int getPuntuacionEquipoAfuera() {
		return puntuacionEquipoAfuera;
	}

	/**
	 * Devuelve el ID de la competencia.
	 *
	 * @return ID de la competencia
	 */
	public String getCompetenciaId() {
		return competenciaId;
	}

	/**
	 * Devuelve el escenario del partido.
	 *
	 * @return el escenario
	 */
	public String getEscenario() {
		return escenario;
	}

	/**
	 * Devuelve los IDs de los jugadores habilitados (el arreglo real).
	 *
	 * @return arreglo de IDs
	 */
	public String[] getJugadoresHabilitados() {
		return jugadoresHabilitados;
	}

	/**
	 * Devuelve las amarillas que provocan suspensión en esta competencia.
	 *
	 * @return máximo de amarillas
	 */
	public int getMaximoAmarillas() {
		return maximoAmarillas;
	}

	/**
	 * Devuelve el equipo rival.
	 *
	 * @return equipo de afuera
	 */
	public EquipoAfueraCompetencia getEquipoAfuera() {
		return equipoAfuera;
	}

	/**
	 * Devuelve el equipo del club en la competencia.
	 *
	 * @return equipo propio
	 */
	public EquipoPropioCompetencia getEquipoPropio() {
		return equipoPropio;
	}

	/**
	 * Indica si un jugador estuvo habilitado para este partido.
	 *
	 * @param idJugador ID del jugador
	 * @return {@code true} si está en la lista de habilitados
	 */
	public Boolean estaHabilitado(String idJugador) {
		// Arrays.asList envuelve el arreglo en una List; contains busca el elemento con equals.
		return Arrays.asList(jugadoresHabilitados).contains(idJugador);
	}

	/**
	 * Anonimiza un jugador: en las estadísticas (versión del padre) y en la lista de habilitados.
	 *
	 * @param idJugador ID a sustituir
	 * @param idAnonimo ID del jugador anónimo
	 */
	@Override
	public void reemplazarJugador(String idJugador, String idAnonimo) {
		// Primero lo común (estadísticas) con la versión heredada...
		super.reemplazarJugador(idJugador, idAnonimo);
		// ...luego la lista propia, usando la utilidad estática heredada "reemplazar".
		jugadoresHabilitados = reemplazar(jugadoresHabilitados, idJugador, idAnonimo);
	}

	/**
	 * Resumen con competencia, marcador ("Equipo 2 - 1 Rival (rival)") y escenario.
	 *
	 * @return el resumen del partido
	 */
	@Override
	public String getResumen() {
		// Se reutilizan los métodos protegidos del padre getEncabezado() y getDetalle().
		return getEncabezado() + " | competencia " + competenciaId + " | " + equipoPropio.getNombre() + " "
				+ puntuacionEquipoPropio + " - " + puntuacionEquipoAfuera + " " + equipoAfuera.getNombre() + " (rival) | escenario: "
				+ escenario + getDetalle();
	}

	/**
	 * Tipo de este partido para los filtros de estadísticas.
	 *
	 * @return siempre {@code "competencia"}
	 */
	@Override
	public String getTipoCompetencia() {
		return "competencia";
	}

	/**
	 * Resultado para el equipo del club, si el ID coincide con él y el partido está cerrado.
	 *
	 * @param idEquipo ID del equipo del club
	 * @return "victoria", "derrota", "empate" o {@code null} si no está cerrado o no es ese equipo
	 */
	@Override
	public String getResultadoParaEquipo(String idEquipo) {
		// Sin resultado todavía, sin equipo del club asociado o equipo distinto: no aplica.
		if (!cerrado || equipoPropio.getEquipo() == null || !equipoPropio.getEquipo().getIdEquipo().equals(idEquipo)) {
			return null;
		}
		// Ternario encadenado: si gana el propio -> "victoria"; si pierde -> "derrota"; si no -> "empate".
		return puntuacionEquipoPropio > puntuacionEquipoAfuera ? "victoria"
				: puntuacionEquipoPropio < puntuacionEquipoAfuera ? "derrota" : "empate";
	}
}

// Paquete del modelo de partidos.
package partidos;

// LocalDateTime: fecha y hora del partido.
import java.time.LocalDateTime;
// Arrays.asList: para buscar en los arreglos de habilitados.
import java.util.Arrays;

// Equipo del club (paquete equipos).
import equipos.Equipo;

/**
 * Partido entre dos equipos del propio club (capa de modelo).
 * <p>
 * Guarda los dos equipos, los jugadores habilitados de cada uno y el marcador. El
 * resultado se registra con {@link #registrarMarcador(int, int)}; {@link Partidos} valida
 * el marcador, cierra el partido y descuenta suspensiones.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Partido}; <b>sobrecarga de constructores</b>
 * (uno toma deporte y categoría del equipo 1, otro los recibe explícitos, útil al cargar
 * datos guardados); <b>sobrescritura</b> de los métodos polimórficos del padre.
 */
public class PartidoInterno extends Partido {

	/** Goles/puntos del equipo 1. */
	private int puntuacionEquipo1;
	/** Goles/puntos del equipo 2. */
	private int puntuacionEquipo2;
	/** IDs de los jugadores habilitados del equipo 1. */
	private String[] habilitadosEquipo1;
	/** IDs de los jugadores habilitados del equipo 2. */
	private String[] habilitadosEquipo2;
	/** Primer equipo. */
	private Equipo equipo1;
	/** Segundo equipo. */
	private Equipo equipo2;

	/**
	 * Crea un partido interno tomando el deporte y la categoría del equipo 1.
	 *
	 * @param idPartido identificador único
	 * @param equipo1 primer equipo
	 * @param equipo2 segundo equipo
	 * @param fecha fecha y hora
	 * @param habilitados1 IDs habilitados del equipo 1
	 * @param habilitados2 IDs habilitados del equipo 2
	 */
	public PartidoInterno(String idPartido, Equipo equipo1, Equipo equipo2, LocalDateTime fecha, String[] habilitados1,
			String[] habilitados2) {
		// Se pasa al padre el deporte y la categoría que dice el propio equipo 1.
		super(idPartido, fecha, equipo1.getDeporte(), equipo1.getCategoria());
		this.equipo1 = equipo1;
		this.equipo2 = equipo2;
		this.habilitadosEquipo1 = habilitados1;
		this.habilitadosEquipo2 = habilitados2;
	}

	/**
	 * Crea un partido interno con deporte y categoría explícitos (sobrecarga del constructor;
	 * la usa la persistencia al reconstruir partidos).
	 *
	 * @param idPartido identificador único
	 * @param equipo1 primer equipo
	 * @param equipo2 segundo equipo
	 * @param fecha fecha y hora
	 * @param deporte deporte
	 * @param categoria categoría
	 * @param habilitados1 IDs habilitados del equipo 1
	 * @param habilitados2 IDs habilitados del equipo 2
	 */
	public PartidoInterno(String idPartido, Equipo equipo1, Equipo equipo2, LocalDateTime fecha, String deporte, String categoria,
			String[] habilitados1, String[] habilitados2) {
		super(idPartido, fecha, deporte, categoria);
		this.equipo1 = equipo1;
		this.equipo2 = equipo2;
		this.habilitadosEquipo1 = habilitados1;
		this.habilitadosEquipo2 = habilitados2;
	}

	/**
	 * Guarda el marcador. No cierra el partido ni valida: eso lo hace {@link Partidos}.
	 *
	 * @param puntuacion1 puntuación del equipo 1
	 * @param puntuacion2 puntuación del equipo 2
	 */
	public void registrarMarcador(int puntuacion1, int puntuacion2) {
		this.puntuacionEquipo1 = puntuacion1;
		this.puntuacionEquipo2 = puntuacion2;
	}

	/**
	 * Devuelve la puntuación del equipo 1.
	 *
	 * @return puntuación del equipo 1
	 */
	public int getPuntuacionEquipo1() {
		return puntuacionEquipo1;
	}

	/**
	 * Devuelve la puntuación del equipo 2.
	 *
	 * @return puntuación del equipo 2
	 */
	public int getPuntuacionEquipo2() {
		return puntuacionEquipo2;
	}

	/**
	 * Devuelve el primer equipo.
	 *
	 * @return equipo 1
	 */
	public Equipo getEquipo1() {
		return equipo1;
	}

	/**
	 * Devuelve el segundo equipo.
	 *
	 * @return equipo 2
	 */
	public Equipo getEquipo2() {
		return equipo2;
	}

	/**
	 * Devuelve los habilitados del equipo 1 (el arreglo real).
	 *
	 * @return IDs habilitados del equipo 1
	 */
	public String[] getHabilitadosEquipo1() {
		return habilitadosEquipo1;
	}

	/**
	 * Devuelve los habilitados del equipo 2 (el arreglo real).
	 *
	 * @return IDs habilitados del equipo 2
	 */
	public String[] getHabilitadosEquipo2() {
		return habilitadosEquipo2;
	}

	/**
	 * Indica si un jugador estuvo habilitado en cualquiera de los dos equipos.
	 *
	 * @param idJugador ID del jugador
	 * @return {@code true} si aparece en alguno de los dos arreglos
	 */
	public Boolean estaHabilitado(String idJugador) {
		// Arrays.asList(...).contains(...) busca el ID en cada arreglo; || basta con que esté en uno.
		return Arrays.asList(habilitadosEquipo1).contains(idJugador) || Arrays.asList(habilitadosEquipo2).contains(idJugador);
	}

	/**
	 * Sustituye un equipo eliminado por un equipo "anónimo" para conservar el historial.
	 *
	 * @param idEquipo ID del equipo eliminado
	 * @param anonimo equipo anónimo que ocupa su lugar
	 */
	public void reemplazarEquipo(String idEquipo, Equipo anonimo) {
		// Se revisan los dos lados por separado (no con else) por si el ID coincide en ambos.
		if (equipo1.getIdEquipo().equals(idEquipo)) {
			equipo1 = anonimo;
		}
		if (equipo2.getIdEquipo().equals(idEquipo)) {
			equipo2 = anonimo;
		}
	}

	/**
	 * Anonimiza un jugador en las estadísticas (versión del padre) y en ambas listas de habilitados.
	 *
	 * @param idJugador ID a sustituir
	 * @param idAnonimo ID del jugador anónimo
	 */
	@Override
	public void reemplazarJugador(String idJugador, String idAnonimo) {
		// Reutiliza la versión heredada para las estadísticas.
		super.reemplazarJugador(idJugador, idAnonimo);
		// reemplazar(...) devuelve un arreglo nuevo con el ID cambiado.
		habilitadosEquipo1 = reemplazar(habilitadosEquipo1, idJugador, idAnonimo);
		habilitadosEquipo2 = reemplazar(habilitadosEquipo2, idJugador, idAnonimo);
	}

	/**
	 * Resumen con el marcador: "Equipo A 3 - 1 Equipo B".
	 *
	 * @return el resumen del partido
	 */
	@Override
	public String getResumen() {
		return getEncabezado() + " | " + equipo1.getNombre() + " " + puntuacionEquipo1 + " - "
				+ puntuacionEquipo2 + " " + equipo2.getNombre() + getDetalle();
	}

	/**
	 * Tipo de este partido para los filtros de estadísticas.
	 *
	 * @return siempre {@code "interno"}
	 */
	@Override
	public String getTipoCompetencia() {
		return "interno";
	}

	/**
	 * Resultado del partido visto desde uno de los dos equipos.
	 *
	 * @param idEquipo ID del equipo consultado
	 * @return "victoria", "derrota", "empate" o {@code null} si no está cerrado o el equipo no jugó
	 */
	@Override
	public String getResultadoParaEquipo(String idEquipo) {
		// Sin marcador todavía no hay resultado.
		if (!cerrado) {
			return null;
		}
		// Variables locales declaradas sin valor: Java exige asignarlas antes de leerlas
		// (todas las ramas que siguen lo hacen o salen con return).
		int propio;
		int rival;
		// Se ordena el marcador desde el punto de vista del equipo pedido.
		if (equipo1.getIdEquipo().equals(idEquipo)) {
			propio = puntuacionEquipo1;
			rival = puntuacionEquipo2;
		} else if (equipo2.getIdEquipo().equals(idEquipo)) {
			propio = puntuacionEquipo2;
			rival = puntuacionEquipo1;
		} else {
			// El equipo no jugó este partido.
			return null;
		}
		// Ternario encadenado: mayor -> victoria, menor -> derrota, igual -> empate.
		return propio > rival ? "victoria" : propio < rival ? "derrota" : "empate";
	}
}

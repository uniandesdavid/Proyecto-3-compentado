// Paquete del modelo de competencias externas.
package competencia;

// ArrayList: lista dinámica.
import java.util.ArrayList;
// Arrays: utilidades para arreglos (copyOf para "agrandar", asList para buscar).
import java.util.Arrays;
// HashMap: mapa clave -> valor.
import java.util.HashMap;
// List: interfaz general de listas.
import java.util.List;

// Amonestación (tarjeta) recibida por un jugador.
import amonestaciones.Amonestacion;
// Equipo del club al que representa esta inscripción.
import equipos.Equipo;

/**
 * Equipo del club inscrito en una competencia, con su nómina de jugadores.
 * <p>
 * Responsabilidad: recordar qué jugadores del equipo fueron inscritos (nómina), las
 * amonestaciones que cada uno acumula en esta competencia y quién es el jugador con más
 * puntos. Las amonestaciones se guardan aparte de las del equipo porque cada competencia
 * lleva su propio conteo de tarjetas y suspensiones.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link EquipoCompetencia} e implementa sus métodos
 * abstractos; usa <b>asociación</b> con {@link Equipo} (guarda una referencia al equipo del
 * club). La crea {@link Competencia#inscribirEquipo(Equipo, String[])} y la persistencia.
 */
public class EquipoPropioCompetencia extends EquipoCompetencia {

	/** Ids de los jugadores inscritos en la nómina (arreglo que se agranda de a uno). */
	private String[] jugadoresInscritos;
	/** Id del equipo del club. */
	private String equipoId;
	/** Referencia al equipo del club. */
	private Equipo equipo;
	/** Amonestaciones de cada jugador en esta competencia: id del jugador -> lista de amonestaciones. */
	private HashMap<String, List<Amonestacion>> amonestacionesAcumuladasJugadoresCompetencia;
	/** Id del jugador con más puntos en la competencia. */
	private String jugadorMasPuntos;
	/** Puntos de ese jugador. */
	private int puntosJugadorMasPuntos;

	/**
	 * Crea la inscripción del equipo con su nómina.
	 *
	 * @param equipo equipo del club
	 * @param nomina ids de los jugadores presentados (los repetidos se ignoran)
	 */
	public EquipoPropioCompetencia(Equipo equipo, String[] nomina) {
		// El id dentro de la competencia es el id del equipo del club.
		super(equipo.getIdEquipo());
		this.equipo = equipo;
		this.equipoId = equipo.getIdEquipo();
		// new String[0] crea un arreglo vacío (longitud 0).
		this.jugadoresInscritos = new String[0];
		this.amonestacionesAcumuladasJugadoresCompetencia = new HashMap<>();
		// for-each: recorre cada id de la nómina y lo inscribe.
		for (String idJugador : nomina) {
			inscribirJugador(idJugador);
		}
	}

	/**
	 * Agrega un jugador a la nómina si aún no estaba.
	 *
	 * @param idJugador id del jugador
	 */
	public void inscribirJugador(String idJugador) {
		// Si ya está inscrito no se hace nada (return termina el método).
		if (estaInscrito(idJugador)) {
			return;
		}
		// Los arreglos tienen tamaño fijo: Arrays.copyOf crea uno nuevo con una posición más, copiando lo anterior.
		jugadoresInscritos = Arrays.copyOf(jugadoresInscritos, jugadoresInscritos.length + 1);
		// La última posición (length - 1) queda libre (null) y ahí se guarda el nuevo id.
		jugadoresInscritos[jugadoresInscritos.length - 1] = idJugador;
	}

	/**
	 * @param idJugador id del jugador
	 * @return {@code true} si el jugador está en la nómina
	 */
	public Boolean estaInscrito(String idJugador) {
		// Arrays.asList permite usar contains, que busca el elemento con equals.
		return Arrays.asList(jugadoresInscritos).contains(idJugador);
	}

	/**
	 * Registra una amonestación de un jugador en esta competencia.
	 *
	 * @param idJugador    id del jugador amonestado
	 * @param amonestacion amonestación recibida
	 */
	public void agregarAmonestacion(String idJugador, Amonestacion amonestacion) {
		// computeIfAbsent crea una lista vacía la primera vez que el jugador recibe una amonestación; luego add la agrega.
		amonestacionesAcumuladasJugadoresCompetencia.computeIfAbsent(idJugador, id -> new ArrayList<>()).add(amonestacion);
	}

	/**
	 * @param idJugador id del jugador
	 * @return sus amonestaciones en la competencia; lista vacía si no tiene
	 */
	public List<Amonestacion> getAmonestaciones(String idJugador) {
		// getOrDefault devuelve el valor de la clave o, si no existe, el valor por defecto indicado (una lista vacía).
		return amonestacionesAcumuladasJugadoresCompetencia.getOrDefault(idJugador, new ArrayList<>());
	}

	/** @return el equipo del club */
	public Equipo getEquipo() {
		return equipo;
	}

	/** @return id del equipo del club */
	public String getEquipoId() {
		return equipoId;
	}

	/** @return arreglo con los ids de los jugadores inscritos */
	public String[] getJugadoresInscritos() {
		return jugadoresInscritos;
	}

	/**
	 * Actualiza el máximo anotador del equipo si el jugador lo supera. Sin modificador de
	 * acceso ("package-private"): solo lo pueden llamar clases del paquete competencia.
	 *
	 * @param idJugador id del jugador
	 * @param puntos    total acumulado del jugador
	 */
	void registrarPuntosJugador(String idJugador, int puntos) {
		// Si aún no hay máximo o este jugador lo supera, pasa a ser el nuevo máximo.
		if (jugadorMasPuntos == null || puntos > puntosJugadorMasPuntos) {
			jugadorMasPuntos = idJugador;
			puntosJugadorMasPuntos = puntos;
		}
	}

	/** @return nombre del equipo del club */
	@Override
	public String getNombre() {
		// Se delega en el objeto Equipo asociado.
		return equipo.getNombre();
	}

	/** @return id del jugador con más puntos */
	@Override
	public String getJugadorMasPuntos() {
		return jugadorMasPuntos;
	}

	/** @return número de jugadores habilitados (todos los inscritos) */
	@Override
	public int getNumHabilitados() {
		// length es el tamaño del arreglo.
		return jugadoresInscritos.length;
	}

	/** @return número de jugadores inscritos */
	@Override
	public int getNumInscritos() {
		return jugadoresInscritos.length;
	}
}

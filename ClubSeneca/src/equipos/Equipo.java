// Paquete del modelo de equipos del club.
package equipos;

// ArrayList: lista dinámica.
import java.util.ArrayList;
// Arrays: utilidades para arreglos.
import java.util.Arrays;
// HashMap: mapa clave -> valor.
import java.util.HashMap;
// List: interfaz general de listas.
import java.util.List;

// Amonestación (tarjeta) de un jugador.
import amonestaciones.Amonestacion;
// Jugador del club y su subclase de deportes de conjunto.
import jugadores.Jugador;
import jugadores.JugadorConjunto;

/**
 * Equipo del club en un deporte y una categoría, con un cupo máximo de jugadores.
 * <p>
 * Responsabilidad (modelo): guardar los ids de sus jugadores, el número de camiseta de
 * cada uno (para no repetir números) y las amonestaciones que reciben en partidos locales
 * (no de competencias externas, que se llevan en {@code EquipoPropioCompetencia}).
 * <p>
 * Conceptos de POO: <b>encapsulamiento</b> (todos los atributos son privados) y
 * <b>asociación</b> con los jugadores (guarda sus ids, no los objetos). La administra
 * {@link CentralEquipos}; la usan las competencias, los torneos, los partidos, la
 * persistencia y las pantallas.
 */
public class Equipo {

	/** Nombre del equipo. */
	private String nombre;
	/** Deporte que juega. */
	private String deporte;
	/** Categoría (p. ej. "Libre", "Sub-20"). */
	private String categoria;
	/** Máximo de jugadores permitido. */
	private int cupo;
	/** Ids de los jugadores del equipo. */
	private String[] jugadores;
	/** Id del equipo ("EQ-n"). */
	private String idEquipo;
	/** Número de camiseta de cada jugador: id del jugador -> número (Integer porque los mapas guardan objetos). */
	private HashMap<String, Integer> camisetas;
	/** Amonestaciones locales de cada jugador: id del jugador -> lista de amonestaciones. */
	private HashMap<String, List<Amonestacion>> amonestacionesLocalesJugadores;

	/**
	 * Crea un equipo vacío.
	 *
	 * @param idEquipo  id del equipo
	 * @param nombre    nombre
	 * @param deporte   deporte
	 * @param categoria categoría
	 * @param cupo      máximo de jugadores
	 */
	public Equipo(String idEquipo, String nombre, String deporte, String categoria, int cupo) {
		this.idEquipo = idEquipo;
		this.nombre = nombre;
		this.deporte = deporte;
		this.categoria = categoria;
		this.cupo = cupo;
		// Sin jugadores, camisetas ni amonestaciones al principio.
		this.jugadores = new String[0];
		this.camisetas = new HashMap<>();
		this.amonestacionesLocalesJugadores = new HashMap<>();
	}

	/** @return id del equipo */
	public String getIdEquipo() {
		return idEquipo;
	}

	/** @return nombre */
	public String getNombre() {
		return nombre;
	}

	/** @return deporte */
	public String getDeporte() {
		return deporte;
	}

	/** @return categoría */
	public String getCategoria() {
		return categoria;
	}

	/** @return cupo máximo */
	public int getCupo() {
		return cupo;
	}

	/** @return arreglo con los ids de los jugadores */
	public String[] getJugadoresIds() {
		return jugadores;
	}

	/**
	 * @return {@code true} si todavía caben jugadores
	 */
	public Boolean tieneCupo() {
		// Hay cupo mientras el número de jugadores sea menor que el máximo.
		return jugadores.length < cupo;
	}

	/**
	 * @param camiseta número de camiseta
	 * @return {@code true} si ningún jugador del equipo lo usa
	 */
	public Boolean camisetaDisponible(int camiseta) {
		// containsValue busca entre los valores del mapa (no las claves); el int se convierte a Integer automáticamente (autoboxing).
		return !camisetas.containsValue(camiseta);
	}

	/**
	 * Agrega un jugador al equipo y, si es de conjunto, registra su número de camiseta.
	 * No valida cupo ni camiseta: eso lo comprueba antes CentralJugadores con tieneCupo y camisetaDisponible.
	 *
	 * @param jugador jugador
	 */
	public void inscribirJugador(Jugador jugador) {
		// Se agranda el arreglo en una posición y se coloca el id del jugador al final.
		jugadores = Arrays.copyOf(jugadores, jugadores.length + 1);
		jugadores[jugadores.length - 1] = jugador.getIdJugador();
		// Pattern matching: solo los jugadores de conjunto tienen camiseta.
		if (jugador instanceof JugadorConjunto conjunto) {
			camisetas.put(jugador.getIdJugador(), conjunto.getCamiseta());
		}
	}

	/**
	 * Quita un jugador del equipo y libera su camiseta.
	 *
	 * @param jugador jugador
	 */
	public void quitarJugador(Jugador jugador) {
		// Stream: se dejan pasar solo los ids distintos al del jugador y se reconstruye el arreglo.
		jugadores = Arrays.stream(jugadores).filter(id -> !id.equals(jugador.getIdJugador())).toArray(String[]::new);
		// Se borra su camiseta del mapa.
		camisetas.remove(jugador.getIdJugador());
	}

	/**
	 * Registra una amonestación local de un jugador.
	 *
	 * @param idJugador    id del jugador
	 * @param amonestacion amonestación
	 */
	public void agregarAmonestacion(String idJugador, Amonestacion amonestacion) {
		// computeIfAbsent crea la lista la primera vez; add agrega la amonestación.
		amonestacionesLocalesJugadores.computeIfAbsent(idJugador, id -> new ArrayList<>()).add(amonestacion);
	}

	/**
	 * @param idJugador id del jugador
	 * @return sus amonestaciones locales; lista vacía si no tiene
	 */
	public List<Amonestacion> getAmonestaciones(String idJugador) {
		// getOrDefault evita devolver null.
		return amonestacionesLocalesJugadores.getOrDefault(idJugador, new ArrayList<>());
	}

	/**
	 * @return datos del equipo y ocupación "jugadores/cupo"
	 */
	@Override
	public String toString() {
		return idEquipo + " | " + nombre + " | " + deporte + " | " + categoria + " | jugadores: " + jugadores.length + "/" + cupo;
	}
}

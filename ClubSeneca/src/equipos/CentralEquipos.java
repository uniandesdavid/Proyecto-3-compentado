// Paquete del modelo de equipos del club.
package equipos;

// ArrayList: lista dinámica.
import java.util.ArrayList;
// Arrays: utilidades para arreglos.
import java.util.Arrays;
// LinkedHashMap: mapa que conserva el orden de inserción.
import java.util.LinkedHashMap;
// List: interfaz general de listas.
import java.util.List;

// Jugador del club.
import jugadores.Jugador;

/**
 * Central (registro) de los equipos del club.
 * <p>
 * Responsabilidad (modelo): crear, guardar, buscar y quitar equipos; inscribir o quitar
 * jugadores de un equipo; y ofrecer un "equipo anónimo" especial que se usa cuando un
 * dato necesita un equipo pero no se conoce cuál (p. ej. al cargar partidos antiguos).
 * <p>
 * Conceptos de POO: <b>composición</b> (contiene los {@link Equipo}),
 * <b>encapsulamiento</b> y <b>inicialización perezosa</b> (el equipo anónimo se crea la
 * primera vez que se pide). La usan CentralClubSeneca, ControladorAdministrador,
 * CentralGraficas y PersistenciaPartidos.
 */
public class CentralEquipos {

	/** Id reservado del equipo anónimo; {@code public static final} = constante accesible desde otras clases. */
	public static final String ID_ANONIMO = "EQ-ANONIMO";

	/** Ids de los equipos en orden de creación (copia paralela a las claves del mapa). */
	private String[] idEquipos;
	/** Equipos indexados por id. */
	private LinkedHashMap<String, Equipo> equipos;
	/** Equipo anónimo; se crea solo cuando se necesita. */
	private Equipo anonimo;
	/** Contador para generar ids "EQ-n". */
	private int contador;

	/**
	 * Crea una central sin equipos.
	 */
	public CentralEquipos() {
		idEquipos = new String[0];
		equipos = new LinkedHashMap<>();
	}

	/**
	 * Inscribe un jugador en un equipo.
	 *
	 * @param jugador jugador
	 * @param equipo  equipo destino
	 */
	public void inscribirJugador(Jugador jugador, Equipo equipo) {
		// Se delega en el propio equipo, que conoce su lista de jugadores y camisetas.
		equipo.inscribirJugador(jugador);
	}

	/**
	 * Quita un jugador de un equipo.
	 *
	 * @param jugador jugador
	 * @param equipo  equipo
	 */
	public void quitarJugador(Jugador jugador, Equipo equipo) {
		equipo.quitarJugador(jugador);
	}

	/**
	 * Crea un equipo nuevo con id automático y lo registra.
	 *
	 * @param nombre    nombre
	 * @param deporte   deporte
	 * @param categoria categoría
	 * @param cupo      máximo de jugadores
	 */
	public void crearEquipo(String nombre, String deporte, String categoria, int cupo) {
		// Se genera el id, se construye el equipo y se agrega.
		agregarEquipo(new Equipo(generarId(), nombre, deporte, categoria, cupo));
	}

	/**
	 * Registra un equipo ya construido (también lo usa la persistencia).
	 *
	 * @param equipo equipo a registrar
	 */
	public void agregarEquipo(Equipo equipo) {
		// Se guarda en el mapa por id.
		equipos.put(equipo.getIdEquipo(), equipo);
		// Y se añade su id al final del arreglo (copiándolo a uno de tamaño + 1).
		idEquipos = Arrays.copyOf(idEquipos, idEquipos.length + 1);
		idEquipos[idEquipos.length - 1] = equipo.getIdEquipo();
	}

	/**
	 * Quita un equipo de la central.
	 *
	 * @param idEquipo id del equipo
	 */
	public void quitarEquipo(String idEquipo) {
		// Map.remove borra la entrada (si no existe, no hace nada).
		equipos.remove(idEquipo);
		// Stream que filtra el id quitado y reconstruye el arreglo sin él.
		idEquipos = Arrays.stream(idEquipos).filter(id -> !id.equals(idEquipo)).toArray(String[]::new);
	}

	/**
	 * Devuelve un equipo por id; reconoce el id especial del equipo anónimo.
	 *
	 * @param idEquipo id del equipo
	 * @return el equipo, o {@code null} si no existe
	 */
	public Equipo getEquipo(String idEquipo) {
		// Se compara la constante con el parámetro así para que no falle si idEquipo es null.
		if (ID_ANONIMO.equals(idEquipo)) {
			return getEquipoAnonimo();
		}
		return equipos.get(idEquipo);
	}

	/**
	 * Busca un equipo por nombre, sin distinguir mayúsculas.
	 *
	 * @param nombre nombre buscado
	 * @return el primer equipo con ese nombre, o {@code null}
	 */
	public Equipo buscarPorNombre(String nombre) {
		// Búsqueda lineal en los valores del mapa.
		for (Equipo equipo : equipos.values()) {
			if (equipo.getNombre().equalsIgnoreCase(nombre)) {
				return equipo;
			}
		}
		// No se encontró.
		return null;
	}

	/**
	 * @return copia en lista de los equipos
	 */
	public List<Equipo> getEquipos() {
		return new ArrayList<>(equipos.values());
	}

	/**
	 * @return arreglo con los ids de los equipos
	 */
	public String[] getIdEquipos() {
		return idEquipos;
	}

	/**
	 * Indica si ya existe un equipo con el mismo nombre, deporte y categoría.
	 *
	 * @param nombre    nombre
	 * @param deporte   deporte
	 * @param categoria categoría
	 * @return {@code true} si existe (sirve para evitar duplicados)
	 */
	public Boolean existeEquipo(String nombre, String deporte, String categoria) {
		// Se revisa cada equipo comparando los tres campos sin importar mayúsculas.
		for (Equipo equipo : equipos.values()) {
			if (equipo.getNombre().equalsIgnoreCase(nombre) && equipo.getDeporte().equalsIgnoreCase(deporte)
					&& equipo.getCategoria().equalsIgnoreCase(categoria)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @param deporte deporte
	 * @return equipos de ese deporte
	 */
	public List<Equipo> getEquiposPorDeporte(String deporte) {
		// Lista resultado.
		List<Equipo> lista = new ArrayList<>();
		// Filtro manual por deporte.
		for (Equipo equipo : equipos.values()) {
			if (equipo.getDeporte().equalsIgnoreCase(deporte)) {
				lista.add(equipo);
			}
		}
		return lista;
	}

	/**
	 * Devuelve el equipo anónimo, creándolo la primera vez (inicialización perezosa).
	 * No se guarda en el mapa de equipos, así no aparece en los listados.
	 *
	 * @return el equipo anónimo
	 */
	public Equipo getEquipoAnonimo() {
		// Solo se construye si aún no existe; las siguientes llamadas devuelven el mismo objeto.
		if (anonimo == null) {
			anonimo = new Equipo(ID_ANONIMO, "Equipo anónimo", "", "", 0);
		}
		return anonimo;
	}

	/**
	 * Genera un id "EQ-n" libre.
	 *
	 * @return id no usado
	 */
	private String generarId() {
		String id;
		// Se prueban ids consecutivos hasta encontrar uno libre.
		do {
			id = "EQ-" + (++contador);
		} while (equipos.containsKey(id));
		return id;
	}
}

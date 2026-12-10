// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Fachada del modelo.
import controladores.CentralClubSeneca;
// Clase del modelo que representa un equipo del club.
import equipos.Equipo;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase del modelo que representa a un jugador.
import jugadores.Jugador;

/**
 * Guarda y carga los equipos del club en el archivo "equipos.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "equipos": [ { "idEquipo": "...", "nombre": "...", "deporte": "...", "categoria": "...",
 *                  "cupo": 0, "jugadores": ["idJugador1", ...] }, ... ] }
 * </pre>
 * De los jugadores solo se guardan sus identificadores; al cargar se buscan los objetos
 * Jugador que ya cargó PersistenciaJugadores (por eso esta persistencia va después).
 * <p>
 * La usa {@link CentralPersistencia}. Concepto de POO: herencia; extiende
 * {@link Persistencia} e implementa {@code guardar} y {@code cargar}.
 */
public class PersistenciaEquipos extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "equipos.json";

	/**
	 * Crea la persistencia de equipos indicando su archivo a la clase padre.
	 */
	public PersistenciaEquipos() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todos los equipos del club en "equipos.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los equipos
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan los equipos.
		JSONArray lista = new JSONArray();
		// Recorre cada equipo registrado en la central de equipos.
		for (Equipo equipo : club.getEquipos().getEquipos()) {
			// JSONArray.put agrega el equipo (ya convertido a JSONObject) al final del arreglo.
			lista.put(equipoAJSON(equipo));
		}
		// Envuelve el arreglo en { "equipos": [...] } y lo escribe en el disco.
		escribirJSON(ruta, new JSONObject().put("equipos", lista));
	}

	/**
	 * Lee "equipos.json" y agrega cada equipo a la central de equipos.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los equipos
	 * @throws PersistenciaException si el archivo no se puede leer o le faltan datos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// getJSONArray obtiene el arreglo de la clave "equipos" (JSONException si no existe).
			JSONArray lista = json.getJSONArray("equipos");
			// Recorre cada posición del arreglo.
			for (int i = 0; i < lista.length(); i++) {
				// getJSONObject(i) obtiene el objeto i; se reconstruye el equipo y se agrega a la central.
				club.getEquipos().agregarEquipo(equipoDesdeJSON(lista.getJSONObject(i), club));
			}
		// Si falta una clave o un valor tiene otro tipo, org.json lanza JSONException.
		} catch (JSONException e) {
			// Se convierte en la excepción propia, indicando el archivo dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un equipo en un objeto JSON.
	 *
	 * @param equipo el equipo a convertir
	 * @return objeto JSON con los datos del equipo y los ids de sus jugadores
	 */
	private JSONObject equipoAJSON(Equipo equipo) {
		// put encadenados: cada uno agrega una clave y devuelve el mismo JSONObject.
		// Los jugadores se guardan como arreglo de ids (textosAJSON), no como objetos completos.
		return new JSONObject().put("idEquipo", equipo.getIdEquipo()).put("nombre", equipo.getNombre()).put("deporte", equipo.getDeporte())
				.put("categoria", equipo.getCategoria()).put("cupo", equipo.getCupo()).put("jugadores", textosAJSON(equipo.getJugadoresIds()));
	}

	/**
	 * Reconstruye un equipo a partir de su objeto JSON y vuelve a inscribir a sus jugadores.
	 *
	 * @param json objeto JSON de un equipo
	 * @param club fachada del modelo, para buscar a los jugadores por id
	 * @return el equipo reconstruido
	 */
	private Equipo equipoDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// getString lee cada dato como texto y getInt lee el cupo como número entero.
		Equipo equipo = new Equipo(json.getString("idEquipo"), json.getString("nombre"), json.getString("deporte"),
				json.getString("categoria"), json.getInt("cupo"));
		// Recorre los ids de jugadores guardados (convertidos de JSONArray a String[]).
		for (String idJugador : textosDesdeJSON(json.getJSONArray("jugadores"))) {
			// Busca el objeto Jugador ya cargado; devuelve null si no existe.
			Jugador jugador = club.getJugadores().getJugadorPorId(idJugador);
			// Solo se inscribe si el jugador existe; los ids huérfanos se ignoran.
			if (jugador != null) {
				equipo.inscribirJugador(jugador);
			}
		}
		return equipo;
	}
}

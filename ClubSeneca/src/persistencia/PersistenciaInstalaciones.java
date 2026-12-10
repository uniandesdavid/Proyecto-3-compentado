// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Fecha sin hora (año, mes, día).
import java.time.LocalDate;
// HashMap es un diccionario clave → valor; aquí, fecha → horas del día.
import java.util.HashMap;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Fachada del modelo.
import controladores.CentralClubSeneca;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Central del modelo que administra las instalaciones.
import instalaciones.CentralInstalaciones;
// Clase del modelo que representa una instalación (cancha, mesa, etc.).
import instalaciones.Instalacion;

/**
 * Guarda y carga las instalaciones del club en el archivo "instalaciones.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "maximoSimultaneas": { "tipo": 2, ... },
 *   "instalaciones": [ { "instalacionId": "...", "tipo": "...", "admite": 4, "techada": true,
 *                        "horario": { "AAAA-MM-DD": [true, ...] },
 *                        "disponibilidad": { "AAAA-MM-DD": [true, ...] } }, ... ] }
 * </pre>
 * El horario y la disponibilidad son mapas fecha → arreglo de horas; en JSON se guardan
 * como un objeto cuyas claves son las fechas en texto.
 * <p>
 * La usa {@link CentralPersistencia}. Concepto de POO: herencia; extiende
 * {@link Persistencia} e implementa {@code guardar} y {@code cargar}.
 */
public class PersistenciaInstalaciones extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "instalaciones.json";

	/**
	 * Crea la persistencia de instalaciones indicando su archivo a la clase padre.
	 */
	public PersistenciaInstalaciones() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe en "instalaciones.json" los máximos de reservas simultáneas por tipo y todas las instalaciones.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen las instalaciones
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Variable local para no repetir club.getInstalaciones().
		CentralInstalaciones instalaciones = club.getInstalaciones();
		// Arreglo JSON vacío donde se acumulan las instalaciones.
		JSONArray lista = new JSONArray();
		// Recorre cada instalación registrada.
		for (Instalacion instalacion : instalaciones.getInstalaciones()) {
			// Agrega la instalación convertida a JSONObject.
			lista.put(instalacionAJSON(instalacion));
		}
		// new JSONObject(mapa) convierte directamente un Map de Java (tipo → máximo) en un objeto JSON.
		// Luego se agrega la lista de instalaciones y se escribe todo en el disco.
		escribirJSON(ruta, new JSONObject().put("maximoSimultaneas", new JSONObject(instalaciones.getMaximoSimultaneas()))
				.put("instalaciones", lista));
	}

	/**
	 * Lee "instalaciones.json" y registra los máximos simultáneos y las instalaciones.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran las instalaciones
	 * @throws PersistenciaException si el archivo no se puede leer o le faltan datos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Central donde se registran los datos leídos.
			CentralInstalaciones instalaciones = club.getInstalaciones();
			// getJSONObject obtiene el objeto anidado { "tipo": máximo, ... }.
			JSONObject maximos = json.getJSONObject("maximoSimultaneas");
			// keySet devuelve el conjunto de claves del objeto JSON (los tipos de instalación).
			for (String tipo : maximos.keySet()) {
				// getInt(tipo) lee el máximo de ese tipo como entero y se guarda en la central.
				instalaciones.setMaximoSimultaneas(tipo, maximos.getInt(tipo));
			}
			// Arreglo con las instalaciones guardadas.
			JSONArray lista = json.getJSONArray("instalaciones");
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye cada instalación y la agrega a la central.
				instalaciones.agregarInstalacion(instalacionDesdeJSON(lista.getJSONObject(i)));
			}
		// Falta una clave o un valor tiene otro tipo.
		} catch (JSONException e) {
			// Se convierte en la excepción propia, indicando el archivo dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte una instalación en un objeto JSON.
	 *
	 * @param instalacion la instalación a convertir
	 * @return objeto JSON con id, tipo, capacidad, si es techada, horario y disponibilidad
	 */
	private JSONObject instalacionAJSON(Instalacion instalacion) {
		// put encadenados; el horario y la disponibilidad (mapas) se convierten con horarioAJSON.
		return new JSONObject().put("instalacionId", instalacion.getInstalacionId()).put("tipo", instalacion.getTipo())
				.put("admite", instalacion.getAdmite()).put("techada", instalacion.getTechada())
				.put("horario", horarioAJSON(instalacion.getHorario())).put("disponibilidad", horarioAJSON(instalacion.getDisponibilidad()));
	}

	/**
	 * Reconstruye una instalación a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de una instalación
	 * @return la instalación reconstruida
	 */
	private Instalacion instalacionDesdeJSON(JSONObject json) {
		// getString, getInt y getBoolean leen cada valor con su tipo; getJSONObject lee los mapas anidados.
		return new Instalacion(json.getString("instalacionId"), json.getString("tipo"), json.getInt("admite"), json.getBoolean("techada"),
				horarioDesdeJSON(json.getJSONObject("horario")), horarioDesdeJSON(json.getJSONObject("disponibilidad")));
	}

	/**
	 * Convierte un mapa fecha → horas en un objeto JSON cuyas claves son las fechas en texto.
	 *
	 * @param horario mapa de fechas a arreglos de horas
	 * @return objeto JSON { "AAAA-MM-DD": [true, false, ...], ... }
	 */
	private JSONObject horarioAJSON(HashMap<LocalDate, Boolean[]> horario) {
		// Objeto JSON vacío que se va llenando.
		JSONObject json = new JSONObject();
		// keySet devuelve todas las fechas (claves) del mapa.
		for (LocalDate fecha : horario.keySet()) {
			// Las claves de un JSON deben ser texto: la fecha se pasa a AAAA-MM-DD; horario.get(fecha) da sus horas.
			json.put(fechaAJSON(fecha), horasAJSON(horario.get(fecha)));
		}
		return json;
	}

	/**
	 * Convierte un objeto JSON { "AAAA-MM-DD": [horas] } en un mapa fecha → horas.
	 *
	 * @param json objeto JSON leído del archivo
	 * @return el mapa reconstruido
	 */
	private HashMap<LocalDate, Boolean[]> horarioDesdeJSON(JSONObject json) {
		// Mapa vacío; el operador diamante <> deduce los tipos de la declaración.
		HashMap<LocalDate, Boolean[]> horario = new HashMap<>();
		// Recorre cada clave (fecha en texto) del objeto JSON.
		for (String fecha : json.keySet()) {
			// HashMap.put guarda la pareja: la fecha convertida a LocalDate y su arreglo de horas.
			horario.put(fechaDesdeJSON(fecha), horasDesdeJSON(json.getJSONArray(fecha)));
		}
		return horario;
	}
}

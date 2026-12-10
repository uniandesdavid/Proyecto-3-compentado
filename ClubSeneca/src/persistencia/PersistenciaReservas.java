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
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase del modelo que representa la reserva de una instalación.
import reservas.Reserva;

/**
 * Guarda y carga las reservas de instalaciones en el archivo "reservas.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "reservas": [ { "idReserva": "...", "instalacion": "idInstalacion", "fecha": "AAAA-MM-DD",
 *                   "horas": [8, 9], "reservadoPor": "username" }, ... ] }
 * </pre>
 * De la instalación solo se guarda su id; al cargar se busca la Instalacion que ya cargó
 * PersistenciaInstalaciones. Las reservas cuya instalación ya no existe se descartan.
 * <p>
 * La usa {@link CentralPersistencia}. Concepto de POO: herencia; extiende
 * {@link Persistencia} e implementa {@code guardar} y {@code cargar}.
 */
public class PersistenciaReservas extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "reservas.json";

	/**
	 * Crea la persistencia de reservas indicando su archivo a la clase padre.
	 */
	public PersistenciaReservas() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todas las reservas en "reservas.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen las reservas
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan las reservas.
		JSONArray lista = new JSONArray();
		// Recorre cada reserva de la central de reservas.
		for (Reserva reserva : club.getReservas().getReservas()) {
			// JSONArray.put agrega la reserva convertida a JSONObject.
			lista.put(reservaAJSON(reserva));
		}
		// Escribe { "reservas": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("reservas", lista));
	}

	/**
	 * Lee "reservas.json" y agrega a la central las reservas cuya instalación existe.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran las reservas
	 * @throws PersistenciaException si el archivo no se puede leer o le faltan datos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Obtiene el arreglo de la clave "reservas".
			JSONArray lista = json.getJSONArray("reservas");
			// Recorre cada reserva guardada.
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye la reserva a partir del objeto de la posición i.
				Reserva reserva = reservaDesdeJSON(lista.getJSONObject(i), club);
				// Si la instalación ya no existe, getInstalacion devolvió null y la reserva se descarta.
				if (reserva.getInstalacion() != null) {
					club.getReservas().agregarReserva(reserva);
				}
			}
		// JSONException: falta una clave o el tipo no coincide; NullPointerException: dato nulo al reconstruir.
		} catch (JSONException | NullPointerException e) {
			// Se convierte en la excepción propia, indicando el archivo dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte una reserva en un objeto JSON.
	 *
	 * @param reserva la reserva a convertir
	 * @return objeto JSON con el id, la instalación, la fecha, las horas y quién reservó
	 */
	private JSONObject reservaAJSON(Reserva reserva) {
		// La instalación se guarda por su id; la fecha como AAAA-MM-DD y las horas como arreglo de enteros.
		return new JSONObject().put("idReserva", reserva.getIdReserva()).put("instalacion", reserva.getInstalacion().getInstalacionId())
				.put("fecha", fechaAJSON(reserva.getFecha())).put("horas", enterosAJSON(reserva.getHoras()))
				.put("reservadoPor", reserva.getReservadoPor());
	}

	/**
	 * Reconstruye una reserva a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de una reserva
	 * @param club fachada del modelo, para buscar la instalación por su id
	 * @return la reserva reconstruida (su instalación puede ser null si ya no existe)
	 */
	private Reserva reservaDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// getInstalacion busca la instalación ya cargada; getString/getJSONArray leen los demás datos.
		return new Reserva(json.getString("idReserva"), club.getInstalaciones().getInstalacion(json.getString("instalacion")),
				fechaDesdeJSON(json.getString("fecha")), enterosDesdeJSON(json.getJSONArray("horas")), json.getString("reservadoPor"));
	}
}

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
// Venta que representa el pago de la mensualidad de un socio.
import tiendas.PagoMensualidad;

/**
 * Guarda y carga los datos generales del club en el archivo "club.json": el horario de
 * atención y los pagos de mensualidad de los socios.
 * <p>
 * Formato del archivo:
 * <pre>
 * { "horarioAtencion": [true, false, ...],
 *   "mensualidades": [ { "socio": "...", "valor": 0.0, "fecha": "AAAA-MM-DD", "periodo": "..." }, ... ] }
 * </pre>
 * La usa {@link CentralPersistencia}. Se carga después de PersistenciaUsuarios porque cada
 * pago guarda solo el username del socio y hay que buscar el objeto Usuario ya cargado.
 * <p>
 * Concepto de POO: herencia. Extiende la clase abstracta {@link Persistencia} e implementa
 * sus métodos abstractos {@code guardar} y {@code cargar} con {@code @Override}.
 */
public class PersistenciaClub extends Persistencia {

	// Nombre del archivo que maneja esta clase. static final: es una constante compartida por todos los objetos.
	private static final String ARCHIVO = "club.json";

	/**
	 * Crea la persistencia del club indicando su archivo a la clase padre.
	 */
	public PersistenciaClub() {
		// super(ARCHIVO) llama al constructor de Persistencia, que guarda el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe en "club.json" el horario de atención y todas las mensualidades pagadas.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los datos
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Crea un arreglo JSON vacío para ir agregando cada pago.
		JSONArray mensualidades = new JSONArray();
		// Recorre los pagos de mensualidad registrados en el club.
		for (PagoMensualidad pago : club.getMensualidades()) {
			// JSONArray.put agrega un elemento al final del arreglo; aquí, el pago convertido a JSONObject.
			mensualidades.put(pagoAJSON(pago));
		}
		// JSONObject.put agrega una clave con su valor y devuelve el mismo objeto, por eso se pueden encadenar los put.
		// Se arma { "horarioAtencion": [...], "mensualidades": [...] } y se escribe en el disco.
		escribirJSON(ruta, new JSONObject().put("horarioAtencion", horasAJSON(club.getHorarioAtencion())).put("mensualidades", mensualidades));
	}

	/**
	 * Lee "club.json" y registra en el club las mensualidades y el horario de atención.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los datos
	 * @throws PersistenciaException si el archivo no se puede leer o le faltan datos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo y lo convierte en un JSONObject (método heredado de Persistencia).
		JSONObject json = leerJSON(ruta);
		try {
			// getJSONArray devuelve el arreglo guardado en esa clave (lanza JSONException si no existe).
			JSONArray mensualidades = json.getJSONArray("mensualidades");
			// Recorre el arreglo por posición, de 0 a length()-1.
			for (int i = 0; i < mensualidades.length(); i++) {
				// getJSONObject(i) devuelve el objeto de la posición i; se reconstruye el pago y se registra en el club.
				club.registrarMensualidad(pagoDesdeJSON(mensualidades.getJSONObject(i), club));
			}
			// Convierte el arreglo de true/false en Boolean[] y lo asigna como horario de atención.
			club.setHorarioAtencion(horasDesdeJSON(json.getJSONArray("horarioAtencion")));
		// JSONException: falta una clave o un tipo no coincide; NullPointerException: un socio guardado ya no existe.
		} catch (JSONException | NullPointerException e) {
			// Se convierte en la excepción propia, indicando qué archivo está dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un pago de mensualidad en un objeto JSON.
	 * Del socio solo se guarda el username, para no duplicar sus datos (ya están en usuarios).
	 *
	 * @param pago el pago a convertir
	 * @return objeto JSON con socio, valor, fecha y periodo
	 */
	private JSONObject pagoAJSON(PagoMensualidad pago) {
		// Cada put agrega una clave; el valor float se guarda como número y la fecha como texto AAAA-MM-DD.
		return new JSONObject().put("socio", pago.getComprador().getUsername()).put("valor", pago.getValor())
				.put("fecha", fechaAJSON(pago.getFecha())).put("periodo", pago.getPeriodo());
	}

	/**
	 * Reconstruye un pago de mensualidad a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de un pago
	 * @param club fachada del modelo, para buscar al socio por su username
	 * @return el pago reconstruido
	 */
	private PagoMensualidad pagoDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// getString lee el valor de la clave como texto y getFloat como número decimal.
		// getUsuario busca el objeto Usuario ya cargado a partir de su username.
		return new PagoMensualidad(club.getUsuarios().getUsuario(json.getString("socio")), json.getFloat("valor"),
				fechaDesdeJSON(json.getString("fecha")), json.getString("periodo"));
	}
}

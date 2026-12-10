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
// Registro de asistencia y evaluación de un jugador en una sesión.
import entrenamientos.AsistenciaJugador;
// Clase padre (abstracta) de las sesiones de entrenamiento.
import entrenamientos.SesionEntrenamiento;
// Sesión de entrenamiento para un equipo completo (deportes de conjunto).
import entrenamientos.SesionEntrenamientoConjunto;
// Sesión de entrenamiento para jugadores convocados uno a uno (deportes de raqueta/individuales).
import entrenamientos.SesionEntrenamientoIndividual;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase del modelo que representa a un jugador.
import jugadores.Jugador;
// Reserva de la instalación donde se hace la sesión.
import reservas.Reserva;

/**
 * Guarda y carga las sesiones de entrenamiento en el archivo "entrenamientos.json".
 * <p>
 * Formato de cada sesión:
 * <pre>
 * { "tipo": "SesionEntrenamientoConjunto" | "SesionEntrenamientoIndividual", "idSesion": "...",
 *   "fecha": "AAAA-MM-DD", "horaInicio": 8, "duracion": 2, "entrenador": "username",
 *   "reserva": "idReserva", "equipoConvocadoId": "..." (solo conjunto),
 *   "jugadoresConvocados": [...] (solo individual),
 *   "asistencias": [ { "jugadorId": "...", "asistio": "...", "evaluacion": 0, "comentario": "..." } ] }
 * </pre>
 * Se guarda el nombre de la subclase en "tipo" para saber qué clase crear al cargar.
 * Las asistencias también se devuelven a cada Jugador para que su historial quede completo.
 * <p>
 * La usa {@link CentralPersistencia}; se carga después de reservas y jugadores.
 * Concepto de POO: herencia (extiende {@link Persistencia}) y polimorfismo: trata a las
 * sesiones como {@link SesionEntrenamiento} y usa pattern matching con instanceof para
 * guardar lo propio de cada subclase.
 */
public class PersistenciaEntrenamientos extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "entrenamientos.json";

	/**
	 * Crea la persistencia de entrenamientos indicando su archivo a la clase padre.
	 */
	public PersistenciaEntrenamientos() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todas las sesiones de entrenamiento en "entrenamientos.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen las sesiones
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan las sesiones.
		JSONArray lista = new JSONArray();
		// Recorre cada sesión registrada (sin importar si es de conjunto o individual).
		for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento().getSesiones()) {
			// Agrega la sesión convertida a JSONObject.
			lista.put(sesionAJSON(sesion));
		}
		// Escribe { "sesiones": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("sesiones", lista));
	}

	/**
	 * Lee "entrenamientos.json" y agrega las sesiones cuya reserva todavía existe.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran las sesiones
	 * @throws PersistenciaException si el archivo no se puede leer o le faltan datos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Arreglo con las sesiones guardadas.
			JSONArray lista = json.getJSONArray("sesiones");
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye la sesión de la posición i (puede ser null si su reserva ya no existe).
				SesionEntrenamiento sesion = sesionDesdeJSON(lista.getJSONObject(i), club);
				// Solo se agregan las sesiones válidas.
				if (sesion != null) {
					club.getSesionesEntrenamiento().agregarSesion(sesion);
				}
			}
		// Falta una clave o un valor tiene otro tipo.
		} catch (JSONException e) {
			// Se convierte en la excepción propia, indicando el archivo dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte una sesión de entrenamiento (de cualquier subclase) en un objeto JSON.
	 *
	 * @param sesion la sesión a convertir
	 * @return objeto JSON con los datos comunes, los propios de su subclase y sus asistencias
	 */
	private JSONObject sesionAJSON(SesionEntrenamiento sesion) {
		// getClass().getSimpleName() devuelve el nombre de la clase real del objeto (sin el paquete), p. ej. "SesionEntrenamientoConjunto".
		// Los demás put guardan los datos comunes; la reserva se guarda solo por su id.
		JSONObject json = new JSONObject().put("tipo", sesion.getClass().getSimpleName()).put("idSesion", sesion.getIdSesion())
				.put("fecha", fechaAJSON(sesion.getFecha())).put("horaInicio", sesion.getHoraInicio()).put("duracion", sesion.getDuracion())
				.put("entrenador", sesion.getEntrenadorUsername()).put("reserva", sesion.getReserva().getIdReserva());
		// Pattern matching: si sesion es SesionEntrenamientoConjunto, la variable "conjunto" ya queda con ese tipo (sin cast manual).
		if (sesion instanceof SesionEntrenamientoConjunto conjunto) {
			// Una sesión de conjunto convoca a un equipo entero: se guarda su id.
			json.put("equipoConvocadoId", conjunto.getEquipoConvocadoId());
		// Si es individual, se guardan los ids de los jugadores convocados.
		} else if (sesion instanceof SesionEntrenamientoIndividual individual) {
			json.put("jugadoresConvocados", textosAJSON(individual.getJugadoresConvocados()));
		}
		// Arreglo para las asistencias de la sesión.
		JSONArray asistencias = new JSONArray();
		// getAsistencias() es un mapa; values() devuelve solo sus valores (los objetos AsistenciaJugador).
		for (AsistenciaJugador asistencia : sesion.getAsistencias().values()) {
			asistencias.put(asistenciaAJSON(asistencia));
		}
		// put devuelve el mismo JSONObject, así que se puede retornar directamente.
		return json.put("asistencias", asistencias);
	}

	/**
	 * Reconstruye una sesión de entrenamiento a partir de su objeto JSON, con sus asistencias.
	 *
	 * @param json objeto JSON de una sesión
	 * @param club fachada del modelo, para buscar la reserva y los jugadores
	 * @return la sesión reconstruida, o null si su reserva ya no existe
	 */
	private SesionEntrenamiento sesionDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Busca la reserva ya cargada por su id.
		Reserva reserva = club.getReservas().getReserva(json.getString("reserva"));
		// Sin reserva la sesión no tiene dónde hacerse: se descarta devolviendo null.
		if (reserva == null) {
			return null;
		}
		// Operador ternario (condición ? valorSiTrue : valorSiFalse): según el "tipo" guardado se crea
		// una SesionEntrenamientoConjunto (con el equipo convocado) o una SesionEntrenamientoIndividual (con los jugadores).
		// Ambas se guardan en una variable del tipo padre: polimorfismo.
		SesionEntrenamiento sesion = json.getString("tipo").equals("SesionEntrenamientoConjunto")
				? new SesionEntrenamientoConjunto(json.getString("idSesion"), fechaDesdeJSON(json.getString("fecha")), json.getInt("horaInicio"),
						json.getInt("duracion"), json.getString("entrenador"), reserva, json.getString("equipoConvocadoId"))
				: new SesionEntrenamientoIndividual(json.getString("idSesion"), fechaDesdeJSON(json.getString("fecha")),
						json.getInt("horaInicio"), json.getInt("duracion"), json.getString("entrenador"), reserva,
						textosDesdeJSON(json.getJSONArray("jugadoresConvocados")));
		// Arreglo con las asistencias guardadas.
		JSONArray asistencias = json.getJSONArray("asistencias");
		for (int i = 0; i < asistencias.length(); i++) {
			// Reconstruye la asistencia i, enlazada a esta sesión.
			AsistenciaJugador asistencia = asistenciaDesdeJSON(asistencias.getJSONObject(i), sesion);
			// La registra en la sesión.
			sesion.agregarAsistencia(asistencia);
			// Busca al jugador para registrarle también la asistencia en su historial (relación en ambos sentidos).
			Jugador jugador = club.getJugadores().getJugadorPorId(asistencia.getJugadorId());
			// Si el jugador ya no existe, solo queda registrada en la sesión.
			if (jugador != null) {
				jugador.agregarAsistencia(asistencia);
			}
		}
		return sesion;
	}

	/**
	 * Convierte la asistencia de un jugador en un objeto JSON.
	 *
	 * @param asistencia la asistencia a convertir
	 * @return objeto JSON con el jugador, si asistió, la evaluación y el comentario
	 */
	private JSONObject asistenciaAJSON(AsistenciaJugador asistencia) {
		// put encadenados con los cuatro datos de la asistencia (la sesión no se guarda: ya es la que la contiene).
		return new JSONObject().put("jugadorId", asistencia.getJugadorId()).put("asistio", asistencia.getAsistio())
				.put("evaluacion", asistencia.getEvaluacion()).put("comentario", asistencia.getComentario());
	}

	/**
	 * Reconstruye la asistencia de un jugador a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de una asistencia
	 * @param sesion la sesión a la que pertenece
	 * @return la asistencia reconstruida
	 */
	private AsistenciaJugador asistenciaDesdeJSON(JSONObject json, SesionEntrenamiento sesion) {
		// Crea la asistencia con el jugador, el estado ("asistió", "llegó tarde"...) y la sesión.
		AsistenciaJugador asistencia = new AsistenciaJugador(json.getString("jugadorId"), json.getString("asistio"), sesion);
		// getInt lee la evaluación como entero y se asigna con el setter.
		asistencia.setEvaluacion(json.getInt("evaluacion"));
		// getString lee el comentario del entrenador.
		asistencia.setComentario(json.getString("comentario"));
		return asistencia;
	}
}

// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Fecha sin hora (año, mes, día).
import java.time.LocalDate;
// ArrayList: lista de tamaño variable basada en un arreglo.
import java.util.ArrayList;
// List: interfaz general de listas.
import java.util.List;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Fachada del modelo.
import controladores.CentralClubSeneca;
// Clase padre de las estadísticas de un jugador.
import estadisticas.Estadistica;
// Estadística de baloncesto (puntos y rebotes).
import estadisticas.EstadisticaBasket;
// Estadística de fútbol (goles y asistencias).
import estadisticas.EstadisticaFutbol;
// Estadística de tenis de mesa (sets y puntos totales).
import estadisticas.EstadisticaTenisMesa;
// Estadística de tenis y pádel (sets, games, aces y errores no forzados).
import estadisticas.EstadisticaTenisPadel;
// Estadística de voleibol (aces y bloqueos).
import estadisticas.EstadisticaVolley;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase padre (abstracta) de los jugadores.
import jugadores.Jugador;
// Jugador de un deporte de conjunto (fútbol, baloncesto, voleibol).
import jugadores.JugadorConjunto;
// Jugador de una disciplina individual (tenis, pádel, tenis de mesa), con ranking ELO.
import jugadores.JugadorIndividual;
// Usuario del club al que pertenece el jugador.
import usuarios.Usuario;

/**
 * Guarda y carga los jugadores del club en el archivo "jugadores.json".
 * <p>
 * Formato de cada jugador:
 * <pre>
 * { "tipo": "JugadorIndividual" | "JugadorConjunto", "idJugador": "...", "usuario": "username",
 *   "partidosSuspendido": 0, "amonestaciones": 0, "estadisticaAcumulada": { ... },
 *   "disciplina", "nivel", "elo", "historialElo", "historialFechasElo"   (solo individual)
 *   "posicion", "camiseta", "equipoId", "deporte"                         (solo conjunto) }
 * </pre>
 * También ofrece {@link #estadisticaAJSON} y {@link #estadisticaDesdeJSON} con visibilidad de
 * paquete, porque PersistenciaPartidos los reutiliza para las estadísticas de cada partido.
 * <p>
 * La usa {@link CentralPersistencia}; se carga después de los usuarios y antes de los equipos.
 * Concepto de POO: herencia (extiende {@link Persistencia}) y polimorfismo: guarda el
 * nombre de la subclase real del jugador y de la estadística para recrear el mismo tipo.
 */
public class PersistenciaJugadores extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "jugadores.json";

	/**
	 * Crea la persistencia de jugadores indicando su archivo a la clase padre.
	 */
	public PersistenciaJugadores() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todos los jugadores en "jugadores.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los jugadores
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan los jugadores.
		JSONArray lista = new JSONArray();
		// Recorre cada jugador (individual o de conjunto) como su tipo padre Jugador.
		for (Jugador jugador : club.getJugadores().getJugadores()) {
			// Agrega el jugador convertido a JSONObject.
			lista.put(jugadorAJSON(jugador));
		}
		// Escribe { "jugadores": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("jugadores", lista));
	}

	/**
	 * Lee "jugadores.json" y agrega cada jugador reconstruido a la central de jugadores.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los jugadores
	 * @throws PersistenciaException si el archivo no se puede leer, le faltan datos, un jugador
	 *                               apunta a un usuario inexistente o tiene suspensión negativa
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Arreglo con los jugadores guardados.
			JSONArray lista = json.getJSONArray("jugadores");
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye el jugador i y lo agrega a la central.
				club.getJugadores().agregarJugador(jugadorDesdeJSON(lista.getJSONObject(i), club));
			}
		// Falta una clave o un valor tiene otro tipo. (Las PersistenciaException de jugadorDesdeJSON no se capturan aquí: siguen hacia arriba.)
		} catch (JSONException e) {
			// Se convierte en la excepción propia, indicando el archivo dañado.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un jugador (individual o de conjunto) en un objeto JSON.
	 *
	 * @param jugador el jugador a convertir
	 * @return objeto JSON con los datos comunes, los de su subclase y su estadística acumulada
	 */
	private JSONObject jugadorAJSON(Jugador jugador) {
		// "tipo" guarda el nombre de la clase real (getSimpleName); del usuario solo se guarda el username.
		// La estadística acumulada se guarda como un objeto JSON anidado.
		JSONObject json = new JSONObject().put("tipo", jugador.getClass().getSimpleName()).put("idJugador", jugador.getIdJugador())
				.put("usuario", jugador.getUsuario().getUsername()).put("partidosSuspendido", jugador.getPartidosSuspendido())
				.put("amonestaciones", jugador.getAmonestaciones())
				.put("estadisticaAcumulada", estadisticaAJSON(jugador.getEstadisticaAcumulada()));
		// Pattern matching: si es JugadorIndividual, "individual" queda con ese tipo.
		if (jugador instanceof JugadorIndividual individual) {
			// Datos propios: disciplina, nivel, ELO actual y la lista histórica de ELO (put acepta una List y la convierte en arreglo).
			json.put("disciplina", individual.getDisciplina()).put("nivel", individual.getNivel()).put("elo", individual.getElo())
					.put("historialElo", individual.getHistorialElo());
			// Arreglo para las fechas de cada cambio de ELO.
			JSONArray fechasElo = new JSONArray();
			// forEach con lambda: para cada fecha de la lista, se agrega su texto AAAA-MM-DD al arreglo.
			individual.getHistorialFechasElo().forEach(fecha -> fechasElo.put(fecha.toString()));
			json.put("historialFechasElo", fechasElo);
		// Si es de conjunto, se guardan posición, camiseta, equipo y deporte.
		} else if (jugador instanceof JugadorConjunto conjunto) {
			json.put("posicion", conjunto.getPosicion()).put("camiseta", conjunto.getCamiseta()).put("equipoId", conjunto.getEquipoId())
					.put("deporte", conjunto.getDeporte());
		}
		return json;
	}

	/**
	 * Reconstruye un jugador a partir de su objeto JSON, con su historial, suspensión,
	 * amonestaciones y estadística acumulada.
	 *
	 * @param json objeto JSON de un jugador
	 * @param club fachada del modelo, para buscar su usuario
	 * @return el jugador reconstruido
	 * @throws PersistenciaException si su usuario no existe o los partidos de suspensión son negativos
	 */
	private Jugador jugadorDesdeJSON(JSONObject json, CentralClubSeneca club) throws PersistenciaException {
		// Busca el usuario ya cargado por su username.
		Usuario usuario = club.getUsuarios().getUsuario(json.getString("usuario"));
		// Un jugador sin usuario es un dato roto: se detiene la carga.
		if (usuario == null) {
			throw new PersistenciaException("El jugador " + json.getString("idJugador") + " tiene un usuario inexistente");
		}
		// Id del jugador.
		String id = json.getString("idJugador");
		// Ternario: según el "tipo" se crea un JugadorIndividual (disciplina, nivel, elo) o un JugadorConjunto
		// (posición, camiseta, equipo, deporte). getFloat lee el ELO como decimal y getInt la camiseta como entero.
		Jugador jugador = json.getString("tipo").equals("JugadorIndividual")
				? new JugadorIndividual(id, usuario, json.getString("disciplina"), json.getString("nivel"), json.getFloat("elo"))
				: new JugadorConjunto(id, usuario, json.getString("posicion"), json.getInt("camiseta"), json.getString("equipoId"),
						json.getString("deporte"));
		// Pattern matching combinado con &&: solo entra si es individual Y el JSON tiene la clave "historialElo".
		// JSONObject.has indica si existe una clave (los archivos antiguos podían no tenerla).
		if (jugador instanceof JugadorIndividual individual && json.has("historialElo")) {
			// Lista donde se reconstruye el historial de ELO.
			List<Float> historial = new ArrayList<>();
			// JSONArray es Iterable: el for-each entrega cada elemento como Object.
			for (Object elo : json.getJSONArray("historialElo")) {
				// org.json puede devolver Integer, Double o BigDecimal: se hace cast a Number (padre común) y floatValue lo pasa a float.
				historial.add(((Number) elo).floatValue());
			}
			individual.setHistorialElo(historial);
			// Lista donde se reconstruyen las fechas de cada cambio de ELO.
			List<LocalDate> fechas = new ArrayList<>();
			// Las fechas son opcionales por compatibilidad con archivos viejos.
			if (json.has("historialFechasElo")) {
				for (Object fecha : json.getJSONArray("historialFechasElo")) {
					// toString pasa el Object a texto y LocalDate.parse lo convierte en fecha.
					fechas.add(LocalDate.parse(fecha.toString()));
				}
			}
			// Si hay menos fechas que valores de ELO, se completan con la fecha de hoy (LocalDate.now) para que ambas listas midan lo mismo.
			while (fechas.size() < historial.size()) {
				fechas.add(LocalDate.now());
			}
			individual.setHistorialFechasElo(fechas);
		}
		// Partidos que le quedan de suspensión.
		int partidos = json.getInt("partidosSuspendido");

		// Un valor negativo no tiene sentido: el archivo está dañado.
		if (partidos < 0) {
			throw new PersistenciaException(
					"Los partidos de suspension no pueden ser negativos");
		}

		// Solo se suspende si hay partidos pendientes (suspender no admite 0).
		if (partidos > 0) {
			jugador.suspender(partidos);
		}
		// No hay setter de amonestaciones: se repite aumentarAmonestaciones() tantas veces como el número guardado.
		for (int i = 0; i < json.getInt("amonestaciones"); i++) {
			jugador.aumentarAmonestaciones();
		}
		// El jugador empieza con estadística en cero: se le suma la estadística acumulada guardada.
		jugador.acumularEstadistica(estadisticaDesdeJSON(json.getJSONObject("estadisticaAcumulada")));
		return jugador;
	}

	/**
	 * Convierte una estadística de cualquier deporte en un objeto JSON.
	 * Es static y sin modificador de acceso (visibilidad de paquete) porque también la usa PersistenciaPartidos.
	 *
	 * @param estadistica la estadística a convertir
	 * @return objeto JSON con el tipo, el usuario y los valores propios del deporte
	 */
	static JSONObject estadisticaAJSON(Estadistica estadistica) {
		// "tipo" guarda la subclase real; si no hay usuario asociado se guarda "" (ternario), porque put con null quitaría la clave.
		JSONObject json = new JSONObject().put("tipo", estadistica.getClass().getSimpleName()).put("usuarioUsername",
				estadistica.getUsuarioUsername() == null ? "" : estadistica.getUsuarioUsername());
		// Cadena de pattern matching: según la subclase, "e" queda con su tipo concreto y se guardan sus valores.
		if (estadistica instanceof EstadisticaFutbol e) {
			json.put("goles", e.getGoles()).put("asistencias", e.getAsistencias());
		} else if (estadistica instanceof EstadisticaBasket e) {
			json.put("puntos", e.getPuntos()).put("rebotes", e.getRebotes());
		} else if (estadistica instanceof EstadisticaVolley e) {
			json.put("aces", e.getAces()).put("bloqueos", e.getBloqueos());
		} else if (estadistica instanceof EstadisticaTenisPadel e) {
			json.put("setGanados", e.getSetGanados()).put("gamesGanados", e.getGamesGanados()).put("aces", e.getAces())
					.put("erroresNoForzados", e.getErroresNoForzados());
		} else if (estadistica instanceof EstadisticaTenisMesa e) {
			json.put("setGanados", e.getSetGanados()).put("puntosTotales", e.getPuntosTotales());
		}
		return json;
	}

	/**
	 * Reconstruye una estadística a partir de su objeto JSON, creando la subclase del deporte correcto.
	 * Es static y de visibilidad de paquete porque también la usa PersistenciaPartidos.
	 *
	 * @param json objeto JSON de una estadística
	 * @return la estadística reconstruida (fútbol si el tipo no es otro conocido)
	 */
	static Estadistica estadisticaDesdeJSON(JSONObject json) {
		// Username asociado a la estadística ("" si no tenía).
		String usuario = json.getString("usuarioUsername");
		// Switch expression (Java 14+): cada "case ... ->" produce un valor y el switch completo se devuelve con return.
		return switch (json.getString("tipo")) {
		case "EstadisticaBasket" -> new EstadisticaBasket(usuario, json.getInt("puntos"), json.getInt("rebotes"));
		case "EstadisticaVolley" -> new EstadisticaVolley(usuario, json.getInt("aces"), json.getInt("bloqueos"));
		case "EstadisticaTenisPadel" -> new EstadisticaTenisPadel(usuario, json.getInt("setGanados"), json.getInt("gamesGanados"),
				json.getInt("aces"), json.getInt("erroresNoForzados"));
		case "EstadisticaTenisMesa" -> new EstadisticaTenisMesa(usuario, json.getInt("setGanados"), json.getInt("puntosTotales"));
		// default cubre "EstadisticaFutbol" y cualquier otro valor.
		default -> new EstadisticaFutbol(usuario, json.getInt("goles"), json.getInt("asistencias"));
		};
	}
}

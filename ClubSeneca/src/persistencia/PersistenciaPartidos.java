// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Fecha con hora (año, mes, día, hora, minuto...).
import java.time.LocalDateTime;
// Arrays trae utilidades para arreglos; aquí asList para buscar en un arreglo como si fuera lista.
import java.util.Arrays;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Clase padre de las amonestaciones (tarjetas) de un jugador.
import amonestaciones.Amonestacion;
// Amonestación de fútbol: tarjetas amarillas y rojas.
import amonestaciones.AmonestacionFutbol;
// Competencia externa (ASCUN o Cerros).
import competencia.Competencia;
// Equipo rival dentro de una competencia.
import competencia.EquipoAfueraCompetencia;
// Equipo del club dentro de una competencia.
import competencia.EquipoPropioCompetencia;
// Fachada del modelo.
import controladores.CentralClubSeneca;
// Central del modelo que administra los equipos.
import equipos.CentralEquipos;
// Equipo del club.
import equipos.Equipo;
// Clase padre de las estadísticas.
import estadisticas.Estadistica;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase padre de los partidos.
import partidos.Partido;
// Partido de un equipo del club contra uno de afuera, dentro de una competencia.
import partidos.PartidoCompetencia;
// Partido entre dos equipos del club.
import partidos.PartidoInterno;
// Partido de práctica entre jugadores, asociado a una reserva.
import partidos.PartidoPractica;

/**
 * Guarda y carga los partidos (internos, de competencia y de práctica) en el archivo "partidos.json".
 * <p>
 * Formato de cada partido:
 * <pre>
 * { "tipo": "PartidoInterno" | "PartidoCompetencia" | "PartidoPractica", "idPartido": "...",
 *   "fecha": "AAAA-MM-DDTHH:MM", "deporte": "...", "categoria": "...", "cerrado": false,
 *   "estadisticas": [ ... ], "amonestaciones": [ { "tipo": "...", "idJugador": "...", "amarillas": 0, "rojas": 0 } ],
 *   ...datos propios de cada tipo... }
 * </pre>
 * Al cargar, además de recrear el partido, reconstruye sus relaciones: lo agrega a su
 * competencia, acumula sus estadísticas en ella y registra las amonestaciones en los equipos.
 * <p>
 * La usa {@link CentralPersistencia}; se carga después de equipos, reservas y competencias.
 * Concepto de POO: herencia (extiende {@link Persistencia}), polimorfismo, pattern matching
 * con instanceof y switch con flechas para elegir la subclase de Partido.
 */
public class PersistenciaPartidos extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "partidos.json";

	/**
	 * Crea la persistencia de partidos indicando su archivo a la clase padre.
	 */
	public PersistenciaPartidos() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todos los partidos en "partidos.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los partidos
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan los partidos.
		JSONArray lista = new JSONArray();
		// Recorre cada partido como su tipo padre Partido.
		for (Partido partido : club.getPartidos().getPartidos()) {
			// Agrega el partido convertido a JSONObject.
			lista.put(partidoAJSON(partido));
		}
		// Escribe { "partidos": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("partidos", lista));
	}

	/**
	 * Lee "partidos.json" y agrega cada partido reconstruido a la central de partidos.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los partidos
	 * @throws PersistenciaException si el archivo no se puede leer o sus datos son inválidos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Arreglo con los partidos guardados.
			JSONArray lista = json.getJSONArray("partidos");
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye el partido i y lo agrega a la central.
				club.getPartidos().agregarPartido(partidoDesdeJSON(lista.getJSONObject(i), club));
			}
		// JSONException: falta una clave; ClassCastException: un equipo de la competencia no es del tipo esperado;
		// NullPointerException: la competencia o algún equipo referenciado ya no existe.
		} catch (JSONException | ClassCastException | NullPointerException e) {
			// Todos estos casos significan que el archivo es inválido.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un partido de cualquier tipo en un objeto JSON.
	 *
	 * @param partido el partido a convertir
	 * @return objeto JSON con los datos comunes, estadísticas, amonestaciones y los datos de su subclase
	 */
	private JSONObject partidoAJSON(Partido partido) {
		// Datos comunes; la fecha es LocalDateTime y su toString da el formato ISO AAAA-MM-DDTHH:MM.
		JSONObject json = new JSONObject().put("tipo", partido.getClass().getSimpleName()).put("idPartido", partido.getIdPartido())
				.put("fecha", partido.getFecha().toString()).put("deporte", partido.getDeporte()).put("categoria", partido.getCategoria())
				.put("cerrado", partido.getCerrado());
		// Arreglo con las estadísticas registradas en el partido.
		JSONArray estadisticas = new JSONArray();
		for (Estadistica estadistica : partido.getEstadisticas()) {
			// Reutiliza el método estático de PersistenciaJugadores (accesible por estar en el mismo paquete).
			estadisticas.put(PersistenciaJugadores.estadisticaAJSON(estadistica));
		}
		// Arreglo con las amonestaciones del partido.
		JSONArray amonestaciones = new JSONArray();
		for (Amonestacion amonestacion : partido.getAmonestaciones()) {
			amonestaciones.put(amonestacionAJSON(amonestacion));
		}
		json.put("estadisticas", estadisticas).put("amonestaciones", amonestaciones);
		// Pattern matching: datos propios de un partido interno (ids de equipos, marcador y jugadores habilitados).
		if (partido instanceof PartidoInterno interno) {
			json.put("equipo1", interno.getEquipo1().getIdEquipo()).put("equipo2", interno.getEquipo2().getIdEquipo())
					.put("puntuacion1", interno.getPuntuacionEquipo1()).put("puntuacion2", interno.getPuntuacionEquipo2())
					.put("habilitados1", textosAJSON(interno.getHabilitadosEquipo1()))
					.put("habilitados2", textosAJSON(interno.getHabilitadosEquipo2()));
		// Datos propios de un partido de competencia (ids de competencia y equipos, escenario, habilitados y marcador).
		} else if (partido instanceof PartidoCompetencia competencia) {
			json.put("competenciaId", competencia.getCompetenciaId())
					.put("equipoPropio", competencia.getEquipoPropio().getEquipoCompetenciaId())
					.put("equipoAfuera", competencia.getEquipoAfuera().getEquipoCompetenciaId()).put("escenario", competencia.getEscenario())
					.put("habilitados", textosAJSON(competencia.getJugadoresHabilitados()))
					.put("puntuacionPropio", competencia.getPuntuacionEquipoPropio())
					.put("puntuacionAfuera", competencia.getPuntuacionEquipoAfuera());
		// Datos propios de un partido de práctica; si no tiene reserva se guarda "" (ternario).
		} else if (partido instanceof PartidoPractica practica) {
			json.put("reservador", practica.getReservador()).put("reserva", practica.getReserva() == null ? "" : practica.getReserva().getIdReserva())
					.put("disciplina", practica.getDisciplina()).put("equipo1", textosAJSON(practica.getEquipo1()))
					.put("equipo2", textosAJSON(practica.getEquipo2()));
		}
		return json;
	}

	/**
	 * Reconstruye un partido a partir de su objeto JSON y restablece sus relaciones con
	 * la competencia y los equipos.
	 *
	 * @param json objeto JSON de un partido
	 * @param club fachada del modelo, para buscar equipos, competencias y reservas
	 * @return el partido reconstruido
	 */
	private Partido partidoDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Id del partido.
		String id = json.getString("idPartido");
		// LocalDateTime.parse convierte el texto ISO AAAA-MM-DDTHH:MM en fecha con hora.
		LocalDateTime fecha = LocalDateTime.parse(json.getString("fecha"));
		// getBoolean lee si el partido ya tenía resultado registrado.
		boolean cerrado = json.getBoolean("cerrado");
		// Variable del tipo padre; cada caso del switch le asigna una subclase.
		Partido partido;
		// Solo se usa si el partido es de competencia (para acumularle estadísticas).
		Competencia competencia = null;
		// Switch con flechas sobre el texto del tipo: no necesita break, cada caso ejecuta solo su bloque.
		switch (json.getString("tipo")) {
		case "PartidoInterno" -> {
			// Central de equipos para buscar los dos equipos.
			CentralEquipos equipos = club.getEquipos();
			// getEquipo devuelve null si el equipo ya no existe.
			Equipo equipo1 = equipos.getEquipo(json.getString("equipo1"));
			Equipo equipo2 = equipos.getEquipo(json.getString("equipo2"));
			// Ternarios: si un equipo fue borrado, se usa el "equipo anónimo" para no perder el partido.
			PartidoInterno interno = new PartidoInterno(id, equipo1 == null ? equipos.getEquipoAnonimo() : equipo1,
					equipo2 == null ? equipos.getEquipoAnonimo() : equipo2, fecha, json.getString("deporte"), json.getString("categoria"),
					textosDesdeJSON(json.getJSONArray("habilitados1")), textosDesdeJSON(json.getJSONArray("habilitados2")));
			// El marcador solo se restaura si el partido estaba cerrado.
			if (cerrado) {
				interno.registrarMarcador(json.getInt("puntuacion1"), json.getInt("puntuacion2"));
			}
			partido = interno;
		}
		case "PartidoCompetencia" -> {
			// Busca la competencia ya cargada (si no existe, la siguiente línea lanza NullPointerException).
			competencia = club.getCompetencias().getCompetencia(json.getString("competenciaId"));
			// Cast (EquipoPropioCompetencia) / (EquipoAfueraCompetencia): getEquipoParticipante devuelve el tipo padre
			// y se convierte a la subclase concreta; si no coincide, Java lanza ClassCastException.
			PartidoCompetencia partidoCompetencia = new PartidoCompetencia(id, competencia.getIdCompetencia(), fecha,
					json.getString("deporte"), json.getString("categoria"),
					(EquipoPropioCompetencia) competencia.getEquipoParticipante(json.getString("equipoPropio")),
					(EquipoAfueraCompetencia) competencia.getEquipoParticipante(json.getString("equipoAfuera")),
					json.getString("escenario"), textosDesdeJSON(json.getJSONArray("habilitados")), competencia.getEquivalenciaSuspension());
			// El marcador solo se restaura si el partido estaba cerrado.
			if (cerrado) {
				partidoCompetencia.registrarMarcador(json.getInt("puntuacionPropio"), json.getInt("puntuacionAfuera"));
			}
			// La competencia también guarda la lista de sus partidos: se reconstruye la relación.
			competencia.agregarPartido(partidoCompetencia);
			partido = partidoCompetencia;
		}
		// default: cualquier otro tipo se trata como PartidoPractica; la reserva se busca por id (null si era "" o ya no existe).
		default -> partido = new PartidoPractica(id, fecha, json.getString("reservador"),
				club.getReservas().getReserva(json.getString("reserva")), textosDesdeJSON(json.getJSONArray("equipo1")),
				textosDesdeJSON(json.getJSONArray("equipo2")), json.getString("disciplina"));
		}
		// Marca el partido como cerrado si lo estaba.
		if (cerrado) {
			partido.setCerrado();
		}
		// Arreglo con las estadísticas guardadas del partido.
		JSONArray estadisticas = json.getJSONArray("estadisticas");
		for (int i = 0; i < estadisticas.length(); i++) {
			// Reutiliza el método estático de PersistenciaJugadores para crear la subclase de estadística correcta.
			Estadistica estadistica = PersistenciaJugadores.estadisticaDesdeJSON(estadisticas.getJSONObject(i));
			partido.agregarEstadistica(estadistica);
			// Si es un partido de competencia, la estadística también se suma a la competencia.
			if (competencia != null) {
				competencia.acumularEstadistica(estadistica);
			}
		}
		// Arreglo con las amonestaciones guardadas.
		JSONArray amonestaciones = json.getJSONArray("amonestaciones");
		for (int i = 0; i < amonestaciones.length(); i++) {
			// Reconstruye la amonestación i y la registra en el partido bajo el id del jugador.
			Amonestacion amonestacion = amonestacionDesdeJSON(amonestaciones.getJSONObject(i));
			partido.agregarAmonestacion(amonestacion.getIdJugador(), amonestacion);
			// En un partido interno, la amonestación también se registra en el equipo del jugador.
			if (partido instanceof PartidoInterno interno) {
				// Arrays.asList envuelve el arreglo como lista para usar contains: si el jugador estaba habilitado
				// en el equipo 1 se elige ese equipo; si no, el equipo 2 (ternario).
				Equipo equipo = Arrays.asList(interno.getHabilitadosEquipo1()).contains(amonestacion.getIdJugador()) ? interno.getEquipo1()
						: interno.getEquipo2();
				equipo.agregarAmonestacion(amonestacion.getIdJugador(), amonestacion);
			}
		}
		return partido;
	}

	/**
	 * Convierte una amonestación en un objeto JSON.
	 *
	 * @param amonestacion la amonestación a convertir
	 * @return objeto JSON con el tipo, el jugador y, si es de fútbol, las tarjetas
	 */
	private JSONObject amonestacionAJSON(Amonestacion amonestacion) {
		// Datos comunes: subclase real e id del jugador amonestado.
		JSONObject json = new JSONObject().put("tipo", amonestacion.getClass().getSimpleName()).put("idJugador", amonestacion.getIdJugador());
		// Pattern matching: si es de fútbol se guardan las tarjetas amarillas y rojas.
		if (amonestacion instanceof AmonestacionFutbol futbol) {
			json.put("amarillas", futbol.getAmarillas()).put("rojas", futbol.getRojas());
		}
		return json;
	}

	/**
	 * Reconstruye una amonestación a partir de su objeto JSON.
	 * Siempre crea una AmonestacionFutbol (es la única subclase que existe).
	 *
	 * @param json objeto JSON de una amonestación
	 * @return la amonestación reconstruida
	 */
	private Amonestacion amonestacionDesdeJSON(JSONObject json) {
		// optInt lee la clave como entero pero, a diferencia de getInt, devuelve 0 si la clave no existe en vez de lanzar JSONException.
		return new AmonestacionFutbol(json.getString("idJugador"), json.optInt("amarillas"), json.optInt("rojas"));
	}
}

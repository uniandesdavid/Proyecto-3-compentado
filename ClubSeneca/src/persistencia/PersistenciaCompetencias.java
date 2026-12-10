// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Clase padre (abstracta) de las competencias externas.
import competencia.Competencia;
// Competencia ASCUN: tiene fase de grupos y fase de eliminación directa.
import competencia.CompetenciaASCUN;
// Competencia Cerros: solo tabla de puntos.
import competencia.CompetenciaCerros;
// Equipo rival (de otra entidad) dentro de una competencia.
import competencia.EquipoAfueraCompetencia;
// Clase padre de los equipos que participan en una competencia.
import competencia.EquipoCompetencia;
// Equipo del club dentro de una competencia, con su nómina inscrita.
import competencia.EquipoPropioCompetencia;
// Fase de eliminación directa de una competencia ASCUN.
import competencia.FaseEliminacionDirecta;
// Grupo de la fase de grupos de una competencia ASCUN.
import competencia.Grupo;
// Fachada del modelo.
import controladores.CentralClubSeneca;
// Equipo del club.
import equipos.Equipo;
// Excepción raíz del club: crear grupos o inscribir equipos puede lanzar subclases de ella.
import excepciones.ClubSenecaException;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;

/**
 * Guarda y carga las competencias externas (ASCUN y Cerros) en el archivo "competencias.json".
 * <p>
 * Formato de cada competencia:
 * <pre>
 * { "tipo": "CompetenciaASCUN" | "CompetenciaCerros", "idCompetencia": "...", "nombre": "...",
 *   "entidad": "...", "temporada": "...", "deporte": "...", "categoria": "...", "formato": "...",
 *   "cerrado": false, "nominaMinima": 0, "equivalenciaSuspension": 0,
 *   "equipos": [ ...equipos participantes... ],
 *   "grupos": [ { "nombre": "A", "equipos": [...] } ], "restantes": [...], "eliminados": [...]  (solo ASCUN) }
 * </pre>
 * Cada equipo participante guarda su "tipo" (EquipoPropioCompetencia o EquipoAfueraCompetencia)
 * y los datos propios de su subclase.
 * <p>
 * La usa {@link CentralPersistencia}; se carga después de los equipos del club.
 * Concepto de POO: herencia (extiende {@link Persistencia}) y polimorfismo: guarda el
 * nombre de la subclase real para recrear el mismo tipo de objeto al cargar.
 */
public class PersistenciaCompetencias extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "competencias.json";

	/**
	 * Crea la persistencia de competencias indicando su archivo a la clase padre.
	 */
	public PersistenciaCompetencias() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe todas las competencias en "competencias.json".
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen las competencias
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Arreglo JSON vacío donde se acumulan las competencias.
		JSONArray lista = new JSONArray();
		// Recorre cada competencia registrada.
		for (Competencia competencia : club.getCompetencias().getCompetencias()) {
			// Agrega la competencia convertida a JSONObject.
			lista.put(competenciaAJSON(competencia));
		}
		// Escribe { "competencias": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("competencias", lista));
	}

	/**
	 * Lee "competencias.json" y agrega cada competencia reconstruida a la central de competencias.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran las competencias
	 * @throws PersistenciaException si el archivo no se puede leer, le faltan datos o sus datos
	 *                               violan una regla del club al reconstruirse
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Arreglo con las competencias guardadas.
			JSONArray lista = json.getJSONArray("competencias");
			for (int i = 0; i < lista.length(); i++) {
				// Reconstruye la competencia i y la agrega a la central.
				club.getCompetencias().agregarCompetencia(competenciaDesdeJSON(lista.getJSONObject(i), club));
			}
		// JSONException: el archivo está mal formado; ClubSenecaException: al rearmar grupos o equipos se violó una regla
		// (por ejemplo, un grupo duplicado o lleno).
		} catch (JSONException | ClubSenecaException e) {
			// Ambos casos significan que el archivo es inválido.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte una competencia (ASCUN o Cerros) en un objeto JSON.
	 *
	 * @param competencia la competencia a convertir
	 * @return objeto JSON con sus datos, sus equipos y, si es ASCUN, sus fases
	 */
	private JSONObject competenciaAJSON(Competencia competencia) {
		// "tipo" guarda el nombre de la clase real para recrearla al cargar; los demás put guardan los datos comunes.
		JSONObject json = new JSONObject().put("tipo", competencia.getClass().getSimpleName())
				.put("idCompetencia", competencia.getIdCompetencia()).put("nombre", competencia.getNombre())
				.put("entidad", competencia.getEntidad()).put("temporada", competencia.getTemporada())
				.put("deporte", competencia.getDeporte()).put("categoria", competencia.getCategoria()).put("formato", competencia.getFormato())
				.put("cerrado", competencia.getCerrado()).put("nominaMinima", competencia.getNominaMinima())
				.put("equivalenciaSuspension", competencia.getEquivalenciaSuspension());
		// Arreglo con los equipos participantes.
		JSONArray equipos = new JSONArray();
		// Recorre los equipos (propios o de afuera) como su tipo padre EquipoCompetencia.
		for (EquipoCompetencia equipo : competencia.getEquiposParticipantes()) {
			equipos.put(equipoCompetenciaAJSON(equipo));
		}
		json.put("equipos", equipos);
		// Pattern matching: si es ASCUN, "ascun" queda con ese tipo y se pueden usar sus fases.
		if (competencia instanceof CompetenciaASCUN ascun) {
			// Arreglo con los grupos de la fase de grupos.
			JSONArray grupos = new JSONArray();
			for (Grupo grupo : ascun.getFaseGrupos().getGrupos()) {
				// Cada grupo se guarda como { "nombre": ..., "equipos": [ids] }.
				grupos.put(new JSONObject().put("nombre", grupo.getNombre()).put("equipos", textosAJSON(grupo.getEquipos())));
			}
			// Se guardan los grupos y el estado de la eliminación directa: equipos que siguen y eliminados.
			json.put("grupos", grupos).put("restantes", textosAJSON(ascun.getFaseEliminacion().getEquiposRestantes()))
					.put("eliminados", textosAJSON(ascun.getFaseEliminacion().getEquiposEliminados()));
		}
		return json;
	}

	/**
	 * Reconstruye una competencia a partir de su objeto JSON, con sus equipos, grupos y fase de eliminación.
	 *
	 * @param json objeto JSON de una competencia
	 * @param club fachada del modelo, para buscar los equipos del club
	 * @return la competencia reconstruida
	 * @throws ClubSenecaException si al rearmar grupos o inscribir equipos se incumple alguna regla
	 */
	private Competencia competenciaDesdeJSON(JSONObject json, CentralClubSeneca club) throws ClubSenecaException {
		// Id de la competencia.
		String id = json.getString("idCompetencia");
		// Ternario: según el "tipo" guardado se crea una CompetenciaASCUN o una CompetenciaCerros,
		// ambas con los mismos datos; se guardan en una variable del tipo padre (polimorfismo).
		Competencia competencia = json.getString("tipo").equals("CompetenciaASCUN")
				? new CompetenciaASCUN(id, json.getString("nombre"), json.getString("entidad"), json.getString("temporada"),
						json.getString("deporte"), json.getString("categoria"), json.getString("formato"), json.getInt("nominaMinima"),
						json.getInt("equivalenciaSuspension"))
				: new CompetenciaCerros(id, json.getString("nombre"), json.getString("entidad"), json.getString("temporada"),
						json.getString("deporte"), json.getString("categoria"), json.getString("formato"), json.getInt("nominaMinima"),
						json.getInt("equivalenciaSuspension"));
		// Arreglo con los equipos participantes.
		JSONArray equipos = json.getJSONArray("equipos");
		for (int i = 0; i < equipos.length(); i++) {
			// Reconstruye cada equipo participante y lo agrega a la competencia.
			competencia.agregarEquipoParticipante(equipoCompetenciaDesdeJSON(equipos.getJSONObject(i), club));
		}
		// Solo las competencias ASCUN tienen fases que restaurar.
		if (competencia instanceof CompetenciaASCUN ascun) {
			// Arreglo con los grupos guardados.
			JSONArray grupos = json.getJSONArray("grupos");
			for (int i = 0; i < grupos.length(); i++) {
				// Objeto del grupo i.
				JSONObject grupo = grupos.getJSONObject(i);
				// Crea el grupo vacío con su nombre (puede lanzar ElementoDuplicadoException).
				ascun.crearGrupo(grupo.getString("nombre"));
				// Vuelve a inscribir cada equipo del grupo.
				for (String equipoId : textosDesdeJSON(grupo.getJSONArray("equipos"))) {
					ascun.inscribirEquipoAGrupo(grupo.getString("nombre"), equipoId);
				}
			}
			// Fase de eliminación directa de la competencia recién creada (vacía).
			FaseEliminacionDirecta eliminacion = ascun.getFaseEliminacion();
			// Ids de los equipos que ya habían sido eliminados.
			String[] eliminados = textosDesdeJSON(json.getJSONArray("eliminados"));
			// Para reproducir el estado se agregan primero los eliminados y los que siguen en carrera...
			eliminacion.agregarEquipos(eliminados);
			eliminacion.agregarEquipos(textosDesdeJSON(json.getJSONArray("restantes")));
			// ...y después se vuelve a eliminar a los que estaban eliminados.
			for (String eliminado : eliminados) {
				eliminacion.eliminarEquipo(eliminado);
			}
		}
		// getBoolean lee la clave "cerrado"; si la competencia estaba cerrada se vuelve a cerrar al final,
		// cuando ya tiene todos sus equipos y fases restaurados.
		if (json.getBoolean("cerrado")) {
			competencia.setCerrado();
		}
		return competencia;
	}

	/**
	 * Convierte un equipo participante (propio o de afuera) en un objeto JSON.
	 *
	 * @param equipoCompetencia el equipo participante a convertir
	 * @return objeto JSON con sus puntos, su nombre, su tipo y los datos de su subclase
	 */
	private JSONObject equipoCompetenciaAJSON(EquipoCompetencia equipoCompetencia) {
		// Datos comunes a ambos tipos: puntos acumulados y nombre.
		JSONObject json = new JSONObject().put("puntos", equipoCompetencia.getPuntos()).put("nombre", equipoCompetencia.getNombre());
		// Si es un equipo del club, "propio" queda con ese tipo (pattern matching).
		if (equipoCompetencia instanceof EquipoPropioCompetencia propio) {
			// Equipo del club al que representa.
			Equipo equipo = propio.getEquipo();
			// Se guardan su id, deporte, categoría y los jugadores inscritos en la nómina de la competencia.
			json.put("tipo", "EquipoPropioCompetencia").put("equipoId", propio.getEquipoId()).put("deporte", equipo.getDeporte())
					.put("categoria", equipo.getCategoria()).put("inscritos", textosAJSON(propio.getJugadoresInscritos()));
		// Si es un equipo de otra entidad, se guardan sus estadísticas resumidas.
		} else if (equipoCompetencia instanceof EquipoAfueraCompetencia afuera) {
			// JSON no admite valores null de Java con put: si no hay jugador con más puntos se guarda "" (ternario).
			json.put("tipo", "EquipoAfueraCompetencia")
					.put("jugadorMasPuntos", afuera.getJugadorMasPuntos() == null ? "" : afuera.getJugadorMasPuntos())
					.put("puntosJugadorMasPuntos", afuera.getPuntosJugadorMasPuntos()).put("numHabilitados", afuera.getNumHabilitados())
					.put("numInscritos", afuera.getNumInscritos());
		}
		return json;
	}

	/**
	 * Reconstruye un equipo participante a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de un equipo participante
	 * @param club fachada del modelo, para buscar el equipo del club
	 * @return el equipo participante reconstruido, con sus puntos
	 */
	private EquipoCompetencia equipoCompetenciaDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Variable del tipo padre; se le asigna la subclase que corresponda.
		EquipoCompetencia equipoCompetencia;
		// Según el "tipo" guardado se crea un equipo propio o uno de afuera.
		if (json.getString("tipo").equals("EquipoPropioCompetencia")) {
			// Busca el equipo del club ya cargado.
			Equipo equipo = club.getEquipos().getEquipo(json.getString("equipoId"));
			// Si el equipo fue borrado del club, se crea uno con los datos guardados y cupo 0, para no perder la historia.
			if (equipo == null) {
				equipo = new Equipo(json.getString("equipoId"), json.getString("nombre"), json.getString("deporte"),
						json.getString("categoria"), 0);
			}
			// Crea el equipo participante con su nómina inscrita.
			equipoCompetencia = new EquipoPropioCompetencia(equipo, textosDesdeJSON(json.getJSONArray("inscritos")));
		} else {
			// Equipo de otra entidad: solo se conoce su nombre y estadísticas.
			EquipoAfueraCompetencia afuera = new EquipoAfueraCompetencia(json.getString("nombre"));
			// Jugador con más puntos ("" significa que no había ninguno).
			String jugador = json.getString("jugadorMasPuntos");
			// Ternario: el texto vacío se vuelve a convertir en null.
			afuera.setJugadorMasPuntos(jugador.isEmpty() ? null : jugador);
			// getInt lee cada estadística entera y se asigna con su setter.
			afuera.setPuntosJugadorMasPuntos(json.getInt("puntosJugadorMasPuntos"));
			afuera.setNumHabilitados(json.getInt("numHabilitados"));
			afuera.setNumInscritos(json.getInt("numInscritos"));
			// Asigna la subclase a la variable del tipo padre.
			equipoCompetencia = afuera;
		}
		// El equipo empieza con 0 puntos: se le suman los puntos guardados.
		equipoCompetencia.sumarPuntos(json.getInt("puntos"));
		return equipoCompetencia;
	}
}

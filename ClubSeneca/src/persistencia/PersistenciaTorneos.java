// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Fecha con hora (para los partidos de torneo).
import java.time.LocalDateTime;
// ArrayList: lista de tamaño variable.
import java.util.ArrayList;
// HashSet: conjunto sin elementos repetidos y sin orden.
import java.util.HashSet;
// LinkedHashMap: diccionario que recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// List: interfaz general de listas.
import java.util.List;
// Set: interfaz general de conjuntos.
import java.util.Set;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Fachada del modelo.
import controladores.CentralClubSeneca;
// Equipo del club (para los participantes de tipo equipo).
import equipos.Equipo;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Partido jugado dentro de un torneo.
import partidos.PartidoTorneo;
// Premio en forma de bono de descuento (torneos recreativos).
import premios.BonoDescuento;
// Clase padre de los premios.
import premios.Premio;
// Premio en dinero (torneos competitivos).
import premios.PremioEfectivo;
// Central del modelo que administra torneos y bonos.
import torneos.CentralTorneos;
// Participante de torneo formado por un equipo del club.
import torneos.EquipoTorneo;
// Inscripción de un participante en un torneo.
import torneos.InscripcionTorneo;
// Participante de torneo formado por dos personas (dobles).
import torneos.ParejaTorneo;
// Participante de torneo formado por una sola persona.
import torneos.ParticipanteIndividual;
// Clase padre de los participantes de torneo.
import torneos.ParticipanteTorneo;
// Clase padre de los torneos internos.
import torneos.Torneo;
// Torneo con tarifa de inscripción y premios en efectivo.
import torneos.TorneoCompetitivo;
// Torneo sin tarifa que entrega bonos de descuento.
import torneos.TorneoRecreativo;

/**
 * Guarda y carga los torneos internos del club en el archivo "torneos.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "contador": 0,
 *   "torneos": [ { "tipo": "competitivo" | "recreativo", "idTorneo": "...", ...datos del torneo...,
 *                  "participantes": [...], "inscripciones": [...], "partidos": [...],
 *                  "posiciones": ["idParticipante", ...], "premios": [...] } ] }
 * </pre>
 * Los participantes se guardan una sola vez por torneo (en "participantes") y las inscripciones,
 * partidos y posiciones solo apuntan a ellos por su id. Así, al cargar, todos comparten el mismo
 * objeto participante, igual que en memoria.
 * <p>
 * La usa {@link CentralPersistencia}; es la última en cargarse porque depende de los equipos del club.
 * Concepto de POO: herencia (extiende {@link Persistencia}), polimorfismo y pattern matching
 * sobre las jerarquías de Torneo, ParticipanteTorneo y Premio.
 */
public class PersistenciaTorneos extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "torneos.json";

	// Bonos que están "en cuenta" (registrados en CentralTorneos y usables por su dueño); se llena al guardar
	// para que premioAJSON sepa qué bonos marcar con "enCuenta": true.
	private Set<BonoDescuento> bonosEnCuenta = new HashSet<>();
	// Participantes del torneo que se está cargando, por id; lo usan inscripcionDesdeJSON y partidoDesdeJSON.
	private LinkedHashMap<String, ParticipanteTorneo> participantesCargados = new LinkedHashMap<>();

	/**
	 * Crea la persistencia de torneos indicando su archivo a la clase padre.
	 */
	public PersistenciaTorneos() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe en "torneos.json" el contador de ids y todos los torneos con sus participantes,
	 * inscripciones, partidos, posiciones y premios.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los torneos
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Central de torneos del club.
		CentralTorneos central = club.getTorneos();
		// Copia los bonos registrados a un HashSet, para consultar rápido con contains si un bono está en cuenta.
		bonosEnCuenta = new HashSet<>(central.getBonos());
		// Arreglo JSON con todos los torneos.
		JSONArray lista = new JSONArray();
		for (Torneo torneo : central.getTorneos()) {
			lista.put(torneoAJSON(torneo));
		}
		// Se guarda también el contador con el que la central genera ids nuevos, para no repetirlos al reabrir.
		escribirJSON(ruta, new JSONObject().put("contador", central.getContador()).put("torneos", lista));
	}

	/**
	 * Lee "torneos.json" y restaura los torneos, sus premios, los bonos en cuenta y el contador de ids.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los torneos
	 * @throws PersistenciaException si el archivo no se puede leer o sus datos son inválidos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		// Central donde se registran los torneos.
		CentralTorneos central = club.getTorneos();
		try {
			// Arreglo con los torneos guardados.
			JSONArray lista = json.getJSONArray("torneos");
			for (int i = 0; i < lista.length(); i++) {
				// Objeto JSON del torneo i.
				JSONObject jsonTorneo = lista.getJSONObject(i);
				// Reconstruye el torneo (con participantes, inscripciones, partidos y posiciones) y lo agrega.
				Torneo torneo = torneoDesdeJSON(jsonTorneo, club);
				central.agregarTorneo(torneo);
				// Arreglo con los premios del torneo.
				JSONArray premios = jsonTorneo.getJSONArray("premios");
				for (int k = 0; k < premios.length(); k++) {
					// Objeto del premio k.
					JSONObject jsonPremio = premios.getJSONObject(k);
					// Reconstruye el premio (efectivo o bono) y lo agrega al torneo.
					Premio premio = premioDesdeJSON(jsonPremio);
					torneo.agregarPremio(premio);
					// Pattern matching con &&: si es un bono y estaba "en cuenta" se vuelve a registrar en la central.
					// optBoolean(clave, false) devuelve false si la clave no existe.
					if (premio instanceof BonoDescuento bono && jsonPremio.optBoolean("enCuenta", false)) {
						central.agregarBono(bono);
					}
				}
			}
			// Restaura el contador de ids al final, para que los torneos nuevos no repitan ids ya usados.
			central.setContador(json.getInt("contador"));
		// JSONException: falta una clave; IllegalArgumentException: un participante o equipo referenciado no existe
		// (la lanzan inscripcionDesdeJSON y participanteDesdeJSON) o un estado guardado no es válido.
		} catch (JSONException | IllegalArgumentException e) {
			// Ambos casos significan que el archivo es inválido.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un torneo en un objeto JSON, incluyendo todos sus participantes una sola vez.
	 *
	 * @param torneo el torneo a convertir
	 * @return objeto JSON con los datos del torneo, sus participantes, inscripciones, partidos, posiciones y premios
	 */
	private JSONObject torneoAJSON(Torneo torneo) {
		// Datos comunes a todo torneo.
		JSONObject json = new JSONObject().put("idTorneo", torneo.getIdTorneo()).put("nombre", torneo.getNombre())
				.put("deporte", torneo.getDeporte()).put("tipoParticipante", torneo.getTipoParticipante())
				.put("modalidad", torneo.getModalidad()).put("categoria", torneo.getCategoria()).put("nivel", torneo.getNivel())
				.put("cupos", torneo.getCupos()).put("cuposPreferenciales", torneo.getCuposPreferenciales())
				.put("fecha", fechaAJSON(torneo.getFecha())).put("estado", torneo.getEstado());
		// Pattern matching: el competitivo guarda tarifa y lo recaudado.
		if (torneo instanceof TorneoCompetitivo competitivo) {
			json.put("tipo", "competitivo").put("tarifa", competitivo.getTarifa()).put("recaudo", competitivo.getRecaudo());
		// El recreativo guarda el porcentaje de los bonos que entrega.
		} else if (torneo instanceof TorneoRecreativo recreativo) {
			json.put("tipo", "recreativo").put("porcentajeBono", recreativo.getPorcentajeBono());
		}
		// "union" junta a todos los participantes que aparecen en inscripciones, partidos y posiciones, sin repetir.
		// LinkedHashMap conserva el orden de aparición.
		LinkedHashMap<String, ParticipanteTorneo> union = new LinkedHashMap<>();
		// Arreglo con las inscripciones.
		JSONArray inscripciones = new JSONArray();
		for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
			// putIfAbsent solo agrega la pareja si la clave aún no está en el mapa (evita duplicados).
			union.putIfAbsent(inscripcion.getParticipante().getIdParticipante(), inscripcion.getParticipante());
			inscripciones.put(inscripcionAJSON(inscripcion));
		}
		// Arreglo con los partidos; sus dos participantes también se suman a la unión.
		JSONArray partidos = new JSONArray();
		for (PartidoTorneo partido : torneo.getPartidos()) {
			union.putIfAbsent(partido.getParticipante1().getIdParticipante(), partido.getParticipante1());
			union.putIfAbsent(partido.getParticipante2().getIdParticipante(), partido.getParticipante2());
			partidos.put(partidoAJSON(partido));
		}
		// Arreglo con las posiciones finales: se guardan solo los ids, en orden (1.º, 2.º, ...).
		JSONArray posiciones = new JSONArray();
		for (ParticipanteTorneo participante : torneo.getPosiciones()) {
			union.putIfAbsent(participante.getIdParticipante(), participante);
			posiciones.put(participante.getIdParticipante());
		}
		// Ahora sí se guarda cada participante distinto una sola vez; values() devuelve los valores del mapa.
		JSONArray participantes = new JSONArray();
		for (ParticipanteTorneo participante : union.values()) {
			participantes.put(participanteAJSON(participante));
		}
		// Arreglo con los premios entregados.
		JSONArray premios = new JSONArray();
		for (Premio premio : torneo.getPremios()) {
			premios.put(premioAJSON(premio));
		}
		// Agrega todos los arreglos y devuelve el objeto completo.
		return json.put("participantes", participantes).put("inscripciones", inscripciones).put("partidos", partidos)
				.put("posiciones", posiciones).put("premios", premios);
	}

	/**
	 * Reconstruye un torneo a partir de su objeto JSON (sin los premios, que se cargan en {@link #cargar}).
	 *
	 * @param json objeto JSON de un torneo
	 * @param club fachada del modelo, para buscar los equipos del club
	 * @return el torneo reconstruido, con su estado restaurado
	 */
	private Torneo torneoDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Id del torneo.
		String id = json.getString("idTorneo");
		// Variable del tipo padre; se le asigna la subclase que corresponda.
		Torneo torneo;
		// Según el "tipo" se crea un TorneoCompetitivo (con tarifa) o un TorneoRecreativo (con porcentaje de bono).
		if (json.getString("tipo").equals("competitivo")) {
			TorneoCompetitivo competitivo = new TorneoCompetitivo(id, json.getString("nombre"), json.getString("deporte"),
					json.getString("tipoParticipante"), json.getString("modalidad"), json.getString("categoria"),
					json.getString("nivel"), json.getInt("cupos"), json.getInt("cuposPreferenciales"),
					fechaDesdeJSON(json.getString("fecha")), json.getFloat("tarifa"));
			// Restaura el dinero recaudado por inscripciones.
			competitivo.restaurarRecaudo(json.getFloat("recaudo"));
			torneo = competitivo;
		} else {
			torneo = new TorneoRecreativo(id, json.getString("nombre"), json.getString("deporte"), json.getString("tipoParticipante"),
					json.getString("modalidad"), json.getString("categoria"), json.getString("nivel"), json.getInt("cupos"),
					json.getInt("cuposPreferenciales"), fechaDesdeJSON(json.getString("fecha")), json.getFloat("porcentajeBono"));
		}
		// Mapa nuevo para los participantes de este torneo (no se mezclan con los del torneo anterior).
		participantesCargados = new LinkedHashMap<>();
		// Primero se crean todos los participantes, para que inscripciones, partidos y posiciones los encuentren por id.
		JSONArray participantes = json.getJSONArray("participantes");
		for (int i = 0; i < participantes.length(); i++) {
			ParticipanteTorneo participante = participanteDesdeJSON(participantes.getJSONObject(i), club);
			participantesCargados.put(participante.getIdParticipante(), participante);
		}
		// Restaura las inscripciones.
		JSONArray inscripciones = json.getJSONArray("inscripciones");
		for (int i = 0; i < inscripciones.length(); i++) {
			torneo.agregarInscripcion(inscripcionDesdeJSON(inscripciones.getJSONObject(i), torneo));
		}
		// Restaura los partidos ya jugados.
		JSONArray partidos = json.getJSONArray("partidos");
		for (int i = 0; i < partidos.length(); i++) {
			torneo.agregarPartidoCargado(partidoDesdeJSON(partidos.getJSONObject(i), torneo));
		}
		// Reconstruye la tabla de posiciones buscando cada id en el mapa de participantes.
		List<ParticipanteTorneo> posiciones = new ArrayList<>();
		for (String idParticipante : textosDesdeJSON(json.getJSONArray("posiciones"))) {
			posiciones.add(participantesCargados.get(idParticipante));
		}
		torneo.setPosiciones(posiciones);
		// El estado se restaura al final, cuando el torneo ya tiene todos sus datos.
		torneo.restaurarEstado(json.getString("estado"));
		return torneo;
	}

	/**
	 * Convierte una inscripción en un objeto JSON.
	 *
	 * @param inscripcion la inscripción a convertir
	 * @return objeto JSON con su id, el id del participante, el tipo de cupo, la tarifa pagada y la fecha
	 */
	private JSONObject inscripcionAJSON(InscripcionTorneo inscripcion) {
		// El participante se guarda solo por su id (sus datos están en "participantes").
		return new JSONObject().put("idInscripcion", inscripcion.getIdInscripcion())
				.put("idParticipante", inscripcion.getParticipante().getIdParticipante()).put("tipoCupo", inscripcion.getTipoCupo())
				.put("tarifaPagada", inscripcion.getTarifaPagada()).put("fecha", fechaAJSON(inscripcion.getFecha()));
	}

	/**
	 * Reconstruye una inscripción a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de una inscripción
	 * @param torneo torneo al que pertenece (solo para el mensaje de error)
	 * @return la inscripción reconstruida
	 * @throws IllegalArgumentException si el participante de la inscripción no está entre los participantes guardados
	 */
	private InscripcionTorneo inscripcionDesdeJSON(JSONObject json, Torneo torneo) {
		// Busca el participante ya reconstruido por su id.
		ParticipanteTorneo participante = participantesCargados.get(json.getString("idParticipante"));
		// Si no está, el archivo es incoherente: se lanza una excepción unchecked que cargar() convierte en PersistenciaException.
		if (participante == null) {
			throw new IllegalArgumentException("participante " + json.getString("idParticipante") + " sin datos en " + torneo.getIdTorneo());
		}
		// Crea la inscripción con todos sus datos.
		return new InscripcionTorneo(json.getString("idInscripcion"), participante, json.getString("tipoCupo"),
				json.getFloat("tarifaPagada"), fechaDesdeJSON(json.getString("fecha")));
	}

	/**
	 * Convierte un participante de torneo (individual, pareja o equipo) en un objeto JSON.
	 *
	 * @param participante el participante a convertir
	 * @return objeto JSON con su id, su clase y sus datos propios
	 */
	private JSONObject participanteAJSON(ParticipanteTorneo participante) {
		// Dato común: el id del participante.
		JSONObject json = new JSONObject().put("idParticipante", participante.getIdParticipante());
		// Pattern matching: participante individual (username, nivel y si es empleado).
		if (participante instanceof ParticipanteIndividual individual) {
			json.put("clase", "ParticipanteIndividual").put("username", individual.getUsername()).put("nivel", individual.getNivel())
					.put("esEmpleado", individual.getEsEmpleado());
		// Pareja de dobles: los dos usernames y el nivel.
		} else if (participante instanceof ParejaTorneo pareja) {
			// getUsernames devuelve un arreglo de 2 posiciones.
			String[] usernames = pareja.getUsernames();
			json.put("clase", "ParejaTorneo").put("username1", usernames[0]).put("username2", usernames[1]).put("nivel", pareja.getNivel());
		// Equipo: id del equipo del club y usernames de los integrantes.
		} else if (participante instanceof EquipoTorneo equipo) {
			json.put("clase", "EquipoTorneo").put("idEquipoClub", equipo.getEquipoClub().getIdEquipo())
					.put("integrantes", textosAJSON(equipo.getUsernames()));
		}
		return json;
	}

	/**
	 * Reconstruye un participante de torneo a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de un participante
	 * @param club fachada del modelo, para buscar el equipo del club
	 * @return el participante reconstruido
	 * @throws IllegalArgumentException si es un equipo y su equipo del club ya no existe
	 */
	private ParticipanteTorneo participanteDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Id del participante.
		String id = json.getString("idParticipante");
		// Switch clásico (con dos puntos): cada caso termina en return, así que no hace falta break.
		switch (json.getString("clase")) {
		case "ParticipanteIndividual":
			return new ParticipanteIndividual(id, json.getString("username"), json.getString("nivel"), json.getBoolean("esEmpleado"));
		case "ParejaTorneo":
			return new ParejaTorneo(id, json.getString("username1"), json.getString("username2"), json.getString("nivel"));
		// default: se trata como EquipoTorneo.
		default:
			// Busca el equipo del club por su id.
			Equipo equipoClub = club.getEquipos().getEquipo(json.getString("idEquipoClub"));
			// Sin equipo no se puede crear el participante: excepción unchecked que cargar() convierte en PersistenciaException.
			if (equipoClub == null) {
				throw new IllegalArgumentException("no existe el equipo " + json.getString("idEquipoClub"));
			}
			// Crea el participante y le agrega cada integrante por su username.
			EquipoTorneo equipo = new EquipoTorneo(id, equipoClub);
			for (String username : textosDesdeJSON(json.getJSONArray("integrantes"))) {
				equipo.agregarIntegrante(username);
			}
			return equipo;
		}
	}

	/**
	 * Convierte un partido de torneo en un objeto JSON.
	 *
	 * @param partido el partido a convertir
	 * @return objeto JSON con su id, los ids de los participantes, la fecha y el marcador
	 */
	private JSONObject partidoAJSON(PartidoTorneo partido) {
		// Los participantes se guardan por id; la fecha (LocalDateTime) con su toString ISO.
		return new JSONObject().put("idPartido", partido.getIdPartido())
				.put("idParticipante1", partido.getParticipante1().getIdParticipante())
				.put("idParticipante2", partido.getParticipante2().getIdParticipante()).put("fecha", partido.getFecha().toString())
				.put("marcador1", partido.getMarcador1()).put("marcador2", partido.getMarcador2());
	}

	/**
	 * Reconstruye un partido de torneo a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de un partido
	 * @param torneo torneo al que pertenece (aporta id, deporte y categoría/nivel)
	 * @return el partido reconstruido, con su marcador registrado
	 */
	private PartidoTorneo partidoDesdeJSON(JSONObject json, Torneo torneo) {
		// Busca los dos participantes ya reconstruidos.
		ParticipanteTorneo participante1 = participantesCargados.get(json.getString("idParticipante1"));
		ParticipanteTorneo participante2 = participantesCargados.get(json.getString("idParticipante2"));
		// Ternario: en torneos de equipos el partido usa la categoría; en individuales, el nivel.
		// equalsIgnoreCase compara textos sin importar mayúsculas.
		String categoria = torneo.getTipoParticipante().equalsIgnoreCase("equipo") ? torneo.getCategoria() : torneo.getNivel();
		// LocalDateTime.parse convierte la fecha guardada en fecha con hora.
		PartidoTorneo partido = new PartidoTorneo(json.getString("idPartido"), torneo.getIdTorneo(), participante1, participante2,
				LocalDateTime.parse(json.getString("fecha")), torneo.getDeporte(), categoria);
		// Restaura el marcador (en PartidoTorneo esto también cierra el partido).
		partido.registrarMarcador(json.getInt("marcador1"), json.getInt("marcador2"));
		return partido;
	}

	/**
	 * Convierte un premio (en efectivo o bono) en un objeto JSON.
	 *
	 * @param premio el premio a convertir
	 * @return objeto JSON con los datos comunes y los de su subclase
	 */
	private JSONObject premioAJSON(Premio premio) {
		// Datos comunes: id, torneo de origen, posición obtenida, beneficiario y fecha.
		JSONObject json = new JSONObject().put("idPremio", premio.getIdPremio()).put("idTorneoOrigen", premio.getTorneoOrigen())
				.put("posicion", premio.getPosicion()).put("beneficiario", premio.getBeneficiario())
				.put("fecha", fechaAJSON(premio.getFecha()));
		// Pattern matching: premio en efectivo guarda su valor.
		if (premio instanceof PremioEfectivo efectivo) {
			json.put("clase", "PremioEfectivo").put("valor", efectivo.getValor());
		// Bono: porcentaje, estado (disponible/usado) y si está registrado en la central (contains en el conjunto).
		} else if (premio instanceof BonoDescuento bono) {
			json.put("clase", "BonoDescuento").put("porcentaje", bono.getPorcentaje()).put("estado", bono.getEstado())
					.put("enCuenta", bonosEnCuenta.contains(bono));
		}
		return json;
	}

	/**
	 * Reconstruye un premio a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de un premio
	 * @return un PremioEfectivo o un BonoDescuento, según la clase guardada
	 */
	private Premio premioDesdeJSON(JSONObject json) {
		// Id del premio.
		String idPremio = json.getString("idPremio");
		// optString con valor por defecto: si falta "idTorneoOrigen" (archivos viejos) se deduce del id del premio,
		// tomando el texto antes del último guion. lastIndexOf('-') da -1 si no hay guion; Math.max evita un índice negativo.
		String origen = json.optString("idTorneoOrigen", idPremio.substring(0, Math.max(0, idPremio.lastIndexOf('-'))));
		// Premio en efectivo: se crea con su valor y se devuelve.
		if (json.getString("clase").equals("PremioEfectivo")) {
			return new PremioEfectivo(idPremio, origen, json.getInt("posicion"), json.getString("beneficiario"),
					fechaDesdeJSON(json.getString("fecha")), json.getFloat("valor"));
		}
		// Si no, es un bono de descuento.
		BonoDescuento bono = new BonoDescuento(idPremio, origen, json.getInt("posicion"), json.getString("beneficiario"),
				fechaDesdeJSON(json.getString("fecha")), json.getFloat("porcentaje"));
		// Restaura si el bono estaba disponible o ya usado.
		bono.restaurarEstado(json.getString("estado"));
		return bono;
	}
}

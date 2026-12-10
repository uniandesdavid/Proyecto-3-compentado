// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// Fecha sin hora (año, mes, día).
import java.time.LocalDate;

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
// Bebida comprada en la cafetería y aún no consumida por el usuario.
import tiendas.Bebida;
// Usuario administrador del club.
import usuarios.Administrador;
// Central del modelo que administra los usuarios y las solicitudes de cambio de turno.
import usuarios.CentralUsuarios;
// Clase padre de los empleados (entrenadores y fisioterapeutas).
import usuarios.Empleado;
// Empleado que dirige sesiones de entrenamiento.
import usuarios.Entrenador;
// Estudiante que usa el club sin ser socio.
import usuarios.EstudianteNoSocio;
// Empleado fisioterapeuta.
import usuarios.Fisioterapeuta;
// Persona externa a la universidad que usa el club.
import usuarios.PersonaExterna;
// Socio del club (puede jugar en equipos y acumula puntos).
import usuarios.Socio;
// Solicitud de un empleado para cambiar su turno.
import usuarios.SolicitudCambioTurno;
// Clase padre (abstracta) de todos los usuarios.
import usuarios.Usuario;

/**
 * Guarda y carga los usuarios del club y las solicitudes de cambio de turno en el archivo "usuarios.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "usuarios": [ { "tipo": "Socio" | "Entrenador" | "Fisioterapeuta" | "EstudianteNoSocio" | "PersonaExterna" | "Administrador",
 *                   "username": "...", "password": "...", "bebidasSinConsumir": [...], ...datos del tipo... } ],
 *   "solicitudes": [ { "idSolicitud": "...", "empleado": "username", "fecha": "AAAA-MM-DD" | null,
 *                      "turno": [true, ...], "estado": "..." } ] }
 * </pre>
 * Es la primera persistencia que se carga, porque casi todas las demás buscan usuarios por su username.
 * <p>
 * La usa {@link CentralPersistencia}. Concepto de POO: herencia (extiende {@link Persistencia}),
 * polimorfismo con {@code getTipo()} (método abstracto de Usuario), pattern matching con
 * instanceof y switch con flechas para crear la subclase correcta de Usuario.
 */
public class PersistenciaUsuarios extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "usuarios.json";

	/**
	 * Crea la persistencia de usuarios indicando su archivo a la clase padre.
	 */
	public PersistenciaUsuarios() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe en "usuarios.json" todos los usuarios y todas las solicitudes de cambio de turno.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen los usuarios
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Central de usuarios del club.
		CentralUsuarios usuarios = club.getUsuarios();
		// Arreglo JSON con todos los usuarios.
		JSONArray listaUsuarios = new JSONArray();
		for (Usuario usuario : usuarios.getUsuarios()) {
			listaUsuarios.put(usuarioAJSON(usuario));
		}
		// Arreglo JSON con las solicitudes de cambio de turno.
		JSONArray solicitudes = new JSONArray();
		for (SolicitudCambioTurno solicitud : usuarios.getSolicitudes()) {
			solicitudes.put(solicitudAJSON(solicitud));
		}
		// Escribe { "usuarios": [...], "solicitudes": [...] } en el disco.
		escribirJSON(ruta, new JSONObject().put("usuarios", listaUsuarios).put("solicitudes", solicitudes));
	}

	/**
	 * Lee "usuarios.json" y registra los usuarios y después las solicitudes (que apuntan a empleados ya cargados).
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se registran los usuarios
	 * @throws PersistenciaException si el archivo no se puede leer o sus datos son inválidos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Central donde se registran los usuarios.
			CentralUsuarios usuarios = club.getUsuarios();
			// Arreglo con los usuarios guardados.
			JSONArray listaUsuarios = json.getJSONArray("usuarios");
			for (int i = 0; i < listaUsuarios.length(); i++) {
				// Reconstruye el usuario i (de su subclase real) y lo agrega.
				usuarios.agregarUsuario(usuarioDesdeJSON(listaUsuarios.getJSONObject(i), club));
			}
			// Arreglo con las solicitudes de cambio de turno.
			JSONArray solicitudes = json.getJSONArray("solicitudes");
			for (int i = 0; i < solicitudes.length(); i++) {
				// Reconstruye la solicitud i y la agrega.
				usuarios.agregarSolicitud(solicitudDesdeJSON(solicitudes.getJSONObject(i), club));
			}
		// JSONException: falta una clave; ClassCastException: una solicitud apunta a un usuario que no es Empleado;
		// NullPointerException: un dato referenciado no existe.
		} catch (JSONException | ClassCastException | NullPointerException e) {
			// Todos estos casos significan que el archivo es inválido.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte un usuario de cualquier tipo en un objeto JSON.
	 *
	 * @param usuario el usuario a convertir
	 * @return objeto JSON con los datos comunes, las bebidas sin consumir y los datos de su subclase
	 */
	private JSONObject usuarioAJSON(Usuario usuario) {
		// getTipo() es polimórfico: cada subclase devuelve su propio nombre de tipo. La contraseña se guarda tal cual.
		JSONObject json = new JSONObject().put("tipo", usuario.getTipo()).put("username", usuario.getUsername())
				.put("password", usuario.getPassword());
		// Arreglo con las bebidas compradas que el usuario aún no ha consumido.
		JSONArray bebidas = new JSONArray();
		for (Bebida bebida : usuario.getBebidasSinConsumir()) {
			// Cada bebida se guarda completa (nombre, precio y si es caliente) como objeto anidado.
			bebidas.put(new JSONObject().put("nombre", bebida.getNombre()).put("precio", bebida.getPrecio())
					.put("esCaliente", bebida.getEsCaliente()));
		}
		json.put("bebidasSinConsumir", bebidas);
		// Pattern matching: estudiantes no socios y personas externas solo agregan su nombre.
		if (usuario instanceof EstudianteNoSocio estudiante) {
			json.put("nombre", estudiante.getNombre());
		} else if (usuario instanceof PersonaExterna externa) {
			json.put("nombre", externa.getNombre());
		}
		// Socio: nombre, edad, código de descuento recibido ("" si no tiene), puntos y los jugadores que es.
		if (usuario instanceof Socio socio) {
			json.put("nombre", socio.getNombre()).put("edad", socio.getEdad())
					.put("codigoDescuentoDado", socio.getCodigoDescuentoDado() == null ? "" : socio.getCodigoDescuentoDado())
					.put("puntosFidelidad", socio.getPuntosFidelidad()).put("jugandoComo", textosAJSON(socio.getJugandoComo()));
		// Empleado (entrenador o fisioterapeuta): código para la tienda, turno general, puntos y socios a los que dio código.
		} else if (usuario instanceof Empleado empleado) {

			json.put("codigoDescuentoTienda",
					empleado.getCodigoDescuentoTienda())
				.put("turno", horasAJSON(empleado.getTurno()))
				.put("puntosFidelidad", empleado.getPuntosFidelidad())
				.put("sociosConCodigo",
					textosAJSON(empleado.getSociosConCodigo()));

			// Arreglo con los turnos especiales asignados a fechas concretas.
			JSONArray turnosPorFecha = new JSONArray();

			// keySet devuelve las fechas que tienen un turno especial.
			for (LocalDate fecha
					: empleado.getTurnosPorFecha().keySet()) {

				// Cada turno especial se guarda como { "fecha": "AAAA-MM-DD", "turno": [horas] }.
				turnosPorFecha.put(
					new JSONObject()
						.put("fecha", fecha.toString())
						.put("turno",
							horasAJSON(empleado.getTurno(fecha))));
			}

			json.put("turnosPorFecha", turnosPorFecha);
		}
		return json;
	}

	/**
	 * Reconstruye un usuario a partir de su objeto JSON, creando la subclase indicada en "tipo".
	 *
	 * @param json objeto JSON de un usuario
	 * @param club fachada del modelo (no se usa para buscar nada, se recibe por uniformidad)
	 * @return el usuario reconstruido
	 */
	private Usuario usuarioDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Credenciales comunes a todos los tipos.
		String username = json.getString("username");
		String password = json.getString("password");
		// Variable del tipo padre; cada caso del switch le asigna una subclase.
		Usuario usuario;
		// Switch con flechas sobre el tipo guardado.
		switch (json.getString("tipo")) {
		case "Socio" -> {
			// Crea el socio con sus datos básicos.
			Socio socio = new Socio(username, password, json.getString("nombre"), json.getString("edad"));
			// optString(clave, "") devuelve "" si la clave no existe, en lugar de lanzar excepción.
			String codigo = json.optString("codigoDescuentoDado", "");
			// Ternario: el texto vacío significa "sin código" y se vuelve a convertir en null.
			socio.setCodigoDescuento(codigo.isEmpty() ? null : codigo);
			// getFloat lee los puntos de fidelidad como decimal.
			socio.setPuntosFidelidad(json.getFloat("puntosFidelidad"));
			// Restaura los ids de jugador que tiene el socio (uno por deporte que juega).
			for (String idJugador : textosDesdeJSON(json.getJSONArray("jugandoComo"))) {
				socio.agregarJugador(idJugador);
			}
			usuario = socio;
		}
		// Un case con dos etiquetas: entrenadores y fisioterapeutas se cargan igual porque ambos son Empleado.
		case "Entrenador", "Fisioterapeuta" -> {
			// Código de descuento que el empleado puede dar en la tienda.
			String codigo = json.getString("codigoDescuentoTienda");
			// Ternario: crea un Entrenador o un Fisioterapeuta, y lo guarda en una variable del tipo padre Empleado.
			Empleado empleado = json.getString("tipo").equals("Entrenador") ? new Entrenador(username, password, codigo)
					: new Fisioterapeuta(username, password, codigo);
			// setTurno con fecha null asigna el turno general (el que rige todos los días sin turno especial).
			empleado.setTurno(null, horasDesdeJSON(json.getJSONArray("turno")));
			// optJSONArray devuelve el arreglo o null si la clave no existe (archivos viejos sin turnos por fecha).
			JSONArray turnosPorFecha =
			json.optJSONArray("turnosPorFecha");

			// Solo se restauran si el archivo los tenía.
			if (turnosPorFecha != null) {

				for (int i = 0; i < turnosPorFecha.length(); i++) {

					// Objeto { "fecha": ..., "turno": [...] } de la posición i.
					JSONObject turnoGuardado =
							turnosPorFecha.getJSONObject(i);

					// LocalDate.parse convierte el texto AAAA-MM-DD en fecha.
					LocalDate fecha = LocalDate.parse(
							turnoGuardado.getString("fecha"));

					// Horas del turno especial de esa fecha.
					Boolean[] horas = horasDesdeJSON(
							turnoGuardado.getJSONArray("turno"));

					// Con una fecha no nula, setTurno guarda un turno especial solo para ese día.
					empleado.setTurno(fecha, horas);
				}
			}
			// Restaura los puntos de fidelidad del empleado.
			empleado.setPuntosFidelidad(json.getFloat("puntosFidelidad"));
			// Restaura la lista de socios a los que el empleado ya les dio su código.
			for (String socio : textosDesdeJSON(json.getJSONArray("sociosConCodigo"))) {
				empleado.agregarSocioConCodigo(socio);
			}
			usuario = empleado;
		}
		// Casos de una sola línea: crean directamente la subclase con su nombre.
		case "EstudianteNoSocio" -> usuario = new EstudianteNoSocio(username, password, json.getString("nombre"));
		case "PersonaExterna" -> usuario = new PersonaExterna(username, password, json.getString("nombre"));
		// Cualquier otro tipo se carga como Administrador.
		default -> usuario = new Administrador(username, password);
		}
		// Arreglo con las bebidas sin consumir (común a todos los tipos).
		JSONArray bebidas = json.getJSONArray("bebidasSinConsumir");
		for (int i = 0; i < bebidas.length(); i++) {
			// Objeto de la bebida i.
			JSONObject bebida = bebidas.getJSONObject(i);
			// Se crea una nueva Bebida con los datos guardados y se le devuelve al usuario.
			usuario.agregarBebidaSinConsumir(new Bebida(bebida.getString("nombre"), bebida.getFloat("precio"), bebida.getBoolean("esCaliente")));
		}
		return usuario;
	}

	/**
	 * Convierte una solicitud de cambio de turno en un objeto JSON.
	 *
	 * @param solicitud la solicitud a convertir
	 * @return objeto JSON con id, empleado, fecha (o null si es un cambio del turno general), turno y estado
	 */
	private JSONObject solicitudAJSON(
			SolicitudCambioTurno solicitud) {

		// El empleado se guarda por su username. Si la solicitud no tiene fecha (cambio del turno general)
		// se guarda JSONObject.NULL, el null de JSON, porque put(clave, null) eliminaría la clave.
		return new JSONObject()
				.put("idSolicitud", solicitud.getIdSolicitud())
				.put("empleado",
					solicitud.getEmpleado().getUsername())
				.put("fecha",
					solicitud.getFecha() == null
						? JSONObject.NULL
						: solicitud.getFecha().toString())
				.put("turno", horasAJSON(solicitud.getTurno()))
				.put("estado", solicitud.getEstado());
	}

	/**
	 * Reconstruye una solicitud de cambio de turno a partir de su objeto JSON.
	 *
	 * @param json objeto JSON de una solicitud
	 * @param club fachada del modelo, para buscar al empleado por su username
	 * @return la solicitud reconstruida
	 */
	private SolicitudCambioTurno solicitudDesdeJSON(
			JSONObject json,
			CentralClubSeneca club) {

		// optString(clave, "") devuelve el texto guardado, o "" si la clave no existe o su valor es JSONObject.NULL
		// (así se lee la fecha nula que escribió solicitudAJSON).
		String textoFecha = json.optString("fecha", "");

		// Ternario: sin texto la fecha es null (cambio del turno general); si no, LocalDate.parse la convierte.
		LocalDate fecha = textoFecha.isBlank()
				? null
				: LocalDate.parse(textoFecha);

		// Cast (Empleado): getUsuario devuelve un Usuario; si no es un empleado, Java lanza ClassCastException.
		return new SolicitudCambioTurno(
				json.getString("idSolicitud"),
				(Empleado) club.getUsuarios().getUsuario(
						json.getString("empleado")),
				fecha,
				horasDesdeJSON(json.getJSONArray("turno")),
				json.getString("estado"));
	}
}

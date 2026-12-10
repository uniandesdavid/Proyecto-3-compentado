// Paquete del modelo de usuarios.
package usuarios;

// LocalDate: fecha sin hora, usada para los turnos por día.
import java.time.LocalDate;
// ArrayList: lista basada en arreglo dinámico.
import java.util.ArrayList;
// LinkedHashMap: mapa clave -> valor que, a diferencia de HashMap, recuerda el orden en que se
// insertaron las claves; así los usuarios se listan siempre en el orden en que se registraron.
import java.util.LinkedHashMap;
// List: interfaz de listas.
import java.util.List;

// Excepciones propias del proyecto (comprobadas: quien llama debe capturarlas o declararlas).
// Cambio de turno que dejaría horas del club sin suficientes empleados.
import excepciones.CoberturaTurnosException;
// Usuario inexistente o contraseña incorrecta al iniciar sesión.
import excepciones.CredencialesInvalidasException;
// Se buscó un empleado, socio o solicitud que no existe.
import excepciones.ElementoNoEncontradoException;
// Se intentó gastar más puntos de fidelidad de los que se tienen.
import excepciones.PuntosInsuficientesException;
// Un dato recibido no es válido (fecha vacía, turno mal formado, solicitud repetida...).
import excepciones.ValorInvalidoException;

/**
 * Registro central de todos los usuarios del club y de las solicitudes de cambio de turno
 * (capa de modelo; hace de "fachada" del paquete usuarios).
 * <p>
 * Responsabilidades:
 * <ul>
 * <li>registrar usuarios y garantizar que el username sea único;</li>
 * <li><b>autenticar</b> (login): buscar por username y verificar la contraseña;</li>
 * <li>gestionar turnos y <b>solicitudes de cambio de turno</b> (crear, aprobar, rechazar),
 * comprobando la cobertura mínima con {@link CentralCambioTurno};</li>
 * <li>compartir códigos de descuento de empleados con socios;</li>
 * <li>acumular y redimir <b>puntos de fidelidad</b> de socios y empleados.</li>
 * </ul>
 * Conceptos de POO: <b>composición</b> (contiene el mapa de usuarios, la lista de
 * solicitudes y su propia {@link CentralCambioTurno}); <b>polimorfismo</b> (guarda todo como
 * {@link Usuario} y usa <b>pattern matching</b> {@code instanceof Socio socio} para tratar
 * cada subclase); uso de <b>excepciones propias</b> para comunicar errores de negocio.
 * <p>
 * La crea {@code CentralClubSeneca}; la usan los controladores (login, empleado,
 * administrador, compras) y la persistencia (para guardar y cargar usuarios y solicitudes).
 */
public class CentralUsuarios {

	/** Todos los usuarios, indexados por su username (clave única), en orden de registro. */
	private LinkedHashMap<String, Usuario> usuarios;
	/** Todas las solicitudes de cambio de turno, sea cual sea su estado. */
	private List<SolicitudCambioTurno> solicitudesCambioTurno;
	/** Objeto auxiliar que valida turnos y cobertura. */
	private CentralCambioTurno centralCambioTurno;
	/** Contador para generar IDs de solicitud ("SOL-1", "SOL-2"...); un int empieza en 0. */
	private int contadorSolicitudes;

	/**
	 * Crea una central vacía: sin usuarios ni solicitudes.
	 */
	public CentralUsuarios() {
		// Se crean las colecciones vacías y el validador de turnos (composición: la central es su dueña).
		usuarios = new LinkedHashMap<>();
		solicitudesCambioTurno = new ArrayList<>();
		centralCambioTurno = new CentralCambioTurno();
	}

	/**
	 * Registra un usuario nuevo de cualquier tipo (acepta cualquier subclase de {@link Usuario}
	 * gracias al polimorfismo).
	 *
	 * @param usuario usuario a registrar
	 * @throws IllegalArgumentException si el usuario o su username son null o vacíos, o si
	 *         ya existe un usuario con ese username
	 */
	public void agregarUsuario(Usuario usuario) {

		// Validación: debe existir y tener un username no vacío. El orden de las condiciones
		// importa: si usuario es null, el || se detiene antes de llamar a getUsername().
		if (usuario == null || usuario.getUsername() == null
				|| usuario.getUsername().isBlank()) {
			throw new IllegalArgumentException("Usuario invalido");
		}

		// containsKey pregunta si el mapa ya tiene esa clave: el username debe ser único.
		if (usuarios.containsKey(usuario.getUsername())) {
			throw new IllegalArgumentException(
					"El username ya esta registrado");
		}

		// put guarda el par (username -> usuario) en el mapa.
		usuarios.put(usuario.getUsername(), usuario);
	}

	/**
	 * Inicia sesión: busca al usuario y comprueba su contraseña.
	 *
	 * @param username nombre de usuario escrito en el login
	 * @param password contraseña escrita en el login
	 * @return el usuario autenticado (su clase real dirá qué tipo es)
	 * @throws CredencialesInvalidasException si el usuario no existe o la contraseña no coincide
	 */
	public Usuario autenticar(String username, String password) throws CredencialesInvalidasException {
		// Paso 1: buscar por username en el mapa.
		Usuario usuario = getUsuario(username);
		// Si no existe se lanza la excepción con un mensaje que la interfaz mostrará al usuario.
		if (usuario == null) {
			throw new CredencialesInvalidasException("El usuario " + username + " no existe");
		}
		// Paso 2: el propio usuario comprueba sus credenciales (responsabilidad del objeto que tiene los datos).
		if (!usuario.verificarLogin(username, password)) {
			throw new CredencialesInvalidasException("Contraseña incorrecta");
		}
		return usuario;
	}

	/**
	 * Busca un usuario por su username.
	 *
	 * @param username username buscado
	 * @return el usuario, o {@code null} si no existe (Map.get devuelve null si no encuentra la clave)
	 */
	public Usuario getUsuario(String username) {
		return usuarios.get(username);
	}

	/**
	 * Devuelve todos los usuarios en orden de registro.
	 *
	 * @return una lista nueva (copia) con los usuarios
	 */
	public List<Usuario> getUsuarios() {
		// values() da los valores del mapa; new ArrayList<>(...) los copia en una lista nueva,
		// así quien la reciba no puede alterar el mapa interno.
		return new ArrayList<>(usuarios.values());
	}

	/**
	 * Devuelve los empleados de un tipo, o todos.
	 *
	 * @param tipo "Entrenador", "Fisioterapeuta" o "Todos"
	 * @return lista nueva con los empleados que coinciden
	 */
	public List<Empleado> getEmpleados(String tipo) {
		List<Empleado> empleados = new ArrayList<>();
		for (Usuario usuario : usuarios.values()) {
			// Pattern matching de instanceof (Java 16+): si el usuario es un Empleado, además de dar
			// true crea la variable "empleado" ya convertida a Empleado, sin hacer un cast a mano.
			// Luego se acepta si se pidieron "Todos" o si su tipo coincide con el pedido.
			if (usuario instanceof Empleado empleado && (tipo.equals("Todos") || empleado.getTipo().equals(tipo))) {
				empleados.add(empleado);
			}
		}
		return empleados;
	}

	/**
	 * Asigna directamente un turno a un empleado (sin solicitud ni comprobación de cobertura).
	 *
	 * @param empleadoUsername username del empleado
	 * @param fecha día del turno, o {@code null} para cambiar el turno general
	 * @param turno arreglo de 24 horas
	 * @throws ElementoNoEncontradoException si no existe un empleado con ese username
	 */
	public void asignarTurno(String empleadoUsername, LocalDate fecha, Boolean[] turno) throws ElementoNoEncontradoException {
		// Se busca el empleado (o se lanza la excepción) y él mismo valida y guarda el turno.
		getEmpleado(empleadoUsername).setTurno(fecha, turno);
	}

	/**
	 * Crea una solicitud de cambio de turno en estado pendiente para que la revise el administrador.
	 *
	 * @param empleadoUsername username del empleado que pide el cambio
	 * @param fecha día del cambio (obligatorio)
	 * @param horario turno de 24 horas pedido
	 * @throws ElementoNoEncontradoException si el empleado no existe
	 * @throws ValorInvalidoException si falta la fecha, si el empleado ya tiene otra solicitud
	 *         pendiente o si el horario no tiene un formato válido
	 */
	public void solicitarCambioTurno(
			String empleadoUsername,
			LocalDate fecha,
			Boolean[] horario)
			throws ElementoNoEncontradoException,
				ValorInvalidoException {

		// Si el empleado no existe, getEmpleado lanza ElementoNoEncontradoException y el método termina aquí.
		Empleado empleado = getEmpleado(empleadoUsername);

		// Regla: la solicitud debe ser para un día concreto.
		if (fecha == null) {
			throw new ValorInvalidoException(
					"Debe indicar la fecha del cambio");
		}

		// Regla: un empleado solo puede tener una solicitud pendiente a la vez.
		for (SolicitudCambioTurno solicitud : solicitudesCambioTurno) {

			// Se compara "pendiente".equals(...) con el literal delante: si el estado fuera null
			// devolvería false en vez de lanzar NullPointerException.
			if (solicitud.getEmpleado().getUsername()
					.equals(empleadoUsername)
					&& "pendiente".equals(solicitud.getEstado())) {

				throw new ValorInvalidoException(
						"Ya existe una solicitud pendiente");
			}
		}

		// Regla: el horario debe tener 24 horas válidas (lo comprueba CentralCambioTurno).
		if (!centralCambioTurno.interfazCambioTurno(horario)) {
			throw new ValorInvalidoException(
					"El turno debe tener 24 horas");
		}

		// Todo correcto: se crea la solicitud con un ID nuevo (estado "pendiente" por defecto) y se guarda.
		solicitudesCambioTurno.add(
				new SolicitudCambioTurno(
						generarId(), empleado, fecha, horario));
	}

	/**
	 * Devuelve solo las solicitudes que siguen pendientes de revisar.
	 *
	 * @return lista nueva con las solicitudes en estado "pendiente"
	 */
	public List<SolicitudCambioTurno> getSolicitudesPendientes() {
		List<SolicitudCambioTurno> pendientes = new ArrayList<>();
		// Filtrado manual con un for-each (equivale a un stream().filter(...)).
		for (SolicitudCambioTurno solicitud : solicitudesCambioTurno) {
			if (solicitud.getEstado().equals("pendiente")) {
				pendientes.add(solicitud);
			}
		}
		return pendientes;
	}

	/**
	 * Devuelve todas las solicitudes (la lista real, sin copia); la usa la persistencia para guardarlas.
	 *
	 * @return la lista de solicitudes
	 */
	public List<SolicitudCambioTurno> getSolicitudes() {
		return solicitudesCambioTurno;
	}

	/**
	 * Añade una solicitud ya construida, sin validaciones. Lo usa la persistencia al cargar
	 * las solicitudes guardadas.
	 *
	 * @param solicitud solicitud a añadir
	 */
	public void agregarSolicitud(SolicitudCambioTurno solicitud) {
		solicitudesCambioTurno.add(solicitud);
	}

	/**
	 * Aprueba una solicitud pendiente solo si, aplicando el nuevo turno, el club sigue
	 * teniendo cobertura mínima en todas sus horas de atención.
	 * <p>
	 * Técnica: aplica el turno <i>de prueba</i>, comprueba la cobertura y, pase lo que pase,
	 * restaura el turno anterior en un bloque {@code finally}. Solo si la cobertura es correcta
	 * se aprueba y se aplica definitivamente.
	 *
	 * @param idSolicitud ID de la solicitud a aprobar
	 * @param horarioAtencion 24 posiciones con las horas en que el club atiende
	 * @return {@code true} si se aprobó
	 * @throws ElementoNoEncontradoException si no existe una solicitud pendiente con ese ID
	 * @throws CoberturaTurnosException si el cambio dejaría alguna hora sin cobertura
	 *         (en ese caso la solicitud queda rechazada)
	 */
	public Boolean aprobarSolicitudCambioTurno(
			String idSolicitud,
			Boolean[] horarioAtencion)
			throws ElementoNoEncontradoException,
				CoberturaTurnosException {

		// Busca la solicitud; si no existe o ya no está pendiente se lanza ElementoNoEncontradoException.
		SolicitudCambioTurno solicitud =
				getSolicitudPendiente(idSolicitud);

		Empleado empleado = solicitud.getEmpleado();
		LocalDate fecha = solicitud.getFecha();

		// Se guarda el turno que el empleado tenía ese día para poder restaurarlo tras la prueba.
		Boolean[] turnoAnterior = empleado.getTurno(fecha);

		// ¿Ese día ya tenía un turno especial propio, o usaba el general? containsKey lo responde.
		// Importa al restaurar: si no lo tenía, hay que borrar el de prueba en lugar de sobrescribirlo.
		boolean teniaTurnoPropio =
				fecha != null
				&& empleado.getTurnosPorFecha().containsKey(fecha);

		// Variable declarada fuera del try para poder usarla después del bloque.
		boolean cubre;

		// try/finally (sin catch): el código de finally se ejecuta SIEMPRE, tanto si el try
		// termina bien como si lanza una excepción (por ejemplo, IllegalArgumentException de
		// setTurno). Así el turno del empleado nunca queda modificado por la prueba.
		try {

			// Se aplica provisionalmente el turno pedido...
			empleado.setTurno(fecha, solicitud.getTurno());

			// ...y se comprueba la cobertura con todos los empleados (ya incluye el turno de prueba).
			cubre = centralCambioTurno.verificarCobertura(
					fecha, getEmpleados("Todos"), horarioAtencion);

		} finally {

			// Restauración: si antes no había turno especial ese día, se quita el de prueba...
			if (fecha != null && !teniaTurnoPropio) {
				empleado.quitarTurnoDeFecha(fecha);

			} else {
				// ...y si lo había (o era el turno general), se vuelve a poner el anterior.
				empleado.setTurno(fecha, turnoAnterior);
			}
		}

		// Si no hay cobertura, la solicitud se rechaza y se avisa con una excepción.
		if (!cubre) {
			solicitud.rechazar();

			throw new CoberturaTurnosException(
					"El cambio de turno deja horas sin cobertura");
		}

		// Hay cobertura: se aprueba y se aplica el turno de forma definitiva.
		solicitud.aprobar();
		solicitud.cambiarTurno();

		return true;
	}

	/**
	 * Rechaza una solicitud pendiente.
	 *
	 * @param idSolicitud ID de la solicitud
	 * @throws ElementoNoEncontradoException si no hay una solicitud pendiente con ese ID
	 */
	public void rechazarSolicitudCambioTurno(String idSolicitud) throws ElementoNoEncontradoException {
		getSolicitudPendiente(idSolicitud).rechazar();
	}

	/**
	 * Un empleado comparte su código de descuento de la tienda con un socio: el socio
	 * recibe el código y el empleado anota al socio.
	 *
	 * @param socioUsername username del socio
	 * @param empleadoUsername username del empleado
	 * @throws ElementoNoEncontradoException si el socio o el empleado no existen
	 */
	public void compartirCodigoDescuento(String socioUsername, String empleadoUsername) throws ElementoNoEncontradoException {
		// Pattern matching negado: si el usuario NO es un Socio (o es null) se lanza la excepción.
		// Si sí lo es, la variable "socio" queda disponible en el resto del método.
		if (!(getUsuario(socioUsername) instanceof Socio socio)) {
			throw new ElementoNoEncontradoException("No existe el socio " + socioUsername);
		}
		Empleado empleado = getEmpleado(empleadoUsername);
		// Se actualizan los dos lados de la relación.
		empleado.agregarSocioConCodigo(socioUsername);
		socio.setCodigoDescuento(empleado.getCodigoDescuentoTienda());
	}

	/**
	 * Suma puntos de fidelidad a un socio o a un empleado. Para otros tipos de usuario
	 * (o si el usuario no existe) no hace nada.
	 *
	 * @param username usuario que gana los puntos
	 * @param puntos cantidad a sumar (0 o más)
	 * @throws IllegalArgumentException si los puntos son negativos, infinitos o NaN
	 */
	public void acumularPuntos(String username, float puntos) {

		// Float.isFinite devuelve false para infinito y NaN ("no es un número"), valores que
		// romperían el saldo.
		if (!Float.isFinite(puntos) || puntos < 0) {
			throw new IllegalArgumentException(
					"Los puntos a acumular deben ser validos");
		}

		Usuario usuario = getUsuario(username);

		// Socio y Empleado tienen cada uno su propio atributo de puntos (no está en Usuario),
		// así que se distingue la clase real con pattern matching y se trata cada caso.
		if (usuario instanceof Socio socio) {
			socio.setPuntosFidelidad(
					socio.getPuntosFidelidad() + puntos);

		} else if (usuario instanceof Empleado empleado) {
			empleado.setPuntosFidelidad(
					empleado.getPuntosFidelidad() + puntos);
		}
	}

	/**
	 * Gasta puntos de fidelidad de un socio o empleado.
	 *
	 * @param username usuario que gasta los puntos
	 * @param puntos cantidad a restar (mayor que 0)
	 * @throws PuntosInsuficientesException si el saldo es menor que lo pedido (también si el
	 *         usuario no existe o no tiene puntos, porque su saldo cuenta como 0)
	 * @throws IllegalArgumentException si los puntos son 0, negativos, infinitos o NaN
	 */
	public void redimirPuntos(String username, float puntos)
			throws PuntosInsuficientesException {

		if (!Float.isFinite(puntos) || puntos <= 0) {
			throw new IllegalArgumentException(
					"Los puntos a redimir deben ser positivos");
		}

		Usuario usuario = getUsuario(username);

		// Operador ternario anidado (condición ? valorSiCierto : valorSiFalso) con pattern matching:
		// si es Socio, su saldo; si no, si es Empleado, su saldo; en cualquier otro caso, 0.
		float saldo = usuario instanceof Socio socio
				? socio.getPuntosFidelidad()
				: usuario instanceof Empleado empleado
						? empleado.getPuntosFidelidad()
						: 0;

		// No se puede gastar más de lo que se tiene.
		if (saldo < puntos) {
			throw new PuntosInsuficientesException(
					"Solo tiene " + saldo + " puntos");
		}

		// Se descuenta del saldo según el tipo real del usuario.
		if (usuario instanceof Socio socio) {
			socio.setPuntosFidelidad(saldo - puntos);

		} else if (usuario instanceof Empleado empleado) {
			empleado.setPuntosFidelidad(saldo - puntos);
		}
	}

	/**
	 * Indica si existe un usuario con ese username.
	 *
	 * @param username username buscado
	 * @return {@code true} si está registrado
	 */
	public Boolean existeUsuario(String username) {
		return usuarios.containsKey(username);
	}

	/**
	 * Genera un ID de solicitud que no esté en uso ("SOL-1", "SOL-2"...).
	 *
	 * @return un ID libre
	 */
	private String generarId() {
		String id;
		// Bucle do-while: se ejecuta al menos una vez. ++contadorSolicitudes suma 1 ANTES de usar
		// el valor. Si el ID ya existe (p. ej. cargado desde el JSON), se prueba el siguiente.
		do {
			id = "SOL-" + (++contadorSolicitudes);
		} while (buscarSolicitud(id) != null);
		return id;
	}

	/**
	 * Busca un empleado por username.
	 *
	 * @param username username buscado
	 * @return el empleado
	 * @throws ElementoNoEncontradoException si no existe o no es un empleado
	 */
	private Empleado getEmpleado(String username) throws ElementoNoEncontradoException {
		// Pattern matching: si el usuario es Empleado se devuelve ya convertido. Si es null o de otro tipo, falla.
		if (getUsuario(username) instanceof Empleado empleado) {
			return empleado;
		}
		throw new ElementoNoEncontradoException("No existe el empleado " + username);
	}

	/**
	 * Busca una solicitud por su ID, en cualquier estado.
	 *
	 * @param idSolicitud ID buscado
	 * @return la solicitud, o {@code null} si no existe
	 */
	private SolicitudCambioTurno buscarSolicitud(String idSolicitud) {
		// Búsqueda lineal: se recorre la lista hasta encontrar el ID.
		for (SolicitudCambioTurno solicitud : solicitudesCambioTurno) {
			if (solicitud.getIdSolicitud().equals(idSolicitud)) {
				return solicitud;
			}
		}
		return null;
	}

	/**
	 * Busca una solicitud que exista y siga pendiente.
	 *
	 * @param idSolicitud ID buscado
	 * @return la solicitud pendiente
	 * @throws ElementoNoEncontradoException si no existe o ya fue aprobada/rechazada
	 */
	private SolicitudCambioTurno getSolicitudPendiente(String idSolicitud) throws ElementoNoEncontradoException {
		SolicitudCambioTurno solicitud = buscarSolicitud(idSolicitud);
		if (solicitud == null || !solicitud.getEstado().equals("pendiente")) {
			throw new ElementoNoEncontradoException("No existe la solicitud pendiente " + idSolicitud);
		}
		return solicitud;
	}
}

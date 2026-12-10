// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// ArrayList: lista que crece según se agregan elementos.
import java.util.ArrayList;
// Arrays: utilidades para arreglos (aquí copyOf, que copia un arreglo).
import java.util.Arrays;
// List: interfaz de colección ordenada.
import java.util.List;

// Las "centrales" del modelo: cada una administra una parte del club.
import competencia.CentralCompetencias;
import entrenamientos.CentralSesionesEntrenamiento;
import equipos.CentralEquipos;
// Excepciones propias que esta clase lanza o deja pasar.
import excepciones.CredencialesInvalidasException;
import excepciones.ElementoDuplicadoException;
import excepciones.PersistenciaException;
import excepciones.ValorInvalidoException;
import graficas.CentralGraficas;
import instalaciones.CentralInstalaciones;
import jugadores.CentralJugadores;
import partidos.Partidos;
import persistencia.CentralPersistencia;
import reservas.CentralReservas;
import tiendas.Cafeteria;
import tiendas.PagoMensualidad;
import tiendas.Tienda;
import torneos.CentralTorneos;
import usuarios.CentralUsuarios;
import usuarios.EstudianteNoSocio;
import usuarios.PersonaExterna;
import usuarios.Usuario;

/**
 * Clase central del sistema del Club Deportivo Séneca: crea y guarda todas las centrales del modelo
 * (usuarios, jugadores, equipos, torneos, tiendas, reservas, etc.), maneja el inicio y cierre de sesión,
 * el registro público de usuarios y la carga y el guardado de los datos.
 * <p>
 * Papel en el diseño: es la <b>fachada</b> del sistema y el punto de entrada para la interfaz. La interfaz crea
 * un objeto de esta clase, llama a {@link #cargarInformacion()} y a {@link #iniciarSesion(String, String)}, y
 * recibe el controlador adecuado al rol del usuario. Los controladores, a su vez, guardan una referencia a esta
 * clase para llegar a cualquier central del modelo con sus métodos {@code get...}.
 * <p>
 * Quién la usa: la interfaz (consola y Swing), todos los controladores, la persistencia (que lee y escribe sus
 * datos) y {@link CentralGraficas}.
 * <p>
 * Conceptos de POO: <b>composición</b> (tiene como atributos a todas las centrales y las crea en su constructor),
 * <b>sobrecarga de constructores</b> y una "fábrica" de controladores ({@link #crearControlador(Usuario)}) que
 * devuelve un objeto distinto según el tipo de usuario; gracias al <b>polimorfismo</b> todos se devuelven como
 * {@link ControladorRol}.
 */
public class CentralClubSeneca {

	/** Pagos de mensualidad registrados por el administrador. */
	private List<PagoMensualidad> mensualidades;
	/** Horario de atención del club: 24 posiciones, una por hora; {@code true} si el club atiende esa hora. */
	private Boolean[] horarioAtencion;
	/** Usuario que tiene la sesión abierta; {@code null} si nadie ha iniciado sesión. */
	private Usuario usuarioActual;
	/** Tienda de artículos deportivos. */
	private Tienda tienda;
	/** Central de competencias externas (ASCUN y Cerros). */
	private CentralCompetencias competencias;
	/** Central de partidos (internos, de competencia, de torneo y de práctica). */
	private Partidos partidos;
	/** Central de sesiones de entrenamiento. */
	private CentralSesionesEntrenamiento sesionesEntrenamiento;
	/** Central de instalaciones (canchas y mesas). */
	private CentralInstalaciones instalaciones;
	/** Central de reservas de instalaciones. */
	private CentralReservas reservas;
	/** Central de usuarios (socios, empleados, administrador, externos). */
	private CentralUsuarios usuarios;
	/** Cafetería del club. */
	private Cafeteria cafeteria;
	/** Central de jugadores (individuales y de conjunto). */
	private CentralJugadores jugadores;
	/** Central de equipos del club. */
	private CentralEquipos equipos;
	/** Encargada de guardar y cargar los datos en archivos. */
	private CentralPersistencia persistencia;
	/** Central de torneos internos. */
	private CentralTorneos torneos;
	/** Calcula los datos de las gráficas del administrador. */
	private CentralGraficas graficas;

	/**
	 * Crea el club usando la carpeta de datos por defecto, "datos". Es una <b>sobrecarga</b> del constructor.
	 */
	public CentralClubSeneca() {
		// this(...) llama al otro constructor de esta misma clase.
		this("datos");
	}

	/**
	 * Crea el club con todas sus centrales vacías y el horario de atención por defecto (8:00 a 19:59).
	 *
	 * @param directorio carpeta donde se guardan y leen los archivos de datos
	 */
	public CentralClubSeneca(String directorio) {
		// Lista vacía de mensualidades.
		mensualidades = new ArrayList<>();
		// Arreglo de 24 posiciones (una por hora del día); al crearlo, todas valen null.
		horarioAtencion = new Boolean[24];
		// Marca como abiertas las horas de 8 a 19 inclusive; la expresión booleana se guarda directamente.
		for (int h = 0; h < 24; h++) {
			horarioAtencion[h] = h >= 8 && h <= 19;
		}
		// Composición: el club crea cada una de sus centrales.
		tienda = new Tienda();
		cafeteria = new Cafeteria();
		usuarios = new CentralUsuarios();
		jugadores = new CentralJugadores();
		equipos = new CentralEquipos();
		competencias = new CentralCompetencias();
		// El orden importa: partidos necesita la central de jugadores, y torneos necesita jugadores y partidos.
		partidos = new Partidos(jugadores);
		torneos = new CentralTorneos(jugadores, partidos);
		sesionesEntrenamiento = new CentralSesionesEntrenamiento();
		instalaciones = new CentralInstalaciones();
		reservas = new CentralReservas();
		// La persistencia recibe la carpeta de datos.
		persistencia = new CentralPersistencia(directorio);
		// La central de gráficas recibe al propio club (this) para leer sus datos.
		graficas = new CentralGraficas(this);
	}

	/**
	 * Carga desde los archivos toda la información guardada del club.
	 *
	 * @throws PersistenciaException si algún archivo no se puede leer o tiene datos inválidos
	 */
	public void cargarInformacion() throws PersistenciaException {
		// La persistencia llena las centrales de este objeto (por eso recibe this).
		persistencia.cargarSesion(this);
	}

	/**
	 * Guarda en archivos toda la información actual del club.
	 *
	 * @throws PersistenciaException si no se puede escribir algún archivo
	 */
	public void guardarInformacion() throws PersistenciaException {
		persistencia.guardarSesion(this);
	}

	/**
	 * Autentica a un usuario y le devuelve el controlador que corresponde a su rol.
	 *
	 * @param username login del usuario
	 * @param password contraseña
	 * @return el controlador del rol del usuario (Administrador, Socio, Entrenador, Participante o Empleado)
	 * @throws CredencialesInvalidasException si el usuario no existe o la contraseña es incorrecta
	 */
	public ControladorRol iniciarSesion(String username, String password) throws CredencialesInvalidasException {
		// autenticar devuelve el Usuario o lanza CredencialesInvalidasException; se recuerda como usuario actual.
		usuarioActual = getUsuarios().autenticar(username, password);
		// La fábrica elige qué subclase de controlador crear.
		return crearControlador(usuarioActual);
	}

	/**
	 * Cierra la sesión actual y guarda todos los datos.
	 *
	 * @throws PersistenciaException si no se pueden guardar los datos
	 */
	public void cerrarSesion() throws PersistenciaException {
		// Ya no hay nadie con sesión abierta.
		usuarioActual = null;
		// Se guarda todo al salir.
		guardarInformacion();
	}

	/**
	 * @return el usuario con la sesión abierta, o {@code null} si no hay ninguno
	 */
	public Usuario getUsuarioActual() {
		return usuarioActual;
	}

	/**
	 * @return el arreglo de 24 horas con el horario de atención del club (es el mismo arreglo, no una copia)
	 */
	public Boolean[] getHorarioAtencion() {
		return horarioAtencion;
	}

	/**
	 * Cambia el horario de atención del club.
	 *
	 * @param horario arreglo con una posición por hora; se copian sus primeras 24 posiciones
	 */
	public void setHorarioAtencion(Boolean[] horario) {
		// Arrays.copyOf crea un arreglo nuevo de 24 posiciones (rellena con null si el original es más corto),
		// así un cambio posterior en el arreglo recibido no altera el horario del club.
		this.horarioAtencion = Arrays.copyOf(horario, 24);
	}

	/**
	 * Agrega un pago de mensualidad a la lista del club.
	 *
	 * @param pago pago registrado
	 */
	public void registrarMensualidad(PagoMensualidad pago) {
		// add agrega el pago al final de la lista.
		mensualidades.add(pago);
	}

	/**
	 * @return la lista de pagos de mensualidad (la lista original, no una copia)
	 */
	public List<PagoMensualidad> getMensualidades() {
		return mensualidades;
	}

	/** @return la central de usuarios */
	public CentralUsuarios getUsuarios() {
		return usuarios;
	}

	/** @return la central de jugadores */
	public CentralJugadores getJugadores() {
		return jugadores;
	}

	/** @return la central de equipos */
	public CentralEquipos getEquipos() {
		return equipos;
	}

	/** @return la central de competencias */
	public CentralCompetencias getCompetencias() {
		return competencias;
	}

	/** @return la central de partidos */
	public Partidos getPartidos() {
		return partidos;
	}

	/** @return la central de sesiones de entrenamiento */
	public CentralSesionesEntrenamiento getSesionesEntrenamiento() {
		return sesionesEntrenamiento;
	}

	/** @return la central de instalaciones */
	public CentralInstalaciones getInstalaciones() {
		return instalaciones;
	}

	/** @return la central de reservas */
	public CentralReservas getReservas() {
		return reservas;
	}

	/** @return la central de torneos */
	public CentralTorneos getTorneos() {
		return torneos;
	}

	/** @return la tienda del club */
	public Tienda getTienda() {
		return tienda;
	}

	/** @return la cafetería del club */
	public Cafeteria getCafeteria() {
		return cafeteria;
	}

	/** @return la central que calcula los datos de las gráficas */
	public CentralGraficas getGraficas() {
		return graficas;
	}

	/**
	 * Registro público de un estudiante que no es socio (puede inscribirse en torneos).
	 *
	 * @param nombre   nombre de la persona
	 * @param login    login elegido
	 * @param password contraseña elegida
	 * @throws ValorInvalidoException     si algún dato está vacío
	 * @throws ElementoDuplicadoException si ya existe un usuario con ese login
	 */
	public void registrarEstudianteNoSocio(String nombre, String login, String password)
			throws ValorInvalidoException, ElementoDuplicadoException {
		// Valida los datos antes de crear el usuario.
		verificarRegistro(nombre, login, password);
		// Crea el objeto EstudianteNoSocio y lo agrega a la central de usuarios.
		usuarios.agregarUsuario(new EstudianteNoSocio(login, password, nombre));
	}

	/**
	 * Registro público de una persona externa al club (puede inscribirse en torneos).
	 *
	 * @param nombre   nombre de la persona
	 * @param login    login elegido
	 * @param password contraseña elegida
	 * @throws ValorInvalidoException     si algún dato está vacío
	 * @throws ElementoDuplicadoException si ya existe un usuario con ese login
	 */
	public void registrarPersonaExterna(String nombre, String login, String password)
			throws ValorInvalidoException, ElementoDuplicadoException {
		verificarRegistro(nombre, login, password);
		usuarios.agregarUsuario(new PersonaExterna(login, password, nombre));
	}

	/**
	 * Valida los datos de un registro público.
	 *
	 * @param nombre   nombre de la persona
	 * @param login    login elegido
	 * @param password contraseña elegida
	 * @throws ValorInvalidoException     si algún dato es null o está en blanco
	 * @throws ElementoDuplicadoException si el login ya está en uso
	 */
	private void verificarRegistro(String nombre, String login, String password)
			throws ValorInvalidoException, ElementoDuplicadoException {
		// Los tres datos son obligatorios: isBlank es true si el texto está vacío o solo tiene espacios.
		if (nombre == null || nombre.isBlank() || login == null || login.isBlank() || password == null || password.isBlank()) {
			throw new ValorInvalidoException("El nombre, el login y el password son obligatorios");
		}
		// El login debe ser único en el club.
		if (usuarios.existeUsuario(login)) {
			throw new ElementoDuplicadoException("Ya existe un usuario con el login " + login);
		}
	}

	/**
	 * Fábrica de controladores: crea el controlador que corresponde al tipo de usuario.
	 *
	 * @param usuario usuario autenticado
	 * @return el controlador de su rol, visto como {@link ControladorRol}
	 */
	private ControladorRol crearControlador(Usuario usuario) {
		// Switch expression sobre el tipo del usuario: cada rama crea y devuelve un controlador distinto.
		return switch (usuario.getTipo()) {
		case "Administrador" -> new ControladorAdministrador(this);
		case "Socio" -> new ControladorSocio(this, usuario);
		case "Entrenador" -> new ControladorEntrenador(this, usuario);
		// Una rama puede agrupar varios valores separados por coma.
		case "EstudianteNoSocio", "PersonaExterna" -> new ControladorParticipante(this, usuario);
		// Cualquier otro tipo es un empleado (por ejemplo, Fisioterapeuta).
		default -> new ControladorEmpleado(this, usuario);
		};
	}
}

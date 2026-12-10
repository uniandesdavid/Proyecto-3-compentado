// Paquete de las pruebas de integración: prueban varias clases reales trabajando juntas (no clases aisladas).
package integracion;

// Path representa una ruta del sistema de archivos (aquí, la carpeta temporal donde se guardan los JSON).
import java.nio.file.Path;
// List es la interfaz de listas de Java; se usa en el método ids para convertir listas a arreglos.
import java.util.List;

// Fachada central del sistema: crea todas las "centrales" (usuarios, jugadores, equipos...) y gestiona la sesión.
import controladores.CentralClubSeneca;
// Controlador con las operaciones que solo puede hacer el administrador (registrar usuarios, crear equipos...).
import controladores.ControladorAdministrador;
// Superclase abstracta de todos los controladores de rol; iniciarSesion devuelve un objeto de este tipo.
import controladores.ControladorRol;
// Clase del modelo que representa un equipo deportivo.
import equipos.Equipo;
// Superclase abstracta de los jugadores (individuales o de conjunto).
import jugadores.Jugador;
// Jugador que pertenece a un equipo de un deporte de conjunto (fútbol, baloncesto...).
import jugadores.JugadorConjunto;
// Jugador de una disciplina de raqueta (tenis, pádel, tenis de mesa) con nivel y ELO.
import jugadores.JugadorIndividual;
// Usuario de tipo administrador.
import usuarios.Administrador;
// Usuario de tipo socio del club.
import usuarios.Socio;
// Superclase abstracta de todos los usuarios.
import usuarios.Usuario;

/**
 * Arma un club en memoria para las pruebas de integración; la persistencia apunta a un directorio temporal.
 * <p>
 * Es una clase auxiliar de pruebas (un "fixture" o andamiaje): no es una prueba en sí, sino un conjunto de
 * atajos que usan {@link RFSocioTest}, {@link RFEmpleadosTest}, {@link RFAdministradorTest} y
 * {@link RFTorneosTest} para preparar datos (socios, jugadores, equipos) sin repetir el mismo código en cada prueba.
 * Cada prueba crea un {@code Club} nuevo en su método {@code @BeforeEach}, así las pruebas no comparten estado.
 * <p>
 * Concepto de POO: es una clase {@code final} (no se puede heredar de ella) y sin modificador de acceso
 * ("package-private"): solo la ven las clases del paquete {@code integracion}. Usa métodos genéricos
 * ({@code <T extends ...>}) para devolver el tipo concreto que espera quien la llama sin hacer conversiones.
 */
final class Club {

	/** Contraseña común de todos los usuarios de prueba; {@code static final} la vuelve una constante de clase. */
	static final String PW = "pw";

	/** Fachada del sistema real que se está probando; todas las centrales se consultan a través de ella. */
	final CentralClubSeneca central;
	/** Controlador del administrador ya autenticado; se usa para registrar usuarios, crear jugadores, equipos, etc. */
	final ControladorAdministrador adm;

	/**
	 * Crea el club de pruebas: un sistema vacío con un único administrador ("admin") que ya inició sesión.
	 *
	 * @param dir carpeta temporal (la da JUnit con {@code @TempDir}) donde el sistema guarda sus archivos JSON
	 * @throws Exception si falla el registro del administrador o el inicio de sesión (no debería pasar)
	 */
	Club(Path dir) throws Exception {
		// Se crea la fachada; dir.toString() convierte la ruta en texto porque el constructor recibe un String.
		central = new CentralClubSeneca(dir.toString());
		// Se agrega directamente a la central de usuarios un administrador (no hay otro admin que lo registre).
		central.getUsuarios().agregarUsuario(new Administrador("admin", PW));
		// iniciarSesion devuelve un ControladorRol; el cast (conversión) lo baja a ControladorAdministrador,
		// que es la subclase concreta que el sistema crea para un usuario de tipo Administrador.
		adm = (ControladorAdministrador) central.iniciarSesion("admin", PW);
	}

	/**
	 * Inicia sesión con un usuario ya registrado y devuelve su controlador con el tipo que pida quien llama.
	 * <p>
	 * Método genérico: {@code T} es cualquier subclase de {@link ControladorRol}. Si la prueba escribe
	 * {@code ControladorSocio ana = club.login("ana");}, Java deduce que {@code T = ControladorSocio}.
	 *
	 * @param username nombre de usuario que inicia sesión (todos usan la contraseña {@link #PW})
	 * @param <T> tipo concreto de controlador que se espera recibir
	 * @return el controlador del rol del usuario (socio, entrenador, administrador...)
	 * @throws Exception si las credenciales no son válidas
	 */
	// La anotación silencia el aviso del compilador por el cast a T, que Java no puede comprobar en ejecución.
	@SuppressWarnings("unchecked")
	<T extends ControladorRol> T login(String username) throws Exception {
		// Se inicia sesión con la contraseña común y se convierte el resultado al tipo T pedido.
		return (T) central.iniciarSesion(username, PW);
	}

	/**
	 * Registra cualquier usuario a través del administrador y devuelve el mismo objeto con su tipo concreto.
	 *
	 * @param usuario usuario ya construido (Socio, Entrenador, Fisioterapeuta...)
	 * @param <T> tipo concreto del usuario (subclase de {@link Usuario})
	 * @return el mismo usuario recibido, para poder seguir usándolo en la prueba
	 * @throws Exception si el administrador rechaza el registro (por ejemplo, username repetido)
	 */
	<T extends Usuario> T usuario(T usuario) throws Exception {
		// Se usa el caso de uso real "registrar usuario" del administrador (RF de administración de usuarios).
		adm.registrarUsuario(usuario);
		// Se devuelve el mismo objeto: la central guarda esta misma referencia, así que la prueba puede revisarlo.
		return usuario;
	}

	/**
	 * Atajo para registrar un socio con la contraseña común y un nombre derivado del username.
	 *
	 * @param username nombre de usuario del socio, por ejemplo "ana"
	 * @param edad edad del socio como texto (así la recibe el constructor de {@link Socio})
	 * @return el socio registrado
	 * @throws Exception si el registro falla
	 */
	Socio socio(String username, String edad) throws Exception {
		// El nombre visible es el username con la primera letra en mayúscula ("ana" -> "Ana"):
		// Character.toUpperCase pasa un carácter a mayúscula, charAt(0) toma la primera letra
		// y substring(1) devuelve el resto del texto desde la posición 1.
		return usuario(new Socio(username, PW, Character.toUpperCase(username.charAt(0)) + username.substring(1), edad));
	}

	/**
	 * Crea un jugador individual (de raqueta) para un usuario y devuelve el identificador que le asignó el sistema.
	 *
	 * @param username usuario dueño del jugador
	 * @param disciplina disciplina de raqueta: "tenis", "padel" o "tenis de mesa"
	 * @param nivel nivel del jugador: "Principiante", "Intermedio" o "Avanzado"
	 * @param elo puntaje ELO inicial del jugador en esa disciplina
	 * @return el id del jugador creado (lo genera el sistema, por eso se busca después de crearlo)
	 * @throws Exception si el administrador rechaza la creación
	 */
	String individual(String username, String disciplina, String nivel, float elo) throws Exception {
		// "tmp" es un id provisional y null el usuario: el administrador asigna el id real y el dueño al crearlo.
		adm.crearJugador(username, new JugadorIndividual("tmp", null, disciplina, nivel, elo));
		// Se busca el jugador recién creado por usuario y disciplina para obtener el id definitivo.
		return central.getJugadores().getJugadorIndividual(username, disciplina).getIdJugador();
	}

	/**
	 * Crea un equipo con el administrador y devuelve el objeto {@link Equipo} guardado en el sistema.
	 *
	 * @param nombre nombre del equipo, por ejemplo "Fútbol Sub-17 A"
	 * @param deporte deporte del equipo, por ejemplo "Fútbol"
	 * @param categoria categoría de edad, por ejemplo "Sub-17"
	 * @param cupo número máximo de jugadores del equipo
	 * @return el equipo creado, buscado por su nombre en la central de equipos
	 * @throws Exception si el administrador rechaza la creación
	 */
	Equipo equipo(String nombre, String deporte, String categoria, int cupo) throws Exception {
		// Se usa el caso de uso real "crear equipo" del administrador.
		adm.crearEquipo(nombre, deporte, categoria, cupo);
		// Se recupera el equipo creado para conocer su id generado por el sistema.
		return central.getEquipos().buscarPorNombre(nombre);
	}

	/**
	 * Crea un jugador de conjunto para un usuario dentro de un equipo y devuelve su id.
	 *
	 * @param username usuario dueño del jugador
	 * @param equipo equipo al que se inscribe el jugador
	 * @param camiseta número de camiseta (no se puede repetir dentro del equipo)
	 * @return el id del jugador creado
	 * @throws Exception si el administrador rechaza la creación (cupo lleno, camiseta repetida, edad...)
	 * @throws IllegalStateException si, tras crearlo, no se encuentra el jugador (indicaría un error del sistema)
	 */
	String conjunto(String username, Equipo equipo, int camiseta) throws Exception {
		// "campo" es la posición; el id del equipo y el deporte se toman del equipo recibido.
		adm.crearJugador(username, new JugadorConjunto("tmp", null, "campo", camiseta, equipo.getIdEquipo(), equipo.getDeporte()));
		// Un usuario puede tener varios jugadores; se recorren todos para encontrar el de este equipo.
		for (Jugador jugador : central.getJugadores().getJugadoresDeUsuario(username)) {
			// Pattern matching de instanceof: si jugador es un JugadorConjunto, queda disponible ya convertido
			// en la variable c; luego se compara su equipo con el equipo buscado usando equals (contenido del texto).
			if (jugador instanceof JugadorConjunto c && c.getEquipoId().equals(equipo.getIdEquipo())) {
				// Se encontró: se devuelve su id.
				return jugador.getIdJugador();
			}
		}
		// Si el bucle termina sin encontrarlo, algo falló en el sistema: se lanza una excepción no comprobada.
		throw new IllegalStateException("No se creó el jugador");
	}

	/**
	 * Crea n socios (prefijo1..prefijoN) con la edad dada y los inscribe en el equipo con camisetas 1..n.
	 *
	 * @param equipo equipo que se va a llenar
	 * @param prefijo inicio de los usernames, por ejemplo "a" genera "a1", "a2"...
	 * @param edad edad de todos los socios creados, como texto
	 * @param n cantidad de socios/jugadores a crear
	 * @return arreglo con los ids de los jugadores creados, en orden
	 * @throws Exception si alguna creación falla
	 */
	String[] llenar(Equipo equipo, String prefijo, String edad, int n) throws Exception {
		// Arreglo del tamaño exacto para guardar los ids.
		String[] ids = new String[n];
		// Se cuenta desde 1 para que los usernames y camisetas empiecen en 1.
		for (int i = 1; i <= n; i++) {
			// Se registra el socio (por ejemplo "a1") con la edad indicada.
			socio(prefijo + i, edad);
			// Se crea su jugador en el equipo con camiseta i; el arreglo empieza en 0, por eso i - 1.
			ids[i - 1] = conjunto(prefijo + i, equipo, i);
		}
		// Se devuelven todos los ids creados.
		return ids;
	}

	/**
	 * Busca un jugador por su id en la central de jugadores.
	 *
	 * @param id identificador del jugador
	 * @return el jugador, o {@code null} si no existe
	 */
	Jugador jugador(String id) {
		// Atajo para no escribir la cadena completa de llamadas en cada prueba.
		return central.getJugadores().getJugadorPorId(id);
	}

	/**
	 * Construye un turno de 24 horas con {@code true} entre dos horas (ambas incluidas) y {@code false} en el resto.
	 * <p>
	 * El sistema representa el turno de un empleado como un arreglo de 24 {@code Boolean}, uno por hora del día.
	 *
	 * @param desde primera hora del turno (0 a 23)
	 * @param hasta última hora del turno, incluida
	 * @return el arreglo de 24 posiciones con el turno
	 */
	static Boolean[] horas(int desde, int hasta) {
		// Se usa Boolean (clase envoltorio) y no boolean porque así lo espera el sistema.
		Boolean[] turno = new Boolean[24];
		// Se recorre cada hora del día.
		for (int h = 0; h < 24; h++) {
			// La expresión booleana es true solo si h está dentro del rango [desde, hasta].
			turno[h] = h >= desde && h <= hasta;
		}
		// Se devuelve el turno armado.
		return turno;
	}

	/**
	 * Convierte una lista de ids en un arreglo, porque varios métodos del sistema reciben {@code String[]}.
	 *
	 * @param lista lista de ids
	 * @return arreglo con los mismos ids en el mismo orden
	 */
	static String[] ids(List<String> lista) {
		// toArray(new String[0]) crea un arreglo de String del tamaño de la lista y lo llena con sus elementos.
		return lista.toArray(new String[0]);
	}
}

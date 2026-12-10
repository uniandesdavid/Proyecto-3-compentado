// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// File representa un archivo o carpeta del disco (API clásica java.io); aquí se usa para comprobar y crear carpetas.
import java.io.File;
// List es la interfaz de listas de Java.
import java.util.List;

// Fachada del modelo, que se pasa a cada persistencia.
import controladores.CentralClubSeneca;
// Excepción propia para los errores de lectura/escritura.
import excepciones.PersistenciaException;

/**
 * Coordina el guardado y la carga de toda la sesión del club.
 * <p>
 * Responsabilidad: conocer la carpeta de datos y la lista de todas las persistencias
 * (una por archivo .json), y recorrerlas en el orden correcto para guardar o cargar todo.
 * <p>
 * Papel en el diseño: punto de entrada de la capa de persistencia. La usa
 * {@code CentralClubSeneca}, que la crea con la carpeta de datos y llama a
 * {@link #cargarSesion} al iniciar y a {@link #guardarSesion} al guardar.
 * <p>
 * Concepto de POO: composición y polimorfismo. Tiene una lista de objetos
 * {@link Persistencia} (clase abstracta) y llama a {@code guardar}/{@code cargar} sin
 * saber qué subclase concreta es cada uno; Java ejecuta la versión de cada subclase.
 */
public class CentralPersistencia {

	// Ruta de la carpeta donde están (o se crearán) los archivos .json.
	private String directorio;
	// Lista de todas las persistencias, una por archivo, en el orden en que se guardan y cargan.
	private List<Persistencia> persistencias;

	/**
	 * Crea la central de persistencia para una carpeta de datos.
	 *
	 * @param directorio ruta de la carpeta donde se guardan los archivos JSON
	 */
	public CentralPersistencia(String directorio) {
		// Guarda la carpeta de datos.
		this.directorio = directorio;
		// List.of crea una lista inmutable (no se pueden agregar ni quitar elementos) con todas las persistencias.
		// El orden importa al cargar: primero usuarios, tiendas e instalaciones, porque las reservas, jugadores,
		// equipos, competencias, partidos, entrenamientos, el club y los torneos hacen referencia a ellos.
		this.persistencias = List.of(new PersistenciaUsuarios(), new PersistenciaTiendas(), new PersistenciaInstalaciones(),
				new PersistenciaReservas(), new PersistenciaJugadores(), new PersistenciaEquipos(), new PersistenciaCompetencias(),
				new PersistenciaPartidos(), new PersistenciaEntrenamientos(), new PersistenciaClub(), new PersistenciaTorneos());
	}

	/**
	 * Guarda todos los datos del club, un archivo JSON por persistencia.
	 *
	 * @param club fachada del modelo con los datos a guardar
	 * @throws PersistenciaException si no se puede crear la carpeta o escribir algún archivo
	 */
	public void guardarSesion(CentralClubSeneca club) throws PersistenciaException {
		// Asegura que exista la carpeta de datos antes de escribir en ella.
		crearDirectorio();
		// for-each: recorre cada persistencia de la lista.
		for (Persistencia persistencia : persistencias) {
			// Llamada polimórfica: se ejecuta el guardar() de la subclase concreta (usuarios, tiendas...).
			persistencia.guardar(rutaArchivo(persistencia), club);
		}
	}

	/**
	 * Carga todos los datos del club desde los archivos JSON que existan.
	 * Si la carpeta no existe no hace nada (el club empieza vacío), y salta los archivos que falten.
	 *
	 * @param club fachada del modelo donde se registran los datos leídos
	 * @throws PersistenciaException si algún archivo existe pero no se puede leer o tiene datos inválidos
	 */
	public void cargarSesion(CentralClubSeneca club) throws PersistenciaException {
		// File.isDirectory devuelve true solo si la ruta existe y es una carpeta.
		if (!new File(directorio).isDirectory()) {
			// No hay datos guardados todavía: se sale sin cargar nada.
			return;
		}
		// Recorre las persistencias en el orden de la lista, para que las referencias ya existan al cargarse.
		for (Persistencia persistencia : persistencias) {
			// Arma la ruta completa del archivo de esta persistencia.
			String ruta = rutaArchivo(persistencia);
			// File.isFile devuelve true solo si la ruta existe y es un archivo normal; si falta, se omite.
			if (new File(ruta).isFile()) {
				// Llamada polimórfica al cargar() de la subclase concreta.
				persistencia.cargar(ruta, club);
			}
		}
	}

	/**
	 * Devuelve la carpeta de datos.
	 *
	 * @return la ruta de la carpeta de datos
	 */
	public String getDirectorio() {
		return directorio;
	}

	/**
	 * Cambia la carpeta de datos (por ejemplo, en las pruebas para usar una carpeta temporal).
	 *
	 * @param directorio nueva ruta de la carpeta de datos
	 */
	public void setDirectorio(String directorio) {
		this.directorio = directorio;
	}

	/**
	 * Construye la ruta completa del archivo de una persistencia.
	 *
	 * @param persistencia la persistencia de la que se quiere el archivo
	 * @return la carpeta + separador + nombre del archivo
	 */
	private String rutaArchivo(Persistencia persistencia) {
		// File.separator es "/" en Linux/Mac y "\" en Windows: así la ruta funciona en cualquier sistema.
		return directorio + File.separator + persistencia.getNombreArchivo();
	}

	/**
	 * Crea la carpeta de datos si todavía no existe.
	 *
	 * @throws PersistenciaException si la carpeta no existe y no se pudo crear
	 */
	private void crearDirectorio() throws PersistenciaException {
		// Objeto File que representa la carpeta (crearlo no toca el disco).
		File carpeta = new File(directorio);
		// mkdirs crea la carpeta y las carpetas padre que falten, y devuelve false si falla.
		// Por la evaluación en cortocircuito de &&, mkdirs solo se llama si la carpeta no existe.
		if (!carpeta.isDirectory() && !carpeta.mkdirs()) {
			// Sin carpeta no se puede guardar nada: se avisa con la excepción propia.
			throw new PersistenciaException("No se pudo crear el directorio " + directorio);
		}
	}
}

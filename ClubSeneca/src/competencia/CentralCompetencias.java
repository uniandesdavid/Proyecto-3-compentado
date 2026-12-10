// Paquete del modelo que agrupa todo lo relacionado con competencias externas (ASCUN, Cerros), sus equipos y fases.
package competencia;

// ArrayList: lista dinámica basada en un arreglo que crece sola cuando se agregan elementos.
import java.util.ArrayList;
// LinkedHashMap: mapa clave -> valor que recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// List: interfaz general de listas; se usa como tipo de retorno para no atar al llamador a una implementación.
import java.util.List;

// Equipo: equipo propio del club que se inscribe en una competencia.
import equipos.Equipo;
// Estadistica: clase abstracta con las estadísticas de un jugador (goles, puntos, aces...).
import estadisticas.Estadistica;
// Excepciones propias del proyecto que se lanzan cuando una operación no se puede realizar.
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.RequisitosInscripcionException;
import excepciones.ValorInvalidoException;
// PartidoCompetencia: partido que se juega dentro de una competencia.
import partidos.PartidoCompetencia;

/**
 * Central (registro) de todas las competencias externas en las que participa el club.
 * <p>
 * Responsabilidad: crear competencias, guardarlas por su identificador y ofrecer
 * operaciones de alto nivel sobre ellas (inscribir equipos, registrar partidos,
 * consultar tabla de posiciones, goleadores y jugador destacado, cerrar la competencia).
 * Es una clase del <b>modelo</b> que funciona como "fachada" del paquete competencia:
 * los controladores (CentralClubSeneca y ControladorAdministrador) hablan con esta clase
 * en vez de manipular cada competencia directamente.
 * <p>
 * Conceptos de POO: <b>composición</b> (la central contiene y administra las competencias),
 * <b>polimorfismo</b> (guarda objetos de tipo abstracto {@link Competencia} que en realidad
 * son {@link CompetenciaASCUN} o {@link CompetenciaCerros}) y <b>encapsulamiento</b>
 * (el mapa interno es privado y solo se expone a través de métodos).
 */
public class CentralCompetencias {

	/** Competencias registradas, indexadas por su id (p. ej. "COMP-1"); conserva el orden de creación. */
	private LinkedHashMap<String, Competencia> competencias;
	/** Contador usado para generar identificadores consecutivos "COMP-n". */
	private int contador;

	/**
	 * Crea una central vacía, sin competencias.
	 */
	public CentralCompetencias() {
		// Se inicializa el mapa vacío; el contador de un int empieza en 0 por defecto.
		competencias = new LinkedHashMap<>();
	}

	/**
	 * Crea una competencia nueva del tipo indicado y la registra en la central.
	 *
	 * @param tipo                   tipo de competencia: "ASCUN" o "Cerros" (sin importar mayúsculas)
	 * @param nombre                 nombre de la competencia
	 * @param entidad                entidad organizadora
	 * @param temporada              temporada (p. ej. "2026-1")
	 * @param deporte                deporte que se juega
	 * @param categoria              categoría de los equipos (p. ej. "Libre", "Sub-20")
	 * @param formato                descripción del formato de juego
	 * @param nominaMinima           número mínimo de jugadores que debe tener la nómina de un equipo
	 * @param equivalenciaSuspension número de amonestaciones que equivale a una suspensión
	 * @throws ValorInvalidoException si el tipo no es ASCUN ni Cerros
	 */
	public void crearCompetencia(String tipo, String nombre, String entidad, String temporada, String deporte, String categoria,
			String formato, int nominaMinima, int equivalenciaSuspension) throws ValorInvalidoException {
		// Se reserva primero un id único para la nueva competencia.
		String id = generarId();
		// equalsIgnoreCase compara dos textos sin distinguir mayúsculas de minúsculas ("ascun" == "ASCUN").
		if (tipo.equalsIgnoreCase("ASCUN")) {
			// Se crea una subclase concreta (CompetenciaASCUN) y se guarda como Competencia: polimorfismo.
			agregarCompetencia(new CompetenciaASCUN(id, nombre, entidad, temporada, deporte, categoria, formato, nominaMinima,
					equivalenciaSuspension));
		} else if (tipo.equalsIgnoreCase("Cerros")) {
			// Lo mismo para la otra subclase concreta, CompetenciaCerros.
			agregarCompetencia(new CompetenciaCerros(id, nombre, entidad, temporada, deporte, categoria, formato, nominaMinima,
					equivalenciaSuspension));
		} else {
			// Cualquier otro tipo es un dato inválido: se avisa al llamador con una excepción comprobada.
			throw new ValorInvalidoException("El tipo de competencia debe ser ASCUN o Cerros");
		}
	}

	/**
	 * Registra una competencia ya construida (lo usa, por ejemplo, la persistencia al cargar datos).
	 * Si ya existía otra con el mismo id, la reemplaza.
	 *
	 * @param competencia competencia que se agrega
	 */
	public void agregarCompetencia(Competencia competencia) {
		// Map.put guarda el par (id, competencia); si la clave ya existía, sobrescribe el valor anterior.
		competencias.put(competencia.getIdCompetencia(), competencia);
	}

	/**
	 * Inscribe un equipo del club en una competencia con la nómina de jugadores indicada.
	 *
	 * @param equipo        equipo del club que se inscribe
	 * @param idCompetencia id de la competencia
	 * @param nomina        ids de los jugadores que el equipo presenta para la competencia
	 * @throws ElementoNoEncontradoException  si no existe la competencia
	 * @throws RequisitosInscripcionException si el equipo no cumple deporte, categoría o nómina mínima
	 * @throws ElementoDuplicadoException     si el equipo ya estaba inscrito
	 */
	public void inscribirEquipoACompetencia(Equipo equipo, String idCompetencia, String[] nomina)
			throws ElementoNoEncontradoException, RequisitosInscripcionException, ElementoDuplicadoException {
		// Se busca la competencia (o se lanza excepción) y se delega la inscripción en ella.
		buscarCompetencia(idCompetencia).inscribirEquipo(equipo, nomina);
	}

	/**
	 * Devuelve la competencia con el id dado.
	 *
	 * @param idCompetencia id de la competencia
	 * @return la competencia, o {@code null} si no existe
	 */
	public Competencia getCompetencia(String idCompetencia) {
		// Map.get devuelve el valor asociado a la clave, o null si la clave no está.
		return competencias.get(idCompetencia);
	}

	/**
	 * Devuelve todas las competencias en orden de creación.
	 *
	 * @return una lista nueva (copia) con las competencias; modificarla no afecta a la central
	 */
	public List<Competencia> getCompetencias() {
		// values() da una vista de los valores del mapa; new ArrayList<>(...) la copia en una lista independiente.
		return new ArrayList<>(competencias.values());
	}

	/**
	 * Agrega un partido a una competencia.
	 *
	 * @param idCompetencia id de la competencia
	 * @param partido       partido que se registra
	 * @throws ElementoNoEncontradoException si no existe la competencia
	 */
	public void registrarPartido(String idCompetencia, PartidoCompetencia partido) throws ElementoNoEncontradoException {
		// Se localiza la competencia y se le añade el partido a su lista.
		buscarCompetencia(idCompetencia).agregarPartido(partido);
	}

	/**
	 * Devuelve la tabla de posiciones de una competencia. Si la competencia es ASCUN y se
	 * indica un grupo, la tabla se limita a los equipos de ese grupo.
	 *
	 * @param idCompetencia id de la competencia
	 * @param nombreGrupo   nombre del grupo (solo aplica a ASCUN; puede ser {@code null})
	 * @return equipos ordenados de mejor a peor posición
	 * @throws ElementoNoEncontradoException si no existe la competencia
	 */
	public List<EquipoCompetencia> getTablaPosiciones(String idCompetencia, String nombreGrupo) throws ElementoNoEncontradoException {
		// Se obtiene la competencia o se lanza la excepción si no existe.
		Competencia competencia = buscarCompetencia(idCompetencia);
		// Pattern matching con instanceof: si es CompetenciaASCUN, la variable "ascun" ya queda con ese tipo (sin cast manual).
		if (competencia instanceof CompetenciaASCUN ascun) {
			// Solo ASCUN tiene grupos, por eso se llama a su versión que recibe el nombre del grupo.
			return ascun.getTablaPosiciones(nombreGrupo);
		}
		// Para cualquier otra competencia se usa la tabla general.
		return competencia.getTablaPosiciones();
	}

	/**
	 * Devuelve las estadísticas acumuladas de los jugadores de una competencia, ordenadas de
	 * mayor a menor según su valor principal (goles, puntos, sets...).
	 *
	 * @param idCompetencia id de la competencia
	 * @return lista de estadísticas ordenada
	 * @throws ElementoNoEncontradoException si no existe la competencia
	 */
	public List<Estadistica> getGoleadores(String idCompetencia) throws ElementoNoEncontradoException {
		// Se delega en la competencia, que es la que acumula las estadísticas.
		return buscarCompetencia(idCompetencia).getGoleadores();
	}

	/**
	 * Devuelve el usuario del jugador con mejor estadística principal de la competencia.
	 *
	 * @param idCompetencia id de la competencia
	 * @return username del jugador destacado, o {@code null} si aún no hay estadísticas
	 * @throws ElementoNoEncontradoException si no existe la competencia
	 */
	public String getJugadorDestacado(String idCompetencia) throws ElementoNoEncontradoException {
		// Se delega en la competencia correspondiente.
		return buscarCompetencia(idCompetencia).getJugadorDestacado();
	}

	/**
	 * Marca una competencia como cerrada (terminada).
	 *
	 * @param idCompetencia id de la competencia
	 * @throws ElementoNoEncontradoException si no existe la competencia
	 */
	public void cerrarCompetencia(String idCompetencia) throws ElementoNoEncontradoException {
		// setCerrado pone la bandera "cerrado" de la competencia en true.
		buscarCompetencia(idCompetencia).setCerrado();
	}

	/**
	 * Busca una competencia y, a diferencia de {@link #getCompetencia(String)}, lanza una
	 * excepción en vez de devolver {@code null} cuando no existe.
	 *
	 * @param idCompetencia id buscado
	 * @return la competencia encontrada
	 * @throws ElementoNoEncontradoException si no hay ninguna competencia con ese id
	 */
	private Competencia buscarCompetencia(String idCompetencia) throws ElementoNoEncontradoException {
		// Se reutiliza el getter público, que puede devolver null.
		Competencia competencia = getCompetencia(idCompetencia);
		// Si no se encontró, se convierte el null en una excepción con un mensaje claro para el usuario.
		if (competencia == null) {
			throw new ElementoNoEncontradoException("No existe la competencia " + idCompetencia);
		}
		// Si existe, se devuelve.
		return competencia;
	}

	/**
	 * Genera un identificador "COMP-n" que todavía no esté en uso.
	 *
	 * @return un id libre
	 */
	private String generarId() {
		// Variable donde se construye el candidato a id.
		String id;
		// do-while: se ejecuta al menos una vez; ++contador incrementa el contador antes de usarlo.
		do {
			id = "COMP-" + (++contador);
			// containsKey comprueba si el id ya existe (p. ej. porque se cargó de un archivo); si existe, se prueba el siguiente.
		} while (competencias.containsKey(id));
		// Se devuelve el primer id que no estaba ocupado.
		return id;
	}
}

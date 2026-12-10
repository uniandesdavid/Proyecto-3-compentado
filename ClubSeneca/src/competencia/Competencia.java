// Paquete del modelo de competencias externas.
package competencia;
// ArrayList: lista dinámica que crece sola.
import java.util.ArrayList;
// Arrays: utilidades estáticas para arreglos (asList, copyOf, stream...).
import java.util.Arrays;
// Comparator: objeto que define cómo ordenar elementos; se combina con métodos como reversed() y thenComparing().
import java.util.Comparator;
// HashMap: mapa clave -> valor sin orden garantizado, con búsqueda muy rápida.
import java.util.HashMap;
// List y Map: interfaces generales de listas y mapas.
import java.util.List;
import java.util.Map;

// Equipo del club que se inscribe.
import equipos.Equipo;
// Estadísticas de un jugador, que se acumulan durante la competencia.
import estadisticas.Estadistica;
// Excepciones propias del proyecto.
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.MarcadorInvalidoException;
import excepciones.RequisitosInscripcionException;
// Partido jugado dentro de la competencia.
import partidos.PartidoCompetencia;
/**
 * Competencia externa en la que participan equipos del club y equipos de afuera.
 * <p>
 * Responsabilidad (modelo): guardar los datos de la competencia (entidad, temporada,
 * deporte, categoría...), sus equipos participantes, sus partidos y las estadísticas
 * acumuladas de cada jugador; validar inscripciones, sumar puntos por resultado y calcular
 * la tabla de posiciones, los goleadores y el jugador destacado.
 * <p>
 * Reglas de dominio:
 * <ul>
 * <li>Un equipo del club solo se inscribe si coincide en deporte y categoría, presenta al
 * menos {@code nominaMinima} jugadores y todos pertenecen al equipo.</li>
 * <li>Victoria = 3 puntos, empate = 1, derrota = 0. Solo el fútbol admite empates.</li>
 * <li>En la tabla, a igualdad de puntos desempata el enfrentamiento directo.</li>
 * </ul>
 * <p>
 * Conceptos de POO: es una <b>clase abstracta</b> ({@code abstract}): no se puede crear con
 * {@code new Competencia(...)}, solo a través de sus subclases {@link CompetenciaASCUN} y
 * {@link CompetenciaCerros}, que heredan todo este comportamiento común. Sus atributos son
 * {@code protected} para que las subclases puedan leerlos directamente.
 * La administran {@link CentralCompetencias}, los controladores y la persistencia.
 */
public abstract class Competencia {

	/** Identificador único (p. ej. "COMP-1"). */
	protected String idCompetencia;
	/** Nombre de la competencia. */
	protected String nombre;
	/** Entidad que organiza la competencia. */
	protected String entidad;
	/** Temporada en que se juega. */
	protected String temporada;
	/** Deporte de la competencia (decide el tipo de estadística y si se permiten empates). */
	protected String deporte;
	/** Categoría de los equipos admitidos. */
	protected String categoria;
	/** Texto que describe el formato de juego. */
	protected String formato;
	/** Indica si la competencia ya terminó; se usa el tipo envoltorio Boolean (objeto) en vez de boolean. */
	protected Boolean cerrado;
	/** Número mínimo de jugadores en la nómina de un equipo del club. */
	protected int nominaMinima;
	/** Número de amonestaciones que equivale a una suspensión. */
	protected int equivalenciaSuspension;
	/** Equipos participantes (propios y de afuera) indexados por su id dentro de la competencia. */
	protected Map<String, EquipoCompetencia> equiposParticipantes;
	/** Partidos de la competencia, en el orden en que se registraron. */
	protected List<PartidoCompetencia> partidos;
	/** Estadística acumulada de cada jugador, indexada por su username/id. */
	protected Map<String, Estadistica> estadisticasAcumuladas;

	/**
	 * Inicializa los datos comunes de cualquier competencia. Solo lo llaman las subclases con
	 * {@code super(...)} porque la clase es abstracta.
	 *
	 * @param idCompetencia          identificador único
	 * @param nombre                 nombre
	 * @param entidad                entidad organizadora
	 * @param temporada              temporada
	 * @param deporte                deporte
	 * @param categoria              categoría
	 * @param formato                descripción del formato
	 * @param nominaMinima           mínimo de jugadores por nómina
	 * @param equivalenciaSuspension amonestaciones que equivalen a una suspensión
	 */
	public Competencia(String idCompetencia, String nombre, String entidad, String temporada, String deporte, String categoria,
			String formato, int nominaMinima, int equivalenciaSuspension) {
		// "this.x = x" copia cada parámetro en el atributo del mismo nombre (this distingue el atributo del parámetro).
		this.idCompetencia = idCompetencia;
		this.nombre = nombre;
		this.entidad = entidad;
		this.temporada = temporada;
		this.deporte = deporte;
		this.categoria = categoria;
		this.formato = formato;
		this.nominaMinima = nominaMinima;
		this.equivalenciaSuspension = equivalenciaSuspension;
		// Toda competencia nueva empieza abierta.
		this.cerrado = false;
		// Colecciones vacías, listas para llenarse.
		this.equiposParticipantes = new HashMap<>();
		this.partidos = new ArrayList<>();
		this.estadisticasAcumuladas = new HashMap<>();
	}

	/**
	 * Inscribe a un equipo del club con su nómina, tras validar los requisitos.
	 *
	 * @param equipo equipo del club
	 * @param nomina ids de los jugadores presentados
	 * @throws RequisitosInscripcionException si no cumple deporte, categoría o nómina
	 * @throws ElementoDuplicadoException     si el equipo ya estaba inscrito
	 */
	public void inscribirEquipo(Equipo equipo, String[] nomina) throws RequisitosInscripcionException, ElementoDuplicadoException {
		// Primero se comprueban las reglas de inscripción; "!" niega el resultado.
		if (!verificarRequisitosInscripcion(equipo, nomina)) {
			// Se lanza una excepción con un mensaje que explica todos los requisitos.
			throw new RequisitosInscripcionException("El equipo " + equipo.getNombre() + " no cumple los requisitos: deporte "
					+ deporte + ", categoría " + categoria + ", nómina mínima " + nominaMinima + " jugadores del equipo");
		}
		// containsKey evita inscribir dos veces el mismo equipo.
		if (equiposParticipantes.containsKey(equipo.getIdEquipo())) {
			throw new ElementoDuplicadoException("El equipo ya está inscrito en " + nombre);
		}
		// Se envuelve el Equipo en un EquipoPropioCompetencia (subclase de EquipoCompetencia) y se registra.
		agregarEquipoParticipante(new EquipoPropioCompetencia(equipo, nomina));
	}

	/**
	 * Comprueba si un equipo cumple los requisitos de inscripción.
	 *
	 * @param equipo equipo del club
	 * @param nomina ids de los jugadores presentados
	 * @return {@code true} si coincide deporte y categoría, la nómina alcanza el mínimo y
	 *         todos los jugadores de la nómina pertenecen al equipo
	 */
	public Boolean verificarRequisitosInscripcion(Equipo equipo, String[] nomina) {
		// Las cuatro condiciones se unen con && (y lógico): basta que una falle para devolver false.
		// containsAll comprueba que la lista de jugadores del equipo contenga todos los de la nómina.
		return equipo.getCategoria().equalsIgnoreCase(categoria) && equipo.getDeporte().equalsIgnoreCase(deporte)
				&& nomina.length >= nominaMinima && Arrays.asList(equipo.getJugadoresIds()).containsAll(Arrays.asList(nomina));
	}

	/**
	 * Agrega un equipo de afuera (rival que no es del club), identificado por su nombre.
	 *
	 * @param nombre nombre del equipo de afuera (también será su id en la competencia)
	 * @throws ElementoDuplicadoException si ya hay un equipo con ese nombre/id
	 */
	public void agregarEquipoAfuera(String nombre) throws ElementoDuplicadoException {
		// Aquí el parámetro "nombre" oculta al atributo "nombre": se refiere al nombre del equipo.
		if (equiposParticipantes.containsKey(nombre)) {
			throw new ElementoDuplicadoException("Ya existe el equipo " + nombre + " en la competencia");
		}
		// Se crea la otra subclase de EquipoCompetencia y se registra.
		agregarEquipoParticipante(new EquipoAfueraCompetencia(nombre));
	}

	/**
	 * Registra un equipo participante (propio o de afuera) sin validaciones.
	 *
	 * @param equipo equipo a registrar
	 */
	public void agregarEquipoParticipante(EquipoCompetencia equipo) {
		// Se guarda bajo su id; el tipo del parámetro es la clase abstracta, así acepta ambas subclases (polimorfismo).
		equiposParticipantes.put(equipo.getEquipoCompetenciaId(), equipo);
	}

	/**
	 * @param idEquipoCompetencia id del equipo dentro de la competencia
	 * @return el equipo participante, o {@code null} si no participa
	 */
	public EquipoCompetencia getEquipoParticipante(String idEquipoCompetencia) {
		// Map.get devuelve null si la clave no existe.
		return equiposParticipantes.get(idEquipoCompetencia);
	}

	/**
	 * @return una copia en lista de todos los equipos participantes
	 */
	public List<EquipoCompetencia> getEquiposParticipantes() {
		// Se copia para que quien llame no pueda modificar el mapa interno.
		return new ArrayList<>(equiposParticipantes.values());
	}

	/**
	 * Agrega un partido a la competencia.
	 *
	 * @param partido partido a agregar
	 */
	public void agregarPartido(PartidoCompetencia partido) {
		// List.add añade el elemento al final de la lista.
		partidos.add(partido);
	}

	/**
	 * @return la lista de partidos (la lista original, no una copia)
	 */
	public List<PartidoCompetencia> getPartidos() {
		return partidos;
	}

	/**
	 * Registra el marcador de un partido y suma a cada equipo los puntos que le corresponden.
	 * Las subclases pueden sobrescribirlo para añadir reglas (ver {@link CompetenciaASCUN}).
	 *
	 * @param idPartido        id del partido
	 * @param puntuacionPropio marcador del equipo propio
	 * @param puntuacionAfuera marcador del equipo de afuera
	 * @throws ElementoNoEncontradoException si el partido no es de esta competencia
	 * @throws MarcadorInvalidoException     si hay empate en un deporte distinto al fútbol
	 */
	public void registrarResultado(String idPartido, int puntuacionPropio, int puntuacionAfuera)
			throws ElementoNoEncontradoException, MarcadorInvalidoException {
		// Se busca el partido o se lanza ElementoNoEncontradoException.
		PartidoCompetencia partido = buscarPartido(idPartido);
		// String.matches prueba una expresión regular: "(?i)" ignora mayúsculas y "[uú]" acepta "futbol" o "fútbol".
		if (puntuacionPropio == puntuacionAfuera && !deporte.matches("(?i)f[uú]tbol")) {
			// Un empate solo es válido en fútbol.
			throw new MarcadorInvalidoException("En " + deporte + " no hay empates");
		}
		// Cada equipo suma los puntos según su marcador a favor y en contra.
		partido.getEquipoPropio().sumarPuntos(calcularPuntos(puntuacionPropio, puntuacionAfuera));
		partido.getEquipoAfuera().sumarPuntos(calcularPuntos(puntuacionAfuera, puntuacionPropio));
	}

	/**
	 * Busca un partido de la competencia por su id. Es {@code protected}: lo usan esta clase
	 * y sus subclases, pero no el resto del programa.
	 *
	 * @param idPartido id del partido
	 * @return el partido
	 * @throws ElementoNoEncontradoException si no hay ningún partido con ese id
	 */
	protected PartidoCompetencia buscarPartido(String idPartido) throws ElementoNoEncontradoException {
		// Búsqueda lineal: se recorre la lista hasta encontrar el id.
		for (PartidoCompetencia partido : partidos) {
			// equals compara el contenido de los textos (== compararía si son el mismo objeto).
			if (partido.getIdPartido().equals(idPartido)) {
				return partido;
			}
		}
		// Si el bucle termina sin encontrarlo, se lanza la excepción.
		throw new ElementoNoEncontradoException("El partido " + idPartido + " no es de la competencia " + nombre);
	}

	/**
	 * Calcula los puntos de un equipo según su marcador.
	 *
	 * @param favor  goles/puntos anotados por el equipo
	 * @param contra goles/puntos recibidos
	 * @return 3 si gana, 1 si empata, 0 si pierde
	 */
	private int calcularPuntos(int favor, int contra) {
		// Victoria.
		if (favor > contra) {
			return 3;
		}
		// Ternario: empate vale 1, derrota vale 0.
		return favor == contra ? 1 : 0;
	}

	/**
	 * Suma la estadística de un partido a la estadística acumulada del jugador en la
	 * competencia y actualiza el "jugador con más puntos" de su equipo.
	 *
	 * @param estadistica estadística de un jugador en un partido
	 */
	public void acumularEstadistica(Estadistica estadistica) {
		// El jugador se identifica por su username.
		String idJugador = estadistica.getUsuarioUsername();
		// computeIfAbsent: si el jugador no tiene estadística acumulada, la crea con la lambda (id -> ...) y la guarda;
		// si ya la tenía, la devuelve. Estadistica.crear elige la subclase según el deporte (método fábrica).
		Estadistica acumulada = estadisticasAcumuladas.computeIfAbsent(idJugador, id -> Estadistica.crear(deporte, id));
		// sumar es abstracto en Estadistica: cada subclase suma sus propios campos (polimorfismo).
		acumulada.sumar(estadistica);
		// Se busca el equipo propio donde está inscrito el jugador.
		for (EquipoCompetencia equipo : equiposParticipantes.values()) {
			// Pattern matching: si el equipo es EquipoPropioCompetencia, queda disponible como "propio" y se pregunta si inscribe al jugador.
			if (equipo instanceof EquipoPropioCompetencia propio && propio.estaInscrito(idJugador)) {
				// Se informa el nuevo total del jugador para que el equipo actualice su máximo anotador.
				propio.registrarPuntosJugador(idJugador, acumulada.getValorPrincipal());
			}
		}
	}

	/**
	 * Indica si un jugador está inscrito en la nómina de algún equipo del club en esta competencia.
	 *
	 * @param idJugador id del jugador
	 * @return {@code true} si puede jugar en la competencia
	 */
	public Boolean jugadorPuedeJugar(String idJugador) {
		// Se recorren los equipos participantes.
		for (EquipoCompetencia equipo : equiposParticipantes.values()) {
			// Solo los equipos propios tienen nómina; pattern matching evita el cast manual.
			if (equipo instanceof EquipoPropioCompetencia propio && propio.estaInscrito(idJugador)) {
				return true;
			}
		}
		// No apareció en ninguna nómina.
		return false;
	}

	/**
	 * Calcula la tabla de posiciones: primero por puntos (de mayor a menor) y, en caso de
	 * empate, por la diferencia de marcador en los enfrentamientos directos.
	 *
	 * @return lista nueva con los equipos ordenados
	 */
	public List<EquipoCompetencia> getTablaPosiciones() {
		// Copia de los equipos para poder ordenarla sin tocar el mapa.
		List<EquipoCompetencia> tabla = new ArrayList<>(equiposParticipantes.values());
		// Comparator.comparingInt(EquipoCompetencia::getPuntos) ordena por puntos (referencia a método "::");
		// reversed() invierte el orden para que el de más puntos quede primero;
		// thenComparing(...) define el desempate con una lambda que recibe dos equipos.
		// Se pasa (otro, equipo) invertido para que gane quien tenga diferencia positiva contra el otro.
		tabla.sort(Comparator.comparingInt(EquipoCompetencia::getPuntos).reversed()
				.thenComparing((equipo, otro) -> enfrentamientoDirecto(otro, equipo)));
		// Tabla ordenada.
		return tabla;
	}

	/**
	 * Calcula la diferencia de marcador acumulada de {@code equipo} contra {@code rival} en
	 * los partidos cerrados entre ambos.
	 *
	 * @param equipo equipo desde cuyo punto de vista se calcula
	 * @param rival  equipo rival
	 * @return diferencia total (positiva si {@code equipo} anotó más)
	 */
	private int enfrentamientoDirecto(EquipoCompetencia equipo, EquipoCompetencia rival) {
		// Acumulador de la diferencia.
		int diferencia = 0;
		// Se revisan todos los partidos de la competencia.
		for (PartidoCompetencia partido : partidos) {
			// Diferencia del partido vista desde el equipo propio (local).
			int propio = partido.getPuntuacionEquipoPropio() - partido.getPuntuacionEquipoAfuera();
			// Boolean.TRUE.equals(x) es una forma segura de preguntar "x es true" aunque x sea null.
			if (!Boolean.TRUE.equals(partido.getCerrado())) {
				// continue salta al siguiente partido: los no cerrados no cuentan.
				continue;
			}
			// "==" compara referencias: se pregunta si son exactamente los mismos objetos equipo.
			if (partido.getEquipoPropio() == equipo && partido.getEquipoAfuera() == rival) {
				// El equipo jugó como propio: la diferencia se suma tal cual.
				diferencia += propio;
			} else if (partido.getEquipoPropio() == rival && partido.getEquipoAfuera() == equipo) {
				// El equipo jugó como visitante: la diferencia se resta (se invierte el punto de vista).
				diferencia -= propio;
			}
		}
		// Diferencia total entre ambos.
		return diferencia;
	}

	/**
	 * Devuelve las estadísticas acumuladas ordenadas de mayor a menor por su valor principal.
	 *
	 * @return lista nueva de estadísticas
	 */
	public List<Estadistica> getGoleadores() {
		// Copia de los valores del mapa.
		List<Estadistica> goleadores = new ArrayList<>(estadisticasAcumuladas.values());
		// Se ordena por getValorPrincipal (goles, puntos, sets...) de forma descendente con reversed().
		goleadores.sort(Comparator.comparingInt(Estadistica::getValorPrincipal).reversed());
		// Lista ordenada.
		return goleadores;
	}

	/**
	 * @return username del jugador con mejor estadística principal, o {@code null} si no hay datos
	 */
	public String getJugadorDestacado() {
		// Se reutiliza el ranking de goleadores.
		List<Estadistica> goleadores = getGoleadores();
		// isEmpty() indica si la lista no tiene elementos; si hay, el primero (get(0)) es el mejor.
		return goleadores.isEmpty() ? null : goleadores.get(0).getUsuarioUsername();
	}

	/**
	 * Marca la competencia como cerrada.
	 */
	public void setCerrado() {
		cerrado = true;
	}

	/** @return id de la competencia */
	public String getIdCompetencia() {
		return idCompetencia;
	}

	/** @return nombre de la competencia */
	public String getNombre() {
		return nombre;
	}

	/** @return entidad organizadora */
	public String getEntidad() {
		return entidad;
	}

	/** @return temporada */
	public String getTemporada() {
		return temporada;
	}

	/** @return deporte */
	public String getDeporte() {
		return deporte;
	}

	/** @return categoría */
	public String getCategoria() {
		return categoria;
	}

	/** @return descripción del formato */
	public String getFormato() {
		return formato;
	}

	/** @return {@code true} si la competencia está cerrada */
	public Boolean getCerrado() {
		return cerrado;
	}

	/** @return nómina mínima exigida */
	public int getNominaMinima() {
		return nominaMinima;
	}

	/** @return amonestaciones que equivalen a una suspensión */
	public int getEquivalenciaSuspension() {
		return equivalenciaSuspension;
	}

	/**
	 * Representación en texto de la competencia, usada en listados.
	 *
	 * @return datos separados por " | " y "CERRADA" al final si ya terminó
	 */
	@Override
	public String toString() {
		// Se concatenan los datos; el ternario añade " | CERRADA" solo si cerrado es true (Boolean se desenvuelve a boolean).
		return idCompetencia + " | " + nombre + " | " + entidad + " | " + temporada + " | " + deporte + " " + categoria + " | "
				+ formato + (cerrado ? " | CERRADA" : "");
	}
}

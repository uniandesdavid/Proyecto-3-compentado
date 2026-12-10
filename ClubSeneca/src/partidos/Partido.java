// Paquete "partidos": modelo de los partidos del club (internos, de competencia externa,
// de práctica y de torneo) y la central que los programa y registra sus resultados.
package partidos;

// LocalDateTime: fecha y hora juntas (p. ej. 2026-05-10T18:00), momento en que se juega el partido.
import java.time.LocalDateTime;
// ArrayList / List: listas para guardar estadísticas y amonestaciones.
import java.util.ArrayList;
import java.util.List;

// Amonestación (tarjeta, falta...) recibida por un jugador en el partido.
import amonestaciones.Amonestacion;
// Estadística de un jugador en el partido (goles, puntos, aces... según el deporte).
import estadisticas.Estadistica;
// Jugador: se usa para calcular el resultado del partido desde el punto de vista de un jugador.
import jugadores.Jugador;

/**
 * Clase base de todos los partidos del club (capa de modelo).
 * <p>
 * Guarda lo común a cualquier partido: identificador, fecha y hora, deporte, categoría,
 * si ya está <b>cerrado</b> (tiene resultado registrado), las <b>estadísticas</b> de los
 * jugadores y las <b>amonestaciones</b>. Sus subclases añaden cómo se representa el
 * marcador y quién juega:
 * <ul>
 * <li>{@link PartidoInterno}: dos equipos del club entre sí;</li>
 * <li>{@link PartidoCompetencia}: un equipo del club contra un rival externo en una competencia;</li>
 * <li>{@link PartidoPractica}: partido amistoso de deporte individual nacido de una reserva;</li>
 * <li>{@link PartidoTorneo}: enfrentamiento dentro de un torneo del club.</li>
 * </ul>
 * Cómo se registran los resultados: en partidos interno/competencia se fija un marcador
 * numérico y se cierra (lo coordina {@link Partidos#registrarMarcador}); en práctica el
 * resultado sale de las estadísticas; en torneo el marcador cierra el partido directamente.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> con un método abstracto
 * ({@link #getTipoCompetencia()}); <b>métodos plantilla</b> {@link #getEncabezado()} y
 * {@link #getDetalle()} que las subclases combinan en su {@link #getResumen()}
 * <b>sobrescrito</b>; métodos con implementación por defecto
 * ({@link #getResultadoParaEquipo(String)}, {@link #getResultadoParaJugador(Jugador)}) que
 * cada subclase redefine solo si tiene sentido (<b>polimorfismo</b>).
 * <p>
 * La usan {@link Partidos}, los controladores, las gráficas/estadísticas (por fechas y tipo)
 * y la persistencia.
 */
public abstract class Partido {

	/** Identificador único del partido, p. ej. "PAR-4". */
	protected String idPartido;
	/** Fecha y hora del partido. */
	protected LocalDateTime fecha;
	/** Deporte o disciplina (fútbol, baloncesto, tenis...). */
	protected String deporte;
	/** Categoría (juvenil, senior, "Práctica"...). */
	protected String categoria;
	/** true cuando el partido ya tiene su resultado registrado y no admite otro. */
	protected Boolean cerrado;
	/** Estadísticas individuales registradas en este partido. */
	protected List<Estadistica> estadisticas;
	/** Amonestaciones registradas en este partido. */
	protected List<Amonestacion> amonestaciones;

	/**
	 * Inicializa los datos comunes de un partido abierto (sin resultado). Solo lo llaman
	 * las subclases con {@code super(...)}, porque la clase es abstracta.
	 *
	 * @param idPartido identificador único
	 * @param fecha fecha y hora del partido
	 * @param deporte deporte o disciplina
	 * @param categoria categoría del partido
	 */
	public Partido(String idPartido, LocalDateTime fecha, String deporte, String categoria) {
		this.idPartido = idPartido;
		this.fecha = fecha;
		this.deporte = deporte;
		this.categoria = categoria;
		// Un partido nuevo todavía no tiene resultado.
		this.cerrado = false;
		// Listas vacías donde se irán añadiendo estadísticas y amonestaciones.
		this.estadisticas = new ArrayList<>();
		this.amonestaciones = new ArrayList<>();
	}

	/**
	 * Devuelve el identificador del partido.
	 *
	 * @return el ID
	 */
	public String getIdPartido() {
		return idPartido;
	}

	/**
	 * Devuelve la fecha y hora del partido.
	 *
	 * @return la fecha y hora
	 */
	public LocalDateTime getFecha() {
		return fecha;
	}

	/**
	 * Devuelve el deporte del partido.
	 *
	 * @return el deporte
	 */
	public String getDeporte() {
		return deporte;
	}

	/**
	 * Devuelve la categoría del partido.
	 *
	 * @return la categoría
	 */
	public String getCategoria() {
		return categoria;
	}

	/**
	 * Indica si el partido ya tiene resultado.
	 *
	 * @return {@code true} si está cerrado
	 */
	public Boolean getCerrado() {
		return cerrado;
	}

	/**
	 * Marca el partido como cerrado (con resultado). No recibe parámetro: solo puede cerrarse,
	 * nunca volver a abrirse.
	 */
	public void setCerrado() {
		cerrado = true;
	}

	/**
	 * Añade la estadística de un jugador a este partido.
	 *
	 * @param estadistica estadística a añadir
	 */
	public void agregarEstadistica(Estadistica estadistica) {
		estadisticas.add(estadistica);
	}

	/**
	 * Devuelve las estadísticas del partido (la lista real, sin copia).
	 *
	 * @return lista de estadísticas
	 */
	public List<Estadistica> getEstadisticas() {
		return estadisticas;
	}

	/**
	 * Registra una amonestación en el partido. {@link PartidoCompetencia} la sobrescribe para
	 * guardarla también en el equipo de la competencia.
	 *
	 * @param jugadorId ID del jugador amonestado (aquí no se usa; la amonestación ya lo lleva dentro,
	 *        pero las subclases sí lo necesitan)
	 * @param amonestacion amonestación a registrar
	 */
	public void agregarAmonestacion(String jugadorId, Amonestacion amonestacion) {
		amonestaciones.add(amonestacion);
	}

	/**
	 * Devuelve las amonestaciones del partido (la lista real).
	 *
	 * @return lista de amonestaciones
	 */
	public List<Amonestacion> getAmonestaciones() {
		return amonestaciones;
	}

	/**
	 * Sustituye un jugador por un jugador "anónimo" en el historial del partido (se usa al
	 * eliminar un jugador, para no perder el partido pero sí sus datos personales).
	 * Las subclases lo amplían con {@code super.reemplazarJugador(...)} para cambiar también
	 * sus listas de participantes.
	 *
	 * @param idJugador ID del jugador a sustituir
	 * @param idAnonimo ID del jugador anónimo que lo reemplaza
	 */
	public void reemplazarJugador(String idJugador, String idAnonimo) {
		for (Estadistica estadistica : estadisticas) {
			// En las estadísticas el campo "usuarioUsername" guarda en realidad el ID del jugador.
			// Se compara poniendo idJugador delante para no fallar si el campo fuera null.
			if (idJugador.equals(estadistica.getUsuarioUsername())) {
				estadistica.setUsuarioUsername(idAnonimo);
			}
		}
	}

	/**
	 * Utilidad para las subclases: devuelve una copia de un arreglo de IDs con cada aparición
	 * de {@code id} cambiada por {@code nuevo}.
	 * <p>
	 * Es {@code protected static}: pertenece a la clase (no a un objeto) y solo la ven las
	 * subclases y el paquete.
	 *
	 * @param ids arreglo original (no se modifica)
	 * @param id ID a buscar
	 * @param nuevo ID que lo sustituye
	 * @return arreglo nuevo con las sustituciones hechas
	 */
	protected static String[] reemplazar(String[] ids, String id, String nuevo) {
		// clone() en un arreglo crea una copia superficial del mismo tamaño.
		String[] resultado = ids.clone();
		// Bucle con índice porque hay que escribir en posiciones concretas.
		for (int i = 0; i < resultado.length; i++) {
			if (resultado[i].equals(id)) {
				resultado[i] = nuevo;
			}
		}
		return resultado;
	}

	/**
	 * Construye la primera parte del resumen: fecha, hora, tipo de partido, ID, deporte,
	 * categoría y si está sin cerrar.
	 *
	 * @return texto de encabezado
	 */
	protected String getEncabezado() {
		// toLocalDate()/toLocalTime() separan la fecha y la hora de un LocalDateTime.
		// getClass().getSimpleName() da el nombre de la clase REAL del objeto (p. ej. "PartidoInterno"):
		// es reflexión y muestra polimorfismo. El ternario añade " | sin cerrar" solo si no está cerrado
		// (el Boolean "cerrado" se desempaqueta automáticamente a boolean).
		return fecha.toLocalDate() + " " + fecha.toLocalTime() + " | " + getClass().getSimpleName() + " " + idPartido + " | "
				+ deporte + " | " + categoria + (cerrado ? "" : " | sin cerrar");
	}

	/**
	 * Construye el detalle del resumen: una línea por estadística y otra por amonestación.
	 *
	 * @return texto con el detalle (empieza con salto de línea si hay datos; vacío si no)
	 */
	protected String getDetalle() {
		// StringBuilder va construyendo un texto sin crear un String nuevo en cada concatenación
		// (más eficiente dentro de bucles). append añade al final y devuelve el mismo StringBuilder,
		// por eso se pueden encadenar llamadas.
		StringBuilder texto = new StringBuilder();
		for (Estadistica estadistica : estadisticas) {
			// "\n" es un salto de línea. Al añadir el objeto estadistica se llama a su toString().
			texto.append("\n    ").append(estadistica.getUsuarioUsername()).append(": ").append(estadistica);
		}
		for (Amonestacion amonestacion : amonestaciones) {
			texto.append("\n    amonestación ").append(amonestacion.getIdJugador()).append(": ")
					.append(amonestacion.getDescripcion());
		}
		// toString() convierte el StringBuilder en un String definitivo.
		return texto.toString();
	}

	/**
	 * Devuelve un resumen de una o varias líneas del partido para mostrar en la interfaz.
	 * Las subclases lo sobrescriben para incluir el marcador y los participantes.
	 *
	 * @return el resumen del partido
	 */
	public String getResumen() {
		return getEncabezado() + getDetalle();
	}

	/**
	 * Indica el tipo de partido como texto ("interno", "competencia", "práctica", "torneo").
	 * Método abstracto: cada subclase da su valor. Se usa para filtrar estadísticas por tipo.
	 *
	 * @return el tipo de competencia
	 */
	public abstract String getTipoCompetencia();

	/**
	 * Resultado del partido para un equipo del club. La versión por defecto devuelve null
	 * (no aplica); las subclases con equipos la sobrescriben.
	 *
	 * @param idEquipo ID del equipo del club
	 * @return "victoria", "derrota", "empate" o {@code null} si no aplica o no hay resultado
	 */
	public String getResultadoParaEquipo(String idEquipo) {
		return null;
	}

	/**
	 * Resultado del partido para un jugador. La versión por defecto devuelve null; la
	 * sobrescriben los partidos de deporte individual (práctica y torneo).
	 *
	 * @param jugador jugador consultado
	 * @return "victoria", "derrota", "empate" o {@code null} si no aplica o no hay resultado
	 */
	public String getResultadoParaJugador(Jugador jugador) {
		return null;
	}
}

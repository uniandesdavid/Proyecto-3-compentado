// Paquete del modelo de entrenamientos.
package entrenamientos;

// LocalDate: fecha sin hora.
import java.time.LocalDate;
// LinkedHashMap: mapa que conserva el orden de inserción.
import java.util.LinkedHashMap;

// Jugador del club.
import jugadores.Jugador;
// Reserva de la instalación donde se entrena.
import reservas.Reserva;

/**
 * Sesión de entrenamiento dirigida por un entrenador en una instalación reservada.
 * <p>
 * Responsabilidad (modelo): guardar fecha, hora, duración, entrenador y reserva, y llevar
 * la asistencia de cada jugador (con su evaluación). Sabe contar asistentes y armar un
 * resumen de texto.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b>. Tiene el método abstracto
 * {@link #esConvocado(String)} que cada subclase resuelve a su manera:
 * {@link SesionEntrenamientoConjunto} (convoca a un equipo) y
 * {@link SesionEntrenamientoIndividual} (convoca a una lista de jugadores). Además
 * <b>sobrecarga</b> {@code esConvocado} y {@code getResumen} (mismo nombre, distintos
 * parámetros). Es un ejemplo del patrón "método plantilla": {@code getResumen(String)} arma
 * el texto común y las subclases solo aportan su parte.
 */
public abstract class SesionEntrenamiento {

	/** Id de la sesión ("SES-n"). */
	protected String idSesion;
	/** Día de la sesión. */
	protected LocalDate fecha;
	/** Hora de inicio (0-23). */
	protected int horaInicio;
	/** Duración en minutos. */
	protected int duracion;
	/** Usuario del entrenador que dirige. */
	protected String entrenadorUsername;
	/** Asistencias registradas: id del jugador -> asistencia, en orden de registro. */
	protected LinkedHashMap<String, AsistenciaJugador> asistencias;
	/** Reserva de la instalación usada. */
	protected Reserva reserva;

	/**
	 * Inicializa los datos comunes. Lo llaman las subclases con {@code super(...)}.
	 *
	 * @param idSesion           id
	 * @param fecha              día
	 * @param horaInicio         hora de inicio
	 * @param duracion           duración en minutos
	 * @param entrenadorUsername usuario del entrenador
	 * @param reserva            reserva de la instalación
	 */
	public SesionEntrenamiento(String idSesion, LocalDate fecha, int horaInicio, int duracion, String entrenadorUsername,
			Reserva reserva) {
		this.idSesion = idSesion;
		this.fecha = fecha;
		this.horaInicio = horaInicio;
		this.duracion = duracion;
		this.entrenadorUsername = entrenadorUsername;
		this.reserva = reserva;
		// Sin asistencias al principio.
		this.asistencias = new LinkedHashMap<>();
	}

	/** @return id de la sesión */
	public String getIdSesion() {
		return idSesion;
	}

	/** @return día de la sesión */
	public LocalDate getFecha() {
		return fecha;
	}

	/** @return hora de inicio */
	public int getHoraInicio() {
		return horaInicio;
	}

	/** @return duración en minutos */
	public int getDuracion() {
		return duracion;
	}

	/** @return usuario del entrenador */
	public String getEntrenadorUsername() {
		return entrenadorUsername;
	}

	/** @return reserva de la instalación */
	public Reserva getReserva() {
		return reserva;
	}

	/**
	 * Indica si un jugador (por id) está convocado. Método abstracto: no tiene cuerpo aquí y
	 * cada subclase está obligada a implementarlo.
	 *
	 * @param idJugador id del jugador
	 * @return {@code true} si está convocado
	 */
	public abstract Boolean esConvocado(String idJugador);

	/**
	 * Indica si un jugador está convocado. Por defecto usa su id; las subclases pueden
	 * sobrescribirlo para usar más datos del jugador.
	 *
	 * @param jugador jugador
	 * @return {@code true} si está convocado
	 */
	public Boolean esConvocado(Jugador jugador) {
		// Llama a la versión abstracta; en tiempo de ejecución se ejecuta la de la subclase real (enlace dinámico).
		return esConvocado(jugador.getIdJugador());
	}

	/**
	 * Agrega (o reemplaza) la asistencia de un jugador.
	 *
	 * @param asistencia registro de asistencia
	 */
	public void agregarAsistencia(AsistenciaJugador asistencia) {
		// Se usa el id del jugador como clave: un jugador tiene como máximo un registro por sesión.
		asistencias.put(asistencia.getJugadorId(), asistencia);
	}

	/**
	 * @param idJugador id del jugador
	 * @return su asistencia, o {@code null} si no tiene
	 */
	public AsistenciaJugador getAsistencia(String idJugador) {
		return asistencias.get(idJugador);
	}

	/** @return el mapa de asistencias (el original) */
	public LinkedHashMap<String, AsistenciaJugador> getAsistencias() {
		return asistencias;
	}

	/**
	 * Cuenta cuántos jugadores estuvieron presentes (asistieron o llegaron tarde).
	 *
	 * @return número de asistentes
	 */
	public int contarAsistentes() {
		// Acumulador.
		int total = 0;
		// Se recorren todas las asistencias.
		for (AsistenciaJugador asistencia : asistencias.values()) {
			// Se escribe "literal".equals(valor) para que no falle si el valor fuera null.
			if ("asistió".equals(asistencia.getAsistio()) || "llegó tarde".equals(asistencia.getAsistio())) {
				// ++ suma uno al total.
				total++;
			}
		}
		return total;
	}

	/**
	 * @return número de asistencias registradas (incluye a quienes faltaron)
	 */
	public int contarRegistros() {
		// size() devuelve cuántas entradas tiene el mapa.
		return asistencias.size();
	}

	/**
	 * @return resumen de la sesión sin información de convocados
	 */
	public String getResumen() {
		// Llama a la versión con parámetro, pasando un texto vacío.
		return getResumen("");
	}

	/**
	 * Arma el texto del resumen: datos de la sesión y, en líneas siguientes, cada asistencia.
	 *
	 * @param convocados texto con la información de convocados que aporta cada subclase
	 * @return resumen de varias líneas
	 */
	protected String getResumen(String convocados) {
		// StringBuilder permite ir construyendo un texto largo de forma eficiente con append.
		// LocalDate concatenado a un texto se escribe en formato AAAA-MM-DD.
		StringBuilder texto = new StringBuilder(fecha + " " + horaInicio + ":00 | Sesión " + idSesion + convocados + " | entrenador: "
				+ entrenadorUsername + " | instalación: " + reserva.getInstalacion().getInstalacionId() + " ("
				+ reserva.getInstalacion().getTipo() + ") | duración: " + duracion + " min");
		// Se añade una línea con sangría por cada asistencia; append(asistencia) usa su toString().
		for (AsistenciaJugador asistencia : asistencias.values()) {
			texto.append("\n    ").append(asistencia);
		}
		// toString() convierte el StringBuilder en un String.
		return texto.toString();
	}
}

// Paquete del modelo de entrenamientos.
package entrenamientos;

// LocalDate: fecha sin hora.
import java.time.LocalDate;

// Jugador (clase abstracta) y su subclase de deportes de conjunto.
import jugadores.Jugador;
import jugadores.JugadorConjunto;
// Reserva de la instalación.
import reservas.Reserva;

/**
 * Sesión de entrenamiento de un equipo de deporte de conjunto (fútbol, baloncesto, voleibol...).
 * <p>
 * Regla de dominio: se convoca al equipo entero; un jugador está convocado si es un
 * jugador de conjunto que pertenece a ese equipo.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link SesionEntrenamiento},
 * <b>implementa</b> su método abstracto {@code esConvocado(String)} y <b>sobrescribe</b>
 * {@code esConvocado(Jugador)} y {@code getResumen()}. La crea
 * {@link CentralSesionesEntrenamiento#crearSesionEquipo} y la persistencia.
 */
public class SesionEntrenamientoConjunto extends SesionEntrenamiento {

	/** Id del equipo convocado. */
	private String equipoConvocadoId;

	/**
	 * Crea la sesión de equipo.
	 *
	 * @param idSesion           id de la sesión
	 * @param fecha              día
	 * @param horaInicio         hora de inicio
	 * @param duracion           duración en minutos
	 * @param entrenadorUsername usuario del entrenador
	 * @param reserva            reserva de la instalación
	 * @param equipoConvocadoId  id del equipo convocado
	 */
	public SesionEntrenamientoConjunto(String idSesion, LocalDate fecha, int horaInicio, int duracion, String entrenadorUsername,
			Reserva reserva, String equipoConvocadoId) {
		// Los datos comunes se inicializan en el constructor de la clase padre.
		super(idSesion, fecha, horaInicio, duracion, entrenadorUsername, reserva);
		this.equipoConvocadoId = equipoConvocadoId;
	}

	/** @return id del equipo convocado */
	public String getEquipoConvocadoId() {
		return equipoConvocadoId;
	}

	/**
	 * Versión por id: como aquí solo se conoce el id (no el equipo del jugador), se considera
	 * convocado a quien ya tiene asistencia registrada en la sesión.
	 *
	 * @param idJugador id del jugador
	 * @return {@code true} si tiene asistencia registrada
	 */
	@Override
	public Boolean esConvocado(String idJugador) {
		// "asistencias" es un atributo protected heredado; containsKey pregunta si el id es una clave del mapa.
		return asistencias.containsKey(idJugador);
	}

	/**
	 * Un jugador está convocado si es de conjunto y pertenece al equipo convocado.
	 *
	 * @param jugador jugador a comprobar
	 * @return {@code true} si está convocado
	 */
	@Override
	public Boolean esConvocado(Jugador jugador) {
		// Pattern matching: si es JugadorConjunto se usa como "conjunto" para leer su equipo; si no, el resultado es false.
		return jugador instanceof JugadorConjunto conjunto && equipoConvocadoId.equals(conjunto.getEquipoId());
	}

	/**
	 * @return resumen de la sesión indicando el equipo convocado
	 */
	@Override
	public String getResumen() {
		// Se reutiliza la versión protegida del padre, pasándole el texto específico de este tipo de sesión.
		return getResumen(" | equipo convocado: " + equipoConvocadoId);
	}
}

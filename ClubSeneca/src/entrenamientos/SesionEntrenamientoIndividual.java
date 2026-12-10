// Paquete del modelo de entrenamientos.
package entrenamientos;

// LocalDate: fecha sin hora.
import java.time.LocalDate;
// Arrays: utilidades para arreglos.
import java.util.Arrays;

// Reserva de la instalación.
import reservas.Reserva;

/**
 * Sesión de entrenamiento de deportes de raqueta (tenis, pádel, tenis de mesa), con una
 * lista explícita de jugadores convocados.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link SesionEntrenamiento} e <b>implementa</b> su
 * método abstracto {@code esConvocado(String)}; sobrescribe {@code getResumen()}. La crea
 * {@link CentralSesionesEntrenamiento#crearSesionRaqueta} y la persistencia.
 */
public class SesionEntrenamientoIndividual extends SesionEntrenamiento {

	/** Ids de los jugadores convocados. */
	private String[] jugadoresConvocados;

	/**
	 * Crea la sesión individual.
	 *
	 * @param idSesion            id de la sesión
	 * @param fecha               día
	 * @param horaInicio          hora de inicio
	 * @param duracion            duración en minutos
	 * @param entrenadorUsername  usuario del entrenador
	 * @param reserva             reserva de la instalación
	 * @param jugadoresConvocados ids de los jugadores convocados
	 */
	public SesionEntrenamientoIndividual(String idSesion, LocalDate fecha, int horaInicio, int duracion, String entrenadorUsername,
			Reserva reserva, String[] jugadoresConvocados) {
		// Datos comunes al constructor del padre.
		super(idSesion, fecha, horaInicio, duracion, entrenadorUsername, reserva);
		this.jugadoresConvocados = jugadoresConvocados;
	}

	/** @return ids de los jugadores convocados */
	public String[] getJugadoresConvocados() {
		return jugadoresConvocados;
	}

	/**
	 * @param idJugador id del jugador
	 * @return {@code true} si el id está en la lista de convocados
	 */
	@Override
	public Boolean esConvocado(String idJugador) {
		// Arrays.asList permite buscar en el arreglo con contains.
		return Arrays.asList(jugadoresConvocados).contains(idJugador);
	}

	/**
	 * @return resumen de la sesión con la lista de convocados
	 */
	@Override
	public String getResumen() {
		// String.join une los elementos del arreglo separándolos con ", ".
		return getResumen(" | convocados: " + String.join(", ", jugadoresConvocados));
	}
}

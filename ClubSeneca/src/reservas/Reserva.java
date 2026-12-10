// Paquete del modelo de reservas de instalaciones.
package reservas;

// LocalDate: fecha sin hora; LocalDateTime: fecha con hora (momento concreto).
import java.time.LocalDate;
import java.time.LocalDateTime;
// Arrays: utilidades para arreglos (stream, toString).
import java.util.Arrays;

// Instalación reservada.
import instalaciones.Instalacion;

/**
 * Reserva de una instalación para unas horas de un día, hecha por un usuario.
 * <p>
 * Responsabilidad (modelo): guardar los datos de la reserva y saber si se cruza con otra
 * (mismo día y al menos una hora en común), si está en curso en un momento dado y si
 * todavía no ha terminado.
 * <p>
 * Concepto de POO: <b>asociación</b> con {@link Instalacion} (guarda la referencia). La
 * crea {@link CentralReservas}; la usan las sesiones de entrenamiento, los partidos, los
 * torneos, la persistencia y las pantallas.
 */
public class Reserva {

	/** Id de la reserva ("RES-n"). */
	private String idReserva;
	/** Horas reservadas (0-23), cada una es un bloque de una hora. */
	private int[] horas;
	/** Día de la reserva. */
	private LocalDate fecha;
	/** Usuario que hizo la reserva. */
	private String reservadoPor;
	/** Instalación reservada. */
	private Instalacion instalacion;

	/**
	 * Crea la reserva (no marca horas en la instalación: eso lo hace CentralReservas).
	 *
	 * @param idReserva    id
	 * @param instalacion  instalación
	 * @param fecha        día
	 * @param horas        horas reservadas
	 * @param reservadoPor usuario que reserva
	 */
	public Reserva(String idReserva, Instalacion instalacion, LocalDate fecha, int[] horas, String reservadoPor) {
		this.idReserva = idReserva;
		this.instalacion = instalacion;
		this.fecha = fecha;
		this.horas = horas;
		this.reservadoPor = reservadoPor;
	}

	/** @return id de la reserva */
	public String getIdReserva() {
		return idReserva;
	}

	/** @return horas reservadas */
	public int[] getHoras() {
		return horas;
	}

	/** @return día de la reserva */
	public LocalDate getFecha() {
		return fecha;
	}

	/** @return instalación reservada */
	public Instalacion getInstalacion() {
		return instalacion;
	}

	/** @return usuario que reservó */
	public String getReservadoPor() {
		return reservadoPor;
	}

	/**
	 * Indica si esta reserva se cruza (se solapa) con un día y unas horas dados.
	 *
	 * @param fecha día a comparar
	 * @param horas horas a comparar
	 * @return {@code true} si es el mismo día y comparten al menos una hora
	 */
	public Boolean cruzaCon(LocalDate fecha, int[] horas) {
		// LocalDate.equals compara año, mes y día; si son días distintos no hay cruce.
		if (!this.fecha.equals(fecha)) {
			return false;
		}
		// Doble bucle: se compara cada hora pedida con cada hora propia.
		for (int hora : horas) {
			for (int propia : this.horas) {
				// Una hora en común basta para que haya cruce.
				if (hora == propia) {
					return true;
				}
			}
		}
		// Ninguna hora coincide.
		return false;
	}

	/**
	 * Indica si la reserva está ocurriendo en un momento dado.
	 *
	 * @param momento fecha y hora a comprobar
	 * @return {@code true} si ese día y esa hora están reservados
	 */
	public Boolean estaEnCurso(LocalDateTime momento) {
		// toLocalDate() se queda con la fecha del momento y getHour() con la hora (0-23); se reutiliza cruzaCon.
		return cruzaCon(momento.toLocalDate(), new int[] { momento.getHour() });
	}

	/**
	 * Indica si la reserva todavía no ha terminado (es futura o está en curso).
	 *
	 * @return {@code true} si su última hora aún no ha pasado
	 */
	public Boolean esFutura() {
		// LocalDateTime.now() da la fecha y hora actuales del sistema.
		LocalDateTime ahora = LocalDateTime.now();
		// Arrays.stream(horas) crea un IntStream; max() da un OptionalInt y orElse(0) devuelve 0 si el arreglo está vacío.
		int ultima = Arrays.stream(horas).max().orElse(0);
		// fecha.atTime(h, 0) construye el LocalDateTime de esa fecha a las h:00; isAfter pregunta si es posterior a ahora.
		return fecha.atTime(ultima, 0).isAfter(ahora) || estaEnCurso(ahora);
	}

	/**
	 * @return datos de la reserva en una línea
	 */
	@Override
	public String toString() {
		// Arrays.toString escribe el arreglo como "[8, 9]".
		return idReserva + " | " + fecha + " | horas: " + Arrays.toString(horas) + " | instalación: " + instalacion.getInstalacionId()
				+ " (" + instalacion.getTipo() + ") | reservada por: " + reservadoPor;
	}
}

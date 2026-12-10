// Paquete del modelo de reservas de instalaciones.
package reservas;

// LocalDate: fecha sin hora; LocalDateTime: fecha con hora.
import java.time.LocalDate;
import java.time.LocalDateTime;
// ArrayList: lista dinámica.
import java.util.ArrayList;
// Comparator: criterio de ordenamiento.
import java.util.Comparator;
// LinkedHashMap: mapa que conserva el orden de inserción.
import java.util.LinkedHashMap;
// List: interfaz general de listas.
import java.util.List;

// Excepciones propias del proyecto.
import excepciones.ElementoNoEncontradoException;
import excepciones.InstalacionNoDisponibleException;
// Instalación que se reserva.
import instalaciones.Instalacion;

/**
 * Central (registro) de las reservas de instalaciones.
 * <p>
 * Responsabilidad (modelo): crear reservas evitando cruces de horario, cancelarlas
 * liberando las horas, y consultarlas (por rango de fechas, en curso, futuras o fuera del
 * horario de la instalación).
 * <p>
 * Reglas de dominio: una instalación no puede tener dos reservas el mismo día con una hora
 * en común; si se reduce el horario de una instalación, las reservas que quedan fuera del
 * nuevo horario se cancelan.
 * <p>
 * Conceptos de POO: <b>composición</b> (contiene las {@link Reserva}) y
 * <b>encapsulamiento</b>. La usa CentralClubSeneca.
 */
public class CentralReservas {

	/** Reservas por id ("RES-n"), en orden de creación. */
	private LinkedHashMap<String, Reserva> reservas;
	/** Contador para generar ids. */
	private int contador;

	/**
	 * Crea una central sin reservas.
	 */
	public CentralReservas() {
		reservas = new LinkedHashMap<>();
	}

	/**
	 * Crea una reserva si no se cruza con otra de la misma instalación y las horas están libres.
	 *
	 * @param instalacion  instalación a reservar
	 * @param fecha        día
	 * @param horas        horas pedidas
	 * @param reservadoPor usuario que reserva
	 * @return la reserva creada
	 * @throws InstalacionNoDisponibleException si se cruza con otra reserva o las horas no están libres
	 */
	public Reserva crearReserva(Instalacion instalacion, LocalDate fecha, int[] horas, String reservadoPor)
			throws InstalacionNoDisponibleException {
		// Primero se busca un cruce con las reservas existentes de esa misma instalación.
		for (Reserva reserva : reservas.values()) {
			// "==" compara referencias: misma instalación (mismo objeto); cruzaCon revisa día y horas en común.
			if (reserva.getInstalacion() == instalacion && reserva.cruzaCon(fecha, horas)) {
				throw new InstalacionNoDisponibleException("La reserva se cruza con " + reserva.getIdReserva());
			}
		}
		// La instalación marca las horas como ocupadas (y lanza excepción si alguna no está libre).
		instalacion.agregarReserva(fecha, horas);
		// Se crea la reserva con un id nuevo y se registra.
		Reserva reserva = new Reserva(generarId(), instalacion, fecha, horas, reservadoPor);
		reservas.put(reserva.getIdReserva(), reserva);
		return reserva;
	}

	/**
	 * Registra una reserva ya construida (p. ej. al cargar desde archivo), sin validaciones.
	 *
	 * @param reserva reserva
	 */
	public void agregarReserva(Reserva reserva) {
		reservas.put(reserva.getIdReserva(), reserva);
	}

	/**
	 * Cancela una reserva y libera sus horas en la instalación.
	 *
	 * @param idReserva id de la reserva
	 * @throws ElementoNoEncontradoException si no existe
	 */
	public void cancelarReserva(String idReserva) throws ElementoNoEncontradoException {
		// remove quita la reserva del mapa y la devuelve (o null si no existía).
		Reserva reserva = reservas.remove(idReserva);
		if (reserva == null) {
			throw new ElementoNoEncontradoException("No existe la reserva " + idReserva);
		}
		// Las horas vuelven a quedar libres en la instalación.
		reserva.getInstalacion().liberarHoras(reserva.getFecha(), reserva.getHoras());
	}

	/**
	 * @param idReserva id
	 * @return la reserva, o {@code null} si no existe
	 */
	public Reserva getReserva(String idReserva) {
		return reservas.get(idReserva);
	}

	/** @return copia en lista de todas las reservas */
	public List<Reserva> getReservas() {
		return new ArrayList<>(reservas.values());
	}

	/**
	 * Devuelve las reservas entre dos fechas (incluidas), ordenadas por fecha y primera hora.
	 *
	 * @param inicio primer día
	 * @param fin    último día
	 * @return lista ordenada
	 */
	public List<Reserva> getReservasEntre(LocalDate inicio, LocalDate fin) {
		// Lista resultado.
		List<Reserva> lista = new ArrayList<>();
		// "No antes de inicio y no después de fin" = dentro del rango con extremos incluidos.
		for (Reserva reserva : reservas.values()) {
			if (!reserva.getFecha().isBefore(inicio) && !reserva.getFecha().isAfter(fin)) {
				lista.add(reserva);
			}
		}
		// Orden por fecha y, en el mismo día, por la primera hora del arreglo (lambda r -> r.getHoras()[0]).
		lista.sort(Comparator.comparing(Reserva::getFecha).thenComparingInt(r -> r.getHoras()[0]));
		return lista;
	}

	/**
	 * Busca las reservas de una instalación en un día que tienen alguna hora en la que la
	 * instalación ya no estaría abierta según un horario nuevo.
	 *
	 * @param idInstalacion id de la instalación
	 * @param fecha         día
	 * @param horario       nuevo horario: 24 valores, {@code true} = abierta
	 * @return reservas afectadas
	 */
	public List<Reserva> getReservasFueraDeHorario(String idInstalacion, LocalDate fecha, Boolean[] horario) {
		// Lista resultado.
		List<Reserva> lista = new ArrayList<>();
		for (Reserva reserva : reservas.values()) {
			// Solo interesan las reservas de esa instalación en ese día.
			if (reserva.getInstalacion().getInstalacionId().equals(idInstalacion) && reserva.getFecha().equals(fecha)) {
				// Se busca una hora reservada que quede cerrada en el nuevo horario.
				for (int hora : reserva.getHoras()) {
					if (!horario[hora]) {
						lista.add(reserva);
						// break sale del bucle interno: la reserva ya se agregó, no hace falta mirar más horas.
						break;
					}
				}
			}
		}
		return lista;
	}

	/**
	 * Busca la reserva de un usuario que esté ocurriendo en un momento dado.
	 *
	 * @param username usuario
	 * @param momento  fecha y hora
	 * @return la reserva en curso, o {@code null} si no tiene ninguna
	 */
	public Reserva getReservaEnCurso(String username, LocalDateTime momento) {
		// Primera reserva del usuario que esté en curso en ese momento.
		for (Reserva reserva : reservas.values()) {
			if (reserva.getReservadoPor().equals(username) && reserva.estaEnCurso(momento)) {
				return reserva;
			}
		}
		return null;
	}

	/**
	 * Indica si una instalación tiene reservas que aún no han terminado (por ejemplo, para
	 * impedir eliminarla).
	 *
	 * @param idInstalacion id de la instalación
	 * @return {@code true} si tiene al menos una reserva futura o en curso
	 */
	public Boolean tieneReservasFuturas(String idInstalacion) {
		for (Reserva reserva : reservas.values()) {
			if (reserva.getInstalacion().getInstalacionId().equals(idInstalacion) && reserva.esFutura()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Cancela las reservas que quedan fuera del nuevo horario de una instalación.
	 *
	 * @param idInstalacion id de la instalación
	 * @param fecha         día
	 * @param horario       nuevo horario
	 * @return ids de las reservas canceladas
	 * @throws ElementoNoEncontradoException si una reserva desapareció entre la búsqueda y la cancelación
	 */
	public List<String> cancelarReservasFueraDeHorario(String idInstalacion, LocalDate fecha, Boolean[] horario)
			throws ElementoNoEncontradoException {
		// Lista de ids cancelados para informar al usuario.
		List<String> canceladas = new ArrayList<>();
		// getReservasFueraDeHorario devuelve una lista nueva, así que se puede cancelar (borrar del mapa) mientras se recorre.
		for (Reserva reserva : getReservasFueraDeHorario(idInstalacion, fecha, horario)) {
			cancelarReserva(reserva.getIdReserva());
			canceladas.add(reserva.getIdReserva());
		}
		return canceladas;
	}

	/**
	 * Genera un id "RES-n" libre.
	 *
	 * @return id no usado
	 */
	private String generarId() {
		String id;
		// Se prueban ids consecutivos hasta encontrar uno libre.
		do {
			id = "RES-" + (++contador);
		} while (reservas.containsKey(id));
		return id;
	}
}

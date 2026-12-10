// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// LocalDate (java.time) representa una fecha sin hora.
import java.time.LocalDate;
// ArrayList es una lista que crece según se agregan elementos.
import java.util.ArrayList;
// Arrays tiene utilidades para arreglos, como asList, que ve un arreglo como si fuera una lista.
import java.util.Arrays;
// List es la interfaz de colección ordenada.
import java.util.List;

// Estadística de un jugador en un partido.
import estadisticas.Estadistica;
// Excepciones propias que este controlador lanza o deja pasar.
import excepciones.AccionNoPermitidaException;
import excepciones.BebidaCalienteException;
import excepciones.CapacidadInstalacionException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EquiposIncompatiblesException;
import excepciones.InstalacionException;
import excepciones.InstalacionNoDisponibleException;
import excepciones.MarcadorInvalidoException;
import excepciones.MaximoSimultaneasException;
import excepciones.NivelIncompatibleException;
import excepciones.PartidoException;
// Clases del modelo: instalaciones, jugadores, partidos y reservas.
import instalaciones.CentralInstalaciones;
import instalaciones.Instalacion;
import jugadores.CentralJugadores;
import jugadores.Jugador;
import jugadores.JugadorIndividual;
import partidos.Partido;
import partidos.PartidoPractica;
import reservas.Reserva;
import usuarios.Usuario;

/**
 * Controlador de los socios: consultan disponibilidad, reservan instalaciones (creando partidos de práctica),
 * cancelan sus reservas y registran el resultado de sus partidos de práctica.
 * <p>
 * Papel en el diseño: controlador. Aquí están las validaciones de una reserva (capacidad, cupo simultáneo,
 * disponibilidad, bebida caliente, disciplina y nivel de los jugadores) antes de llamar al modelo.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link ControladorUsuario} (conserva compras y torneos). Usa
 * <b>switch expression</b>, <b>pattern matching</b> con {@code instanceof} y colecciones ({@link List},
 * {@link ArrayList}, {@link Arrays#asList}).
 */
public class ControladorSocio extends ControladorUsuario {

	/**
	 * Crea el controlador para un socio.
	 *
	 * @param central fachada del club con las centrales del modelo
	 * @param usuario socio que inició sesión
	 */
	public ControladorSocio(CentralClubSeneca central, Usuario usuario) {
		// Llama al constructor de la superclase ControladorUsuario.
		super(central, usuario);
	}

	/**
	 * Devuelve un texto con la disponibilidad por horas de las instalaciones de un tipo en una fecha.
	 *
	 * @param tipo  tipo de instalación (tenis, padel, mesa, grupal)
	 * @param fecha día consultado
	 * @return el texto de disponibilidad que arma la central de instalaciones
	 */
	public String consultarDisponibilidadInstalaciones(String tipo, LocalDate fecha) {
		// Delegación directa: la central de instalaciones conoce los horarios y las reservas.
		return central.getInstalaciones().consultarDisponibilidad(tipo, fecha);
	}

	/**
	 * Reserva una instalación para un bloque de horas y, si la instalación es de raqueta, crea un partido de práctica.
	 *
	 * @param idInstalacion instalación que se quiere reservar
	 * @param fecha         día de la reserva
	 * @param horas         horas del bloque (por ejemplo {10, 11})
	 * @param modalidad     modalidad de juego (por ejemplo "singles" o "dobles")
	 * @param equipo1       ids de los jugadores del primer lado
	 * @param equipo2       ids de los jugadores del segundo lado
	 * @throws ElementoNoEncontradoException    si la instalación no existe
	 * @throws InstalacionException             (o sus subclases) si no hay horas, se supera la capacidad,
	 *                                          se agotó el cupo simultáneo o la instalación no está disponible
	 * @throws BebidaCalienteException          si el socio tiene una bebida caliente sin consumir y la instalación no lo permite
	 * @throws PartidoException                 (o sus subclases) si los jugadores no son de la disciplina o sus niveles no son compatibles
	 */
	public void reservarInstalacion(String idInstalacion, LocalDate fecha, int[] horas, String modalidad, String[] equipo1,
			String[] equipo2) throws ElementoNoEncontradoException, InstalacionException, BebidaCalienteException, PartidoException {
		// Variable local para no repetir central.getInstalaciones() varias veces.
		CentralInstalaciones instalaciones = central.getInstalaciones();
		// Busca la instalación; null si no existe.
		Instalacion instalacion = instalaciones.getInstalacion(idInstalacion);
		if (instalacion == null) {
			throw new ElementoNoEncontradoException("No existe la instalación " + idInstalacion);
		}
		// Validación: el bloque debe tener al menos una hora.
		if (horas.length == 0) {
			throw new InstalacionNoDisponibleException("Debe indicar al menos una hora");
		}
		// Validación de capacidad: la instalación decide si admite ese número total de jugadores en esa modalidad.
		if (!instalacion.admiteJugadores(equipo1.length + equipo2.length, modalidad)) {
			// CapacidadInstalacionException es una subclase de InstalacionException.
			throw new CapacidadInstalacionException("La instalación de " + instalacion.getTipo() + " no admite "
					+ (equipo1.length + equipo2.length) + " jugadores en modalidad " + modalidad);
		}
		// Validación: el club limita cuántas instalaciones del mismo tipo pueden estar ocupadas a la vez.
		if (!instalaciones.hayCupoSimultaneo(instalacion.getTipo(), fecha, horas)) {
			throw new MaximoSimultaneasException("Se alcanzó el máximo de instalaciones simultáneas de " + instalacion.getTipo());
		}
		// Validación: la instalación debe estar libre y abierta en todas esas horas.
		if (!instalacion.estaDisponible(fecha, horas)) {
			throw new InstalacionNoDisponibleException("La instalación no está disponible en ese bloque");
		}
		// Regla de negocio: en pádel o mesa techada no se entra con una bebida caliente pendiente de consumir.
		if (verificarBebidaCaliente(instalacion) && usuario.tieneBebidaCaliente()) {
			throw new BebidaCalienteException("No puede usar esta instalación con una bebida caliente sin consumir");
		}
		// Switch expression: traduce el tipo de instalación a la disciplina deportiva; null si no es de raqueta.
		String disciplina = switch (instalacion.getTipo()) {
		case "tenis" -> "tenis";
		case "padel" -> "padel";
		case "mesa" -> "tenis de mesa";
		default -> null;
		};
		// Central de jugadores, para buscar jugadores y comparar niveles.
		CentralJugadores jugadores = central.getJugadores();
		// Solo las instalaciones de raqueta exigen revisar a los jugadores (y generan partido de práctica).
		if (disciplina != null) {
			// Arrays.asList ve el arreglo como lista; se copia en un ArrayList para poder agregarle más elementos.
			List<String> todos = new ArrayList<>(Arrays.asList(equipo1));
			// addAll agrega al final todos los jugadores del segundo lado.
			todos.addAll(Arrays.asList(equipo2));
			// Revisa a cada jugador de ambos lados.
			for (String id : todos) {
				Jugador jugador = jugadores.getJugadorPorId(id);
				// Pattern matching: el jugador debe ser JugadorIndividual (un null también falla aquí) y de la disciplina de la instalación.
				if (!(jugador instanceof JugadorIndividual individual) || !individual.getDisciplina().equalsIgnoreCase(disciplina)) {
					throw new EquiposIncompatiblesException("El jugador " + id + " no juega " + disciplina);
				}
			}
			// Los niveles de ambos lados deben ser iguales o adyacentes para que el partido sea parejo.
			if (!jugadores.verificarNivelesEquipos(equipo1, equipo2)) {
				throw new NivelIncompatibleException("Los niveles de los jugadores no son iguales ni adyacentes");
			}
		}
		// Todas las validaciones pasaron: se crea la reserva a nombre del socio.
		Reserva reserva = central.getReservas().crearReserva(instalacion, fecha, horas, usuario.getUsername());
		// En instalaciones de raqueta la reserva va acompañada de un partido de práctica.
		if (disciplina != null) {
			central.getPartidos().crearPartidoPractica(usuario.getUsername(), reserva, equipo1, equipo2, disciplina);
		}
	}

	/**
	 * Cancela una reserva del socio y, en cascada, el partido y la sesión de entrenamiento asociados.
	 *
	 * @param idReserva identificador de la reserva
	 * @throws ElementoNoEncontradoException si la reserva no existe
	 * @throws AccionNoPermitidaException    si la reserva es de otra persona
	 */
	public void cancelarReserva(String idReserva) throws ElementoNoEncontradoException, AccionNoPermitidaException {
		// Busca la reserva; null si no existe.
		Reserva reserva = central.getReservas().getReserva(idReserva);
		if (reserva == null) {
			throw new ElementoNoEncontradoException("No existe la reserva " + idReserva);
		}
		// Solo quien hizo la reserva puede cancelarla.
		if (!reserva.getReservadoPor().equals(usuario.getUsername())) {
			throw new AccionNoPermitidaException("La reserva " + idReserva + " no es suya");
		}
		// Cancela la reserva y todo lo que dependía de ella (partido de práctica y sesión de entrenamiento, si los hay).
		central.getReservas().cancelarReserva(idReserva);
		central.getPartidos().cancelarPartidoPorReserva(idReserva);
		central.getSesionesEntrenamiento().cancelarSesionPorReserva(idReserva);
	}

	/**
	 * Registra el resultado de un partido de práctica a partir de las estadísticas de los jugadores,
	 * acumula esas estadísticas y actualiza el ELO de ganadores y perdedores.
	 *
	 * @param idPartido    identificador del partido de práctica
	 * @param estadisticas estadísticas de cada jugador; su valor principal suma los puntos de su lado
	 * @throws ElementoNoEncontradoException si el partido no existe o no es de práctica, o si un jugador no jugó el partido
	 * @throws MarcadorInvalidoException     si el partido ya estaba cerrado o el resultado queda empatado
	 */
	public void registrarResultadoPartidoPractica(String idPartido, List<Estadistica> estadisticas)
			throws ElementoNoEncontradoException, MarcadorInvalidoException {
		// Busca el partido en la central de partidos.
		Partido partido = central.getPartidos().getPartido(idPartido);
		// Pattern matching: debe existir y ser PartidoPractica; si lo es, queda en la variable "practica".
		if (!(partido instanceof PartidoPractica practica)) {
			throw new ElementoNoEncontradoException("No existe el partido de práctica " + idPartido);
		}
		// Un partido que ya tiene resultado no se puede volver a registrar.
		if (practica.getCerrado()) {
			throw new MarcadorInvalidoException("El partido " + idPartido + " ya tiene resultado");
		}
		// Convierte los arreglos de cada lado en listas para poder usar contains.
		List<String> equipo1 = Arrays.asList(practica.getEquipo1());
		List<String> equipo2 = Arrays.asList(practica.getEquipo2());
		// Acumuladores de puntos de cada lado.
		int puntos1 = 0;
		int puntos2 = 0;
		// Suma el valor principal de cada estadística al lado al que pertenece el jugador.
		for (Estadistica estadistica : estadisticas) {
			// contains devuelve true si la lista tiene ese id de jugador.
			if (equipo1.contains(estadistica.getUsuarioUsername())) {
				puntos1 += estadistica.getValorPrincipal();
			} else if (equipo2.contains(estadistica.getUsuarioUsername())) {
				puntos2 += estadistica.getValorPrincipal();
			} else {
				// La estadística es de alguien que no estaba en el partido.
				throw new ElementoNoEncontradoException("El jugador " + estadistica.getUsuarioUsername() + " no jugó el partido");
			}
		}
		// Un partido de práctica debe tener ganador.
		if (puntos1 == puntos2) {
			throw new MarcadorInvalidoException("El resultado no puede quedar empatado");
		}
		// Guarda las estadísticas en el partido (y lo marca como cerrado).
		practica.registrarResultado(estadisticas);
		// Acumula cada estadística en el historial del jugador correspondiente.
		CentralJugadores jugadores = central.getJugadores();
		for (Estadistica estadistica : estadisticas) {
			jugadores.getJugadorPorId(estadistica.getUsuarioUsername()).acumularEstadistica(estadistica);
		}
		// actualizarElo recibe primero a los ganadores y después a los perdedores.
		if (puntos1 > puntos2) {
			jugadores.actualizarElo(practica.getEquipo1(), practica.getEquipo2());
		} else {
			jugadores.actualizarElo(practica.getEquipo2(), practica.getEquipo1());
		}
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return siempre "Socio"
	 */
	@Override
	public String getRol() {
		return "Socio";
	}
}

// Paquete del modelo de partidos.
package partidos;

// LocalDateTime: fecha y hora del partido.
import java.time.LocalDateTime;
// Arrays.asList: para buscar jugadores dentro de los arreglos de cada lado.
import java.util.Arrays;
// List: lista de estadísticas recibida al registrar el resultado.
import java.util.List;

// Estadística individual (puntos, aces...) que define quién ganó.
import estadisticas.Estadistica;
// Jugador del que se pide el resultado.
import jugadores.Jugador;
// Reserva de instalación de la que nace el partido.
import reservas.Reserva;

/**
 * Partido de práctica (amistoso) de un deporte individual (tenis, pádel, tenis de mesa)
 * que se crea al reservar una instalación (capa de modelo).
 * <p>
 * Tiene dos lados ({@link #equipo1} y {@link #equipo2}) con IDs de jugadores; si en total
 * juegan 4 la modalidad es "dobles" y si no "sencillos". No tiene marcador numérico: el
 * resultado se registra con las <b>estadísticas</b> de cada jugador
 * ({@link #registrarResultado(List)}) y gana el lado que sume más en el valor principal.
 * Si se cancela la reserva, el partido también se cancela.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Partido}; <b>sobrecarga de constructores</b>
 * con encadenamiento {@code this(...)}; <b>asociación</b> con {@link Reserva};
 * <b>sobrescritura</b> de {@link #getResultadoParaJugador(Jugador)}.
 */
public class PartidoPractica extends Partido {

	/** Username de quien hizo la reserva. */
	private String reservador;
	/** Disciplina que se juega (tenis, pádel, tenis de mesa). */
	private String disciplina;
	/** "dobles" si juegan 4 personas en total, "sencillos" en otro caso. */
	private String modalidad;
	/** IDs de los jugadores del primer lado. */
	private String[] equipo1;
	/** IDs de los jugadores del segundo lado. */
	private String[] equipo2;
	/** Reserva de la instalación; pasa a null si el partido se cancela. */
	private Reserva reserva;

	/**
	 * Crea el partido a partir de una reserva; la fecha y hora salen de la propia reserva
	 * (su día y su primera hora reservada).
	 *
	 * @param idPartido identificador único
	 * @param reservador username de quien reservó
	 * @param reserva reserva de la instalación
	 * @param equipo1 IDs de jugador del primer lado
	 * @param equipo2 IDs de jugador del segundo lado
	 * @param disciplina disciplina que se juega
	 */
	public PartidoPractica(String idPartido, String reservador, Reserva reserva, String[] equipo1, String[] equipo2,
			String disciplina) {
		// this(...) delega en el otro constructor. LocalDate.atTime(hora, minuto) combina la fecha de
		// la reserva con su primera hora (getHoras()[0]) y minuto 0 para formar un LocalDateTime.
		this(idPartido, reserva.getFecha().atTime(reserva.getHoras()[0], 0), reservador, reserva, equipo1, equipo2, disciplina);
	}

	/**
	 * Crea el partido con una fecha y hora explícitas (útil al cargar datos guardados).
	 *
	 * @param idPartido identificador único
	 * @param fecha fecha y hora del partido
	 * @param reservador username de quien reservó
	 * @param reserva reserva de la instalación
	 * @param equipo1 IDs de jugador del primer lado
	 * @param equipo2 IDs de jugador del segundo lado
	 * @param disciplina disciplina que se juega
	 */
	public PartidoPractica(String idPartido, LocalDateTime fecha, String reservador, Reserva reserva, String[] equipo1,
			String[] equipo2, String disciplina) {
		// En Partido el "deporte" es la disciplina y la categoría siempre es "Práctica".
		super(idPartido, fecha, disciplina, "Práctica");
		this.reservador = reservador;
		this.reserva = reserva;
		this.equipo1 = equipo1;
		this.equipo2 = equipo2;
		this.disciplina = disciplina;
		// Ternario: con 4 jugadores en total es dobles; con cualquier otro número, sencillos.
		this.modalidad = equipo1.length + equipo2.length == 4 ? "dobles" : "sencillos";
	}

	/**
	 * Devuelve quién hizo la reserva.
	 *
	 * @return username del reservador
	 */
	public String getReservador() {
		return reservador;
	}

	/**
	 * Devuelve la disciplina.
	 *
	 * @return la disciplina
	 */
	public String getDisciplina() {
		return disciplina;
	}

	/**
	 * Devuelve la modalidad.
	 *
	 * @return "dobles" o "sencillos"
	 */
	public String getModalidad() {
		return modalidad;
	}

	/**
	 * Devuelve los IDs del primer lado (el arreglo real).
	 *
	 * @return IDs del lado 1
	 */
	public String[] getEquipo1() {
		return equipo1;
	}

	/**
	 * Devuelve los IDs del segundo lado (el arreglo real).
	 *
	 * @return IDs del lado 2
	 */
	public String[] getEquipo2() {
		return equipo2;
	}

	/**
	 * Devuelve la reserva asociada.
	 *
	 * @return la reserva, o {@code null} si el partido se canceló
	 */
	public Reserva getReserva() {
		return reserva;
	}

	/**
	 * Registra el resultado añadiendo las estadísticas de los jugadores y cierra el partido.
	 *
	 * @param estadisticas estadísticas de cada jugador en el partido
	 */
	public void registrarResultado(List<Estadistica> estadisticas) {
		// Cada estadística se añade con el método heredado de Partido.
		for (Estadistica estadistica : estadisticas) {
			agregarEstadistica(estadistica);
		}
		// Con el resultado ya registrado, el partido queda cerrado.
		setCerrado();
	}

	/**
	 * Cancela el partido: suelta la reserva y lo marca como cerrado.
	 */
	public void cancelar() {
		reserva = null;
		setCerrado();
	}

	/**
	 * Anonimiza un jugador en las estadísticas (versión del padre) y en los dos lados.
	 *
	 * @param idJugador ID a sustituir
	 * @param idAnonimo ID del jugador anónimo
	 */
	@Override
	public void reemplazarJugador(String idJugador, String idAnonimo) {
		super.reemplazarJugador(idJugador, idAnonimo);
		// reemplazar(...) es la utilidad estática heredada: devuelve una copia con el ID cambiado.
		equipo1 = reemplazar(equipo1, idJugador, idAnonimo);
		equipo2 = reemplazar(equipo2, idJugador, idAnonimo);
	}

	/**
	 * Resumen con modalidad, reservador y los jugadores de cada lado.
	 *
	 * @return el resumen del partido
	 */
	@Override
	public String getResumen() {
		// String.join une los elementos de un arreglo en un solo texto separados por ", ".
		return getEncabezado() + " | " + modalidad + " | reservó: " + reservador + " | "
				+ String.join(", ", equipo1) + " vs " + String.join(", ", equipo2) + getDetalle();
	}

	/**
	 * Tipo de este partido para los filtros de estadísticas.
	 *
	 * @return siempre {@code "práctica"}
	 */
	@Override
	public String getTipoCompetencia() {
		return "práctica";
	}

	/**
	 * Resultado para un jugador: suma el valor principal de las estadísticas de cada lado
	 * y compara.
	 *
	 * @param jugador jugador consultado
	 * @return "victoria" o "derrota"; {@code null} si el partido no está cerrado, el jugador
	 *         no participó o los dos lados suman lo mismo (en práctica no se informa empate)
	 */
	@Override
	public String getResultadoParaJugador(Jugador jugador) {
		// Sin resultado o sin jugador no hay nada que calcular.
		if (!cerrado || jugador == null) {
			return null;
		}
		// ¿En qué lado jugó? Arrays.asList(...).contains(...) busca su ID en cada arreglo.
		boolean enEquipo1 = Arrays.asList(equipo1).contains(jugador.getIdJugador());
		boolean enEquipo2 = Arrays.asList(equipo2).contains(jugador.getIdJugador());
		// No participó en este partido.
		if (!enEquipo1 && !enEquipo2) {
			return null;
		}
		// Acumuladores de los puntos de cada lado.
		int puntos1 = 0;
		int puntos2 = 0;
		for (Estadistica estadistica : estadisticas) {
			// getUsuarioUsername() contiene el ID del jugador dueño de la estadística; se mira a qué
			// lado pertenece y se suma su valor principal (método abstracto de Estadistica: cada
			// deporte decide cuál es su dato principal). += suma y asigna a la vez.
			if (Arrays.asList(equipo1).contains(estadistica.getUsuarioUsername())) {
				puntos1 += estadistica.getValorPrincipal();
			} else if (Arrays.asList(equipo2).contains(estadistica.getUsuarioUsername())) {
				puntos2 += estadistica.getValorPrincipal();
			}
		}
		// Igualados: no se considera ni victoria ni derrota.
		if (puntos1 == puntos2) {
			return null;
		}
		// Truco booleano: (ganó el lado 1) == (el jugador está en el lado 1) es true justo cuando
		// el jugador está en el lado ganador (ambos true o ambos false).
		return (puntos1 > puntos2) == enEquipo1 ? "victoria" : "derrota";
	}
}

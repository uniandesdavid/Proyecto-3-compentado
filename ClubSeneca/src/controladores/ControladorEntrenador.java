// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// LocalDate (java.time) representa una fecha sin hora.
import java.time.LocalDate;

// Sesión de entrenamiento del modelo.
import entrenamientos.SesionEntrenamiento;
// Excepciones propias que este controlador lanza o deja pasar.
import excepciones.AccionNoPermitidaException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EntrenamientoException;
import excepciones.FueraDeTurnoException;
import excepciones.InstalacionNoDisponibleException;
import excepciones.ValorInvalidoException;
// Clases del modelo: instalaciones, jugadores, reservas y usuarios.
import instalaciones.Instalacion;
import jugadores.Jugador;
import jugadores.JugadorIndividual;
import reservas.Reserva;
import usuarios.Entrenador;
import usuarios.Usuario;

/**
 * Controlador de los entrenadores: crean sesiones de entrenamiento (de equipo o de raqueta), registran la
 * asistencia de los jugadores y los evalúan.
 * <p>
 * Papel en el diseño: controlador. Hace todas las validaciones de la sesión (tipo, horas, turno del entrenador,
 * instalación, convocados) antes de pedirle a las centrales del modelo que creen la reserva y la sesión.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link ControladorEmpleado} (un entrenador también es empleado, así que
 * conserva compras, turnos y sugerencias). Usa <b>casting</b> a {@link Entrenador}, <b>switch expression</b> y
 * <b>pattern matching</b> con {@code instanceof}.
 */
public class ControladorEntrenador extends ControladorEmpleado {

	/**
	 * Crea el controlador para un entrenador.
	 *
	 * @param central fachada del club con las centrales del modelo
	 * @param usuario entrenador que inició sesión (debe ser un objeto {@link Entrenador})
	 */
	public ControladorEntrenador(CentralClubSeneca central, Usuario usuario) {
		// Pasa los datos al constructor de ControladorEmpleado.
		super(central, usuario);
	}

	/**
	 * Crea una sesión de entrenamiento: reserva la instalación y registra la sesión con sus convocados.
	 *
	 * @param tipo          "equipo" (se convoca un equipo) o "raqueta" (se convocan jugadores individuales)
	 * @param fecha         día de la sesión
	 * @param horaInicio    hora de inicio (0 a 23)
	 * @param duracion      duración en minutos
	 * @param idInstalacion instalación donde se entrena
	 * @param convocados    para "equipo", un arreglo con el id del equipo; para "raqueta", los ids de los jugadores
	 * @throws FueraDeTurnoException            si alguna hora de la sesión no está dentro del turno del entrenador
	 * @throws ElementoNoEncontradoException    si no existe la instalación, el equipo o algún jugador convocado válido
	 * @throws InstalacionNoDisponibleException si la instalación está ocupada o cerrada en esas horas
	 * @throws ValorInvalidoException           si el tipo, la hora, la duración o la lista de convocados no son válidos
	 */
	public void crearSesionEntrenamiento(String tipo, LocalDate fecha, int horaInicio, int duracion, String idInstalacion,
			String[] convocados) throws FueraDeTurnoException, ElementoNoEncontradoException, InstalacionNoDisponibleException,
			ValorInvalidoException {
		// equalsIgnoreCase compara textos sin importar mayúsculas; true si la sesión es de equipo.
		boolean esEquipo = tipo.equalsIgnoreCase("equipo");
		// Validación del tipo: solo se admiten "equipo" o "raqueta".
		if (!esEquipo && !tipo.equalsIgnoreCase("raqueta")) {
			throw new ValorInvalidoException("El tipo de sesión debe ser equipo o raqueta");
		}
		// Convierte minutos a horas completas: Math.ceil redondea hacia arriba (90 min → 2 h); se divide entre 60.0 para no perder decimales.
		int numeroHoras = (int) Math.ceil(duracion / 60.0);
		// Validación: duración positiva, hora no negativa y que la sesión termine antes de medianoche.
		if (duracion <= 0 || horaInicio < 0 || horaInicio + numeroHoras > 24) {
			throw new ValorInvalidoException("La hora de inicio y la duración no son válidas");
		}
		// Arreglo con cada hora que ocupa la sesión (por ejemplo 9 y 10).
		int[] horas = new int[numeroHoras];
		// Casting: el usuario se guarda como Usuario, pero aquí se sabe que es un Entrenador y se necesitan sus métodos.
		Entrenador entrenador = (Entrenador) usuario;
		// Llena el arreglo de horas y comprueba cada una contra el turno del entrenador.
		for (int i = 0; i < numeroHoras; i++) {
			horas[i] = horaInicio + i;
			// getTurno(fecha) devuelve 24 Boolean; si en esa hora no trabaja, no puede dictar la sesión.
			if (!entrenador.getTurno(fecha)[horas[i]]) {
				throw new FueraDeTurnoException("La hora " + horas[i] + " está fuera del turno del entrenador");
			}
		}
		// Busca la instalación por su id; devuelve null si no existe.
		Instalacion instalacion = central.getInstalaciones().getInstalacion(idInstalacion);
		if (instalacion == null) {
			throw new ElementoNoEncontradoException("No existe la instalación " + idInstalacion);
		}
		// La instalación debe estar libre y abierta en todas las horas pedidas.
		if (!instalacion.estaDisponible(fecha, horas)) {
			throw new InstalacionNoDisponibleException("La instalación no está disponible en ese horario");
		}
		// En una sesión de equipo se convoca exactamente un equipo, y ese equipo debe existir.
		if (esEquipo && (convocados.length != 1 || central.getEquipos().getEquipo(convocados[0]) == null)) {
			throw new ElementoNoEncontradoException("Debe convocar un equipo existente");
		}
		// Validaciones propias de una sesión de raqueta.
		if (!esEquipo) {
			// Debe haber al menos un jugador convocado.
			if (convocados.length == 0) {
				throw new ValorInvalidoException("Debe convocar al menos un jugador");
			}
			// Switch expression (Java 14+): según el tipo de instalación devuelve la disciplina que se juega allí.
			// Cada "case ... ->" produce un valor; default da null cuando la instalación no es de raqueta (por ejemplo, grupal).
			String disciplina = switch (instalacion.getTipo()) {
			case "tenis" -> "tenis";
			case "padel" -> "padel";
			case "mesa" -> "tenis de mesa";
			default -> null;
			};
			// Revisa cada jugador convocado.
			for (String idJugador : convocados) {
				// Pattern matching negado: falla si el jugador no existe o no es JugadorIndividual;
				// si sí lo es, la variable "individual" queda disponible en el resto de la condición.
				// Además, si la instalación exige una disciplina, el jugador debe practicar esa disciplina.
				if (!(central.getJugadores().getJugadorPorId(idJugador) instanceof JugadorIndividual individual)
						|| (disciplina != null && !individual.getDisciplina().equalsIgnoreCase(disciplina))) {
					throw new ElementoNoEncontradoException("El jugador " + idJugador + " no es jugador individual de " + disciplina);
				}
			}
		}
		// Todo es válido: se crea la reserva de la instalación a nombre del entrenador.
		Reserva reserva = central.getReservas().crearReserva(instalacion, fecha, horas, usuario.getUsername());
		// Según el tipo, se registra una sesión de equipo (con el id del equipo) o de raqueta (con la lista de jugadores).
		if (esEquipo) {
			central.getSesionesEntrenamiento().crearSesionEquipo(entrenador, fecha, horaInicio, duracion, reserva, convocados[0]);
		} else {
			central.getSesionesEntrenamiento().crearSesionRaqueta(entrenador, fecha, horaInicio, duracion, reserva, convocados);
		}
	}

	/**
	 * Registra si un jugador asistió a una sesión de este entrenador.
	 *
	 * @param idSesion  identificador de la sesión
	 * @param idJugador identificador del jugador
	 * @param asistio   valor de asistencia ("asistió", "llegó tarde" o "faltó"; la central también acepta las versiones sin tilde)
	 * @throws ElementoNoEncontradoException si no existe la sesión o el jugador
	 * @throws AccionNoPermitidaException    si la sesión es de otro entrenador
	 * @throws EntrenamientoException        si el modelo rechaza el registro (por ejemplo, un valor de asistencia no válido)
	 */
	public void registrarAsistencia(String idSesion, String idJugador, String asistio)
			throws ElementoNoEncontradoException, AccionNoPermitidaException, EntrenamientoException {
		// Primero comprueba que la sesión exista y sea de este entrenador.
		verificarSesionPropia(idSesion);
		// Busca al jugador; null si no existe.
		Jugador jugador = central.getJugadores().getJugadorPorId(idJugador);
		if (jugador == null) {
			throw new ElementoNoEncontradoException("No existe el jugador " + idJugador);
		}
		// Delega el registro en la central de sesiones de entrenamiento.
		central.getSesionesEntrenamiento().registrarAsistencia(idSesion, jugador, asistio);
	}

	/**
	 * Registra la evaluación (nota y comentario) de un jugador en una sesión de este entrenador.
	 *
	 * @param idSesion   identificador de la sesión
	 * @param idJugador  identificador del jugador evaluado
	 * @param evaluacion nota numérica
	 * @param comentario observación del entrenador
	 * @throws ElementoNoEncontradoException si no existe la sesión
	 * @throws AccionNoPermitidaException    si la sesión es de otro entrenador
	 * @throws EntrenamientoException        si el modelo rechaza la evaluación (por ejemplo, nota fuera de rango)
	 */
	public void registrarEvaluacion(String idSesion, String idJugador, int evaluacion, String comentario)
			throws ElementoNoEncontradoException, AccionNoPermitidaException, EntrenamientoException {
		// Comprueba propiedad de la sesión antes de modificarla.
		verificarSesionPropia(idSesion);
		// La central de sesiones valida la nota y la guarda.
		central.getSesionesEntrenamiento().registrarEvaluacion(idSesion, idJugador, evaluacion, comentario);
	}

	/**
	 * Comprueba que la sesión exista y que pertenezca al entrenador de la sesión actual.
	 * Es {@code private}: solo lo usan los métodos de esta clase.
	 *
	 * @param idSesion identificador de la sesión
	 * @throws ElementoNoEncontradoException si la sesión no existe
	 * @throws AccionNoPermitidaException    si la sesión es de otro entrenador
	 */
	private void verificarSesionPropia(String idSesion) throws ElementoNoEncontradoException, AccionNoPermitidaException {
		// Busca la sesión; devuelve null si no existe.
		SesionEntrenamiento sesion = central.getSesionesEntrenamiento().getSesion(idSesion);
		if (sesion == null) {
			throw new ElementoNoEncontradoException("No existe la sesión " + idSesion);
		}
		// Un entrenador solo puede modificar sus propias sesiones.
		if (!sesion.getEntrenadorUsername().equals(usuario.getUsername())) {
			throw new AccionNoPermitidaException("La sesión " + idSesion + " es de otro entrenador");
		}
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Sobrescribe la versión de {@link ControladorEmpleado}.
	 *
	 * @return siempre "Entrenador"
	 */
	@Override
	public String getRol() {
		return "Entrenador";
	}
}

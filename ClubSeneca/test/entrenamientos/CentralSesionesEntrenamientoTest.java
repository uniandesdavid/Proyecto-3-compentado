package entrenamientos;

// Aserciones estáticas de JUnit 5. assertEquals falla la prueba si esperado y obtenido son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertNull falla la prueba si el valor NO es null.
import static org.junit.jupiter.api.Assertions.assertNull;
// assertThrows falla la prueba si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;

// LocalDate representa una fecha (día, mes, año) sin hora.
import java.time.LocalDate;

// @BeforeEach: método que JUnit ejecuta antes de cada prueba para preparar un escenario limpio.
import org.junit.jupiter.api.BeforeEach;
// @Test: marca un método como caso de prueba.
import org.junit.jupiter.api.Test;

// Clases del modelo y excepciones propias del proyecto que usa la prueba.
import equipos.Equipo;
import excepciones.ElementoNoEncontradoException;
import excepciones.EstadoAsistenciaInvalidoException;
import excepciones.EvaluacionInvalidaException;
import excepciones.JugadorNoConvocadoException;
import excepciones.SesionIncompletaException;
import instalaciones.Instalacion;
import jugadores.JugadorConjunto;
import reservas.Reserva;
import usuarios.Entrenador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de {@link CentralSesionesEntrenamiento}, el controlador que crea las
 * sesiones de entrenamiento, registra la asistencia de los jugadores y sus evaluaciones.
 * <p>
 * Verifica que los estados de asistencia se normalizan (por ejemplo "Asistio" pasa a "asistió"),
 * que solo se aceptan los estados válidos y los jugadores convocados, que solo se evalúa a quien
 * asistió con una nota entre 1 y 5, y que cancelar la reserva elimina la sesión.
 * Cada prueba sigue el patrón Arrange-Act-Assert (preparar, actuar, comprobar).
 */
class CentralSesionesEntrenamientoTest {

	// Fecha fija de la sesión; static final porque es una constante compartida por todas las pruebas.
	private static final LocalDate DIA = LocalDate.of(2026, 10, 12);
	// Controlador de sesiones que se prueba.
	private CentralSesionesEntrenamiento central;
	// Sesión de entrenamiento del equipo EQ-1 creada en setUp.
	private SesionEntrenamiento sesion;
	// Jugador del equipo EQ-1: está convocado a la sesión.
	private JugadorConjunto pedro;
	// Jugador de otro equipo (EQ-2): NO está convocado a la sesión.
	private JugadorConjunto otro;

	/**
	 * Prepara, antes de cada prueba, un controlador nuevo con una sesión del equipo EQ-1 el día
	 * {@link #DIA} a las 16:00, durante 90 minutos, sobre una reserva de las 16 y 17 horas.
	 */
	@BeforeEach
	void setUp() {
		// Controlador vacío.
		central = new CentralSesionesEntrenamiento();
		// Equipo de fútbol Sub-17 con cupo de 20 jugadores.
		Equipo equipo = new Equipo("EQ-1", "Fútbol Sub-17 A", "Fútbol", "Sub-17", 20);
		// Pedro pertenece a EQ-1 (constructor que recibe el objeto Equipo).
		pedro = new JugadorConjunto("J1", new Socio("pedro", "pw", "Pedro", "16"), "x", 9, equipo);
		// Luis pertenece a EQ-2 (otro constructor sobrecargado: recibe el id del equipo y el deporte).
		otro = new JugadorConjunto("J2", new Socio("luis", "pw", "Luis", "16"), "x", 9, "EQ-2", "Fútbol");
		// Reserva R1 de una instalación grupal (cupo 30) para el DIA en las franjas de 16 y 17 horas.
		Reserva reserva = new Reserva("R1", new Instalacion("I1", "grupal", 30, true), DIA, new int[] { 16, 17 }, "mario");
		// Crea la sesión del equipo EQ-1, dirigida por el entrenador "mario", a las 16 h y de 90 minutos.
		sesion = central.crearSesionEquipo(new Entrenador("mario", "pw", "E"), DIA, 16, 90, reserva, "EQ-1");
	}

	/**
	 * Comprueba que la asistencia se normaliza (sin tilde o con mayúsculas se guarda en la forma
	 * canónica), que registrar dos veces al mismo jugador actualiza en vez de duplicar, y que se
	 * rechazan estados inválidos, jugadores no convocados y sesiones inexistentes.
	 *
	 * @throws Exception si un registro válido fallara.
	 */
	@Test
	void asistenciaNormalizaEstadosYRechazaInvalidos() throws Exception {
		// Act: "Asistio" (mayúscula y sin tilde) es una variante aceptada.
		central.registrarAsistencia(sesion.getIdSesion(), pedro, "Asistio");
		// Se guarda en su forma canónica "asistió".
		assertEquals("asistió", sesion.getAsistencia("J1").getAsistio());
		// El jugador también guarda la asistencia en su historial: 1 registro.
		assertEquals(1, pedro.getAsistencias().size());
		// Registrar de nuevo al mismo jugador cambia el estado de la asistencia existente.
		central.registrarAsistencia(sesion.getIdSesion(), pedro, "llegó tarde");
		// El estado quedó actualizado.
		assertEquals("llegó tarde", sesion.getAsistencia("J1").getAsistio());
		// No se creó un segundo registro: sigue habiendo 1.
		assertEquals(1, pedro.getAsistencias().size());
		// "excusado" no es uno de los estados válidos (asistió, llegó tarde, faltó).
		assertThrows(EstadoAsistenciaInvalidoException.class, () -> central.registrarAsistencia(sesion.getIdSesion(), pedro, "excusado"));
		// Luis es de EQ-2, así que no fue convocado a la sesión de EQ-1.
		assertThrows(JugadorNoConvocadoException.class, () -> central.registrarAsistencia(sesion.getIdSesion(), otro, "asistió"));
		// La sesión "SES-99" no existe.
		assertThrows(ElementoNoEncontradoException.class, () -> central.registrarAsistencia("SES-99", pedro, "asistió"));
	}

	/**
	 * Comprueba que solo se evalúa a un jugador que asistió (sin asistencia o con "faltó" se lanza
	 * {@link SesionIncompletaException}) y que la nota debe estar entre 1 y 5 (0 y 6 se rechazan).
	 *
	 * @throws Exception si un registro válido fallara.
	 */
	@Test
	void evaluacionSoloParaQuienAsistioYEntre1y5() throws Exception {
		// Sin asistencia registrada todavía no se puede evaluar.
		assertThrows(SesionIncompletaException.class, () -> central.registrarEvaluacion(sesion.getIdSesion(), "J1", 4, "x"));
		// Pedro faltó.
		central.registrarAsistencia(sesion.getIdSesion(), pedro, "faltó");
		// A quien faltó tampoco se le evalúa.
		assertThrows(SesionIncompletaException.class, () -> central.registrarEvaluacion(sesion.getIdSesion(), "J1", 4, "x"));
		// Se corrige: Pedro sí asistió.
		central.registrarAsistencia(sesion.getIdSesion(), pedro, "asistió");
		// 0 está por debajo del rango 1..5.
		assertThrows(EvaluacionInvalidaException.class, () -> central.registrarEvaluacion(sesion.getIdSesion(), "J1", 0, "x"));
		// 6 está por encima del rango 1..5.
		assertThrows(EvaluacionInvalidaException.class, () -> central.registrarEvaluacion(sesion.getIdSesion(), "J1", 6, "x"));
		// Act: evaluación válida con nota 4 y un comentario.
		central.registrarEvaluacion(sesion.getIdSesion(), "J1", 4, "Buena definición");
		// La nota quedó guardada en la asistencia del jugador.
		assertEquals(4, sesion.getAsistencia("J1").getEvaluacion());
		// El comentario también.
		assertEquals("Buena definición", sesion.getAsistencia("J1").getComentario());
	}

	/**
	 * Comprueba el filtro de sesiones por rango de fechas (incluye los extremos) y que cancelar
	 * la reserva R1 elimina la sesión que dependía de ella.
	 */
	@Test
	void cancelarPorReservaYFiltroPorFechas() {
		// Rango [DIA, DIA]: incluye el día de la sesión, así que hay 1.
		assertEquals(1, central.getSesionesEntre(DIA, DIA).size());
		// plusDays devuelve una fecha nueva sumando días; del día siguiente al tercero no hay sesiones.
		assertEquals(0, central.getSesionesEntre(DIA.plusDays(1), DIA.plusDays(3)).size());
		// Act: cancelar la reserva R1 borra las sesiones que la usaban.
		central.cancelarSesionPorReserva("R1");
		// Buscar la sesión ahora devuelve null porque ya no existe.
		assertNull(central.getSesion(sesion.getIdSesion()));
	}
}

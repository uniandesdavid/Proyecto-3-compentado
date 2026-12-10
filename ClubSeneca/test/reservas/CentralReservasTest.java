package reservas;

// Aserciones estáticas de JUnit 5. assertEquals falla si esperado y obtenido difieren.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertNotNull falla si el valor es null.
import static org.junit.jupiter.api.Assertions.assertNotNull;
// assertNull falla si el valor no es null.
import static org.junit.jupiter.api.Assertions.assertNull;
// assertThrows falla si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// LocalDate: fecha sin hora. LocalDateTime: fecha con hora.
import java.time.LocalDate;
import java.time.LocalDateTime;
// List: lista ordenada; List.of crea listas inmutables.
import java.util.List;

// @BeforeEach: se ejecuta antes de cada prueba. @Test: marca un caso de prueba.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import excepciones.InstalacionNoDisponibleException;
import instalaciones.Instalacion;

/**
 * Pruebas unitarias (JUnit 5) de {@link Reserva} y {@link CentralReservas}, el controlador que crea
 * y cancela reservas de instalaciones.
 * <p>
 * Verifica cuándo dos reservas se cruzan, que no se crean reservas cruzadas, que al cancelar se
 * libera la hora, que al reducir el horario se cancelan solo las reservas que quedan fuera, y las
 * consultas de reservas futuras, en curso y entre fechas.
 */
class CentralReservasTest {

	// Fecha fija de las reservas.
	private static final LocalDate DIA = LocalDate.of(2026, 10, 17);
	// Controlador bajo prueba.
	private CentralReservas reservas;
	// Cancha de tenis que se reserva.
	private Instalacion cancha;

	/**
	 * Crea un controlador vacío y una cancha de tenis libre antes de cada prueba.
	 */
	@BeforeEach
	void setUp() {
		reservas = new CentralReservas();
		cancha = new Instalacion("I1", "tenis", 4, false);
	}

	/**
	 * Comprueba {@link Reserva#cruzaCon}: una reserva de 10 y 11 h se cruza con otra de 11 y 12 h
	 * (comparten las 11), no con una de 12 h ni con otro día. También comprueba que a las 10:30
	 * la reserva está en curso.
	 */
	@Test
	void cruzaConMismaFechaYHora() {
		// Reserva(id, instalación, fecha, horas, usuario).
		Reserva reserva = new Reserva("R1", cancha, DIA, new int[] { 10, 11 }, "ana");
		// Comparten la hora 11.
		assertTrue(reserva.cruzaCon(DIA, new int[] { 11, 12 }));
		// La hora 12 no está reservada.
		assertFalse(reserva.cruzaCon(DIA, new int[] { 12 }));
		// Otro día no se cruza.
		assertFalse(reserva.cruzaCon(DIA.plusDays(1), new int[] { 10 }));
		// atTime(10, 30) convierte la fecha en fecha-hora a las 10:30, dentro de la reserva.
		assertTrue(reserva.estaEnCurso(DIA.atTime(10, 30)));
	}

	/**
	 * Comprueba que no se puede reservar una hora ya reservada y que, al cancelar la reserva, la
	 * hora vuelve a estar libre y otra persona puede reservarla.
	 *
	 * @throws Exception si una reserva válida o la cancelación fallaran.
	 */
	@Test
	void crearReservaRechazaCruces() throws Exception {
		// Ana reserva las 10.
		Reserva reserva = reservas.crearReserva(cancha, DIA, new int[] { 10 }, "ana");
		assertEquals("ana", reserva.getReservadoPor());
		// Luis intenta la misma hora: no está disponible.
		assertThrows(InstalacionNoDisponibleException.class, () -> reservas.crearReserva(cancha, DIA, new int[] { 10 }, "luis"));
		// Act: se cancela la reserva de ana.
		reservas.cancelarReserva(reserva.getIdReserva());
		// La hora vuelve a estar disponible en la instalación.
		assertTrue(cancha.estaDisponible(DIA, new int[] { 10 }));
		// Ahora luis sí puede reservar.
		assertNotNull(reservas.crearReserva(cancha, DIA, new int[] { 10 }, "luis"));
	}

	/**
	 * Comprueba que, al cambiar el horario a 7-19 h, se cancela solo la reserva de las 20 h (queda
	 * fuera del horario) y se conserva la de las 10 h. El método devuelve los ids cancelados para
	 * poder avisar a los usuarios.
	 *
	 * @throws Exception si alguna reserva válida fallara.
	 */
	@Test
	void cancelarReservasFueraDeHorario() throws Exception {
		// Una reserva dentro del nuevo horario y otra fuera.
		Reserva dentro = reservas.crearReserva(cancha, DIA, new int[] { 10 }, "ana");
		Reserva fuera = reservas.crearReserva(cancha, DIA, new int[] { 20 }, "luis");
		// Nuevo horario: abierta de 7 a 19 inclusive.
		Boolean[] horario = new Boolean[24];
		for (int h = 0; h < 24; h++) {
			horario[h] = h >= 7 && h <= 19;
		}
		// Act: cancela las reservas de I1 que quedan fuera del horario.
		List<String> canceladas = reservas.cancelarReservasFueraDeHorario("I1", DIA, horario);
		// Solo se canceló la de las 20 h.
		assertEquals(List.of(fuera.getIdReserva()), canceladas);
		// La de las 10 h sigue existiendo; la de las 20 h ya no.
		assertNotNull(reservas.getReserva(dentro.getIdReserva()));
		assertNull(reservas.getReserva(fuera.getIdReserva()));
	}

	/**
	 * Comprueba las consultas relativas al momento actual: una reserva dentro de un año cuenta como
	 * futura para I1 (no para I2), y una reserva para la hora actual está en curso para su usuario
	 * (luis) pero no para otro (ana). Se usan LocalDate.now() y LocalDateTime.now() para que la
	 * prueba funcione cualquier día que se ejecute.
	 *
	 * @throws Exception si la reserva futura fallara.
	 */
	@Test
	void reservasFuturasYEnCurso() throws Exception {
		// Reserva dentro de un año: siempre en el futuro.
		reservas.crearReserva(cancha, LocalDate.now().plusYears(1), new int[] { 10 }, "ana");
		assertTrue(reservas.tieneReservasFuturas("I1"));
		// I2 no tiene reservas.
		assertFalse(reservas.tieneReservasFuturas("I2"));
		// Momento actual.
		LocalDateTime ahora = LocalDateTime.now();
		// agregarReserva la guarda sin validar el horario (crearReserva fallaría de noche, fuera de 6-21 h).
		// toLocalDate() toma solo la fecha y getHour() la hora actual.
		reservas.agregarReserva(new Reserva("R-X", cancha, ahora.toLocalDate(), new int[] { ahora.getHour() }, "luis"));
		// Luis tiene una reserva en curso ahora mismo; ana no.
		assertNotNull(reservas.getReservaEnCurso("luis", ahora));
		assertNull(reservas.getReservaEnCurso("ana", ahora));
	}

	/**
	 * Comprueba que las reservas entre dos fechas se filtran (la de dos días después queda fuera)
	 * y se ordenan por fecha y hora: la de las 8 h (de "c") va antes que la de las 15 h (de "a"),
	 * aunque se creó después.
	 *
	 * @throws Exception si alguna reserva válida fallara.
	 */
	@Test
	void reservasEntreFechasOrdenadas() throws Exception {
		// Una reserva fuera del rango y dos dentro, creadas en desorden.
		reservas.crearReserva(cancha, DIA.plusDays(2), new int[] { 9 }, "b");
		reservas.crearReserva(cancha, DIA, new int[] { 15 }, "a");
		reservas.crearReserva(cancha, DIA, new int[] { 8 }, "c");
		// Rango: DIA y el día siguiente.
		List<Reserva> lista = reservas.getReservasEntre(DIA, DIA.plusDays(1));
		// Solo dos reservas en el rango.
		assertEquals(2, lista.size());
		// La primera es la más temprana (8 h, de "c").
		assertEquals("c", lista.get(0).getReservadoPor());
	}
}

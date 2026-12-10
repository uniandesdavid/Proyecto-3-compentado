package instalaciones;

// Aserciones estáticas de JUnit 5. assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertThrows falla si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// LocalDate representa una fecha sin hora.
import java.time.LocalDate;
// Arrays.equals compara dos arreglos elemento por elemento.
import java.util.Arrays;

// @Test marca un caso de prueba.
import org.junit.jupiter.api.Test;

// Excepciones propias que lanzan las instalaciones.
import excepciones.InstalacionNoDisponibleException;
import excepciones.ValorInvalidoException;

/**
 * Pruebas unitarias (JUnit 5) de {@link Instalacion} y {@link CentralInstalaciones}.
 * <p>
 * Verifica cuántos jugadores admite cada tipo de instalación según la modalidad, el horario por
 * defecto (de 6 a 21 h), la reserva y liberación de horas, que al cambiar el horario de un día no
 * se pierden las horas ya reservadas y que el controlador respeta el máximo de instalaciones de un
 * tipo reservadas a la vez. Cada prueba arma sus propios objetos (no hay {@code @BeforeEach}).
 */
class InstalacionTest {

	// Fecha fija (sábado 17/10/2026) para todas las reservas de las pruebas.
	private static final LocalDate DIA = LocalDate.of(2026, 10, 17);

	/**
	 * Comprueba la capacidad según el tipo y la modalidad:
	 * <ul>
	 * <li>Pádel: siempre 4 jugadores (solo se juega en dobles).</li>
	 * <li>Tenis y mesa: 2 en sencillos, 4 en dobles; sin modalidad, 2 o 4.</li>
	 * <li>Otros tipos (grupal): de 1 hasta su capacidad (30).</li>
	 * </ul>
	 */
	@Test
	void capacidadSegunTipoYModalidad() {
		// Instalacion(id, tipo, capacidad, techada).
		Instalacion padel = new Instalacion("I1", "padel", 4, true);
		// Pádel en dobles con 4: sí.
		assertTrue(padel.admiteJugadores(4, "dobles"));
		// Pádel con 2 jugadores: no, el pádel exige 4.
		assertFalse(padel.admiteJugadores(2, "sencillos"));
		Instalacion tenis = new Instalacion("I2", "tenis", 4, false);
		// Tenis sencillos = 2 jugadores; dobles = 4.
		assertTrue(tenis.admiteJugadores(2, "sencillos"));
		assertTrue(tenis.admiteJugadores(4, "dobles"));
		// 4 jugadores no es sencillos, y 3 no es dobles.
		assertFalse(tenis.admiteJugadores(4, "sencillos"));
		assertFalse(tenis.admiteJugadores(3, "dobles"));
		Instalacion mesa = new Instalacion("I3", "mesa", 4, false);
		// Sin modalidad (null) la mesa acepta 2 o 4.
		assertTrue(mesa.admiteJugadores(2, null));
		assertTrue(mesa.admiteJugadores(4, null));
		Instalacion grupal = new Instalacion("I4", "grupal", 30, true);
		// Un espacio grupal acepta hasta su capacidad (30) y no más.
		assertTrue(grupal.admiteJugadores(30, null));
		assertFalse(grupal.admiteJugadores(31, null));
	}

	/**
	 * Comprueba el horario por defecto (abierta de 6 a 21 h) y el ciclo de una reserva: reservar
	 * ocupa la hora, reservar de nuevo la misma hora falla y liberar la deja disponible otra vez.
	 *
	 * @throws Exception si la primera reserva válida fallara.
	 */
	@Test
	void horarioPorDefectoYReservas() throws Exception {
		Instalacion tenis = new Instalacion("I1", "tenis", 4, false);
		// 6 y 21 están dentro del horario por defecto.
		assertTrue(tenis.estaDisponible(DIA, new int[] { 6, 21 }));
		// A las 22 ya está cerrada.
		assertFalse(tenis.estaDisponible(DIA, new int[] { 22 }));
		// Pedir cero horas no tiene sentido: se responde que no está disponible.
		assertFalse(tenis.estaDisponible(DIA, new int[0]));
		// Act: reserva la hora 10.
		tenis.agregarReserva(DIA, new int[] { 10 });
		assertTrue(tenis.estaReservada(DIA, new int[] { 10 }));
		// La hora 10 ya está ocupada: una segunda reserva lanza InstalacionNoDisponibleException.
		assertThrows(InstalacionNoDisponibleException.class, () -> tenis.agregarReserva(DIA, new int[] { 10 }));
		// Al liberar la hora (por ejemplo, al cancelar la reserva) vuelve a estar disponible.
		tenis.liberarHoras(DIA, new int[] { 10 });
		assertTrue(tenis.estaDisponible(DIA, new int[] { 10 }));
	}

	/**
	 * Comprueba que cambiar el horario de un día (ahora de 7 a 19 h) guarda el nuevo horario pero
	 * conserva la hora 10 como reservada: una reserva existente no se pierde por cambiar el horario.
	 * Además, las 21 quedan cerradas y las 7 abiertas según el nuevo horario.
	 *
	 * @throws Exception si la reserva inicial fallara.
	 */
	@Test
	void cambiarHorarioConservaHorasReservadas() throws Exception {
		Instalacion padel = new Instalacion("I1", "padel", 4, true);
		// Reserva la hora 10 antes de cambiar el horario.
		padel.agregarReserva(DIA, new int[] { 10 });
		// Arreglo de 24 posiciones (una por hora); se usa Boolean (objeto) como pide el modelo.
		Boolean[] nuevo = new Boolean[24];
		// Abierta de 7 a 19 inclusive: la expresión booleana se guarda directamente en cada posición.
		for (int h = 0; h < 24; h++) {
			nuevo[h] = h >= 7 && h <= 19;
		}
		// Act: cambia el horario de ese día.
		padel.setHorario(DIA, nuevo);
		// Arrays.equals compara el contenido de los arreglos (== compararía solo las referencias).
		assertTrue(Arrays.equals(nuevo, padel.getHorario().get(DIA)));
		// La hora 10 sigue reservada, por lo tanto no disponible.
		assertFalse(padel.estaDisponible(DIA, new int[] { 10 }));
		// Las 21 quedan fuera del nuevo horario.
		assertFalse(padel.estaDisponible(DIA, new int[] { 21 }));
		// Las 7 quedan dentro del nuevo horario y libres.
		assertTrue(padel.estaDisponible(DIA, new int[] { 7 }));
	}

	/**
	 * Comprueba que el controlador limita cuántas instalaciones de un tipo pueden estar reservadas
	 * a la misma hora. Hay 3 canchas de pádel pero el máximo simultáneo es 2: con dos reservadas
	 * a las 10 ya no hay cupo a esa hora, sí a las 11, y un tipo sin máximo (tenis) siempre tiene
	 * cupo. Una instalación con capacidad 0 se rechaza.
	 *
	 * @throws Exception si crear o reservar una instalación válida fallara.
	 */
	@Test
	void centralControlaMaximoSimultaneas() throws Exception {
		CentralInstalaciones central = new CentralInstalaciones();
		// Crea tres canchas de pádel; el controlador les asigna ids INS-1, INS-2 e INS-3.
		for (int i = 0; i < 3; i++) {
			central.agregarInstalacion("padel", 4, true);
		}
		// Como máximo 2 canchas de pádel reservadas a la vez.
		central.setMaximoSimultaneas("padel", 2);
		// Inicializador de arreglo con la hora 10.
		int[] diez = { 10 };
		// Aún no hay reservas: hay cupo.
		assertTrue(central.hayCupoSimultaneo("padel", DIA, diez));
		// Reserva dos canchas a las 10.
		central.getInstalacion("INS-1").agregarReserva(DIA, diez);
		central.getInstalacion("INS-2").agregarReserva(DIA, diez);
		// Ya se alcanzó el máximo de 2 a las 10, aunque INS-3 esté libre.
		assertFalse(central.hayCupoSimultaneo("padel", DIA, diez));
		// A las 11 no hay reservas: hay cupo.
		assertTrue(central.hayCupoSimultaneo("padel", DIA, new int[] { 11 }));
		// Tenis no tiene máximo configurado: siempre hay cupo.
		assertTrue(central.hayCupoSimultaneo("tenis", DIA, diez));
		// Una instalación debe admitir al menos 1 jugador.
		assertThrows(ValorInvalidoException.class, () -> central.agregarInstalacion("mesa", 0, true));
	}
}

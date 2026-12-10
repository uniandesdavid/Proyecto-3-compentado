package partidos;

// Aserciones estáticas de JUnit 5. assertEquals falla si esperado y obtenido difieren.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera; el segundo argumento opcional es el mensaje
// que JUnit muestra si la prueba falla.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertSame falla si los dos argumentos no son el mismo objeto (compara referencias con ==).
import static org.junit.jupiter.api.Assertions.assertSame;
// assertThrows falla si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// LocalDateTime: fecha y hora del partido.
import java.time.LocalDateTime;
// Arrays: utilidades para copiar arreglos (copyOf, copyOfRange).
import java.util.Arrays;

// @BeforeEach: se ejecuta antes de cada prueba. @Test: marca un caso de prueba.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Modelo y excepciones de negocio que lanza el controlador de partidos.
import amonestaciones.AmonestacionFutbol;
import equipos.Equipo;
import excepciones.EquiposIncompatiblesException;
import excepciones.JugadorNoInscritoException;
import excepciones.JugadorSuspendidoException;
import excepciones.MarcadorInvalidoException;
import excepciones.MinimoJugadoresException;
import jugadores.CentralJugadores;
import jugadores.Jugador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de {@link Partidos}, el controlador que programa partidos internos,
 * registra marcadores y amonestaciones, aplica suspensiones y anonimiza el historial.
 * <p>
 * Reglas comprobadas: mínimo de jugadores habilitados por deporte (fútbol 7, baloncesto 5,
 * voleibol 6), equipos del mismo deporte y categoría, habilitados que pertenezcan al equipo, marcador
 * sin negativos ni empates (salvo fútbol) y registrado una sola vez, y suspensiones que se cumplen en
 * el partido siguiente al de la amonestación.
 */
class PartidosTest {

	// Fecha y hora fijas de los partidos programados.
	private static final LocalDateTime FECHA = LocalDateTime.of(2026, 10, 15, 15, 0);
	// Controlador de jugadores que usa Partidos para buscar y suspender jugadores.
	private CentralJugadores jugadores;
	// Controlador bajo prueba.
	private Partidos partidos;
	// Contador para generar usuarios distintos (s1, s2, ...) en el método auxiliar equipo().
	private int socios;

	/**
	 * Crea controladores vacíos antes de cada prueba; Partidos recibe el de jugadores
	 * (inyección de dependencia por constructor).
	 */
	@BeforeEach
	void setUp() {
		jugadores = new CentralJugadores();
		partidos = new Partidos(jugadores);
	}

	/**
	 * Método auxiliar: crea un equipo con {@code n} jugadores nuevos inscritos. La edad de cada socio
	 * se elige según la categoría (14 años para Sub-15 y 16 para las demás) para cumplir la regla
	 * de categoría por edad.
	 *
	 * @param id        id y nombre del equipo.
	 * @param deporte   deporte del equipo.
	 * @param categoria categoría del equipo.
	 * @param n         cantidad de jugadores a inscribir.
	 * @return el equipo con sus jugadores.
	 * @throws Exception si alguna inscripción fallara.
	 */
	private Equipo equipo(String id, String deporte, String categoria, int n) throws Exception {
		// Cupo de 30 para no llegar al límite.
		Equipo equipo = new Equipo(id, id, deporte, categoria, 30);
		for (int i = 1; i <= n; i++) {
			// ++socios genera un usuario nuevo en cada vuelta; el ternario elige la edad.
			Socio socio = new Socio("s" + (++socios), "pw", "S" + socios, categoria.equals("Sub-15") ? "14" : "16");
			// El controlador valida y crea el jugador con la camiseta i.
			Jugador j = jugadores.inscribirJugadorConjunto(socio, deporte, "x", i, equipo);
			// Se agrega a la plantilla y el socio recuerda su jugador.
			equipo.inscribirJugador(j);
			socio.agregarJugador(j.getIdJugador());
		}
		return equipo;
	}

	/**
	 * Método auxiliar: devuelve los ids de los primeros {@code n} jugadores del equipo.
	 * Es static porque no usa atributos de la instancia.
	 *
	 * @param equipo equipo del que se toman los jugadores.
	 * @param n      cantidad de ids.
	 * @return arreglo con los primeros {@code n} ids.
	 */
	private static String[] primeros(Equipo equipo, int n) {
		// Arrays.copyOf copia los primeros n elementos en un arreglo nuevo.
		return Arrays.copyOf(equipo.getJugadoresIds(), n);
	}

	/**
	 * Comprueba los mínimos: baloncesto 5 (4 no alcanza), voleibol 6 (5 no alcanza) y fútbol 7
	 * (6 no alcanza). Solo importa el largo del arreglo, por eso se usan arreglos vacíos de tamaño n.
	 */
	@Test
	void minimoDeJugadoresPorDeporte() {
		// new String[5] crea un arreglo de 5 posiciones (con null): solo se mira su largo.
		assertTrue(partidos.verificarMinimoJugadores("Baloncesto", new String[5]));
		assertFalse(partidos.verificarMinimoJugadores("Baloncesto", new String[4]));
		assertTrue(partidos.verificarMinimoJugadores("Voleibol", new String[6]));
		assertFalse(partidos.verificarMinimoJugadores("Voleibol", new String[5]));
		// "futbol" sin tilde: mínimo 7, así que 6 no alcanza.
		assertFalse(partidos.verificarMinimoJugadores("futbol", new String[6]));
	}

	/**
	 * Comprueba que "Fútbol" escrito con tilde (como lo usa el club) también exige 7 jugadores.
	 * Es una prueba de regresión: protege contra un error en el que la tilde hacía fallar la regla.
	 */
	@Test
	void minimoDeFutbolConTildeComoLoUsaElClub() {
		// El texto final es el mensaje que JUnit mostrará si la aserción falla.
		assertFalse(partidos.verificarMinimoJugadores("Fútbol", new String[6]), "Fútbol (con tilde) debe exigir 7 jugadores");
	}

	/**
	 * Comprueba las validaciones al programar un partido interno, en este orden: deportes distintos,
	 * categorías distintas, el mismo equipo contra sí mismo, mínimo de jugadores y habilitados que
	 * no son del equipo. Al final programa un partido válido y verifica que se guardó.
	 *
	 * @throws Exception si crear los equipos o el partido válido fallara.
	 */
	@Test
	void programarValidaEquiposYHabilitados() throws Exception {
		// Arrange: dos equipos de baloncesto Sub-17, uno de voleibol Sub-17 y uno de baloncesto Sub-15.
		Equipo a = equipo("BA", "Baloncesto", "Sub-17", 6);
		Equipo b = equipo("BB", "Baloncesto", "Sub-17", 6);
		Equipo v = equipo("VA", "Voleibol", "Sub-17", 7);
		Equipo c = equipo("BC", "Baloncesto", "Sub-15", 6);
		// Baloncesto contra voleibol: deportes distintos.
		assertThrows(EquiposIncompatiblesException.class, () -> partidos.programarPartidoInterno(a, v, FECHA, primeros(a, 5), primeros(v, 6)));
		// Sub-17 contra Sub-15: categorías distintas.
		assertThrows(EquiposIncompatiblesException.class, () -> partidos.programarPartidoInterno(a, c, FECHA, primeros(a, 5), primeros(c, 5)));
		// Un equipo no juega contra sí mismo.
		assertThrows(EquiposIncompatiblesException.class, () -> partidos.programarPartidoInterno(a, a, FECHA, primeros(a, 5), primeros(a, 5)));
		// 4 habilitados no alcanzan el mínimo de 5 del baloncesto.
		assertThrows(MinimoJugadoresException.class, () -> partidos.programarPartidoInterno(a, b, FECHA, primeros(a, 4), primeros(b, 5)));
		// Para el equipo a se pasan jugadores de b: no están inscritos en a.
		assertThrows(JugadorNoInscritoException.class, () -> partidos.programarPartidoInterno(a, b, FECHA, primeros(b, 5), primeros(b, 5)));
		// Act: partido válido con 5 habilitados por lado.
		PartidoInterno partido = partidos.programarPartidoInterno(a, b, FECHA, primeros(a, 5), primeros(b, 5));
		// El partido toma el deporte de los equipos.
		assertEquals("Baloncesto", partido.getDeporte());
		// Buscarlo por id devuelve el mismo objeto que se creó.
		assertSame(partido, partidos.getPartido(partido.getIdPartido()));
	}

	/**
	 * Comprueba las reglas del marcador en baloncesto: no se admite empate (80-80) ni puntajes
	 * negativos; un marcador válido (82-80) cierra el partido y no se puede registrar otra vez.
	 *
	 * @throws Exception si crear los equipos, el partido o el marcador válido fallara.
	 */
	@Test
	void marcadorSinEmpatesEnBaloncestoNiNegativos() throws Exception {
		Equipo a = equipo("BA", "Baloncesto", "Sub-17", 5);
		Equipo b = equipo("BB", "Baloncesto", "Sub-17", 5);
		PartidoInterno partido = partidos.programarPartidoInterno(a, b, FECHA, primeros(a, 5), primeros(b, 5));
		// Se guarda el id en una variable local para usarlo dentro de las lambdas
		// (las lambdas solo pueden usar variables locales que no cambian: "efectivamente finales").
		String id = partido.getIdPartido();
		// Empate en baloncesto.
		assertThrows(MarcadorInvalidoException.class, () -> partidos.registrarMarcador(id, 80, 80));
		// Puntaje negativo.
		assertThrows(MarcadorInvalidoException.class, () -> partidos.registrarMarcador(id, -1, 3));
		// Act: marcador válido.
		partidos.registrarMarcador(id, 82, 80);
		// El partido queda cerrado con el puntaje del equipo 1 guardado.
		assertTrue(partido.getCerrado());
		assertEquals(82, partido.getPuntuacionEquipo1());
		// Ya tiene marcador: no se puede registrar otro.
		assertThrows(MarcadorInvalidoException.class, () -> partidos.registrarMarcador(id, 90, 80));
	}

	/**
	 * Comprueba el ciclo de suspensiones. En el partido 1: carlos recibe 2 amarillas y mario 1 roja
	 * (ambos quedan suspendidos); andrés recibe 1 amarilla (no se suspende). Cerrar el partido 1 no
	 * descuenta la suspensión, porque se cumple en el partido siguiente. No se puede programar un
	 * partido con suspendidos habilitados; al jugarse el partido 2 sin ellos, quedan habilitados.
	 *
	 * @throws Exception si alguna operación válida fallara.
	 */
	@Test
	void amonestacionesSuspendenYSeCumplenEnElSiguientePartido() throws Exception {
		// Dos equipos de voleibol: a con 7 jugadores y b con 8.
		Equipo a = equipo("VA", "Voleibol", "Sub-17", 7);
		Equipo b = equipo("VB", "Voleibol", "Sub-17", 8);
		// Los 6 habilitados de b en el primer partido.
		String[] hb = primeros(b, 6);
		PartidoInterno p1 = partidos.programarPartidoInterno(a, b, FECHA, primeros(a, 6), hb);
		// Los tres primeros jugadores de b.
		Jugador carlos = jugadores.getJugadorPorId(hb[0]);
		Jugador mario = jugadores.getJugadorPorId(hb[1]);
		Jugador andres = jugadores.getJugadorPorId(hb[2]);
		// AmonestacionFutbol(jugador, amarillas, rojas): carlos 2 amarillas, mario 1 roja, andrés 1 amarilla.
		partidos.registrarAmonestacion(p1.getIdPartido(), carlos, new AmonestacionFutbol(carlos.getIdJugador(), 2, 0));
		partidos.registrarAmonestacion(p1.getIdPartido(), mario, new AmonestacionFutbol(mario.getIdJugador(), 0, 1));
		partidos.registrarAmonestacion(p1.getIdPartido(), andres, new AmonestacionFutbol(andres.getIdJugador(), 1, 0));
		// 2 amarillas y 1 roja suspenden; 1 amarilla no.
		assertTrue(carlos.estaSuspendido());
		assertTrue(mario.estaSuspendido());
		assertFalse(andres.estaSuspendido());
		// Se cierra el partido 1.
		partidos.registrarMarcador(p1.getIdPartido(), 3, 1);
		// Carlos sigue suspendido: la amonestación fue en este mismo partido.
		assertTrue(carlos.estaSuspendido(), "La suspensión aplica al siguiente partido, no al de la tarjeta");
		// FECHA.plusDays(7) es una semana después. Programar con los mismos habilitados incluye a suspendidos.
		assertThrows(JugadorSuspendidoException.class, () -> partidos.programarPartidoInterno(a, b, FECHA.plusDays(7), primeros(a, 6), hb));
		// Arrays.copyOfRange copia las posiciones 2 a 7 (el 8 no se incluye): deja fuera a carlos y mario.
		String[] sinSuspendidos = Arrays.copyOfRange(b.getJugadoresIds(), 2, 8);
		PartidoInterno p2 = partidos.programarPartidoInterno(a, b, FECHA.plusDays(7), primeros(a, 6), sinSuspendidos);
		// Al cerrar el partido 2 se descuenta la fecha de suspensión.
		partidos.registrarMarcador(p2.getIdPartido(), 3, 0);
		assertFalse(carlos.estaSuspendido());
		assertFalse(mario.estaSuspendido());
	}

	/**
	 * Comprueba la anonimización del historial: al borrar un jugador, su id se reemplaza por el del
	 * jugador anónimo en los partidos; al borrar un equipo, se reemplaza por un equipo anónimo. Así
	 * los partidos antiguos siguen siendo consistentes.
	 *
	 * @throws Exception si crear los equipos o el partido fallara.
	 */
	@Test
	void reemplazarJugadorYEquipoEnHistorial() throws Exception {
		Equipo a = equipo("BA", "Baloncesto", "Sub-17", 5);
		Equipo b = equipo("BB", "Baloncesto", "Sub-17", 5);
		PartidoInterno partido = partidos.programarPartidoInterno(a, b, FECHA, primeros(a, 5), primeros(b, 5));
		// Primer jugador del equipo a.
		String id = a.getJugadoresIds()[0];
		// Act: lo reemplaza por el jugador anónimo en todo el historial.
		partidos.reemplazarJugadorEnHistorial(id, jugadores.getJugadorAnonimo());
		// Su id ya no figura como habilitado; el del anónimo sí.
		assertFalse(partido.estaHabilitado(id));
		assertTrue(partido.estaHabilitado(CentralJugadores.ID_ANONIMO));
		// Equipo anónimo que reemplaza a "BA".
		Equipo anonimo = new Equipo("EQ-ANONIMO", "Equipo anónimo", "", "", 0);
		partidos.reemplazarEquipoEnHistorial("BA", anonimo);
		// El partido ahora apunta al mismo objeto anónimo.
		assertSame(anonimo, partido.getEquipo1());
	}
}

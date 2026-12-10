package jugadores;

// Aserciones estáticas de JUnit 5.
// assertEquals falla si esperado y obtenido difieren (con delta para decimales).
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertNotNull falla si el valor es null.
import static org.junit.jupiter.api.Assertions.assertNotNull;
// assertNull falla si el valor no es null.
import static org.junit.jupiter.api.Assertions.assertNull;
// assertSame falla si los dos argumentos no son EXACTAMENTE el mismo objeto (compara con ==).
import static org.junit.jupiter.api.Assertions.assertSame;
// assertThrows falla si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// @BeforeEach: se ejecuta antes de cada prueba. @Test: marca un caso de prueba.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Modelo y excepciones de negocio que lanza el controlador de jugadores.
import equipos.Equipo;
import excepciones.CamisetaRepetidaException;
import excepciones.CategoriaEdadException;
import excepciones.CupoEquipoExcedidoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EquipoPorDeporteException;
import excepciones.ValorInvalidoException;
import usuarios.Entrenador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de {@link CentralJugadores}, el controlador que inscribe jugadores
 * individuales y de conjunto, actualiza el ELO y verifica la compatibilidad de niveles.
 * <p>
 * El ELO se actualiza con la fórmula estándar con K = 32: el resultado esperado del ganador es
 * {@code E = 1 / (1 + 10^((Rp - Rg) / 400))} y el ganador suma {@code 32 * (1 - E)}, que es lo mismo
 * que pierde el perdedor. Cada prueba sigue el patrón Arrange-Act-Assert.
 */
class CentralJugadoresTest {

	// Controlador bajo prueba; se crea vacío antes de cada prueba.
	private CentralJugadores jugadores;
	// Socias adultas (20 años) usadas en varias pruebas.
	private Socio ana;
	private Socio sofia;

	/**
	 * Crea un controlador vacío y dos socias de 20 años antes de cada prueba.
	 */
	@BeforeEach
	void setUp() {
		jugadores = new CentralJugadores();
		ana = new Socio("ana", "pw", "Ana", "20");
		sofia = new Socio("sofia", "pw", "Sofía", "20");
	}

	/**
	 * Comprueba el ELO entre jugadoras del mismo nivel (1000 y 1000): el resultado esperado es
	 * 0,5, así que la ganadora suma 32 x 0,5 = 16 (queda en 1016) y la perdedora resta 16 (984).
	 *
	 * @throws Exception si la inscripción o la actualización fallaran.
	 */
	@Test
	void eloConK32YResultadoEsperadoIgual() throws Exception {
		// Arrange: dos jugadoras de tenis con ELO 1000.
		Jugador a = jugadores.inscribirJugadorIndividual(ana, "tenis", "Intermedio", 1000);
		Jugador s = jugadores.inscribirJugadorIndividual(sofia, "tenis", "Intermedio", 1000);
		// Act: ana gana a sofía (arreglos de ganadores y perdedores emparejados por posición).
		jugadores.actualizarElo(new String[] { a.getIdJugador() }, new String[] { s.getIdJugador() });
		// El cast a JugadorIndividual permite llamar getElo, que no existe en la superclase Jugador.
		assertEquals(1016, ((JugadorIndividual) a).getElo(), 0.001);
		assertEquals(984, ((JugadorIndividual) s).getElo(), 0.001);
	}

	/**
	 * Comprueba que si gana la favorita (1200 contra 1000) suma menos de 16 puntos, porque se
	 * esperaba que ganara; y que los puntos que gana una los pierde la otra (la suma sigue en 2200).
	 *
	 * @throws Exception si la inscripción o la actualización fallaran.
	 */
	@Test
	void eloFavoritoGanaMenosPuntos() throws Exception {
		// Arrange: ana (1200) es favorita frente a sofía (1000).
		JugadorIndividual a = (JugadorIndividual) jugadores.inscribirJugadorIndividual(ana, "tenis", "Intermedio", 1200);
		JugadorIndividual s = (JugadorIndividual) jugadores.inscribirJugadorIndividual(sofia, "tenis", "Intermedio", 1000);
		// Act: gana la favorita.
		jugadores.actualizarElo(new String[] { a.getIdJugador() }, new String[] { s.getIdJugador() });
		// Puntos ganados por ana.
		float ganancia = a.getElo() - 1200;
		// Gana algo, pero menos que en un duelo parejo (16).
		assertTrue(ganancia > 0 && ganancia < 16);
		// El sistema ELO es de suma cero: el total se mantiene.
		assertEquals(2200, a.getElo() + s.getElo(), 0.01);
	}

	/**
	 * Comprueba que un usuario solo tiene un jugador individual por disciplina (aunque cambie la
	 * mayúscula: "TENIS"), que el nivel debe ser Principiante, Intermedio o Avanzado, y que sí puede
	 * tener jugadores en disciplinas distintas (tenis y pádel = 2 jugadores).
	 *
	 * @throws Exception si una inscripción válida fallara.
	 */
	@Test
	void jugadorIndividualUnoPorDisciplinaYNivelValido() throws Exception {
		// Primera inscripción en tenis: válida.
		jugadores.inscribirJugadorIndividual(ana, "tenis", "Intermedio", 1000);
		// Ya tiene jugador de tenis: "TENIS" es la misma disciplina.
		assertThrows(EquipoPorDeporteException.class, () -> jugadores.inscribirJugadorIndividual(ana, "TENIS", "Avanzado", 1000));
		// "Experto" no es un nivel válido.
		assertThrows(ValorInvalidoException.class, () -> jugadores.inscribirJugadorIndividual(ana, "padel", "Experto", 1000));
		// En pádel con un nivel válido sí se inscribe.
		assertNotNull(jugadores.inscribirJugadorIndividual(ana, "padel", "Avanzado", 1100));
		// Ana ahora tiene dos jugadores: tenis y pádel.
		assertEquals(2, jugadores.getJugadoresDeUsuario("ana").size());
	}

	/**
	 * Comprueba las reglas para inscribir jugadores de conjunto en un equipo de fútbol Mayores con
	 * cupo de 2: un socio no puede estar en dos equipos del mismo deporte, la camiseta no se repite,
	 * la edad debe corresponder a la categoría, el deporte debe coincidir con el del equipo y no se
	 * supera el cupo.
	 *
	 * @throws Exception si una inscripción válida fallara.
	 */
	@Test
	void reglasDeJugadorConjunto() throws Exception {
		// Equipo con cupo de solo 2 jugadores para poder probar el límite.
		Equipo mayores = new Equipo("EQ-1", "Fútbol Femenino", "Fútbol", "Mayores", 2);
		// Ana entra con la camiseta 9.
		Jugador j = jugadores.inscribirJugadorConjunto(ana, "Fútbol", "Delantera", 9, mayores);
		mayores.inscribirJugador(j);
		// El socio guarda el id de su jugador (así sabe en qué deportes juega).
		ana.agregarJugador(j.getIdJugador());
		// Ana ya juega fútbol: no puede inscribirse otra vez en fútbol.
		assertThrows(EquipoPorDeporteException.class, () -> jugadores.inscribirJugadorConjunto(ana, "Fútbol", "Defensa", 4, mayores));
		// La camiseta 9 ya la tiene ana.
		assertThrows(CamisetaRepetidaException.class, () -> jugadores.inscribirJugadorConjunto(sofia, "Fútbol", "Defensa", 9, mayores));
		// Sofía tiene 20 años: no puede jugar en un equipo Sub-17.
		assertThrows(CategoriaEdadException.class,
				() -> jugadores.inscribirJugadorConjunto(sofia, "Fútbol", "Defensa", 4, new Equipo("EQ-2", "Sub", "Fútbol", "Sub-17", 20)));
		// El equipo es de fútbol, no de baloncesto.
		assertThrows(EquipoPorDeporteException.class, () -> jugadores.inscribirJugadorConjunto(sofia, "Baloncesto", "Base", 4, mayores));
		// Sofía con la camiseta 4: válida; el equipo queda lleno (2 de 2).
		Jugador s = jugadores.inscribirJugadorConjunto(sofia, "Fútbol", "Defensa", 4, mayores);
		mayores.inscribirJugador(s);
		// Una tercera jugadora excede el cupo.
		Socio otra = new Socio("eva", "pw", "Eva", "25");
		assertThrows(CupoEquipoExcedidoException.class, () -> jugadores.inscribirJugadorConjunto(otra, "Fútbol", "Arquera", 1, mayores));
	}

	/**
	 * Comprueba la regla de categoría por edad para menores: un niño de 14 años entra en Sub-15,
	 * pero un joven de 16 no puede jugar en Mayores.
	 *
	 * @throws Exception si la inscripción válida fallara.
	 */
	@Test
	void menorDeEdadEntraEnSuCategoria() throws Exception {
		// 14 años cabe en Sub-15.
		Socio nino = new Socio("nino", "pw", "Niño", "14");
		assertNotNull(jugadores.inscribirJugadorConjunto(nino, "Fútbol", "Volante", 8, new Equipo("EQ-3", "Sub-15", "Fútbol", "Sub-15", 20)));
		// 16 años no corresponde a Mayores.
		Socio joven = new Socio("joven", "pw", "Joven", "16");
		assertThrows(CategoriaEdadException.class,
				() -> jugadores.inscribirJugadorConjunto(joven, "Fútbol", "Volante", 8, new Equipo("EQ-4", "M", "Fútbol", "Mayores", 20)));
	}

	/**
	 * Comprueba la baja de un jugador (devuelve el mismo objeto y deja de encontrarse; una segunda
	 * baja falla) y que existe un jugador anónimo fijo, al que se llega por su id constante.
	 *
	 * @throws Exception si la inscripción o la primera baja fallaran.
	 */
	@Test
	void darDeBajaYAnonimo() throws Exception {
		Jugador a = jugadores.inscribirJugadorIndividual(ana, "tenis", "Intermedio", 1000);
		// darDeBajaJugador devuelve el mismo objeto que se dio de baja.
		assertSame(a, jugadores.darDeBajaJugador(a.getIdJugador()));
		// Ya no se encuentra por id.
		assertNull(jugadores.getJugadorPorId(a.getIdJugador()));
		// Dar de baja otra vez: ya no existe.
		assertThrows(ElementoNoEncontradoException.class, () -> jugadores.darDeBajaJugador(a.getIdJugador()));
		// El jugador anónimo (usado para datos de jugadores borrados) se obtiene por la constante ID_ANONIMO.
		assertSame(jugadores.getJugadorAnonimo(), jugadores.getJugadorPorId(CentralJugadores.ID_ANONIMO));
	}

	/**
	 * Comprueba la compatibilidad de niveles entre equipos de un partido: Avanzado contra
	 * Principiante no es compatible (hay dos niveles de distancia), pero un entrenador es una
	 * excepción y puede jugar con cualquiera. Un id inexistente lanza excepción.
	 *
	 * @throws Exception si una inscripción válida fallara.
	 */
	@Test
	void nivelesCompatiblesEntreEquipos() throws Exception {
		Jugador a = jugadores.inscribirJugadorIndividual(ana, "tenis", "Avanzado", 1000);
		Jugador s = jugadores.inscribirJugadorIndividual(sofia, "tenis", "Principiante", 1000);
		// Un entrenador también puede tener jugador individual.
		Jugador e = jugadores.inscribirJugadorIndividual(new Entrenador("mario", "pw", "E"), "tenis", "Principiante", 1000);
		// Avanzado vs. Principiante: incompatibles.
		assertFalse(jugadores.verificarNivelesEquipos(new String[] { a.getIdJugador() }, new String[] { s.getIdJugador() }));
		// Avanzado vs. entrenador Principiante: compatibles por ser entrenador.
		assertTrue(jugadores.verificarNivelesEquipos(new String[] { a.getIdJugador() }, new String[] { e.getIdJugador() }));
		// JUG-99 no existe.
		assertThrows(ElementoNoEncontradoException.class, () -> jugadores.verificarNivelesCompatibles("JUG-99", a.getIdJugador()));
	}
}

package jugadores;

// Aserciones estáticas de JUnit 5. assertEquals falla si esperado y obtenido difieren.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertThrows falla si el código de la lambda no lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// @Test marca un caso de prueba.
import org.junit.jupiter.api.Test;

import estadisticas.EstadisticaTenisPadel;
import usuarios.Entrenador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de {@link JugadorIndividual}: compatibilidad de niveles, la excepción
 * del entrenador, la acumulación de estadísticas y las suspensiones.
 * <p>
 * Los niveles van en orden Principiante, Intermedio, Avanzado; dos jugadores son compatibles si
 * tienen el mismo nivel o niveles adyacentes y juegan la misma disciplina.
 */
class JugadorIndividualTest {

	/**
	 * Método auxiliar (fábrica de la prueba) que crea un jugador individual con ELO 1000 asociado a
	 * un socio de 20 años con el mismo id como nombre de usuario.
	 *
	 * @param id         id del jugador y del socio.
	 * @param nivel      nivel de juego.
	 * @param disciplina disciplina (tenis, padel...).
	 * @return el jugador creado.
	 */
	private JugadorIndividual jugador(String id, String nivel, String disciplina) {
		return new JugadorIndividual(id, new Socio(id, "pw", id, "20"), disciplina, nivel, 1000);
	}

	/**
	 * Comprueba las reglas de compatibilidad: Intermedio-Avanzado (adyacentes) y
	 * Principiante-Principiante (iguales) son compatibles; Avanzado-Principiante (a dos niveles)
	 * no; disciplinas distintas no; y comparar con null devuelve false en vez de fallar.
	 */
	@Test
	void nivelesIgualesOAdyacentesSonCompatibles() {
		// Niveles adyacentes.
		assertTrue(jugador("a", "Intermedio", "tenis").esNivelCompatible(jugador("b", "Avanzado", "tenis")));
		// Mismo nivel.
		assertTrue(jugador("a", "Principiante", "tenis").esNivelCompatible(jugador("b", "Principiante", "tenis")));
		// Dos niveles de distancia.
		assertFalse(jugador("a", "Avanzado", "tenis").esNivelCompatible(jugador("b", "Principiante", "tenis")));
		// Mismo nivel pero distinta disciplina.
		assertFalse(jugador("a", "Intermedio", "tenis").esNivelCompatible(jugador("b", "Intermedio", "padel")));
		// Sin rival.
		assertFalse(jugador("a", "Intermedio", "tenis").esNivelCompatible(null));
	}

	/**
	 * Comprueba que un jugador cuyo usuario es un {@link Entrenador} queda marcado como entrenador
	 * y es compatible con cualquier nivel (un Avanzado puede jugar con él aunque sea Principiante).
	 */
	@Test
	void entrenadorEsExcepcionDeNivel() {
		// El constructor detecta que el usuario es un Entrenador (polimorfismo: recibe un Usuario).
		JugadorIndividual entrenador = new JugadorIndividual("e", new Entrenador("e", "pw", "C"), "tenis", "Principiante", 1000);
		assertTrue(entrenador.getEsEntrenador());
		// Avanzado contra entrenador Principiante: se permite.
		assertTrue(jugador("a", "Avanzado", "tenis").esNivelCompatible(entrenador));
	}

	/**
	 * Comprueba que las estadísticas de varios partidos se suman (sets 2+1=3, games 12+8=20,
	 * aces 3+1=4) y el ciclo de una suspensión: suspender 1 fecha, cumplirla y quedar habilitado.
	 * Suspender por 0 fechas es un argumento inválido.
	 */
	@Test
	void acumulaEstadisticasYSuspensiones() {
		JugadorIndividual j = jugador("a", "Intermedio", "tenis");
		// EstadisticaTenisPadel(jugador, sets, games, aces, errores no forzados).
		j.acumularEstadistica(new EstadisticaTenisPadel("a", 2, 12, 3, 5));
		j.acumularEstadistica(new EstadisticaTenisPadel("a", 1, 8, 1, 2));
		// getEstadisticaAcumulada devuelve el tipo general Estadistica; el cast da acceso a los getters de tenis.
		EstadisticaTenisPadel acumulada = (EstadisticaTenisPadel) j.getEstadisticaAcumulada();
		assertEquals(3, acumulada.getSetGanados());
		assertEquals(20, acumulada.getGamesGanados());
		assertEquals(4, acumulada.getAces());
		// Al principio no está suspendido.
		assertFalse(j.estaSuspendido());
		// Suspensión de 1 fecha.
		j.suspender(1);
		assertTrue(j.estaSuspendido());
		// Al cumplir esa fecha vuelve a estar habilitado.
		j.cumplirFechaSuspension();
		assertFalse(j.estaSuspendido());
		// IllegalArgumentException es una excepción estándar de Java para argumentos inválidos.
		assertThrows(IllegalArgumentException.class, () -> j.suspender(0));
	}
}

package estadisticas;

// Aserciones estáticas de JUnit 5. assertEquals falla la prueba si esperado y obtenido son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla la prueba si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertInstanceOf falla la prueba si el objeto no es instancia de la clase indicada.
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
// assertTrue falla la prueba si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// @Test marca un método como caso de prueba de JUnit.
import org.junit.jupiter.api.Test;

// Amonestación (tarjetas) de fútbol, para probar cuándo genera suspensión.
import amonestaciones.AmonestacionFutbol;

/**
 * Pruebas unitarias (JUnit 5) de la jerarquía de estadísticas por deporte ({@link Estadistica}
 * y sus subclases) y de {@link AmonestacionFutbol}.
 * <p>
 * Muestra polimorfismo: {@link Estadistica#crear(String, String)} es un método de fábrica que,
 * según el deporte, devuelve una subclase distinta; y cada subclase implementa a su manera el
 * método abstracto {@code sumar}. No hay {@code @BeforeEach} porque cada prueba arma sus objetos.
 */
class EstadisticaTest {

	/**
	 * Comprueba que el método de fábrica crea la subclase correcta para cada deporte, sin importar
	 * mayúsculas ("Baloncesto") y aceptando tildes ("pádel"). Cualquier otro deporte (aquí "Fútbol")
	 * cae en el caso por defecto: estadística de fútbol.
	 */
	@Test
	void fabricaSegunDeporte() {
		// "Baloncesto" se pasa a minúsculas dentro de crear y produce una EstadisticaBasket.
		assertInstanceOf(EstadisticaBasket.class, Estadistica.crear("Baloncesto", "j"));
		// "voleibol" produce una EstadisticaVolley.
		assertInstanceOf(EstadisticaVolley.class, Estadistica.crear("voleibol", "j"));
		// Tenis y pádel comparten la misma clase de estadística.
		assertInstanceOf(EstadisticaTenisPadel.class, Estadistica.crear("pádel", "j"));
		// "tenis de mesa" tiene su propia clase.
		assertInstanceOf(EstadisticaTenisMesa.class, Estadistica.crear("tenis de mesa", "j"));
		// Fútbol es el caso por defecto del switch de la fábrica.
		assertInstanceOf(EstadisticaFutbol.class, Estadistica.crear("Fútbol", "j"));
	}

	/**
	 * Comprueba que {@code sumar} acumula cada campo por separado en tres deportes:
	 * fútbol (goles 2+1=3, asistencias 0+1=1), baloncesto (puntos 20+10=30, rebotes 5+2=7) y
	 * tenis de mesa (sets 3+1=4, puntos 33+20=53). En fútbol el valor principal son los goles.
	 */
	@Test
	void sumarAcumulaCadaCampo() {
		// Fútbol: 2 goles y 0 asistencias.
		EstadisticaFutbol futbol = new EstadisticaFutbol("j", 2, 0);
		// Le suma otra estadística con 1 gol y 1 asistencia.
		futbol.sumar(new EstadisticaFutbol("j", 1, 1));
		// 2 + 1 = 3 goles.
		assertEquals(3, futbol.getGoles());
		// 0 + 1 = 1 asistencia.
		assertEquals(1, futbol.getAsistencias());
		// El valor principal de fútbol (el que ordena la tabla de goleadores) son los goles.
		assertEquals(3, futbol.getValorPrincipal());
		// Baloncesto: 20 puntos y 5 rebotes, más 10 puntos y 2 rebotes.
		EstadisticaBasket basket = new EstadisticaBasket("j", 20, 5);
		basket.sumar(new EstadisticaBasket("j", 10, 2));
		// 20 + 10 = 30 puntos.
		assertEquals(30, basket.getPuntos());
		// 5 + 2 = 7 rebotes.
		assertEquals(7, basket.getRebotes());
		// Tenis de mesa: 3 sets ganados y 33 puntos, más 1 set y 20 puntos.
		EstadisticaTenisMesa mesa = new EstadisticaTenisMesa("j", 3, 33);
		mesa.sumar(new EstadisticaTenisMesa("j", 1, 20));
		// 3 + 1 = 4 sets ganados.
		assertEquals(4, mesa.getSetGanados());
		// 33 + 20 = 53 puntos.
		assertEquals(53, mesa.getPuntosTotales());
	}

	/**
	 * Comprueba la regla de suspensión del fútbol con un máximo de 2 amarillas:
	 * 2 amarillas suspenden, 1 amarilla no, y 1 roja siempre suspende.
	 */
	@Test
	void amonestacionGeneraSuspension() {
		// AmonestacionFutbol(jugador, amarillas, rojas): 2 amarillas alcanzan el máximo de 2.
		assertTrue(new AmonestacionFutbol("j", 2, 0).generaSuspension(2));
		// 1 amarilla no alcanza el máximo.
		assertFalse(new AmonestacionFutbol("j", 1, 0).generaSuspension(2));
		// Una tarjeta roja suspende sin importar las amarillas.
		assertTrue(new AmonestacionFutbol("j", 0, 1).generaSuspension(2));
	}
}

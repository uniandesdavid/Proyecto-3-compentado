package competencia;

// "import static" trae métodos estáticos de la clase Assertions de JUnit 5 para poder escribir
// assertEquals(...) en vez de Assertions.assertEquals(...).
// assertEquals hace fallar la prueba si el valor esperado y el obtenido son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse hace fallar la prueba si la condición que recibe es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertThrows ejecuta un bloque de código y hace fallar la prueba si NO lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue hace fallar la prueba si la condición que recibe es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// LocalDateTime representa una fecha con hora (sin zona horaria), útil para la fecha de un partido.
import java.time.LocalDateTime;
// Arrays ofrece utilidades para arreglos: copiarlos, convertirlos en listas, etc.
import java.util.Arrays;
// List es la interfaz de colecciones ordenadas; List.of crea listas inmutables.
import java.util.List;

// @BeforeEach marca un método que JUnit ejecuta antes de CADA prueba, para partir de un estado limpio.
import org.junit.jupiter.api.BeforeEach;
// @Test marca un método como caso de prueba que JUnit debe ejecutar.
import org.junit.jupiter.api.Test;

// Clases del modelo del club que participan en la prueba.
import equipos.Equipo;
import estadisticas.EstadisticaFutbol;
// Excepciones propias del proyecto que el código de competencias lanza ante errores de negocio.
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.MarcadorInvalidoException;
import excepciones.RequisitosInscripcionException;
import jugadores.Jugador;
import jugadores.JugadorConjunto;
import partidos.PartidoCompetencia;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de las competencias externas del club: {@link CompetenciaASCUN},
 * {@link CompetenciaCerros} y {@link FaseGrupos}.
 * <p>
 * Comprueba las reglas de negocio de una competencia: requisitos para inscribir un equipo (deporte,
 * categoría, nómina mínima y que los jugadores pertenezcan al equipo), el cálculo de puntos
 * (3 por victoria, 1 por empate, 0 por derrota), la tabla de posiciones de un grupo, la clasificación
 * de los dos primeros a la fase de eliminación, la prohibición de empates en deportes distintos del
 * fútbol y la tabla de goleadores.
 * <p>
 * Cada prueba sigue el patrón Arrange-Act-Assert (Preparar-Actuar-Comprobar): primero se arma el
 * escenario, luego se llama al método que se quiere probar y al final se verifican los resultados
 * con las aserciones de JUnit. La clase no es pública: JUnit 5 puede ejecutar clases y métodos con
 * visibilidad de paquete. Está en el paquete {@code competencia} para poder usar clases del mismo
 * paquete como si fuera código de producción.
 */
class CompetenciaASCUNTest {

	// Competencia ASCUN (torneo universitario) que se prueba; se recrea antes de cada prueba.
	private CompetenciaASCUN ascun;
	// Equipo del club (fútbol, categoría Mayores) con 15 jugadores inscritos.
	private Equipo equipo;
	// Nómina (lista de ids de jugadores) que el equipo presenta a la competencia: 14 de los 15 jugadores.
	private String[] nomina;
	// Contador para generar ids de partido distintos (P1, P2, ...) en el método auxiliar partido().
	private int partidos;

	/**
	 * Prepara el escenario común (parte "Arrange") antes de cada prueba: una competencia ASCUN de
	 * fútbol Mayores con nómina mínima de 12 jugadores, un equipo con 15 jugadores y una nómina de 14.
	 * Como JUnit crea una instancia nueva de la clase por cada prueba y llama a este método antes,
	 * ninguna prueba se ve afectada por lo que hizo otra.
	 *
	 * @throws Exception si inscribir a un jugador en el equipo falla (no debería pasar aquí);
	 *                   se declara para no tener que capturar las excepciones comprobadas.
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Crea la competencia: id, nombre, entidad, temporada, deporte, categoría, formato,
		// nómina mínima (12 jugadores) y equivalencia de suspensión (2 amarillas = 1 fecha).
		ascun = new CompetenciaASCUN("C1", "ASCUN Fútbol 2026", "ASCUN", "2026-2", "Fútbol", "Mayores", "Grupos", 12, 2);
		// Crea el equipo del club: id, nombre, deporte, categoría y cupo máximo de 20 jugadores.
		equipo = new Equipo("EQ-1", "Fútbol Mayores", "Fútbol", "Mayores", 20);
		// Bucle for clásico: crea 15 jugadores con ids J1..J15 y los inscribe en el equipo.
		for (int i = 1; i <= 15; i++) {
			// Cada jugador es un JugadorConjunto (jugador de deporte de equipo) asociado a un Socio.
			// Se declara con el tipo de la superclase Jugador: polimorfismo (un JugadorConjunto ES un Jugador).
			Jugador j = new JugadorConjunto("J" + i, new Socio("s" + i, "pw", "S" + i, "20"), "x", i, equipo);
			// Agrega el jugador a la plantilla del equipo.
			equipo.inscribirJugador(j);
		}
		// Arrays.copyOf crea un arreglo nuevo con los primeros 14 elementos del original:
		// la nómina tiene J1..J14 y deja fuera a J15.
		nomina = Arrays.copyOf(equipo.getJugadoresIds(), 14);
	}

	/**
	 * Comprueba los requisitos de inscripción de un equipo y qué jugadores quedan habilitados.
	 * <ul>
	 * <li>Una nómina de 10 no alcanza el mínimo de 12.</li>
	 * <li>Un equipo Sub-17 no cumple la categoría Mayores.</li>
	 * <li>Una nómina con un id que no es del equipo ("NO-ES") se rechaza.</li>
	 * <li>Inscribir dos veces el mismo equipo lanza {@link ElementoDuplicadoException}.</li>
	 * <li>Solo los jugadores de la nómina pueden jugar: J1 sí, J15 no.</li>
	 * </ul>
	 *
	 * @throws Exception si la inscripción válida fallara, lo que haría fallar la prueba.
	 */
	@Test
	void requisitosDeInscripcion() throws Exception {
		// Nómina de solo 10 jugadores: menor que la mínima (12), así que no cumple requisitos.
		assertFalse(ascun.verificarRequisitosInscripcion(equipo, Arrays.copyOf(nomina, 10)));
		// Equipo de categoría Sub-17: la competencia es de Mayores, así que tampoco cumple.
		assertFalse(ascun.verificarRequisitosInscripcion(new Equipo("EQ-2", "Sub", "Fútbol", "Sub-17", 20), new String[0]));
		// Nómina de 12 ids (alcanza el mínimo) pero "NO-ES" no pertenece al equipo: se rechaza.
		assertFalse(ascun.verificarRequisitosInscripcion(equipo, new String[] { "J1", "J2", "J3", "J4", "J5", "J6", "J7", "J8", "J9",
				"J10", "J11", "NO-ES" }));
		// assertThrows recibe la clase de la excepción esperada y una lambda (() -> ...) con el código
		// a ejecutar; inscribir con una nómina insuficiente debe lanzar RequisitosInscripcionException.
		assertThrows(RequisitosInscripcionException.class, () -> ascun.inscribirEquipo(equipo, Arrays.copyOf(nomina, 10)));
		// Act: inscripción válida con la nómina de 14 jugadores.
		ascun.inscribirEquipo(equipo, nomina);
		// La competencia envuelve al equipo en un EquipoPropioCompetencia; el cast (EquipoPropioCompetencia)
		// es necesario porque getEquipoParticipante devuelve el tipo general EquipoCompetencia.
		EquipoPropioCompetencia propio = (EquipoPropioCompetencia) ascun.getEquipoParticipante("EQ-1");
		// Se inscribieron exactamente los 14 jugadores de la nómina.
		assertEquals(14, propio.getNumInscritos());
		// Un equipo recién inscrito empieza con 0 puntos.
		assertEquals(0, propio.getPuntos());
		// El mismo equipo no puede inscribirse dos veces.
		assertThrows(ElementoDuplicadoException.class, () -> ascun.inscribirEquipo(equipo, nomina));
		// J1 está en la nómina, así que puede jugar.
		assertTrue(ascun.jugadorPuedeJugar("J1"));
		// J15 es del equipo pero quedó fuera de la nómina de 14, así que no puede jugar.
		assertFalse(ascun.jugadorPuedeJugar("J15"));
	}

	/**
	 * Método auxiliar de la prueba: crea un partido entre el equipo del club (local) y el rival
	 * indicado, lo agrega a la competencia y lo devuelve. Evita repetir la construcción en cada prueba.
	 *
	 * @param rival id (nombre) del equipo de afuera ya registrado en la competencia.
	 * @return el partido creado y agregado a la competencia.
	 */
	private PartidoCompetencia partido(String rival) {
		// ++partidos incrementa el contador ANTES de usarlo, así los ids son P1, P2, P3...
		// LocalDateTime.of construye la fecha y hora 20/10/2026 a las 15:00.
		// Los casts convierten el EquipoCompetencia general en el subtipo que pide el constructor:
		// el equipo propio del club y el equipo de afuera (rival externo).
		// Arrays.copyOf(nomina, 11) toma los 11 titulares de la nómina.
		PartidoCompetencia p = new PartidoCompetencia("P" + (++partidos), "C1", LocalDateTime.of(2026, 10, 20, 15, 0), "Fútbol", "Mayores",
				(EquipoPropioCompetencia) ascun.getEquipoParticipante("EQ-1"), (EquipoAfueraCompetencia) ascun.getEquipoParticipante(rival),
				"Estadio", Arrays.copyOf(nomina, 11), 2);
		// Registra el partido en la competencia para que luego se pueda cargar su resultado.
		ascun.agregarPartido(p);
		// Devuelve el partido para que la prueba pueda leer su id.
		return p;
	}

	/**
	 * Comprueba el sistema de puntos, la tabla de posiciones de un grupo y la clasificación.
	 * <p>
	 * Resultados: EQ-1 gana 3-1 a Nacional (+3), empata 1-1 con Javeriana (+1 cada uno) y pierde
	 * 0-1 con Rosario (Rosario +3). Por eso EQ-1 queda con 4 puntos, Rosario con 3, Javeriana con 1
	 * y Nacional con 0. Al terminar la fase de grupos clasifican los dos primeros: EQ-1 y Rosario.
	 *
	 * @throws Exception si alguna operación válida fallara.
	 */
	@Test
	void puntosTablaDeGrupoYClasificacion() throws Exception {
		// Arrange: inscribe el equipo del club.
		ascun.inscribirEquipo(equipo, nomina);
		// List.of crea una lista inmutable; el for-each recorre cada nombre y registra al rival externo.
		for (String rival : List.of("Nacional", "Javeriana", "Rosario")) {
			ascun.agregarEquipoAfuera(rival);
		}
		// Crea el grupo "A" de la fase de grupos.
		ascun.crearGrupo("A");
		// Mete a los cuatro equipos en el grupo A (el máximo por grupo en ASCUN es 4).
		for (String id : List.of("EQ-1", "Nacional", "Javeriana", "Rosario")) {
			ascun.inscribirEquipoAGrupo("A", id);
		}
		// Un equipo que no participa en la competencia no se puede meter en un grupo.
		assertThrows(ElementoNoEncontradoException.class, () -> ascun.inscribirEquipoAGrupo("A", "NoExiste"));
		// Act: registra los tres resultados (goles del club primero, goles del rival después).
		// Victoria 3-1: el club suma 3 puntos.
		ascun.registrarResultado(partido("Nacional").getIdPartido(), 3, 1);
		// Empate 1-1: en fútbol sí hay empates, cada equipo suma 1 punto.
		ascun.registrarResultado(partido("Javeriana").getIdPartido(), 1, 1);
		// Derrota 0-1: el rival Rosario suma 3 puntos y el club 0.
		ascun.registrarResultado(partido("Rosario").getIdPartido(), 0, 1);
		// Assert: 3 + 1 + 0 = 4 puntos para el club.
		assertEquals(4, ascun.getEquipoParticipante("EQ-1").getPuntos());
		// Rosario ganó su único partido: 3 puntos.
		assertEquals(3, ascun.getEquipoParticipante("Rosario").getPuntos());
		// Javeriana empató: 1 punto.
		assertEquals(1, ascun.getEquipoParticipante("Javeriana").getPuntos());
		// La tabla del grupo A viene ordenada de mayor a menor puntaje.
		List<EquipoCompetencia> tabla = ascun.getTablaPosiciones("A");
		// El primero de la tabla es el club, con 4 puntos.
		assertEquals("EQ-1", tabla.get(0).getEquipoCompetenciaId());
		// Cierra la fase de grupos: pasan los dos mejores de cada grupo a eliminación directa.
		ascun.terminarFaseGrupos();
		// Arrays.asList convierte el arreglo de equipos restantes en lista para compararla con List.of;
		// assertEquals compara listas elemento por elemento y en orden.
		assertEquals(List.of("EQ-1", "Rosario"), Arrays.asList(ascun.getFaseEliminacion().getEquiposRestantes()));
	}

	/**
	 * Comprueba que en baloncesto (competencia Cerros) no se acepta un marcador empatado, que una
	 * victoria da 3 puntos y que registrar el resultado de un partido inexistente falla.
	 *
	 * @throws Exception si alguna operación válida fallara.
	 */
	@Test
	void sinEmpatesEnBaloncesto() throws Exception {
		// Arrange: competencia Cerros de baloncesto Mayores con nómina mínima de 1 jugador.
		CompetenciaCerros cerros = new CompetenciaCerros("C2", "Cerros", "Cerros", "2026", "Baloncesto", "Mayores", "Liga", 1, 2);
		// Equipo de baloncesto del club con cupo para 10.
		Equipo basket = new Equipo("EQ-B", "Basket", "Baloncesto", "Mayores", 10);
		// Inscribe un único jugador B1 en el equipo.
		basket.inscribirJugador(new JugadorConjunto("B1", new Socio("b", "pw", "B", "20"), "x", 1, basket));
		// Inscribe el equipo con una nómina de un solo jugador (alcanza el mínimo de 1).
		cerros.inscribirEquipo(basket, new String[] { "B1" });
		// Registra al rival externo.
		cerros.agregarEquipoAfuera("Rival");
		// Crea el partido; LocalDateTime.now() da la fecha y hora actuales (aquí no importa la fecha).
		PartidoCompetencia p = new PartidoCompetencia("PB", "C2", LocalDateTime.now(), "Baloncesto", "Mayores",
				(EquipoPropioCompetencia) cerros.getEquipoParticipante("EQ-B"), (EquipoAfueraCompetencia) cerros.getEquipoParticipante("Rival"),
				"Coliseo", new String[] { "B1" }, 2);
		// Agrega el partido a la competencia.
		cerros.agregarPartido(p);
		// 70-70 es un empate y en baloncesto no existen: se espera MarcadorInvalidoException.
		assertThrows(MarcadorInvalidoException.class, () -> cerros.registrarResultado("PB", 70, 70));
		// Marcador válido 70-65: gana el club.
		cerros.registrarResultado("PB", 70, 65);
		// Victoria = 3 puntos.
		assertEquals(3, cerros.getEquipoParticipante("EQ-B").getPuntos());
		// El partido "NO" no existe en la competencia: se espera ElementoNoEncontradoException.
		assertThrows(ElementoNoEncontradoException.class, () -> cerros.registrarResultado("NO", 1, 0));
	}

	/**
	 * Comprueba que las estadísticas de un mismo jugador se acumulan y que la tabla de goleadores
	 * queda ordenada de mayor a menor. J1 anota 2 + 1 = 3 goles y J2 anota 1, así que J1 encabeza
	 * la tabla y es el jugador destacado.
	 *
	 * @throws Exception si la inscripción fallara.
	 */
	@Test
	void goleadoresOrdenadosYDestacado() throws Exception {
		// Arrange: el equipo debe estar inscrito para acumular estadísticas.
		ascun.inscribirEquipo(equipo, nomina);
		// Act: EstadisticaFutbol(jugador, goles, asistencias). J1 anota 2 goles.
		ascun.acumularEstadistica(new EstadisticaFutbol("J1", 2, 0));
		// J2 anota 1 gol y da 1 asistencia.
		ascun.acumularEstadistica(new EstadisticaFutbol("J2", 1, 1));
		// J1 anota 1 gol más en otro partido: se suma a lo que ya tenía.
		ascun.acumularEstadistica(new EstadisticaFutbol("J1", 1, 0));
		// Assert: el primero de la lista de goleadores es J1.
		assertEquals("J1", ascun.getGoleadores().get(0).getUsuarioUsername());
		// Su valor principal (en fútbol, los goles) es 2 + 1 = 3.
		assertEquals(3, ascun.getGoleadores().get(0).getValorPrincipal());
		// El jugador destacado es el primero de la tabla de goleadores.
		assertEquals("J1", ascun.getJugadorDestacado());
	}

	/**
	 * Comprueba las reglas de {@link FaseGrupos}: no se repiten nombres de grupo, un grupo no
	 * supera su máximo de equipos, un equipo no puede estar en dos grupos y no se puede usar un
	 * grupo que no existe.
	 *
	 * @throws Exception si alguna operación válida fallara.
	 */
	@Test
	void faseGruposMaximoYDuplicados() throws Exception {
		// Arrange: fase de grupos con un máximo de 2 equipos por grupo.
		FaseGrupos fase = new FaseGrupos(2);
		// Crea los grupos A y B.
		fase.crearGrupo("A");
		fase.crearGrupo("B");
		// Ya existe un grupo "A": crearlo de nuevo es un duplicado.
		assertThrows(ElementoDuplicadoException.class, () -> fase.crearGrupo("A"));
		// Llena el grupo A con sus 2 equipos permitidos.
		fase.agregarEquipoAGrupo("A", "x");
		fase.agregarEquipoAGrupo("A", "y");
		// Un tercer equipo en A supera el máximo de 2.
		assertThrows(RequisitosInscripcionException.class, () -> fase.agregarEquipoAGrupo("A", "z"));
		// "x" ya está en el grupo A: no puede estar también en B.
		assertThrows(ElementoDuplicadoException.class, () -> fase.agregarEquipoAGrupo("B", "x"));
		// El grupo "C" no fue creado.
		assertThrows(ElementoNoEncontradoException.class, () -> fase.agregarEquipoAGrupo("C", "z"));
	}
}

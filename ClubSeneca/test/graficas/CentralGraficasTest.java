package graficas;

// Aserciones estáticas de JUnit 5.
// assertEquals falla si esperado y obtenido difieren; con un tercer argumento (delta) compara
// decimales aceptando ese margen de error de redondeo.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertThrows falla si el código de la lambda no lanza la excepción indicada; si la lanza,
// la devuelve para poder revisar, por ejemplo, su mensaje.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// LocalDate: fecha sin hora. LocalDateTime: fecha con hora (fecha de los partidos).
import java.time.LocalDate;
import java.time.LocalDateTime;
// List: lista ordenada; List.of crea listas inmutables.
import java.util.List;

// @BeforeEach: se ejecuta antes de cada prueba. @Test: marca un caso de prueba.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Clases del modelo con las que se arma el escenario de datos que la gráfica resume.
import competencia.EquipoAfueraCompetencia;
import competencia.EquipoPropioCompetencia;
import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import entrenamientos.AsistenciaJugador;
import entrenamientos.SesionEntrenamientoConjunto;
import equipos.Equipo;
import estadisticas.EstadisticaFutbol;
import estadisticas.EstadisticaTenisPadel;
// Excepciones propias que lanza CentralGraficas al validar los filtros.
import excepciones.ElementoNoEncontradoException;
import excepciones.ValorInvalidoException;
import jugadores.JugadorConjunto;
import jugadores.JugadorIndividual;
import partidos.PartidoCompetencia;
import partidos.PartidoInterno;
import partidos.PartidoPractica;
import partidos.PartidoTorneo;
import premios.BonoDescuento;
import premios.PremioEfectivo;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import tiendas.PagoMensualidad;
import tiendas.VentaCafeteria;
import tiendas.VentaTienda;
import torneos.InscripcionTorneo;
import torneos.ParticipanteIndividual;
import torneos.TorneoCompetitivo;
import torneos.TorneoRecreativo;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de {@link CentralGraficas}, el controlador que calcula los datos
 * ({@link DatosGrafica}) de cada gráfica del administrador: resultados de equipo y de jugador,
 * estadísticas por jugador, asistencia semanal, evolución del ELO, ingresos por rubro y finanzas
 * de torneos. También prueba que {@link ControladorAdministrador} delega en este controlador.
 * <p>
 * El método {@link #preparar()} arma un escenario fijo de partidos en octubre de 2026 para que
 * cada valor esperado se pueda calcular a mano. Resumen del escenario para el equipo EQ-1:
 * <ul>
 * <li>P1 (5/10, interno): EQ-1 3-1 EQ-2, victoria. JUG-1 2 goles 1 asistencia, JUG-2 1 gol.</li>
 * <li>P2 (12/10, interno): EQ-2 2-2 EQ-1, empate.</li>
 * <li>P3 (19/10, interno): EQ-1 0-1 EQ-2, derrota.</li>
 * <li>P4 (26/10, interno): sin cerrar, no cuenta.</li>
 * <li>P5 (1/9, interno): fuera del rango de octubre; JUG-1 10 goles que no deben contarse.</li>
 * <li>P6 (20/10, competencia): EQ-1 4-0 Rival, victoria. JUG-1 3 goles.</li>
 * </ul>
 * Para los jugadores de tenis JUG-3 (sofia) y JUG-4 (pedro): P7 práctica (gana JUG-3 2 sets a 1),
 * P8 práctica (gana JUG-4 2 sets a 0) y P9 torneo (gana sofia 3-1).
 * <p>
 * Las semanas de las gráficas semanales empiezan en lunes y se rotulan con el formato "MM-dd".
 */
class CentralGraficasTest {

	// Primer y último día de octubre de 2026: el rango usado en la mayoría de las pruebas.
	private static final LocalDate OCT_1 = LocalDate.of(2026, 10, 1);
	private static final LocalDate OCT_31 = LocalDate.of(2026, 10, 31);

	// Fachada del club con todos los controladores; se crea vacía en cada prueba.
	private CentralClubSeneca club;
	// Controlador de gráficas: el objeto bajo prueba.
	private CentralGraficas graficas;
	// Socios del escenario: ana y luis juegan fútbol en EQ-1; sofia y pedro juegan tenis.
	private Socio ana;
	private Socio luis;
	private Socio sofia;
	private Socio pedro;

	/**
	 * Arma el escenario común antes de cada prueba: tres equipos (EQ-1 y EQ-2 de fútbol con datos,
	 * EQ-9 de baloncesto vacío), cuatro jugadores y los nueve partidos descritos en la documentación
	 * de la clase.
	 *
	 * @throws Exception si inscribir un jugador en un equipo fallara.
	 */
	@BeforeEach
	void preparar() throws Exception {
		// Club sin datos previos (la carpeta indicada no existe) y su controlador de gráficas.
		club = new CentralClubSeneca("sin-datos-graficas");
		graficas = club.getGraficas();
		// Socios: (usuario, contraseña, nombre, edad).
		ana = new Socio("ana", "pw", "Ana", "20");
		luis = new Socio("luis", "pw", "Luis", "21");
		sofia = new Socio("sofia", "pw", "Sofía", "22");
		pedro = new Socio("pedro", "pw", "Pedro", "23");
		// Dos equipos de fútbol con partidos y uno de baloncesto sin jugadores ni partidos.
		Equipo a = new Equipo("EQ-1", "Fútbol A", "Fútbol", "Mayores", 20);
		Equipo b = new Equipo("EQ-2", "Fútbol B", "Fútbol", "Mayores", 20);
		Equipo vacio = new Equipo("EQ-9", "Básquet", "Baloncesto", "Mayores", 20);
		club.getEquipos().agregarEquipo(a);
		club.getEquipos().agregarEquipo(b);
		club.getEquipos().agregarEquipo(vacio);
		// JUG-1 (ana) y JUG-2 (luis) son jugadores de conjunto del equipo EQ-1.
		JugadorConjunto jug1 = new JugadorConjunto("JUG-1", ana, "Delantera", 9, a);
		JugadorConjunto jug2 = new JugadorConjunto("JUG-2", luis, "Volante", 8, a);
		// Se inscriben en el equipo y se registran en el controlador de jugadores.
		a.inscribirJugador(jug1);
		a.inscribirJugador(jug2);
		club.getJugadores().agregarJugador(jug1);
		club.getJugadores().agregarJugador(jug2);
		// JUG-3 (sofia) y JUG-4 (pedro) son jugadores individuales de tenis con ELO 1000.
		JugadorIndividual jug3 = new JugadorIndividual("JUG-3", sofia, "tenis", "Intermedio", 1000);
		JugadorIndividual jug4 = new JugadorIndividual("JUG-4", pedro, "tenis", "Intermedio", 1000);
		club.getJugadores().agregarJugador(jug3);
		club.getJugadores().agregarJugador(jug4);

		// Jugadores habilitados de cada lado: EQ-1 lleva a JUG-1 y JUG-2; EQ-2 no lleva a nadie.
		// "{ ... }" es un inicializador de arreglo; "{}" crea un arreglo vacío.
		String[] hab1 = { "JUG-1", "JUG-2" };
		String[] hab2 = {};
		// P1, 5/10: EQ-1 gana 3-1. setCerrado marca el partido como terminado para que cuente.
		PartidoInterno p1 = new PartidoInterno("P1", a, b, LocalDateTime.of(2026, 10, 5, 10, 0), hab1, hab2);
		p1.registrarMarcador(3, 1);
		p1.setCerrado();
		// Estadísticas de P1: JUG-1 2 goles y 1 asistencia; JUG-2 1 gol.
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-1", 2, 1));
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-2", 1, 0));
		// P2, 12/10: EQ-2 (local) y EQ-1 empatan 2-2.
		PartidoInterno p2 = new PartidoInterno("P2", b, a, LocalDateTime.of(2026, 10, 12, 10, 0), hab2, hab1);
		p2.registrarMarcador(2, 2);
		p2.setCerrado();
		// P3, 19/10: EQ-1 pierde 0-1.
		PartidoInterno p3 = new PartidoInterno("P3", a, b, LocalDateTime.of(2026, 10, 19, 10, 0), hab1, hab2);
		p3.registrarMarcador(0, 1);
		p3.setCerrado();
		// P4, 26/10: nunca se cierra, así que no debe contarse en ningún resultado.
		PartidoInterno p4 = new PartidoInterno("P4", a, b, LocalDateTime.of(2026, 10, 26, 10, 0), hab1, hab2);
		// P5, 1/9: fuera de octubre; sus 10 goles de JUG-1 sirven para comprobar el filtro por fecha.
		PartidoInterno p5 = new PartidoInterno("P5", a, b, LocalDateTime.of(2026, 9, 1, 10, 0), hab1, hab2);
		p5.registrarMarcador(5, 0);
		p5.setCerrado();
		p5.agregarEstadistica(new EstadisticaFutbol("JUG-1", 10, 0));
		// P6, 20/10: partido de una competencia externa; EQ-1 gana 4-0 a un equipo de afuera.
		PartidoCompetencia p6 = new PartidoCompetencia("P6", "COMP-1", LocalDateTime.of(2026, 10, 20, 15, 0), "Fútbol", "Mayores",
				new EquipoPropioCompetencia(a, hab1), new EquipoAfueraCompetencia("Rival"), "Cancha", hab1, 3);
		p6.registrarMarcador(4, 0);
		p6.setCerrado();
		// JUG-1 anota 3 goles en P6.
		p6.agregarEstadistica(new EstadisticaFutbol("JUG-1", 3, 0));
		// P7, 10/10: práctica de tenis JUG-3 contra JUG-4.
		PartidoPractica p7 = new PartidoPractica("P7", LocalDateTime.of(2026, 10, 10, 9, 0), "sofia", null, new String[] { "JUG-3" },
				new String[] { "JUG-4" }, "tenis");
		// EstadisticaTenisPadel(jugador, sets, games, aces, errores): JUG-3 gana 2 sets a 1.
		p7.registrarResultado(List.of(new EstadisticaTenisPadel("JUG-3", 2, 12, 3, 1), new EstadisticaTenisPadel("JUG-4", 1, 9, 0, 4)));
		// P8, 15/10: otra práctica; esta vez JUG-4 gana 2 sets a 0.
		PartidoPractica p8 = new PartidoPractica("P8", LocalDateTime.of(2026, 10, 15, 9, 0), "sofia", null, new String[] { "JUG-3" },
				new String[] { "JUG-4" }, "tenis");
		p8.registrarResultado(List.of(new EstadisticaTenisPadel("JUG-3", 0, 5, 1, 6), new EstadisticaTenisPadel("JUG-4", 2, 12, 2, 1)));
		// P9, 20/10: partido de torneo sofia contra pedro.
		PartidoTorneo p9 = new PartidoTorneo("P9", "T-1", new ParticipanteIndividual("PA-1", "sofia", "Intermedio", false),
				new ParticipanteIndividual("PA-2", "pedro", "Intermedio", false), LocalDateTime.of(2026, 10, 20, 8, 0), "tenis",
				"Intermedio");
		// Sofía gana 3-1 (en un partido de torneo, registrar el marcador lo cierra).
		p9.registrarMarcador(3, 1);
		// "var" deja que el compilador deduzca el tipo (aquí, el supertipo común Partido).
		// Se registran los nueve partidos en el controlador de partidos del club.
		for (var partido : List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9)) {
			club.getPartidos().agregarPartido(partido);
		}
	}

	/**
	 * Método auxiliar: devuelve la lista de valores de una serie de la gráfica.
	 *
	 * @param datos datos de la gráfica calculada.
	 * @param serie nombre de la serie (por ejemplo "Partidos" o "goles").
	 * @return los valores de esa serie, o null si la serie no existe.
	 */
	private List<Double> valores(DatosGrafica datos, String serie) {
		// getSeries devuelve un mapa nombre de serie -> lista de valores; get busca por la clave.
		return datos.getSeries().get(serie);
	}

	/**
	 * Comprueba la gráfica de resultados de EQ-1 en octubre con todos los tipos de partido:
	 * 2 victorias (P1 y P6), 1 derrota (P3) y 1 empate (P2). P4 no cuenta por no estar cerrado y
	 * P5 por ser de septiembre.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void resultadosDeEquipoCuentaVictoriasDerrotasYEmpatesDelRango() throws Exception {
		// Act: calcula la gráfica de resultados del equipo.
		DatosGrafica datos = graficas.calcularResultadosEquipo("EQ-1", OCT_1, OCT_31, "todos");
		// Tres categorías fijas en este orden.
		assertEquals(List.of("Victorias", "Derrotas", "Empates"), datos.getCategorias());
		// Valores como double: 2 victorias, 1 derrota, 1 empate.
		assertEquals(List.of(2.0, 1.0, 1.0), valores(datos, "Partidos"));
		// Etiquetas de los ejes.
		assertEquals("Resultado", datos.getEtiquetaEjeX());
		assertEquals("Partidos", datos.getEtiquetaEjeY());
		assertFalse(datos.estaVacia());
	}

	/**
	 * Comprueba el filtro por tipo de competencia: solo internos da 1-1-1 (P1, P3, P2); solo
	 * competencia da 1-0-0 (P6). Para EQ-2 con filtro null (todos): gana P3, pierde P1, empata P2.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void resultadosDeEquipoFiltranPorTipoDeCompetencia() throws Exception {
		// Solo partidos internos: P1 victoria, P3 derrota, P2 empate.
		assertEquals(List.of(1.0, 1.0, 1.0), valores(graficas.calcularResultadosEquipo("EQ-1", OCT_1, OCT_31, "interno"), "Partidos"));
		// Solo competencias externas: P6 victoria.
		assertEquals(List.of(1.0, 0.0, 0.0),
				valores(graficas.calcularResultadosEquipo("EQ-1", OCT_1, OCT_31, "competencia"), "Partidos"));
		// EQ-2 sin filtro: victoria en P3, derrota en P1, empate en P2.
		assertEquals(List.of(1.0, 1.0, 1.0), valores(graficas.calcularResultadosEquipo("EQ-2", OCT_1, OCT_31, null), "Partidos"));
	}

	/**
	 * Comprueba que un equipo sin partidos (EQ-9), o un rango sin partidos (todo 2025), produce
	 * una gráfica vacía (sin categorías) en lugar de barras en cero.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void resultadosDeEquipoSinPartidosQuedanVacios() throws Exception {
		// EQ-9 no jugó ningún partido.
		DatosGrafica datos = graficas.calcularResultadosEquipo("EQ-9", OCT_1, OCT_31, "todos");
		assertTrue(datos.estaVacia());
		// isEmpty() es true cuando la lista no tiene elementos.
		assertTrue(datos.getCategorias().isEmpty());
		// En 2025 EQ-1 no tiene partidos.
		assertTrue(graficas.calcularResultadosEquipo("EQ-1", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), "todos").estaVacia());
	}

	/**
	 * Comprueba las validaciones: fecha final anterior a la inicial lanza
	 * {@link ValorInvalidoException} y un equipo inexistente lanza
	 * {@link ElementoNoEncontradoException}, ambas con el mensaje que verá el usuario.
	 */
	@Test
	void resultadosDeEquipoValidanFechasYExistencia() {
		// assertThrows devuelve la excepción capturada para poder inspeccionarla. Fechas invertidas.
		ValorInvalidoException e = assertThrows(ValorInvalidoException.class,
				() -> graficas.calcularResultadosEquipo("EQ-1", OCT_31, OCT_1, "todos"));
		// getMessage devuelve el texto con el que se creó la excepción.
		assertEquals("La fecha final no puede ser anterior a la inicial", e.getMessage());
		// Equipo que no existe.
		ElementoNoEncontradoException noExiste = assertThrows(ElementoNoEncontradoException.class,
				() -> graficas.calcularResultadosEquipo("EQ-404", OCT_1, OCT_31, "todos"));
		assertEquals("No existe el equipo EQ-404", noExiste.getMessage());
	}

	/**
	 * Comprueba los resultados de un jugador individual, que suman prácticas y torneos.
	 * JUG-3: gana P7, pierde P8 y gana P9 = 2-1-0. Solo prácticas: 1-1-0. Solo torneo: 1-0-0.
	 * JUG-4 es el espejo: gana P8, pierde P7 y P9 = 1-2-0. También valida jugador y fechas.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void resultadosDeJugadorIncluyenPracticasYTorneos() throws Exception {
		// Todos los tipos de partido para JUG-3.
		DatosGrafica datos = graficas.calcularResultadosJugador("JUG-3", OCT_1, OCT_31, "todos");
		assertEquals(List.of("Victorias", "Derrotas", "Empates"), datos.getCategorias());
		// P7 victoria + P9 victoria, P8 derrota.
		assertEquals(List.of(2.0, 1.0, 0.0), valores(datos, "Partidos"));
		// Solo prácticas: P7 victoria y P8 derrota.
		assertEquals(List.of(1.0, 1.0, 0.0), valores(graficas.calcularResultadosJugador("JUG-3", OCT_1, OCT_31, "práctica"), "Partidos"));
		// Solo torneo: P9 victoria.
		assertEquals(List.of(1.0, 0.0, 0.0), valores(graficas.calcularResultadosJugador("JUG-3", OCT_1, OCT_31, "torneo"), "Partidos"));
		// JUG-4: gana P8; pierde P7 y P9.
		assertEquals(List.of(1.0, 2.0, 0.0), valores(graficas.calcularResultadosJugador("JUG-4", OCT_1, OCT_31, "todos"), "Partidos"));
		// Jugador inexistente.
		assertThrows(ElementoNoEncontradoException.class, () -> graficas.calcularResultadosJugador("JUG-404", OCT_1, OCT_31, "todos"));
		// Fechas invertidas.
		assertThrows(ValorInvalidoException.class, () -> graficas.calcularResultadosJugador("JUG-3", OCT_31, OCT_1, "todos"));
	}

	/**
	 * Comprueba la gráfica de una estadística del equipo por jugador. Goles en octubre:
	 * JUG-1 = 2 (P1) + 3 (P6) = 5 (los 10 de septiembre no cuentan) y JUG-2 = 1. Solo internos:
	 * JUG-1 = 2 y JUG-2 = 1. Asistencias: JUG-1 = 1 y JUG-2 = 0.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void estadisticaDeEquipoSumaPorJugadorEnElRangoYTipo() throws Exception {
		// Goles por jugador de EQ-1 en octubre.
		DatosGrafica goles = graficas.calcularEstadisticaEquipo("EQ-1", "goles", OCT_1, OCT_31, "todos");
		// Una categoría (barra) por jugador del equipo.
		assertEquals(List.of("JUG-1", "JUG-2"), goles.getCategorias());
		assertEquals(List.of(5.0, 1.0), valores(goles, "goles"));
		// El eje X son los jugadores y el eje Y el nombre de la estadística.
		assertEquals("Jugador", goles.getEtiquetaEjeX());
		assertEquals("goles", goles.getEtiquetaEjeY());
		// Solo partidos internos: deja fuera los 3 goles de P6.
		assertEquals(List.of(2.0, 1.0), valores(graficas.calcularEstadisticaEquipo("EQ-1", "goles", OCT_1, OCT_31, "interno"), "goles"));
		// Asistencias en octubre: JUG-1 dio 1 en P1.
		assertEquals(List.of(1.0, 0.0),
				valores(graficas.calcularEstadisticaEquipo("EQ-1", "asistencias", OCT_1, OCT_31, "todos"), "asistencias"));
	}

	/**
	 * Comprueba que se rechaza una estadística que no existe en el deporte del equipo ("aces" en
	 * fútbol), que un equipo sin jugadores (EQ-9) o un tipo sin partidos (torneo) da una gráfica
	 * vacía, y que un equipo inexistente lanza excepción.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void estadisticaDeEquipoValidaElNombreYQuedaVaciaSinJugadores() throws Exception {
		// "aces" es de voleibol/tenis, no de fútbol.
		ValorInvalidoException e = assertThrows(ValorInvalidoException.class,
				() -> graficas.calcularEstadisticaEquipo("EQ-1", "aces", OCT_1, OCT_31, "todos"));
		assertEquals("La estadística aces no existe para el deporte Fútbol", e.getMessage());
		// EQ-9 no tiene jugadores: no hay barras.
		assertTrue(graficas.calcularEstadisticaEquipo("EQ-9", "puntos", OCT_1, OCT_31, "todos").estaVacia());
		// EQ-1 no jugó partidos de torneo: no hay datos.
		assertTrue(graficas.calcularEstadisticaEquipo("EQ-1", "goles", OCT_1, OCT_31, "torneo").estaVacia());
		// Equipo inexistente.
		assertThrows(ElementoNoEncontradoException.class, () -> graficas.calcularEstadisticaEquipo("EQ-404", "goles", OCT_1, OCT_31, "todos"));
	}

	/**
	 * Comprueba que, si hay datos reales cuyo valor es 0, la gráfica NO se considera vacía y muestra
	 * las barras en 0. Distingue "no hay datos" de "los datos valen cero".
	 * <ul>
	 * <li>Asistencia: una sesión del 14/10 donde todos faltaron; semanas 10-12 y 10-19 en 0 %.</li>
	 * <li>Asistencias en competencia: P6 existe pero nadie dio asistencias; ambos jugadores en 0.</li>
	 * </ul>
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void valoresEnCeroConDatosRealesSeMuestranEnCero() throws Exception {
		// Sesión del 14/10 de EQ-1 en la que los dos jugadores faltaron.
		SesionEntrenamientoConjunto sesion = new SesionEntrenamientoConjunto("S5", LocalDate.of(2026, 10, 14), 8, 60, "mario", null, "EQ-1");
		sesion.agregarAsistencia(new AsistenciaJugador("JUG-1", "faltó", sesion));
		sesion.agregarAsistencia(new AsistenciaJugador("JUG-2", "faltó", sesion));
		club.getSesionesEntrenamiento().agregarSesion(sesion);
		// Asistencia semanal del 12/10 (lunes) al 25/10: dos semanas.
		DatosGrafica asistencia = graficas.calcularAsistenciaSemanal("EQ-1", LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 25));
		assertFalse(asistencia.estaVacia());
		// Cada semana se rotula con su lunes en formato "MM-dd".
		assertEquals(List.of("10-12", "10-19"), asistencia.getCategorias());
		// 0 asistentes de 2 registros = 0 %; la segunda semana no tiene sesiones y también queda en 0.
		assertEquals(List.of(0.0, 0.0), valores(asistencia, "Asistencia (%)"));
		// Asistencias en partidos de competencia: P6 existe pero sus asistencias son 0.
		DatosGrafica asistencias = graficas.calcularEstadisticaEquipo("EQ-1", "asistencias", OCT_1, OCT_31, "competencia");
		assertFalse(asistencias.estaVacia());
		assertEquals(List.of("JUG-1", "JUG-2"), asistencias.getCategorias());
		assertEquals(List.of(0.0, 0.0), valores(asistencias, "asistencias"));
	}

	/**
	 * Comprueba que, si en el rango no hay ningún dato (ni sesiones, ni partidos, ni ventas), las
	 * gráficas de asistencia, goles e ingresos quedan vacías, sin categorías.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void sinDatosEnElRangoLaGraficaQuedaVacia() throws Exception {
		// No hay sesiones en noviembre.
		DatosGrafica asistencia = graficas.calcularAsistenciaSemanal("EQ-1", LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 15));
		assertTrue(asistencia.estaVacia());
		assertTrue(asistencia.getCategorias().isEmpty());
		// No hay partidos en noviembre.
		DatosGrafica goles = graficas.calcularEstadisticaEquipo("EQ-1", "goles", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), "todos");
		assertTrue(goles.estaVacia());
		assertTrue(goles.getCategorias().isEmpty());
		// No hay ventas ni mensualidades en enero de 2026.
		DatosGrafica ingresos = graficas.calcularIngresosPorRubro(LocalDate.of(2026, 1, 1));
		assertTrue(ingresos.estaVacia());
		assertTrue(ingresos.getCategorias().isEmpty());
	}

	/**
	 * Comprueba la lista de estadísticas disponibles para cada deporte, que llena el combo de
	 * estadísticas de la pantalla.
	 */
	@Test
	void estadisticasDeDeporteSegunLaDisciplina() {
		// getEstadisticasDeDeporte devuelve un arreglo; List.of lo convierte en lista para comparar.
		assertEquals(List.of("goles", "asistencias"), List.of(graficas.getEstadisticasDeDeporte("Fútbol")));
		assertEquals(List.of("puntos", "rebotes"), List.of(graficas.getEstadisticasDeDeporte("Baloncesto")));
		assertEquals(List.of("aces", "bloqueos"), List.of(graficas.getEstadisticasDeDeporte("Voleibol")));
		assertEquals(List.of("setGanados", "gamesGanados", "aces", "erroresNoForzados"), List.of(graficas.getEstadisticasDeDeporte("tenis")));
		assertEquals(List.of("setGanados", "puntosTotales"), List.of(graficas.getEstadisticasDeDeporte("tenis de mesa")));
	}

	/**
	 * Comprueba los ingresos netos por rubro en una ventana de cinco días (del 1 al 5 de noviembre,
	 * ambos incluidos). Los ingresos netos no incluyen el IVA ni la propina.
	 * <ul>
	 * <li>Tienda: VT-1 = 100000 - 10000 de descuento - 5000 en puntos = 85000; VT-2 = 50000;
	 * VT-3 es del 6/11 y queda fuera. Total 135000.</li>
	 * <li>Cafetería: 2 jugos de 20000 = 40000.</li>
	 * <li>Mensualidades: la de ana del 4/11 = 150000; la de luis del 31/10 queda fuera.</li>
	 * </ul>
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void ingresosPorRubroDescuentanImpuestosYUsanCincoDias() throws Exception {
		// Artículos de la tienda y de la cafetería.
		ArticuloTienda raqueta = new ArticuloTienda("Raqueta", 100000, "Tenis");
		ArticuloTienda grip = new ArticuloTienda("Grip", 50000, "Tenis");
		Bebida jugo = new Bebida("Jugo", 20000, false);
		// VT-1 (1/11): raqueta con 10000 de descuento, 5000 en puntos e IVA 16150.
		club.getTienda().agregarVenta(new VentaTienda("VT-1", ana, List.of(raqueta), new int[] { 1 }, LocalDate.of(2026, 11, 1), 10000,
				5000, 16150));
		// VT-2 (3/11): grip sin descuentos.
		club.getTienda().agregarVenta(new VentaTienda("VT-2", ana, List.of(grip), new int[] { 1 }, LocalDate.of(2026, 11, 3), 0, 0, 9500));
		// VT-3 (6/11): fuera de la ventana de cinco días.
		club.getTienda().agregarVenta(new VentaTienda("VT-3", ana, List.of(grip), new int[] { 1 }, LocalDate.of(2026, 11, 6), 0, 0, 9500));
		// VC-1 (2/11): 2 jugos con 4000 de propina e IVA 3200.
		club.getCafeteria().agregarVenta(new VentaCafeteria("VC-1", ana, List.of(jugo), new int[] { 2 }, LocalDate.of(2026, 11, 2), 4000, 0,
				3200, 0));
		// Mensualidades: ana dentro de la ventana, luis el día anterior.
		club.registrarMensualidad(new PagoMensualidad(ana, 150000, LocalDate.of(2026, 11, 4), "2026-11"));
		club.registrarMensualidad(new PagoMensualidad(luis, 150000, LocalDate.of(2026, 10, 31), "2026-10"));
		// Act: ingresos desde el 1/11 (la ventana llega hasta el 5/11).
		DatosGrafica datos = graficas.calcularIngresosPorRubro(LocalDate.of(2026, 11, 1));
		// Tres rubros en orden fijo.
		assertEquals(List.of("Tienda", "Cafetería", "Mensualidades"), datos.getCategorias());
		assertEquals(List.of(135000.0, 40000.0, 150000.0), valores(datos, "Ingresos netos"));
		// El título informa la ventana: inicio + 4 días.
		assertEquals("Ingresos netos de 2026-11-01 a 2026-11-05", datos.getTitulo());
		// En enero no hay ingresos.
		assertTrue(graficas.calcularIngresosPorRubro(LocalDate.of(2026, 1, 1)).estaVacia());
		// Sin fecha de inicio no se puede calcular.
		assertThrows(ValorInvalidoException.class, () -> graficas.calcularIngresosPorRubro(null));
	}

	/**
	 * Comprueba la evolución del ELO: un punto por semana (desde el lunes de la semana de inicio)
	 * con el ELO vigente al cierre de esa semana (domingo). Historial: 1000 desde el 1/10, 1016 desde
	 * el 14/10 y 1030 desde el 28/10.
	 * <ul>
	 * <li>Semana 10-05 (cierra 11/10): 1000. Semana 10-12 (cierra 18/10): 1016.
	 * Semana 10-19 (cierra 25/10): 1016.</li>
	 * <li>Del 19/10 al 1/11: semana 10-19 = 1016 y semana 10-26 (cierra 1/11) = 1030.</li>
	 * </ul>
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void evolucionEloDaUnPuntoPorSemanaConElEloAlCierre() throws Exception {
		// getJugadorPorId devuelve el tipo general Jugador; el cast lo convierte en JugadorIndividual.
		JugadorIndividual sofiaJugador = (JugadorIndividual) club.getJugadores().getJugadorPorId("JUG-3");
		// Historial de ELO con sus fechas (las listas van emparejadas por posición).
		sofiaJugador.setHistorialElo(List.of(1000f, 1016f, 1030f));
		sofiaJugador.setHistorialFechasElo(List.of(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 14), LocalDate.of(2026, 10, 28)));
		// El 7/10 cae en la semana del lunes 5/10, así que la primera categoría es "10-05".
		DatosGrafica datos = graficas.calcularEvolucionElo("JUG-3", LocalDate.of(2026, 10, 7), LocalDate.of(2026, 10, 25));
		assertEquals(List.of("10-05", "10-12", "10-19"), datos.getCategorias());
		// La serie se llama como el jugador.
		assertEquals(List.of(1000.0, 1016.0, 1016.0), valores(datos, "JUG-3"));
		assertEquals("Semana", datos.getEtiquetaEjeX());
		assertEquals("ELO", datos.getEtiquetaEjeY());
		// Rango del 19/10 al 1/11: el cambio a 1030 del 28/10 aparece en la semana 10-26.
		assertEquals(List.of(1016.0, 1030.0),
				valores(graficas.calcularEvolucionElo("JUG-3", LocalDate.of(2026, 10, 19), LocalDate.of(2026, 11, 1)), "JUG-3"));
	}

	/**
	 * Comprueba las validaciones de la evolución del ELO: un jugador de conjunto (JUG-1) no tiene
	 * ELO, un jugador inexistente lanza excepción y las fechas invertidas también.
	 */
	@Test
	void evolucionEloValidaJugadorIndividualYFechas() {
		// JUG-1 juega fútbol (conjunto): no tiene ELO.
		assertThrows(ValorInvalidoException.class, () -> graficas.calcularEvolucionElo("JUG-1", OCT_1, OCT_31));
		// JUG-404 no existe.
		assertThrows(ElementoNoEncontradoException.class, () -> graficas.calcularEvolucionElo("JUG-404", OCT_1, OCT_31));
		// Fecha final anterior a la inicial.
		assertThrows(ValorInvalidoException.class, () -> graficas.calcularEvolucionElo("JUG-3", OCT_31, OCT_1));
	}

	/**
	 * Comprueba el porcentaje de asistencia semanal: asistentes ("asistió" o "llegó tarde") sobre
	 * registros de todas las sesiones del equipo en esa semana.
	 * <ul>
	 * <li>Semana 10-05: S1 (2 asistentes de 3) + S2 (1 de 1) = 3 de 4 = 75 %.</li>
	 * <li>Semana 10-12: S3 (0 de 2) = 0 %. Semana 10-19: sin sesiones = 0 %.</li>
	 * <li>La sesión S4 es de EQ-2 y no cuenta para EQ-1; para EQ-2 da 1 de 1 = 100 %.</li>
	 * </ul>
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void asistenciaSemanalCalculaElPorcentajeDeAsistentesPorSemana() throws Exception {
		// S1 (6/10): asistió, llegó tarde y faltó.
		SesionEntrenamientoConjunto s1 = new SesionEntrenamientoConjunto("S1", LocalDate.of(2026, 10, 6), 8, 60, "mario", null, "EQ-1");
		s1.agregarAsistencia(new AsistenciaJugador("JUG-1", "asistió", s1));
		s1.agregarAsistencia(new AsistenciaJugador("JUG-2", "llegó tarde", s1));
		s1.agregarAsistencia(new AsistenciaJugador("JUG-5", "faltó", s1));
		// S2 (8/10): un asistente.
		SesionEntrenamientoConjunto s2 = new SesionEntrenamientoConjunto("S2", LocalDate.of(2026, 10, 8), 8, 60, "mario", null, "EQ-1");
		s2.agregarAsistencia(new AsistenciaJugador("JUG-1", "asistió", s2));
		// S3 (14/10): todos faltaron.
		SesionEntrenamientoConjunto s3 = new SesionEntrenamientoConjunto("S3", LocalDate.of(2026, 10, 14), 8, 60, "mario", null, "EQ-1");
		s3.agregarAsistencia(new AsistenciaJugador("JUG-1", "faltó", s3));
		s3.agregarAsistencia(new AsistenciaJugador("JUG-2", "faltó", s3));
		// S4 (6/10): sesión de EQ-2, no debe mezclarse con EQ-1.
		SesionEntrenamientoConjunto otra = new SesionEntrenamientoConjunto("S4", LocalDate.of(2026, 10, 6), 8, 60, "mario", null, "EQ-2");
		otra.agregarAsistencia(new AsistenciaJugador("JUG-9", "asistió", otra));
		// Registra las cuatro sesiones en el controlador de sesiones del club.
		for (var sesion : List.of(s1, s2, s3, otra)) {
			club.getSesionesEntrenamiento().agregarSesion(sesion);
		}
		// Act: asistencia de EQ-1 del 5/10 al 25/10 (tres semanas).
		DatosGrafica datos = graficas.calcularAsistenciaSemanal("EQ-1", LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 25));
		assertEquals(List.of("10-05", "10-12", "10-19"), datos.getCategorias());
		// 3/4 = 75 %, 0/2 = 0 %, y la semana sin sesiones en 0.
		assertEquals(List.of(75.0, 0.0, 0.0), valores(datos, "Asistencia (%)"));
		assertEquals("Asistencia (%)", datos.getEtiquetaEjeY());
		// EQ-2 en la semana del 5 al 11 de octubre: 1 de 1 = 100 %.
		assertEquals(List.of(100.0), valores(graficas.calcularAsistenciaSemanal("EQ-2", LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 11)),
				"Asistencia (%)"));
		// EQ-9 no tiene sesiones: gráfica vacía.
		assertTrue(graficas.calcularAsistenciaSemanal("EQ-9", LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 25)).estaVacia());
		// Equipo inexistente.
		assertThrows(ElementoNoEncontradoException.class, () -> graficas.calcularAsistenciaSemanal("EQ-404", OCT_1, OCT_31));
	}

	/**
	 * Método auxiliar que agrega dos torneos de noviembre y las ventas que usaron sus bonos:
	 * <ul>
	 * <li>T-1 "Copa Tenis" (competitivo, tenis): 3 inscripciones de 50000, premio en efectivo de
	 * 70000 y el bono B-1, que se usó en la venta VT-9 con 8000 de descuento.</li>
	 * <li>T-2 "Recreativo Fútbol": una inscripción gratuita y el bono B-2, usado en la venta de
	 * cafetería VC-9 con 3000 de descuento.</li>
	 * <li>VT-10 tiene un descuento de 3000 pero sin bono: no debe atribuirse a ningún torneo.</li>
	 * </ul>
	 */
	private void prepararTorneos() {
		// Torneo competitivo de tenis individual con cupo de 8 y fecha 10/11.
		TorneoCompetitivo copa = new TorneoCompetitivo("T-1", "Copa Tenis", "tenis", "individual", "sencillos", "Libre", "Intermedio", 8,
				0, LocalDate.of(2026, 11, 10), 50000);
		// Tres inscripciones (I-1..I-3) de 50000 cada una.
		for (int i = 1; i <= 3; i++) {
			copa.agregarInscripcion(new InscripcionTorneo("I-" + i, new ParticipanteIndividual("PA-" + i, "u" + i, "Intermedio", false),
					"regular", 50000, LocalDate.of(2026, 11, 1)));
		}
		// Premio en efectivo de 70000 para sofia (1.er puesto) y bono del 10 % para pedro (2.º).
		copa.agregarPremio(new PremioEfectivo("PR-1", "T-1", 1, "sofia", LocalDate.of(2026, 11, 10), 70000));
		copa.agregarPremio(new BonoDescuento("B-1", "T-1", 2, "pedro", LocalDate.of(2026, 11, 10), 10));
		// Torneo recreativo de fútbol con fecha 15/11.
		TorneoRecreativo recreativo = new TorneoRecreativo("T-2", "Recreativo Fútbol", "Fútbol", "equipo", "conjunto", "Libre", "Libre", 8,
				0, LocalDate.of(2026, 11, 15), 10);
		// Una inscripción sin costo (0).
		recreativo.agregarInscripcion(new InscripcionTorneo("I-4", new ParticipanteIndividual("PA-4", "u4", "Libre", false), "regular", 0,
				LocalDate.of(2026, 11, 2)));
		// Bono B-2 para ana.
		recreativo.agregarPremio(new BonoDescuento("B-2", "T-2", 1, "ana", LocalDate.of(2026, 11, 15), 10));
		club.getTorneos().agregarTorneo(copa);
		club.getTorneos().agregarTorneo(recreativo);
		// Venta de tienda de pedro con 8000 de descuento hecho con el bono B-1.
		VentaTienda conBono = new VentaTienda("VT-9", pedro, List.of(new ArticuloTienda("Raqueta", 80000, "Tenis")), new int[] { 1 },
				LocalDate.of(2026, 11, 12), 8000, 0, 13680);
		conBono.setIdBono("B-1");
		// Venta de tienda con 3000 de descuento pero sin bono (descuento por código, por ejemplo).
		VentaTienda sinBono = new VentaTienda("VT-10", ana, List.of(new ArticuloTienda("Gorra", 30000, "Ropa")), new int[] { 1 },
				LocalDate.of(2026, 11, 12), 3000, 0, 5130);
		// Venta de cafetería con 3000 de descuento hecho con el bono B-2.
		VentaCafeteria cafeConBono = new VentaCafeteria("VC-9", ana, List.of(new Bebida("Café", 30000, true)), new int[] { 1 },
				LocalDate.of(2026, 11, 16), 0, 0, 2160, 3000);
		cafeConBono.setIdBono("B-2");
		club.getTienda().agregarVenta(conBono);
		club.getTienda().agregarVenta(sinBono);
		club.getCafeteria().agregarVenta(cafeConBono);
	}

	/**
	 * Comprueba las finanzas de cada torneo de noviembre. Copa: recaudo 3 x 50000 = 150000,
	 * premios 70000, bonos 8000, impacto 150000 - 70000 - 8000 = 72000. Recreativo: recaudo 0,
	 * premios 0, bonos 3000, impacto -3000. El descuento de VT-10 (sin bono) no se cuenta.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void finanzasDeTorneosCalculanRecaudoPremiosBonosEImpacto() throws Exception {
		prepararTorneos();
		// Todos los deportes y tipos, en noviembre.
		List<FinanzasTorneo> finanzas = graficas.calcularFinanzasTorneos("todos", "Todos", LocalDate.of(2026, 11, 1),
				LocalDate.of(2026, 11, 30));
		// Hay dos torneos.
		assertEquals(2, finanzas.size());
		// Primero la copa.
		FinanzasTorneo copa = finanzas.get(0);
		assertEquals("T-1", copa.getIdTorneo());
		assertEquals(150000, copa.getRecaudo(), 0.01);
		assertEquals(70000, copa.getPremiosEfectivo(), 0.01);
		assertEquals(8000, copa.getDescuentosBonos(), 0.01);
		assertEquals(72000, copa.getImpactoNeto(), 0.01);
		// Luego el recreativo.
		FinanzasTorneo recreativo = finanzas.get(1);
		assertEquals(0, recreativo.getRecaudo(), 0.01);
		assertEquals(0, recreativo.getPremiosEfectivo(), 0.01);
		assertEquals(3000, recreativo.getDescuentosBonos(), 0.01);
		assertEquals(-3000, recreativo.getImpactoNeto(), 0.01);
	}

	/**
	 * Comprueba los filtros de finanzas: por deporte ("tenis" deja solo T-1), por tipo de torneo
	 * ("recreativo" deja solo T-2), por fecha (en octubre no hay torneos) y la validación de fechas.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void finanzasDeTorneosFiltranPorDeporteTipoYFecha() throws Exception {
		prepararTorneos();
		LocalDate inicio = LocalDate.of(2026, 11, 1);
		LocalDate fin = LocalDate.of(2026, 11, 30);
		// stream().map(FinanzasTorneo::getIdTorneo) usa una referencia a método (equivale a
		// f -> f.getIdTorneo()) para quedarse solo con los ids; toList() los reúne en una lista.
		assertEquals(List.of("T-1"), graficas.calcularFinanzasTorneos("tenis", "Todos", inicio, fin).stream().map(FinanzasTorneo::getIdTorneo)
				.toList());
		// Solo torneos recreativos.
		assertEquals(List.of("T-2"), graficas.calcularFinanzasTorneos("todos", "recreativo", inicio, fin).stream()
				.map(FinanzasTorneo::getIdTorneo).toList());
		// En octubre no hay torneos.
		assertTrue(graficas.calcularFinanzasTorneos("todos", "Todos", OCT_1, OCT_31).isEmpty());
		// Fechas invertidas.
		assertThrows(ValorInvalidoException.class, () -> graficas.calcularFinanzasTorneos("todos", "Todos", fin, inicio));
	}

	/**
	 * Comprueba que la gráfica de finanzas tiene una categoría por torneo (su nombre) y cuatro
	 * series en orden fijo, con los mismos valores calculados en la prueba anterior. Un deporte sin
	 * torneos da una gráfica vacía.
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void graficaDeFinanzasTieneUnaCategoriaPorTorneoYCuatroSeries() throws Exception {
		prepararTorneos();
		DatosGrafica datos = graficas.calcularGraficaFinanzasTorneos("todos", "Todos", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
		// Categorías: los nombres de los torneos.
		assertEquals(List.of("Copa Tenis", "Recreativo Fútbol"), datos.getCategorias());
		// List.copyOf(keySet()) copia los nombres de las series para comparar su orden.
		assertEquals(List.of("Recaudo", "Premios en efectivo", "Descuentos de bonos", "Impacto neto"), List.copyOf(datos.getSeries().keySet()));
		// Cada serie tiene un valor por torneo: [copa, recreativo].
		assertEquals(List.of(150000.0, 0.0), valores(datos, "Recaudo"));
		assertEquals(List.of(70000.0, 0.0), valores(datos, "Premios en efectivo"));
		assertEquals(List.of(8000.0, 3000.0), valores(datos, "Descuentos de bonos"));
		assertEquals(List.of(72000.0, -3000.0), valores(datos, "Impacto neto"));
		// No hay torneos de baloncesto.
		assertTrue(graficas.calcularGraficaFinanzasTorneos("baloncesto", "Todos", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
				.estaVacia());
	}

	/**
	 * Comprueba que {@link ControladorAdministrador} (el controlador que usa la interfaz) delega en
	 * {@link CentralGraficas} y da los mismos números, y que arma bien las opciones de los combos
	 * de filtros (equipos, jugadores, deportes, tipos de competencia y estadísticas).
	 *
	 * @throws Exception si el cálculo lanzara una excepción inesperada.
	 */
	@Test
	void controladorAdministradorDelegaEnCentralGraficas() throws Exception {
		ControladorAdministrador adm = new ControladorAdministrador(club);
		// Mismos resultados que calcularResultadosEquipo para EQ-1: 2-1-1.
		assertEquals(List.of(2.0, 1.0, 1.0), valores(adm.obtenerGraficaResultados("equipo", "EQ-1", OCT_1, OCT_31, "todos"), "Partidos"));
		// Mismos resultados que calcularResultadosJugador para JUG-3: 2-1-0.
		assertEquals(List.of(2.0, 1.0, 0.0), valores(adm.obtenerGraficaResultados("jugador", "JUG-3", OCT_1, OCT_31, "todos"), "Partidos"));
		// Goles por jugador: 5 y 1.
		assertEquals(List.of(5.0, 1.0), valores(adm.obtenerGraficaEstadisticaEquipo("EQ-1", "goles", OCT_1, OCT_31, "todos"), "goles"));
		// Opciones de equipos con el formato "id · nombre".
		assertEquals(List.of("EQ-1 · Fútbol A", "EQ-2 · Fútbol B", "EQ-9 · Básquet"), List.of(adm.getOpcionesEquipos()));
		// Opciones de jugadores individuales; se ordenan con sorted() porque el orden no está garantizado.
		assertEquals(List.of("JUG-3 · sofia", "JUG-4 · pedro"), List.of(adm.getOpcionesJugadoresIndividuales()).stream().sorted().toList());
		// Deportes: "todos" primero y luego los deportes de los equipos y jugadores, ordenados.
		assertEquals(List.of("todos", "Baloncesto", "Fútbol", "tenis"), List.of(adm.getOpcionesDeportes()));
		// Tipos de competencia en orden fijo.
		assertEquals(List.of("todos", "interno", "competencia", "torneo", "práctica"), List.of(adm.getOpcionesTiposCompetencia()));
		// Estadísticas de fútbol.
		assertEquals(List.of("goles", "asistencias"), List.of(adm.getOpcionesEstadisticas("Fútbol")));
		// En enero no hay ingresos.
		assertTrue(adm.obtenerGraficaIngresos(LocalDate.of(2026, 1, 1)).estaVacia());
		// JUG-3 tiene ELO, así que la gráfica tiene al menos una semana.
		assertTrue(adm.obtenerGraficaElo("JUG-3", OCT_1, OCT_31).getCategorias().size() > 0);
		// En este escenario EQ-1 no tiene sesiones de entrenamiento.
		assertTrue(adm.obtenerGraficaAsistencia("EQ-1", OCT_1, OCT_31).estaVacia());
		// En octubre no hay torneos.
		assertTrue(adm.obtenerGraficaFinanzasTorneos("todos", "Todos", OCT_1, OCT_31).estaVacia());
	}
}

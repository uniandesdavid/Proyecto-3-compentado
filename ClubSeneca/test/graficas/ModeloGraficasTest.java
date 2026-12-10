package graficas;

// Aserciones estáticas de JUnit 5.
// assertEquals falla si esperado y obtenido difieren; con un tercer argumento (delta) compara
// números decimales aceptando una diferencia máxima, porque float/double tienen errores de redondeo.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertNull falla si el valor no es null.
import static org.junit.jupiter.api.Assertions.assertNull;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Path representa una ruta del sistema de archivos (aquí, la carpeta temporal de la prueba).
import java.nio.file.Path;
// LocalDate: fecha sin hora. LocalDateTime: fecha con hora.
import java.time.LocalDate;
import java.time.LocalDateTime;
// List: lista ordenada; List.of crea listas inmutables.
import java.util.List;

// @Test marca un caso de prueba.
import org.junit.jupiter.api.Test;
// @TempDir pide a JUnit una carpeta temporal nueva para cada prueba, que borra al terminar.
import org.junit.jupiter.api.io.TempDir;

// Clases del modelo que alimentan las gráficas: controladores, entrenamientos, equipos,
// estadísticas, jugadores, partidos, premios, tiendas, torneos y usuarios.
import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import entrenamientos.AsistenciaJugador;
import entrenamientos.CentralSesionesEntrenamiento;
import entrenamientos.SesionEntrenamientoConjunto;
import entrenamientos.SesionEntrenamientoIndividual;
import equipos.Equipo;
import estadisticas.EstadisticaBasket;
import estadisticas.EstadisticaFutbol;
import estadisticas.EstadisticaTenisMesa;
import estadisticas.EstadisticaTenisPadel;
import estadisticas.EstadisticaVolley;
import jugadores.JugadorIndividual;
import partidos.PartidoInterno;
import partidos.PartidoTorneo;
import partidos.Partidos;
import premios.BonoDescuento;
import premios.PremioEfectivo;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import tiendas.PagoMensualidad;
import tiendas.VentaCafeteria;
import tiendas.VentaTienda;
import torneos.EquipoTorneo;
import torneos.InscripcionTorneo;
import torneos.ParticipanteIndividual;
import torneos.TorneoRecreativo;
import usuarios.Administrador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de las piezas del modelo que existen para construir las gráficas:
 * {@link DatosGrafica}, {@link FinanzasTorneo} y los métodos de consulta añadidos a estadísticas,
 * partidos, sesiones, ventas, torneos y jugadores individuales (historial de ELO con fechas).
 * <p>
 * También comprueba que la persistencia guarda y vuelve a cargar los datos nuevos (fechas del ELO
 * y bono de una venta). Para eso usa {@code @TempDir}: cada prueba escribe en una carpeta temporal
 * propia y no toca los datos reales del club.
 */
class ModeloGraficasTest {

	// JUnit inyecta aquí una carpeta temporal nueva antes de cada prueba y la borra al terminar.
	// El atributo no puede ser private para que JUnit pueda asignarlo.
	@TempDir
	Path dir;

	/**
	 * Comprueba que {@link DatosGrafica} guarda las categorías (eje X) y las series de valores en
	 * el orden en que se agregaron, y que se considera vacía mientras no tenga categorías.
	 */
	@Test
	void datosGraficaGuardaCategoriasYSeriesEnOrden() {
		// Arrange: datos de una gráfica con título y etiquetas de los ejes.
		DatosGrafica datos = new DatosGrafica("Título", "X", "Y");
		// Recién creada no tiene categorías: está vacía.
		assertTrue(datos.estaVacia());
		// Agrega la categoría "a" y el valor 0 a la serie "s1".
		datos.agregarCategoria("a");
		datos.agregarValor("s1", 0);
		// Ya tiene una categoría: no está vacía (aunque el valor sea 0).
		assertFalse(datos.estaVacia());
		// Segunda categoría "b": la serie s1 recibe 4 y aparece una serie nueva s2 con 1.
		datos.agregarCategoria("b");
		datos.agregarValor("s1", 4);
		datos.agregarValor("s2", 1);
		assertFalse(datos.estaVacia());
		// Las categorías conservan el orden de inserción.
		assertEquals(List.of("a", "b"), datos.getCategorias());
		// List.copyOf copia las claves del mapa de series a una lista para comparar el orden:
		// s1 se creó antes que s2 (el mapa conserva el orden de inserción).
		assertEquals(List.of("s1", "s2"), List.copyOf(datos.getSeries().keySet()));
		// Los valores se guardan como double: 0 y 4 quedan como 0.0 y 4.0.
		assertEquals(List.of(0.0, 4.0), datos.getSeries().get("s1"));
		// Los textos del constructor se devuelven tal cual.
		assertEquals("Título", datos.getTitulo());
		assertEquals("X", datos.getEtiquetaEjeX());
		assertEquals("Y", datos.getEtiquetaEjeY());
	}

	/**
	 * Comprueba el impacto neto de un torneo: recaudo menos premios en efectivo menos descuentos
	 * por bonos. 200000 - 120000 - 30000 = 50000; y 0 - 0 - 10000 = -10000 (pérdida).
	 */
	@Test
	void finanzasTorneoCalculaElImpactoNeto() {
		// FinanzasTorneo(id, nombre, recaudo, premios en efectivo, descuentos por bonos).
		FinanzasTorneo finanzas = new FinanzasTorneo("T-1", "Copa", 200000, 120000, 30000);
		// 0.01 es el margen de error permitido al comparar números decimales.
		assertEquals(50000, finanzas.getImpactoNeto(), 0.01);
		// Un torneo sin recaudo que entregó bonos tiene impacto negativo.
		assertEquals(-10000, new FinanzasTorneo("T-2", "Rec", 0, 0, 10000).getImpactoNeto(), 0.01);
	}

	/**
	 * Comprueba que cada estadística se puede consultar por el nombre de su campo con
	 * {@code getValor}, que un nombre que no corresponde al deporte devuelve 0 y que cada deporte
	 * informa los nombres de sus estadísticas.
	 */
	@Test
	void estadisticasSeConsultanPorNombre() {
		// Fútbol: 3 goles y 2 asistencias.
		EstadisticaFutbol futbol = new EstadisticaFutbol("J", 3, 2);
		assertEquals(3, futbol.getValor("goles"));
		assertEquals(2, futbol.getValor("asistencias"));
		// "aces" no es una estadística de fútbol: devuelve 0.
		assertEquals(0, futbol.getValor("aces"));
		// Baloncesto: 7 puntos y 5 rebotes.
		assertEquals(7, new EstadisticaBasket("J", 7, 5).getValor("puntos"));
		assertEquals(5, new EstadisticaBasket("J", 7, 5).getValor("rebotes"));
		// Voleibol: 4 aces y 1 bloqueo.
		assertEquals(4, new EstadisticaVolley("J", 4, 1).getValor("aces"));
		// Tenis de mesa: 2 sets y 11 puntos totales.
		assertEquals(11, new EstadisticaTenisMesa("J", 2, 11).getValor("puntosTotales"));
		// Tenis/pádel: (jugador, sets, games, aces, errores no forzados).
		EstadisticaTenisPadel tenis = new EstadisticaTenisPadel("J", 2, 12, 5, 3);
		assertEquals(5, tenis.getValor("aces"));
		assertEquals(3, tenis.getValor("erroresNoForzados"));
		// getNombresEstadisticas devuelve un arreglo; List.of(arreglo) lo convierte en lista para comparar.
		assertEquals(List.of("aces", "bloqueos"), List.of(new EstadisticaVolley("J", 0, 0).getNombresEstadisticas()));
	}

	/**
	 * Comprueba el tipo de cada partido ("interno" o "torneo") y el resultado para un equipo o un
	 * jugador. Un partido interno solo informa el resultado después de cerrarse; un partido de
	 * torneo se cierra solo al registrar el marcador. Un equipo o jugador que no jugó recibe null.
	 */
	@Test
	void partidosConocenTipoYResultado() {
		// Dos equipos del club que se enfrentan.
		Equipo a = new Equipo("EQ-1", "A", "Fútbol", "Mayores", 20);
		Equipo b = new Equipo("EQ-2", "B", "Fútbol", "Mayores", 20);
		// Partido interno A vs B con nóminas vacías (new String[0]).
		PartidoInterno interno = new PartidoInterno("P1", a, b, LocalDateTime.of(2026, 10, 5, 10, 0), new String[0], new String[0]);
		assertEquals("interno", interno.getTipoCompetencia());
		// A anota 1 y B anota 2.
		interno.registrarMarcador(1, 2);
		// Mientras el partido no esté cerrado no hay resultado oficial.
		assertNull(interno.getResultadoParaEquipo("EQ-1"));
		// Cierra el partido.
		interno.setCerrado();
		// 1-2: A pierde y B gana.
		assertEquals("derrota", interno.getResultadoParaEquipo("EQ-1"));
		assertEquals("victoria", interno.getResultadoParaEquipo("EQ-2"));
		// EQ-3 no jugó este partido.
		assertNull(interno.getResultadoParaEquipo("EQ-3"));
		// Partido de torneo entre los mismos equipos envueltos como participantes EquipoTorneo.
		PartidoTorneo torneo = new PartidoTorneo("P2", "T-1", new EquipoTorneo("PA-1", a), new EquipoTorneo("PA-2", b),
				LocalDateTime.of(2026, 10, 6, 10, 0), "Fútbol", "Mayores");
		assertEquals("torneo", torneo.getTipoCompetencia());
		// 2-2: en un partido de torneo registrar el marcador también lo cierra.
		torneo.registrarMarcador(2, 2);
		assertEquals("empate", torneo.getResultadoParaEquipo("EQ-1"));
		// Jugadora individual de tenis asociada al socio "sofia".
		Socio sofia = new Socio("sofia", "pw", "Sofía", "20");
		JugadorIndividual jugador = new JugadorIndividual("JUG-3", sofia, "tenis", "Intermedio", 1000);
		// Partido individual: pedro (participante 1) contra sofia (participante 2).
		PartidoTorneo individual = new PartidoTorneo("P3", "T-2", new ParticipanteIndividual("PA-3", "pedro", "Intermedio", false),
				new ParticipanteIndividual("PA-4", "sofia", "Intermedio", false), LocalDateTime.of(2026, 10, 7, 10, 0), "tenis", "Intermedio");
		// 0-2: gana el participante 2, que es sofia.
		individual.registrarMarcador(0, 2);
		assertEquals("victoria", individual.getResultadoParaJugador(jugador));
		// Sofía no participó en el partido interno entre equipos.
		assertNull(interno.getResultadoParaJugador(jugador));
	}

	/**
	 * Comprueba que {@link Partidos#sumarEstadistica} suma un campo de un jugador sobre los
	 * partidos dentro de un rango de fechas y de un tipo de competencia.
	 * JUG-1 hizo 2 goles y 1 asistencia el 5/10 y 1 gol y 3 asistencias el 9/10.
	 */
	@Test
	void partidosSumanUnaEstadisticaPorJugador() {
		// Controlador de partidos sin controlador de jugadores (null): no hace falta aquí.
		Partidos partidos = new Partidos(null);
		Equipo a = new Equipo("EQ-1", "A", "Fútbol", "Mayores", 20);
		Equipo b = new Equipo("EQ-2", "B", "Fútbol", "Mayores", 20);
		// Partido del 5 de octubre: JUG-1 2 goles 1 asistencia; JUG-2 4 goles.
		PartidoInterno p1 = new PartidoInterno("P1", a, b, LocalDateTime.of(2026, 10, 5, 10, 0), new String[0], new String[0]);
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-1", 2, 1));
		p1.agregarEstadistica(new EstadisticaFutbol("JUG-2", 4, 0));
		// Partido del 9 de octubre: JUG-1 1 gol 3 asistencias.
		PartidoInterno p2 = new PartidoInterno("P2", a, b, LocalDateTime.of(2026, 10, 9, 10, 0), new String[0], new String[0]);
		p2.agregarEstadistica(new EstadisticaFutbol("JUG-1", 1, 3));
		partidos.agregarPartido(p1);
		partidos.agregarPartido(p2);
		// Rango que cubre todo octubre.
		LocalDate inicio = LocalDate.of(2026, 10, 1);
		LocalDate fin = LocalDate.of(2026, 10, 31);
		// Goles de JUG-1 en todo el mes y en cualquier tipo de partido: 2 + 1 = 3.
		assertEquals(3, partidos.sumarEstadistica("JUG-1", "goles", inicio, fin, "todos"));
		// Asistencias: 1 + 3 = 4; null como tipo también significa "todos".
		assertEquals(4, partidos.sumarEstadistica("JUG-1", "asistencias", inicio, fin, null));
		// Hasta el 6 de octubre solo cuenta el primer partido: 2 goles.
		assertEquals(2, partidos.sumarEstadistica("JUG-1", "goles", inicio, LocalDate.of(2026, 10, 6), "interno"));
		// Ambos partidos son internos, así que filtrando por "torneo" la suma es 0.
		assertEquals(0, partidos.sumarEstadistica("JUG-1", "goles", inicio, fin, "torneo"));
	}

	/**
	 * Comprueba que una sesión cuenta como asistentes a quienes "asistió" o "llegó tarde" (no a
	 * quien "faltó"), y que el controlador filtra las sesiones de un equipo por rango de fechas,
	 * ignorando sesiones de otros equipos y sesiones individuales.
	 */
	@Test
	void sesionesCuentanAsistentesYSeFiltranPorEquipo() {
		// Controlador de sesiones vacío.
		CentralSesionesEntrenamiento central = new CentralSesionesEntrenamiento();
		// Sesión S1 del equipo EQ-1 el 6/10 a las 8, de 60 minutos, sin reserva (null).
		SesionEntrenamientoConjunto s1 = new SesionEntrenamientoConjunto("S1", LocalDate.of(2026, 10, 6), 8, 60, "mario", null, "EQ-1");
		// Tres registros de asistencia: asistió, llegó tarde y faltó.
		s1.agregarAsistencia(new AsistenciaJugador("J1", "asistió", s1));
		s1.agregarAsistencia(new AsistenciaJugador("J2", "llegó tarde", s1));
		s1.agregarAsistencia(new AsistenciaJugador("J3", "faltó", s1));
		// Asistentes: J1 y J2 (llegar tarde cuenta como asistir).
		assertEquals(2, s1.contarAsistentes());
		// Registros totales: los tres.
		assertEquals(3, s1.contarRegistros());
		// S2: EQ-1 el 20/10. S3: EQ-2 el 7/10. S4: sesión individual el 7/10.
		SesionEntrenamientoConjunto s2 = new SesionEntrenamientoConjunto("S2", LocalDate.of(2026, 10, 20), 8, 60, "mario", null, "EQ-1");
		SesionEntrenamientoConjunto s3 = new SesionEntrenamientoConjunto("S3", LocalDate.of(2026, 10, 7), 8, 60, "mario", null, "EQ-2");
		SesionEntrenamientoIndividual s4 = new SesionEntrenamientoIndividual("S4", LocalDate.of(2026, 10, 7), 8, 60, "mario", null,
				new String[] { "J1" });
		central.agregarSesion(s1);
		central.agregarSesion(s2);
		central.agregarSesion(s3);
		central.agregarSesion(s4);
		// Del 1 al 15 de octubre, EQ-1 solo tiene S1 (S2 es el 20).
		// stream() recorre la lista, map transforma cada sesión en su id con una lambda y
		// toList() junta los resultados en una lista nueva.
		assertEquals(List.of("S1"), central.getSesionesDeEquipo("EQ-1", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15)).stream()
				.map(s -> s.getIdSesion()).toList());
		// En todo octubre EQ-1 tiene S1 y S2.
		assertEquals(2, central.getSesionesDeEquipo("EQ-1", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)).size());
	}

	/**
	 * Comprueba el ingreso sin impuestos de cada tipo de venta y el descuento atribuible a un bono.
	 * <ul>
	 * <li>Tienda: 2 raquetas de 100000 = 200000, menos 20000 de descuento y 1000 en puntos = 179000.</li>
	 * <li>El descuento solo cuenta como "por bono" cuando la venta tiene un id de bono.</li>
	 * <li>Cafetería: 3 cafés de 5000 = 15000 (la propina y el IVA no son ingreso del club).</li>
	 * <li>Mensualidad: su valor completo, 150000.</li>
	 * </ul>
	 */
	@Test
	void ventasCalculanIngresoSinImpuestosYDescuentoPorBono() {
		Socio ana = new Socio("ana", "pw", "Ana", "20");
		// VentaTienda(id, comprador, artículos, cantidades, fecha, descuento, puntos redimidos, IVA).
		VentaTienda tienda = new VentaTienda("VT-1", ana, List.of(new ArticuloTienda("Raqueta", 100000, "Tenis")), new int[] { 2 },
				LocalDate.of(2026, 11, 1), 20000, 1000, 34010);
		// 200000 - 20000 - 1000 = 179000.
		assertEquals(179000, tienda.calcularIngresoSinImpuestos(), 0.01);
		// Sin bono asociado, el descuento no se atribuye a un bono.
		assertEquals(0, tienda.getDescuentoPorBono(), 0.01);
		// Se asocia el bono B-1 a la venta.
		tienda.setIdBono("B-1");
		assertEquals("B-1", tienda.getIdBono());
		// Ahora los 20000 de descuento se cuentan como descuento por bono.
		assertEquals(20000, tienda.getDescuentoPorBono(), 0.01);
		// VentaCafeteria(id, comprador, artículos, cantidades, fecha, propina, puntos, IVA, descuento).
		VentaCafeteria cafe = new VentaCafeteria("VC-1", ana, List.of(new Bebida("Café", 5000, true)), new int[] { 3 },
				LocalDate.of(2026, 11, 1), 2000, 0, 1200, 0);
		// 3 x 5000 = 15000.
		assertEquals(15000, cafe.calcularIngresoSinImpuestos(), 0.01);
		// PagoMensualidad(socio, valor, fecha, periodo): el ingreso es el valor completo.
		assertEquals(150000, new PagoMensualidad(ana, 150000, LocalDate.of(2026, 11, 1), "2026-11").calcularIngresoSinImpuestos(), 0.01);
	}

	/**
	 * Comprueba que al vender en la tienda y en la cafetería con un bono del 10 %, la venta guarda
	 * el id del bono y el descuento aplicado: 10 % de 2 x 10000 = 2000 en la tienda y 10 % de
	 * 2 x 5000 = 1000 en la cafetería. Una venta sin bono deja el id en null.
	 *
	 * @throws Exception si alguna venta válida fallara (inventario, artículo inexistente...).
	 */
	@Test
	void tiendaYCafeteriaGuardanElBonoDeLaVenta() throws Exception {
		// Club que usa la carpeta temporal de la prueba como carpeta de datos.
		CentralClubSeneca club = new CentralClubSeneca(dir.toString());
		Socio ana = new Socio("ana", "pw", "Ana", "20");
		// Agrega un grip de 10000 a la tienda y le pone 5 unidades de inventario.
		club.getTienda().agregarArticulo(new ArticuloTienda("Grip", 10000, "Tenis"));
		club.getTienda().abastecer("Grip", 5);
		// Agrega un café de 5000 a la cafetería con 5 unidades.
		club.getCafeteria().agregarArticulo(new Bebida("Café", 5000, true));
		club.getCafeteria().abastecer("Café", 5);
		// Bono B-7 del torneo T-1 (puesto 1) para "ana", del 10 %.
		BonoDescuento bono = new BonoDescuento("B-7", "T-1", 1, "ana", LocalDate.of(2026, 11, 1), 10);
		// Venta de 2 grips sin código de descuento (null), sin puntos (0) y con el bono.
		VentaTienda venta = club.getTienda().registrarVenta(ana, new String[] { "Grip" }, new int[] { 2 }, null, 0, bono);
		assertEquals("B-7", venta.getIdBono());
		// 10 % de 20000 = 2000.
		assertEquals(2000, venta.getDescuentoPorBono(), 0.01);
		// Venta de 2 cafés con el mismo bono (sin propina ni puntos).
		VentaCafeteria cafe = club.getCafeteria().registrarVenta(ana, new String[] { "Café" }, new int[] { 2 }, 0, 0, bono);
		assertEquals("B-7", cafe.getIdBono());
		// 10 % de 10000 = 1000.
		assertEquals(1000, cafe.getDescuentoPorBono(), 0.01);
		// La sobrecarga sin bono deja la venta sin id de bono.
		assertNull(club.getTienda().registrarVenta(ana, new String[] { "Grip" }, new int[] { 1 }, null, 0).getIdBono());
	}

	/**
	 * Comprueba los totales de un torneo recreativo: recaudo de inscripciones (20000 + 15000 = 35000),
	 * premios en efectivo (25000 + 5000 = 30000) y la lista de bonos entregados (solo B-1).
	 */
	@Test
	void torneoCalculaRecaudoPremiosYBonos() {
		// Torneo recreativo individual de tenis con cupo de 8.
		TorneoRecreativo torneo = new TorneoRecreativo("T-1", "Rec", "tenis", "individual", "sencillos", "Libre", "Libre", 8, 0,
				LocalDate.of(2026, 11, 1), 10);
		// Dos inscripciones que pagaron 20000 y 15000.
		torneo.agregarInscripcion(new InscripcionTorneo("I-1", new ParticipanteIndividual("PA-1", "a", "Libre", false), "regular", 20000,
				LocalDate.of(2026, 10, 1)));
		torneo.agregarInscripcion(new InscripcionTorneo("I-2", new ParticipanteIndividual("PA-2", "b", "Libre", false), "regular", 15000,
				LocalDate.of(2026, 10, 1)));
		// Dos premios en efectivo (puestos 1 y 2) y un bono de descuento (puesto 3).
		torneo.agregarPremio(new PremioEfectivo("PR-1", "T-1", 1, "a", LocalDate.of(2026, 11, 1), 25000));
		torneo.agregarPremio(new PremioEfectivo("PR-2", "T-1", 2, "b", LocalDate.of(2026, 11, 1), 5000));
		torneo.agregarPremio(new BonoDescuento("B-1", "T-1", 3, "c", LocalDate.of(2026, 11, 1), 10));
		// 20000 + 15000.
		assertEquals(35000, torneo.calcularRecaudo(), 0.01);
		// 25000 + 5000 (el bono no es efectivo).
		assertEquals(30000, torneo.calcularPremiosEfectivo(), 0.01);
		// Solo B-1 es bono.
		assertEquals(List.of("B-1"), torneo.getIdsBonos());
		// En total hay tres premios.
		assertEquals(3, torneo.getPremios().size());
	}

	/**
	 * Comprueba el historial de ELO con fechas de un jugador individual y {@code getEloAl}, que
	 * devuelve el ELO vigente al cierre de una fecha: el último registrado en o antes de ese día
	 * (y el primero si la fecha es anterior a todo el historial).
	 */
	@Test
	void jugadorIndividualConoceElEloAlCierreDeUnaFecha() {
		// Jugador con ELO inicial 1000: el historial arranca con una fecha.
		JugadorIndividual jugador = new JugadorIndividual("JUG-1", new Socio("ana", "pw", "Ana", "20"), "tenis", "Intermedio", 1000);
		assertEquals(1, jugador.getHistorialFechasElo().size());
		// Cambiar el ELO agrega una entrada más al historial.
		jugador.setElo(1020);
		assertEquals(2, jugador.getHistorialFechasElo().size());
		// La nueva entrada lleva la fecha de hoy (LocalDate.now()).
		assertEquals(LocalDate.now(), jugador.getHistorialFechasElo().get(1));
		// Reemplaza el historial por uno conocido: 1000 el 1/10, 1020 el 10/10 y 990 el 20/10.
		// El sufijo "f" indica literales float.
		jugador.setHistorialElo(List.of(1000f, 1020f, 990f));
		jugador.setHistorialFechasElo(List.of(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 20)));
		// Antes de la primera fecha se usa el primer valor: 1000.
		assertEquals(1000, jugador.getEloAl(LocalDate.of(2026, 9, 1)), 0.01);
		// El 9/10 aún no ha llegado el cambio del 10/10: 1000.
		assertEquals(1000, jugador.getEloAl(LocalDate.of(2026, 10, 9)), 0.01);
		// El mismo 10/10 ya cuenta el cambio: 1020.
		assertEquals(1020, jugador.getEloAl(LocalDate.of(2026, 10, 10)), 0.01);
		// Después del 20/10 rige el último valor: 990.
		assertEquals(990, jugador.getEloAl(LocalDate.of(2026, 12, 1)), 0.01);
	}

	/**
	 * Prueba de ida y vuelta de la persistencia: guarda el club en la carpeta temporal, lo carga en
	 * un club nuevo y verifica que se conservaron las fechas del historial de ELO y el id de bono
	 * de una venta.
	 *
	 * @throws Exception si registrar usuarios, crear el jugador o guardar/cargar los archivos fallara.
	 */
	@Test
	void persistenciaGuardaFechasEloYBonoDeLasVentas() throws Exception {
		// Club que guarda sus archivos JSON en la carpeta temporal.
		CentralClubSeneca club = new CentralClubSeneca(dir.toString());
		ControladorAdministrador adm = new ControladorAdministrador(club);
		// Registra un administrador y la socia "ana".
		adm.registrarUsuario(new Administrador("admin", "pw"));
		adm.registrarUsuario(new Socio("ana", "pw", "Ana", "20"));
		// Crea un jugador de tenis para ana; el controlador asigna id y usuario reales.
		adm.crearJugador("ana", new JugadorIndividual("tmp", null, "tenis", "Intermedio", 1000));
		// Recupera el jugador creado.
		JugadorIndividual jugador = club.getJugadores().getJugadorIndividual("ana", "tenis");
		// Historial: 1000 el 1/10 y 1030 el 15/10.
		jugador.setHistorialElo(List.of(1000f, 1030f));
		jugador.setHistorialFechasElo(List.of(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15)));
		// Venta de un grip con el bono B-9.
		club.getTienda().agregarArticulo(new ArticuloTienda("Grip", 10000, "Tenis"));
		VentaTienda venta = new VentaTienda("VT-1", club.getUsuarios().getUsuario("ana"), List.of(club.getTienda().getArticulo("Grip")),
				new int[] { 1 }, LocalDate.of(2026, 11, 1), 1000, 0, 1710);
		venta.setIdBono("B-9");
		club.getTienda().agregarVenta(venta);
		// Act: escribe todo a disco.
		club.guardarInformacion();
		// Un club nuevo sobre la misma carpeta lee lo que se guardó.
		CentralClubSeneca cargado = new CentralClubSeneca(dir.toString());
		cargado.cargarInformacion();
		// Assert: las fechas del ELO sobrevivieron al guardado y la carga.
		JugadorIndividual cargadoJugador = cargado.getJugadores().getJugadorIndividual("ana", "tenis");
		assertEquals(List.of(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15)), cargadoJugador.getHistorialFechasElo());
		// El 20/10 rige el último valor, 1030.
		assertEquals(1030, cargadoJugador.getEloAl(LocalDate.of(2026, 10, 20)), 0.01);
		// El id del bono de la venta también se conservó.
		assertEquals("B-9", cargado.getTienda().getVentas().get(0).getIdBono());
	}
}

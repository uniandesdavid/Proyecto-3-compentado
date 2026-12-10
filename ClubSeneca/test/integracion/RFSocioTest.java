// Paquete de las pruebas de integración: prueban el sistema completo (controladores + modelo) a través de casos de uso.
package integracion;

// "import static" permite llamar a los métodos de aserción de JUnit sin escribir "Assertions." delante.
// assertArrayEquals compara dos arreglos elemento por elemento y falla si alguno difiere.
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
// assertEquals falla si el valor esperado (primer argumento) y el real (segundo) son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertInstanceOf falla si el objeto no es una instancia de la clase indicada.
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
// assertSame falla si las dos referencias no apuntan exactamente al mismo objeto (compara con ==, no con equals).
import static org.junit.jupiter.api.Assertions.assertSame;
// assertThrows ejecuta un bloque de código y falla si NO lanza la excepción del tipo indicado.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Path representa la carpeta temporal donde el sistema guarda sus JSON durante la prueba.
import java.nio.file.Path;
// LocalDate representa una fecha sin hora (año, mes, día).
import java.time.LocalDate;
// LocalDateTime representa una fecha con hora; se usa para crear una reserva "en curso" ahora mismo.
import java.time.LocalDateTime;
// List es la interfaz de listas; List.of crea listas inmutables.
import java.util.List;

// @BeforeEach marca un método que JUnit ejecuta antes de CADA prueba, para empezar siempre desde cero.
import org.junit.jupiter.api.BeforeEach;
// @DisplayName da a una prueba o grupo un nombre legible que aparece en el reporte de JUnit.
import org.junit.jupiter.api.DisplayName;
// @Nested permite agrupar pruebas en clases internas (aquí, un grupo por requisito funcional).
import org.junit.jupiter.api.Nested;
// @Test marca un método como caso de prueba.
import org.junit.jupiter.api.Test;
// @TempDir hace que JUnit cree una carpeta temporal nueva para cada prueba y la borre al terminar.
import org.junit.jupiter.api.io.TempDir;

// Controladores (capa que recibe las acciones de cada tipo de usuario).
import controladores.ControladorAdministrador;
import controladores.ControladorEmpleado;
import controladores.ControladorEntrenador;
import controladores.ControladorParticipante;
import controladores.ControladorRol;
import controladores.ControladorSocio;
// Estadísticas de partido de tenis de mesa y de tenis/pádel.
import estadisticas.EstadisticaTenisMesa;
import estadisticas.EstadisticaTenisPadel;
// Excepciones propias del sistema que las pruebas esperan ver lanzadas en los casos de error.
import excepciones.BebidaCalienteException;
import excepciones.CapacidadInstalacionException;
import excepciones.CredencialesInvalidasException;
import excepciones.InstalacionNoDisponibleException;
import excepciones.InventarioInsuficienteException;
import excepciones.MaximoSimultaneasException;
import excepciones.NivelIncompatibleException;
import excepciones.PuntosInsuficientesException;
import excepciones.ValorInvalidoException;
// Clases del modelo usadas en las pruebas.
import instalaciones.Instalacion;
import jugadores.JugadorIndividual;
import partidos.Partido;
import partidos.PartidoPractica;
import reservas.Reserva;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import tiendas.Snack;
import tiendas.VentaCafeteria;
import tiendas.VentaTienda;
import usuarios.Entrenador;
import usuarios.EstudianteNoSocio;
import usuarios.Fisioterapeuta;
import usuarios.PersonaExterna;
import usuarios.Socio;

/**
 * Casos de prueba de RF-S01 a RF-S06 y RF-T (sección 4 del análisis).
 * <p>
 * Prueba los requisitos funcionales del socio (reservar, programar prácticas, comprar, redimir puntos,
 * registrar estadísticas, comprar en la cafetería) y el inicio de sesión de todos los tipos de usuario (RF-T).
 * Cada clase interna {@code @Nested} agrupa los casos de un requisito; cada {@code @DisplayName} copia el caso
 * de prueba del documento de análisis, para poder rastrear qué prueba cubre qué caso.
 * <p>
 * Todas las pruebas siguen el patrón Arrange-Act-Assert: preparar los datos (normalmente con un método
 * auxiliar privado), ejecutar la acción del caso de uso y comprobar el resultado con aserciones.
 */
class RFSocioTest {

	/** Fecha fija de las reservas de prueba (un sábado); usar una fecha fija hace que la prueba sea repetible. */
	private static final LocalDate SABADO = LocalDate.of(2026, 10, 17);

	/** Carpeta temporal nueva para cada prueba; JUnit la crea y la inyecta aquí gracias a {@code @TempDir}. */
	@TempDir
	Path dir;
	/** Club de prueba con un administrador ya conectado; se recrea antes de cada prueba. */
	Club club;

	/**
	 * Se ejecuta antes de cada prueba ({@code @BeforeEach}): crea un club vacío, así ninguna prueba depende de otra.
	 *
	 * @throws Exception si falla la creación del club
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Se arma un club nuevo que guarda sus datos en la carpeta temporal de esta prueba.
		club = new Club(dir);
	}

	/**
	 * Crea un jugador individual; si el usuario todavía no existe, primero lo registra como socio de 25 años.
	 *
	 * @param username usuario dueño del jugador
	 * @param disciplina disciplina de raqueta
	 * @param nivel nivel del jugador
	 * @param elo ELO inicial
	 * @return el id del jugador creado
	 * @throws Exception si alguna creación falla
	 */
	private String jugador(String username, String disciplina, String nivel, float elo) throws Exception {
		// getUsuario devuelve null si no hay un usuario con ese username.
		if (club.central.getUsuarios().getUsuario(username) == null) {
			// Solo se registra el socio una vez; así un mismo socio puede tener jugadores de varias disciplinas.
			club.socio(username, "25");
		}
		// Se crea el jugador individual y se devuelve su id.
		return club.individual(username, disciplina, nivel, elo);
	}

	/**
	 * Devuelve solo los partidos de práctica que hay en el sistema.
	 *
	 * @return lista de partidos de práctica (no incluye partidos de torneo)
	 */
	private List<PartidoPractica> practicas() {
		// stream() recorre la lista; filter deja los que son PartidoPractica; map los convierte (cast) a ese tipo;
		// toList() junta el resultado en una lista nueva inmutable.
		return club.central.getPartidos().getPartidos().stream().filter(p -> p instanceof PartidoPractica).map(p -> (PartidoPractica) p)
				.toList();
	}

	/** Ids de los 4 jugadores de tenis para un partido de dobles: [0] y [1] equipo 1, [2] y [3] equipo 2. */
	private String[] dobles;
	/** Controlador de la socia Ana, que hace las reservas en los casos de RF-S01. */
	private ControladorSocio ana;

	/**
	 * Prepara el escenario de dobles y hace que Ana reserve la cancha INS-1 el sábado a las 10:00 (caso feliz de RF-S01).
	 *
	 * @throws Exception si la reserva falla
	 */
	private void anaReservaDobles() throws Exception {
		// Crea la cancha y los 4 jugadores.
		prepararDobles();
		// Reserva: instalación, fecha, bloques de hora, modalidad, jugadores del equipo 1 y del equipo 2.
		ana.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "dobles", new String[] { dobles[0], dobles[1] },
				new String[] { dobles[2], dobles[3] });
	}

	/**
	 * Crea una cancha de tenis descubierta (INS-1) y 4 socias con jugador de tenis Intermedio y ELO 1000; Ana inicia sesión.
	 *
	 * @throws Exception si alguna creación falla
	 */
	private void prepararDobles() throws Exception {
		// agregarInstalacion(tipo, capacidad, techada): la primera instalación recibe el id "INS-1".
		club.adm.agregarInstalacion("tenis", 4, false);
		// Mismo nivel para todas, así el nivel no impide el partido.
		dobles = new String[] { jugador("ana", "tenis", "Intermedio", 1000), jugador("bea", "tenis", "Intermedio", 1000),
				jugador("carla", "tenis", "Intermedio", 1000), jugador("dora", "tenis", "Intermedio", 1000) };
		// Ana inicia sesión y se guarda su controlador de socio.
		ana = club.login("ana");
	}

	/**
	 * Escenario de RF-S03: la socia Ana compra 2 "Pelotas Tenis" de 20000 cada una (había 6 en inventario).
	 *
	 * @return la socia compradora, para revisar sus puntos
	 * @throws Exception si la compra falla
	 */
	private Socio socioCompraPelotas() throws Exception {
		// Se registra la socia.
		Socio socio = club.socio("ana", "20");
		// El administrador agrega el artículo (nombre, precio, categoría) a la tienda.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Pelotas Tenis", 20000, "Tenis"));
		// Y lo abastece con 6 unidades.
		club.adm.abastecer("Tienda", "Pelotas Tenis", 6);
		// comprar(tienda, nombres, cantidades, códigoDescuento, propina, puntosARedimir): 2 unidades, sin código ni puntos.
		((ControladorSocio) club.login("ana")).comprar("Tienda", new String[] { "Pelotas Tenis" }, new int[] { 2 }, null, 0, 0);
		// Se devuelve la socia para las aserciones.
		return socio;
	}

	/**
	 * Escenario de RF-S04: Ana tiene 500 puntos y compra una "Gorra" de 30000 redimiendo 300 puntos.
	 *
	 * @return el controlador de Ana, para consultar puntos o intentar otra compra
	 * @throws Exception si la compra falla
	 */
	private ControladorSocio socioRedime() throws Exception {
		// Se registra la socia y se le asignan 500 puntos de fidelidad iniciales.
		club.socio("ana", "20").setPuntosFidelidad(500);
		// Se agrega el artículo a la tienda y se abastece con 3 unidades.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Gorra", 30000, "Ropa"));
		club.adm.abastecer("Tienda", "Gorra", 3);
		// Ana inicia sesión.
		ControladorSocio socio = club.login("ana");
		// Compra 1 gorra redimiendo 300 puntos (último argumento).
		socio.comprar("Tienda", new String[] { "Gorra" }, new int[] { 1 }, null, 0, 300);
		// Se devuelve el controlador.
		return socio;
	}

	/** Ids de los jugadores del partido de RF-S05: tenis de Ana, tenis de Sofía y pádel de Ana. */
	private String anaTenis, sofiaTenis, anaPadel;
	/** Partido de práctica de tenis entre Ana y Sofía. */
	private Partido partidoTenis;

	/**
	 * Escenario de RF-S05: Ana y Sofía (tenis, ELO 1000 ambas) juegan un partido de sencillos que gana Ana 2 sets a 0.
	 * Ana además tiene un jugador de pádel con ELO 1100, que no debe cambiar.
	 *
	 * @throws Exception si la reserva o el registro del resultado fallan
	 */
	private void partidoAnaSofia() throws Exception {
		// Cancha de tenis INS-1.
		club.adm.agregarInstalacion("tenis", 4, false);
		// Jugadoras de tenis con el mismo ELO: así la probabilidad esperada de ganar es 0.5 para cada una.
		anaTenis = jugador("ana", "tenis", "Intermedio", 1000);
		sofiaTenis = jugador("sofia", "tenis", "Intermedio", 1000);
		// Ana ya existe, por eso se usa club.individual directamente para su jugador de pádel.
		anaPadel = club.individual("ana", "padel", "Intermedio", 1100);
		// Ana inicia sesión y reserva para sencillos (1 contra 1).
		ControladorSocio socio = club.login("ana");
		socio.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "sencillos", new String[] { anaTenis }, new String[] { sofiaTenis });
		// La reserva crea el partido de práctica; es el único, por eso get(0).
		partidoTenis = practicas().get(0);
		// Se registra el resultado: EstadisticaTenisPadel(jugador, sets, games, aces, erroresNoForzados).
		// Ana ganó 2 sets y Sofía 0, por eso Ana es la ganadora.
		socio.registrarResultadoPartidoPractica(partidoTenis.getIdPartido(),
				List.of(new EstadisticaTenisPadel(anaTenis, 2, 12, 3, 5), new EstadisticaTenisPadel(sofiaTenis, 0, 7, 1, 9)));
	}

	/** Socia que compra en la cafetería en los casos de RF-S06. */
	private Socio socioCafeteria;
	/** Controlador de esa socia. */
	private ControladorSocio cafeteriaSocio;

	/**
	 * Escenario de RF-S06: cafetería con una barra de granola (6000, alérgenos maní y gluten), un café caliente
	 * (5000) y una limonada fría (4000), 10 unidades de cada uno; la socia Ana inicia sesión.
	 *
	 * @throws Exception si alguna operación falla
	 */
	private void cafeteria() throws Exception {
		// Snack(nombre, precio, alérgenos).
		club.adm.agregarArticulo("Cafeteria", new Snack("Barra de granola", 6000, new String[] { "maní", "gluten" }));
		// Bebida(nombre, precio, esCaliente): el café es caliente (true) y la limonada no (false).
		club.adm.agregarArticulo("Cafeteria", new Bebida("Café", 5000, true));
		club.adm.agregarArticulo("Cafeteria", new Bebida("Limonada", 4000, false));
		// Se abastecen 10 unidades de cada artículo.
		club.adm.abastecer("Cafeteria", "Barra de granola", 10);
		club.adm.abastecer("Cafeteria", "Café", 10);
		club.adm.abastecer("Cafeteria", "Limonada", 10);
		// Se registra la socia y se inicia su sesión.
		socioCafeteria = club.socio("ana", "20");
		cafeteriaSocio = club.login("ana");
	}

	/**
	 * Escenario de RF-S06 caso 4: Ana compra una barra de granola y un café dejando 500 de propina.
	 *
	 * @return la venta registrada en la cafetería
	 * @throws Exception si la compra falla
	 */
	private VentaCafeteria compraConPropina500() throws Exception {
		// Se prepara la cafetería.
		cafeteria();
		// Compra de 1 granola + 1 café; propina 500 (penúltimo argumento) y sin puntos.
		cafeteriaSocio.comprar("Cafeteria", new String[] { "Barra de granola", "Café" }, new int[] { 1, 1 }, null, 500, 0);
		// Es la primera venta de la cafetería.
		return club.central.getCafeteria().getVentas().get(0);
	}

	/**
	 * Crea una instalación y un socio que tiene una reserva en ella justo en la hora actual ("reserva en curso").
	 * Sirve para probar la regla de no llevar bebidas calientes a pádel o a mesas techadas.
	 *
	 * @param username socio a crear
	 * @param tipo tipo de instalación ("padel", "mesa"...)
	 * @param techada si la instalación está bajo techo
	 * @return el controlador del socio ya conectado
	 * @throws Exception si alguna operación falla
	 */
	private ControladorSocio socioConReservaEnCurso(String username, String tipo, boolean techada) throws Exception {
		// Se agrega la instalación con el tipo y techo indicados.
		club.adm.agregarInstalacion(tipo, 4, techada);
		// La instalación recién agregada es la última de la lista.
		List<Instalacion> lista = club.central.getInstalaciones().getInstalaciones();
		Instalacion instalacion = lista.get(lista.size() - 1);
		// Se registra el socio.
		club.socio(username, "30");
		// LocalDateTime.now() da la fecha y hora actuales del computador.
		LocalDateTime ahora = LocalDateTime.now();
		// Se agrega la reserva directamente a la central (sin pasar por el controlador) para la fecha de hoy
		// (toLocalDate) y la hora actual (getHour): así la reserva está "en curso" mientras corre la prueba.
		club.central.getReservas().agregarReserva(new Reserva("R-" + username, instalacion, ahora.toLocalDate(), new int[] { ahora.getHour() }, username));
		// El socio inicia sesión.
		return club.login(username);
	}

	/**
	 * Registra un usuario de cada tipo (además del administrador): entrenador, fisioterapeuta, socio,
	 * estudiante no socio y persona externa. Escenario de RF-T.
	 *
	 * @throws Exception si algún registro falla
	 */
	private void seisUsuarios() throws Exception {
		// Empleados: el tercer argumento es su código de descuento de la tienda.
		club.usuario(new Entrenador("mario", Club.PW, "C-mario"));
		club.usuario(new Fisioterapeuta("laura", Club.PW, "C-laura"));
		// Socia.
		club.socio("ana", "20");
		// Los estudiantes no socios y las personas externas se autorregistran desde la fachada.
		club.central.registrarEstudianteNoSocio("Esteban", "esteban", Club.PW);
		club.central.registrarPersonaExterna("Marta", "marta", Club.PW);
	}

	/**
	 * Grupo de pruebas de RF-S01: el socio reserva instalaciones (canchas) para un partido de práctica.
	 * <p>
	 * {@code @Nested} hace que JUnit ejecute las pruebas de esta clase interna; al no ser {@code static},
	 * puede usar los atributos y métodos auxiliares de la clase externa. El {@code @BeforeEach} externo también se aplica.
	 */
	@Nested
	@DisplayName("RF-S01 Reservar instalaciones")
	class RfS01 {
		/**
		 * Caso feliz: la reserva queda con la fecha, la hora y la cancha pedidas, y genera un partido de
		 * práctica de dobles (2 jugadores por equipo) ligado a esa misma reserva.
		 *
		 * @throws Exception si algo falla, lo que hace fallar la prueba
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 2: Se crea la Reserva (2026-10-17, hora=[10]) y un PartidoPracticaRaqueta con 2 jugadores por equipo")
		void rfS01_caso2_reservaYPartido() throws Exception {
			// Arrange + Act: Ana reserva la cancha INS-1 para dobles el sábado a las 10.
			anaReservaDobles();
			// Es la única reserva del sistema.
			Reserva reserva = club.central.getReservas().getReservas().get(0);
			// Assert: la fecha y las horas son las pedidas.
			assertEquals(SABADO, reserva.getFecha());
			assertArrayEquals(new int[] { 10 }, reserva.getHoras());
			// La instalación reservada es la cancha pedida.
			assertEquals("INS-1", reserva.getInstalacion().getInstalacionId());
			// Se creó un partido de práctica.
			PartidoPractica partido = practicas().get(0);
			// El reservador puede guardarse como username o como id del jugador; ambos identifican a Ana.
			// El tercer argumento de assertTrue es el mensaje que se muestra si la prueba falla.
			assertTrue(List.of("ana", dobles[0]).contains(partido.getReservador()), "reservadoPor identifica a Ana");
			// El partido apunta exactamente al mismo objeto Reserva (asociación entre clases).
			assertSame(reserva, partido.getReserva());
			// Dobles: 2 jugadores por equipo.
			assertEquals(2, partido.getEquipo1().length);
			assertEquals(2, partido.getEquipo2().length);
			// Todos los participantes son jugadores individuales (de raqueta).
			for (String id : dobles) {
				assertInstanceOf(JugadorIndividual.class, club.jugador(id));
			}
		}

		/**
		 * Si la instalación no tenía horario para la fecha reservada, el sistema crea uno nuevo para esa fecha.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 3: Si la instalación no tenía Horario para esa fecha, se crea uno nuevo")
		void rfS01_caso3_horarioNuevo() throws Exception {
			// Arrange: cancha y jugadoras, sin reservas todavía.
			prepararDobles();
			Instalacion cancha = club.central.getInstalaciones().getInstalacion("INS-1");
			// El horario es un mapa fecha -> ocupación; containsKey dice si ya existe una entrada para esa fecha.
			assertFalse(cancha.getHorario().containsKey(SABADO));
			// Act: Ana reserva.
			ana.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "dobles", new String[] { dobles[0], dobles[1] },
					new String[] { dobles[2], dobles[3] });
			// Assert: ahora sí hay horario para el sábado.
			assertTrue(cancha.getHorario().containsKey(SABADO));
		}

		/**
		 * Una cancha ya reservada en un bloque no puede reservarse otra vez en el mismo bloque.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 4: Otro socio no puede reservar la misma cancha en el mismo bloque")
		void rfS01_caso4_mismoBloque() throws Exception {
			// Arrange: Ana ya reservó INS-1 a las 10.
			anaReservaDobles();
			// Bea inicia sesión.
			ControladorSocio bea = club.login("bea");
			// Act + Assert: la lambda () -> ... contiene la acción; assertThrows la ejecuta y exige que lance
			// InstalacionNoDisponibleException porque la cancha ya está ocupada a las 10.
			assertThrows(InstalacionNoDisponibleException.class, () -> bea.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "dobles",
					new String[] { dobles[0], dobles[1] }, new String[] { dobles[2], dobles[3] }));
		}

		/**
		 * Dobles exige 4 jugadores: con 3 (2 contra 1) la reserva se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 5: Se rechaza reservar con 3 jugadores")
		void rfS01_caso5_tresJugadores() throws Exception {
			// Arrange: escenario de dobles (se usa otra hora, las 11, para que el rechazo no sea por ocupación).
			anaReservaDobles();
			// Act + Assert: el equipo 2 tiene un solo jugador, así que el número de jugadores no es válido.
			assertThrows(CapacidadInstalacionException.class, () -> ana.reservarInstalacion("INS-1", SABADO, new int[] { 11 }, "dobles",
					new String[] { dobles[0], dobles[1] }, new String[] { dobles[2] }));
		}

		/**
		 * Sencillos admite 1 jugador por lado: con 4 jugadores la reserva se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 5: Se rechaza reservar en sencillos con 4 jugadores")
		void rfS01_caso5_sencillosConCuatro() throws Exception {
			// Arrange: escenario de dobles.
			anaReservaDobles();
			// Act + Assert: modalidad "sencillos" con 2 contra 2 no cuadra con la modalidad.
			assertThrows(CapacidadInstalacionException.class, () -> ana.reservarInstalacion("INS-1", SABADO, new int[] { 11 }, "sencillos",
					new String[] { dobles[0], dobles[1] }, new String[] { dobles[2], dobles[3] }));
		}

		/**
		 * El administrador limita a 2 las canchas de pádel usadas a la vez: la tercera a la misma hora se rechaza,
		 * pero a otra hora se acepta. Al final hay 3 reservas (dos a las 10 y una a las 11).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 6: Con maxSimultaneas(padel)=2 y 3 canchas, la tercera a las 10:00 se rechaza y a las 11:00 se acepta")
		void rfS01_caso6_maximoSimultaneas() throws Exception {
			// Arrange: 3 canchas de pádel techadas (INS-1, INS-2, INS-3).
			for (int i = 0; i < 3; i++) {
				club.adm.agregarInstalacion("padel", 4, true);
			}
			// Máximo 2 canchas de pádel ocupadas en el mismo bloque.
			club.adm.setMaximoInstalacionesSimultaneas("padel", 2);
			// Dos parejas de pádel de nivel Avanzado.
			String[] e1 = { jugador("ana", "padel", "Avanzado", 1100), jugador("bea", "padel", "Avanzado", 1100) };
			String[] e2 = { jugador("carla", "padel", "Avanzado", 1100), jugador("dora", "padel", "Avanzado", 1100) };
			ControladorSocio socio = club.login("ana");
			// Act: dos reservas a las 10 (llegan al máximo).
			socio.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "dobles", e1, e2);
			socio.reservarInstalacion("INS-2", SABADO, new int[] { 10 }, "dobles", e1, e2);
			// Assert: la tercera a las 10 supera el máximo de simultáneas.
			assertThrows(MaximoSimultaneasException.class, () -> socio.reservarInstalacion("INS-3", SABADO, new int[] { 10 }, "dobles", e1, e2));
			// A las 11 no hay otras canchas de pádel ocupadas, así que se acepta.
			socio.reservarInstalacion("INS-3", SABADO, new int[] { 11 }, "dobles", e1, e2);
			// 2 + 1 = 3 reservas guardadas (la rechazada no se guardó).
			assertEquals(3, club.central.getReservas().getReservas().size());
		}

		/**
		 * El administrador no tiene la opción de reservar: su controlador no es un {@link ControladorSocio}.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S01 / HU-SOC-01 – caso 7: El Administrador no puede reservar")
		void rfS01_caso7_administrador() throws Exception {
			// Arrange + Act: inicia sesión el administrador.
			ControladorRol admin = club.login("admin");
			// Assert: instanceof comprueba el tipo real del objeto; si no es ControladorSocio, no tiene reservarInstalacion.
			assertFalse(admin instanceof ControladorSocio);
		}
	}

	/** Grupo de pruebas de RF-S02: programar partidos de práctica respetando la compatibilidad de niveles. */
	@Nested
	@DisplayName("RF-S02 Programar partidos de práctica")
	class RfS02 {
		/**
		 * Intermedio contra Avanzado son niveles adyacentes, así que el partido se acepta (queda 1 práctica).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S02 / HU-SOC-02 – caso 1: Intermedio contra Avanzado (niveles adyacentes) se acepta")
		void rfS02_caso1_adyacentes() throws Exception {
			// Arrange: cancha y dos jugadores de niveles vecinos.
			club.adm.agregarInstalacion("tenis", 4, false);
			String propio = jugador("ana", "tenis", "Intermedio", 1000);
			String rival = jugador("beto", "tenis", "Avanzado", 1000);
			// Act: Ana reserva sencillos a las 9 (el cast convierte el controlador genérico a ControladorSocio).
			((ControladorSocio) club.login("ana")).reservarInstalacion("INS-1", SABADO, new int[] { 9 }, "sencillos", new String[] { propio },
					new String[] { rival });
			// Assert: se creó exactamente un partido de práctica.
			assertEquals(1, practicas().size());
		}

		/**
		 * Avanzado contra Principiante se salta un nivel, así que se rechaza y no se crea ningún partido.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S02 / HU-SOC-02 – caso 2: Avanzado contra Principiante (no adyacentes) se rechaza")
		void rfS02_caso2_noAdyacentes() throws Exception {
			// Arrange: cancha de pádel y dos parejas con niveles no adyacentes.
			club.adm.agregarInstalacion("padel", 4, true);
			String[] propio = { jugador("ana", "padel", "Avanzado", 1000), jugador("bea", "padel", "Avanzado", 1000) };
			String[] rival = { jugador("caro", "padel", "Principiante", 1000), jugador("dani", "padel", "Principiante", 1000) };
			ControladorSocio socio = club.login("ana");
			// Act + Assert: la reserva lanza NivelIncompatibleException.
			assertThrows(NivelIncompatibleException.class,
					() -> socio.reservarInstalacion("INS-1", SABADO, new int[] { 9 }, "dobles", propio, rival));
			// La operación es atómica: al fallar no queda ningún partido a medias.
			assertTrue(practicas().isEmpty());
		}

		/**
		 * Excepción a la regla de niveles: si el rival es entrenador, se permite aunque los niveles no sean adyacentes.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S02 / HU-SOC-02 – caso 3: Con un rival que es entrenador (esEntrenador=true) se acepta por la excepción")
		void rfS02_caso3_entrenador() throws Exception {
			// Arrange: Ana es Avanzado.
			club.adm.agregarInstalacion("tenis", 4, false);
			String propio = jugador("ana", "tenis", "Avanzado", 1000);
			// Se registra un entrenador y se le crea un jugador de tenis Principiante.
			club.usuario(new Entrenador("coach", Club.PW, "C-coach"));
			String rival = club.individual("coach", "tenis", "Principiante", 1000);
			// El sistema marca al jugador como entrenador porque su usuario es un Entrenador.
			assertTrue(club.jugador(rival).getEsEntrenador());
			// Act: Avanzado contra Principiante, pero el rival es entrenador.
			((ControladorSocio) club.login("ana")).reservarInstalacion("INS-1", SABADO, new int[] { 9 }, "sencillos", new String[] { propio },
					new String[] { rival });
			// Assert: el partido se creó.
			assertEquals(1, practicas().size());
		}

		/**
		 * El partido aceptado tiene una reserva en INS-1 que es la única que ocupa ese bloque; reservar de nuevo
		 * el mismo bloque se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S02 / HU-SOC-02 – caso 4: El partido aceptado tiene una Reserva con instalación asignada que no se cruza con otra")
		void rfS02_caso4_reserva() throws Exception {
			// Arrange: cancha y dos jugadores compatibles.
			club.adm.agregarInstalacion("tenis", 4, false);
			String propio = jugador("ana", "tenis", "Intermedio", 1000);
			String rival = jugador("beto", "tenis", "Avanzado", 1000);
			ControladorSocio socio = club.login("ana");
			// Act: reserva a las 9.
			socio.reservarInstalacion("INS-1", SABADO, new int[] { 9 }, "sencillos", new String[] { propio }, new String[] { rival });
			// La reserva del partido creado.
			Reserva reserva = practicas().get(0).getReserva();
			// Assert: tiene la instalación asignada.
			assertEquals("INS-1", reserva.getInstalacion().getInstalacionId());
			// Se cuentan las reservas de esa instalación que se cruzan con sábado 9:00: filter con == (mismo objeto
			// instalación) y cruzaCon (choque de fecha y horas); count() cuenta cuántas pasan el filtro (devuelve long,
			// por eso el esperado 1 se compara como número). Debe ser solo la propia.
			assertEquals(1, club.central.getReservas().getReservas().stream()
					.filter(r -> r.getInstalacion() == reserva.getInstalacion() && r.cruzaCon(SABADO, new int[] { 9 })).count());
			// Reservar otra vez el mismo bloque se rechaza: no puede haber dos reservas cruzadas.
			assertThrows(InstalacionNoDisponibleException.class,
					() -> socio.reservarInstalacion("INS-1", SABADO, new int[] { 9 }, "sencillos", new String[] { propio }, new String[] { rival }));
		}
	}

	/** Grupo de pruebas de RF-S03: el socio compra artículos deportivos en la tienda (IVA 19 % y puntos del 2 %). */
	@Nested
	@DisplayName("RF-S03 Comprar artículos deportivos")
	class RfS03 {
		/**
		 * 2 pelotas de 20000 = 40000; IVA 19 % = 7600; total 47600. El inventario baja de 6 a 4 y la venta
		 * guarda a la socia como compradora.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S03 / HU-SOC-03 – caso 2: Total 47600, disponibilidad 4 y la VentaTienda queda con el socio como comprador")
		void rfS03_caso2_compra() throws Exception {
			// Arrange + Act: la compra de 2 pelotas.
			Socio socio = socioCompraPelotas();
			// La venta registrada en la tienda.
			VentaTienda venta = club.central.getTienda().getVentas().get(0);
			// Assert: 40000 + 19 % de IVA = 47600.
			assertEquals(47600, venta.calcularTotal());
			// 6 unidades - 2 vendidas = 4.
			assertEquals(4, club.central.getTienda().getArticulo("Pelotas Tenis").getDisponibilidad());
			// El comprador es el mismo objeto Socio registrado.
			assertSame(socio, venta.getComprador());
		}

		/**
		 * Los puntos de fidelidad son el 2 % de la base sin IVA: 40000 × 0,02 = 800.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S03 / HU-SOC-03 – caso 3: Se generan 800 puntos de fidelidad")
		void rfS03_caso3_puntos() throws Exception {
			// Los puntos son float: el tercer argumento (0.01) es la tolerancia permitida al comparar decimales.
			assertEquals(800, socioCompraPelotas().getPuntosFidelidad(), 0.01);
		}

		/**
		 * Pedir 7 unidades cuando quedan 4 se rechaza y el inventario no cambia.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S03 / HU-SOC-03 – caso 4: Se rechaza comprar 7 unidades cuando hay 4, sin modificar el inventario")
		void rfS03_caso4_insuficiente() throws Exception {
			// Arrange: tras la primera compra quedan 4 pelotas.
			socioCompraPelotas();
			ControladorSocio socio = club.login("ana");
			// Act + Assert: 7 > 4, se lanza InventarioInsuficienteException.
			assertThrows(InventarioInsuficienteException.class,
					() -> socio.comprar("Tienda", new String[] { "Pelotas Tenis" }, new int[] { 7 }, null, 0, 0));
			// El inventario sigue en 4: la compra fallida no descontó nada.
			assertEquals(4, club.central.getTienda().getArticulo("Pelotas Tenis").getDisponibilidad());
		}
	}

	/** Grupo de pruebas de RF-S04: redimir puntos de fidelidad (se descuentan antes de calcular el IVA). */
	@Nested
	@DisplayName("RF-S04 Redimir puntos de fidelidad")
	class RfS04 {
		/**
		 * Gorra de 30000 menos 300 puntos = 29700; IVA 19 % de 29700 = 5643; total 29700 + 5643 = 35343.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S04 / HU-SOC-05 – caso 3: puntosRedimidos=300 antes del IVA: valor 29700, IVA 5643, total 35343")
		void rfS04_caso3_venta() throws Exception {
			// Arrange + Act: la compra con 300 puntos.
			socioRedime();
			VentaTienda venta = club.central.getTienda().getVentas().get(0);
			// Assert: se guardaron los puntos redimidos.
			assertEquals(300, venta.getPuntosRedimidos());
			// Base gravable: subtotal - puntos.
			assertEquals(29700, venta.calcularSubtotal() - venta.getPuntosRedimidos());
			// El IVA se calcula sobre la base ya descontada.
			assertEquals(5643, venta.getIva());
			// Total final.
			assertEquals(35343, venta.calcularTotal());
		}

		/**
		 * Los puntos nuevos son el 2 % de la base descontada: 29700 × 0,02 = 594.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S04 / HU-SOC-05 – caso 4: La compra genera 594 puntos nuevos")
		void rfS04_caso4_puntosGenerados() throws Exception {
			// Arrange + Act.
			socioRedime();
			// Assert con tolerancia de 0.01 porque el cálculo es en float.
			assertEquals(594, club.central.getTienda().getVentas().get(0).calcularPuntosGenerados(), 0.01);
		}

		/**
		 * Saldo final: 500 iniciales − 300 redimidos + 594 ganados = 794.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S04 / HU-SOC-05 – caso 5: El saldo final es 794 puntos")
		void rfS04_caso5_saldo() throws Exception {
			// Se consulta el saldo desde el controlador, como lo vería el socio.
			assertEquals(794, socioRedime().consultarPuntosFidelidad(), 0.01);
		}

		/**
		 * No se pueden redimir más puntos de los que se tienen (1000 &gt; 794) y el saldo no cambia.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S04 / HU-SOC-05 – caso 6: Se rechaza redimir 1000 puntos teniendo 794")
		void rfS04_caso6_insuficientes() throws Exception {
			// Arrange: Ana queda con 794 puntos.
			ControladorSocio socio = socioRedime();
			// Act + Assert: intentar redimir 1000 lanza PuntosInsuficientesException.
			assertThrows(PuntosInsuficientesException.class, () -> socio.comprar("Tienda", new String[] { "Gorra" }, new int[] { 1 }, null, 0, 1000));
			// El saldo sigue intacto.
			assertEquals(794, socio.consultarPuntosFidelidad(), 0.01);
		}
	}

	/** Grupo de pruebas de RF-S05: registrar estadísticas de un partido de raqueta y actualizar el ranking ELO. */
	@Nested
	@DisplayName("RF-S05 Registrar estadísticas y actualizar ranking de partidos de raqueta")
	class RfS05 {
		/**
		 * Las 2 estadísticas quedan guardadas en el partido y también se suman a la estadística acumulada de
		 * cada jugadora (como era su primer partido, el acumulado es igual a lo registrado).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S05 / HU-SOC-02 – caso 3: Las 2 estadísticas quedan en el partido y se suman a la estadística acumulada de cada jugadora")
		void rfS05_caso3_estadisticas() throws Exception {
			// Arrange + Act: partido registrado.
			partidoAnaSofia();
			// Assert: una estadística por jugadora.
			assertEquals(2, partidoTenis.getEstadisticas().size());
			// La estadística acumulada se declara con la superclase; el cast la baja a EstadisticaTenisPadel.
			EstadisticaTenisPadel ana = (EstadisticaTenisPadel) club.jugador(anaTenis).getEstadisticaAcumulada();
			EstadisticaTenisPadel sofia = (EstadisticaTenisPadel) club.jugador(sofiaTenis).getEstadisticaAcumulada();
			// Se comparan los 4 valores a la vez metiéndolos en listas (List.of): sets, games, aces y errores.
			assertEquals(List.of(2, 12, 3, 5), List.of(ana.getSetGanados(), ana.getGamesGanados(), ana.getAces(), ana.getErroresNoForzados()));
			assertEquals(List.of(0, 7, 1, 9),
					List.of(sofia.getSetGanados(), sofia.getGamesGanados(), sofia.getAces(), sofia.getErroresNoForzados()));
		}

		/**
		 * ELO: con 1000 contra 1000 la probabilidad esperada es 0,5; con K = 32 la ganadora suma 32 × 0,5 = 16
		 * (1016) y la perdedora resta 16 (984). El ELO de pádel de Ana (otra disciplina) sigue en 1100.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S05 / HU-SOC-02 – caso 4: ELO de tenis: Ana 1016 y Sofía 984; el ELO de pádel de Ana sigue en 1100")
		void rfS05_caso4_elo() throws Exception {
			// Arrange + Act.
			partidoAnaSofia();
			// Assert: getElo es de JugadorIndividual, por eso el cast; 0.001 es la tolerancia de decimales.
			assertEquals(1016, ((JugadorIndividual) club.jugador(anaTenis)).getElo(), 0.001);
			assertEquals(984, ((JugadorIndividual) club.jugador(sofiaTenis)).getElo(), 0.001);
			// El ranking es por disciplina: un partido de tenis no toca el ELO de pádel.
			assertEquals(1100, ((JugadorIndividual) club.jugador(anaPadel)).getElo(), 0.001);
		}

		/**
		 * En tenis de mesa se usa {@link EstadisticaTenisMesa} y el ELO de esa disciplina cambia igual (1016 / 984).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S05 / HU-SOC-02 – caso 5: En tenis de mesa se registra EstadisticaTenisMesa y se actualiza el ELO de esa disciplina")
		void rfS05_caso5_mesa() throws Exception {
			// Arrange: mesa de tenis de mesa y dos jugadoras con ELO 1000.
			club.adm.agregarInstalacion("mesa", 4, false);
			String ana = jugador("ana", "tenis de mesa", "Intermedio", 1000);
			String sofia = jugador("sofia", "tenis de mesa", "Intermedio", 1000);
			ControladorSocio socio = club.login("ana");
			// Reserva de sencillos a las 11, que crea el partido.
			socio.reservarInstalacion("INS-1", SABADO, new int[] { 11 }, "sencillos", new String[] { ana }, new String[] { sofia });
			Partido mesa = practicas().get(0);
			// Act: EstadisticaTenisMesa(jugador, sets, puntos): Ana gana 3 sets a 1.
			socio.registrarResultadoPartidoPractica(mesa.getIdPartido(), List.of(new EstadisticaTenisMesa(ana, 3, 44), new EstadisticaTenisMesa(sofia, 1, 40)));
			// Assert: 2 estadísticas y el mismo cambio de ELO que en tenis.
			assertEquals(2, mesa.getEstadisticas().size());
			assertEquals(1016, ((JugadorIndividual) club.jugador(ana)).getElo(), 0.001);
			assertEquals(984, ((JugadorIndividual) club.jugador(sofia)).getElo(), 0.001);
		}
	}

	/** Grupo de pruebas de RF-S06: comprar en la cafetería (impuesto al consumo 8 %, propina y bebidas calientes). */
	@Nested
	@DisplayName("RF-S06 Comprar en la cafetería")
	class RfS06 {
		/**
		 * Antes de confirmar la compra el socio ve los alérgenos del snack, unidos con ", ".
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 2: Antes de confirmar se muestran los alérgenos \"maní, gluten\"")
		void rfS06_caso2_alergenos() throws Exception {
			// Arrange: cafetería preparada.
			cafeteria();
			// String.join une los elementos del arreglo con el separador dado.
			assertEquals("maní, gluten", String.join(", ", cafeteriaSocio.consultarAlergenos(new String[] { "Barra de granola" })));
		}

		/**
		 * Cotización: subtotal 6000 + 5000 = 11000; impuesto al consumo 8 % = 880; propina sugerida 10 % = 1100;
		 * total 11000 + 880 + 1100 = 12980.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 3: Subtotal 11000, impuesto al consumo 880, propina sugerida 1100 y total 12980")
		void rfS06_caso3_cotizacion() throws Exception {
			// Arrange.
			cafeteria();
			// Act + Assert: la cotización devuelve un texto con el desglose; se compara el texto completo.
			assertEquals("Subtotal: 11000 | Impuesto al consumo: 880 | Propina sugerida: 1100 | Total: 12980",
					cafeteriaSocio.cotizarCompraCafeteria(new String[] { "Barra de granola", "Café" }, new int[] { 1, 1 }));
		}

		/**
		 * Si el socio deja 500 de propina en vez de la sugerida: 11000 + 880 + 500 = 12380.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 4: Con propina 500 el total queda en 12380")
		void rfS06_caso4_total() throws Exception {
			// Arrange + Act + Assert en una línea: la compra y su total.
			assertEquals(12380, compraConPropina500().calcularTotal());
		}

		/**
		 * La venta guarda la propina (500), el impuesto al consumo (880, en el campo del IVA) y la socia compradora.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 4: La VentaCafeteria queda en ventas con propina=500, impuestoConsumo=880 y el socio como comprador")
		void rfS06_caso4_venta() throws Exception {
			// Arrange + Act.
			VentaCafeteria venta = compraConPropina500();
			// Assert.
			assertEquals(500, venta.getPropina());
			// En la cafetería getIva devuelve el impuesto al consumo (8 % de 11000).
			assertEquals(880, venta.getIva());
			assertSame(socioCafeteria, venta.getComprador());
		}

		/**
		 * Cada artículo comprado baja de 10 a 9 unidades.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 4: La disponibilidad de cada artículo baja en 1")
		void rfS06_caso4_disponibilidad() throws Exception {
			// Arrange + Act.
			compraConPropina500();
			// Assert: 10 - 1 = 9 para cada artículo.
			assertEquals(9, club.central.getCafeteria().getArticulo("Barra de granola").getDisponibilidad());
			assertEquals(9, club.central.getCafeteria().getArticulo("Café").getDisponibilidad());
		}

		/**
		 * El café comprado queda registrado como bebida sin consumir del socio (sirve para la regla de bebidas calientes).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 4: El café queda en las bebidasSinConsumir del socio")
		void rfS06_caso4_bebidaSinConsumir() throws Exception {
			// Arrange + Act.
			compraConPropina500();
			// Bebida::getNombre es una referencia a método (equivale a b -> b.getNombre()); map convierte cada bebida
			// en su nombre y toList arma la lista. Solo el café es bebida; la granola es un snack.
			assertEquals(List.of("Café"), socioCafeteria.getBebidasSinConsumir().stream().map(Bebida::getNombre).toList());
		}

		/**
		 * Puntos de fidelidad: 2 % del subtotal sin impuesto ni propina, 11000 × 0,02 = 220.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 4: El socio gana 220 puntos de fidelidad")
		void rfS06_caso4_puntos() throws Exception {
			// Arrange + Act.
			compraConPropina500();
			// Assert con tolerancia por ser float.
			assertEquals(220, socioCafeteria.getPuntosFidelidad(), 0.01);
		}

		/**
		 * Con una reserva en curso en pádel no se puede comprar una bebida caliente, pero sí una fría.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 5: Con una reserva en curso en pádel, el café se rechaza y la limonada se acepta")
		void rfS06_caso5_padel() throws Exception {
			// Arrange: cafetería y socio con reserva en una cancha de pádel ahora mismo.
			cafeteria();
			ControladorSocio socio = socioConReservaEnCurso("pablo", "padel", true);
			// Act + Assert: el café (caliente) lanza BebidaCalienteException.
			assertThrows(BebidaCalienteException.class, () -> socio.comprar("Cafeteria", new String[] { "Café" }, new int[] { 1 }, null, 0, 0));
			// La limonada (fría) se acepta: si lanzara una excepción, la prueba fallaría.
			socio.comprar("Cafeteria", new String[] { "Limonada" }, new int[] { 1 }, null, 0, 0);
		}

		/**
		 * Misma regla con una mesa de tenis de mesa techada.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 5: Con una reserva en curso en una mesa techada, el café se rechaza y la limonada se acepta")
		void rfS06_caso5_mesaTechada() throws Exception {
			// Arrange: reserva en curso en una mesa techada (true).
			cafeteria();
			ControladorSocio socio = socioConReservaEnCurso("marcos", "mesa", true);
			// Act + Assert: café rechazado, limonada aceptada.
			assertThrows(BebidaCalienteException.class, () -> socio.comprar("Cafeteria", new String[] { "Café" }, new int[] { 1 }, null, 0, 0));
			socio.comprar("Cafeteria", new String[] { "Limonada" }, new int[] { 1 }, null, 0, 0);
		}

		/**
		 * En una mesa NO techada la restricción no aplica: el café se vende y queda 1 venta.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 5: Con una reserva en curso en una mesa no techada, el café se acepta")
		void rfS06_caso5_mesaNoTechada() throws Exception {
			// Arrange: reserva en curso en una mesa al aire libre (false).
			cafeteria();
			ControladorSocio socio = socioConReservaEnCurso("nora", "mesa", false);
			// Act: compra el café.
			socio.comprar("Cafeteria", new String[] { "Café" }, new int[] { 1 }, null, 0, 0);
			// Assert: la venta quedó registrada.
			assertEquals(1, club.central.getCafeteria().getVentas().size());
		}

		/**
		 * Regla inversa: con un café sin consumir el socio no puede reservar una cancha de pádel.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 6: Con el café sin consumir, el socio no puede usar una cancha de pádel")
		void rfS06_caso6_padel() throws Exception {
			// Arrange: Ana compró un café (queda sin consumir).
			compraConPropina500();
			// Cancha de pádel y dos parejas; Ana ya existe, por eso se usa club.individual para ella.
			club.adm.agregarInstalacion("padel", 4, true);
			String[] e1 = { club.individual("ana", "padel", "Avanzado", 1000), jugador("bea", "padel", "Avanzado", 1000) };
			String[] e2 = { jugador("carla", "padel", "Avanzado", 1000), jugador("dora", "padel", "Avanzado", 1000) };
			// Act + Assert: la reserva se rechaza por la bebida caliente.
			assertThrows(BebidaCalienteException.class, () -> cafeteriaSocio.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "dobles", e1, e2));
		}

		/**
		 * Con el café sin consumir tampoco se puede reservar una mesa techada.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 6: Con el café sin consumir, el socio no puede usar una mesa de tenis de mesa techada")
		void rfS06_caso6_mesaTechada() throws Exception {
			// Arrange: café sin consumir y una mesa techada.
			compraConPropina500();
			club.adm.agregarInstalacion("mesa", 4, true);
			String ana = club.individual("ana", "tenis de mesa", "Avanzado", 1000);
			String bea = jugador("bea", "tenis de mesa", "Avanzado", 1000);
			// Act + Assert: rechazo por BebidaCalienteException.
			assertThrows(BebidaCalienteException.class,
					() -> cafeteriaSocio.reservarInstalacion("INS-1", SABADO, new int[] { 10 }, "sencillos", new String[] { ana }, new String[] { bea }));
		}

		/**
		 * Una propina negativa no tiene sentido y se rechaza con {@link ValorInvalidoException}.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-S06 / HU-SOC-04 – caso 7: Se rechaza una propina negativa")
		void rfS06_caso7_propinaNegativa() throws Exception {
			// Arrange.
			cafeteria();
			// Act + Assert: propina -500.
			assertThrows(ValorInvalidoException.class,
					() -> cafeteriaSocio.comprar("Cafeteria", new String[] { "Limonada" }, new int[] { 1 }, null, -500, 0));
		}
	}

	/** Grupo de pruebas de RF-T: inicio de sesión de todos los tipos de usuario (requisito transversal). */
	@Nested
	@DisplayName("RF-T")
	class RfT {
		/**
		 * Cada tipo de usuario recibe su propio controlador (polimorfismo): el sistema crea la subclase de
		 * {@link ControladorRol} que corresponde al tipo, y con ella solo las opciones de ese rol.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-T / HU-USR-01 – caso 2: Cada usuario inicia sesión y el sistema lo identifica con su tipo y solo sus opciones")
		void rfT_caso2_cadaTipo() throws Exception {
			// Arrange: un usuario de cada tipo.
			seisUsuarios();
			// Administrador -> ControladorAdministrador.
			assertInstanceOf(ControladorAdministrador.class, club.login("admin"));
			assertEquals("Administrador", club.central.getUsuarioActual().getTipo());
			// Entrenador -> ControladorEntrenador.
			ControladorRol entrenador = club.login("mario");
			assertInstanceOf(ControladorEntrenador.class, entrenador);
			assertEquals("Entrenador", club.central.getUsuarioActual().getTipo());
			// Fisioterapeuta -> ControladorEmpleado, pero no el de entrenador.
			ControladorRol fisio = club.login("laura");
			assertInstanceOf(ControladorEmpleado.class, fisio);
			assertFalse(fisio instanceof ControladorEntrenador);
			assertEquals("Fisioterapeuta", fisio.getRol());
			// Socio -> ControladorSocio, sin las opciones del administrador.
			ControladorRol socio = club.login("ana");
			assertInstanceOf(ControladorSocio.class, socio);
			assertFalse(socio instanceof ControladorAdministrador, "El socio no ve \"Crear Equipos\"");
			// Estudiante no socio -> exactamente ControladorParticipante (getClass compara la clase exacta, no subclases).
			assertEquals(ControladorParticipante.class, club.login("esteban").getClass());
			assertInstanceOf(EstudianteNoSocio.class, club.central.getUsuarioActual());
			// Persona externa -> también ControladorParticipante.
			assertEquals(ControladorParticipante.class, club.login("marta").getClass());
			assertInstanceOf(PersonaExterna.class, club.central.getUsuarioActual());
		}

		/**
		 * Una contraseña incorrecta se rechaza con {@link CredencialesInvalidasException}.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-T / HU-USR-01 – caso 3: Se rechaza una contraseña incorrecta")
		void rfT_caso3_passwordIncorrecto() throws Exception {
			// Arrange.
			seisUsuarios();
			// Act + Assert: "otra" no es la contraseña de ana.
			assertThrows(CredencialesInvalidasException.class, () -> club.central.iniciarSesion("ana", "otra"));
		}

		/**
		 * Un username que no existe se rechaza con la misma excepción (no se revela si el usuario existe).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-T / HU-USR-01 – caso 3: Se rechaza un login que no existe")
		void rfT_caso3_loginInexistente() throws Exception {
			// Arrange.
			seisUsuarios();
			// Act + Assert: "nadie" no está registrado.
			assertThrows(CredencialesInvalidasException.class, () -> club.central.iniciarSesion("nadie", Club.PW));
		}
	}
}

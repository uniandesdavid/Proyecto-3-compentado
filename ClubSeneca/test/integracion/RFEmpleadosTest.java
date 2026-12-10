// Paquete de las pruebas de integración: prueban el sistema completo (controladores + modelo) a través de casos de uso.
package integracion;

// "import static" permite usar las aserciones de JUnit sin escribir "Assertions." delante.
// assertArrayEquals compara dos arreglos posición por posición.
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
// assertEquals falla si el valor esperado (primero) y el real (segundo) son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertFalse falla si la condición es verdadera.
import static org.junit.jupiter.api.Assertions.assertFalse;
// assertNotNull falla si el valor es null.
import static org.junit.jupiter.api.Assertions.assertNotNull;
// assertSame falla si las dos referencias no son exactamente el mismo objeto (==).
import static org.junit.jupiter.api.Assertions.assertSame;
// assertThrows ejecuta una lambda y falla si NO lanza la excepción indicada.
import static org.junit.jupiter.api.Assertions.assertThrows;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Method representa un método de una clase obtenido por reflexión (inspeccionar clases en tiempo de ejecución).
import java.lang.reflect.Method;
// Path representa la carpeta temporal de la prueba.
import java.nio.file.Path;
// LocalDate representa una fecha sin hora.
import java.time.LocalDate;
// Arrays tiene utilidades para arreglos: asList (verlo como lista) y stream (recorrerlo con streams).
import java.util.Arrays;
// List es la interfaz de listas.
import java.util.List;

// @BeforeEach: método que JUnit ejecuta antes de cada prueba.
import org.junit.jupiter.api.BeforeEach;
// @DisplayName: nombre legible de la prueba en el reporte.
import org.junit.jupiter.api.DisplayName;
// @Nested: agrupa pruebas en clases internas (un grupo por requisito).
import org.junit.jupiter.api.Nested;
// @Test: marca un caso de prueba.
import org.junit.jupiter.api.Test;
// @TempDir: carpeta temporal nueva por prueba.
import org.junit.jupiter.api.io.TempDir;

// Controladores de los empleados (entrenador y fisioterapeuta) y del socio.
import controladores.ControladorEmpleado;
import controladores.ControladorEntrenador;
import controladores.ControladorRol;
import controladores.ControladorSocio;
// Modelo de entrenamientos: la asistencia de un jugador y la sesión de entrenamiento.
import entrenamientos.AsistenciaJugador;
import entrenamientos.SesionEntrenamiento;
import equipos.Equipo;
// Excepciones del sistema que se esperan en los casos de error.
import excepciones.AccionNoPermitidaException;
import excepciones.ClubSenecaException;
import excepciones.CodigoDescuentoInvalidoException;
import excepciones.EstadoAsistenciaInvalidoException;
import excepciones.EvaluacionInvalidaException;
import excepciones.FueraDeTurnoException;
import excepciones.InstalacionNoDisponibleException;
import excepciones.InventarioInsuficienteException;
import excepciones.JugadorNoConvocadoException;
import excepciones.PromocionNoAcumulableException;
import excepciones.SesionIncompletaException;
import excepciones.ValorInvalidoException;
// Bono de descuento que se gana en un torneo.
import premios.BonoDescuento;
// Artículos y ventas de la tienda y la cafetería.
import tiendas.Articulo;
import tiendas.ArticuloTienda;
import tiendas.Snack;
import tiendas.VentaTienda;
// Tipos de usuario y la solicitud de cambio de turno.
import usuarios.Entrenador;
import usuarios.Fisioterapeuta;
import usuarios.Socio;
import usuarios.SolicitudCambioTurno;

/**
 * Casos de prueba de RF-E01 a RF-E05, RF-F01, RF-F02, RF-EMP-01 y RF-EMP-02 (sección 4 del análisis).
 * <p>
 * Prueba los requisitos de los empleados: el entrenador crea sesiones de entrenamiento, registra asistencia y
 * evaluaciones; entrenadores y fisioterapeutas comparten su código de descuento, compran con descuento,
 * sugieren artículos y solicitan cambios de turno. Cada {@code @Nested} agrupa los casos de un requisito y cada
 * {@code @DisplayName} copia el caso del documento de análisis.
 * <p>
 * Reglas de la tienda que explican los números esperados: IVA 19 %, descuento de empleado 15 % (con su
 * propio código) y descuento de socio con código de un empleado 8 %. El IVA se calcula sobre el valor ya descontado.
 * <p>
 * Patrón de cada prueba: Arrange (método auxiliar que arma el escenario), Act (acción del caso de uso) y Assert.
 */
class RFEmpleadosTest {

	/** Fecha fija de las pruebas (un lunes), para que los turnos y reservas sean repetibles. */
	private static final LocalDate LUNES = LocalDate.of(2026, 10, 12);

	/** Carpeta temporal nueva por prueba, inyectada por JUnit con {@code @TempDir}. */
	@TempDir
	Path dir;
	/** Club de prueba con el administrador conectado; se recrea antes de cada prueba. */
	Club club;

	/**
	 * Se ejecuta antes de cada prueba: crea un club vacío para que las pruebas no compartan datos.
	 *
	 * @throws Exception si falla la creación del club
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Club nuevo sobre la carpeta temporal de esta prueba.
		club = new Club(dir);
	}

	/**
	 * Devuelve la venta más reciente de la tienda.
	 *
	 * @return la última venta registrada
	 */
	private VentaTienda ultimaVenta() {
		// Lista de ventas de la tienda.
		List<VentaTienda> ventas = club.central.getTienda().getVentas();
		// La última posición es size() - 1 porque los índices empiezan en 0.
		return ventas.get(ventas.size() - 1);
	}

	/** Controlador del entrenador Mario en las pruebas de RF-E01 a RF-E03. */
	private ControladorEntrenador entrenador;
	/** Equipo de fútbol Sub-17 que se entrena. */
	private Equipo sub17;
	/** Ids de los jugadores de tenis de Ana y Sofía (para sesiones individuales de raqueta). */
	private String ana, sofia;

	/**
	 * Escenario base: el entrenador Mario con turno el lunes de 16 a 19, una instalación grupal techada (INS-1),
	 * una cancha de tenis (INS-2), el equipo "Fútbol Sub-17 A" y dos socias con jugador de tenis. Mario inicia sesión.
	 *
	 * @throws Exception si alguna creación falla
	 */
	private void entrenadorConTurno() throws Exception {
		// Se registra el entrenador (el tercer argumento es su código de descuento).
		club.usuario(new Entrenador("mario", Club.PW, "C-mario"));
		// El administrador le asigna el turno del lunes: true de las 16 a las 19.
		club.adm.asignarTurno("mario", LUNES, Club.horas(16, 19));
		// INS-1: sala grupal con capacidad 30, techada.
		club.adm.agregarInstalacion("grupal", 30, true);
		// INS-2: cancha de tenis.
		club.adm.agregarInstalacion("tenis", 4, false);
		// Equipo con cupo de 20 jugadores.
		sub17 = club.equipo("Fútbol Sub-17 A", "Fútbol", "Sub-17", 20);
		// Dos socias con jugador de tenis.
		club.socio("ana", "20");
		club.socio("sofia", "20");
		ana = club.individual("ana", "tenis", "Intermedio", 1000);
		sofia = club.individual("sofia", "tenis", "Intermedio", 1000);
		// Mario inicia sesión.
		entrenador = club.login("mario");
	}

	/**
	 * Mario crea una sesión de equipo el lunes a las 16 durante 90 minutos en INS-1, convocando al Sub-17.
	 *
	 * @return la sesión creada (la primera y única del sistema)
	 * @throws Exception si la creación falla
	 */
	private SesionEntrenamiento sesionEquipo() throws Exception {
		// crearSesionEntrenamiento(tipo, fecha, horaInicio, duraciónMinutos, instalación, convocados).
		entrenador.crearSesionEntrenamiento("equipo", LUNES, 16, 90, "INS-1", new String[] { sub17.getIdEquipo() });
		// Se devuelve la sesión guardada.
		return club.central.getSesionesEntrenamiento().getSesiones().get(0);
	}

	/** Ids de los jugadores de conjunto de Pedro, Luis y Carlos (en ese orden). */
	private String[] pedroLuisCarlos;
	/** Id de la sesión de equipo creada. */
	private String idSesion;

	/**
	 * Escenario de RF-E02: el escenario base más 3 socios de 16 años inscritos en el Sub-17 y una sesión de equipo.
	 *
	 * @throws Exception si alguna creación falla
	 */
	private void sesionConTresJugadores() throws Exception {
		// Escenario base.
		entrenadorConTurno();
		// Arreglo para los 3 ids.
		pedroLuisCarlos = new String[3];
		String[] nombres = { "pedro", "luis", "carlos" };
		for (int i = 0; i < 3; i++) {
			// Socio de 16 años (cabe en la categoría Sub-17).
			club.socio(nombres[i], "16");
			// Jugador en el equipo con camisetas 1, 2 y 3.
			pedroLuisCarlos[i] = club.conjunto(nombres[i], sub17, i + 1);
		}
		// Se crea la sesión y se guarda su id.
		idSesion = sesionEquipo().getIdSesion();
	}

	/**
	 * Escenario de RF-E03: Pedro asistió y Carlos faltó a la sesión.
	 *
	 * @throws Exception si algún registro falla
	 */
	private void pedroAsistioCarlosFalto() throws Exception {
		// Sesión con los 3 jugadores.
		sesionConTresJugadores();
		// Asistencias registradas por el entrenador.
		entrenador.registrarAsistencia(idSesion, pedroLuisCarlos[0], "asistió");
		entrenador.registrarAsistencia(idSesion, pedroLuisCarlos[2], "faltó");
	}

	/** Entrenador Mario con código "ENT-0042" (RF-E04). */
	private Entrenador marioE04;
	/** Socia Ana que recibe el código (RF-E04). */
	private Socio anaE04;

	/**
	 * Escenario de RF-E04: entrenador con código "ENT-0042", la socia Ana y 5 raquetas de 150000 en la tienda.
	 *
	 * @throws Exception si alguna creación falla
	 */
	private void entrenadorConCodigo() throws Exception {
		// Al registrar un empleado, su código de descuento se agrega a los códigos válidos de la tienda.
		marioE04 = club.usuario(new Entrenador("mario", Club.PW, "ENT-0042"));
		anaE04 = club.socio("ana", "20");
		// Artículo y abastecimiento.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Raqueta Tenis", 150000, "Tenis"));
		club.adm.abastecer("Tienda", "Raqueta Tenis", 5);
	}

	/**
	 * Escenario de RF-E04: además, Mario comparte su código con Ana.
	 *
	 * @throws Exception si alguna operación falla
	 */
	private void marioCompartyConAna() throws Exception {
		// Escenario anterior.
		entrenadorConCodigo();
		// Mario inicia sesión y comparte su código con el socio "ana".
		((ControladorEmpleado) club.login("mario")).compartirCodigoDescuento("ana");
	}

	/**
	 * Escenario de RF-E05: el entrenador compra un "Balón Básquet" de 90000 con su propio código (había 4).
	 *
	 * @return el controlador del entrenador
	 * @throws Exception si alguna operación falla
	 */
	private ControladorEntrenador entrenadorCompraBalon() throws Exception {
		// Entrenador con código "ENT-0042".
		club.usuario(new Entrenador("mario", Club.PW, "ENT-0042"));
		// Artículo con 4 unidades.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Balón Básquet", 90000, "Baloncesto"));
		club.adm.abastecer("Tienda", "Balón Básquet", 4);
		// Mario inicia sesión y compra 1 balón usando su código (descuento de empleado del 15 %).
		ControladorEntrenador mario = club.login("mario");
		mario.comprar("Tienda", new String[] { "Balón Básquet" }, new int[] { 1 }, "ENT-0042", 0, 0);
		// Se devuelve el controlador.
		return mario;
	}

	/**
	 * Escenario de RF-F01: la fisioterapeuta Laura compra 2 "Cuerda de fuerza" de 25000 sin código (había 10).
	 *
	 * @return el controlador de Laura
	 * @throws Exception si alguna operación falla
	 */
	private ControladorEmpleado fisioterapeutaCompraCuerdas() throws Exception {
		// Fisioterapeuta con código "FIS-0007".
		club.usuario(new Fisioterapeuta("laura", Club.PW, "FIS-0007"));
		// Artículo con 10 unidades.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Cuerda de fuerza", 25000, "Gimnasio"));
		club.adm.abastecer("Tienda", "Cuerda de fuerza", 10);
		// Laura inicia sesión y compra 2 unidades sin código (null): no hay descuento.
		ControladorEmpleado laura = club.login("laura");
		laura.comprar("Tienda", new String[] { "Cuerda de fuerza" }, new int[] { 2 }, null, 0, 0);
		// Se devuelve el controlador.
		return laura;
	}

	/** Fisioterapeuta Laura con código "FIS-0007" (RF-F02). */
	private Fisioterapeuta lauraF02;
	/** Socio Luis que recibe el código (RF-F02). */
	private Socio luisF02;

	/**
	 * Escenario de RF-F02: Laura comparte su código "FIS-0007" con el socio Luis; hay 5 tobilleras de 40000.
	 *
	 * @throws Exception si alguna operación falla
	 */
	private void lauraCompartyConLuis() throws Exception {
		// Registro de la fisioterapeuta y del socio.
		lauraF02 = club.usuario(new Fisioterapeuta("laura", Club.PW, "FIS-0007"));
		luisF02 = club.socio("luis", "25");
		// Artículo y abastecimiento.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Tobillera", 40000, "Protección"));
		club.adm.abastecer("Tienda", "Tobillera", 5);
		// Comprobación previa: el código de Laura ya es válido en la tienda. Arrays.asList permite usar contains sobre el arreglo.
		assertTrue(Arrays.asList(club.central.getTienda().getCodigosDescuento()).contains("FIS-0007"));
		// Laura inicia sesión y comparte el código con Luis.
		((ControladorEmpleado) club.login("laura")).compartirCodigoDescuento("luis");
	}

	/**
	 * Escenario de RF-EMP-01: la tienda tiene "Balón Fútbol" y el entrenador Mario sugiere una "Tobillera".
	 *
	 * @return el controlador de Mario (como empleado)
	 * @throws Exception si alguna operación falla
	 */
	private ControladorEmpleado marioSugiereTobillera() throws Exception {
		// Registro del entrenador.
		club.usuario(new Entrenador("mario", Club.PW, "C-mario"));
		// Artículo que ya está en el inventario.
		club.adm.agregarArticulo("Tienda", new ArticuloTienda("Balón Fútbol", 80000, "Fútbol"));
		// Mario inicia sesión y sugiere un artículo nuevo para la tienda.
		ControladorEmpleado mario = club.login("mario");
		mario.sugerirArticulo("Tienda", new ArticuloTienda("Tobillera", 40000, "Protección"));
		// Se devuelve el controlador.
		return mario;
	}

	/** Fisioterapeuta Laura que pide el cambio de turno (RF-EMP-02). */
	private Fisioterapeuta lauraEmp02;

	/**
	 * Escenario de RF-EMP-02: Laura tiene turno el lunes de 8 a 11 y pide cambiarlo a 12-15.
	 *
	 * @return el controlador de Laura
	 * @throws Exception si alguna operación falla
	 */
	private ControladorEmpleado lauraSolicitaCambio() throws Exception {
		// Registro de la fisioterapeuta.
		lauraEmp02 = club.usuario(new Fisioterapeuta("laura", Club.PW, "C-laura"));
		// Turno actual asignado por el administrador.
		club.adm.asignarTurno("laura", LUNES, Club.horas(8, 11));
		// Laura inicia sesión y pide el nuevo turno.
		ControladorEmpleado laura = club.login("laura");
		laura.solicitarCambioTurno(LUNES, Club.horas(12, 15));
		// Se devuelve el controlador.
		return laura;
	}

	/**
	 * Grupo de pruebas de RF-E01: el entrenador crea sesiones de entrenamiento dentro de su turno.
	 * <p>
	 * {@code @Nested} declara una clase interna de pruebas; como no es {@code static}, puede usar los atributos y
	 * métodos auxiliares de la clase externa, y el {@code @BeforeEach} externo también se ejecuta antes de cada prueba.
	 */
	@Nested
	@DisplayName("RF-E01 Crear Sesiones De Entrenamiento")
	class RfE01 {
		/**
		 * El entrenador inicia sesión con su rol y su turno del lunes es true de las 16 a las 19.
		 *
		 * @throws Exception si algo falla, lo que hace fallar la prueba
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 1: Inicia sesión un Entrenador cuyo turno del 2026-10-12 tiene h16 a h19 en true")
		void rfE01_caso1_inicioSesion() throws Exception {
			// Arrange + Act: escenario base (Mario ya inició sesión).
			entrenadorConTurno();
			// Assert: el controlador es del rol Entrenador.
			assertEquals("Entrenador", entrenador.getRol());
			// El usuario actual se convierte a Entrenador para leer su turno de ese lunes.
			assertArrayEquals(Club.horas(16, 19), ((Entrenador) club.central.getUsuarioActual()).getTurno(LUNES));
		}

		/**
		 * La sesión de equipo de 90 minutos a las 16 ocupa los bloques de hora 16 y 17 (90 min no caben en un
		 * bloque de 60, así que se reservan 2) en la instalación grupal, y la reserva queda en la central.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – casos 2 y 3: La sesión de equipo queda con el entrenador y una Reserva (2026-10-12, hora=[16,17]) en la instalación grupal")
		void rfE01_caso3_sesionEquipo() throws Exception {
			// Arrange: escenario base.
			entrenadorConTurno();
			// Act: se crea la sesión de equipo.
			SesionEntrenamiento sesion = sesionEquipo();
			// Assert: la sesión pertenece a Mario.
			assertEquals("mario", sesion.getEntrenadorUsername());
			// La reserva tiene la fecha y las horas esperadas.
			assertEquals(LUNES, sesion.getReserva().getFecha());
			assertArrayEquals(new int[] { 16, 17 }, sesion.getReserva().getHoras());
			// Está en la instalación grupal.
			assertEquals("grupal", sesion.getReserva().getInstalacion().getTipo());
			// Y está guardada en la central de reservas (así bloquea la instalación para otros).
			assertTrue(club.central.getReservas().getReservas().contains(sesion.getReserva()));
		}

		/**
		 * Una sesión individual de raqueta de 60 minutos a las 18 reserva solo el bloque 18 en la cancha de tenis,
		 * y Ana y Sofía quedan convocadas.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 4: La sesión individual a las 18:00 con Ana y Sofía tiene reserva hora=[18]")
		void rfE01_caso4_sesionIndividual() throws Exception {
			// Arrange: escenario base.
			entrenadorConTurno();
			// Act: sesión "raqueta" en INS-2 convocando a los jugadores de Ana y Sofía.
			entrenador.crearSesionEntrenamiento("raqueta", LUNES, 18, 60, "INS-2", new String[] { ana, sofia });
			SesionEntrenamiento sesion = club.central.getSesionesEntrenamiento().getSesiones().get(0);
			// Assert: 60 minutos = un solo bloque.
			assertArrayEquals(new int[] { 18 }, sesion.getReserva().getHoras());
			assertEquals("tenis", sesion.getReserva().getInstalacion().getTipo());
			// && exige que las dos estén convocadas.
			assertTrue(sesion.esConvocado(ana) && sesion.esConvocado(sofia));
		}

		/**
		 * Otra sesión en la misma instalación y hora se rechaza porque la instalación ya está ocupada.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 5: Se rechaza otra sesión en la misma instalación y hora")
		void rfE01_caso5_mismaInstalacionYHora() throws Exception {
			// Arrange: ya hay una sesión en INS-1 a las 16.
			entrenadorConTurno();
			sesionEquipo();
			// Act + Assert: la segunda sesión choca con la reserva existente.
			assertThrows(InstalacionNoDisponibleException.class,
					() -> entrenador.crearSesionEntrenamiento("equipo", LUNES, 16, 60, "INS-1", new String[] { sub17.getIdEquipo() }));
		}

		/**
		 * Una sesión a las 20 queda fuera del turno de Mario (16 a 19) y se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 5: Se rechaza una sesión fuera del turno del entrenador")
		void rfE01_caso5_fueraDeTurno() throws Exception {
			// Arrange.
			entrenadorConTurno();
			// Act + Assert: hora 20 fuera del turno -> FueraDeTurnoException.
			assertThrows(FueraDeTurnoException.class,
					() -> entrenador.crearSesionEntrenamiento("equipo", LUNES, 20, 60, "INS-1", new String[] { sub17.getIdEquipo() }));
		}

		/**
		 * Una sesión sin convocados no tiene sentido y se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 5: Se rechaza una sesión sin convocados")
		void rfE01_caso5_sinConvocados() throws Exception {
			// Arrange.
			entrenadorConTurno();
			// Act + Assert: new String[0] es un arreglo vacío; se acepta cualquier subclase de ClubSenecaException,
			// porque assertThrows también pasa si se lanza una subclase del tipo indicado.
			assertThrows(ClubSenecaException.class, () -> entrenador.crearSesionEntrenamiento("raqueta", LUNES, 18, 60, "INS-2", new String[0]));
		}

		/**
		 * Una duración de 0 minutos no es válida.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 5: Se rechaza una sesión con duracion=0")
		void rfE01_caso5_duracionCero() throws Exception {
			// Arrange.
			entrenadorConTurno();
			// Act + Assert: duración 0 -> ValorInvalidoException.
			assertThrows(ValorInvalidoException.class,
					() -> entrenador.crearSesionEntrenamiento("equipo", LUNES, 16, 0, "INS-1", new String[] { sub17.getIdEquipo() }));
		}

		/**
		 * En una sesión de tenis solo se puede convocar a jugadores de tenis; un jugador de pádel se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E01 / HU-ENT-01 – caso 5: Se rechaza convocar a una sesión de tenis a un socio sin JugadorIndividual de tenis")
		void rfE01_caso5_sinJugadorDeTenis() throws Exception {
			// Arrange: Eva solo tiene jugador de pádel.
			entrenadorConTurno();
			club.socio("eva", "20");
			String evaPadel = club.individual("eva", "padel", "Intermedio", 1000);
			// Act + Assert: la cancha INS-2 es de tenis y Eva no juega tenis.
			assertThrows(ClubSenecaException.class,
					() -> entrenador.crearSesionEntrenamiento("raqueta", LUNES, 18, 60, "INS-2", new String[] { ana, evaPadel }));
		}
	}

	/** Grupo de pruebas de RF-E02: el entrenador registra la asistencia de los convocados. */
	@Nested
	@DisplayName("RF-E02 Registrar asistencia")
	class RfE02 {
		/**
		 * Se registra un estado distinto para cada jugador; cada {@link AsistenciaJugador} guarda su estado, la
		 * sesión y el jugador, y también aparece en la lista de asistencias del propio jugador (asociación en ambos sentidos).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E02 / HU-ENT-02 – casos 2 y 3: Cada AsistenciaJugador guarda asistió / llegó tarde / faltó con su sesión y aparece en las del jugador")
		void rfE02_caso3_asistencias() throws Exception {
			// Arrange: sesión con Pedro, Luis y Carlos.
			sesionConTresJugadores();
			// Los tres estados válidos, uno por jugador.
			String[] valores = { "asistió", "llegó tarde", "faltó" };
			// Act: se registra la asistencia de cada uno.
			for (int i = 0; i < 3; i++) {
				entrenador.registrarAsistencia(idSesion, pedroLuisCarlos[i], valores[i]);
			}
			// Se busca la sesión por su id.
			SesionEntrenamiento sesion = club.central.getSesionesEntrenamiento().getSesion(idSesion);
			// Assert para cada jugador.
			for (int i = 0; i < 3; i++) {
				AsistenciaJugador asistencia = sesion.getAsistencia(pedroLuisCarlos[i]);
				// El estado guardado es el registrado.
				assertEquals(valores[i], asistencia.getAsistio());
				// La asistencia apunta a la misma sesión.
				assertSame(sesion, asistencia.getSesion());
				// Y al jugador correcto.
				assertEquals(pedroLuisCarlos[i], asistencia.getJugadorId());
				// El jugador también conoce esta asistencia.
				assertTrue(club.jugador(pedroLuisCarlos[i]).getAsistencias().contains(asistencia));
			}
		}

		/**
		 * "excusado" no es uno de los estados permitidos (asistió, llegó tarde, faltó).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E02 / HU-ENT-02 – caso 4: Se rechaza el valor \"excusado\"")
		void rfE02_caso4_excusado() throws Exception {
			// Arrange.
			sesionConTresJugadores();
			// Act + Assert: estado inválido -> EstadoAsistenciaInvalidoException.
			assertThrows(EstadoAsistenciaInvalidoException.class, () -> entrenador.registrarAsistencia(idSesion, pedroLuisCarlos[0], "excusado"));
		}

		/**
		 * No se puede registrar asistencia de un jugador de otro equipo que no fue convocado.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E02 / HU-ENT-02 – caso 4: Se rechaza la asistencia de un jugador que no fue convocado")
		void rfE02_caso4_noConvocado() throws Exception {
			// Arrange: Eva juega en el Sub-17 B, que no fue convocado.
			sesionConTresJugadores();
			Equipo otro = club.equipo("Fútbol Sub-17 B", "Fútbol", "Sub-17", 20);
			club.socio("eva", "16");
			String eva = club.conjunto("eva", otro, 1);
			// Act + Assert: JugadorNoConvocadoException.
			assertThrows(JugadorNoConvocadoException.class, () -> entrenador.registrarAsistencia(idSesion, eva, "asistió"));
		}

		/**
		 * Solo el entrenador dueño de la sesión puede registrar su asistencia; otro entrenador es rechazado.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E02 / HU-ENT-02 – caso 4: Se rechaza registrar la asistencia de una sesión de otro entrenador")
		void rfE02_caso4_otroEntrenador() throws Exception {
			// Arrange: sesión de Mario y un segundo entrenador, José, que inicia sesión.
			sesionConTresJugadores();
			club.usuario(new Entrenador("jose", Club.PW, "C-jose"));
			ControladorEntrenador jose = club.login("jose");
			// Act + Assert: José no es el dueño -> AccionNoPermitidaException.
			assertThrows(AccionNoPermitidaException.class, () -> jose.registrarAsistencia(idSesion, pedroLuisCarlos[0], "asistió"));
		}
	}

	/** Grupo de pruebas de RF-E03: evaluar el desempeño (de 1 a 5) de quien asistió a la sesión. */
	@Nested
	@DisplayName("RF-E03 Registrar Evaluación De Desempeño")
	class RfE03 {
		/**
		 * La evaluación (4) y el comentario quedan guardados en la asistencia de Pedro.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E03 / HU-ENT-03 – casos 2 y 3: La AsistenciaJugador de Pedro guarda evaluacion=4 y comentario=\"Buena definición\"")
		void rfE03_caso3_evaluacion() throws Exception {
			// Arrange: Pedro asistió.
			pedroAsistioCarlosFalto();
			// Act: evaluación 4 con comentario.
			entrenador.registrarEvaluacion(idSesion, pedroLuisCarlos[0], 4, "Buena definición");
			// Se lee la asistencia de Pedro.
			AsistenciaJugador pedro = club.central.getSesionesEntrenamiento().getSesion(idSesion).getAsistencia(pedroLuisCarlos[0]);
			// Assert.
			assertEquals(4, pedro.getEvaluacion());
			assertEquals("Buena definición", pedro.getComentario());
		}

		/**
		 * No se puede evaluar a quien faltó (Carlos): no hay desempeño que medir.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E03 / HU-ENT-03 – caso 4: Se rechaza evaluar a un jugador con asistio=\"faltó\"")
		void rfE03_caso4_falto() throws Exception {
			// Arrange.
			pedroAsistioCarlosFalto();
			// Act + Assert: Carlos (índice 2) faltó -> SesionIncompletaException.
			assertThrows(SesionIncompletaException.class, () -> entrenador.registrarEvaluacion(idSesion, pedroLuisCarlos[2], 4, "x"));
		}

		/**
		 * 0 está por debajo del rango permitido (1 a 5).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E03 / HU-ENT-03 – caso 4: Se rechaza una evaluación de 0")
		void rfE03_caso4_cero() throws Exception {
			// Arrange.
			pedroAsistioCarlosFalto();
			// Act + Assert: límite inferior inválido.
			assertThrows(EvaluacionInvalidaException.class, () -> entrenador.registrarEvaluacion(idSesion, pedroLuisCarlos[0], 0, "x"));
		}

		/**
		 * 6 está por encima del rango permitido (1 a 5).
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E03 / HU-ENT-03 – caso 4: Se rechaza una evaluación de 6")
		void rfE03_caso4_seis() throws Exception {
			// Arrange.
			pedroAsistioCarlosFalto();
			// Act + Assert: límite superior inválido.
			assertThrows(EvaluacionInvalidaException.class, () -> entrenador.registrarEvaluacion(idSesion, pedroLuisCarlos[0], 6, "x"));
		}
	}

	/** Grupo de pruebas de RF-E04: el entrenador comparte su código de descuento con un socio (8 % para el socio). */
	@Nested
	@DisplayName("RF-E04 Compartir Codigo De Descuento A Un Socio")
	class RfE04 {
		/**
		 * El código del entrenador queda registrado como válido en la tienda.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E04 / HU-EMP-01 – caso 1: El codigoDescuentoTienda \"ENT-0042\" está en Tienda.codigosDescuento")
		void rfE04_caso1_codigo() throws Exception {
			// Arrange + Act.
			entrenadorConCodigo();
			// Assert: el entrenador tiene su código.
			assertEquals("ENT-0042", marioE04.getCodigoDescuentoTienda());
			// Y la tienda lo reconoce.
			assertTrue(Arrays.asList(club.central.getTienda().getCodigosDescuento()).contains("ENT-0042"));
		}

		/**
		 * Al compartir, Ana queda en la lista de socios con código del entrenador y Ana guarda qué código recibió.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E04 / HU-EMP-01 – caso 2: Ana queda en las solicitudesCodigo del entrenador con codigoDescuentoDado=\"ENT-0042\"")
		void rfE04_caso2_compartir() throws Exception {
			// Arrange + Act.
			marioCompartyConAna();
			// Assert: los dos lados de la relación quedan actualizados.
			assertTrue(Arrays.asList(marioE04.getSociosConCodigo()).contains("ana"));
			assertEquals("ENT-0042", anaE04.getCodigoDescuentoDado());
		}

		/**
		 * Raqueta 150000 con 8 %: descuento 12000; base 138000; IVA 19 % = 26220; total 164220.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E04 / HU-EMP-01 – caso 3: Ana compra una \"Raqueta Tenis\" con 8 %: descuento 12000, subtotal 138000, IVA 26220, total 164220")
		void rfE04_caso3_compra() throws Exception {
			// Arrange: Ana ya tiene el código.
			marioCompartyConAna();
			// Act: Ana compra una raqueta usando "ENT-0042".
			((ControladorSocio) club.login("ana")).comprar("Tienda", new String[] { "Raqueta Tenis" }, new int[] { 1 }, "ENT-0042", 0, 0);
			VentaTienda venta = ultimaVenta();
			// Assert: 8 % de 150000.
			assertEquals(12000, venta.getDescuento());
			// Base después del descuento.
			assertEquals(138000, venta.calcularSubtotal() - venta.getDescuento());
			// 19 % de 138000.
			assertEquals(26220, venta.getIva());
			// 138000 + 26220.
			assertEquals(164220, venta.calcularTotal());
		}

		/**
		 * Las promociones no se acumulan: el código y un bono de torneo no se pueden usar en la misma compra,
		 * y la compra rechazada no deja venta.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E04 / HU-EMP-01 – caso 4: Se rechaza usar el código junto con un bono de torneo en la misma compra")
		void rfE04_caso4_conBono() throws Exception {
			// Arrange: además del código, Ana tiene un bono de torneo (id, torneo, puesto, dueño, vencimiento, porcentaje).
			marioCompartyConAna();
			club.central.getTorneos().agregarBono(new BonoDescuento("T-4-B1", "T-4", 1, "ana", LocalDate.of(2026, 12, 6), 10));
			ControladorSocio socio = club.login("ana");
			// Act + Assert: la versión de comprar con 7 argumentos recibe el id del bono al final.
			assertThrows(PromocionNoAcumulableException.class,
					() -> socio.comprar("Tienda", new String[] { "Raqueta Tenis" }, new int[] { 1 }, "ENT-0042", 0, 0, "T-4-B1"));
			// No se registró ninguna venta.
			assertTrue(club.central.getTienda().getVentas().isEmpty());
		}
	}

	/** Grupo de pruebas de RF-E05: el entrenador compra con su propio código (descuento de empleado 15 %). */
	@Nested
	@DisplayName("RF-E05 Comprar en la tienda y cafetería")
	class RfE05 {
		/**
		 * Balón de 90000 con 15 %: descuento 13500; base 76500; IVA 19 % = 14535; total 91035. Quedan 4 − 1 = 3.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E05 / HU-EMP-01 – caso 3: disponibilidad=3, 15 % (descuento 13500, subtotal 76500, IVA 14535, total 91035) y venta registrada")
		void rfE05_caso3_compra() throws Exception {
			// Arrange + Act.
			entrenadorCompraBalon();
			// Assert: inventario.
			assertEquals(3, club.central.getTienda().getArticulo("Balón Básquet").getDisponibilidad());
			VentaTienda venta = ultimaVenta();
			// Desglose de la venta.
			assertEquals(13500, venta.getDescuento());
			assertEquals(76500, venta.calcularSubtotal() - venta.getDescuento());
			assertEquals(14535, venta.getIva());
			assertEquals(91035, venta.calcularTotal());
			// El comprador es el entrenador.
			assertEquals("mario", venta.getComprador().getUsername());
		}

		/**
		 * Pedir 5 cuando quedan 3 se rechaza y el inventario no cambia.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-E05 / HU-EMP-01 – caso 4: Se rechaza comprar 5 unidades de un artículo con disponibilidad=3")
		void rfE05_caso4_insuficiente() throws Exception {
			// Arrange: quedan 3 balones.
			ControladorEntrenador mario = entrenadorCompraBalon();
			// Act + Assert: 5 > 3.
			assertThrows(InventarioInsuficienteException.class,
					() -> mario.comprar("Tienda", new String[] { "Balón Básquet" }, new int[] { 5 }, null, 0, 0));
			// Sigue en 3.
			assertEquals(3, club.central.getTienda().getArticulo("Balón Básquet").getDisponibilidad());
		}
	}

	/** Grupo de pruebas de RF-F01: la fisioterapeuta compra en la tienda. */
	@Nested
	@DisplayName("RF-F01 Comprar en la tienda y cafetería")
	class RfF01 {
		/**
		 * 2 cuerdas de 25000 sin código = 50000; IVA 19 % = 9500; total 59500. Quedan 10 − 2 = 8.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-F01 / HU-EMP-01 – caso 3: disponibilidad=8 y la venta queda con subtotal 50000, IVA 9500 y total 59500")
		void rfF01_caso3_compra() throws Exception {
			// Arrange + Act.
			fisioterapeutaCompraCuerdas();
			// Assert: inventario.
			assertEquals(8, club.central.getTienda().getArticulo("Cuerda de fuerza").getDisponibilidad());
			VentaTienda venta = ultimaVenta();
			// Desglose sin descuento.
			assertEquals(50000, venta.calcularSubtotal());
			assertEquals(9500, venta.getIva());
			assertEquals(59500, venta.calcularTotal());
		}

		/**
		 * Un artículo agregado pero nunca abastecido tiene disponibilidad 0 y no se puede comprar.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-F01 / HU-EMP-01 – caso 4: Se rechaza comprar un artículo con disponibilidad=0")
		void rfF01_caso4_agotado() throws Exception {
			// Arrange: se agrega "Mancuerna" sin abastecer.
			ControladorEmpleado laura = fisioterapeutaCompraCuerdas();
			club.adm.agregarArticulo("Tienda", new ArticuloTienda("Mancuerna", 60000, "Gimnasio"));
			// Act + Assert: 1 > 0.
			assertThrows(InventarioInsuficienteException.class,
					() -> laura.comprar("Tienda", new String[] { "Mancuerna" }, new int[] { 1 }, null, 0, 0));
		}
	}

	/** Grupo de pruebas de RF-F02: la fisioterapeuta comparte su código con un socio. */
	@Nested
	@DisplayName("RF-F02 Compartir Codigo De Descuento A Un Socio")
	class RfF02 {
		/**
		 * Luis queda en la lista de la fisioterapeuta y guarda el código "FIS-0007".
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-F02 / HU-EMP-01 – casos 1 y 2: Luis queda en las solicitudesCodigo de la fisioterapeuta con codigoDescuentoDado=\"FIS-0007\"")
		void rfF02_caso2_compartir() throws Exception {
			// Arrange + Act.
			lauraCompartyConLuis();
			// Assert: ambos lados de la relación.
			assertTrue(Arrays.asList(lauraF02.getSociosConCodigo()).contains("luis"));
			assertEquals("FIS-0007", luisF02.getCodigoDescuentoDado());
		}

		/**
		 * Tobillera de 40000 con 8 %: base 36800; IVA 19 % = 6992; total 43792.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-F02 / HU-EMP-01 – caso 3: Luis compra una \"Tobillera\" con 8 %: subtotal 36800, IVA 6992, total 43792")
		void rfF02_caso3_compra() throws Exception {
			// Arrange.
			lauraCompartyConLuis();
			// Act: Luis compra con el código de Laura.
			((ControladorSocio) club.login("luis")).comprar("Tienda", new String[] { "Tobillera" }, new int[] { 1 }, "FIS-0007", 0, 0);
			VentaTienda venta = ultimaVenta();
			// Assert: desglose.
			assertEquals(36800, venta.calcularSubtotal() - venta.getDescuento());
			assertEquals(6992, venta.getIva());
			assertEquals(43792, venta.calcularTotal());
		}

		/**
		 * Un código que no existe en la tienda se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-F02 / HU-EMP-01 – caso 4: Se rechaza un código que no está en Tienda.codigosDescuento")
		void rfF02_caso4_codigoInexistente() throws Exception {
			// Arrange.
			lauraCompartyConLuis();
			ControladorSocio luis = club.login("luis");
			// Act + Assert: "FIS-9999" no está registrado -> CodigoDescuentoInvalidoException.
			assertThrows(CodigoDescuentoInvalidoException.class,
					() -> luis.comprar("Tienda", new String[] { "Tobillera" }, new int[] { 1 }, "FIS-9999", 0, 0));
		}
	}

	/** Grupo de pruebas de RF-EMP-01: los empleados sugieren artículos para la tienda o snacks para la cafetería. */
	@Nested
	@DisplayName("RF-EMP-01 Sugerir artículos o snacks")
	class RfEmp01 {
		/**
		 * La sugerencia queda en la lista de sugerencias de la tienda con sus datos y con quién la sugirió.
		 * <p>
		 * Se usa reflexión para leer {@code getSugeridoPor}: así la prueba compila aunque ese método no exista,
		 * y en ese caso falla con un mensaje claro en vez de no compilar.
		 *
		 * @throws Exception si algo falla (incluye errores de reflexión)
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 1: \"Tobillera\" queda en Tienda.sugerencias con sugeridoPor=Mario")
		void rfEmp01_caso1_tobillera() throws Exception {
			// Arrange + Act.
			marioSugiereTobillera();
			// Assert: hay una sola sugerencia.
			List<ArticuloTienda> sugerencias = club.central.getTienda().getSugerencias();
			assertEquals(1, sugerencias.size());
			// Con los datos sugeridos.
			ArticuloTienda tobillera = sugerencias.get(0);
			assertEquals("Tobillera", tobillera.getNombre());
			assertEquals("Protección", tobillera.getCategoria());
			assertEquals(40000, tobillera.getPrecio());
			// getMethods() da los métodos públicos de Articulo; el stream busca el llamado "getSugeridoPor";
			// findFirst devuelve un Optional con el primero y orElse(null) da null si no se encontró.
			Method sugeridoPor = Arrays.stream(Articulo.class.getMethods()).filter(m -> m.getName().equals("getSugeridoPor")).findFirst()
					.orElse(null);
			// El segundo argumento es el mensaje de error si el método no existe.
			assertNotNull(sugeridoPor, "El artículo sugerido no guarda sugeridoPor");
			// invoke llama al método sobre el objeto tobillera; String.valueOf convierte el resultado en texto.
			assertEquals("mario", String.valueOf(sugeridoPor.invoke(tobillera)));
		}

		/**
		 * La fisioterapeuta sugiere un snack para la cafetería y queda con su nombre y alérgenos.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 2: La fisioterapeuta Laura sugiere el Snack \"Maní salado\" y queda en Cafeteria.sugerencias")
		void rfEmp01_caso2_snack() throws Exception {
			// Arrange: Laura inicia sesión.
			club.usuario(new Fisioterapeuta("laura", Club.PW, "C-laura"));
			ControladorEmpleado laura = club.login("laura");
			// Act: sugiere un snack con alérgeno "maní".
			laura.sugerirArticulo("Cafeteria", new Snack("Maní salado", 3000, new String[] { "maní" }));
			// Assert: nombre y alérgenos de la sugerencia guardada.
			assertEquals("Maní salado", club.central.getCafeteria().getSugerencias().get(0).getNombre());
			assertArrayEquals(new String[] { "maní" }, club.central.getCafeteria().getSugerencias().get(0).getAlergenos());
		}

		/**
		 * No se puede sugerir un artículo que ya está en el inventario.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 3: Se rechaza sugerir \"Balón Fútbol\" (ya está en el inventario)")
		void rfEmp01_caso3_yaEnInventario() throws Exception {
			// Arrange.
			ControladorEmpleado mario = marioSugiereTobillera();
			// Act + Assert: ValorInvalidoException.
			assertThrows(ValorInvalidoException.class, () -> mario.sugerirArticulo("Tienda", new ArticuloTienda("Balón Fútbol", 80000, "Fútbol")));
		}

		/**
		 * No se puede repetir una sugerencia que ya existe.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 3: Se rechaza volver a sugerir \"Tobillera\"")
		void rfEmp01_caso3_repetida() throws Exception {
			// Arrange: la tobillera ya está sugerida.
			ControladorEmpleado mario = marioSugiereTobillera();
			// Act + Assert.
			assertThrows(ValorInvalidoException.class, () -> mario.sugerirArticulo("Tienda", new ArticuloTienda("Tobillera", 40000, "Protección")));
		}

		/**
		 * Un snack debe declarar sus alérgenos; con un arreglo vacío se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 3: Se rechaza sugerir un snack sin alérgenos registrados")
		void rfEmp01_caso3_snackSinAlergenos() throws Exception {
			// Arrange.
			ControladorEmpleado mario = marioSugiereTobillera();
			// Act + Assert: alérgenos vacíos (new String[0]).
			assertThrows(ValorInvalidoException.class, () -> mario.sugerirArticulo("Cafeteria", new Snack("Galleta", 2000, new String[0])));
		}

		/**
		 * Un socio no puede sugerir: su controlador no es de empleado y no tiene ningún método sugerirArticulo.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-01 / HU-EMP-02 – caso 4: Un Socio no tiene la opción de sugerir")
		void rfEmp01_caso4_socio() throws Exception {
			// Arrange: Ana inicia sesión como socia.
			club.socio("ana", "20");
			ControladorRol socio = club.login("ana");
			// Assert: no es un ControladorEmpleado.
			assertFalse(socio instanceof ControladorEmpleado);
			// Reflexión: noneMatch es true si ningún método público de ControladorSocio se llama "sugerirArticulo".
			assertTrue(Arrays.stream(ControladorSocio.class.getMethods()).noneMatch(m -> m.getName().equals("sugerirArticulo")));
		}
	}

	/** Grupo de pruebas de RF-EMP-02: el empleado solicita un cambio de turno que el administrador revisa. */
	@Nested
	@DisplayName("RF-EMP-02 Solicitar cambio de turno")
	class RfEmp02 {
		/**
		 * La solicitud queda "pendiente" con el turno pedido, y el turno actual no cambia hasta que se apruebe.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-02 / HU-EMP-03 – caso 2: Se crea una SolicitudCambioTurno \"pendiente\" sin modificar el turno actual")
		void rfEmp02_caso2_solicitud() throws Exception {
			// Arrange + Act.
			lauraSolicitaCambio();
			// La solicitud guardada en la central de usuarios.
			SolicitudCambioTurno solicitud = club.central.getUsuarios().getSolicitudes().get(0);
			// Assert: estado inicial.
			assertEquals("pendiente", solicitud.getEstado());
			// El turno solicitado es 12-15.
			assertArrayEquals(Club.horas(12, 15), solicitud.getTurno());
			// El turno vigente sigue siendo 8-11.
			assertArrayEquals(Club.horas(8, 11), lauraEmp02.getTurno(LUNES));
		}

		/**
		 * El administrador ve la solicitud en su lista y esta apunta a la empleada que la hizo.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-02 / HU-EMP-03 – caso 3: La solicitud aparece en la lista del administrador")
		void rfEmp02_caso3_listaAdministrador() throws Exception {
			// Arrange + Act.
			lauraSolicitaCambio();
			// El administrador consulta las solicitudes.
			List<SolicitudCambioTurno> pendientes = club.adm.consultarSolicitudesCambioTurno();
			// Assert: una sola, de Laura (el mismo objeto Fisioterapeuta).
			assertEquals(1, pendientes.size());
			assertSame(lauraEmp02, pendientes.get(0).getEmpleado());
		}

		/**
		 * Un turno de 20 a 22 cae fuera del horario de atención del club y se rechaza.
		 *
		 * @throws Exception si algo falla
		 */
		@Test
		@DisplayName("RF-EMP-02 / HU-EMP-03 – caso 4: Se rechaza solicitar un turno de h20 a h22 (fuera del horario de atención)")
		void rfEmp02_caso4_fueraDeAtencion() throws Exception {
			// Arrange: Laura inicia sesión.
			club.usuario(new Fisioterapeuta("laura", Club.PW, "C-laura"));
			ControladorEmpleado laura = club.login("laura");
			// Act + Assert: ValorInvalidoException.
			assertThrows(ValorInvalidoException.class, () -> laura.solicitarCambioTurno(LUNES, Club.horas(20, 22)));
		}
	}
}

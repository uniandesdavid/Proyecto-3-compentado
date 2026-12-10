package persistencia;

// Aserciones estáticas de JUnit 5. assertEquals falla si esperado y obtenido difieren.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertNotNull falla si el valor es null.
import static org.junit.jupiter.api.Assertions.assertNotNull;
// assertTrue falla si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Files: utilidades de java.nio para trabajar con archivos (listar, leer, escribir).
import java.nio.file.Files;
// Path: ruta de un archivo o carpeta.
import java.nio.file.Path;
// LocalDate: fecha sin hora.
import java.time.LocalDate;

// @Test marca un caso de prueba.
import org.junit.jupiter.api.Test;
// @TempDir pide a JUnit una carpeta temporal nueva por prueba, que borra al terminar.
import org.junit.jupiter.api.io.TempDir;

// Fachada del club, controlador del administrador y objetos que se guardarán.
import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import jugadores.JugadorIndividual;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import usuarios.Administrador;
import usuarios.Entrenador;
import usuarios.Socio;

/**
 * Pruebas unitarias (JUnit 5) de la persistencia del club: guardar toda la información en
 * archivos y volver a cargarla en un club nuevo.
 * <p>
 * Usa {@code @TempDir} para que cada prueba escriba en una carpeta temporal propia: así no se tocan
 * los datos reales y las pruebas no dependen unas de otras ni de lo que haya en el disco.
 */
class CentralPersistenciaTest {

	// JUnit inyecta aquí una carpeta temporal antes de cada prueba (no puede ser private).
	@TempDir
	Path dir;

	/**
	 * Prueba de ida y vuelta: crea usuarios, un equipo, un jugador, una instalación, artículos y un
	 * torneo; los guarda; los carga en otro objeto club desde la misma carpeta y comprueba que todo
	 * se conservó, incluido el tipo concreto del usuario (Entrenador) y su código de descuento.
	 *
	 * @throws Exception si alguna operación del administrador o de guardado/carga fallara.
	 */
	@Test
	void guardarYCargarConservaLosDatos() throws Exception {
		// Arrange: club sobre la carpeta temporal y su controlador de administrador.
		CentralClubSeneca club = new CentralClubSeneca(dir.toString());
		ControladorAdministrador adm = new ControladorAdministrador(club);
		// Tres usuarios de tipos distintos; el entrenador tiene el código de descuento "ENT-1".
		adm.registrarUsuario(new Administrador("admin", "pw"));
		adm.registrarUsuario(new Socio("ana", "pw", "Ana", "20"));
		adm.registrarUsuario(new Entrenador("mario", "pw", "ENT-1"));
		// Un equipo de fútbol.
		adm.crearEquipo("Fútbol Femenino", "Fútbol", "Mayores", 20);
		// Jugador de tenis para ana con ELO 1016.
		adm.crearJugador("ana", new JugadorIndividual("tmp", null, "tenis", "Intermedio", 1016));
		// Una cancha de tenis.
		adm.agregarInstalacion("tenis", 4, false);
		// Un grip con 3 unidades en la tienda y un café en la cafetería.
		club.getTienda().agregarArticulo(new ArticuloTienda("Grip", 12000, "Accesorios"));
		club.getTienda().abastecer("Grip", 3);
		club.getCafeteria().agregarArticulo(new Bebida("Café", 5000, true));
		// Un torneo competitivo de tenis.
		adm.crearTorneo("competitivo", "T1", "tenis", "individual", "sencillos", "Intermedio", 10, 20000, LocalDate.of(2026, 12, 5));
		// Act: guarda todo en archivos.
		club.guardarInformacion();
		// Files.list devuelve un Stream con el contenido de la carpeta; findAny().isPresent() es true
		// si hay al menos un archivo: se escribió algo.
		assertTrue(Files.list(dir).findAny().isPresent());

		// Un club nuevo sobre la misma carpeta carga lo guardado.
		CentralClubSeneca cargado = new CentralClubSeneca(dir.toString());
		cargado.cargarInformacion();
		// Assert: los tres usuarios.
		assertEquals(3, cargado.getUsuarios().getUsuarios().size());
		// autenticar devuelve el usuario si la contraseña coincide; se recuperó como Entrenador.
		assertEquals("Entrenador", cargado.getUsuarios().autenticar("mario", "pw").getTipo());
		// El equipo.
		assertEquals(1, cargado.getEquipos().getEquipos().size());
		// El jugador de ana con su ELO.
		JugadorIndividual ana = cargado.getJugadores().getJugadorIndividual("ana", "tenis");
		assertNotNull(ana);
		assertEquals(1016, ana.getElo(), 0.01);
		// La instalación.
		assertEquals(1, cargado.getInstalaciones().getInstalaciones().size());
		// El inventario del grip.
		assertEquals(3, cargado.getTienda().getArticulo("Grip").getDisponibilidad());
		// El café.
		assertNotNull(cargado.getCafeteria().getArticulo("Café"));
		// El torneo.
		assertEquals(1, cargado.getTorneos().getTorneos().size());
		// El código de descuento del entrenador sigue siendo válido en la tienda.
		assertTrue(cargado.getTienda().validarCodigoDescuento("ENT-1"));
	}

	/**
	 * Comprueba que cargar desde una carpeta que no existe no lanza excepción: el club arranca vacío.
	 * Es el caso de la primera vez que se ejecuta la aplicación.
	 *
	 * @throws Exception si la carga lanzara una excepción (lo que haría fallar la prueba).
	 */
	@Test
	void cargarDeDirectorioInexistenteNoFalla() throws Exception {
		// dir.resolve("no-existe") construye la ruta de una subcarpeta que no se crea.
		CentralClubSeneca club = new CentralClubSeneca(dir.resolve("no-existe").toString());
		// No debe lanzar excepción.
		club.cargarInformacion();
		// No hay usuarios.
		assertTrue(club.getUsuarios().getUsuarios().isEmpty());
	}
}

// Paquete de las pruebas de integración (varias clases reales trabajando juntas).
package integracion;

// "import static" trae métodos estáticos para usarlos sin escribir el nombre de la clase delante.
// assertEquals hace fallar la prueba si el valor esperado y el obtenido son distintos.
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertNotNull hace fallar la prueba si el valor es null.
import static org.junit.jupiter.api.Assertions.assertNotNull;
// assertNull hace fallar la prueba si el valor NO es null.
import static org.junit.jupiter.api.Assertions.assertNull;

// Path representa una ruta de carpeta o archivo.
import java.nio.file.Path;

// @Test marca un método como caso de prueba que JUnit 5 ejecuta automáticamente.
import org.junit.jupiter.api.Test;
// @TempDir pide a JUnit una carpeta temporal nueva para cada prueba, que se borra al terminar.
import org.junit.jupiter.api.io.TempDir;

// Fachada central del sistema; aquí se prueban sus métodos de cargar y guardar información.
import controladores.CentralClubSeneca;
// Superclase de los controladores de rol; tiene el método cerrarSesion.
import controladores.ControladorRol;

/**
 * Pruebas de integración de la persistencia al salir: comprueban que los datos se guardan en disco
 * tanto al cerrar sesión como al cerrar la ventana, y que se recuperan al abrir el sistema de nuevo.
 * <p>
 * La técnica es: crear un sistema, hacer un cambio, guardar, crear un SEGUNDO sistema sobre la misma
 * carpeta (como si se reiniciara el programa) y verificar que el cambio sigue ahí. Así se prueba juntos
 * el controlador, la central de usuarios y las clases de persistencia JSON.
 * <p>
 * Cada prueba sigue el patrón Arrange-Act-Assert: preparar los datos, ejecutar la acción y comprobar el resultado.
 */
class GuardarAlSalirTest {

	/** Carpeta temporal que JUnit crea antes de cada prueba (gracias a {@code @TempDir}); allí se guardan los JSON. */
	@TempDir
	Path directorio;

	/**
	 * Abre el sistema sobre la carpeta temporal y carga lo que haya guardado en ella, como hace el programa al arrancar.
	 *
	 * @return una fachada nueva con la información cargada desde disco
	 * @throws Exception si la carga de los archivos falla
	 */
	private CentralClubSeneca abrir() throws Exception {
		// Se crea una fachada nueva que lee y escribe en la carpeta temporal.
		CentralClubSeneca club = new CentralClubSeneca(directorio.toString());
		// cargarInformacion lee los archivos JSON (si existen) y reconstruye los objetos en memoria.
		club.cargarInformacion();
		// Se devuelve el sistema listo para usar.
		return club;
	}

	/**
	 * Verifica que cerrar sesión guarda los datos en disco y deja al sistema sin usuario actual.
	 * <p>
	 * Se espera que tras {@code cerrarSesion()} el usuario actual sea {@code null} (nadie conectado), y que un
	 * sistema abierto de nuevo conozca al usuario registrado, prueba de que se guardó antes de salir.
	 *
	 * @throws Exception si alguna operación del sistema falla, lo que hace fallar la prueba
	 */
	@Test
	void cerrarSesionGuardaLosDatosYQuitaAlUsuarioActual() throws Exception {
		// Arrange: se abre el sistema vacío y se registra un estudiante no socio (autorregistro).
		CentralClubSeneca club = abrir();
		club.registrarEstudianteNoSocio("Esteban", "esteban", "pw");
		// Se inicia sesión; el sistema devuelve el controlador del rol del usuario.
		ControladorRol controlador = club.iniciarSesion("esteban", "pw");
		// Tras iniciar sesión debe haber un usuario actual.
		assertNotNull(club.getUsuarioActual());
		// Act: se cierra la sesión, lo que debe guardar los datos.
		controlador.cerrarSesion();
		// Assert: ya no hay usuario actual.
		assertNull(club.getUsuarioActual());
		// Se simula reiniciar el programa abriendo otro sistema sobre la misma carpeta.
		CentralClubSeneca reabierto = abrir();
		// Si los datos no se hubieran guardado, este inicio de sesión lanzaría una excepción y la prueba fallaría.
		reabierto.iniciarSesion("esteban", "pw");
		// El usuario conectado en el sistema reabierto es el mismo que se registró.
		assertEquals("esteban", reabierto.getUsuarioActual().getUsername());
	}

	/**
	 * Verifica que cerrar la ventana (que llama a {@code guardarInformacion}) guarda los datos aunque nadie
	 * haya cerrado sesión, y que al recargarlos se conserva el tipo concreto del usuario.
	 *
	 * @throws Exception si alguna operación del sistema falla, lo que hace fallar la prueba
	 */
	@Test
	void cerrarLaVentanaGuardaLosDatosSinCerrarSesion() throws Exception {
		// Arrange: se abre el sistema y se registra una persona externa.
		CentralClubSeneca club = abrir();
		club.registrarPersonaExterna("Marta", "marta", "pw");
		// Act: se guarda como lo hace la ventana al cerrarse, sin cerrar sesión.
		club.guardarInformacion();
		// Se abre otro sistema sobre la misma carpeta e inicia sesión el usuario guardado.
		CentralClubSeneca reabierto = abrir();
		reabierto.iniciarSesion("marta", "pw");
		// Assert: el tipo se recupera bien del JSON ("PersonaExterna"), no como un usuario genérico.
		assertEquals("PersonaExterna", reabierto.getUsuarioActual().getTipo());
	}
}

package graficas;

// assertArrayEquals falla la prueba si dos arreglos no tienen los mismos elementos en el mismo orden.
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
// assertEquals falla la prueba si esperado y obtenido son distintos (usa equals).
import static org.junit.jupiter.api.Assertions.assertEquals;
// assertTrue falla la prueba si la condición es falsa.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Arrays.asList convierte un arreglo en una lista.
import java.util.Arrays;
// HashSet es un conjunto (sin duplicados ni orden) basado en tabla hash.
import java.util.HashSet;
// Set es la interfaz de conjuntos; Set.of crea un conjunto inmutable.
import java.util.Set;

// @BeforeEach: se ejecuta antes de cada prueba. @Test: marca un caso de prueba.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Controlador fachada del club y controlador del rol administrador.
import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import equipos.Equipo;

/**
 * Pruebas unitarias (JUnit 5) del filtro de equipos por deporte que usa la pantalla de gráficas:
 * {@link CentralGraficas#getEquiposDeDeporte(String)} y
 * {@link ControladorAdministrador#getOpcionesEquipos(String)}.
 * <p>
 * El filtro debe devolver solo los equipos del deporte pedido, ignorar mayúsculas, devolver un
 * arreglo vacío si no hay equipos y no filtrar nada con "todos", "" o null. Como el orden de los
 * equipos no está garantizado, varias pruebas convierten el arreglo en un {@link Set} para comparar
 * sin depender del orden.
 */
class EquiposDeDeporteTest {

	// Fachada del club con los controladores; se crea vacía antes de cada prueba.
	private CentralClubSeneca club;
	// Controlador de gráficas obtenido del club; es el objeto bajo prueba.
	private CentralGraficas graficas;

	/**
	 * Prepara un club con tres equipos: dos de fútbol (EQ-1 y EQ-2) y uno de baloncesto (EQ-3).
	 * El texto que recibe CentralClubSeneca es la carpeta de datos; se usa un nombre que no existe
	 * para que el club arranque sin información previa.
	 */
	@BeforeEach
	void preparar() {
		// Crea el club apuntando a una carpeta de datos inexistente: no carga nada del disco.
		club = new CentralClubSeneca("sin-datos-equipos-deporte");
		// Obtiene el controlador de gráficas del club, que consulta los mismos equipos.
		graficas = club.getGraficas();
		// Agrega dos equipos de fútbol y uno de baloncesto al controlador de equipos.
		club.getEquipos().agregarEquipo(new Equipo("EQ-1", "Fútbol A", "Fútbol", "Mayores", 20));
		club.getEquipos().agregarEquipo(new Equipo("EQ-2", "Fútbol B", "Fútbol", "Sub-17", 20));
		club.getEquipos().agregarEquipo(new Equipo("EQ-3", "Básquet", "Baloncesto", "Mayores", 12));
	}

	/**
	 * Método auxiliar: convierte un arreglo en un conjunto para comparar sin importar el orden.
	 *
	 * @param valores arreglo de textos (por ejemplo, ids de equipos).
	 * @return un {@link HashSet} con los mismos valores.
	 */
	private Set<String> conjunto(String[] valores) {
		// Arrays.asList envuelve el arreglo como lista y el constructor de HashSet copia sus elementos.
		return new HashSet<>(Arrays.asList(valores));
	}

	/**
	 * Comprueba que se devuelven solo los equipos del deporte pedido: EQ-1 y EQ-2 para fútbol,
	 * y únicamente EQ-3 para baloncesto.
	 */
	@Test
	void devuelveSoloLosEquiposDelDeporte() {
		// Set.of crea el conjunto esperado; se compara como conjunto porque el orden no importa.
		assertEquals(Set.of("EQ-1", "EQ-2"), conjunto(graficas.getEquiposDeDeporte("Fútbol")));
		// Con un solo resultado el orden no es problema: se compara el arreglo directamente.
		assertArrayEquals(new String[] { "EQ-3" }, graficas.getEquiposDeDeporte("Baloncesto"));
	}

	/**
	 * Comprueba que el deporte se compara sin distinguir mayúsculas: "fútbol" y "BALONCESTO"
	 * dan el mismo resultado que "Fútbol" y "Baloncesto".
	 */
	@Test
	void ignoraMayusculasDelDeporte() {
		// "fútbol" en minúsculas encuentra los mismos dos equipos.
		assertEquals(Set.of("EQ-1", "EQ-2"), conjunto(graficas.getEquiposDeDeporte("fútbol")));
		// "BALONCESTO" en mayúsculas encuentra EQ-3.
		assertArrayEquals(new String[] { "EQ-3" }, graficas.getEquiposDeDeporte("BALONCESTO"));
	}

	/**
	 * Comprueba que un deporte sin equipos devuelve un arreglo vacío (no null), para que la
	 * interfaz pueda recorrerlo sin errores.
	 */
	@Test
	void deporteSinEquiposDevuelveArregloVacio() {
		// No hay equipos de tenis: el largo del arreglo es 0.
		assertEquals(0, graficas.getEquiposDeDeporte("tenis").length);
	}

	/**
	 * Comprueba que "todos", el texto vacío y null significan "sin filtro": se devuelven todos los
	 * equipos del club.
	 */
	@Test
	void todosVacioONuloNoFiltran() {
		// Conjunto con los tres equipos creados en preparar().
		Set<String> todos = Set.of("EQ-1", "EQ-2", "EQ-3");
		// containsAll verifica que el resultado incluya cada uno de los tres equipos.
		assertTrue(conjunto(graficas.getEquiposDeDeporte("todos")).containsAll(todos));
		assertTrue(conjunto(graficas.getEquiposDeDeporte("")).containsAll(todos));
		assertTrue(conjunto(graficas.getEquiposDeDeporte(null)).containsAll(todos));
		// Además, "todos" devuelve exactamente tantos equipos como tiene el club.
		assertEquals(club.getEquipos().getEquipos().size(), graficas.getEquiposDeDeporte("todos").length);
	}

	/**
	 * Comprueba que el filtro consulta los datos actuales: un equipo creado después de
	 * construir el controlador de gráficas también aparece.
	 */
	@Test
	void reflejaEquiposCreadosDespues() {
		// Act: agrega un segundo equipo de baloncesto.
		club.getEquipos().agregarEquipo(new Equipo("EQ-4", "Básquet B", "Baloncesto", "Sub-17", 12));
		// Ahora baloncesto tiene EQ-3 y EQ-4.
		assertEquals(Set.of("EQ-3", "EQ-4"), conjunto(graficas.getEquiposDeDeporte("Baloncesto")));
	}

	/**
	 * Comprueba que el controlador del administrador arma las opciones del combo de equipos con
	 * el formato "id · nombre", filtradas por deporte, y que "todos" equivale a la versión sin filtro.
	 */
	@Test
	void controladorArmaLasOpcionesConIdYNombre() {
		// Controlador del administrador sobre el mismo club.
		ControladorAdministrador adm = new ControladorAdministrador(club);
		// Opciones de fútbol: "id · nombre" de EQ-1 y EQ-2.
		assertEquals(Set.of("EQ-1 · Fútbol A", "EQ-2 · Fútbol B"), conjunto(adm.getOpcionesEquipos("Fútbol")));
		// Opción de baloncesto: solo EQ-3.
		assertArrayEquals(new String[] { "EQ-3 · Básquet" }, adm.getOpcionesEquipos("Baloncesto"));
		// Tenis no tiene equipos.
		assertEquals(0, adm.getOpcionesEquipos("tenis").length);
		// getOpcionesEquipos() sin argumento (sobrecarga) da todas; "todos" debe dar la misma cantidad.
		assertEquals(adm.getOpcionesEquipos().length, adm.getOpcionesEquipos("todos").length);
	}
}

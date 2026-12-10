// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// Controlador del entrenador.
import controladores.ControladorEntrenador;
// Pantalla con las sesiones de entrenamiento.
import interfazgrafica.pantallas.PantallaSesionesEntrenador;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel del entrenador: un entrenador es un empleado, así que tiene todas sus opciones y además
 * crear sesiones de entrenamiento, registrar asistencia y registrar evaluaciones.
 * <p>
 * Rol en el diseño: vista del entrenador; la crea la ventana principal al iniciar sesión como entrenador.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link PanelEmpleado} (último nivel de la jerarquía
 * {@code PanelRol → PanelParticipante → PanelUsuario → PanelEmpleado → PanelEntrenador}) y
 * <b>sobrescritura</b> de {@code crearOpciones}.
 */
public class PanelEntrenador extends PanelEmpleado {

	/** Pantalla que atiende las opciones de sesiones de entrenamiento. */
	private PantallaSesionesEntrenador sesiones;

	/**
	 * Crea el panel del entrenador.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del entrenador
	 */
	public PanelEntrenador(VentanaPrincipal ventana, ControladorEntrenador controlador) {
		// ControladorEntrenador hereda de ControladorEmpleado, así que el padre lo acepta.
		super(ventana, controlador);
	}

	/**
	 * Agrega todas las opciones del empleado y luego las de sesiones.
	 */
	@Override
	protected void crearOpciones() {
		// Opciones de participante, usuario y empleado.
		super.crearOpciones();
		// Pantalla de sesiones con el controlador convertido a ControladorEntrenador.
		sesiones = new PantallaSesionesEntrenador(this, (ControladorEntrenador) controlador);
		// Cada opción: Runnable que prepara la pantalla (referencia a método) + registro de la opción.
		sesiones.putClientProperty("Crear sesión", (Runnable) sesiones::mostrarCrearSesionEntrenamiento);
		agregarOpcion("Crear sesión", "Convoca a un equipo o a jugadores de raqueta", sesiones);
		sesiones.putClientProperty("Registrar asistencia", (Runnable) sesiones::mostrarRegistrarAsistencia);
		agregarOpcion("Registrar asistencia", "Marca la asistencia de un jugador convocado", sesiones);
		sesiones.putClientProperty("Registrar evaluación", (Runnable) sesiones::mostrarRegistrarEvaluacion);
		agregarOpcion("Registrar evaluación", "Evalúa a un jugador que asistió a la sesión", sesiones);
	}
}

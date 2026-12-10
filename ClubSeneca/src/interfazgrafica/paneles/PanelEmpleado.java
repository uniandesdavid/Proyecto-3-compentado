// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// Controlador del empleado.
import controladores.ControladorEmpleado;
// Pantalla con las opciones propias del empleado.
import interfazgrafica.pantallas.PantallaOpcionesEmpleado;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel del empleado: tiene las opciones de torneos y compras (heredadas de {@link PanelUsuario})
 * y además compartir su código de descuento, pedir un cambio de turno y sugerir un artículo.
 * <p>
 * Rol en el diseño: vista del empleado; también es la base de {@link PanelEntrenador}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link PanelUsuario} y <b>sobrescritura</b> de
 * {@code crearOpciones} que reutiliza la del padre.
 */
public class PanelEmpleado extends PanelUsuario {

	/** Pantalla que atiende las opciones propias del empleado. */
	private PantallaOpcionesEmpleado opcionesEmpleado;

	/**
	 * Crea el panel del empleado.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del empleado (o del entrenador, que hereda de él)
	 */
	public PanelEmpleado(VentanaPrincipal ventana, ControladorEmpleado controlador) {
		super(ventana, controlador);
	}

	/**
	 * Agrega las opciones heredadas y luego las del empleado.
	 */
	@Override
	protected void crearOpciones() {
		// Opciones de participante y de usuario.
		super.crearOpciones();
		// Pantalla del empleado con el controlador convertido a ControladorEmpleado.
		opcionesEmpleado = new PantallaOpcionesEmpleado(this, (ControladorEmpleado) controlador);
		// Cada opción: Runnable que prepara la pantalla (referencia a método) + registro de la opción.
		opcionesEmpleado.putClientProperty("Compartir código", (Runnable) opcionesEmpleado::mostrarCompartirCodigoDescuento);
		agregarOpcion("Compartir código", "Comparte tu código de tienda con un socio", opcionesEmpleado);
		opcionesEmpleado.putClientProperty("Cambio de turno", (Runnable) opcionesEmpleado::mostrarSolicitarCambioTurno);
		agregarOpcion("Cambio de turno", "Indica el nuevo turno para la fecha", opcionesEmpleado);
		opcionesEmpleado.putClientProperty("Sugerir artículo", (Runnable) opcionesEmpleado::mostrarSugerirArticulo);
		agregarOpcion("Sugerir artículo", "Propón un artículo nuevo para la tienda o la cafetería", opcionesEmpleado);
	}
}

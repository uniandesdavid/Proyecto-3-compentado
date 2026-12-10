// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// Controlador del socio.
import controladores.ControladorSocio;
// Pantalla con las opciones de reservas de instalaciones del socio.
import interfazgrafica.pantallas.PantallaReservasSocio;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel del socio: tiene las opciones de torneos y compras (heredadas) y además las de reservas
 * de instalaciones (disponibilidad, reservar, cancelar y registrar el resultado de una práctica).
 * <p>
 * Rol en el diseño: vista del socio; la crea la ventana principal al iniciar sesión como socio.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link PanelUsuario} y <b>sobrescritura</b> de
 * {@code crearOpciones} ampliando la versión del padre con {@code super.crearOpciones()}.
 */
public class PanelSocio extends PanelUsuario {

	/** Pantalla que atiende las opciones de reservas. */
	private PantallaReservasSocio reservas;

	/**
	 * Crea el panel del socio.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del socio
	 */
	public PanelSocio(VentanaPrincipal ventana, ControladorSocio controlador) {
		// ControladorSocio hereda de ControladorUsuario, así que el padre lo acepta.
		super(ventana, controlador);
	}

	/**
	 * Agrega las opciones heredadas y luego las de reservas.
	 */
	@Override
	protected void crearOpciones() {
		// Opciones de participante y de usuario.
		super.crearOpciones();
		// Pantalla de reservas con el controlador convertido a ControladorSocio.
		reservas = new PantallaReservasSocio(this, (ControladorSocio) controlador);
		// Cada opción: Runnable que prepara la pantalla + registro de la opción.
		reservas.putClientProperty("Disponibilidad", (Runnable) reservas::mostrarConsultarDisponibilidadInstalaciones);
		agregarOpcion("Disponibilidad", "Revisa las horas libres de una instalación", reservas);
		reservas.putClientProperty("Reservar instalación", (Runnable) reservas::mostrarReservarInstalacion);
		agregarOpcion("Reservar instalación", "Reserva para un partido de práctica", reservas);
		reservas.putClientProperty("Cancelar reserva", (Runnable) reservas::mostrarCancelarReserva);
		agregarOpcion("Cancelar reserva", "Libera una reserva que ya no usarás", reservas);
		reservas.putClientProperty("Resultado de práctica", (Runnable) reservas::mostrarRegistrarResultadoPartidoPractica);
		agregarOpcion("Resultado de práctica", "Estadísticas por jugador", reservas);
	}
}

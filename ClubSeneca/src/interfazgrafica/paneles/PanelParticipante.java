// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// Controlador del participante de torneos.
import controladores.ControladorParticipante;
// Pantalla con las opciones de torneos de un participante.
import interfazgrafica.pantallas.PantallaTorneosParticipante;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel del participante: puede consultar torneos, ver su detalle, inscribirse y retirarse.
 * <p>
 * Rol en el diseño: vista. Es el primer escalón de la jerarquía de paneles de usuarios del club:
 * {@link PanelUsuario} hereda de él, y de este heredan {@link PanelSocio} y {@link PanelEmpleado},
 * de modo que todos ellos también tienen las opciones de torneos.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link PanelRol} e implementación de
 * su método abstracto {@code crearOpciones}.
 */
public class PanelParticipante extends PanelRol {

	/** Pantalla que atiende las cuatro opciones de torneos. */
	private PantallaTorneosParticipante torneos;

	/**
	 * Crea el panel del participante.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del participante (o de una subclase: usuario, socio, empleado...)
	 */
	public PanelParticipante(VentanaPrincipal ventana, ControladorParticipante controlador) {
		// El título del menú incluye el rol real; getRol se resuelve por polimorfismo en el controlador concreto.
		super(ventana, controlador, "Menu " + controlador.getRol());
	}

	/**
	 * Crea las cuatro opciones de torneos.
	 */
	@Override
	protected void crearOpciones() {
		// Pantalla de torneos; el cast convierte el ControladorRol heredado en ControladorParticipante.
		torneos = new PantallaTorneosParticipante(this, (ControladorParticipante) controlador);
		// Para cada opción: se guarda en la pantalla el Runnable que la prepara (referencia a método)
		// y se registra la opción con su descripción.
		torneos.putClientProperty("Consultar torneos", (Runnable) torneos::mostrarConsultarTorneos);
		agregarOpcion("Consultar torneos", "Encuentra los torneos del Club Seneca", torneos);
		torneos.putClientProperty("Consultar Detalle", (Runnable) torneos::mostrarConsultarDetalleTorneo);
		agregarOpcion("Consultar Detalle", "Consulta la información de un torneo", torneos);
		torneos.putClientProperty("Inscribirme en un torneo", (Runnable) torneos::mostrarInscribirse);
		agregarOpcion("Inscribirme en un torneo", "Completa los datos para participar en un torneo", torneos);
		torneos.putClientProperty("Retirarme de un torneo", (Runnable) torneos::mostrarRetirarse);
		agregarOpcion("Retirarme de un torneo", "Gestiona la cancelación de tu inscripción", torneos);
	}
}

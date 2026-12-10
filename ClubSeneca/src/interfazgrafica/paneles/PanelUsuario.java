// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// Controlador del usuario del club.
import controladores.ControladorUsuario;
// Pantalla con las opciones de compras en la tienda y la cafetería.
import interfazgrafica.pantallas.PantallaComprasUsuario;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel de un usuario del club: además de las opciones de torneos del participante, puede comprar
 * en la tienda o cafetería, cotizar, consultar alérgenos, consumir bebidas y ver puntos y bonos.
 * <p>
 * Rol en el diseño: vista. Es la base de {@link PanelSocio} y {@link PanelEmpleado}.
 * <p>
 * Conceptos de POO: <b>herencia</b> en varios niveles ({@link PanelRol} → {@link PanelParticipante}
 * → {@code PanelUsuario}); <b>sobrescritura</b> de {@code crearOpciones} reutilizando la del padre
 * con {@code super.crearOpciones()}.
 */
public class PanelUsuario extends PanelParticipante {

	/** Pantalla que atiende las opciones de compras. */
	private PantallaComprasUsuario compras;

	/**
	 * Crea el panel del usuario.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del usuario (o de una subclase)
	 */
	public PanelUsuario(VentanaPrincipal ventana, ControladorUsuario controlador) {
		// Un ControladorUsuario también es un ControladorParticipante (herencia), por eso se puede pasar al padre.
		super(ventana, controlador);
	}

	/**
	 * Agrega las opciones de torneos (del padre) y luego las de compras.
	 */
	@Override
	protected void crearOpciones() {
		// Primero las opciones heredadas del participante.
		super.crearOpciones();
		// Pantalla de compras con el controlador convertido a ControladorUsuario.
		compras = new PantallaComprasUsuario(this, (ControladorUsuario) controlador);
		// Cada opción: Runnable que prepara la pantalla (referencia a método) + registro de la opción.
		compras.putClientProperty("Comprar tienda/café", (Runnable) compras::mostrarComprar);
		agregarOpcion("Comprar tienda/café", "Registra tu compra y redime tus beneficios", compras);
		compras.putClientProperty("Cotizar cafetería", (Runnable) compras::mostrarCotizarCompraCafeteria);
		agregarOpcion("Cotizar cafetería", "Calcula el total antes de comprar", compras);
		compras.putClientProperty("Consultar alérgenos", (Runnable) compras::mostrarConsultarAlergenos);
		agregarOpcion("Consultar alérgenos", "Revisa los alérgenos de los artículos de la cafetería", compras);
		compras.putClientProperty("Consumir bebida", (Runnable) compras::mostrarConsumirBebida);
		agregarOpcion("Consumir bebida", "Marca como consumida una bebida que ya compraste", compras);
		compras.putClientProperty("Puntos de fidelidad", (Runnable) compras::mostrarConsultarPuntosFidelidad);
		agregarOpcion("Puntos de fidelidad", "Consulta tu saldo de puntos", compras);
		compras.putClientProperty("Consultar bonos", (Runnable) compras::mostrarConsultarBonos);
		agregarOpcion("Consultar bonos", "Bonos de descuento ganados en torneos recreativos", compras);
	}
}

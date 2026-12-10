// Paquete de los paneles de cada rol.
package interfazgrafica.paneles;

// ArrayList es una lista basada en arreglo que crece sola.
import java.util.ArrayList;
// List es la interfaz de listas ordenadas.
import java.util.List;

// Controlador del administrador.
import controladores.ControladorAdministrador;
// Pantallas (secciones) del administrador.
import interfazgrafica.graficas.PantallaGraficas;
import interfazgrafica.pantallasadministrador.PantallaAdministrador;
import interfazgrafica.pantallasadministrador.PantallaEquiposJugadores;
import interfazgrafica.pantallasadministrador.PantallaInstalaciones;
import interfazgrafica.pantallasadministrador.PantallaInventario;
import interfazgrafica.pantallasadministrador.PantallaPartidosCompetencias;
import interfazgrafica.pantallasadministrador.PantallaReportes;
import interfazgrafica.pantallasadministrador.PantallaSugerencias;
import interfazgrafica.pantallasadministrador.PantallaTorneosAdministrador;
import interfazgrafica.pantallasadministrador.PantallaTurnos;
// Ventana principal de la aplicación.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel del rol administrador: sus opciones son secciones completas (torneos, equipos y
 * jugadores, inventario, turnos, instalaciones, partidos, reportes, sugerencias y gráficas).
 * <p>
 * Rol en el diseño: vista del administrador; la crea la ventana principal al iniciar sesión como
 * administrador.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link PanelRol}; implementa su método
 * abstracto {@code crearOpciones}; <b>polimorfismo</b>: todas las secciones se guardan en una
 * lista de su superclase {@link PantallaAdministrador}.
 */
public class PanelAdministrador extends PanelRol {

	/** Secciones del administrador, en el orden del menú. */
	private List<PantallaAdministrador> secciones;

	/**
	 * Crea el panel del administrador.
	 *
	 * @param ventana     ventana principal
	 * @param controlador controlador del administrador
	 */
	public PanelAdministrador(VentanaPrincipal ventana, ControladorAdministrador controlador) {
		// El constructor del padre configura el panel y llama a crearOpciones().
		super(ventana, controlador, "Menu Administrador");
	}

	/**
	 * Crea las nueve secciones del administrador y las registra como opciones del menú.
	 */
	@Override
	protected void crearOpciones() {
		// controlador es de tipo ControladorRol; el cast (downcasting) da acceso a los métodos del administrador.
		ControladorAdministrador administrador = (ControladorAdministrador) controlador;
		secciones = new ArrayList<>();
		// Torneos y reportes se guardan en variables porque se enlazan entre sí más abajo.
		PantallaTorneosAdministrador torneos = new PantallaTorneosAdministrador(this, administrador);
		PantallaReportes reportes = new PantallaReportes(this, administrador);
		// Cada sección recibe este panel y el controlador; se agregan en el orden del menú.
		secciones.add(torneos);
		secciones.add(new PantallaEquiposJugadores(this, administrador));
		secciones.add(new PantallaInventario(this, administrador));
		secciones.add(new PantallaTurnos(this, administrador));
		secciones.add(new PantallaInstalaciones(this, administrador));
		secciones.add(new PantallaPartidosCompetencias(this, administrador));
		secciones.add(reportes);
		secciones.add(new PantallaSugerencias(this, administrador));
		secciones.add(new PantallaGraficas(this, administrador));
		// Descripciones en el mismo orden que la lista de secciones (se emparejan por índice).
		String[] descripciones = { "Administra los torneos internos", "Administra usuarios, equipos y jugadores",
				"Administra el inventario de la tienda y la cafetería", "Administra los turnos de los empleados",
				"Administra las instalaciones del club", "Administra partidos, competencias y grupos", "Genera reportes, historial y pagos",
				"Resuelve las sugerencias de artículos", "Visualiza datos deportivos y financieros" };
		for (int i = 0; i < secciones.size(); i++) {
			PantallaAdministrador seccion = secciones.get(i);
			// getName devuelve el nombre de la sección (lo fija el constructor de PantallaAdministrador).
			String nombre = seccion.getName();
			// Al abrir la opción se ejecuta mostrarSeccion (referencia a método convertida en Runnable).
			seccion.putClientProperty(nombre, (Runnable) seccion::mostrarSeccion);
			// Registra la opción en el menú y en la página de inicio.
			agregarOpcion(nombre, descripciones[i], seccion);
		}
		// Enlaces desde la sección de torneos hacia reportes: la tarjeta "Reportes" de torneos abre la sección
		// de reportes y va directo a generar un reporte.
		torneos.putClientProperty("Reportes", (Runnable) () -> {
			abrirOpcion(reportes.getName());
			reportes.mostrarGenerarReporte();
		});
		// Igual para "Consultar historial".
		torneos.putClientProperty("Consultar historial", (Runnable) () -> {
			abrirOpcion(reportes.getName());
			reportes.mostrarConsultarHistorial();
		});
	}
}

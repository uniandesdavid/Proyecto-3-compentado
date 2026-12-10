package interfazgrafica.pantallasadministrador;

// GridLayout coloca los componentes en una rejilla de celdas del mismo tamaño
import java.awt.GridLayout;
// ArrayList es una lista basada en un arreglo que crece sola
import java.util.ArrayList;
// List es la interfaz general de las listas ordenadas
import java.util.List;

// JPanel es un contenedor genérico de Swing
import javax.swing.JPanel;

// Controlador del administrador: por él pasan todas las operaciones de gestión del club
import controladores.ControladorAdministrador;
// Tarjeta clicable que representa una opción del menú
import interfazgrafica.componentes.TarjetaOpcion;
// Panel del rol administrador que contiene todas las secciones
import interfazgrafica.paneles.PanelAdministrador;
// Clase base de todas las pantallas
import interfazgrafica.pantallas.Pantalla;

/**
 * Clase base de las secciones del menú del administrador (torneos, equipos,
 * inventario, turnos, instalaciones, partidos, reportes, sugerencias, gráficas).
 * <p>
 * Papel en el diseño: capa de interfaz. Cada sección muestra primero una rejilla
 * de tarjetas con sus opciones ({@link #mostrarSeccion()}); al pulsar una tarjeta se
 * ejecuta el {@code Runnable} que la subclase registró con
 * {@code putClientProperty(nombreOpcion, (Runnable) this::mostrarXxx)}, que dibuja
 * el formulario de esa opción.
 * <p>
 * Quién la usa: {@link PanelAdministrador} crea una subclase por sección y registra
 * {@code mostrarSeccion} para abrirla desde el menú principal.
 * <p>
 * Conceptos de POO: clase abstracta que hereda de {@link Pantalla}. Usa el patrón
 * "método plantilla": {@code mostrarSeccion} tiene el algoritmo común y llama al
 * método abstracto {@link #getOpciones()}, que cada subclase debe implementar, y a
 * {@link #getIconos()}, que las subclases pueden sobrescribir.
 */
public abstract class PantallaAdministrador extends Pantalla {

	/** Nombre de la sección (por ejemplo "Inventario"); también es su título y su nombre de componente. */
	protected String seccion;
	/** Controlador del administrador; protected para que las subclases lo usen directamente. */
	protected ControladorAdministrador controlador;
	/** Tarjetas de opción que se muestran en la rejilla de la sección. */
	private List<TarjetaOpcion> opcionesSeccion;

	/**
	 * Crea una sección del administrador.
	 *
	 * @param panel       panel del administrador que la contiene
	 * @param controlador controlador del administrador
	 * @param seccion     nombre de la sección
	 */
	public PantallaAdministrador(PanelAdministrador panel, ControladorAdministrador controlador, String seccion) {
		// Llama al constructor de Pantalla; el nombre de la sección es el título inicial
		super(panel, seccion);
		this.controlador = controlador;
		this.seccion = seccion;
		opcionesSeccion = new ArrayList<>();
		// setName da nombre al componente; PanelAdministrador lo lee con getName para crear la opción del menú
		setName(seccion);
	}

	/**
	 * Dibuja la portada de la sección: título, descripción y una rejilla de dos
	 * columnas con una tarjeta por cada opción.
	 */
	public void mostrarSeccion() {
		// El título vuelve a ser el nombre de la sección
		titulo = seccion;
		// PanelRol.agregarOpcion guardó la descripción de la sección con la clave "descripcion:" + nombre
		Object descripcion = getClientProperty("descripcion:" + seccion);
		// Ternario: si no hay descripción se usa ""; null como tarjeta: solo se dibuja el encabezado
		mostrarFormulario(descripcion == null ? "" : descripcion.toString(), null);
		opcionesSeccion.clear();
		// GridLayout(0, 2, 14, 14): número de filas libre (0), 2 columnas y 14 px de separación horizontal y vertical
		JPanel rejilla = new JPanel(new GridLayout(0, 2, 14, 14));
		rejilla.setOpaque(false);
		// Llamadas polimórficas: cada subclase devuelve sus propias opciones e iconos
		String[] opciones = getOpciones();
		String[] iconos = getIconos();
		for (int i = 0; i < opciones.length; i++) {
			// Variable local nueva en cada vuelta: la lambda de abajo la "captura" (debe ser efectivamente final)
			String opcion = opciones[i];
			// Ternario: si hay icono para esta posición se usa; si no, null (tarjeta sin icono)
			String icono = iconos != null && i < iconos.length ? iconos[i] : null;
			// La tarjeta recibe un Runnable como lambda sin parámetros "() -> { ... }" que se ejecuta al pulsarla:
			// limpia la pantalla y ejecuta el Runnable registrado por la subclase para esa opción
			TarjetaOpcion tarjeta = new TarjetaOpcion(opcion, "", icono, () -> {
				limpiar();
				// getClientProperty devuelve Object; el cast a Runnable permite llamar a run()
				((Runnable) getClientProperty(opcion)).run();
			});
			opcionesSeccion.add(tarjeta);
			rejilla.add(tarjeta);
		}
		// Se agrega la rejilla a la pantalla y se recalcula y redibuja
		add(rejilla);
		revalidate();
		repaint();
	}

	/**
	 * Devuelve los nombres de las opciones de la sección. Cada nombre debe coincidir
	 * con la clave con la que la subclase registró su {@code Runnable}.
	 *
	 * @return nombres de las opciones, en el orden en que se muestran
	 */
	protected abstract String[] getOpciones();

	/**
	 * Devuelve el nombre del icono de cada opción, en el mismo orden que
	 * {@link #getOpciones()}. Por defecto no hay iconos; las subclases pueden sobrescribirlo.
	 *
	 * @return nombres de los iconos (puede ser más corto que las opciones)
	 */
	protected String[] getIconos() {
		// Arreglo vacío: ninguna tarjeta tendrá icono
		return new String[0];
	}
}

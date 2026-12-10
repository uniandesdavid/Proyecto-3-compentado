// Paquete de los paneles de cada rol (socio, empleado, entrenador, administrador...).
package interfazgrafica.paneles;

// Component es la superclase de todos los elementos visuales.
import java.awt.Component;
// Font describe un tipo de letra.
import java.awt.Font;
// GridBagConstraints son las reglas de posición dentro de un GridBagLayout.
import java.awt.GridBagConstraints;
// GridBagLayout es un layout de cuadrícula flexible.
import java.awt.GridBagLayout;
// GridLayout reparte el panel en celdas iguales.
import java.awt.GridLayout;
// Insets guarda márgenes (arriba, izquierda, abajo, derecha).
import java.awt.Insets;
// ArrayList es una lista basada en arreglo que crece sola.
import java.util.ArrayList;
// List es la interfaz de listas ordenadas.
import java.util.List;

// JLabel muestra texto no editable.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

// Controlador común de todos los roles (superclase de los controladores concretos).
import controladores.ControladorRol;
// Componentes propios: colores, fuentes y tarjetas de opción.
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.Fuentes;
import interfazgrafica.componentes.TarjetaOpcion;
// Pantalla: superclase de las pantallas (formularios) que abre cada opción.
import interfazgrafica.pantallas.Pantalla;
// Ventana principal de la aplicación, que muestra las pantallas.
import interfazgrafica.principal.VentanaPrincipal;

/**
 * Panel base de cada rol: guarda las opciones del rol (cada una asociada a una {@link Pantalla}),
 * muestra la página de "Inicio" con bienvenida y tarjetas, y abre la pantalla de la opción elegida
 * en la {@link VentanaPrincipal}.
 * <p>
 * Rol en el diseño: vista. Une la ventana principal con el controlador del rol y con las pantallas.
 * Las subclases ({@link PanelParticipante}, {@link PanelUsuario}, {@link PanelSocio},
 * {@link PanelEmpleado}, {@link PanelEntrenador}, {@link PanelAdministrador}) solo dicen qué
 * opciones tienen, implementando {@link #crearOpciones()}.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> con un <b>método abstracto</b> ({@code crearOpciones})
 * que llama desde su constructor (patrón "método plantilla": el padre fija el proceso y cada hijo
 * aporta su parte); <b>herencia</b> de {@link JPanel}; atributos {@code protected} para las
 * subclases; <b>polimorfismo</b> ({@code controlador} es de tipo {@link ControladorRol} pero en
 * ejecución es el controlador concreto del rol).
 */
public abstract class PanelRol extends JPanel {

	/** Título del menú lateral de este rol (por ejemplo "Menu Administrador"). */
	private String tituloMenu;
	/** Ventana principal donde se muestran las pantallas; la usan las subclases. */
	protected VentanaPrincipal ventana;
	/** Controlador del rol; las subclases lo convierten (cast) a su controlador concreto. */
	protected ControladorRol controlador;
	/** Tarjetas de las opciones del rol, en el orden en que se agregaron. */
	private List<TarjetaOpcion> opcionesInicio;

	/**
	 * Configura el panel y crea las opciones del rol llamando a {@link #crearOpciones()}.
	 *
	 * @param ventana     ventana principal de la aplicación
	 * @param controlador controlador del rol que inició sesión
	 * @param tituloMenu  título del menú lateral
	 */
	public PanelRol(VentanaPrincipal ventana, ControladorRol controlador, String tituloMenu) {
		// Se guardan las referencias recibidas; this distingue los atributos de los parámetros.
		this.ventana = ventana;
		this.controlador = controlador;
		this.tituloMenu = tituloMenu;
		opcionesInicio = new ArrayList<>();
		// También se guardan como propiedades de cliente para que otras clases las lean sin getters.
		putClientProperty("controlador", controlador);
		putClientProperty("tituloMenu", this.tituloMenu);
		// Fondo gris claro común y márgenes internos.
		setBackground(Colores.FONDO);
		setBorder(new EmptyBorder(16, 22, 22, 22));
		// GridBagLayout personalizado (clase anónima): cada componente que se agrega va en la fila siguiente,
		// ocupando todo el ancho, igual que en Tarjeta.
		setLayout(new GridBagLayout() {
			/**
			 * Coloca cada componente agregado en una nueva fila de la columna 0, salvo que se den restricciones propias.
			 *
			 * @param componente    componente que se agrega
			 * @param restricciones restricciones dadas en {@code add}, o {@code null}
			 */
			@Override
			public void addLayoutComponent(Component componente, Object restricciones) {
				GridBagConstraints c = new GridBagConstraints();
				// Columna 0, fila siguiente (RELATIVE), se queda con el ancho sobrante y se estira a lo ancho.
				c.gridx = 0;
				c.gridy = GridBagConstraints.RELATIVE;
				c.weightx = 1;
				c.fill = GridBagConstraints.HORIZONTAL;
				// Pegado arriba a la izquierda, con 10 px de separación inferior.
				c.anchor = GridBagConstraints.NORTHWEST;
				c.insets = new Insets(0, 0, 10, 0);
				// Si llegaron GridBagConstraints propias se respetan; si no, se usan las de arriba.
				super.addLayoutComponent(componente, restricciones instanceof GridBagConstraints ? restricciones : c);
			}
		});
		// Llamada al método abstracto: por polimorfismo se ejecuta la versión de la subclase concreta.
		// Ojo: se ejecuta mientras aún se construye el objeto (antes de que termine el constructor de la subclase).
		crearOpciones();
	}

	/**
	 * Crea las opciones del rol llamando a {@link #agregarOpcion(String, String, Pantalla)}.
	 * Cada subclase la implementa; las que heredan de otro panel suelen llamar primero a {@code super.crearOpciones()}.
	 */
	protected abstract void crearOpciones();

	/**
	 * Registra una opción del rol: crea su tarjeta para la página de inicio y la asocia a la pantalla que la atiende.
	 *
	 * @param nombre      nombre visible de la opción (también se usa como clave para buscarla)
	 * @param descripcion texto de ayuda de la opción
	 * @param pantalla    pantalla que se abre al elegirla; debe tener un {@link Runnable} guardado con
	 *                    {@code putClientProperty(nombre, ...)} que la prepare
	 */
	protected void agregarOpcion(String nombre, String descripcion, Pantalla pantalla) {
		// Tarjeta pulsable: la lambda abre la opción por su nombre.
		TarjetaOpcion tarjeta = new TarjetaOpcion(nombre, descripcion, () -> abrirOpcion(nombre));
		// El nombre interno de la tarjeta sirve para encontrarla después.
		tarjeta.setName(nombre);
		// La tarjeta recuerda su pantalla, y la pantalla recuerda la descripción de la opción.
		tarjeta.putClientProperty("pantalla", pantalla);
		pantalla.putClientProperty("descripcion:" + nombre, descripcion);
		opcionesInicio.add(tarjeta);
	}

	/**
	 * Devuelve los nombres de las opciones para el menú lateral, empezando por "Inicio".
	 *
	 * @return arreglo con "Inicio" seguido de los nombres de las opciones
	 */
	public String[] getOpcionesMenu() {
		// Una posición más que opciones para "Inicio".
		String[] opciones = new String[opcionesInicio.size() + 1];
		opciones[0] = "Inicio";
		// Se copian los nombres corridos una posición (i + 1).
		for (int i = 0; i < opcionesInicio.size(); i++) {
			opciones[i + 1] = opcionesInicio.get(i).getName();
		}
		return opciones;
	}

	/**
	 * Construye la página de inicio: bienvenida, nombre de usuario, pregunta y tarjetas de opciones en dos columnas.
	 */
	public void mostrarInicio() {
		// Se quita todo lo anterior.
		removeAll();
		// El texto cambia un poco si el rol es administrador. getRol se llama sobre el controlador concreto (polimorfismo).
		boolean administrador = "Administrador".equals(controlador.getRol());
		// El nombre de usuario se guardó como propiedad "usuario" (puede no existir).
		Object usuario = getClientProperty("usuario");
		String nombre = usuario == null ? "" : usuario.toString();
		// Título de bienvenida; para el administrador, en negrita (deriveFont crea una copia con otro estilo).
		JLabel bienvenida = new JLabel(administrador ? "¡Bienvenido, administrador!" : "¡Bienvenido!");
		bienvenida.setFont(administrador ? Fuentes.TITULO.deriveFont(Font.BOLD) : Fuentes.TITULO);
		bienvenida.setForeground(Colores.TEXTO);
		// Línea con el nombre del usuario en gris.
		JLabel etiquetaUsuario = new JLabel((administrador ? "Usuario: " : "Usuario ") + nombre);
		etiquetaUsuario.setFont(Fuentes.SUBTITULO);
		etiquetaUsuario.setForeground(Colores.TEXTO_SECUNDARIO);
		// Pregunta que invita a elegir una opción.
		JLabel pregunta = new JLabel(administrador ? "¿Qué deseas gestionar hoy?" : "¿Qué deseas hacer hoy?");
		pregunta.setFont(new Font(Font.SANS_SERIF, administrador ? Font.BOLD : Font.PLAIN, 13));
		pregunta.setForeground(Colores.TEXTO);
		pregunta.setBorder(new EmptyBorder(8, 0, 2, 0));
		// Se agregan en orden; el layout las apila.
		add(bienvenida);
		add(etiquetaUsuario);
		add(pregunta);
		// Rejilla de dos columnas (filas ilimitadas) con 14 px de separación para las tarjetas.
		JPanel rejilla = new JPanel(new GridLayout(0, 2, 14, 14));
		rejilla.setOpaque(false);
		for (TarjetaOpcion tarjeta : opcionesInicio) {
			rejilla.add(tarjeta);
		}
		add(rejilla);
		// Recalcular y redibujar.
		revalidate();
		repaint();
	}

	/**
	 * Abre la opción indicada: "Inicio" muestra la página de inicio; cualquier otra busca su tarjeta,
	 * prepara su pantalla y la muestra en la ventana.
	 *
	 * @param nombre nombre de la opción elegida (desde el menú lateral o desde una tarjeta)
	 */
	public void abrirOpcion(String nombre) {
		// Caso especial: volver al inicio.
		if ("Inicio".equals(nombre)) {
			mostrarInicio();
			ventana.mostrarPantalla("Inicio", this);
			return;
		}
		// Se busca la tarjeta cuyo nombre coincida.
		for (TarjetaOpcion tarjeta : opcionesInicio) {
			if (nombre.equals(tarjeta.getName())) {
				// La pantalla se guardó como propiedad de la tarjeta; el cast la recupera con su tipo.
				Pantalla pantalla = (Pantalla) tarjeta.getClientProperty("pantalla");
				// Se limpia lo que hubiera de la vez anterior.
				pantalla.limpiar();
				// Se ejecuta el Runnable que la subclase guardó con el nombre de la opción (prepara el formulario).
				((Runnable) pantalla.getClientProperty(nombre)).run();
				// La ventana principal muestra esa pantalla.
				ventana.mostrarPantalla(nombre, pantalla);
				return;
			}
		}
	}

	/**
	 * Cierra la sesión del usuario delegando en la ventana principal.
	 */
	public void cerrarSesion() {
		ventana.cerrarSesion();
	}
}

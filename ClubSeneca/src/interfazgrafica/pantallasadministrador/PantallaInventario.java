package interfazgrafica.pantallasadministrador;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;

// Box trae componentes invisibles de relleno (espacios fijos)
import javax.swing.Box;
// JLabel muestra un texto fijo (una etiqueta)
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing
import javax.swing.JPanel;

// Controlador del administrador
import controladores.ControladorAdministrador;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;
// Clases del modelo de las tiendas: Articulo es la clase padre; ArticuloTienda, Bebida y Snack son sus subclases
import tiendas.Articulo;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import tiendas.Snack;

/**
 * Sección "Inventario" del administrador: consultar el inventario, mover unidades
 * entre ubicaciones, abastecer un artículo y agregar un artículo nuevo a la tienda
 * o a la cafetería.
 * <p>
 * Papel en el diseño: capa de interfaz; llama a los métodos de inventario de
 * {@link ControladorAdministrador}.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa
 * {@link #getOpciones()}. Al agregar un artículo usa polimorfismo: la variable es
 * del tipo padre {@link Articulo} y el objeto es de una de sus subclases.
 */
public class PantallaInventario extends PantallaAdministrador {

	/**
	 * Crea la sección y registra qué método abre cada opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaInventario(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Inventario");
		// Cada opción se asocia a un Runnable creado con una referencia a método (this::metodo)
		putClientProperty("Consultar inventario", (Runnable) this::mostrarConsultarInventario);
		putClientProperty("Mover artículo", (Runnable) this::mostrarMoverArticulo);
		putClientProperty("Abastecer", (Runnable) this::mostrarAbastecer);
		putClientProperty("Agregar artículo", (Runnable) this::mostrarAgregarArticulo);
	}

	/**
	 * Dibuja la opción de consultar inventario: solo un botón que muestra la tabla.
	 */
	public void mostrarConsultarInventario() {
		// Cambia el título heredado de Pantalla
		titulo = "Consultar inventario";
		Tarjeta formulario = new Tarjeta("Artículos");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Unidades por artículo y ubicación", formulario);
		// Panel transparente con un único botón; el ActionListener se escribe como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarInventario()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador el inventario y lo muestra como tabla.
	 */
	private void ejecutarConsultarInventario() {
		// consultarInventario no lanza excepciones; su texto con columnas " | " se dibuja como tabla
		mostrarResultado("Inventario", controlador.consultarInventario());
	}

	/**
	 * Dibuja el formulario para trasladar unidades de un artículo entre dos ubicaciones.
	 */
	public void mostrarMoverArticulo() {
		titulo = "Mover artículo";
		Tarjeta formulario = new Tarjeta("Movimiento");
		mostrarFormulario("Traslada unidades entre ubicaciones", formulario);
		// crearCampo agrega etiqueta + campo y lo guarda con la etiqueta como clave
		crearCampo("Artículo");
		crearCampo("Origen");
		crearCampo("Destino");
		crearCampo("Cantidad");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		// Hueco invisible de 10 px entre los botones
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Mover", e -> ejecutarMoverArticulo()));
		formulario.add(botones);
	}

	/**
	 * Lee el movimiento y pide al controlador que lo realice.
	 */
	private void ejecutarMoverArticulo() {
		try {
			String articulo = ((CampoTexto) getClientProperty("Artículo")).getText().trim();
			// leerEntero lanza NumberFormatException si la cantidad no es un entero
			int cantidad = leerEntero((CampoTexto) getClientProperty("Cantidad"));
			// Lanza ClubSenecaException si el artículo o las ubicaciones no existen o no hay unidades suficientes
			controlador.moverArticulo(articulo, ((CampoTexto) getClientProperty("Origen")).getText().trim(),
					((CampoTexto) getClientProperty("Destino")).getText().trim(), cantidad);
			mostrarExito("Artículo movido", "Las unidades fueron trasladadas.\nArtículo: " + articulo + "\nCantidad: " + cantidad);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Cantidad mal escrita
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para agregar unidades a un artículo de la tienda o de la cafetería.
	 */
	public void mostrarAbastecer() {
		titulo = "Abastecer";
		Tarjeta formulario = new Tarjeta("Abastecimiento");
		mostrarFormulario("Agrega unidades a un artículo", formulario);
		// Grupo de radio para elegir Tienda o Cafeteria; se guarda para leerlo luego
		formulario.add(new JLabel("Tienda o Cafeteria"));
		GrupoRadio tienda = new GrupoRadio(new String[] { "Tienda", "Cafeteria" });
		putClientProperty("Tienda o Cafeteria", tienda);
		formulario.add(tienda);
		crearCampo("Artículo");
		crearCampo("Cantidad");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Abastecer", e -> ejecutarAbastecer()));
		formulario.add(botones);
	}

	/**
	 * Lee el artículo y la cantidad y pide al controlador que abastezca.
	 */
	private void ejecutarAbastecer() {
		try {
			String articulo = ((CampoTexto) getClientProperty("Artículo")).getText().trim();
			int cantidad = leerEntero((CampoTexto) getClientProperty("Cantidad"));
			// getSeleccion devuelve "Tienda" o "Cafeteria"; lanza ClubSenecaException si el artículo no existe
			controlador.abastecer(((GrupoRadio) getClientProperty("Tienda o Cafeteria")).getSeleccion(), articulo, cantidad);
			mostrarExito("Artículo abastecido", "Se agregaron las unidades.\nArtículo: " + articulo + "\nCantidad: " + cantidad);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Cantidad mal escrita
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para registrar un artículo nuevo. Algunos campos solo
	 * aplican a cierto tipo de artículo, como indica su etiqueta.
	 */
	public void mostrarAgregarArticulo() {
		titulo = "Agregar artículo";
		Tarjeta formulario = new Tarjeta("Artículo");
		mostrarFormulario("Registra un artículo nuevo", formulario);
		// ¿Tienda o cafetería?
		formulario.add(new JLabel("Tienda o Cafeteria"));
		GrupoRadio tienda = new GrupoRadio(new String[] { "Tienda", "Cafeteria" });
		putClientProperty("Tienda o Cafeteria", tienda);
		formulario.add(tienda);
		// Campos comunes y el de la tienda
		crearCampo("Nombre");
		crearCampo("Precio");
		crearCampo("Categoría (tienda)");
		// Si es de cafetería: ¿bebida o snack?
		formulario.add(new JLabel("Bebida o Snack (cafetería)"));
		GrupoRadio clase = new GrupoRadio(new String[] { "Bebida", "Snack" });
		putClientProperty("Bebida o Snack", clase);
		formulario.add(clase);
		// Si es bebida: ¿es caliente?
		formulario.add(new JLabel("¿Es caliente? (bebida)"));
		GrupoRadio caliente = new GrupoRadio(new String[] { "No", "Sí" });
		putClientProperty("¿Es caliente?", caliente);
		formulario.add(caliente);
		// Si es snack: sus alérgenos
		crearCampo("Alérgenos (snack, separados por coma)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Agregar", e -> ejecutarAgregarArticulo()));
		formulario.add(botones);
	}

	/**
	 * Crea el artículo del tipo adecuado y pide al controlador que lo agregue
	 * (con disponibilidad 0).
	 */
	private void ejecutarAgregarArticulo() {
		try {
			String tienda = ((GrupoRadio) getClientProperty("Tienda o Cafeteria")).getSeleccion();
			String nombre = ((CampoTexto) getClientProperty("Nombre")).getText().trim();
			// leerDecimal acepta coma o punto decimal
			float precio = leerDecimal((CampoTexto) getClientProperty("Precio"));
			// Variable del tipo padre: podrá guardar cualquiera de las subclases (polimorfismo)
			Articulo articulo;
			if (tienda.equals("Tienda")) {
				// Artículo de tienda con su categoría
				articulo = new ArticuloTienda(nombre, precio, ((CampoTexto) getClientProperty("Categoría (tienda)")).getText().trim());
			} else if (((GrupoRadio) getClientProperty("Bebida o Snack")).getSeleccion().equals("Bebida")) {
				// Bebida: el tercer argumento es true si se marcó "Sí" en "¿Es caliente?"
				articulo = new Bebida(nombre, precio, ((GrupoRadio) getClientProperty("¿Es caliente?")).getSeleccion().equals("Sí"));
			} else {
				// Snack con su lista de alérgenos separada por comas
				articulo = new Snack(nombre, precio, leerLista((CampoTexto) getClientProperty("Alérgenos (snack, separados por coma)")));
			}
			// Lanza ClubSenecaException si el artículo ya existe o sus datos no son válidos
			controlador.agregarArticulo(tienda, articulo);
			mostrarExito("Artículo agregado", "Artículo agregado con disponibilidad 0; use Abastecer para agregar unidades\nArtículo: " + nombre);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Precio mal escrito
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Opciones de la sección (implementa el método abstracto de PantallaAdministrador).
	 *
	 * @return nombres de las opciones
	 */
	@Override
	protected String[] getOpciones() {
		return new String[] { "Consultar inventario", "Mover artículo", "Abastecer", "Agregar artículo" };
	}
}

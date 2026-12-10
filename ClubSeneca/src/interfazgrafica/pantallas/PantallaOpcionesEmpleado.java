package interfazgrafica.pantallas;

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

// Controlador del rol empleado: recibe las peticiones de esta pantalla
import controladores.ControladorEmpleado;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.SelectorHoras;
import interfazgrafica.componentes.Tarjeta;
// Panel del rol que contiene a esta pantalla
import interfazgrafica.paneles.PanelRol;
// Clases del modelo de las tiendas: Articulo es la clase padre; ArticuloTienda, Bebida y Snack son sus subclases
import tiendas.Articulo;
import tiendas.ArticuloTienda;
import tiendas.Bebida;
import tiendas.Snack;

/**
 * Pantalla con las opciones propias de un empleado del club: compartir su código
 * de descuento, solicitar un cambio de turno y sugerir un artículo nuevo.
 * <p>
 * Papel en el diseño: capa de interfaz. Cada opción tiene un método
 * {@code mostrarXxx} que dibuja el formulario y otro {@code ejecutarXxx} que lee
 * los campos, llama al {@link ControladorEmpleado} y muestra el éxito o el error.
 * <p>
 * Quién la usa: la crea {@code PanelEmpleado}, que registra cada
 * {@code mostrarXxx} como {@code Runnable} para abrirlo desde el menú.
 * <p>
 * Conceptos de POO: hereda de {@link Pantalla}. Al sugerir un artículo usa
 * polimorfismo: la variable es de tipo {@link Articulo} (la clase padre) pero el
 * objeto creado es un {@link ArticuloTienda}, una {@link Bebida} o un {@link Snack}.
 */
public class PantallaOpcionesEmpleado extends Pantalla {

	/** Controlador del empleado que ha iniciado sesión. */
	private ControladorEmpleado controlador;

	/**
	 * Crea la pantalla de opciones del empleado.
	 *
	 * @param panel       panel del rol que la contiene
	 * @param controlador controlador del empleado
	 */
	public PantallaOpcionesEmpleado(PanelRol panel, ControladorEmpleado controlador) {
		// Llama al constructor de Pantalla con el título inicial "Empleado"
		super(panel, "Empleado");
		this.controlador = controlador;
	}

	/**
	 * Dibuja el formulario para compartir el código de descuento con un socio.
	 */
	public void mostrarCompartirCodigoDescuento() {
		// Cambia el título heredado de Pantalla
		titulo = "Compartir código de descuento";
		Tarjeta formulario = new Tarjeta("Socio");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Comparte tu código de tienda con un socio", formulario);
		// Campo de texto con su etiqueta; se guarda con putClientProperty usando la etiqueta como clave
		crearCampo("Username del socio");
		// Panel transparente con los botones alineados a la izquierda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Cada botón recibe un ActionListener escrito como lambda: se ejecuta al hacer clic
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		// Hueco invisible de 10 px entre los botones
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Compartir", e -> ejecutarCompartirCodigoDescuento()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que comparta el código de descuento con el socio escrito.
	 */
	private void ejecutarCompartirCodigoDescuento() {
		try {
			// Recupera el campo guardado (cast de Object a CampoTexto) y lee su texto sin espacios sobrantes
			String socio = ((CampoTexto) getClientProperty("Username del socio")).getText().trim();
			// El controlador lanza una ClubSenecaException si el socio no existe, por ejemplo
			controlador.compartirCodigoDescuento(socio);
			// Diálogo de éxito; tras cerrarlo se limpia el formulario
			mostrarExito("Código compartido", "Tu código de descuento fue compartido.\nSocio: " + socio);
		} catch (ClubSenecaException e) {
			// Error del modelo propagado por el controlador: se muestra en un DialogoError
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para solicitar un cambio de turno en una fecha.
	 */
	public void mostrarSolicitarCambioTurno() {
		titulo = "Solicitar cambio de turno";
		Tarjeta formulario = new Tarjeta("Turno nuevo");
		mostrarFormulario("Indica el nuevo turno para la fecha", formulario);
		crearCampo("Fecha (yyyy-MM-dd)");
		// Etiqueta y selector de horas (componente propio con una casilla por hora del día)
		formulario.add(new JLabel("Horas del turno nuevo (0-23)"));
		SelectorHoras horas = new SelectorHoras();
		// Se guarda para leerlo luego en ejecutarSolicitarCambioTurno
		putClientProperty("Horas del turno nuevo (0-23)", horas);
		formulario.add(horas);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Enviar solicitud", e -> ejecutarSolicitarCambioTurno()));
		formulario.add(botones);
	}

	/**
	 * Lee la fecha y las horas elegidas y pide al controlador la solicitud de cambio de turno.
	 */
	private void ejecutarSolicitarCambioTurno() {
		try {
			// leerFecha convierte el texto en LocalDate (puede lanzar DateTimeParseException);
			// getHorario devuelve un Boolean[] donde cada posición indica si esa hora está marcada
			controlador.solicitarCambioTurno(leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)")),
					((SelectorHoras) getClientProperty("Horas del turno nuevo (0-23)")).getHorario());
			mostrarExito("Solicitud enviada", "Tu solicitud de cambio de turno quedó pendiente de aprobación.");
		} catch (ClubSenecaException e) {
			// Regla del club incumplida (por ejemplo, fecha pasada): diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha mal escrita: DateTimeParseException es subclase de DateTimeException, por eso se captura aquí
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para sugerir un artículo nuevo para la tienda o la cafetería.
	 * Algunos campos solo se usan según el tipo de artículo (indicado en su etiqueta).
	 */
	public void mostrarSugerirArticulo() {
		titulo = "Sugerir artículo";
		Tarjeta formulario = new Tarjeta("Artículo sugerido");
		mostrarFormulario("Propón un artículo nuevo para la tienda o la cafetería", formulario);
		// Grupo de radio para elegir Tienda o Cafeteria; se guarda para leerlo luego
		formulario.add(new JLabel("Tienda o Cafeteria"));
		GrupoRadio tienda = new GrupoRadio(new String[] { "Tienda", "Cafeteria" });
		putClientProperty("Tienda o Cafeteria", tienda);
		formulario.add(tienda);
		// Campos comunes (nombre y precio) y el propio de la tienda (categoría)
		crearCampo("Nombre");
		crearCampo("Precio");
		crearCampo("Categoría (tienda)");
		// Si es de cafetería: elegir si es Bebida o Snack
		formulario.add(new JLabel("Bebida o Snack (cafetería)"));
		GrupoRadio clase = new GrupoRadio(new String[] { "Bebida", "Snack" });
		putClientProperty("Bebida o Snack", clase);
		formulario.add(clase);
		// Si es bebida: indicar si es caliente
		formulario.add(new JLabel("¿Es caliente? (bebida)"));
		GrupoRadio caliente = new GrupoRadio(new String[] { "No", "Sí" });
		putClientProperty("¿Es caliente?", caliente);
		formulario.add(caliente);
		// Si es snack: su lista de alérgenos
		crearCampo("Alérgenos (snack, separados por coma)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Sugerir", e -> ejecutarSugerirArticulo()));
		formulario.add(botones);
	}

	/**
	 * Crea el artículo del tipo adecuado con los datos del formulario y se lo pasa al
	 * controlador como sugerencia pendiente de revisión.
	 */
	private void ejecutarSugerirArticulo() {
		try {
			// getSeleccion devuelve el texto de la opción marcada en el grupo de radio
			String tienda = ((GrupoRadio) getClientProperty("Tienda o Cafeteria")).getSeleccion();
			String nombre = ((CampoTexto) getClientProperty("Nombre")).getText().trim();
			// leerDecimal acepta coma o punto y lanza NumberFormatException si no es un número
			float precio = leerDecimal((CampoTexto) getClientProperty("Precio"));
			// Variable del tipo de la clase padre: podrá guardar cualquiera de sus subclases (polimorfismo)
			Articulo articulo;
			if (tienda.equals("Tienda")) {
				// Artículo de tienda: nombre, precio y categoría
				articulo = new ArticuloTienda(nombre, precio, ((CampoTexto) getClientProperty("Categoría (tienda)")).getText().trim());
			} else if (((GrupoRadio) getClientProperty("Bebida o Snack")).getSeleccion().equals("Bebida")) {
				// Bebida de cafetería: el tercer argumento es true si se marcó "Sí" en "¿Es caliente?"
				articulo = new Bebida(nombre, precio, ((GrupoRadio) getClientProperty("¿Es caliente?")).getSeleccion().equals("Sí"));
			} else {
				// Snack de cafetería: los alérgenos se leen como lista separada por comas
				articulo = new Snack(nombre, precio, leerLista((CampoTexto) getClientProperty("Alérgenos (snack, separados por coma)")));
			}
			// El controlador registra la sugerencia; lanza ClubSenecaException si los datos no son válidos
			controlador.sugerirArticulo(tienda, articulo);
			mostrarExito("Sugerencia enviada", "Tu sugerencia quedó pendiente de revisión.\nArtículo: " + nombre);
		} catch (ClubSenecaException e) {
			// Error del modelo (por ejemplo, precio negativo o artículo repetido): diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Precio mal escrito: diálogo de error de formato
			mostrarErrorFormato(e.getMessage());
		}
	}
}

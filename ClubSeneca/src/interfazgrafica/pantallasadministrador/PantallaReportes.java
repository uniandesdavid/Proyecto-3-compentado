package interfazgrafica.pantallasadministrador;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;
// LocalDate representa una fecha sin hora
import java.time.LocalDate;

// Box trae componentes invisibles de relleno (espacios fijos)
import javax.swing.Box;
// JPanel es un contenedor genérico de Swing
import javax.swing.JPanel;

// Controlador del administrador
import controladores.ControladorAdministrador;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;

/**
 * Sección "Reportes" del administrador: generar reportes (ventas, deportivo o
 * asistencia), consultar el historial de actividades y registrar el pago de la
 * mensualidad de un socio.
 * <p>
 * Papel en el diseño: capa de interfaz; llama a {@link ControladorAdministrador}
 * y muestra el texto que devuelve como tabla con {@code mostrarResultado}.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}, que además abre
 * {@link #mostrarGenerarReporte()} y {@link #mostrarConsultarHistorial()} desde
 * la sección de torneos (por eso esos métodos son públicos).
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa
 * {@link #getOpciones()}.
 */
public class PantallaReportes extends PantallaAdministrador {

	/**
	 * Crea la sección y registra qué método abre cada opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaReportes(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Reportes");
		// Cada opción se asocia a un Runnable creado con una referencia a método (this::metodo)
		putClientProperty("Generar reporte", (Runnable) this::mostrarGenerarReporte);
		putClientProperty("Consultar historial", (Runnable) this::mostrarConsultarHistorial);
		putClientProperty("Registrar pago de mensualidad", (Runnable) this::mostrarRegistrarPagoMensualidad);
	}

	/**
	 * Dibuja el formulario para generar un reporte. Algunos campos solo aplican a
	 * ciertos tipos de reporte, como se indica en su etiqueta.
	 */
	public void mostrarGenerarReporte() {
		// Cambia el título heredado de Pantalla
		titulo = "Generar reporte";
		Tarjeta formulario = new Tarjeta("Parámetros");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Ventas, deportivo o asistencia", formulario);
		// crearSeleccion agrega una etiqueta y un JComboBox (lista desplegable) con las opciones
		crearSeleccion("Tipo de reporte", new String[] { "ventas", "deportivo", "asistencia" });
		crearSeleccion("Rubro (ventas)", new String[] { "todos", "tienda", "cafeteria", "mensualidades" });
		crearSeleccion("Periodo (ventas)", new String[] { "diario", "semanal", "mensual" });
		// crearCampo agrega una etiqueta y un campo de texto
		crearCampo("Filtro (deportivo: id de competencia, deporte, equipo o vacío)");
		crearCampo("Fecha de inicio (yyyy-MM-dd)");
		crearCampo("Fecha de fin (yyyy-MM-dd; deportivo o asistencia)");
		// Panel transparente de botones; cada botón recibe un ActionListener escrito como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Generar", e -> ejecutarGenerarReporte()));
		formulario.add(botones);
	}

	/**
	 * Lee los parámetros, calcula el rango de fechas y pide el reporte al controlador.
	 * En ventas el rango sale del periodo; en los demás tipos se usa la fecha de fin escrita.
	 */
	private void ejecutarGenerarReporte() {
		try {
			// getSeleccion devuelve el texto de la opción elegida en el JComboBox
			String tipo = ((CampoSeleccion) getClientProperty("Tipo de reporte")).getSeleccion();
			LocalDate inicio = leerFecha((CampoTexto) getClientProperty("Fecha de inicio (yyyy-MM-dd)"));
			// Variable que se asignará en una de las dos ramas del if
			String reporte;
			if (tipo.equals("ventas")) {
				String rubro = ((CampoSeleccion) getClientProperty("Rubro (ventas)")).getSeleccion();
				String periodo = ((CampoSeleccion) getClientProperty("Periodo (ventas)")).getSeleccion();
				// Switch expression (Java 14+): devuelve un valor según el caso, con flechas y sin break.
				// plusDays(6) suma 6 días (una semana desde el inicio);
				// withDayOfMonth(lengthOfMonth()) da el último día del mes de la fecha de inicio;
				// default: periodo diario, el fin es el mismo día
				LocalDate fin = switch (periodo) {
				case "semanal" -> inicio.plusDays(6);
				case "mensual" -> inicio.withDayOfMonth(inicio.lengthOfMonth());
				default -> inicio;
				};
				// En el periodo mensual el inicio se mueve al día 1 del mes (LocalDate es inmutable: se reasigna)
				if (periodo.equals("mensual")) {
					inicio = inicio.withDayOfMonth(1);
				}
				reporte = controlador.generarReporte(tipo, rubro, inicio, fin);
			} else {
				// Ternario: el filtro solo se usa en el reporte deportivo; en asistencia se pasa ""
				String filtro = tipo.equals("deportivo")
						? ((CampoTexto) getClientProperty("Filtro (deportivo: id de competencia, deporte, equipo o vacío)")).getText().trim()
						: "";
				// Aquí la fecha de fin se lee del formulario
				reporte = controlador.generarReporte(tipo, filtro, inicio,
						leerFecha((CampoTexto) getClientProperty("Fecha de fin (yyyy-MM-dd; deportivo o asistencia)")));
			}
			// Dibuja el reporte como tabla (o texto) debajo del formulario
			mostrarResultado("Resultados", reporte);
		} catch (ClubSenecaException e) {
			// Error del modelo (por ejemplo, fechas invertidas o filtro inexistente): diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha mal escrita
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para consultar el historial de partidos, entrenamientos y reservas.
	 */
	public void mostrarConsultarHistorial() {
		titulo = "Consultar historial";
		Tarjeta formulario = new Tarjeta("Búsqueda");
		mostrarFormulario("Partidos, entrenamientos y reservas", formulario);
		crearSeleccion("Tipo (partidos, entrenamientos, reservas, todo)", new String[] { "partidos", "entrenamientos", "reservas", "todo" });
		crearCampo("Inicio (yyyy-MM-dd)");
		crearCampo("Fin (yyyy-MM-dd)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarHistorial()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador el historial del tipo y rango de fechas elegidos y lo muestra.
	 */
	private void ejecutarConsultarHistorial() {
		try {
			// Una sola sentencia: lee el tipo y las dos fechas, llama al controlador y muestra su texto
			mostrarResultado("Resultados",
					controlador.consultarHistorial(((CampoSeleccion) getClientProperty("Tipo (partidos, entrenamientos, reservas, todo)")).getSeleccion(),
							leerFecha((CampoTexto) getClientProperty("Inicio (yyyy-MM-dd)")),
							leerFecha((CampoTexto) getClientProperty("Fin (yyyy-MM-dd)"))));
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fechas mal escritas
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para registrar el pago de la mensualidad de un socio.
	 */
	public void mostrarRegistrarPagoMensualidad() {
		titulo = "Registrar pago de mensualidad";
		Tarjeta formulario = new Tarjeta("Pago");
		mostrarFormulario("Pago de un socio", formulario);
		crearCampo("Username del socio");
		crearCampo("Valor");
		crearCampo("Fecha (yyyy-MM-dd)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar pago", e -> ejecutarRegistrarPagoMensualidad()));
		formulario.add(botones);
	}

	/**
	 * Lee el pago y pide al controlador que lo registre.
	 */
	private void ejecutarRegistrarPagoMensualidad() {
		try {
			String socio = ((CampoTexto) getClientProperty("Username del socio")).getText().trim();
			// leerDecimal acepta coma o punto decimal
			float valor = leerDecimal((CampoTexto) getClientProperty("Valor"));
			// Lanza ClubSenecaException si el socio no existe o el valor no es válido
			controlador.registrarPagoMensualidad(socio, valor, leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)")));
			// String.format("%.0f", valor) escribe el valor sin decimales
			mostrarExito("Pago registrado", "El pago de la mensualidad quedó registrado.\nSocio: " + socio + "\nValor: $" + String.format("%.0f", valor));
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Valor o fecha mal escritos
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
		return new String[] { "Generar reporte", "Consultar historial", "Registrar pago de mensualidad" };
	}
}

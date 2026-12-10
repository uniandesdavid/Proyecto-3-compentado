package interfazgrafica.pantallasadministrador;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;
// List es la interfaz general de las listas ordenadas
import java.util.List;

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
// Clase del modelo de instalaciones; aquí solo se usa su método estático para escribir horas como texto
import instalaciones.Instalacion;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.SelectorHoras;
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;
// Clase del modelo que representa una solicitud de cambio de turno de un empleado
import usuarios.SolicitudCambioTurno;

/**
 * Sección "Gestionar turnos" del administrador: asignar el turno de un empleado y
 * consultar y resolver (aprobar o rechazar) las solicitudes de cambio de turno.
 * <p>
 * Papel en el diseño: capa de interfaz; llama a los métodos de turnos de
 * {@link ControladorAdministrador}.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa
 * {@link #getOpciones()}. Recibe del controlador objetos del modelo
 * ({@link SolicitudCambioTurno}) y usa sus getters para armar la tabla.
 */
public class PantallaTurnos extends PantallaAdministrador {

	/**
	 * Crea la sección y registra qué método abre cada opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaTurnos(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Gestionar turnos");
		// Cada opción se asocia a un Runnable creado con una referencia a método (this::metodo).
		// Las dos últimas opciones abren el mismo formulario: lista las solicitudes y permite resolverlas
		putClientProperty("Asignar turno", (Runnable) this::mostrarAsignarTurno);
		putClientProperty("Consultar solicitudes de cambio de turno", (Runnable) this::mostrarSolicitudesCambioTurno);
		putClientProperty("Resolver cambio de turno", (Runnable) this::mostrarSolicitudesCambioTurno);
	}

	/**
	 * Dibuja el formulario para asignar un turno a un empleado en una fecha.
	 */
	public void mostrarAsignarTurno() {
		// Cambia el título heredado de Pantalla
		titulo = "Asignar turno";
		Tarjeta formulario = new Tarjeta("Turno");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Define las horas de un empleado", formulario);
		crearCampo("Username del empleado");
		crearCampo("Fecha (yyyy-MM-dd)");
		// Selector de horas (una casilla por hora); se guarda para leerlo luego
		formulario.add(new JLabel("Horas del turno"));
		SelectorHoras horas = new SelectorHoras();
		putClientProperty("Horas del turno", horas);
		formulario.add(horas);
		// Panel transparente de botones; cada botón recibe un ActionListener escrito como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Asignar turno", e -> ejecutarAsignarTurno()));
		formulario.add(botones);
	}

	/**
	 * Lee el formulario y pide al controlador que asigne el turno.
	 */
	private void ejecutarAsignarTurno() {
		try {
			String empleado = ((CampoTexto) getClientProperty("Username del empleado")).getText().trim();
			// leerFecha convierte el texto en LocalDate; getHorario devuelve un Boolean[] con las horas marcadas
			controlador.asignarTurno(empleado, leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)")),
					((SelectorHoras) getClientProperty("Horas del turno")).getHorario());
			mostrarExito("Turno asignado", "El turno quedó asignado.\nEmpleado: " + empleado);
		} catch (ClubSenecaException e) {
			// Empleado inexistente u otra regla del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha mal escrita
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para resolver una solicitud de cambio de turno y, debajo,
	 * la tabla de solicitudes pendientes.
	 */
	public void mostrarSolicitudesCambioTurno() {
		titulo = "Solicitudes de cambio de turno";
		Tarjeta formulario = new Tarjeta("Resolver solicitud");
		mostrarFormulario("Consulta y resuelve las solicitudes pendientes", formulario);
		crearCampo("Id de la solicitud");
		// Grupo de radio con la decisión
		formulario.add(new JLabel("¿Aprobar la solicitud?"));
		GrupoRadio decision = new GrupoRadio(new String[] { "Aprobar", "Rechazar" });
		putClientProperty("¿Aprobar la solicitud?", decision);
		formulario.add(decision);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Lambda de varias líneas: limpiar() también quita la tabla, así que después se vuelve a consultar
		botones.add(new BotonSecundario("Limpiar", e -> {
			limpiar();
			ejecutarConsultarSolicitudesCambioTurno();
		}));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Resolver", e -> ejecutarResolverCambioTurno()));
		formulario.add(botones);
		// Muestra la tabla de solicitudes nada más abrir la opción
		ejecutarConsultarSolicitudesCambioTurno();
	}

	/**
	 * Consulta las solicitudes pendientes y las muestra en una tabla, o un aviso de
	 * estado vacío si no hay ninguna.
	 */
	private void ejecutarConsultarSolicitudesCambioTurno() {
		// El controlador devuelve la lista de objetos del modelo (no lanza excepciones)
		List<SolicitudCambioTurno> solicitudes = controlador.consultarSolicitudesCambioTurno();
		if (solicitudes.isEmpty()) {
			mostrarEstadoVacio("No hay solicitudes pendientes", "Las solicitudes de los empleados aparecerán aquí.");
			// return termina el método aquí
			return;
		}
		// StringBuilder arma el texto de la tabla: primero el encabezado con columnas separadas por " | "
		StringBuilder texto = new StringBuilder("Solicitud | Empleado | Fecha | Horas\n");
		for (SolicitudCambioTurno solicitud : solicitudes) {
			// Una fila por solicitud: id, "usuario (tipo de empleado)", fecha y horas.
			// Instalacion.horasComoTexto es un método estático que convierte el arreglo de horas en un texto legible
			texto.append(solicitud.getIdSolicitud()).append(" | ").append(solicitud.getEmpleado().getUsername()).append(" (")
					.append(solicitud.getEmpleado().getTipo()).append(") | ").append(solicitud.getFecha()).append(" | ")
					.append(Instalacion.horasComoTexto(solicitud.getTurno())).append("\n");
		}
		// mostrarResultado detecta las columnas y lo dibuja como tabla
		mostrarResultado("Solicitudes pendientes", texto.toString());
	}

	/**
	 * Aprueba o rechaza la solicitud escrita y vuelve a mostrar la tabla actualizada.
	 */
	private void ejecutarResolverCambioTurno() {
		try {
			String idSolicitud = ((CampoTexto) getClientProperty("Id de la solicitud")).getText().trim();
			// true si se marcó "Aprobar"
			boolean aprobar = ((GrupoRadio) getClientProperty("¿Aprobar la solicitud?")).getSeleccion().equals("Aprobar");
			// El controlador devuelve un Boolean (objeto) con el resultado; lanza excepción si la solicitud no existe
			Boolean aprobada = controlador.resolverCambioTurno(idSolicitud, aprobar);
			// Boolean.TRUE.equals(aprobada) es true solo si aprobada es TRUE (y no falla si fuera null)
			mostrarExito(Boolean.TRUE.equals(aprobada) ? "Solicitud aprobada" : "Solicitud rechazada",
					"La solicitud fue resuelta.\nSolicitud: " + idSolicitud);
			// mostrarExito limpió la pantalla; se vuelve a dibujar la tabla sin la solicitud resuelta
			ejecutarConsultarSolicitudesCambioTurno();
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Opciones de la sección (implementa el método abstracto de PantallaAdministrador).
	 *
	 * @return nombres de las opciones
	 */
	@Override
	protected String[] getOpciones() {
		return new String[] { "Asignar turno", "Consultar solicitudes de cambio de turno", "Resolver cambio de turno" };
	}
}

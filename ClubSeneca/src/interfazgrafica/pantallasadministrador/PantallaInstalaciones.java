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
import interfazgrafica.componentes.BotonDestructivo;
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.SelectorHoras;
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;

/**
 * Sección "Instalaciones" del administrador: agregar una instalación, fijar el
 * máximo de instalaciones de un tipo usadas a la vez, eliminar una instalación y
 * cambiar su horario en una fecha.
 * <p>
 * Papel en el diseño: capa de interfaz; llama a los métodos de instalaciones de
 * {@link ControladorAdministrador}.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa
 * {@link #getOpciones()}.
 */
public class PantallaInstalaciones extends PantallaAdministrador {

	/**
	 * Crea la sección y registra qué método abre cada opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaInstalaciones(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Instalaciones");
		// Cada opción se asocia a un Runnable creado con una referencia a método (this::metodo)
		putClientProperty("Agregar instalación", (Runnable) this::mostrarAgregarInstalacion);
		putClientProperty("Máximo de instalaciones simultáneas", (Runnable) this::mostrarMaximoInstalacionesSimultaneas);
		putClientProperty("Eliminar instalación", (Runnable) this::mostrarEliminarInstalacion);
		putClientProperty("Cambiar horario de instalación", (Runnable) this::mostrarCambiarHorarioInstalacion);
	}

	/**
	 * Dibuja el formulario para agregar una instalación.
	 */
	public void mostrarAgregarInstalacion() {
		// Cambia el título heredado de Pantalla
		titulo = "Agregar instalación";
		Tarjeta formulario = new Tarjeta("Instalación");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Crea una cancha o salón", formulario);
		crearCampo("Tipo (tenis, padel, mesa, grupal)");
		crearCampo("Jugadores que admite");
		// Grupo de radio Sí/No; se guarda para leerlo luego
		formulario.add(new JLabel("¿Es techada?"));
		GrupoRadio techada = new GrupoRadio(new String[] { "Sí", "No" });
		putClientProperty("¿Es techada?", techada);
		formulario.add(techada);
		// Panel transparente de botones; cada botón recibe un ActionListener escrito como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Agregar", e -> ejecutarAgregarInstalacion()));
		formulario.add(botones);
	}

	/**
	 * Lee el formulario y pide al controlador que agregue la instalación.
	 */
	private void ejecutarAgregarInstalacion() {
		try {
			String tipo = ((CampoTexto) getClientProperty("Tipo (tenis, padel, mesa, grupal)")).getText().trim();
			// leerEntero convierte la capacidad; el tercer argumento es true si se marcó "Sí"
			controlador.agregarInstalacion(tipo, leerEntero((CampoTexto) getClientProperty("Jugadores que admite")),
					((GrupoRadio) getClientProperty("¿Es techada?")).getSeleccion().equals("Sí"));
			mostrarExito("Instalación agregada", "La instalación quedó registrada.\nTipo: " + tipo);
		} catch (ClubSenecaException e) {
			// Tipo inválido u otra regla del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// La capacidad no es un número entero
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para fijar cuántas instalaciones de un tipo pueden usarse a la vez.
	 */
	public void mostrarMaximoInstalacionesSimultaneas() {
		titulo = "Máximo de instalaciones simultáneas";
		Tarjeta formulario = new Tarjeta("Límite");
		mostrarFormulario("Límite por tipo de instalación", formulario);
		crearCampo("Tipo");
		crearCampo("Máximo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Guardar", e -> ejecutarSetMaximoInstalacionesSimultaneas()));
		formulario.add(botones);
	}

	/**
	 * Lee el tipo y el máximo y se los pasa al controlador.
	 */
	private void ejecutarSetMaximoInstalacionesSimultaneas() {
		try {
			String tipo = ((CampoTexto) getClientProperty("Tipo")).getText().trim();
			int maximo = leerEntero((CampoTexto) getClientProperty("Máximo"));
			// Lanza ClubSenecaException si el tipo no existe o el máximo no es válido
			controlador.setMaximoInstalacionesSimultaneas(tipo, maximo);
			mostrarExito("Máximo actualizado", "El límite quedó actualizado.\nTipo: " + tipo + "\nMáximo: " + maximo);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// El máximo no es un número entero
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para eliminar una instalación.
	 */
	public void mostrarEliminarInstalacion() {
		titulo = "Eliminar instalación";
		Tarjeta formulario = new Tarjeta("Instalación");
		mostrarFormulario("Retira una instalación sin reservas futuras", formulario);
		crearCampo("Id de la instalación");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		// Botón destructivo (color de alerta) porque la acción borra datos
		botones.add(new BotonDestructivo("Eliminar", e -> ejecutarEliminarInstalacion()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que elimine la instalación escrita.
	 */
	private void ejecutarEliminarInstalacion() {
		try {
			String idInstalacion = ((CampoTexto) getClientProperty("Id de la instalación")).getText().trim();
			// Lanza ClubSenecaException si no existe o tiene reservas futuras
			controlador.eliminarInstalacion(idInstalacion);
			mostrarExito("Instalación eliminada", "La instalación fue retirada.\nInstalación: " + idInstalacion);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para cambiar las horas abiertas de una instalación en una fecha.
	 */
	public void mostrarCambiarHorarioInstalacion() {
		titulo = "Cambiar horario de instalación";
		Tarjeta formulario = new Tarjeta("Horario");
		mostrarFormulario("Define las horas abiertas de una fecha", formulario);
		crearCampo("Id de la instalación");
		crearCampo("Fecha (yyyy-MM-dd)");
		// Selector de horas (una casilla por hora); se guarda para leerlo luego
		formulario.add(new JLabel("Horas abiertas"));
		SelectorHoras horas = new SelectorHoras();
		putClientProperty("Horas abiertas", horas);
		formulario.add(horas);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Guardar horario", e -> ejecutarCambiarHorarioInstalacion()));
		formulario.add(botones);
	}

	/**
	 * Lee la fecha y las horas y pide al controlador que cambie el horario.
	 */
	private void ejecutarCambiarHorarioInstalacion() {
		try {
			String idInstalacion = ((CampoTexto) getClientProperty("Id de la instalación")).getText().trim();
			// leerFecha convierte el texto en LocalDate; getHorario devuelve un Boolean[] con las horas marcadas
			controlador.cambiarHorarioInstalacion(idInstalacion, leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)")),
					((SelectorHoras) getClientProperty("Horas abiertas")).getHorario());
			mostrarExito("Horario actualizado", "El horario de la instalación quedó actualizado.\nInstalación: " + idInstalacion);
		} catch (ClubSenecaException e) {
			// Instalación inexistente o con reservas en horas que se cierran: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha mal escrita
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
		return new String[] { "Agregar instalación", "Máximo de instalaciones simultáneas", "Eliminar instalación",
				"Cambiar horario de instalación" };
	}
}

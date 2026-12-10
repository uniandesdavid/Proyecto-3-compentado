package interfazgrafica.pantallas;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;
// LocalDate representa una fecha sin hora
import java.time.LocalDate;

// Box trae componentes invisibles de relleno (espacios fijos)
import javax.swing.Box;
// JLabel muestra un texto fijo (una etiqueta)
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing
import javax.swing.JPanel;

// Controlador del rol entrenador: recibe las peticiones sobre sesiones de entrenamiento
import controladores.ControladorEntrenador;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
// Panel del rol que contiene a esta pantalla
import interfazgrafica.paneles.PanelRol;

/**
 * Pantalla de las sesiones de entrenamiento de un entrenador: crear una sesión,
 * registrar la asistencia de un jugador y registrar su evaluación.
 * <p>
 * Papel en el diseño: capa de interfaz. Cada opción tiene un método
 * {@code mostrarXxx} que dibuja el formulario y otro {@code ejecutarXxx} que lee
 * los campos, llama al {@link ControladorEntrenador} y muestra el éxito o el error.
 * <p>
 * Quién la usa: la crea {@code PanelEntrenador}, que registra cada
 * {@code mostrarXxx} como {@code Runnable} con {@code putClientProperty}.
 * <p>
 * Conceptos de POO: hereda de {@link Pantalla} y reutiliza sus métodos protegidos.
 */
public class PantallaSesionesEntrenador extends Pantalla {

	/** Controlador del entrenador que ha iniciado sesión. */
	private ControladorEntrenador controlador;

	/**
	 * Crea la pantalla de sesiones.
	 *
	 * @param panel       panel del rol que la contiene
	 * @param controlador controlador del entrenador
	 */
	public PantallaSesionesEntrenador(PanelRol panel, ControladorEntrenador controlador) {
		// Llama al constructor de Pantalla con el título inicial "Sesiones"
		super(panel, "Sesiones");
		this.controlador = controlador;
	}

	/**
	 * Dibuja el formulario para crear una sesión de entrenamiento para un equipo o
	 * para jugadores de deportes de raqueta.
	 */
	public void mostrarCrearSesionEntrenamiento() {
		// Cambia el título heredado de Pantalla
		titulo = "Crear sesión de entrenamiento";
		Tarjeta formulario = new Tarjeta("Sesión");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Convoca a un equipo o a jugadores de raqueta", formulario);
		// Grupo de radio para el tipo de sesión; se guarda para leerlo luego
		formulario.add(new JLabel("Tipo"));
		GrupoRadio tipo = new GrupoRadio(new String[] { "Equipo", "Raqueta" });
		putClientProperty("Tipo", tipo);
		formulario.add(tipo);
		// crearCampo agrega etiqueta + campo y lo guarda con la etiqueta como clave
		crearCampo("Id de la instalación");
		crearCampo("Id del equipo convocado o ids de los jugadores (coma)");
		crearCampo("Fecha");
		crearCampo("Hora de inicio (0-23)");
		crearCampo("Duración (minutos)");
		// Panel transparente de botones alineados a la izquierda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Cada botón recibe un ActionListener escrito como lambda
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		// Hueco invisible de 10 px entre los botones
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear sesión", e -> ejecutarCrearSesionEntrenamiento()));
		formulario.add(botones);
	}

	/**
	 * Lee el formulario y pide al controlador que cree la sesión de entrenamiento.
	 */
	private void ejecutarCrearSesionEntrenamiento() {
		try {
			// toLowerCase pasa "Equipo"/"Raqueta" a minúsculas, como lo espera el controlador
			String tipo = ((GrupoRadio) getClientProperty("Tipo")).getSeleccion().toLowerCase();
			// leerFecha y leerEntero convierten el texto y lanzan excepción si el formato es incorrecto
			LocalDate fecha = leerFecha((CampoTexto) getClientProperty("Fecha"));
			int horaInicio = leerEntero((CampoTexto) getClientProperty("Hora de inicio (0-23)"));
			int duracion = leerEntero((CampoTexto) getClientProperty("Duración (minutos)"));
			// Un solo id de equipo o varios ids de jugadores separados por coma
			String[] convocados = leerLista((CampoTexto) getClientProperty("Id del equipo convocado o ids de los jugadores (coma)"));
			String idInstalacion = ((CampoTexto) getClientProperty("Id de la instalación")).getText().trim();
			// El controlador crea la sesión; lanza ClubSenecaException si la instalación está ocupada, el equipo no existe, etc.
			controlador.crearSesionEntrenamiento(tipo, fecha, horaInicio, duracion, idInstalacion, convocados);
			// Mensaje de éxito con varias líneas de detalle (separadas por \n)
			mostrarExito("Sesión creada", "La sesión de entrenamiento quedó programada.\nFecha: " + fecha + "\nHora de inicio: " + horaInicio
					+ "\nInstalación: " + idInstalacion);
		} catch (ClubSenecaException e) {
			// Error del modelo propagado por el controlador: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha, hora o duración mal escritas
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para registrar la asistencia de un jugador a una sesión.
	 */
	public void mostrarRegistrarAsistencia() {
		titulo = "Registrar asistencia";
		Tarjeta formulario = new Tarjeta("Asistencia");
		mostrarFormulario("Marca la asistencia de un jugador convocado", formulario);
		crearCampo("Id de la sesión");
		crearCampo("Id del jugador");
		// Grupo de radio con los tres estados posibles de asistencia
		formulario.add(new JLabel("Estado"));
		GrupoRadio estado = new GrupoRadio(new String[] { "Asistió", "Llegó tarde", "Faltó" });
		putClientProperty("Estado", estado);
		formulario.add(estado);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarAsistencia()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que registre la asistencia del jugador.
	 */
	private void ejecutarRegistrarAsistencia() {
		try {
			String idSesion = ((CampoTexto) getClientProperty("Id de la sesión")).getText().trim();
			String idJugador = ((CampoTexto) getClientProperty("Id del jugador")).getText().trim();
			// Estado en minúsculas: "asistió", "llegó tarde" o "faltó"
			String estado = ((GrupoRadio) getClientProperty("Estado")).getSeleccion().toLowerCase();
			// Lanza ClubSenecaException si la sesión no existe o el jugador no estaba convocado
			controlador.registrarAsistencia(idSesion, idJugador, estado);
			mostrarExito("Asistencia registrada", "La asistencia quedó registrada.\nJugador: " + idJugador + "\nEstado: " + estado);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para evaluar a un jugador que asistió a una sesión.
	 */
	public void mostrarRegistrarEvaluacion() {
		titulo = "Registrar evaluación";
		Tarjeta formulario = new Tarjeta("Evaluación");
		mostrarFormulario("Evalúa a un jugador que asistió a la sesión", formulario);
		crearCampo("Id de la sesión");
		crearCampo("Id del jugador");
		crearCampo("Evaluación (1 a 5)");
		crearCampo("Comentario");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarEvaluacion()));
		formulario.add(botones);
	}

	/**
	 * Lee la evaluación y el comentario y se los pasa al controlador.
	 */
	private void ejecutarRegistrarEvaluacion() {
		try {
			String idSesion = ((CampoTexto) getClientProperty("Id de la sesión")).getText().trim();
			String idJugador = ((CampoTexto) getClientProperty("Id del jugador")).getText().trim();
			// La nota se lee como entero; el rango 1 a 5 lo valida el modelo
			int evaluacion = leerEntero((CampoTexto) getClientProperty("Evaluación (1 a 5)"));
			// Lanza ClubSenecaException si la nota está fuera de rango o el jugador no asistió
			controlador.registrarEvaluacion(idSesion, idJugador, evaluacion, ((CampoTexto) getClientProperty("Comentario")).getText().trim());
			mostrarExito("Evaluación registrada", "La evaluación quedó registrada.\nJugador: " + idJugador + "\nEvaluación: " + evaluacion);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// La evaluación no es un número entero
			mostrarErrorFormato(e.getMessage());
		}
	}
}

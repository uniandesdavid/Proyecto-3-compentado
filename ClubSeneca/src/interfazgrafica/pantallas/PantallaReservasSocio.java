package interfazgrafica.pantallas;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;
// ArrayList es una lista basada en un arreglo que crece sola
import java.util.ArrayList;
// List es la interfaz general de las listas ordenadas
import java.util.List;

// Box trae componentes invisibles de relleno (espacios fijos)
import javax.swing.Box;
// JLabel muestra un texto fijo (una etiqueta)
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing
import javax.swing.JPanel;

// Controlador del rol socio: recibe las peticiones de reservas y partidos de práctica
import controladores.ControladorSocio;
// Clases del modelo de estadísticas: Estadistica es la clase padre y las otras dos sus subclases por disciplina
import estadisticas.Estadistica;
import estadisticas.EstadisticaTenisMesa;
import estadisticas.EstadisticaTenisPadel;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonDestructivo;
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
// Panel del rol que contiene a esta pantalla
import interfazgrafica.paneles.PanelRol;

/**
 * Pantalla de las reservas de un socio: consultar disponibilidad de instalaciones,
 * reservar una instalación para un partido de práctica, cancelar una reserva y
 * registrar el resultado de un partido de práctica.
 * <p>
 * Papel en el diseño: capa de interfaz. Cada opción tiene un método
 * {@code mostrarXxx} que dibuja el formulario y otro {@code ejecutarXxx} que lee
 * los campos, llama al {@link ControladorSocio} y muestra el resultado o el error.
 * <p>
 * Quién la usa: la crea {@code PanelSocio}, que registra cada {@code mostrarXxx}
 * como {@code Runnable} con {@code putClientProperty} para abrirlo desde el menú.
 * <p>
 * Conceptos de POO: hereda de {@link Pantalla}; al registrar un resultado usa
 * polimorfismo, guardando objetos {@link EstadisticaTenisMesa} y
 * {@link EstadisticaTenisPadel} en una lista del tipo padre {@link Estadistica}.
 */
public class PantallaReservasSocio extends Pantalla {

	/** Controlador del socio que ha iniciado sesión. */
	private ControladorSocio controlador;

	/**
	 * Crea la pantalla de reservas.
	 *
	 * @param panel       panel del rol que la contiene
	 * @param controlador controlador del socio
	 */
	public PantallaReservasSocio(PanelRol panel, ControladorSocio controlador) {
		// Llama al constructor de Pantalla con el título inicial "Reservas"
		super(panel, "Reservas");
		this.controlador = controlador;
	}

	/**
	 * Dibuja el formulario para consultar las horas libres de un tipo de instalación en una fecha.
	 */
	public void mostrarConsultarDisponibilidadInstalaciones() {
		// Cambia el título heredado de Pantalla
		titulo = "Consultar disponibilidad de instalaciones";
		Tarjeta formulario = new Tarjeta("Búsqueda");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Revisa las horas libres de una instalación", formulario);
		// crearCampo agrega etiqueta + campo y lo guarda con la etiqueta como clave
		crearCampo("Tipo (tenis, padel, mesa, grupal)");
		crearCampo("Fecha (yyyy-MM-dd)");
		// Panel transparente de botones alineados a la izquierda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Los botones reciben un ActionListener escrito como lambda que se ejecuta al hacer clic
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		// Hueco invisible de 10 px entre los botones
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarDisponibilidadInstalaciones()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador la disponibilidad y la muestra debajo del formulario.
	 */
	private void ejecutarConsultarDisponibilidadInstalaciones() {
		// Recupera los campos guardados (getClientProperty devuelve Object, por eso el cast)
		CampoTexto campoTipo = (CampoTexto) getClientProperty("Tipo (tenis, padel, mesa, grupal)");
		CampoTexto campoFecha = (CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)");
		try {
			// leerFecha convierte el texto en LocalDate; el controlador devuelve un texto con la disponibilidad
			// y mostrarResultado lo dibuja como tabla si tiene columnas separadas por " | "
			mostrarResultado("Disponibilidad", controlador.consultarDisponibilidadInstalaciones(campoTipo.getText().trim(), leerFecha(campoFecha)));
		} catch (NumberFormatException | DateTimeException e) {
			// Solo puede fallar el formato de la fecha (esta consulta del controlador no lanza ClubSenecaException)
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para reservar una instalación para un partido de práctica.
	 */
	public void mostrarReservarInstalacion() {
		titulo = "Reservar instalación";
		Tarjeta formulario = new Tarjeta("Reserva");
		mostrarFormulario("Reserva para un partido de práctica", formulario);
		crearCampo("Id de la instalación");
		crearCampo("Fecha (yyyy-MM-dd)");
		// Las horas se escriben como lista con rangos, por ejemplo 8-11,14
		crearCampo("Horas (ej. 8-11,14)");
		// Grupo de radio para elegir la modalidad; se guarda para leerlo en ejecutarReservarInstalacion
		formulario.add(new JLabel("Modalidad"));
		GrupoRadio modalidad = new GrupoRadio(new String[] { "Sencillos", "Dobles" });
		putClientProperty("Modalidad", modalidad);
		formulario.add(modalidad);
		// Ids de los jugadores de cada lado, separados por coma
		crearCampo("Ids jugadores equipo 1");
		crearCampo("Ids jugadores equipo 2");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Reservar", e -> ejecutarReservarInstalacion()));
		formulario.add(botones);
	}

	/**
	 * Lee el formulario y pide al controlador que cree la reserva.
	 */
	private void ejecutarReservarInstalacion() {
		try {
			String idInstalacion = ((CampoTexto) getClientProperty("Id de la instalación")).getText().trim();
			// Llamada al controlador con todos los datos convertidos:
			// leerFecha -> LocalDate, leerEnteros -> int[] con las horas (expandiendo rangos),
			// toLowerCase pasa la modalidad a minúsculas ("sencillos"/"dobles") como la espera el modelo,
			// leerLista -> String[] con los ids de cada equipo
			controlador.reservarInstalacion(idInstalacion, leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)")),
					leerEnteros((CampoTexto) getClientProperty("Horas (ej. 8-11,14)")),
					((GrupoRadio) getClientProperty("Modalidad")).getSeleccion().toLowerCase(),
					leerLista((CampoTexto) getClientProperty("Ids jugadores equipo 1")),
					leerLista((CampoTexto) getClientProperty("Ids jugadores equipo 2")));
			mostrarExito("Reserva creada", "La reserva quedó registrada.\nInstalación: " + idInstalacion);
		} catch (ClubSenecaException e) {
			// Instalación ocupada, inexistente, jugadores inválidos...: el modelo lanza la excepción y se muestra en un DialogoError
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Fecha u horas mal escritas
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para cancelar una reserva.
	 */
	public void mostrarCancelarReserva() {
		titulo = "Cancelar reserva";
		Tarjeta formulario = new Tarjeta("Reserva");
		mostrarFormulario("Libera una reserva que ya no usarás", formulario);
		crearCampo("Id de la reserva");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		// BotonDestructivo es un botón de color de alerta: indica una acción que borra o cancela algo
		botones.add(new BotonDestructivo("Cancelar reserva", e -> ejecutarCancelarReserva()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que cancele la reserva escrita.
	 */
	private void ejecutarCancelarReserva() {
		try {
			String idReserva = ((CampoTexto) getClientProperty("Id de la reserva")).getText().trim();
			// Lanza ClubSenecaException si la reserva no existe o no es del socio
			controlador.cancelarReserva(idReserva);
			mostrarExito("Reserva cancelada", "La reserva fue cancelada.\nReserva: " + idReserva);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para registrar las estadísticas de cada jugador en un partido de práctica.
	 * Cada campo numérico lleva un valor por jugador, en el mismo orden que los ids.
	 */
	public void mostrarRegistrarResultadoPartidoPractica() {
		titulo = "Registrar resultado de partido de práctica";
		Tarjeta formulario = new Tarjeta("Partido");
		mostrarFormulario("Estadísticas por jugador", formulario);
		crearCampo("Id del partido");
		// Grupo de radio para la disciplina; según ella se crea un tipo de estadística u otro
		formulario.add(new JLabel("Disciplina"));
		GrupoRadio disciplina = new GrupoRadio(new String[] { "Tenis", "Padel", "Mesa" });
		putClientProperty("Disciplina", disciplina);
		formulario.add(disciplina);
		crearCampo("Ids de los jugadores (separados por coma)");
		crearCampo("Sets ganados (uno por jugador)");
		crearCampo("Games ganados o puntos totales en mesa (uno por jugador)");
		// Aces y errores no forzados solo se usan en tenis y pádel
		crearCampo("Aces (uno por jugador, tenis o padel)");
		crearCampo("Errores no forzados (uno por jugador, tenis o padel)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar resultado", e -> ejecutarRegistrarResultadoPartidoPractica()));
		formulario.add(botones);
	}

	/**
	 * Lee las estadísticas de cada jugador, comprueba que haya un valor por jugador en
	 * cada campo, crea los objetos de estadística y se los pasa al controlador.
	 */
	private void ejecutarRegistrarResultadoPartidoPractica() {
		try {
			String idPartido = ((CampoTexto) getClientProperty("Id del partido")).getText().trim();
			// true si la disciplina elegida es tenis de mesa
			boolean mesa = ((GrupoRadio) getClientProperty("Disciplina")).getSeleccion().equals("Mesa");
			String[] jugadores = leerLista((CampoTexto) getClientProperty("Ids de los jugadores (separados por coma)"));
			// leerEnteros convierte cada lista de números en un int[]
			int[] sets = leerEnteros((CampoTexto) getClientProperty("Sets ganados (uno por jugador)"));
			int[] games = leerEnteros((CampoTexto) getClientProperty("Games ganados o puntos totales en mesa (uno por jugador)"));
			// Ternario: en mesa no hay aces ni errores, así que se crea un arreglo de ceros del tamaño
			// del número de jugadores (new int[n] se llena con 0); si no, se leen del campo
			int[] aces = mesa ? new int[jugadores.length] : leerEnteros((CampoTexto) getClientProperty("Aces (uno por jugador, tenis o padel)"));
			int[] errores = mesa ? new int[jugadores.length]
					: leerEnteros((CampoTexto) getClientProperty("Errores no forzados (uno por jugador, tenis o padel)"));
			// Validación de la interfaz: todos los arreglos deben tener un valor por jugador
			if (sets.length != jugadores.length || games.length != jugadores.length || aces.length != jugadores.length
					|| errores.length != jugadores.length) {
				mostrarErrorFormato("Debe escribir un valor por cada jugador en cada campo");
				// return termina el método sin llamar al controlador
				return;
			}
			// Lista del tipo padre Estadistica: puede guardar objetos de cualquiera de sus subclases (polimorfismo)
			List<Estadistica> estadisticas = new ArrayList<>();
			for (int i = 0; i < jugadores.length; i++) {
				// Ternario que elige la subclase: EstadisticaTenisMesa (sets y puntos) o
				// EstadisticaTenisPadel (sets, games, aces y errores no forzados)
				estadisticas.add(mesa ? new EstadisticaTenisMesa(jugadores[i], sets[i], games[i])
						: new EstadisticaTenisPadel(jugadores[i], sets[i], games[i], aces[i], errores[i]));
			}
			// El controlador registra el resultado; lanza ClubSenecaException si el partido no existe o los datos no cuadran
			controlador.registrarResultadoPartidoPractica(idPartido, estadisticas);
			mostrarExito("Resultado registrado", "El resultado del partido quedó registrado.\nPartido: " + idPartido);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Algún número mal escrito
			mostrarErrorFormato(e.getMessage());
		}
	}
}

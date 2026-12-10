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
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;
// Clases del modelo de jugadores: Jugador es la clase abstracta padre y las otras dos sus subclases
import jugadores.Jugador;
import jugadores.JugadorConjunto;
import jugadores.JugadorIndividual;
// Clases del modelo de usuarios: Usuario es la clase padre y las demás sus subclases (un tipo por rol)
import usuarios.Administrador;
import usuarios.Entrenador;
import usuarios.Fisioterapeuta;
import usuarios.Socio;
import usuarios.Usuario;

/**
 * Sección "Equipos y jugadores" del administrador: registrar usuarios, crear y dar
 * de baja equipos, y crear y dar de baja jugadores.
 * <p>
 * Papel en el diseño: capa de interfaz. Para registrar usuarios y crear jugadores
 * la pantalla construye el objeto del modelo con los datos del formulario y se lo
 * entrega al {@link ControladorAdministrador}, que lo valida y lo guarda.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa
 * {@link #getOpciones()}. Usa polimorfismo: variables del tipo padre
 * ({@link Usuario}, {@link Jugador}) que guardan objetos de sus subclases.
 */
public class PantallaEquiposJugadores extends PantallaAdministrador {

	/**
	 * Crea la sección y registra qué método abre cada opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaEquiposJugadores(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Equipos y jugadores");
		// Cada opción se asocia a un Runnable creado con una referencia a método (this::metodo)
		putClientProperty("Registrar usuario", (Runnable) this::mostrarRegistrarUsuario);
		putClientProperty("Crear equipo", (Runnable) this::mostrarCrearEquipo);
		putClientProperty("Dar de baja equipo", (Runnable) this::mostrarDarDeBajaEquipo);
		putClientProperty("Crear jugador", (Runnable) this::mostrarCrearJugador);
		putClientProperty("Dar de baja jugador", (Runnable) this::mostrarDarDeBajaJugador);
	}

	/**
	 * Dibuja el formulario para registrar un usuario de cualquier rol. Algunos campos
	 * solo aplican a ciertos roles, como indica su etiqueta.
	 */
	public void mostrarRegistrarUsuario() {
		// Cambia el título heredado de Pantalla
		titulo = "Registrar usuario";
		Tarjeta formulario = new Tarjeta("Datos del usuario");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Crea un socio, entrenador, fisioterapeuta o administrador", formulario);
		// Grupo de radio con el rol del usuario; se guarda para leerlo luego
		formulario.add(new JLabel("Tipo"));
		GrupoRadio tipo = new GrupoRadio(new String[] { "Socio", "Entrenador", "Fisioterapeuta", "Administrador" });
		putClientProperty("Tipo", tipo);
		formulario.add(tipo);
		// crearCampo agrega etiqueta + campo y lo guarda con la etiqueta como clave
		crearCampo("Username");
		crearCampo("Password");
		crearCampo("Nombre (socio)");
		crearCampo("Edad (socio)");
		crearCampo("Código de descuento de tienda (entrenador o fisioterapeuta)");
		// Panel transparente de botones; cada botón recibe un ActionListener escrito como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarUsuario()));
		formulario.add(botones);
	}

	/**
	 * Crea el usuario del rol elegido y pide al controlador que lo registre.
	 */
	private void ejecutarRegistrarUsuario() {
		try {
			String tipo = ((GrupoRadio) getClientProperty("Tipo")).getSeleccion();
			String username = ((CampoTexto) getClientProperty("Username")).getText().trim();
			// La contraseña no se recorta con trim: los espacios forman parte de ella
			String password = ((CampoTexto) getClientProperty("Password")).getText();
			String codigo = ((CampoTexto) getClientProperty("Código de descuento de tienda (entrenador o fisioterapeuta)")).getText().trim();
			// Switch expression: según el rol devuelve un objeto de una subclase distinta de Usuario (polimorfismo).
			// Para el socio, la edad se valida como entero con leerEntero y String.valueOf la vuelve a texto,
			// porque el constructor de Socio la recibe como String
			Usuario usuario = switch (tipo) {
			case "Socio" -> new Socio(username, password, ((CampoTexto) getClientProperty("Nombre (socio)")).getText().trim(),
					String.valueOf(leerEntero((CampoTexto) getClientProperty("Edad (socio)"))));
			case "Entrenador" -> new Entrenador(username, password, codigo);
			case "Fisioterapeuta" -> new Fisioterapeuta(username, password, codigo);
			default -> new Administrador(username, password);
			};
			// Lanza ClubSenecaException si el username ya existe o algún dato no es válido
			controlador.registrarUsuario(usuario);
			mostrarExito("Usuario registrado", "El usuario quedó registrado.\nUsername: " + username + "\nTipo: " + tipo);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Edad mal escrita
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para crear un equipo de un deporte de conjunto.
	 */
	public void mostrarCrearEquipo() {
		titulo = "Crear equipo";
		Tarjeta formulario = new Tarjeta("Datos del equipo");
		mostrarFormulario("Crea un equipo de conjunto", formulario);
		crearCampo("Nombre");
		crearCampo("Deporte (Fútbol, Baloncesto, Voleibol)");
		crearCampo("Categoría (Sub-13, Sub-15, Sub-17, Mayores)");
		crearCampo("Cupo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear equipo", e -> ejecutarCrearEquipo()));
		formulario.add(botones);
	}

	/**
	 * Lee los datos del equipo y pide al controlador que lo cree.
	 */
	private void ejecutarCrearEquipo() {
		try {
			String nombre = ((CampoTexto) getClientProperty("Nombre")).getText().trim();
			// El cupo se lee como entero; deporte y categoría los valida el modelo
			controlador.crearEquipo(nombre, ((CampoTexto) getClientProperty("Deporte (Fútbol, Baloncesto, Voleibol)")).getText().trim(),
					((CampoTexto) getClientProperty("Categoría (Sub-13, Sub-15, Sub-17, Mayores)")).getText().trim(),
					leerEntero((CampoTexto) getClientProperty("Cupo")));
			mostrarExito("Equipo creado", "El equipo quedó registrado.\nNombre: " + nombre);
		} catch (ClubSenecaException e) {
			// Deporte o categoría inválidos, nombre repetido...: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Cupo mal escrito
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para dar de baja un equipo.
	 */
	public void mostrarDarDeBajaEquipo() {
		titulo = "Dar de baja equipo";
		Tarjeta formulario = new Tarjeta("Equipo");
		mostrarFormulario("Retira un equipo del club", formulario);
		crearCampo("Id del equipo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		// Botón destructivo (color de alerta) porque la acción retira datos
		botones.add(new BotonDestructivo("Dar de baja", e -> ejecutarDarDeBajaEquipo()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que dé de baja el equipo escrito.
	 */
	private void ejecutarDarDeBajaEquipo() {
		try {
			String idEquipo = ((CampoTexto) getClientProperty("Id del equipo")).getText().trim();
			// Lanza ClubSenecaException si el equipo no existe
			controlador.darDeBajaEquipo(idEquipo);
			mostrarExito("Equipo dado de baja", "El equipo fue retirado del club.\nEquipo: " + idEquipo);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para crear un jugador asociado a un socio. Los campos
	 * marcados "(conjunto)" solo se usan para jugadores de equipo.
	 */
	public void mostrarCrearJugador() {
		titulo = "Crear jugador";
		Tarjeta formulario = new Tarjeta("Jugador");
		mostrarFormulario("Asocia un jugador a un socio", formulario);
		crearCampo("Username del socio");
		// Grupo de radio: jugador de deporte individual (raqueta) o de conjunto (equipo)
		formulario.add(new JLabel("Tipo"));
		GrupoRadio tipo = new GrupoRadio(new String[] { "Individual", "Conjunto" });
		putClientProperty("Tipo", tipo);
		formulario.add(tipo);
		// Campos del jugador individual
		crearCampo("Disciplina (tenis, padel, tenis de mesa)");
		crearCampo("Nivel (Principiante, Intermedio, Avanzado)");
		crearCampo("ELO inicial");
		// Campos del jugador de conjunto
		crearCampo("Posición (conjunto)");
		crearCampo("Camiseta (conjunto)");
		crearCampo("Id del equipo (conjunto)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear jugador", e -> ejecutarCrearJugador()));
		formulario.add(botones);
	}

	/**
	 * Crea el jugador del tipo elegido y pide al controlador que lo asocie al socio.
	 */
	private void ejecutarCrearJugador() {
		try {
			String usernameSocio = ((CampoTexto) getClientProperty("Username del socio")).getText().trim();
			// Variable del tipo abstracto Jugador: guardará un JugadorIndividual o un JugadorConjunto
			Jugador jugador;
			if (((GrupoRadio) getClientProperty("Tipo")).getSeleccion().equals("Individual")) {
				// Los dos primeros argumentos (id del jugador y usuario) van en null: los completa el controlador.
				// El ELO se lee como decimal
				jugador = new JugadorIndividual(null, null, ((CampoTexto) getClientProperty("Disciplina (tenis, padel, tenis de mesa)")).getText().trim(),
						((CampoTexto) getClientProperty("Nivel (Principiante, Intermedio, Avanzado)")).getText().trim(),
						leerDecimal((CampoTexto) getClientProperty("ELO inicial")));
			} else {
				// Jugador de conjunto: posición, número de camiseta (entero), id del equipo y deporte vacío ("")
				jugador = new JugadorConjunto(null, null, ((CampoTexto) getClientProperty("Posición (conjunto)")).getText().trim(),
						leerEntero((CampoTexto) getClientProperty("Camiseta (conjunto)")),
						((CampoTexto) getClientProperty("Id del equipo (conjunto)")).getText().trim(), "");
			}
			// Lanza ClubSenecaException si el socio o el equipo no existen o los datos no son válidos
			controlador.crearJugador(usernameSocio, jugador);
			mostrarExito("Jugador creado", "El jugador quedó asociado al socio.\nSocio: " + usernameSocio);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// ELO o camiseta mal escritos
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para dar de baja un jugador.
	 */
	public void mostrarDarDeBajaJugador() {
		titulo = "Dar de baja jugador";
		Tarjeta formulario = new Tarjeta("Jugador");
		mostrarFormulario("Retira un jugador", formulario);
		crearCampo("Id del jugador");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonDestructivo("Dar de baja", e -> ejecutarDarDeBajaJugador()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que dé de baja el jugador escrito.
	 */
	private void ejecutarDarDeBajaJugador() {
		try {
			String idJugador = ((CampoTexto) getClientProperty("Id del jugador")).getText().trim();
			// Lanza ClubSenecaException si el jugador no existe
			controlador.darDeBajaJugador(idJugador);
			mostrarExito("Jugador dado de baja", "El jugador fue retirado.\nJugador: " + idJugador);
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
		return new String[] { "Registrar usuario", "Crear equipo", "Dar de baja equipo", "Crear jugador", "Dar de baja jugador" };
	}
}

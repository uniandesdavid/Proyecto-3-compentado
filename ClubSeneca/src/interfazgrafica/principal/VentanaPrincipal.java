package interfazgrafica.principal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import controladores.ControladorEmpleado;
import controladores.ControladorEntrenador;
import controladores.ControladorParticipante;
import controladores.ControladorRol;
import controladores.ControladorSocio;
import excepciones.ClubSenecaException;
import excepciones.CredencialesInvalidasException;
import excepciones.PersistenciaException;
import interfazgrafica.acceso.PanelCrearCuenta;
import interfazgrafica.acceso.PanelLogin;
import interfazgrafica.componentes.BarraLateral;
import interfazgrafica.componentes.BarraSuperior;
import interfazgrafica.componentes.DialogoError;
import interfazgrafica.componentes.DialogoExito;
import interfazgrafica.paneles.PanelAdministrador;
import interfazgrafica.paneles.PanelEmpleado;
import interfazgrafica.paneles.PanelEntrenador;
import interfazgrafica.paneles.PanelParticipante;
import interfazgrafica.paneles.PanelRol;
import interfazgrafica.paneles.PanelSocio;
import usuarios.Usuario;

public class VentanaPrincipal extends JFrame {

	private String titulo;
	private boolean permiteRegistro;
	private String[] rolesPermitidos;
	private CentralClubSeneca central;
	private PanelRol panelActual;
	private BarraLateral barraLateral;
	private BarraSuperior barraSuperior;
	private PanelContenido contenido;
	private PanelCrearCuenta crearCuenta;
	private PanelLogin login;

	public VentanaPrincipal(CentralClubSeneca central, String titulo, boolean permiteRegistro, String[] rolesPermitidos) {
		super(titulo);
		this.central = central;
		this.titulo = titulo;
		this.permiteRegistro = permiteRegistro;
		this.rolesPermitidos = rolesPermitidos == null ? new String[0] : rolesPermitidos;
		barraSuperior = new BarraSuperior();
		login = new PanelLogin(this, this.permiteRegistro);
		if (this.permiteRegistro) {
			crearCuenta = new PanelCrearCuenta(this);
		}
		barraLateral = new BarraLateral();
		contenido = new PanelContenido();
		setLayout(new BorderLayout());
		add(barraSuperior, BorderLayout.NORTH);
		add(barraLateral, BorderLayout.WEST);
		add(contenido, BorderLayout.CENTER);
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				guardarInformacion();
				dispose();
			}
		});
		setTitle(this.titulo);
		setSize(new Dimension(820, 760));
		setMinimumSize(new Dimension(820, 520));
		setLocationRelativeTo(null);
	}

	public void iniciar() {
		try {
			central.cargarInformacion();
		} catch (PersistenciaException e) {
			mostrarError(e);
			dispose();
			return;
		}
		mostrarLogin();
		setVisible(true);
	}

	public void mostrarLogin() {
		login.limpiar();
		barraSuperior.setVisible(false);
		barraLateral.setVisible(false);
		contenido.agregar("Login", login);
		contenido.mostrar("Login");
	}

	public void mostrarCrearCuenta() {
		if (crearCuenta == null) {
			return;
		}
		crearCuenta.limpiar();
		contenido.agregar("Crear cuenta", crearCuenta);
		contenido.mostrar("Crear cuenta");
	}

	public void iniciarSesion(String username, String password) {
		try {
			ControladorRol controlador = central.iniciarSesion(username, password);
			String rol = controlador.getRol();
			boolean permitido = esRolPermitido(rol);
			if (permitido) {
				PanelRol panel = crearPanelRol(controlador);
				panelActual = panel;
				Usuario usuario = central.getUsuarioActual();
				String nombre = usuario.getUsername();
				barraSuperior.setUsuario(nombre);
				panel.putClientProperty("usuario", nombre);
				String[] opciones = panel.getOpcionesMenu();
				barraLateral.setMenu("Menu " + rol, opciones, panel::abrirOpcion);
				barraLateral.setAlCerrarSesion(panel::cerrarSesion);
				barraSuperior.setVisible(true);
				barraLateral.setVisible(true);
				panel.mostrarInicio();
				mostrarPantalla("Inicio", panel);
			} else {
				new DialogoError(this, "Error", "Error: este programa es solo para " + String.join(", ", rolesPermitidos)).mostrar();
				login.limpiar();
			}
		} catch (CredencialesInvalidasException e) {
			mostrarError(e);
		}
	}

	public void registrarse(String tipo, String nombre, String login, String password) {
		try {
			if (tipo.equalsIgnoreCase("estudiante")) {
				central.registrarEstudianteNoSocio(nombre, login, password);
			} else {
				central.registrarPersonaExterna(nombre, login, password);
			}
			new DialogoExito(this, "Registro exitoso", "Tu cuenta fue creada correctamente. Ya puedes iniciar sesión.",
					new String[] { "Usuario: " + login, "Tipo: " + (tipo.equalsIgnoreCase("estudiante") ? "Estudiante" : "Externo") })
					.mostrar();
			mostrarLogin();
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	public void cerrarSesion() {
		ControladorRol controlador = panelActual == null ? null : (ControladorRol) panelActual.getClientProperty("controlador");
		try {
			if (controlador != null) {
				controlador.cerrarSesion();
			}
		} catch (PersistenciaException e) {
			mostrarError(e);
		}
		barraLateral.limpiar();
		contenido.quitarTodo();
		panelActual = null;
		mostrarLogin();
	}

	public void mostrarPantalla(String nombre, JPanel pantalla) {
		contenido.agregar(nombre, pantalla);
		contenido.mostrar(nombre);
		barraLateral.marcarActiva(nombre);
	}

	public void guardarInformacion() {
		try {
			central.guardarInformacion();
		} catch (PersistenciaException e) {
			mostrarError(e);
		}
	}

	public void mostrarError(ClubSenecaException error) {
		new DialogoError(this, "Error", error.getMessage()).mostrar();
	}

	private PanelRol crearPanelRol(ControladorRol controlador) {
		return switch (controlador.getRol()) {
		case "Administrador" -> new PanelAdministrador(this, (ControladorAdministrador) controlador);
		case "Socio" -> new PanelSocio(this, (ControladorSocio) controlador);
		case "Entrenador" -> new PanelEntrenador(this, (ControladorEntrenador) controlador);
		case "Participante" -> new PanelParticipante(this, (ControladorParticipante) controlador);
		default -> new PanelEmpleado(this, (ControladorEmpleado) controlador);
		};
	}

	private boolean esRolPermitido(String rol) {
		if (rolesPermitidos.length == 0) {
			return true;
		}
		for (String permitido : rolesPermitidos) {
			if (permitido.equals(rol)) {
				return true;
			}
		}
		return false;
	}
}

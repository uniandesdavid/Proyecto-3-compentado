package interfazgrafica.pantallasadministrador;

import java.awt.FlowLayout;
import java.time.DateTimeException;
import java.time.LocalDate;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import controladores.ControladorAdministrador;
import excepciones.ClubSenecaException;
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.paneles.PanelAdministrador;

public class PantallaTorneosAdministrador extends PantallaAdministrador {

	public PantallaTorneosAdministrador(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Gestionar torneos");
		putClientProperty("Crear torneos", (Runnable) this::mostrarCrearTorneo);
		putClientProperty("Consultar torneos", (Runnable) this::mostrarConsultarTorneos);
		putClientProperty("Iniciar torneos", (Runnable) this::mostrarIniciarFinalizarTorneo);
		putClientProperty("Finalizar torneos", (Runnable) () -> {
			mostrarIniciarFinalizarTorneo();
			((JRadioButton) ((GrupoRadio) getClientProperty("Acción")).getComponent(1)).doClick();
		});
		putClientProperty("Registrar resultados", (Runnable) this::mostrarRegistrarPartidoTorneo);
		putClientProperty("Registrar posiciones", (Runnable) this::mostrarRegistrarPosicionesTorneo);
		putClientProperty("Consultar detalle", (Runnable) this::mostrarConsultarDetalleTorneo);
		putClientProperty("Inscribir equipo en torneo", (Runnable) this::mostrarInscribirEquipoTorneo);
	}

	public void mostrarCrearTorneo() {
		titulo = "Crear torneo";
		Tarjeta formulario = new Tarjeta("Datos del torneo");
		mostrarFormulario("Define un torneo recreativo o competitivo", formulario);
		crearSeleccion("Tipo", new String[] { "competitivo", "recreativo" });
		crearCampo("Nombre");
		crearSeleccion("Deporte o disciplina", new String[] { "tenis", "padel", "tenis de mesa", "Fútbol", "Baloncesto", "Voleibol" });
		crearSeleccion("Participante", new String[] { "individual", "equipo" });
		crearSeleccion("Modalidad (sencillos o dobles)", new String[] { "sencillos", "dobles", "sin modalidad (equipo)" });
		crearCampo("Categoría (equipo) o nivel (individual)");
		crearCampo("Cupos");
		crearCampo("Tarifa o % de bono");
		crearCampo("Fecha (yyyy-MM-dd)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear torneo", e -> ejecutarCrearTorneo()));
		formulario.add(botones);
	}

	private void ejecutarCrearTorneo() {
		try {
			String tipo = ((CampoSeleccion) getClientProperty("Tipo")).getSeleccion();
			String deporte = ((CampoSeleccion) getClientProperty("Deporte o disciplina")).getSeleccion();
			String participante = ((CampoSeleccion) getClientProperty("Participante")).getSeleccion();
			CampoSeleccion campoModalidad = (CampoSeleccion) getClientProperty("Modalidad (sencillos o dobles)");
			String modalidad = campoModalidad.getSelectedIndex() == 2 ? "" : campoModalidad.getSeleccion();
			int cupos = leerEntero((CampoTexto) getClientProperty("Cupos"));
			float valor = leerDecimal((CampoTexto) getClientProperty("Tarifa o % de bono"));
			LocalDate fecha = leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)"));
			String nombre = ((CampoTexto) getClientProperty("Nombre")).getText().trim();
			String categoriaONivel = ((CampoTexto) getClientProperty("Categoría (equipo) o nivel (individual)")).getText().trim();
			controlador.crearTorneo(tipo, nombre, deporte, participante, modalidad, categoriaONivel, cupos, valor, fecha);
			String[] torneos = controlador.consultarTorneos(deporte, "Inscripciones abiertas").split("\n");
			String[] creado = torneos[torneos.length - 1].split(" \\| ");
			mostrarExito("Torneo creado", "El torneo está en \"Inscripciones abiertas\".\nID: " + creado[0] + "\nNombre: " + nombre + "\nCupos: "
					+ cupos + " (" + creado[7] + ")\n" + (tipo.equals("competitivo") ? "Tarifa: $" : "Bono: %")
					+ String.format("%.0f", valor));
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarIniciarFinalizarTorneo() {
		titulo = "Iniciar o finalizar torneo";
		Tarjeta formulario = new Tarjeta("Torneo");
		mostrarFormulario("Cambia el estado de un torneo", formulario);
		crearCampo("Id del torneo");
		formulario.add(new JLabel("Acción"));
		GrupoRadio accion = new GrupoRadio(new String[] { "Iniciar", "Finalizar" });
		putClientProperty("Acción", accion);
		formulario.add(accion);
		BotonPrincipal aplicar = new BotonPrincipal("Iniciar", e -> {
			if (((GrupoRadio) getClientProperty("Acción")).getSeleccion().equals("Iniciar")) {
				ejecutarIniciarTorneo();
			} else {
				ejecutarFinalizarTorneo();
			}
		});
		for (int i = 0; i < accion.getComponentCount(); i++) {
			JRadioButton radio = (JRadioButton) accion.getComponent(i);
			radio.addActionListener(e -> aplicar.setText(radio.getText()));
		}
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> {
			limpiar();
			aplicar.setText("Iniciar");
		}));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(aplicar);
		formulario.add(botones);
	}

	private void ejecutarIniciarTorneo() {
		try {
			((GrupoRadio) getClientProperty("Acción")).getSeleccion();
			String idTorneo = ((CampoTexto) getClientProperty("Id del torneo")).getText().trim();
			controlador.iniciarTorneo(idTorneo);
			String detalle = controlador.consultarDetalleTorneo(idTorneo);
			mostrarExito("Torneo iniciado", "El torneo pasó a \"En curso\".\n" + detalle.split("\n")[0] + "\nYa nadie puede inscribirse ni retirarse");
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	private void ejecutarFinalizarTorneo() {
		try {
			((GrupoRadio) getClientProperty("Acción")).getSeleccion();
			String idTorneo = ((CampoTexto) getClientProperty("Id del torneo")).getText().trim();
			controlador.finalizarTorneo(idTorneo);
			String detalle = controlador.consultarDetalleTorneo(idTorneo);
			mostrarExito("Torneo finalizado", "El torneo pasó a \"Finalizado\" y se asignaron los premios.\n" + detalle);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	public void mostrarRegistrarPartidoTorneo() {
		titulo = "Registrar partido de torneo";
		Tarjeta formulario = new Tarjeta("Partido");
		mostrarFormulario("Registra el resultado de un partido", formulario);
		crearCampo("Id del torneo");
		crearCampo("Id del participante 1");
		crearCampo("Id del participante 2");
		crearCampo("Fecha (yyyy-MM-dd)");
		crearCampo("Hora (0-23)");
		crearCampo("Puntuación participante 1");
		crearCampo("Puntuación participante 2");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar partido", e -> ejecutarRegistrarPartidoTorneo()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarPartidoTorneo() {
		try {
			String idTorneo = ((CampoTexto) getClientProperty("Id del torneo")).getText().trim();
			String id1 = ((CampoTexto) getClientProperty("Id del participante 1")).getText().trim();
			String id2 = ((CampoTexto) getClientProperty("Id del participante 2")).getText().trim();
			LocalDate fecha = leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)"));
			int hora = leerEntero((CampoTexto) getClientProperty("Hora (0-23)"));
			if (hora < 0 || hora > 23) {
				mostrarErrorFormato("La hora debe estar entre 0 y 23");
				return;
			}
			int p1 = leerEntero((CampoTexto) getClientProperty("Puntuación participante 1"));
			int p2 = leerEntero((CampoTexto) getClientProperty("Puntuación participante 2"));
			controlador.registrarPartidoTorneo(idTorneo, id1, id2, fecha.atTime(hora, 0), p1, p2);
			mostrarExito("Partido registrado", "El partido quedó en el historial del torneo.\n" + id1 + " vs " + id2 + ": " + p1 + "-" + p2);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarRegistrarPosicionesTorneo() {
		titulo = "Registrar posiciones de torneo";
		Tarjeta formulario = new Tarjeta("Posiciones");
		mostrarFormulario("Ordena a los participantes del 1.º al último", formulario);
		crearCampo("Id del torneo");
		crearCampo("Ids de los participantes en orden (coma)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar posiciones", e -> ejecutarRegistrarPosicionesTorneo()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarPosicionesTorneo() {
		try {
			String idTorneo = ((CampoTexto) getClientProperty("Id del torneo")).getText().trim();
			controlador.registrarPosicionesTorneo(idTorneo, leerLista((CampoTexto) getClientProperty("Ids de los participantes en orden (coma)")));
			String detalle = controlador.consultarDetalleTorneo(idTorneo);
			mostrarExito("Posiciones registradas", "Las posiciones del torneo quedaron registradas.\nID del torneo: " + idTorneo);
			mostrarResultado("Informacion del torneo", detalle);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	public void mostrarConsultarTorneos() {
		titulo = "Consultar Torneos";
		Tarjeta formulario = new Tarjeta("Filtros de búsqueda");
		mostrarFormulario("Encuentra los torneos del Club Seneca", formulario);
		crearSeleccion("Deporte", new String[] { "Todos los deportes", "tenis", "padel", "tenis de mesa", "Fútbol", "Baloncesto", "Voleibol" });
		crearSeleccion("Estado", new String[] { "Todos los estados", "Inscripciones abiertas", "En curso", "Finalizado" });
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Buscar", e -> ejecutarConsultarTorneos()));
		formulario.add(botones);
		mostrarEstadoVacio("Consulta los torneos disponibles", "Utiliza los filtros para realizar una busqueda.");
	}

	private void ejecutarConsultarTorneos() {
		CampoSeleccion deporte = (CampoSeleccion) getClientProperty("Deporte");
		CampoSeleccion estado = (CampoSeleccion) getClientProperty("Estado");
		try {
			String texto = controlador.consultarTorneos(deporte.getSelectedIndex() <= 0 ? "" : deporte.getSeleccion(),
					estado.getSelectedIndex() <= 0 ? "" : estado.getSeleccion());
			if (texto.equals("No hay torneos que coincidan")) {
				mostrarEstadoVacio("No hay torneos que coincidan", "Intenta cambiar los filtros de búsqueda.");
			} else {
				StringBuilder tabla = new StringBuilder("ID | Nombre | Deporte | Nivel/Cat. | Estado | Cupos");
				for (String linea : texto.split("\n")) {
					String[] campos = linea.split(" \\| ");
					tabla.append("\n").append(campos[0]).append(" | ").append(campos[1]).append(" | ").append(campos[2]).append(" | ")
							.append(campos[4].replace("nivel ", "").replace("categoría ", "")).append(" | ").append(campos[6]).append(" | ")
							.append(campos[7].replace("cupos libres ", ""));
				}
				mostrarResultado("Resultados", tabla.toString());
			}
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	public void mostrarConsultarDetalleTorneo() {
		titulo = "Consultar detalle de torneo";
		Tarjeta formulario = new Tarjeta("Buscar torneo");
		mostrarFormulario("Participantes, partidos, posiciones y premios", formulario);
		crearCampo("Identificador del torneo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarDetalleTorneo()));
		formulario.add(botones);
		mostrarEstadoVacio("No se ha encontrado un torneo", "Ingresa el identificador para consultar su información.");
	}

	private void ejecutarConsultarDetalleTorneo() {
		try {
			mostrarResultado("Informacion del torneo",
					controlador.consultarDetalleTorneo(((CampoTexto) getClientProperty("Identificador del torneo")).getText().trim()));
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	public void mostrarInscribirEquipoTorneo() {
		titulo = "Inscribir equipo en torneo";
		Tarjeta formulario = new Tarjeta("Equipo");
		mostrarFormulario("Inscribe un equipo del club en un torneo de conjunto", formulario);
		crearCampo("Id del torneo");
		crearCampo("Id del equipo del club");
		crearCampo("Usernames de los integrantes (coma)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Inscribir equipo", e -> ejecutarInscribirEquipoTorneo()));
		formulario.add(botones);
	}

	private void ejecutarInscribirEquipoTorneo() {
		try {
			String idTorneo = ((CampoTexto) getClientProperty("Id del torneo")).getText().trim();
			String idEquipo = ((CampoTexto) getClientProperty("Id del equipo del club")).getText().trim();
			controlador.inscribirEquipo(idTorneo, idEquipo, leerLista((CampoTexto) getClientProperty("Usernames de los integrantes (coma)")));
			String detalle = controlador.consultarDetalleTorneo(idTorneo);
			mostrarExito("Equipo inscrito", "El equipo quedó inscrito en el torneo.\nID del torneo: " + idTorneo + "\nEquipo: " + idEquipo);
			mostrarResultado("Informacion del torneo", detalle);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		}
	}

	@Override
	protected String[] getOpciones() {
		return new String[] { "Crear torneos", "Consultar torneos", "Iniciar torneos", "Finalizar torneos", "Registrar resultados",
				"Registrar posiciones", "Consultar detalle", "Inscribir equipo en torneo", "Reportes", "Consultar historial" };
	}
}

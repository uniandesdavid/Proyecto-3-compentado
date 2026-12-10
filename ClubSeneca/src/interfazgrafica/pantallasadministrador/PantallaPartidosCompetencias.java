package interfazgrafica.pantallasadministrador;

import java.awt.FlowLayout;
import java.time.DateTimeException;
import java.time.LocalDate;

import javax.swing.Box;
import javax.swing.JPanel;

import controladores.ControladorAdministrador;
import estadisticas.Estadistica;
import estadisticas.EstadisticaBasket;
import estadisticas.EstadisticaFutbol;
import estadisticas.EstadisticaTenisMesa;
import estadisticas.EstadisticaTenisPadel;
import estadisticas.EstadisticaVolley;
import excepciones.ClubSenecaException;
import interfazgrafica.componentes.BotonDestructivo;
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.paneles.PanelAdministrador;

public class PantallaPartidosCompetencias extends PantallaAdministrador {

	public PantallaPartidosCompetencias(PanelAdministrador panel, ControladorAdministrador controlador) {
		super(panel, controlador, "Partidos y competencias");
		putClientProperty("Programar partido interno", (Runnable) this::mostrarProgramarPartidoInterno);
		putClientProperty("Registrar partido de competencia", (Runnable) this::mostrarRegistrarPartidoCompetencia);
		putClientProperty("Registrar marcador", (Runnable) this::mostrarRegistrarMarcador);
		putClientProperty("Registrar estadística", (Runnable) this::mostrarRegistrarEstadistica);
		putClientProperty("Registrar amonestación", (Runnable) this::mostrarRegistrarAmonestacion);
		putClientProperty("Crear competencia", (Runnable) this::mostrarCrearCompetencia);
		putClientProperty("Inscribir equipo a competencia", (Runnable) this::mostrarInscribirEquipoACompetencia);
		putClientProperty("Agregar equipo de afuera", (Runnable) this::mostrarAgregarEquipoAfuera);
		putClientProperty("Crear grupo", (Runnable) this::mostrarCrearGrupo);
		putClientProperty("Agregar equipo a grupo", (Runnable) this::mostrarAgregarEquipoAGrupo);
		putClientProperty("Terminar fase de grupos", (Runnable) this::mostrarTerminarFaseGrupos);
		putClientProperty("Consultar tabla de posiciones", (Runnable) this::mostrarConsultarTablaPosiciones);
		putClientProperty("Cerrar competencia", (Runnable) this::mostrarCerrarCompetencia);
	}

	public void mostrarProgramarPartidoInterno() {
		titulo = "Programar partido interno";
		Tarjeta formulario = new Tarjeta("Partido");
		mostrarFormulario("Dos equipos del mismo deporte y categoría", formulario);
		crearCampo("Id del equipo 1");
		crearCampo("Id del equipo 2");
		crearCampo("Fecha (yyyy-MM-dd)");
		crearCampo("Hora (0-23)");
		crearCampo("Jugadores habilitados equipo 1");
		crearCampo("Jugadores habilitados equipo 2");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Programar", e -> ejecutarProgramarPartidoInterno()));
		formulario.add(botones);
	}

	private void ejecutarProgramarPartidoInterno() {
		try {
			LocalDate fecha = leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)"));
			int hora = leerEntero((CampoTexto) getClientProperty("Hora (0-23)"));
			if (hora < 0 || hora > 23) {
				mostrarErrorFormato("La hora debe estar entre 0 y 23");
				return;
			}
			controlador.programarPartidoInterno(((CampoTexto) getClientProperty("Id del equipo 1")).getText().trim(), ((CampoTexto) getClientProperty("Id del equipo 2")).getText().trim(), fecha.atTime(hora, 0),
					leerLista((CampoTexto) getClientProperty("Jugadores habilitados equipo 1")), leerLista((CampoTexto) getClientProperty("Jugadores habilitados equipo 2")));
			mostrarExito("Partido programado", "El partido interno quedó programado.\n" + ((CampoTexto) getClientProperty("Id del equipo 1")).getText().trim() + " vs " + ((CampoTexto) getClientProperty("Id del equipo 2")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarRegistrarPartidoCompetencia() {
		titulo = "Registrar partido de competencia";
		Tarjeta formulario = new Tarjeta("Partido");
		mostrarFormulario("Partido de una competencia contra un rival", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Fecha (yyyy-MM-dd)");
		crearCampo("Hora (0-23)");
		crearCampo("Nombre del rival");
		crearCampo("Escenario");
		crearCampo("Jugadores habilitados de la nómina");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarPartidoCompetencia()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarPartidoCompetencia() {
		try {
			LocalDate fecha = leerFecha((CampoTexto) getClientProperty("Fecha (yyyy-MM-dd)"));
			int hora = leerEntero((CampoTexto) getClientProperty("Hora (0-23)"));
			if (hora < 0 || hora > 23) {
				mostrarErrorFormato("La hora debe estar entre 0 y 23");
				return;
			}
			controlador.registrarPartidoCompetencia(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), fecha.atTime(hora, 0), ((CampoTexto) getClientProperty("Nombre del rival")).getText().trim(),
					((CampoTexto) getClientProperty("Escenario")).getText().trim(), leerLista((CampoTexto) getClientProperty("Jugadores habilitados de la nómina")));
			mostrarExito("Partido registrado", "El partido de competencia quedó registrado.\nRival: " + ((CampoTexto) getClientProperty("Nombre del rival")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarRegistrarMarcador() {
		titulo = "Registrar marcador";
		Tarjeta formulario = new Tarjeta("Marcador");
		mostrarFormulario("Resultado de un partido interno o de competencia", formulario);
		crearCampo("Id del partido");
		crearCampo("Puntuación equipo 1 / propio");
		crearCampo("Puntuación equipo 2 / rival");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarMarcador()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarMarcador() {
		try {
			int p1 = leerEntero((CampoTexto) getClientProperty("Puntuación equipo 1 / propio"));
			int p2 = leerEntero((CampoTexto) getClientProperty("Puntuación equipo 2 / rival"));
			controlador.registrarMarcador(((CampoTexto) getClientProperty("Id del partido")).getText().trim(), p1, p2);
			mostrarExito("Marcador registrado", "El marcador quedó registrado.\nPartido: " + ((CampoTexto) getClientProperty("Id del partido")).getText().trim() + "\nMarcador: " + p1 + "-" + p2);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarRegistrarEstadistica() {
		titulo = "Registrar estadística";
		Tarjeta formulario = new Tarjeta("Estadística");
		mostrarFormulario("Estadística individual de un partido", formulario);
		crearCampo("Id del partido");
		crearCampo("Id del jugador");
		crearSeleccion("Tipo (futbol, basket, volley, tenis, mesa)", new String[] { "futbol", "basket", "volley", "tenis", "mesa" });
		crearCampo("Valor 1 (goles, puntos, aces o sets ganados)");
		crearCampo("Valor 2 (asistencias, rebotes, bloqueos, games o puntos totales)");
		crearCampo("Aces (solo tenis)");
		crearCampo("Errores no forzados (solo tenis)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarEstadistica()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarEstadistica() {
		try {
			String idJugador = ((CampoTexto) getClientProperty("Id del jugador")).getText().trim();
			int valor1 = leerEntero((CampoTexto) getClientProperty("Valor 1 (goles, puntos, aces o sets ganados)"));
			int valor2 = leerEntero((CampoTexto) getClientProperty("Valor 2 (asistencias, rebotes, bloqueos, games o puntos totales)"));
			String tipo = ((CampoSeleccion) getClientProperty("Tipo (futbol, basket, volley, tenis, mesa)")).getSeleccion();
			Estadistica estadistica = switch (tipo) {
			case "basket" -> new EstadisticaBasket(idJugador, valor1, valor2);
			case "volley" -> new EstadisticaVolley(idJugador, valor1, valor2);
			case "tenis" -> new EstadisticaTenisPadel(idJugador, valor1, valor2, leerEntero((CampoTexto) getClientProperty("Aces (solo tenis)")),
					leerEntero((CampoTexto) getClientProperty("Errores no forzados (solo tenis)")));
			case "mesa" -> new EstadisticaTenisMesa(idJugador, valor1, valor2);
			default -> new EstadisticaFutbol(idJugador, valor1, valor2);
			};
			controlador.registrarEstadistica(((CampoTexto) getClientProperty("Id del partido")).getText().trim(), idJugador, estadistica);
			mostrarExito("Estadística registrada", "La estadística quedó registrada.\nJugador: " + idJugador);
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarRegistrarAmonestacion() {
		titulo = "Registrar amonestación";
		Tarjeta formulario = new Tarjeta("Amonestación");
		mostrarFormulario("Tarjetas de un jugador en un partido", formulario);
		crearCampo("Id del partido");
		crearCampo("Id del jugador");
		crearCampo("Amarillas");
		crearCampo("Rojas");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Registrar", e -> ejecutarRegistrarAmonestacion()));
		formulario.add(botones);
	}

	private void ejecutarRegistrarAmonestacion() {
		try {
			controlador.registrarAmonestacion(((CampoTexto) getClientProperty("Id del partido")).getText().trim(), ((CampoTexto) getClientProperty("Id del jugador")).getText().trim(), leerEntero((CampoTexto) getClientProperty("Amarillas")),
					leerEntero((CampoTexto) getClientProperty("Rojas")));
			mostrarExito("Amonestación registrada", "La amonestación quedó registrada.\nJugador: " + ((CampoTexto) getClientProperty("Id del jugador")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarCrearCompetencia() {
		titulo = "Crear competencia";
		Tarjeta formulario = new Tarjeta("Competencia");
		mostrarFormulario("Competencia ASCUN o Cerros", formulario);
		crearSeleccion("Tipo", new String[] { "ASCUN", "Cerros" });
		crearCampo("Nombre");
		crearCampo("Entidad");
		crearCampo("Temporada");
		crearCampo("Deporte");
		crearCampo("Categoría");
		crearCampo("Formato");
		crearCampo("Nómina mínima");
		crearCampo("Máximo de amarillas");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear competencia", e -> ejecutarCrearCompetencia()));
		formulario.add(botones);
	}

	private void ejecutarCrearCompetencia() {
		try {
			controlador.crearCompetencia(((CampoSeleccion) getClientProperty("Tipo")).getSeleccion(), ((CampoTexto) getClientProperty("Nombre")).getText().trim(), ((CampoTexto) getClientProperty("Entidad")).getText().trim(),
					((CampoTexto) getClientProperty("Temporada")).getText().trim(), ((CampoTexto) getClientProperty("Deporte")).getText().trim(), ((CampoTexto) getClientProperty("Categoría")).getText().trim(), ((CampoTexto) getClientProperty("Formato")).getText().trim(), leerEntero((CampoTexto) getClientProperty("Nómina mínima")),
					leerEntero((CampoTexto) getClientProperty("Máximo de amarillas")));
			mostrarExito("Competencia creada", "La competencia quedó registrada.\nNombre: " + ((CampoTexto) getClientProperty("Nombre")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarInscribirEquipoACompetencia() {
		titulo = "Inscribir equipo a competencia";
		Tarjeta formulario = new Tarjeta("Inscripción");
		mostrarFormulario("Equipo del club con su nómina", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Id del equipo");
		crearCampo("Nómina (ids de jugadores)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Inscribir", e -> ejecutarInscribirEquipoACompetencia()));
		formulario.add(botones);
	}

	private void ejecutarInscribirEquipoACompetencia() {
		try {
			controlador.inscribirEquipoACompetencia(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), ((CampoTexto) getClientProperty("Id del equipo")).getText().trim(), leerLista((CampoTexto) getClientProperty("Nómina (ids de jugadores)")));
			mostrarExito("Equipo inscrito", "El equipo quedó inscrito en la competencia.\nEquipo: " + ((CampoTexto) getClientProperty("Id del equipo")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarAgregarEquipoAfuera() {
		titulo = "Agregar equipo de afuera";
		Tarjeta formulario = new Tarjeta("Rival");
		mostrarFormulario("Rival externo de la competencia", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Nombre del equipo de afuera");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Agregar", e -> ejecutarAgregarEquipoAfuera()));
		formulario.add(botones);
	}

	private void ejecutarAgregarEquipoAfuera() {
		try {
			controlador.agregarEquipoAfuera(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), ((CampoTexto) getClientProperty("Nombre del equipo de afuera")).getText().trim());
			mostrarExito("Equipo agregado", "El rival quedó registrado en la competencia.\nEquipo: " + ((CampoTexto) getClientProperty("Nombre del equipo de afuera")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarCrearGrupo() {
		titulo = "Crear grupo";
		Tarjeta formulario = new Tarjeta("Grupo");
		mostrarFormulario("Grupo de la fase de grupos", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Nombre del grupo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Crear grupo", e -> ejecutarCrearGrupo()));
		formulario.add(botones);
	}

	private void ejecutarCrearGrupo() {
		try {
			controlador.crearGrupo(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), ((CampoTexto) getClientProperty("Nombre del grupo")).getText().trim());
			mostrarExito("Grupo creado", "El grupo quedó creado.\nGrupo: " + ((CampoTexto) getClientProperty("Nombre del grupo")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarAgregarEquipoAGrupo() {
		titulo = "Agregar equipo a grupo";
		Tarjeta formulario = new Tarjeta("Asignación");
		mostrarFormulario("Asigna un equipo a un grupo", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Nombre del grupo");
		crearCampo("Id del equipo en la competencia");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Agregar", e -> ejecutarAgregarEquipoAGrupo()));
		formulario.add(botones);
	}

	private void ejecutarAgregarEquipoAGrupo() {
		try {
			controlador.agregarEquipoAGrupo(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), ((CampoTexto) getClientProperty("Nombre del grupo")).getText().trim(), ((CampoTexto) getClientProperty("Id del equipo en la competencia")).getText().trim());
			mostrarExito("Equipo agregado al grupo", "El equipo quedó en el grupo.\nGrupo: " + ((CampoTexto) getClientProperty("Nombre del grupo")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarTerminarFaseGrupos() {
		titulo = "Terminar fase de grupos";
		Tarjeta formulario = new Tarjeta("Fase");
		mostrarFormulario("Cierra la fase de grupos de una competencia ASCUN", formulario);
		crearCampo("Id de la competencia");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Terminar fase", e -> ejecutarTerminarFaseGrupos()));
		formulario.add(botones);
	}

	private void ejecutarTerminarFaseGrupos() {
		try {
			controlador.terminarFaseGrupos(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim());
			mostrarExito("Fase de grupos terminada", "La fase de grupos quedó cerrada.\nCompetencia: " + ((CampoTexto) getClientProperty("Id de la competencia")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarConsultarTablaPosiciones() {
		titulo = "Consultar tabla de posiciones";
		Tarjeta formulario = new Tarjeta("Consulta");
		mostrarFormulario("Por grupo o liga", formulario);
		crearCampo("Id de la competencia");
		crearCampo("Grupo (vacío si es liga)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarTablaPosiciones()));
		formulario.add(botones);
	}

	private void ejecutarConsultarTablaPosiciones() {
		try {
			mostrarResultado("Tabla de posiciones", controlador.consultarTablaPosiciones(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim(), ((CampoTexto) getClientProperty("Grupo (vacío si es liga)")).getText().trim()));
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	public void mostrarCerrarCompetencia() {
		titulo = "Cerrar competencia";
		Tarjeta formulario = new Tarjeta("Competencia");
		mostrarFormulario("Finaliza una competencia", formulario);
		crearCampo("Id de la competencia");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonDestructivo("Cerrar competencia", e -> ejecutarCerrarCompetencia()));
		formulario.add(botones);
	}

	private void ejecutarCerrarCompetencia() {
		try {
			controlador.cerrarCompetencia(((CampoTexto) getClientProperty("Id de la competencia")).getText().trim());
			mostrarExito("Competencia cerrada", "La competencia quedó cerrada.\nCompetencia: " + ((CampoTexto) getClientProperty("Id de la competencia")).getText().trim());
		} catch (ClubSenecaException e) {
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			mostrarErrorFormato(e.getMessage());
		}
	}

	@Override
	protected String[] getOpciones() {
		return new String[] { "Programar partido interno", "Registrar partido de competencia", "Registrar marcador", "Registrar estadística", "Registrar amonestación", "Crear competencia", "Inscribir equipo a competencia", "Agregar equipo de afuera", "Crear grupo", "Agregar equipo a grupo", "Terminar fase de grupos", "Consultar tabla de posiciones", "Cerrar competencia" };
	}
}

// Paquete de la parte gráfica (Swing + JFreeChart) de la sección de gráficas estadísticas.
package interfazgrafica.graficas;

// Component es la superclase de todos los elementos visuales.
import java.awt.Component;
// LocalDate representa una fecha sin hora.
import java.time.LocalDate;
// DateTimeParseException se lanza cuando un texto no es una fecha válida.
import java.time.format.DateTimeParseException;

// JRadioButton es el botón de opción redondo.
import javax.swing.JRadioButton;

// JFreeChart es el objeto gráfica de la librería JFreeChart.
import org.jfree.chart.JFreeChart;

// Controlador del administrador: da las opciones de los filtros y calcula los datos de cada gráfica.
import controladores.ControladorAdministrador;
// Excepción base (abstracta) de los errores del club.
import excepciones.ClubSenecaException;
// Datos de una gráfica ya calculados por el modelo.
import graficas.DatosGrafica;
// Grupo de botones de opción del proyecto.
import interfazgrafica.componentes.GrupoRadio;
// Panel del rol administrador, donde vive esta pantalla.
import interfazgrafica.paneles.PanelAdministrador;
// Superclase abstracta de las pantallas del administrador.
import interfazgrafica.pantallasadministrador.PantallaAdministrador;

/**
 * Sección "Gráficas" del administrador: ofrece cuatro gráficas (resultados en pastel, barras,
 * líneas y finanzas de torneos). Para cada una muestra los filtros adecuados, pide los datos al
 * controlador y los dibuja con JFreeChart.
 * <p>
 * Rol en el diseño: vista (pantalla) del patrón Modelo-Vista-Controlador. Coordina
 * {@link PanelFiltrosGrafica} (entrada), {@link ControladorAdministrador} (lógica y datos),
 * {@link ConstructorGraficas} (traducción a JFreeChart) y {@link PanelGrafica} (salida).
 * La crea el {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link PantallaAdministrador};
 * <b>polimorfismo</b> al implementar sus métodos {@code getOpciones} y {@code getIconos};
 * <b>referencias a métodos</b> ({@code this::mostrarGraficaBarras}) usadas como {@link Runnable};
 * <b>manejo de excepciones</b> con varios {@code catch}.
 */
public class PantallaGraficas extends PantallaAdministrador {

	/** Tipo de gráfica que se está mostrando: "resultados", "barras", "lineas", "finanzas" o "" al inicio. */
	private String tipoGrafica;
	/** Botones de opción para elegir la variante de la gráfica (por ejemplo "Equipo" o "Jugador"). */
	private GrupoRadio variante;
	/** Tarjeta con los filtros de la gráfica actual. */
	private PanelFiltrosGrafica filtros;
	/** Zona donde se dibuja la gráfica o el mensaje de "sin datos". */
	private PanelGrafica grafica;

	/**
	 * Crea la pantalla de gráficas y registra la acción de cada una de sus cuatro opciones.
	 *
	 * @param panel       panel del administrador que contiene esta pantalla
	 * @param controlador controlador que entrega los datos de las gráficas
	 */
	public PantallaGraficas(PanelAdministrador panel, ControladorAdministrador controlador) {
		// Constructor de PantallaAdministrador: guarda el panel, el controlador y el nombre de la sección "Gráficas".
		super(panel, controlador, "Gráficas");
		// Se crean los componentes que se reutilizarán en todas las gráficas.
		filtros = new PanelFiltrosGrafica();
		grafica = new PanelGrafica();
		variante = new GrupoRadio(new String[] { "Equipo", "Jugador" });
		tipoGrafica = "";
		// Al pulsar "Limpiar" en los filtros se oculta la gráfica. El cast (Runnable) le dice al compilador
		// qué interfaz implementa la lambda, porque putClientProperty acepta cualquier Object.
		filtros.putClientProperty("alLimpiar", (Runnable) () -> grafica.setVisible(false));
		// La superclase busca, al pulsar una tarjeta de opción, un Runnable guardado con el nombre de la opción.
		// "this::metodo" es una referencia a método: equivale a la lambda "() -> this.metodo()".
		putClientProperty("Gráfica de resultados", (Runnable) this::mostrarGraficaResultados);
		putClientProperty("Gráfica de barras", (Runnable) this::mostrarGraficaBarras);
		putClientProperty("Gráfica de líneas", (Runnable) this::mostrarGraficaLineas);
		putClientProperty("Finanzas de torneos", (Runnable) this::mostrarFinanzasTorneos);
	}

	/**
	 * Muestra la gráfica de pastel con las victorias, derrotas y empates de un equipo o de un jugador.
	 */
	public void mostrarGraficaResultados() {
		// Solo al entrar a esta gráfica desde otra se crean de nuevo los botones de variante.
		// "texto".equals(variable) es seguro aunque la variable fuera null.
		if (!"resultados".equals(tipoGrafica)) {
			variante = new GrupoRadio(new String[] { "Equipo", "Jugador" });
			// getComponents devuelve los hijos del GrupoRadio (sus JRadioButton); se convierten con un cast.
			for (Component radio : variante.getComponents()) {
				// Al cambiar de variante se vuelve a construir esta pantalla con los filtros correspondientes.
				((JRadioButton) radio).addActionListener(e -> mostrarGraficaResultados());
			}
		}
		tipoGrafica = "resultados";
		// titulo es un atributo protected heredado de Pantalla.
		titulo = "Gráfica de resultados";
		// mostrarFormulario (heredado) limpia la pantalla y pone título y subtítulo; null = sin tarjeta de formulario.
		mostrarFormulario("Victorias, derrotas y empates de un equipo o jugador", null);
		// Se le pasa al panel de filtros el grupo de variante y su etiqueta como propiedades de cliente.
		filtros.putClientProperty("variante", variante);
		filtros.putClientProperty("etiquetaVariante", "Sujeto");
		// Se agregan filtros y gráfica a la pantalla; la gráfica empieza oculta con icono de pastel.
		add(filtros);
		add(grafica);
		grafica.setVisible(false);
		grafica.setEncabezado(titulo, "pastel");
		// Según la variante elegida se muestran filtros de jugador o de equipo, con opciones que da el controlador.
		String seleccion = variante.getSeleccion();
		if (seleccion.equals("Jugador")) {
			filtros.mostrarSoloFiltros(new String[] { "Jugador", "Tipo de competencia", "Fecha inicio", "Fecha fin" });
			filtros.setOpciones("Jugador", controlador.getOpcionesJugadoresIndividuales());
		} else {
			filtros.mostrarSoloFiltros(new String[] { "Equipo", "Tipo de competencia", "Fecha inicio", "Fecha fin" });
			filtros.setOpciones("Equipo", controlador.getOpcionesEquipos());
		}
		filtros.setOpciones("Tipo de competencia", controlador.getOpcionesTiposCompetencia());
		// Cada cambio de filtro regenera la gráfica (referencia a método como Runnable).
		filtros.setAlCambiar(this::ejecutarActualizarGrafica);
		// Se genera la gráfica de inmediato con los valores por defecto.
		ejecutarActualizarGrafica();
	}

	/**
	 * Muestra la gráfica de barras: una estadística de los jugadores de un equipo o los ingresos de 5 días.
	 */
	public void mostrarGraficaBarras() {
		// Si se viene de otra gráfica, se crean los botones de variante de barras.
		if (!"barras".equals(tipoGrafica)) {
			variante = new GrupoRadio(new String[] { "Estadistica de un equipo", "Ingresos de 5 dias" });
			for (Component radio : variante.getComponents()) {
				((JRadioButton) radio).addActionListener(e -> mostrarGraficaBarras());
			}
		}
		tipoGrafica = "barras";
		titulo = "Gráfica de barras";
		mostrarFormulario("Compara una estadística entre los jugadores de un equipo o los ingresos de 5 días", null);
		filtros.putClientProperty("variante", variante);
		filtros.putClientProperty("etiquetaVariante", "Comparación");
		add(filtros);
		add(grafica);
		grafica.setVisible(false);
		grafica.setEncabezado(titulo, "barras");
		String seleccion = variante.getSeleccion();
		// Ingresos de 5 días solo necesita la fecha de inicio.
		if (seleccion.equals("Ingresos de 5 dias")) {
			filtros.mostrarSoloFiltros(new String[] { "Fecha inicio" });
		} else {
			// Estadística de un equipo: deporte, equipo, estadística, tipo de competencia y rango de fechas.
			filtros.mostrarSoloFiltros(
					new String[] { "Deporte", "Equipo", "Estadistica", "Tipo de competencia", "Fecha inicio", "Fecha fin" });
			filtros.setOpciones("Deporte", controlador.getOpcionesDeportes());
			// Los equipos y las estadísticas dependen del deporte elegido.
			String deporte = filtros.getFiltro("Deporte");
			filtros.setOpciones("Equipo", controlador.getOpcionesEquipos(deporte));
			filtros.setOpciones("Estadistica", controlador.getOpcionesEstadisticas(deporte));
			filtros.setOpciones("Tipo de competencia", controlador.getOpcionesTiposCompetencia());
		}
		filtros.setAlCambiar(this::ejecutarActualizarGrafica);
		// Al cambiar el deporte hay que recargar equipos y estadísticas: se registra una acción propia para ese filtro.
		if (!seleccion.equals("Ingresos de 5 dias")) {
			filtros.setAlCambiarFiltro("Deporte", this::actualizarEquiposPorDeporte);
		}
		ejecutarActualizarGrafica();
	}

	/**
	 * Muestra la gráfica de líneas: evolución semanal del ELO de un jugador o de la asistencia de un equipo.
	 */
	public void mostrarGraficaLineas() {
		// Si se viene de otra gráfica, se crean los botones de variante de líneas.
		if (!"lineas".equals(tipoGrafica)) {
			variante = new GrupoRadio(new String[] { "ELO semanal", "Asistencia semanal" });
			for (Component radio : variante.getComponents()) {
				((JRadioButton) radio).addActionListener(e -> mostrarGraficaLineas());
			}
		}
		tipoGrafica = "lineas";
		titulo = "Gráfica de líneas";
		mostrarFormulario("Evolución del ELO de un jugador o asistencia semanal de un equipo", null);
		filtros.putClientProperty("variante", variante);
		filtros.putClientProperty("etiquetaVariante", "Evolución de");
		add(filtros);
		add(grafica);
		grafica.setVisible(false);
		grafica.setEncabezado(titulo, "lineas");
		String seleccion = variante.getSeleccion();
		// Asistencia: se filtra por equipo; ELO: por jugador. Ambos con rango de fechas.
		if (seleccion.equals("Asistencia semanal")) {
			filtros.mostrarSoloFiltros(new String[] { "Equipo", "Fecha inicio", "Fecha fin" });
			filtros.setOpciones("Equipo", controlador.getOpcionesEquipos());
		} else {
			filtros.mostrarSoloFiltros(new String[] { "Jugador", "Fecha inicio", "Fecha fin" });
			filtros.setOpciones("Jugador", controlador.getOpcionesJugadoresIndividuales());
		}
		filtros.setAlCambiar(this::ejecutarActualizarGrafica);
		ejecutarActualizarGrafica();
	}

	/**
	 * Muestra la gráfica de barras agrupadas con las finanzas de los torneos (recaudo, premios,
	 * descuentos de bonos e impacto neto).
	 */
	public void mostrarFinanzasTorneos() {
		tipoGrafica = "finanzas";
		titulo = "Finanzas de torneos";
		mostrarFormulario("Recaudo, premios, descuentos de bonos e impacto neto por torneo", null);
		// Esta gráfica no tiene variantes: se quitan las propiedades (null las elimina).
		filtros.putClientProperty("variante", null);
		filtros.putClientProperty("etiquetaVariante", null);
		add(filtros);
		add(grafica);
		grafica.setVisible(false);
		grafica.setEncabezado(titulo, "trofeo");
		// Filtros por deporte, tipo de torneo y rango de fechas.
		filtros.mostrarSoloFiltros(new String[] { "Deporte", "Tipo de torneo", "Fecha inicio", "Fecha fin" });
		filtros.setOpciones("Deporte", controlador.getOpcionesDeportes());
		filtros.setOpciones("Tipo de torneo", new String[] { "Todos", "competitivo", "recreativo" });
		filtros.setAlCambiar(this::ejecutarActualizarGrafica);
		ejecutarActualizarGrafica();
	}

	/**
	 * Lee los filtros, pide los datos al controlador según el tipo y la variante de la gráfica, y la
	 * dibuja (o muestra "sin datos"). Los errores se muestran en un diálogo de error.
	 */
	private void ejecutarActualizarGrafica() {
		// try: el bloque puede lanzar excepciones de fecha mal escrita o del modelo del club.
		try {
			String seleccion = variante.getSeleccion();
			// Se declara sin valor; cada rama del if asigna los datos que correspondan.
			DatosGrafica datos;
			if (tipoGrafica.equals("resultados")) {
				// Ternarios que traducen la variante al formato que espera el controlador.
				String sujeto = seleccion.equals("Jugador") ? "jugador" : "equipo";
				String id = filtros.getFiltro(seleccion.equals("Jugador") ? "Jugador" : "Equipo");
				String tipoCompetencia = filtros.getFiltro("Tipo de competencia");
				// getFechaInicio/getFechaFin pueden lanzar DateTimeParseException.
				LocalDate inicio = filtros.getFechaInicio();
				LocalDate fin = filtros.getFechaFin();
				// El controlador calcula los resultados; puede lanzar ClubSenecaException.
				datos = controlador.obtenerGraficaResultados(sujeto, id, inicio, fin, tipoCompetencia);
			} else if (tipoGrafica.equals("barras") && seleccion.equals("Estadistica de un equipo")) {
				// Barras por jugador de un equipo para la estadística elegida.
				String idEquipo = filtros.getFiltro("Equipo");
				String estadistica = filtros.getFiltro("Estadistica");
				String tipoCompetencia = filtros.getFiltro("Tipo de competencia");
				LocalDate inicio = filtros.getFechaInicio();
				LocalDate fin = filtros.getFechaFin();
				datos = controlador.obtenerGraficaEstadisticaEquipo(idEquipo, estadistica, inicio, fin, tipoCompetencia);
			} else if (tipoGrafica.equals("barras")) {
				// Ingresos de 5 días desde la fecha de inicio.
				LocalDate inicio = filtros.getFechaInicio();
				datos = controlador.obtenerGraficaIngresos(inicio);
			} else if (tipoGrafica.equals("lineas") && seleccion.equals("ELO semanal")) {
				// ELO semanal de un jugador.
				String idJugador = filtros.getFiltro("Jugador");
				LocalDate inicio = filtros.getFechaInicio();
				LocalDate fin = filtros.getFechaFin();
				datos = controlador.obtenerGraficaElo(idJugador, inicio, fin);
			} else if (tipoGrafica.equals("lineas")) {
				// Asistencia semanal de un equipo.
				String idEquipo = filtros.getFiltro("Equipo");
				LocalDate inicio = filtros.getFechaInicio();
				LocalDate fin = filtros.getFechaFin();
				datos = controlador.obtenerGraficaAsistencia(idEquipo, inicio, fin);
			} else {
				// Finanzas de torneos.
				String deporte = filtros.getFiltro("Deporte");
				String tipoTorneo = filtros.getFiltro("Tipo de torneo");
				LocalDate inicio = filtros.getFechaInicio();
				LocalDate fin = filtros.getFechaFin();
				datos = controlador.obtenerGraficaFinanzasTorneos(deporte, tipoTorneo, inicio, fin);
			}
			// estaVacia devuelve un Boolean (envoltorio); con ! Java lo convierte a boolean (unboxing).
			if (!datos.estaVacia()) {
				// El constructor traduce los datos a una gráfica de JFreeChart del tipo adecuado.
				ConstructorGraficas constructor = new ConstructorGraficas();
				JFreeChart nueva;
				if (tipoGrafica.equals("resultados")) {
					nueva = constructor.crearPastel(datos);
				} else if (tipoGrafica.equals("barras")) {
					nueva = constructor.crearBarras(datos);
				} else if (tipoGrafica.equals("lineas")) {
					nueva = constructor.crearLineas(datos);
				} else {
					nueva = constructor.crearBarrasAgrupadas(datos);
				}
				// Se muestra la gráfica en la tarjeta.
				grafica.mostrar(nueva);
			} else {
				// Sin datos: se muestra el mensaje de estado vacío.
				grafica.mostrarVacio("Sin datos para los filtros elegidos");
			}
		} catch (DateTimeParseException e) {
			// Fecha mal escrita: getMessage trae el texto en español preparado por PanelFiltrosGrafica.
			mostrarErrorFormato(e.getMessage());
		} catch (ClubSenecaException e) {
			// Error del modelo o del controlador (por ejemplo, datos inexistentes): se muestra en un diálogo.
			mostrarError(e);
		}
	}

	/**
	 * Recarga las listas de equipos y estadísticas cuando cambia el deporte elegido.
	 */
	private void actualizarEquiposPorDeporte() {
		// Deporte actual y sus equipos según el controlador.
		String deporte = filtros.getFiltro("Deporte");
		String[] equipos = controlador.getOpcionesEquipos(deporte);
		// Se reemplazan las opciones de los filtros dependientes.
		filtros.setOpciones("Equipo", equipos);
		filtros.setOpciones("Estadistica", controlador.getOpcionesEstadisticas(deporte));
		// Si el deporte no tiene equipos, se avisa en lugar de la gráfica.
		if (equipos.length == 0) {
			grafica.mostrarVacio("No hay equipos de este deporte");
		}
	}

	/**
	 * Nombres de las cuatro opciones de la sección (uno por tarjeta). Implementa el método abstracto del padre.
	 *
	 * @return los nombres de las gráficas disponibles
	 */
	@Override
	protected String[] getOpciones() {
		return new String[] { "Gráfica de resultados", "Gráfica de barras", "Gráfica de líneas", "Finanzas de torneos" };
	}

	/**
	 * Iconos de las cuatro opciones, en el mismo orden que {@link #getOpciones()}. Sobrescribe el método del padre.
	 *
	 * @return los nombres de los iconos de {@code Iconos}
	 */
	@Override
	protected String[] getIconos() {
		return new String[] { "pastel", "barras", "lineas", "trofeo" };
	}
}

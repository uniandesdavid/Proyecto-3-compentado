package interfazgrafica.pantallas;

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

// Controlador de los participantes de torneos (socios y no socios inscritos)
import controladores.ControladorParticipante;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonDestructivo;
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CajaAviso;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.componentes.TarjetaResumen;
// Panel del rol que contiene a esta pantalla
import interfazgrafica.paneles.PanelRol;

/**
 * Pantalla de los torneos para un participante: consultar torneos con filtros,
 * ver el detalle de un torneo, inscribirse (individual o en pareja) y retirarse.
 * <p>
 * Papel en el diseño: capa de interfaz. Cada opción tiene un método
 * {@code mostrarXxx} que dibuja el formulario y otro {@code ejecutarXxx} que lee
 * los campos, llama al {@link ControladorParticipante} y muestra el resultado o el
 * error. Varias opciones toman el texto que devuelve el controlador y lo
 * reorganizan en columnas para mostrarlo como tabla o en una {@link TarjetaResumen}.
 * <p>
 * Quién la usa: la crean los paneles de los roles que pueden participar en torneos,
 * que registran cada {@code mostrarXxx} como {@code Runnable}.
 * <p>
 * Conceptos de POO: hereda de {@link Pantalla} y reutiliza sus métodos protegidos.
 */
public class PantallaTorneosParticipante extends Pantalla {

	/** Controlador del participante que ha iniciado sesión. */
	private ControladorParticipante controlador;

	/**
	 * Crea la pantalla de torneos del participante.
	 *
	 * @param panel       panel del rol que la contiene
	 * @param controlador controlador del participante
	 */
	public PantallaTorneosParticipante(PanelRol panel, ControladorParticipante controlador) {
		// Llama al constructor de Pantalla con el título inicial "Torneos"
		super(panel, "Torneos");
		this.controlador = controlador;
	}

	/**
	 * Dibuja los filtros de búsqueda de torneos (deporte y estado) y un aviso inicial
	 * de "sin resultados" que invita a buscar.
	 */
	public void mostrarConsultarTorneos() {
		// Cambia el título heredado de Pantalla
		titulo = "Consultar Torneos";
		Tarjeta formulario = new Tarjeta("Filtros de búsqueda");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Encuentra los torneos del Club Seneca", formulario);
		// crearSeleccion agrega una etiqueta y un JComboBox (lista desplegable) con las opciones dadas.
		// La primera opción de cada lista significa "sin filtro"
		crearSeleccion("Deporte", new String[] { "Todos los deportes", "tenis", "padel", "tenis de mesa", "Fútbol", "Baloncesto", "Voleibol" });
		crearSeleccion("Estado", new String[] { "Todos los estados", "Inscripciones abiertas", "En curso", "Finalizado" });
		// Panel transparente de botones alineados a la izquierda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Cada botón recibe un ActionListener escrito como lambda
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Buscar", e -> ejecutarConsultarTorneos()));
		formulario.add(botones);
		// Antes de buscar, se muestra un aviso de estado vacío con una indicación
		mostrarEstadoVacio("Consulta los torneos disponibles", "Utiliza los filtros para realizar una busqueda.");
	}

	/**
	 * Consulta los torneos con los filtros elegidos y los muestra como tabla, eligiendo
	 * solo algunas columnas del texto que devuelve el controlador.
	 */
	private void ejecutarConsultarTorneos() {
		// Recupera las dos listas desplegables guardadas por crearSeleccion
		CampoSeleccion deporte = (CampoSeleccion) getClientProperty("Deporte");
		CampoSeleccion estado = (CampoSeleccion) getClientProperty("Estado");
		try {
			// getSelectedIndex (de JComboBox) da la posición elegida. Ternario: si es 0 ("Todos...") o -1 (nada elegido)
			// se pasa "" para no filtrar; si no, el texto de la opción elegida
			String texto = controlador.consultarTorneos(deporte.getSelectedIndex() <= 0 ? "" : deporte.getSeleccion(),
					estado.getSelectedIndex() <= 0 ? "" : estado.getSeleccion());
			// El controlador devuelve este texto exacto cuando no hay coincidencias
			if (texto.equals("No hay torneos que coincidan")) {
				mostrarEstadoVacio("No hay torneos que coincidan", "Intenta cambiar los filtros de búsqueda.");
			} else {
				// StringBuilder arma un texto largo de forma eficiente con append; empieza con la línea de encabezado
				StringBuilder tabla = new StringBuilder("ID | Nombre | Deporte | Nivel/Cat. | Estado | Cupos");
				// Cada línea del controlador es un torneo con sus campos separados por " | "
				for (String linea : texto.split("\n")) {
					String[] campos = linea.split(" \\| ");
					// Se toman solo los campos 0, 1, 2, 4, 6 y 7 y se quitan los prefijos de texto
					// ("nivel ", "categoría ", "cupos libres ") con replace para dejar solo el valor
					tabla.append("\n").append(campos[0]).append(" | ").append(campos[1]).append(" | ").append(campos[2]).append(" | ")
							.append(campos[4].replace("nivel ", "").replace("categoría ", "")).append(" | ").append(campos[6]).append(" | ")
							.append(campos[7].replace("cupos libres ", ""));
				}
				// toString convierte el StringBuilder en String; mostrarResultado lo dibuja como tabla
				mostrarResultado("Resultados", tabla.toString());
			}
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para consultar el detalle de un torneo por su identificador.
	 */
	public void mostrarConsultarDetalleTorneo() {
		titulo = "Consultar Torneos";
		Tarjeta formulario = new Tarjeta("Buscar torneo");
		mostrarFormulario("Encuentra los torneos del Club Seneca", formulario);
		crearCampo("Identificador del torneo");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarDetalleTorneo()));
		formulario.add(botones);
		// Aviso inicial mientras no se ha consultado nada
		mostrarEstadoVacio("No se ha encontrado un torneo", "Ingresa el identificador para consultar su información.");
	}

	/**
	 * Pide al controlador el detalle del torneo y lo muestra debajo del formulario.
	 */
	private void ejecutarConsultarDetalleTorneo() {
		CampoTexto campo = (CampoTexto) getClientProperty("Identificador del torneo");
		try {
			// El controlador lanza ClubSenecaException si el torneo no existe
			mostrarResultado("Informacion del torneo", controlador.consultarDetalleTorneo(campo.getText().trim()));
		} catch (ClubSenecaException e) {
			// Torneo no encontrado: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario de inscripción y, debajo, una tarjeta de resumen que se
	 * rellena cuando la inscripción tiene éxito.
	 */
	public void mostrarInscribirse() {
		titulo = "Inscribirme en un torneo";
		Tarjeta formulario = new Tarjeta("Datos de inscripcion");
		mostrarFormulario("Completa los datos para participar en un torneo", formulario);
		crearCampo("Id del torneo");
		// Lista desplegable para elegir inscripción individual o en pareja
		crearSeleccion("Forma", new String[] { "individual", "pareja" });
		crearCampo("Username del compañero (solo pareja)");
		crearCampo("Nivel declarado (vacío si es socio)");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Inscribirse", e -> ejecutarInscribirse()));
		formulario.add(botones);
		// Etiqueta del bloque de resumen; Font se escribe con su nombre completo (java.awt.Font) porque no se importó
		JLabel etiquetaResumen = new JLabel("Resumen de la inscripción");
		etiquetaResumen.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 13));
		// Se agrega a la pantalla (no a la tarjeta), debajo del formulario
		add(etiquetaResumen);
		// Tarjeta de resumen con valores iniciales ("—" y "Sin inscripción")
		TarjetaResumen resumen = new TarjetaResumen();
		resumen.agregarFila("Torneo", "—");
		resumen.setEstado("Sin inscripción");
		// Se guarda para actualizarla en ejecutarInscribirse
		putClientProperty("resumen", resumen);
		add(resumen);
	}

	/**
	 * Inscribe al participante (individual o en pareja), vuelve a consultar el torneo
	 * para obtener el tipo de cupo, la tarifa y los cupos restantes, actualiza la
	 * tarjeta de resumen y muestra un diálogo de éxito.
	 */
	private void ejecutarInscribirse() {
		// Recupera los componentes del formulario
		CampoSeleccion forma = (CampoSeleccion) getClientProperty("Forma");
		CampoTexto campoId = (CampoTexto) getClientProperty("Id del torneo");
		CampoTexto campoCompanero = (CampoTexto) getClientProperty("Username del compañero (solo pareja)");
		CampoTexto campoNivel = (CampoTexto) getClientProperty("Nivel declarado (vacío si es socio)");
		try {
			// Texto de la opción elegida: "individual" o "pareja"
			String seleccion = forma.getSeleccion();
			// Validación de la interfaz: sin id no se llama al controlador
			if (campoId.estaVacio()) {
				mostrarErrorFormato("Debe escribir el id del torneo");
				return;
			}
			String idTorneo = campoId.getText().trim();
			String nivelDeclarado = campoNivel.getText().trim();
			// Según la forma elegida se llama a uno u otro método del controlador
			if (seleccion.equals("pareja")) {
				controlador.inscribirPareja(idTorneo, campoCompanero.getText().trim(), nivelDeclarado);
			} else {
				controlador.inscribirseIndividual(idTorneo, nivelDeclarado);
			}
			// Se pide el detalle actualizado del torneo para sacar de él los datos del resumen
			String detalle = controlador.consultarDetalleTorneo(idTorneo);
			String[] lineas = detalle.split("\n");
			// La primera línea trae "cupos libres N". lastIndexOf busca la última aparición del texto;
			// + 13 salta la longitud de "cupos libres " y substring toma lo que sigue; luego split(" \\| ")[0]
			// se queda solo con el número (hasta el siguiente separador). Si no aparece, queda vacío
			String cupos = lineas[0].contains("cupos libres ") ? lineas[0].substring(lineas[0].lastIndexOf("cupos libres ") + 13).split(" \\| ")[0] : "";
			// Busca la última línea de inscripción ("- ...") antes de la sección "Partidos:"
			String inscripcion = "";
			for (int i = 1; i < lineas.length && !lineas[i].startsWith("Partidos:"); i++) {
				// startsWith comprueba si el texto empieza por el prefijo dado
				if (lineas[i].startsWith("- ")) {
					inscripcion = lineas[i];
				}
			}
			// Parte la línea de inscripción en sus campos
			String[] partes = inscripcion.split(" \\| ");
			// Ternarios que protegen el acceso: si el campo no existe se usa ""; replace quita el prefijo de texto
			String tipoCupo = partes.length > 1 ? partes[1].replace("cupo ", "") : "";
			String tarifa = partes.length > 2 ? partes[2].replace("tarifa ", "") : "";
			// Rellena de nuevo la tarjeta de resumen con los datos de la inscripción
			TarjetaResumen resumen = (TarjetaResumen) getClientProperty("resumen");
			resumen.limpiar();
			resumen.agregarFila("Torneo", idTorneo);
			resumen.agregarFila("Tipo de cupo", tipoCupo);
			resumen.agregarFila("Tarifa", "$" + tarifa);
			resumen.agregarFila("Cupos disponibles", cupos);
			resumen.setEstado("Inscrito");
			// Diálogo de éxito con el detalle; después mostrarExito limpia los campos del formulario
			mostrarExito("Inscripción registrada", "Tu inscripción ha sido registrada correctamente.\nID del torneo: " + idTorneo
					+ "\nTipo de cupo: " + tipoCupo + "\nTarifa: $" + tarifa + "\nCupos restantes: " + cupos);
		} catch (ClubSenecaException e) {
			// Sin cupos, torneo cerrado, nivel incorrecto...: el modelo lanza la excepción y se muestra en un DialogoError
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Error de formato
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para retirarse de un torneo, con un aviso de las consecuencias.
	 */
	public void mostrarRetirarse() {
		titulo = "Retirarme de un torneo";
		Tarjeta formulario = new Tarjeta("Datos de inscripcion");
		mostrarFormulario("Gestiona la cancelación de tu inscripción", formulario);
		crearCampo("Identificador del torneo");
		// CajaAviso es una etiqueta resaltada que advierte al usuario
		formulario.add(new CajaAviso("Al retirarte del torneo perderás tu inscripción y se liberará tu cupo."));
		// Aquí los botones se alinean a la derecha (FlowLayout.RIGHT)
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
		botones.setOpaque(false);
		// Botón destructivo (color de alerta) porque la acción cancela la inscripción
		botones.add(new BotonDestructivo("Confirmar retiro", e -> ejecutarRetirarse()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que retire al participante del torneo.
	 */
	private void ejecutarRetirarse() {
		CampoTexto campo = (CampoTexto) getClientProperty("Identificador del torneo");
		try {
			String idTorneo = campo.getText().trim();
			// Lanza ClubSenecaException si no está inscrito o el torneo ya empezó
			controlador.retirarse(idTorneo);
			mostrarExito("Retiro exitoso", "Tu inscripción fue cancelada y el cupo quedó libre.\nID del torneo: " + idTorneo);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}
}

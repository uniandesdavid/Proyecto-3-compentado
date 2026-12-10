// Paquete de la parte gráfica (Swing + JFreeChart) de la sección de gráficas estadísticas.
package interfazgrafica.graficas;

// BorderLayout reparte el panel en zonas NORTH, SOUTH, EAST, WEST y CENTER.
import java.awt.BorderLayout;
// Component es la superclase de todos los elementos visuales.
import java.awt.Component;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// FlowLayout coloca los componentes en fila, uno tras otro.
import java.awt.FlowLayout;
// Font describe un tipo de letra.
import java.awt.Font;
// GridBagConstraints son las reglas de posición de un componente dentro de un GridBagLayout.
import java.awt.GridBagConstraints;
// GridBagLayout es un layout de cuadrícula flexible (fila, columna, estiramiento, alineación...).
import java.awt.GridBagLayout;
// Insets guarda márgenes (arriba, izquierda, abajo, derecha).
import java.awt.Insets;
// LocalDate representa una fecha sin hora (año-mes-día).
import java.time.LocalDate;
// DateTimeParseException es la excepción que lanza LocalDate.parse cuando el texto no es una fecha válida.
import java.time.format.DateTimeParseException;
// Arrays tiene utilidades para arreglos, como asList (ver un arreglo como lista).
import java.util.Arrays;
// HashMap es un diccionario clave -> valor.
import java.util.HashMap;
// List es la interfaz de listas ordenadas.
import java.util.List;

// Box ofrece espacios invisibles fijos o elásticos.
import javax.swing.Box;
// BoxLayout apila componentes en una fila o columna.
import javax.swing.BoxLayout;
// JButton es el botón de Swing.
import javax.swing.JButton;
// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// SwingConstants agrupa constantes de alineación.
import javax.swing.SwingConstants;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;
// DocumentEvent describe un cambio en el texto de un campo.
import javax.swing.event.DocumentEvent;
// DocumentListener es la interfaz que escucha cambios en el texto de un campo (insertar, borrar, cambiar estilo).
import javax.swing.event.DocumentListener;

// Componentes propios del proyecto.
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.Fuentes;
import interfazgrafica.componentes.Iconos;
import interfazgrafica.componentes.Tarjeta;

/**
 * Tarjeta de filtros de la pantalla de gráficas: muestra listas desplegables (equipo, torneo,
 * deporte, mes...) y campos de fecha de inicio y fin, en una rejilla de hasta tres columnas, más
 * los botones "Limpiar" y "Generar". Cada tipo de gráfica pide mostrar solo los filtros que usa.
 * <p>
 * Rol en el diseño: componente de la vista. No sabe qué gráfica se genera: solo guarda los valores
 * elegidos y avisa mediante acciones ({@link Runnable}) registradas por {@link PantallaGraficas},
 * que es quien llama al controlador.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel}; <b>encapsulamiento</b> (los campos son
 * privados y se leen con {@code getFiltro}, {@code getFechaInicio}...); <b>colecciones</b>
 * ({@link HashMap}, {@link List}); <b>lambdas</b> y una <b>clase anónima</b> que implementa
 * {@link DocumentListener}; <b>excepciones</b> ({@link DateTimeParseException}).
 * <p>
 * Nota: además de sus atributos, esta clase guarda estado en "propiedades de cliente" de Swing
 * ({@code putClientProperty}/{@code getClientProperty}): pares clave/valor dentro del propio
 * componente, como "alCambiar", "poblando", "visibles" o "generar".
 */
public class PanelFiltrosGrafica extends JPanel {

	/** Listas desplegables creadas hasta ahora, indexadas por el nombre del filtro (por ejemplo "Equipo"). */
	private HashMap<String, CampoSeleccion> selecciones;
	/** Campo de texto de la fecha de inicio, en formato AAAA-MM-DD. */
	private CampoTexto fechaInicio;
	/** Campo de texto de la fecha de fin, en formato AAAA-MM-DD. */
	private CampoTexto fechaFin;

	/**
	 * Crea el panel de filtros con los dos campos de fecha y sin listas desplegables todavía.
	 */
	public PanelFiltrosGrafica() {
		// Panel con BorderLayout: la tarjeta de filtros irá en el centro.
		super(new BorderLayout());
		setOpaque(false);
		// Diccionario vacío de listas desplegables.
		selecciones = new HashMap<>();
		// Campos de fecha con el formato esperado como texto de ayuda; setName les da un nombre interno.
		fechaInicio = new CampoTexto("AAAA-MM-DD");
		fechaInicio.setName("Fecha de inicio");
		fechaFin = new CampoTexto("AAAA-MM-DD");
		fechaFin.setName("Fecha de fin");
		// En ambos campos de fecha, pulsar Enter dispara un ActionEvent.
		for (CampoTexto fecha : new CampoTexto[] { fechaInicio, fechaFin }) {
			fecha.addActionListener(e -> {
				// Pattern matching: si la propiedad "alCambiar" guarda un Runnable, se ejecuta (vuelve a generar la gráfica).
				if (getClientProperty("alCambiar") instanceof Runnable accion) {
					accion.run();
				}
			});
		}
		// Al inicio no hay filtros visibles: un arreglo vacío.
		putClientProperty("visibles", new String[0]);
	}

	/**
	 * Llena (o vuelve a llenar) la lista desplegable de un filtro, conservando la opción elegida si
	 * sigue existiendo. Si la lista no existía, la crea. Además habilita o deshabilita "Generar"
	 * según haya opciones en todos los filtros visibles.
	 *
	 * @param filtro   nombre del filtro (por ejemplo "Equipo")
	 * @param opciones opciones disponibles para ese filtro
	 */
	public void setOpciones(String filtro, String[] opciones) {
		// get devuelve la lista de ese filtro o null si aún no se ha creado.
		CampoSeleccion seleccion = selecciones.get(filtro);
		// Creación perezosa: la lista se crea la primera vez que se necesita.
		if (seleccion == null) {
			seleccion = new CampoSeleccion(new String[0]);
			seleccion.setName(filtro);
			// Al elegir otra opción en la lista se ejecuta esta lambda.
			seleccion.addActionListener(e -> {
				// Mientras se está llenando la lista por código ("poblando" = TRUE) se ignoran los eventos,
				// para no generar la gráfica varias veces. Boolean.TRUE.equals evita error si la propiedad es null.
				if (Boolean.TRUE.equals(getClientProperty("poblando"))) {
					return;
				}
				// Si hay una acción propia para este filtro ("alCambiar:Equipo", por ejemplo) se ejecuta esa;
				// si no, la acción general "alCambiar".
				if (getClientProperty("alCambiar:" + filtro) instanceof Runnable propia) {
					propia.run();
				} else if (getClientProperty("alCambiar") instanceof Runnable accion) {
					accion.run();
				}
			});
			// Se guarda en el diccionario para reutilizarla después.
			selecciones.put(filtro, seleccion);
		}
		// Se recuerda la opción elegida antes de vaciar la lista.
		String anterior = seleccion.getSeleccion();
		// Marca "poblando" para que los eventos de llenado no disparen la acción.
		putClientProperty("poblando", Boolean.TRUE);
		// removeAllItems vacía la lista y addItem agrega cada opción nueva.
		seleccion.removeAllItems();
		for (String opcion : opciones) {
			seleccion.addItem(opcion);
		}
		// Arrays.asList permite usar contains sobre el arreglo: si la opción anterior sigue existiendo, se vuelve a elegir.
		if (Arrays.asList(opciones).contains(anterior)) {
			seleccion.setSelectedItem(anterior);
		} else if (opciones.length > 0) {
			// Si no, se elige la primera opción.
			seleccion.setSelectedIndex(0);
		}
		// Termina el llenado: los eventos vuelven a tenerse en cuenta.
		putClientProperty("poblando", Boolean.FALSE);
		// Si ya existe el botón "Generar" (se guarda como propiedad), se recalcula si debe estar habilitado.
		if (getClientProperty("generar") instanceof JButton generar) {
			boolean habilitado = true;
			// Se recorren los filtros visibles (cast a String[] porque getClientProperty devuelve Object).
			for (String visible : (String[]) getClientProperty("visibles")) {
				CampoSeleccion campo = selecciones.get(visible);
				// Si algún filtro visible no tiene opciones, no se puede generar la gráfica.
				if (campo != null && campo.getItemCount() == 0) {
					habilitado = false;
				}
			}
			// setEnabled(false) deja el botón gris y sin respuesta a clics.
			generar.setEnabled(habilitado);
		}
	}

	/**
	 * Reconstruye la tarjeta de filtros mostrando solo los indicados, en una rejilla de hasta tres
	 * columnas, junto con los botones "Limpiar" y "Generar".
	 *
	 * @param filtros nombres de los filtros a mostrar; "Fecha inicio" y "Fecha fin" son campos de
	 *                fecha y los demás son listas desplegables
	 */
	public void mostrarSoloFiltros(String[] filtros) {
		// Quita la tarjeta anterior.
		removeAll();
		// Borra las acciones propias de cada filtro (putClientProperty con null elimina la propiedad).
		for (String filtro : selecciones.keySet()) {
			putClientProperty("alCambiar:" + filtro, null);
		}
		// Recuerda qué filtros están visibles ahora.
		putClientProperty("visibles", filtros);
		// Tarjeta contenedora con el encabezado "Filtros" y su icono.
		Tarjeta tarjeta = new Tarjeta();
		JLabel encabezado = new JLabel("Filtros", Iconos.crear("filtro", 16, Colores.TEXTO), SwingConstants.LEFT);
		// "estilo" = TRUE evita que el layout de Tarjeta le aplique la fuente de etiqueta de formulario.
		encabezado.putClientProperty("estilo", Boolean.TRUE);
		encabezado.setIconTextGap(8);
		encabezado.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		encabezado.setForeground(Colores.TEXTO);
		encabezado.setBorder(new EmptyBorder(0, 0, 4, 0));
		tarjeta.add(encabezado);
		// Si la pantalla dejó un panel "variante" (por ejemplo, botones para elegir el tipo de gráfica), se agrega con su etiqueta.
		if (getClientProperty("variante") instanceof JPanel variante) {
			Object texto = getClientProperty("etiquetaVariante");
			// Ternario: si no hay etiqueta se usa texto vacío.
			tarjeta.add(new JLabel(texto == null ? "" : texto.toString()));
			tarjeta.add(variante);
		}
		// Rejilla con GridBagLayout donde cada filtro ocupa una celda (fila, columna).
		JPanel rejilla = new JPanel(new GridBagLayout());
		rejilla.setOpaque(false);
		// Vista de lista del arreglo para usar contains más abajo.
		List<String> lista = Arrays.asList(filtros);
		// Cuenta cuántos filtros son listas desplegables (todo lo que no es fecha).
		int selects = 0;
		for (String filtro : filtros) {
			if (!filtro.equals("Fecha inicio") && !filtro.equals("Fecha fin")) {
				selects++;
			}
		}
		// Posición actual en la rejilla y marca para saber si ya se colocó la primera fecha.
		int columna = 0;
		int fila = 0;
		boolean primeraFecha = true;
		for (String filtro : filtros) {
			// "campo" se declara con el tipo general Component porque puede ser un CampoTexto o un CampoSeleccion.
			Component campo;
			String etiqueta;
			if (filtro.equals("Fecha inicio") || filtro.equals("Fecha fin")) {
				// Se elige el campo de fecha que corresponde (ternario).
				CampoTexto fecha = filtro.equals("Fecha inicio") ? fechaInicio : fechaFin;
				// isBlank: si está vacío o solo con espacios, se pone una fecha por defecto.
				if (fecha.getText().isBlank()) {
					// Inicio: LocalDate.now() es hoy; minusMonths(3) resta tres meses y withDayOfMonth(1) va al día 1.
					// Fin: hoy. toString da el formato AAAA-MM-DD.
					fecha.setText(filtro.equals("Fecha inicio") ? LocalDate.now().minusMonths(3).withDayOfMonth(1).toString()
							: LocalDate.now().toString());
				}
				campo = fecha;
				etiqueta = filtro.equals("Fecha inicio") ? "Fecha de inicio" : "Fecha de fin";
				// Si hay más de una lista desplegable, las fechas empiezan en una fila nueva para quedar juntas.
				if (primeraFecha && selects > 1 && columna > 0) {
					columna = 0;
					fila++;
				}
				primeraFecha = false;
			} else {
				// Si la lista de este filtro no existe todavía, se crea vacía con setOpciones.
				if (!selecciones.containsKey(filtro)) {
					setOpciones(filtro, new String[0]);
				}
				campo = selecciones.get(filtro);
				etiqueta = filtro;
			}
			// Como máximo tres columnas: al llegar a la cuarta se salta a la fila siguiente.
			if (columna == 3) {
				columna = 0;
				fila++;
			}
			// Cada celda es un panel vertical (BoxLayout Y) con el nombre del filtro arriba y el campo debajo.
			JPanel celda = new JPanel();
			celda.setOpaque(false);
			celda.setLayout(new BoxLayout(celda, BoxLayout.Y_AXIS));
			JLabel nombre = new JLabel(etiqueta);
			nombre.setFont(Fuentes.ETIQUETA);
			nombre.setForeground(new java.awt.Color(0x475569));
			nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
			nombre.setBorder(new EmptyBorder(0, 2, 3, 0));
			// setAlignmentX está en JComponent, no en Component: por eso el cast.
			((javax.swing.JComponent) campo).setAlignmentX(Component.LEFT_ALIGNMENT);
			// Tamaño fijo de 180x28 px para todos los campos.
			campo.setPreferredSize(new Dimension(180, 28));
			campo.setMaximumSize(new Dimension(180, 28));
			celda.add(nombre);
			celda.add(campo);
			// Restricciones de la celda: columna y fila actuales, pegada arriba a la izquierda,
			// con 8 px de margen inferior y 16 px a la derecha.
			GridBagConstraints c = new GridBagConstraints();
			c.gridx = columna;
			c.gridy = fila;
			c.anchor = GridBagConstraints.NORTHWEST;
			c.insets = new Insets(0, 0, 8, 16);
			rejilla.add(celda, c);
			columna++;
		}
		// Relleno elástico en la columna 3 con weightx = 1: se queda con el ancho sobrante y empuja las celdas a la izquierda.
		GridBagConstraints relleno = new GridBagConstraints();
		relleno.gridx = 3;
		relleno.gridy = 0;
		relleno.weightx = 1;
		rejilla.add(Box.createHorizontalGlue(), relleno);
		tarjeta.add(rejilla);
		// Caso especial: hay fecha de inicio pero no de fin (rango fijo de 5 días). Se muestra un texto de ayuda.
		if (lista.contains("Fecha inicio") && !lista.contains("Fecha fin")) {
			JLabel ayuda = new JLabel();
			ayuda.putClientProperty("estilo", Boolean.TRUE);
			ayuda.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			ayuda.setForeground(Colores.TEXTO_SECUNDARIO);
			// Lambda guardada en un Runnable: recalcula el texto de ayuda a partir de la fecha de inicio.
			Runnable actualizarAyuda = () -> {
				try {
					// LocalDate.parse convierte un texto AAAA-MM-DD en una fecha; lanza DateTimeParseException si no es válida.
					LocalDate inicio = LocalDate.parse(fechaInicio.getText().trim());
					// plusDays(4) suma 4 días: el rango cubre 5 días contando el inicio.
					ayuda.setText("Rango de 5 días: " + inicio + " a " + inicio.plusDays(4) + " · valores sin impuestos");
				} catch (DateTimeParseException e) {
					// Si el texto aún no es una fecha válida (el usuario está escribiendo), se muestra un texto genérico.
					ayuda.setText("Rango de 5 días: inicio a inicio + 4 · valores sin impuestos");
				}
			};
			// Se calcula una vez al construir.
			actualizarAyuda.run();
			// getDocument devuelve el modelo de texto del campo; addDocumentListener escucha cada cambio en él.
			// Clase anónima que implementa los tres métodos de la interfaz DocumentListener.
			fechaInicio.getDocument().addDocumentListener(new DocumentListener() {
				/**
				 * Se llama al insertar texto.
				 *
				 * @param e datos del cambio (no se usan)
				 */
				@Override
				public void insertUpdate(DocumentEvent e) {
					actualizarAyuda.run();
				}

				/**
				 * Se llama al borrar texto.
				 *
				 * @param e datos del cambio (no se usan)
				 */
				@Override
				public void removeUpdate(DocumentEvent e) {
					actualizarAyuda.run();
				}

				/**
				 * Se llama al cambiar atributos del texto (estilo).
				 *
				 * @param e datos del cambio (no se usan)
				 */
				@Override
				public void changedUpdate(DocumentEvent e) {
					actualizarAyuda.run();
				}
			});
			tarjeta.add(ayuda);
		}
		// Fila de botones alineada a la izquierda.
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// "Generar" ejecuta la acción general "alCambiar" si está registrada.
		BotonPrincipal generar = new BotonPrincipal("Generar", e -> {
			if (getClientProperty("alCambiar") instanceof Runnable accion) {
				accion.run();
			}
		});
		// "Limpiar" vuelve todos los filtros a su valor inicial.
		botones.add(new BotonSecundario("Limpiar", e -> {
			// Se evita que cada cambio de selección dispare la acción.
			putClientProperty("poblando", Boolean.TRUE);
			// values() recorre todas las listas desplegables y elige la primera opción de cada una.
			for (CampoSeleccion seleccion : selecciones.values()) {
				if (seleccion.getItemCount() > 0) {
					seleccion.setSelectedIndex(0);
				}
			}
			putClientProperty("poblando", Boolean.FALSE);
			// Fechas por defecto: hace tres meses (día 1) hasta hoy.
			fechaInicio.setText(LocalDate.now().minusMonths(3).withDayOfMonth(1).toString());
			fechaFin.setText(LocalDate.now().toString());
			// Si hay acción "alLimpiar" registrada, se ejecuta.
			if (getClientProperty("alLimpiar") instanceof Runnable accion) {
				accion.run();
			}
		}));
		// Espacio de 10 px entre "Limpiar" y "Generar".
		botones.add(Box.createHorizontalStrut(10));
		botones.add(generar);
		// Se guarda el botón como propiedad para que setOpciones pueda habilitarlo o deshabilitarlo después.
		putClientProperty("generar", generar);
		// "Generar" solo se habilita si ningún filtro visible está sin opciones.
		boolean habilitado = true;
		for (String filtro : filtros) {
			CampoSeleccion campo = selecciones.get(filtro);
			if (campo != null && campo.getItemCount() == 0) {
				habilitado = false;
			}
		}
		generar.setEnabled(habilitado);
		tarjeta.add(botones);
		// La tarjeta en el centro del panel; recalcular y redibujar.
		add(tarjeta, BorderLayout.CENTER);
		revalidate();
		repaint();
	}

	/**
	 * Registra la acción general que se ejecuta al cambiar un filtro o pulsar "Generar".
	 *
	 * @param accion código a ejecutar (normalmente, volver a generar la gráfica)
	 */
	public void setAlCambiar(Runnable accion) {
		// Se guarda como propiedad de cliente "alCambiar".
		putClientProperty("alCambiar", accion);
	}

	/**
	 * Registra una acción propia para un filtro concreto, que reemplaza a la general cuando ese
	 * filtro cambia (por ejemplo, al cambiar el deporte hay que recargar la lista de equipos).
	 *
	 * @param filtro nombre del filtro
	 * @param accion código a ejecutar cuando cambie ese filtro
	 */
	public void setAlCambiarFiltro(String filtro, Runnable accion) {
		// La clave combina el prefijo y el nombre del filtro, por ejemplo "alCambiar:Deporte".
		putClientProperty("alCambiar:" + filtro, accion);
	}

	/**
	 * Devuelve el valor elegido en un filtro, sin el texto descriptivo que vaya después de " · ".
	 *
	 * @param filtro nombre del filtro
	 * @return el valor elegido, o cadena vacía si el filtro no existe
	 */
	public String getFiltro(String filtro) {
		CampoSeleccion seleccion = selecciones.get(filtro);
		// Si el filtro no existe se devuelve "" (no null) para no provocar errores a quien llama.
		if (seleccion == null) {
			return "";
		}
		String texto = seleccion.getSeleccion();
		// Algunas opciones vienen como "valor · descripción"; indexOf encuentra el separador (-1 si no está).
		int separador = texto.indexOf(" · ");
		// Si hay separador, substring toma solo lo anterior; trim quita espacios sobrantes.
		return separador >= 0 ? texto.substring(0, separador).trim() : texto.trim();
	}

	/**
	 * Lee la fecha de inicio escrita por el usuario.
	 *
	 * @return la fecha de inicio
	 * @throws DateTimeParseException si el texto no tiene el formato AAAA-MM-DD; el mensaje explica el formato
	 */
	public LocalDate getFechaInicio() {
		try {
			// LocalDate.parse convierte el texto (sin espacios gracias a trim) en una fecha.
			return LocalDate.parse(fechaInicio.getText().trim());
		} catch (DateTimeParseException e) {
			// Se captura la excepción original y se lanza una nueva con un mensaje en español para el usuario,
			// conservando el texto que se intentó leer (getParsedString) y la posición del error (getErrorIndex).
			throw new DateTimeParseException("La fecha de inicio debe tener el formato AAAA-MM-DD", e.getParsedString(),
					e.getErrorIndex());
		}
	}

	/**
	 * Lee la fecha de fin escrita por el usuario.
	 *
	 * @return la fecha de fin
	 * @throws DateTimeParseException si el texto no tiene el formato AAAA-MM-DD; el mensaje explica el formato
	 */
	public LocalDate getFechaFin() {
		try {
			// Conversión de texto a fecha.
			return LocalDate.parse(fechaFin.getText().trim());
		} catch (DateTimeParseException e) {
			// Se vuelve a lanzar con un mensaje claro para mostrarlo en el diálogo de error.
			throw new DateTimeParseException("La fecha de fin debe tener el formato AAAA-MM-DD", e.getParsedString(),
					e.getErrorIndex());
		}
	}
}

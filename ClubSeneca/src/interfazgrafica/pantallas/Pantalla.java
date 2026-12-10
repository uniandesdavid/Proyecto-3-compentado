package interfazgrafica.pantallas;

// Component es la clase base de AWT de la que heredan todos los elementos visuales (botones, campos, paneles...)
import java.awt.Component;
// Container es un Component que puede contener otros componentes (por ejemplo un JPanel)
import java.awt.Container;
// Font representa un tipo de letra (familia, estilo y tamaño)
import java.awt.Font;
// GridBagConstraints guarda las reglas de colocación de un componente dentro de un GridBagLayout
import java.awt.GridBagConstraints;
// GridBagLayout es el administrador de diseño que coloca componentes en una rejilla flexible
import java.awt.GridBagLayout;
// Insets son los márgenes (arriba, izquierda, abajo, derecha) alrededor de un componente
import java.awt.Insets;
// Window es la ventana de nivel superior (JFrame, JDialog) que contiene a un componente
import java.awt.Window;
// LocalDate representa una fecha sin hora (año-mes-día)
import java.time.LocalDate;
// DateTimeParseException se lanza cuando un texto no tiene el formato de fecha esperado
import java.time.format.DateTimeParseException;
// ArrayDeque es una cola/pila implementada con un arreglo redimensionable
import java.util.ArrayDeque;
// ArrayList es una lista basada en un arreglo que crece automáticamente
import java.util.ArrayList;
// Arrays trae utilidades estáticas para trabajar con arreglos (convertir a lista, copiar, hacer streams...)
import java.util.Arrays;
// Deque es la interfaz de una cola doble: se puede insertar y sacar por ambos extremos
import java.util.Deque;
// List es la interfaz general de las listas ordenadas
import java.util.List;

// JFrame es la ventana principal de una aplicación Swing
import javax.swing.JFrame;
// JLabel es una etiqueta que muestra texto (o un icono) sin que el usuario lo pueda editar
import javax.swing.JLabel;
// JPanel es un contenedor genérico de Swing donde se agregan otros componentes
import javax.swing.JPanel;
// JPasswordField es un campo de texto que oculta lo escrito (para contraseñas)
import javax.swing.JPasswordField;
// JRadioButton es un botón de opción: dentro de un grupo solo uno puede estar marcado
import javax.swing.JRadioButton;
// JTextArea es un área de texto de varias líneas
import javax.swing.JTextArea;
// SwingUtilities trae métodos de ayuda para Swing, como buscar la ventana que contiene a un componente
import javax.swing.SwingUtilities;
// EmptyBorder es un borde invisible que solo deja espacio (relleno) alrededor del componente
import javax.swing.border.EmptyBorder;

// Excepción base del proyecto: todos los errores de reglas del club heredan de ella
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto (heredan de clases de Swing y les dan el estilo del club)
import interfazgrafica.componentes.CampoSeleccion;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.DialogoError;
import interfazgrafica.componentes.DialogoExito;
import interfazgrafica.componentes.EstadoVacio;
import interfazgrafica.componentes.Fuentes;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.SelectorHoras;
import interfazgrafica.componentes.TablaSimple;
import interfazgrafica.componentes.Tarjeta;
// Panel del rol (socio, entrenador, administrador...) al que pertenece cada pantalla
import interfazgrafica.paneles.PanelRol;

/**
 * Clase base de todas las pantallas de la interfaz gráfica del Club Deportivo Séneca.
 * <p>
 * Papel en el diseño: capa de interfaz (vista). Una pantalla dibuja un formulario,
 * lee lo que escribe el usuario, llama al controlador de su rol y muestra el
 * resultado o el error. Nunca contiene reglas del negocio: esas viven en el modelo,
 * al que se llega a través de los controladores.
 * <p>
 * Ofrece a sus subclases utilidades comunes:
 * <ul>
 * <li>armar un formulario con título, subtítulo y una {@link Tarjeta};</li>
 * <li>crear campos de texto y listas desplegables y guardarlos para leerlos luego;</li>
 * <li>convertir el texto de un campo en número, decimal, fecha o lista;</li>
 * <li>mostrar diálogos de éxito y de error ({@link DialogoExito}, {@link DialogoError});</li>
 * <li>mostrar resultados como tabla o como texto, y limpiar el formulario.</li>
 * </ul>
 * Quién la usa: la heredan todas las clases de {@code interfazgrafica.pantallas} y
 * {@code interfazgrafica.pantallasadministrador}; los {@link PanelRol} crean esas
 * pantallas, registran con {@code putClientProperty} qué método abre cada opción y las
 * muestran con {@code PanelRol.abrirOpcion}.
 * <p>
 * Conceptos de POO: es una clase abstracta (no se puede instanciar directamente,
 * solo sus subclases), hereda de {@link JPanel} (por eso "es un" panel de Swing y se
 * puede meter en una ventana) y usa atributos y métodos {@code protected} para que
 * las subclases los reutilicen (herencia de comportamiento).
 */
public abstract class Pantalla extends JPanel {

	/** Título grande que se muestra arriba de la pantalla; protected para que cada subclase lo cambie según la opción abierta. */
	protected String titulo;
	/** Panel del rol que contiene a esta pantalla (se guarda como referencia al "dueño"). */
	private PanelRol panel;
	/** Tarjeta del formulario que se está mostrando ahora (lista de 0 o 1 elemento); ahí agrega crearCampo los campos. */
	private List<Tarjeta> formulario;

	/**
	 * Crea la pantalla vacía y configura su aspecto y su administrador de diseño.
	 *
	 * @param panel  panel del rol al que pertenece la pantalla
	 * @param titulo título inicial de la pantalla
	 */
	public Pantalla(PanelRol panel, String titulo) {
		// Guarda las referencias recibidas en los atributos del objeto (this distingue el atributo del parámetro)
		this.panel = panel;
		this.titulo = titulo;
		// Lista vacía donde se guardará la tarjeta del formulario actual
		formulario = new ArrayList<>();
		// setBackground (heredado de JComponent) pone el color de fondo del panel
		setBackground(Colores.FONDO);
		// setBorder con un EmptyBorder deja un margen interior: 16 px arriba, 22 a la izquierda, 22 abajo y 22 a la derecha
		setBorder(new EmptyBorder(16, 22, 22, 22));
		// setLayout elige el administrador de diseño. Aquí se crea una clase anónima que hereda de GridBagLayout
		// y sobrescribe addLayoutComponent para que cada componente agregado quede en una fila nueva, a todo el ancho
		setLayout(new GridBagLayout() {
			/**
			 * Se llama automáticamente cada vez que se hace add(componente) sobre la pantalla.
			 * Si no se dieron restricciones propias, aplica unas por defecto: una columna, filas sucesivas.
			 *
			 * @param componente    componente que se está agregando
			 * @param restricciones restricciones que se pasaron en add (puede ser null)
			 */
			@Override
			public void addLayoutComponent(Component componente, Object restricciones) {
				// Restricciones por defecto para el componente
				GridBagConstraints c = new GridBagConstraints();
				// gridx = 0: todo va en la primera (y única) columna
				c.gridx = 0;
				// RELATIVE: cada componente se coloca en la fila siguiente al anterior
				c.gridy = GridBagConstraints.RELATIVE;
				// weightx = 1: la columna se queda con todo el ancho sobrante
				c.weightx = 1;
				// HORIZONTAL: el componente se estira a lo ancho de su celda
				c.fill = GridBagConstraints.HORIZONTAL;
				// NORTHWEST: si sobra espacio, el componente se pega arriba a la izquierda
				c.anchor = GridBagConstraints.NORTHWEST;
				// 10 px de separación debajo de cada componente
				c.insets = new Insets(0, 0, 10, 0);
				// Ternario: si ya venían restricciones de tipo GridBagConstraints se respetan; si no, se usan las de por defecto.
				// super.addLayoutComponent llama al método original de GridBagLayout para que haga el trabajo real
				super.addLayoutComponent(componente, restricciones instanceof GridBagConstraints ? restricciones : c);
			}
		});
	}

	/**
	 * Borra todo lo que hay en la pantalla y dibuja el encabezado (título y subtítulo)
	 * seguido de la tarjeta del formulario. Las subclases lo llaman al principio de
	 * cada método {@code mostrarXxx} y luego agregan los campos.
	 *
	 * @param subtitulo  texto pequeño bajo el título; si es null se deja vacío
	 * @param formulario tarjeta donde irán los campos; si es null solo se dibuja el encabezado
	 */
	protected void mostrarFormulario(String subtitulo, Tarjeta formulario) {
		// removeAll (heredado de Container) quita todos los componentes hijos de la pantalla
		removeAll();
		// Olvida la tarjeta del formulario anterior
		this.formulario.clear();
		// Etiqueta con el título grande, con la fuente y el color del estilo del club
		JLabel etiquetaTitulo = new JLabel(titulo);
		etiquetaTitulo.setFont(Fuentes.TITULO);
		// setForeground pone el color del texto
		etiquetaTitulo.setForeground(Colores.TEXTO);
		// add agrega el componente a la pantalla; el GridBagLayout de arriba lo pone en una fila nueva
		add(etiquetaTitulo);
		// Ternario: si el subtítulo es null se usa el texto vacío para no mostrar "null"
		JLabel etiquetaSubtitulo = new JLabel(subtitulo == null ? "" : subtitulo);
		etiquetaSubtitulo.setFont(Fuentes.SUBTITULO);
		etiquetaSubtitulo.setForeground(Colores.TEXTO_SECUNDARIO);
		// Pequeño margen de 2 px por debajo del subtítulo
		etiquetaSubtitulo.setBorder(new EmptyBorder(0, 0, 2, 0));
		add(etiquetaSubtitulo);
		// Solo si se pasó una tarjeta: se recuerda (para crearCampo) y se agrega a la pantalla
		if (formulario != null) {
			this.formulario.add(formulario);
			add(formulario);
		}
		// revalidate le pide a Swing que recalcule la posición y el tamaño de los componentes
		revalidate();
		// repaint le pide a Swing que vuelva a dibujar la pantalla
		repaint();
	}

	/**
	 * Crea un campo de texto con una etiqueta encima y lo agrega a la tarjeta del
	 * formulario actual. El campo se guarda como "propiedad de cliente" de la pantalla
	 * con la etiqueta como clave, para que el método que ejecuta la acción lo recupere
	 * con {@code getClientProperty(etiqueta)}.
	 *
	 * @param etiqueta texto que se muestra encima del campo; también es la clave para recuperarlo
	 * @return el campo creado
	 */
	protected CampoTexto crearCampo(String etiqueta) {
		// CampoTexto es un JTextField con estilo propio; "" significa que no tiene texto de ayuda (placeholder)
		CampoTexto campo = new CampoTexto("");
		// setName le da un nombre al componente; se usa en los mensajes de error de formato (leerEntero, leerFecha...)
		campo.setName(etiqueta);
		// Solo se agrega a la vista si hay una tarjeta de formulario abierta
		if (!formulario.isEmpty()) {
			// Toma la última (y única) tarjeta de la lista
			Tarjeta actual = formulario.get(formulario.size() - 1);
			// Primero la etiqueta y debajo el campo (el diseño de Tarjeta los apila en columna)
			actual.add(new JLabel(etiqueta));
			actual.add(campo);
		}
		// putClientProperty guarda un par clave-valor dentro del componente (un pequeño mapa que trae todo JComponent)
		putClientProperty(etiqueta, campo);
		return campo;
	}

	/**
	 * Crea una lista desplegable ({@link CampoSeleccion}, que hereda de {@code JComboBox})
	 * con una etiqueta encima y la agrega a la tarjeta del formulario actual.
	 *
	 * @param etiqueta texto que se muestra encima; también es la clave para recuperarla
	 * @param opciones opciones que se podrán elegir
	 * @return la lista desplegable creada
	 */
	protected CampoSeleccion crearSeleccion(String etiqueta, String[] opciones) {
		// Crea el JComboBox con las opciones recibidas
		CampoSeleccion seleccion = new CampoSeleccion(opciones);
		seleccion.setName(etiqueta);
		// Igual que en crearCampo: si hay tarjeta abierta, se agrega etiqueta + lista
		if (!formulario.isEmpty()) {
			Tarjeta actual = formulario.get(formulario.size() - 1);
			actual.add(new JLabel(etiqueta));
			actual.add(seleccion);
		}
		// Se guarda con la etiqueta como clave para recuperarla luego
		putClientProperty(etiqueta, seleccion);
		return seleccion;
	}

	/**
	 * Lee el texto de un campo y lo convierte en número entero.
	 *
	 * @param campo campo a leer
	 * @return el número escrito
	 * @throws NumberFormatException si el texto no es un entero; el mensaje nombra el campo
	 *                               para que el usuario sepa cuál corregir
	 */
	protected int leerEntero(CampoTexto campo) {
		try {
			// getText devuelve lo escrito; trim quita espacios al inicio y al final;
			// Integer.parseInt convierte el texto en int y lanza NumberFormatException si no puede
			return Integer.parseInt(campo.getText().trim());
		} catch (NumberFormatException e) {
			// Se captura la excepción original (con un mensaje técnico en inglés) y se relanza otra
			// del mismo tipo con un mensaje claro en español que nombra el campo
			throw new NumberFormatException("El campo «" + campo.getName() + "» debe ser un número entero");
		}
	}

	/**
	 * Lee el texto de un campo y lo convierte en número decimal; acepta coma o punto decimal.
	 *
	 * @param campo campo a leer
	 * @return el número escrito
	 * @throws NumberFormatException si el texto no es un número
	 */
	protected float leerDecimal(CampoTexto campo) {
		try {
			// replace(',', '.') cambia la coma por punto para aceptar "12,5";
			// Float.parseFloat convierte el texto en float y lanza NumberFormatException si no puede
			return Float.parseFloat(campo.getText().trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			// Se relanza con un mensaje en español que dice qué campo está mal
			throw new NumberFormatException("El campo «" + campo.getName() + "» debe ser un número");
		}
	}

	/**
	 * Lee el texto de un campo y lo convierte en fecha con formato yyyy-MM-dd.
	 *
	 * @param campo campo a leer
	 * @return la fecha escrita
	 * @throws DateTimeParseException si el texto no es una fecha válida con ese formato
	 */
	protected LocalDate leerFecha(CampoTexto campo) {
		try {
			// LocalDate.parse convierte un texto AAAA-MM-DD en una fecha; si no puede lanza DateTimeParseException
			return LocalDate.parse(campo.getText().trim());
		} catch (DateTimeParseException e) {
			// Se relanza con un mensaje en español; DateTimeParseException exige además el texto
			// que se intentó leer (getParsedString) y la posición donde falló (getErrorIndex)
			throw new DateTimeParseException("El campo «" + campo.getName() + "» debe ser una fecha con el formato yyyy-MM-dd",
					e.getParsedString(), e.getErrorIndex());
		}
	}

	/**
	 * Lee un campo con números separados por coma, que también puede tener rangos.
	 * Por ejemplo "8-11,14" se convierte en {8, 9, 10, 11, 14}.
	 *
	 * @param campo campo a leer
	 * @return arreglo con todos los números (los rangos se expanden)
	 * @throws NumberFormatException si alguna parte no es un número o un rango válido
	 */
	protected int[] leerEnteros(CampoTexto campo) {
		try {
			// Lista donde se van acumulando los números leídos
			List<Integer> valores = new ArrayList<>();
			// Recorre cada parte separada por comas (leerLista ya quita espacios y partes vacías)
			for (String parte : leerLista(campo)) {
				// Si la parte tiene un guion es un rango "inicio-fin"
				if (parte.contains("-")) {
					// split("-") parte el texto en dos: rango[0] es el inicio y rango[1] el fin
					String[] rango = parte.split("-");
					// Recorre desde el inicio hasta el fin (incluido) y agrega cada número
					for (int v = Integer.parseInt(rango[0].trim()); v <= Integer.parseInt(rango[1].trim()); v++) {
						// add hace autoboxing: el int v se convierte solo en un objeto Integer
						valores.add(v);
					}
				} else {
					// Si no es rango, es un único número
					valores.add(Integer.parseInt(parte));
				}
			}
			// Stream: mapToInt(Integer::intValue) convierte cada Integer en int primitivo
			// (referencia a método) y toArray junta todo en un int[]
			return valores.stream().mapToInt(Integer::intValue).toArray();
		} catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
			// Multi-catch: captura dos tipos de excepción en un solo bloque.
			// ArrayIndexOutOfBoundsException ocurre si un rango está incompleto, por ejemplo "8-"
			throw new NumberFormatException("El campo «" + campo.getName() + "» debe tener números o rangos, por ejemplo 8-11,14");
		}
	}

	/**
	 * Lee un campo con valores separados por coma y los devuelve como arreglo de textos,
	 * sin espacios sobrantes y sin elementos vacíos.
	 *
	 * @param campo campo a leer
	 * @return arreglo con cada valor; vacío si el campo está vacío
	 */
	protected String[] leerLista(CampoTexto campo) {
		String texto = campo.getText().trim();
		// Si no se escribió nada se devuelve un arreglo de tamaño 0 (y no null) para evitar NullPointerException
		if (texto.isEmpty()) {
			return new String[0];
		}
		// Stream de las partes separadas por coma:
		// Arrays.stream convierte el arreglo en un stream; map(String::trim) quita espacios a cada parte;
		// filter con la lambda s -> !s.isEmpty() descarta las partes vacías;
		// toArray(String[]::new) junta el resultado en un nuevo String[]
		return Arrays.stream(texto.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new);
	}

	/**
	 * Muestra un diálogo de éxito y después limpia el formulario.
	 * La primera línea del mensaje es el texto principal; el resto son detalles.
	 *
	 * @param titulo  título del diálogo
	 * @param mensaje texto del diálogo; las líneas se separan con "\n"
	 */
	protected void mostrarExito(String titulo, String mensaje) {
		// SwingUtilities.getWindowAncestor busca la ventana (JFrame) que contiene a esta pantalla, para centrar el diálogo sobre ella
		Window ventana = SwingUtilities.getWindowAncestor(this);
		// split("\n") parte el mensaje en líneas
		String[] lineas = mensaje.split("\n");
		// Pattern matching: "ventana instanceof JFrame marco" comprueba el tipo y, si es JFrame, lo guarda ya convertido en "marco".
		// Arrays.copyOfRange copia las líneas desde la 1 hasta el final (los detalles, sin la primera).
		// mostrar() hace visible el diálogo; al ser modal, el código espera aquí hasta que el usuario lo cierre
		new DialogoExito(ventana instanceof JFrame marco ? marco : null, titulo, lineas[0], Arrays.copyOfRange(lineas, 1, lineas.length))
				.mostrar();
		// Tras una operación exitosa se vacían los campos para empezar de nuevo
		limpiar();
	}

	/**
	 * Muestra un {@link DialogoError} con el mensaje de una excepción del modelo.
	 * <p>
	 * Así llegan los errores del modelo a la pantalla: una clase del modelo lanza una
	 * subclase de {@link ClubSenecaException} (por ejemplo, "la instalación no está
	 * disponible"), el controlador la deja pasar con {@code throws}, y la pantalla la
	 * captura en su {@code catch (ClubSenecaException e)} y llama a este método.
	 *
	 * @param error excepción capturada; su mensaje se muestra al usuario
	 */
	protected void mostrarError(ClubSenecaException error) {
		// Busca la ventana que contiene la pantalla para que el diálogo salga encima de ella
		Window ventana = SwingUtilities.getWindowAncestor(this);
		// getMessage devuelve el texto con el que se creó la excepción en el modelo
		new DialogoError(ventana instanceof JFrame marco ? marco : null, "Error", error.getMessage()).mostrar();
	}

	/**
	 * Muestra un {@link DialogoError} con un mensaje de error de formato (por ejemplo
	 * un número o una fecha mal escritos). Estos errores no vienen del modelo sino de
	 * los métodos {@code leerXxx} de esta clase.
	 *
	 * @param mensaje texto a mostrar
	 */
	protected void mostrarErrorFormato(String mensaje) {
		Window ventana = SwingUtilities.getWindowAncestor(this);
		// Mismo diálogo que mostrarError, pero con un texto recibido directamente
		new DialogoError(ventana instanceof JFrame marco ? marco : null, "Error", mensaje).mostrar();
	}

	/**
	 * Muestra un resultado debajo del formulario, reemplazando cualquier resultado anterior.
	 * Si el texto tiene forma de tabla (líneas con columnas separadas por " | " y la
	 * primera línea como encabezado) se muestra en una {@link TablaSimple}; si no, en un
	 * área de texto de solo lectura.
	 *
	 * @param titulo título del bloque de resultado
	 * @param texto  texto que devolvió el controlador
	 */
	protected void mostrarResultado(String titulo, String texto) {
		// getComponents devuelve un arreglo con los hijos directos de la pantalla
		for (Component componente : getComponents()) {
			// Pattern matching con instanceof: si es un JPanel o un JLabel marcado con la propiedad "resultado"
			// es un resultado anterior. Boolean.TRUE.equals(...) evita un NullPointerException si la propiedad no existe.
			// && se evalúa antes que ||, así que la condición es (JPanel marcado) o (JLabel marcado)
			if (componente instanceof JPanel resultado && Boolean.TRUE.equals(resultado.getClientProperty("resultado"))
					|| componente instanceof JLabel etiqueta && Boolean.TRUE.equals(etiqueta.getClientProperty("resultado"))) {
				// Se quita el resultado viejo de la pantalla
				remove(componente);
			}
		}
		// Etiqueta con el título del resultado; Font(familia, estilo, tamaño) crea la fuente
		JLabel etiquetaTitulo = new JLabel(titulo);
		etiquetaTitulo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		etiquetaTitulo.setForeground(Colores.TEXTO);
		// Se marca como "resultado" para poder borrarla la próxima vez
		etiquetaTitulo.putClientProperty("resultado", Boolean.TRUE);
		add(etiquetaTitulo);
		// Tarjeta blanca que contendrá la tabla o el texto, también marcada como resultado
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.putClientProperty("resultado", Boolean.TRUE);
		// Se parte el texto en líneas
		String[] lineas = texto.split("\n");
		// split usa expresiones regulares: " \\| " busca el separador " | " (la barra se escapa porque | significa "o")
		int columnas = lineas[0].split(" \\| ").length;
		// Se considera tabla si hay más de una línea y más de una columna...
		boolean tabular = lineas.length > 1 && columnas > 1;
		for (String linea : lineas) {
			// ...y si todas las líneas no vacías tienen el mismo número de columnas que el encabezado
			tabular = tabular && (linea.isBlank() || linea.split(" \\| ").length == columnas);
		}
		if (tabular) {
			// La primera línea son los nombres de las columnas
			TablaSimple tabla = new TablaSimple(lineas[0].split(" \\| "));
			// Cada línea siguiente es una fila de la tabla
			List<String[]> filas = new ArrayList<>();
			for (int i = 1; i < lineas.length; i++) {
				// isBlank devuelve true si la línea está vacía o solo tiene espacios: esas se ignoran
				if (!lineas[i].isBlank()) {
					filas.add(lineas[i].split(" \\| "));
				}
			}
			// setFilas carga las filas en el DefaultTableModel de la JTable interna
			tabla.setFilas(filas);
			tarjeta.add(tabla);
		} else {
			// Si no es tabla, se muestra el texto tal cual en un JTextArea
			JTextArea area = new JTextArea(texto);
			// No editable: el usuario solo puede leerlo
			area.setEditable(false);
			// setLineWrap parte las líneas largas; setWrapStyleWord hace que se corten entre palabras
			area.setLineWrap(true);
			area.setWrapStyleWord(true);
			// Ancho preferido aproximado de 30 caracteres
			area.setColumns(30);
			// setOpaque(false) hace transparente el fondo para que se vea el blanco de la tarjeta
			area.setOpaque(false);
			// Fuente monoespaciada (todas las letras miden lo mismo) para que el texto quede alineado
			area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
			area.setForeground(Colores.TEXTO);
			tarjeta.add(area);
		}
		add(tarjeta);
		// Recalcula el diseño y redibuja para que se vea el resultado nuevo
		revalidate();
		repaint();
	}

	/**
	 * Muestra un aviso de "no hay datos" ({@link EstadoVacio}) debajo del formulario,
	 * reemplazando cualquier resultado anterior.
	 *
	 * @param titulo título del aviso
	 * @param texto  explicación del aviso
	 */
	protected void mostrarEstadoVacio(String titulo, String texto) {
		// Igual que en mostrarResultado: borra los resultados anteriores marcados con "resultado"
		for (Component componente : getComponents()) {
			if (componente instanceof JPanel resultado && Boolean.TRUE.equals(resultado.getClientProperty("resultado"))
					|| componente instanceof JLabel etiqueta && Boolean.TRUE.equals(etiqueta.getClientProperty("resultado"))) {
				remove(componente);
			}
		}
		// Tarjeta marcada como resultado que contiene el aviso de estado vacío
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.putClientProperty("resultado", Boolean.TRUE);
		tarjeta.add(new EstadoVacio(titulo, texto));
		add(tarjeta);
		revalidate();
		repaint();
	}

	/**
	 * Deja el formulario como recién abierto: vacía los campos de texto y contraseña,
	 * vuelve las listas desplegables y los grupos de radio a su primera opción, limpia los
	 * selectores de horas y quita los resultados mostrados.
	 * <p>
	 * Recorre todo el árbol de componentes (no solo los hijos directos) con una pila,
	 * sin usar recursión. Es público porque {@code PanelRol.abrirOpcion} lo llama antes
	 * de abrir cada opción.
	 */
	public void limpiar() {
		// Pila de componentes por revisar; empieza con los hijos directos de la pantalla.
		// Arrays.asList convierte el arreglo en lista y ArrayDeque la copia en una cola doble
		Deque<Component> pendientes = new ArrayDeque<>(Arrays.asList(getComponents()));
		// Mientras queden componentes por revisar
		while (!pendientes.isEmpty()) {
			// pop saca el primer elemento de la cola
			Component componente = pendientes.pop();
			// Cadena de pattern matching: según el tipo real del componente se limpia de una forma u otra.
			// El orden importa: CampoTexto también es un Container, por eso se pregunta antes
			if (componente instanceof CampoTexto campo) {
				// Campo de texto: se borra lo escrito
				campo.setText("");
			} else if (componente instanceof JPasswordField clave) {
				// Campo de contraseña: también se vacía
				clave.setText("");
			} else if (componente instanceof CampoSeleccion seleccion) {
				// Lista desplegable: si tiene opciones, se vuelve a la primera (índice 0)
				if (seleccion.getItemCount() > 0) {
					seleccion.setSelectedIndex(0);
				}
			} else if (componente instanceof GrupoRadio grupo) {
				// Grupo de botones de radio: se marca el primero.
				// getComponent(0) devuelve un Component, por eso se convierte (cast) a JRadioButton
				if (grupo.getComponentCount() > 0) {
					((JRadioButton) grupo.getComponent(0)).setSelected(true);
				}
			} else if (componente instanceof SelectorHoras horas) {
				// Selector de horas: tiene su propio método para desmarcar todas las horas
				horas.limpiar();
			} else if (componente instanceof Container contenedor) {
				// Cualquier otro contenedor (paneles, tarjetas...): se agregan sus hijos a la pila para revisarlos también
				pendientes.addAll(Arrays.asList(contenedor.getComponents()));
			}
			// Además, si es un resultado mostrado (JPanel o JLabel marcado) y es hijo directo de la pantalla, se quita
			if (componente instanceof JPanel resultado && Boolean.TRUE.equals(resultado.getClientProperty("resultado"))
					|| componente instanceof JLabel etiqueta && Boolean.TRUE.equals(etiqueta.getClientProperty("resultado"))) {
				// getParent devuelve el contenedor del componente; solo se quitan los que cuelgan directamente de esta pantalla
				if (componente.getParent() == this) {
					remove(componente);
				}
			}
		}
		// Recalcula el diseño y redibuja la pantalla ya limpia
		revalidate();
		repaint();
	}
}

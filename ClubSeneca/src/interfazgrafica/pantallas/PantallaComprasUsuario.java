package interfazgrafica.pantallas;

// FlowLayout coloca los componentes uno al lado del otro, en fila, como palabras en un renglón
import java.awt.FlowLayout;
// DateTimeException es la excepción general de java.time para fechas u horas inválidas
import java.time.DateTimeException;

// Box trae componentes invisibles de relleno, como un espacio horizontal fijo entre botones
import javax.swing.Box;
// JLabel muestra un texto fijo (una etiqueta)
import javax.swing.JLabel;
// JPanel es un contenedor genérico donde se agrupan otros componentes
import javax.swing.JPanel;

// Controlador de los usuarios del club (socios y empleados): por él pasan las compras
import controladores.ControladorUsuario;
// Excepción base de los errores de reglas del club
import excepciones.ClubSenecaException;
// Componentes visuales propios del proyecto
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CajaAviso;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.componentes.TarjetaResumen;
// Panel del rol que contiene a esta pantalla
import interfazgrafica.paneles.PanelRol;

/**
 * Pantalla de las compras de un usuario del club (socio o empleado) en la tienda
 * y en la cafetería.
 * <p>
 * Papel en el diseño: capa de interfaz. Cada opción tiene dos métodos:
 * {@code mostrarXxx} dibuja el formulario y {@code ejecutarXxx} lee los campos,
 * llama al {@link ControladorUsuario} y muestra el resultado o el error.
 * Opciones: comprar, cotizar en la cafetería, consultar alérgenos, consumir una
 * bebida, consultar puntos de fidelidad y consultar bonos.
 * <p>
 * Quién la usa: la crea {@code PanelUsuario}, que registra cada método
 * {@code mostrarXxx} como un {@code Runnable} con {@code putClientProperty} para
 * abrirlo cuando el usuario elige la opción en el menú.
 * <p>
 * Conceptos de POO: hereda de {@link Pantalla} (y por tanto de {@code JPanel}) y
 * reutiliza sus métodos protegidos ({@code crearCampo}, {@code leerEnteros},
 * {@code mostrarError}...).
 */
public class PantallaComprasUsuario extends Pantalla {

	/** Controlador al que se le piden las operaciones de compra; la pantalla no habla directamente con el modelo. */
	private ControladorUsuario controlador;

	/**
	 * Crea la pantalla de compras.
	 *
	 * @param panel       panel del rol que la contiene
	 * @param controlador controlador del usuario que ha iniciado sesión
	 */
	public PantallaComprasUsuario(PanelRol panel, ControladorUsuario controlador) {
		// super llama al constructor de Pantalla con el título inicial "Compras"
		super(panel, "Compras");
		this.controlador = controlador;
	}

	/**
	 * Dibuja el formulario para comprar en la tienda o en la cafetería.
	 */
	public void mostrarComprar() {
		// Cambia el título heredado (atributo protected de Pantalla) antes de dibujar el encabezado
		titulo = "Comprar en la tienda o cafetería";
		// Tarjeta con título donde irán los campos
		Tarjeta formulario = new Tarjeta("Datos de la compra");
		// Limpia la pantalla y dibuja título, subtítulo y la tarjeta
		mostrarFormulario("Registra tu compra y redime tus beneficios", formulario);
		// Etiqueta y grupo de botones de radio para elegir dónde se compra (solo uno puede quedar marcado)
		formulario.add(new JLabel("Tienda o Cafeteria"));
		GrupoRadio tienda = new GrupoRadio(new String[] { "Tienda", "Cafeteria" });
		// Se guarda con putClientProperty para recuperarlo luego en ejecutarComprar
		putClientProperty("Tienda o Cafeteria", tienda);
		formulario.add(tienda);
		// crearCampo agrega etiqueta + campo de texto a la tarjeta y lo guarda con la etiqueta como clave
		crearCampo("Artículos (separados por coma)");
		crearCampo("Cantidades");
		crearCampo("Código de descuento (vacío si no tiene)");
		crearCampo("Propina (solo cafetería)");
		crearCampo("Puntos a redimir (0 si no)");
		crearCampo("Id del bono (vacío si no)");
		// Panel transparente para los botones: FlowLayout alineado a la izquierda, sin espacio horizontal y 4 px vertical
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		// setOpaque(false) hace que no pinte fondo y se vea el blanco de la tarjeta
		botones.setOpaque(false);
		// El segundo argumento es un ActionListener escrito como lambda: "e -> limpiar()" se ejecuta al pulsar el botón
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		// Box.createHorizontalStrut crea un hueco invisible de 10 px entre los dos botones
		botones.add(Box.createHorizontalStrut(10));
		// Al pulsar "Comprar" se llama a ejecutarComprar
		botones.add(new BotonPrincipal("Comprar", e -> ejecutarComprar()));
		formulario.add(botones);
	}

	/**
	 * Lee el formulario de compra, pide la compra al controlador y muestra el resumen.
	 * Si el modelo rechaza la compra (artículo inexistente, sin stock, puntos
	 * insuficientes...) se muestra un diálogo de error.
	 */
	private void ejecutarComprar() {
		// getClientProperty devuelve un Object; el cast (GrupoRadio), (CampoTexto) lo convierte al tipo real guardado
		GrupoRadio grupo = (GrupoRadio) getClientProperty("Tienda o Cafeteria");
		CampoTexto campoArticulos = (CampoTexto) getClientProperty("Artículos (separados por coma)");
		CampoTexto campoCantidades = (CampoTexto) getClientProperty("Cantidades");
		CampoTexto campoCodigo = (CampoTexto) getClientProperty("Código de descuento (vacío si no tiene)");
		CampoTexto campoPropina = (CampoTexto) getClientProperty("Propina (solo cafetería)");
		CampoTexto campoPuntos = (CampoTexto) getClientProperty("Puntos a redimir (0 si no)");
		CampoTexto campoBono = (CampoTexto) getClientProperty("Id del bono (vacío si no)");
		try {
			// Texto de la opción marcada: "Tienda" o "Cafeteria"
			String tienda = grupo.getSeleccion();
			// leerLista separa los artículos por coma; leerEnteros convierte las cantidades en int[]
			String[] articulos = leerLista(campoArticulos);
			int[] cantidades = leerEnteros(campoCantidades);
			// Ternario: si el campo está vacío se usa 0; si no, se lee como decimal (puede lanzar NumberFormatException)
			float puntos = campoPuntos.estaVacio() ? 0 : leerDecimal(campoPuntos);
			float propina = campoPropina.estaVacio() ? 0 : leerDecimal(campoPropina);
			// trim quita los espacios sobrantes; un texto vacío significa "sin código" o "sin bono"
			String codigo = campoCodigo.getText().trim();
			String idBono = campoBono.getText().trim();
			// Ternario que elige la sobrecarga del controlador: sin bono se llama a la versión de 6 parámetros
			// y con bono a la de 7. El controlador devuelve un texto con el resumen de la compra
			String resumen = idBono.isEmpty() ? controlador.comprar(tienda, articulos, cantidades, codigo, propina, puntos)
					: controlador.comprar(tienda, articulos, cantidades, codigo, propina, puntos, idBono);
			// Diálogo de éxito: la primera línea es el mensaje y el resto el resumen; luego limpia el formulario
			mostrarExito("Compra registrada", "Tu compra fue registrada correctamente.\n" + resumen);
		} catch (ClubSenecaException e) {
			// Error de reglas del club lanzado por el modelo y propagado por el controlador: se muestra en un DialogoError
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Error de formato al leer números (lanzado por leerEnteros/leerDecimal): también se muestra en un DialogoError
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para cotizar (calcular el precio sin comprar) una compra en la cafetería.
	 */
	public void mostrarCotizarCompraCafeteria() {
		titulo = "Cotizar compra en la cafetería";
		Tarjeta formulario = new Tarjeta("Artículos de la cafetería");
		mostrarFormulario("Calcula el total antes de comprar", formulario);
		// Dos campos: los nombres de los artículos y sus cantidades, en el mismo orden
		crearCampo("Artículos");
		crearCampo("Cantidades");
		// Fila de botones "Limpiar" y "Cotizar", igual que en las demás opciones
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Cotizar", e -> ejecutarCotizarCompraCafeteria()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador la cotización y los alérgenos de los artículos, y muestra
	 * ambos debajo del formulario.
	 */
	private void ejecutarCotizarCompraCafeteria() {
		// Recupera los campos guardados por crearCampo
		CampoTexto campoArticulos = (CampoTexto) getClientProperty("Artículos");
		CampoTexto campoCantidades = (CampoTexto) getClientProperty("Cantidades");
		try {
			String[] articulos = leerLista(campoArticulos);
			// El controlador calcula el total y lo devuelve como texto (lanza excepción si un artículo no existe)
			String cotizacion = controlador.cotizarCompraCafeteria(articulos, leerEnteros(campoCantidades));
			// También pide la lista de alérgenos de esos artículos
			String[] alergenos = controlador.consultarAlergenos(articulos);
			// Muestra la cotización como tabla o texto debajo del formulario
			mostrarResultado("Cotización", cotizacion);
			// Caja de aviso con los alérgenos. Ternario: si no hay ninguno se escribe "ninguno";
			// si hay, String.join los une en un solo texto separado por ", "
			CajaAviso aviso = new CajaAviso("Alérgenos: " + (alergenos.length == 0 ? "ninguno" : String.join(", ", alergenos)));
			// Contenedor con BorderLayout (escrito con su nombre completo java.awt.BorderLayout porque no se importó);
			// add sin posición coloca el aviso en el centro, ocupando todo el ancho
			JPanel contenedor = new JPanel(new java.awt.BorderLayout());
			contenedor.setOpaque(false);
			// Se marca como "resultado" para que limpiar() y el próximo mostrarResultado lo quiten
			contenedor.putClientProperty("resultado", Boolean.TRUE);
			contenedor.add(aviso);
			// Se agrega a la pantalla debajo de la cotización y se recalcula el diseño
			add(contenedor);
			revalidate();
		} catch (ClubSenecaException e) {
			// Artículo inexistente u otro error del modelo: diálogo de error
			mostrarError(e);
		} catch (NumberFormatException | DateTimeException e) {
			// Cantidades mal escritas: diálogo de error de formato
			mostrarErrorFormato(e.getMessage());
		}
	}

	/**
	 * Dibuja el formulario para consultar los alérgenos de artículos de la cafetería.
	 * El resultado se muestra en una caja de aviso que empieza oculta.
	 */
	public void mostrarConsultarAlergenos() {
		titulo = "Consultar alérgenos";
		Tarjeta formulario = new Tarjeta("Artículos de la cafetería");
		mostrarFormulario("Revisa los alérgenos de los artículos de la cafetería", formulario);
		crearCampo("Artículos (separados por coma)");
		// Caja de aviso vacía y oculta (setVisible(false)); se mostrará al consultar
		CajaAviso aviso = new CajaAviso("");
		aviso.setVisible(false);
		// Se guarda para recuperarla en ejecutarConsultarAlergenos
		putClientProperty("aviso", aviso);
		formulario.add(aviso);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		// Lambda de varias líneas (con llaves): limpia el formulario y vuelve a ocultar el aviso.
		// La lambda puede usar la variable local "aviso" porque es efectivamente final (no se reasigna)
		botones.add(new BotonSecundario("Limpiar", e -> {
			limpiar();
			aviso.setVisible(false);
		}));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consultar", e -> ejecutarConsultarAlergenos()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador los alérgenos de los artículos escritos y los muestra en la caja de aviso.
	 */
	private void ejecutarConsultarAlergenos() {
		CampoTexto campo = (CampoTexto) getClientProperty("Artículos (separados por coma)");
		CajaAviso aviso = (CajaAviso) getClientProperty("aviso");
		try {
			// El controlador busca cada artículo y devuelve sus alérgenos; lanza excepción si alguno no existe
			String[] alergenos = controlador.consultarAlergenos(leerLista(campo));
			// Cambia el texto del aviso y lo hace visible
			aviso.setTexto("Alérgenos: " + (alergenos.length == 0 ? "ninguno" : String.join(", ", alergenos)));
			aviso.setVisible(true);
			// Recalcula el diseño porque el aviso ahora ocupa espacio
			revalidate();
		} catch (ClubSenecaException e) {
			// Artículo no encontrado: el error del modelo se muestra en un DialogoError
			mostrarError(e);
		}
	}

	/**
	 * Dibuja el formulario para marcar como consumida una bebida ya comprada.
	 */
	public void mostrarConsumirBebida() {
		titulo = "Consumir bebida";
		Tarjeta formulario = new Tarjeta("Bebida");
		mostrarFormulario("Marca como consumida una bebida que ya compraste", formulario);
		crearCampo("Bebida");
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Consumir", e -> ejecutarConsumirBebida()));
		formulario.add(botones);
	}

	/**
	 * Pide al controlador que marque la bebida como consumida y muestra el resultado.
	 */
	private void ejecutarConsumirBebida() {
		CampoTexto campo = (CampoTexto) getClientProperty("Bebida");
		try {
			// Nombre de la bebida sin espacios sobrantes
			String bebida = campo.getText().trim();
			// El controlador lanza una ClubSenecaException si la bebida no se compró o ya se consumió
			controlador.consumirBebida(bebida);
			mostrarExito("Bebida consumida", "La bebida quedó marcada como consumida.\nBebida: " + bebida);
		} catch (ClubSenecaException e) {
			// Error del modelo: se muestra en un DialogoError
			mostrarError(e);
		}
	}

	/**
	 * Muestra el saldo de puntos de fidelidad del usuario en una tarjeta de resumen.
	 * No tiene formulario: el dato se consulta al abrir la opción.
	 */
	public void mostrarConsultarPuntosFidelidad() {
		titulo = "Consultar puntos de fidelidad";
		// TarjetaResumen es una Tarjeta con filas "nombre: valor" en dos columnas
		TarjetaResumen resumen = new TarjetaResumen();
		mostrarFormulario("Consulta tu saldo de puntos", resumen);
		// String.format("%.0f", ...) escribe el número decimal sin decimales (redondeado)
		resumen.agregarFila("Saldo de puntos", String.format("%.0f", controlador.consultarPuntosFidelidad()));
		// Agrega la fila "Estado" con una insignia
		resumen.setEstado("Vigente");
	}

	/**
	 * Muestra los bonos de descuento que el usuario ganó en torneos recreativos,
	 * en una tabla, o un aviso de estado vacío si no tiene ninguno.
	 */
	public void mostrarConsultarBonos() {
		titulo = "Consultar bonos";
		// null: solo se dibuja el encabezado, sin tarjeta de formulario
		mostrarFormulario("Bonos de descuento ganados en torneos recreativos", null);
		// El controlador devuelve un texto con una línea por bono, o "No tiene bonos"
		String bonos = controlador.consultarBonos();
		// equals compara el contenido de los textos (== compararía las referencias)
		if (bonos.equals("No tiene bonos")) {
			// Aviso de "no hay datos" con una explicación
			mostrarEstadoVacio("No tiene bonos", "Los bonos se ganan en los torneos recreativos.");
		} else {
			// Se antepone una línea de encabezado para que mostrarResultado lo dibuje como tabla;
			// replace quita la palabra "torneo " del texto para que quede solo el nombre en su columna
			mostrarResultado("Mis bonos", "Bono | Torneo de origen | Porcentaje | Estado\n" + bonos.replace(" | torneo ", " | "));
		}
	}
}

package interfazgrafica.pantallasadministrador;

// FlowLayout coloca los componentes uno al lado del otro, en fila
import java.awt.FlowLayout;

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
import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.BotonSecundario;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
// Panel del administrador que contiene esta sección
import interfazgrafica.paneles.PanelAdministrador;

/**
 * Sección "Sugerencias" del administrador: aceptar o denegar los artículos que
 * los empleados sugirieron para la tienda o la cafetería.
 * <p>
 * Papel en el diseño: capa de interfaz; llama a
 * {@link ControladorAdministrador#resolverSugerencia}.
 * <p>
 * Quién la usa: la crea {@link PanelAdministrador}.
 * <p>
 * Conceptos de POO: hereda de {@link PantallaAdministrador} e implementa su método
 * abstracto {@link #getOpciones()}.
 */
public class PantallaSugerencias extends PantallaAdministrador {

	/**
	 * Crea la sección y registra su única opción.
	 *
	 * @param panel       panel del administrador
	 * @param controlador controlador del administrador
	 */
	public PantallaSugerencias(PanelAdministrador panel, ControladorAdministrador controlador) {
		// Llama al constructor de PantallaAdministrador con el nombre de la sección
		super(panel, controlador, "Sugerencias");
		// Registra qué hacer al pulsar la opción: "this::mostrarResolverSugerencia" es una referencia a método
		// que, convertida a Runnable, ejecuta mostrarResolverSugerencia() cuando se llama a run()
		putClientProperty("Resolver sugerencia (aceptar o denegar)", (Runnable) this::mostrarResolverSugerencia);
	}

	/**
	 * Dibuja el formulario para resolver una sugerencia.
	 */
	public void mostrarResolverSugerencia() {
		// Cambia el título heredado de Pantalla
		titulo = "Resolver sugerencia";
		Tarjeta formulario = new Tarjeta("Sugerencia");
		// Limpia la pantalla y dibuja encabezado + tarjeta
		mostrarFormulario("Acepta o deniega un artículo sugerido por un empleado", formulario);
		// Grupo de radio para elegir dónde está la sugerencia; se guarda para leerlo luego
		formulario.add(new JLabel("Tienda o Cafeteria"));
		GrupoRadio tienda = new GrupoRadio(new String[] { "Tienda", "Cafeteria" });
		putClientProperty("Tienda o Cafeteria", tienda);
		formulario.add(tienda);
		// Campo de texto con el nombre del artículo sugerido
		crearCampo("Artículo sugerido");
		// Grupo de radio con la decisión
		formulario.add(new JLabel("¿Aceptar la sugerencia?"));
		GrupoRadio decision = new GrupoRadio(new String[] { "Aceptar", "Denegar" });
		putClientProperty("¿Aceptar la sugerencia?", decision);
		formulario.add(decision);
		// Panel transparente de botones; cada botón recibe un ActionListener escrito como lambda
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
		botones.setOpaque(false);
		botones.add(new BotonSecundario("Limpiar", e -> limpiar()));
		botones.add(Box.createHorizontalStrut(10));
		botones.add(new BotonPrincipal("Resolver", e -> ejecutarResolverSugerencia()));
		formulario.add(botones);
	}

	/**
	 * Lee la decisión y pide al controlador que acepte o deniegue la sugerencia.
	 */
	private void ejecutarResolverSugerencia() {
		try {
			String articulo = ((CampoTexto) getClientProperty("Artículo sugerido")).getText().trim();
			// true si se marcó "Aceptar"
			boolean aceptada = ((GrupoRadio) getClientProperty("¿Aceptar la sugerencia?")).getSeleccion().equals("Aceptar");
			// Lanza ClubSenecaException si no existe una sugerencia con ese artículo
			controlador.resolverSugerencia(((GrupoRadio) getClientProperty("Tienda o Cafeteria")).getSeleccion(), articulo, aceptada);
			// Ternario para el título del diálogo según la decisión
			mostrarExito(aceptada ? "Sugerencia aceptada" : "Sugerencia denegada", "La sugerencia fue resuelta.\nArtículo: " + articulo);
		} catch (ClubSenecaException e) {
			// Error del modelo: diálogo de error
			mostrarError(e);
		}
	}

	/**
	 * Opciones de la sección (implementa el método abstracto de PantallaAdministrador).
	 *
	 * @return arreglo con la única opción de esta sección
	 */
	@Override
	protected String[] getOpciones() {
		return new String[] { "Resolver sugerencia (aceptar o denegar)" };
	}
}

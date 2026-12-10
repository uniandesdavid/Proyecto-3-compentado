// Paquete de la parte gráfica (Swing + JFreeChart) de la sección de gráficas estadísticas.
package interfazgrafica.graficas;

// BorderLayout reparte el panel en zonas NORTH, SOUTH, EAST, WEST y CENTER.
import java.awt.BorderLayout;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// Font describe un tipo de letra.
import java.awt.Font;

// JLabel muestra texto o iconos no editables.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

// ChartPanel es el componente Swing de JFreeChart que muestra una gráfica dentro de una ventana.
import org.jfree.chart.ChartPanel;
// JFreeChart es el objeto gráfica.
import org.jfree.chart.JFreeChart;

// Componentes propios del proyecto: colores, mensaje de vacío, iconos y tarjeta.
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.EstadoVacio;
import interfazgrafica.componentes.Iconos;
import interfazgrafica.componentes.Tarjeta;

/**
 * Área donde se muestra la gráfica elegida, dentro de una tarjeta con un encabezado (icono y
 * título). Si no hay datos, muestra un mensaje de "estado vacío" en su lugar. Empieza oculto.
 * <p>
 * Rol en el diseño: componente de la vista de gráficas; lo usa {@link PantallaGraficas}, que le
 * entrega la gráfica ya construida por {@link ConstructorGraficas}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel}; <b>composición</b> (contiene un
 * {@link ChartPanel} y una {@link Tarjeta}); <b>pattern matching</b> con {@code instanceof}.
 */
public class PanelGrafica extends JPanel {

	/** Componente de JFreeChart que dibuja la gráfica actual; {@code null} si se muestra el estado vacío. */
	private ChartPanel panelGrafica;

	/**
	 * Crea el panel vacío y oculto.
	 */
	public PanelGrafica() {
		// JPanel con BorderLayout: la tarjeta irá en el centro ocupando todo el espacio.
		super(new BorderLayout());
		// Transparente y oculto hasta que se elija una gráfica.
		setOpaque(false);
		setVisible(false);
	}

	/**
	 * Muestra una gráfica dentro de una tarjeta con su encabezado.
	 *
	 * @param grafica gráfica de JFreeChart a mostrar
	 */
	public void mostrar(JFreeChart grafica) {
		// Quita la gráfica o el mensaje anterior.
		removeAll();
		// ChartPanel envuelve la gráfica en un componente Swing que la dibuja y la redimensiona.
		panelGrafica = new ChartPanel(grafica);
		// Tamaño preferido de 620x340 px.
		panelGrafica.setPreferredSize(new Dimension(620, 340));
		// ChartPanel dibuja la gráfica a un tamaño "lógico" y luego la escala. Estos límites (mínimo 300x200,
		// máximo 2400x1600) evitan que el texto se vea deformado al agrandar o encoger la ventana.
		panelGrafica.setMinimumDrawWidth(300);
		panelGrafica.setMinimumDrawHeight(200);
		panelGrafica.setMaximumDrawWidth(2400);
		panelGrafica.setMaximumDrawHeight(1600);
		// Sin menú contextual (clic derecho) de JFreeChart.
		panelGrafica.setPopupMenu(null);
		// Se desactiva el zoom con el ratón en ambos ejes.
		panelGrafica.setDomainZoomable(false);
		panelGrafica.setRangeZoomable(false);
		panelGrafica.setOpaque(false);
		// Título del encabezado: si la gráfica no tiene título (o está en blanco, isBlank), se usa la propiedad
		// de cliente "titulo" guardada con setEncabezado; String.valueOf convierte el Object en texto.
		String titulo = grafica.getTitle() == null || grafica.getTitle().getText().isBlank() ? String.valueOf(getClientProperty("titulo"))
				: grafica.getTitle().getText();
		// indexOf busca " (" en el título; devuelve -1 si no está.
		int parentesis = titulo.indexOf(" (");
		// Si hay paréntesis, substring corta el título antes de él (quita, por ejemplo, la unidad o el periodo).
		JLabel encabezado = new JLabel(parentesis > 0 ? titulo.substring(0, parentesis) : titulo);
		// Pattern matching: si la propiedad "icono" es un String, queda guardada en la variable "icono" y se crea su dibujo.
		if (getClientProperty("icono") instanceof String icono) {
			encabezado.setIcon(Iconos.crear(icono, 16, Colores.TEXTO));
			encabezado.setIconTextGap(8);
		}
		// Nombre interno para encontrar el componente (por ejemplo, en pruebas).
		encabezado.setName("encabezado");
		// Marca "estilo" para que el layout de Tarjeta no le cambie la fuente.
		encabezado.putClientProperty("estilo", Boolean.TRUE);
		encabezado.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		encabezado.setForeground(Colores.TEXTO);
		encabezado.setBorder(new EmptyBorder(0, 0, 4, 0));
		// Tarjeta con el encabezado arriba y la gráfica debajo (el layout de Tarjeta los apila).
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.add(encabezado);
		tarjeta.add(panelGrafica);
		// La tarjeta ocupa el centro del BorderLayout.
		add(tarjeta, BorderLayout.CENTER);
		// Se hace visible y se recalcula y redibuja el panel.
		setVisible(true);
		revalidate();
		repaint();
	}

	/**
	 * Guarda el título y el icono que se usarán en el encabezado de la próxima gráfica.
	 *
	 * @param titulo título de respaldo si la gráfica no trae uno
	 * @param icono  nombre del icono de {@link Iconos}
	 */
	public void setEncabezado(String titulo, String icono) {
		// putClientProperty guarda pares clave/valor dentro del propio componente Swing, sin crear atributos nuevos.
		putClientProperty("titulo", titulo);
		putClientProperty("icono", icono);
	}

	/**
	 * Muestra un mensaje de "sin datos" en lugar de la gráfica.
	 *
	 * @param mensaje título del mensaje (por ejemplo "No hay datos para estos filtros")
	 */
	public void mostrarVacio(String mensaje) {
		// Quita lo anterior y olvida la gráfica.
		removeAll();
		panelGrafica = null;
		// Tarjeta con el componente EstadoVacio y una sugerencia fija.
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.add(new EstadoVacio(mensaje, "Intenta cambiar los filtros."));
		add(tarjeta, BorderLayout.CENTER);
		// Visible, recalcular y redibujar.
		setVisible(true);
		revalidate();
		repaint();
	}
}

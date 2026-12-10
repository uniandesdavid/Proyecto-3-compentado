// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Font describe un tipo de letra.
import java.awt.Font;
// GridLayout reparte el panel en una cuadrícula de celdas iguales.
import java.awt.GridLayout;

// BorderFactory crea bordes mediante métodos estáticos.
import javax.swing.BorderFactory;
// JLabel muestra texto no editable.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;

/**
 * Tarjeta de resumen en dos columnas: a la izquierda el nombre de un dato (gris) y a la derecha
 * su valor (negrita). Se usa para mostrar, por ejemplo, los datos de un socio o de una reserva, y
 * puede incluir una "insignia" con el estado.
 * <p>
 * Rol en el diseño: componente de la interfaz usado por los paneles de consulta.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Tarjeta}: reutiliza su dibujo (fondo, sombra y
 * borde) pero reemplaza su layout por un {@link GridLayout} de dos columnas.
 */
public class TarjetaResumen extends Tarjeta {

	// Bloque inicializador de instancia: se ejecuta después del constructor de Tarjeta (el super() implícito)
	// y reemplaza el GridBagLayout de la tarjeta por una cuadrícula.
	{
		// GridLayout(0, 2, 12, 8): filas ilimitadas (0), 2 columnas, 12 px de separación horizontal y 8 px vertical.
		setLayout(new GridLayout(0, 2, 12, 8));
	}

	/**
	 * Agrega una fila "nombre: valor" al resumen.
	 *
	 * @param etiqueta nombre del dato (por ejemplo "Documento")
	 * @param valor    valor del dato (por ejemplo "1012345678")
	 */
	public void agregarFila(String etiqueta, String valor) {
		// Nombre del dato en gris de 10 puntos.
		JLabel nombre = new JLabel(etiqueta);
		nombre.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		nombre.setForeground(Colores.TEXTO_SECUNDARIO);
		// Valor del dato en negrita de 11 puntos.
		JLabel dato = new JLabel(valor);
		dato.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		dato.setForeground(Colores.TEXTO);
		// GridLayout llena por filas: el nombre cae en la columna izquierda y el dato en la derecha.
		add(nombre);
		add(dato);
		// Recalcular la distribución y redibujar.
		revalidate();
		repaint();
	}

	/**
	 * Agrega una fila "Estado" cuyo valor se muestra como una insignia con borde.
	 *
	 * @param estado texto del estado (por ejemplo "Activo")
	 */
	public void setEstado(String estado) {
		// Nombre fijo "Estado" en gris.
		JLabel nombre = new JLabel("Estado");
		nombre.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		nombre.setForeground(Colores.TEXTO_SECUNDARIO);
		// La insignia es una etiqueta opaca (pinta su fondo gris claro) con texto gris oscuro.
		JLabel insignia = new JLabel(estado);
		insignia.setOpaque(true);
		insignia.setBackground(new Color(0xE2E8F0));
		insignia.setForeground(new Color(0x334155));
		insignia.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		// Borde compuesto: línea gris exterior + margen interior vacío.
		insignia.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x94A3B8)),
				BorderFactory.createEmptyBorder(2, 10, 2, 10)));
		// Contenedor con FlowLayout a la izquierda para que la insignia conserve su tamaño natural
		// (en una celda de GridLayout se estiraría a todo el ancho).
		JPanel contenedor = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
		contenedor.setOpaque(false);
		contenedor.add(insignia);
		// Fila: nombre a la izquierda y contenedor con la insignia a la derecha.
		add(nombre);
		add(contenedor);
		revalidate();
		repaint();
	}

	/**
	 * Borra todas las filas del resumen.
	 */
	public void limpiar() {
		// removeAll quita todos los componentes; luego se recalcula y redibuja.
		removeAll();
		revalidate();
		repaint();
	}
}

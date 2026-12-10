// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Dimension guarda un ancho y un alto en píxeles.
import java.awt.Dimension;
// Font describe un tipo de letra.
import java.awt.Font;
// List es la interfaz de listas ordenadas.
import java.util.List;

// BorderFactory crea bordes mediante métodos estáticos.
import javax.swing.BorderFactory;
// JScrollPane envuelve otro componente y le añade barras de desplazamiento cuando no cabe.
import javax.swing.JScrollPane;
// JTable muestra datos en filas y columnas.
import javax.swing.JTable;
// DefaultTableModel es el modelo de datos por defecto de JTable: guarda las filas y columnas.
import javax.swing.table.DefaultTableModel;

/**
 * Tabla de solo lectura con el estilo del proyecto, ya envuelta en un panel con desplazamiento.
 * Su alto se ajusta al número de filas. Se usa para listar socios, reservas, torneos, etc.
 * <p>
 * Rol en el diseño: componente de la interfaz. Recibe las filas ya convertidas a texto
 * ({@code String[]}) por el panel o controlador, así no depende de las clases del modelo.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JScrollPane}; <b>clase anónima</b> que hereda de
 * {@link DefaultTableModel} y <b>sobrescribe</b> {@code isCellEditable}; <b>encapsulamiento</b>
 * de la {@link JTable} interna. Swing sigue el patrón Modelo-Vista: la {@code JTable} (vista)
 * muestra lo que contiene el {@code DefaultTableModel} (modelo).
 */
public class TablaSimple extends JScrollPane {

	/** Tabla interna que muestra los datos. */
	private JTable tabla;

	/**
	 * Crea una tabla vacía con los encabezados dados.
	 *
	 * @param columnas títulos de las columnas
	 */
	public TablaSimple(String[] columnas) {
		// DefaultTableModel(columnas, 0): modelo con esas columnas y 0 filas. Se crea una subclase anónima
		// para sobrescribir isCellEditable y que el usuario no pueda modificar las celdas.
		tabla = new JTable(new DefaultTableModel(columnas, 0) {
			/**
			 * Indica que ninguna celda se puede editar.
			 *
			 * @param fila    índice de la fila
			 * @param columna índice de la columna
			 * @return siempre {@code false}
			 */
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		});
		// Letra de 10 puntos y color de texto común.
		tabla.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		tabla.setForeground(Colores.TEXTO);
		// Alto de cada fila: 24 px.
		tabla.setRowHeight(24);
		// Solo se ven las líneas horizontales entre filas, en gris claro.
		tabla.setShowVerticalLines(false);
		tabla.setGridColor(new Color(0xE2E8F0));
		// setFillsViewportHeight hace que la tabla ocupe todo el alto visible aunque tenga pocas filas.
		tabla.setFillsViewportHeight(true);
		// getTableHeader devuelve la fila de encabezados: se cambia su fuente, colores y se impide arrastrar columnas.
		tabla.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		tabla.getTableHeader().setForeground(Colores.TEXTO_SECUNDARIO);
		tabla.getTableHeader().setBackground(Color.WHITE);
		tabla.getTableHeader().setReorderingAllowed(false);
		// setViewportView pone la tabla dentro del área con desplazamiento (el "viewport") de este JScrollPane.
		setViewportView(tabla);
		// Sin borde alrededor del panel de desplazamiento.
		setBorder(BorderFactory.createEmptyBorder());
		// Fondo blanco en la zona visible por si la tabla no la llena.
		getViewport().setBackground(Color.WHITE);
		// List.of() crea una lista inmutable vacía: se arranca sin filas y con el alto mínimo calculado.
		setFilas(List.of());
	}

	/**
	 * Reemplaza todas las filas de la tabla y ajusta su alto preferido.
	 *
	 * @param filas filas a mostrar; cada {@code String[]} tiene un texto por columna. No debe ser {@code null}
	 */
	public void setFilas(List<String[]> filas) {
		// getModel devuelve el tipo general TableModel; el cast a DefaultTableModel da acceso a setRowCount y addRow.
		DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
		// setRowCount(0) borra todas las filas actuales.
		modelo.setRowCount(0);
		// addRow agrega cada fila nueva al final.
		for (String[] fila : filas) {
			modelo.addRow(fila);
		}
		// Alto = encabezado + (filas, con un mínimo de 1 gracias a Math.max) * alto de fila + 4 px de margen.
		int alto = tabla.getTableHeader().getPreferredSize().height + Math.max(1, filas.size()) * tabla.getRowHeight() + 4;
		// Ancho preferido 120 (el layout del padre lo estira) y el alto calculado.
		setPreferredSize(new Dimension(120, alto));
		// Pide al layout del contenedor que recalcule con el nuevo tamaño.
		revalidate();
	}

	/**
	 * Devuelve la fila que el usuario tiene seleccionada.
	 *
	 * @return índice de la fila seleccionada (empieza en 0), o -1 si no hay ninguna
	 */
	public int getFilaSeleccionada() {
		// getSelectedRow devuelve -1 cuando no hay selección.
		return tabla.getSelectedRow();
	}
}

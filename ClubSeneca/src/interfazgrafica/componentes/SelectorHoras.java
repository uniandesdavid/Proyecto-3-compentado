// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB.
import java.awt.Color;
// Font describe un tipo de letra.
import java.awt.Font;
// GridLayout reparte el panel en una cuadrícula de celdas del mismo tamaño.
import java.awt.GridLayout;
// Insets guarda márgenes (arriba, izquierda, abajo, derecha).
import java.awt.Insets;

// BorderFactory crea bordes mediante métodos estáticos.
import javax.swing.BorderFactory;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// JToggleButton es un botón que se queda "pulsado" o "suelto" (dos estados) cada vez que se hace clic.
import javax.swing.JToggleButton;

/**
 * Cuadrícula de 24 botones (horas 0 a 23) que se activan o desactivan con un clic, para indicar
 * en qué horas está disponible algo (por ejemplo, el horario de un entrenador o de una instalación).
 * <p>
 * Rol en el diseño: componente de la interfaz usado por los formularios que piden un horario.
 * Traduce los botones a un arreglo {@code Boolean[24]} que entiende el modelo.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel}, <b>encapsulamiento</b> del arreglo de
 * botones (solo se expone el horario como {@code Boolean[]}) y uso de <b>lambdas</b> como oyentes.
 */
public class SelectorHoras extends JPanel {

	/** Los 24 botones; la posición del arreglo coincide con la hora (horas[7] son las 7:00). */
	private JToggleButton[] horas;

	// Bloque inicializador de instancia: se ejecuta en cada "new SelectorHoras()" (no hay constructor explícito).
	{
		// Transparente para dejar ver el fondo del formulario.
		setOpaque(false);
		// GridLayout(2, 12, 4, 4): 2 filas por 12 columnas con 4 px de separación horizontal y vertical.
		setLayout(new GridLayout(2, 12, 4, 4));
		// Arreglo de 24 posiciones, inicialmente todas null.
		horas = new JToggleButton[24];
		// Se crea un botón por cada hora del día.
		for (int h = 0; h < 24; h++) {
			// String.valueOf convierte el número de la hora en texto para el botón.
			JToggleButton hora = new JToggleButton(String.valueOf(h));
			hora.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			// setMargin reduce el espacio interior para que los números quepan en botones pequeños.
			hora.setMargin(new Insets(2, 2, 2, 2));
			// Sin marco de foco ni relleno estándar; opaco para que se vea el color de fondo que se asigna.
			hora.setFocusPainted(false);
			hora.setContentAreaFilled(false);
			hora.setOpaque(true);
			// Estado inicial: fondo blanco y texto oscuro (no seleccionado).
			hora.setBackground(Color.WHITE);
			hora.setForeground(Colores.TEXTO);
			// createLineBorder crea un borde de línea fina gris.
			hora.setBorder(BorderFactory.createLineBorder(new Color(0xD0D8E4)));
			// addItemListener se dispara cada vez que el botón cambia de estado (marcado/desmarcado),
			// ya sea por clic del usuario o por setSelected desde el código. La lambda usa la variable "hora",
			// que es efectivamente final dentro de cada vuelta del bucle.
			hora.addItemListener(e -> {
				// Ternarios: si está seleccionado, fondo oscuro y texto blanco; si no, fondo blanco y texto oscuro.
				hora.setBackground(hora.isSelected() ? Colores.BOTON_PRINCIPAL : Color.WHITE);
				hora.setForeground(hora.isSelected() ? Color.WHITE : Colores.TEXTO);
			});
			// Se guarda en el arreglo en la posición de su hora y se agrega a la cuadrícula.
			horas[h] = hora;
			add(hora);
		}
	}

	/**
	 * Devuelve qué horas están marcadas.
	 *
	 * @return arreglo de 24 posiciones: {@code true} si esa hora está marcada, {@code false} si no
	 */
	public Boolean[] getHorario() {
		// Arreglo de la clase envoltorio Boolean (no del primitivo boolean), que es el tipo que usa el modelo.
		Boolean[] horario = new Boolean[24];
		for (int h = 0; h < 24; h++) {
			// isSelected devuelve un boolean primitivo; Java lo convierte solo a Boolean (autoboxing).
			horario[h] = horas[h].isSelected();
		}
		return horario;
	}

	/**
	 * Marca los botones según un horario dado.
	 *
	 * @param horario arreglo de hasta 24 valores; {@code null}, posiciones que falten o valores
	 *                {@code null} cuentan como "no marcada"
	 */
	public void setHorario(Boolean[] horario) {
		for (int h = 0; h < 24; h++) {
			// La condición se lee de izquierda a derecha y se detiene en el primer false (cortocircuito):
			// evita NullPointerException si horario es null y ArrayIndexOutOfBounds si es más corto.
			// Boolean.TRUE.equals(...) devuelve false si el valor es null, en vez de fallar.
			horas[h].setSelected(horario != null && h < horario.length && Boolean.TRUE.equals(horario[h]));
		}
	}

	/**
	 * Desmarca todas las horas.
	 */
	public void limpiar() {
		// Reutiliza setHorario: con null todas las horas quedan desmarcadas.
		setHorario(null);
	}
}

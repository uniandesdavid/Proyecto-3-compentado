// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// Color representa un color RGB (con o sin transparencia).
import java.awt.Color;
// Component es la superclase de los elementos visuales.
import java.awt.Component;
// Font describe un tipo de letra.
import java.awt.Font;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado.
import java.awt.Graphics2D;
// GridBagConstraints son las "reglas" de posición de cada componente dentro de un GridBagLayout.
import java.awt.GridBagConstraints;
// GridBagLayout es un layout de cuadrícula flexible: cada componente puede ocupar celdas y estirarse a su manera.
import java.awt.GridBagLayout;
// Insets guarda márgenes (arriba, izquierda, abajo, derecha).
import java.awt.Insets;
// RenderingHints permite activar el suavizado de bordes.
import java.awt.RenderingHints;

// JLabel muestra texto no editable.
import javax.swing.JLabel;
// JPanel es un contenedor genérico.
import javax.swing.JPanel;
// EmptyBorder añade márgenes interiores invisibles.
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta blanca con esquinas redondeadas y sombra suave, que agrupa el contenido de una sección
 * (por ejemplo, un formulario). Los componentes que se le agregan se apilan automáticamente en
 * una columna que ocupa todo el ancho.
 * <p>
 * Rol en el diseño: componente base de la interfaz. Casi todos los paneles construyen sus
 * formularios dentro de tarjetas; {@link TarjetaOpcion} y {@link TarjetaResumen} heredan de ella.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link JPanel}; <b>sobrecarga de constructores</b>
 * (con y sin título, encadenados con {@code this()}); <b>clase anónima</b> que hereda de
 * {@link GridBagLayout} y <b>sobrescribe</b> {@code addLayoutComponent}; <b>polimorfismo</b> en
 * {@code paintComponent}.
 */
public class Tarjeta extends JPanel {

	/** Diámetro en píxeles del redondeo de las esquinas. */
	private int radio;

	/**
	 * Crea una tarjeta vacía sin título.
	 */
	public Tarjeta() {
		// Esquinas con 14 px de redondeo.
		radio = 14;
		// Transparente: el fondo blanco redondeado lo dibuja paintComponent (si fuera opaco se verían esquinas cuadradas).
		setOpaque(false);
		// Márgenes internos (un poco mayores abajo y a la derecha para dejar sitio a la sombra).
		setBorder(new EmptyBorder(14, 16, 18, 19));
		// Se usa un GridBagLayout personalizado con una clase anónima que cambia cómo se agregan los componentes.
		setLayout(new GridBagLayout() {
			/**
			 * Se llama cada vez que se agrega un componente a la tarjeta. Da estilo de etiqueta de formulario
			 * a los {@code JLabel} sin estilo propio y, si no se pasaron restricciones, coloca el componente
			 * en la siguiente fila ocupando todo el ancho.
			 *
			 * @param componente    componente que se está agregando
			 * @param restricciones restricciones pasadas en {@code add(componente, restricciones)}, o {@code null}
			 */
			@Override
			public void addLayoutComponent(Component componente, Object restricciones) {
				// getClass() == JLabel.class es verdadero solo si es exactamente un JLabel (no una subclase como CajaAviso).
				// getClientProperty lee una "propiedad de cliente": una etiqueta libre clave/valor que se guarda en el
				// componente con putClientProperty. Si "estilo" es null, la etiqueta no trae estilo propio y se le da el de formulario.
				if (componente.getClass() == JLabel.class && ((JLabel) componente).getClientProperty("estilo") == null) {
					componente.setFont(Fuentes.ETIQUETA);
					componente.setForeground(new Color(0x475569));
				}
				// Restricciones por defecto para el GridBagLayout.
				GridBagConstraints c = new GridBagConstraints();
				// Siempre en la columna 0.
				c.gridx = 0;
				// RELATIVE: la fila siguiente a la del último componente agregado (se apilan hacia abajo).
				c.gridy = GridBagConstraints.RELATIVE;
				// weightx = 1: la columna se queda con todo el ancho sobrante.
				c.weightx = 1;
				// fill HORIZONTAL: el componente se estira a lo ancho de su celda.
				c.fill = GridBagConstraints.HORIZONTAL;
				// anchor NORTHWEST: si sobra espacio, el componente se pega arriba a la izquierda.
				c.anchor = GridBagConstraints.NORTHWEST;
				// 6 px de separación debajo de cada componente.
				c.insets = new Insets(0, 0, 6, 0);
				// "instanceof" comprueba el tipo: si el que llamó a add pasó sus propias GridBagConstraints se respetan;
				// si no, se usan las de por defecto. super.addLayoutComponent hace el trabajo real del GridBagLayout.
				super.addLayoutComponent(componente, restricciones instanceof GridBagConstraints ? restricciones : c);
			}
		});
	}

	/**
	 * Crea una tarjeta con un título en la parte superior.
	 *
	 * @param titulo texto del encabezado de la tarjeta
	 */
	public Tarjeta(String titulo) {
		// this() llama al otro constructor de esta misma clase para reutilizar su configuración.
		this();
		JLabel etiqueta = new JLabel(titulo);
		// putClientProperty guarda la marca "estilo" = TRUE en la etiqueta para que el layout no le cambie la fuente.
		etiqueta.putClientProperty("estilo", Boolean.TRUE);
		// Título de 13 puntos con el color de texto principal.
		etiqueta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		etiqueta.setForeground(Colores.TEXTO);
		etiqueta.setBorder(new EmptyBorder(0, 0, 6, 0));
		// Al agregarla, el layout personalizado la coloca en la primera fila.
		add(etiqueta);
	}

	/**
	 * Dibuja la sombra, el fondo blanco redondeado y el contorno de la tarjeta.
	 *
	 * @param g contexto gráfico entregado por Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		// Copia del pincel con suavizado.
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Se deja un margen para que la sombra desplazada quepa dentro del componente.
		int ancho = getWidth() - 4;
		int alto = getHeight() - 5;
		// Color(r, g, b, alfa): el cuarto valor (28 de 255) es la opacidad, así la sombra es casi transparente.
		g2.setColor(new Color(15, 23, 42, 28));
		// Sombra: el mismo rectángulo desplazado 2 px a la derecha y 3 px hacia abajo.
		g2.fillRoundRect(2, 3, ancho, alto, radio, radio);
		// Fondo blanco de la tarjeta.
		g2.setColor(Color.WHITE);
		g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
		// instanceof pregunta si este objeto es una TarjetaOpcion: esas llevan un contorno gris claro y las demás uno oscuro.
		g2.setColor(this instanceof TarjetaOpcion ? new Color(0xE2E8F0) : new Color(0x1E293B));
		g2.drawRoundRect(0, 0, ancho, alto, radio, radio);
		g2.dispose();
	}
}

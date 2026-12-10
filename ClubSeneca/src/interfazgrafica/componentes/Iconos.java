// Paquete de los componentes visuales reutilizables de la interfaz gráfica.
package interfazgrafica.componentes;

// BasicStroke define el trazo: grosor, forma de los extremos y de las uniones.
import java.awt.BasicStroke;
// Color representa un color RGB.
import java.awt.Color;
// Component es la superclase de los elementos visuales.
import java.awt.Component;
// Graphics es el contexto de dibujo básico.
import java.awt.Graphics;
// Graphics2D es el contexto de dibujo avanzado (transformaciones, trazos, formas).
import java.awt.Graphics2D;
// RenderingHints son pistas de calidad de dibujo.
import java.awt.RenderingHints;
// Arc2D representa un arco geométrico; con el tipo PIE forma una "porción de pastel".
import java.awt.geom.Arc2D;
// Path2D es una figura libre formada por segmentos (moveTo, lineTo...).
import java.awt.geom.Path2D;

// Icon es la interfaz para imágenes pequeñas que se muestran junto a un texto.
import javax.swing.Icon;

/**
 * Fábrica de iconos vectoriales sencillos (pastel, barras, líneas, trofeo, filtro) dibujados con
 * {@link Graphics2D}, de modo que no se necesitan archivos de imagen.
 * <p>
 * Rol en el diseño: utilidad de la interfaz; la usan las tarjetas de opción y la pantalla de
 * gráficas para decorar botones y títulos.
 * <p>
 * Conceptos de POO: <b>método estático de fábrica</b> ({@code Iconos.crear(...)}) que devuelve un
 * objeto de una <b>clase anónima</b> que <b>implementa la interfaz</b> {@link Icon}. Quien lo usa
 * solo conoce la interfaz {@code Icon}, no la clase concreta (<b>polimorfismo</b>).
 */
public class Iconos {

	/**
	 * Crea un icono cuadrado según su nombre.
	 *
	 * @param nombre nombre del dibujo: "pastel", "barras", "lineas", "trofeo" o "filtro"; cualquier
	 *               otro valor (o {@code null}) dibuja un cuadrado redondeado
	 * @param tamano lado del icono en píxeles
	 * @param color  color con el que se dibuja
	 * @return un {@link Icon} listo para usar en un {@code JLabel} o un botón
	 */
	public static Icon crear(String nombre, int tamano, Color color) {
		// Se devuelve una instancia de una clase anónima. Sus métodos usan nombre, tamano y color:
		// son parámetros "efectivamente finales" que la clase anónima captura y recuerda.
		return new Icon() {
			/**
			 * Dibuja el icono elegido en una cuadrícula lógica de 16x16 escalada al tamaño pedido.
			 *
			 * @param c componente que contiene el icono
			 * @param g contexto gráfico donde dibujar
			 * @param x coordenada horizontal de la esquina superior izquierda
			 * @param y coordenada vertical de la esquina superior izquierda
			 */
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				// Copia del pincel como Graphics2D, para que las transformaciones no afecten al original.
				Graphics2D g2 = (Graphics2D) g.create();
				// Suavizado de formas y control de trazo "puro" (posiciones exactas, sin redondeo a píxeles).
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				// translate mueve el origen (0,0) a la esquina del icono; así se dibuja con coordenadas relativas.
				g2.translate(x, y);
				// scale amplía o reduce todo: los dibujos se piensan en 16x16 y se escalan a "tamano" (16.0 fuerza división decimal).
				g2.scale(tamano / 16.0, tamano / 16.0);
				g2.setColor(color);
				// Trazo de 1.7 con extremos y uniones redondeados.
				g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				// switch sobre un String: compara el texto con cada case. El ternario evita un
				// NullPointerException si nombre es null (un switch sobre null lanza esa excepción).
				switch (nombre == null ? "" : nombre) {
				// Gráfica de pastel: un círculo con una porción de un cuarto rellena.
				case "pastel":
					g2.drawOval(1, 1, 14, 14);
					// Arc2D.Double con tipo PIE: arco desde 90° recorriendo -90° (sentido horario) cerrado hacia el centro.
					g2.fill(new Arc2D.Double(1, 1, 14, 14, 90, -90, Arc2D.PIE));
					// break sale del switch para no seguir ejecutando el siguiente case.
					break;
				// Gráfica de barras: tres rectángulos de distinta altura y una línea de base.
				case "barras":
					g2.fillRect(1, 8, 3, 7);
					g2.fillRect(6, 3, 3, 12);
					g2.fillRect(11, 6, 3, 9);
					g2.drawLine(0, 15, 15, 15);
					break;
				// Gráfica de líneas: una línea quebrada ascendente con una flecha al final.
				case "lineas":
					// Path2D.Double construye una figura punto a punto: moveTo empieza y lineTo une con rectas.
					Path2D linea = new Path2D.Double();
					linea.moveTo(1, 13);
					linea.lineTo(6, 7);
					linea.lineTo(9, 10);
					linea.lineTo(15, 3);
					// draw traza el contorno de la figura.
					g2.draw(linea);
					// Dos líneas cortas forman la punta de la flecha.
					g2.drawLine(11, 3, 15, 3);
					g2.drawLine(15, 3, 15, 7);
					break;
				// Trofeo: copa, asas, pie y base (igual idea que en BarraSuperior, en escala 16x16).
				case "trofeo":
					g2.drawArc(4, -5, 8, 14, 180, 180);
					g2.drawLine(4, 2, 12, 2);
					g2.drawArc(1, 2, 4, 4, 90, 180);
					g2.drawArc(11, 2, 4, 4, 270, 180);
					g2.drawLine(8, 9, 8, 12);
					g2.fillRect(4, 12, 8, 3);
					break;
				// Filtro: tres renglones con un punto y una barra, como una lista de opciones.
				case "filtro":
					// Cada vuelta baja 5 unidades (i * 5) para dibujar el siguiente renglón.
					for (int i = 0; i < 3; i++) {
						g2.fillRect(1, 3 + i * 5, 2, 2);
						g2.fillRect(5, 3 + i * 5, 10, 2);
					}
					break;
				// default se ejecuta si ningún case coincide: un cuadrado redondeado genérico.
				default:
					g2.drawRoundRect(1, 1, 14, 14, 4, 4);
				}
				// Libera la copia del pincel.
				g2.dispose();
			}

			/**
			 * Ancho del icono en píxeles.
			 *
			 * @return el tamaño pedido al crear el icono
			 */
			@Override
			public int getIconWidth() {
				return tamano;
			}

			/**
			 * Alto del icono en píxeles.
			 *
			 * @return el tamaño pedido al crear el icono
			 */
			@Override
			public int getIconHeight() {
				return tamano;
			}
		};
	}
}

package interfazgrafica.principal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import interfazgrafica.componentes.Colores;

public class PanelContenido extends JPanel {

	private CardLayout tarjetas;

	{
		tarjetas = new CardLayout();
		setLayout(tarjetas);
		setBackground(Colores.FONDO);
	}

	public void agregar(String nombre, JPanel panel) {
		for (Component componente : getComponents()) {
			if (nombre.equals(componente.getName()) || (componente instanceof JScrollPane desplazable
					&& desplazable.getViewport().getView() instanceof JPanel contenedor && contenedor.getComponentCount() > 0
					&& contenedor.getComponent(0) == panel)) {
				remove(componente);
			}
		}
		JPanel contenedor = new JPanel(new BorderLayout());
		contenedor.setBackground(Colores.FONDO);
		contenedor.add(panel, BorderLayout.NORTH);
		JScrollPane desplazable = new JScrollPane(contenedor);
		desplazable.setName(nombre);
		desplazable.setBorder(null);
		desplazable.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		desplazable.getVerticalScrollBar().setUnitIncrement(16);
		desplazable.getViewport().setBackground(Colores.FONDO);
		add(desplazable, nombre);
		revalidate();
	}

	public void mostrar(String nombre) {
		tarjetas.show(this, nombre);
		repaint();
	}

	public void quitarTodo() {
		removeAll();
		revalidate();
		repaint();
	}
}

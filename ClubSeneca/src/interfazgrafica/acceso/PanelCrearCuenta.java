package interfazgrafica.acceso;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.GrupoRadio;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.principal.VentanaPrincipal;

public class PanelCrearCuenta extends JPanel {

	private GrupoRadio tipo;
	private CampoTexto campoNombre;
	private CampoTexto campoUsuario;
	private JPasswordField campoPassword;
	private VentanaPrincipal ventana;

	public PanelCrearCuenta(VentanaPrincipal ventana) {
		super(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.ventana = ventana;
		setBackground(Colores.FONDO);
		setBorder(new EmptyBorder(24, 0, 24, 0));
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.setBorder(new EmptyBorder(20, 36, 24, 39));
		JLabel trofeo = new JLabel(new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Colores.TEXTO);
				g2.setStroke(new BasicStroke(2.2f));
				g2.drawArc(x + 6, y - 8, 16, 24, 180, 180);
				g2.drawLine(x + 6, y + 4, x + 22, y + 4);
				g2.drawArc(x, y + 4, 8, 8, 90, 180);
				g2.drawArc(x + 20, y + 4, 8, 8, 270, 180);
				g2.drawLine(x + 14, y + 16, x + 14, y + 21);
				g2.fillRect(x + 7, y + 21, 15, 4);
				g2.dispose();
			}

			@Override
			public int getIconWidth() {
				return 29;
			}

			@Override
			public int getIconHeight() {
				return 26;
			}
		});
		JLabel nombreClub = new JLabel("Club Séneca", SwingConstants.CENTER);
		nombreClub.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
		JLabel lema = new JLabel("Sistema de gestión del Club", SwingConstants.CENTER);
		lema.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		JSeparator separador = new JSeparator();
		separador.setForeground(new Color(0xCBD5E1));
		JLabel encabezado = new JLabel("Crear Cuenta", SwingConstants.CENTER);
		encabezado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
		encabezado.setBorder(new EmptyBorder(10, 0, 2, 0));
		JLabel indicacion = new JLabel("Ingrese sus datos para registrarse", SwingConstants.CENTER);
		indicacion.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		indicacion.setBorder(new EmptyBorder(0, 0, 8, 0));
		for (JLabel etiqueta : new JLabel[] { trofeo, nombreClub, lema, encabezado, indicacion }) {
			etiqueta.putClientProperty("estilo", Boolean.TRUE);
			etiqueta.setForeground(Colores.TEXTO);
		}
		tarjeta.add(trofeo);
		tarjeta.add(nombreClub);
		tarjeta.add(lema);
		tarjeta.add(separador);
		tarjeta.add(encabezado);
		tarjeta.add(indicacion);
		tarjeta.add(new JLabel("Tipo de usuario"));
		tipo = new GrupoRadio(new String[] { "Estudiante", "Externo" });
		tarjeta.add(tipo);
		tarjeta.add(new JLabel("Su nombre completo"));
		campoNombre = new CampoTexto("Ingrese su nombre");
		tarjeta.add(campoNombre);
		tarjeta.add(new JLabel("Usuario"));
		campoUsuario = new CampoTexto("Ingrese su usuario");
		tarjeta.add(campoUsuario);
		tarjeta.add(new JLabel("Contraseña"));
		campoPassword = new JPasswordField(12) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int alto = getHeight() - 1;
				g2.setColor(new Color(0xF8FAFC));
				g2.fillRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
				g2.setColor(new Color(0xD0D8E4));
				g2.drawRoundRect(0, 0, getWidth() - 1, alto, alto, alto);
				super.paintComponent(g);
				if (getPassword().length == 0) {
					g2.setColor(Colores.TEXTO_SECUNDARIO);
					g2.setFont(getFont());
					g2.drawString("Ingrese su contraseña", getInsets().left,
							(getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent());
				}
				g2.dispose();
			}
		};
		campoPassword.setOpaque(false);
		campoPassword.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		campoPassword.setBorder(new EmptyBorder(6, 14, 6, 14));
		tarjeta.add(campoPassword);
		BotonPrincipal registrarse = new BotonPrincipal("Registrarse", e -> ejecutarCrearCuenta());
		registrarse.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		tarjeta.add(registrarse);
		JButton volver = new JButton("¿Ya tienes una cuenta? Inicia sesión");
		volver.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
		volver.setForeground(new Color(0x5B5BD6));
		volver.setContentAreaFilled(false);
		volver.setBorderPainted(false);
		volver.setFocusPainted(false);
		volver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		volver.addActionListener(e -> volverALogin());
		tarjeta.add(volver);
		tarjeta.setPreferredSize(new Dimension(440, tarjeta.getPreferredSize().height + 30));
		add(tarjeta);
	}

	private void ejecutarCrearCuenta() {
		String seleccion = tipo.getSeleccion().toLowerCase();
		String nombre = campoNombre.estaVacio() ? "" : campoNombre.getText().trim();
		String login = campoUsuario.estaVacio() ? "" : campoUsuario.getText().trim();
		ventana.registrarse(seleccion, nombre, login, new String(campoPassword.getPassword()));
	}

	private void volverALogin() {
		ventana.mostrarLogin();
	}

	public void limpiar() {
		((JRadioButton) tipo.getComponent(0)).setSelected(true);
		campoNombre.setText("");
		campoUsuario.setText("");
		campoPassword.setText("");
	}
}

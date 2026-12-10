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
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import interfazgrafica.componentes.BotonPrincipal;
import interfazgrafica.componentes.CajaAviso;
import interfazgrafica.componentes.CampoTexto;
import interfazgrafica.componentes.Colores;
import interfazgrafica.componentes.Tarjeta;
import interfazgrafica.principal.VentanaPrincipal;

public class PanelLogin extends JPanel {

	private CampoTexto campoUsuario;
	private JPasswordField campoPassword;
	private VentanaPrincipal ventana;

	public PanelLogin(VentanaPrincipal ventana, boolean permiteRegistro) {
		super(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.ventana = ventana;
		setBackground(Colores.FONDO);
		setBorder(new EmptyBorder(36, 0, 36, 0));
		Tarjeta tarjeta = new Tarjeta();
		tarjeta.setBorder(new EmptyBorder(22, 36, 26, 39));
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
		nombreClub.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
		JLabel lema = new JLabel("Sistema de gestión del Club", SwingConstants.CENTER);
		lema.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		JSeparator separador = new JSeparator();
		separador.setForeground(Colores.TEXTO);
		JLabel encabezado = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
		encabezado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		encabezado.setBorder(new EmptyBorder(14, 0, 14, 0));
		for (JLabel etiqueta : new JLabel[] { trofeo, nombreClub, lema, encabezado }) {
			etiqueta.putClientProperty("estilo", Boolean.TRUE);
			etiqueta.setForeground(Colores.TEXTO);
		}
		tarjeta.add(trofeo);
		tarjeta.add(nombreClub);
		tarjeta.add(lema);
		tarjeta.add(separador);
		tarjeta.add(encabezado);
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
		campoPassword.addActionListener(e -> ejecutarIngresar());
		campoUsuario.addActionListener(e -> campoPassword.requestFocusInWindow());
		tarjeta.add(campoPassword);
		CajaAviso aviso = new CajaAviso("");
		aviso.setVisible(false);
		putClientProperty("aviso", aviso);
		tarjeta.add(aviso);
		BotonPrincipal ingresar = new BotonPrincipal("Ingresar", e -> ejecutarIngresar());
		ingresar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		tarjeta.add(ingresar);
		if (permiteRegistro) {
			JButton registro = new JButton("¿No tienes cuenta? Regístrate");
			registro.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			registro.setForeground(new Color(0x5B5BD6));
			registro.setContentAreaFilled(false);
			registro.setBorderPainted(false);
			registro.setFocusPainted(false);
			registro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			registro.addActionListener(e -> irACrearCuenta());
			tarjeta.add(registro);
		}
		tarjeta.setPreferredSize(new Dimension(420, tarjeta.getPreferredSize().height + 30));
		add(tarjeta);
	}

	private void ejecutarIngresar() {
		CajaAviso aviso = (CajaAviso) getClientProperty("aviso");
		if (campoUsuario.estaVacio() || campoPassword.getPassword().length == 0) {
			aviso.setTexto("Escriba su usuario y su contraseña");
			aviso.setVisible(true);
			revalidate();
			return;
		}
		aviso.setVisible(false);
		ventana.iniciarSesion(campoUsuario.getText().trim(), new String(campoPassword.getPassword()));
	}

	private void irACrearCuenta() {
		ventana.mostrarCrearCuenta();
	}

	public void limpiar() {
		campoUsuario.setText("");
		campoPassword.setText("");
		((CajaAviso) getClientProperty("aviso")).setVisible(false);
	}
}

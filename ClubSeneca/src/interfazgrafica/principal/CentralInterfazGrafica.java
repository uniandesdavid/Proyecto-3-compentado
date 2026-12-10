package interfazgrafica.principal;

import javax.swing.SwingUtilities;

import controladores.CentralClubSeneca;

public class CentralInterfazGrafica {

	public static void main(String[] args) {
		ejecutar(args, "Club Séneca", true);
	}

	public static void ejecutar(String[] args, String titulo, boolean permiteRegistro, String... rolesPermitidos) {
		SwingUtilities.invokeLater(() -> {
			CentralClubSeneca central = new CentralClubSeneca(args.length > 0 ? args[0] : "datos");
			VentanaPrincipal ventana = new VentanaPrincipal(central, titulo, permiteRegistro, rolesPermitidos);
			ventana.iniciar();
		});
	}
}

package interfazgrafica.paneles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.AbstractButton;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import controladores.CentralClubSeneca;
import controladores.ControladorAdministrador;
import controladores.ControladorParticipante;
import controladores.ControladorSocio;
import interfazgrafica.BuscadorComponentes;
import interfazgrafica.componentes.BarraLateral;
import interfazgrafica.componentes.TarjetaOpcion;
import usuarios.Socio;

class NavegacionTest {

	private CentralClubSeneca club;

	@BeforeAll
	static void sinVentana() {
		BuscadorComponentes.sinVentana();
	}

	@BeforeEach
	void preparar() {
		club = new CentralClubSeneca("sin-datos-navegacion");
	}

	@Test
	void elMenuDelAdministradorTieneInicioYUnaOpcionPorSeccion() {
		PanelAdministrador panel = new PanelAdministrador(null, new ControladorAdministrador(club));
		assertEquals(List.of("Inicio", "Gestionar torneos", "Equipos y jugadores", "Inventario", "Gestionar turnos", "Instalaciones",
				"Partidos y competencias", "Reportes", "Sugerencias", "Gráficas"), List.of(panel.getOpcionesMenu()));
	}

	@Test
	void elInicioDelAdministradorMuestraUnaTarjetaPorSeccion() {
		PanelAdministrador panel = new PanelAdministrador(null, new ControladorAdministrador(club));
		panel.putClientProperty("usuario", "admin");
		panel.mostrarInicio();
		List<String> nombres = new ArrayList<>();
		for (TarjetaOpcion tarjeta : BuscadorComponentes.todos(panel, TarjetaOpcion.class)) {
			nombres.add(tarjeta.getName());
		}
		assertEquals(List.of(panel.getOpcionesMenu()).subList(1, 10), nombres);
		List<String> textos = BuscadorComponentes.textos(panel);
		assertTrue(textos.contains("¡Bienvenido, administrador!"));
		assertTrue(textos.contains("Usuario: admin"));
	}

	@Test
	void elParticipanteSoloVeLasOpcionesDeTorneos() throws Exception {
		club.registrarEstudianteNoSocio("Esteban", "esteban", "pw");
		ControladorParticipante controlador = (ControladorParticipante) club.iniciarSesion("esteban", "pw");
		PanelParticipante panel = new PanelParticipante(null, controlador);
		assertEquals(List.of("Inicio", "Consultar torneos", "Consultar Detalle", "Inscribirme en un torneo", "Retirarme de un torneo"),
				List.of(panel.getOpcionesMenu()));
		panel.mostrarInicio();
		assertEquals(4, BuscadorComponentes.todos(panel, TarjetaOpcion.class).size());
		assertTrue(BuscadorComponentes.textos(panel).contains("¡Bienvenido!"));
	}

	@Test
	void elSocioVeSusOpcionesDeReservasYNoLasDelAdministrador() throws Exception {
		club.getUsuarios().agregarUsuario(new Socio("ana", "pw", "Ana", "20"));
		ControladorSocio controlador = (ControladorSocio) club.iniciarSesion("ana", "pw");
		List<String> opciones = List.of(new PanelSocio(null, controlador).getOpcionesMenu());
		assertEquals("Inicio", opciones.get(0));
		assertTrue(opciones.containsAll(List.of("Disponibilidad", "Reservar instalación", "Cancelar reserva", "Resultado de práctica")));
		assertFalse(opciones.contains("Gráficas"));
	}

	@Test
	void laBarraLateralAvisaQueOpcionSeEligio() {
		BarraLateral barra = new BarraLateral();
		List<String> elegidas = new ArrayList<>();
		barra.setMenu("Menu Administrador", new String[] { "Inicio", "Reportes", "Gráficas" }, elegidas::add);
		assertTrue(BuscadorComponentes.textos(barra).contains("Menu Administrador"));
		BuscadorComponentes.boton(barra, "Gráficas").doClick();
		BuscadorComponentes.boton(barra, "Inicio").doClick();
		assertEquals(List.of("Gráficas", "Inicio"), elegidas);
	}

	@Test
	void elBotonCerrarSesionDeLaBarraEjecutaSuAccionYLimpiarQuitaElMenu() {
		BarraLateral barra = new BarraLateral();
		AtomicInteger cierres = new AtomicInteger();
		barra.setMenu("Menu Socio", new String[] { "Inicio" }, opcion -> {
		});
		barra.setAlCerrarSesion(cierres::incrementAndGet);
		BuscadorComponentes.boton(barra, "Cerrar sesión").doClick();
		assertEquals(1, cierres.get());
		barra.limpiar();
		assertTrue(BuscadorComponentes.todos(barra, AbstractButton.class).isEmpty());
	}
}

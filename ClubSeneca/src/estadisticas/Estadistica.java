// Paquete del modelo de estadísticas deportivas de los jugadores.
package estadisticas;

/**
 * Estadística de un jugador en un deporte (en un partido o acumulada en una competencia).
 * <p>
 * Cada deporte mide cosas distintas (goles en fútbol, puntos en baloncesto, sets en
 * tenis...), así que esta clase solo guarda a quién pertenece y define qué debe saber hacer
 * cualquier estadística: sumarse con otra, dar su "valor principal" (el que decide el
 * ranking de goleadores) y exponer sus campos por nombre (para tablas y gráficas).
 * <p>
 * Conceptos de POO:
 * <ul>
 * <li><b>Clase abstracta</b> con métodos abstractos que implementan las subclases
 * {@link EstadisticaFutbol}, {@link EstadisticaBasket}, {@link EstadisticaVolley},
 * {@link EstadisticaTenisPadel} y {@link EstadisticaTenisMesa}.</li>
 * <li><b>Método fábrica estático</b> {@link #crear(String, String)}: decide qué subclase
 * construir según el deporte, para que el resto del código no tenga que saberlo.</li>
 * <li><b>Polimorfismo</b>: Competencia, los jugadores y CentralGraficas trabajan con
 * {@code Estadistica} sin importar el deporte.</li>
 * </ul>
 */
public abstract class Estadistica {

	/** Usuario (username) del jugador al que pertenece la estadística. */
	protected String usuarioUsername;

	/**
	 * Inicializa la estadística. Lo llaman las subclases con {@code super(...)}.
	 *
	 * @param usuarioUsername usuario del jugador
	 */
	public Estadistica(String usuarioUsername) {
		this.usuarioUsername = usuarioUsername;
	}

	/**
	 * Crea una estadística en cero de la subclase adecuada para el deporte.
	 *
	 * @param deporte         nombre del deporte (sin importar mayúsculas)
	 * @param usuarioUsername usuario del jugador
	 * @return estadística vacía del tipo correcto; fútbol si el deporte no se reconoce
	 */
	public static Estadistica crear(String deporte, String usuarioUsername) {
		// Switch expression (Java 14+): cada "case ... ->" produce directamente el valor que devuelve el switch.
		// toLowerCase permite comparar sin importar mayúsculas; un case puede listar varios textos separados por coma.
		return switch (deporte.toLowerCase()) {
		case "baloncesto" -> new EstadisticaBasket(usuarioUsername, 0, 0);
		case "voleibol" -> new EstadisticaVolley(usuarioUsername, 0, 0);
		case "tenis", "padel", "pádel" -> new EstadisticaTenisPadel(usuarioUsername, 0, 0, 0, 0);
		case "tenis de mesa", "mesa" -> new EstadisticaTenisMesa(usuarioUsername, 0, 0);
		// default cubre cualquier otro deporte (incluido fútbol).
		default -> new EstadisticaFutbol(usuarioUsername, 0, 0);
		};
	}

	/** @return usuario del jugador */
	public String getUsuarioUsername() {
		return usuarioUsername;
	}

	/**
	 * @param usuarioUsername nuevo usuario del jugador
	 */
	public void setUsuarioUsername(String usuarioUsername) {
		this.usuarioUsername = usuarioUsername;
	}

	/**
	 * Suma a esta estadística los valores de otra del mismo deporte (si es de otro deporte
	 * se ignora).
	 *
	 * @param otra estadística que se suma
	 */
	public abstract void sumar(Estadistica otra);

	/**
	 * @return el valor que se usa para el ranking (goles, puntos, aces o sets ganados)
	 */
	public abstract int getValorPrincipal();

	/**
	 * @return nombres de los campos de la estadística, en el orden en que se muestran
	 */
	public abstract String[] getNombresEstadisticas();

	/**
	 * @param nombre nombre de un campo (uno de {@link #getNombresEstadisticas()})
	 * @return su valor, o 0 si el nombre no existe
	 */
	public abstract int getValor(String nombre);
}

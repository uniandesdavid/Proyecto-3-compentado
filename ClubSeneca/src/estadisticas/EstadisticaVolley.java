// Paquete del modelo de estadísticas deportivas.
package estadisticas;

/**
 * Estadística de voleibol: aces (saques directos que dan punto) y bloqueos de un jugador.
 * <p>
 * El valor principal son los aces (decide el ranking y el jugador destacado).
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Estadistica} e
 * <b>implementa</b> sus métodos abstractos. La crea {@link Estadistica#crear(String, String)}
 * cuando el deporte es "voleibol", o el registro de partidos.
 */
public class EstadisticaVolley extends Estadistica {

	/** Saques directos que terminaron en punto. */
	private int aces;
	/** Bloqueos realizados en la red. */
	private int bloqueos;

	/**
	 * Crea la estadística.
	 *
	 * @param usuarioUsername usuario del jugador
	 * @param aces            aces
	 * @param bloqueos        bloqueos
	 */
	public EstadisticaVolley(String usuarioUsername, int aces, int bloqueos) {
		// El usuario lo guarda la clase padre.
		super(usuarioUsername);
		this.aces = aces;
		this.bloqueos = bloqueos;
	}

	/** @return aces */
	public int getAces() {
		return aces;
	}

	/** @return bloqueos */
	public int getBloqueos() {
		return bloqueos;
	}

	/** @param aces nuevos aces */
	public void setAces(int aces) {
		this.aces = aces;
	}

	/** @param bloqueos nuevos bloqueos */
	public void setBloqueos(int bloqueos) {
		this.bloqueos = bloqueos;
	}

	/**
	 * Suma aces y bloqueos de otra estadística de voleibol.
	 *
	 * @param otra estadística a sumar; si no es de voleibol, no se hace nada
	 */
	@Override
	public void sumar(Estadistica otra) {
		// Pattern matching: solo se suma si "otra" también es de voleibol.
		if (otra instanceof EstadisticaVolley o) {
			aces += o.aces;
			bloqueos += o.bloqueos;
		}
	}

	/** @return aces (valor del ranking) */
	@Override
	public int getValorPrincipal() {
		return aces;
	}

	/** @return texto con aces y bloqueos */
	@Override
	public String toString() {
		return "aces=" + aces + ", bloqueos=" + bloqueos;
	}

	/** @return nombres de los campos: aces y bloqueos */
	@Override
	public String[] getNombresEstadisticas() {
		// Arreglo literal con los nombres de los campos.
		return new String[] { "aces", "bloqueos" };
	}

	/**
	 * @param nombre "aces" o "bloqueos"
	 * @return el valor del campo, o 0 si el nombre no existe
	 */
	@Override
	public int getValor(String nombre) {
		// Switch expression: cada caso devuelve el atributo correspondiente.
		return switch (nombre) {
		case "aces" -> aces;
		case "bloqueos" -> bloqueos;
		default -> 0;
		};
	}
}

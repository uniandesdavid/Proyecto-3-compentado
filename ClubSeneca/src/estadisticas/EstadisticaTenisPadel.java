// Paquete del modelo de estadísticas deportivas.
package estadisticas;

/**
 * Estadística de tenis y pádel: sets, games (juegos), aces y errores no forzados.
 * <p>
 * El valor principal son los sets ganados (decide el ranking y el jugador destacado).
 * Un "error no forzado" es un fallo del jugador que no fue provocado por el rival.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Estadistica} e
 * <b>implementa</b> sus métodos abstractos. Una sola clase sirve para dos deportes porque
 * miden lo mismo: {@link Estadistica#crear(String, String)} la usa para "tenis", "padel" y "pádel".
 */
public class EstadisticaTenisPadel extends Estadistica {

	/** Sets ganados. */
	private int setGanados;
	/** Games (juegos) ganados. */
	private int gamesGanados;
	/** Saques directos que dieron punto. */
	private int aces;
	/** Errores no forzados cometidos. */
	private int erroresNoForzados;

	/**
	 * Crea la estadística.
	 *
	 * @param usuarioUsername   usuario del jugador
	 * @param setGanados        sets ganados
	 * @param gamesGanados      games ganados
	 * @param aces              aces
	 * @param erroresNoForzados errores no forzados
	 */
	public EstadisticaTenisPadel(String usuarioUsername, int setGanados, int gamesGanados, int aces, int erroresNoForzados) {
		// El usuario lo guarda la clase padre.
		super(usuarioUsername);
		this.setGanados = setGanados;
		this.gamesGanados = gamesGanados;
		this.aces = aces;
		this.erroresNoForzados = erroresNoForzados;
	}

	/** @return sets ganados */
	public int getSetGanados() {
		return setGanados;
	}

	/** @return games ganados */
	public int getGamesGanados() {
		return gamesGanados;
	}

	/** @return aces */
	public int getAces() {
		return aces;
	}

	/** @return errores no forzados */
	public int getErroresNoForzados() {
		return erroresNoForzados;
	}

	/** @param sets nuevos sets ganados */
	public void setSetGanados(int sets) {
		this.setGanados = sets;
	}

	/** @param games nuevos games ganados */
	public void setGamesGanados(int games) {
		this.gamesGanados = games;
	}

	/** @param aces nuevos aces */
	public void setAces(int aces) {
		this.aces = aces;
	}

	/** @param errores nuevos errores no forzados */
	public void setErroresNoForzados(int errores) {
		this.erroresNoForzados = errores;
	}

	/**
	 * Suma los cuatro campos de otra estadística de tenis/pádel.
	 *
	 * @param otra estadística a sumar; si es de otro tipo, no se hace nada
	 */
	@Override
	public void sumar(Estadistica otra) {
		// Pattern matching: solo se suma si "otra" también es de tenis/pádel.
		if (otra instanceof EstadisticaTenisPadel o) {
			setGanados += o.setGanados;
			gamesGanados += o.gamesGanados;
			aces += o.aces;
			erroresNoForzados += o.erroresNoForzados;
		}
	}

	/** @return sets ganados (valor del ranking) */
	@Override
	public int getValorPrincipal() {
		return setGanados;
	}

	/** @return texto con los cuatro campos */
	@Override
	public String toString() {
		return "sets=" + setGanados + ", games=" + gamesGanados + ", aces=" + aces + ", errores=" + erroresNoForzados;
	}

	/** @return nombres de los cuatro campos */
	@Override
	public String[] getNombresEstadisticas() {
		// Arreglo literal con los nombres de los campos.
		return new String[] { "setGanados", "gamesGanados", "aces", "erroresNoForzados" };
	}

	/**
	 * @param nombre nombre de uno de los cuatro campos
	 * @return el valor del campo, o 0 si el nombre no existe
	 */
	@Override
	public int getValor(String nombre) {
		// Switch expression: cada caso devuelve el atributo correspondiente.
		return switch (nombre) {
		case "setGanados" -> setGanados;
		case "gamesGanados" -> gamesGanados;
		case "aces" -> aces;
		case "erroresNoForzados" -> erroresNoForzados;
		default -> 0;
		};
	}
}

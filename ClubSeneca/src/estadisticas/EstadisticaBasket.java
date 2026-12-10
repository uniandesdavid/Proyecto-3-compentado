// Paquete del modelo de estadísticas deportivas.
package estadisticas;

/**
 * Estadística de baloncesto: puntos y rebotes de un jugador.
 * <p>
 * El valor principal son los puntos (decide el ranking y el jugador destacado).
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Estadistica} e
 * <b>implementa</b> sus métodos abstractos. La crea {@link Estadistica#crear(String, String)}
 * cuando el deporte es "baloncesto", o el registro de partidos.
 */
public class EstadisticaBasket extends Estadistica {

	/** Puntos anotados. */
	private int puntos;
	/** Rebotes capturados. */
	private int rebotes;

	/**
	 * Crea la estadística.
	 *
	 * @param usuarioUsername usuario del jugador
	 * @param puntos          puntos
	 * @param rebotes         rebotes
	 */
	public EstadisticaBasket(String usuarioUsername, int puntos, int rebotes) {
		// El usuario lo guarda la clase padre.
		super(usuarioUsername);
		this.puntos = puntos;
		this.rebotes = rebotes;
	}

	/** @return puntos */
	public int getPuntos() {
		return puntos;
	}

	/** @return rebotes */
	public int getRebotes() {
		return rebotes;
	}

	/** @param puntos nuevos puntos */
	public void setPuntos(int puntos) {
		this.puntos = puntos;
	}

	/** @param rebotes nuevos rebotes */
	public void setRebotes(int rebotes) {
		this.rebotes = rebotes;
	}

	/**
	 * Suma puntos y rebotes de otra estadística de baloncesto.
	 *
	 * @param otra estadística a sumar; si no es de baloncesto, no se hace nada
	 */
	@Override
	public void sumar(Estadistica otra) {
		// Pattern matching: solo se suma si "otra" también es de baloncesto.
		if (otra instanceof EstadisticaBasket o) {
			puntos += o.puntos;
			rebotes += o.rebotes;
		}
	}

	/** @return puntos (valor del ranking) */
	@Override
	public int getValorPrincipal() {
		return puntos;
	}

	/** @return texto con puntos y rebotes */
	@Override
	public String toString() {
		return "puntos=" + puntos + ", rebotes=" + rebotes;
	}

	/** @return nombres de los campos: puntos y rebotes */
	@Override
	public String[] getNombresEstadisticas() {
		// Arreglo literal con los nombres de los campos.
		return new String[] { "puntos", "rebotes" };
	}

	/**
	 * @param nombre "puntos" o "rebotes"
	 * @return el valor del campo, o 0 si el nombre no existe
	 */
	@Override
	public int getValor(String nombre) {
		// Switch expression: cada caso devuelve el atributo correspondiente.
		return switch (nombre) {
		case "puntos" -> puntos;
		case "rebotes" -> rebotes;
		default -> 0;
		};
	}
}

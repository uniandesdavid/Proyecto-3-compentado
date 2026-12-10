// Paquete del modelo de estadísticas deportivas.
package estadisticas;

/**
 * Estadística de tenis de mesa: sets ganados y puntos totales de un jugador.
 * <p>
 * El valor principal son los sets ganados (decide el ranking y el jugador destacado).
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Estadistica} e
 * <b>implementa</b> sus métodos abstractos. La crea {@link Estadistica#crear(String, String)}
 * cuando el deporte es "tenis de mesa" o "mesa", o el registro de partidos.
 */
public class EstadisticaTenisMesa extends Estadistica {

	/** Sets ganados. */
	private int setGanados;
	/** Puntos totales anotados en todos los sets. */
	private int puntosTotales;

	/**
	 * Crea la estadística.
	 *
	 * @param usuarioUsername usuario del jugador
	 * @param setGanados      sets ganados
	 * @param puntosTotales   puntos totales
	 */
	public EstadisticaTenisMesa(String usuarioUsername, int setGanados, int puntosTotales) {
		// El usuario lo guarda la clase padre.
		super(usuarioUsername);
		this.setGanados = setGanados;
		this.puntosTotales = puntosTotales;
	}

	/** @return sets ganados */
	public int getSetGanados() {
		return setGanados;
	}

	/** @return puntos totales */
	public int getPuntosTotales() {
		return puntosTotales;
	}

	/** @param sets nuevos sets ganados */
	public void setSetGanados(int sets) {
		this.setGanados = sets;
	}

	/** @param puntos nuevos puntos totales */
	public void setPuntosTotales(int puntos) {
		this.puntosTotales = puntos;
	}

	/**
	 * Suma sets y puntos de otra estadística de tenis de mesa.
	 *
	 * @param otra estadística a sumar; si no es de tenis de mesa, no se hace nada
	 */
	@Override
	public void sumar(Estadistica otra) {
		// Pattern matching: solo se suma si "otra" también es de tenis de mesa.
		if (otra instanceof EstadisticaTenisMesa o) {
			setGanados += o.setGanados;
			puntosTotales += o.puntosTotales;
		}
	}

	/** @return sets ganados (valor del ranking) */
	@Override
	public int getValorPrincipal() {
		return setGanados;
	}

	/** @return texto con sets y puntos */
	@Override
	public String toString() {
		return "sets=" + setGanados + ", puntos=" + puntosTotales;
	}

	/** @return nombres de los campos: setGanados y puntosTotales */
	@Override
	public String[] getNombresEstadisticas() {
		// Arreglo literal con los nombres de los campos.
		return new String[] { "setGanados", "puntosTotales" };
	}

	/**
	 * @param nombre "setGanados" o "puntosTotales"
	 * @return el valor del campo, o 0 si el nombre no existe
	 */
	@Override
	public int getValor(String nombre) {
		// Switch expression: cada caso devuelve el atributo correspondiente.
		return switch (nombre) {
		case "setGanados" -> setGanados;
		case "puntosTotales" -> puntosTotales;
		default -> 0;
		};
	}
}

// Paquete del modelo de estadísticas deportivas.
package estadisticas;

/**
 * Estadística de fútbol: goles y asistencias (pases de gol) de un jugador.
 * <p>
 * El valor principal son los goles: decide el ranking de goleadores y el jugador destacado.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link Estadistica} e
 * <b>implementa</b> sus cuatro métodos abstractos. Se crea con
 * {@link Estadistica#crear(String, String)} o directamente al registrar un partido.
 * También es la estadística por defecto cuando el deporte no se reconoce.
 */
public class EstadisticaFutbol extends Estadistica {

	/** Goles anotados. */
	private int goles;
	/** Asistencias (pases que terminaron en gol). */
	private int asistencias;

	/**
	 * Crea la estadística.
	 *
	 * @param usuarioUsername usuario del jugador
	 * @param goles           goles
	 * @param asistencias     asistencias
	 */
	public EstadisticaFutbol(String usuarioUsername, int goles, int asistencias) {
		// El usuario lo guarda la clase padre.
		super(usuarioUsername);
		this.goles = goles;
		this.asistencias = asistencias;
	}

	/** @return goles */
	public int getGoles() {
		return goles;
	}

	/** @return asistencias */
	public int getAsistencias() {
		return asistencias;
	}

	/** @param goles nuevos goles */
	public void setGoles(int goles) {
		this.goles = goles;
	}

	/** @param asistencias nuevas asistencias */
	public void setAsistencias(int asistencias) {
		this.asistencias = asistencias;
	}

	/**
	 * Suma goles y asistencias de otra estadística de fútbol.
	 *
	 * @param otra estadística a sumar; si no es de fútbol, no se hace nada
	 */
	@Override
	public void sumar(Estadistica otra) {
		// Pattern matching: si "otra" es EstadisticaFutbol, queda disponible como "o" con ese tipo.
		if (otra instanceof EstadisticaFutbol o) {
			// Se pueden leer los atributos privados de "o" porque es de la misma clase.
			goles += o.goles;
			asistencias += o.asistencias;
		}
	}

	/** @return goles (valor del ranking) */
	@Override
	public int getValorPrincipal() {
		return goles;
	}

	/** @return texto con goles y asistencias */
	@Override
	public String toString() {
		return "goles=" + goles + ", asistencias=" + asistencias;
	}

	/** @return nombres de los campos: goles y asistencias */
	@Override
	public String[] getNombresEstadisticas() {
		// new String[] { ... } crea un arreglo con esos valores iniciales.
		return new String[] { "goles", "asistencias" };
	}

	/**
	 * @param nombre "goles" o "asistencias"
	 * @return el valor del campo, o 0 si el nombre no existe
	 */
	@Override
	public int getValor(String nombre) {
		// Switch expression sobre un texto: devuelve el atributo que corresponde al nombre.
		return switch (nombre) {
		case "goles" -> goles;
		case "asistencias" -> asistencias;
		default -> 0;
		};
	}
}

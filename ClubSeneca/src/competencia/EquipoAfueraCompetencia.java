// Paquete del modelo de competencias externas.
package competencia;

/**
 * Equipo rival de otra institución ("de afuera") que participa en una competencia.
 * <p>
 * Como el club no administra a sus jugadores, solo se guardan datos resumidos que el
 * administrador escribe a mano: nombre, jugador con más puntos, habilitados e inscritos.
 * Su id dentro de la competencia es su propio nombre.
 * <p>
 * Conceptos de POO: <b>hereda</b> de la clase abstracta {@link EquipoCompetencia} e
 * <b>implementa</b> sus métodos abstractos ({@code @Override}). Junto con
 * {@link EquipoPropioCompetencia} permite que la competencia trate a todos los equipos igual
 * (<b>polimorfismo</b>). La crean {@link Competencia#agregarEquipoAfuera(String)}, la
 * persistencia y el ControladorAdministrador.
 */
public class EquipoAfueraCompetencia extends EquipoCompetencia {

	/** Nombre del equipo rival. */
	private String nombre;
	/** Nombre del jugador del rival con más puntos/goles. */
	private String jugadorMasPuntos;
	/** Puntos/goles de ese jugador. */
	private int puntosJugadorMasPuntos;
	/** Número de jugadores habilitados para jugar. */
	private int numHabilitados;
	/** Número de jugadores inscritos. */
	private int numInscritos;

	/**
	 * Crea un equipo de afuera.
	 *
	 * @param nombre nombre del equipo; también se usa como id en la competencia
	 */
	public EquipoAfueraCompetencia(String nombre) {
		// El constructor del padre recibe el id: aquí el id es el mismo nombre.
		super(nombre);
		// Se guarda además como nombre visible.
		this.nombre = nombre;
	}

	/** @return nombre del equipo */
	@Override
	public String getNombre() {
		return nombre;
	}

	/** @return nombre del jugador con más puntos (puede ser {@code null} si no se ha indicado) */
	@Override
	public String getJugadorMasPuntos() {
		return jugadorMasPuntos;
	}

	/** @return jugadores habilitados */
	@Override
	public int getNumHabilitados() {
		return numHabilitados;
	}

	/** @return jugadores inscritos */
	@Override
	public int getNumInscritos() {
		return numInscritos;
	}

	/** @return puntos del jugador con más puntos */
	public int getPuntosJugadorMasPuntos() {
		return puntosJugadorMasPuntos;
	}

	/**
	 * @param num nuevo número de jugadores habilitados
	 */
	public void setNumHabilitados(int num) {
		this.numHabilitados = num;
	}

	/**
	 * @param num nuevo número de jugadores inscritos
	 */
	public void setNumInscritos(int num) {
		this.numInscritos = num;
	}

	/**
	 * @param nombre nombre del jugador con más puntos
	 */
	public void setJugadorMasPuntos(String nombre) {
		// "this.jugadorMasPuntos" es el atributo; "nombre" aquí es el parámetro (no el nombre del equipo).
		this.jugadorMasPuntos = nombre;
	}

	/**
	 * @param puntos puntos del jugador con más puntos
	 */
	public void setPuntosJugadorMasPuntos(int puntos) {
		this.puntosJugadorMasPuntos = puntos;
	}
}

// Paquete del modelo de competencias externas.
package competencia;

/**
 * Equipo tal como participa en una competencia: guarda los puntos que lleva en la tabla y
 * su identificador dentro de la competencia.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b>. No se instancia directamente; sus subclases son
 * {@link EquipoPropioCompetencia} (equipo del club, con nómina de jugadores) y
 * {@link EquipoAfueraCompetencia} (rival externo). Declara métodos <b>abstractos</b> (sin
 * cuerpo) que cada subclase debe implementar, de modo que {@link Competencia} pueda tratar
 * a ambos tipos de la misma forma (<b>polimorfismo</b>): por ejemplo, para pintar la tabla.
 */
public abstract class EquipoCompetencia {

	/** Puntos acumulados en la tabla de posiciones. */
	protected int puntos;
	/** Identificador del equipo dentro de la competencia (id del equipo del club o nombre del rival). */
	protected String equipoCompetenciaId;

	/**
	 * Inicializa el equipo con 0 puntos. Lo llaman las subclases con {@code super(...)}.
	 *
	 * @param equipoCompetenciaId id del equipo dentro de la competencia
	 */
	public EquipoCompetencia(String equipoCompetenciaId) {
		this.equipoCompetenciaId = equipoCompetenciaId;
		// Todo equipo empieza sin puntos.
		this.puntos = 0;
	}

	/** @return id del equipo dentro de la competencia */
	public String getEquipoCompetenciaId() {
		return equipoCompetenciaId;
	}

	/** @return puntos acumulados */
	public int getPuntos() {
		return puntos;
	}

	/**
	 * Suma puntos al equipo (3 por victoria, 1 por empate, 0 por derrota).
	 *
	 * @param puntos puntos que se añaden
	 */
	public void sumarPuntos(int puntos) {
		// "+=" suma al valor actual del atributo.
		this.puntos += puntos;
	}

	/**
	 * @return nombre visible del equipo
	 */
	public abstract String getNombre();

	/**
	 * @return identificación del jugador con más puntos del equipo en la competencia
	 */
	public abstract String getJugadorMasPuntos();

	/**
	 * @return número de jugadores habilitados para jugar
	 */
	public abstract int getNumHabilitados();

	/**
	 * @return número de jugadores inscritos
	 */
	public abstract int getNumInscritos();
}

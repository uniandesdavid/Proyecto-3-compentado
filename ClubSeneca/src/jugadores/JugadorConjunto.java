// Paquete del modelo de jugadores.
package jugadores;

// Equipo del club al que pertenece el jugador.
import equipos.Equipo;
// Estadistica.crear fabrica la estadística adecuada al deporte.
import estadisticas.Estadistica;
// Usuario que juega como este jugador.
import usuarios.Usuario;

/**
 * Jugador de un deporte de conjunto (fútbol, baloncesto, voleibol...) que pertenece a un
 * equipo del club (capa de modelo).
 * <p>
 * Añade a {@link Jugador} la posición, el número de camiseta (único dentro del equipo), el
 * ID del equipo y el deporte. Las reglas para inscribirlo (solo socios, un equipo por
 * deporte, edad acorde a la categoría, cupo y camiseta libre) las comprueba
 * {@link CentralJugadores#inscribirJugadorConjunto}.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Jugador}; <b>sobrecarga de constructores</b>
 * con encadenamiento {@code this(...)}; <b>sobrescritura</b> de {@link #getDeporte()}.
 */
public class JugadorConjunto extends Jugador {

	/** Posición en el campo (portero, defensa, base...). */
	private String posicion;
	/** Número de camiseta. */
	private int camiseta;
	/** ID del equipo al que pertenece. */
	private String equipoId;
	/** Deporte del equipo. */
	private String deporte;

	/**
	 * Crea un jugador tomando el ID y el deporte del objeto {@link Equipo}.
	 *
	 * @param idJugador identificador único
	 * @param usuario usuario que juega
	 * @param posicion posición
	 * @param camiseta número de camiseta
	 * @param equipo equipo al que se une
	 */
	public JugadorConjunto(String idJugador, Usuario usuario, String posicion, int camiseta, Equipo equipo) {
		// this(...) llama al otro constructor extrayendo del equipo su ID y su deporte.
		this(idJugador, usuario, posicion, camiseta, equipo.getIdEquipo(), equipo.getDeporte());
	}

	/**
	 * Crea un jugador con el ID del equipo y el deporte como texto (útil al cargar datos y
	 * para el jugador anónimo).
	 *
	 * @param idJugador identificador único
	 * @param usuario usuario que juega
	 * @param posicion posición
	 * @param camiseta número de camiseta
	 * @param equipoId ID del equipo
	 * @param deporte deporte del equipo
	 */
	public JugadorConjunto(String idJugador, Usuario usuario, String posicion, int camiseta, String equipoId, String deporte) {
		// Parte común en el constructor de Jugador.
		super(idJugador, usuario);
		this.posicion = posicion;
		this.camiseta = camiseta;
		this.equipoId = equipoId;
		this.deporte = deporte;
		// Método fábrica estático: Estadistica.crear devuelve la subclase de estadística que
		// corresponde al deporte (fútbol, baloncesto...), vacía y a nombre de este jugador.
		this.estadisticaAcumulada = Estadistica.crear(deporte, idJugador);
	}

	/**
	 * Devuelve la posición del jugador.
	 *
	 * @return la posición
	 */
	public String getPosicion() {
		return posicion;
	}

	/**
	 * Cambia la posición del jugador.
	 *
	 * @param posicion nueva posición
	 */
	public void setPosicion(String posicion) {
		this.posicion = posicion;
	}

	/**
	 * Devuelve el número de camiseta.
	 *
	 * @return la camiseta
	 */
	public int getCamiseta() {
		return camiseta;
	}

	/**
	 * Cambia el número de camiseta (sin comprobar que esté libre en el equipo).
	 *
	 * @param camiseta nuevo número
	 */
	public void setCamiseta(int camiseta) {
		this.camiseta = camiseta;
	}

	/**
	 * Devuelve el ID del equipo.
	 *
	 * @return ID del equipo
	 */
	public String getEquipoId() {
		return equipoId;
	}

	/**
	 * Implementa el método abstracto de {@link Jugador}.
	 *
	 * @return el deporte del equipo
	 */
	@Override
	public String getDeporte() {
		return deporte;
	}
}

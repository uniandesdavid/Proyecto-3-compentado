// Paquete "jugadores": modelo de los jugadores (individuales y de conjunto) y la central
// que los inscribe y aplica sus reglas.
package jugadores;

// ArrayList / List: lista de asistencias a entrenamientos.
import java.util.ArrayList;
import java.util.List;

// Registro de asistencia del jugador a un entrenamiento.
import entrenamientos.AsistenciaJugador;
// Estadística acumulada del jugador (su tipo concreto depende del deporte).
import estadisticas.Estadistica;
// Entrenador: se usa para saber si el usuario detrás del jugador es entrenador.
import usuarios.Entrenador;
// Usuario: la persona del sistema que juega como este jugador.
import usuarios.Usuario;

/**
 * Clase base de los jugadores del club (capa de modelo).
 * <p>
 * Un <b>jugador</b> es el "rol deportivo" de un {@link Usuario} en un deporte concreto: un
 * mismo socio puede ser jugador de tenis y jugador de un equipo de fútbol a la vez, cada uno
 * con su propio ID. Aquí se guarda lo común: ID, usuario, si es entrenador, amonestaciones,
 * <b>suspensiones</b> (partidos que le quedan sin poder jugar), estadística acumulada y
 * asistencia a entrenamientos.
 * <p>
 * Reglas de suspensión: {@link #suspender(int)} suma partidos (siempre positivos) y
 * {@link #cumplirFechaSuspension()} resta uno cada vez que su equipo juega sin él; mientras
 * queden partidos, {@link #estaSuspendido()} es {@code true} y no puede ser habilitado.
 * <p>
 * Conceptos de POO: <b>clase abstracta</b> con el método abstracto {@link #getDeporte()};
 * <b>herencia</b> hacia {@link JugadorIndividual} y {@link JugadorConjunto}; <b>asociación</b>
 * con {@link Usuario}; atributos {@code protected} para que las subclases los inicialicen
 * (por ejemplo, {@link #estadisticaAcumulada}).
 * <p>
 * La usan {@link CentralJugadores}, {@code Partidos}, los equipos, torneos, entrenamientos,
 * las gráficas y la persistencia.
 */
public abstract class Jugador {

	/** Identificador único del jugador, p. ej. "JUG-5". */
	protected String idJugador;
	/** true si el usuario detrás del jugador es un Entrenador (afecta a la compatibilidad de niveles). */
	protected Boolean esEntrenador;
	/** Partidos de suspensión que le quedan por cumplir (0 = puede jugar). */
	protected int partidosSuspendido;
	/** Número total de amonestaciones recibidas. */
	protected int amonestaciones;
	/** Estadística que va sumando todos sus partidos; la crea cada subclase según el deporte. */
	protected Estadistica estadisticaAcumulada;
	/** Usuario del sistema que juega como este jugador. */
	protected Usuario usuario;
	/** Asistencias registradas a entrenamientos. */
	protected List<AsistenciaJugador> asistencia;

	/**
	 * Inicializa la parte común de un jugador. Solo lo llaman las subclases con {@code super(...)}.
	 *
	 * @param idJugador identificador único
	 * @param usuario usuario que juega como este jugador
	 */
	public Jugador(String idJugador, Usuario usuario) {
		this.idJugador = idJugador;
		this.usuario = usuario;
		// instanceof devuelve true si el objeto es de esa clase (o subclase); false también si es null.
		this.esEntrenador = usuario instanceof Entrenador;
		this.partidosSuspendido = 0;
		this.asistencia = new ArrayList<>();
	}

	/**
	 * Devuelve el ID del jugador.
	 *
	 * @return el ID
	 */
	public String getIdJugador() {
		return idJugador;
	}

	/**
	 * Devuelve el usuario asociado.
	 *
	 * @return el usuario
	 */
	public Usuario getUsuario() {
		return usuario;
	}

	/**
	 * Indica si el jugador es un entrenador.
	 *
	 * @return {@code true} si su usuario es un {@link Entrenador}
	 */
	public Boolean getEsEntrenador() {
		return esEntrenador;
	}

	/**
	 * Deporte o disciplina del jugador. Método abstracto: cada subclase lo guarda a su manera.
	 *
	 * @return el deporte
	 */
	public abstract String getDeporte();

	/**
	 * Devuelve la estadística acumulada del jugador.
	 *
	 * @return la estadística acumulada
	 */
	public Estadistica getEstadisticaAcumulada() {
		return estadisticaAcumulada;
	}

	/**
	 * Suma la estadística de un partido a la acumulada.
	 *
	 * @param estadistica estadística de un partido
	 */
	public void acumularEstadistica(Estadistica estadistica) {
		// sumar es abstracto en Estadistica: cada deporte sabe cómo sumar sus propios valores (polimorfismo).
		estadisticaAcumulada.sumar(estadistica);
	}

	/**
	 * Suma una amonestación al contador del jugador.
	 */
	public void aumentarAmonestaciones() {
		// ++ incrementa en 1.
		amonestaciones++;
	}

	/**
	 * Devuelve el número de amonestaciones.
	 *
	 * @return amonestaciones recibidas
	 */
	public int getAmonestaciones() {
		return amonestaciones;
	}

	/**
	 * Registra una asistencia a un entrenamiento.
	 *
	 * @param asistencia asistencia a añadir
	 */
	public void agregarAsistencia(AsistenciaJugador asistencia) {
		// "this.asistencia" es la lista (atributo); "asistencia" a secas es el parámetro.
		this.asistencia.add(asistencia);
	}

	/**
	 * Devuelve las asistencias (la lista real).
	 *
	 * @return lista de asistencias
	 */
	public List<AsistenciaJugador> getAsistencias() {
		return asistencia;
	}

	/**
	 * Suspende al jugador un número de partidos (se suman a los que ya tuviera).
	 *
	 * @param partidos partidos de suspensión, mayor que 0
	 * @throws IllegalArgumentException si {@code partidos} es 0 o negativo
	 */
	public void suspender(int partidos) {

    // Validación: una suspensión de 0 o menos partidos no tiene sentido.
    if (partidos <= 0) {
        throw new IllegalArgumentException(
                "Los partidos de suspension deben ser positivos");
    }

		// += suma y asigna: se acumulan con suspensiones anteriores.
		partidosSuspendido += partidos;
	}

	/**
	 * Indica si el jugador está suspendido.
	 *
	 * @return {@code true} si le quedan partidos de suspensión
	 */
	public Boolean estaSuspendido() {
		return partidosSuspendido > 0;
	}

	/**
	 * Devuelve los partidos de suspensión que le quedan.
	 *
	 * @return partidos pendientes
	 */
	public int getPartidosSuspendido() {
		return partidosSuspendido;
	}

	/**
	 * Descuenta un partido de suspensión (si le queda alguno). Lo llama {@code Partidos}
	 * al cerrar un partido de su equipo.
	 */
	public void cumplirFechaSuspension() {
		// La comprobación evita que el contador baje de 0.
		if (partidosSuspendido > 0) {
			partidosSuspendido--;
		}
	}
}

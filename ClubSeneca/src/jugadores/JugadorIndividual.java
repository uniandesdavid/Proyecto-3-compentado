// Paquete del modelo de jugadores.
package jugadores;

// LocalDate: fecha de cada cambio de ELO.
import java.time.LocalDate;
// ArrayList / List: historiales de ELO y de fechas.
import java.util.ArrayList;
import java.util.List;

// Estadistica.crear fabrica la estadística adecuada a la disciplina.
import estadisticas.Estadistica;
// Usuario que juega como este jugador.
import usuarios.Usuario;

/**
 * Jugador de un deporte individual o de raqueta (tenis, pádel, tenis de mesa) (capa de modelo).
 * <p>
 * Añade a {@link Jugador}:
 * <ul>
 * <li>un <b>nivel</b> declarado (Principiante, Intermedio o Avanzado);</li>
 * <li>una puntuación <b>ELO</b> que sube al ganar y baja al perder
 * (la calcula {@link CentralJugadores#actualizarElo}), con su <b>historial</b> fechado para
 * poder dibujar su evolución en las gráficas.</li>
 * </ul>
 * Regla de compatibilidad ({@link #esNivelCompatible(JugadorIndividual)}): dos jugadores
 * pueden enfrentarse si son de la misma disciplina y sus niveles se diferencian como mucho
 * en uno; si alguno es entrenador, siempre son compatibles.
 * <p>
 * Conceptos de POO: <b>herencia</b> de {@link Jugador}; <b>constante de clase</b>
 * ({@code public static final}); <b>copias defensivas</b> de las listas de historial.
 */
public class JugadorIndividual extends Jugador {

	/**
	 * Niveles válidos, ordenados de menor a mayor. List.of crea una lista <b>inmutable</b>
	 * (no se puede añadir ni quitar nada). Su posición (indexOf) se usa para comparar niveles.
	 */
	public static final List<String> NIVELES = List.of("Principiante", "Intermedio", "Avanzado");

	/** Nivel declarado: uno de {@link #NIVELES}. */
	private String nivel;
	/** Disciplina que juega (tenis, pádel, tenis de mesa). */
	private String disciplina;
	/** Puntuación ELO actual. */
	private float elo;
	/** Todos los valores de ELO que ha tenido, en orden. */
	private List<Float> historialElo;
	/** Fecha de cada valor de {@link #historialElo} (misma posición = mismo cambio). */
	private List<LocalDate> historialFechasElo;

	/**
	 * Crea un jugador individual con su ELO inicial como primer punto del historial.
	 *
	 * @param idJugador identificador único
	 * @param usuario usuario que juega
	 * @param disciplina disciplina
	 * @param nivel nivel declarado
	 * @param elo ELO inicial
	 */
	public JugadorIndividual(String idJugador, Usuario usuario, String disciplina, String nivel, float elo) {
		// Parte común en el constructor de Jugador.
		super(idJugador, usuario);
		this.disciplina = disciplina;
		this.nivel = nivel;
		this.elo = elo;
		// List.of(elo) es inmutable; se envuelve en new ArrayList<>(...) para obtener una lista que
		// sí se pueda ampliar. El float se "autoempaqueta" a Float para caber en List<Float>.
		this.historialElo = new ArrayList<>(List.of(elo));
		// LocalDate.now() devuelve la fecha de hoy según el reloj del sistema.
		this.historialFechasElo = new ArrayList<>(List.of(LocalDate.now()));
		// Método fábrica: crea la estadística vacía adecuada a la disciplina.
		this.estadisticaAcumulada = Estadistica.crear(disciplina, idJugador);
	}

	/**
	 * Devuelve el nivel declarado.
	 *
	 * @return el nivel
	 */
	public String getNivel() {
		return nivel;
	}

	/**
	 * Cambia el nivel (sin validarlo contra {@link #NIVELES}).
	 *
	 * @param nivel nuevo nivel
	 */
	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	/**
	 * Devuelve la disciplina.
	 *
	 * @return la disciplina
	 */
	public String getDisciplina() {
		return disciplina;
	}

	/**
	 * Cambia la disciplina.
	 *
	 * @param disciplina nueva disciplina
	 */
	public void setDisciplina(String disciplina) {
		this.disciplina = disciplina;
	}

	/**
	 * Devuelve el ELO actual.
	 *
	 * @return el ELO
	 */
	public float getElo() {
		return elo;
	}

	/**
	 * Cambia el ELO y anota el nuevo valor, con la fecha de hoy, en el historial.
	 *
	 * @param elo nuevo ELO
	 */
	public void setElo(float elo) {
		this.elo = elo;
		// Las dos listas crecen a la vez para que cada posición empareje valor y fecha.
		historialElo.add(elo);
		historialFechasElo.add(LocalDate.now());
	}

	/**
	 * Devuelve una copia del historial de ELO.
	 *
	 * @return lista nueva con los valores
	 */
	public List<Float> getHistorialElo() {
		// Copia defensiva: quien la reciba no puede alterar el historial real.
		return new ArrayList<>(historialElo);
	}

	/**
	 * Sustituye el historial de ELO (lo usa la persistencia al cargar los datos).
	 *
	 * @param historialElo valores a guardar (se copian)
	 */
	public void setHistorialElo(List<Float> historialElo) {
		this.historialElo = new ArrayList<>(historialElo);
	}

	/**
	 * Devuelve una copia del historial de fechas.
	 *
	 * @return lista nueva con las fechas
	 */
	public List<LocalDate> getHistorialFechasElo() {
		return new ArrayList<>(historialFechasElo);
	}

	/**
	 * Sustituye el historial de fechas (lo usa la persistencia al cargar los datos).
	 *
	 * @param historialFechasElo fechas a guardar (se copian)
	 */
	public void setHistorialFechasElo(List<LocalDate> historialFechasElo) {
		this.historialFechasElo = new ArrayList<>(historialFechasElo);
	}

	/**
	 * Devuelve el ELO que tenía el jugador en una fecha: el último valor registrado en o antes
	 * de ese día. Si la fecha es anterior a todo el historial, devuelve el primer valor.
	 *
	 * @param fecha día consultado
	 * @return el ELO en esa fecha
	 */
	public float getEloAl(LocalDate fecha) {
		// Valor de partida: el primero del historial, o el ELO actual si el historial está vacío.
		float resultado = historialElo.isEmpty() ? elo : historialElo.get(0);
		// Math.min por seguridad: si las dos listas tuvieran distinto tamaño, no se sale de ninguna.
		int total = Math.min(historialElo.size(), historialFechasElo.size());
		for (int i = 0; i < total; i++) {
			// "no es posterior" = es el mismo día o anterior. Como el historial está en orden, al final
			// queda el último valor que no supera la fecha.
			if (!historialFechasElo.get(i).isAfter(fecha)) {
				// List.get(i) devuelve el elemento de la posición i (el Float se desempaqueta a float).
				resultado = historialElo.get(i);
			}
		}
		return resultado;
	}

	/**
	 * Implementa el método abstracto de {@link Jugador}.
	 *
	 * @return la disciplina
	 */
	@Override
	public String getDeporte() {
		return disciplina;
	}

	/**
	 * Regla de emparejamiento: ¿pueden enfrentarse este jugador y otro?
	 *
	 * @param otro el otro jugador individual
	 * @return {@code true} si son de la misma disciplina (sin importar mayúsculas), ambos
	 *         niveles son válidos y, o bien alguno es entrenador, o bien sus niveles se
	 *         diferencian en 1 como mucho; {@code false} en otro caso (también si falta algún dato)
	 */
	public Boolean esNivelCompatible(JugadorIndividual otro) {

		// Cualquier dato ausente hace imposible comparar.
		if (otro == null || nivel == null || disciplina == null
				|| otro.getNivel() == null
				|| otro.getDisciplina() == null) {
			return false;
		}

		// Deben jugar la misma disciplina.
		if (!disciplina.equalsIgnoreCase(otro.getDisciplina())) {
			return false;
		}

		// indexOf devuelve la posición del nivel en la lista (0, 1 o 2) o -1 si no está.
		int nivel1 = NIVELES.indexOf(nivel);
		int nivel2 = NIVELES.indexOf(otro.getNivel());

		// Un nivel desconocido no es compatible con nada.
		if (nivel1 == -1 || nivel2 == -1) {
			return false;
		}

		// Excepción a la regla: un entrenador puede enfrentarse a cualquiera de su disciplina.
		if (Boolean.TRUE.equals(esEntrenador)
				|| Boolean.TRUE.equals(otro.getEsEntrenador())) {
			return true;
		}

		// Math.abs da el valor absoluto: la distancia entre niveles debe ser 0 o 1
		// (Principiante no puede enfrentarse a Avanzado).
		return Math.abs(nivel1 - nivel2) <= 1;
	}
}

package torneos;

// LocalDate (API java.time): LocalDate.now() da la fecha de hoy.
import java.time.LocalDate;
// ArrayList y List: listas de Java.
import java.util.ArrayList;
import java.util.List;

// BonoDescuento: premio que da un porcentaje de descuento en la tienda o la cafetería.
import premios.BonoDescuento;
import premios.Premio;
import usuarios.Usuario;

/**
 * Torneo recreativo: la inscripción es gratis y cada integrante del ganador
 * recibe un bono de descuento (un porcentaje) para la tienda o la cafetería.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea {@link CentralTorneos#crearTorneo}
 * cuando el tipo es "recreativo".
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link Torneo} e
 * <b>implementa</b> sus métodos abstractos {@link #calcularTarifa} y
 * {@link #asignarPremios}. Comparada con {@link TorneoCompetitivo}, muestra el
 * <b>polimorfismo</b>: el mismo mensaje {@code asignarPremios()} produce premios distintos según la clase.
 */
public class TorneoRecreativo extends Torneo {

	/** Porcentaje de descuento del bono que gana cada integrante del primer puesto (entre 1 y 100). */
	private float porcentajeBono;

	/**
	 * Crea un torneo recreativo.
	 *
	 * @param idTorneo identificador
	 * @param nombre nombre del torneo
	 * @param deporte deporte
	 * @param tipoParticipante "individual" o "equipo"
	 * @param modalidad "sencillos", "dobles" o vacío (equipos)
	 * @param categoria categoría (solo para equipos)
	 * @param nivel nivel (solo para individuales)
	 * @param cupos cupos totales
	 * @param cuposPreferenciales cupos preferenciales
	 * @param fecha fecha del torneo
	 * @param porcentajeBono porcentaje del bono para el ganador
	 */
	public TorneoRecreativo(String idTorneo, String nombre, String deporte, String tipoParticipante, String modalidad,
			String categoria, String nivel, int cupos, int cuposPreferenciales, LocalDate fecha, float porcentajeBono) {
		// Los datos comunes los inicializa el constructor de Torneo.
		super(idTorneo, nombre, deporte, tipoParticipante, modalidad, categoria, nivel, cupos, cuposPreferenciales, fecha);
		this.porcentajeBono = porcentajeBono;
	}

	/**
	 * Devuelve el porcentaje del bono.
	 *
	 * @return el porcentaje
	 */
	public float getPorcentajeBono() {
		return porcentajeBono;
	}

	/**
	 * Los torneos recreativos son gratis para todos.
	 *
	 * @param usuario usuario que se inscribe (no se usa)
	 * @return 0
	 */
	@Override
	public float calcularTarifa(Usuario usuario) {
		return 0;
	}

	/**
	 * Crea un bono de descuento para cada integrante del primer puesto
	 * (uno si es individual, dos si es pareja, uno por integrante si es equipo).
	 *
	 * @return lista de bonos creados
	 */
	@Override
	public List<Premio> asignarPremios() {
		List<Premio> nuevos = new ArrayList<>();
		// Contador para numerar los bonos: "<torneo>-B1", "<torneo>-B2"...
		int n = 1;
		// getUsernames() es polimórfico: devuelve 1, 2 o N usuarios según el tipo de participante ganador.
		for (String username : posiciones.get(0).getUsernames()) {
			// Un BonoDescuento es un Premio (herencia), por eso cabe en la List<Premio>.
			nuevos.add(new BonoDescuento(idTorneo + "-B" + n, idTorneo, 1, username, LocalDate.now(), porcentajeBono));
			n++;
		}
		return nuevos;
	}

	/**
	 * Resumen del torneo: el de {@link Torneo} más el tipo y el porcentaje del bono.
	 *
	 * @return descripción del torneo
	 */
	@Override
	public String toString() {
		// En String.format, "%%" escribe un signo % literal.
		return super.toString() + String.format(" | recreativo, bono %.0f%%", porcentajeBono);
	}
}

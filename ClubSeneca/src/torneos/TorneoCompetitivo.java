package torneos;

// LocalDate (API java.time): fecha sin hora; LocalDate.now() da la fecha de hoy.
import java.time.LocalDate;
// ArrayList y List: listas de Java.
import java.util.ArrayList;
import java.util.List;

// Premio: clase base de los premios; PremioEfectivo: premio en dinero.
import premios.Premio;
import premios.PremioEfectivo;
// Tipos de usuario.
import usuarios.Empleado;
import usuarios.Usuario;

/**
 * Torneo competitivo: cobra una tarifa de inscripción y el ganador recibe en
 * efectivo el 70 % de lo recaudado.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. La crea {@link CentralTorneos#crearTorneo}
 * cuando el tipo es "competitivo"; la leen la persistencia, los reportes y la interfaz.
 * <p>
 * Reglas de negocio:
 * <ul>
 * <li>los empleados se inscriben gratis; los demás pagan la tarifa;</li>
 * <li>el recaudo es la suma de lo pagado por todos los inscritos;</li>
 * <li>premio al primer puesto = 70 % del recaudo, salvo si el ganador es un empleado individual (no recibe premio).</li>
 * </ul>
 * <p>
 * Concepto de POO: <b>hereda</b> de la clase abstracta {@link Torneo},
 * <b>implementa</b> sus métodos abstractos ({@link #calcularTarifa}, {@link #asignarPremios})
 * y <b>sobrescribe</b> {@link #calcularRecaudo()} e {@link #inscribir} (esta última
 * reutiliza la del padre con {@code super.inscribir(...)} y añade la actualización del recaudo).
 */
public class TorneoCompetitivo extends Torneo {

	/** Valor que paga cada participante al inscribirse. */
	private float tarifa;
	/** Total recaudado por inscripciones (se recalcula al inscribir). */
	private float recaudo;
	/** Fracción del recaudo que se entrega como premio al ganador (0.70 = 70 %). */
	private float porcentajePremio = 0.70f;

	/**
	 * Crea un torneo competitivo.
	 *
	 * @param idTorneo identificador
	 * @param nombre nombre del torneo
	 * @param deporte deporte
	 * @param tipoParticipante "individual" o "equipo"
	 * @param modalidad "sencillos", "dobles" o vacío (equipos)
	 * @param categoria categoría (solo para equipos)
	 * @param nivel nivel (solo para individuales)
	 * @param cupos cupos totales
	 * @param cuposPreferenciales cupos reservados como preferenciales
	 * @param fecha fecha del torneo
	 * @param tarifa tarifa de inscripción
	 */
	public TorneoCompetitivo(String idTorneo, String nombre, String deporte, String tipoParticipante, String modalidad,
			String categoria, String nivel, int cupos, int cuposPreferenciales, LocalDate fecha, float tarifa) {
		// Los datos comunes los inicializa el constructor de Torneo.
		super(idTorneo, nombre, deporte, tipoParticipante, modalidad, categoria, nivel, cupos, cuposPreferenciales, fecha);
		this.tarifa = tarifa;
		// Al crearse no hay inscritos, así que no hay recaudo.
		this.recaudo = 0;
	}

	/**
	 * Devuelve la tarifa de inscripción.
	 *
	 * @return la tarifa
	 */
	public float getTarifa() {
		return tarifa;
	}

	/**
	 * Devuelve el último recaudo calculado.
	 *
	 * @return el recaudo
	 */
	public float getRecaudo() {
		return recaudo;
	}

	/**
	 * Tarifa que paga un usuario: los empleados no pagan.
	 *
	 * @param usuario usuario que se inscribe
	 * @return 0 si es empleado; la tarifa en otro caso
	 */
	@Override
	public float calcularTarifa(Usuario usuario) {
		// instanceof revisa el tipo real del objeto; el ternario elige 0 o la tarifa.
		return usuario instanceof Empleado ? 0 : tarifa;
	}

	/**
	 * Suma lo pagado por todos los inscritos y lo guarda en {@code recaudo}.
	 *
	 * @return el recaudo total
	 */
	@Override
	public float calcularRecaudo() {
		float total = 0;
		// "inscripciones" es un atributo protected heredado de Torneo: la subclase lo puede usar directamente.
		for (InscripcionTorneo inscripcion : inscripciones) {
			total += inscripcion.getTarifaPagada();
		}
		recaudo = total;
		return recaudo;
	}

	/**
	 * Inscribe al participante (como en {@link Torneo}) y actualiza el recaudo.
	 *
	 * @param participante participante a inscribir
	 * @param tipoCupo "preferencial" o "regular"
	 * @param tarifa valor pagado
	 * @return la inscripción creada
	 */
	@Override
	public InscripcionTorneo inscribir(ParticipanteTorneo participante, String tipoCupo, float tarifa) {
		// super.inscribir ejecuta la versión del padre (crea y guarda la inscripción).
		InscripcionTorneo inscripcion = super.inscribir(participante, tipoCupo, tarifa);
		// Luego se recalcula el recaudo con la nueva inscripción.
		calcularRecaudo();
		return inscripcion;
	}

	/**
	 * Crea el premio en efectivo del primer puesto (70 % del recaudo).
	 * Si el ganador es un empleado inscrito individualmente, no hay premio.
	 *
	 * @return lista con el premio, o vacía si no corresponde
	 */
	@Override
	public List<Premio> asignarPremios() {
		List<Premio> nuevos = new ArrayList<>();
		// posiciones.get(0) es el primer puesto (finalizar() ya comprobó que hay posiciones).
		ParticipanteTorneo ganador = posiciones.get(0);
		// Pattern matching: si el ganador es individual, se usa como "individual" para preguntar si es empleado.
		if (ganador instanceof ParticipanteIndividual individual && individual.getEsEmpleado()) {
			// Regla: los empleados no reciben premio en efectivo; se devuelve la lista vacía.
			return nuevos;
		}
		// Premio en efectivo: id "<torneo>-P1", puesto 1, beneficiario = nombre del ganador, fecha de hoy y 70 % del recaudo.
		nuevos.add(new PremioEfectivo(idTorneo + "-P1", idTorneo, 1, ganador.getNombre(), LocalDate.now(),
				calcularRecaudo() * porcentajePremio));
		return nuevos;
	}

	/**
	 * Resumen del torneo: el de {@link Torneo} más el tipo y la tarifa.
	 *
	 * @return descripción del torneo
	 */
	@Override
	public String toString() {
		// %.0f muestra la tarifa sin decimales.
		return super.toString() + String.format(" | competitivo, tarifa %.0f", tarifa);
	}

	/**
	 * Restaura el recaudo guardado (lo usa la persistencia al cargar datos).
	 *
	 * @param recaudo recaudo guardado
	 */
	public void restaurarRecaudo(float recaudo) {
		this.recaudo = recaudo;
	}
}

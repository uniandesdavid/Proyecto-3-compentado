// Paquete del modelo de competencias externas.
package competencia;

// List: interfaz general de listas, tipo de retorno de la tabla de posiciones.
import java.util.List;

/**
 * Competencia de la liga "Cerros": un torneo todos contra todos sin fases.
 * <p>
 * Regla de dominio: los equipos suman 3 puntos por victoria, 1 por empate (solo en fútbol)
 * y 0 por derrota; la tabla se ordena por puntos y, si hay empate, por enfrentamiento directo.
 * Toda esa lógica ya está en la clase padre, por eso esta clase es tan corta.
 * <p>
 * Conceptos de POO: <b>herencia</b> de la clase abstracta {@link Competencia}. Es una clase
 * <b>concreta</b>: a diferencia de Competencia, sí se puede instanciar con {@code new}.
 * La crean {@link CentralCompetencias} y la persistencia de competencias.
 */
public class CompetenciaCerros extends Competencia {

	/**
	 * Crea una competencia Cerros.
	 *
	 * @param idCompetencia          identificador único
	 * @param nombre                 nombre de la competencia
	 * @param entidad                entidad organizadora
	 * @param temporada              temporada
	 * @param deporte                deporte
	 * @param categoria              categoría
	 * @param formato                descripción del formato
	 * @param nominaMinima           mínimo de jugadores en la nómina de cada equipo
	 * @param equivalenciaSuspension amonestaciones que equivalen a una suspensión
	 */
	public CompetenciaCerros(String idCompetencia, String nombre, String entidad, String temporada, String deporte,
			String categoria, String formato, int nominaMinima, int equivalenciaSuspension) {
		// Se pasa todo al constructor de Competencia; esta subclase no tiene atributos propios.
		super(idCompetencia, nombre, entidad, temporada, deporte, categoria, formato, nominaMinima, equivalenciaSuspension);
	}

	/**
	 * Devuelve la tabla de posiciones general. Se sobrescribe (aunque solo llama a la versión
	 * del padre) para dejar explícito que Cerros usa la tabla única, sin grupos.
	 *
	 * @return equipos ordenados por puntos y enfrentamiento directo
	 */
	@Override
	public List<EquipoCompetencia> getTablaPosiciones() {
		// super.getTablaPosiciones() ejecuta la implementación heredada de Competencia.
		return super.getTablaPosiciones();
	}
}

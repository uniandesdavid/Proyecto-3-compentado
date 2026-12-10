// Paquete del modelo de competencias externas.
package competencia;

// ArrayList: lista dinámica que crece sola.
import java.util.ArrayList;
// Arrays: utilidades estáticas para trabajar con arreglos (convertir a lista, copiar, etc.).
import java.util.Arrays;
// List: interfaz general de listas.
import java.util.List;

// Excepciones propias del proyecto.
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.MarcadorInvalidoException;
import excepciones.RequisitosInscripcionException;
// Partido que se juega dentro de una competencia.
import partidos.PartidoCompetencia;

/**
 * Competencia organizada por ASCUN (Asociación Colombiana Universitaria de Deportes).
 * <p>
 * Regla de dominio: se juega en dos fases. Primero una <b>fase de grupos</b> (grupos de
 * hasta 4 equipos que juegan entre sí) y luego una <b>fase de eliminación directa</b> a la
 * que pasan los 2 mejores de cada grupo; en esa fase, quien pierde un partido queda fuera.
 * <p>
 * Conceptos de POO: <b>herencia</b> (extiende la clase abstracta {@link Competencia} y
 * reutiliza todo su comportamiento común), <b>sobrescritura</b> de
 * {@link #registrarResultado(String, int, int)} para añadir la eliminación de equipos, y
 * <b>sobrecarga</b> de {@code getTablaPosiciones} con una versión que recibe un grupo.
 * Usa <b>composición</b>: contiene una {@link FaseGrupos} y una {@link FaseEliminacionDirecta}.
 * <p>
 * La crean {@link CentralCompetencias} y la persistencia; la usan ControladorAdministrador y
 * la pantalla de partidos de competencias.
 */
public class CompetenciaASCUN extends Competencia {

	/** Cuántos equipos de cada grupo pasan a la fase de eliminación directa (siempre 2). */
	private int numeroClasificadoresGrupos;
	/** Fase de grupos de la competencia. */
	private FaseGrupos faseGrupos;
	/** Fase de eliminación directa (llaves) de la competencia. */
	private FaseEliminacionDirecta faseEliminacion;

	/**
	 * Crea una competencia ASCUN con grupos de máximo 4 equipos y 2 clasificados por grupo.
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
	public CompetenciaASCUN(String idCompetencia, String nombre, String entidad, String temporada, String deporte,
			String categoria, String formato, int nominaMinima, int equivalenciaSuspension) {
		// super(...) llama al constructor de la clase padre Competencia para inicializar los atributos comunes.
		super(idCompetencia, nombre, entidad, temporada, deporte, categoria, formato, nominaMinima, equivalenciaSuspension);
		// Por reglamento pasan los 2 primeros de cada grupo.
		this.numeroClasificadoresGrupos = 2;
		// La fase de grupos admite como máximo 4 equipos por grupo.
		this.faseGrupos = new FaseGrupos(4);
		// La fase de eliminación empieza vacía; se llena al terminar la fase de grupos.
		this.faseEliminacion = new FaseEliminacionDirecta();
	}

	/**
	 * Crea un grupo nuevo en la fase de grupos.
	 *
	 * @param nombreGrupo nombre del grupo (p. ej. "A")
	 * @throws ElementoDuplicadoException si ya existe un grupo con ese nombre
	 */
	public void crearGrupo(String nombreGrupo) throws ElementoDuplicadoException {
		// Se delega en la fase de grupos, que es la dueña de los grupos.
		faseGrupos.crearGrupo(nombreGrupo);
	}

	/**
	 * Mete en un grupo a un equipo que ya participa en la competencia.
	 *
	 * @param nombreGrupo nombre del grupo
	 * @param equipoId    id del equipo dentro de la competencia
	 * @throws ElementoNoEncontradoException  si el equipo no participa o el grupo no existe
	 * @throws RequisitosInscripcionException si el grupo ya está lleno
	 * @throws ElementoDuplicadoException     si el equipo ya está en algún grupo
	 */
	public void inscribirEquipoAGrupo(String nombreGrupo, String equipoId)
			throws ElementoNoEncontradoException, RequisitosInscripcionException, ElementoDuplicadoException {
		// Solo se puede agrupar a equipos inscritos en la competencia; getEquipoParticipante devuelve null si no lo está.
		if (getEquipoParticipante(equipoId) == null) {
			// "nombre" es un atributo protected heredado de Competencia, por eso se puede usar directamente.
			throw new ElementoNoEncontradoException("El equipo " + equipoId + " no participa en " + nombre);
		}
		// La fase de grupos valida que exista el grupo, que no esté lleno y que el equipo no esté repetido.
		faseGrupos.agregarEquipoAGrupo(nombreGrupo, equipoId);
	}

	/**
	 * Termina la fase de grupos: pasa los mejores equipos de cada grupo a la eliminación directa.
	 */
	public void terminarFaseGrupos() {
		// Se delega en el método privado que hace la clasificación.
		clasificarEquipos();
	}

	/**
	 * Toma los {@code numeroClasificadoresGrupos} primeros de la tabla de cada grupo y los
	 * agrega a la fase de eliminación directa.
	 */
	private void clasificarEquipos() {
		// Se recorre cada grupo de la fase de grupos.
		for (Grupo grupo : faseGrupos.getGrupos()) {
			// Lista con los ids de los equipos del grupo en orden de posición.
			List<String> ids = new ArrayList<>();
			// getTablaPosiciones(nombre) devuelve los equipos de ese grupo ya ordenados por puntos.
			for (EquipoCompetencia equipo : getTablaPosiciones(grupo.getNombre())) {
				ids.add(equipo.getEquipoCompetenciaId());
			}
			// subList(0, n) toma los n primeros; Math.min evita pasarse si el grupo tiene menos equipos;
			// toArray(new String[0]) convierte la lista en un arreglo String[] que es lo que recibe agregarEquipos.
			faseEliminacion.agregarEquipos(ids.subList(0, Math.min(numeroClasificadoresGrupos, ids.size())).toArray(new String[0]));
		}
	}

	/**
	 * Elimina a un equipo de la fase de eliminación directa.
	 *
	 * @param equipoId id del equipo eliminado
	 */
	public void eliminarEquipo(String equipoId) {
		// La fase de eliminación lo pasa de "restantes" a "eliminados".
		faseEliminacion.eliminarEquipo(equipoId);
	}

	/**
	 * Registra el resultado de un partido (suma puntos como en cualquier competencia) y, si
	 * ambos equipos siguen vivos en la eliminación directa y no hubo empate, elimina al perdedor.
	 *
	 * @param idPartido        id del partido
	 * @param puntuacionPropio marcador del equipo local (propio)
	 * @param puntuacionAfuera marcador del equipo visitante (de afuera)
	 * @throws ElementoNoEncontradoException si el partido no pertenece a la competencia
	 * @throws MarcadorInvalidoException     si hay empate en un deporte que no lo permite
	 */
	@Override
	public void registrarResultado(String idPartido, int puntuacionPropio, int puntuacionAfuera)
			throws ElementoNoEncontradoException, MarcadorInvalidoException {
		// Primero se ejecuta la lógica común de la clase padre (validar y sumar puntos).
		super.registrarResultado(idPartido, puntuacionPropio, puntuacionAfuera);
		// buscarPartido es protected en Competencia: la subclase puede usarlo.
		PartidoCompetencia partido = buscarPartido(idPartido);
		// Arrays.asList envuelve el arreglo en una List para poder usar contains().
		List<String> restantes = Arrays.asList(faseEliminacion.getEquiposRestantes());
		// Ids de los dos equipos que jugaron el partido.
		String propio = partido.getEquipoPropio().getEquipoCompetenciaId();
		String afuera = partido.getEquipoAfuera().getEquipoCompetenciaId();
		// Solo es partido de eliminación si los dos equipos siguen en la llave y alguien ganó.
		if (restantes.contains(propio) && restantes.contains(afuera) && puntuacionPropio != puntuacionAfuera) {
			// Operador ternario (cond ? a : b): si ganó el propio se elimina al de afuera; si no, al propio.
			eliminarEquipo(puntuacionPropio > puntuacionAfuera ? afuera : propio);
		}
	}

	/**
	 * Devuelve la tabla de posiciones filtrada por grupo (sobrecarga del método heredado).
	 *
	 * @param nombreGrupo nombre del grupo; si es {@code null} o no existe se devuelve la tabla general
	 * @return equipos del grupo ordenados por posición
	 */
	public List<EquipoCompetencia> getTablaPosiciones(String nombreGrupo) {
		// Ternario: si no se dio nombre, grupo queda null; si se dio, se busca en la fase de grupos.
		Grupo grupo = nombreGrupo == null ? null : faseGrupos.getGrupo(nombreGrupo);
		// Sin grupo válido se devuelve la tabla completa de la competencia.
		if (grupo == null) {
			return getTablaPosiciones();
		}
		// Lista donde se copian solo los equipos del grupo.
		List<EquipoCompetencia> tabla = new ArrayList<>();
		// Se recorre la tabla general (ya ordenada) para conservar el orden de posiciones.
		for (EquipoCompetencia equipo : getTablaPosiciones()) {
			// Se incluye el equipo solo si su id está en el arreglo de equipos del grupo.
			if (Arrays.asList(grupo.getEquipos()).contains(equipo.getEquipoCompetenciaId())) {
				tabla.add(equipo);
			}
		}
		// Tabla del grupo, en el mismo orden que la general.
		return tabla;
	}

	/**
	 * @return cuántos equipos de cada grupo clasifican
	 */
	public int getNumeroClasificadoresGrupos() {
		return numeroClasificadoresGrupos;
	}

	/**
	 * @return la fase de grupos de la competencia
	 */
	public FaseGrupos getFaseGrupos() {
		return faseGrupos;
	}

	/**
	 * @return la fase de eliminación directa de la competencia
	 */
	public FaseEliminacionDirecta getFaseEliminacion() {
		return faseEliminacion;
	}
}

// Paquete del modelo de competencias externas.
package competencia;

// ArrayList: lista dinámica.
import java.util.ArrayList;
// Arrays: utilidades para arreglos.
import java.util.Arrays;
// HashMap: mapa clave -> valor.
import java.util.HashMap;
// List: interfaz general de listas.
import java.util.List;

// Excepciones propias del proyecto.
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.RequisitosInscripcionException;

/**
 * Fase de grupos de una competencia ASCUN.
 * <p>
 * Reglas de dominio: cada grupo tiene un nombre único, admite como máximo
 * {@code maximoEnGrupo} equipos y un equipo solo puede estar en un grupo.
 * <p>
 * Concepto de POO: <b>composición</b>; forma parte de {@link CompetenciaASCUN} y a su vez
 * contiene varios {@link Grupo}. La usan también la persistencia, el ControladorAdministrador
 * y la pantalla de partidos de competencias.
 */
public class FaseGrupos {

	/** Máximo de equipos por grupo. */
	private int maximoEnGrupo;
	/** Grupos de la fase, indexados por nombre. */
	private HashMap<String, Grupo> grupos;

	/**
	 * Crea una fase de grupos vacía.
	 *
	 * @param maximoEnGrupo máximo de equipos que admite cada grupo
	 */
	public FaseGrupos(int maximoEnGrupo) {
		this.maximoEnGrupo = maximoEnGrupo;
		this.grupos = new HashMap<>();
	}

	/**
	 * Crea un grupo vacío.
	 *
	 * @param nombre nombre del grupo
	 * @throws ElementoDuplicadoException si ya existe un grupo con ese nombre
	 */
	public void crearGrupo(String nombre) throws ElementoDuplicadoException {
		// No se permiten dos grupos con el mismo nombre.
		if (grupos.containsKey(nombre)) {
			throw new ElementoDuplicadoException("Ya existe el grupo " + nombre);
		}
		// Se crea el grupo y se guarda bajo su nombre.
		grupos.put(nombre, new Grupo(nombre));
	}

	/**
	 * Mete un equipo en un grupo, validando las reglas de la fase.
	 *
	 * @param nombreGrupo nombre del grupo
	 * @param equipoId    id del equipo
	 * @throws ElementoNoEncontradoException  si el grupo no existe
	 * @throws RequisitosInscripcionException si el grupo ya está lleno
	 * @throws ElementoDuplicadoException     si el equipo ya está en algún grupo
	 */
	public void agregarEquipoAGrupo(String nombreGrupo, String equipoId)
			throws ElementoNoEncontradoException, RequisitosInscripcionException, ElementoDuplicadoException {
		// Se busca el grupo destino.
		Grupo grupo = getGrupo(nombreGrupo);
		// Si no existe, se avisa con una excepción.
		if (grupo == null) {
			throw new ElementoNoEncontradoException("No existe el grupo " + nombreGrupo);
		}
		// Se revisan todos los grupos para que el equipo no quede en dos a la vez.
		for (Grupo otro : grupos.values()) {
			if (Arrays.asList(otro.getEquipos()).contains(equipoId)) {
				throw new ElementoDuplicadoException("El equipo ya está en el grupo " + otro.getNombre());
			}
		}
		// Se respeta el cupo máximo del grupo.
		if (grupo.getEquipos().length >= maximoEnGrupo) {
			throw new RequisitosInscripcionException("El grupo " + nombreGrupo + " ya tiene " + maximoEnGrupo + " equipos");
		}
		// Pasadas todas las validaciones, se agrega.
		grupo.agregarEquipo(equipoId);
	}

	/**
	 * @param nombre nombre del grupo
	 * @return el grupo, o {@code null} si no existe
	 */
	public Grupo getGrupo(String nombre) {
		return grupos.get(nombre);
	}

	/**
	 * @return copia en lista de los grupos (orden no garantizado, porque es un HashMap)
	 */
	public List<Grupo> getGrupos() {
		return new ArrayList<>(grupos.values());
	}

	/** @return máximo de equipos por grupo */
	public int getMaximoEnGrupo() {
		return maximoEnGrupo;
	}

	/**
	 * Devuelve los primeros {@code porGrupo} equipos de cada grupo, según el orden en que
	 * fueron agregados al grupo (no según la tabla de posiciones).
	 *
	 * @param porGrupo cuántos equipos tomar de cada grupo
	 * @return arreglo con los ids clasificados
	 */
	public String[] getClasificados(int porGrupo) {
		// Lista donde se juntan los clasificados de todos los grupos.
		List<String> clasificados = new ArrayList<>();
		// Se recorre cada grupo.
		for (Grupo grupo : grupos.values()) {
			// Equipos del grupo.
			String[] equipos = grupo.getEquipos();
			// subList toma los primeros porGrupo (o menos si el grupo es pequeño, gracias a Math.min); addAll los agrega todos.
			clasificados.addAll(Arrays.asList(equipos).subList(0, Math.min(porGrupo, equipos.length)));
		}
		// Se convierte la lista a arreglo String[].
		return clasificados.toArray(new String[0]);
	}
}

// Paquete del modelo de competencias externas.
package competencia;

// Arrays: utilidades para arreglos (copyOf para agrandar).
import java.util.Arrays;

/**
 * Grupo de la fase de grupos (p. ej. "Grupo A"): un nombre y los ids de sus equipos.
 * <p>
 * Es una clase de datos sencilla del modelo; las validaciones (cupo, duplicados) las hace
 * {@link FaseGrupos}, que es quien la contiene (<b>composición</b>).
 */
public class Grupo {

	/** Nombre del grupo. */
	private String nombre;
	/** Ids de los equipos del grupo, en orden de llegada. */
	private String[] equipos;

	/**
	 * Crea un grupo sin equipos.
	 *
	 * @param nombre nombre del grupo
	 */
	public Grupo(String nombre) {
		this.nombre = nombre;
		// Arreglo vacío.
		this.equipos = new String[0];
	}

	/** @return nombre del grupo */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Agrega un equipo al final del grupo (sin validar).
	 *
	 * @param equipoId id del equipo
	 */
	public void agregarEquipo(String equipoId) {
		// Se copia el arreglo a uno de tamaño + 1 y se coloca el nuevo id en la última posición.
		equipos = Arrays.copyOf(equipos, equipos.length + 1);
		equipos[equipos.length - 1] = equipoId;
	}

	/** @return ids de los equipos del grupo */
	public String[] getEquipos() {
		return equipos;
	}
}

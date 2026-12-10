// Paquete del modelo de competencias externas.
package competencia;

// Arrays: utilidades para arreglos (copyOf, asList, stream).
import java.util.Arrays;

/**
 * Fase de eliminación directa de una competencia ASCUN: quien pierde un partido sale.
 * <p>
 * Responsabilidad: llevar dos listas de ids de equipos, los que siguen en carrera
 * ("restantes") y los que ya cayeron ("eliminados").
 * <p>
 * Concepto de POO: es una parte de {@link CompetenciaASCUN} (<b>composición</b>): nace y
 * vive dentro de ella. También la leen la persistencia y la pantalla de partidos.
 */
public class FaseEliminacionDirecta {

	/** Ids de los equipos ya eliminados, en orden de eliminación. */
	private String[] equiposEliminados;
	/** Ids de los equipos que siguen compitiendo. */
	private String[] equiposRestantes;

	/**
	 * Crea la fase vacía.
	 */
	public FaseEliminacionDirecta() {
		// Arreglos vacíos de longitud 0.
		equiposEliminados = new String[0];
		equiposRestantes = new String[0];
	}

	/**
	 * Agrega equipos clasificados a la fase, sin repetir.
	 *
	 * @param equiposIds ids de los equipos clasificados
	 */
	public void agregarEquipos(String[] equiposIds) {
		// Se procesa cada id recibido.
		for (String id : equiposIds) {
			// Solo se agrega si todavía no está entre los restantes.
			if (!Arrays.asList(equiposRestantes).contains(id)) {
				// Se crea un arreglo una posición más grande y se pone el id al final.
				equiposRestantes = Arrays.copyOf(equiposRestantes, equiposRestantes.length + 1);
				equiposRestantes[equiposRestantes.length - 1] = id;
			}
		}
	}

	/**
	 * Pasa un equipo de "restantes" a "eliminados". Si no estaba entre los restantes no hace nada.
	 *
	 * @param idEquipo id del equipo eliminado
	 */
	public void eliminarEquipo(String idEquipo) {
		// Si el equipo no sigue en carrera, se sale sin cambios.
		if (!Arrays.asList(equiposRestantes).contains(idEquipo)) {
			return;
		}
		// Arrays.stream convierte el arreglo en un flujo (stream); filter deja pasar solo los ids distintos al eliminado;
		// toArray(String[]::new) vuelve a construir un String[] con el resultado.
		equiposRestantes = Arrays.stream(equiposRestantes).filter(id -> !id.equals(idEquipo)).toArray(String[]::new);
		// Se agranda el arreglo de eliminados y se añade el equipo al final.
		equiposEliminados = Arrays.copyOf(equiposEliminados, equiposEliminados.length + 1);
		equiposEliminados[equiposEliminados.length - 1] = idEquipo;
	}

	/** @return ids de los equipos que siguen compitiendo */
	public String[] getEquiposRestantes() {
		return equiposRestantes;
	}

	/** @return ids de los equipos eliminados */
	public String[] getEquiposEliminados() {
		return equiposEliminados;
	}
}

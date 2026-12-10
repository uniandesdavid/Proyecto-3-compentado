// Paquete del modelo de instalaciones deportivas del club.
package instalaciones;

// LocalDate: fecha sin hora.
import java.time.LocalDate;
// ArrayList: lista dinámica.
import java.util.ArrayList;
// HashMap: mapa clave -> valor sin orden.
import java.util.HashMap;
// LinkedHashMap: mapa que conserva el orden de inserción.
import java.util.LinkedHashMap;
// List: interfaz general de listas.
import java.util.List;

// Excepciones propias del proyecto.
import excepciones.ElementoNoEncontradoException;
import excepciones.ValorInvalidoException;

/**
 * Central (registro) de las instalaciones del club.
 * <p>
 * Responsabilidad (modelo): crear, buscar y eliminar instalaciones, cambiar su horario,
 * mostrar disponibilidad e inventario y controlar cuántas instalaciones de un mismo tipo
 * pueden estar reservadas a la vez ({@code maximoSimultaneas}).
 * <p>
 * Regla de dominio: si para un tipo se fijó un máximo de reservas simultáneas, no se puede
 * reservar una más de ese tipo en una hora en la que ya hay ese número ocupadas.
 * <p>
 * Conceptos de POO: <b>composición</b> (contiene las {@link Instalacion}),
 * <b>sobrecarga</b> de {@code agregarInstalacion} y <b>encapsulamiento</b>. La usan
 * CentralClubSeneca, ControladorAdministrador, ControladorSocio y PersistenciaInstalaciones.
 */
public class CentralInstalaciones {

	/** Máximo de instalaciones de cada tipo que pueden estar reservadas a la vez: tipo -> máximo. */
	private HashMap<String, Integer> maximoSimultaneas;
	/** Instalaciones por id ("INS-n"), en orden de creación. */
	private LinkedHashMap<String, Instalacion> instalaciones;
	/** Contador para generar ids. */
	private int contador;

	/**
	 * Crea una central vacía.
	 */
	public CentralInstalaciones() {
		maximoSimultaneas = new HashMap<>();
		instalaciones = new LinkedHashMap<>();
	}

	/**
	 * Crea y registra una instalación con id automático.
	 *
	 * @param tipo    tipo (se guarda en minúsculas)
	 * @param admite  máximo de jugadores (mayor que 0)
	 * @param techada si es techada
	 * @throws ValorInvalidoException si {@code admite} es 0 o negativo
	 */
	public void agregarInstalacion(String tipo, int admite, Boolean techada) throws ValorInvalidoException {
		// Una instalación debe admitir al menos a un jugador.
		if (admite <= 0) {
			throw new ValorInvalidoException("La instalación debe admitir al menos un jugador");
		}
		// Id nuevo y registro de la instalación con el tipo normalizado a minúsculas.
		String id = generarId();
		instalaciones.put(id, new Instalacion(id, tipo.toLowerCase(), admite, techada));
	}

	/**
	 * Registra una instalación ya construida (sobrecarga usada por la persistencia).
	 *
	 * @param instalacion instalación
	 */
	public void agregarInstalacion(Instalacion instalacion) {
		instalaciones.put(instalacion.getInstalacionId(), instalacion);
	}

	/**
	 * Fija el máximo de reservas simultáneas para un tipo.
	 *
	 * @param tipo    tipo de instalación
	 * @param maximo  máximo simultáneo
	 */
	public void setMaximoSimultaneas(String tipo, int maximo) {
		// El int se guarda como Integer automáticamente (autoboxing).
		maximoSimultaneas.put(tipo.toLowerCase(), maximo);
	}

	/** @return el mapa tipo -> máximo simultáneo (el original) */
	public HashMap<String, Integer> getMaximoSimultaneas() {
		return maximoSimultaneas;
	}

	/**
	 * Indica si todavía se puede reservar una instalación de ese tipo en esas horas sin
	 * superar el máximo simultáneo.
	 *
	 * @param tipo  tipo de instalación
	 * @param fecha día
	 * @param horas horas pedidas
	 * @return {@code true} si no hay máximo o si las ocupadas son menos que el máximo
	 */
	public Boolean hayCupoSimultaneo(String tipo, LocalDate fecha, int[] horas) {
		// Se usa Integer (no int) porque get devuelve null cuando no hay máximo configurado.
		Integer maximo = maximoSimultaneas.get(tipo.toLowerCase());
		// Sin límite configurado, siempre hay cupo.
		if (maximo == null) {
			return true;
		}
		// Se cuentan las instalaciones de ese tipo que ya tienen alguna de esas horas reservadas.
		int ocupadas = 0;
		for (Instalacion instalacion : getInstalacionesPorTipo(tipo)) {
			if (instalacion.estaReservada(fecha, horas)) {
				ocupadas++;
			}
		}
		// Hay cupo si aún no se llega al máximo.
		return ocupadas < maximo;
	}

	/**
	 * Elimina una instalación.
	 *
	 * @param idInstalacion id
	 * @throws ElementoNoEncontradoException si no existe
	 */
	public void eliminarInstalacion(String idInstalacion) throws ElementoNoEncontradoException {
		// Map.remove devuelve el valor eliminado, o null si la clave no existía: así se borra y se comprueba a la vez.
		if (instalaciones.remove(idInstalacion) == null) {
			throw new ElementoNoEncontradoException("No existe la instalación " + idInstalacion);
		}
	}

	/**
	 * @param idInstalacion id
	 * @return la instalación, o {@code null} si no existe
	 */
	public Instalacion getInstalacion(String idInstalacion) {
		return instalaciones.get(idInstalacion);
	}

	/**
	 * @param tipo tipo buscado (sin importar mayúsculas)
	 * @return instalaciones de ese tipo
	 */
	public List<Instalacion> getInstalacionesPorTipo(String tipo) {
		// Lista resultado.
		List<Instalacion> lista = new ArrayList<>();
		// Filtro manual por tipo.
		for (Instalacion instalacion : instalaciones.values()) {
			if (instalacion.getTipo().equalsIgnoreCase(tipo)) {
				lista.add(instalacion);
			}
		}
		return lista;
	}

	/** @return copia en lista de todas las instalaciones */
	public List<Instalacion> getInstalaciones() {
		return new ArrayList<>(instalaciones.values());
	}

	/**
	 * Cambia las horas de apertura de una instalación en un día.
	 *
	 * @param idInstalacion id
	 * @param fecha         día
	 * @param horario       24 valores, {@code true} = abierta
	 * @throws ElementoNoEncontradoException si la instalación no existe
	 */
	public void cambiarHorario(String idInstalacion, LocalDate fecha, Boolean[] horario) throws ElementoNoEncontradoException {
		// Se busca la instalación.
		Instalacion instalacion = getInstalacion(idInstalacion);
		if (instalacion == null) {
			throw new ElementoNoEncontradoException("No existe la instalación " + idInstalacion);
		}
		// La instalación recalcula su disponibilidad respetando las reservas.
		instalacion.setHorario(fecha, horario);
	}

	/**
	 * Arma un texto con las horas libres de cada instalación de un tipo en un día.
	 *
	 * @param tipo  tipo de instalación
	 * @param fecha día
	 * @return texto de varias líneas
	 */
	public String consultarDisponibilidad(String tipo, LocalDate fecha) {
		// StringBuilder con un encabezado; "\n" es un salto de línea.
		StringBuilder texto = new StringBuilder("== Disponibilidad " + tipo + " el " + fecha + " ==\n");
		for (Instalacion instalacion : getInstalacionesPorTipo(tipo)) {
			// Se llama a estaDisponible con un arreglo de horas vacío (new int[0]); su resultado no se usa.
			instalacion.estaDisponible(fecha, new int[0]);
			// Se encadenan varios append para escribir id, capacidad, si es techada y las horas libres del día.
			texto.append(instalacion.getInstalacionId()).append(" (admite ").append(instalacion.getAdmite())
					.append(instalacion.getTechada() ? ", techada" : "").append("): horas libres ")
					.append(Instalacion.horasComoTexto(instalacion.getDisponibilidad().get(fecha))).append("\n");
		}
		return texto.toString();
	}

	/**
	 * @return texto con una línea por instalación (usa su toString)
	 */
	public String consultarInventario() {
		// Encabezado.
		StringBuilder texto = new StringBuilder("== Instalaciones ==\n");
		// append(instalacion) llama implícitamente a instalacion.toString().
		for (Instalacion instalacion : instalaciones.values()) {
			texto.append(instalacion).append("\n");
		}
		return texto.toString();
	}

	/**
	 * Genera un id "INS-n" libre.
	 *
	 * @return id no usado
	 */
	private String generarId() {
		String id;
		// Se prueban ids consecutivos hasta encontrar uno libre.
		do {
			id = "INS-" + (++contador);
		} while (instalaciones.containsKey(id));
		return id;
	}
}

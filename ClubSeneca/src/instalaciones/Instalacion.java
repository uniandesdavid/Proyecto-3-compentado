// Paquete del modelo de instalaciones deportivas del club.
package instalaciones;

// LocalDate: fecha sin hora; se usa como clave de los mapas de horario y disponibilidad.
import java.time.LocalDate;
// Arrays: utilidades para arreglos (copyOf para copiar).
import java.util.Arrays;
// HashMap: mapa clave -> valor.
import java.util.HashMap;

// Excepción propia que se lanza al reservar horas no disponibles.
import excepciones.InstalacionNoDisponibleException;

/**
 * Instalación deportiva del club (cancha de fútbol, cancha de tenis, mesa de ping-pong,
 * cancha de pádel...).
 * <p>
 * Responsabilidad (modelo): conocer su tipo, cuántos jugadores admite, si es techada y,
 * para cada día, qué horas está <b>abierta</b> ({@code horario}) y qué horas siguen
 * <b>libres</b> ({@code disponibilidad}). Cada día se representa con un arreglo de 24
 * {@code Boolean}, uno por hora (posición 0 = 00:00, 23 = 23:00).
 * <p>
 * Reglas de dominio:
 * <ul>
 * <li>Si un día no tiene horario configurado, abre de 6:00 a 22:00 ({@code APERTURA} a {@code CIERRE}).</li>
 * <li>Una hora está reservada si la instalación está abierta pero la hora ya no está libre.</li>
 * <li>Tenis y mesa admiten 2 jugadores (sencillos) o 4 (dobles); pádel solo 4 (dobles);
 * el resto, de 1 hasta {@code admite}.</li>
 * </ul>
 * <p>
 * Conceptos de POO: <b>encapsulamiento</b>, <b>sobrecarga de constructores</b> (uno
 * delega en el otro con {@code this(...)}) y constantes de clase ({@code static final}).
 * La administra {@link CentralInstalaciones}; la usan las reservas, los controladores,
 * la persistencia y la pantalla de instalaciones.
 */
public class Instalacion {

	/** Hora de apertura por defecto (6:00). */
	private static final int APERTURA = 6;
	/** Hora de cierre por defecto (22:00; la última hora utilizable es la de las 21). */
	private static final int CIERRE = 22;

	/** Id de la instalación ("INS-n"). */
	private String instalacionId;
	/** Tipo en minúsculas (p. ej. "futbol", "tenis", "mesa", "padel"). */
	private String tipo;
	/** Número máximo de jugadores que admite. */
	private int admite;
	/** Si la instalación es techada (cubierta). */
	private Boolean techada;
	/** Por día: arreglo de 24 horas, {@code true} si la instalación está abierta a esa hora. */
	private HashMap<LocalDate, Boolean[]> horario;
	/** Por día: arreglo de 24 horas, {@code true} si la hora está libre (abierta y sin reservar). */
	private HashMap<LocalDate, Boolean[]> disponibilidad;

	/**
	 * Crea una instalación sin horarios configurados.
	 *
	 * @param instalacionId id
	 * @param tipo          tipo
	 * @param admite        máximo de jugadores
	 * @param techada       si es techada
	 */
	public Instalacion(String instalacionId, String tipo, int admite, Boolean techada) {
		// this(...) llama al otro constructor de esta misma clase, pasándole mapas vacíos.
		this(instalacionId, tipo, admite, techada, new HashMap<>(), new HashMap<>());
	}

	/**
	 * Crea una instalación con horarios y disponibilidad ya conocidos (lo usa la persistencia).
	 *
	 * @param instalacionId  id
	 * @param tipo           tipo
	 * @param admite         máximo de jugadores
	 * @param techada        si es techada
	 * @param horario        horas abiertas por día
	 * @param disponibilidad horas libres por día
	 */
	public Instalacion(String instalacionId, String tipo, int admite, Boolean techada, HashMap<LocalDate, Boolean[]> horario,
			HashMap<LocalDate, Boolean[]> disponibilidad) {
		this.instalacionId = instalacionId;
		this.tipo = tipo;
		this.admite = admite;
		this.techada = techada;
		this.horario = horario;
		this.disponibilidad = disponibilidad;
	}

	/** @return id de la instalación */
	public String getInstalacionId() {
		return instalacionId;
	}

	/** @return tipo de instalación */
	public String getTipo() {
		return tipo;
	}

	/** @return máximo de jugadores */
	public int getAdmite() {
		return admite;
	}

	/** @return si es techada */
	public Boolean getTechada() {
		return techada;
	}

	/** @return mapa de horas abiertas por día (el original) */
	public HashMap<LocalDate, Boolean[]> getHorario() {
		return horario;
	}

	/**
	 * Cambia las horas en que la instalación abre un día, conservando las reservas que ya
	 * existían (las horas reservadas siguen ocupadas si siguen abiertas).
	 *
	 * @param fecha        día
	 * @param nuevoHorario 24 valores, {@code true} = abierta a esa hora
	 */
	public void setHorario(LocalDate fecha, Boolean[] nuevoHorario) {
		// Horario actual del día (si no existía se crea el de por defecto).
		Boolean[] anterior = horarioDe(fecha);
		// Horas libres actuales; ya existen porque horarioDe las creó junto con el horario.
		Boolean[] libres = disponibilidad.get(fecha);
		// Arreglo nuevo de 24 posiciones (empieza lleno de null).
		Boolean[] nuevaDisponibilidad = new Boolean[24];
		// Se recalcula hora por hora.
		for (int h = 0; h < 24; h++) {
			// Una hora estaba reservada si estaba abierta pero ya no estaba libre (Boolean se desenvuelve a boolean).
			boolean reservada = anterior[h] && !libres[h];
			// Queda libre si el nuevo horario la abre y no estaba reservada.
			nuevaDisponibilidad[h] = nuevoHorario[h] && !reservada;
		}
		// Se guarda una copia del horario recibido (Arrays.copyOf) para que cambios externos al arreglo no afecten aquí.
		horario.put(fecha, Arrays.copyOf(nuevoHorario, 24));
		// Y la disponibilidad recalculada.
		disponibilidad.put(fecha, nuevaDisponibilidad);
	}

	/** @return mapa de horas libres por día (el original) */
	public HashMap<LocalDate, Boolean[]> getDisponibilidad() {
		return disponibilidad;
	}

	/**
	 * Indica si todas las horas pedidas están libres ese día.
	 *
	 * @param fecha día
	 * @param horas horas pedidas (0-23)
	 * @return {@code false} si la fecha o las horas son nulas o vacías, o si alguna hora está
	 *         fuera de rango u ocupada; {@code true} en otro caso
	 */
	public Boolean estaDisponible(LocalDate fecha, int[] horas) {
		// Sin fecha o sin horas no hay nada que reservar.
		if (fecha == null || horas == null || horas.length == 0) {
			return false;
		}
		// Horas libres del día (se crean las de por defecto si no existían).
		Boolean[] libres = disponibilidadDe(fecha);
		// Basta una hora inválida u ocupada para responder false.
		for (int hora : horas) {
			if (hora < 0 || hora > 23 || !libres[hora]) {
				return false;
			}
		}
		// Todas las horas están libres.
		return true;
	}

	/**
	 * Indica si alguna de las horas está ocupada por una reserva.
	 *
	 * @param fecha día
	 * @param horas horas a revisar
	 * @return {@code true} si al menos una hora está abierta y no libre
	 */
	public Boolean estaReservada(LocalDate fecha, int[] horas) {
		// Horas abiertas y horas libres del día.
		Boolean[] abierta = horarioDe(fecha);
		Boolean[] libres = disponibilidadDe(fecha);
		// Se busca una hora válida que esté abierta pero no libre (es decir, reservada).
		for (int hora : horas) {
			if (hora >= 0 && hora <= 23 && abierta[hora] && !libres[hora]) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Indica si la instalación admite esa cantidad de jugadores en la modalidad indicada.
	 *
	 * @param cantidad  número de jugadores
	 * @param modalidad "sencillos", "dobles" u otra/nula
	 * @return {@code true} si la cantidad es válida para el tipo de instalación
	 */
	public Boolean admiteJugadores(int cantidad, String modalidad) {
		// Ternario: si la modalidad es null se usa texto vacío, si no, se pasa a minúsculas.
		String modo = modalidad == null ? "" : modalidad.toLowerCase();
		// switch clásico (con ":"): los casos sin break "caen" al siguiente; aquí cada rama termina con return.
		switch (tipo.toLowerCase()) {
		// "tenis" no tiene código propio: cae en el caso "mesa" y comparten las mismas reglas.
		case "tenis":
		case "mesa":
			// Sencillos: un jugador por lado.
			if (modo.equals("sencillos")) {
				return cantidad == 2;
			}
			// Dobles: dos jugadores por lado.
			if (modo.equals("dobles")) {
				return cantidad == 4;
			}
			// Sin modalidad indicada se acepta cualquiera de las dos.
			return cantidad == 2 || cantidad == 4;
		case "padel":
			// El pádel solo se juega en dobles.
			return cantidad == 4;
		default:
			// Otros deportes: entre 1 y el máximo admitido.
			return cantidad > 0 && cantidad <= admite;
		}
	}

	/**
	 * Marca como ocupadas las horas reservadas.
	 *
	 * @param fecha día
	 * @param horas horas reservadas
	 * @throws InstalacionNoDisponibleException si alguna hora no está libre o es inválida
	 */
	public void agregarReserva(LocalDate fecha, int[] horas) throws InstalacionNoDisponibleException {
		// Se valida primero que todas las horas estén libres.
		if (!estaDisponible(fecha, horas)) {
			throw new InstalacionNoDisponibleException("La instalación " + instalacionId + " no está disponible en esas horas");
		}
		// El arreglo devuelto es el mismo que está en el mapa, así que modificarlo modifica la disponibilidad.
		Boolean[] libres = disponibilidadDe(fecha);
		// Cada hora reservada deja de estar libre.
		for (int hora : horas) {
			libres[hora] = false;
		}
	}

	/**
	 * Libera horas de una reserva cancelada: vuelven a estar libres si la instalación sigue
	 * abierta a esa hora.
	 *
	 * @param fecha día
	 * @param horas horas a liberar
	 */
	public void liberarHoras(LocalDate fecha, int[] horas) {
		// Horario y disponibilidad del día.
		Boolean[] abierta = horarioDe(fecha);
		Boolean[] libres = disponibilidadDe(fecha);
		// Libre = abierta (si ya no abre a esa hora, no se marca libre).
		for (int hora : horas) {
			libres[hora] = abierta[hora];
		}
	}

	/**
	 * Devuelve el horario del día, creando el horario por defecto (6 a 22) si no existía.
	 *
	 * @param fecha día
	 * @return arreglo de 24 horas abiertas
	 */
	private Boolean[] horarioDe(LocalDate fecha) {
		// Solo se crea si el mapa todavía no tiene ese día.
		if (!horario.containsKey(fecha)) {
			// Arreglo de 24 horas.
			Boolean[] base = new Boolean[24];
			// Abierta si la hora está entre APERTURA (incluida) y CIERRE (excluida).
			for (int h = 0; h < 24; h++) {
				base[h] = h >= APERTURA && h < CIERRE;
			}
			// Se guarda el horario y una copia independiente como disponibilidad (todo lo abierto empieza libre).
			horario.put(fecha, base);
			disponibilidad.put(fecha, Arrays.copyOf(base, 24));
		}
		// Horario del día.
		return horario.get(fecha);
	}

	/**
	 * Devuelve las horas libres del día, asegurando antes que el día esté inicializado.
	 *
	 * @param fecha día
	 * @return arreglo de 24 horas libres
	 */
	private Boolean[] disponibilidadDe(LocalDate fecha) {
		// Se llama por su efecto: si el día no existía, crea horario y disponibilidad por defecto.
		horarioDe(fecha);
		return disponibilidad.get(fecha);
	}

	/**
	 * Convierte un arreglo de horas en texto, p. ej. "6,7,8" o "ninguna".
	 * Es {@code static}: no depende de ninguna instalación concreta.
	 *
	 * @param horas arreglo de 24 valores
	 * @return lista de horas en {@code true} separadas por comas, o "ninguna"
	 */
	public static String horasComoTexto(Boolean[] horas) {
		// Acumulador del texto.
		StringBuilder texto = new StringBuilder();
		// Se recorre cada hora.
		for (int h = 0; h < horas.length; h++) {
			if (horas[h]) {
				// Se pone una coma antes de cada hora excepto la primera; luego se añade el número.
				texto.append(texto.length() == 0 ? "" : ",").append(h);
			}
		}
		// Si no se añadió nada, no hay horas.
		return texto.length() == 0 ? "ninguna" : texto.toString();
	}

	/**
	 * Descripción completa: tipo, capacidad, modalidades, si es techada y horarios por día.
	 *
	 * @return texto descriptivo
	 */
	@Override
	public String toString() {
		// Dentro del texto se usa una switch expression entre paréntesis para describir las modalidades según el tipo,
		// y un ternario para escribir "sí" o "no" según techada.
		StringBuilder texto = new StringBuilder(instalacionId + " | tipo: " + tipo + " | admite: " + admite + " | modalidades: "
				+ (switch (tipo.toLowerCase()) {
				case "tenis", "mesa" -> "sencillos 2, dobles 4";
				case "padel" -> "dobles 4";
				default -> "hasta " + admite;
				}) + " | techada: "
				+ (techada ? "sí" : "no") + " | horario:");
		// Si no hay ningún día configurado se informa el horario por defecto.
		if (horario.isEmpty()) {
			texto.append(" " + APERTURA + ":00-" + CIERRE + ":00 (por defecto)");
		}
		// keySet().stream() recorre las fechas; sorted() las ordena cronológicamente (LocalDate es Comparable);
		// forEach ejecuta la lambda para cada fecha, añadiendo "[fecha: horas]".
		horario.keySet().stream().sorted().forEach(fecha -> texto.append(" [").append(fecha).append(": ")
				.append(horasComoTexto(horario.get(fecha))).append("]"));
		return texto.toString();
	}
}

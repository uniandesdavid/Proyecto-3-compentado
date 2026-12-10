// Paquete del modelo de usuarios.
package usuarios;
// LocalDate representa una fecha del calendario (año-mes-día) sin hora; sirve de clave para los turnos por día.
import java.time.LocalDate;
// Arrays ofrece utilidades estáticas para arreglos: fill, copyOf, asList...
import java.util.Arrays;
// HashMap es un diccionario clave -> valor con búsqueda muy rápida (no conserva el orden de inserción).
import java.util.HashMap;

/**
 * Empleado del club: clase base de {@link Entrenador} y {@link Fisioterapeuta} (capa de modelo).
 * <p>
 * Añade a {@link Usuario} todo lo laboral:
 * <ul>
 * <li>un <b>turno</b> de 24 horas: un arreglo de 24 {@code Boolean} donde la posición
 * {@code i} vale {@code true} si el empleado trabaja de la hora {@code i} a la {@code i+1};</li>
 * <li>turnos <b>por fecha</b> concretos que sustituyen al turno general ese día
 * (se crean al aprobar una {@link SolicitudCambioTurno});</li>
 * <li>un <b>código de descuento</b> para la tienda que puede compartir con socios;</li>
 * <li><b>puntos de fidelidad</b> acumulados con sus compras.</li>
 * </ul>
 * Conceptos de POO: <b>hereda</b> de {@link Usuario} ({@code extends}) y es a su vez
 * <b>abstracta</b>: no implementa {@link Usuario#getTipo()}, así que esa obligación pasa
 * a sus subclases concretas. Practica la <b>copia defensiva</b>: los getters devuelven
 * copias de los arreglos para que nadie de fuera pueda cambiar el turno sin pasar por
 * {@link #setTurno(LocalDate, Boolean[])}, que valida los datos.
 * <p>
 * La usan {@link CentralUsuarios}, {@link CentralCambioTurno} (para contar quién trabaja
 * a cada hora), los controladores de empleado y la persistencia.
 */
public abstract class Empleado extends Usuario {

	/** Código de descuento de la tienda propio de este empleado, que puede dar a los socios. */
	protected String codigoDescuentoTienda;
	/** Turno general: 24 posiciones, una por hora del día; true = trabaja esa hora. */
	protected Boolean[] turno;
	/** Turnos especiales para fechas concretas; si hay uno para un día, sustituye al turno general. */
	private HashMap<LocalDate, Boolean[]> turnosPorFecha;
	/** Puntos de fidelidad acumulados por las compras del empleado. */
	protected float puntosFidelidad;
	/** Usernames de los socios con los que el empleado ya compartió su código de descuento. */
	protected String[] sociosConCodigo;

	/**
	 * Crea un empleado sin horas de trabajo, sin puntos y sin socios con su código.
	 * Al ser la clase abstracta, este constructor solo se ejecuta mediante
	 * {@code super(...)} desde Entrenador o Fisioterapeuta.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param codigoDescuentoTienda código de descuento que tendrá el empleado
	 */
	public Empleado(String username, String password, String codigoDescuentoTienda) {
		// super(...) llama al constructor de la clase padre Usuario, que guarda username y password
		// y crea la lista de bebidas. Debe ser siempre la primera línea del constructor.
		super(username, password);
		this.codigoDescuentoTienda = codigoDescuentoTienda;
		// Un arreglo de objetos Boolean empieza lleno de null (no de false), por eso se rellena.
		this.turno = new Boolean[24];
		// Arrays.fill pone el mismo valor (false) en todas las posiciones: al principio no trabaja ninguna hora.
		Arrays.fill(turno, false);
		// Mapa vacío: todavía no hay turnos especiales para ninguna fecha.
		this.turnosPorFecha = new HashMap<>();
		this.puntosFidelidad = 0;
		// Arreglo de longitud 0: ningún socio tiene aún el código.
		this.sociosConCodigo = new String[0];
	}

	/**
	 * Devuelve los puntos de fidelidad acumulados.
	 *
	 * @return el saldo de puntos
	 */
	public float getPuntosFidelidad() {
		return puntosFidelidad;
	}

	/**
	 * Cambia el saldo de puntos. No valida nada: la lógica de sumar/restar y de
	 * comprobar que alcanza está en {@link CentralUsuarios}.
	 *
	 * @param puntos nuevo saldo de puntos
	 */
	public void setPuntosFidelidad(float puntos) {
		this.puntosFidelidad = puntos;
	}

	/**
	 * Devuelve una copia del turno general de 24 horas.
	 *
	 * @return un arreglo nuevo de 24 posiciones con el turno general
	 */
	public Boolean[] getTurno() {
		// Arrays.copyOf crea un arreglo NUEVO con los primeros 24 elementos: copia defensiva,
		// así quien lo reciba puede modificarlo sin alterar el turno real del empleado.
		return Arrays.copyOf(turno, 24);
	}

	/**
	 * Devuelve el turno que el empleado tiene en una fecha concreta. Es una
	 * <b>sobrecarga</b> de {@link #getTurno()}: mismo nombre, distintos parámetros.
	 *
	 * @param fecha día consultado; si es {@code null} se devuelve el turno general
	 * @return copia del turno especial de esa fecha o, si no lo hay, copia del turno general
	 */
	public Boolean[] getTurno(LocalDate fecha) {

		// Sin fecha no se puede buscar un turno especial: se usa el general.
		if (fecha == null) {
			return getTurno();
		}

		// HashMap.get devuelve el valor asociado a la clave, o null si esa fecha no tiene turno especial.
		Boolean[] horas = turnosPorFecha.get(fecha);

		// No hay turno especial ese día: vale el turno general.
		if (horas == null) {
			return getTurno();
		}

		// Hay turno especial: se devuelve una copia para proteger el original.
		return Arrays.copyOf(horas, 24);
	}

	/**
	 * Asigna un turno, ya sea el general o el de una fecha concreta, tras validarlo.
	 *
	 * @param fecha día al que se aplica el turno; si es {@code null} se cambia el turno general
	 * @param nuevoTurno arreglo de 24 valores no nulos (true = trabaja esa hora)
	 * @throws IllegalArgumentException si el arreglo es null, no tiene 24 posiciones o
	 *         contiene algún null (excepción no comprobada: indica un error de programación
	 *         o de datos, por eso no se declara con throws)
	 */
	public void setTurno(LocalDate fecha, Boolean[] nuevoTurno) {

		// Validación 1: debe existir y tener exactamente una posición por hora del día.
		// El || evalúa en cortocircuito: si nuevoTurno es null no llega a leer .length.
		if (nuevoTurno == null || nuevoTurno.length != 24) {
			throw new IllegalArgumentException(
					"Un turno debe tener 24 posiciones");
		}

		// Validación 2: ninguna hora puede quedar sin valor (null).
		for (Boolean hora : nuevoTurno) {
			if (hora == null) {
				throw new IllegalArgumentException(
						"Las horas no pueden ser nulas");
			}
		}

		// Se guarda una copia (no el arreglo recibido) para que quien llamó no pueda cambiarlo después.
		if (fecha == null) {
			this.turno = Arrays.copyOf(nuevoTurno, 24);
		} else {
			// HashMap.put asocia la copia a esa fecha; si ya había un turno para ese día, lo reemplaza.
			turnosPorFecha.put(
					fecha, Arrays.copyOf(nuevoTurno, 24));
		}
	}

	/**
	 * Elimina el turno especial de una fecha, de modo que ese día vuelve a regir el
	 * turno general. Lo usa {@link CentralUsuarios} para deshacer una prueba de cobertura.
	 *
	 * @param fecha día cuyo turno especial se borra
	 */
	public void quitarTurnoDeFecha(LocalDate fecha) {
		// HashMap.remove borra la entrada con esa clave (si no existe, no hace nada).
		turnosPorFecha.remove(fecha);
	}

	/**
	 * Devuelve una copia profunda de todos los turnos especiales por fecha.
	 *
	 * @return un mapa nuevo con copias de cada arreglo de turno
	 */
	public HashMap<LocalDate, Boolean[]> getTurnosPorFecha() {

		// Mapa nuevo: copiar solo el mapa no bastaría, porque los arreglos seguirían siendo compartidos.
		HashMap<LocalDate, Boolean[]> copia = new HashMap<>();

		// keySet devuelve el conjunto de claves (fechas) del mapa para recorrerlas.
		for (LocalDate fecha : turnosPorFecha.keySet()) {
			// Para cada fecha se guarda también una copia del arreglo de horas ("copia profunda").
			copia.put(fecha,
					Arrays.copyOf(turnosPorFecha.get(fecha), 24));
		}

		return copia;
	}

	/**
	 * Devuelve el código de descuento de tienda del empleado.
	 *
	 * @return el código de descuento
	 */
	public String getCodigoDescuentoTienda() {
		return codigoDescuentoTienda;
	}

	/**
	 * Registra que el empleado compartió su código con un socio. Si ya estaba, no lo repite.
	 *
	 * @param socioUsername username del socio que recibe el código
	 */
	public void agregarSocioConCodigo(String socioUsername) {
		// Arrays.asList "envuelve" el arreglo como una List para poder usar contains (¿está ya?).
		if (Arrays.asList(sociosConCodigo).contains(socioUsername)) {
			return;
		}
		// Los arreglos tienen tamaño fijo: para "agrandarlo" se crea una copia con una posición más
		// (Arrays.copyOf rellena la nueva posición con null)...
		sociosConCodigo = Arrays.copyOf(sociosConCodigo, sociosConCodigo.length + 1);
		// ...y se escribe el socio en esa última posición.
		sociosConCodigo[sociosConCodigo.length - 1] = socioUsername;
	}

	/**
	 * Devuelve los usernames de los socios que tienen el código de este empleado.
	 * Devuelve el arreglo real (sin copia).
	 *
	 * @return arreglo de usernames de socios
	 */
	public String[] getSociosConCodigo() {
		return sociosConCodigo;
	}
}

// Paquete del modelo de usuarios.
package usuarios;

// Arrays: utilidades para arreglos (copyOf para agrandarlos, stream para filtrarlos).
import java.util.Arrays;

/**
 * Socio del club: el usuario principal, que reserva instalaciones, compra en la tienda
 * y juega partidos (capa de modelo).
 * <p>
 * Además de lo heredado de {@link Usuario} guarda su nombre real, su edad, el código de
 * descuento que algún empleado le compartió, sus puntos de fidelidad y la lista de
 * identificadores de {@code Jugador} con los que participa en partidos y torneos
 * (un mismo socio puede ser jugador de varias disciplinas: tenis, pádel...).
 * <p>
 * Concepto de POO: <b>herencia</b> ({@code extends Usuario}) y <b>sobrescritura</b>
 * del método abstracto {@link #getTipo()}. Es una clase concreta, así que sí se puede
 * instanciar con {@code new Socio(...)}.
 * <p>
 * La usan {@link CentralUsuarios} (puntos, códigos), {@code CentralJugadores}
 * (a través de {@link #getJugandoComo()}), los controladores de socio y administrador,
 * y la persistencia.
 */
public class Socio extends Usuario {

	/** Nombre real del socio. */
	private String nombre;
	/** Edad del socio, guardada como texto. */
	private String edad;
	/** Código de descuento que un empleado le compartió (null si no tiene ninguno). */
	private String codigoDescuentoDado;
	/** Puntos de fidelidad acumulados con sus compras. */
	private float puntosFidelidad;
	/** IDs de los jugadores (uno por disciplina) que representan a este socio. */
	private String[] jugandoComo;

	/**
	 * Crea un socio sin puntos, sin código de descuento y sin jugadores asociados.
	 *
	 * @param username nombre de usuario para iniciar sesión
	 * @param password contraseña
	 * @param nombre nombre real del socio
	 * @param edad edad del socio (como texto)
	 */
	public Socio(String username, String password, String nombre, String edad) {
		// Primero se inicializa la parte heredada (Usuario) con super(...).
		super(username, password);
		this.nombre = nombre;
		this.edad = edad;
		this.puntosFidelidad = 0;
		// Arreglo vacío: aún no juega como ningún jugador. codigoDescuentoDado queda en null por defecto.
		this.jugandoComo = new String[0];
	}

	/**
	 * Devuelve los puntos de fidelidad del socio.
	 *
	 * @return el saldo de puntos
	 */
	public float getPuntosFidelidad() {
		return puntosFidelidad;
	}

	/**
	 * Guarda el código de descuento recibido de un empleado
	 * (lo llama {@link CentralUsuarios#compartirCodigoDescuento(String, String)}).
	 *
	 * @param codigo código de descuento de la tienda
	 */
	public void setCodigoDescuento(String codigo) {
		this.codigoDescuentoDado = codigo;
	}

	/**
	 * Devuelve el código de descuento que le dieron al socio.
	 *
	 * @return el código, o {@code null} si no tiene
	 */
	public String getCodigoDescuentoDado() {
		return codigoDescuentoDado;
	}

	/**
	 * Cambia el saldo de puntos (la validación se hace en {@link CentralUsuarios}).
	 *
	 * @param puntos nuevo saldo
	 */
	public void setPuntosFidelidad(float puntos) {
		this.puntosFidelidad = puntos;
	}

	/**
	 * Devuelve el nombre real del socio.
	 *
	 * @return el nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Devuelve la edad del socio.
	 *
	 * @return la edad como texto
	 */
	public String getEdad() {
		return edad;
	}

	/**
	 * Devuelve los IDs de jugador asociados al socio (el arreglo real, sin copia).
	 *
	 * @return arreglo de IDs de jugador
	 */
	public String[] getJugandoComo() {
		return jugandoComo;
	}

	/**
	 * Asocia un nuevo ID de jugador al socio. Si ya lo tenía, no hace nada (evita duplicados).
	 *
	 * @param idJugador ID del jugador que representa a este socio
	 * @throws IllegalArgumentException si el ID es null o está en blanco
	 */
	public void agregarJugador(String idJugador) {

		// isBlank (Java 11+) devuelve true si el texto está vacío o solo tiene espacios.
		if (idJugador == null || idJugador.isBlank()) {
			throw new IllegalArgumentException(
					"El ID del jugador no es valido");
		}

		// Si el ID ya está en el arreglo se sale sin añadirlo otra vez.
		for (String id : jugandoComo) {
			if (idJugador.equals(id)) {
				return;
			}
		}

		// Arrays.copyOf devuelve un arreglo nuevo una posición más largo (la última vale null).
		jugandoComo = Arrays.copyOf(
				jugandoComo, jugandoComo.length + 1);

		// Se rellena la última posición con el nuevo ID.
		jugandoComo[jugandoComo.length - 1] = idJugador;
	}

	/**
	 * Quita un ID de jugador del socio (por ejemplo, cuando el administrador elimina al jugador).
	 *
	 * @param idJugador ID a quitar; si no estaba, el arreglo queda igual
	 */
	public void quitarJugador(String idJugador) {
		// Stream: Arrays.stream convierte el arreglo en un flujo de elementos; filter se queda solo
		// con los que cumplen la lambda (id distinto del que se quiere quitar); toArray(String[]::new)
		// junta el resultado en un arreglo de String nuevo (String[]::new es una referencia al
		// constructor de arreglos, equivale a "tamaño -> new String[tamaño]").
		jugandoComo = Arrays.stream(jugandoComo).filter(id -> !id.equals(idJugador)).toArray(String[]::new);
	}

	/**
	 * Implementación del método abstracto de {@link Usuario}. {@code @Override} pide al
	 * compilador comprobar que de verdad se está sobrescribiendo un método del padre.
	 *
	 * @return siempre {@code "Socio"}
	 */
	@Override
	public String getTipo() {
		return "Socio";
	}
}

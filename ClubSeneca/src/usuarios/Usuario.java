// Paquete "usuarios": agrupa todas las clases que representan a las personas que usan el sistema
// (socios, empleados, administradores, visitantes) y las "centrales" que las gestionan.
package usuarios;

// ArrayList es la implementación de List basada en un arreglo que crece solo cuando hace falta.
import java.util.ArrayList;
// List es la interfaz genérica de listas ordenadas; declarar atributos con la interfaz (y no con
// ArrayList) permite cambiar la implementación sin tocar el resto del código.
import java.util.List;

// Excepción propia del proyecto: se lanza cuando se busca algo que no existe.
import excepciones.ElementoNoEncontradoException;
// Bebida es una clase del paquete tiendas: el usuario guarda las bebidas que compró y aún no tomó.
import tiendas.Bebida;

/**
 * Raíz de la jerarquía de usuarios del Club Deportivo Séneca (capa de modelo).
 * <p>
 * Guarda lo que tienen en común todas las personas que pueden entrar al sistema:
 * un nombre de usuario, una contraseña y las bebidas compradas que todavía no
 * han consumido. También sabe comprobar si unas credenciales son las suyas
 * ({@link #verificarLogin(String, String)}).
 * <p>
 * Conceptos de POO que muestra:
 * <ul>
 * <li><b>Clase abstracta</b>: no se puede hacer {@code new Usuario(...)}; solo se
 * crean objetos de sus subclases concretas ({@link Socio}, {@link Administrador},
 * {@link EstudianteNoSocio}, {@link PersonaExterna}) o de las subclases de la otra
 * clase abstracta {@link Empleado} ({@link Entrenador}, {@link Fisioterapeuta}).</li>
 * <li><b>Método abstracto</b>: {@link #getTipo()} no tiene cuerpo aquí; cada
 * subclase está obligada a implementarlo (polimorfismo).</li>
 * <li><b>Encapsulamiento con herencia</b>: los atributos son {@code protected}, así
 * que las subclases (y las clases del mismo paquete) pueden verlos, pero no el resto.</li>
 * </ul>
 * La usan {@link CentralUsuarios} (registro y login), la interfaz gráfica (para saber
 * qué menú mostrar según {@link #getTipo()}), la persistencia (para guardar y cargar
 * usuarios) y las tiendas (que añaden bebidas a {@link #bebidasSinConsumir}).
 */
public abstract class Usuario {

	/** Nombre de usuario con el que la persona inicia sesión; es único en todo el club. */
	protected String username;
	/** Contraseña en texto plano con la que se valida el inicio de sesión. */
	protected String password;
	/** Bebidas que el usuario compró en la cafetería y que todavía no ha tomado. */
	protected List<Bebida> bebidasSinConsumir;

	/**
	 * Constructor común a todos los usuarios. Las subclases lo llaman con
	 * {@code super(username, password)} como primera instrucción de su propio constructor.
	 *
	 * @param username nombre de usuario con el que se iniciará sesión
	 * @param password contraseña del usuario
	 */
	public Usuario(String username, String password) {
		// "this." distingue el atributo del objeto del parámetro que se llama igual.
		this.username = username;
		this.password = password;
		// Se crea una lista vacía; el operador diamante <> deja que Java deduzca el tipo <Bebida>.
		this.bebidasSinConsumir = new ArrayList<>();
	}

	/**
	 * Comprueba si las credenciales recibidas coinciden con las de este usuario.
	 * Es el corazón del inicio de sesión: {@link CentralUsuarios#autenticar(String, String)}
	 * busca primero al usuario por su nombre y luego le pregunta a él mismo con este método.
	 *
	 * @param username nombre de usuario escrito en el formulario de login
	 * @param password contraseña escrita en el formulario de login
	 * @return {@code true} si el nombre y la contraseña coinciden exactamente (distingue
	 *         mayúsculas y minúsculas); {@code false} en otro caso
	 */
	public Boolean verificarLogin(String username, String password) {
		// String.equals compara el contenido de dos textos carácter a carácter (== compararía
		// solo si son el mismo objeto en memoria). && exige que ambas comparaciones sean ciertas.
		return this.username.equals(username) && this.password.equals(password);
	}

	/**
	 * Devuelve el nombre de usuario (getter).
	 *
	 * @return el nombre de usuario
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Devuelve la contraseña. La usa sobre todo la persistencia para guardarla en el JSON.
	 *
	 * @return la contraseña del usuario
	 */
	public String getPassword() {
		return password;
	}

	/**
	 * Devuelve el tipo de usuario como texto ("Socio", "Entrenador", "Administrador"...).
	 * <p>
	 * Es un <b>método abstracto</b>: no tiene cuerpo y cada subclase concreta escribe
	 * su propia versión con {@code @Override}. Gracias al polimorfismo, al llamar
	 * {@code usuario.getTipo()} sobre una variable de tipo {@code Usuario} se ejecuta
	 * la versión de la clase real del objeto. Se usa para decidir permisos y menús,
	 * y para escribir el tipo al guardar los datos.
	 *
	 * @return el nombre del tipo de usuario
	 */
	public abstract String getTipo();

	/**
	 * Añade una bebida comprada a la lista de bebidas pendientes de consumir.
	 *
	 * @param bebida bebida que el usuario acaba de comprar
	 */
	public void agregarBebidaSinConsumir(Bebida bebida) {
		// List.add añade el elemento al final de la lista.
		bebidasSinConsumir.add(bebida);
	}

	/**
	 * Marca como consumida (quita de la lista) la primera bebida cuyo nombre coincida.
	 *
	 * @param nombre nombre de la bebida a consumir; no distingue mayúsculas de minúsculas
	 * @throws ElementoNoEncontradoException si el usuario no tiene ninguna bebida pendiente
	 *         con ese nombre
	 */
	public void consumirBebida(String nombre) throws ElementoNoEncontradoException {
		// Bucle for-each: recorre cada bebida de la lista sin manejar índices.
		for (Bebida bebida : bebidasSinConsumir) {
			// equalsIgnoreCase compara dos textos ignorando mayúsculas/minúsculas ("Café" y "café").
			if (bebida.getNombre().equalsIgnoreCase(nombre)) {
				// List.remove(objeto) quita la primera aparición de ese objeto. Modificar una lista
				// mientras se recorre con for-each suele lanzar ConcurrentModificationException,
				// pero aquí no ocurre porque se sale del método justo después con return.
				bebidasSinConsumir.remove(bebida);
				return;
			}
		}
		// Si el bucle termina sin encontrarla, se avisa al que llamó lanzando la excepción propia.
		throw new ElementoNoEncontradoException("No tiene la bebida " + nombre + " sin consumir");
	}

	/**
	 * Indica si el usuario tiene al menos una bebida caliente sin consumir
	 * (ControladorSocio lo usa para impedir reservar ciertas instalaciones con una bebida
	 * caliente pendiente).
	 *
	 * @return {@code true} si alguna bebida pendiente es caliente; {@code false} si no
	 */
	public Boolean tieneBebidaCaliente() {
		for (Bebida bebida : bebidasSinConsumir) {
			// Se comprueba que la bebida no sea null antes de usarla. Boolean.TRUE.equals(x) es una
			// forma segura de preguntar "¿x es true?": si x es null devuelve false en lugar de lanzar
			// NullPointerException (lo que pasaría al desempaquetar un Boolean null en un if).
			if (bebida != null
        		&& Boolean.TRUE.equals(bebida.getEsCaliente())) {
				return true;
			}
		}
		// Ninguna bebida caliente encontrada.
		return false;
	}

	/**
	 * Devuelve la lista de bebidas pendientes. Ojo: es la lista real (no una copia),
	 * así que quien la reciba puede modificarla.
	 *
	 * @return la lista de bebidas sin consumir
	 */
	public List<Bebida> getBebidasSinConsumir() {
		return bebidasSinConsumir;
	}
}

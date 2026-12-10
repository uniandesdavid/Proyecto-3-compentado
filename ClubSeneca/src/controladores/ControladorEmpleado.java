// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// LocalDate (java.time) representa una fecha sin hora, por ejemplo 2026-03-15.
import java.time.LocalDate;

// Excepciones propias que este controlador lanza o deja pasar.
import excepciones.ElementoNoEncontradoException;
import excepciones.ValorInvalidoException;
// Clases del modelo de las tiendas: la superclase Articulo y sus subclases.
import tiendas.Articulo;
import tiendas.ArticuloCafeteria;
import tiendas.ArticuloTienda;
import tiendas.Snack;
// Clase del modelo que representa a un usuario del club.
import usuarios.Usuario;

/**
 * Controlador de los empleados del club (por ejemplo, fisioterapeutas): además de comprar y participar en
 * torneos, pueden compartir su código de descuento, pedir cambios de turno y sugerir artículos nuevos.
 * <p>
 * Papel en el diseño: controlador. {@link CentralClubSeneca} lo crea para cualquier tipo de usuario que no tenga
 * un controlador más específico (rama {@code default} de su switch).
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link ControladorUsuario} y a su vez es la <b>superclase</b> de
 * {@link ControladorEntrenador} (un entrenador es un empleado). Usa <b>pattern matching</b> con
 * {@code instanceof} para distinguir subclases de {@link Articulo}.
 */
public class ControladorEmpleado extends ControladorUsuario {

	/**
	 * Crea el controlador para un empleado.
	 *
	 * @param central fachada del club con las centrales del modelo
	 * @param usuario empleado que inició sesión
	 */
	public ControladorEmpleado(CentralClubSeneca central, Usuario usuario) {
		// Llama al constructor de ControladorUsuario, que a su vez sube hasta ControladorRol.
		super(central, usuario);
	}

	/**
	 * Le da a un socio el código de descuento de este empleado para usarlo en la tienda.
	 *
	 * @param usernameSocio login del socio que recibe el código
	 * @throws ElementoNoEncontradoException si el socio no existe
	 */
	public void compartirCodigoDescuento(String usernameSocio) throws ElementoNoEncontradoException {
		// La central de usuarios busca al socio y le asigna el código del empleado de la sesión.
		central.getUsuarios().compartirCodigoDescuento(usernameSocio, usuario.getUsername());
	}

	/**
	 * Registra una solicitud de cambio de turno para una fecha, que luego el administrador aprueba o rechaza.
	 *
	 * @param fecha      día al que se refiere el turno
	 * @param turnoNuevo arreglo de 24 posiciones (una por hora): {@code true} si el empleado trabajaría esa hora
	 * @throws ElementoNoEncontradoException si el empleado no existe en la central de usuarios
	 * @throws ValorInvalidoException        si alguna hora pedida está fuera del horario de atención del club
	 */
	public void solicitarCambioTurno(LocalDate fecha, Boolean[] turnoNuevo) throws ElementoNoEncontradoException, ValorInvalidoException {
		// Horario de atención del club: arreglo de 24 Boolean, true en las horas en que el club está abierto.
		Boolean[] atencion = central.getHorarioAtencion();
		// Recorre las horas; Math.min evita salirse de cualquiera de los dos arreglos y la condición turnoNuevo != null evita un NullPointerException.
		for (int h = 0; turnoNuevo != null && h < Math.min(turnoNuevo.length, atencion.length); h++) {
			// Boolean.TRUE.equals(x) es true solo si x es true; así un valor null cuenta como "no" sin fallar.
			if (Boolean.TRUE.equals(turnoNuevo[h]) && !Boolean.TRUE.equals(atencion[h])) {
				// Validación: no se puede pedir trabajar una hora en que el club está cerrado.
				throw new ValorInvalidoException("La hora " + h + " está fuera del horario de atención del club");
			}
		}
		// Si todo es válido, la central de usuarios crea la solicitud pendiente.
		central.getUsuarios().solicitarCambioTurno(usuario.getUsername(), fecha, turnoNuevo);
	}

	/**
	 * Sugiere un artículo nuevo para la tienda o la cafetería; queda pendiente hasta que el administrador lo resuelva.
	 *
	 * @param tienda   "Tienda" o "Cafetería" (se acepta cualquier texto que empiece por "cafeter")
	 * @param articulo artículo sugerido; debe ser de la subclase que corresponde a la tienda elegida
	 * @throws ValorInvalidoException si el artículo ya existe o ya fue sugerido, si es un snack sin alérgenos
	 *                                o si no corresponde a la tienda indicada
	 */
	public void sugerirArticulo(String tienda, Articulo articulo) throws ValorInvalidoException {
		// Nombre del artículo, que se usa para buscar repetidos.
		String nombre = articulo.getNombre();
		// Está repetido si ya existe en el inventario de la tienda o de la cafetería (getArticulo devuelve null si no está)...
		boolean repetido = central.getTienda().getArticulo(nombre) != null || central.getCafeteria().getArticulo(nombre) != null
				// ...o si ya hay una sugerencia con ese nombre: stream() recorre la lista y anyMatch devuelve true
				// en cuanto la lambda (a -> ...) se cumple para algún elemento; equalsIgnoreCase ignora mayúsculas.
				|| central.getTienda().getSugerencias().stream().anyMatch(a -> a.getNombre().equalsIgnoreCase(nombre))
				|| central.getCafeteria().getSugerencias().stream().anyMatch(a -> a.getNombre().equalsIgnoreCase(nombre));
		// Validación de duplicados.
		if (repetido) {
			throw new ValorInvalidoException("El artículo " + nombre + " ya está en el inventario o ya fue sugerido");
		}
		// Pattern matching: si articulo es un Snack, se crea la variable snack ya convertida a ese tipo.
		// Regla: un snack debe traer su lista de alérgenos (no null y con al menos un elemento).
		if (articulo instanceof Snack snack && (snack.getAlergenos() == null || snack.getAlergenos().length == 0)) {
			throw new ValorInvalidoException("El snack " + nombre + " debe tener sus alérgenos registrados");
		}
		// Anota en el artículo quién hizo la sugerencia.
		articulo.setSugeridoPor(usuario.getUsername());
		// Si se eligió la tienda y el artículo es de la tienda, se registra allí (pattern matching otra vez).
		if (tienda.equalsIgnoreCase("Tienda") && articulo instanceof ArticuloTienda articuloTienda) {
			central.getTienda().sugerirArticulo(articuloTienda);
		// toLowerCase().startsWith("cafeter") acepta "Cafeteria" y "Cafetería" (con o sin tilde).
		} else if (tienda.toLowerCase().startsWith("cafeter") && articulo instanceof ArticuloCafeteria articuloCafeteria) {
			central.getCafeteria().sugerirArticulo(articuloCafeteria);
		} else {
			// El tipo del artículo no coincide con la tienda pedida (o la tienda no existe).
			throw new ValorInvalidoException("El artículo no corresponde a la tienda " + tienda);
		}
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Para los empleados el rol es el tipo concreto del usuario (por ejemplo "Fisioterapeuta").
	 *
	 * @return el tipo del usuario de la sesión
	 */
	@Override
	public String getRol() {
		return usuario.getTipo();
	}
}

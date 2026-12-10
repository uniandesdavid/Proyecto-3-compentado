// Paquete de los controladores: la capa que está entre la interfaz (consola o Swing) y el modelo del club.
package controladores;

// List es la interfaz de colección ordenada de Java; aquí se recibe la lista de torneos que devuelve el modelo.
import java.util.List;

// Excepciones propias del proyecto que este controlador deja pasar hacia la interfaz.
import excepciones.ElementoNoEncontradoException;
import excepciones.PersistenciaException;
import excepciones.ValorInvalidoException;
// Clase del modelo que representa un torneo.
import torneos.Torneo;

/**
 * Raíz de la jerarquía de controladores: representa lo que puede hacer cualquier persona que inició sesión,
 * sin importar su rol (consultar torneos y cerrar sesión).
 * <p>
 * Papel en el diseño: es un <b>controlador</b>. La interfaz (consola o ventanas Swing) nunca habla directamente
 * con las clases del modelo; le pide las acciones a un controlador, y el controlador valida, delega en las
 * "centrales" del modelo (a las que llega mediante {@link CentralClubSeneca}) y devuelve un resultado listo para
 * mostrar, o lanza una excepción cuyo mensaje la interfaz le enseña al usuario.
 * <p>
 * Quién la usa: {@link CentralClubSeneca#iniciarSesion(String, String)} devuelve un objeto de este tipo, y la
 * interfaz lo guarda para atender las acciones del usuario.
 * <p>
 * Conceptos de POO: es una <b>clase abstracta</b> (no se puede instanciar con {@code new}); declara el método
 * abstracto {@link #getRol()} que cada subclase concreta debe implementar. Gracias al <b>polimorfismo</b>, la
 * interfaz puede trabajar con una variable de tipo {@code ControladorRol} sin saber qué subclase concreta tiene.
 * La jerarquía es: ControladorRol → ControladorParticipante → ControladorUsuario → (ControladorSocio,
 * ControladorEmpleado → ControladorEntrenador), y aparte ControladorRol → ControladorAdministrador.
 */
public abstract class ControladorRol {

	/** Fachada del club: da acceso a todas las centrales del modelo. Es {@code protected} para que las subclases la usen. */
	protected CentralClubSeneca central;

	/**
	 * Crea el controlador y lo conecta con la central del club.
	 *
	 * @param central fachada del club con todas las centrales del modelo
	 */
	public ControladorRol(CentralClubSeneca central) {
		// Guarda la referencia a la central; "this.central" es el atributo y "central" el parámetro.
		this.central = central;
	}

	/**
	 * Busca los torneos que cumplen un filtro de deporte y de estado y los devuelve como texto, uno por línea.
	 *
	 * @param deporte deporte por el que se filtra (la central de torneos decide cómo tratar un filtro vacío)
	 * @param estado  estado del torneo por el que se filtra (por ejemplo, abierto o finalizado)
	 * @return el listado de torneos, uno por línea, o un mensaje si ninguno coincide
	 * @throws ValorInvalidoException si la central de torneos considera inválido alguno de los filtros
	 */
	public String consultarTorneos(String deporte, String estado) throws ValorInvalidoException {
		// Delega la búsqueda en la central de torneos del modelo; el controlador no filtra por su cuenta.
		List<Torneo> lista = central.getTorneos().consultarTorneos(deporte, estado);
		// isEmpty devuelve true si la lista no tiene elementos.
		if (lista.isEmpty()) {
			// Sin resultados se devuelve un mensaje amable en vez de un texto vacío.
			return "No hay torneos que coincidan";
		}
		// StringBuilder arma un texto por partes sin crear un String nuevo en cada concatenación.
		StringBuilder texto = new StringBuilder();
		// for-each: recorre cada torneo de la lista en orden.
		for (Torneo torneo : lista) {
			// append agrega al final; al pasar el objeto torneo se usa su método toString().
			texto.append(torneo).append("\n");
		}
		// toString convierte el StringBuilder en String y trim quita el último salto de línea sobrante.
		return texto.toString().trim();
	}

	/**
	 * Devuelve el historial completo (detalle) de un torneo.
	 *
	 * @param idTorneo identificador del torneo
	 * @return el texto del historial del torneo
	 * @throws ElementoNoEncontradoException si no existe un torneo con ese identificador
	 */
	public String consultarDetalleTorneo(String idTorneo) throws ElementoNoEncontradoException {
		// getTorneo lanza ElementoNoEncontradoException si el id no existe; aquí solo se deja pasar hacia la interfaz.
		return central.getTorneos().getTorneo(idTorneo).getHistorial();
	}

	/**
	 * Indica el nombre del rol que maneja este controlador (por ejemplo "Socio" o "Administrador").
	 * Es abstracto: cada subclase da su propia implementación (polimorfismo).
	 *
	 * @return el nombre del rol
	 */
	public abstract String getRol();

	/**
	 * Cierra la sesión del usuario actual y guarda toda la información del club en disco.
	 *
	 * @throws PersistenciaException si ocurre un error al escribir los archivos de datos
	 */
	public void cerrarSesion() throws PersistenciaException {
		// Delega en la central, que olvida al usuario actual y guarda los datos.
		central.cerrarSesion();
	}
}

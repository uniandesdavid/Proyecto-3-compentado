// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// Excepciones propias que pueden salir de las inscripciones a torneos.
import excepciones.CuposAgotadosException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EstadoTorneoException;
import excepciones.InscripcionTorneoException;
import excepciones.ValorInvalidoException;
// Clase del modelo que representa a cualquier usuario del club.
import usuarios.Usuario;

/**
 * Controlador de quien puede participar en torneos: inscribirse solo, inscribirse en pareja y retirarse.
 * <p>
 * Papel en el diseño: controlador. Se usa directamente para los roles que <i>solo</i> participan en torneos
 * (EstudianteNoSocio y PersonaExterna, ver {@link CentralClubSeneca}), y es la base de los controladores de
 * usuarios con más permisos.
 * <p>
 * Conceptos de POO: <b>hereda</b> de {@link ControladorRol} (con {@code extends}) y es una clase concreta porque
 * implementa {@link #getRol()}. A su vez es la <b>superclase</b> de {@link ControladorUsuario}, de modo que socios,
 * empleados y entrenadores heredan estas mismas operaciones de torneo.
 */
public class ControladorParticipante extends ControladorRol {

	/** Usuario que inició sesión y en cuyo nombre se hacen las acciones. Es {@code protected} para las subclases. */
	protected Usuario usuario;

	/**
	 * Crea el controlador para un usuario concreto.
	 *
	 * @param central fachada del club con las centrales del modelo
	 * @param usuario usuario que inició sesión
	 */
	public ControladorParticipante(CentralClubSeneca central, Usuario usuario) {
		// super(...) llama al constructor de la superclase ControladorRol, que guarda la central.
		super(central);
		// Guarda al usuario dueño de esta sesión.
		this.usuario = usuario;
	}

	/**
	 * Inscribe al usuario actual en un torneo individual.
	 *
	 * @param idTorneo       identificador del torneo
	 * @param nivelDeclarado nivel de juego que declara el participante
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException         si el torneo ya no admite inscripciones (por ejemplo, ya empezó)
	 * @throws InscripcionTorneoException    si el usuario no cumple las condiciones de inscripción del torneo
	 * @throws ElementoDuplicadoException    si el usuario ya estaba inscrito
	 * @throws CuposAgotadosException        si el torneo no tiene cupos libres
	 * @throws ValorInvalidoException        si el nivel declarado no es válido
	 */
	public void inscribirseIndividual(String idTorneo, String nivelDeclarado) throws ElementoNoEncontradoException,
			EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException, CuposAgotadosException,
			ValorInvalidoException {
		// Todas las reglas de inscripción viven en la central de torneos; el controlador solo pasa al usuario de la sesión.
		central.getTorneos().inscribirIndividual(idTorneo, usuario, nivelDeclarado);
	}

	/**
	 * Inscribe en un torneo de parejas al usuario actual junto con un compañero.
	 *
	 * @param idTorneo          identificador del torneo
	 * @param usernameCompanero login del compañero de pareja
	 * @param nivelDeclarado    nivel de juego que declara la pareja
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException         si el torneo ya no admite inscripciones
	 * @throws InscripcionTorneoException    si el compañero no existe, si es el mismo usuario o si no cumplen las reglas del torneo
	 * @throws ElementoDuplicadoException    si alguno ya estaba inscrito
	 * @throws CuposAgotadosException        si no quedan cupos
	 * @throws ValorInvalidoException        si el nivel declarado no es válido
	 */
	public void inscribirPareja(String idTorneo, String usernameCompanero, String nivelDeclarado) throws ElementoNoEncontradoException,
			EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException, CuposAgotadosException,
			ValorInvalidoException {
		// Busca al compañero por su login; getUsuario devuelve null si no existe.
		Usuario companero = central.getUsuarios().getUsuario(usernameCompanero);
		// Validación: el compañero debe existir y ser otra persona (equals compara el contenido de los textos).
		if (companero == null || companero.getUsername().equals(usuario.getUsername())) {
			// Se lanza InscripcionTorneoException porque una pareja necesita dos jugadores distintos.
			throw new InscripcionTorneoException("No se puede inscribir una pareja con un solo jugador");
		}
		// Con la pareja validada, la central de torneos hace la inscripción con sus propias reglas.
		central.getTorneos().inscribirPareja(idTorneo, usuario, companero, nivelDeclarado);
	}

	/**
	 * Retira al usuario actual de un torneo en el que estaba inscrito.
	 *
	 * @param idTorneo identificador del torneo
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException         si el torneo ya no permite retiros
	 * @throws InscripcionTorneoException    si el usuario no estaba inscrito
	 */
	public void retirarse(String idTorneo) throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException {
		// Delega el retiro en la central de torneos usando el login del usuario de la sesión.
		central.getTorneos().retirar(idTorneo, usuario.getUsername());
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Implementa el método abstracto de {@link ControladorRol}.
	 *
	 * @return siempre "Participante"
	 */
	// @Override le pide al compilador comprobar que de verdad se sobrescribe un método de la superclase.
	@Override
	public String getRol() {
		return "Participante";
	}
}

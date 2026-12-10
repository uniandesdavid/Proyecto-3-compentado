// Paquete del modelo de usuarios.
package usuarios;

// LocalDate: el día para el que se comprueba la cobertura.
import java.time.LocalDate;
// List: la lista de empleados que se revisa.
import java.util.List;

/**
 * Reglas de validación de los turnos de trabajo (capa de modelo / lógica de negocio).
 * <p>
 * Responde a dos preguntas:
 * <ol>
 * <li>¿Un horario tiene un formato válido? (24 horas, ninguna vacía).</li>
 * <li>¿Hay <b>cobertura</b> suficiente un día? En cada hora en la que el club atiende
 * deben estar trabajando al menos {@link #minimoEntrenadores} entrenadores y
 * {@link #minimoFisioterapeutas} fisioterapeutas.</li>
 * </ol>
 * La usa solo {@link CentralUsuarios}, que la crea y le delega estas comprobaciones al
 * pedir y al aprobar cambios de turno. Concepto de POO: separar una responsabilidad
 * (validar turnos) en su propia clase para que {@link CentralUsuarios} no crezca demasiado,
 * y ocultar los detalles con métodos {@code private}.
 */
public class CentralCambioTurno {

	/** Número mínimo de entrenadores que deben trabajar en cada hora de atención. */
	private int minimoEntrenadores = 2;
	/** Número mínimo de fisioterapeutas que deben trabajar en cada hora de atención. */
	private int minimoFisioterapeutas = 1;

	/**
	 * Punto de entrada público para validar el formato de un horario pedido.
	 * Solo delega en el método privado {@link #verificarValidezCambioTurno(Boolean[])}.
	 *
	 * @param horario turno de 24 horas a validar
	 * @return {@code true} si el horario tiene 24 posiciones y ninguna es null
	 */
	public Boolean interfazCambioTurno(Boolean[] horario) {
		return verificarValidezCambioTurno(horario);
	}

	/**
	 * Comprueba el formato de un horario.
	 *
	 * @param horario arreglo a revisar
	 * @return {@code false} si es null, no tiene 24 posiciones o alguna es null; {@code true} si no
	 */
	private Boolean verificarValidezCambioTurno(Boolean[] horario) {
		// Si es null no se evalúa la segunda condición (cortocircuito de ||), evitando un NullPointerException.
		if (horario == null || horario.length != 24) {
			return false;
		}
		// Cada hora debe tener un valor true o false (no null).
		for (Boolean hora : horario) {
			if (hora == null) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Comprueba que en todas las horas de atención del club haya suficientes empleados.
	 *
	 * @param fecha día que se revisa (se usa el turno especial de ese día si el empleado lo tiene)
	 * @param empleados todos los empleados del club
	 * @param horarioAtencion 24 posiciones: true en las horas en que el club está abierto
	 * @return {@code true} si cada hora abierta tiene al menos el mínimo de entrenadores y de
	 *         fisioterapeutas; {@code false} si falta alguno o los datos no son válidos
	 */
	public Boolean verificarCobertura(
        LocalDate fecha,
        List<Empleado> empleados,
        Boolean[] horarioAtencion) {

		// Datos inválidos: no se puede asegurar la cobertura, así que se responde que no la hay.
		if (empleados == null
				|| !verificarValidezCambioTurno(horarioAtencion)) {
			return false;
		}

		// Bucle for clásico con índice: la variable "hora" va de 0 a 23 y sirve de posición en los arreglos.
		for (int hora = 0; hora < horarioAtencion.length; hora++) {

			// Solo importan las horas en que el club atiende (el Boolean se desempaqueta a boolean).
			if (horarioAtencion[hora]) {

				// Si en esta hora faltan entrenadores O faltan fisioterapeutas, no hay cobertura.
				if (contarEmpleadosEnHora(
						"Entrenador", fecha, hora, empleados)
						< minimoEntrenadores
						||
						contarEmpleadosEnHora(
						"Fisioterapeuta", fecha, hora, empleados)
						< minimoFisioterapeutas) {

					return false;
				}
			}
		}

		// Todas las horas de atención están cubiertas.
		return true;
	}

	/**
	 * Cuenta cuántos empleados de un tipo trabajan a una hora concreta de un día.
	 *
	 * @param tipo tipo de empleado buscado ("Entrenador" o "Fisioterapeuta")
	 * @param fecha día consultado
	 * @param hora hora del día (0-23)
	 * @param empleados lista de empleados a revisar
	 * @return número de empleados de ese tipo que trabajan a esa hora
	 */
	private int contarEmpleadosEnHora(
			String tipo,
			LocalDate fecha,
			int hora,
			List<Empleado> empleados) {

		int contador = 0;

		for (Empleado empleado : empleados) {

			// getTipo() es polimórfico: cada objeto responde según su clase real. getTurno(fecha)
			// devuelve el turno especial de ese día o el general; [hora] lee esa hora y
			// Boolean.TRUE.equals(...) comprueba que sea true sin riesgo de NullPointerException.
			if (empleado.getTipo().equals(tipo)
					&& Boolean.TRUE.equals(
						empleado.getTurno(fecha)[hora])) {

				// ++ suma 1 al contador.
				contador++;
			}
		}

		return contador;
	}
}

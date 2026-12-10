// Paquete del modelo de usuarios.
package usuarios;

// LocalDate: fecha sin hora (año-mes-día) del día al que afecta el cambio.
import java.time.LocalDate;
// Arrays.copyOf se usa para hacer copias defensivas del arreglo de horas.
import java.util.Arrays;

/**
 * Petición de un {@link Empleado} para trabajar un turno distinto en una fecha concreta
 * (capa de modelo).
 * <p>
 * Ciclo de vida: nace en estado {@code "pendiente"} cuando el empleado la pide
 * ({@link CentralUsuarios#solicitarCambioTurno}); después el administrador la pasa a
 * {@code "aprobada"} (y entonces se aplica con {@link #cambiarTurno()}) o a
 * {@code "rechazada"}. El estado se guarda como texto.
 * <p>
 * Conceptos de POO: <b>composición/asociación</b> (la solicitud conoce al objeto
 * {@link Empleado} que la hizo), <b>sobrecarga de constructores</b> con encadenamiento
 * {@code this(...)}, y <b>encapsulamiento</b> con copias defensivas del turno.
 * <p>
 * La crean y gestionan {@link CentralUsuarios} y la persistencia (que la reconstruye
 * con su estado al cargar los datos); la interfaz la muestra en la lista de solicitudes.
 */
public class SolicitudCambioTurno {

    /** Identificador único de la solicitud, por ejemplo "SOL-3". */
    private String idSolicitud;
    /** Día en el que el empleado quiere el nuevo turno. */
    private LocalDate fecha;
    /** Turno pedido: 24 posiciones, true = trabajar esa hora. */
    private Boolean[] turno;
    /** Estado actual: "pendiente", "aprobada" o "rechazada". */
    private String estado;
    /** Empleado que pidió el cambio. */
    private Empleado empleado;

    /**
     * Crea una solicitud nueva en estado {@code "pendiente"}.
     *
     * @param idSolicitud identificador único
     * @param empleado empleado que la pide
     * @param fecha día al que se aplica el cambio
     * @param turno turno de 24 horas pedido
     */
    public SolicitudCambioTurno(
            String idSolicitud,
            Empleado empleado,
            LocalDate fecha,
            Boolean[] turno) {

        // this(...) llama al otro constructor de esta misma clase (encadenamiento de constructores)
        // pasando "pendiente" como estado inicial; así no se repite el código de asignación.
        this(idSolicitud, empleado, fecha, turno, "pendiente");
    }

    /**
     * Crea una solicitud con un estado dado. Lo usa sobre todo la persistencia para
     * reconstruir solicitudes ya aprobadas o rechazadas.
     *
     * @param idSolicitud identificador único
     * @param empleado empleado que la pidió
     * @param fecha día al que se aplica el cambio
     * @param turno turno pedido (se guarda una copia)
     * @param estado estado de la solicitud
     * @throws NullPointerException si {@code turno} es null (al leer su longitud)
     */
    public SolicitudCambioTurno(
            String idSolicitud,
            Empleado empleado,
            LocalDate fecha,
            Boolean[] turno,
            String estado) {

        this.idSolicitud = idSolicitud;
        this.empleado = empleado;
        this.fecha = fecha;
        // Copia defensiva: si quien llamó modifica luego su arreglo, la solicitud no cambia.
        this.turno = Arrays.copyOf(turno, turno.length);
        this.estado = estado;
    }

    /**
     * Aplica el turno pedido al empleado en la fecha de la solicitud. Se llama después de aprobarla.
     */
    public void cambiarTurno() {
        // Delegación: es el propio Empleado quien valida y guarda el turno.
        empleado.setTurno(fecha, turno);
    }

    /**
     * Devuelve el identificador de la solicitud.
     *
     * @return el ID
     */
    public String getIdSolicitud() {
        return idSolicitud;
    }

    /**
     * Devuelve la fecha del cambio.
     *
     * @return la fecha
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Devuelve el empleado que hizo la solicitud.
     *
     * @return el empleado
     */
    public Empleado getEmpleado() {
        return empleado;
    }

    /**
     * Devuelve una copia del turno pedido.
     *
     * @return arreglo nuevo con las 24 horas
     */
    public Boolean[] getTurno() {
        // Copia defensiva: el arreglo interno no sale de la clase.
        return Arrays.copyOf(turno, turno.length);
    }

    /**
     * Devuelve el estado actual de la solicitud.
     *
     * @return "pendiente", "aprobada" o "rechazada"
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Marca la solicitud como aprobada (no aplica el turno; eso lo hace {@link #cambiarTurno()}).
     */
    public void aprobar() {
        estado = "aprobada";
    }

    /**
     * Marca la solicitud como rechazada.
     */
    public void rechazar() {
        estado = "rechazada";
    }
}
// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// LocalDate (java.time): fecha sin hora.
import java.time.LocalDate;
// LocalDateTime (java.time): fecha con hora; se usa para partidos y para ordenar el historial.
import java.time.LocalDateTime;
// YearMonth (java.time): un año y un mes, por ejemplo 2026-03; se usa como periodo de una mensualidad.
import java.time.YearMonth;
// SimpleEntry es una pareja (clave, valor) sencilla; aquí une una fecha con un texto del historial.
import java.util.AbstractMap.SimpleEntry;
// ArrayList: lista que crece según se agregan elementos.
import java.util.ArrayList;
// Comparator define un criterio para ordenar objetos.
import java.util.Comparator;
// LinkedHashMap: mapa que recuerda el orden en que se insertaron las claves.
import java.util.LinkedHashMap;
// List: interfaz de colección ordenada.
import java.util.List;
// Map: interfaz de colección clave → valor.
import java.util.Map;
// TreeSet: conjunto sin repetidos que mantiene sus elementos ordenados.
import java.util.TreeSet;

// Clases del modelo que administra este controlador.
import amonestaciones.AmonestacionFutbol;
import competencia.CentralCompetencias;
import competencia.Competencia;
import competencia.CompetenciaASCUN;
import competencia.EquipoAfueraCompetencia;
import competencia.EquipoCompetencia;
import entrenamientos.AsistenciaJugador;
import entrenamientos.SesionEntrenamiento;
import equipos.CentralEquipos;
import equipos.Equipo;
import estadisticas.Estadistica;
// Excepciones propias que este controlador lanza o deja pasar.
import excepciones.AccionNoPermitidaException;
import excepciones.CoberturaTurnosException;
import excepciones.CompetenciaException;
import excepciones.CuposAgotadosException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.EquipoException;
import excepciones.EstadoTorneoException;
import excepciones.InscripcionTorneoException;
import excepciones.InstalacionConReservasException;
import excepciones.InventarioInsuficienteException;
import excepciones.MarcadorInvalidoException;
import excepciones.PartidoException;
import excepciones.ValorInvalidoException;
import graficas.CentralGraficas;
import graficas.DatosGrafica;
import instalaciones.CentralInstalaciones;
import jugadores.CentralJugadores;
import jugadores.Jugador;
import jugadores.JugadorConjunto;
import jugadores.JugadorIndividual;
import partidos.Partido;
import partidos.PartidoCompetencia;
import partidos.Partidos;
import reservas.Reserva;
import tiendas.Articulo;
import tiendas.ArticuloCafeteria;
import tiendas.ArticuloTienda;
import tiendas.PagoMensualidad;
import tiendas.Venta;
import torneos.Torneo;
import usuarios.CentralUsuarios;
import usuarios.Empleado;
import usuarios.Socio;
import usuarios.SolicitudCambioTurno;
import usuarios.Usuario;

/**
 * Controlador del administrador del club: es el que más operaciones tiene. Gestiona usuarios, equipos y
 * jugadores; inventario y sugerencias de la tienda y la cafetería; turnos; reportes e historial; mensualidades;
 * instalaciones; partidos, estadísticas y amonestaciones; competencias externas; torneos; y los datos de las
 * gráficas junto con las opciones de sus filtros.
 * <p>
 * Papel en el diseño: controlador. Valida lo que llega de la interfaz, lanza una excepción con un mensaje claro
 * cuando algo no es válido y coordina varias centrales del modelo cuando una acción afecta a varias partes
 * (por ejemplo, dar de baja un equipo cambia los partidos, los socios y los equipos).
 * <p>
 * Conceptos de POO: <b>hereda</b> directamente de {@link ControladorRol} (el administrador no compra ni se
 * inscribe en torneos). Usa <b>pattern matching</b> con {@code instanceof}, <b>switch expressions</b>,
 * <b>sobrecarga</b> ({@code getOpcionesEquipos}), colecciones ({@link Map}, {@link LinkedHashMap},
 * {@link TreeSet}, {@link SimpleEntry}) y <b>streams</b>.
 */
public class ControladorAdministrador extends ControladorRol {

	/**
	 * Crea el controlador del administrador. No necesita guardar al usuario porque hay un único administrador.
	 *
	 * @param central fachada del club con las centrales del modelo
	 */
	public ControladorAdministrador(CentralClubSeneca central) {
		// Llama al constructor de ControladorRol.
		super(central);
	}

	/**
	 * Registra un usuario nuevo (socio, empleado, entrenador...).
	 *
	 * @param usuario usuario ya construido por la interfaz
	 * @throws ElementoDuplicadoException si ya existe un usuario con ese login
	 */
	public void registrarUsuario(Usuario usuario) throws ElementoDuplicadoException {
		CentralUsuarios usuarios = central.getUsuarios();
		// El login debe ser único.
		if (usuarios.existeUsuario(usuario.getUsername())) {
			throw new ElementoDuplicadoException("Ya existe el usuario " + usuario.getUsername());
		}
		usuarios.agregarUsuario(usuario);
		// Pattern matching: si es un Empleado con código de descuento, la tienda debe conocer ese código para aceptarlo.
		if (usuario instanceof Empleado empleado && empleado.getCodigoDescuentoTienda() != null) {
			central.getTienda().agregarCodigoDescuento(empleado.getCodigoDescuentoTienda());
		}
	}

	/**
	 * Crea un equipo del club.
	 *
	 * @param nombre    nombre del equipo
	 * @param deporte   deporte que practica
	 * @param categoria categoría (por ejemplo, de edad)
	 * @param cupo      número máximo de jugadores
	 * @throws ElementoDuplicadoException si ya existe un equipo con ese nombre, deporte y categoría
	 * @throws ValorInvalidoException     si el cupo no es positivo
	 */
	public void crearEquipo(String nombre, String deporte, String categoria, int cupo)
			throws ElementoDuplicadoException, ValorInvalidoException {
		// Validación del cupo.
		if (cupo <= 0) {
			throw new ValorInvalidoException("El cupo debe ser mayor que cero");
		}
		CentralEquipos equipos = central.getEquipos();
		// Validación de duplicados: nombre + deporte + categoría identifican a un equipo.
		if (equipos.existeEquipo(nombre, deporte, categoria)) {
			throw new ElementoDuplicadoException("Ya existe el equipo " + nombre + " (" + deporte + ", " + categoria + ")");
		}
		equipos.crearEquipo(nombre, deporte, categoria, cupo);
	}

	/**
	 * Da de baja un equipo: en el historial de partidos lo reemplaza por el "equipo anónimo", quita sus jugadores
	 * de los socios y elimina el equipo.
	 *
	 * @param idEquipo equipo a dar de baja
	 * @throws ElementoNoEncontradoException si el equipo no existe o es el propio equipo anónimo
	 */
	public void darDeBajaEquipo(String idEquipo) throws ElementoNoEncontradoException {
		CentralEquipos equipos = central.getEquipos();
		Equipo equipo = equipos.getEquipo(idEquipo);
		// "==" compara referencias: el equipo anónimo es un único objeto y no se puede dar de baja.
		if (equipo == null || equipo == equipos.getEquipoAnonimo()) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipo);
		}
		// Los partidos pasados conservan su resultado, pero ahora apuntan al equipo anónimo.
		central.getPartidos().reemplazarEquipoEnHistorial(idEquipo, equipos.getEquipoAnonimo());
		// Cada jugador del equipo se quita de la lista de jugadores de su socio dueño.
		for (String idJugador : equipo.getJugadoresIds()) {
			Jugador jugador = central.getJugadores().getJugadorPorId(idJugador);
			if (jugador != null && jugador.getUsuario() instanceof Socio socio) {
				socio.quitarJugador(idJugador);
			}
		}
		// Por último, se elimina el equipo de la central.
		equipos.quitarEquipo(idEquipo);
	}

	/**
	 * Crea un jugador para un usuario, a partir de un objeto "plantilla" que trae los datos.
	 *
	 * @param usernameSocio login del usuario dueño del jugador
	 * @param jugador       plantilla: un {@link JugadorIndividual} o un {@link JugadorConjunto} con los datos
	 * @throws ElementoNoEncontradoException si el usuario o el equipo no existen
	 * @throws EquipoException               si el equipo rechaza al jugador (cupo, camiseta repetida, categoría...)
	 * @throws ValorInvalidoException        si el tipo de jugador no es válido o los datos no lo son
	 */
	public void crearJugador(String usernameSocio, Jugador jugador)
			throws ElementoNoEncontradoException, EquipoException, ValorInvalidoException {
		// Busca al usuario dueño.
		Usuario usuario = central.getUsuarios().getUsuario(usernameSocio);
		if (usuario == null) {
			throw new ElementoNoEncontradoException("No existe el usuario " + usernameSocio);
		}
		CentralJugadores jugadores = central.getJugadores();
		// El jugador definitivo lo crea la central (con su id); se declara aquí y se asigna en cada rama.
		Jugador nuevo;
		// Pattern matching para saber qué tipo de jugador se pidió.
		if (jugador instanceof JugadorIndividual individual) {
			// Jugador de deporte individual: disciplina, nivel y ELO inicial.
			nuevo = jugadores.inscribirJugadorIndividual(usuario, individual.getDisciplina(), individual.getNivel(), individual.getElo());
		} else if (jugador instanceof JugadorConjunto conjunto) {
			// Jugador de deporte de conjunto: debe pertenecer a un equipo existente.
			Equipo equipo = central.getEquipos().getEquipo(conjunto.getEquipoId());
			if (equipo == null) {
				throw new ElementoNoEncontradoException("No existe el equipo " + conjunto.getEquipoId());
			}
			// Ternario: si la plantilla no trae deporte, se usa el deporte del equipo.
			String deporte = conjunto.getDeporte() == null || conjunto.getDeporte().isBlank() ? equipo.getDeporte()
					: conjunto.getDeporte();
			nuevo = jugadores.inscribirJugadorConjunto(usuario, deporte, conjunto.getPosicion(), conjunto.getCamiseta(), equipo);
			// El equipo también registra al jugador (aquí se validan cupo, camiseta, etc.).
			central.getEquipos().inscribirJugador(nuevo, equipo);
		} else {
			// Cualquier otra subclase de Jugador no está soportada.
			throw new ValorInvalidoException("Tipo de jugador no válido");
		}
		// Si el dueño es un socio, guarda el id del jugador en su lista.
		if (usuario instanceof Socio socio) {
			socio.agregarJugador(nuevo.getIdJugador());
		}
	}

	/**
	 * Da de baja un jugador: lo reemplaza por el jugador anónimo en el historial, lo saca de su equipo y de su socio.
	 *
	 * @param idJugador jugador a dar de baja
	 * @throws ElementoNoEncontradoException si el jugador no existe
	 */
	public void darDeBajaJugador(String idJugador) throws ElementoNoEncontradoException {
		CentralJugadores jugadores = central.getJugadores();
		// La central lo quita y lo devuelve (lanza ElementoNoEncontradoException si no existe).
		Jugador jugador = jugadores.darDeBajaJugador(idJugador);
		// Los partidos pasados pasan a apuntar al jugador anónimo.
		central.getPartidos().reemplazarJugadorEnHistorial(idJugador, jugadores.getJugadorAnonimo());
		// Si era jugador de conjunto, se saca de su equipo.
		if (jugador instanceof JugadorConjunto conjunto) {
			Equipo equipo = central.getEquipos().getEquipo(conjunto.getEquipoId());
			if (equipo != null) {
				central.getEquipos().quitarJugador(jugador, equipo);
			}
		}
		// Si su dueño es socio, se quita de su lista de jugadores.
		if (jugador.getUsuario() instanceof Socio socio) {
			socio.quitarJugador(idJugador);
		}
	}

	/**
	 * Arma el texto del inventario completo: instalaciones, tienda y cafetería.
	 *
	 * @return el inventario como texto
	 */
	public String consultarInventario() {
		// Concatena los tres textos que arma cada central.
		return central.getInstalaciones().consultarInventario() + central.getTienda().consultarInventario()
				+ central.getCafeteria().consultarInventario();
	}

	/**
	 * Mueve unidades de un artículo de una ubicación a otra (por ejemplo, de la bodega a un estante).
	 *
	 * @param nombreArticulo artículo de la tienda o de la cafetería
	 * @param origen         ubicación de donde salen las unidades
	 * @param destino        ubicación a donde llegan; debe ser la bodega o una ubicación ya usada por algún artículo
	 * @param cantidad       unidades a mover
	 * @throws ElementoNoEncontradoException   si el artículo o la ubicación de destino no existen
	 * @throws InventarioInsuficienteException si en el origen no hay suficientes unidades
	 */
	public void moverArticulo(String nombreArticulo, String origen, String destino, int cantidad)
			throws ElementoNoEncontradoException, InventarioInsuficienteException {
		// Busca primero en la tienda y, si no está, en la cafetería.
		Articulo articulo = central.getTienda().getArticulo(nombreArticulo);
		if (articulo == null) {
			articulo = central.getCafeteria().getArticulo(nombreArticulo);
		}
		if (articulo == null) {
			throw new ElementoNoEncontradoException("No existe el artículo " + nombreArticulo);
		}
		// Junta en una sola lista los inventarios de la tienda y la cafetería.
		List<Articulo> inventario = new ArrayList<>(central.getTienda().getInventario());
		inventario.addAll(central.getCafeteria().getInventario());
		// El destino es válido si es la bodega o si algún artículo ya tiene esa ubicación:
		// stream().noneMatch(lambda) es true si NINGÚN artículo cumple la condición; containsKey mira si el mapa de ubicaciones tiene esa clave.
		if (!destino.equals(Articulo.UBICACION_BODEGA) && inventario.stream().noneMatch(a -> a.getUbicaciones().containsKey(destino))) {
			throw new ElementoNoEncontradoException("No existe la ubicación " + destino);
		}
		// Debe haber suficientes unidades en el origen.
		if (articulo.getUnidadesEn(origen) < cantidad) {
			throw new InventarioInsuficienteException("Solo hay " + articulo.getUnidadesEn(origen) + " unidades en " + origen);
		}
		// El artículo actualiza sus cantidades por ubicación.
		articulo.moverUnidades(origen, destino, cantidad);
	}

	/**
	 * Agrega unidades a la bodega de un artículo existente.
	 *
	 * @param tienda         "Tienda" o "Cafetería"
	 * @param nombreArticulo artículo a abastecer
	 * @param cantidad       unidades nuevas
	 * @throws ValorInvalidoException        si la cantidad no es positiva o la tienda no es válida
	 * @throws ElementoNoEncontradoException si el artículo no existe
	 */
	public void abastecer(String tienda, String nombreArticulo, int cantidad) throws ValorInvalidoException, ElementoNoEncontradoException {
		// Validación de la cantidad.
		if (cantidad <= 0) {
			throw new ValorInvalidoException("La cantidad a abastecer debe ser mayor que cero");
		}
		// esTienda también valida el nombre de la tienda.
		if (esTienda(tienda)) {
			central.getTienda().abastecer(nombreArticulo, cantidad);
		} else {
			central.getCafeteria().abastecer(nombreArticulo, cantidad);
		}
	}

	/**
	 * Agrega un artículo nuevo al inventario de la tienda o de la cafetería.
	 *
	 * @param tienda   "Tienda" o "Cafetería"
	 * @param articulo artículo; debe ser {@link ArticuloTienda} para la tienda o {@link ArticuloCafeteria} para la cafetería
	 * @throws ElementoDuplicadoException si ya existe un artículo con ese nombre
	 * @throws ValorInvalidoException     si la tienda no es válida o el artículo no corresponde a ella
	 */
	public void agregarArticulo(String tienda, Articulo articulo) throws ElementoDuplicadoException, ValorInvalidoException {
		// Pattern matching: el tipo del artículo debe coincidir con la tienda elegida.
		if (esTienda(tienda) && articulo instanceof ArticuloTienda articuloTienda) {
			central.getTienda().agregarArticulo(articuloTienda);
		} else if (!esTienda(tienda) && articulo instanceof ArticuloCafeteria articuloCafeteria) {
			central.getCafeteria().agregarArticulo(articuloCafeteria);
		} else {
			throw new ValorInvalidoException("El artículo no corresponde a " + tienda);
		}
	}

	/**
	 * Acepta o rechaza un artículo sugerido por un empleado.
	 *
	 * @param tienda         "Tienda" o "Cafetería"
	 * @param nombreArticulo artículo sugerido
	 * @param aceptada       {@code true} para agregarlo al inventario, {@code false} para descartarlo
	 * @throws ElementoNoEncontradoException si no hay una sugerencia con ese nombre
	 * @throws ElementoDuplicadoException    si al aceptarla ya existe un artículo con ese nombre
	 * @throws ValorInvalidoException        si la tienda no es válida
	 */
	public void resolverSugerencia(String tienda, String nombreArticulo, Boolean aceptada)
			throws ElementoNoEncontradoException, ElementoDuplicadoException, ValorInvalidoException {
		if (esTienda(tienda)) {
			// En la tienda: aceptar o denegar. El Boolean se desempaqueta solo (unboxing) en el if.
			if (aceptada) {
				central.getTienda().aceptarSugerencia(nombreArticulo);
			} else {
				central.getTienda().denegarSugerencia(nombreArticulo);
			}
		// En la cafetería: lo mismo.
		} else if (aceptada) {
			central.getCafeteria().aceptarSugerencia(nombreArticulo);
		} else {
			central.getCafeteria().denegarSugerencia(nombreArticulo);
		}
	}

	/**
	 * Decide si un nombre de tienda se refiere a la tienda o a la cafetería.
	 *
	 * @param tienda nombre escrito por el usuario
	 * @return {@code true} para la tienda, {@code false} para la cafetería
	 * @throws ValorInvalidoException si no es ninguna de las dos
	 */
	private boolean esTienda(String tienda) throws ValorInvalidoException {
		if (tienda.equalsIgnoreCase("Tienda")) {
			return true;
		}
		// startsWith("cafeter") acepta "cafeteria" y "cafetería".
		if (tienda.toLowerCase().startsWith("cafeter")) {
			return false;
		}
		throw new ValorInvalidoException("La tienda debe ser Tienda o Cafeteria");
	}

	/**
	 * Asigna el turno de un empleado para una fecha.
	 *
	 * @param empleadoUsername login del empleado
	 * @param fecha            día del turno
	 * @param turno            arreglo de 24 posiciones; {@code true} si trabaja esa hora
	 * @throws ElementoNoEncontradoException si el empleado no existe
	 * @throws ValorInvalidoException        si el turno no tiene 24 posiciones
	 */
	public void asignarTurno(String empleadoUsername, LocalDate fecha, Boolean[] turno)
			throws ElementoNoEncontradoException, ValorInvalidoException {
		validarHorario(turno);
		central.getUsuarios().asignarTurno(empleadoUsername, fecha, turno);
	}

	/**
	 * @return las solicitudes de cambio de turno que aún no se han resuelto
	 */
	public List<SolicitudCambioTurno> consultarSolicitudesCambioTurno() {
		return central.getUsuarios().getSolicitudesPendientes();
	}

	/**
	 * Aprueba o rechaza una solicitud de cambio de turno.
	 *
	 * @param idSolicitud solicitud a resolver
	 * @param aprobada    {@code true} para aprobar, {@code false} para rechazar
	 * @return el resultado que da la central al aprobar; {@code false} si se rechazó
	 * @throws ElementoNoEncontradoException si la solicitud no existe
	 * @throws CoberturaTurnosException      si al aprobarla alguna hora de atención quedaría sin empleados
	 */
	public Boolean resolverCambioTurno(String idSolicitud, Boolean aprobada)
			throws ElementoNoEncontradoException, CoberturaTurnosException {
		if (aprobada) {
			// Se pasa el horario de atención para que la central compruebe que el club sigue cubierto.
			return central.getUsuarios().aprobarSolicitudCambioTurno(idSolicitud, central.getHorarioAtencion());
		}
		central.getUsuarios().rechazarSolicitudCambioTurno(idSolicitud);
		return false;
	}

	/**
	 * Genera un reporte de texto de ventas, deportivo o de asistencia en un rango de fechas.
	 *
	 * @param tipo   "ventas", "deportivo" o "asistencia" (sin importar mayúsculas)
	 * @param filtro para ventas, el rubro ("tienda", "cafeteria", "mensualidades" o vacío para todos); para
	 *               deportivo, el id de una competencia, un deporte o un texto a buscar; no se usa en asistencia
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return el reporte como texto
	 * @throws ElementoNoEncontradoException si el reporte deportivo no encuentra nada que coincida con el filtro
	 * @throws ValorInvalidoException        si la fecha final es anterior a la inicial o el tipo no es válido
	 */
	public String generarReporte(String tipo, String filtro, LocalDate inicio, LocalDate fin)
			throws ElementoNoEncontradoException, ValorInvalidoException {
		// Validación del rango (solo si vienen las dos fechas).
		if (inicio != null && fin != null && fin.isBefore(inicio)) {
			throw new ValorInvalidoException("La fecha final no puede ser anterior a la inicial");
		}
		// Switch expression: cada rama devuelve el texto del reporte correspondiente.
		return switch (tipo.toLowerCase()) {
		// Para ventas el filtro se normaliza: vacío → "todos"; si no, en minúsculas.
		case "ventas" -> reporteVentas(filtro == null || filtro.isBlank() ? "todos" : filtro.toLowerCase(), inicio, fin);
		case "deportivo" -> reporteDeportivo(filtro == null ? "" : filtro, inicio, fin);
		case "asistencia" -> reporteAsistencia(inicio, fin);
		// Una rama de un switch expression también puede lanzar una excepción.
		default -> throw new ValorInvalidoException("El tipo de reporte debe ser ventas, deportivo o asistencia");
		};
	}

	/**
	 * Reporte de ventas: lista cada venta ordenada por fecha y muestra el total por rubro y el total general.
	 *
	 * @param rubro  "todos", "tienda", "cafeter..." o "mensualidades"
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return el reporte como texto
	 */
	private String reporteVentas(String rubro, LocalDate inicio, LocalDate fin) {
		boolean todos = rubro.equals("todos");
		// Lista común de ventas; las mensualidades también son ventas (PagoMensualidad hereda de Venta).
		List<Venta> ventas = new ArrayList<>();
		if (todos || rubro.equals("tienda")) {
			ventas.addAll(central.getTienda().getVentasEntre(inicio, fin));
		}
		if (todos || rubro.startsWith("cafeter")) {
			ventas.addAll(central.getCafeteria().getVentasEntre(inicio, fin));
		}
		if (todos || rubro.equals("mensualidades")) {
			// Las mensualidades se filtran aquí por fecha (inicio <= fecha <= fin).
			for (PagoMensualidad pago : central.getMensualidades()) {
				if (!pago.getFecha().isBefore(inicio) && !pago.getFecha().isAfter(fin)) {
					ventas.add(pago);
				}
			}
		}
		// Comparator.comparing(Venta::getFecha) ordena por fecha; Venta::getFecha es una referencia a método (equivale a v -> v.getFecha()).
		ventas.sort(Comparator.comparing(Venta::getFecha));
		StringBuilder texto = new StringBuilder("== Reporte de ventas " + inicio + " a " + fin + " (" + rubro + ") ==\n");
		// Agrupación: rubro → total vendido; LinkedHashMap conserva el orden en que aparece cada rubro.
		Map<String, Float> totales = new LinkedHashMap<>();
		float general = 0;
		for (Venta venta : ventas) {
			// Una línea por venta (toString de la venta).
			texto.append(venta).append("\n");
			// merge: si el rubro no está, guarda el total de esta venta; si ya está, lo suma con Float::sum.
			totales.merge(venta.getRubro(), venta.calcularTotal(), Float::sum);
			general += venta.calcularTotal();
		}
		texto.append("Ventas: ").append(ventas.size()).append("\n");
		// entrySet da las parejas (clave, valor) del mapa; getKey es el rubro y getValue su total.
		for (Map.Entry<String, Float> total : totales.entrySet()) {
			// %.0f muestra el número sin decimales y %n agrega un salto de línea.
			texto.append(String.format("Total %s: %.0f%n", total.getKey(), total.getValue()));
		}
		texto.append(String.format("Total general: %.0f%n", general));
		return texto.toString();
	}

	/**
	 * Reporte deportivo. Si el filtro es el id de una competencia, muestra sus partidos, tabla, goleadores y
	 * jugador destacado; si no, lista los partidos del rango cuyo deporte o resumen coinciden con el filtro.
	 *
	 * @param filtro id de competencia, deporte o texto a buscar (vacío para todos los partidos)
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return el reporte como texto
	 * @throws ElementoNoEncontradoException si hay filtro pero no coincide ninguna competencia ni partido
	 */
	private String reporteDeportivo(String filtro, LocalDate inicio, LocalDate fin) throws ElementoNoEncontradoException {
		CentralCompetencias competencias = central.getCompetencias();
		// getCompetencia devuelve null si el filtro no es el id de una competencia.
		Competencia competencia = competencias.getCompetencia(filtro);
		StringBuilder texto = new StringBuilder("== Reporte deportivo " + inicio + " a " + fin + " ==\n");
		// Caso 1: el filtro es una competencia.
		if (competencia != null) {
			texto.append(competencia).append("\nResultados:\n");
			// Resumen de cada partido de la competencia.
			for (PartidoCompetencia partido : competencia.getPartidos()) {
				texto.append(partido.getResumen()).append("\n");
			}
			// Tabla de posiciones general (sin grupo).
			texto.append(consultarTablaPosiciones(competencia.getIdCompetencia(), null));
			texto.append("Goleadores:\n");
			// Cada estadística de goleador: nombre del jugador, valor principal (goles) y la estadística completa.
			for (Estadistica estadistica : competencias.getGoleadores(competencia.getIdCompetencia())) {
				texto.append("  ").append(nombreJugador(estadistica.getUsuarioUsername())).append(": ")
						.append(estadistica.getValorPrincipal()).append(" (").append(estadistica).append(")\n");
			}
			// Id del jugador destacado (puede ser null si aún no hay).
			String destacado = competencias.getJugadorDestacado(competencia.getIdCompetencia());
			texto.append("Jugador destacado: ").append(destacado == null ? "ninguno" : nombreJugador(destacado)).append("\n");
			return texto.toString();
		}
		// Caso 2: se buscan partidos del rango que coincidan con el filtro.
		boolean hayPartidos = false;
		for (Partido partido : central.getPartidos().getPartidosEntre(inicio, fin)) {
			// Coincide si no hay filtro, si el deporte es igual o si el resumen contiene el texto.
			boolean cumple = filtro.isBlank() || partido.getDeporte().equalsIgnoreCase(filtro)
					|| partido.getResumen().contains(filtro);
			if (cumple) {
				texto.append(partido.getResumen()).append("\n");
				hayPartidos = true;
			}
		}
		// Con un filtro que no encontró nada se avisa con una excepción.
		if (!filtro.isBlank() && !hayPartidos) {
			throw new ElementoNoEncontradoException("No hay una competencia ni partidos que coincidan con " + filtro);
		}
		return texto.toString();
	}

	/**
	 * Reporte de asistencia: resumen de cada sesión del rango, asistencia por jugador y evolución del ELO de los
	 * jugadores individuales.
	 *
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return el reporte como texto
	 */
	private String reporteAsistencia(LocalDate inicio, LocalDate fin) {
		StringBuilder texto = new StringBuilder("== Reporte de asistencia " + inicio + " a " + fin + " ==\n");
		// Agrupación: id del jugador → arreglo {sesiones a las que asistió, sesiones registradas}.
		Map<String, int[]> conteo = new LinkedHashMap<>();
		for (SesionEntrenamiento sesion : central.getSesionesEntrenamiento().getSesionesEntre(inicio, fin)) {
			texto.append(sesion.getResumen()).append("\n");
			// getAsistencias es un mapa; values() da solo los valores (los registros de asistencia).
			for (AsistenciaJugador asistencia : sesion.getAsistencias().values()) {
				// computeIfAbsent: si el jugador aún no está, crea su arreglo {0, 0}; devuelve el arreglo del jugador.
				int[] valores = conteo.computeIfAbsent(asistencia.getJugadorId(), id -> new int[2]);
				// Posición 1: total de sesiones registradas.
				valores[1]++;
				// Posición 0: sesiones en que no faltó (asistió o llegó tarde).
				if (!asistencia.getAsistio().equals("faltó")) {
					valores[0]++;
				}
			}
		}
		texto.append("Asistencia por jugador:\n");
		// Una línea por jugador con "asistencias/registros".
		for (Map.Entry<String, int[]> entrada : conteo.entrySet()) {
			texto.append("  ").append(nombreJugador(entrada.getKey())).append(": ").append(entrada.getValue()[0]).append("/")
					.append(entrada.getValue()[1]).append(" sesiones\n");
		}
		texto.append("Evolución del ranking ELO:\n");
		for (Jugador jugador : central.getJugadores().getJugadores()) {
			// Solo los jugadores individuales tienen ELO.
			if (jugador instanceof JugadorIndividual individual) {
				// Stream: map convierte cada ELO (Float) en texto redondeado con Math.round; toList junta el resultado en una lista;
				// String.join une los textos con " → " entre ellos.
				texto.append("  ").append(nombreJugador(individual.getIdJugador())).append(" (").append(individual.getDisciplina())
						.append(", ").append(individual.getNivel()).append("): ")
						.append(String.join(" → ", individual.getHistorialElo().stream().map(elo -> String.valueOf(Math.round(elo))).toList()))
						.append("\n");
			}
		}
		return texto.toString();
	}

	/**
	 * Arma el nombre legible de un jugador para los reportes: "Nombre [id]".
	 *
	 * @param idJugador id del jugador
	 * @return el nombre del socio (o el login del usuario) con el id; solo el id si el jugador no existe
	 */
	private String nombreJugador(String idJugador) {
		Jugador jugador = central.getJugadores().getJugadorPorId(idJugador);
		if (jugador == null) {
			return idJugador;
		}
		// Pattern matching en un ternario: si el dueño es Socio se usa su nombre; si no, su login.
		String nombre = jugador.getUsuario() instanceof Socio socio ? socio.getNombre() : jugador.getUsuario().getUsername();
		return nombre + " [" + idJugador + "]";
	}

	/**
	 * Registra el pago de la mensualidad de un socio.
	 *
	 * @param usernameSocio login del socio
	 * @param valor         valor pagado
	 * @param fecha         fecha del pago; de ella sale el periodo (año-mes)
	 * @throws ElementoNoEncontradoException si no existe un socio con ese login
	 * @throws ValorInvalidoException        si el valor no es positivo
	 */
	public void registrarPagoMensualidad(String usernameSocio, float valor, LocalDate fecha)
			throws ElementoNoEncontradoException, ValorInvalidoException {
		// Validación del valor.
		if (valor <= 0) {
			throw new ValorInvalidoException("El valor de la mensualidad debe ser mayor que cero");
		}
		// Pattern matching negado: el usuario debe existir y ser Socio; si lo es, "socio" queda disponible después del if.
		if (!(central.getUsuarios().getUsuario(usernameSocio) instanceof Socio socio)) {
			throw new ElementoNoEncontradoException("No existe el socio " + usernameSocio);
		}
		// YearMonth.from(fecha) toma solo el año y el mes; toString lo da como "AAAA-MM".
		central.registrarMensualidad(new PagoMensualidad(socio, valor, fecha, YearMonth.from(fecha).toString()));
	}

	/**
	 * Agrega una instalación al club.
	 *
	 * @param tipo    "tenis", "padel", "mesa" o "grupal"
	 * @param admite  número máximo de jugadores
	 * @param techada si la instalación está bajo techo
	 * @throws ValorInvalidoException si la capacidad no es positiva o el tipo no es válido
	 */
	public void agregarInstalacion(String tipo, int admite, Boolean techada) throws ValorInvalidoException {
		if (admite <= 0) {
			throw new ValorInvalidoException("La instalación debe admitir al menos un jugador");
		}
		// List.of crea una lista inmutable con los tipos permitidos; contains comprueba si el tipo está en ella.
		if (!List.of("tenis", "padel", "mesa", "grupal").contains(tipo.toLowerCase())) {
			throw new ValorInvalidoException("El tipo debe ser tenis, padel, mesa o grupal");
		}
		central.getInstalaciones().agregarInstalacion(tipo, admite, techada);
	}

	/**
	 * Fija cuántas instalaciones de un tipo pueden estar reservadas a la misma hora.
	 *
	 * @param tipo   tipo de instalación
	 * @param maximo número máximo de instalaciones simultáneas
	 * @throws ValorInvalidoException si el máximo no es positivo
	 */
	public void setMaximoInstalacionesSimultaneas(String tipo, int maximo) throws ValorInvalidoException {
		if (maximo <= 0) {
			throw new ValorInvalidoException("El máximo debe ser mayor que cero");
		}
		central.getInstalaciones().setMaximoSimultaneas(tipo, maximo);
	}

	/**
	 * Elimina una instalación que no tenga reservas futuras.
	 *
	 * @param idInstalacion instalación a eliminar
	 * @throws InstalacionConReservasException si tiene reservas futuras
	 * @throws ElementoNoEncontradoException   si no existe
	 */
	public void eliminarInstalacion(String idInstalacion) throws InstalacionConReservasException, ElementoNoEncontradoException {
		// No se puede eliminar una instalación que alguien ya reservó para el futuro.
		if (central.getReservas().tieneReservasFuturas(idInstalacion)) {
			throw new InstalacionConReservasException("La instalación " + idInstalacion + " tiene reservas futuras");
		}
		central.getInstalaciones().eliminarInstalacion(idInstalacion);
	}

	/**
	 * Cambia el horario de una instalación para una fecha y cancela en cascada las reservas, partidos y sesiones
	 * que queden fuera del nuevo horario.
	 *
	 * @param idInstalacion instalación
	 * @param fecha         día del cambio
	 * @param horario       arreglo de 24 posiciones; {@code true} si la instalación abre esa hora
	 * @throws ElementoNoEncontradoException si la instalación no existe
	 * @throws ValorInvalidoException        si el horario no tiene 24 posiciones
	 */
	public void cambiarHorarioInstalacion(String idInstalacion, LocalDate fecha, Boolean[] horario)
			throws ElementoNoEncontradoException, ValorInvalidoException {
		validarHorario(horario);
		CentralInstalaciones instalaciones = central.getInstalaciones();
		instalaciones.cambiarHorario(idInstalacion, fecha, horario);
		// cancelarReservasFueraDeHorario devuelve los ids de las reservas canceladas; por cada una se cancela lo que dependía de ella.
		for (String idReserva : central.getReservas().cancelarReservasFueraDeHorario(idInstalacion, fecha, horario)) {
			central.getPartidos().cancelarPartidoPorReserva(idReserva);
			central.getSesionesEntrenamiento().cancelarSesionPorReserva(idReserva);
		}
	}

	/**
	 * Comprueba que un horario tenga exactamente 24 posiciones (una por hora).
	 *
	 * @param horario arreglo a revisar
	 * @throws ValorInvalidoException si es null o no tiene 24 posiciones
	 */
	private void validarHorario(Boolean[] horario) throws ValorInvalidoException {
		if (horario == null || horario.length != 24) {
			throw new ValorInvalidoException("El horario debe tener 24 posiciones (h0..h23)");
		}
	}

	/**
	 * Historial cronológico de partidos, entrenamientos y/o reservas en un rango de fechas.
	 *
	 * @param tipo   "partidos", "entrenamientos", "reservas" o "todo"
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return el historial como texto, ordenado por fecha y hora
	 * @throws ValorInvalidoException si el tipo no es válido
	 */
	public String consultarHistorial(String tipo, LocalDate inicio, LocalDate fin) throws ValorInvalidoException {
		String clase = tipo.toLowerCase();
		boolean todo = clase.equals("todo");
		// Validación del tipo con una lista inmutable (List.of).
		if (!todo && !List.of("partidos", "entrenamientos", "reservas").contains(clase)) {
			throw new ValorInvalidoException("El tipo debe ser partidos, entrenamientos, reservas o todo");
		}
		// Cada registro es una pareja (fecha y hora, texto) para poder ordenar todo junto por fecha.
		List<SimpleEntry<LocalDateTime, String>> registros = new ArrayList<>();
		if (todo || clase.equals("partidos")) {
			for (Partido partido : central.getPartidos().getPartidosEntre(inicio, fin)) {
				// Los partidos ya tienen LocalDateTime.
				registros.add(new SimpleEntry<>(partido.getFecha(), "[Partido] " + partido.getResumen()));
			}
		}
		if (todo || clase.equals("entrenamientos")) {
			for (SesionEntrenamiento sesion : central.getSesionesEntrenamiento().getSesionesEntre(inicio, fin)) {
				// atTime(hora, 0) convierte la fecha (LocalDate) en fecha con hora (LocalDateTime) a la hora de inicio.
				registros.add(new SimpleEntry<>(sesion.getFecha().atTime(sesion.getHoraInicio(), 0), "[Entrenamiento] " + sesion.getResumen()));
			}
		}
		if (todo || clase.equals("reservas")) {
			for (Reserva reserva : central.getReservas().getReservasEntre(inicio, fin)) {
				// La hora de la reserva es la primera hora de su bloque (posición 0).
				registros.add(new SimpleEntry<>(reserva.getFecha().atTime(reserva.getHoras()[0], 0), "[Reserva] " + reserva));
			}
		}
		// Map.Entry.comparingByKey() ordena las parejas por su clave, es decir, por fecha y hora.
		registros.sort(Map.Entry.comparingByKey());
		StringBuilder texto = new StringBuilder("== Historial de " + clase + " " + inicio + " a " + fin + " ==\n");
		for (SimpleEntry<LocalDateTime, String> registro : registros) {
			// getValue da el texto de la pareja.
			texto.append(registro.getValue()).append("\n");
		}
		if (registros.isEmpty()) {
			texto.append("(sin registros)\n");
		}
		return texto.toString();
	}

	/**
	 * Programa un partido interno entre dos equipos del club.
	 *
	 * @param idEquipo1    primer equipo
	 * @param idEquipo2    segundo equipo
	 * @param fecha        fecha y hora del partido
	 * @param habilitados1 ids de los jugadores habilitados del primer equipo
	 * @param habilitados2 ids de los jugadores habilitados del segundo equipo
	 * @throws ElementoNoEncontradoException si alguno de los equipos no existe
	 * @throws PartidoException              si el modelo rechaza el partido (equipos incompatibles, mínimo de jugadores...)
	 * @throws CompetenciaException          si algún jugador no puede jugar según las reglas de competencia
	 */
	public void programarPartidoInterno(String idEquipo1, String idEquipo2, LocalDateTime fecha, String[] habilitados1,
			String[] habilitados2) throws ElementoNoEncontradoException, PartidoException, CompetenciaException {
		Equipo equipo1 = central.getEquipos().getEquipo(idEquipo1);
		Equipo equipo2 = central.getEquipos().getEquipo(idEquipo2);
		// Los dos equipos deben existir.
		if (equipo1 == null || equipo2 == null) {
			throw new ElementoNoEncontradoException("No existe alguno de los equipos " + idEquipo1 + ", " + idEquipo2);
		}
		central.getPartidos().programarPartidoInterno(equipo1, equipo2, fecha, habilitados1, habilitados2);
	}

	/**
	 * Registra un partido de una competencia externa contra un equipo rival de fuera del club.
	 *
	 * @param idCompetencia  competencia
	 * @param fecha          fecha y hora
	 * @param idEquipoAfuera id del equipo rival dentro de la competencia
	 * @param escenario      lugar del partido
	 * @param habilitados    ids de los jugadores del club habilitados
	 * @throws ElementoNoEncontradoException si la competencia o el rival no existen
	 * @throws PartidoException              si el modelo rechaza el partido
	 * @throws CompetenciaException          si algún jugador no está inscrito o no cumple requisitos
	 * @throws AccionNoPermitidaException    si la competencia está cerrada
	 */
	public void registrarPartidoCompetencia(String idCompetencia, LocalDateTime fecha, String idEquipoAfuera, String escenario,
			String[] habilitados) throws ElementoNoEncontradoException, PartidoException, CompetenciaException,
			AccionNoPermitidaException {
		// buscarCompetencia lanza ElementoNoEncontradoException si no existe.
		Competencia competencia = buscarCompetencia(idCompetencia);
		if (competencia.getCerrado()) {
			throw new AccionNoPermitidaException("La competencia " + idCompetencia + " está cerrada");
		}
		// El rival debe ser un EquipoAfueraCompetencia (equipo externo) inscrito en la competencia.
		if (!(competencia.getEquipoParticipante(idEquipoAfuera) instanceof EquipoAfueraCompetencia equipoAfuera)) {
			throw new ElementoNoEncontradoException("No existe el equipo rival " + idEquipoAfuera + " en la competencia");
		}
		// La central de partidos crea el partido y la de competencias lo agrega a la competencia.
		PartidoCompetencia partido = central.getPartidos().crearPartidoCompetencia(competencia, fecha, equipoAfuera, escenario,
				habilitados);
		central.getCompetencias().registrarPartido(idCompetencia, partido);
	}

	/**
	 * Registra el marcador de un partido; si es de competencia, también actualiza la tabla de la competencia.
	 *
	 * @param idPartido   partido
	 * @param puntuacion1 puntos del primer lado
	 * @param puntuacion2 puntos del segundo lado
	 * @throws MarcadorInvalidoException     si el marcador no es válido o el partido ya estaba cerrado
	 * @throws ElementoNoEncontradoException si el partido o su competencia no existen
	 */
	public void registrarMarcador(String idPartido, int puntuacion1, int puntuacion2)
			throws MarcadorInvalidoException, ElementoNoEncontradoException {
		Partidos partidos = central.getPartidos();
		partidos.registrarMarcador(idPartido, puntuacion1, puntuacion2);
		// Pattern matching: solo los partidos de competencia afectan la tabla de posiciones.
		if (partidos.getPartido(idPartido) instanceof PartidoCompetencia partido) {
			buscarCompetencia(partido.getCompetenciaId()).registrarResultado(idPartido, puntuacion1, puntuacion2);
		}
	}

	/**
	 * Registra la estadística de un jugador en un partido y la acumula en el jugador y, si aplica, en la competencia.
	 *
	 * @param idPartido   partido
	 * @param idJugador   jugador
	 * @param estadistica estadística ya construida (se le asigna el id del jugador)
	 * @throws ElementoNoEncontradoException si el partido, el jugador o la competencia no existen
	 */
	public void registrarEstadistica(String idPartido, String idJugador, Estadistica estadistica) throws ElementoNoEncontradoException {
		Partido partido = central.getPartidos().getPartido(idPartido);
		if (partido == null) {
			throw new ElementoNoEncontradoException("No existe el partido " + idPartido);
		}
		Jugador jugador = central.getJugadores().getJugadorPorId(idJugador);
		if (jugador == null) {
			throw new ElementoNoEncontradoException("No existe el jugador " + idJugador);
		}
		// Aunque el atributo se llama "usuarioUsername", en las estadísticas de partido guarda el id del jugador.
		estadistica.setUsuarioUsername(idJugador);
		// Se guarda en tres lugares: el partido, el historial del jugador y (si es de competencia) la competencia.
		partido.agregarEstadistica(estadistica);
		jugador.acumularEstadistica(estadistica);
		if (partido instanceof PartidoCompetencia partidoCompetencia) {
			buscarCompetencia(partidoCompetencia.getCompetenciaId()).acumularEstadistica(estadistica);
		}
	}

	/**
	 * Registra tarjetas amarillas y rojas de un jugador en un partido de fútbol.
	 *
	 * @param idPartido partido
	 * @param idJugador jugador amonestado
	 * @param amarillas número de amarillas
	 * @param rojas     número de rojas
	 * @throws ElementoNoEncontradoException si el jugador o el partido no existen
	 * @throws ValorInvalidoException        si alguna cantidad es negativa o las dos son cero
	 */
	public void registrarAmonestacion(String idPartido, String idJugador, int amarillas, int rojas)
			throws ElementoNoEncontradoException, ValorInvalidoException {
		// Validación: cantidades no negativas y al menos una tarjeta.
		if (amarillas < 0 || rojas < 0 || amarillas + rojas == 0) {
			throw new ValorInvalidoException("Las tarjetas deben ser no negativas y al menos una");
		}
		Jugador jugador = central.getJugadores().getJugadorPorId(idJugador);
		if (jugador == null) {
			throw new ElementoNoEncontradoException("No existe el jugador " + idJugador);
		}
		central.getPartidos().registrarAmonestacion(idPartido, jugador, new AmonestacionFutbol(idJugador, amarillas, rojas));
	}

	/**
	 * Crea una competencia externa.
	 *
	 * @param tipo            tipo de competencia (por ejemplo "ASCUN" o "Cerros")
	 * @param nombre          nombre
	 * @param entidad         entidad organizadora
	 * @param temporada       temporada
	 * @param deporte         deporte
	 * @param categoria       categoría
	 * @param formato         formato de juego
	 * @param nominaMinima    número mínimo de jugadores en la nómina
	 * @param maximoAmarillas amarillas acumuladas que equivalen a una suspensión
	 * @throws ValorInvalidoException si la nómina mínima o el máximo de amarillas no son positivos
	 */
	public void crearCompetencia(String tipo, String nombre, String entidad, String temporada, String deporte, String categoria,
			String formato, int nominaMinima, int maximoAmarillas) throws ValorInvalidoException {
		if (nominaMinima <= 0 || maximoAmarillas <= 0) {
			throw new ValorInvalidoException("La nómina mínima y el máximo de amarillas deben ser mayores que cero");
		}
		central.getCompetencias().crearCompetencia(tipo, nombre, entidad, temporada, deporte, categoria, formato, nominaMinima,
				maximoAmarillas);
	}

	/**
	 * Inscribe un equipo del club en una competencia con su nómina de jugadores.
	 *
	 * @param idCompetencia competencia
	 * @param idEquipo      equipo del club
	 * @param nomina        ids de los jugadores inscritos
	 * @throws ElementoNoEncontradoException si el equipo o la competencia no existen
	 * @throws CompetenciaException          si la nómina no cumple los requisitos
	 * @throws ElementoDuplicadoException    si el equipo ya estaba inscrito
	 */
	public void inscribirEquipoACompetencia(String idCompetencia, String idEquipo, String[] nomina)
			throws ElementoNoEncontradoException, CompetenciaException, ElementoDuplicadoException {
		Equipo equipo = central.getEquipos().getEquipo(idEquipo);
		if (equipo == null) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipo);
		}
		central.getCompetencias().inscribirEquipoACompetencia(equipo, idCompetencia, nomina);
	}

	/**
	 * Agrega un equipo rival (de fuera del club) a una competencia.
	 *
	 * @param idCompetencia competencia
	 * @param nombre        nombre del rival
	 * @throws ElementoNoEncontradoException si la competencia no existe
	 * @throws ElementoDuplicadoException    si ya hay un equipo con ese nombre
	 */
	public void agregarEquipoAfuera(String idCompetencia, String nombre) throws ElementoNoEncontradoException, ElementoDuplicadoException {
		buscarCompetencia(idCompetencia).agregarEquipoAfuera(nombre);
	}

	/**
	 * Crea un grupo en la fase de grupos de una competencia ASCUN.
	 *
	 * @param idCompetencia competencia ASCUN
	 * @param nombreGrupo   nombre del grupo
	 * @throws ElementoNoEncontradoException si la competencia no existe
	 * @throws ElementoDuplicadoException    si el grupo ya existe
	 * @throws AccionNoPermitidaException    si la competencia no es ASCUN o la fase de grupos ya terminó
	 */
	public void crearGrupo(String idCompetencia, String nombreGrupo)
			throws ElementoNoEncontradoException, ElementoDuplicadoException, AccionNoPermitidaException {
		buscarASCUN(idCompetencia).crearGrupo(nombreGrupo);
	}

	/**
	 * Mete un equipo de la competencia en un grupo de la fase de grupos ASCUN.
	 *
	 * @param idCompetencia       competencia ASCUN
	 * @param nombreGrupo         grupo
	 * @param idEquipoCompetencia id del equipo dentro de la competencia
	 * @throws ElementoNoEncontradoException si la competencia, el grupo o el equipo no existen
	 * @throws CompetenciaException          si el modelo rechaza la inscripción
	 * @throws ElementoDuplicadoException    si el equipo ya está en un grupo
	 * @throws AccionNoPermitidaException    si la competencia no es ASCUN o la fase de grupos ya terminó
	 */
	public void agregarEquipoAGrupo(String idCompetencia, String nombreGrupo, String idEquipoCompetencia)
			throws ElementoNoEncontradoException, CompetenciaException, ElementoDuplicadoException, AccionNoPermitidaException {
		buscarASCUN(idCompetencia).inscribirEquipoAGrupo(nombreGrupo, idEquipoCompetencia);
	}

	/**
	 * Termina la fase de grupos de una competencia ASCUN y arma la fase de eliminación directa.
	 *
	 * @param idCompetencia competencia ASCUN
	 * @throws ElementoNoEncontradoException si la competencia no existe
	 * @throws AccionNoPermitidaException    si no es ASCUN o la fase no se puede terminar
	 */
	public void terminarFaseGrupos(String idCompetencia) throws ElementoNoEncontradoException, AccionNoPermitidaException {
		buscarASCUN(idCompetencia).terminarFaseGrupos();
	}

	/**
	 * Arma la tabla de posiciones de una competencia (o de un grupo) y, si es ASCUN, los equipos que siguen en la
	 * eliminación directa.
	 *
	 * @param idCompetencia competencia
	 * @param nombreGrupo   grupo; null o vacío para la tabla general
	 * @return la tabla como texto
	 * @throws ElementoNoEncontradoException si la competencia o el grupo no existen
	 */
	public String consultarTablaPosiciones(String idCompetencia, String nombreGrupo) throws ElementoNoEncontradoException {
		// El título incluye el grupo solo si se pidió uno (ternario dentro de la concatenación).
		StringBuilder texto = new StringBuilder("Tabla de posiciones" + (nombreGrupo == null || nombreGrupo.isBlank() ? "" : " grupo " + nombreGrupo) + ":\n");
		int posicion = 1;
		// La central devuelve los equipos ya ordenados por puntos.
		for (EquipoCompetencia equipo : central.getCompetencias().getTablaPosiciones(idCompetencia, nombreGrupo)) {
			// posicion++ usa el valor actual y luego lo incrementa (post-incremento).
			texto.append("  ").append(posicion++).append(". ").append(equipo.getNombre()).append(" [")
					.append(equipo.getEquipoCompetenciaId()).append("]: ").append(equipo.getPuntos()).append(" puntos\n");
		}
		// Si es ASCUN y ya hay fase de eliminación, se listan los equipos que siguen (String.join los une con ", ").
		if (buscarCompetencia(idCompetencia) instanceof CompetenciaASCUN ascun && ascun.getFaseEliminacion().getEquiposRestantes().length > 0) {
			texto.append("Eliminación directa, siguen: ").append(String.join(", ", ascun.getFaseEliminacion().getEquiposRestantes()))
					.append("\n");
		}
		return texto.toString();
	}

	/**
	 * Cierra una competencia (ya no admite partidos).
	 *
	 * @param idCompetencia competencia
	 * @throws ElementoNoEncontradoException si no existe
	 */
	public void cerrarCompetencia(String idCompetencia) throws ElementoNoEncontradoException {
		central.getCompetencias().cerrarCompetencia(idCompetencia);
	}

	/**
	 * Busca una competencia o lanza una excepción si no existe.
	 *
	 * @param idCompetencia competencia
	 * @return la competencia encontrada (nunca null)
	 * @throws ElementoNoEncontradoException si no existe
	 */
	private Competencia buscarCompetencia(String idCompetencia) throws ElementoNoEncontradoException {
		Competencia competencia = central.getCompetencias().getCompetencia(idCompetencia);
		if (competencia == null) {
			throw new ElementoNoEncontradoException("No existe la competencia " + idCompetencia);
		}
		return competencia;
	}

	/**
	 * Busca una competencia y comprueba que sea ASCUN (la única con fase de grupos).
	 *
	 * @param idCompetencia competencia
	 * @return la competencia convertida a {@link CompetenciaASCUN}
	 * @throws ElementoNoEncontradoException si no existe
	 * @throws AccionNoPermitidaException    si existe pero no es ASCUN
	 */
	private CompetenciaASCUN buscarASCUN(String idCompetencia) throws ElementoNoEncontradoException, AccionNoPermitidaException {
		// Pattern matching: si es CompetenciaASCUN se devuelve ya convertida.
		if (buscarCompetencia(idCompetencia) instanceof CompetenciaASCUN ascun) {
			return ascun;
		}
		throw new AccionNoPermitidaException("Solo las competencias ASCUN tienen fase de grupos");
	}

	/**
	 * Crea un torneo interno. Todas las validaciones las hace la central de torneos.
	 *
	 * @param tipo            tipo de torneo (competitivo o recreativo)
	 * @param nombre          nombre
	 * @param deporte         deporte
	 * @param participante    tipo de participante (individual, pareja, equipo)
	 * @param modalidad       modalidad de juego
	 * @param categoriaONivel categoría o nivel exigido
	 * @param cupos           número de cupos
	 * @param valor           valor de la inscripción
	 * @param fecha           fecha del torneo
	 * @throws ValorInvalidoException si algún dato no es válido
	 */
	public void crearTorneo(String tipo, String nombre, String deporte, String participante, String modalidad,
			String categoriaONivel, int cupos, float valor, LocalDate fecha) throws ValorInvalidoException {
		central.getTorneos().crearTorneo(tipo, nombre, deporte, participante, modalidad, categoriaONivel, cupos, valor, fecha);
	}

	/**
	 * Inicia un torneo (cierra inscripciones).
	 *
	 * @param idTorneo torneo
	 * @throws ElementoNoEncontradoException si no existe
	 * @throws EstadoTorneoException         si el torneo no está en un estado que permita iniciarlo
	 * @throws InscripcionTorneoException    si no tiene suficientes inscritos
	 */
	public void iniciarTorneo(String idTorneo) throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException {
		central.getTorneos().iniciarTorneo(idTorneo);
	}

	/**
	 * Finaliza un torneo.
	 *
	 * @param idTorneo torneo
	 * @throws ElementoNoEncontradoException si no existe
	 * @throws EstadoTorneoException         si el torneo no está en curso
	 */
	public void finalizarTorneo(String idTorneo) throws ElementoNoEncontradoException, EstadoTorneoException {
		central.getTorneos().finalizarTorneo(idTorneo);
	}

	/**
	 * Registra un partido jugado dentro de un torneo, con su marcador.
	 *
	 * @param idTorneo        torneo
	 * @param idParticipante1 primer participante
	 * @param idParticipante2 segundo participante
	 * @param fecha           fecha y hora
	 * @param puntuacion1     puntos del primero
	 * @param puntuacion2     puntos del segundo
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws EstadoTorneoException         si el torneo no está en curso
	 * @throws InscripcionTorneoException    si algún participante no está inscrito
	 * @throws ValorInvalidoException        si el marcador no es válido
	 */
	public void registrarPartidoTorneo(String idTorneo, String idParticipante1, String idParticipante2, LocalDateTime fecha,
			int puntuacion1, int puntuacion2)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ValorInvalidoException {
		central.getTorneos().registrarPartido(idTorneo, idParticipante1, idParticipante2, fecha, puntuacion1, puntuacion2);
	}

	/**
	 * Inscribe un equipo del club en un torneo, con los usuarios que lo integran.
	 *
	 * @param idTorneo              torneo
	 * @param idEquipoClub          equipo del club
	 * @param usernamesIntegrantes  logins de los integrantes
	 * @throws ElementoNoEncontradoException si el equipo o algún usuario no existen
	 * @throws EstadoTorneoException         si el torneo no acepta inscripciones
	 * @throws InscripcionTorneoException    si el equipo no cumple las reglas del torneo
	 * @throws ElementoDuplicadoException    si ya estaba inscrito
	 * @throws CuposAgotadosException        si no quedan cupos
	 */
	public void inscribirEquipo(String idTorneo, String idEquipoClub, String[] usernamesIntegrantes)
			throws ElementoNoEncontradoException, EstadoTorneoException, InscripcionTorneoException, ElementoDuplicadoException,
			CuposAgotadosException {
		Equipo equipo = central.getEquipos().getEquipo(idEquipoClub);
		if (equipo == null) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipoClub);
		}
		// Arreglo de usuarios del mismo tamaño (aquí se usa el nombre completo usuarios.Usuario, que es la misma clase importada).
		usuarios.Usuario[] integrantes = new usuarios.Usuario[usernamesIntegrantes.length];
		// Convierte cada login en su objeto Usuario; si alguno no existe se detiene con una excepción.
		for (int i = 0; i < usernamesIntegrantes.length; i++) {
			integrantes[i] = central.getUsuarios().getUsuario(usernamesIntegrantes[i]);
			if (integrantes[i] == null) {
				throw new ElementoNoEncontradoException("No existe el usuario " + usernamesIntegrantes[i]);
			}
		}
		central.getTorneos().inscribirEquipo(idTorneo, equipo, integrantes);
	}

	/**
	 * Registra las posiciones finales de un torneo (en orden: primero, segundo...) y entrega los premios.
	 *
	 * @param idTorneo         torneo
	 * @param idsParticipantes ids de los participantes en orden de llegada
	 * @throws ElementoNoEncontradoException si el torneo no existe
	 * @throws ValorInvalidoException        si la lista no es válida
	 * @throws InscripcionTorneoException    si algún participante no está inscrito
	 * @throws EstadoTorneoException         si el torneo no está en un estado que lo permita
	 */
	public void registrarPosicionesTorneo(String idTorneo, String[] idsParticipantes)
			throws ElementoNoEncontradoException, ValorInvalidoException, InscripcionTorneoException, EstadoTorneoException {
		central.getTorneos().registrarPosiciones(idTorneo, idsParticipantes);
	}

	/**
	 * Datos de la gráfica de resultados (victorias, derrotas, empates) de un jugador o de un equipo.
	 *
	 * @param sujeto          "jugador" para un jugador; cualquier otro valor se trata como equipo
	 * @param id              id del jugador o del equipo
	 * @param inicio          primer día del rango
	 * @param fin             último día del rango
	 * @param tipoCompetencia tipo de partido o "todos"
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException        si las fechas no son válidas
	 * @throws ElementoNoEncontradoException si el jugador o el equipo no existen
	 */
	public DatosGrafica obtenerGraficaResultados(String sujeto, String id, LocalDate inicio, LocalDate fin, String tipoCompetencia)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		CentralGraficas graficas = central.getGraficas();
		// "jugador".equalsIgnoreCase(sujeto) no falla aunque sujeto sea null.
		if ("jugador".equalsIgnoreCase(sujeto)) {
			return graficas.calcularResultadosJugador(id, inicio, fin, tipoCompetencia);
		}
		return graficas.calcularResultadosEquipo(id, inicio, fin, tipoCompetencia);
	}

	/**
	 * Datos de la gráfica de una estadística por jugador de un equipo.
	 *
	 * @param idEquipo        equipo
	 * @param estadistica     nombre de la estadística
	 * @param inicio          primer día del rango
	 * @param fin             último día del rango
	 * @param tipoCompetencia tipo de partido o "todos"
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException        si las fechas o la estadística no son válidas
	 * @throws ElementoNoEncontradoException si el equipo no existe
	 */
	public DatosGrafica obtenerGraficaEstadisticaEquipo(String idEquipo, String estadistica, LocalDate inicio, LocalDate fin,
			String tipoCompetencia) throws ValorInvalidoException, ElementoNoEncontradoException {
		CentralGraficas graficas = central.getGraficas();
		return graficas.calcularEstadisticaEquipo(idEquipo, estadistica, inicio, fin, tipoCompetencia);
	}

	/**
	 * Datos de la gráfica de ingresos por rubro en el bloque de 5 días que empieza en {@code inicio}.
	 *
	 * @param inicio primer día del bloque
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException si la fecha es null
	 */
	public DatosGrafica obtenerGraficaIngresos(LocalDate inicio) throws ValorInvalidoException {
		CentralGraficas graficas = central.getGraficas();
		return graficas.calcularIngresosPorRubro(inicio);
	}

	/**
	 * Datos de la gráfica de evolución semanal del ELO de un jugador individual.
	 *
	 * @param idJugador jugador
	 * @param inicio    primer día del rango
	 * @param fin       último día del rango
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException        si las fechas no son válidas o el jugador no es individual
	 * @throws ElementoNoEncontradoException si el jugador no existe
	 */
	public DatosGrafica obtenerGraficaElo(String idJugador, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		CentralGraficas graficas = central.getGraficas();
		return graficas.calcularEvolucionElo(idJugador, inicio, fin);
	}

	/**
	 * Datos de la gráfica de asistencia semanal a entrenamientos de un equipo.
	 *
	 * @param idEquipo equipo
	 * @param inicio   primer día del rango
	 * @param fin      último día del rango
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException        si las fechas no son válidas
	 * @throws ElementoNoEncontradoException si el equipo no existe
	 */
	public DatosGrafica obtenerGraficaAsistencia(String idEquipo, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		CentralGraficas graficas = central.getGraficas();
		return graficas.calcularAsistenciaSemanal(idEquipo, inicio, fin);
	}

	/**
	 * Datos de la gráfica de finanzas de los torneos que cumplen los filtros.
	 *
	 * @param deporte    deporte o "todos"
	 * @param tipoTorneo "competitivo", "recreativo" o "todos"
	 * @param inicio     primer día del rango
	 * @param fin        último día del rango
	 * @return los datos de la gráfica
	 * @throws ValorInvalidoException si las fechas no son válidas
	 */
	public DatosGrafica obtenerGraficaFinanzasTorneos(String deporte, String tipoTorneo, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException {
		CentralGraficas graficas = central.getGraficas();
		return graficas.calcularGraficaFinanzasTorneos(deporte, tipoTorneo, inicio, fin);
	}

	/**
	 * Opciones para la lista desplegable de equipos (todos los equipos).
	 *
	 * @return textos con el formato "id · nombre"
	 */
	public String[] getOpcionesEquipos() {
		List<String> opciones = new ArrayList<>();
		for (Equipo equipo : central.getEquipos().getEquipos()) {
			opciones.add(equipo.getIdEquipo() + " · " + equipo.getNombre());
		}
		// toArray(new String[0]) convierte la lista en un arreglo de String del tamaño justo.
		return opciones.toArray(new String[0]);
	}

	/**
	 * Opciones de equipos filtradas por deporte. Es una <b>sobrecarga</b> de {@link #getOpcionesEquipos()}.
	 *
	 * @param deporte deporte o "todos"
	 * @return textos con el formato "id · nombre"
	 */
	public String[] getOpcionesEquipos(String deporte) {
		List<String> opciones = new ArrayList<>();
		// La central de gráficas devuelve los ids de los equipos del deporte; con cada id se busca el nombre.
		for (String idEquipo : central.getGraficas().getEquiposDeDeporte(deporte)) {
			Equipo equipo = central.getEquipos().getEquipo(idEquipo);
			opciones.add(idEquipo + " · " + equipo.getNombre());
		}
		return opciones.toArray(new String[0]);
	}

	/**
	 * Opciones de jugadores individuales (los que tienen ELO) para la gráfica de ELO.
	 *
	 * @return textos con el formato "id · login"
	 */
	public String[] getOpcionesJugadoresIndividuales() {
		List<String> opciones = new ArrayList<>();
		for (Jugador jugador : central.getJugadores().getJugadores()) {
			// instanceof sin variable: solo interesa saber si es individual; además debe tener un usuario dueño.
			if (jugador instanceof JugadorIndividual && jugador.getUsuario() != null) {
				opciones.add(jugador.getIdJugador() + " · " + jugador.getUsuario().getUsername());
			}
		}
		return opciones.toArray(new String[0]);
	}

	/**
	 * Opciones de deportes para los filtros: "todos" seguido de cada deporte que aparece en equipos, jugadores
	 * individuales o torneos, sin repetir y en orden alfabético.
	 *
	 * @return los deportes, con "todos" en primer lugar
	 */
	public String[] getOpcionesDeportes() {
		// TreeSet no admite repetidos y mantiene orden; String.CASE_INSENSITIVE_ORDER hace que "Tenis" y "tenis" cuenten como el mismo.
		TreeSet<String> deportes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		// Deportes de los equipos.
		for (Equipo equipo : central.getEquipos().getEquipos()) {
			deportes.add(equipo.getDeporte());
		}
		// Disciplinas de los jugadores individuales.
		for (Jugador jugador : central.getJugadores().getJugadores()) {
			if (jugador instanceof JugadorIndividual individual) {
				deportes.add(individual.getDisciplina());
			}
		}
		// Deportes de los torneos.
		for (Torneo torneo : central.getTorneos().getTorneos()) {
			deportes.add(torneo.getDeporte());
		}
		// "todos" va primero y después los deportes ordenados.
		List<String> opciones = new ArrayList<>();
		opciones.add("todos");
		opciones.addAll(deportes);
		return opciones.toArray(new String[0]);
	}

	/**
	 * Opciones fijas para el filtro de tipo de competencia de las gráficas.
	 *
	 * @return "todos" y los tipos que devuelven las subclases de Partido
	 */
	public String[] getOpcionesTiposCompetencia() {
		// Arreglo literal creado con new String[] { ... }.
		return new String[] { "todos", "interno", "competencia", "torneo", "práctica" };
	}

	/**
	 * Opciones de estadísticas que se pueden graficar para un deporte.
	 *
	 * @param deporte deporte
	 * @return nombres de las estadísticas de ese deporte
	 */
	public String[] getOpcionesEstadisticas(String deporte) {
		return central.getGraficas().getEstadisticasDeDeporte(deporte);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return siempre "Administrador"
	 */
	@Override
	public String getRol() {
		return "Administrador";
	}
}

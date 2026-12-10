// Paquete de las gráficas: calcula los datos que luego dibuja la interfaz con JFreeChart.
package graficas;

// DayOfWeek (java.time) es un enum con los días de la semana (MONDAY, TUESDAY...).
import java.time.DayOfWeek;
// LocalDate (java.time) representa una fecha sin hora; es inmutable: plusDays/minusDays devuelven una fecha nueva.
import java.time.LocalDate;
// DateTimeFormatter convierte fechas en texto con un patrón (por ejemplo "MM-dd" → "03-15").
import java.time.format.DateTimeFormatter;
// ArrayList: lista que crece según se agregan elementos.
import java.util.ArrayList;
// Arrays: utilidades para arreglos, como asList.
import java.util.Arrays;
// List: interfaz de colección ordenada.
import java.util.List;

// Clases del modelo de las que se leen los datos para las gráficas.
import controladores.CentralClubSeneca;
import entrenamientos.CentralSesionesEntrenamiento;
import entrenamientos.SesionEntrenamiento;
import equipos.CentralEquipos;
import equipos.Equipo;
import estadisticas.Estadistica;
// Excepciones propias que se lanzan cuando los filtros no son válidos o algo no existe.
import excepciones.ElementoNoEncontradoException;
import excepciones.ValorInvalidoException;
import jugadores.CentralJugadores;
import jugadores.Jugador;
import jugadores.JugadorIndividual;
import partidos.Partido;
import partidos.Partidos;
import tiendas.Cafeteria;
import tiendas.PagoMensualidad;
import tiendas.Tienda;
import tiendas.Venta;
import tiendas.VentaCafeteria;
import tiendas.VentaTienda;
import torneos.CentralTorneos;
import torneos.Torneo;
import torneos.TorneoCompetitivo;

/**
 * Calcula los datos de las seis gráficas del administrador: resultados de un equipo o de un jugador, una
 * estadística por jugador de un equipo, ingresos por rubro, evolución del ELO, asistencia semanal y finanzas de
 * los torneos.
 * <p>
 * Cómo trabaja: cada método recibe filtros (equipo o jugador, deporte, tipo de competencia, tipo de torneo y un
 * rango de fechas {@code inicio..fin}, ambos incluidos), recorre los datos del modelo, cuenta o suma lo que
 * cumple los filtros y devuelve un {@link DatosGrafica} con categorías (eje X) y series de valores. Si no hay
 * datos, devuelve un {@code DatosGrafica} sin categorías ({@link DatosGrafica#estaVacia()} es {@code true}).
 * Las fechas se manejan con {@code java.time}: {@link LocalDate#isBefore}, {@link LocalDate#isAfter},
 * {@link LocalDate#plusDays} y {@link DayOfWeek} para agrupar por semanas que empiezan en lunes.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b> (lógica de cálculo). {@link CentralClubSeneca} la crea y
 * {@code ControladorAdministrador} la usa en sus métodos {@code obtenerGrafica...}; la interfaz nunca la llama
 * directamente. No sabe nada de JFreeChart: solo produce datos.
 * <p>
 * Conceptos de POO: <b>asociación</b> con {@link CentralClubSeneca} (guarda una referencia al club para leer sus
 * centrales) y <b>polimorfismo</b> (por ejemplo, {@code partido.getTipoCompetencia()} responde distinto según la
 * subclase de {@link Partido}).
 */
public class CentralGraficas {

	/** Club del que se leen todos los datos (partidos, equipos, ventas, torneos...). */
	private CentralClubSeneca club;

	/**
	 * Crea la central de gráficas asociada a un club.
	 *
	 * @param club club del que se leerán los datos
	 */
	public CentralGraficas(CentralClubSeneca club) {
		this.club = club;
	}

	/**
	 * Cuenta las victorias, derrotas y empates de un equipo en un rango de fechas.
	 *
	 * @param idEquipo        equipo consultado
	 * @param inicio          primer día del rango (incluido)
	 * @param fin             último día del rango (incluido)
	 * @param tipoCompetencia "interno", "competencia", "torneo", "práctica"; null, vacío o "todos" no filtra
	 * @return una gráfica con las categorías Victorias, Derrotas y Empates y la serie "Partidos"; vacía si no hubo partidos con resultado
	 * @throws ValorInvalidoException        si falta alguna fecha o el inicio es posterior al fin
	 * @throws ElementoNoEncontradoException si el equipo no existe
	 */
	public DatosGrafica calcularResultadosEquipo(String idEquipo, LocalDate inicio, LocalDate fin, String tipoCompetencia)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		// Valida el rango de fechas (lanza ValorInvalidoException si no es válido).
		verificarFiltros(inicio, fin);
		// Busca el equipo; null si no existe.
		CentralEquipos equipos = club.getEquipos();
		Equipo equipo = equipos.getEquipo(idEquipo);
		if (equipo == null) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipo);
		}
		// Filtro por fecha: la central de partidos devuelve solo los partidos jugados entre inicio y fin (incluidos), ordenados por fecha.
		Partidos partidos = club.getPartidos();
		List<Partido> lista = partidos.getPartidosEntre(inicio, fin);
		// Contadores de cada resultado.
		int victorias = 0;
		int derrotas = 0;
		int empates = 0;
		for (Partido partido : lista) {
			// Tipo del partido; cada subclase de Partido devuelve el suyo (polimorfismo).
			String tipo = partido.getTipoCompetencia();
			// Filtro por tipo de competencia: sin filtro ("todos", null o vacío) pasan todos; si no, debe coincidir sin importar mayúsculas.
			if (tipoCompetencia == null || tipoCompetencia.isBlank() || tipoCompetencia.equalsIgnoreCase("todos")
					|| tipoCompetencia.equalsIgnoreCase(tipo)) {
				// El partido dice cómo le fue al equipo: "victoria", "derrota", "empate" o null si el equipo no jugó o el partido no está cerrado.
				String resultado = partido.getResultadoParaEquipo(idEquipo);
				// Se escribe "victoria".equals(resultado) (y no al revés) para que un resultado null no provoque NullPointerException.
				if ("victoria".equals(resultado)) {
					victorias++;
				} else if ("derrota".equals(resultado)) {
					derrotas++;
				} else if ("empate".equals(resultado)) {
					empates++;
				}
			}
		}
		// Crea la gráfica con título, eje X y eje Y; al concatenar las fechas se usa LocalDate.toString (formato AAAA-MM-DD).
		DatosGrafica datos = new DatosGrafica("Resultados de " + equipo.getNombre() + " (" + inicio + " a " + fin + ")", "Resultado",
				"Partidos");
		// Solo se agregan datos si hubo al menos un partido con resultado; si no, la gráfica queda vacía.
		if (victorias + derrotas + empates > 0) {
			// Dos arreglos paralelos: la etiqueta y la cantidad en la misma posición.
			String[] resultados = { "Victorias", "Derrotas", "Empates" };
			int[] cantidades = { victorias, derrotas, empates };
			for (int i = 0; i < resultados.length; i++) {
				// Cada resultado es una categoría del eje X con su valor en la serie "Partidos".
				datos.agregarCategoria(resultados[i]);
				datos.agregarValor("Partidos", cantidades[i]);
			}
		}
		return datos;
	}

	/**
	 * Cuenta las victorias, derrotas y empates de un jugador en un rango de fechas.
	 *
	 * @param idJugador       jugador consultado
	 * @param inicio          primer día del rango (incluido)
	 * @param fin             último día del rango (incluido)
	 * @param tipoCompetencia tipo de partido; null, vacío o "todos" no filtra
	 * @return una gráfica con Victorias, Derrotas y Empates; vacía si el jugador no tuvo partidos con resultado
	 * @throws ValorInvalidoException        si falta alguna fecha o el inicio es posterior al fin
	 * @throws ElementoNoEncontradoException si el jugador no existe
	 */
	public DatosGrafica calcularResultadosJugador(String idJugador, LocalDate inicio, LocalDate fin, String tipoCompetencia)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		// Valida el rango de fechas.
		verificarFiltros(inicio, fin);
		// Busca al jugador; null si no existe.
		CentralJugadores jugadores = club.getJugadores();
		Jugador jugador = jugadores.getJugadorPorId(idJugador);
		if (jugador == null) {
			throw new ElementoNoEncontradoException("No existe el jugador " + idJugador);
		}
		// Partidos dentro del rango de fechas.
		Partidos partidos = club.getPartidos();
		List<Partido> lista = partidos.getPartidosEntre(inicio, fin);
		// Contadores de cada resultado.
		int victorias = 0;
		int derrotas = 0;
		int empates = 0;
		for (Partido partido : lista) {
			String tipo = partido.getTipoCompetencia();
			// Mismo filtro por tipo de competencia que en calcularResultadosEquipo.
			if (tipoCompetencia == null || tipoCompetencia.isBlank() || tipoCompetencia.equalsIgnoreCase("todos")
					|| tipoCompetencia.equalsIgnoreCase(tipo)) {
				// Resultado del partido desde el punto de vista del jugador (null si no jugó o no está cerrado).
				String resultado = partido.getResultadoParaJugador(jugador);
				if ("victoria".equals(resultado)) {
					victorias++;
				} else if ("derrota".equals(resultado)) {
					derrotas++;
				} else if ("empate".equals(resultado)) {
					empates++;
				}
			}
		}
		// Nombre a mostrar: el login del usuario dueño del jugador, o el id si el jugador no tiene usuario (por ejemplo, el anónimo).
		String nombre = jugador.getUsuario() == null ? idJugador : jugador.getUsuario().getUsername();
		DatosGrafica datos = new DatosGrafica("Resultados de " + nombre + " (" + inicio + " a " + fin + ")", "Resultado", "Partidos");
		// Igual que para equipos: solo se llenan datos si hubo resultados.
		if (victorias + derrotas + empates > 0) {
			String[] resultados = { "Victorias", "Derrotas", "Empates" };
			int[] cantidades = { victorias, derrotas, empates };
			for (int i = 0; i < resultados.length; i++) {
				datos.agregarCategoria(resultados[i]);
				datos.agregarValor("Partidos", cantidades[i]);
			}
		}
		return datos;
	}

	/**
	 * Suma, para cada jugador de un equipo, una estadística (por ejemplo goles) en los partidos de un rango de fechas.
	 *
	 * @param idEquipo          equipo consultado
	 * @param nombreEstadistica estadística a sumar; debe existir para el deporte del equipo
	 * @param inicio            primer día del rango (incluido)
	 * @param fin               último día del rango (incluido)
	 * @param tipoCompetencia   tipo de partido; null, vacío o "todos" no filtra
	 * @return una gráfica con un jugador por categoría y la estadística como serie; vacía si ningún jugador del equipo tiene registros
	 * @throws ValorInvalidoException        si las fechas no son válidas o la estadística no existe para ese deporte
	 * @throws ElementoNoEncontradoException si el equipo no existe
	 */
	public DatosGrafica calcularEstadisticaEquipo(String idEquipo, String nombreEstadistica, LocalDate inicio, LocalDate fin,
			String tipoCompetencia) throws ValorInvalidoException, ElementoNoEncontradoException {
		// Valida el rango de fechas.
		verificarFiltros(inicio, fin);
		// Busca el equipo.
		CentralEquipos equipos = club.getEquipos();
		Equipo equipo = equipos.getEquipo(idEquipo);
		if (equipo == null) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipo);
		}
		// Nombres de las estadísticas válidas para el deporte del equipo (por ejemplo, en fútbol: goles, asistencias...).
		String deporte = equipo.getDeporte();
		String[] nombres = getEstadisticasDeDeporte(deporte);
		// Arrays.asList(nombres).contains(...) comprueba si el nombre pedido está en el arreglo.
		if (nombreEstadistica == null || !Arrays.asList(nombres).contains(nombreEstadistica)) {
			throw new ValorInvalidoException("La estadística " + nombreEstadistica + " no existe para el deporte " + deporte);
		}
		// Ids de los jugadores del equipo; cada uno será una categoría del eje X.
		String[] ids = equipo.getJugadoresIds();
		DatosGrafica datos = new DatosGrafica(nombreEstadistica + " por jugador · " + equipo.getNombre(), "Jugador", nombreEstadistica);
		// Primera pasada: averigua si algún jugador del equipo tiene estadísticas en los partidos filtrados.
		boolean hayRegistros = false;
		for (Partido partido : club.getPartidos().getPartidosEntre(inicio, fin)) {
			String tipo = partido.getTipoCompetencia();
			// Filtro por tipo de competencia.
			if (tipoCompetencia == null || tipoCompetencia.isBlank() || tipoCompetencia.equalsIgnoreCase("todos")
					|| tipoCompetencia.equalsIgnoreCase(tipo)) {
				for (Estadistica estadistica : partido.getEstadisticas()) {
					// En las estadísticas de partido, getUsuarioUsername guarda el id del jugador; se busca entre los del equipo.
					if (Arrays.asList(ids).contains(estadistica.getUsuarioUsername())) {
						hayRegistros = true;
					}
				}
			}
		}
		// Sin registros se devuelve la gráfica vacía (en vez de barras en cero).
		if (!hayRegistros) {
			return datos;
		}
		// Segunda pasada: para cada jugador, la central de partidos suma la estadística con los mismos filtros.
		for (String idJugador : ids) {
			int total = club.getPartidos().sumarEstadistica(idJugador, nombreEstadistica, inicio, fin, tipoCompetencia);
			datos.agregarCategoria(idJugador);
			datos.agregarValor(nombreEstadistica, total);
		}
		return datos;
	}

	/**
	 * Devuelve los ids de los equipos de un deporte (o de todos), para llenar las listas desplegables de la interfaz.
	 *
	 * @param deporte deporte; null, vacío o "todos" devuelve todos los equipos
	 * @return arreglo con los ids de los equipos
	 */
	public String[] getEquiposDeDeporte(String deporte) {
		CentralEquipos equipos = club.getEquipos();
		// Ternario: sin filtro se usan todos los equipos; con filtro, solo los de ese deporte.
		List<Equipo> lista = deporte == null || deporte.isBlank() || deporte.equalsIgnoreCase("todos") ? equipos.getEquipos()
				: equipos.getEquiposPorDeporte(deporte);
		// Arreglo del mismo tamaño que la lista (size devuelve el número de elementos).
		String[] ids = new String[lista.size()];
		// Copia el id de cada equipo en su posición (get(i) devuelve el elemento i de la lista).
		for (int i = 0; i < lista.size(); i++) {
			ids[i] = lista.get(i).getIdEquipo();
		}
		return ids;
	}

	/**
	 * Devuelve los nombres de las estadísticas que se registran en un deporte.
	 *
	 * @param deporte deporte (si es null se trata como "", y el modelo usa entonces las estadísticas de fútbol)
	 * @return arreglo con los nombres de las estadísticas
	 */
	public String[] getEstadisticasDeDeporte(String deporte) {
		// Estadistica.crear es un método de fábrica: crea la subclase de Estadistica del deporte (sin usuario),
		// y a esa estadística "de muestra" se le piden los nombres de sus valores.
		return Estadistica.crear(deporte == null ? "" : deporte, "").getNombresEstadisticas();
	}

	/**
	 * Suma los ingresos netos (sin impuestos) de la tienda, la cafetería y las mensualidades en un bloque de
	 * 5 días que empieza en {@code inicio}.
	 *
	 * @param inicio primer día del bloque; el último es {@code inicio + 4 días}
	 * @return una gráfica con las categorías Tienda, Cafetería y Mensualidades; vacía si no hubo ventas ni pagos
	 * @throws ValorInvalidoException si {@code inicio} es null
	 */
	public DatosGrafica calcularIngresosPorRubro(LocalDate inicio) throws ValorInvalidoException {
		// plusDays(4) devuelve una fecha nueva 4 días después (LocalDate es inmutable); si inicio es null, fin también.
		LocalDate fin = inicio == null ? null : inicio.plusDays(4);
		// Con inicio null, la validación lanza ValorInvalidoException.
		verificarFiltros(inicio, fin);
		// Ventas de la tienda en el rango y su suma de ingresos sin impuestos.
		Tienda tienda = club.getTienda();
		List<VentaTienda> ventasTienda = tienda.getVentasEntre(inicio, fin);
		double sumaTienda = 0;
		// Se recorre como Venta (superclase): calcularIngresoSinImpuestos está definido en Venta.
		for (Venta venta : ventasTienda) {
			sumaTienda += venta.calcularIngresoSinImpuestos();
		}
		// Lo mismo para la cafetería.
		Cafeteria cafeteria = club.getCafeteria();
		List<VentaCafeteria> ventasCafeteria = cafeteria.getVentasEntre(inicio, fin);
		double sumaCafeteria = 0;
		for (Venta venta : ventasCafeteria) {
			sumaCafeteria += venta.calcularIngresoSinImpuestos();
		}
		// Las mensualidades se filtran aquí mismo por fecha.
		List<PagoMensualidad> pagos = club.getMensualidades();
		double sumaMensualidades = 0;
		boolean hayPagos = false;
		for (PagoMensualidad pago : pagos) {
			LocalDate fecha = pago.getFecha();
			// "No es antes de inicio y no es después de fin" equivale a inicio <= fecha <= fin (ambos extremos incluidos).
			if (!fecha.isBefore(inicio) && !fecha.isAfter(fin)) {
				sumaMensualidades += pago.calcularIngresoSinImpuestos();
				hayPagos = true;
			}
		}
		DatosGrafica datos = new DatosGrafica("Ingresos netos de " + inicio + " a " + fin, "Rubro", "Ingresos netos");
		// Si no hubo ningún movimiento en el bloque, se devuelve la gráfica vacía.
		if (ventasTienda.isEmpty() && ventasCafeteria.isEmpty() && !hayPagos) {
			return datos;
		}
		// Arreglos paralelos: rubro y suma en la misma posición.
		String[] rubros = { "Tienda", "Cafetería", "Mensualidades" };
		double[] sumas = { sumaTienda, sumaCafeteria, sumaMensualidades };
		for (int i = 0; i < rubros.length; i++) {
			datos.agregarCategoria(rubros[i]);
			datos.agregarValor("Ingresos netos", sumas[i]);
		}
		return datos;
	}

	/**
	 * Muestra cómo cambió el ELO de un jugador individual semana a semana.
	 *
	 * @param idJugador jugador consultado; debe ser de disciplina individual
	 * @param inicio    primer día del rango (se toma desde el lunes de esa semana)
	 * @param fin       último día del rango
	 * @return una gráfica con una categoría por semana (formato MM-dd del lunes) y el ELO al final de cada semana
	 * @throws ValorInvalidoException        si las fechas no son válidas o el jugador no es individual
	 * @throws ElementoNoEncontradoException si el jugador no existe
	 */
	public DatosGrafica calcularEvolucionElo(String idJugador, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		// Valida el rango de fechas.
		verificarFiltros(inicio, fin);
		// Busca al jugador.
		CentralJugadores jugadores = club.getJugadores();
		Jugador jugador = jugadores.getJugadorPorId(idJugador);
		if (jugador == null) {
			throw new ElementoNoEncontradoException("No existe el jugador " + idJugador);
		}
		// Solo los jugadores individuales tienen ELO; el pattern matching deja la variable "individual" ya convertida.
		if (!(jugador instanceof JugadorIndividual individual)) {
			throw new ValorInvalidoException("El jugador " + idJugador + " no es de disciplina individual");
		}
		// Lista de los lunes de cada semana del rango.
		List<LocalDate> semanas = getSemanas(inicio, fin);
		// Nombre a mostrar: login del usuario o el id si no tiene usuario.
		String nombre = jugador.getUsuario() == null ? idJugador : jugador.getUsuario().getUsername();
		DatosGrafica datos = new DatosGrafica("Evolución del ELO de " + nombre, "Semana", "ELO");
		// DateTimeFormatter.ofPattern crea un formato de fecha: MM = mes con dos dígitos, dd = día con dos dígitos.
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("MM-dd");
		for (LocalDate semana : semanas) {
			// El domingo de esa semana es el lunes + 6 días.
			LocalDate finDeSemana = semana.plusDays(6);
			// ELO que tenía el jugador al cierre de la semana (último cambio registrado hasta esa fecha).
			float elo = individual.getEloAl(finDeSemana);
			// format convierte la fecha en texto con el patrón; ese texto es la categoría del eje X.
			datos.agregarCategoria(semana.format(formato));
			// La serie se llama como el id del jugador.
			datos.agregarValor(idJugador, elo);
		}
		return datos;
	}

	/**
	 * Calcula el porcentaje de asistencia semanal a los entrenamientos de un equipo.
	 *
	 * @param idEquipo equipo consultado
	 * @param inicio   primer día del rango (se toma desde el lunes de esa semana)
	 * @param fin      último día del rango
	 * @return una gráfica con una categoría por semana y el porcentaje de asistencia; vacía si no hay registros de asistencia
	 * @throws ValorInvalidoException        si las fechas no son válidas
	 * @throws ElementoNoEncontradoException si el equipo no existe
	 */
	public DatosGrafica calcularAsistenciaSemanal(String idEquipo, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException, ElementoNoEncontradoException {
		// Valida el rango de fechas.
		verificarFiltros(inicio, fin);
		// Busca el equipo.
		CentralEquipos equipos = club.getEquipos();
		Equipo equipo = equipos.getEquipo(idEquipo);
		if (equipo == null) {
			throw new ElementoNoEncontradoException("No existe el equipo " + idEquipo);
		}
		// Lunes de cada semana del rango.
		List<LocalDate> semanas = getSemanas(inicio, fin);
		// Filtro por equipo y fecha: sesiones de entrenamiento a las que fue convocado este equipo dentro del rango.
		CentralSesionesEntrenamiento centralSesiones = club.getSesionesEntrenamiento();
		List<SesionEntrenamiento> sesiones = centralSesiones.getSesionesDeEquipo(idEquipo, inicio, fin);
		DatosGrafica datos = new DatosGrafica("Asistencia semanal · " + equipo.getNombre(), "Semana", "Asistencia (%)");
		// Cuenta cuántos registros de asistencia hay en total; si no hay ninguno, la gráfica queda vacía.
		int totalRegistros = 0;
		for (SesionEntrenamiento sesion : sesiones) {
			totalRegistros += sesion.contarRegistros();
		}
		if (totalRegistros == 0) {
			return datos;
		}
		// Formato MM-dd para las etiquetas de las semanas.
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("MM-dd");
		// Agrupación por semana: para cada lunes se suman las sesiones de ese lunes al domingo.
		for (LocalDate semana : semanas) {
			int asistentes = 0;
			int registros = 0;
			for (SesionEntrenamiento sesion : sesiones) {
				LocalDate fecha = sesion.getFecha();
				// La sesión cae en la semana si lunes <= fecha <= lunes + 6 días.
				if (!fecha.isBefore(semana) && !fecha.isAfter(semana.plusDays(6))) {
					// contarAsistentes cuenta "asistió" y "llegó tarde"; contarRegistros cuenta todos los registros.
					asistentes += sesion.contarAsistentes();
					registros += sesion.contarRegistros();
				}
			}
			// Porcentaje; se multiplica por 100.0 (double) para no hacer división entera. Ternario para no dividir entre cero.
			double porcentaje = registros == 0 ? 0 : asistentes * 100.0 / registros;
			datos.agregarCategoria(semana.format(formato));
			datos.agregarValor("Asistencia (%)", porcentaje);
		}
		return datos;
	}

	/**
	 * Calcula el resumen financiero de cada torneo que cumple los filtros.
	 *
	 * @param deporte    deporte del torneo; null, vacío o "todos" no filtra
	 * @param tipoTorneo "competitivo" o "recreativo"; null, vacío o "todos" no filtra
	 * @param inicio     primer día del rango (incluido) para la fecha del torneo y de las ventas con bono
	 * @param fin        último día del rango (incluido)
	 * @return la lista de {@link FinanzasTorneo}, una por torneo que pasa los filtros (puede estar vacía)
	 * @throws ValorInvalidoException si las fechas no son válidas
	 */
	public List<FinanzasTorneo> calcularFinanzasTorneos(String deporte, String tipoTorneo, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException {
		// Valida el rango de fechas.
		verificarFiltros(inicio, fin);
		// Todos los torneos del club.
		CentralTorneos centralTorneos = club.getTorneos();
		List<Torneo> torneos = centralTorneos.getTorneos();
		// Ventas de la tienda y de la cafetería en el rango: allí se buscan los descuentos hechos con bonos.
		Tienda tienda = club.getTienda();
		List<VentaTienda> ventasTienda = tienda.getVentasEntre(inicio, fin);
		Cafeteria cafeteria = club.getCafeteria();
		List<VentaCafeteria> ventasCafeteria = cafeteria.getVentasEntre(inicio, fin);
		// Une las dos listas en una sola List<Venta> (ambas son subclases de Venta): primero copia una y luego addAll la otra.
		List<Venta> ventas = new ArrayList<>(ventasTienda);
		ventas.addAll(ventasCafeteria);
		// Lista resultado.
		List<FinanzasTorneo> finanzas = new ArrayList<>();
		for (Torneo torneo : torneos) {
			String deporteTorneo = torneo.getDeporte();
			LocalDate fecha = torneo.getFecha();
			// instanceof sin variable: solo pregunta el tipo para clasificar el torneo como competitivo o recreativo.
			String tipo = torneo instanceof TorneoCompetitivo ? "competitivo" : "recreativo";
			// Filtro por deporte (sin filtro si es null, vacío o "todos").
			boolean cumpleDeporte = deporte == null || deporte.isBlank() || deporte.equalsIgnoreCase("todos")
					|| deporte.equalsIgnoreCase(deporteTorneo);
			// Filtro por tipo de torneo.
			boolean cumpleTipo = tipoTorneo == null || tipoTorneo.isBlank() || tipoTorneo.equalsIgnoreCase("todos")
					|| tipoTorneo.equalsIgnoreCase(tipo);
			// Filtro por fecha: el torneo debe tener fecha y estar dentro del rango (extremos incluidos).
			boolean cumpleFecha = fecha != null && !fecha.isBefore(inicio) && !fecha.isAfter(fin);
			if (cumpleDeporte && cumpleTipo && cumpleFecha) {
				String idTorneo = torneo.getIdTorneo();
				String nombre = torneo.getNombre();
				// Suma de las tarifas de inscripción pagadas.
				float recaudo = torneo.calcularRecaudo();
				// Suma de los premios en efectivo.
				float premiosEfectivo = torneo.calcularPremiosEfectivo();
				// Ids de los bonos de descuento que este torneo entregó como premio.
				List<String> idsBonos = torneo.getIdsBonos();
				// Suma lo que se descontó en las ventas pagadas con alguno de esos bonos.
				float descuentosBonos = 0;
				for (Venta venta : ventas) {
					String idBono = venta.getIdBono();
					// contains busca el id del bono de la venta en la lista de bonos del torneo.
					if (idBono != null && idsBonos.contains(idBono)) {
						descuentosBonos += venta.getDescuentoPorBono();
					}
				}
				// Guarda el resumen del torneo.
				finanzas.add(new FinanzasTorneo(idTorneo, nombre, recaudo, premiosEfectivo, descuentosBonos));
			}
		}
		return finanzas;
	}

	/**
	 * Convierte las finanzas de los torneos filtrados en una gráfica de barras agrupadas: un torneo por categoría y
	 * cuatro series (Recaudo, Premios en efectivo, Descuentos de bonos e Impacto neto).
	 *
	 * @param deporte    deporte del torneo; null, vacío o "todos" no filtra
	 * @param tipoTorneo "competitivo" o "recreativo"; null, vacío o "todos" no filtra
	 * @param inicio     primer día del rango (incluido)
	 * @param fin        último día del rango (incluido)
	 * @return la gráfica; vacía si ningún torneo cumple los filtros
	 * @throws ValorInvalidoException si las fechas no son válidas
	 */
	public DatosGrafica calcularGraficaFinanzasTorneos(String deporte, String tipoTorneo, LocalDate inicio, LocalDate fin)
			throws ValorInvalidoException {
		// Reutiliza el cálculo anterior (que también valida las fechas).
		List<FinanzasTorneo> finanzas = calcularFinanzasTorneos(deporte, tipoTorneo, inicio, fin);
		DatosGrafica datos = new DatosGrafica("Finanzas por torneo (" + inicio + " a " + fin + ")", "Torneo", "Pesos");
		for (FinanzasTorneo finanza : finanzas) {
			// Lee los valores del resumen.
			String nombre = finanza.getNombre();
			float recaudo = finanza.getRecaudo();
			float premios = finanza.getPremiosEfectivo();
			float descuentos = finanza.getDescuentosBonos();
			float impactoNeto = finanza.getImpactoNeto();
			// Una categoría por torneo; cada serie recibe un valor por torneo, en el mismo orden que las categorías.
			datos.agregarCategoria(nombre);
			datos.agregarValor("Recaudo", recaudo);
			datos.agregarValor("Premios en efectivo", premios);
			datos.agregarValor("Descuentos de bonos", descuentos);
			datos.agregarValor("Impacto neto", impactoNeto);
		}
		return datos;
	}

	/**
	 * Valida el rango de fechas que usan todas las gráficas.
	 *
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @throws ValorInvalidoException si alguna fecha es null o si {@code inicio} es posterior a {@code fin}
	 */
	private void verificarFiltros(LocalDate inicio, LocalDate fin) throws ValorInvalidoException {
		// Las dos fechas son obligatorias.
		if (inicio == null || fin == null) {
			throw new ValorInvalidoException("Las fechas de inicio y de fin son obligatorias");
		}
		// isAfter devuelve true si inicio cae después de fin: el rango estaría al revés.
		if (inicio.isAfter(fin)) {
			throw new ValorInvalidoException("La fecha final no puede ser anterior a la inicial");
		}
	}

	/**
	 * Devuelve el lunes de la semana a la que pertenece una fecha.
	 *
	 * @param fecha fecha cualquiera
	 * @return el lunes de esa semana (la misma fecha si ya es lunes)
	 */
	private LocalDate inicioDeSemana(LocalDate fecha) {
		LocalDate lunes = fecha;
		// getDayOfWeek devuelve el día de la semana (enum DayOfWeek); se retrocede un día hasta llegar a MONDAY.
		while (lunes.getDayOfWeek() != DayOfWeek.MONDAY) {
			// minusDays devuelve una fecha nueva un día antes (LocalDate es inmutable, por eso se reasigna).
			lunes = lunes.minusDays(1);
		}
		return lunes;
	}

	/**
	 * Arma la lista de semanas (representadas por su lunes) que cubren el rango {@code inicio..fin}.
	 *
	 * @param inicio primer día del rango
	 * @param fin    último día del rango
	 * @return los lunes desde la semana de {@code inicio} hasta la semana de {@code fin}, de 7 en 7 días
	 */
	private List<LocalDate> getSemanas(LocalDate inicio, LocalDate fin) {
		List<LocalDate> semanas = new ArrayList<>();
		// for con fechas: empieza en el lunes de la semana de inicio, sigue mientras no pase de fin y avanza 7 días cada vez.
		for (LocalDate semana = inicioDeSemana(inicio); !semana.isAfter(fin); semana = semana.plusDays(7)) {
			semanas.add(semana);
		}
		return semanas;
	}
}

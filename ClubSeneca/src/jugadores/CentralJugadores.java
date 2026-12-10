// Paquete del modelo de jugadores.
package jugadores;

// ArrayList / List: listas de resultados.
import java.util.ArrayList;
// HashMap: diccionario clave -> valor con búsqueda rápida.
import java.util.HashMap;
import java.util.List;

// Equipo del club al que se une un jugador de conjunto.
import equipos.Equipo;
// Excepciones propias (comprobadas) que describen cada regla de inscripción incumplida.
// El número de camiseta ya lo tiene otro jugador del equipo.
import excepciones.CamisetaRepetidaException;
// La edad no encaja con la categoría del equipo (o el usuario no es socio).
import excepciones.CategoriaEdadException;
// El equipo ya está lleno.
import excepciones.CupoEquipoExcedidoException;
// No existe el jugador buscado.
import excepciones.ElementoNoEncontradoException;
// El equipo no es de ese deporte, o el usuario ya juega ese deporte.
import excepciones.EquipoPorDeporteException;
// Un valor no es válido (p. ej. un nivel inexistente).
import excepciones.ValorInvalidoException;
// Socio: solo los socios pueden jugar en equipos de conjunto.
import usuarios.Socio;
import usuarios.Usuario;

/**
 * Registro central de todos los jugadores del club y de sus reglas (capa de modelo).
 * <p>
 * Reglas que aplica:
 * <ul>
 * <li><b>Individual</b>: el nivel debe ser uno de {@link JugadorIndividual#NIVELES} y un
 * usuario solo puede tener un jugador por disciplina.</li>
 * <li><b>Conjunto</b>: el equipo debe ser del deporte indicado; solo pueden jugar
 * <b>socios</b>; un socio solo puede estar en un equipo por deporte; su edad debe
 * corresponder a la categoría ("Mayores" desde 17 años, "Sub-N" menores de N); el equipo
 * debe tener cupo y la camiseta debe estar libre.</li>
 * <li><b>ELO</b>: tras un partido de práctica se actualiza el ELO de ganadores y perdedores
 * con la fórmula clásica de ELO (factor K = 32).</li>
 * <li><b>Compatibilidad</b> de niveles entre jugadores o equipos de práctica.</li>
 * </ul>
 * Estructura de datos: un mapa de mapas, {@code username -> (idJugador -> Jugador)}, para
 * encontrar rápido todos los jugadores de un usuario. Existe además un <b>jugador anónimo</b>
 * ({@link #ID_ANONIMO}) que sustituye en el historial a los jugadores dados de baja.
 * <p>
 * Conceptos de POO: <b>polimorfismo</b> (guarda {@link Jugador} de cualquier subclase),
 * <b>pattern matching</b> con {@code instanceof}, <b>inicialización perezosa</b> del jugador
 * anónimo y <b>excepciones propias</b>.
 * <p>
 * La crea {@code CentralClubSeneca}; la usan {@code Partidos}, los controladores, los
 * equipos, torneos, las gráficas y la persistencia.
 */
public class CentralJugadores {

	/** ID fijo y reservado del jugador anónimo (public static final = constante compartida). */
	public static final String ID_ANONIMO = "JUG-ANONIMO";

	/** Mapa de mapas: username -> (idJugador -> jugador). */
	private HashMap<String, HashMap<String, Jugador>> jugadores;
	/** Jugador anónimo; se crea la primera vez que se pide (null hasta entonces). */
	private Jugador anonimo;
	/** Contador para generar IDs "JUG-1", "JUG-2"... */
	private int contador;

	/**
	 * Crea una central sin jugadores.
	 */
	public CentralJugadores() {
		jugadores = new HashMap<>();
	}

	/**
	 * Inscribe a un usuario como jugador de una disciplina individual.
	 *
	 * @param usuario usuario que se inscribe
	 * @param disciplina disciplina (tenis, pádel, tenis de mesa)
	 * @param nivel nivel declarado
	 * @param elo ELO inicial
	 * @return el jugador creado
	 * @throws EquipoPorDeporteException si el usuario ya juega esa disciplina
	 * @throws ValorInvalidoException si el nivel no es Principiante, Intermedio ni Avanzado
	 */
	public Jugador inscribirJugadorIndividual(Usuario usuario, String disciplina, String nivel, float elo)
			throws EquipoPorDeporteException, ValorInvalidoException {
		// List.contains comprueba si el nivel está en la lista de niveles válidos.
		if (!JugadorIndividual.NIVELES.contains(nivel)) {
			throw new ValorInvalidoException("El nivel debe ser Principiante, Intermedio o Avanzado");
		}
		// Un solo jugador individual por disciplina y usuario.
		if (getJugadorIndividual(usuario.getUsername(), disciplina) != null) {
			throw new EquipoPorDeporteException(usuario.getUsername() + " ya juega " + disciplina);
		}
		// Se crea con un ID nuevo y se registra.
		JugadorIndividual jugador = new JugadorIndividual(generarId(), usuario, disciplina, nivel, elo);
		agregarJugador(jugador);
		// Se devuelve como Jugador (tipo más general): un JugadorIndividual "es un" Jugador.
		return jugador;
	}

	/**
	 * Inscribe a un usuario como jugador de un equipo de conjunto.
	 *
	 * @param usuario usuario que se inscribe (debe ser un socio)
	 * @param deporte deporte del equipo
	 * @param posicion posición en el campo
	 * @param camiseta número de camiseta
	 * @param equipo equipo al que se une
	 * @return el jugador creado
	 * @throws EquipoPorDeporteException si el equipo no es de ese deporte o el socio ya juega ese deporte
	 * @throws CategoriaEdadException si no es socio o su edad no corresponde a la categoría
	 * @throws CupoEquipoExcedidoException si el equipo no tiene cupo
	 * @throws CamisetaRepetidaException si la camiseta ya está ocupada
	 */
	public Jugador inscribirJugadorConjunto(Usuario usuario, String deporte, String posicion, int camiseta, Equipo equipo)
			throws EquipoPorDeporteException, CategoriaEdadException, CupoEquipoExcedidoException, CamisetaRepetidaException {
		// Comprueba deporte, socio, un equipo por deporte, edad y cupo (lanza la excepción que toque).
		verificarValidezInscribirJugador(equipo, deporte, usuario);
		// La camiseta debe estar libre dentro del equipo.
		if (!equipo.camisetaDisponible(camiseta)) {
			throw new CamisetaRepetidaException("La camiseta " + camiseta + " ya está ocupada en " + equipo.getNombre());
		}
		JugadorConjunto jugador = new JugadorConjunto(generarId(), usuario, posicion, camiseta, equipo);
		agregarJugador(jugador);
		return jugador;
	}



	/**
	 * Comprueba todas las reglas para entrar en un equipo de conjunto, salvo la camiseta.
	 *
	 * @param equipo equipo destino
	 * @param deporte deporte indicado
	 * @param usuario usuario que se inscribe
	 * @return siempre {@code true} si no lanza excepción
	 * @throws EquipoPorDeporteException si el equipo no es de ese deporte o el socio ya juega ese deporte
	 * @throws CategoriaEdadException si el usuario no es socio o su edad no encaja con la categoría
	 * @throws CupoEquipoExcedidoException si el equipo está lleno
	 */
	private Boolean verificarValidezInscribirJugador(Equipo equipo, String deporte, Usuario usuario)
			throws EquipoPorDeporteException, CategoriaEdadException, CupoEquipoExcedidoException {
		// El equipo debe ser del deporte pedido (sin importar mayúsculas).
		if (!equipo.getDeporte().equalsIgnoreCase(deporte)) {
			throw new EquipoPorDeporteException("El equipo " + equipo.getNombre() + " no es de " + deporte);
		}
		// Pattern matching negado: si no es Socio se lanza; si lo es, "socio" queda disponible abajo.
		if (!(usuario instanceof Socio socio)) {
			throw new CategoriaEdadException("Solo los socios pueden jugar en equipos de conjunto");
		}
		// Un socio no puede tener dos jugadores del mismo deporte: se revisan los que ya tiene.
		for (String id : socio.getJugandoComo()) {
			Jugador otro = getJugadorPorId(id);
			if (otro != null && otro.getDeporte().equalsIgnoreCase(deporte)) {
				throw new EquipoPorDeporteException(socio.getNombre() + " ya juega " + deporte);
			}
		}
		// Integer.parseInt convierte el texto de la edad en número (lanzaría NumberFormatException si no lo es).
		if (!edadCorrespondeACategoria(Integer.parseInt(socio.getEdad()), equipo.getCategoria())) {
			throw new CategoriaEdadException("La edad " + socio.getEdad() + " no corresponde a la categoría " + equipo.getCategoria());
		}
		// El equipo debe tener plazas libres.
		if (!equipo.tieneCupo()) {
			throw new CupoEquipoExcedidoException("El equipo " + equipo.getNombre() + " no tiene cupo");
		}
		return true;
	}

	/**
	 * Regla de edad por categoría: "Mayores" exige 17 años o más; una categoría "Sub-N" exige
	 * ser menor de N.
	 *
	 * @param edad edad del socio
	 * @param categoria categoría del equipo
	 * @return {@code true} si la edad corresponde a la categoría
	 */
	private boolean edadCorrespondeACategoria(int edad, String categoria) {
		if (categoria.equalsIgnoreCase("Mayores")) {
			return edad >= 17;
		}
		// replaceAll("\\D", "") borra todo lo que no sea dígito (\D en expresiones regulares):
		// "Sub-15" -> "15". Integer.parseInt lo convierte en el número 15.
		return edad < Integer.parseInt(categoria.replaceAll("\\D", ""));
	}


	/**
	 * Busca el jugador individual de un usuario en una disciplina.
	 *
	 * @param username username del usuario
	 * @param disciplina disciplina buscada (sin importar mayúsculas)
	 * @return el jugador, o {@code null} si no juega esa disciplina
	 */
	public JugadorIndividual getJugadorIndividual(String username, String disciplina) {
		for (Jugador jugador : getJugadoresDeUsuario(username)) {
			// Pattern matching: solo los individuales tienen disciplina.
			if (jugador instanceof JugadorIndividual individual && individual.getDisciplina().equalsIgnoreCase(disciplina)) {
				return individual;
			}
		}
		return null;
	}

	/**
	 * Devuelve el jugador anónimo que sustituye en el historial a los jugadores dados de baja.
	 * Se crea solo la primera vez (inicialización perezosa) y después se reutiliza el mismo objeto.
	 *
	 * @return el jugador anónimo
	 */
	public Jugador getJugadorAnonimo() {
		if (anonimo == null) {
			// Es un JugadorConjunto con un Socio ficticio "anonimo" que no se registra en CentralUsuarios.
			anonimo = new JugadorConjunto(ID_ANONIMO, new Socio("anonimo", "", "Anónimo", "0"), "", 0, "", "");
		}
		return anonimo;
	}

	/**
	 * Indica si dos jugadores individuales pueden enfrentarse según su nivel.
	 *
	 * @param idJugador1 ID del primer jugador
	 * @param idJugador2 ID del segundo jugador
	 * @return resultado de {@link JugadorIndividual#esNivelCompatible(JugadorIndividual)}
	 * @throws ElementoNoEncontradoException si alguno no existe o no es individual
	 */
	public Boolean verificarNivelesCompatibles(String idJugador1, String idJugador2) throws ElementoNoEncontradoException {
		// Delegación: la regla está en el propio jugador.
		return getIndividual(idJugador1).esNivelCompatible(getIndividual(idJugador2));
	}

	/**
	 * Actualiza el ELO tras un partido emparejando ganadores y perdedores por posición
	 * (ganadores[0] con perdedores[0], etc.).
	 * <p>
	 * Fórmula ELO: el ganador suma {@code 32 * (1 - E)} y el perdedor resta lo mismo, donde
	 * {@code E} es la probabilidad esperada de que ganara el ganador. Ganar a alguien con más ELO
	 * (E pequeño) da muchos puntos; ganar a alguien más débil, pocos.
	 *
	 * @param ganadores IDs de los jugadores ganadores
	 * @param perdedores IDs de los jugadores perdedores
	 * @throws ElementoNoEncontradoException si algún ID no es un jugador individual
	 */
	public void actualizarElo(String[] ganadores, String[] perdedores) throws ElementoNoEncontradoException {
		// Math.min evita salirse del arreglo más corto si los lados tuvieran distinto tamaño.
		for (int i = 0; i < Math.min(ganadores.length, perdedores.length); i++) {
			JugadorIndividual ganador = getIndividual(ganadores[i]);
			JugadorIndividual perdedor = getIndividual(perdedores[i]);
			float eloA = ganador.getElo();
			float eloB = perdedor.getElo();
			// Probabilidad esperada (0..1) de que gane el jugador A.
			float esperado = calcularResultadoEsperado(eloA, eloB);
			// El ganador obtuvo 1 punto real; el perdedor 0. setElo también anota el historial.
			ganador.setElo(eloA + 32 * (1 - esperado));
			perdedor.setElo(eloB + 32 * (0 - (1 - esperado)));
		}
	}

	/**
	 * Probabilidad esperada de victoria de A frente a B según la fórmula ELO:
	 * {@code 1 / (1 + 10^((eloB - eloA) / 400))}.
	 *
	 * @param eloA ELO del jugador A
	 * @param eloB ELO del jugador B
	 * @return valor entre 0 y 1
	 */
	private float calcularResultadoEsperado(float eloA, float eloB) {
		// Math.pow(base, exponente) calcula la potencia y devuelve double; (float) hace el cast a float.
		return (float) (1 / (1 + Math.pow(10, (eloB - eloA) / 400)));
	}

	/**
	 * Comprueba que cada jugador de un lado sea compatible en nivel con cada jugador del otro.
	 *
	 * @param equipo1 IDs del primer lado
	 * @param equipo2 IDs del segundo lado
	 * @return {@code true} si todos los pares son compatibles
	 * @throws ElementoNoEncontradoException si algún ID no es un jugador individual
	 */
	public Boolean verificarNivelesEquipos(String[] equipo1, String[] equipo2) throws ElementoNoEncontradoException {
		// Doble bucle anidado: se prueban todas las parejas (id1, id2).
		for (String id1 : equipo1) {
			for (String id2 : equipo2) {
				// Basta una pareja incompatible para rechazar el partido.
				if (!verificarNivelesCompatibles(id1, id2)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Busca un jugador individual por ID.
	 *
	 * @param idJugador ID buscado
	 * @return el jugador individual
	 * @throws ElementoNoEncontradoException si no existe o es de conjunto
	 */
	private JugadorIndividual getIndividual(String idJugador) throws ElementoNoEncontradoException {
		if (getJugadorPorId(idJugador) instanceof JugadorIndividual individual) {
			return individual;
		}
		throw new ElementoNoEncontradoException("No existe el jugador individual " + idJugador);
	}

	/**
	 * Genera un ID de jugador libre ("JUG-1", "JUG-2"...), distinto del ID anónimo.
	 *
	 * @return un ID que no está en uso
	 */
	private String generarId() {
		String id;
		// do-while: incrementa el contador y repite mientras el ID esté ocupado (p. ej. tras cargar datos).
		do {
			id = "JUG-" + (++contador);
		} while (getJugadorPorId(id) != null
        || ID_ANONIMO.equals(id));
		return id;
	}
	/**
	 * Da de baja (elimina) un jugador de la central. No toca el historial ni el socio: eso lo
	 * hace quien llama (el controlador de administrador).
	 *
	 * @param idJugador ID del jugador
	 * @return el jugador eliminado
	 * @throws ElementoNoEncontradoException si no existe
	 */
	public Jugador darDeBajaJugador(String idJugador)
        throws ElementoNoEncontradoException {

    Jugador jugador = getJugadorPorId(idJugador);

    if (jugador == null) {
        throw new ElementoNoEncontradoException(
                "No existe el jugador " + idJugador);
    }

    // Se localiza el mapa interior de su usuario...
    String username = jugador.getUsuario().getUsername();

    HashMap<String, Jugador> delUsuario =
            jugadores.get(username);

    // ...y se borra de él el jugador.
    delUsuario.remove(idJugador);

    // Si el usuario se queda sin jugadores, se borra también su entrada del mapa exterior.
    if (delUsuario.isEmpty()) {
        jugadores.remove(username);
    }

    return jugador;
}

/**
 * Busca un jugador por su ID entre todos los usuarios. El ID anónimo devuelve el jugador anónimo.
 *
 * @param idJugador ID buscado
 * @return el jugador, o {@code null} si no existe
 */
public Jugador getJugadorPorId(String idJugador) {

    // Caso especial: el anónimo no está guardado en el mapa.
    if (ID_ANONIMO.equals(idJugador)) {
        return getJugadorAnonimo();
    }

    // values() devuelve los mapas interiores (uno por usuario); se busca el ID en cada uno.
    for (HashMap<String, Jugador> delUsuario
            : jugadores.values()) {

        Jugador encontrado = delUsuario.get(idJugador);

        if (encontrado != null) {
            return encontrado;
        }
    }

    return null;
}

	/**
	 * Devuelve todos los jugadores registrados (sin el anónimo).
	 *
	 * @return lista nueva con todos los jugadores
	 */
	public List<Jugador> getJugadores() {

		List<Jugador> resultado = new ArrayList<>();

		// Se "aplana" el mapa de mapas: addAll añade de golpe todos los jugadores de cada usuario.
		for (HashMap<String, Jugador> delUsuario
				: jugadores.values()) {

			resultado.addAll(delUsuario.values());
		}

		return resultado;
	}

	/**
	 * Devuelve los IDs de todos los jugadores.
	 *
	 * @return arreglo con los IDs
	 */
	public String[] getIdJugadores() {

		List<String> ids = new ArrayList<>();

		for (Jugador jugador : getJugadores()) {
			ids.add(jugador.getIdJugador());
		}

		// toArray(new String[0]) convierte la lista en un arreglo de String; el arreglo vacío
		// solo indica el tipo y Java crea uno del tamaño correcto.
		return ids.toArray(new String[0]);
	}

	/**
	 * Registra un jugador ya construido (lo usan las inscripciones y la persistencia).
	 *
	 * @param jugador jugador a registrar
	 * @throws IllegalArgumentException si le falta el ID o el usuario, o si el ID ya existe o es el anónimo
	 */
	public void agregarJugador(Jugador jugador) {

		// Validación de datos mínimos (el || en cortocircuito evita NullPointerException).
		if (jugador == null || jugador.getUsuario() == null
				|| jugador.getUsuario().getUsername() == null
				|| jugador.getIdJugador() == null
				|| jugador.getIdJugador().isBlank()) {

			throw new IllegalArgumentException(
					"Jugador sin ID o usuario valido");
		}

		// El ID debe ser único y no puede ser el reservado del anónimo.
		if (ID_ANONIMO.equals(jugador.getIdJugador())
				|| getJugadorPorId(jugador.getIdJugador()) != null) {

			throw new IllegalArgumentException(
					"ID de jugador repetido: "
					+ jugador.getIdJugador());
		}

		String username = jugador.getUsuario().getUsername();

		// computeIfAbsent devuelve el mapa interior de ese username y, si no existía, antes lo crea
		// con la lambda (k -> new HashMap<>()). Después put guarda el jugador en ese mapa interior.
		jugadores.computeIfAbsent(
				username, k -> new HashMap<>())
				.put(jugador.getIdJugador(), jugador);
	}

	/**
	 * Devuelve todos los jugadores de un usuario.
	 *
	 * @param username username del usuario
	 * @return lista nueva con sus jugadores (vacía si no tiene ninguno)
	 */
	public List<Jugador> getJugadoresDeUsuario(String username) {

		HashMap<String, Jugador> delUsuario =
				jugadores.get(username);

		// Se devuelve una lista vacía en vez de null para que quien llama pueda recorrerla sin comprobar.
		if (delUsuario == null) {
			return new ArrayList<>();
		}

		// Copia de los valores del mapa interior.
		return new ArrayList<>(delUsuario.values());
}

}

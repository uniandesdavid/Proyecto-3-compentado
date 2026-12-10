// Paquete de los controladores (capa entre la interfaz y el modelo).
package controladores;

// LocalDateTime (java.time) representa una fecha con hora; se usa para saber qué reserva está en curso "ahora".
import java.time.LocalDateTime;

// Excepciones propias que este controlador lanza, captura o deja pasar.
import excepciones.BebidaCalienteException;
import excepciones.BonoNoDisponibleException;
import excepciones.ClubSenecaException;
import excepciones.ElementoNoEncontradoException;
import excepciones.PromocionNoAcumulableException;
import excepciones.TiendaException;
import excepciones.ValorInvalidoException;
// Clases del modelo: instalaciones, premios, reservas, tiendas y usuarios.
import instalaciones.Instalacion;
import premios.BonoDescuento;
import reservas.Reserva;
import tiendas.ArticuloCafeteria;
import tiendas.Bebida;
import tiendas.Cafeteria;
import tiendas.Venta;
import usuarios.CentralUsuarios;
import usuarios.Empleado;
import usuarios.Socio;
import usuarios.Usuario;

/**
 * Controlador común de los usuarios que compran en el club (socios y empleados): compras en la tienda y en la
 * cafetería, bonos de descuento, cotizaciones, alérgenos, bebidas sin consumir y puntos de fidelidad.
 * <p>
 * Papel en el diseño: controlador. Concentra las validaciones de una compra (cantidades, puntos, propina,
 * descuentos no acumulables, bebidas calientes) y coordina varias centrales del modelo (tienda, cafetería,
 * usuarios, torneos para los bonos, reservas).
 * <p>
 * Conceptos de POO: es una <b>clase abstracta</b> que <b>hereda</b> de {@link ControladorParticipante} y no
 * implementa {@code getRol()}, así que esa obligación pasa a sus subclases {@link ControladorSocio} y
 * {@link ControladorEmpleado}. Muestra <b>sobrecarga</b> (dos métodos {@code comprar} y dos
 * {@code cotizarCompraCafeteria} con distintos parámetros) y <b>pattern matching</b> con {@code instanceof}.
 */
public abstract class ControladorUsuario extends ControladorParticipante {

	/**
	 * Constructor que usan las subclases (esta clase es abstracta y no se instancia directamente).
	 *
	 * @param central fachada del club con las centrales del modelo
	 * @param usuario usuario que inició sesión
	 */
	public ControladorUsuario(CentralClubSeneca central, Usuario usuario) {
		// Pasa los datos al constructor de ControladorParticipante.
		super(central, usuario);
	}

	/**
	 * Compra sin bono de descuento. Es una <b>sobrecarga</b>: llama a la versión completa con {@code idBono = null}.
	 *
	 * @param tienda          "Tienda" o "Cafeteria"/"Cafetería"
	 * @param articulos       nombres de los artículos comprados
	 * @param cantidades      cantidad de cada artículo (misma posición que en {@code articulos})
	 * @param codigoDescuento código de descuento de empleado (solo tienda); puede ser null o vacío
	 * @param propina         propina (solo cafetería)
	 * @param puntosARedimir  puntos de fidelidad que se quieren usar como pago
	 * @return el recibo de la venta con los puntos generados y el saldo de puntos
	 * @throws ElementoNoEncontradoException si algún artículo no existe
	 * @throws TiendaException               (o sus subclases) si la compra no es válida; ver la versión completa
	 */
	public String comprar(String tienda, String[] articulos, int[] cantidades, String codigoDescuento, float propina,
			float puntosARedimir) throws ElementoNoEncontradoException, TiendaException {
		// Reutiliza la versión de 7 parámetros para no duplicar código.
		return comprar(tienda, articulos, cantidades, codigoDescuento, propina, puntosARedimir, null);
	}

	/**
	 * Hace una compra completa en la tienda o en la cafetería: valida, descuenta puntos, registra la venta,
	 * marca el bono como usado, guarda las bebidas sin consumir y acumula los puntos que genera la venta.
	 *
	 * @param tienda          "Tienda" o "Cafeteria"/"Cafetería"
	 * @param articulos       nombres de los artículos comprados
	 * @param cantidades      cantidad de cada artículo (misma posición que en {@code articulos})
	 * @param codigoDescuento código de descuento de empleado (solo tienda); puede ser null o vacío
	 * @param propina         propina (solo cafetería); no puede ser negativa
	 * @param puntosARedimir  puntos de fidelidad usados como pago; no pueden ser negativos
	 * @param idBono          id del bono de descuento ganado en un torneo; null o vacío si no se usa
	 * @return el recibo de la venta con los puntos generados y el saldo de puntos
	 * @throws ElementoNoEncontradoException  si algún artículo no existe
	 * @throws PromocionNoAcumulableException si se combinan bono, código de descuento o puntos
	 * @throws ValorInvalidoException         si las cantidades, los puntos, la propina o la tienda no son válidos
	 * @throws BebidaCalienteException        si se pide una bebida caliente estando en una reserva de pádel o mesa techada
	 * @throws BonoNoDisponibleException      si el bono no existe, no es del usuario o ya fue usado
	 * @throws TiendaException                si la tienda o la cafetería rechazan la venta (inventario, puntos, código...)
	 */
	public String comprar(String tienda, String[] articulos, int[] cantidades, String codigoDescuento, float propina,
			float puntosARedimir, String idBono) throws ElementoNoEncontradoException, TiendaException {
		// Hay bono si el id no es null y no está en blanco (isBlank: vacío o solo espacios).
		boolean conBono = idBono != null && !idBono.isBlank();
		// Un bono de torneo no se puede combinar con ningún otro descuento.
		if (conBono) {
			verificarUnSoloDescuento(codigoDescuento, puntosARedimir, idBono);
		}
		// Validación: al menos un artículo y una cantidad por artículo (los dos arreglos van en paralelo).
		if (articulos.length == 0 || articulos.length != cantidades.length) {
			throw new ValorInvalidoException("Debe indicar una cantidad por cada artículo");
		}
		// Validación: todas las cantidades deben ser positivas.
		for (int cantidad : cantidades) {
			if (cantidad <= 0) {
				throw new ValorInvalidoException("Las cantidades deben ser mayores que cero");
			}
		}
		// Validación: no se pueden redimir puntos negativos.
		if (puntosARedimir < 0) {
			throw new ValorInvalidoException("Los puntos a redimir no pueden ser negativos");
		}
		// Decide si la compra es en la tienda; si no, debe ser en la cafetería (con o sin tilde).
		boolean esTienda = tienda.equalsIgnoreCase("Tienda");
		if (!esTienda && !tienda.equalsIgnoreCase("Cafeteria") && !tienda.equalsIgnoreCase("Cafetería")) {
			throw new ValorInvalidoException("Debe comprar en Tienda o Cafeteria");
		}
		// Operador ternario (condición ? a : b): si el código es null se usa "", si no se le quitan los espacios con trim.
		String codigo = codigoDescuento == null ? "" : codigoDescuento.trim();
		// Reglas propias de la tienda.
		if (esTienda) {
			// El código de descuento y la redención de puntos no son acumulables.
			if (!codigo.isEmpty() && puntosARedimir > 0) {
				throw new PromocionNoAcumulableException("El código de descuento no es acumulable con la redención de puntos");
			}
			// Si el socio no pidió ningún descuento pero un empleado le compartió su código, se aplica automáticamente.
			// "usuario instanceof Socio socio" comprueba el tipo y crea la variable socio ya convertida.
			if (!conBono && codigo.isEmpty() && puntosARedimir == 0 && usuario instanceof Socio socio && socio.getCodigoDescuentoDado() != null) {
				codigo = socio.getCodigoDescuentoDado();
			}
		// Reglas propias de la cafetería.
		} else {
			// La propina no puede ser negativa.
			if (propina < 0) {
				throw new ValorInvalidoException("La propina no puede ser negativa");
			}
			// Si se piden bebidas calientes, se revisa dónde está el usuario en este momento.
			if (incluyeBebidaCaliente(articulos)) {
				// LocalDateTime.now() da la fecha y hora actuales; se busca una reserva del usuario que esté en curso.
				Reserva reserva = central.getReservas().getReservaEnCurso(usuario.getUsername(), LocalDateTime.now());
				// Si está jugando en pádel o mesa techada, no se le despachan bebidas calientes.
				if (reserva != null && verificarBebidaCaliente(reserva.getInstalacion())) {
					throw new BebidaCalienteException("No se despachan bebidas calientes en una cancha de pádel o mesa techada");
				}
			}
		}
		// Si hay bono, usarBono comprueba que exista, sea del usuario y esté disponible (lanza BonoNoDisponibleException si no).
		// Todavía no lo marca como usado: eso se hace solo si la venta sale bien.
		BonoDescuento bono = conBono ? central.getTorneos().usarBono(idBono.trim(), usuario.getUsername()) : null;
		// Central de usuarios, que maneja los puntos de fidelidad.
		CentralUsuarios usuarios = central.getUsuarios();
		// Descuenta antes los puntos que se usan como pago (falla si el usuario no tiene suficientes).
		if (puntosARedimir > 0) {
			usuarios.redimirPuntos(usuario.getUsername(), puntosARedimir);
		}
		// Se declara fuera del try para poder usarla después.
		Venta venta;
		// try/catch: si el registro de la venta falla, hay que devolver los puntos descontados.
		try {
			// Ternario: registra la venta en la tienda (con código) o en la cafetería (con propina).
			venta = esTienda ? central.getTienda().registrarVenta(usuario, articulos, cantidades, codigo, puntosARedimir, bono)
					: central.getCafeteria().registrarVenta(usuario, articulos, cantidades, propina, puntosARedimir, bono);
		// Se captura la superclase de todas las excepciones del club para cubrir cualquier fallo de la venta.
		} catch (ClubSenecaException e) {
			// Compensación: devuelve los puntos que ya se habían redimido.
			if (puntosARedimir > 0) {
				usuarios.acumularPuntos(usuario.getUsername(), puntosARedimir);
			}
			// Se vuelve a lanzar la misma excepción para que la interfaz muestre el error.
			// Java permite declararla como TiendaException/ElementoNoEncontradoException porque son las únicas que puede lanzar el try ("rethrow preciso").
			throw e;
		}
		// La venta salió bien: ahora sí se marca el bono como usado.
		if (bono != null) {
			bono.usar();
		}
		// En la cafetería, cada bebida comprada queda como "sin consumir" en el usuario.
		if (!esTienda) {
			// Recorre los artículos por índice para conocer también su cantidad.
			for (int i = 0; i < articulos.length; i++) {
				// Pattern matching: solo interesan los artículos que son Bebida.
				if (central.getCafeteria().getArticulo(articulos[i]) instanceof Bebida bebida) {
					// Se agrega una vez por cada unidad comprada.
					for (int k = 0; k < cantidades[i]; k++) {
						usuario.agregarBebidaSinConsumir(bebida);
					}
				}
			}
		}
		// Calcula los puntos de fidelidad que genera la venta y los suma al usuario.
		float puntos = venta.calcularPuntosGenerados();
		usuarios.acumularPuntos(usuario.getUsername(), puntos);
		// Devuelve el recibo (toString de la venta) con los puntos ganados y el saldo actual.
		return venta + "\nPuntos generados: " + puntos + " | saldo de puntos: " + consultarPuntosFidelidad();
	}

	/**
	 * Lista los bonos de descuento que el usuario ganó en torneos.
	 *
	 * @return una línea por bono (id, torneo, porcentaje y si está disponible) o un mensaje si no tiene bonos
	 */
	public String consultarBonos() {
		// StringBuilder arma el texto por partes.
		StringBuilder texto = new StringBuilder();
		// Recorre los bonos del usuario que guarda la central de torneos.
		for (BonoDescuento bono : central.getTorneos().getBonos(usuario.getUsername())) {
			// String.format arma una línea con un patrón: %s es texto, %.0f%% es un número sin decimales seguido de "%",
			// y %n es un salto de línea. El ternario elige "disponible" o "usado".
			texto.append(String.format("%s | torneo %s | %.0f%% | %s%n", bono.getIdPremio(), bono.getTorneoOrigen(), bono.getPorcentaje(),
					bono.estaDisponible() ? "disponible" : "usado"));
		}
		// Si no se agregó nada (length 0) devuelve un mensaje; si no, el texto sin el último salto de línea.
		return texto.length() == 0 ? "No tiene bonos" : texto.toString().trim();
	}

	/**
	 * Comprueba que un bono de descuento no se combine con un código de descuento ni con puntos.
	 *
	 * @param codigo código de descuento pedido (puede ser null)
	 * @param puntos puntos a redimir
	 * @param idBono id del bono pedido
	 * @throws PromocionNoAcumulableException si hay bono y además código o puntos
	 */
	private void verificarUnSoloDescuento(String codigo, float puntos, String idBono) throws PromocionNoAcumulableException {
		// Hay bono y, además, hay un código no vacío o puntos positivos: la combinación no está permitida.
		if (idBono != null && !idBono.isBlank() && ((codigo != null && !codigo.isBlank()) || puntos > 0)) {
			throw new PromocionNoAcumulableException("El bono de descuento no es acumulable con otros descuentos ni con puntos");
		}
	}

	/**
	 * Indica si entre los artículos pedidos hay alguno de la cafetería que sea caliente.
	 *
	 * @param articulos nombres de los artículos
	 * @return {@code true} si al menos uno es un artículo caliente de la cafetería
	 */
	private boolean incluyeBebidaCaliente(String[] articulos) {
		// Recorre los nombres pedidos.
		for (String nombre : articulos) {
			// Busca el artículo en la cafetería; null si no existe.
			ArticuloCafeteria articulo = central.getCafeteria().getArticulo(nombre);
			// En cuanto encuentra uno caliente devuelve true (no hace falta seguir).
			if (articulo != null && articulo.getEsCaliente()) {
				return true;
			}
		}
		// Ninguno era caliente.
		return false;
	}

	/**
	 * Cotiza una compra en la cafetería sin bono. Es una <b>sobrecarga</b> de la versión con bono.
	 *
	 * @param articulos  nombres de los artículos
	 * @param cantidades cantidad de cada artículo
	 * @return el texto con subtotal, impuesto, propina sugerida y total
	 * @throws ElementoNoEncontradoException si algún artículo no existe en la cafetería
	 */
	public String cotizarCompraCafeteria(String[] articulos, int[] cantidades) throws ElementoNoEncontradoException {
		try {
			// Llama a la versión con bono pasando null (sin bono).
			return cotizarCompraCafeteria(articulos, cantidades, null);
		// Sin bono, BonoNoDisponibleException no puede ocurrir; si ocurriera sería un error de programación.
		} catch (BonoNoDisponibleException e) {
			// IllegalStateException es una excepción no comprobada: no hay que declararla en el throws.
			throw new IllegalStateException(e);
		}
	}

	/**
	 * Calcula cuánto costaría una compra en la cafetería, aplicando un bono si se indica. No registra ninguna venta
	 * ni marca el bono como usado.
	 *
	 * @param articulos  nombres de los artículos
	 * @param cantidades cantidad de cada artículo
	 * @param idBono     id del bono de descuento; null o vacío si no se usa
	 * @return el texto con subtotal, impuesto al consumo, propina sugerida y total
	 * @throws ElementoNoEncontradoException si algún artículo no existe en la cafetería
	 * @throws BonoNoDisponibleException     si el bono no existe, no es del usuario o ya fue usado
	 */
	public String cotizarCompraCafeteria(String[] articulos, int[] cantidades, String idBono)
			throws ElementoNoEncontradoException, BonoNoDisponibleException {
		// Ternario: sin id de bono queda null; con id, usarBono lo valida y lo devuelve (sin marcarlo como usado).
		BonoDescuento bono = idBono == null || idBono.isBlank() ? null
				: central.getTorneos().usarBono(idBono.trim(), usuario.getUsername());
		// Variable local con la cafetería.
		Cafeteria cafeteria = central.getCafeteria();
		// Suma precio × cantidad de cada artículo.
		float subtotal = 0;
		for (int i = 0; i < articulos.length; i++) {
			ArticuloCafeteria articulo = cafeteria.getArticulo(articulos[i]);
			// Si un artículo no existe no se puede cotizar.
			if (articulo == null) {
				throw new ElementoNoEncontradoException("No existe el artículo " + articulos[i] + " en la cafetería");
			}
			subtotal += articulo.getPrecio() * cantidades[i];
		}
		// El bono descuenta un porcentaje del subtotal.
		if (bono != null) {
			subtotal -= bono.calcularDescuento(subtotal);
		}
		// La cafetería calcula el impuesto al consumo y la propina sugerida sobre el subtotal.
		float impuesto = cafeteria.calcularImpuesto(subtotal);
		float propina = cafeteria.calcularPropinaSugerida(subtotal);
		// String.format con %.0f muestra cada valor sin decimales (pesos).
		return String.format("Subtotal: %.0f | Impuesto al consumo: %.0f | Propina sugerida: %.0f | Total: %.0f", subtotal, impuesto,
				propina, subtotal + impuesto + propina);
	}

	/**
	 * Consulta los alérgenos de varios artículos de la cafetería.
	 *
	 * @param articulos nombres de los artículos
	 * @return un texto de alérgenos por artículo, tal como lo arma la cafetería
	 * @throws ElementoNoEncontradoException si algún artículo no existe
	 */
	public String[] consultarAlergenos(String[] articulos) throws ElementoNoEncontradoException {
		// Delegación directa a la cafetería.
		return central.getCafeteria().consultarAlergenos(articulos);
	}

	/**
	 * Marca como consumida una bebida que el usuario tenía pendiente.
	 *
	 * @param nombreBebida nombre de la bebida
	 * @throws ElementoNoEncontradoException si el usuario no tiene una bebida pendiente con ese nombre
	 */
	public void consumirBebida(String nombreBebida) throws ElementoNoEncontradoException {
		// El propio usuario del modelo quita la bebida de su lista de bebidas sin consumir.
		usuario.consumirBebida(nombreBebida);
	}

	/**
	 * Devuelve el saldo de puntos de fidelidad del usuario.
	 *
	 * @return los puntos si es socio o empleado; 0 en otro caso
	 */
	public float consultarPuntosFidelidad() {
		// Pattern matching: solo Socio y Empleado tienen puntos de fidelidad.
		if (usuario instanceof Socio socio) {
			return socio.getPuntosFidelidad();
		}
		if (usuario instanceof Empleado empleado) {
			return empleado.getPuntosFidelidad();
		}
		// Cualquier otro tipo de usuario no acumula puntos.
		return 0;
	}

	/**
	 * Indica si en una instalación está prohibido tener una bebida caliente: canchas de pádel y mesas techadas.
	 * Es {@code protected} para que {@link ControladorSocio} también la use al reservar.
	 *
	 * @param instalacion instalación que se revisa
	 * @return {@code true} si la instalación no admite bebidas calientes
	 */
	protected Boolean verificarBebidaCaliente(Instalacion instalacion) {
		// Es pádel, o es mesa y además está techada; el Boolean resultante se "empaqueta" (autoboxing) en el objeto Boolean.
		return instalacion.getTipo().equalsIgnoreCase("padel") || (instalacion.getTipo().equalsIgnoreCase("mesa") && instalacion.getTechada());
	}
}

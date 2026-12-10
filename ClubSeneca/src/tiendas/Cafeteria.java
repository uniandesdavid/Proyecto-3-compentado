package tiendas;

// LocalDate (API java.time): fechas sin hora; LocalDate.now() da la fecha de hoy.
import java.time.LocalDate;
// ArrayList: lista basada en un arreglo que crece sola.
import java.util.ArrayList;
// LinkedHashMap: diccionario clave -> valor que conserva el orden de inserción.
import java.util.LinkedHashMap;
// LinkedHashSet: conjunto (sin repetidos) que conserva el orden de inserción.
import java.util.LinkedHashSet;
// List: interfaz general de las listas.
import java.util.List;

// Excepciones propias del proyecto (todas chequeadas: quien llama debe capturarlas o declararlas).
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.InventarioInsuficienteException;
import excepciones.ValorInvalidoException;
// Bono de descuento que un socio gana como premio en un torneo.
import premios.BonoDescuento;
// Clase base de los usuarios (cualquiera puede comprar).
import usuarios.Usuario;

/**
 * La cafetería del club: su inventario de bebidas y snacks, las sugerencias de
 * productos nuevos y el registro de todas sus ventas.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b> que actúa como "administrador" de
 * la cafetería: contiene (por <b>composición</b>) los artículos y las ventas, y
 * aplica las reglas de negocio:
 * <ul>
 * <li>no se repiten artículos (el nombre, sin importar mayúsculas, es la clave);</li>
 * <li>no se vende más de lo que hay en inventario;</li>
 * <li>impuesto al consumo del 8% sobre la base (subtotal − descuento − puntos);</li>
 * <li>propina sugerida del 10%; la propina no paga impuesto;</li>
 * <li>los puntos redimidos no pueden superar el valor de la compra.</li>
 * </ul>
 * <p>
 * Concepto de POO: trabaja con el tipo abstracto {@link ArticuloCafeteria}, así
 * puede guardar juntas bebidas y snacks (<b>polimorfismo</b>), y usa
 * <i>pattern matching</i> con {@code instanceof} para tratar de forma especial a los {@link Snack}.
 * <p>
 * La usan el sistema central del club, los controladores de la interfaz gráfica,
 * los reportes y la persistencia.
 */
public class Cafeteria {

	/** Porcentaje del impuesto al consumo (0.08 = 8 %). La "f" marca el literal como float. */
	private float impuestoConsumo = 0.08f;
	/** Porcentaje de propina sugerida (0.10 = 10 %). */
	private float propinaSugerida = 0.10f;
	/** Artículos a la venta; clave = nombre en minúsculas, para buscar sin importar mayúsculas. */
	private LinkedHashMap<String, ArticuloCafeteria> inventario;
	/** Artículos sugeridos por los usuarios que todavía no se aceptan ni se rechazan; misma clave en minúsculas. */
	private LinkedHashMap<String, ArticuloCafeteria> sugerencias;
	/** Historial de ventas de la cafetería. */
	private List<VentaCafeteria> ventas;
	/** Contador para generar ids consecutivos ("VC-1", "VC-2"...). Un int sin inicializar vale 0. */
	private int contadorVentas;

	/**
	 * Crea una cafetería vacía: sin artículos, sin sugerencias y sin ventas.
	 */
	public Cafeteria() {
		// El operador diamante "<>" deja que Java deduzca los tipos genéricos a partir de la declaración del atributo.
		inventario = new LinkedHashMap<>();
		sugerencias = new LinkedHashMap<>();
		ventas = new ArrayList<>();
	}

	/**
	 * Agrega un artículo nuevo al inventario.
	 *
	 * @param articulo artículo que se agrega (bebida o snack)
	 * @throws ElementoDuplicadoException si ya existe un artículo con ese nombre
	 */
	public void agregarArticulo(ArticuloCafeteria articulo) throws ElementoDuplicadoException {
		// Regla: no se permiten dos artículos con el mismo nombre.
		if (getArticulo(articulo.getNombre()) != null) {
			throw new ElementoDuplicadoException("Ya existe el artículo " + articulo.getNombre() + " en la cafetería");
		}
		// put guarda el artículo; toLowerCase pasa el nombre a minúsculas para que "Café" y "café" sean la misma clave.
		inventario.put(articulo.getNombre().toLowerCase(), articulo);
	}

	/**
	 * Busca un artículo por su nombre (sin importar mayúsculas).
	 *
	 * @param nombre nombre del artículo
	 * @return el artículo, o null si no existe
	 */
	public ArticuloCafeteria getArticulo(String nombre) {
		// Map.get devuelve el valor asociado a la clave, o null si la clave no está.
		return inventario.get(nombre.toLowerCase());
	}

	/**
	 * Agrega unidades de un artículo existente (llegada de mercancía).
	 *
	 * @param nombre nombre del artículo
	 * @param cantidad unidades que llegan
	 * @throws ElementoNoEncontradoException si el artículo no existe
	 * @throws ValorInvalidoException si la cantidad no es mayor que cero
	 */
	public void abastecer(String nombre, int cantidad) throws ElementoNoEncontradoException, ValorInvalidoException {
		// Primero se valida la cantidad con una excepción del proyecto (más clara para la interfaz que IllegalArgumentException).
		if (cantidad <= 0) {
			throw new ValorInvalidoException("La cantidad debe ser mayor que cero");
		}
		ArticuloCafeteria articulo = getArticulo(nombre);
		// Si no existe el artículo, no hay nada que abastecer.
		if (articulo == null) {
			throw new ElementoNoEncontradoException("No existe el artículo " + nombre + " en la cafetería");
		}
		// Se delega en Articulo.abastecer, que suma las unidades a la bodega.
		articulo.abastecer(cantidad);
	}

	/**
	 * Registra la sugerencia de un artículo nuevo; queda pendiente hasta que alguien la acepte o la rechace.
	 * Si ya había una sugerencia con el mismo nombre, se reemplaza.
	 *
	 * @param articulo artículo sugerido
	 */
	public void sugerirArticulo(ArticuloCafeteria articulo) {
		// put sobrescribe el valor si la clave ya existía.
		sugerencias.put(articulo.getNombre().toLowerCase(), articulo);
	}

	/**
	 * Acepta una sugerencia: el artículo pasa de "sugerencias" al inventario.
	 *
	 * @param nombre nombre del artículo sugerido
	 * @throws ElementoNoEncontradoException si no hay una sugerencia con ese nombre
	 * @throws ElementoDuplicadoException si ya existe en el inventario un artículo con ese nombre
	 */
	public void aceptarSugerencia(String nombre) throws ElementoNoEncontradoException, ElementoDuplicadoException {
		ArticuloCafeteria articulo = sugerencias.get(nombre.toLowerCase());
		if (articulo == null) {
			throw new ElementoNoEncontradoException("No hay una sugerencia de " + nombre);
		}
		// Primero se agrega (puede lanzar ElementoDuplicadoException; en ese caso la sugerencia NO se borra).
		agregarArticulo(articulo);
		// Solo si se agregó bien, se quita de las sugerencias.
		sugerencias.remove(nombre.toLowerCase());
	}

	/**
	 * Rechaza una sugerencia y la elimina.
	 *
	 * @param nombre nombre del artículo sugerido
	 * @throws ElementoNoEncontradoException si no hay una sugerencia con ese nombre
	 */
	public void denegarSugerencia(String nombre) throws ElementoNoEncontradoException {
		// Map.remove borra la clave y devuelve el valor que tenía; si devuelve null es que no existía.
		if (sugerencias.remove(nombre.toLowerCase()) == null) {
			throw new ElementoNoEncontradoException("No hay una sugerencia de " + nombre);
		}
	}

	/**
	 * Reúne, sin repetir, los alérgenos de un grupo de artículos (por ejemplo, los de un pedido).
	 *
	 * @param nombres nombres de los artículos a revisar
	 * @return alérgenos encontrados, en el orden en que aparecieron
	 * @throws ElementoNoEncontradoException si alguno de los artículos no existe
	 */
	public String[] consultarAlergenos(String[] nombres) throws ElementoNoEncontradoException {
		// Un Set no admite duplicados: si dos snacks tienen "gluten", aparece una sola vez. Linked... conserva el orden.
		LinkedHashSet<String> alergenos = new LinkedHashSet<>();
		// for-each: recorre cada nombre del arreglo.
		for (String nombre : nombres) {
			ArticuloCafeteria articulo = getArticulo(nombre);
			if (articulo == null) {
				throw new ElementoNoEncontradoException("No existe el artículo " + nombre + " en la cafetería");
			}
			// Pattern matching con instanceof: si el artículo es un Snack, lo convierte y lo guarda en la variable "snack" en un solo paso.
			if (articulo instanceof Snack snack) {
				// List.of crea una lista inmutable a partir del arreglo; addAll añade todos sus elementos al conjunto.
				alergenos.addAll(List.of(snack.getAlergenos()));
			}
		}
		// toArray(new String[0]) convierte el conjunto en un arreglo de String (Java crea uno del tamaño justo).
		return alergenos.toArray(new String[0]);
	}

	/**
	 * Calcula la propina sugerida (10 % del subtotal), redondeada a pesos enteros.
	 *
	 * @param subtotal valor sobre el que se calcula
	 * @return propina sugerida
	 */
	public float calcularPropinaSugerida(float subtotal) {
		// Math.round redondea al entero más cercano (con un float devuelve int, que luego se convierte a float al retornar).
		return Math.round(subtotal * propinaSugerida);
	}

	/**
	 * Calcula el impuesto al consumo (8 %) sobre una base, redondeado a pesos enteros.
	 *
	 * @param base valor gravable
	 * @return impuesto en pesos
	 */
	public float calcularImpuesto(float base) {
		return Math.round(base * impuestoConsumo);
	}

	/**
	 * Registra una venta sin bono de descuento. Es una <b>sobrecarga</b>: llama a la
	 * versión completa pasando {@code null} como bono.
	 *
	 * @param comprador usuario que compra
	 * @param nombres nombres de los artículos
	 * @param cantidades unidades de cada artículo (mismo orden)
	 * @param propina propina en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @return la venta registrada
	 * @throws ElementoNoEncontradoException si algún artículo no existe
	 * @throws InventarioInsuficienteException si no hay unidades suficientes
	 * @throws ValorInvalidoException si los datos de la compra no son válidos
	 */
	public VentaCafeteria registrarVenta(Usuario comprador, String[] nombres, int[] cantidades, float propina, float puntosRedimidos)
			throws ElementoNoEncontradoException, InventarioInsuficienteException, ValorInvalidoException {
		return registrarVenta(comprador, nombres, cantidades, propina, puntosRedimidos, null);
	}

	/**
	 * Registra una venta completa: valida los datos, calcula subtotal, descuento,
	 * impuesto y propina, crea la {@link VentaCafeteria}, descuenta el inventario y
	 * guarda la venta. Si algo falla, se lanza una excepción ANTES de tocar el
	 * inventario, para no dejarlo a medias.
	 *
	 * @param comprador usuario que compra
	 * @param nombres nombres de los artículos
	 * @param cantidades unidades de cada artículo (mismo orden que nombres)
	 * @param propina propina en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @param bono bono de descuento a aplicar, o null si no hay
	 * @return la venta registrada
	 * @throws ElementoNoEncontradoException si algún artículo no existe
	 * @throws InventarioInsuficienteException si no hay unidades suficientes
	 * @throws ValorInvalidoException si faltan datos, hay cantidades no positivas, la propina es negativa o los puntos superan la compra
	 */
	public VentaCafeteria registrarVenta(Usuario comprador, String[] nombres, int[] cantidades, float propina, float puntosRedimidos,
			BonoDescuento bono) throws ElementoNoEncontradoException, InventarioInsuficienteException, ValorInvalidoException {
		// Validación general: debe haber comprador y al menos un artículo, y los dos arreglos deben tener el mismo tamaño.
		if (comprador == null || nombres == null
				|| cantidades == null || nombres.length == 0
				|| nombres.length != cantidades.length) {

			throw new ValorInvalidoException(
					"Los datos de la compra no son validos");
		}

		// Validación de cada línea del pedido: nombre no vacío y cantidad positiva.
		for (int i = 0; i < nombres.length; i++) {

			// isBlank() es true si el texto está vacío o solo tiene espacios.
			if (nombres[i] == null || nombres[i].isBlank()
					|| cantidades[i] <= 0) {

				throw new ValorInvalidoException(
						"Nombre o cantidad de articulo no valida");
			}
		}
		// La propina puede ser 0, pero no negativa.
		if (propina < 0) {
			throw new ValorInvalidoException("La propina no puede ser negativa");
		}
		// Lista de artículos encontrados (paralela a "cantidades") y subtotal acumulado.
		List<ArticuloCafeteria> articulos = new ArrayList<>();
		float subtotal = 0;
		for (int i = 0; i < nombres.length; i++) {
			ArticuloCafeteria articulo = getArticulo(nombres[i]);
			// Si algún artículo no existe, la venta entera se cancela.
			if (articulo == null) {
				throw new ElementoNoEncontradoException("No existe el artículo " + nombres[i] + " en la cafetería");
			}
			articulos.add(articulo);
			// Subtotal = suma de precio × cantidad.
			subtotal += articulo.getPrecio() * cantidades[i];
		}
		// Se revisa el stock de todo el pedido antes de descontar nada.
		if (!verificarDisponibilidad(nombres, cantidades)) {
			throw new InventarioInsuficienteException("No hay unidades suficientes para la compra");
		}
		// Ternario: sin bono no hay descuento; con bono, el bono calcula su porcentaje sobre el subtotal.
		float descuento = bono == null ? 0 : bono.calcularDescuento(subtotal);
		// Base gravable: lo que queda después de descuento y puntos.
		float base = subtotal - descuento - puntosRedimidos;
		// Regla: los puntos no pueden ser negativos ni dejar la compra en valor negativo.
		if (puntosRedimidos < 0 || base < 0) {
			throw new ValorInvalidoException("Los puntos a redimir no pueden superar el valor de la compra");
		}
		// Se crea la venta con un id nuevo, la fecha de hoy (LocalDate.now()) y el impuesto calculado sobre la base (sin la propina).
		VentaCafeteria venta = new VentaCafeteria(generarId(), comprador, articulos, cantidades, LocalDate.now(), propina,
				puntosRedimidos, calcularImpuesto(base), descuento);
		// Si se usó bono, la venta guarda su id para los reportes de premios.
		if (bono != null) {
			venta.setIdBono(bono.getIdPremio());
		}
		// Ya validado todo, se descuentan las unidades vendidas del inventario.
		for (int i = 0; i < articulos.size(); i++) {
			articulos.get(i).descontar(cantidades[i]);
		}
		// Se guarda la venta en el historial y se devuelve.
		ventas.add(venta);
		return venta;
	}

	/**
	 * Comprueba si hay unidades suficientes para todo el pedido. Si un mismo
	 * artículo aparece varias veces en el pedido, suma sus cantidades primero.
	 * Supone que todos los nombres existen (registrarVenta lo verifica antes).
	 *
	 * @param nombres nombres de los artículos
	 * @param cantidades unidades pedidas de cada uno
	 * @return true si alcanza el inventario para todo el pedido
	 */
	private Boolean verificarDisponibilidad(String[] nombres, int[] cantidades) {
		// Mapa nombre -> cantidad total pedida.
		LinkedHashMap<String, Integer> pedido = new LinkedHashMap<>();
		for (int i = 0; i < nombres.length; i++) {
			// merge: si el nombre ya estaba, suma la nueva cantidad a la anterior (Integer::sum); si no, la guarda tal cual.
			pedido.merge(nombres[i].toLowerCase(), cantidades[i], Integer::sum);
		}
		// keySet() devuelve las claves del mapa (los nombres distintos del pedido).
		for (String nombre : pedido.keySet()) {
			// Si de algún artículo hay menos unidades que las pedidas, no se puede vender.
			if (getArticulo(nombre).getDisponibilidad() < pedido.get(nombre)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Devuelve las ventas hechas entre dos fechas, ambas incluidas.
	 *
	 * @param inicio primera fecha del rango
	 * @param fin última fecha del rango
	 * @return ventas dentro del rango
	 */
	public List<VentaCafeteria> getVentasEntre(LocalDate inicio, LocalDate fin) {
		List<VentaCafeteria> resultado = new ArrayList<>();
		for (VentaCafeteria venta : ventas) {
			// isBefore / isAfter comparan fechas. "No antes del inicio y no después del fin" = dentro del rango, extremos incluidos.
			if (!venta.getFecha().isBefore(inicio) && !venta.getFecha().isAfter(fin)) {
				resultado.add(venta);
			}
		}
		return resultado;
	}

	/**
	 * Arma un texto con todo el inventario, un artículo por línea.
	 *
	 * @return el inventario como texto
	 */
	public String consultarInventario() {
		// StringBuilder concatena textos de forma eficiente (evita crear un String nuevo en cada "+").
		StringBuilder texto = new StringBuilder("== Inventario cafetería ==\n");
		// values() devuelve los artículos del mapa en orden de inserción.
		for (ArticuloCafeteria articulo : inventario.values()) {
			// append(articulo) usa el toString() del artículo (polimórfico: el de Bebida o el de Snack).
			texto.append(articulo).append("\n");
		}
		return texto.toString();
	}

	/**
	 * Genera un id de venta que no esté usado ("VC-1", "VC-2"...).
	 *
	 * @return id nuevo
	 */
	private String generarId() {
		String id;
		// do-while: se ejecuta al menos una vez y repite mientras el id ya exista (por ejemplo, ventas cargadas desde archivo).
		do {
			// ++contadorVentas primero incrementa y luego usa el valor.
			id = "VC-" + (++contadorVentas);
		} while (existeVenta(id));
		return id;
	}

	/**
	 * Indica si ya hay una venta con ese id.
	 *
	 * @param id id a buscar
	 * @return true si ya existe
	 */
	private boolean existeVenta(String id) {
		// Búsqueda lineal: recorre todas las ventas comparando el id con equals (compara el contenido del texto, no la referencia).
		for (VentaCafeteria venta : ventas) {
			if (venta.getIdVenta().equals(id)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Devuelve los artículos del inventario.
	 *
	 * @return una copia en forma de lista (modificarla no cambia el inventario)
	 */
	public List<ArticuloCafeteria> getInventario() {
		// new ArrayList<>(coleccion) crea una lista nueva con los mismos elementos.
		return new ArrayList<>(inventario.values());
	}

	/**
	 * Devuelve las sugerencias pendientes.
	 *
	 * @return una copia en forma de lista
	 */
	public List<ArticuloCafeteria> getSugerencias() {
		return new ArrayList<>(sugerencias.values());
	}

	/**
	 * Devuelve el historial de ventas.
	 *
	 * @return la lista interna de ventas (no es una copia)
	 */
	public List<VentaCafeteria> getVentas() {
		return ventas;
	}

	/**
	 * Agrega una venta ya existente al historial, sin validar ni descontar
	 * inventario (lo usa la persistencia al cargar datos guardados).
	 *
	 * @param venta venta a agregar
	 */
	public void agregarVenta(VentaCafeteria venta) {
		ventas.add(venta);
	}
}

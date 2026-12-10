package tiendas;

// LocalDate (API java.time): fechas sin hora; LocalDate.now() da la fecha de hoy.
import java.time.LocalDate;
// ArrayList: lista basada en un arreglo que crece sola.
import java.util.ArrayList;
// Arrays: métodos utilitarios para arreglos (copyOf, asList...).
import java.util.Arrays;
// LinkedHashMap: diccionario que conserva el orden de inserción.
import java.util.LinkedHashMap;
// List: interfaz general de las listas.
import java.util.List;

// Excepciones propias del proyecto (chequeadas).
import excepciones.CodigoDescuentoInvalidoException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.InventarioInsuficienteException;
import excepciones.ValorInvalidoException;
// Bono de descuento ganado como premio en un torneo.
import premios.BonoDescuento;
// Tipos de usuario: Empleado y Socio son subclases de Usuario.
import usuarios.Empleado;
import usuarios.Socio;
import usuarios.Usuario;

/**
 * La tienda del club: inventario de productos, sugerencias, códigos de descuento y ventas.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b> que administra la tienda. Contiene
 * (por <b>composición</b>) los {@link ArticuloTienda} y las {@link VentaTienda}, y
 * aplica las reglas de negocio:
 * <ul>
 * <li>no se repiten productos (el nombre, sin importar mayúsculas, es la clave);</li>
 * <li>no se vende más de lo que hay en inventario;</li>
 * <li>un empleado que usa su código de descuento obtiene 15 %;</li>
 * <li>un socio que usa el código que le dieron obtiene 8 %;</li>
 * <li>si se paga con bono, el bono reemplaza al código (no se acumulan);</li>
 * <li>IVA del 19 % sobre la base (subtotal − descuento − puntos);</li>
 * <li>los puntos redimidos no pueden superar el valor de la compra.</li>
 * </ul>
 * <p>
 * Concepto de POO: usa <i>pattern matching</i> con {@code instanceof} para
 * distinguir el tipo real del comprador ({@link Empleado} o {@link Socio}) aunque
 * llegue como {@link Usuario} (<b>polimorfismo</b> / herencia de la jerarquía de usuarios).
 * <p>
 * La usan el sistema central del club, los controladores de la interfaz gráfica,
 * los reportes y la persistencia.
 */
public class Tienda {

	/** Códigos de descuento válidos registrados en la tienda (arreglo que se agranda al agregar). */
	private String[] codigosDescuento;
	/** Porcentaje de descuento para empleados con su código (0.15 = 15 %). */
	private float descuentoEmpleado = 0.15f;
	/** Porcentaje de descuento para socios con su código (0.08 = 8 %). */
	private float descuentoSocioConCodigo = 0.08f;
	/** Porcentaje del IVA (0.19 = 19 %). */
	private float IVA = 0.19f;
	/** Historial de ventas de la tienda. */
	private List<VentaTienda> ventas;
	/** Productos a la venta; clave = nombre en minúsculas. */
	private LinkedHashMap<String, ArticuloTienda> inventario;
	/** Productos sugeridos pendientes de aprobación; clave = nombre en minúsculas. */
	private LinkedHashMap<String, ArticuloTienda> sugerencias;
	/** Contador para generar ids consecutivos ("VT-1", "VT-2"...). */
	private int contadorVentas;

	/**
	 * Crea una tienda vacía: sin códigos, ventas, productos ni sugerencias.
	 */
	public Tienda() {
		// Arreglo de longitud 0: todavía no hay códigos de descuento.
		codigosDescuento = new String[0];
		ventas = new ArrayList<>();
		inventario = new LinkedHashMap<>();
		sugerencias = new LinkedHashMap<>();
	}

	/**
	 * Agrega un producto nuevo al inventario.
	 *
	 * @param articulo producto a agregar
	 * @throws ElementoDuplicadoException si ya existe un producto con ese nombre
	 */
	public void agregarArticulo(ArticuloTienda articulo) throws ElementoDuplicadoException {
		// Regla: nombres únicos.
		if (getArticulo(articulo.getNombre()) != null) {
			throw new ElementoDuplicadoException("Ya existe el artículo " + articulo.getNombre() + " en la tienda");
		}
		// La clave se guarda en minúsculas (toLowerCase) para buscar sin importar mayúsculas.
		inventario.put(articulo.getNombre().toLowerCase(), articulo);
	}

	/**
	 * Busca un producto por nombre (sin importar mayúsculas).
	 *
	 * @param nombre nombre del producto
	 * @return el producto, o null si no existe
	 */
	public ArticuloTienda getArticulo(String nombre) {
		return inventario.get(nombre.toLowerCase());
	}

	/**
	 * Agrega unidades a un producto existente.
	 *
	 * @param nombre nombre del producto
	 * @param cantidad unidades que llegan
	 * @throws ElementoNoEncontradoException si el producto no existe
	 * @throws ValorInvalidoException si la cantidad no es mayor que cero
	 */
	public void abastecer(String nombre, int cantidad) throws ElementoNoEncontradoException, ValorInvalidoException {
		// La cantidad debe ser positiva.
		if (cantidad <= 0) {
			throw new ValorInvalidoException("La cantidad debe ser mayor que cero");
		}
		ArticuloTienda articulo = getArticulo(nombre);
		// El producto debe existir.
		if (articulo == null) {
			throw new ElementoNoEncontradoException("No existe el artículo " + nombre + " en la tienda");
		}
		// Se delega en Articulo.abastecer (las unidades entran a la bodega).
		articulo.abastecer(cantidad);
	}

	/**
	 * Registra la sugerencia de un producto nuevo (reemplaza otra con el mismo nombre).
	 *
	 * @param articulo producto sugerido
	 */
	public void sugerirArticulo(ArticuloTienda articulo) {
		sugerencias.put(articulo.getNombre().toLowerCase(), articulo);
	}

	/**
	 * Acepta una sugerencia: el producto pasa al inventario.
	 *
	 * @param nombre nombre del producto sugerido
	 * @throws ElementoNoEncontradoException si no hay una sugerencia con ese nombre
	 * @throws ElementoDuplicadoException si ya existe en el inventario
	 */
	public void aceptarSugerencia(String nombre) throws ElementoNoEncontradoException, ElementoDuplicadoException {
		ArticuloTienda articulo = sugerencias.get(nombre.toLowerCase());
		if (articulo == null) {
			throw new ElementoNoEncontradoException("No hay una sugerencia de " + nombre);
		}
		// Si agregarArticulo lanza la excepción de duplicado, la línea siguiente no se ejecuta y la sugerencia se conserva.
		agregarArticulo(articulo);
		sugerencias.remove(nombre.toLowerCase());
	}

	/**
	 * Rechaza y elimina una sugerencia.
	 *
	 * @param nombre nombre del producto sugerido
	 * @throws ElementoNoEncontradoException si no hay una sugerencia con ese nombre
	 */
	public void denegarSugerencia(String nombre) throws ElementoNoEncontradoException {
		// remove devuelve el valor borrado o null si la clave no estaba.
		if (sugerencias.remove(nombre.toLowerCase()) == null) {
			throw new ElementoNoEncontradoException("No hay una sugerencia de " + nombre);
		}
	}

	/**
	 * Registra un código de descuento nuevo. Si ya existía, no hace nada.
	 *
	 * @param codigo código a registrar
	 */
	public void agregarCodigoDescuento(String codigo) {
		// Si el código ya está, "return" sale del método sin hacer nada (evita duplicados).
		if (validarCodigoDescuento(codigo)) {
			return;
		}
		// Los arreglos tienen tamaño fijo: Arrays.copyOf crea uno nuevo con una posición más, copiando los códigos anteriores.
		codigosDescuento = Arrays.copyOf(codigosDescuento, codigosDescuento.length + 1);
		// El código nuevo va en la última posición (length - 1).
		codigosDescuento[codigosDescuento.length - 1] = codigo;
	}

	/**
	 * Indica si un código de descuento está registrado en la tienda.
	 *
	 * @param codigo código a revisar
	 * @return true si existe
	 */
	public Boolean validarCodigoDescuento(String codigo) {
		// Arrays.asList "ve" el arreglo como una lista para poder usar contains, que busca con equals.
		return Arrays.asList(codigosDescuento).contains(codigo);
	}

	/**
	 * Calcula el descuento de un código según quién compra:
	 * 15 % si es un empleado usando su propio código de tienda,
	 * 8 % si es un socio usando el código que se le asignó.
	 *
	 * @param comprador usuario que compra
	 * @param codigo código escrito
	 * @param subtotal valor sobre el que se aplica
	 * @return descuento en pesos, redondeado
	 * @throws CodigoDescuentoInvalidoException si el código no corresponde a ese comprador
	 */
	public float calcularDescuentoCodigo(Usuario comprador, String codigo, float subtotal) throws CodigoDescuentoInvalidoException {
		// Pattern matching: si el comprador es Empleado, se obtiene ya convertido en la variable "empleado"; "&&" solo evalúa lo segundo si lo primero es cierto.
		if (comprador instanceof Empleado empleado && codigo.equals(empleado.getCodigoDescuentoTienda())) {
			// Math.round redondea al peso entero más cercano.
			return Math.round(subtotal * descuentoEmpleado);
		}
		// Mismo patrón para un Socio con el código que le fue dado.
		if (comprador instanceof Socio socio && codigo.equals(socio.getCodigoDescuentoDado())) {
			return Math.round(subtotal * descuentoSocioConCodigo);
		}
		// Si ninguna regla aplica, el código no sirve para este usuario.
		throw new CodigoDescuentoInvalidoException("El código " + codigo + " no es válido para " + comprador.getUsername());
	}

	/**
	 * Registra una venta sin bono. <b>Sobrecarga</b> que llama a la versión completa con bono {@code null}.
	 *
	 * @param comprador usuario que compra
	 * @param nombres nombres de los productos
	 * @param cantidades unidades de cada producto (mismo orden)
	 * @param codigo código de descuento, o null / vacío si no se usa
	 * @param puntosRedimidos puntos usados como pago
	 * @return la venta registrada
	 * @throws ElementoNoEncontradoException si algún producto no existe
	 * @throws InventarioInsuficienteException si no hay unidades suficientes
	 * @throws CodigoDescuentoInvalidoException si el código no existe o no corresponde al comprador
	 * @throws ValorInvalidoException si los datos no son válidos o los puntos superan la compra
	 */
	public VentaTienda registrarVenta(Usuario comprador, String[] nombres, int[] cantidades, String codigo, float puntosRedimidos)
			throws ElementoNoEncontradoException, InventarioInsuficienteException, CodigoDescuentoInvalidoException,
			ValorInvalidoException {
		return registrarVenta(comprador, nombres, cantidades, codigo, puntosRedimidos, null);
	}

	/**
	 * Registra una venta completa: valida, calcula subtotal, descuento (bono o
	 * código) e IVA, crea la {@link VentaTienda}, descuenta el inventario y la
	 * guarda. Todas las validaciones se hacen antes de modificar el inventario.
	 *
	 * @param comprador usuario que compra
	 * @param nombres nombres de los productos
	 * @param cantidades unidades de cada producto (mismo orden)
	 * @param codigo código de descuento, o null / vacío si no se usa
	 * @param puntosRedimidos puntos usados como pago
	 * @param bono bono de descuento, o null; si hay bono, el código se ignora
	 * @return la venta registrada
	 * @throws ElementoNoEncontradoException si algún producto no existe
	 * @throws InventarioInsuficienteException si no hay unidades suficientes
	 * @throws CodigoDescuentoInvalidoException si el código no existe o no corresponde al comprador
	 * @throws ValorInvalidoException si los datos no son válidos o los puntos superan la compra
	 */
	public VentaTienda registrarVenta(Usuario comprador, String[] nombres, int[] cantidades, String codigo, float puntosRedimidos,
			BonoDescuento bono) throws ElementoNoEncontradoException, InventarioInsuficienteException,
			CodigoDescuentoInvalidoException, ValorInvalidoException {
		// Validación general: comprador presente, al menos un producto y arreglos del mismo tamaño.
		if (comprador == null || nombres == null
					|| cantidades == null || nombres.length == 0
					|| nombres.length != cantidades.length) {

				throw new ValorInvalidoException(
						"Los datos de la compra no son validos");
			}

		// Validación de cada línea: nombre no vacío (isBlank = vacío o solo espacios) y cantidad positiva.
		for (int i = 0; i < nombres.length; i++) {

				if (nombres[i] == null || nombres[i].isBlank()
						|| cantidades[i] <= 0) {

					throw new ValorInvalidoException(
							"Nombre o cantidad de articulo no valida");
				}
			}
		// Busca cada producto y acumula el subtotal (precio × cantidad).
		List<ArticuloTienda> articulos = new ArrayList<>();
		float subtotal = 0;
		for (int i = 0; i < nombres.length; i++) {
			ArticuloTienda articulo = getArticulo(nombres[i]);
			if (articulo == null) {
				throw new ElementoNoEncontradoException("No existe el artículo " + nombres[i] + " en la tienda");
			}
			articulos.add(articulo);
			subtotal += articulo.getPrecio() * cantidades[i];
		}
		// Revisa el stock de todo el pedido antes de descontar nada.
		if (!verificarDisponibilidad(nombres, cantidades)) {
			throw new InventarioInsuficienteException("No hay unidades suficientes para la compra");
		}
		// Descuento: el bono tiene prioridad; si no hay bono pero sí código, se valida y se calcula el del código.
		float descuento = 0;
		if (bono != null) {
			// El bono aplica su porcentaje sobre el subtotal.
			descuento = bono.calcularDescuento(subtotal);
		} else if (codigo != null && !codigo.isBlank()) {
			// El código debe estar registrado en la tienda...
			if (!validarCodigoDescuento(codigo)) {
				throw new CodigoDescuentoInvalidoException("El código " + codigo + " no existe");
			}
			// ...y además corresponder a este comprador (empleado o socio).
			descuento = calcularDescuentoCodigo(comprador, codigo, subtotal);
		}
		// Base gravable para el IVA.
		float base = subtotal - descuento - puntosRedimidos;
		// Los puntos no pueden ser negativos ni dejar la compra en negativo.
		if (puntosRedimidos < 0 || base < 0) {
			throw new ValorInvalidoException("Los puntos a redimir no pueden superar el valor de la compra");
		}
		// Crea la venta: id nuevo, fecha de hoy (LocalDate.now()) e IVA redondeado (Math.round) sobre la base.
		VentaTienda venta = new VentaTienda(generarId(), comprador, articulos, cantidades, LocalDate.now(), descuento,
				puntosRedimidos, Math.round(base * IVA));
		// Si se pagó con bono, se guarda su id en la venta.
		if (bono != null) {
			venta.setIdBono(bono.getIdPremio());
		}
		// Con todo validado, descuenta del inventario las unidades vendidas.
		for (int i = 0; i < articulos.size(); i++) {
			articulos.get(i).descontar(cantidades[i]);
		}
		// Guarda la venta en el historial y la devuelve.
		ventas.add(venta);
		return venta;
	}

	/**
	 * Comprueba si alcanza el inventario para todo el pedido, sumando primero las
	 * cantidades de productos repetidos. Supone que todos los nombres existen.
	 *
	 * @param nombres nombres de los productos
	 * @param cantidades unidades pedidas
	 * @return true si hay unidades suficientes
	 */
	private Boolean verificarDisponibilidad(String[] nombres, int[] cantidades) {
		// Mapa nombre -> cantidad total pedida.
		LinkedHashMap<String, Integer> pedido = new LinkedHashMap<>();
		for (int i = 0; i < nombres.length; i++) {
			// merge suma (Integer::sum) si el producto ya estaba en el pedido.
			pedido.merge(nombres[i].toLowerCase(), cantidades[i], Integer::sum);
		}
		// Compara lo pedido con lo disponible de cada producto distinto.
		for (String nombre : pedido.keySet()) {
			if (getArticulo(nombre).getDisponibilidad() < pedido.get(nombre)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Devuelve las ventas entre dos fechas, ambas incluidas.
	 *
	 * @param inicio primera fecha
	 * @param fin última fecha
	 * @return ventas en el rango
	 */
	public List<VentaTienda> getVentasEntre(LocalDate inicio, LocalDate fin) {
		List<VentaTienda> resultado = new ArrayList<>();
		for (VentaTienda venta : ventas) {
			// isBefore / isAfter de LocalDate: "ni antes del inicio ni después del fin" = dentro del rango.
			if (!venta.getFecha().isBefore(inicio) && !venta.getFecha().isAfter(fin)) {
				resultado.add(venta);
			}
		}
		return resultado;
	}

	/**
	 * Arma un texto con todo el inventario, un producto por línea.
	 *
	 * @return el inventario como texto
	 */
	public String consultarInventario() {
		// StringBuilder: concatenación eficiente de texto.
		StringBuilder texto = new StringBuilder("== Inventario tienda ==\n");
		for (ArticuloTienda articulo : inventario.values()) {
			// append(articulo) usa el toString() de ArticuloTienda.
			texto.append(articulo).append("\n");
		}
		return texto.toString();
	}

	/**
	 * Genera un id de venta que no esté usado ("VT-1", "VT-2"...).
	 *
	 * @return id nuevo
	 */
	private String generarId() {
		String id;
		// do-while: incrementa el contador y repite mientras el id ya exista.
		do {
			id = "VT-" + (++contadorVentas);
		} while (existeVenta(id));
		return id;
	}

	/**
	 * Indica si ya existe una venta con ese id.
	 *
	 * @param id id a buscar
	 * @return true si existe
	 */
	private boolean existeVenta(String id) {
		// Búsqueda lineal comparando el texto con equals.
		for (VentaTienda venta : ventas) {
			if (venta.getIdVenta().equals(id)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Devuelve los productos del inventario.
	 *
	 * @return copia en forma de lista
	 */
	public List<ArticuloTienda> getInventario() {
		// Se devuelve una lista nueva para que quien llame no pueda alterar el mapa interno.
		return new ArrayList<>(inventario.values());
	}

	/**
	 * Devuelve las sugerencias pendientes.
	 *
	 * @return copia en forma de lista
	 */
	public List<ArticuloTienda> getSugerencias() {
		return new ArrayList<>(sugerencias.values());
	}

	/**
	 * Devuelve el historial de ventas.
	 *
	 * @return la lista interna (no es copia)
	 */
	public List<VentaTienda> getVentas() {
		return ventas;
	}

	/**
	 * Devuelve los códigos de descuento registrados.
	 *
	 * @return el arreglo interno de códigos
	 */
	public String[] getCodigosDescuento() {
		return codigosDescuento;
	}

	/**
	 * Agrega una venta ya existente al historial sin validar ni descontar
	 * inventario (lo usa la persistencia al cargar datos).
	 *
	 * @param venta venta a agregar
	 */
	public void agregarVenta(VentaTienda venta) {
		ventas.add(venta);
	}
}

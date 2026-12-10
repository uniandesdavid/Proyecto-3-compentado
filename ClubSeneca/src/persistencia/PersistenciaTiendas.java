// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// ArrayList: lista de tamaño variable.
import java.util.ArrayList;
// HashMap: diccionario clave → valor; aquí, ubicación → unidades.
import java.util.HashMap;
// List: interfaz general de listas.
import java.util.List;

// Lista JSON de org.json ([ ... ]).
import org.json.JSONArray;
// Excepción unchecked de org.json cuando falta una clave o el tipo no coincide.
import org.json.JSONException;
// Objeto JSON de org.json ({ "clave": valor }).
import org.json.JSONObject;

// Fachada del modelo.
import controladores.CentralClubSeneca;
// Se lanza si se intenta agregar dos veces el mismo artículo al inventario.
import excepciones.ElementoDuplicadoException;
// Excepción propia para errores de persistencia.
import excepciones.PersistenciaException;
// Clase padre (abstracta) de todos los artículos.
import tiendas.Articulo;
// Clase padre de los artículos de la cafetería (Bebida y Snack).
import tiendas.ArticuloCafeteria;
// Artículo de la tienda deportiva (tiene categoría).
import tiendas.ArticuloTienda;
// Bebida de la cafetería (puede ser caliente).
import tiendas.Bebida;
// La cafetería del club.
import tiendas.Cafeteria;
// Snack de la cafetería (tiene alérgenos).
import tiendas.Snack;
// La tienda deportiva del club.
import tiendas.Tienda;
// Clase padre de las ventas.
import tiendas.Venta;
// Venta hecha en la cafetería.
import tiendas.VentaCafeteria;
// Venta hecha en la tienda deportiva.
import tiendas.VentaTienda;
// Usuario que hace una compra.
import usuarios.Usuario;

/**
 * Guarda y carga la tienda deportiva y la cafetería en el archivo "tiendas.json".
 * <p>
 * Formato del archivo:
 * <pre>
 * { "tienda":    { "codigosDescuento": [...], "inventario": [...], "sugerencias": [...], "ventas": [...] },
 *   "cafeteria": { "inventario": [...], "sugerencias": [...], "ventas": [...] } }
 * </pre>
 * Cada artículo guarda su "tipo" (ArticuloTienda, Bebida o Snack), nombre, precio, unidades por
 * ubicación y quién lo sugirió. Cada venta guarda su "tipo", comprador (username), fecha, puntos,
 * IVA, bono y los nombres y cantidades de los artículos.
 * <p>
 * La usa {@link CentralPersistencia}; se carga después de los usuarios (por los compradores).
 * Concepto de POO: herencia (extiende {@link Persistencia}), polimorfismo y comodines
 * genéricos ({@code List<? extends Articulo>}) para tratar con un solo método las listas
 * de artículos y de ventas de la tienda y de la cafetería.
 */
public class PersistenciaTiendas extends Persistencia {

	// Nombre del archivo que maneja esta clase (constante).
	private static final String ARCHIVO = "tiendas.json";

	/**
	 * Crea la persistencia de tiendas indicando su archivo a la clase padre.
	 */
	public PersistenciaTiendas() {
		// Llama al constructor de Persistencia con el nombre del archivo.
		super(ARCHIVO);
	}

	/**
	 * Escribe en "tiendas.json" el estado completo de la tienda y de la cafetería.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo de donde se leen la tienda y la cafetería
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	@Override
	public void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Referencias a la tienda y la cafetería del club.
		Tienda tienda = club.getTienda();
		Cafeteria cafeteria = club.getCafeteria();
		// Objeto JSON de la tienda: códigos de descuento, inventario, sugerencias y ventas.
		JSONObject jsonTienda = new JSONObject().put("codigosDescuento", textosAJSON(tienda.getCodigosDescuento()))
				.put("inventario", articulosAJSON(tienda.getInventario())).put("sugerencias", articulosAJSON(tienda.getSugerencias()))
				.put("ventas", ventasAJSON(tienda.getVentas()));
		// Objeto JSON de la cafetería: inventario, sugerencias y ventas (no tiene códigos de descuento).
		JSONObject jsonCafeteria = new JSONObject().put("inventario", articulosAJSON(cafeteria.getInventario()))
				.put("sugerencias", articulosAJSON(cafeteria.getSugerencias())).put("ventas", ventasAJSON(cafeteria.getVentas()));
		// Se anidan ambos objetos en uno solo y se escribe en el disco.
		escribirJSON(ruta, new JSONObject().put("tienda", jsonTienda).put("cafeteria", jsonCafeteria));
	}

	/**
	 * Lee "tiendas.json" y restaura los códigos, inventarios, sugerencias y ventas de la tienda y la cafetería.
	 * Primero se cargan los artículos y después las ventas, porque las ventas apuntan a artículos por su nombre.
	 *
	 * @param ruta ruta completa del archivo
	 * @param club fachada del modelo donde se restauran los datos
	 * @throws PersistenciaException si el archivo no se puede leer o sus datos son inválidos
	 */
	@Override
	public void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException {
		// Lee el archivo como JSONObject (método heredado).
		JSONObject json = leerJSON(ruta);
		try {
			// Referencias a la tienda y la cafetería del club, donde se restauran los datos.
			Tienda tienda = club.getTienda();
			Cafeteria cafeteria = club.getCafeteria();
			// Objeto anidado con los datos de la tienda.
			JSONObject jsonTienda = json.getJSONObject("tienda");
			// Restaura cada código de descuento.
			for (String codigo : textosDesdeJSON(jsonTienda.getJSONArray("codigosDescuento"))) {
				tienda.agregarCodigoDescuento(codigo);
			}
			// articulosDesdeJSON devuelve List<Articulo>; el cast (ArticuloTienda) convierte cada uno a la subclase que
			// pide la tienda (lanza ClassCastException si en el archivo hay un artículo de otro tipo).
			for (Articulo articulo : articulosDesdeJSON(jsonTienda.getJSONArray("inventario"))) {
				tienda.agregarArticulo((ArticuloTienda) articulo);
			}
			// Restaura los artículos sugeridos por los usuarios para la tienda.
			for (Articulo articulo : articulosDesdeJSON(jsonTienda.getJSONArray("sugerencias"))) {
				tienda.sugerirArticulo((ArticuloTienda) articulo);
			}
			// Objeto anidado con los datos de la cafetería.
			JSONObject jsonCafeteria = json.getJSONObject("cafeteria");
			// Restaura el inventario de la cafetería (cast a ArticuloCafeteria: Bebida o Snack).
			for (Articulo articulo : articulosDesdeJSON(jsonCafeteria.getJSONArray("inventario"))) {
				cafeteria.agregarArticulo((ArticuloCafeteria) articulo);
			}
			// Restaura las sugerencias de la cafetería.
			for (Articulo articulo : articulosDesdeJSON(jsonCafeteria.getJSONArray("sugerencias"))) {
				cafeteria.sugerirArticulo((ArticuloCafeteria) articulo);
			}
			// Ventas de la tienda: se reconstruyen y se convierten a VentaTienda.
			JSONArray ventas = jsonTienda.getJSONArray("ventas");
			for (int i = 0; i < ventas.length(); i++) {
				tienda.agregarVenta((VentaTienda) ventaDesdeJSON(ventas.getJSONObject(i), club));
			}
			// Se reutiliza la misma variable para las ventas de la cafetería.
			ventas = jsonCafeteria.getJSONArray("ventas");
			for (int i = 0; i < ventas.length(); i++) {
				cafeteria.agregarVenta((VentaCafeteria) ventaDesdeJSON(ventas.getJSONObject(i), club));
			}
		// JSONException: falta una clave; ClassCastException: un artículo o venta de tipo equivocado;
		// NullPointerException: un dato referenciado no existe; ElementoDuplicadoException: un artículo repetido en el inventario.
		} catch (JSONException | ClassCastException | NullPointerException | ElementoDuplicadoException e) {
			// Todos estos casos significan que el archivo es inválido.
			throw new PersistenciaException("Archivo " + ARCHIVO + " inválido: " + e.getMessage());
		}
	}

	/**
	 * Convierte una lista de artículos en un arreglo JSON.
	 *
	 * @param articulos lista de artículos; el comodín {@code ? extends Articulo} acepta List&lt;ArticuloTienda&gt;
	 *                  o List&lt;ArticuloCafeteria&gt; (los genéricos no son covariantes sin él)
	 * @return arreglo JSON con un objeto por artículo
	 */
	private JSONArray articulosAJSON(List<? extends Articulo> articulos) {
		// Arreglo JSON vacío.
		JSONArray lista = new JSONArray();
		// Cada elemento se puede leer como Articulo gracias al comodín.
		for (Articulo articulo : articulos) {
			lista.put(articuloAJSON(articulo));
		}
		return lista;
	}

	/**
	 * Convierte un arreglo JSON de artículos en una lista de artículos.
	 *
	 * @param json arreglo JSON leído del archivo
	 * @return lista con los artículos reconstruidos (de su subclase real)
	 */
	private List<Articulo> articulosDesdeJSON(JSONArray json) {
		// Lista vacía donde se acumulan los artículos.
		List<Articulo> articulos = new ArrayList<>();
		for (int i = 0; i < json.length(); i++) {
			// Reconstruye el artículo i y lo agrega a la lista.
			articulos.add(articuloDesdeJSON(json.getJSONObject(i)));
		}
		return articulos;
	}

	/**
	 * Convierte un artículo de cualquier tipo en un objeto JSON.
	 *
	 * @param articulo el artículo a convertir
	 * @return objeto JSON con los datos comunes y los propios de su subclase
	 */
	private JSONObject articuloAJSON(Articulo articulo) {
		// "ubicaciones" es un HashMap ubicación → unidades: new JSONObject(mapa) lo convierte directamente.
		// JSONObject.NULL es el valor null de JSON: se usa porque put(clave, null) quitaría la clave en vez de guardarla vacía.
		JSONObject json = new JSONObject().put("tipo", articulo.getClass().getSimpleName()).put("nombre", articulo.getNombre())
				.put("precio", articulo.getPrecio()).put("ubicaciones", new JSONObject(articulo.getUbicaciones()))
				.put("sugeridoPor", articulo.getSugeridoPor() == null ? JSONObject.NULL : articulo.getSugeridoPor());
		// Pattern matching: cada subclase guarda su dato propio.
		if (articulo instanceof ArticuloTienda articuloTienda) {
			json.put("categoria", articuloTienda.getCategoria());
		} else if (articulo instanceof Bebida bebida) {
			json.put("esCaliente", bebida.getEsCaliente());
		} else if (articulo instanceof Snack snack) {
			json.put("alergenos", textosAJSON(snack.getAlergenos()));
		}
		return json;
	}

	/**
	 * Reconstruye un artículo a partir de su objeto JSON, creando la subclase correcta.
	 *
	 * @param json objeto JSON de un artículo
	 * @return el artículo reconstruido con sus ubicaciones y quién lo sugirió
	 */
	private Articulo articuloDesdeJSON(JSONObject json) {
		// Datos comunes: nombre (texto) y precio (getFloat lo lee como decimal).
		String nombre = json.getString("nombre");
		float precio = json.getFloat("precio");
		// Switch expression: según el "tipo" crea una Bebida, un Snack o (por defecto) un ArticuloTienda.
		Articulo articulo = switch (json.getString("tipo")) {
		case "Bebida" -> new Bebida(nombre, precio, json.getBoolean("esCaliente"));
		case "Snack" -> new Snack(nombre, precio, textosDesdeJSON(json.getJSONArray("alergenos")));
		default -> new ArticuloTienda(nombre, precio, json.getString("categoria"));
		};
		// Mapa ubicación → unidades que se reconstruye.
		HashMap<String, Integer> ubicaciones = new HashMap<>();
		// Objeto JSON anidado con las ubicaciones.
		JSONObject jsonUbicaciones = json.getJSONObject("ubicaciones");
		// keySet devuelve los nombres de las ubicaciones (por ejemplo "bodega", "tienda").
		for (String ubicacion : jsonUbicaciones.keySet()) {
			// getInt lee las unidades de esa ubicación.
			ubicaciones.put(ubicacion, jsonUbicaciones.getInt(ubicacion));
		}
		articulo.setUbicaciones(ubicaciones);
		// has comprueba que exista la clave e isNull que su valor no sea JSONObject.NULL; solo entonces se restaura.
		if (json.has("sugeridoPor") && !json.isNull("sugeridoPor")) {
			articulo.setSugeridoPor(json.getString("sugeridoPor"));
		}
		return articulo;
	}

	/**
	 * Convierte una lista de ventas (de la tienda o de la cafetería) en un arreglo JSON.
	 *
	 * @param ventas lista de ventas; el comodín acepta List&lt;VentaTienda&gt; o List&lt;VentaCafeteria&gt;
	 * @return arreglo JSON con un objeto por venta
	 */
	private JSONArray ventasAJSON(List<? extends Venta> ventas) {
		// Arreglo JSON vacío.
		JSONArray lista = new JSONArray();
		for (Venta venta : ventas) {
			lista.put(ventaAJSON(venta));
		}
		return lista;
	}

	/**
	 * Convierte una venta en un objeto JSON.
	 *
	 * @param venta la venta a convertir
	 * @return objeto JSON con los datos comunes, los de su subclase y los nombres de los artículos
	 */
	private JSONObject ventaAJSON(Venta venta) {
		// Datos comunes; el comprador se guarda por su username y la fecha como AAAA-MM-DD.
		JSONObject json = new JSONObject().put("tipo", venta.getClass().getSimpleName()).put("idVenta", venta.getIdVenta())
				.put("comprador", venta.getComprador().getUsername()).put("fecha", fechaAJSON(venta.getFecha()))
				.put("puntosRedimidos", venta.getPuntosRedimidos()).put("iva", venta.getIva());
		// El bono de descuento es opcional: solo se guarda la clave si la venta usó uno.
		if (venta.getIdBono() != null) {
			json.put("idBono", venta.getIdBono());
		}
		// Arreglo con los nombres de los artículos vendidos.
		JSONArray articulos = new JSONArray();
		// Pattern matching: venta de la tienda.
		if (venta instanceof VentaTienda ventaTienda) {
			// forEach con lambda: agrega al arreglo el nombre de cada artículo de la venta.
			ventaTienda.getArticulos().forEach(articulo -> articulos.put(articulo.getNombre()));
			// Cantidades de cada artículo y descuento aplicado por código.
			json.put("cantidades", enterosAJSON(ventaTienda.getCantidades())).put("descuentoPorCodigo", ventaTienda.getDescuentoPorCodigo());
		// Venta de la cafetería.
		} else if (venta instanceof VentaCafeteria ventaCafeteria) {
			ventaCafeteria.getArticulos().forEach(articulo -> articulos.put(articulo.getNombre()));
			// Cantidades, propina y descuento de la venta de cafetería.
			json.put("cantidades", enterosAJSON(ventaCafeteria.getCantidades())).put("propina", ventaCafeteria.getPropina())
					.put("descuento", ventaCafeteria.getDescuento());
		}
		// put devuelve el mismo JSONObject, que se retorna con los artículos ya agregados.
		return json.put("articulos", articulos);
	}

	/**
	 * Reconstruye una venta a partir de su objeto JSON, buscando al comprador y los artículos ya cargados.
	 *
	 * @param json objeto JSON de una venta
	 * @param club fachada del modelo, para buscar al comprador y los artículos por nombre
	 * @return una VentaTienda o una VentaCafeteria, según el tipo guardado
	 */
	private Venta ventaDesdeJSON(JSONObject json, CentralClubSeneca club) {
		// Busca el usuario comprador por su username.
		Usuario comprador = club.getUsuarios().getUsuario(json.getString("comprador"));
		// Nombres y cantidades de los artículos de la venta (en el mismo orden).
		String[] nombres = textosDesdeJSON(json.getJSONArray("articulos"));
		int[] cantidades = enterosDesdeJSON(json.getJSONArray("cantidades"));
		// Si la venta fue de la tienda deportiva...
		if (json.getString("tipo").equals("VentaTienda")) {
			// ...se busca cada artículo en el inventario de la tienda por su nombre.
			List<ArticuloTienda> articulos = new ArrayList<>();
			for (String nombre : nombres) {
				articulos.add(club.getTienda().getArticulo(nombre));
			}
			// Crea la venta con todos sus datos; getFloat lee los valores decimales.
			VentaTienda ventaTienda = new VentaTienda(json.getString("idVenta"), comprador, articulos, cantidades,
					fechaDesdeJSON(json.getString("fecha")), json.getFloat("descuentoPorCodigo"), json.getFloat("puntosRedimidos"),
					json.getFloat("iva"));
			// optString(clave, null) devuelve el valor si existe o null si la venta no tenía bono (sin lanzar excepción).
			ventaTienda.setIdBono(json.optString("idBono", null));
			return ventaTienda;
		}
		// Si no, es una venta de la cafetería: se buscan sus artículos en la cafetería.
		List<ArticuloCafeteria> articulos = new ArrayList<>();
		for (String nombre : nombres) {
			articulos.add(club.getCafeteria().getArticulo(nombre));
		}
		// optFloat("descuento", 0) devuelve 0 si la clave no existe (archivos viejos sin descuento).
		VentaCafeteria ventaCafeteria = new VentaCafeteria(json.getString("idVenta"), comprador, articulos, cantidades,
				fechaDesdeJSON(json.getString("fecha")), json.getFloat("propina"), json.getFloat("puntosRedimidos"), json.getFloat("iva"),
				json.optFloat("descuento", 0));
		// El bono es opcional, igual que en la tienda.
		ventaCafeteria.setIdBono(json.optString("idBono", null));
		return ventaCafeteria;
	}
}

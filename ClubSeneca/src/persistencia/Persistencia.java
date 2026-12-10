// Paquete que guarda y carga los datos del club en archivos JSON.
package persistencia;

// IOException: excepción comprobada de Java que indica un fallo de entrada/salida (archivo inexistente, sin permisos, disco lleno...).
import java.io.IOException;
// StandardCharsets trae las codificaciones de texto estándar; UTF_8 permite guardar tildes y eñes sin que se dañen.
import java.nio.charset.StandardCharsets;
// Files tiene métodos estáticos para leer y escribir archivos completos de una sola vez.
import java.nio.file.Files;
// Path representa la ruta de un archivo en el disco (la API moderna "NIO" que reemplaza a java.io.File).
import java.nio.file.Path;
// LocalDate representa una fecha sin hora (año, mes, día).
import java.time.LocalDate;

// JSONArray es la lista de la librería org.json: equivale a [ ... ] en un archivo JSON.
import org.json.JSONArray;
// JSONException es la excepción (unchecked) que lanza org.json si el texto no es JSON válido o falta una clave.
import org.json.JSONException;
// JSONObject es el objeto de org.json: equivale a { "clave": valor, ... } en un archivo JSON.
import org.json.JSONObject;

// CentralClubSeneca es la fachada del modelo: desde ella se obtienen y se registran todos los datos.
import controladores.CentralClubSeneca;
// Excepción propia que envuelve cualquier error al leer o escribir los archivos.
import excepciones.PersistenciaException;

/**
 * Clase base de todas las clases de persistencia del club.
 * <p>
 * Responsabilidad: definir el contrato común (guardar y cargar un archivo) y ofrecer
 * utilidades compartidas para leer/escribir JSON en el disco y para convertir fechas,
 * arreglos de textos, de enteros y de horas a JSON y de vuelta.
 * <p>
 * Papel en el diseño: capa de persistencia. Cada subclase (PersistenciaUsuarios,
 * PersistenciaTiendas, PersistenciaTorneos...) se encarga de un archivo .json y de una
 * parte del modelo. {@link CentralPersistencia} las recorre todas para guardar o cargar
 * la sesión completa.
 * <p>
 * Concepto de POO: clase abstracta con métodos abstractos (patrón "plantilla"). No se
 * puede instanciar; obliga a cada subclase a implementar {@code guardar} y {@code cargar},
 * y les hereda los métodos {@code protected} de ayuda. Gracias al polimorfismo,
 * CentralPersistencia trata a todas como {@code Persistencia} sin saber cuál es cuál.
 */
public abstract class Persistencia {

	// Nombre del archivo .json que maneja esta persistencia (por ejemplo "club.json"). Es protected para que lo vean las subclases.
	protected String nombreArchivo;

	/**
	 * Crea la persistencia indicando el archivo del que se encarga.
	 * Las subclases lo llaman con {@code super(ARCHIVO)}.
	 *
	 * @param nombreArchivo nombre del archivo JSON, sin la carpeta (por ejemplo "torneos.json")
	 */
	public Persistencia(String nombreArchivo) {
		// Guarda el nombre recibido en el atributo del objeto.
		this.nombreArchivo = nombreArchivo;
	}

	/**
	 * Devuelve el nombre del archivo que maneja esta persistencia.
	 * Lo usa CentralPersistencia para armar la ruta completa.
	 *
	 * @return el nombre del archivo JSON
	 */
	public String getNombreArchivo() {
		return nombreArchivo;
	}

	/**
	 * Guarda en un archivo JSON la parte del modelo de la que se encarga la subclase.
	 * Método abstracto: no tiene cuerpo aquí; cada subclase lo implementa con {@code @Override}.
	 *
	 * @param ruta ruta completa del archivo donde se escribe
	 * @param club fachada del modelo de donde se leen los datos a guardar
	 * @throws PersistenciaException si no se puede escribir el archivo
	 */
	public abstract void guardar(String ruta, CentralClubSeneca club) throws PersistenciaException;

	/**
	 * Lee un archivo JSON y reconstruye con él la parte del modelo de la que se encarga la subclase.
	 * Método abstracto: cada subclase lo implementa.
	 *
	 * @param ruta ruta completa del archivo que se lee
	 * @param club fachada del modelo donde se registran los objetos reconstruidos
	 * @throws PersistenciaException si el archivo no se puede leer o su contenido no es válido
	 */
	public abstract void cargar(String ruta, CentralClubSeneca club) throws PersistenciaException;

	/**
	 * Lee un archivo completo del disco y lo convierte en un objeto JSON.
	 *
	 * @param ruta ruta del archivo a leer
	 * @return el objeto JSON que hay en el archivo
	 * @throws PersistenciaException si el archivo no se puede leer (IOException) o no contiene JSON válido (JSONException)
	 */
	protected JSONObject leerJSON(String ruta) throws PersistenciaException {
		// try: si alguna de estas llamadas falla, el control salta al catch de abajo.
		try {
			// Path.of convierte el texto de la ruta en un objeto Path.
			// Files.readString lee todo el archivo como un único String usando la codificación UTF-8.
			// new JSONObject(texto) analiza ("parsea") el texto y crea el objeto JSON en memoria.
			return new JSONObject(Files.readString(Path.of(ruta), StandardCharsets.UTF_8));
		// Multi-catch: atrapa con un solo bloque el error de lectura (IOException) o de formato (JSONException).
		} catch (IOException | JSONException e) {
			// Se "traduce" el error técnico a la excepción propia del club, conservando su mensaje con getMessage().
			throw new PersistenciaException("No se pudo leer " + ruta + ": " + e.getMessage());
		}
	}

	/**
	 * Escribe un objeto JSON en un archivo, reemplazando su contenido anterior.
	 *
	 * @param ruta ruta del archivo a escribir (se crea si no existe)
	 * @param json objeto JSON con los datos a guardar
	 * @throws PersistenciaException si ocurre un error de entrada/salida al escribir
	 */
	protected void escribirJSON(String ruta, JSONObject json) throws PersistenciaException {
		try {
			// json.toString(2) convierte el objeto a texto con sangría de 2 espacios, para que el archivo sea legible.
			// Files.writeString escribe ese texto en el archivo con UTF-8; si ya existía, lo sobrescribe.
			Files.writeString(Path.of(ruta), json.toString(2), StandardCharsets.UTF_8);
		// IOException es comprobada: el compilador obliga a capturarla o declararla.
		} catch (IOException e) {
			// Se envuelve en PersistenciaException para que el resto del programa solo maneje excepciones del club.
			throw new PersistenciaException("No se pudo escribir " + ruta + ": " + e.getMessage());
		}
	}

	/**
	 * Convierte una fecha en texto para guardarla en el JSON.
	 *
	 * @param fecha la fecha a convertir
	 * @return la fecha en formato ISO AAAA-MM-DD (por ejemplo "2026-12-10")
	 */
	protected String fechaAJSON(LocalDate fecha) {
		// LocalDate.toString devuelve siempre el formato ISO AAAA-MM-DD.
		return fecha.toString();
	}

	/**
	 * Convierte el texto guardado en el JSON de vuelta a una fecha.
	 *
	 * @param texto fecha en formato AAAA-MM-DD
	 * @return la fecha correspondiente
	 */
	protected LocalDate fechaDesdeJSON(String texto) {
		// LocalDate.parse convierte un texto AAAA-MM-DD en una fecha (lanza DateTimeParseException si el formato es otro).
		return LocalDate.parse(texto);
	}

	/**
	 * Convierte un arreglo de textos en un arreglo JSON.
	 *
	 * @param textos arreglo de String a guardar
	 * @return un JSONArray con los mismos textos en el mismo orden
	 */
	protected JSONArray textosAJSON(String[] textos) {
		// El constructor de JSONArray acepta un arreglo de Java y copia cada elemento.
		return new JSONArray(textos);
	}

	/**
	 * Convierte un arreglo JSON de textos en un arreglo de String.
	 *
	 * @param json arreglo JSON leído del archivo
	 * @return arreglo de String con los mismos valores
	 */
	protected String[] textosDesdeJSON(JSONArray json) {
		// json.length() devuelve cuántos elementos tiene el arreglo JSON; se crea un arreglo de Java del mismo tamaño.
		String[] textos = new String[json.length()];
		// Recorre cada posición del arreglo.
		for (int i = 0; i < textos.length; i++) {
			// json.getString(i) lee el elemento de la posición i como texto.
			textos[i] = json.getString(i);
		}
		return textos;
	}

	/**
	 * Convierte un arreglo de enteros en un arreglo JSON.
	 *
	 * @param enteros arreglo de int a guardar
	 * @return un JSONArray con los mismos números
	 */
	protected JSONArray enterosAJSON(int[] enteros) {
		// JSONArray también acepta arreglos de tipos primitivos como int[].
		return new JSONArray(enteros);
	}

	/**
	 * Convierte un arreglo JSON de números en un arreglo de int.
	 *
	 * @param json arreglo JSON leído del archivo
	 * @return arreglo de int con los mismos valores
	 */
	protected int[] enterosDesdeJSON(JSONArray json) {
		// Crea un arreglo de int del mismo tamaño que el arreglo JSON.
		int[] enteros = new int[json.length()];
		for (int i = 0; i < enteros.length; i++) {
			// json.getInt(i) lee el elemento de la posición i como número entero.
			enteros[i] = json.getInt(i);
		}
		return enteros;
	}

	/**
	 * Convierte un arreglo de horas (true = ocupada/activa, false = libre) en un arreglo JSON.
	 * Se usa para horarios de atención, turnos y disponibilidad por hora.
	 *
	 * @param horas arreglo de Boolean, una posición por hora del día
	 * @return un JSONArray de valores true/false
	 */
	protected JSONArray horasAJSON(Boolean[] horas) {
		// Boolean[] (con mayúscula) es un arreglo de objetos; JSONArray los guarda como true/false.
		return new JSONArray(horas);
	}

	/**
	 * Convierte un arreglo JSON de valores true/false en un arreglo de Boolean.
	 *
	 * @param json arreglo JSON leído del archivo
	 * @return arreglo de Boolean con una posición por hora
	 */
	protected Boolean[] horasDesdeJSON(JSONArray json) {
		// Crea un arreglo de Boolean del mismo tamaño.
		Boolean[] horas = new Boolean[json.length()];
		for (int i = 0; i < horas.length; i++) {
			// json.getBoolean(i) lee el elemento i como booleano; el autoboxing lo convierte de boolean a Boolean.
			horas[i] = json.getBoolean(i);
		}
		return horas;
	}
}

package tiendas;

// LocalDate (API java.time): fecha sin hora; aquí, el día en que se hizo la venta.
import java.time.LocalDate;

// Usuario: clase base de todos los usuarios; cualquier tipo de usuario puede ser comprador.
import usuarios.Usuario;

/**
 * Registro de una venta (o ingreso) del club: quién compró, cuándo, cuánto y con qué descuentos e impuestos.
 * <p>
 * Papel en el diseño: clase del <b>modelo</b>. Reúne las reglas de cálculo de
 * precio comunes a todos los ingresos:
 * <ul>
 * <li>subtotal = valor bruto de lo comprado;</li>
 * <li>base (ingreso sin impuestos) = subtotal − descuento − puntos redimidos;</li>
 * <li>total = base + IVA (impuesto);</li>
 * <li>puntos generados = 2% de la base (se le abonan al comprador).</li>
 * </ul>
 * <p>
 * Concepto de POO: <b>clase abstracta</b> con un <b>método abstracto</b>
 * ({@link #getRubro()}): cada subclase está obligada a implementarlo. Sus
 * subclases son {@link VentaTienda}, {@link VentaCafeteria} y
 * {@link PagoMensualidad}, que además <b>sobrescriben</b> {@link #calcularTotal()}
 * cuando su regla es distinta. Gracias al <b>polimorfismo</b>, los reportes pueden
 * tener una {@code List<Venta>} con ventas de distinto tipo y llamar a
 * {@code calcularTotal()} o {@code getRubro()} en cada una: Java ejecuta la
 * versión de la clase real del objeto.
 * <p>
 * La usan {@link Tienda}, {@link Cafeteria}, los reportes/gráficas de ingresos,
 * el sistema de puntos y bonos (premios) y la persistencia.
 */
public abstract class Venta {

	/** Identificador único de la venta (p. ej. "VT-3", "VC-7" o "MEN-usuario-periodo"). */
	protected String idVenta;
	/** Valor bruto de lo vendido (precio × cantidad, sumado), antes de descuentos e impuestos. */
	protected float valor;
	/** Puntos de fidelidad que el comprador usó como pago; cada punto descuenta un peso. */
	protected float puntosRedimidos;
	/** Fecha en que se hizo la venta. */
	protected LocalDate fecha;
	/** Valor del impuesto (IVA o impuesto al consumo) ya calculado en pesos, no el porcentaje. */
	protected float iva;
	/** Valor en pesos descontado por un código o un bono. */
	protected float descuento;
	/** Usuario que hizo la compra. */
	protected Usuario comprador;
	/** Identificador del bono de descuento usado en la venta; null si no se usó bono. */
	protected String idBono;

	/**
	 * Constructor común que usan las subclases con {@code super(...)}.
	 *
	 * @param idVenta identificador único de la venta
	 * @param comprador usuario que compra
	 * @param fecha fecha de la venta
	 * @param valor valor bruto
	 * @param descuento descuento en pesos
	 * @param puntosRedimidos puntos usados como pago
	 * @param iva impuesto en pesos
	 */
	public Venta(String idVenta, Usuario comprador, LocalDate fecha, float valor, float descuento, float puntosRedimidos, float iva) {
		// Se copian los parámetros a los atributos del objeto ("this." distingue el atributo del parámetro con el mismo nombre).
		this.idVenta = idVenta;
		this.comprador = comprador;
		this.fecha = fecha;
		this.valor = valor;
		this.descuento = descuento;
		this.puntosRedimidos = puntosRedimidos;
		this.iva = iva;
	}

	/**
	 * Devuelve el identificador de la venta.
	 *
	 * @return el id
	 */
	public String getIdVenta() {
		return idVenta;
	}

	/**
	 * Devuelve el valor bruto.
	 *
	 * @return el valor bruto
	 */
	public float getValor() {
		return valor;
	}

	/**
	 * Devuelve los puntos redimidos.
	 *
	 * @return los puntos usados como pago
	 */
	public float getPuntosRedimidos() {
		return puntosRedimidos;
	}

	/**
	 * Devuelve la fecha de la venta.
	 *
	 * @return la fecha
	 */
	public LocalDate getFecha() {
		return fecha;
	}

	/**
	 * Devuelve el impuesto cobrado en pesos.
	 *
	 * @return el impuesto
	 */
	public float getIva() {
		return iva;
	}

	/**
	 * Devuelve el descuento aplicado en pesos.
	 *
	 * @return el descuento
	 */
	public float getDescuento() {
		return descuento;
	}

	/**
	 * Devuelve el comprador.
	 *
	 * @return el usuario que compró
	 */
	public Usuario getComprador() {
		return comprador;
	}

	/**
	 * Devuelve el id del bono usado.
	 *
	 * @return id del bono, o null si no se usó
	 */
	public String getIdBono() {
		return idBono;
	}

	/**
	 * Marca la venta como pagada con un bono de descuento.
	 *
	 * @param idBono identificador del bono
	 */
	public void setIdBono(String idBono) {
		this.idBono = idBono;
	}

	/**
	 * Parte del descuento que se debe a un bono (para los reportes de premios).
	 *
	 * @return el descuento si se usó un bono; 0 si no
	 */
	public float getDescuentoPorBono() {
		// Ternario: si no hay bono el descuento por bono es 0; si lo hay, todo el descuento vino del bono.
		return idBono == null ? 0 : descuento;
	}

	/**
	 * Lo que realmente ingresa al club sin contar el impuesto (la "base").
	 *
	 * @return subtotal − descuento − puntos redimidos
	 */
	public float calcularIngresoSinImpuestos() {
		// Se llama a calcularSubtotal() (y no a "valor") para que, si una subclase lo sobrescribe, se use su versión.
		return calcularSubtotal() - descuento - puntosRedimidos;
	}

	/**
	 * Subtotal (valor bruto) de la venta.
	 *
	 * @return el valor bruto
	 */
	public float calcularSubtotal() {
		return valor;
	}

	/**
	 * Total que paga el comprador. Las subclases lo sobrescriben si su regla es distinta
	 * (la cafetería suma la propina; la mensualidad no tiene descuentos ni impuesto).
	 *
	 * @return base + impuesto
	 */
	public float calcularTotal() {
		return calcularSubtotal() - descuento - puntosRedimidos + iva;
	}

	/**
	 * Puntos de fidelidad que gana el comprador con esta venta: 2% de la base (sin impuesto).
	 *
	 * @return puntos generados
	 */
	public float calcularPuntosGenerados() {
		// 0.02f es un literal float (la "f" lo indica): equivale al 2 %.
		return (calcularSubtotal() - descuento - puntosRedimidos) * 0.02f;
	}

	/**
	 * Rubro o fuente del ingreso ("tienda", "cafeteria", "mensualidades").
	 * Es un <b>método abstracto</b>: no tiene cuerpo aquí y cada subclase concreta debe implementarlo.
	 *
	 * @return nombre del rubro
	 */
	public abstract String getRubro();

	/**
	 * Resumen de la venta en una línea, con todos los valores del cálculo.
	 *
	 * @return descripción de la venta
	 */
	@Override
	public String toString() {
		// Base gravable: subtotal menos descuento y puntos.
		float base = calcularSubtotal() - descuento - puntosRedimidos;
		// String.format arma el texto con marcadores: %s inserta un texto y %.0f un número decimal redondeado a 0 decimales.
		// getRubro() y calcularTotal() son polimórficos: se usa la versión de la subclase real.
		return String.format(
				"%s | %s | %s | comprador: %s | valor bruto: %.0f | descuento: %.0f | puntos redimidos: %.0f | subtotal: %.0f | impuesto: %.0f | total: %.0f",
				fecha, getRubro(), idVenta, comprador.getUsername(), calcularSubtotal(), descuento, puntosRedimidos, base, iva,
				calcularTotal());
	}
}

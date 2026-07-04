package club;

/**
 * Clase que modela una factura en el club.
 */
public class Factura {

    // -----------------------------------------------------------------
    // Atributos
    // -----------------------------------------------------------------

    /** Descripcion del consumo que genero esta factura. */
    private String concepto;

    /** Valor del consumo que genero la factura. */
    private double valor;

    /** Nombre de la persona que hizo el consumo. */
    private String nombre;

    // -----------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------

    /**
     * Construye una factura asociada a un consumo.
     * @param pNombre  Nombre de quien consumio. pNombre != null && pNombre != "".
     * @param pConcepto Descripcion del consumo. pConcepto != null && pConcepto != "".
     * @param pValor   Valor del consumo. pValor > 0.
     */
    public Factura(String pNombre, String pConcepto, double pValor) {
        nombre = pNombre;
        concepto = pConcepto;
        valor = pValor;
    }

    // -----------------------------------------------------------------
    // Metodos
    // -----------------------------------------------------------------

    /** @return El concepto de la factura. */
    public String darConcepto() {
        return concepto;
    }

    /** @return El valor de la factura. */
    public double darValor() {
        return valor;
    }

    /** @return El nombre asociado a la factura. */
    public String darNombre() {
        return nombre;
    }

    /** @return Representacion textual: concepto $valor (nombre). */
    @Override
    public String toString() {
        return concepto + "    $" + valor + "    (" + nombre + ")";
    }
}

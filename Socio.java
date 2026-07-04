package club;

import java.util.ArrayList;
import club.excepciones.AutorizadoConFacturaPendienteException;
import club.excepciones.AutorizadoYaExisteException;
import club.excepciones.FondosInsuficientesException;
import club.excepciones.MontoMaximoExcedidoException;
import club.excepciones.SocioEsMismoAutorizadoException;

/**
 * Clase que modela un socio del club.
 */
public class Socio {

    // -----------------------------------------------------------------
    // Enumeraciones
    // -----------------------------------------------------------------

    /** Tipos de suscripcion disponibles. */
    public enum Tipo {
        VIP,
        REGULAR
    }

    // -----------------------------------------------------------------
    // Constantes
    // -----------------------------------------------------------------

    /** Fondos iniciales para socios regulares. */
    public static final double FONDOS_INICIALES_REGULARES = 50;

    /** Fondos iniciales para socios VIP. */
    public static final double FONDOS_INICIALES_VIP = 100;

    /** Fondos maximos para socios regulares. */
    public static final double MONTO_MAXIMO_REGULARES = 1000;

    /** Fondos maximos para socios VIP. */
    public static final double MONTO_MAXIMO_VIP = 5000;

    // -----------------------------------------------------------------
    // Atributos
    // -----------------------------------------------------------------

    private String cedula;
    private String nombre;
    private double fondos;
    private Tipo tipoSubscripcion;
    private ArrayList<Factura> facturas;
    private ArrayList<String> autorizados;

    // -----------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------

    /**
     * Crea un socio con los datos dados e inicializa sus fondos segun el tipo.
     * @param pCedula  Cedula del socio.
     * @param pNombre  Nombre del socio.
     * @param pTipo    Tipo de suscripcion.
     */
    public Socio(String pCedula, String pNombre, Tipo pTipo) {
        cedula = pCedula;
        nombre = pNombre;
        tipoSubscripcion = pTipo;

        fondos = (tipoSubscripcion == Tipo.VIP)
                ? FONDOS_INICIALES_VIP
                : FONDOS_INICIALES_REGULARES;

        facturas = new ArrayList<>();
        autorizados = new ArrayList<>();
    }

    // -----------------------------------------------------------------
    // Metodos de consulta
    // -----------------------------------------------------------------

    /** @return Nombre del socio. */
    public String darNombre() { return nombre; }

    /** @return Cedula del socio. */
    public String darCedula() { return cedula; }

    /** @return Fondos disponibles. */
    public double darFondos() { return fondos; }

    /** @return Tipo de suscripcion. */
    public Tipo darTipo() { return tipoSubscripcion; }

    /** @return Lista de facturas pendientes. */
    public ArrayList<Factura> darFacturas() { return facturas; }

    /** @return Lista de nombres autorizados. */
    public ArrayList<String> darAutorizados() { return autorizados; }

    // -----------------------------------------------------------------
    // Metodos privados de apoyo
    // -----------------------------------------------------------------

    /**
     * Indica si ya existe un autorizado con el nombre dado.
     * @param pNombreAutorizado Nombre a verificar.
     * @return true si ya existe, false si no.
     */
    private boolean existeAutorizado(String pNombreAutorizado) {
        for (String autorizado : autorizados) {
            if (autorizado.equals(pNombreAutorizado)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Indica si el autorizado tiene alguna factura sin pagar.
     * @param pNombreAutorizado Nombre del autorizado.
     * @return true si tiene factura pendiente, false si no.
     */
    private boolean tieneFacturaAsociada(String pNombreAutorizado) {
        for (Factura factura : facturas) {
            if (factura.darNombre().equals(pNombreAutorizado)) {
                return true;
            }
        }
        return false;
    }

    // -----------------------------------------------------------------
    // Metodos de operacion
    // -----------------------------------------------------------------

    /**
     * Aumenta los fondos del socio en el valor dado.
     * @param pFondos Valor a agregar. pFondos > 0.
     * @throws MontoMaximoExcedidoException si se superaria el tope maximo.
     */
    public void aumentarFondos(double pFondos) throws MontoMaximoExcedidoException {
        double tope = (tipoSubscripcion == Tipo.VIP) ? MONTO_MAXIMO_VIP : MONTO_MAXIMO_REGULARES;
        if (pFondos + fondos > tope) {
            throw new MontoMaximoExcedidoException(tope);
        }
        fondos += pFondos;
    }

    /**
     * Registra un consumo generando una nueva factura.
     * @param pNombre   Quien realizo el consumo.
     * @param pConcepto Descripcion del consumo.
     * @param pValor    Valor del consumo. pValor >= 0.
     * @throws FondosInsuficientesException si no hay fondos para cubrir el consumo.
     */
    public void registrarConsumo(String pNombre, String pConcepto, double pValor)
            throws FondosInsuficientesException {
        if (pValor > fondos) {
            throw new FondosInsuficientesException(fondos, pValor);
        }
        facturas.add(new Factura(pNombre, pConcepto, pValor));
    }

    /**
     * Agrega una persona autorizada al socio.
     * @param pNombreAutorizado Nombre de la persona a autorizar.
     * @throws SocioEsMismoAutorizadoException  si el nombre coincide con el del socio.
     * @throws FondosInsuficientesException      si el socio no tiene fondos.
     * @throws AutorizadoYaExisteException       si ya esta registrado ese autorizado.
     */
    public void agregarAutorizado(String pNombreAutorizado)
            throws SocioEsMismoAutorizadoException,
                   FondosInsuficientesException,
                   AutorizadoYaExisteException {

        if (pNombreAutorizado.equals(nombre)) {
            throw new SocioEsMismoAutorizadoException();
        }
        if (fondos == 0) {
            throw new FondosInsuficientesException(fondos, 1);
        }
        if (existeAutorizado(pNombreAutorizado)) {
            throw new AutorizadoYaExisteException(pNombreAutorizado);
        }
        autorizados.add(pNombreAutorizado);
    }

    /**
     * Elimina un autorizado de la lista del socio.
     * @param pNombreAutorizado Nombre del autorizado a eliminar.
     * @throws AutorizadoConFacturaPendienteException si tiene facturas sin pagar.
     */
    public void eliminarAutorizado(String pNombreAutorizado)
            throws AutorizadoConFacturaPendienteException {

        if (tieneFacturaAsociada(pNombreAutorizado)) {
            throw new AutorizadoConFacturaPendienteException(pNombreAutorizado);
        }
        for (int i = 0; i < autorizados.size(); i++) {
            if (autorizados.get(i).equals(pNombreAutorizado)) {
                autorizados.remove(i);
                return;
            }
        }
    }

    /**
     * Paga la factura en el indice dado y descuenta los fondos.
     * @param pIndiceFactura Indice de la factura a pagar. pIndiceFactura >= 0.
     * @throws FondosInsuficientesException si no hay fondos para pagar la factura.
     */
    public void pagarFactura(int pIndiceFactura) throws FondosInsuficientesException {
        Factura factura = facturas.get(pIndiceFactura);
        if (factura.darValor() > fondos) {
            throw new FondosInsuficientesException(fondos, factura.darValor());
        }
        fondos -= factura.darValor();
        facturas.remove(pIndiceFactura);
    }

    /** @return "cedula - nombre". */
    @Override
    public String toString() {
        return cedula + " - " + nombre;
    }
}

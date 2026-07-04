package club;

import java.util.ArrayList;
import club.Socio.Tipo;
import club.excepciones.AutorizadoConFacturaPendienteException;
import club.excepciones.AutorizadoYaExisteException;
import club.excepciones.FondosInsuficientesException;
import club.excepciones.MaximoVIPAlcanzadoException;
import club.excepciones.MontoMaximoExcedidoException;
import club.excepciones.SocioEsMismoAutorizadoException;
import club.excepciones.SocioNoEliminableException;
import club.excepciones.SocioNoExisteException;
import club.excepciones.SocioYaExisteException;

/**
 * Clase que modela un club social.
 */
public class Club {

    // -----------------------------------------------------------------
    // Constantes
    // -----------------------------------------------------------------

    /** Maximo de socios VIP permitidos en el club. */
    public static final int MAXIMO_VIP = 3;

    // -----------------------------------------------------------------
    // Atributos
    // -----------------------------------------------------------------

    /** Lista de socios del club. */
    private ArrayList<Socio> socios;

    // -----------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------

    /**
     * Inicializa el club con una lista vacia de socios.
     */
    public Club() {
        socios = new ArrayList<>();
    }

    // -----------------------------------------------------------------
    // Metodos de consulta
    // -----------------------------------------------------------------

    /** @return Lista completa de socios del club. */
    public ArrayList<Socio> darSocios() {
        return socios;
    }

    /**
     * Busca y retorna el socio con la cedula dada.
     * @param pCedulaSocio Cedula a buscar.
     * @return El socio encontrado, o null si no existe.
     */
    public Socio buscarSocio(String pCedulaSocio) {
        for (Socio socio : socios) {
            if (socio.darCedula().equals(pCedulaSocio)) {
                return socio;
            }
        }
        return null;
    }

    /**
     * Cuenta cuantos socios VIP hay actualmente en el club.
     * @return Numero de socios VIP.
     */
    public int contarSociosVIP() {
        int conteo = 0;
        for (Socio socio : socios) {
            if (socio.darTipo() == Tipo.VIP) {
                conteo++;
            }
        }
        return conteo;
    }

    // -----------------------------------------------------------------
    // Metodos de operacion
    // -----------------------------------------------------------------

    /**
     * Afilia un nuevo socio al club.
     * @param pCedula Cedula del nuevo socio.
     * @param pNombre Nombre del nuevo socio.
     * @param pTipo   Tipo de suscripcion (VIP o REGULAR).
     * @throws SocioYaExisteException      si ya existe un socio con esa cedula.
     * @throws MaximoVIPAlcanzadoException si se intenta afiliar un VIP y ya se llego al limite.
     */
    public void afiliarSocio(String pCedula, String pNombre, Tipo pTipo)
            throws SocioYaExisteException, MaximoVIPAlcanzadoException {

        if (buscarSocio(pCedula) != null) {
            throw new SocioYaExisteException(pCedula);
        }
        if (pTipo == Tipo.VIP && contarSociosVIP() == MAXIMO_VIP) {
            throw new MaximoVIPAlcanzadoException();
        }
        socios.add(new Socio(pCedula, pNombre, pTipo));
    }

    /**
     * Retorna la lista de autorizados de un socio (incluye el nombre del socio primero).
     * @param pCedulaSocio Cedula del socio.
     * @return Lista con el nombre del socio seguido de sus autorizados.
     * @throws SocioNoExisteException si el socio no existe.
     */
    public ArrayList<String> darAutorizadosSocio(String pCedulaSocio)
            throws SocioNoExisteException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        ArrayList<String> autorizados = new ArrayList<>();
        autorizados.add(s.darNombre());
        autorizados.addAll(s.darAutorizados());
        return autorizados;
    }

    /**
     * Agrega una persona autorizada al socio indicado.
     * @param pCedulaSocio       Cedula del socio.
     * @param pNombreAutorizado  Nombre del nuevo autorizado.
     * @throws SocioNoExisteException            si el socio no existe.
     * @throws SocioEsMismoAutorizadoException   si el autorizado es el mismo socio.
     * @throws FondosInsuficientesException       si el socio no tiene fondos.
     * @throws AutorizadoYaExisteException        si el autorizado ya fue registrado.
     */
    public void agregarAutorizadoSocio(String pCedulaSocio, String pNombreAutorizado)
            throws SocioNoExisteException,
            SocioEsMismoAutorizadoException,
            FondosInsuficientesException,
            AutorizadoYaExisteException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        s.agregarAutorizado(pNombreAutorizado);
    }

    /**
     * Elimina una persona autorizada del socio indicado.
     * @param pCedulaSocio       Cedula del socio.
     * @param pNombreAutorizado  Nombre del autorizado a eliminar.
     * @throws SocioNoExisteException                   si el socio no existe.
     * @throws AutorizadoConFacturaPendienteException   si el autorizado tiene facturas sin pagar.
     */
    public void eliminarAutorizadoSocio(String pCedulaSocio, String pNombreAutorizado)
            throws SocioNoExisteException, AutorizadoConFacturaPendienteException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        s.eliminarAutorizado(pNombreAutorizado);
    }

    /**
     * Registra un consumo en la cuenta del socio indicado.
     * @param pCedulaSocio    Cedula del socio.
     * @param pNombreCliente  Nombre de quien consume.
     * @param pConcepto       Descripcion del consumo.
     * @param pValor          Valor del consumo. pValor >= 0.
     * @throws SocioNoExisteException        si el socio no existe.
     * @throws FondosInsuficientesException  si no hay fondos suficientes.
     */
    public void registrarConsumo(String pCedulaSocio, String pNombreCliente,
                                 String pConcepto, double pValor)
            throws SocioNoExisteException, FondosInsuficientesException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        s.registrarConsumo(pNombreCliente, pConcepto, pValor);
    }

    /**
     * Retorna las facturas pendientes del socio indicado.
     * @param pCedulaSocio Cedula del socio.
     * @return Lista de facturas del socio.
     * @throws SocioNoExisteException si el socio no existe.
     */
    public ArrayList<Factura> darFacturasSocio(String pCedulaSocio)
            throws SocioNoExisteException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        return s.darFacturas();
    }

    /**
     * Paga la factura en el indice dado del socio indicado.
     * @param pCedulaSocio    Cedula del socio.
     * @param pFacturaIndice  Indice de la factura a pagar.
     * @throws SocioNoExisteException        si el socio no existe.
     * @throws FondosInsuficientesException  si no hay fondos suficientes.
     */
    public void pagarFacturaSocio(String pCedulaSocio, int pFacturaIndice)
            throws SocioNoExisteException, FondosInsuficientesException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        s.pagarFactura(pFacturaIndice);
    }

    /**
     * Aumenta los fondos del socio indicado.
     * @param pCedulaSocio Cedula del socio.
     * @param pValor       Monto a agregar. pValor > 0.
     * @throws SocioNoExisteException       si el socio no existe.
     * @throws MontoMaximoExcedidoException si se superaria el tope maximo.
     */
    public void aumentarFondosSocio(String pCedulaSocio, double pValor)
            throws SocioNoExisteException, MontoMaximoExcedidoException {

        Socio s = buscarSocio(pCedulaSocio);
        if (s == null) {
            throw new SocioNoExisteException(pCedulaSocio);
        }
        s.aumentarFondos(pValor);
    }

    // -----------------------------------------------------------------
    // Metodos nuevos requeridos
    // -----------------------------------------------------------------

    /**
     * Calcula el total de consumos (suma de facturas pendientes) del socio con la cedula dada.
     * Si no existe afiliacion retorna -1 como indicador de error (se debe manejar la condicion).
     * Nota: retorna 0 cuando el socio no tiene consumos registrados.
     *
     * @param pCedula Cedula del socio.
     * @return Total de consumos del socio.
     * @throws SocioNoExisteException si no existe un socio con dicha cedula.
     */
    public double totalConsumosSocio(String pCedula) throws SocioNoExisteException {
        Socio s = buscarSocio(pCedula);
        if (s == null) {
            throw new SocioNoExisteException(pCedula);
        }
        double total = 0;
        for (Factura factura : s.darFacturas()) {
            total += factura.darValor();
        }
        return total;
    }

    /**
     * Indica si el socio con la cedula dada puede ser eliminado del club.
     * Evalua cuatro condiciones de impedimento:
     * <ul>
     *   <li>El socio no existe.</li>
     *   <li>El socio es de tipo VIP.</li>
     *   <li>El socio tiene facturas pendientes de pago.</li>
     *   <li>El socio tiene mas de un autorizado.</li>
     * </ul>
     *
     * @param pCedula Cedula del socio.
     * @return true si el socio puede ser eliminado.
     * @throws SocioNoExisteException      si no hay un socio con esa cedula.
     * @throws SocioNoEliminableException  si el socio existe pero no puede eliminarse.
     */
    public boolean sePuedeEliminarSocio(String pCedula)
            throws SocioNoExisteException, SocioNoEliminableException {

        Socio s = buscarSocio(pCedula);

        if (s == null) {
            throw new SocioNoExisteException(pCedula);
        }
        if (s.darTipo() == Tipo.VIP) {
            throw new SocioNoEliminableException("los socios VIP no pueden ser eliminados.");
        }
        if (!s.darFacturas().isEmpty()) {
            throw new SocioNoEliminableException(
                    "el socio tiene " + s.darFacturas().size() + " factura(s) pendiente(s) de pago.");
        }
        if (s.darAutorizados().size() > 1) {
            throw new SocioNoEliminableException(
                    "el socio tiene " + s.darAutorizados().size() + " autorizados (maximo 1).");
        }
        return true;
    }

    // -----------------------------------------------------------------
    // Metodos de extension
    // -----------------------------------------------------------------

    /** @return Resultado extension 1. */
    public String metodo1() { return "respuesta1"; }

    /** @return Resultado extension 2. */
    public String metodo2() { return "respuesta2"; }
}

package club;

import java.util.ArrayList;
import java.util.Scanner;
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
 * Clase principal con menu interactivo para administrar el club social.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Club club = new Club();
        int op;

        do {
            System.out.println("\n===== CLUB SOCIAL =====");
            System.out.println("1.  Afiliar un socio al club");
            System.out.println("2.  Registrar persona autorizada");
            System.out.println("3.  Pagar una factura");
            System.out.println("4.  Registrar un consumo");
            System.out.println("5.  Aumentar fondos de un socio");
            System.out.println("6.  Ver total de consumos de un socio");
            System.out.println("7.  Verificar si un socio puede ser eliminado");
            System.out.println("8.  Salir");
            System.out.print("Ingrese una opcion: ");

            try {
                op = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opcion invalida. Ingrese un numero del 1 al 8.");
                op = 0;
                continue;
            }

            switch (op) {

                case 1: {
                    // ── Afiliar socio ──────────────────────────────────────
                    System.out.print("Cedula: ");
                    String cedula = sc.nextLine().trim();
                    System.out.print("Nombre: ");
                    String nombre = sc.nextLine().trim();
                    System.out.print("Tipo (1=VIP, 2=REGULAR): ");
                    String tipoStr = sc.nextLine().trim();
                    Tipo tipo = tipoStr.equals("1") ? Tipo.VIP : Tipo.REGULAR;

                    try {
                        club.afiliarSocio(cedula, nombre, tipo);
                        System.out.println("Socio afiliado correctamente.");
                    } catch (SocioYaExisteException | MaximoVIPAlcanzadoException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }

                case 2: {
                    // ── Registrar autorizado ───────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();
                    System.out.print("Nombre del autorizado: ");
                    String nomAut = sc.nextLine().trim();

                    try {
                        club.agregarAutorizadoSocio(cedSocio, nomAut);
                        System.out.println("Autorizado registrado correctamente.");
                    } catch (SocioNoExisteException | SocioEsMismoAutorizadoException
                             | FondosInsuficientesException | AutorizadoYaExisteException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }

                case 3: {
                    // ── Pagar factura ──────────────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();

                    try {
                        ArrayList<Factura> facturas = club.darFacturasSocio(cedSocio);
                        if (facturas.isEmpty()) {
                            System.out.println("El socio no tiene facturas pendientes.");
                            break;
                        }
                        System.out.println("Facturas pendientes:");
                        for (int i = 0; i < facturas.size(); i++) {
                            System.out.println("  [" + i + "] " + facturas.get(i));
                        }
                        System.out.print("Indice de la factura a pagar: ");
                        int indice = Integer.parseInt(sc.nextLine().trim());
                        club.pagarFacturaSocio(cedSocio, indice);
                        System.out.println("Factura pagada correctamente.");
                    } catch (SocioNoExisteException | FondosInsuficientesException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        System.out.println("Error: indice de factura invalido.");
                    }
                    break;
                }

                case 4: {
                    // ── Registrar consumo ──────────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();
                    System.out.print("Nombre de quien consume: ");
                    String nomCliente = sc.nextLine().trim();
                    System.out.print("Concepto del consumo: ");
                    String concepto = sc.nextLine().trim();
                    System.out.print("Valor del consumo: ");

                    try {
                        double valor = Double.parseDouble(sc.nextLine().trim());
                        club.registrarConsumo(cedSocio, nomCliente, concepto, valor);
                        System.out.println("Consumo registrado correctamente.");
                    } catch (SocioNoExisteException | FondosInsuficientesException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: valor invalido.");
                    }
                    break;
                }

                case 5: {
                    // ── Aumentar fondos ────────────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();
                    System.out.print("Monto a agregar: ");

                    try {
                        double monto = Double.parseDouble(sc.nextLine().trim());
                        club.aumentarFondosSocio(cedSocio, monto);
                        System.out.println("Fondos aumentados correctamente.");
                    } catch (SocioNoExisteException | MontoMaximoExcedidoException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: monto invalido.");
                    }
                    break;
                }

                case 6: {
                    // ── Total de consumos ──────────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();

                    try {
                        double total = club.totalConsumosSocio(cedSocio);
                        System.out.println("Total de consumos pendientes: $" + total);
                    } catch (SocioNoExisteException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }

                case 7: {
                    // ── Verificar eliminacion ──────────────────────────────
                    System.out.print("Cedula del socio: ");
                    String cedSocio = sc.nextLine().trim();

                    try {
                        boolean puede = club.sePuedeEliminarSocio(cedSocio);
                        if (puede) {
                            System.out.println("El socio SI puede ser eliminado.");
                        }
                    } catch (SocioNoExisteException | SocioNoEliminableException e) {
                        System.out.println("Resultado: " + e.getMessage());
                    }
                    break;
                }

                case 8: {
                    System.out.println("Hasta luego!");
                    break;
                }

                default:
                    System.out.println("Opcion invalida. Ingrese un numero del 1 al 8.");
            }

        } while (op != 8);

        sc.close();
    }
}

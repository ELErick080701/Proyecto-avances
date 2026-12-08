package stockmanager;

import java.util.Scanner;

/**
 * Clase principal que controla el menu y el flujo del sistema de inventario.
 *
 * @author Erick
 */
public class StockManager {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ListaProductos inventario = new ListaProductos(); // Lista enlazada para el catalogo
        PilaUndo pilaUndo = new PilaUndo(); // Pila LIFO para deshacer acciones
        double totalVendido = 0.0; // Acumulado total de ventas en dinero
        double gananciaNeta = 0.0; // Acumulado de ganancia (venta menos costo)

        int opcion = 0;

        do {
            System.out.println("\n============================================");
            System.out.println(" SISTEMA DE INVENTARIO STOCKMANAGER ");
            System.out.println("============================================");
            System.out.println("1. Registrar nuevo producto en catalogo");
            System.out.println("2. Consultar inventario completo");
            System.out.println("3. Buscar producto por ID");
            System.out.println("4. Registrar entrada de mercancia (Lote)");
            System.out.println("5. Registrar venta de producto");
            System.out.println("6. Deshacer ultima accion (Undo)");
            System.out.println("7. Ver corte de caja (Ventas y Ganancia Neta)");
            System.out.println("8. Salir del sistema");
            System.out.println("============================================");
            opcion = leerEnteroSeguro(scanner, "Seleccione una opcion (1-8): ");

            switch (opcion) {
                case 1:
                    System.out.println("\n--- REGISTRO DE NUEVO PRODUCTO ---");
                    System.out.print("Ingrese ID/Codigo del producto: ");
                    String id = scanner.nextLine().trim();

                    // Evita registrar dos productos con el mismo ID
                    if (inventario.buscarPorId(id) != null) {
                        System.out.println("[ERROR] Ya existe un producto registrado con ese ID.");
                        break;
                    }

                    System.out.print("Ingrese nombre del producto: ");
                    String nombre = scanner.nextLine().trim();

                    System.out.print("Ingrese marca del producto: ");
                    String marca = scanner.nextLine().trim();

                    double costo = leerDoubleSeguro(scanner, "Ingrese precio de costo ($): ");
                    double venta = leerDoubleSeguro(scanner, "Ingrese precio de venta ($): ");
                    int stock = leerEnteroSeguro(scanner, "Ingrese stock inicial: ");

                    // Valida que no haya valores negativos ni entradas invalidas (-1)
                    if (costo < 0 || venta < 0 || stock < 0) {
                        System.out.println("[ERROR] Costo, precio de venta y stock inicial deben ser 0 o mayores.");
                        break;
                    }

                    Product nuevoProd = new Product(id, nombre, marca, costo, venta, stock);
                    inventario.agregarProducto(nuevoProd);
                    break;

                case 2:
                    inventario.mostrarInventario();
                    break;

                case 3:
                    System.out.println("\n--- BUSQUEDA DE PRODUCTO ---");
                    System.out.print("Ingrese el ID del producto a buscar: ");
                    String idBusqueda = scanner.nextLine().trim();
                    Product encontrado = inventario.buscarPorId(idBusqueda);

                    if (encontrado != null) {
                        System.out.println("[OK] Producto encontrado:");
                        System.out.println(encontrado.toString());
                    } else {
                        System.out.println("[ERROR] No existe ningun producto con el ID '" + idBusqueda + "'.");
                    }
                    break;

                case 4:
                    System.out.println("\n--- ENTRADA DE MERCANCIA (LOTE) ---");
                    System.out.print("Ingrese el ID del producto: ");
                    String idEntrada = scanner.nextLine().trim();

                    if (inventario.buscarPorId(idEntrada) == null) {
                        System.out.println("[ERROR] El ID ingresado no existe en el inventario.");
                        break;
                    }

                    int cantEntrada = leerEnteroSeguro(scanner, "Ingrese la cantidad de unidades que entraron: ");
                    if (cantEntrada <= 0) {
                        System.out.println("[ERROR] La cantidad debe ser mayor a cero.");
                        break;
                    }

                    Caja nuevaCaja = new Caja(idEntrada, cantEntrada);

                    // Suma piezas al stock y guarda la operacion en la pila Undo
                    if (inventario.modificarStock(nuevaCaja.getIdProducto(), nuevaCaja.getCantidadPiezas())) {
                        pilaUndo.push(nuevaCaja.getIdProducto(), nuevaCaja.getCantidadPiezas(), "ENTRADA");
                        System.out.println("[OK] Caja registrada y sumada al inventario.");
                    }
                    break;

                case 5:
                    System.out.println("\n--- REGISTRO DE VENTA ---");
                    System.out.print("Ingrese el ID del producto a vender: ");
                    String idVenta = scanner.nextLine().trim();

                    Product prodVenta = inventario.buscarPorId(idVenta);
                    if (prodVenta == null) {
                        System.out.println("[ERROR] El ID ingresado no existe en el inventario.");
                        break;
                    }

                    int cantVenta = leerEnteroSeguro(scanner, "Ingrese la cantidad de unidades vendidas: ");
                    if (cantVenta <= 0) {
                        System.out.println("[ERROR] La cantidad debe ser mayor a cero.");
                        break;
                    }

                    // Se envia cantidad negativa (-cantVenta) para restar existencias
                    if (inventario.modificarStock(idVenta, -cantVenta)) {
                        double montoVenta = prodVenta.getSalePrice() * cantVenta;
                        double gananciaOperacion = (prodVenta.getSalePrice() - prodVenta.getCostPrice()) * cantVenta;

                        totalVendido += montoVenta;
                        gananciaNeta += gananciaOperacion;

                        // Solo se hace un push para que Undo revierta exactamente esta venta
                        pilaUndo.push(idVenta, -cantVenta, "VENTA");
                        System.out.println("[OK] Venta cobrada: $" + montoVenta + " | Ganancia: $" + gananciaOperacion);
                        System.out.println("[OK] Venta registrada en la pila de Undo.");
                    }
                    break;

                case 6:
                    System.out.println("\n--- DESHACER ULTIMA ACCION (UNDO) ---");
                    if (!pilaUndo.estaVacia()) {
                        // Consultamos la cima antes de desapilar para saber si era VENTA
                        NodoTransaccion ultima = pilaUndo.peek();
                        String tipoUltima = ultima.getTipo();
                        String idUltima = ultima.getIdProducto();
                        int cantUltima = ultima.getCantidad();

                        if (pilaUndo.deshacerUltimaAccion(inventario)) {
                            // Si la accion deshecha fue una venta, tambien restamos del corte de caja
                            if (tipoUltima.equals("VENTA")) {
                                Product prodRevertido = inventario.buscarPorId(idUltima);
                                if (prodRevertido != null) {
                                    int piezas = -cantUltima;
                                    totalVendido -= prodRevertido.getSalePrice() * piezas;
                                    gananciaNeta -= (prodRevertido.getSalePrice() - prodRevertido.getCostPrice()) * piezas;
                                    System.out.println("[OK] Monto de venta y ganancia revertidos del corte.");
                                }
                            }
                        }
                    } else {
                        System.out.println("[AVISO] No hay acciones recientes para deshacer.");
                    }
                    break;

                case 7:
                    System.out.println("\n--- CORTE DE CAJA ---");
                    System.out.println("Total vendido acumulado: $" + totalVendido);
                    System.out.println("Ganancia neta acumulada: $" + gananciaNeta);
                    break;

                case 8:
                    System.out.println("\n[SISTEMA] Corte final -> Vendido: $" + totalVendido + " | Ganancia: $" + gananciaNeta);
                    System.out.println("[SISTEMA] Gracias por utilizar StockManager. Cierre de sesion exitoso.");
                    break;

                default:
                    System.out.println("\n[ERROR] Opcion no valida. Ingrese un numero del 1 al 8.");
                    break;
            }
        } while (opcion != 8);

        scanner.close();
    }

    // Lee un numero entero sin lanzar excepcion si el usuario escribe texto
    private static int leerEnteroSeguro(Scanner scanner, String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Lee un numero decimal sin lanzar excepcion si el usuario escribe texto
    private static double leerDoubleSeguro(Scanner scanner, String mensaje) {
        System.out.print(mensaje);
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}
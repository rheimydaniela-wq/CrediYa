package com.crediya.vista;

import com.crediya.archivos.ArchivoUtil;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.excepciones.PagoInvalidoException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Persona;
import com.crediya.modelo.Prestamo;
import com.crediya.servicio.ClienteService;
import com.crediya.servicio.EmpleadoService;
import com.crediya.servicio.GestorPrestamos;
import com.crediya.servicio.PagoService;
import com.crediya.servicio.PrestamoService;
import com.crediya.servicio.ReporteService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.crediya.vista.ConsolaUtil.*;

/**
 * Menús de la consola. Esta clase solo pide los datos y muestra lo que devuelven
 * los servicios; las validaciones y los cálculos no están aquí. Así, si algún
 * día CrediYa quiere una ventana en vez de consola, los servicios quedan iguales.
 */
public class MenuPrincipal {

    private final EmpleadoService empleadoService;
    private final ClienteService clienteService;
    private final PrestamoService prestamoService;
    private final PagoService pagoService;
    private final ReporteService reporteService;
    private final GestorPrestamos gestorPrestamos;

    public MenuPrincipal(EmpleadoService empleadoService, ClienteService clienteService,
                         PrestamoService prestamoService, PagoService pagoService,
                         ReporteService reporteService, GestorPrestamos gestorPrestamos) {
        this.empleadoService = empleadoService;
        this.clienteService = clienteService;
        this.prestamoService = prestamoService;
        this.pagoService = pagoService;
        this.reporteService = reporteService;
        this.gestorPrestamos = gestorPrestamos;
    }

    public void iniciar() {
        int opcion;
        do {
            titulo("CREDIYA S.A.S. - Préstamos y Cobros de Cartera");
            System.out.println("1. Empleados");
            System.out.println("2. Clientes");
            System.out.println("3. Préstamos");
            System.out.println("4. Pagos");
            System.out.println("5. Reportes");
            System.out.println("6. Ver empleados y clientes juntos");
            System.out.println("7. Consultar archivos .txt");
            System.out.println("8. Gestión mensual de préstamos");
            System.out.println("0. Salir");
            opcion = leerEntero("Elige una opción: ");

            switch (opcion) {
                case 1 -> menuEmpleados();
                case 2 -> menuClientes();
                case 3 -> menuPrestamos();
                case 4 -> menuPagos();
                case 5 -> menuReportes();
                case 6 -> ejecutar(this::verPersonas);
                case 7 -> menuArchivos();
                case 8 -> menuPrestamosMensuales();
                case 0 -> System.out.println("\nHasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    /**
     * Todas las opciones pasan por aquí. Si el servicio lanza una CrediYaException
     * muestro el mensaje y se vuelve al menú, así no tengo un try/catch en cada case.
     */
    private void ejecutar(Accion accion) {
        try {
            accion.correr();
        } catch (CrediYaException e) {
            System.out.println("\nERROR: " + e.getMessage());
        } catch (RuntimeException e) {
            // algo que no tenía previsto; lo muestro y sigo para que el programa no se cierre
            System.out.println("\nERROR inesperado: " + e);
        }
        pausar();
    }

    /** La hice en vez de usar Runnable porque Runnable no deja lanzar CrediYaException. */
    @FunctionalInterface
    private interface Accion {
        void correr() throws CrediYaException;
    }

    // ---------- Empleados ----------
    private void menuEmpleados() {
        titulo("EMPLEADOS");
        System.out.println("1. Registrar empleado");
        System.out.println("2. Listar empleados");
        System.out.println("3. Buscar empleado por id");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(() -> {
                String nombre = leerTexto("Nombre: ");
                String documento = leerTexto("Documento: ");
                String rol = leerTexto("Rol (Asesor, Cobrador, Administrador...): ");
                String correo = leerTexto("Correo: ");
                double salario = leerDecimal("Salario: ");
                Empleado e = empleadoService.registrar(nombre, documento, rol, correo, salario);
                System.out.println("\nEmpleado registrado: " + e);
            });
            case 2 -> ejecutar(() -> imprimirLista(empleadoService.listar(), "No hay empleados registrados."));
            case 3 -> ejecutar(() -> System.out.println(empleadoService.buscarPorId(leerEntero("Id: "))));
            default -> { }
        }
    }

    // ---------- Clientes ----------
    private void menuClientes() {
        titulo("CLIENTES");
        System.out.println("1. Registrar cliente");
        System.out.println("2. Listar clientes");
        System.out.println("3. Consultar préstamos de un cliente");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(() -> {
                String nombre = leerTexto("Nombre: ");
                String documento = leerTexto("Documento: ");
                String correo = leerTexto("Correo: ");
                String telefono = leerTexto("Teléfono: ");
                Cliente c = clienteService.registrar(nombre, documento, correo, telefono);
                System.out.println("\nCliente registrado: " + c);
            });
            case 2 -> ejecutar(() -> imprimirLista(clienteService.listar(), "No hay clientes registrados."));
            case 3 -> ejecutar(() -> {
                int id = leerEntero("Id del cliente: ");
                imprimirLista(prestamoService.listarPorCliente(id), "Ese cliente no tiene préstamos.");
            });
            default -> { }
        }
    }

    // ---------- Préstamos ----------
    private void menuPrestamos() {
        titulo("PRÉSTAMOS");
        System.out.println("1. Crear préstamo");
        System.out.println("2. Listar préstamos");
        System.out.println("3. Cambiar estado (PENDIENTE / PAGADO)");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(this::crearPrestamo);
            case 2 -> ejecutar(() -> imprimirLista(prestamoService.listar(), "No hay préstamos registrados."));
            case 3 -> ejecutar(this::cambiarEstado);
            default -> { }
        }
    }

    private void menuPrestamosMensuales() {
        int opcion;
        do {
            titulo("GESTIÓN MENSUAL DE PRÉSTAMOS");
            System.out.println("1. Registrar préstamo");
            System.out.println("2. Listar préstamos");
            System.out.println("3. Buscar préstamos por estado");
            System.out.println("4. Guardar préstamo en MySQL");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Opción: ");
            switch (opcion) {
                case 1 -> ejecutar(this::registrarPrestamoMensual);
                case 2 -> ejecutar(() -> imprimirLista(
                        gestorPrestamos.listarPrestamos(), "No hay préstamos registrados en esta sesión."));
                case 3 -> ejecutar(() -> {
                    String estado = leerTexto("Estado (Activo, Pagado o Mora): ");
                    imprimirLista(gestorPrestamos.buscarPorEstado(estado),
                            "No hay préstamos con ese estado.");
                });
                case 4 -> ejecutar(this::guardarPrestamoMensual);
                case 0 -> { }
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void registrarPrestamoMensual() throws CrediYaException {
        int id = leerEntero("Id del préstamo: ");
        int clienteId = leerEntero("Id del cliente: ");
        double monto = leerDecimal("Monto: ");
        double interesMensual = leerDecimal("Interés mensual (%): ");
        int plazoMeses = leerEntero("Plazo en meses: ");
        String estadoTexto = leerTexto("Estado (Activo, Pagado o Mora): ");
        EstadoPrestamo estado;
        try {
            estado = EstadoPrestamo.desdeTexto(estadoTexto);
        } catch (IllegalArgumentException e) {
            throw new DatoInvalidoException("El estado debe ser Activo, Pagado o Mora.");
        }
        Prestamo prestamo = new Prestamo(
                id, clienteId, monto, interesMensual, plazoMeses, estado.name());
        gestorPrestamos.registrarPrestamo(prestamo);
        System.out.printf("%nPréstamo registrado. Total a pagar: $%,.2f%n", prestamo.calcularTotalAPagar());
    }

    private void guardarPrestamoMensual() throws CrediYaException {
        int id = leerEntero("Id del préstamo registrado en esta sesión: ");
        Prestamo prestamo = gestorPrestamos.listarPrestamos().stream()
                .filter(actual -> actual.getId() == id)
                .findFirst()
                .orElseThrow(() -> new DatoInvalidoException(
                        "No hay un préstamo con id " + id + " en la lista de esta sesión."));
        gestorPrestamos.guardarPrestamoEnBD(prestamo);
        System.out.println("Préstamo guardado en MySQL con id " + prestamo.getId() + ".");
    }

    private void crearPrestamo() throws CrediYaException {
        // muestro las listas para que no toque adivinar los id
        imprimirLista(clienteService.listar(), "Primero hay que registrar clientes.");
        int clienteId = leerEntero("Id del cliente: ");
        imprimirLista(empleadoService.listar(), "Primero hay que registrar empleados.");
        int empleadoId = leerEntero("Id del empleado que aprueba: ");
        double monto = leerDecimal("Monto a prestar: ");
        double interes = leerDecimal("Interés total en % (ej: 10): ");
        int cuotas = leerEntero("Número de cuotas (meses): ");
        LocalDate fecha = leerFecha("Fecha de inicio");

        Prestamo p = prestamoService.crear(clienteId, empleadoId, monto, interes, cuotas, fecha);
        System.out.println("\nPréstamo #" + p.getId() + " creado:");
        System.out.printf("   Total a pagar con interés: $%,.2f%n", p.getMontoTotal());
        System.out.printf("   Cuota mensual: $%,.2f x %d meses%n", p.getValorCuota(), p.getCuotas());
        System.out.println("   Vence el: " + p.getFechaVencimiento());
    }

    private void cambiarEstado() throws CrediYaException {
        int id = leerEntero("Id del préstamo: ");
        System.out.println("1. PENDIENTE   2. PAGADO");
        int opcion = leerEntero("Nuevo estado: ");
        if (opcion != 1 && opcion != 2) {
            throw new DatoInvalidoException("Escribe 1 para PENDIENTE o 2 para PAGADO.");
        }
        EstadoPrestamo estado = opcion == 2 ? EstadoPrestamo.PAGADO : EstadoPrestamo.PENDIENTE;
        Prestamo p = prestamoService.cambiarEstado(id, estado, pagoService.totalPagado(id));
        System.out.println("\nEstado actualizado: " + p);
    }

    // ---------- Pagos ----------
    private void menuPagos() {
        titulo("PAGOS");
        System.out.println("1. Registrar abono");
        System.out.println("2. Histórico de pagos de un préstamo");
        System.out.println("3. Histórico de todos los pagos");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(this::registrarAbono);
            case 2 -> ejecutar(() -> {
                int id = leerEntero("Id del préstamo: ");
                List<Pago> pagos = pagoService.historialPorPrestamo(id);
                imprimirLista(pagos, "Ese préstamo no tiene pagos.");
                System.out.printf("Total abonado: $%,.2f%n", pagos.stream().mapToDouble(Pago::getMonto).sum());
            });
            case 3 -> ejecutar(() -> imprimirLista(pagoService.listarTodos(), "No hay pagos registrados."));
            default -> { }
        }
    }

    private void registrarAbono() throws CrediYaException {
        int id = leerEntero("Id del préstamo: ");
        Prestamo p = prestamoService.buscarPorId(id);
        // si ya está pagado ni pido el valor; PagoService igual lo vuelve a revisar
        if (p.getEstado() == EstadoPrestamo.PAGADO) {
            throw new PagoInvalidoException("El préstamo #" + id + " ya está PAGADO, no recibe más abonos.");
        }
        System.out.printf("Cliente: %s | Saldo pendiente: $%,.2f | Cuota: $%,.2f%n",
                p.getClienteNombre(), p.getSaldoPendiente(), p.getValorCuota());
        double monto = leerDecimal("Valor del abono: ");
        LocalDate fecha = leerFecha("Fecha del pago");
        Prestamo actualizado = pagoService.registrarPago(id, monto, fecha);
        System.out.printf("%nPago registrado. Nuevo saldo: $%,.2f | Estado: %s%n",
                actualizado.getSaldoPendiente(), actualizado.getEstado());
    }

    // ---------- Reportes ----------
    private void menuReportes() {
        titulo("REPORTES");
        System.out.println("1. Préstamos activos");
        System.out.println("2. Préstamos vencidos");
        System.out.println("3. Préstamos con cuotas atrasadas");
        System.out.println("4. Clientes morosos");
        System.out.println("5. Préstamos pagados");
        System.out.println("6. Total de cartera por cobrar");
        System.out.println("7. Préstamos por empleado");
        System.out.println("8. Deuda por cliente");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(() -> imprimirLista(reporteService.prestamosActivos(), "No hay préstamos activos."));
            case 2 -> ejecutar(() -> imprimirLista(reporteService.prestamosVencidos(), "No hay préstamos vencidos."));
            case 3 -> ejecutar(() -> imprimirLista(reporteService.prestamosAtrasados(), "Nadie está atrasado."));
            case 4 -> ejecutar(() -> imprimirLista(reporteService.clientesMorosos(), "No hay clientes morosos."));
            case 5 -> ejecutar(() -> imprimirLista(reporteService.prestamosPagados(), "No hay préstamos pagados."));
            case 6 -> ejecutar(() -> System.out.printf("Total por cobrar: $%,.2f%n",
                    reporteService.totalCarteraPendiente()));
            case 7 -> ejecutar(() -> imprimirMapa(reporteService.prestamosPorEmpleado(), "%s -> %d préstamo(s)%n"));
            case 8 -> ejecutar(() -> imprimirMapa(reporteService.deudaPorCliente(), "%s -> $%,.2f%n"));
            default -> { }
        }
    }

    // ---------- Empleados y clientes juntos ----------
    /**
     * Meto empleados y clientes en la misma lista de Persona. Al recorrerla llamo
     * mostrarInfo() sin preguntar qué es cada uno, y cada objeto responde con su
     * propia versión del método (polimorfismo).
     */
    private void verPersonas() throws CrediYaException {
        List<Persona> personas = new ArrayList<>();
        personas.addAll(empleadoService.listar());
        personas.addAll(clienteService.listar());
        personas.forEach(p -> System.out.println(p.mostrarInfo()));
        System.out.println("\nTotal de personas: " + personas.size());
    }

    // ---------- Archivos .txt ----------
    private void menuArchivos() {
        titulo("ARCHIVOS .TXT (carpeta datos)");
        System.out.println("1. empleados.txt");
        System.out.println("2. clientes.txt");
        System.out.println("3. prestamos.txt");
        System.out.println("4. pagos.txt");
        System.out.println("0. Volver");
        switch (leerEntero("Opción: ")) {
            case 1 -> ejecutar(() -> verArchivo(ArchivoUtil.EMPLEADOS, ArchivoUtil.COLUMNAS_EMPLEADOS));
            case 2 -> ejecutar(() -> verArchivo(ArchivoUtil.CLIENTES, ArchivoUtil.COLUMNAS_CLIENTES));
            case 3 -> ejecutar(() -> verArchivo(ArchivoUtil.PRESTAMOS, ArchivoUtil.COLUMNAS_PRESTAMOS));
            case 4 -> ejecutar(() -> verArchivo(ArchivoUtil.PAGOS, ArchivoUtil.COLUMNAS_PAGOS));
            default -> { }
        }
    }

    /** Muestra lo que quedó guardado en el .txt, leído del archivo y no de MySQL. */
    private void verArchivo(String archivo, String columnas) throws CrediYaException {
        List<String> lineas;
        try {
            lineas = ArchivoUtil.leer(archivo);
        } catch (IOException e) {
            throw new CrediYaException("No se pudo leer " + archivo + ": " + e.getMessage(), e);
        }
        System.out.println("\n" + ArchivoUtil.CARPETA + "/" + archivo);
        System.out.println(columnas.replace(";", " | "));
        System.out.println("-".repeat(60));
        lineas.forEach(linea -> System.out.println(linea.replace(";", " | ")));
        System.out.println("(" + lineas.size() + " registro(s))");
    }

    // ---------- Para imprimir ----------
    private <T> void imprimirLista(List<T> lista, String mensajeVacio) {
        if (lista.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        System.out.println();
        lista.forEach(System.out::println);
    }

    private <K, V> void imprimirMapa(Map<K, V> mapa, String formato) {
        if (mapa.isEmpty()) {
            System.out.println("No hay datos.");
            return;
        }
        mapa.forEach((clave, valor) -> System.out.printf(formato, clave, valor));
    }
}

package com.crediya.servicio;

import com.crediya.excepciones.CrediYaException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Reportes para el área de cartera.
 *
 * Todos traen la lista completa de préstamos (o de clientes) y la filtran con
 * stream() y lambdas, en vez de escribir una consulta SQL distinta por cada
 * reporte. Con la cantidad de registros que maneja CrediYa esto alcanza de
 * sobra, y si mañana piden otro reporte solo es escribir otro filter().
 */
public class ReporteService {

    private final PrestamoService prestamoService;
    private final ClienteService clienteService;

    public ReporteService(PrestamoService prestamoService, ClienteService clienteService) {
        this.prestamoService = prestamoService;
        this.clienteService = clienteService;
    }

    /** Activos = los que todavía tienen saldo (PENDIENTE, ACTIVO o MORA). */
    public List<Prestamo> prestamosActivos() throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE
                        || p.getEstado() == EstadoPrestamo.ACTIVO
                        || p.getEstado() == EstadoPrestamo.MORA)
                .collect(Collectors.toList());
    }

    public List<Prestamo> prestamosPagados() throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PAGADO)
                .collect(Collectors.toList());
    }

    /** Ya se pasó la fecha final y siguen debiendo. Primero el que lleva más tiempo vencido. */
    public List<Prestamo> prestamosVencidos() throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(Prestamo::estaVencido)
                .sorted(Comparator.comparing(Prestamo::getFechaVencimiento))
                .collect(Collectors.toList());
    }

    /**
     * Van atrasados en las cuotas aunque todavía no se haya cumplido el plazo.
     * Un préstamo vencido también sale aquí.
     */
    public List<Prestamo> prestamosAtrasados() throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(Prestamo::estaAtrasado)
                .collect(Collectors.toList());
    }

    /**
     * Moroso = cliente con al menos un préstamo atrasado.
     * Saco los id en un Set para que un cliente con dos préstamos atrasados no
     * salga repetido.
     */
    public List<Cliente> clientesMorosos() throws CrediYaException {
        Set<Integer> idsMorosos = prestamosAtrasados().stream()
                .map(Prestamo::getClienteId)
                .collect(Collectors.toSet());

        return clienteService.listar().stream()
                .filter(c -> idsMorosos.contains(c.getId()))
                .collect(Collectors.toList());
    }

    /** Todo lo que la empresa tiene por cobrar. */
    public double totalCarteraPendiente() throws CrediYaException {
        return prestamosActivos().stream()
                .mapToDouble(Prestamo::getSaldoPendiente)
                .sum();
    }

    /**
     * Cuántos préstamos ha aprobado cada empleado, ordenado por nombre (TreeMap).
     * Agrupo por nombre + id porque dos empleados se pueden llamar igual.
     */
    public Map<String, Long> prestamosPorEmpleado() throws CrediYaException {
        return prestamoService.listar().stream()
                .collect(Collectors.groupingBy(p -> p.getEmpleadoNombre()
                                + (p.getEmpleadoId() == 0 ? "" : " (#" + p.getEmpleadoId() + ")"),
                        TreeMap::new, Collectors.counting()));
    }

    /** Lo que debe cada cliente sumando todos sus préstamos activos, del que más debe al que menos. */
    public Map<String, Double> deudaPorCliente() throws CrediYaException {
        Map<String, Double> deudas = prestamosActivos().stream()
                .collect(Collectors.groupingBy(p -> p.getClienteNombre() + " (#" + p.getClienteId() + ")",
                        Collectors.summingDouble(Prestamo::getSaldoPendiente)));

        // LinkedHashMap para que no se pierda el orden que deja el sorted()
        return deudas.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }
}

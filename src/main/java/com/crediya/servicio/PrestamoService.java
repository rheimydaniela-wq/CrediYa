package com.crediya.servicio;

import com.crediya.archivos.ArchivoUtil;
import com.crediya.dao.PrestamoDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.excepciones.EntidadNoEncontradaException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Creación y consulta de préstamos, y el cambio de estado manual.
 * Recibe ClienteService y EmpleadoService porque antes de prestar tiene que
 * confirmar que los dos existen.
 */
public class PrestamoService {

    private final PrestamoDAO prestamoDAO;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;

    public PrestamoService(PrestamoDAO prestamoDAO, ClienteService clienteService,
                           EmpleadoService empleadoService) {
        this.prestamoDAO = prestamoDAO;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
    }

    public Prestamo crear(int clienteId, int empleadoId, double monto, double interes,
                          int cuotas, LocalDate fechaInicio) throws CrediYaException {
        Validador.positivo(monto, "monto");
        Validador.noNegativo(interes, "interés");
        Validador.maximo(interes, 100, "interés");
        Validador.positivo(cuotas, "cuotas");

        // Si alguno no existe, buscarPorId lanza EntidadNoEncontradaException
        // y el préstamo ni se crea; por eso no hace falta un if aquí.
        Cliente cliente = clienteService.buscarPorId(clienteId);
        Empleado empleado = empleadoService.buscarPorId(empleadoId);

        // El constructor calcula el total con interés y deja el saldo igual a ese total
        Prestamo prestamo = new Prestamo(clienteId, empleadoId, monto, interes, cuotas, fechaInicio);
        prestamo.setClienteNombre(cliente.getNombre());
        prestamo.setEmpleadoNombre(empleado.getNombre());

        try {
            prestamoDAO.insertar(prestamo);
            sincronizarArchivo();
            return prestamo;
        } catch (SQLException e) {
            throw new CrediYaException("Error de base de datos al crear préstamo: " + e.getMessage(), e);
        }
    }

    public List<Prestamo> listar() throws CrediYaException {
        try {
            return prestamoDAO.listar();
        } catch (SQLException e) {
            throw new CrediYaException("Error al listar préstamos: " + e.getMessage(), e);
        }
    }

    public List<Prestamo> listarPorCliente(int clienteId) throws CrediYaException {
        clienteService.buscarPorId(clienteId); // para avisar si el cliente no existe, en vez de mostrar lista vacía
        try {
            return prestamoDAO.listarPorCliente(clienteId);
        } catch (SQLException e) {
            throw new CrediYaException("Error al consultar préstamos del cliente: " + e.getMessage(), e);
        }
    }

    public Prestamo buscarPorId(int id) throws CrediYaException {
        try {
            return prestamoDAO.buscarPorId(id)
                    .orElseThrow(() -> new EntidadNoEncontradaException("No existe el préstamo con id " + id));
        } catch (SQLException e) {
            throw new CrediYaException("Error al buscar préstamo: " + e.getMessage(), e);
        }
    }

    /**
     * Cambio de estado a mano (opción 3 del menú de préstamos).
     *
     * Lo normal es que el préstamo pase a PAGADO solo, cuando los abonos dejan el
     * saldo en 0. Esto es para casos como un pago en efectivo en la oficina que
     * no se registró como abono. Si se devuelve a PENDIENTE, el saldo se vuelve a
     * calcular con lo que de verdad está en la tabla pagos.
     *
     * totalPagado lo calcula PagoService y lo manda el menú. No llamo a PagoService
     * desde aquí porque PagoService ya depende de esta clase y quedarían
     * dependiendo uno del otro.
     */
    public Prestamo cambiarEstado(int prestamoId, EstadoPrestamo nuevoEstado,
                                  double totalPagado) throws CrediYaException {
        Prestamo p = buscarPorId(prestamoId);
        if (p.getEstado() == nuevoEstado) {
            throw new DatoInvalidoException("El préstamo ya está en estado " + nuevoEstado);
        }

        double nuevoSaldo;
        if (nuevoEstado == EstadoPrestamo.PAGADO) {
            nuevoSaldo = 0;
        } else {
            nuevoSaldo = Prestamo.redondear(p.getMontoTotal() - totalPagado);
            if (nuevoSaldo <= 0) {
                throw new DatoInvalidoException("No se puede volver a PENDIENTE: los pagos ya cubren el total.");
            }
        }

        try {
            prestamoDAO.actualizarEstadoYSaldo(prestamoId, nuevoEstado, nuevoSaldo);
            p.setEstado(nuevoEstado);
            p.setSaldoPendiente(nuevoSaldo);
            sincronizarArchivo();
            return p;
        } catch (SQLException e) {
            throw new CrediYaException("Error al cambiar estado: " + e.getMessage(), e);
        }
    }

    public void sincronizarArchivo() throws CrediYaException {
        try {
            ArchivoUtil.guardar(ArchivoUtil.PRESTAMOS, ArchivoUtil.COLUMNAS_PRESTAMOS, prestamoDAO.listar());
        } catch (SQLException | IOException e) {
            throw new CrediYaException("No se pudo actualizar prestamos.txt: " + e.getMessage(), e);
        }
    }
}

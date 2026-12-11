package com.crediya.servicio;

import com.crediya.archivos.ArchivoUtil;
import com.crediya.dao.PagoDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.PagoInvalidoException;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Abonos a los préstamos: registrarlos, bajar el saldo y mostrar el histórico.
 */
public class PagoService {

    private final PagoDAO pagoDAO;
    private final PrestamoService prestamoService;

    public PagoService(PagoDAO pagoDAO, PrestamoService prestamoService) {
        this.pagoDAO = pagoDAO;
        this.prestamoService = prestamoService;
    }

    /** Devuelve el préstamo ya con el saldo y el estado nuevos, para mostrarlos en el menú. */
    public Prestamo registrarPago(int prestamoId, double monto, LocalDate fecha) throws CrediYaException {
        Validador.positivo(monto, "valor del abono");
        Validador.noFutura(fecha, "fecha del pago");
        Prestamo prestamo = prestamoService.buscarPorId(prestamoId);

        if (prestamo.getEstado() == EstadoPrestamo.PAGADO) {
            throw new PagoInvalidoException("El préstamo #" + prestamoId + " ya está PAGADO.");
        }
        if (monto > prestamo.getSaldoPendiente() + 0.001) { // el 0.001 es por los decimales
            throw new PagoInvalidoException(String.format(
                    "El pago ($%,.2f) supera el saldo pendiente ($%,.2f).", monto, prestamo.getSaldoPendiente()));
        }
        if (fecha.isBefore(prestamo.getFechaInicio())) {
            throw new PagoInvalidoException("La fecha del pago no puede ser anterior al inicio del préstamo ("
                    + prestamo.getFechaInicio() + ").");
        }

        // Si con este abono el saldo llega a 0, el préstamo queda PAGADO sin tener que cambiarlo a mano
        double nuevoSaldo = Math.max(Prestamo.redondear(prestamo.getSaldoPendiente() - monto), 0);
        EstadoPrestamo nuevoEstado = nuevoSaldo == 0 ? EstadoPrestamo.PAGADO : EstadoPrestamo.PENDIENTE;

        try {
            Pago pago = new Pago(0, prestamoId, fecha, monto);
            pagoDAO.registrarPagoYActualizarPrestamo(pago, nuevoSaldo, nuevoEstado);
            prestamo.setSaldoPendiente(nuevoSaldo);
            prestamo.setEstado(nuevoEstado);
            // cambian las dos tablas, entonces actualizo los dos archivos
            sincronizarArchivo();
            prestamoService.sincronizarArchivo();
            return prestamo;
        } catch (SQLException e) {
            throw new CrediYaException("Error de base de datos al registrar pago: " + e.getMessage(), e);
        }
    }

    public List<Pago> historialPorPrestamo(int prestamoId) throws CrediYaException {
        prestamoService.buscarPorId(prestamoId); // si el préstamo no existe, que lo diga
        try {
            return pagoDAO.listarPorPrestamo(prestamoId);
        } catch (SQLException e) {
            throw new CrediYaException("Error al consultar pagos: " + e.getMessage(), e);
        }
    }

    public List<Pago> listarTodos() throws CrediYaException {
        try {
            return pagoDAO.listar();
        } catch (SQLException e) {
            throw new CrediYaException("Error al listar pagos: " + e.getMessage(), e);
        }
    }

    /** Suma de los abonos de un préstamo. Lo necesita el cambio de estado manual. */
    public double totalPagado(int prestamoId) throws CrediYaException {
        return historialPorPrestamo(prestamoId).stream()
                .mapToDouble(Pago::getMonto)
                .sum();
    }

    public void sincronizarArchivo() throws CrediYaException {
        try {
            ArchivoUtil.guardar(ArchivoUtil.PAGOS, ArchivoUtil.COLUMNAS_PAGOS, pagoDAO.listar());
        } catch (SQLException | IOException e) {
            throw new CrediYaException("No se pudo actualizar pagos.txt: " + e.getMessage(), e);
        }
    }
}

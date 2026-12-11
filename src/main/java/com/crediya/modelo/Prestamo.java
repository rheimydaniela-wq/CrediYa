package com.crediya.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Préstamo que un empleado le aprueba a un cliente.
 *
 * Aquí dejé todos los cálculos (total con interés, cuota, vencimiento y atraso)
 * para no repetirlos en el menú ni en los reportes.
 *
 * El interés es simple y se cobra una sola vez sobre el monto, como lo manejaba
 * CrediYa en sus hojas de cálculo: si presta 1.000.000 al 10% en 10 cuotas,
 * el cliente devuelve 1.100.000 en cuotas de 110.000.
 */
public class Prestamo implements Exportable {

    private int id;
    private int clienteId;
    private int empleadoId;
    private String clienteNombre;   // no se guarda en la tabla, viene del JOIN para mostrarlo
    private String empleadoNombre;  // igual que el de arriba
    private double monto;
    private double interes;         // en porcentaje: 10 significa 10%
    private int cuotas;             // una cuota por mes
    private LocalDate fechaInicio;
    private EstadoPrestamo estado;
    private double saldoPendiente;  // lo que le falta pagar al cliente

    /** Para un préstamo nuevo creado desde el menú: empieza PENDIENTE y debiendo todo. */
    public Prestamo(int clienteId, int empleadoId, double monto, double interes,
                    int cuotas, LocalDate fechaInicio) {
        this.clienteId = clienteId;
        this.empleadoId = empleadoId;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.estado = EstadoPrestamo.PENDIENTE;
        this.saldoPendiente = getMontoTotal();
    }

    /** Para armar el préstamo con lo que llega de MySQL. */
    public Prestamo(int id, int clienteId, int empleadoId, String clienteNombre,
                    String empleadoNombre, double monto, double interes, int cuotas,
                    LocalDate fechaInicio, EstadoPrestamo estado, double saldoPendiente) {
        this.id = id;
        this.clienteId = clienteId;
        this.empleadoId = empleadoId;
        this.clienteNombre = clienteNombre;
        this.empleadoNombre = empleadoNombre;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.saldoPendiente = saldoPendiente;
    }

    // ---------- Cálculos ----------

    /** Lo que se prestó más el interés. */
    public double getMontoTotal() {
        return redondear(monto + (monto * interes / 100));
    }

    public double getValorCuota() {
        return redondear(getMontoTotal() / cuotas);
    }

    /** Sale de restar el saldo al total, así no tengo que ir a sumar la tabla pagos. */
    public double getTotalPagado() {
        return redondear(getMontoTotal() - saldoPendiente);
    }

    /** Última fecha para terminar de pagar: inicio + tantos meses como cuotas. */
    public LocalDate getFechaVencimiento() {
        return fechaInicio.plusMonths(cuotas);
    }

    /** Vencido: ya pasó la fecha final y todavía está PENDIENTE. */
    public boolean estaVencido() {
        return estado == EstadoPrestamo.PENDIENTE
                && getFechaVencimiento().isBefore(LocalDate.now());
    }

    /**
     * Atrasado: según los meses que van desde el inicio, el cliente ya debería
     * llevar cierto número de cuotas pagas, y lo que ha abonado no alcanza.
     * Ej: si la cuota es de 110.000 y el préstamo empezó hace 3 meses, debería
     * llevar 330.000; si solo ha pagado 110.000 está atrasado.
     * Con esto saco la lista de clientes morosos.
     */
    public boolean estaAtrasado() {
        if (estado == EstadoPrestamo.PAGADO) {
            return false;
        }
        long mesesTranscurridos = ChronoUnit.MONTHS.between(fechaInicio, LocalDate.now());
        long cuotasQueYaDebian = Math.min(Math.max(mesesTranscurridos, 0), cuotas);
        double debioHaberPagado = cuotasQueYaDebian * getValorCuota();
        return getTotalPagado() + 0.01 < debioHaberPagado; // el 0.01 es margen por los decimales
    }

    /** Dos decimales, para que no salgan saldos como 109999.99999998 */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format(
                "Préstamo #%d | Cliente: %s | Empleado: %s | Monto: $%,.2f | Interés: %.2f%% | "
                + "Cuotas: %d de $%,.2f | Total: $%,.2f | Saldo: $%,.2f | Inicio: %s | Vence: %s | Estado: %s",
                id, clienteNombre, empleadoNombre, monto, interes, cuotas, getValorCuota(),
                getMontoTotal(), saldoPendiente, fechaInicio, getFechaVencimiento(), estado);
    }

    @Override
    public String toLineaArchivo() {
        return id + ";" + clienteId + ";" + empleadoId + ";" + monto + ";" + interes + ";"
                + cuotas + ";" + fechaInicio + ";" + estado + ";" + saldoPendiente;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClienteId() { return clienteId; }
    public int getEmpleadoId() { return empleadoId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getEmpleadoNombre() { return empleadoNombre; }
    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }

    public double getMonto() { return monto; }
    public double getInteres() { return interes; }
    public int getCuotas() { return cuotas; }
    public LocalDate getFechaInicio() { return fechaInicio; }

    public EstadoPrestamo getEstado() { return estado; }
    public void setEstado(EstadoPrestamo estado) { this.estado = estado; }

    public double getSaldoPendiente() { return saldoPendiente; }
    public void setSaldoPendiente(double saldoPendiente) { this.saldoPendiente = redondear(saldoPendiente); }
}

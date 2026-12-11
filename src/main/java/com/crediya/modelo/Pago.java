package com.crediya.modelo;

import java.time.LocalDate;

/**
 * Abono de un cliente a un préstamo. No tiene que ser igual a la cuota: puede
 * pagar menos o adelantar, mientras no pase del saldo (eso lo revisa PagoService).
 */
public class Pago implements Exportable {

    private int id;
    private int prestamoId;
    private LocalDate fechaPago;
    private double monto;

    public Pago(int id, int prestamoId, LocalDate fechaPago, double monto) {
        this.id = id;
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    @Override
    public String toString() {
        return String.format("Pago #%d | Préstamo #%d | Fecha: %s | Monto: $%,.2f",
                id, prestamoId, fechaPago, monto);
    }

    @Override
    public String toLineaArchivo() {
        return id + ";" + prestamoId + ";" + fechaPago + ";" + monto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPrestamoId() { return prestamoId; }
    public LocalDate getFechaPago() { return fechaPago; }
    public double getMonto() { return monto; }
}

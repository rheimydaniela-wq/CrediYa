package com.crediya.modelo;

/**
 * Los dos estados que puede tener un préstamo. Usé enum y no un String para no
 * terminar con "Pagado", "pagado" y "PAGADO" mezclados en la base de datos.
 */
public enum EstadoPrestamo {
    PENDIENTE,
    PAGADO
}

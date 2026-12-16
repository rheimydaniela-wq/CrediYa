package com.crediya.modelo;

import java.util.Locale;

/**
 * Estados admitidos por los préstamos nuevos y por el flujo de cartera anterior.
 */
public enum EstadoPrestamo {
    PENDIENTE,
    ACTIVO,
    PAGADO,
    MORA;

    public static EstadoPrestamo desdeTexto(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado del préstamo no puede estar vacío.");
        }
        return valueOf(estado.trim().toUpperCase(Locale.ROOT));
    }
}

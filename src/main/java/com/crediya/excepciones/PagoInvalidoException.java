package com.crediya.excepciones;

/**
 * Cuando un abono no se puede aplicar: el préstamo ya está pagado, el valor
 * pasa del saldo o la fecha no cuadra con el préstamo.
 */
public class PagoInvalidoException extends CrediYaException {

    public PagoInvalidoException(String mensaje) {
        super(mensaje);
    }
}

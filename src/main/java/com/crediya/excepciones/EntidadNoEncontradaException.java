package com.crediya.excepciones;

/** Cuando se pide un id de cliente, empleado o préstamo que no está en la base de datos. */
public class EntidadNoEncontradaException extends CrediYaException {

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}

package com.crediya.excepciones;

/**
 * Cuando lo que se digitó no sirve: campos vacíos, montos en cero o negativos,
 * correo sin @, documento repetido...
 */
public class DatoInvalidoException extends CrediYaException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}

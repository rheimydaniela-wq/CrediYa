package com.crediya.excepciones;

/**
 * Excepción general del sistema. Las otras tres heredan de esta, entonces en el
 * menú basta con un catch (CrediYaException e) para mostrar cualquier error
 * sin que se cierre el programa.
 *
 * También la uso para envolver los SQLException e IOException, así el menú no
 * tiene que saber nada de MySQL ni de archivos.
 */
public class CrediYaException extends Exception {

    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

package com.crediya.modelo;

/**
 * La implementan las clases que se guardan en los .txt (Empleado, Cliente,
 * Prestamo y Pago). Gracias a esto ArchivoUtil tiene un solo método guardar()
 * que sirve para los cuatro archivos.
 */
public interface Exportable {

    /** Una línea con los campos separados por punto y coma. */
    String toLineaArchivo();
}

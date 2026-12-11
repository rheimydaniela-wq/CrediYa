package com.crediya.servicio;

import com.crediya.excepciones.DatoInvalidoException;

import java.time.LocalDate;

/**
 * Validaciones que se repiten en varios servicios. Si algo no cumple lanza
 * DatoInvalidoException con un mensaje que el usuario pueda entender.
 */
public final class Validador {

    // algo antes de la @, algo después y por lo menos un punto en el dominio
    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private Validador() {
    }

    /** También rechazo el ";" porque es el separador de los .txt y dañaría la línea. */
    public static void texto(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede estar vacío.");
        }
        if (valor.contains(";")) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede tener el carácter ';'.");
        }
    }

    /** Para documento y teléfono: solo dígitos, sin puntos ni espacios. */
    public static void numerico(String valor, String campo) throws DatoInvalidoException {
        texto(valor, campo);
        if (!valor.matches("\\d+")) {
            throw new DatoInvalidoException("El campo '" + campo
                    + "' solo puede tener números (sin puntos ni espacios).");
        }
    }

    public static void correo(String correo) throws DatoInvalidoException {
        texto(correo, "correo");
        if (!correo.matches(REGEX_CORREO)) {
            throw new DatoInvalidoException("El correo '" + correo + "' no es válido.");
        }
    }

    public static void positivo(double valor, String campo) throws DatoInvalidoException {
        if (valor <= 0) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe ser mayor que 0.");
        }
    }

    public static void noNegativo(double valor, String campo) throws DatoInvalidoException {
        if (valor < 0) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede ser negativo.");
        }
    }

    public static void maximo(double valor, double maximo, String campo) throws DatoInvalidoException {
        if (valor > maximo) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede ser mayor que " + maximo + ".");
        }
    }

    /** Un pago no puede quedar registrado con una fecha que todavía no ha llegado. */
    public static void noFutura(LocalDate fecha, String campo) throws DatoInvalidoException {
        if (fecha.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La " + campo + " no puede ser una fecha futura.");
        }
    }
}

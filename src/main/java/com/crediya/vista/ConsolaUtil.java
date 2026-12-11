package com.crediya.vista;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Todo lo que se lee del teclado pasa por aquí. Si alguien escribe letras donde
 * va un número, se le vuelve a preguntar en vez de cerrarse el programa con un
 * NumberFormatException.
 */
public final class ConsolaUtil {

    // Un solo Scanner para todo el programa: con varios sobre System.in se pierden líneas
    private static final Scanner SC = new Scanner(System.in);

    private ConsolaUtil() {
    }

    public static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = SC.nextLine().trim();
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("   (!) No puede estar vacío.");
        }
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("   (!) Escribe un número entero, por ejemplo 3.");
            }
        }
    }

    /** Acepta coma o punto para los decimales (1500000,50 o 1500000.50). */
    public static double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("   (!) Escribe solo el número, sin puntos de miles. Ej: 1500000 o 10.5");
            }
        }
    }

    /** Si se da Enter sin escribir nada, se toma la fecha de hoy (es lo más común al registrar). */
    public static LocalDate leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (AAAA-MM-DD, Enter = hoy): ");
            String valor = SC.nextLine().trim();
            if (valor.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                System.out.println("   (!) Formato incorrecto. Ejemplo: 2026-12-09");
            }
        }
    }

    public static void titulo(String texto) {
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("  " + texto);
        System.out.println("=".repeat(60));
    }

    public static void pausar() {
        System.out.print("\nPresiona Enter para continuar...");
        SC.nextLine();
    }
}

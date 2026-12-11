package com.crediya.archivos;

import com.crediya.modelo.Exportable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Lectura y escritura de los .txt de la carpeta "datos".
 *
 * Cada archivo lleva en la primera línea los nombres de las columnas (empieza
 * con #) y después un registro por línea. Separé los campos con ";" porque es
 * el separador que usa Excel en español, que es donde CrediYa tenía todo antes;
 * así los archivos se pueden abrir allá si hace falta.
 *
 * guardar() recibe una lista de Exportable, así que el mismo método sirve para
 * empleados, clientes, préstamos o pagos: cada objeto sabe convertirse en línea.
 */
public final class ArchivoUtil {

    public static final String CARPETA = "datos";

    public static final String EMPLEADOS = "empleados.txt";
    public static final String CLIENTES = "clientes.txt";
    public static final String PRESTAMOS = "prestamos.txt";
    public static final String PAGOS = "pagos.txt";

    // Encabezado de cada archivo, en el mismo orden que devuelve toLineaArchivo()
    public static final String COLUMNAS_EMPLEADOS = "id;nombre;documento;rol;correo;salario";
    public static final String COLUMNAS_CLIENTES = "id;nombre;documento;correo;telefono";
    public static final String COLUMNAS_PRESTAMOS =
            "id;cliente_id;empleado_id;monto;interes;cuotas;fecha_inicio;estado;saldo_pendiente";
    public static final String COLUMNAS_PAGOS = "id;prestamo_id;fecha_pago;monto";

    private ArchivoUtil() {
    }

    /**
     * Reescribe el archivo completo con la lista que llega. Como son pocos
     * registros no vale la pena ir agregando línea por línea, y así el .txt
     * siempre queda igual a lo que hay en MySQL.
     */
    public static void guardar(String nombreArchivo, String columnas,
                               List<? extends Exportable> datos) throws IOException {
        Path carpeta = Paths.get(CARPETA);
        Files.createDirectories(carpeta); // por si alguien borró la carpeta datos

        // UTF-8 para que nombres como "Pérez" o "Muñoz" no se dañen en otro computador
        try (BufferedWriter bw = Files.newBufferedWriter(carpeta.resolve(nombreArchivo), StandardCharsets.UTF_8)) {
            bw.write("# " + columnas);
            bw.newLine();
            for (Exportable dato : datos) {
                bw.write(dato.toLineaArchivo());
                bw.newLine();
            }
        }
    }

    /** Devuelve las líneas con datos, sin el encabezado. La usa la opción 7 del menú. */
    public static List<String> leer(String nombreArchivo) throws IOException {
        List<String> lineas = new ArrayList<>();
        Path ruta = Paths.get(CARPETA, nombreArchivo);
        if (!Files.exists(ruta)) {
            return lineas;
        }
        try (BufferedReader br = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.isBlank() && !linea.startsWith("#")) {
                    lineas.add(linea);
                }
            }
        }
        return lineas;
    }
}

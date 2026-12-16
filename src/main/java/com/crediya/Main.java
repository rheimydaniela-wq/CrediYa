package com.crediya;

import com.crediya.conexion.ConexionBD;
import com.crediya.dao.ClienteDAO;
import com.crediya.dao.EmpleadoDAO;
import com.crediya.dao.PagoDAO;
import com.crediya.dao.PrestamoDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.servicio.ClienteService;
import com.crediya.servicio.EmpleadoService;
import com.crediya.servicio.GestorPrestamos;
import com.crediya.servicio.PagoService;
import com.crediya.servicio.PrestamoService;
import com.crediya.servicio.ReporteService;
import com.crediya.vista.MenuPrincipal;

/**
 * Aquí arranca CrediYa.
 *
 * Primero reviso que MySQL responda, porque sin la base de datos no tiene sentido
 * mostrar el menú. Después creo los DAO, se los paso a los servicios y los
 * servicios al menú. Lo armé todo desde aquí para que ninguna clase tenga que
 * crear por dentro las cosas que usa.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Conectando con MySQL (crediya_db)...");
        if (!ConexionBD.probarConexion()) {
            System.out.println("Revisa que MySQL esté encendido, que ya se haya ejecutado sql/crediya_db.sql");
            System.out.println("y que el usuario y la clave de ConexionBD.java sean los de este computador.");
            return;
        }
        System.out.println("Conexión lista.");

        EmpleadoDAO empleadoDAO = new EmpleadoDAO();
        ClienteDAO clienteDAO = new ClienteDAO();
        PrestamoDAO prestamoDAO = new PrestamoDAO();
        PagoDAO pagoDAO = new PagoDAO();

        EmpleadoService empleadoService = new EmpleadoService(empleadoDAO);
        ClienteService clienteService = new ClienteService(clienteDAO);
        PrestamoService prestamoService = new PrestamoService(prestamoDAO, clienteService, empleadoService);
        GestorPrestamos gestorPrestamos = new GestorPrestamos(prestamoDAO);
        PagoService pagoService = new PagoService(pagoDAO, prestamoService);
        ReporteService reporteService = new ReporteService(prestamoService, clienteService);

        // Al arrancar regenero los .txt para que queden iguales a lo que hay en MySQL,
        // por si alguien cambió datos directo en Workbench.
        try {
            empleadoService.sincronizarArchivo();
            clienteService.sincronizarArchivo();
            prestamoService.sincronizarArchivo();
            pagoService.sincronizarArchivo();
            System.out.println("Archivos .txt actualizados en la carpeta datos.");
        } catch (CrediYaException e) {
            // si fallan los archivos igual dejo usar el programa; lo principal es MySQL
            System.out.println("Aviso: " + e.getMessage());
        }

        new MenuPrincipal(empleadoService, clienteService, prestamoService, pagoService, reporteService,
                gestorPrestamos)
                .iniciar();
    }
}

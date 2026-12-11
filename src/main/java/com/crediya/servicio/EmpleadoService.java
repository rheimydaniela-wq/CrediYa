package com.crediya.servicio;

import com.crediya.archivos.ArchivoUtil;
import com.crediya.dao.EmpleadoDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.excepciones.EntidadNoEncontradaException;
import com.crediya.modelo.Empleado;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Registro y consulta de empleados.
 *
 * Cada vez que se registra uno se guarda en MySQL y enseguida se reescribe
 * empleados.txt, así la tabla y el archivo nunca quedan distintos.
 * El DAO no lo creo aquí: me llega por el constructor desde Main.
 */
public class EmpleadoService {

    private final EmpleadoDAO empleadoDAO;

    public EmpleadoService(EmpleadoDAO empleadoDAO) {
        this.empleadoDAO = empleadoDAO;
    }

    public Empleado registrar(String nombre, String documento, String rol,
                              String correo, double salario) throws CrediYaException {
        Validador.texto(nombre, "nombre");
        Validador.numerico(documento, "documento");
        Validador.texto(rol, "rol");
        Validador.correo(correo);
        Validador.positivo(salario, "salario");

        try {
            if (empleadoDAO.existeDocumento(documento)) {
                throw new DatoInvalidoException("Ya existe un empleado con el documento " + documento);
            }
            Empleado empleado = new Empleado(0, nombre, documento, correo, rol, salario);
            empleadoDAO.insertar(empleado); // aquí MySQL le asigna el id
            sincronizarArchivo();
            return empleado;
        } catch (SQLException e) {
            throw new CrediYaException("Error de base de datos al registrar empleado: " + e.getMessage(), e);
        }
    }

    public List<Empleado> listar() throws CrediYaException {
        try {
            return empleadoDAO.listar();
        } catch (SQLException e) {
            throw new CrediYaException("Error al listar empleados: " + e.getMessage(), e);
        }
    }

    public Empleado buscarPorId(int id) throws CrediYaException {
        try {
            return empleadoDAO.buscarPorId(id)
                    .orElseThrow(() -> new EntidadNoEncontradaException("No existe el empleado con id " + id));
        } catch (SQLException e) {
            throw new CrediYaException("Error al buscar empleado: " + e.getMessage(), e);
        }
    }

    /** Vuelve a escribir empleados.txt con lo que hay en la tabla. */
    public void sincronizarArchivo() throws CrediYaException {
        try {
            ArchivoUtil.guardar(ArchivoUtil.EMPLEADOS, ArchivoUtil.COLUMNAS_EMPLEADOS, empleadoDAO.listar());
        } catch (SQLException | IOException e) {
            throw new CrediYaException("No se pudo actualizar empleados.txt: " + e.getMessage(), e);
        }
    }
}

package com.crediya.servicio;

import com.crediya.archivos.ArchivoUtil;
import com.crediya.dao.ClienteDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.excepciones.EntidadNoEncontradaException;
import com.crediya.modelo.Cliente;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Registro y consulta de clientes. Funciona igual que EmpleadoService:
 * valida, guarda en MySQL y reescribe clientes.txt.
 */
public class ClienteService {

    private final ClienteDAO clienteDAO;

    public ClienteService(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente registrar(String nombre, String documento, String correo,
                             String telefono) throws CrediYaException {
        Validador.texto(nombre, "nombre");
        Validador.numerico(documento, "documento");
        Validador.correo(correo);
        Validador.numerico(telefono, "teléfono");

        try {
            if (clienteDAO.existeDocumento(documento)) {
                throw new DatoInvalidoException("Ya existe un cliente con el documento " + documento);
            }
            Cliente cliente = new Cliente(0, nombre, documento, correo, telefono);
            clienteDAO.insertar(cliente);
            sincronizarArchivo();
            return cliente;
        } catch (SQLException e) {
            throw new CrediYaException("Error de base de datos al registrar cliente: " + e.getMessage(), e);
        }
    }

    public List<Cliente> listar() throws CrediYaException {
        try {
            return clienteDAO.listar();
        } catch (SQLException e) {
            throw new CrediYaException("Error al listar clientes: " + e.getMessage(), e);
        }
    }

    /** PrestamoService también lo usa para revisar que el cliente exista antes de prestarle. */
    public Cliente buscarPorId(int id) throws CrediYaException {
        try {
            return clienteDAO.buscarPorId(id)
                    .orElseThrow(() -> new EntidadNoEncontradaException("No existe el cliente con id " + id));
        } catch (SQLException e) {
            throw new CrediYaException("Error al buscar cliente: " + e.getMessage(), e);
        }
    }

    public void sincronizarArchivo() throws CrediYaException {
        try {
            ArchivoUtil.guardar(ArchivoUtil.CLIENTES, ArchivoUtil.COLUMNAS_CLIENTES, clienteDAO.listar());
        } catch (SQLException | IOException e) {
            throw new CrediYaException("No se pudo actualizar clientes.txt: " + e.getMessage(), e);
        }
    }
}

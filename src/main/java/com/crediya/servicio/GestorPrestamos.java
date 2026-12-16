package com.crediya.servicio;

import com.crediya.dao.PrestamoDAO;
import com.crediya.excepciones.CrediYaException;
import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Gestión del flujo mensual en memoria, delegando la persistencia al DAO existente. */
public class GestorPrestamos {

    private final ArrayList<Prestamo> prestamos = new ArrayList<>();
    private final Set<Prestamo> guardadosEnBD =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private final PrestamoDAO prestamoDAO;

    public GestorPrestamos(PrestamoDAO prestamoDAO) {
        this.prestamoDAO = prestamoDAO;
    }

    public void registrarPrestamo(Prestamo prestamo) throws DatoInvalidoException {
        validar(prestamo);
        boolean idDuplicado = prestamos.stream().anyMatch(actual -> actual.getId() == prestamo.getId());
        if (idDuplicado) {
            throw new DatoInvalidoException("Ya existe un préstamo con el id " + prestamo.getId() + ".");
        }
        prestamos.add(prestamo);
    }

    public List<Prestamo> listarPrestamos() {
        return new ArrayList<>(prestamos);
    }

    public List<Prestamo> buscarPorEstado(String estado) throws DatoInvalidoException {
        EstadoPrestamo estadoBuscado = validarEstado(estado);
        List<Prestamo> encontrados = new ArrayList<>();
        prestamos.stream()
                .filter(prestamo -> prestamo.getEstado() == estadoBuscado)
                .forEach(encontrados::add);
        return encontrados;
    }

    public void guardarPrestamoEnBD(Prestamo prestamo) throws CrediYaException {
        validar(prestamo);
        if (!prestamos.contains(prestamo)) {
            throw new DatoInvalidoException("Registra el préstamo en la lista antes de guardarlo en MySQL.");
        }
        if (guardadosEnBD.contains(prestamo)) {
            throw new DatoInvalidoException("El préstamo ya fue guardado en MySQL.");
        }

        try {
            prestamoDAO.insertarPrestamoMensual(prestamo);
            guardadosEnBD.add(prestamo);
        } catch (SQLException e) {
            throw new CrediYaException("Error de base de datos al guardar el préstamo: " + e.getMessage(), e);
        }
    }

    private void validar(Prestamo prestamo) throws DatoInvalidoException {
        if (prestamo == null) {
            throw new DatoInvalidoException("El préstamo no puede ser nulo.");
        }
        if (prestamo.getId() <= 0) {
            throw new DatoInvalidoException("El id del préstamo debe ser mayor que 0.");
        }
        if (prestamo.getClienteId() <= 0) {
            throw new DatoInvalidoException("El id del cliente debe ser mayor que 0.");
        }
        if (!Double.isFinite(prestamo.getMonto()) || prestamo.getMonto() <= 0) {
            throw new DatoInvalidoException("El monto debe ser un valor finito mayor que 0.");
        }
        if (!Double.isFinite(prestamo.getInteresMensual()) || prestamo.getInteresMensual() < 0) {
            throw new DatoInvalidoException("El interés mensual debe ser un valor finito no negativo.");
        }
        if (prestamo.getPlazoMeses() <= 0) {
            throw new DatoInvalidoException("El plazo debe ser mayor que 0 meses.");
        }
        if (prestamo.getEstado() == null || !estadoAdmitido(prestamo.getEstado())) {
            throw new DatoInvalidoException("El estado debe ser Activo, Pagado o Mora.");
        }
    }

    private EstadoPrestamo validarEstado(String estado) throws DatoInvalidoException {
        try {
            EstadoPrestamo resultado = EstadoPrestamo.desdeTexto(estado);
            if (!estadoAdmitido(resultado)) {
                throw new IllegalArgumentException();
            }
            return resultado;
        } catch (IllegalArgumentException e) {
            throw new DatoInvalidoException("El estado debe ser Activo, Pagado o Mora.");
        }
    }

    private boolean estadoAdmitido(EstadoPrestamo estado) {
        return estado == EstadoPrestamo.ACTIVO
                || estado == EstadoPrestamo.PAGADO
                || estado == EstadoPrestamo.MORA;
    }
}

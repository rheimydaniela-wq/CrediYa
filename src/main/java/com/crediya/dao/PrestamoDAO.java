package com.crediya.dao;

import com.crediya.conexion.ConexionBD;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Consultas de la tabla prestamos. */
public class PrestamoDAO implements GenericDAO<Prestamo> {

    /**
     * La tabla prestamos solo guarda el id del cliente y del empleado. Con el JOIN
     * traigo también sus nombres, porque un listado que dice "cliente 3" no le
     * sirve a nadie en cartera.
     */
    private static final String SELECT_BASE =
            "SELECT p.*, c.nombre AS cliente_nombre, e.nombre AS empleado_nombre "
            + "FROM prestamos p "
            + "JOIN clientes c ON p.cliente_id = c.id "
            + "JOIN empleados e ON p.empleado_id = e.id ";

    @Override
    public void insertar(Prestamo p) throws SQLException {
        String sql = "INSERT INTO prestamos (cliente_id, empleado_id, monto, interes, cuotas, "
                + "fecha_inicio, estado, saldo_pendiente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getClienteId());
            ps.setInt(2, p.getEmpleadoId());
            ps.setDouble(3, p.getMonto());
            ps.setDouble(4, p.getInteres());
            ps.setInt(5, p.getCuotas());
            ps.setDate(6, Date.valueOf(p.getFechaInicio()));
            ps.setString(7, p.getEstado().name());
            ps.setDouble(8, p.getSaldoPendiente());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Prestamo> listar() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY p.id", null);
    }

    @Override
    public Optional<Prestamo> buscarPorId(int id) throws SQLException {
        List<Prestamo> res = consultar(SELECT_BASE + "WHERE p.id = ?", id);
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    public List<Prestamo> listarPorCliente(int clienteId) throws SQLException {
        return consultar(SELECT_BASE + "WHERE p.cliente_id = ? ORDER BY p.id", clienteId);
    }

    /** Lo usa el cambio de estado manual del menú de préstamos. */
    public void actualizarEstadoYSaldo(int prestamoId, EstadoPrestamo estado, double saldo) throws SQLException {
        String sql = "UPDATE prestamos SET estado = ?, saldo_pendiente = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setDouble(2, saldo);
            ps.setInt(3, prestamoId);
            ps.executeUpdate();
        }
    }

    /**
     * listar, buscarPorId y listarPorCliente hacen lo mismo y solo cambia el WHERE,
     * por eso los junté aquí. El parámetro es null cuando la consulta no lleva "?".
     */
    private List<Prestamo> consultar(String sql, Integer parametro) throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Prestamo mapear(ResultSet rs) throws SQLException {
        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                rs.getInt("empleado_id"),
                rs.getString("cliente_nombre"),
                rs.getString("empleado_nombre"),
                rs.getDouble("monto"),
                rs.getDouble("interes"),
                rs.getInt("cuotas"),
                rs.getDate("fecha_inicio").toLocalDate(),
                // en la tabla el estado es texto; con valueOf vuelve a ser el enum
                EstadoPrestamo.valueOf(rs.getString("estado").toUpperCase()),
                rs.getDouble("saldo_pendiente"));
    }
}

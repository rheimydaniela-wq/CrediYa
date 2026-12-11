package com.crediya.dao;

import com.crediya.conexion.ConexionBD;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Pago;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Consultas de la tabla pagos. */
public class PagoDAO implements GenericDAO<Pago> {

    /**
     * Lo exige GenericDAO. En el programa no lo uso para los abonos porque un
     * abono también tiene que bajar el saldo; para eso está el método de abajo.
     */
    @Override
    public void insertar(Pago pago) throws SQLException {
        String sql = "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenarInsert(ps, pago);
            ps.executeUpdate();
            asignarId(ps, pago);
        }
    }

    /**
     * Registrar un abono toca dos tablas: inserta en pagos y baja el saldo en
     * prestamos. Lo hice en una transacción porque si se guarda el pago pero
     * falla el UPDATE, el cliente quedaría debiendo una plata que ya pagó.
     * Con setAutoCommit(false) nada queda guardado hasta el commit(), y si algo
     * falla el rollback() deshace lo que se alcanzó a hacer.
     */
    public void registrarPagoYActualizarPrestamo(Pago pago, double nuevoSaldo,
                                                 EstadoPrestamo nuevoEstado) throws SQLException {
        String sqlPago = "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?, ?, ?)";
        String sqlPrestamo = "UPDATE prestamos SET saldo_pendiente = ?, estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement psPago = con.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo)) {

                llenarInsert(psPago, pago);
                psPago.executeUpdate();
                asignarId(psPago, pago);

                psPrestamo.setDouble(1, nuevoSaldo);
                psPrestamo.setString(2, nuevoEstado.name());
                psPrestamo.setInt(3, pago.getPrestamoId());
                psPrestamo.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Pago> listar() throws SQLException {
        return consultar("SELECT * FROM pagos ORDER BY fecha_pago, id", null);
    }

    @Override
    public Optional<Pago> buscarPorId(int id) throws SQLException {
        List<Pago> res = consultar("SELECT * FROM pagos WHERE id = ?", id);
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    /** Histórico de un préstamo, del abono más viejo al más nuevo. */
    public List<Pago> listarPorPrestamo(int prestamoId) throws SQLException {
        return consultar("SELECT * FROM pagos WHERE prestamo_id = ? ORDER BY fecha_pago, id", prestamoId);
    }

    // insertar() y la transacción llenan el INSERT igual, por eso lo saqué a un método
    private void llenarInsert(PreparedStatement ps, Pago pago) throws SQLException {
        ps.setInt(1, pago.getPrestamoId());
        ps.setDate(2, Date.valueOf(pago.getFechaPago()));
        ps.setDouble(3, pago.getMonto());
    }

    private void asignarId(PreparedStatement ps, Pago pago) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                pago.setId(rs.getInt(1));
            }
        }
    }

    private List<Pago> consultar(String sql, Integer parametro) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Pago(
                            rs.getInt("id"),
                            rs.getInt("prestamo_id"),
                            rs.getDate("fecha_pago").toLocalDate(),
                            rs.getDouble("monto")));
                }
            }
        }
        return lista;
    }
}

package com.crediya.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Las cuatro tablas necesitan como mínimo lo mismo: guardar, listar todo y
 * buscar por id. En vez de inventar nombres distintos en cada DAO, los dejé en
 * esta interfaz con <T> para que cada DAO diga con qué clase trabaja.
 *
 * Los DAO son las únicas clases del proyecto que escriben SQL.
 */
public interface GenericDAO<T> {

    /** Guarda en MySQL y le pone al objeto el id que generó el AUTO_INCREMENT. */
    void insertar(T entidad) throws SQLException;

    List<T> listar() throws SQLException;

    /** Optional vacío si el id no existe, en vez de devolver null. */
    Optional<T> buscarPorId(int id) throws SQLException;
}

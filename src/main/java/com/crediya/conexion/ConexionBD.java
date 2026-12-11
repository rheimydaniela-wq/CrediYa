package com.crediya.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión con la base de datos crediya_db.
 *
 * Antes de ejecutar hay que poner aquí el usuario y la clave del MySQL de cada
 * computador (no es la misma en el de Campus que en la casa). Si no se quiere
 * tocar el código, también se pueden mandar al ejecutar con Maven:
 *     mvn compile exec:java -Ddb.usuario=root -Ddb.clave=MiClave
 *
 * Todos los DAO piden la conexión aquí, así si algún día cambia la URL o la
 * clave solo se corrige en este archivo.
 */
public final class ConexionBD {

    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/crediya_db"
            + "?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true");
    private static final String USUARIO = System.getProperty("db.usuario", "root");
    private static final String CLAVE = System.getProperty("db.clave", "tu_clave_aqui");

    private ConexionBD() {
        // solo tiene métodos static, no tiene sentido crear objetos de esta clase
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Lo llama Main al arrancar: si MySQL no responde, ni muestro el menú. */
    public static boolean probarConexion() {
        try (Connection con = getConexion()) {
            return con.isValid(2);
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a MySQL: " + e.getMessage());
            return false;
        }
    }
}

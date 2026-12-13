package com.gymfuerza.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// C8: Conexion local a MySQL en XAMPP, sin dependencias de servicios externos
public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/gymfuerza_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de MySQL (mysql-connector-j).", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

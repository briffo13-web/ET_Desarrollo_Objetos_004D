package com.gymfuerza.dao;

import com.gymfuerza.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO {

    public List<Socio> listarTodos() throws SQLException {
        List<Socio> lista = new ArrayList<Socio>();
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Socio s = new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                lista.add(s);
            }
        }
        return lista;
    }

    public Socio buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase().replace(".", ""));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    public void insertar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.executeUpdate();
        }
    }
}

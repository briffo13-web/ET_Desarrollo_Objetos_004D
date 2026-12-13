package com.gymfuerza.dao;

import com.gymfuerza.model.EstadoPlan;
import com.gymfuerza.model.PlanCardio;
import com.gymfuerza.model.PlanEntrenamiento;
import com.gymfuerza.model.PlanMusculacion;
import com.gymfuerza.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PlanDAO {

    public List<PlanEntrenamiento> listarTodos() throws SQLException {
        List<PlanEntrenamiento> lista = new ArrayList<PlanEntrenamiento>();
        String sql = "SELECT p.*, s.nombre_completo, s.telefono "
                   + "FROM plan_entrenamiento p "
                   + "INNER JOIN socio s ON p.rut_socio = s.rut "
                   + "ORDER BY p.codigo";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPlan(rs));
            }
        }
        return lista;
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE codigo = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public int contarPlanesPorSocio(String rutSocio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE rut_socio = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutSocio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int contarPlanesActivosPorTipo(String tipoPlanDb) throws SQLException {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE tipo_plan = ? AND estado <> 'Finalizado'";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipoPlanDb);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void insertar(PlanEntrenamiento plan) throws SQLException {
        String sql = "INSERT INTO plan_entrenamiento ("
                   + "codigo, tipo_plan, nombre_plan, duracion_meses, sesiones_semana, "
                   + "estado, rut_socio, nivel, ejercicios_sesion, equipo, minutos_sesion"
                   + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plan.getCodigo());
            ps.setString(3, plan.getNombrePlan());
            ps.setInt(4, plan.getDuracionMeses());
            ps.setInt(5, plan.getSesionesSemana());
            ps.setString(6, plan.getEstado().getEtiqueta());
            ps.setString(7, plan.getSocio().getRut());

            if (plan instanceof PlanMusculacion) {
                PlanMusculacion pm = (PlanMusculacion) plan;
                ps.setString(2, "MUSCULACION");
                ps.setString(8, pm.getNivel());
                ps.setInt(9, pm.getEjerciciosSesion());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
            } else if (plan instanceof PlanCardio) {
                PlanCardio pc = (PlanCardio) plan;
                ps.setString(2, "CARDIO");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setString(10, pc.getEquipo());
                ps.setInt(11, pc.getMinutosSesion());
            }
            ps.executeUpdate();
        }
    }

    public void actualizar(PlanEntrenamiento plan) throws SQLException {
        String sql = "UPDATE plan_entrenamiento "
                   + "SET nombre_plan = ?, duracion_meses = ?, sesiones_semana = ?, estado = ?, "
                   + "rut_socio = ?, nivel = ?, ejercicios_sesion = ?, equipo = ?, minutos_sesion = ? "
                   + "WHERE codigo = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plan.getNombrePlan());
            ps.setInt(2, plan.getDuracionMeses());
            ps.setInt(3, plan.getSesionesSemana());
            ps.setString(4, plan.getEstado().getEtiqueta());
            ps.setString(5, plan.getSocio().getRut());

            if (plan instanceof PlanMusculacion) {
                PlanMusculacion pm = (PlanMusculacion) plan;
                ps.setString(6, pm.getNivel());
                ps.setInt(7, pm.getEjerciciosSesion());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
            } else if (plan instanceof PlanCardio) {
                PlanCardio pc = (PlanCardio) plan;
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.INTEGER);
                ps.setString(8, pc.getEquipo());
                ps.setInt(9, pc.getMinutosSesion());
            }
            ps.setString(10, plan.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM plan_entrenamiento WHERE codigo = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    private PlanEntrenamiento mapearPlan(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_plan");
        String nombre = rs.getString("nombre_plan");
        int duracion = rs.getInt("duracion_meses");
        int sesiones = rs.getInt("sesiones_semana");
        EstadoPlan estado = EstadoPlan.fromEtiqueta(rs.getString("estado"));

        if ("MUSCULACION".equals(tipo)) {
            return new PlanMusculacion(
                    codigo, nombre, duracion, sesiones, estado, socio,
                    rs.getString("nivel"), rs.getInt("ejercicios_sesion")
            );
        } else {
            return new PlanCardio(
                    codigo, nombre, duracion, sesiones, estado, socio,
                    rs.getString("equipo"), rs.getInt("minutos_sesion")
            );
        }
    }
}

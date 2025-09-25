package com.ejemplo.atletas.dao;

import com.ejemplo.atletas.SesionEntrenamiento;
import com.ejemplo.atletas.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EntrenamientoDAOImplDB implements EntrenamientoDAO {

    @Override
    public void agregar(SesionEntrenamiento entrenamiento, int atletaId) {
        String sql = "INSERT INTO entrenamientos (atleta_id, fecha, tipo_entrenamiento, valor_rendimiento, ubicacion, pais) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConexionDB.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, atletaId);
            stmt.setString(2, entrenamiento.getFecha());
            stmt.setString(3, entrenamiento.getTipo());
            stmt.setDouble(4, entrenamiento.getMarca());
            stmt.setString(5, entrenamiento.getUbicacion());
            stmt.setString(6, entrenamiento.getPais());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
    }

    @Override
    public List<SesionEntrenamiento> obtenerPorAtletaId(int atletaId) {
        List<SesionEntrenamiento> entrenamientos = new ArrayList<>();
        String sql = "SELECT * FROM entrenamientos WHERE atleta_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, atletaId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                SesionEntrenamiento sesion = new SesionEntrenamiento(
                        rs.getString("fecha"),
                        rs.getString("tipo_entrenamiento"),
                        rs.getDouble("valor_rendimiento"),
                        rs.getString("ubicacion"),
                        rs.getString("pais")
                );
                sesion.setId(rs.getInt("id"));
                entrenamientos.add(sesion);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(rs);
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
        return entrenamientos;
    }
}
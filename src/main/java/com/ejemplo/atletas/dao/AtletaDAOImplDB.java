package com.ejemplo.atletas.dao;

import com.ejemplo.atletas.Atleta;
import com.ejemplo.atletas.Disciplina;
import com.ejemplo.atletas.util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AtletaDAOImplDB implements AtletaDAO {

    @Override
    public int agregar(Atleta atleta) {
        String sql = "INSERT INTO atletas (nombre_completo, edad, disciplina_id, departamento, nacionalidad, fecha_ingreso) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet generatedKeys = null;
        int atletaId = -1;

        try {
            conn = ConexionDB.getConnection();
            int disciplinaId = obtenerIdDeDisciplina(atleta.getDisciplina().getNombreMostrado(), conn);

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, atleta.getNombre());
            stmt.setInt(2, atleta.getEdad());
            stmt.setInt(3, disciplinaId);
            stmt.setString(4, atleta.getDepartamento());
            stmt.setString(5, atleta.getNacionalidad());
            stmt.setString(6, atleta.getFechaIngreso());

            stmt.executeUpdate();

            generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                atletaId = generatedKeys.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(generatedKeys);
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
        return atletaId;
    }

    @Override
    public List<Atleta> obtenerTodos() {
        List<Atleta> atletas = new ArrayList<>();
        String sql = "SELECT a.*, d.nombre as disciplina_nombre " +
                "FROM atletas a " +
                "JOIN disciplinas d ON a.disciplina_id = d.id";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Disciplina disciplina = Disciplina.fromString(rs.getString("disciplina_nombre"));

                Atleta atleta = new Atleta(
                        rs.getString("nombre_completo"),
                        rs.getInt("edad"),
                        disciplina, // Usamos la disciplina encontrada
                        rs.getString("departamento"),
                        rs.getString("nacionalidad"),
                        rs.getString("fecha_ingreso")
                );
                atleta.setId(rs.getInt("id"));

                atletas.add(atleta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(rs);
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
        return atletas;
    }

    private int obtenerIdDeDisciplina(String nombreDisciplina, Connection conn) throws SQLException {
        String sql = "SELECT id FROM disciplinas WHERE nombre = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nombreDisciplina);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("Disciplina no encontrada: " + nombreDisciplina);
            }
        } finally {
            ConexionDB.close(rs);
            ConexionDB.close(stmt);
        }
    }

    @Override
    public Atleta obtenerPorId(int id) {
        String sql = "SELECT a.*, d.nombre as disciplina_nombre " +
                "FROM atletas a " +
                "JOIN disciplinas d ON a.disciplina_id = d.id " +
                "WHERE a.id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Atleta atleta = null;

        try {
            conn = ConexionDB.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Disciplina disciplina = Disciplina.fromString(rs.getString("disciplina_nombre"));

                atleta = new Atleta(
                        rs.getString("nombre_completo"),
                        rs.getInt("edad"),
                        disciplina,
                        rs.getString("departamento"),
                        rs.getString("nacionalidad"),
                        rs.getString("fecha_ingreso")
                );
                atleta.setId(rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(rs);
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
        return atleta;
    }

    @Override
    public void actualizar(Atleta atleta) {
        String sql = "UPDATE atletas SET nombre_completo = ?, edad = ?, disciplina_id = ?, departamento = ?, nacionalidad = ?, fecha_ingreso = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConexionDB.getConnection();
            int disciplinaId = obtenerIdDeDisciplina(atleta.getDisciplina().getNombreMostrado(), conn);

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, atleta.getNombre());
            stmt.setInt(2, atleta.getEdad());
            stmt.setInt(3, disciplinaId);
            stmt.setString(4, atleta.getDepartamento());
            stmt.setString(5, atleta.getNacionalidad());
            stmt.setString(6, atleta.getFechaIngreso());
            stmt.setInt(7, atleta.getId()); // ID para el WHERE

            stmt.executeUpdate();
            System.out.println("Atleta actualizado con éxito.");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM atletas WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConexionDB.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            stmt.executeUpdate();
            System.out.println("Atleta eliminado con éxito.");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConexionDB.close(stmt);
            ConexionDB.close(conn);
        }
    }
}

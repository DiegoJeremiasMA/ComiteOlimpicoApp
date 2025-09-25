package com.ejemplo.atletas.service;
import com.ejemplo.atletas.Atleta;
import com.ejemplo.atletas.SesionEntrenamiento;
import com.ejemplo.atletas.dao.AtletaDAO;
import com.ejemplo.atletas.dao.EntrenamientoDAO;
import com.ejemplo.atletas.util.ConexionDB;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
public class RespaldoService {

    public void crearRespaldoJSON(AtletaDAO atletaDAO, EntrenamientoDAO entrenamientoDAO) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timestamp = LocalDateTime.now().format(formato);

        String nombreArchivo = "respaldo_atletas_" + timestamp + ".json";

        System.out.println("\n--- Creando respaldo en '" + nombreArchivo + "' ---");

        try {
            List<Atleta> atletas = atletaDAO.obtenerTodos();
            if (atletas.isEmpty()) {
                System.out.println("No hay atletas para respaldar.");
                return;
            }

            for (Atleta atleta : atletas) {
                atleta.setSesiones(entrenamientoDAO.obtenerPorAtletaId(atleta.getId()));
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().create();

            try (Writer writer = new FileWriter(nombreArchivo)) {
                gson.toJson(atletas, writer);
            }

            System.out.println("✅ Respaldo creado con éxito.");

        } catch (IOException e) {
            System.out.println("❌ Error al escribir el archivo JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void restaurarDesdeJSON(AtletaDAO atletaDAO, EntrenamientoDAO entrenamientoDAO) {
        String nombreArchivo = "respaldo_atletas.json";
        System.out.println("\n--- Restaurando desde el respaldo '" + nombreArchivo + "' ---");

        try {
            Gson gson = new Gson();
            Reader reader = new FileReader(nombreArchivo);
            List<Atleta> atletasDelRespaldo = gson.fromJson(reader, new TypeToken<List<Atleta>>() {}.getType());
            reader.close();

            if (atletasDelRespaldo == null || atletasDelRespaldo.isEmpty()) {
                System.out.println("El archivo de respaldo está vacío o no se pudo leer.");
                return;
            }

            try (Connection conn = ConexionDB.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM entrenamientos");
                stmt.executeUpdate("DELETE FROM atletas");
                stmt.executeUpdate("ALTER TABLE atletas AUTO_INCREMENT = 1");
                stmt.executeUpdate("ALTER TABLE entrenamientos AUTO_INCREMENT = 1");
            }

            System.out.println("Base de datos limpiada. Insertando datos del respaldo...");

            for (Atleta atleta : atletasDelRespaldo) {
                int nuevoAtletaId = atletaDAO.agregar(atleta);

                if (nuevoAtletaId != -1 && atleta.getSesiones() != null) {
                    for (SesionEntrenamiento sesion : atleta.getSesiones()) {
                        entrenamientoDAO.agregar(sesion, nuevoAtletaId);
                    }
                }
            }

            System.out.println("✅ Restauración completada con éxito.");

        } catch (Exception e) {
            System.out.println("❌ Error durante la restauración: " + e.getMessage());
            e.printStackTrace();
        }
    }

}

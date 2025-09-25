package com.ejemplo.atletas.service;

import com.ejemplo.atletas.Atleta;
import com.ejemplo.atletas.SesionEntrenamiento;
import com.ejemplo.atletas.dao.AtletaDAO;
import com.ejemplo.atletas.dao.EntrenamientoDAO;
import com.opencsv.CSVWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class ReporteService {

    public void generarReporteCompletoCSV(AtletaDAO atletaDAO, EntrenamientoDAO entrenamientoDAO) {
        String nombreArchivo = "reporte_entrenamientos_" + LocalDate.now() + ".csv";

        try (CSVWriter writer = new CSVWriter(new FileWriter(nombreArchivo))) {
            String[] cabeceras = {
                    "ID_Atleta", "Nombre_Completo", "Edad", "Disciplina", "Departamento",
                    "ID_Entrenamiento", "Fecha", "Tipo_Entrenamiento", "Marca", "Unidad",
                    "Ubicacion", "Pais"
            };
            writer.writeNext(cabeceras);

            List<Atleta> atletas = atletaDAO.obtenerTodos();
            if (atletas.isEmpty()) {
                System.out.println("No hay atletas en la base de datos para generar el reporte.");
                return;
            }

            for (Atleta atleta : atletas) {
                List<SesionEntrenamiento> sesiones = entrenamientoDAO.obtenerPorAtletaId(atleta.getId());

                if (sesiones.isEmpty()) {
                    String[] fila = {
                            String.valueOf(atleta.getId()), atleta.getNombre(), String.valueOf(atleta.getEdad()),
                            atleta.getDisciplina().getNombreMostrado(), atleta.getDepartamento(),
                            "", "", "", "", "", "", ""
                    };
                    writer.writeNext(fila);
                } else {
                    for (SesionEntrenamiento sesion : sesiones) {
                        String[] fila = {
                                String.valueOf(atleta.getId()),
                                atleta.getNombre(),
                                String.valueOf(atleta.getEdad()),
                                atleta.getDisciplina().getNombreMostrado(),
                                atleta.getDepartamento(),
                                String.valueOf(sesion.getId()),
                                sesion.getFecha(),
                                sesion.getTipo(),
                                String.valueOf(sesion.getMarca()),
                                atleta.getDisciplina().getUnidad(),
                                sesion.getUbicacion(),
                                sesion.getPais() != null ? sesion.getPais() : ""
                        };
                        writer.writeNext(fila);
                    }
                }
            }
            System.out.println("\n✅ Reporte '" + nombreArchivo + "' generado con éxito en la raíz del proyecto.");

        } catch (IOException e) {
            System.out.println("❌ Error al generar el archivo CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

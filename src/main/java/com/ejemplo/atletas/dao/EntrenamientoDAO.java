package com.ejemplo.atletas.dao;
import com.ejemplo.atletas.SesionEntrenamiento;
import java.util.List;
public interface EntrenamientoDAO {
    void agregar(SesionEntrenamiento entrenamiento, int atletaId);
    List<SesionEntrenamiento> obtenerPorAtletaId(int atletaId);
}
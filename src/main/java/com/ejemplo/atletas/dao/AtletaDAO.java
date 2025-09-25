package com.ejemplo.atletas.dao;
import com.ejemplo.atletas.Atleta;
import java.util.List;
public interface AtletaDAO {
    int agregar(Atleta atleta);
    Atleta obtenerPorId(int id);
    List<Atleta> obtenerTodos();
    void actualizar(Atleta atleta);
    void eliminar(int id);
}
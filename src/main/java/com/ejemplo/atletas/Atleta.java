package com.ejemplo.atletas;

import java.util.ArrayList;
import java.util.List;

public class Atleta {

    private int id;
    private String nacionalidad;
    private String fechaIngreso;
    private String nombre;
    private int edad;
    private Disciplina disciplina;
    private String departamento;
    private List<SesionEntrenamiento> sesiones;

    public Atleta(String nombre, int edad, Disciplina disciplina, String departamento, String nacionalidad, String fechaIngreso) {
        this.nombre = nombre;
        this.edad = edad;
        this.disciplina = disciplina;
        this.departamento = departamento;
        this.nacionalidad = nacionalidad;
        this.fechaIngreso = fechaIngreso;
        this.sesiones = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(String fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public Disciplina getDisciplina() { return disciplina; }
    public void setDisciplina(Disciplina disciplina) { this.disciplina = disciplina; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public List<SesionEntrenamiento> getSesiones() { return sesiones; }
    public void setSesiones(List<SesionEntrenamiento> sesiones) { this.sesiones = sesiones; }
    public void agregarSesion(SesionEntrenamiento sesion) { this.sesiones.add(sesion); }
}
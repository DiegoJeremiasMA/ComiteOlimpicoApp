package com.ejemplo.atletas;

public class SesionEntrenamiento {

    private int id;
    private String tipo;
    private String ubicacion;
    private String pais;
    private String fecha;
    private double marca;

    public SesionEntrenamiento(String fecha, String tipo, double marca, String ubicacion, String pais) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.marca = marca;
        this.ubicacion = ubicacion;
        this.pais = pais;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public double getMarca() { return marca; }
    public void setMarca(double marca) { this.marca = marca; }
}
package com.ejemplo.atletas;

public enum Disciplina {
    ATLETISMO("Atletismo", "metros", false),
    NATACION("Natación", "segundos", true),
    LEVANTAMIENTO_PESAS("Levantamiento de Pesas", "kg", false),
    CICLISMO("Ciclismo", "segundos", true),
    BOXEO("Boxeo", "puntos", false);

    private final String nombreMostrado;
    private final String unidad;
    private final boolean menorEsMejor;

    Disciplina(String nombreMostrado, String unidad, boolean menorEsMejor) {
        this.nombreMostrado = nombreMostrado;
        this.unidad = unidad;
        this.menorEsMejor = menorEsMejor;
    }

    public String getNombreMostrado() {
        return nombreMostrado;
    }

    public String getUnidad() {
        return unidad;
    }

    public boolean isMenorEsMejor() {
        return menorEsMejor;
    }

    public static Disciplina fromString(String nombre) {
        for (Disciplina d : Disciplina.values()) {
            if (d.getNombreMostrado().equalsIgnoreCase(nombre)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Disciplina no encontrada: " + nombre);
    }
}
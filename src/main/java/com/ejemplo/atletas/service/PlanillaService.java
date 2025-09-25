package com.ejemplo.atletas.service;

import com.ejemplo.atletas.Atleta;
import com.ejemplo.atletas.SesionEntrenamiento;
import java.util.Comparator;
import java.util.List;

public class PlanillaService {

    private static final double PAGO_POR_ENTRENAMIENTO = 100.00; // Q100 por sesión
    private static final double BONO_INTERNACIONAL = 250.00;     // Q250 extra por sesión afuera
    private static final double BONO_POR_RECORD = 500.00;        // Q500 por romper su propia marca

    public void procesarPlanillaDeAtleta(Atleta atleta, List<SesionEntrenamiento> sesiones) {
        if (sesiones.isEmpty()) {
            System.out.println("\nEl atleta " + atleta.getNombre() + " no tiene entrenamientos para procesar.");
            return;
        }

        sesiones.sort(Comparator.comparing(SesionEntrenamiento::getFecha));

        double pagoBase = 0;
        double totalBonoInternacional = 0;
        double totalBonoRecord = 0;
        int recordsRotos = 0;

        double mejorMarcaHastaAhora = -1;

        for (int i = 0; i < sesiones.size(); i++) {
            SesionEntrenamiento sesionActual = sesiones.get(i);

            pagoBase += PAGO_POR_ENTRENAMIENTO;

            if ("Internacional".equalsIgnoreCase(sesionActual.getUbicacion())) {
                totalBonoInternacional += BONO_INTERNACIONAL;
            }

            boolean esMejorMarca = false;
            if (i == 0) {
                mejorMarcaHastaAhora = sesionActual.getMarca();
            } else {
                if (atleta.getDisciplina().isMenorEsMejor()) {
                    if (sesionActual.getMarca() < mejorMarcaHastaAhora) {
                        esMejorMarca = true;
                    }
                } else {
                    if (sesionActual.getMarca() > mejorMarcaHastaAhora) {
                        esMejorMarca = true;
                    }
                }

                if (esMejorMarca) {
                    totalBonoRecord += BONO_POR_RECORD;
                    recordsRotos++;
                    mejorMarcaHastaAhora = sesionActual.getMarca();
                }
            }
        }

        double pagoTotal = pagoBase + totalBonoInternacional + totalBonoRecord;

        System.out.println("\n--- Reporte de Planilla para " + atleta.getNombre() + " ---");
        System.out.printf("Pago base por %d entrenamientos: Q %.2f\n", sesiones.size(), pagoBase);
        System.out.printf("Bono por entrenamientos internacionales: Q %.2f\n", totalBonoInternacional);
        System.out.printf("Bono por %d récord(s) roto(s): Q %.2f\n", recordsRotos, totalBonoRecord);
        System.out.println("-------------------------------------------");
        System.out.printf("PAGO TOTAL A REALIZAR: Q %.2f\n", pagoTotal);
    }
}
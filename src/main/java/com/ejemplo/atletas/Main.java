package com.ejemplo.atletas;

import com.ejemplo.atletas.dao.AtletaDAO;
import com.ejemplo.atletas.dao.AtletaDAOImplDB;
import com.ejemplo.atletas.dao.EntrenamientoDAO;
import com.ejemplo.atletas.dao.EntrenamientoDAOImplDB;
import com.ejemplo.atletas.service.Estadistica;
import com.ejemplo.atletas.service.PlanillaService;
import java.util.List;
import java.util.Scanner;
import com.ejemplo.atletas.service.ReporteService;
import com.ejemplo.atletas.service.RespaldoService;

public class Main {
    private static RespaldoService respaldoService = new RespaldoService();
    private static ReporteService reporteService = new ReporteService();
    private static PlanillaService planillaService = new PlanillaService();
    private static AtletaDAO atletaDAO = new AtletaDAOImplDB();
    private static EntrenamientoDAO entrenamientoDAO = new EntrenamientoDAOImplDB();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n---- Comité Olímpico Guatemalteco ----");
            System.out.println("1. Registrar nuevo atleta");
            System.out.println("2. Ver lista de atletas");
            System.out.println("3. Editar datos de un atleta");
            System.out.println("4. Eliminar un atleta");
            System.out.println("5. Registrar sesión de entrenamiento");
            System.out.println("6. Mostrar historial de un atleta");
            System.out.println("7. Calcular y mostrar estadísticas");
            System.out.println("8. Procesar planilla de pagos");
            System.out.println("9. Generar reporte de atletas en CSV");
            System.out.println("10. Crear Respaldo en JSON");
            System.out.println("11. Restaurar Respaldo desde JSON");
            System.out.println("12. Salir");

            System.out.print("Seleccione una opción: ");
            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1: registrarAtleta(scanner); break;
                case 2: verListaDeAtletas(scanner); break;
                case 3: editarAtleta(scanner); break;
                case 4: eliminarAtleta(scanner); break;
                case 5: registrarSesion(scanner); break;
                case 6: mostrarHistorial(scanner); break;
                case 7: mostrarEstadisticas(scanner); break;
                case 8: procesarPlanilla(scanner); break;
                case 9: generarReporteCSV(); break;
                case 10: respaldoService.crearRespaldoJSON(atletaDAO, entrenamientoDAO); break;
                case 11:
                    System.out.println("ADVERTENCIA: Esta acción borrará todos los datos actuales de la base de datos.");
                    System.out.print("¿Está seguro de que desea continuar? (S/N): ");
                    String confirmacion = scanner.nextLine();
                    if ("S".equalsIgnoreCase(confirmacion)) {
                        respaldoService.restaurarDesdeJSON(atletaDAO, entrenamientoDAO);
                    } else {
                        System.out.println("Restauración cancelada.");
                    }
                    break;
                case 12:
                    System.out.println("¡Adiós!");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 12);
    }
    private static void registrarAtleta(Scanner scanner) {
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine();
        System.out.print("Edad: ");
        int edad = scanner.nextInt();
        scanner.nextLine();

        Disciplina disciplina = seleccionarDisciplina(scanner);

        System.out.print("Departamento: ");
        String departamento = scanner.nextLine();
        System.out.print("Nacionalidad: ");
        String nacionalidad = scanner.nextLine();
        System.out.print("Fecha de Ingreso (YYYY-MM-DD): ");
        String fechaIngreso = scanner.nextLine();

        Atleta nuevoAtleta = new Atleta(nombre, edad, disciplina, departamento, nacionalidad, fechaIngreso);

        atletaDAO.agregar(nuevoAtleta);
        System.out.println("Atleta registrado con éxito en la base de datos.");
    }

    private static void verListaDeAtletas(Scanner scanner) {
        System.out.println("\n--- Lista de Atletas Registrados ---");

        List<Atleta> atletas = atletaDAO.obtenerTodos();

        if (atletas.isEmpty()) {
            System.out.println("No hay atletas registrados en el sistema.");
        } else {
            System.out.printf("%-5s | %-25s | %-20s | %-15s\n", "ID", "Nombre Completo", "Disciplina", "Departamento");
            System.out.println("-------------------------------------------------------------------------");
            for (Atleta atleta : atletas) {
                System.out.printf("%-5d | %-25s | %-20s | %-15s\n",
                        atleta.getId(),
                        atleta.getNombre(),
                        atleta.getDisciplina().getNombreMostrado(),
                        atleta.getDepartamento());
            }
        }

        System.out.print("\nPresiona Enter para volver al menú...");
        scanner.nextLine();
    }

    private static void registrarSesion(Scanner scanner) {
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        System.out.println("Ingrese la fecha de la sesión:");
        System.out.print(" -> Día (DD): ");
        int dia = scanner.nextInt();
        System.out.print(" -> Mes (MM): ");
        int mes = scanner.nextInt();
        System.out.print(" -> Año (YYYY): ");
        int anio = scanner.nextInt();
        scanner.nextLine();
        String fecha = String.format("%04d-%02d-%02d", anio, mes, dia);

        System.out.print("Tipo de entrenamiento (resistencia, técnica, etc.): ");
        String tipo = scanner.nextLine();
        System.out.print("Ubicación (Nacional/Internacional): ");
        String ubicacion = scanner.nextLine();
        String pais = null;
        if (ubicacion.equalsIgnoreCase("Internacional")) {
            System.out.print("País: ");
            pais = scanner.nextLine();
        }

        System.out.print("Marca ("+ atleta.getDisciplina().getUnidad() +"): ");
        double marca = scanner.nextDouble();
        scanner.nextLine();

        SesionEntrenamiento nuevaSesion = new SesionEntrenamiento(fecha, tipo, marca, ubicacion, pais);

        entrenamientoDAO.agregar(nuevaSesion, atleta.getId());
        System.out.println("Sesión registrada con éxito en la base de datos.");
    }

    private static void mostrarHistorial(Scanner scanner) {
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        List<SesionEntrenamiento> entrenamientos = entrenamientoDAO.obtenerPorAtletaId(atleta.getId());

        String unidad = atleta.getDisciplina().getUnidad();
        System.out.println("\n--- Historial de " + atleta.getNombre() + " ---");
        if (entrenamientos.isEmpty()) {
            System.out.println("No hay sesiones registradas.");
        } else {
            for (SesionEntrenamiento sesion : entrenamientos) {
                String fechaMostrada = formatearFechaParaMostrar(sesion.getFecha());
                System.out.println("Fecha: " + fechaMostrada + ", Marca: " + sesion.getMarca() + " " + unidad);
            }
        }
    }

    private static void mostrarEstadisticas(Scanner scanner) {
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        List<SesionEntrenamiento> sesiones = entrenamientoDAO.obtenerPorAtletaId(atleta.getId());

        if (sesiones.isEmpty()) {
            System.out.println("No hay datos suficientes para calcular estadísticas.");
            return;
        }

        String unidad = atleta.getDisciplina().getUnidad();
        System.out.println("\n--- Estadísticas para " + atleta.getNombre() + " ---");

        double promedio = Estadistica.calcularPromedio(sesiones);
        System.out.printf("Promedio de rendimiento: %.2f %s\n", promedio, unidad);

        double mejorMarca = Estadistica.encontrarMejorMarca(sesiones, atleta.getDisciplina());
        System.out.println("Mejor marca: " + mejorMarca + " " + unidad);

        System.out.println("Evolución (ordenado por fecha):");
        List<SesionEntrenamiento> evolucion = Estadistica.obtenerEvolucion(sesiones);
        for (SesionEntrenamiento sesion : evolucion) {
            String fechaMostrada = formatearFechaParaMostrar(sesion.getFecha());
            System.out.println(" -> Fecha: " + fechaMostrada + ", Marca: " + sesion.getMarca() + " " + unidad);
        }

        System.out.println();
        Estadistica.compararRendimientoNacionalVsInternacional(sesiones);
    }

    private static Atleta seleccionarAtleta(Scanner scanner) {
        List<Atleta> atletas = atletaDAO.obtenerTodos();

        if (atletas.isEmpty()) {
            System.out.println("No hay atletas registrados en la base de datos.");
            return null;
        }

        System.out.println("Seleccione un atleta:");
        for (int i = 0; i < atletas.size(); i++) {
            System.out.println((i + 1) + ". " + atletas.get(i).getNombre());
        }

        System.out.print("Número del atleta: ");
        int indice = scanner.nextInt() - 1;
        scanner.nextLine();

        if (indice >= 0 && indice < atletas.size()) {
            return atletas.get(indice);
        } else {
            System.out.println("Selección no válida.");
            return null;
        }
    }

    private static String formatearFechaParaMostrar(String fechaISO) {
        if (fechaISO == null || fechaISO.length() != 10) return fechaISO;
        String[] partes = fechaISO.split("-");
        if (partes.length != 3) return fechaISO;
        return partes[2] + "-" + partes[1] + "-" + partes[0];
    }

    private static Disciplina seleccionarDisciplina(Scanner scanner) {
        System.out.println("Seleccione la disciplina:");
        Disciplina[] disciplinas = Disciplina.values();
        for (int i = 0; i < disciplinas.length; i++) {
            System.out.println((i + 1) + ". " + disciplinas[i].getNombreMostrado());
        }

        int opcion = 0;
        while (opcion < 1 || opcion > disciplinas.length) {
            System.out.print("Opción: ");
            opcion = scanner.nextInt();
            if (opcion < 1 || opcion > disciplinas.length) {
                System.out.println("Opción no válida. Inténtelo de nuevo.");
            }
        }
        scanner.nextLine();
        return disciplinas[opcion - 1];
    }

    private static void procesarPlanilla(Scanner scanner) {
        System.out.println("\n--- Procesar Planilla de Pago ---");
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        List<SesionEntrenamiento> sesiones = entrenamientoDAO.obtenerPorAtletaId(atleta.getId());

        planillaService.procesarPlanillaDeAtleta(atleta, sesiones);
    }

    private static void generarReporteCSV() {
        System.out.println("\n--- Generando Reporte Completo en CSV ---");
        reporteService.generarReporteCompletoCSV(atletaDAO, entrenamientoDAO);
    }

    private static void editarAtleta(Scanner scanner) {
        System.out.println("\n--- Editar Atleta ---");
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        System.out.println("Introduce los nuevos datos (deja en blanco para no cambiar):");

        System.out.print("Nuevo nombre ("+ atleta.getNombre() +"): ");
        String nombre = scanner.nextLine();
        if (!nombre.isEmpty()) atleta.setNombre(nombre);

        System.out.print("Nueva edad ("+ atleta.getEdad() +"): ");
        String edadStr = scanner.nextLine();
        if (!edadStr.isEmpty()) atleta.setEdad(Integer.parseInt(edadStr));

        System.out.print("Nuevo departamento ("+ atleta.getDepartamento() +"): ");
        String depto = scanner.nextLine();
        if (!depto.isEmpty()) atleta.setDepartamento(depto);

        atletaDAO.actualizar(atleta);
    }

    private static void eliminarAtleta(Scanner scanner) {
        System.out.println("\n--- Eliminar Atleta ---");
        Atleta atleta = seleccionarAtleta(scanner);
        if (atleta == null) return;

        System.out.print("¿Estás seguro de que deseas eliminar a " + atleta.getNombre() + "? Esta acción no se puede deshacer. (S/N): ");
        String confirmacion = scanner.nextLine();

        if ("S".equalsIgnoreCase(confirmacion)) {
            atletaDAO.eliminar(atleta.getId());
        } else {
            System.out.println("Eliminación cancelada.");
        }
    }

}
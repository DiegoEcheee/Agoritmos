package pe.unp.logistica;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--todo")) {
            ArbolBMas.demostracion(); Dijkstra.demostracion();
            Mochila.demostracion(); RamificacionPoda.demostracion(); return;
        }
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== DISTRIBUIDORA PIURA | ANÁLISIS DE ALGORITMOS ===");
                System.out.println("1. Árbol B+ | Inventario");
                System.out.println("2. Dijkstra | Camino mínimo");
                System.out.println("3. Mochila 0/1 | Selección de carga");
                System.out.println("4. Ramificación y poda | Ruta de entregas");
                System.out.println("5. Ejecutar los cuatro casos");
                System.out.println("0. Salir");
                System.out.print("Opción: ");
                if (!sc.hasNextLine()) return;
                switch (sc.nextLine().trim()) {
                    case "1" -> ArbolBMas.demostracion();
                    case "2" -> Dijkstra.demostracion();
                    case "3" -> Mochila.demostracion();
                    case "4" -> RamificacionPoda.demostracion();
                    case "5" -> { ArbolBMas.demostracion(); Dijkstra.demostracion(); Mochila.demostracion(); RamificacionPoda.demostracion(); }
                    case "0" -> { return; }
                    default -> System.out.println("Opción inválida.");
                }
            }
        }
    }
}

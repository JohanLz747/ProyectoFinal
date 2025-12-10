   package edu.proyectos.similitud.core;

import java.util.*;
import java.nio.file.*;

public class Proyecto3Controller {

    // Textos de ejemplo
    private String texto1;
    private String texto2;

    private AlgoritmoHelper3 helper = new AlgoritmoHelper3();
    private Scanner scanner = new Scanner(System.in);

    // -------------------------
    // MENÚ PRINCIPAL
    // -------------------------
    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("========================================");
            System.out.println("  PROYECTO 03: Detector de Plagio");
            System.out.println("========================================");
            System.out.println("1) Cargar datos de ejemplo");
            System.out.println("2) Demo simple");
            System.out.println("3) COMPARAR ARCHIVOS (Jaccard + MinHash)");
            System.out.println("0) Salir");
            System.out.print("Elige una opción: ");
            opcion = Integer.parseInt(scanner.nextLine());

            switch (opcion) {
                case 1 -> cargarDatosDeEjemplo();
                case 2 -> demoSimple();
                case 3 -> compararArchivos();
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    // -------------------------
    // OPCIÓN 1: Cargar datos de ejemplo
    // -------------------------
    public void cargarDatosDeEjemplo() {
        texto1 = "Este es un ejemplo de texto para prueba.";
        texto2 = "Este es otro ejemplo de texto similar para prueba.";
        System.out.println("Datos de ejemplo cargados correctamente.");
        System.out.println("Texto 1: " + texto1);
        System.out.println("Texto 2: " + texto2);
    }

    // -------------------------
    // OPCIÓN 2: Demo simple usando los datos de ejemplo
    // -------------------------
    public void demoSimple() {
        if (texto1 == null || texto2 == null) {
            System.out.println("Primero debes cargar datos de ejemplo (opción 1).");
            return;
        }

        System.out.println("=== Demo simple de comparación ===");
        Set<Integer> set1 = helper.generarShingles(texto1, 3);
        Set<Integer> set2 = helper.generarShingles(texto2, 3);

        double jaccard = helper.calcularJaccard(set1, set2);
        int[] firma1 = helper.generarFirmaMinHash(set1);
        int[] firma2 = helper.generarFirmaMinHash(set2);
        double minHash = helper.calcularSimilitudMinHash(firma1, firma2);

        System.out.printf("Similitud Jaccard: %.2f %%\n", jaccard * 100);
        System.out.printf("Similitud MinHash: %.2f %%\n", minHash * 100);

        if (jaccard > 0.7) System.out.println("ALERTA: Posible Plagio Detectado.");
        else System.out.println("Documentos diferentes.");
    }

    // -------------------------
    // OPCIÓN 3: Comparar archivos del disco
    // -------------------------
    public void compararArchivos() {
        System.out.print("Ruta Archivo 1: ");
        String ruta1 = scanner.nextLine().trim();
        String textoArchivo1 = helper.leerArchivo(ruta1);

        System.out.print("Ruta Archivo 2: ");
        String ruta2 = scanner.nextLine().trim();
        String textoArchivo2 = helper.leerArchivo(ruta2);

        if (textoArchivo1 == null || textoArchivo2 == null) return;

        long inicio = System.currentTimeMillis();

        Set<Integer> set1 = helper.generarShingles(textoArchivo1, 3);
        Set<Integer> set2 = helper.generarShingles(textoArchivo2, 3);

        double jaccard = helper.calcularJaccard(set1, set2);
        int[] firma1 = helper.generarFirmaMinHash(set1);
        int[] firma2 = helper.generarFirmaMinHash(set2);
        double minHash = helper.calcularSimilitudMinHash(firma1, firma2);

        long fin = System.currentTimeMillis();

        System.out.println("Resultados (" + (fin - inicio) + " ms):");
        System.out.printf("Similitud Jaccard: %.2f %%\n", jaccard * 100);
        System.out.printf("Similitud MinHash: %.2f %%\n", minHash * 100);

        if (jaccard > 0.7) System.out.println("ALERTA: Posible Plagio Detectado.");
        else System.out.println("Documentos diferentes.");
    }

    // -------------------------
    // MÉTODOS DE COMPATIBILIDAD PARA App.java
    // -------------------------
    public void demoCargarDatos() {
        cargarDatosDeEjemplo();
    }

    public void demoOperacionPrincipal() {
        demoSimple();
    }

    public void demoTareaEstudiante() {
        compararArchivos();
    }

    // -------------------------
    // CLASE AUXILIAR (Helper)
    // -------------------------
    class AlgoritmoHelper3 {

        // Leer archivo como String
        public String leerArchivo(String ruta) {
            try {
                return new String(Files.readAllBytes(Paths.get(ruta)));
            } catch (Exception e) {
                System.out.println("Error al leer el archivo: " + e.getMessage());
                return null;
            }
        }

        // Normalizar texto
        public String normalizarTexto(String texto) {
            texto = texto.toLowerCase();
            texto = texto.replaceAll("[áàä]", "a")
                         .replaceAll("[éèë]", "e")
                         .replaceAll("[íìï]", "i")
                         .replaceAll("[óòö]", "o")
                         .replaceAll("[úùü]", "u")
                         .replaceAll("[^a-z0-9 ]", "");
            return texto;
        }

        // Generar shingles de tamaño k
        public Set<Integer> generarShingles(String texto, int k) {
            Set<Integer> shingles = new HashSet<>();
            texto = normalizarTexto(texto);
            for (int i = 0; i <= texto.length() - k; i++) {
                String shingle = texto.substring(i, i + k);
                shingles.add(shingle.hashCode());
            }
            return shingles;
        }

        // Calcular similitud Jaccard
        public double calcularJaccard(Set<Integer> s1, Set<Integer> s2) {
            Set<Integer> interseccion = new HashSet<>(s1);
            interseccion.retainAll(s2);

            Set<Integer> union = new HashSet<>(s1);
            union.addAll(s2);

            if (union.isEmpty()) return 0.0;
            return (double) interseccion.size() / union.size();
        }

        // MinHash simplificado
        public int[] generarFirmaMinHash(Set<Integer> shingles) {
            int firmas = 100;
            int[] firma = new int[firmas];
            Arrays.fill(firma, Integer.MAX_VALUE);
            for (Integer shingle : shingles) {
                for (int j = 0; j < firmas; j++) {
                    int hash = (shingle + j * 31) % 1000;
                    if (hash < firma[j]) firma[j] = hash;
                }
            }
            return firma;
        }

        public double calcularSimilitudMinHash(int[] f1, int[] f2) {
            int iguales = 0;
            for (int i = 0; i < f1.length; i++) {
                if (f1[i] == f2[i]) iguales++;
            }
            return (double) iguales / f1.length;
        }
    }

   
    public static void main(String[] args) {
        Proyecto3Controller app = new Proyecto3Controller();
        app.mostrarMenu();
    }
}

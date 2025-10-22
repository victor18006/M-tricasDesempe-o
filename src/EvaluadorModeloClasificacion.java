import java.io.*;
import java.util.*;

public class EvaluadorModeloClasificacion {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("SISTEMA DE EVALUACIÓN DE MODELOS DE CLASIFICACIÓN");

        // Paso 1: Solicitar solo los datos requeridos
        System.out.print("Ingrese el nombre del archivo CSV de entrada: ");
        String archivoEntrada = scanner.nextLine();

        System.out.print("Ingrese la cantidad de clases del problema: ");
        int numClases = scanner.nextInt();

        try {
            // Leer y procesar datos
            List<DatoClasificacion> datos = leerDatosCSV(archivoEntrada);

            // Detectar automáticamente los nombres de las clases
            String[] clases = detectarClases(datos);

            // Calcular métricas por clase
            Map<String, MetricasClase> metricasPorClase = calcularMetricasPorClase(datos, clases);

            // Calcular métricas generales
            MetricasGenerales metricasGenerales = calcularMetricasGenerales(metricasPorClase, datos.size());

            // Generar matriz de confusión
            int[][] matrizConfusion = generarMatrizConfusion(datos, clases);

            // Guardar en 3 archivos separados
            guardarResultadosTablas(datos, metricasPorClase, clases, "resultadosTablas.csv");
            guardarClasificacionMetricas(metricasPorClase, metricasGenerales, clases, "clasificacionMetricas.csv");
            guardarMatrizConfusion(matrizConfusion, clases, "matrizConfusion.csv");

            System.out.println("\nProceso completado exitosamente!");
            System.out.println("Archivos generados:");
            System.out.println("- resultadosTablas.csv");
            System.out.println("- clasificacionMetricas.csv");
            System.out.println("- matrizConfusion.csv");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    // Clase para representar un dato de clasificación
    static class DatoClasificacion {
        int id;
        String claseVerdadera;
        String clasePrediccion;

        public DatoClasificacion(int id, String claseVerdadera, String clasePrediccion) {
            this.id = id;
            this.claseVerdadera = claseVerdadera.trim();
            this.clasePrediccion = clasePrediccion.trim();
        }
    }

    // Clase para almacenar métricas por clase
    static class MetricasClase {
        String nombreClase;
        int tp, fp, tn, fn;
        double precision, recall, accuracy, fscore;

        public MetricasClase(String nombreClase) {
            this.nombreClase = nombreClase;
        }

        public void calcularMetricas(int totalDatos) {
            precision = (tp + fp) > 0 ? (double) tp / (tp + fp) : 0;
            recall = (tp + fn) > 0 ? (double) tp / (tp + fn) : 0;
            accuracy = (double) (tp + tn) / totalDatos;
            fscore = (precision + recall) > 0 ?
                    2 * precision * recall / (precision + recall) : 0;
        }
    }

    // Clase para métricas generales
    static class MetricasGenerales {
        double precisionPromedio, recallPromedio, accuracyPromedio, fscorePromedio;
    }

    // Método para leer datos del CSV
    public static List<DatoClasificacion> leerDatosCSV(String archivo) throws IOException {
        List<DatoClasificacion> datos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    continue; // Saltar encabezados
                }

                String[] partes = linea.split(",");
                if (partes.length >= 3) {
                    int id = Integer.parseInt(partes[0].trim());
                    String claseVerdadera = partes[1].trim();
                    String clasePrediccion = partes[2].trim();

                    datos.add(new DatoClasificacion(id, claseVerdadera, clasePrediccion));
                }
            }
        }

        return datos;
    }

    // Método para detectar automáticamente las clases únicas
    public static String[] detectarClases(List<DatoClasificacion> datos) {
        Set<String> clasesSet = new TreeSet<>();

        for (DatoClasificacion dato : datos) {
            clasesSet.add(dato.claseVerdadera);
            clasesSet.add(dato.clasePrediccion);
        }

        return clasesSet.toArray(new String[0]);
    }

    // Método para calcular métricas por clase
    public static Map<String, MetricasClase> calcularMetricasPorClase(
            List<DatoClasificacion> datos, String[] clases) {

        Map<String, MetricasClase> metricas = new HashMap<>();

        // Inicializar métricas para cada clase
        for (String clase : clases) {
            metricas.put(clase, new MetricasClase(clase));
        }

        // Calcular TP, FP, TN, FN para cada clase
        for (String clase : clases) {
            MetricasClase metrica = metricas.get(clase);

            for (DatoClasificacion dato : datos) {
                boolean esVerdadera = dato.claseVerdadera.equals(clase);
                boolean esPredicha = dato.clasePrediccion.equals(clase);

                if (esVerdadera && esPredicha) {
                    metrica.tp++;
                } else if (!esVerdadera && esPredicha) {
                    metrica.fp++;
                } else if (esVerdadera && !esPredicha) {
                    metrica.fn++;
                } else {
                    metrica.tn++;
                }
            }

            metrica.calcularMetricas(datos.size());
        }

        return metricas;
    }

    // Método para determinar TP, FP, TN, FN para un dato específico y clase específica
    public static String determinarMetrica(DatoClasificacion dato, String clase) {
        boolean esVerdadera = dato.claseVerdadera.equals(clase);
        boolean esPredicha = dato.clasePrediccion.equals(clase);

        if (esVerdadera && esPredicha) {
            return "TP";
        } else if (!esVerdadera && esPredicha) {
            return "FP";
        } else if (esVerdadera && !esPredicha) {
            return "FN";
        } else {
            return "TN";
        }
    }

    // Método para calcular métricas generales
    public static MetricasGenerales calcularMetricasGenerales(
            Map<String, MetricasClase> metricasPorClase, int totalDatos) {

        MetricasGenerales generales = new MetricasGenerales();
        int numClases = metricasPorClase.size();

        double sumaPrecision = 0;
        double sumaRecall = 0;
        double sumaAccuracy = 0;
        double sumaFscore = 0;

        for (MetricasClase metrica : metricasPorClase.values()) {
            sumaPrecision += metrica.precision;
            sumaRecall += metrica.recall;
            sumaAccuracy += metrica.accuracy;
            sumaFscore += metrica.fscore;
        }

        generales.precisionPromedio = sumaPrecision / numClases;
        generales.recallPromedio = sumaRecall / numClases;
        generales.accuracyPromedio = sumaAccuracy / numClases;
        generales.fscorePromedio = sumaFscore / numClases;

        return generales;
    }

    // Método para generar matriz de confusión
    public static int[][] generarMatrizConfusion(
            List<DatoClasificacion> datos, String[] clases) {

        int n = clases.length;
        int[][] matriz = new int[n][n];

        // Crear mapa de índices para las clases
        Map<String, Integer> indiceClase = new HashMap<>();
        for (int i = 0; i < n; i++) {
            indiceClase.put(clases[i], i);
        }

        // Llenar matriz de confusión
        for (DatoClasificacion dato : datos) {
            int fila = indiceClase.get(dato.claseVerdadera);
            int columna = indiceClase.get(dato.clasePrediccion);
            matriz[fila][columna]++;
        }

        return matriz;
    }

    // ARCHIVO 1: Resultados de las tablas (similar a Tablas 2, 3 y 4 del archivo anexo)
    public static void guardarResultadosTablas(
            List<DatoClasificacion> datos,
            Map<String, MetricasClase> metricasPorClase,
            String[] clases,
            String archivo) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {

            // TABLA PARA CLASE A
            pw.println("TABLA 1: EVALUACIÓN PARA LA CLASE A");
            pw.println("ID_Dato,Clase_Verdadera,Clase_Prediccion,Evaluacion_Clase_A");
            for (DatoClasificacion dato : datos) {
                String evaluacion = determinarMetrica(dato, "A");
                pw.printf("%d,%s,%s,%s%n", dato.id, dato.claseVerdadera, dato.clasePrediccion, evaluacion);
            }

            MetricasClase claseA = metricasPorClase.get("A");
            pw.printf("Sum TP=%d,Sum TN=%d,Sum FP=%d,Sum FN=%d%n",
                    claseA.tp, claseA.tn, claseA.fp, claseA.fn);
            pw.println();

            // TABLA PARA CLASE B
            pw.println("TABLA 2: EVALUACIÓN PARA LA CLASE B");
            pw.println("ID_Dato,Clase_Verdadera,Clase_Prediccion,Evaluacion_Clase_B");
            for (DatoClasificacion dato : datos) {
                String evaluacion = determinarMetrica(dato, "B");
                pw.printf("%d,%s,%s,%s%n", dato.id, dato.claseVerdadera, dato.clasePrediccion, evaluacion);
            }

            MetricasClase claseB = metricasPorClase.get("B");
            pw.printf("Sum TP=%d,Sum TN=%d,Sum FP=%d,Sum FN=%d%n",
                    claseB.tp, claseB.tn, claseB.fp, claseB.fn);
            pw.println();

            // TABLA PARA CLASE C
            pw.println("TABLA 3: EVALUACIÓN PARA LA CLASE C");
            pw.println("ID_Dato,Clase_Verdadera,Clase_Prediccion,Evaluacion_Clase_C");
            for (DatoClasificacion dato : datos) {
                String evaluacion = determinarMetrica(dato, "C");
                pw.printf("%d,%s,%s,%s%n", dato.id, dato.claseVerdadera, dato.clasePrediccion, evaluacion);
            }

            MetricasClase claseC = metricasPorClase.get("C");
            pw.printf("Sum TP=%d,Sum TN=%d,Sum FP=%d,Sum FN=%d%n",
                    claseC.tp, claseC.tn, claseC.fp, claseC.fn);
        }
    }

    // ARCHIVO 2: Clasificación de métricas (3 renglones: a, b, c)
    public static void guardarClasificacionMetricas(
            Map<String, MetricasClase> metricasPorClase,
            MetricasGenerales metricasGenerales,
            String[] clases,
            String archivo) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {

            // RENGLÓN a: Sum TP, FP, TN, FN por cada clase
            pw.print("Sumatorias");
            for (String clase : clases) {
                MetricasClase metrica = metricasPorClase.get(clase);
                pw.printf(",TP_%s=%d,FP_%s=%d,TN_%s=%d,FN_%s=%d",
                        clase, metrica.tp, clase, metrica.fp, clase, metrica.tn, clase, metrica.fn);
            }
            pw.println();

            // RENGLÓN b: Precision, Recall, Accuracy, F-Score por cada clase
            pw.print("Metricas_Clase");
            for (String clase : clases) {
                MetricasClase metrica = metricasPorClase.get(clase);
                pw.printf(",Precision_%s=%.4f,Recall_%s=%.4f,Accuracy_%s=%.4f,FScore_%s=%.4f",
                        clase, metrica.precision, clase, metrica.recall, clase, metrica.accuracy, clase, metrica.fscore);
            }
            pw.println();

            // RENGLÓN c: Promedio general del modelo
            pw.printf("Promedio_General,Precision=%.4f,Recall=%.4f,Accuracy=%.4f,FScore=%.4f",
                    metricasGenerales.precisionPromedio,
                    metricasGenerales.recallPromedio,
                    metricasGenerales.accuracyPromedio,
                    metricasGenerales.fscorePromedio);
            pw.println();
        }
    }

    // ARCHIVO 3: Matriz de confusión
    public static void guardarMatrizConfusion(
            int[][] matrizConfusion,
            String[] clases,
            String archivo) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {

            // Encabezado de columnas (predicciones)
            pw.print("Verdadero/Predicho");
            for (String clase : clases) {
                pw.print("," + clase);
            }
            pw.println();

            // Filas de la matriz
            for (int i = 0; i < clases.length; i++) {
                pw.print(clases[i]);
                for (int j = 0; j < clases.length; j++) {
                    pw.print("," + matrizConfusion[i][j]);
                }
                pw.println();
            }
        }
    }
}
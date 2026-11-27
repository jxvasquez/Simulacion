package controlador;

import modelo.Estadisticas;
import modelo.ExportadorCSV;
import modelo.ExportadorCSV.FilaResumen;
import modelo.GeneradorUniforme;
import modelo.TransformadaInversaExponencial;
import vista.VistaConsola;
import vista.VistaGraficas;
import vista.VistaGraficas.DatosLambda;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * CONTROLADOR
 * Coordina el flujo de la práctica: pide los cálculos al MODELO
 * y entrega los resultados a la VISTA para que se muestren.
 * También mide tiempos y exporta los CSV que usa la comparación con Python.
 */
public class ControladorSimulacion {

    private static final String LENGUAJE = "Java";
    private static final int REPETICIONES = 30;   // el tiempo reportado es la mediana de estas repeticiones

    /** Resultado de una medición: último arreglo generado y mediana del tiempo en ms. */
    private record Medicion(double[] datos, double tiempoMs) {
    }

    private final int n;
    private final double lambda;
    private final double[] tasas;
    private final Path carpeta;
    private final GeneradorUniforme generador;
    private final VistaConsola consola = new VistaConsola();
    private final VistaGraficas graficas;

    private double[] u;
    private final List<FilaResumen> filasResumen = new ArrayList<>();
    private final Map<String, double[]> muestras = new LinkedHashMap<>();

    public ControladorSimulacion(int n, double lambda, double[] tasas, Long semilla,
                                 boolean mostrarGraficas, Path carpeta) throws IOException {
        this.n = n;
        this.lambda = lambda;
        this.tasas = tasas;
        this.carpeta = carpeta;
        this.generador = new GeneradorUniforme(n, semilla);
        this.graficas = new VistaGraficas(carpeta, mostrarGraficas);
    }

    // ---------- Algoritmo 1 ----------
    public void generarUniformes() throws IOException {
        Medicion m = medir(generador::generar);
        u = m.datos();
        double tiempoMs = m.tiempoMs();

        Estadisticas est = generador.estadisticas();
        consola.mostrarUniformes(est, n, tiempoMs, REPETICIONES);
        consola.mensaje("Histograma guardado en: " + graficas.histogramaUniforme(u));

        filasResumen.add(new FilaResumen(LENGUAJE, "Uniforme", null, n, est, tiempoMs));
        muestras.put("uniforme", u);
    }

    // ---------- Algoritmos 2, 3 y 4 ----------
    public void ejecutarTransformada() throws IOException {
        TransformadaInversaExponencial exp = new TransformadaInversaExponencial(lambda);
        double[] x = exp.transformar(u);
        consola.mostrarTransformada(lambda, x);

        // Algoritmo 3: histograma + curva teórica
        double xMax = 0;
        for (double v : x) xMax = Math.max(xMax, v);
        double[] xTeo = linspace(0, xMax, 500);
        double[] fTeo = exp.densidadTeorica(xTeo);
        Path ruta = graficas.histogramaVsTeorica(x, xTeo, fTeo, lambda);
        consola.titulo("3. HISTOGRAMA Y COMPARACIÓN TEÓRICA");
        consola.mensaje("Gráfica guardada en: " + ruta);

        // Algoritmo 4: estadísticas
        consola.mostrarEstadisticas(lambda, exp.estadisticas());
    }

    // ---------- Algoritmo 5 ----------
    public void compararLambdas() throws IOException {
        consola.titulo("5. EXPERIMENTACIÓN CON DIFERENTES VALORES DE λ");
        double minTasa = Double.MAX_VALUE;
        for (double t : tasas) minTasa = Math.min(minTasa, t);
        double[] xTeo = linspace(0, 6 / minTasa, 500);   // rango común para comparar visualmente

        List<DatosLambda> datosGrafica = new ArrayList<>();
        List<Estadisticas> listaEst = new ArrayList<>();
        List<Double> listaLambdas = new ArrayList<>();

        for (double lam : tasas) {
            TransformadaInversaExponencial exp = new TransformadaInversaExponencial(lam);

            // nueva muestra U(0,1) para cada λ; se mide generar U + transformar
            Medicion m = medir(() -> exp.transformar(generador.generar()));
            double[] muestra = m.datos();
            double tiempoMs = m.tiempoMs();

            Estadisticas est = exp.estadisticas();
            datosGrafica.add(new DatosLambda(lam, muestra, xTeo, exp.densidadTeorica(xTeo)));
            listaEst.add(est);
            listaLambdas.add(lam);
            filasResumen.add(new FilaResumen(LENGUAJE, "Exponencial", lam, n, est, tiempoMs));
            muestras.put("exp_lambda_" + lam, muestra);
        }

        consola.mensaje("Gráfica comparativa guardada en: " + graficas.compararLambdas(datosGrafica));
        consola.mostrarTablaComparativa(listaLambdas, listaEst);
    }

    // ---------- Exportación ----------
    public void exportar() throws IOException {
        Path resumen = carpeta.resolve("resumen.csv");
        Path archivoMuestras = carpeta.resolve("muestras.csv");
        ExportadorCSV.guardarResumen(filasResumen, resumen);
        ExportadorCSV.guardarMuestras(muestras, archivoMuestras);
        consola.mensaje("\nResumen guardado en : " + resumen);
        consola.mensaje("Muestras guardadas en: " + archivoMuestras);
    }

    // ---------- Flujo completo ----------
    public void ejecutar() throws IOException {
        generarUniformes();
        ejecutarTransformada();
        compararLambdas();
        exportar();
        graficas.mostrarVentana();
    }

    // ---------- Utilidades ----------

    /** Ejecuta la tarea REPETICIONES veces y devuelve el último resultado y la mediana del tiempo. */
    private static Medicion medir(Supplier<double[]> tarea) {
        double[] tiempos = new double[REPETICIONES];
        double[] resultado = null;
        for (int i = 0; i < REPETICIONES; i++) {
            long inicio = System.nanoTime();
            resultado = tarea.get();
            tiempos[i] = (System.nanoTime() - inicio) / 1e6;
        }
        Arrays.sort(tiempos);
        double mediana = (REPETICIONES % 2 == 1)
                ? tiempos[REPETICIONES / 2]
                : (tiempos[REPETICIONES / 2 - 1] + tiempos[REPETICIONES / 2]) / 2;
        return new Medicion(resultado, mediana);
    }

    private static double[] linspace(double inicio, double fin, int puntos) {
        double[] v = new double[puntos];
        double paso = (fin - inicio) / (puntos - 1);
        for (int i = 0; i < puntos; i++) v[i] = inicio + i * paso;
        return v;
    }
}

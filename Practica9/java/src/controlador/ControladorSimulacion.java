package controlador;

import modelo.DistribucionObjetivo;
import modelo.DistribucionPropuesta;
import modelo.Estadisticas;
import modelo.ExportadorCSV;
import modelo.ExportadorCSV.FilaResumen;
import modelo.MetodoAceptacionRechazo;
import modelo.ResultadoAceptacionRechazo;
import vista.VistaConsola;
import vista.VistaGraficas;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * CONTROLADOR
 * Coordina el flujo de la práctica: pide los cálculos al MODELO y entrega los
 * resultados a la VISTA. También mide tiempos y exporta los CSV que usa la
 * comparación con Python.
 *
 *   Parte A: f(x) = 2x,  g(x) = 1,  M = 2    con N = 1000, 5000, 10000   (guía)
 *   Parte B: f(x) = 3x², g(x) = 1,  M = 3    con N = 10000               (actividad complementaria)
 *   Parte C: f(x) = 3x², g(x) = 2x, M = 1.5  con N = 10000               (influencia de la propuesta)
 */
public class ControladorSimulacion {

    private static final String LENGUAJE = "Java";
    private static final int REPETICIONES = 30;   // el tiempo reportado es la mediana de estas repeticiones
    private static final Locale L = Locale.US;

    private final int[] valoresN;
    private final int nComplementaria;
    private final Random rng;
    private final Path carpeta;
    private final VistaConsola consola = new VistaConsola();
    private final VistaGraficas graficas;
    private final double[] xTeo = linspace(0, 1, 400);

    private final List<FilaResumen> filasResumen = new ArrayList<>();
    private final Map<String, double[]> aceptados = new LinkedHashMap<>();

    public ControladorSimulacion(int[] valoresN, int nComplementaria, Long semilla,
                                 boolean mostrarGraficas, Path carpeta) throws IOException {
        this.valoresN = valoresN;
        this.nComplementaria = nComplementaria;
        this.rng = (semilla == null) ? new Random() : new Random(semilla);
        this.carpeta = carpeta;
        this.graficas = new VistaGraficas(carpeta, mostrarGraficas);
    }

    // ---------- Parte A: guía (f = 2x, g = 1, M = 2) ----------
    public void parteA() throws IOException {
        consola.titulo("PARTE A. f(x) = 2x  CON PROPUESTA UNIFORME (M = 2)");
        MetodoAceptacionRechazo metodo = new MetodoAceptacionRechazo(
                DistribucionObjetivo.lineal(), DistribucionPropuesta.uniforme(), 2, rng);
        mostrarConfiguracion(metodo);

        List<FilaResumen> filas = new ArrayList<>();
        for (int n : valoresN) filas.add(simular("A", metodo, n));
        consola.mostrarTablaGuia(filas);

        double[] ns = new double[filas.size()], efs = new double[filas.size()];
        for (int i = 0; i < filas.size(); i++) {
            ns[i] = filas.get(i).n();
            efs[i] = filas.get(i).eficienciaPct();
        }
        Path ruta = graficas.eficienciaVsN(ns, efs, 100 / metodo.getM(), "A_eficiencia_vs_N.png");
        consola.mensaje("\nGráfica guardada en: " + ruta);
    }

    // ---------- Parte B: actividad complementaria (f = 3x², g = 1, M = 3) ----------
    public FilaResumen parteB() throws IOException {
        consola.titulo("PARTE B. ACTIVIDAD COMPLEMENTARIA: f(x) = 3x² (M = 3)");
        MetodoAceptacionRechazo metodo = new MetodoAceptacionRechazo(
                DistribucionObjetivo.cuadratica(), DistribucionPropuesta.uniforme(), 3, rng);
        mostrarConfiguracion(metodo);
        return simular("B", metodo, nComplementaria);
    }

    // ---------- Parte C: propuesta mejorada (f = 3x², g = 2x, M = 1.5) ----------
    public FilaResumen parteC() throws IOException {
        consola.titulo("PARTE C. f(x) = 3x² CON PROPUESTA g(x) = 2x (M = 1.5)");
        consola.mensaje("Los candidatos se generan con Transformada Inversa: X = √U");
        MetodoAceptacionRechazo metodo = new MetodoAceptacionRechazo(
                DistribucionObjetivo.cuadratica(), DistribucionPropuesta.lineal(), 1.5, rng);
        mostrarConfiguracion(metodo);
        return simular("C", metodo, nComplementaria);
    }

    // ---------- Una simulación completa ----------
    private FilaResumen simular(String caso, MetodoAceptacionRechazo metodo, int n) throws IOException {
        Medicion m = medir(() -> metodo.ejecutar(n));
        ResultadoAceptacionRechazo r = m.resultado();
        DistribucionObjetivo obj = metodo.getObjetivo();
        DistribucionPropuesta prop = metodo.getPropuesta();
        double[] muestra = r.muestra();

        FilaResumen fila = new FilaResumen(LENGUAJE, caso + "_N" + n, caso, obj.nombre(), prop.nombre(),
                metodo.getM(), n, r.aceptados(), r.rechazados(), r.eficiencia(), r.eficienciaTeorica(),
                obj.media(), Estadisticas.media(muestra), obj.varianza(), Estadisticas.varianza(muestra),
                m.tiempoMs());
        consola.mostrarSimulacion(fila, REPETICIONES);

        // Gráficas: curva con puntos aceptados/rechazados e histograma
        double[] fTeo = metodo.densidadObjetivo(xTeo);
        double[] env = metodo.envolvente(xTeo);
        String exprG = prop.nombre().split("= ")[1];
        String etiquetaEnv = "M·g(x) = " + formatoM(metodo.getM()) + (exprG.equals("1") ? "" : "·" + exprG);
        String sufijo = caso.equals("A") ? "_N" + n : "";

        Path ruta1 = graficas.puntos(r.filtrar(r.x(), true), r.filtrar(r.altura(), true),
                r.filtrar(r.x(), false), r.filtrar(r.altura(), false),
                xTeo, fTeo, env, obj.nombre(), etiquetaEnv,
                String.format(L, "Aceptación-rechazo: %s, %s, M = %s (N = %d)",
                        obj.nombre(), prop.nombre(), formatoM(metodo.getM()), n),
                caso + "_puntos" + sufijo + ".png");
        Path ruta2 = graficas.histograma(muestra, xTeo, fTeo, obj.nombre(),
                String.format(L, "Histograma de aceptados vs %s (N = %d)", obj.nombre(), n),
                caso + "_histograma" + sufijo + ".png");
        consola.mensaje("Gráficas guardadas en: " + ruta1 + "\n                       " + ruta2);

        filasResumen.add(fila);
        aceptados.put(fila.id(), muestra);
        return fila;
    }

    private void mostrarConfiguracion(MetodoAceptacionRechazo metodo) {
        consola.mostrarConfiguracion(metodo.getObjetivo().nombre(), metodo.getPropuesta().nombre(), metodo.getM());
    }

    // ---------- Medición de tiempo ----------
    private record Medicion(ResultadoAceptacionRechazo resultado, double tiempoMs) {
    }

    /** Ejecuta la tarea REPETICIONES veces y devuelve el último resultado y la mediana del tiempo. */
    private static Medicion medir(Supplier<ResultadoAceptacionRechazo> tarea) {
        double[] tiempos = new double[REPETICIONES];
        ResultadoAceptacionRechazo resultado = null;
        for (int i = 0; i < REPETICIONES; i++) {
            long inicio = System.nanoTime();
            resultado = tarea.get();
            tiempos[i] = (System.nanoTime() - inicio) / 1e6;
        }
        return new Medicion(resultado, Estadisticas.mediana(tiempos));
    }

    // ---------- Exportación ----------
    public void exportar() throws IOException {
        Path resumen = carpeta.resolve("resumen.csv");
        Path archivoAceptados = carpeta.resolve("aceptados.csv");
        ExportadorCSV.guardarResumen(filasResumen, resumen);
        ExportadorCSV.guardarAceptados(aceptados, archivoAceptados);
        consola.mensaje("\nResumen guardado en  : " + resumen);
        consola.mensaje("Aceptados guardados en: " + archivoAceptados);
    }

    // ---------- Flujo completo ----------
    public void ejecutar() throws IOException {
        parteA();
        FilaResumen filaB = parteB();
        FilaResumen filaC = parteC();
        int nMax = 0;
        for (int n : valoresN) nMax = Math.max(nMax, n);
        FilaResumen filaA = null;
        for (FilaResumen f : filasResumen) {
            if (f.caso().equals("A") && f.n() == nMax) filaA = f;
        }
        consola.mostrarTablaPropuestas(List.of(filaA, filaB, filaC));
        exportar();
        graficas.mostrarVentana();
    }

    // ---------- Utilidades ----------
    private static String formatoM(double M) {
        return M == Math.rint(M) ? String.valueOf((long) M) : String.valueOf(M);
    }

    private static double[] linspace(double inicio, double fin, int puntos) {
        double[] v = new double[puntos];
        double paso = (fin - inicio) / (puntos - 1);
        for (int i = 0; i < puntos; i++) v[i] = inicio + i * paso;
        return v;
    }
}

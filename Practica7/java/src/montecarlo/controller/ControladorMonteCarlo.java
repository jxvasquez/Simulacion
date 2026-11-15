package montecarlo.controller;

import montecarlo.model.ExperimentoMonteCarlo;
import montecarlo.model.ResultadoExperimento;
import montecarlo.view.VistaConsola;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** CONTROLADOR - Coordina el Modelo y la Vista. */
public class ControladorMonteCarlo {
    private final ExperimentoMonteCarlo modelo;
    private final VistaConsola vista;
    private final long semilla;
    private final int[] tamanios;
    private final List<ResultadoExperimento> resultados = new ArrayList<>();

    public ControladorMonteCarlo(VistaConsola vista, long semilla, int[] tamanios) {
        this.modelo = new ExperimentoMonteCarlo(semilla);
        this.vista = vista;
        this.semilla = semilla;
        this.tamanios = tamanios;
    }

    public void ejecutar() {
        // Calentamiento de la JVM (JIT) para que los tiempos sean justos
        modelo.estimarPi(200_000);

        vista.mostrarEncabezado(semilla);
        for (int n : tamanios) {
            ResultadoExperimento r = modelo.estimarPi(n);
            resultados.add(r);
            vista.mostrarResultado(r);
        }
        guardarCsv("resultados_java.csv");
        vista.mostrarMensaje("\nArchivo generado: resultados_java.csv");
    }

    private void guardarCsv(String archivo) {
        try (PrintWriter pw = new PrintWriter(archivo, "UTF-8")) {
            pw.println("N,Dentro,PiEstimado,ErrorAbsoluto,TiempoSeg");
            for (ResultadoExperimento r : resultados) {
                pw.println(String.format(Locale.US, "%d,%d,%.10f,%.10f,%.6f",
                        r.getN(), r.getDentro(), r.getPiEstimado(),
                        r.getErrorAbsoluto(), r.getTiempoSeg()));
            }
        } catch (IOException e) {
            vista.mostrarMensaje("Error al guardar CSV: " + e.getMessage());
        }
    }
}

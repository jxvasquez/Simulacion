package montecarlo.view;

import montecarlo.model.ResultadoExperimento;

/** VISTA - Presentación de resultados en consola. */
public class VistaConsola {

    public void mostrarEncabezado(long semilla) {
        String linea = "=".repeat(72);
        System.out.println(linea);
        System.out.println("  ESTIMACION DE PI MEDIANTE MONTE CARLO  (Java - MVC)");
        System.out.printf("  Generador: LCG  a=1664525, c=1013904223, m=2^32   semilla=%d%n", semilla);
        System.out.printf("  Valor real de PI = %.10f%n", Math.PI);
        System.out.println(linea);
        System.out.printf("%12s | %12s | %12s | %12s | %10s%n",
                "N", "Dentro (Nc)", "PI estimado", "Error abs.", "Tiempo (s)");
        System.out.println("-".repeat(72));
    }

    public void mostrarResultado(ResultadoExperimento r) {
        System.out.printf("%,12d | %,12d | %12.8f | %12.8f | %10.5f%n",
                r.getN(), r.getDentro(), r.getPiEstimado(),
                r.getErrorAbsoluto(), r.getTiempoSeg());
    }

    public void mostrarMensaje(String msg) {
        System.out.println(msg);
    }
}

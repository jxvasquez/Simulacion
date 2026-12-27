package vista;

import modelo.ExportadorCSV.FilaResumen;

import java.util.List;
import java.util.Locale;

/**
 * VISTA (consola)
 * Solo muestra resultados en texto. No calcula nada.
 */
public class VistaConsola {

    private static final Locale L = Locale.US;   // punto decimal en cualquier sistema

    public void titulo(String texto) {
        String linea = "=".repeat(78);
        int espacios = Math.max(0, (78 - texto.length()) / 2);
        System.out.println("\n" + linea);
        System.out.println(" ".repeat(espacios) + texto);
        System.out.println(linea);
    }

    public void mensaje(String texto) {
        System.out.println(texto);
    }

    public void mostrarConfiguracion(String objetivo, String propuesta, double M) {
        System.out.printf(L, "Distribución objetivo  : %s   (0 ≤ x ≤ 1)%n", objetivo);
        System.out.printf(L, "Distribución propuesta : %s%n", propuesta);
        System.out.printf(L, "Constante M            : %s%n", formatoM(M));
        System.out.println("Criterio de aceptación : U ≤ f(X) / (M·g(X))");
        System.out.printf(L, "Eficiencia teórica     : 100 / M = %.2f %%%n", 100 / M);
    }

    public void mostrarSimulacion(FilaResumen f, int repeticiones) {
        System.out.printf(L, "%n--- N = %d candidatos ---%n", f.n());
        System.out.printf(L, "Aceptados   : %d%n", f.aceptados());
        System.out.printf(L, "Rechazados  : %d%n", f.rechazados());
        System.out.printf(L, "Eficiencia  : %.2f %%   (teórica = %.2f %%)%n", f.eficienciaPct(), f.eficienciaTeoricaPct());
        System.out.printf(L, "Media       : %.6f   (teórica = %.6f)%n", f.mediaExperimental(), f.mediaTeorica());
        System.out.printf(L, "Varianza    : %.6f   (teórica = %.6f)%n", f.varianzaExperimental(), f.varianzaTeorica());
        System.out.printf(L, "Tiempo      : %.4f ms (mediana de %d repeticiones)%n", f.tiempoMs(), repeticiones);
    }

    /** Tabla de "Resultados esperados" de la guía. */
    public void mostrarTablaGuia(List<FilaResumen> filas) {
        titulo("TABLA DE RESULTADOS (Resultados esperados de la guía)");
        String fmt = "%21s %10s %11s %15s %23s %22s%n";
        System.out.printf(L, fmt, "Número de candidatos", "Aceptados", "Rechazados", "Eficiencia (%)",
                "Eficiencia teórica (%)", "Diferencia (puntos %)");
        for (FilaResumen f : filas) {
            System.out.printf(L, "%21d %10d %11d %15.2f %23.2f %22.2f%n", f.n(), f.aceptados(), f.rechazados(),
                    f.eficienciaPct(), f.eficienciaTeoricaPct(),
                    Math.abs(f.eficienciaPct() - f.eficienciaTeoricaPct()));
        }
    }

    public void mostrarTablaPropuestas(List<FilaResumen> filas) {
        titulo("INFLUENCIA DE LA DISTRIBUCIÓN PROPUESTA (N = 10 000)");
        String fmt = "%4s %11s %10s %5s %10s %15s %23s%n";
        System.out.printf(L, fmt, "Caso", "Objetivo", "Propuesta", "M", "Aceptados", "Eficiencia (%)",
                "Eficiencia teórica (%)");
        for (FilaResumen f : filas) {
            System.out.printf(L, "%4s %11s %10s %5.2f %10d %15.2f %23.2f%n", f.caso(), f.objetivo(), f.propuesta(),
                    f.M(), f.aceptados(), f.eficienciaPct(), f.eficienciaTeoricaPct());
        }
        System.out.println("\nA menor M (propuesta más parecida a la objetivo), mayor eficiencia.");
    }

    private static String formatoM(double M) {
        return M == Math.rint(M) ? String.valueOf((long) M) : String.valueOf(M);
    }
}

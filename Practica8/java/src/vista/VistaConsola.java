package vista;

import modelo.Estadisticas;

import java.util.List;
import java.util.Locale;

/**
 * VISTA (consola)
 * Solo muestra resultados en texto. No calcula nada.
 */
public class VistaConsola {

    private static final Locale L = Locale.US;   // punto decimal en cualquier sistema

    public void titulo(String texto) {
        String linea = "=".repeat(70);
        int espacios = Math.max(0, (70 - texto.length()) / 2);
        System.out.println("\n" + linea);
        System.out.println(" ".repeat(espacios) + texto);
        System.out.println(linea);
    }

    public void mostrarUniformes(Estadisticas e, int n, double tiempoMs, int repeticiones) {
        titulo("1. GENERACIÓN DE VARIABLES UNIFORMES U(0,1)");
        System.out.printf(L, "Cantidad de datos generados : %d%n", n);
        System.out.printf(L, "Media experimental          : %.6f   (teórica = %.6f)%n",
                e.mediaExperimental(), e.mediaTeorica());
        System.out.printf(L, "Varianza experimental       : %.6f   (teórica = %.6f)%n",
                e.varianzaExperimental(), e.varianzaTeorica());
        System.out.printf(L, "Error media / varianza      : %.4f %% / %.4f %%%n",
                e.errorMediaPct(), e.errorVarianzaPct());
        System.out.printf(L, "Tiempo de generación        : %.4f ms (mediana de %d repeticiones)%n",
                tiempoMs, repeticiones);
    }

    public void mostrarTransformada(double lambda, double[] muestra) {
        titulo(String.format(L, "2. TRANSFORMADA INVERSA  X = -ln(1-U)/λ   (λ = %.1f)", lambda));
        System.out.println("Primeros 10 valores generados:");
        for (int i = 0; i < Math.min(10, muestra.length); i++) {
            System.out.printf(L, "  X[%2d] = %.6f%n", i + 1, muestra[i]);
        }
        System.out.printf(L, "Cantidad de datos generados : %d%n", muestra.length);
    }

    public void mostrarEstadisticas(double lambda, Estadisticas e) {
        titulo(String.format(L, "4. COMPARACIÓN DE MEDIDAS ESTADÍSTICAS (λ = %.1f)", lambda));
        System.out.println("Resultados experimentales:");
        System.out.printf(L, "  Media    = %.6f%n", e.mediaExperimental());
        System.out.printf(L, "  Varianza = %.6f%n", e.varianzaExperimental());
        System.out.println("Resultados teóricos:");
        System.out.printf(L, "  Media    = 1/λ  = %.6f%n", e.mediaTeorica());
        System.out.printf(L, "  Varianza = 1/λ² = %.6f%n", e.varianzaTeorica());
        System.out.println("Errores porcentuales:");
        System.out.printf(L, "  Error media    = %.4f %%%n", e.errorMediaPct());
        System.out.printf(L, "  Error varianza = %.4f %%%n", e.errorVarianzaPct());
    }

    public void mostrarTablaComparativa(List<Double> lambdas, List<Estadisticas> lista) {
        titulo("TABLA COMPARATIVA (Resultados esperados)");
        String formato = "%6s %14s %19s %17s %22s %16s %19s%n";
        System.out.printf(L, formato, "λ", "Media teórica", "Media experimental", "Varianza teórica",
                "Varianza experimental", "Error media (%)", "Error varianza (%)");
        for (int i = 0; i < lista.size(); i++) {
            Estadisticas e = lista.get(i);
            System.out.printf(L, "%6.4f %14.4f %19.4f %17.4f %22.4f %16.4f %19.4f%n",
                    lambdas.get(i), e.mediaTeorica(), e.mediaExperimental(), e.varianzaTeorica(),
                    e.varianzaExperimental(), e.errorMediaPct(), e.errorVarianzaPct());
        }
    }

    public void mensaje(String texto) {
        System.out.println(texto);
    }
}

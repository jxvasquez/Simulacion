package modelo;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * MODELO (persistencia)
 * Guarda los resultados en CSV con el MISMO formato que la versión en Python,
 * para que el script de comparación pueda leer ambos.
 *
 *   resumen.csv  -> una fila por distribución / valor de λ
 *   muestras.csv -> una columna por muestra generada
 */
public class ExportadorCSV {

    /** Una fila de resumen.csv. lambda es null para la distribución uniforme. */
    public record FilaResumen(String lenguaje, String distribucion, Double lambda, int n,
                              Estadisticas est, double tiempoMs) {
    }

    private static final String CABECERA_RESUMEN =
            "lenguaje,distribucion,lambda,n,media_teorica,media_experimental,"
            + "varianza_teorica,varianza_experimental,error_media_pct,error_varianza_pct,tiempo_ms";

    public static void guardarResumen(List<FilaResumen> filas, Path ruta) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(ruta, StandardCharsets.UTF_8))) {
            out.println(CABECERA_RESUMEN);
            for (FilaResumen f : filas) {
                Estadisticas e = f.est();
                // Double.toString siempre usa punto decimal, sin importar el idioma del sistema
                out.println(String.join(",",
                        f.lenguaje(),
                        f.distribucion(),
                        f.lambda() == null ? "" : Double.toString(f.lambda()),
                        Integer.toString(f.n()),
                        Double.toString(e.mediaTeorica()),
                        Double.toString(e.mediaExperimental()),
                        Double.toString(e.varianzaTeorica()),
                        Double.toString(e.varianzaExperimental()),
                        Double.toString(e.errorMediaPct()),
                        Double.toString(e.errorVarianzaPct()),
                        Double.toString(f.tiempoMs())));
            }
        }
    }

    /** muestras: columnas en orden de inserción (usar LinkedHashMap). */
    public static void guardarMuestras(Map<String, double[]> muestras, Path ruta) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(ruta, StandardCharsets.UTF_8))) {
            out.println(String.join(",", muestras.keySet()));
            List<double[]> columnas = List.copyOf(muestras.values());
            int filas = columnas.get(0).length;
            StringBuilder linea = new StringBuilder();
            for (int i = 0; i < filas; i++) {
                linea.setLength(0);
                for (int c = 0; c < columnas.size(); c++) {
                    if (c > 0) linea.append(',');
                    linea.append(String.format(Locale.ROOT, "%.10f", columnas.get(c)[i]));
                }
                out.println(linea);
            }
        }
    }
}

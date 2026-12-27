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
 *   resumen.csv   -> una fila por simulación
 *   aceptados.csv -> valores aceptados de cada simulación (formato largo: id, valor)
 */
public class ExportadorCSV {

    /** Una fila de resumen.csv. */
    public record FilaResumen(String lenguaje, String id, String caso, String objetivo, String propuesta,
                              double M, int n, int aceptados, int rechazados,
                              double eficienciaPct, double eficienciaTeoricaPct,
                              double mediaTeorica, double mediaExperimental,
                              double varianzaTeorica, double varianzaExperimental, double tiempoMs) {
    }

    private static final String CABECERA =
            "lenguaje,id,caso,objetivo,propuesta,M,n,aceptados,rechazados,eficiencia_pct,"
            + "eficiencia_teorica_pct,media_teorica,media_experimental,varianza_teorica,"
            + "varianza_experimental,tiempo_ms";

    public static void guardarResumen(List<FilaResumen> filas, Path ruta) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(ruta, StandardCharsets.UTF_8))) {
            out.println(CABECERA);
            for (FilaResumen f : filas) {
                // Double.toString siempre usa punto decimal, sin importar el idioma del sistema
                out.println(String.join(",",
                        f.lenguaje(), f.id(), f.caso(), f.objetivo(), f.propuesta(),
                        Double.toString(f.M()), Integer.toString(f.n()),
                        Integer.toString(f.aceptados()), Integer.toString(f.rechazados()),
                        Double.toString(f.eficienciaPct()), Double.toString(f.eficienciaTeoricaPct()),
                        Double.toString(f.mediaTeorica()), Double.toString(f.mediaExperimental()),
                        Double.toString(f.varianzaTeorica()), Double.toString(f.varianzaExperimental()),
                        Double.toString(f.tiempoMs())));
            }
        }
    }

    /** muestras: {id_simulacion: valores aceptados}, en orden de inserción (usar LinkedHashMap). */
    public static void guardarAceptados(Map<String, double[]> muestras, Path ruta) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(ruta, StandardCharsets.UTF_8))) {
            out.println("id,valor");
            for (Map.Entry<String, double[]> e : muestras.entrySet()) {
                for (double v : e.getValue()) {
                    out.println(e.getKey() + "," + String.format(Locale.ROOT, "%.10f", v));
                }
            }
        }
    }
}

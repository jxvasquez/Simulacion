package vista;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * VISTA (gráficas)
 * Dibuja las gráficas con Java2D (sin librerías externas), las guarda como PNG
 * y, si se desea, las muestra en una ventana con pestañas.
 */
public class VistaGraficas {

    /** Datos de una curva para la gráfica comparativa de λ. */
    public record DatosLambda(double lambda, double[] muestra, double[] xTeo, double[] fTeo) {
    }

    private static final Locale L = Locale.US;
    private static final Color[] COLORES = {
            new Color(31, 119, 180), new Color(255, 127, 14),
            new Color(44, 160, 44), new Color(148, 103, 189)};

    private final Path carpeta;
    private final boolean mostrar;
    private final List<Path> generadas = new ArrayList<>();

    public VistaGraficas(Path carpeta, boolean mostrar) throws IOException {
        this.carpeta = carpeta;
        this.mostrar = mostrar;
        Files.createDirectories(carpeta);
    }

    public Path histogramaUniforme(double[] u) throws IOException {
        double[] dens = histograma(u, 0, 1, 30);
        double yMax = Math.max(max(dens), 1) * 1.15;
        Lienzo l = new Lienzo("Histograma de números uniformes U(0,1)", "u", "Densidad", 0, 1, 0, yMax);
        l.barras(0, 1, dens, new Color(70, 130, 180, 180), Color.BLACK, "Muestra U(0,1)");
        l.lineaHorizontal(1, Color.RED, "Densidad teórica f(u) = 1");
        return registrar(l.guardar(carpeta.resolve("1_histograma_uniforme.png")));
    }

    public Path histogramaVsTeorica(double[] x, double[] xTeo, double[] fTeo, double lambda) throws IOException {
        double xMax = max(x);
        double[] dens = histograma(x, 0, xMax, 50);
        double yMax = Math.max(max(dens), max(fTeo)) * 1.1;
        Lienzo l = new Lienzo(String.format(L, "Distribución exponencial por Transformada Inversa (λ = %.1f)", lambda),
                "x", "Densidad", 0, xMax, 0, yMax);
        l.barras(0, xMax, dens, new Color(144, 238, 144, 200), Color.DARK_GRAY, "Histograma empírico");
        l.curva(xTeo, fTeo, Color.RED, String.format(L, "Densidad teórica f(x) = %.1f·e^(-%.1fx)", lambda, lambda));
        String nombre = String.format(L, "3_exponencial_vs_teorica_lambda_%.1f.png", lambda);
        return registrar(l.guardar(carpeta.resolve(nombre)));
    }

    public Path compararLambdas(List<DatosLambda> datos) throws IOException {
        double xMax = datos.get(0).xTeo()[datos.get(0).xTeo().length - 1];
        double yMax = 0;
        List<double[]> densidades = new ArrayList<>();
        for (DatosLambda d : datos) {
            double[] dens = histograma(d.muestra(), 0, xMax, 60);
            densidades.add(dens);
            yMax = Math.max(yMax, Math.max(max(dens), max(d.fTeo())));
        }
        Lienzo l = new Lienzo("Comparación de la distribución exponencial para distintos λ",
                "x", "Densidad", 0, xMax, 0, yMax * 1.1);
        for (int i = 0; i < datos.size(); i++) {
            Color c = COLORES[i % COLORES.length];
            Color translucido = new Color(c.getRed(), c.getGreen(), c.getBlue(), 75);
            l.barras(0, xMax, densidades.get(i), translucido, null,
                    String.format(L, "Muestra λ = %.1f", datos.get(i).lambda()));
        }
        for (int i = 0; i < datos.size(); i++) {
            DatosLambda d = datos.get(i);
            l.curva(d.xTeo(), d.fTeo(), COLORES[i % COLORES.length],
                    String.format(L, "Teórica λ = %.1f", d.lambda()));
        }
        return registrar(l.guardar(carpeta.resolve("5_comparacion_lambdas.png")));
    }

    /** Abre una ventana con una pestaña por gráfica (si hay pantalla disponible). */
    public void mostrarVentana() {
        if (!mostrar || GraphicsEnvironment.isHeadless() || generadas.isEmpty()) return;
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Práctica 08 - Transformada Inversa (Java)");
            JTabbedPane pestanas = new JTabbedPane();
            for (Path p : generadas) {
                ImageIcon icono = new ImageIcon(p.toAbsolutePath().toString());
                icono.getImage().flush();   // evita que se muestre una versión vieja en caché
                pestanas.addTab(p.getFileName().toString(), new JLabel(icono));
            }
            ventana.add(pestanas);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }

    // ----- Utilidades de presentación -----

    /** Histograma normalizado como densidad (área total = 1), igual que density=True en Matplotlib. */
    private static double[] histograma(double[] datos, double min, double max, int bins) {
        int[] conteo = new int[bins];
        int dentro = 0;
        double ancho = (max - min) / bins;
        for (double d : datos) {
            if (d < min || d > max) continue;
            int i = (int) ((d - min) / ancho);
            if (i == bins) i--;           // el valor máximo cae en la última barra
            conteo[i]++;
            dentro++;
        }
        double[] dens = new double[bins];
        for (int i = 0; i < bins; i++) dens[i] = conteo[i] / (dentro * ancho);
        return dens;
    }

    private static double max(double[] v) {
        double m = Double.NEGATIVE_INFINITY;
        for (double d : v) m = Math.max(m, d);
        return m;
    }

    private Path registrar(Path p) {
        generadas.add(p);
        return p;
    }
}

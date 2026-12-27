package vista;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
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
 * y, si se desea, las muestra juntas en una ventana con pestañas.
 */
public class VistaGraficas {

    private static final Locale L = Locale.US;
    private static final Color VERDE = new Color(44, 160, 44, 115);
    private static final Color ROJO = new Color(214, 39, 40, 115);
    private static final Color AZUL = new Color(31, 119, 180);

    private final Path carpeta;
    private final boolean mostrar;
    private final List<Path> generadas = new ArrayList<>();

    public VistaGraficas(Path carpeta, boolean mostrar) throws IOException {
        this.carpeta = carpeta;
        this.mostrar = mostrar;
        Files.createDirectories(carpeta);
    }

    /** Candidatos aceptados (bajo f) y rechazados (entre f y M·g). */
    public Path puntos(double[] xAcept, double[] yAcept, double[] xRech, double[] yRech,
                       double[] xTeo, double[] fTeo, double[] envolvente,
                       String etiquetaF, String etiquetaEnv, String titulo, String archivo) throws IOException {
        double yMax = max(envolvente) * 1.08;
        Lienzo l = new Lienzo(titulo, "x", "U · M · g(X)", 0, 1, 0, yMax);
        l.setLeyendaIzquierda(true);
        l.puntos(xRech, yRech, ROJO, 3.5, "Rechazados (" + xRech.length + ")");
        l.puntos(xAcept, yAcept, VERDE, 3.5, "Aceptados (" + xAcept.length + ")");
        l.curva(xTeo, fTeo, Color.BLACK, etiquetaF);
        l.curvaDiscontinua(xTeo, envolvente, AZUL, etiquetaEnv);
        return registrar(l.guardar(carpeta.resolve(archivo)));
    }

    public Path histograma(double[] muestra, double[] xTeo, double[] fTeo, String etiquetaF,
                           String titulo, String archivo) throws IOException {
        double[] dens = histograma(muestra, 0, 1, 25);
        double yMax = Math.max(max(dens), max(fTeo)) * 1.05;
        Lienzo l = new Lienzo(titulo, "x", "Densidad", 0, 1, 0, yMax);
        l.setLeyendaIzquierda(true);
        l.barras(0, 1, dens, new Color(60, 179, 113, 190), Color.DARK_GRAY,
                "Valores aceptados (n = " + muestra.length + ")");
        l.curva(xTeo, fTeo, Color.RED, "Densidad teórica " + etiquetaF);
        return registrar(l.guardar(carpeta.resolve(archivo)));
    }

    public Path eficienciaVsN(double[] ns, double[] eficiencias, double teorica, String archivo) throws IOException {
        double margen = 6;
        for (double e : eficiencias) margen = Math.max(margen, Math.abs(e - teorica) + 2);
        Lienzo l = new Lienzo("Eficiencia experimental vs teórica según N", "Número de candidatos N",
                "Eficiencia (%)", 0, max(ns) * 1.1, teorica - margen, teorica + margen);
        l.lineaHorizontalDiscontinua(teorica, Color.RED, String.format(L, "Eficiencia teórica = %.2f %%", teorica));
        l.curva(ns, eficiencias, AZUL, "Eficiencia experimental");
        l.puntos(ns, eficiencias, AZUL, 11, null);
        for (int i = 0; i < ns.length; i++) {
            boolean arriba = eficiencias[i] >= teorica;   // la etiqueta se aleja de la línea teórica
            l.texto(ns[i], eficiencias[i], String.format(L, "%.2f %%", eficiencias[i]), arriba ? -12 : 24);
        }
        return registrar(l.guardar(carpeta.resolve(archivo)));
    }

    /** Abre una ventana con una pestaña por gráfica (si hay pantalla disponible). */
    public void mostrarVentana() {
        if (!mostrar || GraphicsEnvironment.isHeadless() || generadas.isEmpty()) return;
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Práctica 09 - Aceptación-rechazo (Java)");
            JTabbedPane pestanas = new JTabbedPane();
            for (Path p : generadas) {
                ImageIcon icono = new ImageIcon(p.toAbsolutePath().toString());
                icono.getImage().flush();   // evita que se muestre una versión vieja en caché
                pestanas.addTab(p.getFileName().toString().replace(".png", ""),
                        new JScrollPane(new JLabel(icono)));
            }
            ventana.add(pestanas);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(new Dimension(1000, 740));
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
            if (i == bins) i--;
            conteo[i]++;
            dentro++;
        }
        double[] dens = new double[bins];
        for (int i = 0; i < bins; i++) dens[i] = dentro == 0 ? 0 : conteo[i] / (dentro * ancho);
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

package vista;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * VISTA (apoyo)
 * Lienzo sencillo para dibujar gráficas con Java2D, sin librerías externas.
 * Permite dibujar barras de histograma, curvas, líneas horizontales y una leyenda,
 * y guardar el resultado como imagen PNG.
 */
public class Lienzo {

    private static final int ANCHO = 960, ALTO = 600;
    private static final int IZQ = 80, DER = 30, ARR = 55, ABA = 65;
    private static final int AREA_ANCHO = ANCHO - IZQ - DER;
    private static final int AREA_ALTO = ALTO - ARR - ABA;

    private record EntradaLeyenda(Color color, String texto, boolean esLinea) {
    }

    private final BufferedImage imagen;
    private final Graphics2D g;
    private final double xMin, xMax, yMin, yMax;
    private final List<EntradaLeyenda> leyenda = new ArrayList<>();

    public Lienzo(String titulo, String ejeX, String ejeY,
                  double xMin, double xMax, double yMin, double yMax) {
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;

        imagen = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
        g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ANCHO, ALTO);

        dibujarTextos(titulo, ejeX, ejeY);
        dibujarCuadriculaYMarcas();
        g.setClip(IZQ, ARR, AREA_ANCHO, AREA_ALTO);   // los datos no salen del área de la gráfica
    }

    // ----- Conversión de coordenadas de datos a píxeles -----
    private double px(double x) {
        return IZQ + (x - xMin) / (xMax - xMin) * AREA_ANCHO;
    }

    private double py(double y) {
        return ARR + AREA_ALTO - (y - yMin) / (yMax - yMin) * AREA_ALTO;
    }

    // ----- Elementos de la gráfica -----

    /** Barras de histograma entre [min, max] con alturas = densidades. */
    public void barras(double min, double max, double[] densidades,
                       Color relleno, Color borde, String etiqueta) {
        double ancho = (max - min) / densidades.length;
        for (int i = 0; i < densidades.length; i++) {
            double x0 = px(min + i * ancho), x1 = px(min + (i + 1) * ancho);
            double y0 = py(densidades[i]), yBase = py(0);
            int x = (int) Math.round(x0), w = Math.max(1, (int) Math.round(x1) - x);
            int y = (int) Math.round(y0), h = (int) Math.round(yBase - y0);
            g.setColor(relleno);
            g.fillRect(x, y, w, h);
            if (borde != null) {
                g.setColor(borde);
                g.setStroke(new BasicStroke(0.8f));
                g.drawRect(x, y, w, h);
            }
        }
        leyenda.add(new EntradaLeyenda(relleno, etiqueta, false));
    }

    public void curva(double[] x, double[] y, Color color, String etiqueta) {
        Path2D.Double camino = new Path2D.Double();
        camino.moveTo(px(x[0]), py(y[0]));
        for (int i = 1; i < x.length; i++) camino.lineTo(px(x[i]), py(y[i]));
        g.setColor(color);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(camino);
        leyenda.add(new EntradaLeyenda(color, etiqueta, true));
    }

    public void lineaHorizontal(double y, Color color, String etiqueta) {
        curva(new double[]{xMin, xMax}, new double[]{y, y}, color, etiqueta);
    }

    /** Dibuja el marco y la leyenda, y guarda la imagen como PNG. */
    public Path guardar(Path ruta) throws IOException {
        g.setClip(null);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1f));
        g.drawRect(IZQ, ARR, AREA_ANCHO, AREA_ALTO);
        dibujarLeyenda();
        g.dispose();
        ImageIO.write(imagen, "png", ruta.toFile());
        return ruta;
    }

    // ----- Partes internas -----

    private void dibujarTextos(String titulo, String ejeX, String ejeY) {
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(titulo, (ANCHO - fm.stringWidth(titulo)) / 2, 32);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        fm = g.getFontMetrics();
        g.drawString(ejeX, IZQ + (AREA_ANCHO - fm.stringWidth(ejeX)) / 2, ALTO - 18);

        AffineTransform original = g.getTransform();
        g.rotate(-Math.PI / 2);
        g.drawString(ejeY, -(ARR + (AREA_ALTO + fm.stringWidth(ejeY)) / 2), 22);
        g.setTransform(original);
    }

    private void dibujarCuadriculaYMarcas() {
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();

        double pasoX = pasoBonito(xMax - xMin);
        for (double x = Math.ceil(xMin / pasoX) * pasoX; x <= xMax + 1e-9; x += pasoX) {
            int p = (int) Math.round(px(x));
            g.setColor(new Color(230, 230, 230));
            g.drawLine(p, ARR, p, ARR + AREA_ALTO);
            g.setColor(Color.BLACK);
            g.drawLine(p, ARR + AREA_ALTO, p, ARR + AREA_ALTO + 5);
            String txt = formatear(x, pasoX);
            g.drawString(txt, p - fm.stringWidth(txt) / 2, ARR + AREA_ALTO + 20);
        }

        double pasoY = pasoBonito(yMax - yMin);
        for (double y = Math.ceil(yMin / pasoY) * pasoY; y <= yMax + 1e-9; y += pasoY) {
            int p = (int) Math.round(py(y));
            g.setColor(new Color(230, 230, 230));
            g.drawLine(IZQ, p, IZQ + AREA_ANCHO, p);
            g.setColor(Color.BLACK);
            g.drawLine(IZQ - 5, p, IZQ, p);
            String txt = formatear(y, pasoY);
            g.drawString(txt, IZQ - 9 - fm.stringWidth(txt), p + 4);
        }
    }

    private void dibujarLeyenda() {
        if (leyenda.isEmpty()) return;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();
        int anchoTexto = 0;
        for (EntradaLeyenda e : leyenda) anchoTexto = Math.max(anchoTexto, fm.stringWidth(e.texto()));
        int alto = leyenda.size() * 22 + 10, ancho = anchoTexto + 55;
        int x = IZQ + AREA_ANCHO - ancho - 10, y = ARR + 10;

        g.setColor(new Color(255, 255, 255, 230));
        g.fillRoundRect(x, y, ancho, alto, 8, 8);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(x, y, ancho, alto, 8, 8);

        for (int i = 0; i < leyenda.size(); i++) {
            EntradaLeyenda e = leyenda.get(i);
            int yy = y + 20 + i * 22;
            g.setColor(e.color());
            if (e.esLinea()) {
                g.setStroke(new BasicStroke(2.5f));
                g.drawLine(x + 10, yy - 5, x + 38, yy - 5);
            } else {
                g.fillRect(x + 10, yy - 12, 28, 12);
            }
            g.setColor(Color.BLACK);
            g.drawString(e.texto(), x + 46, yy);
        }
    }

    /** Elige un paso "redondo" (1, 2 o 5 × 10^k) para unas 6 marcas en el eje. */
    private static double pasoBonito(double rango) {
        double bruto = rango / 6;
        double magnitud = Math.pow(10, Math.floor(Math.log10(bruto)));
        double r = bruto / magnitud;
        double base = r < 1.5 ? 1 : r < 3 ? 2 : r < 7 ? 5 : 10;
        return base * magnitud;
    }

    private static String formatear(double valor, double paso) {
        int decimales = paso >= 1 ? 0 : (int) Math.ceil(-Math.log10(paso));
        return String.format(Locale.US, "%." + decimales + "f", valor);
    }
}

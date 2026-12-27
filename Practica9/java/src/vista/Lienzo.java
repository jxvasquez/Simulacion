package vista;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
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
 * Permite dibujar barras de histograma, curvas (continuas o discontinuas), puntos,
 * textos y una leyenda, y guardar el resultado como imagen PNG.
 */
public class Lienzo {

    private static final int ANCHO = 960, ALTO = 640;
    private static final int IZQ = 80, DER = 30, ARR = 55, ABA = 65;
    private static final int AREA_ANCHO = ANCHO - IZQ - DER;
    private static final int AREA_ALTO = ALTO - ARR - ABA;

    private enum Tipo { BARRA, LINEA, DISCONTINUA, PUNTO }

    private record EntradaLeyenda(Color color, String texto, Tipo tipo) {
    }

    private final BufferedImage imagen;
    private final Graphics2D g;
    private final double xMin, xMax, yMin, yMax;
    private final List<EntradaLeyenda> leyenda = new ArrayList<>();
    private boolean leyendaIzquierda = false;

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

    public void setLeyendaIzquierda(boolean izquierda) {
        this.leyendaIzquierda = izquierda;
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
            int x = (int) Math.round(px(min + i * ancho));
            int w = Math.max(1, (int) Math.round(px(min + (i + 1) * ancho)) - x);
            int y = (int) Math.round(py(densidades[i]));
            int h = (int) Math.round(py(0)) - y;
            g.setColor(relleno);
            g.fillRect(x, y, w, h);
            if (borde != null) {
                g.setColor(borde);
                g.setStroke(new BasicStroke(0.8f));
                g.drawRect(x, y, w, h);
            }
        }
        leyenda.add(new EntradaLeyenda(relleno, etiqueta, Tipo.BARRA));
    }

    public void curva(double[] x, double[] y, Color color, String etiqueta) {
        trazar(x, y, color, new BasicStroke(2.5f));
        leyenda.add(new EntradaLeyenda(color, etiqueta, Tipo.LINEA));
    }

    public void curvaDiscontinua(double[] x, double[] y, Color color, String etiqueta) {
        trazar(x, y, color, discontinuo());
        leyenda.add(new EntradaLeyenda(color, etiqueta, Tipo.DISCONTINUA));
    }

    public void lineaHorizontalDiscontinua(double y, Color color, String etiqueta) {
        curvaDiscontinua(new double[]{xMin, xMax}, new double[]{y, y}, color, etiqueta);
    }

    /** Nube de puntos (dispersión). */
    public void puntos(double[] x, double[] y, Color color, double diametro, String etiqueta) {
        g.setColor(color);
        for (int i = 0; i < x.length; i++) {
            g.fill(new Ellipse2D.Double(px(x[i]) - diametro / 2, py(y[i]) - diametro / 2, diametro, diametro));
        }
        if (etiqueta != null) leyenda.add(new EntradaLeyenda(color, etiqueta, Tipo.PUNTO));
    }

    /** Texto centrado en (x, y), desplazado dy píxeles hacia abajo (negativo = hacia arriba). */
    public void texto(double x, double y, String texto, int dy) {
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, (int) px(x) - fm.stringWidth(texto) / 2, (int) py(y) + dy);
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

    private void trazar(double[] x, double[] y, Color color, Stroke trazo) {
        Path2D.Double camino = new Path2D.Double();
        camino.moveTo(px(x[0]), py(y[0]));
        for (int i = 1; i < x.length; i++) camino.lineTo(px(x[i]), py(y[i]));
        g.setColor(color);
        g.setStroke(trazo);
        g.draw(camino);
    }

    private static Stroke discontinuo() {
        return new BasicStroke(2.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{9f, 6f}, 0f);
    }

    private void dibujarTextos(String titulo, String ejeX, String ejeY) {
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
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
        int x = leyendaIzquierda ? IZQ + 10 : IZQ + AREA_ANCHO - ancho - 10;
        int y = ARR + 10;

        g.setColor(new Color(255, 255, 255, 235));
        g.fillRoundRect(x, y, ancho, alto, 8, 8);
        g.setColor(Color.LIGHT_GRAY);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x, y, ancho, alto, 8, 8);

        for (int i = 0; i < leyenda.size(); i++) {
            EntradaLeyenda e = leyenda.get(i);
            int yy = y + 20 + i * 22;
            Color opaco = new Color(e.color().getRed(), e.color().getGreen(), e.color().getBlue());
            switch (e.tipo()) {
                case LINEA -> {
                    g.setColor(e.color());
                    g.setStroke(new BasicStroke(2.5f));
                    g.drawLine(x + 10, yy - 5, x + 38, yy - 5);
                }
                case DISCONTINUA -> {
                    g.setColor(e.color());
                    g.setStroke(discontinuo());
                    g.drawLine(x + 10, yy - 5, x + 38, yy - 5);
                }
                case PUNTO -> {
                    g.setColor(opaco);
                    g.fillOval(x + 19, yy - 10, 10, 10);
                }
                case BARRA -> {
                    g.setColor(e.color());
                    g.fillRect(x + 10, yy - 12, 28, 12);
                }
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

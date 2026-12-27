package modelo;

/** MODELO - Utilidades estadísticas. */
public final class Estadisticas {

    private Estadisticas() {
    }

    public static double media(double[] datos) {
        double suma = 0;
        for (double d : datos) suma += d;
        return suma / datos.length;
    }

    /** Varianza poblacional (divide para N), igual que numpy.var en Python. */
    public static double varianza(double[] datos) {
        double m = media(datos);
        double suma = 0;
        for (double d : datos) suma += (d - m) * (d - m);
        return suma / datos.length;
    }

    public static double mediana(double[] datos) {
        double[] copia = datos.clone();
        java.util.Arrays.sort(copia);
        int n = copia.length;
        return n % 2 == 1 ? copia[n / 2] : (copia[n / 2 - 1] + copia[n / 2]) / 2;
    }
}

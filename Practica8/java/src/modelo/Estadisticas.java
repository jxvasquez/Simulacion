package modelo;

/**
 * MODELO - Resultado estadístico de una muestra (experimental vs teórico).
 * Es un "record": una clase inmutable que solo transporta datos.
 */
public record Estadisticas(
        double mediaTeorica,
        double mediaExperimental,
        double varianzaTeorica,
        double varianzaExperimental) {

    public double errorMediaPct() {
        return Math.abs(mediaExperimental - mediaTeorica) / mediaTeorica * 100;
    }

    public double errorVarianzaPct() {
        return Math.abs(varianzaExperimental - varianzaTeorica) / varianzaTeorica * 100;
    }

    /** Media aritmética. */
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
}

package modelo;

/**
 * MODELO - Algoritmos 2, 3 y 4.
 * Transformada Inversa para la distribución exponencial: X = -ln(1 - U) / λ
 */
public class TransformadaInversaExponencial {

    private final double lambda;
    private double[] muestra;

    public TransformadaInversaExponencial(double lambda) {
        // Verificar que lambda > 0
        if (lambda <= 0) {
            throw new IllegalArgumentException("El parámetro lambda debe ser mayor que cero");
        }
        this.lambda = lambda;
    }

    /** X = -ln(1 - U) / λ */
    public double[] transformar(double[] u) {
        muestra = new double[u.length];
        for (int i = 0; i < u.length; i++) {
            muestra[i] = -Math.log(1 - u[i]) / lambda;
        }
        return muestra;
    }

    /** f(x) = λ e^(-λx) */
    public double densidadTeorica(double x) {
        return lambda * Math.exp(-lambda * x);
    }

    public double[] densidadTeorica(double[] x) {
        double[] f = new double[x.length];
        for (int i = 0; i < x.length; i++) f[i] = densidadTeorica(x[i]);
        return f;
    }

    public double mediaTeorica() {
        return 1 / lambda;
    }

    public double varianzaTeorica() {
        return 1 / (lambda * lambda);
    }

    public Estadisticas estadisticas() {
        if (muestra == null) {
            throw new IllegalStateException("Primero debe aplicar la transformada inversa");
        }
        return new Estadisticas(
                mediaTeorica(),
                Estadisticas.media(muestra),
                varianzaTeorica(),
                Estadisticas.varianza(muestra));
    }

    public double getLambda() {
        return lambda;
    }
}

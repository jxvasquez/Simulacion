package modelo;

import java.util.Random;

/**
 * MODELO - Método de aceptación-rechazo de Von Neumann.
 *
 * Algoritmo (guía, sección 5):
 *   REPETIR N VECES:
 *     Generar X según la propuesta g(x)
 *     Generar U ~ U(0,1)
 *     R = f(X) / (M · g(X))
 *     SI U <= R: aceptar X     SI NO: rechazar X
 *   Eficiencia E = aceptados / N · 100       Eficiencia teórica ET = 100 / M
 *
 * El modelo no imprime ni dibuja: solo calcula y devuelve datos.
 */
public class MetodoAceptacionRechazo {

    private final DistribucionObjetivo objetivo;
    private final DistribucionPropuesta propuesta;
    private final double M;
    private final Random rng;

    public MetodoAceptacionRechazo(DistribucionObjetivo objetivo, DistribucionPropuesta propuesta,
                                   double M, Random rng) {
        this.objetivo = objetivo;
        this.propuesta = propuesta;
        this.M = M;
        this.rng = rng;
        validarM();
    }

    /** M debe cumplir f(x) <= M·g(x) en todo [0, 1], es decir M >= max f(x)/g(x). */
    private void validarM() {
        if (M <= 0) {
            throw new IllegalArgumentException("La constante M debe ser mayor que cero");
        }
        double cocienteMax = 0;
        for (int i = 0; i <= 10000; i++) {
            double x = 1e-6 + i * (1 - 1e-6) / 10000;
            cocienteMax = Math.max(cocienteMax, objetivo.f().applyAsDouble(x) / propuesta.g().applyAsDouble(x));
        }
        if (M < cocienteMax - 1e-9) {
            throw new IllegalArgumentException(
                    "M = " + M + " es muy pequeña: max f(x)/g(x) = " + cocienteMax);
        }
    }

    public ResultadoAceptacionRechazo ejecutar(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("N debe ser mayor que cero");
        }
        double[] x = new double[n], u = new double[n], altura = new double[n];
        boolean[] aceptado = new boolean[n];

        for (int i = 0; i < n; i++) {
            x[i] = propuesta.generar().applyAsDouble(rng);       // 5.1 candidato X ~ g(x)
            u[i] = rng.nextDouble();                             // 5.2 U ~ U(0,1)
            double fx = objetivo.f().applyAsDouble(x[i]);        // 5.3 f(X)
            double gx = propuesta.g().applyAsDouble(x[i]);       // 5.4 g(X)
            double r = gx > 0 ? fx / (M * gx) : 0;               // 5.5 R = f(X) / (M·g(X))
            aceptado[i] = u[i] <= r;                             // 5.6 criterio de aceptación
            altura[i] = u[i] * M * gx;
        }
        return new ResultadoAceptacionRechazo(n, M, x, u, altura, aceptado);
    }

    public double[] densidadObjetivo(double[] x) {
        double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) r[i] = objetivo.f().applyAsDouble(x[i]);
        return r;
    }

    /** M · g(x): la curva que cubre a f(x). */
    public double[] envolvente(double[] x) {
        double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) r[i] = M * propuesta.g().applyAsDouble(x[i]);
        return r;
    }

    public DistribucionObjetivo getObjetivo() {
        return objetivo;
    }

    public DistribucionPropuesta getPropuesta() {
        return propuesta;
    }

    public double getM() {
        return M;
    }
}

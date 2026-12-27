package modelo;

/**
 * MODELO - Resultado de una ejecución del método de aceptación-rechazo.
 *
 * @param n        candidatos generados (NG)
 * @param M        constante de aceptación
 * @param x        candidatos X
 * @param u        uniformes U usados en el criterio
 * @param altura   U · M · g(X): altura de cada punto bajo la envolvente
 * @param aceptado true si el candidato fue aceptado
 */
public record ResultadoAceptacionRechazo(int n, double M, double[] x, double[] u,
                                         double[] altura, boolean[] aceptado) {

    public int aceptados() {
        int c = 0;
        for (boolean a : aceptado) if (a) c++;
        return c;
    }

    public int rechazados() {
        return n - aceptados();
    }

    /** E = (NA / NG) · 100 */
    public double eficiencia() {
        return 100.0 * aceptados() / n;
    }

    /** ET = (1 / M) · 100 */
    public double eficienciaTeorica() {
        return 100.0 / M;
    }

    /** Valores aceptados: siguen la distribución objetivo f(x). */
    public double[] muestra() {
        return filtrar(x, true);
    }

    /** Devuelve los valores del arreglo cuyos candidatos fueron aceptados (true) o rechazados (false). */
    public double[] filtrar(double[] valores, boolean aceptados) {
        double[] r = new double[aceptados ? aceptados() : rechazados()];
        int j = 0;
        for (int i = 0; i < n; i++) {
            if (aceptado[i] == aceptados) r[j++] = valores[i];
        }
        return r;
    }
}

package modelo;

import java.util.function.DoubleUnaryOperator;

/**
 * MODELO - Distribución objetivo f(x): la que queremos generar.
 *
 * @param nombre   texto para mostrar, ej. "f(x) = 2x"
 * @param f        densidad f(x)
 * @param F        acumulada F(x)
 * @param media    media teórica
 * @param varianza varianza teórica
 */
public record DistribucionObjetivo(String nombre, DoubleUnaryOperator f, DoubleUnaryOperator F,
                                   double media, double varianza) {

    /** f(x) = 2x en [0, 1].  F(x) = x²,  E[X] = 2/3,  Var[X] = 1/18. */
    public static DistribucionObjetivo lineal() {
        return new DistribucionObjetivo("f(x) = 2x", x -> 2 * x, x -> x * x, 2.0 / 3, 1.0 / 18);
    }

    /** f(x) = 3x² en [0, 1].  F(x) = x³,  E[X] = 3/4,  Var[X] = 3/80. */
    public static DistribucionObjetivo cuadratica() {
        return new DistribucionObjetivo("f(x) = 3x²", x -> 3 * x * x, x -> x * x * x, 3.0 / 4, 3.0 / 80);
    }
}

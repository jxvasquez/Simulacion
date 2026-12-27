package modelo;

import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ToDoubleFunction;

/**
 * MODELO - Distribución propuesta g(x): fácil de generar y que "cubre" a f(x).
 *
 * @param nombre  texto para mostrar, ej. "g(x) = 1"
 * @param g       densidad g(x)
 * @param generar genera un candidato que sigue g(x) usando el generador recibido
 */
public record DistribucionPropuesta(String nombre, DoubleUnaryOperator g,
                                    ToDoubleFunction<Random> generar) {

    /** g(x) = 1 en [0, 1]: la propuesta de la guía. */
    public static DistribucionPropuesta uniforme() {
        return new DistribucionPropuesta("g(x) = 1", x -> 1.0, Random::nextDouble);
    }

    /** g(x) = 2x en [0, 1], generada con Transformada Inversa (práctica 8): X = √U. */
    public static DistribucionPropuesta lineal() {
        return new DistribucionPropuesta("g(x) = 2x", x -> 2 * x, rng -> Math.sqrt(rng.nextDouble()));
    }
}

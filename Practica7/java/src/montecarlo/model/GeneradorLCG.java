package montecarlo.model;

/**
 * MODELO - Generador Congruencial Lineal (LCG)
 * X(n+1) = (a * X(n) + c) mod m
 * Mismos parámetros que la versión Python => misma secuencia con la misma semilla.
 */
public class GeneradorLCG {
    private static final long A = 1664525L;
    private static final long C = 1013904223L;
    private static final long M = 1L << 32;   // 2^32

    private final long semilla;
    private long x;

    public GeneradorLCG(long semilla) {
        this.semilla = semilla;
        this.x = Math.floorMod(semilla, M);
    }

    /** Devuelve un número uniforme en [0, 1). */
    public double siguiente() {
        x = (A * x + C) % M;          // A*x < 2^53, no hay desbordamiento en long
        return (double) x / (double) M;
    }

    public void reiniciar() {
        x = Math.floorMod(semilla, M);
    }
}

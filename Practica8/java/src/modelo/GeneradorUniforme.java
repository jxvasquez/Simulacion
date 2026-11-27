package modelo;

import java.util.Random;

/**
 * MODELO - Algoritmo 1: Generar_Uniformes.
 * Genera N números pseudoaleatorios U(0,1) con java.util.Random.
 * El modelo no imprime ni dibuja: solo calcula y devuelve datos.
 */
public class GeneradorUniforme {

    private final int n;
    private final Random rng;
    private double[] muestra;

    /** @param semilla un número para resultados repetibles, o null para usar una semilla aleatoria. */
    public GeneradorUniforme(int n, Long semilla) {
        if (n <= 0) {
            throw new IllegalArgumentException("N debe ser mayor que cero");
        }
        this.n = n;
        this.rng = (semilla == null) ? new Random() : new Random(semilla);
    }

    public double[] generar() {
        muestra = new double[n];
        for (int i = 0; i < n; i++) {
            muestra[i] = rng.nextDouble();   // valor en [0, 1)
        }
        return muestra;
    }

    public Estadisticas estadisticas() {
        if (muestra == null) {
            throw new IllegalStateException("Primero debe generar la muestra uniforme");
        }
        return new Estadisticas(
                0.5,                               // media teórica (a + b) / 2
                Estadisticas.media(muestra),
                1.0 / 12,                          // varianza teórica (b - a)^2 / 12
                Estadisticas.varianza(muestra));
    }

    public int getN() {
        return n;
    }
}

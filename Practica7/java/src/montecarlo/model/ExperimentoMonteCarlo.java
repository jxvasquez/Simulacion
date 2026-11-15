package montecarlo.model;

/**
 * MODELO - Experimento Monte Carlo para estimar PI.
 * Puntos (x, y) uniformes en [0,1) x [0,1); dentro si x^2 + y^2 <= 1.
 * PI ~ 4 * (Nc / N)
 */
public class ExperimentoMonteCarlo {
    private final long semilla;

    public ExperimentoMonteCarlo(long semilla) {
        this.semilla = semilla;
    }

    public ResultadoExperimento estimarPi(int n) {
        GeneradorLCG gen = new GeneradorLCG(semilla);   // misma semilla en cada corrida
        int dentro = 0;

        long inicio = System.nanoTime();
        for (int i = 0; i < n; i++) {
            double x = gen.siguiente();
            double y = gen.siguiente();
            if (x * x + y * y <= 1.0) {
                dentro++;
            }
        }
        double tiempo = (System.nanoTime() - inicio) / 1e9;

        double piEst = 4.0 * dentro / n;
        return new ResultadoExperimento(n, dentro, piEst, Math.abs(piEst - Math.PI), tiempo);
    }
}

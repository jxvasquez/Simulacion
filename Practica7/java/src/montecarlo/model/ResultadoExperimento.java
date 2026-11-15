package montecarlo.model;

/** MODELO - Datos de una corrida del experimento. */
public class ResultadoExperimento {
    private final int n;
    private final int dentro;
    private final double piEstimado;
    private final double errorAbsoluto;
    private final double tiempoSeg;

    public ResultadoExperimento(int n, int dentro, double piEstimado,
                                double errorAbsoluto, double tiempoSeg) {
        this.n = n;
        this.dentro = dentro;
        this.piEstimado = piEstimado;
        this.errorAbsoluto = errorAbsoluto;
        this.tiempoSeg = tiempoSeg;
    }

    public int getN() { return n; }
    public int getDentro() { return dentro; }
    public double getPiEstimado() { return piEstimado; }
    public double getErrorAbsoluto() { return errorAbsoluto; }
    public double getTiempoSeg() { return tiempoSeg; }
}

package montecarlo;

import montecarlo.controller.ControladorMonteCarlo;
import montecarlo.view.VistaConsola;

/**
 * Punto de entrada - Practica 07: Estimacion de PI por Monte Carlo (MVC)
 * Uso: java -cp out montecarlo.Main [semilla]
 */
public class Main {
    public static void main(String[] args) {
        long semilla = args.length > 0 ? Long.parseLong(args[0]) : 12345L;
        int[] tamanios = {1_000, 10_000, 100_000, 1_000_000};

        ControladorMonteCarlo controlador =
                new ControladorMonteCarlo(new VistaConsola(), semilla, tamanios);
        controlador.ejecutar();
    }
}

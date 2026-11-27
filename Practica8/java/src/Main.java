import controlador.ControladorSimulacion;

import java.nio.file.Path;

/**
 * Práctica 08 - Simulación (versión Java)
 * Generación de variables aleatorias mediante el método de Transformada Inversa
 * Patrón de diseño: MVC (Modelo - Vista - Controlador)
 *
 * Compilar y ejecutar desde la carpeta java/:
 *   javac -encoding UTF-8 -d out -sourcepath src src/Main.java
 *   java -cp out Main
 */
public class Main {

    public static void main(String[] args) throws Exception {
        ControladorSimulacion controlador = new ControladorSimulacion(
                10000,                          // tamaño de la muestra
                0.5,                            // λ para los algoritmos 2, 3 y 4
                new double[]{0.5, 1.0, 2.0},    // λ para el algoritmo 5
                null,                           // semilla: pon un número (ej. 42L) para resultados repetibles
                true,                           // false = solo guarda las imágenes sin abrir ventana
                Path.of("resultados"));         // carpeta de salida (relativa a java/)
        controlador.ejecutar();
    }
}

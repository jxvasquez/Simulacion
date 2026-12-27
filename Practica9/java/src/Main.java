import controlador.ControladorSimulacion;

import java.nio.file.Path;

/**
 * Práctica 09 - Simulación (versión Java)
 * Generación de variables aleatorias mediante el método de aceptación-rechazo de Von Neumann
 * Patrón de diseño: MVC (Modelo - Vista - Controlador)
 *
 * Compilar y ejecutar desde la carpeta java/:
 *   javac -encoding UTF-8 -d out -sourcepath src src/Main.java
 *   java -cp out Main
 */
public class Main {

    public static void main(String[] args) throws Exception {
        ControladorSimulacion controlador = new ControladorSimulacion(
                new int[]{1000, 5000, 10000},   // candidatos de la Parte A (guía)
                10000,                          // candidatos de las Partes B y C
                null,                           // semilla: pon un número (ej. 42L) para resultados repetibles
                true,                           // false = solo guarda las imágenes sin abrir ventana
                Path.of("resultados"));         // carpeta de salida (relativa a java/)
        controlador.ejecutar();
    }
}

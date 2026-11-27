"""
Práctica 08 - Simulación (versión Python)
Generación de variables aleatorias mediante el método de Transformada Inversa
Patrón de diseño: MVC (Modelo - Vista - Controlador)

Ejecutar desde la carpeta python/:  python main.py
"""
from pathlib import Path

from controlador.controlador_simulacion import ControladorSimulacion

# Los resultados siempre se guardan en python/resultados, sin importar desde dónde se ejecute
CARPETA_RESULTADOS = Path(__file__).resolve().parent / "resultados"


def main():
    controlador = ControladorSimulacion(
        n=10000,                 # tamaño de la muestra
        lam=0.5,                 # λ para los algoritmos 2, 3 y 4
        tasas=(0.5, 1.0, 2.0),   # λ para el algoritmo 5
        semilla=None,            # pon un entero (ej. 42) para resultados repetibles
        mostrar_graficas=True,   # False = solo guarda las imágenes sin abrir ventanas
        carpeta_salida=str(CARPETA_RESULTADOS),
    )
    controlador.ejecutar()


if __name__ == "__main__":
    main()

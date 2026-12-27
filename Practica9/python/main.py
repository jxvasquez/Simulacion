"""
Práctica 09 - Simulación (versión Python)
Generación de variables aleatorias mediante el método de aceptación-rechazo de Von Neumann
Patrón de diseño: MVC (Modelo - Vista - Controlador)

Ejecutar desde la carpeta python/:  python main.py
"""
from pathlib import Path

from controlador.controlador_simulacion import ControladorSimulacion

# Los resultados siempre se guardan en python/resultados, sin importar desde dónde se ejecute
CARPETA_RESULTADOS = Path(__file__).resolve().parent / "resultados"


def main():
    controlador = ControladorSimulacion(
        valores_n=(1000, 5000, 10000),  # candidatos de la Parte A (guía)
        n_complementaria=10000,         # candidatos de las Partes B y C
        semilla=None,                   # pon un entero (ej. 42) para resultados repetibles
        mostrar_graficas=True,          # False = solo guarda las imágenes sin abrir ventanas
        carpeta_salida=str(CARPETA_RESULTADOS),
    )
    controlador.ejecutar()


if __name__ == "__main__":
    main()

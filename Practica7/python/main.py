"""
Punto de entrada - Práctica 07: Estimación de π por Monte Carlo (MVC)

Uso:
    python main.py                 -> ejecuta el experimento en Python
    python main.py --comparar      -> además compara con ../java/resultados_java.csv
    python main.py --semilla 999   -> cambia la semilla (usa la misma en Java)
"""
import argparse

from controller.controlador import ControladorMonteCarlo
from view.vista_consola import VistaConsola
from view.graficos import VistaGraficos


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--semilla", type=int, default=12345)
    parser.add_argument("--comparar", action="store_true")
    parser.add_argument("--csv-java", default="../java/resultados_java.csv")
    args = parser.parse_args()

    controlador = ControladorMonteCarlo(VistaConsola(), VistaGraficos(), semilla=args.semilla)
    controlador.ejecutar()
    if args.comparar:
        controlador.comparar_con_java(args.csv_java)


if __name__ == "__main__":
    main()

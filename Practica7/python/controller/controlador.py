"""
CONTROLADOR - Coordina el Modelo y la Vista
"""
import csv
import os

import pandas as pd

from model.montecarlo import ExperimentoMonteCarlo


class ControladorMonteCarlo:

    def __init__(self, vista, vista_graficos, semilla=12345,
                 tamanios=(1_000, 10_000, 100_000, 1_000_000)):
        self.modelo = ExperimentoMonteCarlo(semilla)
        self.vista = vista
        self.graficos = vista_graficos
        self.semilla = semilla
        self.tamanios = tamanios
        self.resultados = []

    def ejecutar(self):
        self.vista.mostrar_encabezado(self.semilla)
        puntos_grafico = []
        for n in self.tamanios:
            # se guardan los primeros 5000 puntos solo para la gráfica
            r, puntos = self.modelo.estimar_pi(n, guardar_puntos=5000 if n == 10_000 else 0)
            if puntos:
                puntos_grafico = puntos
            self.resultados.append(r)
            self.vista.mostrar_resultado(r)

        self.guardar_csv("resultados_python.csv")
        self.graficos.graficar_error(self.resultados)
        if puntos_grafico:
            self.graficos.graficar_puntos(puntos_grafico)
        self.vista.mostrar_mensaje("\nArchivos generados: resultados_python.csv, "
                                   "error_vs_n.png, puntos_montecarlo.png")

    def guardar_csv(self, archivo):
        with open(archivo, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["N", "Dentro", "PiEstimado", "ErrorAbsoluto", "TiempoSeg"])
            for r in self.resultados:
                w.writerow([r.n, r.dentro, f"{r.pi_estimado:.10f}",
                            f"{r.error_absoluto:.10f}", f"{r.tiempo_seg:.6f}"])

    def comparar_con_java(self, archivo_java):
        """Une los resultados de Python con el CSV generado por Java."""
        if not os.path.exists(archivo_java):
            self.vista.mostrar_mensaje(f"\n[!] No se encontró '{archivo_java}'. "
                                       "Ejecuta primero el programa en Java.")
            return None
        py = pd.read_csv("resultados_python.csv")
        jv = pd.read_csv(archivo_java)
        df = pd.DataFrame({
            "N": py["N"],
            "π estimado Python": py["PiEstimado"],
            "π estimado Java": jv["PiEstimado"],
            "Error Python": py["ErrorAbsoluto"],
            "Error Java": jv["ErrorAbsoluto"],
            "Tiempo Python (s)": py["TiempoSeg"],
            "Tiempo Java (s)": jv["TiempoSeg"],
        })
        df["Mismo resultado"] = (py["Dentro"] == jv["Dentro"]).map({True: "Sí", False: "No"})
        df["Java más rápido (x)"] = (df["Tiempo Python (s)"] / df["Tiempo Java (s)"]).round(1)
        self.vista.mostrar_tabla_comparativa(df)
        df.to_csv("comparacion_python_java.csv", index=False)
        self.graficos.graficar_tiempos(df)
        self.vista.mostrar_mensaje("Archivos generados: comparacion_python_java.csv, "
                                   "tiempos_python_java.png")
        return df

"""
VISTA - Gráficos con Matplotlib
"""
import math
import matplotlib
matplotlib.use("Agg")   # guarda en archivo; quítalo si quieres ver ventanas
import matplotlib.pyplot as plt
import numpy as np


class VistaGraficos:

    def graficar_puntos(self, puntos, archivo="puntos_montecarlo.png"):
        arr = np.array([(x, y) for x, y, _ in puntos])
        dentro = np.array([d for _, _, d in puntos])

        fig, ax = plt.subplots(figsize=(6, 6))
        ax.scatter(arr[dentro, 0], arr[dentro, 1], s=2, c="tab:blue", label="Dentro")
        ax.scatter(arr[~dentro, 0], arr[~dentro, 1], s=2, c="tab:red", label="Fuera")
        t = np.linspace(0, math.pi / 2, 200)
        ax.plot(np.cos(t), np.sin(t), "k-", lw=1.5)
        ax.set_aspect("equal")
        ax.set_xlim(0, 1); ax.set_ylim(0, 1)
        ax.set_title(f"Monte Carlo: {len(puntos):,} puntos")
        ax.legend(loc="upper right")
        fig.tight_layout()
        fig.savefig(archivo, dpi=120)
        plt.close(fig)

    def graficar_error(self, resultados, archivo="error_vs_n.png"):
        ns = [r.n for r in resultados]
        errores = [r.error_absoluto for r in resultados]
        fig, ax = plt.subplots(figsize=(7, 4.5))
        ax.loglog(ns, errores, "o-", label="Error absoluto observado")
        ref = [errores[0] * (ns[0] / n) ** 0.5 for n in ns]
        ax.loglog(ns, ref, "--", color="gray", label="Referencia 1/√N")
        ax.set_xlabel("N (número de puntos)")
        ax.set_ylabel("Error absoluto |π̂ − π|")
        ax.set_title("Error vs tamaño de muestra")
        ax.grid(True, which="both", alpha=0.3)
        ax.legend()
        fig.tight_layout()
        fig.savefig(archivo, dpi=120)
        plt.close(fig)

    def graficar_tiempos(self, df, archivo="tiempos_python_java.png"):
        x = np.arange(len(df))
        w = 0.38
        fig, ax = plt.subplots(figsize=(7, 4.5))
        ax.bar(x - w / 2, df["Tiempo Python (s)"], w, label="Python")
        ax.bar(x + w / 2, df["Tiempo Java (s)"], w, label="Java")
        ax.set_xticks(x)
        ax.set_xticklabels([f"{n:,}" for n in df["N"]])
        ax.set_yscale("log")
        ax.set_xlabel("N")
        ax.set_ylabel("Tiempo (s, escala log)")
        ax.set_title("Tiempo de ejecución: Python vs Java")
        ax.legend()
        fig.tight_layout()
        fig.savefig(archivo, dpi=120)
        plt.close(fig)

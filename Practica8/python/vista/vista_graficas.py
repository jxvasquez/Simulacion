"""
VISTA (gráficas)
----------------
Se encarga únicamente de dibujar con Matplotlib.
Recibe muestras y curvas ya calculadas por el modelo (vía controlador).
"""
import os
import matplotlib.pyplot as plt


class VistaGraficas:

    def __init__(self, carpeta_salida="resultados", mostrar=True):
        self.carpeta = carpeta_salida
        self.mostrar = mostrar
        os.makedirs(self.carpeta, exist_ok=True)

    def _finalizar(self, nombre_archivo):
        ruta = os.path.join(self.carpeta, nombre_archivo)
        plt.tight_layout()
        plt.savefig(ruta, dpi=120)
        if self.mostrar:
            plt.show()
        plt.close()
        return ruta

    def histograma_uniforme(self, u):
        plt.figure(figsize=(8, 5))
        plt.hist(u, bins=30, density=True, color="steelblue",
                 edgecolor="black", alpha=0.7, label="Muestra U(0,1)")
        plt.axhline(1, color="red", linewidth=2, label="Densidad teórica f(u) = 1")
        plt.title("Histograma de números uniformes U(0,1)")
        plt.xlabel("u")
        plt.ylabel("Densidad")
        plt.legend()
        return self._finalizar("1_histograma_uniforme.png")

    def histograma_vs_teorica(self, x, x_teo, f_teo, lam):
        plt.figure(figsize=(8, 5))
        plt.hist(x, bins=50, density=True, color="lightgreen",
                 edgecolor="black", alpha=0.7, label="Histograma empírico")
        plt.plot(x_teo, f_teo, color="red", linewidth=2,
                 label=f"Densidad teórica f(x) = {lam}·e^(-{lam}x)")
        plt.title(f"Distribución exponencial por Transformada Inversa (λ = {lam})")
        plt.xlabel("x")
        plt.ylabel("Densidad")
        plt.legend()
        return self._finalizar(f"3_exponencial_vs_teorica_lambda_{lam}.png")

    def comparar_lambdas(self, datos):
        """datos: lista de tuplas (lam, muestra, x_teo, f_teo)"""
        colores = ["tab:blue", "tab:orange", "tab:green", "tab:purple"]
        plt.figure(figsize=(9, 5.5))
        for i, (lam, muestra, x_teo, f_teo) in enumerate(datos):
            c = colores[i % len(colores)]
            plt.hist(muestra, bins=60, range=(0, x_teo.max()), density=True,
                     histtype="stepfilled", alpha=0.3, color=c,
                     label=f"Muestra λ = {lam}")
            plt.plot(x_teo, f_teo, color=c, linewidth=2,
                     label=f"Teórica λ = {lam}")
        plt.title("Comparación de la distribución exponencial para distintos λ")
        plt.xlabel("x")
        plt.ylabel("Densidad")
        plt.legend()
        return self._finalizar("5_comparacion_lambdas.png")

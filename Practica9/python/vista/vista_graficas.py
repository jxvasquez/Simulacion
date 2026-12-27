"""
VISTA (gráficas)
----------------
Se encarga únicamente de dibujar con Matplotlib.
Recibe muestras y curvas ya calculadas por el modelo (vía controlador).
Todas las figuras se guardan como PNG y se muestran juntas al final.
"""
import os
import matplotlib.pyplot as plt


class VistaGraficas:

    def __init__(self, carpeta_salida="resultados", mostrar=True):
        self.carpeta = carpeta_salida
        self.mostrar = mostrar
        os.makedirs(self.carpeta, exist_ok=True)

    def _guardar(self, fig, nombre_archivo):
        ruta = os.path.join(self.carpeta, nombre_archivo)
        fig.tight_layout()
        fig.savefig(ruta, dpi=120)
        if not self.mostrar:
            plt.close(fig)      # si se van a mostrar, se dejan abiertas hasta mostrar_todas()
        return ruta

    def puntos(self, x_acept, y_acept, x_rech, y_rech, x_teo, f_teo, envolvente,
               etiqueta_f, etiqueta_env, titulo, nombre_archivo):
        """Candidatos aceptados (bajo f) y rechazados (entre f y M·g)."""
        fig, ax = plt.subplots(figsize=(8, 5.5))
        ax.scatter(x_rech, y_rech, s=4, color="tab:red", alpha=0.45,
                   label=f"Rechazados ({len(x_rech)})")
        ax.scatter(x_acept, y_acept, s=4, color="tab:green", alpha=0.45,
                   label=f"Aceptados ({len(x_acept)})")
        ax.plot(x_teo, f_teo, color="black", linewidth=2.2, label=etiqueta_f)
        ax.plot(x_teo, envolvente, color="tab:blue", linewidth=2, linestyle="--",
                label=etiqueta_env)
        ax.set_title(titulo)
        ax.set_xlabel("x")
        ax.set_ylabel("U · M · g(X)")
        ax.set_xlim(0, 1)
        ax.set_ylim(0, max(envolvente) * 1.08)
        ax.legend(loc="upper left", markerscale=3)
        return self._guardar(fig, nombre_archivo)

    def histograma(self, muestra, x_teo, f_teo, etiqueta_f, titulo, nombre_archivo):
        fig, ax = plt.subplots(figsize=(8, 5.5))
        ax.hist(muestra, bins=25, range=(0, 1), density=True, color="mediumseagreen",
                edgecolor="black", alpha=0.75, label=f"Valores aceptados (n = {len(muestra)})")
        ax.plot(x_teo, f_teo, color="red", linewidth=2.2, label=f"Densidad teórica {etiqueta_f}")
        ax.set_title(titulo)
        ax.set_xlabel("x")
        ax.set_ylabel("Densidad")
        ax.set_xlim(0, 1)
        ax.legend(loc="upper left")
        return self._guardar(fig, nombre_archivo)

    def eficiencia_vs_n(self, ns, eficiencias, teorica, nombre_archivo):
        fig, ax = plt.subplots(figsize=(8, 5))
        ax.axhline(teorica, color="red", linestyle="--", linewidth=2,
                   label=f"Eficiencia teórica = {teorica:.2f} %")
        ax.plot(ns, eficiencias, "o-", color="tab:blue", linewidth=2, markersize=8,
                label="Eficiencia experimental")
        for n, e in zip(ns, eficiencias):
            arriba = e >= teorica   # la etiqueta se aleja de la línea teórica
            ax.annotate(f"{e:.2f} %", (n, e), textcoords="offset points",
                        xytext=(0, 12 if arriba else -20), ha="center")
        ax.set_title("Eficiencia experimental vs teórica según N")
        ax.set_xlabel("Número de candidatos N")
        ax.set_ylabel("Eficiencia (%)")
        ax.set_xlim(0, max(ns) * 1.1)
        margen = max(6, max(abs(e - teorica) for e in eficiencias) + 2)
        ax.set_ylim(teorica - margen, teorica + margen)
        ax.legend()
        return self._guardar(fig, nombre_archivo)

    def mostrar_todas(self):
        if self.mostrar:
            plt.show()      # abre todas las ventanas a la vez
            plt.close("all")

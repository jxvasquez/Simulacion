"""
CONTROLADOR
-----------
Coordina el flujo de la práctica: pide los cálculos al MODELO
y entrega los resultados a la VISTA para que se muestren.
También mide tiempos y exporta los CSV que usa la comparación con Java.
"""
import os
import time
import numpy as np

from modelo.generador import GeneradorUniforme, TransformadaInversaExponencial
from modelo import exportador
from vista.vista_consola import VistaConsola
from vista.vista_graficas import VistaGraficas

LENGUAJE = "Python"
REPETICIONES = 30   # el tiempo reportado es la mediana de estas repeticiones


class ControladorSimulacion:

    def __init__(self, n=10000, lam=0.5, tasas=(0.5, 1.0, 2.0),
                 semilla=None, mostrar_graficas=True, carpeta_salida="resultados"):
        self.n = n
        self.lam = lam
        self.tasas = tasas
        self.generador = GeneradorUniforme(n, semilla)
        self.consola = VistaConsola()
        self.graficas = VistaGraficas(carpeta_salida, mostrar=mostrar_graficas)
        self.carpeta = carpeta_salida
        self.u = None
        self.filas_resumen = []   # filas para resumen.csv
        self.muestras = {}        # columnas para muestras.csv

    # ---------- Algoritmo 1 ----------
    def generar_uniformes(self):
        self.u, tiempo_ms = self._medir(self.generador.generar)

        est = self.generador.estadisticas()
        self.consola.mostrar_uniformes(est, self.n)
        self.consola.mensaje(f"Tiempo de generación        : {tiempo_ms:.4f} ms "
                             f"(mediana de {REPETICIONES} repeticiones)")
        ruta = self.graficas.histograma_uniforme(self.u)
        self.consola.mensaje(f"Histograma guardado en: {ruta}")

        self._agregar_fila("Uniforme", None, est, tiempo_ms)
        self.muestras["uniforme"] = self.u

    # ---------- Algoritmos 2, 3 y 4 ----------
    def ejecutar_transformada(self):
        exp = TransformadaInversaExponencial(self.lam)
        x = exp.transformar(self.u)
        self.consola.mostrar_transformada(self.lam, x)

        # Algoritmo 3: histograma + curva teórica
        x_teo = np.linspace(0, np.max(x), 500)
        f_teo = exp.densidad_teorica(x_teo)
        ruta = self.graficas.histograma_vs_teorica(x, x_teo, f_teo, self.lam)
        self.consola.titulo("3. HISTOGRAMA Y COMPARACIÓN TEÓRICA")
        self.consola.mensaje(f"Gráfica guardada en: {ruta}")

        # Algoritmo 4: estadísticas
        self.consola.mostrar_estadisticas(exp.estadisticas())

    # ---------- Algoritmo 5 ----------
    def comparar_lambdas(self):
        self.consola.titulo("5. EXPERIMENTACIÓN CON DIFERENTES VALORES DE λ")
        datos_grafica, lista_est = [], []
        x_max = 6 / min(self.tasas)  # rango común para comparar visualmente
        x_teo = np.linspace(0, x_max, 500)

        for lam in self.tasas:
            exp = TransformadaInversaExponencial(lam)

            # nueva muestra U(0,1) para cada λ; se mide generar U + transformar
            muestra, tiempo_ms = self._medir(
                lambda: exp.transformar(self.generador.generar()))

            est = exp.estadisticas()
            datos_grafica.append((lam, muestra, x_teo, exp.densidad_teorica(x_teo)))
            lista_est.append(est)
            self._agregar_fila("Exponencial", lam, est, tiempo_ms)
            self.muestras[f"exp_lambda_{lam}"] = muestra

        ruta = self.graficas.comparar_lambdas(datos_grafica)
        self.consola.mensaje(f"Gráfica comparativa guardada en: {ruta}")
        self.consola.mostrar_tabla_comparativa(lista_est)

    # ---------- Medición de tiempo ----------
    @staticmethod
    def _medir(funcion):
        """Ejecuta la función REPETICIONES veces y devuelve (último resultado, mediana en ms)."""
        tiempos, resultado = [], None
        for _ in range(REPETICIONES):
            inicio = time.perf_counter()
            resultado = funcion()
            tiempos.append((time.perf_counter() - inicio) * 1000)
        return resultado, float(np.median(tiempos))

    # ---------- Exportación ----------
    def _agregar_fila(self, distribucion, lam, est, tiempo_ms):
        self.filas_resumen.append({
            "lenguaje": LENGUAJE,
            "distribucion": distribucion,
            "lambda": lam,
            "n": self.n,
            "media_teorica": est["media_teorica"],
            "media_experimental": est["media_experimental"],
            "varianza_teorica": est["varianza_teorica"],
            "varianza_experimental": est["varianza_experimental"],
            "error_media_pct": est["error_media_%"],
            "error_varianza_pct": est["error_varianza_%"],
            "tiempo_ms": tiempo_ms,
        })

    def exportar(self):
        ruta_resumen = os.path.join(self.carpeta, "resumen.csv")
        ruta_muestras = os.path.join(self.carpeta, "muestras.csv")
        exportador.guardar_resumen(self.filas_resumen, ruta_resumen)
        exportador.guardar_muestras(self.muestras, ruta_muestras)
        self.consola.mensaje(f"\nResumen guardado en : {ruta_resumen}")
        self.consola.mensaje(f"Muestras guardadas en: {ruta_muestras}")

    # ---------- Flujo completo ----------
    def ejecutar(self):
        self.generar_uniformes()
        self.ejecutar_transformada()
        self.comparar_lambdas()
        self.exportar()

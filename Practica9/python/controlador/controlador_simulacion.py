"""
CONTROLADOR
-----------
Coordina el flujo de la práctica: pide los cálculos al MODELO
y entrega los resultados a la VISTA. También mide tiempos y exporta
los CSV que usa la comparación con Java.

  Parte A: f(x) = 2x,  g(x) = 1,  M = 2    con N = 1000, 5000, 10000   (guía)
  Parte B: f(x) = 3x², g(x) = 1,  M = 3    con N = 10000               (actividad complementaria)
  Parte C: f(x) = 3x², g(x) = 2x, M = 1.5  con N = 10000               (influencia de la propuesta)
"""
import os
import time

import numpy as np

from modelo import distribuciones as dist
from modelo import exportador
from modelo.aceptacion_rechazo import MetodoAceptacionRechazo
from vista.vista_consola import VistaConsola
from vista.vista_graficas import VistaGraficas

LENGUAJE = "Python"
REPETICIONES = 30   # el tiempo reportado es la mediana de estas repeticiones


class ControladorSimulacion:

    def __init__(self, valores_n=(1000, 5000, 10000), n_complementaria=10000,
                 semilla=None, mostrar_graficas=True, carpeta_salida="resultados"):
        self.valores_n = valores_n
        self.n_complementaria = n_complementaria
        self.rng = np.random.default_rng(semilla)
        self.consola = VistaConsola()
        self.graficas = VistaGraficas(carpeta_salida, mostrar=mostrar_graficas)
        self.carpeta = carpeta_salida
        self.x_teo = np.linspace(0, 1, 400)
        self.filas_resumen = []
        self.aceptados = {}

    # ---------- Parte A: guía (f = 2x, g = 1, M = 2) ----------
    def parte_a(self):
        self.consola.titulo("PARTE A. f(x) = 2x  CON PROPUESTA UNIFORME (M = 2)")
        metodo = MetodoAceptacionRechazo(dist.objetivo_lineal(), dist.propuesta_uniforme(), 2, self.rng)
        self.consola.mostrar_configuracion(self._config(metodo))

        filas = [self._simular("A", metodo, n) for n in self.valores_n]
        self.consola.mostrar_tabla_guia(filas)

        ruta = self.graficas.eficiencia_vs_n([f["n"] for f in filas],
                                             [f["eficiencia_pct"] for f in filas],
                                             100 / metodo.M, "A_eficiencia_vs_N.png")
        self.consola.mensaje(f"\nGráfica guardada en: {ruta}")

    # ---------- Parte B: actividad complementaria (f = 3x², g = 1, M = 3) ----------
    def parte_b(self):
        self.consola.titulo("PARTE B. ACTIVIDAD COMPLEMENTARIA: f(x) = 3x² (M = 3)")
        metodo = MetodoAceptacionRechazo(dist.objetivo_cuadratico(), dist.propuesta_uniforme(), 3, self.rng)
        self.consola.mostrar_configuracion(self._config(metodo))
        return self._simular("B", metodo, self.n_complementaria)

    # ---------- Parte C: propuesta mejorada (f = 3x², g = 2x, M = 1.5) ----------
    def parte_c(self):
        self.consola.titulo("PARTE C. f(x) = 3x² CON PROPUESTA g(x) = 2x (M = 1.5)")
        self.consola.mensaje("Los candidatos se generan con Transformada Inversa: X = √U")
        metodo = MetodoAceptacionRechazo(dist.objetivo_cuadratico(), dist.propuesta_lineal(), 1.5, self.rng)
        self.consola.mostrar_configuracion(self._config(metodo))
        return self._simular("C", metodo, self.n_complementaria)

    # ---------- Una simulación completa ----------
    def _simular(self, caso, metodo, n):
        resultado, tiempo_ms = self._medir(lambda: metodo.ejecutar(n))
        obj, prop = metodo.objetivo, metodo.propuesta

        fila = {
            "lenguaje": LENGUAJE,
            "id": f"{caso}_N{n}",
            "caso": caso,
            "objetivo": obj.nombre,
            "propuesta": prop.nombre,
            "M": metodo.M,
            "n": n,
            "aceptados": resultado.aceptados,
            "rechazados": resultado.rechazados,
            "eficiencia_pct": resultado.eficiencia,
            "eficiencia_teorica_pct": resultado.eficiencia_teorica,
            "media_teorica": obj.media,
            "media_experimental": float(np.mean(resultado.muestra)),
            "varianza_teorica": obj.varianza,
            "varianza_experimental": float(np.var(resultado.muestra)),
            "tiempo_ms": tiempo_ms,
        }
        self.consola.mostrar_simulacion({**fila, "repeticiones": REPETICIONES})

        # Gráficas: curva con puntos aceptados/rechazados e histograma
        f_teo = metodo.densidad_objetivo(self.x_teo)
        env = metodo.envolvente(self.x_teo)
        expr_g = prop.nombre.split("= ")[1]
        etiqueta_env = f"M·g(x) = {metodo.M:g}" + ("" if expr_g == "1" else f"·{expr_g}")
        sufijo = f"_N{n}" if caso == "A" else ""
        a, r = resultado.aceptado, ~resultado.aceptado
        ruta1 = self.graficas.puntos(
            resultado.x[a], resultado.altura[a], resultado.x[r], resultado.altura[r],
            self.x_teo, f_teo, env, obj.nombre, etiqueta_env,
            f"Aceptación-rechazo: {obj.nombre}, {prop.nombre}, M = {metodo.M:g} (N = {n})",
            f"{caso}_puntos{sufijo}.png")
        ruta2 = self.graficas.histograma(
            resultado.muestra, self.x_teo, f_teo, obj.nombre,
            f"Histograma de aceptados vs {obj.nombre} (N = {n})",
            f"{caso}_histograma{sufijo}.png")
        self.consola.mensaje(f"Gráficas guardadas en: {ruta1}\n                       {ruta2}")

        self.filas_resumen.append(fila)
        self.aceptados[fila["id"]] = resultado.muestra
        return fila

    @staticmethod
    def _config(metodo):
        return {"objetivo": metodo.objetivo.nombre, "propuesta": metodo.propuesta.nombre, "M": metodo.M}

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
    def exportar(self):
        ruta_resumen = os.path.join(self.carpeta, "resumen.csv")
        ruta_aceptados = os.path.join(self.carpeta, "aceptados.csv")
        exportador.guardar_resumen(self.filas_resumen, ruta_resumen)
        exportador.guardar_aceptados(self.aceptados, ruta_aceptados)
        self.consola.mensaje(f"\nResumen guardado en  : {ruta_resumen}")
        self.consola.mensaje(f"Aceptados guardados en: {ruta_aceptados}")

    # ---------- Flujo completo ----------
    def ejecutar(self):
        self.parte_a()
        fila_b = self.parte_b()
        fila_c = self.parte_c()
        fila_a = next(f for f in self.filas_resumen
                      if f["caso"] == "A" and f["n"] == max(self.valores_n))
        self.consola.mostrar_tabla_propuestas([fila_a, fila_b, fila_c])
        self.exportar()
        self.graficas.mostrar_todas()

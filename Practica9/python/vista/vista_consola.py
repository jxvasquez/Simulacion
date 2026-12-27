"""
VISTA (consola)
---------------
Se encarga únicamente de mostrar resultados en texto.
Recibe diccionarios ya calculados desde el controlador.
"""
import pandas as pd


class VistaConsola:

    @staticmethod
    def titulo(texto):
        print("\n" + "=" * 78)
        print(texto.center(78))
        print("=" * 78)

    @staticmethod
    def mensaje(texto):
        print(texto)

    def mostrar_configuracion(self, d):
        print(f"Distribución objetivo  : {d['objetivo']}   (0 ≤ x ≤ 1)")
        print(f"Distribución propuesta : {d['propuesta']}")
        print(f"Constante M            : {d['M']:g}")
        print(f"Criterio de aceptación : U ≤ f(X) / (M·g(X))")
        print(f"Eficiencia teórica     : 100 / M = {100 / d['M']:.2f} %")

    def mostrar_simulacion(self, d):
        print(f"\n--- N = {d['n']} candidatos ---")
        print(f"Aceptados   : {d['aceptados']}")
        print(f"Rechazados  : {d['rechazados']}")
        print(f"Eficiencia  : {d['eficiencia_pct']:.2f} %   "
              f"(teórica = {d['eficiencia_teorica_pct']:.2f} %)")
        print(f"Media       : {d['media_experimental']:.6f}   "
              f"(teórica = {d['media_teorica']:.6f})")
        print(f"Varianza    : {d['varianza_experimental']:.6f}   "
              f"(teórica = {d['varianza_teorica']:.6f})")
        print(f"Tiempo      : {d['tiempo_ms']:.4f} ms (mediana de {d['repeticiones']} repeticiones)")

    def mostrar_tabla_guia(self, filas):
        """Tabla de 'Resultados esperados' de la guía."""
        self.titulo("TABLA DE RESULTADOS (Resultados esperados de la guía)")
        df = pd.DataFrame([{
            "Número de candidatos": f["n"],
            "Aceptados": f["aceptados"],
            "Rechazados": f["rechazados"],
            "Eficiencia (%)": f["eficiencia_pct"],
            "Eficiencia teórica (%)": f["eficiencia_teorica_pct"],
            "Diferencia (puntos %)": abs(f["eficiencia_pct"] - f["eficiencia_teorica_pct"]),
        } for f in filas])
        print(df.to_string(index=False, float_format=lambda v: f"{v:.2f}"))

    def mostrar_tabla_propuestas(self, filas):
        self.titulo("INFLUENCIA DE LA DISTRIBUCIÓN PROPUESTA (N = 10 000)")
        df = pd.DataFrame([{
            "Caso": f["caso"],
            "Objetivo": f["objetivo"],
            "Propuesta": f["propuesta"],
            "M": f["M"],
            "Aceptados": f["aceptados"],
            "Eficiencia (%)": f["eficiencia_pct"],
            "Eficiencia teórica (%)": f["eficiencia_teorica_pct"],
        } for f in filas])
        print(df.to_string(index=False, float_format=lambda v: f"{v:.2f}"))
        print("\nA menor M (propuesta más parecida a la objetivo), mayor eficiencia.")

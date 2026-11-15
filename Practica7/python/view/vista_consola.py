"""
VISTA - Presentación de resultados en consola
"""
import math


class VistaConsola:

    def mostrar_encabezado(self, semilla: int):
        print("=" * 72)
        print("  ESTIMACIÓN DE π MEDIANTE MONTE CARLO  (Python - MVC)")
        print(f"  Generador: LCG  a=1664525, c=1013904223, m=2^32   semilla={semilla}")
        print(f"  Valor real de π = {math.pi:.10f}")
        print("=" * 72)
        print(f"{'N':>12} | {'Dentro (Nc)':>12} | {'π estimado':>12} | "
              f"{'Error abs.':>12} | {'Tiempo (s)':>10}")
        print("-" * 72)

    def mostrar_resultado(self, r):
        print(f"{r.n:>12,} | {r.dentro:>12,} | {r.pi_estimado:>12.8f} | "
              f"{r.error_absoluto:>12.8f} | {r.tiempo_seg:>10.5f}")

    def mostrar_mensaje(self, msg: str):
        print(msg)

    def mostrar_tabla_comparativa(self, df):
        print("\n" + "=" * 100)
        print("  TABLA COMPARATIVA PYTHON vs JAVA")
        print("=" * 100)
        print(df.to_string(index=False))
        print("=" * 100)

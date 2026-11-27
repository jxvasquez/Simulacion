"""
VISTA (consola)
---------------
Se encarga únicamente de mostrar resultados en texto.
No calcula nada: recibe los datos ya procesados desde el controlador.
"""
import pandas as pd


class VistaConsola:

    @staticmethod
    def titulo(texto):
        print("\n" + "=" * 70)
        print(texto.center(70))
        print("=" * 70)

    def mostrar_uniformes(self, est, n):
        self.titulo("1. GENERACIÓN DE VARIABLES UNIFORMES U(0,1)")
        print(f"Cantidad de datos generados : {n}")
        print(f"Media experimental          : {est['media_experimental']:.6f}"
              f"   (teórica = {est['media_teorica']:.6f})")
        print(f"Varianza experimental       : {est['varianza_experimental']:.6f}"
              f"   (teórica = {est['varianza_teorica']:.6f})")
        print(f"Error media / varianza      : {est['error_media_%']:.4f} % / "
              f"{est['error_varianza_%']:.4f} %")

    def mostrar_transformada(self, lam, muestra):
        self.titulo(f"2. TRANSFORMADA INVERSA  X = -ln(1-U)/λ   (λ = {lam})")
        print("Primeros 10 valores generados:")
        for i, x in enumerate(muestra[:10], start=1):
            print(f"  X[{i:2d}] = {x:.6f}")
        print(f"Cantidad de datos generados : {len(muestra)}")

    def mostrar_estadisticas(self, est):
        self.titulo(f"4. COMPARACIÓN DE MEDIDAS ESTADÍSTICAS (λ = {est['lambda']})")
        print("Resultados experimentales:")
        print(f"  Media    = {est['media_experimental']:.6f}")
        print(f"  Varianza = {est['varianza_experimental']:.6f}")
        print("Resultados teóricos:")
        print(f"  Media    = 1/λ  = {est['media_teorica']:.6f}")
        print(f"  Varianza = 1/λ² = {est['varianza_teorica']:.6f}")
        print("Errores porcentuales:")
        print(f"  Error media    = {est['error_media_%']:.4f} %")
        print(f"  Error varianza = {est['error_varianza_%']:.4f} %")

    def mostrar_tabla_comparativa(self, lista_estadisticas):
        self.titulo("TABLA COMPARATIVA (Resultados esperados)")
        df = pd.DataFrame(lista_estadisticas)
        df = df.rename(columns={
            "lambda": "λ",
            "media_teorica": "Media teórica",
            "media_experimental": "Media experimental",
            "varianza_teorica": "Varianza teórica",
            "varianza_experimental": "Varianza experimental",
            "error_media_%": "Error media (%)",
            "error_varianza_%": "Error varianza (%)",
        })
        print(df.to_string(index=False, float_format=lambda v: f"{v:.4f}"))
        return df

    @staticmethod
    def mensaje(texto):
        print(texto)

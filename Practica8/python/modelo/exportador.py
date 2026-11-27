"""
MODELO (persistencia)
---------------------
Guarda los resultados en archivos CSV con el MISMO formato que usa la
versión en Java, para que el script de comparación pueda leer ambos.

  resumen.csv  -> una fila por distribución / valor de λ
  muestras.csv -> una columna por muestra generada
"""
import pandas as pd

COLUMNAS_RESUMEN = [
    "lenguaje", "distribucion", "lambda", "n",
    "media_teorica", "media_experimental",
    "varianza_teorica", "varianza_experimental",
    "error_media_pct", "error_varianza_pct", "tiempo_ms",
]


def guardar_resumen(filas, ruta):
    """filas: lista de diccionarios con las claves de COLUMNAS_RESUMEN."""
    pd.DataFrame(filas, columns=COLUMNAS_RESUMEN).to_csv(ruta, index=False)


def guardar_muestras(muestras, ruta):
    """muestras: diccionario {nombre_columna: arreglo}."""
    pd.DataFrame(muestras).to_csv(ruta, index=False, float_format="%.10f")

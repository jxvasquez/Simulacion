"""
MODELO (persistencia)
---------------------
Guarda los resultados en CSV con el MISMO formato que la versión en Java,
para que el script de comparación pueda leer ambos.

  resumen.csv   -> una fila por simulación
  aceptados.csv -> valores aceptados de cada simulación (formato largo: id, valor)
"""
import pandas as pd

COLUMNAS_RESUMEN = [
    "lenguaje", "id", "caso", "objetivo", "propuesta", "M", "n",
    "aceptados", "rechazados", "eficiencia_pct", "eficiencia_teorica_pct",
    "media_teorica", "media_experimental", "varianza_teorica", "varianza_experimental",
    "tiempo_ms",
]


def guardar_resumen(filas, ruta):
    pd.DataFrame(filas, columns=COLUMNAS_RESUMEN).to_csv(ruta, index=False, encoding="utf-8")


def guardar_aceptados(muestras, ruta):
    """muestras: diccionario {id_simulacion: arreglo de valores aceptados}."""
    partes = [pd.DataFrame({"id": clave, "valor": valores}) for clave, valores in muestras.items()]
    pd.concat(partes).to_csv(ruta, index=False, float_format="%.10f")

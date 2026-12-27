"""
Comparación Python vs Java - Práctica 09 (Aceptación-rechazo de Von Neumann)

Lee los resultados que exportan ambas versiones:
    python/resultados/resumen.csv   y   python/resultados/aceptados.csv
    java/resultados/resumen.csv     y   java/resultados/aceptados.csv

y genera:
  1. Tabla de eficiencias (aceptados, rechazados, eficiencia vs teórica)
  2. Tabla de medidas estadísticas de los valores aceptados
  3. Tabla de tiempos de ejecución
  4. Prueba de Kolmogorov-Smirnov (KS):
       - valores aceptados contra la distribución objetivo
       - valores aceptados de Python contra los de Java
  5. Gráficas comparativas y un CSV con todo en comparacion/resultados/

Ejecutar desde la carpeta raíz del proyecto:  python comparacion/comparar.py
(primero se deben haber ejecutado las versiones de Python y Java)
"""
import sys
from pathlib import Path

import numpy as np
import pandas as pd
import matplotlib.pyplot as plt

RAIZ = Path(__file__).resolve().parent.parent
CARPETA_PY = RAIZ / "python" / "resultados"
CARPETA_JAVA = RAIZ / "java" / "resultados"
CARPETA_SALIDA = Path(__file__).resolve().parent / "resultados"

ALFA = 0.05
C_ALFA = 1.36           # coeficiente de KS para α = 0.05
MOSTRAR_GRAFICAS = True

# Acumuladas F(x) de las distribuciones objetivo (para la prueba KS)
ACUMULADAS = {
    "f(x) = 2x": lambda x: np.clip(x, 0, 1) ** 2,
    "f(x) = 3x²": lambda x: np.clip(x, 0, 1) ** 3,
}
DENSIDADES = {
    "f(x) = 2x": lambda x: 2 * x,
    "f(x) = 3x²": lambda x: 3 * x ** 2,
}


# =====================================================================
# 1. Carga de datos
# =====================================================================
def cargar(carpeta, lenguaje):
    resumen, aceptados = carpeta / "resumen.csv", carpeta / "aceptados.csv"
    if not resumen.exists() or not aceptados.exists():
        sys.exit(f"[ERROR] No se encontraron los resultados de {lenguaje} en {carpeta}.\n"
                 f"        Ejecuta primero la versión en {lenguaje}.")
    return (pd.read_csv(resumen, encoding="utf-8"),
            pd.read_csv(aceptados).groupby("id")["valor"].apply(np.asarray).to_dict())


# =====================================================================
# 2. Cálculos (prueba de Kolmogorov-Smirnov)
# =====================================================================
def ks_una_muestra(muestra, F):
    """D = máxima distancia entre la acumulada empírica y la teórica."""
    x = np.sort(muestra)
    n = len(x)
    f = F(x)
    d = max(np.max(np.arange(1, n + 1) / n - f), np.max(f - np.arange(0, n) / n))
    return d, C_ALFA / np.sqrt(n)


def ks_dos_muestras(a, b):
    """D = máxima distancia entre las acumuladas empíricas de las dos muestras."""
    a, b = np.sort(a), np.sort(b)
    todos = np.concatenate([a, b])
    fa = np.searchsorted(a, todos, side="right") / len(a)
    fb = np.searchsorted(b, todos, side="right") / len(b)
    n, m = len(a), len(b)
    return np.max(np.abs(fa - fb)), C_ALFA * np.sqrt((n + m) / (n * m))


def construir_comparacion(res_py, res_java, acc_py, acc_java):
    unidos = res_py.merge(res_java, on="id", suffixes=("_py", "_java"))
    filas = []
    for _, f in unidos.iterrows():
        F = ACUMULADAS[f["objetivo_py"]]
        a, b = acc_py[f["id"]], acc_java[f["id"]]
        d_py, crit_py = ks_una_muestra(a, F)
        d_jv, crit_jv = ks_una_muestra(b, F)
        d_2, crit_2 = ks_dos_muestras(a, b)
        filas.append({
            "id": f["id"],
            "caso": f["caso_py"],
            "objetivo": f["objetivo_py"],
            "propuesta": f["propuesta_py"],
            "M": f["M_py"],
            "n": f["n_py"],
            "aceptados_python": f["aceptados_py"],
            "aceptados_java": f["aceptados_java"],
            "eficiencia_teorica_pct": f["eficiencia_teorica_pct_py"],
            "eficiencia_python_pct": f["eficiencia_pct_py"],
            "eficiencia_java_pct": f["eficiencia_pct_java"],
            "media_teorica": f["media_teorica_py"],
            "media_python": f["media_experimental_py"],
            "media_java": f["media_experimental_java"],
            "varianza_teorica": f["varianza_teorica_py"],
            "varianza_python": f["varianza_experimental_py"],
            "varianza_java": f["varianza_experimental_java"],
            "tiempo_python_ms": f["tiempo_ms_py"],
            "tiempo_java_ms": f["tiempo_ms_java"],
            "ks_D_python_vs_teorica": d_py,
            "ks_critico_python": crit_py,
            "ks_D_java_vs_teorica": d_jv,
            "ks_critico_java": crit_jv,
            "ks_D_python_vs_java": d_2,
            "ks_critico_2_muestras": crit_2,
        })
    return pd.DataFrame(filas)


# =====================================================================
# 3. Presentación en consola
# =====================================================================
def titulo(texto):
    print("\n" + "=" * 96)
    print(texto.center(96))
    print("=" * 96)


def tabla(df, columnas, nombres, decimales=4):
    print(df[columnas].rename(columns=dict(zip(columnas, nombres)))
          .to_string(index=False, float_format=lambda v: f"{v:.{decimales}f}"))


def mostrar_tablas(df):
    titulo("1. EFICIENCIA: PYTHON vs JAVA vs TEÓRICA")
    tabla(df, ["id", "M", "aceptados_python", "aceptados_java", "eficiencia_teorica_pct",
               "eficiencia_python_pct", "eficiencia_java_pct"],
          ["Simulación", "M", "Acept. Py", "Acept. Java", "E teórica (%)", "E Python (%)", "E Java (%)"], 2)

    titulo("2. MEDIDAS ESTADÍSTICAS DE LOS VALORES ACEPTADOS")
    tabla(df, ["id", "media_teorica", "media_python", "media_java",
               "varianza_teorica", "varianza_python", "varianza_java"],
          ["Simulación", "Media teór.", "Media Py", "Media Java", "Var. teór.", "Var. Py", "Var. Java"])

    titulo("3. TIEMPO DE EJECUCIÓN (mediana de 30 repeticiones, en ms)")
    t = df[["id", "tiempo_python_ms", "tiempo_java_ms"]].copy()
    t["Más rápido"] = np.where(t["tiempo_python_ms"] < t["tiempo_java_ms"], "Python", "Java")
    t["Veces"] = (np.maximum(t["tiempo_python_ms"], t["tiempo_java_ms"])
                  / np.minimum(t["tiempo_python_ms"], t["tiempo_java_ms"]))
    tabla(t, ["id", "tiempo_python_ms", "tiempo_java_ms", "Más rápido", "Veces"],
          ["Simulación", "Python (ms)", "Java (ms)", "Más rápido", "Veces"])

    titulo(f"4. PRUEBA DE KOLMOGOROV-SMIRNOV (α = {ALFA})")
    decision = lambda d, c: "Se acepta H0" if d < c else "Se rechaza H0"
    print("a) Valores aceptados contra la distribución objetivo")
    print("   H0: los valores aceptados siguen la distribución objetivo f(x)\n")
    for _, f in df.iterrows():
        print(f"   {f['id']:<9} Python D = {f['ks_D_python_vs_teorica']:.4f} "
              f"(crít. {f['ks_critico_python']:.4f}) -> {decision(f['ks_D_python_vs_teorica'], f['ks_critico_python']):<14}"
              f"| Java D = {f['ks_D_java_vs_teorica']:.4f} "
              f"(crít. {f['ks_critico_java']:.4f}) -> {decision(f['ks_D_java_vs_teorica'], f['ks_critico_java'])}")
    print("\nb) Valores aceptados de Python contra los de Java")
    print("   H0: ambas muestras provienen de la misma distribución\n")
    for _, f in df.iterrows():
        print(f"   {f['id']:<9} D = {f['ks_D_python_vs_java']:.4f}  "
              f"(D crítico = {f['ks_critico_2_muestras']:.4f}) -> "
              f"{decision(f['ks_D_python_vs_java'], f['ks_critico_2_muestras'])}")


# =====================================================================
# 4. Gráficas
# =====================================================================
def guardar(fig, nombre):
    ruta = CARPETA_SALIDA / nombre
    fig.tight_layout()
    fig.savefig(ruta, dpi=120)
    if not MOSTRAR_GRAFICAS:
        plt.close(fig)
    print(f"Gráfica guardada en: {ruta}")


def barras_agrupadas(ax, df, col_py, col_java, ylabel, titulo_graf):
    x = np.arange(len(df))
    ancho = 0.38
    ax.bar(x - ancho / 2, df[col_py], ancho, label="Python", color="tab:blue")
    ax.bar(x + ancho / 2, df[col_java], ancho, label="Java", color="tab:orange")
    ax.set_xticks(x, df["id"])
    ax.set_ylabel(ylabel)
    ax.set_title(titulo_graf)
    return x


def grafica_eficiencia(df):
    fig, ax = plt.subplots(figsize=(10, 5))
    x = barras_agrupadas(ax, df, "eficiencia_python_pct", "eficiencia_java_pct",
                         "Eficiencia (%)", "Eficiencia experimental vs teórica (100 / M)")
    ax.hlines(df["eficiencia_teorica_pct"], x - 0.42, x + 0.42, colors="red",
              linewidth=3, zorder=3, label="Teórica (100 / M)")
    ax.legend()
    guardar(fig, "comparacion_eficiencia.png")


def grafica_histogramas(df, acc_py, acc_java):
    fig, ejes = plt.subplots(1, len(df), figsize=(4.2 * len(df), 4.2), sharey=False)
    x = np.linspace(0, 1, 300)
    bins = np.linspace(0, 1, 21)
    for ax, (_, f) in zip(np.atleast_1d(ejes), df.iterrows()):
        ax.hist(acc_py[f["id"]], bins=bins, density=True, histtype="stepfilled", alpha=0.35,
                color="tab:blue", label="Python")
        ax.hist(acc_java[f["id"]], bins=bins, density=True, histtype="step", linewidth=1.8,
                color="tab:orange", label="Java")
        ax.plot(x, DENSIDADES[f["objetivo"]](x), "r--", label=f["objetivo"])
        ax.set_title(f"{f['id']}  (M = {f['M']:g})")
        ax.set_xlabel("x")
        ax.legend(loc="upper left", fontsize=8)
    np.atleast_1d(ejes)[0].set_ylabel("Densidad")
    fig.suptitle("Valores aceptados: Python vs Java vs distribución objetivo")
    guardar(fig, "comparacion_histogramas.png")


def grafica_tiempos(df):
    fig, ax = plt.subplots(figsize=(10, 5))
    barras_agrupadas(ax, df, "tiempo_python_ms", "tiempo_java_ms", "Tiempo (ms)",
                     "Tiempo de ejecución (mediana de 30 repeticiones)")
    ax.legend()
    guardar(fig, "comparacion_tiempos.png")


# =====================================================================
# Programa principal
# =====================================================================
def main():
    res_py, acc_py = cargar(CARPETA_PY, "Python")
    res_java, acc_java = cargar(CARPETA_JAVA, "Java")
    if list(res_py["id"]) != list(res_java["id"]):
        sys.exit("[ERROR] Python y Java no ejecutaron las mismas simulaciones "
                 f"({list(res_py['id'])} vs {list(res_java['id'])}).\n"
                 "        Usa los mismos valores de N en ambas versiones.")

    CARPETA_SALIDA.mkdir(exist_ok=True)
    df = construir_comparacion(res_py, res_java, acc_py, acc_java)
    mostrar_tablas(df)

    titulo("5. GRÁFICAS Y ARCHIVOS")
    grafica_eficiencia(df)
    grafica_histogramas(df, acc_py, acc_java)
    grafica_tiempos(df)
    ruta_csv = CARPETA_SALIDA / "comparacion.csv"
    df.to_csv(ruta_csv, index=False, encoding="utf-8-sig")
    print(f"Tabla completa guardada en: {ruta_csv}")

    if MOSTRAR_GRAFICAS:
        plt.show()


if __name__ == "__main__":
    main()

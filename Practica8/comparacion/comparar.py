"""
Comparación Python vs Java - Práctica 08 (Transformada Inversa)

Lee los resultados que exportan ambas versiones:
    python/resultados/resumen.csv   y   python/resultados/muestras.csv
    java/resultados/resumen.csv     y   java/resultados/muestras.csv

y genera:
  1. Tabla de medidas estadísticas (Python vs Java vs teórico)
  2. Tabla de tiempos de ejecución
  3. Prueba de Kolmogorov-Smirnov (KS):
       - cada muestra contra su distribución teórica
       - muestra de Python contra muestra de Java
  4. Gráficas comparativas y un CSV con todo en comparacion/resultados/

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


# =====================================================================
# 1. Carga de datos
# =====================================================================
def cargar(carpeta, lenguaje):
    resumen, muestras = carpeta / "resumen.csv", carpeta / "muestras.csv"
    if not resumen.exists() or not muestras.exists():
        sys.exit(f"[ERROR] No se encontraron los resultados de {lenguaje} en {carpeta}.\n"
                 f"        Ejecuta primero la versión en {lenguaje}.")
    return pd.read_csv(resumen), pd.read_csv(muestras)


def clave(fila):
    """Nombre legible y nombre de columna en muestras.csv para cada fila del resumen."""
    if fila["distribucion"] == "Uniforme":
        return "U(0,1)", "uniforme"
    lam = float(fila["lambda"])
    return f"Exp(λ={lam})", f"exp_lambda_{lam}"


# =====================================================================
# 2. Cálculos (prueba de Kolmogorov-Smirnov)
# =====================================================================
def cdf_teorica(columna, x):
    if columna == "uniforme":
        return np.clip(x, 0, 1)
    lam = float(columna.replace("exp_lambda_", ""))
    return 1 - np.exp(-lam * x)


def ks_una_muestra(muestra, columna):
    """D = máxima distancia entre la acumulada empírica y la teórica."""
    x = np.sort(muestra)
    n = len(x)
    f = cdf_teorica(columna, x)
    d_mas = np.max(np.arange(1, n + 1) / n - f)
    d_menos = np.max(f - np.arange(0, n) / n)
    return max(d_mas, d_menos), C_ALFA / np.sqrt(n)


def ks_dos_muestras(a, b):
    """D = máxima distancia entre las acumuladas empíricas de las dos muestras."""
    a, b = np.sort(a), np.sort(b)
    todos = np.concatenate([a, b])
    fa = np.searchsorted(a, todos, side="right") / len(a)
    fb = np.searchsorted(b, todos, side="right") / len(b)
    n, m = len(a), len(b)
    return np.max(np.abs(fa - fb)), C_ALFA * np.sqrt((n + m) / (n * m))


def construir_comparacion(res_py, res_java, mue_py, mue_java):
    filas = []
    for (_, py), (_, jv) in zip(res_py.iterrows(), res_java.iterrows()):
        nombre, col = clave(py)
        d_py, crit1 = ks_una_muestra(mue_py[col].to_numpy(), col)
        d_jv, _ = ks_una_muestra(mue_java[col].to_numpy(), col)
        d_2, crit2 = ks_dos_muestras(mue_py[col].to_numpy(), mue_java[col].to_numpy())
        filas.append({
            "distribucion": nombre,
            "media_teorica": py["media_teorica"],
            "media_python": py["media_experimental"],
            "media_java": jv["media_experimental"],
            "error_media_python_pct": py["error_media_pct"],
            "error_media_java_pct": jv["error_media_pct"],
            "varianza_teorica": py["varianza_teorica"],
            "varianza_python": py["varianza_experimental"],
            "varianza_java": jv["varianza_experimental"],
            "error_varianza_python_pct": py["error_varianza_pct"],
            "error_varianza_java_pct": jv["error_varianza_pct"],
            "tiempo_python_ms": py["tiempo_ms"],
            "tiempo_java_ms": jv["tiempo_ms"],
            "ks_D_python_vs_teorica": d_py,
            "ks_D_java_vs_teorica": d_jv,
            "ks_critico_1_muestra": crit1,
            "ks_D_python_vs_java": d_2,
            "ks_critico_2_muestras": crit2,
        })
    return pd.DataFrame(filas)


# =====================================================================
# 3. Presentación en consola
# =====================================================================
def titulo(texto):
    print("\n" + "=" * 90)
    print(texto.center(90))
    print("=" * 90)


def mostrar_tablas(df):
    fmt = lambda v: f"{v:.4f}"

    titulo("1. MEDIDAS ESTADÍSTICAS: PYTHON vs JAVA")
    print(df[["distribucion", "media_teorica", "media_python", "media_java",
              "error_media_python_pct", "error_media_java_pct"]]
          .rename(columns={"distribucion": "Distribución", "media_teorica": "Media teórica",
                           "media_python": "Media Python", "media_java": "Media Java",
                           "error_media_python_pct": "Error Py (%)",
                           "error_media_java_pct": "Error Java (%)"})
          .to_string(index=False, float_format=fmt))
    print()
    print(df[["distribucion", "varianza_teorica", "varianza_python", "varianza_java",
              "error_varianza_python_pct", "error_varianza_java_pct"]]
          .rename(columns={"distribucion": "Distribución", "varianza_teorica": "Var. teórica",
                           "varianza_python": "Var. Python", "varianza_java": "Var. Java",
                           "error_varianza_python_pct": "Error Py (%)",
                           "error_varianza_java_pct": "Error Java (%)"})
          .to_string(index=False, float_format=fmt))

    titulo("2. TIEMPO DE EJECUCIÓN (mediana de 30 repeticiones, en ms)")
    t = df[["distribucion", "tiempo_python_ms", "tiempo_java_ms"]].copy()
    t["Más rápido"] = np.where(t["tiempo_python_ms"] < t["tiempo_java_ms"], "Python", "Java")
    t["Veces"] = (np.maximum(t["tiempo_python_ms"], t["tiempo_java_ms"])
                  / np.minimum(t["tiempo_python_ms"], t["tiempo_java_ms"]))
    print(t.rename(columns={"distribucion": "Distribución", "tiempo_python_ms": "Python (ms)",
                            "tiempo_java_ms": "Java (ms)"})
          .to_string(index=False, float_format=fmt))
    print("\nNota: U(0,1) mide solo la generación; Exp(λ) mide generar U + aplicar la transformada.")

    titulo(f"3. PRUEBA DE KOLMOGOROV-SMIRNOV (α = {ALFA})")
    acepta = lambda d, c: "Se acepta H0" if d < c else "Se rechaza H0"
    print("a) Cada muestra contra su distribución teórica")
    print("   H0: la muestra sigue la distribución teórica\n")
    for _, f in df.iterrows():
        c = f["ks_critico_1_muestra"]
        print(f"   {f['distribucion']:<12} Python D = {f['ks_D_python_vs_teorica']:.4f} "
              f"-> {acepta(f['ks_D_python_vs_teorica'], c):<14} | "
              f"Java D = {f['ks_D_java_vs_teorica']:.4f} -> {acepta(f['ks_D_java_vs_teorica'], c):<14}"
              f" (D crítico = {c:.4f})")
    print("\nb) Muestra de Python contra muestra de Java")
    print("   H0: ambas muestras provienen de la misma distribución\n")
    for _, f in df.iterrows():
        print(f"   {f['distribucion']:<12} D = {f['ks_D_python_vs_java']:.4f}  "
              f"(D crítico = {f['ks_critico_2_muestras']:.4f}) -> "
              f"{acepta(f['ks_D_python_vs_java'], f['ks_critico_2_muestras'])}")


# =====================================================================
# 4. Gráficas
# =====================================================================
def guardar(fig, nombre):
    ruta = CARPETA_SALIDA / nombre
    fig.tight_layout()
    fig.savefig(ruta, dpi=120)
    if MOSTRAR_GRAFICAS:
        plt.show()
    plt.close(fig)
    print(f"Gráfica guardada en: {ruta}")


def grafica_histogramas(df, mue_py, mue_java, res_py):
    columnas = [clave(f)[1] for _, f in res_py.iterrows()]
    fig, ejes = plt.subplots(1, len(columnas), figsize=(5 * len(columnas), 4.5))
    for ax, col, nombre in zip(ejes, columnas, df["distribucion"]):
        a, b = mue_py[col].to_numpy(), mue_java[col].to_numpy()
        tope = 1 if col == "uniforme" else np.percentile(np.concatenate([a, b]), 99.5)
        bins = np.linspace(0, tope, 40)
        ax.hist(a, bins=bins, density=True, histtype="stepfilled", alpha=0.35,
                color="tab:blue", label="Python")
        ax.hist(b, bins=bins, density=True, histtype="step", linewidth=1.8,
                color="tab:orange", label="Java")
        x = np.linspace(0, tope, 400)
        if col == "uniforme":
            ax.plot(x, np.ones_like(x), "r--", label="Teórica")
        else:
            lam = float(col.replace("exp_lambda_", ""))
            ax.plot(x, lam * np.exp(-lam * x), "r--", label="Teórica")
        ax.set_title(nombre)
        ax.set_xlabel("x")
        ax.set_ylabel("Densidad")
        ax.legend()
    fig.suptitle("Histogramas: Python vs Java vs distribución teórica")
    guardar(fig, "comparacion_histogramas.png")


def grafica_barras(ax, df, col_py, col_java, ylabel, titulo_graf):
    x = np.arange(len(df))
    ancho = 0.38
    ax.bar(x - ancho / 2, df[col_py], ancho, label="Python", color="tab:blue")
    ax.bar(x + ancho / 2, df[col_java], ancho, label="Java", color="tab:orange")
    ax.set_xticks(x, df["distribucion"])
    ax.set_ylabel(ylabel)
    ax.set_title(titulo_graf)
    ax.legend()


def grafica_errores(df):
    fig, (a1, a2) = plt.subplots(1, 2, figsize=(12, 4.5))
    grafica_barras(a1, df, "error_media_python_pct", "error_media_java_pct",
                   "Error (%)", "Error porcentual de la media")
    grafica_barras(a2, df, "error_varianza_python_pct", "error_varianza_java_pct",
                   "Error (%)", "Error porcentual de la varianza")
    guardar(fig, "comparacion_errores.png")


def grafica_tiempos(df):
    fig, ax = plt.subplots(figsize=(8, 4.5))
    grafica_barras(ax, df, "tiempo_python_ms", "tiempo_java_ms", "Tiempo (ms)",
                   "Tiempo de ejecución (mediana de 30 repeticiones)")
    guardar(fig, "comparacion_tiempos.png")


# =====================================================================
# Programa principal
# =====================================================================
def main():
    res_py, mue_py = cargar(CARPETA_PY, "Python")
    res_java, mue_java = cargar(CARPETA_JAVA, "Java")
    claves_py = [clave(f)[0] for _, f in res_py.iterrows()]
    claves_java = [clave(f)[0] for _, f in res_java.iterrows()]
    if claves_py != claves_java:
        sys.exit("[ERROR] Python y Java no generaron las mismas distribuciones "
                 f"({claves_py} vs {claves_java}). Usa los mismos valores de λ en ambas versiones.")

    CARPETA_SALIDA.mkdir(exist_ok=True)
    df = construir_comparacion(res_py, res_java, mue_py, mue_java)
    mostrar_tablas(df)

    titulo("4. GRÁFICAS Y ARCHIVOS")
    grafica_histogramas(df, mue_py, mue_java, res_py)
    grafica_errores(df)
    grafica_tiempos(df)
    ruta_csv = CARPETA_SALIDA / "comparacion.csv"
    df.to_csv(ruta_csv, index=False, encoding="utf-8-sig")
    print(f"Tabla completa guardada en: {ruta_csv}")


if __name__ == "__main__":
    main()

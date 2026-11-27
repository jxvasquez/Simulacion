# Práctica 08 – Transformada Inversa en Python y Java

Generación de variables aleatorias con **distribución exponencial** mediante el **método de la Transformada Inversa**. Está implementada en **Python** y en **Java**, las dos con el patrón **MVC (Modelo – Vista – Controlador)**, y un script **compara los resultados** de ambos lenguajes.

> **Asignatura:** Simulación · **Ciclo:** 5 · **Unidad:** U2 – Generación de números pseudoaleatorios y variables aleatorias
> **Carrera:** Computación – FEIRNNR, Universidad Nacional de Loja
> **Docente:** José O. Guamán Q.

---

## Tabla de contenidos

1. [Descripción](#descripción)
2. [Fundamento teórico](#fundamento-teórico)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Arquitectura MVC](#arquitectura-mvc)
5. [Requisitos](#requisitos)
6. [Instalación y ejecución desde cero](#instalación-y-ejecución-desde-cero)
7. [Configuración](#configuración)
8. [Resultados generados](#resultados-generados)
9. [Comparación Python vs Java](#comparación-python-vs-java)
10. [Solución de problemas](#solución-de-problemas)
11. [Autor](#autor)

---

## Descripción

Las dos versiones ejecutan los cinco algoritmos de la guía de la práctica:

| # | Algoritmo | Qué hace |
|---|-----------|----------|
| 1 | `Generar_Uniformes` | Genera 10 000 números U(0,1), calcula su media y varianza y dibuja su histograma. |
| 2 | `Transformada_Inversa` | Convierte cada U en una variable exponencial con `X = -ln(1 - U) / λ` (λ = 0.5). |
| 3 | `Comparar_Distribuciones` | Dibuja el histograma de X junto con la curva teórica `f(x) = λe^(-λx)`. |
| 4 | `Comparar_Estadisticas` | Compara la media y la varianza experimentales con las teóricas y calcula el error porcentual. |
| 5 | `Comparar_Valores_Lambda` | Repite el proceso con λ = 0.5, 1.0 y 2.0 y genera una gráfica y una tabla comparativas. |

Además, cada versión **mide su tiempo de ejecución** y exporta sus resultados en CSV con el **mismo formato**. Con esos archivos, `comparacion/comparar.py` contrasta ambos lenguajes.

## Fundamento teórico

El método de la **Transformada Inversa** genera una variable aleatoria X con función de distribución acumulada F a partir de un número uniforme U ∈ (0,1):

```
X = F⁻¹(U)
```

Para la **distribución exponencial** de parámetro λ > 0:

| Concepto | Fórmula |
|----------|---------|
| Densidad | `f(x) = λ·e^(-λx),  x ≥ 0` |
| Acumulada | `F(x) = 1 - e^(-λx)` |
| Inversa | `X = -ln(1 - U) / λ` |
| Media teórica | `E[X] = 1 / λ` |
| Varianza teórica | `Var[X] = 1 / λ²` |
| Error porcentual | `|experimental - teórico| / teórico × 100` |

## Estructura del proyecto

```
practica8/
├── README.md
├── requirements.txt                       # Dependencias de Python (versión Python y comparación)
├── .gitignore
│
├── python/                                # ── Versión Python (MVC) ──
│   ├── main.py                            # Punto de entrada y parámetros
│   ├── modelo/
│   │   ├── generador.py                   # Uniformes, transformada inversa, estadísticas
│   │   └── exportador.py                  # Exporta resumen.csv y muestras.csv
│   ├── vista/
│   │   ├── vista_consola.py               # Salida en texto
│   │   └── vista_graficas.py              # Gráficas con Matplotlib
│   ├── controlador/
│   │   └── controlador_simulacion.py      # Flujo de los algoritmos 1–5 y medición de tiempos
│   └── resultados/                        # (se crea al ejecutar)
│
├── java/                                  # ── Versión Java (MVC) ──
│   ├── src/
│   │   ├── Main.java                      # Punto de entrada y parámetros
│   │   ├── modelo/
│   │   │   ├── GeneradorUniforme.java
│   │   │   ├── TransformadaInversaExponencial.java
│   │   │   ├── Estadisticas.java
│   │   │   └── ExportadorCSV.java
│   │   ├── vista/
│   │   │   ├── VistaConsola.java
│   │   │   ├── VistaGraficas.java         # Gráficas con Java2D (sin librerías externas)
│   │   │   └── Lienzo.java                # Motor de dibujo: ejes, barras, curvas, leyenda
│   │   └── controlador/
│   │       └── ControladorSimulacion.java
│   ├── out/                               # (clases compiladas, se crea al compilar)
│   └── resultados/                        # (se crea al ejecutar)
│
└── comparacion/
    ├── comparar.py                        # Compara los resultados de Python y Java
    └── resultados/                        # (se crea al ejecutar)
```

## Arquitectura MVC

```
            ┌──────────────┐
  main ────►│ Controlador  │
            └──────┬───────┘
         pide      │      entrega
       cálculos    │      resultados
          ┌────────┴────────┐
          ▼                 ▼
    ┌──────────┐      ┌────────────┐
    │  Modelo  │      │   Vistas   │
    │ cálculos │      │ consola /  │
    │ + CSV    │      │ gráficas   │
    └──────────┘      └────────────┘
```

- **Modelo:** solo calcula y guarda datos. No imprime ni dibuja. Valida que λ > 0.
- **Vista:** solo muestra. No hace cálculos estadísticos.
- **Controlador:** define el flujo de la práctica, mide los tiempos y conecta el modelo con las vistas.

Las dos versiones tienen las mismas clases y métodos, para que se puedan comparar línea a línea:

| Responsabilidad | Python | Java |
|-----------------|--------|------|
| Generar U(0,1) | `GeneradorUniforme` | `GeneradorUniforme` |
| Transformada inversa | `TransformadaInversaExponencial` | `TransformadaInversaExponencial` |
| Media y varianza | `numpy.mean`, `numpy.var` | `Estadisticas.media`, `Estadisticas.varianza` |
| Exportar CSV | `modelo/exportador.py` (Pandas) | `ExportadorCSV` |
| Mostrar en consola | `VistaConsola` | `VistaConsola` |
| Gráficas | `VistaGraficas` (Matplotlib) | `VistaGraficas` + `Lienzo` (Java2D) |
| Flujo de algoritmos | `ControladorSimulacion` | `ControladorSimulacion` |

## Requisitos

| Herramienta | Versión | Para qué |
|-------------|---------|----------|
| [Python](https://www.python.org/downloads/) | 3.10 o superior | Versión Python y script de comparación |
| pip | incluido con Python | Instalar NumPy, Matplotlib y Pandas |
| [JDK](https://adoptium.net/) | 17 o superior | Compilar y ejecutar la versión Java |
| IDE (opcional) | VS Code, IntelliJ IDEA, Eclipse o NetBeans | Editar y ejecutar |

La versión Java **no necesita librerías externas**: las gráficas se dibujan con Java2D, que viene incluido en el JDK.

Comprueba las versiones instaladas:

```bash
python --version      # Windows   (en Linux / macOS: python3 --version)
java -version
javac -version
```

## Instalación y ejecución desde cero

> El orden importa: primero se ejecutan **Python** y **Java**, y al final la **comparación**, que lee los resultados de ambos.

### Paso 0. Obtener el proyecto

Clonar el proyecto
```bash
https://github.com/jxvasquez/Simulacion.git
```
### Paso 1. Preparar Python (solo la primera vez)

Crea un entorno virtual para que las librerías de esta práctica no se mezclen con las de otros proyectos:

**Windows (PowerShell / CMD):**

```bash
python -m venv .venv
venv\Scripts\activate
pip install -r requirements.txt
```

**Linux / macOS:**

```bash
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
```

Sabrás que el entorno está activo porque la terminal mostrará `(venv)` al inicio.

### Paso 2. Ejecutar la versión Python

```bash
cd python
python main.py
cd ..
```

Las gráficas se abren una por una: **cierra cada ventana para continuar**. Los resultados quedan en `python/resultados/`.

### Paso 3. Compilar y ejecutar la versión Java

```bash
cd java
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
cd ..
```

- `javac` compila `Main.java` y, gracias a `-sourcepath src`, también todas las clases que usa.
- Al final se abre **una ventana con una pestaña por gráfica**; ciérrala para terminar.
- Los resultados quedan en `java/resultados/`.

> En la consola de Windows, si los acentos o la letra λ aparecen como `?`, ejecuta `chcp 65001` antes de `java -cp out Main`.

**Desde un IDE:**
- **IntelliJ IDEA:** *File → Open* → selecciona la carpeta `java/`. Si `src` no aparece en azul, haz clic derecho sobre ella → *Mark Directory as → Sources Root*. Elige un JDK 17 o superior en *Project Structure* y ejecuta `Main`.
- **VS Code:** instala *Extension Pack for Java*, abre la carpeta `java/` y pulsa *Run* sobre `Main.java`.
- En cualquier IDE, el directorio de trabajo debe ser la carpeta `java/`, para que los resultados se guarden en `java/resultados/`.

### Paso 4. Ejecutar la comparación

Desde la carpeta raíz `practica8/`, con el entorno virtual activo:

```bash
python comparacion/comparar.py
```

Los resultados quedan en `comparacion/resultados/`.

### Al terminar

```bash
deactivate      # sale del entorno virtual de Python
```

## Configuración

Los parámetros son los mismos en ambos lenguajes:

| Parámetro | Python (`python/main.py`) | Java (`java/src/Main.java`) | Por defecto | Descripción |
|-----------|---------------------------|-----------------------------|-------------|-------------|
| Tamaño de muestra | `n` | 1.er argumento | `10000` | Cantidad de números generados |
| λ principal | `lam` | 2.º argumento | `0.5` | Tasa usada en los algoritmos 2 al 4 (debe ser > 0) |
| λ a comparar | `tasas` | 3.er argumento | `0.5, 1.0, 2.0` | Tasas del algoritmo 5 |
| Semilla | `semilla` | 4.º argumento | `None` / `null` | Un entero (`42` en Python, `42L` en Java) da resultados repetibles |
| Mostrar gráficas | `mostrar_graficas` | 5.º argumento | `True` / `true` | `False` / `false` solo guarda las imágenes |

> Si cambias `tasas`, usa **los mismos valores en las dos versiones**; si no, la comparación muestra un error.

En `comparacion/comparar.py` se puede cambiar `MOSTRAR_GRAFICAS` y el nivel de significancia (`ALFA` y `C_ALFA`).

## Resultados generados

**`python/resultados/` y `java/resultados/`** (los mismos archivos en ambos):

| Archivo | Contenido |
|---------|-----------|
| `1_histograma_uniforme.png` | Histograma de U(0,1) frente a la densidad teórica f(u) = 1 |
| `3_exponencial_vs_teorica_lambda_0.5.png` | Histograma exponencial con su curva teórica |
| `5_comparacion_lambdas.png` | Histogramas y curvas para λ = 0.5, 1.0 y 2.0 |
| `resumen.csv` | Medias, varianzas, errores porcentuales y tiempo de cada distribución |
| `muestras.csv` | Las muestras generadas (uniforme y una columna por λ) |

**`comparacion/resultados/`:**

| Archivo | Contenido |
|---------|-----------|
| `comparacion_histogramas.png` | Histogramas de Python y Java superpuestos con la curva teórica |
| `comparacion_errores.png` | Errores porcentuales de la media y la varianza por lenguaje |
| `comparacion_tiempos.png` | Tiempo de ejecución por lenguaje |
| `comparacion.csv` | Tabla completa: estadísticas, tiempos y pruebas KS |

## Comparación Python vs Java

### Qué se compara

1. **Precisión estadística:** media y varianza experimentales frente a las teóricas, con su error porcentual.
2. **Bondad de ajuste:** prueba de **Kolmogorov-Smirnov (KS)** con α = 0.05.
   - Cada muestra contra su distribución teórica. H0: la muestra sigue la distribución teórica.
   - La muestra de Python contra la de Java. H0: las dos muestras provienen de la misma distribución.
   - Se acepta H0 cuando `D < D crítico`, con `D crítico = 1.36/√n` para una muestra y `1.36·√((n+m)/(n·m))` para dos.
3. **Rendimiento:** tiempo para generar U(0,1) y para generar U y aplicar la transformada. Se reporta la **mediana de 30 repeticiones** para reducir el ruido de una sola medición.

### Ejemplo de resultados

| Distribución | Media teórica | Media Python | Media Java | Tiempo Python (ms) | Tiempo Java (ms) |
|---|---|---|---|---|---|
| U(0,1) | 0.5000 | 0.5031 | 0.4976 | 0.019 | 0.232 |
| Exp(λ=0.5) | 2.0000 | 2.0224 | 1.9688 | 0.045 | 0.290 |
| Exp(λ=1.0) | 1.0000 | 1.0031 | 1.0018 | 0.044 | 0.284 |
| Exp(λ=2.0) | 0.5000 | 0.4857 | 0.4996 | 0.044 | 0.253 |

Los valores cambian en cada ejecución, salvo que se fije una semilla.

### Diferencias entre las implementaciones

| Aspecto | Python | Java |
|---------|--------|------|
| Generador de números | `numpy.random.default_rng` → algoritmo **PCG64** | `java.util.Random` → **congruencial lineal de 48 bits** |
| Estilo de cálculo | **Vectorizado**: NumPy opera sobre todo el arreglo en código C | **Bucles `for`** explícitos, optimizados por el compilador JIT |
| Tipado | Dinámico | Estático |
| Gráficas | Matplotlib (librería externa) | Java2D (incluido en el JDK) |
| Ejecución | Interpretado (`python main.py`) | Compilado a bytecode (`javac` + `java`) |
| Líneas de código | Menos: NumPy y Matplotlib resuelven gran parte | Más: hay que programar histograma, ejes y leyenda |

### Cómo interpretar los resultados

- **Ambos lenguajes generan correctamente la distribución.** Los errores porcentuales son pequeños y la prueba KS acepta H0 en casi todos los casos. Lo que cambia es el generador, no el método: la fórmula `X = -ln(1-U)/λ` es idéntica.
- **La misma semilla no produce los mismos números** en Python y Java, porque usan algoritmos de generación distintos (PCG64 frente a LCG). Por eso se compara la distribución y no valor por valor.
- **Un rechazo ocasional de H0 es normal.** Con α = 0.05 se espera rechazar alrededor del 5 % de las veces aunque todo esté bien (error tipo I). En 40 ejecuciones de prueba, la tasa de rechazo fue de 2.9 %.
- **¿Por qué Python sale más rápido?** NumPy ejecuta las operaciones vectorizadas en código C compilado. Java recorre el arreglo con bucles y el compilador JIT aún no termina de optimizarlos con solo 30 repeticiones. Si la versión en Python usara bucles `for` puros, como en el pseudocódigo, sería bastante más lenta que Java.

## Solución de problemas

| Problema | Solución |
|----------|----------|
| `ModuleNotFoundError: No module named 'numpy'` | Activa el entorno virtual y ejecuta `pip install -r requirements.txt` |
| `ModuleNotFoundError: No module named 'modelo'` | Ejecuta `python main.py` **dentro** de la carpeta `python/` |
| `python` no se reconoce como comando (Windows) | Reinstala Python marcando *"Add Python to PATH"*, o usa `py` en lugar de `python` |
| PowerShell no permite activar el entorno | Ejecuta `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` y vuelve a activarlo |
| `javac` no se reconoce como comando | Instala un JDK (no solo el JRE) y agrega su carpeta `bin` a la variable `PATH` |
| `error: records are not supported` u otro error de versión | Usa JDK 17 o superior |
| `Error: Could not find or load main class Main` | Ejecuta `java -cp out Main` desde la carpeta `java/` después de compilar |
| Acentos o λ aparecen como `?` en la consola de Java | Ejecuta `chcp 65001` antes de correr el programa, o usa la consola del IDE |
| El programa parece detenido | Hay una gráfica abierta: ciérrala para continuar |
| `[ERROR] No se encontraron los resultados de ...` | Ejecuta primero las versiones de Python y Java (pasos 2 y 3) |
| `[ERROR] Python y Java no generaron las mismas distribuciones` | Usa los mismos valores de `tasas` en ambos `main` |
| `El parámetro lambda debe ser mayor que cero` | Revisa que `lam` y todos los valores de `tasas` sean positivos |

## Autor

- **Estudiante:** _Jostin Xavier Vasquez Calderón_
- **Asignatura:** Simulación – 5.º ciclo, Ingeniería en Computación
- **Universidad Nacional de Loja**, noviembre de 2026

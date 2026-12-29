# Práctica 09 – Método de aceptación-rechazo de Von Neumann en Python y Java

Generación de variables aleatorias que siguen una **distribución objetivo** a partir de una **distribución propuesta**, mediante el **método de aceptación-rechazo de Von Neumann**. Está implementada en **Python** y en **Java**, las dos con el patrón **MVC (Modelo – Vista – Controlador)**, y un script **compara los resultados** de ambos lenguajes.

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

Las dos versiones ejecutan tres partes:

| Parte | Objetivo f(x) | Propuesta g(x) | M | N | Eficiencia teórica | Origen |
|-------|---------------|----------------|---|---|--------------------|--------|
| **A** | `2x` | `1` (uniforme) | 2 | 1 000, 5 000 y 10 000 | 50 % | Algoritmo y tabla de la guía |
| **B** | `3x²` | `1` (uniforme) | 3 | 10 000 | 33.33 % | Actividad complementaria |
| **C** | `3x²` | `2x` | 1.5 | 10 000 | 66.67 % | Objetivo 6: influencia de la propuesta |

En cada simulación se obtienen:

- los candidatos **aceptados** y **rechazados**, y la **eficiencia** experimental frente a la teórica;
- la **media** y la **varianza** de los valores aceptados frente a las teóricas;
- una gráfica de la **curva con los puntos aceptados y rechazados**, y otra del **histograma de los aceptados** con la densidad objetivo;
- el **tiempo de ejecución**, que se usa en la comparación entre lenguajes.

La **Parte C** no está en la guía. Se agregó para cumplir el objetivo 6 («analizar cómo influye la elección de la distribución propuesta»). Usa la misma objetivo que la Parte B, pero con una propuesta más parecida a ella, `g(x) = 2x`, que se genera con la **Transformada Inversa** de la práctica 8 (`X = √U`).

## Fundamento teórico

Para generar X con densidad objetivo `f(x)` se usa una propuesta `g(x)`, fácil de generar, y una constante `M` tal que `f(x) ≤ M·g(x)` en todo el dominio:

```
1. Generar un candidato X que siga g(x)
2. Generar U ~ U(0,1)
3. Si U ≤ f(X) / (M·g(X))  → aceptar X
   Si no                   → rechazar X
```

Los valores aceptados siguen exactamente la distribución `f(x)`. Visto en la gráfica, el punto `(X, U·M·g(X))` cae uniformemente bajo la envolvente `M·g(x)`, y solo se aceptan los puntos que quedan **debajo de f(x)**.

| Concepto | Fórmula |
|----------|---------|
| Constante de aceptación | `M = max f(x)/g(x)` |
| Probabilidad de aceptar | `1 / M` |
| Eficiencia experimental | `E = (NA / NG) × 100` |
| Eficiencia teórica | `ET = (1 / M) × 100` |

Valores de cada caso:

| Caso | f(x) | g(x) | M | Criterio | ET | E[X] | Var[X] | F(x) |
|------|------|------|---|----------|----|------|--------|------|
| A | `2x` | `1` | 2 | `U ≤ X` | 50 % | 2/3 | 1/18 | `x²` |
| B | `3x²` | `1` | 3 | `U ≤ X²` | 33.33 % | 3/4 | 3/80 | `x³` |
| C | `3x²` | `2x` | 1.5 | `U ≤ X` | 66.67 % | 3/4 | 3/80 | `x³` |

En el caso C, `f(x)/g(x) = 3x²/2x = 1.5x`, cuyo máximo en [0,1] es 1.5. Por eso `R = 3X² / (1.5·2X) = X`.

## Estructura del proyecto

```
practica9/
├── README.md
├── requirements.txt                       # Dependencias de Python (versión Python y comparación)
├── .gitignore
│
├── python/                                # ── Versión Python (MVC) ──
│   ├── main.py                            # Punto de entrada y parámetros
│   ├── modelo/
│   │   ├── distribuciones.py              # Objetivos f(x) y propuestas g(x)
│   │   ├── aceptacion_rechazo.py          # Método de Von Neumann y su resultado
│   │   └── exportador.py                  # Exporta resumen.csv y aceptados.csv
│   ├── vista/
│   │   ├── vista_consola.py               # Salida en texto y tablas
│   │   └── vista_graficas.py              # Gráficas con Matplotlib
│   ├── controlador/
│   │   └── controlador_simulacion.py      # Flujo de las partes A, B y C, y medición de tiempos
│   └── resultados/                        # (se crea al ejecutar)
│
├── java/                                  # ── Versión Java (MVC) ──
│   ├── src/
│   │   ├── Main.java                      # Punto de entrada y parámetros
│   │   ├── modelo/
│   │   │   ├── DistribucionObjetivo.java
│   │   │   ├── DistribucionPropuesta.java
│   │   │   ├── MetodoAceptacionRechazo.java
│   │   │   ├── ResultadoAceptacionRechazo.java
│   │   │   ├── Estadisticas.java
│   │   │   └── ExportadorCSV.java
│   │   ├── vista/
│   │   │   ├── VistaConsola.java
│   │   │   ├── VistaGraficas.java         # Gráficas con Java2D (sin librerías externas)
│   │   │   └── Lienzo.java                # Motor de dibujo: ejes, barras, curvas, puntos, leyenda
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
    │ f, g, M, │      │ consola /  │
    │ algoritmo│      │ gráficas   │
    └──────────┘      └────────────┘
```

- **Modelo:** define las distribuciones, ejecuta el algoritmo y guarda los CSV. No imprime ni dibuja. Valida que `M ≥ max f(x)/g(x)`.
- **Vista:** solo muestra los resultados en consola y en gráficas.
- **Controlador:** arma los casos A, B y C, mide los tiempos y conecta el modelo con las vistas.

El método es **genérico**: recibe cualquier objetivo, propuesta y M. Para probar otra distribución basta con definirla en el modelo, sin tocar el algoritmo.

Las dos versiones tienen las mismas clases y métodos:

| Responsabilidad | Python | Java |
|-----------------|--------|------|
| Distribución objetivo | `DistribucionObjetivo` (dataclass) | `DistribucionObjetivo` (record) |
| Distribución propuesta | `DistribucionPropuesta` (dataclass) | `DistribucionPropuesta` (record) |
| Algoritmo de Von Neumann | `MetodoAceptacionRechazo.ejecutar(n)` | `MetodoAceptacionRechazo.ejecutar(n)` |
| Resultado (aceptados, eficiencia…) | `ResultadoAceptacionRechazo` | `ResultadoAceptacionRechazo` |
| Exportar CSV | `modelo/exportador.py` | `ExportadorCSV` |
| Consola | `VistaConsola` | `VistaConsola` |
| Gráficas | `VistaGraficas` (Matplotlib) | `VistaGraficas` + `Lienzo` (Java2D) |
| Flujo | `ControladorSimulacion` | `ControladorSimulacion` |

## Requisitos

| Herramienta | Versión | Para qué |
|-------------|---------|----------|
| [Python](https://www.python.org/downloads/) | 3.10 o superior | Versión Python y script de comparación |
| pip | incluido con Python | Instalar NumPy, Matplotlib y Pandas |
| [JDK](https://adoptium.net/) | 17 o superior | Compilar y ejecutar la versión Java |
| IDE (opcional) | VS Code, IntelliJ IDEA, Eclipse, NetBeans o Jupyter | Editar y ejecutar |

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

Descomprime `practica9.zip` (o clona el repositorio) y abre una terminal en la carpeta `practica9/`.

### Paso 1. Preparar Python (solo la primera vez)

**Windows (PowerShell / CMD):**

```bash
python -m venv venv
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

La consola muestra cada parte. Al final se abren **todas las gráficas a la vez**: ciérralas para terminar. Los resultados quedan en `python/resultados/`.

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

> En la consola de Windows, si los acentos, `²` o `≤` aparecen como `?`, ejecuta `chcp 65001` antes de `java -cp out Main`.

**Desde un IDE:**
- **IntelliJ IDEA:** *File → Open* → selecciona la carpeta `java/`. Si `src` no aparece en azul, haz clic derecho sobre ella → *Mark Directory as → Sources Root*. Elige un JDK 17 o superior y ejecuta `Main`.
- **VS Code:** instala *Extension Pack for Java*, abre la carpeta `java/` y pulsa *Run* sobre `Main.java`.
- En cualquier IDE, el directorio de trabajo debe ser la carpeta `java/`.

### Paso 4. Ejecutar la comparación

Desde la carpeta raíz `practica9/`, con el entorno virtual activo:

```bash
python comparacion/comparar.py
```

Los resultados quedan en `comparacion/resultados/`.

### Al terminar

```bash
deactivate      # sale del entorno virtual de Python
```

## Configuración

| Parámetro | Python (`python/main.py`) | Java (`java/src/Main.java`) | Por defecto | Descripción |
|-----------|---------------------------|-----------------------------|-------------|-------------|
| N de la Parte A | `valores_n` | 1.er argumento | `1000, 5000, 10000` | Candidatos de las tres simulaciones de la guía |
| N de las Partes B y C | `n_complementaria` | 2.º argumento | `10000` | Candidatos de la actividad complementaria y de la Parte C |
| Semilla | `semilla` | 3.er argumento | `None` / `null` | Un entero (`42` en Python, `42L` en Java) da resultados repetibles |
| Mostrar gráficas | `mostrar_graficas` | 4.º argumento | `True` / `true` | `False` / `false` solo guarda las imágenes |

> Si cambias los valores de N, usa **los mismos en las dos versiones**; si no, la comparación muestra un error.

Para probar **otra distribución**, agrégala en `modelo/distribuciones.py` (Python) o en `DistribucionObjetivo` y `DistribucionPropuesta` (Java), y créala en el controlador con su M. Si la M es demasiado pequeña, el modelo lo detecta y muestra un error.

## Resultados generados

**`python/resultados/` y `java/resultados/`** (los mismos archivos en ambos):

| Archivo | Contenido |
|---------|-----------|
| `A_puntos_N1000.png`, `A_puntos_N5000.png`, `A_puntos_N10000.png` | Curva f(x), envolvente M·g(x) y puntos aceptados (verde) y rechazados (rojo) |
| `A_histograma_N1000.png`, `A_histograma_N5000.png`, `A_histograma_N10000.png` | Histograma de aceptados con la densidad f(x) = 2x |
| `A_eficiencia_vs_N.png` | Eficiencia experimental para cada N frente al 50 % teórico |
| `B_puntos.png`, `B_histograma.png` | Lo mismo para f(x) = 3x² con propuesta uniforme |
| `C_puntos.png`, `C_histograma.png` | Lo mismo para f(x) = 3x² con propuesta g(x) = 2x |
| `resumen.csv` | Una fila por simulación: aceptados, rechazados, eficiencias, medias, varianzas y tiempo |
| `aceptados.csv` | Valores aceptados de cada simulación (columnas `id`, `valor`) |

Ejemplo de la **tabla de la guía** (versión Python, sin semilla):

| Número de candidatos | Aceptados | Rechazados | Eficiencia | Eficiencia teórica |
|---|---|---|---|---|
| 1 000 | 502 | 498 | 50.20 % | 50 % |
| 5 000 | 2 526 | 2 474 | 50.52 % | 50 % |
| 10 000 | 4 953 | 5 047 | 49.53 % | 50 % |

Influencia de la propuesta (N = 10 000):

| Caso | Objetivo | Propuesta | M | Eficiencia | Teórica |
|---|---|---|---|---|---|
| A | 2x | 1 | 2 | 49.53 % | 50.00 % |
| B | 3x² | 1 | 3 | 33.52 % | 33.33 % |
| C | 3x² | 2x | 1.5 | 66.32 % | 66.67 % |

**Observaciones:**
- La eficiencia experimental oscila alrededor de `100/M`. La desviación esperada es `√(p(1-p)/N)`, unos ±1.6 puntos con N = 1000 y ±0.5 con N = 10 000. Por eso la precisión mejora al aumentar N, aunque en una sola corrida un N mayor no siempre queda más cerca.
- En las gráficas de puntos, la zona roja (rechazos) es el área entre `f(x)` y `M·g(x)`. En el caso C la envolvente `1.5·2x` se ajusta mucho mejor a `3x²` que la recta `y = 3`, así que la zona roja es más pequeña y la eficiencia se duplica respecto al caso B.

## Comparación Python vs Java

### Qué se compara

1. **Eficiencia:** aceptados y eficiencia experimental de cada lenguaje frente a la teórica `100/M`.
2. **Estadísticas:** media y varianza de los valores aceptados frente a las teóricas.
3. **Bondad de ajuste:** prueba de **Kolmogorov-Smirnov (KS)** con α = 0.05.
   - Valores aceptados contra la acumulada objetivo, `F(x) = x²` o `x³`. H0: siguen f(x).
   - Valores aceptados de Python contra los de Java. H0: provienen de la misma distribución.
   - Se acepta H0 cuando `D < D crítico`, con `D crítico = 1.36/√n` para una muestra y `1.36·√((n+m)/(n·m))` para dos.
4. **Rendimiento:** tiempo de una ejecución completa del algoritmo. Se reporta la **mediana de 30 repeticiones**.

Archivos en `comparacion/resultados/`:

| Archivo | Contenido |
|---------|-----------|
| `comparacion_eficiencia.png` | Eficiencia de Python y Java con la línea teórica |
| `comparacion_histogramas.png` | Histogramas de aceptados de ambos lenguajes con la densidad objetivo |
| `comparacion_tiempos.png` | Tiempo de ejecución por lenguaje |
| `comparacion.csv` | Tabla completa: eficiencias, estadísticas, tiempos y pruebas KS |

### Ejemplo de resultados

| Simulación | E teórica | E Python | E Java | Tiempo Python (ms) | Tiempo Java (ms) |
|---|---|---|---|---|---|
| A, N = 1 000 | 50.00 % | 50.20 % | 50.00 % | 0.015 | 0.115 |
| A, N = 5 000 | 50.00 % | 50.52 % | 49.50 % | 0.043 | 0.503 |
| A, N = 10 000 | 50.00 % | 49.53 % | 48.95 % | 0.066 | 0.465 |
| B, N = 10 000 | 33.33 % | 33.52 % | 33.39 % | 0.076 | 0.532 |
| C, N = 10 000 | 66.67 % | 66.32 % | 67.49 % | 0.077 | 1.218 |

### Diferencias entre las implementaciones

| Aspecto | Python | Java |
|---------|--------|------|
| Generador de números | `numpy.random.default_rng` → **PCG64** | `java.util.Random` → **congruencial lineal de 48 bits** |
| Estilo del algoritmo | **Vectorizado**: genera los N candidatos y aplica el criterio a todo el arreglo a la vez | **Bucle `for`**, candidato por candidato, como en el pseudocódigo |
| Distribuciones | `dataclass` con funciones `lambda` | `record` con `DoubleUnaryOperator` |
| Tipado | Dinámico | Estático |
| Gráficas | Matplotlib (librería externa) | Java2D (incluido en el JDK) |
| Ejecución | Interpretado (`python main.py`) | Compilado a bytecode (`javac` + `java`) |

### Cómo interpretar los resultados

- **Los dos lenguajes implementan correctamente el método.** Las eficiencias quedan cerca de `100/M`, las medias y varianzas cerca de las teóricas, y la prueba KS acepta H0 en casi todos los casos.
- **Un rechazo ocasional de H0 es normal.** Con α = 0.05 se espera rechazar alrededor del 5 % de las pruebas aunque todo esté bien (error tipo I). En 30 ejecuciones completas de prueba hubo unos 20 rechazos en 450 pruebas (≈ 4–5 %). Además, repitiendo 2 000 veces la simulación en Java, el promedio de las medias fue 0.6663, frente al teórico de 0.6667: no hay sesgo.
- **La misma semilla no produce los mismos números** en Python y Java, porque usan generadores distintos. Por eso se comparan las distribuciones y no valor por valor.
- **¿Por qué Python sale más rápido?** NumPy evalúa los N candidatos de una vez en código C compilado. Java recorre un bucle y llama a funciones `lambda` por cada candidato, y su compilador JIT aún no termina de optimizarlo con 30 repeticiones. Si la versión Python usara un bucle `for` como el pseudocódigo, sería bastante más lenta que Java.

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
| Acentos, `²` o `≤` aparecen como `?` en la consola de Java | Ejecuta `chcp 65001` antes de correr el programa, o usa la consola del IDE |
| `M = ... es muy pequeña` | La constante no cubre a f(x): usa `M ≥ max f(x)/g(x)` |
| El programa no termina | Hay gráficas abiertas: ciérralas |
| `[ERROR] No se encontraron los resultados de ...` | Ejecuta primero las versiones de Python y Java (pasos 2 y 3) |
| `[ERROR] Python y Java no ejecutaron las mismas simulaciones` | Usa los mismos valores de N en ambos `main` |

## Autor

- **Estudiante:** _Jostin Xavier Vasquez Calderón_
- **Asignatura:** Simulación – 5.º ciclo, Ingeniería en Computación
- **Universidad Nacional de Loja**, noviembre de 2026

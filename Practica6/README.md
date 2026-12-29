# Práctica 06 - Validación de números pseudoaleatorios en Python y Java

Se generan números con un Generador Congruencial Lineal (LCG) y se comprueba si siguen
una distribución uniforme U(0, 1) con dos pruebas: **Chi-cuadrado** y **Kolmogorov-Smirnov (KS)**.
También se estima π por Monte Carlo con el mismo generador. Todo está hecho en Python y en Java,
con el patrón **MVC (Modelo - Vista - Controlador)**.

El informe completo está en [`APE6_Simulacion.pdf`](APE6_Simulacion.pdf).

## Generadores que se comparan

Fórmula: `X(n+1) = (a · X(n) + c) mod m`

| Configuración | Semilla | a | c | m |
|---------------|---------|---|---|---|
| `buena` | 12345 | 1664525 | 1013904223 | 2^32 |
| `deficiente` | 7 | 13 | 0 | 64 |

La configuración deficiente repite los mismos 16 valores, por eso sirve para ver cómo
reaccionan las pruebas ante un mal generador.

Cada una se prueba con N = 1 000, 10 000, 100 000 y 1 000 000, un nivel de significancia de 0.05
y 10 intervalos en Chi-cuadrado.

## Estructura

```
Practica6/
├── APE6_Simulacion.pdf         # informe de la práctica
├── comparar_resultados.py      # compara los resultados de Python y Java
├── practica06_python/          # versión Python: modelo, vista, controlador y main.py
├── practica06_java/            # versión Java: src/ con las mismas capas y Main.java
├── resultados_*.csv            # Chi-cuadrado y KS de cada lenguaje
├── secuencia_*.csv             # primeros 20 números de cada configuración
├── pi_*.csv                    # estimación de π de cada lenguaje
├── tabla_comparativa.csv       # Python y Java lado a lado
└── tabla_seccion6_pi.csv       # tabla de π que pide la guía
```

El detalle de las clases está en el README de cada versión:
[Python](practica06_python/README.md) y [Java](practica06_java/README.md).

## Requisitos

- Python 3 con Matplotlib (`pip install matplotlib`)
- JDK 17 o superior. La versión Java no usa librerías externas.

## Cómo ejecutar

Los pasos parten de la carpeta `Practica6/` y van en este orden, porque la comparación
lee los archivos que generan los dos programas.

```bash
# 1) Python
cd practica06_python
python3 main.py

# 2) Java
cd ../practica06_java
javac -d bin src/Main.java src/modelo/*.java src/vista/*.java src/controlador/*.java
java -cp bin Main

# 3) Comparación
cd ..
python3 comparar_resultados.py practica06_python/resultados practica06_java/resultados
```

Cada programa guarda sus CSV y gráficos en su propia carpeta `resultados/`. La comparación
actualiza `tabla_comparativa.csv` y `tabla_seccion6_pi.csv`.

Como la semilla es fija, los números y los estadísticos salen siempre iguales. Solo cambian los tiempos.

## Resultados

Python y Java generan la misma secuencia y los mismos estadísticos.

| Configuración | N | Chi-cuadrado | p | D (KS) | p | Decisión sobre H0 |
|---|---|---|---|---|---|---|
| buena | 1 000 | 4.1200 | 0.9033 | 0.028642 | 0.3800 | No se rechaza |
| buena | 10 000 | 14.1600 | 0.1167 | 0.005960 | 0.8686 | No se rechaza |
| buena | 100 000 | 9.1600 | 0.4226 | 0.002073 | 0.7829 | No se rechaza |
| buena | 1 000 000 | 16.0227 | 0.0664 | 0.000944 | 0.3346 | No se rechaza |
| deficiente | 1 000 | 93.8000 | < 0.0001 | 0.046875 | 0.0239 | Se rechaza |
| deficiente | 10 000 | 937.5000 | < 0.0001 | 0.046875 | < 0.0001 | Se rechaza |
| deficiente | 100 000 | 9375.0000 | < 0.0001 | 0.046875 | < 0.0001 | Se rechaza |
| deficiente | 1 000 000 | 93750.0000 | < 0.0001 | 0.046875 | < 0.0001 | Se rechaza |

H0 es la hipótesis de que los números siguen una distribución U(0, 1). Se rechaza si al menos
una de las dos pruebas da un valor p menor que 0.05.

Estimación de π con la configuración `buena`:

| N | π estimado | Error |
|---|---|---|
| 1 000 | 3.172000 | 0.030407 |
| 10 000 | 3.158800 | 0.017207 |
| 100 000 | 3.141080 | 0.000513 |
| 1 000 000 | 3.142656 | 0.001063 |

## Autor

- **Estudiante:** Jostin Xavier Vasquez Calderón
- **Asignatura:** Simulación, 5.º ciclo A
- **Docente:** José O. Guamán Q.
- Carrera de Computación, Universidad Nacional de Loja

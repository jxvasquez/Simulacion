# Práctica 07 – Estimación de π mediante Monte Carlo (MVC, Python y Java)

## Estructura (patrón MVC)
```
montecarlo_pi/
├── python/
│   ├── model/        generador_lcg.py, montecarlo.py   -> lógica y datos
│   ├── view/         vista_consola.py, graficos.py      -> presentación
│   ├── controller/   controlador.py                     -> coordina modelo y vista
│   └── main.py
└── java/src/montecarlo/
    ├── model/        GeneradorLCG, ExperimentoMonteCarlo, ResultadoExperimento
    ├── view/         VistaConsola
    ├── controller/   ControladorMonteCarlo
    └── Main.java
```

## Generador pseudoaleatorio
Ambos lenguajes usan el mismo LCG: `X(n+1) = (1664525·X(n) + 1013904223) mod 2^32`,
semilla por defecto 12345. Con la misma semilla, Python y Java generan **exactamente
la misma secuencia**, como pide la guía.

## Cómo ejecutar
1. Java (primero, genera `resultados_java.csv`):
   ```
   cd java
   javac -d out $(find src -name "*.java")      # en Windows: javac -d out src/montecarlo/*.java src/montecarlo/*/*.java
   java -cp out montecarlo.Main                 # opcional: java -cp out montecarlo.Main 999
   ```
2. Python (ejecuta y compara con Java):
   ```
   cd python
   python3 -m venv .venv
   source .venv/bin/activate
   pip install numpy pandas matplotlib
   python main.py --comparar                    # opcional: --semilla 999
   ```

## Archivos que se generan
- `resultados_python.csv`, `resultados_java.csv`
- `comparacion_python_java.csv`: tabla comparativa para el informe
- `puntos_montecarlo.png`: puntos dentro/fuera del círculo
- `error_vs_n.png`: error absoluto vs N (con la referencia 1/√N)
- `tiempos_python_java.png`: tiempos de ejecución

## Nota sobre los tiempos
Java hace una corrida de "calentamiento" antes de medir, para que el compilador JIT
no penalice la primera medición. Los tiempos cambian en cada ejecución y en cada equipo;
las estimaciones de π no cambian mientras uses la misma semilla.

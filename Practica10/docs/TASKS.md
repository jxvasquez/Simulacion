# Verificación técnica

Los criterios técnicos y sus identificadores se detallan en la especificación. [Requerimientos](SPEC.md)

## Comprobaciones

| Requisito | Verificación |
|---|---|
| 10 000 muestras por distribución con semilla fija y parámetros justificados | CA-02, CA-03 y CA-17. [Prueba de integración](../tests/integration/test_academic_run.py) · [Parámetros](matematica/README.md) |
| Media, varianza y desviación estándar experimentales y teóricas | CA-06 y CA-07. [Pruebas de los modelos](../tests/distributions/) · [Pruebas estadísticas](../tests/stats/test_engine.py) |
| Un gráfico por distribución con histograma, densidad o masa y ambas medias | CA-08. [Pruebas de gráficos](../tests/plots/test_distribution_plot.py) |
| Tabla de la guía con media y varianza para las nueve distribuciones | CA-09. [Pruebas de comparación](../tests/services/test_comparison.py) |
| Tasas de aceptación, conteos y comparación con $1/M$ y con el 50 % | CA-10, CA-11 y CA-17. [Pruebas de muestreo](../tests/sampling/test_acceptance_rejection.py) · [Prueba de integración](../tests/integration/test_academic_run.py) |
| Análisis del efecto del tamaño de muestra | CA-12. [Pruebas de convergencia](../tests/services/test_convergence.py) |
| Exportación de CSV y PNG | CA-13. [Pruebas de exportación](../tests/services/test_export.py) |
| Interfaz de escritorio con cinco secciones | CA-14. [Pruebas de interfaz](../tests/ui/) · [Pruebas de humo](../tests/test_smoke.py) |
| Fórmulas y aplicaciones en Computación | [Fundamentos matemáticos](matematica/README.md) · [Pruebas de aplicaciones](../tests/ui/test_applications.py) |

## Pendientes académicos y de plataforma

- Confirmar con el docente la interpretación del método de la corrida y el tratamiento del 50 %. [Interpretaciones de la guía](SPEC.md#7-ambigüedades-de-la-guía-y-propuesta)
- Verificar el arranque y las pruebas en Windows. La matriz de GitHub Actions está configurada para Ubuntu y Windows con Python 3.11, 3.12 y 3.13. [Flujo de CI](../.github/workflows/ci.yml)

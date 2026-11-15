"""
MODELO - Experimento Monte Carlo para estimar π

Se generan N puntos (x, y) uniformes en el cuadrado [0,1) x [0,1).
Un punto está dentro del cuarto de círculo de radio 1 si x² + y² <= 1.
    π ≈ 4 · (Nc / N)
"""
import math
import time
from dataclasses import dataclass

from model.generador_lcg import GeneradorLCG


@dataclass
class ResultadoExperimento:
    n: int
    dentro: int
    pi_estimado: float
    error_absoluto: float
    tiempo_seg: float


class ExperimentoMonteCarlo:

    def __init__(self, semilla: int = 12345):
        self.semilla = semilla

    def estimar_pi(self, n: int, guardar_puntos: int = 0):
        """
        Ejecuta el experimento con n puntos.
        guardar_puntos: cuántos puntos guardar para graficar (0 = ninguno).
        Devuelve (ResultadoExperimento, lista_de_puntos).
        """
        gen = GeneradorLCG(self.semilla)   # misma semilla en cada corrida
        dentro = 0
        puntos = []

        inicio = time.perf_counter()
        for i in range(n):
            x = gen.siguiente()
            y = gen.siguiente()
            adentro = x * x + y * y <= 1.0
            if adentro:
                dentro += 1
            if i < guardar_puntos:
                puntos.append((x, y, adentro))
        tiempo = time.perf_counter() - inicio

        pi_est = 4.0 * dentro / n
        resultado = ResultadoExperimento(
            n=n,
            dentro=dentro,
            pi_estimado=pi_est,
            error_absoluto=abs(pi_est - math.pi),
            tiempo_seg=tiempo,
        )
        return resultado, puntos

"""
MODELO - Método de aceptación-rechazo de Von Neumann.

Algoritmo (guía, sección 5):
    REPETIR N VECES:
        Generar X según la propuesta g(x)
        Generar U ~ U(0,1)
        R = f(X) / (M · g(X))
        SI U <= R: aceptar X     SI NO: rechazar X
    Eficiencia E = aceptados / N · 100       Eficiencia teórica ET = 100 / M

El modelo no imprime ni dibuja: solo calcula y devuelve datos.
"""
from dataclasses import dataclass

import numpy as np


@dataclass
class ResultadoAceptacionRechazo:
    n: int                   # candidatos generados (NG)
    M: float                 # constante de aceptación
    x: np.ndarray            # candidatos X
    u: np.ndarray            # uniformes U usados en el criterio
    altura: np.ndarray       # U · M · g(X): altura de cada punto bajo la envolvente
    aceptado: np.ndarray     # True si el candidato fue aceptado

    @property
    def aceptados(self):
        return int(np.sum(self.aceptado))

    @property
    def rechazados(self):
        return self.n - self.aceptados

    @property
    def eficiencia(self):
        """E = (NA / NG) · 100"""
        return self.aceptados / self.n * 100

    @property
    def eficiencia_teorica(self):
        """ET = (1 / M) · 100"""
        return 100 / self.M

    @property
    def muestra(self):
        """Valores aceptados: siguen la distribución objetivo f(x)."""
        return self.x[self.aceptado]


class MetodoAceptacionRechazo:

    def __init__(self, objetivo, propuesta, M, rng):
        self.objetivo = objetivo
        self.propuesta = propuesta
        self.M = M
        self.rng = rng
        self._validar_M()

    def _validar_M(self):
        """M debe cumplir f(x) <= M·g(x) en todo [0, 1], es decir M >= max f(x)/g(x)."""
        if self.M <= 0:
            raise ValueError("La constante M debe ser mayor que cero")
        x = np.linspace(1e-6, 1, 10001)
        cociente_max = np.max(self.objetivo.f(x) / self.propuesta.g(x))
        if self.M < cociente_max - 1e-9:
            raise ValueError(f"M = {self.M} es muy pequeña: max f(x)/g(x) = {cociente_max:.4f}")

    def ejecutar(self, n):
        if n <= 0:
            raise ValueError("N debe ser mayor que cero")
        x = self.propuesta.generar(self.rng, n)       # 5.1 candidatos X ~ g(x)
        u = self.rng.random(n)                         # 5.2 U ~ U(0,1)
        fx = self.objetivo.f(x)                        # 5.3 f(X)
        gx = self.propuesta.g(x)                       # 5.4 g(X)
        with np.errstate(divide="ignore", invalid="ignore"):
            r = np.where(gx > 0, fx / (self.M * gx), 0.0)   # 5.5 R = f(X) / (M·g(X))
        aceptado = u <= r                              # 5.6 criterio de aceptación
        return ResultadoAceptacionRechazo(n, self.M, x, u, u * self.M * gx, aceptado)

    def densidad_objetivo(self, x):
        return self.objetivo.f(x)

    def envolvente(self, x):
        """M · g(x): la curva que cubre a f(x)."""
        return self.M * self.propuesta.g(x)

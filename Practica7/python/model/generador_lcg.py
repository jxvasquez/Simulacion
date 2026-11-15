"""
MODELO - Generador de números pseudoaleatorios
Generador Congruencial Lineal (LCG):  X(n+1) = (a * X(n) + c) mod m

Se usan los mismos parámetros que en la versión Java (Numerical Recipes),
por eso ambos programas producen EXACTAMENTE la misma secuencia
cuando se usa la misma semilla.
"""


class GeneradorLCG:
    A = 1664525
    C = 1013904223
    M = 2 ** 32

    def __init__(self, semilla: int = 12345):
        self.semilla = semilla
        self.x = semilla % self.M

    def siguiente(self) -> float:
        """Devuelve un número uniforme en [0, 1)."""
        self.x = (self.A * self.x + self.C) % self.M
        return self.x / self.M

    def reiniciar(self):
        self.x = self.semilla % self.M

"""
MODELO - Distribuciones usadas en el método de aceptación-rechazo.

  Objetivo  f(x): la distribución que queremos generar.
  Propuesta g(x): una distribución fácil de generar que "cubre" a f(x).

Cada distribución se define con sus funciones (densidad, acumulada, generador)
y sus valores teóricos, para poder compararlos con los resultados experimentales.
"""
from dataclasses import dataclass
from typing import Callable

import numpy as np


@dataclass(frozen=True)
class DistribucionObjetivo:
    nombre: str          # texto para mostrar, ej. "f(x) = 2x"
    f: Callable          # densidad f(x)
    F: Callable          # acumulada F(x) (se usa en la prueba KS de la comparación)
    media: float         # media teórica
    varianza: float      # varianza teórica


@dataclass(frozen=True)
class DistribucionPropuesta:
    nombre: str          # texto para mostrar, ej. "g(x) = 1"
    g: Callable          # densidad g(x)
    generar: Callable    # generar(rng, n) -> n candidatos que siguen g(x)


# ---------------------------------------------------------------------
# Distribuciones objetivo
# ---------------------------------------------------------------------
def objetivo_lineal():
    """f(x) = 2x en [0, 1].  F(x) = x²,  E[X] = 2/3,  Var[X] = 1/18."""
    return DistribucionObjetivo(
        nombre="f(x) = 2x",
        f=lambda x: 2 * x,
        F=lambda x: np.clip(x, 0, 1) ** 2,
        media=2 / 3,
        varianza=1 / 18,
    )


def objetivo_cuadratico():
    """f(x) = 3x² en [0, 1].  F(x) = x³,  E[X] = 3/4,  Var[X] = 3/80."""
    return DistribucionObjetivo(
        nombre="f(x) = 3x²",
        f=lambda x: 3 * x ** 2,
        F=lambda x: np.clip(x, 0, 1) ** 3,
        media=3 / 4,
        varianza=3 / 80,
    )


# ---------------------------------------------------------------------
# Distribuciones propuestas
# ---------------------------------------------------------------------
def propuesta_uniforme():
    """g(x) = 1 en [0, 1]: la propuesta de la guía."""
    return DistribucionPropuesta(
        nombre="g(x) = 1",
        g=lambda x: np.ones_like(x),
        generar=lambda rng, n: rng.random(n),
    )


def propuesta_lineal():
    """g(x) = 2x en [0, 1], generada con Transformada Inversa (práctica 8): X = √U."""
    return DistribucionPropuesta(
        nombre="g(x) = 2x",
        g=lambda x: 2 * x,
        generar=lambda rng, n: np.sqrt(rng.random(n)),
    )

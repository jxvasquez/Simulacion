"""
MODELO
------
Contiene toda la lógica matemática de la práctica:
  - Generación de números uniformes U(0,1)
  - Método de la Transformada Inversa para la distribución exponencial
  - Densidad teórica f(x) = λ e^(-λx)
  - Cálculo de estadísticas experimentales, teóricas y errores porcentuales

El modelo NO imprime nada ni dibuja nada: solo calcula y devuelve datos.
"""
import numpy as np


class GeneradorUniforme:
    """Algoritmo 1: Generar_Uniformes."""

    def __init__(self, n=10000, semilla=None):
        if n <= 0:
            raise ValueError("N debe ser mayor que cero")
        self.n = n
        self.rng = np.random.default_rng(semilla)
        self.muestra = None

    def generar(self):
        # Vector U de tamaño N con valores en [0, 1)
        self.muestra = self.rng.random(self.n)
        return self.muestra

    def estadisticas(self):
        if self.muestra is None:
            raise RuntimeError("Primero debe generar la muestra uniforme")
        media_exp = float(np.mean(self.muestra))
        var_exp = float(np.var(self.muestra))
        media_teo = 0.5          # (a + b) / 2
        var_teo = 1 / 12         # (b - a)^2 / 12
        return {
            "media_teorica": media_teo,
            "media_experimental": media_exp,
            "varianza_teorica": var_teo,
            "varianza_experimental": var_exp,
            "error_media_%": abs(media_exp - media_teo) / media_teo * 100,
            "error_varianza_%": abs(var_exp - var_teo) / var_teo * 100,
        }


class TransformadaInversaExponencial:
    """Algoritmos 2, 3 y 4: Transformada Inversa, densidad teórica y estadísticas."""

    def __init__(self, lam):
        # Verificar que lambda > 0
        if lam <= 0:
            raise ValueError("El parámetro lambda debe ser mayor que cero")
        self.lam = lam
        self.muestra = None

    def transformar(self, u):
        """X = -ln(1 - U) / λ"""
        u = np.asarray(u)
        self.muestra = -np.log(1 - u) / self.lam
        return self.muestra

    def densidad_teorica(self, x):
        """f(x) = λ e^(-λx)"""
        return self.lam * np.exp(-self.lam * x)

    def media_teorica(self):
        return 1 / self.lam

    def varianza_teorica(self):
        return 1 / self.lam ** 2

    def estadisticas(self):
        if self.muestra is None:
            raise RuntimeError("Primero debe aplicar la transformada inversa")

        media_exp = float(np.mean(self.muestra))
        var_exp = float(np.var(self.muestra))
        media_teo = self.media_teorica()
        var_teo = self.varianza_teorica()

        return {
            "lambda": self.lam,
            "media_teorica": media_teo,
            "media_experimental": media_exp,
            "varianza_teorica": var_teo,
            "varianza_experimental": var_exp,
            "error_media_%": abs(media_exp - media_teo) / media_teo * 100,
            "error_varianza_%": abs(var_exp - var_teo) / var_teo * 100,
        }

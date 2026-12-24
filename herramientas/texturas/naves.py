"""Los platillos de la invasión: texturas de los cascos redondos (los que dibuja client/Torno.java) y un visor para verlos.
Los perfiles se leen de client/Naves.java, así que el dibujo siempre cae en su sitio.
    python3 naves.py             guarda las texturas
    python3 naves.py ver x.png   además, una hoja con todas las naves
"""
import math
import os
import re
import sys

import numpy as np
from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(AQUI, '../../defensa/src/main/java/com/voltaje/defensa/client/Naves.java')
SALIDA = os.path.join(AQUI, '../../defensa/src/main/resources/assets/voltaje_defensa/textures/entity/nave')
PARED = 0.45
TAU = 2 * math.pi


def leer():
    s = open(JAVA, encoding='utf-8').read()
    out = {}
    for n, g, v, p in re.findall(r'new Torno\("(\w+)", (\d+), (\d+),([^;]*)\);', s):
        k = [float(x) for x in re.findall(r'-?[\d.]+(?=f)', p)]
        out[n] = (int(g), int(v), list(zip(k[::2], k[1::2])))
    return out


FORMAS = leer()


def rampa(*hs):
    return np.array([[int(h[i:i + 2], 16) for i in (1, 3, 5)] for h in hs], float)


ALIEN = rampa('#050709', '#0b0f12', '#13191d', '#1c252a', '#27333a', '#35444c', '#465961', '#5d747b', '#7d979c', '#a6bfc1')
VIOLETA = rampa('#08060d', '#120d1b', '#1d162b', '#2a203e', '#392c54', '#4b3b6c', '#624f88', '#7f6aa6', '#a08dc4', '#c6b8e0')
CLARO = rampa('#2a3036', '#414a52', '#5a6670', '#76848f', '#93a2ad', '#adbbc5', '#c4d0d8', '#d8e1e7', '#e9eff3', '#f8fbfd')
OSCURO = rampa('#07090b', '#0e1215', '#161b20', '#1f262c', '#2a333a', '#37424b', '#48545e', '#5d6a75', '#788690', '#9aa7b0')
VERDE, VERDE2, AZUL, AZUL2, AMBAR = (np.array(x, float) for x in ((40, 255, 90), (190, 255, 200), (40, 170, 255), (200, 240, 255), (255, 170, 40)))


def azar(*k):
    """Ruido fijo entre 0 y 1 para matrices de enteros."""
    h = np.zeros(np.broadcast(*k).shape, np.uint64) + np.uint64(1469598103934665603)
    for x in k:
        h = (h ^ (np.asarray(x).astype(np.int64).astype(np.uint64) & np.uint64(0xFFFFFFFF))) * np.uint64(1099511628211)
        h ^= h >> np.uint64(29)
    return (h % np.uint64(100003)).astype(float) / 100003


class Lienzo:
    """Una textura con sus tres zonas: arriba, abajo y la tira de los lados. Cada píxel sabe dónde cae en la nave."""

    def __init__(self, nombre, d):
        self.nombre, self.d = nombre, d
        self.gajos, self.vueltas, self.perfil = FORMAS[nombre]
        P = self.perfil
        self.R = max(r for r, _ in P)
        self.y0, self.y1 = min(y for _, y in P), max(y for _, y in P)
        self.D = round(2 * self.R * d)
        self.S = max(2, round((self.y1 - self.y0) * d))
        self.D = max(8, round(self.S * 2 * self.R / (self.y1 - self.y0))) if self.S > 2 else self.D
        W, H = 2 * self.D, self.D + self.S
        v, u = np.mgrid[0:H, 0:W]
        self.zona = np.where(v >= self.D, 2, np.where(u >= self.D, 1, 0))
        x = ((u % self.D) + 0.5) / self.D * 2 * self.R - self.R
        z = (v + 0.5) / self.D * 2 * self.R - self.R
        plano = self.zona < 2
        self.r = np.where(plano, np.hypot(x, z), 0)
        self.a = np.where(plano, np.arctan2(z, x) % TAU, (u + 0.5) / W * TAU / self.vueltas)
        self.y = np.where(plano, 0, self.y1 - (v - self.D + 0.5) / self.S * (self.y1 - self.y0))
        self.u, self.v = u, v
        self.k = np.full((H, W), 4.0)     # escalón de la rampa
        self.ramp = np.zeros((H, W), int)  # qué rampa
        self.luz = np.zeros((H, W, 3))
        self.alfa = np.full((H, W), 255.0)
        self.px = 1 / d

    def bandas(self):
        """Las bandas del perfil: (zona, desde, hasta) en radio, o en altura las de los lados."""
        out = []
        for (r0, y0), (r1, y1) in zip(self.perfil, self.perfil[1:]):
            l = math.hypot(r1 - r0, y1 - y0)
            ny = (r1 - r0) / l
            if abs(ny) >= PARED:
                out.append((0 if ny > 0 else 1, min(r0, r1), max(r0, r1), abs(ny)))
            else:
                out.append((2, min(y0, y1), max(y0, y1), 0))
        return out

    def chapas(self, base, juntas=(8,), semilla=0, grano=0.5, franja=1.0):
        """Chapas con sus juntas, bordes con luz y sombra, y algún remache. juntas: cuántas por vuelta en cada banda."""
        self.k[:] = base
        for i, (zona, d0, d1, ny) in enumerate(self.bandas()):
            en = (self.zona == zona) & ((self.r if zona < 2 else self.y) >= d0) & ((self.r if zona < 2 else self.y) < d1)
            if not en.any():
                continue
            n = juntas[i % len(juntas)]
            t = self.r if zona < 2 else self.y
            a = self.a * n / TAU + (0.5 if i % 2 else 0)
            chapa = np.floor(a).astype(int) % max(n, 1)
            tono = np.round((azar(chapa, np.full_like(chapa, i), np.full_like(chapa, semilla)) - 0.5) * 2.4 * franja)
            k = base + tono + (azar(self.u, self.v, np.full_like(self.u, semilla + 7)) - 0.5) * 2 * grano
            ancho = d1 - d0
            if zona < 2 and ancho > 3.2 * self.px:
                largo = np.maximum(self.r, 0.05) * TAU / n
                lado = (a % 1) * largo
                k = np.where(lado < self.px, base - 2.6, np.where(lado < 2 * self.px, k + 1.1, k))
                rem = (np.abs(lado - 2.6 * self.px) < 0.55 * self.px) & ((np.abs(t - d0 - 2.6 * self.px) < 0.55 * self.px) | (np.abs(d1 - t - 2.6 * self.px) < 0.55 * self.px))
                k = np.where(rem & (ancho > 7 * self.px), base + 3.4, k)
            borde = d1 - t if zona == 0 else t - d0 if zona == 1 else d1 - t
            otro = t - d0 if zona == 0 else d1 - t if zona == 1 else t - d0
            k = np.where(borde < self.px, base + 2.4, np.where(otro < self.px, base - 2.2, k))
            self.k = np.where(en, k, self.k)
        return self

    def donde(self, zona, d0, d1):
        t = self.r if zona < 2 else self.y
        return (self.zona == zona) & (t >= d0) & (t < d1)

    def tinta(self, mascara, rampa=None, k=None, mas=None):
        if rampa is not None:
            self.ramp = np.where(mascara, rampa, self.ramp)
        if k is not None:
            self.k = np.where(mascara, k, self.k)
        if mas is not None:
            self.k = np.where(mascara, self.k + mas, self.k)

    def enciende(self, mascara, color, f=1.0):
        c = np.asarray(color, float) * f
        self.luz = np.where(mascara[..., None], np.maximum(self.luz, c), self.luz)

    def rayas(self, zona, d0, d1, n, ancho, fase=0.0):
        """n rayas hacia fuera, de ancho en bloques."""
        a = ((self.a * n / TAU + fase + 0.5) % 1 - 0.5) * TAU / n
        r = np.maximum(self.r, 0.05) if zona < 2 else self.R
        return self.donde(zona, d0, d1) & (np.abs(a) * r < ancho / 2)

    def ventanas(self, zona, d0, d1, n, lleno=0.6, fase=0.0):
        a = (self.a * n / TAU + fase) % 1
        return self.donde(zona, d0, d1) & (a < lleno)

    def imagen(self, rampas):
        k = np.clip(np.round(self.k), 0, 9).astype(int)
        c = np.zeros(k.shape + (3,))
        for i, r in enumerate(rampas):
            c = np.where((self.ramp == i)[..., None], r[k], c)
        fuerte = self.luz.max(-1, keepdims=True) / 255
        c = c * (1 - 0.85 * fuerte) + self.luz * 0.85
        return np.dstack([np.clip(c, 0, 255), self.alfa]).astype(np.uint8), np.dstack([np.clip(self.luz, 0, 255), np.full(k.shape, 255.0)]).astype(np.uint8)

    def guardar(self, rampas):
        os.makedirs(SALIDA, exist_ok=True)
        piel, brillo = self.imagen(rampas)
        Image.fromarray(piel).save(f'{SALIDA}/{self.nombre}.png')
        if self.luz.any():
            Image.fromarray(brillo).convert('RGB').save(f'{SALIDA}/{self.nombre}_brillo.png')


def cupula(nombre, d, tinte, alfa, marco, dentro=False):
    """Cristal: casi transparente, con un brillo de lado y las varillas del marco. Desde dentro, sin reflejos: solo el marco."""
    c = Lienzo(nombre, d)
    c.chapas(6, (1,), 3, 0.2, 0)
    c.alfa[:] = alfa
    brillo = (np.abs(((c.a / TAU * 4) % 1) - 0.3) < 0.05) | (np.abs(((c.a / TAU * 4) % 1) - 0.42) < 0.015)
    if dentro:
        brillo[:] = False
    c.tinta(brillo, k=9)
    c.alfa = np.where(brillo, alfa + 70, c.alfa)
    v = np.zeros_like(brillo)
    for zona, a, b, _ in c.bandas():
        v |= c.rayas(zona, a - 0.01, b + 0.01, 4, 0.06, 0.5)
    v |= (c.zona == 2) & (c.y < c.y0 + 1.5 * c.px)
    v |= (c.zona == 0) & (c.r < 0.09)
    if dentro:
        # arriba no hay varillas, que taparían el cielo: acaban en un aro
        v = v & (c.zona == 2)
        alto = max(max(a, b) for zona, a, b, _ in c.bandas() if zona == 2)
        v |= (c.zona == 2) & (abs(c.y - alto) < 1.2 * c.px)
    c.tinta(v, rampa=1, k=5)
    c.alfa = np.where(v, 255, c.alfa)
    c.guardar([tinte, marco])


def hacer():
    # --- el caza: negro verdoso, afilado, con venas de luz
    c = Lienzo('caza', 32).chapas(4.6, (8, 16, 8, 8, 16, 1, 8, 8), 11)
    c.tinta(c.donde(0, 0.80, 1.14) & (np.floor(c.a / TAU * 8 + 0.5) % 2 == 0), rampa=1, mas=1)
    c.enciende(c.rayas(0, 0.86, 1.36, 8, 0.05), VERDE, 0.8)
    c.enciende(c.rayas(0, 1.0, 1.10, 8, 0.16), VERDE)
    c.enciende(c.ventanas(2, 0.39, 0.53, 8, 0.5), VERDE, 0.85)
    c.enciende(c.donde(1, 0, 0.36), VERDE, 0.9); c.enciende(c.donde(1, 0, 0.2), VERDE2)
    c.enciende(c.rayas(1, 0.5, 1.3, 8, 0.05, 0.5), VERDE, 0.7)
    c.tinta(c.donde(0, 0, 0.6), rampa=0, k=2)
    c.guardar([ALIEN, VIOLETA])
    c = Lienzo('caza_aro', 32).chapas(6, (16,), 12)
    c.enciende(c.ventanas(0, 1.40, 1.50, 32, 0.35), VERDE, 0.7); c.enciende(c.ventanas(1, 1.40, 1.50, 32, 0.35), VERDE, 0.5)
    c.guardar([ALIEN])
    cupula('caza_cupula', 32, rampa(*['#0c3a1c', '#13512a', '#1b6a38', '#248447', '#2f9e57', '#40b86a', '#5ad082', '#82e4a2', '#b4f4c8', '#eafff0']), 95, ALIEN)
    # --- el abductor: más gordo, morado, con la lente
    c = Lienzo('abductor', 32).chapas(4.6, (8, 24, 12, 8, 12, 24, 1, 12, 12), 21)
    c.tinta(c.donde(0, 1.02, 1.84) & (np.floor(c.a / TAU * 12 + 0.5) % 3 == 0), rampa=1, mas=1.5)
    c.enciende(c.ventanas(2, 0.52, 0.66, 12, 0.6), VERDE, 0.8)
    c.enciende(c.ventanas(2, 1.24, 1.38, 12, 0.5), VERDE2, 0.8)
    c.enciende(c.rayas(0, 1.10, 1.76, 6, 0.06), VERDE, 0.8); c.enciende(c.rayas(0, 1.42, 1.56, 6, 0.24), VERDE)
    for r0, r1, f in ((0, 0.24, 1), (0.34, 0.46, 0.75), (0.58, 0.68, 0.6)):
        c.enciende(c.donde(1, r0, r1), VERDE2 if r0 == 0 else VERDE, f)
    c.enciende(c.rayas(1, 1.3, 1.8, 6, 0.07, 0.5), VERDE, 0.8)
    c.tinta(c.donde(0, 0, 0.7), rampa=0, k=2)
    c.guardar([ALIEN, VIOLETA])
    c = Lienzo('abductor_aro', 32).chapas(6, (24,), 22)
    c.enciende(c.ventanas(0, 1.96, 2.05, 48, 0.35), VERDE, 0.7); c.enciende(c.ventanas(1, 1.96, 2.05, 48, 0.35), VERDE, 0.5)
    c.guardar([ALIEN])
    cupula('abductor_cupula', 32, rampa(*['#0c3a1c', '#13512a', '#1b6a38', '#248447', '#2f9e57', '#40b86a', '#5ad082', '#82e4a2', '#b4f4c8', '#eafff0']), 95, ALIEN)
    # --- el tuyo: acero claro, franjas azules y remates oscuros
    c = Lienzo('platillo', 32).chapas(6, (1, 24, 24, 8, 12, 24, 1, 12, 12), 31, 0.35, 0.6)
    c.tinta(c.donde(0, 0, 0.77) | c.donde(0, 0.76, 0.98) | c.donde(2, 0.44, 0.88) & (c.y > 0.6), rampa=1, k=None)
    c.tinta(c.donde(0, 0, 0.76), k=4); c.tinta(c.donde(0, 0.76, 0.90), k=5)
    c.tinta(c.donde(0, 1.08, 1.16), rampa=2, k=5)
    c.tinta(c.donde(0, 1.34, 1.58) & (np.floor(c.a / TAU * 24) % 4 == 0), rampa=1, k=4)
    c.enciende(c.rayas(0, 1.18, 1.30, 12, 0.10), AZUL); c.enciende(c.rayas(0, 0.98, 1.06, 12, 0.05), AZUL, 0.8)
    c.enciende(c.ventanas(2, 0.42, 0.54, 12, 0.6), AZUL, 0.8)
    c.tinta(c.donde(1, 0, 0.95), rampa=1, k=None)
    for r0, r1, f in ((0, 0.18, 1), (0.28, 0.38, 0.8)):
        c.enciende(c.donde(1, r0, r1), AZUL2 if r0 == 0 else AZUL, f)
    c.enciende(c.rayas(1, 0.6, 0.86, 8, 0.07), AZUL, 0.8)
    c.guardar([CLARO, OSCURO, AMBAR_R])
    c = Lienzo('platillo_aro', 32).chapas(6, (12,), 32, 0.3, 0.6)
    c.tinta(np.floor(c.a / TAU * 12) % 3 == 0, rampa=1)
    c.enciende(c.ventanas(0, 1.54, 1.62, 48, 0.4), AZUL, 0.8); c.enciende(c.ventanas(1, 1.54, 1.62, 48, 0.4), AZUL, 0.6)
    c.guardar([CLARO, OSCURO])
    cupula('platillo_cupula', 32, rampa(*['#12303e', '#1a4456', '#245a70', '#30728c', '#4289a4', '#5aa2bc', '#7abad0', '#a2d2e2', '#cce9f3', '#f4fcff']), 60, CLARO)
    cupula('platillo_cupula_dentro', 32, rampa(*['#12303e', '#1a4456', '#245a70', '#30728c', '#4289a4', '#5aa2bc', '#7abad0', '#a2d2e2', '#cce9f3', '#f4fcff']), 14, CLARO, True)
    nodriza()


AMBAR_R = rampa('#3a1a04', '#5c2c08', '#82420c', '#a85a12', '#cc761c', '#e8942e', '#f6b04c', '#fccb7a', '#fee2ac', '#fff4dc')


def nodriza():
    # los números de cada banda van con el perfil: ver Naves.NODRIZA
    c = Lienzo('nodriza', 16).chapas(4.8, (8, 16, 8, 16, 16, 16, 8, 16, 16, 16, 16, 32, 16, 32, 16, 16, 1, 16, 16, 32, 16, 8, 8, 8), 41, 0.45)
    g16, g32 = np.floor(c.a / TAU * 16).astype(int), np.floor(c.a / TAU * 32).astype(int)
    # gajos morados y claros que parten el casco
    c.tinta(c.donde(0, 5.3, 7.9) & (g16 % 4 == 0), rampa=1, mas=1.5)
    c.tinta(c.donde(0, 8.8, 10.6) & (g16 % 4 == 2), rampa=1, mas=1.5)
    c.tinta(c.donde(0, 1.7, 3.4) & (np.floor(c.a / TAU * 8) % 2 == 0), rampa=1, mas=1)
    c.tinta(c.donde(0, 8.1, 8.7), mas=2)
    # rejillas y cajas de aparatos
    reja = c.donde(0, 5.9, 7.2) & (g16 % 4 == 2) & (((c.a * 16 / TAU) % 1) > 0.2) & (((c.a * 16 / TAU) % 1) < 0.8)
    c.tinta(reja, k=1); c.tinta(reja & (np.floor(c.r / c.px) % 3 == 0), k=5)
    # ventanas en filas, no todas encendidas
    for zona, a, b, n, lleno, cuantas, f in ((2, 5.78, 5.98, 24, 0.55, 0.8, 0.9), (2, 3.90, 4.22, 40, 0.5, 0.75, 0.9), (2, 3.18, 3.46, 64, 0.5, 0.65, 0.8),
                                             (2, 0.55, 0.85, 64, 0.6, 1, 1.0)):
        v = c.ventanas(zona, a, b, n * c.vueltas // 2 if zona == 2 else n, lleno)
        i = np.floor(c.a / TAU * n).astype(int)
        c.tinta(v, k=1)
        c.enciende(v & (azar(i, np.full_like(i, int(a * 10))) < cuantas), VERDE if n == 64 else VERDE2, f)
    for r0, r1, n, f in ((4.72, 4.90, 48, 0.7), (7.45, 7.70, 64, 0.7), (9.0, 9.2, 96, 0.55)):
        i = np.floor(c.a / TAU * n).astype(int)
        c.enciende(c.ventanas(0, r0, r1, n, 0.5) & (azar(i, np.full_like(i, int(r0 * 10))) < 0.6), VERDE2, f)
    # las venas: ocho grandes que van del puente al borde, por arriba y por abajo
    c.enciende(c.rayas(0, 5.5, 10.4, 8, 0.16, 0.5), VERDE, 0.85)
    c.enciende(c.rayas(0, 8.25, 8.55, 8, 0.9, 0.5), VERDE)
    c.enciende(c.donde(0, 10.55, 10.70), VERDE, 0.7)
    # la panza: aros de luz, costillas y dibujos de circuito
    c.tinta(c.donde(1, 5.6, 8.6) & (g32 % 4 < 2), rampa=1, mas=1)
    c.tinta(c.rayas(1, 3.0, 8.8, 16, 0.28, 0.25), mas=2.5)
    c.enciende(c.rayas(1, 2.5, 10.4, 8, 0.16), VERDE, 0.85)
    for r in (3.2, 5.8, 9.9):
        c.enciende(c.donde(1, r, r + 0.17), VERDE, 0.9)
    arco = c.donde(1, 4.3, 4.45) & (((c.a * 8 / TAU) % 1) > 0.18) & (((c.a * 8 / TAU) % 1) < 0.82)
    c.enciende(arco, VERDE, 0.7)
    c.enciende(c.ventanas(1, 9.2, 9.45, 64, 0.5), VERDE2, 0.7)
    # la compuerta cerrada: ocho hojas con una franja de luz en cada una
    c.tinta(c.donde(1, 0, 2.4), k=4)
    c.k = np.where(c.donde(1, 0, 2.4), 4 + np.round((azar(np.floor(c.a / TAU * 8).astype(int), np.full_like(g16, 77)) - 0.5) * 2) + (azar(c.u, c.v) - 0.5), c.k)
    c.tinta(c.rayas(1, 0, 2.4, 8, 0.13), k=1)
    c.tinta(c.donde(1, 2.27, 2.4), k=1); c.tinta(c.donde(1, 1.1, 1.2), k=2)
    c.enciende(c.rayas(1, 1.3, 2.1, 8, 0.12, 0.5), VERDE, 0.9); c.enciende(c.donde(1, 0, 0.35), VERDE, 0.9)
    c.guardar([ALIEN, VIOLETA])

    c = Lienzo('nodriza_dentro', 16).chapas(3, (8, 8), 42)
    c.enciende(c.donde(2, 0.2, 0.36) | c.donde(2, 1.0, 1.16), VERDE); c.enciende(c.ventanas(2, 0.5, 0.86, 8, 0.4), VERDE2, 0.8)
    c.enciende(c.donde(1, 1.75, 2.0), VERDE, 0.9); c.enciende(c.rayas(1, 0, 2.2, 8, 0.12), VERDE, 0.7)
    c.guardar([ALIEN])
    c = Lienzo('nodriza_canon', 24).chapas(5, (8,), 43)
    c.tinta(c.donde(2, 1.25, 1.62), rampa=1, mas=1)
    c.enciende(c.ventanas(2, 1.80, 2.40, 8, 0.4), VERDE, 0.9); c.enciende(c.ventanas(2, 0.45, 1.0, 8, 0.35, 0.2), VERDE, 0.9)
    c.enciende(c.donde(1, 0, 0.58), VERDE2); c.enciende(c.donde(2, 0.06, 0.16), VERDE)
    c.guardar([ALIEN, VIOLETA])
    c = Lienzo('generador', 24).chapas(4, (8,), 44)
    # la jaula por la que se ve el plasma
    hueco = c.ventanas(2, 0.66, 1.19, 8, 0.72, 0.14)
    c.enciende(hueco, AZUL); c.enciende(c.ventanas(2, 0.78, 1.06, 8, 0.44, 0.28), AZUL2)
    c.enciende(c.donde(1, 0, 0.4), AZUL, 0.9); c.enciende(c.donde(1, 0, 0.2), AZUL2)
    c.enciende(c.ventanas(2, 1.48, 1.62, 16, 0.5), AZUL, 0.7)
    c.guardar([ALIEN])
    c = Lienzo('nodriza_torreta', 32).chapas(5, (6,), 45)
    c.enciende(c.donde(0, 0, 0.16), VERDE2); c.enciende(c.donde(2, 0.22, 0.32), VERDE)
    c.guardar([ALIEN])


# ====================================================================== el visor
def triangulos(nombre, gira=0.0, en=(0, 0, 0), escala=1.0, salta=None):
    """Los triángulos de una pieza: vértices (n, 3, 3), uv (n, 3, 2) y normales (n, 3)."""
    gajos, vueltas, P = FORMAS[nombre]
    R = max(r for r, _ in P)
    y0, y1 = min(y for _, y in P), max(y for _, y in P)
    corte = 2 * R / (2 * R + y1 - y0)
    por = gajos // vueltas
    V, U, N = [], [], []
    for (ra, ya), (rb, yb) in zip(P, P[1:]):
        l = math.hypot(rb - ra, yb - ya)
        nr, ny = -(yb - ya) / l, (rb - ra) / l
        for g in range(gajos):
            a0, a1 = TAU * g / gajos, TAU * (g + 1) / gajos
            am = (a0 + a1) / 2
            u0 = (g % por) / por
            q = []
            for r, y, a, u in ((ra, ya, a0, u0), (ra, ya, a1, u0 + 1 / por), (rb, yb, a1, u0 + 1 / por), (rb, yb, a0, u0)):
                x, z = math.cos(a) * r, math.sin(a) * r
                if abs(ny) >= PARED:
                    t = ((x / R + 1) / 4 + (0.5 if ny < 0 else 0), (z / R + 1) / 2 * corte)
                else:
                    t = (u, corte + (y1 - y) / (y1 - y0) * (1 - corte))
                c, s = math.cos(gira), math.sin(gira)
                q.append(((x * c + z * s) * escala + en[0], y * escala + en[1], (-x * s + z * c) * escala + en[2], *t))
            n = (math.cos(am + -gira) * nr, ny, math.sin(am - gira) * nr)
            for i in ((0, 1, 2), (0, 2, 3)):
                V.append([q[k][:3] for k in i]); U.append([q[k][3:] for k in i]); N.append(n)
    return np.array(V), np.array(U), np.array(N)


def pintar(piezas, tam=512, yaw=30, pitch=20, escala=100, centro=(0, 0.6, 0), fondo=(38, 44, 52, 255), luz=1.0, encima=None):
    """piezas: (nombre, gira, en, escala, claro). Las cúpulas se mezclan al final. Devuelve la imagen."""
    yw, pt = math.radians(yaw), math.radians(pitch)
    cam = np.array([math.cos(pt) * math.sin(yw), math.sin(pt), math.cos(pt) * math.cos(yw)])
    right = np.cross(-cam, (0, 1, 0)); right /= np.linalg.norm(right)
    up = np.cross(right, -cam)
    col = np.zeros((tam, tam, 4)); col[:] = np.array(fondo, float)
    zb = np.full((tam, tam), -1e9)
    if encima is not None:      # (imagen, profundidad) ya dibujadas: las piezas de cajas
        col, zb = encima[0].astype(float).copy(), encima[1].copy()
    sol = np.array([0.35, 0.85, 0.4]); sol /= np.linalg.norm(sol)
    for nombre, gira, en, esc, claro in sorted(piezas, key=lambda p: 'cupula' in p[0]):
        V, U, N = triangulos(nombre, gira, en, esc)
        piel = np.asarray(Image.open(f'{SALIDA}/{nombre}.png').convert('RGBA')).astype(float)
        f = f'{SALIDA}/{nombre}_brillo.png'
        brillo = np.asarray(Image.open(f).convert('RGB')).astype(float) if os.path.exists(f) else np.zeros(piel.shape[:2] + (3,))
        H, W = piel.shape[:2]
        p = V - np.array(centro)
        X, Y, Z = p @ right * escala + tam / 2, tam / 2 - p @ up * escala, p @ cam
        orden = np.argsort(Z.mean(1)) if 'cupula' in nombre else range(len(V))
        for i in orden:
            x, y, z = X[i], Y[i], Z[i]
            a0, a1, b0, b1 = max(0, int(x.min())), min(tam, int(x.max()) + 2), max(0, int(y.min())), min(tam, int(y.max()) + 2)
            det = (x[1] - x[0]) * (y[2] - y[0]) - (x[2] - x[0]) * (y[1] - y[0])
            if a0 >= a1 or b0 >= b1 or abs(det) < 1e-9:
                continue
            gy, gx = np.mgrid[b0:b1, a0:a1] + 0.5
            w1 = ((gx - x[0]) * (y[2] - y[0]) - (x[2] - x[0]) * (gy - y[0])) / det
            w2 = ((x[1] - x[0]) * (gy - y[0]) - (gx - x[0]) * (y[1] - y[0])) / det
            w0 = 1 - w1 - w2
            d = w0 * z[0] + w1 * z[1] + w2 * z[2]
            ok = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6) & (d > zb[b0:b1, a0:a1] - 1e-6)
            if not ok.any():
                continue
            u = np.clip(((w0 * U[i, 0, 0] + w1 * U[i, 1, 0] + w2 * U[i, 2, 0]) * W).astype(int), 0, W - 1)
            v = np.clip(((w0 * U[i, 0, 1] + w1 * U[i, 1, 1] + w2 * U[i, 2, 1]) * H).astype(int), 0, H - 1)
            c = piel[v, u]
            s = (0.42 + 0.58 * max(0, N[i] @ sol) + 0.12 * max(0, N[i] @ -sol)) * luz * claro
            rgb = np.clip(c[..., :3] * s + brillo[v, u] * (0.8 if claro == 1 else 0), 0, 255)
            al = c[..., 3:] / 255
            trozo = col[b0:b1, a0:a1]
            nuevo = np.dstack([trozo[..., :3] * (1 - al) + rgb * al, np.maximum(trozo[..., 3:], c[..., 3:])])
            col[b0:b1, a0:a1] = np.where(ok[..., None], nuevo, trozo)
            if 'cupula' not in nombre:
                zb[b0:b1, a0:a1] = np.where(ok, d, zb[b0:b1, a0:a1])
    return Image.fromarray(np.clip(col, 0, 255).astype(np.uint8))


def montada(cual, claro=1):
    if cual != 'nodriza':
        return [(cual, 0, (0, 0, 0), 1, claro), (cual + '_aro', 0.2, (0, 0, 0), 1, claro), (cual + '_cupula', 0, (0, 0, 0), 1, claro)]
    m = [('nodriza', 0, (0, 0, 0), 1, claro)]
    for i in range(4):
        a = math.pi / 4 + i * math.pi / 2
        m.append(('generador', 0, (math.cos(a) * 7.2, -1.45, math.sin(a) * 7.2), 1, claro if i else 0.35))
    for i in range(8):
        a = math.pi / 8 + i * math.pi / 4
        m.append(('nodriza_torreta', 0, (math.cos(a) * 9.8, 1.4, math.sin(a) * 9.8), 1.5, claro))
    return m


if __name__ == '__main__':
    hacer()
    if len(sys.argv) > 2:
        T = 460
        hoja = Image.new('RGBA', (T * 4, T * 2))
        for i, n in enumerate(('caza', 'abductor', 'platillo', 'nodriza')):
            e = {'caza': 125, 'abductor': 95, 'platillo': 115, 'nodriza': 18}[n]
            c = (0, 0.6, 0) if n != 'nodriza' else (0, 2, 0)
            hoja.paste(pintar(montada(n), T, 30, 28, e, c), (i * T, 0))
            hoja.paste(pintar(montada(n), T, 30, -32, e, c), (i * T, T))
        hoja.save(sys.argv[2])

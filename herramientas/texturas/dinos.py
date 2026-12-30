"""Los dinosaurios de Voltaje: Jurásico: sus formas, sus pieles y lo que les brilla. De aquí sale también MallasDino.java.
    python3 herramientas/texturas/dinos.py            (con "ver X.png [nombre...]" al final, solo los dibuja)
La piel se pinta según el sitio del cuerpo en el que cae cada punto: así las rayas pasan de una pieza a otra sin cortarse.
"""
import math
import os
import sys

import numpy as np
from PIL import Image

import bichos
from bichos import CARAS, empaquetar, giro, lados, num

AQUI = os.path.dirname(os.path.abspath(__file__))
JUR = os.path.abspath(os.path.join(AQUI, '..', '..', 'jurasico', 'src', 'main'))
TEX = os.path.join(JUR, 'resources', 'assets', 'voltaje_jurasico', 'textures', 'entity')


# ------------------------------------------------------------ ayudas para las formas
def redondo(m, w, h, d, z, y=0, c=2):
    """Un tramo del cuerpo, a lo largo de z, con las esquinas matadas: dos cajas cruzadas."""
    if min(w, h) <= 2 * c + 1:
        c = 1
    if min(w, h) <= 3:
        return [(m, -w / 2, y - h / 2, z, w, h, d)]
    return [(m, -w / 2, y - h / 2 + c, z, w, h - 2 * c, d), (m, -w / 2 + c, y - h / 2, z + 0.02, w - 2 * c, h, d)]


def columna(m, w, l, d, c=1, y=-1):
    """Un tramo de pata, hacia abajo."""
    if min(w, d) <= 3:
        return [(m, -w / 2, y, -d / 2, w, l, d)]
    return [(m, -w / 2, y, -d / 2 + c, w, l, d - 2 * c), (m, -w / 2 + c, y + 0.02, -d / 2, w - 2 * c, l, d)]


def cola(n, largo, w0, h0, w1, h1, pos, giros, padre='cuerpo', extra=None):
    """La cola: n tramos que se afinan, cada uno colgado del anterior."""
    r = []
    for i in range(n):
        k = i / max(1, n - 1)
        w, h = round(w0 + (w1 - w0) * k), round(h0 + (h1 - h0) * k)
        cajas = redondo('piel', max(1, w), max(1, h), largo + 1, -1)
        if extra:
            cajas = cajas + extra(i, w, h, largo)
        r.append((f'cola{i + 1}', padre if i == 0 else f'cola{i}', pos if i == 0 else (0, 0, largo), (giros[min(i, len(giros) - 1)], 0, 0), cajas))
    return r


def dedos(n, w, l, y=0, ancho=1, garra=True):
    """El pie: la planta y sus dedos con garra, hacia delante."""
    r = [('piel', -w / 2, y, -1.5, w, 2, 3)]
    paso = w / n
    for i in range(n):
        x = -w / 2 + paso * i + (paso - ancho) / 2
        r.append(('piel', x, y + 0.02, -l, ancho, 2, l - 1))
        if garra:
            r.append(('una', x + (ancho - 1) / 2, y + 1, -l - 1.5, 1, 1, 2))
    return r


def silla(w, y, z, panza, asientos=1, padre='cuerpo'):
    """La silla de montar: el asiento de cuero, la manta y la cincha que le da la vuelta a la panza. y: el lomo; panza: lo que baja la cincha."""
    c = [('manta', -w / 2 - 0.5, y - 1, z - 5, w + 1, 1, 10 + 8 * (asientos - 1)), ('manta', -w / 2 - 1, y - 0.6, z - 4, 1, 5, 8 + 8 * (asientos - 1)), ('manta', w / 2, y - 0.6, z - 4, 1, 5, 8 + 8 * (asientos - 1)),
         ('cincha', -w / 2 - 1.2, y - 0.8, z - 1, 1, panza + 1, 2), ('cincha', w / 2 + 0.2, y - 0.8, z - 1, 1, panza + 1, 2), ('cincha', -w / 2 - 1.2, y + panza, z - 1, w + 2, 1, 2)]
    for i in range(asientos):
        c += [('cuero', -3, y - 2.4, z - 3 + 8 * i, 6, 2, 6), ('cuero', -3, y - 4.4, z + 2 + 8 * i, 6, 3, 2)]
    return ('silla', padre, (0, 0, 0), (0, 0, 0), c + [('cuero', -1, y - 5, z - 4, 2, 3, 2), ('hebilla', -2.5, y - 5, z - 4.4, 5, 1, 1)])


# ------------------------------------------------------------ los nueve. El suelo está en y = 24 y miran a -z
def trex():
    return lados([
        silla(15, -9.6, -10, 18),
        ('cuerpo', None, (0, -11, 0), (0.02, 0, 0), redondo('piel', 16, 19, 15, -20, 0, 3) + redondo('piel', 14, 17, 11, -6, -1, 3) + [('cresta', -1, -10.6, -18, 2, 2, 20)]),
        ('cuello', 'cuerpo', (0, -4, -18), (-0.62, 0, 0), redondo('piel', 11, 13, 14, -11, 0, 2) + [('cresta', -1, -7.4, -10, 2, 2, 9)]),
        ('cabeza', 'cuello', (0, -1, -10), (0.6, 0, 0), [('piel', -6, -8, -8, 12, 11, 10), ('piel', -5, -7, -10, 10, 10, 13), ('piel', -4, -6, -19, 8, 8, 12), ('piel', -3, -7, -18, 6, 2, 11),
                                                        ('piel', -6.5, -9, -8, 4, 3, 6), ('piel', 2.5, -9, -8, 4, 3, 6), ('ojo', -6.4, -6.6, -6.6, 1, 2, 3), ('ojo', 5.4, -6.6, -6.6, 1, 2, 3),
                                                        ('nariz', -3, -7.4, -19.4, 2, 2, 2), ('nariz', 1, -7.4, -19.4, 2, 2, 2), ('dientes', -4, 2, -18.8, 8, 3, 14), ('boca', -3.5, 1.4, -18, 7, 1, 14)]),
        ('mandibula', 'cabeza', (0, 2, -3), (0.06, 0, 0), [('piel', -4, 1, -14, 8, 3, 12), ('piel', -5, -1, -5, 10, 5, 7), ('dientes_abajo', -3.5, -1.6, -13.6, 7, 3, 10), ('boca', -2.5, 0.4, -12, 5, 1, 10)]),
        *cola(6, 11, 13, 15, 2, 3, (0, -2, 4), (-0.1, 0.05, 0.06, 0.05, 0.03)),
        ('brazo_d', 'cuerpo', (-7, 5, -17), (0.5, 0, 0.12), columna('piel', 3, 6, 3)),
        ('mano_d', 'brazo_d', (0, 4.5, 0), (-1.5, 0, 0), columna('piel', 2, 5, 2) + [('una', -1, 4, -1, 1, 2, 1), ('una', 0, 4, -1, 1, 2, 1)]),
        ('muslo_d', None, (-6.5, -11, -1), (-0.38, 0, 0), columna('piel', 8, 18, 12, 2, -4)),
        ('espinilla_d', 'muslo_d', (0, 12, 0), (0.95, 0, 0), columna('piel', 6, 14, 7)),
        ('pata_d', 'espinilla_d', (0, 12, 0), (-0.99, 0, 0), columna('piel', 4, 11, 5)),
        ('pie_d', 'pata_d', (0, 9.6, 0), (0.42, 0, 0), dedos(3, 8, 7, -0.4, 2)),
    ])


def raptor():
    pluma = [('pluma', -0.5, -7, -3, 1, 4, 9)]
    return lados([
        silla(7, -4, -6, 8),
        ('cuerpo', None, (0, 6, 0), (-0.05, 0, 0), redondo('piel', 7, 8, 9, -12) + redondo('piel', 6, 7, 6, -4)),
        ('cuello', 'cuerpo', (0, -1, -11), (-0.95, 0, 0), redondo('piel', 4, 5, 10, -8) + [('pluma', -0.5, -5, -8, 1, 3, 8)]),
        ('cabeza', 'cuello', (0, 0, -8), (0.98, 0, 0), [('piel', -2.5, -4, -4, 5, 5, 6), ('piel', -2, -3, -10, 4, 3, 7), ('piel', -1.5, -3.6, -9, 3, 1, 6), ('ojo', -2.9, -3.4, -3.6, 1, 2, 2), ('ojo', 1.9, -3.4, -3.6, 1, 2, 2),
                                                       ('piel', -3, -4.6, -4, 2, 1, 3), ('piel', 1, -4.6, -4, 2, 1, 3), ('dientes', -2, 0, -9.8, 4, 2, 7), ('boca', -1.5, -0.2, -9, 3, 1, 7), *pluma]),
        ('mandibula', 'cabeza', (0, 0.6, -1), (0.05, 0, 0), [('piel', -1.5, 0, -8.6, 3, 1, 8), ('piel', -2, -0.6, -2, 4, 2, 3), ('dientes_abajo', -1.5, -1.4, -8.4, 3, 2, 6)]),
        *cola(6, 7, 5, 6, 1, 1, (0, -1, 1.5), (-0.04, 0.02, 0.02, 0.0), extra=lambda i, w, h, l: [('pluma', -2.5, 0, 0, 5, 1, l)] if i == 5 else []),
        ('brazo_d', 'cuerpo', (-3.2, 1.6, -10), (0.75, 0, 0.18), columna('piel', 2, 6, 2) + [('pluma', 0, 0, 1, 1, 5, 3)]),
        ('mano_d', 'brazo_d', (0, 5, 0), (-1.75, 0, 0), columna('piel', 2, 6, 2) + [('una', -1.2, 5, -1.4, 1, 3, 1), ('una', 0.2, 5, -1.4, 1, 3, 1), ('pluma', 0, 0, 1, 1, 5, 3)]),
        ('muslo_d', None, (-2.6, 6, -1.5), (-0.5, 0, 0), columna('piel', 4, 9, 6, 1, -2)),
        ('espinilla_d', 'muslo_d', (0, 6.4, 0), (1.15, 0, 0), columna('piel', 3, 9, 3)),
        ('pata_d', 'espinilla_d', (0, 7.4, 0), (-1.05, 0, 0), columna('piel', 2, 7, 2)),
        ('pie_d', 'pata_d', (0, 5.6, 0), (0.4, 0, 0), dedos(2, 4, 4, -0.6, 1) + [('una', 0.6, -3, -3, 1, 3, 1), ('una', 0.6, -3.6, -2.4, 1, 1, 2)]),
    ])


def dilofosaurio():
    return lados([
        silla(9, -5, -7, 10),
        ('cuerpo', None, (0, 1, 0), (-0.08, 0, 0), redondo('piel', 9, 10, 11, -15) + redondo('piel', 8, 9, 8, -5)),
        ('cuello', 'cuerpo', (0, -1, -13), (-0.95, 0, 0), redondo('piel', 5, 6, 12, -10)),
        ('cabeza', 'cuello', (0, 0, -10), (0.98, 0, 0), [('piel', -3, -5, -5, 6, 6, 7), ('piel', -2.5, -4, -13, 5, 4, 9), ('cresta', -3, -10, -11, 1, 7, 11), ('cresta', 2, -10, -11, 1, 7, 11), ('ojo', -3.3, -4, -4.4, 1, 2, 2), ('ojo', 2.3, -4, -4.4, 1, 2, 2),
                                                        ('dientes', -2.5, 0, -12.8, 5, 2, 9), ('boca', -2, -0.2, -12, 4, 1, 9)]),
        ('mandibula', 'cabeza', (0, 0.8, -1), (0.05, 0, 0), [('piel', -2, 0, -11, 4, 2, 11), ('dientes_abajo', -2, -1.6, -10.8, 4, 2, 8)]),
        ('gola_d', 'cabeza', (-2, 0, 1), (0, 0.35, 0), [('gola', -10, -9, 0, 10, 18, 1)]),
        *cola(6, 8, 7, 8, 1, 2, (0, -1, 2), (-0.06, 0.03, 0.03, 0.0)),
        ('brazo_d', 'cuerpo', (-4.2, 2, -12), (0.6, 0, 0.15), columna('piel', 2, 7, 2)),
        ('mano_d', 'brazo_d', (0, 5.6, 0), (-1.5, 0, 0), columna('piel', 2, 6, 2) + [('una', -1, 5, -1, 1, 2, 1), ('una', 0, 5, -1, 1, 2, 1)]),
        ('muslo_d', None, (-3.6, 1, -1), (-0.45, 0, 0), columna('piel', 5, 12, 7, 1, -2)),
        ('espinilla_d', 'muslo_d', (0, 8.6, 0), (1.05, 0, 0), columna('piel', 4, 11, 4)),
        ('pata_d', 'espinilla_d', (0, 9.4, 0), (-1.0, 0, 0), columna('piel', 3, 8, 3)),
        ('pie_d', 'pata_d', (0, 6.8, 0), (0.4, 0, 0), dedos(3, 5, 5, -0.6, 1)),
    ])


def pata4(n, x, y, z, w, l1, l2, d, dentro=False):
    """Una pata de cuadrúpedo: el muslo, la caña y un pie redondo con uñas. l1 + l2 llega al suelo desde y."""
    return [
        (f'{n}_d', None, (-x, y, z), (0.1 if dentro else -0.1, 0, 0), columna('piel', w, l1 + 3, d + 2, 2 if w > 7 else 1, -3)),
        (f'{n}b_d', f'{n}_d', (0, l1 - 1, 0), (-0.2 if dentro else 0.2, 0, 0), columna('piel', w - 1, l2 - 1, d, 1)),
        (f'{n}c_d', f'{n}b_d', (0, l2 - 1, 0), (0.1 if dentro else -0.1, 0, 0), [('piel', -w / 2, -1, -d / 2 - 1, w, 3, d + 1)] + [('una', -w / 2 + 0.3 + i * (w - 0.6 - 2) / 2, 0.4, -d / 2 - 1.7, 2, 2, 1) for i in range(3)]),
    ]


def triceratops():
    return lados([
        silla(19, -9.6, -6, 17),
        ('cuerpo', None, (0, 0, 0), (0.05, 0, 0), redondo('piel', 18, 17, 16, -16, 0, 3) + redondo('piel', 19, 19, 16, -4, -0.5, 4) + [('cresta', -1, -10.8, -10, 2, 2, 20)]),
        ('cuello', 'cuerpo', (0, -1, -15), (0.12, 0, 0), redondo('piel', 11, 12, 8, -6, 0, 2)),
        ('cabeza', 'cuello', (0, 0, -5), (0.12, 0, 0), [('piel', -5.5, -6, -10, 11, 11, 11), ('piel', -4, -4, -17, 8, 9, 8), ('pico', -2.5, -2, -21, 5, 7, 5), ('pico', -1.5, 4, -21.5, 3, 3, 4), ('ojo', -6, -3.4, -7, 1, 2, 2), ('ojo', 5, -3.4, -7, 1, 2, 2),
                                                       ('piel', -6, -6, -8.6, 3, 2, 4), ('piel', 3, -6, -8.6, 3, 2, 4)]),
        ('gola', 'cabeza', (0, -5, -1), (-0.62, 0, 0), [('escudo', -11, -14, 0, 22, 17, 2), ('escudo', -8, -17, 0.02, 16, 4, 2)] + [('cuerno', x, y, 0.4, 2, 2, 1) for x, y in ((-9, -16), (-12.4, -12), (-12.6, -7), (-12.4, -2), (-5, -18.4), (-1, -18.8), (3, -18.4), (7, -16), (10.4, -12), (10.6, -7), (10.4, -2))]),
        ('cuerno_d', 'cabeza', (-3.6, -5, -8), (-0.85, 0.12, 0.05), [('cuerno', -1.5, -1.5, -5, 3, 3, 6), ('cuerno', -1, -1.4, -10, 2, 2, 6), ('cuerno', -0.5, -1.4, -15, 1, 1, 6)]),
        ('cuerno_n', 'cabeza', (0, -4, -15.5), (-1.05, 0, 0), [('cuerno', -1, -1, -3, 2, 2, 4), ('cuerno', -0.5, -0.6, -5.4, 1, 1, 3)]),
        ('mandibula', 'cabeza', (0, 5, -4), (0.02, 0, 0), [('piel', -3, 0, -12, 6, 2, 12)]),
        *cola(4, 9, 11, 13, 3, 3, (0, -1, 11), (-0.42, 0.1, 0.1, 0.05)),
        *pata4('delante', 7, 5, -12, 7, 9, 10, 7),
        *pata4('detras', 7, 2, 7, 8, 12, 10, 8, True),
    ])


def estegosaurio():
    placas = lambda n, x, y, z, w, h, g: (n, 'cuerpo', (x, y, z), (0, 0, g), [('placa', -0.5, -h, -w / 2, 1, h, w), ('placa', -0.52, -h - 3, -w / 2 + 2, 1, 3, w - 4)])
    par = [(-11, 6, 6, -8.6), (-5, 9, 9, -10.8), (2, 11, 11, -11.6), (9, 9, 9, -10)]
    return lados([
        silla(13, -6.5, -12, 15),
        ('cuerpo', None, (0, 0, 0), (0.12, 0, 0), redondo('piel', 13, 15, 12, -16, 1, 3) + redondo('piel', 16, 21, 18, -6, 0, 4) + redondo('piel', 13, 16, 5, 10, 0, 3)),
        ('cuello', 'cuerpo', (0, 2, -15), (0.25, 0, 0), redondo('piel', 7, 8, 12, -10, 0, 2) + [('placa', -0.5, -8, -8, 1, 4, 4), ('placa', -0.5, -8.4, -3.4, 1, 5, 5)]),
        ('cabeza', 'cuello', (0, 0, -10), (0.05, 0, 0), [('piel', -2.5, -3, -5, 5, 5, 6), ('piel', -2, -2, -9, 4, 4, 5), ('pico', -1.5, -1.4, -11, 3, 3, 3), ('ojo', -2.9, -2, -4, 1, 2, 2), ('ojo', 1.9, -2, -4, 1, 2, 2)]),
        ('mandibula', 'cabeza', (0, 2, -2), (0.02, 0, 0), [('piel', -1.5, 0, -7, 3, 1, 7)]),
        *[placas(f'placa{i}_d', -2.2, y, z, w, h, -0.22) for i, (z, w, h, y) in enumerate(par)],
        *cola(5, 9, 11, 13, 3, 3, (0, 0, 13), (-0.35, 0.1, 0.12, 0.1, 0.02), extra=lambda i, w, h, l: [('placa', -0.5, -h / 2 - (7 - i * 2), 1, 1, 7 - i * 2, 7 - i)] if i < 3 else []),
        ('pincho1_d', 'cola5', (-1, -1, 4), (-0.35, -0.9, 0.35), [('cuerno', -9, -1, -1, 9, 2, 2), ('cuerno', -13, -0.5, -0.5, 5, 1, 1)]),
        ('pincho2_d', 'cola5', (-1, -1, 8), (-0.2, -0.55, 0.25), [('cuerno', -8, -1, -1, 8, 2, 2), ('cuerno', -12, -0.5, -0.5, 5, 1, 1)]),
        *pata4('delante', 5.5, 8, -11, 6, 7, 9, 6),
        *pata4('detras', 6, 1, 7, 7, 13, 10, 8, True),
    ])


def anquilosaurio():
    clavos = [('cuerno', sx * x - 1, y, z, 2, 2, 2) for x, y, z in ((3, -9.6, -12), (7, -8.6, -9), (3, -10.4, -5), (8, -9, -1), (3, -10.6, 3), (7, -9, 7), (3, -9.8, 10)) for sx in (-1, 1)]
    return lados([
        silla(18, -9, -5, 15),
        ('cuerpo', None, (0, 9, 0), (0, 0, 0), redondo('piel', 22, 11, 27, -14, 1, 3) + [('escudo', -12, -7, -14, 24, 6, 27), ('escudo', -9, -9, -13, 18, 3, 25)] + clavos),
        *[(f'lado{i}_d', 'cuerpo', (-11.4, -2.5, z), (0, g, 0.25), [('cuerno', -5, -1, -2, 6, 2, 4), ('cuerno', -8, -0.5, -1, 4, 1, 2)]) for i, (z, g) in enumerate(((-11, -0.45), (-4, -0.15), (3, 0.1), (10, 0.35)))],
        ('cuello', 'cuerpo', (0, 1, -13), (0.1, 0, 0), redondo('piel', 10, 8, 7, -5, 0, 2) + [('escudo', -6, -5.4, -4, 12, 3, 4)]),
        ('cabeza', 'cuello', (0, 0, -5), (0.05, 0, 0), [('escudo', -5.5, -5, -7, 11, 6, 8), ('piel', -5, -2, -8, 10, 5, 9), ('pico', -3.5, -2, -10.5, 7, 4, 4), ('ojo', -5.4, -1.6, -5, 1, 2, 2), ('ojo', 4.4, -1.6, -5, 1, 2, 2), ('cuerno', -7.6, -5, -2.4, 3, 2, 3), ('cuerno', 4.6, -5, -2.4, 3, 2, 3)]),
        ('mandibula', 'cabeza', (0, 2.6, -1), (0.02, 0, 0), [('piel', -3, 0, -8, 6, 2, 8)]),
        *cola(5, 8, 11, 8, 4, 4, (0, 1, 12), (-0.08, 0.04, 0.02, -0.06, -0.04), extra=lambda i, w, h, l: [('escudo', -w / 2 - 1, -h / 2 - 1, 1, w + 2, 2, l - 3), ('cuerno', -w / 2 - 2, -1, 2, w + 4, 1, 3)] if i < 4 else [('cuerno', -5, -3, 6, 10, 6, 7), ('cuerno', -7, -2, 7, 14, 4, 5)]),
        *pata4('delante', 8, 13, -9, 6, 5, 5, 6),
        *pata4('detras', 8, 12, 8, 7, 6, 5, 7, True),
    ])


def braquiosaurio():
    cuello = []
    for i in range(6):
        k = i / 5
        w, h = round(10 - 5 * k), round(12 - 6 * k)
        cuello.append((f'cuello{i + 1}', 'cuerpo' if i == 0 else f'cuello{i}', (0, -6, -17) if i == 0 else (0, 0, -10), ((-0.75, -0.18, -0.1, -0.02, 0.05, 0.1)[i], 0, 0), redondo('piel', w, h, 12, -10.6, 0, 2) + [('cresta', -0.5, -h / 2 - 1, -10, 1, 2, 10)]))
    return lados([
        silla(20, -11, -14, 22, 3),
        ('cuerpo', None, (0, -14, 0), (-0.2, 0, 0), redondo('piel', 20, 22, 18, -19, 0, 4) + redondo('piel', 21, 23, 20, -4, 1, 4)),
        *cuello,
        ('cabeza', 'cuello6', (0, 0, -10), (1.02, 0, 0), [('piel', -3, -4, -5, 6, 6, 7), ('piel', -2.5, -7, -5, 5, 4, 5), ('piel', -2.5, -2, -11, 5, 4, 7), ('nariz', -1.5, -7.4, -5.2, 1, 1, 1), ('nariz', 0.5, -7.4, -5.2, 1, 1, 1), ('ojo', -3.4, -2.8, -3.6, 1, 2, 2), ('ojo', 2.4, -2.8, -3.6, 1, 2, 2)]),
        ('mandibula', 'cabeza', (0, 2, -2), (0.03, 0, 0), [('piel', -2, 0, -8.6, 4, 2, 9)]),
        *cola(6, 11, 14, 15, 2, 2, (0, 0, 13), (-0.25, 0.1, 0.1, 0.08, 0.02, -0.03)),
        *pata4('delante', 7.5, -10, -12, 8, 19, 15, 8),
        *pata4('detras', 7.5, -7, 9, 9, 17, 14, 9, True),
    ])


def pteranodon():
    return lados([
        silla(7, -4, -1, 8),
        ('cuerpo', None, (0, 8, 0), (0, 0, 0), redondo('piel', 7, 7, 14, -8, 0, 2) + [('pluma', -2, -4.2, -6, 4, 1, 10)]),
        ('cuello', 'cuerpo', (0, -1, -7), (-0.35, 0, 0), redondo('piel', 4, 5, 8, -7, 0, 1)),
        ('cabeza', 'cuello', (0, 0, -7), (0.3, 0, 0), [('piel', -2.5, -3, -4, 5, 5, 6), ('pico', -1.5, -2, -12, 3, 3, 9), ('pico', -1, -1, -20, 2, 2, 9), ('cresta', -0.5, -6, -2, 1, 5, 7), ('cresta', -0.52, -9, 2, 1, 5, 8), ('ojo', -2.9, -2, -3, 1, 2, 2), ('ojo', 1.9, -2, -3, 1, 2, 2)]),
        ('mandibula', 'cabeza', (0, 1.4, -2), (0.03, 0, 0), [('pico', -1, 0, -16, 2, 1, 16)]),
        ('cola1', 'cuerpo', (0, 0, 6), (-0.1, 0, 0), [('piel', -1, -1, -1, 2, 2, 6)]),
        ('ala_d', 'cuerpo', (-3, -2, -5), (0, 0, 0), [('piel', -18, -1, -1, 18, 2, 2), ('membrana', -18, 0, 0, 18, 1, 14)]),
        ('alab_d', 'ala_d', (-18, 0, 0), (0, 0, 0), [('piel', -24, -1, -1, 24, 2, 2), ('membrana', -24, 0.02, 0, 24, 1, 12), ('una', -1, 0, -3, 1, 1, 3), ('una', -3, 0, -3, 1, 1, 3)]),
        ('muslo_d', 'cuerpo', (-2.4, 2, 5), (0.7, 0, 0), columna('piel', 2, 8, 2)),
        ('espinilla_d', 'muslo_d', (0, 6, 0), (0.5, 0, 0), columna('piel', 1, 7, 1) + [('una', -1, 5.4, -2, 2, 1, 3)]),
    ])


def mosasaurio():
    cresta = lambda i, w, h, l: [('cresta', -0.5, -h / 2 - 3 + i * 0.4, 0, 1, 4, l)]
    return lados([
        silla(16, -8, -10, 16),
        ('cuerpo', None, (0, 10, 0), (0, 0, 0), redondo('piel', 16, 15, 18, -18, 0, 3) + redondo('piel', 17, 16, 14, -2, 0, 4) + [('cresta', -0.5, -11, -14, 1, 4, 26)]),
        ('cuello', 'cuerpo', (0, 0, -17), (0, 0, 0), redondo('piel', 13, 12, 8, -7, 0, 3)),
        ('cabeza', 'cuello', (0, -1, -7), (0, 0, 0), [('piel', -6, -5, -9, 12, 8, 10), ('piel', -5, -4, -18, 10, 6, 10), ('piel', -3.5, -3, -27, 7, 5, 10), ('ojo', -6.4, -3.6, -7.6, 1, 2, 3), ('ojo', 5.4, -3.6, -7.6, 1, 2, 3), ('piel', -6.5, -5.6, -8, 3, 2, 5), ('piel', 3.5, -5.6, -8, 3, 2, 5),
                                                     ('dientes', -3.5, 2, -26.8, 7, 3, 10), ('dientes', -5, 2, -17, 10, 3, 9), ('boca', -4, 1.6, -25, 8, 1, 20)]),
        ('mandibula', 'cabeza', (0, 2, -2), (0.06, 0, 0), [('piel', -3, 1, -23, 6, 3, 10), ('piel', -4.5, 1, -14, 9, 4, 15), ('dientes_abajo', -3, -1.6, -22.8, 6, 3, 10), ('dientes_abajo', -4, -1.6, -13, 8, 3, 9), ('boca', -3.5, 0.4, -20, 7, 1, 17)]),
        *cola(6, 12, 14, 14, 3, 6, (0, 0, 11), (0.0,), extra=cresta),
        ('palma1', 'cola6', (0, 0, 9), (-0.5, 0, 0), [('aleta', -0.5, -13, -3, 1, 14, 9)]),
        ('palma2', 'cola6', (0, 0, 9), (0.4, 0, 0), [('aleta', -0.52, -1, -3, 1, 18, 9)]),
        ('aleta1_d', 'cuerpo', (-7, 4, -12), (0, 0.55, -0.35), [('aleta', -17, -1, -4, 18, 2, 8), ('aleta', -21, -0.5, -1, 5, 1, 6)]),
        ('aleta2_d', 'cuerpo', (-7, 4, 8), (0, 0.75, -0.35), [('aleta', -12, -1, -3, 13, 2, 6), ('aleta', -15, -0.5, -1, 4, 1, 4)]),
    ])


# ------------------------------------------------------------ las pieles
def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], float)


# lomo oscuro, lomo, costado, vientre, dibujo, adorno (crestas, placas, golas), ojo
PIELES = {
    'trex': ('rayas', 7.5, [('#2e2118', '#4f3a27', '#7a5b3b', '#cdb48c', '#1d130c', '#7a2f1a', '#ffb01e'), ('#1c2420', '#34443a', '#57695a', '#b9bfa0', '#0e1512', '#4e6a2c', '#ff7a1e'), ('#241c26', '#46323f', '#705061', '#d2b3aa', '#120c14', '#a8263a', '#ffe04a')]),
    'raptor': ('rayas', 4.2, [('#1b3a3c', '#2c5f5e', '#4e8a80', '#dcd2ae', '#0d2022', '#e0641e', '#ffd21e'), ('#4a2416', '#7c3f22', '#ab6533', '#ead2a0', '#25100a', '#2a8ab0', '#aaff3c'), ('#23242c', '#3c3f4b', '#626777', '#d8d8d4', '#0e0f14', '#c8203c', '#ff5a2a')]),
    'dilofosaurio': ('manchas', 5, [('#24401e', '#3f6a2c', '#74963f', '#e2dc9c', '#13240f', '#e8501e', '#ffe23c'), ('#3a2c50', '#5b4680', '#8a70a8', '#ddd0e0', '#1e1430', '#ffb01e', '#ff4a6a'), ('#4a3814', '#7a6022', '#ab8e3c', '#ecdfae', '#261a06', '#1ea0c8', '#9cff3c')]),
    'triceratops': ('manchas', 8, [('#3c4238', '#5d6655', '#838a72', '#cfc9a8', '#252a24', '#c0522a', '#ffb43c'), ('#4c3324', '#77523a', '#a47c58', '#e2caa2', '#2c1a10', '#d8902a', '#ffd23c'), ('#27384a', '#40586e', '#6b8496', '#d0d6cc', '#142230', '#c83a4a', '#ffc83c')]),
    'estegosaurio': ('manchas', 6.5, [('#2c4426', '#4a6a36', '#7c924c', '#d8d49a', '#1a2a16', '#e0742a', '#ffc83c'), ('#4a2e1c', '#76492a', '#a2703e', '#e4c896', '#28160c', '#c8302a', '#ffd23c'), ('#263c44', '#3e5f66', '#66898a', '#ccd4bc', '#12242a', '#e6b02a', '#ff8a3c')]),
    'anquilosaurio': ('manchas', 5, [('#3c3022', '#5c4a34', '#84704e', '#cfbd92', '#241b11', '#a8885a', '#ffb43c'), ('#2c3428', '#48543e', '#6e7a58', '#c6c49c', '#181e14', '#8c9a64', '#ffd23c'), ('#38262a', '#583c40', '#826060', '#d4b8a8', '#1e1214', '#b0705a', '#ffc83c')]),
    'braquiosaurio': ('manchas', 11, [('#38485a', '#566a7e', '#8094a2', '#cfd4cc', '#263444', '#7c8ea0', '#ffc83c'), ('#4a4630', '#6c6846', '#97926a', '#dcd6b4', '#322e1c', '#8c8650', '#ffb43c'), ('#4c3a34', '#745a50', '#a08478', '#e0cec0', '#32241f', '#a06a50', '#ffd23c')]),
    'pteranodon': ('liso', 6, [('#4a3a2c', '#705a44', '#9a8264', '#e6dac0', '#2c2118', '#d8421e', '#ffb43c'), ('#22303e', '#3a4e60', '#647c8c', '#dce2e0', '#121c28', '#ffb01e', '#ff6a3c'), ('#3c2030', '#643a4c', '#946478', '#ecd4d0', '#22101a', '#1ec8b0', '#ffe23c')]),
    'mosasaurio': ('rayas', 10, [('#122a3e', '#1e4a66', '#3c7a90', '#dce6e0', '#081826', '#2a94b0', '#ffd23c'), ('#1a2e26', '#2c5244', '#54846c', '#e0e6cc', '#0c1a14', '#3cb07a', '#ff9a3c'), ('#241e36', '#40365c', '#6c5e8c', '#e2dce6', '#120e20', '#9a5ad0', '#ffe04a')]),
}


def azar3(q, s):
    q = q.astype(np.int64)
    n = (q[..., 0] * 73856093) ^ (q[..., 1] * 19349663) ^ (q[..., 2] * 83492791) ^ (s * 2654435761)
    n = (n ^ (n >> 13)) * 1274126177 & 0x7FFFFFFF
    n = (n ^ (n >> 16)) * 668265263 & 0x7FFFFFFF
    return n / 0x7FFFFFFF


def ruido(P, esc, s):
    """Ruido suave en 3D, de 0 a 1."""
    q = P / esc
    b = np.floor(q)
    f = q - b
    f = f * f * (3 - 2 * f)
    r = 0
    for i in (0, 1):
        for j in (0, 1):
            for k in (0, 1):
                r = r + azar3(b + (i, j, k), s) * (f[..., 0] if i else 1 - f[..., 0]) * (f[..., 1] if j else 1 - f[..., 1]) * (f[..., 2] if k else 1 - f[..., 2])
    return r


def escamas(P, esc, s):
    """Celdas pegadas unas a otras: devuelve lo cerca que está el borde (0 = en la junta) y un número por celda."""
    b = np.floor(P / esc)
    d1, d2, quien = np.full(P.shape[:-1], 9.0), np.full(P.shape[:-1], 9.0), np.zeros(P.shape[:-1])
    for i in (-1, 0, 1):
        for j in (-1, 0, 1):
            for k in (-1, 0, 1):
                c = b + (i, j, k)
                centro = c + np.stack([azar3(c, s), azar3(c, s + 1), azar3(c, s + 2)], -1)
                d = np.linalg.norm(P / esc - centro, axis=-1)
                cerca = d < d1
                d2 = np.where(cerca, d1, np.minimum(d2, d))
                quien = np.where(cerca, azar3(c, s + 3), quien)
                d1 = np.minimum(d1, d)
    return np.clip((d2 - d1) * 2.2, 0, 1), quien


def mez(a, b, t):
    t = np.clip(t, 0, 1)[..., None] if isinstance(t, np.ndarray) else t
    return a + (b - a) * t


def suave(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def material(mat, P, L, N, lomo, lado, W, H, dibujo, paso, c, s):
    """El color de cada punto de una cara. P: sitio en el cuerpo; L: sitio en su caja, de 0 a 1; N: hacia dónde mira; lomo: de -1 (vientre) a 1."""
    oscuro, encima, costado, vientre, marca, adorno, ojo = (rgb(x) for x in c)
    a = np.full(P.shape[:-1], 255.0)
    brillo = np.zeros(P.shape[:-1])
    r = azar3(np.floor(P * 3.1), s + 9)
    fila, colu = np.mgrid[0:H, 0:W]
    luz = 1.0 + 0.16 * -N[1]
    if mat in ('piel', 'escudo', 'pluma'):
        k = lomo * 0.62 + -N[1] * 0.55
        k = k + (ruido(P, 6, s) - 0.5) * 0.5
        col = mez(vientre, costado, suave(-0.75, -0.15, k))
        col = mez(col, encima, suave(-0.05, 0.5, k))
        col = mez(col, oscuro, suave(0.6, 1.15, k) * 0.8)
        arriba = suave(-0.45, 0.25, k)
        if dibujo == 'rayas':
            z = P[..., 2] + (ruido(P, 5, s + 1) - 0.5) * paso * 0.9 + np.abs(P[..., 0]) * 0.35
            raya = np.abs(((z / paso) % 1) - 0.5) * 2
            grosor = 0.34 + 0.3 * suave(-0.3, 0.9, k)
            col = mez(col, marca, suave(1 - grosor, 1 - grosor + 0.2, raya) * arriba * 0.72)
        elif dibujo == 'manchas':
            m = ruido(P, paso, s + 1) * 0.7 + ruido(P, paso * 0.45, s + 2) * 0.3
            col = mez(col, marca, suave(0.56, 0.63, m) * arriba * 0.55)
            col = mez(col, vientre, suave(0.36, 0.3, m) * arriba * 0.22)
        junta, celda = escamas(P, 1.9 if mat == 'piel' else 3.6, s + 5)
        if mat == 'pluma':
            col = mez(adorno, marca, (fila % 3 == 2) * 0.6 + r * 0.25)
        elif mat == 'escudo':
            col = mez(col, adorno, 0.42)
            col = col * (0.82 + 0.34 * celda)[..., None]
            col = mez(col, oscuro * 0.6, (1 - suave(0.1, 0.4, junta)) * 0.75)
            borde = np.minimum(np.minimum(L[..., 0], 1 - L[..., 0]) * W, np.minimum(L[..., 1], 1 - L[..., 1]) * H)
            if abs(N[2]) > 0.5 or W > 12:
                col = mez(col, adorno * 1.12, suave(3, 0.8, borde) * 0.6)
        else:
            col = col * (0.9 + 0.2 * celda)[..., None]
            col = mez(col, oscuro * 0.7, (1 - suave(0.05, 0.28, junta)) * 0.38)
    elif mat == 'cresta':
        t = 1 - L[..., 1] if abs(N[1]) < 0.5 else np.ones_like(r) if N[1] < 0 else np.zeros_like(r)
        col = mez(encima, adorno, suave(0.1, 0.8, t))
        col = mez(col, marca, ((np.floor(P[..., 2] * 0.8) % 3) == 0) * 0.35 + (r - 0.5) * 0.2)
    elif mat == 'placa':
        cx = np.abs(L[..., 0] - 0.5) * 2
        t = np.maximum(cx, 1 - L[..., 1])
        col = mez(encima, adorno, suave(0.25, 0.95, t))
        vena = np.abs(np.sin((L[..., 0] - 0.5) * 9 / (0.25 + L[..., 1]) + (r - 0.5)))
        col = mez(col, marca, suave(0.35, 0.05, vena) * 0.45)
        col = col * (0.9 + 0.2 * r)[..., None]
    elif mat == 'gola':
        d = np.hypot((L[..., 0] - 1.0), (L[..., 1] - 0.5) * 1.35)
        d = np.minimum(d, np.hypot(L[..., 0], (L[..., 1] - 0.5) * 1.35)) if W < 3 else d
        onda = np.abs(((d * 3.4 + (ruido(P, 3, s) - 0.5) * 0.4) % 1) - 0.5) * 2
        col = mez(adorno, np.array([255, 214, 60.0]), suave(0.35, 0.8, onda))
        col = mez(col, marca, suave(0.85, 1, d) * 0.8 + (np.floor(np.arctan2(L[..., 1] - 0.5, 1.05 - L[..., 0]) * 7) % 2 == 0) * 0.16)
        a = np.where(d > 1.02 + 0.05 * np.sin(L[..., 1] * 30), 0, 255.0)
    elif mat == 'membrana':
        # la piel del ala: translúcida hacia el borde, con los nervios que salen del brazo
        atras = L[..., 1] if N[1] < -0.5 else 1 - L[..., 1] if N[1] > 0.5 else np.ones_like(r)
        col = mez(costado, adorno, 0.15 + 0.4 * atras)
        nervio = np.abs(np.sin(L[..., 0] * W * 0.55 + atras * 1.5))
        col = mez(col, oscuro, suave(0.22, 0.0, nervio) * 0.6 + (atras < 0.1) * 0.3)
        col = mez(col, vientre, (N[1] > 0.5) * 0.35)
        col = col * (0.92 + 0.16 * r)[..., None]
        if abs(N[1]) > 0.5:
            a = np.where(atras > 0.9 + 0.1 * np.cos(L[..., 0] * W * 0.8), 0, 255.0)
        else:
            a = np.zeros_like(r)
    elif mat == 'aleta':
        nervio = np.abs(np.sin((L[..., 1] if W > H else L[..., 0]) * max(H, W) * 0.7))
        col = mez(encima, adorno, 0.25 + 0.3 * r)
        col = mez(col, oscuro, suave(0.3, 0, nervio) * 0.5)
        col = mez(col, vientre, (N[1] > 0.5) * 0.5)
    elif mat in ('una', 'cuerno', 'pico'):
        hueso = {'una': (np.array([26, 22, 20.0]), np.array([92, 82, 72.0])), 'cuerno': (np.array([116, 98, 74.0]), np.array([232, 220, 190.0])), 'pico': (np.array([58, 48, 38.0]), np.array([150, 128, 96.0]))}[mat]
        largo = L[..., 0] if W > H else 1 - L[..., 1]
        col = mez(hueso[0], hueso[1], 0.35 + 0.5 * r * 0.5 + 0.35 * largo)
        col = mez(col, hueso[0], (np.floor((L[..., 0] * W if W > H else L[..., 1] * H)) % 3 == 0) * 0.28)
    elif mat in ('dientes', 'dientes_abajo'):
        # dientes sueltos: entre uno y otro no hay nada
        col = mez(np.array([232, 222, 190.0]), np.array([255, 252, 236.0]), r)
        if abs(N[1]) > 0.5:
            a = np.zeros_like(r)
        else:
            f = fila if mat == 'dientes' else H - 1 - fila
            n = colu % 2 == 0
            a = np.where(n & ((f < H - 1) | (azar3(np.stack([colu // 2, colu * 0, colu * 0 + s], -1), 4) > 0.45)), 255.0, 0)
            col = mez(col, np.array([150, 110, 80.0]), (f == 0) * 0.5)
    elif mat == 'boca':
        col = mez(np.array([110, 26, 34.0]), np.array([190, 70, 78.0]), r * 0.6 + 0.3 * (colu % 3 == 1))
    elif mat == 'nariz':
        col = mez(marca * 0.6, encima, (r > 0.7) * 0.5)
        if abs(N[2]) > 0.5 or abs(N[0]) > 0.5:
            col = np.broadcast_to(np.array([14, 10, 10.0]), col.shape).copy()
    elif mat in ('cuero', 'manta', 'cincha', 'hebilla'):
        base = {'cuero': (96, 56, 30), 'manta': (150, 44, 36), 'cincha': (62, 40, 26), 'hebilla': (176, 184, 192)}[mat]
        col = np.broadcast_to(np.array(base, float), P.shape) * (0.86 + 0.26 * r)[..., None]
        borde = (fila == 0) | (fila == H - 1) | (colu == 0) | (colu == W - 1)
        if mat == 'manta' and W > 3 and H > 3:
            col = mez(col, np.array([226, 176, 60.0]), (borde * 1.0) * 0.8)
            dentro = (np.minimum(np.minimum(colu, W - 1 - colu), np.minimum(fila, H - 1 - fila)) == 2) & ((colu + fila) % 2 == 0)
            col = mez(col, np.array([236, 220, 180.0]), dentro * 0.7)
        elif mat == 'cuero':
            col = mez(col, np.array([190, 140, 90.0]), (borde & ((colu + fila) % 2 == 0)) * 0.55)
        elif mat == 'cincha':
            col = mez(col, np.array([190, 196, 202.0]), ((fila % 6 == 3) & (W < 4)) * 0.6)
    elif mat == 'ojo':
        col = np.broadcast_to(ojo, P.shape).copy()
        pupila = colu == W // 2
        col = mez(col, np.array([10, 8, 8.0]), pupila * 1.0)
        col = mez(col, np.array([255, 255, 255.0]), ((fila == 0) & (colu == 0)) * 0.6)
        brillo = np.where(pupila, 0.0, 0.7)
        luz = 1
    else:
        raise KeyError(mat)
    if mat not in ('ojo', 'cuero', 'manta', 'cincha', 'hebilla', 'dientes', 'dientes_abajo', 'gola', 'membrana'):
        col = col * (0.95 + 0.1 * r)[..., None]
        # el filo de arriba coge luz y el de abajo se oscurece: se nota el volumen
        if W > 3 and H > 3:
            col = np.where((fila == 0)[..., None], col * 1.1, col)
            col = np.where((fila == H - 1)[..., None], col * 0.84, col)
    return np.concatenate([np.clip(col * luz, 0, 255), a[..., None]], -1), brillo


NORMAL = {'arriba': (0, -1, 0), 'abajo': (0, 1, 0), 'der': (-1, 0, 0), 'frente': (0, 0, -1), 'izq': (1, 0, 0), 'atras': (0, 0, 1)}


def pintar(partes, sitios, T, dibujo, paso, colores, semilla):
    img, glow = np.zeros((T, T, 4), np.uint8), np.zeros((T, T, 4), np.uint8)
    mats = {None: (np.eye(3), np.zeros(3))}
    for n, padre, p, g, cs in partes:
        A, t = mats[padre]
        A, t = mats[n] = (A @ giro(*g), t + A @ np.array(p, float))
        propias = [c for c in cs if c[0] in ('piel', 'escudo')] or cs
        y0, y1 = min(c[2] for c in propias), max(c[2] + c[5] for c in propias)
        pata = any(n.startswith(x) for x in ('muslo', 'espinilla', 'pata', 'pie', 'delante', 'detras', 'brazo', 'mano'))
        for i, caja in enumerate(cs):
            if len(caja) != 7:
                continue
            mat, x, y, z, w, h, d = caja
            u, v = sitios[(n, i)]
            F = {'arriba': ((x, y, z + d), (w, 0, 0), (0, 0, -d)), 'abajo': ((x, y + h, z + d), (w, 0, 0), (0, 0, -d)), 'der': ((x, y, z + d), (0, 0, -d), (0, h, 0)),
                 'frente': ((x, y, z), (w, 0, 0), (0, h, 0)), 'izq': ((x + w, y, z), (0, 0, d), (0, h, 0)), 'atras': ((x + w, y, z + d), (-w, 0, 0), (0, h, 0))}
            for lado, (a, b, k, l) in CARAS(w, h, d).items():
                if k * l == 0:
                    continue
                o, ex, ey = (np.array(q, float) for q in F[lado])
                fj, fi = np.mgrid[0:l, 0:k]
                L = np.stack([(fi + 0.5) / k, (fj + 0.5) / l], -1)
                dentro = o + L[..., :1] * ex + L[..., 1:] * ey
                P = t + dentro @ A.T
                N = A @ np.array(NORMAL[lado], float)
                # las patas: por fuera como el costado y por dentro más claras
                lomo = (0.1 - 0.35 * N[0] * (-1 if n.endswith('_d') else 1) * -1 - (P[..., 1] - 0) * 0.008) if pata else 1 - 2 * (dentro[..., 1] - y0) / max(1, y1 - y0)
                col, br = material(mat, P, L, N, lomo * np.ones(P.shape[:-1]), lado, k, l, dibujo, paso, colores, semilla)
                img[v + b:v + b + l, u + a:u + a + k] = col
                glow[v + b:v + b + l, u + a:u + a + k] = np.concatenate([col[..., :3] * br[..., None], np.full(br.shape + (1,), 255.0)], -1) * (br > 0)[..., None]
    return img, glow


# ------------------------------------------------------------ todos juntos
FORMAS = {'trex': trex, 'raptor': raptor, 'dilofosaurio': dilofosaurio, 'triceratops': triceratops, 'estegosaurio': estegosaurio, 'anquilosaurio': anquilosaurio, 'braquiosaurio': braquiosaurio, 'pteranodon': pteranodon, 'mosasaurio': mosasaurio}


def montar(nombre):
    partes = FORMAS[nombre]()
    partes = [p for p in partes if p[0] != 'silla'] + [p for p in partes if p[0] == 'silla']
    # las formas se escriben con medidas exactas, pero el ancho, el alto y el fondo tienen que ser enteros
    partes = [(n, p, tuple(map(float, q)), g, [(c[0], *map(float, c[1:4]), *(int(round(v)) for v in c[4:7]), *c[7:]) for c in cs]) for n, p, q, g, cs in partes]
    for T in (64, 128, 256, 512):
        try:
            return partes, empaquetar(partes, T, T), T
        except AssertionError:
            continue
    raise SystemExit(nombre + ' no cabe')


def java(todos):
    s = ['package com.voltaje.jurasico.client;', '', 'import net.minecraft.client.model.geom.PartPose;', 'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
         'import net.minecraft.client.model.geom.builders.LayerDefinition;', 'import net.minecraft.client.model.geom.builders.MeshDefinition;', 'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
         '/** Las formas de los dinosaurios. Este archivo lo escribe herramientas/texturas/dinos.py: los cambios, allí. */', 'final class MallasDino {', '', '    private MallasDino() {', '    }']
    n2 = lambda v: num(round(v, 3))
    for que, (partes, sitios, T) in todos.items():
        s += ['', f'    static LayerDefinition {que}() {{', '        MeshDefinition malla = new MeshDefinition();', '        PartDefinition raiz = malla.getRoot();']
        padres = {p for _, p, *_ in partes}
        for n, padre, p, g, cs in partes:
            l = 'CubeListBuilder.create()'
            for i, c in enumerate(cs):
                u, v = sitios[(n, i)]
                l += f'{".mirror()" if len(c) == 8 and i == 0 else ""}.texOffs({u}, {v}).addBox({", ".join(n2(k) for k in c[1:7])})'
            pose = f'PartPose.offset({", ".join(map(n2, p))})' if not any(g) else f'PartPose.offsetAndRotation({", ".join(map(n2, tuple(p) + tuple(g)))})'
            s.append(f'        {f"PartDefinition {n} = " if n in padres else ""}{padre or "raiz"}.addOrReplaceChild("{n}", {l}, {pose});')
        s += [f'        return LayerDefinition.create(malla, {T}, {T});', '    }']
    ruta = os.path.join(JUR, 'java', 'com', 'voltaje', 'jurasico', 'client')
    os.makedirs(ruta, exist_ok=True)
    open(os.path.join(ruta, 'MallasDino.java'), 'w').write('\n'.join(s + ['}', '']))


def ver(salida, nombres):
    TT = 460
    hoja = Image.new('RGB', (TT * 3, TT * len(nombres)), (120, 146, 168))
    for j, n in enumerate(nombres):
        partes, sitios, T = montar(n)
        dibujo, paso, pieles = PIELES[n]
        esc = {'raptor': 8, 'dilofosaurio': 6, 'pteranodon': 4.8, 'braquiosaurio': 2.7, 'trex': 3.9, 'mosasaurio': 3.2, 'triceratops': 5, 'anquilosaurio': 5, 'estegosaurio': 4.6}[n]
        for i, yaw in enumerate((62, 25, 215)):
            img, glow = pintar(partes, sitios, T, dibujo, paso, pieles[i], 40 + 7 * j)
            r = bichos.dibujar(partes, sitios, img, glow, yaw, esc, TT)
            r = r if isinstance(r, Image.Image) else Image.fromarray(r)
            hoja.paste(r.convert('RGB'), (TT * i, TT * j))
    hoja.save(salida)


def main():
    if len(sys.argv) > 1 and sys.argv[1] == 'ver':
        return ver(sys.argv[2], sys.argv[3:] or list(FORMAS))
    os.makedirs(TEX, exist_ok=True)
    todos = {}
    for j, n in enumerate(FORMAS):
        todos[n] = partes, sitios, T = montar(n)
        dibujo, paso, pieles = PIELES[n]
        for i, c in enumerate(pieles):
            img, glow = pintar(partes, sitios, T, dibujo, paso, c, 40 + 7 * j)
            Image.fromarray(img, 'RGBA').save(f'{TEX}/{n}_{i}.png')
            if i == 0:
                Image.fromarray(glow, 'RGBA').save(f'{TEX}/{n}_brillo.png')
        print(n, T)
    java(todos)


if __name__ == '__main__':
    main()

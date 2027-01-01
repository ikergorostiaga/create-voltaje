"""Los trajes de Voltaje: Héroe: las piezas en 3D de cada modelo y su textura. Lo principal y lo secundario van en gris, porque el juego los pinta
del color que se elija. De aquí sale también MallasHeroe.java.
    python3 herramientas/texturas/trajes_heroe.py [ver archivo.png]
"""
import math
import os
import sys

import numpy as np
from PIL import Image

from bichos import azar, mezcla, num

AQUI = os.path.dirname(os.path.abspath(__file__))
HER = os.path.abspath(os.path.join(AQUI, '..', '..', 'heroe', 'src', 'main'))
TEX = os.path.join(HER, 'resources', 'assets', 'voltaje_heroe', 'textures', 'entity')
W = H = 256          # lo que mide la textura para el modelo; el dibujo tiene el doble de puntos
D = 2

# ------------------------------------------------------------ las formas
# caja: (grupo, dibujo, x, y, z, ancho, alto, fondo[, lo que se hincha]), en píxeles del jugador; el frente es -z y su derecha -x
#   grupos: a (color principal), b (secundario), m (metal, no cambia), l (luz)
# giro: ('g', dónde gira, giro en grados, cajas). Las piezas acabadas en _d salen también al otro lado, al revés
MIEMBRO = {'bota_d': 'pierna_d', 'espinilla_d': 'pierna_d', 'muslo_d': 'pierna_d', 'cadera': 'cuerpo', 'torso': 'cuerpo', 'espalda': 'cuerpo', 'hombro_d': 'brazo_d', 'antebrazo_d': 'brazo_d',
           'guante_d': 'brazo_d', 'casco': 'cabeza', 'antifaz': 'cabeza'}


def sim(*c):
    """La caja y su reflejo al otro lado."""
    g, e, x, y, z, w, h, d, *i = c
    return [c, (g, e, -x - w, y, z, w, h, d, *i)]


def simg(p, r, cs):
    return [('g', p, r, cs), ('g', (-p[0], p[1], p[2]), (r[0], -r[1], -r[2]), [(c[0], c[1], -c[2] - c[5], *c[3:]) for c in cs])]


CLASICO = {
    'bota_d': [('a', 'chapa', -2, 9.5, -2, 4, 2.5, 4, 0.5), ('a', 'chapa', -2, 10.3, -3.6, 4, 1.7, 1.8, 0.42), ('b', 'chapa', -2, 9, -2, 4, 0.8, 4, 0.62), ('m', 'negro', -2, 11.7, -3.4, 4, 0.5, 5.4, 0.45),
               ('l', 'luz', -1, 12.2, -1, 2, 0.35, 2), ('m', 'acero', -2.9, 10, -0.8, 0.5, 1.4, 1.6, 0.05)],
    'espinilla_d': [('a', 'chapa', -2, 5.5, -2, 4, 4.2, 4, 0.52), ('b', 'chapa', -1.2, 5.2, -3.05, 2.4, 4, 0.6), ('a', 'chapa', -0.7, 5.8, -3.35, 1.4, 2.8, 0.5), ('m', 'negro', -2, 4.6, -2, 4, 1.2, 4, 0.28),
                    ('b', 'chapa', -1.4, 3.9, -3.2, 2.8, 1.9, 1.1, 0.05), ('m', 'acero', -0.6, 4.4, -3.5, 1.2, 0.9, 0.5), ('g', (0, 6, 2.5), (8, 0, 0), [('a', 'chapa', -1.5, 0, 0, 3, 3.4, 0.7), ('l', 'luz', -0.9, 2.5, 0.6, 1.8, 0.4, 0.3)])],
    'muslo_d': [('b', 'chapa', -2, 0.3, -2, 4, 4.2, 4, 0.42), ('a', 'chapa', -2.7, 0.4, -1.8, 0.7, 3.6, 3.6, 0.12), ('b', 'chapa', -1.3, 0.8, -2.9, 2.6, 2.8, 0.6), ('m', 'acero', -2.95, 1.2, -0.9, 0.4, 1.6, 1.8)],
    'cadera': [('m', 'negro', -4, 9.2, -2, 8, 2.8, 4, 0.34), ('a', 'chapa', -1.5, 9.4, -2.75, 3, 3, 0.6), ('b', 'chapa', -1, 9.8, -3, 2, 1.1, 0.4)] + sim('b', 'chapa', -4.6, 9.1, -2.3, 1.7, 2.2, 4.6, 0.1)
              + sim('m', 'acero', -2.9, 9.5, -2.6, 1.2, 1, 0.4),
    'torso': [('a', 'chapa', -4, 0, -2, 8, 5.2, 4, 0.46), ('m', 'negro', -4, 5, -2, 8, 4.4, 4, 0.3), ('m', 'acero', -1.7, 1.5, -3.3, 3.4, 3.4, 0.8), ('l', 'reactor', -1.2, 2, -3.65, 2.4, 2.4, 0.5),
              ('b', 'chapa', -2.2, 5.7, -2.75, 4.4, 1.2, 0.6), ('b', 'chapa', -1.9, 7.2, -2.7, 3.8, 1.1, 0.55), ('a', 'chapa', -2.6, -0.7, -2.2, 5.2, 0.9, 4.4, 0.1)]
             + sim('a', 'chapa', -4.3, 0.5, -3.1, 2.6, 4.2, 1, 0.05) + sim('b', 'chapa', -4.5, 4.9, -2.6, 1.6, 2.6, 4.8, 0.02) + sim('a', 'chapa', -4.4, 7.3, -2.35, 1.3, 1.9, 4.6) + sim('l', 'luz', -3.9, 4.2, -3.25, 1.3, 0.3, 0.3),
    'espalda': [('a', 'chapa', -3.6, 0.4, 2.3, 7.2, 5, 1.1, 0.05), ('m', 'acero', -0.9, 0.6, 3.2, 1.8, 7.5, 0.7), ('b', 'chapa', -2.6, 5.8, 2.3, 5.2, 2.6, 0.7), ('l', 'luz', -0.45, 1.4, 3.85, 0.9, 2.4, 0.25)]
               + simg((-2.4, 1.2, 3.3), (14, 12, 8), [('b', 'chapa', -1.2, 0, 0, 2.4, 4.6, 0.8), ('m', 'acero', -0.8, 4.2, -0.1, 1.6, 0.9, 1.1), ('l', 'luz', -0.55, 5, 0.1, 1.1, 0.3, 0.7)]),
    'hombro_d': [('m', 'negro', -3, -2, -2, 4, 6, 4, 0.2), ('a', 'chapa', -3.5, -2.6, -2.5, 4.3, 3.8, 5, 0.25), ('b', 'chapa', -3.9, 0.9, -2.2, 1, 1.5, 4.4, 0.1), ('a', 'chapa', -3, 2.4, -2, 4, 1.7, 4, 0.34),
                 ('g', (-3.6, -2.4, 0), (0, 0, -16), [('a', 'chapa', -0.8, -0.4, -2, 1.6, 3.4, 4)]), ('m', 'acero', -3.95, -1.2, -0.8, 0.5, 1.6, 1.6)],
    'antebrazo_d': [('a', 'chapa', -3, 4, -2, 4, 4.9, 4, 0.5), ('b', 'chapa', -3.85, 4.6, -1.3, 0.8, 4, 2.6, 0.05), ('m', 'acero', -4.05, 5.2, -0.7, 0.4, 2.4, 1.4), ('l', 'luz', -4.1, 5.6, -0.3, 0.3, 1.5, 0.6), ('b', 'chapa', -3, 8.4, -2, 4, 0.7, 4, 0.62)],
    'guante_d': [('a', 'chapa', -3, 8.9, -2, 4, 1.3, 4, 0.34), ('m', 'negro', -2.9, 9.6, -1.9, 3.8, 1, 3.8, 0.1), ('l', 'reactor', -2, 10.55, -1, 2, 0.35, 2), ('b', 'chapa', -3.5, 9, -1.6, 0.5, 1, 3.2)],
    'casco': [('a', 'chapa', -4, -8, -4, 8, 8, 8, 0.55), ('a', 'chapa', -1, -9, -3.6, 2, 0.8, 7.4, 0.05), ('m', 'negro', -3, -1.4, -4.3, 6, 1.6, 3, 0.2), ('m', 'acero', -2.4, -0.4, -4.9, 4.8, 0.9, 1)]
             + sim('m', 'acero', -5, -5.4, -1.2, 0.6, 2.6, 2.6) + sim('l', 'luz', -5.2, -4.6, -0.4, 0.3, 1, 1) + sim('a', 'chapa', -4.9, -4, -4.3, 1, 3.6, 2.6, 0.1),
    'antifaz': [('b', 'chapa', -3.2, -6.9, -5.15, 6.4, 2.1, 0.8), ('b', 'chapa', -3.2, -3.9, -5.15, 6.4, 1.9, 0.8), ('b', 'chapa', -2.3, -2.1, -5.2, 4.6, 1.7, 0.8), ('b', 'chapa', -0.6, -5, -5.25, 1.2, 1.3, 0.8), ('m', 'negro', -3.2, -4.9, -4.95, 6.4, 1.1, 0.5),
                ('m', 'negro', -1.3, -1.5, -5.32, 2.6, 0.3, 0.4)] + sim('l', 'ojo', -2.9, -4.85, -5.28, 2.1, 0.75, 0.5) + sim('b', 'chapa', -3.9, -6.4, -4.9, 0.8, 4.6, 0.9),
}

CHATARRA = {
    'bota_d': [('m', 'chapon', -2, 8.8, -2, 4, 3.2, 4, 0.55), ('a', 'remaches', -2, 10, -3.8, 4, 2, 2, 0.4), ('m', 'negro', -2.3, 11.8, -3.9, 4.6, 0.5, 6.2, 0.25), ('l', 'luz', -1, 12.25, -0.8, 2, 0.3, 1.8), ('m', 'acero', -2.9, 9, 1, 0.9, 2.6, 0.9)],
    'espinilla_d': [('a', 'remaches', -2, 5.2, -2, 4, 3.8, 4, 0.48), ('m', 'acero', -1.9, 4.8, -3.1, 1, 4.6, 0.8), ('m', 'acero', 0.9, 4.8, -3.1, 1, 4.6, 0.8), ('m', 'negro', -2, 4, -2, 4, 1.4, 4, 0.22), ('b', 'remaches', -1.6, 3.6, -3.3, 3.2, 2.2, 1.2, 0.05), ('m', 'muelle', -0.7, 5, 2.4, 1.4, 4, 1.2)],
    'muslo_d': [('m', 'negro', -2, 0.2, -2, 4, 4, 4, 0.22), ('a', 'remaches', -2.6, 0.4, -2.6, 4.6, 3.3, 1.2, 0.1), ('m', 'acero', -2.9, 0.4, -0.6, 0.6, 4, 1.2), ('b', 'remaches', -2.8, 0.2, 0.9, 0.7, 2.6, 1.7)],
    'cadera': [('m', 'negro', -4, 9, -2, 8, 3, 4, 0.3), ('m', 'chapon', -4, 9.3, -2, 8, 1.3, 4, 0.55), ('a', 'remaches', -1.7, 9, -3.1, 3.4, 2.4, 0.8), ('m', 'acero', -0.7, 9.6, -3.4, 1.4, 1.2, 0.5)] + sim('b', 'remaches', -4.8, 9.6, -1.6, 0.9, 2.7, 3.2),
    'torso': [('a', 'remaches', -4, 0, -2, 8, 6.2, 4, 0.55), ('m', 'negro', -4, 6, -2, 8, 3.3, 4, 0.26), ('m', 'acero', -1.9, 1.4, -3.3, 3.8, 3.8, 0.9), ('l', 'reactor', -1.2, 2.1, -3.6, 2.4, 2.4, 0.5), ('m', 'muelle', -3.4, 6.4, -2.9, 1.1, 2.6, 1),
              ('m', 'muelle', 2.3, 6.4, -2.9, 1.1, 2.6, 1), ('m', 'chapon', -2, 6.6, -2.75, 4, 1.9, 0.6), ('m', 'acero', -3.4, -1.1, -2.6, 6.8, 1.3, 5.2, 0.1)] + sim('b', 'remaches', -4.5, 0.3, -3.2, 2.2, 2.1, 1) + sim('m', 'acero', -4, 3.6, -3.1, 1.6, 0.6, 0.6),
    'espalda': [('m', 'chapon', -3.4, 0.2, 2.3, 6.8, 7, 1.2, 0.05), ('l', 'luz', -0.5, 1, 3.5, 1, 1, 0.3)] + sim('b', 'remaches', -3.7, -1, 3.3, 2.8, 7.2, 2.7, 0.05) + sim('m', 'acero', -3.2, -2, 3.8, 1.8, 1, 1.7) + sim('m', 'negro', -3.2, 6.2, 3.8, 1.8, 1.4, 1.7)
               + sim('l', 'luz', -2.9, 7.6, 4.1, 1.2, 0.3, 1.1) + [('m', 'acero', -0.5, 2.6, 3.4, 1, 4, 1.4)],
    'hombro_d': [('m', 'negro', -3, -2, -2, 4, 6.2, 4, 0.16), ('a', 'remaches', -4, -3, -2.8, 5, 3.6, 5.6, 0.15), ('m', 'acero', -4.3, 0.4, -2, 1, 1, 4), ('m', 'muelle', -3.6, 1.2, -0.6, 0.9, 3, 1.2)],
    'antebrazo_d': [('a', 'remaches', -3, 4, -2, 4, 5, 4, 0.5), ('m', 'acero', -2.6, 3.4, -3.5, 1.4, 6.6, 1.4), ('m', 'negro', -2.5, 9.8, -3.4, 1.2, 0.9, 1.2), ('l', 'luz', -2.2, 10.6, -3.1, 0.6, 0.3, 0.6), ('m', 'muelle', -3.9, 4.6, 0, 0.8, 3.8, 0.8), ('b', 'remaches', -3, 8, -2, 4, 1, 4, 0.64)],
    'guante_d': [('m', 'chapon', -3, 8.9, -2, 4, 1.6, 4, 0.3), ('m', 'negro', -2.9, 10, -1.9, 3.8, 0.6, 3.8, 0.1), ('l', 'reactor', -1.9, 10.6, -0.9, 1.8, 0.3, 1.8)],
    'casco': [('a', 'remaches', -4, -8, -4, 8, 8, 8, 0.6), ('m', 'acero', -4, -8.9, -0.6, 8, 0.6, 1.2, 0.3), ('m', 'chapon', -4, -1.5, -4, 8, 1.6, 8, 0.72), ('m', 'acero', 4.2, -11.5, 1, 0.5, 6, 0.5), ('l', 'luz', 4.1, -12, 0.9, 0.7, 0.6, 0.7)] + sim('m', 'acero', -5.2, -5.2, -1.4, 0.8, 2.8, 2.8),
    'antifaz': [('m', 'chapon', -3.5, -6.8, -5.2, 7, 2, 0.8), ('m', 'chapon', -3.5, -3.8, -5.2, 7, 3.6, 0.8), ('m', 'negro', -3.5, -4.9, -4.95, 7, 1.2, 0.5), ('m', 'acero', -0.5, -6.6, -5.5, 1, 6, 0.5), ('m', 'negro', -2.4, -2.4, -5.35, 1.4, 1.4, 0.3), ('m', 'negro', 1, -2.4, -5.35, 1.4, 1.4, 0.3)]
               + sim('l', 'ojo', -3, -4.7, -5.3, 2, 0.8, 0.5),
}

SOMBRA = {
    'bota_d': [('a', 'seda', -2, 9, -2, 4, 3, 4, 0.34), ('a', 'seda', -1.6, 10.4, -3.5, 3.2, 1.6, 1.8, 0.25), ('m', 'negro', -2, 11.8, -3.2, 4, 0.35, 5.2, 0.3), ('l', 'luz', -0.8, 12.1, -0.8, 1.6, 0.25, 1.6), ('g', (-2.3, 9.4, 1.6), (22, -12, 0), [('b', 'seda', -0.3, -2.4, 0, 0.6, 3.2, 1.3)])],
    'espinilla_d': [('a', 'seda', -2, 5, -2, 4, 4.2, 4, 0.3), ('b', 'seda', -0.8, 4.2, -2.8, 1.6, 4.8, 0.6), ('m', 'negro', -2, 4, -2, 4, 1.3, 4, 0.2), ('l', 'luz', -2.45, 5.6, -0.25, 0.2, 2.8, 0.5)],
    'muslo_d': [('m', 'negro', -2, 0.2, -2, 4, 4.2, 4, 0.2), ('a', 'seda', -2.45, 0.3, -2, 0.7, 3.8, 4, 0.1), ('b', 'seda', -1.6, 0.8, -2.55, 2.4, 2.4, 0.5)],
    'cadera': [('m', 'negro', -4, 9, -2, 8, 3, 4, 0.24), ('b', 'seda', -4, 9.3, -2, 8, 0.9, 4, 0.4), ('l', 'luz', -0.7, 9.4, -2.6, 1.4, 0.7, 0.3)] + sim('a', 'seda', -3.6, 9.9, -2.5, 2.2, 2.6, 0.5),
    'torso': [('a', 'seda', -4, 0, -2, 8, 5.6, 4, 0.34), ('m', 'negro', -4, 5.4, -2, 8, 3.8, 4, 0.22), ('l', 'rombo', -1, 2, -2.9, 2, 2.6, 0.5), ('b', 'seda', -3.2, -0.8, -2.3, 6.4, 1.1, 4.6, 0.12)]
             + simg((-1.2, 1, -2.5), (0, 0, 24), [('b', 'seda', -2.6, -0.4, -0.35, 2.6, 0.7, 0.6)]) + simg((-1.2, 4.4, -2.5), (0, 0, -24), [('b', 'seda', -2.6, -0.3, -0.35, 2.6, 0.7, 0.6)]) + sim('a', 'seda', -3.4, 6, -2.5, 1.6, 2.8, 0.5) + sim('l', 'luz', -4.45, 2.6, -1, 0.2, 2.6, 0.5),
    'espalda': [('a', 'seda', -3, 0.3, 2.2, 6, 5.4, 0.8), ('m', 'acero', -0.5, 0.4, 2.9, 1, 7.6, 0.6), ('l', 'luz', -0.25, 1, 3.4, 0.5, 5.6, 0.2)] + simg((-2, 1, 2.9), (10, 26, 14), [('b', 'seda', -0.5, -1.6, 0, 1, 7.4, 0.5), ('b', 'seda', -0.3, 5.6, 0, 0.6, 2.4, 0.4), ('l', 'luz', -0.1, 0, 0.45, 0.2, 5, 0.15)]),
    'hombro_d': [('m', 'negro', -3, -2, -2, 4, 6, 4, 0.14), ('a', 'seda', -3.3, -2.3, -2.2, 4, 3, 4.4, 0.15), ('g', (-3.2, -2, 0), (0, 0, 32), [('b', 'seda', -3, -0.4, -1.8, 3.4, 0.7, 3.6), ('b', 'seda', -4.4, -0.3, -1, 1.5, 0.5, 2)]), ('l', 'luz', -3.55, 1.1, -1.8, 0.2, 0.4, 3.6)],
    'antebrazo_d': [('a', 'seda', -3, 4, -2, 4, 4.8, 4, 0.32), ('b', 'seda', -3.7, 4.4, -0.4, 0.6, 4.4, 0.8), ('g', (-3.5, 5, 0.6), (-26, 0, 0), [('m', 'acero', -0.25, -3.6, 0, 0.5, 4.2, 1)]), ('l', 'luz', -2.9, 5, -2.5, 0.4, 3, 0.2)],
    'guante_d': [('a', 'seda', -3, 8.8, -2, 4, 1.4, 4, 0.22), ('m', 'negro', -2.9, 9.8, -1.9, 3.8, 0.7, 3.8, 0.06), ('l', 'reactor', -1.8, 10.45, -0.8, 1.6, 0.25, 1.6)] + [('m', 'acero', -2.9 + 1.25 * i, 10.3, -2.3, 0.45, 1.3, 0.45) for i in range(3)],
    'casco': [('a', 'seda', -4, -8, -4, 8, 8, 8, 0.42), ('b', 'seda', -0.6, -9, -4.4, 1.2, 0.9, 8.6), ('m', 'negro', -3.4, -1.2, -4.2, 6.8, 1.5, 2, 0.15)] + simg((-3.6, -7.4, -0.6), (-14, 0, -12), [('a', 'seda', -0.9, -3.4, -1, 1.6, 3.8, 2), ('b', 'seda', -0.6, -5, -0.7, 1, 1.8, 1.3)]),
    'antifaz': [('a', 'seda', -3.6, -7, -4.95, 7.2, 2.4, 0.8), ('a', 'seda', -3.2, -3.7, -4.95, 6.4, 2, 0.8), ('b', 'seda', -1.8, -2.2, -5.05, 3.6, 2.1, 0.8), ('m', 'negro', -3.6, -4.8, -4.75, 7.2, 1.4, 0.5)]
               + simg((-0.7, -3.9, -5), (0, 0, 16), [('l', 'ojo', -2.8, -0.45, -0.15, 2.8, 0.75, 0.4)]),
}

COLOSO = {
    'bota_d': [('a', 'chapa', -2.8, 8.4, -2.8, 5.6, 3.6, 5.6, 0.5), ('b', 'chapa', -2.9, 9.8, -5, 5.8, 2.2, 3, 0.3), ('m', 'negro', -3.2, 11.6, -5, 6.4, 0.6, 8.4, 0.2), ('l', 'luz', -1.6, 12.2, -1.6, 3.2, 0.3, 3.2)] + [('m', 'acero', -2.9 + 2.1 * i, 11, -5.7, 1.6, 1, 1) for i in range(3)],
    'espinilla_d': [('a', 'chapa', -2.6, 4, -2.6, 5.2, 4.8, 5.2, 0.5), ('b', 'chapa', -2, 2.8, -4.2, 4, 3.4, 1.6, 0.1), ('m', 'acero', -1, 3.6, -4.6, 2, 1.6, 0.6), ('m', 'muelle', -3.9, 4, -0.8, 1, 4.6, 1.6), ('b', 'chapa', -1.4, 6.6, -3.7, 2.8, 2, 0.8)],
    'muslo_d': [('m', 'negro', -2.2, 0, -2.2, 4.4, 4, 4.4, 0.35), ('a', 'chapa', -3.5, -0.4, -2.8, 1.5, 4, 5.6, 0.15), ('a', 'chapa', -2, 0.2, -3.4, 4, 3, 1, 0.1)],
    'cadera': [('m', 'negro', -4, 8.6, -2.4, 8, 3.4, 4.8, 0.5), ('a', 'chapa', -2.2, 8.8, -4, 4.4, 3.6, 1.4, 0.1), ('l', 'luz', -0.8, 9.6, -4.25, 1.6, 0.6, 0.3)] + sim('b', 'chapa', -5.6, 8.6, -3, 2, 3, 6, 0.1),
    'torso': [('a', 'chapa', -5.2, -2, -3.4, 10.4, 7.4, 6.8, 0.5), ('m', 'negro', -4, 5, -2.4, 8, 4, 4.8, 0.55), ('m', 'acero', -2.4, 0.2, -5, 4.8, 4.8, 1.3), ('l', 'reactor', -1.7, 0.9, -5.35, 3.4, 3.4, 0.5), ('b', 'chapa', -2.6, 5.8, -3.9, 5.2, 2.6, 1, 0.1), ('b', 'chapa', -4.4, -3, -3, 8.8, 1.2, 6, 0.2)]
             + sim('a', 'chapa', -6, -1.4, -4.7, 3.3, 5.6, 1.6, 0.1) + sim('l', 'luz', -5.4, 3.4, -4.95, 1.9, 0.4, 0.3) + sim('m', 'muelle', -4.9, 5.4, -1, 1.1, 3.8, 2),
    'espalda': [('a', 'chapa', -4.6, -1.8, 3.6, 9.2, 7.4, 2, 0.1), ('m', 'acero', -1.1, -1, 5.4, 2.2, 8, 1)] + sim('b', 'chapa', -4.4, -3.4, 5.2, 2.9, 7.6, 3, 0.1) + sim('m', 'negro', -4, 4.2, 5.6, 2.1, 1.2, 2.2) + sim('l', 'luz', -3.7, 5.4, 5.9, 1.5, 0.3, 1.6) + sim('m', 'acero', -4, -4.4, 5.6, 2.1, 1, 2.2),
    'hombro_d': [('m', 'negro', -3.4, -2, -2.4, 4.8, 6.4, 4.8, 0.3), ('a', 'chapa', -6, -5, -4, 7, 5.4, 8, 0.3), ('b', 'chapa', -6.5, -0.2, -3.4, 2, 2, 6.8, 0.1), ('m', 'acero', -6.6, -3.4, -1.3, 0.5, 2.6, 2.6), ('l', 'luz', -6.8, -2.7, -0.6, 0.4, 1.2, 1.2), ('m', 'negro', -4.8, -5.8, -3, 4.4, 0.9, 6)],
    'antebrazo_d': [('a', 'chapa', -4.2, 3.6, -3.1, 6.2, 5, 6.2, 0.45), ('b', 'chapa', -4.5, 7.6, -3.3, 6.8, 1.4, 6.6, 0.3), ('m', 'muelle', -4.9, 2.8, -0.7, 1, 4.6, 1.4), ('b', 'chapa', -5.1, 4.2, -2, 0.8, 3, 4, 0.05), ('l', 'luz', -5.35, 5, -1.2, 0.3, 1.2, 2.4)],
    'guante_d': [('a', 'chapa', -4.2, 9, -3.1, 6.2, 2.6, 6.2, 0.3), ('m', 'negro', -3.9, 11, -2.8, 5.6, 2, 5.6, 0.2), ('l', 'reactor', -2.4, 13.1, -1.4, 2.8, 0.3, 2.8)] + [('m', 'acero', -4.4 + 1.65 * i, 10.2, -3.9, 1.3, 2, 1) for i in range(4)],
    'casco': [('a', 'chapa', -4, -7.6, -4, 8, 7.4, 8, 0.7), ('b', 'chapa', -1.4, -9, -4.4, 2.8, 1.4, 8.6, 0.1), ('m', 'negro', -4.4, -1.6, -4.8, 8.8, 2, 4, 0.2)] + sim('m', 'acero', -5.9, -6, -2, 1.3, 4, 4, 0.05) + sim('l', 'luz', -6.1, -4.9, -0.8, 0.3, 1.6, 1.6),
    'antifaz': [('b', 'chapa', -3.8, -6.9, -5.6, 7.6, 2.3, 1), ('b', 'chapa', -3.8, -3.6, -5.6, 7.6, 1.8, 1), ('b', 'chapa', -2.8, -2, -5.9, 5.6, 2.2, 1.3), ('m', 'negro', -3.8, -4.9, -5.3, 7.6, 1.5, 0.6), ('m', 'negro', -2.2, -1.3, -6.1, 4.4, 0.35, 0.4), ('m', 'negro', -2.2, -0.6, -6.1, 4.4, 0.35, 0.4)]
               + sim('l', 'ojo', -3.3, -4.65, -5.75, 2.6, 0.95, 0.5),
}
MODELOS = {'chatarra': CHATARRA, 'clasico': CLASICO, 'sombra': SOMBRA, 'coloso': COLOSO}
# los colores con los que salen: principal, secundario y luz
COLORES = {'chatarra': (0x9A6A48, 0x6E7A80, 0xFFB04A), 'clasico': (0xB81E24, 0xE8B030, 0x9AE8FF), 'sombra': (0x2A2838, 0x6A3AB8, 0xE05AFF), 'coloso': (0xA8282A, 0xD8A038, 0xFFE27A)}


# ------------------------------------------------------------ los dibujos
def cara(est, grupo, w, h, lado, s):
    """w y h en puntos del dibujo."""
    img = np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.1, 'abajo': 0.62, 'frente': 1.0, 'atras': 0.9, 'der': 0.9, 'izq': 0.9}[lado]
    for y in range(h):
        for x in range(w):
            r, t, u = azar(s, x, y, 5), (y + 0.5) / h, (x + 0.5) / w
            borde, chico = x == 0 or y == 0 or x == w - 1 or y == h - 1, min(w, h) <= 2
            if est in ('chapa', 'seda', 'remaches'):
                # pintura metalizada: clara arriba, con un brillo en diagonal, juntas y cantos
                v = 232 - 58 * t
                d = (x * 0.8 + y) % 23
                if est != 'remaches' and min(w, h) > 5 and (3 <= d <= 4.5 or d == 6):
                    v += 22
                if est == 'seda':
                    v = 205 - 50 * t + (8 if (x + y) % 2 else -8) * (min(w, h) > 3)
                if est == 'remaches':
                    v += (r - 0.5) * 46 - (34 if azar(s, x // 3, y // 3, 9) > 0.8 else 0)
                    if min(w, h) > 5 and (x in (1, w - 2) and y % 4 == 1 or y in (1, h - 2) and x % 4 == 1):
                        v = 255
                elif not chico and h > 7 and y == (h * 2) // 3 or not chico and est == 'chapa' and w > 9 and x == w // 2 and y > h // 3 and lado in ('frente', 'atras'):
                    v -= 62
                if not chico and borde:
                    v = min(255, v + 30) if x == 0 or y == 0 else v - 52
                col = (v + (r - 0.5) * 9,) * 3
            elif est == 'acero':
                v = mezcla((214, 222, 230), (92, 102, 116), t)
                if h > 4 and y == h // 2:
                    v = (52, 58, 68)
                if borde and not chico:
                    v = (236, 242, 248) if x == 0 or y == 0 else (62, 70, 82)
                col = v
            elif est == 'chapon':
                # chapa vieja: gris con óxido y rascones
                ox = azar(s, x // 2, y // 2, 3)
                col = mezcla(mezcla((150, 148, 144), (96, 94, 92), t), (132, 78, 42), 0.75 if ox > 0.72 else 0.28 * ox)
                if min(w, h) > 5 and (x in (1, w - 2) and y % 5 == 1):
                    col = (206, 206, 200)
                if borde and not chico:
                    col = mezcla(col, (225, 220, 210), 0.4) if x == 0 or y == 0 else mezcla(col, (20, 16, 14), 0.5)
            elif est == 'negro':
                col = (34, 38, 46) if (x + y) % 2 else (46, 51, 61)
                if h > 8 and y % 4 == 3:
                    col = (22, 25, 31)
                if borde and not chico:
                    col = (74, 82, 96) if x == 0 or y == 0 else (18, 20, 26)
            elif est == 'muelle':
                col = [(206, 212, 220), (120, 128, 140), (26, 28, 34)][(y + x // 2) % 3]
            elif est == 'reactor':
                # el reactor del pecho y el de la palma: un núcleo, un aro y los radios
                dx, dy = u - 0.5, t - 0.5
                d, a = math.hypot(dx, dy) * 2, math.atan2(dy, dx)
                v = 255 if d < 0.34 else 120 if d < 0.5 else (250 if (a * 10 / math.tau) % 1 < 0.66 else 130) if d < 0.9 else 90
                col = (v,) * 3
            elif est == 'rombo':
                v = 255 if abs(u - 0.5) + abs(t - 0.5) < 0.34 else 200 if abs(u - 0.5) + abs(t - 0.5) < 0.52 else 0
                if not v:
                    continue
                col = (v,) * 3
            else:                                  # luz y ojo
                v = 255 if 0.2 < t < 0.8 or h < 3 else 215
                if est == 'ojo' and h > 1 and y == h - 1:
                    v = 205
                col = (v,) * 3
            k = 1 if grupo == 'l' else base
            img[y, x] = (*[max(0, min(255, int(c * k))) for c in col], 255)
    return img


def entero(v):
    return int(math.ceil(v - 1e-6))


CARAS = lambda w, h, d: {'arriba': (d, 0, w, d), 'abajo': (d + w, 0, w, d), 'der': (0, d, d, h), 'frente': (d, d, w, h), 'izq': (d + w, d, d, h), 'atras': (2 * d + w, d, w, h)}


def nudos(cs):
    """Lo suelto de cada grupo en un nudo sin girar, y cada giro en el suyo: (grupo, punto, giro, cajas)."""
    r = []
    for g in 'abml':
        l = [c for c in cs if c[0] == g]
        if l:
            r.append((g, (0, 0, 0), (0, 0, 0), l))
    for c in cs:
        if c[0] == 'g':
            for g in 'abml':
                l = [q for q in c[3] if q[0] == g]
                if l:
                    r.append((g, c[1], c[2], l))
    return r


def armar(modelo):
    """Coloca las cajas en la textura y la pinta."""
    cajas, sitios = [], {}
    for p, cs in modelo.items():
        for i, (g, _, _, l) in enumerate(nudos(cs)):
            for j, c in enumerate(l):
                w, h, d = c[5:8]
                cajas.append((entero(d + h), entero(2 * (d + w)), (p, i, j), c))
    cajas.sort(key=lambda q: (-q[0], -q[1], q[2]))
    estantes = []
    img = np.zeros((H * D, W * D, 4), np.uint8)
    for alto, ancho, k, c in cajas:
        for e in estantes:
            if e[1] >= alto and e[2] + ancho <= W:
                break
        else:
            y = sum(e[1] for e in estantes)
            assert y + alto <= H, ('no cabe', k)
            e = [y, alto, 0]
            estantes.append(e)
        u, v = e[2], e[0]
        e[2] += ancho
        sitios[k] = (u, v)
        w, h, d = c[5:8]
        for lado, (x, y, a, b) in CARAS(w, h, d).items():
            x0, y0 = int(round((u + x) * D)), int(round((v + y) * D))
            x1, y1 = max(x0 + 1, int(round((u + x + a) * D))), max(y0 + 1, int(round((v + y + b) * D)))
            img[y0:y1, x0:x1] = cara(c[1], c[0], x1 - x0, y1 - y0, lado, u * 31 + v * 7 + len(lado))
    return sitios, img


def java(todos):
    f = lambda v: num(round(v, 3))
    s = ['package com.voltaje.heroe.client;', '', 'import net.minecraft.client.model.geom.PartPose;', 'import net.minecraft.client.model.geom.builders.CubeDeformation;', 'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
         'import net.minecraft.client.model.geom.builders.LayerDefinition;', 'import net.minecraft.client.model.geom.builders.MeshDefinition;', 'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
         '/** Las formas de los trajes: cada pieza tiene dentro lo de su color principal (a), el secundario (b), el metal (m) y la luz (l).', ' * Este archivo lo escribe herramientas/texturas/trajes_heroe.py: los cambios, allí. */', 'final class MallasHeroe {', '', '    private MallasHeroe() {', '    }']
    for n, (modelo, sitios) in todos.items():
        s += ['', f'    static LayerDefinition {n}() {{', '        MeshDefinition malla = new MeshDefinition();', '        PartDefinition p;']
        for pieza, cs in modelo.items():
            for otro in ((False, True) if pieza.endswith('_d') else (False,)):
                nombre = pieza[:-2] + '_i' if otro else pieza
                s.append(f'        p = malla.getRoot().addOrReplaceChild("{nombre}", CubeListBuilder.create(), PartPose.ZERO);')
                ns = nudos(cs)
                for g in sorted({q[0] for q in ns}):
                    s.append(f'        p.addOrReplaceChild("{g}", CubeListBuilder.create(), PartPose.ZERO);')
                for i, (g, pp, gg, l) in enumerate(ns):
                    c = 'CubeListBuilder.create()' + ('.mirror()' if otro else '')
                    for j, q in enumerate(l):
                        u, v = sitios[(pieza, i, j)]
                        x, y, z, w, h, d = q[2:8]
                        c += f'.texOffs({u}, {v}).addBox({", ".join(f(k) for k in ((-x - w if otro else x), y, z, w, h, d))}, new CubeDeformation({f(q[8] if len(q) > 8 else 0)}))'
                    if otro:
                        pp, gg = (-pp[0], pp[1], pp[2]), (gg[0], -gg[1], -gg[2])
                    pose = 'PartPose.ZERO' if not any(pp + gg) else f'PartPose.offsetAndRotation({", ".join(map(f, pp + tuple(math.radians(k) for k in gg)))})'
                    s.append(f'        p.getChild("{g}").addOrReplaceChild("n{i}", {c}, {pose});')
        s += [f'        return LayerDefinition.create(malla, {W}, {H});', '    }']
    s += ['}', '']
    open(os.path.join(HER, 'java', 'com', 'voltaje', 'heroe', 'client', 'MallasHeroe.java'), 'w').write('\n'.join(s))


# ------------------------------------------------------------ verlo sin abrir el juego
MIEMBROS = {'cabeza': (0, 0, 0), 'cuerpo': (0, 0, 0), 'brazo_d': (-5, 2, 0), 'brazo_i': (5, 2, 0), 'pierna_d': (-1.9, 12, 0), 'pierna_i': (1.9, 12, 0)}


def giro(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = (q for r in (rx, ry, rz) for q in (math.cos(math.radians(r)), math.sin(math.radians(r))))
    X = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Y = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); Z = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Z @ Y @ X


def dibujar(modelo, sitios, img, colores, yaw, pitch=10, escala=16, TT=(440, 620), centro=(0, 11, 0), pose=None, solo=None, fondo=(46, 50, 58)):
    """Una vista del traje. pose: {miembro: giro en grados}."""
    A, B = TT
    out, zb = np.zeros((B * A, 3)) + fondo, np.full(B * A, 1e9)
    ya, pi = math.radians(yaw), math.radians(pitch)
    R = np.array([[1, 0, 0], [0, math.cos(pi), -math.sin(pi)], [0, math.sin(pi), math.cos(pi)]]) @ np.array([[math.cos(ya), 0, math.sin(ya)], [0, 1, 0], [-math.sin(ya), 0, math.cos(ya)]])
    sol = np.array([-0.45, -0.75, -0.5]) / np.linalg.norm([-0.45, -0.75, -0.5])
    tinte = {g: np.array([(c >> 16 & 255), (c >> 8 & 255), c & 255]) / 255 for g, c in zip('abl', colores)} | {'m': np.ones(3)}
    for pieza, cs in modelo.items():
        if solo and pieza not in solo:
            continue
        for otro in ((False, True) if pieza.endswith('_d') else (False,)):
            m = MIEMBRO[pieza].replace('_d', '_i') if otro else MIEMBRO[pieza]
            M = giro(*(pose or {}).get(m, (0, 0, 0)))
            for i, (g, pp, gg, l) in enumerate(nudos(cs)):
                if otro:
                    pp, gg = (-pp[0], pp[1], pp[2]), (gg[0], -gg[1], -gg[2])
                N = giro(*gg)
                for j, c in enumerate(l):
                    x, y, z, w, h, d = c[2:8]
                    inf, (u0, v0) = c[8] if len(c) > 8 else 0, sitios[(pieza, i, j)]
                    if otro:
                        x = -x - w
                    q0, q1 = np.array([x - inf, y - inf, z - inf]), np.array([x + w + inf, y + h + inf, z + d + inf])
                    P = lambda a, b, e: np.array([(q0, q1)[a][0], (q0, q1)[b][1], (q0, q1)[e][2]])
                    caras = {'frente': (P(0, 0, 0), P(1, 0, 0), P(0, 1, 0), (0, 0, -1)), 'atras': (P(1, 0, 1), P(0, 0, 1), P(1, 1, 1), (0, 0, 1)), 'der': (P(0, 0, 1), P(0, 0, 0), P(0, 1, 1), (-1, 0, 0)),
                             'izq': (P(1, 0, 0), P(1, 0, 1), P(1, 1, 0), (1, 0, 0)), 'arriba': (P(0, 0, 1), P(1, 0, 1), P(0, 0, 0), (0, -1, 0)), 'abajo': (P(0, 1, 1), P(1, 1, 1), P(0, 1, 0), (0, 1, 0))}
                    for lado, (a, b, e, n) in caras.items():
                        n = M @ N @ np.array(n, float)
                        if (R @ n)[2] >= -1e-3:
                            continue
                        fu, fv, fw, fh = CARAS(w, h, d)[lado]
                        luz = 1 if g == 'l' else 0.5 + 0.55 * max(0, float(n @ sol))
                        nu, nv = max(2, int(np.linalg.norm(b - a) * escala * 1.6)), max(2, int(np.linalg.norm(e - a) * escala * 1.6))
                        S, T = np.meshgrid((np.arange(nu) + 0.5) / nu, (np.arange(nv) + 0.5) / nv)
                        S, T = S.ravel(), T.ravel()
                        pts = a + np.outer(S, b - a) + np.outer(T, e - a)
                        pts = (M @ (N @ pts.T + np.array(pp, float)[:, None])).T + np.array(MIEMBROS[m]) - np.array(centro)
                        q = (R @ pts.T).T
                        X, Y = (A / 2 + q[:, 0] * escala).astype(int), (B / 2 + q[:, 1] * escala).astype(int)
                        ss = 1 - S if otro and lado in ('frente', 'atras', 'arriba', 'abajo') else S
                        tx, ty = np.minimum(((u0 + fu + ss * fw) * D).astype(int), W * D - 1), np.minimum(((v0 + fv + T * fh) * D).astype(int), H * D - 1)
                        col = img[ty, tx]
                        ok = (X >= 0) & (X < A) & (Y >= 0) & (Y < B) & (col[:, 3] > 10)
                        k, z_, cc = Y[ok] * A + X[ok], q[ok, 2], col[ok, :3] * tinte[g] * luz
                        o = np.argsort(-z_)
                        k, z_, cc = k[o], z_[o], cc[o]
                        bien = z_ < zb[k] - 1e-4
                        k, z_, cc = k[bien], z_[bien], cc[bien]
                        zb[k] = z_
                        out[k] = np.clip(cc, 0, 255)
    return Image.fromarray(out.reshape(B, A, 3).astype(np.uint8))


if __name__ == '__main__':
    os.makedirs(TEX, exist_ok=True)
    todos = {}
    for n, m in MODELOS.items():
        sitios, img = armar(m)
        todos[n] = (m, sitios, img)
        Image.fromarray(img).save(os.path.join(TEX, f'traje_{n}.png'), optimize=True)
        print(n, sum(len(l) * (2 if p.endswith('_d') else 1) for p, cs in m.items() for _, _, _, l in nudos(cs)), 'cajas')
    java({n: (m, s) for n, (m, s, _) in todos.items()})
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        vuela = {'brazo_d': (35, 0, 14), 'brazo_i': (-88, 0, 0), 'pierna_d': (6, 0, 3), 'pierna_i': (-20, 0, -3)}
        hoja = Image.new('RGB', (440 * 4, 620 * 3))
        for i, (n, (m, s, img)) in enumerate(todos.items()):
            es, c = (11, (0, 9, 0)) if n == 'coloso' else (15, (0, 11, 0))
            for j, (yaw, pitch, pose) in enumerate(((25, 10, None), (205, 14, None), (-35, 8, vuela))):
                hoja.paste(dibujar(m, s, img, COLORES[n], yaw, pitch, es, centro=c, pose=pose), (440 * i, 620 * j))
        hoja.save(sys.argv[2])

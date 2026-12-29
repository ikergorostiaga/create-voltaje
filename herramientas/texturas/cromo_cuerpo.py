"""El cromo que se ve en el cuerpo (Voltaje: Cromo): las piezas en 3D de cada implante, su textura en las tres calidades y lo que les brilla.
Las medidas están solo aquí: de aquí sale también MallasCromo.java.
    python3 herramientas/texturas/cromo_cuerpo.py [ver carpeta]
"""
import math
import os
import sys

import numpy as np
from PIL import Image

from bichos import azar, mezcla, num

AQUI = os.path.dirname(os.path.abspath(__file__))
CRO = os.path.abspath(os.path.join(AQUI, '..', '..', 'cromo', 'src', 'main'))
TEX = os.path.join(CRO, 'resources', 'assets', 'voltaje_cromo', 'textures', 'entity')
W = H = 128          # lo que mide la textura para el modelo; el dibujo tiene el doble de puntos
D = 2

VERDE, ROJO, CIAN, ROSA, AMBAR, AZUL = (70, 255, 140), (255, 58, 66), (50, 232, 255), (255, 60, 190), (255, 178, 46), (70, 140, 255)
COLOR = {'verde': VERDE, 'rojo': ROJO, 'cian': CIAN, 'rosa': ROSA, 'ambar': AMBAR, 'azul': AZUL}

# ------------------------------------------------------------ las formas
# caja: (material, x, y, z, ancho, alto, fondo[, lo que se hincha]), en píxeles del jugador; el frente es -z y su derecha -x
# pieza: (nombre, miembro, dónde gira, giro, cajas). Las acabadas en _d salen también al otro lado, al revés


def brazo(fino):
    """Lo de los brazos: el de los modelos finos mide un píxel menos."""
    x, w = (-2, 3) if fino else (-3, 4)
    s = '_fino' if fino else ''
    return [
        ('piel_blindada_hombro' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('placa', x - 0.5, -2.5, -2.5, w + 0.5, 3, 5, 0.12), ('filo', x - 1, 0.5, -2, 0.5, 1, 4, 0), ('luz:ambar', x - 0.5, -1, -2.5, 0.5, 0.5, 5, 0.16)]),
        ('piel_blindada_antebrazo' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('placa', x - 0.5, 4.5, -2, 1, 4.5, 4, 0.2), ('luz:ambar', x - 0.5, 6, -0.5, 0.5, 1.5, 1, 0.24), ('filo', x, 4, -2, w, 0.5, 4, 0.34)]),
        ('nanobots_brazo' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('vena:azul', x, -2, -2, w, 12, 4, 0.31)]),
        ('camuflaje_brazo' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('negro', x - 0.5, 1.5, -1, 1, 2, 2, 0.1), ('luz:rosa', x - 1, 2, -0.5, 0.5, 1, 1, 0)]),
        # las cuchillas: la funda del antebrazo, con su ranura, y la hoja que sale de ella (el juego la estira y la gira)
        ('cuchillas_mantis' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('cromo', x, 3.5, -2, w, 1, 4, 0.36), ('titanio', x - 0.5, 4, -2, 1.5, 5, 1.5, 0.22), ('titanio', x - 0.5, 4, 0.5, 1.5, 5, 1.5, 0.22), ('negro', x - 0.5, 4, -0.5, 1, 5, 1, 0.1),
                                                                          ('cromo', x - 1, 3, -1, 1.5, 1.5, 2, 0.1), ('luz:rosa', x - 0.5, 5, -2.5, 1, 3, 0.5, 0), ('filo', x, 9, -2, w, 0.5, 4, 0.34)]),
        ('cuchillas_mantis_hoja' + s + '_d', 'brazo_d', (x - 0.8, 4, 0), (0, 0, 0), [('cromo', -0.35, 0, -0.8, 0.7, 9, 1.6, 0), ('cromo', -0.25, 8.6, -1.6, 0.5, 6, 1.8, 0), ('cromo', -0.2, 14, -2.6, 0.4, 5, 1.6, 0),
                                                                                    ('luz:rosa', -0.12, 1, -1.2, 0.24, 8, 0.4, 0), ('luz:rosa', -0.12, 8.6, -2, 0.24, 6, 0.4, 0), ('luz:rosa', -0.12, 14, -3, 0.24, 5.4, 0.4, 0)]),
        # los brazos de gorila: el puño enorme, los nudillos y los pistones
        ('brazos_gorila' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('titanio', x, 5, -2, w, 5.5, 4, 0.75), ('cromo', x, 9, -2, w, 2, 4, 1.0), ('cromo', x - 0.5, 10.5, -2.5, 1.4, 1.6, 2, 0.2), ('cromo', x + w - 1, 10.5, -2.5, 1.4, 1.6, 2, 0.2),
                                                                      ('negro', x, 2.5, -2, w, 2, 4, 0.3), ('cromo', x - 1, 0, -1.5, 0.7, 5, 0.7, 0), ('cromo', x - 1, 0, 0.8, 0.7, 5, 0.7, 0), ('titanio', x - 0.5, -2.5, -2, 2, 3, 4, 0.55),
                                                                      ('luz:ambar', x, 7, -3, w, 0.6, 0.4, 0.1), ('luz:ambar', x - 1, 6, -1.5, 0.4, 3, 0.6, 0), ('luz:ambar', x - 1, 6, 0.9, 0.4, 3, 0.6, 0)]),
        # el látigo: el emisor de la muñeca y la bobina
        ('latigo_energia' + s + '_d', 'brazo_d', (0, 0, 0), (0, 0, 0), [('cromo', x, 7.5, -2, w, 1.5, 4, 0.4), ('rejilla:cian', x, 4, -2, w, 3, 4, 0.3), ('negro', x, 3, -2, w, 1, 4, 0.38), ('cromo', x - 1, 5, -1, 1, 4.5, 2, 0),
                                                                       ('lente:cian', x - 1, 9.5, -1, 1, 1, 2, 0.05), ('filo', x, 9, -2, w, 0.4, 4, 0.36)]),
        # el lanzamisiles va solo en el izquierdo: la caja con sus seis tubos
        ('lanzamisiles' + s, 'brazo_i', (0, 0, 0), (0, 0, 0), [('titanio', x + w + 2 - (1 if fino else 0) - 1, 2, -2, 2.2, 6, 4, 0.1), ('negro', -1, 3, -2, w, 1, 4, 0.3), ('negro', -1, 6.5, -2, w, 1, 4, 0.3), ('filo', x + w + 2 - (1 if fino else 0) - 1, 1.5, -1.5, 2, 0.5, 3, 0.1)]
         + [('luz:rojo', x + w + 1.2 - (1 if fino else 0) + 0.9 * a, 8, -1.7 + 1.25 * b, 0.7, 0.5, 0.8, 0) for a in range(2) for b in range(3)] + [('luz:rojo', x + w + 3.2 - (1 if fino else 0), 3, -0.5, 0.3, 3, 1, 0)]),
    ]


PIEZAS = [
    # el ojo nocturno: un aro alrededor del ojo, con la lente verde, y el cable que va a la sien
    ('ojo_nocturno_d', 'cabeza', (0, 0, 0), (0, 0, 0), [('negro', -3.5, -5, -4.5, 3, 3, 0.5, 0.05), ('cromo', -3.5, -5.5, -4.5, 3, 0.5, 1, 0.06), ('cromo', -4, -5, -4.5, 0.5, 2.5, 1, 0.06),
                                                        ('lente:verde', -3, -4.5, -5, 2, 2, 0.5, 0), ('cromo', -4.5, -5, -3.5, 0.5, 1.5, 4, 0.1), ('luz:verde', -5, -4.5, -1.5, 0.5, 0.5, 1.5, 0)]),
    # el táctico: un objetivo que sale, con su lente roja, y la placa de la sien con la antena
    ('ojo_tactico_d', 'cabeza', (0, 0, 0), (0, 0, 0), [('cromo', -3.5, -5, -5.5, 3, 3, 1.5, 0), ('negro', -3, -4.5, -6, 2, 2, 0.5, 0.1), ('lente:rojo', -3, -4.5, -6.5, 2, 2, 0.5, -0.12),
                                                       ('placa', -4.5, -6.5, -4, 0.5, 4, 5, 0.1), ('filo', -4.5, -6.5, 1, 0.5, 2, 1.5, 0.08), ('luz:rojo', -5, -5.5, -2.5, 0.5, 1, 2, 0), ('cromo', -5, -9.5, 0.5, 0.5, 4, 0.5, 0)]),
    # los pulmones: dos rejillas en el pecho y los tubos del cuello
    ('branquias', 'cuerpo', (0, 0, 0), (0, 0, 0), [('cromo', -4, 1, -2.5, 2.5, 4, 0.5, 0.1), ('cromo', 1.5, 1, -2.5, 2.5, 4, 0.5, 0.1), ('rejilla:cian', -3.5, 1.5, -3, 1.5, 3, 0.5, 0.1), ('rejilla:cian', 2, 1.5, -3, 1.5, 3, 0.5, 0.1),
                                                   ('goma', -3.5, -0.5, -3, 1, 2, 1, 0), ('goma', 2.5, -0.5, -3, 1, 2, 1, 0), ('cromo', -4.5, -0.5, -2.5, 9, 1, 5, 0.05)]),
    # el segundo corazón: un reactor rojo con cuatro garras
    ('segundo_corazon', 'cuerpo', (0, 0, 0), (0, 0, 0), [('negro', -1.5, 2, -2.5, 3, 3, 0.5, 0.12), ('lente:rojo', -1, 2.5, -3.5, 2, 2, 1, -0.05), ('cromo', -2, 1.5, -3, 1, 1, 1, 0), ('cromo', 1, 1.5, -3, 1, 1, 1, 0),
                                                         ('cromo', -2, 4.5, -3, 1, 1, 1, 0), ('cromo', 1, 4.5, -3, 1, 1, 1, 0), ('luz:rojo', -0.5, 5, -2.5, 1, 1.5, 0.5, 0.08)]),
    # el digestor: la chapa de la tripa con su ventana
    ('digestor', 'cuerpo', (0, 0, 0), (0, 0, 0), [('cromo', -3, 7, -2.5, 6, 3.5, 0.5, 0.12), ('lente:verde', -1, 7.5, -3, 2, 2, 0.5, 0.05), ('filo', -2.5, 8, -3, 1, 1, 0.5, 0), ('filo', 1.5, 8, -3, 1, 1, 0.5, 0), ('goma', -2.5, 10, -3, 5, 0.5, 0.5, 0)]),
    # los nanobots: circuitos que brillan en el cuello y los brazos
    ('nanobots', 'cuerpo', (0, 0, 0), (0, 0, 0), [('vena:azul', -4, 0, -2, 8, 12, 4, 0.31)]),
    ('nanobots_cara', 'cabeza', (0, 0, 0), (0, 0, 0), [('venacara:azul', -4, -8, -4, 8, 8, 8, 0.08)]),
    # la piel blindada: el peto partido, el cuello y las caderas
    ('piel_blindada', 'cuerpo', (0, 0, 0), (0, 0, 0), [('placa', -4, 0.5, -2.5, 3.5, 5.5, 0.5, 0.06), ('placa', 0.5, 0.5, -2.5, 3.5, 5.5, 0.5, 0.06), ('placa', -4, 0.5, 2, 8, 6, 0.5, 0.06), ('filo', -3.5, 6.5, -2.5, 7, 0.5, 0.5, 0.05),
                                                       ('placa', -4.5, 7, -2, 0.5, 4, 4, 0.08), ('placa', 4, 7, -2, 0.5, 4, 4, 0.08), ('luz:ambar', -3.5, 1.5, -3, 1.5, 0.5, 0.5, -0.02), ('luz:ambar', 2, 1.5, -3, 1.5, 0.5, 0.5, -0.02)]),
    ('piel_blindada_cara_d', 'cabeza', (0, 0, 0), (0, 0, 0), [('placa', -4.5, -2.5, -4.5, 1, 2, 5, 0.04), ('filo', -4.5, -0.5, -4.5, 3, 0.5, 1, 0.05)]),
    ('piel_blindada_muslo_d', 'pierna_d', (0, 0, 0), (0, 0, 0), [('placa', -2.5, 1, -2.5, 3.5, 4.5, 1, 0.06), ('filo', -2.5, 5.5, -2.5, 3.5, 0.5, 1, 0)]),
    # el camuflaje: emisores en los hombros, la cadera y la espalda
    ('camuflaje', 'cuerpo', (0, 0, 0), (0, 0, 0), [('negro', -3.5, 10, -2.5, 1.5, 1.5, 0.5, 0.1), ('negro', 2, 10, -2.5, 1.5, 1.5, 0.5, 0.1), ('luz:rosa', -3, 10.5, -3, 0.5, 0.5, 0.5, 0.05), ('luz:rosa', 2.5, 10.5, -3, 0.5, 0.5, 0.5, 0.05),
                                                   ('negro', -3.5, 1, 2, 2, 2, 0.5, 0.12), ('negro', 1.5, 1, 2, 2, 2, 0.5, 0.12), ('luz:rosa', -3, 1.5, 2.5, 1, 1, 0.5, 0), ('luz:rosa', 2, 1.5, 2.5, 1, 1, 0.5, 0)]),
    # la columna: cinco vértebras con su luz, y las costillas
    ('columna_bateria', 'cuerpo', (0, 0, 0), (0, 0, 0), [('negro', -0.5, 0, 2, 1, 11.5, 1, 0)] + [c for i in range(5) for c in (
        ('cromo', -1.5, 0.5 + i * 2.2, 2.2, 3, 1.5, 1.2, 0), ('luz:cian', -0.5, 1 + i * 2.2, 3.4, 1, 0.5, 0.5, 0), ('filo', -3 + (i > 2) * 0.5, 0.8 + i * 2.2, 2.1, 6 - (i > 2), 0.5, 0.4, 0))] + [('cromo', -1, -1.5, 2.1, 2, 1.5, 1, 0)]),
    # las piernas de resorte: el muelle de la pantorrilla, la rodillera y el tobillo
    ('piernas_resorte_d', 'pierna_d', (0, 0, 0), (0, 0, 0), [('cromo', -2, 4.5, -2.5, 4, 2.5, 0.5, 0.15), ('filo', -1, 5, -3, 2, 1.5, 0.5, 0), ('cromo', -2, 10, -2, 4, 1, 4, 0.35), ('cromo', -1, 4, 2, 2, 1.5, 1.5, 0), ('negro', -0.5, 5.5, 2.5, 1, 5, 1, 0),
                                                             ('muelle', -1, 6, 2, 2, 3.5, 2, 0), ('cromo', -1, 9.5, 2, 2, 1.5, 1.5, 0), ('luz:verde', -2.5, 5, -1, 0.5, 1, 1, 0.05)]),
    # las de titanio: la pierna entera de metal, con cuchillas y luces
    ('piernas_titanio_d', 'pierna_d', (0, 0, 0), (0, 0, 0), [('titanio', -2, 0, -2, 4, 6, 4, 0.33), ('negro', -2, 5.5, -2, 4, 2, 4, 0.2), ('titanio', -2, 7, -2, 4, 4, 4, 0.36), ('cromo', -1.5, 4.5, -3.5, 3, 3, 1, 0), ('titanio', -1, 7.5, -4, 2, 4, 1.5, 0),
                                                             ('luz:cian', -2.5, 1, -0.5, 0.5, 4, 0.5, 0.1), ('luz:cian', -2.5, 7.5, -0.5, 0.5, 3, 0.5, 0.12), ('luz:cian', -0.5, 5.5, -4, 1, 1, 0.5, 0), ('cromo', -2, 11, -4, 4, 1, 6.5, 0.36),
                                                             ('filo', -1, 6.5, 2.5, 2, 5, 1, 0), ('cromo', -0.5, 2.5, 2.5, 1, 4, 0.5, 0.1)]),
    # el acelerador: el módulo de la nuca, con sus aletas
    ('acelerador', 'cuerpo', (0, 0, 0), (0, 0, 0), [('titanio', -2.5, -1, 2.1, 5, 2.5, 1.6, 0.1), ('luz:cian', -2, -0.5, 3.7, 1, 1.5, 0.4, 0), ('luz:cian', 1, -0.5, 3.7, 1, 1.5, 0.4, 0), ('filo', -4, -0.6, 2.4, 1.4, 0.4, 1, 0), ('filo', 2.6, -0.6, 2.4, 1.4, 0.4, 1, 0),
                                                    ('filo', -4, 0.6, 2.4, 1.4, 0.4, 1, 0), ('filo', 2.6, 0.6, 2.4, 1.4, 0.4, 1, 0)]),
    ('acelerador_nuca', 'cabeza', (0, 0, 0), (0, 0, 0), [('negro', -2, -4, 4, 4, 3, 0.6, 0.05), ('luz:cian', -1.5, -3.5, 4.6, 0.6, 2, 0.3, 0), ('luz:cian', -0.3, -3.5, 4.6, 0.6, 2, 0.3, 0), ('luz:cian', 0.9, -3.5, 4.6, 0.6, 2, 0.3, 0)]),
    # el berserker: la visera de la frente y la mandíbula con dientes
    ('berserker', 'cabeza', (0, 0, 0), (0, 0, 0), [('titanio', -4, -8, -4, 8, 1.6, 5, 0.35), ('filo', -1, -9.2, -4.6, 2, 2.4, 1.4, 0), ('luz:rojo', -3.5, -7.6, -4.7, 2.2, 0.5, 0.4, 0), ('luz:rojo', 1.3, -7.6, -4.7, 2.2, 0.5, 0.4, 0),
                                                   ('cromo', -2.5, -1.4, -4.7, 5, 1.4, 0.8, 0.05), ('muelle', -2, -2, -4.6, 4, 0.7, 0.5, 0)]),
    # la cubierta de hackeo: el puerto de la sien izquierda y los cables que bajan al cuello
    ('cubierta_hackeo', 'cabeza', (0, 0, 0), (0, 0, 0), [('negro', 4, -5, -1.5, 0.8, 3.5, 4, 0.05), ('luz:verde', 4.8, -4.5, -1, 0.3, 0.5, 3, 0), ('luz:verde', 4.8, -3.3, -1, 0.3, 0.5, 2, 0), ('cromo', 4.2, -8.5, 1, 0.6, 3.6, 0.6, 0), ('luz:verde', 4.2, -9.1, 1, 0.6, 0.6, 0.6, 0.02),
                                                         ('goma', 4, -1.8, 0, 0.7, 2.2, 0.7, 0), ('goma', 4, -1.8, 1.4, 0.7, 2.2, 0.7, 0)]),
] + brazo(False) + brazo(True)

# ------------------------------------------------------------ los materiales
PAL = {
    'comun': dict(alto=(236, 242, 248), medio=(158, 172, 188), linea=(40, 46, 58), suelo=(112, 122, 138), filo=(70, 80, 96), filo2=(120, 134, 152), placa=(96, 106, 120), placa2=(140, 152, 168)),
    'raro': dict(alto=(222, 244, 255), medio=(104, 150, 196), linea=(16, 28, 56), suelo=(66, 98, 140), filo=(24, 150, 220), filo2=(110, 216, 255), placa=(48, 62, 92), placa2=(84, 106, 148)),
    'legendario': dict(alto=(255, 248, 214), medio=(232, 180, 78), linea=(92, 48, 14), suelo=(176, 116, 40), filo=(255, 206, 92), filo2=(255, 240, 180), placa=(52, 46, 50), placa2=(92, 82, 82)),
}


def cromado(t, p):
    """El reflejo del cromo: cielo claro, la raya oscura del horizonte y el suelo."""
    if t < 0.42:
        return mezcla(p['alto'], p['medio'], t / 0.42)
    if t < 0.56:
        return mezcla(p['medio'], p['linea'], (t - 0.42) / 0.14)
    return mezcla(p['linea'], p['suelo'], min(1, (t - 0.56) / 0.3))


def cara(mat, w, h, lado, s, p):
    """w y h en puntos del dibujo. Devuelve el color y lo que brilla."""
    img, glow = np.zeros((h, w, 4), np.uint8), np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.14, 'abajo': 0.6, 'frente': 1.0, 'atras': 0.9, 'der': 0.92, 'izq': 0.92}[lado]
    tipo, _, color = mat.partition(':')
    luz = COLOR.get(color, CIAN)
    for y in range(h):
        for x in range(w):
            r = azar(s, x, y, 5)
            borde = x == 0 or y == 0 or x == w - 1 or y == h - 1
            t = (y + 0.5) / h
            brilla, col, a = 0, None, 255
            if tipo in ('cromo', 'titanio'):
                tt = t if lado in ('frente', 'atras', 'der', 'izq') else (0.12 + 0.2 * (x + 0.5) / w if lado == 'arriba' else 0.8)
                if h <= 3 and lado not in ('arriba', 'abajo'):
                    tt = 0.15 + 0.6 * t
                # el horizonte se ondula un poco
                col = cromado(min(1, max(0, tt + 0.05 * math.sin(x * 1.1 + s))), p)
                if tipo == 'titanio':
                    col = mezcla(col, p['placa'], 0.35)
                    if h > 5 and (y == h // 3 or y == h - 3):
                        col = mezcla(col, p['linea'], 0.75)
                    if w > 5 and x == w // 2 and y > h // 3:
                        col = mezcla(col, p['linea'], 0.55)
                if (x == 0 or y == 0) and min(w, h) > 2:
                    col = mezcla(col, p['alto'], 0.45)
                elif (x == w - 1 or y == h - 1) and min(w, h) > 2:
                    col = mezcla(col, p['linea'], 0.5)
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.06 + 0.01)
            elif tipo == 'placa':
                col = mezcla(p['placa2'], p['placa'], t)
                if y % 5 == 4 and h > 6:
                    col = mezcla(col, (6, 8, 12), 0.6)
                elif y % 5 == 0 and h > 6:
                    col = mezcla(col, p['alto'], 0.25)
                if borde and min(w, h) > 2:
                    col = mezcla(col, p['filo2'], 0.5) if x == 0 or y == 0 else mezcla(col, (6, 8, 12), 0.5)
                if min(w, h) > 5 and (x, y) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
                    col = p['alto']
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.07 + 0.01)
            elif tipo == 'filo':
                col = mezcla(p['filo2'], p['filo'], min(1, t * 1.3 + 0.15 * r))
                if borde and (x == w - 1 or y == h - 1) and min(w, h) > 2:
                    col = mezcla(col, (10, 10, 16), 0.4)
            elif tipo == 'negro':
                col = (30, 34, 42) if (x + y) % 2 else (42, 47, 57)
                if borde and min(w, h) > 2:
                    col = (84, 94, 110) if x == 0 or y == 0 else (14, 16, 22)
            elif tipo == 'goma':
                col = (26, 28, 34) if y % 2 else (58, 64, 76)
            elif tipo == 'muelle':
                k = (y + (x // 2)) % 3
                col = [p['alto'], p['medio'], (20, 22, 28)][k]
            elif tipo == 'rejilla':
                col, brilla = ((14, 18, 24), 0) if y % 2 == 0 or x == 0 or x == w - 1 else (mezcla(luz, (255, 255, 255), 0.25), 0.95)
            elif tipo == 'luz':
                col, brilla = mezcla(luz, (255, 255, 255), 0.05 + 0.3 * (0.3 < t < 0.7) * (min(w, h) > 1)), 1
            elif tipo == 'lente':
                d = math.hypot((x + 0.5) / w - 0.42, (y + 0.5) / h - 0.38)
                if borde and min(w, h) > 3 and (x, y) in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
                    col = (20, 22, 28)
                else:
                    col = mezcla(mezcla(luz, (255, 255, 255), 0.85), mezcla(luz, (10, 0, 10), 0.45), min(1, d * 1.9))
                    brilla = 1 - 0.35 * min(1, d * 1.6)
            elif tipo in ('vena', 'venacara'):
                # circuitos: rectas que bajan y hacen codos, y un punto al final
                if lado in ('arriba', 'abajo') or tipo == 'venacara' and lado in ('atras', 'frente'):
                    a = 0
                else:
                    a = 0
                    for k in range(max(1, w // 4)):
                        x0 = int((k + 0.5) * w / max(1, w // 4) + 2 * azar(s, k, 1) - 1)
                        codo = int(h * (0.25 + 0.35 * azar(s, k, 2)))
                        des = 1 if azar(s, k, 3) > 0.5 else -1
                        arr, aba = int(h * 0.1 * azar(s, k, 5)), int(h * (0.62 + 0.35 * azar(s, k, 4)))
                        if tipo == 'venacara':
                            arr = h // 2
                            codo = int(h * 0.7)
                        xx = x0 if y < codo else x0 + des * min(3, y - codo + 1)
                        if arr <= y <= aba and x == xx or y == aba and abs(x - xx) <= 1:
                            a, brilla, col = 255, 0.85, mezcla(luz, (255, 255, 255), 0.15 + 0.45 * ((y * 7 + k * 5) % 9 < 2))
            if a == 0 or col is None:
                continue
            col = tuple(max(0, min(255, v * (base if brilla < 0.4 else 1))) for v in col)
            img[y, x] = (*map(int, col), 255)
            if brilla > 0.05:
                glow[y, x] = (*[int(v * brilla) for v in col], 255)
    return img, glow


# ------------------------------------------------------------ colocarlo todo en la textura
def entero(v):
    return int(math.ceil(v - 1e-6))


def empaquetar():
    cajas, sitios = [], {}
    for n, _, _, _, cs in PIEZAS:
        for i, c in enumerate(cs):
            w, h, d = c[4:7]
            cajas.append((entero(d + h), entero(2 * (d + w)), n, i))
    cajas.sort(reverse=True)
    estantes = []
    for alto, ancho, n, i in cajas:
        for e in estantes:
            if e[1] >= alto and e[2] + ancho <= W:
                break
        else:
            y = sum(e[1] for e in estantes)
            assert y + alto <= H, ('no cabe', n, y + alto)
            e = [y, alto, 0]
            estantes.append(e)
        sitios[(n, i)] = (e[2], e[0])
        e[2] += ancho
    return sitios, sum(e[1] for e in estantes)


CARAS = lambda w, h, d: {'arriba': (d, 0, w, d), 'abajo': (d + w, 0, w, d), 'der': (0, d, d, h), 'frente': (d, d, w, h), 'izq': (d + w, d, d, h), 'atras': (2 * d + w, d, w, h)}


def pintar(sitios, p):
    img, glow = np.zeros((H * D, W * D, 4), np.uint8), np.zeros((H * D, W * D, 4), np.uint8)
    for n, _, _, _, cs in PIEZAS:
        for i, c in enumerate(cs):
            w, h, d = c[4:7]
            u, v = sitios[(n, i)]
            for lado, (x, y, a, b) in CARAS(w, h, d).items():
                x0, y0 = int(round((u + x) * D)), int(round((v + y) * D))
                x1, y1 = max(x0 + 1, int(round((u + x + a) * D))), max(y0 + 1, int(round((v + y + b) * D)))
                g, l = cara(c[0], x1 - x0, y1 - y0, lado, u * 31 + v * 7 + len(lado), p)
                img[y0:y1, x0:x1] = g
                glow[y0:y1, x0:x1] = l
    return img, glow


def java(sitios):
    s = ['package com.voltaje.cromo.client;', '', 'import net.minecraft.client.model.geom.PartPose;', 'import net.minecraft.client.model.geom.builders.CubeDeformation;',
         'import net.minecraft.client.model.geom.builders.CubeListBuilder;', 'import net.minecraft.client.model.geom.builders.LayerDefinition;', 'import net.minecraft.client.model.geom.builders.MeshDefinition;',
         'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
         '/** Las piezas de cromo que se ven en el cuerpo. Este archivo lo escribe herramientas/texturas/cromo_cuerpo.py: los cambios, allí. */', 'final class MallasCromo {', '',
         '    /** El nombre de cada pieza y el miembro al que va pegada. */', '    static final String[][] PIEZAS = {']
    lista, cuerpo = [], []
    f = lambda v: num(round(v, 3))
    for n, miembro, p, g, cs in PIEZAS:
        for otro in ((False, True) if n.endswith('_d') else (False,)):
            nn, mm = (n[:-2] + '_i', miembro.replace('_d', '_i')) if otro else (n, miembro)
            lista.append(f'            {{ "{nn}", "{mm}" }},')
            l = 'CubeListBuilder.create()' + ('.mirror()' if otro else '')
            for i, c in enumerate(cs):
                u, v = sitios[(n, i)]
                x, y, z, w, h, d = c[1:7]
                l += f'\n                .texOffs({u}, {v}).addBox({", ".join(f(k) for k in ((-x - w if otro else x), y, z, w, h, d))}, new CubeDeformation({f(c[7])}))'
            pp, gg = ((-p[0], p[1], p[2]), (g[0], -g[1], -g[2])) if otro else (p, g)
            pose = 'PartPose.ZERO' if not any(p + g) else f'PartPose.offsetAndRotation({", ".join(map(f, pp + gg))})'
            cuerpo.append(f'        raiz.addOrReplaceChild("{nn}", {l}, {pose});')
    s += lista + ['    };', '', '    private MallasCromo() {', '    }', '', '    static LayerDefinition crear() {', '        MeshDefinition malla = new MeshDefinition();', '        PartDefinition raiz = malla.getRoot();'] + cuerpo
    s += [f'        return LayerDefinition.create(malla, {W}, {H});', '    }', '}', '']
    open(os.path.join(CRO, 'java', 'com', 'voltaje', 'cromo', 'client', 'MallasCromo.java'), 'w').write('\n'.join(s))


# ------------------------------------------------------------ verlo sin abrir el juego
MIEMBROS = {'cabeza': (0, 0, 0), 'cuerpo': (0, 0, 0), 'brazo_d': (-5, 2, 0), 'brazo_i': (5, 2, 0), 'pierna_d': (-1.9, 12, 0), 'pierna_i': (1.9, 12, 0)}
MANIQUI = [('cabeza', -4, -8, -4, 8, 8, 8), ('cuerpo', -4, 0, -2, 8, 12, 4), ('brazo_d', -3, -2, -2, 4, 12, 4), ('brazo_i', -1, -2, -2, 4, 12, 4), ('pierna_d', -2, 0, -2, 4, 12, 4), ('pierna_i', -2, 0, -2, 4, 12, 4)]


def dibujar(sitios, img, glow, piezas, yaw, pitch=12, escala=14, noche=False, maniqui=True, TT=(560, 640), centro=12):
    """Una vista del maniquí con esas piezas (los nombres por los que empiezan)."""
    A, B = TT
    out, zb = np.zeros((B, A, 3), float) + (14 if noche else 46), np.full((B, A), 1e9)
    ya, pi = math.radians(yaw), math.radians(pitch)
    R = np.array([[1, 0, 0], [0, math.cos(pi), -math.sin(pi)], [0, math.sin(pi), math.cos(pi)]]) @ np.array([[math.cos(ya), 0, math.sin(ya)], [0, 1, 0], [-math.sin(ya), 0, math.cos(ya)]])
    sol = np.array([-0.4, -0.75, -0.55]) / np.linalg.norm([-0.4, -0.75, -0.55])

    def caja(o, x, y, z, w, h, d, inf, tex, uv, espejo):
        x0, y0, z0, x1, y1, z1 = x - inf, y - inf, z - inf, x + w + inf, y + h + inf, z + d + inf
        P = lambda a, b, c: np.array(o) + (a, b, c)
        # cara: esquina de su (0,0), hacia la derecha del dibujo, hacia abajo, y la normal
        q = {'frente': (P(x0, y0, z0), P(x1, y0, z0), P(x0, y1, z0), (0, 0, -1)), 'atras': (P(x1, y0, z1), P(x0, y0, z1), P(x1, y1, z1), (0, 0, 1)),
             'der': (P(x0, y0, z1), P(x0, y0, z0), P(x0, y1, z1), (-1, 0, 0)), 'izq': (P(x1, y0, z0), P(x1, y0, z1), P(x1, y1, z0), (1, 0, 0)),
             'arriba': (P(x0, y0, z1), P(x1, y0, z1), P(x0, y0, z0), (0, -1, 0)), 'abajo': (P(x0, y1, z1), P(x1, y1, z1), P(x0, y1, z0), (0, 1, 0))}
        for lado, (a, b, c, n) in q.items():
            if (R @ np.array(n, float))[2] >= -1e-3:
                continue
            fu, fv, fw, fh = CARAS(w, h, d)[lado]
            lu = 0.55 + 0.45 * max(0, float(np.dot(n, sol)))
            du, dv = b - a, c - a
            nu, nv = max(2, int(np.linalg.norm(du) * escala * 1.5)), max(2, int(np.linalg.norm(dv) * escala * 1.5))
            for j in range(nv):
                for i in range(nu):
                    s, t = (i + 0.5) / nu, (j + 0.5) / nv
                    p = R @ (a + du * s + dv * t - np.array([0, centro, 0]))
                    X, Y = int(A / 2 + p[0] * escala), int(B / 2 + p[1] * escala)
                    if not (0 <= X < A and 0 <= Y < B) or p[2] >= zb[Y, X] - 1e-4:
                        continue
                    if tex is None:
                        col, g = np.array([150, 116, 96] if o[1] != 12 else [70, 80, 110], float), 0
                    else:
                        ss = 1 - s if espejo and lado in ('frente', 'atras', 'arriba', 'abajo') else s
                        tx, ty = int((uv[0] + fu + ss * fw) * D), int((uv[1] + fv + t * fh) * D)
                        c4 = img[min(ty, H * D - 1), min(tx, W * D - 1)]
                        if c4[3] < 10:
                            continue
                        col, g = c4[:3].astype(float), glow[min(ty, H * D - 1), min(tx, W * D - 1)][:3].astype(float)
                    zb[Y, X] = p[2]
                    out[Y, X] = np.clip(col * lu * (0.14 if noche else 1) + g, 0, 255)

    if maniqui:
        for m, *c in MANIQUI:
            caja(MIEMBROS[m], *c, 0, None, None, False)
    for n, miembro, p, g, cs in PIEZAS:
        if '_fino' in n or not any(n.startswith(q) for q in piezas):
            continue
        for otro in ((False, True) if n.endswith('_d') else (False,)):
            # los ojos: solo uno de cada
            if n.startswith('ojo_nocturno') and not otro and 'ojo_tactico' in piezas or n.startswith('ojo_tactico') and otro and 'ojo_nocturno' in piezas:
                continue
            for i, c in enumerate(cs):
                x, y, z, w, h, d = c[1:7]
                caja(MIEMBROS[miembro.replace('_d', '_i') if otro else miembro], -x - w if otro else x, y, z, w, h, d, c[7], True, sitios[(n, i)], otro)
    return Image.fromarray(out.astype(np.uint8))


if __name__ == '__main__':
    PIEZAS[:] = [(n, m, p, g, [tuple(c) + ((0,) if len(c) == 7 else ()) for c in cs]) for n, m, p, g, cs in PIEZAS]
    sitios, usado = empaquetar()
    os.makedirs(TEX, exist_ok=True)
    hechas = {}
    for q, p in PAL.items():
        img, glow = pintar(sitios, p)
        hechas[q] = (img, glow)
        Image.fromarray(img).save(os.path.join(TEX, f'cromo_{q}.png'))
    Image.fromarray(hechas['comun'][1]).save(os.path.join(TEX, 'cromo_luz.png'))
    java(sitios)
    print('piezas', len(PIEZAS), 'alto usado', usado)
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        sal = sys.argv[2]
        todo = ['ojo_nocturno', 'ojo_tactico', 'branquias', 'segundo_corazon', 'digestor', 'columna', 'piernas_titanio']
        otro = ['ojo_tactico', 'piel_blindada', 'nanobots', 'segundo_corazon', 'columna', 'camuflaje', 'piernas_resorte']
        vistas = [('comun', todo, 25), ('raro', otro, -25), ('legendario', todo, -30), ('legendario', otro, 155), ('comun', todo, 200), ('raro', ['cuchillas_mantis', 'berserker', 'lanzamisiles', 'acelerador', 'piel_blindada'], 30), ('legendario', ['brazos_gorila', 'cubierta_hackeo', 'acelerador', 'piernas_titanio'], -35), ('comun', ['latigo_energia', 'cubierta_hackeo', 'lanzamisiles', 'nanobots'], 35)]
        hoja = Image.new('RGB', (420 * len(vistas), 560))
        for i, (q, ps, yaw) in enumerate(vistas):
            hoja.paste(dibujar(sitios, *hechas[q], ps, yaw, escala=15, TT=(420, 560)), (420 * i, 0))
        hoja.save(os.path.join(sal, 'cromo_cuerpo.png'))

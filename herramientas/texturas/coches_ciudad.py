"""Los aerocoches de la Ciudad de Neón: deportivo, berlina y furgón, con sus partes pintadas, sus neones y sus cristales, el letrero del taxi, las luces de la policía y el conductor.
    python3 coches_ciudad.py [ver X.png]
Se escriben en píxeles desde el centro del suelo, mirando a +z (la izquierda del conductor es +x); el juego los agranda 1,4 veces.
"""
import json
import math
import sys

import numpy as np
from PIL import Image, ImageDraw

import arte_cromo as ac
from arte_cromo import CIAN, CROMO, NEGRO, modelo, pieza
from arte_ciudad import AMAR, BLAN, ROJO, fuente, lienzo, save
from geo import fc
from piezas import giro
from moto_neon import tinte
import px
from px import R, Tex, h2, lerpc

T = {'chapa': 'chapa_negra', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'cuero': 'cuero', 'goma': 'goma', 'junta': 'junta', 'cian': 'neon_cian', 'rosa': 'neon_rosa', 'rad': 'moto_radiador', 'panel': 'coche_tablero', 'pint': 'moto_pintura', 'neon': 'moto_neon_luz',
     'blanco': 'coche_faro', 'rojo': 'coche_piloto', 'cristal': 'coche_cristal', 'taxi': 'coche_taxi', 'damas': 'coche_damas', 'poli': 'coche_policia', 'azul': 'coche_azul', 'carga': 'coche_carga', 'particle': 'chapa_negra'}
LUZ = dict(brillo='todo')


def p(f, t, tex, rot=None, **k):
    """Una pieza en píxeles desde el centro del suelo."""
    if rot:
        rot = dict(rot, origin=[round(v + 8, 3) for v in rot['origin']])
    return pieza(tuple(v + 8 for v in f), tuple(v + 8 for v in t), tex, rot=rot, **k)


def dos(f, t, tex, rot=None, **k):
    r2 = dict(rot, origin=[-rot['origin'][0], *rot['origin'][1:]], angle=rot['angle'] if rot['axis'] == 'x' else -rot['angle']) if rot else None
    return [p(f, t, tex, rot=rot, **k), p((-t[0], f[1], f[2]), (-f[0], t[1], t[2]), tex, rot=r2, **k)]


def cartel(f, t, tex, caras, **k):
    """Una caja negra con un dibujo entero en esas caras."""
    return p(f, t, '#chapa', **{c: fc(tex, uv=[0, 0, 16, 16], glow=True) for c in caras}, **k)


# ====================================================================== las texturas
def texturas():
    for n, r, k in (('coche_faro', BLAN, 6), ('coche_piloto', ROJO, 4), ('coche_azul', px.ramp('#041a4a', '#0a328c', '#1450d2', '#2f78ff', '#6aa4ff', '#b4d2ff', '#ffffff'), 3)):
        t = Tex()
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(r, k + (1 if y % 4 == 1 else 0)))
        save(t, f'block/{n}')
    # el cristal: azulado y con reflejos en diagonal, y se ve a través
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            a = 120 if d in (3, 4) else 96 if d in (5, 9) else 62
            t.a[y, x] = (*((176, 220, 255) if d in (3, 4) else (120, 180, 230) if d in (5, 9) else (46, 78, 120)), a)
    save(t, 'block/coche_cristal')

    def tablero(d, s, im):
        d.rectangle((0, 0, 32 * s, 32 * s), (6, 12, 20))
        d.arc((2 * s, 3 * s, 14 * s, 15 * s), 150, 390, fill=(56, 232, 255), width=int(1.4 * s)); d.arc((2 * s, 3 * s, 14 * s, 15 * s), 150, 300, fill=(255, 60, 190), width=int(1.4 * s)); d.text((8 * s, 9 * s), '88', font=fuente(6 * s), fill=(230, 250, 255), anchor='mm')
        for i, h in enumerate((3, 6, 4, 8, 7, 9, 5)):
            d.rectangle(((17 + i * 2) * s, (14 - h) * s, (18.4 + i * 2) * s, 14 * s), (56, 232, 255) if i < 5 else (255, 60, 190))
        d.rectangle((2 * s, 18 * s, 30 * s, 30 * s), (10, 34, 46))      # el mapa
        for x in (7, 14, 22):
            d.line((x * s, 18 * s, (x + 2) * s, 30 * s), fill=(30, 120, 150), width=s)
        d.line((2 * s, 25 * s, 30 * s, 22 * s), fill=(30, 120, 150), width=s); d.line((8 * s, 30 * s, 12 * s, 24.5 * s, 23 * s, 23 * s, 25 * s, 18 * s), fill=(255, 200, 60), width=int(1.4 * s)); d.ellipse((10.6 * s, 23 * s, 13.6 * s, 26 * s), (255, 60, 190))
    save(lienzo(32, 32, tablero), 'block/coche_tablero')

    def taxi(d, s, im):
        d.rectangle((0, 0, 40 * s, 14 * s), (255, 206, 40)); d.rectangle((s, s, 39 * s, 13 * s), (24, 18, 4)); d.text((20 * s, 7.4 * s), 'TAXI', font=fuente(12 * s), fill=(255, 224, 90), anchor='mm')
    save(lienzo(40, 14, taxi, sale=(48, 16)), 'block/coche_taxi')

    def damas(d, s, im):
        for x in range(16):
            for y in range(2):
                d.rectangle((x * 2 * s, y * 2 * s, (x + 1) * 2 * s - 1, (y + 1) * 2 * s - 1), (18, 18, 22) if (x + y) % 2 else (250, 250, 250))
    save(lienzo(32, 4, damas, sale=(32, 16)), 'block/coche_damas')

    def poli(d, s, im):
        d.rectangle((0, 0, 64 * s, 12 * s), (14, 40, 120)); d.rectangle((0, 0, 64 * s, s), (120, 180, 255)); d.rectangle((0, 11 * s, 64 * s, 12 * s), (120, 180, 255)); d.text((32 * s, 6.3 * s), 'POLICÍA', font=fuente(9 * s), fill=(240, 248, 255), anchor='mm')
    save(lienzo(64, 12, poli, sale=(64, 16)), 'block/coche_policia')

    def carga(d, s, im):
        """El costado del furgón: un rayo en un círculo y las rayas de la empresa."""
        d.rectangle((0, 0, 64 * s, 40 * s), (0, 0, 0, 0))
        for i, c in enumerate(((56, 232, 255), (255, 60, 190), (255, 206, 40))):
            y = 25 + i * 3.4
            d.polygon([(0, y * s), (64 * s, (y - 9) * s), (64 * s, (y - 6.8) * s), (0, (y + 2.2) * s)], c)
        d.ellipse((20 * s, 6 * s, 44 * s, 30 * s), (16, 20, 30)); d.ellipse((21.6 * s, 7.6 * s, 42.4 * s, 28.4 * s), (240, 246, 252))
        d.polygon([(35 * s, 8.6 * s), (25 * s, 19.4 * s), (31 * s, 19.4 * s), (28.6 * s, 27.6 * s), (39.4 * s, 16 * s), (33 * s, 16 * s)], (16, 20, 30))
    save(lienzo(64, 40, carga, sale=(64, 48)), 'block/coche_carga')


# ====================================================================== lo que comparten
def toberas(z=14.6, x=9.8):
    """Los cuatro motores: una turbina redonda (dos cajas cruzadas) con su aro de cromo."""
    e = []
    for a in (0, 45):
        for zz in (z, -z):
            r = giro('y', a, (x, 2, zz)) if a else None
            e += dos((x - 2.9, 1.2, zz - 2.9), (x + 2.9, 3.6, zz + 2.9), '#chapa', rot=r) + dos((x - 2.4, 0.9, zz - 2.4), (x + 2.4, 1.2, zz + 2.4), '#cromo', rot=r)
    return e


def toberas_luz(z=14.6, x=9.8):
    e = []
    for zz in (z, -z):
        e += dos((x - 1.9, 0.7, zz - 1.9), (x + 1.9, 0.95, zz + 1.9), '#neon', **LUZ)
    return e


def asiento(x, y, z, alto=8.6):
    r = giro('x', -22.5, (0, y, z - 4))
    e = []
    for f, t, tex, g in (((x - 2.7, y - 1.6, z - 4.4), (x + 2.7, y, z + 3), '#cuero', None), ((x - 2.7, y - 0.4, z - 5.6), (x + 2.7, y + alto, z - 4), '#cuero', r), ((x - 1.4, y + alto, z - 5.4), (x + 1.4, y + alto + 2.6, z - 4.1), '#cuero', r),
                         ((x - 3, y + 1.2, z - 5.3), (x - 2.6, y + alto - 1, z - 3.6), '#rosa', r), ((x + 2.6, y + 1.2, z - 5.3), (x + 3, y + alto - 1, z - 3.6), '#rosa', r)):
        e.append(p(f, t, tex, rot=g, **(LUZ if tex == '#rosa' else {})))
    return e


def volante(y, z):
    r = giro('x', -22.5, (4.8, y, z))
    return [p((4.4, y - 1, z), (5.2, y - 0.2, z + 4), '#junta'), p((2.8, y - 0.5, z - 0.4), (6.8, y + 0.2, z + 0.4), '#goma', rot=r), p((2.6, y - 0.5, z - 0.5), (3.4, y + 1.8, z + 0.5), '#goma', rot=r), p((6.2, y - 0.5, z - 0.5), (7, y + 1.8, z + 0.5), '#goma', rot=r)]


# ====================================================================== el deportivo: descapotable, bajo y en cuña
CAPO = giro('x', 22.5, (0, 10.2, 8.8))
COLA = giro('x', -22.5, (0, 12.6, -8))


def deportivo():
    e = toberas() + asiento(4.8, 4.2, 0) + asiento(-4.8, 4.2, 0) + volante(9.2, 5.4)
    e += [p((-8.4, 1.6, -20.4), (8.4, 3.2, 19), '#chapa'), p((-7.8, 3.2, -8), (7.8, 3.6, 9.4), '#goma'), p((-10.4, 2, 18), (10.4, 2.7, 23.4), '#chapa'), p((-6.6, 2.7, 20.4), (6.6, 4.4, 21.8), '#rad'),
          # el salpicadero, con el mapa en el centro y el cuadro delante del volante
          p((-7.9, 7.2, 7), (7.9, 9.8, 10.4), '#chapa'), p((-1.9, 7.6, 6.7), (1.9, 10.4, 7.1), '#chapa', north=fc('#panel', uv=[0, 8, 16, 16], glow=True)), p((3, 8.6, 6.7), (6.6, 10.5, 7.1), '#chapa', north=fc('#panel', uv=[0, 0, 16, 8], glow=True)),
          p((-1.5, 3.6, -6), (1.5, 6, 7), '#chapa'), p((-0.3, 6, -5), (0.3, 6.15, 6), '#cian', **LUZ), p((-0.5, 6, 2), (0.5, 8, 3), '#cromo_v'),
          # detrás: la rejilla del motor, los arcos y el difusor con sus dos salidas
          p((-7.8, 3.2, -9), (7.8, 10.6, -8), '#chapa'), p((-5, 10.8, -19.4), (5, 11.2, -10), '#rad'), p((-8, 2, -22.6), (8, 4.4, -20.4), '#rad'), p((-10.8, 8.2, -22.2), (10.8, 9, -21.5), '#rojo', **LUZ)]
    e += dos((7, 10.4, -8.6), (7.8, 14.6, -7.8), '#cromo_v') + dos((2, 10.4, -8.6), (2.8, 14.6, -7.8), '#cromo_v') + dos((2, 14.4, -8.6), (7.8, 15.2, -7.8), '#cromo')
    e += dos((2.6, 4.8, -23.2), (6.6, 7.8, -21), '#cromo') + dos((3.2, 5.3, -23.4), (6, 7.3, -23.1), '#junta')
    e += dos((6.6, 10.6, -21.4), (7.4, 15, -19.4), '#chapa') + dos((6.2, 5.3, 21.3), (11, 6, 22.9), '#blanco', **LUZ) + dos((10.6, 5.3, 19.4), (11.7, 6, 22), '#blanco', **LUZ)
    e += dos((9.6, 4.4, -12.2), (11.9, 8, -8.6), '#rad') + dos((9.2, 10.4, 6.4), (11.6, 11.8, 8), '#chapa')
    return e


def deportivo_pintado():
    e = [p((-7.9, 8.8, 8.8), (7.9, 10.2, 22.8), '#pint', rot=CAPO), p((-9.8, 2.7, 20), (9.8, 4.9, 22.7), '#pint'), p((-7.8, 9.2, -21.6), (7.8, 10.8, -8.6), '#pint'), p((-7.8, 4.4, -21.7), (7.8, 9.2, -20.4), '#pint'),
         p((-11.4, 15, -22.8), (11.4, 15.8, -18.6), '#pint')]
    # aletas de delante (con la caída del capó), puertas, y aletas de detrás más anchas
    e += dos((7.9, 6.6, 8.8), (11.8, 10.8, 21.6), '#pint', rot=CAPO) + dos((8.2, 3.6, 17), (11.8, 5.3, 21.4), '#pint') + dos((8.4, 3, -9), (10.6, 9.8, 11.6), '#pint') + dos((7.9, 9.8, -9), (10, 10.6, 9), '#pint')
    e += dos((7.6, 3.6, -21.4), (11.8, 11.2, -12), '#pint') + dos((7.6, 8, -12), (11.8, 11.2, -7), '#pint') + dos((5, 10.8, -18), (8.4, 12.8, -8), '#pint', rot=COLA) + dos((9.3, 10.6, 6.6), (11.7, 11.9, 6.9), '#pint') + dos((11.4, 13.4, -23), (11.8, 16.4, -18), '#pint')
    e += dos((3, 10.2, 10), (5, 10.7, 21), '#pint', rot=CAPO)
    return e


def deportivo_neon():
    e = toberas_luz()
    e += [p((-10.2, 2.7, 23.2), (10.2, 3.1, 23.6), '#neon', **LUZ), p((-0.35, 10.2, 9.6), (0.35, 10.4, 22.8), '#neon', rot=CAPO, **LUZ), p((-11.2, 15.2, -23.05), (11.2, 15.6, -22.8), '#neon', **LUZ)]
    e += dos((10.6, 3.4, -8.6), (10.85, 4, 11.4), '#neon', **LUZ) + dos((10.6, 8.6, -6.8), (10.8, 8.9, 11), '#neon', **LUZ) + dos((3.6, 5.6, -23.5), (5.6, 7, -23.3), '#neon', **LUZ) + dos((11.8, 9.4, -21), (12, 9.8, -8), '#neon', **LUZ)
    return e


def deportivo_cristal():
    return [p((-7.8, 10.2, 9.2), (7.8, 16.4, 9.5), '#cristal', rot=giro('x', -45, (0, 10.2, 9.4)))] + dos((7.8, 10.4, 3), (8.1, 12.6, 8.6), '#cristal')


# ====================================================================== la berlina: la de los taxis y la policía
MORRO = giro('x', 22.5, (0, 11.4, 12.6))
LUNA = giro('x', -22.5, (0, 11.2, 12.6))
TRAS = giro('x', 45, (0, 11.4, -18.8))


def berlina():
    e = toberas() + asiento(4.8, 5.8, 3.6) + asiento(-4.8, 5.8, 3.6) + volante(10.4, 8.8)
    e += [p((-8.6, 1.6, -20.6), (8.6, 3.4, 20), '#chapa'), p((-8.8, 3.4, -14), (8.8, 4, 12), '#goma'), p((-10, 2, 18.6), (10, 2.8, 23), '#chapa'), p((-6.4, 3.4, 21.4), (6.4, 6, 22.8), '#rad'),
          p((-8.8, 8.4, 10), (8.8, 11.2, 13.4), '#chapa'), p((-1.9, 8.8, 9.7), (1.9, 11.8, 10.1), '#chapa', north=fc('#panel', uv=[0, 8, 16, 16], glow=True)), p((3, 9.8, 9.7), (6.6, 11.7, 10.1), '#chapa', north=fc('#panel', uv=[0, 0, 16, 8], glow=True)), p((-1.4, 4, -1), (1.4, 6.4, 10), '#chapa'),
          # el banco de atrás
          p((-8.4, 4, -11), (8.4, 5.8, -4), '#cuero'), p((-8.4, 5.6, -13), (8.4, 14, -11.2), '#cuero'), p((-8.8, 3.4, -15), (8.8, 11.2, -13.4), '#chapa'), p((-8.2, 2, -23), (8.2, 4.4, -20.6), '#rad'), p((-10.6, 7.6, -23.3), (10.6, 8.5, -22.7), '#rojo', **LUZ), p((-2.6, 5, -23.2), (2.6, 6.8, -22.7), '#chapa')]
    # los montantes, los retrovisores, los faros y las manillas
    e += dos((8, 11.2, 12.2), (9, 20.6, 13), '#chapa', rot=LUNA) + dos((8.3, 11, -3), (9.2, 19.8, -1.2), '#chapa') + dos((8, 11.4, -19.4), (9, 23, -18.6), '#chapa', rot=TRAS) + dos((9.4, 11, 9), (12, 12.8, 10.4), '#chapa')
    e += dos((6.4, 6.6, 21.6), (10.4, 7.5, 23), '#blanco', **LUZ) + dos((10, 6.6, 19.6), (11.2, 7.5, 22.2), '#blanco', **LUZ) + dos((10.7, 8.6, 1), (11.1, 9.2, 3.6), '#cromo') + dos((10.7, 8.6, -9), (11.1, 9.2, -6.4), '#cromo') + dos((3.4, 2.8, -23.6), (6.4, 4.6, -22), '#cromo')
    e += [p((-1, 20.8, -8), (1, 22.2, -6), '#chapa'), p((-8.2, 19.2, -10), (8.2, 19.6, 9), '#goma')]
    return e


def berlina_pintada():
    e = [p((-8.6, 9.8, 12.6), (8.6, 11.4, 22.8), '#pint', rot=MORRO), p((-9.8, 2.8, 20), (9.8, 6.6, 22.4), '#pint'), p((-8.8, 19.6, -10.8), (8.8, 20.8, 9.4), '#pint'), p((-9, 9.6, -23), (9, 11.4, -18), '#pint'), p((-9.6, 4.4, -22.9), (9.6, 9.8, -21), '#pint')]
    e += dos((8.6, 7.6, 12.6), (11.2, 11.8, 21.8), '#pint', rot=MORRO) + dos((8.8, 3.6, 17), (11.2, 6.6, 21.8), '#pint') + dos((9, 3.2, -14), (10.8, 11, 13), '#pint') + dos((8.4, 3.6, -22.4), (11.4, 11.6, -13), '#pint') + dos((9.6, 11.2, 8.8), (12.1, 12.9, 9), '#pint')
    e += dos((4, 11.4, 13.4), (6, 11.8, 22), '#pint', rot=MORRO) + dos((8, 20.8, -10), (8.8, 21.3, 8.6), '#pint')
    return e


def berlina_neon():
    e = toberas_luz()
    e += [p((-6.4, 6.9, 22.6), (6.4, 7.2, 22.85), '#neon', **LUZ), p((-9.8, 2.8, 22.8), (9.8, 3.1, 23.1), '#neon', **LUZ)]
    e += dos((10.8, 3.6, -12.4), (11.05, 4.2, 12.6), '#neon', **LUZ) + dos((10.8, 10.1, -12.8), (11, 10.4, 12.6), '#neon', **LUZ) + dos((4, 3.2, -23.75), (5.8, 4.2, -23.6), '#neon', **LUZ)
    return e


def berlina_cristal():
    e = [p((-8, 11.4, 12.4), (8, 20.4, 12.7), '#cristal', rot=LUNA), p((-8, 11.6, -19.1), (8, 22.6, -18.8), '#cristal', rot=TRAS)]
    e += dos((8.7, 11, -1.2), (8.95, 19.6, 9), '#cristal') + dos((8.7, 11, -10.6), (8.95, 19.6, -3), '#cristal')
    return e


# ====================================================================== el furgón: cabina corta y una caja grande
FRENTE = giro('x', -22.5, (0, 11.4, 18.6))
NARIZ = giro('x', 22.5, (0, 11.4, 18.4))


def furgon():
    e = toberas(15.6) + asiento(4.8, 5.8, 6.8) + asiento(-4.8, 5.8, 6.8) + volante(10.6, 12.6)
    e += [p((-9, 1.6, -22), (9, 3.4, 21), '#chapa'), p((-9, 3.4, 3), (9, 4, 18), '#goma'), p((-10.4, 2, 19.6), (10.4, 3.2, 23.2), '#chapa'), p((-6.8, 3.6, 21.8), (6.8, 7, 23), '#rad'),
          p((-9, 8.4, 14.6), (9, 11.2, 18.6), '#chapa'), p((-2.2, 8.8, 14.3), (2.2, 12.2, 14.7), '#chapa', north=fc('#panel', uv=[0, 8, 16, 16], glow=True)), p((3, 9.8, 14.3), (6.6, 11.7, 14.7), '#chapa', north=fc('#panel', uv=[0, 0, 16, 8], glow=True)),
          p((-9.4, 3.4, 1.4), (9.4, 20.4, 2.4), '#goma')]
    e += dos((8.2, 11.4, 18.2), (9.4, 20.8, 19), '#chapa', rot=FRENTE) + dos((9.6, 11, 14.6), (12, 15, 16), '#chapa') + dos((6.8, 7.4, 21.9), (10.6, 8.6, 23.2), '#blanco', **LUZ) + dos((10.7, 9, 5), (11.2, 9.7, 7.6), '#cromo')
    # la caja: las costillas de cromo, las puertas de detrás con sus barras, los pilotos y el extractor del techo
    for z in (-22.2, -13.8, -5.4, 0.6):
        e += dos((11, 3.6, z), (11.5, 22.4, z + 0.9), '#cromo_v')
    e += dos((11, 6.4, -21), (11.15, 21, -1), '#junta', east=fc('#carga', uv=[0, 0, 16, 16]), west=fc('#carga', uv=[16, 0, 0, 16]), sin=('north', 'south', 'up', 'down'))
    e += [p((-9.6, 4, -23.2), (-0.3, 21.4, -22.6), '#chapa'), p((0.3, 4, -23.2), (9.6, 21.4, -22.6), '#chapa'), p((-10.8, 2, -23.4), (10.8, 3.6, -21), '#rad')] + dos((1.2, 5, -23.7), (1.9, 20.6, -23.2), '#cromo_v') + dos((1, 11, -23.9), (2.1, 12.6, -23.6), '#goma') + dos((9.8, 6, -23.4), (11, 12, -22.6), '#rojo', **LUZ)
    e += [p((-3.4, 22.6, -10), (3.4, 23.8, -3), '#rad'), p((-4, 22.4, -10.6), (4, 23, -2.4), '#cromo')]
    return e


def furgon_pintado():
    e = [p((-9, 10, 18.4), (9, 11.4, 22.6), '#pint', rot=NARIZ), p((-10.4, 3.2, 20.6), (10.4, 9.4, 22.4), '#pint'), p((-9.6, 20, 2.4), (9.6, 21.2, 15.6), '#pint'), p((-11, 21.4, -22.6), (11, 22.6, 1.6), '#pint'), p((-9.6, 3.4, -22.6), (9.6, 21.4, -21.8), '#pint'), p((-11, 3.4, 0.6), (11, 21.4, 1.5), '#pint')]
    e += dos((9.2, 3.4, 1.6), (10.8, 11.2, 20.6), '#pint') + dos((9.4, 3.4, -22.6), (11, 21.4, 0.6), '#pint') + dos((9, 11.2, 1.6), (9.8, 20, 4.6), '#pint') + dos((9.7, 11.2, 14.4), (12.1, 15.1, 14.6), '#pint')
    return e


def furgon_neon():
    e = toberas_luz(15.6)
    e += [p((-6.6, 8.8, 22.4), (6.6, 9.1, 22.7), '#neon', **LUZ), p((-10.6, 22.6, 1.2), (10.6, 23, 1.7), '#neon', **LUZ), p((-10, 21.8, -22.9), (10, 22.2, -22.6), '#neon', **LUZ)]
    e += dos((11, 3.6, -21), (11.3, 4.2, 0.4), '#neon', **LUZ) + dos((10.8, 4, 2), (11, 4.5, 20), '#neon', **LUZ) + dos((11, 21.6, -21.6), (11.25, 22, 0.8), '#neon', **LUZ)
    return e


def furgon_cristal():
    return [p((-8.4, 11.4, 18.4), (8.4, 20.8, 18.7), '#cristal', rot=FRENTE)] + dos((9.2, 11.2, 4.6), (9.45, 20, 15.2), '#cristal')


# ====================================================================== lo de encima
def taxi():
    k = dict(east=fc('#damas', uv=[0, 0, 16, 16]), west=fc('#damas', uv=[0, 0, 16, 16]), sin=('north', 'south', 'up', 'down'))
    return [cartel((-5, 20.9, -0.4), (5, 24, 1.4), '#taxi', ('north', 'south')), p((-4, 20.6, 0), (4, 20.9, 1), '#cromo')] + dos((10.85, 6.8, -13), (11, 8.4, 12.8), '#chapa', **k)


def policia():
    e = [p((-6.6, 20.8, -1.4), (6.6, 21.4, 2.2), '#chapa'), p((-1.4, 21.4, -1), (1.4, 23, 1.8), '#cromo'), p((1.4, 21.4, -1), (6.4, 23.2, 1.8), '#azul', **LUZ), p((-6.4, 21.4, -1), (-1.4, 23.2, 1.8), '#rojo', **LUZ)]
    k = dict(east=fc('#poli', uv=[0, 0, 16, 16]), west=fc('#poli', uv=[0, 0, 16, 16]), sin=('north', 'south', 'up', 'down'))
    return e + dos((10.85, 5.2, -11.6), (11, 8.2, 8), '#chapa', **k) + dos((2, 7.4, 22.9), (5.6, 8.4, 23.3), '#azul', **LUZ)


def conductor():
    """El que lo lleva cuando no lo llevas tú: chaqueta oscura y casco con visera de luz. Sentado en el sitio de la berlina."""
    x = 4.8
    e = [p((x - 2.6, 6, 2), (x + 2.6, 14, 4.6), '#cuero'), p((x - 2.7, 14.1, 1), (x + 2.7, 19.3, 6.2), '#chapa'), p((x - 2.9, 15.6, 3.4), (x + 2.9, 17.4, 6.5), '#cian', **LUZ), p((x - 0.4, 19.3, 1.4), (x + 0.4, 19.7, 5.8), '#rosa', **LUZ), p((x - 2.6, 4.4, 2.2), (x + 2.6, 6.6, 10), '#cuero'), p((x - 1, 9, 4.6), (x + 1, 13, 4.8), '#cian', **LUZ)]
    for lado in (-1, 1):
        a, b = sorted((x + lado * 2.6, x + lado * 4.2))
        e.append(p((a, 11.6, 2.4), (b, 13.8, 10), '#cuero', rot=giro('x', 22.5, (x, 13, 3)))); e.append(p((a, 11.4, 9.6), (b, 13.4, 11.2), '#goma', rot=giro('x', 22.5, (x, 13, 3))))
    return e


MODELOS = {'deportivo': (deportivo, deportivo_pintado, deportivo_neon, deportivo_cristal), 'berlina': (berlina, berlina_pintada, berlina_neon, berlina_cristal), 'furgon': (furgon, furgon_pintado, furgon_neon, furgon_cristal)}


def build():
    texturas()
    disp = {'gui': {'rotation': [24, 130, 0], 'translation': [0, -0.4, 0], 'scale': [0.33, 0.33, 0.33]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.24, 0.24, 0.24]}, 'fixed': {'rotation': [0, 90, 0], 'translation': [0, -1, 0], 'scale': [0.32, 0.32, 0.32]},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.2, 0.2, 0.2]}, 'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, 3, 0], 'scale': [0.2, 0.2, 0.2]}}
    for n, (base, pintado, neon, cristal) in MODELOS.items():
        modelo(f'coche_{n}', T, base()); modelo(f'coche_{n}_pintado', T, tinte(pintado())); modelo(f'coche_{n}_neon', T, tinte(neon())); modelo(f'coche_{n}_cristal', T, cristal(), rt='minecraft:translucent')
        todo = ac.mover(base() + tinte(pintado(), 1) + tinte(neon(), 2) + cristal(), (0, -10, 0))
        modelo(f'coche_{n}_item', T, todo, rt='minecraft:translucent', display=disp)
    modelo('coche_taxi', T, taxi()); modelo('coche_policia', T, policia()); modelo('coche_conductor', T, conductor())
    json.dump({'parent': 'voltaje_cromo:block/coche_deportivo_item', 'overrides': [{'predicate': {'voltaje_cromo:modelo': v}, 'model': f'voltaje_cromo:block/coche_{n}_item'} for v, n in ((0, 'deportivo'), (0.5, 'berlina'), (1, 'furgon'))]},
              open(f'{px.OUT}/models/item/aerocoche.json', 'w'), indent=2)


def ver(ruta):
    import render
    _lee = render.load_tex
    COL = [(255, 60, 160), (60, 232, 255)]

    def tintada(ref, frame=0):
        a = _lee(ref, frame)
        c = COL[1] if 'moto_neon_luz' in ref else COL[0] if 'moto_pintura' in ref else None
        if c is not None:
            a = np.array(a, copy=True); a[..., :3] = a[..., :3] * np.array(c) / 255
        return a
    render.load_tex = tintada
    w = Image.new('RGB', (1800, 1500), (40, 44, 52))
    vistas = ((40, 18), (215, 24), (90, 2))
    for j, (n, c, extra) in enumerate((('deportivo', ((220, 30, 60), (60, 232, 255)), ()), ('berlina', ((255, 194, 26), (255, 224, 96)), ('coche_taxi', 'coche_conductor')), ('furgon', ((70, 90, 220), (255, 60, 190)), ()))):
        COL[:] = c
        ms = [(f'voltaje_cromo:block/{m}', 0, 0) for m in (f'coche_{n}', f'coche_{n}_pintado', f'coche_{n}_neon', f'coche_{n}_cristal', *extra)]
        for i, (yaw, pitch) in enumerate(vistas):
            q = render.render(ms, size=600, yaw=yaw, pitch=pitch, scale=11, centro=(8, 18, 8))
            w.paste(Image.fromarray(np.asarray(q)[50:550, :, :3].astype(np.uint8)), (i * 600, j * 500))
    w.save(ruta)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

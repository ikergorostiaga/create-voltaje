"""Pieles de 64x64 de los infectados: gente corriente a la que le ha pasado algo muy malo. Y la piel de venas que se le pone encima a los jugadores.
    python3 pieles_infeccion.py [ver X.png]
"""
import os
import sys

import numpy as np
from PIL import Image

import pieles_cromo as pc
from pieles_cromo import Piel, SOMBRA
from bichos import azar, mezcla
from bichos_infeccion import CARNE, TEX, fibra
from bichos_venus import grietas
from px import R, h2, ramp

pc.OUT = TEX
MUERTA = [ramp('#2b3128', '#3f4a3a', '#58664e', '#748262', '#8f9c7a', '#a9b594', '#c3cdaf'), ramp('#2c2a34', '#423f4c', '#5c5766', '#787184', '#948c9f', '#aea6b6', '#c8c1ce'), ramp('#33291e', '#4c3e2e', '#6a5942', '#887458', '#a48f70', '#bdaa8c', '#d5c5aa')]
BATA = ramp('#6d767c', '#8b949a', '#a6afb4', '#bfc7ca', '#d3dadc', '#e4e9ea', '#f3f6f6')
MONO = ramp('#4c3a08', '#6b520c', '#8f6e10', '#b58c16', '#d6a81f', '#eebf35', '#ffd75e')
AZUL = ramp('#101a2c', '#182640', '#223656', '#2e486f', '#3c5c8a', '#4c71a4', '#6289bd')
ROJA = ramp('#2c0c0c', '#451414', '#611c1b', '#7f2725', '#9b3532', '#b44a45', '#ca645d')
GRIS = ramp('#16181b', '#212429', '#2e3238', '#3d424a', '#4d545d', '#606871', '#757e88')
VERDE = ramp('#141c12', '#1f2b1b', '#2c3c26', '#3b5033', '#4c6541', '#5f7b51', '#759264')
SUELA = ramp('#0b0a0a', '#151312', '#201d1b', '#2c2825', '#393430', '#47413c', '#565049')
PELO = ramp('#120c08', '#1d140d', '#2a1d13', '#38271a', '#483322', '#5a412c', '#6d5038')


def tela(r, k, semilla):
    return pc.liso(r, k, semilla)


def roto(f, piel, semilla, cuanto=0.17):
    """Ropa con jirones: por los agujeros se ve la piel, y alrededor hay sangre."""
    def g(x, y, lado, w, h):
        d, n = grietas(semilla * 17 + len(lado) * 5, x, y, 4)
        q = azar(semilla, n, len(lado), 6)
        if q < cuanto and d > 0.4:
            return R(piel, int(3.6 + SOMBRA[lado] + (h2(x, y, semilla) - 0.5) * 1.4)) if q > cuanto * 0.45 else fibra(semilla, x, y, w, h, CARNE)
        c = tuple(f(x, y, lado, w, h))[:3]
        if q < cuanto * 1.5:
            c = mezcla(c, (74, 10, 16), 0.55)
        elif h2(x, y // 2, semilla + 3) > 0.90:
            c = mezcla(c, (30, 26, 20), 0.4)
        return tuple(int(v) for v in c)
    return g


def cabeza(p, piel, semilla, pelo=None):
    p.pinta('cabeza', 'todo', tela(piel, 4.0, semilla))
    # medio cráneo abierto por la izquierda del que mira
    for lado in ('frente', 'derecha', 'arriba', 'espalda'):
        _, _, w, h = p.sitio('cabeza', lado)
        for y in range(h):
            for x in range(w):
                d, n = grietas(semilla + len(lado), x, y, 3)
                if azar(semilla, n, 21, len(lado)) > (0.62 if lado != 'frente' else 0.72):
                    p.punto('cabeza', lado, x, y, fibra(semilla, x, y, w, h, CARNE))
    # los ojos: uno en blanco y otro que brilla. La boca, abierta de más
    for x, c in ((1, (24, 10, 14)), (2, (24, 10, 14)), (5, (24, 10, 14)), (6, (24, 10, 14))):
        p.punto('cabeza', 'frente', x, 3, c); p.punto('cabeza', 'frente', x, 4, c)
    p.punto('cabeza', 'frente', 2, 4, (232, 255, 130)); p.punto('cabeza', 'frente', 5, 4, (214, 210, 190))
    for x in range(2, 7):
        p.punto('cabeza', 'frente', x, 6, (36, 4, 10)); p.punto('cabeza', 'frente', x, 7, (210, 196, 160) if x % 2 else (58, 8, 16))
    p.punto('cabeza', 'frente', 3, 5, R(piel, 1)); p.punto('cabeza', 'frente', 4, 5, R(piel, 1))
    if pelo:
        def f(x, y, lado, w, h):
            if lado == 'arriba' or lado == 'espalda' and y < 5 or lado in ('derecha', 'izquierda') and y < 3 + (x % 2) or lado == 'frente' and y < 1 + (x * 7 % 3 == 0):
                return R(pelo, int(3 + SOMBRA[lado] + (h2(x, y // 2, semilla) - 0.5) * 2.6)) if h2(x, y, semilla + 8) > 0.22 else None
        p.pinta('cabeza', 'todo', f)


def persona(nombre, i, piel, camisa, pantalon, pelo=None, extra=None, manga=12):
    p = Piel()
    s = 40 + i * 13
    cabeza(p, piel, s, pelo)
    p.pinta('cuerpo', 'todo', roto(tela(camisa, 4.0, s + 1), piel, s + 1))
    for lado in ('brazo_d', 'brazo_i'):
        p.pinta(lado, 'todo', roto(tela(piel, 3.8, s + 2), piel, s + 2, 0.12))
        p.pinta(lado, 'todo', lambda x, y, l, w, h, q=roto(tela(camisa, 3.8, s + 3), piel, s + 3): q(x, y, l, w, h) if l == 'arriba' or l != 'abajo' and y < manga - (x * 5 + len(l)) % 3 else None)
    for lado in ('pierna_d', 'pierna_i'):
        q, b = roto(tela(pantalon, 3.6, s + 4 + len(lado)), piel, s + 4 + (lado[-1] == 'd') * 3), tela(SUELA, 3.4, s + 5)
        p.pinta(lado, 'todo', lambda x, y, l, w, h: b(x, y, l, w, h) if l == 'abajo' or l != 'arriba' and y > 8 else q(x, y, l, w, h))
    if extra:
        extra(p, s)
    p.guardar(nombre)


def cientifico(p, s):
    q = roto(tela(BATA, 3.9, s + 9), MUERTA[0], s + 9, 0.10)
    p.pinta('cuerpo', ('frente', 'espalda', 'derecha', 'izquierda'), lambda x, y, l, w, h: None if l == 'frente' and 3 <= x <= 4 else q(x, y, l, w, h), 1)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ('frente', 'espalda', 'derecha', 'izquierda', 'arriba'), lambda x, y, l, w, h: q(x, y, l, w, h) if y < 9 or l == 'arriba' else None, 1)
    for b in ('pierna_d', 'pierna_i'):
        p.pinta(b, ('frente', 'espalda', 'derecha', 'izquierda'), lambda x, y, l, w, h: q(x, y, l, w, h) if y < 6 - (x + len(l)) % 2 else None, 1)
    # la tarjeta de identificación
    p.punto('cuerpo', 'frente', 6, 3, (52, 120, 200), 1); p.punto('cuerpo', 'frente', 6, 4, (240, 240, 240), 1)


def biologico(p, s):
    """Un traje amarillo contra riesgos biológicos que no sirvió de nada."""
    q = roto(tela(MONO, 3.8, s + 9), MUERTA[1], s + 9, 0.20)
    for b in ('cuerpo', 'brazo_d', 'brazo_i', 'pierna_d', 'pierna_i'):
        p.pinta(b, 'todo', q)
    p.pinta('cabeza', ('arriba', 'espalda', 'derecha', 'izquierda', 'frente'), lambda x, y, l, w, h: None if l == 'frente' and 1 <= x <= 6 and 2 <= y <= 6 else None if azar(s, x // 2, y // 2, 4) > 0.84 else q(x, y, l, w, h), 1)
    for x in range(8):
        p.punto('cuerpo', 'frente', x, 6, (34, 30, 26)); p.punto('cuerpo', 'espalda', x, 6, (34, 30, 26))
    for x, y in ((3, 3), (4, 3), (2, 2), (5, 2), (3, 1), (4, 1), (2, 4), (5, 4)):
        p.punto('cuerpo', 'espalda', x, y + 1, (30, 24, 20))


def obrero(p, s):
    for x in range(8):
        for l in ('frente', 'espalda'):
            p.punto('cuerpo', l, x, 4, (236, 236, 90)); p.punto('cuerpo', l, x, 8, (200, 206, 210) if x % 3 else (150, 156, 160))


def sudadera(p, s):
    q = tela(GRIS, 3.4, s + 6)
    p.pinta('cabeza', ('arriba', 'espalda', 'derecha', 'izquierda'), lambda x, y, l, w, h: q(x, y, l, w, h) if azar(s, x // 2, y // 2, 9) > 0.12 else None, 1)


def venas():
    """Lo que se dibuja encima de cualquiera que esté enfermo: venas oscuras que suben, casi todo transparente."""
    for etapa in (1, 2, 3):
        p, luz = Piel(), Piel()
        for parte in pc.PARTES:
            for lado in pc.LADOS:
                _, _, w, h = p.sitio(parte, lado)
                for y in range(h):
                    for x in range(w):
                        s = len(parte) * 3 + len(lado)
                        d, n = grietas(s, x, y, 4)
                        hay = azar(s, n, 5) < (0.34, 0.6, 0.92)[etapa - 1]
                        if parte == 'cabeza' and lado == 'frente' and etapa > 1 and y == 4 and x in (2, 5):
                            p.punto(parte, lado, x, y, (232, 255, 130)); luz.punto(parte, lado, x, y, (200, 230, 90))
                        elif hay and d < 0.62:
                            p.punto(parte, lado, x, y, (84, 14, 52) if (x + y) % 3 else (120, 30, 66))
                            if etapa == 3 and azar(s, n, 9) > 0.6:
                                luz.punto(parte, lado, x, y, (86, 110, 22))
                        elif etapa == 3 and azar(s, n, 7) > 0.74:
                            p.punto(parte, lado, x, y, fibra(s, x, y, w, h, CARNE))
        a = p.a.copy()
        a[..., 3] = (a[..., 3] * (0.62, 0.8, 0.95)[etapa - 1]).astype(np.uint8)
        Image.fromarray(a, 'RGBA').save(f'{TEX}/venas_{etapa}.png')
        Image.fromarray(luz.a, 'RGBA').save(f'{TEX}/venas_{etapa}_brillo.png')


def ojos():
    """Lo que brilla de los infectados: el ojo bueno."""
    p = Piel()
    p.punto('cabeza', 'frente', 2, 4, (232, 255, 130))
    p.guardar('infectado_brillo')


NOMBRES = [f'infectado_{i}' for i in range(5)]
if __name__ == '__main__':
    persona(NOMBRES[0], 0, MUERTA[0], VERDE, AZUL, PELO)
    persona(NOMBRES[1], 1, MUERTA[0], AZUL, GRIS, None, cientifico)
    persona(NOMBRES[2], 2, MUERTA[1], MONO, MONO, None, biologico)
    persona(NOMBRES[3], 3, MUERTA[2], ROJA, AZUL, PELO, obrero, 5)
    persona(NOMBRES[4], 4, MUERTA[1], GRIS, VERDE, None, sudadera)
    venas()
    ojos()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        pc.ver(sys.argv[2], NOMBRES + ['venas_1', 'venas_2', 'venas_3'])
    print('hecho')

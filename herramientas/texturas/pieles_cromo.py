"""Pieles de 64x64 (como las de los jugadores) para la gente de Voltaje: Cromo.
    python3 pieles_cromo.py [ver X.png]
"""
import os
import sys

import numpy as np
from PIL import Image

from arte_cromo import CIAN, CROMO, NEGRO, ROSA
from px import R, h2, ramp

OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cromo', 'src', 'main', 'resources', 'assets', 'voltaje_cromo', 'textures', 'entity'))
# parte: (u, v, ancho, alto, fondo) y dónde está su segunda capa
PARTES = {'cabeza': (0, 0, 8, 8, 8, 32, 0), 'cuerpo': (16, 16, 8, 12, 4, 16, 32), 'brazo_d': (40, 16, 4, 12, 4, 40, 32), 'pierna_d': (0, 16, 4, 12, 4, 0, 32), 'pierna_i': (16, 48, 4, 12, 4, 0, 48), 'brazo_i': (32, 48, 4, 12, 4, 48, 48)}
LADOS = ('frente', 'espalda', 'derecha', 'izquierda', 'arriba', 'abajo')
PIEL = ramp('#5a3426', '#7a4a36', '#9a6248', '#b77a5c', '#cd9474', '#dfae90', '#eec6ac')
TELA = ramp('#0a0b10', '#101219', '#171a24', '#1f2330', '#2a2f3f', '#373d50', '#484f65')
VAQUERO = ramp('#0c1018', '#141a26', '#1c2435', '#263146', '#323f58', '#41506c')


class Piel:
    def __init__(self):
        self.a = np.zeros((64, 64, 4), np.uint8)

    def sitio(self, parte, lado, capa=0):
        u, v, w, h, d, u2, v2 = PARTES[parte]
        if capa:
            u, v = u2, v2
        return {'derecha': (u, v + d, d, h), 'frente': (u + d, v + d, w, h), 'izquierda': (u + d + w, v + d, d, h), 'espalda': (u + 2 * d + w, v + d, w, h), 'arriba': (u + d, v, w, d), 'abajo': (u + d + w, v, w, d)}[lado]

    def pinta(self, parte, lados, f, capa=0):
        """f(x, y, lado, ancho, alto) devuelve un color o None. En la cara 'izquierda' la x va del pecho a la espalda; en la 'derecha', al revés."""
        for lado in (LADOS if lados == 'todo' else [lados] if isinstance(lados, str) else lados):
            x0, y0, w, h = self.sitio(parte, lado, capa)
            for y in range(h):
                for x in range(w):
                    c = f(x, y, lado, w, h)
                    if c is not None:
                        c = tuple(c)
                        self.a[y0 + y, x0 + x] = (*c[:3], 255)

    def punto(self, parte, lado, x, y, c, capa=0):
        x0, y0, w, h = self.sitio(parte, lado, capa)
        self.a[y0 + y, x0 + x] = (*tuple(c)[:3], 255)

    def guardar(self, nombre):
        os.makedirs(OUT, exist_ok=True)
        Image.fromarray(self.a, 'RGBA').save(f'{OUT}/{nombre}.png')


SOMBRA = {'frente': 0, 'espalda': -1, 'derecha': -0.6, 'izquierda': -0.6, 'arriba': 0.8, 'abajo': -1.6}


def liso(r, k, semilla, bordes=True):
    """Una tela o una piel: más oscura en los bordes y hacia abajo, con un poco de grano."""
    def f(x, y, lado, w, h):
        q = k + SOMBRA[lado] + (h2(x + 7 * len(lado), y, semilla) - 0.5) * 1.1 - y / max(h, 1) * 0.7
        if bordes and x in (0, w - 1):
            q -= 0.5
        return R(r, int(q + 0.5))
    return f


def cara(p, piel, ojos, pelo, ceja=1):
    p.pinta('cabeza', 'todo', liso(piel, 4.4, 5))
    for x in (1, 2, 5, 6):
        p.punto('cabeza', 'frente', x, 3, R(pelo, ceja))
    p.punto('cabeza', 'frente', 1, 4, (232, 236, 240)); p.punto('cabeza', 'frente', 2, 4, ojos); p.punto('cabeza', 'frente', 5, 4, ojos); p.punto('cabeza', 'frente', 6, 4, (232, 236, 240))
    p.punto('cabeza', 'frente', 3, 5, R(piel, 3)); p.punto('cabeza', 'frente', 4, 5, R(piel, 3))
    for x in (3, 4):
        p.punto('cabeza', 'frente', x, 6, R(piel, 2))


def voluntario():
    """Quien prueba el cromo en las escenas de ayuda: cresta rosa, camiseta de tirantes y vaqueros con luces."""
    p = Piel()
    cara(p, PIEL, (56, 200, 255), NEGRO)
    # el pelo: rapado a los lados y la cresta en la segunda capa
    p.pinta('cabeza', 'arriba', lambda x, y, *_: R(ROSA, 2 + (x + y) % 2 + (1 if x in (3, 4) else 0)) if 2 <= x <= 5 else R(NEGRO, 3 + (x + y) % 2))
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, *_: R(NEGRO, 3 + (x + y) % 2) if y < 3 else None)
    p.pinta('cabeza', 'espalda', lambda x, y, *_: (R(ROSA, 2 + y % 2) if 2 <= x <= 5 else R(NEGRO, 3 + (x + y) % 2)) if y < 5 else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(ROSA, 3 + x % 2) if y == 0 and 2 <= x <= 6 or y == 1 and 4 <= x <= 6 else R(NEGRO, 3) if y == 0 else None)
    p.pinta('cabeza', 'arriba', lambda x, y, *_: R(ROSA, 3 + (x * 3 + y) % 3) if 2 <= x <= 5 else None, 1)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(ROSA, 4 - y) if 3 <= x <= 6 and y < 2 and not (x == 3 and y) else None, 1)
    # la camiseta, con un rayo
    p.pinta('cuerpo', 'todo', liso(TELA, 3.2, 11))
    p.pinta('cuerpo', ('frente', 'espalda'), lambda x, y, lado, w, h: R(PIEL, 4) if y < 2 and x in (3, 4) or y == 0 and 2 <= x <= 5 else None)
    for x, y in ((4, 3), (3, 4), (4, 4), (3, 5), (4, 5), (5, 5), (4, 6), (3, 7)):
        p.punto('cuerpo', 'frente', x, y, R(CIAN, 4))
    p.pinta('cuerpo', ('frente', 'espalda', 'derecha', 'izquierda'), lambda x, y, lado, w, h: (R(CROMO, 6) if lado == 'frente' and x in (3, 4) else R(NEGRO, 1 + x % 2)) if y == 10 else None)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, 'todo', liso(PIEL, 4.4, 13))
        p.pinta(b, ('frente', 'espalda', 'derecha', 'izquierda'), lambda x, y, *_: R(TELA, 3) if y < 1 else R(NEGRO, 2 + x % 2) if y in (8, 9) else None)      # el tirante y la muñequera
        p.pinta(b, 'arriba', lambda x, y, *_: R(TELA, 4))
    p.pinta('brazo_d', 'derecha', lambda x, y, *_: R(ROSA, 3) if (x, y) in ((1, 3), (2, 4), (1, 5), (2, 6)) else None)       # un tatuaje
    for b in ('pierna_d', 'pierna_i'):
        p.pinta(b, 'todo', liso(VAQUERO, 3, 17))
        fuera = 'derecha' if b == 'pierna_d' else 'izquierda'
        p.pinta(b, fuera, lambda x, y, *_: R(ROSA, 4) if x == 1 and y < 8 else None)
        p.pinta(b, ('frente', 'espalda', 'derecha', 'izquierda', 'abajo'), lambda x, y, lado, w, h: R(NEGRO, 1) if lado == 'abajo' else R(CROMO, 5) if y == 9 and lado == 'frente' else R(NEGRO, 3 + (x + y) % 2) if y >= 9 else None)
    p.guardar('voluntario')
    return p


def ver(ruta, nombres):
    """De frente y de espaldas, con la segunda capa encima."""
    w = Image.new('RGB', (len(nombres) * 360, 330), (110, 116, 124))
    for i, n in enumerate(nombres):
        im = Image.open(f'{OUT}/{n}.png')
        p = Piel()
        for j, lado in enumerate(('frente', 'espalda')):
            q = Image.new('RGBA', (16, 32))
            s = 1 if lado == 'frente' else -1
            for parte, x, y in (('cabeza', 4, 0), ('cuerpo', 4, 8), ('brazo_d', 0 if s > 0 else 12, 8), ('brazo_i', 12 if s > 0 else 0, 8), ('pierna_d', 4 if s > 0 else 8, 20), ('pierna_i', 8 if s > 0 else 4, 20)):
                for capa in (0, 1):
                    a, b, c, d = p.sitio(parte, lado, capa)
                    t = im.crop((a, b, a + c, b + d)); q.paste(t, (x, y), t)
            q = q.resize((160, 320), 0)
            w.paste(q, (i * 360 + 10 + j * 175, 5), q)
    w.save(ruta)


PIELES = {'voluntario': voluntario}

if __name__ == '__main__':
    for f in PIELES.values():
        f()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2], list(PIELES))
    print('hecho')

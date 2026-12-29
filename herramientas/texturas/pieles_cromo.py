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


OSCURA = ramp('#2a1812', '#3b231a', '#4e3024', '#623e2f', '#764d3b', '#8a5d49', '#9d6f59')
PALIDA = ramp('#6d6a72', '#8b868c', '#a8a1a4', '#c0b8b8', '#d3cbc9', '#e2dbd8', '#eee9e6')
OXIDO = ramp('#24100a', '#3c1a0e', '#5a2813', '#7c3a18', '#a04f1e', '#c46a2a', '#e08c42')
AMARILLO = ramp('#4a3a06', '#6e560a', '#96760e', '#c09a14', '#e6bd1e', '#ffdc3c', '#fff08c')
ROJO = ramp('#2c0408', '#4c070e', '#740b16', '#a3101e', '#d41a2a', '#ff3a44', '#ff8c8c')
VERDE = ramp('#06260e', '#0b3d18', '#126026', '#1a8a36', '#28b84a', '#4ce870', '#a8ffba')
BLANCA = ramp('#6c7480', '#8a929e', '#a6adb8', '#c0c6ce', '#d6dbe0', '#e8ebee', '#f8fafb')
ALREDEDOR = ('frente', 'espalda', 'derecha', 'izquierda')


def pelo(p, estilo, r, k=3):
    """El peinado. 'cresta', 'rapado', 'largo', 'punta', 'coleta' o 'calvo' (con una placa en la cabeza)."""
    base = lambda x, y, *_: R(r, k + (x + y) % 2)
    corto = lambda x, y, *_: R(NEGRO, 3 + (x * 3 + y) % 2)
    if estilo == 'calvo':
        p.pinta('cabeza', 'arriba', lambda x, y, *_: R(CROMO, 5 + (x + y) % 3) if 4 <= x <= 6 and 2 <= y <= 6 else None)
        p.pinta('cabeza', 'izquierda', lambda x, y, *_: R(CROMO, 6 - y) if y < 3 and 2 <= x <= 5 else None)
        return
    if estilo in ('cresta', 'coleta'):
        p.pinta('cabeza', 'arriba', lambda x, y, *a: base(x, y) if 2 <= x <= 5 else corto(x, y))
        p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, *_: corto(x, y) if y < 3 else None)
        p.pinta('cabeza', 'espalda', lambda x, y, *_: (base(x, y) if 2 <= x <= 5 else corto(x, y)) if y < 5 else None)
        p.pinta('cabeza', 'frente', lambda x, y, *_: base(x, y) if y == 0 and 2 <= x <= 5 else None)
        p.pinta('cabeza', 'arriba', lambda x, y, *_: base(x, y + 1) if 2 <= x <= 5 else None, 1)
        if estilo == 'cresta':
            p.pinta('cabeza', 'frente', lambda x, y, *_: base(x, y) if y < 2 and 2 <= x <= 5 - y else None, 1)
        else:
            p.pinta('cabeza', 'espalda', lambda x, y, *_: base(x, y) if 3 <= x <= 4 or y < 3 and 2 <= x <= 5 else None, 1)
        return
    if estilo == 'rapado':
        p.pinta('cabeza', 'arriba', corto)
        p.pinta('cabeza', ('derecha', 'izquierda', 'espalda'), lambda x, y, *_: corto(x, y) if y < 4 else None)
        p.pinta('cabeza', 'frente', lambda x, y, *_: corto(x, y) if y == 0 else None)
        return
    cae = 8 if estilo == 'largo' else 5
    p.pinta('cabeza', 'arriba', base)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: base(x, y) if y < 3 or (x < 5 if lado == 'derecha' else x > 2) and y < cae else None)
    p.pinta('cabeza', 'espalda', lambda x, y, *_: base(x, y) if y < cae else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: base(x, y) if y == 0 or y == 1 and x not in (3, 4) else None)
    p.pinta('cabeza', 'arriba', lambda x, y, *_: base(x, y + 1), 1)
    if estilo == 'largo':
        p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: base(x, y) if (x < 6 - y // 3 if lado == 'derecha' else x > 1 + y // 3) else None, 1)
        p.pinta('cabeza', 'espalda', lambda x, y, *_: base(x, y), 1)
        p.pinta('cabeza', 'frente', lambda x, y, *_: base(x, y) if y < 5 - x or y == 0 else None, 1)
    else:
        p.pinta('cabeza', 'frente', lambda x, y, *_: base(x, y) if y < (2, 3, 1, 2, 3, 1, 2, 1)[x] else None, 1)


def visor(p, luz, k=4, alto=(3, 4)):
    """Una banda de luz delante de los ojos, en la segunda capa."""
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(luz, k + (1 if y == alto[0] else 0)) if y in alto else R(NEGRO, 3) if y in (alto[0] - 1, alto[-1] + 1) else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: R(NEGRO, 4) if y in alto and (x > 2 if lado == 'derecha' else x < 5) else None, 1)


def mascara(p, r, luz=None):
    """Una máscara de gas que tapa de la nariz para abajo."""
    p.pinta('cabeza', 'frente', lambda x, y, *_: (R(luz, 4) if luz and y == 6 and x in (2, 5) else R(r, 2 + (x + y) % 2 + (1 if y == 5 else 0))) if y >= 5 and 1 <= x <= 6 else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, *_: R(NEGRO, 2) if y == 5 else None, 1)


def ropa(p, piel, camisa, pantalon, chaqueta=None, luz=None, mangas=True, botas=NEGRO):
    """Camiseta y pantalón, y encima (en la segunda capa) una chaqueta abierta con ribetes de luz."""
    p.pinta('cuerpo', 'todo', liso(camisa, 3, 11))
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: (R(CROMO, 6) if lado == 'frente' and x in (3, 4) else R(NEGRO, 1 + x % 2)) if y == 10 else None)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, 'todo', liso(piel, 4.2, 13))
        p.pinta(b, ALREDEDOR, lambda x, y, *_: R(camisa, 3) if y < 3 else None)
        p.pinta(b, 'arriba', lambda x, y, *_: R(camisa, 4))
        if chaqueta and mangas:
            p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: R(luz, 4) if luz and y == 7 else liso(chaqueta, 3.2, 19)(x, y, lado, w, h) if y < 9 else None, 1)
            p.pinta(b, 'arriba', liso(chaqueta, 3.6, 19), 1)
    for b in ('pierna_d', 'pierna_i'):
        p.pinta(b, 'todo', liso(pantalon, 3, 17))
        fuera = 'derecha' if b == 'pierna_d' else 'izquierda'
        if luz:
            p.pinta(b, fuera, lambda x, y, *_: R(luz, 3) if x == 1 and y < 8 else None)
        p.pinta(b, ALREDEDOR + ('abajo',), lambda x, y, lado, w, h: R(NEGRO, 1) if lado == 'abajo' else R(CROMO, 5) if y == 9 and lado == 'frente' else R(botas, 3 + (x + y) % 2) if y >= 9 else None)
    if chaqueta:
        p.pinta('cuerpo', 'espalda', liso(chaqueta, 3.2, 23), 1)
        p.pinta('cuerpo', ('derecha', 'izquierda'), liso(chaqueta, 3, 23), 1)
        p.pinta('cuerpo', 'frente', lambda x, y, lado, w, h: (R(luz, 4) if luz and x in (2, 5) else liso(chaqueta, 3.2, 23)(x, y, lado, w, h)) if x <= 2 or x >= 5 else None, 1)
        p.pinta('cuerpo', 'arriba', liso(chaqueta, 3.8, 23), 1)


def dibujo(p, parte, lado, filas, colores, x0=0, y0=0, capa=0):
    for y, f in enumerate(filas):
        for x, c in enumerate(f):
            if c != '.':
                p.punto(parte, lado, x0 + x, y0 + y, colores[c], capa)


RAYO = ('...x..', '..xx..', '.xxxx.', '...xx.', '..x...')
CALAVERA = ('.xxxx.', 'x.xx.x', 'xxxxxx', '.x..x.', '..xx..')


def neon(n):
    """Los Neones: jóvenes, limpios, de negro con ribetes cian o rosa."""
    p = Piel()
    piel, luz, r = ((PIEL, CIAN, CIAN), (PALIDA, ROSA, ROSA), (OSCURA, CIAN, BLANCA))[n]
    cara(p, piel, tuple(R(luz, 4))[:3], NEGRO)
    pelo(p, ('punta', 'largo', 'coleta')[n], r, 2)
    ropa(p, piel, TELA, TELA, NEGRO, luz)
    dibujo(p, 'cuerpo', 'espalda', RAYO, {'x': R(luz, 4)}, 1, 2, 1)
    if n != 1:
        visor(p, ROSA if n == 0 else CIAN)
    else:
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(ROSA, 4) if (x, y) in ((1, 5), (1, 6), (6, 5), (6, 6)) else None)
    p.guardar(f'neon_{n}')


def oxidado(n):
    """Los Oxidados: chatarra, cuero viejo, óxido y máscaras."""
    p = Piel()
    piel = (OSCURA, PIEL, PALIDA)[n]
    cara(p, piel, tuple(R(AMARILLO, 5))[:3], NEGRO)
    pelo(p, ('calvo', 'cresta', 'rapado')[n], (NEGRO, OXIDO, NEGRO)[n], 4)
    ropa(p, piel, CUERO_VIEJO, TELA, OXIDO, None, mangas=n == 1, botas=OXIDO)
    dibujo(p, 'cuerpo', 'espalda', CALAVERA, {'x': R(PALIDA, 4)}, 1, 3, 1)
    # remaches, una hombrera de chapa y los brazos vendados
    for x, y in ((0, 1), (7, 1), (0, 5), (7, 5), (1, 9), (6, 9)):
        p.punto('cuerpo', 'frente', x, y, R(CROMO, 6), 1)
    p.pinta('brazo_d', ALREDEDOR + ('arriba',), lambda x, y, lado, w, h: R(CROMO, 3 + (x + y) % 3) if lado == 'arriba' or y < 4 and (x + y) % 5 else R(OXIDO, 4) if y < 4 else None, 1)
    p.pinta('brazo_i', ALREDEDOR, lambda x, y, *_: R(PALIDA, 2 + y % 2) if 5 <= y <= 9 else None)
    if n != 1:
        mascara(p, OXIDO if n == 0 else NEGRO, AMARILLO)
    else:
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(NEGRO, 2) if y in (3, 5) and 0 <= x <= 7 and x not in (3, 4) else None)
    p.guardar(f'oxidado_{n}')


CUERO_VIEJO = ramp('#120c08', '#1e140d', '#2c1e13', '#3b291b', '#4b3625', '#5c4431', '#6e533e')


def portero():
    """El de la puerta de la clínica: traje, corbata y gafas de sol."""
    p = Piel()
    cara(p, OSCURA, (20, 20, 24), NEGRO)
    pelo(p, 'calvo', NEGRO)
    ropa(p, OSCURA, BLANCA, NEGRO, NEGRO, None)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(ROJO, 3) if x in (3, 4) and 1 <= y <= 8 and not (y > 6 and x == 4) else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(NEGRO, 1 if x not in (1, 5) else 5) if y == 4 and x != 3 and x != 4 or y == 3 else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: R(NEGRO, 2) if y == 3 and (x > 2 if lado == 'derecha' else x < 5) else None, 1)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR, lambda x, y, *_: R(BLANCA, 5) if y == 9 else None, 1)
    p.guardar('portero')


def ciberpsicopata(n):
    """Ya queda poco de ellos: piel gris, venas, ropa rota y media cara de metal."""
    p = Piel()
    luz = (ROJO, AMARILLO, VERDE)[n]
    cara(p, PALIDA, tuple(R(luz, 5))[:3], NEGRO)
    # media cara es una placa, y la boca, una reja
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(luz, 5) if (x, y) == (6, 4) else R(NEGRO, 1) if (x, y) in ((5, 4), (5, 3), (6, 3)) else R(CROMO, int(7 - y * 0.6)) if x >= 5 else R(NEGRO, 1 + x % 2 * 4) if y == 6 and x > 1 else None)
    p.pinta('cabeza', 'izquierda', lambda x, y, *_: R(CROMO, int(6 - y * 0.5 + (x % 3 == 0))) if x < 5 else None)
    p.pinta('cabeza', ('frente', 'derecha'), lambda x, y, lado, w, h: R(luz, 1) if h2(x, y, 300 + n) > 0.86 and not (lado == 'frente' and (x > 3 or 3 <= y <= 4)) else None)
    pelo(p, ('rapado', 'largo', 'punta')[n], (NEGRO, PALIDA, VERDE)[n], (3, 1, 1)[n])
    ropa(p, PALIDA, (TELA, CUERO_VIEJO, BLANCA)[n], VAQUERO if n != 1 else TELA, None, luz)
    # la camiseta, hecha jirones: se ve la carne y el cromo de dentro
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: (R(CROMO, 3 + (x + y) % 4) if (x + y) % 3 else R(luz, 4)) if lado == 'frente' and 3 <= x <= 5 and 2 <= y <= 6 and h2(x, y, 71 + n) > 0.2 else R(PALIDA, 3) if h2(x, y, 81 + n) > 0.8 and y < 10 else None)
    p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(luz, 5) if x in (3, 4) and y % 3 == 1 and y < 10 else R(CROMO, 4) if x in (3, 4) and y < 10 else None)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR, lambda x, y, *_: R(luz, 1) if h2(x, y, 90 + n) > 0.85 and y > 2 else None)
    p.guardar(f'ciberpsicopata_{n}')


def jefe_neon():
    """La Dama Neón: melena rosa, abrigo largo blanco con luces y el mono negro."""
    p = Piel()
    cara(p, PALIDA, tuple(R(CIAN, 5))[:3], ROSA, 2)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(ROSA, 3) if y == 6 and x in (3, 4) else R(CIAN, 4) if (x, y) in ((1, 5), (0, 4), (6, 5), (7, 4)) else None)
    pelo(p, 'largo', ROSA, 2)
    ropa(p, PALIDA, NEGRO, NEGRO, BLANCA, ROSA)
    dibujo(p, 'cuerpo', 'espalda', RAYO, {'x': R(CIAN, 3)}, 1, 2, 1)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(CIAN, 3) if (x + y) % 4 == 0 and 3 <= x <= 4 and y < 10 else None)
    # el abrigo le llega a las rodillas
    for b in ('pierna_d', 'pierna_i'):
        dentro = 3 if b == 'pierna_d' else 0
        p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: None if lado == 'frente' and x == dentro or y > 6 else R(ROSA, 4) if y == 6 else liso(BLANCA, 3.2, 29)(x, y, lado, w, h), 1)
    p.guardar('jefe_neon')


def jefe_oxidado():
    """El Rey Óxido: corona de tornillos, barba, hombreras de chapa y una capa de chatarra."""
    p = Piel()
    cara(p, PIEL, tuple(R(AMARILLO, 5))[:3], OXIDO, 3)
    p.pinta('cabeza', ('frente', 'derecha', 'izquierda'), lambda x, y, lado, w, h: R(OXIDO, 3 + (x + y) % 2) if y >= 5 and not (lado == 'frente' and y == 5 and x in (3, 4)) and (lado != 'derecha' or x > 4) and (lado != 'izquierda' or x < 3) else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(OXIDO, 4 + x % 2) if y >= 6 and 1 <= x <= 6 else None, 1)
    pelo(p, 'rapado', NEGRO)
    p.pinta('cabeza', ALREDEDOR, lambda x, y, *_: R(AMARILLO, 5) if y == 1 and x % 2 == 0 else R(CROMO, 5 + x % 3) if y == 2 else R(CROMO, 7) if y == 0 and x % 2 == 0 else R(ROJO, 5) if y == 1 and x == 3 else None, 1)
    ropa(p, PIEL, CUERO_VIEJO, CUERO_VIEJO, OXIDO, AMARILLO, botas=OXIDO)
    dibujo(p, 'cuerpo', 'espalda', CALAVERA, {'x': R(AMARILLO, 5)}, 1, 3, 1)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(CROMO, 4 + (x + y) % 3) if 2 <= x <= 5 and 1 <= y <= 5 else None)
    p.punto('cuerpo', 'frente', 3, 3, R(ROJO, 5)); p.punto('cuerpo', 'frente', 4, 3, R(ROJO, 5))
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR + ('arriba',), lambda x, y, lado, w, h: R(CROMO, 3 + (x * 2 + y) % 4) if lado == 'arriba' or y < 4 else R(OXIDO, 2) if y == 4 else None, 1)
    p.guardar('jefe_oxidado')


def cirujano():
    """El cirujano: bata con manchas, guantes verdes, mascarilla y un visor con aumento en la frente."""
    p = Piel()
    cara(p, PIEL, tuple(R(CIAN, 5))[:3], BLANCA, 3)
    pelo(p, 'punta', BLANCA, 2)
    ropa(p, PIEL, VERDE, TELA, BLANCA, None)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(BLANCA, 2) if x in (2, 5) else R(ROJO, 2) if (x, y) in ((1, 7), (1, 8), (0, 8), (6, 5), (6, 6)) else None, 1)
    for x, y in ((6, 2), (6, 3)):
        p.punto('cuerpo', 'frente', x, y, R(CIAN, 4 if y == 2 else 2), 1)
    # el faldón de la bata, los guantes, la mascarilla y el visor
    for b in ('pierna_d', 'pierna_i'):
        dentro = 3 if b == 'pierna_d' else 0
        p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: None if lado == 'frente' and x == dentro or y > 5 else R(ROJO, 2) if lado == 'frente' and h2(x, y, 401) > 0.9 else liso(BLANCA, 3.2, 31)(x, y, lado, w, h), 1)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR + ('abajo',), lambda x, y, lado, w, h: R(VERDE, 3 + (x + y) % 2) if lado == 'abajo' or y >= 9 else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(VERDE, 4 + (y == 5)) if y >= 5 and 1 <= x <= 6 else R(NEGRO, 3) if y == 2 else R(CIAN, 5) if (x, y) in ((5, 1), (6, 1)) else R(CROMO, 5) if y == 1 and x in (4, 7) else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda', 'espalda'), lambda x, y, *_: R(NEGRO, 3) if y == 2 else None, 1)
    p.guardar('cirujano')


def ver(ruta, nombres):
    """De frente y de espaldas, con la segunda capa encima."""
    w = Image.new('RGB', (min(5, len(nombres)) * 360, 330 * ((len(nombres) + 4) // 5)), (110, 116, 124))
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
            w.paste(q, (i % 5 * 360 + 10 + j * 175, i // 5 * 330 + 5), q)
    w.save(ruta)


PIELES = {'voluntario': voluntario, **{f'neon_{n}': (lambda n=n: neon(n)) for n in range(3)}, **{f'oxidado_{n}': (lambda n=n: oxidado(n)) for n in range(3)},
          **{f'ciberpsicopata_{n}': (lambda n=n: ciberpsicopata(n)) for n in range(3)}, 'portero': portero, 'jefe_neon': jefe_neon, 'jefe_oxidado': jefe_oxidado, 'cirujano': cirujano}

if __name__ == '__main__':
    for f in PIELES.values():
        f()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2], list(PIELES))
    print('hecho')

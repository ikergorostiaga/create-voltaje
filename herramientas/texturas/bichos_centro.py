"""Los bichos del Centro de la Tierra: el topo minero, el geodón (en cuatro colores) y el Escorpión de cristal. Como en bichos.py, las medidas
están solo aquí y de aquí sale MallasCentro.java.
    python3 herramientas/texturas/bichos_centro.py            (con "ver X.png" al final, solo los dibuja)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

import bichos
from bichos import azar, dibujar, empaquetar, lados, mezcla, pintar
from bichos_venus import grietas

PLA = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'planeta', 'src', 'main'))
TEX = os.path.join(PLA, 'resources', 'assets', 'voltaje_planeta', 'textures', 'entity')

# ------------------------------------------------------------ las formas
TOPO = lados([
    ('cuerpo', None, (0, 18, 0), (0, 0, 0), [('pelo', -5, -4, -7, 10, 8, 13), ('pelo', -4, -5, -5, 8, 1, 9), ('pelo', -4, -3, 6, 8, 6, 2)]),
    ('cabeza', 'cuerpo', (0, 0, -6), (0, 0, 0), [('pelo', -4, -3, -5, 8, 6, 5), ('morro', -2, 0, -8, 4, 3, 3), ('nariz', -1.5, 0, -9, 3, 2, 1), ('diente', -1, 3, -8, 2, 1, 1)]),
    ('ojo_d', 'cabeza', (-3, -1, -5), (0, 0, 0), [('ojito', -0.5, -0.5, -0.4, 1, 1, 1)]),
    ('casco', 'cabeza', (0, -3, -2), (-0.10, 0, 0), [('casco', -4.5, -3, -3, 9, 3, 6), ('casco', -3, -4, -2, 6, 1, 4), ('ala', -4.5, -0.6, -5, 9, 1, 2), ('linterna', -1.5, -3, -4.4, 3, 3, 2)]),
    ('mano_d', 'cuerpo', (-5, 2, -4), (0, 0.25, 0.1), [('garra', -3, -1, -3, 4, 3, 4), ('una', -3, 0, -7, 4, 2, 4)]),
    ('pie_d', 'cuerpo', (-4, 3, 4), (0, 0.2, 0), [('garra', -1.5, 0, -2, 3, 3, 4)]),
    ('cola', 'cuerpo', (0, 0, 7), (0.3, 0, 0), [('garra', -0.5, -0.5, 0, 1, 1, 6)]),
])
GEODON = lados([
    ('bola', None, (0, 13, 0), (0, 0, 0), [('dentro', -4, -5, -6, 8, 11, 12)]),
    ('punta1', 'bola', (0, -4, -2), (0.2, 0, 0.1), [('pincho', -2, -6, -2, 4, 7, 4)]),
    ('punta2', 'bola', (1, -3, 3), (-0.35, 0.3, -0.15), [('pincho', -1.5, -6, -1.5, 3, 7, 3)]),
    ('punta3', 'bola', (0, 0, -5), (1.1, 0, 0), [('pincho', -1.5, -5, -1.5, 3, 6, 3)]),
    ('concha_d', 'bola', (0, 8, 0), (0, 0, 0), [('concha', -9, -17, -9, 9, 17, 18), ('costra', -10, -14, -6, 1, 11, 12), ('costra', -7, -18, -6, 7, 1, 12), ('costra', -7, -15, -10, 7, 12, 1), ('costra', -7, -15, 9, 7, 12, 1)]),
    ('cabeza', None, (0, 15, -9), (0, 0, 0), [('concha', -3, -3, -4, 6, 5, 5), ('ojo', -3.4, -2, -4.4, 2, 2, 1), ('ojo', 1.4, -2, -4.4, 2, 2, 1)]),
    ('pata1_d', None, (-6, 20, -5), (0, 0, 0), [('concha', -2, 0, -2, 4, 4, 4)]),
    ('pata2_d', None, (-6, 20, 5), (0, 0, 0), [('concha', -2, 0, -2, 4, 4, 4)]),
])
_GIRO = (0.55, 0.62, 0.80, 0.80, 0.55)
ESCORPION = lados([
    ('cuerpo', None, (0, 14, 0), (0, 0, 0), [('quitina', -8, -4, -10, 16, 8, 19), ('placa', -7, -6, -9, 14, 2, 6), ('placa', -6, -6, -2, 12, 2, 5), ('placa', -5, -6, 4, 10, 2, 4), ('vientre', -7, 4, -9, 14, 1, 17)]),
    ('lomo1', 'cuerpo', (0, -6, -5), (-0.35, 0, 0), [('cristal', -2, -8, -2, 4, 9, 4)]),
    ('lomo2_d', 'cuerpo', (-5, -5, -3), (-0.3, 0, -0.5), [('cristal', -1.5, -6, -1.5, 3, 7, 3)]),
    ('lomo3_d', 'cuerpo', (-4, -5, 3), (-0.55, 0, -0.42), [('cristal', -1.5, -5, -1.5, 3, 6, 3)]),
    ('cabeza', 'cuerpo', (0, 0, -10), (0, 0, 0), [('quitina', -6, -3, -5, 12, 6, 6), ('placa', -5, -4, -4, 10, 1, 4), ('ojo', -5, -2, -5.5, 3, 2, 1), ('ojo', 2, -2, -5.5, 3, 2, 1), ('ojo', -1.5, -3, -5.5, 3, 1, 1)]),
    ('colmillo_d', 'cabeza', (-2, 2, -5), (0.1, 0, 0), [('filo', -1.5, -1, -4, 3, 3, 4)]),
    ('brazo_d', 'cuerpo', (-7, 1, -8), (0, 0.75, 0), [('quitina', -2, -2, -11, 4, 4, 12)]),
    ('mano_d', 'brazo_d', (0, 0, -10), (0, -1.05, 0), [('quitina', -5, -4, -8, 9, 8, 9), ('placa', -4, -5, -7, 7, 1, 7), ('filo', -5, -3, -17, 4, 6, 9)]),
    ('dedo_d', 'mano_d', (2.5, 0, -7), (0, 0, 0), [('filo', -1, -2.5, -9, 3, 5, 9)]),
    *[(f'pata{i}_d', 'cuerpo', (-7, 1, z), (0, g, 0.55), [('fino', -12, -1.5, -1.5, 13, 3, 3)]) for i, z, g in ((1, -6, -0.5), (2, -2, -0.15), (3, 2, 0.2), (4, 6, 0.55))],
    *[(f'tibia{i}_d', f'pata{i}_d', (-11.5, 0, 0), (0, 0, -0.80), [('garra', -1.4, -1, -1, 2, 17, 2)]) for i in (1, 2, 3, 4)],
    ('cola1', 'cuerpo', (0, -2, 8), (_GIRO[0], 0, 0), [('quitina', -4, -3, -1, 8, 6, 10), ('placa', -3, -4, 1, 6, 1, 7)]),
    ('cola2', 'cola1', (0, 0, 9), (_GIRO[1], 0, 0), [('quitina', -3, -3, -1, 6, 6, 10), ('placa', -2, -4, 1, 4, 1, 7)]),
    ('cola3', 'cola2', (0, 0, 9), (_GIRO[2], 0, 0), [('quitina', -3, -2.5, -1, 6, 5, 10), ('placa', -2, -3.5, 1, 4, 1, 7)]),
    ('cola4', 'cola3', (0, 0, 9), (_GIRO[3], 0, 0), [('quitina', -2.5, -2.5, -1, 5, 5, 9)]),
    ('bulbo', 'cola4', (0, 0, 8), (_GIRO[4], 0, 0), [('cristal', -3.5, -3.5, -1, 7, 7, 7), ('cristal', -2, -2, 6, 4, 4, 3), ('filo', -1, -1, 9, 2, 2, 5)]),
])
BICHOS = {'topo': ('topo_minero', TOPO, 64, 64), 'geodon': ('geodon', GEODON, 128, 128), 'escorpion': ('escorpion_cristal', ESCORPION, 256, 128)}

# ------------------------------------------------------------ los colores
PIEDRA = {'oscuro': (38, 28, 30), 'medio': (84, 62, 56), 'claro': (142, 112, 98)}
COLOR = [{'luz': (255, 150, 226), 'cris': (226, 74, 176), 'hondo': (120, 24, 104)}, {'luz': (170, 236, 255), 'cris': (52, 160, 236), 'hondo': (20, 62, 150)},
         {'luz': (190, 255, 196), 'cris': (54, 206, 122), 'hondo': (12, 100, 76)}, {'luz': (255, 232, 150), 'cris': (244, 160, 38), 'hondo': (150, 66, 10)}]
TIERRA = {'oscuro': (34, 28, 34), 'medio': (74, 62, 70), 'claro': (120, 104, 110), 'rosa': (240, 156, 164), 'uno': (246, 226, 206), 'casco': (250, 190, 40), **COLOR[3]}
VIOLETA = {'oscuro': (22, 13, 38), 'medio': (62, 36, 92), 'claro': (140, 92, 178), **COLOR[0]}


def vidrio(s, x, y, w, h, c, g=4):
    """Un trozo de cristal tallado: caras de distinto tono con el canto claro."""
    d, n = grietas(s, x, y + x // 3, g)
    t = azar(s, n, 4)
    col = mezcla(c['hondo'], c['cris'], 0.35 + 0.65 * t) if t < 0.72 else mezcla(c['cris'], c['luz'], (t - 0.72) * 2.6)
    if d < 1.0:
        col = mezcla(col, c['luz'], 0.6)
    return col, 0.42 + 0.4 * t + (0.15 if d < 1 else 0)


def cara(mat, w, h, lado, s, c):
    img, glow = np.zeros((h, w, 4), np.uint8), np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.16, 'abajo': 0.62, 'frente': 1.0, 'atras': 0.86, 'der': 0.93, 'izq': 0.93}[lado]
    pared = lado not in ('arriba', 'abajo')
    for y in range(h):
        for x in range(w):
            r, borde = azar(s, x, y, 7), x == 0 or y == 0 or x == w - 1 or y == h - 1
            brilla, col = 0, None
            # ---------------- el topo
            if mat == 'pelo':
                col = mezcla(c['medio'], c['oscuro'], 0.55 * azar(s, x, y // 2, 3) + (0.25 if pared and y > h * 0.6 else 0))
                if azar(s, x, y // 3, 5) > 0.8:
                    col = mezcla(col, c['claro'], 0.5)
            elif mat == 'morro' or mat == 'garra' and 'uno' in c:
                col = mezcla(c['rosa'], c['medio'], 0.15 + 0.25 * r)
            elif mat == 'nariz':
                col = mezcla((255, 120, 136), (255, 214, 214), 0.7 if (x, y) == (0, 0) else 0.1 * r)
            elif mat in ('diente', 'una'):
                col = mezcla(c['uno'], c['medio'], 0.1 + 0.15 * r)
                if mat == 'una' and lado in ('arriba', 'abajo', 'frente') and x % 2 == 1:
                    col = mezcla(c['rosa'], c['oscuro'], 0.45)
            elif mat == 'ojito':
                col = (12, 10, 14)
            elif mat in ('casco', 'ala'):
                col = mezcla(c['casco'], (150, 92, 10), 0.12 + 0.2 * r + (0.25 if pared and y == h - 1 else 0))
                if lado == 'arriba' and x == w // 2:
                    col = mezcla(c['casco'], (255, 255, 255), 0.5)
                if azar(s, x, y, 9) > 0.93:
                    col = mezcla(col, c['oscuro'], 0.5)
            elif mat == 'linterna':
                col = (96, 104, 112) if lado != 'frente' or borde and (x + y) % 2 == 0 else (255, 246, 200)
                if lado == 'frente':
                    col, brilla = (255, 244, 196), 1
            # ---------------- la roca del geodón y la coraza del escorpión
            elif mat in ('concha', 'costra', 'quitina', 'placa'):
                g = {'concha': 5, 'costra': 4, 'quitina': 6, 'placa': 5}[mat]
                d, n = grietas(s, x, y, g)
                tono = azar(s, n, 3)
                col = mezcla(c['oscuro'], c['medio'], 0.35 + 0.65 * tono)
                if mat in ('costra', 'placa'):
                    col = mezcla(col, c['claro'], 0.28)
                if d < 0.9:
                    col = mezcla(c['oscuro'], (0, 0, 0), 0.35)
                    if azar(s, n, 8) > (0.72 if mat in ('concha', 'costra') else 0.55):       # por la raja asoma el cristal
                        col, brilla = mezcla(c['cris'], c['luz'], r * 0.6), 0.75
                elif d < 1.8 and (y == 0 or grietas(s, x, y - 1, g)[1] != n):
                    col = mezcla(col, c['claro'], 0.5)
                # por dentro, la media concha es toda cristales
                if mat == 'concha' and w > 12 and lado == 'izq':
                    f = max(abs(x - (w - 1) / 2) / (w / 2), abs(y - (h - 1) / 2) / (h / 2))
                    if f < 0.86:
                        col, brilla = vidrio(s, x, y, w, h, c, 3)
                        brilla += 0.25 * (1 - f)
                    elif f < 0.95:
                        col, brilla = mezcla((236, 224, 214), c['claro'], 0.3 * r), 0.15
                if mat == 'placa' and lado == 'arriba' and azar(s, x // 2, y // 2, 21) < 0.12 and not brilla:
                    col, brilla = c['cris'], 0.55
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.07)
                if borde and not brilla:
                    col = mezcla(col, c['claro'], 0.25) if y == 0 or x == 0 else mezcla(col, (0, 0, 0), 0.25)
            elif mat == 'vientre':
                col = mezcla(c['medio'], c['hondo'], 0.3 + 0.3 * (y % 4 == 0) + 0.2 * r)
            elif mat in ('cristal', 'pincho', 'dentro'):
                col, brilla = vidrio(s, x, y, w, h, c, 3 if min(w, h) < 5 else 4)
                if pared and mat != 'dentro':
                    k = 1 - y / max(1, h - 1)
                    col = mezcla(col, c['luz'], 0.55 * k * k)
                    if x in (0, w - 1):
                        col = mezcla(col, (255, 255, 255), 0.35)
            elif mat == 'filo':
                col, brilla = vidrio(s, x, y, w, h, c, 4)
                largo, k = (w, x) if w >= h else (h, y)
                col = mezcla(col, (255, 255, 255), 0.4 if borde else 0.08)
                brilla = min(1, brilla + 0.15)
            elif mat == 'ojo':
                f = math.hypot((x - (w - 1) * 0.4) / w, (y - (h - 1) * 0.35) / h)
                col, brilla = mezcla((255, 255, 255), c['luz'], min(1, f * 1.8)), 1
            elif mat in ('fino', 'garra2'):
                k = x if w >= h else y
                col = mezcla(c['medio'], c['oscuro'], 0.3 + 0.4 * (k % 5 == 4) + 0.2 * r)
                if k % 5 == 0:
                    col = mezcla(col, c['claro'], 0.4)
                if k % 5 == 2 and r > 0.5:
                    col, brilla = c['cris'], 0.6
            if mat == 'garra' and 'uno' not in c:       # las patas del escorpión acaban en cristal
                k = y / max(1, h - 1)
                col, brilla = mezcla(c['medio'], c['oscuro'], 0.3 + 0.4 * (y % 5 == 4) + 0.2 * r), 0
                if pared and k > 0.62 or lado == 'abajo':
                    col, brilla = vidrio(s, x, y, w, h, c, 3)
                    col = mezcla(col, c['luz'], max(0, k - 0.6))
            if col is None:
                continue
            col = tuple(max(0, min(255, v * (base if brilla < 0.5 else 1))) for v in col)
            img[y, x] = (*map(int, col), 255)
            if brilla > 0.05:
                glow[y, x] = (*[int(v * min(1, brilla) * 0.8) for v in col], 255)
    return img, glow


def aguijon():
    """Dónde queda la punta, en bloques, con el modelo al doble: tiene que coincidir con EscorpionEntity.aguijon."""
    mats = {None: (np.eye(3), np.zeros(3))}
    for n, padre, p, g, _ in ESCORPION:
        A, t = mats[padre]
        mats[n] = (A @ bichos.giro(*g), t + A @ np.array(p, float))
    A, t = mats['bulbo']
    q = t + A @ np.array([0, 0, 14.0])
    return (24 - q[1]) / 8, -q[2] / 8


if __name__ == '__main__':
    print('aguijón: alto %.2f, delante %.2f' % aguijon())
    ver = 'ver' in sys.argv
    fichas = [('topo', '', TIERRA, 24), ('geodon', '_0', {**PIEDRA, **COLOR[0]}, 15), ('geodon', '_1', {**PIEDRA, **COLOR[1]}, 15), ('geodon', '_2', {**PIEDRA, **COLOR[2]}, 15), ('geodon', '_3', {**PIEDRA, **COLOR[3]}, 15), ('escorpion', '', VIOLETA, 8.5)]
    hojas = []
    for que, cola, c, e in fichas:
        archivo, partes, W, H = BICHOS[que]
        sitios = empaquetar(partes, W, H)
        img, glow = pintar(partes, sitios, W, H, c, cara)
        if not ver:
            os.makedirs(TEX, exist_ok=True)
            Image.fromarray(img).save(os.path.join(TEX, archivo + cola + '.png'))
            Image.fromarray(glow).save(os.path.join(TEX, archivo + cola + '_brillo.png'))
            continue
        if cola in ('_1', '_2'):
            continue
        dib = partes
        if que == 'geodon' and cola == '_3':        # abierto
            dib = [(n, p, o, (0, 0, -0.75 if n == 'concha_d' else 0.75) if n.startswith('concha') else g, cs) for n, p, o, g, cs in partes]
        fila = Image.new('RGB', (480 * 4, 480))
        for i, (y, noche) in enumerate(((30, False), (100, False), (200, False), (30, True))):
            fila.paste(dibujar(dib, sitios, img, glow, y, e * 0.75, 480, noche), (480 * i, 0))
        hojas.append(fila)
    if ver:
        t = Image.new('RGB', (480 * 4, 480 * len(hojas)))
        for i, f in enumerate(hojas):
            t.paste(f, (0, 480 * i))
        t.save(sys.argv[-1])
    else:
        bichos.ESP = PLA
        ruta = os.path.join(PLA, 'java', 'com', 'voltaje', 'espacio', 'client')
        os.makedirs(ruta, exist_ok=True)
        bichos.java(BICHOS, 'MallasCentro', 'Las formas de los bichos del Centro de la Tierra. Este archivo lo escribe herramientas/texturas/bichos_centro.py: los cambios, allí.')
        malla = open(os.path.join(ruta, 'MallasCentro.java')).read().replace('package com.voltaje.espacio.client;', 'package com.voltaje.planeta.client;')
        os.remove(os.path.join(ruta, 'MallasCentro.java'))
        for d in (ruta, os.path.dirname(ruta)):
            os.rmdir(d)
        open(os.path.join(PLA, 'java', 'com', 'voltaje', 'planeta', 'client', 'MallasCentro.java'), 'w').write(malla)

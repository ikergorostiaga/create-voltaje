"""Texturas y modelos de Voltaje: Cromo 0.1.0: el sillón de operaciones con sus brazos, los materiales, las luces y la pantalla del cuerpo.
Los implantes (en el cuerpo y como objetos) los dibujan cromo_cuerpo.py y cromo_iconos.py.
    python3 arte_cromo.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cromo', 'src', 'main', 'resources', 'assets', 'voltaje_cromo'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/gui', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from px import Tex, R, h2, lerpc, ramp, save
from geo import block_model, fc
from piezas import giro, pieza as _pieza

NEGRO = ramp('#07090d', '#0c0f15', '#12161e', '#191e28', '#212733', '#2a3140', '#353d4e', '#434d60', '#566176', '#6e7a90')
CROMO = ramp('#151a22', '#2a323d', '#434d5a', '#5f6b79', '#7e8b99', '#9ba7b4', '#b7c2cd', '#d0d9e1', '#e6ecf1', '#ffffff')
CIAN = ramp('#04323c', '#07606e', '#0b93a4', '#16c4d8', '#38e8ff', '#8ff6ff', '#dcfeff', '#ffffff')
ROSA = ramp('#3d0428', '#730949', '#ad106e', '#e0208f', '#ff3cbe', '#ff86d8', '#ffd0f0', '#ffffff')
CUERO = ramp('#0b0a0e', '#131118', '#1b1822', '#24202d', '#2e2939', '#3a3447', '#494258', '#5c546d')
N = 'voltaje_cromo:block/'
LADOS = ('north', 'south', 'east', 'west')


def B(n):
    return N + n


def modelo(nombre, tex, els, rt='minecraft:cutout', parent='minecraft:block/block', display=None):
    for e in els:
        for lado in ('from', 'to'):
            assert all(-16 <= v <= 32 for v in e[lado]), (nombre, e['from'], e['to'])
    json.dump(block_model({k: v if ':' in v else B(v) for k, v in tex.items()}, els, parent=parent, render_type=rt, display=display), open(f'{px.OUT}/models/block/{nombre}.json', 'w'))


def pieza(f, t, tex, **k):
    """Como la de piezas.py, pero en el cromo el reflejo entero cabe en el lado corto de cada cara."""
    e = _pieza(f, t, tex, **k)
    if tex in ('#cromo', '#cromo_v'):
        for c in e['faces'].values():
            u0, v0, u1, v1 = c['uv']
            if u1 - u0 > v1 - v0:
                c.update(texture='#cromo', uv=[u0, 0, u1, 16])
            else:
                c.update(texture='#cromo_v', uv=[0, v0, 16, v1])
    return e


def blockstate(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def objeto(nombre, padre=None):
    d = {'parent': B(padre)} if padre else {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_cromo:item/{nombre}'}}
    json.dump(d, open(f'{px.OUT}/models/item/{nombre}.json', 'w'), indent=2)


# ====================================================================== las texturas
def chapa():
    """Chapa negra mate con juntas y cuatro tornillos."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 4 + (h2(x, y, 31) - 0.5) * 0.9 + (0.9 if (x + y) % 16 < 3 else 0)
            if y in (0, 8):
                k += 1.6
            if y in (7, 15):
                k -= 2.2
            if x == 0 and y != 7:
                k += 1
            if x == 15:
                k -= 1.6
            t.px(x, y, R(NEGRO, int(k + 0.5)))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(CROMO, 3)); t.px(x + 1, y + 1, R(NEGRO, 1))
    return t


def cromado(vertical=False):
    """El reflejo del cromo: cielo claro, la raya oscura del horizonte y el suelo."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = (x if vertical else y) + math.sin((y if vertical else x) * 0.7) * 0.6
            v = max(0, min(15, v))
            k = 9 - v * 0.55 if v < 6 else 5.7 - (v - 6) * 1.6 if v < 8.5 else 1.7 + (v - 8.5) * 0.75
            t.px(x, y, R(CROMO, int(k + h2(x, y, 41) * 0.7)))
    return t


def cuero():
    """Acolchado negro con costuras rosas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            u, v = (x + y) % 8, (x - y) % 8
            d = min(u, 8 - u, v, 8 - v)
            t.px(x, y, R(CUERO, int(1.4 + d * 0.95 + (h2(x, y, 51) > 0.85) * 0.8)))
    for x in range(16):
        if x % 3 != 2:
            t.px(x, 0, R(ROSA, 3)); t.px(x, 15, R(ROSA, 2))
    return t


def neon(r, seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, 4 + (1 if (x // 2 + y) % 4 else 0) + (1 if h2(x, y, seed) > 0.8 else 0)))
    return t


def junta():
    """Un disco de cromo con su eje: las articulaciones de los brazos."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d, a = math.hypot(x - 7.5, y - 7.5), math.atan2(y - 7.5, x - 7.5)
            if d < 2:
                c = R(CIAN, 5)
            elif d < 3.2:
                c = R(NEGRO, 1)
            elif d < 6.4:
                c = R(CROMO, int(5 + 3 * math.cos(a + 2.3) + (d < 4) * 1))
            else:
                c = R(NEGRO, 4 if x + y < 15 else 2)
            t.px(x, y, c)
    return t


def goma():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NEGRO, [1, 4, 6, 3][y % 4] + (1 if x in (5, 6) else 0) - (1 if x in (0, 15) else 0)))
    return t


def bloque():
    """El bloque de cromo: una plancha pulida con el marco biselado y el reflejo en diagonal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = (x * 0.35 + y) % 16
            k = 9 - v * 0.5 if v < 7 else 4.5 - (v - 7) * 1.4 if v < 9 else 2 + (v - 9) * 0.8
            if x in (0, 15) or y in (0, 15):
                k = 9 if x == 0 or y == 0 else 2
            elif x in (1, 14) or y in (1, 14):
                k = 3 if x == 1 or y == 1 else 8
            t.px(x, y, R(CROMO, int(k + h2(x, y, 61) * 0.6)))
    return t


# ====================================================================== el sillón (el norte es la cabecera; los pies, en z = 16)
CAMA = giro('x', 22.5, (8, 6.4, 14))


def sillon():
    p = lambda f, t, tex, **k: pieza(f, t, tex, **k)
    c = lambda f, t, tex, **k: pieza(f, t, tex, rot=CAMA, **k)
    els = [
        # la peana, con su tira de neón, y la columna hidráulica
        p((1.5, 0, -13), (14.5, 1.4, 13), '#chapa'), p((0.6, 0, -11), (1.5, 0.9, 11), '#cromo'), p((14.5, 0, -11), (15.4, 0.9, 11), '#cromo'),
        p((1.3, 1.4, -12.6), (1.9, 1.8, 12.6), '#rosa', brillo='todo'), p((14.1, 1.4, -12.6), (14.7, 1.8, 12.6), '#rosa', brillo='todo'),
        p((4.4, 1.4, -7), (11.6, 3.4, 8), '#chapa'), p((5.4, 3.4, -5.4), (10.6, 9, 1), '#chapa'), p((6.4, 9, -4.4), (9.6, 12, -1.2), '#cromo_v'),
        p((5.8, 3.4, 2.4), (10.2, 6, 7), '#cromo_v'), p((5.3, 5, -3.6), (5.5, 7.4, -0.8), '#cian', brillo='todo'), p((10.5, 5, -3.6), (10.7, 7.4, -0.8), '#cian', brillo='todo'),
        # los tubos del suero, que suben por detrás
        p((3.2, 1.4, -12.2), (4.2, 17, -11.2), '#goma'), p((11.8, 1.4, -12.2), (12.8, 17, -11.2), '#goma'),
        # el mástil, con la barra de los brazos y la de la lámpara
        p((5.6, 1.4, -16), (10.4, 30.6, -12.8), '#chapa'), p((5, 1.4, -15.6), (5.6, 28, -13.2), '#cromo_v'), p((10.4, 1.4, -15.6), (11, 28, -13.2), '#cromo_v'),
        p((7.4, 21.6, -12.8), (8.6, 28.6, -12.6), '#cian', brillo='todo'),
        p((-2.6, 16.4, -15.8), (18.6, 18.4, -13.2), '#cromo'), p((-3, 15.8, -16), (0, 19, -13), '#chapa'), p((16, 15.8, -16), (19, 19, -13), '#chapa'),
        p((7, 29, -12.8), (9, 30.6, -4.4), '#cromo'), p((6.4, 28.6, -6.4), (9.6, 31, -3.6), '#junta'),
        # la cama: el marco, los tres cojines, el reposacabezas y el estribo
        c((2.6, 4, -15.6), (13.4, 5.4, 15), '#chapa'), c((3, 5.4, 4.8), (13, 6.5, 14.4), '#cuero'), c((3, 5.4, -4.6), (13, 6.5, 4.4), '#cuero'), c((3, 5.4, -10.4), (13, 6.5, -5), '#cuero'),
        c((4.6, 5.4, -15.8), (11.4, 7.1, -10.8), '#cuero'), c((3, 5.4, 14.6), (13, 8.4, 15.6), '#cromo'),
        c((2.2, 4.4, -15), (2.6, 5, 14.6), '#cian', brillo='todo'), c((13.4, 4.4, -15), (13.8, 5, 14.6), '#rosa', brillo='todo'),
        # los reposabrazos con las correas
        c((0.5, 5, -6), (2.6, 6.4, 3.4), '#cuero'), c((13.4, 5, -6), (15.5, 6.4, 3.4), '#cuero'), c((0.8, 3.4, -2.4), (2, 5, -0.8), '#cromo'), c((14, 3.4, -2.4), (15.2, 5, -0.8), '#cromo'),
        c((0.3, 6.4, 1.2), (2.8, 6.8, 2.4), '#cromo'), c((13.2, 6.4, 1.2), (15.7, 6.8, 2.4), '#cromo'),
        # el proyector del monitor, en un brazo
        c((0.7, 6.4, -5.4), (2.4, 7.4, -3.2), '#chapa'), c((1, 7.4, -5), (2.1, 7.6, -3.6), '#cian', brillo='todo'),
    ]
    return els


T = {'chapa': 'chapa_negra', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'cuero': 'cuero', 'cian': 'neon_cian', 'rosa': 'neon_rosa', 'goma': 'goma', 'junta': 'junta', 'particle': 'chapa_negra'}


def torreta():
    return [pieza((-2.2, -2, -2.2), (2.2, 0.2, 2.2), '#chapa'), pieza((-1.7, 0.2, -1.7), (1.7, 1, 1.7), '#cian', brillo='todo'), pieza((-2, 0.9, -2), (2, 1.4, 2), '#cromo'),
            pieza((-2.3, -1.2, -1.3), (-1.4, 1.9, 1.3), '#junta'), pieza((1.4, -1.2, -1.3), (2.3, 1.9, 1.3), '#junta')]


def brazo_a():
    return [pieza((-1.1, -0.6, -1.1), (1.1, 12.4, 1.1), '#cromo_v'), pieza((-1.5, 2, -0.7), (1.5, 10, 0.7), '#chapa'), pieza((-1.6, 3, -0.3), (1.6, 9, 0.3), '#rosa', brillo='todo'),
            pieza((-0.6, 1, 1.1), (0.6, 11.4, 1.9), '#goma'), pieza((-2, 11.4, -1.6), (2, 14.6, 1.6), '#junta'), pieza((-1.4, 11.2, -1.8), (1.4, 14.8, 1.8), '#chapa')]


def brazo_b():
    return [pieza((-0.8, 0.6, -0.8), (0.8, 12.4, 0.8), '#cromo_v'), pieza((-1.2, 3, -1.1), (1.2, 6.4, 1.1), '#chapa'), pieza((-0.4, 1, -1.5), (0.4, 11, -0.8), '#goma'), pieza((-1.25, 4, -0.4), (1.25, 5.4, 0.4), '#cian', brillo='todo'),
            pieza((-1.4, 11.8, -1.2), (1.4, 14.2, 1.2), '#junta')]


def pinza():
    els = [pieza((-1.5, 0, -1.5), (1.5, 1.5, 1.5), '#chapa'), pieza((-1, 1.5, -1), (1, 2, 1), '#cian', brillo='todo')]
    for s in (-1, 1):
        x0, x1 = sorted((s * 1.1, s * 1.8))
        els += [pieza((x0, 1, -0.6), (x1, 4, 0.6), '#cromo_v', rot=giro('z', -22.5 * s, (s * 1.4, 1, 0))), pieza((s * 1.75 - 0.35, 3.4, -0.5), (s * 1.75 + 0.35, 6, 0.5), '#cromo_v', rot=giro('z', 22.5 * s, (s * 2.4, 3.6, 0)))]
        z0, z1 = sorted((s * 1.1, s * 1.8))
        els += [pieza((-0.6, 1, z0), (0.6, 4, z1), '#cromo_v', rot=giro('x', 22.5 * s, (0, 1, s * 1.4))), pieza((-0.5, 3.4, s * 1.75 - 0.35), (0.5, 6, s * 1.75 + 0.35), '#cromo_v', rot=giro('x', -22.5 * s, (0, 3.6, s * 2.4)))]
    return els


def laser():
    return [pieza((-1.1, 0, -1.1), (1.1, 1.8, 1.1), '#chapa'), pieza((-1.4, 0.5, -0.5), (1.4, 1.1, 0.5), '#rosa', brillo='todo'), pieza((-0.7, 1.8, -0.7), (0.7, 2.8, 0.7), '#cromo_v'), pieza((-0.35, 2.8, -0.35), (0.35, 3.4, 0.35), '#rosa', brillo='todo')]


def lampara(luces):
    """Seis focos alrededor de otro, colgando de la barra."""
    els = [] if luces else [pieza((-0.8, -0.2, -0.8), (0.8, 1.2, 0.8), '#cromo_v'), pieza((-5.6, -0.9, -1.2), (5.6, -0.1, 1.2), '#cromo'), pieza((-1.2, -0.92, -4.8), (1.2, -0.12, 4.8), '#cromo')]
    for x, z in ((0, 0), (-4.4, -2.4), (4.4, -2.4), (-4.4, 2.4), (4.4, 2.4), (0, -4.8), (0, 4.8)):
        if luces:
            els.append(pieza((x - 1.25, -2.05, z - 1.25), (x + 1.25, -1.9, z + 1.25), '#cian', brillo='todo'))
        else:
            els += [pieza((x - 1.6, -1.9, z - 1.6), (x + 1.6, -0.9, z + 1.6), '#chapa')]
    return els


def mover(els, d):
    r = json.loads(json.dumps(els))
    for e in r:
        for k in ('from', 'to'):
            e[k] = [round(e[k][i] + d[i], 3) for i in range(3)]
        if 'rotation' in e:
            e['rotation']['origin'] = [round(e['rotation']['origin'][i] + d[i], 3) for i in range(3)]
    return r


def volcar(els, alto):
    """Un tramo o una herramienta cabeza abajo, desde esa altura."""
    r = json.loads(json.dumps(els))
    for e in r:
        a, b = e['from'][1], e['to'][1]
        e['from'][1], e['to'][1] = round(alto - b, 3), round(alto - a, 3)
        if 'up' in e['faces'] or 'down' in e['faces']:
            f = e['faces']
            u, d = f.pop('up', None), f.pop('down', None)
            if d:
                f['up'] = d
            if u:
                f['down'] = u
        if 'rotation' in e:
            o = e['rotation']['origin']
            o[1] = round(alto - o[1], 3)
            e['rotation']['angle'] = -e['rotation']['angle']
    return r


def build_sillon():
    save(chapa(), 'chapa_negra'); save(cromado(), 'cromado'); save(cromado(True), 'cromado_v'); save(cuero(), 'cuero'); save(neon(CIAN, 71), 'neon_cian'); save(neon(ROSA, 72), 'neon_rosa')
    save(junta(), 'junta'); save(goma(), 'goma'); save(bloque(), 'bloque_cromo')
    modelo('sillon_operaciones', T, sillon())
    modelo('sillon_cabecera', {'particle': 'chapa_negra'}, [])
    for n, els in (('sillon_torreta', torreta()), ('sillon_brazo_a', brazo_a()), ('sillon_brazo_b', brazo_b()), ('sillon_pinza', pinza()), ('sillon_laser', laser()), ('sillon_lampara', lampara(False)), ('sillon_lampara_luz', lampara(True))):
        modelo(n, T, els)
    # el objeto: con los brazos colgando y la lámpara puesta
    extra = mover(lampara(False) + lampara(True), (8, 30.6, -5))
    for x, punta in ((-1.5, pinza()), (17.5, laser())):
        extra += mover(torreta(), (x, 20.4, -13.6)) + mover(volcar(brazo_b(), 13), (x, 9.6, -11.4)) + mover(volcar(punta, 0), (x, 9.6, -11.4)) + [pieza((x - 0.8, 21, -13.8), (x + 0.8, 23, -10.6), '#cromo')]
    modelo('sillon_item', T, sillon() + extra, display={
        'gui': {'rotation': [30, 45, 0], 'translation': [0.6, -1.6, 0], 'scale': [0.37, 0.37, 0.37]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.2, 0.2, 0.2]},
        'fixed': {'rotation': [0, 90, 0], 'translation': [0, -1, 0], 'scale': [0.34, 0.34, 0.34]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.24, 0.24, 0.24]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.26, 0.26, 0.26]}})
    objeto('sillon_operaciones', 'sillon_item')
    blockstate('sillon_operaciones', {'variants': {f'facing={d},parte={q}': {'model': B('sillon_operaciones' if q == 'pies' else 'sillon_cabecera'), 'y': y}
                                                   for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for q in ('pies', 'cabecera')}})
    json.dump({'parent': 'minecraft:block/cube_all', 'textures': {'all': B('bloque_cromo')}}, open(f'{px.OUT}/models/block/bloque_cromo.json', 'w'))
    blockstate('bloque_cromo', {'variants': {'': {'model': B('bloque_cromo')}}}); objeto('bloque_cromo', 'bloque_cromo')


# ====================================================================== las luces
def guardar(a, ruta):
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(px.OUT, 'textures', ruta + '.png'))


def rejilla(w, h):
    v, u = np.mgrid[0:h, 0:w].astype(float)
    return u, v


def hexagonos(u, v, lado):
    """La distancia al borde de su hexágono (0 en la raya) y un número al azar de cada uno."""
    q, r = (np.sqrt(3) / 3 * u - v / 3) / lado, (2 / 3 * v) / lado
    x, z = q, r
    y = -x - z
    rx, ry, rz = np.round(x), np.round(y), np.round(z)
    dx, dy, dz = abs(rx - x), abs(ry - y), abs(rz - z)
    a = (dx > dy) & (dx > dz)
    b = ~a & (dy > dz)
    rx = np.where(a, -ry - rz, rx)
    rz = np.where(~a & ~b, -rx - ry, rz)
    cx, cy = lado * (np.sqrt(3) * rx + np.sqrt(3) / 2 * rz), lado * 1.5 * rz
    px_, py_ = u - cx, v - cy
    d = np.maximum(np.abs(px_), np.maximum(np.abs(px_ * 0.5 + py_ * np.sqrt(3) / 2), np.abs(px_ * 0.5 - py_ * np.sqrt(3) / 2)))
    borde = lado * np.sqrt(3) / 2 - d
    azar = np.abs(np.sin(rx * 127.1 + rz * 311.7) * 43758.5453) % 1
    return borde, azar


def luces():
    u, v = rejilla(64, 64)
    d = np.hypot(u - 31.5, v - 31.5) / 32
    k = np.clip(1 - d, 0, 1) ** 2.2 * 255
    guardar(np.dstack([k, k, k, np.full_like(k, 255)]), 'luz/brillo')
    # la onda del suelo: un aro fino con otro más flojo dentro y marcas
    u, v = rejilla(128, 128)
    x, y = (u - 63.5) / 63.5, (v - 63.5) / 63.5
    d, a = np.hypot(x, y), np.arctan2(y, x)
    k = np.exp(-((d - 0.92) / 0.03) ** 2) + 0.45 * np.exp(-((d - 0.8) / 0.02) ** 2) * (np.sin(a * 24) > 0) + 0.25 * np.clip(d - 0.3, 0, 1) * (d < 0.92)
    k = np.clip(k, 0, 1) * 255
    guardar(np.dstack([k, k, k, np.full_like(k, 255)]), 'luz/onda')
    monitor()


def linea(a, x0, y0, x1, y1, k, g=1.0):
    n = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
    for i in range(n + 1):
        x, y = x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n
        for yy in range(int(y - g), int(y + g) + 2):
            for xx in range(int(x - g), int(x + g) + 2):
                if 0 <= yy < a.shape[0] and 0 <= xx < a.shape[1]:
                    a[yy, xx] = max(a[yy, xx], k * max(0, 1 - math.hypot(xx - x, yy - y) / (g + 0.5)))


def monitor():
    """128x128: arriba (80 de alto) el marco con el cuerpo; debajo dos tiras de 20: el pulso y la línea plana (se repiten a lo ancho)."""
    a = np.zeros((128, 128))
    a[1:79, 1:127] = 26
    a[1:79:2, 1:127] += 8
    for y in range(0, 80, 10):
        a[y, 44:126] = 42
    for x in range(44, 128, 8):
        a[2:78, x] = np.maximum(a[2:78, x], 38)
    for x0, y0, x1, y1 in ((1, 1, 126, 1), (1, 78, 126, 78), (1, 1, 1, 78), (126, 1, 126, 78), (42, 4, 42, 75)):
        linea(a, x0, y0, x1, y1, 210, 0.8)
    for x, y, sx, sy in ((1, 1, 1, 1), (126, 1, -1, 1), (1, 78, 1, -1), (126, 78, -1, -1)):
        linea(a, x, y, x + 9 * sx, y, 255, 1.6); linea(a, x, y, x, y + 9 * sy, 255, 1.6)
    # la silueta, con los puntos de los implantes
    for x0, y0, x1, y1 in ((17, 8, 26, 17), (15, 19, 28, 42), (9, 20, 13, 42), (30, 20, 34, 42), (15, 44, 20, 71), (23, 44, 28, 71)):
        a[y0:y1 + 1, x0:x1 + 1] = 90
        for e in ((x0, y0, x1, y0), (x0, y1, x1, y1), (x0, y0, x0, y1), (x1, y0, x1, y1)):
            linea(a, *e, 220, 0.6)
    for x, y in ((19, 12), (24, 12), (21, 25), (21, 35), (17, 62), (26, 62)):
        a[y - 1:y + 2, x - 1:x + 2] = 255
    # letras de mentira
    for i, w in enumerate((26, 18, 34)):
        for x in range(48, 48 + w, 4):
            if h2(x, i, 9) > 0.2:
                a[8 + i * 5:10 + i * 5, x:x + 3] = 190
    for i, k in enumerate((0.9, 0.55, 0.75, 0.35)):
        a[66:70, 48 + i * 19:48 + i * 19 + 15] = 70
        a[66:70, 48 + i * 19:48 + i * 19 + int(15 * k)] = 230
    y0 = 94
    ant = y0
    for x in range(129):
        u = x % 64 / 64
        y = y0 - (9 * math.exp(-((u - 0.5) / 0.025) ** 2) - 5 * math.exp(-((u - 0.56) / 0.025) ** 2) + 2.2 * math.exp(-((u - 0.36) / 0.05) ** 2) + 2.6 * math.exp(-((u - 0.74) / 0.06) ** 2))
        linea(a, x - 1, ant, x, y, 255, 0.9)
        ant = y
    linea(a, 0, 116, 128, 116, 255, 0.9)
    guardar(np.dstack([a, a, a, np.full_like(a, 255)]), 'luz/monitor')


def camuflaje():
    """La trama del camuflaje: hexágonos con las rayas brillantes. Se suma a lo de detrás, así que lo negro no se ve. Tiene que repetirse sin cortes."""
    for nombre, fuerza in (('camuflaje', 1), ('camuflaje_tenue', 0.3)):
        lado = 64 / 12 / (np.sqrt(3) / 2) / 1.0
        u, v = rejilla(128, 128)
        # se estira un poco para que quepan justos a lo alto
        filas = round(128 / (lado * 1.5) / 2) * 2
        b, az = hexagonos(u, v * (filas * lado * 1.5) / 128, lado)
        k = np.clip(1 - b / 1.1, 0, 1) * 0.75 + (az > 0.86) * 0.3 + 0.06
        a = np.dstack([k * 60, k * 210, k * 255, np.full_like(k, 255)])
        a[..., :3] *= fuerza
        guardar(a, 'entity/' + nombre)


def vistas():
    """Lo que se pinta encima de la pantalla: el borde del camuflaje y el del ojo táctico."""
    u, v = rejilla(256, 144)
    d = np.maximum(np.abs(u - 127.5) / 128, np.abs(v - 71.5) / 72)
    r = np.hypot((u - 127.5) / 128, (v - 71.5) / 72)
    b, az = hexagonos(u, v, 7)
    borde = np.clip((r - 0.72) / 0.6, 0, 1)
    k = np.clip(1 - b / 1.0, 0, 1) * 0.8 + (az > 0.7) * 0.35 + 0.12
    guardar(np.dstack([np.full_like(k, 150), np.full_like(k, 235), np.full_like(k, 255), k * borde * 255]), 'gui/camuflaje_vista')
    # el ojo: oscuro por fuera de un círculo, con el aro y rayas de pantalla
    r = np.hypot((u - 127.5), (v - 71.5)) / 72
    osc = np.clip((r - 0.86) / 0.5, 0, 1) * 215
    aro = np.exp(-((r - 0.88) / 0.012) ** 2) * 200 + np.exp(-((r - 0.95) / 0.02) ** 2) * 90 * (np.sin(np.arctan2(v - 71.5, u - 127.5) * 36) > 0)
    al = np.maximum(np.maximum(osc, aro), (v % 3 == 0) * 14)
    t = np.clip(aro / 200, 0, 1)
    guardar(np.dstack([4 + 52 * t, 10 + 222 * t, 16 + 239 * t, al]), 'gui/ojo_vista')
    # la cámara lenta: rayas que huyen del centro, cian por un lado y rosa por el otro
    x, y = (u - 127.5) / 128, (v - 71.5) / 72
    r, ang = np.hypot(x, y), np.arctan2(y, x)
    rng = np.random.default_rng(77)
    n = 220
    fila = ((ang + np.pi) / (2 * np.pi) * n).astype(int) % n
    raya = (rng.uniform(0, 1, n) > 0.62)[fila] * np.clip((r - (0.62 + 0.4 * rng.uniform(0, 1, n))[fila]) / 0.25, 0, 1) * (0.4 + 0.6 * rng.uniform(0, 1, n))[fila]
    borde = np.clip((r - 0.6) / 0.75, 0, 1) ** 1.6
    k = np.clip(0.5 + 0.5 * np.sin(ang * 1.0 + 0.6), 0, 1)[..., None]
    col = np.array((40, 255, 214)) * k + np.array((255, 52, 180)) * (1 - k)
    al = np.clip(borde * 150 + raya * 150, 0, 235)
    guardar(np.dstack([col + 60 * raya[..., None], al]), 'gui/lento_vista')
    # la furia: el borde rojo con venas que entran
    al, luz = np.clip((r - 0.55) / 0.7, 0, 1) ** 1.3 * 210, np.zeros_like(r)
    for i in range(34):
        a = rng.uniform(0, 2 * np.pi)
        px_, py_ = 127.5 + 175 * np.cos(a), 71.5 + 104 * np.sin(a)
        px_, py_ = np.clip(px_, -1, 256), np.clip(py_, -1, 144)
        g = 2.0
        d_ = a + np.pi
        for _ in range(int(rng.integers(16, 40))):
            d_ += rng.normal(0, 0.32)
            px_ += np.cos(d_) * 1.6; py_ += np.sin(d_) * 1.2
            g *= 0.955
            luz = np.maximum(luz, np.clip(1.3 - np.hypot(u - px_, v - py_) / g, 0, 1))
    al = np.maximum(al, luz * 205)
    guardar(np.dstack([150 + 105 * luz, 6 + 34 * luz, 12 + 30 * luz, al]), 'gui/furia_vista')


def estela():
    """La piel de los fantasmas de la cámara lenta: blanca, con rayas de pantalla."""
    u, v = rejilla(64, 64)
    guardar(np.dstack([np.full_like(u, 255)] * 3 + [np.where(v % 2 == 0, 255, 120)]), 'entity/estela')


def micromisil():
    """Apunta al sur y su centro es el del bloque."""
    o = (8, 8, 8)
    els = [pieza((6.6, 6.6, 3), (9.4, 9.4, 11), '#cromo'), pieza((6.9, 6.9, 11), (9.1, 9.1, 12.4), '#rosa', brillo='todo'), pieza((7.3, 7.3, 12.4), (8.7, 8.7, 13.6), '#chapa'), pieza((6.4, 6.4, 9), (9.6, 9.6, 9.6), '#chapa'),
           pieza((6.4, 6.4, 4.4), (9.6, 9.6, 5), '#chapa'), pieza((7.1, 7.1, 2.2), (8.9, 8.9, 3), '#chapa')]
    for a in (45, -45):
        els += [pieza((4.4, 7.75, 2.4), (11.6, 8.25, 5), '#chapa', rot=giro('z', a, o))]
    modelo('micromisil', T, els)


# ====================================================================== la pantalla del cuerpo
def pantalla():
    W, H = 300, 214
    a = np.zeros((256, 512, 4), float)
    u, v = rejilla(W, H)
    # el cuerpo del panel: casi negro, con un degradado y la esquina de abajo a la derecha cortada
    base = np.dstack([10 + 8 * (1 - v / H), 14 + 10 * (1 - v / H), 22 + 14 * (1 - v / H), np.full((H, W), 244.0)])
    base[..., :3] += ((u + v) % 4 == 0)[..., None] * 2.2
    a[:H, :W] = base
    CI, RO, LI = (56, 232, 255), (255, 60, 190), (42, 56, 72)

    def r(x0, y0, x1, y1, c, al=255):
        a[y0:y1 + 1, x0:x1 + 1, :3] = c
        a[y0:y1 + 1, x0:x1 + 1, 3] = al

    # el marco: acero fino, y neón en las esquinas
    r(0, 0, W - 1, 0, (74, 92, 112)); r(0, H - 1, W - 1, H - 1, (30, 40, 52)); r(0, 0, 0, H - 1, (74, 92, 112)); r(W - 1, 0, W - 1, H - 1, (30, 40, 52))
    r(1, 1, W - 2, 1, (24, 32, 44)); r(1, 1, 1, H - 2, (24, 32, 44))
    r(0, 0, 60, 1, CI); r(0, 0, 1, 26, CI); r(W - 61, H - 2, W - 1, H - 1, RO); r(W - 2, H - 27, W - 1, H - 1, RO)
    # la cabecera
    r(6, 18, W - 7, 18, LI); r(6, 18, 46, 18, CI); r(W - 40, 18, W - 7, 18, RO)
    # el hueco del cuerpo, con la cuadrícula de escáner y las marcas
    r(33, 22, 134, 172, (6, 10, 16))
    for x in range(33, 135, 10):
        r(x, 22, x, 172, (12, 24, 34))
    for y in range(22, 173, 10):
        r(33, y, 134, y, (12, 24, 34))
    for y in range(22, 173, 5):
        r(33, y, 35 if y % 10 == 2 else 34, y, (40, 110, 130)); r(133 if y % 10 == 2 else 134, y, 134, y, (40, 110, 130))
    # la peana redonda donde se apoya
    for y in range(158, 173):
        for x in range(40, 128):
            d = math.hypot((x - 84) / 40, (y - 166) / 5.5)
            if d < 1:
                k = 0.25 + 0.75 * (0.78 < d) if d < 0.9 else 0.4
                a[y, x, :3] = np.array(CI) * k * 0.55 + 6
    for x0, y0, x1, y1 in ((33, 22, 134, 22), (33, 172, 134, 172), (33, 22, 33, 172), (134, 22, 134, 172)):
        r(x0, y0, x1, y1, LI)
    # la separación con la ficha, y la de las baterías
    r(165, 22, 165, 206, LI); r(165, 22, 165, 52, RO); r(166, 22, 168, 22, RO)
    guardar(a, 'gui/cuerpo')


def build():
    build_sillon(); luces(); camuflaje(); vistas(); estela(); micromisil(); pantalla()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        import render
        im = Image.new('RGB', (1500, 750), (40, 44, 52))
        for i, (yaw, pitch) in enumerate(((45, 24), (225, 24), (120, 40))):
            q = render.render([('voltaje_cromo:block/sillon_item', 0, 0)], size=500, yaw=yaw, pitch=pitch, scale=10, centro=(8, 14, 0))
            im.paste(Image.fromarray(np.asarray(q)[..., :3]) if not isinstance(q, Image.Image) else q.convert('RGB'), (i * 500, 0))
        for i, n in enumerate(('sillon_torreta', 'sillon_brazo_a', 'sillon_brazo_b', 'sillon_pinza', 'sillon_laser', 'sillon_lampara')):
            q = render.render([('voltaje_cromo:block/' + n, 0, 0)], size=250, yaw=35, pitch=20, scale=13, centro=(0, 4, 0))
            im.paste(Image.fromarray(np.asarray(q)[..., :3]) if not isinstance(q, Image.Image) else q.convert('RGB'), (i * 250, 500))
        im.save(sys.argv[2])
    print('hecho')

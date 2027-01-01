"""Las texturas y los modelos de Voltaje: Héroe: acero oscuro de garaje, rojo y oro, y luz celeste de reactor.   python3 arte_heroe.py [ver X.png]
Los trajes están en trajes_heroe.py y las caras del ladrón y del Doctor en pieles_heroe.py, que se ejecuta desde aquí.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
import arte_planeta as ap

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'heroe', 'src', 'main', 'resources', 'assets', 'voltaje_heroe'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from arte_planeta import ACERO, BLANCO, CELESTE, ENT, GIRO, NARANJA, ROJO, aro_y, aro_z, bv, estado, marco, modelo, objeto, oct_x, oct_y, sv, tira
from geo import fc
from px import R, Tex, h2, ramp, save

N = ap.N = 'voltaje_heroe:block/'
B = ap.B
ORO = ramp('#3e2505', '#68420a', '#986413', '#c48a20', '#e6b038', '#f9d364', '#ffeea4')
GRAF = ramp('#0b0d10', '#14171b', '#1e2228', '#292f36', '#363e47', '#46505b', '#5a6672', '#74828f')
ROCA = ramp('#120e0e', '#1e1817', '#2c2422', '#3c3230', '#4e423e', '#62544e', '#78685f', '#918074')
LAVA = ramp('#4a0c02', '#8e1c04', '#d23c08', '#ff7414', '#ffae30', '#ffe070', '#fff8c8')
MARMOL = ramp('#7a7468', '#948e80', '#aca698', '#c2bcae', '#d4cfc2', '#e4e0d4', '#f2efe6', '#fbfaf5')
BRONCE = ramp('#2a1a0c', '#452c14', '#63411e', '#82582a', '#a0713a', '#bd8e50', '#d8ae70', '#eece98')
AZUL = ramp('#081230', '#10204e', '#1a3474', '#264c9e', '#3c6ac6', '#6290e4', '#9cbcf8')
GRISES = ramp('#606060', '#7e7e7e', '#989898', '#b0b0b0', '#c6c6c6', '#dadada', '#ececec', '#ffffff')
MORADO = ramp('#1c0630', '#380c5c', '#5c168e', '#8a2cc4', '#b856ec', '#dc92ff', '#f4d4ff')
T = ap.T
T.clear()


def pon(n, t):
    T[n] = 'he_' + n; save(t, 'he_' + n)


def mueve_(fs, n, tiempo, inter=False):
    T[n] = 'he_' + n; tira(fs, 'he_' + n, tiempo, inter)


UNO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, 0, 0], 'scale': [0.6] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.25] * 3}, 'fixed': {'scale': [0.5] * 3},
       'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4] * 3},
       'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4] * 3}}


def pose(giro=(28, 40, 0), sube=0, talla=0.6, **otras):
    d = {k: dict(v) for k, v in UNO.items()}; d['gui'] = {'rotation': list(giro), 'translation': [0, sube, 0], 'scale': [talla] * 3}; d.update(otras); return d


def como_objeto(nombre, E, display=None, rt='minecraft:cutout'):
    modelo(nombre + '_objeto', E, rt=rt, display=display or UNO); objeto(nombre, {'parent': N + nombre + '_objeto'})


def activa(nombre, cuerpo, rt='minecraft:cutout'):
    for c, n in ((False, ''), (True, '_activa')):
        modelo(nombre + n, cuerpo(c), rt=rt)
    estado(nombre, {'variants': {f'activa={str(a).lower()},facing={f}': B(nombre + ('_activa' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})


def mueve(dx, dy, dz, p=sv):
    def f(f_, t, tex, rot=None, **k):
        return p((f_[0] + dx, f_[1] + dy, f_[2] + dz), (t[0] + dx, t[1] + dy, t[2] + dz), tex, rot=(rot[0], rot[1], (rot[2][0] + dx, rot[2][1] + dy, rot[2][2] + dz)) if rot else None, **k)
    return f


def tenir(E):
    for e in E:
        for k in e['faces'].values():
            k['tintindex'] = 0
    return E


def brilla_(tex):
    return fc(tex, **ENT, glow=True)


# ====================================================================== las texturas
def metal(r, base, seed, ruido=1.0, canto=True, grano=4):
    """Chapa cepillada con un reflejo en diagonal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = base + (h2(x // grano, y, seed) - 0.5) * ruido + 0.7 * max(0, 1 - abs((x + y * 0.7) % 18 - 8) / 4) - 0.2
            t.px(x, y, R(r, max(0, min(len(r) - 1, k))))
    if canto:
        h = len(r) - 1
        t.hline(0, 15, 0, R(r, min(h, base + 1.8))); t.vline(0, 0, 15, R(r, min(h, base + 1))); t.hline(0, 15, 15, R(r, max(0, base - 1.8))); t.vline(15, 0, 15, R(r, max(0, base - 1)))
    return t


def panel(r, base, seed, hundido=1.0, pernos=True):
    t = metal(r, base, seed); h = len(r) - 1
    for y in range(3, 13):
        for x in range(3, 13):
            t.px(x, y, R(r, max(0, base - hundido + (h2(x // 3, y, seed + 1) - 0.5) * 0.7)))
    t.border(2, 2, 13, 13, R(r, max(0, base - 2.4)), R(r, min(h, base + 2)))
    if pernos:
        for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
            t.px(x, y, R(r, min(h, base + 2.6)))
    return t


def suelo_garaje():
    """La tarima: losas de grafito con estrías antideslizantes en rombo."""
    t = metal(GRAF, 3.2, 31, 0.6)
    for y in range(2, 14):
        for x in range(2, 14):
            if (x + y) % 4 == 0 and (x // 2 + y // 2) % 2 == 0:
                t.px(x, y, R(GRAF, 5.4)); t.px(x + 1 if x < 13 else x, y, R(GRAF, 2))
    return t


def luz(r, fr, n=8, seed=3):
    """Un tubo de luz con una onda que corre."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 4.3 + 1.1 * math.sin((x / 16 - fr / n) * 2 * math.pi) + 0.5 * (1 - abs(y - 7.5) / 8)
            t.px(x, y, R(r, max(0, min(len(r) - 1, k))))
    return t


def apagada(r):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, 0.8 + 0.5 * (1 - abs(y - 7.5) / 8) + 0.3 * h2(x // 4, 0, 9)))
    return t


def peligro():
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = (x + y) % 8 < 4
            c = R(ORO, 4 + (h2(x, y, 5) - 0.5) * 0.8) if a else R(GRAF, 1.4 + (h2(x, y, 6) - 0.5) * 0.8)
            t.px(x, y, c if h2(x // 2, y // 2, 7) > 0.05 else R(GRAF, 4))
    return t


def rejilla():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAF, (5, 3.6, 0.3, 0.6)[y % 4] + (h2(x // 3, y, 8) - 0.5) * 0.5))
    for x in (0, 15):
        t.vline(x, 0, 15, R(GRAF, 4.4))
    return t


def reactor(fr, n=8, vivo=True, r=CELESTE):
    """El círculo del reactor en la tarima: aros, tres cuñas que giran y el centro blanco."""
    w = 32; t = Tex(w, w); a0 = fr / n * 2 * math.pi / 3
    for y in range(w):
        for x in range(w):
            dx, dy = x - 15.5, y - 15.5; d = math.hypot(dx, dy); a = (math.atan2(dy, dx) + a0) % (2 * math.pi / 3)
            if d > 15.6:
                continue
            c = R(GRAF, 3 + (h2(x // 3, y, 41) - 0.5) * 0.8)
            if d > 14.4:
                c = R(ACERO, 6.5)
            elif d > 12.6:
                c = R(r, 4.6 if vivo else 0.9)
            elif d > 11.6:
                c = R(GRAF, 1)
            elif 5.4 < d < 10.6 and a < 1.5:
                c = R(r, (3.4 + (d - 5.4) * 0.28) if vivo else 0.8)
            elif 5.4 < d < 10.6:
                c = R(GRAF, 2)
            elif d < 4.6:
                c = R(r, 6.9 - d * 0.5 if vivo else 1.2)
            elif d < 5.4:
                c = R(ACERO, 7)
            t.px(x, y, c)
    return t


def pantalla(fr, n=8, vivo=True):
    """La consola: el fondo azul noche con cuadrícula; lo de encima lo escribe el juego."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            c = (8, 20, 34, 255) if vivo else (12, 14, 17, 255)
            if vivo and (x % 4 == 0 or y % 4 == 0):
                c = (14, 38, 58, 255)
            if vivo and y % 16 == (fr * 2) % 16:
                c = (26, 74, 104, 255)
            if not vivo and 6 < x + y < 12:
                c = (20, 23, 27, 255)
            t.px(x, y, c)
    return t


def botones(fr, vivo=True):
    t = metal(GRAF, 3, 51, 0.4); cs = (ROJO, CELESTE, ORO, CELESTE, ROJO, ORO)
    for i in range(12):
        x, y = 1 + (i % 4) * 4 - (i % 4 == 3) * 0, 2 + (i // 4) * 5
        r = cs[(i * 5 + 1) % 6]; e = vivo and h2(i, fr, 52) < 0.75
        t.rect(x, y, x + 2, y + 1, R(r, 4.4 if e else 1.3)); t.hline(x, x + 2, y + 2, R(GRAF, 0.6))
        if e:
            t.px(x, y, R(r, 5.6))
    return t


def vidrio():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 22; t.px(x, y, (190, 232, 250, 92 if d in (6, 7, 8) else 74 if d == 11 else 34))
    return t


def roca():
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            k = 2.6 + 2.2 * (h2(x // 5, y // 5, 61) - 0.5) + 1.3 * (h2(x // 2, y // 2, 62) - 0.5) + 0.9 * (h2(x, y, 63) - 0.5)
            t.px(x, y, R(ROCA, max(0, min(7, k))))
    for i in range(7):      # cráteres
        cx, cy, r = h2(i, 1, 64) * 32, h2(i, 2, 64) * 32, 1.8 + h2(i, 3, 64) * 2
        for y in range(32):
            for x in range(32):
                d = math.hypot((x - cx + 16) % 32 - 16, (y - cy + 16) % 32 - 16) / r
                if d < 0.8:
                    t.px(x, y, R(ROCA, 0.8 + (h2(x, y, 65)) * 0.8))
                elif d < 1.25:
                    t.px(x, y, R(ROCA, 5.2 if (x - cx + 16) % 32 - 16 + (y - cy + 16) % 32 - 16 > 0 else 2))
    return t


def grietas(fr, n=8):
    """Ríos de lava sobre transparente: bordes de celdas de Voronoi."""
    t = Tex(32, 32); P = [(h2(i, 1, 71) * 32, h2(i, 2, 71) * 32) for i in range(11)]
    for y in range(32):
        for x in range(32):
            ds = sorted(math.hypot((x - a + 16) % 32 - 16, (y - b + 16) % 32 - 16) for a, b in P); q = ds[1] - ds[0]
            if q < 1.15:
                t.px(x, y, R(LAVA, max(0, min(6, 5.4 - q * 2.6 + 0.8 * math.sin(fr / n * 2 * math.pi + x * 0.4 + y * 0.25)))))
    return t


def fuselaje(cual):
    """El lateral del avión: blanco, con la franja azul y roja; 'vent' lleva ventanillas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 7.4 + (h2(x // 5, y, 81) - 0.5) * 0.5 - (y > 12) * 1.2
            t.px(x, y, R(BLANCO, k))
    t.vline(0, 0, 15, R(BLANCO, 5.8))
    if cual != 'liso':
        for y, r, k in ((9, AZUL, 4), (10, AZUL, 3.4), (11, ROJO, 4)):
            t.hline(0, 15, y, R(r, k))
    if cual == 'vent':
        for x in (2, 7, 12):
            t.rect(x, 3, x + 2, 6, R(ACERO, 2)); t.rect(x, 3, x + 1, 5, R(CELESTE, 3)); t.px(x, 3, R(CELESTE, 5))
            t.hline(x, x + 2, 7, R(BLANCO, 5.4))
    return t


def cabina():
    t = fuselaje('liso'); t.rect(0, 3, 15, 10, R(GRAF, 1))
    for y in range(4, 10):
        for x in range(16):
            if x % 5:
                t.px(x, y, R(CELESTE, 1.4 + (y < 6) * 1.4 + (x + y) % 7 * 0.15))
    return t


def turbina(fr=0):
    t = Tex(); 
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5; d = math.hypot(dx, dy); a = math.atan2(dy, dx) + d * 0.09
            if d < 8:
                t.px(x, y, R(ACERO, 2 + 4.4 * abs(math.sin(a * 6)) * (d > 2.6)) if d < 7.4 else R(ACERO, 7.5))
            if d < 2.4:
                t.px(x, y, R(BLANCO, 7) if (a * 2) % 3 < 1.2 else R(GRAF, 2))
    return t


def marmol():
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = abs(math.sin(x * 0.42 + y * 0.31 + 2.2 * h2(x // 5, y // 5, 91)))
            t.px(x, y, R(MARMOL, 5.2 - (v < 0.16) * 2 + (h2(x, y, 92) - 0.5) * 0.8))
    t.hline(0, 15, 0, R(MARMOL, 7)); t.vline(0, 0, 15, R(MARMOL, 6.4)); t.hline(0, 15, 15, R(MARMOL, 2.4)); t.vline(15, 0, 15, R(MARMOL, 3))
    return t


def placa_bronce():
    """La chapa de la estatua: una máscara grabada entre dos laureles."""
    t = metal(BRONCE, 4, 95, 0.8); t.border(1, 1, 14, 14, R(BRONCE, 1.5), R(BRONCE, 7))
    F = ('..oooooo..', '.oooooooo.', '.oooooooo.', '.o##oo##o.', '.oooooooo.', '.oooooooo.', '..o####o..', '..oooooo..', '...oooo...')
    for y, l in enumerate(F):
        for x, c in enumerate(l):
            if c != '.':
                t.px(x + 3, y + 3, R(BRONCE, 6.6 - y * 0.25) if c == 'o' else R(BRONCE, 0.6))
    return t


def emblema():
    """Un rayo dentro de un escudo, para el frente de las máquinas."""
    t = panel(ROJO, 3, 97, 0.6, False)
    F = ('.....oo', '....oo.', '...oo..', '..ooooo', '....oo.', '...oo..', '..oo...', '..o....')
    for y, l in enumerate(F):
        for x, c in enumerate(l):
            if c == 'o':
                t.px(x + 4, y + 4, R(ORO, 5.4 - y * 0.2))
    return t


def texturas():
    pon('particle', metal(GRAF, 4, 1)); pon('graf', metal(GRAF, 3.4, 2)); pon('osc', metal(GRAF, 1.6, 3, 0.5)); pon('acero', metal(ACERO, 6.2, 4)); pon('claro', metal(ACERO, 7.8, 5))
    pon('panel', panel(GRAF, 4, 6)); pon('rojo', metal(ROJO, 3.2, 7, 0.6)); pon('rojop', panel(ROJO, 3.2, 8, 0.8)); pon('oro', metal(ORO, 4, 9, 0.8)); pon('tarima', suelo_garaje())
    pon('peligro', peligro()); pon('rejilla', rejilla()); pon('vidrio', vidrio()); pon('emblema', emblema()); pon('marmol', marmol()); pon('bronce', metal(BRONCE, 4, 10, 1)); pon('placa', placa_bronce())
    pon('blanco', metal(GRISES, 5.4, 11, 0.5)); pon('blancop', panel(GRISES, 5.2, 12, 0.9)); pon('negro', metal(GRAF, 0.9, 13, 0.4, False)); pon('cromo', metal(BLANCO, 6.6, 14, 1.4))
    mueve_([luz(CELESTE, f) for f in range(8)], 'luz', 3, True); pon('luz_no', apagada(CELESTE)); mueve_([luz(LAVA, f) for f in range(8)], 'ambar', 3, True); mueve_([luz(MORADO, f) for f in range(8)], 'morada', 2, True)
    mueve_([reactor(f) for f in range(8)], 'reactor', 3); pon('reactor_no', reactor(0, vivo=False)); pon('pantalla_no', pantalla(0, vivo=False)); mueve_([pantalla(f) for f in range(8)], 'pantalla', 4)
    mueve_([botones(f) for f in range(6)], 'botones', 14); pon('botones_no', botones(0, False)); pon('roca', roca()); mueve_([grietas(f) for f in range(8)], 'grietas', 4, True)
    for c in ('liso', 'franja', 'vent'):
        pon('avion_' + c, fuselaje(c))
    pon('cabina', cabina()); pon('turbina', turbina()); pon('azul', metal(AZUL, 3.6, 15, 0.6)); pon('foco', metal(GRISES, 6.4, 16, 0.3, False)); pon('tapiz', metal(ramp('#1a0b0d', '#2a1114', '#3c181c', '#501f24', '#68282e'), 2, 17, 1.2, False))


# ====================================================================== la plataforma de montaje
def plataforma(v):
    """Un podio de tres por tres con las esquinas cortadas, el círculo del reactor en medio, tiras de luz y las cuatro bases de los brazos."""
    L = '#luz' if v else '#luz_no'; g = dict(glow=True) if v else {}
    E = [sv((-16, 0, -23.5), (16, 2.6, 23.5), '#graf'), sv((-23.5, 0, -16), (-16, 2.6, 16), '#graf'), sv((16, 0, -16), (23.5, 2.6, 16), '#graf')]
    # el segundo escalón, más metido, con la tarima encima
    E += losa(-13.5, -20.5, 13.5, 20.5) + losa(-20.5, -13.5, -13.5, 13.5) + losa(13.5, -13.5, 20.5, 13.5)
    # tiras de luz bajo el escalón, a los cuatro lados
    for f, t in (((-13, 1.2, 23.5), (13, 2, 23.9)), ((-13, 1.2, -23.9), (13, 2, -23.5)), ((23.5, 1.2, -13), (23.9, 2, 13)), ((-23.9, 1.2, -13), (-23.5, 2, 13))):
        E.append(sv(f, t, L, **g))
    for a in (-1, 1):       # las flechas amarillas del borde, por delante y por detrás
        E += [sv((-15.6, 2.6, a * 22 - 1), (15.6, 2.75, a * 22 + 1), '#peligro'), sv((a * 22 - 1, 2.6, -15.6), (a * 22 + 1, 2.75, 15.6), '#peligro')]
    # el círculo del reactor: un plato hundido con aro cromado
    E += aro_y(sv, 11.4, 4, 4.5, 1.1, '#cromo') + [sv((-8, 4.02, -8), (8, 4.12, 8), '#osc', up=fc('#reactor' if v else '#reactor_no', **ENT, **g))]
    for a in (0, 1, 2, 3):   # cuatro rayos de luz del centro a los brazos
        rot = ('y', 45, (0, 0, 0)); z = [(-0.7, 4.0, 11.2, 0.7, 4.2, 20), (-0.7, 4.0, -20, 0.7, 4.2, -11.2), (11.2, 4.0, -0.7, 20, 4.2, 0.7), (-20, 4.0, -0.7, -11.2, 4.2, 0.7)][a]
        E.append(sv(z[:3], z[3:], L, rot=rot, **g))
    for sx in (-1, 1):
        for sz in (-1, 1):   # las bases de los brazos
            p = mueve(sx * 18.9, 0, sz * 18.9)
            E += oct_y(p, 4.6, 0, 3, '#rojo') + oct_y(p, 3.4, 3, 4.2, '#oro') + oct_y(p, 2.6, 4.2, 4.9, '#osc')
    # el frente lleva el emblema y un escalón para subir
    E += [sv((-6, 0, 23.5), (6, 1.3, 24), '#acero'), sv((-3, 0.2, 23.4), (3, 2.55, 24), '#oro', south=fc('#emblema', **ENT))]
    return E


def losa(x0, z0, x1, z1):
    """El suelo de la tarima en baldosas de 13,5 o menos, para que las estrías no se estiren."""
    E = []; nx, nz = max(1, round((x1 - x0) / 13.6)), max(1, round((z1 - z0) / 13.6)); w, d = (x1 - x0) / nx, (z1 - z0) / nz
    for i in range(nx):
        for j in range(nz):
            a, b = x0 + w * i, z0 + d * j; E.append(sv((a, 2.6, b), (a + w, 4, b + d), '#acero', up=fc('#tarima', uv=[0, 0, min(16, round(w * 1.18, 2)), min(16, round(d * 1.18, 2))])))
    return E


def brazos():
    H = oct_y(bv, 2.3, -2.2, -0.6, '#acero') + oct_x(bv, 1.9, -1.7, 1.7, '#rojo') + oct_x(bv, 1.1, -2, 2, '#oro')
    for e in H:
        pass
    modelo('brazo_hombro', H)
    L = 9.2     # medio tramo
    A = [bv((-1.3, -1.1, -L), (1.3, 1.1, L), '#graf'), bv((-1.6, -0.5, -L + 2), (1.6, 0.5, L - 2), '#rojo'), bv((-0.7, 1.1, -L + 3), (0.7, 1.5, L - 3), '#acero'), bv((-0.4, 1.5, -L + 4), (0.4, 1.66, L - 4), '#luz', glow=True)]
    A += oct_x(bv, 1.7, -1.5, 1.5, '#acero', c=(0, L)) + oct_x(bv, 0.9, -1.9, 1.9, '#oro', c=(0, L))
    A += [bv((-0.45, -2.1, -L + 3), (0.45, -1.3, 3), '#cromo'), bv((-0.7, -2.4, -L + 2), (0.7, -1.1, -L + 5), '#osc'), bv((-0.7, -2.4, 2.6), (0.7, -1.1, 4.4), '#osc')]      # el pistón
    modelo('brazo_tramo', A)
    C = [bv((-1, -0.9, -L), (1, 0.9, L - 1), '#graf'), bv((-1.25, -0.4, -L + 2.4), (1.25, 0.4, L - 4), '#rojo'), bv((-0.3, 0.9, -L + 4), (0.3, 1.06, L - 5), '#luz', glow=True)]
    C += oct_z(bv, 1.5, L - 2, L - 0.4, '#acero') + oct_z(bv, 1.15, L - 0.4, L, '#oro') + [bv((-1.5, -0.3, -L + 3), (-1.1, 0.3, L - 2), '#osc'), bv((1.1, -0.3, -L + 3), (1.5, 0.3, L - 2), '#osc')]
    modelo('brazo_antebrazo', C)
    P = oct_z(bv, 1.3, 0, 0.9, '#acero') + [bv((-0.5, -0.5, 0.9), (0.5, 0.5, 1.5), '#luz', glow=True)]
    for a in (-1, 1):
        P += [bv((a * 1.5 - 0.35, -0.6, 0.5), (a * 1.5 + 0.35, 0.6, 2.6), '#cromo'), bv((a * 1.15 - 0.35, -0.6, 2.4), (a * 1.15 + 0.35, 0.6, 3.6), '#oro'), bv((-0.6, a * 1.5 - 0.3, 0.5), (0.6, a * 1.5 + 0.3, 2.4), '#cromo')]
    modelo('brazo_pinza', P)


def oct_z(p, r, z0, z1, tex, c=(0, 0), **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []; x, y = c
    for g in (0, 45):
        rot = ('z', g, (x, y, 0)) if g else None
        for f, t in (((x - r, y - w, z0), (x + r, y + w, z1)), ((x - w, y - r, z0), (x + w, y + r, z1))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


# ====================================================================== la vitrina
def vitrina(alta, v):
    """Dos bloques: la base con luz, la espalda iluminada, dos postes y el techo con focos. El cristal de delante va aparte, porque se abre."""
    L = '#luz' if v else '#luz_no'; g = dict(glow=True) if v else {}; E = []
    if not alta:
        E += [sv((-8, 0, -8), (8, 2.2, 8), '#graf', south=fc('#rojop', uv=[0, 13, 16, 16])), sv((-7, 2.2, -7), (7, 3.1, 7), '#acero', up=fc('#tarima'))] + aro_y(sv, 5.6, 3.0, 3.3, 0.7, L, c=(0, 0), **g) + [sv((-3.4, 0.5, 8), (3.4, 1.7, 8.25), '#oro')]
    y0, y1 = (3.1, 16) if not alta else (0, 13.4)
    E += [sv((-7, y0, -8), (7, y1, -7), '#panel', south=fc('#tapiz', uv=[1, 0, 15, 13]), north=fc('#panel', uv=[1, 0, 15, 13]))]
    for a in (-1, 1):
        E += [sv((a * 7.3 - 0.7, y0, -8), (a * 7.3 + 0.7, y1, -6.4), '#acero'), sv((a * 7.3 - 0.7, y0, 6.4), (a * 7.3 + 0.7, y1, 7.2), '#acero'), sv((a * 7.6 - 0.15, y0, -6.4), (a * 7.6 + 0.15, y1, 6.4), '#vidrio', sin=('up', 'down', 'north', 'south'))]
        E += [sv((a * 6.3 - 0.3, y0, -7), (a * 6.3 + 0.3, y1, -6.6), L, **g)]
    if alta:
        E += [sv((-8, 13.4, -8), (8, 16, 7.8), '#graf', south=fc('#rojop', uv=[0, 0, 16, 3])), sv((-7, 13, -7), (7, 13.4, 7), '#osc')]
        for x in (-4, 0, 4):
            E += [sv((x - 1, 12.5, 1.6), (x + 1, 13.1, 3.6), '#cromo', down=fc(L, **ENT, **g))]
        E += [sv((-3, 14, 7.8), (3, 15.5, 8.05), '#oro', south=fc('#emblema', uv=[2, 4, 14, 11]))]
    return E


def puerta():
    """El cristal curvo de delante (dos bloques de alto), con su marco fino y el tirador."""
    E = [sv((-7, 3.1, 7.2), (7, 29.4, 7.5), '#vidrio', sin=('up', 'down', 'east', 'west'))]
    for a in (-1, 1):
        E.append(sv((a * 7 - 0.4, 3.1, 7), (a * 7 + 0.4, 29.4, 7.7), '#cromo'))
    E += [sv((-6.6, 3.1, 7), (6.6, 3.7, 7.7), '#cromo'), sv((-6.6, 28.8, 7), (6.6, 29.4, 7.7), '#cromo'), sv((-6.4, 13, 7.7), (-5.8, 19, 8.3), '#oro')]
    return E


def build_vitrina():
    for v, n in ((False, ''), (True, '_activa')):
        modelo('vitrina_traje' + n, vitrina(False, v), rt='minecraft:translucent'); modelo('vitrina_traje_alta' + n, vitrina(True, v), rt='minecraft:translucent')
    modelo('vitrina_puerta', puerta(), rt='minecraft:translucent')
    estado('vitrina_traje', {'variants': {f'activa={str(a).lower()},facing={f},half={h}': B('vitrina_traje' + ('_alta' if h == 'upper' else '') + ('_activa' if a else ''), y=g)
                                          for a in (False, True) for h in ('lower', 'upper') for f, g in GIRO.items()}})
    E = vitrina(False, True)
    for e in vitrina(True, True):
        e = dict(e); e['from'] = [e['from'][0], e['from'][1] + 16, e['from'][2]]; e['to'] = [e['to'][0], e['to'][1] + 16, e['to'][2]]
        if 'rotation' in e:
            o = e['rotation']['origin']; e['rotation'] = dict(e['rotation'], origin=[o[0], o[1] + 16, o[2]])
        E.append(e)
    como_objeto('vitrina_traje', E + puerta(), pose((24, 32, 0), -3.6, 0.42), rt='minecraft:translucent')


# ====================================================================== la central de emergencias
def central(v):
    """Un pupitre de mando: armario abajo, tablero inclinado con la pantalla, teclas delante y dos torres de equipos."""
    L = '#luz' if v else '#luz_no'; g = dict(glow=True) if v else {}
    E = [sv((-8, 0, -6), (8, 1.4, 7), '#osc'), sv((-7.4, 1.4, -6), (7.4, 9, 5.4), '#graf', south=fc('#rojop', uv=[0, 0, 16, 8]))]
    for a in (-1, 1):
        E += [sv((a * 7.4 - 0.6, 0.6, -6.4), (a * 7.4 + 0.6, 16, -4.8), '#acero'), sv((a * 7.5 - 0.5, 1.4, -5), (a * 7.5 + 0.5, 9.8, 6), '#acero'), sv((a * 4.6 - 2.1, 3, 5.4), (a * 4.6 + 2.1, 7.2, 5.9), '#rejilla')]
    E += [sv((-1.9, 2.6, 5.4), (1.9, 7.6, 5.95), '#oro', south=fc('#emblema', **ENT)), sv((-7, 1.5, 5.4), (7, 2, 5.7), L, **g)]
    # el tablero: 38 grados tumbado hacia atrás no lo permite el juego, así que va en 45 con cuñas; la pantalla del juego se dibuja encima
    E += [sv((-8, 9, -6), (8, 10.2, 6.6), '#acero'), sv((-7.6, 10.2, -6.2), (7.6, 15.6, -2), '#graf'), sv((-8, 15.2, -6.6), (8, 16, -2.6), '#acero')]
    p = 13.76, 2.72     # el centro de la pantalla
    rot = ('x', -45, (0, p[0], p[1]))
    E += [sv((-7.2, p[0] - 4.4, p[1] - 1.5), (7.2, p[0] + 4.2, p[1] - 0.25), '#graf', rot=rot), sv((-6.6, p[0] - 3.5, p[1] - 0.3), (6.6, p[0] + 3.5, p[1] - 0.14), '#osc', rot=rot, south=fc('#pantalla' if v else '#pantalla_no', uv=[0, 0, 16, 8], **g))]
    E += [sv((-7.2, p[0] + 3.5, p[1] - 0.3), (7.2, p[0] + 4.3, p[1] + 0.25), '#cromo', rot=rot), sv((-7.2, p[0] - 4.3, p[1] - 0.3), (7.2, p[0] - 3.5, p[1] + 0.25), '#cromo', rot=rot)]
    # las teclas, delante, y el botón rojo gordo
    E += [sv((-7.4, 10.2, 4.9), (3.4, 10.8, 6.9), '#osc', up=fc('#botones' if v else '#botones_no', uv=[0, 0, 16, 6], **g)), sv((4.2, 10.2, 4.9), (7.2, 10.7, 6.9), '#peligro'), sv((4.9, 10.7, 5.1), (6.5, 11.5, 6.7), '#rojo')]
    # la espalda, con sus cables y respiraderos
    E += [sv((-5.5, 2.6, -6.5), (5.5, 7.6, -6), '#rejilla'), sv((-4, 7.6, -6.8), (-3, 13, -6), '#rojo'), sv((3, 7.6, -6.8), (4, 13, -6), '#oro')]
    return E


def build_central():
    activa('central_emergencias', central)
    sirena = oct_y(sv, 1.6, 0, 0.8, '#osc') + oct_y(sv, 1.25, 0.8, 3, '#foco') + oct_y(sv, 0.9, 3, 3.6, '#foco')
    S = []
    for e in sirena:
        if any(c['texture'] == '#foco' for c in e['faces'].values()):
            e = tenir([e])[0]
        S.append(e)
    modelo('central_sirena', S)
    A = oct_y(sv, 1.5, 0, 0.7, '#acero') + [sv((-0.4, 0.7, -0.4), (0.4, 3.6, 0.4), '#cromo')]
    q = ('x', -45, (0, 4.4, 0))     # un plato que mira hacia arriba y hacia delante
    A += [sv((-2.9, 1.6, -0.3), (2.9, 7.2, 0.1), '#claro', rot=q), sv((-3.5, 2.4, 0), (-2.9, 6.4, 0.8), '#acero', rot=q), sv((2.9, 2.4, 0), (3.5, 6.4, 0.8), '#acero', rot=q), sv((-2.3, 7.2, 0), (2.3, 7.8, 0.8), '#acero', rot=q), sv((-2.3, 1, 0), (2.3, 1.6, 0.8), '#acero', rot=q)]
    A += [sv((-0.25, 4.15, 0.1), (0.25, 4.65, 2.8), '#cromo', rot=q), sv((-0.55, 3.85, 2.8), (0.55, 4.95, 3.7), '#rojo', rot=q)]
    modelo('central_antena', A)
    como_objeto('central_emergencias', central(True) + [dict(e, **{'from': [e['from'][0] - 4.8, e['from'][1] + 16, e['from'][2] - 4.1], 'to': [e['to'][0] - 4.8, e['to'][1] + 16, e['to'][2] - 4.1]},
                                                             **({'rotation': dict(e['rotation'], origin=[e['rotation']['origin'][0] - 4.8, 24, e['rotation']['origin'][2] - 4.1])} if 'rotation' in e else {})) for e in sirena_roja()], pose((26, 32, 0), -1.2, 0.56))


def sirena_roja():
    return oct_y(sv, 1.6, 0, 0.8, '#osc') + oct_y(sv, 1.25, 0.8, 3, '#rojo') + oct_y(sv, 0.9, 3, 3.6, '#rojo')


# ====================================================================== la estatua
def estatua(v):
    """Un pedestal de mármol con tres escalones, cantoneras de bronce y una chapa con la máscara."""
    E = [sv((-7.4, 0, -7.4), (7.4, 1.8, 7.4), '#marmol'), sv((-6.6, 1.8, -6.6), (6.6, 2.8, 6.6), '#bronce'), sv((-5.8, 2.8, -5.8), (5.8, 9.4, 5.8), '#marmol', south=fc('#marmol')), sv((-6.5, 9.4, -6.5), (6.5, 10.4, 6.5), '#bronce'), sv((-7, 10.4, -7), (7, 12, 7), '#marmol')]
    for x in (-1, 1):
        for z in (-1, 1):
            E.append(sv((x * 5.7 - 0.5, 2.8, z * 5.7 - 0.5), (x * 5.7 + 0.5, 9.4, z * 5.7 + 0.5), '#bronce'))
    E += [sv((-3, 3.4, 5.8), (3, 9, 6.2), '#bronce', south=fc('#placa', **ENT))]
    for a in (-1, 1):
        E += [sv((a * 4.5 - 0.7, 1.9, 6.6), (a * 4.5 + 0.7, 2.6, 7.3), '#cromo', up=fc('#luz', **ENT, glow=True) if v else fc('#luz_no', **ENT))]
    return E


# ====================================================================== los sueltos: misil, maleta, meteorito y avión
def misil():
    E = oct_z(bv, 1.5, -5, 3.4, '#claro') + oct_z(bv, 1.56, -1.4, -0.2, '#rojo') + oct_z(bv, 1.2, 3.4, 4.8, '#rojo') + oct_z(bv, 0.8, 4.8, 6, '#rojo') + oct_z(bv, 0.4, 6, 6.8, '#oro') + oct_z(bv, 1.1, -5.8, -5, '#osc')
    E += [bv((-3.4, -0.2, -5.4), (3.4, 0.2, -2.6), '#rojo'), bv((-0.2, -3.4, -5.4), (0.2, 3.4, -2.6), '#rojo'), bv((-2.4, -0.15, 1), (2.4, 0.15, 2.4), '#acero'), bv((-0.15, -2.4, 1), (0.15, 2.4, 2.4), '#acero'), bv((-0.7, -0.7, -6), (0.7, 0.7, -5.8), '#ambar', glow=True)]
    return E


def maleta():
    """La maleta del traje: chapa del color del traje, cantoneras cromadas, el reactor en medio y el asa. De pie, apoyada en y = 0."""
    C = tenir([sv((-6.4, 0.6, -2.4), (6.4, 9.6, 2.4), '#blancop'), sv((-5.2, 1.8, 2.4), (5.2, 8.4, 2.9), '#blanco'), sv((-5.2, 1.8, -2.9), (5.2, 8.4, -2.4), '#blanco')])
    C += marco(sv, (-6.7, 0.3, -2.7), (6.7, 9.9, 2.7), 0.9, '#cromo') + [sv((-6.5, 4.9, -2.55), (6.5, 5.4, 2.55), '#osc')]
    p = mueve(0, 5.1, 0)
    C += aro_z(p, 2.1, 2.9, 3.4, 0.6, '#cromo') + oct_z(p, 1.5, 2.9, 3.2, '#luz', glow=True) + [sv((-4.6, 4.4, 2.7), (-3, 5.9, 3.2), '#oro'), sv((3, 4.4, 2.7), (4.6, 5.9, 3.2), '#oro')]
    C += [sv((-2.4, 9.8, -0.5), (-1.6, 11.6, 0.5), '#cromo'), sv((1.6, 9.8, -0.5), (2.4, 11.6, 0.5), '#cromo'), sv((-2.4, 11.2, -0.7), (2.4, 12, 0.7), '#osc')]
    return C


def meteoro():
    """Una bola de roca irregular: cajas giradas y cortadas; las grietas son las mismas cajas, un pelo más grandes y solo con la lava."""
    C = [((-5, -5, -5), (5, 5, 5), None), ((-7.7, -3.3, -3.5), (7.4, 3.6, 3.3), None), ((-3.4, -7.4, -3.4), (3.5, 7.7, 3.2), None), ((-3.5, -3.3, -7.6), (3.2, 3.5, 7.4), None), ((-6.1, -6, -3), (6, 6.2, 3.1), None), ((-6.2, -3.1, -6), (6, 3, 6.2), None), ((-3, -6.1, -6.2), (3.1, 6, 6), None),
         ((-7.2, -2.6, -2.6), (7.2, 2.6, 2.6), ('y', 45, (0, 0, 0))), ((-2.6, -7.3, -2.6), (2.6, 7.3, 2.6), ('x', 45, (0, 0, 0))), ((-7.2, -2.6, -2.6), (7.2, 2.6, 2.6), ('z', 45, (0, 0, 0))),
         ((3.2, 2, 2), (7, 6, 5.8), ('y', 22.5, (5, 4, 4))), ((-6.6, -6, -1), (-3, -2.4, 5), ('z', -22.5, (-5, -4, 2))), ((-5.4, 3, -6.2), (-1, 6.8, -2.4), ('x', 22.5, (-3, 5, -4)))]
    uv = lambda i: fc('#roca', uv=[(i * 3) % 8, (i * 5) % 8, (i * 3) % 8 + 8, (i * 5) % 8 + 8])
    M, G = [], []
    for i, (f, t, r) in enumerate(C):
        M.append(bv(f, t, '#roca', rot=r, **{l: uv(i + k) for k, l in enumerate(('north', 'south', 'east', 'west', 'up', 'down'))}))
        if i < 10:
            d = 0.06; u = lambda k: fc('#grietas', uv=[((i + k) * 3) % 8, ((i + k) * 5) % 8, ((i + k) * 3) % 8 + 8, ((i + k) * 5) % 8 + 8], glow=True)
            G.append(bv([v - d for v in f], [v + d for v in t], '#grietas', rot=r, **{l: u(k) for k, l in enumerate(('north', 'south', 'east', 'west', 'up', 'down'))}))
    return tenir(M), tenir(G)


def tubo(r, z0, z1, lado, arriba='#avion_liso', corte=None):
    """Un trozo de fuselaje redondo: 'lado' en las dos caras de los lados y liso por arriba y por abajo."""
    E = []; w = r * math.tan(math.pi / 8) + 0.02; n = max(1, math.ceil((z1 - z0) / 16))
    for i in range(n):
        a, b = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n; u = [0, 0, 16 * (b - a) / 16, 16]
        E.append(bv((-r, -w, a), (r, w, b), arriba, east=fc(lado, uv=u), west=fc(lado, uv=u)))
        E.append(bv((-w, -r, a), (w, r, b), arriba))
        for f, t in (((-r, -w, a), (r, w, b)), ((-w, -r, a), (w, r, b))):
            E.append(bv(f, t, arriba, rot=('z', 45, (0, 0, 0))))
    return E


def avion():
    M = tubo(15, -24, -6, '#avion_vent') + tubo(14, -6, 2, '#avion_franja') + tubo(12, 2, 9, '#cabina', '#avion_liso') + tubo(9, 9, 15, '#avion_franja') + tubo(6, 15, 20, '#avion_liso') + tubo(3, 20, 23, '#osc')
    M += [bv((-9, 5, 2), (9, 11.6, 9.4), '#osc', south=fc('#cabina', uv=[0, 4, 16, 10]), up=fc('#avion_liso', uv=[0, 0, 16, 8]))]
    modelo('avion_morro', tenir(M))
    C = tubo(15, -24, 24, '#avion_vent')
    C += [bv((-16, -9, -13), (16, -4, 11), '#avion_liso')]      # la raíz de las alas
    modelo('avion_medio', tenir(C))
    D = tubo(15, 10, 24, '#avion_vent') + tubo(13, -2, 10, '#avion_franja') + tubo(10, -12, -2, '#avion_franja') + tubo(7, -20, -12, '#avion_liso') + tubo(4, -24, -20, '#osc')
    for i, (y0, y1, z0, z1) in enumerate(((8, 13, -20, -2), (13, 18, -21, -7), (18, 23.5, -22, -11))):     # la deriva, con el rayo
        D.append(bv((-1, y0, z0), (1, y1, z1), ('#azul', '#rojo', '#azul')[i]))
    for a in (-1, 1):
        D += [bv((min(a * 6, a * 15), 2, -20), (max(a * 6, a * 15), 3.6, -9), '#avion_liso'), bv((min(a * 15, a * 23), 2.3, -22), (max(a * 15, a * 23), 3.4, -13), '#azul')]
    modelo('avion_cola', tenir(D))
    for n, a in (('avion_ala_d', -1), ('avion_ala_i', 1)):     # a = hacia dónde está la punta
        W = []
        for x0, x1, z0, z1, g in ((-24, -8, -11, 11, 1.5), (-8, 6, -13, 7, 1.2), (6, 18, -15, 3, 0.9), (18, 23.9, -16, -3, 0.7)):
            f, t = (min(a * x0, a * x1), -g, z0), (max(a * x0, a * x1), g, z1); W.append(bv(f, t, '#avion_liso' if x0 < 18 else '#rojo'))
            W.append(bv((f[0], -g * 0.6, z0 - 1.6), (t[0], g * 0.6, z0), '#acero'))
        W.append(bv((min(a * 22.6, a * 24), 0, -16), (max(a * 22.6, a * 24), 6, -9), '#rojo'))       # la punta doblada
        p = mueve(a * 8, -5.9, 0, bv)       # el motor, colgado: la boca queda en z = +16,8
        W += [p((-0.8, 3, -5), (0.8, 6, 8), '#acero')] + oct_z(p, 5.6, -3, 12, '#avion_liso') + aro_z(p, 6, 12, 16.4, 0.9, '#cromo') + oct_z(p, 5, 11.6, 12.2, '#osc') + oct_z(p, 4, -9, -3, '#acero') + oct_z(p, 2.4, -12, -9, '#osc') + oct_z(p, 5.66, 6, 8, '#azul')
        modelo(n, tenir(W))
    H = [bv((-5, -5, -0.3), (5, 5, 0.1), '#turbina', sin=('up', 'down', 'east', 'west'), south=fc('#turbina', **ENT), north=fc('#turbina', **ENT)), bv((-1, -1, 0), (1, 1, 1.4), '#cromo')]
    modelo('avion_turbina', tenir(H))


def brazalete():
    """La pulsera que llama al traje: un aro con la pantalla del reactor."""
    E = aro_z(mueve(0, 8, 0), 5.2, -2.4, 2.4, 1.3, '#graf') + aro_z(mueve(0, 8, 0), 5.5, -2.7, -1.7, 1.2, '#rojo') + aro_z(mueve(0, 8, 0), 5.5, 1.7, 2.7, 1.2, '#rojo')
    E += [sv((-2.8, 12.6, -2.8), (2.8, 14.4, 2.8), '#acero'), sv((-2.2, 14.4, -2.2), (2.2, 14.8, 2.2), '#oro', up=fc('#reactor', **ENT, glow=True)), sv((-3.3, 12.9, -1), (-2.8, 14, 1), '#oro'), sv((2.8, 12.9, -1), (3.3, 14, 1), '#oro')]
    return E


def build():
    activa('plataforma_montaje', plataforma); brazos()
    P = plataforma(True)
    como_objeto('plataforma_montaje', P, pose((30, 40, 0), 0, 0.3, ground={'translation': [0, 3, 0], 'scale': [0.16] * 3}, fixed={'scale': [0.3] * 3}, thirdperson_righthand={'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.2] * 3},
                                                firstperson_righthand={'rotation': [0, 45, 0], 'scale': [0.2] * 3}, firstperson_lefthand={'rotation': [0, 225, 0], 'scale': [0.2] * 3}))
    build_vitrina(); build_central(); activa('estatua_heroe', estatua); como_objeto('estatua_heroe', estatua(True), pose((26, 32, 0), 1, 0.62))
    modelo('misil', misil()); modelo('maleta', maleta())
    m, g = meteoro(); modelo('meteorito', m); modelo('meteorito_grietas', g); avion()
    como_objeto('brazalete', brazalete(), pose((32, 32, 0), -0.6, 0.98, ground={'translation': [0, 2, 0], 'scale': [0.5] * 3}, thirdperson_righthand={'rotation': [0, 90, 0], 'translation': [0, 1, 0], 'scale': [0.55] * 3},
                                               firstperson_righthand={'rotation': [0, 120, 10], 'translation': [1, 3, 0], 'scale': [0.6] * 3}, firstperson_lefthand={'rotation': [0, 240, -10], 'translation': [1, 3, 0], 'scale': [0.6] * 3}))
    for t in ('chatarra', 'clasico', 'sombra', 'coloso'):
        objeto('traje_' + t, {'parent': 'minecraft:builtin/entity', 'gui_light': 'front', 'display': {
            'gui': {'scale': [1, 1, 1]}, 'ground': {'translation': [0, 3, 0], 'scale': [0.55] * 3}, 'fixed': {'scale': [0.8] * 3}, 'head': {'scale': [1, 1, 1]},
            'thirdperson_righthand': {'translation': [0, -3.5, 1], 'rotation': [0, 90, 0], 'scale': [0.7] * 3}, 'thirdperson_lefthand': {'translation': [0, -3.5, 1], 'rotation': [0, 90, 0], 'scale': [0.7] * 3},
            'firstperson_righthand': {'translation': [1.5, 0, 0], 'rotation': [0, 70, 0], 'scale': [0.6] * 3}, 'firstperson_lefthand': {'translation': [1.5, 0, 0], 'rotation': [0, 70, 0], 'scale': [0.6] * 3}}})


# ====================================================================== luces sueltas
def luces():
    W = 64; y, x = np.mgrid[0:W, 0:W]; d = np.hypot(x - 31.5, y - 31.5) / 32
    def guarda(n, v):
        Image.fromarray(np.dstack([np.clip(v, 0, 1) * 255] * 4).astype(np.uint8), 'RGBA').save(f'{px.OUT}/textures/luz/{n}.png')
    guarda('brillo', np.clip(1 - d, 0, 1) ** 2.1)
    guarda('onda', np.exp(-((d - 0.82) / 0.07) ** 2) + 0.35 * np.exp(-((d - 0.6) / 0.16) ** 2))
    # la llama: v = 0 en la boca, ancha y blanca; se afila hacia la punta con tres lenguas
    v = y / 63.0; u = (x - 31.5) / 32
    ancho = 0.62 * (1 - v) ** 0.75 + 0.04; c = np.clip(1 - np.abs(u) / ancho, 0, 1)
    lengua = 0.8 + 0.2 * np.cos(u * 14 + v * 9)
    guarda('llama', c ** 1.3 * np.clip(1.15 - v, 0, 1) ** 0.8 * lengua * np.clip(v * 14, 0, 1))


# ====================================================================== los objetos planos
def icono(n, pinta):
    t = Tex(); pinta(t); save(t, n, 'item'); objeto(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_heroe:item/' + n}})


def chip(r, dibujo):
    """Un módulo: cartucho de acero con patillas doradas, la ventana del color del módulo y su dibujo."""
    def f(t):
        t.rect(2, 1, 13, 14, R(GRAF, 1)); t.rect(3, 2, 12, 13, R(GRAF, 4)); t.hline(3, 12, 2, R(GRAF, 6)); t.vline(3, 2, 13, R(GRAF, 5.4)); t.hline(3, 12, 13, R(GRAF, 2.4))
        for y in (3, 6, 9, 12):
            t.px(1, y, R(ORO, 4)); t.px(14, y, R(ORO, 3)); t.px(2, y, R(ORO, 5)); t.px(13, y, R(ORO, 4))
        t.rect(4, 3, 11, 10, R(r, 1)); t.hline(4, 11, 3, R(r, 0.4)); t.hline(4, 11, 10, R(r, 2.2))
        for y, l in enumerate(dibujo):
            for x, c in enumerate(l):
                if c != '.':
                    t.px(4 + x, 3 + y, R(r, {'o': 4.4, '#': 5.6, 'x': 3}[c]))
        t.hline(5, 7, 12, R(r, 4.6)); t.px(9, 12, R(ORO, 5)); t.px(11, 12, R(ROJO, 4))
    return f


def objetos():
    icono('modulo_misiles', chip(ROJO, ('........', '.#...#..', '.o.#.o.#', '.o.o.o.o', 'xoxoxo.o', 'x.xox.xo', '....x..x', '........')))
    icono('modulo_unirrayo', chip(CELESTE, ('........', '..oooo..', '.o####o.', '.o#..#o.', '.o#..#o.', '.o####o.', '..oooo..', '........')))
    icono('modulo_escudo', chip(AZUL, ('........', '.oooooo.', '.o####o.', '.o#oo#o.', '.xo##ox.', '..xoox..', '...xx...', '........')))
    icono('modulo_turbo', chip(LAVA, ('........', '....#...', '...##...', '..#o#...', '..oxoo..', '..xxxo..', '...xx...', '........')))
    icono('modulo_centinela', chip(ramp('#06200e', '#0c3c1a', '#14682c', '#229844', '#46cc6a', '#8ef0a4', '#d4ffdc'), ('........', '..oooo..', '.oooooo.', '.#xoox#.', '.oooooo.', '..o##o..', '..oooo..', '........')))
    icono('modulo_reparacion', chip(ORO, ('........', '.#...#..', '.#...#..', '..###...', '...o....', '...o....', '...o....', '........')))

    def arco(t, r=CELESTE, marco_=ACERO):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5); a = (math.atan2(y - 7.5, x - 7.5) + 0.3) % (math.pi / 5)
                if d < 7.7:
                    t.px(x, y, R(marco_, 5.6 - (x + y - 15) * 0.16) if d > 6.1 else (R(r, 4.6) if a < 0.42 else R(GRAF, 2)) if d > 4 else R(marco_, 7) if d > 3.1 else R(r, 6.4 - d * 0.5))
        for a in range(5):
            q = a * 2 * math.pi / 5 - math.pi / 2; t.px(round(7.5 + 6.9 * math.cos(q)), round(7.5 + 6.9 * math.sin(q)), R(ORO, 5))
    icono('nucleo_arco', arco)

    def inestable(t):
        arco(t, MORADO, GRAF)
        for x, y in ((1, 3), (2, 2), (3, 3), (3, 4), (13, 11), (12, 12), (14, 13), (11, 1), (12, 2), (12, 3), (4, 13), (3, 14)):
            t.px(x, y, R(MORADO, 5.4))
        for x, y in ((5, 4), (6, 5), (6, 6), (9, 9), (10, 10), (10, 11)):
            t.px(x, y, R(MORADO, 0.4))
    icono('nucleo_inestable', inestable)

    def placa_(t):
        for y in range(16):
            for x in range(16):
                q = abs(x - 7.5) + abs(y - 7.5)
                if 1 <= x <= 14 and 2 <= y <= 13 and q < 11.4:
                    t.px(x, y, R(ACERO, 6 - (x + y - 15) * 0.14 + (h2(x // 4, y, 3) - 0.5) * 0.8))
        for x, y in ((2, 5), (13, 5), (2, 10), (13, 10)):
            t.px(x, y, R(ORO, 5))
        t.border(4, 4, 11, 11, R(ACERO, 3), R(ACERO, 8)); t.rect(5, 5, 10, 10, R(ROJO, 3.2)); t.hline(5, 10, 5, R(ROJO, 4.6)); t.px(6, 7, R(ROJO, 5)); t.px(7, 6, R(ROJO, 5)); t.hline(5, 10, 10, R(ROJO, 2))
        t.hline(3, 12, 13, R(ACERO, 2.4)); t.hline(3, 12, 2, R(ACERO, 8.4))
    icono('placa_blindada', placa_)


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1500), (92, 116, 136, 255))
    def pon_(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, (n, e, cy) in enumerate((('plataforma_montaje_activa', 5, 2), ('vitrina_traje_objeto', 7, 16), ('central_emergencias_activa', 13, 8), ('estatua_heroe_activa', 13, 7), ('maleta', 17, 6))):
        pon_([(N + n, 0, 0)], i * 344, 0, 344, yaw=335, pitch=24, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('brazo_hombro', 20, 8), ('brazo_tramo', 9, 8), ('brazo_antebrazo', 9, 8), ('brazo_pinza', 22, 8), ('misil', 11, 8), ('central_antena', 16, 3), ('central_sirena', 24, 2), ('brazalete_objeto', 12, 8))):
        pon_([(N + n, 0, 0)], i * 215, 350, 215, yaw=325, pitch=24, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('meteorito', 15, 8), ('meteorito_grietas', 15, 8), ('avion_morro', 5, 8), ('avion_cola', 5, 8), ('avion_ala_i', 5, 8))):
        pon_([(N + n, 0, 0)], i * 344, 570, 344, yaw=325, pitch=24, scale=e, centro=(8, cy, 8))
    for i, (n, yaw) in enumerate((('central_emergencias', 155), ('plataforma_montaje', 335), ('avion_medio', 325), ('avion_turbina', 335))):
        pon_([(N + n, 0, 0)], i * 344, 910, 344, yaw=yaw, pitch=30, scale=5 if i else 13, centro=(8, 8, 8))
    x = 10
    for n in ('modulo_misiles', 'modulo_unirrayo', 'modulo_escudo', 'modulo_turbo', 'modulo_centinela', 'modulo_reparacion', 'nucleo_arco', 'nucleo_inestable', 'placa_blindada'):
        q = Image.open(f'{px.OUT}/textures/item/{n}.png').convert('RGBA').resize((128, 128), 0); im.paste(q, (x, 1270), q); x += 136
    for n in ('brillo', 'onda', 'llama'):
        q = Image.open(f'{px.OUT}/textures/luz/{n}.png').convert('RGBA'); im.paste(q.resize((128, 128)), (x, 1270), q.resize((128, 128))); x += 136
    im.convert('RGB').save(salida)


if __name__ == '__main__':
    texturas(); build(); luces(); objetos()
    _o = px.OUT; import pieles_heroe; pieles_heroe.todo(); px.OUT = _o
    if len(sys.argv) > 2:
        ver(sys.argv[2])

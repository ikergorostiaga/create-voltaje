"""Texturas, modelos e iconos de Voltaje: Planeta: las máquinas de los desastres, el refugio, los cristales, y el tornado y la ola.
    python3 arte_planeta.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'planeta', 'src', 'main', 'resources', 'assets', 'voltaje_planeta'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/gui', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from px import Tex, R, h2, ramp, save, shade
from geo import block_model, fc
from piezas import giro, pieza

BLANCO = ramp('#3a3c40', '#50545a', '#686d74', '#82888f', '#9ca2a8', '#b5babe', '#cbcfd1', '#dee0e0', '#edeeec', '#faf9f5')
ACERO = ramp('#121417', '#1d2126', '#2a3037', '#3a424b', '#4d5762', '#626e7a', '#7a8793', '#95a2ad', '#b4bfc8', '#d6dee4')
NARANJA = ramp('#3b1404', '#6a2706', '#9c3f08', '#cc5a0c', '#ee7a16', '#ff9c35', '#ffc06a', '#ffe2ac')
CELESTE = ramp('#062230', '#0a3f56', '#0e6484', '#1a8db4', '#35b6dc', '#6fd6f2', '#b2edfc', '#ecfbff')
ROJO = ramp('#2c0507', '#54090c', '#861214', '#bd1f1d', '#e63a2d', '#ff6a50', '#ffa48c')
VERDE = ramp('#062012', '#0b3a1f', '#126032', '#1f8c49', '#37bd64', '#6ee48e', '#b9f8c6')
CRISTAL = ramp('#4a1c02', '#8a3a04', '#c9610a', '#f08a1c', '#ffb23f', '#ffd578', '#fff0bf')
HORM = ramp('#3e3f40', '#525456', '#686b6c', '#7e8182', '#929595', '#a6a9a8', '#babdbb', '#ced0cd')
MADERA = ramp('#21180f', '#33261a', '#483727', '#5e4a36', '#755e46', '#8c7358', '#a48a6d', '#bda386')
PAPEL = ramp('#a89f86', '#c4bca2', '#dcd6bd', '#ece7d2', '#f7f4e6')
CUERDA = ramp('#4a3a1c', '#6d572c', '#927642', '#b4965b', '#d0b67c')
N = 'voltaje_planeta:block/'
T = dict(lisa='pl_lisa', panel='pl_panel', banda='pl_banda', osc='pl_osc', acero='pl_acero', graf='pl_grafito', nar='pl_naranja', rejilla='pl_rejilla', peligro='pl_peligro', celeste='pl_celeste', cel_no='pl_celeste_no', rojo='pl_rojo',
         rojo_no='pl_rojo_no', verde='pl_verde', apagado='pl_apagado', radar='pl_radar', alerta='pl_alerta', radar_no='pl_radar_no', papel='pl_papel', rollo='pl_rollo', tapa='pl_tapa', cobre='pl_cobre', mapa='pl_mapa',
         mapa_no='pl_mapa_no', cristal='pl_cristal', nucleo='pl_nucleo', tabla='pl_tabla', cuerda='pl_cuerda', alga='pl_alga', vidrio='pl_vidrio', bola='pl_bola', junta='pl_junta', horm='hormigon_armado', particle='pl_osc')
LADOS = ('north', 'south', 'east', 'west')
GIRO = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
ENT = dict(uv=[0, 0, 16, 16])


def B(n, **k):
    return dict({'model': N + n}, **{a: v for a, v in k.items() if v})


def modelo(nombre, els, rt='minecraft:cutout', display=None, particula=None):
    for e in els:
        for lado in ('from', 'to'):
            assert all(-16 <= v <= 32 for v in e[lado]), (nombre, e['from'], e['to'])
    usadas = {c['texture'][1:] for e in els for c in e['faces'].values()}
    tex = {k: v if ':' in v else N + v for k, v in T.items() if k in usadas or k == 'particle'}
    if particula:
        tex['particle'] = N + T[particula]
    json.dump(block_model(tex, els, parent='minecraft:block/block', render_type=rt, display=display), open(f'{px.OUT}/models/block/{nombre}.json', 'w'))
    return els


def estado(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def objeto(nombre, data):
    json.dump(data, open(f'{px.OUT}/models/item/{nombre}.json', 'w'), indent=2)


def _q(p, y):
    return (p[0] + 8, p[1] - y, p[2] + 8)


def bv(f, t, tex, rot=None, **k):
    """En píxeles desde el punto (8, 8, 8) del modelo, mirando hacia +z. Para lo que dibuja un renderizador."""
    return pieza(_q(f, -8), _q(t, -8), tex, rot=giro(rot[0], rot[1], _q(rot[2], -8)) if rot else None, **k)


def sv(f, t, tex, rot=None, **k):
    """En píxeles desde el centro del suelo del bloque, mirando hacia +z."""
    return pieza(_q(f, 0), _q(t, 0), tex, rot=giro(rot[0], rot[1], _q(rot[2], 0)) if rot else None, **k)


def oct_y(p, r, y0, y1, tex, c=(0, 0), **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []; x, z = c
    for g in (0, 45):
        rot = ('y', g, (x, 0, z)) if g else None
        for f, t in (((x - r, y0, z - w), (x + r, y1, z + w)), ((x - w, y0, z - r), (x + w, y1, z + r))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


def oct_x(p, r, x0, x1, tex, c=(0, 0), **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []; y, z = c
    for g in (0, 45):
        rot = ('x', g, (0, y, z)) if g else None
        for f, t in (((x0, y - r, z - w), (x1, y + r, z + w)), ((x0, y - w, z - r), (x1, y + w, z + r))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


def aro_y(p, r, y0, y1, grueso, tex, c=(0, 0), **k):
    s = r * math.tan(math.pi / 8) + 0.05; E = []; x, z = c
    for g in (0, 45):
        rot = ('y', g, (x, 0, z)) if g else None
        for f, t in (((-s, y0, r - grueso), (s, y1, r)), ((-s, y0, -r), (s, y1, -r + grueso)), ((r - grueso, y0, -s), (r, y1, s)), ((-r, y0, -s), (-r + grueso, y1, s))):
            E.append(p((f[0] + x, f[1], f[2] + z), (t[0] + x, t[1], t[2] + z), tex, rot=rot, **k))
    return E


def aro_z(p, r, z0, z1, grueso, tex, **k):
    """Un aro de pie, con el eje hacia z y el centro en el origen."""
    s = r * math.tan(math.pi / 8) + 0.05; E = []
    for g in (0, 45):
        rot = ('z', g, (0, 0, 0)) if g else None
        for f, t in (((-s, r - grueso, z0), (s, r, z1)), ((-s, -r, z0), (s, -r + grueso, z1)), ((r - grueso, -s, z0), (r, s, z1)), ((-r, -s, z0), (-r + grueso, s, z1))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


def marco(p, f, t, g, tex):
    """Las doce vigas de una caja."""
    (x0, y0, z0), (x1, y1, z1) = f, t; E = []
    for x in (x0, x1 - g):
        for z in (z0, z1 - g):
            E.append(p((x, y0, z), (x + g, y1, z + g), tex))
        for y in (y0, y1 - g):
            E.append(p((x, y, z0 + g), (x + g, y + g, z1 - g), tex))
    for y in (y0, y1 - g):
        for z in (z0, z1 - g):
            E.append(p((x0 + g, y, z), (x1 - g, y + g, z + g), tex))
    return E


# ====================================================================== las texturas de bloque
def metal(r, base, seed, ruido=1, canto=True):
    t = Tex()
    for y in range(16):
        l = h2(y, 3, seed) > 0.7
        for x in range(16):
            k = base + (l and h2(x // 5, y, seed + 1) > 0.4) * ruido - (h2(x, y, seed + 2) > 0.93) * ruido
            t.px(x, y, R(r, max(0, min(len(r) - 1, int(k)))))
    if canto:
        t.hline(0, 15, 0, R(r, min(len(r) - 1, base + 2))); t.vline(0, 0, 15, R(r, min(len(r) - 1, base + 1))); t.hline(0, 15, 15, R(r, base - 2)); t.vline(15, 0, 15, R(r, base - 1))
    return t


def brilla(c, borde):
    t = Tex(); t.rect(0, 0, 15, 15, c); t.border(0, 0, 15, 15, borde); return t


def panel():
    t = metal(BLANCO, 6, 9510); t.border(2, 2, 13, 13, R(BLANCO, 3), R(BLANCO, 9)); t.rect(3, 3, 12, 12, R(BLANCO, 5))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(ACERO, 5)); t.px(x, y + (1 if y < 8 else 0), R(ACERO, 3))
    for x in range(3, 13):
        t.px(x, 3, R(BLANCO, 4))
    return t


def banda():
    """La franja naranja del servicio de emergencias, con sus rayas en diagonal."""
    t = metal(BLANCO, 6, 9511); t.rect(0, 4, 15, 11, R(NARANJA, 4)); t.hline(0, 15, 4, R(NARANJA, 6)); t.hline(0, 15, 11, R(NARANJA, 2))
    for y in range(5, 11):
        for x in range(16):
            if (x + y) % 8 < 3:
                t.px(x, y, R(BLANCO, 8 if (x + y) % 8 < 2 else 6))
    return t


def peligro():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (x + y) % 8; a = k < 4
            c = (R(NARANJA, 5) if k in (1, 2) else R(NARANJA, 4)) if a else R(ACERO, 1 if k in (5, 6) else 2)
            t.px(x, y, shade(c, -0.18) if h2(x, y, 9515) > 0.86 else c)
    t.hline(0, 15, 0, R(ACERO, 7)); t.hline(0, 15, 15, R(ACERO, 2)); return t


def rejilla():
    t = metal(ACERO, 4, 9516); t.border(1, 1, 14, 14, R(ACERO, 2), R(ACERO, 7))
    for y in range(3, 13, 2):
        t.hline(3, 12, y, R(ACERO, 0)); t.hline(3, 12, y + 1, R(ACERO, 6))
    return t


def tira(fs, nombre, tiempo, inter=False):
    im = Image.new('RGBA', (fs[0].w, fs[0].h * len(fs)))
    for i, f in enumerate(fs):
        im.paste(f.img(), (0, f.h * i))
    p = f'{px.OUT}/textures/block/{nombre}.png'; im.save(p); json.dump({'animation': dict({'frametime': tiempo}, **({'interpolate': True} if inter else {}))}, open(p + '.mcmeta', 'w'), indent=2)


def radar(fr, n=16, rojo=False, vivo=True):
    """El radar del tiempo: el barrido que gira y las manchas de lluvia; en alerta, un gancho rojo que se acerca al centro."""
    t = Tex(32, 32); fondo = (28, 5, 6, 255) if rojo else (4, 17, 24, 255); r = ROJO if rojo else CELESTE
    t.rect(0, 0, 31, 31, fondo); c = 15.5; a0 = fr / n * 2 * math.pi
    for y in range(1, 31):
        for x in range(1, 31):
            d = math.hypot(x - c, y - c); a = math.atan2(y - c, x - c)
            if d > 14.6:
                continue
            q = ((a0 - a) % (2 * math.pi)) / (2 * math.pi); k = 0.9
            if vivo:
                k += max(0, 1 - q * 3.2) * 2.2
            if abs(d - 14) < 0.6 or abs(d - 9) < 0.5 or abs(d - 4.5) < 0.5 or x in (15, 16) and d < 14 and y % 2 or y in (15, 16) and d < 14 and x % 2:
                k += 1.2
            t.px(x, y, R(r, k))
            if not vivo:
                continue
            m = math.sin(x * 0.42 + 1.3) * math.cos(y * 0.5 - 0.4) + 0.5 * math.sin((x + y) * 0.31)
            if m > 0.75 and not rojo:
                t.px(x, y, R(VERDE, 3 + (m > 1.05) + (q < 0.2)))
            if rojo:       # el eco en gancho
                e = 7.5 - 3.5 * (fr / n); g = math.atan2(y - c + 5, x - c - 4); dd = math.hypot(y - c + 5, x - c - 4)
                if abs(dd - (2 + (g + math.pi) * 0.9)) < 1.1 and dd < e:
                    t.px(x, y, R(NARANJA, 6 if (fr // 2) % 2 else 5))
    if rojo and (fr // 4) % 2 == 0:
        t.border(0, 0, 31, 31, R(ROJO, 5))
    else:
        t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3))
    return t


def mapa(fr, n=12, vivo=True):
    """La pantalla del generador: una espiral de tormenta que gira."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (14, 8, 4, 255)); c = 15.5
    for y in range(1, 31):
        for x in range(1, 31):
            d = math.hypot(x - c, (y - c) * 1.15); a = math.atan2(y - c, x - c)
            if (x % 6 == 3 or y % 6 == 3):
                t.px(x, y, R(NARANJA, 0))
            if not vivo:
                continue
            s = math.sin(2 * a + d * 0.55 + fr / n * 2 * math.pi)
            if d < 14 and s > 0.15 and d > 1.6:
                t.px(x, y, R(NARANJA, 1 + int(4 * s * (1 - d / 17)) + (s > 0.8)))
            elif d <= 1.6:
                t.px(x, y, R(NARANJA, 7))
    t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3)); return t


def papel(rollo=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(PAPEL, 3 + (h2(x, y, 9520) > 0.8) - (h2(x, y, 9521) > 0.94)))
            if y % 4 == 3 or x % 4 == 3:
                t.px(x, y, (238, 190, 170, 255) if (y % 8 == 7 or x % 8 == 7) else (240, 216, 198, 255))
    if not rollo:       # el doble de fino, para que el trazo no parezca una mancha
        g = Tex(32, 32); g.a = np.repeat(np.repeat(t.a, 2, 0), 2, 1).copy(); antes = 16
        for x in range(32):
            y = 16 + int(8 * math.sin(x * 1.9) * math.exp(-((x - 17) / 6) ** 2))
            for q in range(min(antes, y), max(antes, y) + 1):
                g.px(x, q, (176, 34, 28, 255))
            antes = y
        return g
    return t


def tapa():
    """El testero del tambor."""
    t = metal(ACERO, 5, 9523)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 7.6:
                t.px(x, y, R(ACERO, 7 if 5.6 < d < 6.8 else 4 if d > 2.6 else 8 if d > 1.2 else 2))
    return t


def cobre():
    c = ramp('#3d170e', '#5a2213', '#7a3019', '#9a3f1f', '#b85226', '#cf6730', '#e1803f', '#ec9d58', '#f4bd80'); t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(c, (6, 7, 5, 2)[(y + (x // 8)) % 4] + (h2(x, y, 9525) > 0.85)))
    return t


def cristal(seed=0, r=CRISTAL):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 2.2 + 2.6 * (((x * 2 + y + seed * 5) % 11) / 11) + (h2(x // 2, y // 5, 9530 + seed) - 0.5) * 2.2
            t.px(x, y, R(r, max(1, min(6, int(round(k))))))
    for i in range(16):
        t.px((i // 3 + 3) % 16, i, R(r, 6)); t.px((i // 4 + 11) % 16, i, R(r, 5))
    return t


def tabla():
    """Madera que ha estado mucho en el mar: gris, abierta y con sal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = y // 4; b = y % 4; k = 4 + int(h2(n, 1, 9540) * 2) + (h2(x // 4, y, 9541) > 0.65) - (h2(x // 3, y, 9542) > 0.78)
            if b == 3:
                k = 1
            t.px(x, y, R(MADERA, max(0, min(7, k))))
            if h2(x, y, 9543) > 0.93:
                t.px(x, y, (214, 220, 214, 255))
    for n in range(4):
        x = 2 + int(h2(n, 7, 9544) * 11); t.px(x, n * 4 + 1, R(ACERO, 2)); t.px(x + 1, n * 4 + 1, (134, 76, 44, 255))
    return t


def cuerda():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (x + y) % 4; t.px(x, y, R(CUERDA, 0 if k == 3 else 4 if k == 1 else 3))
    return t


def alga():
    t = Tex(); v = ramp('#0f2c1a', '#1a4426', '#285f31', '#3c7f3d', '#5aa04e', '#86c068')
    for x in range(16):
        if h2(x // 2, 5, 9550) > 0.3:
            for y in range(4 + int(11 * h2(x // 2, 1, 9551))):
                if h2(x, y // 2, 9552) > 0.2:
                    t.px((x + (y // 4) % 2) % 16, y, R(v, 1 + int(4.6 * h2(x // 2 + 3, y // 3, 9553))))
    return t


def vidrio(c):
    t = Tex(); t.rect(0, 0, 15, 15, c + (90,)); t.border(0, 0, 15, 15, c + (190,))
    for i in range(6):
        t.px(3 + i, 11 - i, (255, 255, 255, 170)); t.px(4 + i, 11 - i, (255, 255, 255, 90))
    return t


def bola():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BLANCO, 8 if (x // 4 + y // 4) % 2 else 6)); t.px(x, y, R(CELESTE, 5)) if (x % 8 in (3, 4) and y % 8 in (3, 4)) else None
    return t


def hormigon():
    """Encofrado: dos planchas por cara, los agujeros de los tirantes y algún hierro que asoma."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 4.6 + (h2(x // 3, y // 2, 9560) - 0.5) * 1.5 + (h2(x, y, 9561) - 0.5) * 1.5
            if y % 8 == 7:
                k -= 2.2
            elif y % 8 == 0:
                k += 1.1
            if x == 15:
                k -= 1.6
            elif x == 0:
                k += 0.7
            t.px(x, y, R(HORM, max(0, min(7, int(round(k))))))
    for x, y in ((3, 3), (12, 3), (3, 11), (12, 11)):
        for a, b, k in ((0, 0, 0), (1, 0, 1), (0, 1, 1), (1, 1, 2), (-1, 0, 6), (0, -1, 6)):
            t.px(x + a, y + b, R(HORM, k))
        t.px(x + 1, y + 1, (150, 84, 48, 255))
    return t


def hormigon_arriba():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HORM, max(1, min(7, int(round(4.6 + (h2(x // 2, y // 2, 9565) - 0.5) * 1.6 + (h2(x, y, 9566) - 0.5) * 1.6))))))
    t.border(0, 0, 15, 15, R(HORM, 6), R(HORM, 3))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):       # la punta de los hierros
        t.px(x, y, (164, 96, 56, 255)); t.px(x + 1, y, (120, 66, 38, 255)); t.px(x, y + 1, (96, 52, 32, 255)); t.px(x + 1, y + 1, R(HORM, 2))
    return t


def texturas():
    save(metal(BLANCO, 7, 9500), 'pl_lisa'); save(panel(), 'pl_panel'); save(banda(), 'pl_banda'); save(metal(ACERO, 3, 9501), 'pl_osc'); save(metal(ACERO, 6, 9502), 'pl_acero'); save(metal(ACERO, 2, 9503, canto=False), 'pl_grafito')
    save(metal(NARANJA, 4, 9504), 'pl_naranja'); save(rejilla(), 'pl_rejilla'); save(peligro(), 'pl_peligro')
    save(brilla(R(CELESTE, 5), R(CELESTE, 6)), 'pl_celeste'); save(brilla(R(CELESTE, 1), R(CELESTE, 2)), 'pl_celeste_no'); save(brilla(R(ROJO, 4), R(ROJO, 5)), 'pl_rojo'); save(brilla(R(ROJO, 1), R(ROJO, 2)), 'pl_rojo_no')
    save(brilla(R(VERDE, 5), R(VERDE, 6)), 'pl_verde'); save(brilla(R(ACERO, 1), R(ACERO, 2)), 'pl_apagado'); save(brilla(R(ACERO, 1), R(ACERO, 0)), 'pl_junta')
    tira([radar(i) for i in range(16)], 'pl_radar', 3); tira([radar(i, rojo=True) for i in range(16)], 'pl_alerta', 2); save(radar(0, vivo=False), 'pl_radar_no'); tira([mapa(i) for i in range(12)], 'pl_mapa', 2); save(mapa(0, vivo=False), 'pl_mapa_no')
    save(papel(), 'pl_papel'); save(papel(True), 'pl_rollo'); save(tapa(), 'pl_tapa'); save(cobre(), 'pl_cobre'); save(cristal(), 'pl_cristal'); save(cristal(3, CELESTE), 'pl_nucleo')
    save(tabla(), 'pl_tabla'); save(cuerda(), 'pl_cuerda'); save(alga(), 'pl_alga'); save(vidrio((255, 90, 70)), 'pl_vidrio'); save(bola(), 'pl_bola'); save(hormigon(), 'hormigon_armado'); save(hormigon_arriba(), 'hormigon_armado_arriba')


# ====================================================================== las máquinas
def suelo(E, alto=2):
    E += [sv((-8, 0, -8), (8, alto, 8), '#osc'), sv((-8.05, 0.5, -6.5), (8.05, alto - 0.5, 6.5), '#graf'), sv((-6.5, 0.5, -8.05), (6.5, alto - 0.5, 8.05), '#graf')]


def antena(p):
    """El plato, inclinado hacia arriba, con su cuerno delante. Gira sobre su mástil."""
    E = [p((-0.9, 0, -0.9), (0.9, 5, 0.9), '#acero'), p((-1.6, 0, -1.6), (1.6, 1, 1.6), '#osc'), p((-1.7, 4, -1.3), (1.7, 6, 1.1), '#osc')]
    piv = (0, 6, 0); g = ('x', -22.5, piv)
    # el plato: capas que se abren hacia delante
    for z, r, tex in ((0.6, 2.2, '#acero'), (1.3, 3.8, '#lisa'), (2.0, 5.0, '#lisa')):
        E += [p((-r, 7 - r * 0.62, z), (r, 7 + r * 0.62, z + 0.7), tex, rot=g), p((-r * 0.62, 7 - r, z + 0.02), (r * 0.62, 7 + r, z + 0.68), tex, rot=g)]
    r = 5.6
    for f, t in (((-r * 0.62, 7 + r - 0.8, 2.6), (r * 0.62, 7 + r, 3.4)), ((-r * 0.62, 7 - r, 2.6), (r * 0.62, 7 - r + 0.8, 3.4)), ((-r, 7 - r * 0.62, 2.6), (-r + 0.8, 7 + r * 0.62, 3.4)), ((r - 0.8, 7 - r * 0.62, 2.6), (r, 7 + r * 0.62, 3.4))):
        E.append(p(f, t, '#nar', rot=g))
    E += [p((-0.35, 6.65, 2.4), (0.35, 7.35, 6.6), '#acero', rot=g), p((-0.9, 6.1, 6.2), (0.9, 7.9, 7.6), '#osc', rot=g), p((-0.5, 6.5, 7.5), (0.5, 7.5, 7.8), '#rojo', rot=g, brillo='todo'),
          p((-2.4, 5.6, -2.6), (2.4, 8.2, 0.7), '#osc', rot=g), p((-1.8, 6, -3.2), (1.8, 7.8, -2.5), '#rejilla', rot=g)]
    return E


def veleta(p):
    """El molinillo: cuatro cazoletas."""
    E = [p((-0.4, 0, -0.4), (0.4, 7.4, 0.4), '#acero'), p((-0.9, 0, -0.9), (0.9, 0.8, 0.9), '#osc'), p((-0.9, 6.4, -0.9), (0.9, 7.8, 0.9), '#osc')]
    for i, (x, z) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
        f = (min(0, x * 3.4) - 0.2 * (z != 0), 6.9, min(0, z * 3.4) - 0.2 * (x != 0)); t = (max(0, x * 3.4) + 0.2 * (z != 0), 7.3, max(0, z * 3.4) + 0.2 * (x != 0))
        E.append(p(f, t, '#acero')); cx, cz = x * 3.6, z * 3.6
        E.append(p((cx - 0.9, 6.2, cz - 0.9), (cx + 0.9, 8, cz + 0.9), '#nar'))
        sx, sz = -z * 0.95, x * 0.95        # el hueco de la cazoleta
        E.append(p((cx + sx - (0.02 if sx else 0.6), 6.5, cz + sz - (0.02 if sz else 0.6)), (cx + sx + (0.02 if sx else 0.6), 7.7, cz + sz + (0.02 if sz else 0.6)), '#graf'))
    return E


def baliza(p):
    return [p((-1.8, 0, -1.8), (1.8, 0.8, 1.8), '#osc'), p((-0.9, 0.8, -0.9), (0.9, 3, 0.9), '#rojo')] + oct_y(p, 1.5, 0.8, 3.6, '#vidrio') + oct_y(p, 1.2, 3.6, 4.1, '#osc')


def base0(f, t, tex, rot=None, **k):
    """Lo mismo que sv: las piezas que se colocan por su base usan el centro del suelo del bloque como origen."""
    return sv(f, t, tex, rot=rot, **k)


def movida(dx, dy, dz):
    return lambda f, t, tex, rot=None, **k: sv((f[0] + dx, f[1] + dy, f[2] + dz), (t[0] + dx, t[1] + dy, t[2] + dz), tex, rot=(rot[0], rot[1], (rot[2][0] + dx, rot[2][1] + dy, rot[2][2] + dz)) if rot else None, **k)


def build_estacion():
    def cuerpo(como):
        E = []; a = E.append; vivo = como != 'no'; b = 'todo' if vivo else ()
        suelo(E); a(sv((-7.2, 2, -7.2), (7.2, 12.4, 7.2), '#lisa', north='#rejilla', east='#panel', west='#panel')); E += marco(sv, (-8, 2, -8), (8, 14, 8), 1.6, '#osc')
        a(sv((-7.6, 12.2, -7.6), (7.6, 13.5, 7.6), '#acero'))
        # la franja naranja, a los lados
        for s in (-1, 1):
            a(sv((s * 7.4 - 0.25, 3.4, -6.4), (s * 7.4 + 0.25, 6.2, 6.4), '#banda')); a(sv((s * 7.5 - 0.2, 7.8, -4), (s * 7.5 + 0.2, 11.4, 4), '#rejilla'))
        # delante: el radar, sus luces, y el altavoz
        a(sv((-6.4, 3.4, 6.8), (3.2, 12.2, 7.7), '#osc'))
        cara = '#radar_no' if como == 'no' else '#alerta' if como == 'alerta' else '#radar'
        a(sv((-5.8, 4, 7.6), (2.6, 11.6, 7.9), '#junta', south=fc(cara, **ENT, glow=vivo)))
        luces = {'no': ('#apagado', '#apagado', '#rojo_no'), 'si': ('#verde', '#celeste', '#rojo_no'), 'alerta': ('#verde', '#nar', '#rojo')}[como]
        for i, l in enumerate(luces):
            a(sv((3.9, 10.2 - i * 1.7, 7), (5.9, 11.4 - i * 1.7, 7.7), l, brillo='todo' if l in ('#verde', '#celeste', '#rojo') else ()))
        a(sv((3.7, 3.4, 6.9), (6.2, 6.2, 7.5), '#rejilla')); a(sv((-6.4, 2.3, 7.3), (6.4, 3.1, 7.8), '#banda'))
        # los pies de lo que va encima
        E += oct_y(sv, 2.6, 13.4, 14.05, '#osc', c=(-2.5, -2.5)); a(sv((3.6, 13.4, -6.4), (6.4, 14.05, -3.6), '#osc')); a(sv((2.8, 13.4, -1.2), (7.2, 14.05, 3.2), '#osc'))
        a(sv((-6.6, 13.4, 3.2), (0.6, 14, 6.6), '#rejilla'))
        return E
    for c, n in (('no', ''), ('si', '_activa'), ('alerta', '_alerta')):
        modelo('estacion_alertas' + n, cuerpo(c))
    estado('estacion_alertas', {'variants': {f'activa={str(a).lower()},alerta={str(r).lower()},facing={f}': B('estacion_alertas' + ('_alerta' if r else '_activa' if a else ''), y=g) for a in (False, True) for r in (False, True) for f, g in GIRO.items()}})
    modelo('estacion_antena', antena(base0)); modelo('estacion_veleta', veleta(base0)); modelo('estacion_baliza', baliza(base0), rt='minecraft:translucent')
    # de objeto se ve entera, algo más pequeña para que quepa la antena
    chico = {'gui': {'rotation': [30, 45, 0], 'translation': [0, -1.6, 0], 'scale': [0.46] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.22] * 3}, 'fixed': {'translation': [0, -1, 0], 'scale': [0.42] * 3},
             'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.32] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.34] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.34] * 3}}
    modelo('estacion_alertas_objeto', cuerpo('si') + antena(movida(-2.5, 14, -2.5)) + veleta(movida(5, 14, -5)) + baliza(movida(5, 14, 1)), rt='minecraft:translucent', display=chico)
    objeto('estacion_alertas', {'parent': N + 'estacion_alertas_objeto'})


def tambor(p):
    E = oct_x(p, 3.6, -4.6, 4.6, '#rollo'); E += oct_x(p, 3.9, -5.2, -4.6, '#tapa') + oct_x(p, 3.9, 4.6, 5.2, '#tapa')
    return E + [p((-6.4, -0.5, -0.5), (6.4, 0.5, 0.5), '#acero')]


def aguja(p):
    return [p((-0.15, -0.15, 0), (0.15, 0.15, 1.6), '#rojo'), p((-0.35, -0.35, 1.5), (0.35, 0.35, 2.4), '#acero'), p((-0.9, -0.9, 2.3), (0.9, 1.1, 3.5), '#osc'), p((-0.55, 1, 2.6), (0.55, 1.6, 3.2), '#nar')]


def build_sismografo():
    def cuerpo(vivo):
        E = []; a = E.append; b = 'todo' if vivo else ()
        # pies de goma, la mesa y su zócalo
        for x in (-7, 4.6):
            for z in (-7, 4.6):
                a(sv((x, 0, z), (x + 2.4, 0.8, z + 2.4), '#graf'))
        a(sv((-8, 0.8, -8), (8, 2.6, 8), '#osc')); a(sv((-7.4, 2.6, -7.4), (7.4, 3.4, 7.4), '#lisa')); a(sv((-8.05, 1.2, -6), (8.05, 2.2, 6), '#nar')); a(sv((-6, 1.2, -8.05), (6, 2.2, 8.05), '#nar'))
        # los dos lados que sujetan el tambor
        for s in (-1, 1):
            x0, x1 = (-7.6, -5.8) if s < 0 else (5.8, 7.6)
            a(sv((x0, 3.4, -5), (x1, 9, 3), '#lisa', east='#panel', west='#panel')); a(sv((x0 + 0.1, 9, -4), (x1 - 0.1, 11.4, 2), '#lisa')); a(sv((x0 - 0.2, 6.2, -2.4), (x1 + 0.2, 8.8, 0.4), '#osc')); a(sv((x0, 11.2, -4.4), (x1, 12.4, 2.4), '#osc'))
        a(sv((-6, 11.2, -4.4), (6, 12.6, -2.4), '#osc')); a(sv((-6, 11.4, -2.4), (6, 12.2, -1.9), '#celeste' if vivo else '#cel_no', brillo=b))
        # el carril de la aguja, y el papel que baja hasta la mesa
        a(sv((-6, 7.15, 5.35), (6, 7.85, 5.95), '#acero')); a(sv((-7.4, 3.4, 4.6), (-5.8, 8.6, 6.8), '#osc')); a(sv((5.8, 3.4, 4.6), (7.4, 8.6, 6.8), '#osc'))
        a(sv((-4.6, 3.45, -0.6), (4.6, 3.6, 7.6), '#papel', up=fc('#papel', uv=[3, 4, 12.4, 12.4])))
        a(sv((-4.6, 1.4, 7.55), (4.6, 3.6, 7.75), '#papel')); a(sv((-5.6, 3.4, 5.2), (5.6, 4.2, 6), '#acero'))
        # la masa: un peso de cobre colgando detrás
        E += oct_y(sv, 1.9, 4, 8, '#cobre', c=(0, -5.6)); a(sv((-0.3, 8, -5.9), (0.3, 11.4, -5.3), '#acero')); a(sv((-2.6, 3.4, -7.2), (2.6, 4, -4), '#osc'))
        for i, l in enumerate(('#verde', '#celeste', '#nar')):
            a(sv((-7.2 + i * 1.4, 2.6, 7.3), (-6.2 + i * 1.4, 3.6, 7.9), l if vivo else '#apagado', brillo=b))
        return E
    modelo('sismografo', cuerpo(False)); modelo('sismografo_activo', cuerpo(True))
    estado('sismografo', {'variants': {f'activa={str(a).lower()},facing={f}': B('sismografo' + ('_activo' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})
    modelo('sismografo_tambor', tambor(bv)); modelo('sismografo_aguja', aguja(bv))
    modelo('sismografo_objeto', cuerpo(True) + tambor(movida(0, 7.5, -1)) + aguja(movida(1.5, 7.5, 2.6)))
    objeto('sismografo', {'parent': N + 'sismografo_objeto'})


def aros(p, cual):
    r, g, tex, luz = {'grande': (9.4, 1.3, '#lisa', '#nar'), 'medio': (7.6, 1.1, '#acero', '#celeste'), 'chico': (5.9, 1.0, '#cobre', '#celeste')}[cual]
    E = aro_z(p, r, -0.8, 0.8, g, tex)
    # los pernos en que gira el aro de dentro, y cuatro luces
    if cual == 'grande':
        E += [p((-r - 0.3, -1, -1.1), (-r + 2, 1, 1.1), '#osc'), p((r - 2, -1, -1.1), (r + 0.3, 1, 1.1), '#osc'), p((-1, -r - 0.6, -1.1), (1, -r + 1.4, 1.1), '#osc'), p((-1, r - 1.4, -1.1), (1, r + 0.3, 1.1), '#nar')]
    else:
        E += [p((-1, -r - 0.5, -1), (1, -r + 1.3, 1), '#osc'), p((-1, r - 1.3, -1), (1, r + 0.5, 1), '#osc'), p((-r - 0.4, -0.8, -1), (-r + 1.2, 0.8, 1), '#osc'), p((r - 1.2, -0.8, -1), (r + 0.4, 0.8, 1), '#osc')]
    k = r - g / 2
    E += [p((-k * 0.707 - 0.5, sy * k * 0.707 - 0.5, -1), (-k * 0.707 + 0.5, sy * k * 0.707 + 0.5, 1), luz, brillo='todo' if luz == '#celeste' else ()) for sy in (-1, 1)]
    E += [p((k * 0.707 - 0.5, sy * k * 0.707 - 0.5, -1), (k * 0.707 + 0.5, sy * k * 0.707 + 0.5, 1), luz, brillo='todo' if luz == '#celeste' else ()) for sy in (-1, 1)]
    return E


def nucleo(p):
    """Un cristal con forma de diamante."""
    E = []
    for y0, y1, r in ((-3.6, -2.6, 0.9), (-2.6, -1.2, 1.8), (-1.2, 1.2, 2.6), (1.2, 2.6, 1.8), (2.6, 3.6, 0.9)):
        E += oct_y(p, r, y0, y1, '#nucleo', brillo='todo')
    return E


def build_estabilizador():
    def cuerpo(vivo):
        E = []; a = E.append; b = 'todo' if vivo else (); luz = '#celeste' if vivo else '#cel_no'
        suelo(E); a(sv((-7.2, 2, -7.2), (7.2, 7, 7.2), '#lisa', north='#rejilla', south='#banda', east='#panel', west='#panel')); E += marco(sv, (-8, 2, -8), (8, 7.6, 8), 1.4, '#osc')
        # los cables gordos de las esquinas y el tronco ochavado
        E += oct_y(sv, 6.4, 7.2, 8.6, '#acero') + oct_y(sv, 5.2, 8.6, 9.6, '#osc') + aro_y(sv, 5.6, 9.2, 10.2, 1.4, luz, brillo=b) + aro_y(sv, 4.2, 9.6, 11, 1.2, '#cobre')
        for s in (-1, 1):
            for z in (-1, 1):
                a(sv((s * 6.6 - 1, 7.4, z * 6.6 - 1), (s * 6.6 + 1, 9.6, z * 6.6 + 1), '#nar')); a(sv((s * 6.6 - 0.6, 9.6, z * 6.6 - 0.6), (s * 6.6 + 0.6, 10.4, z * 6.6 + 0.6), luz, brillo=b))
        a(sv((-4, 2.9, 7), (4, 6.2, 7.7), '#osc')); a(sv((-3.4, 3.4, 7.6), (3.4, 5.7, 7.9), luz, brillo=b)); a(sv((-1.2, 2.6, 7.7), (1.2, 6.5, 8.1), '#osc'))
        for s in (-1, 1):
            a(sv((s * 5.6 - 0.8, 3.6, 7.1), (s * 5.6 + 0.8, 5.4, 7.6), '#verde' if vivo else '#apagado', brillo=b))
        return E
    modelo('estabilizador', cuerpo(False)); modelo('estabilizador_activo', cuerpo(True))
    estado('estabilizador', {'variants': {f'activa={str(a).lower()},facing={f}': B('estabilizador' + ('_activo' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})
    for c in ('grande', 'medio', 'chico'):
        modelo('estabilizador_aro_' + c, aros(bv, c))
    modelo('estabilizador_nucleo', nucleo(bv))
    P = movida(0, 20.8, 0)
    chico = {'gui': {'rotation': [24, 40, 0], 'translation': [0, -3.4, 0], 'scale': [0.44] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.22] * 3}, 'fixed': {'translation': [0, -2, 0], 'scale': [0.42] * 3},
             'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.32] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.34] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.34] * 3}}
    modelo('estabilizador_objeto', cuerpo(True) + aros(P, 'grande') + aros(P, 'medio') + aros(P, 'chico') + nucleo(P), display=chico)
    objeto('estabilizador', {'parent': N + 'estabilizador_objeto'})


def corona(p):
    E = aro_y(p, 7, -0.8, 0.8, 1.4, '#osc') + aro_y(p, 6.9, 0.7, 1.1, 1.0, '#nar')
    for x, z in ((1, 0), (-1, 0), (0, 1), (0, -1)):       # cuatro garras que apuntan al cristal
        w = lambda k, m: (min(x * k, x * m) - (0.8 if z else 0), min(z * k, z * m) - (0.8 if x else 0), max(x * k, x * m) + (0.8 if z else 0), max(z * k, z * m) + (0.8 if x else 0))
        x0, z0, x1, z1 = w(5.8, 7.6); E.append(p((x0, -1.4, z0), (x1, 4.4, z1), '#acero')); x0, z0, x1, z1 = w(4.4, 6.4); E.append(p((x0, 3.8, z0), (x1, 5.4, z1), '#acero')); x0, z0, x1, z1 = w(3.6, 4.6); E.append(p((x0, 4.1, z0), (x1, 5.1, z1), '#cristal', brillo='todo'))
    return E


def punta(p):
    E = []
    for y0, y1, r in ((-5, -3.4, 0.8), (-3.4, -1, 1.7), (-1, 2, 2.3), (2, 4.4, 1.6), (4.4, 6, 0.8)):
        E += oct_y(p, r, y0, y1, '#cristal', brillo='todo')
    return E


def build_generador():
    def cuerpo(vivo):
        E = []; a = E.append; b = 'todo' if vivo else (); luz = '#cristal' if vivo else '#rojo_no'
        suelo(E, 2.4); a(sv((-6.8, 2.4, -6.8), (6.8, 13, 6.8), '#osc', north='#rejilla'))
        # cuatro contrafuertes con la raya de peligro
        for s in (-1, 1):
            for z in (-1, 1):
                x0, z0 = (4.6 if s > 0 else -8), (4.6 if z > 0 else -8); a(sv((x0, 2.4, z0), (x0 + 3.4, 11, z0 + 3.4), '#peligro')); a(sv((x0 + (0 if s > 0 else 0.6), 11, z0 + (0 if z > 0 else 0.6)), (x0 + (2.8 if s > 0 else 3.4), 14, z0 + (2.8 if z > 0 else 3.4)), '#acero'))
        a(sv((-7.4, 12.6, -7.4), (7.4, 14.2, 7.4), '#graf')); E += aro_y(sv, 7.2, 14, 14.8, 1.6, '#osc') + aro_y(sv, 5.4, 14, 14.6, 1, luz, brillo=b) + oct_y(sv, 2.6, 14, 15.4, '#cobre')
        # venas de cristal por los lados
        for s in (-1, 1):
            a(sv((s * 6.9 - 0.3, 3.4, -1), (s * 6.9 + 0.3, 12, 1), luz, brillo=b)); a(sv((s * 6.9 - 0.3, 5, -4.2), (s * 6.9 + 0.3, 6, 4.2), luz, brillo=b)); a(sv((s * 6.9 - 0.3, 9, -4.2), (s * 6.9 + 0.3, 10, 4.2), luz, brillo=b))
        # delante: la pantalla de la tormenta y el botón rojo con su tapa
        a(sv((-4.4, 5, 6.7), (4.4, 12.6, 7.5), '#acero')); a(sv((-3.8, 5.5, 7.4), (3.8, 12.1, 7.7), '#junta', south=fc('#mapa' if vivo else '#mapa_no', **ENT, glow=vivo)))
        a(sv((-4.4, 2.6, 6.7), (4.4, 4.8, 7.9), '#peligro')); a(sv((-1.3, 2.9, 7.8), (1.3, 4.5, 8.1), '#osc')); a(sv((-0.8, 3.2, 7.9), (0.8, 4.2, 8.5), '#rojo', brillo=b))
        return E
    modelo('generador_desastres', cuerpo(False)); modelo('generador_desastres_activo', cuerpo(True))
    estado('generador_desastres', {'variants': {f'activa={str(a).lower()},facing={f}': B('generador_desastres' + ('_activo' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})
    modelo('generador_corona', corona(bv)); modelo('generador_punta', punta(bv))
    chico = {'gui': {'rotation': [26, 40, 0], 'translation': [0, -2.2, 0], 'scale': [0.48] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.22] * 3}, 'fixed': {'translation': [0, -2, 0], 'scale': [0.42] * 3},
             'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.32] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.34] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.34] * 3}}
    modelo('generador_desastres_objeto', cuerpo(True) + corona(movida(0, 17.5, 0)) + punta(movida(0, 21, 0)), display=chico)
    objeto('generador_desastres', {'parent': N + 'generador_desastres_objeto'})


def build_sonda():
    """El bidón naranja, tumbado no: de pie, con su jaula y lleno de bolas con sensores."""
    p = bv; E = oct_y(p, 5.4, -6.6, 3.4, '#nar') + oct_y(p, 5.7, -7.2, -6.2, '#osc') + oct_y(p, 5.7, 2.8, 3.8, '#osc') + oct_y(p, 5.55, -2.6, -0.4, '#lisa') + oct_y(p, 4.6, 3.6, 4.4, '#graf')
    for x, z in ((0, 0), (2.4, 1), (-2.2, 1.4), (0.8, -2.6), (-1.6, -2), (2.8, -1.8), (0, 2.9)):
        E.append(p((x - 1.1, 4 + 0.5 * (x == 0), z - 1.1), (x + 1.1, 6 + 0.6 * (x == 0), z + 1.1), '#bola'))
    for s in (-1, 1):
        E += [p((s * 6 - 0.5, -7.8, -0.5), (s * 6 + 0.5, 7.4, 0.5), '#acero'), p((-0.5, -7.8, s * 6 - 0.5), (0.5, 7.4, s * 6 + 0.5), '#acero')]
    E += [p((-6.5, 6.8, -0.4), (6.5, 7.6, 0.4), '#acero'), p((-0.4, 6.82, -6.5), (0.4, 7.58, 6.5), '#acero'), p((-0.9, 7.2, -0.9), (0.9, 8, 0.9), '#rojo', brillo='todo'),
          p((-2, -5.4, 5.2), (2, -3, 5.9), '#osc'), p((-1.5, -4.9, 5.8), (1.5, -3.5, 6), '#celeste', brillo='todo'), p((3.4, 4, 3.4), (3.9, 7.9, 3.9), '#acero')]
    modelo('sonda_tornados', E, display={'gui': {'rotation': [24, 40, 0], 'translation': [0, 0, 0], 'scale': [0.72] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.4] * 3}, 'fixed': {'scale': [0.7] * 3},
                                         'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.42] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [0.45] * 3}}, particula='nar')
    objeto('sonda_tornados', {'parent': N + 'sonda_tornados'})


def build_cumulo():
    E = []
    # agujas de cristal, cada una inclinada a su manera
    for x, z, r, h, eje, g in ((0, 0, 1.7, 10.5, 'x', 0), (-3, 1.6, 1.3, 8, 'z', 22.5), (3, 1.2, 1.2, 7.4, 'z', -22.5), (0.6, -3.2, 1.2, 7.8, 'x', -22.5), (-0.8, 3.6, 1.1, 6.4, 'x', 22.5), (4.6, -2.6, 0.8, 4, 'z', -22.5), (-4.6, -2.4, 0.9, 4.4, 'z', 22.5)):
        rot = (eje, g, (x, 0, z)) if g else None
        E += [sv((x - r, -0.4, z - r), (x + r, h * 0.72, z + r), '#cristal', rot=rot, brillo='todo', off=(int(x * 3) % 8, 1)), sv((x - r * 0.62, h * 0.72, z - r * 0.62), (x + r * 0.62, h * 0.9, z + r * 0.62), '#cristal', rot=rot, brillo='todo', off=(3, 8)),
              sv((x - r * 0.28, h * 0.9, z - r * 0.28), (x + r * 0.28, h, z + r * 0.28), '#cristal', rot=rot, brillo='todo', off=(9, 3))]
    modelo('cumulo_sismico', E, particula='cristal', display={'gui': {'rotation': [30, 225, 0], 'translation': [0, 2.4, 0], 'scale': [0.9] * 3}})
    como = {'up': {}, 'down': dict(x=180), 'north': dict(x=90), 'south': dict(x=90, y=180), 'east': dict(x=90, y=90), 'west': dict(x=90, y=270)}
    estado('cumulo_sismico', {'variants': {f'facing={f}': B('cumulo_sismico', **k) for f, k in como.items()}}); objeto('cumulo_sismico', {'parent': N + 'cumulo_sismico'})


def build_refugio():
    cubo = lambda padre, **t: {'parent': 'minecraft:block/' + padre, 'textures': t}
    lados = dict(bottom=N + 'hormigon_armado_arriba', top=N + 'hormigon_armado_arriba', side=N + 'hormigon_armado')
    for n, d in (('hormigon_armado', cubo('cube_bottom_top', **lados)), ('losa_hormigon_armado', cubo('slab', **lados)), ('losa_hormigon_armado_arriba', cubo('slab_top', **lados)), ('escaleras_hormigon_armado', cubo('stairs', **lados)),
                 ('escaleras_hormigon_armado_dentro', cubo('inner_stairs', **lados)), ('escaleras_hormigon_armado_fuera', cubo('outer_stairs', **lados))):
        json.dump(d, open(f'{px.OUT}/models/block/{n}.json', 'w'), indent=2)
    estado('hormigon_armado', {'variants': {'': B('hormigon_armado')}})
    estado('losa_hormigon_armado', {'variants': {'type=bottom': B('losa_hormigon_armado'), 'type=top': B('losa_hormigon_armado_arriba'), 'type=double': B('hormigon_armado')}})
    v = {}; e = 'escaleras_hormigon_armado'
    for f, g in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for alto in ('bottom', 'top'):
            for forma in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                m = e + ('' if forma == 'straight' else '_dentro' if 'inner' in forma else '_fuera'); y = g
                if 'left' in forma and alto == 'bottom':
                    y -= 90
                if 'right' in forma and alto == 'top':
                    y += 90
                d = B(m, x=180 if alto == 'top' else 0, y=y % 360)
                if len(d) > 1:
                    d['uvlock'] = True
                v[f'facing={f},half={alto},shape={forma}'] = d
    estado(e, {'variants': v})
    for n in ('hormigon_armado', 'losa_hormigon_armado', e):
        objeto(n, {'parent': N + n})


def build_caja():
    E = [sv((-6.4, 0.6, -6.4), (6.4, 11.4, 6.4), '#tabla')] + marco(sv, (-7, 0, -7), (7, 12, 7), 1.6, '#tabla')
    for s in (-1, 1):       # las cuerdas y el alga que se ha quedado enganchada
        E += [sv((s * 3.4 - 0.6, -0.02, -7.25), (s * 3.4 + 0.6, 12.25, 7.25), '#cuerda')]
    E += [sv((-1, 12, -1.4), (1, 13, 1.4), '#cuerda'), sv((-3.4, 12.2, -0.5), (3.4, 12.8, 0.5), '#cuerda'), sv((-6.8, 2, 7.28), (3, 12.3, 7.3), '#alga', sin=('up', 'down', 'east', 'west'), south=fc('#alga', **ENT), north=fc('#alga', **ENT)),
          sv((7.28, 0.5, -5), (7.3, 12.3, 6.6), '#alga', sin=('up', 'down', 'north', 'south'), east=fc('#alga', **ENT), west=fc('#alga', **ENT)), sv((-4.4, 5, -7.2), (0.4, 8, -6.9), '#osc')]
    modelo('caja_naufragio', E, particula='tabla'); estado('caja_naufragio', {'variants': {'': [B('caja_naufragio', y=g) for g in (0, 90, 180, 270)]}}); objeto('caja_naufragio', {'parent': N + 'caja_naufragio'})
    json.dump({'textures': {'particle': 'minecraft:block/water_still'}}, open(f'{px.OUT}/models/block/agua_riada.json', 'w'), indent=2); estado('agua_riada', {'variants': {'': B('agua_riada')}})


# ====================================================================== el tornado, la ola y la luz (se repiten por los bordes)
def ruido(w, h, fx, fy, seed, octavas=4):
    """Ruido suave que casa por los cuatro bordes."""
    t = np.zeros((h, w)); amp, tot = 1.0, 0.0
    for o in range(octavas):
        nx, ny = fx << o, fy << o; g = np.random.RandomState(seed + o * 7).rand(ny, nx)
        x, y = np.arange(w) * nx / w, np.arange(h) * ny / h; xi, yi = x.astype(int), y.astype(int); u, v = x - xi, y - yi; u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
        a = g[np.ix_(yi, xi)]; b = g[np.ix_(yi, (xi + 1) % nx)]; c = g[np.ix_((yi + 1) % ny, xi)]; d = g[np.ix_((yi + 1) % ny, (xi + 1) % nx)]
        t += amp * ((a * (1 - u) + b * u) * (1 - v[:, None]) + (c * (1 - u) + d * u) * v[:, None]); tot += amp; amp *= 0.5
    t /= tot; return (t - t.min()) / (t.max() - t.min())


def escribe(nombre, rgb, a):
    im = np.dstack([np.clip(rgb, 0, 255), np.clip(a, 0, 255)]).astype(np.uint8); Image.fromarray(im, 'RGBA').save(f'{px.OUT}/textures/{nombre}.png')


def build_entidades():
    # el aire del embudo: jirones tumbados, con huecos por los que se ve a través
    w = 128; n = ruido(w, w, 3, 10, 5); m = ruido(w, w, 6, 26, 21); k = np.clip(0.62 * n + 0.38 * m, 0, 1); k = np.floor(k * 14) / 14
    g = 150 + 105 * k; escribe('entity/tornado', np.dstack([g, g, g]), 255 * np.clip((k - 0.24) * 2.6, 0.16, 1))
    # la nube madre: vista desde abajo, con la espiral
    y, x = np.mgrid[0:w, 0:w]; dx, dy = (x + 0.5) / w - 0.5, (y + 0.5) / w - 0.5; d = np.hypot(dx, dy); a = np.arctan2(dy, dx)
    s = 0.5 + 0.5 * np.sin(3 * a + d * 26); k = np.clip(0.55 * ruido(w, w, 6, 6, 40) + 0.45 * s, 0, 1); k = np.floor(k * 12) / 12; g = 120 + 130 * k; escribe('entity/tornado_nube', np.dstack([g, g, g]), np.full((w, w), 255.0))
    w = 32; y, x = np.mgrid[0:w, 0:w]; d = np.hypot((x + 0.5) / w - 0.5, (y + 0.5) / w - 0.5) * 2; k = ruido(w, w, 5, 5, 60); f = np.clip((1 - d) * 1.7 + (k - 0.5) * 0.9, 0, 1); f = np.floor(f * 6) / 6
    g = 185 + 70 * k; escribe('entity/tornado_polvo', np.dstack([g, g, g]), 235 * f)
    # la ola: vetas que suben, y su espuma
    w = 64; k = 0.55 * ruido(w, w, 9, 3, 70) + 0.45 * ruido(w, w, 5, 4, 77); k = np.floor(k * 10) / 10; g = 150 + 105 * k; escribe('entity/ola', np.dstack([g, g, np.minimum(255, g + 10)]), np.full((w, w), 255.0))
    k = ruido(w, w, 8, 8, 90); q = np.abs(ruido(w, w, 5, 5, 95) - 0.5) * 2; v = np.clip(1.15 * k + 0.5 * (1 - q) - 0.62, 0, 1); escribe('entity/ola_espuma', np.dstack([235 + 20 * k, 246 + 9 * k, np.full_like(k, 255.0)]), np.where(v > 0.12, 120 + 135 * np.minimum(1, v * 2.2), 0))
    # la luz: un resplandor y la malla de hexágonos
    w = 64; y, x = np.mgrid[0:w, 0:w]; d = np.hypot((x + 0.5) / w - 0.5, (y + 0.5) / w - 0.5) * 2; f = np.clip(1 - d, 0, 1) ** 2.2 * 255; escribe('luz/brillo', np.dstack([f, f, f]), np.full((w, w), 255.0))
    h = np.zeros((w, w)); A = 16; H = 64 / 4
    cs = [((i + 0.5 * (j % 2)) * A, j * H * 1.0) for i in range(-1, 6) for j in range(-1, 6)]
    for yy in range(w):
        for xx in range(w):
            ds = sorted(math.hypot((xx + 0.5 - cx) * 1.0, (yy + 0.5 - cy) * 0.9) for cx, cy in cs)[:2]; h[yy, xx] = max(0, 1 - (ds[1] - ds[0]) / 1.9)
    f = 30 + 225 * h; escribe('luz/zona', np.dstack([f, f, f]), np.full((w, w), 255.0))


def build_gui():
    """Los tres avisos, de 16 por 16."""
    def pinta(nombre, filas, col):
        t = Tex()
        for y, f in enumerate(filas):
            for x, c in enumerate(f):
                if c in col:
                    t.px(x, y, col[c])
        b = t.copy()
        for y in range(16):
            for x in range(16):
                if t.get(x, y)[3] == 0 and any(0 <= x + a < 16 and 0 <= y + e < 16 and t.get(x + a, y + e)[3] for a, e in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    b.px(x, y, (14, 14, 18, 255))
        save(b, nombre, 'gui')
    g = {'a': (232, 238, 244, 255), 'b': (176, 188, 200, 255), 'c': (122, 134, 150, 255), 'd': (160, 120, 80, 255)}
    pinta('tornado', ['................', '.bbaaaaaaaaaab..', '..cbbbbbbbbbbc..', '...baaaaaaaab...', '...cbbbbbbbbc...', '....baaaaaab....', '.....cbbbbbc....', '.....baaaab.....', '......cbbbc.....', '......baab......', '.......cbbc.....', '.......bab......', '......cbb.......', '....d..bb..d....', '...dd.dbbd.dd...', '................'], g)
    g = {'a': (150, 108, 70, 255), 'b': (112, 78, 50, 255), 'g': (104, 178, 74, 255), 'h': (72, 136, 54, 255), 'r': (255, 150, 40, 255), 's': (255, 214, 110, 255)}
    pinta('terremoto', ['................', '................', '.ggggg....ggggg.', '.hghgh....hghgh.', '.aaaaar..raaaaa.', '.abaaar...raaba.', '.aaaaaar..raaaa.', '.aabaaar...raaa.', '.aaaaaaar.raaba.', '.abaaaar..raaaa.', '.aaaabar.raaaaa.', '.aabaaaarraabaa.', '.aaaaaaasaaaaaa.', '.bbabbbbsbbabbb.', '................', '................'], g)
    g = {'a': (90, 176, 236, 255), 'b': (48, 122, 200, 255), 'c': (26, 82, 156, 255), 'w': (240, 250, 255, 255), 'v': (190, 226, 246, 255)}
    pinta('tsunami', ['................', '......wwwww.....', '....wwaaavwww...', '...wvaaaabbvww..', '..wvaaabbb..vww.', '..waaabbb....vw.', '.wvaabbbc.....w.', '.waaabbc........', '.waabbbc........', '.waabbbcc.......', '.waabbbbcc...ww.', '.vaabbbbbcccwvv.', '.vaaabbbbbbbbbb.', '.aaaaaabbbbbbbc.', '.bbbbbbbbccccccc', '................'], g)


# ====================================================================== los iconos
def iconos():
    import cromo_iconos as ci
    from cromo_iconos import aro, bola as esfera, caja, cilindro, corte as corta, curva, fundir, girada, huevo, menos, pintar, tubo, union

    def datos():        # un cartucho de datos, con la espiral en la pantalla
        f = [(caja((0, 0, 0), (0.78, 0.6, 0.16), 0.08), '#e8792a'), (caja((0, 0.06, 0.15), (0.6, 0.4, 0.05), 0.03), '#1b2430'), (caja((0, -0.49, 0.12), (0.5, 0.06, 0.08), 0.02), '#f2f2ee')]
        p = [(0.028 * i * math.cos(i * 0.62), 0.06 + 0.02 * i * math.sin(i * 0.62), 0.22) for i in range(1, 17)]
        f += [(curva(p, 0.045), '!7fe0ff')] + [(caja((-0.5 + 0.2 * i, 0.68, 0), (0.06, 0.1, 0.1), 0.02), 'oro') for i in range(6)] + [(esfera((0.6, -0.49, 0.2), 0.05), '!6ee48e')]
        return dict(formas=f, yaw=-24, pitch=16, zoom=1.06)

    def cristal_i():
        def pincho(c, r, h, g, eje=2):
            return girada(fundir(0.02, caja((c[0], c[1], c[2]), (r, h * 0.7, r), 0.02), girada(caja((c[0], c[1] + h * 0.7, c[2]), (r * 0.72, r * 0.72, r * 0.72), 0.01), 2, 45, (c[0], c[1] + h * 0.7, c[2]))), eje, g, (c[0], c[1] - h * 0.7, c[2]))
        f = [(girada(pincho((0, 0.05, 0), 0.23, 0.78, 0), 1, 30), '!ffb23f'), (girada(pincho((-0.3, -0.18, 0.1), 0.17, 0.56, 24), 1, 10), '!f08a1c'), (girada(pincho((0.32, -0.2, 0.08), 0.16, 0.5, -26), 1, -14), '!ffd578'), (huevo((0, -0.72, 0), (0.62, 0.2, 0.4)), '#6a5a4c')]
        return dict(formas=f, yaw=18, pitch=14, zoom=1.02)

    def botella():      # el tornado dentro del cristal
        vid = menos(fundir(0.1, huevo((0, -0.22, 0), (0.66, 0.66, 0.66)), cilindro((0, 0.5, 0), 0.24, 0.26)), caja((0, -0.1, 1.0), (1, 0.62, 1.0)))
        rem = [(aro((0.05 * math.sin(i * 1.3), -0.66 + i * 0.145, 0.05), 0.07 + 0.052 * i, 0.07), '#eef4fa' if i % 2 else '#b9c8d8') for i in range(8)]
        f = [(vid, '#8fc6dc'), (cilindro((0, 0.82, 0), 0.2, 0.16), '#a9713f'), (aro((0, 0.6, 0), 0.25, 0.06), 'oro')] + rem
        return dict(formas=f, yaw=0, pitch=12, zoom=1.0)
    for n, f in (('datos_tormenta', datos), ('cristal_sismico', cristal_i), ('tornado_embotellado', botella)):
        pintar(**f())[0].save(f'{px.OUT}/textures/item/{n}.png'); objeto(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_planeta:item/{n}'}})


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1180), (74, 84, 92, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, n in enumerate(('estacion_alertas_objeto', 'sismografo_objeto', 'estabilizador_objeto', 'generador_desastres_objeto')):
        pon([(N + n, 0, 0)], i * 430, 0, 430, yaw=335, pitch=20, scale=11, centro=(8, 13, 8)); pon([(N + n, 0, 0)], i * 430, 430, 330, yaw=0, pitch=6, scale=9.5, centro=(8, 13, 8))
    pon([(N + 'sonda_tornados', 0, 0)], 0, 780, 300, yaw=335, pitch=20, scale=13, centro=(8, 8, 8)); pon([(N + 'cumulo_sismico', 0, 0)], 300, 780, 300, yaw=335, pitch=20, scale=13, centro=(8, 6, 8)); pon([(N + 'caja_naufragio', 0, 0)], 600, 780, 300, yaw=335, pitch=24, scale=12, centro=(8, 7, 8))
    x = 900
    for d in ('item/datos_tormenta', 'item/cristal_sismico', 'item/tornado_embotellado', 'gui/tornado', 'gui/terremoto', 'gui/tsunami', 'block/hormigon_armado', 'block/hormigon_armado_arriba'):
        q = Image.open(f'{px.OUT}/textures/{d}.png').convert('RGBA'); k = 128 // q.width; q = q.resize((q.width * k, q.height * k), 0); im.paste(q, (x, 780 if x < 1650 else 930), q); x += 135
        if x > 1600 and d == 'gui/tsunami':
            x = 900
            continue
    x = 900
    for d in ('entity/tornado', 'entity/tornado_nube', 'entity/tornado_polvo', 'entity/ola', 'entity/ola_espuma', 'luz/zona', 'block/hormigon_armado'):
        q = Image.open(f'{px.OUT}/textures/{d}.png').convert('RGBA').resize((112, 112), 0); im.paste(q, (x, 960), q); x += 116
    im.convert('RGB').save(salida)


def build():
    texturas(); build_estacion(); build_sismografo(); build_estabilizador(); build_generador(); build_sonda(); build_cumulo(); build_refugio(); build_caja(); build_entidades(); build_gui(); iconos()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

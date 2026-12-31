"""Las texturas y los modelos de Voltaje: Infección: la biomasa, las máquinas de la cura (acero blanco de laboratorio con luces verdes y azules), el
laboratorio y lo que se lleva en la mano.   python3 arte_infeccion.py [ver X.png] [sin iconos]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
import arte_planeta as ap

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'infeccion', 'src', 'main', 'resources', 'assets', 'voltaje_infeccion'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/gui', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from arte_planeta import ACERO, BLANCO, CELESTE, ENT, GIRO, NARANJA, ROJO, VERDE, aro_y, aro_z, brilla, bv, escribe, estado, marco, metal, modelo, objeto, oct_x, oct_y, ruido, sv, tira
from bichos import azar, mezcla
from bichos_infeccion import CARNE, NEGRA, fibra
from bichos_venus import grietas
from geo import fc
from px import R, Tex, h2, ramp, save, shade

N = ap.N = 'voltaje_infeccion:block/'
B = ap.B
LIMA = ramp('#16220a', '#2b4210', '#456a16', '#66991f', '#8cc52e', '#b4e64a', '#dcfc8a', '#f6ffd2')
AMARILLO = ramp('#3a2c04', '#6b5008', '#a37c0e', '#d9a816', '#f7cb2c', '#ffe066', '#fff2ac')
LOSA = ramp('#6a7278', '#7f888e', '#949da2', '#a9b1b5', '#bdc4c7', '#ced4d6', '#dee2e3', '#edeff0')
ap.T.clear()
ap.T.update(lisa='in_lisa', panel='in_panel', osc='in_osc', acero='in_acero', graf='in_grafito', lima='in_lima', lima_no='in_lima_no', cian='in_cian', cian_no='in_cian_no', rojo='in_rojo', rojo_no='in_rojo_no', ambar='in_ambar', rejilla='in_rejilla',
            peligro='in_peligro', virus='in_virus', virus_no='in_virus_no', onda='in_onda', onda_no='in_onda_no', mapa='in_mapa', teclas='in_teclas', cristal='in_cristal', liquido='in_liquido', bio='in_bio', capside='in_capside', pincho='in_pincho',
            tubo='in_tubo', goma='in_goma', cons0='in_consola_0', cons1='in_consola_1', cons2='in_consola_2', biomasa='biomasa', venas='venas', membrana='membrana', pus='in_pus', saco='in_saco', hueso='in_hueso', carne='in_carne', pared='pared_laboratorio',
            suelo='suelo_laboratorio', luz='luz_laboratorio', alarma='luz_laboratorio_alarma', aspas='in_aspas', cuero='in_cuero', visor='in_visor', filtro='in_filtro', particle='in_osc')


# ====================================================================== las texturas de las máquinas
def panel():
    t = metal(LOSA, 5, 9710); t.border(2, 2, 13, 13, R(LOSA, 2), R(LOSA, 7)); t.rect(3, 3, 12, 12, R(LOSA, 4)); t.hline(3, 12, 3, R(LOSA, 3))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(ACERO, 5))
    t.hline(4, 7, 11, R(LIMA, 4)); t.hline(9, 11, 11, R(LOSA, 2)); return t


def peligro():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (x + y) % 8; c = (R(AMARILLO, 5) if k in (1, 2) else R(AMARILLO, 4)) if k < 4 else R(ACERO, 1 if k in (5, 6) else 2)
            t.px(x, y, shade(c, -0.2) if h2(x, y, 9715) > 0.86 else c)
    t.hline(0, 15, 0, R(ACERO, 7)); t.hline(0, 15, 15, R(ACERO, 2)); return t


def simbolo(x, y, r):
    """El símbolo de peligro biológico, centrado en (0, 0) y de radio r: tres medias lunas abiertas hacia fuera, el hueco del centro y un aro."""
    n = 0
    for dx in (-0.25, 0.25):
        for dy in (-0.25, 0.25):
            u0, v0 = (x + dx) / r, (y + dy) / r; d = math.hypot(u0, v0); dentro = fuera = False
            for i in range(3):
                a = math.radians(-90 + 120 * i); u, v = u0 * math.cos(a) + v0 * math.sin(a), -u0 * math.sin(a) + v0 * math.cos(a); dentro |= math.hypot(u - 0.62, v) < 0.40; fuera |= math.hypot(u - 0.44, v) < 0.52
            n += d > 0.12 and (fuera and not dentro or dentro and 0.42 < d < 0.54)
    return n >= 2


def bio(fondo, tinta, w=32, r=14.5, borde=None):
    t = Tex(w, w); c = (w - 1) / 2
    for y in range(w):
        for x in range(w):
            k = 3.6 + (h2(x // 2, y // 2, 9720) > 0.85) - (h2(x, y, 9721) > 0.93)
            t.px(x, y, R(fondo, k))
            if simbolo(x - c, y - c - w * 0.03, r):
                t.px(x, y, R(tinta, 1 + (h2(x, y, 9722) > 0.8)))
    if borde:
        t.border(0, 0, w - 1, w - 1, *borde); t.border(1, 1, w - 2, w - 2, *borde)
    return t


def pantalla_virus(fr, n=12, vivo=True):
    """Un virus que late y gira en la pantalla del microscopio, con las células pasando por detrás."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (6, 16, 10, 255)); c = 15.5; a0 = fr / n * 2 * math.pi
    for y in range(1, 31):
        for x in range(1, 31):
            if (x % 8 == 4 or y % 8 == 4):
                t.px(x, y, R(LIMA, 0.6))
            if not vivo:
                continue
            for cx, cy, r in ((6, 8, 4), (26, 24, 5), (25, 6, 3)):        # las células
                d = math.hypot(x - cx - math.sin(a0) * 1.2, y - cy - math.cos(a0) * 1.2)
                if d < r:
                    t.px(x, y, (124, 34, 40, 255) if d > r - 1.2 else (74, 18, 26, 255))
            d = math.hypot(x - c, y - c); a = math.atan2(y - c, x - c) + a0 / 6; q = abs(((a / (math.pi / 6)) % 1) - 0.5) * 2; m = 6.2 + 0.5 * math.sin(a0 * 2)
            if d < m:
                t.px(x, y, R(LIMA, 5 - 2.4 * (d / m) + (h2(int(x * 0.5), int(y * 0.5), 9730) - 0.5) * 2))
            elif d < m + 4 and q > 0.62:
                t.px(x, y, R(LIMA, 4))
            elif m + 3.4 < d < m + 5.4 and q > 0.3:
                t.px(x, y, R(LIMA, 6))
    t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3)); return t


def pantalla_onda(fr, n=16, vivo=True, r=CELESTE):
    """Una línea que late, como la de un hospital, y unos datos debajo."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (5, 12, 18, 255))
    for x in range(1, 31):
        for y in range(1, 31):
            if x % 6 == 0 or y % 6 == 0:
                t.px(x, y, R(r, 0.7))
    if vivo:
        yo = 13
        for x in range(1, 31):
            k = (x - 4) % 13; v = {4: -2, 5: -9, 6: 6, 7: 2, 9: -2}.get(k, 0); y = 13 + v; edad = (fr / n * 30 - x) % 30 / 30; c = R(r, 6.6 - 5 * edad)
            for q in range(min(yo, y), max(yo, y) + 1):
                t.px(x, q, c)
            yo = y
        for i in range(3):
            w = 6 + int(8 * h2(i, fr // 4, 9735)); t.rect(3, 22 + i * 3, 3 + w, 23 + i * 3, R(r, 3 + i)); t.rect(22, 22 + i * 3, 28, 23 + i * 3, R(LIMA, 4 if (fr // 4 + i) % 3 else 2))
    t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3)); return t


def pantalla_mapa(fr, n=12):
    """Un mapa con los focos marcados, parpadeando."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (8, 12, 16, 255)); k = ruido(32, 32, 4, 4, 812)
    for y in range(1, 31):
        for x in range(1, 31):
            if k[y, x] > 0.52:
                t.px(x, y, (34, 58, 66, 255) if k[y, x] < 0.62 else (46, 78, 86, 255))
            elif abs(k[y, x] - 0.52) < 0.02:
                t.px(x, y, (70, 120, 130, 255))
    for i, (cx, cy) in enumerate(((9, 11), (21, 8), (18, 22))):
        r = (fr / n * 6 + i * 2) % 6
        for y in range(1, 31):
            for x in range(1, 31):
                d = math.hypot(x - cx, y - cy)
                if d < 1.6:
                    t.px(x, y, R(ROJO, 5))
                elif abs(d - r - 1) < 0.6:
                    t.px(x, y, R(ROJO, 4 - r * 0.4))
    t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3)); return t


def consola(cual, fr=0):
    if cual == 0:
        t = pantalla_onda(fr, 16, True, LIMA)
    else:
        r = AMARILLO if cual == 1 else ROJO; t = Tex(32, 32); t.rect(0, 0, 31, 31, (26, 20, 4, 255) if cual == 1 else (34, 5, 6, 255) if fr % 2 == 0 else (90, 10, 10, 255))
        for y in range(5, 26):      # el triángulo de aviso
            m = (y - 4) * 0.55
            for x in range(32):
                d = abs(x - 15.5)
                if d < m and (d > m - 2 or y > 23):
                    t.px(x, y, R(r, 5))
        t.rect(15, 12, 16, 18, R(r, 6)); t.rect(15, 20, 16, 21, R(r, 6))
        t.border(0, 0, 31, 31, R(ACERO, 5), R(ACERO, 3))
    return t


def cristal():
    """Cristal: apenas se ve, con el canto y un par de reflejos."""
    t = Tex(); t.rect(0, 0, 15, 15, (186, 232, 238, 34))
    for i in range(16):
        for a, k in ((3, 70), (4, 46), (11, 50)):
            y = (a + i) % 16
            if 2 < i < 13:
                t.px(i, 15 - y, (232, 252, 255, k))
    t.border(0, 0, 15, 15, (216, 244, 248, 120), (150, 196, 206, 110)); return t


def liquido():
    """Blanca y gris: el color se lo pone el juego."""
    t = Tex(); k = ruido(16, 16, 3, 3, 822)
    for y in range(16):
        for x in range(16):
            g = int(196 + 59 * k[y, x]); t.px(x, y, (g, g, g, 196))
    return t


def capside():
    """La cáscara del virus, en gris: la tiñe la cepa."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d, n = grietas(31, x, y, 4); g = 150 + 80 * azar(31, n, 2) - (70 if d < 0.7 else 0); t.px(x, y, (int(g), int(g), int(g), 255))
    return t


def carne_tex(w, seed, c, extra=None, alfa=255):
    t = Tex(w, w)
    for y in range(w):
        for x in range(w):
            col = fibra(seed, x, y, w, w, c); a = alfa
            if extra:
                col, a = extra(x, y, col)
            t.px(x, y, (*[int(max(0, min(255, k))) for k in col], int(a)))
    return t


def biomasa(seed, fr=0, n=8):
    """El suelo de carne: bultos redondos apretados unos contra otros, venas entre ellos que laten y alguna burbuja de pus."""
    w = 16; t = Tex(w, w); la = 0.5 + 0.5 * math.sin(fr / n * 2 * math.pi)
    cs = [(h2(i, 1, seed) * w, h2(i, 2, seed) * w, i) for i in range(9)]
    for y in range(w):
        for x in range(w):
            ds = sorted((math.hypot(min(abs(x + 0.5 - a), w - abs(x + 0.5 - a)), min(abs(y + 0.5 - b), w - abs(y + 0.5 - b))), i) for a, b, i in cs); d, i = ds[0]; borde = ds[1][0] - d
            k = min(1, borde / 3.4); col = mezcla(CARNE['oscuro'], CARNE['medio'], 0.25 + 0.75 * k) if k < 0.75 else mezcla(CARNE['medio'], CARNE['claro'], (k - 0.75) * 2.2 + 0.15 * h2(x, y, seed + 5))
            if borde < 0.9:
                col = mezcla((58, 10, 34), (96, 128, 24), (0.30 + 0.35 * la) if h2(i, 4, seed) > 0.45 else 0)
            if h2(i, 9, seed) > 0.86 and d < 2.2:
                col = mezcla(CARNE['pus_h'], CARNE['pus_l'], max(0, 1 - d / 2.2) * (0.55 + 0.35 * la))
            elif d < 1.1 and k > 0.7:
                col = mezcla(col, (255, 196, 180), 0.28)
            t.px(x, y, (*[int(q) for q in col], 255))
    return t


def madera(arriba=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            if arriba:
                d = math.hypot(x - 7.5, y - 7.5); col = mezcla((58, 26, 24), (112, 62, 46), 0.5 + 0.5 * math.sin(d * 2.1 + h2(x // 3, y // 3, 9751) * 2)) if d < 6.8 else fibra(9750, x, y, 16, 16, CARNE)
                if d < 2:
                    col = mezcla(CARNE['pus_h'], CARNE['pus'], 1 - d / 2)
            else:
                col = mezcla((38, 18, 18), (96, 52, 42), 0.35 + 0.45 * h2(x, y // 5, 9752) + (0.2 if x % 5 == 2 else 0)); s = 8 + 5 * math.sin(y * 0.42 + 0.6); s2 = 5 + 4 * math.sin(y * 0.39 + 3.4)
                for q in (s, s2):
                    if abs(x - q) < 1.4:
                        col = mezcla(CARNE['medio'], CARNE['claro'], 0.8 - abs(x - q) * 0.5)
            t.px(x, y, (*[int(q) for q in col], 255))
    return t


def venas(seed):
    """Las venas que se arrastran por el suelo: ramas que salen del centro, y casi todo hueco."""
    t = Tex(); rng = np.random.RandomState(seed)
    def rama(x, y, a, g, largo):
        for i in range(int(largo)):
            a += (rng.rand() - 0.5) * 0.75; x += math.cos(a) * 0.8; y += math.sin(a) * 0.8
            if not (0 <= x < 16 and 0 <= y < 16):
                return
            r = g * (1 - i / largo * 0.7)
            for yy in range(int(y - 2), int(y + 3)):
                for xx in range(int(x - 2), int(x + 3)):
                    if 0 <= xx < 16 and 0 <= yy < 16 and math.hypot(xx + 0.5 - x, yy + 0.5 - y) < r:
                        t.px(xx, yy, (*[int(q) for q in mezcla(CARNE['medio'], CARNE['claro'], 0.9 - math.hypot(xx + 0.2 - x, yy + 0.2 - y) / max(0.6, r) * 0.9)], 255))
            if rng.rand() < 0.10 and g > 0.9:
                rama(x, y, a + (1 if rng.rand() < 0.5 else -1) * 0.95, g * 0.7, largo * 0.6)
    for i in range(6):
        rama(8, 8, i * math.pi / 3 + rng.rand() * 0.7, 1.25, 15)
    b = t.copy()
    for y in range(16):       # el borde oscuro, para que no parezca pintado
        for x in range(16):
            if t.get(x, y)[3] == 0 and y and t.get(x, y - 1)[3]:
                b.px(x, y, (36, 8, 20, 255))
            elif t.get(x, y)[3] and h2(x, y, seed) > 0.93:
                b.px(x, y, (*CARNE['pus'], 255))
    return b


def membrana():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d, n = grietas(77, x, y, 6); k = azar(77, n, 3)
            if d < 0.7:
                t.px(x, y, (128, 26, 48, 255))
            else:
                c = mezcla((150, 44, 56), (214, 118, 96), 0.25 + 0.6 * min(1, d / 2.6)); t.px(x, y, (*[int(q) for q in c], int(150 + 50 * k)))
    return t


def pus_t(saco=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = min(1, math.hypot(x - 7.5, y - 7.5) / 9.5); d, n = grietas(91 if saco else 90, x, y, 5)
            c = mezcla(CARNE['pus_l'], CARNE['pus'], min(1, f * 1.6)) if f < 0.55 else mezcla(CARNE['pus'], CARNE['pus_h'], (f - 0.55) * 2)
            if saco:
                c = mezcla(c, (190, 92, 70), 0.42)
            if d < 0.6:
                c = mezcla(c, (110, 22, 44), 0.75)
            t.px(x, y, (*[int(q) for q in c], 255))
    return t


def pared():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(LOSA, 6 + (h2(x // 3, y // 2, 9760) > 0.8) * 0.6 - (h2(x, y, 9761) > 0.95)))
    for y in (0, 8):
        t.hline(0, 15, y, R(LOSA, 7)); t.hline(0, 15, (y + 15) % 16, R(LOSA, 3))
    t.vline(0, 0, 7, R(LOSA, 7)); t.vline(15, 0, 7, R(LOSA, 3)); t.vline(8, 8, 15, R(LOSA, 7)); t.vline(7, 8, 15, R(LOSA, 3))
    return t


def suelo():
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = (x < 8) == (y < 8); t.px(x, y, R(LOSA, (4.4 if a else 2.6) + (h2(x, y, 9763) - 0.5) * 0.9))
    for q in (0, 8):
        t.hline(0, 15, q, R(LOSA, 3.4)); t.vline(q, 0, 15, R(LOSA, 3.4))
    return t


def luz_t(fr=None):
    t = metal(LOSA, 3, 9765); k = None if fr is None else fr
    for y in range(2, 14):
        for x in range(1, 15):
            tubo_ = 3 <= y <= 5 or 10 <= y <= 12
            if fr is None:
                t.px(x, y, (255, 255, 250, 255) if tubo_ else (214, 232, 236, 255))
            else:
                t.px(x, y, (R(ROJO, 6 if tubo_ else 4) if fr == 0 else R(ROJO, 2 if tubo_ else 1)))
    t.border(1, 2, 14, 13, R(LOSA, 1), R(LOSA, 5)); return t


def contencion():
    t = Tex(); t.rect(0, 0, 15, 15, (150, 226, 236, 40)); t.border(0, 0, 15, 15, R(ACERO, 6), R(ACERO, 3))
    t.border(1, 1, 14, 14, (190, 240, 246, 96), (120, 190, 204, 96))
    for i in range(4, 12):
        t.px(i, 15 - i, (236, 254, 255, 110)); t.px(i + 1, 15 - i, (236, 254, 255, 70)); t.px(i - 2, 15 - i + 1, (236, 254, 255, 50))
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)):
        t.px(x, y, R(ACERO, 8))
    return t


def texturas():
    for t, n in ((metal(LOSA, 5, 9701), 'in_lisa'), (panel(), 'in_panel'), (metal(ACERO, 3, 9702), 'in_osc'), (metal(ACERO, 6, 9703), 'in_acero'), (metal(ACERO, 1, 9704, canto=False), 'in_grafito'), (brilla(R(LIMA, 5), R(LIMA, 4)), 'in_lima'), (brilla(R(LIMA, 1), R(LIMA, 0)), 'in_lima_no'),
                 (brilla(R(CELESTE, 5), R(CELESTE, 4)), 'in_cian'), (brilla(R(CELESTE, 1), R(CELESTE, 0)), 'in_cian_no'), (brilla(R(ROJO, 5), R(ROJO, 4)), 'in_rojo'), (brilla(R(ROJO, 2), R(ROJO, 1)), 'in_rojo_no'), (brilla(R(AMARILLO, 5), R(AMARILLO, 4)), 'in_ambar'), (ap.rejilla(), 'in_rejilla'),
                 (peligro(), 'in_peligro'), (bio(AMARILLO, ACERO, borde=(R(ACERO, 6), R(ACERO, 2))), 'in_bio'), (pantalla_virus(0, vivo=False), 'in_virus_no'), (pantalla_onda(0, vivo=False), 'in_onda_no'), (cristal(), 'in_cristal'), (liquido(), 'in_liquido'), (capside(), 'in_capside'),
                 (brilla((255, 255, 255, 255), (210, 210, 210, 255)), 'in_pincho'), (consola(1), 'in_consola_1'), (madera(), 'madera_infectada'), (madera(True), 'madera_infectada_arriba'), (membrana(), 'membrana'), (pus_t(), 'in_pus'), (pus_t(True), 'in_saco'),
                 (carne_tex(16, 9740, CARNE), 'in_carne'), (pared(), 'pared_laboratorio'), (suelo(), 'suelo_laboratorio'), (luz_t(), 'luz_laboratorio'), (contencion(), 'cristal_contencion')):
        save(t, n)
    for i in range(3):
        tira([biomasa(9770 + i * 20, f) for f in range(8)], 'biomasa' + ('' if i == 0 else f'_{i}'), 6, True); save(venas(41 + i), 'venas' + ('' if i == 0 else f'_{i}'))
    tira([pantalla_virus(i) for i in range(12)], 'in_virus', 3); tira([pantalla_onda(i) for i in range(16)], 'in_onda', 2); tira([pantalla_mapa(i) for i in range(12)], 'in_mapa', 3); tira([consola(0, i) for i in range(16)], 'in_consola_0', 2); tira([consola(2, i) for i in range(2)], 'in_consola_2', 8)
    tira([luz_t(i) for i in range(2)], 'luz_laboratorio_alarma', 10)
    t = metal(ACERO, 2, 9780)       # el teclado
    for y in (2, 5, 8, 11):
        for x in range(1, 15, 3):
            c = R(LIMA, 4) if (x + y) % 11 == 3 else R(ROJO, 4) if (x * y) % 13 == 5 else R(LOSA, 5); t.rect(x, y, x + 1, y + 1, c); t.hline(x, x + 1, y + 2, R(ACERO, 0))
    save(t, 'in_teclas')
    t = Tex()                       # una probeta: cristal, y dentro la muestra
    for y in range(16):
        for x in range(16):
            t.px(x, y, (206, 232, 238, 255) if y < 6 else R(LIMA, 5 - (x % 4 == 3) * 1.5 + (h2(x, y, 9781) > 0.85)))
    save(t, 'in_tubo')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ACERO, 1.6 + (y % 3 == 0) * 1.4 + (h2(x, y, 9782) > 0.9)))
    save(t, 'in_goma')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, (*[int(q) for q in mezcla(CARNE['hueso'], (120, 96, 74), 0.1 + 0.35 * h2(x, y // 3, 9783))], 255))
    save(t, 'in_hueso')
    cuero = ramp('#121212', '#1c1d1c', '#282a28', '#363936', '#464a45', '#585d56', '#6d736a'); t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(cuero, 3 + (h2(x // 2, y // 2, 9784) - 0.5) * 1.6 - (y > 12) + (y < 2)))
    save(t, 'in_cuero')
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); t.px(x, y, R(ACERO, 7 if 6 < d < 7.4 else 2 if d >= 7.4 else 3 + ((int(d * 1.1) % 2) * 2)))
    save(t, 'in_filtro'); save(brilla((60, 96, 60, 255), (28, 44, 34, 255)), 'in_visor')
    t = Tex(); t.rect(0, 0, 15, 15, R(ACERO, 5))
    for y in range(16):
        t.hline(0, 15, y, R(ACERO, 5 + (y % 4 == 0) * 2 - (y % 4 == 3)))
    save(t, 'in_aspas')


# ====================================================================== las máquinas
CHICO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, -2.4, 0], 'scale': [0.46] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.22] * 3}, 'fixed': {'translation': [0, -2, 0], 'scale': [0.42] * 3},
         'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.32] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.34] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.34] * 3}}
UNO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, 0, 0], 'scale': [0.62] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.25] * 3}, 'fixed': {'scale': [0.5] * 3},
       'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4] * 3}}


def mueve(dx, dy, dz, g=1.0):
    def f(f_, t, tex, rot=None, **k):
        return sv((f_[0] * g + dx, f_[1] * g + dy, f_[2] * g + dz), (t[0] * g + dx, t[1] * g + dy, t[2] * g + dz), tex, rot=(rot[0], rot[1], (rot[2][0] * g + dx, rot[2][1] * g + dy, rot[2][2] * g + dz)) if rot else None, **k)
    return f


def activa(nombre, cuerpo, rt='minecraft:cutout'):
    """El modelo parado y el encendido, y sus giros."""
    for c, n in ((False, ''), (True, '_activa')):
        modelo(nombre + n, cuerpo(c), rt=rt)
    estado(nombre, {'variants': {f'activa={str(a).lower()},facing={f}': B(nombre + ('_activa' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})


def pantalla(f, t, si, no, vivo, **k):
    return sv(f, t, '#osc', south=fc(si if vivo else no, **ENT, glow=vivo), **k)


def virus(p):
    """Un virus con sus pinchos: la cáscara se tiñe del color de la cepa."""
    t = dict(tint=0); E = []
    def c(f, a, rot=None, tex='#capside'):
        e = p(f, a, tex, rot=rot)
        for k in e['faces'].values():
            k['tintindex'] = 0; k['neoforge_data'] = {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}
        E.append(e)
    r = 2.6
    for rot in (None, ('y', 45, (0, 0, 0)), ('x', 45, (0, 0, 0)), ('z', 45, (0, 0, 0))):
        c((-r, -r, -r), (r, r, r), rot)
    for eje, g in (('y', 0), ('y', 45), ('x', 45), ('z', 45), ('y', -45), ('z', -45), ('x', -45)):
        for a in range(3):
            if g and (eje, a) in (('y', 1), ('x', 0), ('z', 2)):
                continue
            for s in (-1, 1):
                f, q = [-0.35] * 3, [0.35] * 3; f[a], q[a] = (r, 5.2) if s > 0 else (-5.2, -r); c(tuple(f), tuple(q), (eje, g, (0, 0, 0)) if g else None, '#pincho')
                f, q = [-0.8] * 3, [0.8] * 3; f[a], q[a] = (4.8, 6) if s > 0 else (-6, -4.8); c(tuple(f), tuple(q), (eje, g, (0, 0, 0)) if g else None, '#pincho')
    return E


def build_microscopio():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        for x in (-6.6, 4.8):
            for z in (-6.6, 4.8):
                a(sv((x, 0, z), (x + 1.8, 0.8, z + 1.8), '#goma'))
        a(sv((-7, 0.8, -7), (7, 2.6, 7), '#osc')); a(sv((-6.6, 2.6, -6.6), (6.6, 3.2, 6.6), '#lisa')); a(sv((-5.6, 1.2, 6.9), (5.6, 2.2, 7.15), '#lima' if v else '#lima_no', brillo=b))
        # la pantalla, en su pie
        a(sv((-5.2, 3.2, -4.6), (-2.6, 5, -3.2), '#osc')); a(sv((-6.9, 4.6, -4.6), (0.3, 12.2, -2.9), '#osc')); a(pantalla((-6.4, 5.1, -3.2), (-0.2, 11.7, -2.6), '#virus', '#virus_no', v)); a(sv((-6.4, 5, -5.6), (-0.2, 11, -4.6), '#rejilla'))
        a(sv((-6.2, 3.2, 0.6), (0, 3.9, 5.4), '#osc', up=fc('#teclas', **ENT)))
        # el pie del microscopio, la columna y el brazo
        a(sv((1.4, 3.2, -5.4), (6.4, 4.2, 5), '#osc')); a(sv((2.6, 4.2, -5), (5.4, 13, -2.6), '#lisa')); a(sv((2.2, 10.8, -5.2), (5.8, 13.6, 2.2), '#lisa')); a(sv((2.8, 13.6, -4.4), (5.2, 14, 1.4), '#acero'))
        for s in (2.1, 5.4):
            E.extend(oct_x(sv, 1.2, s, s + 0.6, '#osc', c=(6.4, -3.8)))
        # el ocular, inclinado hacia quien mira
        a(sv((3, 12.6, 1), (5, 17.4, 3), '#osc', rot=('x', 22.5, (4, 12.6, 2)))); a(sv((2.7, 17, 0.7), (5.3, 18.2, 3.3), '#goma', rot=('x', 22.5, (4, 12.6, 2))))
        # el revólver con sus tres objetivos, y la platina con el portaobjetos
        E.extend(oct_y(sv, 1.7, 9.4, 10.8, '#acero', c=(4, 0.4)))
        for x, z, y in ((4, 0.4, 7.4), (3, -0.8, 8.4), (5, -0.8, 8.4)):
            a(sv((x - 0.5, y, z - 0.5), (x + 0.5, 9.4, z + 0.5), '#osc')); a(sv((x - 0.35, y - 0.4, z - 0.35), (x + 0.35, y, z + 0.35), '#cian' if v else '#cian_no', brillo=b))
        a(sv((1.6, 5.8, -2.6), (6.4, 6.5, 3), '#osc')); a(sv((2.4, 6.5, -0.5), (5.6, 6.75, 1.3), '#cian' if v else '#acero', brillo=b)); a(sv((3.1, 4.2, -0.5), (4.9, 5.2, 1.3), '#ambar' if v else '#graf', brillo=b))
        # unas placas con cultivos
        for x, z in ((-4.8, -1), (-2, -1.2)):
            E.extend(oct_y(sv, 1.1, 3.2, 3.7, '#lima' if x < -3 else '#cian_no', c=(x, z)))
        return E
    activa('microscopio', cuerpo); modelo('virus', virus(bv), particula='osc')
    modelo('microscopio_objeto', cuerpo(True), display=UNO); objeto('microscopio', {'parent': N + 'microscopio_objeto'})


def rotor(p):
    E = oct_y(p, 5.4, 0, 0.9, '#acero') + oct_y(p, 1.4, 0.9, 3, '#osc') + oct_y(p, 0.8, 3, 3.8, '#acero')
    for i in range(8):      # ocho probetas echadas hacia fuera
        g = i * 45; c, s = round(math.cos(math.radians(g)), 4), round(math.sin(math.radians(g)), 4); x, z = 3.9 * c, 3.9 * s
        E += [p((x - 0.65, 0.6, z - 0.65), (x + 0.65, 3.6, z + 0.65), '#tubo'), p((x - 0.8, 3.4, z - 0.8), (x + 0.8, 4.2, z + 0.8), '#rojo' if i % 2 else '#cian')]
    return E


def tapa_centri(p):
    return oct_y(p, 6.2, 0, 1.6, '#cristal') + oct_y(p, 5, 1.6, 2.4, '#cristal') + aro_y(p, 6.6, -0.3, 0.5, 0.7, '#acero') + [p((-1.4, 2.4, -0.4), (1.4, 3.2, 0.4), '#osc')]


def build_centrifugadora():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        for x in (-7.4, 5.4):
            for z in (-7.4, 5.4):
                a(sv((x, 0, z), (x + 2, 0.8, z + 2), '#goma'))
        a(sv((-8, 0.8, -8), (8, 2.4, 8), '#osc')); a(sv((-7.4, 2.4, -7.4), (7.4, 6.4, 7.4), '#lisa', east='#panel', west='#panel', north='#rejilla')); E.extend(marco(sv, (-7.8, 2, -7.8), (7.8, 7.2, 7.8), 1.2, '#osc'))
        # el tambor, hueco por dentro
        E.extend(aro_y(sv, 7.2, 6.4, 10.6, 1.0, '#lisa')); E.extend(aro_y(sv, 7.4, 9.8, 10.8, 1.2, '#acero')); E.extend(oct_y(sv, 6.4, 6.4, 6.7, '#graf')); E.extend(aro_y(sv, 7.25, 7.4, 8, 0.4, '#lima' if v else '#lima_no', brillo=b))
        # delante: la pantalla y los botones
        a(pantalla((-6, 3, 7.4), (0.6, 6.4, 7.8), '#onda', '#onda_no', v))
        for i, c in enumerate(('lima', 'ambar', 'rojo')):
            a(sv((1.8 + i * 1.6, 4.4, 7.4), (2.9 + i * 1.6, 5.5, 7.9), f'#{c}' if v and i == 0 or c == 'ambar' else f'#{c}_no' if c != 'ambar' else '#ambar', brillo=b if i == 0 else ()))
        a(sv((-1.6, 8.6, 7), (1.6, 10, 8), '#osc')); return E
    activa('centrifugadora', cuerpo); modelo('centrifugadora_rotor', rotor(sv)); modelo('centrifugadora_tapa', tapa_centri(sv), rt='minecraft:translucent')
    modelo('centrifugadora_objeto', cuerpo(True) + rotor(mueve(0, 6.8, 0)) + tapa_centri(mueve(0, 11, 0)), rt='minecraft:translucent', display=UNO); objeto('centrifugadora', {'parent': N + 'centrifugadora_objeto'})


def liquido_m(p, y0=0.0, y1=14.6):
    E = oct_y(p, 4.7, y0, y1, '#liquido')
    for e in E:
        for k in e['faces'].values():
            k['tintindex'] = 0
    return E


def aspas(p):
    E = [p((-0.4, 0, -0.4), (0.4, 15, 0.4), '#acero')]
    for y, g in ((2, 0), (6.4, 45), (10.8, 0)):
        E += [p((-3.6, y, -0.25), (3.6, y + 1.6, 0.25), '#aspas', rot=('y', g, (0, 0, 0)) if g else None), p((-0.25, y, -3.6), (0.25, y + 1.6, 3.6), '#aspas', rot=('y', g, (0, 0, 0)) if g else None)]
    return E


def build_biorreactor():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-8, 0, -8), (8, 1.6, 8), '#osc')); a(sv((-7.2, 1.6, -7.2), (7.2, 7.4, 7.2), '#lisa', east='#panel', west='#panel', north='#rejilla')); E.extend(marco(sv, (-7.8, 1, -7.8), (7.8, 8.2, 7.8), 1.4, '#osc'))
        a(pantalla((-5.8, 2.6, 7.2), (0.8, 7, 7.7), '#onda', '#onda_no', v)); a(sv((1.8, 2.6, 7.2), (5.8, 4.6, 7.7), '#osc', south=fc('#teclas', uv=[0, 0, 16, 8])))
        for i, c in enumerate(('#lima' if v else '#lima_no', '#ambar', '#rojo_no')):
            a(sv((2 + i * 1.4, 5.4, 7.2), (3 + i * 1.4, 6.4, 7.8), c, brillo=b if i == 0 else ()))
        # los aros del tanque, las columnas y la tapa
        E.extend(aro_y(sv, 6.6, 8.2, 9.6, 1.4, '#acero')); E.extend(aro_y(sv, 6.2, 16.2, 16.9, 0.7, '#acero')); E.extend(aro_y(sv, 6.6, 23.8, 25.2, 1.4, '#acero')); E.extend(aro_y(sv, 6.75, 8.7, 9.2, 0.3, '#cian' if v else '#cian_no', brillo=b)); E.extend(aro_y(sv, 6.75, 24.2, 24.7, 0.3, '#cian' if v else '#cian_no', brillo=b))
        for x in (-1, 1):
            a(sv((x * 7 - 0.7, 8.2, -7.2), (x * 7 + 0.7, 27, -5.8), '#osc')); a(sv((x * 7 - 0.4, 8.2, 5.8), (x * 7 + 0.4, 25, 6.6), '#acero'))
        E.extend(oct_y(sv, 7.2, 25.2, 27.4, '#lisa')); E.extend(oct_y(sv, 5.4, 27.4, 29, '#osc')); E.extend(oct_y(sv, 2.4, 29, 31, '#acero')); a(sv((-7.6, 26, -7.6), (7.6, 27, -4.6), '#osc'))
        # los tubos de atrás, y una válvula
        for x in (-4, 0, 4):
            a(sv((x - 0.8, 7.4, -7.6), (x + 0.8, 26, -6.2), '#acero'))
        E.extend(oct_x(sv, 1.3, 7.2, 8, '#rojo_no', c=(12, 0))); a(sv((5.8, 11.6, -0.4), (7.4, 12.4, 0.4), '#acero')); a(sv((-3.4, 27.4, 3.4), (3.4, 28.4, 6.4), '#peligro')); return E
    activa('biorreactor', cuerpo); modelo('biorreactor_liquido', liquido_m(sv), rt='minecraft:translucent'); modelo('biorreactor_aspas', aspas(sv)); vaso = lambda p: aro_y(p, 5.6, 0, 14.4, 0.3, '#cristal'); modelo('biorreactor_cristal', vaso(sv), rt='minecraft:translucent')
    liq = lambda p: [dict(e, faces={k: {a: b for a, b in f.items() if a != 'tintindex'} | {'texture': '#cian'} for k, f in e['faces'].items()}) for e in liquido_m(p, 0, 12)]
    modelo('biorreactor_objeto', cuerpo(True) + liq(mueve(0, 9.4, 0)) + vaso(mueve(0, 9.4, 0)), rt='minecraft:translucent', display=CHICO); objeto('biorreactor', {'parent': N + 'biorreactor_objeto'})


def cabezal(p):
    """La cabeza del difusor: cuatro bocas que dan vueltas."""
    E = oct_y(p, 3.4, 0, 1.4, '#osc') + oct_y(p, 2.6, 1.4, 4, '#lisa') + oct_y(p, 3, 4, 4.8, '#acero') + aro_y(p, 2.9, 2.2, 2.9, 0.4, '#cian', brillo='todo')
    for x, z in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        f = (min(x * 2.4, x * 6) - (0.9 if z else 0), 1.8, min(z * 2.4, z * 6) - (0.9 if x else 0)); t = (max(x * 2.4, x * 6) + (0.9 if z else 0), 3.6, max(z * 2.4, z * 6) + (0.9 if x else 0)); E.append(p(f, t, '#acero'))
        f = (min(x * 5.6, x * 7.4) - (1.4 if z else 0), 1.3, min(z * 5.6, z * 7.4) - (1.4 if x else 0)); t = (max(x * 5.6, x * 7.4) + (1.4 if z else 0), 4.1, max(z * 5.6, z * 7.4) + (1.4 if x else 0)); E.append(p(f, t, '#osc'))
        f = (min(x * 7.3, x * 7.6) - (1 if z else 0), 1.7, min(z * 7.3, z * 7.6) - (1 if x else 0)); t = (max(x * 7.3, x * 7.6) + (1 if z else 0), 3.7, max(z * 7.3, z * 7.6) + (1 if x else 0)); E.append(p(f, t, '#cian', brillo='todo'))
    return E


def build_difusor():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-8, 0, -8), (8, 1.6, 8), '#osc')); a(sv((-7.2, 1.6, -7.2), (7.2, 6.4, 7.2), '#lisa', east='#panel', west='#panel', north='#rejilla')); E.extend(marco(sv, (-7.8, 1, -7.8), (7.8, 7.2, 7.8), 1.4, '#osc')); a(sv((-6.4, 7, -6.4), (6.4, 7.8, 6.4), '#rejilla'))
        a(pantalla((-5.6, 2.2, 7.2), (0.4, 6.2, 7.7), '#mapa', '#onda_no', v)); a(sv((1.6, 2.4, 7.2), (5.8, 6, 7.6), '#bio', south=fc('#bio', **ENT)))
        # la bomba, el depósito con la cura y la torre
        E.extend(oct_y(sv, 4.4, 7.8, 9.6, '#acero')); E.extend(oct_y(sv, 3.2, 9.6, 17.4, '#cian' if v else '#cian_no', brillo=b)); E.extend(aro_y(sv, 4.2, 9.6, 10.4, 1, '#osc')); E.extend(aro_y(sv, 4.2, 16.8, 18, 1.2, '#osc'))
        for x in (-1, 1):
            for z in (-1, 1):
                a(sv((x * 3.4 - 0.5, 9.6, z * 3.4 - 0.5), (x * 3.4 + 0.5, 26, z * 3.4 + 0.5), '#acero'))
        E.extend(oct_y(sv, 1.8, 18, 26, '#lisa')); E.extend(aro_y(sv, 2.6, 20, 20.8, 0.9, '#acero')); E.extend(aro_y(sv, 2.6, 23, 23.8, 0.9, '#acero')); E.extend(oct_y(sv, 4.6, 26, 27.2, '#osc'))
        a(sv((-7, 7.8, -7), (-4.6, 14, -4.6), '#rojo_no')); a(sv((-6.6, 14, -6.6), (-5, 15, -5), '#acero')); a(sv((-5.4, 14.2, -5.4), (-3, 14.8, -4.8), '#goma')); return E
    activa('difusor_cura', cuerpo); modelo('difusor_cabezal', cabezal(sv)); modelo('difusor_objeto', cuerpo(True) + [e for e in cabezal(mueve(0, 27.2, 0))], display={**CHICO, 'gui': {'rotation': [22, 40, 0], 'translation': [0, -3.6, 0], 'scale': [0.42] * 3}}); objeto('difusor_cura', {'parent': N + 'difusor_objeto'})


def build_arco():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-8, 0, -8), (8, 0.9, 8), '#osc', up=fc('#rejilla', **ENT)))
        for z in (-1, 1):
            a(sv((-8, 0.2, z * 7.4 - 0.6), (8, 1.05, z * 7.4 + 0.6), '#peligro'))
        for s in (-1, 1):
            m = lambda x0, x1: (min(s * x0, s * x1), max(s * x0, s * x1))
            for x0, x1, y0, y1, z, c in ((8, 13.4, 0, 2, 5.4, '#osc'), (8.6, 12.8, 2, 32, 4.4, '#lisa'), (12.4, 13.2, 2, 32, 3, '#panel')):
                q = m(x0, x1); a(sv((q[0], y0, -z), (q[1], y1, z), c))
            for z in (-1, 1):
                q = m(8.3, 9.3); a(sv((q[0], 2, z * 4 - 0.6), (q[1], 32, z * 4 + 0.6), '#acero'))
            for y in (6, 14, 22, 30):       # las boquillas y las luces
                q = m(7.6, 8.7); a(sv((q[0], y - 0.9, -0.9), (q[1], y + 0.9, 0.9), '#osc')); q = m(7.4, 7.7); a(sv((q[0], y - 0.5, -0.5), (q[1], y + 0.5, 0.5), '#cian' if v else '#cian_no', brillo=b))
            q = m(8.45, 8.7); a(sv((q[0], 3, 2.2), (q[1], 32, 2.9), '#cian' if v else '#lima', brillo='todo')); a(sv((q[0], 3, -2.9), (q[1], 32, -2.2), '#cian' if v else '#lima', brillo='todo'))
            q = m(9.4, 12); a(sv((q[0], 18, 4.4), (q[1], 21, 4.8), '#bio', south=fc('#bio', **ENT))); a(sv((q[0], 24, 4.4), (q[1], 28, 4.7), '#rejilla'))
        return E
    def dintel(p):
        E = [p((-13.4, 0, -5), (13.4, 1.2, 5), '#osc'), p((-12.8, 1.2, -4.4), (12.8, 6, 4.4), '#lisa'), p((-13.4, 6, -5), (13.4, 7, 5), '#osc'), p((-6.4, 1.6, 4.4), (6.4, 5.6, 4.9), '#peligro'), p((-6.4, 1.6, -4.9), (6.4, 5.6, -4.4), '#peligro')]
        for x in (-4.5, 0, 4.5):
            E += [p((x - 1, -1, -1), (x + 1, 0, 1), '#osc'), p((x - 0.6, -1.3, -0.6), (x + 0.6, -1, 0.6), '#cian', brillo='todo')]
        for x in (-1, 1):
            E += [p((x * 9.6 - 1.4, 2.2, 4.4), (x * 9.6 + 1.4, 5, 5), '#bio', south=fc('#bio', **ENT)), p((x * 11 - 1, 7, -1), (x * 11 + 1, 8.6, 1), '#ambar', brillo='todo')]
        return E
    activa('arco_descontaminacion', cuerpo); modelo('arco_dintel', dintel(sv)); alto = [e for e in cuerpo(True)]
    # de objeto cabe entero encogido a la mitad
    def medio(e, dy=0):
        k = json.loads(json.dumps(e)); 
        for l in ('from', 'to'):
            k[l] = [round(8 + (k[l][0] - 8) * 0.5, 3), round((k[l][1] + dy) * 0.5, 3), round(8 + (k[l][2] - 8) * 0.5, 3)]
        return k
    modelo('arco_objeto', [medio(e) for e in alto] + [medio(e, 32) for e in dintel(sv)], display={'gui': {'rotation': [20, 35, 0], 'translation': [0, -1.5, 0], 'scale': [0.78] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.4] * 3}, 'fixed': {'translation': [0, -1, 0], 'scale': [0.8] * 3},
                                                                                              'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.45] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.5] * 3}}); objeto('arco_descontaminacion', {'parent': N + 'arco_objeto'})


# ====================================================================== el laboratorio
def build_laboratorio():
    def consola_m(e):
        E = []; a = E.append
        a(sv((-7.6, 0, -6), (7.6, 1.4, 6), '#osc')); a(sv((-7, 1.4, -5.4), (7, 9, 4), '#lisa', south='#panel', east='#panel', west='#panel')); E.extend(marco(sv, (-7.6, 1, -6), (7.6, 9.8, 4.6), 1.2, '#osc'))
        # la mesa inclinada, con el botón bajo su tapa y el teclado
        a(sv((-7.6, 9, -5), (7.6, 10.6, 7), '#osc', rot=('x', 22.5, (0, 9.6, 6)), up='#osc')); a(sv((-6.8, 10.6, 0.6), (-0.6, 10.9, 5.6), '#osc', rot=('x', 22.5, (0, 9.6, 6)), up=fc('#teclas', **ENT)))
        a(sv((1.4, 10.6, 0.4), (6.6, 11.2, 5.6), '#peligro', rot=('x', 22.5, (0, 9.6, 6)))); a(sv((2.6, 11.2, 1.6), (5.4, 12.2 if e == 0 else 11.6, 4.4), '#rojo' if e in (1, 2) else '#rojo_no', rot=('x', 22.5, (0, 9.6, 6)), brillo='todo' if e in (1, 2) else ()))
        # la pantalla de atrás
        a(sv((-7, 12.6, -6.4), (7, 23, -4.8), '#osc')); c = f'#cons{e}' if e < 3 else '#onda_no'; a(sv((-6.2, 13.4, -4.9), (6.2, 22.2, -4.6), '#osc', south=fc(c, **ENT, glow=e < 3)))
        a(sv((-1.6, 9, -6.2), (1.6, 13, -5), '#acero')); l = ('#lima', '#ambar', '#rojo', '#rojo_no')[e]
        for x in (-6.4, 5.2):
            a(sv((x, 23, -6), (x + 1.2, 24.2, -5), l, brillo='todo' if e < 3 else ()))
        return E
    for e in range(4):
        modelo(f'consola_contencion_{e}', consola_m(e))
    estado('consola_contencion', {'variants': {f'estado={e},facing={f}': B(f'consola_contencion_{e}', y=g) for e in range(4) for f, g in GIRO.items()}}); modelo('consola_objeto', consola_m(0), display=CHICO); objeto('consola_contencion', {'parent': N + 'consola_objeto'})
    for i, (si) in enumerate(('#onda', '#mapa', '#virus')):
        E = [sv((-7.4, 1, -8), (7.4, 15, -6), '#osc'), sv((-6.6, 1.8, -6.2), (6.6, 14.2, -5.7), '#osc', south=fc(si, **ENT, glow=True))] + [sv((-7.6, y - 0.7, -8), (7.6, y + 0.7, -5.4), '#acero') for y in (1.2, 14.8)] + [sv((5.4, 0.8, -5.8), (6.2, 1.6, -5.2), '#lima', brillo='todo')]
        modelo(f'pantalla_laboratorio_{i}', E)
    estado('pantalla_laboratorio', {'variants': {f'facing={f}': [B(f'pantalla_laboratorio_{i}', y=g) for i in range(3)] for f, g in GIRO.items()}}); objeto('pantalla_laboratorio', {'parent': N + 'pantalla_laboratorio_2', 'display': {'gui': {'rotation': [16, 24, 0], 'translation': [2.6, 0, 0], 'scale': [0.72] * 3}}})
    E = [sv((-7, 1, -8), (7, 15, -7.3), '#bio', south=fc('#bio', **ENT), north=fc('#osc', **ENT)), *[sv((x, y, -7.4), (x + 1, y + 1, -7.0), '#acero') for x in (-6.6, 5.6) for y in (1.4, 13.6)]]
    modelo('cartel_biologico', E); estado('cartel_biologico', {'variants': {f'facing={f}': B('cartel_biologico', y=g) for f, g in GIRO.items()}}); save(bio(AMARILLO, ACERO, 32, 14.5, (R(ACERO, 6), R(ACERO, 2))), 'cartel_biologico', 'item'); objeto('cartel_biologico', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_infeccion:item/cartel_biologico'}})
    def json_(n, d):
        json.dump(d, open(f'{px.OUT}/models/block/{n}.json', 'w'), indent=2)
    for n in ('pared_laboratorio', 'suelo_laboratorio'):
        json_(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': N + n}}); estado(n, {'variants': {'': B(n)}}); objeto(n, {'parent': N + n})
    for n in ('luz_laboratorio', 'luz_laboratorio_alarma'):
        json_(n, {'parent': 'minecraft:block/block', 'textures': {'t': N + n, 'particle': N + n}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#t', 'cullface': f, 'neoforge_data': {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]})
    estado('luz_laboratorio', {'variants': {'alarma=false': B('luz_laboratorio'), 'alarma=true': B('luz_laboratorio_alarma')}}); objeto('luz_laboratorio', {'parent': N + 'luz_laboratorio'})
    json_('cristal_contencion', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': N + 'cristal_contencion'}}); estado('cristal_contencion', {'variants': {'': B('cristal_contencion')}}); objeto('cristal_contencion', {'parent': N + 'cristal_contencion'})


# ====================================================================== la infección
def build_infeccion():
    def json_(n, d):
        json.dump(d, open(f'{px.OUT}/models/block/{n}.json', 'w'), indent=2)
    vs = []
    for i in range(3):
        n = 'biomasa' + ('' if i == 0 else f'_{i}'); json_(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': N + n}}); vs += [B(n, y=g) for g in (0, 90, 180, 270)]
    # con unos bultos que asoman, de vez en cuando
    E = [sv((-8, 0, -8), (8, 16, 8), '#biomasa')] + oct_y(sv, 3.2, 16, 17.2, '#biomasa', c=(-2, 1)) + oct_y(sv, 2, 17.2, 17.8, '#biomasa', c=(-2, 1)) + oct_y(sv, 2, 16, 16.8, '#biomasa', c=(4, -4))
    modelo('biomasa_bultos', E, particula='biomasa'); vs += [B('biomasa_bultos', y=g) for g in (0, 180)]
    estado('biomasa', {'variants': {'': vs}}); objeto('biomasa', {'parent': N + 'biomasa'})
    json_('madera_infectada', {'parent': 'minecraft:block/cube_column', 'textures': {'end': N + 'madera_infectada_arriba', 'side': N + 'madera_infectada'}}); estado('madera_infectada', {'variants': {'axis=y': B('madera_infectada'), 'axis=x': B('madera_infectada', x=90, y=90), 'axis=z': B('madera_infectada', x=90)}}); objeto('madera_infectada', {'parent': N + 'madera_infectada'})
    json_('membrana', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': N + 'membrana'}}); estado('membrana', {'variants': {'': B('membrana')}}); objeto('membrana', {'parent': N + 'membrana'})
    vs = []
    for i in range(3):      # las venas: el dibujo pegado al suelo, y dos que se levantan de verdad
        ap.T['venas'] = 'venas' + ('' if i == 0 else f'_{i}'); s = 1 if i != 1 else -1
        E = [sv((-8, 0.25, -8), (8, 0.3, 8), '#venas', sin=('north', 'south', 'east', 'west', 'down'), up=fc('#venas', **ENT)), sv((-6, -0.4, s * 2 - 0.7), (3, 1, s * 2 + 0.7), '#carne', rot=('y', 22.5, (0, 0, 0))), sv((0.6 * s - 0.6, -0.4, -6), (0.6 * s + 0.6, 0.8, 5), '#carne', rot=('y', -22.5 if i else 45, (0, 0, 0))),
             sv((-1.4, 0, -1.4), (1.4, 1.5, 1.4), '#carne', rot=('y', 45, (0, 0, 0)))]
        if i == 2:
            E += [sv((3, 0, -4), (5, 1.8, -2), '#pus', brillo='todo'), sv((-4.4, 0, 3), (-3, 1.2, 4.4), '#pus', brillo='todo')]
        modelo(f'venas_{i}', E, particula='carne'); vs += [B(f'venas_{i}', y=g) for g in (0, 90, 180, 270)]
    estado('venas', {'variants': {'': vs}}); objeto('venas', {'parent': 'minecraft:item/generated', 'textures': {'layer0': N + 'venas'}})
    def bolsa(c, r, y0, y1, tex, brillo=()):
        x, z = c; h = y1 - y0; return oct_y(sv, r, y0 + h * 0.12, y1 - h * 0.18, tex, c=c, brillo=brillo) + oct_y(sv, r * 0.72, y1 - h * 0.18, y1, tex, c=c, brillo=brillo) + oct_y(sv, r * 1.15, 0, y0 + h * 0.18, '#carne', c=c)
    modelo('pustula_llena', bolsa((-1, 0.6), 4, 0, 8, '#pus', 'todo') + bolsa((4.4, -3.4), 2.2, 0, 4.6, '#pus', 'todo') + bolsa((3.6, 4.6), 1.8, 0, 3.4, '#pus', 'todo'), particula='pus')
    modelo('pustula_vacia', aro_y(sv, 4.6, 0, 2.2, 1.6, '#carne', c=(-1, 0.6)) + oct_y(sv, 3.2, 0, 0.6, '#biomasa', c=(-1, 0.6)) + aro_y(sv, 2.4, 0, 1.4, 1, '#carne', c=(4.4, -3.4)) + aro_y(sv, 2, 0, 1, 0.8, '#carne', c=(3.6, 4.6)), particula='carne')
    estado('pustula', {'variants': {f'llena={str(a).lower()}': [B('pustula_llena' if a else 'pustula_vacia', y=g) for g in (0, 90, 180, 270)] for a in (True, False)}}); objeto('pustula', {'parent': N + 'pustula_llena'})
    E = oct_y(sv, 5.6, 2, 10, '#saco', brillo='todo') + oct_y(sv, 4.2, 10, 12.6, '#saco', brillo='todo') + oct_y(sv, 2, 12.6, 14, '#carne') + oct_y(sv, 6.4, 0, 2.2, '#carne') + oct_y(sv, 4.6, 0.6, 2.4, '#carne')
    for g in (0, 45):       # las tiras de carne que lo sujetan
        for f, t in (((-5.9, 1, -0.7), (-5.2, 11, 0.7)), ((5.2, 1, -0.7), (5.9, 11, 0.7)), ((-0.7, 1, -5.9), (0.7, 11, -5.2)), ((-0.7, 1, 5.2), (0.7, 11, 5.9))):
            E.append(sv(f, t, '#carne', rot=('y', g, (0, 0, 0)) if g else None))
    modelo('saco', E, particula='saco'); estado('saco', {'variants': {'': [B('saco', y=g) for g in (0, 90, 180, 270)]}}); objeto('saco', {'parent': N + 'saco'})
    for n in ('tentaculo', 'corazon_mutante'):
        json_(n, {'textures': {'particle': N + 'in_carne'}}); 
    estado('tentaculo', {'variants': {'': B('tentaculo')}}); estado('corazon_mutante', {'variants': {f'dormido={a}': B('corazon_mutante') for a in ('true', 'false')}})


# ====================================================================== lo de la mano
MANO = {'firstperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 2.2, 1], 'scale': [0.62] * 3}, 'firstperson_lefthand': {'rotation': [0, 180, 0], 'translation': [0, 2.2, 1], 'scale': [0.62] * 3}, 'thirdperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 1.5, 0.6], 'scale': [0.72] * 3},
        'thirdperson_lefthand': {'rotation': [0, 180, 0], 'translation': [0, 1.5, 0.6], 'scale': [0.72] * 3}, 'gui': {'rotation': [14, -58, 0], 'translation': [0.4, 0, 0], 'scale': [0.8] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.5] * 3}, 'fixed': {'rotation': [0, 90, 0], 'scale': [0.8] * 3}}


def item3d(nombre, E, display, rt='minecraft:cutout'):
    """Un objeto con volumen: el modelo va con los de bloque y el del objeto lo hereda."""
    modelo('mano_' + nombre, E, rt=rt, display=display); objeto(nombre, {'parent': N + 'mano_' + nombre})


def build_mano():
    # el pulverizador: dos bombonas con cura, el gatillo y una lanza con su boquilla
    E = [sv((-1.2, 1.5, -5.4), (1.2, 7.2, -3), '#cuero', rot=('x', 22.5, (0, 7, -4))), sv((-1.6, 6.6, -7), (1.6, 9.8, 4), '#lisa'), sv((-1.9, 7.2, -6.2), (1.9, 9.2, -2), '#osc'), sv((-0.5, 4.6, -2.4), (0.5, 6.6, -1.8), '#rojo_no')]
    E += [sv((-0.4, 4.2, -3), (0.4, 4.8, 0.6), '#osc'), sv((-0.4, 4.6, 0.2), (0.4, 6.8, 0.8), '#osc')]
    for x in (-2.7, 2.7):
        E += [sv((x - 1.3, 7.2, -4.4), (x + 1.3, 11.2, 2), '#cian', brillo='todo'), sv((x - 1.6, 6.9, -5.2), (x + 1.6, 11.5, -4.2), '#acero'), sv((x - 1.6, 6.9, 1.6), (x + 1.6, 11.5, 2.6), '#acero'), sv((x - 1.5, 6.9, -1.7), (x + 1.5, 11.4, -0.9), '#acero')]
    E += [sv((-0.9, 7.4, 4), (0.9, 9.2, 12), '#acero'), sv((-1.4, 6.9, 6), (1.4, 9.7, 7), '#osc'), sv((-1.4, 6.9, 9), (1.4, 9.7, 10), '#osc'), sv((-1.9, 6.4, 12), (1.9, 10.2, 13.4), '#osc'), sv((-1.4, 6.9, 13.4), (1.4, 9.7, 13.8), '#cian', brillo='todo')]
    E += [sv((-1.2, 9.8, -5.6), (1.2, 11, -2), '#osc', north=fc('#onda', **ENT, glow=True)), sv((-1.5, 5.6, 6.4), (1.5, 7.2, 9.6), '#cuero')]
    item3d('pulverizador_cura', E, MANO)
    # el escáner: una tableta con antena y pantalla hacia quien la lleva
    E = [sv((-4, 3, -1), (4, 14, 1), '#lisa'), sv((-3.4, 6.2, -1.25), (3.4, 13.2, -0.9), '#osc', north=fc('#mapa', **ENT, glow=True)), sv((-3.2, 3.6, -1.3), (3.2, 5.8, -0.9), '#osc', north=fc('#teclas', uv=[0, 0, 16, 6])), sv((-4.4, 2.6, -1.2), (-3.4, 14.4, 1.2), '#goma'), sv((3.4, 2.6, -1.2), (4.4, 14.4, 1.2), '#goma')]
    E += [sv((-1.2, -2, -0.9), (1.2, 3, 0.9), '#cuero'), sv((-2.6, 14, -0.7), (2.6, 15.2, 0.7), '#osc'), sv((-2.2, 15.2, -0.4), (-1.4, 17.4, 0.4), '#acero'), sv((-2.5, 17.2, -0.7), (-1.1, 18.4, 0.7), '#lima', brillo='todo'), sv((0.4, 15.2, -0.5), (2.2, 16, 0.5), '#rojo', brillo='todo'), sv((-2, 8, 0.9), (2, 12, 1.4), '#bio', south=fc('#bio', **ENT))]
    item3d('escaner_biologico', E, {'firstperson_righthand': {'rotation': [8, 172, 0], 'translation': [-1.5, 3.4, 2], 'scale': [0.6] * 3}, 'firstperson_lefthand': {'rotation': [8, 188, 0], 'translation': [-1.5, 3.4, 2], 'scale': [0.6] * 3}, 'thirdperson_righthand': {'rotation': [-20, 180, 0], 'translation': [0, 3, 1.5], 'scale': [0.6] * 3},
                                    'thirdperson_lefthand': {'rotation': [-20, 180, 0], 'translation': [0, 3, 1.5], 'scale': [0.6] * 3}, 'gui': {'rotation': [10, 205, -8], 'translation': [0, 0, 0], 'scale': [0.78] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.42] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.8] * 3}})
    # la máscara: la cabeza ocupa de 1,6 a 14,4 y la cara mira al norte (en sv, hacia -z)
    E = [sv((-5.2, 2.2, -7.6), (5.2, 11.4, -6.4), '#cuero'), sv((-6.9, 2.4, -6.9), (-6.3, 11, 0), '#cuero'), sv((6.3, 2.4, -6.9), (6.9, 11, 0), '#cuero'), sv((-6.6, 1.2, -6.6), (6.6, 2.4, -1), '#cuero'), sv((-3.4, 1.8, -9.6), (3.4, 6.4, -7.4), '#cuero')]
    for x in (-1, 1):       # los ojos y los filtros
        E += [e for e in aro_z(lambda f, t, tex, rot=None, **k: sv((f[0] + x * 2.9, f[1] + 9.4, f[2]), (t[0] + x * 2.9, t[1] + 9.4, t[2]), tex, rot=(rot[0], rot[1], (x * 2.9, 9.4, 0)) if rot else None, **k), 2.7, -8.6, -7.4, 0.7, '#acero')]
        E += [sv((x * 2.9 - 1.9, 7.5, -8.1), (x * 2.9 + 1.9, 11.3, -7.5), '#visor', north=fc('#visor', **ENT))]
        q = sorted((x * 3.2, x * 6.2)); E += [sv((q[0], 1.4, -10.2), (q[1], 5.6, -7.6), '#osc')]; E += oct_x(sv, 2.5, *sorted((x * 6.2, x * 8.2)), '#filtro', c=(3.4, -8.8)); E += oct_x(sv, 2.1, *sorted((x * 8.2, x * 8.6)), '#lima_no', c=(3.4, -8.8))
    E += [sv((-1.6, 2.6, -11), (1.6, 5.4, -9.6), '#filtro', north=fc('#filtro', **ENT)), sv((-7, 8.4, -0.6), (7, 9.8, 7), '#goma', sin=('north',)), sv((-7, 4.2, -0.6), (7, 5.4, 7), '#goma', sin=('north',)), sv((-1, 11, -7), (1, 14.9, -6), '#goma'), sv((-1, 14.3, -6.4), (1, 14.9, 7), '#goma'), sv((-1, 8.4, 6.3), (1, 14.9, 7), '#goma')]
    item3d('mascara_gas', E, {'head': {}, 'gui': {'rotation': [14, 210, 0], 'translation': [0, 0, 0], 'scale': [0.86] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.5] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.9] * 3}, 'thirdperson_righthand': {'rotation': [70, 0, 0], 'translation': [0, 3, 0], 'scale': [0.5] * 3},
                              'firstperson_righthand': {'rotation': [0, 130, 0], 'translation': [1, 3, 0], 'scale': [0.55] * 3}})
    # el brazo mutante: envuelve la mano, con una garra enorme
    E = [sv((-3, 0, -4), (3, 7, 3), '#carne'), sv((-3.8, 4, -4.8), (3.8, 11, 3.8), '#biomasa'), sv((-4.4, 9.6, -4.4), (4.4, 14, 4.4), '#carne'), sv((-5, 5, -2), (-3.4, 9, 2), '#pus', brillo='todo'), sv((3.2, 8, -3), (4.8, 11, 0), '#pus', brillo='todo'), sv((-1.4, 6, 3.4), (1.6, 9, 4.8), '#pus', brillo='todo')]
    for x, z, g in ((-3.4, -3, 22.5), (0, -3.8, 0), (3.4, -3, -22.5)):
        E += [sv((x - 0.9, 13, z - 0.9), (x + 0.9, 18, z + 0.9), '#hueso', rot=('z', g / 2 if abs(g) == 45 else g, (x, 13, z)) if g else None), sv((x - 0.5, 18, z - 0.5), (x + 0.5, 22, z + 0.5), '#graf', rot=('z', g, (x, 13, z)) if g else None)]
    E += [sv((-1, 13, 3), (1, 17.4, 4.8), '#hueso', rot=('x', 22.5, (0, 13, 4))), sv((-6.6, 10, -0.7), (-4, 11.4, 0.7), '#hueso'), sv((4, 6, 0.6), (6.4, 7.2, 1.8), '#hueso'), sv((-0.7, 2, 2.6), (0.7, 3.4, 5.2), '#hueso')]
    item3d('brazo_mutante', E, {'firstperson_righthand': {'rotation': [-28, 8, 6], 'translation': [0.6, 0.6, 0.4], 'scale': [0.66] * 3}, 'firstperson_lefthand': {'rotation': [-28, -8, -6], 'translation': [0.6, 0.6, 0.4], 'scale': [0.66] * 3}, 'thirdperson_righthand': {'rotation': [-88, 0, 0], 'translation': [0, 0.6, -2.4], 'scale': [0.72] * 3},
                                'thirdperson_lefthand': {'rotation': [-88, 0, 0], 'translation': [0, 0.6, -2.4], 'scale': [0.72] * 3}, 'gui': {'rotation': [18, 32, -34], 'translation': [-0.6, -1.4, 0], 'scale': [0.68] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.45] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.7] * 3}})


# ====================================================================== los iconos
def iconos():
    from cromo_iconos import aro, bola, caja, cilindro, corte, curva, fundir, girada, huevo, menos, pintar, tubo, union
    V, CR = '!b4e64a', 'cromo'

    def frasco(color, tapon='#3a424b', formas=(), nivel=0.1):
        """Un tubo de ensayo inclinado, con su líquido."""
        vid = menos(fundir(0.05, cilindro((0, 0.05, 0), 0.36, 0.72), huevo((0, -0.62, 0), (0.36, 0.34, 0.36))), caja((0, 0.1, 0.9), (0.24, 0.95, 0.8), 0.02))
        return [(girada(vid, 2, -24), '#b9dbe4'), (girada(union(cilindro((0, -0.3 + nivel / 2, 0), 0.27, 0.36 + nivel), huevo((0, -0.66, 0), (0.27, 0.26, 0.27))), 2, -24), color), (girada(cilindro((0, 0.82, 0), 0.41, 0.13), 2, -24), tapon), *formas]

    def jeringa(color, extra=()):
        g = lambda f: girada(f, 2, -42); f = [(g(menos(cilindro((0, 0, 0), 0.25, 0.56), caja((0, 0, 0.9), (0.16, 0.5, 0.8), 0.01))), '#cfe4ea'), (g(cilindro((0, -0.12, 0), 0.19, 0.42)), color), (g(cilindro((0, -0.62, 0), 0.13, 0.1)), CR), (g(tubo((0, -0.7, 0), (0, -1.16, 0), 0.035)), CR),
                                              (g(caja((0, 0.58, 0), (0.42, 0.05, 0.12), 0.03)), CR), (g(tubo((0, 0.55, 0), (0, 0.98, 0), 0.07)), CR), (g(cilindro((0, 1.02, 0), 0.24, 0.05)), '#3a424b')]
        return dict(formas=f + [(g(a), b) for a, b in extra], yaw=0, pitch=8, zoom=0.92)
    def kit():
        f = [(caja((0, -0.25, 0), (0.86, 0.42, 0.5), 0.08), '#e4e9ea'), (caja((0, 0.2, 0), (0.9, 0.06, 0.54), 0.04), '#626e7a'), (caja((0, -0.25, 0.5), (0.24, 0.24, 0.04), 0.03), '!8cc52e')]
        for i, c in enumerate(('!e8b83a', '!d8486a', '!5ed0a0')):
            x = -0.5 + i * 0.5; f += [(cilindro((x, 0.46, 0), 0.13, 0.28), c), (cilindro((x, 0.78, 0), 0.16, 0.07), '#3a424b')]
        return dict(formas=f, yaw=26, pitch=22, zoom=0.98)
    def tejido():
        f = [(fundir(0.16, huevo((0, -0.1, 0), (0.62, 0.42, 0.4)), bola((-0.42, 0.24, 0), 0.32), bola((0.44, -0.34, 0.1), 0.3), bola((0.3, 0.32, 0), 0.28)), '#8c2434'), (bola((-0.34, 0.3, 0.26), 0.15), V), (bola((0.36, -0.12, 0.32), 0.17), V), (bola((0.02, -0.34, 0.34), 0.1), V), (curva([(-0.6, -0.2, 0.3), (-0.2, 0.05, 0.42), (0.2, 0.22, 0.4), (0.5, 0.45, 0.2)], 0.05), '#d87864')]
        return dict(formas=f, yaw=14, pitch=16, zoom=1.02)
    def esporas():
        f = [(bola((0, 0, 0), 0.52), '#7d9c26')]
        for i in range(26):
            y = 1 - 2 * (i + 0.5) / 26; r = math.sqrt(1 - y * y); a = i * 2.4; d = (r * math.cos(a), y, r * math.sin(a)); f += [(tubo(tuple(q * 0.5 for q in d), tuple(q * 0.74 for q in d), 0.05), '#b9d24e'), (bola(tuple(q * 0.78 for q in d), 0.095), V)]
        return dict(formas=f, yaw=0, pitch=12, zoom=1.06)
    def masa():
        f = [(fundir(0.2, bola((0, 0, 0), 0.55), bola((-0.4, -0.3, 0.1), 0.34), bola((0.42, 0.2, 0), 0.36), bola((0.1, 0.5, 0), 0.26)), '#5c1840'), (bola((0.3, 0.26, 0.34), 0.17), '!c86cf0'), (bola((-0.34, -0.2, 0.38), 0.15), '!b04ae0'), (bola((0.02, -0.12, 0.5), 0.14), '!e0a0ff')]
        for a in (0.4, 1.7, 2.9, 4.1, 5.3):
            f.append((curva([(0.45 * math.cos(a), 0.45 * math.sin(a), 0), (0.75 * math.cos(a + 0.2), 0.75 * math.sin(a + 0.2), 0.1), (0.95 * math.cos(a + 0.55), 0.95 * math.sin(a + 0.55), 0)], 0.11, 0.04), '#8a2c54'))
        return dict(formas=f, yaw=12, pitch=14, zoom=0.98)
    def corazon():
        f = [(fundir(0.14, bola((-0.24, 0.12, 0), 0.44), bola((0.26, 0.1, 0), 0.4), huevo((0, -0.36, 0), (0.4, 0.5, 0.36))), '#6a1420'), (tubo((-0.2, 0.4, 0), (-0.34, 0.92, 0), 0.15), '#a83038'), (tubo((0.16, 0.42, 0), (0.42, 0.86, 0), 0.12), '#a83038'), (tubo((0, 0.4, -0.1), (0.02, 0.98, -0.1), 0.1), '#8c2434')]
        for p in ([(-0.5, 0.2, 0.32), (-0.2, 0, 0.45), (-0.05, -0.3, 0.38), (0, -0.7, 0.2)], [(0.5, 0.24, 0.26), (0.24, 0.02, 0.42), (0.02, -0.16, 0.42)], [(-0.3, -0.35, 0.3), (-0.12, -0.2, 0.4), (0.02, -0.16, 0.42)]):
            f.append((curva(p, 0.055), '!ff9a3c'))
        return dict(formas=f, yaw=10, pitch=12, zoom=0.96)
    def anticuerpos():      # tres anticuerpos con su forma de Y
        f = []
        for (x, y, z), g, c in (((-0.36, 0.1, 0), 18, '!6fd6f2'), ((0.42, 0.3, -0.2), -30, '!b2edfc'), ((0.12, -0.42, 0.2), 170, '!35b6dc')):
            for a, b in (((0, -0.4, 0), (0, 0, 0)), ((0, 0, 0), (-0.28, 0.3, 0)), ((0, 0, 0), (0.28, 0.3, 0))):
                f.append((girada(tubo(tuple(p + q for p, q in zip(a, (x, y, z))), tuple(p + q for p, q in zip(b, (x, y, z))), 0.1), 2, g, (x, y, z)), c))
            for s in (-1, 1):
                f.append((girada(bola((x + 0.3 * s, y + 0.33, z), 0.13), 2, g, (x, y, z)), '!ffffff'))
        return dict(formas=f, yaw=8, pitch=10, zoom=1.0)
    def formula():
        f = [(girada(caja((0, 0, 0), (0.66, 0.86, 0.05), 0.04), 2, -8), '#ece7d2'), (girada(caja((0, 0.78, 0.05), (0.3, 0.1, 0.06), 0.03), 2, -8), CR)]
        for i in range(17):
            t = i / 16; y = 0.5 - 1.0 * t; a = t * 9.4
            f += [(girada(bola((0.26 * math.sin(a), y, 0.1), 0.06), 2, -8), '!1a8db4'), (girada(bola((-0.26 * math.sin(a), y, 0.1), 0.06), 2, -8), '!66991f')]
            if i % 2 == 0:
                f.append((girada(tubo((0.26 * math.sin(a) + 0.004, y, 0.09), (-0.26 * math.sin(a), y, 0.09), 0.022), 2, -8), '#5c6a74'))
        return dict(formas=f, yaw=-16, pitch=8, zoom=1.02)
    def granada():
        f = [(cilindro((0, -0.18, 0), 0.42, 0.56, b=0.08), '#dfe5e8'), (cilindro((0, -0.18, 0), 0.44, 0.2), '!35b6dc'), (cilindro((0, 0.46, 0), 0.26, 0.12), '#3a424b'), (girada(caja((0.24, 0.42, 0), (0.07, 0.4, 0.12), 0.03), 2, 14, (0.24, 0.6, 0)), CR), (aro((-0.38, 0.58, 0), 0.18, 0.045, 2), 'oro'), (cilindro((0, -0.64, 0), 0.44, 0.06), '#3a424b'), (cilindro((0, 0.28, 0), 0.44, 0.06), '#3a424b')]
        return dict(formas=f, yaw=22, pitch=16, zoom=1.0)
    lista = {'kit_muestras': kit, 'tejido_infectado': tejido, 'bola_esporas': esporas, 'masa_mutante': masa, 'corazon_cero': corazon, 'anticuerpos': anticuerpos, 'formula_cura': formula, 'granada_cura': granada, 'antiviral': lambda: jeringa('!f0b83c'), 'cura': lambda: jeringa('!46d8f0'),
             'vacuna': lambda: jeringa('!7cf08a'), 'cura_concentrada': lambda: jeringa('!b070ff', [(aro((0, -0.36, 0), 0.27, 0.05), 'oro'), (aro((0, 0.36, 0), 0.27, 0.05), 'oro')]),
             'vial_mutante': lambda: dict(formas=frasco('!c0204a', '#1d2126', [(girada(bola((0.06, -0.3, 0.12), 0.12), 2, -24), '!ff9a3c'), (girada(bola((-0.1, -0.6, 0.12), 0.09), 2, -24), '!b4e64a')], 0.5), yaw=0, pitch=8, zoom=1.0)}
    for n, f in lista.items():
        pintar(**f())[0].save(f'{px.OUT}/textures/item/{n}.png'); objeto(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_infeccion:item/{n}'}})
    # la muestra: el tubo, y en otra capa lo de dentro, que se tiñe con la cepa
    a, b = pintar(frasco('calidad', '#c9d2d8'), yaw=0, pitch=8, zoom=1.0); a.save(f'{px.OUT}/textures/item/muestra_virus.png'); b.save(f'{px.OUT}/textures/item/muestra_virus_dentro.png')
    objeto('muestra_virus', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_infeccion:item/muestra_virus', 'layer1': 'voltaje_infeccion:item/muestra_virus_dentro'}})
    f = [(curva([(0.1, -0.95, 0), (-0.3, -0.5, 0.1), (0.25, -0.05, 0), (0.1, 0.4, 0), (-0.35, 0.72, 0), (-0.2, 0.98, 0)], 0.24, 0.05), '#8c2434')] + [(bola((x, y, 0.22), r), '#e08a78') for x, y, r in ((-0.24, -0.52, 0.09), (0.02, -0.3, 0.08), (0.2, -0.04, 0.075), (0.17, 0.2, 0.06), (0.06, 0.42, 0.05))] + [(bola((0.02, -0.78, 0.2), 0.09), V)]
    pintar(f, yaw=0, pitch=6, zoom=0.98)[0].save(f'{px.OUT}/textures/item/tentaculo.png'); objeto('tentaculo', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_infeccion:item/tentaculo'}})
    for h in ('infectado', 'bestia', 'trepador', 'hinchado', 'mutante', 'paciente_cero'):
        objeto(h + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


# ====================================================================== la luz, la cuerda y lo de la pantalla
def build_luz():
    from shutil import copy
    otra = px.OUT.replace('infeccion', 'planeta').replace('voltaje_planeta', 'voltaje_planeta')
    for n in ('brillo', 'zona'):
        copy(f'{otra}/textures/luz/{n}.png', f'{px.OUT}/textures/luz/{n}.png')
    carne_tex(16, 9790, CARNE, lambda x, y, c: (mezcla(c, CARNE['oscuro'], 0.6) if y % 4 == 0 else c, 255)).img().save(f'{px.OUT}/textures/entity/cuerda.png')
    # el borde de la pantalla cuando estás enfermo: venas que entran desde las esquinas
    w, h = 256, 144; k = ruido(w, h, 9, 5, 830); q = np.abs(ruido(w, h, 12, 7, 835) - 0.5) * 2; y, x = np.mgrid[0:h, 0:w]; d = np.maximum(np.abs((x + 0.5) / w - 0.5), np.abs((y + 0.5) / h - 0.5)) * 2; e = np.hypot((x + 0.5) / w - 0.5, (y + 0.5) / h - 0.5) / 0.707
    borde = np.clip(d * 0.5 + e * 0.5 - 0.56, 0, 1) * 2.4; vena = np.clip(1 - q * 7, 0, 1) * np.clip(borde * 2.2, 0, 1); f = np.clip(borde * (0.55 + 0.6 * k), 0, 1)
    escribe('gui/enfermo', np.dstack([70 + 90 * vena + 20 * k, 10 + 24 * vena, 26 + 30 * vena]), 255 * np.clip(f * 0.72 + vena * 0.6, 0, 0.94))
    # la máscara puesta: dos visores redondos y lo demás negro
    w, h = 256, 144; y, x = np.mgrid[0:h, 0:w]; a = np.minimum(np.hypot((x - 76) / 82, (y - 66) / 70), np.hypot((x - 180) / 82, (y - 66) / 70)); g = 18 + 14 * ruido(w, h, 20, 12, 840); al = np.clip((a - 0.93) * 9, 0, 1); aro_ = np.clip(1 - np.abs(a - 1.02) * 16, 0, 1)
    escribe('gui/mascara', np.dstack([g + 60 * aro_, g + 68 * aro_, g + 64 * aro_]), 255 * np.clip(al + np.clip(a - 0.72, 0, 1) * 0.5, 0, 1))
    # el tubo del nivel de infección: 14 x 52 vacío, y al lado su líquido
    t = Tex(32, 64)
    t.rect(4, 0, 11, 2, R(ACERO, 6)); t.hline(4, 11, 2, R(ACERO, 3)); t.rect(5, 3, 10, 4, R(LOSA, 5))
    for yy in range(5, 52):
        m = 0 if yy < 46 else (yy - 45) // 2
        t.hline(2 + m, 13 - m, yy, (10, 14, 18, 190)); t.px(2 + m, yy, R(LOSA, 6)); t.px(13 - m, yy, R(LOSA, 3)); t.px(1 + m, yy, (16, 20, 24, 255)); t.px(14 - m, yy, (16, 20, 24, 255))
        if yy % 10 == 5 and yy < 46:
            t.hline(3, 5, yy, R(LOSA, 5))
    t.hline(5, 10, 52, (16, 20, 24, 255)); t.hline(2, 13, 4, (16, 20, 24, 255))
    for yy in range(5, 51):
        for xx in range(18, 28):
            t.px(xx, yy, R(LIMA, 4.6 - abs(xx - 21) * 0.35 + (h2(xx, yy, 9795) > 0.9) * 1.5))
    save(t, 'tubo', 'gui')
    for n, c, tinta in (('bio', LIMA, None), ('escudo', CELESTE, None)):
        t = Tex(16, 16)
        for yy in range(16):
            for xx in range(16):
                if n == 'bio' and simbolo(xx - 7.5, yy - 8, 7.6):
                    t.px(xx, yy, R(c, 5))
                elif n == 'escudo' and abs(xx - 7.5) < (6 if yy < 8 else 6 - (yy - 8) * 0.85) and 1 < yy < 15:
                    t.px(xx, yy, R(c, 5 if xx < 8 else 4) if not (6 <= xx <= 9 and 4 <= yy <= 11 or 4 <= xx <= 11 and 6 <= yy <= 9) else (255, 255, 255, 255))
        save(t, n, 'gui')
    # la caza de virus: un virus en gris (lo tiñe la cepa) y una célula sana
    for n in ('virus', 'celula'):
        t = Tex(24, 24)
        for yy in range(24):
            for xx in range(24):
                dx, dy = xx - 11.5, yy - 11.5; d = math.hypot(dx, dy); a = math.atan2(dy, dx)
                if n == 'virus':
                    q = abs(((a / (math.pi / 4)) % 1) - 0.5) * 2; luz_ = 226 - 70 * (d / 7) + (dx + dy < -3) * 22 - (h2(xx // 2, yy // 2, 9797) > 0.7) * 34
                    if d < 6.4:
                        t.px(xx, yy, (*[int(max(60, min(255, luz_)))] * 3, 255) if d < 5.6 else (70, 70, 70, 255))
                    elif d < 9.6 and q > 0.72 + (d - 6.4) * 0.03:
                        t.px(xx, yy, (190, 190, 190, 255))
                    elif 9.2 <= d < 11.6 and q > 0.52:
                        t.px(xx, yy, (250, 250, 250, 255) if d < 11 else (160, 160, 160, 255))
                elif d < 11 + 0.6 * math.sin(a * 3):
                    f = d / 11; c = mezcla((146, 26, 34), (226, 74, 66), min(1, f * 1.25)) if f < 0.82 else (244, 118, 100) if f < 0.92 else (150, 34, 40); t.px(xx, yy, (*[int(k) for k in c], 235 if f < 0.92 else 255))
        save(t, n, 'gui')
    # el icono del efecto de las esporas
    os.makedirs(f'{px.OUT}/textures/mob_effect', exist_ok=True); t = Tex(18, 18)
    for i, (cx, cy, r) in enumerate(((6, 6, 3.4), (12, 10, 3), (6, 13, 2.2), (13, 4, 1.8))):
        for yy in range(18):
            for xx in range(18):
                d = math.hypot(xx - cx, yy - cy)
                if d < r:
                    t.px(xx, yy, R(LIMA, 6 - d * 1.1))
                elif d < r + 1.6 and (xx + yy + i) % 3 == 0:
                    t.px(xx, yy, R(LIMA, 3))
    t.img().save(f'{px.OUT}/textures/mob_effect/esporas.png')


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1500), (74, 84, 92, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, (n, e, cy) in enumerate((('microscopio_objeto', 17, 9), ('centrifugadora_objeto', 17, 7), ('biorreactor_objeto', 11, 16), ('difusor_objeto', 10.5, 17), ('arco_objeto', 15, 9), ('consola_objeto', 13, 12))):
        pon([(N + n, 0, 0)], i % 5 * 344, i // 5 * 344, 344, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('mano_pulverizador_cura', 14, 8, 60), ('mano_escaner_biologico', 13, 8, 205), ('mano_mascara_gas', 14, 8, 205), ('mano_brazo_mutante', 12, 11, 25))):
        pon([(N + n, 0, 0)], 344 + i * 344, 344, 344, yaw=yw, pitch=14, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('biomasa', 9, 8), ('biomasa_bultos', 9, 8), ('madera_infectada', 9, 8), ('membrana', 9, 8), ('venas_0', 10, 3), ('venas_2', 10, 3), ('pustula_llena', 10, 5), ('pustula_vacia', 10, 5), ('saco', 9, 8), ('pantalla_laboratorio_1', 9, 8), ('cartel_biologico', 9, 8), ('luz_laboratorio', 9, 8), ('cristal_contencion', 9, 8), ('pared_laboratorio', 9, 8), ('suelo_laboratorio', 9, 8), ('virus', 11, 8))):
        pon([(N + n, 0, 0)], i % 8 * 215, 690 + i // 8 * 215, 215, yaw=335, pitch=25, scale=e, centro=(8, cy, 8))
    x, y = 10, 1130
    for d in sorted(os.listdir(f'{px.OUT}/textures/item')):
        q = Image.open(f'{px.OUT}/textures/item/{d}').convert('RGBA'); k = 96 // q.width; q = q.resize((q.width * k, q.height * k), 0); im.paste(q, (x, y), q); x += 104
        if x > 1640:
            x, y = 10, y + 104
    x = 10
    for d in ('gui/enfermo', 'gui/mascara', 'gui/tubo', 'gui/bio', 'gui/escudo', 'gui/virus', 'gui/celula', 'mob_effect/esporas', 'entity/cuerda'):
        q = Image.open(f'{px.OUT}/textures/{d}.png').convert('RGBA'); k = max(1, 110 // q.width); q = q.resize((q.width * k, q.height * k), 0); im.paste(q, (x, 1345), q); x += q.width + 10
    im.convert('RGB').save(salida)


def build():
    texturas(); build_microscopio(); build_centrifugadora(); build_biorreactor(); build_difusor(); build_arco(); build_laboratorio(); build_infeccion(); build_mano(); build_luz()
    if 'sin' not in sys.argv:
        iconos()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

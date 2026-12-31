"""Las texturas y los modelos de Voltaje: Feria: acero, lona de rayas, madera pintada y muchas bombillas.   python3 arte_feria.py [ver X.png] [sin iconos]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

import px
import arte_planeta as ap

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'feria', 'src', 'main', 'resources', 'assets', 'voltaje_feria'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/gui', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from arte_planeta import ACERO, BLANCO, CELESTE, ENT, GIRO, NARANJA, ROJO, VERDE, aro_y, aro_z, brilla, bv, escribe, estado, marco, metal, modelo, objeto, oct_x, oct_y, ruido, sv, tira
from geo import fc
from px import R, Tex, h2, ramp, save, shade

N = ap.N = 'voltaje_feria:block/'
B = ap.B
CREMA = ramp('#5a4c3a', '#7d6d55', '#a08f73', '#c2b295', '#dccfb4', '#eee4cc', '#f8f2e0', '#fffdf4')
ORO = ramp('#4a2e06', '#75490a', '#a86d10', '#d6961c', '#f2bb34', '#ffd968', '#fff0ae')
ROSA = ramp('#3c0a24', '#66123e', '#981f5e', '#cc3a84', '#ee62a6', '#ff96c6', '#ffcde4')
MADERA = ramp('#2a1a0e', '#412a18', '#5c3d24', '#7a5433', '#966b43', '#b18657', '#c9a270')
AZUL = ramp('#0a1430', '#12224e', '#1c3474', '#2a4c9e', '#4068c4', '#648ce2', '#9cb8f6')
GRISES = ramp('#707070', '#8c8c8c', '#a4a4a4', '#bababa', '#cecece', '#e0e0e0', '#f0f0f0', '#ffffff')
CUERO = ramp('#101013', '#1a1a1f', '#26262c', '#34343c', '#45454f', '#5a5a66', '#727280')
ap.T.clear()
ap.T.update({k: 'fe_' + k for k in ('lisa', 'panel', 'osc', 'acero', 'graf', 'oro', 'tinte', 'tinte2', 'rayas', 'toldo', 'madera', 'goma', 'cuero', 'antides', 'peligro', 'cristal', 'rosa', 'rosa_no', 'ambar', 'ambar_no', 'cian', 'cian_no', 'verde', 'verde_no', 'rojo', 'rojo_no', 'vagon',
                                    'pant_tren', 'pant_tren_no', 'pant_noria', 'pant_noria_no', 'pant_choque', 'pant_choque_no', 'botones', 'rueda', 'estrella', 'faro', 'nube', 'globo', 'globo_luz', 'letras', 'escala', 'diana', 'azucar', 'ventana', 'pelo_c', 'cara_c', 'pelo_v', 'cara_v', 'pelo_d', 'cara_d', 'pelo_p', 'cara_p', 'tripa_d', 'pico', 'rejilla')})
ap.T.update(pista='pista_choque', particle='fe_osc')


# ====================================================================== las texturas
def panel():
    t = metal(CREMA, 5, 9810); t.border(2, 2, 13, 13, R(CREMA, 3), R(CREMA, 7)); t.rect(3, 3, 12, 12, R(CREMA, 4)); t.hline(3, 12, 3, R(CREMA, 3))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(ORO, 4)); t.px(x, min(15, y + 1), R(ORO, 1))
    t.border(5, 5, 10, 10, R(ORO, 4), R(ORO, 2)); return t


def rayas(ancho=4, sucio=0.9):
    """Lona de rayas rojas y crema."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            r = ROJO if x // ancho % 2 == 0 else CREMA; k = (3.6 if r is ROJO else 5.6) + (h2(x, y, 9820) - 0.5) * 0.9 - (x % ancho == ancho - 1) * 0.8 - (y > 13) * 0.8
            t.px(x, y, R(r, k))
    return t


def tinte(seed, base=5.6, franja=False):
    """En gris claro: el color lo pone el juego."""
    t = metal(GRISES, 6, seed)
    if franja:
        t.rect(0, 5, 15, 10, R(GRISES, 7)); t.hline(0, 15, 5, R(GRISES, 4)); t.hline(0, 15, 10, R(GRISES, 4))
    return t


def madera():
    t = Tex()
    for y in range(16):
        for x in range(16):
            tabla = y // 4; k = 3.4 + (h2(x // 5 + tabla * 7, y, 9830) - 0.5) * 1.6 + (h2(0, tabla, 9831) - 0.5) - (y % 4 == 3) * 1.6 + (y % 4 == 0) * 0.7
            t.px(x, y, R(MADERA, k))
    return t


def antides():
    """Chapa con dibujo, de las que no resbalan."""
    t = metal(ACERO, 5, 9832, canto=False)
    for y in range(0, 16, 4):
        for x in range(0, 16, 4):
            a = (x + y) // 4 % 2
            for i in range(3):
                t.px(x + i, y + (i if a else 2 - i), R(ACERO, 7)); t.px(x + i, y + 1 + (i if a else 2 - i), R(ACERO, 3))
    return t


def peligro():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (x + y) % 8; t.px(x, y, (R(ORO, 5) if k in (1, 2) else R(ORO, 4)) if k < 4 else R(ACERO, 1 if k in (5, 6) else 2))
    return t


def pantalla(fr, cual, vivo=True, n=16):
    """Las pantallas de los mandos: el perfil de la montaña con el tren corriendo, la noria dando vueltas y los coches en su pista."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (10, 10, 24, 255))
    for y in range(1, 31):
        for x in range(1, 31):
            if x % 6 == 0 or y % 6 == 0:
                t.px(x, y, (20, 24, 46, 255))
    a = fr / n
    if cual == 'tren':
        f = lambda x: 24 - 14 * math.exp(-((x - 9) / 4.2) ** 2) - 9 * math.exp(-((x - 21) / 3.6) ** 2)
        for x in range(2, 30):
            for y in range(int(f(x)) + 2, 29):
                if (x + y) % 4 == 0 or x % 6 == 2:
                    t.px(x, y, (50, 44, 84, 255))
            y0, y1 = sorted((f(x), f(x + 1)))
            for y in range(int(y0), int(y1) + 1):
                t.px(x, y, R(ROSA, 4) if vivo else R(ROSA, 1))
        if vivo:
            for i in range(3):
                x = 2 + (a * 28 + i * 2.4) % 27; t.rect(int(x), int(f(x)) - 2, int(x) + 1, int(f(x)) - 1, R(ORO, 5))
    elif cual == 'noria':
        for y in range(2, 30):
            for x in range(2, 30):
                d = math.hypot(x - 15.5, y - 14.5); g = math.atan2(y - 14.5, x - 15.5) - a * math.pi / 4; q = abs(((g / (math.pi / 4)) % 1) - 0.5) * 2
                if abs(d - 10.5) < 0.7 or d < 10.5 and q > 0.97 - 0.5 / max(1, d) or d < 1.6:
                    t.px(x, y, R(CELESTE, 4 if vivo else 1))
        for x in range(8, 24):
            for y in range(15, 29):
                if abs(abs(x - 15.5) - (y - 14.5) * 0.45) < 0.6:
                    t.px(x, y, R(ACERO, 6 if vivo else 3))
        for i in range(8):
            g = i * math.pi / 4 + a * math.pi / 4 + math.pi / 8; x, y = 15.5 + 10.5 * math.cos(g), 14.5 + 10.5 * math.sin(g); t.rect(int(x) - 1, int(y), int(x) + 1, int(y) + 2, [R(ROSA, 4), R(ORO, 4), R(VERDE, 4), R(CELESTE, 5)][0 if not vivo else (i + 0) % 4] if vivo else (60, 60, 80, 255))
    else:
        t.border(4, 5, 27, 26, R(ACERO, 6 if vivo else 3))
        for i, c in enumerate((ROJO, AZUL, ORO, VERDE)):
            g = a * 2 * math.pi + i * 1.7; x, y = 15 + 7.5 * math.cos(g * (1 if i % 2 else -1)), 15 + 6.5 * math.sin(g + i)
            if vivo:
                t.rect(int(x) - 1, int(y) - 1, int(x) + 1, int(y) + 1, R(c, 4)); t.px(int(x), int(y), (255, 255, 255, 255))
    t.border(0, 0, 31, 31, R(ACERO, 6), R(ACERO, 3)); return t


def pista(encima=True):
    """La pista de los coches: chapa oscura y pulida, con líneas de luz en los bordes que casan de un bloque a otro."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            k = 1.7 + (h2(x // 3, y, 9840) - 0.5) * 0.8 + 0.7 * max(0, 1 - abs((x + y) % 32 - 16) / 5); t.px(x, y, R(ACERO, k))
    if encima:
        for i in range(32):
            for a, b in ((i, 0), (i, 31), (0, i), (31, i)):
                t.px(a, b, R(CELESTE, 3.2 + 1.5 * (i % 8 < 4)))
        for i in range(2, 30):
            for a, b in ((i, 1), (i, 30), (1, i), (30, i)):
                t.px(a, b, R(CELESTE, 0.8))
        for x, y in ((7, 7), (24, 7), (7, 24), (24, 24)):
            t.rect(x - 1, y - 1, x + 1, y + 1, R(ACERO, 3)); t.px(x, y, R(ACERO, 7))
    return t


def redonda(w, f):
    t = Tex(w, w); c = (w - 1) / 2
    for y in range(w):
        for x in range(w):
            q = f(math.hypot(x - c, y - c) / (w / 2), math.atan2(y - c, x - c), x, y)
            if q is not None:
                t.px(x, y, q)
    return t


def pelo(r, base, seed, dib=None):
    """Peluche: pelillo corto, con alguna costura."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, base + (h2(x, y, seed) - 0.5) * 1.5 + (h2(x // 3, y // 3, seed + 1) - 0.5) * 0.8))
    if dib:
        dib(t)
    return t


def cara_creeper(t):
    n = (20, 34, 18, 255)
    for x0, y0, x1, y1 in ((2, 4, 5, 7), (10, 4, 13, 7), (6, 8, 9, 12), (4, 10, 5, 14), (10, 10, 11, 14)):
        t.rect(x0, y0, x1, y1, n)
    t.px(3, 5, (255, 255, 255, 255)); t.px(11, 5, (255, 255, 255, 255))


def ojos(t, y=5, a=3, b=11, luz=True):
    for x in (a, b):
        t.rect(x, y, x + 1, y + 2, (16, 14, 18, 255))
        if luz:
            t.px(x, y, (255, 255, 255, 255))


def cara_vaca(t):
    ojos(t); t.rect(4, 9, 11, 14, R(ROSA, 5.4)); t.rect(5, 11, 6, 12, R(ROSA, 3)); t.rect(9, 11, 10, 12, R(ROSA, 3))


def manchas_vaca(t):
    for x0, y0, x1, y1 in ((1, 2, 6, 6), (10, 8, 14, 13), (3, 12, 6, 14), (12, 1, 15, 4)):
        t.rect(x0, y0, x1, y1, (52, 40, 36, 255))


def cara_dino(t):
    ojos(t, 4, 2, 12); t.hline(4, 11, 11, (24, 60, 30, 255)); t.px(3, 10, (24, 60, 30, 255)); t.px(12, 10, (24, 60, 30, 255)); t.px(5, 12, (255, 255, 255, 255)); t.px(10, 12, (255, 255, 255, 255)); t.px(6, 8, (24, 60, 30, 255)); t.px(9, 8, (24, 60, 30, 255))


def cara_pato(t):
    ojos(t, 5, 2, 12)


def texturas():
    for t, n in ((metal(CREMA, 5, 9801), 'lisa'), (panel(), 'panel'), (metal(ACERO, 3, 9802), 'osc'), (metal(ACERO, 6, 9803), 'acero'), (metal(ACERO, 1, 9804, canto=False), 'graf'), (metal(ORO, 4, 9805), 'oro'), (tinte(9806), 'tinte'), (tinte(9807, franja=True), 'tinte2'), (rayas(), 'rayas'),
                 (rayas(2), 'toldo'), (madera(), 'madera'), (antides(), 'antides'), (peligro(), 'peligro'), (ap.rejilla(), 'rejilla')):
        save(t, 'fe_' + n)
    for n, r, a, b in (('rosa', ROSA, 5, 4), ('ambar', ORO, 5, 4), ('cian', CELESTE, 5, 4), ('verde', VERDE, 5, 4), ('rojo', ROJO, 5, 4)):
        save(brilla(R(r, a), R(r, b)), 'fe_' + n); save(brilla(R(r, 1), R(r, 0)), 'fe_' + n + '_no')
    for c in ('tren', 'noria', 'choque'):
        save(pantalla(0, c, False), f'fe_pant_{c}_no'); tira([pantalla(i, c) for i in range(16)], f'fe_pant_{c}', 3)
    save(pista(), 'pista_choque'); save(pista(False), 'pista_choque_lado')
    t = metal(CUERO, 2, 9811, canto=False)
    for i in range(0, 16, 4):
        t.hline(0, 15, i, R(CUERO, 1)); t.hline(0, 15, i + 1, R(CUERO, 4))
    save(t, 'fe_cuero')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CUERO, 1.6 + (x % 4 == 0) * 1.2 + (h2(x, y, 9812) > 0.9)))
    save(t, 'fe_goma')
    t = Tex(); t.rect(0, 0, 15, 15, (196, 230, 244, 40)); t.border(0, 0, 15, 15, (226, 246, 252, 130), (150, 190, 210, 120))
    for i in range(3, 13):
        t.px(i, 15 - i, (240, 252, 255, 90)); t.px(i + 1, 15 - i, (240, 252, 255, 60))
    save(t, 'fe_cristal')
    t = tinte(9808); t.rect(0, 6, 15, 8, R(GRISES, 7))          # el costado del vagón, con su rayo
    for x in range(16):
        y = 7 + round(2.2 * math.sin(x / 16 * 2 * math.pi)); t.rect(x, y - 1, x, y + 1, R(GRISES, 2)); t.px(x, y, R(GRISES, 1))
    save(t, 'fe_vagon')
    t = metal(ACERO, 2, 9813)
    for i, (x, y) in enumerate(((2, 2), (7, 2), (12, 2), (2, 7), (7, 7), (12, 7), (2, 12), (7, 12), (12, 12))):
        c = (ROJO, ORO, VERDE, CELESTE, ROSA, CREMA, ORO, ROJO, CELESTE)[i]; t.rect(x - 1, y - 1, x + 1, y + 1, R(c, 4)); t.hline(x - 1, x + 1, y + 2, R(ACERO, 0)); t.px(x - 1, y - 1, R(c, 6))
    save(t, 'fe_botones')
    save(redonda(16, lambda d, a, x, y: None if d > 1 else R(CUERO, 2) if d > 0.72 else R(ACERO, 7) if d > 0.6 else R(ACERO, 5 + (abs(math.sin(a * 2.5)) > 0.7) * 2 - (d < 0.2) * 3)), 'fe_rueda')

    def estrella(d, a, x, y):
        q = abs(((a + math.pi / 2) / (2 * math.pi / 5) + 0.5) % 1 - 0.5) * 2; r = 0.95 - 0.55 * q
        return R(ORO, 5.4 - d * 1.6 + (x < 8) * 0.5) if d < r else R(ORO, 1) if d < r + 0.12 else None
    save(redonda(16, estrella), 'fe_estrella')
    save(redonda(16, lambda d, a, x, y: R(ACERO, 7) if d > 0.82 else (255, 252, 226, 255) if d < 0.5 else (255, 236, 170, 255)), 'fe_faro')
    t = Tex(); k = ruido(16, 16, 5, 5, 9850)                     # algodón: grumos claros
    for y in range(16):
        for x in range(16):
            g = int(206 + 49 * k[y, x] - (h2(x, y, 9851) > 0.8) * 16); t.px(x, y, (g, g, g, 255))
    save(t, 'fe_nube')
    t = Tex()
    for y in range(16):
        for x in range(16):
            g = int(244 - y * 4.2 - abs(x - 6) * 2); t.px(x, y, (g, g, g, 255))
    save(t, 'fe_globo'); save(brilla((255, 255, 255, 255), (246, 246, 246, 255)), 'fe_globo_luz')
    t = Tex()                                                    # la escala del martillo: de verde a rojo
    for y in range(16):
        r = (ROJO, NARANJA, ORO, VERDE)[y // 4]
        for x in range(16):
            t.px(x, y, R(CREMA, 5 + (h2(x, y, 9852) > 0.8)) if 5 <= x <= 10 else R(r, 4 - (y % 4 == 3) + (y % 4 == 0)))
        if y % 2 == 0:
            t.hline(6, 9 if y % 4 else 10, y, R(ACERO, 2))
    save(t, 'fe_escala')
    save(redonda(16, lambda d, a, x, y: R(CUERO, 2) if d > 0.98 else R(ROJO if int(d * 4) % 2 == 0 else CREMA, 4 if int(d * 4) % 2 == 0 else 6)), 'fe_diana')
    t = Tex()
    for y in range(16):
        for x in range(16):
            g = int(232 + 23 * h2(x, y, 9853)); t.px(x, y, (g, g, g, 255))
    save(t, 'fe_azucar')
    t = Tex(); t.rect(0, 0, 15, 15, (30, 26, 44, 255)); t.rect(1, 1, 14, 14, (255, 214, 140, 255))   # la ventanilla, con alguien dentro
    for y in range(1, 15):
        for x in range(1, 15):
            t.px(x, y, (255, int(196 + 40 * (1 - y / 15)), int(120 + 60 * (1 - y / 15)), 255))
    t.rect(6, 4, 9, 8, (228, 176, 140, 255)); t.rect(6, 3, 9, 4, (90, 54, 32, 255)); t.rect(4, 9, 11, 14, R(ROJO, 4)); t.px(6, 6, (30, 20, 20, 255)); t.px(9, 6, (30, 20, 20, 255)); t.rect(5, 1, 10, 2, R(ROJO, 3)); t.vline(0, 0, 15, R(ORO, 3)); t.vline(15, 0, 15, R(ORO, 2)); save(t, 'fe_ventana')
    t = metal(ACERO, 1, 9854)                                    # letras de feria: bombillas en fila
    for x in range(1, 16, 3):
        for y in (3, 8, 12):
            t.px(x, y, R(ORO, 6)); t.px(x + 1 if x < 15 else x, y, R(ORO, 3))
    save(t, 'fe_letras')
    CR, VA, DI, PA = ramp('#1c4a1a', '#2a6a26', '#3c8a34', '#54aa48', '#74c866', '#9ae08a', '#c4f2b6'), ramp('#8a8078', '#a89e94', '#c6bdb2', '#dcd5ca', '#ece7de', '#f8f5ee', '#ffffff'), ramp('#1a4a4a', '#246868', '#30888a', '#46a8a6', '#66c4bc', '#94dcd2', '#c6f2ea'), ramp('#8a5c06', '#b47e0c', '#dca018', '#f6c02e', '#ffd654', '#ffe88a', '#fff6c4')
    for n, r, k, c, d in (('c', CR, 3.6, cara_creeper, None), ('v', VA, 4, cara_vaca, manchas_vaca), ('d', DI, 3.4, cara_dino, None), ('p', PA, 3.8, cara_pato, None)):
        save(pelo(r, k, 9860 + ord(n), d), f'fe_pelo_{n}'); save(pelo(r, k, 9861 + ord(n), c), f'fe_cara_{n}')
    save(pelo(CREMA, 5, 9870), 'fe_tripa_d'); save(pelo(NARANJA, 4.4, 9871), 'fe_pico')


# ====================================================================== las máquinas
UNO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, 0, 0], 'scale': [0.6] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.25] * 3}, 'fixed': {'scale': [0.5] * 3},
       'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4] * 3}}
CHICO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, -3, 0], 'scale': [0.42] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.2] * 3}, 'fixed': {'translation': [0, -3, 0], 'scale': [0.38] * 3},
         'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.3] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.32] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.32] * 3}}


def mueve(dx, dy, dz, g=1.0):
    def f(f_, t, tex, rot=None, **k):
        return sv((f_[0] * g + dx, f_[1] * g + dy, f_[2] * g + dz), (t[0] * g + dx, t[1] * g + dy, t[2] * g + dz), tex, rot=(rot[0], rot[1], (rot[2][0] * g + dx, rot[2][1] * g + dy, rot[2][2] * g + dz)) if rot else None, **k)
    return f


def tenir(E, *texs):
    """Las caras con esas texturas se tiñen del color que diga el juego."""
    for e in E:
        for k in e['faces'].values():
            if k['texture'][1:] in (texs or ('tinte', 'tinte2', 'vagon')):
                k['tintindex'] = 0
    return E


def activa(nombre, cuerpo, rt='minecraft:cutout'):
    for c, n in ((False, ''), (True, '_activa')):
        modelo(nombre + n, cuerpo(c), rt=rt)
    estado(nombre, {'variants': {f'activa={str(a).lower()},facing={f}': B(nombre + ('_activa' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})


def mandos(v, pant, luz):
    """El cuadro de mandos de una atracción: un atril con su pantalla, la palanca y los botones."""
    E = []; a = E.append; b = 'todo' if v else ()
    a(sv((-7, 0, -6), (7, 1.4, 7), '#osc')); a(sv((-6.2, 1.4, -5.2), (6.2, 9.4, 5.6), '#lisa', south=fc('#panel', **ENT), east='#rayas', west='#rayas')); E.extend(marco(sv, (-6.6, 1, -5.6), (6.6, 10, 6), 1.1, '#oro'))
    a(sv((-6.8, 10, -5.8), (6.8, 11, 6.6), '#osc')); a(sv((-6.2, 11, -5.4), (6.2, 17.4, -3.2), '#osc')); a(sv((-5.4, 11.6, -3.4), (3, 17, -2.7), '#osc', south=fc('#pant_' + pant if v else f'#pant_{pant}_no', **ENT, glow=v)))
    a(sv((3.6, 11.6, -3.4), (5.6, 17, -2.8), f'#{luz}' if v else f'#{luz}_no', brillo=b))
    # los botones, echados hacia quien los toca
    a(sv((-5.8, 11, -1.4), (1.6, 11.8, 5.4), '#osc', up=fc('#botones', **ENT), rot=('x', 22.5, (0, 11, 5.4))))
    # la palanca, con su bola roja
    a(sv((2.8, 11, -0.6), (5.8, 11.6, 4.8), '#acero')); a(sv((3.9, 11, 1.6), (4.7, 16.2, 2.4), '#acero', rot=('x', -22.5 if v else 22.5, (4.3, 11.4, 2)))); a(sv((3.3, 15.6, 1), (5.3, 17.6, 3), '#rojo' if v else '#rojo_no', rot=('x', -22.5 if v else 22.5, (4.3, 11.4, 2))))
    a(sv((-5.4, 2.4, 6), (5.4, 3.2, 6.25), f'#{luz}' if v else f'#{luz}_no', brillo=b)); return E


def build_mandos():
    for n, p, l in (('estacion_montana', 'tren', 'rosa'), ('noria', 'noria', 'cian')):
        activa(n, lambda v, p=p, l=l: mandos(v, p, l)); modelo(n + '_objeto', mandos(True, p, l), display=UNO); objeto(n, {'parent': N + n + '_objeto'})

    def cabina(v):
        """La de los coches de choque: una garita con techo y el marcador delante."""
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-7, 0, -7), (7, 1.2, 7), '#osc')); a(sv((-6.4, 1.2, -6.4), (6.4, 7.4, 6.4), '#rayas', south=fc('#panel', **ENT))); E.extend(marco(sv, (-6.8, 0.8, -6.8), (6.8, 8, 6.8), 1, '#oro')); a(sv((-6.6, 8, -6.6), (6.6, 8.6, 6.6), '#osc'))
        for x in (-6.4, 5.4):
            for z in (-6.4, 5.4):
                a(sv((x, 8.6, z), (x + 1, 16, z + 1), '#acero'))
        a(sv((-4.6, 8.6, -5.4), (4.6, 14.4, -4.6), '#osc', south=fc('#pant_choque' if v else '#pant_choque_no', **ENT, glow=v))); a(sv((-3, 8.6, -1), (3, 9.6, 3), '#osc', up=fc('#botones', **ENT)))
        a(sv((-5.8, 11.6, 5.6), (5.8, 15.4, 6.2), '#graf', rot=('x', -22.5, (0, 13.4, 6)))); a(sv((-7.2, 16, -7.2), (7.2, 17.8, 7.2), '#toldo', up='#lisa', down='#osc')); a(sv((-5.4, 17.8, -5.4), (5.4, 18.4, 5.4), '#oro')); a(sv((-5, 2.6, 6.8), (5, 3.4, 7), '#ambar' if v else '#ambar_no', brillo=b)); return E
    activa('cabina_choque', cabina); modelo('cabina_choque_objeto', cabina(True), display=UNO); objeto('cabina_choque', {'parent': N + 'cabina_choque_objeto'})
    json.dump({'parent': 'minecraft:block/cube', 'textures': {'particle': N + 'pista_choque_lado', 'up': N + 'pista_choque', **{k: N + 'pista_choque_lado' for k in ('down', 'north', 'south', 'east', 'west')}}}, open(f'{px.OUT}/models/block/pista_choque.json', 'w'))
    estado('pista_choque', {'variants': {'': B('pista_choque')}}); objeto('pista_choque', {'parent': N + 'pista_choque'})


def toldo(p):
    """El de la taquilla: cae hacia delante, y encima lleva el cartel."""
    E = [p((-9, 0, -9), (9, 1.2, 7), '#osc'), p((-9.4, 1, -9.4), (9.4, 2.2, 7.4), '#toldo', up='#rayas')]
    for i in range(5):      # la visera, a tiras
        c = '#toldo'; E.append(p((-10 + i * 4, -0.2, 6.6), (-6 + i * 4, 0.6, 15), c, up='#rayas', rot=('x', 22.5, (0, 1, 6.6))))
    for i in range(10):
        E.append(p((-10 + i * 2, -4.4 - (i % 2) * 0.5, 14), (-8 + i * 2, -2.2, 14.4), '#rojo' if i % 2 == 0 else '#lisa'))
    E += [p((-12, 9.4, 5.4), (12, 21.4, 7.4), '#graf'), p((-12.6, 8.8, 5), (12.6, 9.8, 8), '#oro'), p((-12.6, 21, 5), (12.6, 22, 8), '#oro'), p((-12.6, 9.8, 5), (-11.6, 21, 8), '#oro'), p((11.6, 9.8, 5), (12.6, 21, 8), '#oro')]
    for x in (-8, 7):
        E += [p((x, 2, 4.6), (x + 1, 20, 5.6), '#acero'), p((x, 2, -5), (x + 1, 15, -4), '#acero', rot=('x', 22.5, (0, 2, -5)))]
    return E


def build_taquilla():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-8, 0, -8), (8, 1.4, 8), '#osc')); a(sv((-7.2, 1.4, -7.2), (7.2, 13, 7.2), '#rayas')); E.extend(marco(sv, (-7.7, 1, -7.7), (7.7, 13.6, 7.7), 1, '#oro')); a(sv((-8, 13.4, -8), (8, 14.6, 8.8), '#madera')); a(sv((-5.4, 9.4, 7.3), (5.4, 13.2, 8), '#graf'))
        # la parte de arriba: tres paredes y la ventanilla
        a(sv((-7.4, 14.6, -7.4), (7.4, 32, -6.2), '#lisa')); a(sv((-7.4, 14.6, -6.2), (-6.2, 32, 6.6), '#panel')); a(sv((6.2, 14.6, -6.2), (7.4, 32, 6.6), '#panel'))
        a(sv((-6.2, 14.6, 5), (6.2, 30, 5.4), '#ventana' if v else '#cristal', south=fc('#ventana', **ENT, glow=v))); a(sv((-6.2, 14.6, 5.4), (6.2, 15.6, 6.8), '#oro')); a(sv((-7.4, 29.6, 4.8), (7.4, 32, 6.8), '#rayas'))
        for x in (-7.6, 6.4):
            a(sv((x, 14.6, 5.8), (x + 1.2, 32, 7), '#oro'))
        # el timbre y el fajo de entradas
        E.extend(oct_y(sv, 1.1, 14.6, 15.3, '#oro', c=(4.4, 7.4))); a(sv((-4.6, 14.6, 6.9), (-2, 15.4, 8.4), '#rosa_no')); a(sv((-5.4, 2.8, 7.2), (5.4, 3.6, 7.5), '#ambar' if v else '#ambar_no', brillo=b)); return E
    activa('taquilla', cuerpo); modelo('taquilla_toldo', toldo(sv))
    # en la mano, a la mitad: con el toldo no cabe entero
    m = lambda g: [dict(e, **{'from': [round((v - c) * g + c, 3) for v, c in zip(e['from'], (8, 0, 8))], 'to': [round((v - c) * g + c, 3) for v, c in zip(e['to'], (8, 0, 8))], **({'rotation': dict(e['rotation'], origin=[round((v - c) * g + c, 3) for v, c in zip(e['rotation']['origin'], (8, 0, 8))])} if 'rotation' in e else {})}) for e in cuerpo(True) + toldo(lambda f, t, tex, rot=None, **k: _alto(f, t, tex, rot, 32, **k))]
    modelo('taquilla_objeto', m(0.55), display=UNO); objeto('taquilla', {'parent': N + 'taquilla_objeto'})


def _alto(f, t, tex, rot, dy, **k):
    return sv((f[0], f[1] + dy, f[2]), (t[0], t[1] + dy, t[2]), tex, rot=(rot[0], rot[1], (rot[2][0], rot[2][1] + dy, rot[2][2])) if rot else None, **k)


def nube(p):
    """Una nube de algodón de azúcar en su palo."""
    E = [p((-0.4, -6, -0.4), (0.4, 1.6, 0.4), '#lisa')]
    for r, y0, y1 in ((2.6, 0, 9.4), (3.9, 1.2, 8.2), (4.6, 2.6, 6.6)):
        E += tenir(oct_y(p, r, y0, y1, '#nube'), 'nube')
    return E


def build_algodon():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-7, 1.6, -5.6), (7, 9, 5.6), '#rayas', south=fc('#panel', **ENT))); E.extend(marco(sv, (-7.4, 1.2, -6), (7.4, 9.6, 6), 1, '#oro'))
        for x in (-7.9, 6.9):       # las ruedas del carrito
            for z in (-3.4,):
                a(sv((x, 0, z - 3), (x + 1, 6, z + 3), '#goma', east=fc('#rueda', **ENT), west=fc('#rueda', **ENT)))
        for x in (-6, 5):
            a(sv((x, 0, 3.6), (x + 1, 1.6, 4.6), '#acero'))
        a(sv((-7.6, 9.6, -6.2), (7.6, 10.4, 6.2), '#osc'))
        # el barreño, con el cabezal que gira en medio
        E.extend(aro_y(sv, 6, 10.4, 13.6, 0.7, '#acero')); E.extend(oct_y(sv, 5.4, 10.4, 10.9, '#acero')); E.extend(oct_y(sv, 1.4, 10.9, 12.6, '#osc')); E.extend(aro_y(sv, 1.6, 11.4, 12.2, 0.3, '#rosa' if v else '#rosa_no', brillo=b)); E.extend(aro_y(sv, 6.15, 13.2, 14, 0.9, '#oro'))
        a(sv((-6, 10.4, -6.4), (6, 15.8, -6), '#cristal')); a(sv((-6.6, 9.4, 5.8), (6.6, 10.4, 7.8), '#madera'))
        for i in range(6):
            x = -5.76 + i * 2.3; a(sv((x - 0.5, 10.4, 6.1), (x + 0.5, 11, 7.1), '#acero'))
        a(sv((-5, 3, 5.6), (5, 3.8, 6), '#rosa' if v else '#rosa_no', brillo=b)); return E
    activa('puesto_algodon', cuerpo); modelo('algodon_nube', nube(sv))
    ob = cuerpo(True) + [dict(e, faces={k: {a: b for a, b in f.items() if a != 'tintindex'} | ({'texture': '#rosa'} if f['texture'] == '#nube' else {}) for k, f in e['faces'].items()}) for e in nube(mueve(0, 14.4, -0.5, 0.9))]
    modelo('puesto_algodon_objeto', ob, display=UNO); objeto('puesto_algodon', {'parent': N + 'puesto_algodon_objeto'})


def torre(p):
    E = [p((-4, 0, -3.2), (4, 30, 1.8), '#rayas', south='#lisa'), p((-1.1, 0, 1.8), (1.1, 30, 2.2), '#graf')]
    for x in (-4.4, 3.2):
        E += [p((x, 0, 1.2), (x + 1.2, 30, 2.4), '#oro'), p((x, 0, -3.6), (x + 1.2, 30, -2.4), '#oro')]
    for i in range(2):
        E += [p((-3.2, i * 15, 1.8), (-1.2, 15 + i * 15, 2.05), '#escala'), p((1.2, i * 15, 1.8), (3.2, 15 + i * 15, 2.05), '#escala')]
    return E


def cabeza_martillo(p):
    """La campana y la estrella de arriba."""
    E = [p((-5, 0, -4), (5, 1.4, 3), '#oro')] + oct_y(p, 3.6, 2.4, 3.4, '#oro') + oct_y(p, 3, 3.4, 6, '#oro') + oct_y(p, 1.8, 6, 7.4, '#oro') + [p((-0.6, 1.2, -0.6), (0.6, 2.4, 0.6), '#osc'), p((-0.5, 7.4, -0.5), (0.5, 9.4, 0.5), '#acero')]
    E += [p((-4.6, 1.4, -3.6), (-3.6, 9, -2.6), '#acero'), p((3.6, 1.4, -3.6), (4.6, 9, -2.6), '#acero'), p((-5, 8.6, -4), (5, 9.6, -2), '#oro'), p((-5.6, 9.4, -3.2), (5.6, 20.6, -3), '#estrella', north=fc('#estrella', **ENT), south=fc('#estrella', **ENT, glow=True), sin=('up', 'down', 'east', 'west'))]
    return E


def mazo(p):
    return [p((-0.6, 0, -0.6), (0.6, 13, 0.6), '#madera')] + [p((-2, 12, -3.4), (2, 16, 3.4), '#madera'), p((-2.3, 11.7, -3.8), (2.3, 16.3, -2.6), '#rojo'), p((-2.3, 11.7, 2.6), (2.3, 16.3, 3.8), '#rojo'), p((-0.8, 0, -0.8), (0.8, 3.4, 0.8), '#goma')]


def build_martillo():
    def cuerpo(v):
        E = []; a = E.append; b = 'todo' if v else ()
        a(sv((-8, 0, -8), (8, 1.4, 8), '#osc')); a(sv((-7.2, 1.4, -7.2), (7.2, 6.8, 7.2), '#rayas')); E.extend(marco(sv, (-7.7, 1, -7.7), (7.7, 7.4, 7.7), 1, '#oro')); a(sv((-7.4, 6.8, -7.4), (7.4, 7.6, 7.4), '#madera'))
        E.extend(oct_y(sv, 2.2, 7.6, 8.4, '#rojo' if v else '#rojo_no', c=(0, 5.3))); a(sv((-1.6, 8.3, 3.7), (1.6, 8.7, 6.9), '#goma', up=fc('#diana', **ENT))); a(sv((-5, 3, 7.2), (5, 4, 7.6), '#ambar' if v else '#ambar_no', brillo=b)); return E
    activa('martillo_feria', cuerpo); modelo('martillo_torre', torre(sv)); modelo('martillo_cabeza', cabeza_martillo(sv)); modelo('martillo_pieza', [sv((-1.6, -1, 2.1), (1.6, 1.2, 3.4), '#rojo', brillo='todo'), sv((-2, -0.5, 1.9), (2, 0.6, 2.8), '#acero')]); modelo('martillo_mazo', mazo(sv))
    g = 0.37
    def esc(E, dy=0.0, dz=0.0, dx=0.0):
        r = []
        for e in E:
            q = lambda v: [round((v[0] - 8 + dx) * g + 8, 3), round((v[1] + dy) * g, 3), round((v[2] - 8 + dz) * g + 8, 3)]
            r.append(dict(e, **{'from': q(e['from']), 'to': q(e['to']), **({'rotation': dict(e['rotation'], origin=q(e['rotation']['origin']))} if 'rotation' in e else {})}))
        return r
    modelo('martillo_feria_objeto', esc(cuerpo(True)) + esc(torre(sv), 8) + esc(torre(sv), 34) + esc(cabeza_martillo(sv), 64), display={k: dict(v) for k, v in UNO.items()} | {'gui': {'rotation': [28, 40, 0], 'translation': [0, -4.4, 0], 'scale': [0.5] * 3}}); objeto('martillo_feria', {'parent': N + 'martillo_feria_objeto'})


def build_poste():
    def cuerpo(punta):
        E = [sv((-1, 0, -1), (1, 16, 1), '#osc'), sv((-1.5, 0, -1.5), (1.5, 2, 1.5), '#oro'), sv((-1.4, 7.4, -1.4), (1.4, 8.6, 1.4), '#oro')]
        if punta:
            E = [sv((-1, 0, -1), (1, 9.4, 1), '#osc'), sv((-1.5, 0, -1.5), (1.5, 2, 1.5), '#oro'), sv((-2, 9, -2), (2, 9.8, 2), '#oro')] + oct_y(sv, 2, 9.8, 13.4, '#ambar', brillo='todo') + [sv((-2.4, 13.4, -2.4), (2.4, 14.2, 2.4), '#osc'), sv((-1.4, 14.2, -1.4), (1.4, 15, 1.4), '#oro'), sv((-0.5, 15, -0.5), (0.5, 16, 0.5), '#oro')]
        return E
    modelo('poste_luces', cuerpo(False)); modelo('poste_luces_punta', cuerpo(True)); estado('poste_luces', {'variants': {'punta=false': B('poste_luces'), 'punta=true': B('poste_luces_punta')}})
    modelo('poste_luces_objeto', cuerpo(True), display={k: dict(v) for k, v in UNO.items()} | {'gui': {'rotation': [20, 30, 0], 'translation': [0, 0, 0], 'scale': [0.95] * 3}}); objeto('poste_luces', {'parent': N + 'poste_luces_objeto'})


def build_peluches():
    G = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
    def poner(n, E):
        modelo(n, E); estado(n, {'variants': {f'facing={f}': B(n, y=g) for f, g in G.items()}}); modelo(n + '_objeto', E, display={k: dict(v) for k, v in UNO.items()} | {'gui': {'rotation': [20, 28, 0], 'translation': [0, 1, 0], 'scale': [0.86] * 3}}); objeto(n, {'parent': N + n + '_objeto'})
    c, k = '#pelo_c', lambda t: fc(t, **ENT)
    poner('peluche_creeper', [sv((-2.6, 2, -1.8), (2.6, 6.4, 1.8), c), sv((-3.6, 6.2, -3.4), (3.6, 13, 3.4), c, south=k('#cara_c')), sv((-3.4, 0, 0.8), (-0.4, 2.6, 4.4), c), sv((0.4, 0, 0.8), (3.4, 2.6, 4.4), c), sv((-3.2, 0, -4), (-0.4, 2.6, -0.8), c), sv((0.4, 0, -4), (3.2, 2.6, -0.8), c)])
    v = '#pelo_v'
    poner('peluche_vaca', [sv((-3, 0, -3), (3, 6, 2.4), v), sv((-3.4, 5.4, -2.4), (3.4, 11.6, 3), v, south=k('#cara_v')), sv((-2, 5.6, 3), (2, 8.6, 4.2), '#rosa'), sv((-5, 9, -0.8), (-3.4, 10.4, 0.8), v), sv((3.4, 9, -0.8), (5, 10.4, 0.8), v), sv((-3, 11.4, -0.6), (-2, 13, 0.4), '#lisa'), sv((2, 11.4, -0.6), (3, 13, 0.4), '#lisa'),
                           sv((-4.2, 0, 1.6), (-1.4, 2.4, 5), v), sv((1.4, 0, 1.6), (4.2, 2.4, 5), v), sv((-4.4, 3, 0.2), (-2.8, 5.2, 3.4), v), sv((2.8, 3, 0.2), (4.4, 5.2, 3.4), v)])
    d = '#pelo_d'
    poner('peluche_dino', [sv((-3, 0, -2.8), (3, 6.6, 2.4), d, south=k('#tripa_d')), sv((-3.2, 6, -2.6), (3.2, 12, 4), d, south=k('#cara_d')), sv((-4, 0, 1.4), (-1.2, 2.2, 5), d), sv((1.2, 0, 1.4), (4, 2.2, 5), d), sv((-3.8, 3.6, 1.8), (-2.6, 5, 4), d), sv((2.6, 3.6, 1.8), (3.8, 5, 4), d), sv((-1.4, 0, -5.4), (1.4, 2.6, -2.6), d), sv((-0.8, 0, -7.4), (0.8, 1.4, -5.2), d)]
          + [sv((-0.6, y, z), (0.6, y + 1.8, z + 1.6), '#rosa') for y, z in ((12, 1), (12, -1.6), (9, -3.8), (4, -4), (1.8, -5.6))])
    p = '#pelo_p'
    poner('peluche_pato', [sv((-3.2, 0.6, -3.6), (3.2, 5.6, 3), p), sv((-2.8, 5, -1), (2.8, 10.6, 4), p, south=k('#cara_p')), sv((-1.8, 6, 4), (1.8, 7.4, 6), '#pico'), sv((-1.4, 5.4, 4), (1.4, 6, 5.4), '#pico'), sv((-4.2, 2, -2.4), (-3.2, 4.8, 1.6), p), sv((3.2, 2, -2.4), (4.2, 4.8, 1.6), p), sv((-1.4, 4, -5), (1.4, 6, -3.4), p), sv((-2.8, 0, 1.6), (-0.6, 0.8, 5), '#pico'), sv((0.6, 0, 1.6), (2.8, 0.8, 5), '#pico'), sv((-0.5, 10.6, 0.4), (0.5, 12, 1.4), p)])


# ====================================================================== lo que se mueve
def vagon(p):
    """Un vagón: el origen está entre los raíles, a su altura."""
    E = []; a = E.append
    for z in (-11, 7.6):        # las ruedas: abrazan el tubo por arriba, por fuera y por debajo
        for x in (-1, 1):
            c = x * 7.36; a(p((c - 1, 1, z - 1.6), (c + 1, 4.2, z + 1.6), '#goma', east=fc('#rueda', **ENT), west=fc('#rueda', **ENT))); a(p((min(x * 8.6, x * 9.8), -1, z - 1.2), (max(x * 8.6, x * 9.8), 1, z + 1.2), '#goma')); a(p((min(x * 8.2, x * 10.2), 0.8, z - 2.2), (max(x * 8.2, x * 10.2), 4, z + 2.2), '#osc')); a(p((c - 0.9, -3.4, z - 1.1), (c + 0.9, -1.2, z + 1.1), '#goma')); a(p((min(x * 9.4, x * 10), -3, z - 1), (max(x * 9.4, x * 10), 1, z + 1), '#acero'))
    a(p((-9, 2.6, -15), (9, 4.2, 14.4), '#osc')); a(p((-1.6, 1, -19), (1.6, 2.8, -14.6), '#acero')); a(p((-1.2, 1.2, 14), (1.2, 2.6, 17.4), '#acero'))
    # el cuerpo, abierto por arriba
    for x in (-1, 1):
        x0, x1 = min(x * 9.4, x * 11), max(x * 9.4, x * 11); a(p((x0, 3.4, -14.6), (x1, 11, 14.6), '#vagon')); a(p((x0 - 0.3, 11, -14.8), (x1 + 0.3, 12, 14.8), '#oro')); a(p((min(x * 11, x * 11.3), 4.4, -13), (max(x * 11, x * 11.3), 5.2, 13), '#rosa', brillo='todo')); a(p((x0, 11, -15), (x1, 19, -10.6), '#vagon'))
    a(p((-9.6, 3.4, 12), (9.6, 13, 14.6), '#tinte')); a(p((-9.8, 13, 11.8), (9.8, 14, 14.8), '#oro')); a(p((-9.6, 3.4, -15), (9.6, 20, -12.6), '#tinte')); a(p((-9.8, 20, -15.2), (9.8, 21, -12.4), '#oro')); a(p((-7, 9, -15.4), (7, 16, -15), '#osc', north=fc('#estrella', **ENT)))
    # los dos asientos, con su respaldo y su reposacabezas
    for x in (-5.76, 5.76):
        a(p((x - 3.9, 4, -9.4), (x + 3.9, 6.4, 3), '#cuero')); a(p((x - 3.9, 5, -12.6), (x + 3.9, 17, -9.2), '#cuero')); a(p((x - 2.4, 17, -12.6), (x + 2.4, 21, -9.6), '#cuero')); a(p((x - 3.9, 6.4, -9.2), (x - 3.1, 8, 2.6), '#tinte')); a(p((x + 3.1, 6.4, -9.2), (x + 3.9, 8, 2.6), '#tinte'))
    a(p((-1.6, 4, -10), (1.6, 8, 10), '#osc')); return tenir(E)


def morro(p):
    """El morro del primer vagón: baja hacia delante, con sus faros."""
    E = []; a = E.append
    a(p((-9.4, 3.4, 14.6), (9.4, 10.6, 18), '#tinte')); a(p((-8.4, 3.4, 18), (8.4, 8.8, 21), '#tinte')); a(p((-6.6, 3.4, 21), (6.6, 7, 23.4), '#tinte')); a(p((-9, 10, 14.4), (9, 12.4, 17), '#tinte', rot=('x', 22.5, (0, 12, 14.6)))); a(p((-1.4, 7, 14.8), (1.4, 12.8, 21.6), '#rosa', rot=('x', 22.5, (0, 12, 14.6)), brillo='todo')); a(p((-9.8, 3, 14.6), (9.8, 3.8, 21), '#oro')); a(p((-7, 2.8, 21), (7, 3.6, 23.8), '#oro'))
    for x in (-6, 6):
        a(p((x - 1.7, 4.6, 20.6), (x + 1.7, 8, 21.8), '#acero', south=fc('#faro', **ENT, glow=True)))
    return tenir(E)


def barra(p):
    """La barra de seguridad: cuelga de delante y baja sobre las piernas."""
    E = []
    for x in (-5.76, 5.76):
        E += [p((x - 0.5, 12.4, 0), (x + 0.5, 13.4, 9.4), '#acero'), p((x - 3.4, 11.6, -1.2), (x + 3.4, 13.6, 0.8), '#goma'), p((x - 2.6, 11.4, -1.4), (x + 2.6, 13.8, 1), '#rosa_no')]
    return E + [p((-9, 12.4, 8.4), (9, 13.6, 9.6), '#acero')]


def anden(p):
    """Medio andén, dos bloques de largo. En estos el centro de la vía cae en x = -24."""
    return [p((-7.6, 0, -16), (15.4, 1.2, 16), '#antides'), p((-8, 0, -16), (-6, 1.6, 16), '#peligro'), p((15, 0, -16), (16.4, 2.2, 16), '#oro'), p((-9, 0.2, -15.6), (-8, 1, 15.6), '#ambar', brillo=('west',))]


def arco(p):
    """Media cercha del tejado, bajada un bloque: el suelo está en y = -16."""
    E = [p((14.4, -16, -1.2), (16.4, 21.4, 1.2), '#osc'), p((13.6, -16, -2), (17.2, -13.4, 2), '#oro'), p((14, 12, -1.6), (16.8, 13.4, 1.6), '#oro'), p((-24, 28.6, -1), (-4.4, 30.4, 1), '#osc')]
    E += [p((-4.8, 28.6, -1), (17.6, 30.4, 1), '#osc', rot=('z', -22.5, (-4.8, 30.4, 0))), p((4, 14, -0.7), (15.6, 15.4, 0.7), '#acero', rot=('z', -45, (15.4, 14.6, 0)))]
    return E


def tejado(p):
    """Medio tejado de lona, dos bloques de largo."""
    E = [p((-24, 30.4, -16), (-4.6, 31.4, 16), '#tinte2'), p((-4.8, 30.4, -16), (18.6, 31.4, 16), '#tinte2', rot=('z', -22.5, (-4.8, 30.4, 0)))]
    E += [p((-24, 29.8, z), (-4.6, 30.4, z + 0.8), '#acero') for z in (-8.4, 7.6)]
    return tenir(E)


def cartel(p):
    """Medio cartel de la estación (dos bloques y medio de los cinco): una caja de luz con marco dorado, y las patas que la sujetan al tejado."""
    def q(x0, y0, z0, x1, y1, z1, t, **k): return p((x0, y0, z0), (x1, y1, z1), t, **k)
    E = [q(-24, 0, -1.2, 14.6, 16, 1.2, '#osc'), q(-24, 1.4, -1.6, 13.4, 14.6, 1.6, '#graf')]
    for y in (0, 14.6): E.append(q(-24, y, -2, 15, y + 1.4, 2, '#oro'))
    E += [q(13.4, 1.4, -2, 15, 14.6, 2, '#oro'), q(-24, 2, -1.7, 12.8, 2.6, 1.7, '#rosa', brillo='todo'), q(-24, 13.4, -1.7, 12.8, 14, 1.7, '#rosa', brillo='todo')]
    for x in (-12, 8): E += [q(x, -7, -0.8, x + 1.6, 1, 0.8, '#acero'), q(x - 0.6, -7.6, -1.6, x + 2.2, -6.4, 1.6, '#oro')]
    return E


def cabina(p):
    """Una góndola: el suelo está en y = 0 y cuelga del eje de y = 32."""
    E = oct_y(p, 12, -1.4, 0.2, '#osc') + oct_y(p, 8, -2.4, -1.4, '#oro'); a = E.append
    E += tenir(aro_y(p, 12.4, 0, 9.4, 0.9, '#tinte2')) + aro_y(p, 12.7, 9.4, 10.4, 1.5, '#oro') + aro_y(p, 12.6, 2.2, 3, 0.3, '#ambar', brillo='todo')
    for z in (-1, 1):       # los dos bancos, uno enfrente del otro
        a(p((-6.8, 0, min(z * 4.6, z * 9.8)), (6.8, 6.8, max(z * 4.6, z * 9.8)), '#madera')); a(p((-6.6, 6.8, min(z * 4.2, z * 9.9)), (6.6, 7.8, max(z * 4.2, z * 9.9)), '#cuero'))
    for x in (-1, 1):
        a(p((min(x * 11, x * 12.2), 9.4, -0.6), (max(x * 11, x * 12.2), 26, 0.6), '#acero')); a(p((min(x * 1, x * 12), 25.4, -0.5), (max(x * 1, x * 12), 26.6, 0.5), '#acero'))
    E += tenir(oct_y(p, 13.4, 26, 27.2, '#tinte')) + oct_y(p, 10.4, 27.2, 28.4, '#lisa') + tenir(oct_y(p, 6.6, 28.4, 29.6, '#tinte')) + oct_y(p, 2, 29.6, 31, '#oro')
    a(p((-1, 30.4, -16), (1, 32, 16), '#acero')); a(p((-0.8, 21, -0.8), (0.8, 26, 0.8), '#osc')); E += oct_y(p, 1.4, 19.6, 21.6, '#ambar', brillo='todo'); return E


def cubo():
    """El centro de la noria: un disco con una estrella."""
    E = tenir(aro_z(bv, 11.6, -1.6, 1.6, 2.4, '#tinte')) + aro_z(bv, 9.2, -1, 1, 9.2, '#lisa') + aro_z(bv, 12, 0.6, 1.9, 0.8, '#ambar', brillo='todo')
    E.append(bv((-7.6, -7.6, 1.2), (7.6, 7.6, 1.7), '#estrella', south=fc('#estrella', **ENT, glow=True), sin=('up', 'down', 'east', 'west', 'north'))); return E


def coche(p):
    E = []; a = E.append
    # el parachoques de goma, todo alrededor
    E += aro_y(p, 13.4, 1.6, 5, 2.4, '#goma') + aro_y(p, 13.7, 2.8, 3.8, 0.4, '#acero') + oct_y(p, 11.4, 1.2, 3, '#osc')
    # la carrocería
    a(p((-9.4, 3, 3.6), (9.4, 8.4, 11.6), '#tinte')); a(p((-7.4, 8.4, 4), (7.4, 9.6, 10.4), '#tinte')); a(p((-1.6, 9.6, 3.4), (1.6, 10.2, 11), '#lisa')); a(p((-6, 5, 11), (6, 8, 13), '#tinte'))
    for x in (-1, 1):
        a(p((min(x * 7.6, x * 10.4), 3, -9), (max(x * 7.6, x * 10.4), 8, 4.4), '#tinte')); a(p((min(x * 7.4, x * 10.6), 8, -9), (max(x * 7.4, x * 10.6), 8.8, 4), '#oro')); a(p((min(x * 10.4, x * 10.7), 4.6, -7), (max(x * 10.4, x * 10.7), 6.4, 2), '#lisa')); a(p((x * 5.5 - 1.6, 5.9, 12.6), (x * 5.5 + 1.6, 9.1, 13.5), '#acero', south=fc('#faro', **ENT, glow=True))); a(p((x * 5.4 - 1.2, 5.4, -12.9), (x * 5.4 + 1.2, 7, -12.4), '#rojo', brillo='todo'))
    a(p((-9.4, 3, -12.6), (9.4, 9, -8.8), '#tinte')); a(p((-6.4, 9, -12), (6.4, 15, -9.2), '#tinte')); a(p((-6.6, 15, -12.2), (6.6, 15.8, -9), '#oro')); a(p((-4.6, 3, 11), (4.6, 5, 13.6), '#acero'))
    # el asiento, el salpicadero y la caña del volante
    a(p((-6.8, 3, -9), (6.8, 7.4, -0.6), '#cuero')); a(p((-5.8, 7.4, -9.4), (5.8, 14.4, -8), '#cuero')); a(p((-7.4, 7, 2.4), (7.4, 10, 4.4), '#osc')); a(p((-0.7, 7.6, 2.6), (0.7, 11.4, 4.2), '#acero')); a(p((-1.4, 9, -13), (1.4, 13, -11), '#osc'))
    return tenir(E)


def volante(p):
    return aro_y(p, 3, -0.4, 0.5, 0.8, '#cuero') + [p((-2.4, -0.2, -0.4), (2.4, 0.3, 0.4), '#acero'), p((-0.4, -0.2, -2.4), (0.4, 0.3, 0.2), '#acero')] + oct_y(p, 0.9, -0.3, 0.7, '#rojo')


def pertiga(p):
    return [p((-0.5, 0, -0.5), (0.5, 27.6, 0.5), '#acero'), p((-0.9, 0, -0.9), (0.9, 3, 0.9), '#osc'), p((-3, 27.6, -0.6), (3, 28.2, 0.6), '#oro'), p((-0.3, 28.2, -1.6), (0.3, 28.6, 3), '#acero'), p((-0.7, 12, -0.7), (0.7, 14, 0.7), '#rojo_no')]


def globo(p):
    """Un globo con su nudo: el origen es el nudo."""
    E = []
    for r, y0, y1 in ((0.7, -0.6, 0.6), (1.7, 0.5, 1.6), (2.9, 1.4, 11), (3.8, 2.6, 10), (4.4, 4, 8.8)):
        E += tenir(oct_y(p, r, y0, y1, '#globo'), 'globo')
    return E + [p((-2.4, 8.2, 3.8), (-1, 9.6, 4.3), '#globo_luz')]


def build_partes():
    for n, E in (('vagon', vagon(sv)), ('vagon_morro', morro(sv)), ('vagon_barra', barra(sv)), ('estacion_anden', anden(sv)), ('estacion_arco', arco(sv)), ('estacion_tejado', tejado(sv)), ('estacion_cartel', cartel(sv)), ('noria_cabina', cabina(sv)), ('noria_cubo', cubo()), ('coche_choque', coche(sv)), ('coche_volante', volante(sv)), ('coche_pertiga', pertiga(sv)), ('globo_3d', globo(sv))):
        modelo(n, E)
    # el coche en la mano
    modelo('coche_choque_objeto', coche(sv) + volante(mueve(0, 11.5, 3)), display=UNO | {'gui': {'rotation': [28, 40, 0], 'translation': [0, 1, 0], 'scale': [0.46] * 3}}); objeto('coche_choque', {'parent': N + 'coche_choque_objeto'})
    # un tramo de vía: los dos raíles rojos, el espinazo y las traviesas
    def tramo(p):
        E = []
        for x in (-5.4, 4.4):
            E.append(p((x, 6, -11), (x + 1, 7, 11), '#rojo'))
        E.append(p((-0.9, 0.6, -11), (0.9, 2.4, 11), '#rojo'))
        for z in (-8, 0, 8):
            E += [p((-5, 5.4, z - 0.4), (5, 6, z + 0.4), '#acero'), p((-5.2, 5, z - 0.4), (0.4, 5.8, z + 0.4), '#acero', rot=('z', -45, (-4.9, 5.6, z))), p((-0.4, 5, z - 0.4), (5.2, 5.8, z + 0.4), '#acero', rot=('z', 45, (4.9, 5.6, z)))]
        return E
    modelo('tramo_via_objeto', tramo(sv), display=UNO | {'gui': {'rotation': [28, 40, 0], 'translation': [0, 1.6, 0], 'scale': [0.62] * 3}}); objeto('tramo_via', {'parent': N + 'tramo_via_objeto'})
    # el globo: plano en el inventario, entero en primera persona, y en tercera lo dibuja su capa
    mano = {'firstperson_righthand': {'rotation': [0, 0, 0], 'translation': [1.5, 2, -1], 'scale': [0.42] * 3}, 'firstperson_lefthand': {'rotation': [0, 0, 0], 'translation': [1.5, 2, -1], 'scale': [0.42] * 3}}
    modelo('globo_mano', [sv((-0.15, -8, -0.15), (0.15, 12, 0.15), '#lisa')] + globo(mueve(0, 12, 0)), display=mano)
    json.dump({'textures': {'particle': N + 'fe_globo'}, 'elements': []}, open(f'{px.OUT}/models/item/nada.json', 'w'))
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_feria:item/globo', 'layer1': 'voltaje_feria:item/globo_hilo'}}, open(f'{px.OUT}/models/item/globo_plano.json', 'w'))
    vacio = {'parent': 'voltaje_feria:item/nada'}
    objeto('globo', {'loader': 'neoforge:separate_transforms', 'gui_light': 'front', 'base': {'parent': 'voltaje_feria:item/globo_plano'}, 'perspectives': {'firstperson_righthand': {'parent': N + 'globo_mano'}, 'firstperson_lefthand': {'parent': N + 'globo_mano'}, 'thirdperson_righthand': vacio, 'thirdperson_lefthand': vacio}})
    objeto('algodon_azucar', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_feria:item/algodon_palo', 'layer1': 'voltaje_feria:item/algodon_nube'}})


# ====================================================================== los dibujos planos
def iconos():
    t = Tex(16, 16)
    for y in range(9, 16):
        x = 7 + (y - 9) // 4; t.px(x, y, R(MADERA, 6)); t.px(x + 1, y, R(MADERA, 3))
    save(t, 'algodon_palo', 'item')
    t = Tex(16, 16)
    for y in range(12):
        for x in range(16):
            d = min(math.hypot((x - 7.5) / 5.6, (y - 5.4) / 4.6), math.hypot((x - 5) / 3.4, (y - 7) / 3), math.hypot((x - 10.4) / 3.4, (y - 6.6) / 3), math.hypot((x - 7) / 3.2, (y - 2.6) / 2.6))
            if d < 1:
                g = 255 - 62 * max(0, (x + y * 1.4 - 9) / 14) - (h2(x // 2, y // 2, 9880) > 0.62) * 22 - (d > 0.84) * 34; t.px(x, y, (int(g),) * 3 + (255,))
    save(t, 'algodon_nube', 'item')
    t = Tex(16, 16)
    for y in range(11):
        for x in range(16):
            d = math.hypot((x - 7.5) / 4.6, (y - 4.8) / 5.1)
            if d < 1:
                g = 255 - 90 * max(0, (x - 4 + y * 0.8) / 14) - (d > 0.86) * 40; t.px(x, y, (int(g),) * 3 + (255,))
    t.px(7, 10, (170, 170, 170, 255)); t.px(8, 10, (150, 150, 150, 255)); save(t, 'globo', 'item')
    t = Tex(16, 16)
    for x, y in ((5, 2), (5, 3), (6, 2)):
        t.px(x, y, (255, 255, 255, 230))
    for y, x in ((11, 7), (12, 8), (13, 8), (14, 7), (15, 7)):
        t.px(x, y, (236, 236, 236, 255))
    save(t, 'globo_hilo', 'item')


def via():
    """La textura de la vía, 64x64 en casillas de 16: pintura, acero, cadena, imán, freno, apoyo y liso."""
    t = Tex(64, 64)
    def casilla(cx, cy, q):
        for y in range(16):
            for x in range(16):
                t.px(cx * 16 + x, cy * 16 + y, q.get(x, y))
    casilla(0, 0, tinte(9890)); casilla(1, 0, metal(ACERO, 6, 9891)); q = Tex()
    for y in range(16):
        for x in range(16):
            q.px(x, y, R(ACERO, (7 if (y % 8) in (2, 5) or x in (3, 12) and y % 8 < 6 else 2) if 3 <= x <= 12 else 1))
    casilla(2, 0, q); q = brilla(R(CELESTE, 5), R(CELESTE, 3))
    for i in range(16):
        q.px(i, 7, (255, 255, 255, 255)); q.px(i, 8, (255, 255, 255, 255))
    casilla(3, 0, q); q = brilla(R(ROJO, 4), R(ROJO, 2)); q.hline(0, 15, 8, R(ROJO, 6)); casilla(0, 1, q); q = tinte(9892)
    for y in range(0, 16, 5):
        q.hline(0, 15, y, R(GRISES, 4))
    casilla(1, 1, q); casilla(2, 1, metal(GRISES, 6, 9893, canto=False)); t.img().save(f'{px.OUT}/textures/entity/via.png')


def luces():
    for n, w, f in (('brillo', 64, lambda d: np.dstack([np.clip(1 - d, 0, 1) ** 2.2] * 3)), ('bombilla', 32, None)):
        y, x = np.mgrid[0:w, 0:w]; d = np.hypot(x - (w - 1) / 2, y - (w - 1) / 2) / (w / 2)
        v = np.clip(1 - d, 0, 1) ** 2.2 if f else np.clip(np.clip(1 - d, 0, 1) ** 2.6 * 0.55 + np.clip((0.44 - d) * 9, 0, 1), 0, 1)
        im = np.dstack([v * 255] * 3 + [np.clip(v * 255, 0, 255)]).astype(np.uint8); Image.fromarray(im, 'RGBA').save(f'{px.OUT}/textures/luz/{n}.png')


def gui():
    """Los botones del constructor (16x16, ocho por fila): las diez piezas y los cuatro motores."""
    k = 8; im = Image.new('RGBA', (128 * k, 64 * k)); d = ImageDraw.Draw(im)
    def linea(i, ps, c=(255, 255, 255, 255), g=2.2, punta=True):
        ox, oy = i % 8 * 16, i // 8 * 16; q = [((ox + x) * k, (oy + y) * k) for x, y in ps]; d.line(q, fill=c, width=int(g * k), joint='curve')
        for a in (q[0], q[-1]):
            r = g * k / 2; d.ellipse((a[0] - r, a[1] - r, a[0] + r, a[1] + r), fill=c)
        if punta:
            (x0, y0), (x1, y1) = q[-2], q[-1]; a = math.atan2(y1 - y0, x1 - x0); L = 4.6 * k; f = [(x1 + math.cos(a) * 2.6 * k, y1 + math.sin(a) * 2.6 * k)] + [(x1 - math.cos(a + s * 0.62) * L * 0.62, y1 - math.sin(a + s * 0.62) * L * 0.62) for s in (-1, 1)]
            f = [(x1 + math.cos(a) * 2.8 * k, y1 + math.sin(a) * 2.8 * k), (x1 + math.cos(a + 2.2) * 3.2 * k, y1 + math.sin(a + 2.2) * 3.2 * k), (x1 + math.cos(a - 2.2) * 3.2 * k, y1 + math.sin(a - 2.2) * 3.2 * k)]; d.polygon(f, fill=c)
    arc = lambda cx, cy, r, a, b, n=20: [(cx + r * math.cos(math.radians(a + (b - a) * j / n)), cy + r * math.sin(math.radians(a + (b - a) * j / n))) for j in range(n + 1)]
    A, S = (255, 226, 130, 255), (140, 220, 255, 255)
    linea(0, [(8, 14), (8, 4.5)]); linea(1, [(2, 13), (6, 12), (12, 5)], S); linea(2, [(2, 4), (6, 5), (12, 11.5)], S)
    linea(3, [(11.5, 14)] + arc(5.5, 11, 6, 0, -80), A); linea(4, [(4.5, 14)] + arc(10.5, 11, 6, 180, 260), A); linea(5, [(10.5, 14.5)] + arc(-1, 13, 11.5, 0, -40), A); linea(6, [(5.5, 14.5)] + arc(17, 13, 11.5, 180, 220), A)
    linea(7, [(1, 14), (7, 14)] + arc(8, 8.2, 5.4, 90, -265, 30), (255, 140, 200, 255), 1.9, False)
    linea(8, [(1 + j * 0.47, 8 + 5 * math.sin(j / 30 * 2 * math.pi)) for j in range(31)], (255, 140, 200, 255), 1.9, False); linea(8, [(1, 8), (15, 8)], (255, 255, 255, 120), 0.9, False)
    linea(9, arc(8, 8, 5.4, 60, 350, 30), (130, 240, 150, 255)); linea(10, [(3, 8), (13, 8)], (170, 180, 190, 255), 1.6, False)
    for j in range(3):      # la cadena
        x = 40 + 2.6 + j * 4 + 8; q = ((x - 8 + 8) * k, 21.4 * k, (x + 3.4) * k, 26.6 * k); d.ellipse((q[0] - 8 * k, q[1], q[2] - 8 * k, q[3]), outline=(255, 194, 74, 255), width=int(1.3 * k))
    ox, oy = 4 * 16, 16; d.polygon([((ox + x) * k, (oy + y) * k) for x, y in ((9.5, 1), (3, 9), (7.4, 9), (6, 15), (13, 6.4), (8.4, 6.4))], fill=(70, 216, 240, 255))
    ox = 5 * 16; d.polygon([((ox + 8 + 7 * math.cos(math.radians(22.5 + 45 * j))) * k, (oy + 8 + 7 * math.sin(math.radians(22.5 + 45 * j))) * k) for j in range(8)], fill=(255, 90, 74, 255)); d.rectangle(((ox + 4) * k, (oy + 6.8) * k, (ox + 12) * k, (oy + 9.2) * k), fill=(255, 255, 255, 255))
    im.resize((128, 64), Image.LANCZOS).save(f'{px.OUT}/textures/gui/piezas.png')


def humor():
    """El bocadillo y las seis caras que caben en él: contento, encantado, mareado, caro, aburrido y con hambre."""
    t = Tex(128, 16); bl, bo = (255, 255, 255, 255), (30, 30, 44, 255)
    t.rect(1, 1, 14, 11, bl); t.border(0, 1, 15, 11, bo); t.border(1, 0, 14, 12, bo); t.rect(1, 1, 14, 11, bl); t.rect(5, 12, 8, 12, bl); t.rect(6, 13, 7, 13, bl); t.px(5, 13, bo); t.px(8, 13, bo); t.px(6, 14, bo); t.px(7, 14, bo)
    def pon(i, f, c):
        for y, l in enumerate(f):
            for x, q in enumerate(l):
                if q != '.':
                    t.px(i * 16 + 3 + x, 2 + y, c[q])
    am, os_, ro, ve = (255, 208, 64, 255), (60, 40, 20, 255), (230, 60, 80, 255), (120, 190, 70, 255)
    pon(1, ('..aaaaaa..', '.aaaaaaaa.', '.aoaaaaoa.', '.aoaaaaoa.', '.aaaaaaaa.', '.aoaaaaoa.', '.aaooooaa.', '..aaaaaa..'), dict(a=am, o=os_))
    pon(2, ('.rr....rr.', 'rrrr..rrrr', 'rwrrrrrrrr', 'rrrrrrrrrr', '.rrrrrrrr.', '..rrrrrr..', '...rrrr...', '....rr....'), dict(r=ro, w=bl))
    pon(3, ('..vvvvvv..', '.vvvvvvvv.', '.ovovvovo.', '.vovvvvov.', '.ovovvovo.', '.vvvvvvvv.', '.vvoovoov.', '..ovvovv..'), dict(v=ve, o=os_))
    pon(4, ('...gggg...', '..gGGGGg..', '.gGgggGGg.', '.gGGgGGGg.', '.gGGGgGGg.', '..gGGGGg..', '...gggg...', '..........'), dict(g=(20, 120, 60, 255), G=(70, 220, 120, 255)))
    pon(5, ('..aaaaaa..', '.aaaaaaaa.', '.aoaaaaoa.', '.aaaaaaaa.', '.aaaaaaaa.', '.aaooooaa.', '.aaaaaaaa.', '..aaaaaa..'), dict(a=(196, 196, 206, 255), o=os_))
    pon(6, ('..pppppp..', '.pppppppp.', '.ppPPpppp.', '.pppppPpp.', '..pppppp..', '....mm....', '....mm....', '....mm....'), dict(p=(255, 150, 200, 255), P=(255, 200, 226, 255), m=(150, 107, 67, 255)))
    t.img().save(f'{px.OUT}/textures/entity/humor.png')


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1560), (92, 116, 136, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, (n, e, cy) in enumerate((('estacion_montana_objeto', 15, 9), ('noria_objeto', 15, 9), ('cabina_choque_objeto', 14, 9), ('taquilla_objeto', 11, 14), ('puesto_algodon_objeto', 12, 12))):
        pon([(N + n, 0, 0)], i * 344, 0, 344, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('vagon', 9.5, 9, 330), ('vagon', 9.5, 9, 150), ('coche_choque', 11, 9, 330), ('noria_cabina', 9, 14, 330), ('taquilla_toldo', 9, 8, 330))):
        pon([(N + n, 0, 0)] + ([(N + 'vagon_morro', 0, 0), (N + 'vagon_barra', 0, 0)] if n == 'vagon' else []), i * 344, 344, 344, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('estacion_arco', 6, 8, 340), ('estacion_tejado', 6, 24, 330), ('estacion_cartel', 6, 8, 340), ('estacion_anden', 6, 4, 330), ('noria_cubo', 11, 8, 340), ('martillo_feria_objeto', 8.6, 18, 335), ('martillo_mazo', 14, 9, 330), ('globo_3d', 16, 5, 330), ('tramo_via_objeto', 12, 4, 330))):
        pon([(N + n, 0, 0)], i * 172, 690, 172, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('peluche_creeper', 13, 7, 335), ('peluche_vaca', 13, 7, 335), ('peluche_dino', 13, 7, 330), ('peluche_pato', 13, 7, 330), ('poste_luces_punta', 11, 8, 335), ('pista_choque', 9, 8, 335), ('algodon_nube', 14, 5, 330), ('coche_volante', 20, 1, 330))):
        pon([(N + n, 0, 0)], i * 215, 910, 215, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    x = 10
    for d, k in (('gui/piezas', 6), ('entity/humor', 5), ('entity/via', 3), ('luz/bombilla', 3)):
        q = Image.open(f'{px.OUT}/textures/{d}.png').convert('RGBA'); q = q.resize((q.width * k, q.height * k), 0); im.paste(q, (x, 1140), q); x += q.width + 10
    x = 800
    for d in ('algodon_palo', 'algodon_nube', 'globo', 'globo_hilo'):
        q = Image.open(f'{px.OUT}/textures/item/{d}.png').convert('RGBA').resize((112, 112), 0); im.paste(q, (x, 1350), q); x += 120
    im.convert('RGB').save(salida)


def build():
    texturas(); build_mandos(); build_taquilla(); build_algodon(); build_martillo(); build_poste(); build_peluches(); build_partes(); via(); luces(); gui(); humor()
    if 'sin' not in sys.argv:
        iconos()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

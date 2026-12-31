"""Las texturas y los modelos de Voltaje: Cocina: acero de cocina profesional, madera clara, ladrillo y mucha luz cálida.   python3 arte_cocina.py [ver X.png]
Los platos están en comida_cocina.py, que se ejecuta desde aquí.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
import arte_planeta as ap

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cocina', 'src', 'main', 'resources', 'assets', 'voltaje_cocina'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/mob_effect', 'textures/luz', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from arte_planeta import ACERO, BLANCO, CELESTE, ENT, GIRO, NARANJA, ROJO, VERDE, aro_y, aro_z, brilla, bv, estado, marco, metal, modelo, objeto, oct_x, oct_y, sv, tira
from geo import fc
from px import R, Tex, h2, ramp, save

N = ap.N = 'voltaje_cocina:block/'
B = ap.B
INOX = ramp('#4a5158', '#626a72', '#7b848c', '#949da5', '#acb5bc', '#c3cbd0', '#d8dee1', '#eaeeef', '#f8fafa')
CLARA = ramp('#4a2f18', '#6b4526', '#8d6036', '#ad7c48', '#c8985e', '#dcb27a', '#ecca98', '#f7e0b8')      # madera de tajo
NOGAL = ramp('#1e120a', '#321e11', '#48301c', '#604228', '#785536', '#916a46', '#aa825a')
ORO = ramp('#4a2e06', '#75490a', '#a86d10', '#d6961c', '#f2bb34', '#ffd968', '#fff0ae')
COBRE = ramp('#3a1408', '#5e2410', '#8a3a1a', '#b45428', '#d6743c', '#ee9a5c', '#ffc48c')
CREMA = ramp('#5a4c3a', '#7d6d55', '#a08f73', '#c2b295', '#dccfb4', '#eee4cc', '#f8f2e0', '#fffdf4')
LADRILLO = ramp('#3a1610', '#5a241a', '#7c3524', '#9c4830', '#b85e40', '#d07a56', '#e49a74')
GRISES = ramp('#707070', '#8c8c8c', '#a4a4a4', '#bababa', '#cecece', '#e0e0e0', '#f0f0f0', '#ffffff')
CUERO = ramp('#101013', '#1a1a1f', '#26262c', '#34343c', '#45454f', '#5a5a66', '#727280')
AZUL = ramp('#0a1430', '#12224e', '#1c3474', '#2a4c9e', '#4068c4', '#648ce2', '#9cb8f6')
ROSA = ramp('#3c0a24', '#66123e', '#981f5e', '#cc3a84', '#ee62a6', '#ff96c6', '#ffcde4')
FUEGO = ramp('#5a0e04', '#a02406', '#e04c0a', '#ff8418', '#ffb838', '#ffe478', '#fffad0')
OCRE = ramp('#4a2c08', '#74480e', '#a26a18', '#cc9028', '#e8b440', '#f8d468', '#fdea9c')
T = ap.T
T.clear()


def pon(n, t):
    """Guarda una textura y la apunta con su nombre corto."""
    T[n] = 'co_' + n; save(t, 'co_' + n)


def mueve_(fs, n, tiempo, inter=False):
    T[n] = 'co_' + n; tira(fs, 'co_' + n, tiempo, inter)


UNO = {'gui': {'rotation': [28, 40, 0], 'translation': [0, 0, 0], 'scale': [0.6] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.25] * 3}, 'fixed': {'scale': [0.5] * 3},
       'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4] * 3}}


def pose(giro=(28, 40, 0), sube=0, talla=0.6, **otras):
    d = {k: dict(v) for k, v in UNO.items()}; d['gui'] = {'rotation': list(giro), 'translation': [0, sube, 0], 'scale': [talla] * 3}; d.update(otras); return d


def mueve(dx, dy, dz, g=1.0):
    def f(f_, t, tex, rot=None, **k):
        return sv((f_[0] * g + dx, f_[1] * g + dy, f_[2] * g + dz), (t[0] * g + dx, t[1] * g + dy, t[2] * g + dz), tex, rot=(rot[0], rot[1], (rot[2][0] * g + dx, rot[2][1] * g + dy, rot[2][2] * g + dz)) if rot else None, **k)
    return f


def escala(E, g, dy=0.0, dx=0.0, dz=0.0):
    r = []
    for e in E:
        q = lambda v: [round((v[0] - 8) * g + 8 + dx, 3), round(v[1] * g + dy, 3), round((v[2] - 8) * g + 8 + dz, 3)]
        r.append(dict(e, **{'from': q(e['from']), 'to': q(e['to']), **({'rotation': dict(e['rotation'], origin=q(e['rotation']['origin']))} if 'rotation' in e else {})}))
    return r


def tenir(E, *texs):
    for e in E:
        for k in e['faces'].values():
            if k['texture'][1:] in (texs or ('tinte', 'mantel', 'cojin')):
                k['tintindex'] = 0
    return E


def activa(nombre, cuerpo, rt='minecraft:cutout'):
    for c, n in ((False, ''), (True, '_activa')):
        modelo(nombre + n, cuerpo(c), rt=rt)
    estado(nombre, {'variants': {f'activa={str(a).lower()},facing={f}': B(nombre + ('_activa' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}})


def mueble(nombre, E, rt='minecraft:cutout', display=None):
    modelo(nombre, E, rt=rt); estado(nombre, {'variants': {f'facing={f}': B(nombre, y=g) for f, g in GIRO.items()}}); como_objeto(nombre, E, display, rt)


def como_objeto(nombre, E, display=None, rt='minecraft:cutout'):
    modelo(nombre + '_objeto', E, rt=rt, display=display or UNO); objeto(nombre, {'parent': N + nombre + '_objeto'})


# ====================================================================== las texturas
def granel(r, base, amp, seed, *motas, grano=1):
    """Una masa con grano: motas = (rampa, índice, cuántas)."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            c = R(r, base + (h2(x // grano, y // grano, seed) - 0.5) * 2 * amp)
            for i, (m, k, q) in enumerate(motas):
                if h2(x, y, seed + 7 + i) < q:
                    c = R(m, k)
            t.px(x, y, c)
    return t


def inox(base=5, seed=1, canto=True):
    """Acero inoxidable cepillado: rayitas a lo ancho y un reflejo suave en diagonal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = base + (h2(x // 6, y, seed) - 0.5) * 1.1 + 0.9 * max(0, 1 - abs((x + y * 0.6) % 16 - 7) / 4) - 0.25
            t.px(x, y, R(INOX, max(0, min(8, k))))
    if canto:
        t.hline(0, 15, 0, R(INOX, min(8, base + 2))); t.vline(0, 0, 15, R(INOX, min(8, base + 1))); t.hline(0, 15, 15, R(INOX, base - 2)); t.vline(15, 0, 15, R(INOX, base - 1))
    return t


def panel_inox():
    t = inox(5, 21); t.border(2, 2, 13, 13, R(INOX, 2), R(INOX, 8)); t.rect(3, 3, 12, 12, R(INOX, 4))
    for y in range(3, 13):
        for x in range(3, 13):
            t.px(x, y, R(INOX, 4.2 + (h2(x // 5, y, 22) - 0.5)))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(ACERO, 5)); t.px(x, min(15, y + 1), R(ACERO, 3))
    return t


def tablas(r, seed, ancho=4, de_pie=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            a, b = (y, x) if de_pie else (x, y); tab = b // ancho
            k = 4 + (h2(a // 4 + tab * 9, b, seed) - 0.5) * 1.4 + (h2(3, tab, seed + 1) - 0.5) * 1.2 - (b % ancho == ancho - 1) * 1.5 + (b % ancho == 0) * 0.6
            t.px(x, y, R(r, k))
    return t


def tajo():
    """Tabla de cortar: cuadraditos de testa, con cortes de cuchillo."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            c = (x // 4 + y // 4) % 2; t.px(x, y, R(CLARA, 4.6 + c * 0.8 + (h2(x, y // 2, 31) - 0.5) * 0.8 - (x % 4 == 3 or y % 4 == 3) * 0.5))
    for x0, y0, n, d in ((3, 5, 6, 1), (8, 11, 5, -1), (10, 4, 4, 1), (2, 12, 4, 0)):
        for i in range(n):
            t.px(x0 + i, y0 + (i // 2) * d, R(CLARA, 2.6))
    return t


def puerta_madera():
    t = tablas(NOGAL, 41, 16, True)
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NOGAL, 3.4 + (h2(x, y // 5, 42) - 0.5) * 1.2))
    t.border(0, 0, 15, 15, R(NOGAL, 5), R(NOGAL, 1)); t.border(2, 2, 13, 13, R(NOGAL, 1), R(NOGAL, 5)); return t


def vitro(vivo, fr=0):
    """El cristal de la cocina, con su círculo: al rojo cuando está encendida."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5); k = 1.1 + 0.8 * max(0, 1 - abs((x + y) % 32 - 12) / 4)
            c = R(CUERO, k)
            if d < 11.5:
                if vivo:
                    p = 0.5 + 0.5 * math.sin(d * 2.2 - fr * math.pi / 4); c = R(FUEGO, 1.2 + 2.6 * p * (d < 10.6)) if d % 2.6 < 1.7 else R(FUEGO, 1)
                elif abs(d - 10.8) < 0.7 or abs(d - 6) < 0.6:
                    c = R(CUERO, 5)
            t.px(x, y, c)
    for i in range(4):
        t.px(25 + i % 2 * 2, 28 + i // 2 * 2, R(ROJO, 5) if vivo else R(CUERO, 5))
    t.border(0, 0, 31, 31, R(INOX, 7), R(INOX, 3)); return t


def ventana(vivo, fr=0):
    """La puerta del horno: un cristal oscuro, y con luz se ve la bandeja y la resistencia."""
    t = Tex(); t.rect(0, 0, 15, 15, R(CUERO, 1))
    for y in range(1, 15):
        for x in range(1, 15):
            if vivo:
                t.px(x, y, R(FUEGO, 2.2 + 1.4 * (1 - abs(y - 7) / 7) + 0.4 * math.sin(fr * 0.8 + x)))
            else:
                t.px(x, y, R(CUERO, 1.3 + 1.6 * max(0, 1 - abs((x + y) - 13) / 2.4)))
    for y in (5, 10):
        t.hline(1, 14, y, R(ACERO, 6 if vivo else 3))
    t.border(0, 0, 15, 15, R(INOX, 6), R(INOX, 2)); return t


def ladrillos(seed=61, r=LADRILLO, junta=None):
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = y // 4; q = (x + (4 if f % 2 else 0)) % 16; b = q // 8 + f * 3; k = 3 + (h2(b, f, seed) - 0.5) * 2 + (h2(x, y, seed + 1) - 0.5) * 0.9 + (y % 4 == 0) * 0.5
            t.px(x, y, (junta or R(CREMA, 2)) if y % 4 == 3 or q % 8 == 7 else R(r, k))
    return t


def aceite(fr, n=8):
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = fr / n * 2 * math.pi; v = math.sin(x * 0.8 + a) + math.sin(y * 0.9 - a) + math.sin((x + y) * 0.5 + a); t.px(x, y, R(OCRE, 3.4 + v * 0.55))
    for i in range(7):
        x, y = int(h2(i, fr // 2, 71) * 15), int(h2(i, fr // 2, 72) * 15); t.px(x, y, R(OCRE, 6)); t.px(x + 1, y, R(OCRE, 5)); t.px(x, y + 1, R(OCRE, 2))
    return t


def fuego_t(fr, n=8):
    t = Tex()
    for x in range(16):
        h = 7 + 5 * math.sin(x * 0.9 + fr * math.pi / 4) * 0.6 + 4 * (h2(x, fr, 81) - 0.4)
        for y in range(16):
            q = (15 - y) / max(3, h)
            if q < 1:
                t.px(x, y, R(FUEGO, 5.6 - q * 4.4))
    return t


def cristal(c=(196, 230, 244), a=46):
    t = Tex(); t.rect(0, 0, 15, 15, (*c, a)); t.border(0, 0, 15, 15, (*[min(255, v + 30) for v in c], 150), (*[max(0, v - 46) for v in c], 130))
    for i in range(3, 13):
        t.px(i, 15 - i, (255, 255, 255, 110)); t.px(i + 1, 15 - i, (255, 255, 255, 70))
    return t


def malla(r=INOX, k=5):
    t = Tex()
    for y in range(16):
        for x in range(16):
            if x % 3 == 0 or y % 3 == 0 or y == 15 or x == 15:
                t.px(x, y, R(r, k + (x % 3 == 0) - (y > 12)))
    return t


def mantel():
    """El mantel de cuadros, en gris: el color lo pone el juego."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            a, b = x // 2 % 2, y // 2 % 2; k = 7 if a and b else 3.4 if not a and not b else 5.4; t.px(x, y, R(GRISES, k + (h2(x, y, 91) - 0.5) * 0.5))
    return t


def cojin():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5; k = 6.4 - 2.6 * d ** 4 - (h2(x, y, 92) - 0.5) * 0.5 - (x in (7, 8) and y in (7, 8)) * 3; t.px(x, y, R(GRISES, k))
    return t


def porcelana(filo=True):
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5) / 16; k = 7.4 - 1.5 * (0.6 < d < 0.68) - 0.6 * max(0, (x + y - 34) / 30) - (d > 0.95) * 1.2
            t.px(x, y, R(BLANCO, 8 + (k - 7)) if not (filo and 0.83 < d < 0.9) else R(NARANJA, 5))
    return t


def pantalla_chef(fr, n=8, vivo=True):
    """La pantallita del robot cocinero: un plato humeando y la barra."""
    t = Tex(); t.rect(0, 0, 15, 15, (12, 16, 24, 255)); c = R(CELESTE, 5) if vivo else R(CELESTE, 1)
    t.hline(4, 11, 9, c); t.hline(3, 12, 8, c)
    for i, x in enumerate((5, 8, 10)):
        for j in range(4):
            t.px(x + (1 if (j + fr + i) % 4 < 2 else 0), 3 + j, c if vivo else (24, 40, 56, 255))
    for x in range(2, 14):
        t.px(x, 12, R(NARANJA, 5) if vivo and x - 2 <= fr / n * 12 else (40, 48, 60, 255))
    t.border(0, 0, 15, 15, R(INOX, 5), R(INOX, 2)); return t


def cara(cual):
    """Las caras del robot camarero, en 32x24 dentro de una de 32x32: gato dormido, contento, con prisa, con mimos y con hambre."""
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (10, 14, 22, 255)); c = (120, 232, 255, 255); m = {0: (70, 100, 130, 255), 3: (255, 130, 190, 255), 4: (255, 120, 90, 255)}.get(cual, c)
    def ojo(x, f):
        for y, l in enumerate(f):
            for i, q in enumerate(l):
                if q == 'x':
                    t.px(x + i, 9 + y, m)
    o = {0: ('......', '......', '......', 'x....x', '.xxxx.', '......'), 1: ('.xxxx.', 'xxxxxx', 'xxxxxx', 'xxxxxx', 'xxxxxx', '.xxxx.'), 2: ('xxxxxx', '.xxxxx', '..xxxx', '..xxxx', '.xxxxx', '......'),
         3: ('.x..x.', 'xxxxxx', 'xxxxxx', '.xxxx.', '..xx..', '......'), 4: ('.xxxx.', 'xx..xx', 'x.xx.x', 'x....x', 'xx..xx', '.xxxx.')}[cual]
    ojo(5, o); ojo(21, tuple(l[::-1] for l in o) if cual == 2 else o)
    if cual == 1:
        for x in (7, 23):
            t.px(x, 10, (255, 255, 255, 255)); t.px(x + 1, 10, (255, 255, 255, 255))
    for x, y in ((15, 16), (16, 16), (14, 15), (15, 15), (16, 15), (17, 15)):
        t.px(x, y, (255, 150, 190, 255) if cual else m)
    for x, y in (((13, 18), (14, 19), (15, 18), (16, 18), (17, 19), (18, 18)) if cual != 4 else ((14, 20), (15, 19), (16, 19), (17, 20))):
        t.px(x, y, m)
    for y in (15, 18):
        t.hline(2, 6, y, tuple(int(v * 0.6) for v in m[:3]) + (255,)); t.hline(25, 29, y, tuple(int(v * 0.6) for v in m[:3]) + (255,))
    if cual == 3:
        for x in (3, 26):
            t.rect(x, 20, x + 2, 21, (255, 110, 150, 255))
    if cual == 4:      # la pila vacía
        t.border(12, 23, 19, 26, m); t.px(20, 24, m); t.px(20, 25, m); t.rect(13, 24, 13, 25, m)
    t.border(0, 0, 31, 31, (30, 40, 56, 255)); return t


def estrella_t(vivo=True):
    """La placa: una estrella de cinco puntas con un rayo dentro."""
    t = Tex(32, 32); cx, cy = 15.5, 16.5; ps = [(cx + (14 if i % 2 == 0 else 6) * math.sin(i * math.pi / 5), cy - (14 if i % 2 == 0 else 6) * math.cos(i * math.pi / 5)) for i in range(10)]
    def dentro(x, y, g=1.0):
        q = [(cx + (a - cx) * g, cy + (b - cy) * g) for a, b in ps]; d = False; j = 9
        for i in range(10):
            (xi, yi), (xj, yj) = q[i], q[j]
            if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                d = not d
            j = i
        return d
    for y in range(32):
        for x in range(32):
            if dentro(x, y):
                g = math.degrees(math.atan2(x - cx, cy - y)) % 72; t.px(x, y, R(ORO, 2) if not dentro(x, y, 0.86) else R(ORO, 5.4 if g < 36 else 3.8))
    for y, l in enumerate(('....xx', '...xx.', '..xx..', '.xxxxx', '...xx.', '..xx..', '.xx...', '.x....')):
        for x, q in enumerate(l):
            if q == 'x':
                t.px(13 + x, 12 + y, R(CELESTE, 6)); t.px(13 + x + (l[x + 1:x + 2] != 'x'), 12 + y, R(CELESTE, 4)) if l[x + 1:x + 2] != 'x' else None
    return t


def texturas():
    for n, t in (('lisa', inox()), ('panel', panel_inox()), ('osc', metal(ACERO, 3, 11)), ('acero', inox(3, 12)), ('graf', metal(ACERO, 1, 13, canto=False)), ('blanca', metal(BLANCO, 8, 14)), ('oro', metal(ORO, 4, 15)), ('cobre', metal(COBRE, 4, 16)),
                 ('naranja', metal(NARANJA, 4, 17)), ('madera', tablas(CLARA, 18)), ('nogal', tablas(NOGAL, 19)), ('puerta', puerta_madera()), ('tajo', tajo()), ('piedra', granel(CREMA, 3, 0.8, 23, (CREMA, 1, 0.08))), ('ladrillo', ladrillos()), ('hollin', ladrillos(63, CUERO, R(CUERO, 0))),
                 ('malla', malla()), ('cristal', cristal()), ('mantel', mantel()), ('cojin', cojin()), ('tinte', metal(GRISES, 6, 24)), ('plato', porcelana()), ('loza', metal(BLANCO, 8, 25, canto=False)), ('negro', granel(CUERO, 1.4, 0.7, 26)), 
                 ('estrella', estrella_t()), ('lena', tablas(NOGAL, 27, 16)), ('tela', granel(BLANCO, 8.2, 0.7, 28))):
        pon(n, t)
    for n, r, a, b in (('ambar', FUEGO, 4, 3), ('rojo', ROJO, 5, 4), ('verde', VERDE, 5, 4), ('cian', CELESTE, 5, 4), ('calor', FUEGO, 5, 4)):
        pon(n, brilla(R(r, a), R(r, b))); pon(n + '_no', brilla(R(r, 0.6), R(r, 0)))
    pon('vitro', vitro(False)); mueve_([vitro(True, i) for i in range(8)], 'vitro_si', 3); pon('ventana', ventana(False)); mueve_([ventana(True, i) for i in range(8)], 'ventana_si', 4)
    mueve_([aceite(i) for i in range(8)], 'aceite', 4); mueve_([fuego_t(i) for i in range(8)], 'fuego', 2); pon('pant_chef', pantalla_chef(0, vivo=False)); mueve_([pantalla_chef(i) for i in range(8)], 'pant_chef_si', 5)
    for i in range(5):
        pon(f'cara_{i}', cara(i))
    # el frente de la caja: un cartel apagado donde el juego escribe
    t = Tex(); t.rect(0, 0, 15, 15, (14, 18, 26, 255)); t.border(0, 0, 15, 15, R(ORO, 5), R(ORO, 2)); pon('cartel', t)
    # las teclas de la caja
    t = metal(ACERO, 2, 32)
    for y in range(3):
        for x in range(4):
            c = BLANCO if x < 3 else (ROJO, ORO, VERDE)[y]; t.rect(1 + x * 4, 2 + y * 5, 2 + x * 4, 4 + y * 5, R(c, 7 if c is BLANCO else 4)); t.hline(1 + x * 4, 2 + x * 4, 5 + y * 5, R(ACERO, 0))
    pon('teclas', t)
    # la pantalla de pedidos
    t = Tex(); t.rect(0, 0, 15, 15, (12, 16, 24, 255))
    for y in range(0, 16, 2):
        t.hline(0, 15, y, (15, 20, 30, 255))
    pon('fondo', t)
    # el azulejo y el damero son bloques enteros
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = y // 4; q = (x + (4 if f % 2 else 0)) % 8; k = 8 + (y % 4 == 0) * 0.9 + (q == 0) * 0.6 - (h2((x + (4 if f % 2 else 0)) // 8, f, 33) > 0.7) * 0.7; t.px(x, y, R(CREMA, 3) if y % 4 == 3 or q == 7 else R(BLANCO, k))
    save(t, 'azulejo_cocina'); t = Tex()
    for y in range(16):
        for x in range(16):
            c = (x // 8 + y // 8) % 2; a, b = x % 8, y % 8; k = 0.7 * max(0, 1 - abs(a + b - 5) / 2) + (a == 0 or b == 0) * 0.5 - (a == 7 or b == 7) * 0.9; t.px(x, y, R(BLANCO, 7.6 + k) if c else R(CUERO, 1.6 + k))
    save(t, 'suelo_damero')
    T['particle'] = 'co_lisa'


# ====================================================================== la cocina
def patas(p=sv, x=6.6, z=6.6, tex='#osc'):
    return [p((a * x - 0.9, 0, b * z - 0.9), (a * x + 0.9, 2, b * z + 0.9), tex) for a in (-1, 1) for b in (-1, 1)]


def tirador(y, x0=-3, x1=3, z=7.2, tex='#acero'):
    return [sv((x0, y, z), (x1, y + 0.8, z + 0.9), tex), sv((x0, y, z - 0.6), (x0 + 0.8, y + 0.8, z), tex), sv((x1 - 0.8, y, z - 0.6), (x1, y + 0.8, z), tex)]


def armario(alto=13, frente='#panel'):
    """Un mueble de acero con su zócalo, sus vigas y dos puertas."""
    E = [sv((-6.6, 0, -7), (6.6, 1.6, 5.8), '#graf'), sv((-7, 1.6, -7.4), (7, alto, 6.6), '#lisa', south=frente, east='#panel', west='#panel')]
    return E + marco(sv, (-7.6, 1.4, -7.8), (7.6, alto, 7), 1, '#acero')


def ruedecillas(v, y, xs, reloj, z=7.4):
    """Los mandos redondos con su raya, y el reloj."""
    E = []
    for i, x in enumerate(xs):
        w = 1.15 * math.tan(math.pi / 8)
        for g in (0, 45):
            rot = ('z', g, (x, y, 0)) if g else None
            E += [sv((x - 1.15, y - w, z - 0.3), (x + 1.15, y + w, z + 0.7), '#negro', rot=rot), sv((x - w, y - 1.15, z - 0.3), (x + w, y + 1.15, z + 0.7), '#negro', rot=rot)]
        E.append(sv((x - 0.18, y, z + 0.7), (x + 0.18, y + 1, z + 0.85), '#blanca', rot=('z', (0, 45, -45)[i % 3] if v else 0, (x, y, 0))))
    if reloj:
        E.append(sv((reloj[0], y - 1.1, z - 0.2), (reloj[1], y + 1.1, z + 0.3), '#graf', south=fc('#rojo' if v else '#rojo_no', uv=[4, 4, 12, 9], glow=v)))
    return E


def encimera():
    E = armario(13.4, '#graf')
    for s in (-1, 1):
        a, b = sorted((s * 0.3, s * 6.5)); E.append(sv((a, 2.6, 6.6), (b, 12.2, 7.3), '#puerta', south=fc('#puerta', **ENT))); a, b = sorted((s * 1, s * 1.7)); E.append(sv((a, 6.6, 7.3), (b, 9.6, 8), '#acero'))
    E.append(sv((-8, 13.4, -8), (8, 15.2, 8), '#lisa')); E.append(sv((-8, 15.2, -8), (8, 16.6, -6.9), '#lisa'))
    E += [sv((-5.6, 15.2, -4.6), (5.6, 16.5, 5), '#tajo', up=fc('#tajo', **ENT)), sv((-5.2, 15.21, 5), (5.2, 16.2, 5.6), '#acero')]
    # el trapo colgando y el cuchillo clavado en el soporte de atrás
    E += [sv((3.4, 9.6, 8), (6.8, 14.4, 8.35), '#mantel_rojo'), sv((3.4, 13.9, 6.9), (6.8, 15.45, 8.35), '#mantel_rojo')]
    E += [sv((5, 15.2, -6.8), (7, 17.6, -4.8), '#loza'), sv((5.4, 17.6, -6.4), (6.6, 20.6, -6), '#acero'), sv((5.6, 17.6, -5.8), (6.2, 21.4, -5.2), '#madera')]
    return E


def cocina(v):
    s = '_si' if v else ''
    E = armario(14.6, '#graf') + [sv((-5.6, 2.6, 6.6), (5.6, 10.2, 7.5), '#acero', south=fc('#ventana' + s, **ENT, glow=v)), sv((-6.6, 10.9, 6.6), (6.6, 14.2, 7.4), '#acero')] + ruedecillas(v, 12.55, (-5, -2.2, 0.6), (3, 6))
    E += tirador(9.6, -4.6, 4.6, 7.9); E.append(sv((-8, 14.6, -8), (8, 16, 8), '#lisa', up=fc('#vitro' + s, **ENT, glow=v))); E.append(sv((-7.6, 16, -8), (7.6, 16.8, -7.1), '#acero')); return E


def freidora(v):
    E = [sv((-6.6, 0, -7), (6.6, 1.6, 5.8), '#graf'), sv((-7, 1.6, -7.4), (7, 12, 6.6), '#lisa', south='#panel', east='#panel', west='#panel', up='#graf')] + marco(sv, (-7.6, 1.4, -7.8), (7.6, 12.6, 7), 1, '#acero')
    # la cuba, abierta por arriba
    for f, t in (((-7.6, 12, -7.8), (7.6, 16.4, -5)), ((-7.6, 12, 5), (7.6, 16.4, 7)), ((-7.6, 12, -5), (-5, 16.4, 5)), ((5, 12, -5), (7.6, 16.4, 5))):
        E.append(sv(f, t, '#lisa'))
    E += [sv((-5, 12, -5), (5, 14.2, 5), '#aceite', up=fc('#aceite', uv=[0, 0, 10, 10], glow=v)), sv((-7.6, 16.4, -7.8), (7.6, 17, -6.8), '#naranja'), sv((-7.6, 16.4, 6), (7.6, 17, 7), '#naranja'), sv((-7.6, 16.4, -6.8), (-6.6, 17, 6), '#naranja'), sv((6.6, 16.4, -6.8), (7.6, 17, 6), '#naranja')]
    E += ruedecillas(v, 9.7, (-4.4, -1.6), None) + [sv((1.6, 8, 6.6), (5.6, 11.4, 7.5), '#acero', south=fc('#ambar' if v else '#ambar_no', **ENT, glow=v))]
    E += [sv((-1, 3, 6.6), (1, 5, 8), '#cobre'), sv((-0.7, 2, 7.4), (0.7, 3, 8.8), '#cobre'), sv((-2, 5, 7), (2, 5.7, 7.8), '#rojo_no')]; return E


def horno(v):
    """El horno de lena: la mesa de piedra, la cúpula de ladrillo, el arco y la chimenea; debajo, la lena."""
    E = patas(sv, 6.6, 6.6, '#osc') + [sv((-7.6, 1.6, -7.6), (7.6, 2.6, 7.2), '#acero')] + [sv((a * 6.8 - 0.8, 2.6, b * 6.4 - 0.8), (a * 6.8 + 0.8, 7, b * 6.4 + 0.8), '#osc') for a in (-1, 1) for b in (-1, 1)]
    for i, (x, y) in enumerate(((-4, 3.6), (-1.6, 3.6), (0.8, 3.6), (3.4, 3.6), (-2.8, 5.4), (-0.4, 5.4), (2.2, 5.4))):
        E.append(sv((x - 1, y - 1, -6), (x + 1, y + 0.9, 5.4 + (i % 3) * 0.5), '#lena', south=fc('#tajo', uv=[1, 1, 7, 7])))
    E.append(sv((-7.9, 7, -7.8), (7.9, 9, 8), '#piedra'))
    L = '#ladrillo'
    E += [sv((-7.4, 9, -7.4), (-5.4, 15, 6), L, east='#hollin'), sv((5.4, 9, -7.4), (7.4, 15, 6), L, west='#hollin'), sv((-5.4, 9, -7.4), (5.4, 15, -5.6), L, south='#hollin'), sv((-5.4, 9, -5.6), (5.4, 9.05, 6), '#hollin')]
    E += [sv((-6.6, 15, -6.8), (6.6, 17, 5.4), L, down='#hollin'), sv((-5, 17, -5.6), (5, 18.6, 4), L), sv((-3, 18.6, -4), (3, 19.6, 2.4), L)]
    # el arco de la boca
    E += [sv((-5.4, 14, 5), (5.4, 15.2, 6.6), L), sv((-5.4, 13, 5.2), (-4, 14, 6.4), L), sv((4, 13, 5.2), (5.4, 14, 6.4), L), sv((-5.8, 9, 6), (-4.6, 13.6, 7), '#piedra'), sv((4.6, 9, 6), (5.8, 13.6, 7), '#piedra'), sv((-5.8, 13.6, 6), (5.8, 15, 7), '#piedra'), sv((-1.2, 13.4, 6), (1.2, 15.6, 7.3), '#cobre')]
    E += [sv((-2, 17.6, -6.6), (2, 23, -2.6), '#acero'), sv((-2.5, 21.6, -7.1), (2.5, 22.6, -2.1), '#cobre')]
    if v:
        E += [sv((-4.6, 9.05, -5), (4.6, 13.4, -4.9), '#fuego', sin=('up', 'down', 'east', 'west'), south=fc('#fuego', **ENT, glow=True)), sv((-5.2, 9.05, -4.6), (-5.1, 12.4, 2), '#fuego', sin=('up', 'down', 'north', 'south'), east=fc('#fuego', **ENT, glow=True)), sv((5.1, 9.05, -4.6), (5.2, 12.4, 2), '#fuego', sin=('up', 'down', 'north', 'south'), west=fc('#fuego', **ENT, glow=True))]
    E += [sv((5.9, 10.4, 6), (7.3, 11.8, 6.7), '#ambar' if v else '#ambar_no', brillo='todo' if v else ())]; return E


def pase(v):
    """El pase: abierto por delante para los platos vacíos, y arriba las tres lámparas de calor."""
    E = [sv((-7.6, 0, -7.8), (7.6, 1.6, 6.6), '#graf'), sv((-7.6, 1.6, -7.8), (7.6, 4.6, 7), '#lisa', south='#panel'), sv((-7.6, 4.6, -7.8), (7.6, 14.4, -4), '#lisa', south='#acero'), sv((-7.6, 4.6, -4), (-6.4, 14.4, 7), '#lisa'), sv((6.4, 4.6, -4), (7.6, 14.4, 7), '#lisa')]
    E += marco(sv, (-7.8, 1.4, -8), (7.8, 14.6, 7.2), 1, '#acero') + [sv((-8, 14.4, -8), (8, 16, 8), '#lisa'), sv((-8, 14.6, 8), (8, 15.6, 8.4), '#ambar' if v else '#ambar_no', brillo='todo' if v else ())]
    for s in (-1, 1):
        E += [sv((s * 7.2 - 0.6, 16, -0.6), (s * 7.2 + 0.6, 29, 0.6), '#acero'), sv((s * 7.2 - 1.1, 16, -1.1), (s * 7.2 + 1.1, 17, 1.1), '#osc')]
    E.append(sv((-8, 28.4, -1), (8, 30, 1), '#nogal')); E.append(sv((-7.4, 28.2, 1), (7.4, 29.4, 1.5), '#acero'))
    for i, x in enumerate((-5, 0, 5)):
        E += [sv((x - 0.3, 26.6, -0.3), (x + 0.3, 28.4, 0.3), '#negro'), sv((x - 1.1, 25.6, -1.1), (x + 1.1, 26.8, 1.1), '#cobre')] + oct_y(sv, 2.1, 23.8, 25.6, '#cobre', c=(x, 0)) + [sv((x - 1.2, 23.2, -1.2), (x + 1.2, 23.9, 1.2), '#calor' if v else '#calor_no', brillo='todo' if v else ())]
        if i < 2:       # las comandas colgadas
            E.append(sv((x + 1.2, 25.4, 1.5), (x + 3.4, 28.8, 1.6), '#tela'))
    return E


def chef(v):
    s = '_si' if v else ''
    E = armario(13.4, '#graf') + [sv((-6.4, 2.6, 6.6), (-0.4, 12.2, 7.3), '#puerta', south=fc('#puerta', **ENT)), sv((0.4, 6.2, 6.6), (6.4, 12.2, 7.4), '#acero', south=fc('#pant_chef' + s, **ENT, glow=v)), sv((0.4, 2.6, 6.6), (6.4, 5.4, 7.2), '#malla', south='#malla'), sv((-1.8, 6.6, 7.3), (-1.1, 9.6, 8), '#acero')]
    E += [sv((-8, 13.4, -8), (8, 15.2, 8), '#lisa'), sv((-5, 15.2, -2.4), (5, 16.4, 6.6), '#tajo', up=fc('#tajo', **ENT))]
    # el cuerpo: chaquetilla blanca con sus botones y el pañuelo
    E += [sv((-4.2, 15.2, -7.6), (4.2, 17.6, -2.6), '#osc'), sv((-3.2, 17.6, -7), (3.2, 20, -3.2), '#acero'), sv((-4.4, 20, -7.6), (4.4, 28.4, -2.6), '#tela'), sv((-4.6, 27.2, -7.8), (4.6, 28.6, -2.4), '#naranja'), sv((-1.6, 28.6, -6.6), (1.6, 31, -3.4), '#acero')]
    for y in (21.4, 23.4, 25.4):
        for x in (-1.6, 1):
            E.append(sv((x, y, -2.7), (x + 0.7, y + 0.7, -2.2), '#oro'))
    E += [sv((-0.9, 25.8, -2.7), (0.9, 27.4, -1.9), '#naranja'), sv((2.2, 24.6, -2.65), (3.4, 25.8, -2.35), '#cian' if v else '#cian_no', brillo='todo' if v else ())]
    E += [sv((a * 5 - 0.8, 24.6, -6), (a * 5 + 0.8, 27.4, -3.2), '#acero') for a in (-1, 1)]; return E


def build_cocina():
    # el trapo de cuadros rojos
    t = Tex()
    for y in range(16):
        for x in range(16):
            a, b = x // 2 % 2, y // 2 % 2; t.px(x, y, R(ROJO, 4) if a and b else R(BLANCO, 9) if not a and not b else R(ROJO, 6))
    pon('mantel_rojo', t)
    mueble('encimera', encimera(), display=pose(sube=-0.6, talla=0.56))
    for n, f, g, s in (('cocina_electrica', cocina, 0.6, 0), ('freidora', freidora, 0.6, 0), ('horno_pizza', horno, 0.5, -1), ('pase', pase, 0.42, -3), ('robot_cocinero', chef, 0.42, -3)):
        activa(n, f)
        ob = f(True)
        if n == 'robot_cocinero':
            ob = ob + cabeza_chef(mueve(0, 31.7, -4.8))
            for a in (-1, 1):
                ob += [sv((a * 6.4 - 1.1, 17.8, -5.6), (a * 6.4 + 1.1, 26.8, -3.4), '#blanca', rot=('x', -22.5, (0, 26, -4.5))), sv((a * 6.4 - 0.9, 17, -1.6), (a * 6.4 + 0.9, 18.8, 5), '#blanca'), sv((a * 6.4 - 1.5, 25, -6), (a * 6.4 + 1.5, 28, -3), '#naranja')]
            ob = escala(ob, 0.7); como_objeto(n, ob, pose(sube=-2.6, talla=0.52))
        else:
            como_objeto(n, ob, pose(sube=s, talla=g))
    # lo que va encima de la cocina
    def sarten(p):
        E = oct_y(p, 5, 0, 0.6, '#negro') + aro_y(p, 5.6, 0.5, 1.9, 0.7, '#negro') + aro_y(p, 5.7, 1.7, 2.1, 0.5, '#acero'); E += [p((-0.8, 1.2, 5.2), (0.8, 2, 7.4), '#acero'), p((-0.9, 1.1, 7.4), (0.9, 2.3, 13), '#nogal')]; return E
    def olla(p):
        E = oct_y(p, 5.4, 0, 0.8, '#lisa') + aro_y(p, 5.6, 0.6, 7.2, 0.7, '#lisa') + aro_y(p, 5.9, 6.8, 7.5, 0.9, '#acero') + aro_y(p, 5.7, 1, 1.8, 0.3, '#cobre')
        for s in (-1, 1):
            a, b = sorted((s * 5.4, s * 7.6)); E.append(p((a, 5, -1.4), (b, 5.9, 1.4), '#osc'))
        return E
    modelo('util_sarten', sarten(sv)); modelo('util_olla', olla(sv)); modelo('caldo', tenir(oct_y(sv, 4.9, -0.3, 0, '#tinte'), 'tinte'))
    mano = {'thirdperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 1, -3.5], 'scale': [0.8] * 3}, 'thirdperson_lefthand': {'rotation': [0, 180, 0], 'translation': [0, 1, -3.5], 'scale': [0.8] * 3}, 'firstperson_righthand': {'rotation': [20, 160, 10], 'translation': [0, 3, -2], 'scale': [0.7] * 3}, 'firstperson_lefthand': {'rotation': [20, 200, -10], 'translation': [0, 3, -2], 'scale': [0.7] * 3}}
    como_objeto('sarten', sarten(mueve(0, 6.6, -4)), pose((58, 45, 0), 0, 0.9, **mano)); como_objeto('olla', olla(mueve(0, 4, 0)), pose((28, 40, 0), 0, 0.92))
    c = []
    for f, t in (((-4.4, 0, -4.4), (4.4, 0.2, 4.4)), ((-4.4, 0, -4.4), (4.4, 4.4, -4.2)), ((-4.4, 0, 4.2), (4.4, 4.4, 4.4)), ((-4.4, 0, -4.4), (-4.2, 4.4, 4.4)), ((4.2, 0, -4.4), (4.4, 4.4, 4.4))):
        c.append(sv(f, t, '#malla'))
    c += [sv(f, t, '#acero') for f, t in (((-4.7, 4.2, -4.7), (4.7, 4.8, -4.1)), ((-4.7, 4.2, 4.1), (4.7, 4.8, 4.7)), ((-4.7, 4.2, -4.1), (-4.1, 4.8, 4.1)), ((4.1, 4.2, -4.1), (4.7, 4.8, 4.1)))]
    c += [sv((-0.5, 4.2, 4.6), (0.5, 5, 8), '#acero'), sv((-0.9, 4, 8), (0.9, 5.3, 13), '#naranja')]; modelo('freidora_cesta', c)


def cabeza_chef(p):
    """La cabeza: una pantalla con dos ojos y el gorro."""
    E = [p((-1.4, -0.6, -1.4), (1.4, 0.8, 1.4), '#osc'), p((-4.4, 0.6, -3.4), (4.4, 6.4, 3.2), '#blanca'), p((-3.8, 1.2, 3.2), (3.8, 5.8, 3.6), '#graf'), p((-2.8, 2.6, 3.4), (-1, 4.6, 3.8), '#cian', brillo='todo'), p((1, 2.6, 3.4), (2.8, 4.6, 3.8), '#cian', brillo='todo'), p((-3, 1.2, 3.5), (3, 2.1, 4.1), '#nogal')]
    E += [p((s * 4.8 - 0.5, 2.4, -1), (s * 4.8 + 0.5, 4.6, 1.2), '#naranja') for s in (-1, 1)] + gorro(p, 6.2, 3.3); return E


def gorro(p, y, r):
    E = oct_y(p, r, y, y + 2.6, '#tela') + oct_y(p, r + 1.4, y + 2.6, y + 5.6, '#tela') + oct_y(p, r + 0.4, y + 5.6, y + 6.6, '#tela')
    for i in range(4):
        g = math.radians(45 + i * 90); x, z = (r + 0.7) * math.cos(g), (r + 0.7) * math.sin(g); E.append(p((x - r * 0.42, y + 3.4, z - r * 0.42), (x + r * 0.42, y + 6.4, z + r * 0.42), '#tela'))
    return E


def build_robots():
    modelo('chef_cabeza', cabeza_chef(sv))
    # los brazos: hombro, dos tramos a lo largo de z con el centro en el origen, y lo que lleva en cada mano
    modelo('chef_hombro', oct_x(sv, 1.6, -1.6, 1.6, '#naranja') + oct_x(sv, 1, -1.9, 1.9, '#osc'))
    L = 0.55 * 16
    for n, g in (('chef_brazo', 1.1), ('chef_antebrazo', 0.9)):
        E = [sv((-g, -g, -L / 2 + 0.4), (g, g, L / 2 - 0.4), '#blanca'), sv((-g - 0.2, -g * 0.5, -L / 2 + 1.6), (g + 0.2, g * 0.5, L / 2 - 1.8), '#acero')] + [dict(e) for e in oct_x(sv, g + 0.4, -g - 0.4, g + 0.4, '#osc', c=(0, L / 2))]
        if n == 'chef_antebrazo':
            E += [sv((-0.7, -1.3, L / 2 - 0.4), (0.7, 1.3, L / 2 + 1), '#naranja')]
        modelo(n, E)
    modelo('chef_cuchillo', [sv((-0.4, -0.9, -1.4), (0.4, 0.7, 1.4), '#nogal'), sv((-0.15, -4.2, -1.5), (0.15, -0.6, 4.6), '#lisa'), sv((-0.35, -0.9, 1.2), (0.35, 0.5, 1.8), '#acero')])
    modelo('chef_espatula', [sv((-0.4, -1, -0.4), (0.4, 1.4, 0.4), '#nogal'), sv((-0.2, -3, -0.2), (0.2, -1, 0.2), '#acero'), sv((-1.5, -4.8, -0.15), (1.5, -2.8, 0.15), '#lisa')])
    # ---- el camarero
    def cuerpo(p):
        E = [p((-5.4, 1.6, -5), (5.4, 5, 5), '#tinte'), p((-5.8, 1.2, -5.4), (5.8, 2.2, 5.4), '#osc'), p((-5, 5, -4.6), (5, 5.8, 4.6), '#blanca'), p((-4, 2.6, 5), (4, 3.8, 5.3), '#cian', brillo='todo')]
        E += [p((-4.4, 5.8, -5.4), (4.4, 21, -3.4), '#blanca'), p((-4.8, 6.4, -5), (-4, 20.4, -3.8), '#tinte'), p((4, 6.4, -5), (4.8, 20.4, -3.8), '#tinte'), p((-1.6, 9, -5.6), (1.6, 13, -5.3), '#graf')]
        for y in (6.6, 13.6):
            E += [p((-5.6, y, -3.8), (5.6, y + 0.6, 6.4), '#nogal'), p((-5.8, y + 0.4, 6), (5.8, y + 1.2, 6.6), '#acero'), p((-5.8, y + 0.4, -3.6), (-5.4, y + 1.2, 6), '#acero'), p((5.4, y + 0.4, -3.6), (5.8, y + 1.2, 6), '#acero'), p((-4.6, y - 0.2, 5.8), (4.6, y, 6.2), '#ambar', brillo='todo')]
        return E + [p((-1.6, 20.6, -3), (1.6, 22, 0.4), '#osc'), p((-4, 20, -5), (4, 21, -1.4), '#blanca')]
    def cabeza(p):
        E = [p((-5.6, 0.2, -3), (5.6, 8, 2.9), '#blanca'), p((-5.9, 1.4, -2), (5.9, 6.8, 2), '#tinte')]
        for s in (-1, 1):       # las orejas
            E += [p((s * 3.7 - 1.7, 8, -1.2), (s * 3.7 + 1.7, 9.4, 1.2), '#blanca'), p((s * 4 - 1.1, 9.4, -0.9), (s * 4 + 1.1, 10.6, 0.9), '#tinte'), p((s * 4.2 - 0.5, 10.6, -0.6), (s * 4.2 + 0.5, 11.4, 0.6), '#tinte')]
        return E
    modelo('camarero_cuerpo', tenir(cuerpo(sv))); modelo('camarero_cabeza', tenir(cabeza(sv)))
    for i in range(5):
        modelo(f'camarero_cara_{i}', [sv((-5, 0.8, 2.9), (5, 7.4, 3.1), '#graf', sin=('north',), south=fc(f'#cara_{i}', uv=[0, 2, 16, 13.5], glow=i != 0))])
    modelo('camarero_rueda', oct_x(sv, 1.5, -0.7, 0.7, '#negro') + oct_x(sv, 0.7, -0.9, 0.9, '#acero'))
    ob = cuerpo(sv) + cabeza(mueve(0, 21.5, 0)) + [mueve(0, 21.5, 0)((-5, 0.8, 2.9), (5, 7.4, 3.1), '#graf', south=fc('#cara_1', uv=[0, 2, 16, 13.5], glow=True))] + [e for x in (-4.6, 4.6) for z in (-3.8, 3.8) for e in oct_x(sv, 1.5, x - 0.7, x + 0.7, '#negro', c=(1.5, z))]
    como_objeto('robot_camarero', escala(tenir(ob), 0.86), pose(sube=-4.6, talla=0.5))


# ====================================================================== la sala
def caja(v):
    s = '' if v else '_no'
    E = [sv((-7.6, 0, -7), (7.6, 1.4, 6.8), '#graf'), sv((-7.4, 1.4, -7.4), (7.4, 13, 7), '#nogal')] + marco(sv, (-7.8, 1.2, -7.8), (7.8, 13.2, 7.4), 1.1, '#oro')
    E += [sv((-6.7, 3, 7), (6.7, 11.4, 8), '#cartel', south=fc('#cartel', **ENT)), sv((-8, 13, -8), (8, 14.4, 8), '#madera'), sv((-7.2, 11.9, 7.3), (7.2, 12.5, 7.8), '#ambar' + s, brillo='todo' if v else ())]
    # la registradora: el cajón, el teclado inclinado, el visor y el timbre
    E += [sv((-5.4, 14.4, -5.6), (5.4, 16.8, 4.6), '#lisa', south='#panel'), sv((-2, 15.3, 4.6), (2, 16, 5.3), '#oro'), sv((-4.8, 16.6, -1.2), (4.8, 17.6, 4), '#osc', up=fc('#teclas', **ENT), rot=('x', 22.5, (0, 16.6, 4))), sv((-1, 16.8, -4), (1, 18.4, -2), '#osc'), sv((-4.4, 17.8, -2.4), (4.4, 21.6, 1), '#lisa'), sv((-3.8, 18.2, 0.4), (3.8, 21.2, 1.05), '#graf'), sv((-4.6, 21.6, -2.6), (4.6, 22, 1.2), '#oro')]
    E += [sv((5.8, 14.4, 2.6), (7.4, 14.8, 4.2), '#nogal'), sv((5.9, 14.8, 2.7), (7.3, 15.7, 4.1), '#oro'), sv((6.4, 15.7, 3.2), (6.8, 16.1, 3.6), '#acero')]; return E


def build_sala():
    activa('caja_registradora', caja); como_objeto('caja_registradora', caja(True), pose(sube=-1.6, talla=0.52))
    E = [sv((-15, 1, -8), (15, 16, -6.6), '#osc'), sv((-14.2, 1.8, -6.7), (14.2, 15.2, -6), '#fondo', south=fc('#fondo', **ENT))] + [sv((-15.4, 0.6, -8), (15.4, 1.8, -5.6), '#acero'), sv((-15.4, 15.2, -8), (15.4, 16.4, -5.6), '#acero'), sv((-15.4, 1.8, -8), (-14.2, 15.2, -5.6), '#acero'), sv((14.2, 1.8, -8), (15.4, 15.2, -5.6), '#acero'), sv((12, 0.9, -5.7), (13.4, 1.5, -5.4), '#verde', brillo='todo'), sv((-3, 16.4, -7.6), (3, 17, -6), '#naranja')]
    mueble('pantalla_pedidos', E, display=pose((12, 24, 0), 0, 0.5))
    # la mesa: el mantel cae un poco por los lados
    M = [sv((-7.4, 12, -7.4), (7.4, 14.2, 7.4), '#madera'), sv((-8, 14.2, -8), (8, 15, 8), '#mantel', up=fc('#mantel', **ENT)), sv((-1.3, 1.6, -1.3), (1.3, 12, 1.3), '#osc'), sv((-2, 10.6, -2), (2, 12, 2), '#acero')] + oct_y(sv, 4.6, 0, 1, '#osc') + oct_y(sv, 3, 1, 1.8, '#acero')
    for f, t in (((-8, 11.6, 7.8), (8, 14.2, 8)), ((-8, 11.6, -8), (8, 14.2, -7.8)), ((-8, 11.6, -7.8), (-7.8, 14.2, 7.8)), ((7.8, 11.6, -7.8), (8, 14.2, 7.8))):
        M.append(sv(f, t, '#mantel'))
    M = tenir(M); modelo('mesa', M); estado('mesa', {'variants': {'': B('mesa')}}); como_objeto('mesa', M, pose(sube=0.4, talla=0.6))
    S = [sv((-5.6, 7, -5.6), (5.6, 8, 5.6), '#madera'), sv((-5.2, 8, -4.8), (5.2, 9.2, 5.2), '#cojin', up=fc('#cojin', **ENT))]
    for a in (-1, 1):
        S += [sv((a * 4.9 - 0.7, 0, 4.2), (a * 4.9 + 0.7, 7, 5.6), '#nogal'), sv((a * 4.9 - 0.7, 0, -5.6), (a * 4.9 + 0.7, 19, -4.2), '#nogal')]
    S += [sv((-4.4, 2.6, 4.6), (4.4, 3.4, 5.2), '#nogal'), sv((-4.4, 2.6, -5.2), (4.4, 3.4, -4.6), '#nogal'), sv((-4.6, 11, -5.5), (4.6, 17, -4.5), '#madera'), sv((-4, 11.8, -4.5), (4, 16.2, -3.9), '#cojin', south=fc('#cojin', **ENT)), sv((-5.8, 17, -5.8), (5.8, 19.4, -4), '#nogal')]
    S = tenir(S); modelo('silla', S)
    c = sorted(('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'))
    estado('silla', {'variants': {f'facing={f}': B('silla', y=g) for f, g in GIRO.items()}}); como_objeto('silla', S, pose((28, 200, 0), -0.6, 0.62))
    modelo('mesa_numero', [sv((-1.8, 0, -1.8), (1.8, 0.5, 1.8), '#nogal'), sv((-2.4, 0.5, -1.4), (2.4, 5, 1.4), '#tela'), sv((-2.6, 4.8, -1.5), (2.6, 5.4, 1.5), '#oro')])
    # la lámpara
    E = [sv((-0.35, 11, -0.35), (0.35, 16, 0.35), '#negro'), sv((-1.6, 15.2, -1.6), (1.6, 16, 1.6), '#cobre'), sv((-1.4, 9.4, -1.4), (1.4, 11.2, 1.4), '#oro')] + oct_y(sv, 2.6, 8.2, 9.6, '#cobre') + oct_y(sv, 4, 6.4, 8.2, '#cobre') + aro_y(sv, 5, 4, 6.4, 0.5, '#cobre') + oct_y(sv, 4.6, 6, 6.5, '#ambar', brillo='todo') + [sv((-1.5, 3, -1.5), (1.5, 6, 1.5), '#calor', brillo='todo')]
    mueble('lampara_comedor', E, display=pose(sube=-1, talla=0.9))
    # la campana: escalones de acero que se estrechan, y el tubo
    E = [sv((-8, 0, -8), (8, 2.6, 8), '#lisa', south='#panel')] + marco(sv, (-8, 0, -8), (8, 2.8, 8), 0.9, '#acero') + [sv((-6.6, 2.6, -8), (6.6, 4.8, 6), '#lisa'), sv((-5, 4.8, -8), (5, 6.8, 4), '#lisa'), sv((-3.6, 6.8, -8), (3.6, 16, 2.4), '#acero'), sv((-3.9, 9, -8), (3.9, 10, 2.7), '#cobre'), sv((-6, -0.1, -5), (6, 0.1, 5), '#malla'), sv((-5.4, -0.15, 5.4), (5.4, 0.3, 6.8), '#calor', brillo='todo'), sv((4, 1, 8), (6.4, 1.8, 8.2), '#verde', brillo='todo')]
    mueble('campana_extractora', E, display=pose(sube=-0.4, talla=0.6))
    E = oct_z(sv, 6.9, -8, -7.2, '#nogal') + [sv((-7.4, 0.6, -7.2), (7.4, 15.4, -6.6), '#estrella', sin=('up', 'down', 'east', 'west', 'north'), south=fc('#estrella', **ENT, glow=True)), sv((-7.4, 0.6, -6.8), (7.4, 15.4, -6.2), '#estrella', sin=('up', 'down', 'east', 'west', 'south'), north=fc('#estrella', **ENT))]
    mueble('estrella_voltaje', E, display=pose((0, 0, 0), 0, 1, gui={'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1.05] * 3}, fixed={'rotation': [0, 180, 0], 'translation': [0, 0, -6], 'scale': [1] * 3}))
    for n in ('azulejo_cocina', 'suelo_damero'):
        json.dump({'parent': 'minecraft:block/cube_all', 'textures': {'all': N + n}}, open(f'{px.OUT}/models/block/{n}.json', 'w')); estado(n, {'variants': {'': B(n)}}); objeto(n, {'parent': N + n})
    # el gorro: el dibujo del jugador ocupa de 1,6 a 14,4 en cada eje
    G = gorro(mueve(0, 0, 0), 13.4, 6.9)
    como_objeto('gorro_chef', G, pose((22, 40, 0), -8.6, 0.78, ground={'translation': [0, -2, 0], 'scale': [0.4] * 3}, fixed={'translation': [0, -8, 0], 'scale': [0.7] * 3}))


def oct_z(p, r, z0, z1, tex, cy=8, **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []
    for g in (0, 45):
        rot = ('z', g, (0, cy, 0)) if g else None
        for f, t in (((-r, cy - w, z0), (r, cy + w, z1)), ((-w, cy - r, z0), (w, cy + r, z1))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


# ====================================================================== el huerto
def planta(cual, fase):
    """Cuatro fases por planta, de 0 a 3."""
    t = Tex(); s = 100 + 'tlca'.index(cual) * 10 + fase; HOJA = ramp('#1a3a10', '#285a18', '#3a7c22', '#52a032', '#74c44a', '#a0e070')
    def mata(x, alto, hojas=1.0, r=HOJA):
        for y in range(alto):
            xx = x + (1 if (y // 3) % 2 else 0) * (alto > 6); t.px(xx, 15 - y, R(r, 1.6 + y / 8))
            if h2(x, y, s) < 0.55 * hojas and y > 0:
                d = 1 if h2(y, x, s) < 0.5 else -1
                for k in (1, 2):
                    t.px(xx + d * k, 15 - y - (k > 1), R(r, 3 + h2(x + k, y, s) * 1.6))
    if cual == 't':
        for x in (3, 8, 12):
            mata(x, (3, 6, 10, 13)[fase], 1.3)
        if fase == 2:
            for x, y in ((2, 9), (10, 7), (13, 10)):
                t.px(x, y, R(OCRE, 5))
        if fase == 3:
            for x, y in ((1, 9), (6, 6), (9, 10), (12, 5), (13, 12), (4, 12)):
                t.rect(x, y, x + 1, y + 1, R(ROJO, 4)); t.px(x, y, R(ROJO, 6)); t.px(x + 1, y + 1, R(ROJO, 3)); t.px(x, y - 1, R(HOJA, 4))
    elif cual == 'l':
        r = (1, 2, 3, 4)[fase]
        for cx in (4, 11):
            for y in range(16):
                for x in range(16):
                    d = math.hypot((x - cx) / (r + 0.4), (y - (15 - r * 0.8)) / (r * 0.95 + 0.3))
                    if d < 1:
                        t.px(x, y, R(HOJA, 5.2 - d * 2.6 + (h2(x, y, s) - 0.5) * 1.6 + ((x + y) % 3 == 0) * 0.5))
    elif cual == 'c':
        for x in (3, 7, 12):
            h = (3, 5, 8, 9)[fase]
            for k in (-1, 0, 1):
                for y in range(h - abs(k)):
                    t.px(x + round(k * y / 3.5), 13 - y, R(HOJA, 2.6 + y / 4 + (k == 0) * 0.6))
            if fase > 1:
                C = ramp('#5a2c10', '#8a4a1c', '#b8702c', '#dc9a48', '#f2c070'); q = 1 if fase == 2 else 2
                t.rect(x - 1, 14, x + q - 1, 15, R(C, 3)); t.px(x - 1, 14, R(C, 4)); t.px(x + q - 1, 15, R(C, 2))
                if fase == 3:
                    t.px(x, 13, R(C, 3))
    else:
        r = HOJA if fase < 3 else ramp('#4a4410', '#746a1a', '#a09428', '#c8b83e', '#e6d866', '#f8f0a0')
        for x in range(1, 16, 2):
            h = (4, 7, 11, 13)[fase] - int(h2(x, 1, s) * 3)
            for y in range(h):
                t.px(x + (y > h * 0.7) * (1 if x % 4 == 1 else -1) * (fase > 1), 15 - y, R(r, 1.6 + y / h * 2.6))
            if fase == 3:
                for y in range(4):
                    t.px(x + (1 if x % 4 == 1 else -1), 15 - h + 1 + y, R(CREMA, 5 - y % 2))
    return t


def build_huerto():
    for n, c in (('tomatera', 't'), ('lechugas', 'l'), ('cebollas', 'c'), ('arrozal', 'a')):
        for f in range(4):
            save(planta(c, f), f'{n}_{f}'); json.dump({'parent': 'minecraft:block/crop', 'render_type': 'minecraft:cutout', 'textures': {'crop': N + f'{n}_{f}'}}, open(f'{px.OUT}/models/block/{n}_{f}.json', 'w'))
        estado(n, {'variants': {f'age={a}': B(f'{n}_{(0, 0, 1, 1, 2, 2, 2, 3)[a]}') for a in range(8)}})


def luces():
    for n, w, f in (('brillo', 64, True), ('bombilla', 32, False)):
        y, x = np.mgrid[0:w, 0:w]; d = np.hypot(x - (w - 1) / 2, y - (w - 1) / 2) / (w / 2)
        v = np.clip(1 - d, 0, 1) ** 2.2 if f else np.clip(np.clip(1 - d, 0, 1) ** 2.6 * 0.55 + np.clip((0.44 - d) * 9, 0, 1), 0, 1)
        Image.fromarray(np.dstack([v * 255] * 4).astype(np.uint8), 'RGBA').save(f'{px.OUT}/textures/luz/{n}.png')


def humor():
    """El bocadillo y lo que cabe en él: pensando, (el plato lo dibuja el juego), contento, encantado y enfadado; el séptimo es el bocadillo dorado del crítico."""
    t = Tex(128, 16); bl, bo = (255, 255, 255, 255), (30, 30, 44, 255)
    def globo(x0, a, b):
        t.rect(x0, 1, x0 + 15, 11, b); t.rect(x0 + 1, 0, x0 + 14, 12, b); t.rect(x0 + 1, 1, x0 + 14, 11, a); t.rect(x0 + 5, 12, x0 + 8, 12, a); t.rect(x0 + 6, 13, x0 + 7, 13, a)
        for x, y in ((5, 13), (8, 13), (6, 14), (7, 14)):
            t.px(x0 + x, y, b)
    globo(0, bl, bo); globo(96, (255, 232, 150, 255), (150, 96, 10, 255))
    def pon_(i, f, c):
        for y, l in enumerate(f):
            for x, q in enumerate(l):
                if q != '.':
                    t.px(i * 16 + 3 + x, 2 + y, c[q])
    am, os_, ro = (255, 208, 64, 255), (60, 40, 20, 255), (230, 60, 80, 255)
    pon_(1, ('..........', '..........', '..........', '.oo.oo.oo.', '.oo.oo.oo.', '..........', '..........', '..........'), dict(o=os_))
    pon_(3, ('..aaaaaa..', '.aaaaaaaa.', '.aoaaaaoa.', '.aoaaaaoa.', '.aaaaaaaa.', '.aoaaaaoa.', '.aaooooaa.', '..aaaaaa..'), dict(a=am, o=os_))
    pon_(4, ('.rr....rr.', 'rrrr..rrrr', 'rwrrrrrrrr', 'rrrrrrrrrr', '.rrrrrrrr.', '..rrrrrr..', '...rrrr...', '....rr....'), dict(r=ro, w=bl))
    pon_(5, ('..rrrrrr..', '.rorrrror.', '.rroorrorr'[:10], '.rrorrorr.', '.rrrrrrrr.', '.rroooorr.', '.rorrrror.', '..rrrrrr..'), dict(r=(240, 90, 60, 255), o=os_))
    t.img().save(f'{px.OUT}/textures/entity/humor.png')


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1500), (92, 116, 136, 255))
    def pon_(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, (n, e, cy) in enumerate((('encimera', 13, 9), ('cocina_electrica_activa', 13, 8), ('freidora_activa', 13, 8), ('horno_pizza_activa', 11, 11), ('pase_activa', 9.4, 15))):
        pon_([(N + n, 0, 0)] + ([(N + 'util_sarten', 0, 0)] if 0 else []), i * 344, 0, 344, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('robot_cocinero_objeto', 11, 14), ('caja_registradora_activa', 11, 11), ('pantalla_pedidos', 9, 8), ('mesa', 13, 8), ('silla', 11, 9))):
        pon_([(N + n, 0, 0)], i * 344, 344, 344, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('robot_camarero_objeto', 8, 13), ('lampara_comedor', 10, 8), ('campana_extractora', 9, 8), ('estrella_voltaje', 9, 8), ('util_sarten', 10, 2), ('util_olla', 10, 4), ('freidora_cesta', 10, 2), ('gorro_chef_objeto', 10, 17))):
        pon_([(N + n, 0, 0)], i * 215, 690, 215, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy) in enumerate((('chef_cabeza', 10, 6), ('chef_brazo', 12, 1), ('chef_antebrazo', 12, 1), ('chef_cuchillo', 14, -1), ('chef_espatula', 14, -1), ('mesa_numero', 14, 3), ('caldo', 10, 0), ('camarero_rueda', 14, 0))):
        pon_([(N + n, 0, 0)], i * 215, 905, 215, yaw=335, pitch=20, scale=e, centro=(8, cy, 8))
    x = 10
    for n in ('tomatera', 'lechugas', 'cebollas', 'arrozal'):
        for f in range(4):
            q = Image.open(f'{px.OUT}/textures/block/{n}_{f}.png').convert('RGBA').resize((80, 80), 0); im.paste(q, (x, 1130), q); x += 84
    q = Image.open(f'{px.OUT}/textures/entity/humor.png').convert('RGBA').resize((640, 80), 0); im.paste(q, (10, 1220), q); x = 700
    for i in range(5):
        q = Image.open(f'{px.OUT}/textures/block/co_cara_{i}.png').convert('RGBA').resize((128, 128), 0); im.paste(q, (x, 1220), q); x += 134
    for n in ('azulejo_cocina', 'suelo_damero'):
        q = Image.open(f'{px.OUT}/textures/block/{n}.png').convert('RGBA').resize((128, 128), 0); im.paste(q, (x, 1220), q); x += 134
    im.convert('RGB').save(salida)


def build():
    import comida_cocina
    texturas(); build_cocina(); build_robots(); build_sala(); build_huerto(); luces(); humor(); comida_cocina.build()


if __name__ == '__main__':
    sys.modules['arte_cocina'] = sys.modules['__main__']
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        import comida_cocina
        ver(sys.argv[2]); comida_cocina.ver(sys.argv[2].replace('.png', '_platos.png'))
    print('hecho')

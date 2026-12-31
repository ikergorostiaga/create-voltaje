"""Los diecisiete platos en 3D, los ingredientes y los iconos de los efectos de Voltaje: Cocina. Lo ejecuta arte_cocina.py.
Cada comida se monta en píxeles desde el centro del plato, con la y desde donde se apoya.
"""
import json
import math

from PIL import Image

import arte_cocina as ac
import px
from arte_cocina import AZUL, CLARA, COBRE, CREMA, CUERO, FUEGO, GRISES, N, NOGAL, OCRE, ORO, ROSA, escala, granel, mueve, pon, pose
from arte_planeta import BLANCO, CELESTE, ENT, NARANJA, ROJO, VERDE, aro_y, modelo, objeto, oct_x, oct_y, sv
from geo import fc
from px import R, Tex, h2, ramp, save

PAN = ramp('#5a300c', '#8a4e16', '#b87024', '#d8943c', '#eeb45c', '#fad088', '#ffe8b8')
MIGA = ramp('#b48a50', '#cfa868', '#e4c488', '#f2dcac', '#fbeecb')
CARNE = ramp('#1e0c06', '#36180c', '#542816', '#743a20', '#94522e', '#b26c40')
CRUDA = ramp('#6a1414', '#942424', '#bc3c38', '#dc5c54', '#f08478', '#fab0a4')
QUESO = ramp('#a06408', '#c88410', '#eaa41c', '#fcc238', '#ffd85c', '#ffea94')
VERDURA = ramp('#1c4210', '#2c6218', '#408424', '#5ca634', '#84c84c', '#b4e674', '#dcf8ac')
TOM = ramp('#5a0c08', '#8a160e', '#b82418', '#de3c26', '#f45c3c', '#ff8a64', '#ffc0a0')
MORADA = ramp('#4a1840', '#74285e', '#a04486', '#c86cae', '#e4a0d0', '#f6d4ea', '#fff4fb')
SALMON = ramp('#8a3410', '#b84c1c', '#e06c30', '#f58c4c', '#ffac74', '#ffcfa4')
PULPO = ramp('#4a1424', '#6e2036', '#94304a', '#b84c62', '#d87888', '#f0aab2', '#fcd8da')
ARROZ = ramp('#b4a888', '#cec4a6', '#e4dcc4', '#f4eedc', '#fdfaf0')
AZAFRAN = ramp('#8a5408', '#b87410', '#dc961c', '#f4b634', '#ffd058', '#ffe68c')
CHOCO = ramp('#1a0c06', '#2e170c', '#462615', '#623820', '#80502e', '#a06a42')
MENTA = ramp('#1a5a4a', '#288068', '#44a88a', '#6cccac', '#a0e8cc', '#d4faea')
LILA = ramp('#3a2060', '#543486', '#7450ac', '#9874cc', '#bc9ee6', '#dcc8f8', '#f4ecff')
SETA = ramp('#1c5a54', '#2c8478', '#44b09a', '#70d8b8', '#a8f4d8', '#dcfff2')
ZANA = ramp('#7a2e04', '#a84808', '#d86812', '#f48a28', '#ffaa50', '#ffd08c')
METAL = ramp('#1c2030', '#2c3450', '#404c74', '#5c6c9c', '#8494c4', '#b4c2e8')


def rodaja(r, borde, semillas=None):
    """Una rodaja redonda vista desde arriba, para que llene la cara entera."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 8; a = math.atan2(y - 7.5, x - 7.5); g = abs(math.sin(a * 3)); k = 4.2 + 0.6 * g
            c = R(borde, 3) if d > 0.86 else R(r, k)
            if semillas and 0.36 < d < 0.72 and g > 0.5:
                c = R(semillas, 4 + (h2(x, y, 3) > 0.6))
            t.px(x, y, c)
    return t


def aros():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); t.px(x, y, R(MORADA, 2.4) if d > 7 else R(MORADA, 5.6 if int(d) % 2 else 4))
    return t


def pizza_t():
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            t.px(x, y, R(QUESO, 3 + (h2(x // 3, y // 3, 5) - 0.5) * 2.4) if h2(x // 3, y // 3, 6) > 0.2 else R(TOM, 2.6 + h2(x, y, 7)))
    for i, (cx, cy) in enumerate(((9, 8), (21, 6), (25, 17), (17, 16), (7, 19), (14, 26), (23, 26))):
        for y in range(-3, 4):
            for x in range(-3, 4):
                d = math.hypot(x, y)
                if d < 3.2:
                    t.px(cx + x, cy + y, R(TOM, 1.6) if d > 2.4 else R(TOM, 3 + (h2(x + cx, y + cy, 8) > 0.75) * 1.6 + (x + y < -2) * 0.8))
    for i, (cx, cy) in enumerate(((14, 10), (20, 22), (5, 13), (27, 11), (11, 17))):
        for k in range(3):
            t.px(cx + k, cy + (k == 1), R(VERDURA, 3)); t.px(cx + k, cy + 1 + (k == 1), R(VERDURA, 2))
    return t


def paella_t():
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            t.px(x, y, R(AZAFRAN, 3 + (h2(x, y // 2 if x % 2 else (y + 1) // 2, 15) - 0.5) * 2.4))
    for i in range(16):
        x, y = int(h2(i, 1, 16) * 30), int(h2(i, 2, 16) * 30)
        if i % 3:
            t.rect(x, y, x + 1, y + 1, R(VERDURA, 3)); t.px(x, y, R(VERDURA, 5))
        else:
            for k in range(5):
                t.px(min(31, x + k), y + k // 2, R(TOM, 4)); t.px(min(31, x + k), y + 1 + k // 2, R(TOM, 2))
    return t


def sesamo():
    t = granel(PAN, 3.4, 0.5, 11)
    for i in range(9):
        x, y = 1 + int(h2(i, 3, 12) * 13), 1 + int(h2(i, 4, 12) * 13); t.px(x, y, R(MIGA, 4)); t.px(x + 1, y, R(MIGA, 3))
    return t


def rizada():
    """Una hoja de lechuga, con el borde recortado."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)); s = 6.6 + 1.2 * math.sin((x + y) * 1.7) + 0.8 * math.sin((x - y) * 1.3)
            if d < s:
                t.px(x, y, R(VERDURA, 5.4 - 1.6 * (x in (7, 8) or y in (7, 8)) * -1 - (s - d < 1.4) * 1.6 + (h2(x, y, 13) - 0.5)))
    return t


def tarta_t(luz):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(METAL, 1.2 + h2(x, y // 2, 14) * 0.9) if y % 6 < 4 else R(CELESTE, 5 + (x % 3 == 0)))
    return t


def ventosas():
    t = granel(PULPO, 4.4, 0.5, 17)
    for i in range(4):
        for a in (3, 11):
            y = 2 + i * 4; t.rect(a, y, a + 2, y + 2, R(PULPO, 6)); t.px(a + 1, y + 1, R(PULPO, 2))
    return t


def pluma():
    """Un ala blanca abierta hacia la derecha."""
    t = Tex(); L = ('................', '..........xxxx..', '.......xxxxxxxx.', '.....xxxxxxxxxxx', '....xxxxxxxxxxo.', '...xxxxxxxxxxx..', '..xxxxxxxxxxoo..', '..xxxxxxxxxxx...', '.xxxxxxxxxxo....', '.xxxxxxxxxx.....', '.xxxxxxxoo......', '..xxxxxx........', '..xxxo..........', '...x............', '................', '................')
    for y, l in enumerate(L):
        for x, q in enumerate(l):
            if q != '.':
                t.px(x, y, R(BLANCO, 9 - (q == 'o') * 3 - ((x + y) % 4 == 0) * 1.2))
    return t


def churro_t():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(PAN, (4.4, 3, 1.8, 3.4)[y % 4] + (h2(x, y, 18) > 0.86) * 1.6))
    return t


def caja_frita():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ROJO, 4) if x // 3 % 2 else R(BLANCO, 9))
    for y, l in enumerate(('..xx', '.xx.', 'xxxx', '.xx.', 'xx..')):
        for x, q in enumerate(l):
            if q == 'x':
                t.px(6 + x, 6 + y, R(ORO, 5))
    return t


def electrica(fr):
    t = Tex()
    for k in range(3):
        x = 7.5; g = h2(fr, k, 19) * 6.28
        for i in range(8):
            y = 7.5 + math.sin(g) * i; x_ = 7.5 + math.cos(g) * i + (h2(i, fr + k * 7, 20) - 0.5) * 3
            t.px(int(x_), int(y + (h2(i, fr + k * 5, 21) - 0.5) * 2), R(CELESTE, 7 if i < 4 else 5)); t.px(int(x_) + 1, int(y), R(CELESTE, 5))
    return t


def texturas():
    for n, t in (('pan', granel(PAN, 3.4, 0.6, 201)), ('sesamo', sesamo()), ('miga', granel(MIGA, 3.2, 0.7, 202)), ('carne', granel(CARNE, 2.8, 1, 203, (CARNE, 5, 0.06))), ('queso', granel(QUESO, 3.2, 0.4, 204)), ('rizada', rizada()), ('verdura', granel(VERDURA, 3.6, 1, 205)), ('tomate', rodaja(TOM, TOM, QUESO)), ('tomate_l', granel(TOM, 3.2, 0.4, 206)),
                 ('aros', aros()), ('cebolla', granel(MORADA, 5.4, 0.7, 207)), ('taco', granel(QUESO, 2.6, 0.6, 208, (PAN, 2, 0.12))), ('arroz', granel(ARROZ, 3, 1, 209)), ('nori', granel(VERDURA, 0.5, 0.5, 210)), ('salmon', granel(SALMON, 3, 0.4, 211, grano=2)), ('wasabi', granel(VERDURA, 4.6, 0.4, 212)), ('huevo', granel(QUESO, 3.6, 0.5, 213, (PAN, 2, 0.14))), ('dorado', granel(PAN, 2.8, 0.8, 214, (QUESO, 4, 0.1))),
                 ('paella', paella_t()), ('gamba', granel(NARANJA, 4.6, 0.7, 215, (NARANJA, 6, 0.12))), ('mejillon', granel(AZUL, 0.8, 0.7, 216)), ('naranja_c', granel(ZANA, 3.2, 0.5, 217)), ('limon', rodaja(QUESO, QUESO)), ('pulpo', granel(PULPO, 3.4, 0.7, 218)), ('pulpo_c', granel(PULPO, 6, 0.5, 219)), ('ventosas', ventosas()), ('patata', granel(QUESO, 4.2, 0.5, 220, (PAN, 3, 0.05))),
                 ('pimenton', granel(TOM, 2.4, 1, 221)), ('crema_v', granel(SETA, 3, 0.6, 222, (SETA, 5, 0.06))), ('seta', granel(TOM, 3, 0.4, 223, (BLANCO, 9, 0.14))), ('tallo', granel(CREMA, 5.4, 0.5, 224)), ('curry', granel(ZANA, 2.4, 0.7, 225, (ZANA, 4, 0.08))), ('pollo', granel(PAN, 3, 1, 226)), ('barro', granel(COBRE, 2.4, 0.5, 227)), ('caldo_c', granel(OCRE, 2.8, 0.6, 228)), ('garbanzo', granel(OCRE, 4.4, 0.5, 229)),
                 ('zana', granel(ZANA, 3, 0.4, 230)), ('mecha', granel(CREMA, 4, 1.4, 231)), ('caja_f', caja_frita()), ('churro', churro_t()), ('choco', granel(CHOCO, 2, 0.5, 232)), ('taza', granel(BLANCO, 8, 0.4, 233)), ('alita', granel(PAN, 2.2, 0.9, 234, (PAN, 4, 0.08))), ('pluma', pluma()), ('pizza', pizza_t()), ('bizcocho', tarta_t(False)), ('glasa', granel(METAL, 1.8, 0.4, 235, (CELESTE, 6, 0.05))), ('hielo_b', granel(CELESTE, 5, 0.6, 236)),
                 ('vainilla', granel(CREMA, 6.4, 0.5, 237, (NOGAL, 3, 0.04))), ('fresa', granel(ROSA, 5, 0.5, 238, (ROSA, 3, 0.06))), ('barquillo', granel(PAN, 3.4, 0.4, 239)), ('mac_a', granel(ROSA, 4.6, 0.3, 240)), ('mac_b', granel(MENTA, 3.4, 0.3, 241)), ('mac_c', granel(LILA, 4, 0.3, 242)), ('mac_d', granel(QUESO, 4, 0.3, 243)), ('nata', granel(BLANCO, 8.6, 0.4, 244)), ('hierba', granel(VERDURA, 2.4, 0.8, 245))):
        pon(n, t)
    ac.mueve_([electrica(i) for i in range(6)], 'chispa', 2)


GLO = dict(brillo='todo')


def bola(p, c, r, y, tex, **k):
    """Una bola a base de octógonos: r de radio, apoyada en y."""
    x, z = c; E = []
    for a, b, q in ((0, 0.34, 0.72), (0.3, 1.36, 1), (1.36, 1.72, 0.78), (1.72, 1.94, 0.44)):
        E += oct_y(p, r * q, y + r * a, y + r * b, tex, c=c, **k)
    return E


def cuenco(p, r, alto, tex, borde):
    return oct_y(p, r * 0.6, 0, 0.7, tex) + oct_y(p, r * 0.84, 0.6, 1.6, tex) + aro_y(p, r, 1.4, alto, 0.8, tex) + aro_y(p, r + 0.15, alto - 0.6, alto + 0.05, 0.9, borde)


def comida(n, p=sv):
    E = []; a = E.append
    if n == 'ensalada':
        E += cuenco(p, 6, 4, '#madera', '#nogal') + oct_y(p, 5, 1.6, 3.4, '#verdura')
        for i in range(8):
            g = i * math.pi / 4; x, z = 3.4 * math.cos(g), 3.4 * math.sin(g); a(p((x - 1.9, 3.6, z - 1.9), (x + 1.9, 3.7 + i % 3 * 0.1, z + 1.9), '#rizada', up=fc('#rizada', **ENT), down=fc('#rizada', **ENT), sin=('north', 'south', 'east', 'west'), rot=('x' if i % 2 else 'z', 22.5 if i % 4 < 2 else -22.5, (x, 3.6, z))))
        a(p((-2.4, 3.6, -2.4), (2.4, 4.6, 2.4), '#rizada', up=fc('#rizada', **ENT), rot=('y', 22.5, (0, 0, 0))))
        for x, z, g in ((-2.6, 1.6, 22.5), (2.4, 2.2, -22.5), (0.6, -2.6, 22.5)):
            E += [p((x - 1.7, 4.2, z - 1.7), (x + 1.7, 4.8, z + 1.7), '#tomate_l', up=fc('#tomate', **ENT), rot=('z', g, (x, 4.4, z)))]
        for x, z, g in ((0.4, 0.6, -22.5), (-2.4, -1.8, 22.5), (3, -0.8, 22.5)):
            E.append(p((x - 1.2, 4.7, z - 1.2), (x + 1.2, 5.1, z + 1.2), '#cebolla', up=fc('#aros', **ENT), rot=('x', g, (x, 4.8, z))))
    elif n == 'hamburguesa':
        E += oct_y(p, 4.7, 0, 1.5, '#pan') + [p((-5.6, 1.4, -5.6), (5.6, 1.9, 5.6), '#rizada', up=fc('#rizada', **ENT), down=fc('#rizada', **ENT), sin=('north', 'south', 'east', 'west')), p((-5, 1.5, -5), (5, 2, 5), '#verdura', rot=('y', 22.5, (0, 0, 0)))]
        for y in (2, 5.1):
            E += oct_y(p, 4.9, y, y + 1.8, '#carne') + [p((-4.6, y + 1.8, -4.6), (4.6, y + 2.2, 4.6), '#queso', rot=('y', 45 if y < 3 else 22.5, (0, 0, 0)))]
            for s in (-1, 1):
                E.append(p((s * 4.1 - 0.6, y + 0.7, s * 0.4 - 1), (s * 4.1 + 0.6, y + 2, s * 0.4 + 1), '#queso', rot=('y', 45 if y < 3 else 0, (0, 0, 0))))
        E += oct_y(p, 4.5, 4.2, 5.1, '#tomate_l') + [p((-5.4, 7.3, -5.4), (5.4, 7.7, 5.4), '#rizada', up=fc('#rizada', **ENT), down=fc('#rizada', **ENT), sin=('north', 'south', 'east', 'west'), rot=('y', 45, (0, 0, 0)))] + oct_y(p, 4.9, 7.6, 9.2, '#pan') + oct_y(p, 4.3, 9.2, 10.4, '#sesamo') + oct_y(p, 2.9, 10.4, 11.1, '#sesamo')
        E += [p((-0.2, 11, -0.2), (0.2, 15, 0.2), '#madera'), p((0.2, 13, -0.1), (3, 14.9, 0.1), '#naranja')]
    elif n == 'tacos':
        for x in (-3.6, 0, 3.6):
            for s in (-1, 1):
                E += [p((x + s * 0.9 - 0.3, 0.6, -4), (x + s * 0.9 + 0.3, 5, 4), '#taco', rot=('z', -22.5 * s, (x + s * 0.9, 0.6, 0))), p((x + s * 0.9 - 0.3, 0.6, -5), (x + s * 0.9 + 0.3, 3.4, 5), '#taco', rot=('z', -22.5 * s, (x + s * 0.9, 0.6, 0)))]
            E += [p((x - 1, 0, -4.4), (x + 1, 0.8, 4.4), '#taco'), p((x - 1.1, 0.7, -4), (x + 1.1, 3.4, 4), '#carne')]
            for i, z in enumerate((-3, -0.6, 1.8, 3.4)):
                E.append(p((x - 1.5, 3.2 + i % 2 * 0.4, z - 1.1), (x + 1.5, 4.6 + i % 2 * 0.5, z + 0.9), ('#verdura', '#tomate_l', '#queso', '#verdura')[(i + int(x)) % 4], rot=('y', 22.5 * (1 - i % 3), (x, 0, z))))
    elif n == 'sushi':
        E.append(p((-6.6, 0, -4.6), (6.6, 1, 4.6), '#nogal'))
        for i, x in enumerate((-4.4, -1.4, 1.6)):
            E += oct_y(p, 1.5, 1, 3.2, '#nori', c=(x, 2)) + oct_y(p, 1.15, 3.2, 3.3, '#arroz', c=(x, 2)) + [p((x - 0.6, 3.3, 1.4), (x + 0.6, 3.5, 2.6), ('#salmon', '#wasabi', '#gamba')[i])]
        for i, x in enumerate((-3.8, 0, 3.8)):
            E += [p((x - 1.5, 1, -3.4), (x + 1.5, 2.6, -0.4), '#arroz'), p((x - 1.7, 2.6, -3.8), (x + 1.7, 3.5, -0.1), '#salmon' if i != 1 else '#gamba'), p((x - 1.75, 1, -2.4), (x + 1.75, 3.56, -1.5), '#nori')]
        E += bola(p, (4.8, 2), 1.1, 1, '#wasabi') + [p((-6, 1, 4), (7.4, 1.5, 4.4), '#madera', rot=('y', 0, (0, 0, 0))), p((-6, 1, 4.8), (7.4, 1.5, 5.2), '#madera')]
    elif n == 'helado':
        E += oct_y(p, 2.6, 0, 0.6, '#hielo_b') + [p((-0.7, 0.6, -0.7), (0.7, 2, 0.7), '#hielo_b')] + oct_y(p, 3.4, 2, 3, '#hielo_b') + aro_y(p, 5, 2.8, 4.6, 0.7, '#hielo_b') + oct_y(p, 4.4, 3, 3.6, '#hielo_b')
        E += bola(p, (-2.1, 1.2), 2.4, 3.4, '#vainilla') + bola(p, (2.1, 1.2), 2.4, 3.4, '#fresa') + bola(p, (0, -1.6), 2.5, 5, '#hielo_b')
        E += [p((0.2, 8, -2.6), (3.4, 14, -2), '#barquillo', rot=('z', -22.5, (0, 8, 0))), p((-0.8, 9.6, -2.2), (0.6, 11, -0.8), '#tomate_l')] + [p((x, 7.6, z), (x + 0.7, 8.3, z + 0.7), '#nata') for x, z in ((-2.4, 1), (2, 2), (-1, -0.6), (3, 0.4))]
        E.append(p((-4.4, 5, -0.2), (-2.6, 10.6, 0.2), '#cristal', rot=('z', 22.5, (-3, 5, 0))))
    elif n == 'tortilla':
        E += oct_y(p, 5.8, 0, 2.6, '#huevo') + oct_y(p, 5.2, 2.6, 3.1, '#dorado') + [p((-0.15, 3.1, -5), (0.15, 3.16, 5), '#carne'), p((-5, 3.1, -0.15), (5, 3.16, 0.15), '#carne')]
        E += [p((0.8, 3.1, 0.8), (4.8, 5.6, 4.6), '#huevo', up='#dorado', rot=('y', 22.5, (2.6, 0, 2.6)))] + [p((x - 0.5, 3.1, z - 0.5), (x + 0.5, 3.6, z + 0.5), '#hierba') for x, z in ((-2.6, -2), (-3, 2), (2.2, -2.8))]
    elif n == 'paella':
        E += oct_y(p, 6.8, 0, 0.6, '#osc') + aro_y(p, 7.2, 0.4, 2.2, 0.6, '#osc') + [p((-6.7, 1.4, -2.8), (6.7, 1.7, 2.8), '#paella')] + oct_y(p, 6.6, 0.6, 1.6, '#paella') + [p((-6.4, 1.62, -6.4), (6.4, 1.66, 6.4), '#paella', sin=('north', 'south', 'east', 'west', 'down'), up=fc('#paella', **ENT), rot=('y', 0, (0, 0, 0)))] * 0
        for s in (-1, 1):
            x0, x1 = sorted((s * 7, s * 8.6)); E += [p((x0, 1.6, -1.8), (x1, 2.3, 1.8), '#rojo')]
        for x, z, g in ((-3, -2.4, 0), (2.8, -2.8, 45), (3, 2.6, -45), (-2.8, 3, 22.5)):       # gambas
            E += [p((x - 1.6, 1.6, z - 0.6), (x + 0.8, 2.9, z + 0.6), '#gamba', rot=('y', g, (x, 0, z))), p((x + 0.6, 1.6, z - 0.5), (x + 1.6, 3.8, z + 0.5), '#gamba', rot=('y', g, (x, 0, z))), p((x - 2.4, 2.6, z - 0.4), (x - 1.2, 3.6, z + 0.4), '#gamba', rot=('y', g, (x, 0, z)))]
        for x, z, g in ((0, -4.4, 0), (4.8, 0, 45), (-4.8, 0.2, 45), (0.2, 4.6, 0)):     # mejillones
            E += [p((x - 1.1, 1.6, z - 0.7), (x + 1.1, 2.4, z + 0.7), '#mejillon', up='#naranja_c', rot=('y', g, (x, 0, z))), p((x - 1.1, 2.3, z - 0.9), (x + 1.1, 3.6, z - 0.5), '#mejillon', rot=('y', g, (x, 0, z)))]
        E += [p((-1.4, 1.6, -1), (1.4, 3.2, 1), '#limon', up='#queso', rot=('y', 22.5, (0, 0, 0)))]
    elif n == 'pulpo':
        E += oct_y(p, 6.8, 0, 1.2, '#madera') + oct_y(p, 6.2, 1.2, 1.4, '#nogal')
        for i in range(6):
            g = i * math.pi / 3; x, z = 3.9 * math.cos(g), 3.9 * math.sin(g); E += oct_y(p, 1.8, 1.4, 2.1, '#patata', c=(x, z)) + oct_y(p, 1.4, 2.1, 3.1, '#pulpo', c=(x, z)) + [p((x - 0.9, 3.1, z - 0.9), (x + 0.9, 3.2, z + 0.9), '#pulpo_c'), p((x - 0.5, 3.2, z - 0.5), (x + 0.6, 3.3, z + 0.6), '#pimenton')]
        # la punta de un tentáculo, enroscada
        for q in (((-1.5, 1.4, -1.5), (1.5, 4.6, 1.5)), ((-1.1, 4.4, -1.3), (1.3, 7, 1.2)), ((-0.6, 6.8, -1), (1.5, 9, 0.9)), ((0.6, 8.6, -0.8), (3.4, 10.2, 0.7)), ((2.8, 7, -0.6), (4.2, 9.6, 0.5)), ((1.9, 6.6, -0.5), (3.4, 7.6, 0.4))):
            E.append(p(q[0], q[1], '#pulpo', south='#ventosas'))
    elif n == 'crema_setas':
        E += cuenco(p, 6.2, 4.4, '#negro', '#oro') + oct_y(p, 5.4, 1.6, 3.7, '#crema_v', brillo=('up',))
        for x, z, r, h in ((-1.6, -0.8, 1.9, 3), (2, 1, 1.5, 2.2), (0.6, -2.8, 1.2, 1.6)):
            E += [p((x - 0.6, 3.6, z - 0.6), (x + 0.6, 3.6 + h, z + 0.6), '#tallo')] + oct_y(p, r, 3.6 + h, 4.6 + h, '#seta', c=(x, z)) + oct_y(p, r * 0.6, 4.6 + h, 5.2 + h, '#seta', c=(x, z)) + oct_y(p, r * 0.8, 3.4 + h, 3.6 + h, '#calor', c=(x, z), **GLO)
        E += [p((x - 0.3, 3.8, z - 0.3), (x + 0.3, 4.5, z + 0.3), '#cian', **GLO) for x, z in ((-3.6, 2), (-1, 3), (3.6, -1.4), (-3.4, -2.2))]
    elif n == 'curry':
        E += cuenco(p, 6.2, 4, '#loza', '#naranja') + [p((-4.4, 1.6, -4.4), (0, 4.4, 4.4), '#arroz'), p((-5.2, 1.6, -2.2), (0, 4, 2.2), '#arroz'), p((0, 1.6, -4.6), (4.4, 3.3, 4.6), '#curry'), p((0, 1.6, -2.4), (5.3, 3.4, 2.4), '#curry')] + bola(p, (-2, 0), 2.2, 3, '#arroz')
        E += [p((x - 1, 2.8, z - 0.8), (x + 1, 4.3, z + 0.8), '#pollo', rot=('y', g, (x, 0, z))) for x, z, g in ((2, -2, 22.5), (3, 1.4, -22.5), (1.4, 2.8, 45))]
        E += [p((2, 3.4, -0.4), (2.7, 11, 0.3), '#ambar', rot=('z', -22.5, (2.3, 3.4, 0)), **GLO), p((3.2, 3.2, -1.8), (3.8, 8.4, -1.2), '#ambar', rot=('z', -22.5, (3.4, 3.2, 0)), **GLO)]
        for e in (0, 45):
            E.append(p((-0.4, 3.4, 0), (4.8, 9, 0.02), '#fuego', sin=('up', 'down', 'east', 'west'), north=fc('#fuego', **ENT, glow=True), south=fc('#fuego', **ENT, glow=True), rot=('y', e, (2.2, 0, 0))))
    elif n == 'cocido':
        E += oct_y(p, 4.4, 0, 0.8, '#barro') + oct_y(p, 5.4, 0.8, 1.8, '#barro') + aro_y(p, 6.2, 1.6, 5, 0.9, '#barro') + aro_y(p, 6.5, 4.6, 5.5, 1.2, '#cobre') + oct_y(p, 5.4, 1.8, 4.2, '#caldo_c')
        E += [p((x - 0.6, 4, z - 0.6), (x + 0.6, 5, z + 0.6), '#garbanzo') for x, z in ((-3, -1.6), (-1.6, -3), (0.4, -2), (-2, 0.6), (3, 0.6), (1.2, 3.2), (-0.8, 2.4), (3, -2), (-3.4, 2))]
        E += [p((-0.2, 4, -0.8), (3.6, 5.4, 0.8), '#zana', rot=('y', 45, (1.6, 0, 0))), p((-3.4, 4, 1.2), (0.4, 5.6, 2.8), '#pimenton', rot=('y', 22.5, (-1.6, 0, 2)))]
        # la mecha encendida
        E += [p((-1.1, 4.4, -1.1), (1.1, 6.4, 1.1), '#rojo'), p((-0.35, 6.4, -0.35), (0.35, 9, 0.35), '#mecha'), p((-0.35, 8.6, -0.35), (1.7, 9.3, 0.35), '#mecha'), p((1.3, 9.2, -0.5), (2.3, 10.4, 0.5), '#calor', **GLO)]
        for e in (0, 45):
            E.append(p((0, 8.2, 0), (3.6, 12, 0.02), '#fuego', sin=('up', 'down', 'east', 'west'), north=fc('#fuego', **ENT, glow=True), south=fc('#fuego', **ENT, glow=True), rot=('y', e, (1.8, 0, 0))))
    elif n == 'patatas_fritas':
        E += [p((-3.4, 0, -2.4), (3.4, 6.4, 2.4), '#caja_f', south=fc('#caja_f', **ENT), north=fc('#caja_f', **ENT)), p((-3.6, 5.6, -2.6), (3.6, 7.8, -2), '#caja_f')]
        for i in range(15):
            x, z = -2.7 + i % 5 * 1.35, -1.6 + i // 5 * 1.5; h = 9 + h2(i, 1, 5) * 4 - i // 5 * 0.8; E.append(p((x - 0.55, 4, z - 0.55), (x + 0.55, h, z + 0.55), '#patata', rot=('z' if i % 2 else 'x', (0, 0, 22.5, 0, -22.5)[i % 5] if i // 5 != 1 else 0, (x, 5, z))))
        E += [p((3.6, 0, 1), (4.7, 1.1, 5.6), '#patata', rot=('y', 22.5, (4, 0, 3))), p((-5.4, 0, 2), (-4.3, 1.1, 6), '#patata', rot=('y', -22.5, (-5, 0, 4)))]
    elif n == 'churros':
        for i, (x, y, z, e, g) in enumerate(((-3.2, 0, 0, 'z', 0), (-1, 0, 0, 'z', 0), (1.2, 0, 0, 'z', 0), (-1, 1.9, -1.8, 'x', 22.5), (-1, 1.9, 1.4, 'x', -22.5), (-1, 3.8, 0, 'x', 0))):
            L = 5.6 if e == 'z' else 4.4; f, t = ((x - 0.95, y, z - L), (x + 0.95, y + 1.9, z + L)) if e == 'z' else ((x - L, y, z - 0.95), (x + L, y + 1.9, z + 0.95)); E.append(p(f, t, '#churro', rot=('y', g, (x, 0, z))))
        E += oct_y(p, 2.3, 0, 4.4, '#taza', c=(4.8, 0)) + oct_y(p, 1.8, 4.4, 4.5, '#choco', c=(4.8, 0)) + [p((6.8, 1.2, -0.5), (8, 3.4, 0.5), '#taza'), p((4, 4.4, -0.7), (5.4, 8.6, 0.7), '#churro', rot=('z', 22.5, (4.8, 4.4, 0)))]
    elif n == 'alitas':
        # tres muslitos: la carne redonda y el hueso asomando
        for x, y, z, eje, g, d in ((-2.4, 0, 1.8, 'z', 22.5, -1), (2.4, 0, 1.8, 'z', -22.5, 1), (0, 2.2, -1.2, 'z', 0, 0)):
            E += bola(p, (x, z), 2.1, y, '#alita') + oct_y(p, 1.2, y + 3.4, y + 5.2, '#alita', c=(x, z)) + [p((x - 0.45, y + 5, z - 0.45), (x + 0.45, y + 7.6, z + 0.45), '#nata', rot=(eje, g, (x, y + 4, z)) if g else None), p((x - 0.9, y + 7.2, z - 0.6), (x + 0.9, y + 8.3, z + 0.6), '#nata', rot=(eje, g, (x, y + 4, z)) if g else None)]
        E += [p((x - 1.7, 0, z - 0.8), (x + 1.7, 0.2, z + 0.8), '#rizada', up=fc('#rizada', **ENT)) for x, z in ((-4, -2.6), (4, -2.8), (0, 4))]
        # las alitas que vuelan
        for s in (-1, 1):
            x0, x1 = sorted((s * 1.4, s * 8.4)); uv = [0, 0, 16, 16] if s > 0 else [16, 0, 0, 16]; vu = [uv[2], 0, uv[0], 16]
            E.append(dict(p((x0, 3.6, -0.6), (x1, 10.6, -0.58), '#pluma', sin=('up', 'down', 'east', 'west'), south=fc('#pluma', uv=uv), north=fc('#pluma', uv=vu), rot=('y', 22.5 * s, (0, 0, -0.6))), shade=False))
    elif n == 'pizza':
        E += oct_y(p, 7, 0, 0.7, '#pan') + aro_y(p, 7.2, 0.4, 1.8, 1.1, '#pan') + [p((-6.1, 0.7, -2.7), (6.1, 1.2, 2.7), '#pizza', up=fc('#pizza', uv=[0, 4.4, 16, 11.6])), p((-2.7, 0.7, -6.1), (2.7, 1.21, 6.1), '#pizza', up=fc('#pizza', uv=[4.4, 0, 11.6, 16])), p((-4.4, 0.7, -4.4), (4.4, 1.19, 4.4), '#pizza', up=fc('#pizza', uv=[2, 2, 14, 14]))]
        for x, z in ((-2.6, -2.4), (2.4, -3), (3.2, 1.4), (-0.4, 0.6), (-3.6, 1.8), (0.6, 4)):
            E += oct_y(p, 1.2, 1.2, 1.6, '#tomate_l', c=(x, z))
        E += [p((x - 0.7, 1.2, z - 0.4), (x + 0.7, 1.7, z + 0.4), '#hierba', rot=('y', g, (x, 0, z))) for x, z, g in ((0.4, -1.8, 22.5), (-1.8, 3.4, 45), (4.4, -0.8, -22.5), (-4.4, -0.6, 0))]
    elif n == 'tarta_tesla':
        E += oct_y(p, 5.4, 0, 2.6, '#bizcocho') + oct_y(p, 5.6, 2.6, 3.2, '#cian', **GLO) + oct_y(p, 5.2, 3.2, 5.6, '#bizcocho') + oct_y(p, 5.5, 5.6, 6.6, '#glasa')
        for i in range(8):
            g = i * math.pi / 4 + 0.39; x, z = 4.3 * math.cos(g), 4.3 * math.sin(g); E.append(p((x - 0.7, 6.4, z - 0.7), (x + 0.7, 7.6, z + 0.7), '#nata' if i % 2 else '#cian', **({} if i % 2 else GLO)))
        # la bobina de azúcar
        E += [p((-0.7, 6.6, -0.7), (0.7, 11, 0.7), '#osc')] + [q for y in (7, 8.2, 9.4) for q in oct_y(p, 1.3, y, y + 0.6, '#cobre')] + aro_y(p, 2.3, 10.8, 12, 1, '#lisa') + bola(p, (0, 0), 1, 11, '#cian', **GLO)
        for e in (0, 45):
            E.append(p((-4, 8, 0), (4, 15.4, 0.02), '#chispa', sin=('up', 'down', 'east', 'west'), north=fc('#chispa', **ENT, glow=True), south=fc('#chispa', **ENT, glow=True), rot=('y', e, (0, 0, 0))))
    elif n == 'macarons':
        def m(x, y, z, t):
            return oct_y(p, 2, y, y + 0.9, t, c=(x, z)) + oct_y(p, 1.75, y + 0.9, y + 1.5, '#nata', c=(x, z)) + oct_y(p, 2, y + 1.5, y + 2.2, t, c=(x, z)) + oct_y(p, 1.4, y + 2.2, y + 2.6, t, c=(x, z))
        for x, y, z, t in ((-2.3, 0, 1.9, 'a'), (2.3, 0, 1.9, 'b'), (0, 0, -2.2, 'c'), (0, 2.6, 0.6, 'd')):
            E += m(x, y, z, '#mac_' + t)
        E += [p((-5.4, 0, -3.2), (-4.4, 2.6, -2.2), '#mac_c', rot=('x', 22.5, (0, 0, -2.6))), p((4.2, 0, -3), (5.8, 0.8, -1.4), '#mac_a')]
    return E


def plato(p=sv):
    return oct_y(p, 4.6, 0, 0.5, '#loza') + oct_y(p, 6.4, 0.4, 0.9, '#loza') + aro_y(p, 7.4, 0.8, 1.3, 1.2, '#loza') + aro_y(p, 7.1, 1.26, 1.34, 0.4, '#naranja')


# talla y altura de cada icono: los altos se encogen un poco
ICONO = {'hamburguesa': (0.86, -3.6), 'tarta_tesla': (0.86, -3.6), 'patatas_fritas': (0.9, -3), 'helado': (0.88, -3.2), 'curry': (0.94, -2), 'cocido': (0.92, -2.2), 'pulpo': (0.94, -2.2), 'alitas': (0.94, -2.2)}
NOTIENE = ('pulpo', 'paella', 'cocido', 'sushi')     # van en su tabla, su paellera o su puchero


def build_platos():
    ps = ('ensalada', 'hamburguesa', 'tacos', 'sushi', 'helado', 'tortilla', 'paella', 'pulpo', 'crema_setas', 'curry', 'cocido', 'patatas_fritas', 'churros', 'alitas', 'pizza', 'tarta_tesla', 'macarons')
    mano = dict(thirdperson_righthand={'rotation': [10, 0, 0], 'translation': [0, 1.5, 0.6], 'scale': [0.5] * 3}, thirdperson_lefthand={'rotation': [10, 0, 0], 'translation': [0, 1.5, 0.6], 'scale': [0.5] * 3}, firstperson_righthand={'rotation': [8, 20, 0], 'translation': [0, 3.4, 0], 'scale': [0.62] * 3}, firstperson_lefthand={'rotation': [8, -20, 0], 'translation': [0, 3.4, 0], 'scale': [0.62] * 3},
                ground={'translation': [0, 3, 0], 'scale': [0.42] * 3}, fixed={'rotation': [-90, 0, 0], 'translation': [0, 0, -3], 'scale': [0.8] * 3})
    for n in ps:
        E = comida(n); modelo('comida_' + n, E, particula='pan')
        g, s = ICONO.get(n, (0.98, -0.6)); modelo('plato_' + n, (plato() + escala(E, 0.86, 1.1)) if n not in NOTIENE else E, display=pose((32, 35, 0), s + 2, g, **mano), particula='pan'); objeto(n, {'parent': N + 'plato_' + n})
    modelo('plato_vacio', plato(), display=pose((38, 35, 0), 3, 1.02, **mano), particula='loza'); objeto('plato', {'parent': N + 'plato_vacio'}); return ps


# ====================================================================== los ingredientes, dibujados
def dib(nombre, filas, c, sombra=True):
    """Un icono de 16x16 escrito con letras; c: letra -> color."""
    t = Tex()
    for y, l in enumerate(filas):
        for x, q in enumerate(l.ljust(16, '.')):
            if q in c:
                t.px(x, y, c[q])
    save(t, nombre, 'item'); objeto(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_cocina:item/{nombre}'}}); return t


def forma(nombre, f, padre='generated', oscuro=0.62):
    """Un icono calculado: f(x, y) da el color o None. Se le pone un borde oscuro por fuera."""
    t = Tex(); m = {(x, y): f(x, y) for x in range(16) for y in range(16)}
    for (x, y), c in m.items():
        if c is None:
            continue
        borde = any(m.get((x + a, y + b)) is None for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        t.px(x, y, tuple(int(v * (oscuro if borde else 1)) for v in c[:3]) + (255,))
    save(t, nombre, 'item'); objeto(nombre, {'parent': f'minecraft:item/{padre}', 'textures': {'layer0': f'voltaje_cocina:item/{nombre}'}})


def disco(r, cx=7.5, cy=8, rx=5.6, ry=5.6, base=3.4, luz=1.8, seed=1, grano=0.6):
    def f(x, y):
        d = math.hypot((x - cx) / rx, (y - cy) / ry)
        return R(r, base + luz * max(-1, min(1, (cx - x + cy - y) / (rx + ry))) + (h2(x, y, seed) - 0.5) * grano) if d < 1 else None
    return f


def capas(*fs):
    def f(x, y):
        c = None
        for g in fs:
            q = g(x, y)
            if q is not None:
                c = q
        return c
    return f


def linea(r, x0, y0, x1, y1, g=1.0, k=3.5):
    L = math.hypot(x1 - x0, y1 - y0)
    def f(x, y):
        t = max(0, min(1, ((x - x0) * (x1 - x0) + (y - y0) * (y1 - y0)) / L ** 2)); d = math.hypot(x - x0 - t * (x1 - x0), y - y0 - t * (y1 - y0))
        return R(r, k + (0.9 if (x - x0) * (y1 - y0) - (y - y0) * (x1 - x0) > 0 else -0.5)) if d <= g else None
    return f


def iconos():
    forma('tomate', capas(disco(TOM, cy=9, ry=5.2, base=3), lambda x, y: R(VERDURA, 3 + (x < 8)) if y in (3, 4) and 5 <= x <= 10 and (x + y) % 3 or (y == 2 and x in (7, 8)) else None, lambda x, y: R(TOM, 6) if (x, y) in ((5, 7), (5, 6), (6, 6)) else None))
    forma('lechuga', lambda x, y: (lambda d, s: R(VERDURA, 5.6 - d * 2 + 1.1 * math.sin(x * 1.4 + y * 0.6) - (abs(x - 7.5) < 0.8 and y > 5) * -1.6) if d < s else None)(math.hypot((x - 7.5) / 6.4, (y - 8) / 6.2), 1 + 0.08 * math.sin(math.atan2(y - 8, x - 7.5) * 9)))
    forma('cebolla', capas(disco(MORADA, cy=9.6, rx=5, ry=4.6, base=3), lambda x, y: R(MORADA, 1.8) if abs(abs(x - 7.5) - 2.4 * math.cos((y - 9.6) / 4)) < 0.5 and 6 < y < 14 else None, linea(VERDURA, 7.5, 5, 6, 1, 0.8), linea(VERDURA, 8, 5, 10.4, 2, 0.7)))
    forma('arroz', lambda x, y: (lambda i: R(ARROZ, 2.6 + h2(i, 2, 1) * 2) if i is not None else None)(next((i for i, (cx, cy, g) in enumerate(((4, 5, 0.5), (8, 3.6, -0.6), (11.4, 6, 0.9), (6, 8.6, -0.4), (9.4, 9.4, 0.4), (4, 12, 0.9), (12, 11.6, -0.7), (8, 12.8, 0.1))) if ((x - cx) * math.cos(g) + (y - cy) * math.sin(g)) ** 2 / 6 + ((y - cy) * math.cos(g) - (x - cx) * math.sin(g)) ** 2 / 1.8 < 1), None)), oscuro=0.84)
    for n, r in (('semillas_tomate', QUESO), ('semillas_lechuga', NOGAL)):
        forma(n, lambda x, y, r=r: next((R(r, 3 + (x < cx) * 1.2) for cx, cy in ((4, 5), (9, 3.6), (12, 8), (6.6, 9), (3.6, 12), (10, 12.4)) if math.hypot((x - cx) / 1.4, (y - cy) / 1.8) < 1), None))
    forma('tentaculo', lambda x, y: next((R(PULPO, 5.6) if (i % 3 == 1 and math.hypot(x - cx - r * 0.5, y - cy - r * 0.4) < 0.8) else R(PULPO, 3 + (x - cx + y - cy < 0) * 1.1) for i, (cx, cy, r) in enumerate([(3 + i * 0.42, 13 - i * 0.62 + 0.03 * i * i * 0.2, 2.4 - i * 0.09) for i in range(16)] + [(10.6 + 2.4 * math.sin(j * 0.6), 5 - 2.2 * math.cos(j * 0.6) + 1.8, 1.05 - j * 0.04) for j in range(9)]) if math.hypot(x - cx, y - cy) < r), None))
    forma('queso', lambda x, y: (R(QUESO, 1.4) if (x, y) in ((6, 11), (7, 11), (6, 12), (11, 10), (4, 12), (12, 12)) else R(QUESO, 3.4 + (y < 9.6 + (x - 8) * -0.05) * 1)) if (y >= 8 and y <= 13 and 1 < x < 15) or (3 <= y < 8 and x - 1 > (8 - y) * 1.9 and x < 15 - (8 - y) * 0.2) else None)
    forma('tomate_rodajas', capas(lambda x, y: disco(TOM, 10, 6, 4.8, 4.8, 3)(x, y), lambda x, y: R(QUESO, 4) if 1.6 < math.hypot(x - 10, y - 6) < 3 and (x + y) % 2 == 0 else None, disco(TOM, 5.6, 10, 5, 4.9, 3.2), lambda x, y: R(QUESO, 4) if 1.6 < math.hypot(x - 5.6, y - 10) < 3.1 and (x + y) % 2 == 0 else None))
    forma('lechuga_troceada', lambda x, y: next((R(VERDURA, 2.6 + i % 3 + (x < cx) * 0.8) for i, (cx, cy, w, h) in enumerate(((4, 5, 2.6, 1.6), (10, 4, 2.4, 1.8), (7, 8, 3, 1.7), (12, 9, 2.2, 1.6), (4, 11, 2.6, 1.7), (9.6, 12.4, 3, 1.6))) if abs(x - cx) / w + abs(y - cy) / h < 1.35), None))
    forma('cebolla_picada', lambda x, y: next((R(MORADA, 3.6 + i % 3 + (y < cy) * 0.6) for i, (cx, cy) in enumerate(((4, 5), (8, 4), (12, 6), (6, 8), (10, 9), (3.4, 11), (7.4, 12), (12, 12.4))) if max(abs(x - cx), abs(y - cy)) < 1.6), None), oscuro=0.8)
    forma('patatas_cortadas', lambda x, y: next((R(QUESO, 3.2 + (u < 1) * 1.6) for a, h in ((2, 3), (5, 1), (8, 4), (11, 2)) for u in [x - a - (y - h) * 0.12] if 0 <= u < 2.2 and h <= y < h + 11), None), oscuro=0.8)
    forma('queso_lonchas', lambda x, y: next((R(QUESO, 3 + k * 0.7 + (x + y - a - b < 5) * 0.6) for k, (a, b) in enumerate(((5, 6), (3.6, 3.6), (2, 1.4))) for _ in [0] if 0 <= x - a < 9 and 0 <= y - b < 8 and ((x - a) - (y - b)) > -7.4), None))
    forma('pan_cortado', capas(lambda x, y: R(PAN, 3.2 + (y < 5)) if math.hypot((x - 7.5) / 6.2, (y - 7.6) / 5) < 1 and y < 7.6 else None, lambda x, y: R(MIGA, 3) if y in (7,) and 2 < x < 13 else None, lambda x, y: R(PAN, 2.6 if y > 11 else 3.2) if 1.6 < x < 13.6 and 10 <= y <= 13 and not (y == 13 and (x < 3 or x > 12)) else None, lambda x, y: R(MIGA, 4) if y == 10 and 2 < x < 13 else None, lambda x, y: R(MIGA, 4) if (x, y) in ((5, 4), (8, 3), (10, 5), (7, 5)) else None))
    forma('carne_picada', lambda x, y: R(CRUDA, 2 + 2.6 * h2((x + y // 2) // 2, (y + x // 3) // 2, 61) + (y < 7) * 0.6) if math.hypot((x - 7.5) / 6.2, (y - 9) / 4.8) < 1 + 0.08 * math.sin(x * 2.2) else None)
    forma('carne_burger', lambda x, y: (R(CARNE, 1 + (h2(x, y, 62) > 0.7)) if (x + y) % 5 == 0 else R(CARNE, 3.4 + (h2(x, y, 63) - 0.5) + (y < 8) * 0.6)) if math.hypot((x - 7.5) / 6.4, (y - 7.4) / 4.4) < 1 else R(CARNE, 1.4) if math.hypot((x - 7.5) / 6.4, (y - 9.4) / 4.4) < 1 else None)
    forma('filete_pescado', lambda x, y: R(SALMON, 3.2 + ((x - y) % 4 == 0) * 1.6 + (h2(x, y, 64) - 0.5) * 0.6) if math.hypot(((x - 7.5) * 0.8 + (y - 8) * 0.6) / 6.6, ((y - 8) * 0.8 - (x - 7.5) * 0.6) / 3.6) < 1 else None)
    forma('masa_estirada', disco(MIGA, 7.5, 8, 6.6, 5.6, 2.8, 1, 65, 0.8))
    forma('comida_quemada', lambda x, y: (R(FUEGO, 3) if h2(x, y, 66) > 0.94 else R(CUERO, 0.8 + h2(x, y, 67) * 1.8)) if math.hypot((x - 7.5) / 5.8, (y - 9.4) / 4) < 1 + 0.12 * math.sin(math.atan2(y - 9.4, x - 7.5) * 6) else R(GRISES, 2) if (x, y) in ((5, 3), (6, 2), (6, 4), (9, 3), (10, 2), (9, 1), (10, 4)) else None)
    # el cuchillo de cocinero
    forma('cuchillo', capas(lambda x, y: (lambda u, v: R(BLANCO, 8 if v < 0.4 else 6) if 0 <= u <= 11.5 and -1.6 + max(0, u - 7) * 0.42 <= v <= 1.3 else None)((x - 4.6) * 0.707 + (10.4 - y) * 0.707, (x - 4.6) * 0.707 - (10.4 - y) * 0.707), linea(NOGAL, 1.6, 13.6, 4.4, 10.8, 1.2, 3)), 'handheld')
    # el recetario: un libro naranja con un tenedor
    dib('recetario', ('................', '..ooooooooooo...', '.oOnnnnnnnnnOo..', '.oOnnnnnnnnnno..', '.oOnwnwnwnnnnop.', '.oOnwnwnwnnnnop.', '.oOnwwwwwnnnnop.', '.oOnnwwwnnnnnop.', '.oOnnnwnnnccnop.', '.oOnnnwnnnccnop.', '.oOnnnwnnnnnnop.', '.oOnnnwnnnnnnop.', '.oOnnnnnnnnnnop.', '.oooooooooooopp.', '..pppppppppppp..', '................'),
        dict(o=R(NARANJA, 1), O=R(NARANJA, 2), n=R(NARANJA, 4), w=R(BLANCO, 9), p=R(CREMA, 6), c=R(CELESTE, 5)))


# ====================================================================== los efectos
def efecto(n, f, r):
    """18x18: un marco redondeado del color y el dibujo encima."""
    t = Tex(18, 18)
    for y in range(18):
        for x in range(18):
            if (x in (0, 17)) + (y in (0, 17)) < 2:
                t.px(x, y, R(r, 1.2 + (17 - y) / 12) if 0 < x < 17 and 0 < y < 17 else R(r, 0.4))
    for y, l in enumerate(f):
        for x, q in enumerate(l):
            c = {'x': (255, 255, 255, 255), 'o': R(r, 5), 'k': (24, 22, 30, 255), 'a': R(ORO, 5), 'r': R(ROJO, 5)}.get(q)
            if c:
                t.px(2 + x, 2 + y, c)
    t.img().save(f'{px.OUT}/textures/mob_effect/{n}.png')


def efectos():
    efecto('gigante', ('.....xxxx.....', '.....xxxx.....', '.....xxxx.....', '...xxxxxxxx...', '..xxxxxxxxxx..', '..xx.xxxx.xx..', '..xx.xxxx.xx..', '..xx.xxxx.xx..', '.....xxxx.....', '.....x..x...o.', '.....x..x..ooo', '....xx..xx..o.', '....xx..xx.o.o'), ORO)
    efecto('diminuto', ('.oo........oo.', '..oo......oo..', '...oo....oo...', 'oooooo..oooooo', '..............', '......xx......', '......xx......', '.....xxxx.....', '......xx......', '.....x..x.....', 'oooooo..oooooo', '...oo....oo...', '..oo......oo..'), ROSA)
    efecto('volar', ('..............', '.xxx......xxx.', 'xxxxx....xxxxx', 'xxxxxx..xxxxxx', '.xxxxxxxxxxxx.', '..xxxxxxxxxx..', '.xxxxxxxxxxxx.', '..xxx.xx.xxx..', '..xx..xx..xx..', '......xx......', '..o.......o...', '.o...o.o...o..'), CELESTE)
    efecto('aliento_fuego', ('..............', '.xxxxx........', 'xxxxxxx....r..', 'xxkxxxx..r.a..', 'xxxxxxxxraaar.', 'xxxxxxkaaaaaar', 'xxxxxkkaaxaaaa', 'xxxxxxkaaaaaar', 'xxxxxxxxraaar.', '.xxxxxx..r.a..', '..xxxx.....r..'), FUEGO)
    efecto('gases', ('..............', '...oooo.......', '..oxxxxoooo...', '.oxxxxxxxxxo..', '.oxxxxxxxxxxo.', '..oxxxxxxxxxo.', '.oxxxxxxxxxo..', '.oxxxxxxxxo...', '..ooxxxoooo...', '....ooo.......', '...o..........', '..o..o........', '.....o...o....'), VERDE)
    efecto('electrico', ('.......xxx....', '......xxx.....', '.....xxx......', '....xxx....o..', '...xxxxxxx..o.', '..xxxxxxx..o..', '......xxx.....', '.o...xxx......', 'o...xxx...o...', '.o.xxx.....o..', '..xxx.....o...', '..xx..........', '..x...........'), CELESTE)
    efecto('helador', ('......xx......', '..x..xxxx..x..', '..xx..xx..xx..', '...xx.xx.xx...', '....xxxxxx....', '.x...xxxx...x.', 'xxxxxxxxxxxxxx', '.x...xxxx...x.', '....xxxxxx....', '...xx.xx.xx...', '..xx..xx..xx..', '..x..xxxx..x..', '......xx......'), CELESTE)
    efecto('trepa', ('kk..xxxx......', 'kk.xxxxxx.....', 'kk.xkxxkx.....', 'kk.xxxxxx.....', 'kk..xxxx......', 'kk.xxxxxxx....', 'kkxx.xx.xxx...', 'kkx.xxx..xx...', 'kk.xx.xx..xx..', 'kkxx...xx..x..', 'kkx.....xx....', 'kk.......xx...'), ROSA)
    efecto('eco', ('..............', '....oooooo....', '..oo......oo..', '.o..xxxxxx..o.', 'o.xxxxxxxxxx.o', '.xxxxkkkkxxxx.', 'xxxxkkaakkxxxx', '.xxxxkkkkxxxx.', 'o.xxxxxxxxxx.o', '.o..xxxxxx..o.', '..oo......oo..', '....oooooo....'), ORO)


def ver(salida):
    from render import render
    ps = ('ensalada', 'hamburguesa', 'tacos', 'sushi', 'helado', 'tortilla', 'paella', 'pulpo', 'crema_setas', 'curry', 'cocido', 'patatas_fritas', 'churros', 'alitas', 'pizza', 'tarta_tesla', 'macarons', 'vacio')
    im = Image.new('RGBA', (1710, 1160), (92, 116, 136, 255))
    for i, n in enumerate(ps):
        r = render([(N + 'plato_' + n, 0, 0)], 285, bg=(0, 0, 0, 0), yaw=325, pitch=30, scale=15, centro=(8, 5 if n not in ('hamburguesa', 'tarta_tesla', 'patatas_fritas', 'helado') else 7, 8)).convert('RGBA'); im.paste(r, (i % 6 * 285, i // 6 * 285), r)
    for i, n in enumerate(('tomate', 'lechuga', 'cebolla', 'arroz', 'semillas_tomate', 'semillas_lechuga', 'tentaculo', 'queso', 'tomate_rodajas', 'lechuga_troceada', 'cebolla_picada', 'patatas_cortadas', 'queso_lonchas', 'pan_cortado', 'carne_picada', 'filete_pescado', 'masa_estirada', 'carne_burger', 'comida_quemada', 'cuchillo', 'recetario')):
        q = Image.open(f'{px.OUT}/textures/item/{n}.png').convert('RGBA').resize((112, 112), 0); im.paste(q, (10 + i % 15 * 113, 870 + i // 15 * 116), q)
    for i, n in enumerate(('gigante', 'diminuto', 'volar', 'aliento_fuego', 'gases', 'electrico', 'helador', 'trepa', 'eco')):
        q = Image.open(f'{px.OUT}/textures/mob_effect/{n}.png').convert('RGBA').resize((108, 108), 0); im.paste(q, (700 + i * 112, 986), q)
    im.convert('RGB').save(salida)


def build():
    texturas(); build_platos(); iconos(); efectos()

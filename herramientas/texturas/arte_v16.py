"""Texturas y modelos de la v0.16 (utilidades): terminal de la red, reparador, banco de experiencia, aspiradora,
generador de bloques, inhibidor de explosiones, alquimista, tumba, mochilas y mando. python3 arte_v16.py"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import anim_glow, cylx
from arte_granja import maquina, fondo, led, blockstate
from arte_v10 import STONE
from arte_v11 import dist, icono, PAL, SOIL, LEAF
import json, math, os

XP = ramp('#0b2005', '#123508', '#1b4d0b', '#26680f', '#338613', '#43a418', '#5bc220', '#7ddb35', '#a6ee5e', '#d2fa9b',
          '#ecffcf', '#ffffff')
LAVA = ramp('#2a0600', '#4a0d00', '#701800', '#982600', '#bf3800', '#e05000', '#f26c06', '#fa8c14', '#ffae2e', '#ffcd5a',
            '#ffe695', '#fff6d0')
POCION = ramp('#1a0626', '#2c0b40', '#42115e', '#5a197e', '#74249c', '#8f31b8', '#aa44cf', '#c35ee0', '#d880ec', '#e9a6f5',
              '#f5cdfb', '#fdeefe')
MUSGO = ramp('#13200a', '#1d3010', '#284316', '#33571c', '#3f6c22', '#4c822a')


# ====================================================================== terminal de la red
def term_lado(on, fr=0, seed=900):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    # pantalla con una rejilla de objetos
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 10, R(NAVY := ramp('#03060c', '#060c18', '#0a1426', '#0f1e38', '#16294b', '#1e3660'), 2))
    cols = [BRASS, CYAN, GREEN, RED, COPPER, AMBER, PURPLE, BLUE]
    for fila in range(3):
        for col in range(4):
            x, y = 4 + col * 2 + (col // 2) * 0, 4 + fila * 2
            x = 4 + col * 2
            k = (fila * 4 + col + (fr if on else 0)) % len(cols)
            t.px(x, y, R(cols[k], 8 if on else 3))
    # buscador y barra de desplazamiento
    t.hline(4, 10, 10, R(CYAN, 6) if on else R(STEEL, 3))
    t.vline(12, 4, 9, R(STEEL, 4))
    t.px(12, 4 + (fr % 6 if on else 0), R(CYAN, 9) if on else R(STEEL, 6))
    if on:
        t.px(4 + (fr * 2) % 7, 9, R(CYAN, 10))
    # teclado
    for x in range(3, 13, 2):
        t.px(x, 12, R(STEEL, 8)); t.px(x + 1, 12, R(STEEL, 4))
    led(t, 11, 13, CYAN, on)
    t.px(3, 13, R(BRASS, 7)); t.px(4, 13, R(BRASS, 5))
    panel_shadow(t)
    return t


def term_top(on, fr=0, seed=901):
    t = base_panel(STEEL, 4, seed)
    # cuatro bocas de tubo de cobre en las esquinas y un núcleo en el centro
    for (cx, cy) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(cy - 2, cy + 2):
            for x in range(cx - 2, cx + 2):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if d < 2.0:
                    t.px(x, y, R(COPPER, 3) if d < 1.0 else R(COPPER, 7))
    for y in range(6, 10):
        for x in range(6, 10):
            t.px(x, y, R(CYAN, (6 + (fr + x + y) % 4) if on else 2))
    t.border(5, 5, 10, 10, R(STEEL, 9), R(STEEL, 2))
    return t


def build_terminal():
    n = 8
    lados = [term_lado(True, f) for f in range(n)]
    tops = [term_top(True, f) for f in range(n)]
    maquina('terminal_red', term_lado(False), strip(lados), term_top(False), strip(tops), fondo(902),
            glow_lado=anim_glow(lados, lambda x, y: 3 <= x <= 12 and 3 <= y <= 10 or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: 6 <= x <= 9 and 6 <= y <= 9), anim={'frametime': 4})


# ====================================================================== reparador
def rep_lado(on, fr=0, seed=910):
    t = base_panel(STEEL, 5, seed)
    # ventana oscura con un yunque y una espada al rojo encima
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 10, R(STEEL, 1))
    t.rect(4, 6, 12, 7, R(STEEL, 9)); t.hline(4, 12, 6, R(STEEL, 11)); t.hline(3, 4, 6, R(STEEL, 10))
    t.rect(6, 8, 9, 8, R(STEEL, 7))
    t.rect(4, 9, 11, 10, R(STEEL, 8)); t.hline(4, 11, 10, R(STEEL, 5))
    t.hline(5, 11, 5, R(LAVA, 8 if on else 3)); t.px(4, 5, R(BRASS, 8)); t.px(3, 5, R(BRASS, 6))
    if on:
        for k in range(4):
            x = 6 + int(h2(k, fr, seed) * 6)
            y = 3 + int(h2(fr, k, seed + 3) * 2)
            t.px(x, y, R(AMBER, 10 if (k + fr) % 2 else 8))
    # llave inglesa pintada abajo
    t.hline(3, 8, 13, R(BRASS, 7)); t.px(3, 12, R(BRASS, 8)); t.px(9, 12, R(BRASS, 8)); t.px(9, 13, R(BRASS, 6))
    led(t, 11, 13, GREEN, on)
    panel_shadow(t)
    return t


def rep_top(on, fr=0, seed=911):
    t = base_panel(STEEL, 4, seed)
    # bobina de reparación: anillo de cobre con un arco eléctrico en el centro
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 3.6 < d < 5.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
                t.px(x, y, R(COPPER, 6 + (1 if math.sin(a * 8) > 0 else -1)))
            elif d <= 3.6:
                pulso = on and (round(d * 2) + fr) % 4 == 0
                t.px(x, y, R(CYAN, 10 if pulso else 7) if on else R(STEEL, 2))
            elif d < 6.3:
                t.px(x, y, R(STEEL, 9))
    return t


def build_reparador():
    n = 6
    lados = [rep_lado(True, f) for f in range(n)]
    tops = [rep_top(True, f) for f in range(n)]
    maquina('reparador', rep_lado(False), strip(lados), rep_top(False), strip(tops), fondo(912),
            glow_lado=anim_glow(lados, lambda x, y: (3 <= y <= 5 and 3 <= x <= 12) or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) <= 3.6), anim={'frametime': 2})


# ====================================================================== banco de experiencia
def xp_lado(on, fr=0, seed=920):
    t = base_panel(STEEL, 4, seed)
    # ventana redonda con la bola de experiencia girando
    for y in range(16):
        for x in range(16):
            d = dist(x, y, 8, 7.5)
            if d < 5.2:
                t.px(x, y, R(GLASS, 2))
            elif d < 6.1:
                t.px(x, y, R(BRASS, 7 if y < 8 else 5))
    for y in range(16):
        for x in range(16):
            d = dist(x, y, 8, 7.5)
            if d < 3.4:
                a = math.atan2(y + 0.5 - 7.5, x + 0.5 - 8) + (fr * 0.8 if on else 0)
                k = 7 + round(math.sin(a * 2) * 1.5 + (3.4 - d))
                t.px(x, y, R(XP, k if on else max(2, k - 4)))
    t.px(6, 5, R(XP, 11) if on else R(XP, 6))
    led(t, 11, 13, XP, on)
    panel_shadow(t)
    return t


def xp_top(on, fr=0, seed=921):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.6:
                k = 6 + round((4.6 - d) * 1.2) + ((fr + x + y) % 3 == 0 if on else 0)
                t.px(x, y, R(XP, k if on else max(2, k - 4)))
            elif d < 5.6:
                t.px(x, y, R(BRASS, 6))
    return t


def build_banco():
    n = 8
    lados = [xp_lado(True, f) for f in range(n)]
    tops = [xp_top(True, f) for f in range(n)]
    maquina('banco_experiencia', xp_lado(False), strip(lados), xp_top(False), strip(tops), fondo(922),
            glow_lado=anim_glow(lados, lambda x, y: dist(x, y, 8, 7.5) < 3.4 or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 4.6), anim={'frametime': 3})


# ====================================================================== aspiradora
def asp_lado(on, fr=0, seed=930):
    t = base_panel(STEEL, 5, seed)
    # rejilla de entrada
    for y in range(3, 9):
        t.hline(3, 12, y, R(STEEL, 1 if y % 2 else 7))
    # depósito con lo recogido
    t.border(3, 10, 12, 13, R(STEEL, 1), R(STEEL, 9))
    for x in range(4, 12):
        h = 1 + int(h2(x, 0, seed) * 2)
        for y in range(13 - h, 13):
            t.px(x, y, R([STONE, BRASS, LEAF, COPPER][x % 4], 6))
    led(t, 10, 2, CYAN, on)
    if on:
        t.px(4 + (fr * 2) % 8, 3 + (fr % 3) * 2, R(CYAN, 9))
    panel_shadow(t)
    return t


def asp_top(on, fr=0, seed=931):
    t = base_panel(STEEL, 3, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.55 if on else 0)
                t.px(x, y, R(STEEL, 7 if math.sin(a * 4) > 0.35 and d > 1.4 else 1))
            elif d < 6.4:
                t.px(x, y, R(CYAN, 7) if on else R(STEEL, 9))
    t.rect(7, 7, 8, 8, R(STEEL, 10))
    return t


def build_aspiradora():
    n = 8
    lados = [asp_lado(True, f) for f in range(n)]
    tops = [asp_top(True, f) for f in range(n)]
    maquina('aspiradora', asp_lado(False), strip(lados), asp_top(False), strip(tops), fondo(932),
            glow_lado=anim_glow(lados, lambda x, y: (y == 2 and x in (10, 11))),
            glow_top=anim_glow(tops, lambda x, y: 5.6 <= dist(x, y) < 6.4), anim={'frametime': 2})


# ====================================================================== generador de bloques
def gen_lado(on, fr=0, seed=940):
    t = base_panel(STEEL, 4, seed)
    t.border(2, 2, 13, 9, R(STEEL, 1), R(STEEL, 9))
    # agua a la izquierda, lava a la derecha, que se juntan en el centro
    for y in range(3, 9):
        for x in range(3, 7):
            k = 5 + (1 if (y + x + (fr if on else 0)) % 4 == 0 else 0)
            t.px(x, y, R(BLUE, k + 2))
        for x in range(9, 13):
            k = 6 + (2 if (y * 3 + x + (fr if on else 0)) % 5 == 0 else 0)
            t.px(x, y, R(LAVA, k if on else k - 3))
        for x in (7, 8):
            t.px(x, y, R(STONE, 5 + (x + y) % 3))
    t.vline(7, 3, 8, R(STEEL, 3))
    # bloque de roca saliendo por la boca de abajo
    t.border(4, 10, 11, 13, R(STEEL, 1), R(STEEL, 9))
    for y in range(11, 13):
        for x in range(5, 11):
            t.px(x, y, R(STONE, 4 + int(h2(x, y, seed) * 4)))
    led(t, 12, 11, LAVA, on)
    panel_shadow(t)
    return t


def gen_top(on, fr=0, seed=941):
    t = base_panel(STEEL, 4, seed)
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 12):
        for x in range(4, 12):
            t.px(x, y, R(STONE, 4 + int(h2(x, y, seed + (fr // 2 if on else 0)) * 4)))
    t.hline(4, 11, 4, R(STONE, 9))
    return t


def build_generador():
    n = 8
    lados = [gen_lado(True, f) for f in range(n)]
    tops = [gen_top(True, f) for f in range(n)]
    maquina('generador_bloques', gen_lado(False), strip(lados), gen_top(False), strip(tops), fondo(942),
            glow_lado=anim_glow(lados, lambda x, y: (9 <= x <= 12 and 3 <= y <= 8) or (y == 11 and x in (12, 13))),
            anim={'frametime': 3})


# ====================================================================== inhibidor de explosiones
def inh_lado(on, fr=0, seed=950):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    # escudo hexagonal con el rayo partido (una explosión tachada)
    cx, cy = 8, 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = abs(x + 0.5 - cx), abs(y + 0.5 - cy)
            hexd = max(dx * 0.866 + dy * 0.5, dy)
            if hexd < 5.2:
                k = 4 + round((5.2 - hexd) * 0.7)
                pulso = 2 if on and abs(hexd - (fr % 5)) < 0.7 else 0
                t.px(x, y, R(BLUE, k + pulso) if on else R(BLUE, max(1, k - 3)))
            elif hexd < 6.0:
                t.px(x, y, R(STEEL, 9))
    # explosión tachada
    for y in range(3, 13):
        for x in range(3, 13):
            dx, dy = x + 0.5 - 8, y + 0.5 - 7.5
            a = math.atan2(dy, dx)
            r = 2.2 + 1.4 * max(0, math.cos(a * 4))
            if math.hypot(dx, dy) < r:
                t.px(x, y, R(AMBER, 9 if math.hypot(dx, dy) < 1.5 else 7))
    for i in range(8):
        t.px(4 + i, 4 + i, R(RED, 8)); t.px(5 + i, 4 + i, R(RED, 6))
    led(t, 11, 13, BLUE, on)
    panel_shadow(t)
    return t


def inh_top(on, fr=0, seed=951):
    t = base_panel(STEEL, 3, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 3.2:
                t.px(x, y, R(BLUE, 9 if on else 3))
            elif d < 6.2:
                anillo = on and abs(d - (3.2 + (fr % 4) * 0.8)) < 0.45
                t.px(x, y, R(BLUE, 8) if anillo else R(STEEL, 6 if d < 4.2 else 4))
            elif d < 6.8:
                t.px(x, y, R(STEEL, 9))
    return t


def build_inhibidor():
    n = 8
    lados = [inh_lado(True, f) for f in range(n)]
    tops = [inh_top(True, f) for f in range(n)]
    maquina('inhibidor_explosiones', inh_lado(False), strip(lados), inh_top(False), strip(tops), fondo(952, 3),
            glow_lado=anim_glow(lados, lambda x, y: max(abs(x + 0.5 - 8) * 0.866 + abs(y - 7) * 0.5, abs(y - 7)) < 5.2
                                or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 6.2), anim={'frametime': 3})


# ====================================================================== alquimista
def alq_lado(on, fr=0, seed=960):
    t = base_panel(STEEL, 4, seed)
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 11, R(GLASS, 2))
    # tres matraces con líquidos de colores que burbujean
    colores = (POCION, RED, XP)
    for i, cx in enumerate((4, 8, 11)):
        col = colores[i]
        cuello = (cx, cx + 1) if i < 2 else (cx, cx)
        for y in range(4, 7):
            for x in cuello:
                t.px(x, y, R(GLASS, 6))
        for y in range(7, 11):
            ancho = 1 + (y - 6) // 2
            for x in range(cx - ancho + (0 if i < 2 else 0), cx + ancho + (1 if i < 2 else 0)):
                if 3 <= x <= 12:
                    lleno = y >= 8
                    t.px(x, y, R(col, 6 + (1 if (x + y + fr) % 3 == 0 and on else 0)) if lleno else R(GLASS, 5))
        if on:
            by = 9 - (fr + i * 2) % 4
            t.px(cx, by, R(col, 10))
    t.hline(3, 12, 11, R(STEEL, 7))
    led(t, 11, 13, PURPLE, on)
    panel_shadow(t)
    return t


def alq_top(on, fr=0, seed=961):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.8:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.5 if on else 0)
                k = 5 + round(math.sin(a * 3 + d) * 1.5)
                t.px(x, y, R(POCION, k + (2 if on else -1)))
            elif d < 5.8:
                t.px(x, y, R(COPPER, 7))
    if on:
        t.px(6 + fr % 4, 7 + (fr // 2) % 3, R(POCION, 11))
    return t


def build_alquimista():
    n = 8
    lados = [alq_lado(True, f) for f in range(n)]
    tops = [alq_top(True, f) for f in range(n)]
    maquina('alquimista', alq_lado(False), strip(lados), alq_top(False), strip(tops), fondo(962),
            glow_lado=anim_glow(lados, lambda x, y: 3 <= x <= 12 and 8 <= y <= 10 or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 4.8), anim={'frametime': 3})


# ====================================================================== tumba
def tumba_piedra():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5 + int(h2(x, y, 970) * 3) - (1 if y > 12 else 0)
            t.px(x, y, R(STONE, k))
    # grietas y musgo
    for (x, y) in ((3, 4), (4, 5), (4, 6), (12, 9), (11, 10)):
        t.px(x, y, R(STONE, 2))
    for x in range(16):
        for y in range(11, 16):
            if h2(x, y, 971) > 0.62 - (y - 11) * 0.08:
                t.px(x, y, R(MUSGO, 3 + int(h2(y, x, 972) * 3)))
    return t


def tumba_frente():
    t = tumba_piedra()
    # R.I.P. grabado y una cruz
    letras = {'R': ["11.", "1.1", "11.", "1.1", "1.1"], 'I': ["1", "1", "1", "1", "1"], 'P': ["11.", "1.1", "11.", "1..", "1.."]}
    x = 4
    for ch in 'RIP':
        g = letras[ch]
        for yy, fila in enumerate(g):
            for xx, c in enumerate(fila):
                if c == '1':
                    t.px(x + xx, 6 + yy, R(STONE, 1))
        x += len(g[0]) + 1
    t.vline(7, 1, 4, R(STONE, 2)); t.vline(8, 1, 4, R(STONE, 2)); t.hline(6, 9, 2, R(STONE, 2))
    return t


def tierra_top():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 3 + int(h2(x, y, 975) * 3)
            t.px(x, y, R(SOIL, k))
            if h2(x, y, 976) > 0.8:
                t.px(x, y, R(LEAF, 4 + int(h2(y, x, 977) * 3)))
    return t


def build_tumba():
    save(tumba_piedra(), 'tumba_piedra')
    save(tumba_frente(), 'tumba_frente')
    save(tierra_top(), 'tumba_tierra')
    tx = {'piedra': 'voltaje:block/tumba_piedra', 'frente': 'voltaje:block/tumba_frente', 'tierra': 'voltaje:block/tumba_tierra',
          'particle': 'voltaje:block/tumba_piedra'}
    lado_t = lambda u: {'texture': '#tierra', 'uv': u}
    els = [
        # montón de tierra
        {'from': [1, 0, 1], 'to': [15, 2, 15], 'faces': {
            'up': {'texture': '#tierra', 'uv': [1, 1, 15, 15]}, 'down': {'texture': '#tierra', 'uv': [1, 1, 15, 15], 'cullface': 'down'},
            'north': lado_t([1, 14, 15, 16]), 'south': lado_t([1, 14, 15, 16]), 'east': lado_t([1, 14, 15, 16]),
            'west': lado_t([1, 14, 15, 16])}},
        # lápida (detrás, mirando al norte: el frente con R.I.P. da al norte)
        {'from': [3, 2, 11], 'to': [13, 13, 14], 'faces': {
            'north': {'texture': '#frente', 'uv': [3, 3, 13, 14]}, 'south': {'texture': '#piedra', 'uv': [3, 3, 13, 14]},
            'east': {'texture': '#piedra', 'uv': [11, 3, 14, 14]}, 'west': {'texture': '#piedra', 'uv': [2, 3, 5, 14]},
            'up': {'texture': '#piedra', 'uv': [3, 2, 13, 5]}}},
        # remate redondeado
        {'from': [4, 13, 11], 'to': [12, 14, 14], 'faces': {
            'north': {'texture': '#piedra', 'uv': [4, 2, 12, 3]}, 'south': {'texture': '#piedra', 'uv': [4, 2, 12, 3]},
            'east': {'texture': '#piedra', 'uv': [11, 2, 14, 3]}, 'west': {'texture': '#piedra', 'uv': [2, 2, 5, 3]},
            'up': {'texture': '#piedra', 'uv': [4, 2, 12, 5]}}},
        # base de la lápida
        {'from': [2, 2, 10], 'to': [14, 3, 15], 'faces': {
            'north': {'texture': '#piedra', 'uv': [2, 13, 14, 14]}, 'south': {'texture': '#piedra', 'uv': [2, 13, 14, 14]},
            'east': {'texture': '#piedra', 'uv': [10, 13, 15, 14]}, 'west': {'texture': '#piedra', 'uv': [1, 13, 6, 14]},
            'up': {'texture': '#piedra', 'uv': [2, 10, 14, 15]}}},
    ]
    model('tumba', {'parent': 'minecraft:block/block', 'textures': tx, 'elements': els})
    # FACING mira hacia el jugador al morir: la lápida queda detrás, con el R.I.P. hacia él
    rot = {'north': 0, 'south': 180, 'east': 90, 'west': 270}
    blockstate('tumba', {'variants': {f'facing={f}': {'model': 'voltaje:block/tumba', 'y': r} for f, r in rot.items()}})


# ====================================================================== objetos
MOCHILA = ["................",
           ".....oooooo.....",
           "....o......o....",
           "...wwwwwwwwww...",
           "..wWWWWWWWWWWw..",
           "..wWWwwwwwwWWw..",
           "..wWWwccccwWWw..",
           "..wWWwwwwwwWWw..",
           "..wWWWWWWWWWWw..",
           "..wWWWWbBWWWWw..",
           "..wwwwwwwwwwww..",
           "..wWWWWWWWWWWw..",
           "..wWWWWWWWWWWw..",
           "..wWWWWWWWWWWw..",
           "...wwwwwwwwww...",
           "................"]

MOCHILA_G = ["....oooooooo....",
             "...o........o...",
             "..wwwwwwwwwwww..",
             ".wWWWWWWWWWWWWw.",
             ".wWWwwwwwwwwWWw.",
             ".wWWwccccccwWWw.",
             ".wWWwwwwwwwwWWw.",
             ".wWWWWWbBWWWWWw.",
             ".wwwwwwwwwwwwww.",
             ".wWWWWWWWWWWWWw.",
             ".wWbwwwWWwwwbWw.",
             ".wWbWWwWWwWWbWw.",
             ".wWbwwwWWwwwbWw.",
             ".wWWWWWWWWWWWWw.",
             "..wwwwwwwwwwww..",
             "................"]

MANDO = ["..........c.....",
         "..........c.....",
         ".........sSs....",
         ".......sSSSSs...",
         "......sSddddSs..",
         ".....sSdkkkkdSs.",
         ".....sSdkCkkdSs.",
         ".....sSdkkkkdSs.",
         ".....sSddddddSs.",
         ".....sSbSRSbSSs.",
         ".....sSSSSSSSSs.",
         ".....sSbSbSbSSs.",
         ".....sSSSSSSSSs.",
         ".....sSbSbSbSSs.",
         "......sSSSSSSs..",
         ".......ssssss..."]


def build_items():
    pal = dict(PAL)
    pal.update({'w': R(SOIL, 4), 'W': R(SOIL, 6), 'o': R(STEEL, 6), 'c': R(CYAN, 8), 'b': R(COPPER, 6), 'B': R(COPPER, 9)})
    save(icono(MOCHILA, pal), 'mochila', 'item')
    pal_g = dict(pal)
    pal_g.update({'w': R(STEEL, 4), 'W': R(BRASS, 5), 'b': R(BRASS, 8), 'B': R(GOLD, 10), 'c': R(CYAN, 9)})
    save(icono(MOCHILA_G, pal_g), 'mochila_grande', 'item')
    pal_m = dict(PAL)
    pal_m.update({'k': R(CYAN, 5), 'C': R(CYAN, 10), 'R': R(RED, 7), 'b': R(STEEL, 9)})
    save(icono(MANDO, pal_m), 'mando_red', 'item')
    for nombre in ('mochila', 'mochila_grande', 'mando_red'):
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{nombre}'}})


def build():
    build_terminal(); build_reparador(); build_banco(); build_aspiradora(); build_generador(); build_inhibidor()
    build_alquimista(); build_tumba(); build_items()


if __name__ == '__main__':
    build()
    print(len(WRITTEN), 'texturas')

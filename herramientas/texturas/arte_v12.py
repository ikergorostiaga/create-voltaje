"""Texturas y modelos de la v0.12.0: horno de arco y acero, relé y disyuntor, torreta láser, congelador, replicador,
plataforma de drones y dron, tubos de neón y objetos nuevos (lingote de acero, multiherramienta, gancho).
Mismo estilo de siempre (marco de acero con vigas, paneles hundidos, brillos y animaciones).
    python3 arte_v12.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille, port
from arte_granja import maquina, fondo, led, blockstate, LADOS
from arte_items import from_ascii, outline
from arte_v11 import dist, icono, PAL
import json, math, colorsys

ICE = ramp('#0d2333', '#143247', '#1d4560', '#285a7a', '#357295', '#4a8db0', '#68a9c8', '#8cc3dc', '#b2daea', '#d6eef6', '#f2fbfe')
GRAPH = ramp('#101012', '#18181b', '#212125', '#2b2b30', '#37373d', '#45454c', '#56565e')
ACERO = ramp('#14181e', '#1c222a', '#252d37', '#2f3945', '#3a4654', '#475565', '#566678', '#677a8d', '#7b8fa3', '#93a7ba', '#afc1d1', '#cfdde8')

# ------------------------------------------------------------ horno de arco
def arco_lado(on, fr=0, seed=300):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 1) if y < 8 else R(STEEL, 2))
    # dos electrodos de grafito que bajan desde arriba
    for ex in (6, 9):
        for y in range(3, 7):
            t.px(ex, y, R(GRAPH, 4 + (1 if y == 3 else 0)))
        t.px(ex, 3, R(BRASS, 6))
    # el arco entre las puntas (zigzag que cambia)
    if on:
        zig = [(6, 7), (7, 6 + fr % 2), (8, 7 - fr % 2), (9, 7)]
        for (x, y) in zig:
            t.px(x, y, R(CYAN, 10 if (x + fr) % 2 else 9))
        t.px(7 + fr % 2, 5, R(CYAN, 7))
    # crisol con el metal fundido
    for x in range(5, 11):
        t.px(x, 9, R(STEEL, 6)); t.px(x, 10, R(STEEL, 4))
    for x in range(6, 10):
        t.px(x, 8, R(FIRE, 8 + (1 if (x + fr) % 3 == 0 else 0)) if on else R(STEEL, 3))
    t.px(5, 8, R(STEEL, 6)); t.px(10, 8, R(STEEL, 6))
    if on:
        for y in range(3, 8):
            for x in range(4, 12):
                c = t.get(x, y)
                if c == R(STEEL, 1):
                    t.px(x, y, lerpc(c, R(CYAN, 6), 0.12 + 0.04 * (y - 3)))
    hazard_band(t, 3, 12, 12, 12, off=fr if on else 0)
    led(t, 11, 13, CYAN, on)
    panel_shadow(t)
    return t


def arco_top(on, fr=0, seed=301):
    t = base_panel(STEEL, 4, seed)
    round_grille(t, 8, 8, 5.6, STEEL, rim=STEEL, seed=seed)
    # tres electrodos en triángulo
    for (cx, cy) in ((8, 5), (5, 10), (11, 10)):
        for (dx, dy) in ((0, 0), (1, 0), (0, 1), (1, 1)):
            t.px(cx - 1 + dx, cy - 1 + dy, R(GRAPH, 5 if (dx, dy) == (0, 0) else 3))
        t.px(cx - 1, cy - 2, R(BRASS, 6)); t.px(cx, cy - 2, R(BRASS, 5))
        if on:
            t.px(cx, cy, R(CYAN, 9 if fr % 2 else 10))
    panel_shadow(t)
    return t


def build_horno_arco():
    n = 6
    lados = [arco_lado(True, f) for f in range(n)]
    mask_l = lambda x, y: (4 <= x <= 11 and 3 <= y <= 8) or (y == 13 and x == 11)
    tops = [arco_top(True, f) for f in range(n)]
    mask_t = lambda x, y: (x, y) in ((8, 5), (5, 10), (11, 10))
    maquina('horno_arco', arco_lado(False), strip(lados), arco_top(False), strip(tops), fondo(302),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 2})


def bloque_acero():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5 + (1 if h2(x, y, 31) > 0.8 else 0) - (1 if h2(x, y, 32) > 0.9 else 0)
            t.px(x, y, R(ACERO, k))
    # cuatro planchas con bisel
    for (x0, y0) in ((0, 0), (8, 0), (0, 8), (8, 8)):
        t.hline(x0, x0 + 7, y0, R(ACERO, 9)); t.vline(x0, y0, y0 + 7, R(ACERO, 8))
        t.hline(x0, x0 + 7, y0 + 7, R(ACERO, 2)); t.vline(x0 + 7, y0, y0 + 7, R(ACERO, 2))
        for (rx, ry) in ((x0 + 2, y0 + 2), (x0 + 5, y0 + 2), (x0 + 2, y0 + 5), (x0 + 5, y0 + 5)):
            t.px(rx, ry, R(ACERO, 10)); t.px(rx + 1, ry + 1, R(ACERO, 3))
    return t


def build_bloque_acero():
    save(bloque_acero(), 'bloque_acero')
    model('bloque_acero', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'voltaje:block/bloque_acero'}})
    blockstate('bloque_acero', {'variants': {'': {'model': 'voltaje:block/bloque_acero'}}})
    item_model('bloque_acero', {'parent': 'voltaje:block/bloque_acero'})

# ------------------------------------------------------------ relé y disyuntor
def rele_lado(cerrado, seed=303):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 10, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 10):
        for x in range(4, 12):
            t.px(x, y, (22, 24, 30, 255))
    # bornes de cobre a los lados
    for (x0, x1) in ((4, 5), (10, 11)):
        for y in (6, 7):
            for x in range(x0, x1 + 1):
                t.px(x, y, R(COPPER, 7 if y == 6 else 5))
    # la lengüeta: cerrada (tocando los dos bornes) o abierta (levantada)
    if cerrado:
        for x in range(5, 11):
            t.px(x, 5, R(COPPER, 9)); t.px(x, 6, R(COPPER, 6))
    else:
        for i, x in enumerate(range(5, 10)):
            t.px(x, 5 - i // 2, R(COPPER, 8))
    # bobina abajo
    for x in range(6, 10):
        t.px(x, 8, R(COPPER, 5 + (x % 2) * 2))
    led(t, 11, 12, GREEN if cerrado else RED, True)
    t.hline(4, 8, 12, R(STEEL, 9))
    panel_shadow(t)
    return t


def disy_lado(cerrado, seed=304):
    t = base_panel(STEEL, 5, seed)
    t.border(4, 2, 11, 13, R(STEEL, 9), R(STEEL, 2))
    for y in range(3, 13):
        for x in range(5, 11):
            t.px(x, y, R(CREAM, 2 if (x + y) % 5 else 1))
    # ranura y palanca
    for y in range(5, 11):
        t.px(7, y, R(STEEL, 1)); t.px(8, y, R(STEEL, 2))
    py = 5 if cerrado else 9
    for y in (py, py + 1):
        for x in (6, 7, 8, 9):
            t.px(x, y, R(GREEN, 6) if cerrado else R(RED, 6))
    t.hline(6, 9, py, R(GREEN, 8) if cerrado else R(RED, 8))
    # etiquetas ON/OFF (rayitas)
    t.hline(9, 10, 4, R(STEEL, 3)); t.hline(9, 10, 11, R(STEEL, 3))
    led(t, 5, 12, GREEN if cerrado else RED, True)
    panel_shadow(t)
    return t


def build_interruptores():
    rot = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    for nombre, fn in (('rele', rele_lado), ('disyuntor', disy_lado)):
        v = {}
        for c in (False, True):
            s = '_on' if c else '_off'
            tex = fn(c)
            save(tex, nombre + '_lado' + s)
            if nombre == 'rele':
                g = only_glow(tex, lambda x, y: (x, y) == (11, 12) or (c and 5 <= x <= 10 and y == 5))
            else:
                g = only_glow(tex, lambda x, y: (x, y) == (5, 12))
            save(g, nombre + '_lado' + s + '_brillo')
            caras = {'north': 'medidor_salida', 'south': 'medidor_entrada', 'east': nombre + '_lado' + s,
                     'west': nombre + '_lado' + s, 'up': nombre + '_lado' + s, 'down': nombre + '_lado' + s,
                     'particle': nombre + '_lado' + s}
            ov = {f: nombre + '_lado' + s + '_brillo' for f in ('east', 'west', 'up', 'down')}
            framed_model(nombre + s, caras, overlays=ov)
            for f, r in rot.items():
                v[f'cerrado={str(c).lower()},facing={f}'] = dict({'model': f'voltaje:block/{nombre}{s}'}, **r)
        blockstate(nombre, {'variants': v})
        item_model(nombre, {'parent': f'voltaje:block/{nombre}_on'})

# ------------------------------------------------------------ torreta láser
def torreta_base_top(seed=305):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.85 else 0)))
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 6.2 < d < 7.4:
                t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 == 0 else R(STEEL, 1))
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(STEEL, 11)); t.px(x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1, R(STEEL, 2))
    t.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 3))
    return t


def torreta_base_lado(seed=306):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.8 else 0)))
    # placa de abajo (filas 13-15): borde claro, una franja de aviso fina y sombra
    t.hline(0, 15, 13, R(STEEL, 9))
    for x in range(16):
        t.px(x, 14, R(HAZ, 5) if (x // 2) % 2 == 0 else R(STEEL, 1))
    t.hline(0, 15, 15, R(STEEL, 2))
    # columna (filas 3-8)
    for y in range(3, 9):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 6 + (1 if x == 4 else 0) - (2 if x == 11 else 0)))
    for y in (4, 6):
        t.hline(6, 9, y, R(STEEL, 1)); t.hline(6, 9, y + 1, R(STEEL, 9))
    return t


def cabeza_lado(seed=307):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 6 + (1 if h2(x, y, seed) > 0.85 else 0)))
    # cara visible: filas 5-10 (x 4-11)
    t.hline(4, 11, 5, R(STEEL, 10)); t.hline(4, 11, 10, R(STEEL, 3))
    t.vline(4, 5, 10, R(STEEL, 9)); t.vline(11, 5, 10, R(STEEL, 4))
    for x in range(5, 11):
        t.px(x, 8, R(RED, 5)); t.px(x, 7, R(STEEL, 4))
    t.px(5, 6, R(STEEL, 11)); t.px(10, 6, R(STEEL, 11))
    # tapa de arriba (uv 4-12, 4-12): rejilla
    for y in (6, 8, 10):
        t.hline(5, 10, y, R(STEEL, 3))
    return t


def cabeza_frente(seed=308):
    t = base_panel(STEEL, 5, seed)
    # mira roja (ojo del sensor) arriba a la derecha
    for (x, y) in ((10, 4), (11, 4), (10, 5), (11, 5)):
        t.px(x, y, R(RED, 8 if (x, y) == (10, 4) else 6))
    t.border(9, 3, 12, 6, R(STEEL, 2), R(STEEL, 9))
    t.hline(3, 6, 12, R(HAZ, 5)); t.hline(9, 12, 12, R(HAZ, 5))
    panel_shadow(t)
    return t


def canon_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAPH, 3 + round(cylx(y, 0, 15, amp=2))))
    for x in (2, 3, 8, 9):
        for y in range(16):
            t.px(x, y, R(STEEL, 7 if x in (2, 8) else 5))
    return t


def boca_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(RED, 9) if d < 3 else (R(RED, 6) if d < 5.5 else R(GRAPH, 2)))
    return t


def build_torreta():
    save(torreta_base_top(), 'torreta_base_top'); save(torreta_base_lado(), 'torreta_base_lado')
    save(cabeza_lado(), 'torreta_cabeza_lado'); save(cabeza_frente(), 'torreta_cabeza_frente')
    save(only_glow(cabeza_frente(), lambda x, y: 10 <= x <= 11 and 4 <= y <= 5), 'torreta_cabeza_frente_brillo')
    save(canon_tex(), 'torreta_canon'); save(boca_tex(), 'torreta_boca')
    tx = {'particle': V('torreta_base_lado'), 'top': V('torreta_base_top'), 'side': V('torreta_base_lado'),
          'm': V('marco')}
    base = [
        box((1, 0, 1), (15, 3, 15), {'up': fc('#top', uv=[1, 1, 15, 15]), 'down': fc('#m', 'down'),
                                     **{f: fc('#side', uv=[1, 13, 15, 16]) for f in LADOS}}),
        box((4, 3, 4), (12, 9, 12), {f: fc('#side', uv=[4, 3, 12, 9]) for f in LADOS}),
    ]
    model('torreta_laser', block_model(tx, base))
    blockstate('torreta_laser', {'variants': {'': {'model': 'voltaje:block/torreta_laser'}}})
    txc = {'particle': V('torreta_cabeza_lado'), 'l': V('torreta_cabeza_lado'), 'f': V('torreta_cabeza_frente'),
           'g': V('torreta_cabeza_frente_brillo'), 'c': V('torreta_canon'), 'b': V('torreta_boca')}
    cabeza = [
        box((4, 9, 4), (12, 15, 12), {'north': fc('#f', uv=[4, 1, 12, 7]), 'south': fc('#l', uv=[4, 5, 12, 11]),
                                      'east': fc('#l', uv=[4, 5, 12, 11]), 'west': fc('#l', uv=[4, 5, 12, 11]),
                                      'up': fc('#l', uv=[4, 4, 12, 12]), 'down': fc('#l', uv=[4, 4, 12, 12])}),
        box((3.99, 8.99, 3.99), (12.01, 15.01, 4.0), {'north': fc('#g', uv=[4, 1, 12, 7], glow=True)}),
        # aletas de refrigeración a los lados
        box((3, 10, 6), (4, 14, 11), {f: fc('#c', uv=[0, 0, 5, 4]) for f in ('north', 'south', 'west', 'up', 'down')}),
        box((12, 10, 6), (13, 14, 11), {f: fc('#c', uv=[0, 0, 5, 4]) for f in ('north', 'south', 'east', 'up', 'down')}),
        # cañón
        box((7, 11, -3), (9, 13, 4), {'north': fc('#b', uv=[4, 4, 12, 12], glow=True), 'east': fc('#c', uv=[0, 0, 7, 2]),
                                      'west': fc('#c', uv=[0, 0, 7, 2]), 'up': fc('#c', uv=[0, 0, 2, 7], rot=90),
                                      'down': fc('#c', uv=[0, 0, 2, 7], rot=90)}),
        box((6.5, 10.5, -1), (9.5, 13.5, 0), {f: fc('#c', uv=[8, 0, 11, 3]) for f in ('north', 'south', 'east', 'west', 'up', 'down')}),
    ]
    model('torreta_cabeza', block_model(txc, cabeza, render_type='minecraft:cutout'))
    tx_item = dict(tx); tx_item.update(txc); tx_item['particle'] = V('torreta_base_lado')
    model('torreta_laser_item', block_model(tx_item, base + cabeza, render_type='minecraft:cutout'))
    item_model('torreta_laser', {'parent': 'voltaje:block/torreta_laser_item'})

# ------------------------------------------------------------ congelador
def cong_lado(on, fr=0, seed=309):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 10, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 10):
        for x in range(4, 12):
            t.px(x, y, R(ICE, 3 + ((x * 3 + y) % 7 == 0)))
    # cristal de hielo en el centro
    for (x, y, k) in ((7, 5, 9), (8, 5, 8), (6, 6, 8), (7, 6, 10), (8, 6, 9), (9, 6, 7), (7, 7, 9), (8, 7, 10),
                      (6, 8, 7), (9, 8, 6), (7, 8, 8), (8, 8, 8)):
        t.px(x, y, R(ICE, k))
    if on:
        # copos que caen
        for (bx, ph) in ((4, 0), (6, 3), (10, 1), (11, 4), (5, 2)):
            y = 4 + (fr + ph) % 6
            t.px(bx, y, WHITE)
        for y in range(4, 10):
            for x in range(4, 12):
                t.px(x, y, lerpc(t.get(x, y), R(ICE, 9), 0.15))
    # serpentín de refrigerante
    for x in range(3, 13):
        t.px(x, 11 + (x % 2), R(BLUE, 7 if on else 4)); t.px(x, 12 - (x % 2), R(STEEL, 3))
    led(t, 11, 13, ICE, on)
    t.hline(4, 8, 13, R(ICE, 5))
    panel_shadow(t)
    return t


def cong_top(on, fr=0, seed=310):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.6:
                ang = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.5 if on else 0)
                aspa = (math.sin(ang * 4) > 0.2) and d > 1.4
                t.px(x, y, R(ICE, 7 if aspa else 2) if d > 1.4 else R(STEEL, 9))
            elif d < 6.3:
                t.px(x, y, R(STEEL, 8))
    if on:
        for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(ICE, 10))
    panel_shadow(t)
    return t


def build_congelador():
    n = 6
    lados = [cong_lado(True, f) for f in range(n)]
    mask_l = lambda x, y: (x, y) == (11, 13) or (4 <= x <= 11 and 4 <= y <= 9)
    tops = [cong_top(True, f) for f in range(n)]
    mask_t = lambda x, y: (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12))
    maquina('congelador', cong_lado(False), strip(lados), cong_top(False), strip(tops), fondo(311),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 3})

# ------------------------------------------------------------ replicador
def repl_lado(on, fr=0, seed=312):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 12):
        for x in range(4, 12):
            t.px(x, y, R(PURPLE, 1 if (x + y) % 4 else 2))
    # pedestal
    for x in range(5, 11):
        t.px(x, 11, R(STEEL, 8));
    t.hline(6, 9, 10, R(STEEL, 6))
    # el objeto que se está copiando (un cubito en holograma)
    cube = [(7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8), (8, 8), (9, 8), (7, 9), (8, 9)]
    for (x, y) in cube:
        t.px(x, y, R(PURPLE, 7 if on else 4) if (x + y) % 2 else R(PURPLE, 8 if on else 3))
    if on:
        ly = 3 + fr % 8
        for x in range(4, 12):
            t.px(x, ly, R(CYAN, 9))
        for y in range(3, 12):
            for x in range(4, 12):
                if (x, y) not in cube and y != ly:
                    t.px(x, y, lerpc(t.get(x, y), R(PURPLE, 5), 0.2))
    led(t, 11, 13, PURPLE, on)
    t.hline(4, 8, 13, R(PURPLE, 4))
    panel_shadow(t)
    return t


def repl_top(on, fr=0, seed=313):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.8:
                ring = int(d * 1.5 + (fr if on else 0)) % 3 == 0
                t.px(x, y, R(PURPLE, (8 if ring else 5) if on else (4 if ring else 2)))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 8))
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        t.px(x, y, R(PURPLE, 10) if on else R(PURPLE, 6))
    panel_shadow(t)
    return t


def build_replicador():
    n = 8
    lados = [repl_lado(True, f) for f in range(n)]
    mask_l = lambda x, y: (x, y) == (11, 13) or (4 <= x <= 11 and 3 <= y <= 11)
    tops = [repl_top(True, f) for f in range(n)]
    mask_t = lambda x, y: dist(x, y) < 5.8
    maquina('replicador', repl_lado(False), strip(lados), repl_top(False), strip(tops), fondo(314),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 3})

# ------------------------------------------------------------ plataforma de drones
def plat_top(emisora, seed=315):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 3 + (1 if h2(x, y, seed) > 0.85 else 0)))
    # borde a rayas
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            t.px(x, y, R(HAZ, 5) if (i // 2) % 2 == 0 else R(STEEL, 1))
    # círculo y la H
    for y in range(16):
        for x in range(16):
            if 5.0 < dist(x, y) < 5.9:
                t.px(x, y, R(STEEL, 9))
    for y in range(5, 11):
        t.px(5, y, R(HAZ, 6)); t.px(6, y, R(HAZ, 5)); t.px(9, y, R(HAZ, 6)); t.px(10, y, R(HAZ, 5))
    t.hline(7, 8, 7, R(HAZ, 6)); t.hline(7, 8, 8, R(HAZ, 5))
    col = RED if emisora else GREEN
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(col, 8)); t.px(x + 1, y, R(col, 6)); t.px(x, y + 1, R(col, 6)); t.px(x + 1, y + 1, R(col, 5))
    return t


def plat_lado(seed=316):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.85 else 0)))
    t.hline(0, 15, 10, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 2))
    hazard_band(t, 0, 12, 15, 13)
    for x in (2, 7, 12):
        t.px(x, 11, R(STEEL, 11))
    return t


def build_plataforma():
    save(plat_lado(), 'plataforma_drones_lado')
    for em in (True, False):
        s = 'emisora' if em else 'receptora'
        tex = plat_top(em)
        save(tex, 'plataforma_drones_' + s)
        save(only_glow(tex, lambda x, y: x in (2, 3, 12, 13) and y in (2, 3, 12, 13)), 'plataforma_drones_' + s + '_brillo')
        tx = {'particle': V('plataforma_drones_lado'), 'top': V('plataforma_drones_' + s), 'side': V('plataforma_drones_lado'),
              'g': V('plataforma_drones_' + s + '_brillo'), 'm': V('marco')}
        els = [box((0, 0, 0), (16, 6, 16), {'up': fc('#top'), 'down': fc('#m', 'down'),
                                            **{f: fc('#side', f, uv=[0, 10, 16, 16]) for f in LADOS}}),
               box((0, 6, 0), (16, 6.01, 16), {'up': fc('#g', glow=True)})]
        model('plataforma_drones_' + s, block_model(tx, els, render_type='minecraft:cutout'))
    blockstate('plataforma_drones', {'variants': {'emisora=true': {'model': 'voltaje:block/plataforma_drones_emisora'},
                                                  'emisora=false': {'model': 'voltaje:block/plataforma_drones_receptora'}}})
    item_model('plataforma_drones', {'parent': 'voltaje:block/plataforma_drones_emisora'})

# ------------------------------------------------------------ dron
def dron_tex(seed=317):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 6 + (1 if h2(x, y, seed) > 0.85 else 0)))
    t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 15, R(STEEL, 3))
    for x in range(16):
        t.px(x, 7, R(CYAN, 7)); t.px(x, 8, R(CYAN, 5))
    # cámara
    for (x, y) in ((6, 11), (7, 11), (6, 12), (7, 12)):
        t.px(x, y, R(GRAPH, 2))
    t.px(6, 11, R(CYAN, 9))
    return t


def helice_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 3 + round(cylx(y, 0, 15, amp=1.5))))
    for y in range(16):
        t.px(0, y, R(HAZ, 5)); t.px(15, y, R(HAZ, 5))
    return t


def build_dron():
    save(dron_tex(), 'dron'); save(helice_tex(), 'dron_helice')
    tx = {'particle': V('dron'), 'd': V('dron'), 'm': V('marco'), 'h': V('dron_helice')}
    cuerpo = [
        box((5, 1, 5), (11, 4, 11), {'north': fc('#d', uv=[5, 6, 11, 9]), 'south': fc('#d', uv=[5, 6, 11, 9]),
                                     'east': fc('#d', uv=[5, 6, 11, 9]), 'west': fc('#d', uv=[5, 6, 11, 9]),
                                     'up': fc('#d', uv=[5, 0, 11, 6]), 'down': fc('#d', uv=[4, 10, 10, 16])}),
        box((6, 4, 6), (10, 4.5, 10), {f: fc('#m', uv=[0, 0, 4, 1]) for f in ('north', 'south', 'east', 'west')} | {'up': fc('#d', uv=[6, 7, 10, 9])}),
    ]
    for ang in (45, -45):
        cuerpo.append(box((1, 2.5, 7.5), (15, 3.5, 8.5), {f: fc('#d', uv=[0, 0, 14, 1]) for f in FACES},
                          rot={'angle': ang, 'axis': 'y', 'origin': [8, 3, 8]}))
    for (rx, rz) in ((3, 3), (13, 3), (3, 13), (13, 13)):
        cuerpo.append(box((rx - 1, 2.5, rz - 1), (rx + 1, 4.5, rz + 1), {f: fc('#m', uv=[0, 0, 2, 2]) for f in FACES}))
    model('dron_cuerpo', block_model(tx, cuerpo, render_type='minecraft:cutout'))
    helice = [box((4.5, 4.6, 7.5), (11.5, 4.9, 8.5), {f: fc('#h', uv=[0, 6, 16, 9]) for f in FACES}),
              box((7.5, 4.55, 7.5), (8.5, 5.0, 8.5), {f: fc('#m', uv=[0, 0, 1, 1]) for f in FACES})]
    model('dron_helice', block_model(tx, helice, render_type='minecraft:cutout'))
    item = list(cuerpo)
    for (rx, rz) in ((3, 3), (13, 3), (3, 13), (13, 13)):
        for h in helice:
            e = json.loads(json.dumps(h))
            e['from'][0] += rx - 8; e['to'][0] += rx - 8; e['from'][2] += rz - 8; e['to'][2] += rz - 8
            item.append(e)
    disp = {'gui': {'rotation': [30, 225, 0], 'translation': [0, 3, 0], 'scale': [0.9, 0.9, 0.9]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
            'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.8, 0.8, 0.8]}}
    model('dron_item', block_model(tx, item, render_type='minecraft:cutout', display=disp))
    item_model('dron', {'parent': 'voltaje:block/dron_item'})

# ------------------------------------------------------------ tubos de neón
NEON = {'blanco': '#f4fbff', 'naranja': '#ff8a1e', 'magenta': '#ff4fe0', 'azul_claro': '#4fd4ff', 'amarillo': '#ffe63d',
        'lima': '#8dff2e', 'rosa': '#ff8fc0', 'gris': '#8a96a0', 'gris_claro': '#c8d0d6', 'cian': '#1ef0e0',
        'morado': '#b04cff', 'azul': '#3c5cff', 'marron': '#c8743a', 'verde': '#2ed04a', 'rojo': '#ff2a2a', 'negro': '#5a2a9a'}


def neon_tex(hexcol, on):
    c = hexc(hexcol)
    t = Tex()
    for y in range(16):
        for x in range(16):
            # sección del tubo a lo ancho (x 5..10 se ve en el modelo): centro brillante, bordes de cristal
            d = abs(x + 0.5 - 8) / 3.0
            if on:
                if d < 0.34:
                    col = lerpc(c, WHITE, 0.7)
                elif d < 0.7:
                    col = lerpc(c, WHITE, 0.25)
                else:
                    col = c
            else:
                col = lerpc(shade(c, -0.55), (40, 44, 52, 255), 0.45)
                if d < 0.34:
                    col = lerpc(col, (200, 210, 220, 255), 0.18)
            if (y % 8 == 3) and d > 0.7:
                col = lerpc(col, WHITE, 0.25 if on else 0.12)
            t.px(x, y, col)
    return t


def build_neon():
    for nombre, hexcol in NEON.items():
        for on in (True, False):
            s = '' if on else '_apagado'
            save(neon_tex(hexcol, on), f'neon_{nombre}{s}')
            tx = {'particle': V(f'neon_{nombre}{s}'), 't': V(f'neon_{nombre}{s}')}
            els = [box((5, 0, 5), (11, 16, 11), {**{f: fc('#t', uv=[5, 0, 11, 16], glow=on) for f in LADOS},
                                                 'up': fc('#t', 'up', uv=[5, 5, 11, 11], glow=on),
                                                 'down': fc('#t', 'down', uv=[5, 5, 11, 11], glow=on)}, shade=not on)]
            model(f'neon_{nombre}{s}', block_model(tx, els))
        v = {}
        for on in (True, False):
            s = '' if on else '_apagado'
            for ax, r in (('y', {}), ('z', {'x': 90}), ('x', {'x': 90, 'y': 90})):
                v[f'axis={ax},encendido={str(on).lower()}'] = dict({'model': f'voltaje:block/neon_{nombre}{s}'}, **r)
        blockstate(f'neon_{nombre}', {'variants': v})
        item_model(f'neon_{nombre}', {'parent': f'voltaje:block/neon_{nombre}'})

# ------------------------------------------------------------ objetos
PAL2 = dict(PAL)
PAL2.update({'i': R(ACERO, 9), 'I': R(ACERO, 11), 'j': R(ACERO, 6), 'J': R(ACERO, 4), 'k': R(ACERO, 2),
             'y': R(HAZ, 5), 'Y': R(HAZ, 6), 'q': R(GRAPH, 3)})

LINGOTE = ["................",
           "................",
           "................",
           "................",
           "................",
           "......IIIIIII...",
           ".....Iiiiiiijk..",
           "....Iiiiiiijjk..",
           "...Iiiiiiiijkk..",
           "..IIIIIIIIIjk...",
           "..jjjjjjjjjjk...",
           "..kkkkkkkkkk....",
           "................", "................", "................", "................"]

MULTI = ["................",
         "...SSSSSSSSS....",
         "..SHHHHHHHHHS...",
         ".SHiiiiiiiiiHS..",
         ".Sii.....bbiiS..",
         "..s......bb.s...",
         ".........bb.....",
         "........bbb.....",
         ".......ccb......",
         "......cCc.......",
         ".....cCc........",
         "....rrc.........",
         "...rrr..........",
         "..rrr...........",
         ".rr.............",
         "................"]

GANCHO = ["................",
          "..........S.S...",
          "...........H....",
          "..........SHS...",
          "...........c....",
          "..........cC....",
          ".........cC.....",
          "........cC......",
          ".......SSS......",
          "......SHHS......",
          ".....SHddS......",
          "....rrSSS.......",
          "...rrr..........",
          "..rrr...........",
          ".rr.............",
          "................"]


def build_items():
    save(outline(from_ascii(LINGOTE, PAL2)), 'lingote_acero', 'item')
    item_model('lingote_acero', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/lingote_acero'}})
    m = icono(MULTI, PAL2)
    save(m, 'multiherramienta', 'item')
    item_model('multiherramienta', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/multiherramienta'}})
    g = icono(GANCHO, PAL2)
    save(g, 'gancho_electrico', 'item')
    item_model('gancho_electrico', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/gancho_electrico'}})


def build():
    build_horno_arco(); build_bloque_acero(); build_interruptores(); build_torreta(); build_congelador()
    build_replicador(); build_plataforma(); build_dron(); build_neon(); build_items()


if __name__ == '__main__':
    build()

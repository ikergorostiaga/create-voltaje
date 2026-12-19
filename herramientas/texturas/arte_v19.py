"""Texturas y modelos de la v0.19: ventilador, prensa y mezcladora eléctricos, rompedor y colocador de bloques,
papelera, trampolín, pista de aceleración, pantalla LED, foco, lancha eléctrica y los objetos nuevos.
    python3 arte_v19.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, anim_glow, only_glow, cylx
from arte_granja import maquina, fondo, led, blockstate
from arte_v11 import dist, icono, PAL
from arte_v13 import AGUA
from arte_v14 import simple_model, todas
from arte_v17 import GRAFITO
import math

ROT6 = {'north': (0, 0), 'east': (0, 90), 'south': (0, 180), 'west': (0, 270), 'up': (270, 0), 'down': (90, 0)}
ROT4 = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NARANJA = ramp('#2a0f02', '#4a1c04', '#732c06', '#9c3f08', '#c5560c', '#e06e14', '#f28a26', '#fba648', '#ffc47a', '#ffe0b4')
ELASTICO = ramp('#06121f', '#0a1d33', '#0f2b4a', '#153b63', '#1c4e7e', '#26649a', '#347db4', '#4c98cc', '#6fb4e0', '#9ccff0')


# ====================================================================== ventilador eléctrico
def ven_lado(on, fr=0, seed=1200):
    t = base_panel(STEEL, 5, seed)
    # rejilla redonda con la hélice girando detrás
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.2:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.7 if on else 0.3)
                aspa = math.sin(a * 3) > 0.15 and d > 1.4
                if d < 1.5:
                    t.px(x, y, R(STEEL, 9 if (x + y) % 2 else 7))
                elif aspa:
                    t.px(x, y, R(BRASS, 7 + (1 if d < 3 else 0)) if on else R(BRASS, 4))
                else:
                    t.px(x, y, R(GRAFITO, 1))
                if y % 2 == 0 and d > 1.6:
                    t.px(x, y, R(STEEL, 6 if y < 8 else 4))
            elif d < 6.2:
                t.px(x, y, R(STEEL, 9 if y < 8 else 5))
    led(t, 11, 13, CYAN, on)
    panel_shadow(t)
    return t


def ven_top(on, fr=0, seed=1201):
    t = base_panel(STEEL, 4, seed)
    # salida de aire: lamas y corrientes que suben
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 12):
        for x in range(4, 12):
            t.px(x, y, R(GRAFITO, 2))
        if y % 2 == 0:
            t.hline(4, 11, y, R(STEEL, 7))
    if on:
        for x in (5, 8, 10):
            y = 11 - (fr * 2 + x) % 8
            t.px(x, y, R(CYAN, 9)); t.px(x, min(11, y + 1), R(CYAN, 6))
    return t


def build_ventilador():
    n = 9
    lados = [ven_lado(True, f) for f in range(n)]
    tops = [ven_top(True, f) for f in range(n)]
    maquina('ventilador_electrico', ven_lado(False), strip(lados), ven_top(False), strip(tops), fondo(1202),
            glow_lado=anim_glow(lados, lambda x, y: y == 13 and x in (11, 12)), anim={'frametime': 1})


# ====================================================================== prensa eléctrica
def pre_lado(on, fr=0, seed=1210):
    t = base_panel(STEEL, 5, seed)
    t.border(2, 2, 13, 13, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 12, R(GRAFITO, 2))
    # cabezal que baja y sube sobre la plancha
    ciclo = [0, 1, 2, 3, 4, 4, 3, 2, 1, 0]
    baja = ciclo[fr % len(ciclo)] if on else 0
    for y in range(3, 5 + baja):
        t.hline(7, 8, y, R(STEEL, 8 if y % 2 else 6))
    t.rect(4, 5 + baja, 11, 6 + baja, R(STEEL, 9))
    t.hline(4, 11, 7 + baja, R(STEEL, 4))
    # plancha y yunque
    t.rect(5, 11, 10, 11, R(BRASS, 8 if baja >= 4 and on else 6))
    t.rect(4, 12, 11, 12, R(STEEL, 6))
    if on and baja >= 4:
        t.px(3, 10, R(AMBER, 9)); t.px(12, 10, R(AMBER, 9)); t.px(3, 11, R(AMBER, 6)); t.px(12, 11, R(AMBER, 6))
    led(t, 11, 14, AMBER, on)
    panel_shadow(t)
    return t


def pre_top(on, fr=0, seed=1211):
    t = base_panel(STEEL, 4, seed)
    # vástago del pistón visto desde arriba
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 3.2:
                t.px(x, y, R(STEEL, 10 if d < 1.5 else 8))
            elif d < 4.6:
                t.px(x, y, R(HAZ, 6) if ((x + y) // 2) % 2 == 0 else R(GRAFITO, 1))
            elif d < 5.3:
                t.px(x, y, R(STEEL, 3))
    if on:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(AMBER, 9 if fr % 2 else 7))
    return t


def build_prensa():
    n = 10
    lados = [pre_lado(True, f) for f in range(n)]
    tops = [pre_top(True, f) for f in range(n)]
    maquina('prensa_electrica', pre_lado(False), strip(lados), pre_top(False), strip(tops), fondo(1212),
            glow_lado=anim_glow(lados, lambda x, y: y == 14 and x in (11, 12)), anim={'frametime': 2})


# ====================================================================== mezcladora eléctrica
def mez_lado(on, fr=0, seed=1220):
    t = base_panel(STEEL, 5, seed)
    # ventana con el batidor girando dentro de la cubeta
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 12):
        for x in range(3, 13):
            t.px(x, y, R(GRAFITO, 1))
    # líquido
    for y in range(8, 12):
        for x in range(3, 13):
            ola = (x + fr) % 4 == 0 and y == 8
            t.px(x, y, R(AGUA, 7 if ola else 5 + round(cylx(x, 3, 12, amp=1.2))) if on else R(AGUA, 3))
    # eje y aspas
    t.vline(7, 3, 9, R(STEEL, 8)); t.vline(8, 3, 9, R(STEEL, 6))
    fase = fr % 4 if on else 0
    ancho = [4, 2, 0, 2][fase]
    for dx in range(-ancho, ancho + 1):
        t.px(7 + dx if dx <= 0 else 8 + dx - 1, 9, R(STEEL, 9))
        t.px(7 + dx if dx <= 0 else 8 + dx - 1, 10, R(STEEL, 7))
    # cubeta
    t.hline(2, 13, 12, R(BRASS, 6))
    led(t, 11, 14, GREEN, on)
    panel_shadow(t)
    return t


def mez_top(on, fr=0, seed=1221):
    t = base_panel(STEEL, 4, seed)
    # cubeta vista desde arriba con remolino
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.8:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.6 if on else 0)
                esp = math.sin(a * 3 + d * 1.1) > 0.25
                t.px(x, y, R(AGUA, 8 if esp else 6) if on else R(AGUA, 3 if esp else 2))
            elif d < 5.8:
                t.px(x, y, R(BRASS, 8 if y < 8 else 5))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 3))
    t.px(7, 7, R(STEEL, 10)); t.px(8, 8, R(STEEL, 6)); t.px(8, 7, R(STEEL, 8)); t.px(7, 8, R(STEEL, 8))
    return t


def build_mezcladora():
    n = 8
    lados = [mez_lado(True, f) for f in range(n)]
    tops = [mez_top(True, f) for f in range(n)]
    maquina('mezcladora_electrica', mez_lado(False), strip(lados), mez_top(False), strip(tops), fondo(1222),
            glow_lado=anim_glow(lados, lambda x, y: y == 14 and x in (11, 12)), anim={'frametime': 2})


# ====================================================================== papelera eléctrica
def pap_lado(on, fr=0, seed=1230):
    t = base_panel(STEEL, 5, seed)
    # franja de peligro y rejilla con el triturador
    for y in (3, 4):
        for x in range(2, 14):
            t.px(x, y, R(HAZ, 6) if ((x + y) // 2) % 2 == 0 else R(GRAFITO, 1))
    t.border(3, 6, 12, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(7, 12):
        for x in range(4, 12):
            t.px(x, y, R(GRAFITO, 1))
    # dientes que giran
    for i, cx in enumerate((6, 10)):
        for y in range(7, 12):
            for x in range(cx - 2, cx + 2):
                diente = (y + x + (fr if on else 0) * (1 if i == 0 else -1)) % 3 == 0
                if diente:
                    t.px(x, y, R(STEEL, 9) if on else R(STEEL, 6))
    if on:
        t.px(5 + fr % 6, 7 + fr % 4, R(FIRE, 9))
    led(t, 11, 14, RED, on)
    panel_shadow(t)
    return t


def pap_top(on, fr=0, seed=1231):
    t = base_panel(STEEL, 4, seed)
    # boca oscura con chispas
    t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 1))
    for y in range(3, 13):
        for x in range(3, 13):
            d = dist(x, y)
            t.px(x, y, R(GRAFITO, 0 if d < 3 else 1))
    for i in range(3, 13, 2):
        t.px(i, 7, R(STEEL, 6)); t.px(i + 1, 8, R(STEEL, 6))
    if on:
        for k in range(3):
            a = fr * 0.9 + k * 2.1
            x = 8 + int(3 * math.cos(a)); y = 8 + int(3 * math.sin(a))
            t.px(x, y, R(FIRE, 9))
    return t


def build_papelera():
    n = 6
    lados = [pap_lado(True, f) for f in range(n)]
    tops = [pap_top(True, f) for f in range(n)]
    maquina('papelera_electrica', pap_lado(False), strip(lados), pap_top(False), strip(tops), fondo(1232),
            glow_lado=anim_glow(lados, lambda x, y: (y == 14 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: 4 <= x <= 11 and 4 <= y <= 11), anim={'frametime': 2})


# ====================================================================== rompedor y colocador (con frente)
def flecha_lado(seed, col):
    """Lateral con una flecha que señala hacia el frente (hacia arriba de la textura = norte)."""
    t = base_panel(STEEL, 5, seed)
    for y in range(4, 12):
        w = max(0, 3 - abs(y - 6)) if y < 7 else 0
    pts = [(7, 3), (8, 3), (6, 4), (7, 4), (8, 4), (9, 4), (5, 5), (6, 5), (9, 5), (10, 5)]
    for x, y in pts:
        t.px(x, y, R(col, 7))
    for y in range(6, 12):
        t.px(7, y, R(col, 6)); t.px(8, y, R(col, 5))
    panel_shadow(t)
    return t


def rom_frente(on, fr=0, seed=1240):
    t = base_panel(STEEL, 4, seed)
    t.border(2, 2, 13, 13, R(STEEL, 1), R(STEEL, 9))
    # broca vista de frente girando
    for y in range(3, 13):
        for x in range(3, 13):
            d = dist(x, y)
            a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.8 if on else 0)
            if d < 1.3:
                t.px(x, y, R(STEEL, 11))
            elif d < 5.2:
                surco = math.sin(a * 2 + d * 1.6) > 0
                t.px(x, y, R(NARANJA, 7 if surco else 4) if on else R(STEEL, 7 if surco else 4))
            else:
                t.px(x, y, R(GRAFITO, 1))
    return t


def col_frente(on, fr=0, seed=1250):
    t = base_panel(STEEL, 4, seed)
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 9))
    # boca con un bloque que asoma y empujador
    for y in range(4, 12):
        for x in range(4, 12):
            t.px(x, y, R(GRAFITO, 1))
    sale = [0, 1, 2, 3, 3, 2, 1, 0][fr % 8] if on else 0
    k = 2 + sale
    for y in range(8 - k, 8 + k):
        for x in range(8 - k, 8 + k):
            borde = x in (8 - k, 8 + k - 1) or y in (8 - k, 8 + k - 1)
            t.px(x, y, R(STONE_P, 5 if borde else 3))
    for c in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t.px(*c, R(CYAN, 9) if on else R(CYAN, 3))
    return t


def atras(seed):
    t = base_panel(STEEL, 5, seed)
    t.border(4, 4, 11, 11, R(STEEL, 9), R(STEEL, 1))
    for y in (5, 7, 9):
        t.hline(5, 10, y, R(STEEL, 3))
    panel_shadow(t)
    return t


def orientada(nombre, frente_fn, col, n, seed):
    frentes = [frente_fn(True, f) for f in range(n)]
    save(frente_fn(False), nombre + '_frente')
    save(strip(frentes), nombre + '_frente_on', anim={'frametime': 2})
    save(flecha_lado(seed, col), nombre + '_lado')
    save(atras(seed + 1), nombre + '_atras')
    for on in (False, True):
        s = '_on' if on else ''
        caras = {'north': nombre + '_frente' + s, 'south': nombre + '_atras', 'particle': nombre + '_lado'}
        for f in ('east', 'west', 'up', 'down'):
            caras[f] = nombre + '_lado'
        framed_model(nombre + s, caras)
    var = {}
    for f, (rx, ry) in ROT6.items():
        for on in (False, True):
            v = {'model': f'voltaje:block/{nombre}{"_on" if on else ""}'}
            if rx: v['x'] = rx
            if ry: v['y'] = ry
            var[f'activa={"true" if on else "false"},facing={f}'] = v
    blockstate(nombre, {'variants': var})
    item_model(nombre, {'parent': f'voltaje:block/{nombre}'})


def build_orientadas():
    orientada('rompedor_bloques', rom_frente, NARANJA, 8, 1241)
    orientada('colocador_bloques', col_frente, CYAN, 8, 1251)


STONE_P = ramp('#3a332a', '#4d4437', '#615645', '#766953', '#8b7d63', '#a19274')


# ====================================================================== trampolín
def tramp_lona(on, seed=1260):
    t = Tex()
    for y in range(16):
        for x in range(16):
            tejido = (x + y) % 4 == 0 or (x - y) % 4 == 0
            d = dist(x, y)
            k = 5 - (1 if d > 6 else 0) + (1 if tejido else 0)
            t.px(x, y, R(ELASTICO, k + (2 if on and d < 3 else 0)))
    # anillo central que brilla
    for y in range(16):
        for x in range(16):
            if abs(dist(x, y) - 4.5) < 0.6:
                t.px(x, y, R(CYAN, 9) if on else R(CYAN, 3))
    return t


def tramp_lado(seed=1261, luces=0):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, seed=seed)
    t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 1, R(STEEL, 8))
    # muelles
    for x in range(0, 16, 3):
        for y in range(2, 6):
            t.px(x + (y % 2), y, R(STEEL, 9 if y % 2 else 5))
    t.hline(0, 15, 6, R(STEEL, 3))
    # luces de altura
    for i in range(3):
        x = 5 + i * 3
        t.px(x, 4, R(GREEN, 9) if i < luces else R(GREEN, 1))
        t.px(x + 1, 4, R(GREEN, 7) if i < luces else R(GREEN, 1))
    return t


def build_trampolin():
    save(tramp_lona(False), 'trampolin_lona')
    save(tramp_lona(True), 'trampolin_lona_on')
    save(tramp_lado(), 'trampolin_lado')
    for a in (1, 2, 3):
        save(tramp_lado(luces=a), f'trampolin_lado_{a}')
    pata = Tex()
    brushed(pata, 0, 0, 15, 15, STEEL, 5, seed=1262)
    save(pata, 'trampolin_pata')

    def modelo(nombre, lona, lado, glow):
        tx = {'particle': 'trampolin_lado', 'l': lona, 's': lado, 'p': 'trampolin_pata'}
        els = [
            # aro con los muelles (los lados de 16x5)
            box((0, 7, 0), (16, 12, 2), {'north': fc('#s', uv=[0, 0, 16, 5]), 'south': fc('#s', uv=[0, 0, 16, 5]),
                                         'up': fc('#p', uv=[0, 0, 16, 2]), 'down': fc('#p', uv=[0, 0, 16, 2]),
                                         'east': fc('#p', uv=[0, 0, 2, 5]), 'west': fc('#p', uv=[0, 0, 2, 5])}),
            box((0, 7, 14), (16, 12, 16), {'north': fc('#s', uv=[0, 0, 16, 5]), 'south': fc('#s', uv=[0, 0, 16, 5]),
                                           'up': fc('#p', uv=[0, 0, 16, 2]), 'down': fc('#p', uv=[0, 0, 16, 2]),
                                           'east': fc('#p', uv=[0, 0, 2, 5]), 'west': fc('#p', uv=[0, 0, 2, 5])}),
            box((0, 7, 2), (2, 12, 14), {'east': fc('#s', uv=[0, 0, 12, 5]), 'west': fc('#s', uv=[0, 0, 12, 5]),
                                         'up': fc('#p', uv=[0, 0, 2, 12]), 'down': fc('#p', uv=[0, 0, 2, 12])}),
            box((14, 7, 2), (16, 12, 14), {'east': fc('#s', uv=[0, 0, 12, 5]), 'west': fc('#s', uv=[0, 0, 12, 5]),
                                           'up': fc('#p', uv=[0, 0, 2, 12]), 'down': fc('#p', uv=[0, 0, 2, 12])}),
            # lona
            box((2, 10, 2), (14, 11, 14), {'up': fc('#l', uv=[2, 2, 14, 14], glow=glow), 'down': fc('#l', uv=[2, 2, 14, 14])}),
        ]
        for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)):
            els.append(box((x, 0, z), (x + 2, 7, z + 2), todas('#p', uvs={f: [0, 0, 2, 7] for f in ('north', 'south', 'east', 'west')})))
        simple_model(nombre, tx, els, rt='minecraft:cutout')

    modelo('trampolin', 'trampolin_lona', 'trampolin_lado', False)
    for a in (1, 2, 3):
        modelo(f'trampolin_on_{a}', 'trampolin_lona_on', f'trampolin_lado_{a}', True)
    var = {}
    for a in (1, 2, 3):
        var[f'activa=false,altura={a}'] = {'model': 'voltaje:block/trampolin'}
        var[f'activa=true,altura={a}'] = {'model': f'voltaje:block/trampolin_on_{a}'}
    blockstate('trampolin', {'variants': var})
    item_model('trampolin', {'parent': 'voltaje:block/trampolin'})


# ====================================================================== pista de aceleración
def pista_top(on, fr=0, seed=1270):
    t = Tex()
    brushed(t, 0, 0, 15, 15, GRAFITO, 3, seed=seed)
    # bordes de acero
    for y in range(16):
        t.px(0, y, R(STEEL, 8)); t.px(15, y, R(STEEL, 4))
        t.px(1, y, R(HAZ, 6) if (y // 2) % 2 == 0 else R(GRAFITO, 1))
        t.px(14, y, R(HAZ, 6) if (y // 2) % 2 == 0 else R(GRAFITO, 1))
    # chevrones que avanzan hacia arriba (norte)
    for y in range(16):
        for x in range(2, 14):
            dx = abs(x + 0.5 - 8)
            fase = (y + dx * 0.9 + (fr if on else 0)) % 8
            if fase < 2.2:
                t.px(x, y, R(NARANJA, 8 if on else 4) if fase < 1.2 else R(NARANJA, 6 if on else 3))
    return t


def build_pista():
    n = 8
    frames = [pista_top(True, f) for f in range(n)]
    save(pista_top(False), 'pista_aceleracion_top')
    save(strip(frames), 'pista_aceleracion_top_on', anim={'frametime': 1})
    lado = Tex()
    brushed(lado, 0, 0, 15, 15, STEEL, 6, seed=1271)
    lado.hline(0, 15, 0, R(STEEL, 10))
    save(lado, 'pista_aceleracion_lado')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'pista_aceleracion_lado', 't': 'pista_aceleracion_top' + s, 's': 'pista_aceleracion_lado'}
        els = [box((0, 0, 0), (16, 2, 16), {'up': fc('#t', glow=on), 'down': fc('#s', 'down'),
                                             **{f: fc('#s', f, uv=[0, 0, 16, 2]) for f in ('north', 'south', 'east', 'west')}})]
        simple_model('pista_aceleracion' + s, tx, els, rt='minecraft:cutout')
    var = {}
    for f, ry in ROT4.items():
        for on in (False, True):
            v = {'model': f'voltaje:block/pista_aceleracion{"_on" if on else ""}'}
            if ry: v['y'] = ry
            var[f'activa={"true" if on else "false"},facing={f}'] = v
    blockstate('pista_aceleracion', {'variants': var})
    item_model('pista_aceleracion', {'parent': 'voltaje:block/pista_aceleracion'})


# ====================================================================== pantalla LED
def led_frente(on):
    """Matriz de puntos sin marco, para que varias pantallas juntas parezcan una sola."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            punto = x % 2 == 0 and y % 2 == 0
            if punto:
                t.px(x, y, R(GRAFITO, 3 if on else 2))
            else:
                t.px(x, y, R(GRAFITO, 0))
    return t


def build_pantalla():
    save(led_frente(False), 'pantalla_led_frente')
    save(led_frente(True), 'pantalla_led_frente_on')
    marco = Tex()
    brushed(marco, 0, 0, 15, 15, STEEL, 6, seed=1280)
    save(marco, 'pantalla_led_marco')
    atras_t = base_panel(STEEL, 4, 1281)
    save(atras_t, 'pantalla_led_atras')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'pantalla_led_marco', 'f': 'pantalla_led_frente' + s, 'm': 'pantalla_led_marco',
              'a': 'pantalla_led_atras'}
        els = [box((0, 0, 14), (16, 16, 16), {'north': fc('#f'), 'south': fc('#a', 'south'),
                                               'east': fc('#m', 'east', uv=[0, 0, 2, 16]), 'west': fc('#m', 'west', uv=[0, 0, 2, 16]),
                                               'up': fc('#m', 'up', uv=[0, 0, 16, 2]), 'down': fc('#m', 'down', uv=[0, 0, 16, 2])})]
        simple_model('pantalla_led' + s, tx, els)
    var = {}
    for f, ry in ROT4.items():
        for on in (False, True):
            v = {'model': f'voltaje:block/pantalla_led{"_on" if on else ""}'}
            if ry: v['y'] = ry
            var[f'activa={"true" if on else "false"},facing={f}'] = v
    blockstate('pantalla_led', {'variants': var})
    item_model('pantalla_led', {'parent': 'voltaje:block/pantalla_led'})


# ====================================================================== foco
def foco_lente(on):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if on:
                c = lerpc((255, 250, 225, 255), (250, 214, 140, 255), min(1, d / 8))
            else:
                c = R(GLASS, 5 if (x - y) % 5 == 0 else 3)
            t.px(x, y, c)
    # aro de reflejos
    for y in range(16):
        for x in range(16):
            if abs(dist(x, y) - 6.5) < 0.7:
                t.px(x, y, R(STEEL, 10) if on else R(STEEL, 7))
    return t


def foco_cuerpo(seed=1290):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAFITO, 3 + round(cylx(x, 0, 15, amp=2))))
    # aletas de refrigeración
    for y in range(1, 16, 3):
        t.hline(0, 15, y, R(GRAFITO, 6))
    t.hline(0, 15, 0, R(STEEL, 9))
    return t


def build_foco():
    save(foco_lente(False), 'foco_lente')
    save(foco_lente(True), 'foco_lente_on')
    save(foco_cuerpo(), 'foco_cuerpo')
    base = Tex()
    brushed(base, 0, 0, 15, 15, STEEL, 5, seed=1291)
    base.border(0, 0, 15, 15, R(STEEL, 9), R(STEEL, 2))
    save(base, 'foco_base')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'foco_cuerpo', 'l': 'foco_lente' + s, 'c': 'foco_cuerpo', 'b': 'foco_base'}
        els = [
            # placa de anclaje
            box((3, 0, 3), (13, 2, 13), {**todas('#b', uvs={f: [0, 0, 10, 2] for f in ('north', 'south', 'east', 'west')}),
                                          'up': fc('#b', uv=[3, 3, 13, 13]), 'down': fc('#b', 'down', uv=[3, 3, 13, 13])}),
            # horquilla
            box((3, 2, 7), (4, 8, 9), todas('#b', uvs={f: [0, 0, 2, 6] for f in FACES})),
            box((12, 2, 7), (13, 8, 9), todas('#b', uvs={f: [0, 0, 2, 6] for f in FACES})),
            # cuerpo del foco
            box((4, 3, 4), (12, 11, 12), {**{f: fc('#c', uv=[4, 5, 12, 13]) for f in ('north', 'south', 'east', 'west')},
                                           'down': fc('#c', uv=[4, 4, 12, 12])}),
            # visera y lente
            box((3.5, 11, 3.5), (12.5, 12, 12.5), {**{f: fc('#b', uv=[0, 0, 9, 1]) for f in ('north', 'south', 'east', 'west')},
                                                    'down': fc('#b', uv=[0, 0, 9, 9])}),
            box((4.5, 11.01, 4.5), (11.5, 11.9, 11.5), {'up': fc('#l', uv=[2, 2, 14, 14], glow=on)}),
        ]
        simple_model('foco' + s, tx, els, rt='minecraft:cutout')
    rot = {'up': (0, 0), 'down': (180, 0), 'north': (90, 0), 'south': (90, 180), 'west': (90, 270), 'east': (90, 90)}
    var = {}
    for f, (rx, ry) in rot.items():
        for on in (False, True):
            v = {'model': f'voltaje:block/foco{"_on" if on else ""}'}
            if rx: v['x'] = rx
            if ry: v['y'] = ry
            var[f'activa={"true" if on else "false"},facing={f}'] = v
    blockstate('foco', {'variants': var})
    item_model('foco', {'parent': 'voltaje:block/foco'})


# ====================================================================== lancha (modelos sueltos para el renderer)
def build_lancha():
    casco = Tex()
    for y in range(16):
        for x in range(16):
            k = 7 + (1 if y < 2 else 0) - (1 if y > 12 else 0) + (1 if h2(x, y, 1300) > 0.95 else 0)
            casco.px(x, y, R(CREAM, min(6, k - 2)))
    for x in range(16):
        casco.px(x, 6, R(NARANJA, 7)); casco.px(x, 7, R(NARANJA, 5))
        casco.px(x, 14, R(BLUE, 4)); casco.px(x, 15, R(BLUE, 3))
    save(casco, 'lancha_casco')
    cubierta = Tex()
    for y in range(16):
        for x in range(16):
            tabla = y // 4
            cubierta.px(x, y, R(BRASS, 4 + (tabla % 2) + (1 if (x + tabla * 5) % 11 == 0 else 0)))
        if y % 4 == 3:
            cubierta.hline(0, 15, y, R(BRASS, 2))
    save(cubierta, 'lancha_cubierta')
    motor = base_panel(STEEL, 5, 1301)
    motor.border(3, 3, 12, 8, R(STEEL, 1), R(STEEL, 9))
    for x in range(4, 12):
        motor.px(x, 5, R(CYAN, 8)); motor.px(x, 6, R(CYAN, 6))
    lightning(motor, 6, 9, R(AMBER, 9))
    save(motor, 'lancha_motor')
    helice = Tex()
    for y in range(16):
        for x in range(16):
            helice.px(x, y, R(BRASS, 8 if (x + y) % 3 else 6))
    save(helice, 'lancha_helice')

    tx = {'particle': 'lancha_casco', 'c': 'lancha_casco', 'd': 'lancha_cubierta', 'h': 'coche_chasis',
          's': 'coche_asiento', 'v': 'coche_cristal', 'm': 'lancha_motor', 'f': 'coche_faro'}
    lado = lambda: {'north': fc('#c'), 'south': fc('#c'), 'east': fc('#c'), 'west': fc('#c'), 'up': fc('#h'), 'down': fc('#c')}
    els = [
        # fondo
        box((-1, 0, -6), (17, 2, 22), {**todas('#c'), 'up': fc('#d')}),
        # costados
        box((-2, 1, -6), (0, 8, 20), lado()),
        box((16, 1, -6), (18, 8, 20), lado()),
        # popa
        box((0, 1, -6), (16, 8, -4), lado()),
        # proa en cuña (tres escalones que se estrechan) con cubierta
        box((-1, 1, 20), (17, 8, 23), {**todas('#c'), 'up': fc('#d')}),
        box((1, 2, 23), (15, 8, 26), {**todas('#c'), 'up': fc('#d')}),
        box((4, 3, 26), (12, 8, 28), {**todas('#c'), 'up': fc('#d')}),
        # bancos
        box((0, 2, 9), (16, 5, 13), {**todas('#s')}),
        box((0, 2, -4), (16, 5, 0), {**todas('#s')}),
        # consola con volante y parabrisas
        box((3, 2, 15), (13, 9, 18), {**todas('#h'), 'north': fc('#m')}),
        box((7, 9, 15), (9, 11, 16), todas('#h')),
        box((5, 10, 14.5), (11, 11, 15), todas('#h')),
        box((1, 8, 18), (15, 14, 19), {'north': fc('#v'), 'south': fc('#v'), 'up': fc('#h'), 'east': fc('#h'), 'west': fc('#h')}),
        # faro de proa
        box((7, 8, 26.5), (9, 9.5, 27.5), {'south': fc('#f', glow=True), 'up': fc('#f'), 'east': fc('#f'), 'west': fc('#f')}),
        # motor fueraborda: carcasa, columna y eje
        box((5, 5, -11), (11, 13, -6), {**todas('#h'), 'north': fc('#m'), 'east': fc('#m'), 'west': fc('#m')}),
        box((7, -1, -10), (9, 5, -8), todas('#h')),
        box((7.5, -1.5, -10.5), (8.5, 0.5, -9.5), todas('#h')),
    ]
    simple_model('lancha', tx, els, rt='minecraft:cutout')
    tx = {'particle': 'lancha_helice', 'p': 'lancha_helice', 'h': 'coche_chasis'}
    els = [box((7.5, 7.5, 7), (8.5, 8.5, 9), todas('#h')),
           box((7.5, 5, 7.5), (8.5, 11, 8.5), todas('#p'), rot={'origin': [8, 8, 8], 'axis': 'z', 'angle': 22.5}),
           box((5, 7.5, 7.5), (11, 8.5, 8.5), todas('#p'), rot={'origin': [8, 8, 8], 'axis': 'z', 'angle': 22.5})]
    simple_model('lancha_helice', tx, els, rt='minecraft:cutout')


# ====================================================================== objetos
PECHERA = ["................",
           "...SSS....SSS...",
           "..SHHSs..sSHHS..",
           "..SHSSSSSSSSHS..",
           "..SSSSSccSSSSS..",
           "..sSSSccccSSSs..",
           "...SSSSccSSSs...",
           "...SSSkCCkSSs...",
           "...sSSkccdSSs...",
           "...sSSSSSSSSs...",
           "...sSSSSSSSSs...",
           "...sSsssssSSs...",
           "....sssssssss...",
           "................", "................", "................"]

MODULO_F = ["................",
            "................",
            "...dddddddddd...",
            "..dSSSSSSSSSSd..",
            "..dSkkkkkkkkSd..",
            "..dSkaaFFaakSd..",
            "..dSkaFAAFakSd..",
            "..dSkFAAAAFkSd..",
            "..dSkaFAAFakSd..",
            "..dSkkkkkkkkSd..",
            "..dSSSSSSSSSSd..",
            "...dbdbdbdbdd...",
            "................", "................", "................", "................"]

MODULO_S = ["................",
            "................",
            "...dddddddddd...",
            "..dSSSSSSSSSSd..",
            "..dSkkkkkkkkSd..",
            "..dSkPPkkeekSd..",
            "..dSkPPkkeekSd..",
            "..dSkkkcckkkSd..",
            "..dSkkkcckkkSd..",
            "..dSkkkkkkkkSd..",
            "..dSSSSSSSSSSd..",
            "...dbdbdbdbdd...",
            "................", "................", "................", "................"]

CONFIGURADOR = ["................",
                "...........ddd..",
                "..........dCCd..",
                ".........dCcCd..",
                "........dHcCd...",
                ".......dHSdd....",
                "......dHSd......",
                ".....dHSd.......",
                "....dOOd........",
                "...dOooOd.......",
                "..dOokoOd.......",
                "..dOoooOd.......",
                "...dOOOd........",
                "....ddd.........",
                "................", "................"]

CINTURON = ["................",
            "................",
            "................",
            "..ww....b....ww.",
            ".wWWwwwbBbwwwWWw",
            ".wWWWWWbHbWWWWWw",
            ".wwWWwwbbbwwWWww",
            "..wSdwSSdwOOdw..",
            "...Sd.SSd.Od....",
            "...Sd.SSd.Od....",
            "...Sd..Sd.Od....",
            "...dd..dd.dd....",
            "................", "................", "................", "................"]

VISOR = ["................",
         "................",
         "................",
         "..ddddddddddddd.",
         ".dSSSSSSSSSSSSSd",
         ".dSkkkkSSSkkkkSd",
         ".dSkRReSSSkRReSd",
         ".dSkReeSSSkReeSd",
         ".dSkkkkSdSkkkkSd",
         "..dSSSSd.dSSSSd.",
         "...dddd...dddd..",
         "................", "................", "................", "................", "................"]

DOBLE_SALTO = ["................",
               "......dCCd......",
               ".....dCccCd.....",
               "....dCcddcCd....",
               "......dccd......",
               "......dCCd......",
               ".....dCccCd.....",
               "....dCcddcCd....",
               "......dccd......",
               "...dddddddddd...",
               "..dSSSSSSSSSSd..",
               "..dSkkkkkkkkSd..",
               "..dSSSSSSSSSSd..",
               "...dbdbdbdbdd...",
               "................", "................"]

ESCANER = ["................",
           "....dddddddd....",
           "...dSSSSSSSSd...",
           "...dSkkkkkkSd...",
           "...dSkgGgkkSd...",
           "...dSkGcGkkSd...",
           "...dSkgGgkkSd...",
           "...dSkkkkkkSd...",
           "...dSSSSSSSSd...",
           "...dSHdHdHSSd...",
           "...dSSSSSSSSd...",
           "...dSRSSSSaSd...",
           "...dSSSSSSSSd...",
           "....dddddddd....",
           "................", "................"]

LANCHA = ["................",
          "................",
          "................",
          "................",
          "........dd......",
          ".......dvvd.....",
          "......dvvvd.....",
          "..d...dSSSdddd..",
          ".dSd.dWWWWWWWWd.",
          ".dSddWWWWWWWWWWd",
          ".dSOOOOOOOOOOOd.",
          "..ddwwwwwwwwwd..",
          "....ddddddddd...",
          "................", "................", "................"]


def build_items():
    pal = dict(PAL)
    pal.update({'k': R(GRAFITO, 2), 'a': R(FIRE, 6), 'F': R(FIRE, 8), 'A': R(AMBER, 9), 'e': R(RED, 7), 'P': R(PURPLE, 8),
                'O': R(NARANJA, 6), 'o': R(NARANJA, 4), 'w': R(BRASS, 3), 'W': R(BRASS, 5), 'b': R(BRASS, 8), 'B': R(BRASS, 9),
                'R': R(RED, 8), 'g': R(GREEN, 5), 'G': R(GREEN, 8), 'v': (190, 225, 240, 255), 'c': R(CYAN, 9), 'C': R(CYAN, 10)})
    pal_l = dict(pal)
    pal_l.update({'W': R(CREAM, 5), 'w': R(BLUE, 4), 'O': R(NARANJA, 7)})
    for nombre, filas, p, tipo in (('pechera_electrica', PECHERA, pal, 'generated'),
                                   ('modulo_fundidor', MODULO_F, pal, 'generated'),
                                   ('modulo_selector', MODULO_S, pal, 'generated'),
                                   ('configurador', CONFIGURADOR, pal, 'handheld'),
                                   ('cinturon_herramientas', CINTURON, pal, 'generated'),
                                   ('modulo_visor', VISOR, pal, 'generated'),
                                   ('modulo_doble_salto', DOBLE_SALTO, pal, 'generated'),
                                   ('escaner', ESCANER, pal, 'generated'),
                                   ('lancha_electrica', LANCHA, pal_l, 'generated')):
        save(icono(filas, p), nombre, 'item')
        item_model(nombre, {'parent': f'minecraft:item/{tipo}', 'textures': {'layer0': f'voltaje:item/{nombre}'}})


def build():
    build_ventilador(); build_prensa(); build_mezcladora(); build_papelera(); build_orientadas()
    build_trampolin(); build_pista(); build_pantalla(); build_foco(); build_lancha(); build_items()


if __name__ == '__main__':
    build()
    print(len(WRITTEN), 'texturas')

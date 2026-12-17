"""Texturas y modelos de la v0.11.0: invernadero, reciclador, escudo, terminal, ascensor (raíl, motor,
sensor de piso, botonera), reactor de fusión (carcasa, cristal, controlador) y objetos nuevos (mejoras,
espada eléctrica, radar, imán, chatarra). Mismo estilo de siempre (marco de acero con vigas).
    python3 arte_v11.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille, port
from arte_granja import maquina, fondo, led, blockstate, LADOS
from arte_items import from_ascii, outline
import json, math

LEAF = ramp('#0b1f08', '#12320d', '#1a4a12', '#246317', '#2f7d1d', '#3d9824', '#52b32f', '#6fcb44', '#97e06a', '#c3f09d')
SOIL = ramp('#1c120a', '#2a1b0f', '#3a2614', '#4b331b', '#5d4124', '#71512f')
PINK = ramp('#2a0a24', '#4a1240', '#6d1b5e', '#93267e', '#b8349c', '#d94bb7', '#ee6fcd', '#f89ade', '#fdc6ee', '#fff0fa')
PLASMA = CYAN


def dist(x, y, cx=8, cy=8):
    return math.hypot(x + 0.5 - cx, y + 0.5 - cy)


def girar(nombre, modelo_base, extra=''):
    """Variantes de FACING (horizontal) para un modelo que mira al norte."""
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    return {f'facing={f}{extra}': ({'model': f'voltaje:block/{modelo_base}', 'y': r} if r else
                                   {'model': f'voltaje:block/{modelo_base}'}) for f, r in rot.items()}

# ------------------------------------------------------------ invernadero
def inv_lado(on, fr=0, seed=200):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 8))
    # lámpara de cultivo arriba
    for x in range(4, 12):
        t.px(x, 4, R(PINK, 8 if on else 2) if x % 2 == 0 else R(PINK, 6 if on else 1))
    # cristal
    for y in range(5, 10):
        for x in range(4, 12):
            t.px(x, y, R(GLASS, 3 if (x + y) % 7 else 4))
    if on:
        for y in range(5, 10):
            for x in range(4, 12):
                c = t.get(x, y)
                t.px(x, y, lerpc(c, R(PINK, 5), 0.18 + 0.05 * (9 - y) / 4))
    # tierra
    for x in range(4, 12):
        t.px(x, 10, R(SOIL, 3 + (x % 2))); t.px(x, 11, R(SOIL, 2))
    # tres plantas que crecen
    for i, px_ in enumerate((5, 8, 10)):
        alto = (2 + ((fr + i * 3) % 8) // 2) if on else 2
        for k in range(alto):
            yy = 9 - k
            t.px(px_, yy, R(LEAF, 5 + (1 if k == alto - 1 else 0)))
            if k == alto - 1 and alto > 2:
                t.px(px_ - 1, yy, R(LEAF, 7)); t.px(px_ + 1, yy, R(LEAF, 6))
                if alto >= 5:
                    t.px(px_, yy - 1 if yy > 5 else yy, R(AMBER, 7 if i != 1 else 6))
    t.px(11, 5, lerpc(t.get(11, 5), WHITE, 0.35)); t.px(10, 6, lerpc(t.get(10, 6), WHITE, 0.2))
    led(t, 11, 13, LEAF, on)
    t.hline(4, 8, 13, R(BRASS, 5))
    panel_shadow(t)
    return t


def inv_top(on, seed=201):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            if x in (2, 7, 8, 13) or y in (2, 7, 8, 13):
                t.px(x, y, R(STEEL, 6 + (1 if x in (2, 7) or y in (2, 7) else 0)))
            else:
                t.px(x, y, R(GLASS, 3 + ((x + y) % 5 == 0)))
                if on:
                    t.px(x, y, lerpc(t.get(x, y), R(PINK, 6), 0.25))
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        t.px(x, y, R(PINK, 9 if on else 3))
    for (x, y) in ((4, 4), (10, 4), (4, 10), (10, 10)):
        t.px(x, y, R(LEAF, 6)); t.px(x + 1, y + 1, R(LEAF, 4))
    panel_shadow(t)
    return t


def build_invernadero():
    n = 8
    lados = [inv_lado(True, f) for f in range(n)]
    mask_l = lambda x, y: (4 <= x <= 11 and y == 4) or (11 <= x <= 12 and y == 13)
    top_on = inv_top(True)
    mask_t = lambda x, y: 7 <= x <= 8 and 7 <= y <= 8
    maquina('invernadero', inv_lado(False), strip(lados), inv_top(False), strip([top_on] * n), fondo(202),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow([top_on] * n, mask_t), anim={'frametime': 6})

# ------------------------------------------------------------ reciclador
def rec_lado(on, fr=0, seed=203):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 9, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 9):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 1))
    # dientes de la trituradora (dos rodillos que giran)
    for x in range(4, 12):
        fase = (x + (fr if on else 0)) % 3
        t.px(x, 5, R(STEEL, 9 if fase == 0 else 6)); t.px(x, 6, R(STEEL, 5 if fase else 7))
        fase2 = (x - (fr if on else 0)) % 3
        t.px(x, 7, R(STEEL, 5 if fase2 else 7)); t.px(x, 8, R(STEEL, 9 if fase2 == 0 else 6))
    # trocitos de chatarra cayendo
    if on:
        for (bx, ph, col) in ((5, 0, COPPER), (8, 2, BRASS), (10, 1, STEEL)):
            by = 4 + ((fr + ph) % 2)
            t.px(bx, by, R(col, 7))
    hazard_band(t, 3, 11, 12, 12, off=fr if on else 0)
    led(t, 11, 13, AMBER, on)
    panel_shadow(t)
    return t


def rec_top(on, fr=0, seed=204):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 12, R(STEEL, 9), R(STEEL, 2))
    for y in range(4, 12):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 1))
    for y in range(4, 12):
        f1 = (y + (fr if on else 0)) % 3
        f2 = (y - (fr if on else 0)) % 3
        for x in range(4, 8):
            t.px(x, y, R(STEEL, (8 if f1 == 0 else 5) + round(cylx(x, 4, 7, amp=1.2))))
        for x in range(8, 12):
            t.px(x, y, R(STEEL, (8 if f2 == 0 else 5) + round(cylx(x, 8, 11, amp=1.2))))
    t.vline(7, 4, 11, R(STEEL, 0)); t.vline(8, 4, 11, R(STEEL, 0))
    panel_shadow(t)
    return t


def build_reciclador():
    n = 6
    lados = [rec_lado(True, f) for f in range(n)]; tops = [rec_top(True, f) for f in range(n)]
    mask = lambda x, y: 11 <= x <= 12 and y == 13
    maquina('reciclador', rec_lado(False), strip(lados), rec_top(False), strip(tops), fondo(205),
            glow_lado=anim_glow(lados, mask), anim={'frametime': 2})

# ------------------------------------------------------------ escudo de energía
def esc_lado(on, fr=0, seed=206):
    t = base_panel(STEEL, 5, seed)
    # dos bobinas verticales
    for x0 in (3, 10):
        for y in range(3, 13):
            for x in range(x0, x0 + 3):
                k = round(cylx(x, x0, x0 + 2, amp=1.6))
                t.px(x, y, R(COPPER, (6 if y % 2 else 4) + k))
        t.hline(x0, x0 + 2, 3, R(STEEL, 9)); t.hline(x0, x0 + 2, 12, R(STEEL, 3))
    # barra de energía en el centro
    t.border(6, 3, 9, 12, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 12):
        for x in range(7, 9):
            if on:
                k = (y + fr) % 4
                t.px(x, y, R(CYAN, 10 if k == 0 else 8 if k == 1 else 6))
            else:
                t.px(x, y, R(CYAN, 2))
    panel_shadow(t)
    return t


def esc_top(on, fr=0, seed=207):
    t = base_panel(STEEL, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 1.6:
                t.px(x, y, R(CYAN, 11 if on else 3))
            elif d < 5.8:
                anillo = int(d) % 2 == 0
                if on:
                    k = (int(d) - fr) % 4
                    t.px(x, y, R(CYAN, 9 if k == 0 else 6) if anillo else R(STEEL, 3 + round(lt)))
                else:
                    t.px(x, y, R(CYAN, 2) if anillo else R(STEEL, 3 + round(lt)))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 8 + round(lt)))
    panel_shadow(t)
    return t


def build_escudo():
    n = 4
    lados = [esc_lado(True, f) for f in range(n)]; tops = [esc_top(True, f) for f in range(n)]
    mask_l = lambda x, y: 7 <= x <= 8 and 4 <= y <= 11
    mask_t = lambda x, y: dist(x, y) < 1.6 or (dist(x, y) < 5.8 and int(dist(x, y)) % 2 == 0)
    maquina('escudo', esc_lado(False), strip(lados), esc_top(False), strip(tops), fondo(208),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 3})

# ------------------------------------------------------------ terminal de energía
def term_frente(fr=0, seed=209):
    t = base_panel(STEEL, 4, seed)
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(3, 13):
            t.px(x, y, (12, 26, 18, 255))
    # barra de carga
    lleno = 3 + (fr % 8)
    for x in range(4, 12):
        t.px(x, 4, R(GREEN, 7 if x <= lleno else 2))
    # gráfica
    alt = [2, 3, 2, 4, 5, 3, 4, 2]
    for i, x in enumerate(range(4, 12)):
        h = alt[(i + fr) % len(alt)]
        for k in range(h):
            t.px(x, 9 - k, R(GREEN, 6 if k < h - 1 else 8))
    # botones
    for (x, c) in ((4, GREEN), (6, AMBER), (8, RED)):
        t.px(x, 13, R(c, 6)); t.px(x + 1, 13, R(c, 4))
    t.hline(10, 12, 13, R(STEEL, 9))
    return t


def term_lado(seed=210):
    t = base_panel(STEEL, 5, seed)
    for y in (4, 6, 8, 10):
        t.hline(4, 11, y, R(STEEL, 1)); t.hline(4, 11, y + 1, R(STEEL, 8))
    t.hline(5, 10, 12, R(GREEN, 4))
    panel_shadow(t)
    return t


def build_terminal():
    n = 8
    frames = [term_frente(f) for f in range(n)]
    save(strip(frames), 'terminal_frente', anim={'frametime': 10})
    mask = lambda x, y: (3 <= x <= 12 and 3 <= y <= 10) or y == 13 and 4 <= x <= 9
    save(anim_glow(frames, mask), 'terminal_frente_brillo', anim={'frametime': 10})
    save(term_lado(), 'terminal_lado'); save(fondo(211), 'terminal_fondo')
    caras = {'north': 'terminal_frente', 'south': 'terminal_lado', 'east': 'terminal_lado', 'west': 'terminal_lado',
             'up': 'terminal_fondo', 'down': 'terminal_fondo', 'particle': 'terminal_lado'}
    framed_model('terminal', caras, overlays={'north': 'terminal_frente_brillo'})
    blockstate('terminal', {'variants': girar('terminal', 'terminal')})
    item_model('terminal', {'parent': 'voltaje:block/terminal'})

# ------------------------------------------------------------ ascensor: raíl
def rail_frente(seed=212):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.85 else 0)))
    # cremallera de latón en el centro (x 6..9)
    for y in range(16):
        diente = y % 4 < 2
        for x in range(6, 10):
            t.px(x, y, R(BRASS, (7 if diente else 4) + round(cylx(x, 6, 9, amp=1.2))))
    # pestañas a los lados
    for x in (2, 3, 12, 13):
        for y in range(16):
            t.px(x, y, R(STEEL, 8 if x in (2, 12) else 6))
    for y in (2, 10):
        for x in (4, 11):
            t.px(x, y, R(STEEL, 11)); t.px(x, y + 1, R(STEEL, 3))
    return t


def build_rail():
    save(rail_frente(), 'rail_ascensor')
    tx = {'particle': 'voltaje:block/rail_ascensor', 'r': 'voltaje:block/rail_ascensor', 'm': 'voltaje:block/marco'}
    els = [
        # placa de atrás (contra la pared)
        box((2, 0, 14), (14, 16, 16), {'north': fc('#r', uv=[2, 0, 14, 16]), 'south': fc('#m', 'south'),
                                       'east': fc('#m', uv=[0, 0, 2, 16]), 'west': fc('#m', uv=[0, 0, 2, 16]),
                                       'up': fc('#m', 'up', uv=[2, 14, 14, 16]), 'down': fc('#m', 'down', uv=[2, 14, 14, 16])}),
        # pestañas
        box((2, 0, 12), (4, 16, 14), {'north': fc('#r', uv=[2, 0, 4, 16]), 'east': fc('#m', uv=[0, 0, 2, 16]),
                                      'west': fc('#m', uv=[0, 0, 2, 16]), 'up': fc('#m', 'up', uv=[2, 12, 4, 14]),
                                      'down': fc('#m', 'down', uv=[2, 12, 4, 14])}),
        box((12, 0, 12), (14, 16, 14), {'north': fc('#r', uv=[12, 0, 14, 16]), 'east': fc('#m', uv=[0, 0, 2, 16]),
                                        'west': fc('#m', uv=[0, 0, 2, 16]), 'up': fc('#m', 'up', uv=[12, 12, 14, 14]),
                                        'down': fc('#m', 'down', uv=[12, 12, 14, 14])}),
        # cremallera
        box((6, 0, 12), (10, 16, 14), {'north': fc('#r', uv=[6, 0, 10, 16]), 'east': fc('#r', uv=[6, 0, 8, 16]),
                                       'west': fc('#r', uv=[8, 0, 10, 16]), 'up': fc('#r', 'up', uv=[6, 0, 10, 2]),
                                       'down': fc('#r', 'down', uv=[6, 0, 10, 2])}),
    ]
    model('rail_ascensor', block_model(tx, els, parent='minecraft:block/block'))
    blockstate('rail_ascensor', {'variants': girar('rail_ascensor', 'rail_ascensor')})
    item_model('rail_ascensor', {'parent': 'voltaje:block/rail_ascensor'})

# ------------------------------------------------------------ ascensor: motor
def mot_frente(seed=213):
    t = base_panel(STEEL, 4, seed)
    # piñón de latón que engrana en la cremallera
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            a = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
            diente = math.cos(a * 10) > 0.2
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 1.4:
                t.px(x, y, R(STEEL, 2))
            elif d < 2.4:
                t.px(x, y, R(STEEL, 8 + round(lt)))
            elif d < 4.6:
                t.px(x, y, R(BRASS, 5 + round(lt * 1.5)))
            elif d < 5.8 and diente:
                t.px(x, y, R(BRASS, 6 + round(lt * 1.5)))
    panel_shadow(t)
    return t


def mot_atras(on, fr=0, seed=214):
    t = base_panel(STEEL, 5, seed)
    t.border(4, 3, 11, 12, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 12):
        for x in range(5, 11):
            t.px(x, y, (16, 18, 22, 255))
    # flechas arriba y abajo
    arriba = [(7, 5), (8, 5), (6, 6), (9, 6), (7, 6), (8, 6)]
    abajo = [(7, 10), (8, 10), (6, 9), (9, 9), (7, 9), (8, 9)]
    for (x, y) in arriba:
        t.px(x, y, R(GREEN, 8 if on and fr % 2 == 0 else 3))
    for (x, y) in abajo:
        t.px(x, y, R(AMBER, 8 if on and fr % 2 == 1 else 3))
    t.hline(6, 9, 13, R(HAZ, 5))
    panel_shadow(t)
    return t


def mot_lado(seed=215):
    t = base_panel(STEEL, 5, seed)
    hazard_band(t, 3, 3, 12, 4)
    for y in (6, 8, 10):
        t.hline(4, 11, y, R(STEEL, 1)); t.hline(4, 11, y + 1, R(STEEL, 8))
    hazard_band(t, 3, 12, 12, 13, off=1)
    panel_shadow(t)
    return t


def mot_top(seed=216):
    t = base_panel(STEEL, 5, seed)
    round_grille(t, rr=4.6, rim=HAZ, seed=seed)
    return t


def build_motor_ascensor():
    n = 2
    atras = [mot_atras(True, f) for f in range(n)]
    save(mot_frente(), 'motor_ascensor_frente'); save(strip(atras), 'motor_ascensor_atras', anim={'frametime': 10})
    mask = lambda x, y: 5 <= x <= 10 and (5 <= y <= 6 or 9 <= y <= 10)
    save(anim_glow(atras, mask), 'motor_ascensor_atras_brillo', anim={'frametime': 10})
    save(mot_lado(), 'motor_ascensor_lado'); save(mot_top(), 'motor_ascensor_top')
    caras = {'north': 'motor_ascensor_frente', 'south': 'motor_ascensor_atras', 'east': 'motor_ascensor_lado',
             'west': 'motor_ascensor_lado', 'up': 'motor_ascensor_top', 'down': 'motor_ascensor_top',
             'particle': 'motor_ascensor_lado'}
    framed_model('motor_ascensor', caras, overlays={'south': 'motor_ascensor_atras_brillo'})
    blockstate('motor_ascensor', {'variants': girar('motor_ascensor', 'motor_ascensor')})
    item_model('motor_ascensor', {'parent': 'voltaje:block/motor_ascensor'})

# ------------------------------------------------------------ ascensor: sensor de piso
def sensor(on, seed=217):
    t = base_panel(STEEL, 5, seed)
    t.border(4, 2, 11, 13, R(STEEL, 1), R(STEEL, 8))
    for y in range(3, 13):
        for x in range(5, 11):
            t.px(x, y, (16, 18, 22, 255))
    # flecha arriba
    for (x, y) in ((7, 4), (8, 4), (6, 5), (7, 5), (8, 5), (9, 5)):
        t.px(x, y, R(GREEN, 9 if on else 3))
    # flecha abajo
    for (x, y) in ((6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8)):
        t.px(x, y, R(GREEN, 9 if on else 3))
    # botón de llamada
    for (x, y) in ((7, 10), (8, 10), (7, 11), (8, 11)):
        t.px(x, y, R(BRASS, 8 if (x, y) == (7, 10) else 6))
    t.px(6, 10, R(STEEL, 3)); t.px(9, 11, R(STEEL, 8))
    panel_shadow(t)
    return t


def build_sensor():
    off, on = sensor(False), sensor(True)
    save(off, 'sensor_piso'); save(on, 'sensor_piso_on')
    mask = lambda x, y: 6 <= x <= 9 and 4 <= y <= 8
    save(only_glow(on, mask), 'sensor_piso_brillo')
    caras = {f: 'sensor_piso' for f in LADOS}; caras['up'] = caras['down'] = 'terminal_fondo'
    framed_model('sensor_piso', caras)
    caras_on = {f: 'sensor_piso_on' for f in LADOS}; caras_on['up'] = caras_on['down'] = 'terminal_fondo'
    framed_model('sensor_piso_on', caras_on, overlays={f: 'sensor_piso_brillo' for f in LADOS})
    v = {}
    for ll in ('false', 'true'):
        for ac in ('false', 'true'):
            v[f'activo={ac},llamada={ll}'] = {'model': 'voltaje:block/sensor_piso' + ('_on' if ac == 'true' else '')}
    blockstate('sensor_piso', {'variants': v})
    item_model('sensor_piso', {'parent': 'voltaje:block/sensor_piso'})

# ------------------------------------------------------------ ascensor: botonera
def botonera_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 6 + (1 if h2(x, y, 9) > 0.8 else 0)))
    t.border(5, 3, 10, 12, R(STEEL, 9), R(STEEL, 3))
    # botón de subir (verde) y de bajar (ámbar)
    for (x, y) in ((7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6)):
        t.px(x, y, R(GREEN, 7))
    for (x, y) in ((6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10)):
        t.px(x, y, R(AMBER, 7))
    return t


def build_botonera():
    save(botonera_tex(), 'botonera')
    tx = {'particle': 'voltaje:block/botonera', 'b': 'voltaje:block/botonera'}
    els = [box((5, 0, 3), (11, 2, 13), {'up': fc('#b', uv=[5, 3, 11, 13]), 'down': fc('#b', 'down', uv=[5, 3, 11, 13]),
                                         'north': fc('#b', uv=[5, 3, 11, 5]), 'south': fc('#b', uv=[5, 11, 11, 13]),
                                         'east': fc('#b', uv=[3, 3, 5, 13], rot=90), 'west': fc('#b', uv=[3, 3, 5, 13], rot=90)})]
    model('botonera', block_model(tx, els, parent='minecraft:block/block'))
    rot = {
        'face=ceiling,facing=east': {'x': 180, 'y': 270}, 'face=ceiling,facing=north': {'x': 180, 'y': 180},
        'face=ceiling,facing=south': {'x': 180}, 'face=ceiling,facing=west': {'x': 180, 'y': 90},
        'face=floor,facing=east': {'y': 90}, 'face=floor,facing=north': {}, 'face=floor,facing=south': {'y': 180},
        'face=floor,facing=west': {'y': 270},
        'face=wall,facing=east': {'x': 90, 'y': 90}, 'face=wall,facing=north': {'x': 90},
        'face=wall,facing=south': {'x': 90, 'y': 180}, 'face=wall,facing=west': {'x': 90, 'y': 270},
    }
    blockstate('botonera', {'variants': {k: dict({'model': 'voltaje:block/botonera'}, **v) for k, v in rot.items()}})
    item_model('botonera', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/botonera'}})

# ------------------------------------------------------------ reactor de fusión
def carcasa(seed=218):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    # placas remachadas con franja cian
    t.border(3, 3, 12, 12, R(STEEL, 6), R(STEEL, 1))
    for y in range(4, 12):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 3 + (1 if (x + y) % 5 == 0 else 0)))
    for x in range(4, 12):
        t.px(x, 7, R(CYAN, 4)); t.px(x, 8, R(CYAN, 3))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t.px(x, y, R(STEEL, 10))
    panel_shadow(t)
    return t


def cristal():
    t = Tex()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                t.px(x, y, R(STEEL, 7 if x in (0,) or y in (0,) else 4))
            elif x in (1, 14) or y in (1, 14):
                t.px(x, y, R(STEEL, 5))
            else:
                c = R(GLASS, 9)
                a = 55
                if (x - y) in (2, 3) or (x - y) in (-5,):
                    c = R(CYAN, 11); a = 120
                t.px(x, y, (c[0], c[1], c[2], a))
    for (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(STEEL, 10))
    return t


def ctrl_frente(estado, fr=0, seed=219):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 12):
        for x in range(4, 12):
            d = dist(x, y)
            if estado == 'off':
                t.px(x, y, R(STEEL, 1) if d > 2.5 else R(CYAN, 2))
            elif estado == 'formado':
                t.px(x, y, R(CYAN, 5) if abs(d - 2.8) < 0.6 else (R(CYAN, 3) if d < 1.2 else (10, 22, 28, 255)))
            else:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
                giro = (math.sin(a * 3 + fr * math.pi / 4) + 1) / 2
                if d < 1.5:
                    t.px(x, y, R(CYAN, 11))
                elif abs(d - 2.8) < 0.7:
                    t.px(x, y, R(CYAN, 7 + round(giro * 3)))
                elif d < 4.2:
                    t.px(x, y, R(CYAN, 4 + round(giro * 2)))
                else:
                    t.px(x, y, (10, 30, 36, 255))
    # pilotos debajo
    cols = {'off': (RED, 7), 'formado': (AMBER, 7), 'activo': (GREEN, 8)}[estado]
    t.px(4, 13, R(cols[0], cols[1])); t.px(5, 13, R(cols[0], cols[1] - 2))
    t.hline(7, 11, 13, R(STEEL, 9))
    panel_shadow(t)
    return t


def build_reactor():
    save(carcasa(), 'reactor_carcasa')
    framed_model('reactor_carcasa', {f: 'reactor_carcasa' for f in list(LADOS) + ['up', 'down']})
    blockstate('reactor_carcasa', {'variants': {'': {'model': 'voltaje:block/reactor_carcasa'}}})
    item_model('reactor_carcasa', {'parent': 'voltaje:block/reactor_carcasa'})

    save(cristal(), 'reactor_cristal')
    model('reactor_cristal', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent',
                              'textures': {'all': 'voltaje:block/reactor_cristal'}})
    blockstate('reactor_cristal', {'variants': {'': {'model': 'voltaje:block/reactor_cristal'}}})
    item_model('reactor_cristal', {'parent': 'voltaje:block/reactor_cristal'})

    n = 8
    activos = [ctrl_frente('activo', f) for f in range(n)]
    save(ctrl_frente('off'), 'reactor_controlador_off'); save(ctrl_frente('formado'), 'reactor_controlador_formado')
    save(strip(activos), 'reactor_controlador_activo', anim={'frametime': 2})
    mask = lambda x, y: dist(x, y) < 4.2 or (y == 13 and 4 <= x <= 5)
    save(anim_glow(activos, mask), 'reactor_controlador_activo_brillo', anim={'frametime': 2})
    save(only_glow(ctrl_frente('formado'), lambda x, y: abs(dist(x, y) - 2.8) < 0.6 or (y == 13 and 4 <= x <= 5)),
         'reactor_controlador_formado_brillo')
    for est in ('off', 'formado', 'activo'):
        caras = {f: 'reactor_carcasa' for f in list(LADOS) + ['up', 'down']}
        caras['north'] = 'reactor_controlador_' + est
        ov = {'north': f'reactor_controlador_{est}_brillo'} if est != 'off' else None
        framed_model('reactor_controlador_' + est, caras, overlays=ov)
    v = {}
    for fo in ('false', 'true'):
        for ac in ('false', 'true'):
            est = 'activo' if ac == 'true' else ('formado' if fo == 'true' else 'off')
            v.update(girar('', 'reactor_controlador_' + est, f',activa={ac},formado={fo}'))
    blockstate('reactor_controlador', {'variants': v})
    item_model('reactor_controlador', {'parent': 'voltaje:block/reactor_controlador_formado'})

# ------------------------------------------------------------ objetos
PAL = {'s': R(STEEL, 4), 'S': R(STEEL, 7), 'H': R(STEEL, 10), 'd': R(STEEL, 2), 'c': R(CYAN, 8), 'C': R(CYAN, 10),
       'k': R(CYAN, 5), 'r': R(RUBBER, 4), 'o': R(COPPER, 6), 'O': R(COPPER, 8), 'b': R(BRASS, 6), 'B': R(BRASS, 8),
       'g': R(GREEN, 3), 'G': R(GREEN, 5), 'R': R(RED, 6), 'e': R(RED, 4), 'w': R(SOIL, 4), 'W': R(SOIL, 5),
       'a': R(AMBER, 7), 'l': R(LEAF, 6), 'L': R(LEAF, 8), 'p': R(BLUE, 6), 'P': R(BLUE, 8)}


def icono(rows, pal=PAL):
    return outline(from_ascii(rows, pal))


TARJETA = ["................",
           "................",
           "..gggggggggggg..",
           "..gGGGGGGGGGGg..",
           "..gG........Gg..",
           "..gG........Gg..",
           "..gG........Gg..",
           "..gG........Gg..",
           "..gG........Gg..",
           "..gG........Gg..",
           "..gGGGGGGGGGGg..",
           "..gggggggggggg..",
           "...b.b.b.b.b.b..",
           "...b.b.b.b.b.b..",
           "................",
           "................"]

SIMBOLOS = {
    'mejora_velocidad': (["RR..RR..", ".RR..RR.", "..RR..RR", ".RR..RR.", "RR..RR..", "........"], {}),
    'mejora_area': (["PP....PP", "P......P", "..pppp..", "..pppp..", "P......P", "PP....PP"], {}),
    'mejora_eficiencia': ([".....LL.", "...LLLL.", "..LLlLL.", ".LLlLL..", ".LlLL...", "L.LL...."], {}),
}


def mejora(nombre):
    t = icono(TARJETA)
    rows, _ = SIMBOLOS[nombre]
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in PAL:
                t.px(4 + x, 4 + y, PAL[ch])
    return t


ESPADA = ["................",
          "..............HC",
          ".............HcC",
          "............HcC.",
          "...........HcC..",
          "..........HcC...",
          ".........HcC....",
          "........HcC.....",
          "...b...HcC......",
          "...bb.HcC.......",
          "....bbcC........",
          ".....bb.........",
          "....rrbb........",
          "...rrr..b.......",
          "..rrr...........",
          ".rr............."]

RADAR = ["................",
         "..........H.....",
         "..........S.....",
         "..........S.....",
         "...SSSSSSSSSSS..",
         "..SHHHHHHHHHHSs.",
         "..SHddddddddHSs.",
         "..SHdgGggggdHSs.",
         "..SHdgggGggdHSs.",
         "..SHdggGgggdHSs.",
         "..SHdgggggGdHSs.",
         "..SHddddddddHSs.",
         "..SSSSaSSRSSSSs.",
         "...sssssssssss..",
         "................",
         "................"]

IMAN = ["................",
        "................",
        "...RRRRRRRRRR...",
        "..RReeeeeeeeRR..",
        "..Re........eR..",
        "..Re........eR..",
        "..Re........eR..",
        "..Re........eR..",
        "..Re........eR..",
        "..HH........HH..",
        "..SS........SS..",
        "..HH........HH..",
        "..ss........ss..",
        "................",
        "................",
        "................"]

CHATARRA = ["................",
            "................",
            "................",
            "................",
            "................",
            "......H.........",
            ".....SSo...b....",
            "....SsSOo.bB....",
            "...sSdSoobbS....",
            "..SsdSSHoSsSH...",
            "..sSOoSsSdSSs...",
            ".SsoOSbBsSsoOS..",
            ".ssssssssssssss.",
            "................",
            "................",
            "................"]

CAJA = ["................",
        "................",
        ".....H..o..b....",
        "....SSoOobBS....",
        "..wwwwwwwwwwww..",
        "..WSSSSSSSSSSW..",
        "..WwwwwwwwwwwW..",
        "..WWWWWWWWWWWW..",
        "..WwwwwwwwwwwW..",
        "..WSSSSSSSSSSW..",
        "..WwwwwwwwwwwW..",
        "..WWWWWWWWWWWW..",
        "..WSSSSSSSSSSW..",
        "..wwwwwwwwwwww..",
        "................",
        "................"]

BOTONERA_ITEM = ["................",
                 "................",
                 "................",
                 ".....SSSSSS.....",
                 ".....SHHHHS.....",
                 ".....SH..HS.....",
                 ".....SH..HS.....",
                 ".....SHHHHS.....",
                 ".....SHHHHS.....",
                 ".....SH..HS.....",
                 ".....SH..HS.....",
                 ".....SHHHHS.....",
                 ".....SSSSSS.....",
                 "................",
                 "................",
                 "................"]


def build_items():
    for n in ('mejora_velocidad', 'mejora_area', 'mejora_eficiencia'):
        save(mejora(n), n, 'item')
        item_model(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{n}'}})
    esp = icono(ESPADA)
    save(esp, 'espada_electrica', 'item')
    item_model('espada_electrica', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/espada_electrica'}})
    rad = icono(RADAR)
    save(rad, 'radar_minerales', 'item')
    item_model('radar_minerales', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/radar_minerales'}})
    im = icono(IMAN)
    for (x, y) in ((2, 13), (13, 13), (3, 14), (12, 14)):
        im.px(x, y, R(CYAN, 9))
    save(im, 'iman_bolsillo', 'item')
    item_model('iman_bolsillo', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/iman_bolsillo'}})
    save(icono(CHATARRA), 'chatarra', 'item')
    item_model('chatarra', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/chatarra'}})
    save(icono(CAJA), 'caja_chatarra', 'item')
    item_model('caja_chatarra', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/caja_chatarra'}})
    bot = icono(BOTONERA_ITEM)
    for (x, y) in ((7, 5), (8, 5), (7, 6), (8, 6)):
        bot.px(x, y, R(GREEN, 7))
    for (x, y) in ((7, 9), (8, 9), (7, 10), (8, 10)):
        bot.px(x, y, R(AMBER, 7))
    save(bot, 'botonera', 'item')


def build():
    build_invernadero(); build_reciclador(); build_escudo(); build_terminal(); build_rail(); build_motor_ascensor()
    build_sensor(); build_botonera(); build_reactor(); build_items()


if __name__ == '__main__':
    build()

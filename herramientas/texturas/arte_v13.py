"""Texturas y modelos de la v0.13.0: torres de alta tensión y celosía, turbina hidráulica, patinete, robot,
mesa de encantar eléctrica, clonadora y jaula, controlador del clima, sensor, sirena y puerta automática,
paneles solares avanzado y gigante, fermentador, generador de biocombustible y el biocombustible.
Mismo estilo de siempre (marco de acero con vigas, paneles hundidos, brillos y animaciones).
    python3 arte_v13.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille
from arte_granja import maquina, fondo, led, blockstate, LADOS
from arte_items import from_ascii, outline
from arte_v11 import dist, icono, PAL
from arte_v12 import ACERO, GRAPH
import json, math, os

AGUA = ramp('#06142a', '#0a2142', '#0f305c', '#154178', '#1d5594', '#286bb0', '#3784c8', '#4f9edb', '#70b8e8', '#9ad2f2', '#c8e9fa')
BIO = ramp('#1a1a06', '#2c2c0a', '#42420f', '#5a5a14', '#73731a', '#8c8c22', '#a6a62c', '#bcbc3a', '#d0d04e', '#e2e26a', '#f0f08e')
LILA = PURPLE


def rot_facing():
    return {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}

# ------------------------------------------------------------ turbina hidráulica
def turb_lado(on, fr=0, seed=400):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(4, 12):
            t.px(x, y, R(AGUA, 2))
    # rodete de la turbina (aspas curvas que giran)
    for y in range(3, 11):
        for x in range(4, 12):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 7)
            if d < 3.8:
                ang = math.atan2(y + 0.5 - 7, x + 0.5 - 8) - (fr * 0.55 if on else 0) - d * 0.35
                aspa = math.sin(ang * 5) > 0.25
                t.px(x, y, R(STEEL, 9 if aspa else 4) if d > 1.1 else R(BRASS, 7))
    if on:
        for (bx, ph) in ((4, 0), (11, 2), (5, 4)):
            t.px(bx, 3 + (fr + ph) % 8, R(AGUA, 9))
    # tubería de entrada de agua abajo
    for x in range(3, 13):
        t.px(x, 12, R(AGUA, 6 if on else 4)); t.px(x, 13, R(STEEL, 3))
    led(t, 11, 13, AGUA, on)
    panel_shadow(t)
    return t


def turb_top(on, fr=0, seed=401):
    t = base_panel(STEEL, 4, seed)
    round_grille(t, 8, 8, 5.6, STEEL, rim=STEEL, seed=seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.6:
                ang = math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.6 if on else 0)
                if math.sin(ang * 3) > 0.5:
                    t.px(x, y, R(AGUA, 6 if on else 3))
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        t.px(x, y, R(BRASS, 7))
    panel_shadow(t)
    return t


def build_turbina():
    n = 8
    lados = [turb_lado(True, f) for f in range(n)]
    tops = [turb_top(True, f) for f in range(n)]
    mask_l = lambda x, y: (x, y) == (11, 13)
    maquina('turbina_hidraulica', turb_lado(False), strip(lados), turb_top(False), strip(tops), fondo(402),
            glow_lado=anim_glow(lados, mask_l), anim={'frametime': 2})

# ------------------------------------------------------------ controlador del clima
def clima_lado(on, fr=0, seed=403):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 10, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 10):
        for x in range(4, 12):
            t.px(x, y, (16, 24, 34, 255))
    icono_n = (fr // 4) % 3 if on else 0
    if icono_n == 0:      # sol
        for y in range(3, 10):
            for x in range(4, 12):
                d = math.hypot(x + 0.5 - 8, y + 0.5 - 6.5)
                if d < 1.9:
                    t.px(x, y, R(AMBER, 8 if on else 4))
                elif d < 3.2 and (x + y) % 2 == 0:
                    t.px(x, y, R(AMBER, 6 if on else 3))
    elif icono_n == 1:    # nube con lluvia
        for (x, y) in ((6, 5), (7, 4), (8, 4), (9, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6)):
            t.px(x, y, R(STEEL, 11))
        for (x, ph) in ((6, 0), (8, 1), (10, 0)):
            t.px(x, 7 + (fr + ph) % 3, R(AGUA, 8))
    else:                 # rayo
        for (x, y) in ((6, 4), (7, 4), (8, 4), (9, 5), (6, 5), (7, 5), (8, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6)):
            t.px(x, y, R(STEEL, 9))
        for (x, y) in ((8, 7), (7, 8), (8, 8), (7, 9)):
            t.px(x, y, R(AMBER, 9))
    # botonera
    for i, x in enumerate((4, 6, 8, 10)):
        t.px(x, 12, R((AMBER, AGUA, CYAN, PURPLE)[i], 7 if on and (fr // 4) % 4 == i else 4))
    led(t, 11, 13, CYAN, on)
    panel_shadow(t)
    return t


def clima_top(on, fr=0, seed=404):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.8:
                ang = (math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.4 if on else 0)) % (2 * math.pi)
                k = 3
                if on and ang < 0.9:
                    k = 8 - int(ang * 5)
                if abs(d - 3) < 0.5 or abs(d - 5) < 0.4:
                    k = max(k, 5)
                t.px(x, y, R(CYAN, k))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 8))
    t.px(7, 7, R(STEEL, 11)); t.px(8, 8, R(STEEL, 11)); t.px(8, 7, R(STEEL, 9)); t.px(7, 8, R(STEEL, 9))
    panel_shadow(t)
    return t


def build_clima():
    n = 12
    lados = [clima_lado(True, f) for f in range(n)]
    tops = [clima_top(True, f) for f in range(n)]
    mask_l = lambda x, y: (4 <= x <= 11 and 3 <= y <= 9) or y == 12 or (x, y) == (11, 13)
    mask_t = lambda x, y: dist(x, y) < 5.8
    maquina('controlador_clima', clima_lado(False), strip(lados), clima_top(False), strip(tops), fondo(405),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 3})

# ------------------------------------------------------------ mesa de encantar eléctrica
RUNAS = ["X.X", ".X.", "XX.", "X..", ".XX", "X.X", "XXX", ".X."]


def enc_lado(on, fr=0, seed=406):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(4, 12):
            t.px(x, y, R(LILA, 1))
    # libro abierto
    for x in range(5, 11):
        t.px(x, 8, R(CREAM, 4 if x != 8 else 2)); t.px(x, 9, R(COPPER, 3))
    for x in range(5, 8):
        t.px(x, 7, R(CREAM, 5))
    for x in range(8, 11):
        t.px(x, 7, R(CREAM, 6))
    # runas flotando encima
    for i in range(4):
        col = 4 + i * 2 - 1
        rr = RUNAS[(i + (fr if on else 0)) % len(RUNAS)]
        yy = 3 + ((fr + i) % 3 if on else 1)
        for j, ch in enumerate(rr):
            if ch == 'X' and col + j < 12:
                t.px(col + (j % 2), yy + j // 2, R(LILA, 9 if on else 4))
    # cristal de lapislázuli
    t.px(4, 12, R(BLUE, 7)); t.px(5, 12, R(BLUE, 9)); t.px(6, 12, R(BLUE, 6))
    led(t, 11, 13, LILA, on)
    panel_shadow(t)
    return t


def enc_top(on, fr=0, seed=407):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 4.5 < d < 6.2:
                ang = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
                runa = int((ang + math.pi) * 3 + (fr if on else 0)) % 3 == 0
                t.px(x, y, R(LILA, (8 if runa else 4) if on else (4 if runa else 2)))
            elif d < 4.5:
                t.px(x, y, R(GRAPH, 2))
    # libro en el centro
    for y in range(6, 10):
        for x in range(5, 11):
            t.px(x, y, R(CREAM, 5 if x < 8 else 6))
    t.vline(8, 6, 9, R(COPPER, 4))
    panel_shadow(t)
    return t


def build_encantadora():
    n = 8
    lados = [enc_lado(True, f) for f in range(n)]
    tops = [enc_top(True, f) for f in range(n)]
    mask_l = lambda x, y: (4 <= x <= 11 and 3 <= y <= 6) or (x, y) == (11, 13)
    mask_t = lambda x, y: 4.5 < dist(x, y) < 6.2
    maquina('encantadora', enc_lado(False), strip(lados), enc_top(False), strip(tops), fondo(408),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 4})

# ------------------------------------------------------------ clonadora
def clon_lado(on, fr=0, seed=409):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 2, 12, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 12):
        for x in range(4, 12):
            t.px(x, y, R(GREEN, 2 if (x + y) % 3 else 3))
    # silueta del bicho que se está formando
    sil = [(7, 4), (8, 4), (7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6), (6, 7), (7, 7), (8, 7), (9, 7),
           (7, 8), (8, 8), (7, 9), (8, 9), (6, 10), (9, 10)]
    for (x, y) in sil:
        t.px(x, y, R(GREEN, 6 if on else 3))
    if on:
        ly = 3 + fr % 9
        for x in range(4, 12):
            t.px(x, ly, R(GREEN, 9))
        for (bx, ph) in ((5, 0), (10, 3)):
            t.px(bx, 11 - (fr + ph) % 8, R(GREEN, 8))
    led(t, 11, 13, GREEN, on)
    t.hline(4, 8, 13, R(GREEN, 4))
    panel_shadow(t)
    return t


def clon_top(on, fr=0, seed=410):
    t = base_panel(STEEL, 4, seed)
    round_grille(t, 8, 8, 5.6, STEEL, rim=STEEL, seed=seed)
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        t.px(x, y, R(GREEN, 9 if on else 4))
    panel_shadow(t)
    return t


def build_clonadora():
    n = 9
    lados = [clon_lado(True, f) for f in range(n)]
    tops = [clon_top(True, f) for f in range(n)]
    mask_l = lambda x, y: (4 <= x <= 11 and 3 <= y <= 11) or (x, y) == (11, 13)
    mask_t = lambda x, y: 7 <= x <= 8 and 7 <= y <= 8
    maquina('clonadora', clon_lado(False), strip(lados), clon_top(False), strip(tops), fondo(411),
            glow_lado=anim_glow(lados, mask_l), glow_top=anim_glow(tops, mask_t), anim={'frametime': 3})

# ------------------------------------------------------------ fermentador
def ferm_lado(on, fr=0, seed=412):
    t = base_panel(STEEL, 5, seed)
    t.border(4, 2, 11, 12, R(STEEL, 1), R(STEEL, 9))
    nivel = 6
    for y in range(3, 12):
        for x in range(5, 11):
            t.px(x, y, R(BIO, 6 + (x == 5)) if y >= nivel else R(GLASS, 3))
    if on:
        for (bx, ph) in ((6, 0), (8, 2), (9, 5), (7, 3)):
            yy = 11 - (fr + ph) % 6
            if yy >= nivel:
                t.px(bx, yy, R(BIO, 10))
    t.vline(10, 3, 11, R(GLASS, 6))
    # tuberías de entrada y salida
    for y in (4, 9):
        t.px(3, y, R(COPPER, 6)); t.px(12, y, R(COPPER, 6))
    led(t, 11, 13, BIO, on)
    panel_shadow(t)
    return t


def ferm_top(on, fr=0, seed=413):
    t = base_panel(STEEL, 4, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4:
                t.px(x, y, R(STEEL, 8 if d > 3.2 else 6))
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        t.px(x, y, R(BIO, 9 if on else 5))
    for x in range(2, 14, 3):
        t.px(x, 2, R(COPPER, 7)); t.px(x, 13, R(COPPER, 7))
    panel_shadow(t)
    return t


def gbio_lado(on, fr=0, seed=414):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 10, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 10):
        for x in range(4, 12):
            t.px(x, y, (24, 20, 14, 255))
    # pistones
    for i, x in enumerate((5, 8, 11)):
        up = (fr + i * 2) % 4 < 2 if on else True
        for y in range(5 if up else 6, 9):
            t.px(x - 1, y, R(STEEL, 8)); t.px(x, y, R(STEEL, 6))
    # llama
    if on:
        for (x, y, k) in ((6, 9, 8), (7, 9, 9), (8, 9, 8), (9, 9, 9), (7, 8, 7)):
            t.px(x, y, R(FIRE, k - (fr % 2)))
    for x in range(3, 13):
        t.px(x, 12, R(BIO, 6 if on else 4))
    led(t, 11, 13, BIO, on)
    panel_shadow(t)
    return t


def gbio_top(on, fr=0, seed=415):
    t = base_panel(STEEL, 4, seed)
    vents = [(4, 4), (9, 4), (4, 9), (9, 9)]
    for (x0, y0) in vents:
        for y in range(y0, y0 + 3):
            for x in range(x0, x0 + 3):
                t.px(x, y, R(GRAPH, 2 if (x + y) % 2 else 3))
        if on:
            t.px(x0 + 1, y0 + 1, R(FIRE, 6 + fr % 3))
    panel_shadow(t)
    return t


def build_bio():
    n = 6
    lados = [ferm_lado(True, f) for f in range(n)]
    tops = [ferm_top(True, f) for f in range(n)]
    maquina('fermentador', ferm_lado(False), strip(lados), ferm_top(False), strip(tops), fondo(416),
            glow_lado=anim_glow(lados, lambda x, y: (x, y) == (11, 13)), anim={'frametime': 3})
    lados = [gbio_lado(True, f) for f in range(4)]
    tops = [gbio_top(True, f) for f in range(4)]
    maquina('generador_biocombustible', gbio_lado(False), strip(lados), gbio_top(False), strip(tops), fondo(417),
            glow_lado=anim_glow(lados, lambda x, y: (6 <= x <= 9 and 8 <= y <= 9) or (x, y) == (11, 13)),
            glow_top=anim_glow(tops, lambda x, y: (x, y) in ((5, 5), (10, 5), (5, 10), (10, 10))), anim={'frametime': 2})
    # el líquido
    quieto, fluye = [], []
    for f in range(16):
        a, b = Tex(), Tex()
        for y in range(16):
            for x in range(16):
                v = (math.sin((x + f * 0.5) * 0.6) + math.sin((y - f * 0.3) * 0.8 + x * 0.25)) * 0.25 + 0.5
                v = v * 0.7 + h2(x, y, f // 4) * 0.3
                a.px(x, y, (*R(BIO, 5 + round(v * 3))[:3], 230))
                yy = (y - f) % 16
                w = (math.sin(x * 0.7 + yy * 0.4) * 0.5 + 0.5) * 0.7 + h2(x, yy, 5) * 0.3
                b.px(x, y, (*R(BIO, 5 + round(w * 3))[:3], 230))
        quieto.append(a); fluye.append(b)
    save(strip(quieto), 'biocombustible_quieto', anim={'frametime': 3})
    save(strip(fluye), 'biocombustible_fluyendo', anim={'frametime': 1})

# ------------------------------------------------------------ torre de alta tensión y celosía
def celosia_tex(seed=418):
    """Cuatro perfiles en los bordes y cruces en diagonal; el resto transparente."""
    t = Tex()
    for i in range(16):
        for (x, y) in ((0, i), (1, i), (14, i), (15, i)):
            t.px(x, y, R(ACERO, 8 if x in (0, 14) else 5))
    for y in (0, 15):
        for x in range(16):
            t.px(x, y, R(ACERO, 9 if y == 0 else 4))
    for i in range(2, 14):
        t.px(i, i, R(ACERO, 7)); t.px(15 - i, i, R(ACERO, 6))
        t.px(i + 1, i, R(ACERO, 4)); t.px(14 - i, i, R(ACERO, 4))
    for (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14), (7, 7), (8, 8)):
        t.px(x, y, R(ACERO, 11))
    return t


def celosia_tapa():
    t = Tex()
    for i in range(16):
        for (x, y) in ((i, 0), (i, 1), (i, 14), (i, 15), (0, i), (1, i), (14, i), (15, i)):
            t.px(x, y, R(ACERO, 7))
    for i in range(2, 14):
        t.px(i, i, R(ACERO, 5)); t.px(15 - i, i, R(ACERO, 5))
    return t


def aislador_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            disco = y % 4 in (0, 1)
            t.px(x, y, R(CERAM, 6 + round(cylx(x, 0, 15, amp=1.2))) if disco else R(CERAM, 3))
    return t


def build_torre():
    save(celosia_tex(), 'celosia_acero'); save(celosia_tapa(), 'celosia_acero_tapa'); save(aislador_tex(), 'torre_aislador')
    tx = {'particle': V('celosia_acero'), 'c': V('celosia_acero'), 't': V('celosia_acero_tapa')}
    # la celosía: una caja con caras recortadas, por dentro también se ve (dos cajas)
    els = [box((2, 0, 2), (14, 16, 14), {**{f: fc('#c', uv=[2, 0, 14, 16]) for f in LADOS},
                                         'up': fc('#t', 'up', uv=[2, 2, 14, 14]), 'down': fc('#t', 'down', uv=[2, 2, 14, 14])}),
           box((13.98, 0, 13.98), (2.02, 16, 2.02), {f: fc('#c', uv=[2, 0, 14, 16]) for f in LADOS})]
    # Minecraft no deja cajas al revés: la de dentro la hacemos como 4 planos mirando hacia dentro
    els = els[:1]
    for (f_, t_, cara) in (((2, 0, 2.02), (14, 16, 2.02), 'south'), ((2, 0, 13.98), (14, 16, 13.98), 'north'),
                           ((2.02, 0, 2), (2.02, 16, 14), 'east'), ((13.98, 0, 2), (13.98, 16, 14), 'west')):
        els.append(box(f_, t_, {cara: fc('#c', uv=[2, 0, 14, 16])}))
    model('celosia_acero', block_model(tx, els, render_type='minecraft:cutout'))
    blockstate('celosia_acero', {'multipart': [{'apply': {'model': 'voltaje:block/celosia_acero'}}]})
    item_model('celosia_acero', {'parent': 'voltaje:block/celosia_acero'})

    tx = {'particle': V('celosia_acero'), 'c': V('celosia_acero'), 't': V('celosia_acero_tapa'), 'a': V('torre_aislador'),
          's': V('bloque_acero'), 'm': V('marco')}
    els = [
        # placa de anclaje
        box((3, 0, 3), (13, 2, 13), {'up': fc('#s', uv=[3, 3, 13, 13]), 'down': fc('#s', 'down', uv=[3, 3, 13, 13]),
                                     **{f: fc('#m', uv=[0, 0, 10, 2]) for f in LADOS}}),
        # mástil de celosía que se estrecha
        box((4, 2, 4), (12, 10, 12), {**{f: fc('#c', uv=[2, 0, 14, 12]) for f in LADOS}}),
        box((5, 10, 5), (11, 12, 11), {**{f: fc('#c', uv=[4, 0, 12, 4]) for f in LADOS}, 'up': fc('#t', uv=[4, 4, 12, 12])}),
        # cruceta
        box((0, 10, 6.5), (16, 12, 9.5), {'north': fc('#s', uv=[0, 4, 16, 6]), 'south': fc('#s', uv=[0, 4, 16, 6]),
                                          'up': fc('#s', uv=[0, 6, 16, 9]), 'down': fc('#s', uv=[0, 6, 16, 9]),
                                          'east': fc('#s', uv=[6, 4, 9, 6]), 'west': fc('#s', uv=[6, 4, 9, 6])}),
        # aisladores en las puntas y arriba del todo (de donde sale el cable)
        box((0.5, 12, 7), (2.5, 14, 9), {f: fc('#a', uv=[0, 0, 2, 2]) for f in FACES}),
        box((13.5, 12, 7), (15.5, 14, 9), {f: fc('#a', uv=[0, 0, 2, 2]) for f in FACES}),
        box((6.5, 12, 6.5), (9.5, 15.5, 9.5), {**{f: fc('#a', uv=[0, 0, 3, 3.5]) for f in LADOS}, 'up': fc('#a', uv=[0, 0, 3, 3])}),
        box((7.5, 15.5, 7.5), (8.5, 16, 8.5), {f: fc('#s', uv=[0, 0, 1, 1]) for f in FACES}),
    ]
    model('torre_alta_tension', block_model(tx, els, render_type='minecraft:cutout'))
    blockstate('torre_alta_tension', {'variants': {'': {'model': 'voltaje:block/torre_alta_tension'}}})
    item_model('torre_alta_tension', {'parent': 'voltaje:block/torre_alta_tension'})

    # textura del cable colgante (se pinta en 4 franjas, una por cara)
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 2 + (x % 4 == 1) + (1 if (y // 2) % 4 == 0 else 0)))
    p = os.path.join(OUT, 'textures', 'entity')
    os.makedirs(p, exist_ok=True)
    t.img().save(os.path.join(p, 'cable_alta_tension.png'))

# ------------------------------------------------------------ paneles solares
def solar_av_top():
    t = Tex()
    for i in range(16):
        for (x, y) in ((i, 0), (0, i)): t.px(x, y, R(STEEL, 11))
        for (x, y) in ((i, 15), (15, i)): t.px(x, y, R(STEEL, 8))
    for y in range(1, 15):
        for x in range(1, 15):
            k = 2 + (1 if y % 2 else 0)
            s = x + y
            if 13 <= s <= 15: k += 2
            elif s in (12, 16): k += 1
            t.px(x, y, R(LILA, k))
    for g in (4, 8, 11):
        for i in range(1, 15):
            t.px(g, i, R(STEEL, 6))
    for i in range(1, 15):
        t.px(i, 7, R(BRASS, 6))
    return t


def solar_av_lado():
    t = Tex()
    for x in range(16):
        t.px(x, 10, R(STEEL, 12)); t.px(x, 11, R(LILA, 6))
        for y in range(12, 16):
            t.px(x, y, R(STEEL, 4 if y < 15 else 2))
    t.rect(6, 12, 9, 14, R(STEEL, 6)); t.px(7, 13, R(LILA, 8))
    return t


def gigante_celda(seed=419):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 3 if y % 2 else 2
            s = x + y
            if 13 <= s <= 15: k += 2
            elif s in (12, 16): k += 1
            t.px(x, y, R(BLUE, k))
    for i in range(16):
        t.px(i, 0, R(STEEL, 9)); t.px(0, i, R(STEEL, 9)); t.px(i, 8, R(STEEL, 7)); t.px(8, i, R(STEEL, 7))
    return t


def gigante_grande():
    """Panel de 48x48: marco de acero por fuera, células azules con sus líneas plateadas y un brillo en diagonal."""
    t = Tex(48, 48)
    for y in range(48):
        for x in range(48):
            k = 3 if y % 2 else 2
            s = (x + y) % 48
            if 30 <= s <= 34: k += 2
            elif s in (29, 35): k += 1
            t.px(x, y, R(BLUE, k))
            if x % 8 == 3 or y % 8 == 3:
                t.px(x, y, R(BLUE, k + 2))
            if x % 8 == 7 or y % 8 == 7:
                t.px(x, y, R(STEEL, 7))
    for y in range(48):
        for x in range(48):
            d = min(x, y, 47 - x, 47 - y)
            if d < 2:
                t.px(x, y, R(STEEL, 10 if d == 0 and (x == 0 or y == 0) else (5 if d == 0 else 8)))
            elif d == 2:
                t.px(x, y, shade(t.get(x, y), -0.3))
    for (x, y) in ((0, 0), (46, 0), (0, 46), (46, 46), (23, 0), (0, 23), (46, 23), (23, 46)):
        t.rect(x, y, x + 1, y + 1, R(STEEL, 11))
    return t


def build_paneles():
    save(solar_av_top(), 'solar_avanzado_top'); save(solar_av_lado(), 'solar_avanzado_lado')
    tex = {'particle': V('solar_avanzado_lado'), 'top': V('solar_avanzado_top'), 'side': V('solar_avanzado_lado'),
           'bottom': V('solar_bottom')}
    els = [box((0, 0, 0), (16, 4, 16), {'down': fc('#bottom', 'down'), **{f: fc('#side', f) for f in LADOS}}),
           box((1, 4, 1), (15, 5, 15), {'up': fc('#top')})]
    for f_, t_ in (((0, 4, 0), (16, 6, 1)), ((0, 4, 15), (16, 6, 16)), ((0, 4, 1), (1, 6, 15)), ((15, 4, 1), (16, 6, 15))):
        els.append(box(f_, t_, {'up': fc('#top', uv=[f_[0], f_[2], t_[0], t_[2]]),
                                **{f: fc('#side', uv=[0, 10, 16, 12]) for f in LADOS}}))
    model('panel_solar_avanzado', block_model(tex, els))
    blockstate('panel_solar_avanzado', {'variants': {'activa=false': {'model': 'voltaje:block/panel_solar_avanzado'},
                                                     'activa=true': {'model': 'voltaje:block/panel_solar_avanzado'}}})
    item_model('panel_solar_avanzado', {'parent': 'voltaje:block/panel_solar_avanzado'})

    save(gigante_celda(), 'solar_gigante_celda')
    # el panel grande es una sola imagen de 48x48 cortada en 9 trozos (sin juntas entre bloques)
    grande = gigante_grande()
    for a in range(3):
        for b in range(3):
            t = Tex(); t.a = grande.a[b * 16:(b + 1) * 16, a * 16:(a + 1) * 16].copy()
            save(t, f'solar_gigante_celda_{a}{b}')
    tex = {'particle': V('solar_gigante_celda'), 'c': V('solar_gigante_celda'), 's': V('bloque_acero'),
           'side': V('solar_side'), 'bottom': V('solar_bottom')}
    for a in range(3):
        for b in range(3):
            tex[f'c{a}{b}'] = V(f'solar_gigante_celda_{a}{b}')
    els = [box((5, 0, 5), (11, 10, 11), {**{f: fc('#s', uv=[5, 0, 11, 10]) for f in LADOS}, 'down': fc('#s', 'down')}),
           box((3, 0, 3), (13, 1, 13), {**{f: fc('#s', uv=[3, 0, 13, 1]) for f in LADOS}, 'up': fc('#s', uv=[3, 3, 13, 13])})]
    for i in range(9):
        dx, dz = (i % 3 - 1) * 16, (i // 3 - 1) * 16
        caras = {'up': fc(f'#c{i % 3}{i // 3}', uv=[0, 0, 16, 16]), 'down': fc('#bottom', uv=[0, 0, 16, 16])}
        if i // 3 == 0: caras['north'] = fc('#side', uv=[0, 10, 16, 13])
        if i // 3 == 2: caras['south'] = fc('#side', uv=[0, 10, 16, 13])
        if i % 3 == 0: caras['west'] = fc('#side', uv=[0, 10, 16, 13])
        if i % 3 == 2: caras['east'] = fc('#side', uv=[0, 10, 16, 13])
        els.append(box((dx, 10, dz), (dx + 16, 13, dz + 16), caras))
    disp = {'gui': {'rotation': [30, 225, 0], 'translation': [0, -1, 0], 'scale': [0.3, 0.3, 0.3]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.15, 0.15, 0.15]},
            'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.3, 0.3, 0.3]},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.2, 0.2, 0.2]},
            'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.2, 0.2, 0.2]}}
    model('panel_solar_gigante', block_model(tex, els, display=disp))
    blockstate('panel_solar_gigante', {'variants': {'activa=false': {'model': 'voltaje:block/panel_solar_gigante'},
                                                    'activa=true': {'model': 'voltaje:block/panel_solar_gigante'}}})
    item_model('panel_solar_gigante', {'parent': 'voltaje:block/panel_solar_gigante'})
    # las partes no se dibujan (las pinta el centro): un modelo vacío
    model('vacio', {'textures': {'particle': V('solar_gigante_celda')}, 'elements': []})
    blockstate('panel_solar_gigante_parte', {'variants': {f'parte={i}': {'model': 'voltaje:block/vacio'} for i in range(9)}})

# ------------------------------------------------------------ sensor de movimiento
def sensor_frente(on, seed=420):
    t = base_panel(STEEL, 5, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.2:
                t.px(x, y, R(RED, 8 - int(d)) if on else R(GRAPH, 2 + int(4 - d)))
            elif d < 5.2:
                t.px(x, y, R(STEEL, 9))
    # facetas de la lente (cuadrícula de Fresnel)
    for y in range(16):
        for x in range(16):
            if dist(x, y) < 4.2 and (x % 3 == 0 or y % 3 == 0):
                t.px(x, y, shade(t.get(x, y), -0.2))
    t.px(6, 6, WHITE if on else R(STEEL, 8))
    panel_shadow(t)
    return t


def sensor_lado(seed=421):
    t = base_panel(STEEL, 5, seed)
    for y in (5, 7, 9):
        t.hline(4, 11, y, R(STEEL, 2)); t.hline(4, 11, y + 1, R(STEEL, 8))
    panel_shadow(t)
    return t


def build_sensor():
    save(sensor_lado(), 'sensor_lado')
    v = {}
    for on in (False, True):
        s = '_on' if on else ''
        tex = sensor_frente(on)
        save(tex, 'sensor_frente' + s)
        caras = {'north': 'sensor_frente' + s, 'south': 'sensor_lado', 'east': 'sensor_lado', 'west': 'sensor_lado',
                 'up': 'sensor_lado', 'down': 'sensor_lado', 'particle': 'sensor_lado'}
        ov = None
        if on:
            save(only_glow(tex, lambda x, y: dist(x, y) < 4.2), 'sensor_frente_brillo')
            ov = {'north': 'sensor_frente_brillo'}
        framed_model('sensor_movimiento' + s, caras, overlays=ov)
        for f, r in rot_facing().items():
            v[f'facing={f},powered={str(on).lower()}'] = dict({'model': f'voltaje:block/sensor_movimiento{s}'}, **r)
    blockstate('sensor_movimiento', {'variants': v})
    item_model('sensor_movimiento', {'parent': 'voltaje:block/sensor_movimiento'})

# ------------------------------------------------------------ sirena
def sirena_cupula(on, fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            haz = on and ((x + fr * 4) % 16) < 5
            k = 8 if haz else (5 if on else 3)
            t.px(x, y, (*R(RED, k)[:3], 255))
    for x in range(16):
        t.px(x, 0, R(RED, 9 if on else 5))
    return t


def sirena_base(seed=422):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.85 else 0)))
    t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 15, R(STEEL, 2))
    hazard_band(t, 0, 7, 15, 8)
    return t


def build_sirena():
    save(sirena_base(), 'sirena_base')
    save(sirena_cupula(False), 'sirena_cupula')
    save(strip([sirena_cupula(True, f) for f in range(4)]), 'sirena_cupula_on', anim={'frametime': 2})
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': V('sirena_base'), 'b': V('sirena_base'), 'c': V('sirena_cupula' + s), 'm': V('marco')}
        els = [box((3, 0, 3), (13, 3, 13), {**{f: fc('#b', uv=[3, 5, 13, 10]) for f in LADOS}, 'up': fc('#b', uv=[3, 3, 13, 13]),
                                            'down': fc('#b', 'down', uv=[3, 3, 13, 13])}),
               box((4, 3, 4), (12, 10, 12), {**{f: fc('#c', uv=[4, 2, 12, 9], glow=on) for f in LADOS},
                                             'up': fc('#c', uv=[4, 4, 12, 12], glow=on)}),
               box((6, 10, 6), (10, 12, 10), {**{f: fc('#b', uv=[6, 0, 10, 2]) for f in LADOS}, 'up': fc('#b', uv=[6, 6, 10, 10])})]
        model('sirena' + s, block_model(tx, els, render_type='minecraft:cutout'))
    blockstate('sirena', {'variants': {'activa=false': {'model': 'voltaje:block/sirena'},
                                       'activa=true': {'model': 'voltaje:block/sirena_on'}}})
    item_model('sirena', {'parent': 'voltaje:block/sirena'})

# ------------------------------------------------------------ puerta automática
def puerta_mitad(arriba, seed=423):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ACERO, 6 + (1 if h2(x, y, seed) > 0.85 else 0)))
    t.vline(0, 0, 15, R(ACERO, 9)); t.vline(15, 0, 15, R(ACERO, 3))
    if arriba:
        t.hline(0, 15, 0, R(ACERO, 9))
        # ventana
        for y in range(3, 11):
            for x in range(3, 13):
                t.px(x, y, CLEAR if (x, y) not in () else CLEAR)
        t.border(2, 2, 13, 11, R(ACERO, 3), R(ACERO, 9))
        for x in range(3, 13):
            t.px(x, 13, R(HAZ, 5) if (x // 2) % 2 == 0 else R(ACERO, 2))
    else:
        t.hline(0, 15, 15, R(ACERO, 3))
        for x in range(1, 15):
            t.px(x, 2, R(HAZ, 5) if (x // 2) % 2 == 0 else R(ACERO, 2))
        # sensor y luz
        t.px(12, 6, R(CYAN, 9)); t.px(13, 6, R(CYAN, 7))
        for y in (9, 11):
            t.hline(3, 12, y, R(ACERO, 3)); t.hline(3, 12, y + 1, R(ACERO, 9))
    return t


def build_puerta():
    save(puerta_mitad(False), 'puerta_electrica_bottom'); save(puerta_mitad(True), 'puerta_electrica_top')
    tx = {'bottom': V('puerta_electrica_bottom'), 'top': V('puerta_electrica_top')}
    for mitad in ('bottom', 'top'):
        for lado in ('left', 'right'):
            for abierta in ('', '_open'):
                n = f'puerta_electrica_{mitad}_{lado}{abierta}'
                model(n, {'parent': f'minecraft:block/door_{mitad}_{lado}{abierta}', 'render_type': 'minecraft:cutout',
                          'textures': tx})
    base = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    v = {}
    for f, r in base.items():
        for half, mitad in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for op in (False, True):
                    rr = r if not op else (r + (90 if hinge == 'left' else 270)) % 360
                    m = {'model': f'voltaje:block/puerta_electrica_{mitad}_{hinge}{"_open" if op else ""}'}
                    if rr:
                        m['y'] = rr
                    v[f'facing={f},half={half},hinge={hinge},open={str(op).lower()}'] = m
    blockstate('puerta_electrica', {'variants': v})
    ic = Tex()
    for y in range(16):
        for x in range(4, 12):
            c = R(ACERO, 7 if x < 11 else 4)
            if y in (0,) or x == 4: c = R(ACERO, 9)
            if 2 <= y <= 5 and 6 <= x <= 9: c = R(GLASS, 5)
            if y == 8 and (x // 2) % 2 == 0: c = R(HAZ, 5)
            ic.px(x, y, c)
    ic.px(10, 10, R(CYAN, 9))
    save(outline(ic), 'puerta_electrica', 'item')
    item_model('puerta_electrica', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/puerta_electrica'}})

# ------------------------------------------------------------ patinete
def build_patinete():
    tx = {'particle': V('bloque_acero'), 's': V('bloque_acero'), 'g': V('dron_helice'), 'a': V('torre_aislador'),
          'c': V('celosia_acero_tapa')}
    # mira hacia +z (sur): el manillar va delante
    els = [
        box((5.5, 2.5, 1), (10.5, 3.5, 15), {'up': fc('#g', uv=[0, 0, 5, 14]), 'down': fc('#s', uv=[0, 0, 5, 14]),
                                             **{f: fc('#s', uv=[0, 0, 14, 1]) for f in LADOS}}),
        box((7, 3.5, 12.5), (9, 15, 14.5), {f: fc('#s', uv=[7, 0, 9, 11.5]) for f in FACES}),
        box((3, 14, 12.5), (13, 15, 14.5), {f: fc('#s', uv=[3, 0, 13, 1]) for f in FACES}),
        box((2.5, 13.8, 12.3), (4.5, 15.2, 14.7), {f: fc('#g', uv=[0, 0, 2, 1.4]) for f in FACES}),
        box((11.5, 13.8, 12.3), (13.5, 15.2, 14.7), {f: fc('#g', uv=[0, 0, 2, 1.4]) for f in FACES}),
        # batería debajo de la tabla y luz delantera
        box((6, 1.5, 4), (10, 2.5, 11), {f: fc('#a', uv=[0, 0, 4, 1]) for f in FACES}),
        box((7.5, 11, 14.5), (8.5, 12, 15), {'south': fc('#a', uv=[0, 0, 1, 1], glow=True)}),
    ]
    model('patinete', block_model(tx, els, render_type='minecraft:cutout'))
    rueda = [box((7, 0, 6), (9, 4, 10), {**{f: fc('#g', uv=[0, 0, 4, 4]) for f in ('east', 'west')},
                                         **{f: fc('#g', uv=[0, 0, 2, 4]) for f in ('north', 'south', 'up', 'down')}}),
             box((6.9, 1.3, 7.3), (9.1, 2.7, 8.7), {f: fc('#s', uv=[0, 0, 2, 1.4]) for f in ('east', 'west')})]
    model('patinete_rueda', block_model(tx, rueda, render_type='minecraft:cutout'))

# ------------------------------------------------------------ robot (textura de 64x64, como la de un zombi)
def build_robot():
    t = Tex(64, 64)
    o = Tex(64, 64)

    def caja(u, v, w, h, d, fn):
        """Pinta las 6 caras de una caja del modelo en la plantilla de Minecraft."""
        caras = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
                 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h)}
        for nombre, (x0, y0, ww, hh) in caras.items():
            for y in range(hh):
                for x in range(ww):
                    t.px(x0 + x, y0 + y, fn(nombre, x, y, ww, hh))

    def metal(base):
        def f(cara, x, y, w, h):
            k = base + (1 if h2(x, y, base * 7) > 0.85 else 0)
            if x == 0 or y == 0: k += 2
            if x == w - 1 or y == h - 1: k -= 2
            return R(ACERO, max(0, min(11, k)))
        return f

    def cabeza(cara, x, y, w, h):
        c = metal(7)(cara, x, y, w, h)
        if cara == 'front':
            if y in (3, 4) and 1 <= x <= 6:
                c = R(CYAN, 2)
            if y == 6 and 2 <= x <= 5:
                c = R(ACERO, 3)
        if cara in ('left', 'right') and 3 <= y <= 4 and 3 <= x <= 4:
            c = R(BRASS, 7)
        if cara == 'top' and 3 <= x <= 4:
            c = R(ACERO, 9)
        return c

    def cuerpo(cara, x, y, w, h):
        c = metal(6)(cara, x, y, w, h)
        if cara == 'front':
            if 2 <= x <= 5 and 3 <= y <= 6:
                c = R(GRAPH, 2)
            if (x, y) in ((3, 4), (4, 5)):
                c = R(CYAN, 6)
            if y == 9:
                c = R(HAZ, 5) if x % 2 == 0 else R(ACERO, 3)
        return c

    def brazo(cara, x, y, w, h):
        c = metal(5)(cara, x, y, w, h)
        if y in (4, 8):
            c = R(ACERO, 2)
        if y >= 10:
            c = R(GRAPH, 3)
        return c

    def pierna(cara, x, y, w, h):
        c = metal(5)(cara, x, y, w, h)
        if y == 5:
            c = R(ACERO, 2)
        if y >= 10:
            c = R(ACERO, 3 if cara != 'front' else 4)
        return c

    caja(0, 0, 8, 8, 8, cabeza)
    caja(16, 16, 8, 12, 4, cuerpo)
    caja(40, 16, 4, 12, 4, brazo)
    caja(0, 16, 4, 12, 4, pierna)
    # los ojos que brillan (cara de delante de la cabeza: u 8..15, v 8..15)
    for x in range(1, 7):
        if x in (1, 2, 5, 6):
            t.px(8 + x, 8 + 3, R(CYAN, 9)); t.px(8 + x, 8 + 4, R(CYAN, 7))
            o.px(8 + x, 8 + 3, R(CYAN, 10)); o.px(8 + x, 8 + 4, R(CYAN, 8))
    o.px(20 + 3, 20 + 4, R(CYAN, 9)); o.px(20 + 4, 20 + 5, R(CYAN, 9))
    p = os.path.join(OUT, 'textures', 'entity')
    os.makedirs(p, exist_ok=True)
    t.img().save(os.path.join(p, 'robot.png'))
    o.img().save(os.path.join(p, 'robot_ojos.png'))

# ------------------------------------------------------------ objetos
PAL3 = dict(PAL)
PAL3.update({'i': R(ACERO, 9), 'I': R(ACERO, 11), 'j': R(ACERO, 6), 'J': R(ACERO, 4), 'k': R(ACERO, 2),
             'y': R(HAZ, 5), 'n': R(CERAM, 6), 'N': R(CERAM, 4), 'q': R(GRAPH, 3), 'Q': R(GRAPH, 5),
             'v': R(GREEN, 6), 'V': R(GREEN, 8), 'm': R(PURPLE, 6)})

BOBINA = ["................",
          "....jjjjjjjj....",
          "...jIIIIIIIIj...",
          "...jqQqQqQqQj...",
          "...jQqQqQqQqj...",
          "...jqQqQqQqQj...",
          "...jQqQqQqQqj...",
          "...jqQqQqQqQj...",
          "...jQqQqQqQqj...",
          "...jqQqQqQqQj...",
          "...jIIIIIIIIj...",
          "....jjjjjjjj....",
          "........q.......",
          ".........q......",
          "..........qq....",
          "................"]

PATINETE = ["................",
            "..........SSSS..",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "...........S....",
            "..iiiiiiiiiS....",
            "..jjjjjjjjjj....",
            ".qQq......qQq...",
            ".QcQ......QcQ...",
            ".qQq......qQq..."]

ROBOT = ["................",
         ".....jjjjjj.....",
         ".....jiiiij.....",
         ".....jCCCCj.....",
         ".....jiiiij.....",
         "......jjjj......",
         "...jjjjjjjjjj...",
         "..jjiiiiiiiijj..",
         "..ji.jqqqqj.ij..",
         "..ji.jqcqqj.ij..",
         "..jj.jiiiij.jj..",
         "..qq.jyiyij.qq..",
         ".....jj..jj.....",
         ".....ji..ij.....",
         ".....ji..ij.....",
         ".....kk..kk....."]

JAULA = ["................",
         "......jjjj......",
         ".....j....j.....",
         "...IIIIIIIIII...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...I.j.j.j.jI...",
         "...IIIIIIIIIII..",
         "...jjjjjjjjjj...",
         "................",
         "................",
         "................"]


def build_items():
    for nombre, filas in (('bobina_alta_tension', BOBINA), ('patinete_electrico', PATINETE), ('robot_ayudante', ROBOT),
                          ('jaula_captura', JAULA)):
        save(icono(filas, PAL3), nombre, 'item')
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{nombre}'}})


def build():
    build_turbina(); build_clima(); build_encantadora(); build_clonadora(); build_bio(); build_torre()
    build_paneles(); build_sensor(); build_sirena(); build_puerta(); build_patinete(); build_robot(); build_items()


if __name__ == '__main__':
    build()

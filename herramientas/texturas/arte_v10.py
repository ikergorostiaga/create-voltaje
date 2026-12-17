"""Texturas y modelos de la v0.10.0: cargador de chunks, enriquecedora, cargador inalámbrico, autocrafteo,
almacén, matadero, electrolizador, generador de hidrógeno, teletransportador, mineral y batería de litio,
fluido de hidrógeno, armadura eléctrica y objetos nuevos. Mismo estilo de siempre (marco de acero con vigas).
    python3 arte_v10.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille, port, SEG
from arte_granja import maquina, fondo, led, blockstate, sierra, LADOS
from arte_items import from_ascii, outline
from arte_nuevo import caja_uv
import json, os

TEAL = ramp('#051c1a', '#09302c', '#0e4741', '#135f57', '#1a7a6f', '#239589', '#33afa0', '#4fc7b4', '#78dbc8', '#a6ebdb', '#d4f8ee')
LITIO = ramp('#3a2638', '#5e4159', '#86607f', '#ad86a5', '#cfaec8', '#e8d0e2', '#f8ecf5', '#ffffff')
STONE = ramp('#3e3e3e', '#4f4f4f', '#5f5f5f', '#6e6e6e', '#7c7c7c', '#8a8a8a', '#989898', '#a7a7a7')
DEEP = ramp('#18181c', '#212126', '#2a2a31', '#34343c', '#3e3e47', '#4a4a54', '#575761', '#65656f')
WATER = BLUE
WOOD = ramp('#24150a', '#3a2412', '#55361b', '#704923', '#8c5d2d', '#a8743a', '#c28e4e', '#d8a866')


def dist(x, y, cx=8, cy=8):
    return math.hypot(x + 0.5 - cx, y + 0.5 - cy)

# ------------------------------------------------------------ cargador de chunks
CELDAS = [(a, b) for a in (4, 7, 10) for b in (4, 7, 10)]


def chunks_lado(on, fr=0, seed=100):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 12, R(STEEL, 1), R(STEEL, 8))
    for x in range(4, 12):
        for y in range(4, 12):
            t.px(x, y, R(STEEL, 3))
    for (cx, cy) in CELDAS:
        d = max(abs(cx - 7), abs(cy - 7)) // 3
        if on:
            k = 0.5 + 0.5 * math.sin(fr * math.pi / 4 - d * 1.6)
            base = 10 if d == 0 else 5 + round(k * 4)
        else:
            base = 3 if d == 0 else 2
        for (x, y) in ((cx, cy), (cx + 1, cy), (cx, cy + 1), (cx + 1, cy + 1)):
            t.px(x, y, R(PURPLE, base + (1 if (x, y) == (cx, cy) else 0) - (1 if (x, y) == (cx + 1, cy + 1) else 0)))
    panel_shadow(t)
    return t


def chunks_top(on, fr=0, seed=101):
    t = base_panel(STEEL, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            ring = None
            for i, r in enumerate((1.6, 3.6, 5.6)):
                if abs(d - r) < 0.55:
                    ring = i
            if d < 1.0:
                t.px(x, y, R(PURPLE, 10 if on else 3))
            elif ring is not None:
                if on:
                    k = (fr - ring * 2) % 8
                    t.px(x, y, R(PURPLE, (10 if k < 2 else 6) + (1 if lt > 0.2 else 0)))
                else:
                    t.px(x, y, R(PURPLE, 2 + (1 if lt > 0.2 else 0)))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 2 + round(lt)))
    panel_shadow(t)
    return t


def build_cargador_chunks():
    n = 8
    lados = [chunks_lado(True, f) for f in range(n)]; tops = [chunks_top(True, f) for f in range(n)]
    lmask = lambda x, y: any(cx <= x <= cx + 1 and cy <= y <= cy + 1 for (cx, cy) in CELDAS)
    tmask = lambda x, y: dist(x, y) < 1.0 or any(abs(dist(x, y) - r) < 0.55 for r in (1.6, 3.6, 5.6))
    maquina('cargador_chunks', chunks_lado(False), strip(lados), chunks_top(False), strip(tops), fondo(102),
            glow_lado=anim_glow(lados, lmask), glow_top=anim_glow(tops, tmask), anim={'frametime': 3})

# ------------------------------------------------------------ enriquecedora
def enr_lado(on, fr=0, seed=103):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 11, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 11):
        for x in range(4, 12):
            t.px(x, y, R(GLASS, 2 if y < 6 else 1))
    surf = 6
    for y in range(surf, 11):
        for x in range(4, 12):
            wave = 1 if (y == surf and (x + fr) % 4 < 2) else 0
            t.px(x, y, R(WATER, (6 if y == surf else 4 - (y - surf) // 2) + wave) if on else R(WATER, 2))
    # trozos de mineral dando vueltas
    if on:
        for i in range(3):
            a = fr * math.pi / 4 + i * 2 * math.pi / 3
            px_, py_ = int(round(7.5 + math.cos(a) * 2.5)), int(round(8.3 + math.sin(a) * 1.4))
            t.px(px_, py_, R(STEEL, 7)); t.px(px_ + 1, py_, R(AMBER, 7 if i == 0 else 4) if i != 2 else R(GREEN, 6))
        for (bx, ph) in ((5, 0), (10, 3), (8, 5)):
            by = 10 - ((fr + ph) % 5)
            if by >= surf:
                t.px(bx, by, R(WATER, 9))
    else:
        t.px(6, 9, R(STEEL, 5)); t.px(7, 9, R(AMBER, 3)); t.px(9, 10, R(STEEL, 4))
    t.px(10, 4, lerpc(t.get(10, 4), WHITE, 0.4)); t.px(11, 5, lerpc(t.get(11, 5), WHITE, 0.25))
    # placa con piloto
    t.hline(4, 9, 12, R(BRASS, 5)); t.px(4, 12, R(BRASS, 7))
    led(t, 11, 12, BLUE, on)
    panel_shadow(t)
    return t


def enr_top(seed=104):
    t = base_panel(STEEL, 5, seed)
    round_grille(t, rr=5.0, rim=BLUE, seed=seed)
    return t


def build_enriquecedora():
    n = 8
    lados = [enr_lado(True, f) for f in range(n)]
    mask = lambda x, y: (4 <= x <= 11 and 6 <= y <= 10) or (11 <= x <= 12 and y == 12)
    top = enr_top()
    maquina('enriquecedora', enr_lado(False), strip(lados), top, strip([top] * n), fondo(105),
            glow_lado=anim_glow(lados, mask), anim={'frametime': 3})

# ------------------------------------------------------------ cargador inalámbrico
ARCOS = (2.5, 4.5, 6.5)


def arco(x, y):
    dx, dy = x + 0.5 - 8, y + 0.5 - 12
    if dy > -0.2:
        return None
    ang = abs(math.degrees(math.atan2(dx, -dy)))
    if ang > 50:
        return None
    d = math.hypot(dx, dy)
    for i, r in enumerate(ARCOS):
        if abs(d - r) < 0.6:
            return i
    return None


def ina_lado(on, fr=0, seed=106):
    t = base_panel(STEEL, 5, seed)
    for y in range(3, 13):
        for x in range(3, 13):
            i = arco(x, y)
            if i is not None:
                lit = on and i <= fr
                t.px(x, y, R(CYAN, (9 - i if lit else 3)) if on else R(CYAN, 2))
    for (x, y) in ((7, 11), (8, 11), (7, 12), (8, 12)):
        t.px(x, y, R(CYAN, 10 if on else 3))
    t.hline(5, 10, 13, R(STEEL, 3))
    panel_shadow(t)
    return t


def ina_top(on, fr=0, seed=107):
    t = base_panel(STEEL, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 1.2:
                t.px(x, y, R(CYAN, 10 if on else 3))
            elif d < 4.6:
                t.px(x, y, R(COPPER, (6 if int(d * 1.6) % 2 == 0 else 4) + round(lt * 2)))
            elif d < 5.6:
                k = 0.5 + 0.5 * math.sin(fr * math.pi / 4 + math.atan2(y - 8, x - 8))
                t.px(x, y, R(CYAN, 6 + round(k * 4)) if on else R(CYAN, 2))
            elif d < 6.3:
                t.px(x, y, R(STEEL, 7 + round(lt * 2)))
    panel_shadow(t)
    return t


def build_cargador_inalambrico():
    n = 8
    lados = [ina_lado(True, f // 2) for f in range(n)]; tops = [ina_top(True, f) for f in range(n)]
    lmask = lambda x, y: arco(x, y) is not None or (7 <= x <= 8 and 11 <= y <= 12)
    tmask = lambda x, y: dist(x, y) < 1.2 or 4.6 <= dist(x, y) < 5.6
    maquina('cargador_inalambrico', ina_lado(False), strip(lados), ina_top(False), strip(tops), fondo(108),
            glow_lado=anim_glow(lados, lmask), glow_top=anim_glow(tops, tmask), anim={'frametime': 4})

# ------------------------------------------------------------ autocrafteo
REJ = [(a, b) for b in (4, 7, 10) for a in (4, 7, 10)]
COLORES = [AMBER, GREEN, BLUE, RED, AMBER, CYAN, GREEN, PURPLE, AMBER]


def auto_top(on, seed=109):
    t = base_panel(STEEL, 5, seed)
    bevel(t, 3, 3, 12, 12, BRASS, 4, up=2, down=-2, fill=True)
    for i, (cx, cy) in enumerate(REJ):
        for (x, y) in ((cx, cy), (cx + 1, cy), (cx, cy + 1), (cx + 1, cy + 1)):
            t.px(x, y, R(WOOD, 4 + (1 if (x, y) == (cx, cy) else 0) - (1 if (x, y) == (cx + 1, cy + 1) else 0)))
        if i in (0, 1, 4, 7):
            t.px(cx + 1, cy, R(COLORES[i], 8 if on else 4))
    panel_shadow(t)
    return t


def auto_lado(on, fr=0, seed=110):
    t = base_panel(STEEL, 5, seed)
    vents(t, 3, 3, 12, 4, STEEL, 6)
    # pantalla: receta -> resultado
    t.border(3, 6, 12, 11, R(STEEL, 1), R(STEEL, 8))
    t.rect(4, 7, 11, 10, R(STEEL, 1))
    patron = {(4, 7), (5, 7), (6, 7), (5, 8), (5, 9)}
    for x in range(4, 7):
        for y in range(7, 10):
            t.px(x, y, R(AMBER, (8 if on else 3) if (x, y) in patron else (1 if on else 0)))
    for (x, y, k) in ((7, 8, 5), (8, 8, 6), (9, 8, 7), (8, 7, 5), (8, 9, 5)):
        t.px(x, y, R(AMBER, k if on else 2))
    for (x, y) in ((10, 7), (11, 7), (10, 8), (11, 8), (10, 9), (11, 9)):
        t.px(x, y, R(AMBER, (9 if (x, y) == (10, 7) else 7) if on else 3))
    # barra de progreso
    for x in range(4, 12):
        lit = on and (x - 4) <= fr
        t.px(x, 10, R(AMBER, 8) if lit else R(STEEL, 2))
    # engranaje
    t.hline(3, 12, 13, R(STEEL, 3))
    for (x, y) in ((4, 12), (5, 12), (6, 12)):
        t.px(x, y, R(BRASS, 6))
    led(t, 10, 12, AMBER, on)
    panel_shadow(t)
    return t


def build_autocrafteo():
    n = 8
    lados = [auto_lado(True, f) for f in range(n)]
    lmask = lambda x, y: (4 <= x <= 11 and 7 <= y <= 10 and not (x == 7 and y != 8) and not (x == 9 and y != 8)) or (10 <= x <= 11 and y == 12)
    top_on = auto_top(True)
    tmask = lambda x, y: any((x, y) == (cx + 1, cy) for i, (cx, cy) in enumerate(REJ) if i in (0, 1, 4, 7))
    maquina('autocrafteo', auto_lado(False), strip(lados), auto_top(False), strip([top_on] * n), fondo(111),
            glow_lado=anim_glow(lados, lmask), glow_top=strip([only_glow(top_on, tmask)] * n), anim={'frametime': 3})

# ------------------------------------------------------------ almacén
def alm_lado(on, seed=112):
    t = base_panel(STEEL, 4, seed)
    for (y0, y1) in ((3, 7), (8, 12)):
        bevel(t, 3, y0, 12, y1, STEEL, 6, up=2, down=-3, brush=True, seed=seed + y0)
        yc = (y0 + y1) // 2
        # asa
        t.hline(6, 9, yc, R(BRASS, 7)); t.px(6, yc, R(BRASS, 8)); t.hline(6, 9, yc + 1, R(BRASS, 3))
        # etiqueta
        t.hline(4, 5, y0 + 1, R(CREAM, 5)); t.px(4, y0 + 2, R(CREAM, 4))
    t.px(11, 4, R(GREEN, 9) if on else R(GREEN, 2)); t.px(11, 9, R(GREEN, 8) if on else R(GREEN, 2))
    panel_shadow(t)
    return t


def alm_top(seed=113):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            ang = math.degrees(math.atan2(y + 0.5 - 8, x + 0.5 - 8)) % 90
            if d < 5.8 and d > 4.6:
                t.px(x, y, R(BRASS, 6 + round(lt * 3)))
            elif d <= 4.6 and d > 1.4 and (ang < 14 or ang > 76):
                t.px(x, y, R(BRASS, 5 + round(lt * 2)))
            elif d <= 1.4:
                t.px(x, y, R(BRASS, 8 + round(lt * 2)))
            elif d <= 4.6:
                t.px(x, y, R(STEEL, 3 + round(lt)))
    panel_shadow(t)
    return t


def build_almacen():
    on = alm_lado(True)
    maquina('almacen', alm_lado(False), on, alm_top(), alm_top(), fondo(114),
            glow_lado=only_glow(on, lambda x, y: x == 11 and y in (4, 9)))

# ------------------------------------------------------------ matadero
def mat_top(on, fr=0, seed=115):
    t = base_panel(STEEL, 2, seed)
    rot = fr * 15
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            ang = (math.degrees(math.atan2(y + 0.5 - 8, x + 0.5 - 8)) + rot) % 360
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 1.3:
                t.px(x, y, R(STEEL, 10 if (x, y) == (7, 7) else 5))
            elif d < 4.6:
                if 2.0 < d < 3.9 and ang % 120 < 28:
                    t.px(x, y, R(RED, 8 if on else 2))
                else:
                    t.px(x, y, R(STEEL, 6 + round(lt * 2)))
            elif d < 6.0:
                if ang % 30 < 15 or d < 5.0:
                    t.px(x, y, R(STEEL, (11 if d >= 5.0 else 8) + round(lt)))
                else:
                    t.px(x, y, R(STEEL, 1))
    panel_shadow(t)
    return t


def mat_lado(on, fr=0, seed=116):
    t = base_panel(STEEL, 5, seed)
    t.border(3, 3, 12, 9, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 9):
        for x in range(4, 12):
            if on:
                k = 0.5 + 0.5 * math.sin(fr * math.pi / 4 + y * 0.4)
                base = 3 + round(k * 3) + (2 if y in (6, 7) else 0)
            else:
                base = 1
            t.px(x, y, R(RED, base))
    for x in (5, 7, 9, 11):
        for y in range(4, 9):
            t.px(x, y, R(STEEL, 5 if y == 4 else 3))
    hazard_band(t, 3, 11, 12, 12)
    t.hline(3, 12, 10, R(STEEL, 2))
    panel_shadow(t)
    return t


def build_matadero():
    n = 8
    lados = [mat_lado(True, f) for f in range(n)]; tops = [mat_top(True, f) for f in range(n)]
    lmask = lambda x, y: 4 <= x <= 11 and 4 <= y <= 8 and x not in (5, 7, 9, 11)
    rojo = lambda c: c[0] > c[1] + 40 and c[0] > 90
    gtop = strip([only_glow(f, lambda x, y, f=f: rojo(f.get(x, y))) for f in tops])
    maquina('matadero', mat_lado(False), strip(lados), mat_top(False), strip(tops), fondo(117),
            glow_lado=anim_glow(lados, lmask), glow_top=gtop, anim={'frametime': 1})

# ------------------------------------------------------------ electrolizador
def tubo_vidrio(t, x0, x1, y0, y1, liq, on, fr, seed):
    t.border(x0 - 1, y0 - 1, x1 + 1, y1 + 1, R(STEEL, 1), R(STEEL, 8))
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            t.px(x, y, R(liq, (5 if x == x0 else 4) - (1 if x == x1 else 0)) if on else R(liq, 2))
    if on:
        for (bx, ph) in ((x0, 0), (x0 + 1, 3), (x1, 6)):
            by = y1 - ((fr + ph) % (y1 - y0 + 1))
            t.px(bx, by, R(liq, 9))
    t.px(x0, y0, lerpc(t.get(x0, y0), WHITE, 0.4)); t.px(x0, y0 + 1, lerpc(t.get(x0, y0 + 1), WHITE, 0.2))


def elec_lado(on, fr=0, seed=118):
    t = base_panel(STEEL, 5, seed)
    tubo_vidrio(t, 4, 6, 4, 11, WATER, on, fr, seed)
    tubo_vidrio(t, 10, 12, 4, 11, CYAN, on, fr + 2, seed)
    # electrodos
    t.vline(8, 4, 12, R(COPPER, 6)); t.vline(9, 4, 12, R(COPPER, 3))
    t.px(8, 3, R(RED, 7)); t.px(9, 3, R(STEEL, 9))
    if on and fr % 2 == 0:
        t.px(8, 6 + fr % 5, R(CYAN, 10))
    panel_shadow(t)
    return t


def elec_top(seed=119):
    t = base_panel(STEEL, 5, seed)
    port(t, 5, 8, BLUE, rr=2.4)
    port(t, 11, 8, CYAN, rr=2.4)
    t.hline(3, 7, 12, R(BLUE, 6)); t.hline(9, 13, 12, R(CYAN, 7))
    panel_shadow(t)
    return t


def build_electrolizador():
    n = 8
    lados = [elec_lado(True, f) for f in range(n)]
    mask = lambda x, y: (4 <= y <= 11 and (4 <= x <= 6 or 10 <= x <= 12)) or (x == 8 and 4 <= y <= 12)
    top = elec_top()
    maquina('electrolizador', elec_lado(False), strip(lados), top, strip([top] * n), fondo(120),
            glow_lado=anim_glow(lados, mask), anim={'frametime': 3})

# ------------------------------------------------------------ generador de hidrógeno
def genh_lado(on, fr=0, seed=121):
    t = base_panel(STEEL, 5, seed)
    bevel(t, 3, 3, 12, 11, STEEL, 4, up=-2, down=2, fill=False)
    t.border(4, 4, 11, 10, R(STEEL, 2), R(STEEL, 7))
    for y in range(5, 10):
        for x in range(5, 11):
            if on:
                hgt = (9 - y) / 4
                n = h2(x, y, fr * 7 + seed)
                cx = abs(x + 0.5 - 8) / 3
                k = round(10 - hgt * 5 - cx * 3 + n * 2)
                if y == 5 and n < 0.55: k = 2
                t.px(x, y, R(CYAN, k) if k > 4 else R(BLUE, k + 3))
            else:
                t.px(x, y, R(STEEL, 1))
    t.hline(5, 10, 10, R(STEEL, 5))
    for x in (6, 8, 10):
        t.px(x, 10, R(CYAN, 8) if on else R(STEEL, 3))
    # tubería de entrada y piloto
    t.hline(3, 12, 13, R(STEEL, 3)); t.hline(3, 7, 12, R(CYAN, 5)); led(t, 10, 12, CYAN, on)
    panel_shadow(t)
    return t


def genh_top(seed=122):
    t = base_panel(STEEL, 5, seed)
    vents(t, 3, 3, 12, 6, STEEL, 6)
    port(t, 8, 10, CYAN, rr=2.8)
    panel_shadow(t)
    return t


def build_generador_hidrogeno():
    n = 6
    lados = [genh_lado(True, f) for f in range(n)]
    mask = lambda x, y: (5 <= x <= 10 and 5 <= y <= 10) or (10 <= x <= 11 and y == 12)
    top = genh_top()
    maquina('generador_hidrogeno', genh_lado(False), strip(lados), top, strip([top] * n), fondo(123),
            glow_lado=anim_glow(lados, mask), anim={'frametime': 2})

# ------------------------------------------------------------ teletransportador
def tele_top(on, fr=0, seed=124):
    t = base_panel(STEEL, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = dist(x, y)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 5.0:
                if on:
                    a = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
                    s = math.sin(a * 3 + d * 1.1 - fr * math.pi / 4)
                    k = 0.5 + 0.5 * s
                    t.px(x, y, R(PURPLE, 4 + round(k * 4) + (2 if d < 1.5 else 0)))
                else:
                    t.px(x, y, R(PURPLE, 1 + (1 if d < 2 else 0)))
            elif d < 6.2:
                t.px(x, y, R(STEEL, 8 + round(lt * 3)))
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(PURPLE, 7 if on else 2))
    panel_shadow(t)
    return t


def tele_lado(on, fr=0, seed=125):
    t = base_panel(STEEL, 5, seed)
    for x in (4, 11):
        t.vline(x - 1, 3, 12, R(STEEL, 2)); t.vline(x + 1, 3, 12, R(STEEL, 8))
        for y in range(3, 13):
            if on:
                k = (y + fr) % 8
                t.px(x, y, R(PURPLE, 10 if k in (0, 1) else 6))
            else:
                t.px(x, y, R(PURPLE, 2))
    # símbolo de flechas hacia arriba
    for i, y in enumerate((5, 9)):
        t.px(7, y, R(STEEL, 10)); t.px(8, y, R(STEEL, 10))
        t.px(6, y + 1, R(STEEL, 9)); t.px(9, y + 1, R(STEEL, 9))
        t.px(5, y + 2, R(STEEL, 8)); t.px(10, y + 2, R(STEEL, 8))
    panel_shadow(t)
    return t


def build_teletransportador():
    n = 8
    lados = [tele_lado(True, f) for f in range(n)]; tops = [tele_top(True, f) for f in range(n)]
    lmask = lambda x, y: x in (4, 11) and 3 <= y <= 12
    tmask = lambda x, y: dist(x, y) < 5.0 or (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13))
    maquina('teletransportador', tele_lado(False), strip(lados), tele_top(False), strip(tops), fondo(126),
            glow_lado=anim_glow(lados, lmask), glow_top=anim_glow(tops, tmask), anim={'frametime': 2})

# ------------------------------------------------------------ mineral de litio
def roca(ramp_, seed, capas=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 2, y // 2, seed) * 0.55 + h2(x, y, seed + 1) * 0.45
            if capas:
                n = n * 0.7 + (0.5 + 0.5 * math.sin(y * 1.3 + h2(x // 4, 0, seed) * 2)) * 0.3
            t.px(x, y, R(ramp_, 1 + round(n * 5)))
    # grietas
    for (x, y) in ((3, 2), (4, 3), (12, 9), (13, 10), (13, 11), (7, 13), (8, 14)):
        t.px(x, y, R(ramp_, 0))
    return t


MOTAS = [(3, 4, 3), (9, 2, 2), (11, 7, 3), (4, 10, 2), (8, 11, 3), (13, 13, 2), (6, 6, 2)]


def mineral(ramp_, seed, capas=False):
    t = roca(ramp_, seed, capas)
    for (x, y, s) in MOTAS:
        pts = [(x, y), (x + 1, y), (x, y + 1)] + ([(x + 1, y + 1), (x - 1, y + 1)] if s >= 3 else [])
        for (px_, py_) in pts:
            t.px(px_ + 1, py_ + 1, R(ramp_, 0))
        for i, (px_, py_) in enumerate(pts):
            t.px(px_, py_, R(LITIO, 6 if i == 0 else (4 if i % 2 else 5)))
        t.px(x, y, R(LITIO, 7))
    return t


def build_minerales():
    for nombre, rmp, seed, capas in (('mineral_litio', STONE, 130, False), ('mineral_litio_profundo', DEEP, 131, True)):
        save(mineral(rmp, seed, capas), nombre)
        model(nombre, {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(nombre)}})
        blockstate(nombre, {'variants': {'': {'model': f'voltaje:block/{nombre}'}}})
        item_model(nombre, {'parent': f'voltaje:block/{nombre}'})

# ------------------------------------------------------------ batería de litio
def bat_lado(level, seed=132):
    t = base_panel(STEEL, 4, seed)
    for y, k in ((2, 1), (13, -1)):
        for x in range(2, 14):
            t.px(x, y, R(TEAL, 6 + k + round(cylx(x, 2, 13))))
    for x in list(range(2, 5)) + list(range(11, 14)):
        for y in range(3, 13):
            base = 7 if x in (3, 12) else (5 if x in (2, 11) else 4)
            t.px(x, y, R(TEAL, base - 1 + (1 if h2(x, y, seed) > 0.9 else 0)) if (y % 3 == 0) else
                 R(STEEL, base + (1 if h2(x, y, seed) > 0.9 else 0)))
    t.border(5, 3, 10, 12, R(STEEL, 1), R(STEEL, 8))
    col = {1: RED, 2: AMBER, 3: CYAN, 4: CYAN}.get(level, CYAN)
    for i, (ya, yb) in enumerate(SEG):
        lit = i < level
        for x in range(6, 10):
            if lit:
                t.px(x, ya, R(col, 8 if x > 6 else 9)); t.px(x, yb, R(col, 6 if x > 6 else 7))
            else:
                t.px(x, ya, R(GLASS, 3)); t.px(x, yb, R(GLASS, 2))
    t.px(9, 4, lerpc(t.get(9, 4), WHITE, 0.45)); t.px(9, 5, lerpc(t.get(9, 5), WHITE, 0.2))
    t.px(7, 2, R(RED, 6)); t.px(8, 2, R(RED, 5)); t.px(7, 13, R(STEEL, 1)); t.px(8, 13, R(STEEL, 1))
    return t


def bat_salida(seed=133):
    t = base_panel(STEEL, 4, seed)
    port(t, 8, 8, TEAL, rr=4.4)
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.px(x, y, R(TEAL, 8)); t.px(x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1, R(STEEL, 3))
    t.hline(7, 8, 2, R(CYAN, 8))
    panel_shadow(t)
    return t


def build_bateria_litio():
    save(bat_salida(), 'bateria_litio_salida')
    for lv in range(5):
        s = bat_lado(lv); save(s, f'bateria_litio_{lv}')
        ov = None
        if lv > 0:
            segs = set()
            for i in range(lv):
                ya, yb = SEG[i]; segs |= {ya, yb}
            g = only_glow(s, lambda x, y: 6 <= x <= 9 and y in segs); save(g, f'bateria_litio_{lv}_brillo')
            ov = {f: f'bateria_litio_{lv}_brillo' for f in ('south', 'east', 'west', 'up', 'down')}
        framed_model(f'bateria_litio_{lv}', {'north': 'bateria_litio_salida', 'south': f'bateria_litio_{lv}',
                                             'east': f'bateria_litio_{lv}', 'west': f'bateria_litio_{lv}',
                                             'up': f'bateria_litio_{lv}', 'down': f'bateria_litio_{lv}'}, overlays=ov)
    bs = json.load(open(f'{OUT}/blockstates/bateria.json'))
    nuevo = {'variants': {}}
    for k, v in bs['variants'].items():
        v = dict(v); v['model'] = v['model'].replace('block/bateria_', 'block/bateria_litio_')
        nuevo['variants'][k] = v
    blockstate('bateria_litio', nuevo)
    item_model('bateria_litio', {'parent': 'voltaje:block/bateria_litio_0'})

# ------------------------------------------------------------ fluido de hidrógeno
def build_hidrogeno():
    n = 16
    quieto, fluye = [], []
    for f in range(n):
        a, b = Tex(), Tex()
        for y in range(16):
            for x in range(16):
                v = (math.sin((x + f * 0.5) * 0.7) + math.sin((y - f * 0.4) * 0.9 + x * 0.3)) * 0.25 + 0.5
                v = v * 0.7 + h2(x, y, f // 4) * 0.3
                a.px(x, y, (*R(CYAN, 8 + round(v * 3))[:3], 150 + round(v * 50)))
                yy = (y - f) % 16
                w = (math.sin(x * 0.8 + yy * 0.4) * 0.5 + 0.5) * 0.7 + h2(x, yy, 3) * 0.3
                b.px(x, y, (*R(CYAN, 8 + round(w * 3))[:3], 150 + round(w * 50)))
        quieto.append(a); fluye.append(b)
    save(strip(quieto), 'hidrogeno_quieto', anim={'frametime': 3})
    save(strip(fluye), 'hidrogeno_fluyendo', anim={'frametime': 1})

# ------------------------------------------------------------ armadura eléctrica
def armadura():
    l1, l2 = Tex(64, 32), Tex(64, 32)

    def placa(k=0):
        def f(cara, x, y, w, h):
            base = {'arriba': 7, 'abajo': 2, 'delante': 5, 'detras': 4, 'oeste': 4, 'este': 4}[cara] + k
            if x == 0 or y == 0:
                base += 1
            if x == w - 1 or y == h - 1:
                base -= 1
            return R(STEEL, base + (1 if h2(x, y, w * 7 + h) > 0.88 else 0))
        return f

    # casco
    def casco(cara, x, y, w, h):
        c = placa(1)(cara, x, y, w, h)
        if cara == 'delante':
            if y in (3, 4) and 1 <= x <= 6:
                return R(CYAN, 9 if y == 3 else 7)
            if y >= 6 and 2 <= x <= 5:
                return None
            if x == 3 and y == 0 or x == 4 and y == 0:
                return R(CYAN, 8)
        if cara in ('oeste', 'este') and y in (3, 4) and x in (2, 5):
            return R(CYAN, 6)
        if cara == 'arriba' and x in (3, 4):
            return R(CYAN, 6 if y % 2 == 0 else 4)
        return c
    caja_uv(l1, 0, 0, 8, 8, 8, casco)

    # peto (cuerpo + brazos)
    def peto(cara, x, y, w, h):
        if cara == 'delante':
            if 3 <= x <= 4 and 3 <= y <= 4:
                return R(CYAN, 10 if (x, y) == (3, 3) else 8)
            if (x in (2, 5) and 3 <= y <= 4) or (y in (2, 5) and 3 <= x <= 4):
                return R(CYAN, 5)
            if y >= 9:
                return R(STEEL, 3)
        if cara == 'detras' and 2 <= x <= 5 and 2 <= y <= 7:
            return R(COPPER, 6 if x in (2, 5) else 4) if y % 2 == 0 else R(STEEL, 3)
        return placa(0)(cara, x, y, w, h)
    caja_uv(l1, 16, 16, 8, 12, 4, peto)

    def brazo(cara, x, y, w, h):
        if y > 5 and cara != 'arriba':
            return None if y > 8 else (R(CYAN, 6) if y == 8 else placa(-1)(cara, x, y, w, h))
        return placa(1)(cara, x, y, w, h)
    caja_uv(l1, 40, 16, 4, 12, 4, brazo)

    # botas (parte baja de las piernas, capa 1)
    def bota(cara, x, y, w, h):
        if cara in ('arriba',):
            return None
        if cara == 'abajo':
            return R(RUBBER, 3)
        if y < 8:
            return None
        if y == 8:
            return R(CYAN, 7)
        if y == h - 1:
            return R(RUBBER, 4)
        return placa(0)(cara, x, y, w, h)
    caja_uv(l1, 0, 16, 4, 12, 4, bota)

    # pantalones (capa 2): cintura del cuerpo y piernas
    def cintura(cara, x, y, w, h):
        if y < 8 or cara in ('arriba', 'abajo'):
            return None
        if y == 8:
            return R(STEEL, 4) if cara != 'delante' or x not in (3, 4) else R(CYAN, 9)
        return placa(-1)(cara, x, y, w, h)
    caja_uv(l2, 16, 16, 8, 12, 4, cintura)

    def pierna(cara, x, y, w, h):
        if cara in ('arriba', 'abajo') or y > 9:
            return None
        if cara in ('oeste', 'este', 'delante') and x == w // 2 and 1 <= y <= 8:
            return R(CYAN, 8 if y % 3 == 1 else 6)
        if y in (4, 5) and cara == 'delante':
            return R(STEEL, 8)
        return placa(0)(cara, x, y, w, h)
    caja_uv(l2, 0, 16, 4, 12, 4, pierna)

    p = os.path.join(OUT, 'textures', 'models', 'armor'); os.makedirs(p, exist_ok=True)
    l1.img().save(os.path.join(p, 'electrica_layer_1.png'))
    l2.img().save(os.path.join(p, 'electrica_layer_2.png'))

# ------------------------------------------------------------ objetos
PAL = {'s': R(STEEL, 4), 'S': R(STEEL, 7), 'H': R(STEEL, 10), 'd': R(STEEL, 2), 'c': R(CYAN, 8), 'C': R(CYAN, 10),
       'k': R(CYAN, 5), 'r': R(RUBBER, 4), 'o': R(COPPER, 6), 'O': R(COPPER, 8), 'b': R(BRASS, 6), 'B': R(BRASS, 8)}


def icono(rows, pal=PAL):
    return outline(from_ascii(rows, pal))


CASCO = ["................",
         "................",
         "....SSSSSSSS....",
         "...SHHSSSSSSs...",
         "..SHSSSccSSSSs..",
         "..SSSSSSSSSSSs..",
         "..SSssssssssSs..",
         "..SScCCCCCCcSs..",
         "..SSkccccccks...",
         "..SS........Ss..",
         "..ss........ss..",
         "................",
         "................", "................", "................", "................"]
PANTALONES = ["................",
              "................",
              "...bbbbbbbbbb...",
              "...SSSSccSSSs...",
              "...SHSSSSSSSs...",
              "...SSSs..SSSs...",
              "...SHs....Sss...",
              "...Scs....Scs...",
              "...SCs....SCs...",
              "...Scs....Scs...",
              "...SSs....SSs...",
              "...SSs....SSs...",
              "...sss....sss...",
              "................", "................", "................"]
BOTAS = ["................",
         "................",
         "................",
         "................",
         "................",
         "...SSs....SSs...",
         "...SHs....SHs...",
         "...Scs....Scs...",
         "...SSs....SSs...",
         "..SSSs...SSSs...",
         ".SSSss..SSSss...",
         ".cccCs..cccCs...",
         ".rrrrr..rrrrr...",
         "................", "................", "................"]
LANZA = ["................",
         "................",
         ".............C..",
         "............Cc..",
         "...........cc...",
         "..........HSs...",
         ".........SoSs...",
         "........SOoSs...",
         ".......SoOoS....",
         "......SSoOSs....",
         ".....SSSSSs.....",
         "....rrSSSs......",
         "...rrrbs........",
         "...rrr..........",
         "....r...........",
         "................"]


def litio_crudo():
    rows = ["................",
            "................",
            "................",
            ".....aab........",
            "....abbcb.......",
            "...abcccbb......",
            "...bccdcccb.....",
            "..abcdeedccb....",
            "..bccdeeedcb....",
            "..bcccdddccb....",
            "...bccccccb.....",
            "....bbcccbb.....",
            "......bbb.......",
            "................", "................", "................"]
    pal = {'a': R(LITIO, 6), 'b': R(LITIO, 2), 'c': R(LITIO, 3), 'd': R(LITIO, 4), 'e': R(LITIO, 5)}
    t = outline(from_ascii(rows, pal))
    for (x, y) in ((5, 5), (8, 8), (9, 6)):
        t.px(x, y, R(LITIO, 6))
    return t


def lingote_litio():
    rows = ["................",
            "................",
            "................",
            "................",
            "................",
            "......aaaaaaa...",
            ".....abbbbbbcd..",
            "....abbbbbbccd..",
            "...abbbbbbbcdd..",
            "..aeeeeeeeecd...",
            "..ecccccccccd...",
            "..dddddddddd....",
            "................", "................", "................", "................"]
    pal = {'a': R(LITIO, 7), 'b': R(LITIO, 5), 'c': R(LITIO, 3), 'd': R(LITIO, 2), 'e': R(LITIO, 6)}
    return outline(from_ascii(rows, pal))


def build_items():
    for nombre, rows, tipo in (('casco_electrico', CASCO, 'generated'), ('pantalones_electricos', PANTALONES, 'generated'),
                               ('botas_electricas', BOTAS, 'generated'), ('lanzarrayos', LANZA, 'handheld')):
        save(icono(rows), nombre, 'item')
        item_model(nombre, {'parent': f'minecraft:item/{tipo}', 'textures': {'layer0': f'voltaje:item/{nombre}'}})
    save(litio_crudo(), 'litio_crudo', 'item'); save(lingote_litio(), 'lingote_litio', 'item')
    for n in ('litio_crudo', 'lingote_litio'):
        item_model(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{n}'}})
    armadura()


def build():
    build_cargador_chunks(); build_enriquecedora(); build_cargador_inalambrico(); build_autocrafteo(); build_almacen()
    build_matadero(); build_electrolizador(); build_generador_hidrogeno(); build_teletransportador()
    build_minerales(); build_bateria_litio(); build_hidrogeno(); build_items()


if __name__ == '__main__':
    build()

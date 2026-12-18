"""Texturas y modelos de la v0.18: yunque eléctrico, apicultor, hormigonera, compactador, cultivador de amatista,
cristal inteligente, y los objetos baliza de regreso, módulo minimapa, propulsor para élitros y bomba de mano.
    python3 arte_v18.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, anim_glow, only_glow, cylx
from arte_granja import maquina, fondo, led, blockstate
from arte_v11 import dist, icono, PAL
from arte_v13 import AGUA
from arte_v17 import GRAFITO
import math, json

MIEL = ramp('#2a1402', '#4a2404', '#723806', '#9a4e08', '#c2680c', '#e08612', '#f2a420', '#fbc23e', '#ffdc72', '#fff0b0')
AMATISTA = ramp('#12061f', '#220b38', '#341253', '#4a1b72', '#622693', '#7c35b0', '#9550c8', '#ad72da', '#c79ae8',
                '#dfc4f3', '#f4e8ff')
HORMIGON = ramp('#2c2c2e', '#3b3c3f', '#4b4c50', '#5c5e62', '#6e7075', '#818388', '#95979b', '#a9abaf', '#bec0c3')
ENCANTO = ramp('#1a0630', '#2e0b52', '#45127a', '#5f1ba2', '#7b2ac4', '#9842df', '#b468f0', '#cf95f8', '#e8c6fd', '#faf0ff')


# ====================================================================== yunque eléctrico
def yun_lado(on, fr=0, seed=1100):
    t = base_panel(STEEL, 5, seed)
    # ventana con un yunque de perfil
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 11, R(GRAFITO, 2))
    # yunque: cara superior, cuerno a la izquierda, cintura y pie
    for x in range(4, 12):
        t.px(x, 5, R(GRAFITO, 10 if x < 10 else 9))
        t.px(x, 6, R(GRAFITO, 7))
    t.px(3, 6, R(GRAFITO, 8)); t.px(4, 7, R(GRAFITO, 5))
    for y in (7, 8):
        for x in range(6, 10):
            t.px(x, y, R(GRAFITO, 6 if x < 9 else 4))
    for x in range(5, 11):
        t.px(x, 9, R(GRAFITO, 7))
        t.px(x, 10, R(GRAFITO, 5))
    # libro encantado encima y chispas moradas
    t.rect(7, 3, 9, 4, R(ENCANTO, 5 if on else 2))
    t.px(8, 3, R(ENCANTO, 8 if on else 3))
    if on:
        for k in range(3):
            a = fr * 0.7 + k * 2.1
            x = 8 + round(math.cos(a) * 3.2)
            y = 4 + round(math.sin(a) * 1.4)
            if 3 <= x <= 12 and 3 <= y <= 11:
                t.px(x, y, R(ENCANTO, 9 if (fr + k) % 2 else 7))
        if fr % 3 == 0:
            t.px(6 + fr % 5, 5, R(CYAN, 10))
    # rejilla y led
    for x in range(3, 9):
        t.px(x, 13, R(STEEL, 3 if x % 2 else 6))
    led(t, 11, 13, ENCANTO, on)
    panel_shadow(t)
    return t


def yun_top(on, fr=0, seed=1101):
    t = base_panel(GRAFITO, 6, seed)
    # cara de golpeo del yunque con un círculo de runas que gira
    t.border(3, 3, 12, 12, R(GRAFITO, 3), R(GRAFITO, 10))
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 3.4 < d < 4.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.4 if on else 0)
                runa = math.sin(a * 5) > 0.3
                t.px(x, y, R(ENCANTO, 8 if runa else 5) if on else R(ENCANTO, 3 if runa else 2))
            elif d < 2.0:
                t.px(x, y, R(ENCANTO, 9 if on else 3) if d < 1.0 else R(GRAFITO, 8))
    return t


def build_yunque():
    n = 12
    lados = [yun_lado(True, f) for f in range(n)]
    tops = [yun_top(True, f) for f in range(n)]
    maquina('yunque_electrico', yun_lado(False), strip(lados), yun_top(False), strip(tops), fondo(1102),
            glow_lado=anim_glow(lados, lambda x, y: (3 <= y <= 5 and 3 <= x <= 12 and not (5 <= y and 4 <= x <= 11))
                                or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 1.0 or 3.4 < dist(x, y) < 4.6), anim={'frametime': 2})


# ====================================================================== apicultor
def api_lado(on, fr=0, seed=1110):
    t = base_panel(STEEL, 5, seed)
    # panal detrás de un cristal
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(3, 13):
            col = (x - 3) // 3
            yy = y - 3 + (1 if col % 2 else 0)
            borde = (x - 3) % 3 == 2 or yy % 3 == 2
            if borde:
                t.px(x, y, R(MIEL, 3))
            else:
                lleno = on or h2(x // 3, yy // 3, seed) > 0.5
                t.px(x, y, R(MIEL, 7 + (1 if (x + y) % 3 == 0 else 0)) if lleno else R(MIEL, 4))
    # una abeja que pasa
    if on:
        bx = 3 + (fr % 12)
        by = 5 + (1 if fr % 4 < 2 else 0)
        for dx, c in ((0, R(STEEL, 1)), (1, R(AMBER, 8)), (2, R(STEEL, 1))):
            if 3 <= bx + dx <= 12:
                t.px(bx + dx, by, c)
        if 3 <= bx + 1 <= 12:
            t.px(bx + 1, by - 1, R(GLASS, 10))
    # gota de miel que cae
    dy = (fr // 2) % 4 if on else 0
    t.px(7, 12, R(MIEL, 8 if on else 4))
    if on and dy:
        t.px(7, 12 + min(dy, 1), R(MIEL, 9))
    for x in range(3, 6):
        t.px(x, 13, R(BRASS, 7 if x % 2 else 5))
    led(t, 11, 13, AMBER, on)
    panel_shadow(t)
    return t


def api_top(on, fr=0, seed=1111):
    t = base_panel(STEEL, 4, seed)
    # boca de aspiración suave (para que no se enfaden) con aspas que giran despacio
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.26 if on else 0)
                aspa = math.sin(a * 4) > 0.55
                t.px(x, y, R(MIEL, 7 if aspa else 4) if on else R(STEEL, 5 if aspa else 2))
            elif d < 5.8:
                t.px(x, y, R(BRASS, 7 if y < 8 else 5))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 9))
    t.rect(7, 7, 8, 8, R(STEEL, 10))
    return t


def build_apicultor():
    n = 12
    lados = [api_lado(True, f) for f in range(n)]
    tops = [api_top(True, f) for f in range(n)]
    maquina('apicultor', api_lado(False), strip(lados), api_top(False), strip(tops), fondo(1112),
            glow_lado=anim_glow(lados, lambda x, y: (y == 13 and x in (11, 12))), glow_top=None, anim={'frametime': 3})


# ====================================================================== hormigonera
def hor_lado(on, fr=0, seed=1120):
    t = base_panel(STEEL, 5, seed)
    # tambor que gira (franjas diagonales que avanzan), visto de lado
    t.border(2, 3, 13, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 11):
        for x in range(3, 13):
            k = round(cylx(y, 4, 10, amp=2.2))
            franja = ((x + y + (fr if on else 0)) // 2) % 3 == 0
            if franja:
                t.px(x, y, R(AMBER, 6 + k) if on else R(AMBER, 3 + k))
            else:
                t.px(x, y, R(HORMIGON, 4 + k))
    # boca con el hormigón saliendo
    t.border(3, 12, 8, 13, R(STEEL, 1), R(STEEL, 8))
    for x in range(4, 8):
        t.px(x, 13 if on else 12, R(HORMIGON, 6 + (x + fr) % 2) if on else R(STEEL, 2))
    led(t, 11, 13, AGUA, on)
    panel_shadow(t)
    return t


def hor_top(on, fr=0, seed=1121):
    t = base_panel(STEEL, 4, seed)
    # tolva con el polvo y el agua mezclándose en espiral
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.8:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.52 if on else 0)
                esp = math.sin(a * 2 + d * 1.3) > 0.2
                if on:
                    t.px(x, y, R(AGUA, 6) if esp and d > 2.5 else R(HORMIGON, 7 if esp else 5))
                else:
                    t.px(x, y, R(HORMIGON, 3 if esp else 2))
            elif d < 5.8:
                t.px(x, y, R(STEEL, 9 if y < 8 else 6))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 3))
    return t


def build_hormigonera():
    n = 12
    lados = [hor_lado(True, f) for f in range(n)]
    tops = [hor_top(True, f) for f in range(n)]
    maquina('hormigonera', hor_lado(False), strip(lados), hor_top(False), strip(tops), fondo(1122),
            glow_lado=anim_glow(lados, lambda x, y: (y == 13 and x in (11, 12))), glow_top=None, anim={'frametime': 2})


# ====================================================================== compactador
def com_lado(on, fr=0, seed=1130):
    t = base_panel(STEEL, 5, seed)
    # prensa: pistón que baja sobre un bloque
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 11, R(STEEL, 2))
    fase = [0, 1, 2, 3, 3, 2, 1, 0][fr % 8] if on else 0
    # vástago
    for y in range(3, 4 + fase):
        t.px(7, y, R(STEEL, 11)); t.px(8, y, R(STEEL, 8))
    # cabeza de la prensa con franjas de peligro
    yc = 4 + fase
    for x in range(4, 12):
        t.px(x, yc, R(HAZ, 5) if (x + yc) % 4 < 2 else R(STEEL, 1))
        t.px(x, yc + 1, R(STEEL, 9))
    # bloque que se aplasta (más bajo cuanto más baja la prensa)
    alto = 4 - max(0, fase - 1)
    for y in range(11 - alto + 1, 12):
        for x in range(5, 11):
            t.px(x, y, R(COPPER, 7 if y == 11 - alto + 1 else 5) if on else R(COPPER, 3))
    if on and fase == 3:
        t.px(4, 11, R(AMBER, 9)); t.px(11, 11, R(AMBER, 9))
    for x in range(3, 9):
        t.px(x, 13, R(HAZ, 5) if x % 2 else R(STEEL, 1))
    led(t, 11, 13, HAZ, on)
    panel_shadow(t)
    return t


def com_top(on, fr=0, seed=1131):
    t = base_panel(STEEL, 6, seed)
    # placa de la prensa: cuadrícula 3x3 que se ilumina al compactar
    t.border(3, 3, 12, 12, R(STEEL, 2), R(STEEL, 10))
    for j in range(3):
        for i in range(3):
            x0, y0 = 4 + i * 3, 4 + j * 3
            enc = on and (i + j * 3) <= (fr % 10)
            t.rect(x0, y0, x0 + 1, y0 + 1, R(HAZ, 6) if enc else R(STEEL, 4))
            t.px(x0, y0, R(HAZ, 7) if enc else R(STEEL, 6))
    return t


def build_compactador():
    n = 16
    lados = [com_lado(True, f) for f in range(n)]
    tops = [com_top(True, f) for f in range(n)]
    maquina('compactador', com_lado(False), strip(lados), com_top(False), strip(tops), fondo(1132),
            glow_lado=anim_glow(lados, lambda x, y: (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: 4 <= x <= 11 and 4 <= y <= 11 and (x - 4) % 3 < 2 and (y - 4) % 3 < 2),
            anim={'frametime': 2})


# ====================================================================== cultivador de amatista
def ama_lado(on, fr=0, seed=1140):
    t = base_panel(STEEL, 5, seed)
    # vitrina con un racimo de amatista que crece
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 11, R(AMATISTA, 1))
    for (x0, h, k) in ((4, 4, 6), (6, 6, 8), (8, 7, 9), (10, 5, 7), (11, 3, 5)):
        for y in range(11 - h + 1, 12):
            for dx in (0, 1):
                if 3 <= x0 + dx <= 12:
                    c = k + (1 if dx == 0 else -1) + (1 if y == 11 - h + 1 else 0)
                    t.px(x0 + dx, y, R(AMATISTA, c if on else c - 3))
    if on:
        for k in range(2):
            sx = 4 + (fr * 3 + k * 5) % 8
            sy = 4 + (fr + k * 2) % 4
            t.px(sx, sy, R(AMATISTA, 10))
    for x in range(3, 9):
        t.px(x, 13, R(STEEL, 3 if x % 2 else 6))
    led(t, 11, 13, AMATISTA, on)
    panel_shadow(t)
    return t


def ama_top(on, fr=0, seed=1141):
    t = base_panel(STEEL, 4, seed)
    # emisor de vibración: anillos que salen del centro
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.0:
                onda = (d - (fr * 0.5 if on else 0)) % 2.0 < 0.8
                t.px(x, y, R(AMATISTA, 8 if onda else 5) if on else R(AMATISTA, 3 if onda else 2))
            elif d < 5.8:
                t.px(x, y, R(BRASS, 7 if y < 8 else 5))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 9))
    t.rect(7, 7, 8, 8, R(AMATISTA, 10) if on else R(AMATISTA, 4))
    return t


def build_amatista():
    n = 8
    lados = [ama_lado(True, f) for f in range(n)]
    tops = [ama_top(True, f) for f in range(n)]
    maquina('cultivador_amatista', ama_lado(False), strip(lados), ama_top(False), strip(tops), fondo(1142),
            glow_lado=anim_glow(lados, lambda x, y: (3 <= x <= 12 and 3 <= y <= 11) or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 5.0), anim={'frametime': 3})


# ====================================================================== cristal inteligente
def cristal(opaco, seed=1150):
    t = Tex()
    for y in range(16):
        for x in range(16):
            borde = x in (0, 15) or y in (0, 15)
            if borde:
                t.px(x, y, R(STEEL, 9 if (x == 0 or y == 0) else 5))
            elif opaco:
                k = 6 + (1 if h2(x, y, seed) > 0.7 else 0) - (1 if h2(x, y, seed + 1) > 0.85 else 0)
                t.px(x, y, R(HORMIGON, k + 1))
            else:
                c = R(GLASS, 9)
                t.px(x, y, (c[0], c[1], c[2], 40))
    # hilo conductor (el "inteligente"): una línea cian fina en la esquina
    for i in range(1, 5):
        t.px(i, 1, R(CYAN, 7 if not opaco else 5))
    t.px(1, 2, R(CYAN, 7 if not opaco else 5))
    if not opaco:
        # brillos del cristal
        for (x, y) in ((3, 4), (4, 3), (11, 10), (12, 9), (10, 11)):
            c = R(GLASS, 10)
            t.px(x, y, (c[0], c[1], c[2], 150))
    else:
        t.px(14, 14, R(CYAN, 9))
    return t


def build_cristal():
    save(cristal(False), 'cristal_inteligente')
    save(cristal(True), 'cristal_inteligente_opaco')
    for nombre in ('cristal_inteligente', 'cristal_inteligente_opaco'):
        model(nombre, {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent',
                       'textures': {'all': f'voltaje:block/{nombre}'}})
    variantes = {}
    for op in ('false', 'true'):
        for pw in ('false', 'true'):
            variantes[f'opaco={op},powered={pw}'] = {
                'model': 'voltaje:block/cristal_inteligente' + ('_opaco' if op == 'true' else '')}
    blockstate('cristal_inteligente', {'variants': variantes})
    item_model('cristal_inteligente', {'parent': 'voltaje:block/cristal_inteligente'})


# ====================================================================== objetos
BALIZA = ["................",
          "......dddd......",
          ".....dPPPPd.....",
          "....dPpCCpPd....",
          "....dPCCCCPd....",
          "....dPpCCpPd....",
          ".....dPPPPd.....",
          "......dSSd......",
          ".....dSHHSd.....",
          ".....dSkkSd.....",
          ".....dSkcSd.....",
          ".....dSkkSd.....",
          ".....dSHHSd.....",
          ".....dSSSSd.....",
          "......dddd......",
          "................"]

MINIMAPA = ["................",
            "................",
            "..dddddddddddd..",
            "..dSSSSSSSSSSd..",
            "..dSggwwggGGSd..",
            "..dSgGwwgGGGSd..",
            "..dSppwwggGgSd..",
            "..dSpppRwwggSd..",
            "..dSpppwwwggSd..",
            "..dSppggwwggSd..",
            "..dSGgggwwpgSd..",
            "..dSSSSSSSSSSd..",
            "...dddddddddd...",
            "...b.b.b.b.b....",
            "...b.b.b.b.b....",
            "................"]

PROPULSOR = ["................",
             "......dddd......",
             ".....dSHHSd.....",
             ".....dSccSd.....",
             ".....dSHHSd.....",
             "....ddSSSSdd....",
             "....dOSkkSOd....",
             "....dOSkkSOd....",
             "....dOSkkSOd....",
             "....dOSSSSOd....",
             "....ddsSSsdd....",
             ".....dssssd.....",
             "......aFFa......",
             "......FAAF......",
             ".......AA.......",
             "................"]

BOMBA = ["................",
         "..........dd....",
         ".........dHHd...",
         "........dSHd....",
         "...dddddSSd.....",
         "..dSSSSSSSd.....",
         "..dSppppPSd.....",
         "..dSpPPppSd.....",
         "..dSppppPSdddd..",
         "..dSSSSSSSSSSSd.",
         "..dSkkkkSdddSSd.",
         "...dSkcSd...dd..",
         "...dSkkSd.......",
         "...dSSSSd.......",
         "....dddd........",
         "................"]


def build_items():
    pal = dict(PAL)
    pal.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 'H': R(STEEL, 10), 'k': R(GRAFITO, 2), 'c': R(CYAN, 9),
                'P': R(AMATISTA, 5), 'p': R(AMATISTA, 8), 'C': R(CYAN, 10)})
    save(icono(BALIZA, pal), 'baliza_regreso', 'item')
    pal_m = dict(PAL)
    pal_m.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 'g': R(GREEN, 5), 'G': R(GREEN, 7), 'w': R(AGUA, 6), 'p': R(STONE_P, 5),
                  'R': R(RED, 7), 'b': R(BRASS, 8)})
    save(icono(MINIMAPA, pal_m), 'modulo_minimapa', 'item')
    pal_p = dict(PAL)
    pal_p.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 's': R(STEEL, 4), 'H': R(STEEL, 10), 'k': R(GRAFITO, 2),
                  'c': R(CYAN, 9), 'O': R(COPPER, 7), 'a': R(FIRE, 7), 'F': R(FIRE, 8), 'A': R(AMBER, 9)})
    save(icono(PROPULSOR, pal_p), 'propulsor_elitros', 'item')
    pal_b = dict(PAL)
    pal_b.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 'H': R(STEEL, 10), 'k': R(GRAFITO, 2), 'c': R(CYAN, 9),
                  'p': R(AGUA, 6), 'P': R(AGUA, 8)})
    save(icono(BOMBA, pal_b), 'bomba_mano', 'item')
    for nombre in ('baliza_regreso', 'modulo_minimapa'):
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{nombre}'}})
    for nombre in ('propulsor_elitros', 'bomba_mano'):
        item_model(nombre, {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'voltaje:item/{nombre}'}})


STONE_P = ramp('#3a332a', '#4d4437', '#615645', '#766953', '#8b7d63', '#a19274')


def build():
    build_yunque(); build_apicultor(); build_hormigonera(); build_compactador(); build_amatista(); build_cristal()
    build_items()


if __name__ == '__main__':
    build()
    print(len(WRITTEN), 'texturas')

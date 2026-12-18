"""Texturas y modelos de la v0.17 (más utilidades): pescador, desencantador, comerciante, iluminador,
importador/exportador de la red, caja fuerte, puerta con código, mesa holográfica, tableta y módulo comedero.
    python3 arte_v17.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, anim_glow, only_glow
from arte_granja import maquina, fondo, led, blockstate, WOOD
from arte_v10 import STONE
from arte_v11 import dist, icono, PAL, girar
from arte_v13 import AGUA
import math

ESMERALDA = ramp('#03190d', '#062b17', '#0a4423', '#0f5e30', '#14783d', '#1a944b', '#22b05a', '#38c86e', '#5edc89',
                 '#8eecaa', '#c4f8d4')
PIEL = ramp('#2e1a10', '#4a2c1c', '#6a4129', '#8a5838', '#a8704b', '#c08862', '#d6a382', '#e6bea3')
LIBRO = ramp('#e7dcc0', '#f1e9d3', '#faf5e8')
CUERO = ramp('#1f0d06', '#33170b', '#4a2210', '#622f16', '#7b3d1d')
NAVY = ramp('#070b14', '#0c1220', '#121a2e', '#18233d', '#1f2d4d', '#28395f', '#324672', '#3f5687', '#52699c', '#6a80b0')
GRAFITO = ramp('#0d0f12', '#14171b', '#1b1f25', '#23282f', '#2c323a', '#363d46', '#424a54', '#4f5863', '#5e6873', '#6f7a85',
               '#838e98', '#9aa4ad')


# ====================================================================== pescador
def pes_lado(on, fr=0, seed=1000):
    t = base_panel(STEEL, 5, seed)
    # acuario: agua con oleaje, un pez que pasa nadando y el flotador
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 11):
        for x in range(3, 13):
            if y == 3:
                t.px(x, y, R(GLASS, 2))
                continue
            ola = math.sin((x + (fr if on else 0)) * 0.9) * 0.6
            k = 6 - (y - 4) // 2 + (1 if y == 4 and ola > 0.2 else 0)
            t.px(x, y, R(AGUA, max(1, k) if on else max(1, k - 3)))
    if on:
        # pez
        px0 = 3 + (fr * 1) % 12 - 2
        for dx, dy, c in ((0, 0, 8), (1, 0, 7), (2, 0, 7), (1, -1, 6), (1, 1, 6), (-1, -1, 5), (-1, 1, 5), (3, 0, 10)):
            x, y = px0 + dx, 8 + dy
            if 3 <= x <= 12:
                t.px(x, y, R(AMBER, c) if dx != 3 else R(STEEL, 1))
        # burbujas
        for k in range(2):
            by = 9 - (fr + k * 3) % 6
            if by >= 4:
                t.px(5 + k * 5, by, R(AGUA, 9))
    # sedal y flotador (blanco y rojo)
    t.vline(9, 3, 3, R(STEEL, 11))
    t.px(9, 4, R(RED, 7 if on else 4)); t.px(9, 5, R(STEEL, 12 if on else 8))
    if on and fr % 4 == 0:
        t.px(8, 4, R(AGUA, 9)); t.px(10, 4, R(AGUA, 9))
    # carrete y contador de capturas
    for x in range(3, 9):
        t.px(x, 13, R(BRASS, 7 if x % 2 else 5))
    t.px(3, 12, R(BRASS, 8)); t.px(8, 12, R(BRASS, 4))
    led(t, 11, 13, AGUA, on)
    panel_shadow(t)
    return t


def pes_top(on, fr=0, seed=1001):
    t = base_panel(STEEL, 4, seed)
    # carrete grande: aro de latón, radios que giran y bobina de sedal
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 4.4 < d < 5.8:
                t.px(x, y, R(BRASS, 7 if y < 8 else 5))
            elif d <= 4.4:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.5 if on else 0)
                if d < 1.6:
                    t.px(x, y, R(STEEL, 10))
                elif math.sin(a * 3) > 0.75:
                    t.px(x, y, R(BRASS, 8))
                else:
                    t.px(x, y, R(AGUA, 5 + (1 if (x + y) % 2 else 0)) if on else R(STEEL, 2))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 9))
    # manivela
    t.px(13, 12, R(BRASS, 9)); t.px(12, 12, R(BRASS, 6)); t.px(13, 13, R(RUBBER, 5))
    return t


def build_pescador():
    n = 12
    lados = [pes_lado(True, f) for f in range(n)]
    tops = [pes_top(True, f) for f in range(n)]
    maquina('pescador', pes_lado(False), strip(lados), pes_top(False), strip(tops), fondo(1002),
            glow_lado=anim_glow(lados, lambda x, y: (y == 13 and x in (11, 12))),
            glow_top=None, anim={'frametime': 3})


# ====================================================================== desencantador
def des_lado(on, fr=0, seed=1010):
    t = base_panel(STEEL, 4, seed)
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 10, R(PURPLE, 1))
    # libro abierto abajo
    for x in range(4, 12):
        t.px(x, 9, R(LIBRO, 1 if x in (7, 8) else 2))
        t.px(x, 10, R(CUERO, 3))
    t.px(7, 9, R(CUERO, 2)); t.px(8, 9, R(CUERO, 2))
    t.hline(5, 6, 8, R(LIBRO, 0)); t.hline(9, 10, 8, R(LIBRO, 0))
    # runas que salen del libro y suben
    if on:
        for k in range(6):
            x = 4 + int(h2(k, 0, seed) * 8)
            y = 8 - (fr + k * 2) % 6
            if y >= 3:
                t.px(x, y, R(PURPLE, 10 if (k + fr) % 3 == 0 else 8))
        t.px(8, 3 + fr % 2, R(PURPLE, 9))
    else:
        t.px(6, 7, R(PURPLE, 3)); t.px(9, 6, R(PURPLE, 3))
    # rejilla y led
    for x in range(3, 10, 2):
        t.px(x, 13, R(STEEL, 1)); t.px(x + 1, 13, R(STEEL, 7))
    led(t, 11, 13, PURPLE, on)
    panel_shadow(t)
    return t


def des_top(on, fr=0, seed=1011):
    t = base_panel(STEEL, 4, seed)
    # muela de piedra con un círculo de runas que gira en el centro
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 3.6 < d < 6.0:
                t.px(x, y, R(STONE, 4 + int(h2(x, y, seed) * 3)))
            elif d <= 3.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.6 if on else 0)
                if 2.2 < d and math.sin(a * 5) > 0.3:
                    t.px(x, y, R(PURPLE, 9) if on else R(PURPLE, 3))
                else:
                    t.px(x, y, R(PURPLE, 2) if on else R(STEEL, 2))
            elif d < 6.6:
                t.px(x, y, R(STEEL, 9))
    t.rect(7, 7, 8, 8, R(PURPLE, 10) if on else R(STEEL, 6))
    return t


def build_desencantador():
    n = 12
    lados = [des_lado(True, f) for f in range(n)]
    tops = [des_top(True, f) for f in range(n)]
    maquina('desencantador', des_lado(False), strip(lados), des_top(False), strip(tops), fondo(1012),
            glow_lado=anim_glow(lados, lambda x, y: (3 <= y <= 8 and 3 <= x <= 12) or (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) <= 3.6), anim={'frametime': 2})


# ====================================================================== comerciante
def com_lado(on, fr=0, seed=1020):
    t = base_panel(STEEL, 5, seed)
    t.border(2, 2, 13, 11, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 10, R(GLASS, 1))
    # cara del aldeano: frente ancha, ceja, ojos verdes y nariz grande
    t.rect(5, 3, 10, 10, R(PIEL, 4))
    t.hline(5, 10, 3, R(PIEL, 2))
    t.hline(5, 10, 5, R(PIEL, 2))
    parpadeo = on and fr % 8 == 7
    for x in (6, 9):
        t.px(x, 6, R(PIEL, 3) if parpadeo else R(ESMERALDA, 8 if on else 4))
        t.px(x + (1 if x == 6 else -1), 6, R(STEEL, 12) if not parpadeo else R(PIEL, 3))
    t.rect(7, 7, 8, 9, R(PIEL, 5)); t.hline(7, 8, 9, R(PIEL, 6))
    t.hline(6, 9, 10, R(CUERO, 4))
    # barrotes de la jaula
    for x in (4, 11):
        t.vline(x, 3, 10, R(STEEL, 10))
        t.vline(x - 1 if x == 4 else x + 1, 3, 10, R(STEEL, 6))
    t.hline(3, 12, 3, R(STEEL, 8))
    # mostrador con la esmeralda
    t.hline(3, 9, 13, R(WOOD, 5)); t.hline(3, 9, 12, R(WOOD, 6))
    t.px(5, 12, R(ESMERALDA, 9 if on else 5)); t.px(6, 12, R(ESMERALDA, 7 if on else 4))
    if on and fr % 4 < 2:
        t.px(5 + fr % 2, 12, R(ESMERALDA, 10))
    led(t, 11, 13, ESMERALDA, on)
    panel_shadow(t)
    return t


def com_top(on, fr=0, seed=1021):
    t = base_panel(STEEL, 4, seed)
    # escotilla de pago: ranura y una esmeralda tallada en el centro
    bevel(t, 3, 3, 12, 12, STEEL, 6, up=2, down=-3, brush=True, seed=seed)
    t.hline(5, 10, 4, R(STEEL, 1)); t.hline(5, 10, 5, R(STEEL, 9))
    gema = {(7, 7): 10, (8, 7): 9, (6, 8): 8, (7, 8): 9, (8, 8): 7, (9, 8): 6, (6, 9): 7, (7, 9): 6, (8, 9): 5, (9, 9): 4,
            (7, 10): 4, (8, 10): 3}
    for (x, y), k in gema.items():
        brillo = on and (x + y + fr) % 6 == 0
        t.px(x, y, R(ESMERALDA, min(10, k + (2 if brillo else 0))) if on else R(ESMERALDA, max(1, k - 4)))
    return t


def build_comerciante():
    n = 8
    lados = [com_lado(True, f) for f in range(n)]
    tops = [com_top(True, f) for f in range(n)]
    maquina('comerciante', com_lado(False), strip(lados), com_top(False), strip(tops), fondo(1022),
            glow_lado=anim_glow(lados, lambda x, y: (y == 6 and x in (6, 9)) or (y == 12 and x in (5, 6)) or
                                (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: 6 <= x <= 9 and 7 <= y <= 10), anim={'frametime': 4})


# ====================================================================== iluminador
def antorcha(t, x, y, on, fr, seed):
    t.vline(x, y + 3, y + 6, R(WOOD, 6)); t.vline(x + 1, y + 3, y + 6, R(WOOD, 3))
    if on:
        alto = (fr + x) % 3 != 0
        t.px(x, y + 2, R(AMBER, 9)); t.px(x + 1, y + 2, R(FIRE, 8))
        t.px(x, y + 1, R(AMBER, 8) if alto else None); t.px(x + 1, y + 1, R(AMBER, 9) if not alto else R(FIRE, 9))
        if h2(x, fr, seed) > 0.5:
            t.px(x + (fr % 2), y, R(AMBER, 9))
    else:
        t.px(x, y + 2, R(STEEL, 1)); t.px(x + 1, y + 2, R(STEEL, 1))


def ilu_lado(on, fr=0, seed=1030):
    t = base_panel(STEEL, 5, seed)
    # cargador de antorchas detrás de un cristal
    t.border(2, 2, 13, 10, R(STEEL, 1), R(STEEL, 9))
    t.rect(3, 3, 12, 9, R(STEEL, 2))
    for i, x in enumerate((4, 7, 10)):
        antorcha(t, x, 3, on, fr + i, seed)
    t.hline(3, 12, 9, R(STEEL, 6))
    # brazo que coloca: flecha que baja
    t.border(3, 11, 8, 13, R(STEEL, 1), R(STEEL, 8))
    for x in range(4, 8):
        t.px(x, 12, R(AMBER, 8 if on and (x + fr) % 4 == 0 else 3))
    led(t, 11, 13, AMBER, on)
    panel_shadow(t)
    return t


def ilu_top(on, fr=0, seed=1031):
    t = base_panel(STEEL, 4, seed)
    # lente grande con un haz que gira
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.8:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) - (fr * 0.52 if on else 0)
                haz = math.cos(a) > 0.7
                k = 7 + round((4.8 - d) * 0.8) + (2 if haz else 0)
                t.px(x, y, R(AMBER, min(9, k)) if on else R(AMBER, max(1, k - 6)))
            elif d < 5.8:
                t.px(x, y, R(BRASS, 7 if y < 8 else 5))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 9))
    t.px(6, 6, R(AMBER, 9) if on else R(STEEL, 8))
    return t


def build_iluminador():
    n = 12
    lados = [ilu_lado(True, f) for f in range(n)]
    tops = [ilu_top(True, f) for f in range(n)]
    maquina('iluminador', ilu_lado(False), strip(lados), ilu_top(False), strip(tops), fondo(1032),
            glow_lado=anim_glow(lados, lambda x, y: (3 <= y <= 5 and 3 <= x <= 12) or (y == 12 and 4 <= x <= 7) or
                                (y == 13 and x in (11, 12))),
            glow_top=anim_glow(tops, lambda x, y: dist(x, y) < 4.8), anim={'frametime': 2})


# ====================================================================== importador / exportador de la red
def puerto_frente(exporta, on, fr=0, seed=1040):
    t = base_panel(STEEL, 4, seed)
    col = AMBER if exporta else CYAN
    # boca de cobre en el centro (la boquilla saliente va encima)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 2.9:
                t.px(x, y, R(COPPER, 3 if y >= 8 else 6))
            elif d < 3.5:
                t.px(x, y, R(STEEL, 1))
    # dos flechas en cada brazo de la cruz; se encienden una tras otra hacia dentro (importador) o hacia fuera
    tips = [12, 10] if not exporta else [11, 13]
    paso = fr % 3 if on else 2
    for i, xt in enumerate(tips):
        c = R(col, 10 if on and paso == i else (6 if on else 3))
        c2 = R(col, 8 if on and paso == i else (4 if on else 2))
        ala = xt + 1 if not exporta else xt - 1
        for x, y, cc in ((xt, 7, c), (xt, 8, c), (ala, 6, c2), (ala, 9, c2)):
            for (xx, yy) in ((x, y), (15 - x, y), (y, x), (y, 15 - x)):
                if 2 <= xx <= 13 and 2 <= yy <= 13:
                    t.px(xx, yy, cc)
    return t


def puerto_glow(x, y):
    return dist(x, y) >= 3.5 and (6 <= x <= 9 or 6 <= y <= 9) and 2 <= x <= 13 and 2 <= y <= 13


def puerto_boca(exporta, on, fr=0):
    """Textura de la boquilla saliente (6x6 en el centro de la cara)."""
    t = Tex()
    col = AMBER if exporta else CYAN
    for y in range(5, 11):
        for x in range(5, 11):
            d = dist(x, y)
            if d < 1.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * (0.8 if exporta else -0.8) if on else 0)
                t.px(x, y, R(col, 8 if math.sin(a * 2) > 0 else 5) if on else R(STEEL, 1))
            elif d < 2.4:
                t.px(x, y, R(STEEL, 2))
            else:
                t.px(x, y, R(COPPER, 8 if (x + y) < 15 else 5))
    t.border(5, 5, 10, 10, R(COPPER, 9), R(COPPER, 4))
    return t


def puerto_lado(exporta, seed=1041):
    t = base_panel(STEEL, 5, seed)
    col = AMBER if exporta else CYAN
    # pistas de la red y una flecha pintada
    t.hline(3, 12, 5, R(CYAN, 5)); t.hline(3, 12, 10, R(CYAN, 5))
    for x in (5, 10):
        t.vline(x, 5, 10, R(CYAN, 4))
        t.px(x, 5, R(CYAN, 8)); t.px(x, 10, R(CYAN, 8))
    flecha = [(6, 7), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8), (8, 8), (9, 8)]
    for x, y in flecha:
        t.px(x, y, R(col, 6))
    if exporta:
        t.px(5, 7, R(col, 7)); t.px(5, 8, R(col, 7))  # sale hacia el frente (arriba en la textura, girada)
    t.vline(3, 3, 12, R(STEEL, 8))
    t.px(12, 12, R(col, 7)); t.px(11, 12, R(col, 5))
    panel_shadow(t)
    return t


def puerto_atras(seed=1042):
    t = base_panel(STEEL, 4, seed)
    # toma de la red: conector cuadrado con contactos
    t.border(4, 4, 11, 11, R(STEEL, 1), R(STEEL, 9))
    t.rect(5, 5, 10, 10, R(NAVY, 2))
    for x in range(6, 10):
        t.px(x, 6, R(BRASS, 8)); t.px(x, 9, R(BRASS, 8))
    t.rect(7, 7, 8, 8, R(CYAN, 6))
    panel_shadow(t)
    return t


def build_puertos():
    for exporta, nombre in ((False, 'importador_red'), (True, 'exportador_red')):
        n = 6
        frentes = [puerto_frente(exporta, True, f) for f in range(n)]
        bocas = [puerto_boca(exporta, True, f) for f in range(n)]
        save(puerto_frente(exporta, False), nombre + '_frente')
        save(strip(frentes), nombre + '_frente_on', anim={'frametime': 3})
        save(anim_glow(frentes, puerto_glow), nombre + '_frente_brillo', anim={'frametime': 3})
        save(puerto_boca(exporta, False), nombre + '_boca')
        save(strip(bocas), nombre + '_boca_on', anim={'frametime': 3})
        save(puerto_lado(exporta), nombre + '_lado')
        save(puerto_atras(), nombre + '_atras')
        for on in (False, True):
            s = '_on' if on else ''
            caras = {'north': nombre + '_frente' + s, 'south': nombre + '_atras'}
            for f in ('east', 'west', 'up', 'down'):
                caras[f] = nombre + '_lado'
            caras['particle'] = nombre + '_lado'
            boca = box((5, 5, 0), (11, 11, 1), {
                'north': fc('#boca', 'north', uv=[5, 5, 11, 11]),
                'east': fc('#marco', uv=[0, 0, 1, 6]), 'west': fc('#marco', uv=[0, 0, 1, 6]),
                'up': fc('#marco', uv=[0, 0, 6, 1]), 'down': fc('#marco', uv=[0, 0, 6, 1])})
            framed_model(nombre + s, caras, extra_tex={'boca': nombre + '_boca' + s}, extra_els=[boca],
                         overlays={'north': nombre + '_frente_brillo'} if on else None)
        rot = {'north': (0, 0), 'east': (0, 90), 'south': (0, 180), 'west': (0, 270), 'up': (270, 0), 'down': (90, 0)}
        var = {}
        for f, (rx, ry) in rot.items():
            for on in (False, True):
                v = {'model': f'voltaje:block/{nombre}{"_on" if on else ""}'}
                if rx: v['x'] = rx
                if ry: v['y'] = ry
                var[f'activa={"true" if on else "false"},facing={f}'] = v
        blockstate(nombre, {'variants': var})
        item_model(nombre, {'parent': f'voltaje:block/{nombre}'})


# ====================================================================== caja fuerte
def caja_frente(seed=1050):
    t = Tex()
    brushed(t, 2, 2, 13, 13, GRAFITO, 6, seed=seed)
    frame(t, STEEL, 7, seed=seed)
    # puerta gruesa con bisagras a la izquierda
    t.border(2, 2, 13, 13, R(GRAFITO, 9), R(GRAFITO, 1))
    for y in (4, 11):
        t.rect(2, y - 1, 3, y + 1, R(STEEL, 9)); t.px(2, y - 1, R(STEEL, 11))
    # rueda de combinación
    for y in range(16):
        for x in range(16):
            d = dist(x, y, 7, 8)
            if d < 3.0:
                k = 9 - int((x - 4 + y - 5) * 0.35)
                t.px(x, y, R(STEEL, max(5, min(11, k))))
            elif d < 3.9:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 7)
                marca = int(round((a + math.pi) / (math.pi / 4))) % 2 == 0 and abs(d - 3.45) < 0.5
                t.px(x, y, R(STEEL, 3) if marca else R(GRAFITO, 1))
    t.rect(6, 7, 7, 8, R(STEEL, 12)); t.px(7, 8, R(STEEL, 7)); t.px(6, 5, R(RED, 7))
    # manilla de tres radios a la derecha
    t.vline(12, 6, 10, R(STEEL, 10)); t.px(11, 8, R(STEEL, 9)); t.px(13, 8, R(STEEL, 9))
    t.px(12, 5, R(STEEL, 12)); t.px(12, 11, R(STEEL, 6)); t.px(12, 8, R(STEEL, 12))
    # teclado arriba a la derecha y su led
    for yy in (3, 4):
        for xx in (10, 12):
            t.px(xx, yy, R(STEEL, 10)); t.px(xx + 1, yy, R(STEEL, 5))
    t.px(5, 12, R(GREEN, 8)); t.px(6, 12, R(GREEN, 6))
    return t


def caja_lado(seed=1051):
    t = Tex()
    brushed(t, 2, 2, 13, 13, GRAFITO, 5, seed=seed)
    frame(t, STEEL, 7, seed=seed)
    # placas blindadas con remaches
    t.hline(2, 13, 7, R(GRAFITO, 2)); t.hline(2, 13, 8, R(GRAFITO, 8))
    for x in (4, 11):
        for y in (4, 11):
            rivet(t, x, y, STEEL, 9)
    panel_shadow(t)
    return t


def caja_top(seed=1052):
    t = Tex()
    brushed(t, 2, 2, 13, 13, GRAFITO, 5, seed=seed)
    frame(t, STEEL, 7, seed=seed)
    for x in (4, 11):
        for y in (4, 11):
            rivet(t, x, y, STEEL, 9)
    t.border(6, 6, 9, 9, R(GRAFITO, 2), R(GRAFITO, 8))
    panel_shadow(t)
    return t


def build_caja():
    fr = caja_frente()
    save(fr, 'caja_fuerte_frente')
    save(only_glow(fr, lambda x, y: y == 12 and x in (5, 6)), 'caja_fuerte_brillo')
    save(caja_lado(), 'caja_fuerte_lado')
    save(caja_top(), 'caja_fuerte_top')
    caras = {'north': 'caja_fuerte_frente', 'south': 'caja_fuerte_lado', 'east': 'caja_fuerte_lado',
             'west': 'caja_fuerte_lado', 'up': 'caja_fuerte_top', 'down': 'caja_fuerte_top', 'particle': 'caja_fuerte_lado'}
    framed_model('caja_fuerte', caras, overlays={'north': 'caja_fuerte_brillo'})
    blockstate('caja_fuerte', {'variants': girar('caja_fuerte', 'caja_fuerte')})
    item_model('caja_fuerte', {'parent': 'voltaje:block/caja_fuerte'})


# ====================================================================== puerta con código
def puerta_abajo(seed=1060):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, seed=seed, vertical=True)
    t.vline(0, 0, 15, R(STEEL, 9)); t.vline(15, 0, 15, R(STEEL, 3))
    t.hline(0, 15, 15, R(STEEL, 2))
    # panel hundido
    t.border(2, 1, 13, 13, R(STEEL, 3), R(STEEL, 9))
    # teclado numérico junto al tirador
    t.border(9, 2, 13, 8, R(STEEL, 1), R(STEEL, 8))
    t.rect(10, 3, 12, 7, R(NAVY, 2))
    for yy in (4, 5, 6, 7):
        for xx in (10, 11, 12):
            if yy == 4:
                t.px(xx, 3, R(CYAN, 6))
            t.px(xx, yy, R(STEEL, 9 if (xx + yy) % 2 else 7))
    t.px(12, 3, R(GREEN, 8))
    # tirador
    t.vline(12, 10, 12, R(STEEL, 11)); t.px(11, 10, R(STEEL, 8)); t.px(11, 12, R(STEEL, 8))
    # franja de peligro abajo
    for x in range(1, 15):
        t.px(x, 14, R(HAZ, 5) if (x // 2) % 2 == 0 else R(STEEL, 2))
    return t


def puerta_arriba(seed=1061):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, seed=seed, vertical=True)
    t.vline(0, 0, 15, R(STEEL, 9)); t.vline(15, 0, 15, R(STEEL, 3))
    t.hline(0, 15, 0, R(STEEL, 10))
    # ventanilla de cristal oscuro con barrotes
    t.border(3, 3, 12, 11, R(STEEL, 2), R(STEEL, 10))
    for y in range(4, 11):
        for x in range(4, 12):
            t.px(x, y, R(GLASS, 3 + (1 if x + y < 12 else 0)))
    t.px(5, 5, R(GLASS, 9)); t.px(6, 4, R(GLASS, 8))
    for x in (6, 9):
        t.vline(x, 4, 10, R(STEEL, 9))
    t.border(2, 13, 13, 15, R(STEEL, 3), R(STEEL, 9))
    return t


PUERTA_ITEM = ["....ssssssss....",
               "....sSSSSSSs....",
               "....sSddddSs....",
               "....sSdkkdSs....",
               "....sSdkkdSs....",
               "....sSddddSs....",
               "....sSSSSSSs....",
               "....sSSSSSSs....",
               "....sSScbcSs....",
               "....sSSbcbHs....",
               "....sSScbcHs....",
               "....sSSSSSSs....",
               "....sSSSSSSs....",
               "....sSSSSSSs....",
               "....syysyyss....",
               "....ssssssss...."]


def build_puerta():
    save(puerta_abajo(), 'puerta_codigo_abajo')
    save(puerta_arriba(), 'puerta_codigo_arriba')
    tx = {'bottom': 'voltaje:block/puerta_codigo_abajo', 'top': 'voltaje:block/puerta_codigo_arriba'}
    partes = ['bottom_left', 'bottom_left_open', 'bottom_right', 'bottom_right_open',
              'top_left', 'top_left_open', 'top_right', 'top_right_open']
    for p in partes:
        model(f'puerta_codigo_{p}', {'parent': f'minecraft:block/door_{p}', 'render_type': 'minecraft:cutout',
                                     'textures': dict(tx)})
    # tabla de giros de la puerta de vanilla
    cerrada = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    var = {}
    for f, base in cerrada.items():
        for half, mitad in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for abierta in (False, True):
                    y = base
                    if abierta:
                        y = (base + (90 if hinge == 'left' else 270)) % 360
                    v = {'model': f'voltaje:block/puerta_codigo_{mitad}_{hinge}{"_open" if abierta else ""}'}
                    if y: v['y'] = y
                    var[f'facing={f},half={half},hinge={hinge},open={"true" if abierta else "false"}'] = v
    blockstate('puerta_codigo', {'variants': var})
    pal = dict(PAL)
    pal.update({'s': R(STEEL, 3), 'S': R(STEEL, 7), 'd': R(STEEL, 2), 'k': R(GLASS, 4), 'c': R(STEEL, 10),
                'b': R(CYAN, 7), 'H': R(STEEL, 11), 'y': R(HAZ, 5)})
    save(icono(PUERTA_ITEM, pal), 'puerta_codigo', 'item')
    item_model('puerta_codigo', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/puerta_codigo'}})


# ====================================================================== mesa holográfica
def mesa_lado(on, fr=0, seed=1070):
    t = Tex()
    brushed(t, 0, 4, 15, 15, STEEL, 5, seed=seed)
    # rejillas de ventilación y una franja de luz azul
    for x in range(3, 13):
        t.px(x, 7, R(STEEL, 1)); t.px(x, 8, R(STEEL, 8))
    for x in range(2, 14):
        lit = on and (x + fr) % 6 < 2
        t.px(x, 11, R(CYAN, 9 if lit else 6) if on else R(CYAN, 2))
    t.px(3, 13, R(STEEL, 10)); t.px(12, 13, R(STEEL, 10))
    t.hline(0, 15, 4, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 2))
    return t


def mesa_top(on, fr=0, seed=1071):
    t = Tex()
    t.rect(0, 0, 15, 15, R(NAVY, 1))
    # cristal oscuro con una cuadrícula y anillos de proyección
    for y in range(1, 15):
        for x in range(1, 15):
            if x % 3 == 0 or y % 3 == 0:
                t.px(x, y, R(CYAN, 3 if on else 1))
            d = dist(x, y)
            if on and abs(d - ((fr % 6) + 1.5)) < 0.5:
                t.px(x, y, R(CYAN, 8))
    t.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 3))
    return t


def mesa_lente(on):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(CYAN, 10 - int(d * 1.4)) if on else R(GLASS, 5 - int(d * 0.5)))
    return t


def uv_auto(f, t, cara):
    dx, dy, dz = (t[i] - f[i] for i in range(3))
    w, h = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}[cara]
    return [0, 0, min(16, w), min(16, h)]


def build_mesa():
    n = 6
    lados = [mesa_lado(True, f) for f in range(n)]
    tops = [mesa_top(True, f) for f in range(n)]
    save(mesa_lado(False), 'mesa_holografica_lado')
    save(strip(lados), 'mesa_holografica_lado_on', anim={'frametime': 3})
    save(mesa_top(False), 'mesa_holografica_top')
    save(strip(tops), 'mesa_holografica_top_on', anim={'frametime': 3})
    save(mesa_lente(False), 'mesa_holografica_lente')
    save(mesa_lente(True), 'mesa_holografica_lente_on')
    save(fondo(1072), 'mesa_holografica_fondo')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'lado': V('mesa_holografica_lado' + s), 'top': V('mesa_holografica_top' + s),
              'fondo': V('mesa_holografica_fondo'), 'lente': V('mesa_holografica_lente' + s), 'marco': V('marco'),
              'particle': V('mesa_holografica_lado')}
        lado_uv = [1, 5, 15, 15]
        els = [box((1, 1, 1), (15, 11, 15), {
            'north': fc('#lado', uv=lado_uv), 'south': fc('#lado', uv=lado_uv), 'east': fc('#lado', uv=lado_uv),
            'west': fc('#lado', uv=lado_uv), 'up': fc('#top', uv=[1, 1, 15, 15], glow=on),
            'down': fc('#fondo', 'down', uv=[1, 1, 15, 15])})]
        # patas y marco de acero
        piezas = [((x0, 0, z0), (x0 + 2, 12, z0 + 2)) for x0 in (0, 14) for z0 in (0, 14)]
        for y0 in (0, 10):
            piezas += [((2, y0, 0), (14, y0 + 2, 2)), ((2, y0, 14), (14, y0 + 2, 16)),
                       ((0, y0, 2), (2, y0 + 2, 14)), ((14, y0, 2), (16, y0 + 2, 14))]
        for f, t_ in piezas:
            els.append(box(f, t_, {fa: fc('#marco', 'down' if fa == 'down' and f[1] == 0 else None, uv=uv_auto(f, t_, fa))
                                   for fa in FACES}))
        # lente del proyector
        els.append(box((6.5, 11, 6.5), (9.5, 12.5, 9.5), {
            'up': fc('#lente', uv=[6, 6, 10, 10], glow=on), 'north': fc('#lente', uv=[6, 7, 10, 9], glow=on),
            'south': fc('#lente', uv=[6, 7, 10, 9], glow=on), 'east': fc('#lente', uv=[6, 7, 10, 9], glow=on),
            'west': fc('#lente', uv=[6, 7, 10, 9], glow=on)}))
        model('mesa_holografica' + s, block_model(tx, els, render_type='minecraft:cutout'))
    blockstate('mesa_holografica', {'variants': {'activa=false': {'model': 'voltaje:block/mesa_holografica'},
                                                 'activa=true': {'model': 'voltaje:block/mesa_holografica_on'}}})
    item_model('mesa_holografica', {'parent': 'voltaje:block/mesa_holografica'})


# ====================================================================== objetos
TABLETA = ["................",
           "..dddddddddddd..",
           ".dSSSSSSSSSSSSd.",
           ".dSkkkkkkkkkkSd.",
           ".dSkCCCCkkookSd.",
           ".dSkkkkkkkkkkSd.",
           ".dSkGGGGGGkkkSd.",
           ".dSkkkkkkkkkkSd.",
           ".dSkCCkkkkkkkSd.",
           ".dSkkkkkkkkkkSd.",
           ".dSkRRRkkkkkkSd.",
           ".dSkkkkkkkkkkSd.",
           ".dSSSSSSSSSSSSd.",
           ".dSSSSSbbSSSSSd.",
           "..dddddddddddd..",
           "................"]

COMEDERO = ["................",
            "................",
            "...dddddddddd...",
            "..dSSSSSSSSSSd..",
            "..dSkkkkkkkkSd..",
            "..dSkkkklkkkSd..",
            "..dSkkeRlRkkSd..",
            "..dSkkRRRRkkSd..",
            "..dSkkRRRRkkSd..",
            "..dSkkRRRRkkSd..",
            "..dSkkkRRkkkSd..",
            "..dSkkkkkkkkSd..",
            "...dddddddddd...",
            "...b.b.b.b.b....",
            "...b.b.b.b.b....",
            "................"]


def build_items():
    pal = dict(PAL)
    pal.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 'k': R(NAVY, 2), 'C': R(CYAN, 9), 'o': R(COPPER, 8),
                'G': R(GREEN, 7), 'R': R(RED, 6), 'b': R(STEEL, 10)})
    save(icono(TABLETA, pal), 'tableta', 'item')
    pal_c = dict(PAL)
    pal_c.update({'d': R(STEEL, 2), 'S': R(STEEL, 7), 'k': R(NAVY, 2), 'R': R(RED, 6), 'e': R(RED, 9),
                  'l': R(GREEN, 7), 'b': R(BRASS, 8)})
    save(icono(COMEDERO, pal_c), 'modulo_comedero', 'item')
    for nombre in ('tableta', 'modulo_comedero'):
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{nombre}'}})


def build():
    build_pescador(); build_desencantador(); build_comerciante(); build_iluminador(); build_puertos(); build_caja()
    build_puerta(); build_mesa(); build_items()


if __name__ == '__main__':
    build()
    print(len(WRITTEN), 'texturas')

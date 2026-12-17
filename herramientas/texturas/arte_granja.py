"""Texturas y modelos de la v0.9.0: granjas, excavadora, tubos de objetos, antena de objetos y molino.
Mismo estilo que el resto: marco de acero con vigas, paneles hundidos, brillos y animaciones.
    python3 arte_granja.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille
import json, os

BS = os.path.join(OUT, 'blockstates')
LADOS = ('north', 'south', 'east', 'west')
WOOD = ramp('#24150a', '#3a2412', '#55361b', '#704923', '#8c5d2d', '#a8743a', '#c28e4e', '#d8a866')
LEAF = GREEN
PINK = ramp('#2a0812', '#4d0f22', '#781a37', '#a3264d', '#cc3866', '#e85585', '#f77fa5', '#ffacc6', '#ffd6e4')
WOOL = ramp('#6d6a66', '#8b8884', '#a7a49f', '#c2bfba', '#d8d6d1', '#e9e7e3', '#f6f5f2', '#ffffff')


def blockstate(name, data):
    json.dump(data, open(f'{BS}/{name}.json', 'w'), indent=2)


def led(t, x, y, col, on):
    t.px(x, y, R(col, 9) if on else R(col, 2))
    t.px(x + 1, y, R(col, 7) if on else R(col, 1))


def maquina(nombre, lado, lado_on, top, top_on, bottom, glow_lado=None, glow_top=None, anim=None):
    """Guarda texturas y modelos <nombre> / <nombre>_on y su blockstate activa=false/true."""
    save(lado, nombre + '_lado'); save(top, nombre + '_top'); save(bottom, nombre + '_bottom')
    save(lado_on, nombre + '_lado_on', anim=anim); save(top_on, nombre + '_top_on', anim=anim)
    ov = {}
    if glow_lado is not None:
        save(glow_lado, nombre + '_lado_brillo', anim=anim)
        ov.update({f: nombre + '_lado_brillo' for f in LADOS})
    if glow_top is not None:
        save(glow_top, nombre + '_top_brillo', anim=anim)
        ov['up'] = nombre + '_top_brillo'
    for on in (False, True):
        s = '_on' if on else ''
        caras = {f: nombre + '_lado' + s for f in LADOS}
        caras['up'] = nombre + '_top' + s; caras['down'] = nombre + '_bottom'; caras['particle'] = nombre + '_lado'
        framed_model(nombre + s, caras, overlays=ov if on and ov else None)
    blockstate(nombre, {'variants': {'activa=false': {'model': f'voltaje:block/{nombre}'},
                                     'activa=true': {'model': f'voltaje:block/{nombre}_on'}}})
    item_model(nombre, {'parent': f'voltaje:block/{nombre}'})


def fondo(seed, base=4):
    b = base_panel(STEEL, base, seed); panel_shadow(b); return b

# ------------------------------------------------------------ cosechadora
def cose_lado(on, fr=0, seed=70):
    t = base_panel(STEEL, 5, seed)
    # ventana con el molinete (listones que bajan girando)
    t.border(3, 3, 12, 10, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 10):
        ph = (y - 4 + fr) % 3
        for x in range(4, 12):
            if ph == 0:
                t.px(x, y, R(BRASS, 7 + round(cylx(x, 4, 11, amp=1.5))))
            elif ph == 1:
                t.px(x, y, R(BRASS, 4))
            else:
                t.px(x, y, R(LEAF, 3) if on else R(STEEL, 2))
    t.vline(7, 4, 9, R(STEEL, 4)); t.vline(8, 4, 9, R(STEEL, 6))
    # espiga de trigo
    for (x, y) in ((4, 11), (5, 12), (4, 13), (6, 11)):
        t.px(x, y, R(HAZ, 5))
    t.px(5, 11, R(HAZ, 6)); t.vline(5, 12, 13, R(LEAF, 4))
    t.hline(8, 10, 12, R(LEAF, 5 if on else 3))
    led(t, 11, 12, LEAF, on)
    panel_shadow(t)
    return t


def cose_top(on, seed=71):
    t = base_panel(STEEL, 5, seed)
    round_grille(t, rr=5.0, rim=LEAF, seed=seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 1.8:
                t.px(x, y, R(LEAF, 9 if on else 3))
            elif d < 2.6:
                t.px(x, y, R(LEAF, 6 if on else 2))
    panel_shadow(t)
    return t


def build_cosechadora():
    fr = [cose_lado(True, f) for f in range(3)]
    luz = lambda x, y: (11 <= x <= 12 and y == 12) or (8 <= x <= 10 and y == 12)
    top_on = cose_top(True)
    maquina('cosechadora', cose_lado(False), strip(fr), cose_top(False), strip([top_on] * 3), fondo(72),
            glow_lado=anim_glow(fr, luz),
            glow_top=strip([only_glow(top_on, lambda x, y: math.hypot(x + 0.5 - 8, y + 0.5 - 8) < 2.6)] * 3),
            anim={'frametime': 4})

# ------------------------------------------------------------ acelerador de cultivos
def acel_top(on, fr=0, seed=73):
    t = base_panel(STEEL, 4, seed)
    for cy in (4, 8, 12):
        for cx in (4, 8, 12):
            k = math.sin(fr * 0.8 + cx * 0.3 + cy * 0.2) * 0.5 + 0.5
            for (x, y) in ((cx - 1, cy - 1), (cx, cy - 1), (cx - 1, cy), (cx, cy)):
                if on:
                    t.px(x, y, R(PURPLE, 7 + round(k * 3) + (1 if (x, y) == (cx - 1, cy - 1) else 0)))
                else:
                    t.px(x, y, R(PURPLE, 2 + (1 if (x, y) == (cx - 1, cy - 1) else 0)))
            t.px(cx + 1, cy, R(STEEL, 2)); t.px(cx, cy + 1, R(STEEL, 2))
    panel_shadow(t)
    return t


def acel_lado(on, fr=0, seed=74):
    t = base_panel(STEEL, 5, seed)
    vents(t, 3, 3, 12, 7, STEEL, 6)
    # hoja
    for (x, y) in ((6, 11), (7, 10), (8, 10), (9, 10), (7, 11), (8, 11), (9, 11), (10, 9), (8, 12), (9, 12)):
        t.px(x, y, R(LEAF, 6 if on else 4))
    t.px(5, 12, R(LEAF, 3)); t.px(6, 12, R(LEAF, 3))
    for x in range(3, 13):
        k = math.sin(fr * 0.8 + x * 0.5) * 0.5 + 0.5
        t.px(x, 8, R(PURPLE, 7 + round(k * 2)) if on else R(PURPLE, 2))
    panel_shadow(t)
    return t


def build_acelerador():
    n = 8
    tops = [acel_top(True, f) for f in range(n)]; lados = [acel_lado(True, f) for f in range(n)]
    lmask = lambda x, y: (3 <= x <= 12 and y == 8)
    tmask = lambda x, y: any(abs(x + 0.5 - cx) <= 1 and abs(y + 0.5 - cy) <= 1 for cx in (4, 8, 12) for cy in (4, 8, 12))
    maquina('acelerador_cultivos', acel_lado(False), strip(lados), acel_top(False), strip(tops), fondo(75),
            glow_lado=anim_glow(lados, lmask), glow_top=anim_glow(tops, tmask), anim={'frametime': 3, 'interpolate': True})

# ------------------------------------------------------------ criadora
CORAZON = [(5, 3), (6, 3), (9, 3), (10, 3), (4, 4), (5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (10, 4), (11, 4),
           (4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5), (11, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6),
           (6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8)]


def cria_lado(on, fr=0, seed=76):
    t = base_panel(STEEL, 5, seed)
    pulso = math.sin(fr * math.pi / 4) * 0.5 + 0.5
    for (x, y) in CORAZON:
        if on:
            t.px(x, y, R(PINK, 6 + round(pulso * 2) + (1 if (x, y) in ((5, 4), (5, 3)) else 0)))
        else:
            t.px(x, y, R(PINK, 2 + (1 if (x, y) in ((5, 4), (5, 3)) else 0)))
    # comedero con paja
    t.border(3, 10, 12, 13, R(WOOD, 6), R(WOOD, 2))
    for x in range(4, 12):
        t.px(x, 11, R(HAZ, 5 + (1 if h2(x, 11, seed) > 0.5 else 0)))
        t.px(x, 12, R(HAZ, 3 + (1 if h2(x, 12, seed) > 0.6 else 0)))
    panel_shadow(t)
    return t


def cria_top(seed=77):
    t = base_panel(STEEL, 5, seed)
    bevel(t, 3, 3, 12, 12, BRASS, 5, up=2, down=-3, brush=True, seed=seed)
    t.hline(5, 10, 7, R(BRASS, 2)); t.hline(5, 10, 8, R(BRASS, 8))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)): t.px(x, y, R(STEEL, 10))
    panel_shadow(t)
    return t


def build_criadora():
    n = 8
    lados = [cria_lado(True, f) for f in range(n)]
    corazon = lambda x, y: (x, y) in CORAZON
    top = cria_top()
    maquina('criadora', cria_lado(False), strip(lados), top, strip([top] * n), fondo(78),
            glow_lado=anim_glow(lados, corazon), anim={'frametime': 3, 'interpolate': True})

# ------------------------------------------------------------ esquiladora y ordeñadora
def esq_lado(on, fr=0, seed=79):
    t = base_panel(STEEL, 5, seed)
    # panel de lana
    for y in range(3, 13):
        for x in range(3, 13):
            t.px(x, y, R(WOOL, 5 + (1 if (x + y * 2) % 5 == 0 else 0)))
    t.border(3, 3, 12, 12, R(STEEL, 3), R(STEEL, 8))
    # tijeras: dos hojas que se cruzan y se abren y cierran
    ab = 1 if (on and fr % 4 >= 2) else 0
    for i in range(5):
        y = 4 + i
        for (x, k) in ((5 - ab + i, 4), (10 + ab - i, 6)):
            t.px(x, y, R(STEEL, k + 4 - i // 2)); t.px(x + (1 if k == 4 else -1), y, R(STEEL, k))
    t.px(7, 8, R(BRASS, 8)); t.px(8, 8, R(BRASS, 6))
    for (x, y) in ((6, 9), (5, 10), (4, 11), (5, 11), (9, 9), (10, 10), (11, 11), (10, 11)):
        t.px(x, y, R(RED, 5 + (1 if x < 8 else 0)))
    led(t, 11, 13, CYAN, on)
    panel_shadow(t)
    return t


def esq_top(on, seed=80):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 3.2:
                t.px(x, y, R(WOOL, 6 + round(lt)) if on else R(STEEL, 2))
            elif d < 4.6:
                t.px(x, y, R(STEEL, 8 + round(lt * 2)))
            elif d < 5.3:
                t.px(x, y, R(STEEL, 3))
    panel_shadow(t)
    return t


def build_esquiladora():
    n = 4
    lados = [esq_lado(True, f) for f in range(n)]
    maquina('esquiladora', esq_lado(False), strip(lados), esq_top(False), strip([esq_top(True)] * n), fondo(81),
            glow_lado=anim_glow(lados, lambda x, y: 11 <= x <= 12 and y == 13), anim={'frametime': 4})

# ------------------------------------------------------------ taladora
def sierra(t, cx, cy, rr, fr, on):
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            d = math.hypot(dx, dy)
            ang = math.atan2(dy, dx) + fr * (math.pi / 8)
            diente = (math.degrees(ang) % 45) < 22
            lt = (-dx - dy) / 8
            if d < 1.4:
                t.px(x, y, R(STEEL, 3))
            elif d < rr - 1.2:
                t.px(x, y, R(STEEL, 8 + round(lt * 2) + (1 if int(d * 2) % 3 == 0 else 0)))
            elif d < rr and diente:
                t.px(x, y, R(STEEL, 11 if on else 9))


def tala_lado(on, fr=0, seed=82):
    t = base_panel(STEEL, 5, seed)
    # tronco atravesado abajo
    for x in range(2, 14):
        t.px(x, 11, R(WOOD, 6)); t.px(x, 12, R(WOOD, 4 + (1 if x % 3 == 0 else 0))); t.px(x, 13, R(WOOD, 2))
    t.border(3, 2, 12, 10, R(STEEL, 1), R(STEEL, 8))
    t.rect(4, 3, 11, 9, R(STEEL, 2))
    sierra(t, 8, 6.5, 4.0, fr, on)
    t.border(3, 2, 12, 10, R(STEEL, 1), R(STEEL, 8))
    t.px(12, 11, R(HAZ, 6) if on else R(HAZ, 2))
    panel_shadow(t)
    return t


def tala_top(seed=83):
    t = base_panel(STEEL, 5, seed)
    recess(t, 4, 4, 11, 11, WOOD, 3)
    # brote
    for (x, y) in ((7, 9), (7, 8), (8, 8), (7, 7), (6, 6), (6, 7), (8, 6), (9, 6), (9, 7), (7, 5), (8, 5)):
        t.px(x, y, R(LEAF, 5 + (1 if y < 7 else 0)))
    t.px(7, 10, R(WOOD, 5))
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)): t.px(x, y, R(STEEL, 10))
    panel_shadow(t)
    return t


def build_taladora():
    n = 4
    lados = [tala_lado(True, f) for f in range(n)]
    top = tala_top()
    maquina('taladora', tala_lado(False), strip(lados), top, strip([top] * n), fondo(84),
            glow_lado=anim_glow(lados, lambda x, y: (x, y) == (12, 11)), anim={'frametime': 2})

# ------------------------------------------------------------ excavadora
def exc_lado(on, fr=0, seed=85):
    t = base_panel(STEEL, 5, seed)
    hazard_band(t, 2, 2, 13, 3, off=fr if on else 0)
    hazard_band(t, 2, 12, 13, 13, off=fr if on else 0)
    t.border(4, 5, 11, 10, R(STEEL, 1), R(STEEL, 8))
    for y in range(6, 10):
        for x in range(5, 11):
            ph = (x + y + (fr if on else 0)) % 4
            t.px(x, y, R(FIRE if on else STEEL, (7 if ph < 2 else 4) if on else (6 if ph < 2 else 3)))
    panel_shadow(t)
    return t


def exc_top(seed=86):
    t = base_panel(STEEL, 5, seed)
    vents(t, 3, 3, 12, 12, STEEL, 6, gap=3)
    panel_shadow(t)
    return t


def exc_bottom(on, fr=0, seed=87):
    t = base_panel(STEEL, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            dx, dy = x + 0.5 - 8, y + 0.5 - 8
            d = math.hypot(dx, dy)
            ang = (math.degrees(math.atan2(dy, dx)) + fr * 30) % 90
            if d < 5.5:
                if ang < 30:
                    t.px(x, y, R(FIRE, 8 - round(d / 2)) if on else R(STEEL, 9 - round(d / 2)))
                else:
                    t.px(x, y, R(STEEL, 3 + round(d / 3)))
    t.px(7, 7, R(STEEL, 11)); t.px(8, 8, R(STEEL, 6))
    panel_shadow(t)
    return t


def build_excavadora():
    n = 4
    lados = [exc_lado(True, f) for f in range(n)]
    save(exc_lado(False), 'excavadora_lado'); save(strip(lados), 'excavadora_lado_on', anim={'frametime': 3})
    save(anim_glow(lados, lambda x, y: 5 <= x <= 10 and 6 <= y <= 9), 'excavadora_lado_brillo', anim={'frametime': 3})
    save(exc_top(), 'excavadora_top')
    save(exc_bottom(False), 'excavadora_bottom')
    bots = [exc_bottom(True, f) for f in range(n)]
    save(strip(bots), 'excavadora_bottom_on', anim={'frametime': 3})
    for on in (False, True):
        s = '_on' if on else ''
        caras = {f: 'excavadora_lado' + s for f in LADOS}
        caras.update({'up': 'excavadora_top', 'down': 'excavadora_bottom' + s, 'particle': 'excavadora_lado'})
        framed_model('excavadora' + s, caras, overlays={f: 'excavadora_lado_brillo' for f in LADOS} if on else None)
    blockstate('excavadora', {'variants': {'activa=false': {'model': 'voltaje:block/excavadora'},
                                           'activa=true': {'model': 'voltaje:block/excavadora_on'}}})
    item_model('excavadora', {'parent': 'voltaje:block/excavadora'})

# ------------------------------------------------------------ tubos de objetos
TUBOS = {
    'tubo_objetos': (COPPER, 6),
    'tubo_objetos_oro': (GOLD, 5),
    'tubo_objetos_super': (CYAN, 5),
    'tubo_filtro': (PURPLE, 6),
}
# Tubo fino de 4x4 (6..10), liso en los tramos rectos; la caja de unión (6x6) solo sale en cruces, giros y finales.
SECCION = {6: -1, 7: 2, 8: 2, 9: -1}   # simétrico: así no se ve en zigzag al girar las piezas


def tubo_tex(r, base, fr=None):
    """Tubo liso a lo largo (las uniones solo se ven en cruces, giros y finales)."""
    t = Tex()
    for x in range(16):
        for y in range(16):
            k = SECCION.get(y, 0)
            if fr is not None and y in (7, 8):
                w = math.sin((x - fr * 2) * 2 * math.pi / 8) * 0.5 + 0.5
                t.px(x, y, R(r, 6 + round(w * 4) + (1 if y == 7 else 0)))
                continue
            t.px(x, y, R(r, base + k))
    return t


def tubo_fin(r, base):
    """Abrazadera de 6x6 (5..10) con el agujero del tubo en medio."""
    t = Tex(); t.rect(0, 0, 15, 15, R(STEEL, 6))
    for y in range(5, 11):
        for x in range(5, 11):
            borde = x in (5, 10) or y in (5, 10)
            if borde:
                lt = 2 if (x == 5 or y == 5) else -1
                t.px(x, y, R(STEEL, 7 + lt))
            elif x in (6, 9) or y in (6, 9):
                t.px(x, y, R(r, base + (1 if (x == 6 or y == 6) else -2)))
            else:
                t.px(x, y, R(STEEL, 1))
    for (x, y) in ((5, 5), (10, 5), (5, 10), (10, 10)):
        t.px(x, y, R(STEEL, 10))
    # canto de la abrazadera (para los lados de 1 px)
    for x in range(16):
        t.px(x, 0, R(STEEL, 9)); t.px(x, 1, R(STEEL, 6))
    return t


def tubo_nucleo(r, base, filtro=False):
    """Caja de unión: acero con esquinas del color del tubo y un remache."""
    t = Tex(); t.rect(0, 0, 15, 15, R(STEEL, 6))
    for y in range(5, 11):
        for x in range(5, 11):
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 6
            c = R(STEEL, 7 + round(lt * 2))
            if (x in (5, 10)) and (y in (5, 10)):
                c = R(r, base + 2)
            elif x in (5, 10) or y in (5, 10):
                c = R(r, base + (1 if (x == 5 or y == 5) else -2))
            if filtro and 6 <= x <= 9 and 6 <= y <= 9:
                c = R(STEEL, 9) if (x + y) % 2 == 0 else R(PURPLE, 3)
            t.px(x, y, c)
    if not filtro:
        t.px(7, 7, R(STEEL, 11)); t.px(8, 8, R(STEEL, 3)); t.px(8, 7, R(STEEL, 8)); t.px(7, 8, R(STEEL, 6))
    return t


def tubo_saca():
    """Boca de extracción azul (8x8) que se pega al inventario."""
    t = Tex(); t.rect(0, 0, 15, 15, R(STEEL, 5))
    for y in range(4, 12):
        for x in range(4, 12):
            borde = x in (4, 11) or y in (4, 11)
            if borde:
                t.px(x, y, R(BLUE, 8 if (x == 4 or y == 4) else 4))
            elif x in (5, 10) or y in (5, 10):
                t.px(x, y, R(STEEL, 9 if (x == 5 or y == 5) else 4))
            else:
                d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
                t.px(x, y, R(STEEL, 1) if d < 1.6 else R(BLUE, 2 + (1 if (x + y) % 2 else 0)))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t.px(x, y, R(STEEL, 11))
    for x in range(16):
        t.px(x, 0, R(BLUE, 7)); t.px(x, 1, R(BLUE, 4))
    return t


OPUESTA = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'down', 'down': 'up'}
SI = 'conecta|saca'


def no_recto():
    """Condición del núcleo: cualquier cosa que no sea un tramo recto (dos caras opuestas y nada más)."""
    c = [{d: SI, OPUESTA[d]: 'nada'} for d in OPUESTA]          # final de tubo o giro
    c += [{'north': SI, 'east': SI}, {'north': SI, 'up': SI}, {'east': SI, 'up': SI}]  # cruces
    c.append({d: 'nada' for d in OPUESTA})                      # tubo suelto
    return {'OR': c}


def tubo_modelos(n, glow=None):
    tex = {'particle': V(n + '_nucleo'), 'tubo': V(n), 'nucleo': V(n + '_nucleo'), 'saca': V('tubo_saca')}
    rt = None
    if glow:
        tex['g'] = V(glow); rt = 'minecraft:cutout'

    def lados(tx, uv, g=False):
        return {'east': fc(tx, uv=uv, glow=g), 'west': fc(tx, uv=uv, glow=g),
                'up': fc(tx, uv=uv, rot=90, glow=g), 'down': fc(tx, uv=uv, rot=90, glow=g)}
    # brazo: del borde del bloque al centro, así dos brazos opuestos forman un tubo liso
    brazo = [box((6, 6, 0), (10, 10, 8), dict(lados('#tubo', [0, 6, 8, 10]), north=fc('#tubo', 'north', uv=[6, 6, 10, 10])))]
    if glow:
        brazo.append(box((6, 6, 0), (10, 10, 8), lados('#g', [0, 6, 8, 10], True)))
    nucleo = [box((5, 5, 5), (11, 11, 11), {f: fc('#nucleo', uv=[5, 5, 11, 11]) for f in FACES})]
    saca = [box((6, 6, 2), (10, 10, 8), lados('#tubo', [0, 6, 6, 10]))]
    if glow:
        saca.append(box((6, 6, 2), (10, 10, 8), lados('#g', [0, 6, 6, 10], True)))
    saca.append(box((4, 4, 0), (12, 12, 2), {'north': fc('#saca', 'north', uv=[4, 4, 12, 12]), 'south': fc('#saca', uv=[4, 4, 12, 12]),
                                             'east': fc('#saca', uv=[0, 0, 2, 2]), 'west': fc('#saca', uv=[0, 0, 2, 2]),
                                             'up': fc('#saca', uv=[0, 0, 8, 2]), 'down': fc('#saca', uv=[0, 0, 8, 2])}))
    model(n + '_brazo', block_model(tex, brazo, render_type=rt))
    model(n + '_nucleo', block_model(tex, nucleo))
    model(n + '_saca', block_model(tex, saca, render_type=rt))
    # el tubo con filtro enseña siempre su caja (es donde va el filtro)
    mp = [{'apply': {'model': f'voltaje:block/{n}_nucleo'}} if n == 'tubo_filtro' else
          {'when': no_recto(), 'apply': {'model': f'voltaje:block/{n}_nucleo'}}]
    rots = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    for d, r in rots.items():
        mp.append({'when': {d: 'conecta'}, 'apply': dict({'model': f'voltaje:block/{n}_brazo'}, **r)})
        mp.append({'when': {d: 'saca'}, 'apply': dict({'model': f'voltaje:block/{n}_saca'}, **r)})
    blockstate(n, {'multipart': mp})
    # objeto: tramo recto liso con la caja de unión en medio
    it = [box((6, 6, 0), (10, 10, 16), dict(lados('#tubo', [0, 6, 16, 10]), north=fc('#tubo', uv=[6, 6, 10, 10]),
                                             south=fc('#tubo', uv=[6, 6, 10, 10])))]
    it.append(box((5, 5, 5), (11, 11, 11), {f: fc('#nucleo', uv=[5, 5, 11, 11]) for f in FACES}))
    if glow:
        it.append(box((6, 6, 0), (10, 10, 16), lados('#g', [0, 6, 16, 10], True)))
    item_model(n, block_model(tex, it, render_type=rt, display={'gui': {'rotation': [30, 45, 0], 'scale': [0.9, 0.9, 0.9]}}))


def build_tubos():
    save(tubo_saca(), 'tubo_saca')
    for n, (r, b) in TUBOS.items():
        if n == 'tubo_objetos_super':
            k = 8
            save(strip([tubo_tex(STEEL, 7, f) for f in range(k)]), n, anim={'frametime': 1, 'interpolate': True})
            glow = strip([only_glow(tubo_tex(STEEL, 7, f), lambda x, y: y in (7, 8)) for f in range(k)])
            save(glow, n + '_brillo', anim={'frametime': 1, 'interpolate': True})
            save(tubo_nucleo(r, b), n + '_nucleo')
            tubo_modelos(n, glow=n + '_brillo')
        else:
            save(tubo_tex(r, b), n); save(tubo_nucleo(r, b, filtro=(n == 'tubo_filtro')), n + '_nucleo')
            tubo_modelos(n)


# ------------------------------------------------------------ antena de objetos
def ao_base_lado(acc, seed=90):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, seed=seed)
    # la base mide 6 de alto: filas 10..15
    t.hline(0, 15, 10, R(STEEL, 10)); t.hline(0, 15, 15, R(STEEL, 3))
    t.hline(0, 15, 12, R(acc, 6)); t.hline(0, 15, 13, R(acc, 3))
    for x in (1, 14): t.vline(x, 11, 14, R(STEEL, 9))
    # puerto de objetos
    t.border(5, 11, 10, 14, R(STEEL, 2), R(STEEL, 8)); t.rect(6, 12, 9, 13, R(STEEL, 1))
    return t


def ao_base_top(acc, seed=91):
    t = Tex(); brushed(t, 0, 0, 15, 15, STEEL, 6, seed=seed)
    t.border(1, 1, 14, 14, R(STEEL, 9), R(STEEL, 4))
    t.border(3, 3, 12, 12, R(acc, 3), R(acc, 6))
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)): t.px(x, y, R(STEEL, 11))
    return t


def ao_mastil(acc):
    t = Tex()
    for x in range(16):
        c = round(cylx(x % 4 + 6, 6, 9, amp=2.2))
        for y in range(16):
            t.px(x, y, R(STEEL, 7 + c))
        for y in (7, 8):
            t.px(x, y, R(acc, 6 + c))
    return t


def ao_plato_top(acc, seed=92):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 12
            ang = math.degrees(math.atan2(y + 0.5 - 8, x + 0.5 - 8)) % 60
            k = 6 + round(lt * 2) + (1 if ang < 6 else 0)
            t.px(x, y, R(STEEL, k) if d < 3.5 or d > 4.4 else R(acc, 6 + round(lt * 2)))
    return t


def ao_plato_lado(acc):
    t = Tex()
    for x in range(16):
        c = round(cylx(x, 0, 15, amp=1.6))
        t.px(x, 13, R(STEEL, 9 + c)); t.px(x, 14, R(acc, 6 + c)); t.px(x, 15, R(STEEL, 4 + c))
        for y in range(13): t.px(x, y, R(STEEL, 6 + c))
    return t


def luz(col, fr, n):
    t = Tex(); on = fr < n // 2
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            t.px(x, y, R(col, (9 if on else 4) - round(d / 3)))
    return t


def build_antena_objetos():
    for em, acc in ((True, AMBER), (False, CYAN)):
        n = 'antena_objetos_' + ('emisora' if em else 'receptora')
        save(ao_base_lado(acc), n + '_base'); save(ao_base_top(acc), n + '_base_top'); save(ao_mastil(acc), n + '_mastil')
        save(ao_plato_top(acc), n + '_plato'); save(ao_plato_lado(acc), n + '_plato_lado')
        save(strip([luz(acc, f, 8) for f in range(8)]), n + '_luz', anim={'frametime': 4 if em else 6, 'interpolate': True})
        tex = {'particle': V(n + '_base_top'), 'base': V(n + '_base'), 'btop': V(n + '_base_top'), 'mastil': V(n + '_mastil'),
               'plato': V(n + '_plato'), 'plado': V(n + '_plato_lado'), 'luz': V(n + '_luz')}
        els = []
        els.append(box((1, 0, 1), (15, 6, 15), {**{f: fc('#base', uv=[1, 10, 15, 16]) for f in LADOS},
                                               'up': fc('#btop', uv=[1, 1, 15, 15]), 'down': fc('#btop', 'down', uv=[1, 1, 15, 15])}))
        els.append(box((6, 6, 6), (10, 12, 10), {f: fc('#mastil', uv=[6, 4, 10, 10]) for f in LADOS}))
        els.append(box((3, 12, 3), (13, 15, 13), {**{f: fc('#plado', uv=[3, 13, 13, 16]) for f in LADOS},
                                                 'up': fc('#plato', uv=[3, 3, 13, 13]), 'down': fc('#plato', uv=[3, 3, 13, 13])}))
        g = {f: fc('#luz', uv=[7, 7, 9, 9], glow=True) for f in ('north', 'south', 'east', 'west', 'up')}
        els.append(box((7, 15, 7), (9, 16, 9), g))
        model(n, block_model(tex, els, render_type='minecraft:cutout'))
    blockstate('antena_objetos', {'variants': {'emisora=true': {'model': 'voltaje:block/antena_objetos_emisora'},
                                               'emisora=false': {'model': 'voltaje:block/antena_objetos_receptora'}}})
    item_model('antena_objetos', {'parent': 'voltaje:block/antena_objetos_receptora'})

# ------------------------------------------------------------ molino de viento
def mol_lado(seed=93):
    t = base_panel(CREAM, 4, seed)
    for x in range(2, 14):
        t.px(x, 9, R(RED, 5)); t.px(x, 10, R(RED, 3))
    vents(t, 4, 3, 11, 6, CREAM, 3)
    panel_shadow(t)
    return t


def mol_frente(seed=94):
    t = base_panel(CREAM, 4, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 2.2:
                t.px(x, y, R(STEEL, 2))
            elif d < 3.6:
                t.px(x, y, R(BRASS, 6 + round(lt * 2)))
            elif d < 4.6:
                t.px(x, y, R(STEEL, 8 + round(lt * 2)))
            elif d < 5.2:
                t.px(x, y, R(STEEL, 3))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)): t.px(x, y, R(STEEL, 10))
    panel_shadow(t)
    return t


def mol_atras(seed=95):
    t = base_panel(CREAM, 4, seed)
    round_grille(t, rr=5.0, rim=RED, seed=seed)
    panel_shadow(t)
    return t


def mol_top(seed=96):
    t = base_panel(CREAM, 4, seed)
    bevel(t, 4, 4, 11, 11, CREAM, 4, up=2, down=-2)
    t.px(7, 7, R(RED, 6)); t.px(8, 7, R(RED, 5)); t.px(7, 8, R(RED, 4)); t.px(8, 8, R(RED, 3))
    panel_shadow(t)
    return t


def aspa_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(WOOL, 6 - (1 if x % 4 == 0 else 0)))
    for y in range(0, 4):
        for x in range(16): t.px(x, y, R(RED, 5 + (1 if y == 0 else 0)))
    for x in range(16): t.px(x, 15, R(WOOL, 3))
    return t


def buje_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 10
            t.px(x, y, R(STEEL, 7 + round(lt * 3) - (2 if d > 6.5 else 0)))
    t.rect(7, 7, 8, 8, R(RED, 5))
    return t


def aspas_elementos():
    els = []
    # buje delante de la cara norte
    els.append(box((5.5, 5.5, -3), (10.5, 10.5, 0), {f: fc('#buje', uv=[5, 5, 10, 10] if f in ('north', 'south') else [5, 0, 10, 3]) for f in FACES}))
    els.append(box((6.5, 6.5, -4), (9.5, 9.5, -3), {f: fc('#buje', uv=[6, 6, 9, 9] if f in ('north', 'south') else [6, 0, 9, 1]) for f in FACES}))
    largo = 21
    pala = lambda tx: {'north': fc('#aspa', uv=tx), 'south': fc('#aspa', uv=tx), 'east': fc('#aspa', uv=[0, 0, 1, 16]),
                       'west': fc('#aspa', uv=[0, 0, 1, 16]), 'up': fc('#aspa', uv=[0, 0, 16, 1]), 'down': fc('#aspa', uv=[0, 0, 16, 1])}
    # arriba y abajo (giradas un poco sobre su eje, como palas de verdad)
    els.append(box((6.5, 10.5, -2.5), (9.5, 10.5 + largo, -1.5), pala([0, 0, 16, 16]),
                   rot={'angle': 22.5, 'axis': 'y', 'origin': [8, 20, -2]}))
    els.append(box((6.5, 5.5 - largo, -2.5), (9.5, 5.5, -1.5), {**pala([0, 0, 16, 16]),
                   'north': fc('#aspa', uv=[16, 16, 0, 0]), 'south': fc('#aspa', uv=[16, 16, 0, 0])},
                   rot={'angle': -22.5, 'axis': 'y', 'origin': [8, -4, -2]}))
    # izquierda y derecha
    els.append(box((10.5, 6.5, -2.5), (10.5 + largo, 9.5, -1.5), {**pala([0, 0, 16, 16]),
                   'north': fc('#aspa', uv=[0, 0, 16, 16], rot=270), 'south': fc('#aspa', uv=[0, 0, 16, 16], rot=90)},
                   rot={'angle': -22.5, 'axis': 'x', 'origin': [20, 8, -2]}))
    els.append(box((5.5 - largo, 6.5, -2.5), (5.5, 9.5, -1.5), {**pala([0, 0, 16, 16]),
                   'north': fc('#aspa', uv=[0, 0, 16, 16], rot=90), 'south': fc('#aspa', uv=[0, 0, 16, 16], rot=270)},
                   rot={'angle': 22.5, 'axis': 'x', 'origin': [-4, 8, -2]}))
    return els


def build_molino():
    save(mol_lado(), 'molino_lado'); save(mol_frente(), 'molino_frente'); save(mol_atras(), 'molino_atras'); save(mol_top(), 'molino_top')
    b = base_panel(STEEL, 4, 97); panel_shadow(b); save(b, 'molino_bottom')
    save(aspa_tex(), 'molino_aspa'); save(buje_tex(), 'molino_buje')
    framed_model('molino_viento', {'north': 'molino_frente', 'south': 'molino_atras', 'east': 'molino_lado', 'west': 'molino_lado',
                                   'up': 'molino_top', 'down': 'molino_bottom', 'particle': 'molino_lado'})
    tex = {'particle': V('molino_buje'), 'aspa': V('molino_aspa'), 'buje': V('molino_buje')}
    model('molino_aspas', block_model(tex, aspas_elementos(), ao=False))
    rots = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}}
    blockstate('molino_viento', {'variants': {f'facing={f}': dict({'model': 'voltaje:block/molino_viento'}, **r) for f, r in rots.items()}})
    # objeto: la góndola con las aspas, en pequeño
    cuerpo = json.load(open(f'{OUT}/models/block/molino_viento.json'))
    t2 = dict(cuerpo['textures']); t2.update(tex)
    item_model('molino_viento', {'parent': 'minecraft:block/block', 'textures': t2, 'elements': cuerpo['elements'] + aspas_elementos(),
                                 'display': {'gui': {'rotation': [30, 200, 0], 'scale': [0.34, 0.34, 0.34]},
                                             'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.2, 0.2, 0.2]},
                                             'fixed': {'rotation': [0, 180, 0], 'scale': [0.4, 0.4, 0.4]},
                                             'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.2, 0.2, 0.2]},
                                             'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.25, 0.25, 0.25]},
                                             'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.25, 0.25, 0.25]}}})


def build():
    build_cosechadora(); build_acelerador(); build_criadora(); build_esquiladora(); build_taladora(); build_excavadora()
    build_tubos(); build_antena_objetos(); build_molino()


if __name__ == '__main__':
    build()

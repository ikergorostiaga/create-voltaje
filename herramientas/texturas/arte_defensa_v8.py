"""Texturas y modelos de Voltaje: Defensa 0.4.0 (tercera parte): soldados de asalto, Comandante, Titán y bases enemigas.
    python3 arte_defensa_v8.py
"""
from arte_defensa_v7 import *

GRANATE = ramp('#140605', '#220b09', '#34110e', '#471915', '#5c231d', '#743027', '#8d4034', '#a65546', '#bf7262')
OSCURO = ramp('#07080a', '#0d0f12', '#14171b', '#1c2025', '#262b31', '#31373e', '#3f464e', '#515a63', '#68727c', '#87919a')
LONA = ramp('#5a4a34', '#77644a', '#94805f', '#ae9a77', '#c4b18e', '#d6c5a4', '#e5d7ba', '#f1e7d0')


# ====================================================================== soldados de asalto
def lona_tex(r, base, seed):
    """La tela del paracaídas: arrugas suaves y una costura en cada canto."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = math.sin(x * 0.8 + math.sin(y * 0.5) * 1.2) * 0.9 + (1 if h2(x, y, seed) > 0.92 else 0)
            t.px(x, y, R(r, base + round(k)))
    for y in range(16):
        t.px(0, y, R(r, base - 2)); t.px(15, y, R(r, base - 1))
        if y % 3 == 0:
            t.px(1, y, R(r, base + 2))
    return t


def build_asalto():
    save(plancha(GRANATE, 4, 1701), 'asalto_blindaje'); save(plancha(OSCURO, 4, 1702), 'asalto_oscuro')
    save(lona_tex(LONA, 4, 1703), 'lona_clara'); save(lona_tex(GRANATE, 5, 1704), 'lona_roja')
    A = tex_personaje('asalto_blindaje', 'asalto_oscuro', 'tela_oscura', 'visor_rojo')
    C = tex_personaje('asalto_oscuro', 'asalto_blindaje', 'tela_oscura', 'visor_rojo', roja='visor_rojo', lona='lona_roja')
    modelo('asalto_pierna', A, pierna(rodillera='#osc'))
    # la mochila del paracaídas, con sus correas
    mochila = [pieza((4.4, 10.6, 2), (11.6, 18.4, 5.2), '#osc'), pieza((5, 11.4, 1.4), (11, 17.6, 2), '#tela'), pieza((7.4, 10.6, 1.2), (8.6, 18.4, 1.6), '#laton'),
               pieza((4.2, 18.4, 3), (6, 19.8, 11.2), '#tela'), pieza((10, 18.4, 3), (11.8, 19.8, 11.2), '#tela'),
               pieza((4.4, 11.6, 11.6), (5.4, 18.4, 12), '#tela'), pieza((10.6, 11.6, 11.6), (11.6, 18.4, 12), '#tela')]
    modelo('asalto_cuerpo', A, torso(mochila))
    # casco cerrado, con una visera en uve y el respirador
    casco = [pieza((6.4, 7.4, 6.4), (9.6, 9, 9.6), '#graf'), pieza((5, 8.4, 5), (11, 13.6, 10.8), '#osc'), pieza((4.4, 12, 4.4), (11.6, 15.6, 11.2), '#blin'),
             pieza((5, 15.6, 5), (11, 16.4, 10.6), '#blin'), pieza((5.2, 11, 10.8), (7.9, 12.4, 11.5), '#luz', brillo='todo', rot=giro('z', -22.5, (6.6, 11.7, 11))),
             pieza((8.1, 11, 10.8), (10.8, 12.4, 11.5), '#luz', brillo='todo', rot=giro('z', 22.5, (9.4, 11.7, 11))),
             pieza((6.2, 8.2, 10.6), (9.8, 10.6, 12.4), '#graf'), pieza((5, 8, 10.4), (6.4, 9.6, 12.6), '#tubo_a'), pieza((9.6, 8, 10.4), (11, 9.6, 12.6), '#tubo_a')]
    modelo('asalto_cabeza', A, casco + [pieza((4.2, 13, 6), (4.5, 14.6, 9), '#aviso'), pieza((11.5, 13, 6), (11.8, 14.6, 9), '#aviso')])
    fusil = [pieza((4, 4.2, 9), (6, 7, 19), '#graf'), pieza((4.2, 4.4, 4.6), (5.8, 6.8, 9), '#osc'), pieza((4.5, 5, 19), (5.5, 6, 27), '#tubo', south=fc('#boca', uv=[2, 2, 14, 14])),
             pieza((4.2, 4.7, 23.4), (5.8, 6.3, 26.4), '#aosc'), pieza((4.4, 0.8, 13), (5.6, 4.2, 15.4), '#osc', rot=giro('x', 22.5, (5, 4, 14))), pieza((4.5, 7, 11), (5.5, 8.4, 17), '#aosc'),
             pieza((3.9, 5.2, 11), (4, 5.8, 18), '#luz', brillo='todo'), pieza((6, 5.2, 11), (6.1, 5.8, 18), '#luz', brillo='todo')]
    modelo('asalto_brazos', A, brazos_arma(fusil))
    # --- el Comandante: blindaje negro, capa roja, boina y una ametralladora pesada
    modelo('comandante_pierna', C, pierna(rodillera='#laton', ancho=2.1))
    capa = [pieza((3.4, 3, 3.6), (12.6, 18.8, 4.8), '#lona'), pieza((3.9, -4.4, 3), (12.1, 3, 4.2), '#lona'), pieza((3, 18, 3.8), (13, 19.6, 6), '#laton'),
            pieza((9, 15, 11.6), (11, 16, 11.9), '#laton'), pieza((9, 13.4, 11.6), (11, 14.4, 11.9), '#laton'), pieza((4.6, 12.4, 11.6), (5.6, 18.4, 12), '#lona')]
    modelo('comandante_cuerpo', C, torso(capa))
    gorra = [x for x in casco if x['to'][1] != 16.4]
    modelo('comandante_cabeza', C, gorra + [
        pieza((3.8, 15, 3.6), (12.2, 16.6, 12), '#osc'), pieza((3.4, 16.4, 3.2), (12.6, 18.4, 11.6), '#osc'), pieza((4.4, 14.6, 11.6), (11.6, 15.4, 14), '#aosc'),
        pieza((7, 15.6, 12), (9, 17.8, 12.4), '#laton'), pieza((3.7, 15.2, 5), (12.3, 15.8, 12.1), '#laton')])
    pesada = [pieza((3.4, 3.6, 7), (6.6, 7.4, 18), '#graf'), pieza((3.8, 4.2, 2), (6.2, 6.8, 7), '#osc'), pieza((6.6, 2.4, 10), (9.4, 6, 15.4), '#osc', east=fc('#aviso', uv=[0, 0, 5, 4]))]
    for dx, dy in ((3.7, 5.6), (5.2, 5.6), (4.45, 4.3)):
        pesada.append(pieza((dx, dy, 18), (dx + 1.1, dy + 1.1, 29), '#tubo_a', south=fc('#boca', uv=[2, 2, 14, 14])))
    pesada += [pieza((3.3, 3.9, 21), (6.7, 7.1, 22.2), '#laton'), pieza((3.3, 3.9, 26.4), (6.7, 7.1, 27.6), '#laton'), pieza((4.4, 7.4, 9), (5.6, 8.8, 15), '#aosc'),
               pieza((3.3, 5, 8.4), (3.4, 6, 17), '#luz', brillo='todo')]
    modelo('comandante_brazos', C, brazos_arma(pesada, hombrera='#osc'))
    # --- el paracaídas: una cúpula de ocho gajos hecha de anillos (el centro de abajo, en (8, 8, 8))
    P = {'a': 'lona_clara', 'b': 'lona_roja', 'particle': 'lona_clara'}
    els = []
    for r, y0, y1, t in ((22, 6.6, 10, '#b'), (20.4, 9.6, 12.8, '#a'), (17, 12.4, 15.2, '#b'), (12.4, 14.8, 17, '#a'), (6.6, 16.6, 18.2, '#b')):
        els += prisma_y(r, y0, y1, t)
    modelo('paracaidas', P, els)


# ====================================================================== el Titán (32 píxeles de textura por cara grande)
def blindaje_titan(r, base, seed, franja=False):
    """Plancha grande: juntas, tornillos, arañazos, chorretones de óxido y, a veces, una franja de peligro gastada."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            n = h2(x, y, seed)
            v = 0.6 * math.sin(x * 0.21 + seed) + 0.6 * math.sin(y * 0.17 + seed * 2)
            t.px(x, y, R(r, base + round(v) + (1 if n > 0.9 else -1 if n < 0.08 else 0)))
    t.border(0, 0, 31, 31, R(r, base + 3), R(r, base - 3)); t.border(1, 1, 30, 30, R(r, base + 1), R(r, base - 2))
    for a in (10, 21):
        t.hline(2, 29, a, R(r, base - 3)); t.hline(2, 29, a + 1, R(r, base + 2))
    t.vline(15, 2, 9, R(r, base - 3)); t.vline(16, 2, 9, R(r, base + 2)); t.vline(9, 13, 20, R(r, base - 3)); t.vline(10, 13, 20, R(r, base + 2)); t.vline(21, 23, 29, R(r, base - 3)); t.vline(22, 23, 29, R(r, base + 2))
    for x, y in ((3, 3), (27, 3), (3, 27), (27, 27), (12, 6), (19, 6), (5, 15), (13, 17), (26, 15), (17, 26), (25, 25)):
        bolt(t, x, y, STEEL, 8)
    if franja:
        for y in range(13, 19):
            for x in range(12, 30):
                if h2(x, y, seed + 5) > 0.22:
                    t.px(x, y, R(HAZ, 4) if ((x + y) // 3) % 2 else R(GRAPH, 1))
    for i in range(9):
        x, y, l = int(h2(i, 1, seed) * 28) + 2, int(h2(i, 2, seed) * 20) + 2, int(h2(i, 3, seed) * 7) + 3
        for k in range(l):
            t.px(x, y + k, shade(t.get(x, min(31, y + k)), -0.22 * (1 - k / l)) if i % 2 else mezcla(t.get(x, min(31, y + k)), R(COPPER, 4), 0.55 * (1 - k / l)))
    for i in range(12):
        x, y = int(h2(i, 4, seed) * 27) + 2, int(h2(i, 5, seed) * 27) + 2
        for k in range(3):
            t.px(x + k, y + k, R(r, base + 3))
    return t


def mezcla(a, b, k):
    return tuple(int(a[i] * (1 - k) + b[i] * k) for i in range(3)) + (255,)


def musculo(seed=1720):
    """Lo de dentro: cables y tubos oscuros."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            k = round(1.6 * math.cos((x % 5 - 1.6) * 0.9)) + (1 if h2(x, y, seed) > 0.93 else 0)
            t.px(x, y, R(OSCURO, 3 + k))
    for y in range(4, 32, 9):
        t.hline(0, 31, y, R(BRASS, 3)); t.hline(0, 31, y + 1, R(BRASS, 5)); t.hline(0, 31, y + 2, R(BRASS, 2))
    return t


def reactor_titan(fr=0):
    """Plasma visto de frente: aros que laten hacia el centro."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5)
            v = 9.5 - d * 0.42 + 1.5 * math.sin(d * 0.9 + fr * math.pi / 4) + (h2(x // 2, (y + fr) // 2, 1721) - 0.5) * 1.6
            t.px(x, y, R(FIRE, max(3, min(11, round(v)))))
    return t


def tubos_titan():
    """La boca del lanzabombas: seis tubos."""
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            t.px(x, y, R(OSCURO, 4 + (1 if h2(x, y, 1722) > 0.9 else 0)))
    t.border(0, 0, 31, 31, R(STEEL, 7), R(STEEL, 2))
    for cy in (8, 23):
        for cx in (5, 15.5, 26):
            for y in range(32):
                for x in range(32):
                    d = math.hypot(x - cx, y - cy)
                    if d < 4.6:
                        t.px(x, y, R(OSCURO, 0) if d < 3 else R(RED, 5) if d < 3.7 else R(STEEL, 8 if x + y < cx + cy else 4))
    return t


TIT = {'b': 'titan_blindaje', 'c': 'titan_granate', 'f': 'titan_franja', 'm': 'titan_musculo', 'fuego': 'titan_reactor', 'tubos': 'titan_tubos', 'acero': 'acero',
       'aosc': 'acero_oscuro', 'luz': 'gusano_brasas', 'ojo': 'visor_rojo', 'graf': 'grafito', 'boca': 'boca', 'particle': 'titan_blindaje'}
GRANDES = ('#b', '#c', '#f', '#m', '#fuego', '#tubos')


def pt(f, t, tex, rot=None, brillo=(), sin=(), off=(0, 0), **otras):
    """Como pieza(), pero contando desde la articulación, y con las texturas grandes a su tamaño (32 píxeles = la cara entera)."""
    f, t = tuple(k + 8 for k in f), tuple(k + 8 for k in t)
    if rot:
        rot = dict(rot, origin=[k + 8 for k in rot['origin']])
    caras = {}
    for c in ('up', 'down', 'north', 'south', 'east', 'west'):
        if c in sin:
            continue
        x = otras.get(c, tex)
        if isinstance(x, dict):
            caras[c] = x
            continue
        dx, dy, dz = (t[i] - f[i] for i in range(3))
        w, h = {'up': (dx, dz), 'down': (dx, dz), 'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy)}[c]
        if x in GRANDES:
            w, h = w / 2, h / 2
        w, h = min(w, 16), min(h, 16)
        u, v = min(off[0], 16 - w), min(off[1], 16 - h)
        caras[c] = fc(x, uv=[round(k, 3) for k in (u, v, u + w, v + h)], glow=c in brillo or brillo == 'todo')
    return box([round(k, 3) for k in f], [round(k, 3) for k in t], caras, rot=rot)


def par(f, t, tex, rot=None, **otras):
    """La misma pieza a los dos lados."""
    r2 = None
    if rot:
        r2 = dict(rot, origin=[-rot['origin'][0], rot['origin'][1], rot['origin'][2]], angle=rot['angle'] if rot['axis'] == 'x' else -rot['angle'])
    return [pt(f, t, tex, rot=rot, **otras), pt((-t[0], f[1], f[2]), (-f[0], t[1], t[2]), tex, rot=r2, **otras)]


def cil(r, z0, z1, tex, **otras):
    """Ocho lados con el eje en z, contando desde la articulación."""
    s = r * math.tan(math.pi / 8)
    els = []
    for g in (0, 45):
        rot = giro('z', g, (0, 0, 0)) if g else None
        els += [pt((-r, -s, z0), (r, s, z1), tex, rot=rot, **otras), pt((-s, -r, z0 + 0.01), (s, r, z1 + 0.01), tex, rot=rot, **otras)]
    return els


def cil_x(r, x0, x1, tex, **otras):
    """Ocho lados con el eje en x."""
    s = r * math.tan(math.pi / 8)
    els = []
    for g in (0, 45):
        rot = giro('x', g, (0, 0, 0)) if g else None
        els += [pt((x0, -r, -s), (x1, r, s), tex, rot=rot, **otras), pt((x0 + 0.01, -s, -r), (x1 + 0.01, s, r), tex, rot=rot, **otras)]
    return els


def build_titan():
    save(blindaje_titan(OSCURO, 4, 1710), 'titan_blindaje'); save(blindaje_titan(GRANATE, 4, 1711), 'titan_granate'); save(blindaje_titan(OSCURO, 4, 1712, franja=True), 'titan_franja')
    save(musculo(), 'titan_musculo'); save(tubos_titan(), 'titan_tubos')
    save(strip([reactor_titan(i) for i in range(8)]), 'titan_reactor', anim={'frametime': 2})
    # --- muslo: 18 de largo hacia abajo
    modelo('titan_muslo', TIT, cil_x(5.4, -5.6, 5.6, '#acero') + cil_x(3.4, -6.6, 6.6, '#aosc') + [
        pt((-4, -17, -3.6), (4, 0, 3.6), '#m'), pt((-5.6, -13.4, -4.4), (5.6, -2.6, 5.6), '#b'), pt((-4.6, -12, 5.6), (4.6, -3, 7), '#c'),
        pt((-6.4, -11.4, -2.6), (-5.6, -4, 3.6), '#c', off=(3, 2)), pt((5.6, -11.4, -2.6), (6.4, -4, 3.6), '#c', off=(3, 2)),
        *par((3.2, -18, -5.4), (4.8, -8, -3.8), '#acero')])
    # --- la rodilla, el punto débil: un condensador al rojo detrás de una jaula
    rodilla = cil_x(5, -5.2, 5.2, '#aosc') + cil_x(3, -6.4, 6.4, '#acero')
    jaula = [pt((-4.6, 3.8, 4), (4.6, 5.4, 8), '#c'), pt((-4.6, -5.4, 4), (4.6, -3.8, 8), '#c'), *par((3.4, -4, 4.4), (4.8, 4, 8), '#aosc')]
    modelo('titan_rodilla', TIT, rodilla + jaula + [pt((-3.4, -3.8, 4), (3.4, 3.8, 7.2), '#luz', brillo='todo'), pt((-0.5, -3.8, 7.2), (0.5, 3.8, 7.8), '#aosc')])
    modelo('titan_rodilla_rota', TIT, rodilla + [
        pt((-4.6, 3.8, 3.4), (3, 5.4, 6.4), '#c', rot=giro('z', 22.5, (0, 4, 5))), pt((-3.4, -3.8, 3), (3.4, 3.8, 4.6), '#boca'), pt((3.2, -4, 4), (4.6, 2, 6.6), '#aosc', rot=giro('x', 22.5, (4, -4, 5))),
        pt((-2.6, -2, 4), (-1.6, 3, 7), '#m', rot=giro('x', -22.5, (-2, 0, 4))), pt((1, -3, 4), (2, 0.6, 7.6), '#m', rot=giro('x', 22.5, (1, 0, 4))), pt((-1.6, -1.4, 4.4), (1.4, 1, 4.9), '#luz', brillo='todo')])
    # --- espinilla y pie: la rodilla arriba y el suelo 22 más abajo
    modelo('titan_espinilla', TIT, [
        pt((-3.6, -17, -3.4), (3.6, 1, 3.4), '#m'), pt((-5.2, -16, -3), (5.2, -5.6, 5.4), '#b'), pt((-4.2, -15, 5.4), (4.2, -6, 7), '#f', off=(6, 5)), *par((3, -14, -5.6), (4.8, -3, -3.4), '#acero'),
        pt((-2.4, -15, -5.2), (2.4, -7, -3), '#c', off=(4, 4)), pt((-1, -13.6, 7), (1, -7.4, 7.4), '#luz', brillo='todo'),
        # el pie, con tres garras delante y un talón
        pt((-6.4, -20, -7), (6.4, -16, 8), '#c'), pt((-7.2, -22, -8), (7.2, -19.4, 9), '#b'), *par((3.4, -22, 9), (7, -19, 14), '#aosc'), pt((-2, -22, 9), (2, -18.6, 15), '#aosc'),
        pt((-3.4, -22, -12), (3.4, -19, -8), '#aosc'), *par((6.4, -19.4, -5), (7, -18, 5), '#aosc')])
    # --- la cintura
    modelo('titan_cintura', TIT, cil_x(4, -10, 10, '#aosc') + [
        pt((-9, -5, -6), (9, 3.4, 6), '#b'), pt((-5, -9, -4.6), (5, -3, 7), '#c'), pt((-3.6, -8, 7), (3.6, -2, 7.8), '#f', off=(6, 6)), *par((9, -4, -4), (13, 4, 4), '#c'),
        pt((-6.4, 3.4, -5), (6.4, 7, 5), '#m'), pt((-7, 0, 6), (7, 2, 6.8), '#aosc')])
    # --- el torso, dibujado 14 por encima de la cintura: aquí y = 0 es a esa altura
    y = lambda v: v - 14
    c = [pt((-8, y(0), -6), (8, y(6), 6), '#m'), pt((-13, y(4), -8), (13, y(8), 8), '#b'),
         # la espalda y los costados, con el hueco del pecho delante
         pt((-16, y(8), -10), (16, y(28), 1), '#b'), *par((7.6, y(8), 1), (17, y(24.4), 9.6), '#b'), pt((-15, y(24.4), 1), (15, y(29.6), 9.2), '#b'),
         *par((9, y(10), 9.6), (15.6, y(23), 11.4), '#c'), pt((-14, y(25), 9.2), (14, y(29), 10.8), '#c'), pt((-7.6, y(8), 1), (7.6, y(24.4), 2), '#m'),
         *par((10.6, y(12), 11.4), (11.8, y(21), 11.9), '#luz', brillo='todo'), pt((-7, y(4.6), 8), (7, y(7.4), 9.4), '#f', off=(6, 6)),
         # el marco del reactor
         *par((6.9, y(8), 2), (7.7, y(24.4), 9.8), '#aosc'), pt((-7, y(24), 2), (7, y(25), 9.8), '#aosc'), pt((-7, y(7.2), 2), (7, y(8.2), 9.8), '#aosc'),
         # el cuello y la espalda: dos escapes, un radiador y la columna
         pt((-6, y(28), -5), (6, y(32), 6), '#m'), pt((-7.4, y(29), -9), (7.4, y(33), -4), '#c'),
         *par((8, y(14), -15), (13, y(31), -10), '#b'), *par((8.8, y(31), -14.2), (12.2, y(37), -10.8), '#acero', up=fc('#boca', uv=[1, 1, 15, 15])), pt((-6.4, y(9), -13), (6.4, y(26), -10), '#c')]
    for i in range(6):
        c.append(pt((-5.4, y(10.4 + 2.6 * i), -14), (5.4, y(11.8 + 2.6 * i), -13), '#luz' if i % 2 else '#aosc', brillo='todo' if i % 2 else ()))
    c += [pt((-3, y(27), 10.8), (3, y(28), 11.3), '#luz', brillo='todo'), *par((16, y(20), -6), (18, y(28), 6), '#aosc')]
    modelo('titan_torso', TIT, c)
    modelo('titan_reactor', TIT, cil(6.4, -5, -1, '#aosc') + cil(5.6, -1, 1, '#fuego', brillo='todo') + [
        *[pt((-0.8, -6.2, 1), (0.8, 6.2, 2), '#aosc', rot=giro('z', g, (0, 0, 0)) if g else None) for g in (0, 45)],
        *[pt((-6.2, -0.8, 1), (6.2, 0.8, 2), '#aosc', rot=giro('z', g, (0, 0, 0)) if g else None) for g in (0, 45)], *cil(2.2, 1, 3, '#fuego', brillo='todo')])
    # --- las compuertas: la bisagra en el borde de fuera
    def hoja(s):
        o = lambda a, b: (min(a * s, b * s), max(a * s, b * s))
        x0, x1 = o(-7.4, 0); xa, xb = o(-6.4, -1); xc, xd = o(-7.4, -6.6)
        return [pt((x0, -8, -1), (x1, 8, 1.4), '#c'), pt((xa, -7, 1.4), (xb, 7, 2.6), '#b', off=(2, 2)), pt((xa, -1, 2.6), (xb, 1, 3), '#f', off=(7, 7)), pt((xc, -6, 1.4), (xd, 6, 2), '#acero'),
                pt((x0, -8.02, -1.02), (x1, -7, -0.6), '#aosc')]
    modelo('titan_compuerta_i', TIT, hoja(1)); modelo('titan_compuerta_d', TIT, hoja(-1))
    # --- la cabeza: yelmo bajo con una sola ranura de luz
    modelo('titan_cabeza', TIT, [
        pt((-4, -3, -4), (4, 2, 4), '#m'), pt((-6.4, 1, -6), (6.4, 10.6, 6), '#b'), pt((-5.4, 10.6, -5), (5.4, 12.4, 5), '#c'), pt((-7, 8, -6.6), (7, 11, 8), '#c'),
        pt((-5.6, 5, 6), (5.6, 8, 7), '#ojo', brillo='todo'), pt((-5.8, 1, 6), (5.8, 5, 8), '#b', off=(3, 6)), pt((-3, -1.6, 4), (3, 1.4, 8.6), '#c'),
        *par((1.2, 1.6, 8), (2, 4.6, 8.5), '#aosc'), *par((3, 1.6, 8), (3.8, 4.6, 8.5), '#aosc'), *par((6.4, 3, -3), (8.4, 9, 3), '#aosc'), *par((8.4, 4.4, -1.4), (9, 7.6, 1.6), '#luz', brillo='todo'),
        # los cuernos: dos antenas gruesas echadas hacia atrás
        *par((5, 11, -3), (7, 13, 0), '#aosc'), *par((5.4, 12, -8), (6.6, 14, -1), '#acero', rot=giro('x', 22.5, (6, 12, -1))), pt((-1, 12.4, -6), (1, 15, 6), '#c'), pt((-0.6, 12.8, 6), (0.6, 14.6, 6.4), '#luz', brillo='todo')])
    # --- la hombrera, con el lanzabombas encima
    modelo('titan_hombrera', TIT, cil_x(5, -6, 6, '#aosc') + [
        pt((-7.4, 1, -8), (7.4, 6, 8), '#c'), pt((-8.4, -4, -6.6), (8.4, 2.4, 6.6), '#b'), pt((-7, 6, -6.6), (7, 14, 5), '#b', up=fc('#tubos', uv=[0, 0, 14, 11.6])),
        pt((-7.6, 11.6, -7.2), (7.6, 13, 5.6), '#aosc'), pt((-6, 7, 5), (6, 11, 5.6), '#f', off=(6, 6)), pt((-7.4, 3, 8), (7.4, 4.4, 8.6), '#luz', brillo='todo'),
        *par((8.4, -3, -4), (9.4, 1.4, 4), '#c')])
    # --- el brazo (15 hasta el codo) y el puño
    modelo('titan_brazo', TIT, [pt((-3.4, -15, -3.4), (3.4, 0, 3.4), '#m'), pt((-4.8, -12.4, -4.6), (4.8, -3.4, 4.6), '#b'), pt((-5.6, -11, -3), (5.6, -5, 3), '#c'),
                                pt((-3, -11.4, 4.6), (3, -4.6, 5.4), '#c')] + [x for x in cil_x(4, -4.8, 4.8, '#aosc')[:0]])
    dedos = []
    for i in range(4):
        dedos += [pt((-5 + 2.6 * i, -21.6, 2.6), (-2.8 + 2.6 * i, -17, 5.6), '#aosc'), pt((-5 + 2.6 * i, -23, 0), (-2.8 + 2.6 * i, -20.6, 5.2), '#acero')]
    modelo('titan_puno', TIT, cil_x(4.4, -5, 5, '#aosc') + cil_x(2.6, -6, 6, '#acero') + [
        pt((-3.6, -14, -3.6), (3.6, 1, 3.6), '#m'), pt((-5.8, -14.4, -5.6), (5.8, -3.6, 5.8), '#b'), pt((-6.8, -13, -4), (6.8, -5.4, 4), '#c'), pt((-4, -13, 5.8), (4, -5, 7), '#f', off=(6, 5)),
        pt((-6, -15.4, -5.8), (6, -14, 6), '#aosc'), pt((-5.4, -21.6, -4.4), (5.4, -15.4, 3.6), '#b'), pt((-5.8, -18, 3.4), (5.8, -15.4, 6.4), '#c'), *dedos,
        *par((6.8, -10.4, -2), (7.2, -7.6, 2), '#luz', brillo='todo')])
    t = Tex()
    pal = {'o': R(OSCURO, 2), 'O': R(OSCURO, 5), 's': R(STEEL, 8), 'f': R(FIRE, 5), 'F': R(FIRE, 7), 'w': R(FIRE, 10), 'g': R(GRANATE, 5), 'G': R(GRANATE, 7)}
    for yy, fila in enumerate(CORAZON):
        for x, k in enumerate(fila):
            if k != '.':
                t.px(x, yy, pal[k])
    save(t, 'corazon_titan', 'item'); objeto('corazon_titan')


CORAZON = ["................", "....oo....oo....", "...oGGo..oGGo...", "..ogsgOooOgggo..", ".oOggfFffFfggOo.", ".osgfFwwwwFfgOo.", ".oOfFwwwwwwFfOo.", ".ogfFwwwwwwFfgo.",
           ".ogfFwwwwwwFfgo.", "..ogfFwwwwFfgo..", "..oOgfFwwFfgOo..", "...oOgfFFfgOo...", "....oOgffgOo....", ".....oOggOo.....", "......oOOo......", ".......oo......."]


# ====================================================================== las bases enemigas
def placa_enemiga(on):
    """El lado del núcleo enemigo: calavera de avisos; al capturarlo, en azul y con una marca."""
    r, l = (OSCURO, RED) if not on else (OSCURO, CYAN)
    t = metal(r, 4, 1730)
    t.border(0, 0, 15, 15, R(r, 7), R(r, 1))
    t.rect(1, 12, 14, 13, R(l, 5)); t.hline(1, 14, 12, R(l, 7))
    for x in range(1, 15, 4):
        t.px(x, 14, R(HAZ, 5)); t.px(x + 1, 14, R(HAZ, 4))
    return t


def nucleo_enemigo_top(on):
    l = CYAN if on else RED
    t = metal(OSCURO, 4, 1731)
    t.border(0, 0, 15, 15, R(OSCURO, 7), R(OSCURO, 1))
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 3:
                t.px(x, y, R(l, 7))
            elif d < 4:
                t.px(x, y, R(OSCURO, 1))
            elif 5.4 < d < 6.4:
                t.px(x, y, R(l, 5))
    return t


def build_base_enemiga():
    peana = None
    for s, on in (('', False), ('_on', True)):
        save(placa_enemiga(on), 'nucleo_enemigo_lado' + s); save(nucleo_enemigo_top(on), 'nucleo_enemigo_top' + s)
        tx = {'lado': 'nucleo_enemigo_lado' + s, 'top': 'nucleo_enemigo_top' + s, 'b': 'asalto_blindaje', 'osc': 'asalto_oscuro', 'acero': 'acero', 'aosc': 'acero_oscuro',
              'luz': 'visor_cian' if on else 'visor_rojo', 'particle': 'asalto_oscuro'}
        els = [pieza((0, 0, 0), (16, 3, 16), '#osc'), pieza((1.4, 3, 1.4), (14.6, 6, 14.6), '#osc', up=fc('#top', uv=[0, 0, 16, 16], glow=on),
                                                             **{f: fc('#lado', uv=[1, 11, 15, 14]) for f in ('north', 'south', 'east', 'west')})]
        for x, z in ((0.6, 0.6), (12.4, 0.6), (0.6, 12.4), (12.4, 12.4)):
            xi, zi = x + (1.2 if x < 8 else -1.2), z + (1.2 if z < 8 else -1.2)
            els += [pieza((x, 3, z), (x + 3, 9, z + 3), '#b'), pieza((xi, 9, zi), (xi + 3, 14, zi + 3), '#osc'), pieza((xi + (1 if x < 8 else 0), 14, zi + (1 if z < 8 else 0)), (xi + (3 if x < 8 else 2), 18, zi + (3 if z < 8 else 2)), '#aosc'),
                    pieza((x + (3 if x < 8 else -0.2), 4, z + 1), (x + (3.2 if x < 8 else 0), 8, z + 2), '#luz', brillo='todo')]
        modelo('nucleo_enemigo' + s, tx, els)
        peana = peana if on else els
    cr = {'c': 'nucleo_cristal_rojo'}
    def sube(els, dy):
        out = json.loads(json.dumps(els))
        for e in out:
            e['from'][1] += dy; e['to'][1] += dy
            if 'rotation' in e:
                e['rotation']['origin'][1] += dy
        return out
    base = {'lado': 'nucleo_enemigo_lado', 'top': 'nucleo_enemigo_top', 'b': 'asalto_blindaje', 'osc': 'asalto_oscuro', 'acero': 'acero', 'aosc': 'acero_oscuro', 'luz': 'visor_rojo', 'particle': 'asalto_oscuro'}
    modelo('nucleo_enemigo_item', dict(base, **cr), peana + sube(cristal_els(), 6.6))
    objeto('nucleo_enemigo', 'nucleo_enemigo_item')
    blockstate('nucleo_enemigo', {'variants': {'activa=false': {'model': B('nucleo_enemigo')}, 'activa=true': {'model': B('nucleo_enemigo_on')}}})
    # --- la torreta: una peana de tres patas y la cabeza en cuña con el láser
    pie = {'b': 'asalto_blindaje', 'osc': 'asalto_oscuro', 'acero': 'acero', 'aosc': 'acero_oscuro', 'graf': 'grafito', 'tubo_a': 'tubo_acero', 'aviso': 'aviso', 'particle': 'asalto_oscuro'}
    els = [pieza((3, 0, 3), (13, 2, 13), '#osc'), pieza((5, 2, 5), (11, 5, 11), '#b'), pieza((6, 5, 6), (10, 11.4, 10), '#tubo_a'), pieza((5.4, 7, 5.4), (10.6, 8.4, 10.6), '#acero'),
           pieza((5, 11.4, 5), (11, 13, 11), '#aosc')]
    for g, x in ((0, 0), (0, 1)):
        els += [pieza((0.4 + 11.6 * x, 0, 6.4), (4 + 11.6 * x, 1.6, 9.6), '#aosc'), pieza((6.4, 0, 0.4 + 11.6 * x), (9.6, 1.6, 4 + 11.6 * x), '#aosc'),
                pieza((3 if not x else 11.6, 1.6, 7), (4.4 if not x else 13, 6, 9), '#acero', rot=giro('z', -22.5 if not x else 22.5, (3.6 if not x else 12.4, 2, 8))),
                pieza((7, 1.6, 3 if not x else 11.6), (9, 6, 4.4 if not x else 13), '#acero', rot=giro('x', 22.5 if not x else -22.5, (8, 2, 3.6 if not x else 12.4)))]
    modelo('torreta_enemiga', pie, els)
    for s, luz in (('', 'visor_rojo'), ('_tuya', 'visor_cian')):
        tx = dict(pie, luz=luz, boca='boca')
        cab = [pieza((4, 5, 1), (12, 11, 12), '#b'), pieza((5, 11, 2), (11, 12.6, 10), '#osc'), pieza((4.6, 6, 12), (11.4, 10.4, 14), '#osc'), pieza((2.4, 4.6, 5), (4, 11.4, 10), '#aosc'), pieza((12, 4.6, 5), (13.6, 11.4, 10), '#aosc'),
               pieza((6.8, 7.2, 14), (9.2, 9.6, 21), '#tubo_a', south=fc('#boca', uv=[2, 2, 14, 14])), pieza((6.3, 6.7, 16), (9.7, 10.1, 17), '#luz', brillo='todo'), pieza((6.3, 6.7, 18.6), (9.7, 10.1, 19.6), '#luz', brillo='todo'),
               pieza((5, 10.4, 11.9), (11, 11.2, 14.4), '#acero'), pieza((7.2, 10.8, 10), (8.8, 12.2, 12.4), '#luz', brillo='todo'), pieza((5, 6, -1), (11, 10, 1), '#graf'), pieza((5.4, 6.6, -1.4), (10.6, 7.4, -1), '#luz', brillo='todo'),
               pieza((5.4, 8.6, -1.4), (10.6, 9.4, -1), '#luz', brillo='todo'), pieza((3.9, 7.4, 2), (4, 8.4, 4.6), '#aviso'), pieza((12, 7.4, 2), (12.1, 8.4, 4.6), '#aviso'), pieza((10, 12.6, 3), (10.6, 17, 3.6), '#acero')]
        modelo('torreta_enemiga_cabeza' + s, tx, cab)
        if s:
            modelo('torreta_enemiga_item', tx, els + sube([dict(e) for e in cab], 6.4))
    objeto('torreta_enemiga', 'torreta_enemiga_item')
    blockstate('torreta_enemiga', {'variants': {'activa=false': {'model': B('torreta_enemiga')}, 'activa=true': {'model': B('torreta_enemiga')}}})


def build_v8():
    build_asalto(); build_titan(); build_base_enemiga()
    for n in ('soldado_asalto', 'comandante', 'titan'):
        item_model(f'{n}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


if __name__ == '__main__':
    build_v8(); print('hecho')

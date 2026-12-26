"""Texturas y modelos de la central nuclear abandonada (v0.23): Argos y sus misiles, el rodador, los bloques, las tarjetas y el Ojo.
    python3 arte_v23b.py [ver X.png]
"""
from arte_v23 import *

AMA = ramp('#2a1d06', '#4a330a', '#6d4c0f', '#936a14', '#b8881b', '#d3a127', '#e5b63a', '#f2cb5a', '#fae08c')
OXI = ramp('#1c0e08', '#30180d', '#4a2513', '#66351a', '#854723', '#a35c2e', '#bd743d', '#d39256')
HORM = ramp('#3a3b3a', '#4b4d4b', '#5d5f5c', '#6f726e', '#82857f', '#959891', '#a8aba3', '#bcbfb6', '#d2d4cc')
ACE = ramp('#0f1215', '#181c21', '#23292f', '#30373e', '#3f4850', '#515b64', '#65707a', '#7d8993', '#9aa6af', '#bec8cf')


def gasto(t, seed, k=0.10, r=OXI):
    """Óxido que chorrea desde las juntas y desconchones."""
    for x in range(16):
        if h2(x, 3, seed) < k * 2:
            n = 2 + int(h2(x, 5, seed) * 6); y0 = int(h2(x, 9, seed) * 9)
            for y in range(y0, min(16, y0 + n)):
                t.px(x, y, R(r, 3 + (h2(x, y, seed) > 0.5)))
    for y in range(16):
        for x in range(16):
            if h2(x // 2, y // 2, seed + 7) > 1 - k * 0.5 and h2(x, y, seed + 8) > 0.35:
                t.px(x, y, R(ACE, 3 + int(h2(x, y, seed + 9) * 2)))
    return t


def plancha(r, base, seed, remaches=True, viejo=0.10):
    t = metal(r, base, seed)
    t.hline(0, 15, 0, R(r, base + 2)); t.vline(0, 0, 15, R(r, base + 1)); t.hline(0, 15, 15, R(r, base - 3)); t.vline(15, 0, 15, R(r, base - 2))
    if remaches:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            t.px(x, y, R(r, base + 3)); t.px(x + 1, y + 1, R(r, base - 3))
    return gasto(t, seed, viejo) if viejo else t


def franjas(r1, r2, seed, viejo=0.06):
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = (x + y) // 4 % 2 == 0
            t.px(x, y, R(r1, 5 + (h2(x, y, seed) > 0.8)) if a else R(r2, 2 + (h2(x, y, seed) > 0.8)))
    return gasto(t, seed, viejo)


def panel_hundido(r, base, seed):
    t = plancha(r, base, seed, viejo=0.05); recess(t, 3, 3, 12, 12, r, base - 2)
    for y in (6, 9):
        t.hline(5, 10, y, R(r, base - 5)); t.hline(5, 10, y + 1, R(r, base + 1))
    return t


def ojo_tex(fr=0):
    """La lente: anillos rojos y la pupila."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            c = R(FIRE, 10) if d < 2 else R(FIRE, 8) if d < 3.4 else R(RED, 7) if d < 5 else R(RED, 5 - (int(d * 2 + fr) % 2)) if d < 7.2 else R(RED, 2)
            t.px(x, y, c)
    return t


def nucleo_tex(fr=0, n=8):
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = math.atan2(y - 7.5, x - 7.5); d = math.hypot(x - 7.5, y - 7.5)
            k = math.sin(a * 5 + d * 0.9 - fr * 2 * math.pi / n) + math.sin(d * 1.7 + fr * 2 * math.pi / n)
            t.px(x, y, R(FIRE, 11) if k > 1 or d < 2 else R(FIRE, 9) if k > 0.2 else R(AMBER, 6) if k > -0.8 else R(FIRE, 6))
    return t


def goma():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ACE, 1 + (y % 3 == 0) + (h2(x, y, 8330) > 0.85)))
    return t


ARG = dict(ama='argos_chapa', pan='argos_panel', fr='argos_franjas', osc='argos_oscura', ace='argos_acero', gom='argos_goma', cro='argos_cromo', cob='lab_cobre', ojo='argos_ojo', nuc='argos_nucleo_luz', luz='argos_luz',
           negro='argos_negro', particle='argos_chapa')


def oc(r, y0, y1, tex, c=(0, 0), eje='y', **k):
    """Un prisma de ocho caras alrededor del eje, en píxeles desde el pivote."""
    w = r * math.tan(math.pi / 8) + 0.02; E = []; u, v = c
    for g in (0, 45):
        for a, b in (((-r, -w), (r, w)), ((-w, -r), (w, r))):
            if eje == 'y':
                f, t, o = (u + a[0], y0, v + a[1]), (u + b[0], y1, v + b[1]), (u, 0, v)
            elif eje == 'z':
                f, t, o = (u + a[0], v + a[1], y0), (u + b[0], v + b[1], y1), (u, v, 0)
            else:
                f, t, o = (y0, u + a[0], v + a[1]), (y1, u + b[0], v + b[1]), (0, u, v)
            E.append(vp(f, t, tex, rot=(eje, g, o) if g else None, **k))
    return E


def build_argos():
    save(plancha(AMA, 5, 8300), 'argos_chapa'); save(panel_hundido(AMA, 5, 8301), 'argos_panel'); save(franjas(AMA, ACE, 8302), 'argos_franjas'); save(plancha(ACE, 3, 8303, viejo=0.04), 'argos_oscura')
    save(plancha(ACE, 6, 8304, remaches=False, viejo=0.06), 'argos_acero'); save(goma(), 'argos_goma'); save(metal(ACE, 8, 8305, vertical=True), 'argos_cromo'); save(liso(R(ACE, 0), None, 0.1, 8306), 'argos_negro')
    save(luz(R(RED, 6), R(RED, 7)), 'argos_luz'); guardar_tira([ojo_tex(i) for i in range(2)], 'argos_ojo', 8); guardar_tira([nucleo_tex(i) for i in range(8)], 'argos_nucleo_luz', 2)
    quien = lambda n, E: modelo('argos_' + n, ARG, E)
    ambos = lambda f: [e for s in (-1, 1) for e in f(s)]
    L = lambda s, f, t, tex, **k: vp((min(s * f[0], s * t[0]), f[1], f[2]), (max(s * f[0], s * t[0]), t[1], t[2]), tex, **k)
    # ------------------------------------------------ el chasis: una bandeja de ocho lados con las cuatro caderas
    E = oc(13.4, -4, 4, '#osc') + oc(14.4, -1.6, 2.4, '#ama') + oc(14.8, 2.2, 3.4, '#ace') + oc(9, -6.4, -3.8, '#ace') + oc(5, -7.6, -6, '#osc') + oc(3.4, -8, -7.4, '#nuc', brillo='todo')
    for sx in (-1, 1):
        for sz in (-1, 1):
            c = (sx * 11, sz * 10)
            E += oc(4.6, -3.4, 3.6, '#osc', c) + oc(5, -1.4, 1.4, '#fr', c) + oc(3, 3.4, 5, '#ace', c)
    for g in range(4):
        dx, dz = ((0, 1), (1, 0), (0, -1), (-1, 0))[g]
        E.append(vp((dx * 13.6 - (3.6 if dx == 0 else 1.2), -2.6, dz * 13.6 - (3.6 if dz == 0 else 1.2)), (dx * 13.6 + (3.6 if dx == 0 else 1.2), 3, dz * 13.6 + (3.6 if dz == 0 else 1.2)), '#pan'))
        E.append(vp((dx * 14.6 - (1.8 if dx == 0 else 0.5), -0.6, dz * 14.6 - (1.8 if dz == 0 else 0.5)), (dx * 14.6 + (1.8 if dx == 0 else 0.5), 0.8, dz * 14.6 + (1.8 if dz == 0 else 0.5)), '#luz', brillo='todo'))
    quien('chasis', E)
    # ------------------------------------------------ el torso: el bidón del reactor, abierto por delante, con hombros y chimeneas
    E = oc(6.4, -2, 1.4, '#gom')
    E += [vp((-10.6, 1, -10), (10.6, 19, 2), '#ama'), vp((-8, 0.4, -11.6), (8, 18, -9), '#pan'), vp((-11.4, 1, -8), (-10, 18, 1), '#pan'), vp((10, 1, -8), (11.4, 18, 1), '#pan')]
    # el marco del hueco del núcleo
    E += [vp((-10.4, 0.6, 1), (10.4, 4.4, 9.4), '#osc'), vp((-10.4, 19.6, 1), (10.4, 21.6, 9.4), '#osc'), vp((-10.8, 0.6, 1), (-7.6, 21.4, 9), '#ama'), vp((7.6, 0.6, 1), (10.8, 21.4, 9), '#ama'), vp((-7.8, 4, 1.6), (7.8, 20, 2.6), '#negro')]
    E += [vp((-8.4, 3.6, 8.8), (8.4, 5, 10), '#fr'), vp((-8.4, 19, 8.8), (8.4, 20.4, 10), '#fr')]
    for g in range(3):
        E.append(vp((-11, 4 + g * 6, -10.6), (11, 5.4 + g * 6, 2.4), '#ace'))
    E += [vp((-11, 18.6, -10.4), (11, 21, 6), '#ama'), vp((-6, 20.6, -4), (6, 22.4, 6), '#osc')]
    # los hombros
    E += ambos(lambda s: [L(s, (10, 11.4, -3), (15.4, 20.6, 7), '#osc'), L(s, (13, 20, -4), (23, 22.4, 9), '#ama'), L(s, (14, 19.4, -3.4), (22.6, 20.2, 8.4), '#ace'), L(s, (22.4, 15.4, -3.6), (23.8, 22, 8.6), '#fr'), L(s, (14, 14.6, 1.6), (22, 17.4, 4.4), '#cro')])
    # las chimeneas de atrás y sus tubos
    for s in (-1, 1):
        E += oc(2.8, 8, 23.4, '#ace', (s * 8.4, -12)) + oc(3.3, 21, 22.6, '#fr', (s * 8.4, -12)) + oc(3.3, 10, 12, '#osc', (s * 8.4, -12)) + oc(2, 23.2, 23.8, '#negro', (s * 8.4, -12))
        E.append(L(s, (7.4, 4, -13.6), (9.4, 9, -10), '#cob'))
    E += ambos(lambda s: [L(s, (11.2, 3, 2), (12.6, 11.6, 3.4), '#cob'), L(s, (11.2, 2, 4.4), (12.4, 12, 5.6), '#gom')])
    quien('torso', E)
    # ------------------------------------------------ las compuertas, que giran por su borde de fuera
    for n, s in (('compuerta_i', -1), ('compuerta_d', 1)):
        E = [L(s, (0, -7.6, -0.6), (7.9, 7.6, 1.2), '#ama'), L(s, (0.8, -6.8, 1), (7.4, -4.6, 1.8), '#fr'), L(s, (0.8, 4.6, 1), (7.4, 6.8, 1.8), '#fr'), L(s, (2, -3.4, 1), (6.4, 3.4, 1.9), '#pan'), L(s, (-0.7, -7.8, -0.9), (0.7, 7.8, 1.5), '#cro'),
             L(s, (7.3, -7.8, -0.8), (8, 7.8, 1.6), '#ace')]
        E += [L(s, (3, y, 1.8), (5.6, y + 0.8, 2.1), '#nuc', brillo='todo') for y in (-2.4, -0.4, 1.6)]
        quien(n, E)
    quien('nucleo', oc(5.6, -3.4, 0, '#nuc', eje='z', brillo='todo') + oc(6.8, -3.6, -2, '#cob', eje='z') + oc(3.4, 0, 1.6, '#nuc', eje='z', brillo='todo')
          + [vp((-0.8, -7.2, -2.6), (0.8, 7.2, 0.8), '#ace'), vp((-7.2, -0.8, -2.6), (7.2, 0.8, 0.8), '#ace')])
    # ------------------------------------------------ la cabeza: un casco ancho con el ojo enorme y muchos pequeños
    E = oc(3.6, -2.4, 1.6, '#gom')
    E += [vp((-8, 1, -7), (8, 11, 7), '#ama'), vp((-9, 2.2, -5), (9, 9.8, 5), '#osc'), vp((-7, 10.6, -6), (7, 12.4, 5), '#osc'), vp((-7.6, 0.4, -6), (7.6, 1.6, 6.6), '#ace'), vp((-8.4, 9.8, 5.4), (8.4, 11.2, 8.4), '#fr'), vp((-8.2, 0.8, 5.8), (8.2, 2.2, 8), '#fr')]
    E += oc(4.9, 6, 9.4, '#osc', (0, 6), eje='z') + oc(5.6, 6.4, 8, '#ace', (0, 6), eje='z')
    e = vp((-3.4, 2.6, 9.2), (3.4, 9.4, 10), '#ojo', brillo='todo')
    for c in ('north', 'south'):
        e['faces'][c]['uv'] = [0, 0, 16, 16]
    E.append(e)
    for x, y, z in ((7, 8.5, 7), (-7, 8.5, 7), (7.6, 4, 6.8), (-7.6, 4, 6.8), (3.6, 11.6, 6.4), (-3.6, 11.6, 6.4)):
        E += [vp((x - 1, y - 1, 5), (x + 1, y + 1, z + 0.2), '#osc'), vp((x - 0.7, y - 0.7, z), (x + 0.7, y + 0.7, z + 0.6), '#luz', brillo='todo')]
    E += ambos(lambda s: [L(s, (8.8, 5.2, 0.8), (9.6, 7.6, 3.2), '#luz', brillo='todo'), L(s, (8.6, 3, -4), (10.4, 9, 0), '#ace'), L(s, (6.4, 12, -4), (7.2, 19, -3.2), '#cro'), L(s, (6.2, 18.6, -4.2), (7.4, 19.8, -3), '#luz', brillo='todo')])
    E += [vp((-4, 12, -5), (4, 14, 0), '#ama'), vp((-2, 3, -9), (2, 9, -6.8), '#gom')]
    quien('cabeza', E)
    # ------------------------------------------------ los brazos (cuelgan hacia abajo) y las garras
    quien('brazo', oc(4.2, -3, 3, '#osc', eje='x') + oc(4.6, -1.2, 1.2, '#fr', eje='x') + [vp((-2.8, -12, -2.8), (2.8, -2, 2.8), '#ama'), vp((-3.2, -9, -3.2), (3.2, -7.4, 3.2), '#ace'), vp((-1, -12, 2.6), (1, -3, 4.4), '#cro')]
          + [e for e in oc(3.2, -3.4, 3.4, '#osc', (-13, 0), eje='x')])
    quien('antebrazo', [vp((-3.4, -11, -3.4), (3.4, -2, 3.4), '#ama'), vp((-3.8, -10, -2), (3.8, -4, 2), '#pan'), vp((-2, -13, -2), (2, -10.6, 2), '#cro'), vp((-1, -10, -5), (1, -2, -3), '#cob')] + oc(4.4, -15.4, -12.6, '#osc') + oc(4.8, -14.6, -13.6, '#fr'))
    quien('dedo', [vp((-1.4, -6, -1.1), (1.4, 0.8, 1.3), '#ace'), vp((-1.7, -1.4, -1.5), (1.7, 1.2, 1.7), '#osc'), vp((-1.2, -11, -2.6), (1.2, -5, -0.6), '#ama', rot=('x', 22.5, (0, -5.4, -0.6))), vp((-0.8, -14, -4.6), (0.8, -9.6, -3), '#cro', rot=('x', 45, (0, -10, -3)))])
    # ------------------------------------------------ las patas, a lo largo de +z
    quien('femur', oc(4, -3.4, 3.4, '#osc', eje='x') + [vp((-2.6, -2.8, 1), (2.6, 2.8, 18), '#ama'), vp((-3, -1.4, 4), (3, 1.8, 15), '#pan'), vp((-3.2, -3.2, 8), (3.2, 3.2, 10), '#fr'), vp((-1, 2.6, 3), (1, 4.6, 16), '#cro'), vp((-1.4, 2.4, 2), (1.4, 5, 7), '#osc'),
                                                              vp((-0.8, -4, 4), (0.8, -2.6, 16), '#cob')] + oc(3.6, -3.8, 3.8, '#osc', (0, 20), eje='x') + oc(2.2, -4.4, 4.4, '#ace', (0, 20), eje='x'))
    quien('tibia', [vp((-2.8, -2.4, 0), (2.8, 3.2, 12), '#ama'), vp((-3.2, -2.8, 3), (3.2, 3.6, 5), '#ace'), vp((-2, -1.8, 11), (2, 2.2, 21), '#osc'), vp((-0.9, 2.6, 2), (0.9, 4.2, 15), '#cro'), vp((-2.4, -2.2, 17), (2.4, 2.6, 18.6), '#fr'), vp((-1.4, -1.4, 20), (1.4, 1.4, 24), '#cro'),
                    vp((-1.6, 3, 0), (1.6, 6, 3.4), '#ama', rot=('x', 22.5, (0, 3, 3)))])
    P = oc(2.6, 1.6, 4.4, '#osc') + oc(4.2, 0, 1.8, '#ace')
    for g in (0, 1, 2):
        dx, dz = ((0, 1), (0.87, -0.5), (-0.87, -0.5))[g]
        c = (dx * 5, dz * 5); P += [vp((c[0] - 1.6, 0, c[1] - 1.6), (c[0] + 1.6, 1.6, c[1] + 1.6), '#fr'), vp((dx * 7 - 1, 0, dz * 7 - 1), (dx * 7 + 1, 1, dz * 7 + 1), '#cro')]
    quien('pie', P)
    # ------------------------------------------------ el lanzamisiles y el misil
    E = [vp((-7, -5, -4), (7, 5, 3.4), '#ama'), vp((-7.4, -4, -4.4), (7.4, -2.4, 3.8), '#fr'), vp((-7.4, 2.4, -4.4), (7.4, 3.6, 3.8), '#ace'), vp((-3, -9, -1), (3, -4, 2), '#cro')]
    for i in range(3):
        for k in range(2):
            x, z = (i - 1) * 4.5, -2.2 + k * 3.8
            E += [vp((x - 1.6, 4.6, z - 1.6), (x + 1.6, 5.8, z + 1.6), '#osc'), vp((x - 1, 5.6, z - 1), (x + 1, 6, z + 1), '#luz', brillo='todo')]
    quien('lanzador', E)
    quien('misil', oc(1.5, -5, 4, '#ama', eje='z') + oc(1.7, -1, 0.6, '#fr', eje='z') + oc(1.1, 4, 5.8, '#luz', eje='z') + oc(0.6, 5.8, 7, '#cro', eje='z') + oc(1.2, -6, -5, '#osc', eje='z')
          + [vp((-3.4, -0.2, -5.4), (3.4, 0.2, -2.4), '#ace'), vp((-0.2, -3.4, -5.4), (0.2, 3.4, -2.4), '#ace')])


def build_rodador():
    T = dict(ARG); quien = lambda n, E: modelo('rodador_' + n, T, E)
    def media(s):
        """Media bola: anillos cada vez más pequeños."""
        E = []
        for r, y0, y1, tx in ((7.2, 0, 2.6, '#ama'), (6.4, 2.6, 4.8, '#pan' if s > 0 else '#ama'), (4.8, 4.8, 6.4, '#ace'), (2.6, 6.4, 7.3, '#osc')):
            a, b = (y0, y1) if s > 0 else (-y1, -y0); E += oc(r, a, b, tx)
        E += oc(7.5, 0 if s > 0 else -0.9, 0.9 if s > 0 else 0, '#fr')
        return E
    quien('arriba', media(1) + [vp((-1.4, 1, 6.6), (1.4, 2.4, 7.6), '#luz', brillo='todo'), vp((-0.5, 7, -0.5), (0.5, 7.8, 0.5), '#luz', brillo='todo')])
    quien('abajo', media(-1))
    quien('canon', oc(4, -2.4, 2.4, '#osc') + oc(1.7, 2, 8, '#ace', eje='z') + oc(2.2, 3.4, 5, '#fr', eje='z') + oc(2, 8, 9.4, '#cro', eje='z') + oc(1, 9.2, 9.7, '#luz', eje='z', brillo='todo') + [vp((-3.4, -1, -3), (-2, 1, 4), '#cob'), vp((2, -1, -3), (3.4, 1, 4), '#cob')])
    quien('pata', [vp((-1, -1, 0), (1, 1, 6), '#ace'), vp((-1.3, -8, 5), (1.3, 1, 7), '#osc'), vp((-1.8, -8.6, 4.4), (1.8, -7.4, 8.4), '#fr')])


# ====================================================================== los bloques
def hormigon(seed, base=5):
    """Hormigón visto: manchado, con las marcas de las tablas del encofrado."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = base + (h2(x // 3, y // 5, seed) > 0.7) - (h2(x, y, seed + 1) > 0.86) + (h2(x, y, seed + 2) > 0.93) - (h2(x // 2, 0, seed + 3) > 0.75 and y < 3 + h2(x, 1, seed) * 7)
            t.px(x, y, R(HORM, k))
    t.hline(0, 15, 15, R(HORM, base - 2)); t.vline(15, 0, 15, R(HORM, base - 1)); t.hline(0, 14, 0, R(HORM, base + 1))
    for x, y in ((3, 4), (12, 4), (3, 11), (12, 11)):
        t.px(x, y, R(HORM, base - 3))
    return t


def grietas(t, seed, r, n=2):
    for i in range(n):
        x, y = int(h2(i, 1, seed) * 12) + 2, 0
        while y < 16:
            t.px(x, y, R(r, 0)); t.px(x + 1, y, R(r, 7) if h2(x, y, seed) > 0.5 else None)
            if h2(x, y, seed + 2) > 0.8:
                for q in range(1, 4):
                    t.px(x + q, y + q // 2, R(r, 1))
            y += 1; x = max(1, min(14, x + (-1 if h2(i, y, seed + 1) < 0.36 else 1 if h2(i, y, seed + 1) > 0.64 else 0)))
    return t


def baldosa(rota):
    t = Tex()
    for y in range(16):
        for x in range(16):
            bx, by = x // 8, y // 8; k = 6 + ((bx + by) % 2) - (h2(x, y, 8400) > 0.9)
            t.px(x, y, R(HORM, k) if (bx + by) % 2 else shade(R(CYAN, 4), 0.35 + 0.04 * (h2(x, y, 8401) > 0.8)))
    for q in (7, 15):
        t.hline(0, 15, q, R(HORM, 2)); t.vline(q, 0, 15, R(HORM, 2))
    if rota:
        for x, y, w, h in ((0, 0, 4, 3), (9, 9, 5, 4), (4, 10, 2, 3)):
            for j in range(y, y + h):
                for i in range(x, x + w):
                    if h2(i, j, 8405) > 0.25:
                        t.px(i, j, R(HORM, 2 + (h2(i, j, 8406) > 0.6)))
        grietas(t, 8407, HORM, 1)
    return t


def oxidada():
    t = Tex()
    for y in range(16):
        for x in range(16):
            onda = 1 if x % 4 == 0 else -1 if x % 4 == 2 else 0
            r, b = (OXI, 4) if h2(x // 3, y // 3, 8410) + 0.35 * h2(x, y, 8411) > 0.62 else (ACE, 6)
            t.px(x, y, R(r, b + onda + (h2(x, y, 8412) > 0.85)))
    for x in (2, 10):
        t.px(x, 2, R(ACE, 9)); t.px(x, 13, R(ACE, 9))
    return t


def rejilla():
    t = Tex()
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                t.px(x, y, R(ACE, 6 if y % 4 == 0 and x % 4 else 7) if h2(x, y, 8420) > 0.12 else R(OXI, 4))
    t.border(0, 0, 15, 15, R(ACE, 8), R(ACE, 4))
    return t


FOSFORO = ramp('#04120a', '#072413', '#0c3d20', '#13602f', '#1f8a43', '#35b85c', '#6bff8a', '#c8ffd4')


def pantalla_fosforo(fr=0, tipo=0):
    """Pantallas de rayos catódicos: una onda o unas barras."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(FOSFORO, 1 if (x % 4 == 0 or y % 4 == 0) else 0))
    if tipo == 0:
        for x in range(16):
            y = 7.5 + 4.5 * math.sin((x + fr * 2) * 0.8) * (1 if (x + fr * 2) % 16 > 5 else 0.25); t.px(x, int(y), R(FOSFORO, 7)); t.px(x, int(y) + 1, R(FOSFORO, 4))
    else:
        for i in range(5):
            h = 3 + int(9 * abs(math.sin(i * 1.7 + fr * 0.8))); t.rect(1 + i * 3, 15 - h, 2 + i * 3, 14, R(FOSFORO, 5)); t.hline(1 + i * 3, 2 + i * 3, 15 - h, R(FOSFORO, 7))
    return t


def panel_frente(fr=0):
    """El armario de control: dos pantallas, botones de colores y una fila de luces."""
    t = plancha(ACE, 5, 8430, viejo=0.03); a = pantalla_fosforo(fr, 0); b = pantalla_fosforo(fr, 1)
    for ox, im in ((2, a), (9, b)):
        t.border(ox - 1, 1, ox + 5, 7, R(ACE, 1), R(ACE, 8))
        for y in range(5):
            for x in range(5):
                t.px(ox + x, 2 + y, im.get(x * 3, y * 3))
    for i, c in enumerate((RED, AMBER, GREEN, CYAN, AMBER, RED)):
        t.px(2 + i * 2, 9, R(c, 8 if (i + fr) % 3 else 4)); t.px(2 + i * 2, 10, R(c, 3))
    t.rect(2, 12, 6, 13, R(ACE, 2)); t.rect(3 + fr % 4, 12, 3 + fr % 4, 13, R(AMBER, 7)); t.rect(9, 12, 13, 13, R(ACE, 3)); t.px(9 + fr % 5, 12, R(RED, 8))
    return t


def corio(fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = math.sin(x * 0.9 + 2.2 * math.sin(y * 0.5 + fr * math.pi / 4)) + math.sin(y * 1.1 + x * 0.35 - fr * math.pi / 4) + (h2(x, y, 8440) - 0.5)
            t.px(x, y, R(FIRE, 9) if k > 1.35 else R(FIRE, 7) if k > 0.85 else shade(R(VERDEL, 5), -0.1) if k > 0.6 else R(ACE, 2 + (h2(x, y, 8441) > 0.6)) if k > -0.9 else R(ACE, 1))
    return t


def puerta_hoja(arriba, color):
    """Puerta acorazada con el lector de tarjetas de su color."""
    t = plancha(ACE, 6, 8450, remaches=False, viejo=0.05); t.border(0, 0, 15, 15, R(ACE, 8), R(ACE, 3)); t.border(1, 1, 14, 14, R(ACE, 4), R(ACE, 7))
    if arriba:
        t.rect(3, 3, 12, 7, R(ACE, 1)); t.rect(4, 4, 11, 6, (120, 200, 170, 120)); t.hline(4, 7, 4, (210, 255, 235, 160))
        t.rect(2, 10, 13, 13, R(color, 4)); t.hline(2, 13, 10, R(color, 6)); t.hline(2, 13, 13, R(color, 2))
        for x in range(2, 14, 4):
            for q in range(4):
                t.px(x + q // 2, 13 - q, R(ACE, 1)); t.px(x + 1 + q // 2, 13 - q, R(ACE, 1))
    else:
        t.rect(9, 1, 13, 7, R(ACE, 1)); t.border(9, 1, 13, 7, R(ACE, 3), R(ACE, 9)); t.rect(10, 2, 12, 3, R(color, 8)); t.hline(10, 12, 5, R(ACE, 0)); t.px(10, 6, R(GREEN, 6)); t.px(12, 6, R(RED, 6))
        t.rect(3, 9, 12, 13, R(ACE, 5)); recess(t, 3, 9, 12, 13, ACE, 5)
        for y in (10, 12):
            t.hline(4, 11, y, R(ACE, 2))
    return t


def cubo_igual(n, **k):
    model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(n)}, **k}); blockstate(n, {'variants': {'': B(n)}}); item_model(n, {'parent': 'voltaje:block/' + n})


def build_bloques():
    save(hormigon(8460), 'hormigon_central'); save(grietas(hormigon(8460), 8461, HORM, 3), 'hormigon_central_agrietado')
    t = hormigon(8460)
    f = franjas(HAZ, ACE, 8462, 0.04)
    for y in range(4, 12):
        for x in range(16):
            t.px(x, y, f.get(x, y))
    t.hline(0, 15, 3, R(HORM, 2)); t.hline(0, 15, 12, R(HORM, 2)); save(t, 'hormigon_franjas')
    save(baldosa(False), 'baldosa_central'); save(baldosa(True), 'baldosa_central_rota'); save(oxidada(), 'plancha_oxidada'); save(rejilla(), 'rejilla_metal')
    for n in ('hormigon_central', 'hormigon_central_agrietado', 'baldosa_central', 'baldosa_central_rota', 'plancha_oxidada'):
        cubo_igual(n)
    model('hormigon_franjas', {'parent': 'minecraft:block/cube_column', 'textures': {'side': V('hormigon_franjas'), 'end': V('hormigon_central')}}); blockstate('hormigon_franjas', {'variants': {'': B('hormigon_franjas')}}); item_model('hormigon_franjas', {'parent': 'voltaje:block/hormigon_franjas'})
    cubo_igual('rejilla_metal', render_type='minecraft:cutout')
    guardar_tira([corio(i) for i in range(8)], 'corio', 6); cubo_igual('corio')
    # el armario de control
    guardar_tira([panel_frente(i) for i in range(8)], 'panel_control', 5); save(panel_hundido(ACE, 5, 8431), 'panel_control_lado')
    model('panel_control', {'parent': 'minecraft:block/orientable', 'textures': {'front': V('panel_control'), 'side': V('panel_control_lado'), 'top': V('argos_oscura')}})
    blockstate('panel_control', {'variants': {f'facing={f}': B('panel_control', y=ry) for f, ry in {'north': 0, 'east': 90, 'south': 180, 'west': 270}.items()}}); item_model('panel_control', {'parent': 'voltaje:block/panel_control'})
    # el bidón: amarillo, con dos aros, el trébol y un charco verde en la tapa
    t = plancha(HAZ, 5, 8470, remaches=False, viejo=0.12)
    for y in (4, 5, 10, 11):
        t.hline(0, 15, y, R(HAZ, 7 if y in (4, 10) else 3))
    save(t, 'bidon_lado')
    t = Tex(); t.rect(0, 0, 15, 15, R(HAZ, 5))
    for y in range(16):
        for x in range(16):
            d, a = math.hypot(x - 7.5, y - 7.5), math.degrees(math.atan2(y - 7.5, x - 7.5)) % 120
            t.px(x, y, R(ACE, 0) if d < 1.4 or 2.6 < d < 6.6 and 0 < a < 60 else R(HAZ, 6) if d < 7.6 else R(ACE, 1))
    save(t, 'bidon_trebol')
    t = metal(ACE, 6, 8471); t.border(0, 0, 15, 15, R(ACE, 9), R(ACE, 3)); t.rect(4, 4, 8, 7, R(ACE, 1)); save(t, 'bidon_tapa')
    save(luz(R(VERDEL, 5), R(VERDEL, 6)), 'bidon_moco')
    q = lambda f, t_, tx, **k: vp(tuple(c - 8 for c in f), tuple(c - 8 for c in t_), tx, **k); oq = lambda r, y0, y1, tx, **k: oc(r, y0 - 8, y1 - 8, tx, **k)
    s_ = vp((-2.8, -2.6, -6.12), (2.8, 3, -5.9), '#tre', sin=('up', 'down', 'east', 'west')); s_['faces']['north']['uv'] = [0, 0, 16, 16]; s_['faces']['south']['uv'] = [0, 0, 16, 16]
    s2 = vp((-2.8, -2.6, 5.9), (2.8, 3, 6.12), '#tre', sin=('up', 'down', 'east', 'west')); s2['faces']['north']['uv'] = [0, 0, 16, 16]; s2['faces']['south']['uv'] = [0, 0, 16, 16]
    modelo('bidon_residuos', dict(lado='bidon_lado', tapa='bidon_tapa', tre='bidon_trebol', moco='bidon_moco', particle='bidon_lado'),
           oq(5.6, 0.4, 15.4, '#lado') + oq(6, 0, 1.2, '#tapa') + oq(6, 14.8, 16, '#tapa') + oq(5.95, 4.6, 5.6, '#lado') + oq(5.95, 10.4, 11.4, '#lado')
           + [q((6, 15.9, 3.6), (9, 16.4, 7), '#moco', brillo='todo'), q((6.6, 12, 1.8), (8, 16.2, 2.3), '#moco', brillo='todo'), q((8.4, 13.6, 1.8), (9.2, 16.2, 2.3), '#moco', brillo='todo'), s_, s2])
    blockstate('bidon_residuos', {'variants': {'': [B('bidon_residuos'), B('bidon_residuos', y=90), B('bidon_residuos', y=180), B('bidon_residuos', y=270)]}}); item_model('bidon_residuos', {'parent': 'voltaje:block/bidon_residuos'})
    # las puertas
    for n, c in (('amarilla', HAZ), ('roja', RED)):
        N = 'puerta_tarjeta_' + n; save(puerta_hoja(True, c), N + '_arriba'); save(puerta_hoja(False, c), N + '_abajo'); var = {}
        for half, h in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for op in (False, True):
                    m = f'{N}_{h}_{hinge}' + ('_open' if op else ''); model(m, {'parent': f'minecraft:block/door_{h}_{hinge}' + ('_open' if op else ''), 'render_type': 'minecraft:cutout', 'textures': {'top': V(N + '_arriba'), 'bottom': V(N + '_abajo')}})
                    for f, ry in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
                        gy = (ry + (0 if not op else 90 if hinge == 'left' else 270)) % 360
                        for pw in ('false', 'true'):
                            var[f'facing={f},half={half},hinge={hinge},open={str(op).lower()},powered={pw}'] = B(m, y=gy)
        blockstate(N, {'variants': var})
        im = Image.new('RGBA', (32, 32)); im.paste(puerta_hoja(True, c).img(), (8, 0)); im.paste(puerta_hoja(False, c).img(), (8, 16)); im.save(f'{px.OUT}/textures/item/{N}.png'); objeto(N)
    # la válvula: pegada a la pared del fondo (z = 16), con el volante mirando al norte
    save(metal(BLUE, 6, 8480), 'valvula_azul'); save(metal(RED, 6, 8481), 'valvula_rojo'); save(luz(R(CYAN, 7), R(CYAN, 9)), 'valvula_si'); save(liso(R(RED, 3), R(RED, 4)), 'valvula_no')
    def valvula(on):
        z = lambda a: 8 - a
        E = [vp((-6, -6, 6), (6, 6, 8), '#ace')] + [e for e in oc(4.4, 2, 6.4, '#azul', eje='z')] + oc(5, 4.6, 5.8, '#ace', eje='z') + oc(1.2, -1, 2.2, '#cro', eje='z')
        E += oc(2.6, -6.6, 6.6, '#azul', (0, 4), eje='x')[0:0] + [vp((-2.4, -7, 3), (2.4, 7, 6.4), '#azul'), vp((-3, -7, 2.6), (3, -5.4, 7), '#ace'), vp((-3, 5.4, 2.6), (3, 7, 7), '#ace')]
        for g in (0, 45):   # el volante
            r = ('z', g, (0, 0, 0)) if g else None
            for f, t_ in (((-2.3, 4.6, -0.8), (2.3, 5.8, 0.4)), ((-2.3, -5.8, -0.8), (2.3, -4.6, 0.4)), ((4.6, -2.3, -0.8), (5.8, 2.3, 0.4)), ((-5.8, -2.3, -0.8), (-4.6, 2.3, 0.4))):
                E.append(vp(f, t_, '#rojo', rot=r))
            E.append(vp((-0.6, -5, -0.6), (0.6, 5, 0.2), '#rojo', rot=r))
        E += [vp((-5, -0.6, -0.6), (5, 0.6, 0.2), '#rojo'), vp((-1.4, -1.4, -1.2), (1.4, 1.4, 0.4), '#cro'), vp((4, 4, 4.8), (5.6, 5.6, 6.2), '#testigo', brillo='todo')]
        return E
    for on in (True, False):
        modelo('valvula_refrigerante' + ('' if on else '_vacia'), dict(ace='argos_acero', azul='valvula_azul', rojo='valvula_rojo', cro='argos_cromo', testigo='valvula_si' if on else 'valvula_no', particle='argos_acero'), valvula(on))
    ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    blockstate('valvula_refrigerante', {'variants': {f'enabled={str(on).lower()},facing={f}': B('valvula_refrigerante' + ('' if on else '_vacia'), y=ry) for on in (True, False) for f, ry in ROT.items()}}); item_model('valvula_refrigerante', {'parent': 'voltaje:block/valvula_refrigerante'})
    # el emisor de la barrera: tres lentes en un poste pegado a la pared
    def barrera(on):
        E = [vp((-5, -8, 4), (5, 8, 8), '#osc'), vp((-4, -7.6, 3.4), (4, 7.6, 4.2), '#fr'), vp((-5.2, -8, 3.8), (-4, 8, 8), '#ace'), vp((4, -8, 3.8), (5.2, 8, 8), '#ace')]
        for y in (-5, 0, 5):
            E += oc(1.8, 2.6, 4, '#osc', (0, y), eje='z') + oc(1.1, 2.3, 2.8, '#lente', (0, y), eje='z', **({'brillo': 'todo'} if on else {}))
        return E
    for on in (True, False):
        modelo('barrera_laser' + ('' if on else '_apagada'), dict(ace='argos_acero', osc='argos_oscura', fr='argos_franjas', lente='argos_luz' if on else 'valvula_no', particle='argos_oscura'), barrera(on))
    blockstate('barrera_laser', {'variants': {f'facing={f},lit={str(on).lower()},triggered={al}': B('barrera_laser' + ('' if on else '_apagada'), y=ry) for on in (True, False) for al in ('false', 'true') for f, ry in ROT.items()}}); item_model('barrera_laser', {'parent': 'voltaje:block/barrera_laser'})
    # la luz de emergencia, mirando hacia arriba
    t = Tex(); t.rect(0, 0, 15, 15, (*R(RED, 5)[:3], 150)); t.border(0, 0, 15, 15, (*R(RED, 8)[:3], 210)); save(t, 'luz_emergencia_cristal')
    for on in (True, False):
        modelo('luz_emergencia' + ('' if on else '_apagada'), dict(osc='argos_oscura', ace='argos_acero', cr='luz_emergencia_cristal', b='argos_luz' if on else 'valvula_no', particle='argos_oscura'),
               oc(4, -8, -6.4, '#osc') + oc(3.4, -6.4, -5.6, '#ace') + oc(1.2, -5.6, -1.8, '#b', **({'brillo': 'todo'} if on else {})) + [vp((-0.4, -5.2, -1.6), (0.4, -2, 1.6), '#ace')] + oc(3, -5.8, -0.4, '#cr', sin=('down',)) + oc(3.3, -0.5, 0.2, '#osc'), rt='minecraft:translucent')
    GIRO = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'east': {'x': 90, 'y': 90}, 'west': {'x': 90, 'y': 270}}
    blockstate('luz_emergencia', {'variants': {f'facing={f},lit={str(on).lower()},powered={p}': B('luz_emergencia' + ('' if on else '_apagada'), **g) for on in (True, False) for p in ('false', 'true') for f, g in GIRO.items()}}); item_model('luz_emergencia', {'parent': 'voltaje:block/luz_emergencia'})
    # la consola: un pupitre con la pantalla inclinada y el botón rojo bajo su tapa
    guardar_tira([pantalla_fosforo(i, 0) for i in range(8)], 'consola_onda', 3); guardar_tira([pantalla_fosforo(i, 1) for i in range(8)], 'consola_barras', 5)
    E = [vp((-8, -8, -4), (8, 0, 8), '#pan'), vp((-8, -8, -5), (8, -6, 8), '#osc'), vp((-7.4, 0, -6.4), (7.4, 1.6, 8), '#ace'), vp((-8, -0.4, -7), (8, 0.6, -4), '#fr'), vp((-7.6, 1, 3), (7.6, 10, 8), '#ama', rot=('x', -22.5, (0, 1, 6)))]
    for x0, x1, tx in ((-6.4, 1.4, '#onda'), (2.4, 6.4, '#barras')):
        e = vp((x0, 2.6, 2.7), (x1, 8.6, 3.1), tx, rot=('x', -22.5, (0, 1, 6)), brillo=('north',)); e['faces']['north']['uv'] = [0, 0, 16, 16]; E.append(e)
    E += oc(1.7, 1.4, 2.2, '#osc', (4.2, -2.6)) + oc(1.3, 2, 3, '#luz', (4.2, -2.6), brillo='todo')
    for i in range(4):
        for j in range(2):
            E.append(vp((-6 + i * 1.9, 1.5, -4.6 + j * 2), (-4.7 + i * 1.9, 2.1, -3.4 + j * 2), ('#luz', '#cob', '#verde', '#cro')[(i + j) % 4]))
    E += [vp((-6, 1.5, 0), (1.4, 2, 1.4), '#cro')]
    modelo('consola_central', dict(ARG, onda='consola_onda', barras='consola_barras', verde='lab_luz_verde'), E)
    blockstate('consola_central', {'variants': {f'facing={f}': B('consola_central', y=ry) for f, ry in ROT.items()}}); item_model('consola_central', {'parent': 'voltaje:block/consola_central'})


# ====================================================================== los objetos
def build_objetos23b():
    for n, c in (('amarilla', HAZ), ('roja', RED)):
        pal = {'K': R(ACE, 0), 'c': R(c, 5), 'C': R(c, 7), 'd': R(c, 3), 'w': (236, 238, 232, 255), 'g': R(ACE, 7), 'n': R(ACE, 1), 'o': R(BRASS, 8), 'f': (214, 170, 130, 255)}
        pinta(['................', '................', '................', '..KKKKKKKKKKKK..', '.KCCCCCCCCCCCcK.', '.KCwwwwCCCCCCcK.', '.KCwffwCCnnnCcK.', '.KCwffwCCCCCCcK.', '.KCwggwCCnnnncK.', '.KCwwwwCCCCCCcK.', '.KnnnnnnnnnnnnK.', '.KCooCCCCCCnCcK.', '.KdddddddddddcK.', '..KKKKKKKKKKKK..', '................', '................'],
              pal, 'tarjeta_' + n); objeto('tarjeta_' + n)
    # el núcleo de Argos: una esfera al rojo dentro de su jaula
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 7.6:
                t.px(x, y, R(ACE, 1) if d > 6.8 else R(ACE, 7 if y < 7 else 5) if d > 5.8 else R(FIRE, 11) if d < 1.9 else R(FIRE, 9) if d < 3.4 else R(FIRE, 7) if d < 4.8 else R(FIRE, 5))
    for i in range(1, 15):
        if abs(i - 7.5) > 1.8:
            t.px(i, 7, R(ACE, 8)); t.px(i, 8, R(ACE, 4)); t.px(7, i, R(ACE, 8)); t.px(8, i, R(ACE, 4))
    t.img().save(f'{px.OUT}/textures/item/nucleo_argos.png'); objeto('nucleo_argos')
    for n in ('argos', 'rodador', 'zombi_irradiado'):
        item_model(n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
    # el Ojo: la lente de Argos con su empuñadura, en 3D
    E = oc(5, -3, 2, '#osc', (0, 3), eje='z') + oc(5.6, -2, 0.4, '#ama', (0, 3), eje='z') + oc(4.6, 1.8, 3.4, '#cro', (0, 3), eje='z') + oc(3, -5.6, -3, '#cob', (0, 3), eje='z')
    e = vp((-3.2, -0.2, 3), (3.2, 6.2, 3.7), '#ojo', brillo='todo'); e['faces']['south']['uv'] = [0, 0, 16, 16]; E.append(e)
    E += [vp((-1.3, -8, -3), (1.3, -1, 0.2), '#gom', rot=('x', -22.5, (0, -1, -1.4))), vp((-1.6, -2.8, -3.4), (1.6, -1, 3), '#ace'), vp((-0.5, -5.4, 0.4), (0.5, -2.6, 1.4), '#cro'), vp((-1, 7.8, -4), (1, 9.6, 2), '#fr'), vp((-0.5, 9.4, -3), (0.5, 10, 1), '#luz', brillo='todo')]
    for s in (-1, 1):
        E.append(vp((s * 5.4 - 0.8, 1.6, -4), (s * 5.4 + 0.8, 4.4, 1), '#cro'))
    disp = {'gui': {'rotation': [18, -48, 0], 'translation': [0.4, -1.2, 0], 'scale': [0.86, 0.86, 0.86]}, 'ground': {'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.8, 0.8, 0.8]},
            'thirdperson_righthand': {'rotation': [68, 180, 0], 'translation': [0, 3.6, 0.6], 'scale': [0.62, 0.62, 0.62]}, 'thirdperson_lefthand': {'rotation': [68, 180, 0], 'translation': [0, 3.6, 0.6], 'scale': [0.62, 0.62, 0.62]},
            'firstperson_righthand': {'rotation': [0, 184, 0], 'translation': [1.2, 3.4, -1.6], 'scale': [0.62, 0.62, 0.62]}, 'firstperson_lefthand': {'rotation': [0, 176, 0], 'translation': [1.2, 3.4, -1.6], 'scale': [0.62, 0.62, 0.62]}}
    modelo('ojo_argos', ARG, E, display=disp); item_model('ojo_argos', {'parent': 'voltaje:block/ojo_argos'})


def build_zombi():
    """La piel del zombi: el mono amarillo roto, las botas de goma y la carne que brilla."""
    im, br = np.zeros((64, 64, 4), np.uint8), np.zeros((64, 64, 4), np.uint8); CAR = ramp('#22330f', '#334b17', '#476720', '#5f862b', '#7ba53a', '#9bc352', '#bfe077', '#e0f7a8')
    def caja(u, v, w, h, d, f):
        """Las seis caras de una caja en el orden de las pieles; f(cara, x, y, ancho, alto) da el color."""
        for cara, x0, y0, a, b in (('arriba', u + d, v, w, d), ('abajo', u + d + w, v, w, d), ('der', u, v + d, d, h), ('frente', u + d, v + d, w, h), ('izq', u + d + w, v + d, d, h), ('detras', u + 2 * d + w, v + d, w, h)):
            for y in range(b):
                for x in range(a):
                    c, g = f(cara, x, y, a, b)
                    if c is not None:
                        im[y0 + y, x0 + x] = c
                    if g:
                        br[y0 + y, x0 + x] = (*g[:3], 255)
    carne = lambda x, y, s: R(CAR, 3 + (h2(x, y, s) > 0.6) - (h2(x, y, s + 1) > 0.75)); mono = lambda x, y, s: R(HAZ, 4 + (h2(x // 2, y // 2, s) > 0.6) - (h2(x, y, s + 1) > 0.82))
    def cabeza(c, x, y, a, b):
        col, g = carne(x, y, 8500), None
        if h2(x // 2, y // 2, 8502) > 0.8:
            col = g = R(CAR, 6)
        if c == 'frente':
            if y in (3, 4) and x in (1, 2, 5, 6):
                col = g = R(CAR, 7) if y == 4 else None; col = col or R(CAR, 0)
            if y == 6 and 2 <= x <= 5:
                col = R(CAR, 0) if x % 2 == 0 else (222, 226, 196, 255)
        if c in ('arriba',) or y == 0 and c != 'abajo':
            col, g = R(HAZ, 3 + (h2(x, y, 8503) > 0.5)), None
        return col, g
    def cuerpo(c, x, y, a, b):
        roto = h2(x // 2, y // 2, 8510) > 0.76
        if roto:
            v = h2(x, y, 8512) > 0.55; return (R(CAR, 6), R(CAR, 6)) if v else (carne(x, y, 8511), None)
        col = mono(x, y, 8513)
        if c in ('frente', 'detras') and y in (6, 7):
            col = (206, 210, 204, 255) if y == 6 else (160, 166, 162, 255)
        if c == 'frente' and 2 <= x <= 5 and 1 <= y <= 4:
            col = R(ACE, 1) if math.hypot(x - 3.5, y - 2.5) < 1.8 and (x + y) % 2 else R(HAZ, 7)
        return col, None
    def miembro(bota):
        def f(c, x, y, a, b):
            if y >= b - 4 and bota or c == 'abajo':
                return R(ACE, 1 + (h2(x, y, 8520) > 0.7)), None
            if h2(x // 2, y // 2, 8521 + bota) > 0.78 or not bota and y >= 8:
                v = h2(x, y, 8523) > 0.7; return (R(CAR, 6), R(CAR, 6)) if v else (carne(x, y, 8522), None)
            return ((206, 210, 204, 255) if y == 5 else mono(x, y, 8524)), None
        return f
    caja(0, 0, 8, 8, 8, cabeza); caja(16, 16, 8, 12, 4, cuerpo); caja(40, 16, 4, 12, 4, miembro(0)); caja(0, 16, 4, 12, 4, miembro(1))
    # la capucha, rota, en la capa de fuera
    def capucha(c, x, y, a, b):
        if c in ('frente',) and 1 <= x <= 6 and 1 <= y <= 6 or c == 'abajo' or h2(x // 2, y // 2, 8530) > 0.72:
            return None, None
        return R(HAZ, 5 + (h2(x, y, 8531) > 0.6) - (c == 'frente')), None
    caja(32, 0, 8, 8, 8, capucha)
    Image.fromarray(im, 'RGBA').save(f'{px.OUT}/textures/entity/zombi_irradiado.png'); Image.fromarray(br, 'RGBA').save(f'{px.OUT}/textures/entity/zombi_irradiado_brillo.png')


def argos_montado(baja=0.0, abre=0.0, sube=0.0, misil=0.0, pies=None):
    """Argos entero, con las patas dobladas como lo hace el juego (client/ArgosRenderer)."""
    from iconos_vehiculos import colocar
    rx = lambda a: np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    ry = lambda a: np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    rz = lambda a: np.array([[math.cos(a), -math.sin(a), 0], [math.sin(a), math.cos(a), 0], [0, 0, 1]])
    g = math.radians; m = []; alto = 24 - 15.2 * baja + 5 * sube; cab = g(24 * sube - 5 * abre)
    pon = lambda n, d, M=np.eye(3): m.append(colocar('voltaje:block/argos_' + n, (8, 8, 8), tuple(float(q) for q in d), M))
    C = rx(-cab); o = np.array([0, alto, 0.0]); T = o + C @ np.array([0, 5, 0.0])
    pon('chasis', o, C); pon('torso', T, C)
    N = T + C @ np.array([0, 12, 8.0]); pon('nucleo', N, C)
    for s, n in ((1, 'compuerta_i'), (-1, 'compuerta_d')):
        pon(n, N + C @ np.array([8 * s, 0, 2.0]), C @ ry(g(125 * abre * s)))
    pon('lanzador', T + C @ np.array([0, 17, -11.0]) + C @ rx(g(-18 + 18 * misil)) @ np.array([0, 7 * misil, 0]), C @ rx(g(-18 + 18 * misil)))
    pon('cabeza', T + C @ np.array([0, 21, 2.0]), C @ rx(g(8 + 14 * abre + 24 * sube * 0.6)))
    for s in (1, -1):
        h, c = (42, 22) if abre > 0.5 else (18 - 62 * sube, -58 + 24 * sube)
        A = C @ rz(g(7 * s)) @ rx(g(h)); p = T + C @ np.array([18 * s, 16, 3.0]); pon('brazo', p, A)
        p = p + A @ np.array([0, -13, 0.0]); A = A @ rx(g(c)); pon('antebrazo', p, A); p = p + A @ np.array([0, -15, 0.0])
        for k in range(3):
            B_ = A @ ry(g(120 * k + (0 if s > 0 else 180))); pon('dedo', p + B_ @ np.array([0, 0, 3.4]), B_ @ rx(g(-22)))
    l1, l2 = 20, 24
    for i, (x, z) in enumerate(((28, 24.8), (28, -24.8), (-28, -24.8), (-28, 24.8))):
        cad = np.array([0, alto, 0.0]) + C @ np.array([11 * (1 if x > 0 else -1), 0, 10.0 * (1 if z > 0 else -1)]); pie = np.array([x, 0, z], float)
        if z > 0 and sube:
            pie = pie * (1 - sube) + (cad + np.array([4.5 * (1 if x > 0 else -1), -5.6, 16])) * sube
        d = pie + np.array([0, 3, 0]) - cad; h = math.hypot(d[0], d[2]); L = min(max(np.linalg.norm(d), l2 - l1 + 0.8), l1 + l2 - 0.3)
        gi, cae = math.atan2(d[0], d[2]), math.atan2(d[1], h); a1 = cae + math.acos(max(-1, min(1, (l1 * l1 + L * L - l2 * l2) / (2 * l1 * L))))
        rh, r_ = math.cos(a1) * l1, math.sin(a1) * l1; a2 = math.atan2(math.sin(cae) * L - r_, math.cos(cae) * L - rh); G = ry(gi)
        pon('femur', cad, G @ rx(-a1)); q = cad + G @ np.array([0, r_, rh]); pon('tibia', q, G @ rx(-a2)); pon('pie', q + G @ np.array([0, math.sin(a2) * l2 - 3, math.cos(a2) * l2]), G)
    return m


def rodador_montado(abre=1.0):
    from iconos_vehiculos import colocar
    rx = lambda a: np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); ry = lambda a: np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    g = math.radians; m = []; y = 7.4 + 3 * abre; pon = lambda n, d, M=np.eye(3): m.append(colocar('voltaje:block/rodador_' + n, (8, 8, 8), tuple(float(q) for q in d), M))
    pon('abajo', (0, y, 0)); pon('arriba', (0, y + 6.5 * abre, -1.5 * abre), rx(g(-16 * abre)))
    if abre:
        pon('canon', (0, y + 3.4, 1))
        for i in range(3):
            pon('pata', np.array([0, y - 2, 0]) + ry(g(60 + 120 * i)) @ np.array([0, 0, 3.0]), ry(g(60 + 120 * i)))
    return m


def ver(salida):
    from render import render
    im = Image.new('RGBA', (1800, 1500), (40, 44, 52, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    n = argos_montado()
    pon(n, 0, 0, 900, yaw=325, pitch=14, scale=9.4, centro=(0, 32, 0)); pon(n, 900, 0, 620, yaw=0, pitch=4, scale=6.6, centro=(0, 32, 0)); pon(n, 1400, 0, 420, yaw=205, pitch=18, scale=4.6, centro=(0, 32, 0))
    pon(argos_montado(baja=1, abre=1), 900, 600, 460, yaw=330, pitch=14, scale=5, centro=(0, 24, 0)); pon(argos_montado(baja=0, sube=1), 1340, 480, 460, yaw=300, pitch=10, scale=4.8, centro=(0, 36, 0))
    pon(rodador_montado(1), 0, 900, 420, yaw=330, pitch=18, scale=14, centro=(0, 12, 0)); pon(rodador_montado(0), 380, 960, 320, yaw=330, pitch=18, scale=14, centro=(0, 8, 0))
    pon([('voltaje:block/argos_misil', 0, 0)], 660, 1000, 300, yaw=300, pitch=20, scale=16)
    im.convert('RGB').save(salida)
    # los bloques, en otra hoja
    im = Image.new('RGBA', (1640, 1180), (40, 44, 52, 255))
    L = ['hormigon_central', 'hormigon_central_agrietado', 'hormigon_franjas', 'baldosa_central', 'baldosa_central_rota', 'plancha_oxidada', 'rejilla_metal', 'corio', 'panel_control', 'bidon_residuos', 'valvula_refrigerante', 'valvula_refrigerante_vacia', 'barrera_laser',
         'luz_emergencia', 'consola_central', 'consola_central', 'ojo_argos']
    for i, n in enumerate(L):
        pon([('voltaje:block/' + n, 0, 0)], i % 6 * 270, i // 6 * 270, 270, yaw=-25 if n == 'ojo_argos' else 25 if i < 8 else 205, pitch=24, scale=10.5)
    for i, k in enumerate(('tarjeta_amarilla', 'tarjeta_roja', 'nucleo_argos', 'puerta_tarjeta_amarilla', 'puerta_tarjeta_roja')):
        q = Image.open(f'{px.OUT}/textures/item/{k}.png').convert('RGBA').resize((160, 160), 0); im.paste(q, (20 + i * 180, 830), q)
    for i, k in enumerate(('zombi_irradiado', 'zombi_irradiado_brillo')):
        q = Image.open(f'{px.OUT}/textures/entity/{k}.png').convert('RGBA').resize((320, 320), 0); im.paste(q, (960 + i * 330, 830), q)
    im.convert('RGB').save(salida.replace('.png', '_b.png'))


if __name__ == '__main__':
    import sys
    build_argos(); build_rodador(); build_bloques(); build_objetos23b(); build_zombi()
    if len(sys.argv) > 2:
        ver(sys.argv[2])

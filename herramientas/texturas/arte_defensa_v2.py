"""Texturas y modelos de lo nuevo de Voltaje: Defensa 0.2.0. Se ejecuta después de arte_defensa.py (usa sus materiales).
    python3 arte_defensa_v2.py
"""
import math
from arte_defensa import *
from arte_defensa import P2 as PAL2

ARENA = ramp('#1c160c', '#2e2514', '#453820', '#5e4d2d', '#79643c', '#947c4d', '#ad9462', '#c5ad7c', '#dac69b', '#ecdfbf')
LONA = ramp('#1e0907', '#33100d', '#4b1814', '#66221c', '#812d24', '#9b3a2e', '#b34c3c', '#c86650', '#da886f', '#eab39d')


# ====================================================================== francotiradora
def build_francotiradora():
    save(metal(ARENA, 5, 900), 'arena'); save(luz_plana(RED, 7), 'luz_mira')
    lente = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            lente.px(x, y, R(GRAPH, 6) if d > 7 else R(RED, 3 + int((7 - d) / 1.6)) if d > 1.2 else R(RED, 9))
    save(lente, 'lente_roja')
    cab = [
        cubo((6, 11, 3), (10, 14.6, 13), '#arena', uv=(1, 3)),
        cubo((5.6, 12.2, 5), (6, 13.8, 11.5), '#acero'), cubo((10, 12.2, 5), (10.4, 13.8, 11.5), '#acero'),
        cubo((5.4, 12.7, 6), (5.6, 13.3, 10.5), '#mira', glow=True), cubo((10.4, 12.7, 6), (10.6, 13.3, 10.5), '#mira', glow=True),
        # culata con hueco
        cubo((6.8, 13, 13), (9.2, 14.4, 17), '#graf'), cubo((6.8, 10.4, 15.8), (9.2, 13, 17.2), '#graf'), cubo((6.8, 10.4, 13), (9.2, 11.4, 15.8), '#graf'),
        # cargador
        cubo((6.8, 9.2, 5.5), (9.2, 11, 8.5), '#laton'), cubo((6.7, 9, 5.3), (9.3, 9.5, 8.7), '#osc'),
        # cañón largo con disipador y freno de boca
        cubo((7.3, 12.2, -11), (8.7, 13.6, 3), '#tubo'),
        cubo((6.6, 11.5, -2.5), (9.4, 14.3, 3), '#osc', uv=(4, 4)),
        cubo((6.4, 11.3, -1.8), (9.6, 14.5, -1.1), '#acero'), cubo((6.4, 11.3, 0), (9.6, 14.5, 0.7), '#acero'), cubo((6.4, 11.3, 1.7), (9.6, 14.5, 2.4), '#acero'),
        cubo((6.6, 11.5, -13.6), (9.4, 14.3, -11), '#acero', otras={'north': fc('#boca', uv=[0, 0, 16, 16])}),
        cubo((6.4, 12.3, -13), (9.6, 13.5, -12.2), '#graf'),
        # mira telescópica
        cubo((7.4, 14.6, 4.5), (8.6, 15.4, 5.5), '#graf'), cubo((7.4, 14.6, 9), (8.6, 15.4, 10), '#graf'),
        cubo((7, 15.2, 3), (9, 17.2, 11), '#tubo_a'),
        cubo((6.6, 14.8, 0.8), (9.4, 17.6, 3), '#graf', otras={'north': fc('#lente', uv=[0, 0, 16, 16], glow=True)}),
        cubo((6.8, 15, 11), (9.2, 17.4, 12.4), '#graf'), cubo((7.5, 17.2, 6), (8.5, 18, 7.2), '#laton'),
        # patas plegadas debajo del cañón
        cubo((6, 10.8, -4), (6.7, 11.5, 2), '#acero'), cubo((9.3, 10.8, -4), (10, 11.5, 2), '#acero'),
    ]
    torreta('torreta_francotiradora', ARENA, 6, cab, {'arena': 'arena', 'mira': 'luz_mira', 'lente': 'lente_roja'}, seed=901)


# ====================================================================== sónica
def bocina(fr=0):
    """El altavoz de frente: anillos que laten hacia fuera."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) * 0.6 + dist(x, y) * 0.4
            if d > 7:
                c = R(STEEL, 9 if x + y < 15 else 5)
            elif d < 1.6:
                c = R(PURPLE, 9)
            else:
                k = (d - fr * 0.5) % 2
                c = R(PURPLE, 6 if k < 0.7 else 3 if k < 1.4 else 2)
            t.px(x, y, c)
    return t


def build_sonica():
    fr = [bocina(f) for f in range(4)]
    save(strip(fr), 'bocina', anim={'frametime': 4}); save(luz_plana(PURPLE, 7), 'luz_morada')
    save(metal(PURPLE, 3, 905), 'morado')
    f = {'north': fc('#bocina', uv=[0, 0, 16, 16], glow=True)}
    cab = [
        cubo((5.8, 10.8, 6), (10.2, 15.2, 12), '#osc', uv=(2, 4)), cubo((6.4, 11.4, 12), (9.6, 14.6, 14), '#graf'),
        # la trompeta: cada anillo, más ancho
        cubo((5, 10, 3.6), (11, 16, 6), '#morado'), cubo((4, 9, 1), (12, 17, 3.6), '#osc', uv=(3, 3)),
        cubo((3.2, 8.2, -1), (12.8, 17.8, 1), '#morado'), cubo((2.8, 7.8, -1.8), (13.2, 18.2, -1), '#acero', otras=f),
        # bobinas a los lados y pilas detrás
        cubo((4.4, 11.6, 7), (5.8, 14.4, 11), '#cobre'), cubo((10.2, 11.6, 7), (11.6, 14.4, 11), '#cobre'),
        cubo((6.6, 15.2, 6.6), (7.6, 17, 11), '#luz', glow=True), cubo((8.4, 15.2, 6.6), (9.4, 17, 11), '#luz', glow=True),
        cubo((6.3, 15.2, 8), (9.7, 17.3, 9.2), '#acero'),
    ]
    save(metal(COPPER, 6, 906, vertical=True), 'cobre')
    torreta('torreta_sonica', PURPLE, 6, cab, {'bocina': 'bocina', 'luz': 'luz_morada', 'morado': 'morado', 'cobre': 'cobre'}, seed=907)


# ====================================================================== reparadora
def cruz():
    t = metal(CERAM, 6, 910)
    t.border(0, 0, 15, 15, R(CERAM, 7), R(CERAM, 3))
    t.rect(6, 3, 9, 12, R(GREEN, 6)); t.rect(3, 6, 12, 9, R(GREEN, 6))
    t.border(6, 3, 9, 12, R(GREEN, 8), R(GREEN, 5)); t.rect(5, 7, 10, 8, R(GREEN, 7))
    return t


def gel(fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x % 8, 0, 7, amp=1.8))
            t.px(x, y, R(GREEN, 5 + k + (2 if h2(x, (y + fr) % 16, 911) > 0.9 else 0)))
    return t


def build_reparadora():
    save(cruz(), 'cruz_verde'); save(strip([gel(f) for f in range(16)]), 'gel', anim={'frametime': 4})
    c = {f: fc('#cruz', uv=[0, 0, 16, 16]) for f in ('east', 'west')}
    cab = [
        cubo((5.2, 10.8, 5), (10.8, 15.2, 11.5), '#blanca', uv=(4, 7), otras=c), cubo((5.6, 11.2, 11.5), (10.4, 14.8, 13), '#osc'),
        # depósito de nanogel
        cubo((6.2, 15.2, 6), (9.8, 18.2, 10.5), '#gel', glow=True), cubo((5.9, 18.2, 5.7), (10.1, 18.9, 10.8), '#acero'),
        cubo((5.9, 15, 5.7), (10.1, 15.6, 10.8), '#acero'),
        # tres pinzas alrededor de la bola que emite el rayo
        cubo((4.4, 12.2, -0.5), (5.6, 13.8, 5.5), '#acero'), cubo((10.4, 12.2, -0.5), (11.6, 13.8, 5.5), '#acero'),
        cubo((7.3, 16, -0.5), (8.7, 17.2, 5.5), '#acero'), cubo((7.4, 14.8, 4.5), (8.6, 16, 5.5), '#acero'),
        cubo((5.6, 12.4, -1.2), (6.6, 13.6, 0.2), '#laton'), cubo((9.4, 12.4, -1.2), (10.4, 13.6, 0.2), '#laton'), cubo((7.4, 15, -1.2), (8.6, 16, 0.2), '#laton'),
        cubo((7, 12, -1.4), (9, 14, 0.6), '#verde', glow=True), cubo((7.5, 12.5, 0.6), (8.5, 13.5, 5), '#verde', glow=True),
        cubo((6, 11, 4.2), (10, 15, 5), '#osc'),
    ]
    torreta('torreta_reparadora', GREEN, 5, cab, {'blanca': 'chapa_blanca', 'cruz': 'cruz_verde', 'gel': 'gel', 'verde': 'luz_verde'}, seed=912)


# ====================================================================== tripulada
def cuero():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(COPPER, 2 + (1 if h2(x, y, 915) > 0.8 else 0) - (1 if x % 4 == 3 or y % 4 == 3 else 0)))
    for y in range(3, 16, 4):
        for x in range(3, 16, 4):
            t.px(x, y, R(BRASS, 7))
    return t


ASIENTO = [
    # columna, cojín y respaldo
    cubo((6, 10, 6), (10, 11, 10), '#osc'), cubo((3.6, 9.6, 4.6), (12.4, 10.4, 12.6), '#acero'),
    cubo((4, 10.4, 5), (12, 11.2, 12), '#cuero'),
    cubo((4, 11.2, 11.4), (12, 21, 12.4), '#cuero'), cubo((3.6, 10.4, 12.4), (12.4, 21.4, 13.2), '#oliva'),
    # el travesaño de atrás y los dos brazos que sujetan los cañones
    cubo((-2.6, 16.8, 13.2), (18.6, 18.4, 14.6), '#acero'),
    cubo((-2.6, 16.8, 6), (-1, 18.4, 13.2), '#acero'), cubo((17, 16.8, 6), (18.6, 18.4, 13.2), '#acero'),
    cubo((-2.2, 18.4, 7), (-1.4, 20.6, 9), '#laton'), cubo((17.4, 18.4, 7), (18.2, 20.6, 9), '#laton'),
    # escudo delantero: dos placas bajas con un hueco para mirar
    cubo((-1, 9, -6), (6.6, 18.6, -5), '#oliva', uv=(2, 3)), cubo((9.4, 9, -6), (17, 18.6, -5), '#oliva', uv=(4, 3)),
    cubo((6.6, 9, -5.9), (9.4, 15, -5.1), '#osc'),
    cubo((-1.2, 17.6, -6.2), (6.8, 18.8, -4.8), '#acero'), cubo((9.2, 17.6, -6.2), (17.2, 18.8, -4.8), '#acero'),
    cubo((-1.1, 9.6, -6.15), (6.6, 11, -5.95), '#aviso'), cubo((9.4, 9.6, -6.15), (17.1, 11, -5.95), '#aviso'),
    cubo((2, 9.4, -5), (3.4, 10.6, 5), '#acero'), cubo((12.6, 9.4, -5), (14, 10.6, 5), '#acero'),
    # palanca de mando
    cubo((7.5, 10.4, -3), (8.5, 15.4, -2), '#graf'), cubo((5.6, 15, -3), (10.4, 16, -2), '#graf'), cubo((7.6, 16, -2.9), (8.4, 16.5, -2.1), '#rojo', glow=True),
]


def canon_lateral(ox=0):
    return [
        cubo((6.4 + ox, 18.4, 2), (9.6 + ox, 21.8, 12), '#osc', uv=(2, 4)), cubo((6.8 + ox, 21.8, 3), (9.2 + ox, 22.6, 10), '#acero'),
        cubo((7.1 + ox, 19.3, -9.6), (8.9 + ox, 21.1, 2), '#tubo', otras={'north': fc('#boca', uv=[1, 1, 15, 15])}),
        cubo((6.7 + ox, 18.9, -5.6), (9.3 + ox, 21.5, -4.6), '#acero'), cubo((6.7 + ox, 18.9, -1.6), (9.3 + ox, 21.5, -0.6), '#acero'),
        cubo((6.6 + ox, 18.8, -9.2), (9.4 + ox, 21.6, -7.8), '#acero'),
        cubo((6.2 + ox, 14.6, 3.6), (9.8 + ox, 18.4, 9.4), '#caja'), cubo((7 + ox, 17.6, 3), (9 + ox, 19.4, 3.6), '#cinta'),
        cubo((6.6 + ox, 18.8, 12), (9.4 + ox, 21.4, 13), '#graf'),
    ]


def build_tripulada():
    save(cuero(), 'cuero')
    r, base, n = BRASS, 5, 'torreta_tripulada'
    save(base_lado(r, base, False, 917), f'{n}_lado'); save(base_top(r, base, 918), f'{n}_top')
    on = base_lado(r, base, True, 917)
    save(on, f'{n}_lado_on'); save(only_glow(on, lambda x, y: y == 2 and x not in (3, 12)), f'{n}_brillo')
    for s in ('', '_on'):
        tx = dict(BASE_TEX, side=f'{n}_lado{s}', top=f'{n}_top', particle=f'{n}_lado')
        els = base_elementos('#side')
        if s:
            tx['luz'] = f'{n}_brillo'
            els.append(box((2.98, 3, 2.98), (13.02, 8, 13.02), {f: fc('#luz', uv=[3, 0, 13, 5], glow=True) for f in LADOS}))
        modelo(n + s, tx, els)
    tc = dict(BASE_TEX, cuero='cuero', oliva='oliva', rojo='luz_roja', caja='caja_balas', cinta='cinta_balas')
    modelo(f'{n}_asiento', tc, ASIENTO); modelo(f'{n}_canones', tc, canon_lateral())
    modelo(f'{n}_item', dict(tc, side=f'{n}_lado', top=f'{n}_top', particle=f'{n}_lado'),
           base_elementos('#side') + ASIENTO + canon_lateral(-9) + canon_lateral(9),
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.44, 0.44, 0.44]}})
    objeto(n, f'{n}_item')
    blockstate(n, {'variants': {'activa=false': {'model': B(n)}, 'activa=true': {'model': B(n + '_on')}}})


# ====================================================================== cañón pesado
def plataforma():
    """La base entera vista desde arriba (48x48): acero con el borde de aviso y el carril donde gira el cañón."""
    t = Tex(48, 48)
    brushed(t, 0, 0, 47, 47, STEEL, 5, 920)
    for y in range(48):
        for x in range(48):
            d = math.hypot(x - 23.5, y - 23.5)
            if d < 13.5:
                c = R(GRAPH, 4 + (1 if h2(x, y, 921) > 0.85 else 0))
                if int(d) % 5 == 4:
                    c = R(GRAPH, 2)
                t.px(x, y, c)
            elif d < 14.5:
                t.px(x, y, R(STEEL, 2))
            elif d < 17.5:
                # carril dentado
                a = int((math.atan2(y - 23.5, x - 23.5) + math.pi) / (2 * math.pi) * 48)
                t.px(x, y, R(BRASS, 7 if a % 2 else 4) if d < 16.5 else R(BRASS, 8 if x + y < 47 else 3))
            elif d < 18.5:
                t.px(x, y, R(STEEL, 9 if x + y > 47 else 2))
    # borde de aviso y marco
    for i in range(48):
        for k in (2, 3):
            c = R(HAZ, 5) if ((i + k) // 3) % 2 else R(GRAPH, 1)
            for x, y in ((i, k), (i, 47 - k), (k, i), (47 - k, i)):
                if 2 <= x <= 45 and 2 <= y <= 45:
                    t.px(x, y, c)
    t.border(0, 0, 47, 47, R(STEEL, 9), R(STEEL, 3)); t.border(1, 1, 46, 46, R(STEEL, 7), R(STEEL, 4))
    t.border(4, 4, 43, 43, R(STEEL, 2), R(STEEL, 8))
    # esquinas: placas atornilladas
    for cx in (6, 36):
        for cy in (6, 36):
            bevel(t, cx, cy, cx + 5, cy + 5, STEEL, 6, brush=True, seed=922)
            for dx in (1, 3):
                for dy in (1, 3):
                    t.px(cx + dx, cy + dy, R(STEEL, 11))
    return t


def plataforma_lado():
    """Un lado entero (48x16)."""
    t = Tex(48, 16)
    brushed(t, 0, 0, 47, 15, STEEL, 5, 923)
    t.border(0, 0, 47, 15, R(STEEL, 9), R(STEEL, 2))
    for x in range(2, 46):
        t.px(x, 2, R(HAZ, 5) if (x // 3) % 2 else R(GRAPH, 1)); t.px(x, 3, R(HAZ, 4) if ((x + 1) // 3) % 2 else R(GRAPH, 1))
    for x0 in (3, 18, 33):
        recess(t, x0, 6, x0 + 11, 12, GRAPH, 4)
        for y in (8, 10):
            t.hline(x0 + 2, x0 + 9, y, R(GRAPH, 1)); t.hline(x0 + 2, x0 + 9, y + 1, R(GRAPH, 7))
    # tomas de energía
    for x in (15, 30):
        t.rect(x, 7, x + 1, 10, R(COPPER, 6)); t.px(x, 7, R(COPPER, 9))
    return t


def recorte(t, x0, y0, w=16, h=16):
    r = Tex(w, h); r.a = t.a[y0:y0 + h, x0:x0 + w].copy(); return r


def build_canon():
    top, lado = plataforma(), plataforma_lado()
    var = {}
    for x in range(3):
        save(recorte(lado, x * 16, 0), f'base_canon_lado_{x}')
    for i in range(9):
        x, z = i % 3, i // 3
        save(recorte(top, x * 16, z * 16), f'base_canon_top_{i}')
        # visto de frente, el norte y el este quedan al revés
        cols = {'south': x, 'north': 2 - x, 'west': z, 'east': 2 - z}
        tx = {f: V(f'base_canon_lado_{c}') for f, c in cols.items()}
        tx.update(up=V(f'base_canon_top_{i}'), down=V('acero_oscuro'), particle=V('acero'))
        model(f'base_canon_{i}', {'parent': 'minecraft:block/cube', 'textures': tx})
        var[f'pieza={i}'] = {'model': B(f'base_canon_{i}')}
    # suelta: una placa con un arco del carril
    s = Tex()
    brushed(s, 0, 0, 15, 15, STEEL, 5, 924)
    s.border(0, 0, 15, 15, R(STEEL, 9), R(STEEL, 2)); s.border(2, 2, 13, 13, R(STEEL, 2), R(STEEL, 8))
    for y in range(3, 13):
        for x in range(3, 13):
            d = dist(x, y)
            s.px(x, y, R(BRASS, 7 if (x + y) % 2 else 4) if 3.4 < d < 4.8 else R(GRAPH, 4) if d <= 3.4 else s.get(x, y))
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        bolt(s, x, y)
    save(s, 'base_canon_top')
    l = recorte(lado, 16, 0); l.border(0, 0, 15, 15, R(STEEL, 9), R(STEEL, 2)); save(l, 'base_canon_lado')
    model('base_canon', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': V('base_canon_top'), 'side': V('base_canon_lado'), 'bottom': V('acero_oscuro')}})
    var['pieza=9'] = {'model': B('base_canon')}
    blockstate('base_canon', {'variants': var}); objeto('base_canon', 'base_canon')

    # el bloque del cañón: la corona que gira sobre el carril
    n = 'canon_pesado'
    save(base_lado(HAZ, 3, False, 925), f'{n}_lado'); on = base_lado(HAZ, 3, True, 925); save(on, f'{n}_lado_on')
    save(only_glow(on, lambda x, y: y == 2 and x not in (3, 12)), f'{n}_brillo')
    save(aviso_grande(), 'canon_banda')

    def corona(side):
        return [cubo((-1, 0, -1), (17, 3, 17), '#osc'), cubo((0, 3, 0), (16, 6.4, 16), '#acero', otras={f: fc(side, uv=[0, 0, 16, 5]) for f in LADOS}),
                cubo((2, 6.4, 2), (14, 8.2, 14), '#osc')] + \
            [cubo((x, 0, z), (x + 3, 4.4, z + 3), '#acero', uv=(3, 3)) for x in (-2, 15) for z in (-2, 15)]
    for s_ in ('', '_on'):
        tx = dict(BASE_TEX, side=f'{n}_lado{s_}', particle=f'{n}_lado')
        els = corona('#side')
        if s_:
            tx['luz'] = f'{n}_brillo'
            els.append(box((-0.02, 3, -0.02), (16.02, 6.4, 16.02), {f: fc('#luz', uv=[0, 0, 16, 5], glow=True) for f in LADOS}))
        modelo(n + s_, tx, els)
    blockstate(n, {'variants': {'activa=false': {'model': B(n)}, 'activa=true': {'model': B(n + '_on')}}})

    # lo que se mueve va a escala 1.9: el eje queda a 9,7 px de alto en la horquilla y en el centro (8, 8, 8) del cuerpo
    horq = [cubo((2.5, 4.3, 2.5), (13.5, 5.4, 13.5), '#osc'),
            cubo((1.6, 5.4, 4.5), (3.4, 11.2, 11.5), '#acero', uv=(2, 4)), cubo((12.6, 5.4, 4.5), (14.4, 11.2, 11.5), '#acero', uv=(5, 4)),
            cubo((1.2, 8.6, 6.8), (1.6, 10.8, 9.2), '#laton'), cubo((14.4, 8.6, 6.8), (14.8, 10.8, 9.2), '#laton'),
            cubo((1.5, 5.4, 4.3), (3.5, 6.6, 11.7), '#banda'), cubo((12.5, 5.4, 4.3), (14.5, 6.6, 11.7), '#banda')]
    cuerpo = [cubo((3.6, 4.2, 3), (12.4, 11.8, 13), '#oliva', uv=(3, 5)), cubo((4.2, 11.8, 4), (11.8, 12.8, 12), '#acero'),
              cubo((3.4, 4, 2.4), (12.6, 12, 3.4), '#acero', uv=(2, 3)), cubo((4.4, 5, 13), (11.6, 11, 15.4), '#osc'),
              cubo((6.4, 6.6, 15.4), (9.6, 9.4, 16.4), '#graf'),
              # cilindros del retroceso encima y debajo
              cubo((4.6, 11.2, -4), (6, 12.6, 4), '#tubo_a'), cubo((10, 11.2, -4), (11.4, 12.6, 4), '#tubo_a'),
              cubo((4.8, 3.2, -2), (6, 4.4, 4), '#tubo_a'), cubo((10, 3.2, -2), (11.2, 4.4, 4), '#tubo_a'),
              # telémetro y pilotos
              cubo((11.8, 12.8, 5), (13.6, 14.6, 8), '#graf'), cubo((12.1, 13.1, 4.8), (13.3, 14.3, 5), '#rojo', glow=True),
              cubo((3.5, 6, 6), (3.6, 7, 11), '#ambar', glow=True), cubo((12.4, 6, 6), (12.5, 7, 11), '#ambar', glow=True)]
    tubo = [cubo((5.4, 5.4, -3), (10.6, 10.6, 3), '#osc', uv=(3, 3)), cubo((5.9, 5.9, -11), (10.1, 10.1, -3), '#tubo'),
            cubo((5.2, 5.2, -4.4), (10.8, 10.8, -3), '#acero'), cubo((5.6, 5.6, -8), (10.4, 10.4, -7), '#acero'),
            cubo((5, 5, -13.6), (11, 11, -10.6), '#acero', otras={'north': fc('#boca', uv=[0, 0, 16, 16])}),
            cubo((4.6, 6.4, -13), (11.4, 9.6, -11.4), '#graf'), cubo((5.3, 5.3, -2.4), (10.7, 10.7, -1), '#banda')]
    tm = dict(BASE_TEX, oliva='oliva', banda='canon_banda', rojo='luz_roja', ambar='luz_ambar')
    save(luz_plana(AMBER, 6), 'luz_ambar')
    modelo('canon_pesado_horquilla', tm, horq); modelo('canon_pesado_cuerpo', tm, cuerpo); modelo('canon_pesado_tubo', tm, tubo)

    def subir(els, dy):
        out = []
        for e in els:
            e = json.loads(json.dumps(e)); e['from'][1] += dy; e['to'][1] += dy; out.append(e)
        return out
    pie = [cubo((3, 2, 3), (13, 3.6, 13), '#osc'), cubo((3.8, 3.6, 3.8), (12.2, 4.4, 12.2), '#acero', uv=(2, 2)),
           cubo((-1, 0, -1), (17, 2, 17), '#acero', otras={**{f: fc('#banda', uv=[0, 0, 16, 2]) for f in LADOS}, 'up': fc('#osc', uv=[0, 0, 16, 16])})]
    modelo('canon_pesado_item', dict(tm, particle='acero'), pie + horq + subir(cuerpo + tubo, 1.7),
           display={'gui': {'rotation': [30, 225, 0], 'translation': [1.5, -0.5, 0], 'scale': [0.46, 0.46, 0.46]}})
    objeto('canon_pesado', 'canon_pesado_item')
    # el obús volando (punta al sur)
    modelo('obus_volando', dict(BASE_TEX, rojo='luz_roja', fuego='luz_fuego'), [
        cubo((5.6, 5.6, 2), (10.4, 10.4, 9), '#laton'), cubo((5.4, 5.4, 3), (10.6, 10.6, 4), '#osc'), cubo((5.6, 5.6, 9), (10.4, 10.4, 12), '#osc'),
        cubo((6.4, 6.4, 12), (9.6, 9.6, 14), '#rojo'), cubo((7.2, 7.2, 14), (8.8, 8.8, 15.4), '#rojo'), cubo((6.6, 6.6, 1), (9.4, 9.4, 2), '#fuego', glow=True)])


def aviso_grande():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HAZ, 5 if y % 5 < 3 else 4) if ((x + y) // 4) % 2 == 0 else R(GRAPH, 1))
    return t


# ====================================================================== muro de energía
def poste_lado(on, fr=0, seed=930):
    """Se ven las columnas 4-11: canalón de luz entre dos perfiles de acero."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.85 else 0)))
    t.vline(4, 0, 15, R(STEEL, 9)); t.vline(5, 0, 15, R(STEEL, 7)); t.vline(10, 0, 15, R(STEEL, 4)); t.vline(11, 0, 15, R(STEEL, 2))
    for y in range(16):
        k = (y + fr) % 8
        t.px(6, y, R(STEEL, 1)); t.px(9, y, R(STEEL, 8))
        for x in (7, 8):
            t.px(x, y, R(CYAN, (9 if k < 2 else 7 if k < 4 else 5) if on else 2))
    for y in (0, 15):
        t.hline(4, 11, y, R(STEEL, 9 if y == 0 else 2))
    for y in (3, 8, 13):                      # abrazaderas
        t.hline(4, 6, y, R(BRASS, 8)); t.hline(9, 11, y, R(BRASS, 5))
    return t


def poste_top(on):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, 931)
    t.border(4, 4, 11, 11, R(STEEL, 9), R(STEEL, 3))
    t.rect(6, 6, 9, 9, R(CYAN, 8 if on else 2)); t.border(6, 6, 9, 9, R(STEEL, 2), R(STEEL, 8))
    return t


def campo(fr=0):
    """Panal de luz medio transparente que ondula hacia arriba."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            # hexágonos que casan de un bloque a otro: borde donde los dos centros más cercanos están a la misma distancia
            ds = sorted(math.hypot((x + 0.5 - cx + 8) % 16 - 8, ((y + 0.5 - cy + 8) % 16 - 8) * 0.9)
                        for cx, cy in ((0, 0), (8, 0), (4, 8), (12, 8)))
            borde = ds[1] - ds[0] < 1.1
            ola = math.sin((y + fr) / 16 * 2 * math.pi) * 0.5 + 0.5
            c = R(CYAN, 9 if borde else 6)
            a = int((150 if borde else 58) * (0.75 + 0.5 * ola))
            t.a[y, x] = (c[0], c[1], c[2], min(210, a))
    return t


def build_campo():
    fr = [poste_lado(True, f) for f in range(8)]
    save(poste_lado(False), 'poste_energia_lado'); save(strip(fr), 'poste_energia_lado_on', anim={'frametime': 2})
    save(anim_glow(fr, lambda x, y: x in (7, 8) and 0 < y < 15), 'poste_energia_brillo', anim={'frametime': 2})
    save(poste_top(False), 'poste_energia_top'); save(poste_top(True), 'poste_energia_top_on')
    for s in ('', '_on'):
        els = [box((4, 0, 4), (12, 16, 12), {**{f: fc('#side', uv=[4, 0, 12, 16]) for f in LADOS}, 'up': fc('#top', 'up', uv=[4, 4, 12, 12]),
                                             'down': fc('#top', 'down', uv=[4, 4, 12, 12])})]
        for y in (2.4, 12.4):
            els.append(cubo((3.6, y, 3.6), (12.4, y + 1.2, 12.4), '#acero'))
        tx = dict(BASE_TEX, side='poste_energia_lado' + s, top='poste_energia_top' + s, particle='poste_energia_lado')
        if s:
            tx['g'] = 'poste_energia_brillo'
            els.append(box((3.98, 0, 3.98), (12.02, 16, 12.02), {f: fc('#g', uv=[4, 0, 12, 16], glow=True) for f in LADOS}))
            els.append(box((6.4, 16, 6.4), (9.6, 16.4, 9.6), {f: fc('#luz', uv=[0, 0, 3, 3], glow=True) for f in FACES if f != 'down'}))
            tx['luz'] = 'luz_cian'
        modelo('poste_energia' + s, tx, els)
    blockstate('poste_energia', {'variants': {'activa=false': {'model': B('poste_energia')}, 'activa=true': {'model': B('poste_energia_on')}}})
    objeto('poste_energia', 'poste_energia_on', {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.75, 0.75, 0.75]})
    save(strip([campo(f) for f in range(16)]), 'campo_energia', anim={'frametime': 2})
    for tope in range(4):
        # en las puntas se mete 4 px en el bloque del poste, que es más fino
        a, b = -4 if tope & 1 else 0, 20 if tope & 2 else 16
        partes = [(0, 16)] + ([(-4, 0)] if a < 0 else []) + ([(16, 20)] if b > 16 else [])
        els = []
        for x0, x1 in partes:
            u0, u1 = x0 % 16, x0 % 16 + (x1 - x0)
            els.append(box((x0, 0, 7), (x1, 16, 9), {'south': fc('#c', uv=[u0, 0, u1, 16], glow=True), 'north': fc('#c', uv=[u1, 0, u0, 16], glow=True),
                                                     'up': fc('#c', 'up', uv=[u0, 0, u1, 2], glow=True)}, shade=False))
        modelo(f'campo_energia_{tope}', {'c': 'campo_energia', 'particle': 'campo_energia'}, els, rt='minecraft:translucent')
    blockstate('campo_energia', {'variants': {f'axis={e},tope={t}': {'model': B(f'campo_energia_{t}'), **({'y': 90} if e == 'z' else {})}
                                              for e in 'xz' for t in range(4)}})


# ====================================================================== portón
def porton(izq, der, abajo, arriba):
    """Una pieza del portón vista de frente. Los lados que siguen no llevan marco, así entre todas parece una sola hoja."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5 + (1 if h2(y, 7, 940) > 0.88 else -1 if h2(y, 7, 940) < 0.12 else 0)
            # lamas horizontales de 8 px con el canto claro
            m = y % 8
            k += 3 if m == 0 else -3 if m == 7 else 0
            t.px(x, y, R(STEEL, k))
    # nervios verticales con remaches
    for x0 in (3, 11):
        for y in range(16):
            t.px(x0, y, R(STEEL, 8)); t.px(x0 + 1, y, R(STEEL, 6)); t.px(x0 + 2, y, R(STEEL, 2))
        for y in (3, 11):
            t.px(x0, y, R(STEEL, 12)); t.px(x0 + 1, y + 1, R(STEEL, 3))
    if not abajo:
        for y in range(11, 15):
            for x in range(16):
                t.px(x, y, R(HAZ, 5) if ((x + y) // 3) % 2 else R(GRAPH, 1))
        t.hline(0, 15, 10, R(STEEL, 2)); t.hline(0, 15, 15, R(RUBBER, 2))
    if not arriba:
        t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 1, R(STEEL, 7)); t.hline(0, 15, 2, R(STEEL, 6)); t.hline(0, 15, 3, R(STEEL, 1))
        for x in (1, 7, 13):
            t.px(x, 1, R(STEEL, 12)); t.px(x + 1, 2, R(STEEL, 3))
    if not izq:
        t.vline(0, 0, 15, R(STEEL, 10)); t.vline(1, 0, 15, R(STEEL, 7)); t.vline(2, 0, 15, R(STEEL, 1))
    if not der:
        t.vline(15, 0, 15, R(STEEL, 3)); t.vline(14, 0, 15, R(STEEL, 6)); t.vline(13, 0, 15, R(STEEL, 8))
    return t


def build_porton():
    var = {}
    for p in range(16):
        o, e, ab, ar = bool(p & 1), bool(p & 2), bool(p & 4), bool(p & 8)
        save(porton(o, e, ab, ar), f'porton_blindado_{p}')
    for p in range(16):
        # al mirar desde el norte, el oeste queda a la derecha: usa la pieza con los lados cambiados
        q = (p & 12) | (2 if p & 1 else 0) | (1 if p & 2 else 0)
        els = [box((0, 0, 4), (16, 16, 12), {'south': fc('#s', uv=[0, 0, 16, 16]), 'north': fc('#n', uv=[0, 0, 16, 16]),
                                             'west': fc('#osc', 'west', uv=[4, 0, 12, 16]), 'east': fc('#osc', 'east', uv=[4, 0, 12, 16]),
                                             'up': fc('#osc', 'up', uv=[0, 4, 16, 12]), 'down': fc('#osc', 'down', uv=[0, 4, 16, 12])})]
        modelo(f'porton_blindado_{p}', dict(BASE_TEX, s=f'porton_blindado_{p}', n=f'porton_blindado_{q}', particle='porton_blindado_15'), els)
        for eje, y in (('x', 0), ('z', 90)):
            # al girar 90 grados, el oeste del modelo pasa a ser el norte, y el este, el sur
            for fase in ('cerrado', 'mueve', 'abierto'):
                v = {'model': B(f'porton_blindado_{p}')}
                if y:
                    v['y'] = y
                var[f'axis={eje},fase={fase},pieza={p}'] = v
    blockstate('porton_blindado', {'variants': var})
    objeto('porton_blindado', 'porton_blindado_0', {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625, 0.625, 0.625]})


# ====================================================================== pinchos
AGUJEROS = [(x, z) for x in (3, 8, 13) for z in (3, 8, 13)]


def pinchos_top(on, fr=0):
    t = base_panel(STEEL, 5, 950)
    for x in range(2, 14):
        for z in (5, 10):
            t.px(x, z, R(CYAN, (8 if (x + fr) % 6 < 2 else 5) if on else 2)); t.px(z, x, R(CYAN, (8 if (x + fr) % 6 < 2 else 5) if on else 2))
    for cx, cy in AGUJEROS:
        cx, cy = min(cx, 12), min(cy, 12)
        t.rect(cx - 1, cy - 1, cx + 1, cy + 1, R(STEEL, 8)); t.rect(cx - 1, cy - 1, cx, cy, R(STEEL, 9))
        t.px(cx, cy, R(GRAPH, 0)); t.px(cx + 1, cy + 1, R(STEEL, 3)); t.px(cx, cy + 1, R(GRAPH, 1)); t.px(cx + 1, cy, R(GRAPH, 1))
    return t


def build_pinchos():
    ft = [pinchos_top(True, f) for f in range(6)]
    lados = base_panel(STEEL, 5, 951)
    vents(lados, 4, 5, 11, 10)
    lon = lados.copy()
    for t, k in ((lados, 2), (lon, 8)):
        t.hline(4, 11, 3, R(CYAN, k)); t.hline(4, 11, 12, R(CYAN, k))
    maquina('pinchos_electricos', lados, lon, pinchos_top(False), strip(ft), fondo(952), glow_lado=only_glow(lon, lambda x, y: y in (3, 12) and 4 <= x <= 11),
            glow_top=anim_glow(ft, lambda x, y: (y in (5, 10) or x in (5, 10)) and 2 <= x <= 13 and 2 <= y <= 13
                               and not any(abs(x - min(a, 12)) <= 1 and abs(y - min(b, 12)) <= 1 for a, b in AGUJEROS)), anim_top={'frametime': 3})
    els = []
    for cx, cz in AGUJEROS:
        cx, cz = min(cx, 12) + 0.6, min(cz, 12) + 0.6
        els += [cubo((cx - 0.75, 14, cz - 0.75), (cx + 0.75, 23, cz + 0.75), '#tubo_a'), cubo((cx - 0.5, 23, cz - 0.5), (cx + 0.5, 26.5, cz + 0.5), '#acero', uv=(7, 2)),
                cubo((cx - 0.25, 26.5, cz - 0.25), (cx + 0.25, 28.5, cz + 0.25), '#luz', glow=True)]
    modelo('pinchos_electricos_puntas', dict(BASE_TEX, luz='luz_cian'), els)


# ====================================================================== dron y señuelo
def camuflaje():
    t = metal(GRAPH, 5, 960)
    for y in range(16):
        for x in range(16):
            n = h2(x // 3, y // 2, 961)
            if n > 0.62:
                t.px(x, y, R(OLIVA, 4 if n > 0.8 else 5))
    t.border(0, 0, 15, 15, R(GRAPH, 7), R(GRAPH, 3))
    return t


def pista(on, fr=0):
    """La pista del hangar: una H y luces en las esquinas."""
    t = base_panel(STEEL, 4, 962)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 6:
                t.px(x, y, R(GRAPH, 4))
            if 5 < d < 6:
                t.px(x, y, R(HAZ, 5))
    for y in range(5, 11):
        t.px(5, y, R(CERAM, 7)); t.px(6, y, R(CERAM, 6)); t.px(9, y, R(CERAM, 7)); t.px(10, y, R(CERAM, 6))
    t.hline(6, 9, 7, R(CERAM, 7)); t.hline(6, 9, 8, R(CERAM, 5))
    for i, (x, y) in enumerate(((2, 2), (12, 2), (12, 12), (2, 12))):
        t.rect(x, y, x + 1, y + 1, R(GREEN, 9 if on and fr == i else 5 if on else 2))
    return t


def hangar_lado(on, fr=0):
    """Filas 10-15."""
    t = base_panel(STEEL, 5, 963)
    t.hline(0, 15, 10, R(STEEL, 9))
    for x in range(16):
        t.px(x, 11, R(HAZ, 5) if (x // 2) % 2 else R(GRAPH, 1))
    for i, x in enumerate(range(4, 12, 2)):
        t.px(x, 13, R(GREEN, 8 if on and fr >= i else 2)); t.px(x + 1, 13, R(GREEN, 6 if on and fr >= i else 1))
    t.hline(0, 15, 15, R(STEEL, 2))
    return t


def build_dron():
    save(camuflaje(), 'camuflaje')
    ojo = Tex(); ojo.rect(0, 0, 15, 15, R(RED, 4)); ojo.rect(4, 4, 11, 11, R(RED, 7)); ojo.rect(6, 6, 9, 9, R(RED, 9)); save(ojo, 'ojo_dron')
    diag = lambda a: {'origin': [8, 2.5, 8], 'axis': 'y', 'angle': a}
    els = [cubo((5, 1, 4), (11, 4, 12.4), '#camu', uv=(2, 2)), cubo((5.6, 4, 5), (10.4, 5, 10.5), '#graf'), cubo((6, 1.4, 12.4), (10, 3.8, 13.4), '#graf'),
           cubo((7, 1.6, 13.4), (9, 3.6, 13.8), '#ojo', glow=True), cubo((5.4, 5, 6), (6.2, 5.5, 9), '#verde', glow=True), cubo((9.8, 5, 6), (10.6, 5.5, 9), '#verde', glow=True),
           cubo((7.3, 2, -0.6), (8.7, 3, 16.6), '#acero', rot=diag(45)), cubo((7.3, 2.02, -0.6), (8.7, 3.02, 16.6), '#acero', rot=diag(-45)),
           # dos cañones láser debajo
           cubo((5.6, -0.6, 6), (6.8, 0.6, 14), '#tubo_a', otras={'south': fc('#ojo', uv=[4, 4, 12, 12], glow=True)}),
           cubo((9.2, -0.6, 6), (10.4, 0.6, 14), '#tubo_a', otras={'south': fc('#ojo', uv=[4, 4, 12, 12], glow=True)}),
           cubo((5.4, 0.4, 7), (10.6, 1, 10), '#osc')]
    for x in (2, 14):
        for z in (2, 14):
            els += [cubo((x - 1, 1.4, z - 1), (x + 1, 3.8, z + 1), '#graf'), cubo((x - 0.4, 3.8, z - 0.4), (x + 0.4, 4.6, z + 0.4), '#laton')]
    td = dict(BASE_TEX, camu='camuflaje', ojo='ojo_dron', verde='luz_verde')
    modelo('dron_centinela', td, els)
    pala = Tex()
    for y in range(16):
        for x in range(16):
            pala.px(x, y, R(GRAPH, 6 if y % 4 < 2 else 4))
    save(pala, 'pala')
    helice = [cubo((3.6, 4.2, 7.5), (12.4, 4.5, 8.5), '#pala'), cubo((7.5, 4.25, 3.6), (8.5, 4.55, 12.4), '#pala')]
    modelo('dron_centinela_helice', {'pala': 'pala', 'particle': 'pala'}, helice)

    fr, fl = [pista(True, f) for f in range(4)], [hangar_lado(True, f) for f in range(5)]
    save(pista(False), 'hangar_dron_top'); save(strip(fr), 'hangar_dron_top_on', anim={'frametime': 6})
    save(anim_glow(fr, lambda x, y: x in (2, 3, 12, 13) and y in (2, 3, 12, 13)), 'hangar_dron_top_brillo', anim={'frametime': 6})
    save(hangar_lado(False), 'hangar_dron_lado'); save(strip(fl), 'hangar_dron_lado_on', anim={'frametime': 8})
    base = None
    for s in ('', '_on'):
        e = [box((0, 0, 0), (16, 6, 16), {'up': fc('#top', uv=[0, 0, 16, 16]), 'down': fc('#m', 'down', uv=[0, 0, 16, 16]), **{f: fc('#side', uv=[0, 10, 16, 16]) for f in LADOS}})]
        for x in (0, 14):
            for z in (0, 14):
                e.append(cubo((x, 6, z), (x + 2, 7, z + 2), '#acero'))
        tx = dict(BASE_TEX, top='hangar_dron_top' + s, side='hangar_dron_lado' + s, particle='hangar_dron_lado')
        if s:
            tx['g'] = 'hangar_dron_top_brillo'
            e.append(box((0, 6, 0), (16, 6.02, 16), {'up': fc('#g', uv=[0, 0, 16, 16], glow=True)}))
        modelo('hangar_dron' + s, tx, e)
        base = base or e
    arriba = json.loads(json.dumps(els + [dict(h) for x in (2, 14) for z in (2, 14) for h in [
        cubo((x - 4.4, 4.2, z - 0.5), (x + 4.4, 4.5, z + 0.5), '#pala'), cubo((x - 0.5, 4.25, z - 4.4), (x + 0.5, 4.55, z + 4.4), '#pala')]]))
    for e in arriba:
        e['from'][1] += 7; e['to'][1] += 7
        if 'rotation' in e:
            e['rotation']['origin'][1] += 7
    modelo('hangar_dron_item', dict(td, top='hangar_dron_top', side='hangar_dron_lado', pala='pala', particle='hangar_dron_lado'), base + arriba,
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, 0.5, 0], 'scale': [0.56, 0.56, 0.56]}})
    objeto('hangar_dron', 'hangar_dron_item')
    blockstate('hangar_dron', {'variants': {'activa=false': {'model': B('hangar_dron')}, 'activa=true': {'model': B('hangar_dron_on')}}})


def senuelo_lado(on, fr=0):
    """Filas 11-15."""
    t = base_panel(STEEL, 5, 970)
    t.hline(0, 15, 11, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 2))
    for x in range(3, 13):
        t.px(x, 13, R(CYAN, (9 if (x - fr) % 5 == 0 else 5) if on else 2))
    return t


def senuelo_top(on):
    t = base_panel(STEEL, 5, 971)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.4:
                t.px(x, y, R(GRAPH, 3))
            if 4.4 < d < 5.4:
                t.px(x, y, R(BRASS, 7 if (x + y) % 2 else 4))
            if d < 3:
                t.px(x, y, R(CYAN, 9 - int(d) if on else 3))
    return t


def build_senuelo():
    fr = [senuelo_lado(True, f) for f in range(5)]
    save(senuelo_lado(False), 'senuelo_lado'); save(strip(fr), 'senuelo_lado_on', anim={'frametime': 3})
    save(anim_glow(fr, lambda x, y: y == 13 and 3 <= x <= 12), 'senuelo_brillo', anim={'frametime': 3})
    save(senuelo_top(False), 'senuelo_top'); save(senuelo_top(True), 'senuelo_top_on')
    holo = None
    for s in ('', '_on'):
        luz = '#luz'
        e = [box((1, 0, 1), (15, 5, 15), {'up': fc('#top', uv=[1, 1, 15, 15]), 'down': fc('#m', 'down', uv=[1, 1, 15, 15]), **{f: fc('#side', uv=[1, 11, 15, 16]) for f in LADOS}}),
             # aro de la lente y la lente
             cubo((4, 5, 4), (12, 6.4, 5.4), '#laton'), cubo((4, 5, 10.6), (12, 6.4, 12), '#laton'), cubo((4, 5, 5.4), (5.4, 6.4, 10.6), '#laton'), cubo((10.6, 5, 5.4), (12, 6.4, 10.6), '#laton'),
             cubo((5.4, 5, 5.4), (10.6, 5.9, 10.6), luz, glow=bool(s)), cubo((7, 5.9, 7), (9, 6.7, 9), luz, glow=bool(s))]
        for x in (0.6, 13.4):
            for z in (0.6, 13.4):
                e.append(cubo((x, 0, z), (x + 2, 5.6, z + 2), '#acero', uv=(3, 3)))
        tx = dict(BASE_TEX, side='senuelo_lado' + s, top='senuelo_top' + s, luz='luz_cian' if s else 'luz_apagada', particle='senuelo_lado')
        if s:
            tx['g'] = 'senuelo_brillo'
            e.append(box((0.98, 0, 0.98), (15.02, 5, 15.02), {f: fc('#g', uv=[1, 11, 15, 16], glow=True) for f in LADOS}))
            holo = e
        modelo('senuelo' + s, tx, e)
    # en el inventario, con el muñeco de luz encima
    t = Tex()
    for y in range(16):
        for x in range(16):
            c = R(CYAN, 8 if y % 3 else 10); t.a[y, x] = (c[0], c[1], c[2], 150)
    save(t, 'holograma')
    m = [cubo((6, 21, 6), (10, 25, 10), '#h', glow=True), cubo((6, 14.5, 7), (10, 20.8, 9), '#h', glow=True), cubo((4, 14.5, 7), (5.8, 20.8, 9), '#h', glow=True),
         cubo((10.2, 14.5, 7), (12, 20.8, 9), '#h', glow=True), cubo((6, 8, 7), (7.9, 14.3, 9), '#h', glow=True), cubo((8.1, 8, 7), (10, 14.3, 9), '#h', glow=True)]
    modelo('senuelo_item', dict(BASE_TEX, side='senuelo_lado', top='senuelo_top_on', luz='luz_cian', g='senuelo_brillo', h='holograma', particle='senuelo_lado'), holo + m,
           rt='minecraft:translucent', display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -2.5, 0], 'scale': [0.5, 0.5, 0.5]}})
    objeto('senuelo', 'senuelo_item')
    blockstate('senuelo', {'variants': {'activa=false': {'model': B('senuelo')}, 'activa=true': {'model': B('senuelo_on')}}})


# ====================================================================== objetos
PAL2.update(z=R(ARENA, 4), Z=R(ARENA, 7), x=R(OLIVA, 3))
PERFORANTE = ["................", "...........HS...", "..........HSS...", ".........HSSs...", ".......RHSSs....", "......rRRSs.....", "......bRRr......", ".....bBBr.......",
              "....bBBb........", "...bBBb.........", "..bBBb..........", "..dBb...........", "..ddd...........", "................", "................", "................"]
OBUS_ITEM = ["................", "............RR..", "...........RRRR.", "..........sRRRR.", ".........sSSRR..", "........sSSSs...", ".......bSSSs....", "......bBBSs.....",
             ".....bBBBb......", "....bBBBb.......", "...dBBBb........", "...ddBb.........", "...dddd.........", "....dd..........", "................", "................"]
MANDO_ITEM = ["...........H....", "...........S....", "...........S....", "..ssssssssssss..", "..sSSSSSSSSSSs..", "..sSkkkkkkkkSs..", "..sSkCkkkkCkSs..", "..sSkkkRRkkkSs..",
              "..sSkkkRRkkkSs..", "..sSkCkkkkCkSs..", "..sSkkkkkkkkSs..", "..sSSSSSSSSSSs..", "..sSaaSSSSRRSs..", "..sSaaSddSRRSs..", "..ssssssssssss..", "................"]


def build_objetos():
    for n, filas in (('bala_perforante', PERFORANTE), ('obus', OBUS_ITEM), ('mando_orbital', MANDO_ITEM)):
        save(icono(filas, PAL2), n, 'item'); objeto(n)
    for n in ('taladrador', 'escudero', 'dirigible'):
        item_model(f'{n}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
    # la bomba del dirigible (punta al sur)
    modelo('bomba_dirigible', dict(BASE_TEX, rojo='luz_roja'), [
        cubo((5, 5, 5), (11, 11, 12), '#graf'), cubo((5.8, 5.8, 12), (10.2, 10.2, 13.6), '#osc'), cubo((6.8, 6.8, 13.6), (9.2, 9.2, 14.6), '#rojo'),
        cubo((4.9, 4.9, 9), (11.1, 11.1, 10), '#aviso'), cubo((6, 6, 3), (10, 10, 5), '#osc'), cubo((3.6, 7.6, 1), (12.4, 8.4, 4.4), '#acero'),
        cubo((7.6, 3.6, 1), (8.4, 12.4, 4.4), '#acero')])


# ====================================================================== los enemigos (mismas medidas que sus modelos en Java)
def guardar_entidad(t, g, nombre):
    t.img().save(f'{px.OUT}/textures/entity/{nombre}.png'); g.img().save(f'{px.OUT}/textures/entity/{nombre}_brillo.png')


def tela(r, base, seed, extra=None):
    def f(cara, x, y, w, h):
        k = base + {'up': 1, 'north': 0, 'south': 0, 'east': -1, 'west': -1, 'down': -2}[cara]
        n = h2(x, y, seed)
        k += 1 if n > 0.86 else -1 if n < 0.14 else 0
        if y == h - 1 or x == w - 1:
            k -= 1
        c = R(r, k)
        if extra:
            c = extra(cara, x, y, w, h) or c
        return c
    return f


PIEL = ramp('#1a1712', '#2c261e', '#41382c', '#574b3b', '#6e604c', '#85755e', '#9c8b72', '#b3a28a')


def build_taladrador():
    t, g = Tex(64, 64), Tex(64, 64)

    def cara_(c, x, y, w, h):
        if c == 'north':
            if y == 3 and x in (1, 2, 5, 6):
                return R(AMBER, 9)
            if y == 4 and x in (1, 2, 5, 6):
                return R(AMBER, 6)
            if y in (5, 6) and 1 <= x <= 6:             # máscara de respirar
                return R(GRAPH, 5 if x % 2 else 2)
            if y == 7:
                return R(GRAPH, 3)
        return None
    caja_uv(t, 0, 0, 8, 8, 8, tela(PIEL, 4, 980, cara_))
    caja_uv(g, 0, 0, 8, 8, 8, lambda c, x, y, w, h: R(AMBER, 8) if c == 'north' and y in (3, 4) and x in (1, 2, 5, 6) else None)
    caja_uv(t, 32, 0, 8, 2, 8, lambda c, x, y, w, h: R(AMBER, 6 + (1 if x < w // 2 else 0) - (2 if c == 'down' or y == h - 1 and c != 'up' else 0) + (1 if c == 'up' and x in (3, 4) else 0)))
    caja_uv(t, 0, 0, 2, 2, 1, lambda c, x, y, w, h: R(AMBER, 9) if c == 'north' else R(GRAPH, 5))
    caja_uv(g, 0, 0, 2, 2, 1, lambda c, x, y, w, h: R(AMBER, 9) if c == 'north' else None)

    def pecho(c, x, y, w, h):
        if c in ('north', 'south'):
            if x in (2, 7) and y < 9:                   # correas
                return R(COPPER, 3 if y % 3 else 5)
            if y in (9, 10):
                return R(COPPER, 2) if x not in (4, 5) else R(BRASS, 7)
        if c in ('east', 'west') and y in (9, 10):
            return R(COPPER, 2)
        return None
    caja_uv(t, 0, 20, 10, 12, 6, tela(ARENA, 3, 981, pecho))

    def motor(c, x, y, w, h):
        if c == 'south':
            if 1 < x < w - 2 and 1 < y < 5:
                return R(GRAPH, 1 if y % 2 == 0 else 6)
            if y == 6 and x in (2, 3, 4, 5):
                return R(RED, 6)
        return None
    caja_uv(t, 32, 20, 8, 9, 4, chapa(4, 982, motor))
    caja_uv(g, 32, 20, 8, 9, 4, lambda c, x, y, w, h: R(RED, 5) if c == 'south' and y == 6 and x in (2, 3, 4, 5) else None)
    caja_uv(t, 0, 38, 6, 6, 5, chapa(6, 983, lambda c, x, y, w, h: (R(HAZ, 5) if (x + y) // 2 % 2 else R(GRAPH, 1)) if c not in ('north', 'south') and (y in (1, 2) if c in ('up', 'down') else x in (1, 2)) else None))
    # la broca: estrías en espiral
    for (u, v, w_, h_, d) in ((22, 38, 5, 5, 4), (40, 38, 3, 3, 4), (54, 38, 1, 1, 4)):
        caja_uv(t, u, v, w_, h_, d, lambda c, x, y, w, h: R(STEEL, 11 if (x + y) % 3 == 0 else 5 if (x + y) % 3 == 1 else 8))
    caja_uv(t, 0, 50, 3, 10, 3, tela(ARENA, 3, 984, lambda c, x, y, w, h: R(COPPER, 3 if y == 7 else 2) if y >= 7 else None))
    caja_uv(t, 16, 48, 4, 12, 4, tela(PIEL, 2, 985, lambda c, x, y, w, h: R(GRAPH, 4 if y == 8 else 2) if y >= 8 else R(ARENA, 6) if y == 3 and c == 'north' and x in (1, 2) else None))
    guardar_entidad(t, g, 'taladrador')


def build_escudero():
    t, g = Tex(64, 64), Tex(64, 64)
    azul = ramp('#0c0f1a', '#141a2b', '#1f283f', '#2c3856', '#3b4a6d', '#4d5f86', '#6379a0', '#7f95ba', '#a2b4d2', '#cbd7ea')

    def casco(c, x, y, w, h):
        if c == 'north':
            if y == 4 and 1 <= x <= 6 or y in (5, 6) and x in (3, 4):   # visera en T
                return R(CYAN, 9)
            if y in (3, 5) and 0 < x < 7 and x not in (3, 4):
                return R(GRAPH, 0)
        if c in ('north', 'south', 'up') and x in (3, 4) and (y < 3 or c == 'up'):
            return R(BRASS, 7 if x == 3 else 5)
        return None
    caja_uv(t, 0, 0, 8, 9, 8, chapa(4, 990, casco, r=azul))
    visera = lambda c, x, y, w, h: R(CYAN, 8) if c == 'north' and (y == 4 and 1 <= x <= 6 or y in (5, 6) and x in (3, 4)) else None
    caja_uv(g, 0, 0, 8, 9, 8, visera)

    def peto(c, x, y, w, h):
        if c == 'north':
            if abs(x - 4) + abs(y - 4) <= 1:
                return R(CYAN, 9 if x == 4 and y == 4 else 7)
            if abs(x - 4) + abs(y - 4) == 2:
                return R(BRASS, 6)
        if y in (9, 10):
            return R(COPPER, 2 if x % 3 else 4)
        return None
    caja_uv(t, 0, 18, 9, 12, 5, chapa(4, 991, peto, r=azul))
    caja_uv(g, 0, 18, 9, 12, 5, lambda c, x, y, w, h: R(CYAN, 7) if c == 'north' and abs(x - 4) + abs(y - 4) <= 1 else None)
    caja_uv(t, 32, 0, 5, 4, 6, chapa(6, 992, lambda c, x, y, w, h: R(BRASS, 6) if y == h - 1 and c not in ('up', 'down') else None, r=azul))
    caja_uv(t, 28, 18, 3, 12, 3, tela(azul, 2, 993, lambda c, x, y, w, h: R(STEEL, 6 if y != 8 else 9) if y >= 8 else None))
    caja_uv(t, 40, 18, 4, 12, 4, tela(azul, 2, 994, lambda c, x, y, w, h: R(STEEL, 9 if y == 7 else 5) if y >= 7 else None))

    def gen(c, x, y, w, h):
        if c == 'south':
            if x in (2, 3, 4) and 1 < y < 8:
                return R(CYAN, 9 if y % 2 else 6)
            if x in (1, 5) and 0 < y < 9:
                return R(COPPER, 6 if y % 2 else 4)
        return None
    caja_uv(t, 0, 36, 7, 10, 4, chapa(4, 995, gen))
    caja_uv(g, 0, 36, 7, 10, 4, lambda c, x, y, w, h: R(CYAN, 7 if y % 2 else 5) if c == 'south' and x in (2, 3, 4) and 1 < y < 8 else None)
    caja_uv(t, 22, 36, 1, 10, 1, lambda c, x, y, w, h: R(COPPER, 8 if y % 2 else 5))
    caja_uv(t, 28, 36, 3, 3, 3, lambda c, x, y, w, h: R(CYAN, 9 if (x + y) % 2 else 7))
    caja_uv(g, 28, 36, 3, 3, 3, lambda c, x, y, w, h: R(CYAN, 7 if (x + y) % 2 else 5))

    def escudo(c, x, y, w, h):
        if c == 'north':
            if x in (0, w - 1) or y in (0, h - 1):
                return R(BRASS, 8 if x == 0 or y == 0 else 4)
            if x == 4 or y == 6:
                return R(CYAN, 7)
            if (x, y) in ((2, 3), (6, 3), (2, 10), (6, 10)):
                return R(STEEL, 12)
        return None
    caja_uv(t, 0, 49, 9, 14, 1, chapa(5, 996, escudo, r=azul))
    caja_uv(g, 0, 49, 9, 14, 1, lambda c, x, y, w, h: R(CYAN, 5) if c == 'north' and 0 < x < w - 1 and 0 < y < h - 1 and (x == 4 or y == 6) else None)
    guardar_entidad(t, g, 'escudero')


def build_dirigible():
    t, g = Tex(256, 128), Tex(256, 128)

    def lona(c, x, y, w, h):
        """Lona roja y negra cosida a gajos, con parches."""
        lar = x if c in ('east', 'west') else y if c in ('up', 'down') else x
        alt = y if c not in ('up', 'down') else (0 if c == 'up' else 19)
        luz = {'up': 2, 'down': -2}.get(c, 1 - round(alt * 3 / max(1, h - 1)))
        k = 4 + luz + (1 if h2(x, y, 1000) > 0.9 else -1 if h2(x, y, 1000) < 0.1 else 0)
        if lar % 11 == 10:
            return R(LONA, k - 2)
        if lar % 11 == 0:
            return R(LONA, k + 1)
        if c in ('east', 'west') and 7 <= y <= 11:                # franja negra
            return R(GRAPH, 3 + luz + (1 if y == 7 else 0))
        # parches
        if h2(x // 5, y // 4, 1001) > 0.94:
            return R(COPPER, 4 + (0 if x % 5 and y % 4 else -2))
        return R(LONA, k)
    caja_uv(t, 0, 0, 22, 20, 44, lona)
    # calavera blanca en los costados
    CAL = ["..####..", ".######.", "########", "#..##..#", "#..##..#", "###..###", ".######.", "..#.#.#.", "..#.#.#."]
    for u0 in (18, 22 + 44 + 18):
        for j, f in enumerate(CAL):
            for i, ch in enumerate(f):
                if ch == '#':
                    t.px(u0 + i, 44 + 5 + j, R(CERAM, 6 if j < 6 else 5))
    caja_uv(t, 132, 0, 16, 14, 8, lona); caja_uv(t, 132, 22, 8, 8, 4, chapa(5, 1002, lambda c, x, y, w, h: R(BRASS, 7) if dist(x + 4, y + 4) < 2.4 and c in ('north', 'south') else None))
    caja_uv(t, 132, 40, 24, 22, 3, chapa(4, 1003))

    def gondola(c, x, y, w, h):
        if c in ('east', 'west') and 1 <= y <= 3 and x % 5 in (1, 2, 3):   # ventanas encendidas
            return R(AMBER, 8 if y < 3 else 6)
        if c == 'north' and 1 <= y <= 3 and 1 <= x <= w - 2 and x % 3:
            return R(AMBER, 8 if y < 3 else 6)
        if y == h - 2 and c not in ('up', 'down'):
            return R(HAZ, 4) if ((x + y) // 2) % 2 else R(GRAPH, 1)
        return None
    caja_uv(t, 0, 64, 10, 7, 24, chapa(4, 1004, gondola))
    caja_uv(g, 0, 64, 10, 7, 24, lambda c, x, y, w, h: R(AMBER, 6) if c in ('east', 'west') and 1 <= y <= 3 and x % 5 in (1, 2, 3)
            or c == 'north' and 1 <= y <= 3 and 1 <= x <= w - 2 and x % 3 else None)
    caja_uv(t, 68, 64, 2, 4, 2, lambda c, x, y, w, h: R(STEEL, 7 if x == 0 else 4))
    aleta = lambda c, x, y, w, h: R(GRAPH, 5) if x in (0, w - 1) or y in (0, h - 1) else R(LONA, 5 if (x + y) % 6 else 3)
    caja_uv(t, 90, 66, 1, 14, 12, aleta); caja_uv(t, 120, 66, 14, 1, 12, aleta)
    caja_uv(t, 180, 66, 4, 4, 8, chapa(5, 1005, lambda c, x, y, w, h: R(GRAPH, 1 if x % 2 else 6) if c in ('east', 'west') and 1 <= y <= 2 and 1 < x < 6 else None))
    caja_uv(t, 210, 66, 14, 2, 1, lambda c, x, y, w, h: R(BRASS, 7 if y == 0 else 4) if 5 < x < 8 else R(COPPER, 4 if y == 0 else 2))
    caja_uv(t, 210, 70, 2, 14, 1, lambda c, x, y, w, h: R(BRASS, 7 if x == 0 else 4) if 5 < y < 8 else R(COPPER, 4 if x == 0 else 2))
    caja_uv(t, 180, 80, 3, 3, 5, lambda c, x, y, w, h: R(RED, 6) if c == 'north' else R(GRAPH, 5 if y == 0 else 2))
    guardar_entidad(t, g, 'dirigible')


def build2():
    build_francotiradora(); build_sonica(); build_reparadora(); build_tripulada(); build_canon(); build_campo(); build_porton(); build_pinchos()
    build_dron(); build_senuelo(); build_objetos(); build_taladrador(); build_escudero(); build_dirigible()


if __name__ == '__main__':
    build2()
    print('ok', len(WRITTEN), 'texturas')

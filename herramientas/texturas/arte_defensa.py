"""Texturas y modelos de Voltaje: Defensa (el segundo mod). Mismo estilo que Voltaje: acero, paneles hundidos, brillos.
    python3 arte_defensa.py
"""
import px
import os
px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'defensa', 'src', 'main', 'resources',
                                      'assets', 'voltaje_defensa'))
from px import *
from geo import *
import arte_maq


def V(n):
    """Una textura de este mod. El marco de acero es el de Voltaje, que siempre está instalado."""
    return n if ':' in n else 'voltaje:block/marco' if n == 'marco' else f'voltaje_defensa:block/{n}'


arte_maq.V = V
from arte_kin import base_panel
from arte_maq import framed_model, only_glow, anim_glow, cylx
from arte_granja import led, fondo
from arte_v11 import dist, icono, PAL
from arte_v14 import arreglar_uv
import math

LADOS = ('north', 'south', 'east', 'west')
GRAPH = ramp('#08090b', '#0e1013', '#15181c', '#1d2126', '#262b31', '#31373e', '#3e454d', '#4d555e', '#616a74')
OLIVA = ramp('#0f1208', '#1a1f0f', '#272e17', '#363f20', '#46522a', '#586635', '#6c7c43', '#839454', '#9dad6c', '#bbc88e')
HIELO = ramp('#0a1a2a', '#12304a', '#1c4a6c', '#2a6890', '#3f8ab4', '#5cabd2', '#84cbe8', '#b0e4f6', '#dcf6ff', '#ffffff')


def modelo(nombre, tex, els, rt='minecraft:cutout', parent='minecraft:block/block', display=None):
    model(nombre, block_model({k: V(v) for k, v in tex.items()}, arreglar_uv(els), parent=parent, render_type=rt, display=display))


def blockstate(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def B(n):
    return f'voltaje_defensa:block/{n}'


def objeto(nombre, padre=None, gui=None):
    if padre:
        item_model(nombre, {'parent': B(padre), **({'display': {'gui': gui}} if gui else {})})
    else:
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_defensa:item/{nombre}'}})


def cubo(a, b, tex, uv=None, glow=False, quita=(), otras=None, rot=None):
    """Una caja con la misma textura en todas las caras. uv: (x, y) desde dónde coge cada cara, del tamaño justo."""
    f = {}
    dx, dy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    tam = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    for c in FACES:
        if c in quita:
            continue
        w, h = min(16, tam[c][0]), min(16, tam[c][1])
        ux, uy = uv or (0, 0)
        ux, uy = min(ux, 16 - w), min(uy, 16 - h)
        f[c] = fc(tex, uv=[round(v, 3) for v in (ux, uy, ux + w, uy + h)], glow=glow)
    f.update(otras or {})
    return box(a, b, f, rot=rot)


def maquina(nombre, lado, lado_on, top, top_on, bottom, glow_lado=None, glow_top=None, anim=None, anim_top=None):
    save(lado, nombre + '_lado'); save(top, nombre + '_top'); save(bottom, nombre + '_bottom')
    save(lado_on, nombre + '_lado_on', anim=anim); save(top_on, nombre + '_top_on', anim=anim_top or anim)
    ov = {}
    if glow_lado is not None:
        save(glow_lado, nombre + '_lado_brillo', anim=anim)
        ov.update({f: nombre + '_lado_brillo' for f in LADOS})
    if glow_top is not None:
        save(glow_top, nombre + '_top_brillo', anim=anim_top or anim)
        ov['up'] = nombre + '_top_brillo'
    for on in (False, True):
        s = '_on' if on else ''
        caras = {f: nombre + '_lado' + s for f in LADOS}
        caras.update(up=nombre + '_top' + s, down=nombre + '_bottom', particle=nombre + '_lado')
        framed_model(nombre + s, caras, overlays=ov if on and ov else None)
    blockstate(nombre, {'variants': {'activa=false': {'model': B(nombre)}, 'activa=true': {'model': B(nombre + '_on')}}})
    objeto(nombre, nombre)


# ====================================================================== materiales comunes
def metal(r, base, seed, vertical=False):
    t = Tex()
    brushed(t, 0, 0, 15, 15, r, base, seed, vertical=vertical)
    return t


def tubo_tex(r=GRAPH, base=4):
    """Cilindro tumbado: claro arriba y oscuro abajo, con un aro cada poco."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = [2, 1, 0, -1][y % 4]
            t.px(x, y, R(r, base + k + (1 if x % 5 == 0 else 0)))
    return t


def aviso_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HAZ, 5 if y % 4 < 2 else 4) if ((x + y) // 2) % 2 == 0 else R(GRAPH, 1))
    return t


def boca_tex(r):
    """La boca de un cañón vista de frente: agujero negro con el borde brillante."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(GRAPH, 0) if d < 4.5 else R(GRAPH, 2) if d < 5.5 else R(r, 9 if x + y < 15 else 6) if d < 7 else R(r, 5))
    return t


def build_comunes():
    save(metal(STEEL, 6, 700), 'acero'); save(metal(STEEL, 4, 701), 'acero_oscuro'); save(metal(GRAPH, 4, 702), 'grafito')
    save(tubo_tex(), 'tubo'); save(tubo_tex(STEEL, 7), 'tubo_acero'); save(aviso_tex(), 'aviso')
    save(boca_tex(STEEL), 'boca')


# ====================================================================== torretas: base y horquilla
def base_lado(r, base, on, seed):
    """Lado de la base (dos trozos): filas 0-7 el cuerpo, 13-15 el pie."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 5 + (1 if h2(x, y, seed) > 0.82 else 0)))
    # cuerpo (10x5): panel hundido con la banda de color
    t.hline(0, 15, 0, R(STEEL, 9)); t.hline(0, 15, 4, R(STEEL, 2))
    for x in range(16):
        t.px(x, 2, R(r, base + 3 if on else base - 1)); t.px(x, 1, R(STEEL, 3)); t.px(x, 3, R(STEEL, 7))
    for x in (3, 12):
        t.vline(x, 0, 4, R(STEEL, 8)); t.px(x, 2, R(STEEL, 10))
    # anillo giratorio (filas 6-7)
    for x in range(16):
        t.px(x, 6, R(STEEL, 9 if x % 2 else 6)); t.px(x, 7, R(STEEL, 3 if x % 2 else 5))
    # pie (filas 13-15)
    t.hline(0, 15, 13, R(STEEL, 9))
    for x in range(16):
        t.px(x, 14, R(HAZ, 5) if (x // 2) % 2 == 0 else R(STEEL, 1))
    t.hline(0, 15, 15, R(STEEL, 2))
    return t


def base_top(r, base, seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            c = R(STEEL, 6 + (1 if h2(x, y, seed) > 0.85 else 0))
            if 4.6 < d < 5.8:
                c = R(r, base if (x + y) % 2 else base - 1)
            elif d <= 4.6:
                c = R(GRAPH, 3)
            t.px(x, y, c)
    t.border(1, 1, 14, 14, R(STEEL, 9), R(STEEL, 3))
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        bolt(t, x, y)
    return t


def base_elementos(lado, brillo=None):
    els = [
        # pie con las esquinas recortadas
        box((1, 0, 2), (15, 3, 14), {'up': fc('#top', uv=[1, 2, 15, 14]), 'down': fc('#m', 'down', uv=[0, 0, 14, 12]),
                                     **{f: fc('#side', uv=[1, 13, 15, 16]) for f in LADOS}}),
        box((2, 0, 1), (14, 2.99, 15), {'up': fc('#top', uv=[2, 1, 14, 15]), 'down': fc('#m', 'down', uv=[0, 0, 12, 14]),
                                        **{f: fc('#side', uv=[2, 13, 14, 16]) for f in LADOS}}),
        box((3, 3, 3), (13, 8, 13), {'up': fc('#top', uv=[3, 3, 13, 13]), **{f: fc('#side', uv=[3, 0, 13, 5]) for f in LADOS}}),
        box((4, 8, 4), (12, 10, 12), {'up': fc('#osc', uv=[0, 0, 8, 8]), **{f: fc('#side', uv=[4, 6, 12, 8]) for f in LADOS}}),
    ]
    # refuerzos en las esquinas
    for x in (2.5, 12):
        for z in (2.5, 12):
            els.append(cubo((x, 3, z), (x + 1.5, 7, z + 1.5), '#acero', uv=(int(x), 0)))
    return els


HORQUILLA = [
    cubo((4, 10, 4), (12, 11, 12), '#osc'),
    cubo((2.5, 10, 6), (4, 15, 10), '#acero', uv=(2, 2)),
    cubo((12, 10, 6), (13.5, 15, 10), '#acero', uv=(5, 2)),
    # ejes
    cubo((1.9, 12, 7), (2.5, 14, 9), '#laton'),
    cubo((13.5, 12, 7), (14.1, 14, 9), '#laton'),
]
BASE_TEX = {'acero': 'acero', 'osc': 'acero_oscuro', 'graf': 'grafito', 'tubo': 'tubo', 'tubo_a': 'tubo_acero', 'aviso': 'aviso',
            'boca': 'boca', 'laton': 'laton', 'm': 'marco', 'particle': 'acero'}


def torreta(nombre, r, base, cabeza, texturas, extra=(), seed=710):
    """Base (apagada y encendida), cabeza suelta y el modelo del objeto con todo junto."""
    save(base_lado(r, base, False, seed), f'{nombre}_lado'); save(base_top(r, base, seed + 1), f'{nombre}_top')
    on = base_lado(r, base, True, seed)
    save(on, f'{nombre}_lado_on')
    save(only_glow(on, lambda x, y: y == 2 and x not in (3, 12)), f'{nombre}_brillo')
    for s in ('', '_on'):
        tx = dict(BASE_TEX, side=f'{nombre}_lado{s}', top=f'{nombre}_top', particle=f'{nombre}_lado')
        els = base_elementos('#side')
        if s:
            tx['luz'] = f'{nombre}_brillo'
            els.append(box((2.98, 3, 2.98), (13.02, 8, 13.02), {f: fc('#luz', uv=[3, 0, 13, 5], glow=True) for f in LADOS}))
        modelo(nombre + s, tx, els)
    tc = dict(BASE_TEX, **texturas)
    modelo(f'{nombre}_cabeza', tc, cabeza)
    todo = dict(tc, side=f'{nombre}_lado', top=f'{nombre}_top', particle=f'{nombre}_lado')
    modelo(f'{nombre}_item', todo, base_elementos('#side') + HORQUILLA + cabeza + list(extra),
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -1, 0], 'scale': [0.56, 0.56, 0.56]}})
    objeto(nombre, f'{nombre}_item')
    blockstate(nombre, {'variants': {'activa=false': {'model': B(nombre)}, 'activa=true': {'model': B(nombre + '_on')}}})


def caja_balas():
    t = metal(OLIVA, 5, 720)
    t.border(0, 0, 7, 7, R(OLIVA, 8), R(OLIVA, 2))
    for x in (2, 4):
        t.vline(x, 2, 5, R(BRASS, 8)); t.px(x, 2, R(COPPER, 7)); t.vline(x + 1, 2, 5, R(BRASS, 5))
    return t


def cinta_balas():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BRASS, 8 if y % 2 == 0 else 4) if x % 4 != 3 else R(GRAPH, 2))
    return t


def canones():
    els = []
    # seis cañones alrededor del eje (8, 13)
    for i in range(6):
        a = i * math.pi / 3
        cx, cy = 8 + 1.55 * math.cos(a), 13 + 1.55 * math.sin(a)
        els.append(cubo((round(cx - 0.55, 3), round(cy - 0.55, 3), -6), (round(cx + 0.55, 3), round(cy + 0.55, 3), 5), '#tubo',
                        otras={'north': fc('#boca', uv=[2, 2, 14, 14])}))
    for z in (-4.5, 0.5):
        els.append(cubo((5.7, 10.7, z), (10.3, 15.3, z + 1), '#acero', uv=(3, 3)))
    els.append(cubo((7.4, 12.4, -4), (8.6, 13.6, 5), '#graf'))
    return els


def build_ametralladora():
    save(metal(BRASS, 6, 703), 'laton')
    save(caja_balas(), 'caja_balas'); save(cinta_balas(), 'cinta_balas')
    cab = [
        cubo((5, 10.8, 4.5), (11, 15.5, 12), '#osc', uv=(2, 4)),
        cubo((5.5, 15.5, 5.5), (10.5, 16.3, 11), '#acero'),                 # tapa
        cubo((5.4, 11.2, 12), (10.6, 15, 13.5), '#graf'),                   # culata
        cubo((7.5, 16.3, 6), (8.5, 17.8, 7.5), '#graf'),                    # mira
        cubo((7.6, 16.8, 5.9), (8.4, 17.6, 6), '#rojo', glow=True),
        # caja de munición a un lado, con la cinta que entra en el arma
        cubo((11, 10.2, 6), (12, 13, 10.5), '#cinta'),
        cubo((4.4, 11.6, 5), (5, 14.6, 11), '#aviso'),
        cubo((11, 13, 5), (11.6, 14.6, 11), '#aviso'),
    ]
    tx = {'cinta': 'cinta_balas', 'caja': 'caja_balas', 'rojo': 'luz_roja'}
    modelo('torreta_ametralladora_canones', dict(BASE_TEX), canones())
    torreta('torreta_ametralladora', AMBER, 6, cab, tx, extra=canones(), seed=710)


def luz_plana(r, i=8):
    t = Tex(); t.rect(0, 0, 15, 15, R(r, i)); t.border(0, 0, 15, 15, R(r, i + 1), R(r, i - 2)); return t


def deposito(r, base):
    """Bombona: cilindro vertical con una franja."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x % 8, 0, 7, amp=2.5))
            t.px(x, y, R(HAZ, 4 + k) if y in (5, 6) and (x + y) % 4 < 2 else R(r, base + k))
    return t


def build_lanzallamas():
    save(deposito(RED, 3), 'bombona'); save(luz_plana(RED, 5), 'luz_roja'); save(luz_plana(FIRE, 9), 'luz_fuego')
    cab = [
        cubo((5.5, 11, 5), (10.5, 15, 10), '#osc', uv=(2, 4)),
        cubo((5, 11.8, 6), (5.5, 14.2, 9), '#aviso'), cubo((10.5, 11.8, 6), (11, 14.2, 9), '#aviso'),
        # dos bombonas detrás
        cubo((4.4, 10.3, 10), (7.7, 16, 13.3), '#bomb'), cubo((8.3, 10.3, 10), (11.6, 16, 13.3), '#bomb', uv=(8, 0)),
        cubo((5.5, 16, 11), (6.6, 16.8, 12.2), '#laton'), cubo((9.4, 16, 11), (10.5, 16.8, 12.2), '#laton'),
        cubo((6, 16.4, 11.3), (10, 16.8, 11.8), '#laton'),
        # tubo, camisa agujereada y boquilla
        cubo((7, 12, -3), (9, 14, 5), '#tubo'),
        cubo((6.4, 11.4, 1), (9.6, 14.6, 4), '#tubo_a'),
        cubo((6, 11, -5), (10, 15, -3), '#acero', otras={'north': fc('#boca', uv=[1, 1, 15, 15])}),
        cubo((7.5, 10, -5.2), (8.5, 11, -2), '#laton'),                      # piloto
        cubo((7.7, 10.2, -5.6), (8.3, 10.8, -5.2), '#fuego', glow=True),
    ]
    torreta('torreta_lanzallamas', FIRE, 6, cab, {'bomb': 'bombona', 'fuego': 'luz_fuego'}, seed=730)


def build_mortero():
    save(metal(OLIVA, 5, 741), 'oliva')
    cab = [
        cubo((5, 10, -4), (11, 16, 9), '#oliva', otras={'north': fc('#boca', uv=[0, 0, 16, 16])}),
        cubo((4.5, 9.5, -4.6), (11.5, 16.5, -3), '#acero', otras={'north': fc('#boca', uv=[0, 0, 16, 16])}),
        cubo((4.6, 9.6, 2), (11.4, 16.4, 3.5), '#aviso'),
        cubo((4.6, 9.6, 8), (11.4, 16.4, 10.5), '#osc'),
        cubo((6.5, 11.5, 10.5), (9.5, 14.5, 12), '#graf'),
        cubo((10.8, 15, 4), (12, 17.6, 5.4), '#graf'), cubo((11, 16.2, 3.8), (11.8, 17.2, 4), '#verde', glow=True),   # visor
    ]
    save(luz_plana(GREEN, 7), 'luz_verde')
    torreta('torreta_mortero', OLIVA, 6, cab, {'oliva': 'oliva', 'verde': 'luz_verde'}, seed=740)


def helado(fr=0):
    """Tubo de líquido helado con burbujas que suben."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(y % 5, 0, 4, amp=1.8))
            t.px(x, y, R(HIELO, 5 + k + (2 if h2((x + fr) % 16, y, 751) > 0.9 else 0)))
    return t


def escarcha():
    t = metal(STEEL, 8, 752)
    for y in range(16):
        for x in range(16):
            if h2(x, y, 753) > 0.55 + y * 0.03:
                t.px(x, y, R(HIELO, 7 if h2(x, y, 754) > 0.4 else 8))
    return t


def build_criogenica():
    save(strip([helado(f) for f in range(16)]), 'helado', anim={'frametime': 3}); save(escarcha(), 'escarcha')
    save(luz_plana(HIELO, 8), 'luz_hielo')
    cab = [
        cubo((5.5, 11, 5), (10.5, 15, 11), '#esc', uv=(1, 1)),
        cubo((5, 11.5, 11), (11, 15.5, 13), '#osc'),
        # serpentines de frío a los lados
        cubo((4.4, 11.4, 5.5), (5.5, 12.6, 11.5), '#hel', glow=True), cubo((4.4, 13.4, 5.5), (5.5, 14.6, 11.5), '#hel', glow=True),
        cubo((10.5, 11.4, 5.5), (11.6, 12.6, 11.5), '#hel', glow=True), cubo((10.5, 13.4, 5.5), (11.6, 14.6, 11.5), '#hel', glow=True),
        cubo((6.5, 15, 6), (9.5, 17, 10), '#hel', glow=True), cubo((6.2, 17, 5.7), (9.8, 17.5, 10.3), '#acero'),
        # emisor: varilla con aros y punta de cristal
        cubo((7.2, 12.2, -3), (8.8, 13.8, 5), '#tubo_a'),
        cubo((5.6, 10.6, 2.5), (10.4, 15.4, 3.3), '#esc'), cubo((6.1, 11.1, 0.4), (9.9, 14.9, 1.2), '#esc'),
        cubo((6.6, 11.6, -1.7), (9.4, 14.4, -0.9), '#esc'),
        cubo((7, 12, -5), (9, 14, -3), '#luz', glow=True), cubo((7.5, 12.5, -6), (8.5, 13.5, -5), '#luz', glow=True),
    ]
    torreta('torreta_criogenica', HIELO, 5, cab, {'esc': 'escarcha', 'hel': 'helado', 'luz': 'luz_hielo'}, seed=750)


def tubos_misil():
    """Frente del lanzador: cuatro tubos con la punta roja de los misiles dentro."""
    t = metal(STEEL, 6, 760)
    for cx in (4, 12):
        for cy in (4, 12):
            for y in range(16):
                for x in range(16):
                    d = dist(x, y, cx, cy)
                    if d < 1.4:
                        t.px(x, y, R(RED, 8))
                    elif d < 2.4:
                        t.px(x, y, R(RED, 5))
                    elif d < 3.4:
                        t.px(x, y, R(GRAPH, 1))
    return t


def blanco():
    t = metal(CERAM, 5, 761)
    for y in (3, 4):
        t.hline(0, 15, y, R(RED, 6 - (y - 3)))
    t.border(0, 0, 15, 15, R(CERAM, 6), R(CERAM, 3))
    return t


def build_antiaerea():
    save(tubos_misil(), 'tubos_misil'); save(blanco(), 'chapa_blanca')
    fr = {'north': fc('#misiles', uv=[0, 0, 16, 16])}
    cab = [
        cubo((4, 12, 5.5), (12, 14, 10), '#osc'),
        # dos lanzadores de cuatro
        cubo((-0.5, 10, 1), (4, 15.5, 12), '#blanca', otras=fr), cubo((12, 10, 1), (16.5, 15.5, 12), '#blanca', otras=fr),
        cubo((-0.7, 9.8, 2), (4.2, 15.7, 3), '#acero'), cubo((11.8, 9.8, 2), (16.7, 15.7, 3), '#acero'),
        cubo((0, 10.5, 12), (3.5, 15, 12.8), '#graf'), cubo((12.5, 10.5, 12), (16, 15, 12.8), '#graf'),
        # radar de tiro
        cubo((7, 14, 7), (9, 15.5, 9), '#graf'),
        cubo((5.5, 15.5, 7), (10.5, 18.5, 7.6), '#acero'), cubo((7.5, 16.5, 5.6), (8.5, 17.5, 7), '#rojo', glow=True),
    ]
    torreta('torreta_antiaerea', RED, 5, cab, {'misiles': 'tubos_misil', 'blanca': 'chapa_blanca', 'rojo': 'luz_roja'}, seed=762)


# ====================================================================== núcleo
def nucleo_lado(on, fr=0, seed=770):
    t = base_panel(STEEL, 5, seed)
    # circuito de luz que recorre el zócalo (se ven las filas 11-15)
    t.hline(0, 15, 11, R(STEEL, 9))
    for x in range(16):
        k = (x - fr) % 8
        t.px(x, 13, R(CYAN, (9 if k < 2 else 6 if k < 4 else 4) if on else 4)); t.px(x, 12, R(STEEL, 2)); t.px(x, 14, R(STEEL, 7))
    t.hline(0, 15, 15, R(STEEL, 2))
    return t


def nucleo_top(on, seed=771):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            c = R(STEEL, 6 + (1 if h2(x, y, seed) > 0.85 else 0))
            if d < 3.2:
                c = R(CYAN, 9 if on else 6)
            elif d < 4.2:
                c = R(GRAPH, 2)
            elif 5 < d < 6:
                c = R(CYAN, 7 if on else 4) if (x + y) % 3 else R(GRAPH, 2)
            t.px(x, y, c)
    t.border(0, 0, 15, 15, R(STEEL, 9), R(STEEL, 3))
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        bolt(t, x, y)
    return t


def cristal_tex(r, seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = (x // 4 + y // 5) % 3
            t.px(x, y, R(r, 6 + f + (1 if x % 4 == 0 else 0) + (2 if h2(x, y, seed) > 0.93 else 0)))
    return t


def cristal_els():
    g = 45
    r = {'origin': [8, 5, 8], 'axis': 'y', 'angle': g}
    return [cubo((6, 0.5, 6), (10, 8.5, 10), '#c', glow=True), cubo((6.4, 1.5, 6.4), (9.6, 7.5, 9.6), '#c', uv=(5, 3), glow=True, rot=r),
            cubo((7, 8.5, 7), (9, 10.5, 9), '#c', uv=(9, 1), glow=True), cubo((7, -1.2, 7), (9, 0.5, 9), '#c', uv=(9, 9), glow=True),
            cubo((7.5, 10.5, 7.5), (8.5, 11.5, 8.5), '#c', uv=(2, 2), glow=True)]


def anillo_els():
    els = []
    for a, b in (((3, 0, 2), (13, 1.2, 3.2)), ((3, 0, 12.8), (13, 1.2, 14)), ((2, 0, 3), (3.2, 1.2, 13)), ((12.8, 0, 3), (14, 1.2, 13))):
        els.append(cubo(a, b, '#laton'))
    for x in (2, 12.5):
        for z in (2, 12.5):
            els.append(cubo((x, -0.3, z), (x + 1.5, 1.5, z + 1.5), '#acero'))
    for a in ((7, 0.3, 1.6), (7, 0.3, 14), (1.6, 0.3, 7), (14, 0.3, 7)):
        b = (a[0] + 2, 0.9, a[2] + 0.4) if a[0] == 7 else (a[0] + 0.4, 0.9, a[2] + 2)
        els.append(cubo(a, b, '#luz', glow=True))
    return els


def build_nucleo():
    lado = strip([nucleo_lado(True, f) for f in range(8)])
    save(nucleo_lado(False), 'nucleo_base_lado'); save(lado, 'nucleo_base_lado_on', anim={'frametime': 3})
    save(anim_glow([nucleo_lado(True, f) for f in range(8)], lambda x, y: y == 13), 'nucleo_base_lado_brillo', anim={'frametime': 3})
    save(nucleo_top(False), 'nucleo_base_top'); save(nucleo_top(True), 'nucleo_base_top_on')
    save(only_glow(nucleo_top(True), lambda x, y: dist(x, y) < 3.2 or 5 < dist(x, y) < 6), 'nucleo_base_top_brillo')
    save(cristal_tex(CYAN, 772), 'nucleo_cristal'); save(cristal_tex(RED, 773), 'nucleo_cristal_rojo'); save(luz_plana(CYAN, 8), 'luz_cian')
    base = []
    for s in ('', '_on'):
        els = [box((1, 0, 1), (15, 5, 15), {'up': fc('#top', uv=[0, 0, 16, 16]), 'down': fc('#m', 'down', uv=[0, 0, 14, 14]),
                                            **{f: fc('#side', uv=[1, 11, 15, 16]) for f in LADOS}})]
        # cuatro garras que sujetan el campo
        for x, z in ((1.5, 1.5), (12.5, 1.5), (1.5, 12.5), (12.5, 12.5)):
            els.append(cubo((x, 5, z), (x + 2, 12, z + 2), '#osc', uv=(3, 3)))
            xi, zi = (x + 0.8 if x < 8 else x - 0.8), (z + 0.8 if z < 8 else z - 0.8)
            els.append(cubo((xi, 12, zi), (xi + 2, 14.5, zi + 2), '#acero', uv=(5, 5)))
            xj, zj = (x + 2 if x < 8 else x - 1), (z + 2 if z < 8 else z - 1)
            els.append(cubo((xj, 13, zj), (xj + 1, 14, zj + 1), '#luz', glow=True))
        tx = dict(BASE_TEX, side='nucleo_base_lado' + s, top='nucleo_base_top' + s, luz='luz_cian', particle='nucleo_base_lado')
        if s:
            tx.update(g='nucleo_base_lado_brillo', gt='nucleo_base_top_brillo')
            els.append(box((0.98, 0, 0.98), (15.02, 5.02, 15.02), {'up': fc('#gt', uv=[0, 0, 16, 16], glow=True),
                                                                   **{f: fc('#g', uv=[1, 11, 15, 16], glow=True) for f in LADOS}}))
        modelo('nucleo_base' + s, tx, els)
        base = base or els
    for n in ('nucleo_cristal', 'nucleo_cristal_rojo'):
        modelo(n, {'c': n, 'particle': n}, cristal_els())
    modelo('nucleo_anillo', dict(BASE_TEX, luz='luz_cian'), anillo_els())

    def sube(els, dy):
        out = json.loads(json.dumps(els))
        for e in out:
            e['from'][1] += dy; e['to'][1] += dy
            if 'rotation' in e:
                e['rotation']['origin'][1] += dy
        return out
    modelo('nucleo_base_item', dict(BASE_TEX, side='nucleo_base_lado', top='nucleo_base_top', luz='luz_cian', c='nucleo_cristal',
                                    particle='nucleo_base_lado'), base + sube(cristal_els(), 5.6) + sube(anillo_els(), 6.7))
    objeto('nucleo_base', 'nucleo_base_item')
    blockstate('nucleo_base', {'variants': {'activa=false': {'model': B('nucleo_base')}, 'activa=true': {'model': B('nucleo_base_on')}}})


# ====================================================================== radar
def radar_lado(on, fr=0, seed=780):
    """Filas 6-15: la consola, con una pantallita verde."""
    t = base_panel(STEEL, 5, seed)
    t.hline(0, 15, 6, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 2))
    t.border(3, 8, 10, 13, R(STEEL, 1), R(STEEL, 8))
    for y in range(9, 13):
        for x in range(4, 10):
            t.px(x, y, R(GREEN, 2 if on else 0))
    if on:
        # línea que barre y un par de puntos
        x = 4 + fr % 6
        t.vline(x, 9, 12, R(GREEN, 7))
        for px_, py_ in ((5, 10), (8, 11)):
            t.px(px_, py_, R(GREEN, 9 if (fr % 6) >= px_ - 4 else 4))
    led(t, 12, 9, GREEN, on); led(t, 12, 11, AMBER, on and fr % 4 < 2)
    return t


def radar_top(seed=781):
    t = base_panel(STEEL, 6, seed)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 3.6:
                t.px(x, y, R(GRAPH, 3))
            elif d < 4.6:
                t.px(x, y, R(BRASS, 6))
    return t


def plato():
    """La rejilla de la antena."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 9) if x % 3 == 0 or y % 3 == 0 else R(STEEL, 4))
    t.border(0, 0, 15, 15, R(STEEL, 11), R(STEEL, 6))
    return t


ANTENA = [
    cubo((6.5, 10, 6.5), (9.5, 12, 9.5), '#laton'),
    cubo((7, 12, 7), (9, 15, 9), '#osc'),
    # plato curvado: centro y dos alas adelantadas
    cubo((4, 12.5, 9), (12, 19.5, 10), '#plato', uv=(4, 4)),
    cubo((0.5, 13, 7.6), (4.2, 19, 8.6), '#plato', uv=(0, 4), rot={'origin': [4, 16, 9], 'axis': 'y', 'angle': -22.5}),
    cubo((11.8, 13, 7.6), (15.5, 19, 8.6), '#plato', uv=(12, 4), rot={'origin': [12, 16, 9], 'axis': 'y', 'angle': 22.5}),
    cubo((7.5, 15.5, 3), (8.5, 16.5, 9), '#acero'),
    cubo((7, 15, 2), (9, 17, 3.2), '#rojo', glow=True),
    cubo((6, 13, 10), (10, 15, 12), '#graf'),
]


def build_radar():
    fr = [radar_lado(True, f) for f in range(12)]
    save(radar_lado(False), 'radar_base_lado'); save(strip(fr), 'radar_base_lado_on', anim={'frametime': 3})
    save(anim_glow(fr, lambda x, y: 4 <= x <= 9 and 9 <= y <= 12), 'radar_base_brillo', anim={'frametime': 3})
    save(radar_top(), 'radar_base_top'); save(plato(), 'radar_plato')
    base = None
    for s in ('', '_on'):
        els = [box((1, 0, 1), (15, 9, 15), {'up': fc('#top', uv=[1, 1, 15, 15]), 'down': fc('#m', 'down', uv=[0, 0, 14, 14]),
                                            **{f: fc('#side', uv=[1, 6, 15, 15]) for f in LADOS}}),
               cubo((6, 9, 6), (10, 10, 10), '#osc')]
        for x in (0.5, 14):
            for z in (0.5, 14):
                els.append(cubo((x, 0, z), (x + 1.5, 9.5, z + 1.5), '#acero', uv=(int(x) % 8, 2)))
        tx = dict(BASE_TEX, side='radar_base_lado' + s, top='radar_base_top', particle='radar_base_lado')
        if s:
            tx['g'] = 'radar_base_brillo'
            els.append(box((0.98, 0, 0.98), (15.02, 9, 15.02), {f: fc('#g', uv=[1, 6, 15, 15], glow=True) for f in LADOS}))
        modelo('radar_base' + s, tx, els)
        base = base or els
    ta = dict(BASE_TEX, plato='radar_plato', rojo='luz_roja')
    modelo('radar_antena', ta, ANTENA)
    modelo('radar_base_item', dict(ta, side='radar_base_lado', top='radar_base_top', particle='radar_base_lado'), base + ANTENA,
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.56, 0.56, 0.56]}})
    objeto('radar_base', 'radar_base_item')
    blockstate('radar_base', {'variants': {'activa=false': {'model': B('radar_base')}, 'activa=true': {'model': B('radar_base_on')}}})


# ====================================================================== centro de mando
def mando_lado(on, fr=0, seed=790):
    t = base_panel(STEEL, 5, seed)
    t.border(2, 2, 13, 10, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 10):
        for x in range(3, 13):
            t.px(x, y, R(CYAN, 1 if (x + y) % 2 else 2) if on else R(GRAPH, 1))
    if on:
        # plano de la base con las torretas (verdes) y enemigos (rojos) que se acercan
        t.border(6, 5, 9, 8, R(CYAN, 6))
        for x, y in ((5, 4), (10, 4), (5, 8), (10, 8)):
            t.px(x, y, R(GREEN, 8))
        k = fr % 8
        t.px(3 + k // 3, 6, R(RED, 8)); t.px(12 - k // 4, 7, R(RED, 8))
        if k in (5, 6):
            t.px(4, 6, R(AMBER, 9))
        t.hline(3, 12, 3 + fr % 7, R(CYAN, 3))
    # teclado y pilotos
    for x in range(3, 10, 2):
        t.px(x, 12, R(STEEL, 9)); t.px(x + 1, 12, R(STEEL, 3))
    led(t, 11, 12, GREEN, on)
    panel_shadow(t)
    return t


def mando_top(on, fr=0, seed=791):
    t = base_panel(STEEL, 4, seed)
    for y in range(3, 13):
        for x in range(3, 13):
            t.px(x, y, R(GRAPH, 2))
            if (x - 3) % 3 == 0 or (y - 3) % 3 == 0:
                t.px(x, y, R(CYAN, 6 if on else 2))
    if on:
        r = fr % 6
        for y in range(3, 13):
            for x in range(3, 13):
                if abs(dist(x, y) - r) < 0.6:
                    t.px(x, y, R(CYAN, 9))
    t.border(2, 2, 13, 13, R(STEEL, 2), R(STEEL, 9))
    return t


def build_mando():
    fl = [mando_lado(True, f) for f in range(8)]
    ft = [mando_top(True, f) for f in range(6)]
    maquina('centro_mando', mando_lado(False), strip(fl), mando_top(False), strip(ft), fondo(792),
            glow_lado=anim_glow(fl, lambda x, y: 3 <= x <= 12 and 3 <= y <= 9), glow_top=anim_glow(ft, lambda x, y: 3 <= x <= 12 and 3 <= y <= 12),
            anim={'frametime': 6}, anim_top={'frametime': 4})


# ====================================================================== fábrica de munición
def fab_lado(on, fr=0, seed=800):
    t = base_panel(STEEL, 5, seed)
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 12):
        for x in range(3, 13):
            t.px(x, y, R(GRAPH, 2))
    # cinta con balas que pasan
    des = fr % 4 if on else 0
    for x in range(3, 13):
        t.px(x, 11, R(GRAPH, 5 if (x - des) % 4 < 2 else 3))
    for i in range(-1, 4):
        x = 4 + i * 4 + des
        if 3 <= x <= 12:
            t.px(x, 10, R(BRASS, 7)); t.px(x, 9, R(BRASS, 9)); t.px(x, 8, R(COPPER, 7))
    # prensa que baja
    baja = [0, 1, 2, 1][fr % 4] if on else 0
    t.rect(6, 3, 9, 4 + baja, R(STEEL, 6)); t.hline(5, 10, 5 + baja, R(STEEL, 9)); t.px(7, 3, R(STEEL, 9))
    if on and baja == 2:
        t.px(5, 8, R(AMBER, 9)); t.px(10, 8, R(AMBER, 9))
    for x in range(2, 14):
        t.px(x, 13, R(HAZ, 5) if (x // 2) % 2 else R(GRAPH, 1))
    led(t, 11, 3, AMBER, on)
    return t


def fab_top(on, seed=801):
    t = base_panel(STEEL, 4, seed)
    # tolva: marco inclinado hacia un agujero, con pólvora
    for i in range(4):
        t.border(3 + i, 3 + i, 12 - i, 12 - i, R(STEEL, 8 - i * 2), R(STEEL, 9 - i))
    for y in range(6, 10):
        for x in range(6, 10):
            t.px(x, y, R(GRAPH, 3 if h2(x, y, seed) > 0.5 else 5))
    if on:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(AMBER, 8))
    return t


def build_fabrica():
    f = [fab_lado(True, i) for i in range(4)]
    maquina('fabrica_municion', fab_lado(False), strip(f), fab_top(False), fab_top(True), fondo(802),
            glow_lado=anim_glow(f, lambda x, y: y == 3 and x in (11, 12) or y == 8 and x in (5, 10)), anim={'frametime': 3})


# ====================================================================== muro y puerta
def muro(g, seed=810):
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 5, seed)
    # placas atornilladas en aspa, con canto
    t.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 2))
    for i in range(2, 14):
        for k, c in ((-1, 8), (0, 7), (1, 3)):
            for x, y in ((i, i + k), (i, 15 - i + k)):
                if 1 < x < 14 and 1 < y < 14:
                    t.px(x, y, R(STEEL, c))
    bevel(t, 5, 5, 10, 10, STEEL, 6, brush=True, seed=seed + 1)
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13), (7, 7)):
        bolt(t, x, y)
    t.hline(6, 9, 5, R(HAZ, 4)); t.hline(6, 9, 10, R(HAZ, 3))
    # grietas
    caminos = [[(3, 0), (3, 1), (4, 2), (4, 3), (5, 4), (4, 5), (5, 6), (6, 7)], [(15, 6), (14, 6), (13, 7), (12, 7), (11, 8), (10, 8), (10, 9)],
               [(8, 15), (8, 14), (7, 13), (7, 12), (8, 11), (7, 10), (6, 10), (5, 11), (4, 11), (3, 12)],
               [(0, 9), (1, 9), (2, 8), (3, 8), (4, 9)], [(11, 0), (11, 1), (10, 2), (11, 3), (12, 4), (12, 5)],
               [(12, 15), (12, 14), (13, 13), (12, 12), (12, 11), (13, 10)], [(6, 7), (7, 8), (8, 8), (9, 7), (10, 8)]]
    for c in caminos[:[0, 2, 4, 7][g]]:
        for x, y in c:
            t.px(x, y, R(GRAPH, 0))
            if x + 1 < 16:
                t.px(x + 1, y, shade(t.get(x + 1, y), 0.18))
    if g == 3:  # trozos que faltan
        for x, y in ((6, 6), (7, 6), (6, 5), (12, 7), (13, 6), (8, 12), (7, 14), (4, 4)):
            t.px(x, y, R(GRAPH, 1))
    return t


def build_muro():
    var = {}
    for g in range(4):
        n = 'muro_blindado' + (f'_{g}' if g else '')
        save(muro(g), n)
        model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(n)}})
        var[f'grietas={g}'] = {'model': B(n)}
    blockstate('muro_blindado', {'variants': var})
    objeto('muro_blindado', 'muro_blindado')


def puerta():
    """Las dos mitades juntas (16x32)."""
    t = Tex(16, 32)
    brushed(t, 0, 0, 15, 31, STEEL, 5, 820)
    t.border(0, 0, 15, 31, R(STEEL, 9), R(STEEL, 2)); t.border(1, 1, 14, 30, R(STEEL, 7), R(STEEL, 3))
    # mirilla con cristal
    recess(t, 4, 5, 11, 8, GLASS, 3); t.hline(5, 9, 6, R(GLASS, 7)); t.hline(4, 11, 4, R(STEEL, 9)); t.hline(4, 11, 9, R(STEEL, 3))
    # rueda de cierre
    for y in range(12, 22):
        for x in range(3, 13):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 17)
            if 3.2 < d < 4.6:
                t.px(x, y, R(BRASS, 8 if y < 17 else 5))
            elif d <= 3.2 and (x in (7, 8) or y in (16, 17)):
                t.px(x, y, R(BRASS, 6))
            elif d < 1.3:
                t.px(x, y, R(STEEL, 10))
    t.rect(7, 16, 8, 17, R(STEEL, 10))
    # franja de aviso abajo y refuerzos
    for y in range(26, 29):
        for x in range(2, 14):
            t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
    for y in (2, 11, 23, 29):
        for x in (2, 12):
            bolt(t, x, y)
    # bisagras
    for y in (5, 24):
        t.rect(0, y, 1, y + 2, R(STEEL, 10)); t.hline(0, 1, y + 2, R(STEEL, 4))
    return t


def build_puerta():
    p = puerta()
    a, b = Tex(), Tex()
    a.a, b.a = p.a[:16].copy(), p.a[16:].copy()
    save(a, 'puerta_blindada_arriba'); save(b, 'puerta_blindada_abajo')
    tx = {'top': V('puerta_blindada_arriba'), 'bottom': V('puerta_blindada_abajo')}
    var = {}
    giro = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    for mitad in ('lower', 'upper'):
        trozo = 'bottom' if mitad == 'lower' else 'top'
        for lado in ('left', 'right'):
            for ab in ('', '_open'):
                n = f'puerta_blindada_{trozo}_{lado}{ab}'
                model(n, {'parent': f'minecraft:block/door_{trozo}_{lado}{ab}', 'render_type': 'minecraft:cutout', 'textures': tx})
                for f, y in giro.items():
                    r = y if not ab else (y + (90 if lado == 'left' else 270)) % 360
                    v = {'model': B(n)}
                    if r:
                        v['y'] = r
                    var[f'facing={f},half={mitad},hinge={lado},open={"true" if ab else "false"}'] = v
    blockstate('puerta_blindada', {'variants': var})
    # el objeto: la puerta entera en pequeño
    it = Tex()
    for y in range(16):
        for x in range(9):
            it.a[y, 4 + x] = p.a[y * 2, min(15, round(x * 15 / 8))]
    it.border(4, 0, 12, 15, R(STEEL, 9), R(STEEL, 1))
    save(it, 'puerta_blindada', 'item')
    objeto('puerta_blindada')


# ====================================================================== alambrada
def alambre(on, fr=0):
    """Rollo de alambre de espino visto de lado: aros inclinados que se repiten de un bloque a otro."""
    t = Tex()
    for x in range(16):                       # los dos hilos que lo sujetan
        t.px(x, 4, R(STEEL, 7 if x % 4 else 9)); t.px(x, 13, R(STEEL, 6 if x % 4 else 8))
    for cx in (-4, 4, 12, 20):
        for i in range(64):
            a = i * math.pi / 32
            x, y = cx + 5.2 * math.cos(a) + 1.2 * math.sin(a), 8.5 + 6 * math.sin(a)
            t.px(int(math.floor(x)), int(round(y)), R(STEEL, 11 if a > math.pi else 8))
    for x, y in ((1, 3), (7, 5), (12, 3), (3, 14), (9, 12), (14, 14)):   # púas
        t.px(x, y, R(STEEL, 13))
    if on:
        for i in range(2):
            x = int(h2(fr, i, 832) * 13); y = 3 + int(h2(fr, i, 833) * 9)
            for dx, dy in ((0, 0), (1, 1), (0, 2), (1, 3)):
                t.px(x + dx, y + dy, R(CYAN, 10 if dy % 2 == 0 else 8))
    return t


def build_alambrada():
    save(alambre(False), 'alambrada')
    fr = [alambre(True, f) for f in range(8)]
    save(strip(fr), 'alambrada_on', anim={'frametime': 2})
    vacio = alambre(False)
    save(strip([only_glow(f, lambda x, y, f=f: tuple(f.get(x, y)) != tuple(vacio.get(x, y))) for f in fr]), 'alambrada_brillo', anim={'frametime': 2})

    def plano(a, b, tex, rot=None, glow=False, caras=('north', 'south')):
        return box(a, b, {f: fc(tex, uv=[0, 0, 16, 16], glow=glow) for f in caras}, rot=rot, shade=False)
    for s in ('', '_on'):
        tx = {'w': 'alambrada' + s, 'particle': 'alambrada', 'acero': 'acero_oscuro'}
        els = []
        for ang in (45, -45):
            r = {'origin': [8, 8, 8], 'axis': 'y', 'angle': ang, 'rescale': True}
            els.append(plano((0, 0, 8), (16, 16, 8), '#w', r))
            if s:
                tx['g'] = 'alambrada_brillo'
                els.append(plano((0, 0, 7.98), (16, 16, 8.02), '#g', r, True))
        # la estaca del centro
        els.append(cubo((7.25, 0, 7.25), (8.75, 14, 8.75), '#acero'))
        modelo('alambrada_electrica' + s, tx, els)
    objeto('alambrada_electrica', 'alambrada_electrica', {'rotation': [20, 195, 0], 'translation': [0, 1, 0], 'scale': [0.75, 0.75, 0.75]})
    blockstate('alambrada_electrica', {'variants': {'activa=false': {'model': B('alambrada_electrica')},
                                                    'activa=true': {'model': B('alambrada_electrica_on')}}})


# ====================================================================== minas
# en el inventario, más grandes y vistas desde arriba (son planas)
MINA_GUI = {'rotation': [50, 225, 0], 'translation': [0, 4.5, 0], 'scale': [0.95, 0.95, 0.95]}


def mina_tex(r, base, luz, simbolo, seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            c = R(r, base + (1 if h2(x, y, seed) > 0.8 else 0) + (1 if x + y < 13 else -1 if x + y > 18 else 0))
            if 3 < d < 3.9:
                c = R(GRAPH, 2)
            if 4.2 < d < 5 and (x + y) % 3 == 0:
                c = R(HAZ, 5)
            if d < 1.6:
                c = R(luz[0], luz[1])
            t.px(x, y, c)
    for x, y in simbolo:
        t.px(x, y, R(GRAPH, 1))
    # canto (filas 14-15)
    for x in range(16):
        t.px(x, 14, R(r, base + 2)); t.px(x, 15, R(r, base - 2 if x % 3 else base))
    return t


def mina_els():
    """Disco de 10x2 con las esquinas recortadas y una cúpula con el piloto."""
    lado = {f: fc('#t', uv=[3, 14, 13, 16]) for f in LADOS}
    return [box((3, 0, 4), (13, 2, 12), {'up': fc('#t', uv=[3, 4, 13, 12]), 'down': fc('#t', 'down', uv=[3, 4, 13, 12]), **lado}),
            box((4, 0, 3), (12, 1.99, 13), {'up': fc('#t', uv=[4, 3, 12, 13]), 'down': fc('#t', 'down', uv=[4, 3, 12, 13]), **lado}),
            box((5.5, 2, 5.5), (10.5, 2.8, 10.5), {'up': fc('#t', uv=[5.5, 5.5, 10.5, 10.5]), **{f: fc('#t', uv=[5, 14, 10, 15]) for f in LADOS}}),
            box((7.2, 2.8, 7.2), (8.8, 3.4, 8.8), {f: fc('#l', uv=[0, 0, 4, 4], glow=True) for f in FACES if f != 'down'})]


def build_minas():
    save(mina_tex(OLIVA, 4, (RED, 7), ((5, 5), (10, 5), (5, 10), (10, 10)), 840), 'mina_explosiva')
    save(mina_tex(STEEL, 6, (CERAM, 6), ((4, 7), (11, 8)), 841), 'mina_humo')
    save(mina_tex(STEEL, 4, (CYAN, 4), ((7, 4), (8, 11)), 842), 'mina_electrica')
    save(mina_tex(STEEL, 4, (CYAN, 9), ((7, 4), (8, 11)), 842), 'mina_electrica_on')
    apag = luz_plana(CYAN, 3); save(apag, 'luz_apagada'); save(luz_plana(CERAM, 6), 'luz_blanca')
    for n, l in (('mina_explosiva', 'luz_roja'), ('mina_humo', 'luz_blanca'), ('mina_electrica', 'luz_apagada'), ('mina_electrica_on', 'luz_cian')):
        els = mina_els()
        if n.startswith('mina_electrica'):   # cuatro electrodos
            for x, z in ((4.2, 4.2), (10.8, 4.2), (4.2, 10.8), (10.8, 10.8)):
                els.append(cubo((x, 2, z), (x + 1, 3.6, z + 1), '#cobre'))
        modelo(n, {'t': n, 'l': l, 'cobre': 'laton', 'particle': n}, els)
    for n in ('mina_explosiva', 'mina_humo'):
        blockstate(n, {'variants': {'': {'model': B(n)}}}); objeto(n, n, MINA_GUI)
    blockstate('mina_electrica', {'variants': {'activa=false': {'model': B('mina_electrica')}, 'activa=true': {'model': B('mina_electrica_on')}}})
    objeto('mina_electrica', 'mina_electrica_on', MINA_GUI)


# ====================================================================== proyectiles y objetos
def build_proyectiles():
    tx = dict(BASE_TEX, rojo='luz_roja', oliva='oliva', blanca='chapa_blanca', fuego='luz_fuego')
    # la punta mira al sur (+z)
    modelo('proyectil_mortero_volando', tx, [
        cubo((6, 6, 4), (10, 10, 10), '#oliva'), cubo((6.6, 6.6, 10), (9.4, 9.4, 11.6), '#acero'), cubo((7.3, 7.3, 11.6), (8.7, 8.7, 12.6), '#rojo'),
        cubo((7, 7, 1.5), (9, 9, 4), '#graf'), cubo((5.5, 7.6, 1), (10.5, 8.4, 3), '#acero'), cubo((7.6, 5.5, 1), (8.4, 10.5, 3), '#acero')])
    modelo('misil_volando', tx, [
        cubo((6.8, 6.8, 1), (9.2, 9.2, 12), '#blanca', uv=(5, 6)), cubo((7.2, 7.2, 12), (8.8, 8.8, 13.6), '#rojo'),
        cubo((7.6, 7.6, 13.6), (8.4, 8.4, 14.6), '#rojo'), cubo((4.6, 7.7, 1), (11.4, 8.3, 4), '#rojo'), cubo((7.7, 4.6, 1), (8.3, 11.4, 4), '#rojo'),
        cubo((5.6, 7.7, 8), (10.4, 8.3, 9.6), '#acero'), cubo((7.3, 7.3, 0), (8.7, 8.7, 1), '#fuego', glow=True)])


P2 = dict(PAL, v=R(OLIVA, 4), V=R(OLIVA, 6), h=R(OLIVA, 8), q=R(CERAM, 5), Q=R(CERAM, 7), y=R(HAZ, 5), n=R(GRAPH, 2), u=R(PURPLE, 6), U=R(PURPLE, 8))
BALAS = ["................", "................", "...o...o...o....", "..oOo.oOo.oOo...", "..bBb.bBb.bBb...", "..bBb.bBb.bBb...",
         ".vvvvvvvvvvvvvv.", ".vhVVVVVVVVVVVv.", ".vVyyyyyyyyyyVv.", ".vVVVVVVVVVVVVv.", ".vVVnnnnnnnnVVv.", ".vVVVVVVVVVVVVv.",
         ".vvvvvvvvvvvvvv.", "................", "................", "................"]
MORTERO_ITEM = ["................", "...........SS...", "..........SHRR..", ".........vVSRR..", "........vVVhS...", ".......vVVhVv...",
                "......vyyhVv....", ".....vVVyyv.....", ".....vVVVv......", "...s.nVVv.......", "...SsnSn........", "....SHSs........",
                "...SsSSS........", "...s..s.........", "................", "................"]
MISIL_ITEM = ["..............R.", ".............RR.", "...........qRR..", "..........qQq...", ".........qQQq...", "........qQQq....", ".......qQQq.....",
              "......SQQq......", ".....qSSq.......", "..R.qQQq........", "..RRQQq.........", "..RRRq..........", ".aRRRRR.........", "aAa.RRR.........",
              ".aa.............", "................"]
P2['A'] = R(AMBER, 9)
CHATARRA = ["................", "................", ".......u........", "......uUu.......", "...H..uUu..s....", "..SSs..u..sHS...",
            "..sSSssSSssSSs..", "...sdSRRSSSds...", "..ssSReeRSdSSs..", ".SSdSSRRSSsSdSS.", ".sSSsdSSsSSsSSs.", "..ssnssnnssnss..",
            "................", "................", "................", "................"]
TARJETA = ["................", "................", "..eeeeeeeeeeee..", "..eRRRRRRRRRRe..", "..eR........Re..", "..eR........Re..", "..eR........Re..",
           "..eR........Re..", "..eR........Re..", "..eR........Re..", "..eRRRRRRRRRRe..", "..eeeeeeeeeeee..", "...b.b.b.b.b.b..", "...b.b.b.b.b.b..",
           "................", "................"]
DIANA = ["..aAAa..", ".a....a.", "a..RR..a", "a..RR..a", ".a....a.", "..aAAa.."]


def build_items():
    for n, filas in (('balas', BALAS), ('proyectil_mortero', MORTERO_ITEM), ('misil', MISIL_ITEM), ('chatarra_asedio', CHATARRA)):
        save(icono(filas, P2), n, 'item'); objeto(n)
    t = icono(TARJETA, P2)
    for y, f in enumerate(DIANA):
        for x, ch in enumerate(f):
            if ch in P2:
                t.px(4 + x, 4 + y, P2[ch])
    save(t, 'mejora_dano', 'item'); objeto('mejora_dano')
    item_model('coloso_asedio_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


# ====================================================================== el Coloso (128x128, mismas medidas que ColosoModel)
def caja_uv(t, u, v, w, h, d, pinta):
    """Pinta las seis caras de una caja con el reparto de Minecraft. pinta(cara, x, y, ancho, alto) -> color."""
    zonas = {'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d), 'west': (u, v + d, d, h), 'north': (u + d, v + d, w, h),
             'east': (u + d + w, v + d, d, h), 'south': (u + d + w + d, v + d, w, h)}
    for cara, (x0, y0, an, al) in zonas.items():
        for y in range(al):
            for x in range(an):
                c = pinta(cara, x, y, an, al)
                if c:
                    t.px(x0 + x, y0 + y, c)


def chapa(base, seed, extra=None, aviso=False, r=None):
    """Chapa de acero con canto, óxido y tornillos en las esquinas."""
    r = r or STEEL
    luz = {'up': 2, 'north': 0, 'south': 0, 'east': -1, 'west': -1, 'down': -3}

    def f(cara, x, y, w, h):
        k = base + luz[cara]
        fila = h2(y, 7, seed)
        k += -1 if fila < 0.15 else 1 if fila > 0.88 else 0
        if x == 0 or y == 0:
            k = base + luz[cara] + 3
        elif x == w - 1 or y == h - 1:
            k = base + luz[cara] - 3
        c = R(r, k)
        if x in (1, w - 2) and y in (1, h - 2) and w > 5 and h > 5:
            c = R(STEEL, 11)
        # óxido y golpes
        n = h2(x, y, seed + 5)
        if n > 0.97:
            c = R(COPPER, 3)
        elif n > 0.945:
            c = R(COPPER, 4)
        if aviso and cara != 'up' and cara != 'down' and h - 4 <= y <= h - 3:
            c = R(HAZ, 4) if ((x + y) // 2) % 2 else R(GRAPH, 1)
        if extra:
            c = extra(cara, x, y, w, h) or c
        return c
    return f


def build_coloso():
    t = Tex(128, 128); g = Tex(128, 128)

    def pecho(cara, x, y, w, h):
        if cara == 'north':
            if y in (3, 4) and (x < 7 or x > w - 8):          # rejillas a los lados
                return R(GRAPH, 1 if y == 3 else 5)
            if y in (6, 7) and (x < 7 or x > w - 8):
                return R(GRAPH, 1 if y == 6 else 5)
        if cara == 'south' and 5 < x < w - 6 and 3 < y < h - 3:  # caldera en la espalda
            return R(COPPER, 5 + (1 if y % 3 == 0 else -1))
        return None
    caja_uv(t, 80, 0, 14, 6, 10, chapa(3, 850, r=GRAPH))
    caja_uv(t, 0, 0, 26, 16, 14, chapa(6, 851, pecho))

    # horno: puerta con rejilla y fuego detrás
    def horno(cara, x, y, w, h):
        if cara != 'north':
            return R(STEEL, 4)
        if x in (0, w - 1) or y in (0, h - 1):
            return R(STEEL, 8 if x == 0 or y == 0 else 3)
        if x % 3 == 0:
            return R(GRAPH, 1)
        return R(FIRE, 5 + y // 2 + (1 if h2(x, y, 852) > 0.6 else 0))
    caja_uv(t, 0, 79, 10, 10, 2, horno)
    caja_uv(g, 0, 79, 10, 10, 2, lambda c, x, y, w, h: horno(c, x, y, w, h) if c == 'north' and 0 < x < w - 1 and 0 < y < h - 1 and x % 3 else None)
    # chimeneas
    caja_uv(t, 24, 79, 4, 14, 4, lambda c, x, y, w, h: R(GRAPH, 0) if c == 'up' and 0 < x < w - 1 and 0 < y < h - 1
            else R(COPPER, 6) if y in (1, 6) and c not in ('up', 'down') else R(GRAPH, 5 - x + (1 if y % 4 == 0 else 0)))

    # cabeza: rendija con dos ojos y mandíbula
    def cara_(cara, x, y, w, h):
        if cara == 'north':
            if y in (3, 4) and 1 <= x <= w - 2:
                return R(RED, 6) if x in (2, 3, 6, 7) else R(GRAPH, 0)
            if y in (6, 7) and x % 2 == 0:
                return R(GRAPH, 1)
        return None
    caja_uv(t, 80, 16, 10, 9, 10, chapa(5, 853, cara_))
    caja_uv(g, 80, 16, 10, 9, 10, lambda c, x, y, w, h: R(RED, 6) if c == 'north' and y in (3, 4) and x in (2, 3, 6, 7) else None)
    caja_uv(t, 40, 79, 12, 3, 11, chapa(8, 854))
    caja_uv(t, 0, 30, 10, 9, 12, chapa(7, 855, aviso=True))
    caja_uv(t, 0, 51, 8, 14, 8, chapa(3, 856, lambda c, x, y, w, h: R(STEEL, 9 if y % 4 == 0 else 5) if y % 4 < 2 and c not in ('up', 'down') else None, r=GRAPH))

    # puño: remaches gordos
    def puno(cara, x, y, w, h):
        if cara in ('north', 'south', 'down') and x % 4 in (1, 2) and y % 4 in (1, 2):
            return R(STEEL, 12 if x % 4 == 1 and y % 4 == 1 else 8 if y % 4 == 1 else 5)
        return None
    caja_uv(t, 44, 36, 10, 10, 10, chapa(5, 857, puno))
    caja_uv(t, 32, 56, 8, 13, 9, chapa(4, 858, lambda c, x, y, w, h: R(BRASS, 6 if x % 2 else 4) if y in (5, 6) and c not in ('up', 'down') else None))
    caja_uv(t, 66, 56, 10, 5, 12, chapa(6, 859, aviso=True))
    t.img().save(f'{px.OUT}/textures/entity/coloso_asedio.png'); g.img().save(f'{px.OUT}/textures/entity/coloso_asedio_brillo.png')


def build():
    build_comunes(); build_ametralladora(); build_lanzallamas(); build_mortero(); build_criogenica(); build_antiaerea()
    modelo('torreta_horquilla', dict(BASE_TEX), HORQUILLA)
    build_nucleo(); build_radar(); build_mando(); build_fabrica(); build_muro(); build_puerta(); build_alambrada(); build_minas()
    build_proyectiles(); build_items(); build_coloso()


if __name__ == '__main__':
    build()
    print('ok', len(WRITTEN), 'texturas')

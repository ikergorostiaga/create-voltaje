"""Texturas y modelos de la v0.22: la base constructora y sus drones, el plano, el libro de misiones y el trofeo.
    python3 arte_v22.py
"""
from arte_v21 import *

AZULON = ramp('#061226', '#0a1d3d', '#0f2b59', '#143a76', '#1b4a93', '#275fb1', '#3f7ccb', '#6aa0e0', '#a3c8f2', '#e2f0ff')
ORO_ = ramp('#3d2305', '#61390a', '#8a5510', '#b47717', '#d99a22', '#f0ba35', '#fbd457', '#ffe88a', '#fff4c0', '#ffffff')
MARMOL = ramp('#101318', '#171b22', '#1f242d', '#282e39', '#323946', '#3e4756', '#4d5869', '#66738a', '#8b98ac', '#c0cad8')


# ====================================================================== base constructora
def plano_pantalla(on, fr=0, n=8):
    """La pantalla de atrás: el dibujo de una casa en azul, con una línea que la va repasando."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(AZULON, (3 if (x % 4 == 0 or y % 4 == 0) else 2) if on else (1 if (x % 4 == 0 or y % 4 == 0) else 0)))
    casa = {(x, 13) for x in range(3, 13)} | {(3, y) for y in range(7, 14)} | {(12, y) for y in range(7, 14)} | {(x, 7) for x in range(3, 13)}
    casa |= {(2 + i, 6 - i) for i in range(5)} | {(13 - i, 6 - i) for i in range(5)} | {(7, 2), (8, 2)}
    casa |= {(7, y) for y in range(10, 14)} | {(9, y) for y in range(10, 14)} | {(8, 10)} | {(5, 9), (5, 10), (10, 9), (11, 9)}
    raya = 15 - fr * 16 // n
    for x, y in casa:
        t.px(x, y, R(AZULON, 9 if y >= raya else 6) if on else R(AZULON, 3))
    if on:
        for x in range(1, 15):
            t.px(x, max(1, raya), R(CYAN, 9 if (x, raya) in casa else 7))
    t.border(0, 0, 15, 15, R(GRAPH, 1))
    return t


def compuerta(on):
    """Los costados: la puerta por la que sacan los materiales, con sus franjas de aviso."""
    t = metal(GRAPH, 4, 2210)
    t.border(0, 0, 15, 15, R(GRAPH, 7), R(GRAPH, 1))
    t.rect(2, 4, 13, 14, R(STEEL, 5)); t.border(2, 4, 13, 14, R(STEEL, 9), R(STEEL, 2))
    for y in (6, 8, 10, 12):
        t.hline(3, 12, y, R(STEEL, 3)); t.hline(3, 12, y + 1, R(STEEL, 7))
    for x in range(2, 14):
        t.px(x, 2, R(HAZ, 6) if (x // 2) % 2 else R(GRAPH, 0)); t.px(x, 3, R(HAZ, 5) if ((x + 1) // 2) % 2 else R(GRAPH, 0))
    t.rect(6, 13, 9, 13, R(HAZ, 6))
    return t


def proyector(on, fr=0):
    """El frente: la lente que proyecta el holograma hacia donde se va a construir."""
    t = metal(GRAPH, 3, 2211)
    t.border(0, 0, 15, 15, R(GRAPH, 6), R(GRAPH, 1))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.8:
                if d > 4.7:
                    c = R(STEEL, 9 if x + y < 15 else 5)
                elif d > 3.9:
                    c = R(GRAPH, 0)
                elif on:
                    c = R(CYAN, max(3, min(9, int(9.6 - d * 1.5 + math.sin(fr * math.pi / 4) * 0.9))))
                else:
                    c = R(AZULON, 1 if d > 2 else 3)
                t.px(x, y, c)
    t.px(6, 6, (255, 255, 255, 255) if on else R(AZULON, 7)); t.px(5, 7, R(CYAN, 9) if on else R(AZULON, 5))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(STEEL, 9)); t.px(x + (1 if x < 8 else -1), y, R(STEEL, 3))
    return t


def pista_dron(on, solo_luz=False, fr=0):
    """Cada una de las cuatro pistas del techo, dibujada en 16x16 aunque mide 6."""
    t = Tex() if solo_luz else metal(GRAPH, 2, 2212)
    if not solo_luz:
        t.border(0, 0, 15, 15, R(HAZ, 6), R(HAZ, 4))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 4.7 < d < 6.2 and not solo_luz:
                t.px(x, y, R(HAZ, 6))
            if (x in (5, 10) and 4 <= y <= 11) or (y in (7, 8) and 5 <= x <= 10):
                if not solo_luz:
                    t.px(x, y, (236, 240, 244, 255))
    for i, (x, y) in enumerate(((2, 2), (12, 2), (12, 12), (2, 12))):
        if on:
            t.rect(x, y, x + 1, y + 1, R(CYAN, 9 if fr % 4 == i else 5))
        elif not solo_luz:
            t.rect(x, y, x + 1, y + 1, R(CYAN, 1))
    return t


def zocalo():
    t = metal(STEEL, 5, 2213)
    for y in range(12, 16):
        for x in range(16):
            t.px(x, y, R(HAZ, 6 if y > 12 else 7) if ((x + y) // 3) % 2 else R(GRAPH, 1))
    t.hline(0, 15, 11, R(STEEL, 2)); t.hline(0, 15, 0, R(STEEL, 9))
    return t


def amarillo(seed=2214, junta=7):
    return chapa(HAZ, 5, seed, junta)


def build_constructora():
    n = 8
    save(strip([plano_pantalla(True, i, n) for i in range(n)]), 'constructora_pantalla_on', anim={'frametime': 6}); save(plano_pantalla(False), 'constructora_pantalla')
    save(compuerta(False), 'constructora_lado'); save(proyector(False), 'constructora_frente')
    save(strip([proyector(True, i) for i in range(n)]), 'constructora_frente_on', anim={'frametime': 3})
    save(pista_dron(False), 'constructora_pista'); save(strip([pista_dron(True, True, i) for i in range(4)]), 'constructora_pista_luz', anim={'frametime': 5})
    save(zocalo(), 'constructora_zocalo'); save(amarillo(), 'constructora_chapa'); save(metal(STEEL, 6, 2215), 'constructora_acero')
    save(luz_plana(CYAN, 7), 'constructora_luz'); save(luz((22, 48, 58, 255), (12, 28, 36, 255)), 'constructora_luz_off')
    for on in (False, True):
        s = '_on' if on else ''
        T = {'pant': 'constructora_pantalla' + s, 'lado': 'constructora_lado', 'frente': 'constructora_frente' + s, 'pista': 'constructora_pista', 'zoc': 'constructora_zocalo', 'chapa': 'constructora_chapa',
             'acero': 'constructora_acero', 'luz': 'constructora_luz' + ('' if on else '_off'), 'particle': 'constructora_chapa'}
        if on:
            T['brillo'] = 'constructora_pista_luz'
        br = 'todo' if on else ()
        e = [pieza((0, 0, 0), (16, 3, 16), '#zoc', off=(0, 12), up='#acero', down='#acero'),
             # el cuerpo, metido hacia dentro
             pieza((1.4, 3, 1.4), (14.6, 12.6, 14.6), '#lado', north=fc('#frente', uv=[1, 2, 15, 14], glow=on), south=fc('#pant', uv=[0, 0, 16, 16], glow=on), east=fc('#lado', uv=[0, 0, 16, 16]), west=fc('#lado', uv=[0, 0, 16, 16]),
                   sin=('up', 'down')),
             # el techo, con su canto de luz
             pieza((0, 13, 0), (16, 15, 16), '#chapa', up='#acero', down='#acero'), pieza((0.7, 12.5, 0.7), (15.3, 13, 15.3), '#luz', brillo=br, sin=('up',))]
        # las cuatro vigas
        for x in (0, 14):
            for z in (0, 14):
                e.append(pieza((x, 3, z), (x + 2, 13, z + 2), '#acero', sin=('up', 'down'), off=(2, 3)))
        # una visera sobre la pantalla y el anillo de la lente
        e.append(pieza((2, 11.6, 14.6), (14, 12.4, 15.8), '#chapa')); e.append(pieza((2, 3, 14.6), (14, 4, 15.4), '#acero'))
        for f, t in (((3.4, 3.6, 0.6), (4.4, 12, 1.4)), ((11.6, 3.6, 0.6), (12.6, 12, 1.4)), ((4.4, 11, 0.6), (11.6, 12, 1.4)), ((4.4, 3.6, 0.6), (11.6, 4.6, 1.4))):
            e.append(pieza(f, t, '#chapa'))
        for x in (1, 9):
            for z in (1, 9):
                e.append(pieza((x, 15, z), (x + 6, 16, z + 6), '#chapa', up=fc('#pista', uv=[0, 0, 16, 16]), sin=('down',)))
                if on:
                    e.append(box((x, 16.02, z), (x + 6, 16.02, z + 6), {'up': fc('#brillo', uv=[0, 0, 16, 16], glow=True)}))
        # la antena del medio
        e.append(pieza((7.5, 15, 7.5), (8.5, 19, 8.5), '#acero')); e.append(pieza((7.2, 19, 7.2), (8.8, 20.4, 8.8), '#luz', brillo=br))
        modelo('base_constructora' + s, T, e)
    blockstate('base_constructora', {'variants': {f'activa={str(on).lower()},facing={f}': B('base_constructora' + ('_on' if on else ''), y=ry) for f, ry in ROT4.items() for on in (False, True)}})
    build_dron22()
    # el objeto: la base con un dron en cada pista
    d = json.load(open(f'{px.OUT}/models/block/base_constructora.json'))
    item = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': d['textures'], 'elements': d['elements'],
            'display': {'gui': {'rotation': [30, 45, 0], 'translation': [0, -0.6, 0], 'scale': [0.58, 0.58, 0.58]}}}
    item_model('base_constructora', item)


def build_dron22():
    """El cuerpo del dron: mide un bloque y se dibuja a la mitad. Mira al sur (+z)."""
    save(amarillo(2220, 0), 'dron_constructor'); save(luz_plana(CYAN, 8), 'dron_constructor_ojo')
    T = {'c': 'dron_constructor', 'z': 'constructora_zocalo', 'a': 'constructora_acero', 'g': 'recreativa_acero', 'ojo': 'dron_constructor_ojo', 'luz': 'constructora_luz', 'particle': 'dron_constructor'}
    e = [pieza((4.6, 1.6, 4), (11.4, 4.2, 12), '#c', down='#a'), pieza((5.4, 4.2, 5), (10.6, 5, 11), '#c'), pieza((6.2, 5, 6.4), (9.8, 5.4, 9.6), '#a'),
         # las franjas de los costados
         pieza((4.4, 1.4, 6), (11.6, 2.4, 10), '#z', off=(0, 13), up='#a', down='#a'),
         # el ojo y su visera
         pieza((6.2, 2, 11.8), (9.8, 3.8, 12.6), '#a'), pieza((6.8, 2.3, 12.4), (9.2, 3.5, 12.9), '#ojo', brillo='todo'),
         # el emisor de abajo
         pieza((7, 0.9, 7), (9, 1.6, 9), '#luz', brillo='todo')]
    for ang in (45, -45):
        e.append(pieza((1, 2.6, 7.4), (15, 3.5, 8.6), '#a', rot=giro('y', ang, (8, 3, 8))))
    for rx, rz in ((3, 3), (13, 3), (3, 13), (13, 13)):
        e.append(pieza((rx - 1, 2.4, rz - 1), (rx + 1, 4.6, rz + 1), '#c', up='#a'))
        # el aro que protege la hélice
        for f, t in (((-3.4, -3.4), (3.4, -2.9)), ((-3.4, 2.9), (3.4, 3.4)), ((-3.4, -2.9), (-2.9, 2.9)), ((2.9, -2.9), (3.4, 2.9))):
            e.append(pieza((rx + f[0] * 0.86, 4.3, rz + f[1] * 0.86), (rx + t[0] * 0.86, 5, rz + t[1] * 0.86), '#a'))
    # las cuatro garras
    for x in (5, 10.2):
        for z in (5.4, 9.8):
            e.append(pieza((x, 0, z), (x + 0.8, 1.6, z + 0.8), '#a'))
    modelo('dron_constructor', T, e)


# ====================================================================== trofeo
def build_trofeo():
    oro = Tex()
    for y in range(16):
        for x in range(16):
            oro.px(x, y, R(ORO_, max(2, min(8, round(6.4 - abs(x - 5) * 0.36 + (0.6 if h2(x, y, 2230) > 0.9 else 0))))))
    oro.hline(0, 15, 0, R(ORO_, 8)); oro.hline(0, 15, 15, R(ORO_, 2))
    save(oro, 'trofeo_oro')
    m = Tex()
    for y in range(16):
        for x in range(16):
            v = math.sin(x * 0.55 + y * 0.9 + 2.3 * math.sin(y * 0.4)) > 0.93
            m.px(x, y, R(MARMOL, 6 if v else 2 + (1 if h2(x, y, 2231) > 0.8 else 0)))
    m.hline(0, 15, 0, R(MARMOL, 5))
    save(m, 'trofeo_marmol')
    p = Tex(); p.rect(0, 0, 15, 15, R(ORO_, 5)); p.border(0, 0, 15, 15, R(ORO_, 8), R(ORO_, 2))
    for y, f in enumerate(('1.1.1.1.', '........', '111.1.11', '........', '11.111.1')):
        for x, c in enumerate(f):
            if c == '1':
                p.px(4 + x, 5 + y, R(ORO_, 1))
    save(p, 'trofeo_placa')
    save(luz_plana(CYAN, 8), 'trofeo_rayo')
    T = {'o': 'trofeo_oro', 'm': 'trofeo_marmol', 'p': 'trofeo_placa', 'r': 'trofeo_rayo', 'particle': 'trofeo_oro'}
    e = [pieza((3, 0, 3), (13, 1.4, 13), '#m'), pieza((3.6, 1.4, 3.6), (12.4, 4, 12.4), '#m'), pieza((5, 1.9, 3.3), (11, 3.6, 3.7), '#p', north=fc('#p', uv=[2, 3, 14, 13])),
         pieza((5.6, 4, 5.6), (10.4, 4.6, 10.4), '#o'), pieza((7, 4.6, 7), (9, 7, 9), '#o'), pieza((6.4, 5.4, 6.4), (9.6, 6.1, 9.6), '#o'),
         # la copa, que se abre hacia arriba
         pieza((6, 7, 6), (10, 8, 10), '#o'), pieza((5.2, 8, 5.2), (10.8, 9.6, 10.8), '#o'), pieza((4.6, 9.6, 4.6), (11.4, 13.4, 11.4), '#o', sin=('up',)),
         pieza((5.4, 11.2, 5.4), (10.6, 11.6, 10.6), '#r', brillo=('up',), sin=('down', 'north', 'south', 'east', 'west'))]
    for f, t in (((4.2, 4.2), (11.8, 5.2)), ((4.2, 10.8), (11.8, 11.8)), ((4.2, 5.2), (5.2, 10.8)), ((10.8, 5.2), (11.8, 10.8))):
        e.append(pieza((f[0], 13.2, f[1]), (t[0], 14, t[1]), '#o'))
    # las asas
    for s in (1, -1):
        x = lambda a, b: (8 + a, 8 + b) if s > 0 else (8 - b, 8 - a)
        for (a, b), y0, y1 in (((3.4, 6), 12.2, 13), ((5.2, 6), 9.6, 12.2), ((2.8, 6), 8.8, 9.6)):
            x0, x1 = x(a, b)
            e.append(pieza((x0, y0, 7.4), (x1, y1, 8.6), '#o'))
    # el rayo que flota encima
    for f, t, o in (((7.9, 16.6, 7.6), (9.5, 20.4, 8.4), (8.7, 16.6, 8)), ((6.5, 12.8, 7.6), (8.1, 16.6, 8.4), (7.3, 16.6, 8))):
        e.append(pieza(f, t, '#r', brillo='todo', rot=giro('z', 22.5, o)))
    e.append(pieza((6.2, 16, 7.6), (9.6, 17.2, 8.4), '#r', brillo='todo'))
    modelo('trofeo', T, e, display={'gui': {'rotation': [22, 215, 0], 'translation': [0, -2, 0], 'scale': [0.72, 0.72, 0.72]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.4, 0.4, 0.4]},
                                    'fixed': {'scale': [0.7, 0.7, 0.7]}, 'head': {'translation': [0, 14, 0], 'scale': [1, 1, 1]},
                                    'thirdperson_righthand': {'rotation': [10, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.5, 0.5, 0.5]},
                                    'firstperson_righthand': {'rotation': [0, 200, 0], 'translation': [0, 2, 0], 'scale': [0.55, 0.55, 0.55]},
                                    'firstperson_lefthand': {'rotation': [0, 160, 0], 'translation': [0, 2, 0], 'scale': [0.55, 0.55, 0.55]}})
    blockstate('trofeo', {'variants': {f'facing={f}': B('trofeo', y=ry) for f, ry in ROT4.items()}})
    item_model('trofeo', {'parent': 'voltaje:block/trofeo'})


# ====================================================================== iconos
def pinta(filas, pal, nombre):
    t = Tex(); assert len(filas) == 16, len(filas)
    for y, f in enumerate(filas):
        assert len(f) == 16, (nombre, y, len(f))
        for x, c in enumerate(f):
            if c != '.':
                t.px(x, y, pal[c])
    t.img().save(f'{px.OUT}/textures/item/{nombre}.png')


def build_iconos():
    # el libro: tapas de cuero azul, cantoneras de latón y un rayo
    pal = {'0': R(AZULON, 0), '1': R(AZULON, 2), '2': R(AZULON, 3), '3': R(AZULON, 4), '4': R(AZULON, 5), 'b': R(BRASS, 3), 'B': R(BRASS, 6), 'L': R(BRASS, 8), 'y': R(HAZ, 7), 'Y': R(HAZ, 8), 'n': R(HAZ, 4),
           'p': (206, 200, 184, 255), 'P': (240, 236, 224, 255), 'q': (158, 150, 132, 255), 'r': R(RED, 6), 'R': R(RED, 4)}
    pinta(['................',
           '..0000000000....',
           '.0LB44444443BL0.'.replace('0.', '0.', 1),
           '.0B344444Y43bB0.',
           '.0234444Yy43320.',
           '.022444Yy433320.',
           '.02244Yyyyy3320.',
           '.0223333Yyn3320.',
           '.022333Yyn33320.',
           '.02233Yyn333220.',
           '.02223yn3332220.',
           '.0B2223322222b0.',
           '.0LB22222222bB0.',
           '.01qPPPPPPPPPp0.',
           '..0qpppprRpppp0.',
           '...00000rR00000.'], pal, 'libro_misiones')
    item_model('libro_misiones', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/libro_misiones'}})
    # el plano: enrollado cuando está en blanco y abierto con un dibujo cuando está escrito
    pal = {'0': R(AZULON, 0), '1': R(AZULON, 2), '2': R(AZULON, 3), '3': R(AZULON, 4), '4': R(AZULON, 6), 'w': R(AZULON, 9), 'v': R(AZULON, 8), 'o': R(HAZ, 6), 'O': R(HAZ, 8), 'n': R(HAZ, 3), 's': (24, 30, 44, 255)}
    pinta(['................',
           '............00..',
           '...........0ww0.',
           '..........04wv10',
           '.........0433v10',
           '........0433210.',
           '.......0433210..',
           '......0oO3210...',
           '.....04noo10....',
           '....0433no0.....',
           '...0433210......',
           '..0433210.......',
           '.0433210........',
           '.013210.........',
           '..0110..........',
           '...00...........'], pal, 'plano_construccion')
    pinta(['................',
           '.0000000000000..',
           '0444444444444v0.',
           '01111111111111v0',
           '.0232323v323230.',
           '.022222vwv22220.',
           '.03232vw3wv3230.',
           '.0222vw222wv220.',
           '.032vwwwwwwwv30.',
           '.0222w22222w220.',
           '.0323w3wvw3w230.',
           '.0222w2w2w2w220.',
           '.0323wwwwwww230.',
           '.02222222222220.',
           '0444444444444v0.',
           '.0000000000000..'], pal, 'plano_construccion_escrito')
    item_model('plano_construccion', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/plano_construccion'},
                                      'overrides': [{'predicate': {'voltaje:escrito': 1}, 'model': 'voltaje:item/plano_construccion_escrito'}]})
    item_model('plano_construccion_escrito', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/plano_construccion_escrito'}})


def build22():
    build_constructora(); build_trofeo(); build_iconos()


if __name__ == '__main__':
    build22()

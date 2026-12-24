"""Texturas y modelos de la v0.21: la avioneta eléctrica y la máquina recreativa.
    python3 arte_v21.py
"""
from arte_v20 import juntar_item, ROT4
from arte_defensa_v6 import *

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje'))
CREMA = ramp('#4a463f', '#6d685e', '#8f897d', '#aca697', '#c4beae', '#d7d2c3', '#e5e1d5', '#f0ede4', '#f8f6f0', '#ffffff')
PETROLEO = ramp('#04161c', '#07242d', '#0b3440', '#104655', '#165a6b', '#1f7083', '#2f889b', '#4ba2b4', '#74becd', '#a6dbe5')


def V(n):
    return n if ':' in n else f'voltaje:block/{n}'


def B(n, **k):
    return dict({'model': f'voltaje:block/{n}'}, **{a: v for a, v in k.items() if v})


arte_maq.V = V


def modelo(nombre, tex, els, rt='minecraft:cutout', parent='minecraft:block/block', display=None):
    model(nombre, block_model({k: V(v) for k, v in tex.items()}, arreglar_uv(els), parent=parent, render_type=rt, display=display))


def blockstate(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def luz(c, borde):
    t = Tex(); t.rect(0, 0, 15, 15, c); t.border(0, 0, 15, 15, borde)
    return t


# ====================================================================== avioneta
def chapa(r, base, seed, junta=7):
    """Chapa pintada: casi lisa, con sus juntas y una fila de remaches, como la de un avión."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 1 if h2(x, y, seed) > 0.93 else -1 if h2(x, y, seed + 1) > 0.95 else 0
            t.px(x, y, R(r, base + k))
    t.hline(0, 15, 0, R(r, base + 2)); t.hline(0, 15, 15, R(r, base - 2))
    if junta:
        t.vline(junta, 1, 14, R(r, base - 2)); t.vline(junta + 1, 1, 14, R(r, base + 1))
        for y in range(2, 15, 3):
            t.px(junta - 2, y, R(r, base - 1)); t.px(junta + 3, y, R(r, base - 1))
    return t


def ala_tex():
    """El ala por arriba: costillas cada 8 píxeles y una banda de color en el borde de ataque."""
    t = chapa(CREMA, 7, 2101, junta=0)
    for x in (0, 8):
        t.vline(x, 0, 15, R(CREMA, 5)); t.vline(x + 1, 0, 15, R(CREMA, 9))
        for y in range(2, 15, 3):
            t.px(x + 3, y, R(CREMA, 6))
    return t


def tablero():
    """El cuadro de mandos: dos relojes, el horizonte y unas luces."""
    t = metal(GRAPH, 3, 2110)
    t.border(0, 0, 15, 15, R(GRAPH, 6), R(GRAPH, 1))
    for cx in (3, 12):
        for y in range(16):
            for x in range(16):
                d = dist(x, y, cx, 5)
                if d <= 2.6:
                    t.px(x, y, R(GRAPH, 0) if d <= 1.9 else R(BRASS, 7))
        t.px(cx, 5, (255, 255, 255, 255)); t.px(cx + 1, 4, R(RED, 7))
    for y in range(3, 8):
        for x in range(6, 10):
            t.px(x, y, (86, 170, 240, 255) if y < 5 else (255, 255, 255, 255) if y == 5 else (142, 92, 46, 255))
    for i, c in enumerate((CYAN, GREEN, AMBER, RED, CYAN, GREEN)):
        t.px(2 + i * 2, 11, R(c, 7)); t.px(3 + i * 2, 12, R(c, 4))
    t.hline(2, 13, 14, R(CYAN, 6))
    return t


def rayo_cola():
    """El dibujo de la cola: un rayo amarillo sobre azul."""
    t = chapa(PETROLEO, 4, 2115, junta=0)
    dib = ['......####......', '.....####.......', '....####........', '...####.........', '..#########.....', '.....#####......', '....####........', '...####.........', '..###...........', '..#.............']
    for y, f in enumerate(dib):
        for x, c in enumerate(f):
            if c == '#':
                t.px(x + 2, y + 3, R(HAZ, 7 if y % 2 else 6))
    return t


def rueda_avion():
    """Una rueda de goma con la llanta de acero."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 8:
                continue
            a = math.atan2(y - 7.5, x - 7.5)
            t.px(x, y, R(GRAPH, 1 if d > 7 else 3 if d > 5.2 else 1) if d > 4.6 else R(STEEL, 9 if d < 1.4 else 3 if math.cos(a * 5) > 0.72 and d > 2 else 7 if y < 8 else 6))
    return t


def disco_helice():
    """La hélice girando deprisa: un disco casi transparente con las puntas marcadas."""
    n = 64
    t = Tex(n, n)
    for y in range(n):
        for x in range(n):
            dx, dy = (x + 0.5 - n / 2) / (n / 2), (y + 0.5 - n / 2) / (n / 2)
            r, a = math.hypot(dx, dy), math.atan2(dy, dx)
            if r > 1:
                continue
            brillo = max(0, math.cos(a * 3 + r * 1.6)) ** 6
            if r > 0.9:
                t.px(x, y, (250, 196, 60, int(70 + 90 * brillo)))
            else:
                t.px(x, y, (206, 214, 222, int(20 + 70 * brillo * (0.4 + 0.6 * r))))
    return t


AVI = {'blanca': 'avioneta_blanca', 'ala': 'avioneta_ala', 'azul': 'avioneta_azul', 'osc': 'avioneta_oscura', 'acero': 'avioneta_acero', 'graf': 'avioneta_grafito', 'cuero': 'avioneta_cuero',
       'tablero': 'avioneta_tablero', 'rayo': 'avioneta_rayo', 'cian': 'avioneta_cian', 'roja': 'avioneta_luz_roja', 'verde': 'avioneta_luz_verde', 'luz': 'avioneta_luz', 'cristal': 'avioneta_cristal',
       'aviso': 'avioneta_naranja', 'rejilla': 'avioneta_rejilla', 'bobina': 'avioneta_bobina', 'rueda': 'avioneta_rueda', 'banda': 'avioneta_banda', 'pala': 'avioneta_pala',
       'laton': 'create:block/brass_block', 'particle': 'avioneta_blanca'}


def build_avioneta():
    """El suelo es y = 0 y mira a +z. Piloto en z = 5,8 y pasajero en z = -11,5; el fuselaje va de y = 9 a 24."""
    save(chapa(CREMA, 7, 2100), 'avioneta_blanca'); save(ala_tex(), 'avioneta_ala'); save(chapa(PETROLEO, 5, 2102), 'avioneta_azul')
    save(metal(GRAPH, 4, 2103), 'avioneta_oscura'); save(metal(STEEL, 8, 2104), 'avioneta_acero'); save(metal(GRAPH, 2, 2105), 'avioneta_grafito'); save(cuero(), 'avioneta_cuero')
    save(tablero(), 'avioneta_tablero'); save(rayo_cola(), 'avioneta_rayo'); save(luz_plana(CYAN, 8), 'avioneta_cian'); save(luz_plana(RED, 7), 'avioneta_luz_roja')
    save(luz_plana(GREEN, 7), 'avioneta_luz_verde'); save(luz((255, 248, 224, 255), (255, 226, 150, 255)), 'avioneta_luz'); save(ventana(), 'avioneta_cristal')
    save(chapa(HAZ, 5, 2106, junta=0), 'avioneta_naranja'); save(rejilla_motor(), 'avioneta_rejilla'); save(rueda_avion(), 'avioneta_rueda'); save(pala_tex(), 'avioneta_pala')
    t = Tex(); coil_h(t, 0, 0, 15, 15, COPPER, 6, 2107); save(t, 'avioneta_bobina')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAPH, 1 if y % 4 == 3 else 3 if (x + y // 4) % 5 else 2))
    save(t, 'avioneta_banda')
    save(disco_helice(), 'avioneta_disco', kind='entity')

    # ---- la cabina: de z = -22 a 14. Su punto (8, -4, 8) es el centro del suelo de la avioneta
    p = en(8, -4, 8)
    c = [p((-7, 8.4, -22), (7, 9.6, 14), '#osc'), p((-7.6, 9.6, -22), (7.6, 12, 14), '#blanca')]
    lado = lambda z0, z1, y1: dos(p, (7.4, 9.6, z0), (9, y1, z1), '#blanca')
    c += lado(-22, -6, 24) + lado(-6, 14, 23.4)
    # la franja azul con su línea de luz, los marcos de acero de arriba y los refuerzos
    c += dos(p, (8.9, 14, -22), (9.3, 18.6, 14), '#azul') + dos(p, (9.2, 18.7, -21.6), (9.5, 19.5, 13.6), '#cian', brillo='todo')
    c += dos(p, (7, 23.4, -20), (9.3, 24.6, 14), '#acero')
    c += [p((-7.4, 12, -22), (7.4, 24, -20.6), '#osc'), p((-7.4, 12, -4.2), (7.4, 21, -3), '#osc')]
    # estribo y tirador de cada lado
    c += dos(p, (9, 10.4, -3), (11.4, 11.2, 4), '#acero') + dos(p, (9.2, 20.6, -1), (9.9, 21.4, 4), '#laton')
    # los dos asientos
    for z in (0, -17.4):
        c += [p((-5, 12, z), (5, 13.8, z + 9), '#cuero'), p((-5, 13.8, z - 1.6), (5, 25, z), '#cuero'), p((-3, 25, z - 1.4), (3, 28.4, z - 0.2), '#cuero')]
    # el tablero del piloto, con la palanca, y la visera
    c += [p((-7.4, 15, 12.4), (7.4, 23.6, 14), '#osc', north=fc('#tablero', uv=[0, 0, 16, 9.4], glow=True)), p((-7.4, 23.6, 10.6), (7.4, 24.4, 14), '#osc'),
          p((-0.5, 12, 9.8), (0.5, 17.6, 10.8), '#acero', rot=giro('x', 22.5, (0, 12, 10.3))), p((-0.9, 17.4, 12), (0.9, 19.4, 13), '#graf')]
    # el marco de la cúpula: el arco de delante, el del medio y el de atrás
    for z in (-3.6, -20.4):
        c += dos(p, (7, 24.6, z), (8, 33, z + 1), '#acero') + [p((-8, 33, z), (8, 34, z + 1), '#acero')]
    c += dos(p, (7.2, 24, 13), (8.2, 34.4, 14), '#acero', rot=giro('x', -22.5, (7.7, 24, 13.5))) + [p((-8.2, 33.6, 13), (8.2, 34.6, 14), '#acero', rot=giro('x', -22.5, (0, 24, 13.5)))]
    c += [p((-0.4, 34, -20), (0.4, 34.6, 10), '#acero')]
    modelo('avioneta_cabina', AVI, c)
    v = [p((-7.4, 24.4, 13.3), (7.4, 33.8, 13.6), '#cristal', rot=giro('x', -22.5, (0, 24, 13.5)))]
    v += dos(p, (7.5, 24.6, -2.6), (7.8, 33.4, 9.8), '#cristal') + dos(p, (7.5, 24.6, -19.4), (7.8, 33.4, -3.6), '#cristal')
    v += [p((-7.4, 33.4, -2.6), (7.4, 33.7, 9.8), '#cristal'), p((-7.4, 33.4, -19.4), (7.4, 33.7, -3.6), '#cristal'), p((-7.4, 24.4, -20.2), (7.4, 33, -19.9), '#cristal')]
    modelo('avioneta_cristal', AVI, v, rt='minecraft:translucent')

    # ---- el morro: su punto (8, 8, 0) va a (0, 17, 14)
    p = en(8, 8, 0)
    m = [p((-9, -8, 0), (9, 7, 10), '#blanca'), p((-8.2, -7.2, 10), (8.2, 6.2, 18), '#blanca'), p((-7, -6, 18), (7, 5.2, 23), '#azul'), p((-7.6, 7, 0), (7.6, 8, 8), '#osc')]
    m += dos(p, (8.9, -3, 0), (9.3, 1.6, 10), '#azul') + dos(p, (8.1, -3, 10), (8.5, 1.6, 18), '#azul') + dos(p, (9.2, 1.7, 0), (9.5, 2.5, 10), '#cian', brillo='todo') + dos(p, (8.4, 1.7, 10), (8.7, 2.5, 18), '#cian', brillo='todo')
    # el motor eléctrico a la vista: bobinas de cobre entre dos aros que brillan
    m += [p((-5.6, -5.2, 23), (5.6, 4.4, 24.6), '#bobina'), p((-6, -5.6, 24.6), (6, 4.8, 25.4), '#cian', brillo='todo'), p((-5, -4.6, 25.4), (5, 3.8, 26.2), '#acero')]
    # tomas de aire, faro y tapas
    m += dos(p, (3, -6.6, 17), (6.6, -3.4, 23.6), '#graf', south=fc('#rejilla', uv=[2, 2, 14, 14])) + dos(p, (8.1, 3.4, 11), (8.7, 5.6, 16.6), '#rejilla')
    m += [p((-2, 5.2, 18.6), (2, 6.8, 22.6), '#graf', south=fc('#luz', uv=[2, 4, 14, 12], glow=True)), p((-2.6, 7.4, 1), (2.6, 8.4, 6), '#acero')]
    modelo('avioneta_morro', AVI, m)

    # ---- la cola: su punto (8, 8, 32) va a (0, 17, -22)
    p = en(8, 8, 32)
    k = [p((-8.2, -7, -9), (8.2, 7, 0), '#blanca'), p((-6.6, -5.2, -20), (6.6, 6.2, -9), '#blanca'), p((-4.8, -3, -30), (4.8, 5.4, -20), '#blanca'), p((-3, -1, -39), (3, 4.6, -30), '#azul')]
    k += dos(p, (8.1, -3, -9), (8.5, 1.6, 0), '#azul') + dos(p, (6.5, -2.4, -20), (6.9, 1.8, -9), '#azul') + dos(p, (4.7, -1.6, -30), (5.1, 2, -20), '#azul')
    k += dos(p, (8.4, 1.7, -9), (8.7, 2.5, 0), '#cian', brillo='todo') + dos(p, (6.8, 1.9, -20), (7.1, 2.7, -9), '#cian', brillo='todo') + dos(p, (5, 2.1, -30), (5.3, 2.9, -20), '#cian', brillo='todo')
    # el lomo que baja desde la cúpula, y la deriva con el rayo
    k += [p((-5, 6.6, -9), (5, 10.4, 0), '#blanca'), p((-3.4, 6, -19), (3.4, 8.6, -9), '#blanca'),
          p((-0.9, 5, -38), (0.9, 23, -29), '#azul', rot=giro('x', -22.5, (0, 5, -33)), east=fc('#rayo', uv=[0, 0, 16, 16]), west=fc('#rayo', uv=[0, 0, 16, 16])),
          p((-1.1, 22, -38.4), (1.1, 23.6, -28.6), '#aviso', rot=giro('x', -22.5, (0, 5, -33))), p((-0.6, 5.4, -28), (0.6, 9.4, -20), '#blanca')]
    # el estabilizador
    k += dos(p, (0, 2.6, -37), (20, 4.2, -29.4), '#ala', up=fc('#ala', uv=[0, 0, 16, 8])) + dos(p, (20, 2.4, -37), (21, 4.4, -29), '#aviso')
    k += [p((-0.7, 0.6, -40.2), (0.7, 2.6, -39), '#luz', brillo='todo')]
    modelo('avioneta_cola', AVI, k)
    # el timón, los elevadores y los alerones cuelgan de su bisagra en (8, 8, 8) hacia -z
    modelo('avioneta_timon', AVI, [pieza((7.2, 1, 2.4), (8.8, 17.6, 8), '#blanca', north=fc('#aviso', uv=[0, 0, 2, 16]))])
    modelo('avioneta_elevador', AVI, [pieza((-10, 7.3, 3), (9, 8.7, 8), '#azul')])

    # ---- un ala: la raíz está en (-12, 8, 8) y va hacia +x. La otra es la misma, reflejada
    for nombre, s in (('avioneta_ala_i', 1), ('avioneta_ala_d', -1)):
        q = lambda f, t, tex, **o: pieza(*((f, t) if s > 0 else ((16 - t[0], f[1], f[2]), (16 - f[0], t[1], t[2]))), tex, **o)
        w = [q((-12, 6.4, -1), (3, 9.6, 20), '#ala'), q((3, 6.7, 0), (17, 9.3, 18.6), '#ala'), q((17, 7, 1), (31, 9, 17), '#ala')]
        w += [q((-12, 6.6, 20), (3, 9.2, 21.2), '#aviso'), q((3, 6.9, 18.6), (17, 9, 19.8), '#aviso'), q((17, 7.2, 17), (31, 8.8, 18.2), '#aviso')]
        w += [q((31, 6.8, 1.6), (32, 9.4, 17.4), '#azul'), q((29.6, 7.4, 17.8), (32, 8.6, 18.8), '#verde' if s < 0 else '#roja', brillo='todo')]
        # el carenado de la rueda y el rayo de luz por debajo
        w += [q((-2, 5.6, 5), (6, 6.8, 14), '#osc'), q((-12, 6.1, 9), (28, 6.5, 9.8), '#cian', brillo='todo')]
        modelo(nombre, AVI, w)
    modelo('avioneta_aleron', AVI, [pieza((0, 7.3, 3.4), (16, 8.7, 8), '#azul')])

    # ---- el tren: una pata que cuelga de (8, 16, 8), con su rueda en (8, 6.6, 8), y la de delante
    pata = [pieza((7, 6.6, 7), (9, 16, 9), '#acero'), pieza((6.6, 10, 6.6), (9.4, 14, 9.4), '#laton'), pieza((9, 5.6, 7), (10.2, 9, 9), '#acero')]
    modelo('avioneta_pata', AVI, pata)
    modelo('avioneta_rueda', AVI, rueda(8, 8, 8, 3.4, 2.6, '#rueda', '#banda'))
    # ---- la hélice: el buje en (8, 8, 8), con el cono hacia +z, y una pala hacia arriba
    modelo('avioneta_buje', AVI, [pieza((5, 5, 7), (11, 11, 9.4), '#aviso'), pieza((5, 5, 7.1), (11, 11, 9.3), '#aviso', rot=giro('z', 45, (8, 8, 8))), pieza((6, 6, 9.4), (10, 10, 11.4), '#aviso'), pieza((7, 7, 11.4), (9, 9, 13), '#laton')])
    modelo('avioneta_helice', AVI, [box([6.8, 10, 7.8], [9.2, 23.4, 8.5], {'north': fc('#pala', uv=[0, 0, 16, 16]), 'south': fc('#pala', uv=[0, 0, 16, 16]), 'east': fc('#graf', uv=[0, 0, 1, 14]),
                                                                       'west': fc('#acero', uv=[0, 0, 1, 14]), 'up': fc('#graf', uv=[0, 0, 3, 1])}, rot=giro('y', 22.5, (8, 8, 8)))])


# ====================================================================== máquina recreativa
NEON = ramp('#2a0a3a', '#4a1262', '#7a1e9a', '#b233c8', '#e858d8', '#ff8ae0', '#ffc8f2')
VIOLETA = ramp('#0f0a1c', '#181029', '#22173a', '#2d1f4c', '#3a2a60', '#4a3778', '#5f4a92')
GRANDES = {'V': ['1...1', '1...1', '1...1', '1...1', '.1.1.', '.1.1.', '..1..'], 'O': ['.111.', '1...1', '1...1', '1...1', '1...1', '1...1', '.111.'], 'L': ['1....', '1....', '1....', '1....', '1....', '1....', '11111'],
           'T': ['11111', '..1..', '..1..', '..1..', '..1..', '..1..', '..1..'], 'A': ['.111.', '1...1', '1...1', '11111', '1...1', '1...1', '1...1'], 'J': ['..111', '...1.', '...1.', '...1.', '...1.', '1..1.', '.11..'],
           'E': ['11111', '1....', '1....', '1111.', '1....', '1....', '11111']}


def cartel(on=True):
    """El letrero de arriba, de 64x16 (en una textura cuadrada de 64): VOLTAJE en amarillo sobre un cielo morado, con dos rayos."""
    t = Tex(64, 64)
    for y in range(16):
        for x in range(64):
            t.px(x, y, R(NEON, 1 if y < 5 else 0 if y < 11 else 2))
    for i in range(26):
        t.px(int(h2(i, 1, 2150) * 62) + 1, int(h2(i, 2, 2150) * 13) + 1, R(NEON, 4 + i % 3))
    t.border(0, 0, 63, 15, R(NEON, 5), R(NEON, 4))
    x = 11
    for c in 'VOLTAJE':
        for j, f in enumerate(GRANDES[c]):
            for i, b in enumerate(f):
                if b == '1':
                    t.px(x + i + 1, 5 + j + 1, R(NEON, 0))
                    t.px(x + i, 5 + j, R(HAZ, 7 if j < 3 else 6 if j < 5 else 5))
        x += 6
    for x0 in (3, 55):
        for y, (a, b) in enumerate(((3, 5), (2, 4), (1, 3), (1, 5), (2, 4), (2, 3), (1, 2), (0, 1))):
            for x in range(a, b + 1):
                t.px(x0 + x, 4 + y, R(CYAN, 8 if y < 4 else 6))
    if not on:
        for y in range(16):
            for x in range(64):
                r, g, b, a = (int(v) for v in t.a[y, x]); k = (r + g + b) // 3
                t.px(x, y, (int(r * 0.22 + k * 0.1), int(g * 0.22 + k * 0.1), int(b * 0.22 + k * 0.1), 255))
    return t


def lado_mueble():
    """El costado, de 32x64 (en una textura cuadrada de 64): un rayo enorme y franjas de colores que bajan."""
    t = Tex(64, 64)
    for y in range(64):
        for x in range(32):
            t.px(x, y, R(VIOLETA, 3 + (1 if h2(x, y, 2160) > 0.94 else 0)))
    for k, (r, i) in enumerate(((CYAN, 6), (NEON, 4), (HAZ, 6))):
        for x in range(32):
            y0 = 52 - x // 2 - k * 5
            for y in range(y0, y0 + 3):
                if 0 <= y < 64:
                    t.px(x, y, R(r, i if y - y0 < 2 else i - 2))
    pts = [(20, 6), (9, 24), (15, 24), (8, 42), (25, 19), (17, 19), (25, 6)]
    from PIL import Image as I, ImageDraw as D
    m = I.new('L', (32, 64)); D.Draw(m).polygon(pts, fill=255); m2 = I.new('L', (32, 64)); D.Draw(m2).line(pts + pts[:1], fill=255, width=3)
    for y in range(64):
        for x in range(32):
            if m.getpixel((x, y)):
                t.px(x, y, R(HAZ, 7 if y < 22 else 6))
            elif m2.getpixel((x, y)):
                t.px(x, y, R(VIOLETA, 0))
    t.border(0, 0, 31, 63, R(STEEL, 8), R(STEEL, 4))
    return t


def frente_mueble(on):
    """La puerta de las monedas: dos ranuras encendidas y la cerradura."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(VIOLETA, 2 + (1 if h2(x, y, 2165) > 0.9 else 0)))
    t.rect(3, 3, 12, 13, R(GRAPH, 4)); t.border(3, 3, 12, 13, R(STEEL, 9), R(STEEL, 4))
    for x in (5, 9):
        t.rect(x, 5, x + 1, 8, R(FIRE, 6 if on else 1)); t.vline(x, 5, 8, R(FIRE, 8 if on else 2)); t.px(x, 9, R(GRAPH, 0)); t.px(x + 1, 9, R(GRAPH, 0))
    t.rect(6, 11, 9, 12, R(GRAPH, 1)); t.px(11, 8, R(BRASS, 8)); t.px(11, 9, R(BRASS, 4))
    return t


def panel_mueble():
    """El tablero de los mandos, visto desde arriba (el que juega mira hacia abajo del dibujo): a su izquierda la palanca."""
    t = metal(GRAPH, 3, 2170)
    for x in range(16):
        t.px(x, 2, R(CYAN, 6) if x > 8 else R(NEON, 4))
    for y in range(16):
        for x in range(16):
            d = dist(x, y, 11, 4)
            if d < 1.5:
                t.px(x, y, R(GRAPH, 0 if d < 1 else 7))
    return t


def build_recreativa():
    save(cartel(), 'recreativa_cartel'); save(cartel(False), 'recreativa_cartel_off'); save(lado_mueble(), 'recreativa_lado')
    save(frente_mueble(True), 'recreativa_frente'); save(frente_mueble(False), 'recreativa_frente_off'); save(panel_mueble(), 'recreativa_panel')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(VIOLETA, 1 + (1 if h2(x, y, 2171) > 0.9 else 0)))
    save(t, 'recreativa_dentro')
    save(luz_plana(NEON, 4), 'recreativa_neon'); save(luz((58, 30, 78, 255), (42, 20, 58, 255)), 'recreativa_neon_off')
    save(rejilla_motor(), 'recreativa_rejilla')
    for n, r, i in (('rojo', RED, 6), ('amarillo', HAZ, 7), ('azul', CYAN, 6), ('verde', GREEN, 6)):
        save(luz_plana(r, i), 'recreativa_boton_' + n)
    save(metal(STEEL, 8, 2172), 'recreativa_acero')
    for on in (True, False):
        s = '_on' if on else ''
        o = '' if on else '_off'
        T = {'lado': 'recreativa_lado', 'frente': 'recreativa_frente' + o, 'panel': 'recreativa_panel', 'dentro': 'recreativa_dentro', 'neon': 'recreativa_neon' + o, 'rejilla': 'recreativa_rejilla', 'cartel': 'recreativa_cartel' + o,
             'acero': 'recreativa_acero', 'rojo': 'recreativa_boton_rojo', 'amarillo': 'recreativa_boton_amarillo', 'azul': 'recreativa_boton_azul', 'verde': 'recreativa_boton_verde', 'particle': 'recreativa_dentro'}
        br = 'todo' if on else ()

        def costado(y0, y1, z0, z1=16):
            """Las dos paredes, con su trozo del dibujo grande. Se parte entre los dos bloques."""
            for x0 in (0, 15):
                a, b = 'west' if x0 == 0 else 'east', 'east' if x0 == 0 else 'west'
                uv = [z0 / 2, 16 - y1 / 2, z1 / 2, 16 - y0 / 2]
                els.append((y0, y1, dict(f=(x0, y0, z0), t=(x0 + 1, y1, z1), tex='#acero', caras={a: fc('#lado', uv=uv if a == 'west' else [uv[2], uv[1], uv[0], uv[3]]), b: '#dentro'})))
                # el canto, con su tira de neón
                els.append((y0, y1, dict(f=(x0 + 0.2, y0, z0 - 0.3), t=(x0 + 0.8, y1, z0), tex='#neon', caras={}, brillo=br)))

        els = []
        costado(0, 12, 3); costado(12, 16, 1.4); costado(16, 17.4, 1.4); costado(17.4, 27, 5.4); costado(27, 32, 2.6)
        p = lambda f, t, tex, rot=None, brillo=(), **c: els.append((f[1], t[1], dict(f=f, t=t, tex=tex, caras=c, rot=rot, brillo=brillo)))
        # la puerta de las monedas, un zócalo y la trasera
        p((1, 1, 4), (15, 12, 15.4), '#dentro', north=fc('#frente', uv=[1, 2, 15, 14], glow=on)); p((0.4, 0, 4.4), (15.6, 1, 15.6), '#acero')
        # el tablero
        p((1, 12, 1.8), (15, 15.4, 15.4), '#dentro', up=fc('#panel', uv=[1, 2, 15, 15.4]), north='#acero'); p((1, 15.4, 5.8), (15, 16, 15.4), '#dentro')
        for x, z, c in ((5.6, 2.6, 'rojo'), (3, 2.6, 'amarillo'), (6.2, 4.3, 'azul'), (3.6, 4.3, 'verde')):
            p((x, 15.4, z), (x + 1.2, 15.8, z + 1.2), '#' + c, brillo=br)
        # detrás de la pantalla, inclinado, y sus marcos
        p((1, 16, 12), (15, 27, 15.4), '#dentro')
        p((1, 16.6, 6.4), (15, 28.6, 7.4), '#dentro', rot=giro('x', 22.5, (8, 16.6, 6.4)))
        p((1, 16.4, 5.7), (15, 17.6, 6.6), '#acero', rot=giro('x', 22.5, (8, 16.6, 6.4)))
        # el letrero, el altavoz por debajo y la tapa
        p((1, 27.4, 3.2), (15, 31.4, 15.4), '#dentro', north=fc('#cartel', uv=[0, 0, 16, 4], glow=on), down='#rejilla'); p((0.2, 31.4, 2.8), (15.8, 32, 15.8), '#acero')
        p((1, 27, 2.9), (15, 27.4, 3.6), '#neon', brillo=br); p((1, 31.1, 2.9), (15, 31.4, 3.4), '#neon', brillo=br)
        for parte, a in (('abajo', 0), ('arriba', 16)):
            l = []
            for y0, y1, d in els:
                if (y0 + y1) / 2 < 16 if a == 0 else (y0 + y1) / 2 >= 16:
                    r = d.get('rot')
                    if r:
                        r = dict(r, origin=[r['origin'][0], r['origin'][1] - a, r['origin'][2]])
                    f, t = d['f'], d['t']
                    l.append(pieza((f[0], f[1] - a, f[2]), (t[0], t[1] - a, t[2]), d['tex'], rot=r, brillo=d.get('brillo', ()), **d['caras']))
            modelo(f'recreativa_{parte}{s}', T, l)
        if on:
            # la palanca, que se mueve al jugar: gira en (8, 8, 8)
            modelo('recreativa_palanca', T, [pieza((7.6, 8, 7.6), (8.4, 10.6, 8.4), '#acero'), pieza((7, 10.4, 7), (9, 12.2, 9), '#rojo')])
    var = {}
    for f, ry in ROT4.items():
        for h, n in (('lower', 'recreativa_abajo'), ('upper', 'recreativa_arriba')):
            for on in (False, True):
                var[f'activa={str(on).lower()},facing={f},half={h}'] = B(n + ('_on' if on else ''), y=ry)
    blockstate('maquina_recreativa', {'variants': var})
    juntar_item('maquina_recreativa', ['recreativa_abajo_on', 'recreativa_arriba_on'], dy=(0, 16),
                display={'gui': {'rotation': [22, 215, 0], 'translation': [0, -3.6, 0], 'scale': [0.44, 0.44, 0.44]}, 'fixed': {'translation': [0, -4, 0], 'scale': [0.5, 0.5, 0.5]},
                         'ground': {'scale': [0.25, 0.25, 0.25]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 0.5, 0], 'scale': [0.3, 0.3, 0.3]},
                         'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, -1, 0], 'scale': [0.32, 0.32, 0.32]}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -1, 0], 'scale': [0.32, 0.32, 0.32]}})


# ====================================================================== los relojes de la avioneta
def reloj_avion(t, cx, cy, marcas, dentro=True):
    """Un reloj redondo de radio 19: aro de acero, esfera negra y las rayas de alrededor. marcas: (grados, largo, color)."""
    for y in range(cy - 20, cy + 21):
        for x in range(cx - 20, cx + 21):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if d < 19:
                luz = (cx - x + cy - y) / 38
                t.px(x, y, R(STEEL, 6 + round(3 * luz)) if d > 17.6 else R(GRAPH, 0) if d > 16.6 else (14, 17, 22, 255) if dentro else CLEAR)
    for g, largo, c in marcas:
        a = math.radians(g - 90)
        for k in range(largo * 2 + 1):
            r = 16 - k / 2
            t.px(int(math.floor(cx + math.cos(a) * r)), int(math.floor(cy + math.sin(a) * r)), c)


def gui_avioneta():
    """textures/gui/avioneta.png, de 256x128: el panel (146x58) y el aro del horizonte (38x38, en 150,0)."""
    t = Tex(256, 128)
    w, h = 146, 58
    fondo = lambda x, y: R(GRAPH, 3 + (1 if h2(x, y, 2190) > 0.86 else 0) - (1 if h2(x, y, 2191) > 0.9 else 0))
    for y in range(h):
        for x in range(w):
            if (x in (0, w - 1)) and (y in (0, h - 1)):
                continue
            t.px(x, y, fondo(x, y))
    t.border(1, 1, w - 2, h - 2, R(STEEL, 9), R(STEEL, 4))
    for x in range(1, w - 1):
        t.px(x, 0, R(GRAPH, 0)); t.px(x, h - 1, R(GRAPH, 0))
    for y in range(1, h - 1):
        t.px(0, y, R(GRAPH, 0)); t.px(w - 1, y, R(GRAPH, 0))
    for x, y in ((4, 4), (w - 6, 4), (4, h - 6), (w - 6, h - 6), (49, 4), (95, 4), (49, 39), (95, 39)):
        t.rect(x, y, x + 1, y + 1, R(STEEL, 6)); t.px(x, y, R(STEEL, 10)); t.px(x + 1, y + 1, R(GRAPH, 1))
    BL, GR = (232, 236, 240, 255), (130, 140, 152, 255)
    # la velocidad: de -130 a 130 grados, de 0 a 200 km/h; en rojo lo que es muy lento y en verde lo normal
    m = []
    for k in range(0, 201, 5):
        g = -130 + 260 * k / 200
        m.append((g, 1, (210, 60, 50, 255) if k < 43 else (70, 200, 90, 255) if k < 150 else (240, 190, 60, 255)))
    m += [(-130 + 260 * k / 200, 3, BL) for k in range(0, 201, 40)]
    reloj_avion(t, 26, 24, m)
    reloj_avion(t, 73, 24, [])
    reloj_avion(t, 120, 24, [(36 * k + 18, 1, GR) for k in range(10)] + [(36 * k, 3, BL) for k in range(10)])
    # los huecos de las barras y sus dibujos: una hélice y una batería
    for x in (21, 92):
        t.rect(x - 1, 47, x + 48, 52, R(GRAPH, 0)); t.rect(x, 48, x + 47, 51, (22, 26, 34, 255)); t.hline(x - 1, x + 48, 53, R(STEEL, 5))
    for y, f in enumerate(('11.....11', '1111.1111', '...121...', '1111.1111', '11.....11')):
        for x, c in enumerate(f):
            if c != '.':
                t.px(8 + x, 47 + y, R(HAZ, 6 if c == '1' else 8))
    for y, f in enumerate(('11111111.', '1..2...1.', '1.222..11', '1..222.11', '1...2..1.', '11111111.')):
        for x, c in enumerate(f):
            if c != '.':
                t.px(80 + x, 47 + y, R(CYAN, 6 if c == '1' else 8))
    # el aro del horizonte: dentro se ve lo de abajo, y las esquinas lo tapan como el panel
    for y in range(38):
        for x in range(38):
            d = math.hypot(x + 0.5 - 19, y + 0.5 - 19)
            if d >= 16:
                t.px(150 + x, y, t.get(54 + x, 5 + y))
    for g in range(-60, 61, 20):
        a = math.radians(g - 90)
        for k in range(3 if g % 60 else 5):
            r = 16 - k / 2
            t.px(150 + int(19 + math.cos(a) * r), int(19 + math.sin(a) * r), BL)
    for x in list(range(8, 15)) + list(range(23, 30)):
        t.px(150 + x, 19, R(HAZ, 7)); t.px(150 + x, 20, R(HAZ, 3))
    for x, y in ((14, 20), (14, 21), (23, 20), (23, 21), (18, 18), (19, 18), (18, 19), (19, 19)):
        t.px(150 + x, y, R(HAZ, 7))
    t.img().save(f'{px.OUT}/textures/gui/avioneta.png')
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/avioneta_electrica'}}, open(f'{px.OUT}/models/item/avioneta_electrica.json', 'w'), indent=2)


def build():
    build_avioneta(); build_recreativa(); gui_avioneta()


if __name__ == '__main__':
    build()

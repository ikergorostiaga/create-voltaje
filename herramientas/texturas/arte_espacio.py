"""Texturas y modelos de Voltaje: Espacio (primera parte): el suelo de la Luna, los minerales, los bloques de la base, las
máquinas y la bandera.      python3 arte_espacio.py
"""
from arte_defensa_v7 import *

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'espacio', 'src', 'main', 'resources', 'assets', 'voltaje_espacio'))
for _d in ('blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item', 'textures/luz', 'textures/entity', 'textures/particle', 'textures/models/armor', 'particles'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)

LUNA = ramp('#2a2a2c', '#3a3a3d', '#4b4b4e', '#5c5c60', '#6d6d71', '#7e7e82', '#8f8f92', '#a0a0a2', '#b2b1b1', '#c5c3c1', '#d8d5d1', '#eae7e2')
ROCA = ramp('#1b1b1f', '#27272c', '#33333a', '#414148', '#505057', '#606066', '#717176', '#838387', '#969699', '#abaaac')
TITANIO = ramp('#16202c', '#22303f', '#304354', '#41586b', '#547083', '#6b899c', '#86a4b5', '#a4bfcd', '#c5dae4', '#e6f3f8', '#ffffff')
TURQ = ramp('#03201f', '#063634', '#0a504d', '#0f6f69', '#159188', '#1fb5a8', '#38d6c4', '#6cecd9', '#a9f8ea', '#e2fffa')
HOLLIN = ramp('#08070a', '#110f13', '#1b181d', '#262228', '#322d34', '#403a42', '#514952')
MAGMA = ramp('#4a0f04', '#8a1d05', '#c53a08', '#f0650f', '#ff9a24', '#ffcb4d', '#fff0a0')
ORO = ramp('#4a2a08', '#7a480c', '#ad6e14', '#d9971f', '#f3bd3a', '#ffdd70', '#fff3b8')
LITIO = ramp('#3a1f45', '#5b3168', '#82498f', '#aa68b4', '#cc8fd4', '#e6b9ea', '#fbe6fc')
HIERRO = ramp('#4d2b1c', '#6f412b', '#96603f', '#bb8358', '#d8a77c', '#eccba6')


def V(n):
    return n if ':' in n else 'voltaje:block/marco' if n == 'marco' else f'voltaje_espacio:block/{n}'


def B(n):
    return f'voltaje_espacio:block/{n}'


arte_maq.V = V


def modelo(nombre, tex, els, rt='minecraft:cutout', parent='minecraft:block/block', display=None):
    model(nombre, block_model({k: V(v) for k, v in tex.items()}, arreglar_uv(els), parent=parent, render_type=rt, display=display))


def blockstate(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def objeto(nombre, padre=None, gui=None, mano=False):
    if padre:
        item_model(nombre, {'parent': B(padre), **({'display': {'gui': gui}} if gui else {})})
    else:
        item_model(nombre, {'parent': 'minecraft:item/' + ('handheld' if mano else 'generated'), 'textures': {'layer0': f'voltaje_espacio:item/{nombre}'}})


def cubo_entero(nombre, giros=False, rt=None):
    model(nombre, {'parent': 'minecraft:block/cube_all', **({'render_type': rt} if rt else {}), 'textures': {'all': V(nombre)}})
    if giros:
        # girado de cuatro maneras al azar: no se nota que se repite
        blockstate(nombre, {'variants': {'': [{'model': B(nombre), **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}})
    else:
        blockstate(nombre, {'variants': {'': {'model': B(nombre)}}})
    objeto(nombre, nombre)


def suelo_variado(nombre, liso, marcado):
    """Casi siempre liso y, de vez en cuando, un bloque con hoyitos: si los llevan todos, se ve la cuadrícula."""
    save(liso, nombre); save(marcado, nombre + '_hoyos'); cubo_entero(nombre)
    model(nombre + '_hoyos', {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(nombre + '_hoyos')}})
    blockstate(nombre, {'variants': {'': [{'model': B(m), 'weight': p, **({'y': y} if y else {})} for m, p in ((nombre, 7), (nombre + '_hoyos', 1)) for y in (0, 90, 180, 270)]}})


# ====================================================================== el suelo
def polvo(r, base, seed, crater=None):
    """Polvo fino con piedrecitas y, si se pide, un crater pequeño."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 2, y // 2, seed) * 0.6 + h2(x, y, seed + 1) * 0.4
            t.px(x, y, R(r, base + (-1 if n < 0.24 else 1 if n > 0.76 else 0)))
    for i in range(7):
        x, y = int(h2(i, 3, seed) * 15), int(h2(i, 4, seed) * 15)
        t.px(x, y, R(r, base + 2)); t.px((x + 1) % 16, (y + 1) % 16, R(r, base - 2))
    for cx, cy, rad in crater or ():
        for y in range(16):
            for x in range(16):
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
                d = math.hypot(dx, dy)
                if d < rad - 0.6:
                    # la luz viene de arriba a la izquierda: dentro del hoyo, al revés
                    t.px(x, y, R(r, base - 2 + (1 if dx + dy > 0 else 0)))
                elif d < rad + 0.5:
                    t.px(x, y, R(r, base + (2 if dx + dy < 0 else 1)))
    return t


def piedra(seed, r=ROCA, base=5):
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 3, y // 2, seed) * 0.55 + h2(x, y, seed + 1) * 0.45
            t.px(x, y, R(r, base + (-2 if n < 0.18 else -1 if n < 0.36 else 1 if n > 0.74 else 0)))
    # grietas que doblan
    for i in range(3):
        x, y = int(h2(i, 5, seed) * 16), int(h2(i, 6, seed) * 16)
        for k in range(6):
            t.px(x % 16, y % 16, R(r, base - 3)); t.px(x % 16, (y + 1) % 16, R(r, base + 2))
            x += 1 if h2(i, k, seed + 7) < 0.7 else 0; y += (1 if h2(i, k, seed + 8) < 0.45 else 0) * (1 if i % 2 else -1)
    return t


def mena(seed, r, brillo=False):
    """La piedra con vetas de mineral: racimos de cristales con su sombra."""
    t = piedra(1700)
    for i, (cx, cy) in enumerate(((3, 3), (11, 2), (7, 7), (13, 10), (3, 11), (9, 13))):
        forma = (((0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (1, 2)), ((0, 0), (1, 0), (1, 1), (2, 1)), ((1, 0), (0, 1), (1, 1), (2, 1), (1, 2), (2, 2)))[i % 3]
        ox, oy = cx - 1, cy - 1
        for x, y in forma:
            t.px((ox + x + 1) % 16, (oy + y + 1) % 16, R(ROCA, 1))
        for k, (x, y) in enumerate(forma):
            t.px((ox + x) % 16, (oy + y) % 16, R(r, len(r) - 2 if k == 0 else len(r) - 3 if k < 3 else len(r) - 5))
        t.px((ox + forma[0][0]) % 16, (oy + forma[0][1]) % 16, R(r, len(r) - 1))
    return t


def ladrillos():
    t = Tex()
    for y in range(16):
        fila = y // 4
        for x in range(16):
            xx = (x + (4 if fila % 2 else 0)) % 16
            lad = (xx // 8 + fila * 2)
            k = 7 + int(h2(lad, 1, 1711) * 2) + (h2(x, y, 1712) > 0.86) - (h2(x, y, 1713) > 0.9)
            if y % 4 == 3 or xx % 8 == 7:
                k = 3
            elif y % 4 == 0 or xx % 8 == 0:
                k += 1
            t.px(x, y, R(LUNA, k - 1))
    return t


def hielo():
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 2, y // 2, 1720)
            c = R(HIELO, 6 + (n > 0.6) - (n < 0.25))
            t.px(x, y, (*c[:3], 215))
    for i in range(4):
        x, y = int(h2(i, 1, 1721) * 14), int(h2(i, 2, 1721) * 8)
        for k in range(7):
            t.px((x + k // 2) % 16, (y + k) % 16, (*R(HIELO, 9)[:3], 240)); t.px((x + k // 2 + 1) % 16, (y + k) % 16, (*R(HIELO, 4)[:3], 225))
    # polvo atrapado
    for i in range(9):
        t.px(int(h2(i, 3, 1722) * 16), int(h2(i, 4, 1722) * 16), (*R(LUNA, 7)[:3], 235))
    t.border(0, 0, 15, 15, (*R(HIELO, 8)[:3], 230), (*R(HIELO, 5)[:3], 230))
    return t


def roca_helio(brillo=False):
    t = piedra(1730, HOLLIN, 4)
    g = Tex()
    # vetas de helio que se cruzan
    for i in range(5):
        x, y = int(h2(i, 1, 1731) * 16), int(h2(i, 2, 1731) * 16)
        sx = 1 if i % 2 else -1
        for k in range(9):
            for d, c in ((0, R(TURQ, 7 if k % 3 else 8)), (1, R(TURQ, 3))):
                t.px((x + d) % 16, y % 16, c)
                if d == 0:
                    g.px((x + d) % 16, y % 16, c)
            x += sx if h2(i, k, 1732) < 0.6 else 0; y += 1 if h2(i, k, 1733) < 0.6 else 0
    return g if brillo else t


def cristal_helio():
    """Un racimo de cristales de pie."""
    t = Tex()
    for cx, base, alto, ancho, inclina in ((8, 15, 14, 2, 0), (4, 15, 8, 1, -0.18), (12, 15, 9, 1, 0.2), (6, 15, 6, 1, 0.1), (10, 15, 11, 1, 0.06), (2, 15, 4, 1, -0.2), (14, 15, 4, 1, 0.2)):
        for y in range(alto):
            yy = base - y
            m = cx + inclina * y
            w = ancho if y < alto - 2 else ancho - 1 if y < alto - 1 else 0
            for d in range(-ancho, ancho + 1):
                if abs(d) > w:
                    continue
                x = int(round(m + d))
                k = 4 + 3 * y / alto + (2 if d == -w or (w == 0) else -1 if d == w and w else 1)
                t.px(x, yy, R(TURQ, int(k)))
    for x, y in ((8, 3), (4, 9), (11, 7)):
        t.px(x, y, WHITE)
    return t


def meteorito(fr=0, brillo=False):
    t = piedra(1740, HOLLIN, 3)
    g = Tex()
    for i in range(6):
        x, y = int(h2(i, 1, 1741) * 16), int(h2(i, 2, 1741) * 16)
        for k in range(8):
            c = R(MAGMA, 3 + int(round(1.6 * math.sin(fr * math.pi / 4 + i * 1.7 + k * 0.5))) + (k % 4 == 0))
            t.px(x % 16, y % 16, c); g.px(x % 16, y % 16, c)
            if h2(i, k, 1743) < 0.4:
                t.px((x + 1) % 16, y % 16, R(MAGMA, 1))
            x += 1 if h2(i, k, 1744) < 0.55 else 0; y += (1 if i % 2 else -1) if h2(i, k, 1745) < 0.6 else 0
    for i in range(4):
        x, y = int(h2(i, 8, 1746) * 14) + 1, int(h2(i, 9, 1746) * 14) + 1
        t.px(x, y, R(HOLLIN, 0)); t.px(x + 1, y, R(HOLLIN, 0)); t.px(x, y + 1, R(HOLLIN, 1)); t.px(x + 1, y + 1, R(HOLLIN, 6))
    return g if brillo else t


def con_brillo(nombre, base, glow, anim=None):
    """Un cubo con una capa que brilla en la oscuridad."""
    save(base, nombre, anim=anim); save(glow, nombre + '_brillo', anim=anim)
    F = {f: fc('#t', f, uv=[0, 0, 16, 16]) for f in FACES}
    modelo(nombre, {'t': nombre, 'g': nombre + '_brillo', 'particle': nombre}, [box((0, 0, 0), (16, 16, 16), F), box((0, 0, 0), (16, 16, 16), {f: fc('#g', f, uv=[0, 0, 16, 16], glow=True) for f in FACES})])
    blockstate(nombre, {'variants': {'': {'model': B(nombre)}}}); objeto(nombre, nombre)


def build_suelo():
    suelo_variado('regolito', polvo(LUNA, 8, 1701), polvo(LUNA, 8, 1703, ((10, 6, 3.1), (3, 12, 1.6))))
    suelo_variado('regolito_oscuro', polvo(LUNA, 4, 1702), polvo(LUNA, 4, 1704, ((6, 6, 2.9), (13, 13, 1.6))))
    save(piedra(1700), 'piedra_lunar'); cubo_entero('piedra_lunar', True)
    save(ladrillos(), 'ladrillos_lunares'); cubo_entero('ladrillos_lunares')
    for n, r in (('mena_titanio', TITANIO), ('mena_hierro_lunar', HIERRO), ('mena_litio_lunar', LITIO)):
        save(mena(1, r), n); cubo_entero(n)
    save(hielo(), 'hielo_lunar'); cubo_entero('hielo_lunar', rt='minecraft:translucent')
    con_brillo('roca_helio', roca_helio(), roca_helio(True))
    con_brillo('roca_meteorito', strip([meteorito(f) for f in range(8)]), strip([meteorito(f, True) for f in range(8)]), {'frametime': 5, 'interpolate': True})
    save(cristal_helio(), 'cristal_helio')
    F = lambda e: {f: fc('#cross', uv=[0, 0, 16, 16], glow=True) for f in e}
    modelo('cristal_helio', {'cross': 'cristal_helio', 'particle': 'cristal_helio'}, [
        box((0.8, 0, 8), (15.2, 16, 8), F(('north', 'south')), rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': True}, shade=False),
        box((8, 0, 0.8), (8, 16, 15.2), F(('east', 'west')), rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': True}, shade=False)])
    blockstate('cristal_helio', {'variants': {f'facing={f}': {'model': B('cristal_helio'), **g} for f, g in GIROS6.items()}})
    save(cristal_helio(), 'cristal_helio', 'item'); objeto('cristal_helio')
    # escaleras y losa, con los modelos del juego
    T = {k: V('ladrillos_lunares') for k in ('bottom', 'top', 'side')}
    for suf, padre in (('', 'stairs'), ('_dentro', 'inner_stairs'), ('_fuera', 'outer_stairs')):
        model('escaleras_ladrillos_lunares' + suf, {'parent': f'minecraft:block/{padre}', 'textures': T})
    v = {}
    Y = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    for f, y0 in Y.items():
        for h in ('bottom', 'top'):
            for forma in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                y = y0
                if h == 'bottom' and forma.endswith('left'):
                    y = (y0 + 270) % 360
                if h == 'top' and forma.endswith('right'):
                    y = (y0 + 90) % 360
                m = {'model': B('escaleras_ladrillos_lunares' + ('' if forma == 'straight' else '_dentro' if forma.startswith('inner') else '_fuera'))}
                if h == 'top':
                    m['x'] = 180
                if y:
                    m['y'] = y
                if h == 'top' or y:
                    m['uvlock'] = True
                v[f'facing={f},half={h},shape={forma}'] = m
    blockstate('escaleras_ladrillos_lunares', {'variants': v}); objeto('escaleras_ladrillos_lunares', 'escaleras_ladrillos_lunares')
    model('losa_ladrillos_lunares', {'parent': 'minecraft:block/slab', 'textures': T}); model('losa_ladrillos_lunares_arriba', {'parent': 'minecraft:block/slab_top', 'textures': T})
    blockstate('losa_ladrillos_lunares', {'variants': {'type=bottom': {'model': B('losa_ladrillos_lunares')}, 'type=top': {'model': B('losa_ladrillos_lunares_arriba')},
                                                       'type=double': {'model': B('ladrillos_lunares')}}})
    objeto('losa_ladrillos_lunares', 'losa_ladrillos_lunares')


# ====================================================================== la base
def panel():
    """Chapa blanca con el canto hundido, tornillos y una junta."""
    t = metal(BLANCO, 7, 1750)
    t.border(0, 0, 15, 15, R(BLANCO, 5), R(BLANCO, 4))
    t.border(1, 1, 14, 14, R(BLANCO, 9), R(BLANCO, 6))
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        t.px(x, y, R(STEEL, 9)); t.px(x + 1, y, R(STEEL, 7)); t.px(x, y + 1, R(STEEL, 7)); t.px(x + 1, y + 1, R(STEEL, 5))
    t.hline(2, 13, 8, R(BLANCO, 5)); t.hline(2, 13, 9, R(BLANCO, 8))
    # una rejilla pequeña y un arañazo
    for x in range(6, 10):
        t.px(x, 4, R(GRAPH, 5)); t.px(x, 6, R(GRAPH, 5)); t.px(x, 5, R(BLANCO, 8))
    t.px(5, 11, R(BLANCO, 5)); t.px(6, 12, R(BLANCO, 5)); t.px(10, 11, R(BLANCO, 5))
    return t


def bloque_titanio():
    t = Tex()
    brushed(t, 0, 0, 15, 15, TITANIO, 6, 1751)
    t.border(0, 0, 15, 15, R(TITANIO, 9), R(TITANIO, 3)); t.border(1, 1, 14, 14, R(TITANIO, 7), R(TITANIO, 4))
    t.border(4, 4, 11, 11, R(TITANIO, 4), R(TITANIO, 8)); t.rect(5, 5, 10, 10, R(TITANIO, 7))
    for i in range(4):
        t.px(5 + i, 8 - i, R(TITANIO, 9)); t.px(6 + i, 8 - i, R(TITANIO, 8))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(TITANIO, 9))
    return t


def luz_base(brillo=False):
    t = panel()
    g = Tex()
    for y in range(3, 13):
        for x in range(3, 13):
            d = max(abs(x - 7.5), abs(y - 7.5))
            c = R(CYAN, 11 if d < 3 else 10 if d < 4 else 9)
            t.px(x, y, c); g.px(x, y, c)
    t.border(2, 2, 13, 13, R(STEEL, 5), R(STEEL, 8))
    for k in range(3, 13):
        for q in (6, 9):
            t.px(q, k, R(CYAN, 8)); g.px(q, k, R(CYAN, 8))
    return g if brillo else t


def cristal_base():
    """El marco blanco fino y un cristal apenas azulado."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 32
            t.px(x, y, (200, 235, 255, 96) if d in (9, 10, 12) or d in (22, 23) else (150, 205, 235, 38))
    t.border(0, 0, 15, 15, R(BLANCO, 8), R(BLANCO, 5))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(BLANCO, 6))
    return t


def build_base():
    save(panel(), 'panel_base'); cubo_entero('panel_base')
    save(bloque_titanio(), 'bloque_titanio'); cubo_entero('bloque_titanio')
    con_brillo('luz_base', luz_base(), luz_base(True))
    save(cristal_base(), 'cristal_base'); cubo_entero('cristal_base', rt='minecraft:translucent')


# ====================================================================== máquinas: chapa blanca con las aristas de acero
def lateral(seed):
    """El panel hundido de los lados, blanco."""
    t = Tex(); frame(t, seed=seed)
    brushed(t, 2, 2, 13, 13, BLANCO, 7, seed)
    panel_shadow(t)
    return t


def mats():
    save(metal(BLANCO, 7, 1760), 'blanco'); save(plancha(GRAPH, 5, 1761), 'oscuro'); save(metal(STEEL, 8, 1762), 'acero'); save(metal(COPPER, 6, 1763), 'cobre')
    save(metal(GRAPH, 3, 1764), 'grafito'); save(plancha(TITANIO, 6, 1765), 'titanio'); save(metal(ORO, 4, 1766), 'dorado')
    for n, r in (('cian', CYAN), ('morada', PURPLE), ('turquesa', TURQ), ('roja', RED), ('ambar', AMBER)):
        t = Tex()
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(r, len(r) - 3 + (h2(x, y, 5) > 0.7)))
        save(t, 'luz_' + n)
        save(metal(r, 2, 1767), 'apagada_' + n)


MAT = dict(blanco='blanco', osc='oscuro', acero='acero', cobre='cobre', graf='grafito', tit='titanio', oro='dorado', cian='luz_cian', morada='luz_morada', turq='luz_turquesa', roja='luz_roja', ambar='luz_ambar',
           particle='blanco')


def oxigeno_lado(on, fr=0):
    t = lateral(1770)
    # la ventana del agua, con burbujas que suben
    recess(t, 4, 4, 11, 11, GLASS, 1)
    for y in range(5, 11):
        for x in range(5, 11):
            t.px(x, y, R(BLUE, (4 if y > 5 else 7) + (h2(x, y, 1771) > 0.8)))
    if on:
        for i in range(5):
            x = 5 + int(h2(i, 1, 1772) * 6)
            y = 10 - (fr + int(h2(i, 2, 1772) * 8)) % 8
            if 5 <= y <= 10:
                t.px(x, y, R(CYAN, 10))
    # el símbolo O2 en pequeño y dos pilotos
    for x, y in ((4, 13), (5, 13)):
        t.px(x, y, R(GREEN if on else GREEN, 7 if on else 2))
    t.hline(8, 11, 13, R(CYAN, 7 if on else 3)); t.hline(4, 11, 2, R(CYAN, 6))
    return t


def oxigeno_top():
    """El hueco del ventilador: redondo y oscuro, con el canto de acero."""
    t = Tex(); frame(t, seed=1773); brushed(t, 2, 2, 13, 13, BLANCO, 7, 1773)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.4:
                t.px(x, y, R(GRAPH, 1 if d < 4.6 else 7))
    return t


def build_oxigeno():
    n = 8
    A = {'frametime': 3}
    save(oxigeno_lado(False), 'generador_oxigeno_lado'); save(strip([oxigeno_lado(True, f) for f in range(n)]), 'generador_oxigeno_lado_on', anim=A)
    save(strip([only_glow(oxigeno_lado(True, f), lambda x, y: (5 <= x <= 10 and 5 <= y <= 10) or y == 13 and x >= 4 and x <= 11 and x not in (6, 7)) for f in range(n)]), 'generador_oxigeno_brillo', anim=A)
    save(oxigeno_top(), 'generador_oxigeno_top'); bot = Tex(); frame(bot, seed=1774); brushed(bot, 2, 2, 13, 13, STEEL, 5, 1774); save(bot, 'generador_bottom')
    for s in ('', '_on'):
        caras = {**{f: '#lado' for f in LADOS}, 'up': '#top', 'down': '#bot'}
        els = beams(caras) + [box((1, 1, 1), (15, 12.6, 15), {**{f: fc('#lado', uv=[1, 3.4, 15, 15]) for f in LADOS}, 'down': fc('#bot', uv=[1, 1, 15, 15]), 'up': fc('#top', uv=[1, 1, 15, 15])})]
        # la rejilla alrededor del ventilador, y una guarda en cruz por encima
        els += [box((1, 12.6, 1), (15, 15, 2.6), {f: fc('#graf', uv=[0, 0, 14, 2]) for f in ('south', 'up')}), box((1, 12.6, 13.4), (15, 15, 15), {f: fc('#graf', uv=[0, 0, 14, 2]) for f in ('north', 'up')}),
                box((1, 12.6, 2.6), (2.6, 15, 13.4), {f: fc('#graf', uv=[0, 0, 11, 2]) for f in ('east', 'up')}), box((13.4, 12.6, 2.6), (15, 15, 13.4), {f: fc('#graf', uv=[0, 0, 11, 2]) for f in ('west', 'up')}),
                pieza((2, 15.2, 7.6), (14, 15.7, 8.4), '#acero'), pieza((7.6, 15.2, 2), (8.4, 15.7, 14), '#acero')]
        if s:
            els += [box((0.98, 1, 0.98), (15.02, 12.6, 15.02), {f: fc('#brillo', uv=[1, 3.4, 15, 15], glow=True) for f in LADOS})]
        modelo('generador_oxigeno' + s, dict(MAT, lado='generador_oxigeno_lado' + s, top='generador_oxigeno_top', bot='generador_bottom', marco='marco', brillo='generador_oxigeno_brillo', particle='generador_oxigeno_lado'), els)
    aspas = [pieza((6.4, 7.2, 6.4), (9.6, 8.8, 9.6), '#osc'), pieza((7.2, 8.8, 7.2), (8.8, 9.2, 8.8), '#cian', brillo='todo')]
    for g in (0, 45, -45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        aspas += [pieza((7, 7.7, 2.9), (9, 8.2, 6.6), '#blanco', rot=rot), pieza((7, 7.7, 9.4), (9, 8.2, 13.1), '#blanco', rot=rot)]
    modelo('generador_oxigeno_helice', MAT, aspas)
    blockstate('generador_oxigeno', {'variants': {f'activa={str(on).lower()}': {'model': B('generador_oxigeno' + ('_on' if on else ''))} for on in (False, True)}})
    con_piezas('generador_oxigeno', [('generador_oxigeno_helice', (0, 6.6, 0))])


def con_piezas(nombre, piezas_, gui=None):
    """El objeto: el bloque con las piezas que en el mundo se dibujan aparte."""
    d = json.load(open(f'{px.OUT}/models/block/{nombre}.json'))
    for p, (dx, dy, dz) in piezas_:
        c = json.load(open(f'{px.OUT}/models/block/{p}.json'))
        for e in c['elements']:
            for k in ('from', 'to'):
                e[k] = [round(e[k][0] + dx, 3), round(e[k][1] + dy, 3), round(e[k][2] + dz, 3)]
            if 'rotation' in e:
                o = e['rotation']['origin']; e['rotation']['origin'] = [o[0] + dx, o[1] + dy, o[2] + dz]
        d['elements'] += c['elements']; d['textures'].update({k: v for k, v in c['textures'].items() if k not in d['textures']})
    if gui:
        d['display'] = {'gui': gui}
    model(nombre + '_objeto', d); objeto(nombre, nombre + '_objeto')


def aro(r, tex, luz, ancho=1.6, grueso=1.4):
    """Un aro de ocho lados tumbado, centrado en (8, 8, 8), con luces."""
    s = r * math.tan(math.pi / 8) + 0.1
    els = []
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        a, b = 8 - ancho / 2, 8 + ancho / 2
        for f, t in (((8 - s, a, 8 - r), (8 + s, b, 8 - r + grueso)), ((8 - s, a, 8 + r - grueso), (8 + s, b, 8 + r)), ((8 - r, a, 8 - s), (8 - r + grueso, b, 8 + s)), ((8 + r - grueso, a, 8 - s), (8 + r, b, 8 + s))):
            els.append(pieza(f, t, tex, rot=rot))
        e = 0.12
        for f, t in (((7.2, a + 0.4, 8 - r - e), (8.8, b - 0.4, 8 - r + grueso + e)), ((7.2, a + 0.4, 8 + r - grueso - e), (8.8, b - 0.4, 8 + r + e)),
                     ((8 - r - e, a + 0.4, 7.2), (8 - r + grueso + e, b - 0.4, 8.8)), ((8 + r - grueso - e, a + 0.4, 7.2), (8 + r + e, b - 0.4, 8.8))):
            els.append(pieza(f, t, luz, rot=rot, brillo='todo'))
    return els


def gravedad_base(on):
    t = Tex(); frame(t, seed=1780); brushed(t, 2, 2, 13, 13, GRAPH, 4, 1780)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.6:
                t.px(x, y, R(PURPLE, (8 if int(d) % 2 else 5) if on else (3 if int(d) % 2 else 2)))
    return t


def build_gravedad():
    for s in ('', '_on'):
        save(gravedad_base(bool(s)), 'generador_gravedad_top' + s)
        t = lateral(1781)
        for x in range(3, 13, 3):
            t.rect(x, 12, x + 1, 13, R(PURPLE, 8 if s else 3))
        save(t, 'generador_gravedad_lado' + s)
        els = [box((0, 0, 0), (16, 3, 16), {**{f: fc('#lado', f, uv=[0, 13, 16, 16]) for f in LADOS}, 'down': fc('#bot', 'down', uv=[0, 0, 16, 16]), 'up': fc('#top', uv=[0, 0, 16, 16], glow=bool(s))}),
               box((3, 3, 3), (13, 3.8, 13), {**{f: fc('#osc', uv=[3, 0, 13, 1]) for f in LADOS}, 'up': fc('#top', uv=[3, 3, 13, 13], glow=bool(s))})]
        # cuatro garras blancas que suben por las esquinas y se doblan hacia dentro
        for x in (0, 13):
            for z in (0, 13):
                ix, iz = (1.4 if x == 0 else -1.4), (1.4 if z == 0 else -1.4)
                els += [pieza((x, 3, z), (x + 3, 11.5, z + 3), '#blanco'), pieza((x + ix * 0.5 + 0.2, 11.5, z + iz * 0.5 + 0.2), (x + ix * 0.5 + 2.8, 15, z + iz * 0.5 + 2.8), '#blanco'),
                        pieza((x + ix + 0.6, 14.6, z + iz + 0.6), (x + ix + 2.4, 16, z + iz + 2.4), '#acero'),
                        pieza((x + 0.9, 4.5, z - 0.1 if z == 0 else z + 2.9), (x + 2.1, 10.5, z + 0.1 if z == 0 else z + 3.1), '#morada' if s else '#apag', brillo='todo' if s else ()),
                        pieza((x - 0.1 if x == 0 else x + 2.9, 4.5, z + 0.9), (x + 0.1 if x == 0 else x + 3.1, 10.5, z + 2.1), '#morada' if s else '#apag', brillo='todo' if s else ())]
        modelo('generador_gravedad' + s, dict(MAT, lado='generador_gravedad_lado' + s, top='generador_gravedad_top' + s, bot='generador_bottom', apag='apagada_morada', particle='generador_gravedad_lado'), els)
    modelo('generador_gravedad_aro', MAT, aro(4.7, '#acero', '#morada', 1.1, 0.9))
    modelo('generador_gravedad_nucleo', MAT, [pieza((6.4, 6.4, 6.4), (9.6, 9.6, 9.6), '#morada', brillo='todo'), pieza((6.1, 7.4, 6.1), (9.9, 8.6, 9.9), '#osc'), pieza((7.4, 6.1, 6.1), (8.6, 9.9, 9.9), '#osc')])
    blockstate('generador_gravedad', {'variants': {f'activa={str(on).lower()}': {'model': B('generador_gravedad' + ('_on' if on else ''))} for on in (False, True)}})
    con_piezas('generador_gravedad', [('generador_gravedad_aro', (0, 1.5, 0)), ('generador_gravedad_nucleo', (0, 1.5, 0))])


def helio_cristal():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            t.px(x, y, (180, 250, 245, 80) if d in (4, 5, 7) else (120, 225, 220, 34))
    return t


def build_helio():
    save(helio_cristal(), 'generador_helio_cristal')
    for s in ('', '_on'):
        t = lateral(1790)
        for x in range(4, 12, 2):
            t.vline(x, 11, 13, R(TURQ, 7 if s else 2)); t.vline(x, 2, 4, R(TURQ, 7 if s else 2))
        save(t, 'generador_helio_lado' + s)
        top = Tex(); frame(top, seed=1791); brushed(top, 2, 2, 13, 13, BLANCO, 7, 1791); vents(top, 4, 4, 11, 11, STEEL, 5)
        save(top, 'generador_helio_top')
        # la tapa y el suelo de acero, y entre los dos la vasija, con cuatro columnas de cobre
        els = [box((0, 0, 0), (16, 4, 16), {**{f: fc('#lado', f, uv=[0, 12, 16, 16]) for f in LADOS}, 'down': fc('#bot', 'down', uv=[0, 0, 16, 16]), 'up': fc('#osc', uv=[0, 0, 16, 16])}),
               box((0, 12, 0), (16, 16, 16), {**{f: fc('#lado', f, uv=[0, 0, 16, 4]) for f in LADOS}, 'up': fc('#top', 'up', uv=[0, 0, 16, 16]), 'down': fc('#osc', uv=[0, 0, 16, 16])})]
        for x in (0.6, 13.4):
            for z in (0.6, 13.4):
                els += [pieza((x, 4, z), (x + 2, 12, z + 2), '#cobre'), pieza((x - 0.3, 7, z - 0.3), (x + 2.3, 9, z + 2.3), '#acero')]
        els += prisma_y(3.6, 4, 5, '#acero') + prisma_y(3.6, 11, 12, '#acero') + prisma_y(1.6, 5, 5.7, '#turq' if s else '#apag', brillo='todo' if s else ()) + prisma_y(1.6, 10.3, 11, '#turq' if s else '#apag', brillo='todo' if s else ())
        els += [pieza((2.2, 1.2, -0.2), (4.2, 2.8, 0), '#turq' if s else '#apag', brillo='todo' if s else ())]
        modelo('generador_helio' + s, dict(MAT, lado='generador_helio_lado' + s, top='generador_helio_top', bot='generador_bottom', apag='apagada_turquesa', particle='generador_helio_lado'), els)
    modelo('generador_helio_aro', MAT, aro(5.4, '#tit', '#turq', 1.2, 1))
    blockstate('generador_helio', {'variants': {f'activa={str(on).lower()}': {'model': B('generador_helio' + ('_on' if on else ''))} for on in (False, True)}})
    con_piezas('generador_helio', [('generador_helio_aro', (0, 0, 0))])


# ====================================================================== la bandera
def build_bandera():
    m = [pieza((7.3, 0, 7.3), (8.7, 32, 8.7), '#acero')] + prisma_y(1.9, 0, 1, '#osc') + [pieza((6.9, 31, 6.9), (9.1, 32, 9.1), '#oro')]
    # el palo de arriba que la mantiene tiesa donde no hay viento
    m += [pieza((8.7, 30.9, 7.6), (32, 31.5, 8.4), '#acero')]
    modelo('bandera', MAT, m)
    blockstate('bandera', {'variants': {f'facing={f}': {'model': B('bandera'), **({'y': y} if y else {})} for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270))}})


if __name__ == '__main__':
    mats(); build_suelo(); build_base(); build_oxigeno(); build_gravedad(); build_helio(); build_bandera()

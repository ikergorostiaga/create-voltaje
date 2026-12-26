"""Texturas y modelos de Voltaje: Espacio (sexta parte, 0.6.0): el hielo, la roca y las plantas de Europa, el batiscafo, el arpón, el
tridente del leviatán, el generador hidrotermal, la baliza de sónar y los objetos.
    python3 arte_espacio6.py [ver X.png]
"""
from arte_espacio5 import *

HIE = ramp('#5b7f9e', '#7197b4', '#87aec9', '#9cc1d8', '#afd0e3', '#c0dcea', '#d0e7f1', '#dff0f7', '#ecf7fb', '#f8fdff')
OXI = ramp('#4c1f1a', '#6b2f24', '#8a4431', '#a75c44', '#c07a5f', '#d49b82', '#e6bda9')
BAS = ramp('#0e1218', '#151b23', '#1d2530', '#27313d', '#323e4c', '#3f4d5c', '#4f5f6f', '#617385', '#788b9d', '#97a9b9')
BARRO = ramp('#28231f', '#353029', '#443d34', '#544c40', '#645b4d', '#756b5b', '#877c6a', '#9b907d')
AZUF = ramp('#3b2208', '#5f3a0c', '#8a5a14', '#b5801f', '#d8a733', '#f0ca58', '#fbe796')
ABIS = ramp('#04202e', '#07394c', '#0c5a72', '#13839c', '#22b0c6', '#45d8e6', '#8bf1f7', '#cdfcff', '#ffffff')
ROSA = ramp('#3a0d2e', '#64184c', '#95286d', '#c74391', '#ec6cb2', '#ff9dcf', '#ffcde8')
ROJO = ramp('#3a0808', '#5f0e0d', '#8c1814', '#bb261d', '#de3f2c', '#f4694c', '#ffa083')
VERDEA = ramp('#04201c', '#083a31', '#0f5a49', '#188066', '#27a883', '#46cfa2', '#80edc4', '#c6ffe6')


def suave(esc, seed):
    """Ruido suave que casa consigo mismo de un bloque al de al lado."""
    n = 16 // esc
    def f(x, y):
        gx, gy = x / esc, y / esc; x0, y0 = int(gx), int(gy); fx, fy = gx - x0, gy - y0
        fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
        v = lambda i, j: h2(i % n, j % n, seed)
        return (v(x0, y0) * (1 - fx) + v(x0 + 1, y0) * fx) * (1 - fy) + (v(x0, y0 + 1) * (1 - fx) + v(x0 + 1, y0 + 1) * fx) * fy
    return f


def pinta(n, k):
    return max(0, min(n - 1, int(round(k))))


# ====================================================================== el hielo
def grieta(t, seed, claro, oscuro, n=2, largo=13):
    """Rayas finas que cruzan el bloque torciéndose, con un lado claro y otro oscuro."""
    for i in range(n):
        x, y = h2(i, 1, seed) * 16, h2(i, 2, seed) * 16
        a = h2(i, 3, seed) * math.pi
        for k in range(largo):
            t.px(int(x) % 16, int(y) % 16, claro); t.px((int(x) + 1) % 16, (int(y) + 1) % 16, oscuro)
            a += (h2(i, 10 + k, seed) - 0.5) * 0.7; x += math.cos(a); y += math.sin(a)


def hielo_eu(seed, manchas=False):
    t, a, b = Tex(), suave(8, seed), suave(4, seed + 1)
    for y in range(16):
        for x in range(16):
            n = a(x, y) * 0.65 + b(x, y) * 0.35
            c = R(HIE, pinta(10, 4.2 + (n - 0.5) * 4 + (h2(x, y, seed + 2) > 0.93) - (h2(x, y, seed + 3) > 0.95)))
            if manchas:
                m = suave(4, seed + 9)(x, y) * 0.6 + suave(8, seed + 8)(x, y) * 0.4 + (h2(x, y, seed + 7) - 0.5) * 0.12
                if m > 0.5:
                    c = lerpc(c, R(OXI, pinta(7, 6 - (m - 0.5) * 14)), min(0.85, 0.3 + (m - 0.5) * 4))
            t.px(x, y, c)
    if manchas:
        grieta(t, seed + 5, R(OXI, 2), R(OXI, 4), 2)
    else:
        grieta(t, seed + 5, R(HIE, 9), R(HIE, 2), 2, 11)
    return t


def escarcha(seed):
    t, a = Tex(), suave(8, seed)
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HIE, pinta(10, 7.6 + (a(x, y) - 0.5) * 1.8 + (h2(x, y, seed + 1) - 0.5) * 1.3)))
    # cristalitos que brillan, con su sombra azul
    for i in range(6):
        x, y = int(h2(i, 3, seed) * 16), int(h2(i, 4, seed) * 16)
        t.px(x, y, R(HIE, 9)); t.px((x + 1) % 16, (y + 1) % 16, R(HIE, 5))
    return t


def geiser_top(brillo=False):
    t = escarcha(6120); g = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) + (h2(x, y, 6121) - 0.5) * 1.1
            if d < 6.4:
                c = R(HIE, 4 if d > 5.5 else 2) if d > 4.4 else R(ABIS, 1 if d < 2.4 else 2 if d < 3.6 else 3)
                t.px(x, y, c)
                if d < 4.4:
                    g.px(x, y, R(ABIS, 2 if d < 2.4 else 4 if d < 3.6 else 3))
            elif d < 7.3 and h2(x, y, 6122) > 0.4:
                t.px(x, y, R(HIE, 9))
    return g if brillo else t


def geiser_lado():
    t = hielo_eu(6130)
    for x in range(16):
        h = 3 + int(h2(x // 2, 1, 6131) * 4)
        for y in range(h):
            t.px(x, y, R(HIE, 9 if y < h - 1 else 6))
        if h2(x, 2, 6131) > 0.6:
            t.vline(x, h, h + 2, R(HIE, 8))
    return t


# ====================================================================== la roca del fondo
def roca_eu(seed=6200):
    t, a = Tex(), suave(8, seed)
    for y in range(16):
        for x in range(16):
            n = a(x, y) * 0.5 + h2(x // 3, y // 2, seed + 1) * 0.3 + h2(x, y, seed + 2) * 0.2
            t.px(x, y, R(BAS, pinta(10, 4 + (n - 0.5) * 5)))
    for i in range(3):
        x, y = int(h2(i, 5, seed) * 16), int(h2(i, 6, seed) * 16)
        for k in range(6):
            t.px(x % 16, y % 16, R(BAS, 1)); t.px(x % 16, (y + 1) % 16, R(BAS, 6))
            x += 1 if h2(i, k, seed + 7) < 0.7 else 0; y += (1 if h2(i, k, seed + 8) < 0.45 else 0) * (1 if i % 2 else -1)
    return t


def ladrillos_eu():
    t = Tex()
    for y in range(16):
        fila = y // 4
        for x in range(16):
            xx = (x + (4 if fila % 2 else 0)) % 16; lad = xx // 8 + fila * 2
            k = 5 + int(h2(lad, 1, 6211) * 2) + (h2(x, y, 6212) > 0.86) - (h2(x, y, 6213) > 0.88)
            k = 2 if y % 4 == 3 or xx % 8 == 7 else k + 1 if y % 4 == 0 or xx % 8 == 0 else k
            t.px(x, y, R(BAS, k))
    return t


def sedimento(seed, piedras=False):
    t, a = Tex(), suave(8, seed)
    for y in range(16):
        for x in range(16):
            onda = math.sin((y + a(x, y) * 5) * math.pi / 4)
            t.px(x, y, R(BARRO, pinta(8, 4.2 + onda * 0.9 + (h2(x, y, seed + 1) - 0.5) * 1.3)))
    if piedras:
        for i in range(4):
            x, y = int(h2(i, 1, seed) * 13), int(h2(i, 2, seed) * 13)
            t.rect(x, y, x + 1, y + 1, R(BAS, 5)); t.px(x, y, R(BAS, 7)); t.px(x + 2, y + 1, R(BARRO, 1)); t.hline(x, x + 1, y + 2, R(BARRO, 1))
    return t


def nodulo():
    """Bolas de metal del tamaño de una patata, unas encima de otras."""
    t = Tex(); t.rect(0, 0, 15, 15, R(BARRO, 0))
    bolas = [(3, 3, 3.3), (10, 2.4, 3.1), (14.6, 7, 2.7), (6.8, 8, 3.4), (1.6, 11, 3), (11.6, 12.4, 3.4), (5.6, 14, 2.7), (12.4, 6.6, 1.9), (8.6, 4.8, 1.7)]
    for i, (cx, cy, rad) in enumerate(bolas):
        for y in range(16):
            for x in range(16):
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8; d = math.hypot(dx, dy)
                if d <= rad:
                    luz = 1 - (dx + dy) / (rad * 1.6) - d / rad * 0.5
                    k = 2.6 + luz * 1.9 + (h2(x, y, 6230 + i) - 0.5) * 1.2
                    t.px(x, y, lerpc(R(GRAPH, pinta(8, k)), R(COPPER if i % 3 == 0 else STEEL if i % 3 == 1 else OXI, pinta(6, k)), 0.45))
        t.px(int(cx - rad * 0.4) % 16, int(cy - rad * 0.45) % 16, R(STEEL, 10))
    return t


def roca_fuma(seed=6240):
    t, a = Tex(), suave(4, seed)
    for y in range(16):
        for x in range(16):
            n = a(x, y) * 0.6 + h2(x // 2, y // 3, seed + 1) * 0.4
            c = R(BAS, pinta(10, 2.4 + n * 3))
            if n > 0.56:
                c = lerpc(c, R(OXI, pinta(7, 1 + (n - 0.56) * 12)), 0.8)
            if n < 0.24:
                c = R(AZUF, 3 if h2(x, y, seed + 2) > 0.4 else 2)
            t.px(x, y, c)
    return t


def fumarola_lado(fr=0, brillo=False):
    t = roca_fuma(6250); g = Tex()
    for i in range(3):
        x = 2 + i * 5 + int(h2(i, 1, 6251) * 2); y = 0
        while y < 9 + int(h2(i, 2, 6251) * 5):
            f = 0.5 + 0.5 * math.sin(fr * math.pi / 4 + y * 0.6 + i)
            c = R(MAGMA, pinta(7, 2 + 3 * f - y * 0.12))
            t.px(x % 16, y, c); g.px(x % 16, y, c)
            x += 1 if h2(i, y, 6252) > 0.72 else -1 if h2(i, y, 6252) < 0.28 else 0; y += 1
    return g if brillo else t


def fumarola_top(fr=0, brillo=False):
    t = roca_fuma(6260); g = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) + (h2(x, y, 6261) - 0.5) * 1.4
            if d < 6.6:
                t.px(x, y, R(AZUF, pinta(7, 1 + (d - 4) * 1.4)) if d > 4.8 else R(BAS, 1))
            if d < 4.8:
                f = 0.5 + 0.5 * math.sin(fr * math.pi / 4 + d * 1.1 + h2(x // 2, y // 2, 6262) * 5)
                c = R(MAGMA, pinta(7, (1.2 if d < 2 else 2.6) + 2.4 * f))
                t.px(x, y, c); g.px(x, y, c)
    return g if brillo else t


def mena_abisal(brillo=False):
    t = roca_eu(6200); g = Tex()
    for i, (cx, cy) in enumerate(((3, 4), (11, 3), (7, 9), (13, 11), (3, 13))):
        for k, (dx, dy, c) in enumerate(((0, -2, 7), (0, -1, 6), (1, -1, 4), (0, 0, 5), (1, 0, 3), (-1, 0, 6), (-1, 1, 4), (0, 1, 3), (1, -2 if i % 2 else 1, 2))):
            x, y = (cx + dx) % 16, (cy + dy) % 16
            t.px((x + 1) % 16, (y + 1) % 16, R(BAS, 0)) if k > 6 else None
            t.px(x, y, R(ABIS, c)); g.px(x, y, R(ABIS, c))
    return g if brillo else t


def lampara(brillo=False):
    t = Tex(); g = Tex(); frame(t, seed=6280)
    for y in range(2, 14):
        for x in range(2, 14):
            f = suave(4, 6281)(x, y); d = max(abs(x - 7.5), abs(y - 7.5))
            c = R(ABIS, pinta(9, 7.4 - d * 0.55 + (f - 0.5) * 3.4)); t.px(x, y, c); g.px(x, y, c)
    for k in range(2, 14):
        for q in ((k, k), (15 - k, k)):
            c = lerpc(R(ABIS, 8), t.get(*q), 0.45); t.px(*q, c); g.px(*q, c)
    return g if brillo else t


def variado(nombre, variantes, giros=(0, 90, 180, 270)):
    """Varios dibujos del mismo bloque, repartidos al azar y girados."""
    vs = []
    for i, (t, peso) in enumerate(variantes):
        n = nombre + ('' if i == 0 else f'_{i}'); save(t, n)
        model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(n)}})
        vs += [{'model': B(n), 'weight': peso, **({'y': y} if y else {})} for y in giros]
    blockstate(nombre, {'variants': {'': vs}}); objeto(nombre, nombre)


def con_brillo2(nombre, lado, lado_g, top, top_g, abajo, anim=None):
    save(lado, nombre + '_lado', anim=anim); save(top, nombre + '_top', anim=anim); save(abajo, nombre + '_abajo')
    E = [box((0, 0, 0), (16, 16, 16), {**{f: fc('#l', f, uv=[0, 0, 16, 16]) for f in LADOS}, 'up': fc('#t', 'up', uv=[0, 0, 16, 16]), 'down': fc('#b', 'down', uv=[0, 0, 16, 16])})]
    T = {'l': nombre + '_lado', 't': nombre + '_top', 'b': nombre + '_abajo', 'particle': nombre + '_lado'}
    g = {}
    if lado_g:
        save(lado_g, nombre + '_lado_brillo', anim=anim); T['lg'] = nombre + '_lado_brillo'; g.update({f: fc('#lg', f, uv=[0, 0, 16, 16], glow=True) for f in LADOS})
    if top_g:
        save(top_g, nombre + '_top_brillo', anim=anim); T['tg'] = nombre + '_top_brillo'; g['up'] = fc('#tg', 'up', uv=[0, 0, 16, 16], glow=True)
    modelo(nombre, T, E + [box((0, 0, 0), (16, 16, 16), g)])
    blockstate(nombre, {'variants': {'': {'model': B(nombre)}}}); objeto(nombre, nombre)


def escalon(nombre, tex):
    """Las escaleras y la losa, con los modelos del juego."""
    T = {'bottom': V(tex), 'top': V(tex), 'side': V(tex)}
    for s, p in (('', 'stairs'), ('_dentro', 'inner_stairs'), ('_fuera', 'outer_stairs')):
        model('escaleras_' + nombre + s, {'parent': f'minecraft:block/{p}', 'textures': T})
    model('losa_' + nombre, {'parent': 'minecraft:block/slab', 'textures': T}); model('losa_' + nombre + '_arriba', {'parent': 'minecraft:block/slab_top', 'textures': T})
    objeto('escaleras_' + nombre, 'escaleras_' + nombre); objeto('losa_' + nombre, 'losa_' + nombre)
    for q in ('escaleras_', 'losa_'):
        d = open(f'{px.OUT}/blockstates/{q}ladrillos_lunares.json').read()
        open(f'{px.OUT}/blockstates/{q}{nombre}.json', 'w').write(d.replace('ladrillos_lunares', nombre))


def build_mundo():
    variado('hielo_europeo', [(hielo_eu(6100), 6), (hielo_eu(6104), 3)])
    variado('hielo_rojizo', [(hielo_eu(6110, True), 3), (hielo_eu(6114, True), 2)])
    variado('escarcha_europea', [(escarcha(6140), 5), (escarcha(6144), 4)])
    con_brillo2('geiser', geiser_lado(), None, geiser_top(), geiser_top(True), hielo_eu(6100))
    variado('roca_europea', [(roca_eu(6200), 3), (roca_eu(6204), 2)], (0, 180))
    save(ladrillos_eu(), 'ladrillos_europeos'); cubo_entero('ladrillos_europeos'); escalon('ladrillos_europeos', 'ladrillos_europeos')
    variado('sedimento_abisal', [(sedimento(6220), 6), (sedimento(6224, True), 1)])
    save(nodulo(), 'nodulo_metalico'); cubo_entero('nodulo_metalico', giros=True)
    variado('roca_fumarola', [(roca_fuma(6240), 3), (roca_fuma(6244), 2)], (0, 180))
    tira = lambda f, b: strip([f(i, b) for i in range(8)])
    con_brillo2('fumarola', tira(fumarola_lado, False), tira(fumarola_lado, True), tira(fumarola_top, False), tira(fumarola_top, True), roca_fuma(6240), {'frametime': 4, 'interpolate': True})
    con_brillo('mena_cristal_abisal', mena_abisal(), mena_abisal(True))
    con_brillo('lampara_abisal', lampara(), lampara(True))


# ====================================================================== lo que crece en el fondo
def tubo_blanco():
    """La funda de los gusanos: como un canuto de papel, con anillos."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 7.4 - abs(x % 4 - 1.2) * 1.5 + (h2(x // 4, y, 6300) - 0.5) * 1.4
            t.px(x, y, lerpc(R(BARRO, 7), R(HIE, 8), pinta(9, k) / 8) if y % 5 else R(BARRO, 5))
    return t


def pluma():
    """El penacho rojo que sacan por arriba."""
    t = Tex()
    for y in range(11):
        w = [1, 2, 3, 3, 4, 4, 4, 3, 3, 2, 1][y]
        for x in range(8 - w, 8 + w):
            d = abs(x - 7.5) / (w + 0.01)
            if (x + y) % 3 == 0 and d > 0.55:
                continue
            t.px(x, y, R(ROJO, pinta(7, 5.4 - d * 3 + (h2(x, y, 6301) - 0.5) * 1.6)))
    return t


def tallo_alga(punta, brillo=False):
    """Un alga alta con hojas a los lados y bolsas de luz que la mantienen de pie."""
    t, g = Tex(), Tex()
    x = lambda y: 7.5 + 1.3 * math.sin((y + 2) * math.pi / 8)
    arriba = 5 if punta else 0
    for y in range(arriba, 16):
        for d in (0, 1):
            t.px(int(x(y)) + d, y, R(VERDEA, 3 - d))
    for i, (y0, lado) in enumerate(((13, 1), (10, -1), (6, 1), (2, -1)) if not punta else ((14, 1), (11, -1), (8, 1))):
        for k in range(6):
            cx, cy = int(x(y0)) + (1 + k if lado > 0 else -k), y0 - k // 2 - (k > 3)
            for h in range(2 if k in (0, 5) else 3):
                t.px(cx, (cy + h) if not punta else min(15, cy + h), R(VERDEA, pinta(8, 4 - h + (k == 2))))
        bx, by = int(x(y0)) + (2 if lado > 0 else -2), (y0 + 1) % 16
        for dx, dy, c in ((0, 0, 7), (1, 0, 6), (0, 1, 6), (1, 1, 5)):
            t.px(bx + dx, min(15, by + dy), R(ABIS, c)); g.px(bx + dx, min(15, by + dy), R(ABIS, c))
    if punta:
        for y in range(0, 7):
            w = [1, 2, 3, 3, 3, 2, 1][y]
            for q in range(8 - w, 8 + w):
                d = math.hypot((q - 7.5) / 3, (y - 3) / 3.4); c = R(ABIS, pinta(9, 8 - d * 3.6)); t.px(q, y, c); g.px(q, y, c)
    return g if brillo else t


def coral(r, seed, brillo=False):
    """Un abanico de ramas que se dividen, con la punta de cada una encendida."""
    t, g = Tex(), Tex(); puntas = []
    def rama(x, y, a, l, n):
        for k in range(l):
            t.px(int(x), int(y), R(r, 2 + (k % 3 == 0) + (n < 2))); t.px(int(x) + 1, int(y), R(r, 1 + (n < 2)))
            x += math.sin(a); y -= math.cos(a)
        if n == 0 or y < 2:
            puntas.append((int(x), int(y))); return
        for q in (-1, 1):
            rama(x, y, a + q * (0.45 + h2(n, q + 2, seed) * 0.3), max(2, l - 1 + int(h2(n, q + 5, seed) * 2) - (n == 1)), n - 1)
    rama(7, 15, 0, 4, 3); rama(5, 15, -0.7, 4, 1); rama(9, 15, 0.7, 4, 1)
    for x, y in puntas:
        for dx, dy, c in ((0, 0, 6), (1, 0, 5), (0, -1, 5), (-1, 0, 4), (0, 1, 4)):
            t.px(x + dx, y + dy, R(r, c)); g.px(x + dx, y + dy, R(r, c))
    return g if brillo else t


def cruz(tex, brillo=None):
    """Dos planos cruzados en diagonal, como las flores."""
    els = []
    for g in (45, -45):
        for t, gl, e in ((tex, False, 0), (brillo, True, 0.02)):
            if t is None:
                continue
            c = fc(t, uv=[0, 0, 16, 16], glow=gl)
            els.append(box((0, 0, 8 + e), (16, 16, 8 + e), {'north': c, 'south': c}, rot=giro('y', g, (8, 8, 8))))
    return els


def build_plantas():
    save(tubo_blanco(), 'gusano_tubo_funda'); save(pluma(), 'gusano_tubo_pluma')
    tubos = ((3, 4, 11), (9.6, 3, 14), (5.6, 9.6, 15), (11, 10.4, 10))
    for punta in (False, True):
        E = []
        for i, (x, z, h) in enumerate(tubos):
            alto = h if punta else 16
            E.append(pieza((x, 0, z), (x + 2.4, alto, z + 2.4), '#f', off=(i * 4, 0)))
            if punta:
                cx, cz = x + 1.2, z + 1.2
                E.append(pieza((x + 0.4, alto - 0.6, z + 0.4), (x + 2, alto + 0.4, z + 2), '#r'))
                for g in (45, -45):
                    c = fc('#p', uv=[4, 0, 12, 11])
                    E.append(box((round(cx - 2, 2), alto, cz), (round(cx + 2, 2), alto + 5.5, cz), {'north': c, 'south': c}, rot=giro('y', g, (cx, 8, cz))))
        n = 'gusano_tubo' + ('_punta' if punta else '')
        modelo(n, {'f': 'gusano_tubo_funda', 'p': 'gusano_tubo_pluma', 'r': 'gusano_tubo_pluma', 'particle': 'gusano_tubo_funda'}, E)
    for punta in (False, True):
        n = 'alga_luminosa' + ('_punta' if punta else '')
        save(tallo_alga(punta), n); save(tallo_alga(punta, True), n + '_brillo')
        modelo(n, {'t': n, 'g': n + '_brillo', 'particle': n}, cruz('#t', brillo='#g'))
    vs = []
    for i, (r, s) in enumerate(((ROSA, 6310), (ABIS, 6313), (AZUF, 6316), (VIOL, 6322))):
        n = 'coral_luminoso' + ('' if i == 0 else f'_{i}')
        save(coral(r, s), n); save(coral(r, s, True), n + '_brillo')
        modelo(n, {'t': n, 'g': n + '_brillo', 'particle': n}, cruz('#t', brillo='#g'))
        vs += [{'model': B(n), **({'y': y} if y else {})} for y in (0, 90)]
    giros = lambda n: [{'model': B(n), **({'y': y} if y else {})} for y in (0, 90, 180, 270)]
    for n in ('gusano_tubo', 'alga_luminosa'):
        blockstate(n, {'variants': {'punta=true': giros(n + '_punta'), 'punta=false': giros(n)}})
    blockstate('coral_luminoso', {'variants': {'': vs}})
    objeto('gusano_tubo', 'gusano_tubo_punta', gui={'rotation': [30, 225, 0], 'scale': [0.7, 0.7, 0.7]})
    for n, t in (('alga_luminosa', 'alga_luminosa_punta'), ('coral_luminoso', 'coral_luminoso')):
        item_model(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': B(t)}})


# ====================================================================== las máquinas
def hidro_lado(on):
    t = lateral(6400); g = MAGMA if on else GRAPH
    t.rect(4, 4, 11, 11, R(GRAPH, 2)); t.border(3, 3, 12, 12, R(BLANCO, 4), R(BLANCO, 9))
    for y in range(5, 11, 2):
        t.hline(5, 10, y, R(g, 4 if on else 4)); t.hline(5, 10, y + 1, R(GRAPH, 1))
    t.hline(2, 13, 14, R(NARANJA, 4))
    return t


def build_hidrotermal():
    for on in (False, True):
        s = '_on' if on else ''
        save(hidro_lado(on), 'generador_hidrotermal_lado' + s)
        M = dict(MAT, lado='generador_hidrotermal_lado' + s, top='generador_helio_top', bot='generador_bottom', bronce='cobre', luz='luz_ambar' if on else 'apagada_ambar', nar='naranja', roca='roca_fumarola', particle='blanco')
        # la campana de abajo, que recoge el agua caliente, cuatro columnas y la tapa con la salida
        E = [box((0, 0, 0), (16, 3, 16), {**{f: fc('#osc', uv=[0, 0, 16, 3]) for f in LADOS}, 'up': fc('#osc', uv=[0, 0, 16, 16]), 'down': fc('#bot', 'down', uv=[0, 0, 16, 16])}),
             box((0, 12, 0), (16, 16, 16), {**{f: fc('#lado', f, uv=[0, 0, 16, 4]) for f in LADOS}, 'up': fc('#top', 'up', uv=[0, 0, 16, 16]), 'down': fc('#osc', uv=[0, 0, 16, 16])})]
        for x in (0.4, 13.2):
            for z in (0.4, 13.2):
                E += [pieza((x, 3, z), (x + 2.4, 12, z + 2.4), '#bronce'), pieza((x - 0.3, 6.4, z - 0.3), (x + 2.7, 8.4, z + 2.7), '#acero'), pieza((x + 0.6, 6.9, z + 0.6), (x + 1.8, 7.9, z + 1.8), '#acero')]
        for a, b in (((2.8, 5, 0.2), (13.2, 6, 0.8)), ((2.8, 9.4, 0.2), (13.2, 10.4, 0.8)), ((2.8, 5, 15.2), (13.2, 6, 15.8)), ((2.8, 9.4, 15.2), (13.2, 10.4, 15.8)),
                     ((0.2, 5, 2.8), (0.8, 6, 13.2)), ((0.2, 9.4, 2.8), (0.8, 10.4, 13.2)), ((15.2, 5, 2.8), (15.8, 6, 13.2)), ((15.2, 9.4, 2.8), (15.8, 10.4, 13.2))):
            E.append(pieza(a, b, '#nar'))
        E += prisma_y(5.4, 3, 3.8, '#acero') + prisma_y(4, 3, 4.2, '#luz', brillo='todo' if on else ()) + prisma_y(5.4, 11.2, 12, '#acero')
        for a, b in (((6, 13, -0.3), (10, 15, 0)), ((6, 13, 16), (10, 15, 16.3)), ((-0.3, 13, 6), (0, 15, 10)), ((16, 13, 6), (16.3, 15, 10))):
            E.append(pieza(a, b, '#luz', brillo='todo' if on else ()))
        modelo('generador_hidrotermal' + s, M, E)
    # la turbina: el eje y dos coronas de palas inclinadas
    T = prisma_y(0.9, 3.8, 11.6, '#acero') + prisma_y(1.8, 6.9, 8.1, '#cobre')
    for y, g in ((5.4, 22.5), (9.2, -22.5)):
        for a in (0, 90, 180, 270):
            c, s = round(math.cos(math.radians(a))), round(math.sin(math.radians(a)))
            f = [8 + min(c * 1, c * 4.8, -abs(s) * 1.1), y, 8 + min(s * 1, s * 4.8, -abs(c) * 1.1)]; t = [8 + max(c * 1, c * 4.8, abs(s) * 1.1), y + 0.5, 8 + max(s * 1, s * 4.8, abs(c) * 1.1)]
            T.append(pieza(f, t, '#dor', rot=giro('x' if c else 'z', g * (c + s) * (1 if c else -1), (8, y + 0.25, 8))))
        for a in (45, -45):
            T.append(pieza((3.4, y + 1.2, 7.1), (12.6, y + 1.6, 8.9), '#dor', rot=giro('y', a, (8, 8, 8))))
    modelo('generador_hidrotermal_turbina', dict(MAT, dor='dorado'), T)
    blockstate('generador_hidrotermal', {'variants': {f'activa={str(on).lower()}': {'model': B('generador_hidrotermal' + ('_on' if on else ''))} for on in (False, True)}})
    con_piezas('generador_hidrotermal', [('generador_hidrotermal_turbina', (0, 0, 0))])


def build_baliza():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NARANJA, 5) if (x + y) % 8 < 4 else R(GRAPH, 2))
    save(t, 'aviso_naranja'); save(metal(NARANJA, 5, 6420), 'naranja_chapa')
    for on in (False, True):
        s = '_on' if on else ''
        M = dict(MAT, nar='naranja_chapa', av='aviso_naranja', luz='luz_cian' if on else 'apagada_cian', particle='naranja_chapa')
        L = 'todo' if on else ()
        E = [pieza((1, 0, 1), (15, 2, 15), '#osc'), pieza((2, 2, 2), (14, 3.4, 14), '#av'), pieza((1.6, 0.4, 0.6), (3.6, 2.6, 2.6), '#acero'), pieza((12.4, 0.4, 0.6), (14.4, 2.6, 2.6), '#acero'),
             pieza((1.6, 0.4, 13.4), (3.6, 2.6, 15.4), '#acero'), pieza((12.4, 0.4, 13.4), (14.4, 2.6, 15.4), '#acero')]
        E += prisma_y(4.2, 3.4, 5, '#acero') + prisma_y(3.2, 5, 9.4, '#nar') + prisma_y(3.6, 6.6, 7.6, '#blanco') + prisma_y(4, 9.4, 10.2, '#acero') + prisma_y(3.4, 10.2, 11, '#luz', brillo=L)
        E += prisma_y(4, 11, 11.8, '#acero') + prisma_y(3.4, 11.8, 12.6, '#luz', brillo=L) + prisma_y(4, 12.6, 13.4, '#acero') + prisma_y(2.4, 13.4, 14.4, '#nar') + prisma_y(1, 14.4, 16, '#luz', brillo='todo')
        # las asas
        E += [pieza((3, 5, 7.4), (4, 12, 8.6), '#osc'), pieza((12, 5, 7.4), (13, 12, 8.6), '#osc')]
        modelo('baliza_sonar' + s, M, E)
    blockstate('baliza_sonar', {'variants': {f'pitidos={n}': {'model': B('baliza_sonar' + ('_on' if n % 2 else ''))} for n in range(6)}})
    objeto('baliza_sonar', 'baliza_sonar')


# ====================================================================== el batiscafo (0, 0, 0 es el centro, en el suelo; mira hacia +z)
BOLA_Y, BOLA_R = 20, 18.24


def bv(f, t, tex, rot=None, **k):
    q = lambda p: (p[0] + 8, p[1] - 8, p[2] + 8)
    return pieza(q(f), q(t), tex, rot=giro(rot[0], rot[1], q(rot[2])) if rot else None, **k)


def aro_z(cx, cy, z0, z1, r, grueso, tex, lados=16, **k):
    """Un aro de pie, con el eje a lo largo de z."""
    s = r * math.tan(math.pi / lados) + 0.04; E = []
    for g in ((0, 22.5, 45, -22.5) if lados == 16 else (0, 45)):
        rot = ('z', g, (cx, cy, 0)) if g else None
        for f, t in (((cx - s, cy + r - grueso, z0), (cx + s, cy + r, z1)), ((cx - s, cy - r, z0), (cx + s, cy - r + grueso, z1)), ((cx - r, cy - s, z0), (cx - r + grueso, cy + s, z1)), ((cx + r - grueso, cy - s, z0), (cx + r, cy + s, z1))):
            E.append(bv(f, t, tex, rot=rot, **k))
    return E


def bati_chapa(tipo):
    t = metal(BLANCO, 8, 6500)
    t.hline(0, 15, 0, R(BLANCO, 10)); t.hline(0, 15, 15, R(BLANCO, 4)); t.vline(0, 0, 15, R(BLANCO, 9)); t.vline(15, 0, 15, R(BLANCO, 5))
    if tipo == 'flota':
        t.rect(0, 5, 15, 7, R(AZULM, 4)); t.hline(0, 15, 5, R(AZULM, 6)); t.hline(0, 15, 7, R(AZULM, 2))
        for x in (3, 12):
            t.px(x, 2, R(STEEL, 6)); t.px(x, 11, R(STEEL, 6))
    elif tipo == 'atras':
        t.border(1, 1, 14, 14, R(BLANCO, 4), R(BLANCO, 10))
        for y in range(3, 9, 2):
            t.hline(3, 12, y, R(GRAPH, 2)); t.hline(3, 12, y + 1, R(BLANCO, 9))
        t.rect(3, 10, 12, 12, R(AZULM, 4))
    return t


AZULM = ramp('#071a33', '#0c2c54', '#124079', '#1a589f', '#2673c4', '#4391e0', '#75b3f2', '#b2d7fb')


def pantallas():
    """El cuadro de mandos: el sónar, la hondura y tres filas de botones."""
    t = Tex(); t.rect(0, 0, 15, 15, R(GRAPH, 2))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 4, y - 4)
            if d < 3.6:
                t.px(x, y, R(TURQ, 7 if abs(d - 2.2) < 0.4 or (x - y) == 0 and x > 4 else 2))
    t.border(8, 1, 14, 6, R(STEEL, 6), R(STEEL, 9)); t.rect(9, 2, 13, 5, R(CYAN, 2))
    for i, h in enumerate((1, 3, 2, 4, 2)):
        t.vline(9 + i, 6 - h, 5, R(CYAN, 8))
    for i in range(7):
        t.px(1 + i * 2, 9, R((RED, AMBER, CYAN, TURQ)[i % 4], 8)); t.px(1 + i * 2, 11, R(STEEL, 9)); t.px(1 + i * 2, 13, R((AMBER, TURQ)[i % 2], 7))
    return t


def bola_aros():
    """Lo que no es cristal en la bola: la parte de atrás y los aros. El centro de la imagen es el morro."""
    W, H = 128, 64; t = Tex(W, H)
    for y in range(H):
        for x in range(W):
            u, v = (x + 0.5) / W, (y + 0.5) / H; a = abs(u - 0.5) * 360
            if a > 112 and 0.09 < v:
                k = 7 + (h2(x // 8, y // 8, 6510) > 0.5) + (h2(x, y, 6511) > 0.9) - (x % 8 == 0) * 2 - (y % 8 == 0) * 2
                t.px(x, y, R(STEEL, k - 2) if a < 117 else R(BLANCO, k))
                if x % 8 == 4 and y % 8 == 1 and a > 118:
                    t.px(x, y, R(STEEL, 5))
            elif v < 0.10:
                t.px(x, y, R(NARANJA, 5) if 0.075 < v else R(STEEL, 8 if v < 0.05 else 6))
            elif v > 0.86:
                t.px(x, y, R(GRAPH, 4) if v > 0.89 else R(STEEL, 9 if y % 2 else 7))
            elif abs(a - 62) < 2.2:
                t.px(x, y, R(STEEL, 9 if (a < 62) else 6))
    return t


def bola_cristal():
    W, H = 128, 64; t = Tex(W, H)
    for y in range(H):
        for x in range(W):
            u, v = (x + 0.5) / W, (y + 0.5) / H; a = (u - 0.5) * 360
            if abs(a) > 112 or v < 0.1 or v > 0.86:
                continue
            c = (120, 200, 235, 34)
            # los reflejos: dos franjas que siguen la curva, arriba a la izquierda, y otra floja abajo
            for a0, ancho, al in ((-38, 5, 120), (-28, 2, 90), (44, 2, 60)):
                k = a0 + (v - 0.3) * 60
                if abs(a - k) < ancho and 0.16 < v < 0.5:
                    c = (225, 248, 255, int(al * (1 - abs(v - 0.33) / 0.19)) + 34)
            t.a[y, x] = c
    return t


def build_batiscafo():
    save(bati_chapa('flota'), 'batiscafo_flota'); save(bati_chapa('atras'), 'batiscafo_atras'); save(bati_chapa('chapa'), 'batiscafo_chapa'); save(pantallas(), 'batiscafo_mandos')
    for n, t in (('aros', bola_aros()), ('cristal', bola_cristal())):
        t.img().save(f'{px.OUT}/textures/entity/batiscafo_{n}.png')
    M = dict(MAT, flota='batiscafo_flota', atras='batiscafo_atras', chapa='batiscafo_chapa', mandos='batiscafo_mandos', nar='naranja', faro='luz_faro', cuero='cohete_asiento', particle='batiscafo_chapa')
    E = []; a = E.append
    for s in (-1, 1):
        # x va de dentro a fuera del flotador
        def f(x0, y0, z0, x1, y1, z1, tex, **k):
            a(bv((min(s * x0, s * x1), y0, z0), (max(s * x0, s * x1), y1, z1), tex, **k))
        f(17, 4.6, -18, 24, 13, 1.4, '#flota', up='#chapa', down='#osc', off=(0, 3)); f(17, 4.6, 10.6, 24, 13, 16, '#flota', up='#chapa', down='#osc', off=(0, 3))
        # el hueco de la hélice de subir y bajar
        f(17, 5.4, 1.4, 17.8, 12.2, 10.6, '#chapa'); f(23.2, 5.4, 1.4, 24, 12.2, 10.6, '#chapa')
        f(17, 11.6, 1.2, 24, 13.2, 2.2, '#acero'); f(17, 11.6, 9.8, 24, 13.2, 10.8, '#acero'); f(17, 4.4, 1.2, 24, 5.6, 2.2, '#acero'); f(17, 4.4, 9.8, 24, 5.6, 10.8, '#acero')
        f(19.6, 7.2, 2, 21.4, 7.9, 10, '#osc')
        # el morro redondeado con su foco
        f(17.6, 5.3, 16, 23.4, 12.3, 19.6, '#chapa'); f(18.4, 6.1, 19.6, 22.6, 11.5, 22, '#nar'); f(18.9, 6.9, 22, 22.1, 10.5, 23, '#acero'); f(19.3, 7.3, 23, 21.7, 10.1, 23.4, '#faro', brillo='todo')
        # la cola y la tobera del motor
        f(17.6, 5.3, -20, 23.4, 12.3, -18, '#nar'); f(20, 8.5, -22.6, 21, 9.5, -20, '#osc')
        for g in (0, 45):
            r, w = 3.45, 1.45
            rot = ('z', g, (s * 20.5, 9, 0)) if g else None
            for q0, q1 in (((-w, r - 0.7), (w, r)), ((-w, -r), (w, -r + 0.7)), ((-r, -w), (-r + 0.7, w)), ((r - 0.7, -w), (r, w))):
                a(bv((s * 20.5 + q0[0], 9 + q0[1], -23.8), (s * 20.5 + q1[0], 9 + q1[1], -20.4), '#acero', rot=rot))
        # los brazos que lo unen al aro grande, y el patín con sus patas
        f(13, 6.4, -6.4, 17.2, 9.4, -2, '#acero'); f(11, 4, 8, 17.2, 6, 11, '#acero')
        f(13.4, 0, -15, 15.6, 1.4, 17, '#osc'); f(13.4, 0.6, 17, 15.6, 2.4, 18.6, '#osc'); f(14, 1.4, -11, 15, 5, -9.6, '#acero'); f(14, 1.4, 11, 15, 5, 12.4, '#acero'); f(14.6, 4, -11, 17.4, 5.4, -9.6, '#acero'); f(14.6, 4, 11, 17.4, 5.4, 12.4, '#acero')
        # el lanzador de arpones, encima
        f(17.6, 13, 6.6, 21.2, 14, 16, '#osc'); f(17.8, 14, 5, 21, 16.8, 14, '#graf'); f(18.4, 14.5, 14, 20.4, 16.3, 17, '#acero'); f(19.2, 15.1, 17, 19.6, 15.7, 21, '#tit'); f(18.9, 14.9, 20, 19.9, 15.9, 21.4, '#cian', brillo='todo')
        f(18, 16.8, 7, 20.8, 17.3, 12, '#nar')
        # los asientos
        f(1.2, 9.2, -2.6, 10, 10.6, 7.6, '#cuero', down='#osc'); f(1.2, 10.6, -4.8, 10, 25, -2.6, '#cuero', north='#osc'); f(3.4, 25, -4.6, 7.8, 29, -2.8, '#cuero', north='#osc'); f(3.6, 6, 0, 7.6, 9.2, 5, '#osc')
        # las bombonas de aire, tumbadas detrás
        for g in (0, 45):
            for k in ((2.6, 1.1), (1.1, 2.6)):
                a(bv((s * 8 - k[0], 33.6 - k[1], -21), (s * 8 + k[0], 33.6 + k[1], -8), '#blanco', rot=('z', g, (s * 8, 33.6, 0)) if g else None))
        f(6.6, 32.4, -22, 9.4, 34.8, -21, '#acero'); f(5.2, 31, -18, 10.8, 36.4, -16.6, '#nar'); f(5.2, 31, -12, 10.8, 36.4, -10.6, '#nar')
        # los focos de arriba
        f(5, 36.4, 10.6, 8, 39, 13.2, '#osc', south=fc('#faro', uv=[0, 0, 3, 3], glow=True)); f(4.8, 38.6, 10.4, 8.2, 39.4, 14, '#nar'); f(12, 30, -4.6, 13.4, 38, -3.4, '#acero'); f(8.4, 37, -4.4, 9.6, 38, 11.6, '#acero'); f(8.4, 36.8, -4.6, 13.4, 38.1, -3.2, '#acero')
    # el aro grande que abraza la bola por detrás y el casco de atrás
    E += aro_z(0, BOLA_Y, -6.4, -3.2, 19.6, 1.6, '#nar') + aro_z(0, BOLA_Y, -7.6, -6.4, 19.2, 1.4, '#acero')
    a(bv((-11, 9, -22), (11, 31, -13), '#chapa', north=fc('#atras', uv=[0, 0, 16, 16]))); a(bv((-12.4, 11, -20.6), (12.4, 29, -12), '#flota')); a(bv((-9, 7, -20), (9, 9, -12), '#osc')); a(bv((-9, 31, -20.6), (9, 32, -13), '#osc'))
    a(bv((-4, 12, -22.8), (4, 14, -22), '#ambar', brillo='todo'))
    # la barra de los focos, el suelo de dentro, la escotilla de arriba y la panza con el sónar
    a(bv((-10.4, 37.2, 11), (10.4, 38.4, 12.2), '#acero'))
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for x, z in ((11.4, 4.72), (4.72, 11.4)):
            a(bv((-x, 5.2, -z), (x, 6 + g * 0.001, z), '#osc', rot=rot))
        for x, z, y0, y1, tx in ((6.6, 2.74, 37, 38.8, '#acero'), (2.74, 6.6, 37, 38.8, '#acero'), (5.4, 2.24, 38.8, 39.6, '#nar'), (2.24, 5.4, 38.8, 39.6, '#nar')):
            a(bv((-x, y0, -z), (x, y1 + g * 0.001, z), tx, rot=rot))
    a(bv((-9.4, 6, 10), (9.4, 13, 13), '#osc', north=fc('#mandos', uv=[0, 7, 16, 14], glow=True), up='#graf')); a(bv((-8.4, 12.4, 9.2), (8.4, 17, 10.2), '#graf', north=fc('#mandos', uv=[0, 0, 16, 7], glow=True), rot=('x', -22.5, (0, 12.4, 10))))
    a(bv((-0.6, 6, 6), (0.6, 11, 7.2), '#acero')); a(bv((-1.2, 11, 5.6), (1.2, 13, 7.6), '#nar'))
    a(bv((-7, 0.6, -9), (7, 2.6, 9), '#osc')); a(bv((-3, 0, 9), (3, 3, 13), '#graf')); a(bv((-2, 0.4, 13), (2, 2.6, 13.8), '#cian', brillo='todo'))
    # el brazo mecánico, plegado debajo del morro
    a(bv((6, 1.4, 9), (8, 3.4, 15), '#nar')); a(bv((6.2, 1.6, 15), (7.8, 3.2, 21), '#acero', rot=('x', -22.5, (7, 2.4, 15)))); a(bv((5.6, 4.6, 19.8), (6.4, 5.4, 23), '#osc')); a(bv((7.6, 4.6, 19.8), (8.4, 5.4, 23), '#osc'))
    modelo('batiscafo', M, E)
    # la hélice, de cara a z: el buje y cuatro palas torcidas
    P = pieza; H = [P((7.1, 7.1, 7.2), (8.9, 8.9, 8.8), '#acero'), P((7.5, 7.5, 6.4), (8.5, 8.5, 9.4), '#nar')]
    H += [P((8.6, 7.3, 7.7), (10.9, 8.7, 8.2), '#dor', rot=giro('x', 22.5, (8, 8, 8))), P((5.1, 7.3, 7.7), (7.4, 8.7, 8.2), '#dor', rot=giro('x', -22.5, (8, 8, 8))),
          P((7.3, 8.6, 7.7), (8.7, 10.9, 8.2), '#dor', rot=giro('y', -22.5, (8, 8, 8))), P((7.3, 5.1, 7.7), (8.7, 7.4, 8.2), '#dor', rot=giro('y', 22.5, (8, 8, 8)))]
    modelo('batiscafo_helice', dict(MAT, nar='naranja', dor='dorado'), H)


def batiscafo_montado():
    from iconos_vehiculos import colocar
    from render import rot_matrix
    D = 'voltaje_espacio:block/'
    m = [colocar(D + 'batiscafo', (8, -8, 8), (0, 0, 0))]
    for s in (-1, 1):
        m += [colocar(D + 'batiscafo_helice', (8, 8, 8), (s * 20.5, 9, -23.4)), colocar(D + 'batiscafo_helice', (8, 8, 8), (s * 20.5, 9, 6), rot_matrix('x', 90))]
    return m


def dibujar_batiscafo(tam, esc, yaw=325, pitch=22):
    """El batiscafo con su bola de cristal, para el icono y para verlo."""
    from render import render, rot_matrix
    im = render(batiscafo_montado(), tam, yaw=yaw, pitch=pitch, scale=esc, centro=(0, BOLA_Y, 0), bg=(0, 0, 0, 0)).convert('RGBA')
    a = np.array(im).astype(float); n = tam; yy, xx = np.mgrid[0:n, 0:n]; r = BOLA_R * esc
    dx, dy = (xx - n / 2) / r, (yy - n / 2) / r; d = np.hypot(dx, dy)
    # fuera de lo que ya tapa la bola por delante (los flotadores de este lado), el cristal suma azul y dos reflejos
    al = np.where(d < 1, 0.10 + 0.32 * np.clip(d, 0, 1) ** 4, 0)
    al = np.maximum(al, np.where((np.abs(np.hypot(dx - 0.05, dy - 0.05) - 0.74) < 0.05) & (dx < -0.12) & (dy < 0.1) & (d < 1), 0.7, 0))
    col = np.array([190, 232, 250.]); vacio = a[..., 3:4] < 10
    a[..., :3] = np.where(vacio, col, a[..., :3] * (1 - al[..., None]) + col * al[..., None]); a[..., 3] = np.where(vacio[..., 0], al * 255 * 1.5, a[..., 3])
    return Image.fromarray(a.clip(0, 255).astype(np.uint8), 'RGBA')


def icono_batiscafo():
    im = dibujar_batiscafo(640, 10.5)
    im = im.crop(im.getchannel('A').point(lambda v: 255 if v > 60 else 0).getbbox()); k = 32 / max(im.size); im = im.resize((round(im.width * k), round(im.height * k)), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 200, 255, np.where(a[..., 3] > 60, np.maximum(a[..., 3], 150), 0)); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (32, 32)); w.paste(im, ((32 - im.width) // 2, 32 - im.height - 1)); w.save(os.path.join(px.OUT, 'textures', 'item', 'batiscafo.png')); objeto('batiscafo')


# ====================================================================== el arpón y el tridente
MANO = {
    'thirdperson_righthand': {'rotation': [0, -90, 0], 'translation': [0, 2, -1], 'scale': [0.9, 0.9, 0.9]}, 'thirdperson_lefthand': {'rotation': [0, 90, 0], 'translation': [0, 2, -1], 'scale': [0.9, 0.9, 0.9]},
    'firstperson_righthand': {'rotation': [0, -92, 0], 'translation': [1.5, 2.4, 0], 'scale': [0.85, 0.85, 0.85]}, 'firstperson_lefthand': {'rotation': [0, 88, 0], 'translation': [1.5, 2.4, 0], 'scale': [0.85, 0.85, 0.85]},
    'gui': {'rotation': [18, 18, 32], 'translation': [-0.8, 0, 0], 'scale': [0.78, 0.78, 0.78]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'scale': [0.9, 0.9, 0.9]}}


def build_armas():
    P = pieza
    # el arpón suelto: a lo largo de z, con la punta en +z
    E = [P((7.6, 7.6, -3), (8.4, 8.4, 17), '#acero'), P((7.2, 7.2, 1), (8.8, 8.8, 3), '#nar'), P((7.3, 7.3, 13), (8.7, 8.7, 17), '#tit'), P((7.55, 7.55, 17), (8.45, 8.45, 20), '#cian', brillo='todo'),
         P((8.4, 7.7, 13.4), (10.2, 8.3, 14.6), '#tit', rot=giro('y', 45, (8.4, 8, 14))), P((5.8, 7.7, 13.4), (7.6, 8.3, 14.6), '#tit', rot=giro('y', -45, (7.6, 8, 14))),
         P((7.2, 7.8, -4), (8.8, 8.2, -1), '#osc'), P((7.8, 7.2, -4), (8.2, 8.8, -1), '#osc')]
    modelo('arpon', dict(MAT, nar='naranja'), E)
    # el fusil: apunta hacia +x, como la pistola de gravedad
    T = {'c': V('batiscafo_chapa'), 'n': V('naranja'), 'o': V('oscuro'), 's': V('acero'), 'g': V('grafito'), 't': V('titanio'), 'l': V('luz_cian'), 'k': V('cobre'), 'particle': V('oscuro')}
    E = [P((-5, 5.2, 6.8), (-1, 9.4, 9.2), '#g'), P((-5.6, 4.6, 6.6), (-5, 9.8, 9.4), '#n'), P((-1, 6.4, 7), (2, 9, 9), '#o'),      # culata
         P((2, 5.4, 6.2), (11, 9.6, 9.8), '#n', off=(1, 2)), P((2.6, 9.6, 6.8), (10.4, 10.2, 9.2), '#o'), P((3, 6, 5.9), (6, 8.6, 6.2), '#g'), P((3, 6, 9.8), (6, 8.6, 10.1), '#g'),   # cuerpo
         P((3.4, 6.6, 5.8), (5.6, 7.2, 5.95), '#l', brillo='todo'), P((3.4, 7.5, 5.8), (5.6, 8.1, 5.95), '#l', brillo='todo'), P((3.4, 6.6, 10.05), (5.6, 7.2, 10.2), '#l', brillo='todo'), P((3.4, 7.5, 10.05), (5.6, 8.1, 10.2), '#l', brillo='todo'),
         P((2.4, 1, 6.9), (4.8, 5.8, 9.1), '#g', rot=giro('z', -22.5, (4, 5.6, 8))), P((6, 3.6, 7.6), (6.7, 5.4, 8.4), '#s'), P((4.4, 3.2, 7.5), (7, 3.8, 8.5), '#s'),
         P((11, 6, 6.8), (19, 6.8, 9.2), '#o'), P((11, 6.8, 6.8), (19, 8.2, 7.2), '#s'), P((11, 6.8, 8.8), (19, 8.2, 9.2), '#s'),      # el carril
         P((8, 7.1, 7.6), (24, 7.9, 8.4), '#s'), P((19.6, 6.9, 7.4), (23, 8.1, 8.6), '#t'), P((24, 7.2, 7.7), (26.4, 7.8, 8.3), '#l', brillo='todo'),   # el arpón cargado
         P((20.2, 7.2, 8.6), (22, 7.8, 9.6), '#t'), P((20.2, 7.2, 6.4), (22, 7.8, 7.4), '#t')]
    for x in (12, 14.4, 16.8):
        E.append(P((x, 5.6, 6.4), (x + 1.2, 8.8, 9.6), '#k'))
    E += [P((7.6, 10.2, 7.5), (8.4, 11.6, 8.5), '#o'), P((6.4, 11.4, 7.2), (9.6, 12.8, 8.8), '#g'), P((9.6, 11.7, 7.5), (9.9, 12.5, 8.5), '#l', brillo='todo')]
    item_model('arpon_electrico', {'gui_light': 'front', 'textures': T, 'elements': arreglar_uv(E), 'display': MANO})
    # el tridente: de pie, el mango de escamas y tres puntas de cristal
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 3.5 + 2.4 * math.cos(((x + (y // 3 % 2) * 2) % 4 - 1.5) * 0.9) - (y % 3 == 2) * 1.6 + (h2(x, y, 6600) - 0.5)
            t.px(x, y, R(ABISM, pinta(8, k)))
    save(t, 'escamas_leviatan'); save(mena_punta(), 'punta_leviatan')
    T = {'e': V('escamas_leviatan'), 'p': V('punta_leviatan'), 'd': V('dorado'), 'l': V('luz_cian'), 'h': V('hueso_leviatan'), 'particle': V('escamas_leviatan')}
    save(hueso(), 'hueso_leviatan')
    E = [P((7.2, -10, 7.2), (8.8, 16, 8.8), '#e'), P((6.9, -11.4, 6.9), (9.1, -9.4, 9.1), '#d'), P((7.4, -13, 7.4), (8.6, -11.4, 8.6), '#p', brillo='todo'), P((6.8, 0, 6.8), (9.2, 1, 9.2), '#d'), P((6.8, 7, 6.8), (9.2, 8, 9.2), '#d'),
         P((6.4, 15, 6.4), (9.6, 18, 9.6), '#d'), P((7, 15.6, 6.1), (9, 17.4, 9.9), '#l', brillo='todo'),
         P((2.6, 17, 7), (13.4, 19, 9), '#h'), P((7.1, 18, 7.1), (8.9, 25, 8.9), '#p', brillo='todo'), P((7.5, 25, 7.5), (8.5, 28.5, 8.5), '#p', brillo='todo')]
    for s in (-1, 1):
        x = lambda a, b: (8 + min(s * a, s * b), 8 + max(s * a, s * b))
        for (a, b), y0, y1, w, tex in (((4, 6), 18, 21, 1, '#h'), ((3.7, 5.3), 20.6, 24.4, 0.8, '#p'), ((3.9, 4.8), 24.4, 27, 0.5, '#p')):
            q = x(a, b); E.append(P((q[0], y0, 8 - w), (q[1], y1, 8 + w), tex, brillo='todo' if tex == '#p' else ()))
        q = x(5.2, 7); E.append(P((q[0], 19.2, 7.6), (q[1], 20.4, 8.4), '#h', rot=giro('z', 22.5 * s, (8 + s * 6, 20, 8))))
    disp = {'thirdperson_righthand': {'rotation': [0, -90, 10], 'translation': [0, 4, 0.5], 'scale': [0.95, 0.95, 0.95]}, 'thirdperson_lefthand': {'rotation': [0, 90, -10], 'translation': [0, 4, 0.5], 'scale': [0.95, 0.95, 0.95]},
            'firstperson_righthand': {'rotation': [0, -90, -18], 'translation': [1.13, 3.2, 1.13], 'scale': [0.7, 0.7, 0.7]}, 'firstperson_lefthand': {'rotation': [0, 90, 18], 'translation': [1.13, 3.2, 1.13], 'scale': [0.7, 0.7, 0.7]},
            'gui': {'rotation': [0, 0, -45], 'translation': [0, 0, 0], 'scale': [0.52, 0.52, 0.52]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 180, -45], 'scale': [0.6, 0.6, 0.6]}}
    item_model('tridente_leviatan', {'gui_light': 'front', 'textures': T, 'elements': arreglar_uv(E), 'display': disp})


ABISM = ramp('#061523', '#0a2338', '#10364f', '#184d68', '#226a83', '#33899f', '#55aabb', '#8bcfd6')


def mena_punta():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ABIS, pinta(9, 5.6 + math.sin(x * 0.9 + y * 0.35) * 1.4 + (h2(x, y, 6610) > 0.9) * 2)))
    return t


def hueso():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, lerpc((214, 208, 186, 255), (128, 120, 100, 255), min(1, 0.15 + h2(x // 3, y, 6620) * 0.55 + (y % 5 == 4) * 0.25)))
    return t


# ====================================================================== los objetos
ICONOS6 = {
    'cristal_abisal': ['', '        8       ', '       876      ', '       8765     ', '      88765     ', '      876554 5  ', '   7  876554 65 ', '  876 87655465 5', '  876587655465  ', '   87687654455  ', '   876876544 4  ', '    8587654443  ', '    3476543433  ', '    3334433233  ', '     22333322   ', ''],
    'esencia_luminosa': ['', '      ssss      ', '      sSSs      ', '       gg       ', '      gGGg      ', '     gG55Gg     ', '    gG5665Gg    ', '   gG567765Gg   ', '   g55678765g   ', '   g5r6787r5g   ', '   g456776R4g   ', '   g4r5665r4g   ', '    g4R55R4g    ', '     g4444g     ', '      gggg      ', ''],
    'escama_abisal': ['', '      ddd       ', '    ddeeedd     ', '   deefffeed    ', '  deffgggffed   ', '  deggghhggfed  ', ' defghhhhhggfed ', ' defghhhhhhgfed ', ' decfghhhhgfecd ', '  decfgghggfecd ', '  ddecfggfecdd  ', '   ddceffecdd   ', '    ddceecdd    ', '     ddccdd     ', '       dd       ', ''],
    'corazon_leviatan': ['', '    aa    aa    ', '   aAAa  aAAa   ', '  aABBAaaABBAa  ', '  aB55BAAB55Ba  ', '  aB565BB565Ba  ', '  aAB56775BAAa  ', '   aAB5785BAa   ', '  a aB57765a a  ', '   aaA5765Aaa   ', '    aAB55BAa    ', '     aABBAa     ', '      aAAa      ', '     a aa a     ', '    a      a    ', ''],
    'visor_abisal': ['', '', '                ', '   ssssssssss   ', '  sSSSSSSSSSSs  ', ' sSk55667655kSs ', ' sk5667787655ks ', ' ok5678877665ko ', ' ok4567776654ko ', ' sk4456666554ks ', '  sk44555544ks  ', '   skk4444kks   ', '    sskkkkss    ', '      ssss      ', '', ''],
}


def build_objetos6():
    PALETA.clear()
    PALETA.update({str(i): R(ABIS, i) for i in range(9)})
    PALETA.update({'s': R(STEEL, 6), 'S': R(STEEL, 10), 'g': (150, 205, 235, 255), 'G': (205, 235, 250, 255), 'r': R(ROSA, 5), 'R': R(ROSA, 6), 'k': R(GRAPH, 2), 'o': R(NARANJA, 5),
                   'd': R(ABISM, 1), 'c': R(ABISM, 2), 'e': R(ABISM, 3), 'f': R(ABISM, 4), 'h': R(ABISM, 7), 'a': R(ROJO, 1), 'A': R(ROJO, 3), 'B': R(ROJO, 4)})
    for n, filas in ICONOS6.items():
        if n == 'escama_abisal':
            PALETA['g'] = R(ABISM, 5)
        save(dibujo([k.ljust(16) for k in filas]), n, 'item'); objeto(n)
        PALETA['g'] = (150, 205, 235, 255)
    for n in ('medusa_europa', 'rape_abisal', 'leviatan'):
        item_model(n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/'
    im = Image.new('RGBA', (1700, 1500), (40, 44, 52, 255))
    T = lambda n, c='block': Image.open(f'{px.OUT}/textures/{c}/{n}.png').convert('RGBA')
    for i, n in enumerate(('hielo_europeo', 'hielo_rojizo', 'escarcha_europea', 'roca_europea', 'sedimento_abisal', 'nodulo_metalico', 'roca_fumarola', 'ladrillos_europeos', 'mena_cristal_abisal', 'lampara_abisal', 'geiser_top', 'fumarola_top', 'fumarola_lado', 'geiser_lado')):
        g = Image.new('RGBA', (48, 48)); t = T(n).crop((0, 0, 16, 16)); otra = T(n + '_1') if os.path.exists(f'{px.OUT}/textures/block/{n}_1.png') else t
        for x in range(3):
            for y in range(3):
                g.paste((otra if (x * 2 + y) % 4 == 1 else t).rotate(0 if 'ladr' in n or 'lado' in n else 90 * ((x + y * 2) % 4)), (x * 16, y * 16))
        im.paste(g.resize((200, 200), 0), (i % 8 * 208, i // 8 * 208))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    for i, n in enumerate(('gusano_tubo_punta', 'alga_luminosa_punta', 'alga_luminosa', 'coral_luminoso', 'coral_luminoso_1', 'coral_luminoso_2', 'coral_luminoso_3')):
        pon([colocar(D + n, (8, 0, 8), (0, 0, 0))], 1248 + (i % 3) * 150 if i < 3 else i * 200 - 600, 208 if i < 3 else 420, 200, yaw=30, pitch=12, scale=9, centro=(0, 9, 0))
    b = dibujar_batiscafo(620, 11.5); im.paste(b, (0, 620), b); b = dibujar_batiscafo(560, 10.5, 150, 18); im.paste(b, (590, 640), b)
    for i, n in enumerate(('generador_hidrotermal_objeto', 'generador_hidrotermal_on', 'baliza_sonar_on')):
        pon([colocar(D + n, (8, 0, 8), (0, 0, 0))], 1160 + i * 180, 420, 200, yaw=30, pitch=24, scale=8, centro=(0, 7.5, 0))
    for i, (n, e, c, y) in enumerate((('arpon_electrico', 15, (3, 7, 0), 20), ('tridente_leviatan', 9.5, (0, 8, 0), 20))):
        p = json.load(open(f'{px.OUT}/models/item/{n}.json')); pon([colocar(p, (8, 0, 8), (0, 0, 0))], 1150 + i * 180, 640 + i * 60, 420, yaw=y, pitch=16, scale=e, centro=c)
    pon([colocar(D + 'arpon', (8, 8, 8), (0, 0, 0))], 1150, 980, 260, yaw=300, pitch=20, scale=9, centro=(0, 0, 0))
    for i, n in enumerate(list(ICONOS6) + ['batiscafo']):
        t = T(n, 'item').resize((160, 160), 0); im.paste(t, (20 + i * 172, 1290), t)
    for i, n in enumerate(('aros', 'cristal')):
        t = T('batiscafo_' + n, 'entity').resize((256, 128), 0); im.paste(t, (1130 + i * 266, 1300), t)
    im.save(salida)


if __name__ == '__main__':
    import sys
    build_mundo(); build_plantas(); build_hidrotermal(); build_baliza(); build_batiscafo(); icono_batiscafo(); build_armas(); build_objetos6()
    if len(sys.argv) > 2:
        ver(sys.argv[2])

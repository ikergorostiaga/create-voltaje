"""Texturas y modelos de Voltaje: Espacio (octava parte, 0.8.0): el suelo de Venus, las ciudades flotantes, la góndola y su cabrestante, el
globo, el corazón de la ciudad, el condensador de nubes, el traje térmico y los objetos.
    python3 arte_espacio8.py [ver X.png]
"""
from arte_espacio7 import *

VEN = ramp('#24130d', '#361c12', '#4a2818', '#5f3620', '#764629', '#8c5733', '#a26a3f', '#b87f4e', '#cd9763', '#e0b17e')
POL = ramp('#5e2f12', '#7c4218', '#99571f', '#b46d29', '#c98336', '#da9a48', '#e8b260', '#f3ca80')
NEGR = ramp('#0c0808', '#150e0d', '#201615', '#2d201d', '#3c2c27', '#4d3a33')
LAVA = ramp('#5a0f02', '#8f1f04', '#c93a08', '#f0600f', '#ff8f22', '#ffbe48', '#ffe88c')
ESC = ramp('#4a5262', '#677085', '#858fa4', '#a3aebf', '#bfc9d6', '#d8e0e8', '#eef3f7', '#ffffff')
IRIS = ramp('#3a1a8c', '#5a2fc4', '#3f6fe0', '#2fb4d8', '#3fd6a0', '#a8e05a', '#f4d84a', '#f59a4a', '#ee5f86', '#c94ac8')
DOR = ramp('#3e2506', '#64400c', '#8f6014', '#b9821f', '#dca632', '#f2c750', '#fce282', '#fff6c8')
CRE = ramp('#776b5c', '#95886f', '#b3a588', '#cdc0a3', '#e0d5bc', '#efe7d4', '#faf5ea')
ROS = ramp('#5a1a4a', '#8a2f6c', '#b8508e', '#de7aae', '#f6a6c8', '#ffd0e0', '#fff0f4')
ALG = ramp('#0e2a1c', '#174530', '#226444', '#30855a', '#48a974', '#78cd94', '#b8efb8')


def iris(k):
    """El arcoíris del óxido del bismuto: k da la vuelta."""
    k = k % len(IRIS); i = int(k); return lerpc(IRIS[i], IRIS[(i + 1) % len(IRIS)], k - i)


# ====================================================================== el suelo
def roca_ven(seed):
    """Losas de lava vieja, en capas onduladas, con grietas y óxido."""
    t, a = Tex(), suave(8, seed)
    for y in range(16):
        for x in range(16):
            f = (y + a(x, y) * 5 + math.sin(x * math.pi / 8 + seed) * 1.2) % 16; capa = int(f // 4)
            k = 4.2 + (h2(capa, 1, seed) - 0.5) * 1.6 + (0.9 if f % 4 < 1 else -1.5 if f % 4 > 3.1 else 0) + (h2(x, y, seed + 1) - 0.5) * 0.9
            t.px(x, y, R(VEN, pinta(10, k)))
    for i in range(5):
        x, y = int(h2(i, 3, seed) * 16), int(h2(i, 4, seed) * 16); t.px(x, y, R(POL, 5)); t.px((x + 1) % 16, y, R(POL, 4))
    return t


def polvo_ven(seed, guijarros=False):
    t, a = Tex(), suave(8, seed)
    for y in range(16):
        for x in range(16):
            onda = math.sin((y + a(x, y) * 4) * math.pi / 4)
            t.px(x, y, R(POL, pinta(8, 4 + onda * 0.8 + (h2(x, y, seed + 1) - 0.5) * 0.9)))
    for i in range(9 if guijarros else 3):
        x, y = int(h2(i, 5, seed) * 15), int(h2(i, 6, seed) * 15); t.px(x, y, R(VEN, 7)); t.px(x + 1, y, R(VEN, 5)); t.px(x, y + 1, R(VEN, 3))
    return t


def celdas(seed, n=9):
    P = [(h2(i, 1, seed) * 16, h2(i, 2, seed) * 16) for i in range(n)]
    def f(x, y):
        d = sorted((math.hypot((x + 0.5 - a + 8) % 16 - 8, (y + 0.5 - b + 8) % 16 - 8), i) for i, (a, b) in enumerate(P))
        return d[1][0] - d[0][0], d[0][1]
    return f


def cuarteada(fr, brillo=False, seed=8040):
    """La costra negra de las orillas: placas sueltas y, entre ellas, la lava, que late."""
    t, c = Tex(), celdas(seed, 6)
    for y in range(16):
        for x in range(16):
            d, i = c(x, y)
            if d < 1.0:
                k = 4.6 + 1.5 * math.sin(fr * math.pi / 4 + (x + y) * 0.35) - d * 1.6
                t.px(x, y, R(LAVA, pinta(7, k)))
            elif not brillo:
                t.px(x, y, lerpc(R(NEGR, pinta(6, 2 + h2(i, 7, seed) * 2.2 + (h2(x, y, seed + 2) - 0.5) * 1.3)), R(LAVA, 1), max(0, 0.5 - (d - 1.0) * 0.45)))
    return t


def escarcha_met(seed):
    """La nieve de metal: plumas de cristal plateadas, con reflejos de colores."""
    t, a = Tex(), suave(4, seed)
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ESC, pinta(8, 4.6 + (a(x, y) - 0.5) * 3 + (h2(x, y, seed) - 0.5) * 1.4)))
    for i in range(5):
        x, y = int(h2(i, 1, seed + 3) * 16), int(h2(i, 2, seed + 3) * 16); dx = 1 if i % 2 else -1
        for k in range(6):
            t.px((x + dx * k) % 16, (y + k) % 16, R(ESC, 7)); t.px((x + dx * k) % 16, (y + k + 1) % 16, R(ESC, 2))
            if k % 2:
                t.px((x + dx * k + 2 * dx) % 16, (y + k) % 16, R(ESC, 6)); t.px((x + dx * k) % 16, (y + k - 2) % 16, R(ESC, 6))
    for i in range(6):
        t.px(int(h2(i, 8, seed) * 16), int(h2(i, 9, seed) * 16), lerpc(iris(i * 1.7), WHITE, 0.45))
    return t


def ladrillos_ven():
    t = Tex()
    for y in range(16):
        fila = y // 4
        for x in range(16):
            xx = (x + (4 if fila % 2 else 0)) % 16; lad = xx // 8 + fila * 2
            k = 5 + int(h2(lad, 1, 8061) * 2.2) + (h2(x, y, 8062) > 0.86) - (h2(x, y, 8063) > 0.9)
            k = 1 if y % 4 == 3 or xx % 8 == 7 else k + 1 if y % 4 == 0 or xx % 8 == 0 else k
            t.px(x, y, R(VEN, k))
    for lad in ((3, 1), (11, 9)):          # un par, dorados
        for x in range(lad[0] - 2, lad[0] + 4):
            for y in range(lad[1], lad[1] + 1):
                t.px(x, y, R(DOR, 4))
    return t


def bismuto_escalera(cx=7.5, cy=7.5, fase=0.0, paso=1):
    """La escalera cuadrada del bismuto, cada peldaño de un color."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = int(max(abs(x - cx), abs(y - cy)) / paso + 0.5); borde = (x - cx) + (y - cy)
            c = iris(d * 1.15 + fase + (0.6 if abs(x - cx) > abs(y - cy) else 0)); t.px(x, y, lerpc(c, WHITE, 0.28) if borde < 0 and d % 2 else lerpc(c, (20, 10, 40, 255), 0.28) if d % 2 else c)
    return t


def bismuto_bloque():
    t = Tex()
    for qx, qy, f in ((0, 0, 0), (8, 0, 3), (0, 8, 6), (8, 8, 1.5)):
        m = bismuto_escalera(3.5, 3.5, f)
        for y in range(8):
            for x in range(8):
                t.px(qx + x, qy + y, m.a[y, x] if hasattr(m, 'a') else m.get(x, y))
    t.border(0, 0, 15, 15, lerpc(IRIS[5], WHITE, 0.5), lerpc(IRIS[0], (0, 0, 0, 255), 0.4))
    return t


def mena_bis(seed=8050):
    t = roca_ven(8000)
    for i, (cx, cy, n) in enumerate(((3, 3, 4), (11, 4, 5), (6, 10, 5), (13, 12, 3))):
        for y in range(-1, n + 1):
            for x in range(-1, n + 1):
                q = ((cx - n // 2 + x) % 16, (cy - n // 2 + y) % 16)
                if x in (-1, n) or y in (-1, n):
                    if (x == n or y == n) and x >= 0 and y >= 0:
                        t.px(*q, R(VEN, 0))
                    continue
                d = max(abs(x - (n - 1) / 2), abs(y - (n - 1) / 2)); t.px(*q, lerpc(iris(d * 2.4 + i * 2.2), WHITE, 0.3 if x + y < n - 1 else 0))
    return t


# ====================================================================== la ciudad
def casco():
    t = metal(CRE, 4, 8100); t.border(0, 0, 15, 15, R(CRE, 6), R(CRE, 1)); t.hline(1, 14, 7, R(CRE, 2)); t.hline(1, 14, 8, R(CRE, 6))
    t.rect(0, 11, 15, 12, R(DOR, 4)); t.hline(0, 15, 11, R(DOR, 6)); t.hline(0, 15, 13, R(CRE, 2))
    for x, y in ((2, 2), (13, 2), (2, 5), (13, 5), (2, 14), (13, 14)):
        t.px(x, y, R(STEEL, 10)); t.px(x, min(15, y + 1), R(CRE, 2))
    return t


def suelo_c():
    t = metal(DOR, 3, 8110)
    for y in range(16):
        for x in range(16):
            q = (x % 8, y % 8)
            if q[0] == 7 or q[1] == 7:
                t.px(x, y, R(DOR, 1))
            elif q[0] == 0 or q[1] == 0:
                t.px(x, y, R(DOR, 5))
            elif q in ((2, 4), (3, 3), (4, 2)) and (x // 8 + y // 8) % 2 or q in ((2, 2), (3, 3), (4, 4)) and not (x // 8 + y // 8) % 2:
                t.px(x, y, R(DOR, 6))
    return t


def luz_c(brillo=False):
    t = casco() if not brillo else Tex()
    if not brillo:
        t.border(2, 2, 13, 13, R(DOR, 5), R(DOR, 2))
    for y in range(3, 13):
        for x in range(3, 13):
            d = max(abs(x - 7.5), abs(y - 7.5)); t.px(x, y, (255, 250, 226, 255) if d < 2.6 else (255, 236, 178, 255) if d < 4 else (252, 208, 116, 255))
    for k in range(3, 13):
        t.px(k, 7, R(DOR, 5)); t.px(7, k, R(DOR, 5))
    return t


def cristal_d():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 32; t.px(x, y, (255, 244, 200, 104) if d in (9, 10, 12, 22, 23) else (255, 206, 110, 40))
    t.border(0, 0, 15, 15, R(DOR, 5), R(DOR, 2))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        t.px(x, y, R(DOR, 3))
    return t


def lona(r, k, seed, cinta=None):
    """Tela con su trama, abombada entre costura y costura."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = k + 1.1 * math.sin((x + 0.5) * math.pi / 16) - 0.5 + ((x + y) % 2) * 0.25 + (h2(x // 2, y // 3, seed) - 0.5) * 0.7
            t.px(x, y, R(r, pinta(len(r), v)))
    for y in range(16):
        t.px(0, y, R(r, k - 2)); t.px(15, y, R(r, k - 1))
        if y % 3 == 0:
            t.px(1, y, R(DOR, 6)); t.px(14, y, R(DOR, 6))
    if cinta:
        for y in range(5, 11):
            for x in range(16):
                t.px(x, y, R(cinta, 5 if y in (5, 10) else 3 + (abs((x % 8) - 4) + y) % 4 // 2 * 2))
    return t


def build_mundo8():
    variado('roca_venusiana', [(roca_ven(8000), 4), (roca_ven(8004), 3)], (0, 180))
    variado('polvo_venusiano', [(polvo_ven(8010), 5), (polvo_ven(8014, True), 2)])
    con_brillo('roca_cuarteada', strip([cuarteada(f) for f in range(8)]), strip([cuarteada(f, True) for f in range(8)]), {'frametime': 6, 'interpolate': True})
    variado('escarcha_metalica', [(escarcha_met(8020), 3), (escarcha_met(8024), 2)])
    save(ladrillos_ven(), 'ladrillos_venusianos'); cubo_entero('ladrillos_venusianos'); escalon('ladrillos_venusianos', 'ladrillos_venusianos')
    save(mena_bis(), 'mena_bismuto'); cubo_entero('mena_bismuto'); save(bismuto_bloque(), 'bloque_bismuto'); cubo_entero('bloque_bismuto')
    save(casco(), 'casco_ciudad'); cubo_entero('casco_ciudad'); save(suelo_c(), 'suelo_ciudad'); cubo_entero('suelo_ciudad')
    con_brillo('luz_ciudad', luz_c(), luz_c(True)); save(cristal_d(), 'cristal_dorado'); cubo_entero('cristal_dorado', rt='minecraft:translucent')
    save(lona(CRE, 4, 8130), 'lona_globo'); cubo_entero('lona_globo')
    # la drusa: cubos en escalera, como crece el bismuto de verdad
    for i, f in enumerate((0, 4)):
        save(bismuto_escalera(fase=f), f'bismuto_{i}')
    M = {'a': 'bismuto_0', 'b': 'bismuto_1', 'particle': 'bismuto_0'}; E = []
    def torre(x, z, w, h, tx, g=0, eje='y'):
        y = 0
        for i in range(4):
            q = w * (1 - i * 0.2) / 2; a = h * (0.4, 0.28, 0.2, 0.12)[i]; ent = dict(uv=[8 - q * 2, 8 - q * 2, 8 + q * 2, 8 + q * 2])
            E.append(pieza((x - q, y, z - q), (x + q, y + a, z + q), tx, rot=giro(eje, g, (x, 0, z)) if g else None, brillo='todo' if i == 3 else (), up=fc(tx, uv=[round(v, 2) for v in ent['uv']], glow=True))); y += a
    torre(8, 8, 6.4, 11, '#a', 22.5); torre(4.4, 5, 4.2, 7, '#b', 22.5, 'z'); torre(11.6, 11, 4.4, 6.4, '#b', -22.5, 'z'); torre(11, 4.4, 3.8, 5, '#a', -22.5, 'x'); torre(4.8, 11.6, 3.6, 4.4, '#a', 22.5, 'x')
    modelo('drusa_bismuto', M, E)
    G = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}, 'east': {'x': 90, 'y': 90}}
    blockstate('drusa_bismuto', {'variants': {f'facing={d},waterlogged={w}': {'model': B('drusa_bismuto'), **r} for d, r in G.items() for w in ('false', 'true')}})
    item_model('drusa_bismuto', {'parent': B('drusa_bismuto'), 'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, 2, 0], 'scale': [0.8, 0.8, 0.8]}}})


# ====================================================================== los jardines de las nubes
def build_jardin():
    piel, dentro = Tex(), Tex()
    v = celdas(8210, 6)
    for y in range(16):
        for x in range(16):
            d, i = v(x, y); f = math.hypot(x - 7.5, y - 7.5) / 10
            c = R(ROS, pinta(7, 4.4 - f * 2 + (0.8 if d > 2.4 else 0))); piel.px(x, y, (*c[:3], 210 if d < 0.9 else 116))
            if d < 0.9:
                piel.px(x, y, (*R(ROS, 2)[:3], 205))
            dentro.px(x, y, lerpc((255, 246, 214, 255), R(ROS, 4), min(1, f * 1.5 + 0.2 * h2(x, y, 8211))))
    for x, y in ((3, 2), (4, 2), (3, 3), (12, 4)):
        piel.px(x, y, (255, 250, 252, 235))
    save(piel, 'vejiga'); save(dentro, 'vejiga_dentro')
    P = lambda f, t, tx, **k: pieza(f, t, tx, **k)
    modelo('vejiga', dict(p='vejiga', d='vejiga_dentro', particle='vejiga'), [P((4.5, 4.5, 4.5), (11.5, 11.5, 11.5), '#d', brillo='todo'), P((1, 1, 1), (15, 15, 15), '#p'), P((3, 0, 3), (13, 16, 13), '#p', sin=('north', 'south', 'east', 'west')),
                                                                             P((0, 3, 3), (16, 13, 13), '#p', sin=('north', 'south', 'up', 'down')), P((3, 3, 0), (13, 13, 16), '#p', sin=('up', 'down', 'east', 'west'))], rt='minecraft:translucent')
    blockstate('vejiga', {'variants': {'': {'model': B('vejiga')}}}); objeto('vejiga', 'vejiga')
    for punta in (False, True):
        for g in (False, True):
            t = Tex()
            for i, (x0, largo, fase) in enumerate(((3, 13, 0.3), (6, 16, 1.7), (9, 12, 3.1), (12, 15, 4.4))):
                for y in range(16 if not punta else largo):
                    x = int(round(x0 + math.sin(y * math.pi / 8 + fase) * 1.1)); fin = punta and y >= largo - 3
                    c = R(DOR, 7 - (largo - 1 - y)) if fin else R(ALG, 3 + (y + i) % 3)
                    if not g or fin or (y + i * 5) % 8 == 0:
                        t.px(x, y, R(ALG, 6) if g and not fin else c)
                        if fin or not g:
                            t.px(x + 1, y, R(DOR, 5) if fin else R(ALG, 1 + (y + i) % 2))
                    if not g and (y + i * 3) % 5 == 2 and not fin:
                        s = 1 if (y // 5 + i) % 2 else -1
                        t.px(x + (2 if s > 0 else -1), y, R(ALG, 5)); t.px(x + (2 if s > 0 else -1), y - 1, R(ALG, 4))
            save(t, 'alga_aerea' + ('_punta' if punta else '') + ('_brillo' if g else ''))
        n = 'alga_aerea' + ('_punta' if punta else ''); modelo(n, {'t': n, 'g': n + '_brillo', 'particle': n}, cruz('#t', brillo='#g'))
    blockstate('alga_aerea', {'variants': {f'punta={str(p).lower()}': [{'model': B('alga_aerea' + ('_punta' if p else '')), **({'y': y} if y else {})} for y in (0, 90, 180, 270)] for p in (True, False)}})
    item_model('alga_aerea', {'parent': 'minecraft:item/generated', 'textures': {'layer0': B('alga_aerea_punta')}})


# ====================================================================== las texturas de los aparatos y los vehículos de Venus
def build_mats8():
    save(metal(CRE, 5, 8300), 'venus_crema'); save(metal(DOR, 4, 8301), 'venus_laton'); save(metal(DOR, 2, 8302), 'venus_laton_osc')
    t = metal(CRE, 5, 8303); t.border(0, 0, 15, 15, R(CRE, 6), R(CRE, 2))
    for x in range(1, 15, 4):
        t.px(x, 1, R(DOR, 5)); t.px(x, 14, R(DOR, 5))
    save(t, 'venus_panel')
    t = Tex()                     # la madera del suelo
    for y in range(16):
        for x in range(16):
            t.px(x, y, lerpc((132, 84, 44, 255), (88, 52, 26, 255), min(1, h2(x // 5, y // 4, 8304) * 0.6 + (y % 4 == 3) * 0.7 + h2(x, y, 8305) * 0.2)))
    save(t, 'venus_madera')
    t = Tex()                     # el mimbre de la cesta
    for y in range(16):
        for x in range(16):
            u = (x // 2 + y // 2) % 2; t.px(x, y, lerpc((214, 164, 88, 255), (128, 82, 36, 255), 0.25 + 0.3 * u + 0.35 * ((x % 2 if u else y % 2)) + h2(x, y, 8306) * 0.15))
    save(t, 'venus_mimbre')
    t = Tex()                     # el cable enrollado del tambor
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, (4, 8, 10, 6)[(x + (y // 8)) % 4]))
    save(t, 'venus_cable')
    t = Tex()                     # cristal de la cabina
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16; t.px(x, y, (255, 246, 214, 112) if d in (5, 6, 8) else (255, 214, 130, 34))
    save(t, 'venus_cristal')
    save(lona(DOR, 5, 8310), 'globo_oro'); save(lona(CRE, 5, 8311), 'globo_crema'); save(lona(DOR, 5, 8310, LILAC), 'globo_oro_cinta'); save(lona(CRE, 5, 8311, LILAC), 'globo_crema_cinta')
    t = Tex(); t.rect(0, 0, 15, 15, R(GRAPH, 2)); t.border(0, 0, 15, 15, R(DOR, 5), R(DOR, 2))
    for x, y, c in ((3, 3, 4), (10, 3, 2), (3, 10, 6), (10, 10, 0)):          # relojes
        for dx in range(-1, 3):
            for dy in range(-1, 3):
                t.px(x + dx, y + dy, R(CRE, 6) if 0 <= dx <= 1 and 0 <= dy <= 1 else R(DOR, 4))
        t.px(x + c % 2, y, R(RED, 6))
    save(t, 'venus_relojes')
    # el cable de la góndola
    a = np.zeros((16, 16, 4), np.uint8)
    for y in range(16):
        for x in range(16):
            a[y, x] = R(STEEL, (3, 7, 10, 11, 9, 6, 4, 3)[(x // 2 + y // 2) % 8])
    Image.fromarray(a).save(f'{px.OUT}/textures/entity/cable_gondola.png')


LILAC = ramp('#241238', '#381d55', '#502c76', '#6c3f9a', '#8a58ba', '#ab7cd6', '#d2b2ee')
MV = dict(MAT, crema='venus_crema', laton='venus_laton', latosc='venus_laton_osc', panel='venus_panel', madera='venus_madera', mimbre='venus_mimbre', cable='venus_cable', nar='naranja', aviso='nave_aviso', cuero='cohete_asiento', relojes='venus_relojes', faro='luz_faro', particle='venus_crema')


def anillo(E, y0, y1, r, grueso, tex, p=bv, **k):
    """Un aro tumbado de ocho lados, con el eje de pie."""
    s = round(r * math.tan(math.pi / 8) + 0.05, 3)
    for g in (0, 45):
        rot = ('y', g, (0, y0, 0)) if g else None
        for f, t in (((-s, y0, r - grueso), (s, y1, r)), ((-s, y0, -r), (s, y1, -r + grueso)), ((r - grueso, y0, -s), (r, y1, s)), ((-r, y0, -s), (-r + grueso, y1, s))):
            E.append(p(f, t, tex, rot=rot, **k))


def disco(E, y0, y1, r, tex, p=bv, **k):
    """Un plato de ocho lados."""
    s = round(r * math.tan(math.pi / 8) + 0.05, 3)
    for g in (0, 45):
        rot = ('y', g, (0, y0, 0)) if g else None
        E.append(p((-r, y0 + g / 4500, -s), (r, y1 - g / 4500, s), tex, rot=rot, **k)); E.append(p((-s, y0 + 0.005 + g / 4500, -r), (s, y1 - 0.005 - g / 4500, r), tex, rot=rot, **k))


# ---- la góndola: se dibuja 1.25 veces más grande; aquí 1 = 1.25 píxeles del juego
def build_gondola():
    E = []; a = E.append
    disco(E, 0.8, 2.6, 16.4, '#laton', up='#madera'); disco(E, 0, 0.8, 12, '#latosc'); anillo(E, 2.6, 9.6, 16.6, 1, '#panel'); anillo(E, 9.6, 11, 17.2, 1.6, '#laton'); anillo(E, 1, 2.8, 17.4, 1.4, '#laton')
    # los montantes, en las ocho esquinas
    for g in (22.5, -22.5):
        for f, t in (((-0.9, 11, 16.6), (0.9, 29, 18.2)), ((-0.9, 11, -18.2), (0.9, 29, -16.6)), ((16.6, 11, -0.9), (18.2, 29, 0.9)), ((-18.2, 11, -0.9), (-16.6, 29, 0.9))):
            a(bv(f, t, '#laton', rot=('y', g, (0, 0, 0))))
    # el techo, en capas, con la lámpara de dentro
    anillo(E, 28, 30, 17.6, 2, '#laton'); disco(E, 30, 31.4, 16.4, '#crema'); disco(E, 31.4, 33, 13, '#crema'); disco(E, 33, 34.4, 9, '#laton'); disco(E, 34.4, 36, 5, '#crema')
    a(bv((-1.4, 36, -1.4), (1.4, 38, 1.4), '#acero')); a(bv((-2.2, 37.4, -0.8), (2.2, 39.6, 0.8), '#acero')); a(bv((-0.5, 30, -0.5), (0.5, 30.02, 0.5), '#acero'))
    a(bv((-2.6, 27.6, -2.6), (2.6, 30, 2.6), '#latosc')); a(bv((-2, 26.6, -2), (2, 27.6, 2), '#ambar', brillo='todo'))
    # los bancos, y la palanca con los relojes delante
    for s in (-1, 1):
        x = lambda p, q: (min(s * p, s * q), max(s * p, s * q))
        for z in (6.4, -7.6):
            l, r = x(3, 11); a(bv((l, 2.6, z - 4), (r, 5.2, z + 3), '#madera')); a(bv((l + 0.2, 5.2, z - 3.8), (r - 0.2, 6.2, z + 2.8), '#cuero')); a(bv((l, 5.2, z - 5), (r, 12, z - 3.8), '#cuero'))
        # tanques de equilibrio, por fuera y por debajo
        a(bv((s * 9 - 2.2, -2.6, -7), (s * 9 + 2.2, 0.4, 7), '#laton')); a(bv((s * 9 - 2.6, -2.8, -4), (s * 9 + 2.6, 0.6, -2.6), '#acero')); a(bv((s * 9 - 2.6, -2.8, 2.6), (s * 9 + 2.6, 0.6, 4), '#acero'))
    a(bv((-1, 2.6, 13), (1, 13, 14.6), '#acero')); a(bv((-3.4, 11.4, 12.4), (3.4, 16, 14.4), '#latosc', north=fc('#relojes', uv=[0, 0, 16, 16], glow=True))); a(bv((-0.4, 16, 13), (0.4, 19, 13.8), '#acero')); a(bv((-1, 19, 12.6), (1, 20.6, 14.2), '#roja', brillo='todo'))
    # los focos de abajo y la barandilla de la puerta de atrás
    for z in (-12, 12):
        a(bv((-2, -1.4, z - 2), (2, 0.6, z + 2), '#osc', down=fc('#faro', uv=[0, 0, 4, 4], glow=True)))
    a(bv((-5, 3, -17.8), (5, 9, -16.5), '#aviso'))
    modelo('gondola', MV, E)
    G = []
    s = round(16.9 * math.tan(math.pi / 8), 3)
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for f, t in (((-s, 11, 16.6), (s, 28, 16.9)), ((-s, 11, -16.9), (s, 28, -16.6)), ((16.6, 11, -s), (16.9, 28, s)), ((-16.9, 11, -s), (-16.6, 28, s))):
            G.append(bv(f, t, '#c', rot=rot))
    modelo('gondola_cristal', dict(c='venus_cristal', particle='venus_cristal'), G, rt='minecraft:translucent')


# ---- el globo
def build_globo():
    E = []; a = E.append
    a(bv((-14, 1.6, -14), (14, 3, 14), '#madera')); a(bv((-13, 0, -13), (13, 1.6, 13), '#latosc'))
    for s in (-1, 1):
        a(bv((s * 14 - 1, 1.6, -15), (s * 14 + 1, 14, 15), '#mimbre')); a(bv((-13, 1.6, s * 14 - 1), (13, 14, s * 14 + 1), '#mimbre'))
        a(bv((s * 14 - 1.5, 13.4, -15.5), (s * 14 + 1.5, 15.4, 15.5), '#cuero')); a(bv((-12.6, 13.4, s * 14 - 1.5), (12.6, 15.4, s * 14 + 1.5), '#cuero'))
        for z in (-1, 1):
            a(bv((s * 13.6 - 1.4, 0.4, z * 13.6 - 1.4), (s * 13.6 + 1.4, 15.8, z * 13.6 + 1.4), '#laton'))
            a(bv((s * 12 - 0.6, 15, z * 12 - 0.6), (s * 12 + 0.6, 37, z * 12 + 0.6), '#acero'))
            # sacos de arena
            a(bv((s * 16.4 - 1.6, 6, z * 7 - 1.8), (s * 16.4 + 1.6, 11, z * 7 + 1.8), '#nar')); a(bv((s * 16.4 - 0.5, 11, z * 7 - 0.5), (s * 16.4 + 0.5, 14, z * 7 + 0.5), '#cuero'))
        a(bv((s * 12 - 0.7, 34, -12.6), (s * 12 + 0.7, 35.6, 12.6), '#acero')); a(bv((-12.6, 34, s * 12 - 0.7), (12.6, 35.6, s * 12 + 0.7), '#acero'))
        # las bombonas del quemador, en las esquinas de dentro
        a(bv((s * 10.4 - 1.8, 3, -12.4), (s * 10.4 + 1.8, 12, -8.8), '#roja' if s > 0 else '#nar')); a(bv((s * 10.4 - 0.7, 12, -11.3), (s * 10.4 + 0.7, 13.4, -9.9), '#acero'))
    # el quemador, en su cruz
    a(bv((-12, 34.4, -0.7), (12, 35.4, 0.7), '#laton')); a(bv((-0.7, 34.4, -12), (0.7, 35.4, 12), '#laton')); a(bv((-3, 33, -3), (3, 36, 3), '#osc')); a(bv((-2.2, 36, -2.2), (2.2, 37.6, 2.2), '#latosc', up='#ambar')); a(bv((-0.4, 28, 2), (0.4, 33, 2.8), '#acero')); a(bv((-1.4, 27, 1.8), (1.4, 28, 3), '#roja'))
    # los relojes, delante
    a(bv((-3.4, 9, 11.6), (3.4, 13.6, 13), '#latosc', north=fc('#relojes', uv=[0, 0, 16, 16], glow=True)))
    # los tornos de los asientos
    for z in (5, -6.2):
        a(bv((-4, 3, z - 2.6), (4, 6.4, z + 2.6), '#cuero'))
    modelo('globo_cesta', MV, E)
    # los gajos: cada uno es el lado de delante de una lona de ocho; se dibujan al doble de tamaño
    PERFIL = (4.4, 6.6, 9.0, 11.4, 13.7, 15.9, 17.9, 19.6, 21.0, 22.0, 22.6, 22.8, 22.5, 21.6, 20.0, 17.6, 14.2, 9.6, 4.0)
    H = 2.05
    for n, liso_, cinta in (('globo_gajo', 'globo_oro', 'globo_oro_cinta'), ('globo_gajo_2', 'globo_crema', 'globo_crema_cinta')):
        Q = []; T = math.tan(math.pi / 8)
        for i, r in enumerate(PERFIL):
            antes, luego = PERFIL[i - 1] if i else r - 1, PERFIL[i + 1] if i + 1 < len(PERFIL) else 0
            dentro = max(0, min(r, antes, luego) - 0.7); w = r * T + 0.02; esta = 8 <= i <= 10
            tx = '#c' if esta else '#l'; v0 = {8: 11, 9: 5.3, 10: 5.3}.get(i, 16 - (i * 2.1) % 14 - 2.1)
            if esta:
                v0 = 9.2 - (i - 8) * 2.1
            sur = fc(tx, uv=[0, round(v0, 2), 16, round(v0 + 2.1, 2)]); arr = fc('#l', uv=[0, 0, 16, 3])
            Q.append(box((round(8 - w, 3), round(-8 + i * H, 3), round(8 + dentro, 3)), (round(8 + w, 3), round(-8 + (i + 1) * H, 3), round(8 + r, 3)), {'south': sur, 'up': arr, 'down': arr}))
            if i == len(PERFIL) - 1:
                Q.append(box((round(8 - w * 0.8, 3), round(-8 + (i + 1) * H, 3), 8), (round(8 + w * 0.8, 3), round(-7.4 + (i + 1) * H, 3), round(8 + r * 0.8, 3)), {'south': fc('#d', uv=[0, 0, 16, 1]), 'up': fc('#d', uv=[0, 0, 8, 8])}))
        anillo_boca = box((round(8 - 4.4 * T, 3), -8.8, 11.8), (round(8 + 4.4 * T, 3), -7.8, 12.6), {f: fc('#d', uv=[0, 0, 8, 2]) for f in FACES}); Q.append(anillo_boca)
        modelo(n, dict(l=liso_, c=cinta, d='venus_laton_osc', particle=liso_), Q)


# ---- el cabrestante: el bloque es solo la peana; la grúa se dibuja 1.5 veces más grande
def build_cabrestante():
    p = lambda f, t, tx, **k: pieza(f, t, tx, **k)
    modelo('cabrestante', MV, [p((0, 0, 0), (16, 3, 16), '#acero', up='#osc'), p((1, 3, 1), (15, 6, 15), '#panel', up='#osc'), p((0, 3, 0), (2.4, 8, 2.4), '#laton'), p((13.6, 3, 0), (16, 8, 2.4), '#laton'), p((0, 3, 13.6), (2.4, 8, 16), '#laton'), p((13.6, 3, 13.6), (16, 8, 16), '#laton'),
                               p((5, 3.4, 0.4), (11, 5.6, 1.2), '#aviso'), p((5, 3.4, 14.8), (11, 5.6, 15.6), '#aviso')])
    blockstate('cabrestante', {'variants': {'': {'model': B('cabrestante')}}})
    # x a los lados, y hacia arriba desde el suelo, z hacia donde apunta
    def g(f, t, tx, rot=None, **k):
        q = lambda c: (c[0] + 8, c[1] - 16, c[2] - 8)
        return pieza(q(f), q(t), tx, rot=giro(rot[0], rot[1], q(rot[2])) if rot else None, **k)
    E = []; a = E.append
    for s in (-1, 1):
        x = lambda u, v: (min(s * u, s * v), max(s * u, s * v))
        l, r = x(4.6, 6)
        a(g((l, 4, -3.6), (r, 43, -1.8), '#laton')); a(g((l, 4, 1.8), (r, 43, 3.6), '#laton'))
        for i, y in enumerate((20, 26, 32, 38)):          # la celosía de los lados
            a(g((l + 0.4, y - 0.5, -3.4), (r - 0.4, y + 0.5, 3.4), '#acero')); a(g((l + 0.5, y + 2.5, -4), (r - 0.5, y + 3.3, 4), '#acero', rot=('x', 45 if i % 2 else -45, (0, y + 3, 0))))
        a(g((l - 0.3, 12, -4.4), (r + 0.3, 20, 4.4), '#panel'))
        # el brazo: dos vigas y sus barras
        l, r = x(2.2, 3.4); a(g((l, 43, -7), (r, 44.6, 33), '#laton')); a(g((l, 39.6, 22), (r, 43, 32.4), '#panel'))
        a(g((l + 0.2, 45.8, -5), (r - 0.2, 46.8, 20), '#laton'))
        for i in range(6):
            a(g((l + 0.3, 44.4, -3 + i * 4), (r - 0.3, 46, -2.2 + i * 4), '#acero'))
        # el tirante de abajo
        a(g((l + 0.1, 30.4, 6.4), (r - 0.1, 31.8, 23), '#laton', rot=('x', -45, (0, 31, 6.4))))
    a(g((-3.4, 43.2, -7), (3.4, 44.4, -4), '#osc')); a(g((-3.4, 38, -7.8), (3.4, 43, -4.4), '#graf')); a(g((-3.6, 39.6, -8), (3.6, 41, -4.2), '#aviso'))        # el contrapeso
    for z in (6, 14, 21):
        a(g((-3.2, 43.4, z), (3.2, 44.4, z + 1.2), '#acero'))
    a(g((-6, 42, -4), (6, 43.2, 4), '#osc')); a(g((-4.6, 15.2, -0.7), (4.6, 16.8, 0.7), '#acero'))
    # el motor, a un lado, y su cuadro
    a(g((6.3, 12.4, -3.6), (10.6, 19.6, 3.6), '#osc')); a(g((6.8, 11.8, -2.4), (10, 20.2, 2.4), '#nar')); a(g((10.6, 13.6, -2.4), (11.2, 18.4, 2.4), '#laton')); a(g((11.2, 14.6, -1.4), (11.4, 17.4, 1.4), '#ambar', brillo='todo'))
    a(g((-9, 11, -2.6), (-6.3, 19, 2.6), '#latosc', south='#osc')); a(g((-9.2, 13, -2), (-9, 18, 2), '#latosc', west=fc('#relojes', uv=[0, 0, 16, 16], glow=True)))
    # el cable: del tambor a lo alto y por dentro del brazo hasta la polea
    a(g((-0.35, 16, 3.6), (0.35, 43.6, 4.3), '#cable')); a(g((-0.35, 43.8, 4), (0.35, 44.5, 29), '#cable')); a(g((-1.2, 42.4, 3), (1.2, 44.6, 5.2), '#acero'))
    # la baliza
    a(g((-1.4, 45, -1.4), (1.4, 46, 1.4), '#osc')); a(g((-1, 46, -1), (1, 47.6, 1), '#ambar', brillo='todo'))
    modelo('cabrestante_torre', MV, E)
    # lo que gira: el tambor con su cable y la polea
    T = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); an = math.atan2(y - 7.5, x - 7.5)
            if d <= 7.9:
                hueco = 3.2 < d < 6 and abs(math.sin(an * 2.5)) > 0.45
                if not hueco:
                    T.px(x, y, R(STEEL, 9 if d > 7 else 4 if d > 6.2 else 7 if d < 1.6 else 6) if d > 6 or d < 3 else R(DOR, 5))
    save(T, 'venus_rueda')
    RU = dict(MV, l='venus_rueda', b='venus_cable')
    D = rueda(8, 8, 8, 6, 9, '#l', '#b')
    for x in (2.6, 12.4):
        D += rueda(8 + x - 7.5, 8, 8, 7.6, 1, '#l', '#acero')
    modelo('cabrestante_tambor', RU, D)
    modelo('cabrestante_polea', RU, rueda(8, 8, 8, 3.8, 2.2, '#l', '#cable') + rueda(6.6, 8, 8, 4.7, 0.6, '#l', '#laton') + rueda(9.4, 8, 8, 4.7, 0.6, '#l', '#laton') + [pieza((3.4, 7.3, 7.3), (12.6, 8.7, 8.7), '#acero')])


# ---- el corazón de la ciudad
def build_corazon():
    E = []; p = lambda f, t, tx, rot=None, **k: pieza((f[0] + 8, f[1], f[2] + 8), (t[0] + 8, t[1], t[2] + 8), tx, rot=giro(rot[0], rot[1], (rot[2][0] + 8, rot[2][1], rot[2][2] + 8)) if rot else None, **k)
    disco(E, 0, 2.4, 7.9, '#laton', p); disco(E, 2.4, 4, 6.6, '#panel', p); anillo(E, 3.4, 4.8, 7.4, 1, '#laton', p); disco(E, 4, 5, 4.6, '#osc', p); disco(E, 5, 5.4, 3.4, '#ambar', p, brillo='todo')
    for g in (0, 90):
        for s in (-1, 1):
            for f, t in (((-1, 2, s * 6.4 - 0.9), (1, 9.4, s * 6.4 + 0.9)),):
                f2, t2 = (f, t) if g == 0 else ((min(f[2], t[2]), f[1], f[0]), (max(f[2], t[2]), t[1], t[0]))
                E.append(p(f2, t2, '#crema')); m = tuple((f2[i] + t2[i]) / 2 for i in range(3)); E.append(p((m[0] - 0.8, 9.4, m[2] - 0.8), (m[0] + 0.8, 10.8, m[2] + 0.8), '#ambar', brillo='todo'))
    modelo('corazon_ciudad', MV, E); blockstate('corazon_ciudad', {'variants': {'': {'model': B('corazon_ciudad')}}})
    t = Tex(); v = celdas(8410, 8)
    for y in range(16):
        for x in range(16):
            d, i = v(x, y); t.px(x, y, lerpc((255, 250, 222, 255), (255, 176, 58, 255), min(1, max(0, 1 - d * 0.55) + 0.25 * h2(i, 3, 8410))))
    save(t, 'corazon_luz')
    N = []
    for g, e in ((0, 'y'), (45, 'y'), (45, 'x'), (45, 'z')):
        s = 3.3 if e == 'y' else 3; N.append(pieza((8 - s, 8 - s, 8 - s), (8 + s, 8 + s, 8 + s), '#n', rot=giro(e, g, (8, 8, 8)) if g else None, brillo='todo'))
    N += [pieza((6.6, 11, 6.6), (9.4, 14, 9.4), '#n', brillo='todo'), pieza((6.6, 2, 6.6), (9.4, 5, 9.4), '#n', brillo='todo')]
    modelo('corazon_nucleo', dict(n='corazon_luz', particle='corazon_luz'), N)
    A = []; q = lambda f, t, tx, rot=None, **k: pieza(tuple(c + 8 for c in f), tuple(c + 8 for c in t), tx, rot=giro(rot[0], rot[1], tuple(c + 8 for c in rot[2])) if rot else None, **k)
    anillo(A, -0.8, 0.8, 10.4, 1.3, '#laton', q); anillo(A, -0.35, 0.35, 10.7, 0.5, '#ambar', q, brillo='todo')
    for x, z in ((10, 0), (-10, 0), (0, 10), (0, -10)):
        A.append(q((x - 1.2, -1.5, z - 1.2), (x + 1.2, 1.5, z + 1.2), '#crema'))
    modelo('corazon_aro', MV, A)
    # para el inventario, con el corazón puesto
    sube = lambda L, dy, k=1: [dict(e, **{'from': [round((e['from'][i] - 8) * k + 8 + (dy if i == 1 else 0), 3) for i in range(3)], 'to': [round((e['to'][i] - 8) * k + 8 + (dy if i == 1 else 0), 3) for i in range(3)], **({'rotation': dict(e['rotation'], origin=[8, 8 + dy, 8])} if 'rotation' in e else {})}) for e in L]
    modelo('corazon_ciudad_objeto', dict(MV, n='corazon_luz'), E + sube(N, 8, 0.9)); objeto('corazon_ciudad', 'corazon_ciudad_objeto', gui={'rotation': [30, 225, 0], 'translation': [0, -1.6, 0], 'scale': [0.56, 0.56, 0.56]})


# ---- el condensador de nubes
def build_condensador():
    t = Tex(); t.rect(0, 0, 15, 15, R(GRAPH, 1))
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                t.px(x, y, R(GRAPH, 3))
    save(t, 'condensador_rejilla')
    t = Tex(); t.rect(0, 0, 15, 15, R(CYAN, 2))       # el agua que se junta arriba
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CYAN, 5 + int(2 * math.sin(x * 0.8 + math.sin(y * 0.7) * 2) + 0.5)))
    save(t, 'condensador_agua')
    M = dict(MV, rej='condensador_rejilla', agua='condensador_agua'); p = pieza; E = [p((3, 3, 3), (13, 13, 13), '#rej'), p((0, 0, 0), (16, 2.4, 16), '#panel', up='#osc'), p((0.6, 13, 0.6), (15.4, 14.4, 15.4), '#panel')]
    for x in (0, 13.6):
        for z in (0, 13.6):
            E.append(p((x, 2.4, z), (x + 2.4, 13, z + 2.4), '#laton'))
    # el embudo de arriba y su agua
    for f, u in (((0, 14.4, 0), (16, 16, 2)), ((0, 14.4, 14), (16, 16, 16)), ((0, 14.4, 2), (2, 16, 14)), ((14, 14.4, 2), (16, 16, 14))):
        E.append(p(f, u, '#laton'))
    E.append(p((2, 14.4, 2), (14, 15, 14), '#agua', brillo=('up',)))
    # los aros de los cuatro ventiladores
    for g in range(4):
        for f, u in (((2.4, 2.4, 13.4), (13.6, 3.4, 15.4)), ((2.4, 12, 13.4), (13.6, 13, 15.4)), ((2.4, 3.4, 13.4), (3.4, 12, 15.4)), ((12.6, 3.4, 13.4), (13.6, 12, 15.4))):
            q = lambda c: {0: c, 1: (c[2], c[1], 16 - c[0]), 2: (16 - c[0], c[1], 16 - c[2]), 3: (16 - c[2], c[1], c[0])}[g]
            A, Z = q(f), q(u); E.append(p(tuple(map(min, A, Z)), tuple(map(max, A, Z)), '#latosc'))
        A = {0: ((7, 0.4, 15.6), (9, 1.8, 16.1)), 1: ((15.6, 0.4, 7), (16.1, 1.8, 9)), 2: ((7, 0.4, -0.1), (9, 1.8, 0.4)), 3: ((-0.1, 0.4, 7), (0.4, 1.8, 9))}[g]; E.append(p(*A, '#cian', brillo='todo'))
    modelo('condensador_nubes', M, E); blockstate('condensador_nubes', {'variants': {'': {'model': B('condensador_nubes')}}}); objeto('condensador_nubes', 'condensador_nubes')
    A = [p((6.8, 6.8, 7.2), (9.2, 9.2, 9), '#laton')]
    for g in (0, 45, -45):
        A.append(p((7.1, 3.8, 7.8), (8.9, 12.2, 8.2), '#crema', rot=giro('z', g, (8, 8, 8)) if g else None))
    A.append(p((3.8, 7.1, 7.8), (12.2, 8.9, 8.2), '#crema'))
    modelo('condensador_aspa', MV, A)


# ====================================================================== el traje térmico y los objetos
def dorar(im):
    """El traje blanco, forrado de lámina dorada que refleja el calor, con los ribetes granates."""
    a = np.array(im.convert('RGBA')).astype(float); out = a.copy()
    for y in range(a.shape[0]):
        for x in range(a.shape[1]):
            r, g, b, al = a[y, x]
            if al == 0:
                continue
            mx, mn = max(r, g, b), min(r, g, b); lum = (0.3 * r + 0.59 * g + 0.11 * b) / 255
            if mx - mn < 42 and lum > 0.42:
                k = 1.6 + 4.4 * (lum - 0.42) / 0.58 + (h2(x // 2, (x + y) // 2, 8501) - 0.5) * 1.9 + (0.9 if (x + y) % 7 == 0 else 0); out[y, x, :3] = R(DOR, pinta(8, k))[:3]
            elif r > 1.6 * max(g, b) and mx > 70:
                out[y, x, :3] = R(LILAC, 1 + int(mx / 70))[:3]
    return Image.fromarray(out.astype(np.uint8), 'RGBA')


ICONOS8 = {
    'cristal_bismuto': ['', '    0123        ', '    1  45       ', '    2  56789    ', '    34567  8    ', '      678  91   ', '   2345 789a2   ', '   3   6  b 3   ', '   4 789  c 4   ', '   5 8 0123 5   ', '   6 9 1 67 6   ', '   7 0123 8 7   ', '   89a   09a8   ', '     b1234      ', '                ', ''],
    'azufre': ['', '', '      ff        ', '     fFFg       ', '    fFfFGg      ', '   fFFFGGGff    ', '  fFfFFGGfFFg   ', '  FFFFGGfFfFGg  ', ' fFfFGGfFFFGGG  ', ' FFFGGGFfFGGGh  ', ' gFGGhGGFGGGhh  ', '  gGhhhhGGhhh   ', '   hhh   hhh    ', '', '', ''],
    'plancton_nubes': ['', '     p     p    ', '    pPp   pPp   ', '     p  p  p    ', '  p    pQp      ', ' pPp  pQWQp   p ', '  p   PQWQP  pPp', '       PQP    p ', '    p   P       ', '   pQp     p    ', '  pQWQp   pQp   ', '  PQWQP  pQWQp  ', '   PQP   PQWQP  ', '    P     PQP   ', '           P    ', ''],
    'caparazon_escoria': ['', '                ', '      kkkk      ', '    kkKKKKkk    ', '   kKKllKKKKk   ', '  kKKlLLKKlKKk  ', '  kKKKlKKlLlKk  ', ' kKlKKKKKKlKKKk ', ' kKLlKKlKKKKKKk ', ' kKKKKlLlKKlKKk ', ' kKKlKKlKKlLKKk ', '  kKKKKKKKKKKk  ', '   kkkKKKKkkk   ', '     kkkkkk     ', '                ', ''],
    'placa_termica': ['', '  dddddddddddd  ', ' dDEEDDDDDDDDed ', ' dEooDDDDDDooed ', ' dDooDEEEEDooed ', ' dDDDEmmmmeDDed ', ' dDDEmMLLMmeDed ', ' dDDEmLNNLmeDed ', ' dDDEmLNNLmeDed ', ' dDDEmMLLMmeDed ', ' dDDDEmmmmeDDed ', ' dDooDeeeeDooed ', ' dDooDDDDDDooed ', ' deeeeeeeeeeeed ', '  dddddddddddd  ', ''],
    'capsula_frio': ['', '      ssss      ', '     sSSSSs     ', '      oooo      ', '     iIIIIi     ', '    iIWwIIIi    ', '    iIwIIiIi    ', '    iIIiWIIi    ', '    iIiWwWIi    ', '    iIIiWIIi    ', '    iIIIIIIi    ', '    iiIIIIii    ', '     oooooo     ', '     sSSSSs     ', '      ssss      ', ''],
    'corazon_magma': ['', '    kkk  kkk    ', '   kKKKkkKKKk   ', '  kKlLKKKKlLKk  ', '  kKLNLKKLNNLk  ', ' kKlNNNLLNNNLKk ', ' kKLNWNNNNWNLKk ', ' kKKLNNWWNNLKKk ', '  kKlLNWWNLlKk  ', '  kKKKLNNLKKKk  ', '   kKKlLLlKKk   ', '    kKKllKKk    ', '     kKKKKk     ', '      kkkk      ', '                ', ''],
}


def build_objetos8():
    PALETA.clear()
    PALETA.update({c: iris(i * 0.83) for i, c in enumerate('0123456789abc')})
    save(dibujo([k.ljust(16) for k in ICONOS8['cristal_bismuto']]), 'cristal_bismuto', 'item'); objeto('cristal_bismuto')
    PALETA.clear()
    PALETA.update({'f': (255, 244, 140, 255), 'F': (246, 214, 62, 255), 'G': (214, 166, 30, 255), 'g': (232, 192, 46, 255), 'h': (150, 104, 18, 255), 'p': R(ROS, 3), 'P': R(ROS, 4), 'Q': R(DOR, 6), 'W': WHITE, 'k': R(NEGR, 1), 'K': R(NEGR, 4), 'l': R(LAVA, 3), 'L': R(LAVA, 4), 'N': R(LAVA, 6),
                   'd': R(DOR, 2), 'D': R(DOR, 5), 'E': R(DOR, 7), 'e': R(DOR, 3), 'o': R(STEEL, 9), 'm': R(NEGR, 3), 'M': R(NEGR, 5), 's': R(STEEL, 6), 'S': R(STEEL, 10), 'i': (70, 150, 200, 255), 'I': (138, 214, 246, 255), 'w': (214, 244, 255, 255)})
    for n, f in ICONOS8.items():
        if n != 'cristal_bismuto':
            save(dibujo([k.ljust(16) for k in f]), n, 'item'); objeto(n)
    # el lingote, con los colores del bismuto en diagonal
    im = np.array(Image.open(f'{px.OUT}/textures/item/lingote_titanio.png').convert('RGBA')).astype(float)
    for y in range(16):
        for x in range(16):
            if im[y, x, 3] and im[y, x, :3].sum() > 160:
                k = im[y, x, :3].mean() / 160; c = np.array(iris((x + y) * 0.55)[:3], float); im[y, x, :3] = np.clip(c * k * 0.9 + 26 * k, 0, 255)
    Image.fromarray(im.astype(np.uint8)).save(f'{px.OUT}/textures/item/lingote_bismuto.png'); objeto('lingote_bismuto')
    # el traje
    q = os.path.join(px.OUT, 'textures', 'models', 'armor')
    for i in (1, 2):
        dorar(Image.open(os.path.join(q, f'espacial_layer_{i}.png'))).save(os.path.join(q, f'espacial_termico_layer_{i}.png'))
    for n in ('casco_espacial', 'mochila_espacial', 'pantalones_espaciales', 'botas_espaciales'):
        dorar(Image.open(f'{px.OUT}/textures/item/{n}.png')).save(f'{px.OUT}/textures/item/{n}_termico.png')
        item_model(n + '_termico', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_espacio:item/{n}_termico'}})
        item_model(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_espacio:item/{n}'},
                       'overrides': [{'predicate': {'voltaje_espacio:blindado': v}, 'model': f'voltaje_espacio:item/{n}_{c}'} for v, c in ((0.4, 'blindado'), (0.9, 'termico'))]})
    for n in ('cangrejo_escoria', 'manta_nubes', 'colono_venus', 'coloso'):
        item_model(n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


def build_martillo():
    """El martillo volcánico, en tres dimensiones: una columna de basalto con el magma dentro y el mango forrado."""
    t = Tex(); v = celdas(8601, 5); g = Tex()
    for y in range(16):
        for x in range(16):
            d, i = v(x, y)
            if d < 0.8:
                c = R(LAVA, pinta(7, 5.4 - d * 2)); t.px(x, y, c); g.px(x, y, c)
            else:
                t.px(x, y, R(NEGR, pinta(6, 2.4 + h2(i, 2, 8601) * 2 + (h2(x, y, 8602) - 0.5))))
    save(t, 'martillo_piedra')
    M = dict(MV, p='martillo_piedra', mag='roca_cuarteada', ins='corazon_luz'); E = [pieza((7.2, -8, 7.2), (8.8, 16, 8.8), '#graf')]
    for y in range(-6, 4, 2):
        E.append(pieza((6.9, y, 6.9), (9.1, y + 1, 9.1), '#cuero'))
    E += [pieza((6.8, -9.4, 6.8), (9.2, -8, 9.2), '#laton'), pieza((6.6, 12, 6.6), (9.4, 14, 9.4), '#laton')]
    for g_ in (0, 45):
        for k0, k1 in ((4.4, 1.85), (1.85, 4.4)):
            E.append(pieza((-1, 19 - k1, 8 - k0), (17, 19 + k1, 8 + k0), '#p', rot=giro('x', g_, (8, 19, 8)) if g_ else None, east='#ins', west='#ins'))
        for x in (0.6, 13.4):
            for k0, k1 in ((4.8, 2), (2, 4.8)):
                E.append(pieza((x, 19 - k1, 8 - k0), (x + 2, 19 + k1, 8 + k0), '#laton', rot=giro('x', g_, (8, 19, 8)) if g_ else None))
    E.append(pieza((6, 18, 3.4), (10, 20, 12.6), '#ambar', brillo='todo'))
    modelo('martillo_volcanico', M, E)
    T = lambda r, d, s: {'rotation': r, 'translation': d, 'scale': [s] * 3}
    m = json.load(open(f'{px.OUT}/models/block/martillo_volcanico.json')); m['display'] = {'thirdperson_righthand': T([0, 90, 0], [0, 7, 1], 0.95), 'thirdperson_lefthand': T([0, 90, 0], [0, 7, 1], 0.95), 'firstperson_righthand': T([0, 68, 12], [1.6, 3.4, -2.2], 0.4), 'firstperson_lefthand': T([0, 68, 12], [1.6, 3.4, -2.2], 0.4),
        'ground': T([0, 0, 0], [0, 3, 0], 0.5), 'gui': T([20, 35, -40], [-2.4, -2.6, 0], 0.5), 'fixed': T([0, 180, -45], [-2, -2, 0], 0.55), 'head': T([0, 0, 0], [0, 14, 0], 1)}
    m['gui_light'] = 'front'; item_model('martillo_volcanico', m); os.remove(f'{px.OUT}/models/block/martillo_volcanico.json')


def montado(que):
    """El vehículo o la grúa enteros, para verlos y para su icono."""
    from iconos_vehiculos import colocar, rot_matrix
    D = 'voltaje_espacio:block/'
    if que == 'gondola':
        return [colocar(D + 'gondola', (8, -8, 8), (0, 0, 0)), colocar(D + 'gondola_cristal', (8, -8, 8), (0, 0, 0))]
    if que == 'globo':          # la lona, reducida a la mitad de lo que es en el juego
        return [colocar(D + 'globo_cesta', (8, -8, 8), (0, 0, 0))]
    if que == 'lona':
        return [colocar(D + ('globo_gajo' if i % 2 == 0 else 'globo_gajo_2'), (8, -8, 8), (0, 0, 0), rot_matrix('y', i * 45)) for i in range(8)]
    if que == 'grua':
        return [colocar(D + 'cabrestante_torre', (8, -16, -8), (0, 0, 0)), colocar(D + 'cabrestante_tambor', (8, 8, 8), (0, 16, 0), np.eye(3) * 0.667), colocar(D + 'cabrestante_polea', (8, 8, 8), (0, 41.6, 29), np.eye(3) * 0.667), colocar(D + 'cabrestante', (8, 0, 8), (0, 0, 0), np.eye(3) * 0.667)]


def icono_globo():
    """La lona y la cesta, cada una a su tamaño, juntas en 32x32."""
    from render import render
    def saca(m, esc, c, tam=900):
        im = render(m, tam, yaw=30, pitch=8, scale=esc, centro=c, bg=(0, 0, 0, 0)).convert('RGBA'); return im.crop(im.getchannel('A').point(lambda v: 255 if v > 60 else 0).getbbox())
    l, c = saca(montado('lona'), 14, (0, 20, 0)), saca(montado('globo'), 7, (0, 18, 0))
    w = Image.new('RGBA', (max(l.width, c.width), l.height + int(c.height * 0.8))); w.paste(c, ((w.width - c.width) // 2, w.height - c.height), c); w.paste(l, ((w.width - l.width) // 2, 0), l)
    k = 32 / max(w.size); w = w.resize((round(w.width * k), round(w.height * k)), Image.BOX); a = np.array(w); a[..., 3] = np.where(a[..., 3] > 110, 255, 0); w = Image.fromarray(a, 'RGBA')
    s = Image.new('RGBA', (32, 32)); s.paste(w, ((32 - w.width) // 2, (32 - w.height) // 2)); s.save(f'{px.OUT}/textures/item/globo_venusiano.png'); objeto('globo_venusiano')


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/'; im = Image.new('RGBA', (1800, 1750), (40, 44, 52, 255))
    T = lambda n, c='block': Image.open(f'{px.OUT}/textures/{c}/{n}.png').convert('RGBA')
    L = ('roca_venusiana', 'polvo_venusiano', 'roca_cuarteada', 'escarcha_metalica', 'ladrillos_venusianos', 'mena_bismuto', 'bloque_bismuto', 'casco_ciudad', 'suelo_ciudad', 'luz_ciudad', 'cristal_dorado', 'lona_globo')
    for i, n in enumerate(L):
        g = Image.new('RGBA', (48, 48)); t = T(n).crop((0, 0, 16, 16)); otra = T(n + '_1') if os.path.exists(f'{px.OUT}/textures/block/{n}_1.png') else t
        for x in range(3):
            for y in range(3):
                g.paste((otra if (x * 2 + y) % 4 == 1 else t).rotate(180 * ((x + y * 2) % 2) if i == 0 else 90 * ((x + y * 2) % 4) if i in (1, 3) else 0), (x * 16, y * 16))
        g = g.resize((144, 144), 0); im.paste(g, (i * 150, 4), g)
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    pon(montado('gondola'), 0, 160, 560, yaw=30, pitch=16, scale=9, centro=(0, 17, 0)); pon(montado('gondola')[:1], 520, 160, 420, yaw=200, pitch=40, scale=7, centro=(0, 17, 0))
    pon(montado('lona'), 940, 160, 460, yaw=20, pitch=6, scale=7, centro=(0, 20, 0)); pon(montado('globo'), 1380, 160, 420, yaw=30, pitch=20, scale=7, centro=(0, 17, 0))
    pon(montado('grua'), 0, 720, 600, yaw=60, pitch=14, scale=9, centro=(0, 24, 10)); pon(montado('grua'), 560, 720, 560, yaw=310, pitch=14, scale=8.4, centro=(0, 24, 10))
    pon([colocar(D + 'corazon_ciudad_objeto', (8, 0, 8), (0, 0, 0))], 1100, 620, 300, yaw=30, pitch=24, scale=9, centro=(0, 11, 0)); pon([colocar(D + 'corazon_nucleo', (8, 8, 8), (0, 0, 0)), colocar(D + 'corazon_aro', (8, 8, 8), (0, 0, 0))], 1400, 620, 300, yaw=30, pitch=24, scale=9, centro=(0, 0, 0))
    pon([colocar(D + 'condensador_nubes', (8, 0, 8), (0, 0, 0)), colocar(D + 'condensador_aspa', (8, 8, 8), (0, 8, 6.4))], 1100, 920, 300, yaw=25, pitch=28, scale=11, centro=(0, 7, 0)); pon([colocar(D + 'drusa_bismuto', (8, 0, 8), (0, 0, 0))], 1400, 920, 300, yaw=30, pitch=24, scale=13, centro=(0, 6, 0))
    pon([colocar(D + 'vejiga', (8, 0, 8), (0, 0, 0)), colocar(D + 'alga_aerea', (8, 0, 8), (0, -16, 0)), colocar(D + 'alga_aerea_punta', (8, 0, 8), (0, -32, 0))], 1500, 1220, 300, yaw=30, pitch=10, scale=6, centro=(0, -8, 0))
    p = json.load(open(f'{px.OUT}/models/item/martillo_volcanico.json')); pon([colocar(p, (8, 8, 8), (0, 0, 0))], 1150, 1220, 340, yaw=25, pitch=16, scale=8.6, centro=(0, 1, 0))
    for i, k in enumerate(list(ICONOS8) + ['lingote_bismuto', 'globo_venusiano', 'cabrestante', 'casco_espacial_termico', 'mochila_espacial_termico', 'pantalones_espaciales_termico', 'botas_espaciales_termico']):
        t = T(k, 'item').resize((128, 128), 0); im.paste(t, (10 + i % 8 * 138, 1340 + i // 8 * 140), t)
    im.save(salida)


if __name__ == '__main__':
    import sys
    build_mundo8(); build_jardin(); build_mats8(); build_gondola(); build_globo(); build_cabrestante(); build_corazon(); build_condensador(); build_objetos8(); build_martillo(); icono_globo(); icono_de(montado('grua'), 'cabrestante', 60, 14, 9, (0, 24, 10))
    if len(sys.argv) > 2:
        ver(sys.argv[2])

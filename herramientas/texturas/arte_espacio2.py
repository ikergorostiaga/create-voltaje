"""Texturas y modelos de Voltaje: Espacio (segunda parte): el cohete, el traje, los objetos, la bandera y las luces.
    python3 arte_espacio2.py
"""
from arte_espacio import *
from arte_items import outline


# ====================================================================== el cohete
def chapa(r, base, seed, junta=True):
    """Una plancha del fuselaje: remaches arriba y abajo y una junta fina."""
    t = metal(r, base, seed, vertical=True)
    if junta:
        t.hline(0, 15, 0, R(r, base + 2)); t.hline(0, 15, 13, R(r, base - 3))
        for x in range(1, 16, 3):
            t.px(x, 1, R(STEEL, 6)); t.px(x, 12, R(STEEL, 7))
        t.vline(0, 0, 13, R(r, base - 1)); t.vline(12, 0, 13, R(r, base - 2))
    return t


def cuadros():
    """El ajedrezado de los cohetes de prueba."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            blanco = (x // 6 + y // 7) % 2
            t.px(x, y, R(BLANCO, 8 - (h2(x, y, 1801) > 0.85)) if blanco else R(GRAPH, 3 + (h2(x, y, 1802) > 0.85)))
    return t


def logo():
    """Una plancha blanca con el rayo de Voltaje en un círculo rojo."""
    t = chapa(BLANCO, 8, 1803)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 5.7, y - 6.5)
            if d < 5.6:
                t.px(x, y, R(RED, 5 if d < 4.8 else 3))
    lightning(t, 4, 3, R(AMBER, 8), R(RED, 2))
    return t


def tobera():
    """La campana del motor: anillos de metal tostado por el fuego."""
    t = Tex()
    for y in range(16):
        k = 5 + (2 if y % 3 == 0 else -1 if y % 3 == 2 else 0)
        for x in range(16):
            t.px(x, y, R(COPPER if y > 10 else GRAPH, max(1, k - (3 if y > 10 else 0) + (h2(x, y, 1804) > 0.8))))
    return t


def fuego_dentro():
    t = Tex(fill=R(GRAPH, 0)); radial(t, 8, 8, 8, FIRE, 6, 2)
    return t


def escotilla():
    """La puerta: canto de goma, ventanuco redondo y manivela."""
    t = chapa(BLANCO, 8, 1805, junta=False)
    t.border(0, 0, 11, 15, R(RUBBER, 3), R(RUBBER, 2)); t.border(1, 1, 10, 14, R(BLANCO, 9), R(BLANCO, 5))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 5.5, y - 5.5)
            if d < 3.4:
                t.px(x, y, R(STEEL, 8) if d > 2.5 else R(GLASS, 4 + (y < 5)))
    t.hline(4, 7, 11, R(RED, 6)); t.px(5, 12, R(RED, 4)); t.px(6, 12, R(RED, 4))
    for x in range(12, 16):
        t.vline(x, 0, 15, R(BLANCO, 7))
    return t


def mandos():
    t = plancha(GRAPH, 3, 1806)
    t.rect(2, 2, 13, 13, R(GRAPH, 1))
    for i in range(18):
        x, y = 2 + int(h2(i, 1, 1807) * 11), 7 + int(h2(i, 2, 1807) * 7)
        t.px(x, y, R((GREEN, AMBER, CYAN, RED)[i % 4], 7))
    t.rect(3, 3, 7, 5, R(CYAN, 4)); t.hline(3, 7, 4, R(CYAN, 9)); t.rect(9, 3, 12, 5, R(GREEN, 3)); t.px(10, 4, R(GREEN, 8)); t.px(11, 3, R(GREEN, 8))
    return t


def cristal_cohete():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            t.px(x, y, (255, 240, 200, 120) if d in (5, 6) else (255, 235, 190, 90) if d == 8 else (120, 190, 225, 62))
    return t


def cristal_dentro():
    """Desde el asiento: el mismo tinte, sin los reflejos, para que no estorben."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, (150, 205, 235, 34) if (x + y) % 16 in (5, 6) else (120, 190, 225, 26))
    return t


COH = dict(MAT, chapa='cohete_blanco', roja='cohete_rojo', gris='cohete_gris', cuad='cohete_cuadros', logo='cohete_logo', tob='cohete_tobera', fuego='cohete_fuego', esc='cohete_escotilla',
           mandos='cohete_mandos', cuero='cohete_asiento', cristal='cohete_cristal', cristald='cohete_cristal_dentro', luzr='luz_roja', particle='cohete_blanco')
TAN = math.tan(math.pi / 8)


def anillo(r, y0, y1, tex, grueso=1.0, tapa=None, base=None, lados=None, v=0, sin=(), dentro='#gris'):
    """Un tubo de ocho planchas de pie, centrado en (8, 8). lados: {número de lado: textura}, contando desde el sur (0) hacia el este.
    sin: los lados que se quedan abiertos."""
    s = r * TAN + 0.04
    els = []
    # cada lado, como (caja, cara de fuera, si va girado 45 grados)
    caja = {'south': ((8 - s, y0, 8 + r - grueso), (8 + s, y1, 8 + r)), 'east': ((8 + r - grueso, y0, 8 - s), (8 + r, y1, 8 + s)),
            'north': ((8 - s, y0, 8 - r), (8 + s, y1, 8 - r + grueso)), 'west': ((8 - r, y0, 8 - s), (8 - r + grueso, y1, 8 + s))}
    for i in range(8):
        if i in sin:
            continue
        cara = ('south', 'east', 'north', 'west')[i // 2]
        rot = giro('y', 45, (8, 8, 8)) if i % 2 else None
        x = (lados or {}).get(i, tex)
        w, h = min(16, 2 * s), min(16 - v, y1 - y0)
        f, t = caja[cara]
        caras = {cara: fc(x, uv=[0, round(v, 2), round(w, 2), round(v + h, 2)]), OPP[cara]: fc(dentro, uv=[0, 0, round(w, 2), round(h, 2)])}
        for k, q in (('up', tapa), ('down', base)):
            if q:
                caras[k] = fc(q, uv=[0, 0, round(w, 2), 1])
        els.append(box([round(k, 3) for k in f], [round(k, 3) for k in t], caras, rot=rot))
    return els


def disco(r, y0, y1, tex, brillo=False):
    """Una tapa de ocho lados."""
    s = r * TAN
    els = []
    for i, g in enumerate((0, 45)):
        rot = giro('y', g, (8, 8, 8)) if g else None
        e = 0.005 * i
        for f, t in (((8 - r, y0 - e, 8 - s), (8 + r, y1 + e, 8 + s)), ((8 - s, y0 - e - 0.002, 8 - r), (8 + s, y1 + e + 0.002, 8 + r))):
            w, d = min(16, t[0] - f[0]), min(16, t[2] - f[2])
            els.append(box([round(k, 3) for k in f], [round(k, 3) for k in t], {k: fc(tex, uv=[round(8 - w / 2, 2), round(8 - d / 2, 2), round(8 + w / 2, 2), round(8 + d / 2, 2)], glow=brillo) for k in ('up', 'down')}, rot=rot))
    return els


def campana(x, z, r0, r1, y0, y1):
    """Una tobera: tres aros que se abren hacia abajo (cuadrados girados, que a ese tamaño parecen redondos)."""
    els = []
    n = 3
    for i in range(n):
        a, b = y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n
        r = r1 + (r0 - r1) * i / (n - 1)
        k = r * 0.92
        for g in (0, 45):
            rot = giro('y', g, (x, 8, z)) if g else None
            els.append(box([x - k, a, z - k], [x + k, b, z + k], {**{f: fc('#tob', uv=[0, 15 - 5 * i - 5 if i < 2 else 0, min(16, round(2 * k, 2)), 15 - 5 * i if i < 2 else 5]) for f in LADOS},
                                                                  'down': fc('#fuego', uv=[2, 2, 14, 14]), 'up': fc('#graf', uv=[0, 0, 8, 8])}, rot=rot))
    return els


def build_cohete():
    save(chapa(BLANCO, 8, 1800), 'cohete_blanco'); save(chapa(RED, 5, 1808), 'cohete_rojo'); save(metal(GRAPH, 5, 1809), 'cohete_gris'); save(cuadros(), 'cohete_cuadros'); save(logo(), 'cohete_logo')
    save(tobera(), 'cohete_tobera'); save(fuego_dentro(), 'cohete_fuego'); save(escotilla(), 'cohete_escotilla'); save(mandos(), 'cohete_mandos'); save(metal(ORO, 2, 1810), 'cohete_asiento'); save(cristal_cohete(), 'cohete_cristal'); save(cristal_dentro(), 'cohete_cristal_dentro')
    # los motores (de 0 a 20): cinco campanas debajo de una falda, con las tuberías de la gasolina
    els = campana(8, 8, 3.4, 6.2, 0, 8)
    for x in (2, 14):
        for z in (2, 14):
            els += campana(x, z, 1.8, 3.2, 1.2, 7)
    els += disco(14.4, 7.2, 8, '#gris') + anillo(15, 7.4, 11, '#roja', base='#roja', tapa='#roja', v=2) + anillo(14.2, 11, 13, '#gris', v=0) + anillo(15, 13, 20, '#cuad', tapa='#gris', base='#gris')
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        for f, t in (((7, 8.6, 22.6), (9, 19, 24)), ((7, 8.6, -8), (9, 19, -6.6))) if g else (((-8, 8.6, 7), (-6.6, 19, 9)), ((22.6, 8.6, 7), (24, 19, 9))):
            els.append(pieza(f, t, '#cobre', rot=rot))
    modelo('cohete_motores', COH, els)
    # el depósito (28 de alto; se pone dos veces): planchas blancas, con el rayo delante y detrás, dos conductos y un aro rojo
    els = anillo(15, 0, 14, '#chapa', lados={0: '#chapa'}) + anillo(15, 14, 28, '#chapa', lados={0: '#logo', 4: '#logo'}) + anillo(15.35, 0, 1.6, '#roja', tapa='#roja', base='#roja', v=3)
    for f, t in (((-7.9, 1.6, 6.4), (-6.9, 28, 7.8)), ((-7.9, 1.6, 8.2), (-6.9, 28, 9.6)), ((22.9, 1.6, 6.4), (23.9, 28, 7.8)), ((22.9, 1.6, 8.2), (23.9, 28, 9.6))):
        els.append(pieza(f, t, '#acero' if f[2] < 8 else '#cobre'))
    for y in (8, 21):
        els += [pieza((-8.1, y, 5.8), (-6.9, y + 1.4, 10.2), '#osc'), pieza((22.9, y, 5.8), (24.1, y + 1.4, 10.2), '#osc')]
    modelo('cohete_deposito', COH, els)
    # la cabina (de -8 a 32): abajo la escotilla y la escalerilla; en medio, la ventana corrida; dentro, los asientos y los mandos
    els = anillo(15.35, -8, -6.4, '#roja', tapa='#roja', base='#roja', v=3) + anillo(15, -6.4, 7, '#chapa', lados={0: '#esc'}, tapa='#gris') + disco(14.4, 0.6, 1.6, '#gris')
    els += anillo(15.3, 7, 8.4, '#gris', tapa='#acero', base='#acero') + anillo(15.3, 26, 27.4, '#gris', tapa='#acero', base='#acero') + anillo(15, 27.4, 30.6, '#chapa', base='#gris') + anillo(15.35, 30.6, 32, '#roja', tapa='#roja', base='#roja', v=3)
    # los montantes de la ventana, uno en cada esquina
    e = 15 * TAN
    for x, z in ((8 - e, 23), (8 + e, 23), (8 - e, -7), (8 + e, -7), (23, 8 - e), (23, 8 + e), (-7, 8 - e), (-7, 8 + e)):
        els.append(pieza((x - 0.8, 8.4, z - 0.8), (x + 0.8, 26, z + 0.8), '#acero'))
    els += disco(14.4, 27, 27.6, '#gris')
    for z in (8 + 5.3 - 4, 8 - 8 - 4):
        els += [pieza((3.6, 1.6, z + 0.6), (12.4, 4.6, z + 8), '#osc'), pieza((3.4, 4.6, z + 0.2), (12.6, 6, z + 8.4), '#cuero'), pieza((3.4, 6, z - 1), (12.6, 18, z + 0.6), '#cuero')]
    els += [pieza((-1, 1.6, 18.6), (17, 9, 21), '#osc', north=fc('#mandos', uv=[0, 0, 16, 8], glow=True)), pieza((-4, 8.4, 17.6), (20, 9.4, 21), '#mandos', up=fc('#mandos', uv=[0, 6, 16, 9], glow=True))]
    # la luz de la escotilla y una antena a cada lado
    els += [pieza((3, 5.4, 22.9), (4.2, 6.6, 23.6), '#luzr', brillo='todo')]
    for x in (-8.6, 24):
        els += [pieza((x, 27.6, 7.4), (x + 0.6, 29.4, 8.6), '#osc'), pieza((x + 0.1, 29.4, 7.8), (x + 0.5, 32, 8.2), '#acero')]
    modelo('cohete_cabina', COH, els)
    modelo('cohete_cristal', COH, [dict(e, faces={k: v for k, v in e['faces'].items() if k in LADOS}) for e in anillo(14.7, 8.4, 26, '#cristal', 0.3, dentro='#cristald')], rt='minecraft:translucent')
    # la punta: aros cada vez más estrechos, blanca abajo y roja arriba, con su aguja
    els = []
    n, alto = 9, 27
    for i in range(n):
        y0, y1 = alto * i / n, alto * (i + 1) / n
        r = 15 * math.sqrt(max(0.02, 1 - ((y0 + 0.6) / (alto + 1)) ** 2))
        els += anillo(round(r, 2), round(y0, 2), round(y1 + 0.01, 2), '#chapa' if i < 3 else '#roja', grueso=min(3.2, r), tapa='#chapa' if i < 3 else '#roja', v=2 if i % 2 else 6)
    els += disco(round(r - 0.2, 2), alto - 0.6, alto + 0.6, '#roja') + [pieza((7, 26, 7), (9, 29, 9), '#acero'), pieza((7.6, 29, 7.6), (8.4, 32, 8.4), '#acero'), pieza((7.3, 31.2, 7.3), (8.7, 32, 8.7), '#luzr', brillo='todo')]
    modelo('cohete_punta', COH, els)
    # una aleta: sale del cuerpo en z = 3 y crece hacia +z, con el canto de atrás más bajo
    els = []
    for z0, z1, y0, y1 in ((1.6, 6, 6, 30), (6, 9, 3.4, 26), (9, 12, 1.6, 21), (12, 15, 0.4, 16)):
        els.append(pieza((7.2, y0, z0), (8.8, y1, z1), '#roja'))
    els += [pieza((6.9, 0, 15), (9.1, 13, 17), '#chapa'), pieza((6.9, 28, 1.6), (9.1, 31, 4.4), '#chapa'), pieza((7.3, 13, 15.4), (8.7, 15, 16.6), '#luzr', brillo='todo')]
    els += [pieza((7, 23.6, 5.6), (9, 26.4, 8.4), '#chapa'), pieza((7, 18.4, 8.6), (9, 21.4, 11.4), '#chapa'), pieza((7, 13.6, 11.6), (9, 16.4, 14.6), '#chapa')]
    modelo('cohete_aleta', COH, els)
    # una pata: gira en (8, 22, 8) y baja hasta el pie, a 24 píxeles
    els = [pieza((6.4, 20.4, 6.4), (9.6, 23.6, 9.6), '#osc'), pieza((7, 6, 7), (9, 22, 9), '#acero'), pieza((7.4, -0.6, 7.4), (8.6, 6, 8.6), '#oro'), pieza((6.7, 5.4, 6.7), (9.3, 7, 9.3), '#osc'),
           pieza((5, -2.4, 5), (11, -0.6, 11), '#gris', rot=giro('x', 22.5, (8, -1.5, 8))), pieza((7.6, 12, 9), (8.4, 20, 9.8), '#cobre')]
    modelo('cohete_pata', COH, els)
    # el meteorito que cae: rocas encajadas unas en otras
    save(strip([meteorito(f) for f in range(8)]), 'meteorito_volando', anim={'frametime': 2, 'interpolate': True})
    M = {'m': 'meteorito_volando', 'particle': 'meteorito_volando'}
    modelo('meteorito_volando', M, [pieza((1.5, 2, 2.5), (14, 14, 13.5), '#m', brillo='todo'), pieza((3, 0, 4), (12.5, 16, 12), '#m', brillo='todo', off=(3, 2)), pieza((0, 4, 4.4), (16, 11.6, 11.6), '#m', brillo='todo', off=(1, 4)),
                                    pieza((4, 3.6, 0.4), (11.4, 12, 15.6), '#m', brillo='todo', off=(5, 1)), pieza((3, 3, 3), (13, 13, 13), '#m', rot=giro('y', 45, (8, 8, 8)), brillo='todo')])


# ====================================================================== el traje (128x64; lo lee TrajeModelo.java)
def traje_3d():
    t = Tex(128, 64)
    b = lambda k, x, y, s: R(BLANCO, k + (h2(x, y, s) > 0.86) - (h2(x, y, s + 1) > 0.9))

    def casco(cara, x, y, w, h):
        if cara == 'delante' and 1 <= x <= 6 and 1 <= y <= 6:
            return R(GRAPH, 2)
        if cara == 'arriba':
            return R(RED, 5) if 3 <= x <= 4 else b(8, x, y, 1)
        if cara == 'detras' and 2 <= x <= 5 and 3 <= y <= 5:
            return R(GRAPH, 4 if y == 4 else 6)
        if y == h - 1:
            return R(STEEL, 8)
        return b(8 if cara != 'abajo' else 5, x, y, 2)

    def visera(cara, x, y, w, h):
        if cara != 'delante':
            return R(ORO, 2)
        if x in (0, w - 1) or y in (0, h - 1):
            return R(STEEL, 7 if y == 0 else 5)
        # reflejo de la Tierra y una franja de luz
        return R(ORO, 6 if (x + y) in (4,) else 5 if (x + y) in (3, 5) else 4 - (y > 3))

    def oreja(cara, x, y, w, h):
        return R(CYAN, 9) if cara in ('oeste', 'este') and x == 1 and y in (1, 2) else R(STEEL, 6 if y else 8)

    def foco(cara, x, y, w, h):
        return R(CYAN, 11) if cara == 'delante' else R(GRAPH, 5)

    def cuerpo(cara, x, y, w, h):
        if cara in ('delante', 'detras'):
            if y in (0,):
                return R(STEEL, 7)
            if cara == 'delante' and y == 2 and x in (1, 2):
                return R(RED, 5)
            if cara == 'delante' and y == 2 and x in (5, 6):
                return R(BLUE, 6)
            if y == 9:
                return R(STEEL, 6)
        if cara in ('oeste', 'este') and x in (1, 2) and y > 1:
            return R(RED, 5 if x == 1 else 4)
        return b(7, x, y, 3) if y % 4 else b(6, x, y, 3)

    def cuello(cara, x, y, w, h):
        return R(STEEL, 9 if cara == 'arriba' else 7)

    def caja(cara, x, y, w, h):
        if cara == 'delante':
            return {(1, 1): R(GREEN, 8), (3, 1): R(RED, 7), (1, 2): R(CYAN, 9), (2, 2): R(CYAN, 7), (3, 2): R(CYAN, 9)}.get((x, y), R(GRAPH, 3 if 0 < x < w - 1 else 5))
        return R(GRAPH, 5)

    def mochila(cara, x, y, w, h):
        if cara == 'detras':
            if x in (0, w - 1) or y in (0, h - 1):
                return R(BLANCO, 5)
            return R(RED, 5) if y == 1 else b(7, x, y, 4)
        if cara in ('oeste', 'este') and y % 3 == 1 and x in (1, 2):
            return R(GRAPH, 4)
        return b(7 if cara != 'abajo' else 4, x, y, 4)

    def bombona(cara, x, y, w, h):
        if cara == 'arriba':
            return R(STEEL, 9)
        k = {0: 5, 1: 8, 2: 6}.get(x, 6)
        return R(STEEL, k + 1) if y in (0,) else R(AMBER, k - 1) if y in (2, 3) else R(CYAN, max(3, k - 1))

    def tubo(cara, x, y, w, h):
        return R(RUBBER, 5 if (x + y) % 2 else 3)

    def brazo(cara, x, y, w, h):
        if y >= 9:
            return R(GRAPH, 5 if y == 9 else 4 + (h2(x, y, 6) > 0.6))
        if y in (4, 5):
            return R(STEEL, 6 if y == 4 else 4)
        if y == 2 and cara != 'arriba':
            return R(RED, 5)
        return b(7, x, y, 5)

    def reloj(cara, x, y, w, h):
        return R(GREEN, 8) if cara == 'oeste' else R(GRAPH, 3)

    def bota(cara, x, y, w, h):
        return R(RED, 5) if y == 0 else R(STEEL, 6) if y == 2 else b(7, x, y, 7)

    def suela(cara, x, y, w, h):
        return R(GRAPH, 5 if cara == 'arriba' else 2 if (x % 2) else 4)

    caja_uv(t, 0, 0, 8, 8, 8, casco); caja_uv(t, 32, 0, 8, 6, 1, visera); caja_uv(t, 52, 0, 1, 4, 3, oreja); caja_uv(t, 60, 0, 3, 1, 3, foco)
    for y in range(6, 14):
        for x in range(60, 64):
            t.px(x, y, R(RED, 7) if y < 8 else R(STEEL, 8))
    caja_uv(t, 16, 16, 8, 12, 4, cuerpo); caja_uv(t, 72, 0, 10, 2, 6, cuello); caja_uv(t, 72, 8, 5, 4, 2, caja); caja_uv(t, 0, 34, 9, 11, 4, mochila); caja_uv(t, 28, 34, 3, 9, 2, bombona)
    caja_uv(t, 40, 34, 3, 2, 2, oreja); caja_uv(t, 72, 16, 1, 1, 7, tubo); caja_uv(t, 40, 16, 4, 12, 4, brazo); caja_uv(t, 52, 34, 1, 2, 3, reloj); caja_uv(t, 0, 16, 4, 6, 4, bota); caja_uv(t, 64, 34, 6, 2, 7, suela)
    return t


def pantalones_capa():
    t = Tex(64, 32)

    def cadera(cara, x, y, w, h):
        return None if y < 7 or cara == 'arriba' else R(STEEL, 7 if y == 7 else 5) if y < 9 else R(BLANCO, 7)

    def pierna(cara, x, y, w, h):
        if y in (5, 6):
            return R(STEEL, 6 if y == 5 else 4)
        if cara in ('oeste', 'este') and x == 1:
            return R(RED, 5)
        return R(BLANCO, 7 - (y % 4 == 3) + (h2(x, y, 8) > 0.88))

    caja_uv(t, 16, 16, 8, 12, 4, cadera); caja_uv(t, 0, 16, 4, 12, 4, pierna)
    return t


# ====================================================================== iconos
PALETA = {'w': R(BLANCO, 9), 'W': R(BLANCO, 8), 'g': R(BLANCO, 6), 'G': R(BLANCO, 4), 's': R(STEEL, 9), 'S': R(STEEL, 6), 'd': R(STEEL, 4), 'k': R(GRAPH, 3), 'K': R(GRAPH, 5), 'r': R(RED, 6), 'R': R(RED, 4),
          'o': R(ORO, 4), 'O': R(ORO, 5), 'y': R(ORO, 6), 'n': R(ORO, 2), 'c': R(CYAN, 9), 'C': R(CYAN, 7), 'x': R(CYAN, 5), 'b': R(BLUE, 6), 'B': R(BLUE, 8), 'a': R(AMBER, 7), 'e': R(GREEN, 7),
          't': R(TITANIO, 8), 'T': R(TITANIO, 6), 'u': R(TITANIO, 4), 'v': R(TITANIO, 9), 'm': hexc('#6b4a26'), 'M': hexc('#8a6234'), 'N': hexc('#4a3218')}


def dibujo(filas):
    t = Tex()
    for y, f in enumerate(filas):
        for x, c in enumerate(f):
            if c in PALETA:
                t.px(x, y, PALETA[c])
    return outline(t)


ICONOS = {
    'casco_espacial': ['', '     wwrrWW     ', '    wwwrRWWg    ', '   wwSSSSSSgg   ', '   wSnooooOSg   ', '   wSooooOySg   ', '  dwSoooOyOSgd  ', '  cwSooOyOoSgc  ', '  dwSoOyOooSgd  ', '   wSOyOoonSg   ', '   WwSSSSSSgG   ',
                       '    WWWgggGG    ', '    sSSSSSSd    ', '     ssSSdd     '],
    'mochila_espacial': ['', '   sS      sS   ', '   cCwwwwwwcC   ', '  sCxwrrrrgCxd  ', '  aawwWWWggaad  ', '  cCwWWWWggcCd  ', '  cCwWkkWggcCd  ', '  cCwWceWggcCd  ', '  cCwWrcWggcCd  ', '  cCwWWWWggcCd  ', '  cCwWWWgggcCd  ', '  cCwgggggGcCd  ',
                         '  xxGGGGGGGxxd  ', '   k  kk  k     '],
    'pantalones_espaciales': ['', '   sSSSSSSSSd   ', '   wwWWkkWWgG   ', '   wwWWWWWggG   ', '   rwWWWWWggR   ', '   rwWg  WggR   ', '   rwWg  WggR   ', '   sSSd  SSSd   ', '   sSSd  SSSd   ', '   rwWg  WggR   ', '   rwWg  WggR   ', '   rwWg  WggR   ', '   wwWg  WggG   ',
                              '   GGGG  GGGG   '],
    'botas_espaciales': ['', '', '', '  rrrr    rrrr  ', '  wwWg    wWgG  ', '  sSSd    sSSd  ', '  wwWg    wWgG  ', '  wwWg    wWgG  ', '  wwWgg   wWggG ', ' wwWWWgg wwWWggG', ' wwWWWgG wWWWgGG', ' KkKkKkK KkKkKkK', ' kkkkkkk kkkkkkk'],
    'bombona_oxigeno': ['      kk        ', '     ssSS       ', '    kksSkkk     ', '      sS  k     ', '     cCCx k     ', '    cCCCCx      ', '    cBCCCx      ', '    aaaaaa      ', '    aawwaa      ', '    cBCCCx      ', '    cBCCCx      ', '    cBCCCx      ',
                        '    cCCCxx      ', '    xxxxxx      ', '     SSSd       '],
    'titanio_bruto': ['', '', '      vtt       ', '    vttTTu      ', '   vtTTtTuu     ', '   tTuTTtTTu    ', '  vtTTTuTTvtu   ', '  tTtTuuTtTTuu  ', '  tTTTTTtTTuTu  ', '  uTuTTTTTuTTu  ', '   uTTtTuTTTu   ', '    uuTTTuuu    ', '      uuu       '],
    'lingote_titanio': ['', '', '', '         vvt    ', '      vvvttTu   ', '   vvvtttttTuu  ', '  vttttttTTTuu  ', '  vtttTTTTTuuu  ', '  tTTTTTTuuuu   ', '  tTTTTuuuu     ', '  uTuuuu        ', '   uu           '],
    'helio3': ['', '        qq      ', '       qqQ      ', '    q  qQQh     ', '   qQ  qQQh     ', '   qQh qQQh q   ', '   qQh qQHh qQ  ', '   QQh qQHh QQh ', '   QHh QQHh QHh ', '    HhhQQHh QHh ', '    HhHQHHhhHh  ', '     hHHHHhHHh  ', '      hhhhhhh   '],
    'pico_titanio': ['', '     vvtttt     ', '    vtTTTTTtt   ', '     uuu mMTTt  ', '         MmNuTt ', '        MmN  Tt ', '       MmN   Tu ', '      MmN    Tu ', '     MmN     uu ', '    MmN         ', '   MmN          ', '  MmN           ', ' MmN            ', '  N             '],
    'espada_titanio': ['', '            vvt ', '           vtTt ', '          vtTtu ', '         vtTtu  ', '        vtTtu   ', '       vtTtu    ', '  s   vtTtu     ', '  sS vtTtu      ', '   sStTtu       ', '    SStu        ', '   MmSSd        ', '  MmN  Sd       ', ' ksN            ', ' kk             '],
    'hacha_titanio': ['', '       vvt      ', '      vtTTtmM   ', '     vtTTTTmMm  ', '     tTTTTmMN   ', '     tTTTmMNu   ', '      uTmMNTu   ', '       mMN uu   ', '      mMN       ', '     mMN        ', '    mMN         ', '   mMN          ', '  mMN           ', '   N            '],
    'pala_titanio': ['', '          vvt   ', '         vtTTt  ', '        vtTTTu  ', '        tTTTTu  ', '        uTTTu   ', '        mMuu    ', '       mMN      ', '      mMN       ', '     mMN        ', '    mMN         ', '   mMN          ', '  mMN           ', '   N            '],
    'azada_titanio': ['', '      vvttt     ', '     vtTTTTmM   ', '      uuuTmMm   ', '         mMN    ', '        mMN     ', '       mMN      ', '      mMN       ', '     mMN        ', '    mMN         ', '   mMN          ', '  mMN           ', '   N            '],
}
PALETA.update({'q': R(TURQ, 8), 'Q': R(TURQ, 6), 'H': R(TURQ, 5), 'h': R(TURQ, 3)})
PALETA['q'] = R(TURQ, 9)


def tela():
    """La tela blanca (se tiñe con el color): pliegues finos, el dobladillo y el tejido."""
    t = Tex(48, 32)
    for y in range(32):
        for x in range(48):
            k = 228 + int(12 * math.sin(x * 0.5)) - (14 if y in (0, 31) or x == 47 else 0) - (8 if (x + y) % 2 else 0) - (22 if x < 2 else 0)
            t.px(x, y, (k, k, k, 255))
    return t


def tela_dibujo():
    """Encima de la tela: un aro blanco con el rayo de Voltaje y una luna."""
    t = Tex(48, 32)
    for y in range(32):
        for x in range(48):
            d = math.hypot(x - 23.5, y - 15.5)
            if d < 12:
                t.px(x, y, R(BLANCO, 8) if d > 10.4 else (22, 28, 44, 255))
            if d < 10.4 and h2(x, y, 1830) > 0.975:
                t.px(x, y, (220, 230, 255, 255))
    # la luna, detrás del rayo
    for y in range(32):
        for x in range(48):
            if math.hypot(x - 19.5, y - 17) < 5.6 and math.hypot(x - 23.5, y - 15.5) < 10.3:
                t.px(x, y, R(LUNA, 9 if math.hypot(x - 18, y - 15) < 4.6 else 7))
    for x, y in ((18, 15), (21, 19), (17, 19)):
        t.px(x, y, R(LUNA, 5)); t.px(x + 1, y, R(LUNA, 6))
    rayo = ['....yyy.', '...yyy..', '..yyy...', '.yyyyyy.', '...yyy..', '..yyy...', '.yyy....', '.yy.....', 'y.......']
    for y, f in enumerate(rayo):
        for x, c in enumerate(f):
            if c == 'y':
                for a in (0, 1):
                    t.px(20 + x + (x > 9), 8 + int(y * 1.6) + a, R(ORO, 6 if x < 4 else 5))
    return t


# ====================================================================== luces y cielo
def guardar_luz(a, nombre):
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(px.OUT, 'textures', 'luz', nombre + '.png'))


def luces():
    n = 128
    y, x = np.mgrid[0:n, 0:n]
    d = np.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
    g = np.clip(1 - d, 0, 1) ** 2.2
    a = np.zeros((n, n, 4)); a[..., :3] = (g * 255)[..., None]; a[..., 3] = g * 255
    guardar_luz(a, 'brillo')
    # el disco del sol, con el canto suave
    s = np.clip((1 - d) * 7, 0, 1)
    a[..., 0] = 255 * s; a[..., 1] = 252 * s; a[..., 2] = 238 * s; a[..., 3] = 255 * s
    guardar_luz(a, 'sol')
    # la atmósfera: un aro que se apaga hacia fuera (la Tierra tapa lo de dentro; su borde cae a 1 / 1,42)
    borde = 1 / 1.42
    h = np.where(d < borde * 0.93, 0, np.exp(-np.clip(d - borde, 0, 1) * 13)) * np.clip((1 - d) * 6, 0, 1)
    a[..., :3] = (h * 255)[..., None]; a[..., 3] = h * 255
    guardar_luz(a, 'atmosfera')
    # la llama: ancha arriba y en punta abajo, con vetas
    v = (y + 0.5) / n; u = (x + 0.5) / n * 2 - 1
    ancho = 0.62 * (1 - v) ** 0.55 * (1 + 0.5 * v) + 0.03
    k = np.clip(1 - (np.abs(u) / ancho) ** 2, 0, 1) ** 1.3 * np.clip((1 - v) * 1.35, 0, 1) * np.clip(v * 14, 0, 1)
    k *= 0.94 + 0.06 * np.sin(v * 46 + u * 5)
    a[..., :3] = (k * 255)[..., None]; a[..., 3] = k * 255
    guardar_luz(a, 'llama')
    # la burbuja: una red de hexágonos muy fina que se repite
    n = 64
    y, x = np.mgrid[0:n, 0:n].astype(float)
    p, q = x / n * 4, y / n * 4 / 1.0
    m = np.full((n, n), 9.0); m2 = np.full((n, n), 9.0)
    for i in range(-1, 6):
        for j in range(-1, 6):
            cx, cy = i + (0.5 if j % 2 else 0), j
            e = np.hypot(p - cx, q - cy)
            m2 = np.where(e < m, m, np.minimum(m2, e)); m = np.minimum(m, e)
    linea = np.exp(-((m2 - m) / 0.075) ** 2)
    k = 0.13 + 0.5 * linea
    a = np.zeros((n, n, 4)); a[..., :3] = (k * 255)[..., None]; a[..., 3] = 255
    guardar_luz(a, 'burbuja')


# Los continentes, a grandes rasgos: longitud y latitud de su costa
CONTINENTES = [
    # África
    [(-17, 15), (-16, 22), (-10, 30), (-6, 35), (10, 37), (12, 33), (20, 31), (32, 31), (37, 21), (43, 12), (51, 12), (42, 0), (40, -11), (35, -20), (32, -28), (25, -34), (18, -34), (13, -22), (12, -8), (9, 3), (4, 6), (-8, 4), (-14, 9)],
    # Europa y Asia
    [(-9, 37), (-9, 43), (-1, 44), (-4, 48), (3, 51), (8, 54), (10, 58), (5, 59), (6, 63), (15, 69), (28, 71), (40, 67), (55, 69), (70, 73), (100, 78), (140, 73), (180, 69), (178, 64), (163, 60), (157, 52), (155, 59), (142, 59), (136, 54), (141, 48), (130, 42), (128, 35), (125, 39), (118, 38), (122, 31), (115, 22), (108, 20), (109, 12), (104, 9), (100, 13), (103, 2), (98, 9), (97, 17), (90, 22), (80, 15), (78, 8), (73, 18), (67, 25), (57, 26), (50, 30), (56, 25), (59, 22), (52, 16), (44, 12), (39, 21), (35, 29), (36, 36), (27, 37), (26, 41), (22, 37), (19, 42), (13, 45), (18, 40), (16, 38), (9, 44), (3, 42), (0, 39)],
    # Norteamérica
    [(-168, 66), (-156, 71), (-128, 70), (-110, 68), (-95, 72), (-82, 68), (-94, 60), (-82, 55), (-78, 62), (-65, 59), (-56, 52), (-66, 49), (-65, 44), (-74, 40), (-76, 35), (-81, 31), (-80, 25), (-83, 29), (-90, 29), (-97, 27), (-97, 21), (-91, 18), (-87, 21), (-88, 15), (-83, 10), (-78, 8), (-86, 12), (-95, 16), (-106, 22), (-113, 31), (-110, 23), (-117, 33), (-124, 41), (-124, 48), (-135, 58), (-152, 60), (-164, 55), (-158, 58)],
    # Sudamérica
    [(-78, 8), (-72, 12), (-61, 10), (-50, 1), (-35, -6), (-39, -15), (-48, -27), (-58, -37), (-65, -42), (-68, -53), (-74, -50), (-73, -37), (-70, -18), (-81, -6), (-79, 1)],
    # Australia
    [(114, -22), (122, -18), (131, -12), (137, -12), (136, -16), (141, -17), (142, -11), (146, -19), (153, -26), (150, -37), (141, -38), (131, -32), (116, -35)],
    # Groenlandia, Madagascar, Gran Bretaña, Japón, Borneo, Sumatra, Nueva Guinea, Nueva Zelanda, Islandia
    [(-55, 60), (-44, 60), (-22, 70), (-18, 80), (-60, 82), (-68, 76), (-54, 70)], [(43, -25), (50, -15), (49, -12), (44, -17)], [(-5, 50), (1, 52), (-2, 58), (-6, 57)], [(131, 32), (140, 35), (142, 40), (145, 44), (140, 43), (137, 37)],
    [(109, 2), (117, 7), (118, 1), (115, -4), (110, -3)], [(95, 5), (106, -5), (102, -4)], [(131, -1), (142, -3), (150, -10), (140, -8)], [(173, -35), (178, -38), (168, -46), (172, -42)], [(-24, 65), (-14, 65), (-18, 63), (-22, 66)],
]


def tierra():
    """El mapa de la Tierra, de 512x256: mar, tierra según la latitud, hielo y nubes."""
    from PIL import ImageDraw, ImageFilter
    w, h = 512, 256
    m = Image.new('L', (w * 2, h * 2))
    dr = ImageDraw.Draw(m)
    for c in CONTINENTES:
        dr.polygon([((lon + 180) / 360 * w * 2, (90 - lat) / 180 * h * 2) for lon, lat in c], fill=255)
    r = np.random.default_rng(1969)

    def ruido(oct_, semilla):
        """Ruido suave que se repite de este a oeste."""
        out = np.zeros((h, w)); amp = 1
        q = np.random.default_rng(semilla)
        for o in oct_:
            g = q.random((max(2, h // o + 2), w // o))
            g = np.concatenate([g, g[:, :1]], 1)
            im = Image.fromarray((g * 255).astype(np.uint8)).resize((w + o, (g.shape[0]) * o), Image.BICUBIC)
            out += np.asarray(im, float)[:h, :w] / 255 * amp; amp *= 0.55
        return (out - out.min()) / (out.max() - out.min())

    base = np.asarray(m.filter(ImageFilter.GaussianBlur(3)).resize((w, h), Image.BILINEAR), float) / 255
    costa = base + (ruido((16, 8, 4), 1) - 0.5) * 0.5
    es = costa > 0.5
    lat = 90 - (np.arange(h)[:, None] + 0.5) / h * 180
    lat = np.broadcast_to(lat, (h, w)); alt = np.abs(lat)
    n1, n2 = ruido((32, 16, 8, 4), 2), ruido((8, 4, 2), 3)
    mar = np.stack([12 + 14 * n1, 44 + 34 * n1 + 40 * np.clip((base - 0.12) * 2.2, 0, 1) * ~es, 104 + 52 * n1 + 26 * np.clip((base - 0.12) * 2.2, 0, 1)], -1)
    verde, arena, tundra, selva = np.array([62, 104, 44.]), np.array([196, 166, 104.]), np.array([128, 124, 96.]), np.array([34, 84, 34.])
    seco = np.clip(1 - np.abs(alt - 23) / 13, 0, 1) * 1.3 * (n1 * 0.7 + 0.55)
    seco = np.clip(seco, 0, 1)[..., None]
    trop = np.clip(1 - alt / 14, 0, 1)[..., None]; frio = np.clip((alt - 52) / 14, 0, 1)[..., None]
    suelo = verde * (1 - trop) + selva * trop
    suelo = suelo * (1 - seco) + arena * seco
    suelo = suelo * (1 - frio) + tundra * frio
    suelo = suelo * (0.78 + 0.44 * n2)[..., None]
    c = np.where(es[..., None], suelo, mar)
    # el hielo de los polos y el de Groenlandia
    lon = np.broadcast_to((np.arange(w)[None] + 0.5) / w * 360 - 180, (h, w))
    hielo_ = (lat < -66 + 8 * n1) | (lat > 80 - 6 * n1) | (es & (lat > 61) & (lon > -62) & (lon < -18))
    c = np.where(hielo_[..., None], 226 + 26 * n2[..., None], c)
    # nubes: remolinos claros, más por el ecuador y las latitudes medias
    y, x = np.mgrid[0:h, 0:w]
    a = ruido((64, 32, 16, 8, 4), 4)
    dx = (18 * np.sin(y / 17.0) + 26 * (a - 0.5)).astype(int)
    nub = ruido((64, 32, 16, 8, 4, 2), 5)[y, (x + dx) % w]
    banda = 0.5 + 0.5 * np.cos(np.radians(lat) * 6)
    k = np.clip((nub - 0.66 + 0.12 * banda) * 4.2, 0, 0.92)[..., None]
    c = c * (1 - k) + 250 * k
    out = np.concatenate([c, np.full((h, w, 1), 255)], -1)
    guardar_luz(out, 'tierra')


def huella():
    """La suela marcada en el polvo: más oscura, con las rayas del dibujo y el canto claro."""
    t = Tex()
    forma = ['................', '......####......', '.....######.....', '.....######.....', '.....######.....', '.....######.....', '.....######.....', '......#####.....', '......####......', '......####......', '.....#####......', '.....#####......', '.....#####......',
             '......####......', '................', '................']
    for y, f in enumerate(forma):
        for x, c in enumerate(f):
            if c == '#':
                t.px(x, y, (58, 58, 62, 255) if y % 2 else (34, 34, 38, 255))
            elif c == '.' and y + 1 < 16 and x + 1 < 16 and (y > 0 and x > 0) and (forma[y - 1][x] == '#' or f[x - 1] == '#'):
                t.px(x, y, (196, 196, 198, 130))
    return t


def build_objetos():
    for n, f in ICONOS.items():
        save(dibujo([k.ljust(16) for k in f]), n, 'item')
        objeto(n, mano=n.endswith('titanio') and n not in ('lingote_titanio',) and '_' in n and n != 'bloque_titanio')
    p = os.path.join(px.OUT, 'textures', 'models', 'armor')
    traje_3d().img().save(os.path.join(p, 'espacial_layer_1.png')); pantalones_capa().img().save(os.path.join(p, 'espacial_layer_2.png'))
    tela().img().save(os.path.join(px.OUT, 'textures', 'entity', 'bandera.png')); tela_dibujo().img().save(os.path.join(px.OUT, 'textures', 'entity', 'bandera_dibujo.png'))
    huella().img().save(os.path.join(px.OUT, 'textures', 'particle', 'huella.png'))
    json.dump({'textures': ['voltaje_espacio:huella']}, open(os.path.join(px.OUT, 'particles', 'huella.json'), 'w'), indent=2)
    # el objeto de la bandera: el dibujo entero, con su palo
    t = Tex(32, 32)
    te, di = tela().img(), tela_dibujo().img()
    te.paste(di, (0, 0), di); m = np.array(te.resize((23, 15), Image.BOX))
    t.a[4:19, 8:31] = m
    t.rect(5, 2, 6, 30, R(STEEL, 9)); t.vline(7, 2, 30, R(STEEL, 6)); t.rect(5, 1, 7, 2, R(ORO, 5)); t.hline(7, 30, 3, R(STEEL, 8)); t.rect(3, 29, 9, 30, R(GRAPH, 5))
    save(outline(t), 'bandera', 'item'); objeto('bandera')


def cohete_montado(patas=0):
    """El cohete entero, para el icono y las pruebas: (modelo, giros, sitio, matriz)."""
    from iconos_vehiculos import colocar
    from render import rot_matrix
    D = 'voltaje_espacio:block/'
    m = [colocar(D + 'cohete_motores', (8, 0, 8), (0, 0, 0)), colocar(D + 'cohete_deposito', (8, 0, 8), (0, 20, 0)), colocar(D + 'cohete_deposito', (8, 0, 8), (0, 48, 0)),
         colocar(D + 'cohete_cabina', (8, -8, 8), (0, 76, 0)), colocar(D + 'cohete_cristal', (8, -8, 8), (0, 76, 0)), colocar(D + 'cohete_punta', (8, 0, 8), (0, 116, 0))]
    for i in range(4):
        m.append(colocar(D + 'cohete_aleta', (8, 0, -12), (0, 0, 0), rot_matrix('y', 45 + 90 * i)))
        a = rot_matrix('y', 90 * i)
        m.append(colocar(D + 'cohete_pata', (8, 22, 8), tuple(a @ np.array([0, 20, 14.5])), a @ rot_matrix('x', -35 - 145 * patas)))
    return m


def icono_cohete():
    from render import render
    im = render(cohete_montado(), 640, yaw=35, pitch=16, scale=4, centro=(0, 72, 0), bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').getbbox())
    # de lado a lado del icono, inclinado como un cohete que despega
    im = im.rotate(-32, expand=True, resample=Image.BICUBIC)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 120, 255, 0); im = Image.fromarray(a, 'RGBA'); im = im.crop(im.getchannel('A').getbbox())
    k = 32 / max(im.size); im = im.resize((round(im.width * k), round(im.height * k)), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 110, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (32, 32)); w.paste(im, ((32 - im.width) // 2, (32 - im.height) // 2))
    w.save(os.path.join(px.OUT, 'textures', 'item', 'cohete_lunar.png')); objeto('cohete_lunar')


if __name__ == '__main__':
    mats(); build_cohete(); build_objetos(); luces(); tierra(); icono_cohete()

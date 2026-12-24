"""Texturas y modelos de Voltaje: Espacio (cuarta parte, 0.4.0): el suelo de Marte y sus minerales, el cohete marciano con sus
propulsores, el cohete y la torre de carga, el traje blindado, las lunas de Marte y el polvo.      python3 arte_espacio4.py
"""
from arte_espacio3 import *

MARTE = ramp('#3f1a0e', '#562415', '#6d2f1b', '#843b22', '#9a4829', '#ae5631', '#c0663b', '#cf7747', '#dc8a57', '#e79f6b', '#f0b584', '#f7cba0')
OSCURA = ramp('#1a1010', '#261716', '#33201d', '#412925', '#50332d', '#603e36', '#714b41', '#83594d', '#96695b', '#a97b6b')
CLARA = ramp('#6a3a1f', '#81492a', '#985a36', '#ad6d44', '#c08154', '#d09566', '#dda97a', '#e8bd90', '#f1d0a8', '#f8e2c2')
WOLFRAMIO = ramp('#0f0f14', '#1a1b22', '#272932', '#363944', '#474b58', '#5b606f', '#737988', '#9096a4', '#b3b8c4', '#d8dce4', '#ffffff')
HEMATITES = ramp('#1a1418', '#33242e', '#54404e', '#7d6474', '#a88c9a', '#d0b8c2', '#f4e4e8')
OLIVINO = ramp('#14300a', '#214b0f', '#336d16', '#4b9220', '#6cb632', '#97d653', '#c6ee8a', '#eefdca')
ESPUMA = ramp('#4c2208', '#6b310c', '#8b4212', '#a95419', '#c46822', '#d97d30', '#e99446', '#f4ae66', '#fbca92')
FACING = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


# ====================================================================== el suelo de Marte
def mena_marte(r):
    """La roca roja con cristales de mineral y su sombra."""
    t = piedra(2010, MARTE, 5)
    for i, (cx, cy) in enumerate(((4, 3), (11, 2), (7, 8), (13, 9), (2, 12), (10, 13))):
        forma = (((0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (1, 2)), ((0, 0), (1, 0), (1, 1), (2, 1)), ((1, 0), (0, 1), (1, 1), (2, 1), (1, 2), (2, 2)))[i % 3]
        ox, oy = cx - 1, cy - 1
        for x, y in forma:
            t.px((ox + x + 1) % 16, (oy + y + 1) % 16, R(MARTE, 1))
        for k, (x, y) in enumerate(forma):
            t.px((ox + x) % 16, (oy + y) % 16, R(r, len(r) - 2 if k == 0 else len(r) - 3 if k < 3 else len(r) - 5))
        t.px((ox + forma[0][0]) % 16, (oy + forma[0][1]) % 16, R(r, len(r) - 1))
    return t


def arena(r, base, seed, rizos=False):
    """Arena fina; con rizos, la que ha peinado el viento."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 2, y // 2, seed) * 0.5 + h2(x, y, seed + 1) * 0.5
            k = base + (-1 if n < 0.26 else 1 if n > 0.74 else 0)
            if rizos:
                # tres ondas que cruzan el bloque y encajan con las de al lado
                f = ((y + 1.6 * math.sin((x + 2) * math.pi / 8)) % 5.334) / 5.334
                k += 1 if f < 0.25 else -1 if 0.6 < f < 0.85 else 0
            t.px(x, y, R(r, k))
    for i in range(5):
        x, y = int(h2(i, 3, seed) * 15), int(h2(i, 4, seed) * 15)
        t.px(x, y, R(r, base - 3)); t.px(x, (y - 1) % 16, R(r, base + 2))
    return t


def ladrillos_marte():
    t = Tex()
    for y in range(16):
        fila = y // 4
        for x in range(16):
            xx = (x + (4 if fila % 2 else 0)) % 16
            k = 6 + int(h2(xx // 8 + fila * 2, 1, 2031) * 2) + (h2(x, y, 2032) > 0.86) - (h2(x, y, 2033) > 0.9)
            if y % 4 == 3 or xx % 8 == 7:
                k = 2
            elif y % 4 == 0 or xx % 8 == 0:
                k += 1
            t.px(x, y, R(MARTE, k - 1))
    return t


def hielo_seco():
    """Blanco y mate, con placas partidas y polvo rojo en las grietas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            m = sorted((math.hypot((x - 16 * h2(i, 1, 2041) + 8) % 16 - 8, (y - 16 * h2(i, 2, 2041) + 8) % 16 - 8), i) for i in range(6))
            if m[1][0] - m[0][0] < 0.75:
                t.px(x, y, R(HIELO, 6) if h2(x, y, 2042) > 0.3 else R(MARTE, 9))
            else:
                k = 236 + int(14 * h2(m[0][1], 5, 2043)) - int(8 * h2(x, y, 2044))
                t.px(x, y, (k - 8, k, min(255, k + 5), 255))
    return t


def bloque_wolframio():
    t = plancha(WOLFRAMIO, 4, 2050)
    for y in range(3, 13):
        for x in range(3, 13):
            if (x + y) % 7 == 0:
                t.px(x, y, R(WOLFRAMIO, 7))
    return t


def escaleras_y_losa(de, sufijo):
    """Con los modelos del juego y los mismos giros que las lunares."""
    T = {k: V(de) for k in ('bottom', 'top', 'side')}
    esc, losa = 'escaleras_' + sufijo, 'losa_' + sufijo
    for suf, padre in (('', 'stairs'), ('_dentro', 'inner_stairs'), ('_fuera', 'outer_stairs')):
        model(esc + suf, {'parent': f'minecraft:block/{padre}', 'textures': T})
    d = open(f'{px.OUT}/blockstates/escaleras_ladrillos_lunares.json').read().replace('escaleras_ladrillos_lunares', esc)
    blockstate(esc, json.loads(d)); objeto(esc, esc)
    model(losa, {'parent': 'minecraft:block/slab', 'textures': T}); model(losa + '_arriba', {'parent': 'minecraft:block/slab_top', 'textures': T})
    blockstate(losa, {'variants': {'type=bottom': {'model': B(losa)}, 'type=top': {'model': B(losa + '_arriba')}, 'type=double': {'model': B(de)}}}); objeto(losa, losa)


def build_marte():
    suelo_variado('arena_marciana', arena(MARTE, 7, 2001), arena(MARTE, 7, 2003, True))
    suelo_variado('arena_marciana_oscura', arena(OSCURA, 4, 2002), arena(OSCURA, 4, 2004, True))
    for n, r, b, s in (('roca_marciana', MARTE, 5, 2010), ('roca_marciana_clara', CLARA, 5, 2011), ('roca_marciana_oscura', OSCURA, 4, 2012)):
        save(piedra(s, r, b), n); cubo_entero(n, True)
    save(ladrillos_marte(), 'ladrillos_marcianos'); cubo_entero('ladrillos_marcianos'); escaleras_y_losa('ladrillos_marcianos', 'ladrillos_marcianos')
    save(hielo_seco(), 'hielo_seco'); cubo_entero('hielo_seco', True)
    for n, r in (('mena_hematites', HEMATITES), ('mena_wolframio', WOLFRAMIO), ('mena_olivino', OLIVINO)):
        save(mena_marte(r), n); cubo_entero(n)
    save(bloque_wolframio(), 'bloque_wolframio'); cubo_entero('bloque_wolframio')


# ====================================================================== el cohete marciano
def espuma(cual=''):
    """El aislante naranja del depósito: costillas verticales y manchas de sol. Con el planeta, o con la banda blanca."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 4 + (1 if x % 4 == 1 else -1 if x % 4 == 3 else 0) + (h2(x // 2, y // 3, 2101) > 0.72) - (h2(x // 3, y // 2, 2102) > 0.8)
            t.px(x, y, R(ESPUMA, k))
    if cual == 'junta':
        t.rect(0, 0, 15, 3, R(BLANCO, 8)); t.hline(0, 15, 0, R(BLANCO, 9)); t.hline(0, 15, 3, R(BLANCO, 5)); t.hline(0, 15, 4, R(ESPUMA, 1))
        for x in range(1, 16, 3):
            t.px(x, 2, R(STEEL, 5))
    elif cual == 'logo':
        # el planeta rojo con la órbita, sobre un disco oscuro
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 7.4:
                    t.px(x, y, R(BLANCO, 8) if d > 6.4 else (20, 24, 40, 255))
                if d < 3.7:
                    t.px(x, y, R(MARTE, 8 - int(d + (x + y - 15) * 0.35) if d > 1 else 9))
                e = (x - 7.5) * 0.9 + (y - 7.5) * 0.44, (x - 7.5) * -0.44 + (y - 7.5) * 0.9
                if abs(math.hypot(e[0] / 5.9, e[1] / 1.9) - 1) < 0.16 and not (d < 3.7 and e[1] < 0):
                    t.px(x, y, R(ORO, 6))
        t.px(3, 4, WHITE); t.px(11, 3, WHITE); t.px(12, 11, WHITE)
    return t


def losetas():
    """Las losetas negras que aguantan el calor de la bajada."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            xx = (x + (2 if (y // 4) % 2 else 0)) % 4
            k = 3 + (h2((x + (2 if (y // 4) % 2 else 0)) // 4, y // 4, 2111) > 0.6) + (h2(x, y, 2112) > 0.9)
            t.px(x, y, R(GRAPH, 1 if y % 4 == 3 or xx == 3 else k + (1 if y % 4 == 0 else 0)))
    return t


def compuerta_bodega():
    t = chapa(BLANCO, 8, 2121, junta=False)
    t.border(1, 1, 14, 14, R(GRAPH, 4), R(GRAPH, 3)); t.border(2, 2, 13, 13, R(BLANCO, 9), R(BLANCO, 5))
    t.vline(7, 2, 13, R(GRAPH, 4)); t.vline(8, 2, 13, R(BLANCO, 9))
    for y in (4, 10):
        t.rect(5, y, 6, y + 1, R(NARANJA, 4)); t.rect(9, y, 10, y + 1, R(NARANJA, 4))
    return t


def banda_booster():
    """El cuerpo de los propulsores: blanco, con las juntas de cada segmento."""
    t = metal(BLANCO, 8, 2131, vertical=True)
    t.hline(0, 15, 0, R(BLANCO, 9)); t.hline(0, 15, 14, R(BLANCO, 4)); t.hline(0, 15, 15, R(GRAPH, 5))
    for x in range(1, 16, 4):
        t.px(x, 14, R(STEEL, 8))
    return t


MCO = dict(COH, esp='marte_espuma', espj='marte_espuma_junta', espl='marte_espuma_logo', neg='marte_losetas', bod='marte_bodega', seg='marte_segmento', nar='naranja', solar='rover_solar', particle='cohete_blanco')
RM = 22


def build_cohete_marciano():
    for n, t in (('espuma', espuma()), ('espuma_junta', espuma('junta')), ('espuma_logo', espuma('logo')), ('losetas', losetas()), ('bodega', compuerta_bodega()), ('segmento', banda_booster())):
        save(t, 'marte_' + n)
    # los motores (24 de alto): cuatro campanas grandes y la falda, con las tuberías
    els = []
    for x in (-1, 17):
        for z in (-1, 17):
            els += campana(x, z, 3.2, 6.4, 0, 10)
    els += disco(RM - 0.8, 8.6, 9.6, '#gris') + anillo(RM, 9, 13, '#nar', base='#nar', tapa='#nar', v=2) + anillo(RM - 0.9, 13, 15, '#gris') + anillo(RM, 15, 24, '#chapa', base='#gris', tapa='#gris', lados={i: '#neg' for i in (1, 3, 5, 7)})
    for x in (-13, 26):
        els.append(pieza((x, 10, 3), (x + 3, 22, 6), '#cobre')); els.append(pieza((x, 10, 10), (x + 3, 22, 13), '#cobre'))
    modelo('marte_motores', MCO, els)
    # el depósito (28 de alto; se pone tres veces, el del medio con el planeta)
    for n, lados in (('marte_deposito', None), ('marte_deposito_logo', {0: '#espl', 4: '#espl'})):
        els = anillo(RM, 0, 14, '#esp', lados=lados and {0: '#esp', 4: '#esp'}) + anillo(RM, 14, 28, '#esp', lados=lados, v=1 if not lados else 0) + anillo(RM + 0.35, 0, 1.8, '#espj', tapa='#espj', base='#espj', v=0)
        # el conducto de la gasolina, por delante y por detrás, con sus abrazaderas
        for z0, z1 in ((29.6, 31.6), (-15.6, -13.6)):
            els += [pieza((-1.4, 0, z0), (0.6, 28, z1), '#chapa'), pieza((15.4, 0, z0), (17.4, 28, z1), '#acero')]
            for y in (7, 21):
                els += [pieza((-2, y, z0 - 0.4), (1.2, y + 1.6, z1 + 0.4), '#osc'), pieza((14.8, y, z0 - 0.4), (18, y + 1.6, z1 + 0.4), '#osc')]
        modelo(n, MCO, els)
    # la bodega (24 de alto): dos compuertas, los paneles solares plegados y radiadores
    els = anillo(RM + 0.35, 0, 1.8, '#nar', tapa='#nar', base='#nar', v=3) + anillo(RM, 1.8, 21, '#chapa', lados={0: '#bod', 4: '#bod', 2: '#solar', 6: '#solar'}) + anillo(RM + 0.35, 21, 24, '#cuad', tapa='#gris', base='#gris')
    for x in (-14.6, 30.0):
        els += [pieza((x, 3.6, 0.4), (x + 0.6, 19.4, 1.2), '#acero'), pieza((x, 3.6, 14.8), (x + 0.6, 19.4, 15.6), '#acero')]
    for z in (30.1, -15.1):
        els.append(pieza((7.2, 9, z), (8.8, 12, z + 1), '#osc'))
    for g in (45, -45):
        for z in (30, -15):
            els.append(pieza((5.6, 5, z), (10.4, 17, z + 1), '#osc', rot=giro('y', g, (8, 8, 8))))
    modelo('marte_bodega', MCO, els)
    # la cabina (de -8 a 32): media vuelta de losetas, la ventana corrida y cuatro asientos
    neg = {3: '#neg', 4: '#neg', 5: '#neg'}
    els = anillo(RM + 0.35, -8, -6.2, '#nar', tapa='#nar', base='#nar', v=3) + anillo(RM, -6.2, 8, '#chapa', lados={**neg, 0: '#esc'}, tapa='#gris') + disco(RM - 0.8, 0.6, 1.6, '#gris')
    els += anillo(RM + 0.3, 8, 9.4, '#gris', tapa='#acero', base='#acero') + anillo(RM + 0.3, 25, 26.4, '#gris', tapa='#acero', base='#acero') + anillo(RM, 26.4, 30.4, '#chapa', lados=neg, base='#gris') + anillo(RM + 0.35, 30.4, 32, '#nar', tapa='#nar', base='#nar', v=3)
    e, k = RM * TAN, RM
    for x, z in ((8 - e, 8 + k), (8 + e, 8 + k), (8 - e, 8 - k), (8 + e, 8 - k), (8 + k, 8 - e), (8 + k, 8 + e), (8 - k, 8 - e), (8 - k, 8 + e)):
        els.append(pieza((x - 0.9, 9.4, z - 0.9), (x + 0.9, 25, z + 0.9), '#acero'))
    els += disco(RM - 0.8, 26, 26.6, '#gris')
    for sx in (-6.8, 6.8):
        for sz in (8, -8.8):
            x, z = 8 + sx, 8 + sz
            els += [pieza((x - 3.8, 1.6, z - 3.4), (x + 3.8, 4.6, z + 3.4), '#osc'), pieza((x - 4.2, 4.6, z - 3.6), (x + 4.2, 6, z + 3.6), '#cuero'), pieza((x - 4.2, 6, z - 5), (x + 4.2, 17.6, z - 3.6), '#cuero'),
                    pieza((x - 2.6, 17.6, z - 5), (x + 2.6, 20.4, z - 3.8), '#cuero')]
    els += [pieza((-3, 1.6, 24.6), (19, 8.6, 28), '#osc', north=fc('#mandos', uv=[0, 0, 16, 6], glow=True)), pieza((-5, 8.2, 23), (21, 9.3, 28), '#mandos', up=fc('#mandos', uv=[0, 6, 16, 9], glow=True)),
            pieza((3, 9.3, 26.4), (13, 14, 27), '#osc', north=fc('#mandos', uv=[2, 1, 13, 6], glow=True))]
    els += [pieza((1.6, 4.4, 29.9), (3, 5.8, 30.7), '#luzr', brillo='todo')]
    for x in (-15.6, 30.6):
        els += [pieza((x, 27, 7), (x + 1, 29.4, 9), '#osc'), pieza((x + 0.3, 29.4, 7.8), (x + 0.7, 32, 8.2), '#acero')]
    modelo('marte_cabina', MCO, els)
    modelo('marte_cristal', MCO, [dict(e, faces={k: v for k, v in e['faces'].items() if k in LADOS}) for e in anillo(RM - 0.3, 9.4, 25, '#cristal', 0.3, dentro='#cristald')], rt='minecraft:translucent')
    # la punta (44 de alto, de -16 a 28), con la aguja
    els = []
    n, alto = 11, 42
    for i in range(n):
        y0, y1 = alto * i / n, alto * (i + 1) / n
        r = RM * math.sqrt(max(0.02, 1 - ((y0 + 0.6) / (alto + 1.5)) ** 2))
        m = '#nar' if i >= 8 else '#chapa'
        els += anillo(round(r, 2), round(y0 - 16, 2), round(y1 - 15.99, 2), m, grueso=min(3.6, r), tapa=m, v=2 if i % 2 else 6, lados={j: '#neg' for j in (3, 4, 5)} if i < 8 else None)
    els += disco(round(r - 0.2, 2), 25.4, 26.6, '#nar') + [pieza((6.8, 25, 6.8), (9.2, 28.4, 9.2), '#acero'), pieza((7.6, 28.4, 7.6), (8.4, 32, 8.4), '#acero'), pieza((7.2, 31, 7.2), (8.8, 32, 8.8), '#luzr', brillo='todo')]
    modelo('marte_punta', MCO, els)
    # una pata: gira en (8, 28, 8) y baja 32 píxeles, con su amortiguador
    els = [pieza((5.8, 26, 5.8), (10.2, 30.4, 10.2), '#osc'), pieza((6.4, 8, 6.4), (9.6, 28, 9.6), '#chapa'), pieza((6, 7, 6), (10, 9.4, 10), '#nar'), pieza((7, -1.4, 7), (9, 7, 9), '#oro'),
           pieza((3.6, -4, 3.6), (12.4, -1.4, 12.4), '#gris', rot=giro('x', 22.5, (8, -2.4, 8))), pieza((7.4, 12, 9.6), (8.6, 25, 11), '#cobre'), pieza((6.8, 24, 9.4), (9.2, 26, 11.4), '#osc'), pieza((6.8, 11, 9.4), (9.2, 13, 11.4), '#osc')]
    modelo('marte_pata', MCO, els)
    # una aleta: sale en z = 3 y crece hacia +z
    els = []
    for z0, z1, y0, y1 in ((1.6, 5, 4, 30), (5, 8, 2, 25), (8, 11, 0.6, 19), (11, 14, 0, 13)):
        els.append(pieza((7, y0, z0), (9, y1, z1), '#neg'))
    els += [pieza((6.7, -0.4, 14), (9.3, 11, 16), '#nar'), pieza((6.7, 27.6, 1.6), (9.3, 31, 4.6), '#nar')]
    modelo('marte_aleta', MCO, els)
    # los propulsores de los lados: base (26), segmento (28, tres veces) y punta (26)
    rb = 9
    els = campana(8, 8, 3.2, 7, 0, 9) + disco(rb, 8, 9, '#gris') + anillo(rb + 1.4, 8.4, 12, '#gris', base='#gris', tapa='#gris', grueso=2) + anillo(rb + 0.7, 12, 15, '#nar', base='#nar', tapa='#nar', grueso=1.6, v=2) + anillo(rb, 15, 26, '#cuad', grueso=1)
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        els += [pieza((7.3, 1.6, 8 + rb), (8.7, 12, 8 + rb + 2.6), '#acero', rot=rot), pieza((7.3, 1.6, 8 - rb - 2.6), (8.7, 12, 8 - rb), '#acero', rot=rot)]
    modelo('marte_propulsor_base', MCO, els)
    modelo('marte_propulsor', MCO, anillo(rb, 0, 14, '#seg') + anillo(rb, 14, 28, '#seg') + [pieza((7, 0, 8 + rb - 0.2), (9, 28, 8 + rb + 0.7), '#gris'), pieza((7, 0, 8 - rb - 0.7), (9, 28, 8 - rb + 0.2), '#gris')])
    els = anillo(rb + 0.4, 0, 2, '#gris', tapa='#gris', base='#gris') + anillo(rb, 2, 6, '#chapa', v=3)
    for i in range(7):
        r = rb * math.sqrt(max(0.03, 1 - ((i + 0.3) / 7.2) ** 2))
        m = '#nar' if i >= 4 else '#chapa'
        els += anillo(round(r, 2), round(6 + i * 2.8, 2), round(6.01 + (i + 1) * 2.8, 2), m, grueso=min(2.4, r), tapa=m, v=4)
    els += disco(round(r, 2), 25.2, 25.8, '#nar') + [pieza((7.4, 25.6, 7.4), (8.6, 28, 8.6), '#acero')]
    modelo('marte_propulsor_punta', MCO, els)
    # el anclaje, hacia -x: dos tirantes y el brazo
    modelo('marte_anclaje', MCO, [pieza((-5.2, 6.4, 3), (0.4, 9.6, 5), '#osc'), pieza((-5.2, 6.4, 11), (0.4, 9.6, 13), '#osc'), pieza((-4, 7.2, 5), (-1.6, 8.8, 11), '#acero'), pieza((-0.4, 5.6, 2.4), (1, 10.4, 13.6), '#gris')])


# ====================================================================== el cohete de carga
def carga_puerta():
    """Una persiana con el canto de rayas amarillas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BLANCO, 8 if y % 3 == 0 else 6 if y % 3 == 1 else 4))
            if x < 2 or y < 2 or y > 13:
                t.px(x, y, R(HAZ, 5) if (x + y) % 6 < 3 else R(GRAPH, 2))
    t.rect(6, 11, 9, 12, R(GRAPH, 2)); t.hline(6, 9, 11, R(STEEL, 9))
    return t


def carga_logo():
    """Una caja con una flecha, en amarillo, sobre la chapa gris."""
    t = metal(STEEL, 7, 2201)
    t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 15, R(STEEL, 4))
    for y, f in enumerate(['....##....', '...####...', '..######..', '....##....', '....##....', '#...##...#', '#...##...#', '#........#', '##########']):
        for x, c in enumerate(f):
            if c == '#':
                t.px(1 + x, 3 + y, R(AMBER, 6)); t.px(2 + x, 4 + y, R(GRAPH, 2)) if t.a[4 + y, 2 + x, 0] > 90 and not (t.a[4 + y, 2 + x, 0] > 200) else None
    return t


def rejilla():
    """La aleta de rejilla, con agujeros de verdad."""
    t = Tex(fill=(0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                t.px(x, y, R(WOLFRAMIO, 6))
            elif (x + y) % 5 == 0 or (x - y) % 5 == 0:
                t.px(x, y, R(WOLFRAMIO, 5 if (x + y) % 5 == 0 else 4))
    return t


CAR = dict(COH, puerta='carga_puerta', logo='carga_logo', gris2='carga_chapa', franja='franja_aviso', rej='carga_rejilla', am='carga_amarillo', luza='luz_ambar', particle='carga_chapa')
RC = 14


def build_cohete_carga():
    save(carga_puerta(), 'carga_puerta'); save(carga_logo(), 'carga_logo'); save(chapa(STEEL, 7, 2202), 'carga_chapa'); save(rejilla(), 'carga_rejilla'); save(metal(AMBER, 6, 2203), 'carga_amarillo')
    # el motor (20): una campana grande y la falda de rayas
    els = campana(8, 8, 4, 8, 0, 9) + disco(RC - 0.6, 7.8, 8.8, '#gris') + anillo(RC, 8, 12, '#franja', base='#gris', tapa='#gris', v=1) + anillo(RC - 0.8, 12, 14, '#gris') + anillo(RC, 14, 20, '#gris2', base='#gris', tapa='#gris')
    for x in (-7.6, 21.6):
        els.append(pieza((x, 9, 6.6), (x + 2, 18.6, 9.4), '#cobre'))
    modelo('carga_motor', CAR, els)
    # la bodega (32): una persiana a cada lado y vigas en las esquinas
    els = anillo(RC, 0, 3, '#am', tapa='#am', base='#am', v=4) + anillo(RC, 29, 32, '#am', tapa='#am', base='#am', v=4)
    for y0, y1 in ((3, 16), (16, 29)):
        els += anillo(RC - 0.4, y0, y1, '#gris2', lados={i: '#puerta' for i in (0, 2, 4, 6)})
    e = RC * TAN
    for x, z in ((8 - e, 8 + RC), (8 + e, 8 + RC), (8 - e, 8 - RC), (8 + e, 8 - RC), (8 + RC, 8 - e), (8 + RC, 8 + e), (8 - RC, 8 - e), (8 - RC, 8 + e)):
        els.append(pieza((round(x - 0.8, 2), 3, round(z - 0.8, 2)), (round(x + 0.8, 2), 29, round(z + 0.8, 2)), '#am'))
    modelo('carga_bodega', CAR, els)
    # el piloto automático (24): chapa con el dibujo, antenas y cámaras
    els = anillo(RC, 0, 13, '#gris2', lados={0: '#logo', 4: '#logo', 2: '#logo', 6: '#logo'}) + anillo(RC - 0.8, 13, 15, '#gris') + anillo(RC, 15, 24, '#cuad', base='#gris', tapa='#gris')
    for g in (45, -45):
        rot = giro('y', g, (8, 8, 8))
        for z in (8 + RC, 8 - RC - 1.4):
            els += [pieza((6, 4, z), (10, 8, z + 1.4), '#osc', rot=rot), pieza((7.2, 5.2, z + (1.3 if z > 8 else -0.3)), (8.8, 6.8, z + (1.7 if z > 8 else 0.1)), '#luza', rot=rot, brillo='todo')]
    modelo('carga_piloto', CAR, els)
    # la punta (30)
    els = []
    n, alto = 8, 26
    for i in range(n):
        y0, y1 = alto * i / n, alto * (i + 1) / n
        r = RC * math.sqrt(max(0.02, 1 - ((y0 + 0.5) / (alto + 0.8)) ** 2))
        m = '#am' if i in (2, 3) or i > 6 else '#gris2'
        els += anillo(round(r, 2), round(y0, 2), round(y1 + 0.01, 2), m, grueso=min(3, r), tapa=m, v=3)
    els += disco(round(r - 0.2, 2), 25.4, 26.4, '#am') + [pieza((7.5, 26, 7.5), (8.5, 30, 8.5), '#acero'), pieza((7, 29, 7), (9, 30.6, 9), '#luza', brillo='todo'), pieza((11, 18, 7.6), (11.8, 27, 8.4), '#acero')]
    modelo('carga_punta', CAR, els)
    # una aleta de rejilla: gira en (8, 8, 8) y crece hacia +z
    els = [pieza((6.6, 7, 7), (9.4, 9, 10), '#osc'), box((2, 7.5, 10), (14, 7.51, 22), {f: fc('#rej', uv=[0, 0, 16, 16]) for f in ('up', 'down')}), box((2, 8.5, 10), (14, 8.51, 22), {f: fc('#rej', uv=[0, 0, 16, 16]) for f in ('up', 'down')})]
    els += [pieza((1.6, 7.2, 9.6), (2.4, 8.8, 22.4), '#osc'), pieza((13.6, 7.2, 9.6), (14.4, 8.8, 22.4), '#osc'), pieza((2.4, 7.2, 9.6), (13.6, 8.8, 10.4), '#osc'), pieza((2.4, 7.2, 21.6), (13.6, 8.8, 22.4), '#osc')]
    modelo('carga_aleta', CAR, els)


# ====================================================================== la torre de carga (de frente, al norte, queda la plataforma)
def torre_lado():
    """El costado de la base: la boca por la que entran y salen los objetos."""
    t = plancha(STEEL, 6, 2301)
    t.rect(3, 3, 12, 12, R(GRAPH, 2)); t.border(3, 3, 12, 12, R(HAZ, 4), R(HAZ, 2))
    for y in range(5, 12):
        for x in range(5, 11):
            t.px(x, y, R(RUBBER, 2 + (y % 3 == 0) * 3))
    for x in range(3, 13):
        if (x // 2) % 2:
            t.px(x, 3, R(GRAPH, 2)); t.px(x, 12, R(GRAPH, 2))
    return t


def torre_pantalla(brillo=False):
    """La pantalla: un cohete, las barras de lo que lleva y los pilotos."""
    t = Tex(fill=(0, 0, 0, 0)) if brillo else plancha(STEEL, 6, 2302)
    if not brillo:
        t.rect(2, 2, 13, 13, R(GRAPH, 2)); t.border(2, 2, 13, 13, R(GRAPH, 5), R(GRAPH, 1))
    t.rect(3, 3, 12, 9, R(CYAN, 1))
    for y, f in enumerate(['..#...', '.###..', '.###..', '.###..', '#####.', '#.#.#.']):
        for x, c in enumerate(f):
            if c == '#':
                t.px(3 + x, 3 + y, R(CYAN, 9))
    for i, (n, c) in enumerate(((3, GREEN), (2, AMBER), (3, CYAN))):
        t.hline(9, 9 + n, 4 + 2 * i, R(c, 7))
    for x, c in ((4, GREEN), (6, AMBER), (8, RED), (11, CYAN)):
        t.px(x, 11, R(c, 7)); t.px(x, 12, R(c, 5))
    return t


def torre_arriba():
    t = plancha(STEEL, 6, 2303); t.rect(4, 4, 11, 11, R(GRAPH, 2))
    for k in range(4, 12, 2):
        t.hline(4, 11, k, R(STEEL, 5))
    return t


def luz_giratoria():
    """El faro ámbar de arriba, que late."""
    fr = []
    for f in range(8):
        t = Tex()
        k = 0.5 + 0.5 * math.cos(f * math.pi / 4)
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(AMBER, int(3 + 5.6 * k + (h2(x, y, 2304) > 0.8))))
        fr.append(t)
    return strip(fr)


TOR = dict(MAT, lado='torre_lado', pant='torre_pantalla', pantb='torre_pantalla_brillo', arr='torre_arriba', am='carga_amarillo', franja='franja_aviso', goma='grafito', faro='torre_faro', caja='torre_caja', particle='carga_chapa')


def celosia(els, y0, y1):
    """El mástil: cuatro montantes amarillos con sus cruces, y el raíl del ascensor por dentro."""
    for x in (2, 11.6):
        for z in (2, 11.6):
            els.append(pieza((x, y0, z), (x + 2.4, y1, z + 2.4), '#am'))
    m, alto = (y0 + y1) / 2, y1 - y0
    y = (y0, y0 + (1.2 if alto > 10 else 1))
    for z in (2.6, 12.2):
        els.append(pieza((4.4, y[0], z), (11.6, y[1], z + 1.2), '#osc'))
    for x in (2.6, 12.2):
        els.append(pieza((x, y[0], 4.4), (x + 1.2, y[1], 11.6), '#osc'))
    if alto > 10:
        # las cruces de los lados y de atrás; delante queda abierto para el brazo
        for g in (45, -45):
            els.append(pieza((7.5, m - 7.2, 12.5), (8.5, m + 7.2, 13.2), '#acero', rot=giro('z', g, (8, m, 13))))
            for x in (2.7, 12.6):
                els.append(pieza((x, m - 7.2, 7.5), (x + 0.7, m + 7.2, 8.5), '#acero', rot=giro('x', g, (x, m, 8))))
    els.append(pieza((7, y0, 10.4), (9, y1, 11.4), '#acero'))
    return els


def torre_parte(n):
    if n == 0:
        els = [pieza((1, 1, 1), (15, 12, 15), '#osc', north='#franja', south='#pant', east=fc('#lado', uv=[1, 1, 15, 12]), west=fc('#lado', uv=[1, 1, 15, 12]), up='#arr')]
        els = [box((0.6, 0.6, 0.6), (15.4, 13, 15.4), {'north': fc('#lado', uv=[0, 1, 16, 14]), 'south': fc('#pant', uv=[0, 1, 16, 14]), 'east': fc('#lado', uv=[0, 1, 16, 14]), 'west': fc('#lado', uv=[0, 1, 16, 14]), 'up': fc('#arr', uv=[0, 0, 16, 16]), 'down': fc('#osc', uv=[0, 0, 16, 16])}),
               box((0.6, 0.6, 15.42), (15.4, 13, 15.43), {'south': fc('#pantb', uv=[0, 1, 16, 14], glow=True)})]
        for x in (0, 13.6):
            for z in (0, 13.6):
                els.append(pieza((x, 0, z), (x + 2.4, 13.6, z + 2.4), '#acero'))
        for a in (0, 11.8):
            els += [pieza((2.4, a, 0), (13.6, a + 1.8, 1.8), '#acero'), pieza((2.4, a, 14.2), (13.6, a + 1.8, 16), '#acero'), pieza((0, a, 2.4), (1.8, a + 1.8, 13.6), '#acero'), pieza((14.2, a, 2.4), (16, a + 1.8, 13.6), '#acero')]
        return celosia(els, 13, 16) + [pieza((4.4, 13, 4.4), (11.6, 14, 11.6), '#franja')]
    if n < 3:
        els = celosia([], 0, 16)
        if n == 2:
            # la manga fija del brazo, abierta por delante
            els += [pieza((2.6, 7, 1.4), (13.4, 8, 9), '#osc'), pieza((2.6, 16, 1.4), (13.4, 17, 9), '#osc'), pieza((2.6, 8, 1.4), (3.6, 16, 9), '#osc'), pieza((12.4, 8, 1.4), (13.4, 16, 9), '#osc'),
                    pieza((2, 6.6, 0.6), (14, 8, 1.8), '#franja'), pieza((2, 16, 0.6), (14, 17.4, 1.8), '#franja'), pieza((2, 8, 0.6), (3.4, 16, 1.8), '#franja'), pieza((12.6, 8, 0.6), (14, 16, 1.8), '#franja')]
        return els
    els = celosia([], 0, 7)
    els += [pieza((1, 7, 1), (15, 9, 15), '#osc', up='#arr'), pieza((0.4, 7.4, 0.4), (15.6, 8.6, 1), '#am'), pieza((0.4, 7.4, 15), (15.6, 8.6, 15.6), '#am'), pieza((0.4, 7.4, 1), (1, 8.6, 15), '#am'), pieza((15, 7.4, 1), (15.6, 8.6, 15), '#am'),
            pieza((4, 9, 6), (9, 12.4, 13), '#acero', south=fc('#lado', uv=[4, 4, 12, 10])), pieza((10.6, 9, 9), (13.4, 10, 11.8), '#graf'), pieza((11, 10, 9.4), (13, 13, 11.4), '#faro', brillo='todo'), pieza((10.8, 13, 9.2), (13.2, 13.6, 11.6), '#graf'),
            pieza((3, 9, 3), (3.8, 16, 3.8), '#acero'), pieza((2, 13.4, 3.1), (4.8, 14, 3.7), '#acero')]
    return els


def build_torre():
    save(torre_lado(), 'torre_lado'); save(torre_pantalla(), 'torre_pantalla'); save(torre_pantalla(True), 'torre_pantalla_brillo'); save(torre_arriba(), 'torre_arriba'); save(luz_giratoria(), 'torre_faro', anim={'frametime': 3, 'interpolate': True})
    # la caja que sube por el mástil
    t = plancha(NARANJA, 4, 2310); t.rect(5, 5, 10, 10, R(BLANCO, 7)); t.rect(6, 6, 9, 9, R(NARANJA, 3)); save(t, 'torre_caja')
    v, todo = {}, []
    for n in range(4):
        els = torre_parte(n); modelo(f'torre_carga_{n}', TOR, els)
        for f, y in FACING.items():
            v[f'facing={f},parte={n}'] = {'model': B(f'torre_carga_{n}'), **({'y': y} if y else {})}
        # el objeto: la torre entera a mitad de tamaño
        for e in json.loads(json.dumps(els)):
            q = lambda p: [round(4 + p[0] / 2, 3), round((p[1] + 16 * n) / 2 - 8, 3), round(4 + p[2] / 2, 3)]
            e['from'], e['to'] = q(e['from']), q(e['to'])
            if 'rotation' in e:
                e['rotation']['origin'] = q(e['rotation']['origin'])
            todo.append(e)
    blockstate('torre_carga', {'variants': v})
    modelo('torre_carga_objeto', TOR, todo); objeto('torre_carga', 'torre_carga_objeto', gui={'rotation': [30, 45, 0], 'translation': [0, 0, 0], 'scale': [0.48, 0.48, 0.48]})
    # el brazo, recogido entre z = 2 y z = 14 (sale hacia -z), con su fuelle y su suelo de rodillos
    els = [pieza((3.8, 8.2, 2), (12.2, 9.2, 14), '#goma', up=fc('#arr', uv=[4, 2, 12, 14])), pieza((3.8, 15, 2), (12.2, 15.8, 14), '#osc'), pieza((3.8, 9.2, 2), (4.6, 15, 14), '#am'), pieza((11.4, 9.2, 2), (12.2, 15, 14), '#am')]
    els += [pieza((3.2, 7.6, 1), (12.8, 9, 2.4), '#goma'), pieza((3.2, 15, 1), (12.8, 16.4, 2.4), '#goma'), pieza((3.2, 9, 1), (4.6, 15, 2.4), '#goma'), pieza((11.4, 9, 1), (12.8, 15, 2.4), '#goma')]
    modelo('torre_brazo', TOR, els)
    modelo('torre_caja', TOR, [pieza((5.4, 5.4, 5.4), (10.6, 10.6, 10.6), '#caja', **{f: fc('#caja', uv=[0, 0, 16, 16]) for f in FACES})])


# ====================================================================== el traje blindado, los objetos y el cielo
def blindar(im):
    """El traje blanco, convertido en uno de placas de wolframio con los ribetes naranjas. La visera, las luces y los tubos no cambian."""
    a = np.array(im.convert('RGBA')).astype(float)
    out = a.copy()
    for y in range(a.shape[0]):
        for x in range(a.shape[1]):
            r, g, b, al = a[y, x]
            if al == 0:
                continue
            mx, mn = max(r, g, b), min(r, g, b)
            lum = (0.3 * r + 0.59 * g + 0.11 * b) / 255
            if mx - mn < 42 and lum > 0.42:
                # lo blanco: placas oscuras con el canto claro cada pocos píxeles
                k = 2.4 + 4.6 * (lum - 0.42) / 0.58 + (1.4 if y % 6 == 0 else -1 if y % 6 == 5 else 0) + (h2(x, y, 2401) > 0.9)
                out[y, x, :3] = R(WOLFRAMIO, int(k))[:3]
            elif r > 1.6 * max(g, b) and mx > 70:
                out[y, x, :3] = R(NARANJA, 2 + int(mx / 70))[:3]
    return Image.fromarray(out.astype(np.uint8), 'RGBA')


ICONOS4 = {
    'olivino': ['', '', '     xXXy       ', '    xXyXXYz     ', '   xXyyXXYYz    ', '   XyyXXXYYz    ', '   XyXXXXYYYz   ', '   XXXXXYYYYz   ', '   yXXXYYYYZz   ', '    yXYYYYZz    ', '     yYYYZz     ', '      yYZz      ', '       zz       '],
}


def build_objetos4():
    cambia = lambda f, d: [''.join(d.get(c, c) for c in k).ljust(16) for k in f]
    PALETA.update({'1': R(WOLFRAMIO, 9), '2': R(WOLFRAMIO, 7), '3': R(WOLFRAMIO, 5), '4': R(WOLFRAMIO, 3), '5': R(WOLFRAMIO, 2)})
    for n, de in (('wolframio_bruto', 'titanio_bruto'), ('lingote_wolframio', 'lingote_titanio')):
        save(dibujo(cambia(ICONOS[de], {'v': '1', 't': '2', 'T': '3', 'u': '4'})), n, 'item'); objeto(n)
    PALETA.update({'x': R(OLIVINO, 6), 'X': R(OLIVINO, 5), 'y': R(OLIVINO, 7), 'Y': R(OLIVINO, 4), 'z': R(OLIVINO, 2), 'Z': R(OLIVINO, 3)})
    save(dibujo([k.ljust(16) for k in ICONOS4['olivino']]), 'olivino', 'item'); objeto('olivino')
    # el traje: el puesto y los iconos, sacados del blanco
    p = os.path.join(px.OUT, 'textures', 'models', 'armor')
    for i in (1, 2):
        blindar(Image.open(os.path.join(p, f'espacial_layer_{i}.png'))).save(os.path.join(p, f'espacial_blindado_layer_{i}.png'))
    for n in ('casco_espacial', 'mochila_espacial', 'pantalones_espaciales', 'botas_espaciales'):
        blindar(Image.open(f'{px.OUT}/textures/item/{n}.png')).save(f'{px.OUT}/textures/item/{n}_blindado.png')
        item_model(n + '_blindado', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_espacio:item/{n}_blindado'}})
        item_model(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_espacio:item/{n}'},
                       'overrides': [{'predicate': {'voltaje_espacio:blindado': 1}, 'model': f'voltaje_espacio:item/{n}_blindado'}]})


def patata(nombre, n, semilla, ancho, alto, cr, tono):
    """Una luna con forma de patata, con sus cráteres y su sombra."""
    a = np.zeros((n, n, 4))
    for y in range(n):
        for x in range(n):
            u, v = (x - n / 2 + 0.5) / (n / 2), (y - n / 2 + 0.5) / (n / 2)
            g = math.atan2(v, u)
            r = 0.9 + 0.05 * math.sin(3 * g + semilla) + 0.04 * math.sin(5 * g + semilla * 2)
            d = math.hypot(u / ancho, v / alto) / r
            if d > 1:
                continue
            luz = 0.62 + 0.3 * (-u * 0.6 - v * 0.7) + 0.12 * math.sqrt(max(0, 1 - d * d)) + 0.1 * (h2(x // 2, y // 2, semilla) - 0.5)
            for cx, cy, rad in cr:
                e = math.hypot(u - cx, v - cy) / rad
                if e < 1:
                    luz += -0.2 + 0.22 * ((u - cx) + (v - cy)) / rad
                elif e < 1.25:
                    luz += 0.1
            k = max(0.12, min(1, luz)) * 255
            a[y, x] = (k * tono[0], k * tono[1], k * tono[2], 255 * min(1, (1 - d) * 14))
    guardar_luz(a, nombre)


def polvo_particula():
    """Una nubecilla redonda y sin bordes, en tres formas."""
    for i in range(3):
        n = 32
        y, x = np.mgrid[0:n, 0:n]
        d = np.hypot(x - 15.5, y - 15.5) / 16
        r = np.random.default_rng(2500 + i)
        ru = np.asarray(Image.fromarray((r.random((6, 6)) * 255).astype(np.uint8)).resize((n, n), Image.BICUBIC), float) / 255
        k = np.clip(1 - d, 0, 1) ** 1.3 * (0.45 + 0.75 * ru)
        a = np.full((n, n, 4), 255.); a[..., 3] = np.clip(k * 255, 0, 255)
        Image.fromarray(a.astype(np.uint8), 'RGBA').save(os.path.join(px.OUT, 'textures', 'particle', f'polvo_marciano_{i}.png'))
    json.dump({'textures': [f'voltaje_espacio:polvo_marciano_{i}' for i in range(3)]}, open(os.path.join(px.OUT, 'particles', 'polvo_marciano.json'), 'w'), indent=2)


# ====================================================================== montados, para los iconos y las pruebas
MD = 'voltaje_espacio:block/'
ALTO_M = dict(tanque=24, bodega=108, cabina=132, punta=172)


def marciano_montado(boosters=1.0, patas=0, cristal=True):
    from iconos_vehiculos import colocar
    from render import rot_matrix
    m = [colocar(MD + 'marte_motores', (8, 0, 8), (0, 0, 0))] + [colocar(MD + n, (8, 0, 8), (0, 24 + 28 * i, 0)) for i, n in enumerate(('marte_deposito', 'marte_deposito_logo', 'marte_deposito'))]
    m += [colocar(MD + 'marte_bodega', (8, 0, 8), (0, 108, 0)), colocar(MD + 'marte_cabina', (8, -8, 8), (0, 132, 0)), colocar(MD + 'marte_punta', (8, -16, 8), (0, 172, 0))]
    for i in range(4):
        a = rot_matrix('y', 45 + 90 * i)
        m.append(colocar(MD + 'marte_pata', (8, 28, 8), tuple(a @ np.array([0, 23, 21])), a @ rot_matrix('x', -35 - 145 * patas)))
    for g in (0, 180):
        m.append(colocar(MD + 'marte_aleta', (8, 0, -18), (0, 2, 0), rot_matrix('y', g)))
    if boosters:
        for g in (0, 180):
            a = rot_matrix('y', g)
            c = lambda n, y, p=0: colocar(MD + n, (8, p, 8), tuple(a @ np.array([34.0, y, 0])), a)
            m += [c('marte_propulsor_base', 2)] + [c('marte_propulsor', 28 + 28 * i) for i in range(3)] + [c('marte_propulsor_punta', 112), c('marte_anclaje', 30, 0), c('marte_anclaje', 96, 0)]
    return m + [colocar(MD + 'marte_cristal', (8, -8, 8), (0, 132, 0))] * cristal


def carga_montado(patas=0, aletas=0):
    from iconos_vehiculos import colocar
    from render import rot_matrix
    m = [colocar(MD + n, (8, 0, 8), (0, y, 0)) for n, y in (('carga_motor', 0), ('carga_bodega', 20), ('carga_piloto', 52), ('carga_punta', 76))]
    for i in range(4):
        a = rot_matrix('y', 45 + 90 * i)
        m.append(colocar(MD + 'cohete_pata', (8, 22, 8), tuple(a @ np.array([0, 20, 13.5])), a @ rot_matrix('x', -35 - 145 * patas)))
        m.append(colocar(MD + 'carga_aleta', (8, 8, 7), tuple(a @ np.array([0, 72, 13.4])), a @ rot_matrix('x', -88 * (1 - aletas))))
    return m


def icono(montado, nombre, centro, escala):
    from render import render
    im = render(montado, 640, yaw=35, pitch=16, scale=escala, centro=centro, bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').getbbox()).rotate(-32, expand=True, resample=Image.BICUBIC)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 120, 255, 0); im = Image.fromarray(a, 'RGBA'); im = im.crop(im.getchannel('A').getbbox())
    k = 32 / max(im.size); im = im.resize((round(im.width * k), round(im.height * k)), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 110, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (32, 32)); w.paste(im, ((32 - im.width) // 2, (32 - im.height) // 2))
    w.save(os.path.join(px.OUT, 'textures', 'item', nombre + '.png')); objeto(nombre)


if __name__ == '__main__':
    build_marte(); build_cohete_marciano(); build_cohete_carga(); build_torre(); build_objetos4()
    patata('fobos', 64, 3, 1.0, 0.8, ((-0.45, 0.05, 0.3), (0.3, -0.3, 0.16), (0.42, 0.25, 0.13), (0, 0.45, 0.12), (0.05, -0.05, 0.08)), (0.92, 0.85, 0.8))
    patata('deimos', 32, 5, 0.95, 0.78, ((0.2, 0.1, 0.2), (-0.35, -0.2, 0.14)), (0.95, 0.9, 0.84))
    polvo_particula()
    icono(marciano_montado(), 'cohete_marciano', (0, 108, 0), 2.7); icono(carga_montado(1), 'cohete_carga', (0, 53, 0), 5.4)

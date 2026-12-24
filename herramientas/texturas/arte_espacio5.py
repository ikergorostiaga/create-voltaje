"""Texturas y modelos de Voltaje: Espacio (quinta parte, 0.5.0): los bloques de la estación, los nidos de los selenitas, la
pistola de gravedad y los objetos.      python3 arte_espacio5.py   (los módulos se dibujan con estructuras/estacion.py ya hecho)
"""
from arte_espacio4 import *
from geo import GLOW, beams
from piezas import medida

QUIT = ramp('#0d1220', '#161d30', '#222c44', '#303d59', '#40506f', '#536587', '#6b7f9f', '#8a9cb8', '#b0bfd4')
RESI = ramp('#0b0712', '#150e20', '#211731', '#2f2244', '#3f2f59', '#523f70', '#68528a', '#836ba6', '#a68fc6')
BIO = ramp('#03231f', '#07423a', '#0e6a5b', '#179a82', '#27c7a4', '#49e8c0', '#86f7d6', '#c4ffec', '#f2fffb')
VIOL = ramp('#1d0a33', '#371263', '#5a1f9c', '#7f36cf', '#a35cf0', '#c48bff', '#e0bcff', '#f6e9ff')
ORANGE = ramp('#3d1504', '#5e2207', '#86330b', '#ad4710', '#d15d17', '#ee7a22', '#ff9a3c', '#ffb964', '#ffd79a')
KAPTON = ramp('#3a1c05', '#5c2f08', '#83480c', '#aa6513', '#cc851f', '#e6a636', '#f6c65a', '#ffe08a', '#fff4c4')


# ====================================================================== la estación
def casco(cual=0):
    """Mantas blancas acolchadas, cosidas en cuadros. Unas llevan un asidero, otras un registro con rayas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            u, v = x % 8, y % 8
            d = max(abs(u - 3.5), abs(v - 3.5))
            k = 9 if d < 2 else 8 if d < 3 else 7
            k += (1 if u + v < 5 else -1 if u + v > 10 else 0) + (-1 if h2(x, y, 2101) > 0.9 else 0)
            if u == 7 or v == 7:
                k = 5
            t.px(x, y, R(BLANCO, k))
    for x in range(7, 16, 8):
        for y in range(7, 16, 8):
            t.px(x, y, R(STEEL, 7)); t.px(x - 1, y - 1, R(BLANCO, 10))
    if cual == 1:
        # un asidero amarillo para los astronautas
        t.rect(3, 6, 12, 6, R(AMBER, 7)); t.rect(3, 7, 12, 7, R(AMBER, 4)); t.hline(4, 11, 8, R(BLANCO, 4))
        for x in (3, 12):
            t.rect(x, 5, x, 8, R(STEEL, 7)); t.px(x, 9, R(STEEL, 4))
    elif cual == 2:
        # una tapa de registro
        t.rect(3, 3, 12, 12, R(BLANCO, 7)); t.border(3, 3, 12, 12, R(STEEL, 8), R(STEEL, 4)); t.border(4, 4, 11, 11, R(BLANCO, 10), R(BLANCO, 6))
        t.rect(5, 6, 10, 6, R(RED, 5)); t.rect(5, 8, 8, 8, R(GRAPH, 6)); t.rect(5, 9, 9, 9, R(GRAPH, 7))
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(STEEL, 10))
    return t


def lamina():
    """La lámina dorada que protege del calor: arrugada, con brillos en los pliegues."""
    t = Tex()
    r = np.random.default_rng(2110)
    pts = [(r.uniform(0, 16), r.uniform(0, 16), r.uniform(0, 1), r.uniform(0, 6.28)) for _ in range(15)]
    for y in range(16):
        for x in range(16):
            ds = sorted((min(abs(x - a), 16 - abs(x - a)) ** 2 + min(abs(y - b), 16 - abs(y - b)) ** 2, i) for i, (a, b, _, _) in enumerate(pts))
            _, _, c, g = pts[ds[0][1]]
            k = 2.6 + 3.6 * c + 0.33 * (math.cos(g) * ((x - pts[ds[0][1]][0] + 8) % 16 - 8) + math.sin(g) * ((y - pts[ds[0][1]][1] + 8) % 16 - 8))
            if ds[1][0] ** .5 - ds[0][0] ** .5 < 0.62:
                k = 7.6 if (ds[0][1] + ds[1][1]) % 3 else 1
            t.px(x, y, R(KAPTON, int(min(8, max(0, k)))))
    return t


def viga_tex():
    t = metal(STEEL, 7, 2120)
    for k in range(16):
        t.px(k, 0, R(STEEL, 10)); t.px(k, 1, R(STEEL, 8)); t.px(k, 15, R(STEEL, 4))
    for x in range(1, 16, 5):
        t.px(x, 0, R(GRAPH, 5))
    return t


def viga_cruz():
    """Las diagonales de una cara de la viga."""
    t = Tex()
    for k in range(16):
        for d in (0, 1):
            for x in (k, 15 - k):
                if 0 <= x + d < 16:
                    t.px(x + d, k, R(STEEL, 8 if d == 0 else 5))
    t.rect(6, 6, 9, 9, R(STEEL, 6)); t.border(6, 6, 9, 9, R(STEEL, 9), R(STEEL, 4)); t.rect(7, 7, 8, 8, R(GRAPH, 5))
    return t


def puerto(brillo=False):
    """La puerta de acoplar: un anillo con pinzas, rayas de aviso y la diana en el centro."""
    t, g = metal(BLANCO, 7, 2130), Tex()
    t.border(0, 0, 15, 15, R(STEEL, 9), R(STEEL, 4))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.2 < d <= 7.1:
                a = math.atan2(y - 7.5, x - 7.5)
                t.px(x, y, R(ORANGE if int((a + math.pi) / (math.pi / 6)) % 2 else GRAPH, 6 if int((a + math.pi) / (math.pi / 6)) % 2 else 3))
            elif 4.2 < d <= 5.2:
                t.px(x, y, R(STEEL, 9 if y < 7 else 5))
            elif d <= 4.2:
                t.px(x, y, R(GRAPH, 2 + (d > 3.4)))
                if 2.2 < d < 3.3:
                    c = R(ORANGE, 8); t.px(x, y, c); g.px(x, y, c)
    for k in range(5, 11):
        for x, y in ((k, 7), (k, 8), (7, k), (8, k)):
            if math.hypot(x - 7.5, y - 7.5) < 2.2:
                c = R(BLANCO, 10); t.px(x, y, c); g.px(x, y, c)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        c = R(CYAN, 9); t.px(x, y, c); g.px(x, y, c)
    return g if brillo else t


def build_estacion():
    for i, n in enumerate(('casco_estacion', 'casco_estacion_asidero', 'casco_estacion_registro')):
        save(casco(i), n); model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': V(n)}})
    blockstate('casco_estacion', {'variants': {'': [{'model': B('casco_estacion'), 'weight': 9}, {'model': B('casco_estacion_asidero')}, {'model': B('casco_estacion_registro')}]}}); objeto('casco_estacion', 'casco_estacion')
    save(lamina(), 'lamina_dorada'); cubo_entero('lamina_dorada', True)
    con_brillo('puerto_acoplamiento', puerto(), puerto(True))
    # el anillo, solo por fuera; por los demás lados es casco
    F = {f: fc('#t' if f == 'north' else '#c', f, uv=[0, 0, 16, 16]) for f in FACES}
    modelo('puerto_acoplamiento', {'t': 'puerto_acoplamiento', 'c': 'casco_estacion', 'g': 'puerto_acoplamiento_brillo', 'particle': 'casco_estacion'},
           [box((0, 0, 0), (16, 16, 16), F), box((0, 0, 0), (16, 16, 16), {'north': fc('#g', 'north', uv=[0, 0, 16, 16], glow=True)})])
    blockstate('puerto_acoplamiento', {'variants': {f'facing={f}': {'model': B('puerto_acoplamiento'), **({'y': g} if g else {})} for f, g in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    save(viga_tex(), 'viga_estacion'); save(viga_cruz(), 'viga_estacion_cruz')
    els = beams({f: '#v' for f in FACES}, '#v', 2, 0)
    for e in els:
        for f, c in e['faces'].items():
            w, h = medida(e['from'], e['to'], f)
            c.pop('cullface', None)
            c['uv'] = [0, 0, w, h] if w >= h else [0, 0, h, w]
            if w < h:
                c['rotation'] = 90
    C = lambda *f: {k: fc('#x', uv=[0, 0, 16, 16]) for k in f}
    els += [box((0, 0, 1), (16, 16, 1), C('north', 'south')), box((0, 0, 15), (16, 16, 15), C('north', 'south')), box((1, 0, 0), (1, 16, 16), C('east', 'west')), box((15, 0, 0), (15, 16, 16), C('east', 'west')),
            box((0, 1, 0), (16, 1, 16), C('up', 'down')), box((0, 15, 0), (16, 15, 16), C('up', 'down'))]
    modelo('viga_estacion', {'v': 'viga_estacion', 'x': 'viga_estacion_cruz', 'particle': 'viga_estacion'}, els)
    blockstate('viga_estacion', {'variants': {'': {'model': B('viga_estacion')}}}); objeto('viga_estacion', 'viga_estacion')


# ====================================================================== los nidos
def resina():
    """Costillas de resina endurecida, húmedas, que siguen de un bloque a otro."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = math.sin(2 * math.pi * (x + 2.2 * math.sin(2 * math.pi * y / 16)) / 8) * 0.6 + math.sin(2 * math.pi * (y * 2 + x) / 16) * 0.35 + (h2(x, y, 2140) - 0.5) * 0.5
            t.px(x, y, R(RESI, int(round(3.4 + v * 2.2))))
    for i in range(7):
        x, y = int(h2(i, 1, 2141) * 16), int(h2(i, 2, 2141) * 16)
        t.px(x, y, R(RESI, 8)); t.px(x, (y + 1) % 16, R(RESI, 6))
    for i in range(3):
        x, y = int(h2(i, 3, 2142) * 15), int(h2(i, 4, 2142) * 15)
        t.px(x, y, R(BIO, 4)); t.px(x + 1, y, R(BIO, 2))
    return t


def bioluz(fr=0, brillo=False):
    """Bolsas de luz apretadas entre la resina, que laten."""
    t, g = resina(), Tex()
    for i, (cx, cy, r) in enumerate(((4, 4, 3.4), (12, 3, 2.6), (10, 10, 3.6), (3, 12, 2.7), (15, 14, 2.2), (0, 8, 1.8))):
        late = 0.5 + 0.5 * math.sin(2 * math.pi * (fr / 8 + i * 0.29))
        for y in range(16):
            for x in range(16):
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
                d = math.hypot(dx, dy) / r
                if d < 1:
                    k = int(7.4 - d * 4 + late * 1.3 + (1 if dx + dy < -r * 0.7 else 0))
                    c = R(BIO, min(8, k)); t.px(x, y, c); g.px(x, y, c)
                elif d < 1.25:
                    t.px(x, y, R(RESI, 1))
    return g if brillo else t


def quitina_bloque():
    """Placas de caparazón montadas unas sobre otras, como escamas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = y // 4
            u = (x + (4 if f % 2 else 0)) % 8 - 3.5
            v = y % 4
            borde = v - (3.2 - abs(u) * 0.75)
            k = 5 - v * 0.7 + (0.8 if abs(u) < 1.2 else 0) + (h2(x, y, 2150) - 0.5)
            if borde > 0.4:
                k = 1.2
            elif borde > -0.5:
                k = 7
            t.px(x, y, R(QUIT, int(max(0, min(8, k)))))
    for i in range(4):
        t.px(int(h2(i, 1, 2151) * 16), int(h2(i, 2, 2151) * 16), R(BIO, 3))
    return t


def huevo_tex(brillo=False):
    t, g = Tex(), Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(QUIT, 3 + int(2.4 * h2(x // 2, y // 2, 2160)) - (y > 11) + (y < 4)))
    # venas que suben y una luz dentro
    for i in range(5):
        x = i * 3.4 + 1
        for y in range(15, -1, -1):
            x += (h2(i, y, 2161) - 0.5) * 1.6
            c = R(BIO, 6 if y % 5 else 7); t.px(int(x) % 16, y, c); g.px(int(x) % 16, y, c)
    return g if brillo else t


def capullo_tex(brillo=False):
    """La seda del capullo, a mechones que caen, y las venas que laten por debajo."""
    t, g = Tex(), Tex()
    for y in range(16):
        for x in range(16):
            k = 4 + 2.2 * math.sin(2 * math.pi * (x * 2 + 1.6 * math.sin(2 * math.pi * y / 16)) / 16) + 1.5 * (h2(x, y // 5, 2170) - 0.5) * 2
            t.px(x, y, R(RESI, int(max(1, min(8, k)))))
    for i in range(2):
        x = i * 8 + 2.5
        for y in range(16):
            x += math.sin(y * 0.9 + i * 2) * 0.7
            c = R(BIO if i % 2 else VIOL, 6 if y % 4 else 7); g.px(int(x) % 16, y, c)
            if y % 7 == i:
                g.px(int(x + 1) % 16, y, c); g.px(int(x + 2) % 16, (y + 1) % 16, c)
    return g if brillo else t


def build_nido():
    save(resina(), 'resina_alienigena'); cubo_entero('resina_alienigena')
    con_brillo('bioluz', strip([bioluz(f) for f in range(8)]), strip([bioluz(f, True) for f in range(8)]), {'frametime': 6, 'interpolate': True})
    save(quitina_bloque(), 'bloque_quitina'); cubo_entero('bloque_quitina')
    # el huevo: cinco cajas, más gordo por abajo
    save(huevo_tex(), 'huevo_alienigena'); save(huevo_tex(True), 'huevo_alienigena_brillo')
    capas = ((0, 1.5, 3.4), (1.5, 7, 4.8), (7, 10, 4.1), (10, 12.4, 3), (12.4, 13.8, 1.7))
    els = []
    for a, b, r in capas:
        for g in (0, 45):
            rr = r * (1 if g == 0 else 0.9)
            rot = giro('y', g, (8, 8, 8)) if g else None
            els.append(pieza((8 - rr, a, 8 - rr), (8 + rr, b, 8 + rr), '#t', rot=rot, off=(2, 16 - b)))
            e = 0.04
            els.append(pieza((8 - rr - e, a, 8 - rr - e), (8 + rr + e, b, 8 + rr + e), '#g', rot=rot, off=(2, 16 - b), brillo='todo', sin=('up', 'down')))
    # la baba del suelo
    els.append(pieza((2, 0, 3), (14, 0.5, 13), '#r', off=(1, 1))); els.append(pieza((3, 0, 2), (13, 0.45, 14), '#r', off=(2, 1)))
    modelo('huevo_alienigena', {'t': 'huevo_alienigena', 'g': 'huevo_alienigena_brillo', 'r': 'resina_alienigena', 'particle': 'huevo_alienigena'}, els)
    blockstate('huevo_alienigena', {'variants': {'': [{'model': B('huevo_alienigena'), **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}}); objeto('huevo_alienigena', 'huevo_alienigena')
    # el capullo: tres bloques de alto, con el centro del suelo en (8, -16, 8)
    save(capullo_tex(), 'capullo'); save(capullo_tex(True), 'capullo_brillo')
    perfil = ((-16, -14, 13.5), (-14, -11, 10), (-11, -5, 10.6), (-5, 3, 11.6), (3, 11, 11.0), (11, 18, 9.2), (18, 23, 6.8), (23, 27, 4.2), (27, 30, 2.2))
    els, ven = [], []
    for i, (a, b, r) in enumerate(perfil):
        els += anillo(r, a, b, '#c', grueso=2.2, tapa='#c', base='#c', v=(i * 5) % max(1, int(16 - (b - a))), dentro='#c')
        if 0 < i < 8:
            for e in anillo(r + 0.1, a, b, '#v', grueso=0.05, v=(i * 5) % max(1, int(16 - (b - a))), dentro='#v'):
                e['faces'] = {k: dict(c, neoforge_data=dict(GLOW)) for k, c in e['faces'].items()}
                ven.append(e)
    # raíces que lo agarran al suelo
    for g in (-45, -22.5, 0, 22.5):
        rot = giro('y', g, (8, -16, 8))
        els += [pieza((-7, -16, 7), (23, -14.6, 9), '#c', rot=rot), pieza((7, -16, -7), (9, -14.6, 23), '#c', rot=rot)]
    modelo('capullo', {'c': 'capullo', 'particle': 'capullo'}, els)
    modelo('capullo_venas', {'v': 'capullo_brillo', 'particle': 'capullo_brillo'}, ven)
    model('capullo_real', {'textures': {'particle': V('capullo')}})
    blockstate('capullo_real', {'variants': {'': {'model': B('capullo_real')}}})
    con = json.load(open(f'{px.OUT}/models/block/capullo.json')); con['elements'] += json.load(open(f'{px.OUT}/models/block/capullo_venas.json'))['elements']; con['textures']['v'] = V('capullo_brillo')
    con['display'] = {'gui': {'rotation': [20, 30, 0], 'translation': [0, 0.4, 0], 'scale': [0.33, 0.33, 0.33]}, 'ground': {'translation': [0, 4, 0], 'scale': [0.2, 0.2, 0.2]}, 'fixed': {'scale': [0.3, 0.3, 0.3]},
                      'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.2, 0.2, 0.2]}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 2, 0], 'scale': [0.2, 0.2, 0.2]}}
    model('capullo_objeto', con); objeto('capullo_real', 'capullo_objeto')


# ====================================================================== la pistola de gravedad
def pistola_tex():
    save(chapa(BLANCO, 8, 2180, junta=False), 'pistola_cuerpo'); save(metal(GRAPH, 4, 2181), 'pistola_oscuro'); save(quitina_bloque(), 'pistola_quitina')
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5 + 2 * math.sin(x * 1.3 + math.sin(y * 0.9) * 2) + (h2(x, y, 2182) > 0.86) * 2
            t.px(x, y, R(VIOL, int(max(2, min(7, k)))))
    save(t, 'pistola_nucleo')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(VIOL, 7 if (x // 2) % 2 == 0 else 5))
    save(t, 'pistola_luz')


def build_pistola():
    pistola_tex()
    P = pieza
    els = [
        P((0, 6.2, 6.6), (2, 9.4, 9.4), '#o'), P((-0.6, 6.8, 7.2), (0, 8.8, 8.8), '#l', brillo='todo'),          # culata
        P((2, 5.6, 6), (8, 10, 10), '#c', off=(1, 2)), P((2.6, 10, 6.8), (7.4, 10.8, 9.2), '#o'),               # cuerpo
        P((3, 10.8, 7.4), (4, 12, 8.6), '#o'), P((3.02, 11.1, 7.7), (3.9, 11.7, 8.3), '#l', brillo='todo'),       # mira
        P((2.2, 7.2, 5.7), (7.2, 8.4, 6), '#l', brillo='todo'), P((2.2, 7.2, 10), (7.2, 8.4, 10.3), '#l', brillo='todo'),
        P((1.6, 1.6, 6.9), (4, 6, 9.1), '#o', rot=giro('z', -22.5, (3, 6, 8)), off=(0, 2)), P((5, 4.2, 7.6), (5.8, 5.6, 8.4), '#s'), P((3.6, 3.6, 7.5), (6.4, 4.2, 8.5), '#s'),   # empuñadura y gatillo
        P((8, 5.2, 5.6), (9, 10.6, 10.4), '#o'),
        P((9, 6.4, 6.6), (13, 9.4, 9.4), '#n', brillo='todo'), P((9.6, 5.9, 6.1), (12.4, 9.9, 9.9), '#n', brillo='todo', rot=giro('x', 45, (8, 7.9, 8))),    # el corazón, dentro
        P((13, 5.8, 6), (14, 10, 10), '#s'), P((14, 6.6, 6.8), (14.4, 9.2, 9.2), '#l', brillo='todo'),
    ]
    # tres garras de quitina que rodean el núcleo y se juntan en la boca
    for eje, a in (('arriba', 0), ('izq', 1), ('der', 2)):
        if a == 0:
            els += [P((8.4, 10.4, 7.3), (14.6, 11.6, 8.7), '#q'), P((14.2, 10.2, 7.4), (19, 11.2, 8.6), '#q', rot=giro('z', -22.5, (14.4, 10.8, 8)))]
        else:
            z0, z1 = (4.2, 5.4) if a == 1 else (10.6, 11.8)
            els += [P((8.4, 4.4, z0), (14.6, 5.8, z1), '#q'), P((14.2, 4.5, z0 + 0.1), (19, 5.7, z1 - 0.1), '#q', rot=giro('y', -22.5 if a == 1 else 22.5, (14.4, 5, (z0 + z1) / 2)))]
    els = arreglar_uv(els)
    display = {
        'thirdperson_righthand': {'rotation': [0, -90, 0], 'translation': [0, 2, -1], 'scale': [0.9, 0.9, 0.9]}, 'thirdperson_lefthand': {'rotation': [0, 90, 0], 'translation': [0, 2, -1], 'scale': [0.9, 0.9, 0.9]},
        'firstperson_righthand': {'rotation': [0, -92, 0], 'translation': [1.5, 2.4, 0], 'scale': [0.85, 0.85, 0.85]}, 'firstperson_lefthand': {'rotation': [0, 88, 0], 'translation': [1.5, 2.4, 0], 'scale': [0.85, 0.85, 0.85]},
        'gui': {'rotation': [18, 18, 32], 'translation': [-0.6, 0, 0], 'scale': [0.86, 0.86, 0.86]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'scale': [0.95, 0.95, 0.95]}}
    item_model('pistola_gravedad', {'gui_light': 'front', 'textures': {'particle': V('pistola_cuerpo'), 'c': V('pistola_cuerpo'), 'o': V('pistola_oscuro'), 'q': V('pistola_quitina'), 'n': V('pistola_nucleo'), 'l': V('pistola_luz'), 's': V('hierro') if False else V('viga_estacion')},
                                    'elements': els, 'display': display})


# ====================================================================== los objetos
ICONOS5 = {
    'quitina': ['', '      66666     ', '    6675556     ', '   67554455 6   ', '  6754433455 5  ', '  754433b34455  ', '  55443bB334454 ', '  5443bB3334445 ', '  444333b333344 ', '   4433333333443', '   344332233433 ', '    3343223333  ', '     33322333   ', '       2222     '],
    'gelatina_lunar': ['', '', '      bBBb      ', '    bBnnnBBb    ', '   bBnnBBBBBb   ', '  bBnnBBBBBbBb  ', '  bBnBBBnBBbBt  ', ' bBBBBBnnBBbbBt ', ' bBBBBBnBBbbbbt ', ' bBBbBBBBBbbbtt ', ' tbBbbBBbbbbbtt ', '  tbbbbbbbbttt  ', '   tttttttttt   ', '     ssssss     '],
    'corazon_reina': ['', '   vv    vv     ', '  vVVv  vVVv r  ', ' vVnnVvvVnVVvr  ', ' vVnVVVVVVVVvrr ', ' vVVVVbVVVVVvr  ', ' vVVVbBbVVVVv   ', ' rvVVVbVVVbVvr  ', '  vVVVVVVbBbv   ', '  rvVVVVVVbvr   ', '   vvVVVVVvr    ', '    rvVVVvr     ', '     rvVvr      ', '      rvr       ', '       r        '],
}


def build_objetos5():
    PALETA.update({'1': R(QUIT, 1), '2': R(QUIT, 2), '3': R(QUIT, 3), '4': R(QUIT, 4), '5': R(QUIT, 6), '6': R(QUIT, 8), '7': R(QUIT, 7), 'b': R(BIO, 4), 'B': R(BIO, 5), 'n': R(BIO, 8), 't': R(BIO, 3), 's': R(BIO, 1), 'v': R(VIOL, 2), 'V': R(VIOL, 3), 'r': R(VIOL, 1)})
    for n in ('quitina', 'gelatina_lunar'):
        save(dibujo([k.ljust(16) for k in ICONOS5[n]]), n, 'item'); objeto(n)
    PALETA['n'] = R(VIOL, 6)
    save(dibujo([k.ljust(16) for k in ICONOS5['corazon_reina']]), 'corazon_reina', 'item'); objeto('corazon_reina')
    for n in ('larva_selenita', 'selenita', 'reina_selenita'):
        item_model(n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


# ====================================================================== los módulos, dibujados con sus propias estructuras
COLORES = {'casco_estacion': '#e9edf2', 'lamina_dorada': '#e2a336', 'panel_base': '#cfd6de', 'cristal_base': '#7fc4ea', 'viga_estacion': '#77828f', 'puerto_acoplamiento': '#f08a2c', 'luz_base': '#fff6cf',
           'compuerta_esclusa': '#ef8f2a', 'cable_oro': '#b98a2c', 'panel_solar_gigante': '#2f55b8', 'suelo_plataforma': '#4b5462', 'plataforma_lanzamiento': '#f2c02e'}


def icono_modulo(nombre):
    import os
    import sys
    from PIL import Image, ImageDraw
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'estructuras'))
    import estacion
    e = estacion.Modulo.__new__(estacion.Modulo)
    hecho = []
    guardar, estacion.Modulo.guardar = estacion.Modulo.guardar, lambda m: hecho.append(m)
    getattr(estacion, nombre)()
    estacion.Modulo.guardar = guardar
    e = hecho[0]
    b = {q: v[0].split(':')[1] for q, v in e.b.items()}
    for (x, y, z), n in list(b.items()):
        if n == 'panel_solar_gigante':
            b.update({(x + i, y, z + j): n for i in (-1, 0, 1) for j in (-1, 0, 1)})
    k, c30 = 16, math.cos(math.pi / 6)
    pr = lambda x, y, z: ((x - z) * c30 * k + 700, (x + z) * 0.5 * k - y * k + 400)
    im = Image.new('RGBA', (1400, 1200)); d = ImageDraw.Draw(im)
    for (x, y, z), n in sorted(b.items(), key=lambda q: sum(q[0])):
        r, g, a = (int(COLORES.get(n, '#8fae6a')[i:i + 2], 16) for i in (1, 3, 5))
        f = lambda m: tuple(min(255, int(v * m)) for v in (r, g, a)) + (255,)
        if (x, y + 1, z) not in b:
            d.polygon([pr(x, y + 1, z), pr(x + 1, y + 1, z), pr(x + 1, y + 1, z + 1), pr(x, y + 1, z + 1)], fill=f(1.06))
        if (x + 1, y, z) not in b:
            d.polygon([pr(x + 1, y, z), pr(x + 1, y + 1, z), pr(x + 1, y + 1, z + 1), pr(x + 1, y, z + 1)], fill=f(0.55))
        if (x, y, z + 1) not in b:
            d.polygon([pr(x, y, z + 1), pr(x, y + 1, z + 1), pr(x + 1, y + 1, z + 1), pr(x + 1, y, z + 1)], fill=f(0.8))
    im = im.crop(im.getbbox())
    m = 30 / max(im.size)
    im = im.resize((max(1, round(im.width * m)), max(1, round(im.height * m))), Image.BOX)
    t = Image.new('RGBA', (32, 32)); t.paste(im, ((32 - im.width) // 2, (32 - im.height) // 2))
    q = t.load()
    lleno = {(x, y) for x in range(32) for y in range(32) if q[x, y][3] > 110}
    for x in range(32):
        for y in range(32):
            if (x, y) in lleno:
                q[x, y] = q[x, y][:3] + (255,)
            else:
                # el contorno oscuro de los objetos
                q[x, y] = (24, 28, 38, 255) if any((x + i, y + j) in lleno for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))) else (0, 0, 0, 0)
    return t


def build_modulos():
    for n in ('nudo', 'vivienda', 'invernadero', 'solar', 'cupula', 'atraque'):
        icono_modulo(n).save(f'{px.OUT}/textures/item/modulo_{n}.png'); objeto(f'modulo_{n}')


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/'
    im = Image.new('RGBA', (1500, 1180), (40, 44, 52, 255))
    for i, n in enumerate(('casco_estacion', 'lamina_dorada', 'puerto_acoplamiento', 'resina_alienigena', 'bioluz', 'bloque_quitina')):
        g = Image.new('RGBA', (48, 48))
        for x in range(3):
            for y in range(3):
                m = n + ('_asidero' if n == 'casco_estacion' and (x, y) == (2, 0) else '_registro' if n == 'casco_estacion' and (x, y) == (0, 2) else '')
                g.paste(Image.open(f'{px.OUT}/textures/block/{m}.png').convert('RGBA').crop((0, 0, 16, 16)), (x * 16, y * 16))
        im.paste(g.resize((240, 240), 0), (i * 248, 0))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    pon([colocar(D + 'viga_estacion', (8, 0, 8), (16 * i, 0, 0), np.eye(3)) for i in range(3)], 0, 250, 440, yaw=30, pitch=20, scale=7, centro=(16, 8, 0))
    pon([colocar(D + 'huevo_alienigena', (8, 0, 8), (0, 0, 0), np.eye(3))], 440, 250, 330, yaw=30, pitch=20, scale=15, centro=(0, 7, 0))
    pon([colocar(D + 'capullo', (8, -16, 8), (0, 0, 0), np.eye(3)), colocar(D + 'capullo_venas', (8, -16, 8), (0, 0, 0), np.eye(3))], 770, 250, 460, yaw=30, pitch=14, scale=8.6, centro=(0, 23, 0))
    p = json.load(open(f'{px.OUT}/models/item/pistola_gravedad.json'))
    pon([colocar(p, (8, 0, 8), (0, 0, 0), np.eye(3))], 0, 690, 480, yaw=20, pitch=20, scale=22, centro=(1, 7.5, 0))
    pon([colocar(p, (8, 0, 8), (0, 0, 0), np.eye(3))], 480, 690, 480, yaw=300, pitch=20, scale=22, centro=(1, 7.5, 0))
    for i, n in enumerate(('quitina', 'gelatina_lunar', 'corazon_reina')):
        t = Image.open(f'{px.OUT}/textures/item/{n}.png').convert('RGBA').resize((160, 160), 0); im.paste(t, (970 + i * 172, 760), t)
    for i, n in enumerate(('modulo_nudo', 'modulo_vivienda', 'modulo_invernadero', 'modulo_solar', 'modulo_cupula', 'modulo_atraque')):
        if os.path.exists(f'{px.OUT}/textures/item/{n}.png'):
            t = Image.open(f'{px.OUT}/textures/item/{n}.png').convert('RGBA').resize((128, 128), 0); im.paste(t, (970 + (i % 4) * 132, 930 + i // 4 * 128), t)
    im.save(salida)


if __name__ == '__main__':
    import sys
    build_estacion(); build_nido(); build_pistola(); build_objetos5(); build_modulos()
    if len(sys.argv) > 2:
        ver(sys.argv[2])

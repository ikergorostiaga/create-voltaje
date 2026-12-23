"""Texturas y modelos de Voltaje: Defensa 0.4.0 (segunda parte): botón del pánico, trampas, puente levadizo y cápsula búnker.
    python3 arte_defensa_v7.py
"""
from arte_defensa_v6 import *
from arte_granja import WOOD

GIROS6 = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'east': {'x': 90, 'y': 90}, 'west': {'x': 90, 'y': 270}}
BLANCO = ramp('#3a3e42', '#565b60', '#74797e', '#8f9499', '#a7acb0', '#bcc1c4', '#d0d4d6', '#e2e5e7', '#f2f4f5', '#ffffff')


# ====================================================================== botón del pánico
def seta_tex():
    t = metal(RED, 5, 1600)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            k = 6 - d * 0.35 + (2 if math.hypot(x - 5, y - 4.5) < 2 else 0)
            t.px(x, y, R(RED, int(round(max(3, min(8, k))))))
    return t


def build_boton():
    save(seta_tex(), 'boton_panico_seta'); save(metal(RED, 4, 1601), 'boton_panico_canto')
    for s in ('', '_on'):
        piloto = '#roja' if s else '#ambar'
        els = [pieza((2, 0, 2), (14, 2.4, 14), '#osc'), pieza((2.6, 2.4, 2.6), (13.4, 3.4, 13.4), '#aviso')] + prisma_y(4.4, 3.4, 4.6, '#graf') + prisma_y(1.8, 4.6, 5.2, '#tubo_a')
        for x in (2.9, 11.9):
            for z in (2.9, 11.9):
                els.append(pieza((x, 3.4, z), (x + 1.2, 3.9, z + 1.2), piloto, brillo='todo'))
        modelo('boton_panico' + s, dict(VEH, ambar='luz_ambar'), els)
    modelo('boton_panico_seta', dict(VEH, seta='boton_panico_seta', canto='boton_panico_canto'),
           prisma_y(3.7, 5, 6.6, '#canto', up='#seta') + prisma_y(3, 6.6, 7.1, '#canto', up=fc('#seta', uv=[2, 2, 14, 14])))
    blockstate('boton_panico', {'variants': {f'activa={str(on).lower()},facing={f}': {'model': B('boton_panico' + ('_on' if on else '')), **g}
                                             for on in (False, True) for f, g in GIROS6.items()}})
    d = json.load(open(f'{px.OUT}/models/block/boton_panico.json')); c = json.load(open(f'{px.OUT}/models/block/boton_panico_seta.json'))
    d['elements'] += c['elements']; d['textures'].update(c['textures'])
    d['display'] = {'gui': {'rotation': [40, 225, 0], 'translation': [0, 3.2, 0], 'scale': [0.95, 0.95, 0.95]}}
    model('boton_panico_item', d); objeto('boton_panico', 'boton_panico_item')


# ====================================================================== suelo falso
def suelo_falso_top():
    t = plancha(STEEL, 5, 1610)
    # dos hojas con su junta y las bisagras a los lados
    t.vline(7, 1, 14, R(GRAPH, 1)); t.vline(8, 1, 14, R(STEEL, 8))
    for i in range(1, 15):
        for y in (1, 14):
            t.px(i, y, R(HAZ, 5) if (i // 2) % 2 else R(GRAPH, 1))
    for y in (4, 10):
        for x in (2, 12):
            t.rect(x, y, x + 1, y + 1, R(GRAPH, 2)); t.px(x, y, R(STEEL, 9))
    return t


def build_suelo_falso():
    save(suelo_falso_top(), 'suelo_falso_top'); save(plancha(STEEL, 4, 1611), 'suelo_falso_lado')
    tx = dict(VEH, t='suelo_falso_top', l='suelo_falso_lado', particle='suelo_falso_lado')
    modelo('suelo_falso', tx, [box((0, 0, 0), (16, 16, 16), {**{f: fc('#l', f, uv=[0, 0, 16, 16]) for f in (*LADOS, 'down')}, 'up': fc('#t', 'up', uv=[0, 0, 16, 16])})])
    # lo que se ve por debajo de la tapa al abrirse: marco, travesaños y la bisagra
    modelo('suelo_falso_hoja', tx, [pieza((0.4, -1, 0.4), (2, 0, 15.6), '#osc'), pieza((14, -1, 0.4), (15.6, 0, 15.6), '#osc'), pieza((2, -1, 14), (14, 0, 15.6), '#osc'),
                                    pieza((2, -0.9, 0.4), (14, 0, 2), '#osc'), pieza((2, -0.8, 7.2), (14, 0, 8.8), '#aviso'), pieza((7.2, -0.7, 2), (8.8, 0, 14), '#acero'),
                                    pieza((1, -1.4, 0), (15, 0.3, 1.2), '#tubo_a')])
    blockstate('suelo_falso', {'variants': {f'facing={f}': {'model': B('suelo_falso'), **({'y': y} if y else {})} for f, y in rot_facing().items()}})
    objeto('suelo_falso', 'suelo_falso')


# ====================================================================== prensa aplastadora
def prensa_lado(on):
    t = plancha(GRAPH, 6, 1620)
    vents(t, 3, 9, 12, 14, STEEL, 4)
    for x in range(1, 15):
        for y in (4, 5):
            t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
    t.rect(6, 7, 9, 7, R(GRAPH, 1))
    for x in (6, 7, 8, 9):
        t.px(x, 7, R(GREEN if on else GRAPH, 7 if on else 2))
    return t


def prensa_boca():
    t = plancha(GRAPH, 4, 1621)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 4.2:
                t.px(x, y, R(GRAPH, 0 if d < 3.4 else 7))
    return t


def prensa_placa():
    t = plancha(STEEL, 6, 1622)
    for y in range(2, 14):
        for x in range(2, 14):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                t.px(x, y, R(STEEL, 8 if (x + y) % 4 == 0 else 4))
    for x, y in ((4, 6), (5, 7), (10, 9), (9, 10), (11, 5)):
        t.px(x, y, hexc('#5e1a14'))
    return t


def build_prensa():
    save(prensa_lado(False), 'prensa_trampa_lado'); save(prensa_lado(True), 'prensa_trampa_lado_on'); save(prensa_boca(), 'prensa_trampa_boca'); save(prensa_placa(), 'prensa_trampa_placa')
    save(only_glow(prensa_lado(True), lambda x, y: y == 7 and 6 <= x <= 9), 'prensa_trampa_brillo')
    for s in ('', '_on'):
        tx = dict(VEH, lado='prensa_trampa_lado' + s, sup='prensa_trampa_boca', brillo='prensa_trampa_brillo', particle='prensa_trampa_lado')
        els = [box((0, 0, 0), (16, 12, 16), {**{f: fc('#lado', f, uv=[0, 4, 16, 16]) for f in LADOS}, 'down': fc('#osc', 'down', uv=[0, 0, 16, 16]), 'up': fc('#sup', uv=[0, 0, 16, 16])})]
        els += [pieza((x, 11.6, z), (x + 2.6, 12.6, z + 2.6), '#acero') for x in (1, 12.4) for z in (1, 12.4)]
        if s:
            els.append(box((-0.01, 0, -0.01), (16.01, 12, 16.01), {f: fc('#brillo', uv=[0, 4, 16, 16], glow=True) for f in LADOS}))
        modelo('prensa_trampa' + s, tx, els)
    tx = dict(VEH, placa='prensa_trampa_placa')
    picos = [pieza((x, 15, z), (x + 1.6, 16, z + 1.6), '#acero') for x in (2.2, 7.2, 12.2) for z in (2.2, 7.2, 12.2)]
    modelo('prensa_placa', tx, [pieza((0.5, 12.4, 0.5), (15.5, 15, 15.5), '#aviso', up=fc('#placa', uv=[0, 0, 16, 16]), down='#osc')] + picos)
    modelo('prensa_vastago', tx, prisma_y(2.2, 0, 16, '#tubo_a') + [pieza((x, 0, z), (x + 1.2, 16, z + 1.2), '#acero') for x in (1.7, 13.1) for z in (1.7, 13.1)])
    blockstate('prensa_trampa', {'variants': {f'activa={str(on).lower()},facing={f}': {'model': B('prensa_trampa' + ('_on' if on else '')), **g}
                                              for on in (False, True) for f, g in GIROS6.items()}})
    d = json.load(open(f'{px.OUT}/models/block/prensa_trampa_on.json')); c = json.load(open(f'{px.OUT}/models/block/prensa_placa.json'))
    d['elements'] += c['elements']; d['textures'].update({k: v for k, v in c['textures'].items() if k not in d['textures']})
    model('prensa_trampa_item', d); objeto('prensa_trampa', 'prensa_trampa_item')


# ====================================================================== puente levadizo (delante es -z: la fila de arriba de la textura)
def tablero(atras, delante, izq, der, abajo=False):
    t = Tex()
    for y in range(16):
        tabla = y // 4
        for x in range(16):
            k = 4 + (h2(tabla, 1, 1630) > 0.5) - (h2(x // 3, y, 1631 + tabla) > 0.72) + (h2(x, y, 1632) > 0.9)
            if y % 4 == 0:
                k += 1
            if y % 4 == 3:
                k = 1
            t.px(x, y, R(WOOD, max(0, k - (1 if abajo else 0))))
    # largueros de acero cada medio bloque, con remaches
    for x in (4, 11):
        t.vline(x - 1, 0, 15, R(GRAPH, 2)); t.vline(x, 0, 15, R(STEEL, 6)); t.vline(x + 1, 0, 15, R(STEEL, 4))
        for y in (1, 5, 9, 13):
            t.px(x, y, R(STEEL, 9))
    if not izq:
        t.rect(0, 0, 1, 15, R(STEEL, 5)); t.vline(2, 0, 15, R(GRAPH, 1))
    if not der:
        t.rect(14, 0, 15, 15, R(STEEL, 5)); t.vline(13, 0, 15, R(GRAPH, 1))
    if not delante:
        for y in range(3):
            for x in range(16):
                t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
        t.hline(0, 15, 3, R(GRAPH, 1))
    if not atras:
        t.rect(0, 12, 15, 15, R(STEEL, 5)); t.hline(0, 15, 12, R(STEEL, 8)); t.hline(0, 15, 15, R(GRAPH, 2))
        for x in (2, 6, 10, 14):
            t.px(x - 1, 14, R(STEEL, 9)); t.px(x, 14, R(GRAPH, 1))
    return t


def build_puente():
    var = {}
    for p in range(16):
        a, d, i, r = bool(p & 1), bool(p & 2), bool(p & 4), bool(p & 8)
        save(tablero(a, d, i, r), f'puente_levadizo_{p}')
        # por debajo se ve del revés de arriba abajo
        els = [box((0, 10, 0), (16, 16, 16), {'up': fc('#t', uv=[0, 0, 16, 16]), 'down': fc('#t', uv=[0, 16, 16, 0]),
                                              'north': fc('#lado', 'north', uv=[0, 5, 16, 11]), 'south': fc('#lado', 'south', uv=[0, 5, 16, 11]),
                                              'west': fc('#lado', 'west', uv=[0, 5, 16, 11]), 'east': fc('#lado', 'east', uv=[0, 5, 16, 11])}),
               pieza((2.6, 8.6, 0), (5, 10, 16), '#osc'), pieza((11, 8.6, 0), (13.4, 10, 16), '#osc')]
        if not i:
            els.append(pieza((0, 16, 0), (1.6, 17.4, 16), '#acero'))
        if not r:
            els.append(pieza((14.4, 16, 0), (16, 17.4, 16), '#acero'))
        if not a:
            els.append(pieza((1.6, 11, 12.6), (14.4, 16.6, 15.4), '#tubo_a'))
        modelo(f'puente_levadizo_{p}', dict(VEH, t=f'puente_levadizo_{p}', lado='vehiculo_oscuro', particle='puente_levadizo_15'), els)
        for f, y in rot_facing().items():
            var[f'facing={f},pieza={p}'] = {'model': B(f'puente_levadizo_{p}'), **({'y': y} if y else {})}
    blockstate('puente_levadizo', {'variants': var})
    objeto('puente_levadizo', 'puente_levadizo_0', {'rotation': [30, 225, 0], 'translation': [0, -1, 0], 'scale': [0.7, 0.7, 0.7]})
    model('hoja_puente', {'textures': {'particle': V('puente_levadizo_15')}})
    blockstate('hoja_puente', {'variants': {f'facing={f}': {'model': B('hoja_puente')} for f in rot_facing()}})


# ====================================================================== cápsula búnker
def casco_tex(cual):
    """Paneles claros con juntas oscuras; el zócalo y las esquinas, en grafito."""
    if cual in ('zocalo', 'esquina', 'suelo'):
        t = plancha(GRAPH, 6, 1640 + len(cual))
        if cual == 'zocalo':
            t.hline(0, 15, 2, R(GRAPH, 1)); t.hline(0, 15, 3, R(CYAN, 7)); t.hline(0, 15, 4, R(CYAN, 5)); t.hline(0, 15, 5, R(GRAPH, 1))
            for x in range(16):
                for y in (12, 13, 14):
                    t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
        elif cual == 'esquina':
            for x in (4, 11):
                t.vline(x, 0, 15, R(GRAPH, 1)); t.vline(x + 1, 0, 15, R(GRAPH, 8))
            for y in (3, 11):
                t.rect(7, y, 8, y + 1, R(STEEL, 9))
        else:
            for y in range(2, 14):
                for x in range(2, 14):
                    if (x + 2 * (y // 2)) % 4 == 0:
                        t.px(x, y, R(GRAPH, 8 if y % 2 == 0 else 4))
        return t
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BLANCO, 6 if h2(x, y, 1650) > 0.12 else 5))
    t.border(0, 0, 15, 15, R(BLANCO, 8), R(BLANCO, 3))
    t.border(1, 1, 14, 14, R(BLANCO, 4), R(BLANCO, 7))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(GRAPH, 3))
    if cual == 'pared':
        t.rect(4, 6, 11, 9, R(GRAPH, 3)); t.border(4, 6, 11, 9, R(GRAPH, 1), R(GRAPH, 6))
        t.hline(5, 10, 7, R(GRAPH, 5)); t.px(10, 8, R(CYAN, 7))
    elif cual == 'techo':
        for i in range(3, 13, 3):
            t.hline(3, 12, i, R(BLANCO, 3)); t.hline(3, 12, i + 1, R(BLANCO, 7))
    elif cual == 'luz':
        t.rect(3, 3, 12, 12, R(BLANCO, 9)); t.border(3, 3, 12, 12, R(GRAPH, 3), R(GRAPH, 5))
        for x in range(4, 12):
            for y in range(4, 12):
                t.px(x, y, hexc('#fff8e4') if 5 <= x <= 10 and 5 <= y <= 10 else hexc('#ffe9b0'))
    return t


def pantalla_consola(fr):
    t = Tex()
    t.rect(0, 0, 15, 15, R(CYAN, 1)); t.border(0, 0, 15, 15, R(GRAPH, 2), R(GRAPH, 5))
    # la silueta del búnker, y una barra que recorre la pantalla
    for x0, y0, x1, y1 in ((3, 4, 12, 4), (3, 11, 12, 11), (3, 4, 3, 11), (12, 4, 12, 11), (7, 8, 7, 11), (8, 8, 8, 11)):
        t.rect(x0, y0, x1, y1, R(CYAN, 7))
    y = 2 + fr % 12
    for x in range(1, 15):
        t.px(x, y, R(CYAN, 9 if t.get(x, y) == tuple(R(CYAN, 7)) else 4))
    t.px(2, 13, R(GREEN, 8)); t.px(4, 13, R(GREEN, 8 if fr % 6 < 3 else 4)); t.px(13, 13, R(HAZ, 6))
    return t


def build_capsula():
    for c in ('zocalo', 'pared', 'esquina', 'suelo', 'techo', 'luz'):
        save(casco_tex(c), 'casco_bunker_' + c)
    save(only_glow(casco_tex('zocalo'), lambda x, y: y in (3, 4)), 'casco_bunker_zocalo_brillo')
    save(only_glow(casco_tex('luz'), lambda x, y: 4 <= x <= 11 and 4 <= y <= 11), 'casco_bunker_luz_brillo')
    ent = [0, 0, 16, 16]
    for c in ('zocalo', 'pared', 'esquina', 'suelo', 'techo', 'luz'):
        tx = {'l': 'casco_bunker_' + c, 'osc': 'vehiculo_oscuro', 'particle': 'casco_bunker_' + c}
        if c == 'luz':
            tx['t'] = 'casco_bunker_techo'
        tapa = {'zocalo': '#osc', 'pared': '#l', 'esquina': '#osc'}.get(c, '#l')
        lado = {'suelo': '#osc', 'luz': '#t'}.get(c, '#l')
        els = [box((0, 0, 0), (16, 16, 16), {**{f: fc(lado, f, uv=ent) for f in LADOS}, 'up': fc('#t' if c == 'luz' else tapa, 'up', uv=ent), 'down': fc(tapa, 'down', uv=ent)})]
        if c in ('zocalo', 'luz'):
            tx['b'] = f'casco_bunker_{c}_brillo'
            els.append(box((-0.01, -0.01, -0.01), (16.01, 16.01, 16.01), {f: fc('#b', f, uv=ent, glow=True) for f in (LADOS if c == 'zocalo' else ('down',))}))
        modelo('casco_bunker_' + c, tx, els)
    tx = {'l': 'casco_bunker_pared', 'osc': 'vehiculo_oscuro', 'particle': 'casco_bunker_pared'}
    modelo('casco_bunker_rendija', tx, [
        box((0, 0, 0), (16, 7, 16), {**{f: fc('#l', f, uv=[0, 9, 16, 16]) for f in LADOS}, 'up': fc('#osc', uv=ent), 'down': fc('#l', 'down', uv=ent)}),
        box((0, 12, 0), (16, 16, 16), {**{f: fc('#l', f, uv=[0, 0, 16, 4]) for f in LADOS}, 'down': fc('#osc', uv=ent), 'up': fc('#l', 'up', uv=ent)}),
        pieza((0, 7, 0), (2, 12, 16), '#osc', sin=('up', 'down')), pieza((14, 7, 0), (16, 12, 16), '#osc', sin=('up', 'down')),
        pieza((2, 7, 7), (14, 7.6, 9), '#osc')])
    blockstate('casco_bunker', {'variants': {**{f'parte={c}': {'model': B('casco_bunker_' + c)} for c in ('zocalo', 'pared', 'esquina', 'suelo', 'techo', 'luz')},
                                             'parte=rendija_x': {'model': B('casco_bunker_rendija')}, 'parte=rendija_z': {'model': B('casco_bunker_rendija'), 'y': 90}}})
    blockstate('puerta_bunker', json.load(open(f'{px.OUT}/blockstates/puerta_blindada.json')))

    save(strip([pantalla_consola(i) for i in range(12)]), 'consola_bunker_pantalla', anim={'frametime': 3})
    tx = dict(VEH, blanco='casco_bunker_pared', pan='consola_bunker_pantalla', verde='luz_verde', ambar='luz_ambar', particle='casco_bunker_pared')
    g = giro('x', -22.5, (8, 11, 8))
    modelo('consola_bunker', tx, [
        pieza((1.4, 0, 3), (14.6, 1.4, 14.6), '#osc'), pieza((2.4, 1.4, 4.4), (13.6, 9, 13.6), '#blanco', off=(2, 2)), pieza((6.6, 3, 4.2), (9.4, 7, 4.4), '#aviso'),
        pieza((1.6, 9, 3), (14.4, 11, 14.6), '#osc', rot=g), pieza((2.6, 11, 4), (13.4, 11.4, 13), '#graf', rot=g, up=fc('#pan', uv=[0, 0, 16, 16], glow=True)),
        pieza((1.8, 11, 13.2), (14.2, 14.6, 14.4), '#blanco', off=(1, 1)), pieza((3, 14.6, 13.4), (4.2, 15.4, 14.2), '#verde', brillo='todo'), pieza((11.8, 14.6, 13.4), (13, 15.4, 14.2), '#ambar', brillo='todo')])
    blockstate('consola_bunker', {'variants': {f'facing={f}': {'model': B('consola_bunker'), **({'y': y} if y else {})} for f, y in rot_facing().items()}})

    # la cápsula cerrada
    tx = dict(VEH, blanco='casco_bunker_techo', verde='luz_verde')
    els = prisma_y(3.6, 3.4, 12.6, '#blanco') + prisma_y(3.9, 6.6, 9.4, '#osc') + prisma_y(3.98, 7.6, 8.4, '#cian', brillo='todo') + prisma_y(3.9, 2.4, 3.6, '#aviso') + prisma_y(3.9, 12.4, 13.6, '#aviso')
    els += prisma_y(2.6, 1.2, 2.4, '#osc') + prisma_y(2.6, 13.6, 14.6, '#osc') + [pieza((7.2, 14.6, 7.2), (8.8, 15.6, 8.8), '#cian', brillo='todo')]
    els += [pieza((3.6, 4, 7.2), (4.4, 12, 8.8), '#graf'), pieza((11.6, 4, 7.2), (12.4, 12, 8.8), '#graf')]
    modelo('capsula_rodando', tx, els)
    item_model('capsula_bunker', {'parent': B('capsula_rodando'), 'display': dict(MANO, gui={'rotation': [20, 30, -35], 'translation': [0, 0, 0], 'scale': [1.15, 1.15, 1.15]})})


def build_v7():
    build_boton(); build_suelo_falso(); build_prensa(); build_puente(); build_capsula()


if __name__ == '__main__':
    build_v7(); print('hecho')

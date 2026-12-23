"""Texturas y modelos de Voltaje: Defensa 0.3.0 (tercera parte): silo de misiles, torreta para trenes, búnker, cámaras, cuartel,
estación blindada, granadas, escudo y objetos.
    python3 arte_defensa_v5.py
"""
from arte_defensa_v4 import *
from arte_v14 import rot_facing

HORMI = ramp('#24262a', '#303338', '#3d4147', '#4b5057', '#5a6068', '#6a7079', '#7b828b', '#8d949d', '#a0a7af', '#b5bbc2')


def mancha(x, y, seed):
    """Suciedad suave que se repite cada 48 px."""
    return h2((x // 5) % 9, (y // 6) % 8, seed) * 0.6 + h2((x // 2) % 24, (y // 2) % 24, seed + 1) * 0.4


# ====================================================================== silo: textura unida de 3x3
def silo_lado():
    """Una cara entera (48x48): hormigón entre nervios de acero, escalerilla en medio y franja de aviso arriba."""
    def dentro(t):
        for y in range(48):
            for x in range(48):
                t.px(x, y, R(HORMI, 4 + (1 if mancha(x, y, 1400) > 0.66 else -1 if mancha(x, y, 1400) < 0.3 else 0) + (1 if h2(x, y, 1401) > 0.93 else 0)))
        # juntas del encofrado, que casan al repetir la fila de en medio
        for y in (15, 31):
            t.hline(0, 47, y, R(HORMI, 2)); t.hline(0, 47, y + 1, R(HORMI, 6))
        for y in (8, 24, 40):
            for x in (8, 12, 35, 39):
                t.px(x, y, R(HORMI, 1)); t.px(x, y + 1, R(HORMI, 7))
        # dos nervios de acero de arriba abajo
        for x0 in (15, 30):
            for y in range(48):
                for i, k in enumerate((9, 6, 2)):
                    t.px(x0 + i, y, R(STEEL, k + (1 if h2(x0 + i, y, 1402) > 0.9 else 0)))
            for y in range(4, 48, 8):
                t.px(x0 + 1, y, R(STEEL, 11)); t.px(x0 + 1, y + 1, R(STEEL, 3))
        # el canal de la escalerilla
        t.rect(18, 0, 29, 47, R(GRAPH, 3))
        t.vline(18, 0, 47, R(GRAPH, 1)); t.vline(29, 0, 47, R(GRAPH, 6))
        for x in (20, 27):
            t.vline(x, 0, 47, R(STEEL, 8)); t.vline(x + 1, 0, 47, R(STEEL, 3))
        for y in range(1, 48, 4):
            t.hline(20, 28, y, R(STEEL, 9)); t.hline(21, 27, y + 1, R(STEEL, 3))
        # franja de aviso arriba
        for y in range(5, 11):
            for x in list(range(5, 15)) + list(range(33, 43)):
                t.px(x, y, R(HAZ, 5 if y < 8 else 4) if ((x + y) // 3) % 2 else R(GRAPH, 1))
        for x0, x1 in ((5, 14), (33, 42)):
            t.hline(x0, x1, 11, R(HORMI, 2))
        # rejillas de ventilación abajo
        for x0 in (6, 34):
            t.rect(x0, 36, x0 + 7, 42, R(GRAPH, 1))
            for y in (37, 39, 41):
                t.hline(x0, x0 + 7, y, R(STEEL, 7)); t.hline(x0, x0 + 7, y + 1, R(STEEL, 3))
            t.border(x0 - 1, 35, x0 + 8, 43, R(STEEL, 8), R(STEEL, 3))
    return grande(dentro, base=7, ancho=4, seed=1403)


def silo_techo():
    def dentro(t):
        for y in range(48):
            for x in range(48):
                t.px(x, y, R(HORMI, 5 + (1 if mancha(x, y, 1405) > 0.66 else -1 if mancha(x, y, 1405) < 0.3 else 0)))
        # aro de aviso alrededor de la compuerta
        for y in range(48):
            for x in range(48):
                dx, dy = abs(x - 23.5), abs(y - 23.5)
                d = max(dx, dy, (dx + dy) * 0.74)
                if 8 <= d < 10.5 or (max(dx, dy) >= 8 and d < 10.5):
                    t.px(x, y, R(STEEL, 9 if x + y < 47 else 5))
                elif 10.5 <= d < 14.5:
                    t.px(x, y, R(HAZ, 5) if ((x + y) // 4) % 2 else R(GRAPH, 1))
                elif 14.5 <= d < 15.5:
                    t.px(x, y, R(HORMI, 2))
        # cuatro focos de aviso, uno por esquina
        for x, y in ((8, 8), (36, 8), (8, 36), (36, 36)):
            t.rect(x - 1, y - 1, x + 4, y + 4, R(STEEL, 3)); t.rect(x, y, x + 3, y + 3, R(RED, 5)); t.rect(x, y, x + 1, y + 1, R(RED, 8))
    return grande(dentro, base=7, ancho=4, seed=1406)


def silo_suelo():
    def dentro(t):
        cepillado(t, 0, 0, 47, 47, HORMI, 3, seed=1407)
        for i in range(5, 43):
            t.px(i, i, R(HORMI, 5)); t.px(47 - i, i, R(HORMI, 5))
    return grande(dentro, base=6, ancho=4, seed=1408)


def silo_dentro():
    """Las paredes del pozo: acero negro con cables y una tira de luz ámbar."""
    t = Tex()
    brushed(t, 0, 0, 15, 15, GRAPH, 3, 1409)
    for x, k in ((0, 5), (5, 1), (10, 1), (15, 1)):
        t.vline(x, 0, 15, R(GRAPH, k))
    for x in (2, 13):
        for y in range(16):
            t.px(x, y, R(COPPER, 6 if y % 4 else 3)); t.px(x + 1, y, R(COPPER, 3))
    t.vline(7, 2, 13, R(AMBER, 9)); t.vline(8, 2, 13, R(AMBER, 7))
    t.hline(6, 9, 1, R(STEEL, 7)); t.hline(6, 9, 14, R(STEEL, 3))
    return t


def compuerta_top():
    """Las dos hojas cerradas. Se ve igual girada media vuelta, así cada hoja lleva la misma mitad."""
    t = Tex()
    for y in range(16):
        for x in range(8, 16):
            t.px(x, y, R(STEEL, 6 + (1 if h2(x, y, 1410) > 0.85 else 0)))
    t.vline(8, 0, 15, R(STEEL, 9)); t.vline(15, 0, 15, R(STEEL, 3)); t.hline(8, 15, 0, R(STEEL, 9)); t.hline(8, 15, 15, R(STEEL, 2))
    for y in range(2, 14):
        for x in range(10, 14):
            t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
    t.border(9, 1, 14, 14, R(STEEL, 3), R(STEEL, 9))
    for y in range(16):
        for x in range(8):
            t.a[y, x] = t.a[15 - y, 15 - x]
    t.vline(7, 0, 15, R(GRAPH, 0))
    return t


def ventana_silo(on, fr=0):
    """La consola del silo: pantalla con el mapa y la mira, y botones debajo."""
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 5, 1411)
    recess(t, 1, 1, 14, 10, GLASS, 1)
    if on:
        for y in range(2, 10):
            for x in range(2, 14):
                n = h2(x // 3, y // 2, 1412)
                t.px(x, y, R(GREEN, 2 if n < 0.5 else 3))
        cx, cy = 9, 5
        for x in range(2, 14):
            if (x + fr) % 2 == 0:
                t.px(x, cy, R(RED, 6))
        for y in range(2, 10):
            if (y + fr) % 2 == 0:
                t.px(cx, y, R(RED, 6))
        t.border(cx - 2 + fr % 2, cy - 2 + fr % 2, cx + 2 - fr % 2, cy + 2 - fr % 2, R(RED, 8))
        t.px(4, 8, R(AMBER, 9)); t.px(cx, cy, R(RED, 9))
    # botones: el gordo es el de lanzar
    t.rect(1, 11, 14, 14, R(GRAPH, 3)); t.hline(1, 14, 11, R(GRAPH, 1))
    for i, x in enumerate((2, 4, 6)):
        t.px(x, 12, R((GREEN, AMBER, CYAN)[i], 8 if on and (fr + i) % 3 else 4)); t.px(x, 13, R(STEEL, 6))
    t.rect(10, 12, 13, 13, R(RED, 7 if on and fr % 4 < 2 else 5)); t.hline(10, 13, 12, R(RED, 8)); t.px(9, 12, R(HAZ, 5)); t.px(9, 13, R(HAZ, 5))
    return t


def prisma_y(r, y0, y1, tex, **otras):
    """Un prisma de ocho lados de pie, centrado en (8, 8)."""
    s = r * math.tan(math.pi / 8)
    els = []
    for i, g in enumerate((0, 45)):
        rot = giro('y', g, (8, 8, 8)) if g else None
        e = 0.004 * i
        els += [pieza((8 - r, y0, 8 - s), (8 + r, y1 + e, 8 + s), tex, rot=rot, **otras),
                pieza((8 - s, y0, 8 - r), (8 + s, y1 + e + 0.002, 8 + r), tex, rot=rot, **otras)]
    return els


def fuselaje(r, base, seed, r2, letra=None, bandas=()):
    """La piel del misil: planchas con remaches y bandas de color."""
    t = metal(r, base, seed)
    t.hline(0, 15, 0, R(r, base + 2)); t.hline(0, 15, 15, R(r, base - 2)); t.hline(0, 15, 8, R(r, base - 2))
    for x in range(1, 16, 3):
        t.px(x, 1, R(r, base + 3)); t.px(x, 9, R(r, base + 3))
    for y in bandas:
        t.hline(0, 15, y, R(r2, 6)); t.hline(0, 15, y + 1, R(r2, 4))
    return t


def trebol():
    """El trébol de la radiación en amarillo y negro."""
    t = Tex(16, 16, R(HAZ, 5))
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - 8, y + 0.5 - 8
            d, a = math.hypot(dx, dy), math.atan2(dy, dx)
            if d < 1.5 or (2.4 < d < 6.4 and math.cos(3 * (a + math.pi / 2)) < -0.0):
                t.px(x, y, R(GRAPH, 1))
    t.border(0, 0, 15, 15, R(GRAPH, 1))
    return t


def llama_misil(fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x, (y + fr * 3) % 16, 1420)
            t.px(x, y, R(FIRE, 8 + int(3 * n)))
    return t


def misil_silo(nombre, piel, punta, extra=()):
    """42 px de alto: tobera, cuerpo, aletas y ojiva. Lo dibuja el silo y también sirve de objeto."""
    tx = dict(BASE_TEX, piel=piel, punta=punta, rojo='luz_roja', trebol='misil_trebol', verde='luz_verde', aviso='aviso', fuego='luz_fuego')
    els = [pieza((5.5, -16, 5.5), (10.5, -13, 10.5), '#graf', down=fc('#fuego', uv=[0, 0, 5, 5], glow=True))]
    els += prisma_y(4.6, -13, -9, '#osc')
    els += prisma_y(5, -9, 3, '#piel') + prisma_y(5, 3, 14.5, '#piel')
    els += prisma_y(5.2, 2.4, 3.6, '#acero') + prisma_y(5.2, 13.6, 14.6, '#acero')
    # la ojiva, que se estrecha
    for r, a, b in ((4.8, 14.6, 17), (4.2, 17, 19.5), (3.4, 19.5, 22), (2.4, 22, 24), (1.3, 24, 25.6)):
        els += prisma_y(r, a, b, '#punta')
    # cuatro aletas abajo y otras cuatro pequeñas arriba
    for a, b in (((12.6, -15, 7.5), (16.2, -8, 8.5)), ((-0.2, -15, 7.5), (3.4, -8, 8.5)), ((7.5, -15, 12.6), (8.5, -8, 16.2)), ((7.5, -15, -0.2), (8.5, -8, 3.4)),
                 ((12.6, -8, 7.5), (14.6, -4, 8.5)), ((1.4, -8, 7.5), (3.4, -4, 8.5)), ((7.5, -8, 12.6), (8.5, -4, 14.6)), ((7.5, -8, 1.4), (8.5, -4, 3.4)),
                 ((12.8, 9, 7.6), (14.6, 12, 8.4)), ((1.4, 9, 7.6), (3.2, 12, 8.4)), ((7.6, 9, 12.8), (8.4, 12, 14.6)), ((7.6, 9, 1.4), (8.4, 12, 3.2))):
        els.append(pieza(a, b, '#punta'))
    els += list(extra)
    modelo(f'{nombre}_silo', tx, els)
    # el objeto: el mismo misil, tumbado en diagonal
    item_model(nombre, {'parent': B(f'{nombre}_silo'), 'display': {
        'gui': {'rotation': [0, 0, -45], 'translation': [1, 1, 0], 'scale': [0.42, 0.42, 0.42]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 5, 0], 'scale': [0.3, 0.3, 0.3]},
        'fixed': {'rotation': [0, 0, -45], 'translation': [1, 1, 0], 'scale': [0.4, 0.4, 0.4]},
        'thirdperson_righthand': {'rotation': [75, 0, 0], 'translation': [0, 3, 1], 'scale': [0.35, 0.35, 0.35]},
        'firstperson_righthand': {'rotation': [10, 45, -20], 'translation': [0, 3, 0], 'scale': [0.3, 0.3, 0.3]},
        'firstperson_lefthand': {'rotation': [10, 45, 20], 'translation': [0, 3, 0], 'scale': [0.3, 0.3, 0.3]}}})


def build_silo():
    trocear(silo_lado(), 'carcasa_silo', 'lado'); trocear(silo_techo(), 'carcasa_silo', 'top'); trocear(silo_suelo(), 'carcasa_silo', 'bottom')
    save(silo_dentro(), 'silo_dentro')

    def tile(tipo, a, b):
        return f'carcasa_silo_{tipo}{c3(a)}{c3(b)}'
    for i in range(64):
        cx, cy, cz = i % 4, (i // 4) % 4, i // 16
        tex, caras = {'particle': tile('lado', 0, 1)}, {}
        for f in FACES:
            ext, tipo, a, b = cara(f, cx, cy, cz)
            k = f'{tipo}{a}{b}' if ext else 'dentro'
            tex[k] = tile(tipo, a, b) if ext else 'silo_dentro'
            caras[f] = fc('#' + k, f)
        modelo(f'carcasa_silo_p{i}', tex, [box((0, 0, 0), (16, 16, 16), caras)], rt=None)
    v = {f'parte={i}': {'model': B(f'carcasa_silo_p{i}')} for i in range(64)}
    v['parte=64'] = {'model': B('carcasa_silo')}
    blockstate('carcasa_silo', {'variants': v})
    # suelta: un bloque de hormigón con su marco
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HORMI, 4 + (1 if h2(x, y, 1415) > 0.85 else -1 if h2(x, y, 1415) < 0.12 else 0)))
    t.border(3, 3, 12, 12, R(HORMI, 2), R(HORMI, 7))
    for y in range(6, 10):
        for x in range(4, 12):
            t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
    save(t, 'carcasa_silo_suelta')
    framed_model('carcasa_silo', {f: 'carcasa_silo_suelta' for f in FACES} | {'particle': 'carcasa_silo_suelta'})
    objeto('carcasa_silo', 'carcasa_silo')

    # el controlador: suelto y dentro del silo (la misma pared, con la consola)
    save(ventana_silo(False), 'silo_misiles_front'); save(strip([ventana_silo(True, i) for i in range(4)]), 'silo_misiles_front_on', anim={'frametime': 6})
    save(strip([only_glow(ventana_silo(True, i), lambda x, y: y in range(2, 10) and x in range(2, 14) or y == 12) for i in range(4)]), 'silo_misiles_brillo',
         anim={'frametime': 6})
    var = {}
    for on in (False, True):
        s = '_on' if on else ''
        framed_model('silo_misiles' + s, {'north': 'silo_misiles_front' + s, **{f: 'carcasa_silo_suelta' for f in ('south', 'east', 'west', 'up', 'down')},
                                          'particle': 'carcasa_silo_suelta'}, overlays={'north': 'silo_misiles_brillo'} if on else None)
        els = [box((0, 0, 0), (16, 16, 16), {'north': fc('#pared', 'north'), **{f: fc('#dentro', f) for f in FACES if f != 'north'}}),
               pieza((0.5, 1, -1), (15.5, 15, 0), '#acero', sin=('south',), north=fc('#front', uv=[0, 0, 16, 16])),
               pieza((0.2, 14.4, -1.6), (15.8, 15.6, 0), '#osc', sin=('south',)), pieza((0.2, 0.4, -1.6), (15.8, 1.6, 0), '#aviso', sin=('south',))]
        tx = {'pared': 'carcasa_silo_lado11', 'dentro': 'silo_dentro', 'front': 'silo_misiles_front' + s, 'acero': 'acero', 'osc': 'acero_oscuro', 'aviso': 'aviso',
              'particle': 'carcasa_silo_lado01'}
        if on:
            tx['luz'] = 'silo_misiles_brillo'
            els.append(box((0.5, 1, -1.01), (15.5, 15, -1), {'north': fc('#luz', uv=[0, 0, 16, 16], glow=True)}))
        modelo('silo_misiles_formado' + s, tx, els)
        for f, y in rot_facing().items():
            for formado in (False, True):
                m = {'model': B('silo_misiles' + ('_formado' if formado else '') + s)}
                if y:
                    m['y'] = y
                var[f'activa={str(on).lower()},facing={f},formado={str(formado).lower()}'] = m
    blockstate('silo_misiles', {'variants': var}); objeto('silo_misiles', 'silo_misiles_on')

    # la compuerta
    save(compuerta_top(), 'compuerta_silo_top')
    framed_model('compuerta_silo', {'up': 'compuerta_silo_top', **{f: 'carcasa_silo_suelta' for f in ('north', 'south', 'east', 'west')}, 'down': 'silo_dentro',
                                    'particle': 'carcasa_silo_suelta'})
    objeto('compuerta_silo', 'compuerta_silo')
    modelo('compuerta_silo_cerrada', {'top': 'compuerta_silo_top', 'dentro': 'silo_dentro', 'particle': 'compuerta_silo_top'}, [
        box((0, 14, 0), (16, 16, 16), {'up': fc('#top', 'up'), 'down': fc('#top')}),
        box((0, 0, 0), (16, 14, 16), {f: fc('#dentro', f) for f in LADOS})])
    pared = []
    for a, b, dentro in (((0, 0, 0), (1, 16, 16), 'east'), ((15, 0, 0), (16, 16, 16), 'west'), ((1, 0, 0), (15, 16, 1), 'south'), ((1, 0, 15), (15, 16, 16), 'north')):
        pared.append(box(a, b, {dentro: fc('#dentro', uv=[0, 0, 16, 16]), 'up': fc('#aviso')}))
    modelo('compuerta_silo_abierta', {'dentro': 'silo_dentro', 'aviso': 'aviso', 'particle': 'compuerta_silo_top'}, pared)
    blockstate('compuerta_silo', {'variants': {
        'formada=false,abierta=false': {'model': B('compuerta_silo')}, 'formada=true,abierta=false': {'model': B('compuerta_silo_cerrada')},
        'formada=false,abierta=true': {'model': B('compuerta_silo_abierta')}, 'formada=true,abierta=true': {'model': B('compuerta_silo_abierta')}}})
    # una hoja: la bisagra en (8, 8, 8) y la hoja hacia la izquierda
    modelo('silo_hoja', {'top': 'compuerta_silo_top', 'acero': 'acero', 'osc': 'acero_oscuro', 'aviso': 'aviso', 'particle': 'acero'}, [
        pieza((0, 6, 0), (8, 8, 16), '#acero', up=fc('#top', uv=[8, 0, 16, 16]), down=fc('#osc', uv=[0, 0, 8, 16]), west=fc('#aviso', uv=[0, 0, 16, 2])),
        pieza((1.5, 5.2, 3), (7, 6, 4.6), '#osc'), pieza((1.5, 5.2, 11.4), (7, 6, 13), '#osc'),
        pieza((7.2, 7.4, 1), (8.6, 8.6, 4), '#osc'), pieza((7.2, 7.4, 12), (8.6, 8.6, 15), '#osc')])

    # los misiles
    save(fuselaje(OLIVA, 5, 1421, HAZ, bandas=(4, 12)), 'misil_piel_explosiva'); save(fuselaje(HAZ, 5, 1422, GRAPH, bandas=(6,)), 'misil_punta_explosiva')
    save(fuselaje(CERAM, 6, 1423, RED, bandas=(3, 11)), 'misil_piel_incendiaria'); save(fuselaje(RED, 5, 1424, FIRE, bandas=(6,)), 'misil_punta_incendiaria')
    save(fuselaje(CERAM, 6, 1425, GRAPH, bandas=(12,)), 'misil_piel_nuclear'); save(fuselaje(GRAPH, 4, 1426, HAZ, bandas=(3, 11)), 'misil_punta_nuclear')
    save(trebol(), 'misil_trebol')
    misil_silo('misil_explosivo', 'misil_piel_explosiva', 'misil_punta_explosiva')
    fuego = []
    for a, b in (((13, 5, 6.6), (14, 12, 9.4)), ((2, 5, 6.6), (3, 12, 9.4))):
        fuego.append(pieza(a, b, '#fuego', brillo='todo'))
    misil_silo('misil_incendiario', 'misil_piel_incendiaria', 'misil_punta_incendiaria', fuego)
    nuc = [box((5, 5.4, 2.9), (11, 11.4, 13.1), {f: fc('#trebol', uv=[0, 0, 16, 16]) for f in ('north', 'south')}),
           box((2.9, 5.4, 5), (13.1, 11.4, 11), {f: fc('#trebol', uv=[0, 0, 16, 16]) for f in ('east', 'west')})]
    nuc += prisma_y(5.12, 0, 1, '#verde', brillo='todo') + prisma_y(5.12, -7, -6, '#verde', brillo='todo')
    misil_silo('misil_nuclear', 'misil_piel_nuclear', 'misil_punta_nuclear', nuc)


# ====================================================================== torreta para trenes
def build_tren():
    save(plancha(BRASS, 5, 1430), 'laton_blindado')
    t = metal(GRAPH, 4, 1431)
    for y in range(16):
        for x in range(16):
            if dist(x, y) < 6.5:
                t.px(x, y, R(BRASS, 7 if dist(x, y) > 5.2 else 4 if dist(x, y) > 1.6 else 9))
    save(t, 'tambor')
    cab = [
        cubo((5, 10.8, 4.5), (11, 15.4, 12), '#blin'), cubo((5.4, 15.4, 5.5), (10.6, 16.2, 11), '#osc'),
        cubo((5.4, 11.2, 12), (10.6, 15, 13.4), '#graf'),
        # escudo de latón delante, con hueco para los cañones
        cubo((3.2, 9.6, 3.4), (5.4, 17, 4.4), '#blin'), cubo((10.6, 9.6, 3.4), (12.8, 17, 4.4), '#blin'), cubo((5.4, 15.6, 3.4), (10.6, 17.6, 4.4), '#blin'),
        # tambor de munición a cada lado
        box((3.4, 10.8, 6.4), (5, 15.2, 10.8), {f: fc('#tambor', uv=[1, 1, 15, 15]) for f in ('east', 'west')} | {f: fc('#osc', uv=[0, 0, 2, 5]) for f in ('up', 'down', 'north', 'south')}),
        box((11, 10.8, 6.4), (12.6, 15.2, 10.8), {f: fc('#tambor', uv=[1, 1, 15, 15]) for f in ('east', 'west')} | {f: fc('#osc', uv=[0, 0, 2, 5]) for f in ('up', 'down', 'north', 'south')}),
        cubo((7.4, 16.2, 8), (8.6, 18.2, 9.2), '#graf'), cubo((7.5, 17, 7.9), (8.5, 18, 8), '#rojo', glow=True)]
    torreta('torreta_tren', BRASS, 5, cab, {'blin': 'laton_blindado', 'tambor': 'tambor', 'rojo': 'luz_roja'}, extra=canones(), seed=1432)


# ====================================================================== búnker
def cristal(arr, aba, izq, der, esq=(True, True, True, True)):
    """Cristal gordo: marco de acero solo donde se acaba. esq: ¿hay cristal en la esquina ai, ad, bi, bd? (si no, un remate)."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, (118, 176, 190, 46))
    # reflejos en diagonal, siempre en el mismo sitio
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            if d in (4, 5, 6) or d == 9:
                t.a[y, x] = (196, 232, 240, 74 if d != 5 else 92)

    def marco(x, y, d, luz):
        t.a[y, x] = R(STEEL, (9 if luz else 5) if d == 0 else (6 if luz else 7) if d == 1 else 2)
    for y in range(16):
        for x in range(16):
            ds = []
            if arr: ds.append((y, True))
            if izq: ds.append((x, True))
            if aba: ds.append((15 - y, False))
            if der: ds.append((15 - x, False))
            if ds:
                d, luz = min(ds)
                if d < 3:
                    marco(x, y, d, luz)
    # remates en las esquinas de dentro
    for i, (cx, cy) in enumerate(((0, 0), (15, 0), (0, 15), (15, 15))):
        libre = not (arr if i < 2 else aba) and not (izq if i % 2 == 0 else der)
        if libre and not esq[i]:
            for y in range(3):
                for x in range(3):
                    marco(abs(cx - x), abs(cy - y), max(x, y), i < 2)
    # tornillos
    for x, y, a, b in ((1, 1, arr, izq), (14, 1, arr, der), (1, 14, aba, izq), (14, 14, aba, der)):
        if a and b:
            t.a[y, x] = R(STEEL, 12)
    return t


def indice_ct(up, down, left, right, tl, tr, bl, br):
    """La casilla que elige Create para cada combinación de vecinos (AllCTTypes.OMNIDIRECTIONAL)."""
    x = up * 1 + down * 2
    y = left * 1 + right * 2
    b = 4 - (up + down + left + right)
    if b == 0:
        x += tr + 2 * tl; y += 2 * br + bl
    if b == 1:
        if not right and (tl or bl): y, x = 4, -1 + bl + tl * 2
        if not left and (tr or br): y, x = 5, -1 + br + tr * 2
        if not down and (tl or tr): y, x = 6, -1 + tl + tr * 2
        if not up and (bl or br): y, x = 7, -1 + bl + br * 2
    if b == 2 and ((up and left and tl) or (down and left and bl) or (up and right and tr) or (down and right and br)):
        x += 3
    return x + 8 * y


def build_bunker():
    save(cristal(True, True, True, True), 'cristal_blindado')
    hoja = Tex(128, 128)
    for n in range(256):
        up, down, left, right, tl, tr, bl, br = ((n >> i) & 1 for i in range(8))
        # las esquinas solo cuentan si están sus dos lados
        if (tl and not (up and left)) or (tr and not (up and right)) or (bl and not (down and left)) or (br and not (down and right)):
            continue
        i = indice_ct(up, down, left, right, tl, tr, bl, br)
        t = cristal(not up, not down, not left, not right, (tl, tr, bl, br))
        hoja.a[(i // 8) * 16:(i // 8) * 16 + 16, (i % 8) * 16:(i % 8) * 16 + 16] = t.a
    save(hoja, 'cristal_blindado_unido')
    model('cristal_blindado', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': V('cristal_blindado')}})
    blockstate('cristal_blindado', {'variants': {'': {'model': B('cristal_blindado')}}}); objeto('cristal_blindado', 'cristal_blindado')

    # aspillera: blindaje con una ranura a la altura de los ojos
    t = plancha(STEEL, 5, 1440)
    t.rect(1, 3, 14, 8, R(STEEL, 4)); t.border(1, 3, 14, 8, R(STEEL, 9), R(STEEL, 2)); t.hline(2, 13, 10, R(HAZ, 5)); t.hline(2, 13, 11, R(GRAPH, 1))
    for x in range(2, 14, 4):
        t.hline(x, x + 1, 10, R(GRAPH, 1)); t.hline(x + 2, x + 3, 11, R(HAZ, 4))
    save(t, 'aspillera_frente'); save(plancha(STEEL, 5, 1441), 'blindaje')
    c = [box((0, 0, 0), (16, 8, 16), {**{f: fc('#frente', f, uv=[0, 8, 16, 16]) for f in ('north', 'south')}, **{f: fc('#b', f, uv=[0, 8, 16, 16]) for f in ('east', 'west')},
                                      'down': fc('#b', 'down'), 'up': fc('#osc')}),
         box((0, 12, 0), (16, 16, 16), {**{f: fc('#frente', f, uv=[0, 0, 16, 4]) for f in ('north', 'south')}, **{f: fc('#b', f, uv=[0, 0, 16, 4]) for f in ('east', 'west')},
                                        'up': fc('#b', 'up'), 'down': fc('#osc')})]
    for x0, x1, lado, otro in ((0, 2, 'east', 'west'), (14, 16, 'west', 'east')):
        c.append(box((x0, 8, 0), (x1, 12, 16), {**{f: fc('#frente', f, uv=[x0, 4, x1, 8]) for f in ('north', 'south')}, lado: fc('#osc', uv=[0, 0, 16, 4]), otro: fc('#b', otro, uv=[0, 4, 16, 8])}))
    # un labio que sobresale por las dos caras
    for z0, z1 in ((-0.8, 0), (16, 16.8)):
        c += [pieza((1, 12, z0), (15, 13.2, z1), '#acero'), pieza((1, 6.8, z0), (15, 8, z1), '#acero'), pieza((0.6, 6.8, z0), (2, 13.2, z1), '#acero'), pieza((14, 6.8, z0), (15.4, 13.2, z1), '#acero')]
    modelo('aspillera', {'frente': 'aspillera_frente', 'b': 'blindaje', 'osc': 'acero_oscuro', 'acero': 'acero', 'particle': 'blindaje'}, c)
    blockstate('aspillera', {'variants': {f'facing={f}': {'model': B('aspillera'), **({'y': y} if y else {})} for f, y in rot_facing().items()}})
    objeto('aspillera', 'aspillera')

    # trampilla: el modelo de las del juego
    t = plancha(STEEL, 5, 1442)
    t.border(2, 2, 13, 13, R(STEEL, 3), R(STEEL, 8))
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 3 < d < 4.4:
                t.px(x, y, R(BRASS, 8 if x + y < 15 else 5))
            elif d <= 3 and (x in (7, 8) or y in (7, 8)):
                t.px(x, y, R(BRASS, 6))
    for x in range(3, 13):
        t.px(x, 1, R(HAZ, 5) if (x // 2) % 2 else R(GRAPH, 1)); t.px(x, 14, R(HAZ, 5) if (x // 2) % 2 else R(GRAPH, 1))
    save(t, 'trampilla_blindada')
    for s in ('bottom', 'top', 'open'):
        model(f'trampilla_blindada_{s}', {'parent': f'minecraft:block/template_orientable_trapdoor_{s}', 'render_type': 'minecraft:cutout',
                                          'textures': {'texture': V('trampilla_blindada')}})
    var = {}
    for f, y in {'north': 0, 'east': 90, 'south': 180, 'west': 270}.items():
        for mitad in ('bottom', 'top'):
            for ab in (False, True):
                m = {'model': B('trampilla_blindada_' + ('open' if ab else mitad))}
                yy = (y + 180) % 360 if ab and mitad == 'top' else y
                if ab and mitad == 'top':
                    m['x'] = 180
                if yy:
                    m['y'] = yy
                var[f'facing={f},half={mitad},open={str(ab).lower()}'] = m
    blockstate('trampilla_blindada', {'variants': var}); objeto('trampilla_blindada', 'trampilla_blindada_bottom')

    # rejilla: como los barrotes del juego, pero gorda y con tornillos
    t = Tex()
    for y in range(16):
        for x in range(16):
            vert, hor = x % 4 in (1, 2), y % 5 in (0, 1)
            if vert or hor:
                k = 7 if vert else 5
                k += 2 if (vert and x % 4 == 1) or (hor and not vert and y % 5 == 0) else -1
                t.px(x, y, R(STEEL, k + (2 if vert and hor and x % 4 == 1 and y % 5 == 0 else 0)))
    save(t, 'rejilla_blindada')
    t2 = metal(STEEL, 5, 1443); t2.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 3)); save(t2, 'rejilla_blindada_canto')
    partes = ('post', 'post_ends', 'cap', 'cap_alt', 'side', 'side_alt')
    for p in partes:
        model(f'rejilla_blindada_{p}', {'parent': f'minecraft:block/iron_bars_{p}', 'render_type': 'minecraft:cutout_mipped',
                                        'textures': {'bars': V('rejilla_blindada'), 'edge': V('rejilla_blindada_canto'), 'particle': V('rejilla_blindada')}})

    def cuando(*si):
        return {f: 'true' if f in si else 'false' for f in ('north', 'east', 'south', 'west')}
    M = lambda p, y=0: {'model': B(f'rejilla_blindada_{p}'), **({'y': y} if y else {})}
    blockstate('rejilla_blindada', {'multipart': [
        {'apply': M('post_ends')}, {'when': cuando(), 'apply': M('post')},
        {'when': cuando('north'), 'apply': M('cap')}, {'when': cuando('east'), 'apply': M('cap', 90)},
        {'when': cuando('south'), 'apply': M('cap_alt')}, {'when': cuando('west'), 'apply': M('cap_alt', 90)},
        {'when': {'north': 'true'}, 'apply': M('side')}, {'when': {'east': 'true'}, 'apply': M('side', 90)},
        {'when': {'south': 'true'}, 'apply': M('side_alt')}, {'when': {'west': 'true'}, 'apply': M('side_alt', 90)}]})
    item_model('rejilla_blindada', {'parent': 'minecraft:item/generated', 'textures': {'layer0': V('rejilla_blindada')}})


# ====================================================================== estación blindada (carga el mecha y el tanque)
def estacion_top(on, fr=0):
    t = plancha(GRAPH, 4, 1450)
    for y in range(16):
        for x in range(16):
            m = min(x, y, 15 - x, 15 - y)
            d = dist(x, y)
            if m == 1:
                t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
            elif 3.4 < d < 5.4:
                k = int((math.atan2(y - 7.5, x - 7.5) / math.tau * 8 + fr) % 8)
                t.px(x, y, R(CYAN, (9 if k < 2 else 7 if k < 4 else 5) if on else 2))
            elif d < 1.8:
                t.px(x, y, R(CYAN, 8 if on else 3))
            elif d < 3.4:
                t.px(x, y, R(GRAPH, 2))
    return t


def build_estacion():
    save(estacion_top(False), 'estacion_blindada_top'); save(strip([estacion_top(True, i) for i in range(8)]), 'estacion_blindada_top_on', anim={'frametime': 2})
    save(strip([only_glow(estacion_top(True, i), lambda x, y: dist(x, y) < 1.8 or 3.4 < dist(x, y) < 5.4) for i in range(8)]), 'estacion_blindada_brillo', anim={'frametime': 2})
    t = metal(STEEL, 5, 1451)
    t.hline(0, 15, 11, R(STEEL, 10)); t.hline(0, 15, 15, R(STEEL, 2))
    for x in range(16):
        t.px(x, 13, R(HAZ, 5) if (x // 2) % 2 else R(GRAPH, 1))
    save(t, 'estacion_blindada_lado')
    for s in ('', '_on'):
        els = [box((0, 0, 0), (16, 4, 16), {'up': fc('#top', 'up'), 'down': fc('#osc', 'down'), **{f: fc('#lado', f, uv=[0, 12, 16, 16]) for f in LADOS}})]
        for x in (0, 13):
            for z in (0, 13):
                els += [pieza((x, 4, z), (x + 3, 5, z + 3), '#acero'), pieza((x + 0.9, 5, z + 0.9), (x + 2.1, 5.4, z + 2.1), '#luz', brillo='todo' if s else ())]
        els += [pieza((5.5, 4, 5.5), (10.5, 4.6, 10.5), '#graf', sin=('down', 'up')), box((5.5, 4, 5.5), (10.5, 4.6, 10.5), {'up': fc('#top', uv=[5.5, 5.5, 10.5, 10.5])})]
        tx = {'top': 'estacion_blindada_top' + s, 'lado': 'estacion_blindada_lado', 'osc': 'acero_oscuro', 'acero': 'acero', 'graf': 'grafito',
              'luz': 'luz_cian' if s else 'luz_apagada', 'particle': 'estacion_blindada_lado'}
        if s:
            tx['br'] = 'estacion_blindada_brillo'
            els.append(box((0, 4.01, 0), (16, 4.02, 16), {'up': fc('#br', uv=[0, 0, 16, 16], glow=True)}))
            els.append(box((5.5, 4.6, 5.5), (10.5, 4.61, 10.5), {'up': fc('#br', uv=[5.5, 5.5, 10.5, 10.5], glow=True)}))
        modelo('estacion_blindada' + s, tx, els)
    blockstate('estacion_blindada', {'variants': {'activa=false': {'model': B('estacion_blindada')}, 'activa=true': {'model': B('estacion_blindada_on')}}})
    objeto('estacion_blindada', 'estacion_blindada_on')


# ====================================================================== cámaras y monitor
def lente():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(GRAPH, 6) if d > 7 else R(GRAPH, 1) if d > 5.6 else R(BLUE, 2) if d > 4 else R(BLUE, 4) if d > 2 else R(CYAN, 6))
    t.rect(5, 4, 6, 5, R(CYAN, 10)); t.px(9, 10, R(PURPLE, 7))
    return t


ESCENAS = (("aaaaaa", "aaabba", "abbbbb", "cccccc", "cdcccc"), ("aaaaaa", "eeaaee", "eeaaee", "ccfccc", "cccccc"),
           ("eeeeee", "eggeee", "eggehe", "cccchc", "cccccc"), ("aaaaaa", "aafaaa", "aafabb", "ccffcc", "dccccc"))
TONO = {'a': 3, 'b': 5, 'c': 4, 'd': 7, 'e': 2, 'f': 8, 'g': 9, 'h': 6}


def monitor_frente(on, fr=0):
    """Cuatro pantallas pequeñas, cada una con su escena, y una banda que baja."""
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 4, 1460)
    for i, (x0, y0) in enumerate(((1, 1), (9, 1), (1, 8), (9, 8))):
        x1, y1 = x0 + 5, y0 + 4
        t.border(x0 - 1, y0 - 1, x1 + 1, y1 + 1, R(GRAPH, 1), R(STEEL, 8))
        for y in range(5):
            for x in range(6):
                if on:
                    k = TONO[ESCENAS[i][y][x]] + (1 if (y + i) % 8 == fr % 8 else 0)
                    t.px(x0 + x, y0 + y, R(RED if i == 3 and fr % 8 < 4 and ESCENAS[i][y][x] == 'f' else GREEN if i % 3 else CYAN, k))
                else:
                    t.px(x0 + x, y0 + y, R(GLASS, 1 + (1 if x + y == 3 else 0)))
    t.hline(1, 14, 14, R(GRAPH, 3))
    for i, x in enumerate((2, 4, 6)):
        t.px(x, 14, R((GREEN, AMBER, RED)[i], 8 if on else 3))
    t.hline(10, 13, 14, R(STEEL, 9))
    return t


def build_camaras():
    save(lente(), 'camara_lente')
    save(plancha(CERAM, 5, 1461), 'camara_carcasa')
    tx = dict(BASE_TEX, blanca='camara_carcasa', lente='camara_lente', rojo='luz_roja', piloto='luz_apagada')
    # la cabeza: gira sobre (8, 8, 8) y mira al sur
    modelo('camara_cabeza', tx, [
        pieza((5.6, 6.4, 3.4), (10.4, 10.6, 12), '#blanca'), pieza((5.2, 10.6, 3), (10.8, 11.2, 13.6), '#osc'),                 # con su visera
        pieza((6, 6.6, 12), (10, 10.4, 13), '#graf', south=fc('#lente', uv=[0, 0, 16, 16])),
        pieza((5.5, 6.2, 5), (10.5, 6.4, 11), '#acero'), pieza((7, 6.8, 2.4), (9, 8.8, 3.4), '#graf'),
        pieza((10.2, 9.8, 12.2), (11, 10.6, 13), '#graf', south=fc('#rojo', uv=[4, 4, 8, 8]))])
    # el soporte, para una cámara que mira al norte: la placa en la pared de detrás y el brazo
    for s in ('', '_on'):
        t2 = dict(tx, piloto='luz_verde' if s else 'luz_apagada')
        modelo('camara_vigilancia' + s, t2, [
            pieza((4.5, 4, 15), (11.5, 13, 16), '#acero'), pieza((5.2, 4.8, 14.4), (10.8, 12.2, 15), '#osc'),
            pieza((7, 5, 9), (9, 6.6, 14.6), '#graf'), pieza((7.2, 5, 7.2), (8.8, 6.4, 9), '#acero'),
            pieza((9.4, 10.6, 14.2), (10.4, 11.6, 14.4), '#piloto', brillo='todo' if s else ()),
            pieza((5.6, 5.2, 14.2), (6.4, 6, 14.4), '#laton'), pieza((9.6, 5.2, 14.2), (10.4, 6, 14.4), '#laton')])
        # en el techo (la cabeza cuelga); la del suelo es la misma del revés
        modelo('camara_vigilancia_techo' + s, t2, [
            pieza((4, 15, 4), (12, 16, 12), '#acero'), pieza((5, 14.2, 5), (11, 15, 11), '#osc'), pieza((7, 10.6, 7), (9, 14.2, 9), '#graf'),
            pieza((4.6, 14.6, 7.5), (5, 15, 8.5), '#piloto', brillo='todo' if s else ())])
        modelo('camara_vigilancia_suelo' + s, t2, [
            pieza((4, 0, 4), (12, 1, 12), '#acero'), pieza((5, 1, 5), (11, 1.8, 11), '#osc'), pieza((7, 1.8, 7), (9, 8.2, 9), '#graf'),
            pieza((4.6, 1, 7.5), (5, 1.4, 8.5), '#piloto', brillo='todo' if s else ())])
    var = {}
    for on in (False, True):
        s = '_on' if on else ''
        a = f'activa={str(on).lower()},facing='
        for f, y in rot_facing().items():
            var[a + f] = {'model': B('camara_vigilancia' + s), **({'y': y} if y else {})}
        var[a + 'down'] = {'model': B('camara_vigilancia_techo' + s)}; var[a + 'up'] = {'model': B('camara_vigilancia_suelo' + s)}
    blockstate('camara_vigilancia', {'variants': var})
    # el objeto: soporte y cabeza juntos (la cabeza, girada para mirar al norte)
    d = json.load(open(f'{px.OUT}/models/block/camara_vigilancia_on.json')); c = json.load(open(f'{px.OUT}/models/block/camara_cabeza.json'))
    otra = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'up', 'down': 'down'}
    for e in c['elements']:
        a, b = e['from'], e['to']
        e['from'], e['to'] = [16 - b[0], a[1], 16 - b[2]], [16 - a[0], b[1], 16 - a[2]]
        e['faces'] = {otra[k]: v for k, v in e['faces'].items()}
    d['elements'] += c['elements']; d['textures'].update({k: v for k, v in c['textures'].items() if k not in d['textures']})
    d['display'] = {'gui': {'rotation': [30, 45, 0], 'translation': [0, -0.5, 0], 'scale': [0.95, 0.95, 0.95]}}
    model('camara_vigilancia_item', d); objeto('camara_vigilancia', 'camara_vigilancia_item')

    save(monitor_frente(False), 'monitor_camaras_front'); save(strip([monitor_frente(True, i) for i in range(8)]), 'monitor_camaras_front_on', anim={'frametime': 4})
    save(strip([only_glow(monitor_frente(True, i), lambda x, y: (x in range(1, 7) or x in range(9, 15)) and (y in range(1, 6) or y in range(8, 13)) or y == 14 and x in (2, 4, 6))
                for i in range(8)]), 'monitor_camaras_brillo', anim={'frametime': 4})
    lado = plancha(STEEL, 4, 1462)
    for y in (4, 6, 10, 12):
        t = lado; t.hline(4, 11, y, R(GRAPH, 1)); t.hline(4, 11, y + 1, R(STEEL, 7))
    save(lado, 'monitor_camaras_lado')
    var = {}
    for on in (False, True):
        s = '_on' if on else ''
        framed_model('monitor_camaras' + s, {'north': 'monitor_camaras_front' + s, **{f: 'monitor_camaras_lado' for f in ('south', 'east', 'west')}, 'up': 'blindaje', 'down': 'blindaje',
                                             'particle': 'monitor_camaras_lado'}, overlays={'north': 'monitor_camaras_brillo'} if on else None)
        for f, y in rot_facing().items():
            var[f'activa={str(on).lower()},facing={f}'] = {'model': B('monitor_camaras' + s), **({'y': y} if y else {})}
    blockstate('monitor_camaras', {'variants': var}); objeto('monitor_camaras', 'monitor_camaras_on')


# ====================================================================== cuartel de robots
def cuartel_lado(on, fr=0):
    """La puerta del taller: persiana con la silueta de un robot y dos barras de luz."""
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 4, 1470)
    recess(t, 3, 2, 12, 14, GRAPH, 2)
    for y in range(3, 14):
        t.hline(4, 11, y, R(GRAPH, 4 if y % 3 == 0 else 3 if y % 3 == 1 else 1))
    # el robot
    c = lambda k: R(CYAN if on else STEEL, k if on else k - 1)
    t.rect(6, 4, 9, 6, c(6)); t.px(7, 5, c(10)); t.px(8, 5, c(10)); t.rect(5, 8, 10, 10, c(5)); t.rect(7, 8, 8, 9, c(8 if fr % 4 < 2 else 6))
    t.vline(4, 8, 10, c(4)); t.vline(11, 8, 10, c(4)); t.vline(6, 11, 13, c(5)); t.vline(9, 11, 13, c(5)); t.hline(7, 8, 7, c(4))
    for x in (1, 14):
        for y in range(3, 14):
            t.px(x, y, R(AMBER, (9 if (y + fr) % 4 == 0 else 6) if on else 2))
    t.hline(3, 12, 1, R(HAZ, 5)); t.hline(3, 12, 15, R(GRAPH, 1))
    for x in range(3, 13, 4):
        t.hline(x, x + 1, 1, R(GRAPH, 1))
    return t


def cuartel_top(on, fr=0):
    t = plancha(OLIVA, 5, 1471)
    recess(t, 3, 3, 12, 12, GRAPH, 2)
    # una estrella
    for y, f in enumerate(("....##....", "....##....", "...####...", "##########", ".########.", "..######..", "..######..", ".###..###.", ".##....##.", "..........")):
        for x, ch in enumerate(f):
            if ch == '#':
                t.px(3 + x, 3 + y, R(AMBER, (9 if (x + y + fr) % 8 == 0 else 7) if on else 3))
    return t


def build_cuartel():
    L = lambda x, y: x in (1, 14) and 3 <= y <= 13 or 4 <= x <= 11 and 4 <= y <= 13 and (x, y) in SILUETA
    SILUETA = {(x, y) for y in range(16) for x in range(16) if cuartel_lado(True).get(x, y)[2] > 100 and cuartel_lado(True).get(x, y)[0] < 170}
    T = lambda x, y: 3 <= x <= 12 and 3 <= y <= 12 and cuartel_top(True).get(x, y)[0] > 150
    maquina('cuartel_robots', cuartel_lado(False), strip([cuartel_lado(True, i) for i in range(4)]), cuartel_top(False), strip([cuartel_top(True, i) for i in range(8)]),
            plancha(STEEL, 4, 1472), glow_lado=strip([only_glow(cuartel_lado(True, i), L) for i in range(4)]),
            glow_top=strip([only_glow(cuartel_top(True, i), T) for i in range(8)]), anim={'frametime': 5}, anim_top={'frametime': 3})


# ====================================================================== granadas y escudo
MANO = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 2.5, 1], 'scale': [0.6, 0.6, 0.6]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.75, 0.75, 0.75]},
        'firstperson_lefthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.75, 0.75, 0.75]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.6, 0.6, 0.6]},
        'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1.1, 1.1, 1.1]}}


def granada_tex(r, base, seed):
    """Fundición a cuadros, como las de verdad."""
    t = metal(r, base, seed)
    for i in range(1, 16, 3):
        t.vline(i, 0, 15, R(r, base - 2)); t.hline(0, 15, i, R(r, base - 2))
    for y in range(2, 16, 3):
        for x in range(2, 16, 3):
            t.px(x, y, R(r, base + 2))
    return t


def build_granadas():
    t = Tex()
    for y in range(16):
        for x in range(16):
            if 6.4 < dist(x, y) < 7.9:
                t.px(x, y, R(PURPLE, 9 if (x + y) % 3 else 7))
    save(t, 'granada_aro')
    for n, r, k, luz in (('explosiva', OLIVA, 4, 'luz_roja'), ('congelante', HIELO, 5, 'luz_hielo'), ('electrica', STEEL, 5, 'luz_cian'), ('gravedad', MORADO, 4, 'luz_morada')):
        save(granada_tex(r, k, 1480 + len(n)), f'granada_{n}')
        els = prisma_y(2.7, 4, 5, '#c') + prisma_y(3.3, 5, 9.6, '#c') + prisma_y(2.7, 9.6, 10.6, '#c') + prisma_y(3.42, 6.6, 7.8, '#luz', brillo='todo')
        els += [pieza((6.8, 10.6, 6.8), (9.2, 12, 9.2), '#acero'), pieza((7.2, 12, 7.2), (8.8, 12.8, 8.8), '#graf'),
                pieza((7.3, 12, 8.8), (8.7, 12.7, 11.2), '#acero'), pieza((7.3, 7, 11), (8.7, 12.7, 11.6), '#acero', rot=giro('x', -22.5, (8, 12.7, 11.3))),     # la palanca
                pieza((4.4, 11, 7.7), (6.8, 11.4, 8.3), '#laton'), pieza((4.2, 9.6, 7.7), (4.7, 12.6, 8.3), '#laton'), pieza((2.4, 9.6, 7.7), (2.9, 12.6, 8.3), '#laton'),
                pieza((2.9, 9.4, 7.7), (4.2, 9.9, 8.3), '#laton'), pieza((2.9, 12.3, 7.7), (4.2, 12.8, 8.3), '#laton')]
        if n == 'gravedad':     # dos aros cruzados alrededor
            for a in (22.5, -22.5):
                els.append(box((1.6, 7.2, 1.6), (14.4, 7.21, 14.4), {c: fc('#aro', uv=[0, 0, 16, 16], glow=True) for c in ('up', 'down')}, rot=giro('z', a, (8, 7.2, 8))))
        if n == 'electrica':
            for x, z in ((4, 7.6), (11.2, 7.6), (7.6, 4), (7.6, 11.2)):
                els.append(pieza((x, 4.6, z), (x + 0.8, 9.4, z + 0.8), '#laton'))
        if n == 'congelante':
            for x, z, a in ((3.6, 7.2, 22.5), (10.8, 7.2, -22.5)):
                els.append(pieza((x, 4.4, z), (x + 1.6, 6.6, z + 1.6), '#luz', brillo='todo', rot=giro('z', a, (x + 0.8, 5.5, 8))))
        modelo(f'granada_{n}_volando', dict(BASE_TEX, c=f'granada_{n}', luz=luz, laton='laton', aro='granada_aro'), els)
        item_model(f'granada_{n}', {'parent': B(f'granada_{n}_volando'), 'display': {**MANO, 'gui': {'rotation': [20, 215, -12], 'translation': [0.5, 0, 0], 'scale': [1.45, 1.45, 1.45]}}})


def escudo_frente(on, fr=0):
    """32x32 con el escudo de 12x22 pintado arriba a la izquierda: panel de energía con un rayo y marco de acero."""
    t = Tex(32, 32)
    for y in range(22):
        for x in range(12):
            d = min(x, 11 - x, y, 21 - y)
            if d == 0:
                t.px(x, y, R(STEEL, 9 if x == 0 or y == 0 else 4))
            elif d == 1:
                t.px(x, y, R(STEEL, 5))
            elif d == 2:
                t.px(x, y, R(GRAPH, 1))
            else:
                n = h2(x, (y + fr * 2) % 22, 1490)
                t.px(x, y, R(CYAN, (4 if on else 2) + (1 if n > 0.7 else 0) + (1 if (y + fr) % 5 == 0 else 0)))
    rayo = ((7, 4), (6, 5), (6, 6), (5, 7), (5, 8), (4, 9), (5, 10), (6, 10), (7, 10), (6, 11), (6, 12), (5, 13), (5, 14), (4, 15), (4, 16))
    for x, y in rayo:
        t.px(x, y, R(CYAN, 10 if on else 8)); t.px(x + 1, y, R(CYAN, 9 if on else 6))
    for x, y in ((1, 1), (10, 1), (1, 20), (10, 20), (1, 10), (10, 10)):
        t.px(x, y, R(BRASS, 8))
    return t


def build_escudo():
    save(escudo_frente(False), 'escudo_electrico'); save(strip([escudo_frente(True, i) for i in range(6)]), 'escudo_electrico_on', anim={'frametime': 2})
    F = lambda x0, y0, x1, y1: [x0 / 2, y0 / 2, x1 / 2, y1 / 2]
    DER = {'thirdperson_righthand': {'rotation': [0, 90, 0], 'translation': [10, 6, -4], 'scale': [1, 1, 1]},
           'thirdperson_lefthand': {'rotation': [0, 90, 0], 'translation': [10, 6, 12], 'scale': [1, 1, 1]},
           'firstperson_righthand': {'rotation': [0, 180, 5], 'translation': [-10, 2, -10], 'scale': [1.25, 1.25, 1.25]},
           'firstperson_lefthand': {'rotation': [0, 180, 5], 'translation': [10, 0, -10], 'scale': [1.25, 1.25, 1.25]},
           'gui': {'rotation': [15, -25, -5], 'translation': [2, 3, 0], 'scale': [0.65, 0.65, 0.65]},
           'fixed': {'rotation': [0, 180, 0], 'translation': [-4.5, 4.5, -5], 'scale': [0.55, 0.55, 0.55]},
           'ground': {'rotation': [0, 0, 0], 'translation': [2, 4, 2], 'scale': [0.25, 0.25, 0.25]}}
    BLO = dict(DER, **{'thirdperson_righthand': {'rotation': [45, 135, 0], 'translation': [3.51, 11, -2], 'scale': [1, 1, 1]},
                       'thirdperson_lefthand': {'rotation': [45, 135, 0], 'translation': [13.51, 3, 5], 'scale': [1, 1, 1]},
                       'firstperson_righthand': {'rotation': [0, 180, -5], 'translation': [-15, 5, -11], 'scale': [1.25, 1.25, 1.25]},
                       'firstperson_lefthand': {'rotation': [0, 180, -5], 'translation': [5, 5, -11], 'scale': [1.25, 1.25, 1.25]}})
    for s, disp in (('', DER), ('_on', BLO)):
        els = [box((-6, -11, 1), (6, 11, 2), {'south': fc('#f', uv=F(0, 0, 12, 22), glow=bool(s)), 'north': fc('#f', uv=F(0, 0, 12, 22)),
                                              'up': fc('#acero', uv=[0, 0, 12, 1]), 'down': fc('#acero', uv=[0, 0, 12, 1]),
                                              'east': fc('#acero', uv=[0, 0, 1, 16]), 'west': fc('#acero', uv=[0, 0, 1, 16])}),
               # marco con relieve
               pieza((-6.4, 9, 0.6), (6.4, 11.4, 2.6), '#acero'), pieza((-6.4, -11.4, 0.6), (6.4, -9, 2.6), '#acero'),
               pieza((-6.4, -9, 0.6), (-4.6, 0, 2.4), '#acero'), pieza((-6.4, 0, 0.6), (-4.6, 9, 2.4), '#acero'), pieza((4.6, -9, 0.6), (6.4, 0, 2.4), '#acero'), pieza((4.6, 0, 0.6), (6.4, 9, 2.4), '#acero'),
               pieza((-2, 9.4, 2.6), (2, 11, 3), '#aviso'), pieza((-2, -11, 2.6), (2, -9.4, 3), '#aviso')]
        for x in (-6, 4.8):
            for y in (-10.6, 9.4):
                els.append(pieza((x, y, 2.6), (x + 1.2, y + 1.2, 3.1), '#luz', brillo='todo' if s else ()))
        # el asa y la batería, por detrás
        els += [pieza((-1, -3, -4), (1, 3, -3), '#graf'), pieza((-1, 3, -4), (1, 4, 1), '#osc'), pieza((-1, -4, -4), (1, -3, 1), '#osc'),
                pieza((-3.4, 4.6, -1), (3.4, 8, 1), '#graf'), pieza((-2.4, 5.4, -1.2), (2.4, 7.2, -1), '#luz', brillo='todo' if s else ())]
        els = [{**e, 'faces': {k: {a: b for a, b in v.items() if a != 'cullface'} for k, v in e['faces'].items()}} for e in els]
        modelo('escudo_electrico' + s, dict(BASE_TEX, f='escudo_electrico' + s, luz='luz_cian'), els)
        extra = {} if s else {'overrides': [{'predicate': {'blocking': 1}, 'model': 'voltaje_defensa:item/escudo_electrico_on'}]}
        item_model('escudo_electrico' + s, {'parent': B('escudo_electrico' + s), 'gui_light': 'front', 'display': disp, **extra})


# ====================================================================== objetos planos
P3 = dict(P2, w=R(CYAN, 5), W=R(CYAN, 8), g=R(GREEN, 6), G=R(GREEN, 8), i=R(BLUE, 3), I=R(BLUE, 6), j=R(BRASS, 5), J=R(BRASS, 8), l=R(GOLD, 7), L=R(GOLD, 5), m=R(RED, 4), M=R(RED, 6))
PLANO = ["................", "..IIIIIIIIIIII..", ".IiiiiiiiiiiiiI.", ".IiQiiiiiiiQiiI.", ".IiiQQQQQQQQiiI.", ".IiiQiiiiiiQiiI.", ".IiiQiMMiiiQiiI.", ".IiiQiMMiiiQiiI.",
         ".IiiQiiiiWiQiiI.", ".IiiQiiiiiiQiiI.", ".IiiQQQQQQQQiiI.", ".IiQiiiiiiiQiiI.", ".IiiiiiiiiiiiiI.", "..IIIIIIIIIIII..", "................", "................"]
BALIZA = ["......MMMM......", ".....MmRRmM.....", ".....MRQQRM.....", ".....MmRRmM.....", "......MMMM......", ".......SS.......", "......HSSs......", ".....HSnnSs.....",
          ".....SnGGns.....", ".....SnGGns.....", ".....SSnnSs.....", "....yyyyyyyy....", "...nyynnyynny...", "..SSSSSSSSSSSs..", "..ssssssssssss..", "................"]
PLACA = ["................", "..sSSSSSSSSSSs..", "..SnnnnnnnnnnS..", ".JSnwwwwwwwwnSJ.", "..SnwWWWWWWwnS..", ".JSnwWQQQQWwnSJ.", "..SnwWQWWQWwnS..", ".JSnwWQWWQWwnSJ.",
         "..SnwWQQQQWwnS..", ".JSnwWWWWWWwnSJ.", "..SnwwwwwwwwnS..", "..SnnnnnnnnnnS..", "..sSSSSSSSSSSs..", "...J.J.J.J.J....", "...J.J.J.J.J....", "................"]
MEDALLA = ["...MM.QQ.MM.....", "...MM.QQ.MM.....", "...MM.QQ.MM.....", "....MMQQMM......", ".....MQQM.......", "......LL........", "....LLllLL......", "...LllQQllL.....",
           "..LllmmmmllL....", "..LlmMWWMmlL....", "..LlmMWWMmlL....", "..LllmmmmllL....", "...LllllllL.....", "....LLllLL......", "......LL........", "................"]


def icono_vehiculo(cual):
    """El icono de 32x32 sale de dibujar el modelo entero. Si no está el dibujante, se queda el que hay."""
    try:
        import iconos_vehiculos
    except ImportError:
        return
    iconos_vehiculos.guardar(cual, f'{px.OUT}/textures/item/{cual}.png')


def build_objetos3():
    for n, filas in (('plano_patrulla', PLANO), ('baliza_refuerzos', BALIZA), ('placa_nucleo', PLACA), ('medalla_defensor', MEDALLA)):
        save(icono(filas, P3), n, 'item'); objeto(n)
    for n in ('medico_asedio', 'saboteador', 'gusano_acero'):
        item_model(f'{n}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
    for n in ('mecha', 'tanque'):
        icono_vehiculo(n); objeto(n)


def build_v5():
    build_bunker(); build_silo(); build_tren(); build_estacion(); build_camaras(); build_cuartel(); build_granadas(); build_escudo(); build_objetos3()


if __name__ == '__main__':
    build_v4(); build_v5()
    print('hecho')

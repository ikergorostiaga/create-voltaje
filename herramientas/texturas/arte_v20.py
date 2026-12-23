"""Texturas y modelos de la v0.20: tubos para viajar y su estación, nevera, tele con sus canales, equipo de sonido y altavoz.
    python3 arte_v20.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, anim_glow, only_glow
from arte_granja import led, blockstate
from arte_v11 import dist
from arte_v14 import simple_model, todas
from arte_v17 import GRAFITO
from arte_v19 import ROT4, ROT6
from piezas import pieza, giro
import math
import os

B = lambda n, **k: dict({'model': f'voltaje:block/{n}'}, **{a: v for a, v in k.items() if v})
MADERA = ramp('#160c07', '#24150c', '#352012', '#472c19', '#5a3a22', '#6f4a2d', '#855b39', '#9c6e48', '#b4865c', '#cda277')


# ====================================================================== tubos
def cristal_tubo():
    """Casi transparente, con reflejos a lo largo: desde dentro hay que ver lo de fuera."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = 34 + (40 if x in (4, 5) else 0) + (22 if x == 7 else 0) + (14 if (x * 3 + y) % 23 == 0 else 0)
            t.px(x, y, (150, 222, 240, a) if x not in (4, 5) else (214, 246, 255, a))
    return t


def aro_tubo(on=False):
    """El aro de metal de cada tramo, visto por fuera: acero con una rayita de luz."""
    t = metal_liso(STEEL, 7, 2000)
    for y in range(0, 16, 4):
        t.hline(0, 15, y, R(STEEL, 9)); t.hline(0, 15, y + 1, R(CYAN, 8)); t.hline(0, 15, y + 2, R(STEEL, 5)); t.hline(0, 15, y + 3, R(STEEL, 3))
    return t


def metal_liso(r, base, seed):
    t = Tex(); brushed(t, 0, 0, 15, 15, r, base, seed=seed); return t


def octo_tubo(r, z0, z1, tex, grueso, **o):
    """Tubo de ocho lados a lo largo de z, con el eje en el centro del bloque."""
    s = r * math.tan(math.pi / 8)
    els = []
    for g in (0, 45):
        rot = giro('z', g, (8, 8, 8)) if g else None
        els += [pieza((8 - s, 8 + r - grueso, z0), (8 + s, 8 + r, z1), tex, rot=rot, sin=('north', 'south', 'east', 'west') if o.get('fino') else (), brillo=o.get('brillo', ())),
                pieza((8 - s, 8 - r, z0), (8 + s, 8 - r + grueso, z1), tex, rot=rot, sin=('north', 'south', 'east', 'west') if o.get('fino') else (), brillo=o.get('brillo', ())),
                pieza((8 + r - grueso, 8 - s, z0), (8 + r, 8 + s, z1), tex, rot=rot, sin=('north', 'south', 'up', 'down') if o.get('fino') else (), brillo=o.get('brillo', ())),
                pieza((8 - r, 8 - s, z0), (8 - r + grueso, 8 + s, z1), tex, rot=rot, sin=('north', 'south', 'up', 'down') if o.get('fino') else (), brillo=o.get('brillo', ()))]
    return els


def build_tubo():
    save(cristal_tubo(), 'tubo_viaje_cristal'); save(aro_tubo(), 'tubo_viaje_aro')
    save(metal_liso(STEEL, 6, 2001), 'tubo_viaje_metal')
    luz = Tex(); luz.rect(0, 0, 15, 15, R(CYAN, 8)); luz.hline(0, 15, 0, R(CYAN, 10)); save(luz, 'tubo_viaje_luz')
    tx = {'particle': 'tubo_viaje_metal', 'c': 'tubo_viaje_cristal', 'm': 'tubo_viaje_metal', 'l': 'tubo_viaje_luz'}
    recto = octo_tubo(7.4, 1.2, 14.8, '#c', 0.2, fino=True)
    for z0, z1, l0, l1 in ((0, 1.2, 0.9, 1.5), (14.8, 16, 14.5, 15.1)):
        recto += octo_tubo(7.9, z0, z1, '#m', 0.9)
        recto += octo_tubo(7.6, l0, l1, '#l', 0.5, brillo='todo')
    # el raíl de abajo, por donde corre el aire
    recto += [pieza((6.6, 0.75, 0), (9.4, 1.2, 16), '#m')]
    simple_model('tubo_viaje_recto', tx, recto, rt='minecraft:translucent')
    # curvas y cruces: una caja de cristal con las aristas de metal, y en cada boca un aro redondo
    f = lambda: {c: fc('#m', uv=[0, 0, 16, 1.6]) for c in FACES}
    marco = []
    a, b = 1.6, 14.4
    for p in ((0, 0), (0, b), (b, 0), (b, b)):
        marco += [box((p[0], 0, p[1]), (p[0] + a, 16, p[1] + a), {c: fc('#m', uv=[0, 0, 1.6, 16]) for c in FACES}),
                  box((a, p[0], p[1]), (b, p[0] + a, p[1] + a), f()), box((p[0], p[1], a), (p[0] + a, p[1] + a, b), f())]
    for x, y, z in ((x, y, z) for x in (0, 16) for y in (0, 16) for z in (0, 16)):
        q = lambda v: (v - 0.05, 2.2) if v == 0 else (13.8, 16.05)
        marco.append(box([q(v)[0] for v in (x, y, z)], [q(v)[1] for v in (x, y, z)], {c: fc('#l' if False else '#m', uv=[4, 4, 6.2, 6.2]) for c in FACES}))
    simple_model('tubo_viaje_nudo', tx, marco, rt='minecraft:translucent')
    simple_model('tubo_viaje_nudo_cristal', tx, [box((a, a, 0.3), (b, b, 0.5), {'north': fc('#c'), 'south': fc('#c')}),
                 pieza((a, 7.7, 0.1), (b, 8.3, 0.7), '#m'), pieza((7.7, a, 0.1), (8.3, b, 0.7), '#m')], rt='minecraft:translucent')
    aro = octo_tubo(7.9, 0, 1.2, '#m', 1.4) + octo_tubo(7.1, 0.9, 1.5, '#l', 0.5, brillo='todo')
    simple_model('tubo_viaje_nudo_boca', tx, aro, rt='minecraft:translucent')
    mp = [{'when': {'forma': 'z'}, 'apply': B('tubo_viaje_recto')}, {'when': {'forma': 'x'}, 'apply': B('tubo_viaje_recto', y=90)}, {'when': {'forma': 'y'}, 'apply': B('tubo_viaje_recto', x=90)},
          {'when': {'forma': 'nudo'}, 'apply': B('tubo_viaje_nudo')}]
    for d, (rx, ry) in ROT6.items():
        mp += [{'when': {'forma': 'nudo', d: 'false'}, 'apply': B('tubo_viaje_nudo_cristal', x=rx, y=ry)}, {'when': {'forma': 'nudo', d: 'true'}, 'apply': B('tubo_viaje_nudo_boca', x=rx, y=ry)}]
    blockstate('tubo_viaje', {'multipart': mp})
    item_model('tubo_viaje', {'parent': 'voltaje:block/tubo_viaje_recto', 'display': {'gui': {'rotation': [20, 125, 0], 'scale': [0.62, 0.62, 0.62]}}})


def est_lado(on, fr=0, seed=2010):
    """El lado de la estación: una ventanita por la que corren flechas de luz."""
    t = base_panel(STEEL, 5, seed)
    t.border(2, 5, 13, 10, R(STEEL, 1), R(STEEL, 9)); t.rect(3, 6, 12, 9, R(CYAN, 1))
    for x in range(3, 13):
        for y in range(6, 10):
            k = (x + (fr if on else 0) + abs(y - 7.5) - 0.5) % 5
            if k < 1.6:
                t.px(x, y, R(CYAN, 9 if k < 1 else 7) if on else R(CYAN, 3))
    t.hline(3, 12, 12, R(STEEL, 2)); led(t, 12, 3, CYAN, on)
    panel_shadow(t)
    return t


def est_fondo():
    """Lo que se ve por la compuerta abierta: el tubo que se pierde."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5), (abs(x - 7.5) + abs(y - 7.5)) * 0.72)
            t.px(x, y, R(CYAN, 9) if int(d) in (4, 7) else R(GRAFITO, max(0, int(d * 0.5))))
    return t


def est_hoja(izq):
    t = metal_liso(STEEL, 6, 2012)
    t.border(0, 0, 4, 9, R(STEEL, 9), R(STEEL, 3))
    borde = 4 if izq else 0
    for y in range(10):
        t.px(borde, y, R(HAZ, 4) if (y // 2) % 2 else R(GRAFITO, 1))
    # media ventanita redonda
    for y in range(3, 7):
        for k in range(1, 3 if y in (3, 6) else 4):
            t.px(borde - k if izq else borde + k, y, R(CYAN, 6 if y < 5 else 4))
    return t


def build_estacion():
    n = 5
    lados = [est_lado(True, f) for f in range(n)]
    save(est_lado(False), 'estacion_tubo_lado'); save(strip(lados), 'estacion_tubo_lado_on', anim={'frametime': 2})
    save(anim_glow(lados, lambda x, y: 3 <= x <= 12 and 6 <= y <= 9 or (x, y) == (12, 3)), 'estacion_tubo_lado_brillo', anim={'frametime': 2})
    save(est_fondo(), 'estacion_tubo_fondo'); save(est_hoja(True), 'estacion_tubo_hoja_i'); save(est_hoja(False), 'estacion_tubo_hoja_d')
    atras = base_panel(STEEL, 5, 2011)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if 4.2 < d < 5.6:
                atras.px(x, y, R(STEEL, 9 if y < 8 else 3))
            elif d <= 4.2:
                atras.px(x, y, R(GRAFITO, 1 + (x + y) % 2))
    save(atras, 'estacion_tubo_atras')
    marco = metal_liso(STEEL, 6, 2013)
    for i in range(16):
        for y in (0, 1):
            marco.px(i, y, R(HAZ, 4) if ((i + y) // 2) % 2 else R(GRAFITO, 1))
    save(marco, 'estacion_tubo_marco')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'estacion_tubo_lado', 'l': 'estacion_tubo_lado' + s, 'g': 'estacion_tubo_lado_brillo', 'a': 'estacion_tubo_atras', 'f': 'estacion_tubo_fondo', 'm': 'estacion_tubo_marco',
              'v': 'marco', 'luz': 'tubo_viaje_luz', 'metal': 'tubo_viaje_metal'}
        els = [box((0.5, 0.5, 3), (15.5, 15.5, 15), {'north': fc('#f'), 'south': fc('#a'), 'east': fc('#l'), 'west': fc('#l'), 'up': fc('#l'), 'down': fc('#l')})]
        # aristas
        for p in ((0, 0), (0, 14), (14, 0), (14, 14)):
            els += [pieza((p[0], p[1], 0), (p[0] + 2, p[1] + 2, 16), '#metal')]
        for z in (0, 14):
            els += [pieza((2, 0, z), (14, 2, z + 2), '#metal'), pieza((2, 14, z), (14, 16, z + 2), '#metal'), pieza((0, 2, z), (2, 14, z + 2), '#metal'), pieza((14, 2, z), (16, 14, z + 2), '#metal')]
        # el marco de la compuerta, con rayas de aviso, y su luz
        els += [pieza((2, 2, 0.3), (14, 3, 3), '#m'), pieza((2, 13, 0.3), (14, 14, 3), '#m'), pieza((2, 3, 0.3), (3, 13, 3), '#m'), pieza((13, 3, 0.3), (14, 13, 3), '#m')]
        if on:
            els += [overlay((0.5, 0.5, 3), (15.5, 15.5, 15), {c: '#g' for c in ('east', 'west', 'up', 'down')}, cull=False),
                    pieza((5, 14.6, -0.2), (11, 15.4, 0.4), '#luz', brillo='todo')]
        simple_model('estacion_tubo' + s, tx, els, rt='minecraft:cutout')
    var = {}
    for f, (rx, ry) in ROT6.items():
        for on in (False, True):
            var[f'activa={str(on).lower()},facing={f}'] = B('estacion_tubo' + ('_on' if on else ''), x=rx, y=ry)
    blockstate('estacion_tubo', {'variants': var})
    hoja = lambda n, x0, x1: simple_model('estacion_tubo_hoja_' + n, {'particle': 'estacion_tubo_lado', 'h': 'estacion_tubo_hoja_' + n},
        [box((x0, 3, 1.4), (x1, 13, 2.2), {'north': fc('#h', uv=[5, 0, 0, 10] if False else [0, 0, 5, 10]), 'south': fc('#h', uv=[0, 0, 5, 10]), 'east': fc('#h', uv=[1, 0, 2, 10]), 'west': fc('#h', uv=[1, 0, 2, 10]),
              'up': fc('#h', uv=[0, 0, 5, 1]), 'down': fc('#h', uv=[0, 0, 5, 1])})], rt='minecraft:cutout')
    # visto de frente (desde el norte), la x mayor queda a la izquierda
    hoja('i', 3, 8); hoja('d', 8, 13)
    juntar_item('estacion_tubo', ['estacion_tubo_on', 'estacion_tubo_hoja_i', 'estacion_tubo_hoja_d'])


def juntar_item(nombre, modelos, dy=(0, 0, 0, 0), display=None):
    """Un modelo de objeto con varios modelos de bloque a la vez (lo que en el mundo dibuja el block entity)."""
    tex, els = {}, []
    for i, m in enumerate(modelos):
        d = json.load(open(f'{OUT}/models/block/{m}.json'))
        for k, v in d['textures'].items():
            tex[k if k == 'particle' else f'{k}{i}'] = v
        for e in d['elements']:
            e = json.loads(json.dumps(e))
            e['from'][1] += dy[i]; e['to'][1] += dy[i]
            if 'rotation' in e:
                e['rotation']['origin'][1] += dy[i]
            for fa in e['faces'].values():
                fa['texture'] = '#' + fa['texture'][1:] + str(i); fa.pop('cullface', None)
            els.append(e)
    d = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': tex, 'elements': els}
    if display:
        d['display'] = display
    item_model(nombre, d)


# ====================================================================== nevera
def esmalte(seed, alto=16, junta=None):
    """Chapa blanca lacada, con un pelo de sombra en los bordes."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CERAM, 6 + (1 if h2(x, y // 3, seed) > 0.88 else 0) - (1 if h2(x, y, seed + 1) > 0.93 else 0)))
    t.vline(0, 0, 15, R(CERAM, 7)); t.vline(15, 0, 15, R(CERAM, 4))
    return t


def nev_puerta(arriba):
    t = esmalte(2021 if arriba else 2020)
    t.vline(1, 0, 15, R(CERAM, 7))
    if arriba:
        t.hline(0, 15, 0, R(CERAM, 7))
        # pantallita con la temperatura y un par de notas pegadas con imanes
        t.rect(9, 3, 13, 6, R(CYAN, 1)); t.border(9, 3, 13, 6, R(STEEL, 4), R(STEEL, 8))
        for x, y in ((10, 4), (10, 5), (12, 4)):
            t.px(x, y, R(CYAN, 9))
        t.rect(4, 7, 6, 10, R(AMBER, 8)); t.px(5, 7, R(RED, 5)); t.hline(4, 5, 9, R(AMBER, 5))
        t.rect(8, 9, 10, 11, R(CREAM, 6)); t.px(9, 9, R(BLUE, 6)); t.px(9, 10, R(GREEN, 6)); t.px(10, 11, R(GREEN, 5)); t.px(8, 11, R(RED, 6))
    else:
        t.hline(0, 15, 15, R(CERAM, 4))
        # el cajón de abajo
        t.hline(0, 15, 9, R(CERAM, 2)); t.hline(0, 15, 10, R(CERAM, 7)); t.hline(5, 10, 11, R(STEEL, 6)); t.hline(5, 10, 12, R(STEEL, 9))
        for x in range(2, 14, 2):
            t.px(x, 14, R(STEEL, 4))
    return t


def build_nevera():
    save(esmalte(2022), 'nevera_lado'); save(nev_puerta(False), 'nevera_puerta'); save(nev_puerta(True), 'nevera_puerta_arriba')
    dentro = Tex()
    for y in range(16):
        for x in range(16):
            dentro.px(x, y, (222, 236, 242, 255) if y % 8 else (196, 214, 224, 255))
    save(dentro, 'nevera_dentro')
    estante = Tex()
    for y in range(16):
        for x in range(16):
            estante.px(x, y, (170, 214, 228, 255) if y % 4 else (236, 250, 255, 255))
    save(estante, 'nevera_estante')
    atras = base_panel(STEEL, 4, 2023)
    for y in range(3, 13, 2):
        atras.hline(3, 12, y, R(STEEL, 2)); atras.hline(3, 12, y + 1, R(STEEL, 7))
    save(atras, 'nevera_atras')
    tx = {'particle': 'nevera_lado', 'l': 'nevera_lado', 'd': 'nevera_dentro', 'e': 'nevera_estante', 'a': 'nevera_atras', 'm': 'tubo_viaje_metal', 'p': 'nevera_puerta', 'q': 'nevera_puerta_arriba', 'luz': 'tubo_viaje_luz',
          'g': 'grafito_liso'}
    save(metal_liso(GRAFITO, 3, 2024), 'grafito_liso')
    pared = lambda y0, y1: [pieza((0, y0, 4), (1.5, y1, 16), '#l', east='#d'), pieza((14.5, y0, 4), (16, y1, 16), '#l', west='#d'), pieza((1.5, y0, 14), (14.5, y1, 16), '#d', south='#a')]
    est = lambda y: pieza((1.5, y, 5), (14.5, y + 0.5, 14), '#e')
    for on in (False, True):
        s = '_on' if on else ''
        ab = pared(2, 16) + [pieza((0, 0, 4), (16, 2, 16), '#l', up='#d'), pieza((0.6, 0, 2.6), (15.4, 1.2, 4), '#g'), est(1.9), est(8.9)]
        ar = pared(0, 14.5) + [pieza((0, 14.5, 4), (16, 16, 16), '#l', down='#d'), est(-0.1), est(6.9)]
        # la luz de dentro, y el piloto de arriba
        ar += [pieza((5, 13.9, 7), (11, 14.5, 9), '#luz' if on else '#e', brillo='todo' if on else ())]
        simple_model('nevera_abajo' + s, tx, ab, rt='minecraft:cutout'); simple_model('nevera_arriba' + s, tx, ar, rt='minecraft:cutout')
    asa = lambda y0, y1, tope: [pieza((1.8, y0, 0.8), (2.9, y1, 1.5), '#m'), pieza((2, tope, 1.5), (2.7, tope + 1, 2), '#g')]
    simple_model('nevera_puerta', tx, [pieza((0.2, 1.3, 2), (15.8, 16, 4), '#l', north=fc('#p', uv=[0, 0, 16, 14.7]), south='#d')] + asa(8, 16, 8.4), rt='minecraft:cutout')
    simple_model('nevera_puerta_arriba', tx, [pieza((0.2, 0, 2), (15.8, 15.8, 4), '#l', north=fc('#q', uv=[0, 0, 16, 16]), south='#d')] + asa(0, 7, 5.6), rt='minecraft:cutout')
    var = {}
    for f, ry in ROT4.items():
        for h, n in (('lower', 'nevera_abajo'), ('upper', 'nevera_arriba')):
            for on in (False, True):
                var[f'activa={str(on).lower()},facing={f},half={h}'] = B(n + ('_on' if on else ''), y=ry)
    blockstate('nevera', {'variants': var})
    juntar_item('nevera', ['nevera_abajo', 'nevera_puerta', 'nevera_arriba', 'nevera_puerta_arriba'], dy=(0, 0, 16, 16),
                display={'gui': {'rotation': [22, 215, 0], 'translation': [0, -3.6, 0], 'scale': [0.44, 0.44, 0.44]}, 'fixed': {'translation': [0, -4, 0], 'scale': [0.5, 0.5, 0.5]},
                         'ground': {'scale': [0.25, 0.25, 0.25]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 0.5, 0], 'scale': [0.3, 0.3, 0.3]},
                         'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, -1, 0], 'scale': [0.32, 0.32, 0.32]}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -1, 0], 'scale': [0.32, 0.32, 0.32]}})


# ====================================================================== tele
def build_tele():
    apagada = Tex()
    for y in range(16):
        for x in range(16):
            d = x + y
            apagada.px(x, y, (34, 40, 50, 255) if 9 <= d <= 11 else (28, 33, 42, 255) if d == 13 else (17, 20, 27, 255))
    save(apagada, 'tele_apagada'); save(metal_liso(GRAFITO, 2, 2030), 'tele_marco')
    atras = base_panel(GRAFITO, 3, 2031)
    for y in range(4, 12, 2):
        atras.hline(4, 11, y, R(GRAFITO, 0))
    save(atras, 'tele_atras')
    # la que se ve en el inventario
    im = Image.open(f'{OUT}/textures/tele/tele_0.png').crop((14, 0, 50, 36)).resize((16, 16), Image.BOX).convert('RGBA')
    t = Tex(); t.a = np.array(im); save(t, 'tele_muestra')
    tx = {'particle': 'tele_marco', 's': 'tele_apagada', 'm': 'tele_marco', 'a': 'tele_atras', 'v': 'tele_muestra', 'luz': 'tubo_viaje_luz'}
    base = lambda t: [box((0, 0, 13), (16, 16, 16), {'north': fc(t), 'south': fc('#a', 'south'), 'east': fc('#m', uv=[0, 0, 3, 16]), 'west': fc('#m', uv=[0, 0, 3, 16]), 'up': fc('#m', uv=[0, 0, 16, 3]), 'down': fc('#m', uv=[0, 0, 16, 3])})]
    # visto de frente, la izquierda es la x mayor
    borde = {'arriba': [pieza((0, 15, 12.5), (16, 16, 13), '#m')], 'abajo': [pieza((0, 0, 12.5), (16, 1, 13), '#m'), pieza((7.2, 0.3, 12.4), (8.8, 0.7, 12.5), '#luz', brillo='todo')],
             'izquierda': [pieza((15, 0, 12.5), (16, 16, 13), '#m')], 'derecha': [pieza((0, 0, 12.5), (1, 16, 13), '#m')]}
    simple_model('tele', tx, base('#s'))
    for k, v in borde.items():
        simple_model('tele_' + k, tx, v)
    simple_model('tele_objeto', tx, base('#v') + sum(borde.values(), []))
    mp = []
    for f, ry in ROT4.items():
        mp.append({'when': {'facing': f}, 'apply': B('tele', y=ry)})
        mp += [{'when': {'facing': f, k: 'false'}, 'apply': B('tele_' + k, y=ry)} for k in borde]
    blockstate('tele', {'multipart': mp})
    item_model('tele', {'parent': 'voltaje:block/tele_objeto', 'display': {'gui': {'rotation': [20, 205, 0], 'translation': [1.6, 0, 0], 'scale': [0.72, 0.72, 0.72]}}})


# ------------------------------------------------------------ los canales: 64x36
class Lienzo:
    """Un fotograma, con lo justo para dibujar encima."""

    def __init__(self, w=64, h=36, fondo=(0, 0, 0)):
        self.w, self.h = w, h
        self.a = np.zeros((h, w, 3), np.float32); self.a[:] = fondo

    def px(self, x, y, c, k=1.0):
        x, y = int(math.floor(x)), int(math.floor(y))
        if 0 <= x < self.w and 0 <= y < self.h:
            self.a[y, x] = self.a[y, x] * (1 - k) + np.array(c[:3], np.float32) * k

    def rect(self, x0, y0, x1, y1, c, k=1.0):
        for y in range(int(y0), int(y1) + 1):
            for x in range(int(x0), int(x1) + 1):
                self.px(x, y, c, k)

    def disco(self, cx, cy, r, c, k=1.0):
        for y in range(int(cy - r) - 1, int(cy + r) + 2):
            for x in range(int(cx - r) - 1, int(cx + r) + 2):
                if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                    self.px(x, y, c, k)

    def cielo(self, arriba, abajo, hasta=None):
        hasta = hasta or self.h
        for y in range(hasta):
            f = y / max(1, hasta - 1)
            self.a[y, :] = [arriba[i] + (abajo[i] - arriba[i]) * f for i in range(3)]

    def dibujo(self, filas, x0, y0, pal, espejo=False):
        for j, f in enumerate(filas):
            for i, c in enumerate(reversed(f) if espejo else f):
                if c in pal:
                    self.px(x0 + i, y0 + j, pal[c])


def tira(nombre, fotos):
    a = np.concatenate([f.a for f in fotos]).clip(0, 255).astype(np.uint8)
    os.makedirs(f'{OUT}/textures/tele', exist_ok=True)
    Image.fromarray(a, 'RGB').convert('RGBA').save(f'{OUT}/textures/tele/{nombre}.png')


CERDO = ["..pppp....", ".pppppp.oo", ".ppppppooooo"[:12], "ppppppppwkok", ".ppppppprrro", ".pppppppoooo", "..p..p.p..p.", "..p..p.p..p."]
CREEPER = ["gggggg", "gkggkg", "gggggg", "ggkkgg", "gkkkkg", "gkggkg", ".gGGg.", ".gggg.", ".gGgg.", ".gggg.", "gggggg", "gG..gG"]


def dibujos(n=24):
    """Un creeper que persigue a un cerdito por el campo."""
    fotos = []
    for f in range(n):
        l = Lienzo(); l.cielo((92, 170, 250), (190, 228, 255), 26)
        l.disco(53, 7, 4, (255, 232, 120))
        for i in range(3):
            x = (i * 27 + 10 - f * 64 / n * (1 if i % 2 else 1)) % 80 - 12
            l.rect(x, 4 + i * 3, x + 9, 5 + i * 3, (255, 255, 255)); l.rect(x + 2, 3 + i * 3, x + 7, 3 + i * 3, (255, 255, 255))
        for x in range(64):
            c = int(4 + 2.4 * math.sin((x + f * 64 / n) * 2 * math.pi / 64) + 1.5 * math.sin((x + f * 64 / n) * 4 * math.pi / 64 + 1))
            l.rect(x, 25 - c, x, 25, (96, 188, 92))
        l.rect(0, 26, 63, 35, (104, 196, 74)); l.rect(0, 29, 63, 35, (140, 98, 62))
        for x in range(64):
            if (x + round(f * 64 / n)) % 8 == 0:
                l.px(x, 27, (72, 150, 54)); l.px((x + 3) % 64, 32, (112, 76, 46))
        for i in range(2):
            x = (i * 32 + 20 - f * 64 / n) % 64
            l.px(x, 25, (240, 80, 90)); l.px(x, 26, (60, 140, 50))
        p = f % 12 / 12 * math.pi
        salto = 6 * abs(math.sin(p))
        l.dibujo(CERDO, 36, 18 - salto, {'p': (246, 150, 160), 'o': (250, 170, 178), 'w': (255, 255, 255), 'k': (40, 30, 40), 'r': (226, 110, 124)})
        l.dibujo(CREEPER, 14 + round(math.sin(f / n * 2 * math.pi) * 3), 14 - (f // 2 % 2), {'g': (88, 196, 82), 'G': (62, 154, 60), 'k': (18, 30, 18)})
        fotos.append(l)
    tira('tele_0', fotos)


def tiempo(n=12):
    """El fondo del parte: un mapa con nubes que pasan. El tiempo que hace lo escribe el juego."""
    fotos = []
    for f in range(n):
        l = Lienzo(); l.cielo((24, 62, 128), (40, 104, 176))
        for y in range(36):
            for x in range(64):
                v = math.sin(x * 0.17 + 1) + math.sin(y * 0.29 + x * 0.07) + math.sin((x - y) * 0.11 + 2)
                if v > 0.75:
                    l.px(x, y, (58, 128, 96) if v < 1.5 else (86, 150, 92), 0.75)
                elif v > 0.6:
                    l.px(x, y, (150, 200, 210), 0.35)
        for y in range(0, 36, 6):
            l.rect(0, y, 63, y, (120, 180, 230), 0.12)
        for x in range(0, 64, 8):
            l.rect(x, 0, x, 35, (120, 180, 230), 0.12)
        for i in range(3):
            x = (i * 25 + f * 64 / n) % 76 - 8
            l.disco(x, 6 + i * 11, 3.4, (235, 245, 255), 0.22); l.disco(x + 4, 7 + i * 11, 2.8, (235, 245, 255), 0.22); l.disco(x - 4, 7 + i * 11, 2.4, (235, 245, 255), 0.22)
        fotos.append(l)
    tira('tele_1', fotos)


PEZ = ["o..oo..", "oooowko", "oobboooo"[:7], "o..oo.."]


def acuario(n=32):
    fotos = []
    for f in range(n):
        t = f / n
        l = Lienzo(); l.cielo((38, 138, 214), (8, 44, 104))
        for i in range(4):
            x0 = 8 + i * 16 + 3 * math.sin(t * 2 * math.pi + i)
            for y in range(30):
                l.rect(x0 + y * 0.35, y, x0 + 2 + y * 0.35 + y * 0.06, y, (190, 236, 255), 0.13 * (1 - y / 30))
        for x in range(64):
            h = 3 + int(1.6 * math.sin(x * 0.21) + 1.2 * math.sin(x * 0.53 + 1))
            l.rect(x, 36 - h, x, 35, (222, 198, 140)); l.px(x, 36 - h, (244, 226, 172))
            if x * 7 % 11 == 0:
                l.px(x, 34, (190, 162, 110))
        for i, x in enumerate((5, 9, 27, 31, 51, 55, 60)):
            for k in range(6 + i * 5 % 8):
                l.px(x + round(1.3 * math.sin(k * 0.5 + t * 2 * math.pi + i)), 33 - k, (46, 150 - k * 3, 74) if (k + i) % 3 else (86, 196, 104))
        l.rect(17, 28, 23, 33, (92, 66, 40)); l.rect(17, 28, 23, 28, (214, 170, 60)); l.rect(17, 30, 23, 30, (214, 170, 60)); l.px(20, 30, (255, 236, 140))
        for k, (v, y, s, c1, c2) in enumerate(((1, 9, 1, (255, 140, 40), (255, 240, 230)), (-1, 17, 1, (250, 210, 60), (60, 90, 200)), (2, 24, 0, (220, 80, 170), (255, 190, 230)), (-1, 5, 0, (90, 220, 210), (30, 120, 140)))):
            x = ((k * 19 + v * t * 80) % 80) - 8
            l.dibujo(PEZ, x, y + round(1.4 * math.sin(t * 4 * math.pi + k)), {'o': c1, 'b': c2, 'w': (255, 255, 255), 'k': (10, 10, 20)}, espejo=v < 0)
        for i in range(7):
            y = 33 - (t * 36 * (1 + i % 2) + i * 9) % 36
            l.px(20 + (i * 13 % 9) + math.sin(y * 0.6 + i), y, (220, 246, 255), 0.85)
        fotos.append(l)
    tira('tele_2', fotos)


def chimenea(n=16):
    """Fuego de verdad: el calor sube, se enfría y da la vuelta para que no se note el corte."""
    rng = np.random.default_rng(7)
    ruido = rng.random((n, 64))
    fotos = []
    for f in range(n):
        l = Lienzo(fondo=(30, 18, 14))
        for y in range(36):
            for x in range(64):
                fila = y // 4; b = (x + (fila % 2) * 4) % 8 == 0 or y % 4 == 0
                l.px(x, y, (58, 34, 28) if b else (104 + (fila * 7 + (x + fila % 2 * 4) // 8 * 13) % 22, 58, 44))
        l.rect(8, 5, 55, 35, (16, 9, 8)); l.rect(4, 2, 59, 5, (96, 62, 38)); l.rect(4, 2, 59, 2, (134, 92, 58))
        for x in range(10, 54):
            alto = 0
            for d, k in ((0, 0.5), (1, 0.25), (-1, 0.25)):
                alto += k * (0.5 + 0.5 * math.sin((x + d) * 0.9 + 2 * math.pi * ((f + ruido[0, (x + d) % 64] * n) / n)))
            alto = (6 + 17 * alto * (1 - ((x - 31.5) / 23) ** 2) + 2 * ruido[f, x]) * 1.05
            for k in range(int(alto)):
                q = k / alto
                c = (255, 246, 190) if q < 0.2 else (255, 206, 84) if q < 0.42 else (252, 146, 36) if q < 0.68 else (214, 72, 20)
                l.px(x, 32 - k, c, 1 if q < 0.8 else 0.7)
        for i in range(6):
            a = (f / n + i / 6) % 1
            l.px(20 + i * 5 + 2 * math.sin(a * 9 + i), 22 - a * 15, (255, 190, 90), 1 - a)
        for x0, y0, w in ((14, 31, 34), (18, 29, 28)):
            l.rect(x0, y0, x0 + w, y0 + 2, (74, 42, 24)); l.rect(x0, y0, x0 + w, y0, (120, 66, 34)); l.rect(x0, y0, x0 + 1, y0 + 2, (196, 148, 96))
        l.rect(8, 34, 55, 35, (232, 96, 24)); l.rect(0, 34, 7, 35, (70, 44, 36)); l.rect(56, 34, 63, 35, (70, 44, 36))
        fotos.append(l)
    tira('tele_3', fotos)


def paisajes(n=48):
    """Montañas al atardecer, el mar y la noche en la nieve, con la cámara andando."""
    fotos = []
    for f in range(n):
        esc, t = f // 16, f % 16 / 16
        l = Lienzo()
        if esc == 0:
            l.cielo((86, 74, 150), (255, 176, 112), 30); l.disco(44 - t * 4, 17, 5, (255, 236, 170))
            for capa, (c, h, v, y) in enumerate((((150, 104, 140), 9, 3, 25), ((104, 74, 116), 8, 7, 29), ((52, 44, 76), 6, 14, 34))):
                for x in range(64):
                    u = x + t * v + capa * 37
                    k = h * (0.55 + 0.45 * math.sin(u * 0.16) * math.sin(u * 0.071 + 1)) + 1.5 * abs(math.sin(u * 0.43))
                    l.rect(x, y - k, x, 35, c)
        elif esc == 1:
            l.cielo((70, 160, 236), (196, 234, 250), 18); l.disco(12, 6, 3.4, (255, 246, 190))
            for y in range(18, 36):
                for x in range(64):
                    v = math.sin(x * 0.5 / (1 + (y - 18) * 0.08) + t * 2 * math.pi * (1 + y % 2) + y * 1.3)
                    l.px(x, y, (30 + 12 * v, 116 + 26 * v, 178 + 18 * v) if v < 0.86 else (220, 246, 255))
            for x in range(64):
                l.rect(x, 31 + 2.5 * math.sin(x * 0.08) + 0.7 * math.sin(t * 2 * math.pi), x, 35, (236, 212, 150))
            bx = 34 + t * 8
            l.rect(bx, 16, bx + 8, 18, (130, 74, 42)); l.rect(bx + 4, 8, bx + 4, 15, (90, 56, 34))
            for k in range(7):
                l.rect(bx + 5, 9 + k, bx + 5 + k * 0.7, 9 + k, (255, 255, 255))
            l.rect(4, 22, 5, 33, (120, 82, 46))
            for a in range(6):
                for k in range(8):
                    l.px(5 + k * math.cos(a * 1.05) * 1.1, 21 + k * math.sin(a * 1.05) * 0.5 + k * k * 0.06, (50, 150, 60))
        else:
            l.cielo((8, 12, 40), (30, 44, 92), 30)
            for i in range(26):
                l.px(i * 29 % 64, i * 17 % 20, (230, 236, 255), 0.4 + 0.5 * abs(math.sin(t * 2 * math.pi + i)))
            for x in range(64):
                y = 8 + 3 * math.sin(x * 0.12 + t * 2 * math.pi) + 2 * math.sin(x * 0.27)
                for k in range(6):
                    l.px(x, y + k, (70, 240, 170), 0.34 * (1 - k / 6))
            for x in range(64):
                l.rect(x, 28 - 3 * math.sin(x * 0.09 + 0.6), x, 35, (214, 226, 244))
            for i, x in enumerate((8, 17, 46, 57)):
                yb = 28 + i % 2 * 2
                for k in range(9):
                    l.rect(x - k * 0.45, yb - 9 + k, x + k * 0.45, yb - 9 + k, (32, 74, 66) if k % 3 else (222, 234, 248))
            l.rect(28, 24, 36, 30, (92, 60, 40)); l.rect(26, 22, 38, 23, (236, 242, 252)); l.rect(28, 21, 36, 21, (236, 242, 252)); l.rect(30, 26, 32, 28, (255, 214, 110)); l.px(35, 27, (60, 38, 26))
            for i in range(14):
                l.px((i * 23 + 2 * math.sin(t * 6 + i)) % 64, (i * 11 + t * 36 * (1 + i % 2)) % 36, (255, 255, 255), 0.8)
        fotos.append(l)
    tira('tele_4', fotos)


COHETE = ["...w...", "..www..", ".rwbwr.", "..wbw..", "..www..", ".rwwwr.", "rrwwwrr", "r.ggg.r"]


def espacio(n=48):
    fotos = []
    for f in range(n):
        t = f / n
        l = Lienzo(fondo=(6, 6, 18))
        for i in range(48):
            v = 1 + i % 3
            l.px((i * 37 - t * 64 * v) % 64, i * 23 % 36, (255, 255, 255) if v == 3 else (150, 170, 220), 0.3 + 0.23 * v)
        for y in range(36):
            for x in range(64):
                d = ((x - 46) / 1.2) ** 2 + (y - 8) ** 2
                l.px(x, y, (90, 40, 120), max(0, 0.32 - d / 900))
        # un planeta con anillo que gira
        cx, cy, r = 17, 20, 10
        for y in range(36):
            for x in range(64):
                dx, dy = (x + 0.5 - cx) / r, (y + 0.5 - cy) / r
                d = dx * dx + dy * dy
                an = ((x + 0.5 - cx) / 17) ** 2 + ((y + 0.5 - cy + (x + 0.5 - cx) * 0.22) / 4) ** 2
                if d <= 1:
                    z = math.sqrt(1 - d); lon = math.atan2(dx, z) / math.pi + t * 2
                    v = math.sin(dy * 9 + math.sin(lon * 2 * math.pi) * 0.7) + 0.4 * math.sin(lon * 6 * math.pi + dy * 5)
                    luz = max(0.18, min(1, 0.55 + dx * -0.5 - dy * 0.35 + z * 0.35))
                    c = (236, 178, 104) if v > 0.5 else (208, 128, 78) if v > -0.4 else (164, 88, 66)
                    l.px(x, y, [k * luz for k in c])
                if 0.72 < an < 1 and (d > 1 or y + (x - cx) * 0.22 > cy):
                    l.px(x, y, (226, 206, 170), 0.8 if an < 0.9 else 0.5)
        # la Luna y un cohete que pasa
        l.disco(54, 27, 3.6, (188, 192, 204)); l.px(53, 26, (140, 144, 158)); l.px(55, 28, (140, 144, 158)); l.px(55, 25, (220, 224, 232))
        x, y = 36 + 20 * t, 34 - 46 * t
        l.dibujo(COHETE, x, y, {'w': (236, 240, 246), 'r': (222, 60, 52), 'b': (70, 180, 230), 'g': (110, 116, 130)})
        for k in range(5 + f % 3):
            l.rect(x + 2 + k // 3, y + 8 + k, x + 4 - k // 3, y + 8 + k, (255, 214, 96) if k < 3 else (240, 110, 40))
        fotos.append(l)
    tira('tele_5', fotos)


def nieve(n=8):
    rng = np.random.default_rng(3)
    fotos = []
    for f in range(n):
        l = Lienzo()
        g = rng.integers(20, 235, (36, 64)).astype(np.float32)
        g[(f * 5) % 36] *= 0.3; g[(f * 5 + 1) % 36] = 230
        l.a[:] = g[..., None] * np.array([0.95, 1, 1.05])
        fotos.append(l)
    tira('nieve', fotos)


def iconos():
    """El sol, la luna, la lluvia y la tormenta del canal del tiempo: 32x32, uno debajo de otro."""
    a = np.zeros((128, 32, 4), np.uint8)

    def p(x, y, c):
        x, y = int(math.floor(x)), int(math.floor(y))
        if 0 <= x < 32 and 0 <= y < 128:
            a[y, x] = (*c, 255)

    def disco(cx, cy, r, c, c2=None):
        for y in range(int(cy - r) - 1, int(cy + r) + 2):
            for x in range(int(cx - r) - 1, int(cx + r) + 2):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if d <= r:
                    p(x, y, c2 if c2 and d > r - 1.4 else c)
    for k in range(12):
        for r in range(11, 15 if k % 2 else 14):
            p(16 + r * math.cos(k * math.pi / 6), 16 + r * math.sin(k * math.pi / 6), (255, 196, 60))
    disco(16, 16, 9, (255, 222, 90), (255, 176, 40))
    disco(16, 48, 11, (240, 240, 214), (200, 204, 190))
    for y in range(32, 64):
        for x in range(32):
            if math.hypot(x + 0.5 - 21, y + 0.5 - 45) < 9.6:
                a[y, x] = 0
    for x, y in ((25, 38), (28, 50), (22, 56), (24, 46)):
        p(x, y, (255, 255, 255))
    for base, c, s in ((64, (224, 236, 248), (164, 186, 210)), (96, (150, 160, 180), (104, 114, 136))):
        for cx, cy, r in ((9, 14, 6), (16, 10, 8), (23, 14, 6)):
            disco(cx, base + cy, r, c)
        for x in range(4, 29):
            for y in range(base + 14, base + 20):
                p(x, y, c if y < base + 18 else s)
    for i, x in enumerate((7, 12, 17, 22, 26)):
        for k in range(4):
            p(x - k * 0.5, 64 + 22 + (i % 2) * 3 + k, (96, 176, 255))
    for x, y in ((17, 18), (16, 19), (15, 20), (14, 21), (13, 22), (14, 22), (15, 22), (16, 22), (17, 22), (16, 23), (15, 24), (14, 25), (13, 26), (12, 27), (16, 20), (15, 21), (16, 21), (17, 19), (15, 23), (14, 24)):
        p(x, 96 + y, (255, 226, 90)); p(x + 1, 96 + y, (255, 196, 50))
    Image.fromarray(a, 'RGBA').save(f'{OUT}/textures/tele/iconos.png')


def build_canales():
    dibujos(); tiempo(); acuario(); chimenea(); paisajes(); espacio(); nieve(); iconos()


# ====================================================================== música
def eq_frente(on, fr=0, seed=2040):
    """El frontal: el ecualizador, los botones y la ruleta."""
    t = metal_liso(GRAFITO, 3, seed)
    t.border(0, 6, 15, 15, R(STEEL, 6), R(GRAFITO, 0))
    t.rect(1, 8, 9, 13, R(CYAN, 0)); t.border(1, 7, 9, 13, R(GRAFITO, 0), R(STEEL, 6))
    for i in range(4):
        v = 1 + round((2.2 + 1.8 * math.sin(fr * 0.8 + i * 1.7) + 0.9 * math.sin(fr * 1.57 + i * 2.9)) if on else 0)
        for k in range(max(1, min(5, v))):
            t.px(2 + i * 2, 12 - k, R(GREEN, 7) if k < 3 else R(AMBER, 6) if k < 4 else R(RED, 5))
    for y in range(8, 13):
        for x in range(11, 15):
            d = math.hypot(x - 12.5, y - 10)
            if d < 2.2:
                t.px(x, y, R(STEEL, 9 if d < 1 else 6))
    t.px(12, 8, R(AMBER, 8)); t.px(11, 14, R(CYAN, 9) if on else R(CYAN, 3)); t.px(13, 14, R(RED, 5))
    return t


def disco_tex():
    """Los surcos con su brillo; la etiqueta va aparte porque cambia de color."""
    t, e = Tex(), Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            a = math.atan2(y - 7.5, x - 7.5)
            if d < 7.9:
                brillo = abs(math.sin(a + 0.6)) > 0.93
                t.px(x, y, R(GRAFITO, 4 if brillo else 1 if int(d) % 2 else 2))
            if d < 3:
                e.px(x, y, (255, 255, 255, 255) if d > 1 else (60, 60, 66, 255))
    e.px(10, 8, (190, 190, 190, 255)); e.px(5, 7, (210, 210, 210, 255))
    return t, e


def cono_tex(claro):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 7.9:
                t.px(x, y, R(GRAFITO, 1) if d > 6.9 else R(GRAFITO, 4 if y < 8 else 3) if d > 5.8 else R(STEEL if claro else GRAFITO, 7 - int(d * 0.8) if claro else 5 - int(d * 0.6)) if d > 2.6 else R(STEEL, 10 if x + y < 14 else 7))
    return t


def build_musica():
    n = 16
    fr = [eq_frente(True, f) for f in range(n)]
    save(eq_frente(False), 'equipo_sonido_frente'); save(strip(fr), 'equipo_sonido_frente_on', anim={'frametime': 2})
    save(anim_glow(fr, lambda x, y: 2 <= x <= 8 and 8 <= y <= 12 or (x, y) == (11, 14)), 'equipo_sonido_frente_brillo', anim={'frametime': 2})
    d, e = disco_tex()
    save(d, 'equipo_sonido_disco'); save(e, 'equipo_sonido_etiqueta')
    lado = Tex()
    for y in range(16):
        for x in range(16):
            lado.px(x, y, R(MADERA, 4 + round(1.6 * math.sin(y * 1.9 + 0.9 * math.sin(x * 0.4))) + (1 if h2(x // 3, y, 2041) > 0.8 else 0)))
    save(lado, 'madera_oscura')
    arriba = metal_liso(GRAFITO, 3, 2042); arriba.border(0, 0, 15, 15, R(GRAFITO, 6), R(GRAFITO, 1))
    save(arriba, 'equipo_sonido_arriba')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'equipo_sonido_arriba', 'f': 'equipo_sonido_frente' + s, 'g': 'equipo_sonido_frente_brillo', 'w': 'madera_oscura', 'a': 'equipo_sonido_arriba', 'm': 'tubo_viaje_metal', 'k': 'grafito_liso', 'r': 'marco'}
        els = [box((1, 1, 0.6), (15, 10, 15.4), {'north': fc('#f', uv=[0, 6, 16, 16]), 'south': fc('#k', uv=[1, 6, 15, 15]), 'up': fc('#a'), 'down': fc('#k')}),
               pieza((0, 0.6, 0), (1, 11, 16), '#w'), pieza((15, 0.6, 0), (16, 11, 16), '#w')]
        for x in (1, 13):
            for z in (1.5, 12.5):
                els.append(pieza((x, 0, z), (x + 2, 1, z + 2), '#k'))
        # el plato (redondo de verdad), el eje, y la base de la aguja
        for g in (0, 45):
            rot = giro('y', g, (6.5, 8, 8.5)) if g else None
            q = 5.2 * math.tan(math.pi / 8)
            els += [pieza((1.3, 10, 8.5 - q), (11.7, 10.8, 8.5 + q), '#m', rot=rot), pieza((6.5 - q, 10, 3.3), (6.5 + q, 10.8, 13.7), '#m', rot=rot)]
        els += [pieza((6.2, 10.8, 8.2), (6.8, 12, 8.8), '#m'), pieza((12.4, 10, 11.9), (14.6, 11.6, 14.1), '#m')]
        if on:
            els.append(overlay((1, 1, 0.6), (15, 10, 15.4), {'north': '#g'}, cull=False))
            els[-1]['faces']['north']['uv'] = [0, 6, 16, 16]
        simple_model('equipo_sonido' + s, tx, els, rt='minecraft:cutout')
    simple_model('equipo_sonido_disco', {'particle': 'equipo_sonido_arriba', 'd': 'equipo_sonido_disco', 'e': 'equipo_sonido_etiqueta'},
                 [box((2.5, 11, 2.5), (13.5, 11.02, 13.5), {'up': fc('#d', uv=[0, 0, 16, 16]), 'down': fc('#d', uv=[0, 0, 16, 16])}),
                  box((2.5, 11.03, 2.5), (13.5, 11.05, 13.5), {'up': fc('#e', uv=[0, 0, 16, 16], tint=0)})], rt='minecraft:cutout')
    simple_model('equipo_sonido_aguja', {'particle': 'equipo_sonido_arriba', 'm': 'tubo_viaje_metal', 'k': 'grafito_liso'},
                 [pieza((12.9, 11.6, 12.4), (14.1, 12.4, 13.6), '#k'), pieza((13.2, 12, 5.4), (13.8, 12.5, 14.6), '#m'), pieza((12.9, 11.2, 4), (14.1, 12.5, 6), '#k'), pieza((12.8, 11.7, 14.4), (14.2, 12.8, 15.4), '#k')], rt='minecraft:cutout')
    var = {}
    for f, ry in ROT4.items():
        for on in (False, True):
            var[f'activa={str(on).lower()},facing={f}'] = B('equipo_sonido' + ('_on' if on else ''), y=ry)
    blockstate('equipo_sonido', {'variants': var})
    # en el inventario, con un disco puesto (el del objeto va centrado en el plato)
    d = json.load(open(f'{OUT}/models/block/equipo_sonido_disco.json'))
    for el in d['elements']:
        for k in ('from', 'to'):
            el[k][0] -= 1.5; el[k][2] += 0.5
    d['textures']['e'] = V('equipo_sonido_etiqueta'); json.dump(d, open('/tmp/_disco.json', 'w'))
    model('equipo_sonido_disco_objeto', d)
    juntar_item('equipo_sonido', ['equipo_sonido', 'equipo_sonido_disco_objeto', 'equipo_sonido_aguja'], display={'gui': {'rotation': [30, 205, 0], 'translation': [0, 1.2, 0], 'scale': [0.64, 0.64, 0.64]}})
    os.remove(f'{OUT}/models/block/equipo_sonido_disco_objeto.json')

    # --- altavoz: caja de madera con las aristas de acero y los dos conos
    save(cono_tex(False), 'altavoz_cono'); save(cono_tex(True), 'altavoz_agudo')
    frente = metal_liso(GRAFITO, 2, 2050)
    for cx, cy, r in ((8, 10, 5.3), (8, 4, 2.9)):
        for y in range(16):
            for x in range(16):
                q = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if q < r:
                    frente.px(x, y, R(GRAFITO, 0))
                elif q < r + 0.8:
                    frente.px(x, y, R(STEEL, 8 if y < cy else 4))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        frente.px(x, y, R(BRASS, 7))
    save(frente, 'altavoz_frente')
    apagado, encendido = (Tex() for _ in range(2))
    for on, s in ((False, ''), (True, '_on')):
        framed_model('altavoz' + s, {'north': 'altavoz_frente', 'south': 'madera_oscura', 'east': 'madera_oscura', 'west': 'madera_oscura', 'up': 'madera_oscura', 'down': 'madera_oscura', 'particle': 'madera_oscura'},
                     extra_tex={'luz': 'tubo_viaje_luz', 'k': 'grafito_liso'}, extra_els=[pieza((12.2, 13, 0.7), (13, 13.8, 1), '#luz' if on else '#k', brillo='todo' if on else ())], render_type='minecraft:cutout')
        # las aristas, de acero: la textura de madera solo en los paneles
        p = f'{OUT}/models/block/altavoz{s}.json'; d = json.load(open(p)); d['textures']['metal'] = V('tubo_viaje_metal')
        for el in d['elements'][:12]:
            for fa in el['faces'].values():
                fa['texture'] = '#metal'
        json.dump(d, open(p, 'w'), indent=2)
    redondo = lambda n, tex, cx, cy, r, z: simple_model(n, {'particle': 'altavoz_frente', 'c': tex, 'k': 'grafito_liso', 'm': 'tubo_viaje_metal'},
        [box((cx - r, cy - r, z), (cx + r, cy + r, z + 0.02), {'north': fc('#c', uv=[0, 0, 16, 16])})] + [pieza((cx - r * k, cy - r * k2, z + 0.05), (cx + r * k, cy + r * k2, 1), '#k', sin=('north', 'south')) for k, k2 in ((0.92, 0.38), (0.38, 0.92), (0.7, 0.7))], rt='minecraft:cutout')
    redondo('altavoz_grave', 'altavoz_cono', 8, 6, 4.9, 0.55); redondo('altavoz_agudo', 'altavoz_agudo', 8, 12, 2.4, 0.6)
    var = {}
    for f, ry in ROT4.items():
        for on in (False, True):
            var[f'activa={str(on).lower()},facing={f}'] = B('altavoz' + ('_on' if on else ''), y=ry)
    blockstate('altavoz', {'variants': var})
    juntar_item('altavoz', ['altavoz_on', 'altavoz_grave', 'altavoz_agudo'], display={'gui': {'rotation': [30, 205, 0], 'scale': [0.625, 0.625, 0.625]}})


def build():
    build_tubo(); build_estacion(); build_nevera(); build_canales(); build_tele(); build_musica()


if __name__ == '__main__':
    build()
    print('hecho')

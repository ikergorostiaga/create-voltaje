"""Texturas y modelos de Voltaje: Defensa 0.5.0: marcianos, tu platillo por dentro, el transmisor, el fusil de plasma y lo que
sueltan. Los cascos redondos de las naves los dibuja naves.py.
    python3 arte_defensa_v9.py
"""
from arte_defensa_v8 import *
import naves

PIEL = ramp('#122410', '#1d3a19', '#2c5524', '#3d7331', '#52913f', '#6bae52', '#88c869', '#a9de88', '#cdf0b0', '#ecffd8')
TRAJE = ramp('#0b0911', '#14101f', '#1f192f', '#2b2341', '#3a3056', '#4b406d', '#605487', '#7a6da3', '#9a8ec0', '#c0b6dd')
ALEA = ramp('#0b1412', '#142722', '#1f3f37', '#2d5a50', '#3f786b', '#569888', '#74b7a5', '#9ad4c3', '#c5eee0', '#eafff8')


# ====================================================================== marcianos
def piel_marciana(seed=1801):
    """Piel verde con manchas suaves y alguna vena."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = math.sin(x * 0.7 + seed) + math.sin(y * 0.6 + x * 0.25) + (h2(x, y, seed) - 0.5)
            t.px(x, y, R(PIEL, 5 + round(v * 0.7) + (1 if y < 5 else -1 if y > 12 else 0)))
    for x, y in ((3, 3), (4, 4), (4, 5), (11, 2), (12, 3), (12, 4), (7, 11), (8, 11), (9, 12)):
        t.px(x, y, R(PIEL, 3))
    return t


def ojo_marciano():
    """Negro brillante, con el reflejo arriba y un borde morado."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot((x - 7.5) / 8, (y - 7.5) / 8)
            t.px(x, y, (10, 8, 16, 255) if d < 0.8 else (34, 24, 52, 255) if d < 1.05 else (18, 40, 16, 255))
    t.rect(3, 3, 6, 5, (210, 235, 255, 255)); t.rect(4, 6, 5, 6, (130, 150, 190, 255)); t.rect(10, 11, 12, 12, (70, 60, 110, 255))
    return t


def traje_marciano():
    """Traje ajustado: gajos acolchados y costuras."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(TRAJE, 4 + (1 if y % 4 == 1 else -2 if y % 4 == 3 else 0) + (1 if h2(x, y, 1802) > 0.9 else 0)))
    for y in range(16):
        t.px(0, y, R(TRAJE, 2)); t.px(15, y, R(TRAJE, 2)); t.px(7, y, R(TRAJE, 2)); t.px(8, y, R(TRAJE, 6))
    return t


def build_marciano():
    save(piel_marciana(), 'marciano_piel'); save(ojo_marciano(), 'marciano_ojo'); save(traje_marciano(), 'marciano_traje'); save(plancha(ALEA, 5, 1803), 'aleacion')
    M = {'piel': 'marciano_piel', 'ojo': 'marciano_ojo', 'traje': 'marciano_traje', 'metal': 'aleacion', 'verde': 'luz_verde', 'graf': 'grafito', 'tubo': 'tubo_acero', 'osc': 'soldado_oscuro',
         'acero': 'acero', 'particle': 'marciano_piel'}
    # delgado, con botas de metal
    modelo('marciano_pierna', M, [
        pieza((6.6, 1.2, 6.8), (9.4, 8.6, 9.6), '#traje'), pieza((6.4, 0.4, 6.6), (9.6, 2, 10), '#metal'), pieza((6.8, -3.4, 6.8), (9.2, 0.6, 9.2), '#traje'),
        pieza((6.4, -5, 6), (9.6, -2.6, 11.2), '#metal'), pieza((6.6, -5, 11.2), (9.4, -3.8, 12), '#osc'), pieza((6.3, -2.6, 6.4), (9.7, -2, 9.8), '#osc')])
    modelo('marciano_cuerpo', M, [
        pieza((5, 6.8, 5.8), (11, 9, 10.2), '#osc'), pieza((7, 7, 10.2), (9, 8.8, 10.8), '#verde', brillo='todo'), pieza((5.6, 9, 6.2), (10.4, 11.8, 9.8), '#traje'),
        pieza((4.8, 11.6, 5.8), (11.2, 16.6, 10.2), '#traje'), pieza((4.2, 15.8, 5.4), (11.8, 18.2, 10.6), '#metal'), pieza((6, 12.6, 10.2), (10, 16, 10.9), '#metal'),
        pieza((7.2, 13.2, 10.9), (8.8, 15.4, 11.2), '#verde', brillo='todo'), pieza((6.8, 18, 6.8), (9.2, 20.6, 9.2), '#piel'), pieza((6.2, 18.2, 6.2), (9.8, 19, 9.8), '#osc'),
        # la bombona de plasma a la espalda, con su tubo
        pieza((5.4, 10.6, 3.2), (10.6, 17, 5.8), '#osc'), pieza((6.2, 11.2, 2.4), (9.8, 16.4, 3.2), '#metal'), pieza((7, 11.8, 2), (9, 15.8, 2.5), '#verde', brillo='todo'),
        pieza((10.6, 13, 4), (11.6, 14, 9), '#tubo')])
    # cabezón: el cráneo se ensancha hacia arriba y la barbilla es pequeña
    ojos = []
    for lado in (-1, 1):
        cx = 8 + 2.9 * lado
        ojos.append(pieza((cx - 2.1, 10.6, 12.7), (cx + 2.1, 13.6, 13.7), '#ojo', rot=giro('z', 22.5 * lado, (cx, 12, 13)), south=fc('#ojo', uv=[1, 1, 15, 15] if lado > 0 else [15, 1, 1, 15])))
    modelo('marciano_cabeza', M, [
        pieza((6.2, 7.4, 6.6), (9.8, 9, 11.6), '#piel', off=(2, 8)), pieza((5, 8.6, 5.4), (11, 10.6, 12.6), '#piel', off=(1, 6)), pieza((3.4, 10.4, 3.4), (12.6, 14.4, 13), '#piel', off=(1, 4)),
        pieza((2.6, 13.6, 2.6), (13.4, 18, 12.8), '#piel'), pieza((3.6, 18, 3.6), (12.4, 19.4, 11.8), '#piel', off=(2, 1)), *ojos,
        pieza((7.2, 8.5, 12.6), (8.8, 8.9, 12.8), '#ojo'), pieza((7.5, 10, 13), (7.8, 10.5, 13.15), '#ojo'), pieza((8.2, 10, 13), (8.5, 10.5, 13.15), '#ojo'),
        # el auricular, con una luz en la sien
        pieza((1.8, 13, 6.4), (2.8, 16, 9.4), '#metal'), pieza((13.2, 13, 6.4), (14.2, 16, 9.4), '#metal'), pieza((1.5, 14, 7.3), (1.9, 15, 8.5), '#verde', brillo='todo'),
        pieza((14.1, 14, 7.3), (14.5, 15, 8.5), '#verde', brillo='todo')])
    arma_ = [pieza((4.2, 4.8, 13.6), (5.8, 7, 20), '#metal'), pieza((4.4, 2.2, 14), (5.6, 4.8, 15.8), '#osc', rot=giro('x', 22.5, (5, 4.8, 15))), pieza((4, 5.2, 15), (6, 6.6, 18.4), '#verde', brillo='todo'),
             pieza((4, 4.6, 16.2), (6, 7.2, 17), '#osc'), pieza((4.6, 5.5, 20), (5.4, 6.3, 24), '#tubo'), pieza((4.1, 5, 21), (5.9, 6.8, 21.6), '#metal'), pieza((4.1, 5, 22.6), (5.9, 6.8, 23.2), '#metal'),
             pieza((4.5, 5.4, 24), (5.5, 6.4, 25), '#verde', brillo='todo')]
    modelo('marciano_brazos', M, [
        pieza((2.2, 6, 6.4), (4.6, 9.4, 9.8), '#metal'), pieza((11.4, 6, 6.4), (13.8, 9.4, 9.8), '#metal'),
        pieza((2.6, 3.6, 7), (4.4, 7, 9.2), '#traje'), pieza((2.8, 3.4, 8.4), (4.6, 5, 13.4), '#traje'), pieza((3, 3, 13), (5.4, 5, 15.6), '#piel', off=(4, 4)),
        pieza((11.6, 3.8, 7), (13.4, 7, 9.4), '#traje'), pieza((10.8, 3.4, 8.4), (12.4, 5, 15.4), '#traje', rot=giro('y', -22.5, (11.8, 4, 9))), pieza((5.6, 3.2, 16.4), (8.8, 5, 18.6), '#piel', off=(4, 4))] + arma_)


# ====================================================================== tu platillo: la cabina y los cañones
def build_platillo():
    P = dict(VEH, metal='aleacion', verde='luz_verde', claro='chapa_blanca')
    # el centro del platillo, en (8, 0, 8). El asiento queda en y = 10
    c = [pieza((4.6, 7, 3), (11.4, 9.8, 10.4), '#osc'), pieza((5, 9.2, 3.4), (11, 10.2, 10), '#cuero'),
         pieza((4.8, 9.8, -0.4), (11.2, 20, 1.6), '#osc'), pieza((5.2, 10.2, 1.4), (10.8, 19.4, 2.2), '#cuero'), pieza((5.6, 20, -0.2), (10.4, 23, 1.8), '#osc'), pieza((6, 20.4, 1.6), (10, 22.6, 2.1), '#cuero'),
         # los mandos: una repisa por encima de los pies, con dos pantallas y las palancas a los lados
         pieza((1.4, 11.6, 16.6), (14.6, 13.6, 19), '#osc'), pieza((2, 13.4, 16.8), (7.4, 15.6, 18), '#osc', north=fc('#mandos', uv=[0, 0, 16, 16], glow=True), rot=giro('x', 22.5, (8, 13.4, 17.4))),
         pieza((8.6, 13.4, 16.8), (14, 15.6, 18), '#osc', north=fc('#mandos', uv=[0, 0, 16, 16], glow=True), rot=giro('x', 22.5, (8, 13.4, 17.4))),
         pieza((-1.4, 9.4, 8), (0.8, 11.4, 14), '#osc'), pieza((15.2, 9.4, 8), (17.4, 11.4, 14), '#osc'), pieza((-0.9, 11.4, 11), (0.3, 14, 12.2), '#graf'), pieza((15.7, 11.4, 11), (16.9, 14, 12.2), '#graf'),
         pieza((-1.2, 13.8, 10.7), (0.6, 15.2, 12.5), '#cian', brillo='todo'), pieza((15.4, 13.8, 10.7), (17.2, 15.2, 12.5), '#roja', brillo='todo'),
         # las patas, planas, y el alerón de atrás
         *[pieza((x - 1.6, 0, z - 1.6), (x + 1.6, 5, z + 1.6), '#osc') for x, z in ((-10, 8), (26, 8), (8, -10), (8, 26))],
         pieza((7.2, 11, -13), (8.8, 19, -7), '#claro', rot=giro('x', -22.5, (8, 11, -10))), pieza((7, 18, -13.2), (9, 19.4, -6.8), '#cian', brillo='todo', rot=giro('x', -22.5, (8, 11, -10)))]
    modelo('platillo_cabina', P, c)
    modelo('platillo_canon', P, [
        pieza((5.8, 6, -3), (10.2, 10, 5), '#osc'), pieza((6.6, 6.6, 5), (9.4, 9.4, 10), '#claro'), pieza((6.2, 6.2, 10), (9.8, 9.8, 11.4), '#acero'), pieza((7.1, 7.1, 11.4), (8.9, 8.9, 15.6), '#tubo_a'),
        pieza((6.5, 6.5, 13), (9.5, 9.5, 14), '#acero'), pieza((7.3, 7.3, 15.6), (8.7, 8.7, 16.2), '#cian', brillo='todo'), pieza((5.6, 7.4, -1.6), (5.9, 8.6, 4), '#cian', brillo='todo'),
        pieza((10.1, 7.4, -1.6), (10.4, 8.6, 4), '#cian', brillo='todo')])
    # el icono: el platillo entero, hecho pequeño
    im = naves.pintar(naves.montada('platillo'), 512, 30, 24, 145, (0, 0.95, 0), (0, 0, 0, 0))
    im = im.crop(im.getchannel('A').getbbox()); k = 32 / max(im.size)
    im = im.resize((round(im.width * k), round(im.height * k)), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 70, 255, 0)
    a[..., :3] = np.clip((a[..., :3].astype(float) - 90) * 1.35 + 95, 0, 255).astype(np.uint8)
    w = Image.new('RGBA', (32, 32)); w.paste(Image.fromarray(a), ((32 - im.width) // 2, (32 - im.height) // 2))
    w.save(f'{px.OUT}/textures/item/platillo.png'); objeto('platillo')


# ====================================================================== el transmisor
def transmisor_lado(on, fr=0):
    """Panel con marco de acero, un osciloscopio verde y dos rejillas."""
    t = base_panel(STEEL, 5, 1810)
    t.hline(0, 15, 6, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 2))
    t.rect(3, 8, 9, 13, R(GREEN, 1)); t.border(2, 7, 10, 14, R(STEEL, 2), R(STEEL, 8))
    for x in range(3, 10):
        y = 10.5 + (2 * math.sin((x + fr) * 1.05) if on else 0.4 * math.sin(x * 2))
        t.px(x, round(y), R(GREEN, 9 if on else 4))
    for y in (8, 10, 12):
        t.hline(12, 13, y, R(STEEL, 1)); t.hline(12, 13, y + 1, R(STEEL, 7))
    t.px(12, 14, R(GREEN, 9) if on and fr % 6 < 3 else R(GREEN, 3)); t.px(13, 14, R(AMBER, 6))
    return t


def transmisor_top(on):
    t = base_panel(STEEL, 5, 1811)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 6:
                t.px(x, y, R(GRAPH, 3 if int(math.atan2(y - 7.5, x - 7.5) * 4 / math.pi) % 2 else 2))
            if 5 < d < 6:
                t.px(x, y, R(ALEA, 7 if x + y < 15 else 4))
            if 3.6 < d < 4.5:
                t.px(x, y, R(GREEN, 8 if on else 3))
    return t


def plato_tex():
    """El plato por dentro: gajos claros y una red fina."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(ALEA, 7 - (1 if x % 4 == 0 or y % 4 == 0 else 0) - (1 if d > 6 else 0) + (1 if h2(x, y, 1812) > 0.9 else 0)))
    return t


def build_transmisor():
    fr = [transmisor_lado(True, f) for f in range(6)]
    save(transmisor_lado(False), 'transmisor_lado'); save(strip(fr), 'transmisor_lado_on', anim={'frametime': 2})
    save(anim_glow(fr, lambda x, y: 3 <= x <= 9 and 8 <= y <= 13 or (x, y) == (12, 14)), 'transmisor_brillo', anim={'frametime': 2})
    save(transmisor_top(False), 'transmisor_top'); save(transmisor_top(True), 'transmisor_top_on'); save(plato_tex(), 'transmisor_plato')
    fin = None
    for s in ('', '_on'):
        e = [box((1, 0, 1), (15, 10, 15), {'up': fc('#top', uv=[1, 1, 15, 15]), 'down': fc('#m', 'down', uv=[1, 1, 15, 15]), **{f: fc('#side', uv=[1, 6, 15, 16]) for f in LADOS}}),
             cubo((3.4, 10, 3.4), (12.6, 11, 12.6), '#graf'), cubo((5, 11, 5), (11, 12.4, 11), '#metal'), cubo((6.4, 12.4, 6.4), (9.6, 17, 9.6), '#osc'), cubo((5.8, 14, 5.8), (10.2, 15, 10.2), '#metal')]
        # las esquinas del marco y los aisladores
        for x in (0.4, 13):
            for z in (0.4, 13):
                e.append(cubo((x, 0, z), (x + 2.6, 10.6, z + 2.6), '#acero', uv=(3, 3))); e.append(cubo((x + 0.6, 10.6, z + 0.6), (x + 2, 12.6, z + 2), '#luz', glow=bool(s)))
                e.append(cubo((x + 0.4, 11.1, z + 0.4), (x + 2.2, 11.8, z + 2.2), '#osc'))
        # los cables que suben por el mástil
        e += [cubo((5.6, 10, 7.4), (6.4, 16, 8.6), '#cobre'), cubo((9.6, 10, 7.4), (10.4, 16, 8.6), '#cobre')]
        tx = dict(BASE_TEX, side='transmisor_lado' + s, top='transmisor_top' + s, luz='luz_verde' if s else 'luz_apagada', metal='aleacion', cobre='cobre', particle='transmisor_lado')
        if s:
            tx['g'] = 'transmisor_brillo'
            e.append(box((0.98, 0, 0.98), (15.02, 10, 15.02), {f: fc('#g', uv=[1, 6, 15, 16], glow=True) for f in LADOS}))
            fin = (tx, e)
        modelo('transmisor' + s, tx, e)
    # el plato: tres coronas que se abren hacia arriba, y el cristal en la punta de un trípode. Gira por (8, 4, 8)
    T = {'plato': 'transmisor_plato', 'metal': 'aleacion', 'osc': 'grafito', 'verde': 'luz_verde', 'acero': 'acero', 'cristal': 'nucleo_cristal_verde', 'particle': 'aleacion'}
    save(cristal_verde(), 'nucleo_cristal_verde')
    pl = [pieza((6.4, 3, 6.4), (9.6, 5.4, 9.6), '#osc')] + prisma_y(3.6, 5, 6, '#plato')
    for r, y0 in ((5.6, 5.7), (7.6, 6.7), (9.2, 7.9)):
        pl += corona(r, 2.3, y0, 1.1)
    pl += [pieza((7.6, 6, 7.6), (8.4, 11.6, 8.4), '#osc'), pieza((7, 11.4, 7), (9, 14.8, 9), '#cristal', brillo='todo', rot=giro('y', 45, (8, 12, 8))), pieza((6.7, 11.2, 6.7), (9.3, 11.8, 9.3), '#metal')]
    for a in (45, -45):
        pl += [pieza((7.7, 7.4, 1), (8.3, 8, 15), '#acero', rot=giro('y', a, (8, 8, 8)))]
    modelo('transmisor_plato', T, pl)
    # en el inventario, con el plato inclinado encima
    tx, e = fin
    subido = [dict(x, **{'from': [x['from'][0], x['from'][1] + 12, x['from'][2]], 'to': [x['to'][0], x['to'][1] + 12, x['to'][2]]}, **({'rotation': dict(x['rotation'], origin=[x['rotation']['origin'][0], x['rotation']['origin'][1] + 12, x['rotation']['origin'][2]])} if 'rotation' in x else {}))
              for x in pl]
    modelo('transmisor_item', dict(tx, plato='transmisor_plato', verde='luz_verde', cristal='nucleo_cristal_verde', acero='acero'), e + subido,
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -2.4, 0], 'scale': [0.5, 0.5, 0.5]}})
    objeto('transmisor', 'transmisor_item')
    blockstate('transmisor', {'variants': {'activa=false': {'model': B('transmisor')}, 'activa=true': {'model': B('transmisor_on')}}})


def corona(r, ancho, y, alto):
    """Un aro de ocho lados."""
    s = r * math.tan(math.pi / 8) + 0.25
    els = []
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        for f, t in (((8 - s, y, 8 + r - ancho), (8 + s, y + alto, 8 + r)), ((8 - s, y, 8 - r), (8 + s, y + alto, 8 - r + ancho)),
                     ((8 + r - ancho, y + 0.01, 8 - s), (8 + r, y + alto + 0.01, 8 + s)), ((8 - r, y + 0.01, 8 - s), (8 - r + ancho, y + alto + 0.01, 8 + s))):
            els.append(pieza(f, t, '#plato', rot=rot, off=(3, 3)))
    return els


def cristal_verde():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GREEN, 8 + (1 if (x + y) % 7 < 2 else 0) - (2 if x in (0, 15) else 0) + (1 if y < 5 else 0)))
    return t


# ====================================================================== el fusil de plasma y lo que sueltan
def build_objetos5():
    FP = dict(ARM, metal='aleacion', traje='marciano_traje')
    item_model('fusil_plasma', block_model({k: V(v) for k, v in FP.items()}, arreglar_uv([
        pieza((6.4, 7.4, 0), (9.6, 11.4, 11), '#metal'), pieza((6.7, 11.4, 1), (9.3, 12.2, 10), '#osc'), pieza((6.2, 8.4, 2), (6.4, 10.2, 9), '#traje'), pieza((9.6, 8.4, 2), (9.8, 10.2, 9), '#traje'),
        # la culata, curva
        pieza((7, 8, -5), (9, 10.8, 0), '#metal', rot=giro('x', 0, (8, 9, 0))), pieza((6.8, 5.6, -9.6), (9.2, 10.6, -5), '#traje'), pieza((6.6, 5.2, -10.4), (9.4, 11, -9.6), '#cachas'),
        # la cámara de plasma: el tubo que brilla entre tres aros
        pieza((7, 7.9, 11), (9, 9.9, 24), '#cian', brillo='todo'), *[pieza((6.1, 7, z), (9.9, 10.8, z + 1.6), '#metal') for z in (11, 15.2, 19.4, 23.6)],
        pieza((6.7, 10.4, 11), (7.3, 11, 25), '#osc'), pieza((8.7, 10.4, 11), (9.3, 11, 25), '#osc'), pieza((6.6, 6.6, 11), (9.4, 7.4, 22), '#osc'),
        # la boca, con tres dientes
        pieza((6.8, 7.7, 25.2), (9.2, 10.1, 27), '#osc'), pieza((7.6, 10, 26), (8.4, 11, 31), '#metal'), pieza((6, 7.2, 26), (7, 8, 31), '#metal'), pieza((9, 7.2, 26), (10, 8, 31), '#metal'),
        pieza((7.3, 8.2, 27), (8.7, 9.6, 28), '#cian', brillo='todo'),
        # empuñaduras, gatillo y el núcleo que lo alimenta
        pieza((7, 1.4, 1), (9, 7.6, 4), '#cachas', rot=giro('x', 22.5, (8, 7.6, 2.6))), pieza((7.4, 5, 4), (8.6, 5.6, 7.4), '#osc'), pieza((7.6, 5.6, 5.2), (8.4, 7.4, 5.9), '#acero'),
        pieza((7.1, 3.4, 15.6), (8.9, 6.8, 18), '#cachas'), pieza((6.6, 4.2, 8), (9.4, 7.4, 10.8), '#cian', brillo='todo', rot=giro('x', 45, (8, 5.8, 9.4))), pieza((6.3, 6.4, 7.4), (9.7, 7.6, 11.4), '#osc'),
        # el visor: un marco abierto con un punto de luz en medio, que al apuntar queda justo en el centro
        pieza((7, 12.2, 3.4), (9, 12.5, 7.8), '#osc'), pieza((6.2, 12.4, 4.6), (9.8, 12.8, 6.6), '#metal'), pieza((6.2, 15.2, 4.6), (9.8, 15.6, 6.6), '#metal'),
        pieza((6.2, 12.8, 4.8), (6.6, 15.2, 6.4), '#metal'), pieza((9.4, 12.8, 4.8), (9.8, 15.2, 6.4), '#metal'), pieza((7.9, 13.9, 6.2), (8.1, 14.1, 6.24), '#cian', brillo='todo'),
        pieza((6.1, 13.4, 5.1), (6.2, 14.6, 6.1), '#cian', brillo='todo'), pieza((9.8, 13.4, 5.1), (9.9, 14.6, 6.1), '#cian', brillo='todo')]),
        parent='minecraft:block/block', display=en_mano(largo=40, gui=0.6, alto=0.2, lado=0.4, mano=(0, -0.4, -1))))
    save(icono_aleacion(), 'aleacion_alienigena', 'item'); save(icono_nucleo(), 'nucleo_plasma', 'item'); save(icono_cerebro(), 'cerebro_nodriza', 'item')
    for n in ('aleacion_alienigena', 'nucleo_plasma', 'cerebro_nodriza'):
        objeto(n)
    for n in ('ovni', 'marciano', 'nave_nodriza'):
        item_model(f'{n}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


def icono_aleacion():
    """Un trozo de casco: chapa doblada, con irisaciones moradas y una vena verde."""
    F = ["................", ".........KKK....", ".......KKhhhK...", ".....KKhhhhmK...", "...KKhhhhmmpK...", "..Khhhhgmmppk...", "..KhhhggmppnK...", "...KhgGgmpnK....",
         "...KmgGmppnKK...", "..KmmGgpnnKcpK..", "..KmpgpnnKcppnK.", "..KppnnnK.KpnnK.", "...KnnKK...KKK..", "....KK..........", "................", "................"]
    P = {'K': R(ALEA, 0), 'k': R(ALEA, 1), 'h': R(ALEA, 8), 'm': R(ALEA, 6), 'p': R(TRAJE, 7), 'n': R(TRAJE, 4), 'g': R(GREEN, 7), 'G': R(GREEN, 9), 'c': R(ALEA, 7)}
    return dibuja(F, P)


def icono_nucleo():
    """Una bola de plasma verde en una jaula de metal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.2:
                a = math.atan2(y - 7.5, x - 7.5)
                k = 10 - d * 1.15 + 0.9 * math.sin(a * 5 + d * 1.6)
                t.px(x, y, R(GREEN, max(3, min(10, round(k)))))
            elif d < 6.3:
                t.px(x, y, R(ALEA, 1))
    for i in range(2, 14):
        t.px(i, 2 if 5 < i < 10 else 3 if 3 < i < 12 else 4, R(ALEA, 7 if i < 9 else 5)); t.px(i, 13 if 5 < i < 10 else 12 if 3 < i < 12 else 11, R(ALEA, 4 if i < 9 else 3))
    for y in range(4, 12):
        t.px(1, y, R(ALEA, 6)); t.px(14, y, R(ALEA, 3))
    for x, y in ((7, 1), (8, 1), (7, 14), (8, 14), (0, 7), (0, 8), (15, 7), (15, 8)):
        t.px(x, y, R(ALEA, 8 if y < 9 and x < 9 else 5))
    return t


def icono_cerebro():
    """El cerebro de la nodriza en su tarro: tapa y base de metal, líquido verde y dos ojos de luz."""
    F = ["................", "....KmhhhhmK....", "....KKKKKKKK....", "...KvllvvvvvK...", "...KlvrRRrvvK...", "...KlrRrRRrvK...", "...KvRRrRrRrK...", "...KvrRRrRRrK...",
         "...KvRrRRrRvK...", "...KvvrRrrvvK...", "...KvvvrrvVvK...", "...KVvvrrvvvK...", "...KKKKKKKKKK...", "...KhmGmmGmpK...", "..KmmmmmmmmppK..", "..KKKKKKKKKKKK.."]
    P = {'K': R(ALEA, 0), 'h': R(ALEA, 8), 'm': R(ALEA, 5), 'p': R(ALEA, 3), 'v': R(GREEN, 4), 'V': R(GREEN, 6), 'l': R(GREEN, 9), 'r': R(PURPLE, 6), 'R': R(PURPLE, 8), 'G': R(GREEN, 9)}
    return dibuja(F, P)


def dibuja(filas, pal):
    t = Tex()
    for y, f in enumerate(filas):
        for x, c in enumerate(f):
            if c != '.':
                t.px(x, y, pal[c])
    return t


def build_v9():
    naves.hacer(); build_marciano(); build_platillo(); build_transmisor(); build_objetos5()


if __name__ == '__main__':
    build_v9(); print('hecho')

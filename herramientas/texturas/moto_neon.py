"""La moto de neón y las armas de la calle (la pistola inteligente y la katana), de Voltaje: Cromo 0.3.0.
    python3 moto_neon.py [ver X.png]
Todo lo que lleva color (la pintura y los neones) usa texturas claras con tintindex: el juego les pone el color de cada moto.
"""
import json
import math
import sys

import numpy as np
from PIL import Image

import arte_cromo as ac
from arte_cromo import CIAN, CROMO, NEGRO, ROSA, T, modelo, pieza
from geo import box, block_model, fc
from piezas import dos, en, giro, rueda
import px
from px import R, Tex, h2, ramp, save

BLANCO = ramp('#8a93a0', '#a4adb8', '#bcc4cd', '#d2d8df', '#e4e8ec', '#f2f5f7', '#fbfcfd', '#ffffff')
TM = dict(T, pint='moto_pintura', neon='moto_neon_luz', goma2='moto_goma', llanta='moto_llanta', aro='moto_aro', rad='moto_radiador', panel='moto_panel')


# ====================================================================== las texturas
def pintura():
    """Laca: gris claro con el reflejo del cielo arriba y del suelo abajo. El color lo pone el juego."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5.6 - y * 0.22 + 1.5 * math.exp(-((y - 3 - 0.12 * x) / 1.4) ** 2) - 1.2 * math.exp(-((y - 9) / 1.6) ** 2)
            t.px(x, y, R(BLANCO, int(max(0, min(7, k + (h2(x, y, 901) - 0.5) * 0.5)) + 0.5)))
    return t


def neon_luz():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BLANCO, 7 if h2(x, y, 902) > 0.2 else 6))
    return t


def goma():
    """El dibujo del neumático: tacos en V."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = (y + abs(x - 7.5) * 0.8) % 4
            t.px(x, y, R(NEGRO, 1 if v < 1.1 else 4 if v < 2 else 3))
    return t


class Fina:
    """Una textura del doble de fina que las demás: las ruedas, que si no salen con escalones."""

    def __init__(self):
        self.im = Image.new('RGBA', (32, 32))

    def px(self, x, y, c):
        self.im.putpixel((x, y), tuple(int(v) for v in c))


def guardar(t, n):
    t.im.save(f'{px.OUT}/textures/block/{n}.png')


def _polar():
    for y in range(32):
        for x in range(32):
            yield x, y, math.hypot(x - 15.5, y - 15.5) / 2, math.atan2(y - 15.5, x - 15.5)


def llanta():
    """Rueda sin radios: neumático, el aro de cromo y, dentro, el estator del motor con tres brazos."""
    t = Fina()
    for x, y, d, a in _polar():
        if d > 7.95:
            c = (0, 0, 0, 0)
        elif d > 6.1:
            c = R(NEGRO, 3 if d > 7.2 else 2)
        elif d > 5.1:
            c = R(NEGRO, 1)
        elif d > 4.1:
            c = R(CROMO, int(5 + 3 * math.cos(a + 2.2)))
        elif d < 1.6:
            c = R(CROMO, 7 if d < 0.8 else 4)
        elif abs(((a + math.pi / 2) % (2 * math.pi / 3)) - math.pi / 3) > math.pi / 3 - 0.42:
            c = R(NEGRO, 6)
        else:
            c = R(NEGRO, 0)
        t.px(x, y, c)
    return t


def aro():
    """El anillo de luz, con tres cortes para que se vea girar."""
    t = Fina()
    for x, y, d, a in _polar():
        si = 5.1 < d <= 6.1 and (a % (2 * math.pi / 3)) > 0.3
        t.px(x, y, R(BLANCO, 7) if si else (0, 0, 0, 0))
    return t


def radiador():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NEGRO, [1, 2, 6, 4][y % 4] + (1 if x % 5 == 0 else 0)))
    return t


def panel():
    """La pantalla del manillar: rayas de velocidad y una barra."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = R(NEGRO, 1)
            if y in (3, 5, 7) and 2 <= x <= 4 + y + (y == 5) * 3:
                k = R(CIAN, 4)
            if y >= 10 and y <= 12 and 2 <= x <= 13:
                k = R(ROSA, 4 if x < 10 else 1)
            t.px(x, y, k)
    return t


# ====================================================================== la moto (el origen, en el suelo y en el centro; +z es delante)
R_RUEDA, DELANTE, DETRAS, HORQUILLA = 7.04, 14.72, -12.8, 22.5
COLIN = giro('x', 22.5, (0, 11, -6))
DEP = giro('x', -22.5, (0, 11, 2))
CARA = giro('x', 22.5, (0, 9.4, 2.4))


def cuerpo():
    p = en(8, 8, 8)
    els = [
        # la batería es el chasis; delante, el radiador
        p((-2.6, 3.2, -6), (2.6, 10.6, 6.4), '#chapa'), p((-2.2, 2.4, -4.4), (2.2, 3.2, 5), '#goma'), p((-2.2, 4, 6.4), (2.2, 10, 7), '#rad'),
        p((-2, 10.2, -5.4), (2, 12, 3), '#chapa'), p((-1.6, 10.4, 4.8), (1.6, 13.4, 7.4), '#cromo_v'),
        # el asiento del que conduce, el tope y el de detrás
        p((-2.2, 11.2, -7), (2.2, 12.2, 1), '#cuero', off=(0, 3)), p((-2, 11.4, -8), (2, 14, -6.6), '#cuero', off=(0, 3)),
        p((-1.8, 12.2, -17), (1.8, 13.3, -6.4), '#cuero', off=(0, 3), rot=COLIN),
        p((-0.9, 9.4, -15), (0.9, 11, -5), '#chapa', rot=COLIN),
        # la pantalla del ordenador, encima del depósito
        p((-1.2, 14.4, 5.2), (1.2, 14.7, 7.6), '#panel', brillo=('up',), rot=DEP),
    ]
    # el basculante, el eje de atrás, los amortiguadores, los estribos y las toberas
    els += dos(p, (2.1, 6.1, -14), (3, 7.9, -4.4), '#cromo') + dos(p, (2, 5.6, -14.4), (3.4, 8.5, -11.4), '#junta') + dos(p, (1.9, 8, -9.6), (2.7, 13, -8.6), '#cromo_v', rot=giro('x', -22.5, (0, 8, -9)))
    els += dos(p, (2.6, 4.4, -5), (5, 5.1, -4), '#cromo') + dos(p, (2.6, 4.2, 3), (5.2, 4.9, 4.2), '#cromo') + dos(p, (1.9, 8.2, -18.2), (4.1, 10.2, -8.2), '#cromo') + dos(p, (1.8, 8, -18.5), (4.2, 10.4, -16.8), '#chapa')
    # las tapas de la batería, con sus aletas
    els += dos(p, (2.6, 6, -4.8), (3, 9.4, 5.4), '#rad')
    return els


def carroceria():
    """Lo pintado: el depósito, los costados, los bajos y el colín."""
    p = en(8, 8, 8)
    els = [p((-2.7, 10.6, 0.6), (2.7, 13.4, 8.6), '#pint', rot=DEP), p((-2.1, 13.4, 1.6), (2.1, 14.4, 8), '#pint', rot=DEP),
           p((-2.3, 11, -18.6), (2.3, 12.2, -5.4), '#pint', rot=COLIN), p((-1.7, 9.8, -19.4), (1.7, 11, -9), '#pint', rot=COLIN)]
    els += dos(p, (2.4, 9.4, 0.4), (3.5, 13.4, 8), '#pint') + dos(p, (2.6, 5, 5.2), (3.7, 11.6, 9), '#pint', rot=giro('x', 22.5, (0, 11, 7)))
    els += dos(p, (2.4, 2.9, -5.6), (3.5, 5, 6.4), '#pint') + dos(p, (2.4, 10.2, -7.4), (3, 11.4, 0.6), '#pint')
    return els


def cuerpo_neon():
    p = en(8, 8, 8)
    b = dict(brillo='todo')
    els = [p((-1.9, 11.1, -19.1), (1.9, 12, -18.5), '#neon', rot=COLIN, **b), p((-0.5, 14.4, 2), (0.5, 14.6, 4.8), '#neon', rot=DEP, **b)]
    els += dos(p, (3.4, 3.8, -5.2), (3.65, 4.3, 6), '#neon', **b) + dos(p, (3.4, 12.2, 1), (3.65, 12.7, 7.6), '#neon', **b) + dos(p, (3.6, 5.4, 6.8), (3.85, 11, 7.4), '#neon', rot=giro('x', 22.5, (0, 11, 7)), **b)
    els += dos(p, (2.25, 11.4, -18), (2.45, 11.8, -6.4), '#neon', rot=COLIN, **b) + dos(p, (2.4, 8.7, -18.7), (3.6, 9.7, -18.4), '#neon', **b)
    # las celdas de la batería, encendidas detrás de las aletas
    for z in (-3.6, -1.2, 1.2, 3.6):
        els += dos(p, (2.95, 6.7, z - 0.5), (3.1, 8.7, z + 0.5), '#neon', **b)
    return els


def horquilla():
    """Con el origen en el eje de la rueda de delante y la «y» a lo largo de la horquilla."""
    p = en(8, 8, 8)
    els = [p((-3, 8, -1), (3, 9.2, 1), '#chapa'), p((-0.9, 9.2, -0.9), (0.9, 11, 0.9), '#cromo_v'), p((-5.4, 10.5, -1.1), (5.4, 11.3, -0.3), '#cromo'),
           p((-1.7, 11.2, -1.5), (1.7, 11.7, 0.3), '#panel', brillo=('up',)), p((-2.4, 7.6, 1), (2.4, 11.8, 4), '#chapa', rot=CARA), p((-1.9, 11.4, 3), (1.9, 14.2, 3.3), '#cromo_v', rot=giro('x', -22.5, (0, 11.4, 3)))]
    els += dos(p, (2, -0.6, -0.7), (2.9, 11, 0.7), '#cromo_v') + dos(p, (1.9, -1.4, -1.4), (3.2, 1.4, 1.4), '#junta') + dos(p, (4.1, 10.35, -1.25), (6.6, 11.45, -0.15), '#goma') + dos(p, (3.6, 10.8, 0), (4.1, 11, 2), '#cromo')
    return els


def horquilla_pintada():
    p = en(8, 8, 8)
    return [p((-2.2, 7.1, -3.4), (2.2, 7.9, 3.2), '#pint'), p((-2.2, 7.1, 2.4), (2.2, 7.9, 6), '#pint', rot=giro('x', 22.5, (0, 7.5, 2.6))), p((-2.2, 7.1, -6.4), (2.2, 7.9, -2.6), '#pint', rot=giro('x', -22.5, (0, 7.5, -2.8))),
            p((-2.6, 11.2, 0.6), (2.6, 12.2, 4.2), '#pint', rot=CARA), *dos(p, (2.3, 8, 1.2), (2.8, 11.4, 4.2), '#pint', rot=CARA)]


def horquilla_neon():
    p = en(8, 8, 8)
    b = dict(brillo='todo')
    return [p((-2, 9.8, 3.9), (2, 10.4, 4.2), '#neon', rot=CARA, **b), p((-2, 8.4, 3.9), (-1.1, 9.8, 4.2), '#neon', rot=CARA, **b), p((1.1, 8.4, 3.9), (2, 9.8, 4.2), '#neon', rot=CARA, **b),
            *dos(p, (6.6, 10.6, -1), (6.9, 11.2, -0.4), '#neon', **b), *dos(p, (2.9, 2, -0.25), (3.1, 7.6, 0.25), '#neon', **b)]


def ruedas(luz):
    a = 1.9
    if luz:
        return [box([8 - a - 0.05, 8 - R_RUEDA, 8 - R_RUEDA], [8 + a + 0.05, 8 + R_RUEDA, 8 + R_RUEDA], {'east': fc('#aro', uv=[0, 0, 16, 16], glow=True), 'west': fc('#aro', uv=[0, 0, 16, 16], glow=True)})]
    return rueda(8, 8, 8, R_RUEDA, 2 * a, '#llanta', '#goma2')


def tinte(els, n=0):
    r = json.loads(json.dumps(els))
    for e in r:
        for c in e['faces'].values():
            c['tintindex'] = n
    return r


def en_eje(els):
    """La horquilla, puesta en su sitio (para el objeto): cada pieza gira con ella alrededor del eje de la rueda."""
    ang = math.radians(HORQUILLA)
    base = (8, 8 + R_RUEDA, 8 + DELANTE)
    r = json.loads(json.dumps(els))
    for e in r:
        rot = e.get('rotation')
        if rot is None:
            e['rotation'] = {'origin': [round(v, 3) for v in base], 'axis': 'x', 'angle': -22.5}
            d = (0, R_RUEDA, DELANTE)
        else:
            # la suma de los dos giros, alrededor del origen del suyo una vez movido
            oy, oz = rot['origin'][1] - 8, rot['origin'][2] - 8
            ny, nz = oy * math.cos(ang) + oz * math.sin(ang), -oy * math.sin(ang) + oz * math.cos(ang)
            d = (0, R_RUEDA + ny - oy, DELANTE + nz - oz)
            rot['origin'] = [rot['origin'][0], round(rot['origin'][1] + d[1], 3), round(rot['origin'][2] + d[2], 3)]
            a = rot['angle'] - 22.5
            if abs(a) < 1:
                del e['rotation']
            else:
                rot['angle'] = max(-45, min(45, a))
        for k in ('from', 'to'):
            e[k] = [round(e[k][i] + d[i], 3) for i in range(3)]
    return r


def build_moto():
    for t, n in ((pintura(), 'moto_pintura'), (neon_luz(), 'moto_neon_luz'), (goma(), 'moto_goma'), (radiador(), 'moto_radiador'), (panel(), 'moto_panel')):
        save(t, n)
    guardar(llanta(), 'moto_llanta')
    guardar(aro(), 'moto_aro')
    for n, els in (('moto', cuerpo()), ('moto_pintada', tinte(carroceria())), ('moto_neon', tinte(cuerpo_neon())), ('moto_horquilla', horquilla()), ('moto_horquilla_pintada', tinte(horquilla_pintada())),
                   ('moto_horquilla_neon', tinte(horquilla_neon())), ('moto_rueda', ruedas(False)), ('moto_rueda_neon', tinte(ruedas(True)))):
        modelo(n, TM, els)
    # el objeto, entera
    todo = cuerpo() + tinte(carroceria(), 2) + tinte(cuerpo_neon(), 1) + en_eje(horquilla()) + tinte(en_eje(horquilla_pintada()), 2) + tinte(en_eje(horquilla_neon()), 1)
    for z in (DELANTE, DETRAS):
        todo += ac.mover(ruedas(False), (0, R_RUEDA, z)) + tinte(ac.mover(ruedas(True), (0, R_RUEDA, z)), 1)
    # más abajo, para que quepa en lo que deja el juego
    todo = ac.mover(todo, (0, -8, 0))
    modelo('moto_item', TM, todo, display={
        'gui': {'rotation': [22, 128, 0], 'translation': [0, 0.6, 0], 'scale': [0.44, 0.44, 0.44]}, 'ground': {'translation': [0, 3, 0], 'scale': [0.3, 0.3, 0.3]}, 'fixed': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': [0.44, 0.44, 0.44]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.25, 0.25, 0.25]}, 'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, 3, 0], 'scale': [0.26, 0.26, 0.26]}})
    ac.objeto('moto_neon', 'moto_item')


# ====================================================================== las armas (apuntan a +z; la mano, en (8, 5, 6))
def en_mano(gui, alto=0, lado=0):
    k = 0.62
    m = {'rotation': [0, 180, 0], 'translation': [0, 2.2, 1], 'scale': [k, k, k]}
    t = {'rotation': [0, 180, 0], 'translation': [0, 1.5, 0.6], 'scale': [0.72, 0.72, 0.72]}
    return {'firstperson_righthand': m, 'firstperson_lefthand': m, 'thirdperson_righthand': t, 'thirdperson_lefthand': t, 'gui': {'rotation': [12, -62, 0], 'translation': [lado, alto, 0], 'scale': [gui, gui, gui]},
            'ground': {'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 90, 0], 'scale': [gui, gui, gui]}}


def build_armas():
    p = pieza
    luz = dict(brillo='todo')
    INC = giro('x', 22.5, (8, 7, 5))
    els = [
        # el cerrojo, partido en dos por la bobina que se ve por el hueco
        p((6.5, 8.6, 1), (9.5, 11.6, 6), '#chapa'), p((6.5, 8.6, 12.4), (9.5, 11.6, 18), '#chapa'), p((6.7, 10.4, 6), (9.3, 11.6, 12.4), '#cromo'), p((7, 8.8, 6), (9, 10.4, 12.4), '#rosa', **luz),
        p((6.6, 8.4, 7), (9.4, 10.4, 7.7), '#cromo_v'), p((6.6, 8.4, 8.9), (9.4, 10.4, 9.6), '#cromo_v'), p((6.6, 8.4, 10.8), (9.4, 10.4, 11.5), '#cromo_v'),
        # el cañón doble y la boca encendida
        p((7.2, 9.4, 18), (8.8, 11, 21), '#cromo'), p((7.5, 9.7, 20.9), (8.5, 10.7, 21.1), '#rosa', **luz), p((7, 7.4, 12), (9, 8.6, 19.4), '#cromo'), p((7.4, 7.7, 19.3), (8.6, 8.4, 19.6), '#cian', **luz),
        # la mira: el visor que marca a los enemigos
        p((7.4, 11.6, 3), (8.6, 12.4, 9), '#chapa'), p((6.9, 12.4, 4), (9.1, 14.6, 5), '#chapa'), p((7.2, 12.7, 3.9), (8.8, 14.3, 5.1), '#cian', **luz),
        # la empuñadura, el gatillo y el cargador de energía
        p((6.8, 2, 2.6), (9.2, 8.8, 6), '#goma', rot=INC), p((6.6, 1.2, 2.2), (9.4, 2.4, 6.4), '#cromo', rot=INC), p((7.6, 6, 8), (8.4, 8.6, 8.7), '#cromo_v'), p((7.3, 5.6, 6.6), (8.7, 6.1, 10.6), '#chapa'),
        p((6.4, 9, 2), (6.6, 9.6, 5.4), '#cian', **luz), p((9.4, 9, 2), (9.6, 9.6, 5.4), '#cian', **luz), p((6.4, 9.6, 13.2), (6.6, 10.2, 17.2), '#rosa', **luz), p((9.4, 9.6, 13.2), (9.6, 10.2, 17.2), '#rosa', **luz),
    ]
    json.dump(block_model({k: ac.B(v) for k, v in T.items()}, els, parent='minecraft:block/block', display=en_mano(0.82, 0.4, 0.4)), open(f'{px.OUT}/models/item/pistola_inteligente.json', 'w'))
    # la katana, de pie: la empuñadura abajo y la hoja hacia arriba
    s = dict(brillo='todo')
    els = [
        p((7.3, -3, 7), (8.7, 5.4, 9), '#cuero', off=(0, 3)), p((7.1, -3.8, 6.8), (8.9, -2.8, 9.2), '#cromo'), p((7.2, -0.2, 6.9), (8.8, 0.2, 9.1), '#rosa', **s), p((7.2, 2.4, 6.9), (8.8, 2.8, 9.1), '#rosa', **s),
        p((6.4, 5.4, 5.4), (9.6, 6.1, 10.6), '#chapa'), p((6.2, 5.55, 5.2), (9.8, 5.95, 10.8), '#cian', **s), p((7.4, 6.1, 7), (8.6, 7.4, 9), '#cromo_v'),
        # la hoja: el lomo oscuro y el filo de luz
        p((7.7, 7.4, 7.6), (8.3, 25, 8.8), '#chapa'), p((7.75, 7.4, 6.7), (8.25, 25, 7.6), '#cian', **s), p((7.85, 7.4, 6.4), (8.15, 25.4, 6.7), '#moto', **s),
        p((7.7, 24.4, 7.2), (8.3, 27.4, 8.4), '#chapa', rot=giro('x', -22.5, (8, 24.6, 8))), p((7.75, 24.4, 6.5), (8.25, 27.8, 7.2), '#cian', rot=giro('x', -22.5, (8, 24.6, 8)), **s),
    ]
    disp = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 5, 1], 'scale': [0.95, 0.95, 0.95]}, 'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, 5, 1], 'scale': [0.95, 0.95, 0.95]},
            'firstperson_righthand': {'rotation': [-14, 0, 8], 'translation': [1.13, 4.4, 1.13], 'scale': [0.7, 0.7, 0.7]}, 'firstperson_lefthand': {'rotation': [-14, 0, 8], 'translation': [1.13, 4.4, 1.13], 'scale': [0.7, 0.7, 0.7]},
            'gui': {'rotation': [0, 90, -45], 'translation': [-1.8, -1.8, 0], 'scale': [0.62, 0.62, 0.62]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 90, -45], 'translation': [-2, -2, 0], 'scale': [0.7, 0.7, 0.7]}}
    json.dump(block_model({k: ac.B(v) for k, v in dict(T, moto='moto_neon_luz').items()}, els, parent='minecraft:block/block', display=disp), open(f'{px.OUT}/models/item/katana_neon.json', 'w'))


if __name__ == '__main__':
    build_moto()
    build_armas()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        import render
        COLOR = [int(v) for v in sys.argv[3].split(',')] if len(sys.argv) > 3 else [255, 50, 200]
        PINT = [int(v) for v in sys.argv[4].split(',')] if len(sys.argv) > 4 else [199, 78, 189]
        _lee = render.load_tex

        def tintada(ref, frame=0):
            a = _lee(ref, frame)
            c = COLOR if any(k in ref for k in ('moto_neon_luz', 'moto_aro')) else PINT if 'moto_pintura' in ref else None
            if c is None:
                return a
            a = np.array(a, copy=True)
            a[..., :3] = a[..., :3] * np.array(c) / 255
            return a
        render.load_tex = tintada
        im = Image.new('RGB', (1800, 1200), (40, 44, 52))

        def pon(m, x, y, **k):
            q = render.render([(m, 0, 0)], size=600, **k)
            im.paste(Image.fromarray(np.asarray(q)[..., :3]) if not isinstance(q, Image.Image) else q.convert('RGB'), (x, y))
        for i, (yaw, pitch) in enumerate(((60, 18), (225, 24), (90, 0))):
            pon('voltaje_cromo:block/moto_item', i * 600, 0, yaw=yaw, pitch=pitch, scale=13, centro=(8, 9, 9))
        pon('voltaje_cromo:item/pistola_inteligente', 0, 600, yaw=70, pitch=15, scale=20, centro=(8, 8, 11))
        pon('voltaje_cromo:item/katana_neon', 600, 600, yaw=70, pitch=10, scale=15, centro=(8, 12, 8))
        pon('voltaje_cromo:block/moto_item', 1200, 600, yaw=0, pitch=10, scale=15, centro=(8, 9, 9))
        im.save(sys.argv[2])
    print('hecho')

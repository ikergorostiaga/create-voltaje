"""Los bloques y el sillón del Ciberespacio (Voltaje: Cromo 0.5.0).
    python3 arte_ciber.py [ver X.png]
Los iconos están en iconos_ciber.py.
"""
import json
import math
import sys

import numpy as np
from PIL import Image

import arte_cromo as ac
from arte_ciudad import AMAR, MORA, ROJO
from arte_cromo import B, CIAN, blockstate, modelo, objeto, pieza
from geo import box, fc
from piezas import giro
import px
from px import R, Tex, h2, ramp, save

NOCHE = ramp('#05070c', '#080b12', '#0c1019', '#111722', '#18202e', '#222d3f', '#304058', '#445a78')
TONOS = {'azul': CIAN, 'roja': ROJO, 'ambar': AMAR, 'morada': MORA}
CARAS = ('north', 'south', 'east', 'west', 'up', 'down')


def con(c, a):
    return (*c[:3], a)


def cubo(nombre, base, luz=None, rt='minecraft:cutout'):
    t = {'base': base, 'particle': base}
    els = [box((0, 0, 0), (16, 16, 16), {c: fc('#base', c) for c in CARAS})]
    if luz:
        t['luz'] = luz
        els.append(box((0, 0, 0), (16, 16, 16), {c: fc('#luz', c, glow=True) for c in CARAS}, shade=False))
    modelo(nombre, t, els, rt=rt)


def suelo():
    """La losa: casi negra, con una placa un poco hundida."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NOCHE, 2 + (h2(x, y, 5) - 0.5) * 0.7 - (0.6 if (x + y) % 2 else 0) * 0.5))
    t.border(1, 1, 14, 14, R(NOCHE, 4), R(NOCHE, 1))
    t.border(3, 3, 12, 12, R(NOCHE, 1), R(NOCHE, 3))
    return t


def rejilla(r, v):
    """La luz de la losa: el borde entero y, según cuál, una pista de circuito."""
    t = Tex()
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            t.px(x, y, con(R(r, 3 if (i + v) % 5 else 5), 235))
    pistas = {0: [], 1: [((3, 8), (6, 8)), ((6, 8), (6, 11)), ((6, 11), (12, 11))], 2: [((8, 3), (8, 6)), ((8, 6), (11, 6)), ((4, 12), (4, 9)), ((4, 9), (7, 9))], 3: [((3, 4), (3, 7)), ((3, 7), (9, 7)), ((9, 7), (9, 12))]}[v]
    for (x0, y0), (x1, y1) in pistas:
        for k in range(max(abs(x1 - x0), abs(y1 - y0)) + 1):
            t.px(x0 + (k if x1 > x0 else -k if x1 < x0 else 0), y0 + (k if y1 > y0 else -k if y1 < y0 else 0), con(R(r, 2), 215))
    if pistas:
        for x, y in (pistas[0][0], pistas[-1][1]):
            t.px(x, y, con(R(r, 5), 255))
    return t


def luz(r):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            k = 5.2 - d * 0.32 + (0.7 if (x + y) % 8 == 0 else 0)
            t.px(x, y, R(r, 6 if d > 7 else 2.4 if d > 6 else k))
    return t


def datos():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(NOCHE, 1.6 + (h2(x // 2, y // 2, 9) - 0.5) * 1.3))
    t.border(0, 0, 15, 15, R(NOCHE, 4), R(NOCHE, 0))
    for y in (4, 8, 12):
        t.hline(2, 13, y, R(NOCHE, 0)); t.hline(2, 13, y - 1, R(NOCHE, 3))
    return t


def leds():
    """Filas de luces que se encienden y se apagan."""
    fr = []
    for f in range(8):
        t = Tex()
        for y in (2, 6, 10, 14):
            for x in range(2, 14, 2):
                k = h2(x, y, 40 + f // 2 * (1 if h2(x, y, 3) < 0.5 else 2))
                if h2(x, y, 11) < 0.62 and k < 0.6:
                    t.px(x, y, con(R(CIAN if h2(x, y, 17) < 0.72 else MORA if h2(x, y, 19) < 0.6 else ROJO, 3 + 2 * k), 240))
        fr.append(t)
    return px.strip(fr)


def fuego():
    """El muro de fuego: hexágonos rojos con una ola que sube."""
    fr = []
    for f in range(16):
        t = Tex()
        for y in range(16):
            for x in range(16):
                ola = 0.5 + 0.5 * math.sin((y + f) * math.pi / 8)
                xx = x + (4 if y // 8 % 2 else 0)
                hexa = (xx % 8 == 0 and y % 8 < 5) or (y % 8 in (5, 6, 7) and abs((xx % 8) - 4) == {5: 3, 6: 2, 7: 1}[y % 8]) or (y % 8 == 7 and xx % 8 == 4)
                a = 60 + 55 * ola
                c = R(ROJO, 2.2 + ola)
                if hexa:
                    a, c = 170 + 70 * ola, R(ROJO, 3.4 + ola * 1.6)
                if h2(x, y + f, 7) < 0.02:
                    a, c = 255, R(ROJO, 7)
                t.px(x, y, con(c, int(a)))
        fr.append(t)
    return px.strip(fr)


def codigo(r, vacio=False):
    """La pantalla de un nodo: renglones de código que suben."""
    if vacio:
        t = Tex(fill=R(NOCHE, 1))
        t.border(0, 0, 15, 15, R(NOCHE, 4), R(NOCHE, 2))
        for i in range(5):
            t.px(5 + i, 5 + i, R(ROJO, 2)); t.px(9 - i, 5 + i, R(ROJO, 2))
        return t
    fr = []
    for f in range(8):
        t = Tex(fill=con(R(r, 0), 255))
        for y in range(16):
            fila = (y + f * 2) % 16
            if fila % 2 == 0:
                largo = 4 + int(h2(fila, 0, 23) * 9)
                for x in range(1 + int(h2(fila, 1, 5) * 3), min(15, largo + 2)):
                    if h2(x, fila, 29) < 0.8:
                        t.px(x, y, R(r, 4 + 2 * h2(x, fila, 31)))
        t.border(0, 0, 15, 15, R(r, 3), R(r, 2))
        fr.append(t)
    return px.strip(fr)


def haz():
    """La columna de luz de la salida: se va borrando hacia arriba."""
    fr = []
    for f in range(8):
        t = Tex(16, 16)
        for y in range(16):
            for x in range(16):
                d = abs(x - 7.5) / 8
                k = (y / 15) ** 1.3 * (1 - d * 0.55)
                raya = 0.55 + 0.45 * (h2(x, 0, 61) if (y * 2 + f * 2 + int(h2(x, 1, 7) * 16)) % 16 < 9 else 0)
                t.px(x, y, con(R(CIAN, 4 + 2 * raya), int(max(3, 190 * k * raya))))
        fr.append(t)
    return px.strip(fr)


def circulo():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 6.1 < d < 7.9:
                t.px(x, y, con(R(CIAN, 6), 255))
            elif 3.6 < d < 4.9:
                t.px(x, y, con(R(CIAN, 4), 230))
            elif d < 7.9:
                t.px(x, y, con(R(CIAN, 2 + (x + y) % 2), 120))
    return t


# ====================================================================== los modelos
def nodo(nombre, pantalla, neon):
    t = {**ac.T, 'pantalla': pantalla, 'neon': neon}
    p = pieza
    els = [p((2, 0, 2), (14, 2, 14), '#chapa'), p((1.6, 0.8, 1.6), (14.4, 1.3, 14.4), '#neon', brillo='todo'), p((4, 2, 4), (12, 9, 12), '#chapa'),
           p((5.4, 9, 5.4), (10.6, 11, 10.6), '#cromo'), p((3.6, 3, 5), (4, 8, 11), '#neon', brillo='todo'), p((12, 3, 5), (12.4, 8, 11), '#neon', brillo='todo'),
           p((5, 3, 3.6), (11, 8, 4), '#neon', brillo='todo'), p((5, 3, 12), (11, 8, 12.4), '#neon', brillo='todo')]
    # la cabeza: un cubo con pantalla en las cuatro caras
    els += [p((3, 11, 3), (13, 21, 13), '#junta')]
    els.append(box((2.8, 11.6, 2.8), (13.2, 20.4, 13.2), {c: fc('#pantalla', uv=[0, 0, 16, 16], glow=True) for c in ('north', 'south', 'east', 'west')}, shade=False))
    for x in (2.4, 12.4):
        for z in (2.4, 12.4):
            els.append(p((x, 10.6, z), (x + 1.2, 21.4, z + 1.2), '#cromo_v'))
    els += [p((4, 21, 4), (12, 22, 12), '#chapa'), p((6, 22, 6), (10, 24, 10), '#neon', brillo='todo')]
    modelo(nombre, t, els)


def salida():
    t = {**ac.T, 'circulo': 'salida_circulo', 'haz': 'salida_haz', 'particle': 'salida_circulo'}
    els = [box((-4, 0.3, -4), (20, 0.3, 20), {'up': fc('#circulo', uv=[0, 0, 16, 16], glow=True)}, shade=False),
           box((-1, 1.2, -1), (17, 1.2, 17), {c: fc('#circulo', uv=[0, 0, 16, 16], glow=True) for c in ('up', 'down')}, shade=False)]
    for a in (0, 45, -45):
        g = giro('y', a, (8, 8, 8)) if a else None
        els.append(box((-1, 0.5, 8), (17, 32, 8), {c: fc('#haz', uv=[0, 0, 16, 16], glow=True) for c in ('north', 'south')}, rot=g, shade=False))
    els.append(box((8, 0.5, -1), (8, 32, 17), {c: fc('#haz', uv=[0, 0, 16, 16], glow=True) for c in ('east', 'west')}, shade=False))
    modelo('salida_red', t, els, rt='minecraft:translucent')


CADERA = (8, 9, -2)
S = math.sqrt(0.5)


def rec(x0, x1, a0, a1, n0, n1, tex, **k):
    """Una pieza pegada a la espalda, que va a 45 grados: a, desde la cadera hacia la cabeza; n, hacia el que se sienta."""
    a, n = (a0 + a1) / 2, (n0 + n1) / 2
    cy, cz = CADERA[1] + a * S + n * S, CADERA[2] - a * S + n * S
    return pieza((x0, cy - (n1 - n0) / 2, cz - (a1 - a0) / 2), (x1, cy + (n1 - n0) / 2, cz + (a1 - a0) / 2), tex, rot=giro('x', 45, (8, cy, cz)), **k)


def sillon():
    p = pieza
    els = [
        # la peana, el pie y la torre de los servidores, debajo del respaldo
        p((1.5, 0, -14), (14.5, 1.4, 12), '#chapa'), p((0.7, 0, -12), (1.5, 0.9, 10), '#cromo'), p((14.5, 0, -12), (15.3, 0.9, 10), '#cromo'),
        p((1.3, 1.4, -13.6), (1.9, 1.8, 11.6), '#cian', brillo='todo'), p((14.1, 1.4, -13.6), (14.7, 1.8, 11.6), '#cian', brillo='todo'),
        p((5, 1.4, -4), (11, 4.2, 5), '#chapa'), p((4.7, 2, -2), (5, 3.6, 3), '#rosa', brillo='todo'), p((11, 2, -2), (11.3, 3.6, 3), '#rosa', brillo='todo'),
        p((3, 1.4, -15.6), (13, 9.4, -8.6), '#chapa'), p((3.6, 9.4, -15), (12.4, 10, -10), '#junta'),
        *[p((2.7, 2.6 + i * 2.2, -14.4), (3, 3.6 + i * 2.2, -9.6), '#cian' if i != 1 else '#rosa', brillo='todo') for i in range(3)],
        *[p((13, 2.6 + i * 2.2, -14.4), (13.3, 3.6 + i * 2.2, -9.6), '#cian' if i != 1 else '#rosa', brillo='todo') for i in range(3)],
        *[p((4.2, 2.4 + i * 2.2, -15.9), (11.8, 3.8 + i * 2.2, -15.6), '#junta') for i in range(3)],
        # el asiento y el reposapiernas
        p((2.4, 4.2, -5), (13.6, 5.2, 6), '#chapa'), p((3, 5.2, -4), (13, 6.9, 5.4), '#cuero'), p((3.2, 4.4, 6), (12.8, 5.2, 13), '#chapa'), p((3.6, 5.2, 6.2), (12.4, 6.8, 12.4), '#cuero'),
        p((3.2, 4.4, 13), (12.8, 9.4, 14), '#cromo'), p((3, 4.6, -4.6), (3.3, 5, 12.6), '#cian', brillo='todo'), p((12.7, 4.6, -4.6), (13, 5, 12.6), '#cian', brillo='todo'),
        # los reposabrazos: el derecho, con el mando
        p((0.4, 9.2, -4.6), (2.6, 10.6, 4.6), '#cuero'), p((13.4, 9.2, -4.6), (15.6, 10.6, 4.6), '#cuero'), p((1, 4.4, -1), (2.4, 9.2, 1), '#cromo_v'), p((13.6, 4.4, -1), (15, 9.2, 1), '#cromo_v'),
        p((13.7, 10.6, 1.4), (15.3, 11.2, 4.2), '#chapa'), p((13.9, 11.2, 1.7), (15.1, 11.4, 3.9), '#cian', brillo='todo'),
        # el respaldo: la chapa, los cojines y las luces de los cantos
        rec(2.6, 13.4, -1, 14, -4.6, -3.6, '#chapa'), rec(3.2, 12.8, -0.4, 5.6, -3.6, -2.2, '#cuero'), rec(3.2, 12.8, 6, 12.6, -3.6, -2.2, '#cuero'),
        rec(2.3, 2.7, 0, 13.6, -4.2, -3.7, '#rosa', brillo='todo'), rec(13.3, 13.7, 0, 13.6, -4.2, -3.7, '#rosa', brillo='todo'),
        # el casco: la nuca, las dos orejeras y la visera, abierto por delante
        rec(3.8, 12.2, 12.6, 20.6, -5.2, -4, '#chapa'), rec(4.6, 11.4, 13, 19.6, -4, -3, '#cuero'), rec(2.6, 3.8, 13.6, 20, -5, 0.6, '#chapa'), rec(12.2, 13.4, 13.6, 20, -5, 0.6, '#chapa'),
        rec(2.3, 2.6, 15, 18.6, -3.4, -0.4, '#cian', brillo='todo'), rec(13.4, 13.7, 15, 18.6, -3.4, -0.4, '#cian', brillo='todo'),
        rec(3, 13, 20.4, 21.6, -5, 1.6, '#cromo'), rec(5, 11, 21.6, 22.6, -3.6, 0, '#chapa'), rec(6.4, 9.6, 22.6, 22.9, -2.6, -1, '#cian', brillo='todo'),
        # los cables, de la torre a la nuca
        p((4.4, 10, -14.6), (5.4, 19, -13.6), '#goma'), p((10.6, 10, -14.6), (11.6, 19, -13.6), '#goma'), p((7.4, 10, -15.2), (8.6, 21, -14), '#goma'),
    ]
    return els


def mover(els, dz):
    r = []
    for e in els:
        e = json.loads(json.dumps(e))
        e['from'][2] += dz; e['to'][2] += dz
        if 'rotation' in e:
            e['rotation']['origin'][2] += dz
        r.append(e)
    return r


def build():
    save(suelo(), 'red_base')
    for n, r in TONOS.items():
        for v in range(4):
            save(rejilla(r, v), f'red_{n}_luz{v}'); cubo(f'red_{n}_{v}', 'red_base', f'red_{n}_luz{v}')
        blockstate(f'red_{n}', {'variants': {'': [{'model': B(f'red_{n}_{v}'), 'weight': 5 if v == 0 else 1} for v in range(4)]}}); objeto(f'red_{n}', f'red_{n}_1')
        save(luz(r), f'luz_red_{n}')
        modelo(f'luz_red_{n}', {'base': f'luz_red_{n}', 'particle': f'luz_red_{n}'}, [box((0, 0, 0), (16, 16, 16), {c: fc('#base', c, glow=True) for c in CARAS}, shade=False)])
        blockstate(f'luz_red_{n}', {'variants': {'': {'model': B(f'luz_red_{n}')}}}); objeto(f'luz_red_{n}', f'luz_red_{n}')
    save(datos(), 'cubo_datos'); save(leds(), 'cubo_datos_luz', anim={'frametime': 7}); cubo('cubo_datos', 'cubo_datos', 'cubo_datos_luz')
    blockstate('cubo_datos', {'variants': {'': [{'model': B('cubo_datos'), 'y': y} for y in (0, 90, 180, 270)]}}); objeto('cubo_datos', 'cubo_datos')
    save(fuego(), 'muro_fuego', anim={'frametime': 2, 'interpolate': True})
    modelo('muro_fuego', {'base': 'muro_fuego', 'particle': 'muro_fuego'}, [box((0, 0, 0), (16, 16, 16), {c: fc('#base', c, glow=True) for c in CARAS}, shade=False)], rt='minecraft:translucent')
    blockstate('muro_fuego', {'variants': {'': {'model': B('muro_fuego')}}})
    save(circulo(), 'salida_circulo'); save(haz(), 'salida_haz', anim={'frametime': 2}); salida(); blockstate('salida_red', {'variants': {'': {'model': B('salida_red')}}})
    save(codigo(AMAR), 'nodo_pantalla', anim={'frametime': 4}); save(codigo(MORA), 'boveda_pantalla', anim={'frametime': 4}); save(codigo(AMAR, True), 'nodo_vacio')
    save(ac.neon(AMAR, 91), 'neon_ambar'); save(ac.neon(MORA, 92), 'neon_morado')
    nodo('nodo_datos', 'nodo_pantalla', 'neon_ambar'); nodo('nodo_boveda', 'boveda_pantalla', 'neon_morado'); nodo('nodo_vacio', 'nodo_vacio', 'junta')
    blockstate('nodo_datos', {'variants': {f'boveda={b},vacio={v}': {'model': B('nodo_vacio' if v == 'true' else 'nodo_boveda' if b == 'true' else 'nodo_datos')} for b in ('false', 'true') for v in ('false', 'true')}})
    # el respaldo y el casco se salen del bloque de los pies: van en el de la cabecera
    todo = sillon(); atras = [e for e in todo if 'rotation' in e]
    modelo('sillon_inmersion', ac.T, [e for e in todo if 'rotation' not in e])
    modelo('sillon_inmersion_casco', ac.T, mover(atras, 16))
    blockstate('sillon_inmersion', {'variants': {f'facing={d},parte={q}': {'model': B('sillon_inmersion' if q == 'pies' else 'sillon_inmersion_casco'), 'y': y} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for q in ('pies', 'cabecera')}})
    modelo('sillon_inmersion_item', ac.T, mover(todo, 9), display={
        'gui': {'rotation': [30, 45, 0], 'translation': [0.6, -1.4, 0], 'scale': [0.44, 0.44, 0.44]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.2, 0.2, 0.2]},
        'fixed': {'rotation': [0, 90, 0], 'translation': [0, -1, 0], 'scale': [0.4, 0.4, 0.4]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.24, 0.24, 0.24]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.26, 0.26, 0.26]}})
    objeto('sillon_inmersion', 'sillon_inmersion_item')
    # la malla de luz de los que están dentro
    a = np.zeros((64, 64, 4), np.uint8)
    for y in range(64):
        for x in range(64):
            k = 90 if x % 8 == 0 or y % 8 == 0 else 14
            if y % 32 in (0, 1, 2):
                k = 255
            if h2(x // 4, y // 4, 3) < 0.06:
                k = max(k, 150)
            a[y, x] = (k, k, k, 255)
    Image.fromarray(a).save(f'{px.OUT}/textures/luz/avatar.png')


def ver(ruta):
    import render
    w = Image.new('RGB', (6 * 300, 2 * 300), (20, 22, 30))
    l = [('sillon_inmersion_item', 40, 24, 8), ('sillon_inmersion_item', 220, 20, 8), ('nodo_datos', 30, 24, 10), ('nodo_boveda', 30, 24, 10), ('salida_red', 30, 24, 7), ('muro_fuego', 30, 24, 11),
         ('red_azul_1', 30, 24, 11), ('red_roja_2', 30, 24, 11), ('red_ambar_3', 30, 24, 11), ('red_morada_0', 30, 24, 11), ('luz_red_azul', 30, 24, 11), ('cubo_datos', 30, 24, 11)]
    for i, (m, yaw, pitch, esc) in enumerate(l):
        q = render.render([(f'voltaje_cromo:block/{m}', 0, 0)], size=300, yaw=yaw, pitch=pitch, scale=esc, centro=(8, 10, 0) if 'sillon' in m else (8, 10, 8))
        w.paste(Image.fromarray(np.asarray(q)[..., :3].astype(np.uint8)), (i % 6 * 300, i // 6 * 300))
    w.save(ruta)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

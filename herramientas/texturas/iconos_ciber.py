"""Los objetos del Ciberespacio: los cuatro programas, la cubierta, el disco y el virus domesticado.
    python3 iconos_ciber.py [ver X.png]
"""
import json
import math
import sys

import numpy as np
from PIL import Image

import arte_cromo as ac
from arte_cromo import pieza
import cromo_iconos as ci
from cromo_iconos import aro, bola, caja, cilindro, curva, girada, menos, tubo
from geo import block_model
import px

CI, RO, AM, MO, VE = '!38e8ff', '!ff3cbe', '!ffd22e', '!a05cff', '!3cff8a'


def salto_paquete():
    """Un cubo de datos que deja atrás sus copias."""
    f = []
    for i, (x, m, c) in enumerate(((-0.62, 0.15, '!12566a'), (-0.32, 0.2, '!1a8aa6'), (0.3, 0.36, '#121826'))):
        f.append((caja((x, x * 0.45, 0), (m, m, m), 0.03), c))
    k = 0.36
    for a in (-1, 1):
        for b in (-1, 1):
            f += [(tubo((0.3 + a * k, 0.135 + b * k, -k), (0.3 + a * k, 0.135 + b * k, k), 0.045), CI), (tubo((0.3 + a * k, 0.135 - k, b * k), (0.3 + a * k, 0.135 + k, b * k), 0.045), CI), (tubo((0.3 - k, 0.135 + a * k, b * k), (0.3 + k, 0.135 + a * k, b * k), 0.045), CI)]
    for s in (-0.17, 0, 0.17):      # la flecha doble
        pass
    for d in (0, 0.22):
        f += [(tubo((0.1 + d, 0.33, 0.4), (0.26 + d, 0.135, 0.4), 0.045), '!ffffff'), (tubo((0.26 + d, 0.135, 0.4), (0.1 + d, -0.06, 0.4), 0.045), '!ffffff')]
    return dict(formas=f, yaw=-26, pitch=20, zoom=1.06)


def parche():
    """Una tirita de luz verde con el circuito impreso."""
    f = [(caja((0, 0, 0), (0.88, 0.34, 0.07), 0.07), '#12352a'), (caja((0, 0, 0.05), (0.32, 0.36, 0.07), 0.03), 'cromo'), (caja((0, 0, 0.11), (0.21, 0.07, 0.05), 0.01), VE), (caja((0, 0, 0.11), (0.07, 0.21, 0.05), 0.01), VE)]
    for s in (-1, 1):
        f += [(tubo((s * 0.4, 0.17, 0.09), (s * 0.72, 0.17, 0.09), 0.035), VE), (tubo((s * 0.4, 0, 0.09), (s * 0.62, 0, 0.09), 0.035), VE), (tubo((s * 0.4, -0.17, 0.09), (s * 0.72, -0.17, 0.09), 0.035), VE), (bola((s * 0.72, 0.17, 0.09), 0.055), VE), (bola((s * 0.62, 0, 0.09), 0.055), VE), (bola((s * 0.72, -0.17, 0.09), 0.055), VE)]
    return dict(formas=[(girada(g, 2, 38), m) for g, m in f], yaw=-18, pitch=14, zoom=1.0)


def cubierta():
    """Un teclado sin pantalla, con la diadema de electrodos encima."""
    f = [(caja((0, -0.3, 0), (0.86, 0.1, 0.52), 0.05), '#171c2a'), (caja((0, -0.36, 0), (0.88, 0.05, 0.54), 0.03), 'cromo'), (caja((0, -0.33, 0.53), (0.7, 0.03, 0.03), 0.01), RO)]
    for z in range(3):
        for x in range(7):
            f.append((caja((-0.62 + x * 0.17, -0.19, -0.02 + z * 0.17), (0.06, 0.03, 0.06), 0.02), {0: CI, 1: '#39435a', 2: '#39435a'}[(x * 2 + z) % 3]))
    f += [(caja((0.68, -0.19, 0.14), (0.09, 0.04, 0.26), 0.02), RO), (caja((-0.02, -0.15, -0.34), (0.72, 0.07, 0.1), 0.03), 'oscuro'), (caja((-0.02, -0.12, -0.24), (0.62, 0.05, 0.02), 0.01), CI)]
    f += [(curva([(0.5 * math.cos(a), 0.02 + 0.78 * math.sin(a), -0.3) for a in np.linspace(0, math.pi, 9)], 0.06), 'cromo'), (bola((0.5, 0.0, -0.3), 0.13), CI), (bola((-0.5, 0.0, -0.3), 0.13), CI), (bola((0, 0.8, -0.28), 0.1), RO)]
    return dict(formas=f, yaw=-28, pitch=30, zoom=0.98)


def disco_datos():
    """Un cristal de memoria: la oblea morada con su marco y el agujero de luz."""
    f = [(menos(caja((0, 0, 0), (0.72, 0.72, 0.08), 0.08), caja((0, 0, 0.1), (0.56, 0.56, 0.1), 0.05)), 'cromo'), (caja((0, 0, 0), (0.58, 0.58, 0.05), 0.02), '#1a1030')]
    f += [(aro((0, 0, 0.07), r, 0.035, 2), c) for r, c in ((0.46, MO), (0.33, MO), (0.2, CI))] + [(bola((0, 0, 0.07), 0.09), '!ffffff')]
    f += [(tubo((0.33, 0.33, 0.08), (0.52, 0.52, 0.08), 0.035), CI), (tubo((-0.33, -0.33, 0.08), (-0.52, -0.52, 0.08), 0.035), CI), (caja((0.5, -0.64, 0.09), (0.14, 0.05, 0.03), 0.01), RO)]
    return dict(formas=[(girada(g, 2, 14), m) for g, m in f], yaw=-32, pitch=18, zoom=1.02)


def virus_domesticado():
    """El virus, dentro de su cápsula de cristal."""
    f = [(caja((0, 0.02, 0), (0.42, 0.37, 0.42), 0.05), '#121a22')]
    k, h = 0.42, 0.37
    for a in (-1, 1):
        for b in (-1, 1):
            f += [(tubo((a * k, 0.02 + b * h, -k), (a * k, 0.02 + b * h, k), 0.045), VE), (tubo((a * k, 0.02 - h, b * k), (a * k, 0.02 + h, b * k), 0.045), VE), (tubo((-k, 0.02 + a * h, b * k), (k, 0.02 + a * h, b * k), 0.045), VE)]
        f += [(caja((a * 0.3, 0.54, 0), (0.09, 0.13, 0.09), 0.03), VE), (caja((a * 0.18, 0.1, 0.44), (0.09, 0.1, 0.04), 0.02), '!eafff2'), (caja((a * 0.6, -0.06, 0), (0.08, 0.16, 0.13), 0.03), VE)]
    f += [(caja((0, -0.14, 0.44), (0.13, 0.03, 0.03), 0.01), '!eafff2'), (cilindro((0, -0.66, 0), 0.56, 0.1), 'cromo'), (aro((0, -0.56, 0), 0.5, 0.04), CI)]
    return dict(formas=f, yaw=-26, pitch=16, zoom=1.02)


PIEZAS = {'salto_paquete': salto_paquete, 'parche': parche, 'cubierta': cubierta, 'disco_datos': disco_datos, 'virus_domesticado': virus_domesticado}


def filo():
    """La espada: la empuñadura es de verdad y la hoja, trozos de luz que no se tocan."""
    b = dict(brillo='todo')
    e = [pieza((7.3, 0, 7.3), (8.7, 6, 8.7), '#cuero'), pieza((7, -0.8, 7), (9, 0, 9), '#cromo'), pieza((7.2, 1.4, 7.2), (8.8, 1.8, 8.8), '#cian', **b), pieza((7.2, 3.6, 7.2), (8.8, 4, 8.8), '#cian', **b),
         pieza((6.8, 6, 5.4), (9.2, 7.2, 10.6), '#chapa'), pieza((6.6, 6.4, 5), (9.4, 6.8, 5.4), '#cian', **b), pieza((6.6, 6.4, 10.6), (9.4, 6.8, 11), '#cian', **b), pieza((7.4, 7.2, 6.6), (8.6, 7.8, 9.8), '#cromo')]
    y = 8.2
    for i, (h, a, d) in enumerate(((4.2, 1.5, 0), (3.4, 1.45, 0.25), (3.8, 1.4, -0.15), (3, 1.3, 0.3), (2.6, 1.1, 0), (1.8, 0.75, -0.35))):
        e.append(pieza((7.75, y, 8.2 - a + d), (8.25, y + h, 8.2 + a + d), '#cian', **b))
        if i < 5:
            e.append(pieza((7.55, y + 0.4, 8 - 0.3 + d), (8.45, y + h - 0.4, 8 + 0.3 + d), '#blanco', **b))
        y += h + 0.3
    for z, yy, s in ((5.4, 14, 0.5), (10.9, 18.6, 0.6), (5.9, 22, 0.45), (10.4, 24.6, 0.4)):      # los pixeles sueltos
        e.append(pieza((8 - s / 2, yy, z), (8 + s / 2, yy + s, z + s), '#cian', **b))
    d = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 4, 0.8], 'scale': [0.95, 0.95, 0.95]}, 'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, 4, 0.8], 'scale': [0.95, 0.95, 0.95]},
         'firstperson_righthand': {'rotation': [-8, 0, 4], 'translation': [0.6, 2.6, 0], 'scale': [0.8, 0.8, 0.8]}, 'firstperson_lefthand': {'rotation': [-8, 0, -4], 'translation': [0.6, 2.6, 0], 'scale': [0.8, 0.8, 0.8]},
         'gui': {'rotation': [0, 90, -45], 'translation': [-2.6, -2.6, 0], 'scale': [0.62, 0.62, 0.62]}, 'ground': {'rotation': [90, 0, 0], 'translation': [0, 1, -3], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 90, -45], 'translation': [-2.6, -2.6, 0], 'scale': [0.66, 0.66, 0.66]}}
    tex = {**ac.T, 'blanco': 'luz_red_azul'}
    json.dump(block_model({k: ac.B(v) for k, v in tex.items()}, e, parent='minecraft:block/block', render_type='minecraft:cutout', display=d), open(f'{px.OUT}/models/item/filo_datos.json', 'w'))


def pulso():
    """El cañón de pulsos: tres anillos en fila y la punta que carga."""
    b = dict(brillo='todo')
    e = [pieza((7.2, 0.4, 9), (8.8, 5, 11.4), '#cuero'), pieza((6.4, 5, 5), (9.6, 8.6, 12.6), '#chapa'), pieza((6.2, 6.4, 6), (6.4, 7.2, 12), '#rosa', **b), pieza((9.6, 6.4, 6), (9.8, 7.2, 12), '#rosa', **b), pieza((7.4, 8.6, 6), (8.6, 9.2, 11.6), '#cromo'), pieza((6.8, 5.4, 12.6), (9.2, 8.2, 13.4), '#cromo'),
         pieza((7.5, 6.3, -4), (8.5, 7.3, 5), '#cian', **b), pieza((7.2, 3.2, 6.4), (8.8, 5, 8.8), '#junta'), pieza((7.4, 3.6, 6.2), (8.6, 4.4, 6.4), '#cian', **b)]
    for z, r in ((3, 2.7), (0.2, 2.3), (-2.6, 1.9)):
        for x0, y0, x1, y1 in ((-r, r - 0.7, r, r), (-r, -r, r, -r + 0.7), (-r, -r + 0.7, -r + 0.7, r - 0.7), (r - 0.7, -r + 0.7, r, r - 0.7)):
            e.append(pieza((8 + x0, 6.8 + y0, z), (8 + x1, 6.8 + y1, z + 1.1), '#cromo'))
        e.append(pieza((8 - r - 0.15, 6.8 - 0.5, z + 0.3), (8 - r, 6.8 + 0.5, z + 0.8), '#rosa', **b)); e.append(pieza((8 + r, 6.8 - 0.5, z + 0.3), (8 + r + 0.15, 6.8 + 0.5, z + 0.8), '#rosa', **b))
    e.append(pieza((7.1, 5.9, -5.6), (8.9, 7.7, -4), '#cian', **b))
    d = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 3, 0.5], 'scale': [0.75, 0.75, 0.75]}, 'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, 3, 0.5], 'scale': [0.75, 0.75, 0.75]},
         'firstperson_righthand': {'rotation': [0, 4, 0], 'translation': [0.4, 2.8, 0], 'scale': [0.75, 0.75, 0.75]}, 'firstperson_lefthand': {'rotation': [0, -4, 0], 'translation': [0.4, 2.8, 0], 'scale': [0.75, 0.75, 0.75]},
         'gui': {'rotation': [22, 60, 0], 'translation': [-1.6, 1, 0], 'scale': [0.86, 0.86, 0.86]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.45, 0.45, 0.45]}, 'fixed': {'rotation': [0, -90, 0], 'translation': [0, 1, 0], 'scale': [0.8, 0.8, 0.8]}}
    json.dump(block_model({k: ac.B(v) for k, v in ac.T.items()}, e, parent='minecraft:block/block', render_type='minecraft:cutout', display=d), open(f'{px.OUT}/models/item/pulso.json', 'w'))


def build():
    r = {n: ci.guardar(n, f()) for n, f in PIEZAS.items()}
    filo(); pulso()
    return r


if __name__ == '__main__':
    r = build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        import render
        w = Image.new('RGB', (5 * 210 + 600, 300), (139, 139, 139))
        for i, (n, im) in enumerate(r.items()):
            q = im[0].resize((192, 192), 0); w.paste(q, (i * 210 + 5, 5), q)
        for i, (m, y, e) in enumerate((('filo_datos', 70, 8), ('pulso', 60, 12))):
            q = render.render([(f'voltaje_cromo:item/{m}', 0, 0)], size=300, yaw=y, pitch=24, scale=e, centro=(8, 14, 8) if i == 0 else (8, 6, 4)); w.paste(Image.fromarray(np.asarray(q)[..., :3].astype(np.uint8)), (5 * 210 + i * 300, 0))
        w.save(sys.argv[2])
    print('hecho')

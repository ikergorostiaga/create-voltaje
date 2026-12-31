"""Los objetos de la Ciudad de Neón: teléfono, créditos, comida, paquete, chip y el paraguas (en 3D).
    python3 iconos_ciudad.py [ver X.png]
"""
import json
import math
import random
import sys

import numpy as np
from PIL import Image

import arte_cromo as ac
from arte_cromo import CIAN, pieza
from arte_ciudad import save
import cromo_iconos as ci
from cromo_iconos import aro, bola, caja, cilindro, corte, curva, girada, huevo, menos, tubo
from geo import block_model
import px
from px import R, Tex, h2


def telefono():
    """Fino y de cristal, con la pantalla llena de iconos y el mapa abajo."""
    f = [(caja((0, 0, 0), (0.46, 0.9, 0.09), 0.1), 'cromo'), (caja((0, 0, 0.06), (0.4, 0.82, 0.06), 0.06), '#0c1420')]
    for i, c in enumerate(('!ffd22e', '!ff3cbe', '!38e8ff', '!3cff8a', '!ff9a2e', '!a05cff')):
        f.append((caja((-0.24 + i % 3 * 0.24, 0.5 - i // 3 * 0.25, 0.13), (0.09, 0.09, 0.03), 0.02), c))
    f += [(caja((0, -0.36, 0.12), (0.34, 0.32, 0.03), 0.02), '!0e4a5c'), (tubo((-0.3, -0.52, 0.16), (-0.02, -0.34, 0.16), 0.035), '!ffd22e'), (tubo((-0.02, -0.34, 0.16), (0.26, -0.14, 0.16), 0.035), '!ffd22e'), (bola((0.26, -0.14, 0.17), 0.075), '!ff3cbe')]
    return dict(formas=[(girada(g, 2, -14), m) for g, m in f], yaw=-24, pitch=12, zoom=0.98)


def credito():
    """Una ficha de cristal verde con la K del kilovatio."""
    f = [(cilindro((0, 0, 0), 0.82, 0.1, 2, 0.05), 'cromo'), (cilindro((0, 0, 0.05), 0.66, 0.08, 2, 0.02), '!16a862')]
    for a, b in (((-0.2, -0.38, 0.17), (-0.2, 0.38, 0.17)), ((-0.18, 0, 0.17), (0.26, 0.36, 0.17)), ((-0.18, 0, 0.17), (0.28, -0.36, 0.17)), ((-0.38, -0.13, 0.17), (0.1, -0.13, 0.17))):
        f.append((tubo(a, b, 0.075), '!d8ffe6'))
    for a in range(0, 360, 45):
        f.append((bola((0.74 * math.cos(math.radians(a)), 0.74 * math.sin(math.radians(a)), 0.1), 0.05), '!3cff8a'))
    return dict(formas=f, yaw=-28, pitch=16, zoom=1.02)


def fideos():
    f = [(menos(corte(bola((0, 0.1, 0), 0.8), lambda p: p[..., 1] - 0.1), bola((0, 0.16, 0), 0.72)), '#181c2a'), (aro((0, 0.1, 0), 0.77, 0.045), '!ff3cbe'), (aro((0, -0.28, 0), 0.7, 0.03), '!38e8ff'), (cilindro((0, -0.66, 0), 0.3, 0.07), '#10131e'), (cilindro((0, 0.02, 0), 0.7, 0.04), '#c87a28')]
    r = random.Random(4)
    for _ in range(12):
        a, q = r.uniform(0, 6.3), r.uniform(0.05, 0.36); f.append((aro((q * math.cos(a), 0.1 + r.uniform(0, 0.1), q * math.sin(a)), r.uniform(0.16, 0.28), 0.045), '#ffe08a'))
    f += [(huevo((0.32, 0.22, 0.3), (0.2, 0.08, 0.16)), '#fffaf0'), (bola((0.32, 0.27, 0.32), 0.09), '#ff9a20'), (tubo((-0.12, 0.14, 0.1), (0.5, 0.94, -0.1), 0.04, 0.055), '!ff3cbe'), (tubo((0.06, 0.14, 0.1), (0.72, 0.84, -0.1), 0.04, 0.055), '!38e8ff')]
    return dict(formas=f, yaw=8, pitch=28, zoom=1.02)


def refresco():
    f = [(cilindro((0, 0, 0), 0.46, 0.76, 1, 0.08), '#e0142e'), (cilindro((0, 0.79, 0), 0.38, 0.05), 'cromo'), (cilindro((0, -0.79, 0), 0.38, 0.05), 'cromo'), (menos(cilindro((0, 0, 0), 0.475, 0.26, 1, 0.01), cilindro((0, 0, 0), 0.45, 0.5)), '#ffffff'), (tubo((0.08, 0.86, 0), (0.08, 0.86, 0.2), 0.05), 'cromo')]
    for a, b in (((0.14, 0.2, 0.46), (-0.12, 0.0, 0.49)), ((-0.12, 0.0, 0.49), (0.12, 0.0, 0.49)), ((0.12, 0.0, 0.49), (-0.14, -0.2, 0.46))):
        f.append((tubo(a, b, 0.055), '!ffb020'))
    return dict(formas=[(girada(g, 2, -16), m) for g, m in f], yaw=0, pitch=18, zoom=1.02)


def paquete():
    """Un maletín sellado: con candado de luz y la pegatina de «no preguntes»."""
    f = [(caja((0, -0.08, 0), (0.74, 0.5, 0.34), 0.08), '#b8763a'), (caja((0, -0.08, 0), (0.12, 0.52, 0.36), 0.03), '#e8d8b0'), (caja((0, -0.08, 0), (0.76, 0.07, 0.36), 0.02), '#e8d8b0'), (caja((0.42, -0.34, 0.33), (0.2, 0.12, 0.03), 0.01), '#f4f4f0'), (caja((0.42, -0.31, 0.36), (0.14, 0.02, 0.02), 0.005), '#20242c'), (caja((0.38, -0.38, 0.36), (0.1, 0.02, 0.02), 0.005), '#20242c')]
    f += [(caja((0, -0.08, 0.36), (0.15, 0.17, 0.06), 0.03), 'oscuro'), (bola((0, -0.08, 0.43), 0.07), '!ff3040'), (curva([(-0.2, 0.42, 0), (-0.18, 0.62, 0), (0.18, 0.62, 0), (0.2, 0.42, 0)], 0.055), 'cromo')]
    return dict(formas=f, yaw=-32, pitch=24, zoom=0.98)


def chip_datos():
    f = [(caja((0, 0, 0), (0.56, 0.72, 0.07), 0.05), '#101828'), (caja((0, 0.28, 0.06), (0.4, 0.28, 0.05), 0.03), '!38e8ff'), (caja((0, 0.28, 0.1), (0.3, 0.18, 0.03), 0.02), '#0a1a26'), (tubo((-0.18, 0.28, 0.15), (-0.06, 0.28, 0.15), 0.03), '!3cff8a'), (tubo((-0.06, 0.28, 0.15), (0.0, 0.38, 0.15), 0.03), '!3cff8a'), (tubo((0.0, 0.38, 0.15), (0.07, 0.18, 0.15), 0.03), '!3cff8a'), (tubo((0.07, 0.18, 0.15), (0.2, 0.28, 0.15), 0.03), '!3cff8a')]
    for i in range(5):
        f.append((caja((-0.4 + i * 0.2, -0.52, 0.06), (0.06, 0.17, 0.04), 0.02), 'oro'))
    f += [(caja((-0.3, -0.12, 0.08), (0.12, 0.07, 0.03), 0.01), '!ff3cbe'), (caja((0.24, -0.12, 0.08), (0.2, 0.07, 0.03), 0.01), 'cromo')]
    return dict(formas=[(girada(g, 2, 16), m) for g, m in f], yaw=26, pitch=16, zoom=0.98)


PIEZAS = {'telefono': telefono, 'credito': credito, 'fideos_neon': fideos, 'refresco': refresco, 'paquete': paquete, 'chip_datos': chip_datos}


def paraguas():
    """De plástico transparente, con el mango de luz: el de las películas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            t.a[y, x] = (*((214, 246, 255) if d in (2, 3) else (110, 190, 226)), 150 if d in (2, 3) else 92)
    for k in range(16):
        t.a[k, 0] = t.a[k, 15] = t.a[0, k] = t.a[15, k] = (190, 226, 240, 220)
    save(t, 'block/paraguas_tela')
    T = {'tela': 'paraguas_tela', 'luz': 'neon_cian', 'rosa': 'neon_rosa', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'goma': 'goma', 'particle': 'cromado'}
    b = dict(brillo='todo')
    e = [pieza((7.4, -6, 7.4), (8.6, 1, 8.6), '#goma'), pieza((7.2, -7, 7.2), (8.8, -6, 8.8), '#cromo'), pieza((7.6, 1, 7.6), (8.4, 24, 8.4), '#luz', **b), pieza((7.3, 1, 7.3), (8.7, 1.8, 8.7), '#cromo'), pieza((7.3, 17, 7.3), (8.7, 18, 8.7), '#cromo'), pieza((7.5, 26, 7.5), (8.5, 28, 8.5), '#cromo_v')]
    # la tela, en tres escalones, y el borde encendido
    for r, y in ((5, 25), (9, 23.6), (13, 21.8)):
        sin = () if r == 5 else ('down',)
        e.append(pieza((8 - r, y, 8 - r), (8 + r, y + 1, 8 + r), '#tela', sin=sin))
    for r, y in ((13, 21.4),):
        for a, c in (((8 - r, y, 8 - r), (8 + r, y + 0.5, 8 - r + 0.5)), ((8 - r, y, 8 + r - 0.5), (8 + r, y + 0.5, 8 + r)), ((8 - r, y, 8 - r), (8 - r + 0.5, y + 0.5, 8 + r)), ((8 + r - 0.5, y, 8 - r), (8 + r, y + 0.5, 8 + r))):
            e.append(pieza(a, c, '#rosa', **b))
    for i in range(4):      # las varillas
        a = (8.1, 22.6, 7.8) if i % 2 == 0 else (7.8, 22.6, 8.1)
        e.append(pieza((8 - 12.6, 22.9, 7.85), (8 + 12.6, 23.2, 8.15), '#cromo') if i == 0 else pieza((7.85, 22.9, 8 - 12.6), (8.15, 23.2, 8 + 12.6), '#cromo')) if i < 2 else None
    d = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 7, 1], 'scale': [0.9, 0.9, 0.9]}, 'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, 7, 1], 'scale': [0.9, 0.9, 0.9]},
         'firstperson_righthand': {'rotation': [0, 0, 6], 'translation': [0, 5, 0], 'scale': [0.8, 0.8, 0.8]}, 'firstperson_lefthand': {'rotation': [0, 0, -6], 'translation': [0, 5, 0], 'scale': [0.8, 0.8, 0.8]},
         'gui': {'rotation': [24, 30, -28], 'translation': [-0.6, -2, 0], 'scale': [0.42, 0.42, 0.42]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.35, 0.35, 0.35]}, 'fixed': {'rotation': [0, 0, -30], 'translation': [-1, -2, 0], 'scale': [0.45, 0.45, 0.45]}}
    json.dump(block_model({k: ac.B(v) for k, v in T.items()}, e, parent='minecraft:block/block', render_type='minecraft:translucent', display=d), open(f'{px.OUT}/models/item/paraguas_neon.json', 'w'))


def build():
    r = {n: ci.guardar(n, f()) for n, f in PIEZAS.items()}
    paraguas()
    return r


if __name__ == '__main__':
    r = build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        import render
        w = Image.new('RGB', (7 * 210 + 420, 210), (139, 139, 139))
        for i, (n, im) in enumerate(r.items()):
            q = im[0].resize((192, 192), 0); w.paste(q, (i * 210 + 5, 5), q)
        for i, m in enumerate(('voltaje_cromo:item/paraguas_neon', 'voltaje_cromo:block/coche_deportivo_item')):
            q = render.render([(m, 0, 0)], size=300, yaw=30, pitch=24, scale=7, centro=(8, 10, 8)); w.paste(Image.fromarray(np.asarray(q)[..., :3].astype(np.uint8)).resize((210, 210)), (6 * 210 + i * 210, 0))
        w.save(sys.argv[2])
    print('hecho')

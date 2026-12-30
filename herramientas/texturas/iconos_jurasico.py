"""Los iconos de Voltaje: Jurásico, con el mismo pintor que los de Cromo (figuras en 3D vistas desde una esquina).
    python3 iconos_jurasico.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import cromo_iconos as ci
from cromo_iconos import aro, bola, caja, cilindro, corte, curva, fundir, girada, huevo, menos, pintar, tubo, union

OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'jurasico', 'src', 'main', 'resources', 'assets', 'voltaje_jurasico'))
HUESO, HUESO2, ROCA, ROCA2 = '#efe4c4', '#cdbd94', '#7d7a70', '#5f5c55'
Q = 'calidad'


def losa(seed=3):
    """Un trozo de roca plano y mal cortado."""
    b = caja((0, 0, -0.12), (0.92, 0.84, 0.2), 0.16)
    for i, (x, y, g) in enumerate(((0.9, 0.75, 40), (-0.95, 0.7, -35), (-0.85, -0.85, 30), (0.95, -0.7, -50))):
        b = menos(b, girada(caja((x * 1.02, y * 1.02, 0), (0.3, 0.17 + 0.05 * i, 1), 0.02), 2, g, (x, y, 0)))
    return b


def fosil():
    # la cabeza de un carnívoro, de lado, asomando de la roca
    craneo = fundir(0.12, huevo((-0.3, 0.22, 0.12), (0.4, 0.33, 0.16)), caja((0.22, 0.12, 0.12), (0.44, 0.19, 0.12), 0.1), huevo((0.55, 0.12, 0.12), (0.22, 0.2, 0.13)))
    for c, r in (((-0.28, 0.27, 0.3), 0.13), ((0.08, 0.2, 0.3), 0.1), ((0.5, 0.22, 0.3), 0.055)):
        craneo = menos(craneo, bola(c, r + 0.03))
    mand = fundir(0.06, tubo((-0.45, -0.1, 0.1), (-0.3, -0.36, 0.1), 0.1), tubo((-0.3, -0.36, 0.1), (0.62, -0.3, 0.1), 0.1, 0.07))
    f = [(losa(), ROCA), (craneo, HUESO), (mand, HUESO)]
    for i in range(6):
        x = -0.05 + i * 0.13
        f += [(tubo((x, -0.04, 0.17), (x + 0.02, -0.16, 0.2), 0.045, 0.01), '#fffbe8'), (tubo((x + 0.05, -0.24, 0.16), (x + 0.06, -0.14, 0.18), 0.035, 0.01), '#fffbe8')]
    return dict(formas=f, yaw=-14, pitch=12, zoom=1.0)


def fosil_marino():
    p = []
    for i in range(44):
        a = i * 0.36; r = 0.09 + 0.0128 * i
        p.append((r * math.cos(a), r * math.sin(a), 0.1 + 0.05 * math.sin(i / 44 * math.pi)))
    f = [(losa(), '#6f7f86'), (curva(p, 0.03, 0.17), HUESO)]
    for i in range(10, 44, 2):
        x, y, z = p[i]; k = 1 + 0.16 / math.hypot(x, y); g = 0.03 + 0.14 * i / 44
        f.append((tubo((x * (2 - k), y * (2 - k), z + g * 0.7), (x * k, y * k, z + g * 0.7), 0.022), HUESO2))
    return dict(formas=f, yaw=-14, pitch=12, zoom=1.0)


def ambar():
    c = fundir(0.2, huevo((0, -0.1, 0), (0.72, 0.62, 0.42)), huevo((0.1, 0.42, 0), (0.42, 0.46, 0.34)))
    bicho = [(huevo((-0.02, -0.02, 0.48), (0.1, 0.2, 0.06)), '#2a1405'), (bola((-0.02, 0.24, 0.45), 0.085), '#2a1405'), (tubo((-0.02, 0.28, 0.45), (0.06, 0.46, 0.4), 0.022), '#2a1405')]
    for s in (-1, 1):
        bicho += [(girada(huevo((s * 0.2 - 0.02, 0.06, 0.46), (0.17, 0.06, 0.03)), 2, s * 28, (-0.02, 0.06, 0.46)), '#c98a3a'), (curva([(-0.02, -0.02, 0.48), (s * 0.24, -0.1, 0.44), (s * 0.3, -0.34, 0.36)], 0.018), '#2a1405'),
                  (curva([(-0.02, 0.06, 0.48), (s * 0.24, 0.2, 0.42), (s * 0.34, 0.1, 0.36)], 0.018), '#2a1405')]
    return dict(formas=[(c, '!f59a1c'), (huevo((-0.3, 0.42, 0.2), (0.14, 0.2, 0.1)), '!ffe9a8'), (huevo((0.3, -0.5, 0.2), (0.24, 0.1, 0.1)), '!c4620c')] + bicho, yaw=0, pitch=6, zoom=1.02)


def adn():
    f = [(cilindro((0.3, -0.1, 0.02), 0.05, 0.7), '#e6f2ee'), (cilindro((0, 0.72, 0), 0.4, 0.14), '#cd3325'), (cilindro((0, 0.9, 0), 0.26, 0.06), 'oscuro'), (cilindro((0, -0.86, 0), 0.42, 0.09), 'oscuro'),
         (cilindro((0, -0.12, 0), 0.32, 0.7), '#16382e')]
    for s in (0, math.pi):
        f.append((curva([(0.17 * math.cos(s + i * 0.62), -0.66 + i * 0.085, 0.24 + 0.08 * math.sin(s + i * 0.62)) for i in range(15)], 0.062), Q if s == 0 else '!ffd48a'))
    for i in range(1, 14, 3):
        a = i * 0.62; f.append((tubo((0.17 * math.cos(a), -0.66 + i * 0.085, 0.24), (-0.17 * math.cos(a), -0.66 + i * 0.085, 0.24), 0.03), Q))
    return dict(formas=[(girada(a, 2, -24), m) for a, m in f], yaw=0, pitch=8, zoom=0.98)


def silla():
    """De lado: la manta, el asiento con su cuerno delante y el respaldo detrás, el faldón y el estribo."""
    cu, cl = '#8a4a22', '#6a3516'
    manta = menos(cilindro((0, -0.62, 0), 0.74, 0.78, 0), cilindro((0, -0.66, 0), 0.62, 1.2, 0)); manta = corte(manta, caja((0, 0, 0), (0.8, 0.6, 1)))
    asiento = fundir(0.12, tubo((-0.42, 0.22, 0), (0.36, 0.2, 0), 0.2), huevo((-0.56, 0.4, 0), (0.14, 0.32, 0.32)), huevo((0.5, 0.36, 0), (0.12, 0.26, 0.2)))
    f = [(manta, '#3f7a35'), (menos(cilindro((0, -0.62, 0), 0.76, 0.8, 0), union(cilindro((0, -0.66, 0), 0.6, 1.2, 0), cilindro((0, -0.62, 0), 1, 0.7, 0), caja((0, -1.6, 0), (1, 1, 1)))), '#e8c258'), (asiento, cu),
         (fundir(0.08, huevo((-0.02, -0.16, 0.62), (0.34, 0.4, 0.1)), huevo((0.02, 0.1, 0.42), (0.44, 0.2, 0.2))), cl), (tubo((0.02, -0.4, 0.72), (0.02, -0.7, 0.76), 0.05), '#3a1c0c'), (aro((0.02, -0.84, 0.78), 0.15, 0.045, 2), 'oro'),
         (tubo((0.52, 0.56, 0), (0.58, 0.74, 0), 0.07), 'oro'), (huevo((0.6, 0.8, 0), (0.15, 0.08, 0.15)), 'oro'), (tubo((-0.62, 0.68, -0.2), (-0.62, 0.68, 0.2), 0.045), 'oro')]
    return dict(formas=f, yaw=24, pitch=20, zoom=1.0, centro=(0, -0.08, 0))


def dardo():
    f = [(cilindro((0, -0.02, 0), 0.15, 0.34), '!6cf08a'), (cilindro((0, -0.36, 0), 0.18, 0.06), 'cromo'), (cilindro((0, 0.32, 0), 0.18, 0.06), 'cromo'), (tubo((0, -0.4, 0), (0, -0.98, 0), 0.05, 0.012), 'cromo'), (cilindro((0, 0.44, 0), 0.08, 0.1), 'oscuro')]
    for g in (0, 90):
        f.append((girada(union(huevo((0.16, 0.76, 0), (0.16, 0.28, 0.035)), huevo((-0.16, 0.76, 0), (0.16, 0.28, 0.035))), 1, g), '#e2432f'))
    for y in (-0.16, 0, 0.16):
        f.append((aro((0, y, 0), 0.15, 0.016), '#dfe8e6'))
    return dict(formas=[(girada(a, 2, -45), m) for a, m in f], yaw=20, pitch=12, zoom=0.96)


def veneno():
    f = [(fundir(0.1, bola((0, -0.24, 0), 0.6), cilindro((0, 0.4, 0), 0.22, 0.34)), '!7ad43a'), (cilindro((0, 0.74, 0), 0.27, 0.08), '#dfe8e6'), (cilindro((0, 0.88, 0), 0.19, 0.12), '#8a5a30'), (aro((0, 0.3, 0), 0.24, 0.05), '#dfe8e6'), (huevo((-0.26, 0.02, 0.44), (0.1, 0.17, 0.08)), '!f0ffd0'),
         (bola((0.2, -0.36, 0.52), 0.09), '!c8ff7a'), (bola((0.02, -0.1, 0.56), 0.06), '!c8ff7a'), (bola((-0.14, -0.5, 0.5), 0.06), '!3c8a1c')]
    return dict(formas=f, yaw=0, pitch=10, zoom=1.0)


def carne(asada=False):
    c, g, b = ('#8a4a22', '#b87436', '#e9d9b0') if asada else ('#b8322c', '#f0d2c4', HUESO)
    m = fundir(0.16, huevo((0.1, 0.12, 0), (0.62, 0.48, 0.4)), huevo((-0.24, -0.1, 0), (0.42, 0.36, 0.32)))
    f = [(m, c), (curva([(-0.35, -0.3, 0), (-0.72, -0.62, 0)], 0.11), b), (bola((-0.72, -0.76, 0.04), 0.15), b), (bola((-0.86, -0.6, 0.04), 0.15), b), (corte(m, caja((0.14, 0.14, 0.36), (0.5, 0.36, 0.1), 0.1)), c)]
    if asada:
        for k in (-0.24, 0.04, 0.32):
            f.append((tubo((k - 0.05, 0.36, 0.31), (k + 0.16, -0.12, 0.36), 0.045), '#4a220c'))
        f.append((huevo((0.36, 0.42, 0.2), (0.2, 0.08, 0.1)), g))
    else:
        f += [(huevo((0.24, 0.16, 0.3), (0.3, 0.22, 0.13)), '#d9564c'), (huevo((0.3, 0.18, 0.4), (0.12, 0.09, 0.05)), HUESO), (curva([(-0.2, 0.4, 0.16), (0.1, 0.56, 0.12), (0.45, 0.5, 0.1), (0.68, 0.2, 0.06)], 0.06), g)]
    return dict(formas=f, yaw=-8, pitch=14, zoom=1.0, centro=(-0.06, -0.12, 0))


PIEZAS = dict(fosil=fosil, fosil_marino=fosil_marino, ambar=ambar, adn_dino=adn, silla_dino=silla, dardo=dardo, veneno_dilo=veneno, carne_dino=carne, carne_dino_asada=lambda: carne(True))


def build():
    r = {}
    os.makedirs(f'{OUT}/textures/item', exist_ok=True); os.makedirs(f'{OUT}/models/item', exist_ok=True)
    for n, f in PIEZAS.items():
        d = f(); im = pintar(**d); im[0].save(f'{OUT}/textures/item/{n}.png'); tex = {'layer0': f'voltaje_jurasico:item/{n}'}
        if any(m == Q for _, m in d['formas']):
            im[1].save(f'{OUT}/textures/item/{n}_color.png'); tex['layer1'] = f'voltaje_jurasico:item/{n}_color'
        json.dump({'parent': 'minecraft:item/generated', 'textures': tex}, open(f'{OUT}/models/item/{n}.json', 'w'), indent=2); r[n] = im
    for e in ('trex', 'raptor', 'dilofosaurio', 'triceratops', 'estegosaurio', 'anquilosaurio', 'braquiosaurio', 'pteranodon', 'mosasaurio'):
        json.dump({'parent': 'minecraft:item/template_spawn_egg'}, open(f'{OUT}/models/item/{e}_spawn_egg.json', 'w'), indent=2)
    return r


if __name__ == '__main__':
    r = build()
    if len(sys.argv) > 2:
        hoja = Image.new('RGB', (5 * 170, 2 * 170), (139, 139, 139))
        for i, (n, im) in enumerate(r.items()):
            w = im[0].copy()
            k = np.array(im[1]).astype(float); k[..., :3] *= np.array((214, 160, 90)) / 255; w.alpha_composite(Image.fromarray(k.astype(np.uint8), 'RGBA'))
            w = w.resize((160, 160), 0); hoja.paste(w, (i % 5 * 170 + 5, i // 5 * 170 + 5), w)
        hoja.save(sys.argv[2])
    print('hecho')

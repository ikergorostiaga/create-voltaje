"""Los iconos de Voltaje: Cromo: cada pieza es una figura en 3D con formas redondas (distancias con signo) y un material, vista desde una esquina.
El cromo refleja un cielo claro, un horizonte oscuro y neón rosa y cian a los lados. Lo que brilla con el color de la calidad va en otra capa (la tiñe el juego).
    python3 cromo_iconos.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cromo', 'src', 'main', 'resources', 'assets', 'voltaje_cromo'))
V = lambda *a: np.array(a, float)


# ====================================================================== las formas (todas en un cubo de -1 a 1; y hacia arriba)
def largo(p):
    return np.sqrt((p * p).sum(-1))


def bola(c, r):
    return lambda p: largo(p - V(*c)) - r


def huevo(c, r):
    c, r = V(*c), V(*r)

    def f(p):
        q = p - c
        k0, k1 = largo(q / r), largo(q / (r * r))
        return k0 * (k0 - 1) / np.maximum(k1, 1e-6)
    return f


def tubo(a, b, r, r2=None):
    a, b = V(*a), V(*b)
    r2 = r if r2 is None else r2

    def f(p):
        ba = b - a
        h = np.clip(((p - a) @ ba) / (ba @ ba), 0, 1)
        return largo(p - a - h[..., None] * ba) - (r + (r2 - r) * h)
    return f


def curva(pts, r, r2=None):
    fs = []
    n = len(pts) - 1
    r2 = r if r2 is None else r2
    for i in range(n):
        fs.append(tubo(pts[i], pts[i + 1], r + (r2 - r) * i / n, r + (r2 - r) * (i + 1) / n))
    return lambda p: np.min([f(p) for f in fs], axis=0)


def caja(c, m, r=0.04):
    c, m = V(*c), V(*m) - r

    def f(p):
        q = np.abs(p - c) - m
        return largo(np.maximum(q, 0)) + np.minimum(q.max(-1), 0) - r
    return f


def cilindro(c, r, h, eje=1, b=0.02):
    c = V(*c)

    def f(p):
        q = p - c
        o = [i for i in range(3) if i != eje]
        d = np.stack([np.hypot(q[..., o[0]], q[..., o[1]]) - r + b, np.abs(q[..., eje]) - h + b], -1)
        return largo(np.maximum(d, 0)) + np.minimum(d.max(-1), 0) - b
    return f


def aro(c, r, g, eje=1):
    c = V(*c)

    def f(p):
        q = p - c
        o = [i for i in range(3) if i != eje]
        return np.hypot(np.hypot(q[..., o[0]], q[..., o[1]]) - r, q[..., eje]) - g
    return f


def girada(f, eje, grados, c=(0, 0, 0)):
    a = math.radians(grados)
    s, k = math.sin(a), math.cos(a)
    m = {0: [[1, 0, 0], [0, k, -s], [0, s, k]], 1: [[k, 0, s], [0, 1, 0], [-s, 0, k]], 2: [[k, -s, 0], [s, k, 0], [0, 0, 1]]}[eje]
    m, c = np.array(m), V(*c)
    return lambda p: f((p - c) @ m + c)


def union(*fs):
    return lambda p: np.min([f(p) for f in fs], axis=0)


def menos(a, b):
    return lambda p: np.maximum(a(p), -b(p))


def corte(a, b):
    return lambda p: np.maximum(a(p), b(p))


def fundir(k, *fs):
    def g(p):
        d = fs[0](p)
        for f in fs[1:]:
            e = f(p)
            h = np.clip(0.5 + 0.5 * (e - d) / k, 0, 1)
            d = e * (1 - h) + d * h - k * h * (1 - h)
        return d
    return g


def resorte(x, z, y0, y1, r, g, vueltas):
    n = int(vueltas * 14)
    return curva([(x + r * math.cos(2 * math.pi * vueltas * i / n), y0 + (y1 - y0) * i / n, z + r * math.sin(2 * math.pi * vueltas * i / n)) for i in range(n + 1)], g)


# ====================================================================== los materiales
def color(mat, n, vista, p):
    """El color (0 a 255) según el material, la cara y desde dónde se mira."""
    h = n * 1.0
    r = vista - 2 * (h @ vista)[..., None] * h
    y, x = r[..., 1] + 0.16 * np.sin(p[..., 0] * 3.1 + p[..., 1] * 2 - p[..., 2] * 2.6), r[..., 0]
    luz = np.clip(n @ (V(-0.5, 0.75, 0.45) / 1.03), 0, 1)
    brillo = np.clip(r @ (V(-0.45, 0.8, 0.4) / 1.0), 0, 1)
    if mat in ('cromo', 'oro', 'oscuro'):
        k = np.where(y > 0.12, 0.62 + 0.38 * np.clip(y, 0, 1), np.where(y > -0.18, 0.14 + (y + 0.18) * 0.3, 0.3 + 0.35 * np.clip(-y - 0.18, 0, 1)))
        base = {'cromo': V(226, 234, 242), 'oro': V(255, 206, 104), 'oscuro': V(74, 84, 104)}[mat]
        c = base * k[..., None]
        neon = 0.34 if mat != 'oscuro' else 0.6
        c = c + V(255, 40, 170) * (np.clip(x - 0.35, 0, 1) * neon)[..., None] + V(20, 200, 255) * (np.clip(-x - 0.35, 0, 1) * neon)[..., None]
        return c + 255 * (brillo ** 22)[..., None]
    if mat[0] == '!':       # lo que brilla solo: '!rrggbb'
        b = V(*[int(mat[1 + 2 * i:3 + 2 * i], 16) for i in range(3)])
        k = np.clip(-(n @ vista), 0, 1)[..., None]
        return b * (0.72 + 0.28 * k) + (255 - b) * k ** 3 * 0.55
    b = V(*[int(mat[1 + 2 * i:3 + 2 * i], 16) for i in range(3)])      # mate: '#rrggbb'
    return b * (0.42 + 0.72 * luz)[..., None] + 90 * (brillo ** 14)[..., None]


def pintar(formas, yaw=30, pitch=20, zoom=1.0, centro=(0, 0, 0), lado=32, ss=5):
    """formas: [(función, material)]. El material 'calidad' va a la segunda capa. Devuelve las dos imágenes."""
    n = lado * ss
    a, b = math.radians(yaw), math.radians(pitch)
    cam = V(math.cos(b) * math.sin(a), math.sin(b), math.cos(b) * math.cos(a))
    vista = -cam
    der = np.cross(vista, V(0, 1, 0)); der /= np.linalg.norm(der)
    arr = np.cross(der, vista)
    yy, xx = np.mgrid[0:n, 0:n]
    u, v = ((xx + 0.5) / n * 2 - 1) / zoom, (1 - (yy + 0.5) / n * 2) / zoom
    p = V(*centro) + u[..., None] * der + v[..., None] * arr + cam * 3
    p = p.reshape(-1, 3)
    t = np.zeros(len(p)); viva = np.ones(len(p), bool); dio = np.zeros(len(p), bool)
    escena = lambda q: np.stack([f(q) for f, _ in formas])
    for _ in range(90):
        i = np.nonzero(viva)[0]
        if not len(i):
            break
        d = escena(p[i] + vista * t[i, None]).min(0)
        dio[i[d < 0.003]] = True
        t[i] += np.maximum(d * 0.9, 0.0015)
        viva[i] = (d >= 0.003) & (t[i] < 6)
    i = np.nonzero(dio)[0]
    q = p[i] + vista * t[i, None]
    ds = escena(q); cual = ds.argmin(0)
    e = 0.004
    nor = np.stack([escena(q + e * V(*k)).min(0) - escena(q - e * V(*k)).min(0) for k in ((1, 0, 0), (0, 1, 0), (0, 0, 1))], -1)
    nor /= np.maximum(largo(nor), 1e-6)[..., None]
    # la sombra de los rincones
    oc = np.clip(escena(q + nor * 0.12).min(0) / 0.12, 0, 1) * 0.5 + 0.5
    capa = [np.zeros((n * n, 4)), np.zeros((n * n, 4))]
    for k, (_, mat) in enumerate(formas):
        s = cual == k
        if not s.any():
            continue
        c = color('!ffffff' if mat == 'calidad' else mat, nor[s], vista, q[s])
        if mat[0] not in '!c' or mat == 'cromo':
            c = c * oc[s][..., None]
        j = i[s]
        capa[1 if mat == 'calidad' else 0][j, :3] = np.clip(c, 0, 255); capa[1 if mat == 'calidad' else 0][j, 3] = 255
    r = [c.reshape(lado, ss, lado, ss, 4) for c in capa]
    alfas = [c[..., 3].mean((1, 3)) / 255 for c in r]
    lleno = alfas[0] + alfas[1] > 0.45
    img = []
    for m, c in enumerate(r):
        pes = c[..., 3:4] / 255
        rgb = (c[..., :3] * pes).sum((1, 3)) / np.maximum(pes.sum((1, 3)), 1e-6)
        suyo = lleno & ((alfas[1] > alfas[0]) if m else (alfas[1] <= alfas[0]))
        img.append(np.dstack([rgb, np.where(suyo, 255, 0)]))
    # el contorno oscuro
    f = np.pad(lleno, 1)
    borde = (f[:-2, 1:-1] | f[2:, 1:-1] | f[1:-1, :-2] | f[1:-1, 2:]) & ~lleno
    img[0][borde] = (9, 11, 17, 255)
    # debajo de lo que brilla, su sombra oscura (por si no se tiñe)
    s = img[1][..., 3] > 0
    img[0][s] = (24, 30, 40, 255)
    return [Image.fromarray(np.clip(k, 0, 255).astype(np.uint8), 'RGBA') for k in img]


# ====================================================================== las piezas
C, O, D, Q = 'cromo', 'oro', 'oscuro', 'calidad'
VERDE, ROJO, CIAN, ROSA, AMBAR = '!3cff8a', '!ff3040', '!38e8ff', '!ff3cbe', '!ffb020'


def ojo(iris, extra):
    b = bola((0, 0, 0.1), 0.72)
    f = [(menos(b, cilindro((0, 0, 0.9), 0.46, 0.35, 2)), C), (cilindro((0, 0, 0.52), 0.45, 0.04, 2), '#10141c'), (aro((0, 0, 0.58), 0.3, 0.075, 2), iris), (bola((0, 0, 0.5), 0.17), '#05070b'),
         (aro((0, 0, 0.62), 0.5, 0.055, 2), Q), (curva([(0, 0, -0.55), (0.1, -0.05, -0.85), (0.32, -0.2, -1.05), (0.35, -0.5, -1.2)], 0.11, 0.07), D), (aro((0, 0, -0.5), 0.3, 0.07, 2), D)]
    return f + extra


def nocturno():
    return dict(formas=ojo(VERDE, [(caja((0, 0.71, 0.05), (0.09, 0.06, 0.4)), D), (bola((-0.08, 0.1, 0.62), 0.05), '!e8fff0')]), yaw=-32, pitch=16, zoom=0.98, centro=(0, 0, -0.12))


def tactico():
    e = [(tubo((0.5, 0.5, 0.2), (0.5, 0.5, 0.85), 0.17), D), (cilindro((0.5, 0.5, 1.0), 0.13, 0.04, 2), ROJO), (tubo((0.62, 0.02, 0.2), (0.62, 0.02, 0.75), 0.11), D), (cilindro((0.62, 0.02, 0.85), 0.08, 0.03, 2), ROJO)]
    for x, y, w, h in ((0.36, 0, 0.1, 0.025), (-0.36, 0, 0.1, 0.025), (0, 0.36, 0.025, 0.1), (0, -0.36, 0.025, 0.1)):
        e.append((caja((x, y, 0.6), (w, h, 0.02), 0.01), '!ffd0d0'))
    return dict(formas=ojo(ROJO, e), yaw=-32, pitch=16, zoom=0.94, centro=(0.06, 0.03, -0.05))


def branquias():
    f = [(tubo((0, 1.0, 0), (0, 0.35, 0), 0.12), D)] + [(aro((0, y, 0), 0.12, 0.045), C) for y in (0.9, 0.7, 0.5)]
    for s in (-1, 1):
        lobulo = fundir(0.2, huevo((s * 0.46, -0.05, 0), (0.33, 0.62, 0.3)), huevo((s * 0.52, -0.5, 0), (0.36, 0.42, 0.32)))
        f += [(lobulo, C), (curva([(0, 0.4, 0), (s * 0.18, 0.28, 0.02), (s * 0.3, 0.2, 0.1)], 0.09), D)]
        for i, y in enumerate((0.18, -0.08, -0.34, -0.6)):
            f.append((curva([(s * 0.24, y + 0.05, 0.3 if i < 2 else 0.29), (s * 0.48, y, 0.36), (s * 0.7, y - 0.08, 0.27)], 0.045), Q if i % 2 == 0 else CIAN))
    return dict(formas=f, yaw=18, pitch=12, zoom=0.98)


def corazon():
    c = fundir(0.16, bola((-0.24, 0.16, 0), 0.4), bola((0.26, 0.12, 0), 0.42), tubo((0, -0.05, 0.02), (0.06, -0.72, 0), 0.42, 0.1))
    f = [(c, C), (cilindro((0.02, -0.02, 0.42), 0.22, 0.06, 2), '#10141c'), (bola((0.02, -0.02, 0.44), 0.15), ROJO), (aro((0.02, -0.02, 0.47), 0.24, 0.05, 2), Q),
         (curva([(-0.1, 0.4, 0), (-0.12, 0.75, 0), (0.1, 0.92, 0), (0.38, 0.86, 0), (0.45, 0.7, 0)], 0.12), D), (curva([(0.3, 0.45, -0.1), (0.42, 0.62, -0.15), (0.72, 0.66, -0.15)], 0.1), '#b8203a'),
         (curva([(-0.4, 0.42, 0), (-0.52, 0.7, 0), (-0.74, 0.78, 0)], 0.1), '#b8203a')]
    for k in ((-0.42, -0.3, 0.2), (0.4, -0.32, 0.2)):
        f.append((bola(k, 0.06), D))
    return dict(formas=f, yaw=14, pitch=14, zoom=1.0, centro=(0, 0.08, 0))


def digestor():
    pts = [(0.35, 0.95, 0), (0.33, 0.6, 0), (0.12, 0.4, 0)]
    saco = fundir(0.22, huevo((0.02, 0.12, 0), (0.55, 0.42, 0.42)), huevo((-0.2, -0.3, 0), (0.46, 0.42, 0.4)), tubo((-0.1, -0.5, 0), (0.45, -0.55, 0), 0.24, 0.16))
    return dict(formas=[(curva(pts, 0.13), D), (aro((0.34, 0.86, 0), 0.13, 0.05), C), (aro((0.33, 0.66, 0), 0.13, 0.05), C), (menos(saco, caja((-0.05, -0.08, 0.6), (0.34, 0.27, 0.34), 0.1)), C),
                        (corte(saco, caja((-0.05, -0.08, 0.2), (0.33, 0.26, 0.24), 0.1)), VERDE), (curva([(0.45, -0.55, 0), (0.7, -0.5, 0), (0.75, -0.8, 0)], 0.12), D),
                        (menos(caja((-0.05, -0.08, 0.36), (0.42, 0.35, 0.07), 0.12), caja((-0.05, -0.08, 0.4), (0.31, 0.24, 0.2), 0.08)), Q)], yaw=12, pitch=12, zoom=1.0)


def nanobots():
    f = [(cilindro((0, 0.78, 0), 0.4, 0.14), D), (cilindro((0, -0.8, 0), 0.4, 0.14), D), (aro((0, 0.6, 0), 0.38, 0.05), C), (aro((0, -0.62, 0), 0.38, 0.05), C), (cilindro((0, 0, 0), 0.3, 0.62), '#5a1024'), (cilindro((0, 0.96, 0), 0.16, 0.06), Q),
         (cilindro((0, -0.8, 0), 0.42, 0.03), Q)]
    for i in range(9):
        a, y = i * 2.4, -0.45 + i * 0.115
        f.append((bola((0.3 * math.cos(a), y, 0.3 * math.sin(a)), 0.085), C if i % 3 else ROJO))
    for a in (45, 135, 225, 315):
        x, z = 0.42 * math.cos(math.radians(a)), 0.42 * math.sin(math.radians(a))
        f.append((tubo((x, -0.7, z), (x, 0.7, z), 0.045), C))
    return dict(formas=[(girada(g, 2, -24), m) for g, m in f], yaw=20, pitch=16, zoom=0.98)


def hexa(c, r, h):
    """Una placa hexagonal mirando a +z."""
    c = V(*c)

    def f(p):
        q = p - c
        x, y = np.abs(q[..., 0]), np.abs(q[..., 1])
        d = np.maximum(np.maximum(x, x * 0.5 + y * 0.866) - r, np.abs(q[..., 2]) - h)
        return d
    return f


def piel():
    """Un torso de placas: pectorales, abdominales y costados, con la luz en el centro."""
    f = [(huevo((0, -0.02, -0.12), (0.62, 0.9, 0.3)), '#3a1420')]
    for k in (-1, 1):
        f += [(girada(caja((k * 0.34, 0.42, 0.12), (0.31, 0.27, 0.2), 0.14), 2, k * 8, (k * 0.34, 0.42, 0)), C), (tubo((k * 0.3, 0.86, -0.05), (k * 0.68, 0.7, -0.05), 0.15, 0.17), D)]
        for i, (y, a) in enumerate(((0.0, 0.2), (-0.31, 0.19), (-0.62, 0.17))):
            f.append((caja((k * 0.205, y, 0.16), (a, 0.135, 0.14), 0.09), C))
            f.append((girada(caja((k * (0.55 - i * 0.05), y + 0.06, 0.02), (0.12, 0.13, 0.16), 0.07), 2, k * 18, (k * 0.55, y, 0)), D))
    f += [(hexa((0, 0.4, 0.26), 0.13, 0.12), Q), (caja((0, -0.3, 0.27), (0.03, 0.42, 0.05), 0.02), Q)]
    return dict(formas=f, yaw=-24, pitch=14, zoom=0.98)


def camuflaje():
    f = []
    for i, (x, y) in enumerate(((0, 0), (0.56, 0), (-0.56, 0), (0.28, 0.49), (-0.28, 0.49), (0.28, -0.49), (-0.28, -0.49))):
        se_va = x + y * 0.4 > 0.1
        if se_va:
            f.append((menos(hexa((x, y, 0), 0.26, 0.07), hexa((x, y, 0), 0.19, 0.2)), CIAN))
        else:
            f += [(hexa((x, y, 0), 0.25, 0.09), D), (hexa((x, y, 0.05), 0.12, 0.09), Q)]
    f += [(hexa((0.86, 0.5, 0.1), 0.1, 0.05), CIAN), (hexa((0.86, -0.36, 0.1), 0.07, 0.04), CIAN)]
    return dict(formas=f, yaw=-26, pitch=20, zoom=0.96, centro=(0.08, 0, 0))


def columna():
    f = []
    for i in range(6):
        y = -0.82 + i * 0.33
        x = 0.16 * math.sin(i * 1.0)
        f += [(caja((x, y, 0), (0.27 - i * 0.012, 0.1, 0.2), 0.07), C), (cilindro((x * 0.6 + 0.08 * math.sin(i + 0.5), y + 0.165, 0), 0.17, 0.07), Q if i < 5 else D)]
        for s in (-1, 1):
            f.append((tubo((x + s * 0.2, y, 0), (x + s * 0.56, y - 0.1, -0.04), 0.07, 0.035), D))
        f.append((tubo((x, y, 0.15), (x, y - 0.04, 0.36), 0.06, 0.03), D))
    return dict(formas=f, yaw=28, pitch=14, zoom=0.98)


def resortes():
    f = [(cilindro((0, 0.86, 0), 0.3, 0.1), D), (tubo((0, 0.8, 0), (0, -0.45, 0), 0.1), D), (resorte(0, 0, -0.34, 0.68, 0.25, 0.062, 4), C), (cilindro((0, -0.42, 0), 0.29, 0.07), Q), (cilindro((0, 0.72, 0), 0.29, 0.05), Q),
         (fundir(0.1, tubo((0, -0.62, -0.1), (0, -0.7, 0.45), 0.17, 0.12), bola((0, -0.55, 0), 0.2)), C), (caja((0, -0.88, 0.14), (0.2, 0.06, 0.48), 0.04), D)]
    return dict(formas=f, yaw=48, pitch=14, zoom=1.0)


def titanio():
    rod = (0, 0.12, 0.1)
    f = [(tubo((0, 0.9, -0.12), rod, 0.26, 0.19), C), (cilindro(rod, 0.2, 0.24, 0), D), (cilindro(rod, 0.12, 0.27, 0), Q), (tubo((0, 0.0, 0.02), (0, -0.55, -0.14), 0.2, 0.12), C), (caja((0, -0.2, 0.18), (0.08, 0.28, 0.05), 0.04), Q),
         (fundir(0.08, tubo((0, -0.72, -0.12), (0, -0.78, 0.42), 0.13, 0.1), bola((0, -0.62, -0.14), 0.15)), C), (caja((0, -0.92, 0.12), (0.17, 0.05, 0.42), 0.04), D),
         (tubo((0, -0.1, -0.22), (0, -0.42, -0.34), 0.12, 0.15), D), (tubo((0, -0.46, -0.355), (0, -0.62, -0.41), 0.11, 0.03), CIAN), (tubo((0.16, 0.75, -0.2), (0.16, 0.2, -0.1), 0.045), '#b8203a')]
    return dict(formas=f, yaw=52, pitch=12, zoom=1.0)


def inyector():
    f = [(menos(cilindro((0, 0.08, 0), 0.33, 0.44), caja((0, 0.08, 0.4), (0.2, 0.32, 0.4), 0.05)), C), (cilindro((0, 0.08, 0), 0.25, 0.4), AMBAR), (cilindro((0, 0.55, 0), 0.38, 0.08), D), (cilindro((0, -0.42, 0), 0.36, 0.09), D),
         (tubo((0, -0.48, 0), (0, -0.7, 0), 0.2, 0.07), C), (tubo((0, -0.7, 0), (0, -1.08, 0), 0.035), C), (cilindro((0, 0.76, 0), 0.1, 0.16), C), (cilindro((0, 0.95, 0), 0.27, 0.07), ROSA)]
    for y in (-0.08, 0.08, 0.24):
        f.append((caja((0.1, y, 0.25), (0.07, 0.018, 0.03), 0.01), '#141926'))
    return dict(formas=[(girada(g, 2, 40), m) for g, m in f], yaw=12, pitch=10, zoom=0.98)


def chasis():
    f = []
    for x in (-0.6, 0.6):
        for y in (-0.6, 0.6):
            f.append((tubo((x, y, -0.35), (x, y, 0.35), 0.09), C))
    for z in (-0.35, 0.35):
        for a, b in (((-0.6, -0.6), (0.6, -0.6)), ((0.6, -0.6), (0.6, 0.6)), ((0.6, 0.6), (-0.6, 0.6)), ((-0.6, 0.6), (-0.6, -0.6))):
            f.append((tubo((*a, z), (*b, z), 0.09), C))
    f += [(caja((0, 0, 0), (0.3, 0.3, 0.2), 0.06), D), (caja((0, 0, 0.2), (0.14, 0.14, 0.04), 0.02), ROSA), (curva([(0.28, 0.1, 0), (0.45, 0.2, 0), (0.6, 0.1, 0.1)], 0.05), '#b8203a'), (curva([(-0.28, -0.1, 0), (-0.45, 0.1, 0.1), (-0.6, -0.1, 0.1)], 0.05), '#2060c8'),
          (curva([(0.1, -0.28, 0), (0, -0.45, 0.1), (0.1, -0.6, 0)], 0.05), '#d0a020')]
    return dict(formas=f, yaw=-32, pitch=24, zoom=0.98)


def chip():
    f = [(caja((0, 0, 0), (0.6, 0.6, 0.1), 0.04), '#151a26'), (caja((0, 0, 0.08), (0.34, 0.34, 0.07), 0.04), C), (caja((0, 0, 0.14), (0.16, 0.16, 0.04), 0.03), CIAN)]
    for i in range(4):
        k = -0.42 + i * 0.28
        for x, y, w, h in ((0.7, k, 0.14, 0.06), (-0.7, k, 0.14, 0.06), (k, 0.7, 0.06, 0.14), (k, -0.7, 0.06, 0.14)):
            f.append((caja((x, y, 0), (w, h, 0.04), 0.02), O))
    for a, b in (((0.2, 0.42), (0.5, 0.48)), ((-0.42, 0.2), (-0.48, 0.5)), ((-0.2, -0.44), (-0.5, -0.48)), ((0.42, -0.2), (0.5, -0.5))):
        f.append((tubo((*a, 0.1), (*b, 0.1), 0.03), ROSA))
    return dict(formas=[(girada(g, 2, 45), m) for g, m in f], yaw=-20, pitch=46, zoom=0.92)


def firmware(neon, metal):
    """Una esquirla de datos: una tarjeta fina con el pico cortado."""
    tarjeta = menos(caja((0, 0, 0), (0.42, 0.82, 0.07), 0.03), girada(caja((0.62, 0.92, 0), (0.36, 0.3, 0.3)), 2, -45, (0.62, 0.92, 0)))
    f = [(tarjeta, '#141926'), (caja((-0.41, 0, 0), (0.05, 0.78, 0.1), 0.03), metal), (caja((0.02, -0.78, 0), (0.44, 0.07, 0.1), 0.03), metal), (caja((0.02, 0.05, 0.07), (0.24, 0.3, 0.03), 0.02), neon), (caja((0.02, 0.05, 0.09), (0.1, 0.13, 0.04), 0.02), '#05070b')]
    for i in range(3):
        f.append((caja((-0.06 - i * 0.02, -0.42 - i * 0.1, 0.07), (0.2 - i * 0.05, 0.025, 0.03), 0.01), neon))
    for i in range(4):
        f.append((caja((-0.24 + i * 0.17, -0.94, 0), (0.05, 0.08, 0.05), 0.01), O))
    return dict(formas=[(girada(g, 2, -18), m) for g, m in f], yaw=-30, pitch=14, zoom=0.94)


def lingote():
    def f(p):
        k = 0.12 * p[..., 1]
        return np.maximum(np.maximum(np.abs(p[..., 0]) - 0.82 + k * 1.6, np.abs(p[..., 2]) - 0.42 + k * 1.6), np.abs(p[..., 1]) - 0.24) - 0.03
    return dict(formas=[(f, C), (caja((0, 0.25, 0), (0.45, 0.04, 0.16), 0.02), D)], yaw=-38, pitch=32, zoom=1.0)


def placa():
    f = [(caja((0, 0, 0), (0.78, 0.06, 0.78), 0.05), C), (caja((0, 0.05, 0), (0.56, 0.05, 0.56), 0.03), C)]
    f += [(bola((x, 0.06, z), 0.07), D) for x in (-0.66, 0.66) for z in (-0.66, 0.66)]
    return dict(formas=f, yaw=45, pitch=36, zoom=0.94)


def hoja(pts, ancho, g):
    """Una hoja plana, más estrecha en la punta: tramos entre puntos del plano xy."""
    pts = [V(*q) for q in pts]

    def f(p):
        d = np.full(p.shape[:-1], 9.0)
        for i in range(len(pts) - 1):
            a, b = pts[i], pts[i + 1]
            ab = b - a
            t = np.clip(((p - a) @ ab) / (ab @ ab), 0, 1)
            q = p - a - t[..., None] * ab
            w = ancho * (1 - (i + t) / (len(pts) - 1) * 0.86)
            plano = np.hypot(q[..., 0], q[..., 1])
            d = np.minimum(d, np.maximum(plano - w, np.abs(q[..., 2]) - g * (1 - 0.75 * np.clip(plano / np.maximum(w, 1e-3), 0, 1))))
        return d * 0.8
    return f


def mantis():
    f = [(tubo((-0.75, -0.8, 0), (-0.28, -0.3, 0), 0.24, 0.3), D), (aro((-0.5, -0.54, 0), 0.26, 0.07), C), (bola((-0.18, -0.2, 0), 0.24), C), (cilindro((-0.18, -0.2, 0.2), 0.12, 0.06, 2), Q),
         (hoja([(-0.2, -0.15, 0), (-0.1, 0.42, 0), (0.28, 0.82, 0), (0.95, 0.95, 0)], 0.2, 0.07), C), (curva([(-0.02, -0.1, 0.03), (0.07, 0.35, 0.03), (0.4, 0.68, 0.03), (0.9, 0.86, 0.02)], 0.035), ROSA),
         (hoja([(-0.05, -0.28, -0.1), (0.4, -0.2, -0.1), (0.75, 0.05, -0.1), (0.98, 0.42, -0.1)], 0.13, 0.06), C), (curva([(0.0, -0.36, -0.06), (0.42, -0.3, -0.06), (0.84, 0.0, -0.06)], 0.03), ROSA)]
    return dict(formas=f, yaw=-14, pitch=10, zoom=0.94, centro=(0.08, 0.02, 0))


def gorila():
    f = [(tubo((0, -0.95, 0), (0, -0.3, 0), 0.3, 0.38), D), (aro((0, -0.62, 0), 0.34, 0.08), C), (caja((0, 0.12, 0), (0.62, 0.42, 0.42), 0.14), C), (caja((0, -0.28, 0), (0.42, 0.1, 0.4), 0.05), Q)]
    for i in range(4):
        x = -0.46 + i * 0.307
        f += [(caja((x, 0.58, 0.08), (0.135, 0.16, 0.36), 0.07), C), (bola((x, 0.76, 0.2), 0.1), D)]
    f += [(girada(caja((0.62, 0.2, 0.32), (0.16, 0.34, 0.16), 0.09), 2, 18, (0.6, 0.2, 0)), C), (caja((-0.1, 0.12, 0.42), (0.34, 0.06, 0.04), 0.02), AMBAR), (caja((-0.1, -0.04, 0.42), (0.24, 0.04, 0.04), 0.02), AMBAR)]
    return dict(formas=f, yaw=-26, pitch=16, zoom=0.98, centro=(0.02, -0.06, 0))


def latigo():
    esp = [((0.3 + 0.075 * i) * math.cos(i * 0.62), 0.12 + 0.05 * math.sin(i * 0.9), (0.3 + 0.075 * i) * math.sin(i * 0.62)) for i in range(1, 13)]
    return dict(formas=[(cilindro((0, -0.45, 0), 0.38, 0.34), D), (aro((0, -0.16, 0), 0.38, 0.08), C), (aro((0, -0.74, 0), 0.38, 0.08), C), (cilindro((0, -0.45, 0), 0.41, 0.09), Q), (cilindro((0, -0.05, 0), 0.2, 0.08), C),
                        (curva([(0, 0.0, 0), (0.12, 0.2, 0.1)] + esp, 0.06), '!7cf4ff'), (bola(esp[-1], 0.12), '!e8ffff')], yaw=20, pitch=34, zoom=0.86, centro=(0, -0.12, 0))


def misiles():
    f = [(caja((0, -0.05, 0), (0.62, 0.44, 0.56), 0.1), C), (caja((0, -0.52, 0), (0.42, 0.1, 0.62), 0.04), D), (caja((0, 0.4, 0), (0.5, 0.06, 0.5), 0.03), Q)]
    for i in range(3):
        for j in range(2):
            x, y = -0.38 + i * 0.38, -0.22 + j * 0.36
            f += [(menos(cilindro((x, y, 0.58), 0.165, 0.07, 2), cilindro((x, y, 0.62), 0.12, 0.1, 2)), D), (bola((x, y, 0.5), 0.13), ROJO if (i, j) != (2, 1) else '#0c0f16')]
    f += [(tubo((0.38, 0.2, 0.75), (0.38, 0.2, 1.05), 0.1), C), (tubo((0.38, 0.2, 1.05), (0.38, 0.2, 1.28), 0.1, 0.02), ROJO)]
    return dict(formas=f, yaw=-34, pitch=22, zoom=0.88, centro=(0, -0.02, 0.15))


def acelerador():
    f = [(cilindro((0, 0, 0), 0.72, 0.14, 2), D), (aro((0, 0, 0.1), 0.72, 0.09, 2), C), (cilindro((0, 0, 0.15), 0.58, 0.03, 2), '#0a1018'), (cilindro((0, 0, 0.24), 0.1, 0.05, 2), Q)]
    for i in range(12):
        a = i * math.pi / 6
        f.append((bola((0.48 * math.sin(a), 0.48 * math.cos(a), 0.18), 0.045), '!4affc8' if i < 9 else ROSA))
    f += [(tubo((0, 0, 0.22), (0.0, 0.36, 0.22), 0.045), '!eafff8'), (tubo((0, 0, 0.22), (0.24, -0.14, 0.22), 0.045), ROSA), (tubo((0, 0.78, 0), (0, 0.98, 0), 0.11), C), (caja((0, 1.0, 0), (0.18, 0.06, 0.12), 0.03), Q)]
    for k in (-1, 1):
        f.append((girada(caja((k * 0.9, 0.1, -0.02), (0.14, 0.06, 0.08), 0.02), 2, k * 14), C))
        f.append((girada(caja((k * 0.88, -0.2, -0.02), (0.12, 0.05, 0.08), 0.02), 2, -k * 10), C))
    return dict(formas=f, yaw=-22, pitch=16, zoom=0.94)


def berserker():
    cra = fundir(0.14, huevo((0, 0.2, 0), (0.62, 0.58, 0.6)), caja((0, -0.32, 0.16), (0.3, 0.2, 0.3), 0.1))
    f = [(menos(cra, fundir(0.02, bola((-0.25, 0.06, 0.58), 0.19), bola((0.25, 0.06, 0.58), 0.19))), C), (bola((-0.25, 0.06, 0.4), 0.14), ROJO), (bola((0.25, 0.06, 0.4), 0.14), ROJO), (caja((0, -0.6, 0.14), (0.3, 0.11, 0.28), 0.07), D),
         (girada(caja((0, 0.62, 0.3), (0.09, 0.24, 0.2), 0.04), 0, -28, (0, 0.6, 0.3)), Q)]
    for i in range(4):
        f.append((caja((-0.21 + i * 0.14, -0.42, 0.47), (0.05, 0.1, 0.03), 0.02), '#e8edf2'))
    for k in (-1, 1):
        f += [(curva([(k * 0.52, 0.42, 0), (k * 0.86, 0.62, 0.05), (k * 0.92, 0.98, 0.18)], 0.12, 0.03), D), (tubo((k * 0.5, -0.05, 0.1), (k * 0.36, -0.55, 0.1), 0.06), '#b8203a')]
    return dict(formas=f, yaw=-22, pitch=8, zoom=0.94, centro=(0, 0.12, 0))


def cubierta():
    f = [(caja((0, 0, 0), (0.82, 0.52, 0.1), 0.06), D), (caja((0, 0.08, 0.1), (0.62, 0.28, 0.03), 0.02), '#04140c'), (caja((0, -0.36, 0.1), (0.62, 0.07, 0.03), 0.02), Q), (caja((-0.82, 0, 0), (0.05, 0.4, 0.13), 0.03), C), (caja((0.82, 0, 0), (0.05, 0.4, 0.13), 0.03), C)]
    for i, (x0, w) in enumerate(((-0.5, 0.34), (-0.5, 0.62), (-0.42, 0.22), (-0.42, 0.5))):
        f.append((caja((x0 + w / 2, 0.26 - i * 0.125, 0.14), (w / 2, 0.028, 0.02), 0.01), VERDE))
    f += [(caja((0.42, 0.1, 0.14), (0.12, 0.12, 0.02), 0.01), VERDE), (caja((0.42, 0.1, 0.16), (0.06, 0.06, 0.02), 0.01), '#04140c'), (tubo((0.55, 0.5, 0), (0.55, 0.98, -0.05), 0.045), C), (bola((0.55, 1.0, -0.05), 0.09), VERDE),
          (curva([(-0.5, -0.5, 0), (-0.55, -0.8, 0.1), (-0.2, -0.92, 0.2), (0.15, -0.8, 0.2)], 0.06), '#b8203a'), (tubo((0.12, -0.81, 0.2), (0.4, -0.72, 0.2), 0.09), C)]
    return dict(formas=f, yaw=-24, pitch=22, zoom=0.94)


def inhibidor():
    f = [(menos(cilindro((0, 0.0, 0), 0.3, 0.46), caja((0, 0.0, 0.4), (0.18, 0.34, 0.4), 0.05)), C), (cilindro((0, -0.06, 0), 0.22, 0.38), '!4a8cff'), (cilindro((0, 0.5, 0), 0.34, 0.07), D), (cilindro((0, -0.5, 0), 0.34, 0.07), D),
         (cilindro((0, 0.64, 0), 0.24, 0.1), '!e8f2ff'), (tubo((0, -0.55, 0), (0, -0.78, 0), 0.16, 0.05), C), (tubo((0, -0.78, 0), (0, -1.05, 0), 0.03), C)]
    for a, b in (((0.12, 0.02), (0.0, 0.16)), ((0.0, 0.16), (-0.12, 0.02))):
        f.append((tubo((a[0], a[1] - 0.1, 0.27), (b[0], b[1] - 0.1, 0.27), 0.03), '!ffffff'))
    return dict(formas=[(girada(g, 2, -34), m) for g, m in f], yaw=10, pitch=10, zoom=0.98)


def contacto():
    """Un teléfono desechable: la antena, la pantalla rota con un punto que late y el chip pirata pegado detrás."""
    f = [(caja((0, -0.1, 0), (0.42, 0.78, 0.13), 0.09), D), (caja((0, 0.1, 0.1), (0.33, 0.46, 0.06), 0.03), '!0c2a34'), (tubo((0.3, 0.62, 0), (0.3, 1.08, 0), 0.055), C), (bola((0.3, 1.1, 0), 0.09), ROSA),
         (bola((0.1, 0.24, 0.16), 0.075), ROSA), (aro((0.1, 0.24, 0.16), 0.17, 0.028, 2), ROSA), (tubo((-0.24, -0.16, 0.17), (0.02, 0.06, 0.17), 0.028), CIAN), (tubo((0.02, 0.06, 0.17), (0.1, 0.2, 0.17), 0.028), CIAN),
         (tubo((-0.24, -0.16, 0.17), (0.24, -0.24, 0.17), 0.018), CIAN)]
    for x in (-0.22, 0, 0.22):
        for y in (-0.52, -0.7):
            f.append((caja((x, y, 0.13), (0.075, 0.055, 0.04), 0.02), C))
    return dict(formas=[(girada(g, 2, -14), m) for g, m in f], yaw=-24, pitch=14, zoom=0.86)


def contrato():
    """Una placa de datos con la foto del que se busca y el precio."""
    f = [(caja((0, 0, 0), (0.66, 0.86, 0.05), 0.05), D), (caja((0, 0, 0.03), (0.58, 0.78, 0.04), 0.03), '!2a0c1e'), (caja((0, 0.8, 0.02), (0.68, 0.09, 0.09), 0.03), C), (caja((0, -0.8, 0.02), (0.68, 0.09, 0.09), 0.03), C),
         (bola((0, 0.36, 0.05), 0.19), ROSA), (caja((0, 0.03, 0.06), (0.29, 0.12, 0.04), 0.03), ROSA), (caja((0.08, 0.38, 0.22), (0.05, 0.05, 0.03), 0.01), '#05070b'), (caja((-0.09, 0.38, 0.22), (0.05, 0.05, 0.03), 0.01), '!ff3040')]
    for i, w in enumerate((0.44, 0.34)):
        f.append((caja((-0.44 + w, -0.28 - i * 0.16, 0.07), (w, 0.04, 0.03), 0.01), CIAN))
    f.append((caja((0.24, -0.6, 0.07), (0.2, 0.055, 0.03), 0.01), AMBAR))
    return dict(formas=[(girada(g, 2, 10), m) for g, m in f], yaw=20, pitch=10, zoom=0.98)


PIEZAS = {'contacto': contacto, 'contrato': contrato, 'cuchillas_mantis': mantis, 'brazos_gorila': gorila, 'latigo_energia': latigo, 'lanzamisiles': misiles, 'acelerador': acelerador, 'berserker': berserker, 'cubierta_hackeo': cubierta, 'inhibidor': inhibidor,
          'ojo_nocturno': nocturno, 'ojo_tactico': tactico, 'branquias': branquias, 'segundo_corazon': corazon, 'digestor': digestor, 'nanobots': nanobots, 'piel_blindada': piel, 'camuflaje': camuflaje,
          'columna_bateria': columna, 'piernas_resorte': resortes, 'piernas_titanio': titanio, 'inyector': inyector, 'lingote_cromo': lingote, 'placa_cromo': placa, 'chasis_implante': chasis, 'chip_neural': chip,
          'firmware_raro': lambda: firmware('!3c9cff', C), 'firmware_legendario': lambda: firmware('!ffc030', O)}


def guardar(nombre, d):
    im = pintar(**d)
    os.makedirs(f'{OUT}/textures/item', exist_ok=True); os.makedirs(f'{OUT}/models/item', exist_ok=True)
    im[0].save(f'{OUT}/textures/item/{nombre}.png')
    tex = {'layer0': f'voltaje_cromo:item/{nombre}'}
    if any(m == Q for _, m in d['formas']):
        im[1].save(f'{OUT}/textures/item/{nombre}_luz.png')
        tex['layer1'] = f'voltaje_cromo:item/{nombre}_luz'
    json.dump({'parent': 'minecraft:item/generated', 'textures': tex}, open(f'{OUT}/models/item/{nombre}.json', 'w'), indent=2)
    return im


def build(solo=None):
    r = {}
    for n, f in PIEZAS.items():
        if not solo or n in solo:
            r[n] = guardar(n, f())
    return r


if __name__ == '__main__':
    a = sys.argv[1:]
    ver = a[a.index('ver') + 1] if 'ver' in a else None
    r = build([x for x in a if x in PIEZAS] or None)
    if ver:
        hoja = Image.new('RGB', (6 * 170, (len(r) + 5) // 6 * 170), (139, 139, 139))
        col = ((214, 224, 232), (74, 163, 255), (255, 190, 60))
        for i, (n, im) in enumerate(r.items()):
            w = im[0].copy()
            if any(k > 0 for k in im[1].getchannel('A').getextrema()):
                k = np.array(im[1]).astype(float); k[..., :3] *= np.array(col[i % 3]) / 255
                w.alpha_composite(Image.fromarray(k.astype(np.uint8), 'RGBA'))
            w = w.resize((160, 160), 0)
            hoja.paste(w, (i % 6 * 170 + 5, i // 6 * 170 + 5), w)
        hoja.save(ver)
    print('hecho')

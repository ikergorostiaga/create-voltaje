"""Júpiter, Ío y Ganimedes, para el cielo de Europa: mapas enteros (de -180 a 180 grados y de polo a polo) que se enrollan en una bola.
Uso: python3 herramientas/texturas/jupiter.py [ver X.png]
"""
import os
import sys

import numpy as np
from PIL import Image, ImageFilter

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'espacio/src/main/resources/assets/voltaje_espacio/textures/luz')
az = np.random.default_rng(1610)


def ruido(w, h, nx, ny, octavas=5, cae=0.55):
    """Ruido que se repite a lo ancho."""
    t = np.zeros((h, w)); f = 1.0
    y, x = np.mgrid[0:h, 0:w].astype(float)
    for o in range(octavas):
        a, b = nx * 2 ** o, ny * 2 ** o
        g = az.random((b + 2, a))
        u, v = x / w * a, y / h * b
        i, j = np.floor(u).astype(int), np.floor(v).astype(int)
        fu, fv = u - i, v - j
        fu, fv = fu * fu * (3 - 2 * fu), fv * fv * (3 - 2 * fv)
        q = lambda dx, dy: g[(j + dy), (i + dx) % a]
        t += f * ((q(0, 0) * (1 - fu) + q(1, 0) * fu) * (1 - fv) + (q(0, 1) * (1 - fu) + q(1, 1) * fu) * fv - 0.5); f *= cae
    return t


def muestra(a, x, y):
    h, w = a.shape[:2]
    x = np.mod(x, w); y = np.clip(y, 0, h - 1.001)
    i, j = np.floor(x).astype(int), np.floor(y).astype(int); fx, fy = x - i, y - j
    if a.ndim == 3:
        fx, fy = fx[..., None], fy[..., None]
    k = (i + 1) % w
    return (a[j, i] * (1 - fx) + a[j, k] * fx) * (1 - fy) + (a[j + 1, i] * (1 - fx) + a[j + 1, k] * fx) * fy


def jupiter(w=1024, h=512):
    # las bandas, del norte al sur: hasta qué latitud llega cada una y su color
    bandas = [(90, (112, 104, 100)), (62, (134, 122, 110)), (52, (168, 150, 130)), (46, (204, 184, 156)), (38, (176, 148, 122)), (33, (222, 206, 178)), (25, (230, 212, 180)), (19, (150, 92, 62)),
              (13, (134, 74, 46)), (8, (196, 142, 98)), (5, (238, 226, 200)), (-4, (242, 232, 208)), (-7, (190, 132, 92)), (-12, (140, 82, 54)), (-18, (172, 112, 76)), (-22, (228, 208, 176)),
              (-32, (222, 200, 168)), (-37, (170, 136, 108)), (-42, (206, 186, 158)), (-52, (160, 144, 126)), (-62, (126, 116, 108)), (-90, (104, 98, 98))]
    la = np.array([b[0] for b in bandas], float)[::-1]; co = np.array([b[1] for b in bandas], float)[::-1]
    col = np.stack([np.interp(np.linspace(90, -90, h), la, co[:, k]) for k in range(3)], -1)
    base = np.repeat(col[:, None], w, 1)
    y, x = np.mgrid[0:h, 0:w].astype(float); lat = 90 - y / h * 180
    # los remolinos: el viento va al revés en cada banda y las retuerce
    n1, n2, n3 = ruido(w, h, 10, 14), ruido(w, h, 22, 26), ruido(w, h, 6, 60, 4)
    viento = np.sin(np.radians(lat * 11)) * 1.0
    borde = np.exp(-np.square((np.mod(lat + 90, 14) - 7) / 5))
    yy = y + n1 * 9 * np.cos(np.radians(lat)) + n2 * 6 * borde + np.sin(x / w * np.pi * 2 * 14 + n1 * 7) * 1.6 * borde
    xx = x + viento * 14 + n2 * 22
    # la gran mancha roja, y unos cuantos óvalos blancos
    cx, cy, rx, ry = 0.36 * w, (90 + 22) / 180 * h, 44, 22
    dx, dy = np.mod(x - cx + w / 2, w) - w / 2, y - cy; d = np.sqrt((dx / rx) ** 2 + (dy / ry) ** 2)
    empuja = np.exp(-np.square(np.maximum(d - 1, 0) / 0.5)) * (d >= 0.98)
    yy += np.tanh(dy / 7) * -ry * 0.55 * empuja
    im = muestra(base, xx, yy)
    im *= (1 + 0.16 * n3 + 0.10 * n2 + 0.06 * n1)[..., None]
    ang = np.arctan2(dy / ry, dx / rx)
    giro = np.sin(ang * 2 + d * 13 + n2 * 3) * 0.06
    roja = np.array([186, 74, 44.]) * (1 + giro - 0.14 * (1 - np.clip(d, 0, 1)))[..., None]
    a = np.clip((1.02 - d) * 9, 0, 1)[..., None]
    im = im * (1 - a) + roja * a
    claro = np.exp(-np.square((d - 1.16) / 0.10))[..., None] * 0.55
    im = im * (1 - claro) + np.array([240, 226, 200.]) * claro
    for k in range(9):
        ox, oy, r = az.random() * w, (90 + 36 + (k % 3) * 4) / 180 * h, 5 + 5 * az.random()
        ddx = np.mod(x - ox + w / 2, w) - w / 2; q = np.sqrt((ddx / r / 1.5) ** 2 + ((y - oy) / r) ** 2)
        a = np.clip((1 - q) * 3, 0, 1)[..., None] * 0.7
        im = im * (1 - a) + np.array([238, 230, 214.]) * a
    # las estelas turbulentas detrás de la mancha
    est = np.exp(-np.square((y - cy + 6) / 16)) * np.exp(-np.clip(np.mod(cx - x, w), 0, 1e9) / 190) * (np.mod(cx - x, w) > rx * 0.8)
    torb = ruido(w, h, 40, 50, 4)
    im = im * (1 + est * 0.75 * np.clip(torb * 1.6, -0.6, 0.6))[..., None] + (est * np.clip(torb + 0.1, 0, 1) * 60)[..., None]
    out = Image.fromarray(np.clip(im, 0, 255).astype('uint8')).filter(ImageFilter.UnsharpMask(2, 80, 2))
    return out


def io(w=256, h=128):
    n, m = ruido(w, h, 8, 5), ruido(w, h, 20, 12)
    im = np.array([226, 200, 96.]) + n[..., None] * np.array([70, 90, 60.])
    im = np.where((m > 0.32)[..., None], np.array([200, 110, 40.]), im); y, x = np.mgrid[0:h, 0:w]
    for k in range(34):
        a, b, r = az.random() * w, h * (0.1 + 0.8 * az.random()), 1.5 + 4 * az.random() ** 2
        d = np.hypot(np.mod(x - a + w / 2, w) - w / 2, y - b) / r
        im = np.where((d < 1)[..., None], np.array([70, 48, 30.]), np.where((d < 1.7)[..., None], im * 0.6 + np.array([230, 120, 50.]) * 0.4, im))
    return Image.fromarray(np.clip(im, 0, 255).astype('uint8'))


def ganimedes(w=256, h=128):
    n, m = ruido(w, h, 6, 4), ruido(w, h, 26, 14)
    k = np.clip((n + 0.05) * 7, 0, 1)[..., None]
    im = np.array([92, 82, 74.]) * (1 - k) + np.array([168, 158, 146.]) * k; im *= (1 + 0.3 * m)[..., None]
    y, x = np.mgrid[0:h, 0:w]
    for q in range(26):
        a, b, r = az.random() * w, h * (0.1 + 0.8 * az.random()), 1 + 2.6 * az.random() ** 2
        d = np.hypot(np.mod(x - a + w / 2, w) - w / 2, y - b) / r
        im += (np.exp(-np.square(d / 2.2)) * 70)[..., None]
    return Image.fromarray(np.clip(im, 0, 255).astype('uint8'))


if __name__ == '__main__':
    fotos = {'jupiter': jupiter(), 'io': io(), 'ganimedes': ganimedes()}
    for n, im in fotos.items():
        im.convert('RGBA').save(os.path.join(OUT, n + '.png'))
    if len(sys.argv) > 2:
        fotos['jupiter'].save(sys.argv[2])

"""Texturas de luz de Voltaje: Defensa (el rayo orbital y compañía): se suman al fondo, así que el negro no se ve.

    python3 herramientas/texturas/arte_luz.py      (necesita numpy y Pillow)

Escribe assets/voltaje_defensa/textures/luz/*.png en blanco; el color lo pone el juego.
"""
import os

import numpy as np
from PIL import Image

SALIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'defensa', 'src', 'main', 'resources', 'assets',
                      'voltaje_defensa', 'textures', 'luz')
rng = np.random.default_rng(77)


def guardar(nombre, a):
    a = np.clip(a, 0, 1)
    # la intensidad va en el color, no en la transparencia: el juego no dibuja lo que es casi transparente
    im = np.dstack([a * 255] * 3 + [np.full(a.shape, 255.0)]).round().astype(np.uint8)
    Image.fromarray(im, 'RGBA').save(os.path.join(SALIDA, nombre + '.png'))


def coord(n):
    c = (np.arange(n) + 0.5) / n * 2 - 1
    x, y = np.meshgrid(c, c)
    return x, y, np.hypot(x, y), np.arctan2(y, x)


def ruido(alto, ancho, fy, fx):
    """Ruido suave que casa por los bordes: suma de ondas con números enteros de vueltas."""
    y, x = np.mgrid[0:alto, 0:ancho]
    a = np.zeros((alto, ancho))
    for _ in range(26):
        ky, kx = rng.integers(0, fy + 1), rng.integers(-fx, fx + 1)
        a += np.cos(2 * np.pi * (ky * y / alto + kx * x / ancho) + rng.uniform(0, 6.283)) / (1 + 0.15 * (ky + abs(kx)))
    return (a - a.min()) / (a.max() - a.min())


def haz():
    """De lado a lado: centro fuerte y bordes que se deshacen."""
    x = np.abs((np.arange(64) + 0.5) / 32 - 1)
    p = np.exp(-(x / 0.33) ** 2) * 0.75 + np.maximum(0, 1 - x) ** 2 * 0.25
    return np.tile(p * np.clip((1 - x) * 6, 0, 1), (4, 1))


def plasma():
    """Filamentos verticales retorcidos."""
    a = np.abs(ruido(256, 128, 3, 9) - 0.5) * 2
    b = np.abs(ruido(256, 128, 5, 14) - 0.5) * 2
    fino = np.maximum((1 - a) ** 7, (1 - b) ** 9 * 0.8)
    return 0.12 + 0.35 * ruido(256, 128, 2, 5) ** 2 + fino * 0.9


def brillo():
    _, _, r, _ = coord(128)
    return np.clip(np.exp(-(r / 0.3) ** 2) * 0.7 + np.maximum(0, 1 - r) ** 2.4 * 0.45, 0, 1) * np.clip((1 - r) * 5, 0, 1)


def onda():
    """Un aro con el borde de fuera marcado y una estela hacia dentro."""
    _, _, r, ang = coord(256)
    fuera = np.exp(-((r - 0.93) / 0.022) ** 2)
    estela = np.where(r < 0.93, np.exp(-(0.93 - r) / 0.12), 0) * 0.5 * (0.8 + 0.2 * np.sin(ang * 24))
    return np.maximum(fuera, estela) * (r < 0.99)


def diana():
    """Una mira: aros, marcas, triángulos hacia dentro y un hexágono."""
    x, y, r, ang = coord(512)

    def aro(c, g):
        return np.clip(1.5 - np.abs(r - c) / g, 0, 1)

    def sector(n, parte, giro=0.0):
        return (((ang / (2 * np.pi) + giro) * n) % 1) < parte

    a = aro(0.95, 0.006)
    a = np.maximum(a, aro(0.88, 0.02) * sector(4, 0.72, 0.035))
    a = np.maximum(a, aro(0.8, 0.012) * sector(72, 0.3) * 0.8)
    a = np.maximum(a, aro(0.55, 0.006))
    a = np.maximum(a, aro(0.5, 0.02) * sector(6, 0.4))
    # hexágono
    s = np.pi / 3
    h = r * np.cos((ang + s / 2) % s - s / 2)
    a = np.maximum(a, np.clip(1.5 - np.abs(h - 0.66) / 0.006, 0, 1))
    # cuatro flechas que apuntan al centro
    for k in range(4):
        c, sn = np.cos(k * np.pi / 2), np.sin(k * np.pi / 2)
        u, v = x * c + y * sn, -x * sn + y * c
        a = np.maximum(a, ((u > 0.3) & (u < 0.44) & (np.abs(v) < (u - 0.3) * 0.45)) * 0.95)
        a = np.maximum(a, ((u > 0.06) & (u < 0.2) & (np.abs(v) < 0.006)) * 1.0)
    a = np.maximum(a, np.clip(1 - r / 0.025, 0, 1) * 2)
    halo = np.exp(-(r / 0.75) ** 4) * 0.07
    return np.clip(a, 0, 1) * 0.95 + halo * (r < 1)


def humo():
    """Una bocanada de nube en gris, con transparencia de verdad (no se suma al fondo)."""
    x, y, r, ang = coord(128)
    a = np.zeros((128, 128))
    luz = np.zeros((128, 128))
    for _ in range(26):                                                # muchas bolas pequeñas, las de fuera más chicas
        d, g = rng.uniform(0, 0.55), rng.uniform(0, 6.283)
        cx, cy, k = d * np.cos(g), d * np.sin(g), 0.40 - 0.28 * d
        q = np.clip(1 - np.hypot(x - cx, y - cy) / k, 0, 1)
        a = np.maximum(a, np.clip(q * 3.2, 0, 1))
        # cada bola, iluminada desde arriba a la izquierda
        s = np.clip(0.62 - ((x - cx) * 0.4 + (y - cy) * 0.75) / k * 0.5, 0, 1)
        luz = np.where(q > 0, np.maximum(luz, s * np.clip(q * 2.5, 0, 1)), luz)
    n = ruido(128, 128, 9, 9)
    a = a * np.clip((0.98 - r) * 6, 0, 1) * (0.86 + 0.14 * n)
    gris = np.clip(0.45 + 0.5 * luz + 0.1 * (n - 0.5), 0, 1)
    im = np.dstack([gris * 255] * 3 + [np.clip(a, 0, 1) * 255]).round().astype(np.uint8)
    Image.fromarray(im, 'RGBA').save(os.path.join(SALIDA, 'humo.png'))


def disco():
    """El borrón de las palas de un rotor: gris, con vetas alrededor y el canto amarillo de las puntas. Aquí la transparencia va aparte."""
    n = 128
    x, y, r, a = coord(n)
    vetas = 0.62 + 0.38 * np.sin(a * 4 + r * 2.5) ** 2
    alfa = np.where((r < 0.985) & (r > 0.05), 0.30 * vetas * np.clip((r - 0.02) * 4, 0, 1), 0)
    punta = (r > 0.91) & (r < 0.985)
    im = np.zeros((n, n, 4))
    im[..., 0:3] = np.array([40, 44, 50])
    im[punta, 0:3] = np.array([214, 178, 60])
    im[..., 3] = np.where(punta, alfa * 0.8, alfa) * 255
    Image.fromarray(np.clip(im, 0, 255).round().astype(np.uint8), 'RGBA').save(os.path.join(SALIDA, 'disco.png'))


if __name__ == '__main__':
    os.makedirs(SALIDA, exist_ok=True)
    for f in (haz, plasma, brillo, onda, diana):
        guardar(f.__name__, f())
    humo(); disco()
    print('luces: 7')

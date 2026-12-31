"""Las texturas y los modelos de las carreras de Voltaje: Feria: el bólido, el arco de meta, el taller, la pista y las copas.
Va después de arte_feria.py, que hace las texturas comunes.   python3 arte_carreras.py [ver X.png]
"""
import json
import math
import sys

from PIL import Image

import px
import arte_feria as af
import arte_planeta as ap
from arte_feria import AZUL, B, CREMA, CUERO, GRISES, MADERA, N, ORO, ROSA, UNO, activa, mandos, mueve, redonda, tenir
from arte_planeta import ACERO, BLANCO, CELESTE, ENT, GIRO, NARANJA, ROJO, VERDE, brilla, estado, marco, metal, modelo, objeto, oct_x, oct_y, sv, tira
from geo import fc
from px import R, Tex, h2, ramp, save

PLATA = ramp('#3a4048', '#5a626c', '#7f8894', '#a4aeba', '#c6ced8', '#e2e8ee', '#ffffff')
BRONCE = ramp('#3a1c0a', '#5c2e12', '#82461e', '#a8622e', '#cc8246', '#e8a86c', '#fcd4a4')
ap.T.update({k: 'fe_' + k for k in ('carbono', 'llanta', 'visera', 'dorsal', 'led', 'cuadros', 'naranja', 'cajones', 'pant_meta', 'pant_meta_no', 'pant_taller', 'pant_taller_no', 'foco', 'foco_no', 'plata', 'bronce', 'goma_b', 'goma_r', 'rejilla', 'marmol', 'blanco', 'anuncio_0', 'anuncio_1', 'anuncio_2', 'anuncio_3')})
ap.T.update(asfalto='asfalto')

LETRAS = {'A': ('.#.', '#.#', '###', '#.#', '#.#'), 'C': ('###', '#..', '#..', '#..', '###'), 'D': ('##.', '#.#', '#.#', '#.#', '##.'), 'E': ('###', '#..', '##.', '#..', '###'), 'H': ('#.#', '#.#', '###', '#.#', '#.#'), 'I': ('###', '.#.', '.#.', '.#.', '###'),
          'J': ('..#', '..#', '..#', '#.#', '###'), 'L': ('#..', '#..', '#..', '#..', '###'), 'N': ('##.', '#.#', '#.#', '#.#', '#.#'), 'O': ('###', '#.#', '#.#', '#.#', '###'), 'P': ('###', '#.#', '###', '#..', '#..'), 'S': ('###', '#..', '###', '..#', '###'),
          'T': ('###', '.#.', '.#.', '.#.', '.#.'), 'V': ('#.#', '#.#', '#.#', '#.#', '.#.'), 'R': ('##.', '#.#', '##.', '#.#', '#.#')}


def escribe(t, x, y, texto, c, alto=1):
    for l in texto:
        for j, fila in enumerate(LETRAS[l]):
            for i, q in enumerate(fila):
                if q == '#':
                    t.rect(x + i, y + j * alto, x + i, y + j * alto + alto - 1, c)
        x += 4


# ====================================================================== las texturas
def asfalto(t=None):
    t = t or Tex(32, 32)
    for y in range(32):
        for x in range(32):
            k = h2(x, y, 9901); g = 52 + int(16 * (h2(x // 2, y // 2, 9902) - 0.5)) + (18 if k > 0.93 else -12 if k < 0.08 else int(8 * (k - 0.5))); t.px(x, y, (g, g, g + 4, 255))
    return t


def pinta(t, x, y, c):
    """Pintura sobre el asfalto: un poco gastada."""
    if h2(x, y, 9903) > 0.05:
        k = 1 - 0.12 * h2(x // 2, y, 9904); t.px(x, y, tuple(int(v * k) for v in c[:3]) + (255,))


def texturas():
    save(asfalto(), 'asfalto')
    t = asfalto()                                                # el piano: franjas en diagonal, que casan en cualquier dirección
    for y in range(32):
        for x in range(32):
            pinta(t, x, y, (214, 44, 40) if (x + y) % 32 < 16 else (238, 236, 230))
            if (x + y) % 16 == 15:
                t.px(x, y, (120, 60, 56, 255))
    save(t, 'piano')
    t = asfalto()
    for y in range(32):
        for x in range(32):
            pinta(t, x, y, (240, 240, 236) if (x // 8 + y // 8) % 2 else (26, 26, 30))
    save(t, 'linea_meta')
    t = asfalto()                                                # el sitio de la parrilla: el corchete blanco
    for i in range(32):
        for g in range(3):
            pinta(t, i, g, (240, 240, 236))
            if i < 20:
                pinta(t, g, i, (240, 240, 236)); pinta(t, 31 - g, i, (240, 240, 236))
    save(t, 'asfalto_parrilla')
    t = Tex()                                                    # fibra de carbono
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CUERO, 1.3 + ((x + y) % 4 < 2) * 0.9 + ((x - y) % 4 < 2) * 0.5 + (h2(x, y, 9905) > 0.92) * 0.7))
    save(t, 'fe_carbono')

    def llanta(d, a, x, y):
        if d > 1: return None
        if d > 0.86: return R(CUERO, 2 + (d < 0.92))
        if d > 0.78: return R(ORO, 5)                            # la banda de color del neumático
        if d > 0.64: return R(CUERO, 1.4)
        if d > 0.56: return R(ACERO, 7)
        if d < 0.13: return R(ROJO, 4)
        r = abs(((a / (2 * math.pi / 5)) % 1) - 0.5) * 2
        return R(ACERO, 6.4 - d * 2) if r > 0.6 else R(ACERO, 0.6 + d)
    save(redonda(32, llanta), 'fe_llanta')
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = max(0, 1 - abs(x - y - 2) / 3); t.px(x, y, tuple(int(a + (b - a) * k * 0.7) for a, b in zip((22, 26, 44), (150, 200, 255))) + (255,))
    save(t, 'fe_visera')
    save(redonda(16, lambda d, a, x, y: None if d > 1 else (24, 26, 34, 255) if d > 0.86 else (246, 246, 240, 255)), 'fe_dorsal')
    t = Tex(32, 32); t.rect(0, 0, 31, 31, (9, 10, 16, 255))
    for y in range(0, 32, 2):
        for x in range(0, 32, 2):
            t.px(x, y, (22, 24, 36, 255) if h2(x, y, 9906) < 0.94 else (34, 38, 58, 255))
    save(t, 'fe_led')
    t = Tex()
    for y in range(16):
        for x in range(16):
            q = (x // 4 + y // 4) % 2; t.px(x, y, R(BLANCO if q else CUERO, (6 if q else 1.6) + (h2(x, y, 9907) - 0.5) * 0.7))
    save(t, 'fe_cuadros')
    save(metal(BLANCO, 5, 9915), 'fe_blanco'); save(metal(NARANJA, 4, 9908), 'fe_naranja'); save(metal(PLATA, 4, 9909), 'fe_plata'); save(metal(BRONCE, 4, 9910), 'fe_bronce')
    t = metal(ROJO, 3, 9911)                                     # los cajones de las herramientas
    for i, (y0, y1) in enumerate(((1, 3), (5, 7), (9, 14))):
        t.border(1, y0, 14, y1, R(ROJO, 5), R(ROJO, 1)); t.rect(2, y0 + 1, 13, y1 - 1, R(ROJO, 4)); t.hline(5, 10, (y0 + y1) // 2, R(ACERO, 7)); t.hline(5, 10, (y0 + y1) // 2 + 1, R(ROJO, 1))
    save(t, 'fe_cajones')
    for n, r, k in (('goma_b', BLANCO, 5.4), ('goma_r', ROJO, 3.6)):
        t = Tex()
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(r, k - (x % 4 == 0) * 0.9 + (h2(x, y, 9912) - 0.5) * 0.8))
        save(t, 'fe_' + n)
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = abs(math.sin(x * 0.5 + 2.2 * math.sin(y * 0.42) + 1.4 * h2(x // 3, y // 3, 9913))); t.px(x, y, R(CUERO, 1.6 + (v < 0.14) * 3.2 + (h2(x, y, 9914) - 0.5) * 0.5))
    save(t, 'fe_marmol')
    save(redonda(16, lambda d, a, x, y: None if d > 1 else R(ACERO, 2) if d > 0.86 else (255, int(120 - 90 * d), int(90 - 70 * d), 255) if d < 0.5 else (236, 30, 20, 255)), 'fe_foco')
    save(redonda(16, lambda d, a, x, y: None if d > 1 else R(ACERO, 2) if d > 0.86 else (74, 16, 16, 255) if (x + y) % 4 else (92, 26, 24, 255)), 'fe_foco_no')

    def pant_meta(fr, vivo=True):
        t = Tex(32, 32); t.rect(0, 0, 31, 31, (8, 14, 18, 255)); ps = [(15.5 + 10.5 * math.cos(g) + 2.6 * math.cos(3 * g), 15.5 + 8 * math.sin(g) + 2 * math.sin(2 * g)) for g in (i / 160 * 2 * math.pi for i in range(160))]
        for x, y in ps:
            t.rect(int(x), int(y), int(x) + 1, int(y) + 1, R(ACERO, 6 if vivo else 3))
        t.rect(26, 13, 28, 18, R(BLANCO, 6 if vivo else 2)); t.px(27, 14, (0, 0, 0, 255)); t.px(26, 16, (0, 0, 0, 255)); t.px(28, 16, (0, 0, 0, 255))
        if vivo:
            for i, c in enumerate((ROJO, CELESTE, ORO)):
                x, y = ps[int((fr / 16 - i * 0.05) * 160) % 160]; t.rect(int(x) - 1, int(y) - 1, int(x) + 1, int(y) + 1, R(c, 4)); t.px(int(x), int(y), R(c, 6))
        t.border(0, 0, 31, 31, R(ACERO, 6), R(ACERO, 3)); return t

    def pant_taller(fr, vivo=True):
        t = Tex(32, 32); t.rect(0, 0, 31, 31, (8, 14, 26, 255)); c = R(CELESTE, 5 if vivo else 2)
        t.rect(4, 14, 27, 18, c); t.rect(10, 9, 18, 14, c); t.rect(11, 10, 17, 13, (8, 14, 26, 255))
        for x in (9, 23):
            for j in range(-3, 4):
                for i in range(-3, 4):
                    if i * i + j * j < 12:
                        t.px(x + i, 20 + j, R(ORO, 4 if vivo else 1) if i * i + j * j > 4 else (8, 14, 26, 255))
        if vivo:
            t.vline(2 + fr * 28 // 16, 3, 27, R(VERDE, 5))
        t.border(0, 0, 31, 31, R(ACERO, 6), R(ACERO, 3)); return t
    for n, f in (('meta', pant_meta), ('taller', pant_taller)):
        save(f(0, False), f'fe_pant_{n}_no'); tira([f(i) for i in range(16)], f'fe_pant_{n}', 3)
    # los anuncios de las vallas
    def anuncio(i, fondo, tinta, texto, dibujo):
        t = Tex(32, 32); t.rect(0, 0, 31, 31, fondo)
        for y in range(32):
            for x in range(32):
                if h2(x, y, 9920 + i) > 0.9:
                    t.px(x, y, tuple(int(v * 0.93) for v in fondo[:3]) + (255,))
        t.rect(0, 0, 31, 1, tinta); t.rect(0, 30, 31, 31, tinta); escribe(t, (33 - len(texto) * 4) // 2, 18, texto, tinta, 2); dibujo(t, tinta); save(t, f'fe_anuncio_{i}')

    def rayo(t, c):
        for y, (a, b) in enumerate(((17, 20), (16, 19), (15, 18), (14, 17), (13, 20), (15, 18), (14, 17), (13, 16), (12, 14), (12, 13))):
            t.rect(a, 4 + y, b, 4 + y, R(ORO, 5))

    def lata(t, c):
        t.rect(12, 4, 19, 14, R(BLANCO, 6)); t.rect(12, 7, 19, 11, R(ROJO, 4)); t.rect(13, 3, 18, 3, R(ACERO, 6)); t.rect(15, 8, 16, 10, R(ORO, 5))

    def edificios(t, c):
        for x, h, q in ((5, 7, ROSA), (10, 11, CELESTE), (15, 8, ROSA), (20, 12, CELESTE), (25, 6, ROSA)):
            t.border(x, 15 - h, x + 3, 15, R(q, 4), R(q, 3)); t.px(x + 1, 13, R(ORO, 5)); t.px(x + 2, 10 if h > 6 else 12, R(ORO, 5))

    def dino(t, c):
        for y, l in enumerate(('.....####', '.....#.##', '#....####', '##..###..', '#######..', '.######..', '..####...', '..#..#...', '..#..#...')):
            for x, q in enumerate(l):
                if q == '#':
                    t.px(11 + x, 5 + y, c)
    anuncio(0, (24, 34, 66, 255), (255, 226, 130, 255), 'VOLTAJE', rayo); anuncio(1, (198, 34, 40, 255), (255, 246, 232, 255), 'CHISPA', lata)
    anuncio(2, (20, 12, 34, 255), (120, 236, 255, 255), 'NEON', edificios); anuncio(3, (232, 228, 206, 255), (40, 110, 60, 255), 'DINO', dino)


# ====================================================================== el bólido
def chasis(p):
    E = []; a = E.append
    a(p((-9.2, 1.2, -18), (9.2, 1.9, -12), '#carbono')); a(p((-12.6, 1.2, -12), (12.6, 1.9, 12), '#carbono')); a(p((-6, 1.2, 12), (6, 1.9, 22), '#carbono'))
    a(p((-6, 1.9, -6), (6, 4, 9.5), '#tinte')); a(p((-5, 1.9, 9.5), (5, 9.9, 14), '#tinte')); a(p((-4.4, 1.9, 14), (4.4, 9.3, 22), '#tinte'))
    a(p((-4.6, 4, -5), (4.6, 4.4, 9.5), '#cuero')); a(p((-4.4, 4.4, -5.6), (4.4, 11.4, -4.4), '#cuero')); a(p((-4.6, 7.4, 8.4), (4.6, 9.9, 9.5), '#osc')); a(p((-2.2, 7.9, 8.2), (2.2, 9.6, 8.5), '#cian', brillo='todo'))
    a(p((-3.4, 9.9, 9.6), (3.4, 10.5, 13), '#blanco')); a(p((-2.8, 9.3, 15.4), (2.8, 9.36, 21), '#osc', up=fc('#dorsal', **ENT)))
    for s in (1, -1):
        def q(f, t, tex, **k):
            f, t = (f if s > 0 else (-t[0], f[1], f[2])), (t if s > 0 else (-f[0], t[1], t[2])); E.append(p(f, t, tex, **k))
        q((4.6, 4, -6), (6, 10.2, 9.5), '#tinte'); q((3.2, 10.2, -6.4), (6, 12.6, -0.6), '#cuero')
        # los pontones, con su toma de aire delante y las branquias encima
        q((6, 1.9, -10), (12, 8, 4.6), '#tinte'); q((6, 8, -9), (10.8, 8.9, 3), '#tinte'); q((6.6, 3, 4.6), (11.6, 7.2, 4.7), '#rejilla'); q((6, 7.4, 4.6), (12, 8, 6.2), '#blanco'); q((12, 4, -9.4), (12.1, 6.2, 4), '#blanco')
        q((6.8, 8.9, -7), (10, 9.05, -1.6), '#rejilla'); q((12, 1.9, -8), (12.6, 2.9, 11), '#oro'); q((4.4, 1.9, -15), (8.8, 6.9, -10), '#tinte'); q((2.6, 1.9, -21), (5.6, 5.8, -15), '#tinte')
        q((7.2, 11, 7), (10.2, 12.6, 7.8), '#blanco', north='#cristal'); q((5.6, 10, 7.2), (7.4, 11.2, 7.6), '#graf')
        # la suspensión
        for x0, y, z in ((4.2, 4.2, 18.8), (4.2, 7.4, 20.8), (4.2, 4.2, 23), (2.4, 4.4, -17), (2.4, 7.2, -18.4), (2.4, 4.4, -21.6)):
            q((x0, y, z), (10.8, y + 0.6, z + 0.8), '#carbono')
        q((2.4, 5.2, -19.6), (10.9, 6.4, -18.4), '#acero'); q((1.3, 6.7, -23.8), (3.1, 8.5, -21), '#acero', north='#osc')
        # el halo: las patas de atrás, los lados y las dos esquinas de delante
        q((5, 10.2, -4.4), (6, 14.6, -3.4), '#acero'); q((5, 13.6, -4.4), (6, 14.6, 6.4), '#acero'); a(p((3 * s - 0.1 if s > 0 else -6.6, 13.6, 8.6), (6.6 if s > 0 else -2.9, 14.6, 9.6), '#acero', rot=('y', 45 * s, (3 * s, 14, 9.1))))
    a(p((-3.1, 13.6, 8.6), (3.1, 14.6, 9.6), '#acero')); a(p((-0.5, 9.8, 8.8), (0.5, 14, 9.6), '#acero'))
    # la tapa del motor, la toma de aire y la aleta
    a(p((-4.2, 4, -16), (4.2, 9.6, -5.6), '#tinte')); a(p((-2.5, 9.6, -16), (2.5, 15.4, -7.8), '#tinte')); a(p((-2, 12.4, -7.8), (2, 15, -7.7), '#rejilla')); a(p((-2.9, 15.4, -9.4), (2.9, 16.2, -7.2), '#blanco')); a(p((-1.4, 16.2, -9), (1.4, 17.2, -8), '#oro'))
    a(p((-0.35, 9.6, -22), (0.35, 13.6, -16), '#blanco')); a(p((-2.8, 1.9, -22), (2.8, 8.4, -16), '#tinte'))
    e = p((-2.54, 9.9, -14.6), (2.54, 15.1, -9.4), '#osc', east=fc('#dorsal', **ENT), west=fc('#dorsal', **ENT)); e['faces'] = {k: e['faces'][k] for k in ('east', 'west')}; a(e)
    return tenir(E)


def morro(p):
    E = []; a = E.append
    a(p((-3.9, 3.4, 0), (3.9, 9, 7), '#tinte')); a(p((-3.1, 3, 7), (3.1, 7.7, 13), '#tinte')); a(p((-2.4, 2.8, 13), (2.4, 6.2, 18), '#tinte')); a(p((-1.8, 2.8, 18), (1.8, 5, 19.8), '#blanco'))
    # las rampas que juntan un escalón con otro
    a(p((-3.09, 8, 6.6), (3.09, 9, 10.4), '#tinte', rot=('x', 22.5, (0, 9, 7)))); a(p((-2.39, 6.7, 12.6), (2.39, 7.7, 17), '#tinte', rot=('x', 22.5, (0, 7.7, 13)))); a(p((-1.79, 5.2, 17.6), (1.79, 6.2, 20.6), '#blanco', rot=('x', 22.5, (0, 6.2, 18)))); a(p((-0.8, 9, 0), (0.8, 9.2, 6.8), '#blanco'))
    a(p((-14.6, 1.4, 14.4), (14.6, 2, 20.4), '#carbono'))
    for s in (1, -1):
        def q(f, t, tex, **k):
            f, t = (f if s > 0 else (-t[0], f[1], f[2])), (t if s > 0 else (-f[0], t[1], t[2])); E.append(p(f, t, tex, **k))
        q((2.6, 2.6, 13), (14.6, 3.2, 16.8), '#tinte', rot=('x', 22.5, (0, 3, 15))); q((3.6, 4.1, 11), (14.6, 4.6, 13.8), '#blanco', rot=('x', 22.5, (0, 4.4, 12.4)))
        q((14.6, 1.1, 10.4), (15.2, 5.8, 20.8), '#tinte'); q((15.2, 3, 11), (15.3, 4.4, 20), '#oro'); q((1.4, 2, 14.4), (2, 3.4, 18), '#carbono')
    return tenir(E)


def aleron(p):
    E = []; a = E.append
    a(p((-9.4, 15.4, -6.6), (9.4, 16.3, -2), '#tinte', rot=('x', -22.5, (0, 15.8, -4)))); a(p((-9.4, 17.8, -8.4), (9.4, 18.5, -5.2), '#blanco', rot=('x', -45, (0, 18, -6.8)))); a(p((-9.4, 8.4, -5.4), (9.4, 9, -2.8), '#carbono'))
    a(p((-1.6, 4.6, -7), (1.6, 7.4, 0), '#carbono')); a(p((-1.1, 5.2, -7.7), (1.1, 7.2, -7), '#rojo', brillo='todo'))
    for s in (1, -1):
        def q(f, t, tex, **k):
            f, t = (f if s > 0 else (-t[0], f[1], f[2])), (t if s > 0 else (-f[0], t[1], t[2])); E.append(p(f, t, tex, **k))
        q((9.4, 7.4, -9), (10, 19.4, -0.6), '#tinte'); q((10, 11, -8.6), (10.1, 17, -1), '#blanco'); q((1.4, 7, -4.4), (2, 15.6, -2.4), '#carbono')
        for x in (3, 5.6, 8.2):
            q((x, 1.2, -6), (x + 0.5, 4.2, 1), '#carbono')
    a(p((-9.2, 3.6, -5), (9.2, 4.2, 2), '#carbono', rot=('x', 22.5, (0, 3.9, 2)))); return tenir(E)


def rueda(p):
    """Con el eje en el origen, a lo largo de x; +x es la cara de fuera."""
    E = oct_x(p, 5.8, -2.5, 2.5, '#goma'); cara = lambda x0, x1: p((x0, -5.8, -5.8), (x1, 5.8, 5.8), '#goma', east=fc('#llanta', **ENT), west=fc('#llanta', **ENT))
    for x0, x1, k in ((2.52, 2.62, 'east'), (-2.62, -2.52, 'west')):
        e = cara(x0, x1); e['faces'] = {k: e['faces'][k]}; E.append(e)
    return E + [p((2.6, -0.9, -0.9), (3.2, 0.9, 0.9), '#rojo'), p((2.6, -0.9, -0.9), (3.2, 0.9, 0.9), '#rojo', rot=('x', 45, (0, 0, 0)))]


def casco(p):
    E = [p((-4.3, 0.6, -4.3), (4.3, 8.4, 4.3), '#tinte'), p((-3.4, 8.4, -3.4), (3.4, 9.1, 3.4), '#tinte'), p((-1, 9.1, -4), (1, 9.4, 3.6), '#blanco'), p((-1, 1.4, -4.7), (1, 9.1, -4.3), '#blanco'), p((-3.6, 0, -3.8), (3.6, 0.6, 3.8), '#osc'), p((-4.6, 3.6, 0.6), (4.6, 6.8, 4.7), '#visera'), p((-3, 0.8, 4.3), (3, 3, 5), '#tinte')]
    return tenir(E)


def build_bolido():
    modelo('bolido_chasis', chasis(sv)); modelo('bolido_morro', morro(sv)); modelo('bolido_aleron', aleron(sv)); modelo('bolido_rueda', rueda(sv)); modelo('bolido_casco', casco(sv))
    g = 0.42; z = -2.4                                           # el objeto: el coche entero en pequeño
    E = chasis(mueve(0, 2, z, g)) + morro(mueve(0, 2, z + 22 * g, g)) + aleron(mueve(0, 2, z - 22 * g, g))
    for x, zz in ((12.6, 21.5), (-12.6, 21.5), (12.6, -19), (-12.6, -19)):
        E += rueda(mueve(x * g, 2 + 5.8 * g, z + zz * g, g if x > 0 else g))
    d = {'gui': {'rotation': [28, 40, 0], 'translation': [0, 1, 0], 'scale': [0.62] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.4] * 3}, 'fixed': {'rotation': [0, 90, 0], 'translation': [0, 2, 0], 'scale': [0.6] * 3},
         'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.4] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.45] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.45] * 3}}
    modelo('bolido_objeto', E, display=d); objeto('bolido', {'parent': N + 'bolido_objeto'})


# ====================================================================== el arco de meta y el taller
def build_meta():
    activa('torre_meta', lambda v: mandos(v, 'meta', 'verde')); modelo('torre_meta_objeto', mandos(True, 'meta', 'verde'), display=UNO); objeto('torre_meta', {'parent': N + 'torre_meta_objeto'})
    # el pilar: dos bloques de celosía por detrás del puesto de mando, con una tira de luz y el lateral a cuadros
    E = []; a = E.append
    for s in (-1, 1):
        a(sv((12 * s - 1.4, 0, -9.4), (12 * s + 1.4, 32, -6.6), '#acero')); a(sv((12 * s - 0.5, 0, -6.6), (12 * s + 0.5, 32, -6.4), '#cian', brillo='todo')); a(sv((13.4 * s - 0.1, 0, -9), (13.4 * s + 0.1, 32, -7), '#cuadros'))
    for i, y in enumerate((0, 10.66, 21.33)):
        a(sv((-10.6, y, -8.8), (10.6, y + 1.2, -7.2), '#acero')); a(sv((-12.4, y + 5.4, -8.5), (12.4, y + 6.5, -7.5), '#osc', rot=('z', 22.5 if i % 2 else -22.5, (0, y + 5.95, -8))))
    modelo('meta_pilar', E)
    E = []; a = E.append                                         # un bloque de viga
    for x in (-12, 12):
        for y in (0, 13):
            a(sv((x - 1, y, -8), (x + 1, y + 2, 8), '#acero'))
        a(sv((x - 0.8, 2, -8), (x + 0.8, 13, -6.8), '#acero')); a(sv((x - 0.5, -0.6, -0.6), (x + 0.5, 15.8, 0.6), '#osc', rot=('x', 45, (x, 7.5, 0)))); a(sv((x - 0.9 if x > 0 else x - 1.1, 0.5, -8), (x + 1.1 if x > 0 else x + 0.9, 1.5, 8), '#cian', brillo='todo'))
    a(sv((-11, 0.4, -8), (11, 1.4, -6.8), '#acero')); a(sv((-11, 13.4, -8), (11, 14.4, -6.8), '#acero')); a(sv((-11, 1.4, -6.8), (11, 1.8, 8), '#rejilla')); modelo('meta_viga', E)
    modelo('meta_pantalla', [sv((-8, 0.6, -0.7), (8, 16, 1.6), '#osc'), sv((-8, 1, 1.6), (8, 15.6, 1.9), '#osc', south=fc('#led', **ENT)), sv((-8, 15.6, -0.7), (8, 16.6, 2.2), '#oro'), sv((-8, 0, -0.7), (8, 1, 2.2), '#oro')])
    for v in (False, True):
        cara = sv((-3.9, 0.6, 2.7), (3.9, 8.4, 2.8), '#osc', south=fc('#foco' if v else '#foco_no', **ENT, glow=v)); cara['faces'] = {'south': cara['faces']['south']}
        modelo('meta_foco' + ('_si' if v else ''), [sv((-4.3, 0.2, -2), (4.3, 9, 2.6), '#osc'), cara, sv((-4.6, 8.8, -2), (4.6, 9.6, 5.6), '#graf'), sv((-4.6, 5, 2.6), (-4.2, 8.8, 4.6), '#graf'), sv((4.2, 5, 2.6), (4.6, 8.8, 4.6), '#graf'), sv((-0.8, 9.6, -0.8), (0.8, 10.4, 0.8), '#acero')])


def build_taller():
    def banco(v):
        E = []; a = E.append
        a(sv((-8, 0, -7), (8, 1.4, 7), '#osc')); a(sv((-7.4, 1.4, -6.4), (7.4, 11, 6.4), '#lisa', south=fc('#cajones', **ENT), north=fc('#cajones', **ENT), east='#rayas', west='#rayas')); E.extend(marco(sv, (-7.7, 1, -6.7), (7.7, 11.2, 6.7), 1, '#oro')); a(sv((-8, 11, -7), (8, 12.2, 7), '#osc', up='#antides'))
        for x in (-4.8, 4.8):
            E.extend(oct_y(sv, 3.2, 12.2, 15.5, '#osc', (x, 0))); a(sv((x - 1, 13, 2.9), (x + 1, 14.4, 3.3), '#ambar' if v else '#ambar_no', brillo='todo' if v else ()))
        a(sv((-1.4, 12.2, -6), (1.4, 13, -4), '#osc')); a(sv((-4, 13, -5.6), (4, 19, -4.8), '#osc', south=fc('#pant_taller' if v else '#pant_taller_no', **ENT, glow=v)))
        a(sv((-6.8, 12.2, 4.2), (-1.8, 12.7, 5), '#acero', rot=('y', 22.5, (-4, 12, 4.6)))); a(sv((2, 12.2, 4.4), (6, 13.2, 5.4), '#rojo_no')); return E
    activa('taller_carreras', banco)
    # los brazos: el tramo va de -14 a 14, con el centro en el origen
    hombro = oct_y(sv, 3.3, -4, -1.8, '#osc') + [sv((x0, -1.8, -2.2), (x1, 2.6, 2.2), '#naranja') for x0, x1 in ((-3, -2), (2, 3))] + oct_x(sv, 1.4, -3.4, 3.4, '#acero')
    def tramo(r0, r1, w, h):
        E = oct_x(sv, r0, -1.9, 1.9, '#osc', (0, -14)) + oct_x(sv, r1, -1.7, 1.7, '#osc', (0, 14))
        return E + [sv((-w, -h, -12.6), (w, h, 12.6), '#naranja'), sv((-w - 0.1, -h - 0.1, -3), (w + 0.1, h + 0.1, 1), '#peligro'), sv((-0.7, h, -10), (0.7, h + 1.3, 2), '#acero'), sv((-0.4, h + 0.3, 2), (0.4, h + 1, 11), '#plata'), sv((w, -0.5, -12), (w + 0.6, 0.5, 12), '#goma')]
    br, an = tramo(2.8, 2.4, 1.6, 1.8), tramo(2.4, 1.6, 1.2, 1.3)
    pinza = [sv((-1.6, -1.6, 0), (1.6, 1.6, 1.8), '#osc'), sv((-1.6, -1.6, 0.2), (1.6, 1.6, 1.6), '#acero', rot=('z', 45, (0, 0, 0))), sv((-0.8, -0.8, 1.8), (0.8, 0.8, 4.4), '#plata'), sv((-0.4, -0.4, 4.4), (0.4, 0.4, 5), '#cian', brillo='todo')] + [sv((x - 0.35, -0.6, 1.6), (x + 0.35, 0.6, 4.6), '#naranja') for x in (-1.8, 1.8)]
    for n, e in (('hombro', hombro), ('brazo', br), ('antebrazo', an), ('pinza', pinza)):
        modelo('taller_' + n, e)
    # en la mano se ve con los brazos doblados
    E = banco(True)
    for x in (-4.8, 4.8):
        E += [sv((x - 2.6, 15.5, -2), (x + 2.6, 19, 2), '#naranja'), sv((x - 1.4, 18, -1.6), (x + 1.4, 28, 1.6), '#naranja', rot=('x', 22.5, (x, 18, 0))), sv((x - 1.2, 25.6, 3), (x + 1.2, 28.2, 13), '#naranja', rot=('x', 22.5, (x, 27, 4))), sv((x - 1.4, 21.6, 12.4), (x + 1.4, 24.4, 14.6), '#osc')]
    modelo('taller_carreras_objeto', E, display={**UNO, 'gui': {'rotation': [28, 40, 0], 'translation': [0, -2.5, 0], 'scale': [0.46] * 3}}); objeto('taller_carreras', {'parent': N + 'taller_carreras_objeto'})


# ====================================================================== la pista, las barreras y las copas
def cubo(n, arriba, lados):
    json.dump({'parent': 'minecraft:block/cube', 'textures': {'particle': N + lados, 'up': N + arriba, **{k: N + lados for k in ('down', 'north', 'south', 'east', 'west')}}}, open(f'{px.OUT}/models/block/{n}.json', 'w'))
    objeto(n, {'parent': N + n})


def build_pista():
    for n in ('asfalto', 'piano', 'linea_meta'):
        cubo(n, n, 'asfalto'); estado(n, {'variants': {'': B(n) if n != 'asfalto' else [B(n), B(n, y=90), B(n, y=180), B(n, y=270)]}})
    cubo('asfalto_parrilla', 'asfalto_parrilla', 'asfalto'); estado('asfalto_parrilla', {'variants': {'': B('asfalto_parrilla')}})
    E = []
    for i, (x, z) in enumerate(((-4, -4), (4, -4), (-4, 4), (4, 4))):
        for j in range(3):
            E += oct_y(sv, 3.8, j * 5.3 + 0.1, j * 5.3 + 5, '#goma_r' if j == 1 and i in (0, 3) else '#goma_b' if j == 1 else '#goma', (x, z))
        E.append(sv((x - 2, 15.6, z - 2), (x + 2, 15.7, z + 2), '#graf'))
    modelo('barrera_neumaticos', E); estado('barrera_neumaticos', {'variants': {'': B('barrera_neumaticos')}}); objeto('barrera_neumaticos', {'parent': N + 'barrera_neumaticos'})
    for i in range(4):
        q = f'#anuncio_{i}'; modelo(f'valla_anuncios_{i}', [sv((-8, 0, -2), (8, 1, 2), '#osc'), sv((-8, 1, -0.9), (8, 14.6, 0.9), '#osc', south=fc(q, **ENT), north=fc(q, **ENT)), sv((-8, 14.6, -1.2), (8, 15.6, 1.2), '#acero'), sv((-8, 1, -1.4), (-7.4, 14.6, 1.4), '#acero'), sv((7.4, 1, -1.4), (8, 14.6, 1.4), '#acero')], display=UNO)
    estado('valla_anuncios', {'variants': {f'facing={f}': [B(f'valla_anuncios_{i}', y=g) for i in range(4)] for f, g in GIRO.items()}}); objeto('valla_anuncios', {'parent': N + 'valla_anuncios_0'})
    for n, m in (('oro', '#oro'), ('plata', '#plata'), ('bronce', '#bronce')):
        E = [sv((-4, 0, -4), (4, 1, 4), '#marmol'), sv((-3.4, 1, -3.4), (3.4, 3, 3.4), '#marmol'), sv((-2, 1.3, 3.4), (2, 2.7, 3.55), m)]
        for r, y0, y1 in ((1.8, 3, 3.7), (0.9, 3.7, 6), (1.7, 6, 6.8), (2.9, 6.8, 8.2), (3.7, 8.2, 13), (4.1, 13, 13.8)):
            E += oct_y(sv, r, y0, y1, m)
        E += oct_y(sv, 3.3, 13.75, 13.85, '#graf')
        for s in (-1, 1):
            for (x0, y0), (x1, y1) in (((3.6, 11.4), (6.6, 12.2)), ((5.8, 9), (6.6, 11.4)), ((3, 8.2), (6.6, 9))):
                E.append(sv((x0 if s > 0 else -x1, y0, -0.5), (x1 if s > 0 else -x0, y1, 0.5), m))
        e = sv((-2, 8.6, 3.8), (2, 12.6, 3.9), '#estrella'); e['faces'] = {'south': e['faces']['south']}
        if n != 'oro':
            E.append(e)
        else:
            e['faces']['south']['texture'] = '#rojo'; E.append(sv((-1.3, 9.3, 3.7), (1.3, 11.9, 3.95), '#rojo', brillo='todo'))
        modelo('copa_' + n, E, display={**UNO, 'gui': {'rotation': [22, 20, 0], 'translation': [0, 1, 0], 'scale': [0.95] * 3}}); estado('copa_' + n, {'variants': {f'facing={f}': B('copa_' + n, y=g) for f, g in GIRO.items()}}); objeto('copa_' + n, {'parent': N + 'copa_' + n})


# ====================================================================== verlo
def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1500), (92, 116, 136, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    r = rueda
    coche = [(N + 'bolido_chasis', 0, 0), (N + 'bolido_morro', 0, 0), (N + 'bolido_aleron', 0, 0)]
    for i, (n, e, cy, yw, pi) in enumerate((('bolido_objeto', 24, 7, 325, 20), ('bolido_objeto', 24, 7, 150, 24), ('bolido_objeto', 24, 7, 270, 6))):
        pon([(N + n, 0, 0)], i * 573, 0, 573, yaw=yw, pitch=pi, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('bolido_chasis', 9, 9, 325), ('bolido_morro', 9, 4, 325), ('bolido_aleron', 9, 10, 150), ('bolido_rueda', 18, 0, 320), ('bolido_casco', 22, 5, 330))):
        pon([(N + n, 0, 0)], i * 344, 500, 344, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('torre_meta_objeto', 9, 9, 335), ('meta_pilar', 5.6, 16, 340), ('meta_viga', 7, 7, 330), ('meta_pantalla', 9, 8, 335), ('meta_foco', 14, 5, 335), ('meta_foco_si', 14, 5, 335), ('taller_carreras_objeto', 7, 14, 335), ('taller_brazo', 6, 0, 290))):
        pon([(N + n, 0, 0)], i * 215, 850, 215, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('barrera_neumaticos', 9, 8, 335), ('valla_anuncios_0', 9, 8, 335), ('valla_anuncios_1', 9, 8, 335), ('valla_anuncios_2', 9, 8, 335), ('valla_anuncios_3', 9, 8, 335), ('copa_oro', 12, 8, 335), ('copa_plata', 12, 8, 335), ('copa_bronce', 12, 8, 335))):
        pon([(N + n, 0, 0)], i * 215, 1065, 215, yaw=yw, pitch=20, scale=e, centro=(8, cy, 8))
    for i, (n, e, cy, yw) in enumerate((('asfalto', 9, 8, 335), ('piano', 9, 8, 335), ('linea_meta', 9, 8, 335), ('asfalto_parrilla', 9, 8, 335), ('taller_antebrazo', 6, 0, 290), ('taller_pinza', 22, 0, 330), ('taller_hombro', 16, 0, 330))):
        pon([(N + n, 0, 0)], i * 215, 1280, 215, yaw=yw, pitch=24, scale=e, centro=(8, cy, 8))
    im.convert('RGB').save(salida)


def build():
    texturas(); build_bolido(); build_meta(); build_taller(); build_pista()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

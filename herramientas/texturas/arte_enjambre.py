"""Las texturas y los modelos de Voltaje: Enjambre: piezas de metal, la cápsula, la aleación viva, los objetos y los dibujos de las pantallas.
    python3 arte_enjambre.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

import px
import arte_planeta as ap

px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'enjambre', 'src', 'main', 'resources', 'assets', 'voltaje_enjambre'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'textures/luz', 'textures/particle', 'textures/gui/icono', 'models/block', 'models/item', 'blockstates', 'particles'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from arte_planeta import ENT, bv, estado, modelo, objeto, oct_y, sv, tira
from geo import fc
from px import R, Tex, h2, ramp, save

N = ap.N = 'voltaje_enjambre:block/'
B = ap.B
ACERO = ramp('#1d2228', '#2c333b', '#3f4953', '#56626e', '#707d8a', '#8f9ca8', '#b2bdc7', '#d6dee4')
GRAF = ramp('#090b0e', '#11151a', '#1a2027', '#252d36', '#323c47', '#43505d', '#586777', '#718294')
LUZ = ramp('#06323c', '#0a5a6a', '#12889c', '#22b8cc', '#4ce0f0', '#98f6ff', '#e6feff')
SANGRE = ramp('#120708', '#1e0c0e', '#2e1416', '#452022', '#5e2e2e', '#7c4240', '#9c5c56', '#c08478')
FUEGO = ramp('#3c0806', '#6e120c', '#a82014', '#dc3820', '#ff5c38', '#ff9a68', '#ffe4cc')
T = ap.T
T.clear()


def pon(n, t):
    T[n] = 'en_' + n; save(t, 'en_' + n)


def mueve_(fs, n, tiempo, inter=False):
    T[n] = 'en_' + n; tira(fs, 'en_' + n, tiempo, inter)


def tenir(E):
    for e in E:
        for k in e['faces'].values():
            k['tintindex'] = 0
    return E


def brilla(tex):
    return fc(tex, **ENT, glow=True)


# ====================================================================== las piezas del cuerpo
def celula(n, r, base, luz=False):
    """Una ficha de 16x16: la cara de una nanite, lisa y con las esquinas comidas, para que de lejos brille y de cerca se vea su lente."""
    t = Tex(); h = len(r) - 1; k = lambda v: R(r, max(0, min(h, v)))
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5), (abs(x - 7.5) + abs(y - 7.5)) * 0.72)
            if luz:
                t.px(x, y, k(h - 0.3 * max(0, d - 2.5)))
                continue
            # un bulto: claro por arriba a la izquierda y oscuro por abajo a la derecha, con el borde hundido
            v = base + 0.095 * (15 - x - y) + (h2(x // 2, y // 2, n) - 0.5) * 0.35
            if d > 7.3:
                v = base - 2.7
            elif d > 6.2:
                v += 1.1 if x + y < 15 else -1.3
            t.px(x, y, k(v))
    if luz:
        t.border(0, 0, 15, 15, k(h - 3.0), k(h - 3.4))
        return t
    d, osc, cla = n % 8, k(base - 1.7), k(base + 1.7)
    if d in (0, 4):
        # la lente
        for y in range(4, 12):
            for x in range(4, 12):
                q = math.hypot(x - 7.5, y - 7.5)
                if q < 3.4:
                    t.px(x, y, k(base - 1.9 + 0.5 * (q < 2) + (1.9 if x + y < 14 and 1 < q < 2.4 else 0)))
    elif d in (1, 5):
        # la junta entre las dos mitades
        t.hline(2, 13, 9, osc); t.hline(2, 13, 10, cla)
    elif d == 2:
        t.vline(5, 2, 13, osc); t.vline(6, 2, 13, cla)
    elif d == 6:
        t.vline(10, 2, 13, osc); t.vline(11, 2, 13, cla); t.px(5, 5, cla); t.px(5, 10, osc)
    return t


def escamas(w, h, semilla):
    """La piel: nanites encajadas como escamas en rombo, de 8x8 puntos, cada una con su brillo. Se repite cada 64."""
    a = np.zeros((h, w)); rng = np.random.default_rng(semilla); tono = rng.random((8, 8, 2))
    for y in range(h):
        for x in range(w):
            # de las dos rejillas de rombos, la que toque
            mejor = None
            for g in (0, 1):
                fx, fy = (x + 4 * g) / 8, (y + 4 * g) / 8; cx, cy = int(fx), int(fy); dx, dy = (fx - cx) * 8 - 3.5, (fy - cy) * 8 - 3.5; d = abs(dx) + abs(dy)
                if mejor is None or d < mejor[0]:
                    mejor = (d, dx, dy, tono[cy % 8, cx % 8, g])
            d, dx, dy, q = mejor
            v = 150 + 40 * (q - 0.5) - 7 * dy - 3.5 * dx
            if d > 3:
                v = v - 46 if dy > 0 or dx > 0 and dy == 0 else v + 10
            if q > 0.95 and d < 2:
                v += 50
            a[y, x] = v
    return a


def placa(semilla, dibujo):
    """Una chapa de la armadura: lisa y con bisel; por abajo se deshace en las nanites de las que está hecha."""
    n = 32; a = np.zeros((n, n)); e = escamas(n + 4, n + 4, semilla)
    for y in range(n):
        for x in range(n):
            d = min(x, y, n - 1 - x, n - 1 - y); v = 196 - 2.1 * y + 16 * math.exp(-((x + 0.6 * y - 17) / 4.5) ** 2) + (h2(x, y, semilla) - 0.5) * 7
            # las que se van soltando por el borde de abajo
            suelta = max(0, (y - 20 - 6 * h2(x // 4, semilla, 2)) / 8)
            v = v * (1 - 0.7 * min(1, suelta)) + (e[y, x] - 26) * 0.7 * min(1, suelta)
            if d == 0:
                v = 250 if y == 0 or x == 0 and y < 22 else 70
            elif d == 1:
                v += 26 if y == 1 or x == 1 else -30
            a[y, x] = v
    # una sola línea que sigue el borde, distinta en cada una
    for i in range(5, 27):
        if dibujo == 0 and 7 < i < 24:
            a[6, i] = 104; a[7, i] = 228
        elif dibujo == 1 and i < 20:
            a[i, 6] = a[i, 25] = 92; a[i, 7] = a[i, 24] = 222
    return a


def garra_():
    """El metal liso de las cuchillas: un brillo a lo largo."""
    n = 32; y, x = np.mgrid[0:n, 0:n]; d = np.abs(x - 15.5) / 15.5
    a = 196 - 92 * d + 50 * np.exp(-((x - 11) / 2.2) ** 2) - 0.6 * y
    return a + 9 * np.sin(y * 1.1)


def cubierta(que):
    """Las pieles que no son de metal: roca, cristal, baba y madera."""
    n = 32; a = np.zeros((n, n)); rng = np.random.default_rng(9 + que); p = rng.random((11 if que == 0 else 9, 2)) * n
    for y in range(n):
        for x in range(n):
            if que in (0, 1):
                d = sorted((math.hypot(min(abs(x - a_), n - abs(x - a_)), min(abs(y - b_), n - abs(y - b_))), i) for i, (a_, b_) in enumerate(p))
                borde = d[1][0] - d[0][0]; t = h2(d[0][1], 3, que)
                if que == 0:
                    v = 66 if borde < 1.1 else 214 if borde < 2.1 and (x + y) % 3 else 140 + 46 * t + 22 * (h2(x, y, 5) - 0.5)
                else:
                    v = 250 if borde < 0.9 else 126 + 100 * t + 1.5 * ((x * 2 - y) % 11)
            elif que == 2:
                v = 176 + 40 * math.sin(x * 0.39 + 2 * math.sin(y * 0.196)) * math.cos(y * 0.39) + (52 if (x * 5 + y * 3) % 47 < 2 else 0)
            else:
                v = 150 + 46 * math.sin((x + 1.6 * math.sin(y * 0.39)) * 1.178) + 22 * (h2(x, y // 4, 8) - 0.5)
            a[y, x] = v
    return a


def celulas():
    """Arriba, las fichas sueltas (ocho por fila: metal, claro y luz). Abajo, lo del cuerpo: piel, chapas, filos, cubiertas y luces."""
    im = Image.new('RGBA', (128, 256))
    claro = ramp('#5c5c5c', '#787878', '#949494', '#aeaeae', '#c6c6c6', '#dcdcdc', '#f0f0f0', '#ffffff')
    for i in range(8):
        im.paste(celula(i, ACERO, 3.9).img(), (i * 16, 0)); im.paste(celula(i + 8, claro, 5.2).img(), (i * 16, 16)); im.paste(celula(i + 16, claro, 6, True).img(), (i * 16, 32))

    def gris(a, x, y, r=0.97, g=0.985):
        v = np.clip(a, 0, 255); im.paste(Image.fromarray(np.dstack((v * r, v * g, v, np.full_like(v, 255))).astype(np.uint8), 'RGBA'), (x, y))
    gris(escamas(64, 64, 3), 0, 128, 0.8, 0.9)
    for i in range(3):
        gris(placa(20 + i, i), 64 + i % 2 * 32, 128 + i // 2 * 32, 0.86, 0.93)
    gris(garra_(), 96, 160, 0.88, 0.94)
    for i in range(4):
        gris(cubierta(i), i * 32, 192)
    y, x = np.mgrid[0:32, 0:32]; d = np.maximum(np.abs(x - 15.5), np.abs(y - 15.5)) / 15.5
    gris(255 - 70 * d ** 2, 0, 224)
    gris(255 - 150 * (np.abs(x - 15.5) / 15.5) ** 1.5, 32, 224)
    gris(255 - 60 * np.hypot((x - 15.5) / 15.5, (y - 15.5) / 15.5), 64, 224)
    im.save(os.path.join(px.OUT, 'textures/entity/celulas.png'))


def disfraces():
    """Lo que cubre a las criaturas copiadas: las chapas (medio transparentes) y las juntas encendidas. Se repiten cada 64."""
    w, n = 64, 16; de = -np.ones((n, n), int); fichas = []; ch = np.zeros((w, w, 4), np.uint8); ju = np.zeros((w, w, 4), np.uint8)
    for y in range(n):
        for x in range(n):
            if de[y, x] >= 0:
                continue
            for a, b in ((2, 2), (2, 1), (1, 2), (1, 1)) if h2(x, y, 371) > 0.55 else ((1, 2), (2, 1), (1, 1)) if h2(x, y, 374) > 0.5 else ((2, 1), (1, 1)):
                if x + a <= n and y + b <= n and (de[y:y + b, x:x + a] < 0).all():
                    de[y:y + b, x:x + a] = len(fichas); fichas.append((x * 4, y * 4, a * 4, b * 4)); break
    for i, (x0, y0, a, b) in enumerate(fichas):
        k0 = 140 + 75 * h2(i, 3, 372); raya = h2(i, 4, 372)
        for y in range(b):
            for x in range(a):
                X, Y = x0 + x, y0 + y
                if x == a - 1 or y == b - 1:
                    ch[Y, X] = (30, 34, 40, 215)
                    v = h2(i, 9 if x == a - 1 else 10, 5)
                    if v > 0.5:
                        v = 255 if v > 0.68 else 120; ju[Y, X] = (v, v, v, 255)
                    continue
                k = k0 - 4 * (x + y) + (h2(X, Y, 373) - 0.5) * 12 + (36 if x == 0 or y == 0 else 0) - (34 if x == a - 2 or y == b - 2 else 0)
                if a * b > 30 and (raya < 0.3 and y in (2, 4) and 1 < x < a - 2 or 0.3 <= raya < 0.6 and 2 <= x <= 4 and 2 <= y <= 4 or raya >= 0.8 and x == y):
                    k -= 64
                k = max(40, min(250, k)); ch[Y, X] = (int(k * 0.97), int(k), int(min(255, k * 1.04)), 168)
    os.makedirs(os.path.join(px.OUT, 'textures/entity'), exist_ok=True)
    Image.fromarray(ch, 'RGBA').save(os.path.join(px.OUT, 'textures/entity/chapa.png')); Image.fromarray(ju, 'RGBA').save(os.path.join(px.OUT, 'textures/entity/juntas.png'))


# ====================================================================== bloques

# ====================================================================== el muro y la puerta vivos
ESCAMAS = [(8 * i + 4 * (j % 2) + 1.5 * (h2(i, j, 303) - 0.5), 8 * j + 4 + 1.5 * (h2(i, j, 305) - 0.5), i + 4 * j) for j in range(4) for i in range(4)]
ENCENDIDAS = {1, 2, 5, 9, 15}


def piel_muro(x, y):
    """El tono y la luz de un punto de la pared: escamas de seis lados que encajan, y una vena de luz que serpentea entre ellas. Casa por los cuatro lados."""
    v = lambda d: (d + 16) % 32 - 16
    ds = sorted((math.hypot(v(x - a), v(y - b) * 1.04), v(x - a), v(y - b), i) for a, b, i in ESCAMAS); q = ds[1][0] - ds[0][0]; _, dx, dy, i = ds[0]
    if q < 1.15:
        return 0.3, (1 if (i in ENCENDIDAS) != (ds[1][3] in ENCENDIDAS) else 0)
    k = 2.7 + 1.7 * h2(i, 1, 311) - 0.34 * (dx * 0.7 + dy) + (h2(x, y, 313) - 0.5) * 0.5
    if i % 3 == 0 and math.hypot(dx, dy) < 1.3:
        # el ojo de la nanite
        k = 0.6 if math.hypot(dx - 0.4, dy - 0.4) < 0.9 else 6.5
    return max(0, min(7, k)), 0


def muro_cara(up, down, left, right, esq=(True,) * 4):
    """Una cara de 32x32: viga de acero donde acaba la pared y piel de placas por dentro. Devuelve la base y la luz."""
    a, b = Tex(32, 32), Tex(32, 32); tl, tr, bl, br = esq
    for y in range(32):
        for x in range(32):
            k, l = piel_muro(x, y); d = min([x] * left + [31 - x] * right + [y] * up + [31 - y] * down + [99])
            for hay, cx, cy in ((not tl, x, y), (not tr, 31 - x, y), (not bl, x, 31 - y), (not br, 31 - x, 31 - y)):
                if hay:
                    d = min(d, max(cx, cy))
            if d < 5:
                # la viga: clara por fuera, oscura por dentro, con un hilo de luz
                k = (6.4, 5.2, 4.3, 3.2, 0.6)[d] + (h2(x, y, 331) - 0.5) * 0.5; l = 0
                if d == 2 and ((x % 16 in (7, 8)) if (up and y == 2 or down and y == 29) else (y % 16 in (7, 8))):
                    l = 1
            a.px(x, y, R(ACERO if d < 5 else GRAF, max(0, min(7, k + (0 if d < 5 else 0.6)))))
            if l:
                b.px(x, y, R(LUZ, 3.2 + 1.6 * h2(x // 3, y // 3, 337)))
    return a, b


def indice_ct(up, down, left, right, tl, tr, bl, br):
    """La casilla que elige Create para cada combinación de vecinos (AllCTTypes.OMNIDIRECTIONAL)."""
    x = up * 1 + down * 2
    y = left * 1 + right * 2
    b = 4 - (up + down + left + right)
    if b == 0:
        x += tr + 2 * tl; y += 2 * br + bl
    if b == 1:
        if not right and (tl or bl): y, x = 4, -1 + bl + tl * 2
        if not left and (tr or br): y, x = 5, -1 + br + tr * 2
        if not down and (tl or tr): y, x = 6, -1 + tl + tr * 2
        if not up and (bl or br): y, x = 7, -1 + bl + br * 2
    if b == 2 and ((up and left and tl) or (down and left and bl) or (up and right and tr) or (down and right and br)):
        x += 3
    return x + 8 * y


def muro():
    a, b = muro_cara(True, True, True, True); save(a, 'muro_vivo'); save(b, 'muro_vivo_luz')
    A, B_ = Tex(256, 256), Tex(256, 256)
    for n in range(256):
        up, down, left, right, tl, tr, bl, br = (bool((n >> i) & 1) for i in range(8))
        if (tl and not (up and left)) or (tr and not (up and right)) or (bl and not (down and left)) or (br and not (down and right)):
            continue
        i = indice_ct(up, down, left, right, tl, tr, bl, br); y, x = i // 8 * 32, i % 8 * 32
        # una esquina solo cuenta si hay pared a sus dos lados
        t, l = muro_cara(not up, not down, not left, not right, (tl or not (up and left), tr or not (up and right), bl or not (down and left), br or not (down and right)))
        A.a[y:y + 32, x:x + 32] = t.a; B_.a[y:y + 32, x:x + 32] = l.a
    save(A, 'muro_vivo_unido'); save(B_, 'muro_vivo_luz_unido')
    p, q = muro_cara(False, False, False, False); save(p, 'muro_brote'); save(q, 'muro_brote_luz')
    T['muro_vivo'] = 'muro_vivo'; T['muro_vivo_luz'] = 'muro_vivo_luz'; T['muro_brote'] = 'muro_brote'; T['muro_brote_luz'] = 'muro_brote_luz'
    cubo('muro_vivo', 'muro_vivo', 'muro_vivo_luz')
    for k, (cuantos, alto) in enumerate(((16, 4.5), (30, 8.5), (46, 12.5))):
        E = []
        for i in range(cuantos):
            x, z, y, l = -6.4 + 12.8 * h2(i, 1, 341), -6.4 + 12.8 * h2(i, 2, 341), alto * h2(i, 3, 341) ** 0.8, 1.3 + 1.5 * h2(i, 4, 341)
            e = sv((max(-8, x - l), max(0, y - l), max(-8, z - l)), (min(8, x + l), y + l, min(8, z + l)), brilla('#luz') if i % 5 == 4 else '#acero' if i % 2 else '#graf', rot=('y', (-22.5, 0, 22.5, 45)[i % 4], (x, 0, z)))
            E.append(e)
        modelo(f'muro_brote_{k}', E, particula='muro_brote')
    estado('muro_vivo', {'variants': {f'brote={k}': B(f'muro_brote_{k}') for k in range(3)} | {'brote=3': B('muro_vivo')}})
    # la puerta la dibuja el juego: aquí solo lo que suelta al romperse
    with open(os.path.join(px.OUT, 'models/block/puerta_viva.json'), 'w') as f:
        json.dump({'textures': {'particle': N + 'muro_brote'}}, f)
    estado('puerta_viva', {'variants': {'': B('puerta_viva')}})


PANAL = [(8 * i + 4 * (j % 2), 8 * j + 4, i + 4 * j) for j in range(4) for i in range(4)]


def membrana_cara(up, down, left, right, esq=(True,) * 4):
    """Una cara de membrana: celdas de panal por las que se ve, con las paredes encendidas, y un marco fino donde acaba."""
    a, b = Tex(32, 32), Tex(32, 32); tl, tr, bl, br = esq; v = lambda d: (d + 16) % 32 - 16
    for y in range(32):
        for x in range(32):
            ds = sorted((math.hypot(v(x + 0.5 - p), v(y + 0.5 - q) * 1.06), i) for p, q, i in PANAL); q = ds[1][0] - ds[0][0]; i = ds[0][1]
            d = min([x] * left + [31 - x] * right + [y] * up + [31 - y] * down + [99])
            for hay, cx, cy in ((not tl, x, y), (not tr, 31 - x, y), (not bl, x, 31 - y), (not br, 31 - x, 31 - y)):
                if hay:
                    d = min(d, max(cx, cy))
            if d < 3:
                a.a[y, x] = tuple(R(ACERO, (6.2, 4.6, 1.2)[d] + (h2(x, y, 351) - 0.5) * 0.6))
            elif q < 1.05:
                a.a[y, x] = (14, 60, 74, 235); k = 2.6 + 2.2 * h2(i, 3, 353); b.px(x, y, R(LUZ, k))
            else:
                # más turbia hacia la pared de la celda, con un brillo arriba
                t = min(1, ds[0][0] / 4.6); c = R(LUZ, 1.4 + 1.6 * h2(i, 1, 355) + 0.8 * t); brillo = v(x + 0.5 - PANAL[i][0]) < -0.5 and v(y + 0.5 - PANAL[i][1]) < -1.2 and t < 0.75
                a.a[y, x] = (190, 246, 255, 120) if brillo else (c[0], c[1], c[2], int(58 + 70 * t * t))
    return a, b


def membrana():
    a, b = membrana_cara(True, True, True, True); save(a, 'membrana_viva'); save(b, 'membrana_viva_luz')
    A, B_ = Tex(256, 256), Tex(256, 256)
    for n in range(256):
        up, down, left, right, tl, tr, bl, br = (bool((n >> i) & 1) for i in range(8))
        if (tl and not (up and left)) or (tr and not (up and right)) or (bl and not (down and left)) or (br and not (down and right)):
            continue
        i = indice_ct(up, down, left, right, tl, tr, bl, br); y, x = i // 8 * 32, i % 8 * 32
        t, l = membrana_cara(not up, not down, not left, not right, (tl or not (up and left), tr or not (up and right), bl or not (down and left), br or not (down and right)))
        A.a[y:y + 32, x:x + 32] = t.a; B_.a[y:y + 32, x:x + 32] = l.a
    save(A, 'membrana_viva_unida'); save(B_, 'membrana_viva_luz_unida')
    T['membrana_viva'] = 'membrana_viva'; T['membrana_viva_luz'] = 'membrana_viva_luz'
    cubo('membrana_viva', 'membrana_viva', 'membrana_viva_luz')
    for k, (cuantos, alto) in enumerate(((14, 4), (24, 8), (34, 12))):
        E = []
        for i in range(cuantos):
            x, z, y, l = -6.4 + 12.8 * h2(i, 1, 361), -6.4 + 12.8 * h2(i, 2, 361), alto * h2(i, 3, 361) ** 0.8, 0.8 + 1.1 * h2(i, 4, 361)
            E.append(sv((max(-8, x - l), max(0, y - l), max(-8, z - l)), (min(8, x + l), y + l, min(8, z + l)), brilla('#luz') if i % 3 else '#graf', rot=('y', (-22.5, 0, 22.5, 45)[i % 4], (x, 0, z))))
        modelo(f'membrana_brote_{k}', E, particula='muro_brote')
    estado('membrana_viva', {'variants': {f'brote={k}': B(f'membrana_brote_{k}') for k in range(3)} | {'brote=3': B('membrana_viva')}})
    f = os.path.join(px.OUT, 'models/block/membrana_viva.json'); m = json.load(open(f)); m['render_type'] = 'minecraft:translucent'; json.dump(m, open(f, 'w'), indent=1)


def rival():
    """Lo que dejan los de la otra colmena: su manto rojo y, del brote, solo lo que suelta al romperse (lo dibuja el juego)."""
    manto('manto_rival', SANGRE, FUEGO, '#sangre', '#luz_roja')
    json.dump({'textures': {'particle': N + 'en_costra'}}, open(os.path.join(px.OUT, 'models/block/brote_rival.json'), 'w'))
    estado('brote_rival', {'variants': {'': B('brote_rival')}})


def metal(r, base, seed, ruido=1.0, canto=True, quemado=0):
    t = Tex(); h = len(r) - 1
    for y in range(16):
        for x in range(16):
            k = base + (h2(x // 4, y, seed) - 0.5) * ruido + 0.7 * max(0, 1 - abs((x + y * 0.7) % 18 - 8) / 4) - 0.2
            k -= quemado * max(0, h2(x // 3, y // 3, seed + 7) - 0.45) * 4
            t.px(x, y, R(r, max(0, min(h, k))))
    if canto:
        t.hline(0, 15, 0, R(r, min(h, base + 1.8))); t.vline(0, 0, 15, R(r, min(h, base + 1))); t.hline(0, 15, 15, R(r, max(0, base - 1.8))); t.vline(15, 0, 15, R(r, max(0, base - 1)))
    return t


def chapa(seed):
    """La chapa de la cápsula: losas que encajan en escalón, chamuscadas."""
    t = metal(GRAF, 4, seed, 0.9, True, 0.55)
    for a, b, c in (((3, 0), (3, 6), 1), ((3, 6), (11, 6), 0), ((11, 6), (11, 15), 1)):
        for i in range(max(b[0] - a[0], b[1] - a[1]) + 1):
            x, y = (a[0], a[1] + i) if c else (a[0] + i, a[1])
            t.px(x, y, R(GRAF, 1)); t.px(min(15, x + c), min(15, y + 1 - c), R(GRAF, 6))
    for x, y in ((1, 2), (13, 2), (1, 12), (13, 13)):
        t.px(x, y, R(GRAF, 7)); t.px(x + 1, y + 1, R(GRAF, 1))
    return t


def voronoi(n, seed, w):
    return [(h2(i, 1, seed) * w, h2(i, 2, seed) * w) for i in range(n)]


def aleacion(w=32, ramp_=None, baja=0):
    """Escamas de metal que encajan, como un mosaico vivo."""
    t = Tex(w, w); P = voronoi(15, 91, w)
    for y in range(w):
        for x in range(w):
            ds = sorted((math.hypot((x - a + w / 2) % w - w / 2, (y - b + w / 2) % w - w / 2), i) for i, (a, b) in enumerate(P)); q = ds[1][0] - ds[0][0]; i = ds[0][1]
            a, b = P[i]; dx, dy = (x - a + w / 2) % w - w / 2, (y - b + w / 2) % w - w / 2
            k = 2.6 + 2.2 * h2(i, 3, 92) - 0.16 * (dx + dy) + (h2(x, y, 93) - 0.5) * 0.5
            t.px(x, y, R(ramp_ or ACERO, max(0, min(7, k - baja if q > 1.7 else 0.3))))
    return t


def vetas(fr, n=10, w=32, r=None, gordo=1.5):
    """La luz que corre entre las escamas."""
    t = Tex(w, w); P = voronoi(15, 91, w)
    for y in range(w):
        for x in range(w):
            ds = sorted(math.hypot((x - a + w / 2) % w - w / 2, (y - b + w / 2) % w - w / 2) for a, b in P); q = ds[1] - ds[0]
            if q < gordo:
                ola = 0.5 + 0.5 * math.sin(2 * math.pi * (fr / n + x / w + y / w * 2)); t.px(x, y, R(r or LUZ, max(0, min(6, 1.6 + 4 * ola - q * 1.1))))
    return t


def luz(fr, n=8, r=None):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r or LUZ, max(0, min(6, 4.3 + 1.2 * math.sin(2 * math.pi * (y / 16 - fr / n)) + 0.4 * (1 - abs(x - 7.5) / 8)))))
    return t


def dentro():
    """El hueco donde venía: costillas y tubos."""
    t = metal(GRAF, 2, 33, 0.6, False)
    for y in range(16):
        for x in range(16):
            if y % 4 == 0:
                t.px(x, y, R(GRAF, 0.4))
            elif y % 4 == 1:
                t.px(x, y, R(GRAF, 3.6))
    for x in (3, 12):
        t.vline(x, 0, 15, R(ACERO, 4)); t.vline(x + 1, 0, 15, R(ACERO, 1.6))
    return t


def vidrio():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 20; t.px(x, y, (20, 52, 62, 255) if d not in (5, 6, 7, 10) else (90, 190, 206, 255))
    t.border(0, 0, 15, 15, R(ACERO, 2), R(ACERO, 1))
    return t


def capsula():
    """El frente, por donde sale, es el norte (-z)."""
    casco, lucir, puerta = [], [], []
    def lado(r, y0, y1, g, tex, a=None, salta=True, E=casco):
        w = (r * math.tan(math.pi / 8) + 0.02) if a is None else a
        for z0, z1, eje, q in ((-r, -r + g, 'z', 0), (r - g, r, 'z', 1), (-r, -r + g, 'x', 2), (r - g, r, 'x', 3)):
            for giro in (0, 45):
                if salta and q == 0 and giro == 0:
                    continue
                f, t = ((-w, y0, z0), (w, y1, z1)) if eje == 'z' else ((z0, y0, -w), (z1, y1, w))
                E.append(sv(f, t, tex, rot=('y', giro, (0, 0, 0)) if giro else None))
    # la tobera y el suelo
    casco += oct_y(sv, 7, -8, -5, '#graf') + oct_y(sv, 10, -5, -3, '#acero') + oct_y(sv, 12, -3, 0, '#chapa')
    lucir += oct_y(sv, 5.4, -8.3, -7.9, brilla('#luz'))
    # la pared, abierta por delante
    lado(12, 0, 21, 1.4, '#chapa')
    lado(12.5, 5, 6.4, 1, '#acero'); lado(12.5, 14.6, 16, 1, '#acero')
    lado(10.7, 0, 21, 0.3, '#dentro')
    # las costillas de las esquinas
    for giro in (22.5, -22.5):
        for f, t in (((-0.9, -3.4, -13.7), (0.9, 22, -11.6)), ((-0.9, -3.4, 11.6), (0.9, 22, 13.7)), ((-13.7, -3.4, -0.9), (-11.6, 22, 0.9)), ((11.6, -3.4, -0.9), (13.7, 22, 0.9))):
            casco.append(sv(f, t, '#acero', rot=('y', giro, (0, 0, 0))))
    # el morro
    casco += oct_y(sv, 12.3, 21, 23, '#acero') + oct_y(sv, 11, 23, 25.4, '#chapa') + oct_y(sv, 8.6, 25.4, 27.6, '#chapa') + oct_y(sv, 5.6, 27.6, 29.2, '#chapa') + oct_y(sv, 2.4, 29.2, 30.6, '#acero')
    casco.append(sv((-0.4, 30.6, -0.4), (0.4, 32, 0.4), '#acero'))
    lucir += oct_y(sv, 8.9, 25.2, 25.7, brilla('#luz'))
    # el marco de la puerta
    for x in (-5.6, 4.4):
        casco.append(sv((x, 0, -12.9), (x + 1.2, 21, -11.2), '#acero'))
    casco.append(sv((-5.6, 19.6, -12.9), (5.6, 21.4, -11.2), '#acero')); casco.append(sv((-5.6, -0.6, -12.9), (5.6, 0.8, -11.2), '#acero'))
    for x in (-4.5, 4.1):
        lucir.append(sv((x, 1, -12.2), (x + 0.4, 19.4, -11.4), brilla('#luz')))
    # los tubos de luz de las caras torcidas, y los de dentro
    for f, t in (((-0.6, 7.4, -12.5), (0.6, 13.6, -11.8)), ((-0.6, 7.4, 11.8), (0.6, 13.6, 12.5)), ((-12.5, 7.4, -0.6), (-11.8, 13.6, 0.6)), ((11.8, 7.4, -0.6), (12.5, 13.6, 0.6))):
        lucir.append(sv(f, t, brilla('#luz'), rot=('y', 45, (0, 0, 0))))
    for y in (4, 9, 14):
        lucir.append(sv((-3.4, y, 10), (3.4, y + 0.8, 10.45), brilla('#luz')))
    # cuatro aletas
    for f, t in (((-0.7, -7, -15.4), (0.7, 4, -12)), ((-0.7, -7, 12), (0.7, 4, 15.4)), ((-15.4, -7, -0.7), (-12, 4, 0.7)), ((12, -7, -0.7), (15.4, 4, 0.7))):
        casco.append(sv(f, t, '#graf', rot=('y', 45, (0, 0, 0))))
    # la tapa: una losa con su ventanilla
    puerta.append(sv((-4.5, 0.8, -12.6), (4.5, 19.6, -11.2), '#chapa'))
    for x in (-4.5, 3.5):
        puerta.append(sv((x, 0.8, -13), (x + 1, 19.6, -11), '#acero'))
    for y in (0.8, 9, 18.6):
        puerta.append(sv((-4.5, y, -13), (4.5, y + 1, -11), '#acero'))
    puerta.append(sv((-3.2, 10.6, -12.9), (3.2, 18, -11.1), '#vidrio')); puerta.append(sv((-2.2, 4, -12.9), (2.2, 5.2, -12.5), '#graf'))
    for n, E in (('capsula_casco', casco), ('capsula_tapa', puerta), ('capsula_luces', lucir)):
        modelo(n, tenir(E), particula='chapa')
    d = {'gui': {'rotation': [22, 205, 0], 'translation': [0, -1.5, 0], 'scale': [0.36] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.22] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.35] * 3},
         'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2, 0], 'scale': [0.25] * 3}, 'firstperson_righthand': {'rotation': [0, 205, 0], 'scale': [0.28] * 3}, 'firstperson_lefthand': {'rotation': [0, 205, 0], 'scale': [0.28] * 3}}
    modelo('capsula_objeto', casco + puerta + lucir, display=d); objeto('capsula_estrellada', {'parent': N + 'capsula_objeto'})
    json.dump({'textures': {'particle': N + 'en_chapa'}}, open(f'{px.OUT}/models/block/capsula_estrellada.json', 'w')); estado('capsula_estrellada', {'variants': {'': B('capsula_estrellada')}})


def bloque_aleacion():
    E = [bv((-8, -8, -8), (8, 8, 8), fc('#aleacion')), bv((-8.02, -8.02, -8.02), (8.02, 8.02, 8.02), fc('#vetas', glow=True))]
    for e in E:
        for lado in list(e['faces']):
            # cada cara con su copia, que fc() usa la misma para las seis
            e['faces'][lado] = dict(e['faces'][lado], uv=[0, 0, 16, 16], cullface=lado)
    modelo('aleacion_viva', E, particula='aleacion'); estado('aleacion_viva', {'variants': {'': B('aleacion_viva')}}); objeto('aleacion_viva', {'parent': N + 'aleacion_viva'})


# ====================================================================== el nido y la colmena
def suelo(seed, w=32, rampa=GRAF):
    """El manto: piezas de muchos tamaños apretadas, con huecos por los que se ve la luz."""
    t = Tex(w, w); P = voronoi(46, seed, w)
    for y in range(w):
        for x in range(w):
            ds = sorted((max(abs((x - a + w / 2) % w - w / 2), abs((y - b + w / 2) % w - w / 2)), i) for i, (a, b) in enumerate(P)); q = ds[1][0] - ds[0][0]; i = ds[0][1]
            a, b = P[i]; dx, dy = (x - a + w / 2) % w - w / 2, (y - b + w / 2) % w - w / 2
            t.px(x, y, R(rampa, max(0, min(7, 2.4 + 3 * h2(i, 3, seed) - 0.35 * (dx + dy) + (h2(x, y, seed + 1) - 0.5) * 0.6))) if q > 0.9 else R(rampa, 0))
    return t


def suelo_luz(fr, seed, n=10, w=32, rampa=LUZ):
    t = Tex(w, w); P = voronoi(46, seed, w)
    for y in range(w):
        for x in range(w):
            ds = sorted((max(abs((x - a + w / 2) % w - w / 2), abs((y - b + w / 2) % w - w / 2)), i) for i, (a, b) in enumerate(P)); i = ds[0][1]
            if h2(i, 9, seed) > 0.95 or ds[1][0] - ds[0][0] <= 0.9 and h2(i, 4, seed) > 0.8:
                t.px(x, y, R(rampa, max(0, min(6, 1.6 + 3.2 * (0.5 + 0.5 * math.sin(2 * math.pi * (fr / n + h2(i, 5, seed))))))))
    return t


def manto(n='manto', rampa=GRAF, brillo=LUZ, graf='#graf', luz_='#luz'):
    for k, s in ((1, 61), (2, 67)):
        pon(f'{n}_{k}', suelo(s, rampa=rampa)); mueve_([suelo_luz(i, s, rampa=brillo) for i in range(10)], f'{n}_luz_{k}', 5, True)
        E = []
        for y, tex in ((0.5, f'#{n}_{k}'), (0.56, f'#{n}_luz_{k}')):
            e = sv((-8, 0, -8), (8, y, 8), fc(tex, uv=[0, 0, 16, 16], glow='luz' in tex)); e['faces'] = {l: dict(f, uv=[0, 0, 16, 16] if l == 'up' else [0, 0, 16, 1]) for l, f in e['faces'].items() if l == 'up' or y == 0.5 and l != 'down'}; E.append(e)
        # unas cuantas piezas que sobresalen
        for i in range(7):
            x, z, l = -6.6 + 13 * h2(i, 1, s), -6.6 + 13 * h2(i, 2, s), 0.5 + 0.8 * h2(i, 3, s)
            E.append(sv((x - l, 0, z - l), (x + l, 0.7 + 0.7 * h2(i, 4, s), z + l), brilla(luz_) if i % 4 == 3 else ('#acero' if n == 'manto' else '#graf') if i % 2 else graf, rot=('y', (-22.5, 0, 22.5, 45)[i % 4], (x, 0, z))))
        modelo(f'{n}_{k}', E, particula='graf')
    estado(n, {'variants': {'': [B(f'{n}_{k}', y=y) for k in (1, 2) for y in (0, 90, 180, 270)]}})
    objeto(n, {'parent': N + n + '_1', 'display': {'gui': {'rotation': [45, 45, 0], 'translation': [0, 3, 0], 'scale': [0.66] * 3}}})


def cubo(n, tex, encima=None):
    E = [bv((-8, -8, -8), (8, 8, 8), fc('#' + tex))] + ([bv((-8.02, -8.02, -8.02), (8.02, 8.02, 8.02), fc('#' + encima, glow=True))] if encima else [])
    for e in E:
        for lado in list(e['faces']):
            e['faces'][lado] = dict(e['faces'][lado], uv=[0, 0, 16, 16], cullface=lado)
    modelo(n, E, particula=tex); estado(n, {'variants': {'': B(n)}}); objeto(n, {'parent': N + n})


def garras(E, tex, luz_, n=4, r0=7.2, alto=12, gira=0):
    """Cuñas que se abrazan a la base, en los cuatro lados y en las esquinas."""
    for g in (0, 45):
        for f, t_ in (((-1.1, 0, -r0), (1.1, alto, -r0 + 2)), ((-1.1, 0, r0 - 2), (1.1, alto, r0)), ((-r0, 0, -1.1), (-r0 + 2, alto, 1.1)), ((r0 - 2, 0, -1.1), (r0, alto, 1.1))):
            q = (lambda v: v) if g == 0 else (lambda v: (v[0], v[1] * 0.72, v[2]))
            rot = ('y', g, (0, 0, 0)) if g else None
            E.append(sv(f, q(t_), tex, rot=rot))
            a, b = [list(f), list(q(t_))]; k = 2 if f[0] == -1.1 else 0; s = 1 if f[k] > 0 else -1
            a[k], b[k] = (b[k], b[k] + 0.35) if s > 0 else (a[k] - 0.35, a[k]); a[2 - k], b[2 - k] = -0.35, 0.35; a[1] = 1; b[1] -= 1.5
            E.append(sv(tuple(a), tuple(b), luz_, rot=rot))


def nido():
    base = oct_y(sv, 7.4, 0, 3, '#graf') + oct_y(sv, 6.4, 3, 7, '#metal') + oct_y(sv, 6.8, 7, 8.4, '#acero') + oct_y(sv, 5, 8.4, 11, '#graf') + oct_y(sv, 6.55, 4.6, 5.4, brilla('#luz')) + oct_y(sv, 3.6, 11, 11.6, brilla('#luz'))
    garras(base, '#acero', brilla('#luz'))
    modelo('nido', base, particula='graf'); estado('nido', {'variants': {'': B('nido')}})
    # en la mano lleva ya el núcleo y unas costillas
    E = list(base) + [sv((-2.2, 14, -2.2), (2.2, 18.4, 2.2), brilla('#luz'), rot=('y', 45, (0, 0, 0))), sv((-2.2, 14, -2.2), (2.2, 18.4, 2.2), brilla('#luz'))]
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for s in (-1, 1):
            for tex, a, b in (('#acero', (6.6, 8, -0.9), (8.6, 17, 0.9)), ('#graf', (5, 16.4, -0.8), (7.8, 20.6, 0.8)), ('#acero', (3, 20, -0.7), (5.8, 22.4, 0.7))):
                x0, x1 = sorted((s * a[0], s * b[0])); E.append(sv((x0, a[1], a[2]), (x1, b[1], b[2]), tex, rot=rot)); E.append(sv((a[2], a[1], x0), (b[2], b[1], x1), tex, rot=rot))
    modelo('nido_objeto', E, particula='graf', display={'gui': {'rotation': [25, 35, 0], 'translation': [0, -2.4, 0], 'scale': [0.56] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.3] * 3}, 'fixed': {'translation': [0, -3, 0], 'scale': [0.55] * 3},
           'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2, 0], 'scale': [0.36] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.38] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.38] * 3}})
    objeto('nido', {'parent': N + 'nido_objeto'})


def corazon():
    # el de ellas, el que se ha quedado apagado y el que ya es nuestro
    for n, costra, sangre, L in (('corazon_colmena', '#costra', '#sangre', brilla('#luz_roja')), ('corazon_muerto', '#costra', '#sangre', '#sangre'), ('corazon_nuestro', '#graf', '#metal', brilla('#luz'))):
        E = oct_y(sv, 8, 0, 3.4, costra) + oct_y(sv, 6.8, 3.4, 8, sangre) + oct_y(sv, 7.2, 8, 9.4, costra) + oct_y(sv, 5.4, 9.4, 12.6, sangre) + oct_y(sv, 6.95, 5, 6, L) + oct_y(sv, 4, 12.6, 13.2, L)
        garras(E, costra, L, r0=8, alto=14)
        modelo(n, E, particula=costra[1:])
    estado('corazon_colmena', {'variants': {'late=true,nuestro=false': B('corazon_colmena'), 'late=false,nuestro=false': B('corazon_muerto'), 'nuestro=true': B('corazon_nuestro')}}); objeto('corazon_colmena', {'parent': N + 'corazon_colmena'})


def nucleo_reina():
    """Un cristal rojo dentro de una corona de cuchillas."""
    E = [bv((-2.6, -2.6, -2.6), (2.6, 2.6, 2.6), brilla('#luz_roja')), bv((-2.6, -2.6, -2.6), (2.6, 2.6, 2.6), brilla('#luz_roja'), rot=('y', 45, (0, 0, 0))), bv((-1.6, -4.4, -1.6), (1.6, 4.4, 1.6), brilla('#luz_roja'))]
    E += oct_y(bv, 4.6, -3.4, -1.8, '#sangre') + oct_y(bv, 5, -5, -3.4, '#costra') + oct_y(bv, 3.2, -6.2, -5, '#sangre')
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None; al = 7 if g == 0 else 4.4
        for s in (-1, 1):
            for a, b, w, tex in ((4, 5.6, 1, '#sangre'), (4.4, 5.4, 0.6, '#acero')):
                y1 = al - 2.4 if tex == '#sangre' else al; x0, x1 = sorted((s * a, s * b)); E.append(bv((x0, -3, -w), (x1, y1, w), tex, rot=rot)); E.append(bv((-w, -3, x0), (w, y1, x1), tex, rot=rot))
    d = {'gui': {'rotation': [22, 30, 0], 'translation': [0, -0.4, 0], 'scale': [1.02] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.6] * 3}, 'fixed': {'scale': [1] * 3}, 'thirdperson_righthand': {'rotation': [0, 30, 0], 'translation': [0, 3, 1], 'scale': [0.6] * 3},
         'firstperson_righthand': {'rotation': [0, 30, 0], 'translation': [0, 3, 0], 'scale': [0.7] * 3}, 'firstperson_lefthand': {'rotation': [0, 30, 0], 'translation': [0, 3, 0], 'scale': [0.7] * 3}}
    modelo('nucleo_reina_objeto', E, display=d); objeto('nucleo_reina', {'parent': N + 'nucleo_reina_objeto'})


def pantalla(fr, n=8):
    """La pantallita del módulo: una onda y un punto que parpadea."""
    t = Tex(); t.rect(0, 0, 15, 15, (24, 12, 4, 255))
    for x in range(1, 15):
        y = round(8 + 4.4 * math.sin(x * 0.9 + 2 * math.pi * fr / n) * (0.4 + 0.6 * abs(math.sin(x * 0.5)))); t.px(x, y, (255, 190, 90, 255)); t.px(x, min(15, y + 1), (170, 96, 30, 255))
    if fr % 4 < 2:
        t.rect(12, 1, 14, 3, (255, 90, 60, 255))
    return t


def modulo():
    E = [bv((-3.6, -5.6, -1.4), (3.6, 5, 1.4), '#naranja'), bv((-4, -6, -1), (4, -4.6, 1.8), '#graf'), bv((-4, 4, -1), (4, 5.6, 1.8), '#graf'), bv((-2.9, -0.4, 1.3), (2.9, 3.6, 1.7), '#graf'), bv((-2.5, 0, 1.6), (2.5, 3.2, 1.85), fc('#pantalla', uv=[0, 0, 16, 16], glow=True)),
         bv((2, 5.4, -0.5), (3, 10, 0.5), '#acero'), bv((1.8, 9.6, -0.7), (3.2, 10.8, 0.7), brilla('#luz_naranja')), bv((-3, 5.4, -0.8), (-0.6, 6.8, 0.8), '#acero'), bv((-4.4, -3.4, -0.8), (-3.5, 2.6, 0.8), '#acero'), bv((3.5, -3.4, -0.8), (4.4, 2.6, 0.8), '#acero')]
    for i in range(3):
        for j in range(2):
            E.append(bv((-2.6 + i * 1.9, -3.8 + j * 1.7, 1.3), (-1.2 + i * 1.9, -2.7 + j * 1.7, 1.9), brilla('#luz_naranja') if (i, j) == (2, 1) else '#acero'))
    d = {'gui': {'rotation': [12, -28, 8], 'translation': [0, -1, 0], 'scale': [1.05] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.6] * 3}, 'fixed': {'scale': [1] * 3}, 'thirdperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 3, 1], 'scale': [0.6] * 3},
         'firstperson_righthand': {'rotation': [0, 160, 0], 'translation': [0, 3, 0], 'scale': [0.7] * 3}, 'firstperson_lefthand': {'rotation': [0, 200, 0], 'translation': [0, 3, 0], 'scale': [0.7] * 3}}
    modelo('modulo_objeto', E, display=d); objeto('modulo_cazador', {'parent': N + 'modulo_objeto'})


# ====================================================================== objetos
def nanites(fr, n=8):
    """Un montoncito de piezas que no paran quietas."""
    t = Tex()
    P = [(4, 10), (7, 11), (10, 10), (5, 8), (8, 8), (11, 12), (3, 12), (7, 6), (9, 13), (6, 13), (12, 9), (9, 5), (2, 9), (5, 5)]
    for i, (x, y) in enumerate(P):
        a = 2 * math.pi * (fr / n + h2(i, 1, 5)); x += round(0.7 * math.cos(a)); y += round(0.7 * math.sin(a)); k = 2.6 + 3 * h2(i, 2, 5)
        if i % 4 == 1:
            b = 3 + 2.4 * (0.5 + 0.5 * math.sin(a * 1)); c = (R(LUZ, min(6, b + 1)), R(LUZ, b), R(LUZ, b - 1.4))
        else:
            c = (R(ACERO, min(7, k + 2)), R(ACERO, k), R(ACERO, k - 1.8))
        t.px(x, y, c[0]); t.px(x + 1, y, c[1]); t.px(x, y + 1, c[1]); t.px(x + 1, y + 1, c[2])
    return t


AMBAR = ramp('#3a1c04', '#6a3608', '#a85a0e', '#e08a1c', '#ffb83c', '#ffdc80', '#fff6d0')


def feromona(fr, n=8):
    """Una ampolla de metal con una gota de ámbar que late, y las motas que va soltando."""
    t = Tex(); w = 2 * math.pi * fr / n
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 9
            r = math.hypot(dx, dy * (1 if dy > 0 else 0.86))
            if r < 4.6:      # la gota, con un brillo que da vueltas por dentro
                k = 4.6 + 0.5 * math.sin(w) - r * 0.45 + 1.5 * max(0, 1 - math.hypot(dx + 1.6 - math.cos(w), dy + 1.8 - 0.5 * math.sin(w)) / 2.2)
                t.px(x, y, R(AMBAR, k))
            elif r < 5.7:    # el cristal
                t.px(x, y, R(ACERO, 6.5 if dx + dy < -4 else 3.2 if dx + dy > 3 else 4.6))
    for x in range(5, 11):   # el cuello y el tapón
        t.px(x, 4, R(GRAF, 5 - abs(x - 7))); t.px(x, 3, R(ACERO, 6.4 - 0.7 * abs(x - 6)))
    for x in range(6, 10):
        t.px(x, 2, R(ACERO, 5 - 0.8 * (x - 6))); t.px(x, 14, R(GRAF, 4)); t.px(x, 15, R(GRAF, 2))
    for s in (1, 14):        # las dos garras que la sujetan
        for y in (7, 8, 9, 10, 11):
            t.px(s, y, R(ACERO if y != 9 else LUZ, 5.4 - 0.5 * abs(y - 9)))
    for i, (x, y) in enumerate(((3, 3), (12, 2), (13, 5), (2, 6))):
        k = math.sin(w + i * 1.7)
        if k > -0.2:
            t.px(x, max(0, round(y - 1.2 * k)), R(AMBAR, 3.4 + 2 * k))
    return t


def semilla():
    """Una bola de placas con el núcleo encendido dentro."""
    E = []
    E.append(bv((-2.4, -2.4, -2.4), (2.4, 2.4, 2.4), brilla('#luz'))); E.append(bv((-2.4, -2.4, -2.4), (2.4, 2.4, 2.4), brilla('#luz'), rot=('y', 45, (0, 0, 0))))
    for s in (-1, 1):
        for g in (0, 45):
            r = ('y', g, (0, 0, 0)) if g else None
            lo, hi = sorted((s * 4.2, s * 3.2))
            E.append(bv((-1.5, -2.6, lo), (1.5, 2.6, hi), '#acero', rot=r)); E.append(bv((lo, -2.6, -1.5), (hi, 2.6, 1.5), '#graf', rot=r))
        lo, hi = sorted((s * 4.8, s * 3.6)); E.append(bv((-2, lo, -2), (2, hi, 2), '#acero')); E.append(bv((-2, lo, -2), (2, hi, 2), '#graf', rot=('y', 45, (0, 0, 0))))
        lo, hi = sorted((s * 5.6, s * 4.8)); E.append(bv((-0.9, lo, -0.9), (0.9, hi, 0.9), brilla('#luz')))
        for g in (22.5, -22.5):
            lo, hi = sorted((s * 3.6, s * 3)); E.append(bv((-2.6, lo, -2.6), (2.6, hi, 2.6), '#graf', rot=('y', g, (0, 0, 0))))
    d = {'gui': {'rotation': [25, 30, 0], 'scale': [1.25] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.6] * 3}, 'fixed': {'scale': [1.1] * 3}, 'thirdperson_righthand': {'rotation': [0, 30, 0], 'translation': [0, 2.5, 1], 'scale': [0.6] * 3},
         'firstperson_righthand': {'rotation': [0, 30, 0], 'translation': [0, 3, 0], 'scale': [0.75] * 3}, 'firstperson_lefthand': {'rotation': [0, 30, 0], 'translation': [0, 3, 0], 'scale': [0.75] * 3}}
    modelo('semilla_objeto', E, display=d); objeto('semilla_nanites', {'parent': N + 'semilla_objeto'})


# ====================================================================== dibujos de las pantallas (blancos, el color lo pone el juego)
S = 16      # cada unidad del dibujo de 16x16, en puntos


class Icono:
    def __init__(self):
        self.im = Image.new('L', (16 * S, 16 * S), 0); self.d = ImageDraw.Draw(self.im)

    def p(self, *q, v=255):
        self.d.polygon([(x * S, y * S) for x, y in q], fill=v)

    def l(self, *q, w=1.4, v=255):
        self.d.line([(x * S, y * S) for x, y in q], fill=v, width=round(w * S), joint='curve')
        for x, y in (q[0], q[-1]):
            self.c(x, y, w / 2, v)

    def c(self, x, y, r, v=255):
        self.d.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], fill=v)

    def r(self, x0, y0, x1, y1, v=255):
        self.d.rectangle([x0 * S, y0 * S, x1 * S - 1, y1 * S - 1], fill=v)

    def arco(self, x, y, r, a, b, w=1.4, v=255):
        self.d.arc([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], a, b, fill=v, width=round(w * S))

    def hexa(self, x, y, r, v=255):
        self.p(*[(x + r * math.sin(i * math.pi / 3), y - r * math.cos(i * math.pi / 3)) for i in range(6)], v=v)

    def guarda(self, n):
        a = self.im.resize((64, 64), Image.LANCZOS); im = Image.new('RGBA', (64, 64), (255, 255, 255, 0)); b = np.array(a).astype(float)
        # las medias tintas son más oscuras, no más transparentes
        m = Image.new('L', self.im.size); m.putdata([255 if v else 0 for v in self.im.getdata()]); al = np.array(m.resize((64, 64), Image.LANCZOS)).astype(float)
        g = np.where(al > 4, np.clip(b / np.maximum(al, 1) * 255, 0, 255), 255).astype(np.uint8); Image.fromarray(np.dstack([g, g, g, al.astype(np.uint8)]), 'RGBA').save(os.path.join(px.OUT, 'textures/gui/icono', n + '.png')); return im


def iconos():
    def densidad(i):
        i.hexa(8, 8, 7); i.hexa(8, 8, 5.3, 0); i.hexa(8, 8, 3.9); i.hexa(8, 8, 1.7, 120)
    def metabolismo(i):
        i.p(*[(8 + 5.2 * math.sin(a) * math.sin(a / 2) ** 0.4, 2 + 5.6 * (1 - math.cos(a))) for a in np.linspace(0, math.pi, 30)], (8, 13.4), *[(8 - 5.2 * math.sin(a) * math.sin(a / 2) ** 0.4, 2 + 5.6 * (1 - math.cos(a))) for a in np.linspace(math.pi, 0, 30)])
        i.l((8, 5), (8, 15), w=1, v=110)
        for y in (7.5, 10):
            i.l((8, y + 1.6), (10.6, y), w=0.8, v=110); i.l((8, y + 1.6), (5.4, y), w=0.8, v=110)
    def regenera(i):
        i.arco(8, 8, 6.6, 20, 290, 1.7); i.p((8.6, 0.2), (13.6, 2.4), (9.4, 5.6)); i.r(7.1, 5, 8.9, 11); i.r(5, 7.1, 11, 8.9)
    def conductor(i):
        i.p((9.4, 0.8), (3.6, 9), (7.4, 9), (6.2, 15.2), (12.6, 6.4), (8.6, 6.4))
    def garra(i):
        for x in (3.2, 7.2, 11.2):
            i.p((x + 2.6, 1.6), (x + 1.5, 9), (x - 1.6, 14.6), (x - 0.3, 8))
        i.p((1, 1.4), (4, 1.4), (2.4, 3.4), v=120)
    def area(i):
        for y in range(3):
            for x in range(3):
                i.r(1.6 + x * 4.5, 1.6 + y * 4.5, 5.4 + x * 4.5, 5.4 + y * 4.5, 255 if (x + y) % 2 == 0 else 165)
    def veta(i):
        for a, b in (((4, 5), (8.4, 7.4)), ((8.4, 7.4), (12, 3.8)), ((8.4, 7.4), (6.4, 12)), ((8.4, 7.4), (12.4, 11))):
            i.l(a, b, w=0.9, v=130)
        for x, y, r in ((4, 5, 2.8), (8.4, 7.4, 2.5), (12, 3.8, 2.3), (6.4, 12, 2.6), (12.4, 11, 2.8)):
            i.p((x, y - r), (x + r * 0.85, y), (x, y + r), (x - r * 0.85, y))
    def tunel(i):
        for k, v in ((0, 255), (2.4, 0), (3.4, 190), (5, 0), (5.6, 130), (6.5, 0)):
            i.p((1 + k, 15), (1 + k, 6 + k * 0.5), (4.4 + k * 0.55, 1.4 + k), (11.6 - k * 0.55, 1.4 + k), (15 - k, 6 + k * 0.5), (15 - k, 15), v=v)
    def voracidad(i):
        i.p((0.8, 1.6), (15.2, 1.6), (14, 4.6), (2, 4.6)); i.p((0.8, 14.4), (15.2, 14.4), (14, 11.4), (2, 11.4))
        for k in range(4):
            i.p((2 + k * 3, 4.4), (5 + k * 3, 4.4), (3.5 + k * 3, 8.2)); i.p((2 + k * 3, 11.6), (5 + k * 3, 11.6), (3.5 + k * 3 + (0.9 if k < 3 else -0.4), 8.4), v=190)
    def arbol(i):
        i.r(7, 9, 9, 15.2, 150); i.p((8, 0.6), (12, 5.4), (4, 5.4)); i.p((8, 3.4), (13.2, 9), (2.8, 9)); i.p((8, 6.6), (14.4, 12.4), (1.6, 12.4))
    def alcance(i):
        i.l((1.8, 14.2), (10.6, 5.4), w=1.9); i.p((14.8, 1.2), (13.4, 7.6), (8.4, 2.6))
        for k in (0, 1, 2):
            i.c(2.6 + k * 2.4, 5.4 - k * 1.5, 0.8, 130)
    def filo(i):
        i.p((15, 1), (13.6, 5.4), (5.4, 13), (3, 10.6), (10.6, 2.4)); i.p((15, 1), (13.6, 5.4), (5.4, 13), (4.2, 11.8), v=170); i.l((1.6, 9.2), (6.8, 14.4), w=1.5); i.l((3, 13), (1.4, 14.6), w=1.8, v=170)
    def pinchos(i):
        for x, h, w in ((3.2, 8, 2.1), (8, 13, 2.7), (12.8, 9.4, 2.2)):
            i.p((x, 14.2 - h), (x + w, 14.2), (x - w, 14.2)); i.p((x, 14.2 - h), (x + w, 14.2), (x, 14.2), v=170)
        i.r(0.6, 14, 15.4, 15.4, 130)
    def tentaculo(i):
        q = [(2 + 9 * k, 14 - 8.5 * k - 3.4 * math.sin(k * 6.6)) for k in np.linspace(0, 1, 40)]
        for a, (x, y) in enumerate(q):
            i.c(x, y, 1.9 - a * 0.022)
        i.arco(11.6, 3.9, 2.9, 130, 380, 1.3)
        for a in (6, 15, 24, 33):
            i.c(*q[a], 0.55, 90)
    def martillo(i):
        i.l((3, 14), (9, 8), w=2.4, v=170); i.p((6, 4.4), (10.6, 0.8), (15.2, 5.4), (11.6, 10)); i.p((6, 4.4), (7.4, 3.2), (13, 8.8), (11.6, 10), v=190)
        for a, b in (((1, 6), (3, 7)), ((10, 13), (9, 15)), ((2.4, 2.4), (4, 4.2))):
            i.l(a, b, w=0.8, v=120)
    def agil(i):
        for x, v in ((0.6, 130), (5, 190), (9.4, 255)):
            i.p((x, 2), (x + 2.6, 2), (x + 6, 8), (x + 2.6, 14), (x, 14), (x + 3.4, 8), v=v)
    def resorte(i):
        i.l((4, 14.6), (12, 12.8), (4, 11), (12, 9.2), (4, 7.6), (8, 6.6), w=1.3); i.p((8, 0.4), (11.6, 4.6), (4.4, 4.6)); i.r(7, 4, 9, 6.8)
    def vision(i):
        i.p(*[(8 + 7.4 * math.cos(a), 8 - 4.6 * math.sin(a) ** 1) for a in np.linspace(0, 2 * math.pi, 50)]); i.c(8, 8, 3.7, 0); i.c(8, 8, 2.7); i.c(8, 8, 1.2, 60); i.c(9, 7, 0.7)
    def uno(i):
        i.p((8, 1), (14.4, 4.4), (8, 7.8), (1.6, 4.4)); i.p((1.6, 5.4), (7.5, 8.6), (7.5, 15.2), (1.6, 12), v=190); i.p((14.4, 5.4), (8.5, 8.6), (8.5, 15.2), (14.4, 12), v=130)
    def nucleo(i):
        i.p((8, 3.6), (11.8, 8), (8, 12.4), (4.2, 8)); i.p((8, 3.6), (11.8, 8), (8, 8), v=190); i.p((8, 8), (8, 12.4), (4.2, 8), v=190)
        for a in range(4):
            i.arco(8, 8, 7.2, a * 90 + 18, a * 90 + 72, 1.5)
        for x, y in ((8, 1), (8, 15), (1, 8), (15, 8)):
            i.c(x, y, 0.9, 150)
    def piel(i):
        i.p((8, 0.8), (14.4, 3), (14, 8.6), (8, 15.4), (2, 8.6), (1.6, 3)); i.p((8, 2.6), (12.8, 4.2), (12.5, 8), (8, 13.2), (3.5, 8), (3.2, 4.2), v=0)
        for x, y in ((6, 5.2), (10, 5.2), (8, 8.2), (8, 11)):
            i.hexa(x, y, 1.75, 255 if x == 8 else 170)
    def copia(i):
        # una huella
        i.p(*[(8 + 4 * math.cos(a) * (1 + 0.12 * math.cos(3 * a + math.pi / 2)), 11 + 3.3 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 40)])
        for x, y in ((2.6, 6.8), (6, 3), (10, 3), (13.4, 6.8)):
            i.p(*[(x + 1.55 * math.cos(a), y + 2.2 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 24)])
        i.hexa(8, 11.2, 1.5, 110)
    def nube(i):
        q = np.random.default_rng(5)
        for k in range(46):
            a, d = q.uniform(0, 6.3), q.uniform(0, 1) ** 0.7; x, y = 9.4 + 5.6 * d * math.cos(a), 6.6 + 4.7 * d * math.sin(a); r = 0.5 + 0.75 * q.uniform()
            i.r(x - r, y - r, x + r, y + r, 255 if k % 4 else 140)
        for k in range(7):
            i.r(5.6 - k * 0.85 - 0.5, 9.4 + k * 0.85 - 0.5 + 0.5 * math.sin(k * 1.7), 6.6 - k * 0.85, 10.3 + k * 0.85 + 0.5 * math.sin(k * 1.7), 200)
    def liquido(i):
        i.p((8, 0.6), *[(8 + 3.9 * math.sin(a), 7 - 3.9 * math.cos(a)) for a in np.linspace(0.9, 2 * math.pi - 0.9, 30)]); i.arco(8, 7, 2.5, 70, 150, 0.9, 110)
        i.p(*[(8 + 7.2 * math.cos(a), 13.4 + 1.9 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 40)], v=180); i.p(*[(8 + 4.4 * math.cos(a), 13.2 + 0.9 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 40)], v=255)
    def bicho(i, x, y, r):
        i.hexa(x, y, r)
        for s in (-1, 1):
            for k in (-1, 0, 1):
                i.l((x + s * r * 0.8, y + k * r * 0.4), (x + s * r * 1.5, y - r * 0.7 + k * r * 0.8), (x + s * r * 1.95, y + r * 0.7 + k * r * 0.8), w=0.3 * r ** 0.6 + 0.25, v=190)
        i.c(x - r * 0.34, y - r * 0.2, r * 0.22, 60); i.c(x + r * 0.34, y - r * 0.2, r * 0.22, 60)
    def crias(i):
        bicho(i, 8, 4.8, 3.1); bicho(i, 4, 11.8, 1.9); bicho(i, 12, 11.8, 1.9)
    def titan(i):
        i.p((5.6, 0.6), (10.4, 0.6), (10.8, 4.4), (8, 5.6), (5.2, 4.4)); i.p((0.6, 5.4), (4.8, 4.4), (8, 6.4), (11.2, 4.4), (15.4, 5.4), (14.6, 9), (11.4, 9), (10.6, 12.4), (5.4, 12.4), (4.6, 9), (1.4, 9), v=225)
        i.r(0.4, 9.6, 4, 13.2); i.r(12, 9.6, 15.6, 13.2); i.p((5.2, 13), (7.6, 13), (7.2, 15.6), (4, 15.6), v=190); i.p((8.4, 13), (10.8, 13), (12, 15.6), (8.8, 15.6), v=190); i.hexa(8, 8.8, 1.5, 0)
    def ojo(i):
        i.p(*[(8 + 7.6 * math.cos(a), 8 - 4.4 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 50)]); i.c(8, 8, 3.5, 0); i.c(8, 8, 2.4); i.r(7.3, 5.6, 8.7, 10.4, 0)
        for a in range(-2, 3):
            i.l((8 + 5.4 * math.sin(a * 0.42), 8 - 6.1 * math.cos(a * 0.42)), (8 + 6.9 * math.sin(a * 0.42), 8 - 7.6 * math.cos(a * 0.42)), w=0.9, v=190)
    def seguir(i):
        bicho(i, 4.6, 10.6, 2.3); i.l((8, 6.6), (10, 4.6), w=1.5); i.p((9.4, 1.2), (15, 1), (14.8, 6.6)); i.c(8.6, 13.6, 0.8, 150); i.c(11, 11.4, 0.8, 190); i.c(13, 9, 0.8)
    def luchar(i):
        for s in (-1, 1):
            X = lambda x: 8 + s * (x - 8)
            i.p((X(1.4), 1.2), (X(4), 1.8), (X(11.2), 9.8), (X(9.4), 11.6), (X(2), 4), v=255 if s > 0 else 200); i.l((X(8.2), 12.6), (X(12.4), 8.6), w=1.4); i.l((X(11.2), 11.4), (X(14), 14.2), w=1.8, v=190)
    def minar(i):
        i.l((3, 14), (10.6, 6.4), w=1.9, v=170); i.p((3.4, 2.4), (8, 1), (13, 3), (15, 8), (13.6, 12.6), (12.4, 8), (10.8, 5.2), (8, 3.6))
    def recoger(i):
        i.p((1.2, 7.4), (14.8, 7.4), (13, 15), (3, 15)); i.r(3.6, 9.2, 12.4, 10.4, 120); i.r(4, 11.8, 12, 13, 120); i.r(7, 0.6, 9, 3.6); i.p((4.4, 3.2), (11.6, 3.2), (8, 6.6))
    def adentro(i):
        i.hexa(8, 8, 2.6); i.arco(8, 8, 7, 30, 150, 1.3, 170); i.arco(8, 8, 7, 210, 330, 1.3, 170)
        for s in (-1, 1):
            i.p((8 + s * 7.6, 6), (8 + s * 7.6, 10), (8 + s * 3.8, 8))
    f = dict(crias=crias, titan=titan, ojo=ojo, cria_seguir=seguir, cria_luchar=luchar, cria_minar=minar, cria_recoger=recoger, cria_adentro=adentro, nucleo=nucleo, piel=piel, copia=copia, nube=nube, liquido=liquido, densidad=densidad, metabolismo=metabolismo, regenera=regenera, conductor=conductor, garra=garra, area=area, veta=veta, tunel=tunel, voracidad=voracidad, arbol=arbol, alcance=alcance, filo=filo, pinchos=pinchos, tentaculo=tentaculo, martillo=martillo, agil=agil, resorte=resorte, vision=vision,
             modo_uno=uno, modo_area=area, modo_veta=veta, modo_arbol=arbol, modo_tunel=tunel)
    for n, q in f.items():
        i = Icono(); q(i); i.guarda(n)
    return f


if __name__ == '__main__':
    celulas(); disfraces()
    pon('metal', metal(GRAF, 3, 21)); pon('acero', metal(ACERO, 4.6, 22, 0.8)); pon('graf', metal(GRAF, 2.6, 23, 0.8)); pon('chapa', chapa(24)); pon('dentro', dentro()); pon('vidrio', vidrio()); pon('aleacion', aleacion())
    mueve_([vetas(i) for i in range(10)], 'vetas', 4, True); mueve_([luz(i) for i in range(8)], 'luz', 3, True)
    pon('sangre', metal(SANGRE, 3.2, 41)); pon('costra', aleacion(32, SANGRE, 0.6)); pon('naranja', metal(ramp('#3a1c08', '#5e2e0c', '#8a4410', '#b85e16', '#dc7c22', '#f09c44', '#ffc27c', '#ffe2b8'), 4, 43, 0.7))
    mueve_([vetas(i, r=FUEGO, gordo=2.3) for i in range(10)], 'vetas_rojas', 4, True); mueve_([luz(i, r=FUEGO) for i in range(8)], 'luz_roja', 3, True); mueve_([luz(i, r=ramp('#4a2206', '#7c3c0a', '#b86414', '#f09428', '#ffb850', '#ffd890', '#fff4da')) for i in range(8)], 'luz_naranja', 3, True)
    mueve_([pantalla(i) for i in range(8)], 'pantalla', 3)
    capsula(); bloque_aleacion(); semilla(); manto(); cubo('costra', 'costra'); cubo('vena', 'costra', 'vetas_rojas'); muro(); membrana(); rival(); nido(); corazon(); nucleo_reina(); modulo(); f = iconos()
    fs = [nanites(i) for i in range(8)]; im = Image.new('RGBA', (16, 128))
    for i, t in enumerate(fs):
        im.paste(t.img(), (0, 16 * i))
    im.save(f'{px.OUT}/textures/item/nanites.png'); json.dump({'animation': {'frametime': 3}}, open(f'{px.OUT}/textures/item/nanites.png.mcmeta', 'w'))
    objeto('nanites', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_enjambre:item/nanites'}})
    fs = [feromona(i) for i in range(8)]; im = Image.new('RGBA', (16, 128))
    for i, t in enumerate(fs):
        im.paste(t.img(), (0, 16 * i))
    im.save(f'{px.OUT}/textures/item/feromona.png'); json.dump({'animation': {'frametime': 3, 'interpolate': True}}, open(f'{px.OUT}/textures/item/feromona.png.mcmeta', 'w'))
    objeto('feromona', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_enjambre:item/feromona'}})
    for i in range(4):
        t = celula(i * 2, ACERO, 4.4).img().resize((8, 8), Image.BOX) if i < 3 else Image.new('RGBA', (8, 8), (150, 246, 255, 255)); t.save(f'{px.OUT}/textures/particle/nanite_{i}.png')
    json.dump({'textures': [f'voltaje_enjambre:nanite_{i}' for i in range(4)]}, open(f'{px.OUT}/particles/nanite.json', 'w'))
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        hoja = Image.new('RGBA', (1100, 840), (30, 38, 46, 255)); k = 0
        for n in f:
            a = Image.open(f'{px.OUT}/textures/gui/icono/{n}.png').resize((88, 88)); hoja.alpha_composite(a, (4 + k % 11 * 100, 4 + k // 11 * 100)); k += 1
        hoja.paste(Image.open(f'{px.OUT}/textures/entity/celulas.png').crop((0, 0, 128, 48)).resize((768, 288), 0), (4, 420))
        for j, n in enumerate(('manto_1', 'manto_2', 'manto_luz_1', 'costra', 'vetas_rojas', 'sangre', 'naranja', 'pantalla', 'luz_roja')):
            a = Image.open(f'{px.OUT}/textures/block/en_{n}.png'); hoja.paste(a.crop((0, 0, a.width, a.width)).resize((116, 116), 0), (4 + j * 120, 716))
        for j, n in enumerate(('chapa', 'aleacion', 'dentro')):
            hoja.paste(Image.open(f'{px.OUT}/textures/block/en_{n}.png').resize((96, 96), 0), (790 + j * 100, 320))
        hoja.paste(Image.open(f'{px.OUT}/textures/block/en_vetas.png').crop((0, 0, 32, 32)).resize((96, 96), 0), (790, 430)); hoja.paste(Image.open(f'{px.OUT}/textures/item/nanites.png').crop((0, 0, 16, 16)).resize((96, 96), 0), (890, 430)); hoja.save(sys.argv[2])

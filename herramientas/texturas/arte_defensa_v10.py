"""Texturas y modelos de Voltaje: Defensa 0.6.0: el barco de guerra y los barcos piratas (los cascos los dibuja barcos.py), los
piratas, el núcleo de guerra y lo que sueltan.
    python3 arte_defensa_v10.py
"""
from arte_defensa_v9 import *
import numpy as np
from PIL import Image

NAVAL = ramp('#2b333a', '#39434b', '#48545e', '#586671', '#687784', '#788896', '#8999a6', '#9babb7', '#afbdc8', '#c6d1da')
ROBLE = ramp('#1c110a', '#291a0f', '#382415', '#48301c', '#593c24', '#6b4a2d', '#7e5937', '#926a43', '#a67c52', '#bb9166')
EBANO = ramp('#0b0807', '#130e0c', '#1c1512', '#261c18', '#31251f', '#3d2f27', '#4a3a31', '#5a493e')
ORO = ramp('#4a2f07', '#6e480c', '#946413', '#b8821e', '#d6a233', '#ecc35a', '#fbe297')
NARANJA = ramp('#5b1c05', '#832b08', '#ab3c0c', '#d05114', '#ea6b22', '#f68b45', '#fcb27c')


# ====================================================================== texturas de 32 por 32
def grande(f, nombre):
    """Una textura de 32 píxeles a partir de f(x, y) -> color."""
    im = Image.new('RGBA', (32, 32))
    im.putdata([f(i % 32, i // 32) for i in range(1024)])
    im.save(f'{px.OUT}/textures/block/{nombre}.png')


def chapa_naval(r, base, seed):
    """Plancha pintada: soldaduras cada 16 por 8 píxeles, remaches y chorretones suaves."""
    def f(x, y):
        fila = y // 11; sx = (x + fila % 2 * 8) % 16
        k = base + (h2((x + fila % 2 * 8) // 16, fila, seed) - 0.5) * 1.1 + (h2(x, y, seed + 1) > 0.9) * 0.6 - (h2(x // 2, 0, seed + 2) > 0.8) * 0.7 * (y % 11 / 11)
        k += -1.5 if y % 11 == 0 else 0.9 if y % 11 == 1 else 0
        k += -1.1 if sx == 0 else 0.5 if sx == 1 else 0
        if y % 11 == 3 and sx % 5 == 3:
            k += 1.2
        return R(r, int(k + 0.5))
    return f


def techo_naval(x, y):
    k = 2.2 + ((x + y) % 4 == 0) * 0.9 + (h2(x, y, 1902) > 0.86) * 0.7 - (x % 16 == 0 or y % 16 == 0) * 1.3
    return R(NAVAL, int(k + 0.5))


def tablon(r, base, seed, ancho=5):
    def f(x, y):
        fila = y // ancho; j = int(h2(fila, 3, seed) * 32)
        k = base + (h2(fila, (x + j) // 32, seed + 1) - 0.5) * 2 + (h2(x // 6, y, seed + 2) - 0.5) * 1.4
        k += -2 if y % ancho == 0 else 0.7 if y % ancho == 1 else 0
        if (x + j) % 32 == 0:
            k -= 1.8
        if (x + j) % 32 in (2, 30) and y % ancho == ancho // 2:
            k -= 1.6
        return R(r, max(0, int(k + 0.5)))
    return f


def puerta_naval(x, y):
    """Una puerta estanca de 11 por 22, con sus pestillos, el volante y un ojo de buey."""
    if x > 10 or y > 21:
        return R(NAVAL, 5)
    if x in (0, 10) or y in (0, 21):
        return R(NAVAL, 1)
    if math.hypot(x - 5, y - 5) < 2.6:
        return (120, 190, 206, 255) if math.hypot(x - 5, y - 5) < 1.6 else R(NAVAL, 2)
    d = math.hypot(x - 5, y - 13)
    if 1.6 < d < 2.8 or d < 0.8:
        return R(HAZ, 4 if y < 13 else 3)
    if x in (1, 9) and y % 5 == 2:
        return R(NAVAL, 9)
    return R(NAVAL, 7 if x == 1 or y == 1 else 6 if (x + y) % 7 else 5)


def ventana_puente():
    """Cristal azulado encendido por dentro, con su reflejo en diagonal."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 0.62 + 0.3 * (1 - y / 15) + (0.2 if (x + y) % 11 in (2, 3) else 0)
            t.px(x, y, (int(96 * k), int(176 * k), int(204 * k), 255))
    return t


def banda_chimenea():
    """La banda cian de la chimenea, con el rayo de la casa."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, (34, 142, 166, 255) if (x + y * 3) % 13 else (28, 122, 146, 255))
    for x in range(16):
        t.px(x, 0, (20, 84, 100, 255)); t.px(x, 15, (20, 84, 100, 255))
    for x, y in ((9, 2), (8, 3), (8, 4), (7, 5), (6, 6), (6, 7), (7, 7), (8, 7), (9, 7), (9, 8), (8, 9), (8, 10), (7, 11), (7, 12), (6, 13), (9, 3), (7, 6), (8, 8), (7, 10)):
        t.px(x, y, (250, 226, 110, 255))
    return t


def naranja_tex():
    t = metal(NARANJA, 4, 1905)
    for y in (4, 11):
        t.hline(0, 15, y, R(NARANJA, 2))
    return t


def cuerda_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, ramp('#6b563a', '#8a7049', '#a88b5f', '#c4a878')[(x + y) % 4])
    return t


def farol_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 9) / 9
            t.px(x, y, (255, 238, 170, 255) if d < 0.45 else (255, 190, 80, 255) if d < 0.85 else (226, 130, 40, 255))
    return t


NAV = dict(VEH, gris='barco_gris', somb='barco_gris_oscuro', techo='barco_techo', puerta='barco_puerta', vent='barco_ventana', banda='barco_banda', nar='barco_naranja', blanca='chapa_blanca', reja='helicoptero_rejilla',
           lblanca='luz_blanca', lverde='luz_verde', lambar='luz_ambar', cuerda='barco_cuerda', particle='barco_gris')
PIR = {'roble': 'barco_roble', 'ebano': 'barco_ebano', 'oro': 'barco_oro', 'cuerda': 'barco_cuerda', 'farol': 'barco_farol', 'osc': 'grafito', 'hierro': 'acero_oscuro', 'boca': 'boca', 'roja': 'lona_roja', 'particle': 'barco_roble'}
DE32 = {'#gris', '#somb', '#techo', '#roble', '#ebano'}


def desde(dx, dy, dz):
    """Escribe las piezas en píxeles desde el punto (dx, dy, dz) del modelo. Las texturas de 32 van a su tamaño, y las caras más grandes se parten."""
    d = (dx, dy, dz)

    def p(f, t, tex, rot=None, brillo=(), sin=(), **otras):
        f, t = tuple(min(a, b) for a, b in zip(f, t)), tuple(max(a, b) for a, b in zip(f, t))
        F, T = [f[i] + d[i] for i in range(3)], [t[i] + d[i] for i in range(3)]
        if rot:
            rot = giro(rot[0], rot[1], [rot[2][i] + d[i] for i in range(3)])
        caras = {}
        for c in ('up', 'down', 'north', 'south', 'east', 'west'):
            if c in sin:
                continue
            x = otras.get(c, tex)
            if isinstance(x, dict):
                caras[c] = x
                continue
            a, b, h = (T[i] - F[i] for i in range(3))
            w, h = {'up': (a, h), 'down': (a, h), 'north': (a, b), 'south': (a, b), 'east': (h, b), 'west': (h, b)}[c]
            if x in DE32:
                w, h = w / 2, h / 2
            w, h = min(w, 16), min(h, 16)
            # cada pieza empieza a leer en un sitio: que no se repita el dibujo
            u = round(h2(int(F[0] * 3), int(F[2] * 5 + F[1]), 1910) * (16 - w)) if x in DE32 else 0
            v = round(h2(int(F[1] * 3), int(F[0] + F[2]), 1911) * (16 - h)) if x in DE32 else 0
            caras[c] = fc(x, uv=[round(k, 3) for k in (u, v, u + w, v + h)], glow=c in brillo or brillo == 'todo')
        return box([round(k, 3) for k in F], [round(k, 3) for k in T], caras, rot=rot)
    return p


def dos_lados(p, f, t, tex, rot=None, **k):
    r2 = (rot[0], rot[1] if rot[0] == 'x' else -rot[1], (-rot[2][0], *rot[2][1:])) if rot else None
    return [p(f, t, tex, rot=rot, **k), p((-t[0], *f[1:]), (-f[0], *t[1:]), tex, rot=r2, **k)]


_modelo = modelo


def modelo(nombre, tex, els, **k):
    """Como el de siempre, pero corriendo hacia dentro las UV que se salen de la textura."""
    for e in els:
        for fa in e['faces'].values():
            if 'uv' in fa:
                u = list(fa['uv'])
                for i in (0, 1):
                    fuera = max(u[i], u[i + 2]) - 16
                    if fuera > 0:
                        u[i], u[i + 2] = max(0, u[i] - fuera), max(0, u[i + 2] - fuera)
                fa['uv'] = [round(v, 3) for v in u]
    _modelo(nombre, tex, els, **k)


def ocho(p, r, a, b, tex, eje='y', c=(0, 0), **k):
    """Un prisma de ocho lados. c: el centro en los otros dos ejes (x, z), (x, y) o (z, y)."""
    s = r * math.tan(math.pi / 8) + 0.02; E = []
    for g in (0, 45):
        for m, n in ((r, s), (s, r)):
            if eje == 'y':
                f, t, o = (c[0] - m, a, c[1] - n), (c[0] + m, b, c[1] + n), (c[0], a, c[1])
            elif eje == 'z':
                f, t, o = (c[0] - m, c[1] - n, a), (c[0] + m, c[1] + n, b), (c[0], c[1], a)
            else:
                f, t, o = (a, c[1] - m, c[0] - n), (b, c[1] + m, c[0] + n), (a, c[1], c[0])
            E.append(p(f, t, tex, rot=(eje, g, o) if g else None, **k))
    return E


BASE, CENTRO = (8, -16, 8), (8, 8, 8)


# ====================================================================== el barco de guerra
def build_barco():
    grande(chapa_naval(NAVAL, 6, 1900), 'barco_gris'); grande(chapa_naval(NAVAL, 2, 1901), 'barco_gris_oscuro'); grande(techo_naval, 'barco_techo'); grande(puerta_naval, 'barco_puerta')
    save(ventana_puente(), 'barco_ventana'); save(banda_chimenea(), 'barco_banda'); save(naranja_tex(), 'barco_naranja'); save(cuerda_tex(), 'barco_cuerda')
    puerta = fc('#puerta', uv=[0, 0, 5.5, 11])
    p = desde(*BASE)
    # ---- la caseta de delante, con el puente encima
    E = [p((-20, 0, -22), (20, 20, 13), '#gris'), p((-16, 0, 13), (16, 20, 17), '#gris'), p((-20.6, 0, -22.4), (20.6, 1.6, 13.6), '#somb'), p((-16.6, 0, 13), (16.6, 1.6, 17.6), '#somb'),
         p((-21, 18.4, -22.8), (21, 20.4, 13.8), '#somb', up='#techo'), p((-17, 18.4, 13), (17, 20.4, 18), '#somb', up='#techo')]
    for s in (-1, 1):
        E += [p((s * 20, 1.6, -18), (s * 20.7, 18.4, -8), '#somb', **{'east' if s > 0 else 'west': puerta}), p((s * 20, 18.6, -14), (s * 22, 20, -12), '#lblanca', brillo='todo')]
        for z in (-3, 4):
            E += [p((s * 20, 9, z), (s * 20.7, 15, z + 6 - 1), '#somb'), p((s * 20.6, 10.2, z + 1), (s * 20.9, 13.8, z + 4), '#vent', brillo='todo')]
        E += [p((s * 17, 2, 13), (s * 18.4, 20, 14.4), '#tubo_a'), p((s * 20, 3, 6), (s * 21, 8, 10), '#roja'), p((s * 20, 4, 1), (s * 20.8, 6, 3), '#acero')]
        # el aro salvavidas, delante
        for f, t in (((9, 6), (15, 7.6)), ((9, 10.4), (15, 12)), ((9, 7.6), (10.6, 10.4)), ((13.4, 7.6), (15, 10.4))):
            E.append(p((s * f[0], f[1], 17), (s * t[0], t[1], 18), '#nar'))
        E += [p((s * 2, 11, 17), (s * 7.4, 16, 17.6), '#somb'), p((s * 2.7, 11.7, 17.4), (s * 6.7, 15.3, 17.8), '#vent', brillo='todo')]
    E += [p((-4, 1.6, 17), (4, 9, 17.7), '#reja')]
    modelo('barco_caseta', NAV, E)
    # ---- el puente: ventanas todo alrededor, y arriba el puesto del capitán
    E = [p((-19, 0, -16), (19, 7.6, 14), '#gris'), p((-24, 0, -5), (24, 1.6, 8), '#somb', up='#techo'), p((-18.6, 7.6, -13), (18.6, 14.8, 13.6), '#vent', brillo='todo'), p((-19, 7.6, -16), (19, 15, -13), '#gris'),
         p((-21, 14.8, -17), (21, 17, 17), '#gris', up='#techo'), p((-21.4, 16, -17.4), (21.4, 17.4, 17.4), '#somb'), p((-20, 17, -16), (20, 20.8, 16), '#gris', up='#techo')]
    for x in (-19, -12.6, -6.4, 0, 6.4, 12.6, 19):
        E.append(p((x - 0.8, 7.6, 13), (x + 0.8, 15, 14.4), '#somb'))
    for z in (-6.5, 0, 6.5):
        E += dos_lados(p, (18, 7.6, z - 0.8), (19.4, 15, z + 0.8), '#somb')
    for s in (-1, 1):
        # las alas del puente, y las luces de situación: roja a babor y verde a estribor
        E += [p((s * 22.4, 1.6, -5), (s * 23.6, 9, 8), '#gris'), p((s * 19, 1.6, 7), (s * 24, 9, 8), '#gris'), p((s * 23.6, 4.6, 0), (s * 24, 8, 5), '#roja' if s > 0 else '#lverde', brillo='todo'), p((s * 23.4, 8, -0.6), (s * 24, 9, 5.6), '#somb')]
        # el foco, en su horquilla
        E += [p((s * 15.4, 31, 11), (s * 16.6, 33, 12.2), '#osc')] + ocho(p, 3, 8.6, 14, '#osc', 'z', (s * 16, 35.4)) + [p((s * 13.8, 33.2, 14), (s * 18.2, 37.6, 14.4), '#faro', brillo=('south',), south=fc('#faro', uv=[0, 0, 16, 16], glow=True))]
        E += [p((s * 18.6, 20.8, -16), (s * 20, 29, 16), '#gris'), p((s * 18.4, 29, -16.2), (s * 20.2, 30, 16.2), '#somb'), p((s * 18.8, 30, -15.4), (s * 19.4, 47.6, -14.8), '#graf'), p((s * 18.6, 47, -15.6), (s * 19.6, 48, -14.6), '#roja', brillo='todo')]
    E += [p((-20, 20.8, 14.6), (20, 30, 16), '#gris'), p((-20.2, 30, 14.4), (20.2, 31, 16.2), '#somb'), p((-12, 31, 15), (12, 34.6, 15.5), '#osc', sin=('up', 'down')), p((-11.4, 31.4, 14.9), (11.4, 34.2, 15.6), '#vent', brillo='todo'),
          p((-14, 20.8, -16), (14, 29, -15), '#gris'),
          # la consola con el timón, delante del capitán
          p((-10, 20.8, 9), (10, 28.6, 14.6), '#osc'), p((-9.4, 28.4, 9.4), (9.4, 29, 14.2), '#osc', up=fc('#mandos', uv=[0, 0, 16, 5], glow=True)), p((-1, 26, 7), (1, 28, 9), '#laton')]
    for g in (0, 45):
        E += [p((-4, 26.5, 6.4), (4, 27.5, 7.2), '#cuero', rot=('z', g, (0, 27, 7)) if g else None), p((-0.5, 23, 6.4), (0.5, 31, 7.2), '#cuero', rot=('z', g, (0, 27, 7)) if g else None)]
        for a, b, c, d in ((-1.8, 3, 1.8, 4), (-1.8, -4, 1.8, -3), (3, -1.8, 4, 1.8), (-4, -1.8, -3, 1.8)):
            E.append(p((a, 27 + b, 6.2), (c, 27 + d, 7.3), '#cuero', rot=('z', g, (0, 27, 7)) if g else None))
    modelo('barco_puente', NAV, E)
    # ---- la caseta de atrás, con respiraderos y los pescantes de los botes
    E = [p((-16, 0, -24), (16, 14, 24), '#gris'), p((-16.6, 0, -24), (16.6, 1.6, 24), '#somb'), p((-17, 13, -24), (17, 15, 24), '#somb', up='#techo'),
         p((-6, 15, -21), (6, 18, -13), '#somb'), p((-5, 18, -20), (5, 18.6, -14), '#vent', brillo='todo')]
    for s in (-1, 1):
        E += ocho(p, 2.2, 15, 21, '#gris', 'y', (s * 11, -18)) + ocho(p, 3.4, 20, 23, '#somb', 'y', (s * 11, -18)) + ocho(p, 2, 15, 19, '#gris', 'y', (s * 12, 19)) + ocho(p, 3, 18.4, 21, '#somb', 'y', (s * 12, 19))
        E += [p((s * 16, 1.6, -21), (s * 16.7, 13, -11), '#somb', **{'east' if s > 0 else 'west': fc('#puerta', uv=[0, 0, 5.5, 6])})]
        for z in (-6, 12):
            E += [p((s * 16, 8, z), (s * 18, 24, z + 2), '#acero'), p((s * 16, 22.6, z), (s * 24, 24, z + 2), '#acero'), p((s * 22.6, 13, z + 0.7), (s * 23.2, 22.6, z + 1.3), '#cuerda')]
        E += [p((s * 16, 4, 16), (s * 16.8, 10, 22), '#reja')]
    modelo('barco_popa_caseta', NAV, E)
    # ---- la chimenea
    E = ocho(p, 8, 0, 34, '#gris', 'y', (0, 2)) + ocho(p, 8, 0, 34, '#gris', 'y', (0, -5)) + [p((-8, 0, -5), (8, 34, 2), '#gris')]
    for a, b, tex in ((0, 2, '#somb'), (13, 14.4, '#somb'), (24, 25.4, '#somb'), (32, 38, '#graf')):
        E += ocho(p, 8.5, a, b, tex, 'y', (0, 2)) + ocho(p, 8.5, a, b, tex, 'y', (0, -5)) + [p((-8.5, a, -5), (8.5, b, 2), tex)]
    b = fc('#banda', uv=[0, 0, 16, 16])
    E += [p((-8.3, 14.4, -9), (8.3, 24, 6), '#banda', east=b, west=b, north='#banda', south='#banda')]
    E += [p((-3, 36, -8), (0, 42, -5), '#graf'), p((0.6, 36, -3), (3.6, 43, 0), '#graf'), p((-3.6, 36, 0), (-0.6, 41, 3), '#graf'), p((-0.8, 18, 9.6), (0.8, 40, 11.2), '#laton'), p((-1.8, 36, 9), (1.8, 40.6, 11.8), '#laton'), p((-0.6, 26, 7), (0.6, 27.4, 10), '#laton'),
          p((7.6, 2, 9), (9, 34, 10.4), '#tubo_a'), p((-9, 2, 9), (-7.6, 34, 10.4), '#tubo_a')]
    modelo('barco_chimenea', NAV, E)
    # ---- el mástil de celosía y su punta con las antenas
    E = []
    for x in (-3.4, 3.4):
        for z in (-3.4, 3.4):
            E.append(p((x - 0.7, 0, z - 0.7), (x + 0.7, 40, z + 0.7), '#gris'))
    for i in range(5):
        y = 3 + i * 8
        E += [p((-3.4, y, s * 3.4 - 0.4), (3.4, y + 0.9, s * 3.4 + 0.4), '#somb') for s in (-1, 1)] + [p((s * 3.4 - 0.4, y, -3.4), (s * 3.4 + 0.4, y + 0.9, 3.4), '#somb') for s in (-1, 1)]
        if i < 4:
            E += [p((-0.3, y - 0.6, s * 3.4 - 0.3), (0.3, y + 9.4, s * 3.4 + 0.3), '#somb', rot=('z', 45 if i % 2 else -45, (0, y + 4.4, s * 3.4))) for s in (-1, 1)]
    E += [p((-9, 40, -8), (9, 41.4, 10), '#somb', up='#techo'), p((-2, 41.4, -6), (2, 48, -2), '#gris'), p((-9, 41.4, -8), (-8.4, 45, 10), '#reja'), p((8.4, 41.4, -8), (9, 45, 10), '#reja'), p((-5, 33, 3.6), (5, 37, 5), '#osc'), p((-4.4, 33.6, 5), (4.4, 36.4, 5.3), '#lblanca', brillo='todo')]
    modelo('barco_mastil', NAV, E)
    E = [p((-1.2, 0, -1.2), (1.2, 26, 1.2), '#gris'), p((-20, 10, -0.8), (20, 11.6, 0.8), '#somb'), p((-12, 18, -0.6), (12, 19.2, 0.6), '#somb'), p((-0.4, 26, -0.4), (0.4, 38, 0.4), '#graf'), p((-1, 37, -1), (1, 39, 1), '#roja', brillo='todo'),
         p((-2, 22, -2), (2, 25, 2), '#lblanca', brillo='todo'), p((-2.4, 25, -2.4), (2.4, 26, 2.4), '#somb')]
    for s in (-1, 1):
        E += [p((s * 19, 11.6, -0.3), (s * 19.6, 22, 0.3), '#graf'), p((s * 11, 19.2, -0.3), (s * 11.6, 28, 0.3), '#graf'), p((s * 13, 11.6, -2), (s * 17, 16, 2), '#blanca'), p((s * 13.6, 16, -1.4), (s * 16.4, 17.4, 1.4), '#blanca'), p((s * 8, 6, -0.4), (s * 8.6, 10, 0.2), '#cuerda')]
    modelo('barco_mastil_alto', NAV, E)
    # ---- el radar, que da vueltas: una reja curvada
    E = [p((-1.4, 0, -1.4), (1.4, 5, 1.4), '#osc'), p((-3, 3, -2.6), (3, 6, 0), '#gris'), p((-8, 3, 0), (8, 12, 1), '#reja'), p((-8.2, 11.6, -0.2), (8.2, 12.6, 1.2), '#gris'), p((-8.2, 2.4, -0.2), (8.2, 3.4, 1.2), '#gris'),
         p((-0.6, 6, 1), (0.6, 7.2, 8), '#gris'), p((-2, 5.4, 8), (2, 8, 10), '#osc'), p((-1.4, 6, 7.6), (1.4, 7.4, 8), '#lambar', brillo='todo')]
    for s in (-1, 1):
        E += [p((s * 8, 3, 0), (s * 18, 12, 1), '#reja', rot=('y', -22.5 * s, (s * 8, 0, 0.5))), p((s * 8, 11.6, -0.2), (s * 18, 12.6, 1.2), '#gris', rot=('y', -22.5 * s, (s * 8, 0, 0.5))), p((s * 8, 2.4, -0.2), (s * 18, 3.4, 1.2), '#gris', rot=('y', -22.5 * s, (s * 8, 0, 0.5)))]
    modelo('barco_radar', NAV, E)
    # ---- las torres: la barbeta, la casamata y cada tubo
    E = ocho(p, 15, 0, 18, '#gris') + ocho(p, 15.6, 0, 1.6, '#somb') + ocho(p, 15.6, 16, 17.6, '#somb')
    modelo('barco_barbeta', NAV, E)
    E = ocho(p, 13.4, 0, 1.4, '#osc') + [p((-14.4, 1.4, -19), (14.4, 14.6, 6), '#gris'), p((-13.4, 1.4, 6), (13.4, 11.4, 11), '#gris'), p((-13.4, 11.2, 5.6), (13.4, 12.4, 11.6), '#gris', rot=('x', 22.5, (0, 11.4, 11))), p((-12.6, 14.6, -17), (12.6, 16.2, 4), '#gris', up='#techo'),
                                          p((-14.8, 1.2, -19.4), (14.8, 3, 6.4), '#aviso'), p((-11, 4, -21), (11, 13, -19), '#somb'), p((-9, 5.4, -21.6), (9, 11.6, -21), '#reja'), p((-10.6, 4.6, 11), (10.6, 11, 11.7), '#osc')]
    E += ocho(p, 3.4, 16.2, 17.6, '#somb', 'y', (6, -9)) + ocho(p, 2.4, 16.2, 20, '#gris', 'y', (-6, -4)) + [p((-8, 18, -2), (-4, 19.4, -1.4), '#vent', brillo='todo')]
    for s in (-1, 1):
        E += [p((s * 14.4, 3, -15), (s * 15.8, 13, 3), '#gris'), p((s * 14, 8.6, -13), (s * 20, 12.4, -8), '#gris'), p((s * 17.4, 8.2, -13.6), (s * 20.6, 12.8, -7.4), '#somb'), p((s * 17.8, 9.4, -7.6), (s * 20.2, 11.6, -7.2), '#cian', brillo='todo')]
    modelo('barco_torre', NAV, E)
    p = desde(8, 8, -16)
    E = [p((-4, -4, 8), (4, 4, 15), '#osc')] + ocho(p, 3, 12, 30, '#gris', 'z') + ocho(p, 3.5, 17, 19.4, '#somb', 'z') + ocho(p, 2.3, 30, 44, '#gris', 'z') + ocho(p, 2.7, 29, 31, '#somb', 'z') + ocho(p, 2.9, 43.4, 47.4, '#osc', 'z')
    E += [p((-1.6, -1.6, 47.2), (1.6, 1.6, 47.7), '#boca', south=fc('#boca', uv=[2, 2, 14, 14]))]
    modelo('barco_tubo', NAV, E)
    # ---- el cañón de popa: pedestal con escudo, y sus dos tubos
    p = desde(*BASE)
    E = ocho(p, 7, 0, 3, '#osc') + ocho(p, 5, 3, 10, '#gris') + [p((-8, 9, -5), (8, 11, 5), '#somb'), p((-8.4, 10, -3), (-6, 18, 3), '#gris'), p((6, 10, -3), (8.4, 18, 3), '#gris'),
                                                                 p((-9, 0.6, -23), (9, 2, -5), '#somb', up='#techo'), p((-3, 2, -22), (3, 3, -9), '#osc')]
    for s in (-1, 1):
        E += [p((s * 5.4, 4, 9), (s * 13, 27, 10.6), '#gris'), p((s * 12.6, 4, 9), (s * 21, 24, 10.6), '#gris', rot=('y', -22.5 * s, (s * 12.6, 0, 9.8))), p((s * 5.4, 2.6, 8.8), (s * 13, 4.4, 10.8), '#aviso'), p((s * 6, 8, 3), (s * 8, 10, 9.6), '#acero'), p((s * 8.6, 12, -4), (s * 12, 18, 2), '#oliva' if False else '#osc')]
    E += [p((-5.6, 20, 9), (5.6, 27, 10.6), '#gris'), p((-5.6, 4, 9), (5.6, 9, 10.6), '#gris'), p((-3, 22, 8.7), (3, 25, 10.9), '#vent', brillo='todo')]
    modelo('barco_popa', NAV, E)
    p = desde(8, 8, 0)
    E = [p((-6.6, -3, -7), (6.6, 3, 6), '#osc'), p((-2, -2, -8), (2, 2, -7), '#acero')]
    for s in (-1, 1):
        c = (s * 3.4, 0)
        E += ocho(p, 2, 6, 14, '#gris', 'z', c) + ocho(p, 1.3, 14, 27, '#acero', 'z', c) + ocho(p, 1.9, 26, 30, '#osc', 'z', c) + [p((s * 3.4 - 2.2, 3, -5), (s * 3.4 + 2.2, 6, 1), '#acero')]
    modelo('barco_popa_tubos', NAV, E)
    # ---- los antiaéreos: la tina en cubierta, la horquilla y el cañón rotativo con su radar
    p = desde(*BASE)
    E = ocho(p, 9, 0, 9.6, '#gris') + ocho(p, 9.5, 8.4, 10, '#somb') + ocho(p, 9.5, 0, 1.4, '#somb') + ocho(p, 8, 9.6, 10.1, '#osc')
    modelo('barco_tina', NAV, E)
    E = ocho(p, 5.4, 0, 2.4, '#osc') + dos_lados(p, (4.2, 2, -2.6), (5.8, 11, 2.6), '#gris') + dos_lados(p, (5.6, 7, -1.4), (6.6, 10, 1.4), '#osc')
    modelo('barco_aa', NAV, E)
    p = desde(8, 8, 8)
    E = [p((-4, -4, -6), (4, 4, 5), '#gris'), p((-3.6, 4, -5), (3.6, 13, 3), '#blanca')] + ocho(p, 3.6, 12.4, 15, '#blanca', 'y', (0, -1)) + ocho(p, 2.4, 15, 16.4, '#blanca', 'y', (0, -1)) + ocho(p, 2.2, 5, 9, '#osc', 'z') + ocho(p, 1.6, 9, 19, '#acero', 'z') + ocho(p, 2, 13, 14.2, '#osc', 'z') + ocho(p, 2, 19, 21.4, '#osc', 'z')
    E += [p((-2.6, 6, 3), (2.6, 11, 3.5), '#osc'), p((-1, 7.6, 3.4), (1, 9.4, 3.8), '#roja', brillo='todo'), p((-3, -6.4, -5), (3, -4, 3), '#osc')]
    modelo('barco_aa_tubos', NAV, E)
    # ---- los detalles de cubierta: el ancla, el molinete de proa y un bote
    E = [p((-0.9, -8, -0.9), (0.9, 5, 0.9), '#osc'), p((-3.4, 3, -0.7), (3.4, 4.4, 0.7), '#osc'), p((-5, -9.4, -1), (5, -7, 1), '#osc'), p((-1.6, 5, -0.5), (1.6, 7.4, 0.5), '#acero')] + dos_lados(p, (4, -9, -1.2), (6, -4, 1.2), '#osc', rot=('z', 22.5, (4.6, -8, 0)))
    modelo('barco_ancla', NAV, E)
    p = desde(*BASE)
    E = ocho(p, 3.4, -9, 9, '#somb', 'x', (0, 5)) + ocho(p, 4.4, -9, -7, '#osc', 'x', (0, 5)) + ocho(p, 4.4, 7, 9, '#osc', 'x', (0, 5)) + ocho(p, 4.4, -1, 1, '#osc', 'x', (0, 5)) + [p((-11, 0, -3), (-9, 7, 3), '#gris'), p((9, 0, -3), (11, 7, 3), '#gris')]
    E += dos_lados(p, (3.4, 0.2, 3), (4.6, 1.6, 16), '#osc') + dos_lados(p, (12, 0, 8), (14, 5, 10), '#somb') + dos_lados(p, (12, 0, 12), (14, 5, 14), '#somb') + dos_lados(p, (11.4, 5, 7.6), (14.6, 6, 10.4), '#osc') + dos_lados(p, (11.4, 5, 11.6), (14.6, 6, 14.4), '#osc')
    E += dos_lados(p, (0, 0, -16), (22, 7, -14.6), '#gris', rot=('y', 22.5, (0, 0, -15)))
    modelo('barco_proa', NAV, E)
    p = desde(8, 0, 8)
    E = [p((-4.4, 0, -11), (4.4, 1.4, 11), '#nar'), p((-5.4, 1.4, -12), (5.4, 6, 12), '#nar'), p((-4, 2, 12), (4, 6, 14.6), '#nar'), p((-4, 2, -14.6), (4, 6, -12), '#nar'), p((-2, 3, 14.6), (2, 6, 16), '#nar'), p((-5.8, 5, -12.4), (5.8, 6.4, 12.4), '#blanca'),
         p((-4.6, 6.4, -10), (4.6, 9, 10), '#nar'), p((-3, 9, -7), (3, 10.4, 7), '#nar'), p((-1, 10.4, -9), (1, 11.6, -8), '#acero'), p((-1, 9, 8), (1, 11.6, 9), '#acero')] + dos_lados(p, (4.5, 7, -7), (4.8, 8.6, 7), '#vent')
    modelo('barco_bote', NAV, E)


# ====================================================================== los barcos piratas
PIEL_P = ramp('#6b3f2a', '#875338', '#a56a49', '#bf825c', '#d49a72', '#e6b48c', '#f2caa5')
TELA_B = ramp('#8f8a7c', '#a9a493', '#c2bdaa', '#d8d3c0', '#eae6d6', '#f6f3e8')
MARINO = ramp('#121826', '#1b2437', '#25314a', '#31405e', '#405275', '#54688d')
GRANATE = ramp('#2f0a0e', '#470f14', '#61161c', '#7c1f26', '#982b31', '#b33e42')


def raya_tex():
    """La camiseta a rayas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            r = MARINO if (y // 2) % 2 else TELA_B
            t.px(x, y, R(r, int(2.6 + h2(x, y, 1931) * 1.6)))
    return t


def pano_tex(r, base, seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, int(base + (h2(x, y, seed) - 0.5) * 1.5 + 0.5 * math.sin(x * 0.9 + y * 0.35))))
    return t


def pelo_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ramp('#160d08', '#22150d', '#301e13', '#40291b', '#523625'), int(2 + (h2(x, y // 4, 1933) - 0.5) * 3 + (h2(x, y, 1934) > 0.8))))
    return t


def build_barcos_pirata():
    grande(tablon(ROBLE, 5, 1920), 'barco_roble'); grande(tablon(EBANO, 3, 1921, 6), 'barco_ebano')
    save(metal(ORO, 4, 1922), 'barco_oro'); save(farol_tex(), 'barco_farol')
    p = desde(*CENTRO)
    # el cañón: el tubo va de -7 a 15 mirando a +z, con el eje en los muñones
    E = ocho(p, 3.4, -7, 3, '#hierro', 'z') + ocho(p, 2.8, 3, 13, '#hierro', 'z') + ocho(p, 3.6, 12.4, 15, '#hierro', 'z') + ocho(p, 3.9, -7.6, -5.8, '#hierro', 'z') + ocho(p, 3.8, 2.2, 3.6, '#oro', 'z') + ocho(p, 1.4, -10, -7.6, '#hierro', 'z')
    E += [p((-1.6, -1.6, 14.9), (1.6, 1.6, 15.15), '#boca'), p((-5, -1, -1), (5, 1, 1), '#hierro')]
    for x in (-1, 1):
        E += [p((x * 3.6, -5, -8), (x * 5.2, 0.4, 3), '#roble'), p((x * 3.6, -5, 3), (x * 5.2, -2.4, 7), '#roble')]
        for z in (-6, 4):
            E += ocho(p, 2, x * 5.2 - (1.6 if x < 0 else 0), x * 5.2 + (1.6 if x > 0 else 0), '#ebano', 'x', (z, -5))
    E += [p((-3.6, -5, -8), (3.6, -3.6, 6), '#roble')]
    modelo('barco_canon', PIR, E)
    # un trozo de palo de tres bloques, con sus aros
    modelo('barco_palo', PIR, ocho(p, 3, -24, 24, '#roble') + ocho(p, 3.5, -14, -12, '#hierro') + ocho(p, 3.5, 8, 10, '#hierro') + ocho(p, 3.4, -2.4, -0.6, '#cuerda'))
    # la verga: el palo de través del que cuelga la vela; mide tres bloques y se estira
    E = [p((-14, -1.6, -1.6), (14, 1.6, 1.6), '#roble')]
    for x in (-1, 1):
        E += [p((x * 14, -1.2, -1.2), (x * 24, 1.2, 1.2), '#roble'), p((x * 9, -2, -2), (x * 10.2, 2, 2), '#cuerda'), p((x * 17, -1.7, -1.7), (x * 18.2, 1.7, 1.7), '#cuerda'), p((x * 1, -2.1, -2.1), (x * 2.6, 2.1, 2.1), '#cuerda')]
    modelo('barco_verga', PIR, E)
    # la cofa del vigía
    E = ocho(p, 13, -1.4, 0.4, '#roble') + ocho(p, 5, -5, -1.4, '#ebano')
    for g in range(8):
        a = g * math.pi / 4; x, z = 12 * math.cos(a), 12 * math.sin(a)
        E += [p((x - 0.8, 0.4, z - 0.8), (x + 0.8, 10, z + 0.8), '#roble')]
    for y in (4.6, 9.4):
        for m, n, o, q in ((-5.4, 5.4, 11.4, 12.4), (-5.4, 5.4, -12.4, -11.4)):
            E += [p((m, y, o), (n, y + 1.2, q), '#ebano'), p((o, y, m), (q, y + 1.2, n), '#ebano'), p((m, y, o), (n, y + 1.2, q), '#ebano', rot=('y', 45, (0, y, 0))), p((o, y, m), (q, y + 1.2, n), '#ebano', rot=('y', 45, (0, y, 0)))]
    modelo('barco_cofa', PIR, E)
    # el timón: rueda con ocho cabillas, en su pedestal; gira aparte
    E = ocho(p, 1.8, -1.6, 1.6, '#oro', 'z')
    for g in (0, 45):
        for f, t in (((-10, -0.6, -0.5), (10, 0.6, 0.5)), ((-0.6, -10, -0.5), (0.6, 10, 0.5))):
            E.append(p(f, t, '#roble', rot=('z', g, (0, 0, 0)) if g else None))
        for f, t in (((-3.2, 6.4, -0.9), (3.2, 8, 0.9)), ((-3.2, -8, -0.9), (3.2, -6.4, 0.9)), ((6.4, -3.2, -0.9), (8, 3.2, 0.9)), ((-8, -3.2, -0.9), (-6.4, 3.2, 0.9))):
            E.append(p(f, t, '#roble', rot=('z', g, (0, 0, 0)) if g else None))
    modelo('barco_rueda', PIR, E)
    b = desde(*BASE)
    modelo('barco_pedestal', PIR, [b((-3, 0, -2), (3, 14, 2), '#ebano'), b((-4, 0, -3), (4, 1.6, 3), '#roble'), b((-3.6, 13, -2.6), (3.6, 15, 2.6), '#roble'), b((-1.4, 9, 2), (1.4, 12, 2.6), '#oro')])
    # el farol de popa
    E = [b((-1, 0, -1), (1, 6, 1), '#hierro'), b((-4, 6, -4), (4, 7.4, 4), '#oro'), b((-3.2, 7.4, -3.2), (3.2, 15, 3.2), '#farol', brillo='todo'), b((-4.4, 15, -4.4), (4.4, 16.4, 4.4), '#oro'), b((-2.8, 16.4, -2.8), (2.8, 18.4, 2.8), '#oro'), b((-0.8, 18.4, -0.8), (0.8, 21, 0.8), '#oro')]
    for x in (-3.8, 3):
        for z in (-3.8, 3):
            E.append(b((x, 7.4, z), (x + 0.8, 15, z + 0.8), '#oro'))
    modelo('barco_farol', PIR, E)
    # el mascarón de proa: una calavera dorada con los ojos encendidos; el cuello sale de (0, 0, 0) hacia +z
    E = [p((-2.4, -3, -8), (2.4, 2.4, 2), '#roble'), p((-3.2, -1, -3), (3.2, 1.4, -1), '#oro'), p((-4.6, -2.4, 1), (4.6, 5.6, 9.4), '#oro'), p((-3.8, 5.6, 2), (3.8, 6.8, 8.4), '#oro'), p((-3.4, -5.4, 3), (3.4, -2.4, 8.6), '#oro'), p((-3.6, -2.6, 9), (3.6, -1.8, 9.6), '#boca'),
         p((-0.8, -0.6, 9.2), (0.8, 1, 9.6), '#boca')]
    for x in (-1, 1):
        E += [p((x * 1, 1.2, 9.2), (x * 3.8, 4, 9.55), '#roja'), p((x * 1.7, 1.9, 9.4), (x * 3.1, 3.3, 9.7), '#ojo', brillo='todo'), p((x * 4.4, -1.4, 2), (x * 5, 3, 7), '#oro')]
    for x in (-2.4, -0.8, 0.8, 2.4):
        E.append(p((x - 0.55, -3.6, 8.5), (x + 0.55, -2.2, 9), '#hueso'))
    modelo('barco_mascaron', dict(PIR, ojo='luz_roja', hueso='pirata_hueso'), E)
    # barriles, balas apiladas y el cofre del botín
    E = ocho(b, 6, 0, 15, '#roble', 'y', (-7, -4)) + ocho(b, 6.4, 3, 4.4, '#hierro', 'y', (-7, -4)) + ocho(b, 6.4, 10.6, 12, '#hierro', 'y', (-7, -4)) + ocho(b, 5, 0, 12, '#roble', 'y', (5, -7)) + ocho(b, 5.4, 2.4, 3.6, '#hierro', 'y', (5, -7)) + ocho(b, 5.4, 8.4, 9.6, '#hierro', 'y', (5, -7))
    for x, y, z in ((2, 0, 4), (6, 0, 4), (10, 0, 4), (4, 3.2, 4), (8, 3.2, 4), (6, 6.4, 4)):
        E += ocho(b, 2, y, y + 4, '#hierro', 'y', (x, z)) + [b((x - 1.4, y + 0.6, z - 2.2), (x + 1.4, y + 3.4, z + 2.2), '#hierro')]
    modelo('barco_barriles', PIR, E)
    modelo('barco_cofre', PIR, [b((-8, 0, -5), (8, 8, 5), '#roble'), b((-8, 8, -5), (8, 9, 5), '#oro'), b((-7, 8.4, -4), (7, 10.4, 4), '#oro'), b((-3, 10, -2), (4, 12, 3), '#oro'), b((-8, 8.6, -7), (8, 18, -4), '#roble', rot=('x', -22.5, (0, 9, -5))), b((-8.4, 0, -5.4), (-6, 8.4, 5.4), '#hierro'), b((6, 0, -5.4), (8.4, 8.4, 5.4), '#hierro'),
                                b((-1.4, 4, 5), (1.4, 8, 5.8), '#oro')])
    # la escala de cuerda (los obenques): una red que se dibuja estirada
    from barcos import azar
    im, u, v = _lienzo(64, 64)
    im[..., 3] = np.where((u % 16 < 2) | (v % 8 < 1.5), 255, 0); _pon(im, u >= 0, (126, 102, 70), 0.75 + 0.4 * azar(u, v, 80)); _pon(im, u % 16 < 2, (92, 72, 48), 0.8 + 0.4 * azar(u, v // 2, 81)); _guardar(im, 'entity/barco/jarcia')


def build_piratas():
    """Los piratas, por piezas como los demás: el de sable, el del trabuco y el capitán."""
    save(piel_tex(), 'pirata_piel'); save(raya_tex(), 'pirata_raya'); save(pano_tex(GRANATE, 3, 1935), 'pirata_rojo'); save(pano_tex(MARINO, 2, 1936), 'pirata_azul'); save(pano_tex(TELA_B, 3, 1937), 'pirata_blanco')
    save(pano_tex(ramp('#1d130c', '#2b1c12', '#3b281a', '#4d3524', '#61452f'), 2, 1938), 'pirata_cuero'); save(pelo_tex(), 'pirata_pelo'); save(pano_tex(ramp('#a39a7f', '#bfb698', '#d8d0b4', '#ece6cf', '#f8f4e4'), 3, 1939), 'pirata_hueso')
    P = {'piel': 'pirata_piel', 'raya': 'pirata_raya', 'rojo': 'pirata_rojo', 'azul': 'pirata_azul', 'blanco': 'pirata_blanco', 'cuero': 'pirata_cuero', 'pelo': 'pirata_pelo', 'hueso': 'pirata_hueso', 'oro': 'barco_oro', 'hierro': 'acero_oscuro', 'acero': 'chapa_blanca', 'filo': 'chapa_blanca',
         'osc': 'grafito', 'boca': 'boca', 'madera': 'barco_roble', 'ojo': 'luz_roja', 'particle': 'pirata_rojo'}
    E = pieza
    def cara(ancho=0, parche=False, ojo_rojo=False):
        # la cabeza va de x 4 a 12, y 8 a 16 (el cuello en y 8)
        l = [E((4.2, 8, 4.2), (11.8, 15.4, 11.8), '#piel'), E((7.2, 10.2, 11.6), (8.8, 12, 13), '#piel'), E((5, 12, 11.7), (6.8, 13, 12), '#blanco'), E((9.2, 12, 11.7), (11, 13, 12), '#blanco'), E((5.8, 12, 11.9), (6.5, 13, 12.1), '#osc'),
             E((9.6, 12, 11.9), (10.3, 13, 12.1), '#osc'), E((4.6, 13.2, 11.6), (7, 13.9, 12.2), '#pelo'), E((9, 13.2, 11.6), (11.4, 13.9, 12.2), '#pelo'), E((3.6, 10.6, 7), (4.4, 13, 9), '#piel'), E((11.6, 10.6, 7), (12.4, 13, 9), '#piel')]
        if parche:
            l += [E((4.6, 11.6, 11.8), (7.2, 13.6, 12.4), '#osc'), E((4, 13.4, 4), (12, 14, 12.05), '#osc')]
        return l
    # ---- las piernas: una normal y, para el capitán, la de palo
    pie = [E((6, -5, 5.6), (10, -2.2, 11.4), '#cuero'), E((6.2, -2.6, 6.2), (9.8, 1.6, 9.8), '#cuero'), E((5.8, 1, 5.8), (10.2, 2.4, 10.2), '#cuero'), E((6.4, 2, 6.4), (9.6, 8.6, 9.6), '#azul')]
    modelo('pirata_pierna', P, pie)
    modelo('pirata_pierna_capitan', P, [E((5.8, -5, 5.4), (10.2, -2, 11.8), '#cuero'), E((6, -2.4, 6), (10, 3.6, 10), '#cuero'), E((5.6, 3, 5.6), (10.4, 5, 10.4), '#cuero'), E((6.2, 4.6, 6.2), (9.8, 8.6, 9.8), '#blanco'), E((7, -3.6, 11.6), (9, -2.2, 12.1), '#oro')])
    # ---- los cuerpos (la cadera en y 8: el torso va de 8 a 20)
    torso = [E((4.4, 8, 5.8), (11.6, 19.6, 10.2), '#raya'), E((4, 7, 5.4), (12, 9.4, 10.6), '#cuero'), E((7, 7, 10.4), (9, 9.2, 11), '#oro'), E((6.6, 19.4, 6.6), (9.4, 21, 9.4), '#piel'),
             E((3.8, 9, 5.5), (6.4, 20, 10.5), '#cuero'), E((9.6, 9, 5.5), (12.2, 20, 10.5), '#cuero'), E((3.8, 9, 5), (12.2, 20, 6.4), '#cuero'), E((3.6, 11, 10.3), (12.4, 12.6, 10.8), '#osc', rot=giro('z', -22.5, (8, 12, 10.5)))]
    modelo('pirata_cuerpo', P, torso + [E((11.6, 4, 6.6), (12.8, 9, 8.6), '#osc')])
    # cartuchera y barril de pólvora a la espalda
    modelo('pirata_cuerpo_trabuco', P, [E((4.4, 8, 5.8), (11.6, 19.6, 10.2), '#blanco'), E((4, 7, 5.4), (12, 9.4, 10.6), '#rojo'), E((11.4, 3.4, 9.4), (13, 9, 10.8), '#rojo'), E((6.6, 19.4, 6.6), (9.4, 21, 9.4), '#piel'), E((3.8, 13, 5.5), (12.2, 20, 6.4), '#azul'),
                                        E((3.8, 9, 5.5), (5.8, 20, 10.5), '#azul'), E((10.2, 9, 5.5), (12.2, 20, 10.5), '#azul'), E((3.6, 13, 10.3), (12.4, 14.8, 11), '#cuero', rot=giro('z', 22.5, (8, 14, 10.5))), E((5, 9.6, 0.8), (11, 18.4, 5.6), '#madera'), E((4.7, 11, 0.5), (11.3, 12, 5.8), '#hierro'),
                                        E((4.7, 16, 0.5), (11.3, 17, 5.8), '#hierro')] + [E((x, 13 + (x - 5) * 0.4, 10.9), (x + 0.9, 15 + (x - 5) * 0.4, 11.8), '#hueso') for x in (5, 6.6, 8.2, 9.8)])
    # el capitán: casaca larga con botones y charreteras de oro
    cas = [E((4.2, 8, 5.6), (11.8, 19.6, 10.4), '#blanco'), E((3.4, 6, 5), (6.4, 20.4, 11), '#rojo'), E((9.6, 6, 5), (12.6, 20.4, 11), '#rojo'), E((3.4, 6, 4.6), (12.6, 20.4, 6.4), '#rojo'), E((3.8, 7.4, 5.2), (12.2, 9.6, 11.2), '#cuero'), E((6.8, 7.2, 11), (9.2, 9.8, 11.7), '#oro'),
           E((6.6, 19.4, 6.6), (9.4, 21, 9.4), '#piel'), E((6.4, 15.6, 10.2), (9.6, 20, 11.4), '#blanco'), E((3.2, -1.6, 4.8), (6, 6.4, 6.6), '#rojo'), E((10, -1.6, 4.8), (12.8, 6.4, 6.6), '#rojo'), E((6, -1.6, 4.4), (10, 6.4, 5.4), '#rojo'), E((3, -2, 4.6), (13, -0.8, 6.8), '#oro'),
           E((1.8, 18.8, 5.4), (5, 20.8, 10.6), '#oro'), E((11, 18.8, 5.4), (14.2, 20.8, 10.6), '#oro')]
    cas += [E((x, y, 10.9), (x + 1, y + 1, 11.5), '#oro') for x in (5, 10) for y in (10.6, 13, 15.4, 17.8)]
    modelo('pirata_cuerpo_capitan', P, cas)
    # ---- las cabezas: pañuelo rojo; gorro de lana y barba; y el sombrero de tres picos
    modelo('pirata_cabeza', P, cara(parche=True) + [E((3.8, 13.8, 3.8), (12.2, 16.6, 12.2), '#rojo'), E((4.6, 16.4, 4.6), (11.4, 17.4, 11.4), '#rojo'), E((11.4, 12.4, 3), (13.4, 15, 4.6), '#rojo'), E((12, 9, 2.8), (13.2, 12.6, 4), '#rojo', rot=giro('z', -22.5, (12.6, 12.4, 3.4))), E((3.4, 9.6, 7.6), (3.9, 10.8, 8.4), '#oro')])
    modelo('pirata_cabeza_trabuco', P, cara() + [E((3.8, 14, 3.8), (12.2, 15.6, 12.2), '#raya'), E((4.4, 15.4, 4.4), (11.6, 18, 11.6), '#azul'), E((6, 17.8, 5), (10.4, 19, 9.6), '#azul'), E((4.6, 6.8, 9.6), (11.4, 10.2, 12.6), '#pelo'), E((4, 8.6, 6), (4.8, 13.6, 11.8), '#pelo'), E((11.2, 8.6, 6), (12, 13.6, 11.8), '#pelo'),
                                          E((6, 10.1, 11.8), (10, 10.8, 12.8), '#pelo')])
    som = [E((2.4, 14.6, 2.4), (13.6, 15.6, 13.6), '#osc'), E((4, 15.4, 4), (12, 19.4, 12), '#osc'), E((1.8, 15, 12.4), (14.2, 19.4, 13.6), '#osc', rot=giro('x', -22.5, (8, 15, 13))), E((1.8, 18.8, 12.3), (14.2, 19.8, 13.8), '#oro', rot=giro('x', -22.5, (8, 15, 13)))]
    for x, g in ((2.4, 22.5), (13.6, -22.5)):
        som += [E((min(x, x + (1 if x > 8 else -1)), 15, 2.4), (max(x, x + (1 if x > 8 else -1)), 19, 13.4), '#osc', rot=giro('z', g, (x, 15, 8))), E((min(x, x + (1.2 if x > 8 else -1.2)), 18.6, 2.2), (max(x, x + (1.2 if x > 8 else -1.2)), 19.5, 13.6), '#oro', rot=giro('z', g, (x, 15, 8)))]
    som += [E((6.4, 16, 13.6), (9.6, 18.6, 14.2), '#hueso', rot=giro('x', -22.5, (8, 15, 13))), E((11.4, 17, 5), (12.6, 24, 7), '#blanco', rot=giro('x', 22.5, (12, 17, 6))), E((11.5, 23, 2.6), (12.5, 26, 6), '#blanco', rot=giro('x', 22.5, (12, 17, 6)))]
    modelo('pirata_cabeza_capitan', P, cara(parche=True) + som + [E((4.4, 3.4, 10), (11.6, 10, 12.8), '#pelo'), E((5.6, 1, 10.4), (10.4, 3.6, 12.4), '#pelo'), E((5, 3, 12.6), (5.9, 5, 13.2), '#oro'), E((10.1, 3, 12.6), (11, 5, 13.2), '#oro'), E((3.9, 7, 5.4), (4.7, 14.4, 12), '#pelo'), E((11.3, 7, 5.4), (12.1, 14.4, 12), '#pelo'),
                                                                E((5.2, 10, 11.8), (10.8, 10.9, 13), '#pelo')])
    # ---- los brazos (el hombro en y 8, apuntando a +z)
    def brazos(manga, puno):
        return [E((1.8, 5.8, 6), (4.6, 9.4, 10), manga), E((11.4, 5.8, 6), (14.2, 9.4, 10), manga), E((2, 4, 7), (4.4, 7, 14), manga), E((11.6, 4, 7), (14, 7, 13.4), manga), E((1.8, 3.8, 13), (4.6, 7.2, 14.6), puno), E((2.2, 4.2, 14.4), (4.4, 6.6, 16.6), '#piel')]
    # el sable: hoja curva a trozos, guarda dorada
    sable = [E((2.5, 3, 15), (3.9, 7.4, 16.2), '#cuero'), E((2.2, 7.4, 13.8), (4.2, 8.4, 17.6), '#oro'), E((2.2, 3, 17), (4.2, 8, 17.8), '#oro'), E((2.9, 8.4, 14.6), (3.5, 15, 16.8), '#filo'), E((2.9, 14.6, 15), (3.5, 20.4, 17.2), '#filo', rot=giro('x', 22.5, (3.2, 14.6, 16))), E((2.95, 20, 16), (3.45, 24, 17.8), '#filo', rot=giro('x', 22.5, (3.2, 14.6, 16)))]
    mano = [E((11.8, 4.2, 13), (14, 6.6, 15.2), '#piel')]
    modelo('pirata_brazos', P, brazos('#raya', '#cuero') + sable + mano)
    # el trabuco, con las dos manos: la boca se abre como una trompeta
    trab = [E((3.6, 4, 9), (6, 7, 14), '#madera'), E((3.8, 2.4, 6), (5.8, 5.4, 9.6), '#madera'), E((3.8, 4.6, 13.6), (5.8, 6.4, 21), '#madera'), E((4, 5.8, 13), (5.6, 7.4, 24), '#oro'), E((3.6, 5.4, 23), (6, 7.8, 25), '#oro'), E((3, 4.8, 24.8), (6.6, 8.4, 26.8), '#oro'), E((3.6, 5.4, 26.7), (6, 7.8, 27), '#boca'),
            E((4.4, 7.2, 12.6), (5.2, 9, 13.8), '#hierro', rot=giro('x', -22.5, (4.8, 7.2, 13.2))), E((4.2, 2.6, 13), (5.4, 4, 14.8), '#hierro')]
    modelo('pirata_brazos_trabuco', P, brazos('#blanco', '#azul')[:5] + [E((2.2, 4.2, 11.6), (4.4, 6.6, 13.8), '#piel'), E((9.4, 3.8, 11.6), (11.8, 6.2, 18.4), '#blanco', rot=giro('y', -22.5, (12, 5, 12))), E((5.6, 3.8, 17.4), (8, 6, 19.4), '#piel')] + trab)
    # el capitán: sable en una mano y, en la otra, el garfio
    garfio = [E((11.2, 3.6, 12.8), (14.4, 7.2, 14.4), '#oro'), E((12.2, 4.8, 14.4), (13.4, 6, 17), '#acero'), E((12.2, 4.8, 16.6), (13.4, 9.4, 17.8), '#acero'), E((12.2, 8.6, 14.6), (13.4, 9.8, 17.2), '#acero')]
    modelo('pirata_brazos_capitan', P, brazos('#rojo', '#oro') + sable + garfio)


def piel_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(PIEL_P, int(3.4 + (h2(x, y, 1932) - 0.5) * 1.4 - (y > 11) * 0.5)))
    return t


# ====================================================================== cómo van montados (lo mismo que client/BarcoPirataRenderer.java)
MONTAJE = {
    # palos: (x, y del pie, z, alto, inclinación); vergas: (y, z, largo); velas: (tela, y, z, ancho arriba, ancho abajo, alto, hincha)
    'balandra': dict(palos=[(0, 1.7, 0.8, 9.2, 0), (0, 2.7, 4.9, 3.6, -68)], vergas=[(9.2, 0.8, 4), (5.2, 0.8, 4.9)], velas=[('vela_calavera', 9.05, 1.15, 3.7, 4.6, 3.8, 0.75)],
                     foques=[((0, 9.6, 0.5), (0, 3.1, 0.5), (0, 3.4, -5), 0.35), ((0, 5.2, 1.7), (0, 4.1, 7.9), (0, 3.2, 4.4), 0.2)], jarcias=[(0.8, 1.55, 2.25, 0.8, 8.2)], canones=(1.53, 1.12, (-1.6, 0, 1.6)),
                     timon=(2.35, -4.2), faroles=[(0, 3, -5.35)], mascaron=(2.7, 5.5), banderas=[(0, 10.9, 0.8, 1.7, 1.1)], cofa=None, barriles=(-0.6, 1.7, -2.4), cofre=(0.55, 2.35, -3.7)),
    'galeon': dict(palos=[(0, 4.2, -5.2, 7.6, 0), (0, 2.9, 0.6, 13.4, 0), (0, 3.9, 5.4, 10, 0), (0, 4.8, 8.9, 5.6, -66)], vergas=[(14.1, 0.6, 4.9), (10, 0.6, 7), (12.6, 5.4, 4), (9.2, 5.4, 5.5)],
                   velas=[('vela', 13.95, 1, 4.6, 5.8, 3.5, 0.7), ('vela_calavera', 9.85, 1.05, 6.6, 7, 4.9, 1), ('vela', 12.45, 5.8, 3.7, 4.6, 2.9, 0.55), ('vela', 9.05, 5.85, 5.1, 5.5, 3.7, 0.75)],
                   foques=[((0, 11.2, -5.5), (0, 6.6, -5.5), (0, 7.4, -9.9), 0.3), ((0, 9.4, 6.95), (0, 7, 13.7), (0, 5.4, 9.4), 0.3)], jarcias=[(0.6, 2.62, 3.6, 0.7, 12.4), (5.4, 2.35, 4.65, 0.6, 11)], canones=(2.1, 2.3, (-5.6, -3.2, -1.6, 0, 1.6, 3.2)),
                   timon=(5.7, -8.1), faroles=[(-1.4, 6.55, -9.75), (1.4, 6.55, -9.75), (0, 6.6, -9.85)], mascaron=(4.55, 9.75), banderas=[(0, 16.3, 0.6, 2.5, 1.6), (0, 13.9, 5.4, 1.5, 1)], cofa=(11.2, 0.6), barriles=(1.3, 2.9, -2.4), cofre=(-1.2, 2.9, -2.6)),
}


def _tela(nombre):
    return np.asarray(Image.open(f'{px.OUT}/textures/entity/barco/{nombre}.png').convert('RGBA')).astype(float)


def montar_pirata(cual, m):
    d, E = MONTAJE[cual], []
    for x, y, z, alto, g in d['palos']:
        from render import rot_matrix
        G = rot_matrix('x', -g); n = max(1, math.ceil(alto / 3))
        for i in range(n):
            E.extend(_caras('barco_palo', (8, 8, 8), np.array([x, y, z]) + G @ np.array([0, (i + 0.5) * alto / n, 0]), G @ np.diag([1 - 0.05 * i, alto / n / 3, 1 - 0.05 * i])))
    for y, z, l in d['vergas']:
        E.extend(_caras('barco_verga', (8, 8, 8), (0, y, z + 0.28), np.diag([l / 3, 1, 1])))
    for tela, y, z, a, b, h, hincha in d['velas']:
        im, n = _tela(tela), 6
        q = lambda u, v: ((u - 0.5) * (a + (b - a) * v), y - v * h, z + 0.28 + hincha * math.sin(u * math.pi) * math.sin(v * math.pi * 0.86))
        for i in range(n):
            for j in range(n):
                E.append(([q((i + s) / n, (j + t) / n) for s, t in ((0, 0), (1, 0), (1, 1), (0, 1))], [((i + s) / n, (j + t) / n) for s, t in ((0, 0), (1, 0), (1, 1), (0, 1))], im, 0))
    im = _tela('vela')
    for a, b, c, _ in d['foques']:
        E.append(([a, b, c, a], [(0, 0), (0, 1), (1, 1), (1, 0)], im, 0)); E.append(([a, a, b, c], [(0, 0), (0, 0), (0, 1), (1, 1)], im, 0))
    im = _tela('jarcia')
    for z, x, y, ancho, arriba in d['jarcias']:
        for s in (-1, 1):
            E.append(([(s * 0.2, arriba, z - 0.15), (s * 0.2, arriba, z + 0.15), (s * x, y, z + ancho), (s * x, y, z - ancho)], [(0.4, 0), (0.6, 0), (1, 1), (0, 1)], im, 0))
    y, x, zs = d['canones']
    for z in zs:
        for s in (-1, 1):
            m('barco_canon', (8, 8, 8), (s * (x + 0.0), y + 0.45, z), s * 90)
    y, z = d['timon']; m('barco_pedestal', (8, -16, 8), (0, y, z)); m('barco_rueda', (8, 8, 8), (0, y + 1, z + 0.24))
    for f in d['faroles']:
        m('barco_farol', (8, -16, 8), f)
    y, z = d['mascaron']; m('barco_mascaron', (8, 8, 8), (0, y, z), 0, -22)
    im = _tela('bandera_pirata')
    for x, y, z, a, h in d['banderas']:
        E.append(([(x, y, z), (x, y, z - a), (x, y - h, z - a), (x, y - h, z)], [(0, 0), (1, 0), (1, 1), (0, 1)], im, 0))
    if d['cofa']:
        m('barco_cofa', (8, 8, 8), (0, *d['cofa']))
    m('barco_barriles', (8, -16, 8), d['barriles']); m('barco_cofre', (8, -16, 8), d['cofre'], 25)
    return E


def _caras(n, piv, d, M):
    import barcos
    return barcos.caras_modelo(n, piv, d, M)


def piezas_de(cual, giros=(20, -15, 200, 60, -60), alzas=(6, 12, 25, 35, 50)):
    """Las piezas de cajas de un barco montado, para verlo (igual que en client/BarcoGuerraRenderer.java)."""
    import barcos
    from render import rot_matrix
    B, C, E = (8, -16, 8), (8, 8, 8), []
    m = lambda n, piv, d, g=0, a=0: E.extend(barcos.caras_modelo(n, piv, d, rot_matrix('y', g) @ rot_matrix('x', -a)))
    if cual != 'guerra':
        return E + montar_pirata(cual, m)
    m('barco_caseta', B, (0, 2.15, -0.6)); m('barco_puente', B, (0, 3.42, -0.6)); m('barco_popa_caseta', B, (0, 2.15, -3.5)); m('barco_chimenea', B, (0, 3.08, -3.2))
    m('barco_mastil', B, (0, 3.42, -1.72)); m('barco_mastil_alto', B, (0, 6.4, -1.97)); m('barco_radar', B, (0, 6, -1.4), 30); m('barco_proa', B, (0, 2.58, 6.7))
    for s in (-1, 1):
        m('barco_bote', (8, 0, 8), (s * 1.62, 2.72, -3.3)); m('barco_tina', B, (s * 1.78, 2.13, -0.7)); m('barco_ancla', C, (s * 1.32, 2.4, 7.15), -s * 20)
        i = 3 if s > 0 else 4
        m('barco_aa', B, (s * 1.78, 2.75, -0.7), giros[i]); m('barco_aa_tubos', C, (s * 1.78, 2.75 + 0.55, -0.7), giros[i], alzas[i])
    for i, (y, z) in enumerate(((2.65, 4.6), (3.45, 2))):
        m('barco_barbeta', (8, 2, 8), (0, y, z)); m('barco_torre', B, (0, y, z), giros[i])
        for s in (-1, 1):
            d = np.array([s * 0.4, 0.6, 0]) @ rot_matrix('y', giros[i]).T
            m('barco_tubo', (8, 8, -16), d + np.array([0, y, z]), giros[i], alzas[i])
    m('barco_popa', B, (0, 2.2, -6.8), giros[2]); m('barco_popa_tubos', (8, 8, 0), (0, 2.2 + 0.95, -6.8), giros[2], alzas[2])
    return E


# ====================================================================== telas, mástiles y espuma
def _guardar(im, ruta):
    f = f'{px.OUT}/textures/{ruta}.png'
    os.makedirs(os.path.dirname(f), exist_ok=True)
    Image.fromarray(np.clip(im, 0, 255).astype(np.uint8), 'RGBA').save(f)


def _lienzo(w, h):
    v, u = np.mgrid[0:h, 0:w]
    im = np.zeros((h, w, 4)); im[..., 3] = 255
    return im, u, v


def _pon(im, donde, rgb, f=1.0):
    im[..., :3] = np.where(donde[..., None], np.array(rgb, float) * (f[..., None] if isinstance(f, np.ndarray) else f), im[..., :3])


def _calavera(im, u, v, cx, cy, e, hueso=(226, 220, 202), hondo=(16, 13, 14)):
    """Una calavera con dos sables cruzados detrás; e: su escala (a 1 mide unos 16 píxeles de ancho)."""
    x, y = (u - cx) / e, (v - cy) / e
    luz = np.clip(1.02 - 0.012 * (x + y), 0.7, 1.1)
    # los sables: hoja curva, guarda y puño
    for s in (-1, 1):
        a = x * s; t_ = (a + y - 4) / math.sqrt(2); n = (y - 4 - a) / math.sqrt(2) + 0.02 * (t_ + 2) ** 2 - 0.6
        _pon(im, (np.abs(n) < 1.0 - np.clip(-t_ - 15, 0, 9) * 0.16) & (t_ > -21) & (t_ < 8), (176, 186, 194), np.where(n < -0.1, 1.18, 0.78))
        _pon(im, (np.abs(t_ - 8.4) < 0.8) & (np.abs(n) < 2.4), (214, 162, 51)); _pon(im, (t_ > 9) & (t_ < 12.4) & (np.abs(n) < 0.9), (92, 52, 30))
    craneo = (x / 8) ** 2 + ((y + 3.2) / 7) ** 2 < 1
    mandibula = (np.abs(x) < 4.6 - (y > 6.4) * 0.9) & (y > 1.5) & (y < 7.6)
    borde = ((x / 9.1) ** 2 + ((y + 3.2) / 8.1) ** 2 < 1) | ((np.abs(x) < 5.7) & (y > 0) & (y < 8.7))
    _pon(im, borde, hondo); _pon(im, craneo | mandibula, hueso, luz)
    _pon(im, ((np.abs(x) - 3.3) / 2.3) ** 2 + ((y + 2) / 2.2) ** 2 < 1, hondo)
    _pon(im, (np.abs(x) < 1.25 - (y < 1.6) * 0.5) & (y > 0.6) & (y < 2.7), hondo)
    _pon(im, mandibula & (y > 4) & ((np.abs(np.mod(x + 0.45, 1.9) - 0.45) < 0.34) | (np.abs(y - 5.5) < 0.36)), hondo)


def build_telas():
    from barcos import azar, nube
    # la bandera de la casa: azul marino con la franja cian y el rayo
    im, u, v = _lienzo(64, 40)
    k = 0.94 + 0.12 * nube(u, v, 7, 61) - 0.06 * ((u + v) % 2)
    _pon(im, u >= 0, (24, 46, 74), k)
    d = u * 0.62 + v
    _pon(im, (np.abs(d - 40) < 11), (232, 240, 244), k); _pon(im, (np.abs(d - 40) < 8.5), (40, 184, 206), k)
    rayo = [(36, 5), (22, 22), (30, 22), (26, 35), (42, 17), (33, 17), (40, 5)]
    m = Image.new('L', (64, 40)); from PIL import ImageDraw as ID
    ID.Draw(m).polygon(rayo, fill=255); r = np.asarray(m) > 0
    b = np.zeros_like(r)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)):
        b |= np.roll(np.roll(r, dx, 1), dy, 0)
    _pon(im, b, (18, 30, 48)); _pon(im, r, (252, 222, 92), np.where(u + v < 50, 1.02, 0.9))
    _pon(im, u < 2, (206, 212, 214)); _guardar(im, 'entity/barco/bandera')
    # la pirata: negra, con la calavera y el borde hecho jirones
    im, u, v = _lienzo(64, 40)
    _pon(im, u >= 0, (26, 23, 26), 0.8 + 0.5 * nube(u, v, 6, 62)); _calavera(im, u, v, 30, 20, 1.15)
    roto = 63 - 7 * azar(v // 3, 3, 63) - 2 * azar(v, 4, 63)
    im[..., 3] = np.where((u > roto) | (nube(u, v, 3, 64) > 0.93) & (u > 40), 0, 255); _guardar(im, 'entity/barco/bandera_pirata')
    # las velas: paños verticales cosidos, a rayas rojas y crudas, y la grande negra con la calavera
    for nombre in ('vela', 'vela_calavera'):
        im, u, v = _lienzo(96, 96)
        k = 0.86 + 0.2 * nube(u, v, 14, 65) + 0.05 * (azar(u, v, 66) - 0.5) - 0.12 * (u % 12 == 0) + 0.05 * (u % 12 == 1) - 0.1 * (v % 32 == 0) - 0.1 * np.clip((v - 80) / 16, 0, 1)
        if nombre == 'vela':
            _pon(im, u >= 0, (206, 192, 160), k); _pon(im, (u // 12) % 2 == 0, (126, 28, 26), k)
        else:
            _pon(im, u >= 0, (40, 35, 38), k * 1.05); _calavera(im, u, v, 47.5, 46, 2.5)
        # remiendos y costuras
        for a, b_, w, h in ((14, 68, 11, 9), (70, 16, 9, 12)):
            q = (u >= a) & (u < a + w) & (v >= b_) & (v < b_ + h); f = q & ((u == a) | (u == a + w - 1) | (v == b_) | (v == b_ + h - 1))
            _pon(im, q, (150, 128, 92), k); _pon(im, f & ((u + v) % 2 == 0), (60, 46, 34))
        _pon(im, (v < 2) | (v > 93) | (u < 2) | (u > 93), (92, 72, 48), 0.9 + 0.2 * ((u + v) % 3 == 0))
        im[..., 3] = np.where((v > 91 - 5 * azar(u // 4, 1, 67)) & (nube(u, v, 4, 68) > 0.6), 0, 255); _guardar(im, 'entity/barco/' + nombre)
    im, u, v = _lienzo(8, 64)
    _pon(im, u >= 0, (126, 92, 58), 0.72 + 0.4 * np.sin((u + 0.5) / 8 * math.pi) + 0.14 * (azar(u, v // 5, 69) - 0.5)); _pon(im, v % 21 < 2, (166, 142, 104)); _guardar(im, 'entity/barco/asta')
    # la espuma: a la izquierda, agua revuelta; a la derecha, la cresta de la ola que abre la proa. Se repite hacia abajo.
    im, u, v = _lienzo(128, 128)
    def rep(tam, sem):
        # ruido que empalma arriba con abajo
        f = v / 128
        return nube(u, v, tam, sem) * (1 - f) + nube(u, v - 128, tam, sem) * f
    n = 0.5 * rep(11, 70) + 0.32 * rep(5, 71) + 0.18 * rep(2.3, 72)
    x = (u % 64 + 0.5) / 64
    burbujas = np.clip((n - 0.4) * 5, 0, 1)
    popa = burbujas * np.clip(np.sin(x * math.pi) * 1.7, 0, 1); cresta = np.clip((n - 0.3) * 4.5, 0, 1) * np.clip(x * 9, 0, 1) * np.clip(1.15 - x, 0, 1) ** 1.6 * 1.25
    im[..., :3] = 236 + 19 * n[..., None]; im[..., 3] = 235 * np.clip(np.where(u < 64, popa, cresta), 0, 1); _guardar(im, 'luz/espuma')


def icono_barco(cual, nombre, yaw=48, pitch=20, lado=32):
    """El barco montado, en pequeño."""
    import barcos
    im = np.asarray(barcos.pintar(barcos.montado(cual), 700, 700, yaw, pitch, 32, (0, 3, 0), fondo=(255, 0, 255), agua=False)).astype(int)
    a = np.where((im[..., 0] == 255) & (im[..., 1] == 0) & (im[..., 2] == 255), 0, 255)
    im = Image.fromarray(np.dstack([im, a]).astype(np.uint8), 'RGBA'); im = im.crop(im.getchannel('A').getbbox())
    k = lado / max(im.size); q = np.array(im.convert('RGBa').resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX).convert('RGBA'))
    q[..., 3] = np.where(q[..., 3] > 100, 255, 0); q[..., :3] = np.clip((q[..., :3].astype(float) - 60) * 1.3 + 78, 0, 255)
    w = Image.new('RGBA', (lado, lado)); w.paste(Image.fromarray(q, 'RGBA'), ((lado - q.shape[1]) // 2, (lado - q.shape[0]) // 2)); w.save(f'{px.OUT}/textures/item/{nombre}.png')
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_defensa:item/{nombre}'}}, open(f'{px.OUT}/models/item/{nombre}.json', 'w'), indent=2)


# ====================================================================== lo que sueltan los piratas
def build_botin():
    """La bala de cañón, el trabuco, el cofre y la bandera en la mano, y los huevos."""
    bola = {'hierro': 'acero_oscuro', 'osc': 'grafito', 'particle': 'grafito'}
    p = desde(0, 0, 0); E = []
    for eje in 'xyz':
        E += ocho(p, 2.6, 5.9, 10.1, '#osc' if eje == 'y' else '#hierro', eje, (8, 8)) + ocho(p, 1.7, 5.2, 10.8, '#osc' if eje == 'y' else '#hierro', eje, (8, 8))
    modelo('bola_canon', bola, E)
    A = dict(ARM, roble='barco_roble', oro='barco_oro', ebano='barco_ebano', rojo='pirata_rojo')
    q = desde(0, 0, 0)
    E = [  # la caja de madera, con la culata que baja
         q((6.7, 7, 0), (9.3, 9.6, 17), '#roble'), q((6.8, 5.6, -5), (9.2, 9.2, 0.6), '#roble', rot=('x', -22.5, (8, 8, 0))), q((6.5, 3, -9.6), (9.5, 8.8, -4), '#roble', rot=('x', -22.5, (8, 8, 0))),
         q((6.3, 2.8, -10.4), (9.7, 9, -9.4), '#oro', rot=('x', -22.5, (8, 8, 0))),
         # el cañón, que se abre como una trompeta
         *ocho(q, 1.5, 3, 20, '#acero', 'z', (8, 10.4)), *ocho(q, 1.9, 3, 5, '#oro', 'z', (8, 10.4)), *ocho(q, 1.8, 11, 12, '#oro', 'z', (8, 10.4)), *ocho(q, 2.1, 20, 22, '#acero', 'z', (8, 10.4)),
         *ocho(q, 2.8, 22, 24, '#acero', 'z', (8, 10.4)), *ocho(q, 3.5, 24, 25.6, '#oro', 'z', (8, 10.4)), q((5.6, 8, 25.6), (10.4, 12.8, 25.7), '#boca'),
         # la llave de chispa, el gatillo y su guarda
         q((9.2, 8.4, 1.4), (10, 10.6, 6), '#oro'), q((9.3, 10.6, 2), (10, 13, 3.2), '#acero', rot=('x', -22.5, (9.6, 10.6, 2.6))), q((9.3, 10.6, 4.6), (10, 12.2, 5.4), '#acero'), q((9.2, 12.4, 2.6), (10.1, 13.4, 4.2), '#ebano', rot=('x', -22.5, (9.6, 10.6, 2.6))),
         q((7.4, 4.6, 1), (8.6, 5.2, 5), '#oro'), q((7.4, 5.2, 4.4), (8.6, 7, 5), '#oro'), q((7.6, 5.2, 2.6), (8.4, 7, 3.2), '#acero'),
         # la baqueta por debajo, los adornos y un pañuelo atado
         q((7.6, 6.2, 5), (8.4, 6.9, 20), '#ebano'), q((6.5, 7.4, 8), (9.5, 8.2, 9.2), '#oro'), q((6.4, 6.8, 13.4), (9.6, 11.6, 15), '#rojo'), q((9.4, 4, 13.8), (10, 7.6, 14.8), '#rojo', rot=('z', 22.5, (9.6, 7.6, 14.2)))]
    item_model('trabuco', block_model({k: V(v) for k, v in A.items()}, arreglar_uv(E), parent='minecraft:block/block', display=en_mano(largo=36, gui=0.64, alto=0.4, lado=0.4, mano=(0, -0.2, -0.6))))
    # el cofre en la mano: el mismo del barco, apoyado en el suelo del bloque
    m = json.load(open(f'{px.OUT}/models/block/barco_cofre.json'))
    for e in m['elements']:
        for c in ('from', 'to'):
            e[c][1] += 16
        if 'rotation' in e:
            e['rotation']['origin'][1] += 16
    m['parent'] = 'minecraft:block/block'
    m['display'] = {'gui': {'rotation': [30, 215, 0], 'translation': [0, -0.6, 0], 'scale': [0.72] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.6] * 3}}
    item_model('cofre_pirata', m)
    # la bandera: la de los barcos, en su palo
    b = Image.open(f'{px.OUT}/textures/entity/barco/bandera_pirata.png').convert('RGBA')
    w = Image.new('RGBA', (32, 32)); w.paste(b.resize((25, 17), Image.LANCZOS), (6, 3))
    for y in range(1, 31):
        for x, c in ((3, '#a67c52'), (4, '#7e5937'), (5, '#48301c')):
            w.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    for x in (3, 4, 5):
        w.putpixel((x, 0), (236, 195, 90, 255)); w.putpixel((x, 1), (184, 130, 30, 255))
    # el borde de abajo ondea un poco
    q_ = np.array(w)
    for x in range(6, 31):
        d = int(round(math.sin((x - 6) * 0.42) * 1.2 * (x - 6) / 25))
        q_[:, x] = np.roll(q_[:, x], d, axis=0)
    Image.fromarray(q_, 'RGBA').save(f'{px.OUT}/textures/item/bandera_pirata.png')
    item_model('bandera_pirata', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje_defensa:item/bandera_pirata'}})
    for n in ('pirata', 'balandra_pirata', 'galeon_pirata'):
        item_model(f'{n}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})


if __name__ == '__main__':
    build_barco(); build_telas(); build_barcos_pirata(); build_piratas(); build_botin(); icono_barco('guerra', 'barco_guerra')

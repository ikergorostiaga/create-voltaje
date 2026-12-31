"""Texturas, modelos e iconos del Centro de la Tierra (Voltaje: Planeta 0.2.0): la roca, los cristales gigantes, el bosque luminoso y la Tuneladora.
    python3 arte_centro.py [ver X.png]
"""
import json
import math
import sys

import numpy as np
from PIL import Image

import arte_planeta as ap
import px
from arte_planeta import ACERO, BLANCO, N, NARANJA, B, aro_z, bv, estado, metal, modelo, objeto, oct_x, oct_y, sv
from geo import fc
from piezas import giro
from px import R, Tex, h2, ramp, save, shade

MANTO = ramp('#1a1012', '#2a1a1a', '#3b2624', '#4d332e', '#60423a', '#755449', '#8c6a5c', '#a68474')
GEMAS = {'rosa': ramp('#5a1048', '#8e1c74', '#c23a9e', '#e862c2', '#f994da', '#ffc4ec', '#fff0fb'), 'azul': ramp('#0e2a66', '#174a9c', '#2478cc', '#3fa6ee', '#78cbff', '#b6e6ff', '#eefaff'),
         'verde': ramp('#0a4034', '#0f6a4c', '#1c9a66', '#3cc886', '#76e8ae', '#b4fbd0', '#f0fff6'), 'ambar': ramp('#5c2604', '#96480a', '#cc7414', '#f0a02c', '#ffc65a', '#ffe39a', '#fff8e2')}
MUSGO = ramp('#06201f', '#0a3533', '#0f4f49', '#15706a', '#1f968a', '#36c0ac', '#74e4cc', '#c4fbea')
AZUL = ramp('#0c1a4a', '#142c78', '#1c46a8', '#2a68d4', '#469aee', '#7cc8fc', '#c0ecff')
VIOLETA = ramp('#24083e', '#3e1068', '#5e1e96', '#8234c2', '#a85ce2', '#cc92f6', '#eeccff')
TALLO = ramp('#7a7484', '#9a94a2', '#b8b2bc', '#d2cdd2', '#e6e2e4', '#f6f4f4')
CARBON = ramp('#07070a', '#101015', '#1b1b23', '#292934', '#3b3b4a', '#565668', '#7c7c92', '#b4b4ca')
RUBI = ramp('#3a0410', '#6c0a1e', '#a4142c', '#d82a40', '#f65a66', '#ff9a9a', '#ffe0dc')
CUERO = ramp('#2a1610', '#43241a', '#5e3526', '#7a4934', '#966046')
ap.T.update(oruga='ce_oruga', broca='ce_broca', diente='ce_diente', negra='ce_broca_negra', carb='ce_carb', mandos='ce_mandos', cuero='ce_cuero', cabina='ce_cabina', faro='ce_faro', roca='roca_manto', rosa='cristal_rosa', azul='cristal_azul', verdec='cristal_verde',
            ambar='cristal_ambar', capullo='ce_capullo')
COLORES = ('rosa', 'azul', 'verde', 'ambar')
CLAVE = dict(rosa='rosa', azul='azul', verde='verdec', ambar='ambar')


# ====================================================================== texturas
def voronoi(x, y, seed, g, w=16):
    """Distancia a la raja más cercana y número de su piedra; casa por los bordes."""
    n = w // g; d = []
    for i in range(-1, 2):
        for j in range(-1, 2):
            a, b = int(x // g) + i, int(y // g) + j; q = (a % n, b % n)
            d.append((math.hypot(x + 0.5 - (a + 0.15 + 0.7 * h2(*q, seed)) * g, y + 0.5 - (b + 0.15 + 0.7 * h2(*q, seed + 1)) * g), q[0] * 7 + q[1]))
    d.sort(); return d[1][0] - d[0][0], d[0][1]


def roca(seed=9700):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d, n = voronoi(x, y, seed, 4); k = 2.6 + 2.2 * h2(n, 5, seed) + (h2(x, y, seed + 3) - 0.5) * 1.3
            if d < 0.8:
                k = 1.1
            elif d < 1.7 and voronoi(x, y - 1, seed, 4)[0] < 0.8:
                k += 1.3
            t.px(x, y, R(MANTO, max(0, min(7, int(round(k))))))
    for i in range(3):      # unas motas de hierro caliente
        t.px(int(h2(i, 1, seed + 9) * 15), int(h2(i, 2, seed + 9) * 15), (178, 84, 44, 255))
    return t


def mena(r, seed, brillo):
    t, g = roca(), Tex()
    for cx, cy, s in ((4, 4, 2), (11, 6, 2), (6, 11, 2), (12, 12, 1), (2, 9, 1)):
        for y in range(-s, s + 1):
            for x in range(-s, s + 1):
                if abs(x) + abs(y) <= s + (h2(cx + x, cy + y, seed) > 0.75):
                    k = 3 - x * 0.6 - y * 0.9 + h2(cx + x, cy + y, seed + 1) * 1.6; c = R(r, max(1, min(len(r) - 1, int(k)))); t.px(cx + x, cy + y, c)
        t.px(cx - s - 1, cy, R(MANTO, 0)); t.px(cx, cy + s + 1, R(MANTO, 0)); t.px(cx - 1, cy - 1, R(r, len(r) - 1))
    return t


def gema(r, seed, a=208):
    """El cristal gigante: caras altas de distinto tono, con el canto claro. Se ve a través."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = (x + y // 4) % 16; cara = f // 5; k = 2.1 + 1.6 * h2(cara, 3, seed) + (h2(f, (y + 3) // 6, seed + 1) - 0.5) * 1.4
            if f % 5 == 0:
                k += 1.5
            c = R(r, max(1, min(6, int(round(k))))); t.px(x, y, (*c[:3], a))
    for i in range(3):      # reflejos largos
        x, y = int(h2(i, 4, seed) * 13), int(h2(i, 5, seed) * 9)
        for j in range(5):
            t.px((x + j // 2) % 16, y + j, (*R(r, 6)[:3], 238))
    return t


def brote(r, seed):
    """Los brotes: un abanico de agujas."""
    t = Tex()
    for x0, x1, h in ((8, 8, 14), (6, 3, 10), (10, 13, 11), (5, 1, 6), (11, 15, 6), (7, 6, 12)):
        for i in range(h):
            k = i / h; cx = x0 + (x1 - x0) * k; w = 1.25 * (1 - k) + 0.35
            for x in range(16):
                if abs(x + 0.5 - cx - 0.5) <= w:
                    t.px(x, 15 - i, R(r, max(1, min(6, int(2 + k * 3.6 + (x < cx) * 1.2 - (h2(x, i, seed) > 0.8))))))
    return t


def musgo(arriba):
    t = Tex() if arriba else roca()
    for x in range(16):
        for y in range(16 if arriba else 3 + int(h2(x, 1, 9720) * 4)):
            k = 2.6 + 2.4 * h2(x // 2, y // 2, 9721) + (h2(x, y, 9722) - 0.5) * 2.2; t.px(x, y, R(MUSGO, max(1, min(6, int(k)))))
            if h2(x, y, 9723) > 0.94:
                t.px(x, y, R(MUSGO, 7))
    return t


def tallo(arriba):
    t = Tex()
    for y in range(16):
        for x in range(16):
            if arriba:
                d = math.hypot(x - 7.5, y - 7.5); k = 3.4 - (int(d) % 3 == 0) * 1.5 + h2(x, y, 9730)
            else:
                k = 2.4 + 1.5 * h2(x, 2, 9731) + (h2(x, y // 4, 9732) - 0.5) * 1.6 - (x in (0, 15)) * 1.2
            t.px(x, y, R(TALLO, max(0, min(5, int(k)))))
    if not arriba:
        for i in range(5):
            x, y = int(h2(i, 1, 9733) * 15), int(h2(i, 2, 9733) * 14); t.px(x, y, (126, 214, 232, 255)); t.px(x, y + 1, (86, 160, 200, 255))
    return t


def sombrero(r, seed, lunares=((4, 4, 2.3), (12, 3, 1.3), (11, 11, 2.6), (3, 12, 1.5), (7, 8, 0.8))):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, max(1, min(4, int(2 + 1.7 * h2(x // 3, y // 3, seed) + (h2(x, y, seed + 1) - 0.5) * 1.2)))))
    for cx, cy, s in lunares:     # los lunares de luz
        for y in range(16):
            for x in range(16):
                d = min(math.hypot(x - cx - a, y - cy - b) for a in (-16, 0, 16) for b in (-16, 0, 16))
                if d <= s:
                    t.px(x, y, R(r, 6 if d < s * 0.6 else 5))
    return t


def hierba():
    t = Tex()
    for i, (x0, dobla, h) in enumerate(((2, -1.5, 8), (4, 1.6, 11), (7, -1.2, 13), (9, 1.8, 10), (11, -1.6, 12), (13, 1.4, 8), (6, 2.2, 7))):
        for j in range(h):
            k = j / h; x = int(round(x0 + dobla * k * k)); t.px(x, 15 - j, R(MUSGO, min(7, 2 + int(k * 4.4)))); j < h * 0.4 and t.px(x + 1, 15 - j, R(MUSGO, 1 + int(k * 3)))
        t.px(int(round(x0 + dobla)), 15 - h, R(MUSGO, 7))
    return t


def flor():
    """La flor farol: un tallo que se dobla y una campana encendida."""
    t = Tex()
    for y in range(4, 16):
        t.px(6 + (y < 7), y, R(MUSGO, 3 + (y % 3 == 0)))
    for x, y in ((8, 3), (9, 2), (10, 3), (5, 11), (4, 10), (3, 10), (7, 13), (8, 12), (9, 12)):
        t.px(x, y, R(MUSGO, 4))
    g = GEMAS['ambar']
    for y, (a, b) in enumerate(((9, 11), (8, 12), (8, 12), (7, 13), (7, 13), (7, 13))):
        for x in range(a, b + 1):
            t.px(x, 4 + y, R(g, 3 + (x > a) + (x < b) + (y > 2 and a < x < b)))
    for x in (7, 9, 11, 13):
        t.px(x, 10, R(g, 3))
    t.px(10, 10, R(g, 6)); t.px(10, 11, R(g, 6)); return t


def liana(punta):
    t = Tex()
    for y in range(16 if not punta else 9):
        x = 8 + int(round(math.sin(y * math.pi / 8) * 1.2)); t.px(x, y, R(MUSGO, 3 + (y % 4 == 0))); t.px(x - 1, y, R(MUSGO, 2))
        if y % 5 == 2:
            s = 1 if y % 2 else -1; t.px(x + s * 2, y, R(MUSGO, 5)); t.px(x + s * 3, y + 1, R(MUSGO, 6))
    if punta:
        g = GEMAS['azul']
        for y, w in enumerate((1, 2, 2, 2, 1)):
            for x in range(-w, w + 1):
                t.px(8 + x, 9 + y, R(g, 5 - abs(x) + (y == 1)))
        t.px(8, 14, R(g, 4)); t.px(7, 10, R(g, 6))
    else:
        t.px(6, 12, R(GEMAS['azul'], 5)); t.px(10, 5, R(GEMAS['azul'], 5))
    return t


def broca(r, seed, negra=False):
    """El metal de la broca: vetas en diagonal, como de haber dado muchas vueltas."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = (x + y * 2) % 8; k = (5.5 if not negra else 2) + (v < 2) * 1.6 - (v == 5) * 1.6 + (h2(x, y, seed) - 0.5) * 1.4; t.px(x, y, R(r, max(0, min(len(r) - 1, int(k)))))
    if negra:
        for i in range(9):
            t.px(int(h2(i, 1, seed) * 16), int(h2(i, 2, seed) * 16), R(GEMAS['rosa'], 4))
    return t


def oruga():
    t = metal(ACERO, 2, 9740, canto=False)
    for y in (0, 1, 8, 9):
        t.hline(0, 15, y, R(ACERO, 5 if y % 8 == 0 else 3))
    for x in (2, 13):
        t.vline(x, 0, 15, R(ACERO, 1))
    return t


def mandos():
    """El salpicadero: la profundidad, el mapa de roca y los botones."""
    t = Tex(); t.rect(0, 0, 15, 15, R(ACERO, 2)); t.border(0, 0, 7, 7, R(ACERO, 5), R(ACERO, 8)); t.rect(1, 1, 6, 6, (10, 34, 30, 255))
    for i, c in enumerate(((120, 84, 60, 255), (96, 70, 60, 255), (84, 62, 72, 255), (160, 60, 34, 255), (244, 130, 40, 255), (255, 206, 110, 255))):
        t.hline(1, 6, 1 + i, c)
    t.px(3, 2, (255, 255, 255, 255)); t.px(4, 2, (255, 255, 255, 255)); t.border(8, 0, 15, 7, R(ACERO, 5), R(ACERO, 8)); t.rect(9, 1, 14, 6, (8, 26, 40, 255))
    for x in range(9, 15):
        t.vline(x, 6 - int(h2(x, 1, 9745) * 5), 6, (90, 214, 255, 255))
    for i in range(7):
        t.px(1 + i * 2, 9, ((255, 90, 60, 255), (255, 190, 60, 255), (90, 214, 255, 255), (110, 228, 142, 255))[i % 4]); t.px(1 + i * 2, 11, R(ACERO, 9)); t.px(1 + i * 2, 13, R(NARANJA, 4 + i % 3))
    return t


def cuero():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CUERO, 1 if y % 5 == 4 else min(4, 2 + (h2(x, y, 9750) > 0.6) + (y % 5 == 0))))
    return t


def faro():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); t.px(x, y, (255, 250, 224, 255) if d < 4 else (255, 232, 160, 255) if d < 6.5 else R(ACERO, 7) if d < 7.6 else R(ACERO, 3))
    return t


def cabina():
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = (x + y) % 16; t.px(x, y, (170, 226, 240, 92 if v in (3, 4, 7) else 46))
    t.border(0, 0, 15, 15, (120, 150, 164, 150)); return t


def capullo():
    t = gema(GEMAS['rosa'], 9760, 255)
    for y in range(16):
        for x in range(16):
            if voronoi(x, y, 9761, 4)[0] < 0.8:
                t.px(x, y, R(VIOLETA, 1))
            elif h2(x, y, 9762) > 0.92:
                t.px(x, y, (255, 250, 255, 255))
    return t


def texturas():
    save(roca(), 'roca_manto'); save(mena(CARBON, 9705, False), 'mena_carbonado'); save(mena(RUBI, 9706, True), 'mena_rubi'); save(musgo(True), 'musgo_luz'); save(musgo(False), 'musgo_luz_lado'); save(tallo(False), 'tallo_seta'); save(tallo(True), 'tallo_seta_arriba')
    save(sombrero(AZUL, 9735), 'sombrero_azul'); save(sombrero(VIOLETA, 9737), 'sombrero_violeta')
    for n, r, s in (('azul', AZUL, 9735), ('violeta', VIOLETA, 9737)):
        save(sombrero(r, s + 40, ()), f'sombrero_{n}_liso'); save(sombrero(r, s + 60, ((5, 10, 1.4), (12, 4, 0.8))), f'sombrero_{n}_poco')
    save(hierba(), 'hierba_luz'); save(flor(), 'flor_farol'); save(liana(False), 'liana_luz'); save(liana(True), 'liana_luz_punta')
    for i, (n, r) in enumerate(GEMAS.items()):
        save(gema(r, 9710 + i * 3), 'cristal_' + n); save(brote(r, 9780 + i), 'brote_' + n)
    save(oruga(), 'ce_oruga'); save(broca(ACERO, 9741), 'ce_broca'); save(metal(ACERO, 8, 9742), 'ce_diente'); save(broca(CARBON, 9743, True), 'ce_broca_negra'); save(gema(GEMAS['rosa'], 9744, 255), 'ce_carb'); save(mandos(), 'ce_mandos'); save(cuero(), 'ce_cuero')
    save(faro(), 'ce_faro'); save(cabina(), 'ce_cabina'); save(capullo(), 'ce_capullo')
    # la tela del paracaídas: gajos naranjas y blancos con costuras
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            r, k = (NARANJA, 4) if x < 16 else (BLANCO, 8); t.px(x, y, R(r, k - (x % 16 in (0, 15)) * 2 - (h2(x, y, 9770) > 0.9) - (y % 8 == 7)))
    save(t, 'paracaidas', 'entity')


# ====================================================================== bloques
def cubo(n, padre='cube_all', rt=None, **t):
    json.dump({'parent': 'minecraft:block/' + padre, **({'render_type': rt} if rt else {}), 'textures': {k: N + v for k, v in (t or {'all': n}).items()}}, open(f'{px.OUT}/models/block/{n}.json', 'w'), indent=2)
    estado(n, {'variants': {'': B(n)}}); objeto(n, {'parent': N + n})


def plano(n):
    """El icono de una planta: su propio dibujo."""
    objeto(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': N + n}})


def bloques():
    cubo('roca_manto'); estado('roca_manto', {'variants': {'': [B('roca_manto', y=g) for g in (0, 90, 180, 270)]}}); cubo('mena_carbonado'); cubo('mena_rubi')
    estado('roca_alzada', {'variants': {'': [B('roca_manto', y=g) for g in (0, 90, 180, 270)]}})
    cubo('musgo_luz', 'cube_bottom_top', top='musgo_luz', side='musgo_luz_lado', bottom='roca_manto'); estado('musgo_luz', {'variants': {'': [B('musgo_luz', y=g) for g in (0, 90, 180, 270)]}}); 
    for n in ('sombrero_azul', 'sombrero_violeta'):      # casi todo liso, con lunares sueltos
        cubo(n)
        for v in ('liso', 'poco'):
            json.dump({'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{N}{n}_{v}'}}, open(f'{px.OUT}/models/block/{n}_{v}.json', 'w'), indent=2)
        estado(n, {'variants': {'': [B(n, y=g, weight=1) for g in (0, 90)] + [B(f'{n}_poco', y=g, weight=2) for g in (0, 90, 180, 270)] + [B(f'{n}_liso', y=g, weight=4) for g in (0, 90, 180, 270)]}})
    cubo('tallo_seta', 'cube_column', end='tallo_seta_arriba', side='tallo_seta'); estado('tallo_seta', {'variants': {'axis=y': B('tallo_seta'), 'axis=z': B('tallo_seta', x=90), 'axis=x': B('tallo_seta', x=90, y=90)}})
    como = {'up': {}, 'down': dict(x=180), 'north': dict(x=90), 'south': dict(x=90, y=180), 'east': dict(x=90, y=90), 'west': dict(x=90, y=270)}
    for n in COLORES:
        cubo('cristal_' + n, rt='minecraft:translucent'); cubo('brote_' + n, 'cross', rt='minecraft:cutout', cross='brote_' + n); plano('brote_' + n); estado('brote_' + n, {'variants': {f'facing={f}': B('brote_' + n, **k) for f, k in como.items()}})
    for n in ('hierba_luz', 'flor_farol', 'liana_luz', 'liana_luz_punta'):
        cubo(n, 'cross', rt='minecraft:cutout', cross=n)
        if n != 'liana_luz_punta':
            plano(n)
    plano('liana_luz_punta'); objeto('liana_luz', {'parent': 'minecraft:item/generated', 'textures': {'layer0': N + 'liana_luz_punta'}})
    import os
    for d in ('blockstates', 'models/item'):
        os.remove(f'{px.OUT}/{d}/liana_luz_punta.json')
    estado('liana_luz', {'variants': {'punta=true': B('liana_luz_punta'), 'punta=false': B('liana_luz')}})
    # el capullo: un huevo de cristal medio envuelto en roca, con agujas alrededor
    E = oct_y(sv, 6.4, 1, 6, '#capullo', brillo='todo') + oct_y(sv, 7, 3, 9, '#capullo', brillo='todo') + oct_y(sv, 5.4, 9, 13, '#capullo', brillo='todo') + oct_y(sv, 3, 13, 15.6, '#capullo', brillo='todo') + oct_y(sv, 7.6, 0, 2.4, '#roca')
    for x, z, eje, g in ((-6, 0, 'z', 22.5), (6, 0, 'z', -22.5), (0, 6, 'x', 22.5), (0, -6, 'x', -22.5)):
        E += [sv((x - 1.3, 0, z - 1.3), (x + 1.3, 8, z + 1.3), '#rosa', rot=(eje, g, (x, 0, z)), brillo='todo'), sv((x - 0.7, 8, z - 0.7), (x + 0.7, 10.6, z + 0.7), '#rosa', rot=(eje, g, (x, 0, z)), brillo='todo')]
    modelo('capullo_cristal', E, particula='capullo'); estado('capullo_cristal', {'variants': {'': B('capullo_cristal')}}); objeto('capullo_cristal', {'parent': N + 'capullo_cristal'})
    # las púas: la grande y dos pequeñas a los lados
    for n in COLORES + ('roca',):
        t = '#' + CLAVE.get(n, 'roca'); E = []
        for x, z, r, h, eje, g in ((0, 0, 3.4, 30, 'x', 0), (-3.4, 1, 2.2, 17, 'z', 22.5), (3.2, -1, 2, 15, 'z', -22.5), (0, 3.4, 1.8, 12, 'x', 22.5)):
            rot = (eje, g, (x, 0, z)) if g else None
            for y0, y1, k in ((-6, h * 0.45, 1), (h * 0.45, h * 0.72, 0.72), (h * 0.72, h * 0.9, 0.42), (h * 0.9, h, 0.18)):
                E.append(sv((x - r * k, max(y0, -8), z - r * k), (x + r * k, y1, z + r * k), t, rot=rot, brillo='todo' if n != 'roca' else ()))
        modelo('pua_' + n, E, particula=CLAVE.get(n, 'roca'))


# ====================================================================== la Tuneladora (en píxeles desde su centro, a 23,2 del suelo; mira a +z)
EJE = -6.5       # la altura del eje de la broca


def oct_z(p, r, z0, z1, tex, y=0.0, **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []
    for g in (0, 45):
        rot = ('z', g, (0, y, 0)) if g else None
        for f, t in (((-r, y - w, z0), (r, y + w, z1)), ((-w, y - r, z0), (w, y + r, z1))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


def en_eje(els):
    """Lo hecho con aro_z, que sale centrado en el origen, bajado hasta el eje."""
    for e in els:
        e['from'][1] = round(e['from'][1] + EJE, 3); e['to'][1] = round(e['to'][1] + EJE, 3)
        if 'rotation' in e:
            e['rotation']['origin'][1] = round(e['rotation']['origin'][1] + EJE, 3)
    return els


def build_tuneladora():
    E = []; a = E.append
    # ---- el cuerpo: un tubo de acero con sus aros naranjas, abierto por donde va la cabina
    E += oct_z(bv, 15.4, -22, -9, '#lisa', EJE); E += oct_z(bv, 13.6, -23.2, -22, '#osc', EJE)
    E += en_eje(aro_z(bv, 16.4, -21.4, -18.6, 1.4, '#nar')); E += en_eje(aro_z(bv, 16.4, -12.4, -9.6, 1.4, '#nar'))
    E += oct_z(bv, 15.4, 14, 19, '#lisa', EJE); E += en_eje(aro_z(bv, 16.6, 15.2, 18, 1.6, '#peligro')); E += oct_z(bv, 13, 19, 21, '#osc', EJE); E += oct_z(bv, 8, 21, 22.4, '#acero', EJE)
    a(bv((-14, -20, -9.4), (14, -13, 14.2), '#osc')); a(bv((-12.6, -13, -9), (12.6, -9.4, 14), '#graf'))
    for s in (-1, 1):
        q = lambda x0, y0, z0, x1, y1, z1, tex, **k: a(bv((min(s * x0, s * x1), y0, z0), (max(s * x0, s * x1), y1, z1), tex, **k))
        # los costados de la cabina, con su puerta y su escalerilla
        q(12.4, -13, -9.2, 15.2, 6, 14, '#panel'); q(15.2, -4, -5, 15.9, 4.6, 9.4, '#banda'); q(15.9, 0, 5.6, 16.7, 2, 8.4, '#osc'); q(12, 6, -9.4, 15.6, 7.8, 14.2, '#nar')
        # la oruga: el bastidor y las ruedas de en medio (los eslabones y las de las puntas se dibujan aparte, porque se mueven)
        q(15.4, -20, -15, 22.4, -11.4, 14, '#osc'); q(22.4, -18.4, -13, 23.2, -13, 12, '#peligro'); q(16, -8.4, -19, 23.6, -7, 18, '#lisa'); q(23, -10.6, -18, 23.8, -7, 17, '#nar')
        for z in (-8, -1, 6):
            E.extend(oct_x(bv, 3.4, min(s * 16.4, s * 23.4), max(s * 16.4, s * 23.4), '#acero', (-18.6, z)))
        # los montantes de la cabina
        q(11.6, 7.8, -9.2, 13.4, 23, -7.4, '#acero'); q(11.6, 7.8, 12.2, 13.4, 12, 14, '#acero'); a(bv((s * 12.5 - 0.9, 11, 12.4), (s * 12.5 + 0.9, 23.8, 14.2), '#acero', rot=('x', -22.5, (0, 11, 13.3)))); q(11.4, 21.6, -9, 13.2, 23.4, 8.6, '#acero')
        # escapes, con su tapa
        E.extend(oct_y(bv, 2.2, 4, 18, '#acero', (s * 9.4, -17))); E.extend(oct_y(bv, 2.7, 9, 12, '#nar', (s * 9.4, -17))); a(bv((s * 9.4 - 2.2, 18.6, -19.4), (s * 9.4 + 2.2, 19.4, -15), '#osc', rot=('x', 22.5, (0, 18.6, -19.4))))
        # focos: dos en el techo y dos en el morro
        q(6.4, 20.4, 7.6, 11, 24, 9.4, '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)); q(10.6, 8.4, 14.4, 14.6, 12.4, 17.6, '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)); a(bv((s * 23.5 - 0.4, -9.8, -17.4), (s * 23.5 + 0.4, -8, -14.6), '#rojo', brillo='todo'))
        # el asiento
        q(2, -9.4, -4.6, 10.6, -3.4, 2.6, '#graf'); q(1.2, -3.4, -5.4, 11.4, -0.4, 4, '#cuero'); q(1.2, -0.4, -8, 11.4, 12, -5.6, '#cuero'); q(3.8, 12, -7.8, 8.8, 16, -5.8, '#cuero'); q(5.8, 2, 8.6, 7, 5, 9.6, '#acero'); q(3.6, 5, 6.8, 9.2, 6, 9.8, '#graf')
    # ---- la trasera: la rejilla del motor, la compuerta de la bodega y la matrícula
    a(bv((-9.6, -15, -23.9), (9.6, 2, -23), '#panel', north=fc('#rejilla', uv=[0, 0, 16, 16]))); a(bv((-6, -19.6, -23.7), (6, -16, -23), '#banda')); a(bv((-11.6, 8, -21), (11.6, 9.6, -9.4), '#rejilla'))
    # el techo, y la barra de luces
    a(bv((-13, 22.4, -9.2), (13, 24, 8), '#lisa')); a(bv((-9, 23.9, -7), (9, 24, 5), '#banda')); a(bv((-12, 20, 7.6), (12, 21, 8.6), '#acero'))
    # el salpicadero
    a(bv((-12.4, -9.4, 10.4), (12.4, -2, 14), '#osc')); a(bv((-12, -2, 9.4), (12, 3.4, 13.6), '#graf', north=fc('#mandos', uv=[0, 0, 16, 8], glow=True), up=fc('#mandos', uv=[0, 8, 16, 16], glow=True)))
    a(bv((-15, 5.6, 13.6), (15, 8.4, 16), '#peligro'))
    modelo('tuneladora', E)
    G = [bv((-11.6, 11, 12.9), (11.6, 23.6, 13.3), '#cabina', rot=('x', -22.5, (0, 11, 13.3))), bv((-13, 7.8, -7.4), (-12.6, 21.6, 7.4), '#cabina'), bv((12.6, 7.8, -7.4), (13, 21.6, 7.4), '#cabina'), bv((-11.6, 7.8, -8.6), (11.6, 21.6, -8.2), '#cabina')]
    modelo('tuneladora_cristal', G, rt='minecraft:translucent')
    # ---- la broca: seis escalones y una espiral de dientes; gira alrededor de z y nace en el origen
    for nombre, metal_, dien, br in (('tuneladora_broca', '#broca', '#diente', ()), ('tuneladora_broca_carbonado', '#negra', '#carb', 'todo')):
        H = []
        for i, (r, z0, z1) in enumerate(((16.4, 0, 4.2), (14, 4.2, 8.6), (11.2, 8.6, 13), (8.4, 13, 17), (5.4, 17, 20.6), (2.6, 20.6, 23.4))):
            H += oct_z(bv, r, z0, z1, metal_); H += oct_z(bv, r + 0.5, z0, z0 + 0.9, '#osc')
            for k in range(4):      # los dientes, cada escalón un poco más girado que el de antes
                g = (i * 22.5) % 90; g = g - 90 if g > 45 else g
                c = (r + 0.6) if k % 2 == 0 else -(r + 0.6)
                f, t = (((c - 1.3, -1.5, z0 + 0.8), (c + 1.3, 1.5, min(24, z1 + 1))) if k < 2 else ((-1.5, c - 1.3, z0 + 0.8), (1.5, c + 1.3, min(24, z1 + 1)))); H.append(bv(f, t, dien, rot=('z', g, (0, 0, 0)) if g else None, brillo=br))
        H.append(bv((-1, -1, 23.4), (1, 1, 24), dien, brillo=br)); modelo(nombre, H)
    # un eslabón de la oruga y la rueda dentada de las puntas
    modelo('tuneladora_eslabon', [bv((-4, -0.8, -1.8), (4, 0.6, 1.8), '#oruga'), bv((-4.2, -1.6, -0.6), (4.2, -0.8, 0.6), '#graf')])
    W = oct_x(bv, 5.6, -3.4, 3.4, '#acero') + oct_x(bv, 3.6, -3.8, 3.8, '#nar') + oct_x(bv, 1.6, -4.2, 4.2, '#osc') + [bv((-1, -6.6, -1), (1, 6.6, 1), '#acero', rot=('x', g, (0, 0, 0)) if g else None) for g in (0, 45)] + [bv((-1, -1, -6.6), (1, 1, 6.6), '#acero', rot=('x', g, (0, 0, 0)) if g else None) for g in (0, 45)]
    modelo('tuneladora_rueda', W)


def montada(carbonado=False):
    """La Tuneladora entera, para verla sin abrir el juego: (modelo, dónde va su centro, giro)."""
    p = [('tuneladora', (0, 0, 0), 0), ('tuneladora_broca' + ('_carbonado' if carbonado else ''), (0, EJE, 22), 0)]
    for s in (-1, 1):
        p += [('tuneladora_rueda', (s * 19.6, -15.7, z), 0) for z in (-14.6, 13.6)]
        for i in range(26):
            y, z, g = oruga_en(i / 26); p.append(('tuneladora_eslabon', (s * 19.6, y, z), g))
    return p + [('tuneladora_cristal', (0, 0, 0), 0)]


RAD, LARGO = 6.9, 28.2


def oruga_en(k):
    """El sitio de un eslabón, con k de 0 a 1 dando la vuelta: (y, z, giro sobre x en grados)."""
    total = 2 * LARGO + 2 * math.pi * RAD; d = k % 1 * total; c = -15.7
    if d < LARGO:
        return c - RAD, 13.6 - d, 0
    d -= LARGO
    if d < math.pi * RAD:
        a = d / RAD; return c - RAD * math.cos(a), -14.6 - RAD * math.sin(a), math.degrees(a)
    d -= math.pi * RAD
    if d < LARGO:
        return c + RAD, -14.6 + d, 180
    a = (d - LARGO) / RAD; return c + RAD * math.cos(a), 13.6 + RAD * math.sin(a), 180 + math.degrees(a)


# ====================================================================== iconos
def iconos():
    from cromo_iconos import aro, bola as esfera, caja, cilindro, curva, fundir, girada, huevo, menos, pintar, tubo, union

    def broca_i():
        f = []
        for i, r in enumerate((0.72, 0.6, 0.47, 0.33, 0.18)):
            f.append((girada(cilindro((0, 0.55 - i * 0.3, 0), r, 0.13), 1, i * 22), '#23232c'))
            for k in range(4):
                g = math.radians(i * 26 + k * 90); f.append((caja((r * math.cos(g), 0.55 - i * 0.3, r * math.sin(g)), (0.1, 0.13, 0.1), 0.02), '!f994da'))
        f += [(cilindro((0, 0.78, 0), 0.5, 0.08), 'oro'), (cilindro((0, 0.92, 0), 0.26, 0.1), '#9aa6b2')]
        return dict(formas=f, yaw=20, pitch=16, zoom=1.0)

    def piedra(color, claro, brillo):
        def forma():
            f = [(girada(caja((0, 0, 0), (0.52, 0.5, 0.42), 0.04), 2, 24), color), (girada(caja((0.16, 0.22, 0.12), (0.42, 0.4, 0.36), 0.04), 1, 38), claro), (girada(caja((-0.3, -0.24, 0.16), (0.32, 0.34, 0.3), 0.03), 0, 30), color)]
            f += [(esfera((0.26, 0.42, 0.42), 0.07), brillo), (esfera((-0.3, 0.02, 0.5), 0.05), brillo), (esfera((0.02, -0.3, 0.5), 0.04), brillo)]
            return dict(formas=f, yaw=18, pitch=18, zoom=1.05)
        return forma

    def rubi():
        f = [(girada(menos(cilindro((0, 0.16, 0), 0.66, 0.2), cilindro((0, 0.42, 0), 0.4, 0.06)), 1, 0), '#d82a40')]
        f += [(cilindro((0, -0.06 - i * 0.12, 0), 0.66 - i * 0.11, 0.07), ('#a4142c', '#c21f36')[i % 2]) for i in range(6)] + [(cilindro((0, 0.37, 0), 0.42, 0.02), '#ff9a9a'), (esfera((-0.24, 0.3, 0.44), 0.07), '!ffe0dc')]
        return dict(formas=f, yaw=0, pitch=26, zoom=1.02)

    def aguijon():
        p = [(-0.62, 0.42, 0), (-0.3, 0.62, 0), (0.1, 0.6, 0), (0.42, 0.34, 0), (0.56, -0.06, 0), (0.5, -0.46, 0), (0.34, -0.84, 0)]
        f = [(huevo((-0.42, 0.44, 0), (0.42, 0.36, 0.34)), '#4a2a70'), (curva(p[1:5], 0.17), '!e862c2'), (curva(p[3:6], 0.12), '!f994da'), (curva(p[5:], 0.06), '!fff0fb'), (aro((-0.2, 0.6, 0), 0.2, 0.05), '#8c5cb2'), (esfera((-0.62, 0.58, 0.26), 0.07), '!ffc4ec')]
        return dict(formas=f, yaw=-14, pitch=10, zoom=1.02)

    def guante():
        f = [(caja((0, -0.1, 0), (0.46, 0.38, 0.26), 0.1), '#6b4c40'), (caja((0, -0.62, 0), (0.4, 0.22, 0.28), 0.06), '#8c6a5c'), (aro((0, -0.48, 0), 0.42, 0.07), 'oro')]
        f += [(caja((-0.34 + i * 0.226, 0.44 + (0.06 if i in (1, 2) else 0), 0), (0.095, 0.26, 0.14), 0.05), '#755449') for i in range(4)] + [(girada(caja((0.58, 0.02, 0), (0.1, 0.26, 0.13), 0.05), 2, -32), '#755449')]
        f += [(caja((-0.34 + i * 0.226, 0.26, 0.2), (0.09, 0.07, 0.07), 0.02), '#a68474') for i in range(4)] + [(esfera((0, -0.08, 0.26), 0.17), '!f862c2'), (aro((0, -0.08, 0.27), 0.2, 0.045), 'oro')]
        return dict(formas=f, yaw=-18, pitch=8, zoom=1.0)
    for n, f in (('broca_carbonado', broca_i), ('carbonado', piedra('#191920', '#2c2c38', '!b4b4ca')), ('rubi', rubi), ('aguijon_cristal', aguijon), ('guante_tierra', guante)):
        pintar(**f())[0].save(f'{px.OUT}/textures/item/{n}.png'); objeto(n, {'parent': 'minecraft:item/' + ('handheld' if n == 'guante_tierra' else 'generated'), 'textures': {'layer0': f'voltaje_planeta:item/{n}'}})
    for n in ('topo_minero', 'geodon', 'escorpion_cristal'):
        objeto(n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
    im = dibuja(montada(), 640, 325, 22, 8.6).convert('RGBA'); c = im.crop(im.getbbox()); k = max(c.size); q = Image.new('RGBA', (k, k)); q.paste(c, ((k - c.width) // 2, (k - c.height) // 2)); q = q.resize((32, 32), Image.LANCZOS)
    a = np.array(q); a[..., 3] = np.where(a[..., 3] > 110, 255, 0); Image.fromarray(a).save(f'{px.OUT}/textures/item/tuneladora.png'); objeto('tuneladora', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje_planeta:item/tuneladora'}})


def dibuja(partes, tam, yaw, pitch, escala, bg=(0, 0, 0, 0)):
    from iconos_vehiculos import colocar
    from render import render, rot_matrix
    return render([colocar(N + m, (8, 8, 8), p, rot_matrix("x", g)) for m, p, g in partes], tam, yaw=yaw, pitch=pitch, scale=escala, centro=(0, 0, 4), bg=bg)


def ver(salida):
    from render import render
    im = Image.new('RGBA', (1720, 1240), (74, 84, 92, 255))
    def pon(r, x, y):
        r = r.convert('RGBA'); im.paste(r, (x, y), r)
    for i, (y, p, c) in enumerate(((325, 22, False), (90, 8, False), (150, 20, True))):
        pon(dibuja(montada(c), 570, y, p, 8.0), i * 573, 0)
    x, y = 0, 580
    for n in ('roca_manto', 'mena_carbonado', 'mena_rubi', 'musgo_luz', 'tallo_seta', 'sombrero_azul', 'sombrero_violeta', 'cristal_rosa', 'cristal_azul', 'cristal_verde', 'cristal_ambar', 'capullo_cristal', 'pua_rosa', 'pua_roca'):
        pon(render([(N + n, 0, 0)], 215, bg=(0, 0, 0, 0), yaw=325, pitch=26, scale=8.6, centro=(8, 8, 8)), x, y); x += 215
        if x + 215 > 1720:
            x, y = 0, y + 220
    x, y = 0, 1030
    for d in ('block/brote_rosa', 'block/brote_azul', 'block/hierba_luz', 'block/flor_farol', 'block/liana_luz', 'block/liana_luz_punta', 'item/tuneladora', 'item/broca_carbonado', 'item/carbonado', 'item/rubi', 'item/aguijon_cristal', 'item/guante_tierra'):
        q = Image.open(f'{px.OUT}/textures/{d}.png').convert('RGBA'); k = 128 // q.width; q = q.resize((q.width * k, q.height * k), 0); im.paste(q, (x, y), q); x += 142
    im.convert('RGB').save(salida)


def build():
    texturas(); bloques(); build_tuneladora(); iconos()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

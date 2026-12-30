"""Texturas y modelos de bloque de Voltaje: Jurásico: los fósiles, el laboratorio, las vallas, el comedero y la puerta del parque.
Los dinosaurios los hace dinos.py y los objetos iconos_jurasico.py.
    python3 arte_jurasico.py [ver X.png]
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

import px
px.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'jurasico', 'src', 'main', 'resources', 'assets', 'voltaje_jurasico'))
for _d in ('textures/block', 'textures/item', 'textures/entity', 'models/block', 'models/item', 'blockstates'):
    os.makedirs(os.path.join(px.OUT, _d), exist_ok=True)
from px import Tex, R, h2, ramp, save, shade
from geo import block_model, fc
from piezas import giro, pieza

BLANCO = ramp('#33383a', '#4a5154', '#626a6c', '#7c8585', '#979f9e', '#b0b7b4', '#c8cdc9', '#dcdfda', '#ecede8', '#f9f9f4')
ACERO = ramp('#15181a', '#22272a', '#31383c', '#424b50', '#556066', '#6a777d', '#829096', '#9ca9ae', '#b9c4c8', '#d9e0e3')
SELVA = ramp('#0b1a0c', '#142c15', '#1f4220', '#2c5a2b', '#3b7437', '#4f9046', '#6cab58', '#92c774')
AMBAR = ramp('#3a1602', '#6b2c04', '#a04c08', '#d0730e', '#f29a1e', '#ffbe45', '#ffdc82', '#fff3cc')
ROJO = ramp('#2c0707', '#4f0c0b', '#7a1511', '#a62019', '#cd3325', '#e8573f', '#f78a6c')
MADERA = ramp('#1d120a', '#2e1d10', '#412a18', '#563821', '#6c482b', '#835a37', '#9b6f47', '#b4875b')
PIEDRA = ramp('#2b2c27', '#3d3f38', '#51534a', '#66695e', '#7c7f72', '#939687', '#aaad9d', '#c2c5b5')
HUESO = ramp('#4c4331', '#6c6048', '#8d8062', '#ada07f', '#c9bd9b', '#ded4b6', '#efe8d1', '#fbf8ec')
PAJA = ramp('#4a3710', '#6d5319', '#917125', '#b49138', '#d0ae52', '#e6ca78', '#f5e2a4')
AZUL = ramp('#06283a', '#0b4a66', '#127598', '#22a6cc', '#5bd2ee', '#aef0ff', '#eafcff')
N = 'voltaje_jurasico:block/'
T = dict(lisa='jl_lisa', banda='jl_banda', panel='jl_panel', osc='jl_osc', acero='jl_acero', graf='jl_grafito', ambar='jl_ambar', apagado='jl_apagado', verde='jl_verde', azul='jl_azul', rojo='jl_rojo', pant='jl_pantalla',
         pant2='jl_pantalla2', cristal='jl_cristal', paja='jl_paja', tabla='jl_tabla', tronco='jl_tronco', corte='jl_corte', horm='jl_hormigon', sillar='jl_sillar', aviso='jl_aviso', cable='jl_cable', vivo='jl_cable_vivo',
         hueso='jl_hueso', cartel='jl_cartel', cuerda='jl_cuerda', musgo='jl_musgo', fuego='minecraft:block/fire_0', fuego1='minecraft:block/fire_1', adn='jl_adn', cepillo='jl_cepillo', tierra='jl_tierra', particle='jl_lisa')
LADOS = ('north', 'south', 'east', 'west')


def B(n, **k):
    return dict({'model': N + n}, **{a: v for a, v in k.items() if v})


def modelo(nombre, els, rt='minecraft:cutout', display=None, particula=None):
    for e in els:
        for lado in ('from', 'to'):
            assert all(-16 <= v <= 32 for v in e[lado]), (nombre, e['from'], e['to'])
    usadas = {c['texture'][1:] for e in els for c in e['faces'].values()}
    tex = {k: v if ':' in v else N + v for k, v in T.items() if k in usadas or k == 'particle'}
    if particula:
        tex['particle'] = N + T[particula]
    json.dump(block_model(tex, els, parent='minecraft:block/block', render_type=rt, display=display), open(f'{px.OUT}/models/block/{nombre}.json', 'w'))


def estado(nombre, data):
    json.dump(data, open(f'{px.OUT}/blockstates/{nombre}.json', 'w'), indent=2)


def de_bloque(nombre, padre=None, display=None):
    d = {'parent': N + (padre or nombre)}
    if display:
        d['display'] = display
    json.dump(d, open(f'{px.OUT}/models/item/{nombre}.json', 'w'), indent=2)


# ---------------------------------------------------------------------- las piezas
def _q(p, y):
    return (p[0] + 8, p[1] - y, p[2] + 8)


def bv(f, t, tex, rot=None, **k):
    """En píxeles desde el centro del suelo, mirando hacia +z. Para lo que dibuja un renderizador (la base queda en y = -8)."""
    return pieza(_q(f, 8), _q(t, 8), tex, rot=giro(rot[0], rot[1], _q(rot[2], 8)) if rot else None, **k)


def sv(f, t, tex, rot=None, **k):
    """Lo mismo, para un modelo normal de un bloque."""
    return pieza(_q(f, 0), _q(t, 0), tex, rot=giro(rot[0], rot[1], _q(rot[2], 0)) if rot else None, **k)


def losas(p, f, t, tex, **k):
    """Una pieza grande, partida para que el dibujo no se estire: trozos de 16 como mucho, sin las caras de dentro."""
    cortes = []
    for a, b in zip(f, t):
        n = max(1, math.ceil((b - a) / 16 - 1e-6)); cortes.append([a + (b - a) * i / n for i in range(n + 1)])
    E = []
    for i in range(len(cortes[0]) - 1):
        for j in range(len(cortes[1]) - 1):
            for l in range(len(cortes[2]) - 1):
                sin = [c for c, v in dict(west=i > 0, east=i < len(cortes[0]) - 2, down=j > 0, up=j < len(cortes[1]) - 2, north=l > 0, south=l < len(cortes[2]) - 2).items() if v] + list(k.get('sin', ()))
                if len(set(sin)) < 6:
                    E.append(p((cortes[0][i], cortes[1][j], cortes[2][l]), (cortes[0][i + 1], cortes[1][j + 1], cortes[2][l + 1]), tex, **dict(k, sin=sin)))
    return E


def oct_y(p, r, y0, y1, tex, c=(0, 0), **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []; x, z = c
    for g in (0, 45):
        rot = ('y', g, (x, 0, z)) if g else None
        for f, t in (((x - r, y0, z - w), (x + r, y1, z + w)), ((x - w, y0, z - r), (x + w, y1, z + r))):
            E.append(p(f, t, tex, rot=rot, **k))
    return E


def aro_y(p, r, y0, y1, grueso, tex, c=(0, 0), **k):
    s = r * math.tan(math.pi / 8) + 0.05; E = []; x, z = c
    for g in (0, 45):
        rot = ('y', g, (x, 0, z)) if g else None
        for f, t in (((-s, y0, r - grueso), (s, y1, r)), ((-s, y0, -r), (s, y1, -r + grueso)), ((r - grueso, y0, -s), (r, y1, s)), ((-r, y0, -s), (-r + grueso, y1, s))):
            E.append(p((f[0] + x, f[1], f[2] + z), (t[0] + x, t[1], t[2] + z), tex, rot=rot, **k))
    return E


def marco(p, f, t, g, tex):
    """Las doce vigas de una caja."""
    (x0, y0, z0), (x1, y1, z1) = f, t; E = []
    for x in (x0, x1 - g):
        for z in (z0, z1 - g):
            E.append(p((x, y0, z), (x + g, y1, z + g), tex))
        for y in (y0, y1 - g):
            E.append(p((x, y, z0 + g), (x + g, y + g, z1 - g), tex))
    for y in (y0, y1 - g):
        for z in (z0, z1 - g):
            E.append(p((x0 + g, y, z), (x1 - g, y + g, z + g), tex))
    return E


ENT = dict(uv=[0, 0, 16, 16])


# ====================================================================== las texturas
def metal(r, base, seed, ruido=1, canto=True):
    t = Tex()
    for y in range(16):
        l = h2(y, 3, seed) > 0.7
        for x in range(16):
            k = base + (l and h2(x // 5, y, seed + 1) > 0.4) * ruido - (h2(x, y, seed + 2) > 0.93) * ruido
            t.px(x, y, R(r, max(0, min(len(r) - 1, int(k)))))
    if canto:
        t.hline(0, 15, 0, R(r, min(len(r) - 1, base + 2))); t.vline(0, 0, 15, R(r, min(len(r) - 1, base + 1))); t.hline(0, 15, 15, R(r, base - 2)); t.vline(15, 0, 15, R(r, base - 1))
    return t


def brilla(c, borde):
    t = Tex(); t.rect(0, 0, 15, 15, c); t.border(0, 0, 15, 15, borde); return t


def panel():
    t = metal(BLANCO, 6, 9010); t.border(2, 2, 13, 13, R(BLANCO, 3), R(BLANCO, 9)); t.rect(3, 3, 12, 12, R(BLANCO, 5))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.px(x, y, R(ACERO, 5))
    for y in (6, 8, 10):
        t.hline(5, 10, y, R(BLANCO, 2)); t.hline(5, 10, y + 1, R(BLANCO, 7))
    return t


def banda():
    """La franja del parque: verde selva con su raya roja."""
    t = metal(BLANCO, 6, 9011); t.rect(0, 4, 15, 11, R(SELVA, 3)); t.hline(0, 15, 4, R(SELVA, 5)); t.hline(0, 15, 11, R(SELVA, 1)); t.rect(0, 7, 15, 8, R(ROJO, 4)); t.hline(0, 15, 8, R(ROJO, 3))
    for x in range(16):
        if h2(x, 9, 9012) > 0.6:
            t.px(x, 9 + int(h2(x, 1, 9013) * 2), R(SELVA, 4))
    return t


def tira(fs, nombre, tiempo):
    im = Image.new('RGBA', (16, 16 * len(fs)))
    for i, f in enumerate(fs):
        im.paste(f.img(), (0, 16 * i))
    p = f'{px.OUT}/textures/block/{nombre}.png'; im.save(p); json.dump({'animation': {'frametime': tiempo}}, open(p + '.mcmeta', 'w'), indent=2)


def pantalla(fr, n=8):
    """El árbol genético: la hélice girando y las letras que van pasando."""
    t = Tex(); t.rect(0, 0, 15, 15, (6, 18, 10, 255)); t.border(0, 0, 15, 15, R(ACERO, 6), R(ACERO, 3))
    for y in range(1, 15):
        a = y * 0.8 + fr * 2 * math.pi / n; x0, x1 = 5 + 2.6 * math.sin(a), 5 - 2.6 * math.sin(a)
        if y % 2:
            for x in range(int(min(x0, x1)) + 1, int(max(x0, x1)) + 1):
                t.px(x, y, R(SELVA, 4))
        t.px(round(x0), y, R(AMBAR, 5 if math.cos(a) > 0 else 3)); t.px(round(x1), y, R(SELVA, 7 if math.cos(a) < 0 else 5))
        for x in range(10, 14):
            if h2(x, y + fr, 9020) > 0.42:
                t.px(x, y, R(SELVA, 4 + int(3 * h2(x, y + fr, 9021))) if x < 12 else R(AMBAR, 3 + int(3 * h2(x, y + fr, 9022))))
    return t


def pantalla2(fr, n=8):
    """La del pulso de los huevos."""
    t = Tex(); t.rect(0, 0, 15, 15, (18, 8, 4, 255)); t.border(0, 0, 15, 15, R(ACERO, 6), R(ACERO, 3))
    for k, y in enumerate((4, 8, 12)):
        for x in range(1, 15):
            f = (x + fr * 2 + k * 5) % 14; h = {5: -1, 6: -3, 7: 2, 8: -1}.get(f, 0)
            t.px(x, max(1, min(14, y + h)), R(AMBAR, 5 if f in (6, 7) else 4))
    return t


def tablas(r, base, seed, ancho=4, vertical=True):
    t = Tex()
    for y in range(16):
        for x in range(16):
            a, l = (x, y) if vertical else (y, x); n = a // ancho; b = a % ancho
            k = base + int(h2(n, 1, seed) * 2) + (h2(a, l // 4, seed + 1) > 0.68) - (h2(a, l // 3, seed + 2) > 0.8)
            if b == ancho - 1:
                k = base - 2
            elif b == 0:
                k += 1
            t.px(x, y, R(r, max(0, min(len(r) - 1, k))))
    return t


def tronco():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 3 + 1.6 * math.sin((x + 0.5) * math.pi / 16) + (h2(x, y // 5, 9030) - 0.5) * 2.2 - (h2(x, y // 3, 9031) > 0.88) * 1.5
            t.px(x, y, R(MADERA, max(0, min(7, int(k)))))
    return t


def corte():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); t.px(x, y, R(MADERA, 1 if d > 7.4 else 6 if int(d * 1.3) % 2 else 5))
    return t


def hormigon(sillares=False):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 4 + (h2(x // 2, y // 2, 9040) - 0.5) * 1.4 + (h2(x, y, 9041) - 0.5) * 1.3
            if sillares:
                fila = y // 8; xx = (x + fila * 8) % 16
                k += (h2(fila, (x + fila * 8) // 16, 9042) - 0.5) * 1.2
                if y % 8 == 7 or xx == 15:
                    k -= 2.4
                elif y % 8 == 0 or xx == 0:
                    k += 1
            t.px(x, y, R(PIEDRA, max(0, min(7, int(round(k))))))
    return t


def musgo():
    """Hiedra que cuelga: transparente donde no hay."""
    t = Tex()
    for x in range(16):
        largo = 3 + int(12 * h2(x // 2, 1, 9050))
        for y in range(largo):
            if h2(x, y, 9051) > 0.24:
                t.px(x, y, R(SELVA, 2 + int(4.5 * h2(x, y, 9052))))
    return t


def aviso():
    """La placa: triángulo amarillo con el rayo."""
    t = Tex(); t.rect(0, 0, 15, 15, R(ROJO, 4)); t.border(0, 0, 15, 15, R(ROJO, 5), R(ROJO, 2)); t.rect(1, 1, 14, 14, (240, 196, 40, 255)); t.border(1, 1, 14, 14, (255, 224, 110, 255), (190, 140, 20, 255))
    for x, y in ((9, 2), (8, 3), (8, 4), (7, 5), (7, 6), (6, 7), (7, 7), (8, 7), (9, 7), (8, 8), (8, 9), (7, 10), (7, 11), (6, 12), (8, 2), (7, 4), (6, 6), (7, 8), (9, 6), (6, 5), (7, 9), (6, 11), (7, 3), (8, 6), (8, 5)):
        t.px(x, y, (24, 20, 16, 255))
    return t


def cartel():
    """Madera roja pintada, con el borde amarillo gastado."""
    t = tablas(ROJO, 2, 9060, 5, vertical=False)
    for x in range(16):
        if h2(x, 2, 9061) > 0.9:
            t.px(x, int(h2(x, 3, 9062) * 15), R(MADERA, 3))
    return t


def cable(fr=None):
    """Acero trenzado. Con corriente, un destello azul lo recorre."""
    t = Tex()
    for x in range(16):
        for y in range(16):
            t.px(x, y, R(ACERO, 5 + (1 if (x + y) % 4 < 2 else -1)))
            if fr is not None:
                d = (x - fr * 2) % 16
                if d < 5:
                    t.px(x, y, R(AZUL, (4, 6, 5, 4, 3)[d]))
    return t


def paja():
    t = Tex(); t.rect(0, 0, 15, 15, R(PAJA, 2))
    for i in range(64):
        x, y, g = h2(i, 1, 9070) * 16, h2(i, 2, 9071) * 16, h2(i, 3, 9072) * math.pi; c = R(PAJA, 1 + int(6 * h2(i, 4, 9073)))
        for l in range(5):
            t.px(int(x + math.cos(g) * l) % 16, int(y + math.sin(g) * l) % 16, c)
    return t


def cuerda():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (x + y) % 4; t.px(x, y, R(PAJA, 1 if k == 3 else 4 if k == 1 else 3))
    return t


def hueso():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HUESO, max(0, min(7, 5 + (h2(x // 2, y // 3, 9080) > 0.7) - (h2(x, y, 9081) > 0.88) * 2))))
    t.hline(0, 15, 15, R(HUESO, 3)); return t


def cristal():
    t = Tex(); t.rect(0, 0, 15, 15, (206, 232, 226, 34)); t.border(0, 0, 15, 15, (232, 248, 244, 110))
    for i in range(5):
        t.px(3 + i, 11 - i, (255, 255, 255, 110)); t.px(4 + i, 11 - i, (255, 255, 255, 70))
    return t


def tierra():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(ramp('#5b432c', '#72563a', '#8a6b4a', '#a2815c', '#b99a74'), int(h2(x, y, 9090) * 3 + h2(x // 3, y // 3, 9091) * 2)))
    return t


# ---------------------------------------------------------------------- los fósiles, encima de la piedra
FOSILES = [
    # una cabeza de carnívoro
    ['................', '................', '....######......', '..##########....', '.####..#######..', '.###....###.###.', '.####..####..##.', '.#############..', '.##########.....', '..#.#.#.#.##....', '.#########..##..', '..#.#.#.####....', '..########......', '................', '................', '................'],
    # una caracola de piedra (ammonites)
    ['................', '................', '.....######.....', '...##.#..#.##...', '..#..######..#..', '..#.##....##.#..', '.##.#..##..#.##.', '.#..#.#..#.#..#.', '.##.#.##.#.#.##.', '.#..##..##.#..#.', '..#...###..#.##.', '..##.#...##..#..', '...##.####.##...', '.....##..##.....', '................', '................'],
    # las costillas y el espinazo
    ['................', '..............#.', '............###.', '..........###...', '...#...####..#..', '...#..###.#...#.', '..#..##.#..#..#.', '..#.##..#...#...', '.#.##.#..#...#..', '.###..#...#.....', '.##.#..#...#....', '.#...#..#.......', '......#..#......', '.......#........', '................', '................'],
]


def fosil(i, hondo=False):
    """Los huesos con su sombra, transparente alrededor."""
    t = Tex(); m = FOSILES[i]
    for y in range(16):
        for x in range(16):
            if m[y][x] == '#':
                arr, aba = y > 0 and m[y - 1][x] == '#', y < 15 and m[y + 1][x] == '#'
                t.px(x, y, R(HUESO, 4 + (not arr) * 2 - (not aba) - (h2(x, y, 9100 + i) > 0.8)))
            elif y > 0 and m[y - 1][x] == '#' or x > 0 and m[y][x - 1] == '#':
                t.px(x, y, (20, 18, 16, 120))
    return t


def ambar_mena():
    t = Tex()
    for cx, cy, r, s in ((4, 4, 2.6, 1), (11, 7, 3.1, 2), (5.5, 11.6, 2.4, 3), (12.6, 13, 1.6, 4), (12, 1.6, 1.4, 5)):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, (y - cy) * 1.1) + (h2(x, y, 9110 + s) - 0.5) * 0.9
                if d < r:
                    k = 4 + ((x - cx) + (y - cy) < -r * 0.4) * 2 - ((x - cx) + (y - cy) > r * 0.6) * 2
                    t.px(x, y, R(AMBAR, k))
                elif d < r + 1 and t.get(x, y)[3] == 0:
                    t.px(x, y, (24, 14, 6, 130))
    t.px(11, 7, R(AMBAR, 0)); t.px(10, 6, R(AMBAR, 1)); t.px(12, 8, R(AMBAR, 1)); t.px(10, 8, R(AMBAR, 1))
    return t


def texturas():
    save(metal(BLANCO, 7, 9000), 'jl_lisa'); save(banda(), 'jl_banda'); save(panel(), 'jl_panel'); save(metal(ACERO, 3, 9001), 'jl_osc'); save(metal(ACERO, 6, 9002), 'jl_acero'); save(metal(ACERO, 2, 9003, canto=False), 'jl_grafito')
    save(brilla(R(AMBAR, 5), R(AMBAR, 6)), 'jl_ambar'); save(brilla(R(AMBAR, 1), R(AMBAR, 2)), 'jl_apagado'); save(brilla(R(SELVA, 7), R(SELVA, 6)), 'jl_verde'); save(brilla(R(AZUL, 4), R(AZUL, 5)), 'jl_azul'); save(metal(ROJO, 4, 9004), 'jl_rojo')
    tira([pantalla(i) for i in range(8)], 'jl_pantalla', 3); tira([pantalla2(i) for i in range(7)], 'jl_pantalla2', 3)
    save(cristal(), 'jl_cristal'); save(paja(), 'jl_paja'); save(tablas(MADERA, 3, 9005, 5), 'jl_tabla'); save(tronco(), 'jl_tronco'); save(corte(), 'jl_corte'); save(hormigon(), 'jl_hormigon'); save(hormigon(True), 'jl_sillar')
    save(aviso(), 'jl_aviso'); save(cable(), 'jl_cable'); tira([cable(i if i < 8 else None) for i in range(20)], 'jl_cable_vivo', 1); save(hueso(), 'jl_hueso'); save(cartel(), 'jl_cartel'); save(cuerda(), 'jl_cuerda'); save(musgo(), 'jl_musgo'); save(tierra(), 'jl_tierra')
    t = Tex(); t.rect(0, 0, 15, 15, (232, 232, 232, 255)); t.border(0, 0, 15, 15, (255, 255, 255, 255)); save(t, 'jl_adn')
    t = Tex()
    for x in range(16):
        for y in range(16):
            t.px(x, y, R(PAJA, 5 - (x % 3 == 2) * 2 - (y > 12)))
    save(t, 'jl_cepillo')
    for i in range(3):
        save(fosil(i), f'fosil_{i}')
    save(ambar_mena(), 'ambar_piedra')


def build_fosiles():
    def cubo(base, encima):
        c = lambda t: {f: fc(t, f) for f in ('north', 'south', 'east', 'west', 'up', 'down')}
        return [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {k: fc('#lado' if k in LADOS else '#arriba', k) for k in c('')}}, {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': c('#encima')}]
    # la piedra del juego, y encima los huesos: tres dibujos distintos, al azar
    for n, lado, arriba in (('fosil_piedra', 'stone', 'stone'), ('fosil_pizarra', 'deepslate', 'deepslate_top'), ('fosil_arenisca', 'sandstone', 'sandstone_top'), ('fosil_fondo', 'gravel', 'gravel'), ('mena_ambar', 'stone', 'stone')):
        capas = ['ambar_piedra'] if n == 'mena_ambar' else [f'fosil_{i}' for i in range(3)]
        vs = []
        for i, c in enumerate(capas):
            nombre = n + (f'_{i}' if i else '')
            json.dump(block_model(dict(lado='minecraft:block/' + lado, arriba='minecraft:block/' + arriba, encima=N + c, particle='minecraft:block/' + lado), cubo(lado, c), parent='minecraft:block/block', render_type='minecraft:cutout'),
                      open(f'{px.OUT}/models/block/{nombre}.json', 'w'))
            vs += [B(nombre), B(nombre, y=90), B(nombre, y=180)]
        estado(n, {'variants': {'': vs}}); de_bloque(n)


# ====================================================================== el laboratorio
GIRO = {'south': 0, 'west': 90, 'north': 180, 'east': 270}


def build_limpiadora():
    for activa in (False, True):
        E = []; a = E.append
        a(sv((-8, 0, -8), (8, 1.6, 8), '#osc')); a(sv((-7.4, 1.6, -7.4), (7.4, 6, 7.4), '#lisa', south='#banda', north='#banda', east='#panel', west='#panel')); a(sv((-8, 5.4, -8), (8, 7, 8), '#acero'))
        # la bandeja con tierra
        a(sv((-6.4, 6.6, -6.4), (6.4, 7.3, 6.4), '#tierra'))
        # los postes, el techo y los cristales
        for x in (-8, 6.6):
            for z in (-8, 6.6):
                a(sv((x, 7, z), (x + 1.4, 14, z + 1.4), '#osc'))
        E += [sv((-8, 13.6, -8), (8, 16, 8), '#lisa', south='#banda', north='#banda', up='#panel', down='#graf'), sv((-5, 15.8, -5), (5, 16.4, 5), '#osc'), sv((-3.4, 16, -3.4), (3.4, 16.9, 3.4), '#acero')]
        luz = '#ambar' if activa else '#apagado'; b = 'todo' if activa else ()
        for s in (-1, 1):
            a(sv((s * 5 - 0.7, 13.2, -5), (s * 5 + 0.7, 13.7, 5), luz, brillo=b)); a(sv((s * 6.2 - 0.6, 2.4, 7.2), (s * 6.2 + 0.6, 3.6, 7.8), '#verde' if activa else '#apagado', brillo=b))
        # el cajón de lo que sale
        a(sv((-3.6, 1.8, 7), (3.6, 4.8, 8), '#osc')); a(sv((-3, 2.3, 7.6), (3, 4.2, 8.2), '#acero')); a(sv((-1.2, 3, 8), (1.2, 3.5, 8.6), '#osc'))
        for c, f, t in (('south', (-6.6, 7, 7.2), (6.6, 13.6, 7.3)), ('north', (-6.6, 7, -7.3), (6.6, 13.6, -7.2)), ('east', (7.2, 7, -6.6), (7.3, 13.6, 6.6)), ('west', (-7.3, 7, -6.6), (-7.2, 13.6, 6.6))):
            otro = {'south': 'north', 'north': 'south', 'east': 'west', 'west': 'east'}[c]
            a(sv(f, t, '#cristal', sin=[k for k in ('north', 'south', 'east', 'west', 'up', 'down') if k not in (c, otro)], **{c: fc('#cristal', **ENT), otro: fc('#cristal', **ENT)}))
        modelo('limpiadora_fosiles' + ('_activa' if activa else ''), E, rt='minecraft:translucent')
    estado('limpiadora_fosiles', {'variants': {f'activa={str(a).lower()},facing={f}': B('limpiadora_fosiles' + ('_activa' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}}); de_bloque('limpiadora_fosiles')
    # el carro que corre por el techo, y el brazo con el cepillo que cuelga de él (su techo es el origen)
    modelo('limpiadora_carro', [bv((-6.4, -1, -0.7), (6.4, 0, 0.7), '#acero'), bv((-1.6, -1.6, -1.6), (1.6, -0.3, 1.6), '#osc')])
    modelo('limpiadora_brazo', [bv((-0.6, -3.2, -0.6), (0.6, 0, 0.6), '#acero'), bv((-1, -2.6, -1), (1, -1.8, 1), '#rojo'), bv((-1.5, -4, -1), (1.5, -3.1, 1), '#osc'), bv((-1.3, -5.4, -0.7), (1.3, -4, 0.7), '#cepillo')])


def build_secuenciador():
    for activa in (False, True):
        E = []; a = E.append; luz = '#ambar' if activa else '#apagado'; b = 'todo' if activa else ()
        a(sv((-8, 0, -8), (8, 1.6, 8), '#osc')); a(sv((-7.5, 1.6, -7.5), (7.5, 9, 3), '#lisa', west='#panel', east='#panel', north='#panel')); a(sv((-7.5, 1.6, 3), (7.5, 7, 7), '#lisa', south='#banda'))
        a(sv((-8, 8.6, -8), (8, 9.8, 3.4), '#acero'))
        # la mesa inclinada con las teclas
        a(sv((-7, 6.2, 2.6), (7, 7.4, 7.8), '#osc', rot=('x', 22.5, (0, 7, 3))))
        for i in range(10):
            a(sv((-6 + i % 5 * 1.5, 7.3, 4 + i // 5 * 1.6), (-5 + i % 5 * 1.5, 7.8, 5 + i // 5 * 1.6), ('#verde', '#ambar', '#azul')[(i * 2 + i // 5) % 3] if activa else '#apagado', brillo=b, rot=('x', 22.5, (0, 7, 3))))
        a(sv((2.4, 7.3, 4), (6, 7.7, 6.8), '#acero', rot=('x', 22.5, (0, 7, 3))))
        # la pantalla
        a(sv((-7.6, 9.6, -1.4), (0.6, 16, 0.6), '#osc')); a(sv((-7, 10.2, 0.4), (0, 15.4, 0.9), '#osc', sin=('north',), south=fc('#pant' if activa else '#graf', glow=activa, **ENT)))
        a(sv((-4.4, 9, -2), (-2.6, 11, -1), '#acero'))
        # el tubo de la hélice, a la derecha
        c = (4.4, -2.6)
        E += oct_y(sv, 3.3, 9.6, 11, '#acero', c) + oct_y(sv, 3.3, 20.4, 22, '#acero', c) + oct_y(sv, 2.6, 22, 22.8, '#osc', c) + oct_y(sv, 2.4, 10.9, 11.3, luz, c, brillo=b) + oct_y(sv, 2.4, 20.1, 20.5, luz, c, brillo=b)
        a(sv((c[0] - 0.5, 11, c[1] - 3.3), (c[0] + 0.5, 20.4, c[1] - 2.7), '#acero'))
        # los tres frascos de detrás
        for i in range(3):
            x = -6 + i * 2.4
            a(sv((x - 0.7, 9.8, -6), (x + 0.7, 13, -4.6), ('#verde', '#ambar', '#azul')[i], brillo=b)); a(sv((x - 0.9, 13, -6.2), (x + 0.9, 13.8, -4.4), '#osc'))
        a(sv((-7.2, 9.6, -6.6), (0.2, 10.4, -4), '#acero'))
        modelo('secuenciador_adn' + ('_activo' if activa else ''), E)
    estado('secuenciador_adn', {'variants': {f'activa={str(a).lower()},facing={f}': B('secuenciador_adn' + ('_activo' if a else ''), y=g) for a in (False, True) for f, g in GIRO.items()}}); de_bloque('secuenciador_adn')
    modelo('secuenciador_tubo', oct_y(bv, 2.9, 0, 9.4, '#cristal', sin=('up', 'down')), rt='minecraft:translucent')
    E = []
    for i in range(15):
        g = i * 27 * math.pi / 180; y = i * 0.62; dx, dz = 1.7 * math.cos(g), 1.7 * math.sin(g)
        for s in (-1, 1):
            e = bv((s * dx - 0.42, y, s * dz - 0.42), (s * dx + 0.42, y + 0.7, s * dz + 0.42), '#adn' if s > 0 else '#ambar', brillo='todo')
            if s > 0:
                for c in e['faces'].values():
                    c['tintindex'] = 0
            E.append(e)
        if i % 2 == 0:
            for j in (-0.55, -0.2, 0.2, 0.55):
                E.append(bv((dx * j - 0.22, y + 0.2, dz * j - 0.22), (dx * j + 0.22, y + 0.6, dz * j + 0.22), '#lisa', brillo='todo'))
    modelo('secuenciador_helice', E)


def nidos():
    """Dónde va cada nido en la mesa: uno delante y dos detrás."""
    return [(-12.4 if i == 0 else 0 if i == 1 else 12.4, 5 if i != 1 else 12) for i in range(3)]


def build_incubadora():
    E = []; a = E.append
    # la peana y el pie
    E += oct_y(bv, 21, 0, 3, '#osc') + oct_y(bv, 21.6, 0, 1.4, '#acero') + oct_y(bv, 13, 3, 12, '#lisa') + oct_y(bv, 13.6, 6, 8.6, '#rojo') + oct_y(bv, 14.4, 3, 4.4, '#acero') + oct_y(bv, 18, 10.6, 12.6, '#graf')
    # la mesa redonda
    E += oct_y(bv, 22, 12.4, 16, '#lisa') + oct_y(bv, 22.5, 13.4, 15, '#osc') + oct_y(bv, 21, 16, 16.5, '#acero') + aro_y(bv, 22.7, 14, 14.4, 0.4, '#ambar', brillo='todo')
    # los nidos, con su paja
    for x, z in nidos():
        E += oct_y(bv, 5.4, 16.4, 17.8, '#osc', (x, z)) + aro_y(bv, 5.6, 17, 18.6, 1.2, '#lisa', (x, z)) + oct_y(bv, 4.5, 17.8, 18.3, '#paja', (x, z)) + aro_y(bv, 4.7, 18, 19.2, 1.3, '#paja', (x, z))
    # la espalda: el armario con las pantallas
    E += losas(bv, (-15, 16, -22), (15, 40, -16), '#lisa'); E += [bv((-15.6, 16, -22.4), (15.6, 18, -15.4), '#acero'), bv((-15.6, 27, -22.2), (15.6, 30, -15.8), '#banda')]
    for x in (-10, 0, 10):
        a(bv((x - 4.2, 30.8, -16.4), (x + 4.2, 38.6, -15.6), '#osc')); a(bv((x - 3.6, 31.4, -15.8), (x + 3.6, 38, -15.3), '#osc', sin=('north',), south=fc('#pant2' if x else '#pant', glow=True, **ENT)))
        for k in range(3):
            a(bv((x - 3 + k * 2.4, 22, -16.2), (x - 1.8 + k * 2.4, 23.2, -15.5), ('#verde', '#ambar', '#azul')[k], brillo='todo'))
    # las costillas que llevan la tapa
    for s in (-1, 1):
        a(bv((s * 18.6 - 2, 14, -15), (s * 18.6 + 2, 40, -10), '#lisa')); a(bv((s * 18.6 - 2.4, 24, -15.4), (s * 18.6 + 2.4, 26, -9.6), '#rojo')); a(bv((s * 20.4 - 0.3, 28, -13.4), (s * 20.4 + 0.3, 38, -11.6), '#ambar', brillo='todo'))
    modelo('incubadora_base', E)
    # lo de arriba (hecho 12 más abajo): la tapa y las lámparas de calor
    E = []; a = E.append; baja = 12; p = lambda f, t, tex, rot=None, **k: bv((f[0], f[1] - baja, f[2]), (t[0], t[1] - baja, t[2]), tex, rot=(rot[0], rot[1], (rot[2][0], rot[2][1] - baja, rot[2][2])) if rot else None, **k)
    E += oct_y(p, 21, 41, 44.6, '#lisa') + oct_y(p, 21.6, 42, 43.4, '#osc') + oct_y(p, 17, 44.6, 46.4, '#acero') + oct_y(p, 9, 46.4, 47.8, '#osc') + oct_y(p, 19.8, 40.4, 41, '#graf')
    E += losas(p, (-15, 40, -22), (15, 44, -16), '#lisa')
    for s in (-1, 1):
        a(p((s * 18.6 - 2, 40, -15), (s * 18.6 + 2, 43, -10), '#lisa'))
        a(p((s * 6 - 1, 46.4, -8), (s * 6 + 1, 47.6, 8), '#rojo'))
    for x, z in nidos():
        E += oct_y(p, 2, 36.6, 40.6, '#osc', (x, z)) + oct_y(p, 3.6, 34.4, 36.8, '#acero', (x, z))
    modelo('incubadora_alta', E)
    # la luz de las lámparas: aparte, porque cambia con el calor
    E = []
    for x, z in nidos():
        for e in oct_y(p, 3, 34, 34.5, '#adn', (x, z), brillo='todo'):
            for c in e['faces'].values():
                c['tintindex'] = 0
            E.append(e)
    modelo('incubadora_calor', E)
    # el cristal de delante y de los lados
    E = [e for e in oct_y(p, 20.4, 16.5, 41, '#cristal', sin=('up', 'down'))]
    for e in E:
        e['faces'] = {k: v for k, v in e['faces'].items()}
    modelo('incubadora_cristal', E, rt='minecraft:translucent')
    # el brazo del centro, en tres trozos: el pie, que gira; el brazo y la pinza
    modelo('incubadora_pie', oct_y(bv, 3.4, 0, 1.6, '#osc') + oct_y(bv, 2.4, 1.6, 4, '#lisa') + [bv((-1.8, 3.4, -1.2), (-1, 7, 1.2), '#acero'), bv((1, 3.4, -1.2), (1.8, 7, 1.2), '#acero')])
    modelo('incubadora_brazo', [bv((-1, -1, -1), (1, 9, 1), '#lisa'), bv((-1.2, 3, -1.2), (1.2, 5, 1.2), '#rojo'), bv((-1.4, 8, -1.4), (1.4, 10.6, 1.4), '#osc')])
    modelo('incubadora_mano', [bv((-0.8, -0.8, -0.8), (0.8, 6, 0.8), '#acero'), bv((-1.6, 5.4, -1), (1.6, 6.8, 1), '#osc'), bv((-1.6, 6.8, -0.5), (-1, 9, 0.5), '#acero'), bv((1, 6.8, -0.5), (1.6, 9, 0.5), '#acero'), bv((-0.4, 6.8, -0.4), (0.4, 7.4, 0.4), '#verde', brillo='todo')])
    modelo('incubadora_dinos', [pieza((0, 0, 0), (16, 16, 16), '#lisa')]); estado('incubadora_dinos', {'variants': {'': B('incubadora_dinos')}})


# ====================================================================== las vallas
ALTURAS = (2.4, 7.8, 13.2)


def build_vallas():
    vs = {}
    for parte in range(5):
        for viva in (False, True):
            E = []; a = E.append; y0 = 0
            if parte == 0:
                a(sv((-6, 0, -6), (6, 3, 6), '#horm')); a(sv((-5, 3, -5), (5, 5, 5), '#horm')); y0 = 5
                for x in (-1, 1):
                    for z in (-1, 1):
                        a(sv((x * 4.4 - 0.6, 5, z * 4.4 - 0.6), (x * 4.4 + 0.6, 5.7, z * 4.4 + 0.6), '#acero'))
            alto = 11 if parte == 4 else 16
            # cuatro perfiles y la cruz de cada cara
            for x in (-1, 1):
                for z in (-1, 1):
                    a(sv((x * 2.7 - 0.7, y0, z * 2.7 - 0.7), (x * 2.7 + 0.7, alto, z * 2.7 + 0.7), '#osc'))
            a(sv((-2, y0, -2), (2, alto, 2), '#acero'))
            for s in (-1, 1):
                a(sv((-2.6, 0.2 + y0, s * 2.9 - 0.2), (2.6, 1.2 + y0, s * 2.9 + 0.2), '#rojo')); a(sv((s * 2.9 - 0.2, 0.2 + y0, -2.6), (s * 2.9 + 0.2, 1.2 + y0, 2.6), '#rojo'))
            # los aisladores: por los cuatro lados, a la altura de los cables
            for y in ALTURAS:
                if parte == 0 and y < 5 or y > alto:
                    continue
                for s in (-1, 1):
                    for f, t, tex in (((3, y - 0.9, -0.9), (4.4, y + 0.9, 0.9), '#osc'), ((4.4, y - 1.4, -1.4), (5.2, y + 1.4, 1.4), '#lisa'), ((5.2, y - 0.8, -0.8), (6.4, y + 0.8, 0.8), '#lisa'), ((6.4, y - 1.2, -1.2), (7, y + 1.2, 1.2), '#lisa')):
                        g = lambda p, q: (p, q) if s > 0 else ((-q[0], p[1], p[2]), (-p[0], q[1], q[2]))
                        f2, t2 = g(f, t); a(sv(f2, t2, tex)); a(sv((f2[2], f2[1], f2[0]), (t2[2], t2[1], t2[0]), tex))
            if parte == 1:
                # la placa de peligro, en dos esquinas
                for s in (-1, 1):
                    a(sv((-3, 3.4, s * 4.6 - 0.2), (3, 9.4, s * 4.6 + 0.2), '#osc', rot=('y', 45, (0, 0, 0)), north=fc('#aviso', **ENT), south=fc('#aviso', **ENT)))
            if parte == 4:
                a(sv((-3.8, 11, -3.8), (3.8, 12.4, 3.8), '#lisa')); a(sv((-2.8, 12.4, -2.8), (2.8, 13, 2.8), '#osc'))
                a(sv((-2, 13, -2), (2, 16.4, 2), '#ambar' if viva else '#apagado', brillo='todo' if viva else ())); a(sv((-2.6, 16.4, -2.6), (2.6, 17.2, 2.6), '#osc'))
                for x in (-1, 1):
                    for z in (-1, 1):
                        a(sv((x * 2.2 - 0.3, 13, z * 2.2 - 0.3), (x * 2.2 + 0.3, 16.4, z * 2.2 + 0.3), '#osc'))
            n = f'poste_{parte}' + ('_vivo' if viva else ''); modelo(n, E, particula='acero'); vs[f'parte={parte},viva={str(viva).lower()}'] = B(n)
    estado('poste_contencion', {'variants': vs})
    # el objeto: el pie y la punta, juntos
    p = lambda n: json.load(open(f'{px.OUT}/models/block/{n}.json'))['elements']
    def sube(e, s):
        e = json.loads(json.dumps(e))
        for k in ('from', 'to'):
            e[k][1] += s
        if 'rotation' in e:
            e['rotation']['origin'][1] += s
        return e
    modelo('poste_item', p('poste_0') + [sube(e, 14) for e in p('poste_4_vivo')], particula='acero', display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -4.2, 0], 'scale': [0.46, 0.46, 0.46]}, 'fixed': {'scale': [0.5, 0.5, 0.5], 'translation': [0, -4, 0]}, 'ground': {'scale': [0.25] * 3, 'translation': [0, 2, 0]},
           'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.3] * 3}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.3] * 3}})
    de_bloque('poste_contencion', 'poste_item')
    for viva in (False, True):
        c = '#vivo' if viva else '#cable'; b = 'todo' if viva else ()
        E = [sv((-8, y - 0.45, -0.45), (8, y + 0.45, 0.45), c, brillo=b) for y in ALTURAS]
        E += [sv((-0.5, 0, -0.35), (0.5, 16, 0.35), '#osc'), ] + [sv((-0.9, y - 0.9, -0.8), (0.9, y + 0.9, 0.8), '#acero') for y in ALTURAS]
        modelo('cable_valla' + ('_vivo' if viva else ''), E, particula='acero')
    estado('cable_valla', {'variants': {f'axis={e},viva={str(v).lower()}': B('cable_valla' + ('_vivo' if v else ''), y=g) for e, g in (('x', 0), ('z', 90)) for v in (False, True)}})


def build_comedero():
    E = []; a = E.append
    # un pesebre de troncos con refuerzos de acero, y dentro la paja
    a(sv((-7, 0, -7), (7, 2, 7), '#osc')); a(sv((-7.4, 2, -7.4), (7.4, 4.6, 7.4), '#tabla'))
    for s in (-1, 1):
        a(sv((-8, 2, s * 7 - 1), (8, 9.6, s * 7 + 1), '#tabla')); a(sv((s * 7 - 1, 2, -6), (s * 7 + 1, 9.6, 6), '#tabla'))
        a(sv((-8, 9.4, s * 7 - 1.4 if s < 0 else 5.6), (8, 11, s * 7 + 1.4 if s < 0 else 8), '#tronco') if s > 0 else sv((-8, 9.4, -8), (8, 11, -5.6), '#tronco'))
        a(sv((-8, 9.4, -5.6), (-5.6, 11, 5.6), '#tronco') if s < 0 else sv((5.6, 9.4, -5.6), (8, 11, 5.6), '#tronco'))
    for x in (-8.2, 6.6):
        for z in (-8.2, 6.6):
            a(sv((x, 0, z), (x + 1.6, 11.4, z + 1.6), '#osc'))
    a(sv((-6, 4.6, -6), (6, 7.4, 6), '#paja')); a(sv((-3, 4, 7.8), (3, 8, 8.3), '#osc')); a(sv((-2.4, 4.4, 8.2), (2.4, 7.6, 8.6), '#hueso'))
    modelo('comedero_dinos', E, particula='tabla'); estado('comedero_dinos', {'variants': {f'facing={f}': B('comedero_dinos', y=g) for f, g in GIRO.items()}}); de_bloque('comedero_dinos')


# ====================================================================== la puerta del parque
def build_puerta():
    """Las torres miden 9 bloques; las hojas, 3 de ancho y 7 de alto cada una; el dintel va en dos mitades (la otra es la misma, dada la vuelta)."""
    # la torre, en trozos de 40 de alto
    E = losas(bv, (-13, 0, -14), (13, 10, 14), '#horm') + losas(bv, (-11, 10, -12), (11, 40, 12), '#sillar'); a = E.append
    for x in (-1, 1):
        for z in (-1, 1):
            E += losas(bv, (x * 10.4 - 2, 10, z * 11.4 - 2), (x * 10.4 + 2, 40, z * 11.4 + 2), '#tronco')
            a(bv((x * 10.4 - 2.4, 9, z * 11.4 - 2.4), (x * 10.4 + 2.4, 13, z * 11.4 + 2.4), '#osc'))
    a(bv((-12.6, 24, -13.6), (12.6, 27, 13.6), '#osc'))
    for s in (-1, 1):
        a(bv((-7, 14, s * 12.2 - 0.05), (9, 30, s * 12.2 + 0.05), '#musgo', sin=('up', 'down', 'east', 'west')))
    modelo('puerta_torre', E, particula='horm')
    E = losas(bv, (-11, 0, -12), (11, 40, 12), '#sillar'); a = E.append
    for x in (-1, 1):
        for z in (-1, 1):
            E += losas(bv, (x * 10.4 - 2, 0, z * 11.4 - 2), (x * 10.4 + 2, 40, z * 11.4 + 2), '#tronco')
    for y in (6, 30):
        a(bv((-12.6, y, -13.6), (12.6, y + 3, 13.6), '#osc'))
    for s in (-1, 1):
        # la antorcha, por delante y por detrás
        a(bv((-1, 12, s * 13 - 1), (1, 14, s * 13 + 1), '#osc')); a(bv((-1.6, 12, s * 15.4 - 1.6), (1.6, 22, s * 15.4 + 1.6), '#tronco', up='#corte')); a(bv((-2.4, 20, s * 15.4 - 2.4), (2.4, 23, s * 15.4 + 2.4), '#osc')); a(bv((-1.8, 22.9, s * 15.4 - 1.8), (1.8, 23.4, s * 15.4 + 1.8), '#ambar', brillo='todo'))
        for g in (45, -45):
            e = bv((-4, 22, s * 15.4 - 0.05), (4, 33, s * 15.4 + 0.05), '#fuego', sin=('up', 'down', 'east', 'west'), rot=('y', g, (0, 0, s * 15.4)), brillo='todo'); e['shade'] = False
            for c in ('north', 'south'):
                e['faces'][c]['uv'] = [0, 0, 16, 16]
            a(e)
    modelo('puerta_antorcha', E, particula='horm')
    E = losas(bv, (-11, 0, -12), (11, 32, 12), '#sillar'); a = E.append
    for x in (-1, 1):
        for z in (-1, 1):
            E += losas(bv, (x * 10.4 - 2, 0, z * 11.4 - 2), (x * 10.4 + 2, 34, z * 11.4 + 2), '#tronco', up='#corte')
    E += losas(bv, (-13.4, 26, -14.4), (13.4, 31, 14.4), '#horm') + losas(bv, (-9, 32, -9), (9, 35, 9), '#osc'); a(bv((-7, 34.6, -7), (7, 35.6, 7), '#ambar', brillo='todo'))
    for s in (-1, 1):
        a(bv((-6, 10, s * 12.2 - 0.05), (10, 26, s * 12.2 + 0.05), '#musgo', sin=('up', 'down', 'east', 'west')))
    # dos calaveras pequeñas de adorno
        a(bv((-3, 14, min(s * 12, s * 15)), (3, 19, max(s * 12, s * 15)), '#hueso')); a(bv((-2, 11, min(s * 12, s * 16)), (2, 14.4, max(s * 12, s * 16)), '#hueso')); a(bv((-2.4, 15.6, min(s * 14.6, s * 15.3)), (-0.8, 17.4, max(s * 14.6, s * 15.3)), '#graf')); a(bv((0.8, 15.6, min(s * 14.6, s * 15.3)), (2.4, 17.4, max(s * 14.6, s * 15.3)), '#graf'))
    modelo('puerta_torre_alta', E, particula='horm')
    # las llamas de arriba, que las mueve el juego
    E = []
    for g in (45, -45):
        for d in (-3, 3):
            e = bv((-9, 0, d - 0.05), (9, 20, d + 0.05), '#fuego' if d < 0 else '#fuego1', sin=('up', 'down', 'east', 'west'), rot=('y', g, (0, 0, d)), brillo='todo'); e['shade'] = False
            for c in ('north', 'south'):
                e['faces'][c]['uv'] = [0, 0, 16, 16]
            E.append(e)
    modelo('puerta_fuego', E, particula='horm')
    # una hoja: la bisagra en x = -24, y el centro en 0. Tres trozos de alto: 40, 40 y 32
    for n, (y0, y1) in enumerate(((0, 40), (40, 80), (80, 112))):
        E = []; a = E.append; h = y1 - y0
        for i in range(8):
            x = -24 + i * 6; g = 2.2 + (i % 2) * 0.5
            E += losas(bv, (x + 0.15, 1 if n == 0 else 0, -g), (x + 5.85, h - (2 + (i * 5 % 4) if n == 2 else 0), g), '#tabla')
        # el marco de acero por los bordes y las vigas de través
        for x in (-24, 21):
            E += losas(bv, (x, 0.4 if n == 0 else 0, -3.4), (x + 3, h, 3.4), '#osc')
        for y in {0: (4, 34), 1: (18,), 2: (2, 24)}[n]:
            E += losas(bv, (-24, y, -3.8), (24, y + 5, 3.8), '#osc')
            for i in range(8):
                for s in (-1, 1):
                    a(bv((-21.8 + i * 6, y + 1.7, s * 3.9 - 0.4), (-20.2 + i * 6, y + 3.3, s * 3.9 + 0.4), '#acero'))
        # las riostras en cruz
        if n < 2:
            for k in (-1, 1):
                for s in (-1, 1):
                    a(bv((-1.6 + k * 0.01, 2, s * 3.1 - 0.5 + 0.1 * k), (1.6, 38, s * 3.1 + 0.5 + 0.1 * k), '#tronco', rot=('z', 45 * k, (0, 20, 0))))
        modelo(f'puerta_hoja_{n}', E, particula='tabla')
    # los tiradores
    modelo('puerta_tirador', [bv((-1, -5, -5.4), (1, 5, -4.4), '#acero'), bv((-1, -5, 4.4), (1, 5, 5.4), '#acero')] + [bv((-1.4, y - 1, -5), (1.4, y + 1, 5), '#osc') for y in (-5, 5)])
    # medio dintel, del centro (x = 0) hacia +x: la viga, las cuerdas y medio cartel
    E = []; a = E.append
    E += losas(bv, (0, 0, -5.6), (24, 5, 5.6), '#tronco') + losas(bv, (0, 5.4, -5), (24, 10.4, 5), '#tronco')
    for x in (5, 19):
        a(bv((x - 1.4, -0.5, -6), (x + 1.4, 10.9, 6), '#cuerda'))
    modelo('puerta_dintel', E, particula='tronco')
    # medio cartel: 40 de ancho, en dos trozos iguales de 20; el borde dorado por fuera
    E = losas(bv, (0, 0, -2.4), (24, 22, 2.4), '#cartel') + [bv((0, -1, -3), (24, 1, 3), '#osc'), bv((0, 21, -3), (24, 23, 3), '#osc')]
    modelo('puerta_cartel', E, particula='cartel')
    E = losas(bv, (0, 0, -2.4), (14, 22, 2.4), '#cartel') + [bv((0, -1, -3), (16, 1, 3), '#osc'), bv((0, 21, -3), (16, 23, 3), '#osc'), bv((13, -1.4, -3.3), (16.4, 23.4, 3.3), '#osc')]
    E += [bv((11, y, s * 2.7 - 0.4), (12.4, y + 1.4, s * 2.7 + 0.4), '#ambar') for y in (3, 17.6) for s in (-1, 1)]
    modelo('puerta_cartel_fin', E, particula='cartel')
    # la calavera de tiranosaurio del centro, de lado a lado
    E = [bv((-5, 6, -5), (5, 13, 5), '#hueso'), bv((-4.4, 5, 4), (4.4, 11, 12), '#hueso'), bv((-3.6, 4.4, 12), (3.6, 9.4, 18), '#hueso'), bv((-3.4, 1.6, 2), (3.4, 3.4, 15.6), '#hueso', rot=('x', 22.5, (0, 3.4, 2))), bv((-4.8, 2, -3), (4.8, 6, 3), '#hueso'),
         bv((-5.6, 11.6, 1), (5.6, 13.8, 6), '#hueso')]
    for s in (-1, 1):
        E += [bv((min(s * 4.3, s * 5.2), 8, 0.4), (max(s * 4.3, s * 5.2), 11.4, 4), '#graf'), bv((min(s * 3.6, s * 4.6), 7, 7), (max(s * 3.6, s * 4.6), 9.4, 10), '#graf'), bv((min(s * 2.8, s * 3.8), 7.4, 15), (max(s * 2.8, s * 3.8), 8.6, 17), '#graf'), bv((s * 4.8 - 0.3, 9, 1.4), (s * 4.8 + 0.6, 10.2, 2.6), '#ambar', brillo='todo')]
        for i in range(6):
            z = 5.4 + i * 2.1; w = 4 if z < 12 else 3.2
            E += [bv((s * w - 0.5, 2.6 if i % 2 else 3.2, z), (s * w + 0.5, 5.4, z + 1.1), '#hueso')]
    modelo('puerta_calavera', E, particula='hueso')
    modelo('puerta_parque', [pieza((0, 0, 0), (16, 16, 16), '#sillar')], particula='sillar'); estado('puerta_parque', {'variants': {'': B('puerta_parque')}})
    modelo('hoja_puerta', [], particula='tabla'); estado('hoja_puerta', {'variants': {'': B('hoja_puerta')}})


# ====================================================================== los objetos con cuerpo: el huevo, el rifle y el dardo volando
def build_objetos():
    # el huevo: a capas, con las manchas del color de la especie (tintindex 1)
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HUESO, max(0, min(7, 5 + (h2(x // 2, y // 2, 9200) > 0.72) - (h2(x, y, 9201) > 0.86)))))
    save(t, 'huevo_cascara')
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = h2(x // 2, y // 2, 9210) * 0.6 + h2((x + 1) // 3, (y + 1) // 3, 9211) * 0.6
            if k > 0.68:
                v = 255 if k > 0.86 else 214; t.px(x, y, (v, v, v, 255))
    save(t, 'huevo_manchas')
    E = []
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        for y0, y1, r in ((0, 1.4, 3), (1.4, 3, 4.5), (3, 8, 5.6), (8, 10.6, 5), (10.6, 12.8, 4), (12.8, 14.4, 2.7), (14.4, 15.4, 1.3)):
            w = r * math.tan(math.pi / 8) + 0.03
            for a, b in ((r, w), (w, r)):
                for tex, o in (('#cascara', 0), ('#manchas', 0.03)):
                    e = pieza((8 - a - o, y0 - o, 8 - b - o), (8 + a + o, y1 + o, 8 + b + o), tex, rot=rot, off=(int(y0 * 3 + g) % 7, int(y0) % 9))
                    if o:
                        for c in e['faces'].values():
                            c['tintindex'] = 1
                    E.append(e)
    disp = {'gui': {'rotation': [16, 30, 0], 'translation': [0, 0.3, 0], 'scale': [0.98] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.45] * 3}, 'fixed': {'scale': [0.8] * 3}, 'head': {'translation': [0, 13, 0]},
            'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.55] * 3}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.42] * 3}}
    json.dump(block_model(dict(cascara=N + 'huevo_cascara', manchas=N + 'huevo_manchas', particle=N + 'huevo_cascara'), E, parent='minecraft:block/block', render_type='minecraft:cutout', display=disp), open(f'{px.OUT}/models/item/huevo_dino.json', 'w'))
    # el rifle: apunta a +z, como la pistola de Cromo. Culata de madera, cañón largo con silenciador, mira y la botella de gas
    p = pieza
    E = [p((6.8, 8, 2), (9.2, 11, 15), '#osc'), p((7, 11, 3), (9, 11.8, 14), '#acero'), p((7.2, 8.8, 15), (8.8, 10.4, 27), '#acero'), p((6.7, 8.3, 25), (9.3, 10.9, 31.6), '#osc'), p((7.4, 9, 31.4), (8.6, 10.2, 31.8), '#graf'),
         p((6.9, 6.8, 14), (9.1, 8.8, 23), '#tabla'), p((6.7, 6.6, 17), (9.3, 9, 18), '#osc'), p((7, 7, -8), (9, 10.6, 2), '#tabla'), p((6.9, 4.8, -9.4), (9.1, 10.8, -6.6), '#osc'), p((7, 5.2, -7), (9, 7.4, -1), '#tabla', rot=giro('x', 22.5, (8, 7, -1))),
         p((7, 3, 1.4), (9, 8.4, 4), '#tabla', rot=giro('x', 22.5, (8, 8, 3))), p((7.5, 5.8, 5), (8.5, 6.4, 8.4), '#acero'), p((7.6, 6.2, 6.4), (8.4, 8, 7.2), '#osc'), p((7.5, 6, 8), (8.5, 8.2, 8.6), '#acero'),
         # la mira
         p((7.6, 11.6, 5), (8.4, 13, 6.4), '#osc'), p((7.6, 11.6, 11), (8.4, 13, 12.4), '#osc'), p((7, 12.8, 3.6), (9, 14.8, 14), '#osc'), p((6.7, 12.5, 13), (9.3, 15.1, 15.6), '#osc'), p((6.8, 12.6, 2), (9.2, 15, 4), '#osc'), p((7.2, 13, 15.3), (8.8, 14.6, 15.8), '#azul', brillo='todo'),
         p((7.2, 13, 1.8), (8.8, 14.6, 2.2), '#verde', brillo='todo'), p((7.5, 14.8, 8), (8.5, 15.6, 9.4), '#rojo'),
         # la botella de gas, los dardos de repuesto y el anillo rojo
         p((7, 5, 9.4), (9, 7, 14.4), '#rojo'), p((7.4, 5.4, 14.2), (8.6, 6.6, 15), '#acero'), p((9.1, 8.6, 6), (10, 10.4, 12), '#lisa')]
    E += [p((9.8, 8.9, 6.6 + i * 1.8), (10.4, 10.1, 7.6 + i * 1.8), '#verde', brillo='todo') for i in range(3)] + [p((6.6, 8.4, 12.6), (9.4, 11.1, 13.4), '#rojo')]
    m = {'rotation': [0, 180, 0], 'translation': [0, 1.6, 1.4], 'scale': [0.6] * 3}; t = {'rotation': [0, 180, 0], 'translation': [0, 1, 0.4], 'scale': [0.78] * 3}
    disp = {'firstperson_righthand': m, 'firstperson_lefthand': m, 'thirdperson_righthand': t, 'thirdperson_lefthand': t, 'gui': {'rotation': [24, -52, 0], 'translation': [1.6, -0.6, 0], 'scale': [0.5] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.42] * 3},
            'fixed': {'rotation': [0, 90, 0], 'translation': [-1.6, 0, 0], 'scale': [0.5] * 3}}
    tex = {k: N + T[k] for k in ('osc', 'acero', 'graf', 'tabla', 'azul', 'verde', 'rojo', 'lisa')}; tex['particle'] = N + 'jl_osc'
    json.dump(block_model(tex, E, parent='minecraft:block/block', display=disp), open(f'{px.OUT}/models/item/rifle_dardos.json', 'w'))
    E = [bv((-0.7, 7.3, -2), (0.7, 8.7, 2.4), '#verde', brillo='todo'), bv((-0.9, 7.1, 2.2), (0.9, 8.9, 3), '#acero'), bv((-0.9, 7.1, -2.8), (0.9, 8.9, -2), '#acero'), bv((-0.2, 7.8, 3), (0.2, 8.2, 6.4), '#acero'), bv((-0.1, 6.2, -5.6), (0.1, 9.8, -2.6), '#rojo'), bv((-1.8, 7.9, -5.6), (1.8, 8.1, -2.6), '#rojo')]
    modelo('dardo_vuelo', E)


# ====================================================================== verlo
def puerta_montada(abierta=0):
    from iconos_vehiculos import colocar
    from render import rot_matrix
    P = (8, -8, 8); m = []
    for x in (-56, 56):
        m += [colocar(N + 'puerta_torre', P, (x, 0, 0)), colocar(N + 'puerta_antorcha', P, (x, 40, 0)), colocar(N + 'puerta_antorcha', P, (x, 80, 0)), colocar(N + 'puerta_torre_alta', P, (x, 112, 0)), colocar(N + 'puerta_fuego', P, (x, 147, 0))]
    for lado in (-1, 1):
        r = rot_matrix('y', (0 if lado < 0 else 180) - lado * -100 * abierta * (1 if lado < 0 else 1))
        bis = np.array([lado * 48, 0, 0.])
        for n in range(3):
            m.append(colocar(N + f'puerta_hoja_{n}', P, tuple(bis + r @ np.array([24, n * 40, 0.])), r))
        m.append(colocar(N + 'puerta_tirador', P, tuple(bis + r @ np.array([42, 50, 0.])), r))
        q = rot_matrix('y', 0 if lado > 0 else 180)
        m += [colocar(N + 'puerta_dintel', P, tuple(q @ np.array([k * 24, 112, 0.])), q) for k in (0, 1)] + [colocar(N + 'puerta_cartel', P, (0, 125, 0), q), colocar(N + 'puerta_cartel_fin', P, tuple(q @ np.array([24, 125, 0.])), q)]
    m.append(colocar(N + 'puerta_calavera', P, (0, 147, -4)))
    return m


def incubadora_montada():
    from iconos_vehiculos import colocar
    from render import rot_matrix
    P = (8, -8, 8); r = rot_matrix('x', 40)
    m = [colocar(N + 'incubadora_base', P, (0, 0, 0)), colocar(N + 'incubadora_alta', P, (0, 12, 0)), colocar(N + 'incubadora_calor', P, (0, 12, 0)), colocar(N + 'incubadora_pie', P, (0, 16.5, -3)), colocar(N + 'incubadora_brazo', P, (0, 22.5, -3), r),
         colocar(N + 'incubadora_mano', P, tuple(np.array([0, 22.5, -3]) + r @ np.array([0, 9.3, 0.])), rot_matrix('x', 130))]
    return m + [colocar(N + 'incubadora_cristal', P, (0, 12, 0))]


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    im = Image.new('RGBA', (1700, 1560), (70, 80, 74, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    g = puerta_montada(0); pon(g, 0, 0, 760, yaw=0, pitch=4, scale=4.2, centro=(0, 80, 0)); pon(puerta_montada(0.6), 760, 0, 760, yaw=330, pitch=16, scale=3.8, centro=(0, 78, 0))
    i = incubadora_montada(); pon(i, 0, 760, 480, yaw=330, pitch=22, scale=8, centro=(0, 24, 0)); pon(i, 480, 760, 420, yaw=0, pitch=8, scale=8, centro=(0, 24, 0))
    for k, n in enumerate(('limpiadora_fosiles_activa', 'secuenciador_adn_activo', 'comedero_dinos')):
        pon([(N + n, 0, 0)], 900 + k * 260, 760, 260, yaw=325, pitch=24, scale=9.5, centro=(8, 10, 8))
    p = [colocar(N + f'poste_{j}_vivo', (8, 0, 8), (x, 16 * j, 0)) for x in (0, 48) for j in range(5)] + [colocar(N + 'cable_valla_vivo', (8, 0, 8), (x, 16 * j, 0)) for x in (16, 32) for j in range(5)]
    pon(p, 900, 1020, 520, yaw=335, pitch=12, scale=5, centro=(24, 40, 0))
    pon(['voltaje_jurasico:item/rifle_dardos'] and [('voltaje_jurasico:item/rifle_dardos', 0, 0)], 1420, 1020, 270, yaw=60, pitch=16, scale=6, centro=(8, 9, 11)); pon([('voltaje_jurasico:item/huevo_dino', 0, 0)], 1430, 1300, 250, yaw=30, pitch=16, scale=12, centro=(8, 8, 8))
    for k, n in enumerate(('puerta_parque', 'incubadora_dinos')):
        q = Image.open(f'{px.OUT}/textures/item/{n}.png').convert('RGBA'); q = q.resize((192, 192), 0); im.paste(q, (850 + k * 210, 1360), q)
    for k, n in enumerate(('fosil_piedra', 'fosil_pizarra_1', 'fosil_arenisca_2', 'mena_ambar')):
        try:
            pon([(N + n, 0, 0)], 10 + k * 200, 1260, 200, yaw=325, pitch=24, scale=8)
        except Exception as e:
            print(n, repr(e)[:100])
    im.convert('RGB').save(salida)


def icono(m, nombre, yaw, pitch, esc, centro, tam=640, lado=32):
    """Lo que no cabe en un modelo de objeto (la puerta, la incubadora), pintado en pequeño."""
    from render import render
    im = render(m, tam, yaw=yaw, pitch=pitch, scale=esc, centro=centro, bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').point(lambda v: 255 if v > 60 else 0).getbbox()); k = lado / max(im.size); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 120, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (lado, lado)); w.paste(im, ((lado - im.width) // 2, (lado - im.height) // 2)); w.save(f'{px.OUT}/textures/item/{nombre}.png')
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje_jurasico:item/{nombre}'}}, open(f'{px.OUT}/models/item/{nombre}.json', 'w'), indent=2)


def iconos():
    # las llamas son del juego y aquí no están: se pintan con ámbar
    fuego = {'textures': {'a': N + 'jl_ambar', 'c': N + 'jl_rojo'}, 'elements': [pieza((2, -8, 2), (14, 2, 14), '#a', brillo='todo'), pieza((5, 2, 5), (11, 9, 11), '#a', brillo='todo')]}
    from iconos_vehiculos import colocar
    m = [x for x in puerta_montada(0) if 'fuego' not in x[0]] + [colocar(fuego, (8, -8, 8), (x, 147, 0)) for x in (-56, 56)]
    m = [x for x in m if 'antorcha' not in x[0]] + [colocar(N + 'puerta_torre', (8, -8, 8), (x, y, 0)) for x in (-56, 56) for y in (40, 80)]
    icono(m, 'puerta_parque', 0, 4, 4, (0, 80, 0), lado=48)
    icono([x for x in incubadora_montada() if 'cristal' not in x[0]] + [colocar(N + 'incubadora_cristal', (8, -8, 8), (0, 12, 0))], 'incubadora_dinos', 330, 18, 8, (0, 24, 0))


def build():
    texturas(); build_fosiles(); build_limpiadora(); build_secuenciador(); build_incubadora(); build_vallas(); build_comedero(); build_puerta(); build_objetos(); iconos()


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

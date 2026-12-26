"""Texturas y modelos de Voltaje: Espacio 0.7.0: las dos máquinas gigantes, el terraformador y el portal estelar.
    python3 arte_gigantes.py [ver X.png]
"""
import numpy as np

from arte_espacio7 import *

HOJA = ramp('#0f2a10', '#173d17', '#205220', '#2c6b2a', '#3b8736', '#52a546', '#76c25e', '#a5dc86', '#d6f5bf')
TRONCO = ramp('#2a1a0e', '#3d2715', '#53371f', '#6b482a', '#855c37', '#a07448')
JADE = ramp('#032419', '#063d2a', '#0a5c3f', '#0f8058', '#18a874', '#35cf94', '#74eebb', '#c4ffe6')
PIEDRAP = ramp('#121522', '#1a1f31', '#232a42', '#2f3854', '#3d4868', '#4f5b7e', '#667396', '#838fb0', '#a7b1cb', '#d0d6e6')


# ====================================================================== el terraformador
def terra_chapa(tipo):
    t = metal(BLANCO, 7, 7300)
    t.hline(0, 15, 0, R(BLANCO, 10)); t.hline(0, 15, 15, R(BLANCO, 3)); t.vline(0, 0, 15, R(BLANCO, 9)); t.vline(15, 0, 15, R(BLANCO, 4))
    if tipo == 'verde':
        t.rect(0, 5, 15, 9, R(HOJA, 4)); t.hline(0, 15, 5, R(HOJA, 6)); t.hline(0, 15, 9, R(HOJA, 2))
        for x in (2, 8, 14):
            t.px(x, 2, R(STEEL, 9)); t.px(x, 12, R(STEEL, 5))
    elif tipo == 'panel':
        t.border(2, 2, 13, 13, R(BLANCO, 4), R(BLANCO, 10)); t.rect(3, 3, 12, 12, R(BLANCO, 6))
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(STEEL, 8))
        t.hline(5, 10, 6, R(BLANCO, 4)); t.hline(5, 10, 8, R(BLANCO, 4)); t.hline(5, 10, 10, R(BLANCO, 4))
        t.px(5, 5, R(HOJA, 6)); t.px(6, 5, R(HOJA, 6))
    elif tipo == 'rejilla':
        t.rect(1, 1, 14, 14, R(GRAPH, 2))
        for y in range(2, 14, 3):
            t.hline(1, 14, y, R(STEEL, 7)); t.hline(1, 14, y + 1, R(STEEL, 4))
    return t


def terra_ventana(r, burbujas):
    """Un nivel de cristal con líquido que brilla."""
    t = Tex(); t.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 4))
    for y in range(1, 15):
        for x in range(1, 15):
            t.px(x, y, R(r, max(1, min(len(r) - 2, 3 + (y < 4) * 2 - (x in (1, 14)) + (h2(x // 2, y // 2, 7310) > 0.72)))))
    for i in range(burbujas):
        x, y = 2 + int(h2(i, 1, 7311) * 12), 2 + int(h2(i, 2, 7311) * 12); t.px(x, y, R(r, len(r) - 1))
    t.vline(3, 2, 13, R(r, len(r) - 2))
    return t


def terra_pantalla():
    """El mapa: un círculo verde que crece en medio de lo rojo, y dos barras."""
    t = Tex(); t.rect(0, 0, 15, 15, R(GRAPH, 1)); t.border(0, 0, 15, 15, R(STEEL, 6), R(STEEL, 3))
    for y in range(2, 14):
        for x in range(2, 10):
            d = math.hypot(x - 5.5, y - 7.5)
            t.px(x, y, R(HOJA, 6 if d < 1.4 else 5) if d < 2.9 else R(HOJA, 8) if d < 3.7 else R(OXI, 3 + (h2(x, y, 7320) > 0.6)))
    for x, r, n in ((11, CYAN, 8), (13, HOJA, 6)):
        t.vline(x, 2, 13, R(GRAPH, 3)); t.vline(x, 13 - n, 13, R(r, len(r) - 3))
    return t


def hojas(seed):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HOJA, 2 + int(h2(x // 2, y // 2, seed) * 3) + (h2(x, y, seed + 1) > 0.7) * 2 - (h2(x, y, seed + 2) > 0.85)))
    return t


def oct_y(r, y0, y1, tex, **k):
    """Un tambor de ocho lados de pie, con el eje en el centro."""
    w = r * math.tan(math.pi / 8) + 0.02; E = []
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for f, t in (((-r, y0, -w), (r, y1, w)), ((-w, y0, -r), (w, y1, r))):
            E.append(bv(f, t, tex, rot=rot, **k))
    return E


def aro_y(r, y0, y1, grueso, tex, **k):
    """Un aro de ocho lados tumbado."""
    s = r * math.tan(math.pi / 8) + 0.05; E = []
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for f, t in (((-s, y0, r - grueso), (s, y1, r)), ((-s, y0, -r), (s, y1, -r + grueso)), ((r - grueso, y0, -s), (r, y1, s)), ((-r, y0, -s), (-r + grueso, y1, s))):
            E.append(bv(f, t, tex, rot=rot, **k))
    return E


def build_terraformador():
    for n in ('lisa', 'verde', 'panel', 'rejilla'):
        save(terra_chapa(n), 'terra_' + n)
    save(terra_ventana(JADE, 7), 'terra_ventana'); save(terra_ventana(CYAN, 5), 'terra_agua'); save(terra_pantalla(), 'terra_pantalla'); save(hojas(7330), 'terra_hojas')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(TRONCO, 2 + (h2(x, y // 5, 7331) > 0.5) + (x % 4 == 0)))
    save(t, 'terra_tronco')
    M = dict(MAT, lisa='terra_lisa', verde='terra_verde', panel='terra_panel', rej='terra_rejilla', vent='terra_ventana', agua='terra_agua', pant='terra_pantalla', hoja='terra_hojas', tronco='terra_tronco',
             nar='naranja', particle='terra_lisa')
    ent = dict(uv=[0, 0, 16, 16])
    # ------------------------------------------------ la base, de 0 a 34
    E = []; a = E.append
    a(bv((-23.6, 0, -23.6), (23.6, 4, 23.6), '#osc', up='#graf')); a(bv((-22, 4, -22), (22, 7, 22), '#acero'))
    for s in (-1, 1):
        a(bv((s * 23 - 1, 0, -24), (s * 23 + 1, 5, 24), '#acero')); a(bv((-24, 0, s * 23 - 1), (24, 5, s * 23 + 1), '#acero'))
        for z in (-1, 1):       # cuatro depósitos en las esquinas: dos de agua y dos de plantas
            cx, cz = s * 16, z * 16
            for g in (0, 45):
                for k0, k1 in ((6.4, 2.65), (2.65, 6.4)):
                    q = ('y', g, (cx, 0, cz)) if g else None
                    a(bv((cx - k0, 7, cz - k1), (cx + k0, 30, cz + k1), '#lisa', rot=q)); a(bv((cx - k0 - 0.5, 9, cz - k1 - 0.2), (cx + k0 + 0.5, 11, cz + k1 + 0.2), '#acero', rot=q))
                    a(bv((cx - k0 - 0.5, 26, cz - k1 - 0.2), (cx + k0 + 0.5, 28, cz + k1 + 0.2), '#verde', rot=q)); a(bv((cx - k0 + 1.6, 30, cz - k1 * 0.7), (cx + k0 - 1.6, 32, cz + k1 * 0.7), '#osc', rot=q))
            tx = '#vent' if s * z > 0 else '#agua'
            a(bv((cx - 2, 12.5, cz + z * 6.3 - 0.4), (cx + 2, 24.5, cz + z * 6.3 + 0.4), tx, brillo='todo')); a(bv((cx + s * 6.3 - 0.4, 12.5, cz - 2), (cx + s * 6.3 + 0.4, 24.5, cz + 2), tx, brillo='todo'))
            a(bv((cx - 1, 31.5, cz - 1), (cx + 1, 36, cz + 1), '#cobre')); a(bv((min(cx, cx - s * 6), 34, cz - 1), (max(cx, cx - s * 6), 36, cz + 1), '#cobre'))
    # el tambor del centro y sus cuatro caras
    E += oct_y(15, 7, 28, '#panel'); E += oct_y(15.6, 7, 9.5, '#acero'); E += oct_y(15.6, 25, 28, '#verde'); E += oct_y(13, 28, 34, '#osc')
    for s in (-1, 1):
        a(bv((s * 15.4 - 0.5, 11, -5), (s * 15.4 + 0.5, 23, 5), '#rej')); a(bv((s * 16 - 3.4, 7, -7), (s * 16 + 3.4, 10, 7), '#osc'))
    a(bv((-5, 11, -16), (5, 23, -14.8), '#rej'))
    # la consola, delante: inclinada, con el mapa
    a(bv((-8, 4, 15), (8, 15, 22), '#lisa')); a(bv((-8.6, 4, 21), (8.6, 6, 23), '#nar')); a(bv((-7, 14.6, 14.6), (7, 23.6, 16.4), '#osc')); a(bv((-6, 15.4, 16.2), (6, 22.8, 16.8), '#osc', south=fc('#pant', glow=True, **ent)))
    for i, tx in enumerate(('#roja', '#ambar', '#turq', '#cian', '#turq')):
        a(bv((-6 + i * 2.6, 15, 18), (-4.6 + i * 2.6, 15.6, 19.4), tx, brillo='todo'))
    modelo('terraformador_base', M, E)
    # ------------------------------------------------ el tubo de cristal, de 32 a 72 (aquí, de 0 a 40)
    E = oct_y(13.6, 0, 3, '#acero') + oct_y(12.6, 3, 5, '#verde') + oct_y(12.6, 35, 37, '#verde') + oct_y(13.6, 37, 40, '#acero'); a = E.append
    E += oct_y(10, 5, 6, '#graf')
    for g in (0, 45):
        for s in (-1, 1):
            q = ('y', g, (0, 0, 0)) if g else None
            a(bv((s * 11.4 - 0.8, 5, -0.8), (s * 11.4 + 0.8, 35, 0.8), '#acero', rot=q)); a(bv((-0.8, 5, s * 11.4 - 0.8), (0.8, 35, s * 11.4 + 0.8), '#acero', rot=q))
    # cuatro costillas que abrazan el tubo por fuera, con tuberías
    for s in (-1, 1):
        for z in (-1, 1):
            cx, cz = s * 13.6, z * 13.6
            a(bv((cx - 2, 0, cz - 2), (cx + 2, 40, cz + 2), '#lisa')); a(bv((cx - 2.4, 6, cz - 2.4), (cx + 2.4, 8, cz + 2.4), '#nar')); a(bv((cx - 2.4, 32, cz - 2.4), (cx + 2.4, 34, cz + 2.4), '#nar'))
            a(bv((cx + s * 2 - 0.4, 10, cz - 0.6), (cx + s * 2 + 0.4, 30, cz + 0.6), '#turq', brillo='todo')); a(bv((cx - 0.6, 10, cz + z * 2 - 0.4), (cx + 0.6, 30, cz + z * 2 + 0.4), '#turq', brillo='todo'))
    modelo('terraformador_cuerpo', M, E)
    modelo('terraformador_cristal', dict(cristal='cohete_cristal', particle='cohete_cristal'), oct_y(11, 5, 35, '#cristal', sin=('up', 'down')), rt='minecraft:translucent')
    # lo que crece dentro: un árbol en su terrón (se dibuja más grande según va)
    E = [bv((-7, 0, -7), (7, 2, 7), '#tronco', up='#hoja'), bv((-1.6, 2, -1.6), (1.6, 14, 1.6), '#tronco'), bv((-3.4, 9, -1), (0, 10.4, 1), '#tronco')]
    for f, t in (((-6.5, 12, -6.5), (6.5, 18, 6.5)), ((-5, 18, -5), (5, 22, 5)), ((-2.6, 22, -2.6), (2.6, 24.6, 2.6)), ((-7.4, 13.4, -3.6), (-4, 16.8, 3.6)), ((-6.4, 9.6, -2.2), (-2.6, 12.6, 2.2)), ((2, 14, -7.4), (6, 17.6, -3))):
        E.append(bv(f, t, '#hoja'))
    modelo('terraformador_arbol', M, E)
    # el anillo que gira alrededor: aquí, a la altura 0
    E = aro_y(19.6, -1.6, 1.6, 2.2, '#lisa') + aro_y(20, -0.7, 0.7, 0.8, '#turq', brillo='todo'); a = E.append
    for g in (0, 45):
        for s in (-1, 1):
            q = ('y', g, (0, 0, 0)) if g else None
            a(bv((s * 19 - 1.8, -2.6, -2.6), (s * 19 + 1.8, 2.6, 2.6), '#osc', rot=q)); a(bv((s * 20.6 - 0.6, -1.4, -1.4), (s * 20.6 + 0.6, 1.4, 1.4), '#turq', rot=q, brillo='todo'))
            a(bv((-2.6, -2.6, s * 19 - 1.8), (2.6, 2.6, s * 19 + 1.8), '#osc', rot=q)); a(bv((-1.4, -1.4, s * 20.6 - 0.6), (1.4, 1.4, s * 20.6 + 0.6), '#turq', rot=q, brillo='todo'))
    modelo('terraformador_anillo', M, E)
    # ------------------------------------------------ la copa, de 72 a 112 (aquí, de 0 a 40)
    E = []
    for i, r in enumerate((11, 12.4, 14, 15.8, 17.8, 20)):
        E += aro_y(r, i * 4.4, i * 4.4 + 4.6, 3.2, ('#lisa', '#panel')[i % 2]) if i else oct_y(r, 0, 4.6, '#osc')
        E += aro_y(r + 0.5, i * 4.4 + 3.6, i * 4.4 + 4.6, 1, '#turq' if i % 2 else '#acero', **(dict(brillo='todo') if i % 2 else {}))
    E += aro_y(22.4, 26, 31, 3.4, '#verde') + aro_y(23, 30.4, 32.4, 2.6, '#acero') + aro_y(23, 25, 26.4, 2.6, '#nar'); a = E.append
    E += oct_y(4, 4.6, 27, '#graf') + oct_y(14, 5, 6, '#osc')
    for g in (0, 45):
        for s in (-1, 1):
            q = ('y', g, (0, 0, 0)) if g else None
            a(bv((s * 21.4 - 1.4, 32.4, -1.4), (s * 21.4 + 1.4, 37, 1.4), '#lisa', rot=q)); a(bv((s * 21.4 - 0.9, 37, -0.9), (s * 21.4 + 0.9, 38.2, 0.9), '#turq', rot=q, brillo='todo'))
            a(bv((-1.4, 32.4, s * 21.4 - 1.4), (1.4, 37, s * 21.4 + 1.4), '#lisa', rot=q)); a(bv((-0.9, 37, s * 21.4 - 0.9), (0.9, 38.2, s * 21.4 + 0.9), '#turq', rot=q, brillo='todo'))
    modelo('terraformador_copa', M, E)
    # la hélice de dentro de la copa
    E = oct_y(4.6, -1.6, 2.4, '#nar') + oct_y(2.6, 2.4, 4, '#acero')
    for g in (0, 45):
        q = ('y', g, (0, 0, 0)) if g else None
        E += [bv((-17.6, 0, -2.2), (17.6, 0.9, 2.2), '#acero', rot=q), bv((-2.2, 0.05, -17.6), (2.2, 0.95, 17.6), '#acero', rot=q)]
    modelo('terraformador_helice', M, E)
    modelo('terraformador', M, [pieza((0, 0, 0), (16, 16, 16), '#lisa')])      # de aquí salen las partículas al romperlo
    json.dump({'variants': {'': {'model': 'voltaje_espacio:block/terraformador'}}}, open(f'{px.OUT}/blockstates/terraformador.json', 'w'), indent=2)
    json.dump({'variants': {'': {'model': 'voltaje_espacio:block/terraformador'}}}, open(f'{px.OUT}/blockstates/pieza_gigante.json', 'w'), indent=2)


# ====================================================================== el portal estelar
GLIFOS = [  # nueve dibujos de 4x5
    ('.##.', '#..#', '.##.', '.#..', '###.'), ('#..#', '.##.', '..#.', '.#..', '#..#'), ('####', '...#', '.##.', '#...', '####'),
    ('.#..', '#.#.', '..#.', '.#.#', '..#.'), ('#.#.', '#.##', '###.', '..#.', '.##.'), ('..##', '.#..', '####', '..#.', '##..'),
    ('#...', '##.#', '#.##', '...#', '..##'), ('.##.', '.#..', '#..#', '..#.', '.##.'), ('#.##', '..#.', '.#..', '#..#', '###.')]


def portal_chapa(tipo):
    t = metal(PIEDRAP, 4, 7400)
    t.hline(0, 15, 0, R(PIEDRAP, 8)); t.hline(0, 15, 15, R(PIEDRAP, 1)); t.vline(0, 0, 15, R(PIEDRAP, 6)); t.vline(15, 0, 15, R(PIEDRAP, 2))
    if tipo == 'panel':
        t.border(2, 3, 13, 12, R(PIEDRAP, 1), R(PIEDRAP, 7)); t.rect(3, 4, 12, 11, R(PIEDRAP, 3))
        for x in (4, 7, 10):
            t.vline(x, 5, 10, R(PIEDRAP, 1)); t.vline(x + 1, 5, 10, R(PIEDRAP, 5))
        for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
            t.px(x, y, R(STEEL, 9))
    elif tipo == 'anillo':
        t.rect(0, 0, 15, 15, R(PIEDRAP, 1)); t.hline(0, 15, 0, R(STEEL, 7)); t.hline(0, 15, 15, R(STEEL, 5)); t.vline(0, 1, 14, R(STEEL, 6)); t.vline(15, 1, 14, R(PIEDRAP, 0))
    elif tipo == 'suelo':
        t.rect(1, 1, 14, 14, R(PIEDRAP, 2))
        for y in range(1, 15):
            for x in range(1, 15):
                if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                    t.px(x, y, R(PIEDRAP, 5))
    return t


def portal_glifos():
    """Tres filas de tres dibujos, que brillan."""
    t = Tex()
    for k, g in enumerate(GLIFOS):
        for y, fila in enumerate(g):
            for x, c in enumerate(fila):
                if c == '#':
                    t.px(1 + (k % 3) * 5 + x, (k // 3) * 5 + y, R(JADE, 6 if y < 3 else 5))
    return t


def ola():
    """El agua de dentro del portal: se repite por los cuatro lados."""
    n = 128; y, x = np.mgrid[0:n, 0:n] / n * 2 * np.pi
    v = np.zeros((n, n))
    for a, b, f, k in ((1, 2, 0.3, 1.0), (2, -1, 1.7, 1.0), (3, 1, 4.1, 0.7), (-1, 3, 2.2, 0.7), (4, -3, 0.9, 0.45), (2, 5, 5.2, 0.4)):
        v += k * np.sin(a * x + b * y + f + 1.1 * np.sin(x * b - y + f) + 0.8 * np.cos(y * a + f * 2))
    v = 1 - np.abs(v) / np.abs(v).max()          # las crestas, finas y claras
    luz = np.clip(0.34 + 0.2 * v + 0.62 * v ** 7, 0, 1)
    c = np.stack([luz * 255] * 3 + [np.full((n, n), 255.0)], -1).astype(np.uint8)
    Image.fromarray(c, 'RGBA').save(f'{px.OUT}/textures/luz/portal.png')


def build_portal():
    for n in ('lisa', 'panel', 'anillo', 'suelo'):
        save(portal_chapa(n), 'portal_' + n)
    save(portal_glifos(), 'portal_glifos'); ola()
    M = dict(MAT, lisa='portal_lisa', panel='portal_panel', aro='portal_anillo', suelo='portal_suelo', glifo='portal_glifos', nar='naranja', particle='portal_lisa')
    # todo lo del aro se hace con trozos de 20 grados puestos arriba del todo: aquí, la altura 0 es a 36 píxeles del centro
    E = [bv((-9.75, 14.5, -5), (9.75, 19, 5), '#lisa'), bv((-9.05, 11, -4.4), (9.05, 14.5, 4.4), '#panel'), bv((-9.3, 13.6, -4.8), (9.3, 14.5, 4.8), '#acero'),
         bv((-7.6, 4.4, -4.5), (7.6, 6.1, 4.5), '#acero'), bv((-7.35, 5.0, -4.7), (7.35, 5.5, 4.7), '#turq', brillo='todo'),
         bv((-3.4, 18.6, -5.6), (3.4, 20, 5.6), '#osc'), bv((-1, 19.8, -3), (1, 20.6, 3), '#acero')]
    modelo('portal_aro', M, E)
    for k in range(3):
        cara = dict(uv=[0, k * 5, 16, k * 5 + 5])
        E = [bv((-8.35, 6.1, -3.3), (8.35, 11, 3.3), '#aro')]
        for z in (-1, 1):
            f, t = (-7, 6.6, min(z * 3.36, z * 3.42)), (7, 10.6, max(z * 3.36, z * 3.42))
            lado = 'south' if z > 0 else 'north'
            E.append(bv(f, t, '#glifo', sin=tuple(c for c in ('up', 'down', 'east', 'west', 'north', 'south') if c != lado), **{lado: fc('#glifo', glow=True, **cara)}))
        modelo(f'portal_anillo_{k}', M, E)
    # un cierre: una cuña que muerde el anillo, con su cristal
    E = [bv((-6, 19, -6.4), (6, 23, 6.4), '#lisa'), bv((-5, 15, -6.6), (5, 19, 6.6), '#osc'), bv((-3.8, 11, -6.4), (3.8, 15, 6.4), '#osc'), bv((-2.4, 7.4, -6), (2.4, 11, 6), '#lisa'),
         bv((-6.6, 21.6, -6.8), (6.6, 23.6, 6.8), '#acero')]
    for g in (-22.5, 22.5):
        E += [bv((-0.9 + (3.4 if g < 0 else -3.4), 9.4, -6.9), (0.9 + (3.4 if g < 0 else -3.4), 20.6, 6.9), '#acero', rot=('z', g, (0, 9, 0)))]
    E += [bv((-2.4, 15.5, -7.1), (2.4, 19.6, 7.1), '#nar'), bv((-1.5, 12, -7.05), (1.5, 15.5, 7.05), '#nar')]
    modelo('portal_cierre', M, E)
    modelo('portal_cierre_luz', M, [bv((-2.6, 15.3, -7.4), (2.6, 19.8, 7.4), '#ambar', brillo='todo'), bv((-1.7, 11.6, -7.35), (1.7, 15.3, 7.35), '#ambar', brillo='todo'), bv((-0.8, 13, -7.6), (0.8, 18.6, 7.6), '#blanco', brillo='todo')])
    # la peana, con un escalón a cada lado
    E = [bv((-24, 0, -8), (24, 15, 8), '#panel', up='#suelo'), bv((-23.9, 14.6, -7.4), (23.9, 16, 7.4), '#lisa', up='#suelo')]; a = E.append
    for z in (-1, 1):
        a(bv((-24, 0, min(z * 8, z * 24)), (24, 7, max(z * 8, z * 24)), '#panel')); a(bv((-23.4, 6.6, min(z * 8, z * 23)), (23.4, 8, max(z * 8, z * 23)), '#suelo'))
        a(bv((-24, 5.6, min(z * 22.6, z * 24)), (24, 8, max(z * 22.6, z * 24)), '#nar')); a(bv((-22, 2.6, min(z * 23.6, z * 24)), (22, 3.8, max(z * 23.6, z * 24)), '#turq', brillo='todo'))
        a(bv((-22, 11, min(z * 7.8, z * 8.3)), (22, 12.2, max(z * 7.8, z * 8.3)), '#turq', brillo='todo'))
        for s in (-1, 1):
            a(bv((min(s * 22, s * 24), 0, min(z * 8, z * 24)), (max(s * 22, s * 24), 8.6, max(z * 8, z * 24)), '#acero'))
    modelo('portal_base', M, E)
    # el pie que aguanta el aro por la derecha (el otro es el mismo, girado): su centro está a 32 píxeles del medio
    E = [bv((-8, 0, -10), (8, 6, 10), '#panel'), bv((-8, 6, -8), (6, 11, 8), '#lisa'), bv((-8, 5, -10.4), (8.4, 7, 10.4), '#acero'), bv((7.6, 0, -9), (12, 14, 9), '#lisa'), bv((8, 13, -7), (13, 24, 7), '#panel'),
         bv((7.4, 12.4, -9.4), (13.4, 14.4, 9.4), '#acero'), bv((8.4, 22.6, -7.4), (13.4, 24.4, 7.4), '#nar')]
    for z in (-1, 1):
        E.append(bv((8.8, 3, min(z * 8.8, z * 9.3)), (10.8, 11, max(z * 8.8, z * 9.3)), '#turq', brillo='todo'))
    modelo('portal_pie', M, E)
    modelo('portal_estelar', M, [pieza((0, 0, 0), (16, 16, 16), '#lisa')])
    json.dump({'variants': {'': {'model': 'voltaje_espacio:block/portal_estelar'}}}, open(f'{px.OUT}/blockstates/portal_estelar.json', 'w'), indent=2)


def portal_montado(luz=True):
    from iconos_vehiculos import colocar, rot_matrix
    D = 'voltaje_espacio:block/portal_'; c = (8, -44, 8); s = (8, -8, 8); m = (0, 56, 0)
    r = [colocar(D + 'base', s, (0, 0, 0)), colocar(D + 'pie', s, (32, 0, 0)), colocar(D + 'pie', s, (-32, 0, 0), rot_matrix('y', 180))]
    for i in range(18):
        r += [colocar(D + 'aro', c, m, rot_matrix('z', 20 * i)), colocar(D + f'anillo_{i % 3}', c, m, rot_matrix('z', 20 * i + 10))]
    for i in range(9):
        r += [colocar(D + 'cierre', c, m, rot_matrix('z', 40 * i))] + ([colocar(D + 'cierre_luz', c, m, rot_matrix('z', 40 * i))] if luz else [])
    return r


def torre_montada(arbol=1.0):
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/terraformador_'; c = (8, -8, 8)
    return [colocar(D + 'base', c, (0, 0, 0)), colocar(D + 'cuerpo', c, (0, 32, 0)), colocar(D + 'arbol', c, (0, 38, 0)), colocar(D + 'anillo', c, (0, 44, 0)), colocar(D + 'anillo', c, (0, 60, 0)),
            colocar(D + 'copa', c, (0, 72, 0)), colocar(D + 'helice', c, (0, 96, 0)), colocar(D + 'cristal', c, (0, 32, 0))]


def ver(salida):
    from render import render
    im = Image.new('RGBA', (1700, 1000), (40, 44, 52, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    t = torre_montada()
    pon(t, 0, 0, 980, yaw=325, pitch=18, scale=6.6, centro=(0, 54, 0)); pon(t, 760, 0, 940, yaw=20, pitch=40, scale=6, centro=(0, 60, 0))
    im.save(salida)
    im = Image.new('RGBA', (1700, 850), (40, 44, 52, 255))
    p = portal_montado(); pon(p, 0, 0, 850, yaw=0, pitch=4, scale=6.6, centro=(0, 57, 0)); pon(p, 850, 0, 850, yaw=325, pitch=18, scale=6.2, centro=(0, 56, 0))
    im.save(salida.replace('.png', '_portal.png'))


if __name__ == '__main__':
    import sys
    build_terraformador(); icono_de(torre_montada(), 'terraformador', 325, 20, 5.4, (0, 54, 0))
    build_portal(); icono_de(portal_montado(), 'portal_estelar', 335, 14, 5, (0, 57, 0))
    if len(sys.argv) > 2:
        ver(sys.argv[2])

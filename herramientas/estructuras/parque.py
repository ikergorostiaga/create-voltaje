"""El parque abandonado y el yacimiento (Voltaje: Jurásico): escribe las estructuras (.nbt). Lo que las pone en el mundo está en datos_jurasico.py.
    python3 herramientas/estructuras/parque.py
El sur (+z) es la entrada. Los postes tienden sus cables solos en cuanto el sitio se carga.
"""
import math
import os

import marte
from marte import Estructura, azar

marte.MOD = 'voltaje_jurasico'
marte.DATA = os.path.abspath(os.path.join(marte.AQUI, '..', '..', 'jurasico', 'src', 'main', 'resources', 'data'))
mio = lambda n: 'voltaje_jurasico:' + n
ESP = dict(waterlogged=False)


class Parque(Estructura):
    def caja(self, x0, y0, z0, x1, y1, z1, f, *a, **k):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    n = f(x, y, z) if callable(f) else f
                    if n:
                        self.pon(x, y, z, n, *a, **k)

    def poste(self, x, y, z):
        for i in range(5):
            self.pon(x, y + i, z, mio('poste_contencion'), {'id': mio('poste_contencion')} if i == 0 else None, parte=i, viva=False)

    def dino(self, especie, x, y, z, giro=0.0, **mas):
        self.ser(especie, x + 0.5, y, z + 0.5, giro, Crecido=('int', 100), Saciado=('int', 40), Tono=('int', int(azar(x, z, 7) * 2.99)), **mas)

    def hojas(self, cx, cy, cz, r, tipo='jungle_leaves', alto=0.8):
        for x in range(cx - r, cx + r + 1):
            for y in range(cy - r, cy + r + 1):
                for z in range(cz - r, cz + r + 1):
                    if math.hypot(x - cx, (y - cy) / alto, z - cz) < r + azar(x, y, z, 3) * 0.7 - 0.2 and self.dentro(x, y, z) and self.es(x, y, z) in (None, 'minecraft:air'):
                        self.pon(x, y, z, tipo, None, distance=7, persistent=True, **ESP)

    def dentro(self, x, y, z):
        return all(0 <= a < t for a, t in zip((x, y, z), self.tam))

    def palmera(self, x, y, z, alto, ancho=3):
        for i in range(alto):
            self.pon(x, y + i, z, 'jungle_log', None, axis='y')
        self.hojas(x, y + alto, z, ancho)

    def hueso(self, a, b, eje=None):
        """Una fila de bloques de hueso de un punto a otro."""
        n = max(1, max(abs(q - p) for p, q in zip(a, b)))
        e = eje or 'xyz'[max(range(3), key=lambda i: abs(b[i] - a[i]))]
        for i in range(n + 1):
            self.pon(*(round(p + (q - p) * i / n) for p, q in zip(a, b)), 'bone_block', None, axis=e)


def suelo(x, z):
    k = azar(x, z, 61)
    return 'grass_block' if k < 0.62 else 'podzol' if k < 0.74 else 'moss_block' if k < 0.86 else 'coarse_dirt'


def parque():
    e = Parque('parque_abandonado', 44, 20, 48); pon, G = e.pon, 1
    en_camino = lambda x, z: 19 <= x <= 24 and z >= 21 or 10 <= x <= 24 and 20 <= z <= 24
    for x in range(44):
        for z in range(48):
            pon(x, 0, z, 'dirt'); c = en_camino(x, z)
            s = ('gravel', 'coarse_dirt', 'cracked_stone_bricks', 'gravel')[int(azar(x, z, 62) * 3.99)] if c and azar(x, z, 63) < 0.9 else suelo(x, z)
            pon(x, G, z, s, None, **(dict(snowy=False) if s in ('grass_block', 'podzol') else {}))
            for y in range(G + 1, 20):
                pon(x, y, z, 'air')
            k = azar(x, z, 64)
            if s in ('grass_block', 'podzol', 'moss_block') and not c:
                if k < 0.3:
                    pon(x, G + 1, z, 'short_grass' if k < 0.2 else 'fern')
                elif k < 0.38:
                    for i, m in enumerate(('lower', 'upper')):
                        pon(x, G + 1 + i, z, 'large_fern' if k < 0.35 else 'tall_grass', None, half=m)
    # ---------------------------------------------------------------- la entrada: la puerta y la valla del sur
    pon(18, G + 1, 44, mio('puerta_parque'), {'id': mio('puerta_parque'), 'Nombre': 'PARQUE JURÁSICO', 'Avance': ('int', 0), 'Abriendo': ('byte', 0)}, facing='south')
    for y in range(G + 1, G + 10):
        for x in range(18, 26):
            if (x, y) != (18, G + 1):
                pon(x, y, 44, 'air')
    for x in (1, 9, 16, 27, 34, 42):
        e.poste(x, G + 1, 44)
    for x, z in ((1, 36), (1, 28), (42, 36), (42, 28)):
        e.poste(x, G + 1, z)
    # un tramo reventado: el escombro no deja tender el cable
    for x, z, n in ((36, 44, 'cobblestone'), (37, 44, 'mossy_cobblestone'), (38, 45, 'cobblestone'), (38, 44, 'chain')):
        pon(x, G + 1, z, n, None, **(dict(axis='x', **ESP) if n == 'chain' else {}))
    # ---------------------------------------------------------------- el coche de la visita, volcado en el camino
    AM, VE, NE, CR = 'yellow_concrete', 'green_concrete', 'black_concrete', 'black_stained_glass'
    e.caja(19, G + 1, 32, 21, G + 3, 37, lambda x, y, z: {19: NE if z in (33, 36) and y != G + 2 else 'iron_block' if y == G + 2 else 'gray_concrete', 20: VE if (z + y) % 3 == 0 else AM, 21: CR if 33 <= z <= 35 else AM}[x])
    pon(22, G + 1, 34, 'gray_concrete_powder'); pon(20, G + 1, 38, 'redstone_lamp', None, lit=False); pon(20, G + 3, 38, 'redstone_lamp', None, lit=False)
    e.barril(22, G + 1, 36, 'coche', 'south'); pon(18, G + 1, 31, 'skeleton_skull', {'id': 'minecraft:skull'}, rotation=5, powered=False)
    # ---------------------------------------------------------------- el centro de visitantes, con el esqueleto en medio
    x0, z0, x1, z1 = 3, 4, 19, 19; HO = lambda x, y, z: ('light_gray_concrete', 'stone_bricks', 'cracked_stone_bricks', 'mossy_stone_bricks', 'light_gray_concrete')[int(azar(x, y, z, 65) * 4.99)]
    e.caja(x0, G, z0, x1, G, z1, lambda x, y, z: 'polished_andesite' if (x + z) % 2 else 'smooth_stone'); e.caja(x0, 0, z0, x1, 0, z1, 'stone_bricks')
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            canto = x in (x0, x1) or z in (z0, z1)
            for y in range(G + 1, G + 10):
                pon(x, y, z, 'air')
                if not canto:
                    continue
                pilar = (x - x0) % 4 == 0 and z in (z0, z1) or (z - z0) % 5 == 0 and x in (x0, x1)
                puerta = z == z1 and 9 <= x <= 13 and y < G + 6
                roto = math.dist((x, y * 1.3, z), (x1, 8, 10)) < 4 + azar(x, y, z, 66)      # por aquí salió algo grande
                if puerta or roto:
                    continue
                vidrio = not pilar and G + 2 <= y <= G + 6
                if vidrio and azar(x, y, z, 67) < 0.35:
                    continue
                pon(x, y, z, 'stripped_jungle_log' if pilar else 'green_stained_glass' if vidrio else HO(x, y, z), None, **(dict(axis='y') if pilar else {}))
    # el tejado de paja, a cuatro aguas y con un agujero
    for i in range(9):
        for x in range(x0 - 1 + i, x1 + 2 - i):
            for z in range(z0 - 1 + i, z1 + 2 - i):
                borde = x in (x0 - 1 + i, x1 + 1 - i) or z in (z0 - 1 + i, z1 + 1 - i); y = G + 10 + i
                if y < 20 and borde and math.dist((x, z), (7, 8)) > 2.4 + azar(x, i, z, 68) * 1.6 and e.dentro(x, y, z):
                    pon(x, y, z, 'hay_block', None, axis='x' if z in (z0 - 1 + i, z1 + 1 - i) else 'z')
    for x, z in ((6, 7), (7, 8), (8, 7), (7, 9), (6, 9)):
        pon(x, G + 1, z, 'hay_block', None, axis='x')
    # el tiranosaurio de hueso: mira a la puerta (sur)
    P = 11; e.caja(9, G + 1, 7, 13, G + 1, 14, lambda x, y, z: 'polished_deepslate' if x in (9, 13) or z in (7, 14) else 'deepslate_tiles')
    for s in (-1, 1):
        e.hueso((P + s, G + 2, 10), (P + s, G + 4, 10), 'y'); e.pon(P + s, G + 2, 11, 'bone_block', None, axis='z')
    e.hueso((P, G + 5, 6), (P, G + 5, 11), 'z'); pon(P, G + 4, 5, 'bone_block', None, axis='z')
    e.hueso((P, G + 6, 12), (P, G + 7, 13), 'z')
    for z in (10, 11):
        for s in (-1, 1):
            pon(P + s, G + 5, z, 'bone_block', None, axis='y')
    e.caja(P - 1, G + 7, 14, P + 1, G + 8, 15, 'bone_block', None, axis='z'); e.caja(P, G + 7, 16, P, G + 7, 17, 'bone_block', None, axis='z'); pon(P, G + 6, 16, 'bone_block', None, axis='z')
    for s in (-1, 1):
        pon(P + s, G + 8, 15, 'black_concrete')
    pon(P, G + 9, 11, 'chain', None, axis='y', **ESP); pon(P, G + 8, 11, 'chain', None, axis='y', **ESP)
    for x in (6, 16):
        for y in (G + 9, G + 8):
            pon(x, y, 12, 'chain', None, axis='y', **ESP)
        pon(x, G + 7, 12, 'lantern', None, hanging=True, **ESP)
    # el laboratorio, al fondo: las máquinas sin corriente y los cascarones
    pon(6, G + 1, 6, 'air')
    pon(16, G + 1, 7, mio('incubadora_dinos'), {'id': mio('incubadora_dinos')}, facing='south', activa=False)
    for x in range(15, 18):
        for z in range(6, 9):
            for y in range(G + 1, G + 4):
                if (x, y, z) != (16, G + 1, 7):
                    pon(x, y, z, 'air')
    pon(4, G + 1, 12, mio('secuenciador_adn'), {'id': mio('secuenciador_adn')}, facing='east', activa=False); pon(4, G + 1, 14, mio('limpiadora_fosiles'), {'id': mio('limpiadora_fosiles')}, facing='east', activa=False)
    e.barril(4, G + 1, 10, 'laboratorio', 'east'); e.barril(4, G + 1, 16, 'laboratorio', 'east'); pon(4, G + 1, 17, 'brewing_stand', {'id': 'minecraft:brewing_stand'}, has_bottle_0=True, has_bottle_1=False, has_bottle_2=True)
    for x, z in ((14, 10), (17, 11), (6, 11), (15, 13), (8, 17)):
        if e.es(x, G + 1, z) == 'minecraft:air':
            pon(x, G + 1, z, 'turtle_egg' if x % 2 else 'candle', None, **(dict(eggs=2, hatch=2) if x % 2 else dict(candles=1, lit=False, **ESP)))
    e.barril(18, G + 1, 17, 'coche', 'west')
    for x in (4, 18):
        pon(x, G + 1, 18, 'potted_fern')
    # ---------------------------------------------------------------- el recinto del tiranosaurio, al este
    for x, z in ((25, 4), (33, 4), (41, 4), (25, 12), (25, 20), (33, 20), (41, 20), (41, 12)):
        e.poste(x, G + 1, z)
    # por aquí salió: delante del agujero del centro
    for x, z, n in ((25, 15, 'mossy_cobblestone'), (25, 16, 'cobblestone'), (24, 16, 'chain')):
        pon(x, G + 1, z, n, None, **(dict(axis='z', **ESP) if n == 'chain' else {}))
    e.palmera(28, G + 1, 7, 8); e.palmera(38, G + 1, 17, 9); e.palmera(37, G + 1, 7, 7); e.hojas(30, G + 1, 17, 2)
    pon(35, G + 1, 12, mio('comedero_dinos'), {'id': mio('comedero_dinos')}, facing='west')
    for x, z in ((36, 10), (34, 14), (31, 11)):
        pon(x, G + 1, z, 'bone_block', None, axis='x' if x % 2 else 'z')
    pon(33, G + 1, 13, 'skeleton_skull', {'id': 'minecraft:skull'}, rotation=11, powered=False)
    for x in range(29, 33):
        for z in range(8, 11):
            if math.dist((x, z), (30.5, 9)) < 1.9:
                pon(x, G, z, 'water', None, level=0); pon(x, G + 1, z, 'air'); pon(x, G + 2, z, 'air')
    e.dino('trex', 33, G + 1, 10, 90.0)
    # ---------------------------------------------------------------- el foso de los raptores, al oeste: muros bajos con reja y un hueco
    a, b, c, d = 3, 27, 14, 39
    for x in range(a, c + 1):
        for z in range(b, d + 1):
            canto = x in (a, c) or z in (b, d)
            if canto:
                hueco = x == c and 32 <= z <= 34
                for y in range(G + 1, G + 6):
                    if not (hueco and y < G + 4):
                        pon(x, y, z, HO(x, y, z) if y < G + 4 else 'iron_bars', None, **({} if y < G + 4 else dict(north=x in (a, c), south=x in (a, c), east=z in (b, d), west=z in (b, d), **ESP)))
            else:
                k = azar(x, z, 69)
                if k < 0.55 and e.es(x, G, z) in ('minecraft:grass_block', 'minecraft:podzol', 'minecraft:moss_block'):
                    for i, m in enumerate(('lower', 'upper')):
                        pon(x, G + 1 + i, z, 'tall_grass', None, half=m)
    pon(16, G + 1, 33, 'iron_bars', None, north=False, south=False, east=True, west=True, **ESP); pon(16, G + 1, 31, 'cobblestone')
    for x, z in ((6, 31), (10, 36)):
        for y in (G + 1, G + 2):
            pon(x, y, z, 'air')
    e.dino('raptor', 6, G + 1, 31, -90.0); e.dino('raptor', 10, G + 1, 36, -60.0)
    # ---------------------------------------------------------------- la torre del guarda, con el rifle
    tx, tz = 30, 29
    for x in (tx, tx + 4):
        for z in (tz, tz + 4):
            for y in range(G + 1, G + 9):
                pon(x, y, z, 'jungle_log', None, axis='y')
    e.caja(tx, G + 9, tz, tx + 4, G + 9, tz + 4, 'jungle_planks'); pon(tx + 1, G + 9, tz + 2, 'air')
    for y in range(G + 1, G + 10):
        pon(tx, y, tz + 2, 'jungle_log', None, axis='y'); pon(tx + 1, y, tz + 2, 'ladder', None, facing='east', **ESP)
    for x in range(tx, tx + 5):
        for z in range(tz, tz + 5):
            if x in (tx, tx + 4) or z in (tz, tz + 4):
                esquina = x in (tx, tx + 4) and z in (tz, tz + 4)
                if esquina:
                    e.caja(x, G + 10, z, x, G + 12, z, 'jungle_fence', None, north=False, south=False, east=False, west=False, **ESP)
                else:
                    pon(x, G + 10, z, 'jungle_fence', None, north=x in (tx, tx + 4), south=x in (tx, tx + 4), east=z in (tz, tz + 4), west=z in (tz, tz + 4), **ESP)
            pon(x, G + 13, z, 'jungle_slab', None, type='bottom', **ESP)
    e.barril(tx + 3, G + 10, tz + 1, 'torre', 'up'); pon(tx + 3, G + 10, tz + 3, 'lantern', None, hanging=False, **ESP)
    # ---------------------------------------------------------------- selva por los bordes
    for x, z, h in ((5, 45, 6), (40, 40, 8), (38, 33, 6), (17, 40, 5), (21, 2, 7), (2, 23, 6), (26, 25, 5), (40, 25, 7)):
        if e.es(x, G + 1, z) in (None, 'minecraft:air', 'minecraft:short_grass', 'minecraft:fern', 'minecraft:tall_grass', 'minecraft:large_fern') and not en_camino(x, z):
            e.palmera(x, G + 1, z, h, 2 + h // 4)
    # hiedra por las paredes del centro
    for x in range(x0, x1 + 1):
        for z, cara in ((z0 - 1, 'south'), (z1 + 1, 'north')):
            n = int(azar(x, z, 70) * 9)
            pared = z + (1 if cara == 'south' else -1)
            for y in range(G + 9, G + 9 - n, -1):
                if e.es(x, y, pared) not in (None, 'minecraft:air', 'minecraft:green_stained_glass') and e.es(x, y, z) == 'minecraft:air':
                    pon(x, y, z, 'vine', None, north=cara == 'north', south=cara == 'south', east=False, west=False, up=False)
    limpiar(e); e.guardar(); return e


def limpiar(e):
    """Las plantas altas partidas por algo que se puso después se quitan enteras."""
    for (x, y, z), (n, p, d) in list(e.b.items()):
        if n in ('minecraft:tall_grass', 'minecraft:large_fern'):
            otro = e.b.get((x, y + (1 if p['half'] == 'lower' else -1), z))
            if not otro or otro[0] != n or p['half'] == 'lower' and e.es(x, y - 1, z) not in ('minecraft:grass_block', 'minecraft:podzol', 'minecraft:moss_block', 'minecraft:coarse_dirt', 'minecraft:dirt'):
                e.pon(x, y, z, 'air')
        elif n in ('minecraft:short_grass', 'minecraft:fern') and e.es(x, y - 1, z) not in ('minecraft:grass_block', 'minecraft:podzol', 'minecraft:moss_block', 'minecraft:coarse_dirt', 'minecraft:dirt'):
            e.pon(x, y, z, 'air')


def yacimiento():
    """Un foso con un triceratops a medio desenterrar, la tienda y las cajas."""
    e = Parque('yacimiento', 27, 12, 25); pon, S = e.pon, 5      # S: la altura del suelo de fuera
    for x in range(27):
        for z in range(25):
            # el foso: escalonado, más hondo en el medio
            d = max(abs(x - 11) / 10.5, abs(z - 12) / 10.5) + azar(x, z, 80) * 0.08
            hondo = 0 if d > 0.94 else 1 if d > 0.82 else 2 if d > 0.7 else 3
            for y in range(0, S + 1 - hondo):
                pon(x, y, z, 'stone' if y < 1 else 'sandstone' if y < S - 1 - hondo else 'coarse_dirt' if azar(x, y, z, 81) < 0.4 else 'sand')
            for y in range(S + 1 - hondo, 12):
                pon(x, y, z, 'air')
    F = S - 3      # el suelo del foso; encima, y = F + 1
    # las cuerdas que marcan la cuadrícula
    for x in range(5, 19, 4):
        for z in range(6, 20):
            if e.es(x, F + 1, z) == 'minecraft:air' and azar(x, z, 82) < 0.12:
                pon(x, F + 1, z, 'candle', None, candles=1, lit=False, **ESP)
    # el triceratops, tumbado hacia el oeste: espinazo, costillas, patas y la cabeza con sus tres cuernos
    e.hueso((8, F + 1, 12), (17, F + 1, 12), 'x')
    for x in (10, 12, 14):
        for s in (-1, 1):
            pon(x, F + 1, 12 + s, 'bone_block', None, axis='z'); pon(x, F + 1, 12 + 2 * s, 'bone_block', None, axis='z'); pon(x, F + (2 if s < 0 else 1), 12 + 3 * s, 'bone_block', None, axis='y')
    for x, s in ((9, -1), (9, 1), (16, -1), (16, 1)):
        for i in (2, 3, 4):
            pon(x + (i - 2) * (1 if x == 16 else 0), F + 1, 12 + s * i, 'bone_block', None, axis='z')
    e.caja(5, F + 1, 10, 6, F + 2, 14, lambda x, y, z: 'bone_block' if x == 6 or 11 <= z <= 13 and y == F + 1 else None, None, axis='x')
    for z in (10, 14):
        pon(6, F + 3, z, 'bone_block', None, axis='y')
    e.hueso((3, F + 1, 12), (4, F + 1, 12), 'x')
    for z in (11, 13):
        pon(4, F + 2, z, 'end_rod', None, facing='west')
    pon(5, F + 2, 11, 'black_concrete'); pon(5, F + 2, 13, 'black_concrete')
    # lo que queda por sacar: arena sospechosa y fósiles en la roca
    cuantas = 0
    for x in range(3, 20):
        for z in range(4, 21):
            if e.es(x, F + 1, z) == 'minecraft:air' and e.es(x, F, z) in ('minecraft:sand', 'minecraft:coarse_dirt', 'minecraft:sandstone'):
                k = azar(x, z, 83)
                if k < 0.07:
                    pon(x, F, z, 'suspicious_sand', {'id': 'minecraft:brushable_block', 'LootTable': mio('archaeology/yacimiento')}, dusted=0); cuantas += 1
                elif k < 0.13:
                    pon(x, F, z, mio('fosil_arenisca'))
    for x in range(2, 22):
        for z in range(2, 23):
            for y in range(2, S):
                if e.es(x, y, z) == 'minecraft:sandstone' and azar(x, y, z, 84) < 0.05:
                    pon(x, y, z, mio('fosil_arenisca'))
    # la rampa, el andamio y las herramientas
    for i in range(3):
        for z in (18, 19):
            pon(18 + i, F + 1 + i, z, 'sandstone_stairs', None, facing='east', half='bottom', shape='straight', **ESP)
            for y in range(F + 1, F + 1 + i):
                pon(18 + i, y, z, 'sandstone')
            for y in range(F + 2 + i, 9):
                pon(18 + i, y, z, 'air')
    for y in range(F + 1, S + 3):
        pon(13, y, 7, 'scaffolding', None, distance=0, bottom=False, **ESP)
    pon(14, F + 1, 7, 'cauldron'); pon(7, F + 1, 17, 'barrel', {'id': 'minecraft:barrel', 'LootTable': mio('chests/yacimiento')}, facing='up', open=False)
    # la tienda de campaña, al este
    for z in range(6, 13):
        for i in range(4):
            for x in ({22 - 2 + i, 24 + 1 - i} if i < 3 else {22, 23}):
                y = S + 1 + i
                if i < 3 and x < 27:
                    pon(x, y, z, 'white_wool' if z % 3 else 'orange_wool')
                elif i == 3:
                    pon(x, S + 3, z, 'white_wool' if z % 3 else 'orange_wool')
        for x in range(21, 25):
            pon(x, S, z, 'coarse_dirt')
    pon(21, S + 1, 7, 'crafting_table'); pon(24, S + 1, 7, 'barrel', {'id': 'minecraft:barrel', 'LootTable': mio('chests/yacimiento')}, facing='up', open=False)
    pon(22, S + 1, 7, 'cartography_table'); pon(23, S + 2, 9, 'lantern', None, hanging=True, **ESP)
    for x, z, n in ((24, 9, 'foot'), (24, 8, 'head')):
        pon(x, S + 1, z, 'brown_bed', {'id': 'minecraft:bed'}, facing='north', part=n, occupied=False)
    # fuera: la fogata, los montones de tierra, las antorchas y las cajas
    pon(23, S + 1, 16, 'campfire', None, facing='north', lit=True, signal_fire=False, **ESP)
    for x, z in ((22, 15), (24, 17), (22, 17)):
        pon(x, S + 1, z, 'stripped_oak_log', None, axis='x' if x % 2 else 'z')
    for cx, cz in ((24, 21), (23, 3)):
        for x in range(cx - 2, cx + 3):
            for z in range(cz - 2, cz + 3):
                for y in range(int(2.6 - math.dist((x, z), (cx, cz)) + azar(x, z, 85))):
                    if e.dentro(x, S + 1 + y, z):
                        pon(x, S + 1 + y, z, 'gravel' if azar(x, y, z, 86) < 0.3 else 'sand')
    for x, z in ((0, 0), (0, 24), (12, 0), (12, 24), (20, 24)):
        pon(x, S + 1, z, 'oak_fence', None, north=False, south=False, east=False, west=False, **ESP); pon(x, S + 2, z, 'torch')
    e.guardar(); print('  arena sospechosa:', cuantas); return e


if __name__ == '__main__':
    for f in (parque, yacimiento):
        q = f()
        for (x, y, z), (n, p, d) in q.b.items():
            for s in q.seres:
                a, b, c = (int(k[1]) for k in s['pos'][2])
                assert (x, z) != (a, c) or y not in (b, b + 1) or n == 'minecraft:air' or n.endswith('grass'), (q.nombre, 'un bicho dentro de un bloque', s['nbt']['id'], x, y, z, n)

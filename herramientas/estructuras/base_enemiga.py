"""La base enemiga que aparece por el mundo: escribe la estructura (.nbt) y los datos para que el juego la ponga.
    python3 herramientas/estructuras/base_enemiga.py [plano]      (con "plano", además la dibuja piso a piso en el terminal)
"""
import json
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'ponder'))
import nbt  # noqa: E402

MOD = 'voltaje_defensa'
DATA = os.path.abspath(os.path.join(AQUI, '..', '..', 'defensa', 'src', 'main', 'resources', 'data'))
N, ALTO = 25, 14
C = N // 2          # el centro (12, 12); la puerta, al norte (z pequeña)

b = {}              # (x, y, z) -> (bloque, propiedades, nbt)
seres = []


def h(*k):
    """Un azar que siempre sale igual."""
    n = 1469598103934665603
    for v in k:
        n = ((n ^ (int(v) & 0xFFFFFFFF)) * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    n ^= n >> 29
    return (n * 0xBF58476D1CE4E5B9 & 0xFFFFFFFFFFFFFFFF) / 2 ** 64


def pon(x, y, z, bloque, datos=None, **p):
    b[(x, y, z)] = (bloque if ':' in bloque else 'minecraft:' + bloque, {k.rstrip('_'): str(v).lower() for k, v in p.items()}, datos)


def caja(x0, y0, z0, x1, y1, z1, f):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                f(x, y, z)


def muro(x, y, z):
    v = h(x, y, z)
    pon(x, y, z, 'cracked_deepslate_tiles' if v < 0.18 else 'cracked_deepslate_bricks' if v < 0.3 else 'deepslate_bricks' if v < 0.5 else 'deepslate_tiles')


def suelo(x, y, z):
    v = h(x, 7, z)
    pon(x, y, z, 'gravel' if v < 0.34 else 'coarse_dirt' if v < 0.55 else 'packed_mud' if v < 0.68 else 'polished_andesite' if v < 0.8 else 'andesite')


# ------------------------------------------------------------ hueco y suelo
caja(0, 1, 0, N - 1, ALTO - 1, N - 1, lambda x, y, z: pon(x, y, z, 'air'))
caja(1, 0, 1, N - 2, 0, N - 2, suelo)

# ------------------------------------------------------------ estacas por fuera
for i in range(2, N - 2):
    for x, z in ((i, 0), (i, N - 1), (0, i), (N - 1, i)):
        if h(x, 3, z) < 0.5 and not (z == 0 and abs(x - C) < 4):
            pon(x, 0, z, 'coarse_dirt')
            pon(x, 1, z, 'pointed_dripstone', thickness='tip', vertical_direction='up', waterlogged=False)

# ------------------------------------------------------------ la muralla, con su camino de ronda
for i in range(2, N - 2):
    for x, z in ((i, 2), (i, N - 3), (2, i), (N - 3, i)):
        for y in range(0, 5):
            muro(x, y, z)
        if (x + z) % 2 == 0:
            pon(x, 5, z, 'polished_deepslate')
        else:
            pon(x, 5, z, 'polished_deepslate_slab', type='bottom', waterlogged=False)
for i in range(3, N - 3):
    for x, z in ((i, 3), (i, N - 4), (3, i), (N - 4, i)):
        pon(x, 3, z, 'polished_deepslate_slab', type='top', waterlogged=False)
# refuerzos de acero en la muralla
for i in (7, 17):
    for x, z in ((i, 2), (i, N - 3), (2, i), (N - 3, i)):
        for y in range(1, 5):
            pon(x, y, z, f'{MOD}:muro_blindado', grietas=int(h(x, y, z) * 3))

# ------------------------------------------------------------ torres de las esquinas
for tx, tz in ((1, 1), (N - 6, 1), (1, N - 6), (N - 6, N - 6)):
    for x in range(tx, tx + 5):
        for z in range(tz, tz + 5):
            borde = x in (tx, tx + 4) or z in (tz, tz + 4)
            esquina = x in (tx, tx + 4) and z in (tz, tz + 4)
            for y in range(0, 8):
                if esquina:
                    pon(x, y, z, 'polished_basalt', axis='y')
                elif borde:
                    muro(x, y, z)
                elif y == 0:
                    pon(x, y, z, 'polished_andesite')
                else:
                    pon(x, y, z, 'air')
            pon(x, 8, z, 'polished_deepslate')
            if borde:
                if esquina:
                    pon(x, 9, z, 'polished_deepslate'); pon(x, 10, z, 'polished_deepslate_slab', type='bottom', waterlogged=False)
                elif (x + z) % 2 == (tx + tz) % 2:
                    pon(x, 9, z, 'deepslate_tile_wall', up=True, waterlogged=False, north='none', south='none', east='none', west='none')
            else:
                pon(x, 9, z, 'air')
    pon(tx + 2, 9, tz + 2, f'{MOD}:torreta_enemiga', activa=False)
    # aspilleras hacia fuera y una luz dentro
    fx, fz = (tx if tx < C else tx + 4), (tz if tz < C else tz + 4)
    pon(fx, 5, tz + 2, 'iron_bars', north=True, south=True, east=False, west=False, waterlogged=False)
    pon(tx + 2, 5, fz, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
    pon(tx + 2, 7, tz + 2, 'lantern', hanging=True, waterlogged=False)
    # la puerta de la torre, hacia el patio, y la salida al camino de ronda
    dx = tx + 4 if tx < C else tx
    for y in (1, 2):
        pon(dx, y, tz + 2, 'air')
    # escalera de mano por dentro hasta arriba
    ez = tz if tz < C else tz + 4
    dz = tz + 1 if tz < C else tz + 3
    for y in range(1, 9):
        pon(tx + 2, y, dz, 'ladder', facing='south' if tz < C else 'north', waterlogged=False)
    for y in (4, 5):
        pon(dx, y, 3 if tz < C else N - 4, 'air')
    # bandera roja mirando hacia fuera
    pon(tx + 2, 7, tz - 1 if tz < C else tz + 5, 'red_wall_banner', {'id': 'minecraft:banner'}, facing='north' if tz < C else 'south')

# ------------------------------------------------------------ la entrada: tres de ancho, con torres y sacos delante
for x in range(C - 1, C + 2):
    for y in range(1, 4):
        pon(x, y, 2, 'air')
    pon(x, 0, 2, 'polished_andesite'); pon(x, 0, 1, 'polished_andesite'); pon(x, 3, 3, 'air')
for x in (C - 2, C + 2):
    for y in range(1, 7):
        pon(x, y, 2, 'polished_basalt', axis='y')
        if y < 5:
            pon(x, y, 1, 'polished_basalt', axis='y')
    pon(x, 5, 1, 'polished_blackstone_slab', type='bottom', waterlogged=False)
    pon(x, 7, 2, 'soul_lantern' if False else 'lantern', hanging=False, waterlogged=False)
for x in range(C - 1, C + 2):
    pon(x, 4, 2, 'chiseled_deepslate'); pon(x, 5, 2, 'polished_deepslate'); pon(x, 4, 1, 'polished_deepslate_slab', type='top', waterlogged=False)
    pon(x, 3, 2, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
for x in (C - 4, C + 4):
    pon(x, 3, 1, 'red_wall_banner', {'id': 'minecraft:banner'}, facing='north')
for x, z in ((C - 3, 5), (C - 2, 5), (C + 2, 5), (C + 3, 5), (C - 3, 6), (C + 3, 6)):
    pon(x, 1, z, 'mud_bricks' if h(x, z) < 0.6 else 'packed_mud')
    if z == 5:
        pon(x, 2, z, 'mud_brick_slab', type='bottom', waterlogged=False)

# ------------------------------------------------------------ el puesto de mando: 9x9, con el núcleo debajo de una claraboya roja
X0, X1 = C - 4, C + 4
Z0, Z1 = 9, 17
ZC = 13
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        borde = x in (X0, X1) or z in (Z0, Z1)
        esq = x in (X0, X1) and z in (Z0, Z1)
        d = max(abs(x - C), abs(z - ZC))
        pon(x, 0, z, 'polished_blackstone_bricks' if d > 1 else 'chiseled_polished_blackstone')
        for y in range(1, 5):
            if esq:
                pon(x, y, z, 'polished_basalt', axis='y')
            elif borde:
                pon(x, y, z, f'{MOD}:muro_blindado', grietas=0) if y == 1 else pon(x, y, z, 'gray_concrete' if h(x, y, z) < 0.75 else 'light_gray_concrete')
            else:
                pon(x, y, z, 'air')
        if d <= 1:
            pon(x, 5, z, 'red_stained_glass')
        else:
            pon(x, 5, z, 'polished_deepslate' if borde else 'deepslate_tiles')
        if borde and (x + z) % 2 == 0:
            pon(x, 6, z, 'polished_deepslate_slab', type='bottom', waterlogged=False)
# puertas al norte y al sur, y ventanas con rejas
for z in (Z0, Z1):
    for y in (1, 2, 3):
        pon(C, y, z, 'air')
    for x in (C - 1, C + 1):
        for y in (1, 2, 3):
            pon(x, y, z, 'polished_basalt', axis='y')
    pon(C, 3, z, 'polished_deepslate_slab', type='top', waterlogged=False)
    for x in (C - 3, C + 3):
        pon(x, 3, z, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
for x in (X0, X1):
    for z in (ZC - 2, ZC, ZC + 2):
        pon(x, 3, z, 'iron_bars', north=True, south=True, east=False, west=False, waterlogged=False)
pon(C, 1, ZC, f'{MOD}:nucleo_enemigo', {'id': f'{MOD}:nucleo_enemigo'}, activa=False)
for x, z in ((C - 2, ZC - 2), (C + 2, ZC - 2), (C - 2, ZC + 2), (C + 2, ZC + 2)):
    pon(x, 4, z, 'lantern', hanging=True, waterlogged=False)
    for y in (1, 2, 3):
        pon(x, y, z, 'chain', axis='y', waterlogged=False) if y == 3 else None
COFRE = {'id': 'minecraft:barrel', 'LootTable': f'{MOD}:base_enemiga/cofre'}
for x, z in ((X0 + 1, Z1 - 1), (X1 - 1, Z1 - 1)):
    pon(x, 1, z, 'barrel', COFRE, facing='up', open=False)
pon(X0 + 1, 1, Z0 + 1, 'cartography_table'); pon(X1 - 1, 1, Z0 + 1, 'smithing_table')
pon(X0 + 1, 1, ZC, 'crafting_table'); pon(X1 - 1, 1, ZC, 'blast_furnace', None, facing='west', lit=False)
# la antena del tejado, y dos torretas
for y in range(6, 11):
    pon(X0 + 1, y, Z1 - 1, 'iron_bars' if y > 7 else 'polished_basalt', **({'north': False, 'south': False, 'east': False, 'west': False, 'waterlogged': False} if y > 7 else {'axis': 'y'}))
pon(X0 + 1, 11, Z1 - 1, 'lightning_rod', facing='up', powered=False, waterlogged=False)
pon(X1 - 1, 6, Z0 + 1, f'{MOD}:torreta_enemiga', activa=False)
pon(X0 + 1, 6, Z0 + 1, f'{MOD}:torreta_enemiga', activa=False)


# ------------------------------------------------------------ dos tiendas de campaña y el depósito
def tienda(x0, z0, lana):
    """Cinco de ancho (x) y cuatro de largo (z), abierta hacia el norte."""
    for z in range(z0, z0 + 4):
        for x, y in ((x0, 1), (x0 + 1, 2), (x0 + 2, 3), (x0 + 3, 2), (x0 + 4, 1)):
            pon(x, y, z, lana)
        pon(x0 + 1, 1, z, 'air'); pon(x0 + 2, 1, z, 'air'); pon(x0 + 3, 1, z, 'air'); pon(x0 + 2, 2, z, 'air')
    for x in (x0 + 1, x0 + 2, x0 + 3):
        pon(x, 1, z0 + 3, lana)
    pon(x0 + 2, 2, z0 + 3, lana)
    for x in (x0 + 1, x0 + 3):
        pon(x, 1, z0 + 1, 'red_bed', {'id': 'minecraft:bed'}, facing='south', part='foot', occupied=False)
        pon(x, 1, z0 + 2, 'red_bed', {'id': 'minecraft:bed'}, facing='south', part='head', occupied=False)
    pon(x0 + 2, 1, z0 + 2, 'barrel', COFRE, facing='north', open=False)
    pon(x0 + 2, 2, z0, 'lantern', hanging=True, waterlogged=False)


tienda(7, 18, 'gray_wool'); tienda(13, 18, 'red_wool')
for x, y, z in ((18, 1, 7), (19, 1, 7), (18, 2, 7), (19, 1, 8), (18, 1, 8)):
    pon(x, y, z, 'barrel', COFRE if (x, y, z) == (18, 2, 7) else {'id': 'minecraft:barrel'}, facing='up', open=False)
for x, y, z in ((17, 1, 7), (19, 2, 8), (20, 1, 8)):
    pon(x, y, z, 'spruce_planks')
pon(20, 1, 7, 'iron_block'); pon(4, 1, 17, 'anvil', facing='north'); pon(4, 1, 7, 'stonecutter', facing='east')
for x, z in ((6, 8), (18, 16), (6, 17)):
    pon(x, 1, z, 'campfire', None, facing='north', lit=True, signal_fire=False, waterlogged=False) if (x, z) == (6, 8) else pon(x, 1, z, 'lantern', hanging=False, waterlogged=False)
# donde aparcan el tanque: hormigón amarillo gastado
for x in range(3 + 1, 8):
    for z in range(10, 16):
        if h(x, 5, z) < 0.8:
            pon(x, 0, z, 'yellow_concrete' if x in (4, 7) or z in (10, 15) else 'gray_concrete')


# ------------------------------------------------------------ la guarnición
def ser(tipo, x, y, z, giro=180.0, **mas):
    seres.append((x, y, z, {'id': f'{MOD}:{tipo}', 'PersistenceRequired': ('byte', 1), 'Rotation': ('list', 5, [('float', giro), ('float', 0.0)]), **mas}))


for x, y, z in ((C - 2.5, 1, 4.5), (C + 3.5, 1, 4.5), (C + 0.5, 1, 7.5), (8.5, 4, 3.5), (16.5, 4, 3.5), (3.5, 4, 12.5), (N - 3.5, 4, 12.5), (17.5, 1, 11.5), (10.5, 1, 11.5), (15.5, 1, 16)):
    ser('soldado_asalto', x, y, z)
ser('comandante', C + 0.5, 1, ZC + 1.8)
# un tanque averiado: con acero se arregla y te lo llevas
ser('tanque', 6, 1, 13, 0.0, Vida=('int', 0), Balas=('int', 64), Pesada=('int', 6))

# ------------------------------------------------------------ escribir
paleta, indice, bloques = [], {}, []
for (x, y, z), (n, p, d) in sorted(b.items(), key=lambda k: (k[0][1], k[0][2], k[0][0])):
    k = (n, tuple(sorted(p.items())))
    if k not in indice:
        indice[k] = len(paleta)
        paleta.append({'Name': n, **({'Properties': dict(sorted(p.items()))} if p else {})})
    e = {'pos': ('list', 3, [('int', x), ('int', y), ('int', z)]), 'state': ('int', indice[k])}
    if d:
        e['nbt'] = dict(d)
    bloques.append(e)
ents = [{'pos': ('list', 6, [('double', float(x)), ('double', float(y)), ('double', float(z))]), 'blockPos': ('list', 3, [('int', int(x)), ('int', int(y)), ('int', int(z))]), 'nbt': n} for x, y, z, n in seres]
sal = os.path.join(DATA, MOD, 'structure')
os.makedirs(sal, exist_ok=True)
nbt.save(os.path.join(sal, 'base_enemiga.nbt'), {'DataVersion': ('int', 3955), 'size': ('list', 3, [('int', N), ('int', ALTO), ('int', N)]),
                                                 'palette': ('list', 10, paleta), 'blocks': ('list', 10, bloques), 'entities': ('list', 10, ents)})


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


ID = f'{MOD}:base_enemiga'
escribir(f'{MOD}/worldgen/template_pool/base_enemiga.json', {'fallback': 'minecraft:empty', 'elements': [
    {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': ID, 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir(f'{MOD}/worldgen/structure/base_enemiga.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{MOD}:has_structure/base_enemiga', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'beard_thin',
    'start_pool': ID, 'size': 1, 'start_height': {'absolute': 0}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
escribir(f'{MOD}/worldgen/structure_set/bases_enemigas.json', {'structures': [{'structure': ID, 'weight': 1}],
                                                              'placement': {'type': 'minecraft:random_spread', 'spacing': 34, 'separation': 14, 'salt': 1940221517}})
escribir(f'{MOD}/tags/worldgen/biome/has_structure/base_enemiga.json', {'values': [
    f'minecraft:{n}' for n in ('plains', 'sunflower_plains', 'snowy_plains', 'desert', 'savanna', 'savanna_plateau', 'meadow', 'taiga', 'snowy_taiga', 'badlands', 'forest', 'flower_forest', 'birch_forest')]})
print('hecho:', len(bloques), 'bloques,', len(paleta), 'distintos,', len(ents), 'seres')

if 'plano' in sys.argv:
    for y in range(ALTO):
        print('y =', y)
        for z in range(N):
            print(''.join({'air': '.'}.get(b.get((x, y, z), ('minecraft:-',))[0].split(':')[1], b.get((x, y, z), ('minecraft:-',))[0].split(':')[1][0]) for x in range(N)))

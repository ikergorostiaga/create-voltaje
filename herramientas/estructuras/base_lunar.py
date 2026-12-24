"""La base abandonada de la Luna: una cúpula de cristal reventada por un meteorito, un dormitorio, la pista de aterrizaje y
los paneles solares.     python3 herramientas/estructuras/base_lunar.py [plano]
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'ponder'))
import nbt  # noqa: E402

MOD = 'voltaje_espacio'
DATA = os.path.abspath(os.path.join(AQUI, '..', '..', 'espacio', 'src', 'main', 'resources', 'data'))
ANCHO, LARGO, ALTO = 31, 23, 9
b = {}              # (x, y, z) -> (bloque, propiedades, nbt)


def h(*k):
    """Un azar que siempre sale igual."""
    n = 1469598103934665603
    for v in k:
        n = ((n ^ (int(v) & 0xFFFFFFFF)) * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    n ^= n >> 29
    return (n * 0xBF58476D1CE4E5B9 & 0xFFFFFFFFFFFFFFFF) / 2 ** 64


def pon(x, y, z, bloque, datos=None, **p):
    b[(x, y, z)] = (bloque if ':' in bloque else 'minecraft:' + bloque, {k: str(v).lower() for k, v in p.items()}, datos)


def mio(n):
    return f'{MOD}:{n}'


PANEL, CRISTAL, LUZ = mio('panel_base'), mio('cristal_base'), mio('luz_base')
COFRE = {'id': 'minecraft:barrel', 'LootTable': mio('chests/base_lunar')}


def barril(x, y, z, botin=True, cara='up'):
    pon(x, y, z, 'barrel', COFRE if botin else {'id': 'minecraft:barrel'}, facing=cara, open=False)


# ------------------------------------------------------------ la cúpula, de radio 6, con centro en (8, 11)
CX, CZ, R = 8, 11, 6
for x in range(CX - R - 1, CX + R + 2):
    for z in range(CZ - R - 1, CZ + R + 2):
        d = math.hypot(x - CX, z - CZ)
        if d > R + 0.5:
            continue
        # el suelo: baldosas blancas con un anillo de luces
        pon(x, 0, z, LUZ if abs(d - 3.6) < 0.42 and (x + z) % 2 == 0 else PANEL if d > 1.5 else mio('bloque_titanio') if d < 0.5 else PANEL)
        for y in range(1, 8):
            e = math.sqrt(d * d + (y * 0.92) ** 2)
            if e > R + 0.5:
                continue
            if e <= R - 0.5:
                pon(x, y, z, 'air')
                continue
            ang = math.degrees(math.atan2(z - CZ, x - CX)) % 45
            nervio = min(ang, 45 - ang) < 7 or y == 1 or d < 1.2
            pon(x, y, z, PANEL if nervio else CRISTAL)
# el agujero por donde entró el meteorito, y la roca en el suelo
HX, HY, HZ = CX + 2.5, 5, CZ - 3.5
for (x, y, z), v in list(b.items()):
    if y > 1 and v[0] != 'minecraft:air' and math.dist((x, y, z), (HX, HY, HZ)) < 2.5 + h(x, y, z) * 0.8:
        pon(x, y, z, 'air')
for x in range(CX, CX + 5):
    for z in range(CZ - 5, CZ):
        d = math.dist((x, z), (CX + 1.6, CZ - 2.2))
        if d < 2 + h(x, z) * 0.7 and math.hypot(x - CX, z - CZ) < R - 0.6:
            pon(x, 0, z, mio('regolito_oscuro'))
pon(CX + 2, 0, CZ - 2, mio('roca_meteorito')); pon(CX + 1, 1, CZ - 2, mio('roca_meteorito')); pon(CX + 2, 1, CZ - 2, mio('roca_meteorito')); pon(CX + 2, 1, CZ - 3, mio('regolito_oscuro'))
# dentro: el generador sin hielo, el huerto seco y lo que se dejaron
pon(CX, 1, CZ, mio('generador_oxigeno'), None, activa=False)
for i, (x, z) in enumerate(((CX - 4, CZ - 2), (CX - 4, CZ - 1), (CX - 4, CZ), (CX - 4, CZ + 1), (CX - 4, CZ + 2))):
    pon(x, 0, z, 'coarse_dirt')
    pon(x, 1, z, 'dead_bush') if i % 2 == 0 else pon(x, 1, z, 'air')
pon(CX - 3, 1, CZ + 3, 'crafting_table'); barril(CX - 2, 1, CZ + 4); pon(CX - 1, 1, CZ + 4, 'brewing_stand', {'id': 'minecraft:brewing_stand'}, has_bottle_0=False, has_bottle_1=False, has_bottle_2=False)
pon(CX + 1, 1, CZ + 4, 'smithing_table'); barril(CX + 2, 1, CZ + 4, False)

# ------------------------------------------------------------ el pasillo y el dormitorio (al este)
DX0, DX1, DZ0, DZ1 = 18, 24, 8, 14
for x in range(CX + R, DX0 + 1):
    for z in range(CZ - 2, CZ + 3):
        for y in range(0, 4):
            borde = abs(z - CZ) == 2
            if y == 0 or y == 3 or borde:
                if x in (CX + R, DX0) and not borde and 0 < y < 3:
                    pon(x, y, z, 'air')
                elif y == 0 or not borde or y != 2:
                    pon(x, y, z, LUZ if y == 3 and z == CZ and x == 16 else PANEL)
                else:
                    pon(x, y, z, CRISTAL)
            else:
                pon(x, y, z, 'air')
for x in range(DX0, DX1 + 1):
    for z in range(DZ0, DZ1 + 1):
        bx, bz = x in (DX0, DX1), z in (DZ0, DZ1)
        for y in range(0, 5):
            if bx and bz and y == 4:
                continue
            if y in (0, 4):
                pon(x, y, z, LUZ if y == 4 and (x, z) in ((20, 10), (22, 12)) else PANEL)
            elif bx or bz:
                pon(x, y, z, CRISTAL if y == 2 and (x in (20, 21, 22) or z in (10, 11, 12)) else PANEL)
            else:
                pon(x, y, z, 'air')
for z in (CZ - 1, CZ, CZ + 1):
    for y in (1, 2):
        for x in (CX + R - 1, CX + R, DX0):
            pon(x, y, z, 'air')
for z in (9, 13):
    pon(22, 1, z, 'white_bed', {'id': 'minecraft:bed'}, facing='east', part='foot', occupied=False)
    pon(23, 1, z, 'white_bed', {'id': 'minecraft:bed'}, facing='east', part='head', occupied=False)
barril(23, 1, 11); pon(23, 2, 11, 'lantern', hanging=False, waterlogged=False); barril(19, 1, 13); pon(19, 1, 9, 'furnace', {'id': 'minecraft:furnace'}, facing='south', lit=False)
pon(20, 1, 9, 'lectern', None, facing='south', has_book=False, powered=False)
# la salida al exterior, por el sur del dormitorio
for y in (1, 2):
    pon(21, y, DZ1, 'air')
pon(21, 0, DZ1 + 1, PANEL)
# la antena del tejado
for y, n in ((5, PANEL), (6, 'iron_bars'), (7, 'iron_bars')):
    pon(19, y, 9, n, **({} if n == PANEL else dict(north=False, south=False, east=False, west=False, waterlogged=False)))
pon(19, 8, 9, 'lightning_rod', facing='up', powered=False, waterlogged=False)

# ------------------------------------------------------------ la pista de aterrizaje, con sus luces, y la bandera
PX, PZ = 21, 19
for x in range(PX - 3, PX + 4):
    for z in range(PZ - 3, PZ + 4):
        d = math.hypot(x - PX, z - PZ)
        if d < 3.6:
            pon(x, 0, z, LUZ if 2.9 < d and (x == PX or z == PZ) else 'yellow_concrete' if (abs(x - PX) == 1 and abs(z - PZ) < 2) or (z == PZ and abs(x - PX) < 2) else 'light_gray_concrete')
            for y in range(1, 6):
                pon(x, y, z, 'air')
pon(27, 1, 17, mio('bandera'), {'id': f'{MOD}:bandera'}, facing='north')
pon(27, 0, 17, mio('regolito'))

# ------------------------------------------------------------ los paneles solares, dos de ellos rotos
for i in range(5):
    x = 18 + i * 2
    pon(x, 0, 4, PANEL)
    if i in (1, 4):
        pon(x, 1, 4, 'iron_bars', north=False, south=False, east=False, west=False, waterlogged=False)
        continue
    pon(x, 1, 4, 'voltaje:panel_solar', None)
for x, y, z in ((25, 1, 6), (26, 1, 6), (25, 2, 6)):
    barril(x, y, z, (x, y, z) == (25, 2, 6))

# ------------------------------------------------------------ escribir
paleta, indice, bloques = [], {}, []
for (x, y, z), (n, p, d) in sorted(b.items(), key=lambda k: (k[0][1], k[0][2], k[0][0])):
    assert 0 <= x < ANCHO and 0 <= z < LARGO and 0 <= y < ALTO, (x, y, z, n)
    k = (n, tuple(sorted(p.items())))
    if k not in indice:
        indice[k] = len(paleta)
        paleta.append({'Name': n, **({'Properties': dict(sorted(p.items()))} if p else {})})
    e = {'pos': ('list', 3, [('int', x), ('int', y), ('int', z)]), 'state': ('int', indice[k])}
    if d:
        e['nbt'] = dict(d)
    bloques.append(e)
sal = os.path.join(DATA, MOD, 'structure')
os.makedirs(sal, exist_ok=True)
nbt.save(os.path.join(sal, 'base_lunar.nbt'), {'DataVersion': ('int', 3955), 'size': ('list', 3, [('int', ANCHO), ('int', ALTO), ('int', LARGO)]),
                                              'palette': ('list', 10, paleta), 'blocks': ('list', 10, bloques), 'entities': ('list', 10, [])})
print('hecho:', len(bloques), 'bloques,', len(paleta), 'distintos')

if 'plano' in sys.argv:
    for y in range(ALTO):
        print('y =', y)
        for z in range(LARGO):
            print(''.join('.' if (n := b.get((x, y, z), ('minecraft:-',))[0].split(':')[1]) == 'air' else {'panel_base': 'P', 'cristal_base': 'c', 'luz_base': 'L'}.get(n, n[0]) for x in range(ANCHO)))

"""El fuerte de la Máquina en la guerra de bases: escribe la estructura (.nbt). Es igual por los cuatro lados: así da lo mismo por dónde
quede tu base. El núcleo y las torretas los pone el juego (guerra/Fuerte.java), según la dificultad.
    python3 herramientas/estructuras/fuerte_guerra.py [plano]
"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'ponder'))
import nbt  # noqa: E402

MOD = 'voltaje_defensa'
SAL = os.path.abspath(os.path.join(AQUI, '..', '..', 'defensa', 'src', 'main', 'resources', 'data', MOD, 'structure', 'fuerte_guerra.nbt'))
L, ALTO = 10, 13
N = L * 2 + 1
b = {}


def h(*k):
    n = 1469598103934665603
    for v in k:
        n = ((n ^ (int(v) & 0xFFFFFFFF)) * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    n ^= n >> 29
    return (n * 0xBF58476D1CE4E5B9 & 0xFFFFFFFFFFFFFFFF) / 2 ** 64


CARAS = ['north', 'east', 'south', 'west']


def pon(dx, y, dz, bloque, datos=None, **p):
    """En los cuatro lados: se escribe para el del norte (z pequeña) y se gira."""
    for g in range(4):
        x, z = dx, dz
        q = dict(p)
        for _ in range(g):
            x, z = -z, x
        if q.get('facing') in CARAS:
            q['facing'] = CARAS[(CARAS.index(q['facing']) + g) % 4]
        if g % 2 and q.get('axis') in ('x', 'z'):
            q['axis'] = 'z' if q['axis'] == 'x' else 'x'
        if 'north' in q:
            v = [q[c] for c in CARAS]
            for i, c in enumerate(CARAS):
                q[c] = v[(i - g) % 4]
        n = bloque(x, y, z) if callable(bloque) else bloque
        if n == 'muro_blindado':
            n, q = f'{MOD}:muro_blindado', {'grietas': int(h(x, y, z) * 2)}
        b[(x, y, z)] = (n if ':' in n else 'minecraft:' + n, {k.rstrip('_'): str(v).lower() for k, v in q.items()}, datos)


def muro(x, y, z):
    v = h(x, y, z)
    return 'cracked_deepslate_tiles' if v < 0.14 else 'cracked_deepslate_bricks' if v < 0.24 else 'deepslate_bricks' if v < 0.42 else 'deepslate_tiles'


def suelo(x, y, z):
    v = h(x, 7, z)
    return 'polished_andesite' if v < 0.3 else 'andesite' if v < 0.5 else 'gray_concrete' if v < 0.75 else 'cobbled_deepslate'


# ------------------------------------------------------------ aire y suelo
for x in range(-L, L + 1):
    for z in range(-L, L + 1):
        for y in range(1, ALTO):
            b[(x, y, z)] = ('minecraft:air', {}, None)
        b[(x, 0, z)] = ('minecraft:' + suelo(x, 0, z), {}, None)
# el camino de cada puerta al centro, con bordes de aviso
for z in range(-L, -3):
    pon(0, 0, z, 'polished_blackstone_bricks')
    for x in (-1, 1):
        pon(x, 0, z, 'polished_blackstone')
    for x in (-2, 2):
        pon(x, 0, z, 'yellow_concrete' if (z + (x > 0)) % 2 else 'black_concrete')

# ------------------------------------------------------------ la muralla, con pilares, blindaje y camino de ronda
for x in range(-7, 8):
    if abs(x) <= 1:
        continue
    for y in range(1, 6):
        pon(x, y, -L, 'muro_blindado' if abs(x) in (4, 5) and y in (2, 3) else muro)
    if abs(x) in (3, 6):
        for y in range(1, 7):
            pon(x, y, -L, 'polished_basalt', axis='y')
    elif x % 2 == 0:
        pon(x, 6, -L, 'polished_deepslate')
    else:
        pon(x, 6, -L, 'polished_deepslate_slab', type='bottom', waterlogged=False)
    pon(x, 4, -L + 1, 'polished_deepslate_slab', type='top', waterlogged=False)

# ------------------------------------------------------------ las puertas: el hueco de tres, el dintel con su luz roja y sitio para la torreta
for x in (-2, 2):
    for y in range(1, 6):
        pon(x, y, -L, 'polished_blackstone_bricks' if y != 3 else 'chiseled_polished_blackstone')
        if y < 5:
            pon(x, y, -L + 1, 'polished_blackstone_bricks')
for x in range(-2, 3):
    pon(x, 4, -L, 'red_stained_glass' if abs(x) <= 1 else 'polished_blackstone_bricks')
    pon(x, 4, -L + 1, 'shroomlight' if abs(x) <= 1 else 'polished_blackstone_bricks')
    pon(x, 5, -L, 'polished_blackstone_bricks'); pon(x, 5, -L + 1, 'polished_blackstone_bricks')
    pon(x, 6, -L, 'polished_blackstone'); pon(x, 6, -L + 1, 'polished_blackstone_slab', type='bottom', waterlogged=False)
for x in (-1, 0, 1):
    pon(x, 3, -L + 1, 'iron_bars', north=False, east=True, south=False, west=True, waterlogged=False)
for x in (-2, 2):
    pon(x, 7, -L, 'polished_blackstone_slab', type='bottom', waterlogged=False)

# ------------------------------------------------------------ las torres de las esquinas (la del noroeste, y se gira)
for x in range(-10, -5):
    for z in range(-10, -5):
        borde = x in (-10, -6) or z in (-10, -6)
        esq = x in (-10, -6) and z in (-10, -6)
        for y in range(1, 8):
            if esq:
                pon(x, y, z, 'polished_basalt', axis='y')
            elif borde:
                pon(x, y, z, 'muro_blindado' if y in (3, 4) else muro)
            else:
                pon(x, y, z, 'gray_concrete')
        pon(x, 8, z, 'polished_deepslate')
        if esq:
            pon(x, 9, z, 'polished_deepslate')
        elif borde:
            pon(x, 9, z, 'polished_deepslate_slab', type='bottom', waterlogged=False)
# ventanas rojas encendidas por los dos lados de fuera y los dos de dentro
for x, z, ix, iz in ((-8, -10, -8, -9), (-10, -8, -9, -8), (-6, -8, -7, -8), (-8, -6, -8, -7)):
    for y in (6, 7):
        pon(x, y, z, 'red_stained_glass'); pon(ix, y, iz, 'shroomlight')
# la antena, en la punta de fuera
pon(-10, 10, -10, 'iron_bars', north=False, east=False, south=False, west=False, waterlogged=False)
pon(-10, 11, -10, 'iron_bars', north=False, east=False, south=False, west=False, waterlogged=False)
pon(-10, 12, -10, 'lightning_rod', facing='up', powered=False, waterlogged=False)

# ------------------------------------------------------------ el centro: dos escalones, cuatro pilares y un marco abierto por arriba
for x in range(-4, 5):
    for z in range(-4, 5):
        d = max(abs(x), abs(z))
        if d == 4:
            b[(x, 1, z)] = ('minecraft:polished_blackstone_brick_slab', {'type': 'bottom', 'waterlogged': 'false'}, None)
        else:
            b[(x, 1, z)] = ('minecraft:' + ('chiseled_polished_blackstone' if d == 3 and (x + z) % 2 == 0 else 'polished_blackstone_bricks'), {}, None)
        if d == 2:
            b[(x, 2, z)] = ('minecraft:polished_blackstone_brick_slab', {'type': 'bottom', 'waterlogged': 'false'}, None)
        elif d < 2:
            b[(x, 2, z)] = ('minecraft:' + ('gilded_blackstone' if False else 'polished_blackstone' if d else 'chiseled_polished_blackstone'), {}, None)
for y in range(2, 8):
    pon(-3, y, -3, 'polished_basalt' if y not in (4, 5) else 'muro_blindado', **({'axis': 'y'} if y not in (4, 5) else {}))
for x in range(-3, 4):
    pon(x, 8, -3, 'polished_blackstone' if abs(x) != 3 else 'chiseled_polished_blackstone')
    if abs(x) == 1:
        pon(x, 7, -3, 'chain', axis='y', waterlogged=False); pon(x, 6, -3, 'lantern', hanging=True, waterlogged=False)
pon(0, 8, -3, 'shroomlight'); pon(0, 9, -3, 'red_stained_glass'); pon(-3, 9, -3, 'polished_blackstone_slab', type='bottom', waterlogged=False)
pon(-3, 5, -4, 'red_wall_banner', {'id': 'minecraft:banner'}, facing='north'); pon(3, 5, -4, 'red_wall_banner', {'id': 'minecraft:banner'}, facing='north')

# ------------------------------------------------------------ el patio: parapetos para cubrirse y cajas
for x, z in ((-3, -7), (-4, -7), (3, -6), (4, -6), (5, -6)):
    pon(x, 1, z, 'mud_bricks' if h(x, z) < 0.6 else 'packed_mud')
    if x not in (-4, 5):
        pon(x, 2, z, 'mud_brick_slab', type='bottom', waterlogged=False)
pon(6, 1, -5, 'spruce_planks'); pon(5, 1, -5, 'spruce_planks'); pon(5, 2, -5, 'lantern', hanging=False, waterlogged=False)

# ------------------------------------------------------------ escribir
paleta, indice, bloques = [], {}, []
for (x, y, z), (n, p, d) in sorted(b.items(), key=lambda k: (k[0][1], k[0][2], k[0][0])):
    assert 0 <= y < ALTO and abs(x) <= L and abs(z) <= L, (x, y, z)
    k = (n, tuple(sorted(p.items())))
    if k not in indice:
        indice[k] = len(paleta)
        paleta.append({'Name': n, **({'Properties': dict(sorted(p.items()))} if p else {})})
    e = {'pos': ('list', 3, [('int', x + L), ('int', y), ('int', z + L)]), 'state': ('int', indice[k])}
    if d:
        e['nbt'] = dict(d)
    bloques.append(e)
nbt.save(SAL, {'DataVersion': ('int', 3955), 'size': ('list', 3, [('int', N), ('int', ALTO), ('int', N)]), 'palette': ('list', 10, paleta),
               'blocks': ('list', 10, bloques), 'entities': ('list', 10, [])})
print('hecho:', len(bloques), 'bloques,', len(paleta), 'distintos')
if 'plano' in sys.argv:
    for y in range(ALTO):
        print('y =', y)
        for z in range(-L, L + 1):
            print(''.join({'air': '.'}.get(b[(x, y, z)][0].split(':')[1], b[(x, y, z)][0].split(':')[1][0]) for x in range(-L, L + 1)))

"""Estructuras de las escenas Ponder de Voltaje: Planeta.  python3 herramientas/ponder/estructuras_planeta.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'planeta', 'src', 'main', 'resources', 'assets', 'voltaje_planeta', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_planeta:'
maq = lambda n, **k: (P + n, {'facing': 'north', 'activa': 'false', **k}, {'id': P + n})
hierba = lambda n: {(x, 0, z): ('minecraft:grass_block', {'snowy': 'false'}) if (x * 7 + z * 13 + x * z) % 5 else ('minecraft:moss_block',) for x in range(n) for z in range(n)}
b = {(4, 1, 2): maq('estacion_alertas', alerta='false'), (2, 1, 2): maq('sismografo'), (4, 1, 5): ('minecraft:redstone_block',),
     (5, 1, 5): ('voltaje:sirena', {'activa': 'false'}, {'id': 'voltaje:sirena'}), (3, 1, 5): ('minecraft:redstone_lamp', {'lit': 'false'}), (6, 4, 6): ('minecraft:air',)}
del b[(4, 1, 5)]
build('alertas', 5, b, lado=7)
b = hierba(9)
b[(8, 8, 8)] = ('minecraft:air',)
build('cazatornados', 9, b, lado=9)
b = hierba(11)
for x0, que, techo in ((6, 'minecraft:oak_planks', 'minecraft:spruce_planks'), (1, P + 'hormigon_armado', P + 'hormigon_armado')):
    for x in range(4):
        for z in range(4):
            b[(x0 + x, 4, 1 + z)] = (techo,)
            if x in (0, 3) or z in (0, 3):
                for y in range(1, 4):
                    b[(x0 + x, y, 1 + z)] = (que,)
    b[(x0 + 1, 2, 1)] = b[(x0 + 2, 2, 1)] = ('minecraft:glass',) if x0 == 6 else (que,)
b[(5, 1, 8)] = maq('estabilizador')
b[(10, 11, 10)] = ('minecraft:air',)
build('refugio', 12, b, lado=11)
b = {}
for x in range(9):
    for z in range(9):
        b[(x, 0, z)] = ('minecraft:stone',)
        b[(x, 1, z)] = ('minecraft:stone',) if (x * 5 + z * 3) % 4 else ('minecraft:andesite',)
        b[(x, 2, z)] = ('minecraft:grass_block', {'snowy': 'false'})
b[(4, 3, 6)] = maq('generador_desastres')
b[(3, 3, 6)] = ('minecraft:lever', {'face': 'floor', 'facing': 'north', 'powered': 'false'})
b[(8, 7, 8)] = ('minecraft:air',)
build('generador_desastres', 8, b, lado=9)

# ---- el Centro de la Tierra
R, GEMA = P + 'roca_manto', lambda c: (P + 'cristal_' + c,)
b = {}
for x in range(11):
    for z in range(11):
        for y in range(4):
            b[(x, y, z)] = ('minecraft:grass_block', {'snowy': 'false'}) if y == 3 and z < 5 else ('minecraft:dirt',) if y == 2 and z < 5 else ('minecraft:stone',) if (x * 5 + z * 3 + y * 7) % 6 else ('minecraft:andesite',)
        if x >= 4 and z >= 5:
            for y in range(4, 9 - (x > 8) - (x < 5) * (z < 7)):
                b[(x, y, z)] = ('minecraft:stone',) if (x * 3 + z * 5 + y * 7) % 9 else (('minecraft:iron_ore',) if x % 2 else ('minecraft:coal_ore',))
            b[(x, 9 - (x > 8) - (x < 5) * (z < 7), z)] = ('minecraft:grass_block', {'snowy': 'false'})
b[(1, 4, 1)] = ('voltaje:poste_carga', {'activa': 'false'})
build('tuneladora', 11, b, lado=11)
b = {}
for x in range(11):
    for z in range(11):
        magma = x > 6 and z < 4
        b[(x, 0, z)] = ('minecraft:magma_block',) if magma else (P + 'musgo_luz',) if x < 7 or z > 7 else (R,)
        if not magma and (x * 7 + z * 11) % 6 == 0 and abs(x - 5) + abs(z - 5) > 3:
            b[(x, 1, z)] = (P + ('flor_farol' if (x + z) % 2 else 'hierba_luz'),)
        if 2 <= x <= 8 and 2 <= z <= 8:
            b[(x, 11, z)] = b[(x, 12, z)] = ('minecraft:bedrock',)
            b[(x, 13, z)] = ('minecraft:deepslate', {'axis': 'y'})
for x0, z0, alto, c in ((1, 9, 6, 'azul'), (1, 2, 4, 'violeta')):      # las setas
    for y in range(1, alto):
        b[(x0, y, z0)] = (P + 'tallo_seta', {'axis': 'y'})
    for dx in range(-1, 2):
        for dz in range(-1, 2):
            b[(x0 + dx, alto, z0 + dz)] = (P + 'sombrero_' + c,)
            if (dx or dz) and dx * dz == 0 and c == 'azul':
                b[(x0 + dx, alto - 1, z0 + dz)] = (P + 'liana_luz', {'punta': 'true'})
    b[(x0, alto + 1, z0)] = (P + 'sombrero_' + c,)
for x0, z0, alto, c in ((9, 9, 7, 'rosa'), (8, 10, 4, 'rosa'), (10, 7, 5, 'ambar')):
    for y in range(1, alto + 1):
        b[(x0, y, z0)] = GEMA(c)
        if y < alto - 2 and x0 == 9:
            b[(x0 + 1, y, z0)] = b[(x0, y, z0 + 1)] = b[(x0 + 1, y, z0 + 1)] = GEMA(c)
build('centro_tierra', 14, b, lado=11)
b = {(x, 0, z): ('minecraft:calcite',) if 3.5 < ((x - 6) ** 2 + (z - 6) ** 2) ** 0.5 < 4.7 else ('minecraft:smooth_basalt',) if (x * 7 + z * 5) % 4 == 0 else (R,) for x in range(13) for z in range(13)}
for x0, z0, c in ((11, 7, 'azul'), (6, 11, 'verde'), (11, 1, 'ambar'), (1, 11, 'rosa')):
    for y in range(1, 6):
        for dx in (0, 1):
            for dz in (0, 1):
                if y < 4 or (dx + dz == 0) or (y == 4 and dx == 0):
                    b[(x0 + dx, y, z0 + dz)] = GEMA(c)
b[(6, 1, 6)] = (P + 'capullo_cristal',)
build('escorpion', 8, b, lado=13)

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

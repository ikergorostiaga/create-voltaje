"""Estructuras de las escenas Ponder de Voltaje: Enjambre.  python3 herramientas/ponder/estructuras_enjambre.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'enjambre', 'src', 'main', 'resources', 'assets', 'voltaje_enjambre', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_enjambre:'
AIRE = ('minecraft:air',)


def suelo(lado, a='minecraft:polished_andesite', b='minecraft:smooth_stone'):
    return {(x, 0, z): ((a if (x + z) % 2 else b),) for x in range(lado) for z in range(lado)}


b = suelo(7, 'minecraft:blackstone', 'minecraft:smooth_basalt')
b[(3, 1, 4)] = (P + 'capsula_estrellada', {'facing': 'north'}, {'id': P + 'capsula_estrellada'})
for q in ((1, 1, 5), (5, 1, 3), (6, 1, 5)):
    b[q] = (P + 'aleacion_viva',)
b[(6, 5, 6)] = AIRE
build('despertar', 6, b, lado=7)
b = suelo(5)
b[(2, 1, 3)] = ('minecraft:gold_block',); b[(2, 2, 3)] = ('minecraft:iron_block',); b[(1, 1, 3)] = ('minecraft:oak_log', {'axis': 'y'}); b[(1, 2, 3)] = ('minecraft:oak_log', {'axis': 'y'}); b[(3, 1, 3)] = ('minecraft:diamond_ore',); b[(3, 2, 3)] = ('minecraft:stone',)
b[(4, 4, 4)] = AIRE
build('absorber', 5, b, lado=5)
b = suelo(9, 'minecraft:stone', 'minecraft:stone_bricks')
b[(8, 5, 8)] = AIRE
build('ataques', 6, b, lado=9)
b = suelo(7, 'minecraft:polished_deepslate', 'minecraft:deepslate_tiles')
for x in range(7):
    # de cristal por arriba, para que se vea lo que pasa detrás
    b[(x, 1, 3)] = ('minecraft:stone_bricks',) if x != 3 else ('minecraft:stone_brick_slab', {'type': 'top', 'waterlogged': 'false'})
    b[(x, 2, 3)] = ('minecraft:glass',)
b[(6, 5, 6)] = AIRE
build('formas', 6, b, lado=7)
b = suelo(9, 'minecraft:grass_block', 'minecraft:moss_block')
b[(8, 5, 8)] = AIRE
build('nube', 6, b, lado=9)

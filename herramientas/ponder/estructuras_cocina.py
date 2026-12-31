"""Estructuras de las escenas Ponder de Voltaje: Cocina.  python3 herramientas/ponder/estructuras_cocina.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'cocina', 'src', 'main', 'resources', 'assets', 'voltaje_cocina', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_cocina:'
maq = lambda n, cara='north': (P + n, {'facing': cara, 'activa': 'false'}, {'id': P + n})
ENC = (P + 'encimera', {'facing': 'north'}, {'id': P + 'encimera'})
mesa = lambda color='red': (P + 'mesa', {'color': color}, {'id': P + 'mesa'})
silla = lambda cara, color='red': (P + 'silla', {'facing': cara, 'color': color})
LAMP = lambda: (P + 'lampara_comedor', {'facing': 'north'})
AZU, DAM, AIRE = (P + 'azulejo_cocina',), (P + 'suelo_damero',), ('minecraft:air',)
COFRE = ('minecraft:chest', {'facing': 'north', 'type': 'single', 'waterlogged': 'false'}, {'id': 'minecraft:chest'})


def suelo(lado, dentro=lambda x, z: True):
    return {(x, 0, z): DAM if dentro(x, z) else ('minecraft:spruce_planks',) for x in range(lado) for z in range(lado)}


b = suelo(5)
b[(2, 1, 2)] = ENC
b[(4, 3, 4)] = AIRE
build('encimera', 4, b, lado=5)

b = suelo(7)
b[(3, 1, 3)], b[(1, 1, 3)], b[(5, 1, 3)] = maq('cocina_electrica'), maq('freidora'), maq('horno_pizza')
b[(2, 1, 3)] = b[(4, 1, 3)] = ENC
for x in range(7):
    b[(x, 1, 5)] = b[(x, 2, 5)] = AZU
b[(6, 4, 6)] = AIRE
build('fuego', 5, b, lado=7)

b = suelo(9, lambda x, z: x < 3)
b[(1, 1, 2)] = maq('caja_registradora')
for z, sillas in ((3, ((4, 'east'), (6, 'west'))), (6, ((4, 'east'), (6, 'west')))):
    b[(5, 1, z)] = mesa()
    for x, cara in sillas:
        b[(x, 1, z)] = silla(cara)
for x in range(3):
    for y in range(1, 5):
        b[(x, y, 8)] = AZU
b[(1, 3, 7)] = (P + 'pantalla_pedidos', {'facing': 'north'}, {'id': P + 'pantalla_pedidos'})
b[(0, 1, 7)] = b[(1, 1, 7)] = b[(2, 1, 7)] = ENC
b[(8, 5, 8)] = AIRE
build('restaurante', 6, b, lado=9)

b = suelo(9, lambda x, z: z > 2)
b[(3, 1, 5)], b[(5, 1, 5)], b[(2, 1, 5)], b[(1, 1, 5)] = maq('robot_cocinero'), maq('pase'), COFRE, COFRE
b[(4, 1, 1)], b[(3, 1, 1)], b[(5, 1, 1)] = mesa(), silla('east'), silla('west')
for x in range(1, 7):
    for y in (1, 2, 3):
        b[(x, y, 7)] = AZU
b[(8, 5, 8)] = AIRE
build('robots', 6, b, lado=9)

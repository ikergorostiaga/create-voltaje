"""Estructuras de las escenas Ponder de la v0.22: python3 estructuras_v22.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)
La cámara mira desde el noroeste: lo que se quiera ver de frente, mirando al norte."""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, bat, cofre  # noqa: E402

# Una casita de 3x3x3 y, detrás, la base que la construye
b = {(4, 1, 5): bat('west'), (3, 1, 5): ('voltaje:base_constructora', {'activa': 'false', 'facing': 'north'}), (2, 1, 5): cofre()}
for x in range(2, 5):
    for z in range(1, 4):
        borde = x != 3 or z != 2
        esquina = x != 3 and z != 2
        if borde:
            b[(x, 1, z)] = ('minecraft:oak_log', {'axis': 'y'}) if esquina else ('minecraft:bricks',)
            b[(x, 2, z)] = ('minecraft:oak_log', {'axis': 'y'}) if esquina else ('minecraft:light_blue_stained_glass',)
        b[(x, 3, z)] = ('minecraft:dark_oak_slab', {'type': 'bottom', 'waterlogged': 'false'}) if borde else ('minecraft:dark_oak_planks',)
b[(5, 1, 5)] = ('minecraft:air',)
build('base_constructora', 5, b, lado=7)

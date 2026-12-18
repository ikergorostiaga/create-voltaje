"""Estructuras de las escenas Ponder de la v0.18: python3 estructuras_v18.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, maq  # noqa: E402

AGUA = ('minecraft:water', {'level': '0'})
CRISTAL = ('minecraft:glass',)

# Yunque eléctrico, hormigonera y compactador: batería al oeste y cofre al este
build('yunque_electrico', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('yunque_electrico'), (3, 1, 2): cofre('west')})
build('compactador', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('compactador'), (3, 1, 2): cofre('west')})
# La hormigonera, con una fuente de agua al norte metida entre cristales
build('hormigonera', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('hormigonera'), (3, 1, 2): cofre('west'),
                         (2, 1, 1): AGUA, (1, 1, 1): CRISTAL, (3, 1, 1): CRISTAL, (2, 1, 0): CRISTAL})


def colmena(f):
    return ('minecraft:beehive', {'facing': f, 'honey_level': '5'})


# Apicultor con dos colmenas llenas al norte
build('apicultor', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('apicultor'), (3, 1, 2): cofre('west'),
                       (0, 1, 0): colmena('south'), (4, 1, 0): colmena('south')})

# Cultivador de amatista entre bloques de amatista brotante con racimos encima
b = {(1, 1, 2): bat('east'), (2, 1, 2): maq('cultivador_amatista')}
for (x, z) in ((0, 0), (4, 0), (0, 4), (4, 4)):
    b[(x, 1, z)] = ('minecraft:budding_amethyst',)
for (x, z) in ((1, 0), (0, 1), (3, 4), (4, 3)):
    b[(x, 1, z)] = ('minecraft:amethyst_block',)
b[(0, 2, 0)] = ('minecraft:amethyst_cluster', {'facing': 'up', 'waterlogged': 'false'})
b[(4, 2, 4)] = ('minecraft:amethyst_cluster', {'facing': 'up', 'waterlogged': 'false'})
b[(4, 2, 0)] = ('minecraft:medium_amethyst_bud', {'facing': 'up', 'waterlogged': 'false'})
b[(0, 2, 4)] = ('minecraft:small_amethyst_bud', {'facing': 'up', 'waterlogged': 'false'})
build('cultivador_amatista', 2, b)

# Ventana de 3x3 de cristal inteligente con una palanca al lado
b = {(x, y, 2): ('voltaje:cristal_inteligente', {'opaco': 'false', 'powered': 'false'}) for x in range(1, 4) for y in range(1, 4)}
b[(0, 1, 2)] = ('minecraft:lever', {'face': 'floor', 'facing': 'east', 'powered': 'false'})
build('cristal_inteligente', 3, b)

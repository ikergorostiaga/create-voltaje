"""Estructuras de las escenas Ponder de la v0.21: python3 estructuras_v21.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)
La cámara mira desde el noroeste: lo que se quiera ver de frente, mirando al norte."""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, bat  # noqa: E402

frente = lambda n, **mas: ('voltaje:' + n, dict({'activa': 'false', 'facing': 'north'}, **mas))

# Una pista de aterrizaje de 9x9, con su raya en medio de donde va la avioneta. El bloque de aire del fondo da el alto
b = {(x, 0, z): ('minecraft:gray_concrete',) for x in range(1, 5) for z in range(9)}
for z in range(9):
    b[(0, 0, z)] = ('minecraft:smooth_stone',)
    b[(5, 0, z)] = ('minecraft:smooth_stone',)
for x, z in ((2, 0), (2, 1), (2, 3), (2, 4), (2, 6), (2, 7)):
    b[(x, 0, z)] = ('minecraft:white_concrete',)
b[(7, 1, 4)] = ('voltaje:poste_carga', {'activa': 'false'})
b[(8, 1, 4)] = bat('west')
b[(8, 6, 8)] = ('minecraft:air',)
build('avioneta', 7, b, lado=9)
build('maquina_recreativa', 4, {(3, 1, 2): bat('west'), (2, 1, 2): frente('maquina_recreativa', half='lower'), (2, 2, 2): frente('maquina_recreativa', half='upper'),
                                (1, 1, 2): ('minecraft:redstone_lamp', {'lit': 'false'})})

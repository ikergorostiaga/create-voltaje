"""Estructuras de las escenas Ponder de la v0.19: python3 estructuras_v19.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, maq  # noqa: E402

AGUA = ('minecraft:water', {'level': '0'})
CRISTAL = ('minecraft:glass',)

# Ventilador y mezcladora: batería al oeste, cofre al este y agua al norte entre cristales
for n in ('ventilador_electrico', 'mezcladora_electrica'):
    build(n, 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq(n), (3, 1, 2): cofre('west'),
                 (2, 1, 1): AGUA, (1, 1, 1): CRISTAL, (3, 1, 1): CRISTAL, (2, 1, 0): CRISTAL})
build('prensa_electrica', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('prensa_electrica'), (3, 1, 2): cofre('west')})


def orientada(n, f):
    return ('voltaje:' + n, {'activa': 'false', 'facing': f})


# Rompedor mirando al este con piedra delante y cofre al sur
build('rompedor_bloques', 2, {(1, 1, 2): bat('east'), (2, 1, 2): orientada('rompedor_bloques', 'east'),
                              (3, 1, 2): ('minecraft:stone',), (2, 1, 3): cofre('north')})
# Colocador mirando al este con el hueco libre delante
build('colocador_bloques', 2, {(1, 1, 2): bat('east'), (2, 1, 2): orientada('colocador_bloques', 'east')})
# Papelera con una tolva encima
build('papelera_electrica', 3, {(1, 1, 2): bat('east'), (2, 1, 2): maq('papelera_electrica'),
                                (2, 2, 2): ('minecraft:hopper', {'facing': 'down', 'enabled': 'true'})})
# Trampolín
build('trampolin', 2, {(1, 1, 2): bat('east'), (2, 1, 2): ('voltaje:trampolin', {'activa': 'false', 'altura': '2'})})
# Pista de 3 bloques hacia el este con la batería al principio
b = {(0, 1, 2): bat('east')}
for x in (1, 2, 3):
    b[(x, 1, 2)] = ('voltaje:pista_aceleracion', {'activa': 'false', 'facing': 'east'})
build('pista_aceleracion', 2, b)
# Pantalla LED de 3x2 en una pared de piedra al fondo, mirando al norte (hacia la cámara)
b = {}
for x in range(0, 5):
    for y in (1, 2, 3):
        b[(x, y, 4)] = ('minecraft:polished_andesite',)
for x in (1, 2, 3):
    for y in (1, 2):
        b[(x, y, 3)] = ('voltaje:pantalla_led', {'activa': 'false', 'facing': 'north'})
build('pantalla_led', 5, b)
# Foco mirando hacia arriba
build('foco', 2, {(1, 1, 2): bat('east'), (2, 1, 2): ('voltaje:foco', {'activa': 'false', 'facing': 'up'})})

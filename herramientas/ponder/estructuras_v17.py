"""Estructuras de las escenas Ponder de la v0.17: python3 estructuras_v17.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, maq  # noqa: E402

AGUA = ('minecraft:water', {'level': '0'})

# Pescador rodeado de agua, con su cofre al sur y una batería encima
b = {(x, 1, z): AGUA for x in range(5) for z in range(5)}
b[(2, 1, 2)] = maq('pescador'); b[(2, 1, 3)] = cofre('north'); b[(2, 2, 2)] = bat('down')
build('pescador', 3, b)

# Desencantador y comerciante: batería al oeste y cofre al este
build('desencantador', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('desencantador'), (3, 1, 2): cofre('west')})
build('comerciante', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('comerciante'), (3, 1, 2): cofre('west')})


def puerto(n, f):
    return ('voltaje:' + n, {'activa': 'false', 'facing': f})


# Importador (cofre -> red) a un lado de la terminal y exportador (red -> cofre) al otro
build('puertos_red', 2, {(0, 1, 2): cofre('east'), (1, 1, 2): puerto('importador_red', 'west'), (2, 1, 2): maq('terminal_red'),
                         (3, 1, 2): puerto('exportador_red', 'east'), (4, 1, 2): cofre('west'),
                         (1, 1, 1): bat('south'), (2, 1, 1): bat('south'), (3, 1, 1): bat('south')})


def puerta(mitad):
    return ('voltaje:puerta_codigo', {'facing': 'east', 'half': mitad, 'hinge': 'left', 'open': 'false', 'powered': 'false'})


# Caja fuerte (frente al oeste, que es lo que se ve) y puerta con código
build('seguridad', 3, {(1, 1, 2): ('voltaje:caja_fuerte', {'facing': 'west'}), (3, 1, 2): puerta('lower'),
                       (3, 2, 2): puerta('upper')})

# Mesa holográfica con su batería
build('mesa_holografica', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('mesa_holografica')})

# Iluminador con su batería
build('iluminador', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('iluminador')})

# Electroimán (v0.17.1: atrae bichos) con su batería detrás
build('electroiman', 2, {(2, 1, 2): ('voltaje:electroiman',), (2, 1, 3): bat('north')})

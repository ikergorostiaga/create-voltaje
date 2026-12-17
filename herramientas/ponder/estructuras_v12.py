"""Estructuras de las escenas Ponder de la v0.12: python3 estructuras_v12.py ../../src/main/resources/assets/voltaje/ponder"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, maq, cofre, bat  # noqa: E402  (al importarse vuelve a escribir las de la v0.10)

D6 = ('north', 'south', 'east', 'west', 'up', 'down')
cable = lambda **c: ('voltaje:cable', {d: c.get(d, 'false') for d in D6})

build('horno_arco', 3, {(2, 1, 2): maq('horno_arco'), (2, 2, 2): cofre(), (2, 1, 3): bat('north'),
                        (1, 1, 2): cofre('east')})

# Relé y disyuntor en una línea de cable: batería al oeste, lámpara al este
inter = {(0, 1, 1): ('voltaje:bateria', {'carga': '4', 'facing': 'east'}),
         (1, 1, 1): cable(west='true', east='true'),
         (2, 1, 1): ('voltaje:rele', {'facing': 'east', 'cerrado': 'false'}),
         (3, 1, 1): cable(west='true', east='true'),
         (4, 1, 1): ('voltaje:lampara_electrica', {'lit': 'false'}),
         (2, 1, 0): ('minecraft:lever', {'face': 'floor', 'facing': 'north', 'powered': 'false'}),
         (0, 1, 3): ('voltaje:bateria', {'carga': '4', 'facing': 'east'}),
         (1, 1, 3): cable(west='true', east='true'),
         (2, 1, 3): ('voltaje:disyuntor', {'facing': 'east', 'cerrado': 'true'}),
         (3, 1, 3): cable(west='true', east='true'),
         (4, 1, 3): ('voltaje:lampara_electrica', {'lit': 'true'})}
build('interruptores', 2, inter)

build('torreta', 3, {(2, 1, 2): ('voltaje:torreta_laser',), (2, 1, 3): bat('north')})
build('congelador', 3, {(2, 1, 2): maq('congelador'), (2, 1, 3): bat('north'), (2, 2, 2): cofre(),
                        (1, 1, 2): ('minecraft:water', {'level': '0'})})
build('replicador', 3, {(2, 1, 2): maq('replicador'), (2, 1, 3): bat('north'), (2, 2, 2): cofre()})

# Drones: emisora al oeste con su cofre, receptora al este con el suyo
dr = {(0, 1, 2): ('voltaje:plataforma_drones', {'emisora': 'true'}), (0, 1, 1): cofre(),
      (0, 1, 3): bat('north'),
      (4, 1, 2): ('voltaje:plataforma_drones', {'emisora': 'false'}), (4, 1, 1): cofre()}
build('drones', 3, dr)

# Neón: una fila de tubos tumbados conectados a una batería
neo = {(0, 1, 2): ('voltaje:bateria', {'carga': '4', 'facing': 'east'})}
for x, c in zip(range(1, 5), ('rojo', 'azul_claro', 'lima', 'magenta')):
    neo[(x, 1, 2)] = ('voltaje:neon_' + c, {'axis': 'x', 'encendido': 'false'})
for y, c in zip(range(2, 4), ('amarillo', 'naranja')):
    neo[(4, y, 2)] = ('voltaje:neon_' + c, {'axis': 'y', 'encendido': 'false'})
build('neon', 4, neo)

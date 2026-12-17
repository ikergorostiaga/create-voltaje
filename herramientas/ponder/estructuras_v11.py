"""Estructuras de las escenas Ponder de la v0.11: python3 estructuras_v11.py ../../src/main/resources/assets/voltaje/ponder"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, maq, cofre, bat  # noqa: E402  (al importarse vuelve a escribir las de la v0.10)

# Ascensor: pared de ladrillo al sur (z=4), raíl en x=2 subiendo por ella, cabina delante.
pared = ('minecraft:stone_bricks',)
asc = {}
for y in range(1, 6):
    for x in range(5):
        asc[(x, y, 4)] = pared
    asc[(2, y, 3)] = ('voltaje:rail_ascensor', {'facing': 'north'})
for (x, y) in ((1, 1), (1, 4)):
    asc[(x, y, 3)] = ('voltaje:sensor_piso', {'activo': 'true' if y == 1 else 'false', 'llamada': 'false'})
asc[(0, 1, 3)] = ('minecraft:stone_button', {'face': 'wall', 'facing': 'west', 'powered': 'false'})
asc[(0, 4, 3)] = ('minecraft:stone_button', {'face': 'wall', 'facing': 'west', 'powered': 'false'})
# cabina: suelo de chapa delante del raíl con el motor pegado al raíl
for x in (1, 2, 3):
    for z in (0, 1, 2):
        if (x, z) != (2, 2):
            asc[(x, 1, z)] = ('minecraft:iron_block',)
asc[(2, 1, 2)] = ('voltaje:motor_ascensor', {'facing': 'south'})
asc[(3, 2, 0)] = ('voltaje:botonera', {'face': 'floor', 'facing': 'north'})
build('ascensor', 6, asc)

# Reactor: cubo de 3x3x3 (x 1..3, y 1..3, z 1..3) con el controlador en el centro de la cara norte
rea = {}
for x in range(1, 4):
    for y in range(1, 4):
        for z in range(1, 4):
            if (x, y, z) == (2, 2, 2):
                continue
            centro_cara = [x == 2, y == 2, z == 2].count(True) == 2
            rea[(x, y, z)] = ('voltaje:reactor_cristal',) if centro_cara else ('voltaje:reactor_carcasa',)
rea[(2, 2, 1)] = ('voltaje:reactor_controlador', {'facing': 'north', 'formado': 'false', 'activa': 'false'})
rea[(0, 2, 2)] = maq('electrolizador')
rea[(4, 2, 2)] = ('voltaje:bateria', {'carga': '2', 'facing': 'west'})
build('reactor', 4, rea)

build('invernadero', 3, {(2, 1, 2): maq('invernadero'), (2, 2, 2): cofre(), (2, 1, 3): bat('north')})
build('reciclador', 3, {(2, 1, 2): maq('reciclador'), (2, 2, 2): cofre(), (2, 1, 3): bat('north'),
                        (1, 1, 2): cofre('east')})
build('escudo', 2, {(2, 1, 2): maq('escudo'), (2, 1, 3): bat('north')})
cable = lambda **c: ('voltaje:cable', {d: c.get(d, 'false') for d in ('north', 'south', 'east', 'west', 'up', 'down')})
build('terminal', 2, {(1, 1, 2): ('voltaje:terminal', {'facing': 'north'}), (2, 1, 2): cable(west='true', east='true', south='true'),
                      (3, 1, 2): ('voltaje:bateria', {'carga': '3', 'facing': 'west'}),
                      (2, 1, 3): ('voltaje:panel_solar',)})
build('mejoras', 2, {(2, 1, 2): maq('cosechadora'), (2, 1, 3): bat('north')})

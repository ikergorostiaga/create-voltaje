"""Estructuras de las escenas Ponder de Voltaje: Cromo.  python3 herramientas/ponder/estructuras_cromo.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import I, bat, build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'cromo', 'src', 'main', 'resources', 'assets', 'voltaje_cromo', 'ponder'))
os.makedirs(e10.out, exist_ok=True)

sillon = lambda parte: ('voltaje_cromo:sillon_operaciones', {'facing': 'south', 'parte': parte}, {'id': 'voltaje_cromo:sillon_operaciones', 'Energia': I(400000)})
CABLE = ('voltaje:cable', {})
build('sillon_operaciones', 4, {(2, 1, 1): sillon('pies'), (2, 1, 2): ('voltaje_cromo:sillon_operaciones', {'facing': 'south', 'parte': 'cabecera'}), (3, 1, 2): CABLE, (4, 1, 2): CABLE, (4, 1, 3): bat('north')})
build('vivir_con_cromo', 4, {(4, 3, 4): ('minecraft:air',)})
b = {(x, y, 4): ('minecraft:cyan_concrete',) if y == 3 else ('minecraft:polished_deepslate',) if y in (1, 4) else ('minecraft:deepslate_tiles',) for x in range(5) for y in range(1, 5)}
build('piernas_titanio', 6, b)
build('calidades', 4, {(2, 1, 2): ('minecraft:smithing_table',), (3, 1, 3): ('voltaje_cromo:bloque_cromo',), (4, 1, 4): ('voltaje_cromo:bloque_cromo',), (4, 2, 4): ('voltaje_cromo:bloque_cromo',), (4, 1, 3): ('voltaje_cromo:bloque_cromo',)})
build('armas_brazos', 4, {(3, 1, 2): ('minecraft:stone',), (3, 2, 2): ('minecraft:stone',), (4, 3, 4): ('minecraft:air',)})
pared = {(x, y, 4): ('minecraft:cyan_concrete',) if y == 3 else ('minecraft:polished_deepslate',) for x in range(5) for y in range(1, 4)}
for y, mitad in ((1, 'lower'), (2, 'upper')):
    pared[(2, y, 4)] = ('minecraft:iron_door', {'facing': 'south', 'half': mitad, 'hinge': 'left', 'open': 'false', 'powered': 'false'})
build('cerebro', 4, pared)
build('moto_neon', 4, {(x, 0, z): ('minecraft:black_concrete',) if 5 < (x - 4) ** 2 + (z - 4) ** 2 < 18 else ('minecraft:gray_concrete',) for x in range(9) for z in range(9)}, lado=9)

# la ciudad: un tejado para los aerocoches y un trozo de calle con su tienda
N = lambda c: (f'voltaje_cromo:luz_neon_{c}', {})
b = {(x, 0, z): ('voltaje_cromo:panel_ciudad', {}) for x in range(9) for z in range(9)}
for x in range(9):
    for z in range(9):
        r = max(abs(x - 4), abs(z - 4))
        if r == 4:
            b[(x, 0, z)] = N('cian') if (x + z) % 4 else N('rosa')
        elif r < 3:
            b[(x, 0, z)] = ('voltaje_cromo:asfalto', {'dibujo': '0'})
build('aerocoche', 4, b, lado=9)
b = {(x, 0, z): ('voltaje_cromo:asfalto', {'dibujo': '2' if x == 0 else '0'}) if x < 5 else ('voltaje_cromo:acera_ciudad', {}) for x in range(9) for z in range(9)}
for x in range(5, 9):
    b[(x, 0, 5)] = b[(x, 0, 6)]
for x in range(4, 9):       # la fachada, al fondo
    for y in range(1, 7):
        b[(x, y, 8)] = N('rosa') if y == 3 else ('voltaje_cromo:ventana_oficina' if y in (4, 5) else 'voltaje_cromo:panel_ciudad', {})
    b[(x, 1, 8)] = ('voltaje_cromo:ventana_nave', {}) if x in (5, 6) else ('voltaje_cromo:panel_ciudad', {})
b[(7, 1, 7)] = ('voltaje_cromo:cajero', {'facing': 'north'})
b[(8, 1, 7)] = ('voltaje_cromo:maquina_bebidas', {'facing': 'north'})
b[(6, 4, 7)] = ('voltaje_cromo:anuncio', {'facing': 'north', 'suelo': 'false'}, {'id': 'voltaje_cromo:anuncio', 'Cual': I(7), 'Ancho': I(4), 'Alto': I(2)})
build('ciudad_neon', 7, b, lado=9)

# el ciberespacio: el sillón con su batería, y una sala con su muro, su nodo y la salida
red = lambda parte: ('voltaje_cromo:sillon_inmersion', {'facing': 'south', 'parte': parte}, *([{'id': 'voltaje_cromo:sillon_inmersion', 'Energia': I(800000)}] if parte == 'pies' else []))
build('sillon_inmersion', 4, {(2, 1, 1): red('pies'), (2, 1, 2): red('cabecera'), (3, 1, 2): CABLE, (4, 1, 2): CABLE, (4, 1, 3): bat('north')})
b = {}
for x in range(9):
    for z in range(9):
        r = max(abs(x - 4), abs(z - 4))
        b[(x, 0, z)] = ('voltaje_cromo:luz_red_azul', {}) if r == 4 and (x + z) % 4 == 0 else ('voltaje_cromo:red_azul', {})
for x in range(9):
    for y in range(1, 5):
        b[(x, y, 8)] = ('voltaje_cromo:muro_fuego', {}) if 3 <= x <= 5 and y < 4 else ('voltaje_cromo:luz_red_azul', {}) if x in (2, 6) or 3 <= x <= 5 else ('voltaje_cromo:cubo_datos', {})
b[(7, 1, 5)] = ('voltaje_cromo:nodo_datos', {'boveda': 'false', 'vacio': 'false'})
b[(2, 1, 6)] = ('voltaje_cromo:salida_red', {})
build('servidor_red', 5, b, lado=9)

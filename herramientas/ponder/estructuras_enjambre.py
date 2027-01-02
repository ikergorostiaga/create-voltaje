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
b = suelo(7, 'minecraft:stone', 'minecraft:andesite')
for q, n in (((5, 1, 5), 'iron_ore'), ((6, 1, 5), 'stone'), ((6, 1, 6), 'stone'), ((5, 1, 6), 'gold_ore'), ((6, 2, 6), 'stone'), ((6, 1, 4), 'cobblestone')):
    b[q] = ('minecraft:' + n,)
b[(6, 5, 6)] = AIRE
build('crias', 6, b, lado=7)
b = suelo(9, 'minecraft:polished_deepslate', 'minecraft:deepslate_tiles')
b[(4, 1, 5)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 1, 'Masa': 60.0})
for x in range(5, 9):
    b[(x, 1, 5)] = ('voltaje:cable', {})
for x in range(9):
    for z in range(9):
        d = ((x - 4) ** 2 + (z - 5) ** 2) ** 0.5
        if 0.5 < d < 3.7 and not (z == 5 and x > 4) and (x * 7 + z * 3) % 5:
            b[(x, 1, z)] = (P + 'manto',)
b[(8, 7, 8)] = AIRE
build('nido', 8, b, lado=9)
b = suelo(9, 'minecraft:stone', 'minecraft:stone_bricks')
MANTO = (P + 'manto',)
for x in range(4, 9):
    for z in range(4, 9):
        if (x, z) not in ((4, 4), (8, 8), (4, 8), (8, 4)):
            b[(x, 1, z)] = MANTO
for x in range(1, 4):
    for z in range(5, 8):
        b[(x, 1, z)] = MANTO
for z in range(1, 4):
    b[(5, 1, z)] = b[(6, 1, z)] = MANTO
b[(6, 1, 6)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 1, 'Masa': 160.0})
b[(2, 1, 6)] = (P + 'extractor', {}, {'id': P + 'extractor'})
b[(6, 1, 2)] = (P + 'manantial', {}, {'id': P + 'manantial'})
b[(7, 1, 2)] = ('create:fluid_tank', {'bottom': 'true', 'top': 'true', 'shape': 'window', 'light_level': '0'}, {'id': 'create:fluid_tank'})
b[(8, 7, 8)] = AIRE
build('base', 8, b, lado=9)
b = suelo(9, 'minecraft:stone', 'minecraft:stone_bricks')
for x in range(9):
    for z in range(9):
        if (x - 3) ** 2 + (z - 3) ** 2 < 11 or (x - 7) ** 2 + (z - 7) ** 2 < 6 or (z in (6, 7) and 2 < x < 8):
            b[(x, 1, z)] = MANTO
b[(7, 1, 7)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 2, 'Masa': 300.0})
b[(3, 1, 3)] = (P + 'fabrica', {}, {'id': P + 'fabrica'})
b[(8, 7, 8)] = AIRE
build('fabrica', 8, b, lado=9)
b = suelo(9, 'minecraft:stone', 'minecraft:stone_bricks')
for x in range(2, 9):
    for z in range(6, 9):
        b[(x, 1, z)] = MANTO
for x in range(6, 9):
    for z in range(2, 6):
        b[(x, 1, z)] = MANTO
b[(7, 1, 7)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 2, 'Masa': 300.0})
b[(3, 1, 7)] = (P + 'estomago', {}, {'id': P + 'estomago'})
b[(7, 1, 3)] = (P + 'hormiguero', {}, {'id': P + 'hormiguero'})
b[(1, 1, 4)] = b[(5, 1, 0)] = ('minecraft:chest', {'facing': 'north', 'type': 'single'}, {'id': 'minecraft:chest'})
for z in range(0, 5):      # un murete en medio, para que lo escalen
    b[(3, 1, z)] = ('minecraft:bricks',)
    b[(3, 2, z)] = ('minecraft:bricks',)
b[(8, 7, 8)] = AIRE
build('hormigas', 8, b, lado=9)
b = suelo(9, 'minecraft:stone', 'minecraft:stone_bricks')
for x in range(2, 9):
    for z in range(2, 9):
        if (x - 6) ** 2 + (z - 6) ** 2 < 9 or (x - 3) ** 2 + (z - 5) ** 2 < 3 or (x - 6) ** 2 + (z - 3) ** 2 < 3:
            b[(x, 1, z)] = MANTO
b[(6, 1, 6)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 2, 'Masa': 300.0})
b[(3, 1, 5)] = (P + 'tentaculo', {}, {'id': P + 'tentaculo'})
b[(6, 1, 3)] = (P + 'escupidor', {}, {'id': P + 'escupidor'})
for x in range(9):
    for y in range(1, 4):
        b[(x, y, 1)] = (P + 'muro_vivo', {'brote': '3'})
for x in (4, 5):
    for y in (1, 2):
        b[(x, y, 1)] = (P + 'puerta_viva', {'axis': 'z', 'open': 'false'}, {'id': P + 'puerta_viva'})
b[(8, 7, 8)] = AIRE
build('defensas', 8, b, lado=9)
b = suelo(9, 'minecraft:grass_block', 'minecraft:moss_block')
b[(8, 7, 8)] = AIRE
build('cazadores', 8, b, lado=9)
b = suelo(11, P + 'costra', P + 'costra')
for k in range(1, 8):
    for x, z in ((7 - k, 8), (7 + k, 8), (7, 8 - k), (7 - k, 8 - k)):
        if 0 <= x < 11 and 0 <= z < 11:
            b[(x, 0, z)] = (P + 'vena',)
for x in range(5, 10):
    for z in range(6, 11):
        if abs(x - 7) + abs(z - 8) < 3:
            b[(x, 1, z)] = (P + 'costra',)
b[(7, 2, 8)] = (P + 'corazon_colmena', {'late': 'true'}, {'id': P + 'corazon_colmena'})
for x, z, h in ((10, 4, 5), (3, 10, 6), (10, 10, 4)):
    for y in range(1, h):
        b[(x, y, z)] = (P + ('vena' if y == h - 1 else 'costra'),)
b[(10, 9, 10)] = AIRE
build('reina', 10, b, lado=11)

b = suelo(11, 'minecraft:stone', 'minecraft:stone_bricks')
for x in range(11):
    for z in range(11):
        if (x - 5) ** 2 + (z - 5) ** 2 < 10 or (x - 8) ** 2 + (z - 8) ** 2 < 8:
            b[(x, 1, z)] = MANTO
b[(8, 1, 8)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 3, 'Masa': 600.0})
b[(5, 1, 5)] = (P + 'trono', {}, {'id': P + 'trono'})
b[(2, 1, 0)] = ('minecraft:iron_ore',)
b[(10, 8, 10)] = AIRE
build('trono', 9, b, lado=11)
b = suelo(27, 'minecraft:grass_block', 'minecraft:grass_block')
for x in range(27):
    for z in range(27):
        if (x - 13) ** 2 + (z - 13) ** 2 < 50:
            b[(x, 1, z)] = MANTO
b[(13, 1, 13)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 4, 'Masa': 1200.0})
b[(26, 16, 26)] = AIRE
build('gigante', 17, b, lado=27)
b = suelo(13, 'minecraft:grass_block', 'minecraft:moss_block')
for x in range(13):
    for z in range(13):
        if (x - 9) ** 2 + (z - 9) ** 2 < 10:
            b[(x, 1, z)] = MANTO
        if (x - 3) ** 2 + (z - 3) ** 2 < 8:
            b[(x, 1, z)] = (P + 'manto_rival',)
b[(9, 1, 9)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 3, 'Masa': 600.0})
b[(3, 1, 3)] = (P + 'brote_rival', {}, {'id': P + 'brote_rival', 'Edad': 200})
for x in range(2, 6):      # un trozo de la otra colmena, con el corazón apagado
    for z in range(8, 12):
        b[(x, 1, z)] = (P + ('vena' if x == 4 or z == 9 else 'costra'),)
b[(4, 2, 9)] = (P + 'corazon_colmena', {'late': 'false', 'nuestro': 'false'}, {'id': P + 'corazon_colmena'})
for x, z, h in ((2, 11, 6), (5, 11, 4), (2, 8, 4)):
    for y in range(2, h):
        b[(x, y, z)] = (P + ('vena' if y == h - 1 else 'costra'),)
b[(12, 8, 12)] = AIRE
build('guerra', 9, b, lado=13)
b = suelo(23, 'minecraft:grass_block', 'minecraft:grass_block')
for x in range(23):
    for z in range(23):
        if (x - 11) ** 2 + (z - 13) ** 2 < 34:
            b[(x, 1, z)] = MANTO
b[(11, 1, 13)] = (P + 'nido', {}, {'id': P + 'nido', 'Nivel': 4, 'Masa': 900.0})
b[(7, 1, 13)] = (P + 'extractor', {}, {'id': P + 'extractor'})
b[(15, 1, 13)] = (P + 'escupidor', {}, {'id': P + 'escupidor'})
b[(22, 12, 22)] = AIRE
build('andante', 13, b, lado=23)

"""Las escenas de fotos de Voltaje: Enjambre (.github/escena-enjambre): la llegada, el cuerpo, absorber, los ataques y las pantallas, en un mundo llano."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-enjambre')
shutil.rmtree(R, ignore_errors=True)
D = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(D); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El prado del alien para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{D}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
H = 'voltaje_enjambre:'; Y = -60
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
def caja(a, b, c, d, e, g, que, *mas): return f'fill {a} {b} {c} {d} {e} {g} {que}' + (' ' + mas[0] if mas else '')
montar = [
    # un claro con árboles alrededor, para que la cápsula tenga dónde caer
    *[f'place feature minecraft:{t} {x} {Y} {z}' for t, x, z in (('oak', -14, 22), ('birch', 12, 26), ('oak', 20, 14), ('birch', -22, 8), ('oak', -18, -14), ('fancy_oak', 24, -6), ('oak', 6, 34), ('birch', -6, 32))],
    # el museo: una tarima con los dos bloques
    caja(36, Y - 1, -8, 52, Y - 1, 8, 'polished_andesite'), caja(36, Y, 8, 52, Y + 5, 8, 'gray_concrete'), *[caja(x, Y, 7, x, Y + 5, 7, 'polished_deepslate') for x in (36, 44, 52)], caja(38, Y + 4, 7, 42, Y + 4, 7, 'sea_lantern'), caja(46, Y + 4, 7, 50, Y + 4, 7, 'sea_lantern'),
    f'setblock 41 {Y} 3 {H}capsula_estrellada[facing=north]{{Masa:160f}}', *[f'setblock {x} {y} {z} {H}aleacion_viva' for x, y, z in ((46, Y, 3), (47, Y, 3), (47, Y + 1, 3), (48, Y, 4), (49, Y, 3))],
    # lo que se come: un muro de bloques de metal, otro de piedra con vetas y un árbol
    caja(40, Y, 26, 46, Y + 3, 28, 'stone'), *[f'setblock {x} {y} 26 {b}' for x, y, b in ((41, Y + 1, 'iron_block'), (42, Y + 1, 'gold_block'), (43, Y + 1, 'copper_block'), (44, Y + 1, 'diamond_block'), (45, Y + 1, 'redstone_block'), (41, Y + 2, 'amethyst_block'), (43, Y + 2, 'obsidian'), (45, Y + 2, 'slime_block'))],
    # unas rejas, para colarse
    caja(52, Y, 30, 60, Y + 1, 30, 'iron_bars[east=true,west=true]'), caja(51, Y, 30, 51, Y + 2, 30, 'stone_bricks'), caja(61, Y, 30, 61, Y + 2, 30, 'stone_bricks'), caja(51, Y + 2, 30, 61, Y + 2, 30, 'stone_brick_slab'),
    # el campo de los ataques
    caja(64, Y - 1, 10, 92, Y - 1, 46, 'stone_bricks'), caja(64, Y, 47, 92, Y + 6, 47, 'deepslate_bricks')]
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements', 'voltajeEnjambreElegir')), 'gamerule keepInventory true', 'difficulty normal', 'time set 4000', 'weather clear',
  'forceload add -48 -48 111 63', 'schedule function escena:montar2 8s', 'schedule function escena:montado 14s')
f('montar2', *montar)
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
O = lambda q: f'execute as @a run voltaje_enjambre {q}'
SER = lambda q: O(f'ser @s {q}')
MASA = lambda q: O(f'masa @s {q}')
HAB = lambda q, n=9: O(f'habilidad @s {q} {n}')
MAT = lambda q, n=40: O(f'materia @s {q} {n}')
ORDEN = lambda q, d=0: O(f'orden @s {q} {d}')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'kill @e[tag=bicho]', 'kill @e[type=item]']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def pasos(n, *p):
    r = []
    for i, (s, *o) in enumerate(p):
        f(f'e{n}_{i}', *o); r.append(f'schedule function escena:e{n}_{i} {s}s')
    return r
mano = lambda *l: [f'item replace entity @a hotbar.{i} with {q}' for i, q in enumerate(l)]
DIA, TARDE, NOCHE = 'time set 4000', 'time set 12700', 'time set 15000'
bicho = lambda t, x, z, nbt=',NoAI:1b,Rotation:[180f,0f]': f'summon {t} {x} {Y} {z} {{Tags:["bicho"]{nbt}}}'
ALIEN = [N('survival'), SER('nuevo'), SER('alien ya')]
# --- elegir al empezar, caer en la cápsula y formarse
# (la pantalla para el mundo, así que se pregunta después de avisar de la escena)
esc(755, 0, [N('survival'), TARDE, f'tp @a 0.5 {Y} 0.5 0 0'], [SER('nuevo'), 'gamerule voltajeEnjambreElegir true'], 1, 60)
# --- el cuerpo: de delante, de lado y andando; con materias, grande y pequeño
esc(756, 757, [*ALIEN, DIA, f'tp @a 0.5 {Y} 12.5 0 6', MASA(90)], pasos(756, (9, MAT('todas'), HAB('densidad', 3), MASA(300)), (15, HAB('densidad', 5), HAB('filo', 2), HAB('pinchos', 1), MASA(500), ORDEN(3, 2)), (21, MASA(12)), (27, MASA(200), ORDEN(3, 3), ORDEN(4, 1)), (33, NOCHE, ORDEN(3, 0), ORDEN(4, 0))), 4, 42)
# --- absorber: por dentro y por fuera; el modo de tres por tres
esc(757, 758, [*ALIEN, DIA, f'tp @a 43.5 {Y} 24.2 20 12', MASA(60)], pasos(757, (13, f'tp @a 41.9 {Y} 24 0 2'), (24, MAT('todas'), HAB('todas', 1), ORDEN(5, 1), f'tp @a 44.5 {Y} 24 0 2')), 4, 40)
# --- los ataques
FILA = [bicho('husk', 78.5 + a, z) for a, z in ((0, 21), (0.3, 22.6), (-0.3, 24.2), (0.1, 25.8))]
esc(758, 759, [*ALIEN, TARDE, f'tp @a 78.5 {Y} 16.5 0 8', HAB('todas', 9), MASA(150), ORDEN(6, 0), ORDEN(5, 0), *FILA], pasos(758, (9, 'kill @e[tag=bicho]', *FILA), (17, 'kill @e[tag=bicho]', ORDEN(6, 1), bicho('husk', 78.5, 27, ''), 'effect give @e[tag=bicho] slowness 60 9 true'), (29, 'kill @e[tag=bicho]', ORDEN(6, 2), *[bicho('husk', 78.5 + a, 19.4) for a in (-1.6, 0, 1.6)]), (39, 'kill @e[tag=bicho]', *[bicho('husk', 78.5 + a, 19.4) for a in (-1.6, 0, 1.6)])), 4, 50)
# --- las pantallas: el árbol, la rueda
esc(759, 760, [*ALIEN, DIA, f'tp @a 0.5 {Y} 12.5 0 6', MAT('todas', 60), *[HAB(h, n) for h, n in (('densidad', 3), ('garra', 2), ('area', 1), ('filo', 1), ('pinchos', 1), ('agil', 1), ('voracidad', 2), ('vision', 1), ('metabolismo', 1))], MASA(180)], [], 4, 30)
# --- recién llegado: el árbol vacío; y los golpes
esc(760, 761, [*ALIEN, DIA, f'tp @a 0.5 {Y} 12.5 0 6', MASA(60), MAT('piedra', 14), MAT('aleacion', 1)], pasos(760, (9, O('masa @s 60'), 'damage @a[limit=1] 6 generic'), (12, 'damage @a[limit=1] 18 generic')), 4, 20)
# --- los bloques y los objetos
COSAS = ['semilla_nanites', 'nanites', 'aleacion_viva', 'capsula_estrellada']
esc(761, 0, [*ALIEN, DIA, f'tp @a 43.8 {Y} -2.5 20 12', *mano(*(H + n for n in COSAS), 'iron_ingot')], pasos(761, (3, f'tp @a 41.5 {Y} -0.6 0 14'), (6, f'tp @a 47.5 {Y} 0 0 20'), (9, NOCHE), (12, DIA)), 4, 40)
# --- la piel: de una en una, y la pantalla
PIEL = lambda n: ORDEN(10, n)
CRI = lambda q: O(f'criatura @s minecraft:{q} ya')
esc(762, 763, [*ALIEN, DIA, f'tp @a 0.5 {Y} 12.5 0 6', MAT('todas', 90), HAB('todas', 9), MASA(150)], pasos(762, *((3 + i * 2, MASA(150), PIEL(n)) for i, n in enumerate((1, 3, 4, 7, 8, 9, 10, 11, 12, 13, 14, 15, 2, 6)))), 4, 44)
# --- el charco: se derrite, sube por el muro, se cuela por las rejas y sale de golpe
esc(763, 0, [*ALIEN, DIA, f'tp @a 41.5 {Y} 23 0 12', HAB('todas', 9), MASA(150)], pasos(763, (15, f'tp @a 56.5 {Y} 27 0 12'), (25, 'tp @a 78.5 -60 16.5 0 8', *[bicho('husk', 78.5 + a, 16.5 + b) for a, b in ((1.5, 0.4), (-1.4, 0.6), (0.2, 1.7))])), 4, 36)
# --- las criaturas: unas cuantas, y la pantalla para elegir
BICHOS = ['bat', 'spider', 'creeper', 'enderman', 'iron_golem', 'blaze', 'horse', 'wolf', 'guardian', 'ravager']
esc(765, 766, [*ALIEN, DIA, f'tp @a 0.5 {Y} 12.5 0 6', HAB('todas', 9), MASA(400)], pasos(765, *((3 + i * 3, MASA(400), CRI(q)) for i, q in enumerate(BICHOS)), (34, *[O(f'criatura @s minecraft:{q}') for q in ('ghast', 'cow', 'villager', 'warden', 'slime', 'chicken')], PIEL(-1))), 4, 46)
# --- lo que saben hacer: las bolas del blaze, la araña que trepa y el creeper
esc(766, 0, [*ALIEN, TARDE, f'tp @a 78.5 {Y} 16.5 0 4', HAB('todas', 9), MASA(400), CRI('blaze'), *FILA], pasos(766, (9, 'kill @e[tag=bicho]', f'tp @a 41.5 {Y} 23 0 12', CRI('spider')), (17, f'tp @a 78.5 {Y} 16.5 0 8', CRI('creeper'), *[bicho('husk', 78.5 + a, 16.5 + b) for a, b in ((2.5, 1), (-2.4, 1.6), (0.2, 3.3))])), 4, 30)
# --- la nube, y el cuerpo que se rehace
esc(767, 0, [*ALIEN, TARDE, f'tp @a 78.5 {Y} 16.5 0 4', HAB('todas', 9), MASA(200), ORDEN(6, 3), *[bicho('husk', 78.5 + a, z) for a, z in ((0, 26), (4, 28), (-4, 29))]], pasos(767, (14, 'kill @e[tag=bicho]', f'tp @a 78.5 {Y} 16.5 0 10', MASA(150), O('reserva @s 120'), bicho('husk', 80.3, 17.5)), (17, 'damage @a[limit=1] 400 generic'), (30, 'time set 4000')), 4, 40)
esc(764, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites', H + 'nanites')], [], 3, 260)
esc(768, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites', H + 'nanites')], [], 3, 200)
print(len(os.listdir(D)), 'funciones')

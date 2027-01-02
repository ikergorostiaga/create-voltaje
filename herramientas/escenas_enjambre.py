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
# --- las crías: salen, su pantalla, luchan, minan y recogen
esc(769, 770, [*ALIEN, DIA, f'tp @a 41.5 {Y} 22.5 0 14', HAB('todas', 9), MASA(400), *[f'setblock {x} {Y} 26 {b}' for x, b in ((39, 'iron_ore'), (38, 'iron_ore'), (38, 'gold_ore'))]],
    pasos(769, (19, *[bicho('husk', 41.5 + a, 22.5 + b, ',Rotation:[180f,0f]') for a, b in ((-3, 2), (2.6, 1.6))], ORDEN(14, 1)), (26, 'kill @e[tag=bicho]', f'setblock 39 {Y} 25 iron_ore', f'setblock 40 {Y} 25 gold_ore', f'setblock 44 {Y} 25 iron_ore', ORDEN(14, 2)), (35, *[f'summon item {41.5 + a} {Y} {22.5 + b} {{Item:{{id:"minecraft:{q}",count:1}}}}' for a, b, q in ((-2, 1.6, 'diamond'), (1.8, 1.2, 'emerald'), (0.2, 2.4, 'apple'))], ORDEN(14, 3))), 4, 46)
# --- el nido: los tres tamaños, su pantalla, crecer y defenderse
NID = lambda x, n, m: f'setblock {x} {Y} 28 {H}nido{{Nivel:{n},Masa:{m}f,Energia:190000}}'
esc(770, 0, [*ALIEN, DIA, NID(70, 1, 190), NID(78, 2, 300), NID(87, 3, 760), f'tp @a 78.5 {Y} 18 0 2', HAB('todas', 9), MAT('todas', 90), MASA(300), *mano('air', 'air', 'raw_iron', 'raw_gold')],
    pasos(770, (6, NOCHE), (9, DIA, f'tp @a 70.5 {Y} 25.2 0 22'), (29, MASA(60), f'tp @a 70.5 {Y} 24 0 6', bicho('husk', 72.5, 27)), (36, f'tp @a 87.5 {Y} 25 0 20')), 4, 56)
# --- los cazadores: de cerca, y luego una patrulla de verdad
CAZ = lambda t, x, z, g: f'summon {H}cazador {x} {Y} {z} {{Tags:["bicho"],NoAI:1b,PersistenceRequired:1b,Tipo:{t},Rotation:[{g}f,0f]}}'
esc(771, 772, [*ALIEN, DIA, 'kill @e[type=voltaje_enjambre:cria]', f'tp @a 78.5 {Y} 16.5 0 4', HAB('todas', 9), MASA(400), O('atencion @s 64'), CAZ(0, 76.3, 20.5, 205), CAZ(1, 78.5, 20.2, 180), CAZ(2, 80.7, 20.5, 155)], pasos(771, (4, f'tp @a 82 {Y} 17.6 38 4'), (7, f'tp @a 78.5 {Y} 24 180 4')), 4, 12)
esc(772, 0, [*ALIEN, TARDE, f'tp @a 78.5 {Y} 22 0 -28', HAB('todas', 9), HAB('conductor', 0), MASA(400)], pasos(772, (1, O('cazadores @s')), (6, MASA(400), f'tp @a 78.5 {Y} 22 0 2'), (9, MASA(400)), (12, MASA(400)), (15, MASA(400)), (18, MASA(400), PIEL(2)), (21, MASA(400)), (24, MASA(400))), 4, 30)
# --- la otra colmena y su reina
esc(773, 774, [N('spectator'), TARDE, 'kill @e[type=voltaje_enjambre:cazador]', f'voltaje_enjambre colmena 86 {Y} -26', f'tp @a 86.5 {Y + 15} 0.5 180 32'],
    pasos(773, (5, f'tp @a 86.5 {Y + 2} -8 180 2'), (8, f'tp @a 80.5 {Y + 3} -19 220 2'), (11, N('creative'), f'tp @a 86.5 {Y} -17.5 180 -4'), (14, N('survival'), SER('alien ya'), HAB('todas', 9), MASA(500), f'tp @a 86.5 {Y} -20.8 180 -8'), (24, MASA(500)), (28, MASA(500)), (32, MASA(500)), (36, MASA(500)), (40, MASA(500))), 7, 46)
esc(774, 0, [*ALIEN, DIA, 'kill @e[type=voltaje_enjambre:reina]', 'kill @e[type=voltaje_enjambre:rival]', f'tp @a 78.5 {Y} 16.5 0 -4', HAB('todas', 9), MASA(400), f'summon {H}reina 78.5 {Y} 23 {{Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}}', *[f'summon {H}rival {78.5 + a} {Y} 20.5 {{Tags:["bicho"],NoAI:1b,Rotation:[{180 + 12 * a}f,0f]}}' for a in (-3.4, 3.4)]],
    pasos(774, *[(4 + i * 3, f'execute positioned 78.5 {Y} 23 run voltaje_enjambre reina {q}') for i, q in enumerate((1, 2, 3, 4, 5))]), 4, 26)
# --- el titán
esc(775, 0, [*ALIEN, DIA, O('sabe titan @s'), 'kill @e[type=voltaje_enjambre:cazador]', f'tp @a 78.5 {Y} 16.5 0 6', HAB('todas', 9), MASA(500), *FILA], pasos(775, (2, ORDEN(16)), (12, MASA(500), *FILA), (20, 'kill @e[tag=bicho]', MASA(500), *[bicho('husk', 78.5 + a, 16.5 + b) for a, b in ((4, 2), (-4, 3), (1, 5))]), (28, f'tp @a 0.5 {Y} 12.5 0 6', MASA(500)), (38, ORDEN(16))), 4, 46)
# --- cómo se mueve: andar, correr, saltar, agacharse, pegar; con armadura y espada; volando; montado; y la pantalla del titán sin el núcleo
PISTA = f'tp @a 0.5 {Y} 2.5 0 4'
esc(778, 779, [*ALIEN, DIA, PISTA, HAB('densidad', 3), HAB('filo', 2), MASA(200)], [f'schedule function escena:e778_0 7s', f'schedule function escena:e778_0 14s append', f'schedule function escena:e778_0 21s append', f'schedule function escena:e778_0 28s append'], 4, 40)
f('e778_0', PISTA, MASA(200))
esc(779, 0, [*ALIEN, DIA, PISTA, HAB('densidad', 5), HAB('filo', 2), HAB('pinchos', 1), MASA(300)], pasos(779, (12, PISTA, *mano('iron_sword'), *[f'item replace entity @a armor.{s} with iron_{q}' for s, q in (('head', 'helmet'), ('chest', 'chestplate'), ('legs', 'leggings'), ('feet', 'boots'))]), (22, 'clear @a', PISTA, N('creative')), (34, N('survival'), PISTA, f'summon pig 0.5 {Y} 2.5 {{Tags:["bicho"],NoAI:1b,Rotation:[0f,0f]}}', 'ride @a[limit=1] mount @e[type=pig,tag=bicho,limit=1]'), (42, 'ride @a[limit=1] dismount', 'kill @e[tag=bicho]', PISTA), (56, N('creative'))), 4, 70)
esc(776, 777, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites', H + 'nido', H + 'modulo_cazador', H + 'nucleo_reina', H + 'costra', H + 'vena')], [], 3, 170)
esc(777, 0, [N('survival'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites')], [], 3, 170)
esc(764, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites', H + 'nanites')], [], 3, 260)
esc(768, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'semilla_nanites', H + 'nanites')], [], 3, 200)
# --- la base viva: cómo crecen los edificios, trabajando de cerca, las venas y de noche
DESP = ','.join(f'{{Que:{{id:"{i}",count:1}},N:{n}}}' for i, n in (('minecraft:iron_ingot', 640), ('minecraft:gold_ingot', 212), ('minecraft:copper_ingot', 380), ('create:andesite_alloy', 96), ('minecraft:oak_log', 128), ('minecraft:raw_gold', 64), ('minecraft:coal', 300), ('minecraft:diamond', 17),
    ('minecraft:redstone', 1450), ('minecraft:cobblestone', 2300), ('minecraft:lapis_lazuli', 88), ('create:zinc_ingot', 75), ('minecraft:andesite', 200), ('voltaje:lingote_acero', 48), ('minecraft:emerald', 6), ('minecraft:glass', 64)))
BASE = [caja(64, Y, 10, 92, Y + 6, 46, 'air'), caja(69, Y, 22, 88, Y, 38, H + 'manto'), caja(72, Y, 18, 85, Y, 21, H + 'manto'), *[caja(a, Y, c, b, Y, d, 'air') for a, b, c, d in ((69, 70, 34, 38), (86, 88, 35, 38), (69, 72, 37, 38), (72, 73, 18, 18), (84, 85, 18, 19))],
    f'setblock 78 {Y} 32 {H}nido{{Nivel:3,Masa:760f,Energia:200000,Color:3991807,Ajustes:15,Despensa:[{DESP}]}}', f'data modify block 78 {Y} 32 Dueno set from entity @p UUID', f'setblock 78 {Y} 19 create:fluid_tank']
CARGA = f'data merge block 78 {Y} 32 {{Energia:200000,Masa:760f}}'
EDI = lambda k: [f'setblock 70 {Y} 27 {H}extractor{{Crecido:{k},Mineral:0}}', f'setblock 78 {Y} 20 {H}manantial{{Crecido:{k},Liquido:1}}',
    f'setblock 86 {Y} 27 {H}fabrica{{Crecido:{k},Encargos:[{{Que:"create:precision_mechanism",N:16}},{{Que:"minecraft:beacon",N:1}},{{Que:"minecraft:torch",N:64,Mantiene:1b}},{{Que:"create:mechanical_press",N:2}}]}}']
DI = lambda q: f'say P{q}'
esc(780, 781, [*ALIEN, DIA, *BASE, N('spectator'), f'tp @a 78.5 {Y + 4.5} 11 0 24'], pasos(780, (2, *EDI(0)), (16, f'tp @a 70.5 {Y + 1} 21.6 0 8', CARGA, DI('780b')), (24, f'tp @a 75.2 {Y + 1} 16.4 -42 14', CARGA, DI('780c')), (32, f'tp @a 86.5 {Y + 1.4} 21.4 0 14', CARGA, DI('780d')),
    (48, f'tp @a 74.5 {Y + 1.5} 25.5 -20 40', CARGA, DI('780e')), (54, NOCHE, f'tp @a 78.5 {Y + 5} 10 0 26', CARGA, DI('780f'))), 5, 64)
esc(781, 0, [*ALIEN, DIA, *BASE, *EDI(120), *mano(H + 'extractor', 'air'), HAB('todas', 9), MAT('todas', 90), MASA(300), f'tp @a 78.5 {Y} 23 0 32'], pasos(781, (6, f'tp @a 76.5 {Y} 44.5 0 30', CARGA, DI('781b')), (11, 'item replace entity @a hotbar.0 with air', f'tp @a 78.5 {Y} 29 0 20', CARGA, DI('781c')),
    (36, f'tp @a 70.5 {Y} 24.2 0 20', CARGA, DI('781d')), (46, f'tp @a 75.5 {Y} 20.5 -90 20', CARGA, DI('781e')), (56, f'tp @a 86.5 {Y} 24.2 0 20', CARGA, DI('781f'))), 6, 82)
# las dos ayudas de la base
esc(782, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'fabrica')], [], 3, 120)
# --- la base, segunda parte: muros y puerta, defensas, estómago y hormigas; y sus pantallas
def L(x, y, z):   # como guarda el juego una posición
    k = (x & 0x3FFFFFF) << 38 | (z & 0x3FFFFFF) << 12 | (y & 0xFFF)
    return k - (1 << 64) if k >> 63 else k
MUROS = [(x, y, 14) for x in range(65, 92) for y in range(Y, Y + 3)] + [(x, y, z) for x in (65, 91) for z in range(15, 27) for y in range(Y, Y + 3)]
PUERTAS = [(x, y, 14) for x in (77, 78, 79) for y in range(Y, Y + 3)]
MUROS = [q for q in MUROS if q not in PUERTAS]
COFRE = lambda x, y, z, *c: f'setblock {x} {y} {z} chest{{Items:[' + ','.join(f'{{Slot:{i}b,id:"{q}",count:64}}' for i, q in enumerate(c)) + ']}'
LLENA = lambda x, y, z, *c: f'data merge block {x} {y} {z} {{Items:[' + ','.join(f'{{Slot:{i}b,id:"{q}",count:64}}' for i, q in enumerate(c * 4)) + ']}'
CARGAS = [LLENA(74, Y, 41, 'raw_iron', 'raw_copper', 'coal', 'raw_gold'), LLENA(89, Y, 20, 'oak_log', 'cobblestone', 'wheat')]
FILA_H = lambda a, b: f'{{De:{L(*a)}L,A:{L(*b)}L,Cara:1b,CaraA:1b,MuestraDe:{{id:"minecraft:chest",count:1}},MuestraA:{{id:"minecraft:chest",count:1}},Activa:1b}}'
VIDA = [caja(65, Y, 14, 91, Y + 2, 14, H + 'muro_vivo'), caja(65, Y, 15, 65, Y + 2, 26, H + 'muro_vivo'), caja(91, Y, 15, 91, Y + 2, 26, H + 'muro_vivo'), caja(77, Y, 14, 79, Y + 2, 14, H + 'puerta_viva[axis=z]'),
    *[f'data modify block {x} {y} {z} Dueno set from entity @p UUID' for x, y, z in PUERTAS],
    f'data merge block 78 {Y} 32 {{Muros:[L;' + ','.join(f'{L(*q)}L' for q in MUROS + PUERTAS) + '],MurosQue:[B;' + ','.join(['0b'] * len(MUROS) + ['2b'] * len(PUERTAS)) + ']}',
    f'setblock 74 {Y} 26 {H}estomago{{Crecido:200}}', f'setblock 74 {Y} 19 {H}tentaculo{{Crecido:200}}', f'setblock 82 {Y} 19 {H}escupidor{{Crecido:200}}',
    COFRE(74, Y, 41, 'raw_iron', 'raw_copper', 'coal', 'raw_gold'), COFRE(80, Y + 7, 47), COFRE(89, Y, 20, 'oak_log', 'cobblestone', 'wheat'), COFRE(89, Y, 38),
    f'setblock 82 {Y} 26 {H}hormiguero{{Crecido:200,Filas:[{FILA_H((74, Y, 41), (80, Y + 7, 47))},{FILA_H((89, Y, 20), (89, Y, 38))}]}}']
MALO = lambda x, z, vida=20: f'summon husk {x} {Y} {z} {{Tags:["bicho"],NoAI:1b,Health:{vida}f,Rotation:[180f,0f],attributes:[{{id:"minecraft:generic.max_health",base:{vida}}}]}}'
COMIDA = [f'summon item {74.5 + a} {Y + 1} {26.5 + b} {{Item:{{id:"minecraft:{q}",count:{n}}}}}' for a, b, q, n in ((-2.4, 0.4, 'cobblestone', 48), (1.9, 1.8, 'rotten_flesh', 16), (-0.6, -2.6, 'iron_ingot', 8), (2.3, -1.2, 'oak_log', 32))]
esc(783, 0, [*ALIEN, DIA, *BASE, *EDI(200), *VIDA, N('spectator'), f'tp @a 78.5 {Y + 9} 1 0 32'], pasos(783,
    (6, f'tp @a 74.5 {Y + 1.4} 8 20 6', CARGA, DI('783b')), (14, f'summon tnt 70.5 {Y + 1} 13 {{fuse:1}}', DI('783c')), (27, f'tp @a 78.5 {Y} 9 0 2', N('survival'), 'clear @a', CARGA, DI('783d')), (30, f'tp @a 78.5 {Y} 11.9 0 2'),
    (38, N('spectator'), f'tp @a 70.4 {Y + 1.2} 16.2 -62 8', CARGA, MALO(76.2, 17.3, 60), DI('783e')), (47, 'kill @e[tag=bicho]', f'tp @a 85.4 {Y + 1.4} 23 130 6', MALO(75.5, 16, 80), f'data merge block 74 {Y} 19 {{Parado:1b}}', CARGA, DI('783f')),
    (56, *CARGAS, 'kill @e[tag=bicho]', f'tp @a 75.4 {Y + 1.6} 22.6 15 34', CARGA, *COMIDA, DI('783g')), (66, f'tp @a 86.2 {Y + 0.6} 31.5 -115 30', CARGA, DI('783h')), (74, f'tp @a 76.2 {Y + 1} 41.2 -32 -8', CARGA, DI('783i')), (82, NOCHE, f'tp @a 78.5 {Y + 7} 3 0 26', CARGA, DI('783j'))), 7, 92)
esc(784, 0, [*ALIEN, DIA, *BASE, *EDI(200), *VIDA, 'clear @a', HAB('todas', 9), MAT('todas', 90), MASA(300), MALO(76.5, 10.5), MALO(86.5, 8.5), f'tp @a 78.5 {Y} 29 0 20'], pasos(784, (1, CARGA),
    (40, f'tp @a 74.5 {Y} 23.4 0 20', CARGA, *COMIDA, DI('784b')), (46, *CARGAS), (50, f'tp @a 82.5 {Y} 23.4 0 20', CARGA, DI('784c')), (62, f'tp @a 74.5 {Y} 16.4 0 20', MALO(78.5, 16.5, 100), CARGA, DI('784d')), (72, f'tp @a 77.5 {Y} 16 180 0', CARGA, DI('784e'))), 7, 80)
# sus dos ayudas
esc(785, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'hormiguero', H + 'muro_vivo')], [], 3, 150)
# --- la tercera parte: el trono y sus hijas, los dos últimos niveles del nido y sus pantallas
NIDO5 = lambda n, masa=1200, mas='': [caja(64, Y, 10, 92, Y + 14, 46, 'air'), caja(64, Y + 15, 10, 92, Y + 20, 46, 'air'), caja(70, Y, 24, 86, Y, 40, H + 'manto'), caja(73, Y, 21, 83, Y, 43, H + 'manto'),
    f'setblock 78 {Y} 32 {H}nido{{Nivel:{n},Masa:{masa}f,Energia:400000,Color:3991807,Ajustes:15{mas},Despensa:[{DESP}]}}', f'data modify block 78 {Y} 32 Dueno set from entity @p UUID']
LLENO = f'data merge block 78 {Y} 32 {{Energia:400000,Masa:1500f}}'
BAS = lambda q: O(f'base @s {q}')
TRON = f'setblock 72 {Y} 28 {H}trono{{Crecido:200,Quiere:[I;2,2,2]}}'
NADIE = ['kill @e[type=voltaje_enjambre:hija]', 'kill @e[type=voltaje_enjambre:rival]', 'kill @e[type=voltaje_enjambre:cria]', 'kill @e[type=voltaje_enjambre:base_andante]']
esc(786, 0, [*ALIEN, DIA, *NADIE, *NIDO5(4), TRON, HAB('todas', 9), MAT('todas', 900), MASA(300), *[f'setblock {x} {Y - 3} {z} {b}' for x, z, b in ((70, 26, 'iron_ore'), (71, 26, 'gold_ore'), (72, 25, 'diamond_ore'), (73, 26, 'copper_ore'), (74, 27, 'iron_ore'))], N('spectator'), f'tp @a 72.5 {Y + 1.6} 22.4 0 4'],
    pasos(786, (1, LLENO), (22, LLENO, f'tp @a 69 {Y + 2} 24 -40 16', DI('786b')), (38, LLENO, f'tp @a 76 {Y + 1.2} 24.5 30 12', DI('786b2')), (46, N('survival'), f'tp @a 72.5 {Y} 25.2 0 14', LLENO, DI('786c')), (56, N('spectator'), f'tp @a 78.5 {Y + 3} 22.5 0 8', LLENO, DI('786d')),
        (62, f'data merge block 78 {Y} 32 {{Nivel:5,Masa:2900f}}', DI('786e')), (70, N('survival'), f'tp @a 78.5 {Y} 28.4 0 14', DI('786f')), (100, f'data merge block 78 {Y} 32 {{Nivel:5,Masa:2900f}}')), 6, 108)
# la muralla y la colmena gigante: por fuera, por dentro y de noche; y las constructoras trabajando
esc(787, 0, [*ALIEN, DIA, *NADIE, *NIDO5(5, 2900), TRON, HAB('todas', 9), MAT('todas', 900), MASA(300), f'tp @a 78.5 {Y} 28 0 4'], pasos(787, (1, BAS('muralla'), N('spectator'), f'tp @a 78.5 {Y + 12} 4 0 32', DI('787a')), (8, f'tp @a 78.5 {Y + 2} 10 0 6', DI('787b')),
    (13, BAS('muralla'), BAS('cupula'), f'tp @a 62 {Y + 9} 12 -40 12', DI('787c')), (20, f'tp @a 78.5 {Y + 2} 13.5 0 -4', DI('787d')), (26, f'tp @a 78.5 {Y + 1.6} 22.6 0 -8', DI('787e')), (32, f'tp @a 86.5 {Y + 8.2} 32.5 90 20', DI('787f')), (38, f'tp @a 76 {Y + 4} 40 200 -14', DI('787g')),
    (44, NOCHE, f'tp @a 78.5 {Y + 2} 22 0 -6', DI('787h')), (50, f'tp @a 60 {Y + 10} 12 -42 12', DI('787i')), (56, DIA, BAS('cupula'), N('survival'), f'tp @a 78.5 {Y} 29.2 0 16', O(f'materia @s todas 900')), (58, LLENO, f'data merge block 78 {Y} 32 {{Masa:2900f}}', DI('787j'))), 6, 84)
# la guerra: el ataque con brutas, el brote y la colmena conquistada
DEFI = [f'setblock 74 {Y} 24 {H}tentaculo{{Crecido:200}}', f'setblock 82 {Y} 24 {H}escupidor{{Crecido:200}}']
esc(788, 0, [*ALIEN, TARDE, *NADIE, *NIDO5(4, 1500, ',Guerra:{Van:5,Falta:900}'), TRON, *DEFI, HAB('todas', 9), MASA(400), f'tp @a 78.5 {Y} 26 180 4'], pasos(788, (1, BAS('muralla'), LLENO), (20, N('creative'), f'tp @a 78.5 {Y + 5} 12 180 24', O('guerra @s ataque'), N('spectator'), LLENO, DI('788b')), (28, f'tp @a 84 {Y + 7} 24 160 26', DI('788c')),
    (38, f'tp @a 74 {Y + 3} 20 -50 16', LLENO, DI('788d')), (50, 'kill @e[type=voltaje_enjambre:rival]', DIA, N('creative'), f'fill 40 {Y} 8 56 {Y + 6} 24 air', f'setblock 48 {Y} 14 {H}brote_rival{{Edad:900}}', f'tp @a 48.5 {Y} 9.4 0 12', DI('788e')), (78, f'tp @a 48.5 {Y + 1} 7.5 0 20', DI('788f')), (82, 'kill @e[type=voltaje_enjambre:rival]')), 6, 88)
esc(789, 0, [N('spectator'), DIA, *NADIE, SER('alien ya'), f'voltaje_enjambre colmena 86 {Y} -26', f'tp @a 86.5 {Y + 15} 0.5 180 32'], pasos(789, (4, O(f'conquista @s 86 {Y} -26'), DI('789b')), (14, f'tp @a 86.5 {Y + 2} -8 180 2', DI('789c')), (18, f'tp @a 80.5 {Y + 3} -19 220 2', DI('789d')), (22, NOCHE, DI('789e'))), 7, 28)
# la base andante: se levanta, anda, pisa, se echa y se planta
esc(790, 0, [*ALIEN, DIA, *NADIE, *NIDO5(5, 2600), f'setblock 72 {Y} 32 {H}extractor{{Crecido:200}}', f'setblock 84 {Y} 32 {H}escupidor{{Crecido:200}}', f'setblock 78 {Y} 26 {H}fabrica{{Crecido:200}}', f'setblock 78 {Y} 38 {H}hormiguero{{Crecido:200}}', HAB('todas', 9), MASA(400), f'tp @a 78.5 {Y} 28.6 180 4'],
    pasos(790, (3, BAS('andar'), DI('790a')), (24, *[f'summon husk {x} {Y} {z} {{Tags:["bicho"],NoAI:1b}}' for x, z in ((77, 2), (79.5, 1), (78.5, 4), (81, 2.5))], DI('790b')), (48, 'ride @a[limit=1] dismount', N('spectator'), DI('790c'))), 7, 84)
esc(791, 0, [*ALIEN, DIA, *NADIE, *NIDO5(5, 2600), f'setblock 72 {Y} 32 {H}extractor{{Crecido:200}}', f'setblock 84 {Y} 32 {H}escupidor{{Crecido:200}}', f'setblock 78 {Y} 26 {H}trono{{Crecido:200}}', HAB('todas', 9), MASA(400), f'tp @a 78.5 {Y} 28.6 180 10'],
    pasos(791, (2, BAS('andar')), (14, DI('791b')), (22, BAS('plantar'), N('spectator'), f'tp @a 78.5 {Y + 8} 14 0 28', DI('791c'))), 7, 34)
# sus cuatro ayudas
esc(792, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'trono', H + 'membrana_viva')], [], 3, 170)
esc(793, 0, [N('survival'), SER('humano'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(H + 'brote_rival', H + 'nido')], [], 3, 190)
print(len(os.listdir(D)), 'funciones')

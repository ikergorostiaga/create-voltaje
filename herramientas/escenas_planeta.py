"""Las escenas de fotos de los desastres naturales (.github/escena-planeta)."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-planeta')
shutil.rmtree(R, ignore_errors=True)
F = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(F); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "Los desastres para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{F}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
P = 'voltaje_planeta:'
MAQ = lambda n, x, z, fe, mas='', nbt='': f'setblock {x} -60 {z} {P}{n}[facing=south{mas}]{{Energia:{fe}{nbt}}}'
# el suelo del mundo plano está en y = -61
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements', 'doMobLoot')), 'gamerule keepInventory true', 'difficulty normal', 'time set 6000',
  # las máquinas, en una placa de hormigón
  'fill -6 -61 -4 8 -61 6 ' + P + 'hormigon_armado', MAQ('estacion_alertas', -4, 0, 100000), MAQ('sismografo', -1, 0, 50000), MAQ('estabilizador', 2, 0, 400000, nbt=',Radio:8,Visible:0b'), MAQ('generador_desastres', 5, 0, 6000000),
  'setblock 7 -60 2 ' + P + 'caja_naufragio', 'setblock -6 -60 2 ' + P + 'cumulo_sismico[facing=up]', 'setblock 7 -60 4 ' + P + 'escaleras_hormigon_armado[facing=south]', 'setblock 6 -60 4 ' + P + 'losa_hormigon_armado',
  # el pueblo del tornado, una casa en una meseta para el terremoto y una bahía con su muelle para la ola
  'forceload add 128 128 303 303', 'forceload add 400 0 495 95', 'forceload add 400 160 559 303', 'schedule function escena:montar2 8s', 'schedule function escena:montado 30s')
CASA = lambda x, y, z: [f'fill {x} {y} {z} {x + 8} {y + 4} {z + 7} oak_planks hollow', f'fill {x} {y} {z} {x + 8} {y} {z + 7} spruce_planks', f'fill {x + 2} {y + 2} {z} {x + 6} {y + 2} {z} glass', f'fill {x + 2} {y + 2} {z + 7} {x + 3} {y + 2} {z + 7} glass',
                          f'fill {x} {y} {z} {x} {y + 4} {z} oak_log', f'fill {x + 8} {y} {z} {x + 8} {y + 4} {z} oak_log', f'fill {x} {y} {z + 7} {x} {y + 4} {z + 7} oak_log', f'fill {x + 8} {y} {z + 7} {x + 8} {y + 4} {z + 7} oak_log',
                          f'fill {x - 1} {y + 5} {z - 1} {x + 9} {y + 5} {z + 8} dark_oak_slab', f'fill {x + 5} {y + 1} {z + 7} {x + 5} {y + 2} {z + 7} air']
f('montar2', 'place structure minecraft:village_plains 210 -60 210', *[c for i, (x, z) in enumerate(((180, 180), (200, 176), (222, 182), (178, 204), (226, 208), (196, 226))) for c in CASA(x, -60, z)],
  *[f'summon cow {x} -60 {z}' for x, z in ((192, 192), (195, 196), (199, 190), (188, 199))],
  *[f'fill 410 {y} 10 480 {min(y + 5, -41)} 80 stone' for y in range(-60, -41, 6)], 'fill 410 -41 10 480 -41 80 grass_block', *CASA(450, -40, 32), *CASA(432, -40, 56), *CASA(462, -40, 58),
  # el mar: una bahía honda de 90 bloques, con arena y un muelle
  *[f'fill 400 {y} {z} 559 {y} {min(z + 31, 250)} {"water" if y > -64 else "sand"}' for y in (-63, -62, -61) for z in range(160, 251, 32)], 'fill 400 -61 251 559 -61 258 sand', *CASA(474, -60, 268), *CASA(490, -60, 274), *CASA(456, -60, 276),
  'fill 478 -60 236 480 -60 262 spruce_planks', 'summon villager 482 -60 264 {Tags:["foto"]}')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a regeneration infinite 4 true', 'execute as @a at @s run voltaje_planeta parar', 'weather clear']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def bien(c, que): return [f'execute if {c} run say OK {que}', f'execute unless {c} run say FALLO {que}']
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
# --- las máquinas, sus pantallas y los objetos
esc(602, 603, [N('spectator'), VE(1, -58, 6, 1, -59.6, 0)], ['data merge block 2 -60 0 {Visible:0b}', 'schedule function escena:e602b 4s'], 6, 9)
f('e602b', VE(-4, -58.6, 3.4, -2.5, -59.5, 0.5))
for n, x in ((603, -4), (604, -1), (605, 2), (606, 5)):
    esc(n, n + 1, [N('creative'), VE(x + 0.5, -60, 2.6, x + 0.5, -59.6, 0.5)], [], 3, 7)
COSAS = ['sonda_tornados', 'datos_tormenta', 'cristal_sismico', 'tornado_embotellado', 'estacion_alertas', 'sismografo', 'estabilizador', 'generador_desastres', 'cumulo_sismico']
esc(607, 0, [N('survival'), VE(1, -60, 4, 1, -59, 20), *(f'item replace entity @a hotbar.{i} with {P}{n}' for i, n in enumerate(COSAS)), *(f'item replace entity @a inventory.{i} with {P}{n}' for i, n in enumerate(('hormigon_armado', 'escaleras_hormigon_armado', 'losa_hormigon_armado', 'caja_naufragio')))], [], 3, 40)
# --- el tornado: de lejos, de cerca, desde dentro, la sonda y el embotellado
LANZA = lambda x, z, giro, que, fuerza, ticks, lejos, y=-60: f'execute positioned {x} {y} {z} rotated {giro} 0 run voltaje_planeta cerca {que} {fuerza} {ticks} {lejos}'
esc(610, 611, [N('spectator'), VE(205, -46, 296, 205, -14, 200)], [LANZA(200, 195, -90, 'tornado', 4, 20, 80)], 14, 46)
esc(611, 612, [N('spectator'), VE(226, -50, 246, 196, -40, 200)], [LANZA(205, 204, -90, 'tornado', 5, 20, 45)], 5, 40)
esc(612, 613, [N('survival'), VE(240, -60, 160, 200, -55, 160), MAQ('estacion_alertas', 244, 164, 100000), 'setblock 242 -60 164 voltaje:sirena'], [LANZA(240, 160, -90, 'tornado', 3, 200, 42), 'schedule function escena:e612b 34s'], 5, 36)
f('e612b', *bien('entity @a[advancements={voltaje_planeta:volar=true}]', 'el tornado se lleva volando a un jugador'), *bien('entity @a[advancements={voltaje_planeta:aviso=true}]', 'la estación avisa al jugador'))
esc(613, 614, [N('survival'), VE(150, -60, 160, 150, -60.5, 163), 'item replace entity @a hotbar.0 with ' + P + 'sonda_tornados 2'], ['schedule function escena:e613t 3s', 'schedule function escena:e613b 38s'], 4, 40)
f('e613t', N('spectator'), VE(150, -48, 200, 150, -50, 163), LANZA(150, 163, -90, 'tornado', 3, 20, 40))
f('e613b', *bien('entity @a[advancements={voltaje_planeta:sonda=true}]', 'la sonda manda los datos a quien la puso'), 'execute store result score a prueba run clear @a voltaje_planeta:datos_tormenta 0', *bien('score a prueba matches 4..', 'y son cuatro de un EF3'))
esc(614, 0, [N('survival'), VE(150, -60, 280, 160, -60, 280), 'item replace entity @a hotbar.0 with ' + P + 'tornado_embotellado 4', *[f'summon husk {162 + i * 2} -60 {278 + i * 2}' for i in range(4)]], ['schedule function escena:e614b 14s'], 4, 17)
f('e614b', *bien('entity @a[advancements={voltaje_planeta:embotellado=true}]', 'el tornado embotellado sale al lanzarlo'))
# --- el terremoto y el tsunami
esc(617, 618, [N('spectator'), VE(446, -22, 90, 446, -42, 40)], [LANZA(446, 44, 20, 'terremoto', 4, 60, 0, -40)], 10, 34)
esc(618, 619, [N('survival'), VE(454, -39, 37, 454, -38, 33)], [LANZA(452, 40, 100, 'terremoto', 3, 20, 0, -40)], 4, 24)
esc(619, 620, [N('spectator'), VE(446, -30, 62, 446, -46, 42)], [], 3, 6)
esc(620, 621, [N('spectator'), VE(536, -40, 300, 482, -52, 236)], [LANZA(480, 262, 0, 'tsunami', 4, 20, 40)], 12, 46)
esc(621, 0, [N('survival'), VE(478, -60, 266, 478, -56, 200)], [LANZA(480, 262, 0, 'tsunami', 5, 20, 30)], 5, 40)
esc(623, 0, [N('survival'), VE(1, -60, 8, 1, -60, 20), *(f'item replace entity @a hotbar.{i} with {P}{n}' for i, n in enumerate(('estacion_alertas', 'sonda_tornados', 'estabilizador', 'generador_desastres')))], [], 4, 400)
f('montar', open(F + '/montar.mcfunction').read().rstrip('\n'), 'scoreboard objectives add prueba dummy')
print(len(os.listdir(F)), 'funciones')

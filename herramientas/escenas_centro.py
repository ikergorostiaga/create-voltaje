"""Las escenas de fotos del Centro de la Tierra (.github/escena-centro)."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-centro')
shutil.rmtree(R, ignore_errors=True)
F = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(F); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El Centro de la Tierra para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{F}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
P = 'voltaje_planeta:'
GEMAS = ('rosa', 'azul', 'verde', 'ambar')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b', 'scoreboard objectives add prueba dummy',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements', 'doMobLoot')), 'gamerule keepInventory true', 'difficulty normal', 'time set 6000',
  # la colina que atraviesa la tuneladora
  'forceload add 0 0 95 63', *[f'fill 20 {y} 8 70 {y} 40 {"grass_block" if y == -50 else "dirt" if y == -51 else "stone"}' for y in range(-60, -49)], 'fill 24 -58 20 60 -57 24 iron_ore replace stone', 'fill 30 -59 26 34 -58 30 gold_ore replace stone',
  # la vitrina de los bloques
  *[f'setblock {x} -61 {z} {P}{"musgo_luz" if z > 50 else "roca_manto"}' for x in range(0, 17) for z in range(46, 58)],
  *[c for i, g in enumerate(GEMAS) for c in (f'fill {i * 3 + 1} -60 55 {i * 3 + 2} -58 56 {P}cristal_{g}', f'setblock {i * 3 + 1} -60 49 {P}brote_{g}[facing=up]', f'setblock {i * 3 + 2} -60 54 {P}brote_{g}[facing=north]')],
  *[f'setblock {i * 2 + 1} -60 51 {P}{n}' for i, n in enumerate(('roca_manto', 'mena_carbonado', 'mena_rubi', 'musgo_luz', 'sombrero_azul', 'sombrero_violeta', 'tallo_seta'))], f'setblock 15 -60 51 {P}capullo_cristal',
  *[f'setblock {x} -60 {z} {P}{n}' for x, z, n in ((2, 52, 'hierba_luz'), (4, 52, 'flor_farol'), (6, 52, 'hierba_luz'), (8, 53, 'flor_farol'), (10, 52, 'hierba_luz'), (12, 53, 'hierba_luz'))],
  f'fill 14 -56 53 16 -56 55 {P}sombrero_azul', *[c for x, z in ((14, 53), (16, 54), (15, 55)) for c in (f'setblock {x} -57 {z} {P}liana_luz[punta=false]', f'setblock {x} -58 {z} {P}liana_luz[punta=true]')],
  'schedule function escena:montado 8s')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a regeneration infinite 4 true']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def bien(c, que): return [f'execute if {c} run say OK {que}', f'execute unless {c} run say FALLO {que}']
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'execute in overworld run tp @a {x} {y} {z} facing {a} {b} {c}'
IR = lambda que, n=0: f'execute as @a run voltaje_planeta centro ver {que} {n}'
GIRA = lambda n, g: f(f'e{n}b', f'execute as @a at @s run tp @s ~ ~ ~ ~{g} ~')
# --- los paisajes
for n, que, cual in ((624, 'bosque_luminoso', 0), (625, 'bosque_luminoso', 1), (626, 'cavernas_cristal', 0), (627, 'cavernas_cristal', 1), (628, 'mar_magma', 0), (629, 'campamento_explorador', 0), (630, 'nido_escorpion', 0)):
    esc(n, n + 1 if n < 630 else 0, [N('spectator'), IR(que, cual)], [f'schedule function escena:e{n}b 3s'], 16, 8); GIRA(n, 70 if n < 629 else 0)
# --- los bichos, en el bosque, y el escorpión en su nido
BICHO = lambda t, x, z, giro, nbt='': f'execute at @a[limit=1] run summon {P}{t} ~{x} ~ ~{z} {{NoAI:1b,Rotation:[{giro}f,0f],Tags:["foto"]{nbt}}}'
esc(632, 633, [N('spectator'), IR('bosque_luminoso', 0)], [], 14, 14)
f('e632a', 'say ESCENA 632', 'execute as @a run voltaje_planeta centro suelo', N('creative'), 'item replace entity @a hotbar.0 with ' + P + 'flor_farol', *[f'schedule function escena:e632b 1s', 'schedule function escena:e633 14s'])
f('e632b', BICHO('topo_minero', -1.2, 3, 200), BICHO('topo_minero', 1.3, 3.4, 150, ',Owner:[I;1,2,3,4]'), *[BICHO('geodon', -3 + i * 2, 6.2, 180 + (i - 1.5) * 16, f',Color:{i}') for i in range(4)])
esc(633, 0, [N('spectator'), IR('nido_escorpion', 0)], [N('survival'), 'effect give @a night_vision infinite 0 true', 'execute as @a run voltaje_planeta centro despertar', 'schedule function escena:e633b 30s'], 14, 34)
f('e633b', 'kill @e[type=' + P + 'escorpion_cristal]')
# --- la tuneladora
TUNE = lambda x, y, z, giro, carb='0b': f'execute in overworld run summon {P}tuneladora {x} {y} {z} {{Energia:2000000,Carbonado:{carb},Rotation:[{giro}f,0f],Tags:["t"]}}'
SUBE = 'ride @a[limit=1] mount @e[type=' + P + 'tuneladora,tag=t,limit=1]'
QUITA = 'kill @e[tag=t]'
esc(635, 636, [N('survival'), 'execute in overworld run tp @a 13.5 -60 24.5 -90 4', TUNE(15.5, -60, 24.5, -90), 'schedule function escena:e635b 2s'], [], 5, 24)
f('e635b', SUBE)
esc(636, 637, [N('survival'), QUITA, 'execute in overworld run tp @a 4.5 -60 20.5 -90 76', TUNE(8.5, -60, 20.5, -90), 'schedule function escena:e636b 2s'], ['schedule function escena:e636c 50s'], 5, 58)
f('e636b', SUBE)
f('e636c', *bien('entity @a[advancements={voltaje_planeta:centro=true}]', 'el jugador llega al Centro de la Tierra conduciendo'))
esc(637, 0, [N('survival'), QUITA, 'execute in overworld run tp @a 13.5 -60 14.5 -90 4', TUNE(15.5, -60, 14.5, -90, '1b'), 'schedule function escena:e637b 2s'], [], 5, 14)
f('e637b', SUBE)
# --- los bloques, los objetos y el guante
esc(640, 641, [N('spectator'), VE(8, -57.4, 43.6, 8, -59.8, 52)], ['schedule function escena:e640b 3s'], 6, 9)
f('e640b', VE(13, -59, 48.4, 15.2, -58.6, 53))
COSAS = ['tuneladora', 'guante_tierra', 'broca_carbonado', 'carbonado', 'rubi', 'aguijon_cristal', 'capullo_cristal', 'cristal_rosa', 'flor_farol']
MAS = ['topo_minero_spawn_egg', 'geodon_spawn_egg', 'escorpion_cristal_spawn_egg', 'brote_azul', 'liana_luz', 'hierba_luz', 'musgo_luz', 'mena_rubi', 'mena_carbonado']
esc(641, 642, [N('survival'), VE(4, -60, 4, 4, -59, 30), *(f'item replace entity @a hotbar.{i} with {P}{n}' for i, n in enumerate(COSAS)), *(f'item replace entity @a inventory.{i} with {P}{n}' for i, n in enumerate(MAS))], [], 3, 34)
esc(642, 0, [N('survival'), VE(4, -60, 4, 4, -59.6, 30), f'item replace entity @a hotbar.0 with {P}guante_tierra[voltaje:energia=300000]', *[f'summon husk {4 + i % 2} -60 {10 + i * 2} {{NoAI:1b}}' for i in range(4)]], [], 4, 14)
esc(644, 0, [N('survival'), VE(4, -60, 4, 4, -60, 20), *(f'item replace entity @a hotbar.{i} with {P}{n}' for i, n in enumerate(('broca_carbonado', 'roca_manto', 'capullo_cristal', 'tuneladora')))], [], 4, 400)
print(len(os.listdir(F)), 'funciones')

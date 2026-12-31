"""Las escenas de fotos de Venus (.github/escena-venus)."""
import os, shutil
R = '/home/user/create-voltaje/.github/escena-venus'
shutil.rmtree(R, ignore_errors=True)
F = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(F); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "Venus para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{F}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements')), 'gamerule keepInventory true', 'difficulty normal', 'time set 6000',
  'scoreboard objectives add prueba dummy', 'voltaje_espacio venus preparar', 'schedule function escena:montado 45s')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a regeneration infinite 4 true']
TRAJE = lambda c: [f'item replace entity @a armor.{h} with voltaje_espacio:{n}{c}' for h, n in (('head', 'casco_espacial'), ('chest', 'mochila_espacial'), ('legs', 'pantalones_espaciales'), ('feet', 'botas_espaciales'))]
IR = lambda d, x, y, z: f'voltaje_espacio venus ir @a[limit=1] {d} {x} {y} {z}'
ES = {}
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def bien(cond, que):
    donde, c = cond.split(' if ', 1) if ' if ' in cond else ('', cond)
    donde += ' ' if donde else ''
    return [f'execute {donde}if {c} run say OK {que}', f'execute {donde}unless {c} run say FALLO {que}']
N = lambda g: f'gamemode {g} @a'
TER = '[voltaje_espacio:termico=true]'
# --- la ciudad
esc(579, 580, [N('spectator'), IR('ciudad', -62, 26, -46)], ['schedule function escena:e579b 3s', 'schedule function escena:e579c 9s'], 14, 16)
f('e579b', IR('ciudad', 70, 8, 62)); f('e579c', IR('ciudad', -40, -26, 50))
esc(580, 581, [N('survival'), IR('ciudad', 0, 0.1, -11), 'execute as @a at @s run tp @s ~ ~ ~ 0 -4'], ['schedule function escena:e580b 3s', 'schedule function escena:e580c 6s', 'schedule function escena:e580d 9s'], 5, 13)
for c, g in (('b', 90), ('c', 180), ('d', 270)): f('e580' + c, N('spectator'), IR('ciudad', 0, 7, 0), f'execute as @a at @s run tp @s ~ ~ ~ {g - 90 if c == "b" else g} 14')
MIRA = 'execute as @a at @s run tp @s ~ ~ ~ facing entity @e[type=voltaje_espacio:colono_venus,tag=foto,limit=1,sort=nearest] eyes'
esc(581, 582, [N('survival'), IR('ciudad', 0, 0.1, -11), 'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:colono_venus ^ ^ ^2 {NoAI:1b,Oficio:3,Tags:["foto"],PersistenceRequired:1b}', MIRA], ['schedule function escena:e581m 2s'], 4, 10)
f('e581m', MIRA)
esc(582, 583, [N('survival'), IR('ciudad', 6, 0.1, -11), 'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:colono_venus ^ ^ ^2 {NoAI:1b,Oficio:0,Tags:["foto"],PersistenceRequired:1b}', MIRA], ['schedule function escena:e581m 2s'], 4, 9)
esc(583, 584, [N('creative'), IR('cabrestante', 1.9, 0.6, 0.9)], ['schedule function escena:e583b 7s'], 5, 11)
f('e583b', N('spectator'), IR('cabrestante', 7, 4, 9))
esc(584, 585, [N('creative'), IR('corazon', 0.4, -0.9, 2.6)], [], 4, 9)
COSAS = ['cristal_bismuto', 'lingote_bismuto', 'placa_termica', 'capsula_frio', 'martillo_volcanico', 'globo_venusiano', 'plancton_nubes', 'caparazon_escoria', 'corazon_magma']
esc(585, 0, [N('survival'), IR('ciudad', 0, 0.1, -9), 'execute as @a at @s run tp @s ~ ~ ~ 160 6', *TRAJE(TER), *(f'item replace entity @a hotbar.{i} with voltaje_espacio:{n}' for i, n in enumerate(COSAS)),
             *(f'item replace entity @a inventory.{i} with voltaje_espacio:{n}' for i, n in enumerate(('cabrestante', 'corazon_ciudad', 'condensador_nubes', 'vejiga', 'alga_aerea', 'drusa_bismuto', 'mena_bismuto', 'roca_venusiana', 'roca_cuarteada',
              'casco_ciudad', 'suelo_ciudad', 'cristal_dorado', 'luz_ciudad', 'lona_globo', 'azufre', 'bloque_bismuto', 'ladrillos_venusianos', 'polvo_venusiano'))),
             'item replace entity @a inventory.18 with voltaje_espacio:casco_espacial' + TER, 'item replace entity @a inventory.19 with voltaje_espacio:mochila_espacial' + TER], [], 4, 40)
# --- bajar en la góndola, el suelo, los cangrejos y el coloso
esc(587, 588, [N('survival'), *TRAJE(''), IR('cabrestante', 1.9, 0.6, 1.4), 'execute as @a at @s run tp @s ~ ~ ~'], ['voltaje_espacio venus subir @a[limit=1]', 'schedule function escena:e587b 38s'], 5, 40)
f('e587b', *bien('in voltaje_espacio:venus if entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=0,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:gondola"}}}]', 'la góndola baja con un jugador dentro'))
f('e588', 'give @a voltaje_espacio:capsula_frio 8', 'schedule function escena:e588a 1s')
f('e588a', 'say ESCENA 588', 'schedule function escena:e588b 12s', 'schedule function escena:e588c 19s', 'schedule function escena:e589 22s')
f('e588b', 'execute store result score a prueba run voltaje_espacio venus calor @a[limit=1]', *bien('score a prueba matches 12..', 'abajo el traje se calienta'), 'tellraw @a {"score":{"name":"a","objective":"prueba"}}',
  *bien('entity @a[advancements={voltaje_espacio:gondola=true,voltaje_espacio:suelo_venus=true}]', 'y da los logros de la góndola y del suelo'))
f('e588c', 'execute store result score b prueba run voltaje_espacio venus calor @a[limit=1]', *bien('score b prueba < a prueba', 'una cápsula de frío lo enfría'))
esc(589, 590, [N('creative'), *TRAJE(TER), 'item replace entity @a hotbar.0 with voltaje_espacio:capsula_frio 8', IR('sonda_perdida', 16, 1, 16)],
    ['execute at @a run summon voltaje_espacio:cangrejo_escoria ^-1 ^1 ^4 {Tags:["foto"],Piedra:1b,PersistenceRequired:1b}', 'execute at @a run summon voltaje_espacio:cangrejo_escoria ^1.5 ^1 ^6 {Tags:["foto"],Piedra:1b,PersistenceRequired:1b}',
     'schedule function escena:e589c 1s', 'schedule function escena:e589b 14s'], 12, 17)
f('e589c', N('survival'), 'execute as @a at @s run tp @s ~ ~ ~ ~ 25')
f('e589b', 'execute in voltaje_espacio:venus run kill @e[tag=foto]')
esc(590, 591, [N('spectator'), IR('ciudad', 0, -95, 0), 'execute as @a at @s run tp @s ~ ~ ~ 45 18'], ['schedule function escena:e590b 3s', 'schedule function escena:e590c 15s'], 8, 27)
f('e590b', IR('tierras_altas_venusianas', -30, 45, -30)); f('e590c', IR('volcanes_venusianos', -40, 50, -40))
esc(591, 592, [N('spectator'), IR('sonda_perdida', 6, 7, -13)], ['schedule function escena:e591b 4s'], 12, 9)
f('e591b', IR('sonda_perdida', -5, 3, 9))
esc(592, 593, [N('spectator'), IR('trono_coloso', 0, 26, -34)], ['schedule function escena:e592b 3s'], 13, 9)
f('e592b', IR('coloso', 3, 4, 13))
esc(593, 594, [N('survival'), *TRAJE(TER), 'item replace entity @a hotbar.0 with voltaje_espacio:martillo_volcanico', 'item replace entity @a hotbar.1 with voltaje_espacio:capsula_frio 16', 'effect give @a resistance infinite 4 true',
               IR('coloso', 0, 1, 12)], [], 3, 58)
f('e593', *LIMPIO[:1], *LIMPIO[1:], N('survival'), *TRAJE(TER), 'item replace entity @a hotbar.0 with voltaje_espacio:martillo_volcanico', 'item replace entity @a hotbar.1 with voltaje_espacio:capsula_frio 16', IR('coloso', 0, 1, 12), 'schedule function escena:e593a 3s')
f('e594', IR('coloso', 0, 0.5, 8), 'schedule function escena:e594a 1s')
f('e594a', 'say ESCENA 594', 'execute as @a at @s run voltaje_espacio venus agrietar', 'execute at @a store result score a prueba run voltaje_espacio venus estado', *bien('score a prueba matches 6', 'con frío se le abre el pecho'),
  'schedule function escena:e594b 4s', 'schedule function escena:e594c 9s', 'schedule function escena:fin 14s')
f('e594b', 'execute in voltaje_espacio:venus as @e[type=voltaje_espacio:coloso] run damage @s 5000 minecraft:player_attack by @a[limit=1]')
f('e594c', *bien('entity @a[advancements={voltaje_espacio:coloso=true}]', 'al apagarlo da su logro'))
# --- volar: el globo y la manta
esc(596, 597, [N('survival'), *TRAJE(''), IR('ciudad', 0, 0.1, -3), 'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:globo_venusiano ~ ~0.2 ~ {Tags:["foto"],Energia:400000}'],
    ['ride @a[limit=1] mount @e[tag=foto,type=voltaje_espacio:globo_venusiano,limit=1]', 'schedule function escena:e596b 24s'], 4, 27)
f('e596b', *bien('in voltaje_espacio:venus if entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=241,dy=100,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:globo_venusiano"}}}]', 'el globo sube con la tecla de saltar'), *bien('entity @a[advancements={voltaje_espacio:globo=true}]', 'y da su logro'))
f('e597', 'ride @a[limit=1] dismount', 'execute in voltaje_espacio:venus run kill @e[tag=foto]', *LIMPIO, N('survival'), *TRAJE(''), IR('ciudad', -70, 6, 60), 'execute as @a at @s run tp @s ~ ~ ~ 100 0', 'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ~ ~-1 ~ {Tags:["foto"],Silla:1b,Tame:1b,PersistenceRequired:1b}',
  'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ^4 ^2 ^14 {PersistenceRequired:1b,Tags:["foto"]}', 'execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ^-6 ^4 ^20 {PersistenceRequired:1b,Tags:["foto"]}',
  'schedule function escena:e597m 2t', 'schedule function escena:e597a 4s')
f('e597m', 'ride @a[limit=1] mount @e[tag=foto,type=voltaje_espacio:manta_nubes,limit=1,nbt={Silla:1b}]')
f('e597a', 'say ESCENA 597', 'schedule function escena:e597b 17s', 'schedule function escena:e598 20s')
f('e597b', *bien('in voltaje_espacio:venus if entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=208,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:manta_nubes"}}}]', 'la manta vuela con un jugador encima'))
f('e598', 'ride @a[limit=1] dismount', 'execute in voltaje_espacio:venus run kill @e[tag=foto]', *LIMPIO, N('creative'), IR('ciudad', 0, 0.1, -9), 'execute as @a at @s run tp @s ~ ~ ~ 0 0', 'execute at @a run setblock ^ ^ ^3 voltaje_espacio:condensador_nubes{Energia:200000}',
  'execute at @a run setblock ^2 ^ ^4 voltaje_espacio:corazon_ciudad{Energia:900000}', 'execute at @a run setblock ^-2 ^ ^4 voltaje_espacio:jardin', 'execute as @a at @s run tp @s ~ ~ ~ 0 27', 'schedule function escena:e598a 5s')
f('e598', *[l for l in open(f'{F}/e598.mcfunction').read().split('\n') if l and 'jardin' not in l])
f('e598a', 'say ESCENA 598', 'schedule function escena:e599 9s')
esc(599, 0, [N('spectator'), IR('ciudad', -70, -28, -60), 'execute as @a at @s run tp @s ~ ~ ~ 45 -6'], ['schedule function escena:e599b 3s', 'schedule function escena:e599c 6s'], 6, 10)
f('e599b', IR('ciudad', 60, -14, -70), 'execute as @a at @s run tp @s ~ ~ ~ 200 -4'); f('e599c', IR('ciudad', 0, 30, -20), 'execute as @a at @s run tp @s ~ ~ ~ 120 -50')
# --- Ponder
f('e601', *LIMPIO, N('survival'), 'execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0', *(f'item replace entity @a hotbar.{i} with voltaje_espacio:{n}' for i, n in enumerate(('placa_termica', 'cabrestante', 'corazon_ciudad', 'globo_venusiano'))), 'schedule function escena:e601a 4s')
f('e601a', 'say ESCENA 601')
print(len(os.listdir(F)), 'funciones')

"""Las escenas de fotos del parque (.github/escena-feria): un parque entero en un mundo llano, con dos montañas, noria, coches de choque y puestos."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-feria')
shutil.rmtree(R, ignore_errors=True)
D = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(D); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El parque para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{D}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
F = 'voltaje_feria:'; Y = -60
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
def maq(n, x, z, nbt='', cara='north'): return f'setblock {x} {Y} {z} {F}{n}[facing={cara}]{{Energia:400000{nbt}}}'
# las máquinas del parque, para que no se queden sin batería
SITIOS = [(0, 0), (0, 60), (0, 140), (30, -24), (-34, -30), (0, -40), (8, -30), (-8, -30)]
f('energia', *[f'data modify block {x} {Y} {z} Energia set value 400000' for x, z in SITIOS], 'schedule function escena:energia 20s')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements')), 'gamerule keepInventory true', 'difficulty peaceful', 'time set 4000', 'weather clear',
  'forceload add -64 -64 95 47', 'forceload add -64 48 95 175', 'schedule function escena:montar2 14s', 'schedule function escena:montado 34s')
SUELO = lambda x0, z0, x1, z1: f'fill {x0} {Y - 1} {z0} {x1} {Y - 1} {z1} minecraft:smooth_stone'
BORDE = lambda x0, z0, x1, z1: f'fill {x0} {Y - 1} {z0} {x1} {Y - 1} {z1} minecraft:polished_andesite'
f('montar2', BORDE(-4, -64, 4, -5), SUELO(-3, -64, 3, -5), BORDE(-44, -38, 48, -33), SUELO(-44, -37, 48, -34), SUELO(-3, -37, 3, -34), BORDE(-10, -5, 10, 1), SUELO(-9, -4, 9, 0),
  # las dos montañas, y una estación vacía para construir
  maq('estacion_montana', 0, 0), f'voltaje_feria modelo 0 {Y} 0 1', maq('estacion_montana', 0, 60, ',Colores:[B;4b,11b,14b,5b]'), f'voltaje_feria modelo 0 {Y} 60 2', maq('estacion_montana', 0, 140),
  maq('noria', 30, -24, ',Ajustes:[B;2b,2b,0b,10b,1b,1b]'),
  # la pista de los coches, con su borde
  f'fill -43 {Y} -29 -28 {Y} -16 minecraft:smooth_quartz_slab', f'fill -42 {Y} -28 -29 {Y} -17 air', f'fill -42 {Y - 1} -28 -29 {Y - 1} -17 {F}pista_choque', maq('cabina_choque', -34, -30, ',Dura:40,Pilotos:1b'),
  *[f'summon {F}coche_choque {x} {Y} {z} {{Color:{c}}}' for x, z, c in ((-40, -26, 14), (-36, -25, 4), (-31, -26, 11), (-39, -20, 5), (-34, -19, 10), (-31, -21, 1))],
  maq('taquilla', 0, -40, ',Precio:2,Quiero:1b,Opina:4f'), maq('puesto_algodon', 8, -30, ',Algodon:[I;40,4,0,0]'), maq('martillo_feria', -8, -30),
  *[f'setblock {x} {Y + y} {z} {F}poste_luces[punta={"true" if y == 2 else "false"}]' for x in (-5, 5) for z in (-52, -44, -32, -24, -16, -8) for y in range(3)],
  *[f'setblock {x} {Y + y} -32 {F}poste_luces[punta={"true" if y == 2 else "false"}]' for x in (-26, -16, 16, 24, 40) for y in range(3)],
  *[f'setblock {-3 + i * 2} {Y} -58 {F}{n}[facing=north]' for i, n in enumerate(('peluche_creeper', 'peluche_vaca', 'peluche_dino', 'peluche_pato'))],
  # algún árbol, para que no sea solo hierba
  *[f'place feature minecraft:{t} {x} {Y} {z}' for x, z, t in ((-14, -44, 'oak'), (14, -46, 'cherry'), (-24, -46, 'cherry'), (26, -44, 'oak'), (-14, -14, 'oak'), (12, -14, 'cherry'), (40, -46, 'cherry'), (-40, -46, 'oak'), (-20, -10, 'cherry'), (20, 14, 'oak'), (34, 18, 'cherry'), (8, 20, 'oak'))],
  'function escena:energia')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a saturation infinite 0 true']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def pasos(n, *p):
    """Dentro de una escena: (segundos, órdenes...) una detrás de otra."""
    r = []
    for i, (s, *o) in enumerate(p):
        f(f'e{n}_{i}', *o); r.append(f'schedule function escena:e{n}_{i} {s}s')
    return r
MONTA = lambda que, x, y, z: f'execute positioned {x} {y} {z} run ride @a[limit=1] mount @e[type={F}{que},limit=1,sort=nearest]'
DIA, NOCHE = 'time set 4000', 'time set 18000'

# --- el parque entero, de día y de noche
PANO = lambda n: pasos(n, (4, VE(-60, Y + 26, -50, 4, Y + 6, 0)), (8, VE(3, Y + 5, -62, 0, Y + 5, -30)), (12, VE(60, Y + 16, 50, 10, Y + 8, 20)))
esc(673, 674, [N('spectator'), DIA, VE(50, Y + 34, -70, 4, Y + 4, -8)], [f'voltaje_feria salir 0 {Y} 0', f'voltaje_feria salir 0 {Y} 60', *PANO(673)], 24, 16)
esc(674, 675, [N('spectator'), NOCHE, VE(50, Y + 34, -70, 4, Y + 4, -8)], [f'voltaje_feria salir 0 {Y} 0', f'voltaje_feria salir 0 {Y} 60', *PANO(674)], 40, 16)
# --- las montañas: la estación de cerca, el tren por fuera, y dentro: en el primer asiento y desde fuera
esc(675, 676, [N('spectator'), DIA, VE(-7, Y + 3, -5, 1, Y + 1, 3)], pasos(675, (3, VE(10, Y + 2.2, 9, 5, Y + 1.2, 3.5)), (6, VE(0.5, Y + 1.7, -3, 0.5, Y + 0.8, 0))), 40, 10)
esc(676, 677, [N('spectator'), VE(44, Y + 9, 52, 22, Y + 6, 31)], [f'voltaje_feria salir 0 {Y} 0'], 4, 46)
esc(677, 678, [N('survival'), f'tp @a 7 {Y} 1 -90 0', MONTA('vagon', 7, Y, 3.5)], [], 2, 64)
esc(678, 0, [N('survival'), f'tp @a 7 {Y} 61 -90 0', MONTA('vagon', 7, Y, 63.5)], [], 2, 60)
# --- el constructor
esc(680, 0, [N('creative'), DIA, f'tp @a 0.5 {Y} 137.8 0 24', 'schedule function escena:e680_0 8s'], [], 24, 90)
f('e680_0', f'execute unless block 0 {Y} 140 {F}estacion_montana run ' + maq('estacion_montana', 0, 140))
# --- la noria y los coches de choque, por fuera y por dentro
esc(682, 683, [N('spectator'), DIA, VE(30, Y + 8, -56, 30, Y + 15, -21)], pasos(682, (4, VE(16, Y + 3, -36, 26, Y + 6, -21)), (8, NOCHE, VE(30, Y + 8, -56, 30, Y + 15, -21)), (12, f'data merge block 30 {Y} -24 {{Ajustes:[B;2b,2b,1b,10b,1b,1b]}}'), (16, f'data merge block 30 {Y} -24 {{Ajustes:[B;2b,2b,2b,14b,1b,1b]}}')), 24, 20)
esc(683, 684, [N('survival'), NOCHE, f'tp @a 30 {Y} -26 0 0', MONTA('cabina', 30, Y, -21)], [], 3, 30)
esc(684, 685, [N('spectator'), DIA, VE(-25, Y + 7, -36, -35, Y, -22), f'data merge block -34 {Y} -30 {{Solo:1b}}', f'summon villager -30 {Y} -31'], [f'ride @e[type=villager,limit=1] mount @e[type={F}coche_choque,limit=1]'], 6, 22)
esc(685, 686, [N('survival'), 'kill @e[type=villager]', f'tp @a -36 {Y} -24 0 0', MONTA('coche_choque', -36, Y, -25)], [], 24, 34)
# --- los puestos, la gente y las pantallas
esc(686, 687, [N('spectator'), DIA, VE(4, Y + 3.4, -56, 0, Y + 1.4, -40)], pasos(686, (12, VE(12, Y + 2.4, -36, 8, Y + 1, -30)), (18, VE(-12, Y + 2.6, -37, -8, Y + 2.4, -30)), (24, VE(0, Y + 2, -62, 0, Y + 0.4, -58))), 6, 30)
esc(687, 688, [N('survival'), f'tp @a -7.5 {Y} -32.4 0 20'], pasos(687, (3, f'tp @a -7.5 {Y} -33.4 0 -22')), 3, 16)
for n, x, z in ((688, 30, -24), (689, -34, -30), (690, 0, -40), (691, 8, -30)):
    esc(n, n + 1, [N('creative'), f'tp @a {x + 0.5} {Y} {z - 1.9} 0 25'], [], 5, 8)
COSAS = ['tramo_via 64', 'coche_choque', 'algodon_azucar', 'globo', 'peluche_creeper', 'peluche_dino', 'poste_luces 16', 'estacion_montana', 'martillo_feria']
MAS = ['noria', 'cabina_choque', 'taquilla', 'puesto_algodon', 'pista_choque 64', 'peluche_vaca', 'peluche_pato', *[f'globo[{F}color={c}]' for c in (4, 5, 11, 10, 1)], *[f'coche_choque[{F}color={c}]' for c in (4, 11, 5)], *[f'algodon_azucar[{F}color={c}]' for c in (1, 2, 3)]]
esc(692, 0, [N('survival'), VE(14, Y, -52, 14, Y + 1, -20), *(f'item replace entity @a hotbar.{i} with {F}{n}' for i, n in enumerate(COSAS)), *(f'item replace entity @a inventory.{i} with {F}{n}' for i, n in enumerate(MAS))], [], 3, 26)
# --- Ponder
esc(695, 0, [N('survival'), VE(14, Y, -52, 14, Y + 1, -60), *(f'item replace entity @a hotbar.{i} with {F}{n}' for i, n in enumerate(('estacion_montana', 'noria', 'cabina_choque', 'taquilla')))], [], 6, 460)
print(len(os.listdir(D)), 'funciones')

"""Las escenas de fotos de Voltaje: Cocina (.github/escena-cocina): un restaurante con su cocina, en un mundo llano."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-cocina')
shutil.rmtree(R, ignore_errors=True)
D = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(D); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El restaurante para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{D}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
F = 'voltaje_cocina:'; Y = -60
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
APARATOS = []
def maq(n, x, z, cara='south', nbt='', e=40000):
    APARATOS.append((x, z, e)); return f'setblock {x} {Y} {z} {F}{n}[facing={cara}]{{Energia:{e}{nbt}}}'
def enc(x, z, cara='south'): return f'setblock {x} {Y} {z} {F}encimera[facing={cara}]'
def caja(a, b, c, d, e, g, que, *mas): return f'fill {a} {b} {c} {d} {e} {g} {que}' + (' ' + mas[0] if mas else '')
PLATOS = ['ensalada', 'hamburguesa', 'tacos', 'sushi', 'helado', 'tortilla', 'paella', 'pulpo', 'crema_setas', 'curry', 'cocido', 'patatas_fritas', 'churros', 'alitas', 'pizza', 'tarta_tesla', 'macarons']
hecho = lambda p, n=3: f'{{id:"{F}{p}",count:1,components:{{"{F}estrellas":{n}}}}}'
MESAS = [(x, z, c) for z in (3, 7) for x, c in ((-9, 'red'), (-4, 'cyan'), (4, 'red'), (9, 'cyan'))]
CAJA, CHEF, PASES, COFRE = (3, 10), (0, -4), [-4, -2, 0, 2, 4], (1, -4)
CARTA = (1 << 17) - 1
def llena(vacio=False):
    """Los cinco pases, con todos los platos hechos (o sin nada)."""
    r = []
    for i, x in enumerate(PASES):
        for k in range(6):
            r.append(f'data modify block {x} {Y} -1 Plato{k} set value ' + ('{}' if vacio else hecho(PLATOS[(i * 6 + k) % 17])))
    return r
DESPENSA = [('minecraft:bread', 64), ('minecraft:beef', 64), (F + 'queso', 64), (F + 'lechuga', 64), (F + 'tomate', 64), (F + 'cebolla', 64), ('minecraft:potato', 64), ('minecraft:egg', 16), (F + 'plato', 64), ('minecraft:chicken', 64), (F + 'arroz', 64), (F + 'tentaculo', 64), ('minecraft:sugar', 64), ('minecraft:wheat', 64), ('minecraft:cod', 64), ('minecraft:dried_kelp', 64)]
montar = [
    # el suelo: madera en la sala, damero en la cocina y la calle delante
    caja(-14, Y - 1, -10, 14, Y - 1, 12, 'smooth_stone'), caja(-12, Y - 1, 0, 12, Y - 1, 11, 'spruce_planks'), caja(-12, Y - 1, -8, 12, Y - 1, -1, F + 'suelo_damero'), caja(-30, Y - 1, 14, 30, Y - 1, 19, 'smooth_stone'), caja(-1, Y - 1, 12, 1, Y - 1, 14, 'polished_andesite'),
    # las paredes, con ventanales a la calle; la de la cocina, de azulejo
    caja(-13, Y, -9, 13, Y + 4, -9, 'bricks'), caja(-13, Y, -9, -13, Y + 4, 12, 'bricks'), caja(13, Y, -9, 13, Y + 4, 12, 'bricks'), caja(-13, Y, 12, 13, Y + 4, 12, 'bricks'),
    caja(-12, Y, -8, 12, Y + 3, -8, F + 'azulejo_cocina'), caja(-12, Y, -7, -12, Y + 3, -2, F + 'azulejo_cocina'), caja(12, Y, -7, 12, Y + 3, -2, F + 'azulejo_cocina'),
    *[caja(x, Y + 1, 12, x + 3, Y + 3, 12, 'glass_pane') for x in (-11, -6, 3, 8)], *[caja(x, Y + 1, z, x, Y + 3, z + 3, 'glass_pane') for x in (-13, 13) for z in (2, 7)], caja(-1, Y, 12, 1, Y + 2, 12, 'air'),
    # entre la cocina y la sala: los pases, con su hueco, y una puerta a cada lado
    caja(-12, Y, -1, 12, Y + 4, -1, F + 'azulejo_cocina'), caja(-5, Y + 1, -1, 5, Y + 2, -1, 'air'), caja(8, Y, -1, 9, Y + 2, -1, 'air'), caja(-9, Y, -1, -8, Y + 2, -1, 'air'),
    *[maq('pase', x, -1, e=100000) for x in PASES], *[enc(x, -1, 'north') for x in (-5, -3, -1, 1, 3, 5)],
    # los fogones
    *[enc(x, -7) for x in (-10, -9, -8, -5, -2, 1, 4, 5, 6, 7)], maq('cocina_electrica', -7, -7, nbt=',Util:1'), maq('cocina_electrica', -6, -7, nbt=',Util:2'), maq('cocina_electrica', -4, -7), maq('cocina_electrica', -3, -7, nbt=',Util:1'), maq('freidora', -1, -7), maq('freidora', 0, -7), maq('horno_pizza', 2, -7), maq('horno_pizza', 3, -7),
    *[f'setblock {x} {Y + 2} -7 {F}campana_extractora[facing=south]' for x in (-7, -6, -4, -3, -1, 0)],
    # el robot cocinero, con la despensa al lado
    maq('robot_cocinero', *CHEF, 'north', e=200000), f'setblock {COFRE[0]} {Y} {COFRE[1]} chest[facing=north]{{Items:[' + ','.join(f'{{Slot:{i}b,id:"{q}",count:{n}}}' for i, (q, n) in enumerate(DESPENSA)) + ']}', f'setblock 7 {Y + 2} -2 {F}pantalla_pedidos[facing=north]',
    # la sala
    maq('caja_registradora', *CAJA, 'west', f',Quiero:0b,Carta:{CARTA},Precios:1,Caja:37,Servidos:18,Opina:4.1f', 50000),
    *[l for x, z, c in MESAS for l in (f'setblock {x} {Y} {z} {F}mesa[color={c}]', *[f'setblock {x + a} {Y} {z + b} {F}silla[facing={d},color={c}]' for a, b, d in ((-1, 0, 'east'), (1, 0, 'west'), (0, -1, 'south'), (0, 1, 'north'))])],
    *[caja(-13, Y + 5, z, 13, Y + 5, z, 'stripped_spruce_log[axis=x]') for z in (-5, 3, 7)], *[f'setblock {x} {Y + 4} {z} {F}lampara_comedor' for x in (-9, -4, 0, 4, 9) for z in (3, 7)], *[f'setblock {x} {Y + 4} -5 {F}lampara_comedor' for x in (-8, -3, 2, 7)],
    *[f'setblock {x} {Y} 11 smooth_quartz' for x in (-11, -10, -9, -8, 8, 9, 10, 11)], *[f'setblock {x} {Y + 1} 11 potted_{p}' for x, p in zip((-11, -10, -9, -8, 8, 9, 10, 11), ('red_tulip', 'fern', 'azalea_bush', 'poppy', 'orange_tulip', 'flowering_azalea_bush', 'fern', 'red_tulip'))],
    f'setblock 0 {Y + 3} 0 {F}estrella_voltaje[facing=south]',
    *[f'place feature minecraft:{t} {x} {Y} {z}' for x, z, t in ((-20, 9, 'cherry'), (20, 9, 'cherry'), (-19, -6, 'oak'), (20, -7, 'oak'), (-24, 24, 'oak'), (24, 25, 'cherry'))],
    # más allá, las cinco mesas con todos los platos
    caja(36, Y - 1, -6, 52, Y - 1, 6, F + 'suelo_damero'), *[f'setblock {40 + i * 2} {Y} 0 {F}mesa[color={c}]{{' + ','.join(f'Plato{k}:{hecho(PLATOS[i * 4 + k])}' for k in range(4) if i * 4 + k < 17) + '}' for i, c in enumerate(('white', 'light_blue', 'red', 'lime', 'orange'))],
    # y el campo para probar lo que hacen
    caja(60, Y, 20, 64, Y + 6, 20, 'bricks')]
f('energia', *[f'data modify block {x} {Y} {z} Energia set value {e}' for x, z, e in APARATOS], 'schedule function escena:energia 5s')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements')), 'gamerule keepInventory true', 'difficulty normal', 'time set 4000', 'weather clear',
  'forceload add -48 -32 79 47', 'schedule function escena:montar2 8s', 'schedule function escena:montado 14s')
f('montar2', *montar, 'function escena:energia')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true']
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
C3 = f'{CAJA[0]} {Y} {CAJA[1]}'
FUERA = [f'data modify block {C3} Quiero set value 0b', f'kill @e[type={F}cliente]', f'kill @e[type={F}robot_camarero]', 'kill @e[type=item]', *llena(True)]
ABRE = [f'data modify block {C3} Quiero set value 1b']
ROBOT = [f'summon {F}robot_camarero {x} {Y} 1.5 {{Energia:60000,Color:{c}}}' for x, c in ((-2.5, 9), (2.5, 3))]
SIENTA = lambda n: f'{F[:-1]} sentados {C3} {n}'
# --- el restaurante: desde arriba, desde la puerta, desde una mesa y la cocina
esc(711, 712, [N('spectator'), DIA, *FUERA, *ABRE, *ROBOT, VE(-17, Y + 14, 24, 0, Y, 2), 'schedule function escena:e711_s 3s'], pasos(711, (4, VE(-0.5, Y + 2, 11.2, 0, Y + 1.4, 0)), (8, VE(-11.4, Y + 2.2, 9.6, -3, Y + 0.8, 3)), (12, VE(9.5, Y + 2.6, -2.6, -3, Y + 0.8, -6))), 6, 17)
f('e711_s', SIENTA(18), *llena())
# --- por la noche, desde la calle y dentro
esc(712, 713, [N('spectator'), NOCHE, VE(-15, Y + 3.5, 21, 0, Y + 2, 8)], pasos(712, (4, VE(10.8, Y + 2.8, 10.6, -2, Y + 1, 2)), (8, VE(-4, Y + 2.2, 0.8, -4, Y + 0.9, 3.5))), 3, 13)
# --- los dos robots
esc(713, 714, [N('spectator'), DIA, *FUERA, *ABRE, *ROBOT, VE(-1.6, Y + 2.3, -6.4, 0.5, Y + 0.9, -3.5), 'schedule function escena:e713_s 2s'], pasos(713, (18, VE(0.5, Y + 2.3, 5.4, 0, Y + 0.9, 0)), (28, VE(-6.4, Y + 1.9, 5.2, -2, Y + 0.7, 0.5)), (33, *llena()), (40, VE(-1, Y + 3.4, 9.5, -2, Y + 0.6, 3))), 8, 52)
f('e713_s', SIENTA(4), f'data modify block {CHEF[0]} {Y} {CHEF[1]} Chef set value [I;0,-1,0,0]')
# --- el crítico
esc(714, 0, [N('spectator'), TARDE, *FUERA, *llena(), *ROBOT, *ABRE, VE(-1.5, Y + 2, 6, 0.5, Y + 1, 14), 'schedule function escena:e714_s 4s'], pasos(714, *[(3 + i * 1, f'execute as @e[type={F}cliente,limit=1] at @s run tp @a ^1.6 ^1.9 ^2.4 facing entity @s eyes') for i in range(44)]), 5, 50)
f('e714_s', f'{F[:-1]} critico {C3}')
# --- cocinando: cortar y montar una hamburguesa, y hacer una tortilla
esc(717, 718, [N('survival'), DIA, *FUERA, f'tp @a -8.5 {Y} -4.9 180 42', *mano(F + 'cuchillo', F + 'tomate 8', F + 'pan_cortado', F + 'carne_burger', F + 'queso_lonchas', F + 'lechuga_troceada', F + 'tomate_rodajas 4', F + 'plato 4')], [], 12, 34)
esc(718, 719, [N('survival'), f'tp @a -3.5 {Y} -4.9 180 42', *mano(F + 'sarten', F + 'patatas_cortadas', F + 'cebolla_picada', 'egg', F + 'plato 4', F + 'recetario')], [], 5, 44)
# --- las pantallas: la caja, el robot cocinero y el recetario
esc(719, 720, [N('creative'), *ABRE, f'tp @a 0.9 {Y} 10.5 -90 24', SIENTA(3)], [], 5, 14)
esc(720, 721, [N('creative'), f'tp @a 0.5 {Y} -6 0 30'], [], 4, 10)
esc(721, 0, [N('survival'), f'tp @a -6.5 {Y} -4.6 180 20', *mano(F + 'recetario')], [], 4, 24)
# --- los 17 platos de cerca
esc(724, 725, [N('spectator'), DIA, VE(44.5, Y + 3.2, 3.4, 44.5, Y + 0.6, 0.2)], pasos(724, *[(2 + i * 2, VE(40.5 + i * 2, Y + 0.3, 1.75, 40.5 + i * 2, Y - 0.75, 0.55)) for i in range(5)], (12, VE(38.6, Y + 0.5, 2.6, 44, Y - 1.4, -0.4))), 4, 16)
# --- lo que hacen: gigante, diminuto, dragón, volar, rayos y ver a oscuras
def efecto(n, sigue, e, extra, x=50.5, z=30.5, g=0, h=5, dura=16, hora=DIA, carga=5):
    esc(n, sigue, [N('survival'), hora, 'kill @e[tag=bicho]', f'tp @a {x} {Y} {z} {g} {h}', *extra], [f'effect give @a {F}{e} 40 2 true'], carga, dura)
bicho = lambda t, x, z, nbt='': f'summon {t} {x} {Y} {z} {{Tags:["bicho"]{nbt}}}'
efecto(725, 726, 'gigante', [bicho('cow', 52.5, 33.5), bicho('villager', 48.6, 32.5), bicho('horse', 47, 36)])
efecto(726, 727, 'diminuto', [bicho('chicken', 51.6, 32), bicho('cow', 48.5, 34), bicho('cat', 50, 33.5)])
efecto(727, 728, 'aliento_fuego', [bicho('zombie', 50 + a, 36.5, ',NoAI:1b,Rotation:[180f,0f]') for a in (-1.5, 0.5, 2.5)], hora=NOCHE)
efecto(728, 729, 'volar', [])
efecto(729, 730, 'electrico', [bicho('zombie', 50.5 + a, z, ',NoAI:1b,Rotation:[180f,0f],Health:20f') for a, z in ((0, 32.8), (1.6, 34.5), (-1.8, 35), (0.2, 37))], hora=NOCHE)
efecto(730, 0, 'eco', [bicho(t, 50.5 + a, z, ',NoAI:1b,Rotation:[180f,0f]') for t, a, z in (('zombie', 0, 40), ('creeper', 5, 42), ('skeleton', -5, 44))], hora=NOCHE, dura=8)
# --- los objetos en la mano, y el inventario
COSAS = ['cuchillo', 'sarten', 'olla', 'recetario', 'robot_camarero', 'hamburguesa', 'pizza', 'tarta_tesla', 'encimera']
MAS = ['cocina_electrica', 'freidora', 'horno_pizza', 'pase', 'robot_cocinero', 'caja_registradora', 'pantalla_pedidos', 'mesa', 'silla', 'lampara_comedor', 'campana_extractora', 'estrella_voltaje', 'azulejo_cocina', 'suelo_damero', 'gorro_chef', 'plato', 'tentaculo', 'comida_quemada', *PLATOS[:9]]
esc(732, 0, [N('survival'), DIA, f'tp @a 0.5 {Y} 9.5 180 5', *mano(*(F + n for n in COSAS)), *(f'item replace entity @a inventory.{i} with {F}{n}' for i, n in enumerate(MAS)), f'item replace entity @a armor.head with {F}gorro_chef'], [], 3, 40)
AYUDA = ['encimera', 'cocina_electrica', 'caja_registradora', 'robot_cocinero']
esc(734, 0, [N('survival'), DIA, f'tp @a 0.5 {Y} 9.5 180 5', *mano(*(F + n for n in AYUDA))], [], 3, 300)
print(len(os.listdir(D)), 'funciones')

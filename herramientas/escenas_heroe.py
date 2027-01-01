"""Las escenas de fotos de Voltaje: Héroe (.github/escena-heroe): el garaje, el traje por dentro y por fuera, y las emergencias, en un mundo llano."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-heroe')
shutil.rmtree(R, ignore_errors=True)
D = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(D); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El garaje del traje para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{D}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
H = 'voltaje_heroe:'; Y = -60
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
APARATOS = []
def maq(n, x, z, cara='south', nbt='', e=400000):
    APARATOS.append((x, z, e)); return f'setblock {x} {Y} {z} {H}{n}[facing={cara}]{{Energia:{e}{nbt}}}'
def caja(a, b, c, d, e, g, que, *mas): return f'fill {a} {b} {c} {d} {e} {g} {que}' + (' ' + mas[0] if mas else '')
FE = dict(chatarra=250000, clasico=1000000, sombra=800000, coloso=3000000); CH = dict(chatarra=120, clasico=260, sombra=180, coloso=700)
MODS = dict(chatarra=1, clasico=15, sombra=7, coloso=15)
traje = lambda m, chapa=None, fe=None: f'{{id:"{H}traje_{m}",count:1,components:{{"voltaje:energia":{FE[m] if fe is None else fe},"{H}chapa":{CH[m] if chapa is None else chapa},"{H}modulos":{MODS[m]}}}}}'
def vitrina(x, z, m, cara='south'):
    return [f'setblock {x} {Y} {z} {H}vitrina_traje[facing={cara},half=lower]{{Traje:{traje(m)}}}', f'setblock {x} {Y + 1} {z} {H}vitrina_traje[facing={cara},half=upper]']
CENTRAL = (8, -3)
montar = [
    # el taller: suelo claro con franjas, tres paredes de hormigón con luces y el techo con vigas, abierto por delante
    caja(-14, Y - 1, -9, 14, Y - 1, 12, 'polished_andesite'), caja(-12, Y - 1, -7, 12, Y - 1, 8, 'light_gray_concrete'), caja(-3, Y - 1, -3, 3, Y - 1, 3, 'gray_concrete'), caja(-12, Y - 1, 8, 12, Y - 1, 8, 'yellow_concrete'),
    caja(-13, Y, -8, 13, Y + 6, -8, 'gray_concrete'), caja(-13, Y, -8, -13, Y + 6, 8, 'gray_concrete'), caja(13, Y, -8, 13, Y + 6, 8, 'gray_concrete'),
    *[caja(x, Y, -7, x, Y + 6, -7, 'polished_deepslate') for x in (-12, -6, 6, 12)], *[caja(x, Y + 5, -7, x + 3, Y + 5, -7, 'sea_lantern') for x in (-10, -2, 7)],
    caja(-13, Y + 7, -8, 13, Y + 7, 8, 'smooth_stone'), *[caja(-13, Y + 6, z, 13, Y + 6, z, 'polished_deepslate') for z in (-4, 0, 4, 8)], *[caja(x, Y + 6, z, x + 1, Y + 6, z, 'sea_lantern') for x in (-8, -1, 6) for z in (-2, 2, 6)],
    # la plataforma, las vitrinas, la central y las estatuas de la entrada
    maq('plataforma_montaje', 0, 0, nbt=f',Elegido:0,Acero:24,Traje0:{traje("clasico")},Traje1:{traje("chatarra", 60)}', e=2000000),
    *[l for x, m in ((-10, 'chatarra'), (-8, 'clasico'), (-4, 'sombra'), (4, 'coloso')) for l in vitrina(x, -6, m)],
    maq('central_emergencias', *CENTRAL, nbt=',Encendida:0b,Ritmo:1,Resueltas:12,Espera:24000,Famosos:{iker:150,Marta:62,Leo:31}', e=60000),
    *[f'setblock {x} {Y} 11 {H}estatua_heroe[facing=south]{{Postura:{i},Modelo:{m}}}' for i, (x, m) in enumerate(((-9, 1), (-3, 2), (3, 3), (9, 0)))],
    f'setblock 11 {Y} -6 chest[facing=south]', f'setblock 10 {Y} -6 smithing_table', f'setblock -11 {Y} 2 anvil[facing=east]',
    *[f'place feature minecraft:oak {x} {Y} {z}' for x, z in ((-22, 14), (22, 15), (-20, -10), (21, -12))],
    # el campo de tiro: una tapia al fondo
    caja(36, Y - 1, 20, 64, Y - 1, 62, 'grass_block'), caja(40, Y, 58, 60, Y + 7, 58, 'stone_bricks'), caja(42, Y, 57, 58, Y + 5, 57, 'hay_block')]
f('energia', *[f'data modify block {x} {Y} {z} Energia set value {e}' for x, z, e in APARATOS], 'schedule function escena:energia 5s')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements')), 'gamerule keepInventory true', 'difficulty normal', 'time set 4000', 'weather clear',
  'forceload add -48 -48 111 111', 'schedule function escena:montar2 8s', 'schedule function escena:montado 14s')
f('montar2', *montar, 'function escena:energia')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
NADA = 'execute as @a run voltaje_heroe traje @s nada'
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', NADA, 'kill @e[tag=bicho]', f'kill @e[type={H}centinela]']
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
VESTIR = lambda m, como='': f'execute as @a run voltaje_heroe traje @s {m}{" " + como if como else ""}'
ORDEN = lambda q, d=0: f'execute as @a run voltaje_heroe orden @s {q} {d}'
bicho = lambda t, x, z, nbt=',NoAI:1b,Rotation:[180f,0f]': f'summon {t} {x} {Y} {z} {{Tags:["bicho"]{nbt}}}'
PLATA = [f'data merge block 0 {Y} 0 {{Elegido:0,Acero:24,Traje0:{traje("clasico")},Traje1:{traje("chatarra", 60)}}}']
# --- el garaje, de día y de noche
esc(735, 736, [N('spectator'), DIA, *PLATA, VE(-9, Y + 4.5, 7, 1, Y + 1, -2)], pasos(735, (3, VE(0.5, Y + 0.9, 4.6, 0.5, Y + 1.1, 0.5)), (6, VE(-6.5, Y + 0.4, -2.2, -6.5, Y + 1.0, -6)), (9, VE(1.2, Y + 0.2, -3.6, 4.5, Y + 1, -5.6)), (12, VE(8.5, Y + 0.3, -0.6, 8.5, Y + 0.6, -3)),
                                                                                                     (15, NOCHE, VE(0.5, Y + 2.5, 20, 0.5, Y + 2, 8)), (18, VE(-7, Y + 0.6, 14.4, -2.5, Y + 1.6, 11)), (21, VE(7, Y + 0.6, 14.4, 3, Y + 1.6, 11)), (24, DIA, VE(3.4, Y + 2.2, 3.4, 0.5, Y + 0.7, 0.5))), 5, 28)
# --- ponérselo en la plataforma, y quitárselo
esc(736, 737, [N('survival'), DIA, *PLATA, f'tp @a 0.5 {Y} 3.1 180 36'], [], 4, 40)
# --- volar: despegar, flotar y a toda velocidad; por dentro y por fuera
esc(737, 738, [N('survival'), DIA, f'tp @a 50.5 {Y} -20.5 0 -4', VESTIR('clasico')], [], 5, 34)
# --- los rayos: uno rápido, uno a tope, y desde fuera
ZOMBIS = [bicho('husk', 50.5 + a, z) for a, z in ((0, 45), (2, 46), (-2, 46.5), (4.5, 50), (-4.5, 50))]
esc(738, 739, [N('survival'), TARDE, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('clasico'), *ZOMBIS], [], 5, 26)
# --- el Unirrayo y los micromisiles
esc(739, 740, [N('survival'), NOCHE, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('clasico'), *ZOMBIS], pasos(739, (14, 'kill @e[tag=bicho]', *ZOMBIS)), 5, 30)
# --- el aterrizaje
esc(740, 741, [N('survival'), DIA, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('clasico'), *[bicho('husk', 50.5 + a, 34.5 + b, '') for a, b in ((3, 1), (-3, 0.5), (1, 3.4), (-1.5, -3))]], [f'tp @a 50.5 {Y + 34} 34.5 0 10'], 5, 14)
# --- llamarlo: las piezas llegan volando; y la maleta
esc(741, 742, [N('survival'), DIA, f'tp @a 50.5 {Y} 34.5 0 2'], [VESTIR('sombra', 'volando'), *pasos(741, (12, NADA), (14, VESTIR('coloso', 'montar')))], 5, 26)
# --- el de chatarra con su lanzallamas
esc(744, 745, [N('survival'), TARDE, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('chatarra'), *[bicho('husk', 50.5 + a, z) for a, z in ((0, 39.5), (1.8, 41), (-1.8, 41))]], [], 5, 18)
# --- el Sombra de noche, y el Coloso
esc(745, 746, [N('survival'), NOCHE, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('sombra')], [], 5, 14)
esc(746, 747, [N('survival'), DIA, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('coloso'), *[bicho(t, 50.5 + a, 37.2, n) for t, a, n in (('husk', 0.3, ''), ('villager', -4, ''), ('cow', 4, ''))]], [], 5, 18)
# --- el centinela
esc(747, 0, [N('survival'), TARDE, f'tp @a 50.5 {Y} 34.5 0 2', VESTIR('clasico'), *ZOMBIS], [ORDEN(6), f'tp @a 47.5 {Y} 31.5 -25 4'], 5, 16)
# --- las emergencias: el meteorito, desde el suelo y por el visor; el avión; los ladrones; y el Doctor
C = f'{CENTRAL[0]} {Y} {CENTRAL[1]}'
EMER = lambda q, *d: f'voltaje_heroe emergencia {C} {q} ' + ' '.join(map(str, d))
CALMA = [f'kill @e[type={H}{t}]' for t in ('meteorito', 'avion', 'villano')]
esc(748, 749, [N('survival'), TARDE, *CALMA, f'tp @a 50.5 {Y} 20.5 0 -30', VESTIR('clasico')], [EMER('meteorito', 54, Y, 70), f'execute as @e[type={H}meteorito] run data merge entity @s {{Pos:[54d,{Y + 62}d,70d]}}'], 5, 40)
esc(749, 750, [N('survival'), DIA, *CALMA, f'tp @a 50.5 {Y} 0.5 0 -30', VESTIR('clasico')], [EMER('avion', 50, Y, 40), f'execute as @e[type={H}avion] run tp @s 50 {Y + 40} 34 0 0', *pasos(749, (7, f'ride @a[limit=1] mount @e[type={H}avion,limit=1]'))], 5, 50)
esc(750, 751, [N('survival'), TARDE, *CALMA, f'tp @a 50.5 {Y} 20.5 0 0', VESTIR('clasico')], [EMER('atraco', 50, Y, 38)], 5, 20)
esc(751, 0, [N('survival'), NOCHE, *CALMA, f'tp @a 50.5 {Y} 14.5 0 -12', VESTIR('clasico')], [EMER('doctor', 50, Y, 38), *pasos(751, (22, f'damage @e[type={H}villano,limit=1] 170 player_attack by @a[limit=1]'), (42, f'damage @e[type={H}villano,limit=1] 170 player_attack by @a[limit=1]'), (62, *CALMA))], 5, 66)
# --- los objetos en la mano, el inventario y la pantalla de la central
COSAS = ['traje_clasico', 'brazalete', 'nucleo_arco', 'placa_blindada', 'nucleo_inestable', 'modulo_misiles', 'plataforma_montaje', 'central_emergencias', 'estatua_heroe']
MAS = ['traje_chatarra', 'traje_sombra', 'traje_coloso', 'vitrina_traje', 'modulo_unirrayo', 'modulo_escudo', 'modulo_turbo', 'modulo_centinela', 'modulo_reparacion'] + COSAS
esc(752, 753, [N('survival'), DIA, *CALMA, *PLATA, f'tp @a 8.5 {Y} -1.1 180 20', *mano(*(H + n for n in COSAS)), *(f'item replace entity @a inventory.{i} with {H}{n}' for i, n in enumerate(MAS))], [], 4, 36)
esc(753, 0, [N('survival'), DIA, f'tp @a 8.5 {Y} -1.1 180 20'], [], 4, 10)
AYUDA = ['plataforma_montaje', 'traje_clasico', 'modulo_unirrayo', 'central_emergencias']
esc(754, 0, [N('survival'), DIA, f'tp @a 0.5 {Y} 6.5 180 5', *mano(*(H + n for n in AYUDA))], [], 3, 320)
print(len(os.listdir(D)), 'funciones')

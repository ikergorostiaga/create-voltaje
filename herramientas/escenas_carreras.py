"""Las escenas de fotos de las carreras (.github/escena-carreras): un circuito asfaltado en un mundo llano, con la torre, el taller, vallas y barreras."""
import math, os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-carreras')
shutil.rmtree(R, ignore_errors=True)
D = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(D); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "El circuito para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{D}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
F = 'voltaje_feria:'; Y = -60
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
def maq(n, x, z, nbt='', cara='north'): return f'setblock {x} {Y} {z} {F}{n}[facing={cara}]{{Energia:200000{nbt}}}'
# el circuito número 1 de PruebaCarreras.java, para saber por dónde pasa: la torre en 0 0 mirando al sur, y se corre hacia -x
PUNTOS = [(0, 0), (36, 0), (62, 4), (76, 20), (72, 40), (54, 46), (40, 34), (24, 32), (14, 46), (16, 66), (2, 80), (-22, 76), (-30, 58), (-46, 50), (-62, 38), (-60, 14), (-40, 1), (-18, 0)]
ANCHO = 9
def cr(a, b, c, d, t): return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3)
n = len(PUNTOS); CURVA = []
for i in range(n):
    p = [PUNTOS[(i + k - 1) % n] for k in range(4)]
    CURVA += [(0.5 - cr(*(q[0] for q in p), k / 16), 0.5 + (ANCHO + 1) / 2 + cr(*(q[1] for q in p), k / 16)) for k in range(16)]
def lado(i, d):
    """Un punto a d bloques de la trazada."""
    (x0, z0), (x1, z1) = CURVA[(i - 1) % len(CURVA)], CURVA[(i + 1) % len(CURVA)]; x, z = CURVA[i % len(CURVA)]; l = math.hypot(x1 - x0, z1 - z0)
    return x - (z1 - z0) / l * d, z + (x1 - x0) / l * d
libre = lambda x, z, r=ANCHO / 2 + 1.4: all(math.hypot(x + 0.5 - a, z + 0.5 - b) > r for a, b in CURVA)
BARRERAS = set()
for i in range(len(CURVA)):
    (ax, az), (bx, bz), (cx, cz) = CURVA[i - 6], CURVA[i], CURVA[(i + 6) % len(CURVA)]; g = math.atan2((bx - ax) * (cz - bz) - (bz - az) * (cx - bx), (bx - ax) * (cx - bx) + (bz - az) * (cz - bz))
    if abs(g) > 0.22:
        x, z = lado(i, -7.5 if g > 0 else 7.5); x, z = math.floor(x), math.floor(z)
        if libre(x, z, 6): BARRERAS.add((x, z))
SITIOS = [(0, 0), (22, -9), (130, 0)]
f('energia', *[f'data modify block {x} {Y} {z} Energia set value 200000' for x, z in SITIOS], 'schedule function escena:energia 10s')
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements')), 'gamerule keepInventory true', 'difficulty peaceful', 'time set 4000', 'weather clear',
  'forceload add -96 -32 95 111', 'forceload add 96 -32 175 79', 'schedule function escena:montar2 14s', 'schedule function escena:montado 26s')
f('montar2', maq('torre_meta', 0, 0, f',Ajustes:[I;{ANCHO},2,7,1,0]', 'south'), f'voltaje_feria circuito 0 {Y} 0 1',
  # la grada, con gente
  *[f'fill -26 {Y + k} {-6 - k * 2} -4 {Y + k} {-7 - k * 2} minecraft:smooth_quartz' for k in range(4)], *[f'fill -26 {Y} {-6 - k * 2} -4 {Y + k} {-7 - k * 2} minecraft:smooth_quartz' for k in range(1, 4)],
  *[f'summon villager {-25 + (i * 7) % 21}.5 {Y + 1 + i % 4} {-6 - (i % 4) * 2}.5 {{NoAI:1b,Rotation:[0f,0f],VillagerData:{{type:"minecraft:{("plains", "desert", "savanna", "snow", "taiga", "jungle", "swamp")[i % 7]}",profession:"minecraft:none",level:1}}}}' for i in range(22)],
  *[f'setblock {x} {Y} -2 {F}valla_anuncios[facing=south]' for x in [*range(-40, -2), *range(3, 34)]], *[f'setblock {x} {Y} 12 {F}valla_anuncios[facing=north]' for x in range(-16, 17)],
  *[f'setblock {x} {Y} {z} {F}barrera_neumaticos' for x, z in sorted(BARRERAS)],
  # el taller, con su sitio de asfalto, y los bólidos en fila
  f'fill 14 {Y - 1} -14 30 {Y - 1} -4 {F}asfalto', maq('taller_carreras', 22, -9, '', 'south'),
  *[f'summon {F}bolido {x} {Y} {z} {{Color:{c},Dorsal:{d},Energia:350000,Rotation:[{g}f,0f]}}' for x, z, c, d, g in ((52.5, -8.5, 14, 7, 90), (52.5, -13.5, 11, 24, 90), (52.5, -18.5, 4, 81, 90), (59.5, -8.5, 5, 46, 90), (59.5, -13.5, 0, 1, 90), (59.5, -18.5, 15, 99, 90), (22.5, -5.3, 11, 24, 90))],
  f'fill 44 {Y - 1} -22 66 {Y - 1} -5 {F}asfalto',
  # el podio
  *[f'setblock {38 + i} {Y} -8 minecraft:smooth_quartz' for i in range(3)], f'setblock 39 {Y + 1} -8 {F}copa_oro[facing=south]', f'setblock 38 {Y + 1} -8 {F}copa_plata[facing=south]', f'setblock 40 {Y + 1} -8 {F}copa_bronce[facing=south]',
  # otra torre en medio de una explanada, para grabar dando vueltas en redondo
  f'fill 96 {Y - 1} -6 176 {Y - 1} 74 smooth_stone', maq('torre_meta', 130, 0, ',Ajustes:[I;15,3,5,1,0]', 'south'), f'summon {F}bolido 114.5 {Y} 3.5 {{Color:14,Dorsal:7,Energia:350000,Rotation:[-90f,0f],Tags:["mio"]}}',
  *[f'place feature minecraft:{t} {x} {Y} {z}' for x, z, t in ((-20, 24, 'cherry'), (-8, 40, 'oak'), (10, 24, 'cherry'), (30, 60, 'oak'), (-52, 66, 'cherry'), (40, 20, 'oak'), (-74, 70, 'oak'), (0, 64, 'cherry'), (60, 80, 'cherry')) if libre(x, z, 8)],
  'function escena:energia')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a saturation infinite 0 true']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def pasos(n, *p):
    r = []
    for i, (s, *o) in enumerate(p):
        f(f'e{n}_{i}', *o); r.append(f'schedule function escena:e{n}_{i} {s}s')
    return r
DIA, NOCHE = 'time set 4000', 'time set 18000'
CORRE = f'voltaje_feria carrera 0 {Y} 0'
# --- el circuito desde arriba, con la carrera en marcha
esc(697, 698, [N('spectator'), DIA, VE(30, Y + 30, -34, -4, Y, 20), CORRE], pasos(697, (4, VE(-14, Y + 2.4, 13.6, 14, Y + 1.4, 3)), (11, VE(-70, Y + 14, 4, -40, Y, 24)), (15, VE(-44, Y + 5, 44, -20, Y, 40))), 6, 20)
# --- la parrilla y la salida, de cerca
esc(698, 699, [N('spectator'), DIA, VE(-13, Y + 2, 5.5, 12, Y + 3, 5.5)], [CORRE, *pasos(698, (6, VE(16, Y + 1.6, 9.6, 2, Y + 1.8, 4)), (9.5, VE(-9, Y + 1.8, 9.4, 12, Y + 1.6, 4)), (20, VE(-30, Y + 7, 34, -52, Y, 20)))], 34, 40)
# --- los bólidos aparcados
esc(699, 700, [N('spectator'), DIA, VE(47, Y + 1.7, -4.6, 52.5, Y + 0.6, -9.5)], pasos(699, (3, VE(57.6, Y + 1.8, -4.2, 52.6, Y + 0.7, -9)), (6, VE(52.5, Y + 1.2, -4.6, 52.5, Y + 0.6, -8.5)), (9, VE(45, Y + 5, -24, 55, Y, -13)), (12, VE(39.5, Y + 1.8, -5.4, 39.5, Y + 1.4, -8))), 30, 15)
# --- de noche
esc(700, 0, [N('spectator'), NOCHE, VE(-16, Y + 3, 12.6, 10, Y + 3, 3), CORRE], pasos(700, (5, VE(26, Y + 22, -26, -6, Y, 14))), 12, 12)
# --- a los mandos: en la parrilla, con siete rivales
esc(702, 703, [N('survival'), DIA, f'summon {F}bolido 8.5 {Y} 3.5 {{Color:14,Dorsal:7,Mejoras:8,Energia:350000,Rotation:[90f,0f],Tags:["yo"]}}', f'tp @a 8.5 {Y} 5 90 8', 'schedule function escena:e702_0 14s'], [CORRE], 18, 62)
f('e702_0', 'ride @a[limit=1] mount @e[tag=yo,limit=1]')
# --- grabar un circuito de verdad, dando vueltas en redondo
esc(703, 0, [N('creative'), DIA, f'kill @e[tag=yo]', f'tp @a 130.5 {Y} 2.4 180 25'], pasos(703, (12, f'tp @a 114.5 {Y} 3.5 -90 8', 'ride @a[limit=1] mount @e[tag=mio,limit=1]'), (62, 'ride @a[limit=1] dismount', f'tp @a 130.5 {Y} 2.4 180 25')), 14, 80)
# --- las pantallas y el taller
esc(705, 706, [N('creative'), DIA, f'tp @a 0.5 {Y} 2.4 180 25'], [], 34, 8)
esc(706, 708, [N('creative'), f'tp @a 20.6 {Y} -7.2 235.6 22'], pasos(706, (5, N('spectator'), VE(27, Y + 2.4, -2.4, 22.5, Y + 0.8, -7))), 5, 13)
COSAS = ['bolido', 'torre_meta', 'taller_carreras', 'asfalto 64', 'piano 64', 'barrera_neumaticos 16', 'valla_anuncios 16', 'copa_oro', 'copa_plata']
MAS = ['linea_meta 64', 'asfalto_parrilla 64', 'copa_bronce', *[f'bolido[{F}color={c}]' for c in (4, 11, 5, 0, 15, 10)]]
esc(708, 0, [N('survival'), VE(-14, Y, 3, 0, Y + 1, 5), *(f'item replace entity @a hotbar.{i} with {F}{n}' for i, n in enumerate(COSAS)), *(f'item replace entity @a inventory.{i} with {F}{n}' for i, n in enumerate(MAS))], [], 3, 40)
AYUDA = ['torre_meta', 'taller_carreras']
esc(710, 0, [N('survival'), VE(-14, Y, 3, 0, Y + 1, 5), *(f'item replace entity @a hotbar.{i} with {F}{n}' for i, n in enumerate(AYUDA))], [], 3, 300)
print(len(os.listdir(D)), 'funciones,', len(BARRERAS), 'barreras')

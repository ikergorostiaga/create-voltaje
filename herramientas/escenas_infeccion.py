"""Las escenas de fotos de la infección (.github/escena-infeccion). El mundo es normal, con sus montes y sus árboles: el laboratorio lo pone el juego."""
import os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.github', 'escena-infeccion')
shutil.rmtree(R, ignore_errors=True)
F = R + '/data/escena/function'; T = R + '/data/minecraft/tags/function'
os.makedirs(F); os.makedirs(T)
open(R + '/pack.mcmeta', 'w').write('{"pack": {"pack_format": 48, "description": "La infección para las capturas (.github/scripts/capturas.sh)"}}')
open(T + '/load.json', 'w').write('{"values": ["escena:montar"]}'); open(T + '/tick.json', 'w').write('{"values": ["escena:tick"]}')
def f(n, *l): open(f'{F}/{n}.mcfunction', 'w').write('\n'.join(l) + '\n')
I = 'voltaje_infeccion:'; Y = 220
LAB = lambda *n: 'execute as @a run voltaje_infeccion laboratorio mira ' + ' '.join(map(str, n))
EN = lambda x, y, z, que: f'voltaje_infeccion laboratorio en {x} {y} {z} {que}'
N = lambda g: f'gamemode {g} @a'
VE = lambda x, y, z, a, b, c: f'tp @a {x} {y} {z} facing {a} {b} {c}'
def cesta(**h): return ',Cesta:{Size:%d,Items:[%s]}' % (h.pop('n'), ','.join('{Slot:%s,id:"%s",count:%d}' % (k[1:], v[0] if ':' in v[0] else I + v[0], v[1]) for k, v in h.items()))
def maq(n, x, z, nbt='', cara='south', y=Y): return f'setblock {x} {y} {z} {I}{n}[facing={cara}]{{Energia:200000{nbt}}}'
def bicho(n, x, z, mas='', giro=0, y=Y): return f'summon {n if ":" in n else I + n} {x} {y} {z} {{NoAI:1b,PersistenceRequired:1b,Rotation:[{giro}f,0f]{mas}}}'
MUESTRAS = [f'give @a {I}muestra_virus[{I}cepa="{c}"] 2' for c in ('infectado', 'bestia', 'trepador', 'hinchado')]
# una plataforma en el cielo para las máquinas y los bichos, con un muro detrás
f('montar', 'execute if data storage escena:estado montado run return 0', 'data modify storage escena:estado montado set value 1b',
  *(f'gamerule {g} false' for g in ('doMobSpawning', 'doDaylightCycle', 'doWeatherCycle', 'sendCommandFeedback', 'announceAdvancements', 'doMobLoot', 'voltajeInfeccionCrece')), 'gamerule keepInventory true', 'difficulty normal', 'time set 4000', 'weather clear',
  'forceload add -32 -32 79 47', 'schedule function escena:montar2 8s', 'schedule function escena:montado 26s')
f('montar2', f'fill -24 {Y - 1} -20 70 {Y - 1} 24 {I}suelo_laboratorio', *[f'fill {x} {Y} -20 {x + 40} {Y + 5} -20 {I}pared_laboratorio' for x in (-24, 17, 30)], f'fill 28 {Y} -20 28 {Y + 5} 24 {I}pared_laboratorio',
  # las máquinas, trabajando
  maq('microscopio', 40, 0, ',Cepas:5' + cesta(n=2)), maq('centrifugadora', 43, 0, cesta(n=2, h0=('muestra_virus', 12), h1=('anticuerpos', 6))),
  maq('biorreactor', 46, 0, ',Mezcla:1' + cesta(n=6, h0=('anticuerpos', 9), h1=('minecraft:glass_bottle', 9), h2=('minecraft:golden_apple', 3), h4=('formula_cura', 1), h5=('cura', 3))), maq('difusor_cura', 49, 0, ',Radio:8,Carga:6000' + cesta(n=1, h0=('cura', 4))),
  maq('arco_descontaminacion', 53, 0), bicho('minecraft:villager', 53.5, 0.5), f'setblock 56 {Y} 0 {I}consola_contencion[facing=south]', f'setblock 58 {Y} -19 {I}cartel_biologico[facing=south]', f'setblock 58 {Y + 1} -19 {I}pantalla_laboratorio[facing=south]',
  f'setblock 58 {Y} 0 {I}corazon_mutante', f'setblock 60 {Y} 0 {I}biomasa', f'setblock 60 {Y + 1} 0 {I}pustula[llena=true]', f'setblock 61 {Y} 0 {I}biomasa', f'setblock 61 {Y + 1} 0 {I}tentaculo', f'setblock 62 {Y} 0 {I}biomasa', f'setblock 62 {Y + 1} 0 {I}saco',
  f'setblock 63 {Y} 0 {I}biomasa', f'setblock 63 {Y + 1} 0 {I}venas', f'setblock 64 {Y} 0 {I}madera_infectada', f'setblock 65 {Y} 0 {I}membrana')
f('montado', 'say MONTADO')
f('tick', 'execute as @a[tag=!listo] run schedule function escena:e1 6s', 'execute as @a[tag=!listo] run gamemode creative @s', 'tag @a[tag=!listo] add listo')
f('fin', 'say FIN')
LIMPIO = ['ride @a[limit=1] dismount', 'clear @a', 'effect clear @a', 'effect give @a resistance infinite 4 true', 'effect give @a regeneration infinite 4 true', 'effect give @a saturation infinite 0 true', 'voltaje_infeccion contagiar @a 0']
def esc(n, sigue, prepara, durante=(), carga=5, dura=8):
    f(f'e{n}', *LIMPIO, *prepara, f'schedule function escena:e{n}a {carga}s')
    f(f'e{n}a', f'say ESCENA {n}', *durante, f'schedule function escena:{"e" + str(sigue) if sigue else "fin"} {dura}s')
def pasos(n, *p):
    """Dentro de una escena: (segundos, órdenes...) una detrás de otra."""
    r = []
    for i, (s, *o) in enumerate(p):
        f(f'e{n}_{i}', *o); r.append(f'schedule function escena:e{n}_{i} {s}s')
    return r

# --- el laboratorio, donde lo ha puesto el juego
esc(645, 646, [N('spectator'), LAB(24, 29, 42, 24, 19, 14)], pasos(645, (4, LAB(24, 20.4, 31, 24, 20, 19))), 25, 9)
esc(646, 647, [N('spectator'), LAB(26.4, 15.5, 14, 24, 10, 17.6)], pasos(646, (4, LAB(28.4, 6.8, 17.4, 37, 4.2, 13.4))), 6, 9)
esc(647, 648, [N('spectator'), LAB(23.4, 7.8, 11.4, 32, 4.2, 4)], pasos(647, (4, LAB(32, 6.2, 10.4, 37.8, 4.4, 5.6))), 4, 9)
esc(648, 649, [N('spectator'), LAB(23.4, 7.8, 19.6, 32, 4.2, 26)], pasos(648, (4, LAB(30.6, 6, 22.4, 36.6, 4.6, 25))), 4, 9)
esc(649, 650, [N('spectator'), LAB(16.6, 10, 23.6, 8, 5.6, 14)], pasos(649, (4, LAB(13.9, 6.2, 16.4, 9.5, 5.9, 15.5))), 4, 9)
esc(650, 651, [N('spectator'), LAB(16.4, 8.4, 21.6, 9.6, 5.6, 14.6)], [EN(13, 4, 15, 'voltaje_infeccion consola'), *pasos(650, (2, EN(13, 4, 15, 'voltaje_infeccion consola')))], 4, 17)
esc(651, 652, [N('spectator'), EN(9, 5, 15, 'voltaje_infeccion foco 700'), LAB(16.4, 9.4, 23.6, 8, 5, 13)], pasos(651, (4, EN(9, 5, 15, 'voltaje_infeccion foco 2600'), LAB(24, 36, 54, 20, 17, 14)), (9, LAB(4, 21.5, 30, 24, 19, 12))), 5, 15)
esc(652, 653, [N('survival'), LAB(24.5, 19, 23.5, 24, 20, 14), 'voltaje_infeccion contagiar @a 62', f'item replace entity @a hotbar.0 with {I}escaner_biologico[voltaje:energia=100000]'],
    pasos(652, (4, f'item replace entity @a armor.head with {I}mascara_gas', 'voltaje_infeccion contagiar @a 30'), (8, 'voltaje_infeccion contagiar @a 88', 'item replace entity @a armor.head with air')), 4, 13)
esc(653, 0, [N('spectator'), LAB(24, 34, 50, 20, 17, 14)], ['voltaje_infeccion limpiar'], 4, 22)
# --- los bichos
esc(655, 656, [N('spectator'), *[bicho('infectado', -9 + i * 2, 0, f',Variante:{i}') for i in range(4)], *[bicho('bestia', 0 + i * 2.4, 0, f',Variante:{i}') for i in range(4)], bicho('trepador', 10, 0), bicho('hinchado', 13, 0), VE(2, Y + 4, 12, 2, Y + 0.5, 0)],
    pasos(655, (3, VE(-6, Y + 1.2, 4.6, -6, Y + 1, 0)), (6, VE(3.6, Y + 0.8, 5, 3.6, Y + 0.6, 0)), (9, VE(11.4, Y + 0.8, 4.4, 11.4, Y + 0.7, 0))), 22, 14)
G = lambda n, a, b, cada: pasos(n, *[(1 + (k - a) * cada, f'execute positioned 0 {Y} -6 run voltaje_infeccion gesto {k}') for k in range(a, b + 1)])
esc(656, 657, [N('spectator'), 'kill @e[type=!player]', bicho('mutante', 0, -6), VE(4.5, Y + 2, 2.5, 0, Y + 2.2, -6)], G(656, 2, 7, 3), 4, 21)
esc(657, 658, [N('spectator'), 'kill @e[type=!player]', bicho('paciente_cero', 0, -6), VE(5, Y + 2.4, 3, 0, Y + 2.6, -6)], G(657, 2, 8, 4), 6, 31)
esc(658, 659, [N('spectator'), 'kill @e[type=!player]', f'summon {I}mutante -8 {Y} -4', *[f'summon iron_golem {x} {Y} 4' for x in (4, 7, 10)], VE(1, Y + 6, 16, 0, Y + 1, 0)], [], 2, 24)
esc(659, 660, [N('survival'), 'kill @e[type=!player]', f'summon {I}paciente_cero 0 {Y} -12', VE(0, Y, 6, 0, Y + 2, -12)], [], 2, 34)
esc(660, 0, [N('survival'), 'kill @e[type=!player]', VE(0, Y, 8, 0, Y + 1, 0), 'voltaje_infeccion contagiar @a 30'], pasos(660, (4, 'voltaje_infeccion contagiar @a 60'), (8, 'voltaje_infeccion contagiar @a 92')), 4, 16)
# --- las máquinas, sus pantallas y los objetos
esc(662, 663, [N('spectator'), VE(47, Y + 2.6, 6, 47, Y + 0.6, 0)], pasos(662, (4, VE(61, Y + 2, 5, 61, Y + 0.8, 0)), (7, VE(47.5, Y + 1.8, 3.6, 47.5, Y + 0.6, 0))), 22, 12)
esc(663, 664, [N('survival'), *MUESTRAS, f'tp @a 40.5 {Y} 2.4 180 32'], [], 3, 52)
for n, x in ((664, 43), (665, 46), (666, 49)):
    esc(n, n + 1, [N('creative'), f'tp @a {x + 0.5} {Y} 2.4 180 25'], [], 3, 7)
COSAS = ['kit_muestras', 'formula_cura', 'antiviral', 'cura', 'vacuna', 'cura_concentrada', 'granada_cura', 'pulverizador_cura', 'escaner_biologico']
MAS = ['microscopio', 'centrifugadora', 'biorreactor', 'difusor_cura', 'arco_descontaminacion', 'mascara_gas', 'brazo_mutante', 'vial_mutante', 'corazon_cero', 'masa_mutante', 'bola_esporas', 'tejido_infectado', 'anticuerpos', 'pared_laboratorio', 'luz_laboratorio', 'consola_contencion', 'corazon_mutante',
       'cartel_biologico', 'pantalla_laboratorio', 'biomasa', 'pustula', 'saco', 'tentaculo', 'venas', 'membrana', 'madera_infectada', 'cristal_contencion']
DAR = [*(f'item replace entity @a hotbar.{i} with {I}{n}{"[voltaje:energia=100000]" if n in ("pulverizador_cura", "escaner_biologico") else ""}' for i, n in enumerate(COSAS)), *(f'item replace entity @a inventory.{i} with {I}{n}' for i, n in enumerate(MAS))]
esc(667, 668, [N('survival'), VE(40, Y, 10, 40, Y + 1, 23), *DAR], [], 3, 24)
esc(668, 669, [N('survival'), VE(50, Y, 14, 58, Y + 0.6, 14), f'item replace entity @a hotbar.0 with {I}pulverizador_cura[voltaje:energia=100000]', f'item replace entity @a hotbar.1 with {I}granada_cura 8', f'item replace entity @a hotbar.2 with {I}cura 8',
               *[bicho('infectado', 57 + i, 12 + 2 * i, f',Variante:{i}', 90) for i in range(3)]], [], 3, 22)
esc(669, 670, [N('survival'), 'kill @e[type=!player]', VE(50, Y, 14, 58, Y + 1, 14), f'item replace entity @a hotbar.0 with {I}brazo_mutante', f'summon minecraft:zombie 60 {Y} 14 {{NoAI:0b,Tags:["foto"]}}', *[f'summon minecraft:pig {x} {Y} {z}' for x, z in ((52, 12), (53, 16), (49, 17))]], [], 2, 16)
esc(670, 0, [N('creative'), VE(60, Y, 10, 60, Y + 1, -20)], [], 2, 10)
# --- Ponder: el corazón, el microscopio, el difusor y la cura concentrada
esc(672, 0, [N('creative'), VE(60, Y, 10, 60, Y + 1, 20), *(f'item replace entity @a hotbar.{i} with {I}{n}' for i, n in enumerate(('corazon_mutante', 'microscopio', 'difusor_cura', 'cura_concentrada')))], [], 6, 400)
print(len(os.listdir(F)), 'funciones')

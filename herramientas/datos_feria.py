"""Datos de Voltaje: Feria: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
FeriaPonderScenes.java para que sean iguales).   python3 herramientas/datos_feria.py
"""
import json
import os
import re

MOD = 'voltaje_feria'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'feria', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'feria')
os.makedirs(LANG, exist_ok=True)


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def etiqueta(ruta, *valores):
    escribir(ruta, {'values': list(valores)})


P = lambda n: f'{MOD}:{n}'
R = lambda n: n if ':' in n else P(n)
M = lambda s: [f'minecraft:{x}' for x in s.split()]
I = lambda v: {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None, mas=None):
    receta(archivo or nombre.split(':')[-1], {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': R(nombre), 'count': n, **(mas or {})}})


CIR, BOB, ACE, MOT = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:motor_electrico'
forma('estacion_montana', ['GLG', 'XPX', 'AMA'], {'G': 'minecraft:gold_ingot', 'L': 'minecraft:lever', 'P': 'minecraft:glass_pane', 'X': CIR, 'A': ACE, 'M': MOT}, 'redstone')
forma('tramo_via', ['A A', 'ASA', 'A A'], {'A': ACE, 'S': 'minecraft:stick'}, 'building', n=16)
forma('noria', ['WGW', 'XPX', 'AMA'], {'G': 'minecraft:glowstone', 'W': '#minecraft:wool', 'P': 'minecraft:glass_pane', 'X': CIR, 'A': ACE, 'M': MOT}, 'redstone')
forma('cabina_choque', ['WWW', 'APA', 'ABA'], {'W': 'minecraft:red_wool', 'P': 'minecraft:glass_pane', 'A': ACE, 'B': BOB}, 'redstone')
forma('pista_choque', ['AAA', 'RBR'], {'A': ACE, 'R': 'minecraft:redstone', 'B': BOB}, 'building', n=12)
forma('coche_choque', [' N ', 'KSK', 'AMA'], {'N': 'minecraft:iron_ingot', 'K': 'minecraft:black_wool', 'S': '#minecraft:wooden_slabs', 'A': ACE, 'M': MOT}, 'equipment')
forma('taquilla', ['WWW', 'TXT', 'TCT'], {'W': 'minecraft:red_wool', 'T': '#minecraft:planks', 'X': CIR, 'C': '#c:chests/wooden'}, 'redstone')
forma('puesto_algodon', ['WWW', 'NCN', 'TXT'], {'W': 'minecraft:pink_wool', 'N': 'minecraft:iron_ingot', 'C': 'minecraft:cauldron', 'T': '#minecraft:planks', 'X': CIR}, 'redstone')
forma('martillo_feria', [' B ', 'RTR', 'TXT'], {'B': 'minecraft:gold_ingot', 'R': 'minecraft:red_wool', 'T': '#minecraft:planks', 'X': CIR}, 'redstone')
forma('poste_luces', ['O', 'N', 'N'], {'O': 'minecraft:glowstone', 'N': 'minecraft:iron_ingot'}, 'building', n=6)
COLORES = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
for i, c in enumerate(COLORES):
    forma('globo', [' D ', 'DSD', ' H '], {'D': f'minecraft:{c}_dye', 'S': 'minecraft:slime_ball', 'H': 'minecraft:string'}, 'equipment', n=3, archivo=f'globo_{c}', mas={'components': {P('color'): i}})

# las carreras
forma('torre_meta', ['LCL', 'XPX', 'AMA'], {'L': 'minecraft:redstone_lamp', 'C': 'minecraft:clock', 'P': 'minecraft:glass_pane', 'X': CIR, 'A': ACE, 'M': MOT}, 'redstone')
forma('taller_carreras', ['MPM', 'AXA', 'ACA'], {'M': MOT, 'P': 'minecraft:piston', 'X': CIR, 'A': ACE, 'C': '#c:chests/wooden'}, 'redstone')
forma('asfalto', ['GGG', 'GCG', 'GGG'], {'G': 'minecraft:gravel', 'C': '#minecraft:coals'}, 'building', n=32)
for b, a, z in (('piano', 'red', 'white'), ('linea_meta', 'black', 'white'), ('asfalto_parrilla', 'white', 'white')):
    forma(b, ['AAA', 'RAW', 'AAA'], {'A': 'asfalto', 'R': f'minecraft:{a}_dye', 'W': f'minecraft:{z}_dye'}, 'building', n=8)
forma('barrera_neumaticos', [' P ', 'PRP', ' P '], {'P': 'voltaje:plastico', 'R': 'minecraft:red_dye'}, 'building', n=6)
forma('valla_anuncios', ['III', 'PPP', 'I I'], {'I': 'minecraft:iron_ingot', 'P': 'minecraft:paper'}, 'building', n=6)
forma('bolido', [' G ', 'AXA', 'MBM'], {'G': 'minecraft:glass_pane', 'A': ACE, 'X': CIR, 'M': MOT, 'B': 'voltaje:bateria_litio'}, 'equipment')

# ------------------------------------------------------------ etiquetas
PISTAS = ['asfalto', 'piano', 'linea_meta', 'asfalto_parrilla']
CARRERAS = ['torre_meta', 'taller_carreras', 'barrera_neumaticos', 'valla_anuncios'] + PISTAS
COPAS = ['copa_oro', 'copa_plata', 'copa_bronce']
MAQUINAS = ['estacion_montana', 'noria', 'cabina_choque', 'pista_choque', 'taquilla', 'puesto_algodon', 'martillo_feria']
PELUCHES = ['peluche_creeper', 'peluche_vaca', 'peluche_dino', 'peluche_pato']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in MAQUINAS + ['poste_luces'] + CARRERAS + COPAS])
etiqueta('voltaje/tags/item/no_replicable.json', *[P(i) for i in PELUCHES + COPAS])
etiqueta(f'{MOD}/tags/block/asfalto.json', *[P(b) for b in PISTAS])
# lo que la torre puede cambiar por asfalto: solo suelo natural
etiqueta(f'{MOD}/tags/block/asfaltable.json', '#minecraft:dirt', '#minecraft:sand', '#minecraft:base_stone_overworld', *M('gravel dirt_path snow_block powder_snow clay sandstone red_sandstone'))

# ------------------------------------------------------------ botín
for b in MAQUINAS + PELUCHES + ['poste_luces'] + CARRERAS + COPAS:
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

# ------------------------------------------------------------ logros
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'peluche_creeper', 'task', ('Voltaje: Feria', 'Voltaje: Fair'), ('Pasen y vean', 'Step right up'), {'trigger': 'minecraft:tick'}),
    ('montana', 'root', 'estacion_montana', 'goal', ('Ingeniero de sustos', 'Fright Engineer'), ('Cierra el circuito de una montaña rusa', 'Complete the circuit of a roller coaster'), JUEGO),
    ('viaje', 'montana', 'tramo_via', 'task', ('Manos arriba', 'Hands Up'), ('Da una vuelta entera en una montaña rusa', 'Ride a full lap on a roller coaster'), JUEGO),
    ('boca_abajo', 'montana', 'tramo_via', 'goal', ('El mundo al revés', 'Upside Down'), ('Haz una montaña que te ponga boca abajo dos veces', 'Build a coaster that turns you upside down twice'), JUEGO),
    ('emocion', 'montana', 'minecraft:blaze_powder', 'challenge', ('Con el estómago en la garganta', 'Stomach in Your Throat'), ('Haz una montaña de 8 de emoción o más', 'Build a coaster with an excitement of 8 or more'), JUEGO),
    ('rapido', 'viaje', 'minecraft:feather', 'challenge', ('Se me ha volado la gorra', 'There Goes My Cap'), ('Pasa de 90 km/h en un vagón', 'Go over 90 km/h in a coaster car'), JUEGO),
    ('noria', 'root', 'noria', 'task', ('Desde aquí se ve mi casa', 'I Can See My House from Here'), ('Da una vuelta en la noria', 'Take a turn on the Ferris wheel'), JUEGO),
    ('choque', 'root', 'coche_choque', 'task', ('Perdón, no te había visto', "Sorry, Didn't See You There"), ('Embiste a otro coche de choque', 'Ram another bumper car'), JUEGO),
    ('campeon', 'choque', 'cabina_choque', 'goal', ('El rey de la pista', 'King of the Floor'), ('Gana una ronda de coches de choque con tres conductores o más', 'Win a bumper car round with three drivers or more'), JUEGO),
    ('negocio', 'root', 'taquilla', 'goal', ('Pasen por caja', 'Pay at the Booth'), ('Recoge 50 esmeraldas o más de golpe en la Taquilla', 'Collect 50 emeralds or more at once from the Ticket Booth'), JUEGO),
    ('estrellas', 'negocio', 'minecraft:nether_star', 'challenge', ('Cuatro estrellas', 'Four Stars'), ('Consigue un parque de cuatro estrellas', 'Get a four-star park'), JUEGO),
    ('algodon', 'root', 'algodon_azucar', 'task', ('Una nube en un palo', 'A Cloud on a Stick'), ('Haz un algodón de azúcar', 'Make some cotton candy'), JUEGO),
    ('campana', 'root', 'martillo_feria', 'goal', ('¡Ding!', 'Ding!'), ('Toca la campana del Martillo de fuerza', 'Ring the bell of the High Striker'), JUEGO),
    ('circuito', 'root', 'torre_meta', 'goal', ('Por aquí pasa la pista', 'The Track Goes Here'), ('Graba un circuito dando una vuelta entera', 'Record a circuit by driving a full lap'), JUEGO),
    ('record', 'circuito', 'minecraft:clock', 'task', ('Vuelta rápida', 'Fastest Lap'), ('Haz el récord de un circuito', 'Set the record of a circuit'), JUEGO),
    ('carrera', 'circuito', 'bolido', 'task', ('Se apagan las luces', 'Lights Out'), ('Acaba una carrera', 'Finish a race'), JUEGO),
    ('ganador', 'carrera', 'copa_oro', 'goal', ('El himno y el champán', 'Anthem and Champagne'), ('Gana una carrera con dos rivales o más', 'Win a race against two rivals or more'), JUEGO),
    ('leyenda', 'ganador', 'copa_oro', 'challenge', ('Leyenda del asfalto', 'Legend of the Asphalt'), ('Gana una carrera en Difícil', 'Win a race on Hard'), JUEGO),
    ('taller', 'circuito', 'taller_carreras', 'task', ('Un par de retoques', 'A Few Tweaks'), ('Instala una mejora en el Taller de carreras', 'Install an upgrade at the Racing Workshop'), JUEGO),
    ('tuneado', 'taller', 'voltaje:mejora_velocidad', 'challenge', ('De serie no queda nada', 'Nothing Stock Left'), ('Lleva al máximo las cuatro mejoras de un vehículo', 'Max out all four upgrades of a vehicle'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/fe_rayas.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'rail': ('La montaña rusa ruge', 'Roller coaster roars'), 'cadena': ('Sube la cadena', 'Lift chain clacks'), 'viento': ('Silba el viento', 'Wind rushes'), 'impulso': ('Los imanes lanzan el tren', 'Magnets launch the train'), 'salida': ('Sale el tren', 'Train departs'),
       'llegada': ('Llega el tren', 'Train arrives'), 'pitido': ('Pitido de cuenta atrás', 'Countdown beeps'), 'grito': ('Alguien grita de emoción', 'Someone screams with joy'), 'pieza': ('Encaja una pieza de vía', 'Track piece clanks'), 'quita': ('Se suelta una pieza de vía', 'Track piece removed'),
       'fanfarria': ('Suena una fanfarria', 'Fanfare plays'), 'organillo': ('Suena un vals de feria', 'Fairground waltz plays'), 'choque': ('Chocan dos coches', 'Bumper cars collide'), 'bocina': ('Suena la bocina de la pista', 'Arena horn blares'), 'caja': ('Suena la caja registradora', 'Cash register rings'),
       'mazo': ('Golpe de mazo', 'Mallet strikes'), 'campana': ('¡Ding!', 'Ding!'), 'peluche': ('Un peluche pita', 'Plushie squeaks'),
       'bolido': ('Zumba un bólido', 'Race car whines'), 'semaforo': ('Pita el semáforo', 'Start lights beep'), 'goma': ('Golpe contra los neumáticos', 'Tire barrier thuds'), 'derrape': ('Chirrían las ruedas', 'Tires screech'), 'llave': ('Trabaja la pistola neumática', 'Impact wrench rattles')}
for k, v in {
    f'itemGroup.{MOD}': ('Voltaje: Feria', 'Voltaje: Fair'),
    'block.estacion_montana': ('Estación de montaña rusa', 'Roller Coaster Station'), 'block.noria': ('Noria', 'Ferris Wheel'), 'block.cabina_choque': ('Cabina de los coches de choque', 'Bumper Car Booth'), 'block.pista_choque': ('Pista de choque', 'Bumper Car Floor'),
    'block.taquilla': ('Taquilla', 'Ticket Booth'), 'block.puesto_algodon': ('Puesto de algodón de azúcar', 'Cotton Candy Stand'), 'block.martillo_feria': ('Martillo de fuerza', 'High Striker'), 'block.poste_luces': ('Poste de luces', 'Light Post'),
    'block.peluche_creeper': ('Peluche de creeper', 'Creeper Plushie'), 'block.peluche_vaca': ('Peluche de vaca', 'Cow Plushie'), 'block.peluche_dino': ('Peluche de dinosaurio', 'Dinosaur Plushie'), 'block.peluche_pato': ('Peluche de pato', 'Duck Plushie'),
    'block.torre_meta': ('Torre de meta', 'Finish Tower'), 'block.taller_carreras': ('Taller de carreras', 'Racing Workshop'), 'block.asfalto': ('Asfalto', 'Asphalt'), 'block.piano': ('Piano', 'Kerb'), 'block.linea_meta': ('Línea de meta', 'Finish Line'),
    'block.asfalto_parrilla': ('Asfalto de parrilla', 'Grid Asphalt'), 'block.barrera_neumaticos': ('Barrera de neumáticos', 'Tire Barrier'), 'block.valla_anuncios': ('Valla de anuncios', 'Ad Fence'),
    'block.copa_oro': ('Copa de oro', 'Gold Cup'), 'block.copa_plata': ('Copa de plata', 'Silver Cup'), 'block.copa_bronce': ('Copa de bronce', 'Bronze Cup'), 'item.bolido': ('Bólido', 'Race Car'), 'entity.bolido': ('Bólido', 'Race Car'),
    'item.tramo_via': ('Tramo de vía', 'Track Segment'), 'item.coche_choque': ('Coche de choque', 'Bumper Car'), 'item.algodon_azucar': ('Algodón de azúcar', 'Cotton Candy'), 'item.globo': ('Globo', 'Balloon'),
    'entity.vagon': ('Vagón de montaña rusa', 'Roller Coaster Car'), 'entity.cabina': ('Cabina de la noria', 'Ferris Wheel Cabin'), 'entity.coche_choque': ('Coche de choque', 'Bumper Car'), 'entity.visitante': ('Visitante', 'Visitor'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'montana': ('Your own roller coaster', [
        'The station appears behind the control panel: 14 blocks of platform. Leave free room around it',
        'Click to open the builder. You place pieces one after another: straights, curves, climbs, loops and corkscrews. Each one uses Track Segments',
        'Pieces can have a motor: the chain lifts the train slowly, the launch shoots it and the brake stops it',
        'With Close circuit, the track goes back to the station by itself. You can also set up one of the three ready-made coasters in one go',
        'Give it power, get in a car and it departs after eight seconds. You will see your speed, height and the force that presses you',
        'The more exciting the coaster is, the more visitors come to the park. But if it presses too hard, they get sick']),
    'noria': ('The Ferris wheel', [
        'The wheel builds itself behind the control panel. It needs the space free of blocks',
        'With power it spins. Click a cabin when it passes the bottom to get in, and sneak at the bottom to get off',
        'Its screen changes the size, the speed, the color and the pattern of the lights']),
    'choque': ('The bumper cars', [
        'Put Bumper Car Floor on the ground, at least 25 blocks, and an edge so that they do not get out',
        'The booth goes next to the floor and needs power',
        'Place the cars on top. A dye changes their color, and a hit with your hand picks them up',
        'Press Start round and drive with W, A, S and D. Ramming someone head-on gives points',
        'With Drivers on, empty cars are driven by fairground drivers. That way there is always someone to ram']),
    'parque': ('A park with visitors', [
        'With the Ticket Booth open, people start coming. Each one pays in emeralds, and you collect them',
        'Stars go up with different and exciting rides, and with what people think. With more stars more people come, and they pay more',
        'The Cotton Candy Stand makes clouds out of sugar. Visitors buy them, and they give you speed',
        'On the High Striker you have to hit when the light is at the very top. If the bell rings, you win a plushie',
        'Light Posts join by themselves with string lights to the ones nearby. They count for how pretty the park is']),
    'circuito': ('Your own circuit', [
        'The Finish Tower raises an arch over the track. On its screen you choose how wide the track is',
        'Press Record circuit, get in a vehicle and drive a full lap. Wherever you go, that will be the track',
        'With Pave, the tower turns the grass into Asphalt by itself, with Kerbs on the edges of the curves. It takes the blocks from the chests touching it',
        'From then on it times everyone who crosses the finish line. The see-through car you will see racing with you is the one of the best lap']),
    'carrera': ('Racing', [
        'With Start race the rivals come out, and you have ten seconds to line up behind the line. Any vehicle will do',
        'The five lights turn on and, when they go out, race. If you jump the start, five seconds of penalty',
        'Right behind another car you catch its slipstream and go faster. With a turbo from the Workshop, the sprint key gives you a boost',
        'The first three get a cup and emeralds. The harder, the longer and the more rivals, the bigger the prize']),
    'taller': ('The Racing Workshop', [
        'Park the car, the motorbike, the rover or the race car in front of the Workshop, and give it power',
        'Motor, turbo, wheels and battery, with three levels each. The parts come from your inventory and the arms install them',
        'It also changes the color and the number of the race car. And the upgrades stay on even if you pick it up']),
}
ruta = os.path.join(JAVA, 'ponder', 'FeriaPonderScenes.java')
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', open(ruta, encoding='utf-8').read(), re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = [a or b for a, b in re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"|\.text\("((?:[^"\\]|\\.)*)"\)', cuerpo)]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        # Ponder pasa sus textos por String.format: un % suelto da "Format error"
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = tuple(x.replace('%', '%%') for x in par)

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

"""Datos de la v0.20.0: botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que se leen de
VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v20.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, bloque_simple, LANG, forma, CIR, BOB, HIE, LAT  # noqa

BLOQUES = ['tubo_viaje', 'estacion_tubo', 'tele', 'equipo_sonido', 'altavoz']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
# la nevera ocupa dos bloques: solo la suelta el de abajo
escribir('voltaje/loot_table/blocks/nevera.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [
    {'type': 'minecraft:item', 'name': 'voltaje:nevera', 'conditions': [
        {'condition': 'minecraft:block_state_property', 'block': 'voltaje:nevera', 'properties': {'half': 'lower'}}]}],
    'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES + ['nevera']])

# ------------------------------------------------------------ recetas
forma('tubo_viaje', ['HGH', 'G G', 'HGH'], {'H': HIE, 'G': 'minecraft:glass'}, 'building', n=8)
forma('estacion_tubo', ['HPH', 'BXB', 'HTH'], {'H': HIE, 'P': 'create:propeller', 'B': BOB, 'X': CIR, 'T': 'voltaje:tubo_viaje'})
forma('nevera', ['HIH', 'HCH', 'BXB'], {'H': HIE, 'I': 'minecraft:packed_ice', 'C': 'minecraft:chest', 'B': BOB, 'X': CIR}, 'misc')
forma('tele', ['HHH', 'GXG', 'HLH'], {'H': HIE, 'G': 'minecraft:glass_pane', 'X': CIR, 'L': 'minecraft:glowstone_dust'}, 'misc', n=2)
forma('equipo_sonido', ['LNL', 'WJW', 'BXB'], {'L': LAT, 'N': 'minecraft:amethyst_shard', 'W': '#minecraft:planks', 'J': 'minecraft:jukebox', 'B': BOB, 'X': CIR}, 'misc')
forma('altavoz', ['WHW', 'NBN', 'WHW'], {'W': '#minecraft:planks', 'H': HIE, 'N': 'minecraft:note_block', 'B': BOB}, 'misc', n=2)

# ------------------------------------------------------------ logros (los da el juego al hacerlo)
LOGROS = [
    ('tubo_viaje', 'voltaje:tubo_viaje', 'goal', ('Correo urgente', 'Express Mail'),
     ('Haz un viaje de 100 bloques o más por los tubos', 'Travel 100 blocks or more through the tubes')),
    ('nevera', 'voltaje:nevera', 'task', ('Picoteo de medianoche', 'Midnight Snack'),
     ('Cómete algo directamente de la nevera', 'Eat something straight from the fridge')),
    ('tele', 'voltaje:tele', 'task', ('¿Qué echan hoy?', "What's On Tonight?"), ('Enciende una tele', 'Turn on a TV')),
    ('equipo_sonido', 'voltaje:equipo_sonido', 'task', ('Pon esa que me gusta', 'Play My Song'),
     ('Pon un disco en el equipo de sonido', 'Play a record on the sound system')),
]
for (lid, icono, marco, titulo, desc) in LOGROS:
    escribir(f'voltaje/advancement/{lid}.json', {
        'parent': 'voltaje:root',
        'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                    'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': {'trigger': 'minecraft:impossible'}}, 'requirements': [['hecho']]})

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.tubo_viaje': ('Tubo de viaje', 'Travel Tube'),
    'block.voltaje.estacion_tubo': ('Estación de tubos', 'Tube Station'),
    'block.voltaje.nevera': ('Nevera', 'Fridge'),
    'block.voltaje.tele': ('Tele', 'TV'),
    'block.voltaje.equipo_sonido': ('Equipo de sonido', 'Sound System'),
    'block.voltaje.altavoz': ('Altavoz', 'Speaker'),
    'entity.voltaje.viajero': ('Tubo de viaje', 'Travel Tube'),
}
for (lid, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'tubo_viaje': ('Travelling at full speed through the Tubes', [
        'Place a Station at each spot and join them with Travel Tubes. Tubes turn, climb and cross however you like',
        'The station you leave from needs energy: 15 FE per block travelled. The one you arrive at does not',
        'Right-click a station to choose where to go, and to give it a new name',
        'You travel at about 30 blocks per second, watching everything through the glass, and come out of the other station',
        'Careful: if someone breaks the tube during the trip, you fly out through the hole']),
    'nevera': ('Food, always fresh in the Fridge', [
        'The Fridge stores 36 stacks of food and drink. Tubes and hoppers fill it too',
        'When you open it you can see what is inside, on its shelves',
        'Sneak and right-click to eat what suits you best without opening it. With energy it is cold, and what you eat this way fills you more',
        'It only uses 2 FE/t']),
    'tele': ('A TV as big as you like', [
        'The TV hangs on a wall. TVs next to each other make a single screen, up to 16x16 blocks',
        'Right-click turns it on and goes through its 6 channels: cartoons, weather, aquarium, fireplace, landscapes and space',
        'The weather channel shows the real time and weather of your world. You can even hear the fireplace',
        'Sneak and right-click turns it off. Redstone turns it on too, and it uses no energy']),
    'equipo_sonido': ('Music all over the base with the Sound System', [
        'The Sound System stores 9 records and plays them by itself: in order, repeating one or shuffled',
        'On its screen you can stop it, skip songs and change the volume',
        'Speakers within 48 blocks connect by themselves, without cables: the music plays from all of them at once',
        'It uses 10 FE/t plus 2 per speaker, only while playing. Redstone starts and stops it']),
}

java = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'voltaje', 'ponder',
                         'VoltajePonderScenes.java'), encoding='utf-8').read()
PONDER = {}
for sid, (titulo_en, textos_en) in INGLES.items():
    m = re.search(r'scene\.title\("' + sid + r'", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
    assert m, sid
    textos_es = [t.replace('\\"', '"') for t in re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"', m.group(2))]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    PONDER[sid] = ((m.group(1), titulo_en), list(zip(textos_es, textos_en)))

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    for k, v in NOMBRES.items():
        d[k] = v[idx]
    for sid, (titulo, textos) in PONDER.items():
        for k in [k for k in d if k.startswith(f'voltaje.ponder.{sid}.text_')]:
            del d[k]
        d[f'voltaje.ponder.{sid}.header'] = titulo[idx]
        for i, t in enumerate(textos):
            d[f'voltaje.ponder.{sid}.text_{i + 1}'] = t[idx]
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')

if __name__ == '__main__':
    print('hecho', len(PONDER), 'escenas')

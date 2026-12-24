"""Datos de la v0.21.0 (la avioneta y la máquina recreativa): botín, etiquetas, recetas, logros y traducciones (con los textos
de Ponder, que se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v21.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, LANG, forma, CIR, BOB, HIE, LAT, ACE  # noqa

# ocupa dos bloques: solo la suelta el de abajo
escribir('voltaje/loot_table/blocks/maquina_recreativa.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [
    {'type': 'minecraft:item', 'name': 'voltaje:maquina_recreativa', 'conditions': [
        {'condition': 'minecraft:block_state_property', 'block': 'voltaje:maquina_recreativa', 'properties': {'half': 'lower'}}]}],
    'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', ['voltaje:maquina_recreativa'])

# ------------------------------------------------------------ recetas
forma('avioneta_electrica', ['AGA', 'PMP', 'WBW'], {'A': ACE, 'G': 'minecraft:glass_pane', 'P': 'create:propeller', 'M': 'voltaje:motor_potente',
                                                    'W': 'create:belt_connector', 'B': 'voltaje:bateria_litio'}, 'misc')
forma('maquina_recreativa', ['HLH', 'RGR', 'HXH'], {'H': HIE, 'L': 'minecraft:glowstone', 'R': 'minecraft:redstone', 'G': 'minecraft:glass_pane', 'X': CIR}, 'misc')

# ------------------------------------------------------------ logros (los da el juego al hacerlo)
LOGROS = [
    ('avioneta', 'voltaje:avioneta_electrica', 'task', ('Primeras horas de vuelo', 'First Flying Hours'),
     ('Despega con la Avioneta eléctrica', 'Take off in the Electric Plane')),
    ('avioneta_lejos', 'voltaje:avioneta_electrica', 'goal', ('Vuelo sin escalas', 'Non-Stop Flight'),
     ('Vuela 1.000 bloques sin tocar el suelo', 'Fly 1,000 blocks without touching the ground')),
    ('recreativa', 'voltaje:maquina_recreativa', 'task', ('Solo una partida más', 'Just One More Game'),
     ('Ponte a jugar en una Máquina recreativa', 'Start playing on an Arcade Machine')),
    ('recreativa_record', 'voltaje:maquina_recreativa', 'goal', ('El rey de los recreativos', 'King of the Arcade'),
     ('Bate un récord en una Máquina recreativa', 'Beat a high score on an Arcade Machine')),
]
for (lid, icono, marco, titulo, desc) in LOGROS:
    escribir(f'voltaje/advancement/{lid}.json', {
        'parent': 'voltaje:' + {'avioneta_lejos': 'avioneta', 'recreativa_record': 'recreativa'}.get(lid, 'root'),
        'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                    'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': {'trigger': 'minecraft:impossible'}}, 'requirements': [['hecho']]})

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.maquina_recreativa': ('Máquina recreativa', 'Arcade Machine'),
    'item.voltaje.avioneta_electrica': ('Avioneta eléctrica', 'Electric Plane'),
    'entity.voltaje.avioneta': ('Avioneta eléctrica', 'Electric Plane'),
}
for (lid, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'avioneta': ('Flying the Electric Plane', [
        'Right-click flat ground to place the Electric Plane. It seats two: the first person in is the pilot',
        'W opens the throttle and S closes it. It needs a run of about 25 blocks to take off',
        'Once it is running fast, look up (or hold Space) and it will leave the ground',
        'In the air it goes where you look, and banks by itself when turning. A and D help. Hold the sprint key to look around without changing course',
        'Do not fly too slowly: the wings stop holding it up and it falls. With no battery it still glides, so there is time to land',
        'It charges near a Charging Post. It has a trunk (sneak + right-click), and if you hit it with nobody inside you pick it up']),
    'maquina_recreativa': ('Playing a game on the Arcade Machine', [
        'The Arcade Machine only uses 4 FE/t. Energy can go in through its upper or its lower half',
        'Right-click to play. It has five real games: Snake, Blocks, Bricks, Invaders and Plane',
        'Others see your game on the screen of the cabinet. When there is nobody around, it plays by itself',
        'It keeps the five best scores of each game. Beating the record gives a 2-second redstone signal']),
}

java = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'voltaje', 'ponder',
                         'VoltajePonderScenes.java'), encoding='utf-8').read()
PONDER = {}
for sid, (titulo_en, textos_en) in INGLES.items():
    m = re.search(r'scene\.title\("' + sid + r'", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
    assert m, sid
    textos_es = [t.replace('\\"', '"') for t in re.findall(r'(?:texto\(scene, |\.text\()"((?:[^"\\]|\\.)*)"', m.group(2))]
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

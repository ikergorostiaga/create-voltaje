"""Datos de la v0.22.0 (la campaña y los drones constructores): botín, etiquetas, recetas, logros y traducciones (con los textos
de Ponder, que se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v22.py
Las misiones van aparte, en datos_campana.py. (al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, sin_forma, LANG, forma, CIR, BOB, HIE, LAT, ACE  # noqa

for b in ('base_constructora', 'trofeo'):
    escribir(f'voltaje/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'voltaje:{b}'}],
                                                                                          'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', ['voltaje:base_constructora', 'voltaje:trofeo', 'voltaje:pieza_gigante'])

# ------------------------------------------------------------ recetas
sin_forma('libro_misiones', ['minecraft:book', 'voltaje:cable'])
sin_forma('plano_construccion', ['minecraft:paper', 'minecraft:paper', 'minecraft:blue_dye', 'minecraft:iron_nugget'])
forma('base_constructora', ['DPD', 'ACA', 'DBD'], {'D': 'voltaje:dron', 'P': 'minecraft:glass_pane', 'A': ACE, 'C': CIR, 'B': 'voltaje:bateria'}, 'misc')

# ------------------------------------------------------------ logros (los da el juego al hacerlo)
LOGROS = [
    ('obra', 'voltaje:base_constructora', 'goal', ('Obra terminada', 'Construction Complete'),
     ('Construye un edificio con la Base constructora', 'Build a building with the Construction Base')),
    ('leyenda', 'voltaje:trofeo', 'challenge', ('Leyenda', 'Legend'),
     ('Termina la campaña entera', 'Finish the whole campaign')),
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
    'block.voltaje.base_constructora': ('Base constructora', 'Construction Base'),
    'block.voltaje.pieza_gigante': ('Pieza de una máquina gigante', 'Giant Machine Part'),
    'block.voltaje.trofeo': ('Trofeo de la campaña', 'Campaign Trophy'),
    'item.voltaje.libro_misiones': ('Libro de misiones', 'Quest Book'),
    'item.voltaje.plano_construccion': ('Plano de construcción', 'Building Blueprint'),
    'entity.voltaje.dron_constructor': ('Dron constructor', 'Construction Drone'),
    'key.voltaje.campana': ('Abrir las misiones', 'Open Quests'),
}
for (lid, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'base_constructora': ('Copying buildings with the Construction Base', [
        'The Building Blueprint copies buildings: right-click one corner, right-click the opposite one, and sneak + right-click to copy it',
        'Put the written blueprint in the Construction Base: a hologram shows how it will look in front of it',
        'On its screen you move it, rotate it and see the materials it needs. It takes them from the chests within 8 blocks',
        'Press Empezar and four drones come out and build it block by block. Each block uses 60 FE',
        'It also takes buildings down: switch the Construir button to Desmontar and it removes the building of the blueprint and stores the blocks in the chests',
        'With "Quitar estorbos" they dig out the blocks in the way, but never chests or machines']),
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

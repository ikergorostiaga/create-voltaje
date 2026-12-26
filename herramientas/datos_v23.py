"""Datos de la v0.23.0 (el laboratorio genético y la central nuclear abandonada): botín, etiquetas, recetas, logros y traducciones
(con los textos de Ponder, que se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v23.py
"""
import json, os, re
from datos_v22 import escribir, anadir_tag, sin_forma, LANG, forma, CIR, BOB, HIE, LAT, ACE  # noqa

M = lambda s: ['minecraft:' + x for x in s.split()]
escribir('voltaje/loot_table/blocks/laboratorio_genetico.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:laboratorio_genetico'}],
                                                                                                       'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', ['voltaje:laboratorio_genetico'])

# ------------------------------------------------------------ qué gen lleva cada bicho (los que no están: según lo que sean)
GENES = {
    'alas': 'phantom parrot bee bat ghast vex allay breeze',
    'teletransporte': 'enderman endermite shulker',
    'explosivo': 'creeper',
    'fuego': 'blaze magma_cube strider zombified_piglin piglin piglin_brute wither_skeleton',
    'hielo': 'snow_golem polar_bear stray',
    'sonico': 'warden',
    'veneno': 'cave_spider witch bogged pufferfish',
    'tirador': 'skeleton pillager skeleton_horse',
    'trepar': 'spider silverfish',
    'acuatico': 'turtle squid glow_squid cod salmon tropical_fish dolphin axolotl drowned guardian elder_guardian tadpole',
    'salto': 'rabbit goat frog slime',
    'bodega': 'donkey mule llama trader_llama camel',
    'fuerza': 'iron_golem ravager hoglin zoglin panda zombie husk zombie_villager vindicator evoker zombie_horse',
    'velocidad': 'horse cat ocelot fox wolf',
    'granja': 'cow mooshroom sheep chicken pig sniffer armadillo villager wandering_trader',
}
for g, l in GENES.items():
    escribir(f'voltaje/tags/entity_type/gen/{g}.json', {'values': M(l)})
escribir('voltaje/tags/entity_type/sin_adn.json', {'values': M('ender_dragon wither') + ['voltaje:quimera', 'voltaje:robot'] + [{'id': x, 'required': False} for x in (
    ['#c:bosses'] + ['voltaje_defensa:' + q for q in 'soldado_robot coloso_asedio titan gusano_acero dron_centinela nave_nodriza ovni dirigible mecha taladrador'.split()]
    + ['voltaje_espacio:' + q for q in 'dron_minero leviatan reina_selenita'.split()])]})

# ------------------------------------------------------------ recetas
forma('laboratorio_genetico', ['ACA', 'GEG', 'PBP'], {'A': ACE, 'C': 'voltaje:clonadora', 'G': 'minecraft:tinted_glass', 'E': 'voltaje:superordenador', 'P': 'voltaje:plastico', 'B': 'voltaje:bateria'}, 'misc')
forma('jeringuilla', ['  A', ' G ', 'I  '], {'A': 'voltaje:plastico', 'G': 'minecraft:glass_pane', 'I': 'minecraft:iron_nugget'}, 'equipment')
forma('silbato', ['LLL', 'LC '], {'L': 'minecraft:gold_nugget', 'C': CIR}, 'equipment')

# ------------------------------------------------------------ logros (los da el juego al hacerlo)
LOGROS = [
    ('muestra_adn', 'voltaje:jeringuilla', 'task', 'root', ('Esto no va a doler', 'This Won\'t Hurt'), ('Saca una muestra de ADN con la jeringuilla', 'Take a DNA sample with the syringe')),
    ('quimera', 'voltaje:laboratorio_genetico', 'goal', 'muestra_adn', ('¡Está vivo!', 'It\'s Alive!'), ('Mezcla dos bichos en el Laboratorio genético', 'Mix two creatures in the Genetics Lab')),
    ('montura', 'voltaje:silbato', 'goal', 'quimera', ('De la jaula a la silla', 'From Cage to Saddle'), ('Crea una quimera que te lleve encima', 'Create a chimera you can ride')),
]
for (lid, icono, marco, padre, titulo, desc) in LOGROS:
    escribir(f'voltaje/advancement/{lid}.json', {
        'parent': f'voltaje:{padre}',
        'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                    'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': {'trigger': 'minecraft:impossible'}}, 'requirements': [['hecho']]})

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.laboratorio_genetico': ('Laboratorio genético', 'Genetics Lab'),
    'item.voltaje.jeringuilla': ('Jeringuilla de ADN', 'DNA Syringe'),
    'item.voltaje.muestra_adn': ('Muestra de ADN', 'DNA Sample'),
    'item.voltaje.muestra_adn.de': ('ADN: %s', 'DNA: %s'),
    'item.voltaje.silbato': ('Silbato para quimeras', 'Chimera Whistle'),
    'entity.voltaje.quimera': ('Quimera', 'Chimera'),
}
for (lid, _, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
}

java = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'voltaje', 'ponder', 'VoltajePonderScenes.java'), encoding='utf-8').read()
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

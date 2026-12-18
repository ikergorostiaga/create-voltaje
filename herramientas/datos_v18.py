"""Datos de la v0.18.0: botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que se leen de
VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v18.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, bloque_simple, LANG, forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa

MAQUINAS = ['yunque_electrico', 'apicultor', 'hormigonera', 'compactador', 'cultivador_amatista']
for n in MAQUINAS + ['cristal_inteligente']:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in MAQUINAS + ['cristal_inteligente']])

# ------------------------------------------------------------ recetas
PB = 'voltaje:bateria_portatil'
TUBO = 'create:electron_tube'
forma('yunque_electrico', ['AYA', 'BXB', 'HHH'], {'A': ACE, 'Y': 'minecraft:anvil', 'B': BOB, 'X': CIR, 'H': HIE})
forma('apicultor', ['HCH', 'GXG', 'HFH'], {'H': HIE, 'C': 'minecraft:campfire', 'G': 'minecraft:glass_bottle', 'X': CIR,
                                         'F': 'minecraft:shears'})
forma('hormigonera', ['H H', 'BXB', 'HCH'], {'H': HIE, 'B': 'minecraft:bucket', 'X': CIR, 'C': 'create:mechanical_mixer'})
forma('compactador', ['HPH', 'BXB', 'HPH'], {'H': HIE, 'P': 'minecraft:piston', 'B': BOB, 'X': CIR})
forma('cultivador_amatista', ['HAH', 'BXB', 'HAH'], {'H': HIE, 'A': 'minecraft:amethyst_shard', 'B': BOB, 'X': CIR})
forma('cristal_inteligente', ['GGG', 'GRG', 'GGG'], {'G': 'minecraft:glass', 'R': 'minecraft:redstone'}, 'building', n=8)
forma('baliza_regreso', ['HEH', 'EXE', 'HBH'], {'H': HIE, 'E': 'minecraft:ender_pearl', 'X': CIR, 'B': PB}, 'equipment')
forma('modulo_minimapa', ['HMH', 'BXB'], {'H': HIE, 'M': 'minecraft:map', 'B': BOB, 'X': CIR}, 'equipment')
forma('propulsor_elitros', ['HTH', 'BXB', 'HFH'], {'H': HIE, 'T': TUBO, 'B': PB, 'X': CIR,
                                                 'F': 'minecraft:firework_rocket'}, 'equipment')
forma('bomba_mano', ['  T', 'HXH', 'HBH'], {'T': 'create:fluid_pipe', 'H': HIE, 'X': CIR, 'B': 'minecraft:bucket'},
      'equipment')

# ------------------------------------------------------------ logros
LOGROS = [
    ('yunque_electrico', 'encantadora', 'voltaje:yunque_electrico', 'task', ('Nunca demasiado caro', 'Never Too Expensive'),
     ('Fabrica un yunque eléctrico', 'Craft an electric anvil'), 'voltaje:yunque_electrico'),
    ('apicultor', 'root', 'voltaje:apicultor', 'task', ('Sin picaduras', 'No Stings Attached'),
     ('Fabrica un apicultor', 'Craft a beekeeper'), 'voltaje:apicultor'),
    ('hormigonera', 'root', 'voltaje:hormigonera', 'task', ('Obra en marcha', 'Under Construction'),
     ('Fabrica una hormigonera', 'Craft a concrete mixer'), 'voltaje:hormigonera'),
    ('compactador', 'root', 'voltaje:compactador', 'task', ('Prensado al vacío', 'Packed Tight'),
     ('Fabrica un compactador', 'Craft a compactor'), 'voltaje:compactador'),
    ('cultivador_amatista', 'root', 'voltaje:cultivador_amatista', 'task', ('Cristales a demanda', 'Crystals on Demand'),
     ('Fabrica un cultivador de amatista', 'Craft an amethyst grower'), 'voltaje:cultivador_amatista'),
    ('baliza_regreso', 'root', 'voltaje:baliza_regreso', 'goal', ('Como en casa', 'No Place Like Home'),
     ('Fabrica una baliza de regreso', 'Craft a recall beacon'), 'voltaje:baliza_regreso'),
    ('minimapa', 'root', 'voltaje:modulo_minimapa', 'task', ('Nunca más perdido', 'Never Lost Again'),
     ('Fabrica un módulo minimapa para el casco eléctrico', 'Craft a minimap module for the electric helmet'),
     'voltaje:modulo_minimapa'),
    ('propulsor_elitros', 'jetpack', 'voltaje:propulsor_elitros', 'goal', ('Sin cohetes', 'Who Needs Rockets'),
     ('Fabrica un propulsor para élitros', 'Craft an elytra thruster'), 'voltaje:propulsor_elitros'),
    ('bomba_mano', 'root', 'voltaje:bomba_mano', 'task', ('Adiós, lago', 'Goodbye, Lake'),
     ('Fabrica una bomba de mano', 'Craft a hand pump'), 'voltaje:bomba_mano'),
    ('cristal_inteligente', 'root', 'voltaje:cristal_inteligente', 'task', ('Persianas del futuro', 'Blinds of the Future'),
     ('Fabrica cristal inteligente', 'Craft smart glass'), 'voltaje:cristal_inteligente'),
]
for (lid, padre, icono, marco, titulo, desc, obj) in LOGROS:
    crit = {'tiene': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': obj}]}}}
    d = {'parent': f'voltaje:{padre}',
         'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                     'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                     'show_toast': True, 'announce_to_chat': True, 'hidden': False},
         'criteria': crit, 'requirements': [['tiene']]}
    escribir(f'voltaje/advancement/{lid}.json', d)

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.yunque_electrico': ('Yunque eléctrico', 'Electric Anvil'),
    'block.voltaje.apicultor': ('Apicultor', 'Beekeeper'),
    'block.voltaje.hormigonera': ('Hormigonera', 'Concrete Mixer'),
    'block.voltaje.compactador': ('Compactador', 'Compactor'),
    'block.voltaje.cultivador_amatista': ('Cultivador de amatista', 'Amethyst Grower'),
    'block.voltaje.cristal_inteligente': ('Cristal inteligente', 'Smart Glass'),
    'item.voltaje.baliza_regreso': ('Baliza de regreso', 'Recall Beacon'),
    'item.voltaje.modulo_minimapa': ('Módulo minimapa', 'Minimap Module'),
    'item.voltaje.propulsor_elitros': ('Propulsor para élitros', 'Elytra Thruster'),
    'item.voltaje.bomba_mano': ('Bomba de mano', 'Hand Pump'),
}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'yunque_electrico': ('Enchanting without experience with the Electric Anvil', [
        'The Electric Anvil puts enchanted books on your items without spending experience levels',
        'The item goes in the first slot and the enchanted book in the second. It never says "Too Expensive!"',
        'Two equal enchantments of the same level go up one, like in the normal anvil. Those that cannot be combined are left out',
        'It uses 40 FE/t while working. The result goes to the chest next to it']),
    'apicultor': ('Honey without stings with the Beekeeper', [
        'The Beekeeper collects honey from the hives and nests around it without making the bees angry',
        'It reaches 5 blocks around. It only empties full hives',
        'With empty bottles in its slot it makes honey bottles. Without bottles it takes honeycombs',
        'It uses 200 FE for each hive it empties. What it collects goes to the chest next to it']),
    'hormigonera': ('Concrete by the ton with the Concrete Mixer', [
        'The Concrete Mixer turns concrete powder into concrete, without dropping it in water by hand',
        'It needs water: it takes it from a water source next to it, or you can pipe it in with Create pipes',
        'It uses 25 mB of water per block and 10 FE/t while working. The concrete goes to the chest next to it']),
    'compactador': ('Saving space with the Compactor', [
        'The Compactor packs 9 equal items into their block: ingots, nuggets, diamonds, redstone, wheat...',
        'With the Mode button on its screen it does the opposite: it splits each block into 9 items',
        'It only packs what can be split again. Everything else passes through untouched',
        'It uses 10 FE each time. What it makes goes to the chest next to it']),
    'cultivador_amatista': ('Amethyst without waiting with the Amethyst Grower', [
        'The Amethyst Grower makes the buds on budding amethyst grow much faster',
        'Place it near a geode: it reaches 4 blocks around',
        'When a cluster is fully grown it harvests it into its slots, without breaking the budding amethyst',
        'It uses 40 FE each time it grows a bud']),
    'cristal_inteligente': ('Windows that darken with Smart Glass', [
        'Smart Glass turns opaque with a redstone signal, and then it blocks light',
        'All touching Smart Glass blocks change at once: one lever darkens a whole window',
        'Right-click also toggles it. It needs no energy']),
}

java = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'voltaje', 'ponder',
                         'VoltajePonderScenes.java'), encoding='utf-8').read()
PONDER = {}
for sid, (titulo_en, textos_en) in INGLES.items():
    m = re.search(r'scene\.title\("' + sid + r'", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
    assert m, sid
    titulo_es = m.group(1)
    textos_es = re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"', m.group(2))
    textos_es = [t.replace('\\"', '"') for t in textos_es]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    PONDER[sid] = ((titulo_es, titulo_en), list(zip(textos_es, textos_en)))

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

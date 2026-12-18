"""Datos de la v0.16.0 (utilidades): botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que
se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v16.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, bloque_simple, LANG, forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa
from datos_v10 import bloque_con_datos

BLOQUES = ['terminal_red', 'reparador', 'aspiradora', 'generador_bloques', 'inhibidor_explosiones', 'alquimista']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
escribir('voltaje/loot_table/blocks/banco_experiencia.json', bloque_con_datos('banco_experiencia'))
# La tumba no suelta nada (sus cosas caen solas al romperla)
escribir('voltaje/loot_table/blocks/tumba.json', {'type': 'minecraft:block', 'pools': []})

anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES + ['banco_experiencia', 'tumba']])

# ------------------------------------------------------------ recetas
PB = 'voltaje:bateria_portatil'
forma('mochila', ['SLS', 'LCL', 'LBL'], {'S': 'minecraft:string', 'L': 'minecraft:leather', 'C': 'minecraft:chest', 'B': PB}, 'equipment')
forma('mochila_grande', ['ALA', 'LML', 'ALA'], {'A': ACE, 'L': 'minecraft:leather', 'M': 'voltaje:mochila'}, 'equipment')
forma('mando_red', ['E', 'X', 'B'], {'E': 'minecraft:ender_pearl', 'X': CIR, 'B': PB}, 'equipment')
forma('terminal_red', ['HXH', 'TCT', 'HAH'], {'H': HIE, 'X': CIR, 'T': 'create:electron_tube', 'C': 'minecraft:chest',
                                            'A': 'voltaje:tubo_objetos'})
forma('reparador', ['HAH', 'BXB', 'HHH'], {'H': HIE, 'A': 'minecraft:anvil', 'B': BOB, 'X': CIR})
forma('banco_experiencia', ['HGH', 'GLG', 'HXH'], {'H': HIE, 'G': 'minecraft:glass', 'L': 'minecraft:lapis_block', 'X': CIR})
forma('aspiradora', ['HPH', 'HXH', 'HCH'], {'H': HIE, 'P': 'create:propeller', 'X': CIR, 'C': 'minecraft:hopper'})
forma('generador_bloques', ['HAH', 'WXL', 'HAH'], {'H': HIE, 'A': ACE, 'W': 'minecraft:water_bucket', 'X': CIR,
                                                 'L': 'minecraft:lava_bucket'})
forma('inhibidor_explosiones', ['AOA', 'OXO', 'AOA'], {'A': ACE, 'O': 'minecraft:obsidian', 'X': CIR})
forma('alquimista', ['HBH', 'GXG', 'HCH'], {'H': HIE, 'B': 'minecraft:brewing_stand', 'G': 'minecraft:glass', 'X': CIR,
                                          'C': 'minecraft:cauldron'})

# ------------------------------------------------------------ logros
LOGROS = [
    ('mochila', 'root', 'voltaje:mochila', 'task', ('Todo a cuestas', 'Carry It All'),
     ('Fabrica una mochila eléctrica', 'Craft an electric backpack'), 'voltaje:mochila'),
    ('red', 'root', 'voltaje:terminal_red', 'goal', ('Cada cosa en su sitio', 'A Place for Everything'),
     ('Fabrica una terminal de la red de almacenamiento', 'Craft a storage network terminal'), 'voltaje:terminal_red'),
    ('mando', 'red', 'voltaje:mando_red', 'task', ('Desde el sofá', 'From the Couch'),
     ('Fabrica un mando inalámbrico de la red', 'Craft a wireless network remote'), 'voltaje:mando_red'),
    ('reparador', 'root', 'voltaje:reparador', 'task', ('Como nuevo', 'Good as New'),
     ('Fabrica un reparador eléctrico', 'Craft an electric repairer'), 'voltaje:reparador'),
    ('banco_xp', 'root', 'voltaje:banco_experiencia', 'task', ('Hucha de niveles', 'Piggy Bank of Levels'),
     ('Fabrica un banco de experiencia', 'Craft an experience bank'), 'voltaje:banco_experiencia'),
    ('aspiradora', 'root', 'voltaje:aspiradora', 'task', ('Ni una miga', 'Not a Crumb Left'),
     ('Fabrica una aspiradora', 'Craft a vacuum'), 'voltaje:aspiradora'),
    ('generador_bloques', 'root', 'voltaje:generador_bloques', 'task', ('Cantera de bolsillo', 'Pocket Quarry'),
     ('Fabrica un generador de bloques', 'Craft a block generator'), 'voltaje:generador_bloques'),
    ('inhibidor', 'escudo', 'voltaje:inhibidor_explosiones', 'goal', ('Creepers, no gracias', 'Creepers, No Thanks'),
     ('Fabrica un inhibidor de explosiones', 'Craft an explosion inhibitor'), 'voltaje:inhibidor_explosiones'),
    ('tumba', 'root', 'minecraft:skeleton_skull', 'task', ('Descanse en paz', 'Rest in Peace'),
     ('Recupera tus cosas de tu tumba', 'Get your things back from your grave'), None),
    ('alquimista', 'root', 'voltaje:alquimista', 'task', ('Química eléctrica', 'Electric Chemistry'),
     ('Fabrica un alquimista eléctrico', 'Craft an electric alchemist'), 'voltaje:alquimista'),
]
for (lid, padre, icono, marco, titulo, desc, obj) in LOGROS:
    if obj:
        crit = {'tiene': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': obj}]}}}
        req = [['tiene']]
    else:
        crit = {'hecho': {'trigger': 'minecraft:impossible'}}
        req = [['hecho']]
    d = {'parent': f'voltaje:{padre}',
         'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                     'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                     'show_toast': True, 'announce_to_chat': True, 'hidden': False},
         'criteria': crit, 'requirements': req}
    escribir(f'voltaje/advancement/{lid}.json', d)

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.terminal_red': ('Terminal de almacenamiento', 'Storage Terminal'),
    'block.voltaje.reparador': ('Reparador eléctrico', 'Electric Repairer'),
    'block.voltaje.banco_experiencia': ('Banco de experiencia', 'Experience Bank'),
    'block.voltaje.aspiradora': ('Aspiradora', 'Vacuum'),
    'block.voltaje.generador_bloques': ('Generador de bloques', 'Block Generator'),
    'block.voltaje.inhibidor_explosiones': ('Inhibidor de explosiones', 'Explosion Inhibitor'),
    'block.voltaje.alquimista': ('Alquimista eléctrico', 'Electric Alchemist'),
    'block.voltaje.tumba': ('Tumba', 'Grave'),
    'item.voltaje.mochila': ('Mochila eléctrica', 'Electric Backpack'),
    'item.voltaje.mochila_grande': ('Mochila eléctrica grande', 'Large Electric Backpack'),
    'item.voltaje.mando_red': ('Mando inalámbrico de la red', 'Wireless Network Remote'),
    'key.voltaje.mochila': ('Abrir la mochila', 'Open backpack'),
    'key.categories.voltaje': ('Create: Voltaje', 'Create: Voltaje'),
}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'terminal_red': ('Everything at hand with the Storage Network', [
        'The Storage Terminal shows in a single screen everything in the inventories touching it',
        'It also reaches chests, barrels and electric storages connected with item tubes, however far away they are',
        'Right-click opens its screen: search, take a stack (left click) or one (right click), or store what you carry',
        'Below it has a crafting grid that takes the ingredients from the network again every time you craft something',
        'With the Wireless Remote linked to the terminal (right-click it) you can open it from anywhere. It uses 4 FE/t']),
    'reparador': ('Fixing tools with the Repairer', [
        'The Electric Repairer fixes worn tools, weapons and armor',
        'It only uses energy: 40 FE for each durability point. No experience or materials',
        'When it is good as new it goes to the output, and from there to the chest next to it']),
    'banco_experiencia': ('Storing levels in the Experience Bank', [
        'The Experience Bank stores your levels. On its screen you store or take one, or all of them at once',
        'With empty bottles it makes bottles o\' enchanting. When broken, the experience stays inside the block',
        'A mob grinder or a vacuum next to it hands over all the experience they collect']),
    'aspiradora': ('Picking up the floor with the Vacuum', [
        'The Vacuum picks up everything lying on the ground within 6 blocks',
        'It stores it and passes it to the chest or tube next to it. Area upgrades make it reach further',
        'In the filter slot you can put an item (it only takes that one) or a Create filter']),
    'generador_bloques': ('Endless stone with the Block Generator', [
        'The Block Generator mixes water and lava inside and makes blocks without using them up: only energy',
        'On its screen you choose which one: cobblestone, stone, deepslate, andesite, granite, diorite, basalt, limestone... or obsidian',
        'The blocks go to the chest next to it. Obsidian takes much longer and uses more']),
    'inhibidor_explosiones': ('Protecting your base with the Explosion Inhibitor', [
        'While it has energy, the Explosion Inhibitor stops explosions from breaking blocks within 16 blocks',
        'It works on creepers, TNT, ghast fireballs... Explosions still hurt, but they break nothing',
        'It uses 5 FE/t and 2,000 FE for every explosion it stops. A redstone signal turns it off']),
    'alquimista': ('Automatic potions with the Alchemist', [
        'The Electric Alchemist brews potions three at a time, with no brewing stand or blaze powder',
        'Up to 4 ingredients go on top, and they are added in order from left to right',
        'For example: nether wart, blaze powder, glowstone and gunpowder give splash potions of strength II',
        'Bottles go below. It fills empty ones with the water in its tank: from pipes or a water source next to it',
        'Finished potions go to the chest next to it. It uses 20 FE/t']),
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

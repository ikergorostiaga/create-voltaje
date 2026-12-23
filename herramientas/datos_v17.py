"""Datos de la v0.17.0 (más utilidades): botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que
se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v17.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, bloque_simple, LANG, forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa

BLOQUES = ['pescador', 'desencantador', 'comerciante', 'iluminador', 'importador_red', 'exportador_red', 'caja_fuerte',
           'mesa_holografica']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
# La puerta solo suelta el objeto desde la mitad de abajo
escribir('voltaje/loot_table/blocks/puerta_codigo.json', {'type': 'minecraft:block', 'pools': [{
    'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:puerta_codigo', 'conditions': [{
        'condition': 'minecraft:block_state_property', 'block': 'voltaje:puerta_codigo', 'properties': {'half': 'lower'}}]}],
    'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES + ['puerta_codigo']])
anadir_tag('minecraft/tags/block/doors.json', ['voltaje:puerta_codigo'])
anadir_tag('minecraft/tags/item/doors.json', ['voltaje:puerta_codigo'])

# ------------------------------------------------------------ recetas
PB = 'voltaje:bateria_portatil'
TUBO = 'create:electron_tube'
forma('pescador', ['HRH', 'GXG', 'HWH'], {'H': HIE, 'R': 'minecraft:fishing_rod', 'G': 'minecraft:glass', 'X': CIR,
                                        'W': 'minecraft:water_bucket'})
forma('desencantador', ['HLH', 'BXB', 'HGH'], {'H': HIE, 'L': 'minecraft:book', 'B': BOB, 'X': CIR,
                                             'G': 'minecraft:grindstone'})
forma('comerciante', ['HEH', 'GXG', 'HCH'], {'H': HIE, 'E': 'minecraft:emerald', 'G': 'minecraft:glass', 'X': CIR,
                                           'C': 'minecraft:chest'})
forma('iluminador', ['HLH', 'DXD', 'HHH'], {'H': HIE, 'L': 'minecraft:lantern', 'D': 'minecraft:dispenser', 'X': CIR})
forma('importador_red', ['HTH', 'AXA', 'HCH'], {'H': HIE, 'T': TUBO, 'A': 'voltaje:tubo_objetos', 'X': CIR,
                                              'C': 'minecraft:hopper'})
forma('exportador_red', ['HTH', 'AXA', 'HDH'], {'H': HIE, 'T': TUBO, 'A': 'voltaje:tubo_objetos', 'X': CIR,
                                              'D': 'minecraft:dropper'})
forma('caja_fuerte', ['AAA', 'ACA', 'AXA'], {'A': ACE, 'C': 'minecraft:chest', 'X': CIR})
forma('puerta_codigo', ['AA', 'AX', 'AA'], {'A': ACE, 'X': CIR})
forma('mesa_holografica', ['GMG', 'TXT', 'HBH'], {'G': 'minecraft:glass', 'M': 'minecraft:map', 'T': TUBO, 'X': CIR,
                                                'B': BOB, 'H': HIE})
forma('tableta', ['HGH', 'EXE', 'HBH'], {'H': HIE, 'G': 'minecraft:glass_pane', 'E': 'minecraft:ender_pearl', 'X': CIR,
                                       'B': PB}, 'equipment')
forma('modulo_comedero', ['HAH', 'BXB'], {'H': HIE, 'A': 'minecraft:apple', 'B': BOB, 'X': CIR}, 'equipment')

# ------------------------------------------------------------ logros
LOGROS = [
    ('pescador', 'root', 'voltaje:pescador', 'task', ('Sin mojarse los pies', 'Dry Feet'),
     ('Fabrica un pescador automático', 'Craft an auto fisher'), 'voltaje:pescador'),
    ('desencantador', 'encantadora', 'voltaje:desencantador', 'task', ('Deshaciendo hechizos', 'Undoing Spells'),
     ('Fabrica un desencantador', 'Craft a disenchanter'), 'voltaje:desencantador'),
    ('comerciante', 'root', 'voltaje:comerciante', 'goal', ('Negocio redondo', 'Sweet Deal'),
     ('Fabrica un comerciante automático', 'Craft an auto trader'), 'voltaje:comerciante'),
    ('puertos', 'red', 'voltaje:importador_red', 'task', ('Entra y sale', 'In and Out'),
     ('Fabrica un importador o un exportador de la red', 'Craft a network importer or exporter'),
     ['voltaje:importador_red', 'voltaje:exportador_red']),
    ('tableta', 'red', 'voltaje:tableta', 'task', ('Todo bajo control', 'Everything Under Control'),
     ('Fabrica una tableta', 'Craft a tablet'), 'voltaje:tableta'),
    ('caja_fuerte', 'root', 'voltaje:caja_fuerte', 'task', ('Bajo llave', 'Under Lock and Key'),
     ('Fabrica una caja fuerte o una puerta con código', 'Craft a safe or a keypad door'),
     ['voltaje:caja_fuerte', 'voltaje:puerta_codigo']),
    ('holograma', 'root', 'voltaje:mesa_holografica', 'goal', ('Vista de pájaro', "Bird's-Eye View"),
     ('Fabrica una mesa holográfica', 'Craft a holographic table'), 'voltaje:mesa_holografica'),
    ('iluminador', 'root', 'voltaje:iluminador', 'task', ('Que se haga la luz', 'Let There Be Light'),
     ('Fabrica un iluminador', 'Craft an illuminator'), 'voltaje:iluminador'),
    ('comedero', 'root', 'voltaje:modulo_comedero', 'task', ('Comer sin manos', 'Hands-Free Snacking'),
     ('Fabrica un módulo comedero para el casco eléctrico', 'Craft a feeder module for the electric helmet'),
     'voltaje:modulo_comedero'),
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
    'block.voltaje.pescador': ('Pescador automático', 'Auto Fisher'),
    'block.voltaje.desencantador': ('Desencantador', 'Disenchanter'),
    'block.voltaje.comerciante': ('Comerciante automático', 'Auto Trader'),
    'block.voltaje.iluminador': ('Iluminador', 'Illuminator'),
    'block.voltaje.importador_red': ('Importador de la red', 'Network Importer'),
    'block.voltaje.exportador_red': ('Exportador de la red', 'Network Exporter'),
    'block.voltaje.caja_fuerte': ('Caja fuerte', 'Safe'),
    'block.voltaje.puerta_codigo': ('Puerta con código', 'Keypad Door'),
    'block.voltaje.mesa_holografica': ('Mesa holográfica', 'Holographic Table'),
    'item.voltaje.tableta': ('Tableta', 'Tablet'),
    'item.voltaje.modulo_comedero': ('Módulo comedero', 'Feeder Module'),
}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'pescador': ('Endless fishing with the Auto Fisher', [
        'The Auto Fisher only fishes with water around it: in a 5x5 square, at its height or just below',
        'Put a fishing rod in its slot. It wears it out; Lure makes it faster and Luck of the Sea brings more treasure',
        'With 16 water blocks or more it also fishes treasure, like in open sea. The catch goes to the chest next to it',
        'Experience goes to an experience bank if there is one next to it. It uses 10 FE/t']),
    'desencantador': ('Getting enchantments back with the Disenchanter', [
        'The Disenchanter takes the enchantments off an item and moves them to books',
        'The enchanted item goes on top and plain books below. It takes them one at a time, each into its own book',
        'When none are left, the item comes out clean and without the stacked repair cost',
        'An enchanted book with several enchantments is also split into books with just one']),
    'comerciante': ('Endless trading with the Auto Trader', [
        'The Auto Trader trades with a villager kept in a capture cage',
        'Catch a villager with the cage and put it in its slot. Choose the trade with the arrows on top',
        'Put the payment in the slots on the left, or feed it with tubes. Each trade takes 2 seconds and never runs out',
        'What you buy goes to the chest next to it. The wandering trader works too']),
    'autocrafteo_red': ('Crafting from the Terminal', [
        'On the Terminal screen, the Craft button shows everything that can be crafted',
        'Choose how many with the xN button and click what you want: it also crafts the intermediate parts with what is in the network',
        'What is crafted goes to your inventory, or to the network if you shift-click. Darker entries cannot be crafted',
        'It uses 20 FE for each craft, from the terminal\'s energy']),
    'puertos_red': ('Moving items in and out of the network with the Importer and the Exporter', [
        'The Importer moves everything in the inventory it faces into the network: chests, furnaces, farms...',
        'If you put samples on its screen, it only moves those items',
        'The Exporter does the opposite: it keeps an amount of each sample in the inventory it faces, taking it from the network',
        'They join the terminal by touching it or through item tubes. They use 2 FE per item']),
    'seguridad': ('Keeping your things safe with the Safe and the Keypad Door', [
        'The Safe is like a double chest that only its owner can open... or whoever knows the code',
        'Sneak and right-click to set a code of up to 8 digits. Everyone else will have to type it',
        'Only its owner can break it, and it withstands any explosion',
        'The Keypad Door works the same way: its owner opens and closes it, and others use the code. It closes by itself after 3 seconds']),
    'mesa_holografica': ('Seeing the terrain with the Holographic Table', [
        'The Holographic Table projects a scale model of its surroundings above it, made of the same blocks, with everyone who is moving around there',
        'Right-click to change mode: Terrain, or Underground, which shows caves, lava, water and how many ores of each kind there are',
        'Sneak and right-click to zoom in or out: from 17 to 81 blocks across',
        'It uses 8 FE/t. A redstone signal turns it off']),
    'electroiman': ('Gathering animals and monsters with the Electromagnet', [
        'When powered, the Electromagnet pulls the animals and monsters within 6 blocks towards it',
        'Use it to gather animals in a pen or to bring monsters to the mob grinder. It does nothing to players or pets',
        'Right-click changes what it pulls: everything, only animals or only monsters',
        'It uses 10 FE/t. A redstone signal turns it off']),
    'iluminador': ('No more monsters with the Illuminator', [
        'The Illuminator places torches only in dark spots, where monsters could spawn',
        'Put them on its screen: torches or lanterns of any kind. It reaches 16 blocks around and 8 up and down',
        'It uses 50 FE for each light it places. Area upgrades make it reach further']),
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

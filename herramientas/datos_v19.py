"""Datos de la v0.19.0: botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que se leen de
VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v19.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os, re
from datos_v12 import escribir, anadir_tag, bloque_simple, LANG, forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa

BLOQUES = ['ventilador_electrico', 'prensa_electrica', 'mezcladora_electrica', 'rompedor_bloques', 'colocador_bloques',
           'papelera_electrica', 'trampolin', 'pista_aceleracion', 'pantalla_led', 'foco']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES])
anadir_tag('minecraft/tags/item/chest_armor.json', ['voltaje:pechera_electrica'])

# ------------------------------------------------------------ recetas
PB = 'voltaje:bateria_portatil'
TUBO = 'create:electron_tube'
forma('ventilador_electrico', ['HFH', 'BXB', 'HHH'], {'H': HIE, 'F': 'create:encased_fan', 'B': BOB, 'X': CIR})
forma('prensa_electrica', ['HPH', 'BXB', 'HAH'], {'H': HIE, 'P': 'create:mechanical_press', 'B': BOB, 'X': CIR, 'A': ACE})
forma('mezcladora_electrica', ['HMH', 'BXB', 'HCH'], {'H': HIE, 'M': 'create:mechanical_mixer', 'B': BOB, 'X': CIR,
                                                    'C': 'create:basin'})
forma('rompedor_bloques', ['HDH', 'BXB', 'HHH'], {'H': HIE, 'D': 'create:mechanical_drill', 'B': BOB, 'X': CIR})
forma('colocador_bloques', ['HDH', 'BXB', 'HHH'], {'H': HIE, 'D': 'create:deployer', 'B': BOB, 'X': CIR})
forma('papelera_electrica', ['H H', 'HXH', 'HLH'], {'H': HIE, 'X': CIR, 'L': 'minecraft:lava_bucket'})
forma('trampolin', ['SSS', 'HXH', 'H H'], {'S': 'minecraft:slime_ball', 'H': HIE, 'X': CIR}, 'misc')
forma('pista_aceleracion', ['PPP', 'BXB'], {'P': 'minecraft:powered_rail', 'B': BOB, 'X': CIR}, 'misc', n=6)
forma('pantalla_led', ['GGG', 'LXL', 'HHH'], {'G': 'minecraft:glass_pane', 'L': 'minecraft:glowstone_dust', 'X': CIR, 'H': HIE},
      'building', n=4)
forma('foco', [' G ', 'HLH', 'HXH'], {'G': 'minecraft:glass', 'H': HIE, 'L': 'voltaje:lampara_electrica', 'X': CIR})
forma('pechera_electrica', ['L L', 'LXL', 'BLB'], {'L': '#c:ingots/litio', 'X': CIR, 'B': BOB}, 'equipment')
forma('modulo_fundidor', ['HFH', 'BXB'], {'H': HIE, 'F': 'minecraft:blast_furnace', 'B': BOB, 'X': CIR}, 'equipment')
forma('modulo_selector', ['HEH', 'BXB'], {'H': HIE, 'E': 'minecraft:lapis_block', 'B': BOB, 'X': CIR}, 'equipment')
forma('configurador', ['  T', ' X ', 'H  '], {'T': 'create:wrench', 'X': CIR, 'H': HIE}, 'equipment')
forma('cinturon_herramientas', ['LCL', 'LXL'], {'L': 'minecraft:leather', 'C': 'minecraft:chest', 'X': CIR}, 'equipment')
forma('modulo_visor', ['HGH', 'BXB'], {'H': HIE, 'G': 'minecraft:spyglass', 'B': BOB, 'X': CIR}, 'equipment')
forma('modulo_doble_salto', ['HFH', 'BXB'], {'H': HIE, 'F': 'minecraft:phantom_membrane', 'B': BOB, 'X': CIR}, 'equipment')
forma('escaner', ['HCH', 'GXG', 'HBH'], {'H': HIE, 'C': 'minecraft:compass', 'G': 'minecraft:glass_pane', 'X': CIR, 'B': PB},
      'equipment')
forma('lancha_electrica', ['M X', 'HOH'], {'M': 'create:propeller', 'X': CIR, 'H': HIE, 'O': 'minecraft:oak_boat'}, 'misc')

# ------------------------------------------------------------ logros
LOGROS = [
    ('ventilador_electrico', 'root', 'voltaje:ventilador_electrico', 'task', ('Aire acondicionado', 'Air Conditioning'),
     ('Fabrica un ventilador eléctrico', 'Craft an electric fan'), 'voltaje:ventilador_electrico'),
    ('prensa_electrica', 'root', 'voltaje:prensa_electrica', 'task', ('Bajo presión', 'Under Pressure'),
     ('Fabrica una prensa eléctrica', 'Craft an electric press'), 'voltaje:prensa_electrica'),
    ('mezcladora_electrica', 'root', 'voltaje:mezcladora_electrica', 'task', ('Agitado, no removido', 'Shaken, Not Stirred'),
     ('Fabrica una mezcladora eléctrica', 'Craft an electric mixer'), 'voltaje:mezcladora_electrica'),
    ('rompedor_bloques', 'root', 'voltaje:rompedor_bloques', 'task', ('Cantera sin fin', 'Endless Quarry'),
     ('Fabrica un rompedor de bloques', 'Craft a block breaker'), 'voltaje:rompedor_bloques'),
    ('colocador_bloques', 'root', 'voltaje:colocador_bloques', 'task', ('Albañil robótico', 'Robot Bricklayer'),
     ('Fabrica un colocador de bloques', 'Craft a block placer'), 'voltaje:colocador_bloques'),
    ('papelera_electrica', 'root', 'voltaje:papelera_electrica', 'task', ('Punto limpio', 'Recycling Centre'),
     ('Fabrica una papelera eléctrica', 'Craft an electric trash can'), 'voltaje:papelera_electrica'),
    ('trampolin', 'root', 'voltaje:trampolin', 'task', ('Hasta el infinito', 'To Infinity'),
     ('Fabrica un trampolín eléctrico', 'Craft an electric trampoline'), 'voltaje:trampolin'),
    ('pantalla_led', 'root', 'voltaje:pantalla_led', 'task', ('Cartel luminoso', 'Neon Sign'),
     ('Fabrica una pantalla LED', 'Craft an LED screen'), 'voltaje:pantalla_led'),
    ('pechera_electrica', 'root', 'voltaje:pechera_electrica', 'goal', ('Escudo de energía', 'Energy Shield'),
     ('Fabrica la pechera eléctrica', 'Craft the electric chestplate'), 'voltaje:pechera_electrica'),
    ('escaner', 'root', 'voltaje:escaner', 'task', ('Explorador', 'Explorer'),
     ('Fabrica un escáner de exploración', 'Craft an exploration scanner'), 'voltaje:escaner'),
    ('lancha_electrica', 'root', 'voltaje:lancha_electrica', 'task', ('Fueraborda', 'Outboard'),
     ('Fabrica una lancha eléctrica', 'Craft an electric boat'), 'voltaje:lancha_electrica'),
    ('cinturon_herramientas', 'root', 'voltaje:cinturon_herramientas', 'task', ('Siempre la buena', 'Right Tool for the Job'),
     ('Fabrica un cinturón de herramientas', 'Craft a tool belt'), 'voltaje:cinturon_herramientas'),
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
    'block.voltaje.ventilador_electrico': ('Ventilador eléctrico', 'Electric Fan'),
    'block.voltaje.prensa_electrica': ('Prensa eléctrica', 'Electric Press'),
    'block.voltaje.mezcladora_electrica': ('Mezcladora eléctrica', 'Electric Mixer'),
    'block.voltaje.rompedor_bloques': ('Rompedor de bloques', 'Block Breaker'),
    'block.voltaje.colocador_bloques': ('Colocador de bloques', 'Block Placer'),
    'block.voltaje.papelera_electrica': ('Papelera eléctrica', 'Electric Trash Can'),
    'block.voltaje.trampolin': ('Trampolín eléctrico', 'Electric Trampoline'),
    'block.voltaje.pista_aceleracion': ('Pista de aceleración', 'Speed Track'),
    'block.voltaje.pantalla_led': ('Pantalla LED', 'LED Screen'),
    'block.voltaje.foco': ('Foco', 'Spotlight'),
    'item.voltaje.pechera_electrica': ('Pechera eléctrica', 'Electric Chestplate'),
    'item.voltaje.modulo_fundidor': ('Módulo fundidor', 'Smelter Module'),
    'item.voltaje.modulo_selector': ('Módulo selector', 'Selector Module'),
    'item.voltaje.configurador': ('Configurador', 'Configurator'),
    'item.voltaje.cinturon_herramientas': ('Cinturón de herramientas', 'Tool Belt'),
    'item.voltaje.modulo_visor': ('Módulo visor', 'Visor Module'),
    'item.voltaje.modulo_doble_salto': ('Módulo de doble salto', 'Double Jump Module'),
    'item.voltaje.escaner': ('Escáner de exploración', 'Exploration Scanner'),
    'item.voltaje.lancha_electrica': ('Lancha eléctrica', 'Electric Boat'),
    'entity.voltaje.lancha': ('Lancha eléctrica', 'Electric Boat'),
}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'ventilador_electrico': ('Washing, smoking and smelting with the Electric Fan', [
        'The Electric Fan does the same as the Create fan, but with energy and inside the machine',
        'Put a block next to it: water to wash, fire to smoke, lava to smelt or soul fire to haunt',
        'Its screen shows what it is doing. It treats one item per second using 20 FE/t',
        'The treated items go to the chest next to it']),
    'prensa_electrica': ('Plates without rotation with the Electric Press', [
        'The Electric Press does the recipes of the Create Mechanical Press: ingots into plates and much more',
        'It needs no rotation or belt: put the ingots in its screen or pipe them in with a tube',
        'It presses one item per second using 20 FE/t. The plates go to the chest next to it']),
    'mezcladora_electrica': ('Mixing without a basin with the Electric Mixer', [
        'The Electric Mixer does the Create mixer recipes that give items: brass, dough, Create concrete...',
        'If the recipe needs a fluid, it takes it from a water source next to it or you can pipe it in',
        'It needs no burner: heated recipes use twice the energy and superheated ones four times',
        'It uses 20 FE/t as a base. The mixed items go to the chest next to it']),
    'rompedor_bloques': ('Mining hands-free with the Block Breaker', [
        'The Block Breaker breaks the block in front of it, towards where you were looking when you placed it',
        'It needs a tool in its screen: it breaks with it and wears it down. Fortune or Silk Touch are used too',
        'What it breaks goes to the chest next to it. Next to a cobblestone generator it makes an endless quarry',
        'It uses 100 FE per block. Redstone stops it']),
    'colocador_bloques': ('Building hands-free with the Block Placer', [
        'The Block Placer places the blocks from its screen in the space in front of it',
        'If the space is taken it waits. Together with a Block Breaker you can build farms and block machines',
        'It uses 50 FE per block. Redstone stops it']),
    'papelera_electrica': ('Goodbye trash with the Electric Trash Can', [
        'The Electric Trash Can destroys everything that reaches it through tubes, hoppers or belts',
        'Put an item or a Create filter in its slot so it only destroys that. Empty, it destroys everything',
        'It uses 1 FE per item. Without energy it accepts nothing']),
    'trampolin': ('Jumping very high with the Electric Trampoline', [
        'The Electric Trampoline launches you up when you land on it, and it never hurts you',
        'Right-click changes the height: about 5, 9 or 15 blocks. The lights on its side show which one',
        'Sneaking you land without bouncing. It uses 100 FE per jump and shares energy with touching trampolines']),
    'pista_aceleracion': ('Going faster with the Speed Track', [
        'The Speed Track pushes forward everything that goes over it: you, mobs, items and vehicles',
        'It pushes towards where you were looking when you placed it. Sneaking, it does not push you',
        'Touching tracks pass energy along: one cable charges the whole track. Each tile uses 50 FE per push']),
    'pantalla_led': ('Glowing signs with the LED Screen', [
        'The LED Screen shows any text you want. Right-click to write it and choose the colour',
        'Several screens together facing the same way make a big one, and the text fills all of it',
        'If the text does not fit it scrolls. In the edit screen you choose whether it moves and how fast. A dye changes the colour']),
    'foco': ('Lighting far away with the Spotlight', [
        'The Spotlight throws a beam of light out of the face you place it on. Turn it with the wrench',
        'It lights up where the beam ends, up to 24 blocks away, even far from any torch',
        'A dye changes the colour of the light. It uses 5 FE/t and redstone turns it off']),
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

"""Datos de Voltaje: Cromo: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de CromoPonderScenes.java para
que sean iguales).   python3 herramientas/datos_cromo.py
"""
import json
import os
import re

MOD = 'voltaje_cromo'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'cromo', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'cromo')
os.makedirs(LANG, exist_ok=True)


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def etiqueta(ruta, *valores):
    escribir(ruta, {'values': list(valores)})


def P(n):
    return f'{MOD}:{n}'


def I(v):
    return {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


def R(n):
    return n if ':' in n else P(n)


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()},
                               'result': {'id': R(nombre), 'count': n}})


IMPLANTES = ('ojo_nocturno', 'ojo_tactico', 'branquias', 'segundo_corazon', 'digestor', 'nanobots', 'piel_blindada', 'camuflaje', 'columna_bateria', 'piernas_resorte', 'piernas_titanio')
CIR, BOB, ACE, BAT, DIA = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:bateria_portatil', 'minecraft:diamond'
PL, CH, CP = 'placa_cromo', 'chasis_implante', 'chip_neural'
CC = {'C': CH, 'X': CP}

receta('lingote_cromo', {'type': 'create:mixing', 'heat_requirement': 'heated', 'ingredients': [I(ACE), I(ACE), I('minecraft:quartz')], 'results': [{'id': P('lingote_cromo'), 'count': 2}]})
receta('placa_cromo', {'type': 'create:pressing', 'ingredients': [I('#c:ingots/chromium')], 'results': [{'id': P('placa_cromo')}]})
forma('bloque_cromo', ['LLL', 'LLL', 'LLL'], {'L': '#c:ingots/chromium'}, 'building')
receta('lingote_cromo_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_cromo')], 'result': {'id': P('lingote_cromo'), 'count': 9}})
forma(CH, [' P ', 'PBP', ' P '], {'P': PL, 'B': BOB})
forma(CP, ['OXO', 'RAR', 'OXO'], {'O': '#c:nuggets/gold', 'X': CIR, 'R': 'minecraft:redstone', 'A': 'minecraft:amethyst_shard'}, n=2)
forma('sillon_operaciones', ['LPB', 'WWA', 'PXP'], {'L': 'minecraft:redstone_lamp', 'P': PL, 'B': 'create:mechanical_arm', 'W': 'minecraft:black_wool', 'A': ACE, 'X': CIR}, 'redstone')
forma('inyector', ['P  ', 'GBG', ' N '], {'P': PL, 'G': 'minecraft:glass', 'B': BAT, 'N': 'minecraft:iron_nugget'}, 'equipment')
forma('ojo_nocturno', [' V ', 'GCG', ' X '], {'V': 'minecraft:golden_carrot', 'G': 'minecraft:glass', **CC}, 'equipment')
forma('ojo_tactico', [' S ', 'ECE', ' X '], {'S': 'minecraft:spyglass', 'E': 'minecraft:ender_eye', **CC}, 'equipment')
forma('branquias', ['BHB', 'KCK', ' X '], {'B': 'minecraft:glass_bottle', 'H': 'create:propeller', 'K': 'minecraft:kelp', **CC}, 'equipment')
forma('segundo_corazon', ['RMR', 'BCB', ' X '], {'R': 'minecraft:redstone_block', 'M': 'minecraft:golden_apple', 'B': BAT, **CC}, 'equipment')
forma('digestor', [' G ', 'MCM', ' X '], {'G': 'minecraft:golden_carrot', 'M': 'create:millstone', **CC}, 'equipment')
forma('nanobots', ['SIS', 'ICI', ' X '], {'S': 'minecraft:glistering_melon_slice', 'I': CIR, **CC}, 'equipment')
forma('piel_blindada', ['PDP', 'PCP', 'PXP'], {'P': PL, 'D': DIA, **CC}, 'equipment')
forma('camuflaje', ['AEA', 'GCG', 'AXA'], {'A': 'minecraft:amethyst_shard', 'E': 'minecraft:ender_pearl', 'G': 'minecraft:tinted_glass', **CC}, 'equipment')
forma('columna_bateria', ['BPB', 'BCB', 'PXP'], {'B': BAT, 'P': PL, **CC}, 'equipment')
forma('piernas_resorte', ['PCP', 'SXS', 'S S'], {'P': 'minecraft:piston', 'S': 'minecraft:slime_ball', **CC}, 'equipment')
forma('piernas_titanio', ['DJD', 'PCP', 'PXP'], {'D': DIA, 'J': 'piernas_resorte', 'P': PL, **CC}, 'equipment')
forma('firmware_raro', ['LIL', 'IXI', 'LIL'], {'L': 'minecraft:lapis_lazuli', 'I': CIR, 'X': CP})
forma('firmware_legendario', ['GDG', 'NFN', 'GDG'], {'G': 'minecraft:gold_ingot', 'D': DIA, 'N': 'minecraft:netherite_scrap', 'F': 'firmware_raro'})
for i in IMPLANTES:
    for de, a in (('comun', 'raro'), ('raro', 'legendario')):
        receta(f'{i}_{a}', {'type': 'minecraft:smithing_transform', 'template': I(f'firmware_{a}'),
                            'base': {'type': 'neoforge:components', 'items': P(i), 'components': {P('calidad'): de}}, 'addition': I(PL),
                            'result': {'id': P(i), 'count': 1, 'components': {P('calidad'): a}}})

# ------------------------------------------------------------ etiquetas y botín
etiqueta('minecraft/tags/block/mineable/pickaxe.json', P('sillon_operaciones'), P('bloque_cromo'))
etiqueta('minecraft/tags/block/needs_iron_tool.json', P('bloque_cromo'))
etiqueta('c/tags/item/ingots/chromium.json', P('lingote_cromo'))
etiqueta('c/tags/item/ingots.json', '#c:ingots/chromium')
etiqueta('c/tags/item/plates/chromium.json', P('placa_cromo'))
etiqueta('c/tags/item/plates.json', '#c:plates/chromium')
for t in ('item', 'block'):
    etiqueta(f'c/tags/{t}/storage_blocks/chromium.json', P('bloque_cromo'))
    etiqueta(f'c/tags/{t}/storage_blocks.json', '#c:storage_blocks/chromium')
etiqueta('voltaje/tags/item/no_replicable.json', *[P(i) for i in IMPLANTES], P('firmware_raro'), P('firmware_legendario'))
etiqueta('voltaje/tags/entity_type/no_atrapable.json', P('voluntario'))

suelta = lambda n, *cond: {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(n)}],
                                                                                                    'conditions': [{'condition': 'minecraft:survives_explosion'}, *cond]}]}
escribir(f'{MOD}/loot_table/blocks/bloque_cromo.json', suelta('bloque_cromo'))
escribir(f'{MOD}/loot_table/blocks/sillon_operaciones.json', suelta('sillon_operaciones', {'condition': 'minecraft:block_state_property', 'block': P('sillon_operaciones'), 'properties': {'parte': 'pies'}}))

# en los cofres de las ruinas, de vez en cuando
objeto = lambda n, peso, cuantos=None: {'type': 'minecraft:item', 'name': P(n), 'weight': peso, **({'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': cuantos[0], 'max': cuantos[1]}}]} if cuantos else {})}
escribir(f'{MOD}/loot_table/chests/ruinas.json', {'type': 'minecraft:chest', 'random_sequence': P('chests/ruinas'), 'pools': [
    {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.4}], 'entries': [
        objeto('chip_neural', 30, (1, 2)), objeto('placa_cromo', 30, (2, 5)), objeto('chasis_implante', 14), objeto('firmware_raro', 14), objeto('firmware_legendario', 3), objeto('inyector', 6),
        *[objeto(i, 1) for i in IMPLANTES]]}]})
RUINAS = [f'minecraft:chests/{n}' for n in ('simple_dungeon', 'abandoned_mineshaft', 'stronghold_corridor', 'stronghold_library', 'ancient_city', 'end_city_treasure', 'bastion_treasure', 'pillager_outpost', 'woodland_mansion',
                                            'trial_chambers/reward', 'ruined_portal')]
RUINAS += [f'voltaje:chests/{n}' for n in ('central_amarilla', 'central_roja', 'central_argos')] + [f'voltaje_espacio:chests/{n}' for n in ('base_lunar', 'colonia_marciana', 'estacion', 'pecio_minero')]
escribir(f'{MOD}/loot_modifiers/ruinas.json', {'type': 'neoforge:add_table', 'table': P('chests/ruinas'),
                                               'conditions': [{'condition': 'minecraft:any_of', 'terms': [{'condition': 'neoforge:loot_table_id', 'loot_table_id': r} for r in RUINAS]}]})
escribir('neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': [P('ruinas')]})

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'ojo_tactico', 'task', ('Voltaje: Cromo', 'Voltaje: Chrome'), ('La carne es débil', 'The flesh is weak'), {'trigger': 'minecraft:tick'}),
    ('cromo', 'root', 'lingote_cromo', 'task', ('Brilla como un espejo', 'Shiny and Chrome'), ('Haz un lingote de cromo: acero y cuarzo en una mezcladora con calor', 'Make a chrome ingot: steel and quartz in a heated mixer'), TENER('lingote_cromo')),
    ('sillon', 'cromo', 'sillon_operaciones', 'task', ('Siéntese, por favor', 'Please Take a Seat'), ('Fabrica un Sillón de operaciones', 'Craft an Operating Chair'), TENER('sillon_operaciones')),
    ('primer_implante', 'sillon', 'chasis_implante', 'goal', ('Ya no hay vuelta atrás', 'No Going Back'), ('Ponte tu primer implante', 'Install your first implant'), JUEGO),
    ('ojos_nuevos', 'primer_implante', 'ojo_nocturno', 'task', ('Unos ojos nuevos', 'New Pair of Eyes'), ('Lleva un ojo nocturno y otro táctico a la vez', 'Wear a night eye and a tactical eye at once'), JUEGO),
    ('firmware', 'primer_implante', 'firmware_raro', 'task', ('Actualización disponible', 'Update Available'), ('Consigue un Firmware raro', 'Get a Rare Firmware'), TENER('firmware_raro')),
    ('legendario', 'firmware', 'firmware_legendario', 'goal', ('Cromo de leyenda', 'Legendary Chrome'), ('Ponte un implante legendario', 'Install a legendary implant'), JUEGO),
    ('todo_cromo', 'legendario', 'bloque_cromo', 'challenge', ('Más máquina que persona', 'More Machine Than Human'), ('Llena de cromo todas las partes de tu cuerpo', 'Fill every part of your body with chrome'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False},
         'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/chapa_negra.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
for k, v in {
    'itemGroup.voltaje_cromo': ('Voltaje: Cromo', 'Voltaje: Chrome'),
    'block.sillon_operaciones': ('Sillón de operaciones', 'Operating Chair'), 'block.bloque_cromo': ('Bloque de cromo', 'Chrome Block'),
    'item.ojo_nocturno': ('Ojo nocturno', 'Night Eye'), 'item.ojo_tactico': ('Ojo táctico', 'Tactical Eye'), 'item.branquias': ('Pulmones sintéticos', 'Synthetic Lungs'),
    'item.segundo_corazon': ('Segundo corazón', 'Second Heart'), 'item.digestor': ('Digestor automático', 'Auto Digester'), 'item.nanobots': ('Nanobots', 'Nanobots'),
    'item.piel_blindada': ('Piel blindada', 'Armored Skin'), 'item.camuflaje': ('Camuflaje óptico', 'Optical Camouflage'), 'item.columna_bateria': ('Columna de baterías', 'Battery Spine'),
    'item.piernas_resorte': ('Piernas de resorte', 'Spring Legs'), 'item.piernas_titanio': ('Piernas de titanio', 'Titanium Legs'), 'item.inyector': ('Inyector de energía', 'Energy Injector'),
    'item.lingote_cromo': ('Lingote de cromo', 'Chrome Ingot'), 'item.placa_cromo': ('Placa de cromo', 'Chrome Plate'), 'item.chasis_implante': ('Chasis de implante', 'Implant Chassis'),
    'item.chip_neural': ('Chip neural', 'Neural Chip'), 'item.firmware_raro': ('Firmware raro', 'Rare Firmware'), 'item.firmware_legendario': ('Firmware legendario', 'Legendary Firmware'),
    'entity.asiento_sillon': ('Sillón de operaciones', 'Operating Chair'), 'entity.voluntario': ('Voluntario', 'Volunteer'),
    'key.categories.voltaje_cromo': ('Voltaje: Cromo', 'Voltaje: Chrome'), 'key.voltaje_cromo.panel': ('Ver tu cuerpo', 'Open body panel'), 'key.voltaje_cromo.zoom': ('Zoom del ojo táctico', 'Tactical eye zoom'),
    'key.voltaje_cromo.camuflaje': ('Camuflaje óptico', 'Optical camouflage'),
    'tag.item.c.ingots.chromium': ('Lingotes de cromo', 'Chrome Ingots'), 'tag.item.c.plates.chromium': ('Placas de cromo', 'Chrome Plates'), 'tag.item.c.storage_blocks.chromium': ('Bloques de cromo', 'Chrome Blocks'),
    'subtitles.voltaje_cromo.operacion': ('Brazos robot operan', 'Robot arms operate'), 'subtitles.voltaje_cromo.implante_encender': ('Implante se enciende', 'Implant turns on'),
    'subtitles.voltaje_cromo.implante_apagar': ('Implante se apaga', 'Implant turns off'), 'subtitles.voltaje_cromo.arranque': ('Cromo arranca', 'Chrome boots up'),
    'subtitles.voltaje_cromo.camuflaje': ('Alguien se desvanece', 'Someone fades away'), 'subtitles.voltaje_cromo.camuflaje_fin': ('Alguien reaparece', 'Someone reappears'),
    'subtitles.voltaje_cromo.supersalto': ('Supersalto', 'Super jump'), 'subtitles.voltaje_cromo.caida_titanio': ('Piernas de titanio aterrizan', 'Titanium legs land'),
    'subtitles.voltaje_cromo.segundo_corazon': ('Segundo corazón arranca', 'Second heart kicks in'), 'subtitles.voltaje_cromo.golpe_placa': ('Piel blindada para un golpe', 'Armored skin blocks a hit'),
    'subtitles.voltaje_cromo.zoom': ('Ojo enfoca', 'Eye focuses'), 'subtitles.voltaje_cromo.digestor': ('Digestor tritura', 'Digester grinds'), 'subtitles.voltaje_cromo.inyector': ('Inyector descarga', 'Injector discharges'),
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'sillon_operaciones': ('Getting chromed in the Operating Chair', [
        'The Operating Chair takes two blocks: the feet go where you click, and the head goes behind',
        'It needs energy: 10,000 FE per operation. Cables connect to either of the two blocks',
        'Right-click it to lie down. The screen with the ten parts of your body opens',
        'Choose a part and the implant you want from your inventory. The robot arms do the rest',
        'The implant shows on your body: silver if common, blue if rare and gold if legendary',
        'To remove it or swap it, do the same: the old one goes back to your inventory',
        "And while you are lying down, the chair fills your body's battery"]),
    'vivir_con_cromo': ('Living with chrome', [
        "Implants run on your body's battery. It holds 25,000 FE, and a lot more with the Battery Spine",
        'It recharges in the chair, next to a Charging Post, or anywhere with an Energy Injector',
        'Press K to see your body and its battery, and to turn off what you are not using',
        'With a Tactical Eye, hold Z: you see up close, and enemies and chests through walls',
        'Implants do not take up your armor slots: you can wear both',
        'With the Optical Camouflage, press V: you vanish for a few seconds and monsters lose sight of you']),
    'piernas_titanio': ('Jumping and running with Titanium Legs', [
        'Sneak for a second to charge the legs, and jump',
        'You go up to 20 blocks high, depending on the quality',
        'Landing does not hurt: the legs absorb it with energy, and if you fall from very high you push away whoever is near',
        'Run along a wall and you will climb onto it. Jump to push off, and look up to climb',
        'Spring Legs are simpler: you always jump one to three blocks higher']),
    'calidades': ('Rare and legendary implants', [
        'All implants are crafted common. There are three qualities, and each one improves their numbers',
        'At a smithing table, combine a Rare Firmware, the implant and a chrome plate: out comes the rare implant',
        'With a Legendary Firmware and the rare implant, you get the legendary one: the best of all',
        'Hover over an implant to see what it does at its quality']),
}
java = open(os.path.join(JAVA, 'ponder', 'CromoPonderScenes.java'), encoding='utf-8').read()
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = [a or b for a, b in re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"|\.text\("((?:[^"\\]|\\.)*)"\)', cuerpo)]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = par

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

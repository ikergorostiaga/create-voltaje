"""Datos de la v0.15.0: botín, etiquetas, recetas, mena de uranio, logros y traducciones (con los textos de Ponder).
    python3 herramientas/datos_v15.py
(al importar datos_v12 se vuelven a escribir los datos de la v0.10 y la v0.12: no cambian)
"""
import json, os
from datos_v12 import escribir, anadir_tag, bloque_simple, I, LANG, forma, sin_forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa

BLOQUES = ['bloque_residuos', 'reactor_fision', 'carcasa_fision', 'cristal_fision', 'barra_combustible', 'barra_control',
           'plataforma_lanzamiento', 'suelo_plataforma', 'antena_satelite', 'poste_carga', 'impresora_3d', 'superordenador',
           'controlador_logico']
MINERALES = ['mineral_uranio', 'mineral_uranio_profundo']


def bloque_mineral(n, crudo):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{
        'type': 'minecraft:alternatives', 'children': [
            {'type': 'minecraft:item', 'name': f'voltaje:{n}',
             'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {
                 'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]},
            {'type': 'minecraft:item', 'name': crudo,
             'functions': [{'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'},
                           {'function': 'minecraft:explosion_decay'}]}]}]}],
        'random_sequence': f'voltaje:blocks/{n}'}


for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
for n in MINERALES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_mineral(n, 'voltaje:uranio_crudo'))

# ------------------------------------------------------------ etiquetas
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES + MINERALES])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', [f'voltaje:{n}' for n in MINERALES + ['reactor_fision', 'carcasa_fision']])
for tipo in ('block', 'item'):
    anadir_tag(f'c/tags/{tipo}/ores/uranio.json', [f'voltaje:{n}' for n in MINERALES])
    anadir_tag(f'c/tags/{tipo}/ores.json', ['#c:ores/uranio'])
    anadir_tag(f'c/tags/{tipo}/ores_in_ground/stone.json', ['voltaje:mineral_uranio'])
    anadir_tag(f'c/tags/{tipo}/ores_in_ground/deepslate.json', ['voltaje:mineral_uranio_profundo'])
anadir_tag('c/tags/item/raw_materials/uranio.json', ['voltaje:uranio_crudo'])
anadir_tag('c/tags/item/raw_materials.json', ['#c:raw_materials/uranio'])
anadir_tag('c/tags/item/ingots/uranio.json', ['voltaje:lingote_uranio'])
anadir_tag('c/tags/item/ingots.json', ['#c:ingots/uranio'])
anadir_tag('minecraft/tags/item/head_armor.json', ['voltaje:traje_casco'])
anadir_tag('minecraft/tags/item/chest_armor.json', ['voltaje:traje_pecho'])
anadir_tag('minecraft/tags/item/leg_armor.json', ['voltaje:traje_pantalones'])
anadir_tag('minecraft/tags/item/foot_armor.json', ['voltaje:traje_botas'])

# ------------------------------------------------------------ uranio: hornos y trituradora
for tipo, t in (('smelting', 200), ('blasting', 100)):
    for nom, ing in (('uranio_crudo', 'voltaje:uranio_crudo'), ('mineral_uranio', '#c:ores/uranio')):
        escribir(f'voltaje/recipe/lingote_uranio_{tipo}_{nom}.json', {
            'type': f'minecraft:{tipo}', 'category': 'misc', 'cookingtime': t, 'experience': 1.0,
            'ingredient': I(ing), 'result': {'id': 'voltaje:lingote_uranio'}})
escribir('voltaje/recipe/uranio_crudo_triturado.json', {
    'type': 'create:crushing', 'ingredients': [{'tag': 'c:ores/uranio'}], 'processing_time': 300,
    'results': [{'id': 'voltaje:uranio_crudo'}, {'chance': 0.75, 'id': 'voltaje:uranio_crudo'},
                {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': 'minecraft:cobblestone'}]})

# ------------------------------------------------------------ recetas
U, PLA = 'voltaje:lingote_uranio', 'voltaje:plastico'
forma('reactor_fision', ['ACA', 'UXU', 'ACA'], {'A': ACE, 'C': CIR, 'U': U, 'X': 'create:precision_mechanism'})
forma('carcasa_fision', ['AOA', 'O O', 'AOA'], {'A': ACE, 'O': 'minecraft:obsidian'}, 'building', n=8)
forma('cristal_fision', [' A ', 'AGA', ' A '], {'A': ACE, 'G': 'minecraft:green_stained_glass'}, 'building', n=4)
forma('barra_combustible', ['SUS', 'SUS', 'SUS'], {'S': HIE, 'U': U})
forma('barra_control', ['S', 'C', 'S'], {'S': ACE, 'C': 'minecraft:coal_block'})
forma('bloque_residuos', ['RRR', 'RRR', 'RRR'], {'R': 'voltaje:residuo_nuclear'}, 'building')
sin_forma('residuo_nuclear', ['voltaje:bloque_residuos'], n=9, archivo='residuo_nuclear_desde_bloque')
forma('contador_geiger', [' T ', 'SXS', 'SRS'], {'T': 'create:electron_tube', 'S': HIE, 'X': CIR, 'R': 'minecraft:redstone'}, 'equipment')
forma('traje_casco', ['YYY', 'YGY'], {'Y': 'minecraft:yellow_wool', 'G': 'minecraft:glass_pane'}, 'equipment')
forma('traje_pecho', ['Y Y', 'YLY', 'YYY'], {'Y': 'minecraft:yellow_wool', 'L': 'minecraft:leather'}, 'equipment')
forma('traje_pantalones', ['YYY', 'Y Y', 'Y Y'], {'Y': 'minecraft:yellow_wool'}, 'equipment')
forma('traje_botas', ['Y Y', 'L L'], {'Y': 'minecraft:yellow_wool', 'L': 'minecraft:leather'}, 'equipment')
forma('cohete', [' A ', 'ATA', 'AXA'], {'A': ACE, 'T': 'create:fluid_tank', 'X': CIR}, 'misc')
forma('satelite', ['PAP', 'AXA', 'PAP'], {'P': 'voltaje:panel_solar_avanzado', 'A': ACE, 'X': CIR}, 'misc')
forma('plataforma_lanzamiento', ['SXS', 'ATA', 'SSS'], {'S': 'minecraft:smooth_stone', 'X': CIR, 'A': ACE, 'T': 'create:fluid_tank'})
forma('suelo_plataforma', ['SAS', 'A A', 'SAS'], {'S': 'minecraft:smooth_stone', 'A': ACE}, 'building', n=8)
forma('antena_satelite', ['HHH', ' A ', 'HXH'], {'H': HIE, 'A': ACE, 'X': CIR})
forma('coche_electrico', [' G ', 'APA', 'WBW'], {'G': 'minecraft:glass_pane', 'A': ACE, 'P': 'voltaje:patinete_electrico',
                                                'W': 'create:belt_connector', 'B': 'voltaje:bateria_litio'}, 'misc')
forma('poste_carga', ['SCS', 'SXS', 'SBS'], {'S': HIE, 'C': CAB, 'X': CIR, 'B': 'voltaje:cargador'})
forma('impresora_3d', ['SFS', 'PXP', 'SDS'], {'S': HIE, 'F': 'create:spout', 'P': PLA, 'X': CIR, 'D': 'create:depot'})
forma('superordenador', ['TXT', 'XDX', 'TXT'], {'T': 'create:electron_tube', 'X': CIR, 'D': 'minecraft:diamond_block'})
forma('controlador_logico', ['RCR', 'TXT', 'SSS'], {'R': 'minecraft:redstone', 'C': 'minecraft:comparator',
                                                   'T': 'minecraft:redstone_torch', 'X': CIR, 'S': HIE})
forma('varita_construccion', ['  D', ' B ', 'A  '], {'D': 'minecraft:diamond', 'B': 'voltaje:bateria_portatil', 'A': ACE}, 'equipment')
forma('canon_riel', ['BBB', 'ALX', 'A  '], {'B': BOB, 'A': ACE, 'L': 'voltaje:lanzarrayos', 'X': CIR}, 'equipment')

# ------------------------------------------------------------ mena de uranio (más rara y más honda que el litio)
escribir('voltaje/worldgen/configured_feature/mineral_uranio.json', {'type': 'minecraft:ore', 'config': {
    'size': 6, 'discard_chance_on_air_exposure': 0.3, 'targets': [
        {'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:stone_ore_replaceables'},
         'state': {'Name': 'voltaje:mineral_uranio'}},
        {'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:deepslate_ore_replaceables'},
         'state': {'Name': 'voltaje:mineral_uranio_profundo'}}]}})
escribir('voltaje/worldgen/placed_feature/mineral_uranio.json', {'feature': 'voltaje:mineral_uranio', 'placement': [
    {'type': 'minecraft:count', 'count': 4}, {'type': 'minecraft:in_square'},
    {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:trapezoid', 'min_inclusive': {'absolute': -64},
                                                   'max_inclusive': {'absolute': 24}}},
    {'type': 'minecraft:biome'}]})
escribir('voltaje/neoforge/biome_modifier/mineral_uranio.json', {
    'type': 'neoforge:add_features', 'biomes': '#minecraft:is_overworld', 'features': 'voltaje:mineral_uranio',
    'step': 'underground_ores'})

# ------------------------------------------------------------ logros
# (id, padre, icono, marco, título, descripción, criterio) — criterio None = se da desde el código (Logros.dar)
LOGROS = [
    ('uranio', 'litio', 'voltaje:uranio_crudo', 'task', ('¿Eso brilla?', 'Is That Glowing?'),
     ('Encuentra uranio en las profundidades', 'Find uranium deep underground'), 'voltaje:uranio_crudo'),
    ('geiger', 'uranio', 'voltaje:contador_geiger', 'task', ('Cric, cric, cric', 'Click, Click, Click'),
     ('Fabrica un contador Geiger', 'Craft a Geiger counter'), 'voltaje:contador_geiger'),
    ('traje', 'geiger', 'voltaje:traje_pecho', 'task', ('Amarillo seguridad', 'Safety Yellow'),
     ('Fabrica un traje antirradiación', 'Craft a hazmat suit'), 'voltaje:traje_pecho'),
    ('reactor_fision', 'uranio', 'voltaje:reactor_fision', 'goal', ('Energía nuclear', 'Going Nuclear'),
     ('Fabrica el controlador de un reactor de fisión', 'Craft a fission reactor controller'), 'voltaje:reactor_fision'),
    ('fusion_nucleo', 'reactor_fision', 'voltaje:bloque_residuos', 'challenge', ('¡Fusión del núcleo!', 'Meltdown!'),
     ('Deja que un reactor de fisión se caliente hasta explotar', 'Let a fission reactor overheat until it blows up'), None),
    ('cohete', 'petroleo', 'voltaje:cohete', 'goal', ('Houston, tenemos un cohete', 'Houston, We Have a Rocket'),
     ('Fabrica un cohete', 'Craft a rocket'), 'voltaje:cohete'),
    ('satelite', 'cohete', 'voltaje:satelite', 'challenge', ('En órbita', 'In Orbit'),
     ('Pon un satélite solar en órbita', 'Put a solar satellite into orbit'), None),
    ('coche', 'patinete', 'voltaje:coche_electrico', 'goal', ('Cero emisiones', 'Zero Emissions'),
     ('Fabrica un coche eléctrico', 'Craft an electric car'), 'voltaje:coche_electrico'),
    ('impresora', 'plastico', 'voltaje:impresora_3d', 'task', ('Imprímeme una rueda dentada', 'Print Me a Cog'),
     ('Fabrica una impresora 3D', 'Craft a 3D printer'), 'voltaje:impresora_3d'),
    ('superordenador', 'root', 'voltaje:superordenador', 'goal', ('Minar sin pico', 'Mining Without a Pickaxe'),
     ('Fabrica un superordenador minero', 'Craft a mining supercomputer'), 'voltaje:superordenador'),
    ('varita', 'root', 'voltaje:varita_construccion', 'task', ('Arquitecto exprés', 'Express Architect'),
     ('Fabrica una varita de construcción', 'Craft a building wand'), 'voltaje:varita_construccion'),
    ('railgun', 'torreta', 'voltaje:canon_riel', 'goal', ('Atraviesabichos', 'Mob Skewer'),
     ('Fabrica un cañón de riel', 'Craft a railgun'), 'voltaje:canon_riel'),
    ('logica', 'root', 'voltaje:controlador_logico', 'task', ('Si esto, entonces aquello', 'If This, Then That'),
     ('Fabrica un controlador lógico', 'Craft a logic controller'), 'voltaje:controlador_logico'),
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
                     'show_toast': True, 'announce_to_chat': True, 'hidden': lid == 'fusion_nucleo'},
         'criteria': crit, 'requirements': req}
    escribir(f'voltaje/advancement/{lid}.json', d)

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.mineral_uranio': ('Mineral de uranio', 'Uranium Ore'),
    'block.voltaje.mineral_uranio_profundo': ('Mineral de uranio de pizarra profunda', 'Deepslate Uranium Ore'),
    'block.voltaje.bloque_residuos': ('Bloque de residuos nucleares', 'Block of Nuclear Waste'),
    'block.voltaje.reactor_fision': ('Controlador del reactor de fisión', 'Fission Reactor Controller'),
    'block.voltaje.carcasa_fision': ('Carcasa del reactor de fisión', 'Fission Reactor Casing'),
    'block.voltaje.cristal_fision': ('Cristal plomado', 'Leaded Reactor Glass'),
    'block.voltaje.barra_combustible': ('Barra de combustible', 'Fuel Rod'),
    'block.voltaje.barra_control': ('Barra de control', 'Control Rod'),
    'block.voltaje.plataforma_lanzamiento': ('Plataforma de lanzamiento', 'Launch Pad'),
    'block.voltaje.suelo_plataforma': ('Suelo de plataforma', 'Launch Pad Floor'),
    'block.voltaje.antena_satelite': ('Antena de satélite', 'Satellite Dish'),
    'block.voltaje.poste_carga': ('Poste de carga', 'Charging Station'),
    'block.voltaje.impresora_3d': ('Impresora 3D', '3D Printer'),
    'block.voltaje.superordenador': ('Superordenador minero', 'Mining Supercomputer'),
    'block.voltaje.controlador_logico': ('Controlador lógico', 'Logic Controller'),
    'item.voltaje.uranio_crudo': ('Uranio en bruto', 'Raw Uranium'),
    'item.voltaje.lingote_uranio': ('Lingote de uranio', 'Uranium Ingot'),
    'item.voltaje.residuo_nuclear': ('Residuo nuclear', 'Nuclear Waste'),
    'item.voltaje.contador_geiger': ('Contador Geiger', 'Geiger Counter'),
    'item.voltaje.traje_casco': ('Casco antirradiación', 'Hazmat Helmet'),
    'item.voltaje.traje_pecho': ('Traje antirradiación', 'Hazmat Suit'),
    'item.voltaje.traje_pantalones': ('Pantalones antirradiación', 'Hazmat Trousers'),
    'item.voltaje.traje_botas': ('Botas antirradiación', 'Hazmat Boots'),
    'item.voltaje.cohete': ('Cohete', 'Rocket'),
    'item.voltaje.satelite': ('Satélite solar', 'Solar Satellite'),
    'item.voltaje.coche_electrico': ('Coche eléctrico', 'Electric Car'),
    'item.voltaje.varita_construccion': ('Varita de construcción', 'Building Wand'),
    'item.voltaje.canon_riel': ('Cañón de riel', 'Railgun'),
    'entity.voltaje.coche': ('Coche eléctrico', 'Electric Car'),
}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

PONDER = {
    'reactor_fision': (
        ('Energía nuclear: el Reactor de fisión', 'Nuclear power: the Fission Reactor'),
        [('El Reactor de fisión es una caja hueca de 3x3x3 hasta 7x7x7 hecha de Carcasa del reactor de fisión y Cristal plomado',
          'The Fission Reactor is a hollow box from 3x3x3 up to 7x7x7 made of Fission Reactor Casing and Leaded Reactor Glass'),
         ('El Controlador va en una de las paredes, mirando hacia fuera. Dentro van las Barras de combustible y las Barras de control',
          'The Controller goes in one of the walls, facing out. Fuel Rods and Control Rods go inside'),
         ('Mete lingotes de uranio con clic derecho en el controlador, o con tolvas y tubos por la carcasa',
          'Put in uranium ingots by right-clicking the controller, or with hoppers and tubes through the casing'),
         ('Cada Barra de combustible da 300 FE/t, y un 50 % más por cada barra pegada a ella. Pero también calienta el reactor',
          'Each Fuel Rod gives 300 FE/t, plus 50% for every rod touching it. But it also heats the reactor up'),
         ('Hay que enfriarlo con agua por tuberías a la carcasa (o con cubos en el controlador). Si pasa de 1000 °C se funde, explota y deja residuos',
          'It must be cooled with water piped into the casing (or buckets on the controller). Above 1000 °C it melts down, explodes and leaves waste'),
         ('Con redstone en el controlador bajan las Barras de control y frenan la reacción (15 = parado). Cada una frena 4 barras',
          'Redstone on the controller lowers the Control Rods and slows the reaction (15 = stopped). Each one slows 4 rods'),
         ('Cada lingote gastado deja un Residuo nuclear que se saca por la carcasa. Cuidado: es radiactivo',
          'Each spent ingot leaves Nuclear Waste that comes out through the casing. Careful: it is radioactive')]),
    'radiacion': (
        ('La radiación, el Contador Geiger y el traje', 'Radiation, the Geiger Counter and the suit'),
        [('El uranio, las barras encendidas y los residuos son radiactivos: estar cerca o llevarlos encima hace daño',
          'Uranium, running rods and waste are radioactive: being close or carrying them hurts you'),
         ('Con el Contador Geiger en la mano oyes los clics: cuanto más rápido, más radiación. Clic derecho dice el nivel',
          'Holding the Geiger Counter you hear the clicks: the faster, the more radiation. Right-click tells the level'),
         ('Cada pieza del Traje antirradiación quita una cuarta parte. Con el traje entero no te pasa nada',
          'Each piece of the Hazmat Suit removes a quarter of it. With the full suit you are safe')]),
    'plataforma_lanzamiento': (
        ('Al espacio: el cohete y el satélite', 'To space: the rocket and the satellite'),
        [('La Plataforma de lanzamiento va en el centro de 8 bloques de Suelo de plataforma. Al montarse, se ve como una sola pieza',
          'The Launch Pad goes in the middle of 8 Launch Pad Floor blocks. Once built, it looks like a single piece'),
         ('Clic derecho con un Cohete para ponerlo encima, y luego con un Satélite solar para cargarlo',
          'Right-click with a Rocket to put it on top, then with a Solar Satellite to load it'),
         ('El cohete necesita 4.000 mB de gasolina, que entra por tuberías a cualquier bloque de la plataforma',
          'The rocket needs 4,000 mB of gasoline, which goes in through pipes on any block of the pad'),
         ('Con todo listo, clic derecho con la mano vacía o una señal de redstone empiezan la cuenta atrás de 10 segundos',
          'When everything is ready, right-click with an empty hand or a redstone signal starts the 10 second countdown'),
         ('El satélite se queda en órbita y manda 1.500 FE/t, de día y de noche, a una Antena de satélite que vea el cielo',
          'The satellite stays in orbit and beams 1,500 FE/t, day and night, to a Satellite Dish that can see the sky'),
         ('Cada satélite da energía a una antena. Para tener más antenas, lanza más satélites',
          'Each satellite powers one dish. To have more dishes, launch more satellites')]),
    'coche': (
        ('El Coche eléctrico y el Poste de carga', 'The Electric Car and the Charging Station'),
        [('Pon el Coche eléctrico en el suelo con clic derecho. Caben dos personas: la primera que sube conduce',
          'Place the Electric Car on the ground with right-click. Two people fit: the first one to get in drives'),
         ('Se conduce con W y S y se gira con A y D. De noche enciende los faros solo',
          'Drive with W and S and steer with A and D. At night it turns its headlights on by itself'),
         ('Agachado + clic derecho abre el maletero. Si le pegas sin nadie dentro, lo recoges con todo lo que lleve',
          'Sneak + right-click opens the trunk. Hitting it with nobody inside picks it up with everything it carries'),
         ('Para cargarlo, aparca a menos de 3 bloques de un Poste de carga con energía. También carga patinetes',
          'To charge it, park within 3 blocks of a powered Charging Station. It charges scooters too')]),
    'impresora_3d': (
        ('Fabricar piezas de Create con la Impresora 3D', 'Making Create parts with the 3D Printer'),
        [('La Impresora 3D hace piezas de Create con Plástico y energía', 'The 3D Printer makes Create parts out of Plastic and energy'),
         ('En su pantalla, con los botones < y > eliges qué pieza imprimir: ruedas dentadas, ejes, tubos, mecanismos...',
          'On its screen, the < and > buttons choose which part to print: cogwheels, shafts, pipes, mechanisms...'),
         ('Cada pieza gasta su plástico y 60 FE/t mientras se imprime. Lo que sale se puede sacar con tolvas o tubos',
          'Each part uses its plastic and 60 FE/t while printing. The result can be pulled out with hoppers or tubes')]),
    'superordenador': (
        ('Minar esmeraldas con el Superordenador', 'Mining emeralds with the Supercomputer'),
        [('El Superordenador minero gasta muchísima energía: 4.000 FE/t', 'The Mining Supercomputer uses loads of energy: 4,000 FE/t'),
         ('Cada 2.000.000 FE que gasta sale una esmeralda. Las mejoras de velocidad lo hacen ir más rápido',
          'Every 2,000,000 FE it spends gives an emerald. Speed upgrades make it go faster')]),
    'controlador_logico': (
        ('Automatizar con el Controlador lógico', 'Automating with the Logic Controller'),
        [('El Controlador lógico mira el bloque que tiene detrás: una batería, un cofre, un tanque...',
          'The Logic Controller looks at the block behind it: a battery, a chest, a tank...'),
         ('Clic derecho abre su pantalla: hasta 4 reglas del tipo "si Energía < 20 %, da 15 de redstone"',
          'Right-click opens its screen: up to 4 rules like "if Energy < 20%, give 15 redstone"'),
         ('Puede medir la energía, lo lleno de objetos o de fluido, la redstone que le llega por detrás o si es de día',
          'It can measure energy, how full of items or fluid it is, the redstone coming from behind or whether it is day'),
         ('La señal sale por delante (la cara con el puerto rojo). Por ejemplo, para encender un generador cuando la batería se vacía',
          'The signal comes out of the front (the face with the red port). For example, to turn on a generator when the battery runs low')]),
}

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
    print('hecho')

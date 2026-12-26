"""Datos de la v0.23.0 (el laboratorio genético y la central nuclear abandonada): botín, etiquetas, recetas, logros y traducciones
(con los textos de Ponder, que se leen de VoltajePonderScenes.java para que sean iguales). python3 herramientas/datos_v23.py
"""
import json, os, re
from datos_v22 import escribir, anadir_tag, sin_forma, LANG, forma, CIR, BOB, HIE, LAT, ACE  # noqa

M = lambda s: ['minecraft:' + x for x in s.split()]
CENTRAL = 'hormigon_central hormigon_central_agrietado hormigon_franjas baldosa_central baldosa_central_rota plancha_oxidada rejilla_metal panel_control corio bidon_residuos valvula_refrigerante barrera_laser luz_emergencia consola_central'.split()
PUERTAS = ['puerta_tarjeta_amarilla', 'puerta_tarjeta_roja']
for b in ['laboratorio_genetico'] + CENTRAL:
    escribir(f'voltaje/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'voltaje:{b}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
for b in PUERTAS:
    escribir(f'voltaje/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'voltaje:{b}', 'conditions': [
        {'condition': 'minecraft:block_state_property', 'block': f'voltaje:{b}', 'properties': {'half': 'lower'}}]}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{b}' for b in ['laboratorio_genetico'] + CENTRAL + PUERTAS])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', ['voltaje:' + b for b in ('hormigon_central', 'hormigon_franjas', 'corio', 'consola_central')])


# ------------------------------------------------------------ el botín de la central
def cosa(n, a=1, b=1, peso=1, *mas):
    f = ([{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b} if a != b else a}] if (a, b) != (1, 1) else []) + list(mas)
    return {'type': 'minecraft:item', 'name': n if ':' in n else 'voltaje:' + n, 'weight': peso, **({'functions': f} if f else {})}


def tanda(a, b, *cosas, prob=None):
    return {'rolls': {'type': 'minecraft:uniform', 'min': a, 'max': b} if a != b else a, 'entries': list(cosas), **({'conditions': [{'condition': 'minecraft:random_chance', 'chance': prob}]} if prob else {})}


def cofre(n, *tandas):
    escribir(f'voltaje/loot_table/chests/{n}.json', {'type': 'minecraft:chest', 'pools': list(tandas)})


LIBRO = {'function': 'minecraft:enchant_randomly', 'options': '#minecraft:on_random_loot'}
COMUN = [cosa('lingote_acero', 1, 5, 8), cosa('cable', 4, 12, 7), cosa('bobina_cobre', 1, 4, 6), cosa('circuito', 1, 3, 6), cosa('minecraft:iron_ingot', 2, 6, 8), cosa('chatarra', 4, 12, 8), cosa('minecraft:redstone', 4, 12, 6), cosa('plastico', 2, 6, 5)]
VIVERES = [cosa('minecraft:bread', 1, 4, 6), cosa('minecraft:milk_bucket', 1, 1, 6), cosa('minecraft:golden_carrot', 1, 4, 4), cosa('minecraft:potion', 1, 1, 3, {'function': 'minecraft:set_potion', 'id': 'minecraft:strong_healing'}), cosa('minecraft:torch', 4, 16, 6)]
cofre('central_patio', tanda(3, 5, *COMUN), tanda(1, 3, *VIVERES), tanda(1, 1, cosa('contador_geiger', 1, 1, 4), cosa('traje_botas', 1, 1, 2), cosa('traje_casco', 1, 1, 2), cosa('uranio_crudo', 1, 3, 4), prob=0.6))
cofre('central_sotano', tanda(3, 6, *COMUN), tanda(1, 2, *VIVERES),
      tanda(1, 2, cosa('uranio_crudo', 2, 6, 6), cosa('lingote_uranio', 1, 3, 5), cosa('bateria', 1, 1, 4), cosa('minecraft:gold_ingot', 2, 7, 5), cosa('minecraft:diamond', 1, 2, 3), cosa('traje_pecho', 1, 1, 2), cosa('traje_pantalones', 1, 1, 2), cosa('minecraft:book', 1, 1, 3, LIBRO)))
cofre('central_amarilla', tanda(1, 1, cosa('tarjeta_amarilla')), tanda(2, 4, *COMUN), tanda(1, 1, cosa('traje_casco', 1, 1, 1), cosa('traje_pecho', 1, 1, 1), cosa('traje_pantalones', 1, 1, 1), cosa('traje_botas', 1, 1, 1)), tanda(1, 1, *VIVERES))
cofre('central_roja', tanda(1, 1, cosa('tarjeta_roja')), tanda(1, 2, cosa('minecraft:golden_apple', 1, 2, 5), cosa('minecraft:diamond', 1, 3, 5), cosa('lingote_uranio', 2, 5, 5), cosa('minecraft:book', 1, 1, 4, LIBRO)),
      tanda(1, 2, cosa('minecraft:potion', 1, 1, 2, {'function': 'minecraft:set_potion', 'id': 'minecraft:strong_healing'}), cosa('minecraft:potion', 1, 1, 1, {'function': 'minecraft:set_potion', 'id': 'minecraft:long_fire_resistance'})), tanda(1, 1, cosa('jeringuilla', 1, 3, 1)))
cofre('central_argos', tanda(2, 3, cosa('lingote_uranio', 3, 8, 5), cosa('minecraft:diamond', 2, 4, 5), cosa('bateria_litio', 1, 1, 3), cosa('celda_bateria', 1, 1, 3), cosa('minecraft:netherite_scrap', 1, 2, 2), cosa('antimateria', 1, 1, 1)),
      tanda(1, 1, cosa('minecraft:golden_apple', 1, 3, 3), cosa('minecraft:enchanted_golden_apple', 1, 1, 1)), tanda(2, 4, *VIVERES), tanda(1, 2, cosa('minecraft:book', 1, 1, 1, LIBRO)))


def presa(n, *tandas):
    escribir(f'voltaje/loot_table/entities/{n}.json', {'type': 'minecraft:entity', 'pools': list(tandas)})


SAQUEO = lambda a: {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': a}}
presa('argos', tanda(1, 1, cosa('nucleo_argos')), tanda(1, 1, cosa('ojo_argos')), tanda(1, 1, cosa('lingote_acero', 16, 28)), tanda(1, 1, cosa('lingote_uranio', 6, 12)), tanda(1, 1, cosa('minecraft:netherite_scrap', 2, 4)), tanda(1, 1, cosa('circuito', 6, 12)))
presa('rodador', tanda(1, 1, cosa('chatarra', 1, 3, 1, SAQUEO(1))), tanda(1, 1, cosa('circuito', 1, 1, 1, SAQUEO(1)), prob=0.4), tanda(1, 1, cosa('lingote_acero', 1, 2, 1, SAQUEO(1)), prob=0.5))
presa('zombi_irradiado', tanda(1, 1, cosa('minecraft:rotten_flesh', 0, 2, 1, SAQUEO(1))), tanda(1, 1, cosa('uranio_crudo', 1, 1, 1, SAQUEO(1)), prob=0.25), tanda(1, 1, cosa('traje_casco', 1, 1, 1), cosa('traje_botas', 1, 1, 1), prob=0.03))

# ------------------------------------------------------------ la central por el mundo
escribir('voltaje/worldgen/template_pool/central_nuclear.json', {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {
    'element_type': 'minecraft:single_pool_element', 'location': 'voltaje:central_nuclear', 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir('voltaje/worldgen/structure/central_nuclear.json', {
    'type': 'minecraft:jigsaw', 'biomes': '#voltaje:has_structure/central_nuclear', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none', 'start_pool': 'voltaje:central_nuclear', 'size': 1,
    'start_height': {'absolute': -22}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
escribir('voltaje/worldgen/structure_set/centrales_nucleares.json', {'structures': [{'structure': 'voltaje:central_nuclear', 'weight': 1}],
                                                                       'placement': {'type': 'minecraft:random_spread', 'spacing': 36, 'separation': 14, 'salt': 1711998604}})
escribir('voltaje/tags/worldgen/biome/has_structure/central_nuclear.json', {'values': M('plains sunflower_plains savanna savanna_plateau desert snowy_plains meadow forest flower_forest birch_forest taiga')})
escribir('voltaje/tags/worldgen/structure/escaner/central_nuclear.json', {'replace': False, 'values': ['voltaje:central_nuclear']})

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
escribir('voltaje/tags/entity_type/sin_adn.json', {'values': M('ender_dragon wither') + ['voltaje:quimera', 'voltaje:robot', 'voltaje:argos', 'voltaje:rodador', 'voltaje:dron_constructor'] + [{'id': x, 'required': False} for x in (
    ['#c:bosses'] + ['voltaje_defensa:' + q for q in 'soldado_robot coloso_asedio titan gusano_acero dron_centinela nave_nodriza ovni dirigible mecha taladrador'.split()]
    + ['voltaje_espacio:' + q for q in 'dron_minero leviatan reina_selenita'.split()])]})

# ------------------------------------------------------------ recetas
forma('laboratorio_genetico', ['ACA', 'GEG', 'PBP'], {'A': ACE, 'C': 'voltaje:clonadora', 'G': 'minecraft:tinted_glass', 'E': 'voltaje:superordenador', 'P': 'voltaje:plastico', 'B': 'voltaje:bateria'}, 'misc')
forma('jeringuilla', ['  A', ' G ', 'I  '], {'A': 'voltaje:plastico', 'G': 'minecraft:glass_pane', 'I': 'minecraft:iron_nugget'}, 'equipment')
forma('silbato', ['LLL', 'LC '], {'L': 'minecraft:gold_nugget', 'C': CIR}, 'equipment')

HOR, FRA, YEL = 'voltaje:hormigon_central', 'voltaje:hormigon_franjas', 'minecraft:yellow_dye'
sin_forma('hormigon_central', ['minecraft:light_gray_concrete'] * 4 + ['minecraft:gravel'], 'building', 4)
forma('hormigon_franjas', ['HHH', 'YNY', 'HHH'], {'H': HOR, 'Y': YEL, 'N': 'minecraft:black_dye'}, 'building', 6)
sin_forma('hormigon_central_agrietado', [HOR, 'minecraft:flint'], 'building')
forma('baldosa_central', ['QC', 'CQ'], {'Q': 'minecraft:quartz_block', 'C': 'minecraft:cyan_terracotta'}, 'building', 8)
sin_forma('baldosa_central_rota', ['voltaje:baldosa_central', 'minecraft:flint'], 'building')
sin_forma('plancha_oxidada', [ACE, 'minecraft:orange_dye', 'minecraft:clay_ball'], 'building', 8)
forma('rejilla_metal', ['BBB', 'BBB'], {'B': 'minecraft:iron_bars'}, 'building', 6)
forma('panel_control', ['AGA', 'ACA', 'AAA'], {'A': 'minecraft:iron_ingot', 'G': 'minecraft:glass_pane', 'C': CIR}, 'building', 2)
forma('bidon_residuos', ['AYA', 'ARA', 'AYA'], {'A': 'minecraft:iron_ingot', 'Y': YEL, 'R': 'voltaje:residuo_nuclear'}, 'misc', 2)
forma('valvula_refrigerante', [' R ', 'ACA', ' H '], {'R': 'minecraft:iron_trapdoor', 'A': ACE, 'C': 'voltaje:congelador', 'H': 'minecraft:blue_ice'}, 'redstone')
forma('barrera_laser', ['APA', 'ALA', 'APA'], {'A': ACE, 'P': 'minecraft:redstone', 'L': 'voltaje:circuito'}, 'redstone', 2)
forma('luz_emergencia', [' G ', 'GLG', ' I '], {'G': 'minecraft:red_stained_glass_pane', 'L': 'minecraft:redstone_lamp', 'I': 'minecraft:iron_ingot'}, 'redstone', 2)
for c, t in (('amarilla', 'yellow'), ('roja', 'red')):
    forma('puerta_tarjeta_' + c, ['AAT', 'AAC', 'AA '], {'A': ACE, 'T': f'minecraft:{t}_dye', 'C': CIR}, 'redstone', 2)
    sin_forma('tarjeta_' + c, ['voltaje:plastico', f'minecraft:{t}_dye', 'minecraft:gold_nugget'], 'misc')

# ------------------------------------------------------------ logros (los da el juego al hacerlo)
LOGROS = [
    ('muestra_adn', 'voltaje:jeringuilla', 'task', 'root', ('Esto no va a doler', 'This Won\'t Hurt'), ('Saca una muestra de ADN con la jeringuilla', 'Take a DNA sample with the syringe')),
    ('quimera', 'voltaje:laboratorio_genetico', 'goal', 'muestra_adn', ('¡Está vivo!', 'It\'s Alive!'), ('Mezcla dos bichos en el Laboratorio genético', 'Mix two creatures in the Genetics Lab')),
    ('central', 'voltaje:bidon_residuos', 'task', 'root', ('Zona de exclusión', 'Exclusion Zone'), ('Entra en una central nuclear abandonada', 'Enter an abandoned nuclear plant')),
    ('argos', 'voltaje:ojo_argos', 'challenge', 'central', ('Apagón', 'Shutdown'), ('Derrota a Argos, el guardián del reactor', 'Defeat Argos, the guardian of the reactor')),
    ('montura', 'voltaje:silbato', 'goal', 'quimera', ('De la jaula a la silla', 'From Cage to Saddle'), ('Crea una quimera que te lleve encima', 'Create a chimera you can ride')),
]
for (lid, icono, marco, padre, titulo, desc) in LOGROS:
    escribir(f'voltaje/advancement/{lid}.json', {
        'parent': f'voltaje:{padre}',
        'display': {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                    'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': {'trigger': 'minecraft:impossible'} if lid != 'central' else {'trigger': 'minecraft:location', 'conditions': {'player': [
            {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'structures': 'voltaje:central_nuclear'}}}]}}}, 'requirements': [['hecho']]})

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.laboratorio_genetico': ('Laboratorio genético', 'Genetics Lab'),
    'item.voltaje.jeringuilla': ('Jeringuilla de ADN', 'DNA Syringe'),
    'item.voltaje.muestra_adn': ('Muestra de ADN', 'DNA Sample'),
    'item.voltaje.muestra_adn.de': ('ADN: %s', 'DNA: %s'),
    'item.voltaje.silbato': ('Silbato para quimeras', 'Chimera Whistle'),
    'entity.voltaje.quimera': ('Quimera', 'Chimera'),
    'block.voltaje.hormigon_central': ('Hormigón de la central', 'Plant Concrete'),
    'block.voltaje.hormigon_central_agrietado': ('Hormigón de la central agrietado', 'Cracked Plant Concrete'),
    'block.voltaje.hormigon_franjas': ('Hormigón con franjas de peligro', 'Hazard Stripe Concrete'),
    'block.voltaje.baldosa_central': ('Baldosas de la central', 'Plant Tiles'),
    'block.voltaje.baldosa_central_rota': ('Baldosas de la central rotas', 'Broken Plant Tiles'),
    'block.voltaje.plancha_oxidada': ('Plancha oxidada', 'Rusty Plating'),
    'block.voltaje.rejilla_metal': ('Rejilla de metal', 'Metal Grating'),
    'block.voltaje.panel_control': ('Armario de control', 'Control Cabinet'),
    'block.voltaje.corio': ('Corio', 'Corium'),
    'block.voltaje.bidon_residuos': ('Bidón de residuos', 'Waste Barrel'),
    'block.voltaje.puerta_tarjeta_amarilla': ('Puerta de tarjeta amarilla', 'Yellow Card Door'),
    'block.voltaje.puerta_tarjeta_roja': ('Puerta de tarjeta roja', 'Red Card Door'),
    'block.voltaje.valvula_refrigerante': ('Válvula de refrigerante', 'Coolant Valve'),
    'block.voltaje.barrera_laser': ('Barrera láser', 'Laser Barrier'),
    'block.voltaje.luz_emergencia': ('Luz de emergencia', 'Emergency Light'),
    'block.voltaje.consola_central': ('Consola del reactor', 'Reactor Console'),
    'item.voltaje.tarjeta_amarilla': ('Tarjeta amarilla', 'Yellow Card'),
    'item.voltaje.tarjeta_roja': ('Tarjeta roja', 'Red Card'),
    'item.voltaje.nucleo_argos': ('Núcleo de Argos', 'Argos Core'),
    'item.voltaje.ojo_argos': ('Ojo de Argos', 'Eye of Argos'),
    'item.voltaje.argos_spawn_egg': ('Huevo generador de Argos', 'Argos Spawn Egg'),
    'item.voltaje.rodador_spawn_egg': ('Huevo generador de Rodador', 'Roller Spawn Egg'),
    'item.voltaje.zombi_irradiado_spawn_egg': ('Huevo generador de Zombi irradiado', 'Irradiated Zombie Spawn Egg'),
    'entity.voltaje.argos': ('Argos', 'Argos'),
    'entity.voltaje.rodador': ('Rodador', 'Roller'),
    'entity.voltaje.zombi_irradiado': ('Zombi irradiado', 'Irradiated Zombie'),
    'entity.voltaje.misil_argos': ('Misil de Argos', 'Argos Missile'),
}
for (lid, _, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'laboratorio_genetico': ('Creating chimeras in the Genetics Lab', [
        'Right-click a creature with the DNA Syringe to take a sample of its DNA. Almost any will do, monsters too',
        'Insert two samples: the first gives the body and the second its gene, which is the power. A horse with phantom DNA grows wings',
        'On its screen choose Mascota (pet), which follows you and fights for you, or Montura (mount), bigger and rideable. It needs food and energy',
        'The chimera is born tame. Food heals it, and while riding it left-click uses its power',
        'The whistle calls all your chimeras. Sneak + right-click and they stay put or follow you']),
    'barrera_laser': ('Blocking the way with the Laser Barrier', [
        'The Laser Barrier fires three beams until they hit a wall, 12 blocks at most. It needs 12 FE per tick',
        'It burns everything that crosses it, you included. Stack two and nobody can jump over them',
        'When something touches it, it gives a redstone signal for 3 seconds: put an Emergency Light or a siren next to it',
        'Right-click and it pulses: 2 seconds on and 2 off. A redstone signal turns it off completely']),
    'argos': ('Defeating Argos in the abandoned plant', [
        'Argos sleeps under the abandoned plant. No blow hurts it while it sleeps: the red button of the console wakes it up',
        'Its armor stops almost everything, but every attack heats it up: watch the temperature bar',
        'If it raises its body, a shockwave is coming along the floor: jump it just as it arrives',
        'If its eye glows it is going to sweep with the laser: hide behind a column',
        'When it reaches the limit it falls and opens its core for a few seconds: that is the time to hit it there',
        'Do not want to wait? The valves on the walls knock it down at once if it is in front of them. They take 35 seconds to refill',
        'When it falls it leaves its Eye, which is a weapon, and its Core: use it on the console and you can fight again']),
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

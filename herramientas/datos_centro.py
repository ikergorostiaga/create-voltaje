"""Datos del Centro de la Tierra (Voltaje: Planeta 0.2.0): la dimensión, los biomas, lo que crece, las estructuras, botín, etiquetas,
recetas, logros y traducciones. Primero vuelve a hacer los de los desastres, así que basta con lanzar este.   python3 herramientas/datos_centro.py
"""
import json
import os
import re

from datos_planeta import ACE, BASE, CIR, COLORES, HORMIGON, I, JAVA, JUEGO, LANG, MAQUINAS, MOD, NOMBRES, P, R, SEDA, TENER, escribir, etiqueta, forma, n_, ob, receta, suelta

GEMAS = ['rosa', 'azul', 'verde', 'ambar']
CRISTALES, BROTES = [f'cristal_{c}' for c in GEMAS], [f'brote_{c}' for c in GEMAS]
B = lambda n, **p: {'Name': R(n), **({'Properties': p} if p else {})}
bloque = lambda n: {'type': 'minecraft:block', 'result_state': B(n)}
si = lambda cond, regla: {'type': 'minecraft:condition', 'if_true': cond, 'then_run': regla}
seguido = lambda *r: {'type': 'minecraft:sequence', 'sequence': list(r)}
no = lambda c: {'type': 'minecraft:not', 'invert': c}
en = lambda *n: {'type': 'minecraft:biome', 'biome_is': [P(k) for k in n]}
manchas = lambda ruido, a, b: {'type': 'minecraft:noise_threshold', 'noise': ruido, 'min_threshold': a, 'max_threshold': b}
sobre = lambda y: {'type': 'minecraft:y_above', 'anchor': {'absolute': y}, 'surface_depth_multiplier': 0, 'add_stone_depth': False}
capa = lambda n, cual='floor': {'type': 'minecraft:stone_depth', 'offset': n, 'surface_type': cual, 'add_surface_depth': False, 'secondary_depth_range': 0}
entre = lambda a, b, tipo='uniform': {'type': f'minecraft:{tipo}', 'min_inclusive': {'absolute': a}, 'max_inclusive': {'absolute': b}}

# ------------------------------------------------------------ el mundo (centro/SueloCentro.java hace el terreno)
for n, oct_, amp in (('colinas', -7, [1.0, 0.7, 0.5, 0.3]), ('zona', -9, [1.0, 0.6, 0.2]), ('paredes', -8, [1.0, 0.35])):
    escribir(f'{MOD}/worldgen/noise/{n}.json', {'firstOctave': oct_, 'amplitudes': amp})
escribir(f'{MOD}/dimension_type/centro.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': False, 'has_ceiling': True, 'coordinate_scale': 1.0,
    'ambient_light': 0.22, 'fixed_time': 18000, 'logical_height': 256, 'min_y': 0, 'height': 256, 'effects': P('centro'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 15, 'monster_spawn_block_light_limit': 15})
NO, SI, TODO = [-2, 0.5], [0.5, 2], [-2, 2]
BIOMAS = {'bosque_luminoso': (NO, NO), 'cavernas_cristal': (SI, NO), 'mar_magma': (TODO, SI)}
escribir(f'{MOD}/dimension/centro.json', {'type': P('centro'), 'generator': {'type': 'minecraft:noise', 'settings': P('centro'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
    {'biome': P(n), 'parameters': {'temperature': t, 'humidity': h, 'continentalness': 0, 'erosion': 0, 'weirdness': 0, 'depth': 0, 'offset': 0}} for n, (t, h) in BIOMAS.items()]}}})
TIERRA = lambda que: {'type': P('suelo_centro'), 'colinas': P('colinas'), 'zona': P('zona'), 'paredes': P('paredes'), 'que': que}
escribir(f'{MOD}/worldgen/noise_settings/centro.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': False, 'legacy_random_source': False,
    'default_block': B('roca_manto'), 'default_fluid': {'Name': 'minecraft:lava', 'Properties': {'level': '0'}}, 'sea_level': 48, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 256, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'continents', 'erosion', 'ridges', 'depth', 'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': TIERRA('cristal'), 'vegetation': TIERRA('magma'), 'initial_density_without_jaggedness': TIERRA('suelo'), 'final_density': TIERRA('suelo')},
    'surface_rule': seguido(
        si({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0}, 'false_at_and_above': {'above_bottom': 5}}, bloque('minecraft:bedrock')),
        si(no({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_roof', 'true_at_and_below': {'below_top': 5}, 'false_at_and_above': {'below_top': 0}}), bloque('minecraft:bedrock')),
        # la orilla y el fondo del mar de magma
        si(capa(2), si(no(sobre(51)), seguido(si(manchas('minecraft:surface', 0.12, 2), bloque('minecraft:magma_block')), si(manchas('minecraft:surface', -2, -0.2), bloque('minecraft:blackstone')), bloque('minecraft:basalt')))),
        si(capa(1), seguido(
            si(en('mar_magma'), seguido(si(manchas('minecraft:surface', 0.22, 2), bloque('minecraft:blackstone')), si(manchas('minecraft:surface', -2, 0.05), bloque('minecraft:basalt')))),
            si(en('cavernas_cristal'), seguido(si(manchas('minecraft:surface', 0.18, 2), bloque('minecraft:calcite')), si(manchas('minecraft:surface', -2, -0.24), bloque('minecraft:smooth_basalt')))),
            si(en('bosque_luminoso'), si(capa(0), bloque('musgo_luz'))))),
        si(capa(1, 'ceiling'), si(en('cavernas_cristal'), si(manchas('minecraft:surface', 0.3, 2), bloque('minecraft:calcite')))))})

VACIO = {k: [] for k in ('ambient', 'axolotls', 'creature', 'misc', 'monster', 'underground_water_creature', 'water_ambient', 'water_creature')}
sale = lambda n, peso, a, b: {'type': R(n), 'weight': peso, 'minCount': a, 'maxCount': b}
PROFUNDO = [P('mancha_pizarra'), P('mancha_toba'), P('mena_carbonado'), P('mena_rubi'), P('mena_oro'), P('mena_hierro'), P('mena_diamante'), P('mena_redstone')]
PINTA = {
    'bosque_luminoso': dict(niebla=0x0C2B30, particula=('minecraft:spore_blossom_air', 0.0022), ruido='minecraft:ambient.warped_forest.loop', musica='minecraft:music.overworld.lush_caves',
                            crece=[[], [P('lianas_techo')], [P('setas_gigantes'), P('hierba_luz'), P('flores_farol'), P('cristal_suelto')]], salen={'creature': [sale('topo_minero', 10, 2, 4)], 'monster': [sale('geodon', 3, 1, 1)]}),
    'cavernas_cristal': dict(niebla=0x2E1840, particula=('minecraft:end_rod', 0.0007), ruido='minecraft:ambient.cave', musica='minecraft:music.overworld.dripstone_caves',
                             crece=[[P('geoda')], [P('cristales_gigantes')], [P('brotes_sueltos')]], salen={'creature': [sale('topo_minero', 4, 1, 2)], 'monster': [sale('geodon', 10, 1, 2)]}),
    'mar_magma': dict(niebla=0x451405, particula=('minecraft:white_ash', 0.02), ruido='minecraft:ambient.basalt_deltas.loop', musica='minecraft:music.nether.basalt_deltas',
                      crece=[[], [P('columnas_basalto'), P('columnas_basalto_grandes')], []], salen={'monster': [sale('minecraft:magma_cube', 10, 1, 3), sale('geodon', 2, 1, 1)]}),
}
for n, q in PINTA.items():
    efectos = {'fog_color': q['niebla'], 'sky_color': q['niebla'], 'water_color': 0x2AA8B8, 'water_fog_color': 0x062A30, 'particle': {'options': {'type': q['particula'][0]}, 'probability': q['particula'][1]},
               'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0}, 'music': {'sound': q['musica'], 'min_delay': 3000, 'max_delay': 9000, 'replace_current_music': False}}
    if n != 'cavernas_cristal':
        efectos['ambient_sound'] = q['ruido']
    escribir(f'{MOD}/worldgen/biome/{n}.json', {'has_precipitation': False, 'temperature': 1.2, 'downfall': 0.0, 'effects': efectos, 'carvers': {},
                                                'features': [[], [], q['crece'][0], [], q['crece'][1], [], PROFUNDO, [], [], q['crece'][2], []], 'spawners': {**VACIO, **q['salen']}, 'spawn_costs': {}, 'creature_spawn_probability': 0.12})


def rasgo(n, tipo, config, *sitio):
    """La forma de algo que crece y dónde se pone, con el mismo nombre."""
    escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': tipo, 'config': config}); puesto(n, P(n), *sitio)


def puesto(n, que, *sitio):
    escribir(f'{MOD}/worldgen/placed_feature/{n}.json', {'feature': que, 'placement': [*sitio, {'type': 'minecraft:biome'}]})


veces = lambda n: {'type': 'minecraft:count', 'count': n}
raro = lambda n: {'type': 'minecraft:rarity_filter', 'chance': n}
CUADRO = {'type': 'minecraft:in_square'}
alto = lambda a, b, tipo='uniform': {'type': 'minecraft:height_range', 'height': entre(a, b, tipo)}
rasgo('cristales_gigantes', P('cristal_gigante'), {}, veces(1), CUADRO, alto(78, 150))
puesto('cristal_suelto', P('cristales_gigantes'), raro(14), CUADRO, alto(78, 150))
rasgo('setas_gigantes', P('seta_gigante'), {}, veces(5), CUADRO, alto(90, 135))
rasgo('lianas_techo', P('lianas_techo'), {}, veces(2), CUADRO, alto(100, 140))
AIRE = {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}
debajo = lambda *b: {'type': 'minecraft:matching_blocks', 'offset': [0, -1, 0], 'blocks': [R(x) for x in b]}
# baja hasta el suelo de la caverna y ahí suelta un corro de plantas
AL_SUELO = {'type': 'minecraft:environment_scan', 'direction_of_search': 'down', 'target_condition': {'type': 'minecraft:solid'}, 'allowed_search_condition': AIRE, 'max_steps': 32}
UNO_ARRIBA = {'type': 'minecraft:random_offset', 'xz_spread': 0, 'y_spread': 1}


def corro(n, estado, intentos, ancho, suelos, *sitio):
    rasgo(n, 'minecraft:random_patch', {'tries': intentos, 'xz_spread': ancho, 'y_spread': 3, 'feature': {'feature': {'type': 'minecraft:simple_block', 'config': {'to_place': {'type': 'minecraft:simple_state_provider', 'state': estado}}},
                                                                                                          'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:all_of', 'predicates': [AIRE, debajo(*suelos)]}}]}}, *sitio)


corro('hierba_luz', B('hierba_luz'), 80, 7, ['musgo_luz'], veces(9), CUADRO, alto(52, 112), AL_SUELO, UNO_ARRIBA)
corro('flores_farol', B('flor_farol'), 26, 6, ['musgo_luz'], veces(2), CUADRO, alto(52, 112), AL_SUELO, UNO_ARRIBA)
escribir(f'{MOD}/worldgen/configured_feature/brotes_sueltos.json', {'type': 'minecraft:random_patch', 'config': {'tries': 30, 'xz_spread': 7, 'y_spread': 3, 'feature': {'feature': {'type': 'minecraft:simple_block', 'config': {'to_place': {
    'type': 'minecraft:weighted_state_provider', 'entries': [{'weight': 1, 'data': B(b, facing='up', waterlogged='false')} for b in BROTES]}}}, 'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:all_of', 'predicates': [
        AIRE, debajo('roca_manto', 'minecraft:calcite', 'minecraft:smooth_basalt')]}}]}}})
puesto('brotes_sueltos', P('brotes_sueltos'), veces(3), CUADRO, alto(52, 118), AL_SUELO, UNO_ARRIBA)
puesto('geoda', 'minecraft:amethyst_geode', raro(9), CUADRO, alto(10, 50))
for n, s, h, cada in (('columnas_basalto', [1, 1], [2, 5], 3), ('columnas_basalto_grandes', [2, 3], [5, 11], 2)):
    U = lambda q: {'type': 'minecraft:uniform', 'min_inclusive': q[0], 'max_inclusive': q[1]} if q[0] != q[1] else q[0]
    rasgo(n, 'minecraft:basalt_columns', {'reach': U(s), 'height': U(h)}, veces(cada), CUADRO, alto(49, 58))

# las menas: el carbonado y el rubí, en la roca del manto; lo demás, dentro de manchas de pizarra que ha arrastrado el magma
EN_ROCA, EN_PIZARRA = {'predicate_type': 'minecraft:block_match', 'block': P('roca_manto')}, {'predicate_type': 'minecraft:block_match', 'block': 'minecraft:deepslate'}
for n, que, donde, tam, cuantas, a, b, tapa in (('mancha_pizarra', 'minecraft:deepslate', EN_ROCA, 56, 5, 6, 245, 0), ('mancha_toba', 'minecraft:tuff', EN_ROCA, 40, 2, 6, 245, 0), ('mena_carbonado', 'mena_carbonado', EN_ROCA, 3, 4, 6, 60, 0.5),
                                                ('mena_rubi', 'mena_rubi', EN_ROCA, 6, 9, 6, 230, 0.2), ('mena_oro', 'minecraft:deepslate_gold_ore', EN_PIZARRA, 12, 22, 6, 245, 0), ('mena_hierro', 'minecraft:deepslate_iron_ore', EN_PIZARRA, 12, 26, 6, 245, 0),
                                                ('mena_diamante', 'minecraft:deepslate_diamond_ore', EN_PIZARRA, 7, 14, 6, 90, 0), ('mena_redstone', 'minecraft:deepslate_redstone_ore', EN_PIZARRA, 10, 18, 6, 245, 0)):
    rasgo(n, 'minecraft:ore', {'size': tam, 'discard_chance_on_air_exposure': tapa, 'targets': [{'target': donde, 'state': B(que, **({'lit': 'false'} if 'redstone' in que else {}))}]}, veces(cuantas), CUADRO, alto(a, b))

# ------------------------------------------------------------ las estructuras (los .nbt los hace herramientas/estructuras/centro.py)
for n, paso, aparte, sal, hondo, sitios in (('campamento_explorador', 16, 6, 1864070501, -1, ['bosque_luminoso', 'cavernas_cristal']), ('nido_escorpion', 24, 10, 1864070502, -3, ['cavernas_cristal'])):
    escribir(f'{MOD}/worldgen/template_pool/{n}.json', {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': P(n), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
    escribir(f'{MOD}/worldgen/structure/{n}.json', {'type': P('caverna'), 'biomes': f'#{P("has_structure/" + n)}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'beard_thin', 'start_pool': P(n), 'hondo': hondo})
    escribir(f'{MOD}/worldgen/structure_set/{n}.json', {'structures': [{'structure': P(n), 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': paso, 'separation': aparte, 'salt': sal}})
    etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/{n}.json', *[P(b) for b in sitios])
etiqueta('voltaje/tags/worldgen/structure/escaner/base_lunar.json', P('campamento_explorador'), P('nido_escorpion'))

# ------------------------------------------------------------ recetas
BATE, MOTOR, TALADRO = 'voltaje:bateria', 'voltaje:motor_electrico', 'create:mechanical_drill'
forma('tuneladora', ['ALG', 'TMB', 'AXA'], {'A': 'voltaje:bloque_acero', 'L': 'minecraft:orange_dye', 'G': '#c:glass_blocks', 'T': TALADRO, 'M': MOTOR, 'B': BATE, 'X': CIR}, 'equipment')
forma('broca_carbonado', [' C ', 'CTC', 'AAA'], {'C': 'carbonado', 'T': TALADRO, 'A': ACE}, 'equipment')
forma('guante_tierra', ['RSR', 'LCL', 'ABA'], {'R': 'rubi', 'S': 'aguijon_cristal', 'L': 'minecraft:leather', 'C': 'carbonado', 'A': ACE, 'B': 'voltaje:bateria_portatil'}, 'equipment')
forma('capullo_cristal', ['KRK', 'CDC', 'KRK'], {'K': f'#{MOD}:cristales', 'R': 'rubi', 'C': 'carbonado', 'D': 'minecraft:diamond'}, 'misc')
for c in GEMAS:
    forma(f'cristal_{c}', ['BB', 'BB'], {'B': f'brote_{c}'}, 'building')
for n, tinte, cuantos in (('flor_farol', 'yellow_dye', 2), ('hierba_luz', 'cyan_dye', 1), ('sombrero_azul', 'blue_dye', 3), ('sombrero_violeta', 'purple_dye', 3)):
    receta(f'{tinte}_de_{n}', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I(n)], 'result': {'id': 'minecraft:' + tinte, 'count': cuantos}})

# ------------------------------------------------------------ etiquetas
PIEDRAS = ['roca_manto', 'mena_carbonado', 'mena_rubi', 'musgo_luz']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in MAQUINAS + HORMIGON + ['cumulo_sismico'] + PIEDRAS + CRISTALES + BROTES + ['capullo_cristal', 'roca_alzada']])
etiqueta('minecraft/tags/block/mineable/axe.json', P('caja_naufragio'), P('tallo_seta'))
etiqueta('minecraft/tags/block/mineable/hoe.json', P('sombrero_azul'), P('sombrero_violeta'))
etiqueta('minecraft/tags/block/needs_diamond_tool.json', P('mena_carbonado'), P('capullo_cristal'))
etiqueta('minecraft/tags/block/needs_iron_tool.json', P('mena_rubi'))
etiqueta('minecraft/tags/block/climbable.json', P('liana_luz'))
etiqueta('minecraft/tags/item/stone_crafting_materials.json', P('roca_manto'))
etiqueta('minecraft/tags/item/stone_tool_materials.json', P('roca_manto'))
etiqueta('minecraft/tags/item/beacon_payment_items.json', P('rubi'))
for t in ('block', 'item'):
    etiqueta(f'c/tags/{t}/ores.json', f'#c:ores/ruby', P('mena_carbonado'))
    etiqueta(f'c/tags/{t}/ores/ruby.json', P('mena_rubi'))
etiqueta('c/tags/item/gems.json', '#c:gems/ruby', P('carbonado'))
etiqueta('c/tags/item/gems/ruby.json', P('rubi'))
etiqueta('c/tags/block/stones.json', P('roca_manto'))
etiqueta('c/tags/entity_type/bosses.json', P('escorpion_cristal'))
etiqueta('minecraft/tags/entity_type/fall_damage_immune.json', P('escorpion_cristal'), P('geodon'))
etiqueta(f'{MOD}/tags/block/refleja.json', *[P(b) for b in CRISTALES], 'minecraft:amethyst_block', 'minecraft:budding_amethyst')
etiqueta(f'{MOD}/tags/item/cristales.json', *[P(b) for b in CRISTALES])
etiqueta(f'{MOD}/tags/block/suelo_centro.json', *[P(b) for b in PIEDRAS], *[f'minecraft:{b}' for b in ('calcite', 'smooth_basalt', 'basalt', 'blackstone', 'magma_block', 'deepslate', 'tuff')])
etiqueta(f'{MOD}/tags/item/comida_topo.json', P('hierba_luz'), P('flor_farol'), 'minecraft:beetroot', 'minecraft:carrot', 'minecraft:potato', 'minecraft:glow_berries')
etiqueta('voltaje/tags/item/no_replicable.json', *[P(x) for x in ('cristal_sismico', 'datos_tormenta', 'tornado_embotellado', 'carbonado', 'aguijon_cristal', 'capullo_cristal')])

# ------------------------------------------------------------ botín
for n in CRISTALES + BROTES + ['tallo_seta', 'sombrero_azul', 'sombrero_violeta', 'flor_farol', 'liana_luz', 'capullo_cristal', 'roca_manto']:
    suelta(n)


def seda(n, otra, cond=SEDA):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        {'type': 'minecraft:item', 'name': P(n), 'conditions': [cond]}, *([otra] if otra else [])]}]}]})


SUERTE = [{'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'function': 'minecraft:explosion_decay'}]
seda('mena_carbonado', {'type': 'minecraft:item', 'name': P('carbonado'), 'functions': SUERTE})
seda('mena_rubi', {'type': 'minecraft:item', 'name': P('rubi'), 'functions': [n_(1, 2), *SUERTE]})
seda('musgo_luz', {'type': 'minecraft:item', 'name': P('roca_manto'), 'conditions': [{'condition': 'minecraft:survives_explosion'}]})
seda('hierba_luz', None, {'condition': 'minecraft:any_of', 'terms': [SEDA, {'condition': 'minecraft:match_tool', 'predicate': {'items': '#c:tools/shear'}}]})
MAS = lambda n: {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': n}}
cae = lambda n, a, b, mas=1: {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': R(n), 'functions': [n_(a, b), *([MAS(mas)] if mas else [])]}]}
escribir(f'{MOD}/loot_table/entities/topo_minero.json', {'type': 'minecraft:entity', 'pools': []})
escribir(f'{MOD}/loot_table/entities/geodon.json', {'type': 'minecraft:entity', 'random_sequence': P('entities/geodon'), 'pools': [cae('minecraft:amethyst_shard', 1, 4), cae('rubi', 0, 1), cae('minecraft:calcite', 0, 2, 0)]})
escribir(f'{MOD}/loot_table/entities/escorpion_cristal.json', {'type': 'minecraft:entity', 'random_sequence': P('entities/escorpion_cristal'), 'pools': [
    cae('aguijon_cristal', 1, 1, 0), cae('carbonado', 4, 6, 1), cae('rubi', 10, 18, 4), cae('minecraft:diamond', 4, 8, 2), cae('minecraft:amethyst_shard', 16, 28, 6)]})
M = 'minecraft:'
escribir(f'{MOD}/loot_table/gameplay/topo.json', {'type': 'minecraft:gift', 'random_sequence': P('gameplay/topo'), 'pools': [{'rolls': 1, 'entries': [
    ob(M + 'flint', 14, 1, 3), ob(M + 'clay_ball', 12, 2, 5), ob(M + 'coal', 14, 1, 4), ob(M + 'raw_iron', 16, 1, 3), ob(M + 'raw_copper', 12, 2, 5), ob(M + 'raw_gold', 9, 1, 3), ob(M + 'amethyst_shard', 9, 1, 3), ob(M + 'redstone', 9, 2, 6),
    ob(M + 'lapis_lazuli', 7, 2, 5), ob('rubi', 8, 1, 2), ob(M + 'emerald', 5), ob(M + 'diamond', 3), ob('carbonado', 1), ob(M + 'bone', 6, 1, 2), ob('voltaje:litio_crudo', 7, 1, 3)]}]})
vez = lambda a, b: {'type': 'minecraft:uniform', 'min': a, 'max': b}
escribir(f'{MOD}/loot_table/chests/campamento.json', {'type': 'minecraft:chest', 'random_sequence': P('chests/campamento'), 'pools': [
    {'rolls': vez(4, 7), 'entries': [ob(M + 'bread', 12, 2, 6), ob(M + 'torch', 12, 6, 16), ob(M + 'iron_ingot', 12, 2, 6), ob(M + 'string', 8, 2, 6), ob(M + 'glow_berries', 8, 3, 8), ob(M + 'dried_kelp', 6, 3, 8), ob(M + 'paper', 6, 2, 6), ob(M + 'scaffolding', 6, 6, 14),
                                     ob(ACE, 8, 2, 5), ob('voltaje:bobina_cobre', 6, 1, 3), ob('rubi', 10, 1, 4), ob(M + 'golden_carrot', 5, 1, 4), ob(M + 'tnt', 4, 1, 3), ob(M + 'spyglass', 2)]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:empty', 'weight': 34}, ob('carbonado', 16, 1, 2), ob(M + 'diamond', 18, 1, 3), ob('voltaje:bateria_portatil', 12), ob(M + 'golden_apple', 14), ob(M + 'music_disc_otherside', 4), ob('voltaje:gancho_electrico', 5)]}]})
escribir(f'{MOD}/loot_table/chests/nido.json', {'type': 'minecraft:chest', 'random_sequence': P('chests/nido'), 'pools': [
    {'rolls': vez(4, 6), 'entries': [ob(M + 'bone', 12, 2, 6), ob(M + 'amethyst_shard', 14, 4, 12), ob('rubi', 14, 2, 6), ob(M + 'gold_ingot', 10, 2, 7), ob(M + 'arrow', 8, 6, 16), ob(M + 'golden_apple', 6, 1, 2), ob(M + 'experience_bottle', 8, 2, 6)]},
    {'rolls': 1, 'entries': [ob('carbonado', 40, 1, 3), ob(M + 'diamond', 30, 2, 4), ob(M + 'ancient_debris', 12), ob(M + 'enchanted_golden_apple', 2)]}]})

# ------------------------------------------------------------ logros
for lid, padre, icono, marco, titulo, desc, criterio in [
    ('tuneladora', 'root', 'tuneladora', 'task', ('Topo mecánico', 'Mechanical Mole'), ('Fabrica una Tuneladora', 'Craft a Tunneller'), TENER('tuneladora')),
    ('centro', 'tuneladora', 'cristal_rosa', 'challenge', ('Viaje al centro de la Tierra', 'Journey to the Center of the Earth'), ('Atraviesa la piedra base con la Tuneladora', 'Go through bedrock with the Tunneller'), JUEGO),
    ('carbonado', 'centro', 'carbonado', 'goal', ('Más duro que el diamante', 'Harder Than Diamond'), ('Consigue un carbonado', 'Get a Carbonado'), TENER('carbonado')),
    ('broca', 'carbonado', 'broca_carbonado', 'goal', ('Cinco por cinco', 'Five by Five'), ('Ponle a la Tuneladora la broca de carbonado', 'Fit the Carbonado Drill Head to the Tunneller'), JUEGO),
    ('topo', 'centro', 'topo_minero_spawn_egg', 'goal', ('Socio de la mina', 'Mining Partner'), ('Domestica un Topo minero y que te traiga algo', 'Tame a Miner Mole and have it bring you something'), JUEGO),
    ('escorpion', 'centro', 'capullo_cristal', 'challenge', ('Con el aguijón en la mano', 'Stinger in Hand'), ('Vence al Escorpión de cristal', 'Defeat the Crystal Scorpion'), JUEGO),
    ('guante', 'escorpion', 'guante_tierra', 'goal', ('La tierra obedece', 'The Earth Obeys'), ('Usa el Guante de la Tierra', 'Use the Earth Gauntlet'), JUEGO),
]:
    escribir(f'{MOD}/advancement/{lid}.json', {'parent': P(padre), 'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'}, 'frame': marco,
                                                                               'show_toast': True, 'announce_to_chat': True, 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]})
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo; NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
EN = {'rosa': ('rosa', 'Pink'), 'azul': ('azul', 'Blue'), 'verde': ('verde', 'Green'), 'ambar': ('ámbar', 'Amber')}
for k, v in {
    **{f'block.cristal_{c}': (f'Cristal gigante {a}', f'{b} Giant Crystal') for c, (a, b) in EN.items()}, **{f'block.brote_{c}': (f'Brote de cristal {a}', f'{b} Crystal Sprout') for c, (a, b) in EN.items()},
    'block.roca_manto': ('Roca del manto', 'Mantle Rock'), 'block.mena_carbonado': ('Mena de carbonado', 'Carbonado Ore'), 'block.mena_rubi': ('Mena de rubí', 'Ruby Ore'), 'block.musgo_luz': ('Musgo de luz', 'Light Moss'),
    'block.tallo_seta': ('Tallo de seta gigante', 'Giant Mushroom Stalk'), 'block.sombrero_azul': ('Sombrero de seta azul', 'Blue Mushroom Cap'), 'block.sombrero_violeta': ('Sombrero de seta violeta', 'Violet Mushroom Cap'),
    'block.hierba_luz': ('Hierba de luz', 'Light Grass'), 'block.flor_farol': ('Flor farol', 'Lantern Flower'), 'block.liana_luz': ('Liana de luz', 'Light Vine'), 'block.capullo_cristal': ('Capullo de cristal', 'Crystal Cocoon'), 'block.roca_alzada': ('Roca alzada', 'Raised Rock'),
    'item.tuneladora': ('Tuneladora', 'Tunneller'), 'item.broca_carbonado': ('Broca de carbonado', 'Carbonado Drill Head'), 'item.carbonado': ('Carbonado', 'Carbonado'), 'item.rubi': ('Rubí', 'Ruby'), 'item.aguijon_cristal': ('Aguijón de cristal', 'Crystal Stinger'),
    'item.guante_tierra': ('Guante de la Tierra', 'Earth Gauntlet'), 'item.topo_minero_spawn_egg': ('Generar Topo minero', 'Miner Mole Spawn Egg'), 'item.geodon_spawn_egg': ('Generar Geodón', 'Geodon Spawn Egg'), 'item.escorpion_cristal_spawn_egg': ('Generar Escorpión de cristal', 'Crystal Scorpion Spawn Egg'),
    'entity.tuneladora': ('Tuneladora', 'Tunneller'), 'entity.pua': ('Púa', 'Spike'), 'entity.topo_minero': ('Topo minero', 'Miner Mole'), 'entity.geodon': ('Geodón', 'Geodon'), 'entity.escorpion_cristal': ('Escorpión de cristal', 'Crystal Scorpion'),
    'biome.bosque_luminoso': ('Bosque luminoso', 'Luminous Forest'), 'biome.cavernas_cristal': ('Cavernas de cristal', 'Crystal Caverns'), 'biome.mar_magma': ('Mar de magma', 'Magma Sea'), 'dimension.centro': ('Centro de la Tierra', 'Center of the Earth'),
    f'subtitles.{MOD}.tuneladora_motor': ('Motor de la Tuneladora', 'Tunneller engine'), f'subtitles.{MOD}.tuneladora_broca': ('La broca muerde la roca', 'Drill grinds rock'), f'subtitles.{MOD}.escorpion': ('El Escorpión de cristal chilla', 'Crystal Scorpion screeches'),
    f'subtitles.{MOD}.escorpion_rayo': ('El aguijón echa un rayo', 'Stinger fires a beam'), f'subtitles.{MOD}.geodon': ('Un geodón gruñe', 'Geodon grunts'),
    f'tag.item.{MOD}.cristales': ('Cristales gigantes', 'Giant Crystals'), f'tag.item.{MOD}.comida_topo': ('Comida para topos', 'Mole Food'),
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity', 'biome', 'dimension') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'tuneladora': ('The Tunneller', [
        'The Tunneller seats two and is charged at a Charging Post. Sneak and right-click opens its hold',
        'It goes where you look and eats through the rock, three by three blocks. Whatever comes out goes into the hold',
        'Look down and keep going: inside the rock it holds on to the walls. Lava does nothing to it',
        'With a Carbonado Drill Head it opens tunnels of five by five blocks, three times faster']),
    'centro_tierra': ('Journey to the center of the Earth', [
        'The Tunneller is the only thing that goes through the bedrock at the bottom of the world',
        'Underneath is the Center of the Earth: huge caverns with forests that glow, giant crystals and a sea of magma',
        'If you come out through the ceiling, do not worry: it opens a parachute',
        'To go home, drill upwards until you go through the ceiling']),
    'escorpion': ('The Crystal Scorpion', [
        'In the crystal caverns there are nests with a Crystal Cocoon. Right-click it to wake up what is inside',
        'Its armor stops almost everything. The beam from its stinger bounces off the crystals: watch your back',
        'After the beam it is exhausted for a few seconds. That is the moment to hit it',
        'With its stinger you craft the Earth Gauntlet: rows of spikes, and walls while sneaking']),
}
ruta = os.path.join(JAVA, 'ponder', 'CentroPonderScenes.java')
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', open(ruta, encoding='utf-8').read(), re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"', cuerpo)
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = tuple(x.replace('%', '%%') for x in par)

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas del Centro')

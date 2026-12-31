"""Datos de Voltaje: Espacio: las dimensiones de la Luna y de Marte, botín, etiquetas, recetas, logros y traducciones (con los textos de
Ponder, que se leen de EspacioPonderScenes.java para que sean iguales).   python3 herramientas/datos_espacio.py
"""
import json
import os
import re

MOD = 'voltaje_espacio'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'espacio', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'espacio')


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


# ------------------------------------------------------------ el mundo
B = lambda n, **p: {'Name': P(n) if ':' not in n else n, **({'Properties': p} if p else {})}
escribir(f'{MOD}/dimension_type/luna.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.05, 'logical_height': 256, 'min_y': 0, 'height': 256,
    'effects': P('luna'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
# por debajo de este número de la "temperatura" (que es el ruido que decide la altura) hay mar; por encima, tierras altas
CORTE = -0.06
escribir(f'{MOD}/dimension/luna.json', {'type': P('luna'), 'generator': {
    'type': 'minecraft:noise', 'settings': P('luna'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
        {'biome': P(n), 'parameters': {'temperature': t, 'humidity': 0, 'continentalness': 0, 'erosion': 0, 'weirdness': 0, 'depth': 0, 'offset': 0}}
        for n, t in (('mar_lunar', [-2, CORTE]), ('tierras_altas', [CORTE, 2]))]}}})
escribir(f'{MOD}/worldgen/noise/colinas.json', {'firstOctave': -6, 'amplitudes': [1.0, 0.7, 0.35]})
escribir(f'{MOD}/worldgen/noise/zona.json', {'firstOctave': -9, 'amplitudes': [1.0, 0.6, 0.3]})
SUELO = {'type': P('suelo_lunar'), 'colinas': P('colinas'), 'zona': P('zona')}


def bloque(n):
    return {'type': 'minecraft:block', 'result_state': B(n)}


def si(cond, regla):
    return {'type': 'minecraft:condition', 'if_true': cond, 'then_run': regla}


def seguido(*r):
    return {'type': 'minecraft:sequence', 'sequence': list(r)}


hondo = lambda n: {'type': 'minecraft:stone_depth', 'offset': n, 'surface_type': 'floor', 'add_surface_depth': True, 'secondary_depth_range': 0}
escribir(f'{MOD}/worldgen/noise_settings/luna.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': True, 'legacy_random_source': False,
    'default_block': B('piedra_lunar'), 'default_fluid': {'Name': 'minecraft:air'}, 'sea_level': 0, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 256, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'vegetation', 'continents', 'erosion', 'depth', 'ridges',
                                         'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': {'type': 'minecraft:noise', 'noise': P('zona'), 'xz_scale': 1.0, 'y_scale': 0.0},
                     'initial_density_without_jaggedness': SUELO, 'final_density': SUELO},
    'surface_rule': seguido(
        si({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0}, 'false_at_and_above': {'above_bottom': 5}},
           bloque('minecraft:bedrock')),
        si(hondo(2), seguido(
            # las paredes muy empinadas de los cráteres se quedan sin polvo
            si({'type': 'minecraft:steep'}, bloque('piedra_lunar')),
            si({'type': 'minecraft:biome', 'biome_is': [P('mar_lunar')]}, bloque('regolito_oscuro')),
            bloque('regolito'))))})
# los nidos de las cuevas, y los selenitas que salen de ellos
SELENITAS = [{'type': P('larva_selenita'), 'weight': 20, 'minCount': 2, 'maxCount': 4}, {'type': P('selenita'), 'weight': 12, 'minCount': 1, 'maxCount': 3}]
VACIO = {k: [] for k in ('ambient', 'axolotls', 'creature', 'misc', 'monster', 'underground_water_creature', 'water_ambient', 'water_creature')}
PASOS = [[], [P('roca_suelta')], [P('geoda_helio')], [], [], [], [P('mena_titanio'), P('mena_titanio_honda'), P('mena_hierro_lunar'), P('mena_litio_lunar'), P('hielo_lunar')], [P('nido_selenita')], [], [], []]
for n in ('mar_lunar', 'tierras_altas'):
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'fog_color': 0, 'sky_color': 0, 'water_color': 4159204, 'water_fog_color': 329011},
        'carvers': {'air': [P('cueva_lunar')]}, 'features': PASOS, 'spawners': {**VACIO, 'monster': SELENITAS}, 'spawn_costs': {}})
U = lambda a, b: {'type': 'minecraft:uniform', 'min_inclusive': a, 'max_exclusive': b}
escribir(f'{MOD}/worldgen/configured_carver/cueva_lunar.json', {'type': 'minecraft:cave', 'config': {
    'probability': 0.13, 'y': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 8}, 'max_inclusive': {'absolute': 66}},
    'yScale': U(0.3, 0.9), 'lava_level': {'above_bottom': -10}, 'replaceable': f'#{P("suelo_lunar")}',
    'horizontal_radius_multiplier': U(0.9, 1.7), 'vertical_radius_multiplier': U(0.8, 1.4), 'floor_level': U(-1.0, -0.5)}})


def mena(n, bloque_, tam, blanco, veces, altura, comun=True, feature=None):
    """Vetas de mineral. veces: cuántas por trozo de mundo (o una de cada cuántos, si no es comun)."""
    if feature is None:
        escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': 'minecraft:ore', 'config': {
            'size': tam, 'discard_chance_on_air_exposure': 0.0, 'targets': [{'state': B(bloque_), 'target': blanco}]}})
    donde = [{'type': 'minecraft:count', 'count': veces}] if comun else [{'type': 'minecraft:rarity_filter', 'chance': veces}]
    escribir(f'{MOD}/worldgen/placed_feature/{n}.json', {'feature': P(feature or n), 'placement': donde + [
        {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': altura}, {'type': 'minecraft:biome'}]})


PIEDRA = {'predicate_type': 'minecraft:block_match', 'block': P('piedra_lunar')}
TODO = {'predicate_type': 'minecraft:tag_match', 'tag': P('suelo_lunar')}
entre = lambda a, b, tipo='uniform': {'type': f'minecraft:{tipo}', 'min_inclusive': {'absolute': a}, 'max_inclusive': {'absolute': b}}
mena('mena_titanio', 'mena_titanio', 6, PIEDRA, 5, entre(8, 70))
mena('mena_titanio_honda', 'mena_titanio', 6, PIEDRA, 6, entre(-24, 40, 'trapezoid'), feature='mena_titanio')
mena('mena_hierro_lunar', 'mena_hierro_lunar', 11, PIEDRA, 12, entre(8, 96))
mena('mena_litio_lunar', 'mena_litio_lunar', 7, PIEDRA, 6, entre(8, 72))
# el hielo, en las cuevas y en el fondo de los cráteres hondos (por eso también cambia el polvo)
mena('hielo_lunar', 'hielo_lunar', 26, TODO, 2, entre(18, 60))
S = lambda b: {'type': 'minecraft:simple_state_provider', 'state': b}
escribir(f'{MOD}/worldgen/configured_feature/geoda_helio.json', {'type': 'minecraft:geode', 'config': {
    'blocks': {'filling_provider': S(B('minecraft:air')), 'inner_layer_provider': S(B('roca_helio')), 'alternate_inner_layer_provider': S(B('roca_helio')),
               'middle_layer_provider': S(B('minecraft:smooth_basalt')), 'outer_layer_provider': S(B('piedra_lunar')),
               'inner_placements': [B('cristal_helio', facing='up', waterlogged='false')],
               'cannot_replace': '#minecraft:features_cannot_replace', 'invalid_blocks': '#minecraft:geode_invalid_blocks'},
    'layers': {'filling': 1.9, 'inner_layer': 2.5, 'middle_layer': 3.3, 'outer_layer': 4.2},
    'crack': {'generate_crack_chance': 0.95, 'base_crack_size': 2.0, 'crack_point_offset': 2},
    'use_potential_placements_chance': 0.5, 'use_alternate_layer0_chance': 0.16, 'placements_require_layer0_alternate': True,
    'outer_wall_distance': {'type': 'minecraft:uniform', 'min_inclusive': 4, 'max_inclusive': 6}, 'distribution_points': {'type': 'minecraft:uniform', 'min_inclusive': 3, 'max_inclusive': 4},
    'point_offset': {'type': 'minecraft:uniform', 'min_inclusive': 1, 'max_inclusive': 2}, 'min_gen_offset': -16, 'max_gen_offset': 16, 'noise_multiplier': 0.05, 'invalid_blocks_threshold': 1}})
escribir(f'{MOD}/worldgen/placed_feature/geoda_helio.json', {'feature': P('geoda_helio'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 8}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': entre(15, 50)}, {'type': 'minecraft:biome'}]})
escribir(f'{MOD}/worldgen/configured_feature/roca_suelta.json', {'type': 'minecraft:forest_rock', 'config': {'state': B('piedra_lunar')}})
escribir(f'{MOD}/worldgen/placed_feature/roca_suelta.json', {'feature': P('roca_suelta'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 3}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]})
# la base abandonada (el .nbt lo hace herramientas/estructuras/base_lunar.py)
ID = P('base_lunar')
escribir(f'{MOD}/worldgen/template_pool/base_lunar.json', {'fallback': 'minecraft:empty', 'elements': [
    {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': ID, 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir(f'{MOD}/worldgen/structure/base_lunar.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/base_lunar")}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'beard_thin',
    'start_pool': ID, 'size': 1, 'start_height': {'absolute': 0}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
escribir(f'{MOD}/worldgen/structure_set/bases_lunares.json', {'structures': [{'structure': ID, 'weight': 1}],
                                                              'placement': {'type': 'minecraft:random_spread', 'spacing': 18, 'separation': 7, 'salt': 1969072016}})
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/base_lunar.json', P('mar_lunar'), P('tierras_altas'))
etiqueta('voltaje/tags/worldgen/structure/escaner/base_lunar.json', ID, P('colonia_marciana'))

escribir(f'{MOD}/worldgen/configured_feature/nido_selenita.json', {'type': P('nido_selenita'), 'config': {}})
escribir(f'{MOD}/worldgen/placed_feature/nido_selenita.json', {'feature': P('nido_selenita'), 'placement': [
    {'type': 'minecraft:count', 'count': 3}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': entre(12, 62)}, {'type': 'minecraft:biome'}]})
# el cráter de la reina: es una hondonada, así que empieza por debajo del suelo (lo hace herramientas/estructuras/crater_reina.py)
CRATER = P('crater_reina')
escribir(f'{MOD}/worldgen/template_pool/crater_reina.json', {'fallback': 'minecraft:empty', 'elements': [
    {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': CRATER, 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir(f'{MOD}/worldgen/structure/crater_reina.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/crater_reina")}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none',
    'start_pool': CRATER, 'size': 1, 'start_height': {'absolute': -14}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
escribir(f'{MOD}/worldgen/structure_set/crateres_reina.json', {'structures': [{'structure': CRATER, 'weight': 1}], 'placement': {
    'type': 'minecraft:random_spread', 'spacing': 22, 'separation': 9, 'salt': 1902090117, 'exclusion_zone': {'other_set': P('bases_lunares'), 'chunk_count': 4}}})
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/crater_reina.json', P('mar_lunar'), P('tierras_altas'))
etiqueta('voltaje/tags/worldgen/structure/escaner/crater_reina.json', CRATER)

# ------------------------------------------------------------ la órbita: no hay nada, solo la estación (herramientas/estructuras/estacion.py)
escribir(f'{MOD}/dimension_type/orbita.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.08, 'logical_height': 256, 'min_y': 0, 'height': 256,
    'effects': P('orbita'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
escribir(f'{MOD}/dimension/orbita.json', {'type': P('orbita'), 'generator': {'type': 'minecraft:flat', 'settings': {
    'biome': P('orbita'), 'features': False, 'lakes': False, 'layers': [{'block': 'minecraft:air', 'height': 1}], 'structure_overrides': []}}})
escribir(f'{MOD}/worldgen/biome/orbita.json', {
    'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0, 'effects': {'fog_color': 0, 'sky_color': 0, 'water_color': 4159204, 'water_fog_color': 329011},
    'carvers': {}, 'features': [], 'spawners': VACIO, 'spawn_costs': {}})

# ------------------------------------------------------------ Marte
escribir(f'{MOD}/dimension_type/marte.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.02, 'logical_height': 320, 'min_y': 0, 'height': 320,
    'effects': P('marte'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
# qué hay en cada sitio: la temperatura es el ruido que decide si es llano o meseta; la humedad, el frío; y los otros dos valen 1
# dentro de un volcán y dentro de un cañón
TODOS = [-2, 2]
escribir(f'{MOD}/dimension/marte.json', {'type': P('marte'), 'generator': {
    'type': 'minecraft:noise', 'settings': P('marte'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
        {'biome': P(n), 'parameters': {'temperature': t, 'humidity': f, 'continentalness': v, 'erosion': c, 'weirdness': 0, 'depth': 0, 'offset': 0}}
        for n, t, f, v, c in (('dunas_marcianas', [-2, 0.04], [-2, 0.3], [-2, 0.5], [-2, 0.5]), ('mesetas_marcianas', [0.04, 2], [-2, 0.3], [-2, 0.5], [-2, 0.5]),
                              ('hielos_marcianos', TODOS, [0.3, 2], [-2, 0.5], [-2, 0.5]), ('canon_marciano', TODOS, TODOS, [-2, 0.5], [0.5, 2]),
                              ('volcan_marciano', TODOS, TODOS, [0.5, 2], TODOS))]}}})
escribir(f'{MOD}/worldgen/noise/canones.json', {'firstOctave': -9, 'amplitudes': [1.0, 0.55, 0.3]})
escribir(f'{MOD}/worldgen/noise/frio.json', {'firstOctave': -9, 'amplitudes': [1.0, 0.4, 0.2]})
ROJO = lambda que: {'type': P('suelo_marciano'), 'colinas': P('colinas'), 'zona': P('zona'), 'canones': P('canones'), 'que': que}
en = lambda *n: {'type': 'minecraft:biome', 'biome_is': [P(k) for k in n]}
# las capas de la roca, de arriba abajo: hasta dónde baja cada una
CAPAS = [(236, 'roca_marciana'), (229, 'roca_marciana_oscura'), (214, 'roca_marciana'), (208, 'roca_marciana_clara'), (190, 'roca_marciana'), (184, 'roca_marciana_oscura'), (168, 'roca_marciana'),
         (162, 'roca_marciana_clara'), (150, 'roca_marciana'), (144, 'roca_marciana_oscura'), (131, 'roca_marciana'), (125, 'roca_marciana_clara'), (117, 'roca_marciana'), (113, 'roca_marciana_oscura'),
         (104, 'roca_marciana'), (97, 'roca_marciana_clara'), (91, 'roca_marciana'), (87, 'roca_marciana_oscura'), (79, 'roca_marciana'), (72, 'roca_marciana_clara'), (66, 'roca_marciana'),
         (60, 'roca_marciana_oscura'), (52, 'roca_marciana'), (46, 'roca_marciana_clara'), (36, 'roca_marciana')]
desde = lambda y: {'type': 'minecraft:y_above', 'anchor': {'absolute': y}, 'surface_depth_multiplier': 1, 'add_stone_depth': False}
manchas = lambda ruido, a, b: {'type': 'minecraft:noise_threshold', 'noise': ruido, 'min_threshold': a, 'max_threshold': b}
escribir(f'{MOD}/worldgen/noise_settings/marte.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': True, 'legacy_random_source': False,
    'default_block': B('roca_marciana'), 'default_fluid': {'Name': 'minecraft:air'}, 'sea_level': 0, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 320, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'depth', 'ridges', 'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': {'type': 'minecraft:noise', 'noise': P('zona'), 'xz_scale': 1.0, 'y_scale': 0.0},
                     'vegetation': {'type': 'minecraft:noise', 'noise': P('frio'), 'xz_scale': 1.0, 'y_scale': 0.0},
                     'continents': ROJO('volcan'), 'erosion': ROJO('canon'),
                     'initial_density_without_jaggedness': ROJO('suelo'), 'final_density': ROJO('suelo')},
    'surface_rule': seguido(
        si({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0}, 'false_at_and_above': {'above_bottom': 5}},
           bloque('minecraft:bedrock')),
        si(en('volcan_marciano'), seguido(
            si(hondo(0), si({'type': 'minecraft:not', 'invert': {'type': 'minecraft:steep'}}, si(manchas('minecraft:surface', -0.12, 0.3), bloque('arena_marciana_oscura')))),
            si(hondo(12), seguido(si(manchas('minecraft:surface', 0.3, 2), bloque('minecraft:basalt')), bloque('roca_marciana_oscura'))))),
        si({'type': 'minecraft:not', 'invert': {'type': 'minecraft:steep'}}, seguido(
            si(en('hielos_marcianos'), si(hondo(1), seguido(si(manchas('minecraft:surface', -0.3, 2), bloque('hielo_seco')), bloque('arena_marciana')))),
            si(en('canon_marciano'), si(hondo(0), seguido(si(manchas('minecraft:surface', 0.05, 2), bloque('arena_marciana_oscura')), bloque('arena_marciana')))),
            si(en('dunas_marcianas'), si(hondo(3), seguido(si(manchas('minecraft:surface', 0.45, 2), bloque('arena_marciana_oscura')), bloque('arena_marciana')))),
            si(en('mesetas_marcianas'), si(hondo(0), si(manchas('minecraft:surface', -0.28, 2), bloque('arena_marciana')))))),
        *(si(desde(y), bloque(n)) for y, n in CAPAS),
        si(desde(22), bloque('roca_marciana_oscura')))})
CIELOS = {'dunas_marcianas': 0xC98A5E, 'mesetas_marcianas': 0xC0805A, 'canon_marciano': 0xB87350, 'volcan_marciano': 0xA87058, 'hielos_marcianos': 0xD0A890}
COMUNES = [P('mena_hematites'), P('mena_hematites_alta'), P('mena_wolframio'), P('mena_olivino'), P('hielo_enterrado')]
for n, c in CIELOS.items():
    volcan = n == 'volcan_marciano'
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'fog_color': c, 'sky_color': c, 'water_color': 4159204, 'water_fog_color': 329011},
        'carvers': {'air': [P('cueva_marciana')]},
        'features': [[], [P('roca_marciana_suelta')], [], [], [], [], COMUNES + ([P('mena_wolframio_volcan'), P('mena_olivino_volcan')] if volcan else []), [], [], [], []],
        'spawners': VACIO, 'spawn_costs': {}})
escribir(f'{MOD}/worldgen/configured_carver/cueva_marciana.json', {'type': 'minecraft:cave', 'config': {
    'probability': 0.12, 'y': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 8}, 'max_inclusive': {'absolute': 90}},
    'yScale': U(0.3, 0.9), 'lava_level': {'above_bottom': -10}, 'replaceable': f'#{P("suelo_marciano")}',
    'horizontal_radius_multiplier': U(1.0, 2.0), 'vertical_radius_multiplier': U(0.8, 1.5), 'floor_level': U(-1.0, -0.4)}})
ROJA = {'predicate_type': 'minecraft:tag_match', 'tag': P('roca_marciana')}
mena('mena_hematites', 'mena_hematites', 12, ROJA, 14, entre(8, 110))
mena('mena_hematites_alta', 'mena_hematites', 12, ROJA, 6, entre(110, 200), feature='mena_hematites')
mena('mena_wolframio', 'mena_wolframio', 5, ROJA, 4, entre(-20, 60, 'trapezoid'))
mena('mena_wolframio_volcan', 'mena_wolframio', 5, ROJA, 10, entre(60, 200), feature='mena_wolframio')
mena('mena_olivino', 'mena_olivino', 4, ROJA, 3, entre(8, 80))
mena('mena_olivino_volcan', 'mena_olivino', 4, ROJA, 7, entre(60, 200), feature='mena_olivino')
mena('hielo_enterrado', 'minecraft:packed_ice', 30, ROJA, 2, entre(20, 74))
escribir(f'{MOD}/worldgen/configured_feature/roca_marciana_suelta.json', {'type': 'minecraft:forest_rock', 'config': {'state': B('roca_marciana_oscura')}})
escribir(f'{MOD}/worldgen/placed_feature/roca_marciana_suelta.json', {'feature': P('roca_marciana_suelta'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 3}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]})
# lo abandonado (los .nbt los hace herramientas/estructuras/marte.py)
COLONIA, SONDA = P('colonia_marciana'), P('sonda_marciana')
for sitio, biomas_, cada, junto, sal in (('colonia_marciana', ('dunas_marcianas', 'mesetas_marcianas', 'hielos_marcianos'), 20, 8, 1971120227), ('sonda_marciana', tuple(CIELOS), 11, 4, 1976072001)):
    escribir(f'{MOD}/worldgen/template_pool/{sitio}.json', {'fallback': 'minecraft:empty', 'elements': [
        {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': P(sitio), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
    escribir(f'{MOD}/worldgen/structure/{sitio}.json', {
        'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/" + sitio)}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'beard_thin',
        'start_pool': P(sitio), 'size': 1, 'start_height': {'absolute': 0}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
    escribir(f'{MOD}/worldgen/structure_set/{sitio}.json', {'structures': [{'structure': P(sitio), 'weight': 1}],
                                                            'placement': {'type': 'minecraft:random_spread', 'spacing': cada, 'separation': junto, 'salt': sal}})
    etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/{sitio}.json', *(P(b) for b in biomas_))

# ------------------------------------------------------------ botín
SOBREVIVE = [{'condition': 'minecraft:survives_explosion'}]
SEDA = [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]
SIMPLES = ['regolito', 'regolito_oscuro', 'piedra_lunar', 'ladrillos_lunares', 'escaleras_ladrillos_lunares', 'hielo_lunar', 'roca_helio', 'bloque_titanio', 'panel_base',
           'luz_base', 'cristal_base', 'bandera', 'generador_oxigeno', 'generador_gravedad', 'generador_helio', 'huerto_espacial', 'compuerta_esclusa', 'arena_marciana', 'arena_marciana_oscura', 'roca_marciana', 'roca_marciana_clara', 'roca_marciana_oscura', 'ladrillos_marcianos',
           'escaleras_ladrillos_marcianos', 'bloque_wolframio', 'casco_estacion', 'lamina_dorada', 'viga_estacion', 'puerto_acoplamiento', 'resina_alienigena', 'bioluz', 'bloque_quitina']


def cosa(n, **mas):
    return {'type': 'minecraft:item', 'name': n if ':' in n else P(n), **mas}


def cuantos(a, b):
    return {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}


for n in SIMPLES:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n)], 'conditions': SOBREVIVE}]})
for n in ('losa_ladrillos_lunares', 'losa_ladrillos_marcianos'):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n, functions=[
        {'function': 'minecraft:set_count', 'count': 2, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': P(n), 'properties': {'type': 'double'}}]},
        {'function': 'minecraft:explosion_decay'}])]}]})
# el hielo seco, solo con toque de seda: si no, se evapora
escribir(f'{MOD}/loot_table/blocks/hielo_seco.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa('hielo_seco')], 'conditions': SEDA}]})
# un huevo suelta gelatina (y lo de dentro, si nadie lo coge con cuidado); el capullo, nada: lo que hay que ganar es la reina
escribir(f'{MOD}/loot_table/blocks/huevo_alienigena.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    cosa('huevo_alienigena', conditions=SEDA), cosa('gelatina_lunar')]}]}]})
escribir(f'{MOD}/loot_table/blocks/capullo_real.json', {'type': 'minecraft:block', 'pools': []})
MAS = lambda n: {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': n}}
for n, cosas in (('larva_selenita', [('gelatina_lunar', 0, 1)]), ('selenita', [('quitina', 0, 2), ('gelatina_lunar', 0, 1)]),
                 ('reina_selenita', [('corazon_reina', 1, 1), ('quitina', 14, 22), ('gelatina_lunar', 4, 8), ('helio3', 3, 6), ('minecraft:diamond', 2, 5)])):
    escribir(f'{MOD}/loot_table/entities/{n}.json', {'type': 'minecraft:entity', 'pools': [
        {'rolls': 1, 'entries': [cosa(q, functions=[cuantos(a, b)] + ([] if q == 'corazon_reina' else [MAS(1)]))]} for q, a, b in cosas]})
# la torre de carga es de cuatro bloques: la suelta el de abajo
escribir(f'{MOD}/loot_table/blocks/torre_carga.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa('torre_carga')], 'conditions': SOBREVIVE + [
    {'condition': 'minecraft:block_state_property', 'block': P('torre_carga'), 'properties': {'parte': '0'}}]}]})
SUERTE = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}
for n, da, extra in (('mena_titanio', 'titanio_bruto', []), ('mena_hierro_lunar', 'minecraft:raw_iron', [cuantos(1, 2)]), ('mena_litio_lunar', 'voltaje:litio_crudo', [cuantos(1, 2)]),
                     ('cristal_helio', 'helio3', [cuantos(2, 4)]), ('mena_hematites', 'minecraft:raw_iron', [cuantos(2, 3)]), ('mena_wolframio', 'wolframio_bruto', []),
                     ('mena_olivino', 'olivino', [cuantos(1, 2)])):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        cosa(n, conditions=SEDA), cosa(da, functions=extra + [SUERTE, {'function': 'minecraft:explosion_decay'}])]}]}]})
escribir(f'{MOD}/loot_table/blocks/roca_meteorito.json', {'type': 'minecraft:block', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        cosa('roca_meteorito', conditions=SEDA),
        {'type': 'minecraft:group', 'children': [cosa('titanio_bruto', weight=6, functions=[cuantos(1, 3), SUERTE]), cosa('minecraft:raw_iron', weight=6, functions=[cuantos(3, 7)]),
                                                 cosa('minecraft:raw_gold', weight=4, functions=[cuantos(2, 5)]), cosa('voltaje:litio_crudo', weight=4, functions=[cuantos(2, 5)]),
                                                 cosa('minecraft:diamond', weight=2, functions=[cuantos(1, 2)]), cosa('helio3', weight=2, functions=[cuantos(1, 2)]),
                                                 cosa('minecraft:ancient_debris', weight=1)]}]}]}]})


def tirada(veces, *cosas):
    return {'rolls': {'type': 'minecraft:uniform', 'min': veces[0], 'max': veces[1]}, 'entries': list(cosas)}


aire = lambda s: {'function': 'minecraft:set_components', 'components': {P('oxigeno'): s}}
escribir(f'{MOD}/loot_table/chests/base_lunar.json', {'type': 'minecraft:chest', 'pools': [
    tirada((1, 2), cosa('bombona_oxigeno', weight=5, functions=[aire(600)]), cosa('casco_espacial'), cosa('mochila_espacial', functions=[aire(450)]), cosa('pantalones_espaciales'), cosa('botas_espaciales')),
    tirada((2, 4), cosa('lingote_titanio', weight=6, functions=[cuantos(1, 4)]), cosa('titanio_bruto', weight=6, functions=[cuantos(2, 6)]), cosa('helio3', weight=3, functions=[cuantos(1, 3)]),
           cosa('voltaje:circuito', weight=6, functions=[cuantos(1, 4)]), cosa('voltaje:lingote_acero', weight=6, functions=[cuantos(2, 6)]), cosa('minecraft:diamond', weight=2, functions=[cuantos(1, 2)]),
           cosa('voltaje:lingote_litio', weight=4, functions=[cuantos(2, 5)])),
    tirada((2, 4), cosa('minecraft:cooked_beef', weight=4, functions=[cuantos(2, 6)]), cosa('minecraft:dried_kelp', weight=4, functions=[cuantos(4, 12)]), cosa('panel_base', weight=5, functions=[cuantos(4, 12)]),
           cosa('cristal_base', weight=3, functions=[cuantos(2, 6)]), cosa('luz_base', weight=3, functions=[cuantos(1, 4)]), cosa('minecraft:potato', weight=3, functions=[cuantos(3, 8)]),
           cosa('bandera'))]})

escribir(f'{MOD}/loot_table/chests/colonia_marciana.json', {'type': 'minecraft:chest', 'pools': [
    tirada((1, 3), cosa('wolframio_bruto', weight=6, functions=[cuantos(1, 4)]), cosa('lingote_wolframio', weight=4, functions=[cuantos(1, 2)]), cosa('olivino', weight=5, functions=[cuantos(1, 3)])),
    tirada((2, 4), cosa('lingote_titanio', weight=6, functions=[cuantos(2, 6)]), cosa('helio3', weight=4, functions=[cuantos(2, 5)]), cosa('voltaje:circuito', weight=6, functions=[cuantos(2, 6)]),
           cosa('minecraft:diamond', weight=3, functions=[cuantos(1, 3)]), cosa('voltaje:lingote_acero', weight=6, functions=[cuantos(3, 9)]), cosa('voltaje:bateria', weight=2),
           cosa('minecraft:golden_apple', weight=2), cosa('voltaje:superordenador')),
    tirada((2, 4), cosa('bombona_oxigeno', weight=4, functions=[aire(600)]), cosa('minecraft:packed_ice', weight=4, functions=[cuantos(3, 9)]), cosa('minecraft:potato', weight=5, functions=[cuantos(4, 12)]),
           cosa('minecraft:cooked_beef', weight=4, functions=[cuantos(3, 7)]), cosa('panel_base', weight=4, functions=[cuantos(6, 16)]), cosa('cristal_base', weight=3, functions=[cuantos(4, 8)]),
           cosa('ladrillos_marcianos', weight=3, functions=[cuantos(8, 24)]))]})
escribir(f'{MOD}/loot_table/chests/sonda_marciana.json', {'type': 'minecraft:chest', 'pools': [
    tirada((1, 2), cosa('olivino', weight=3), cosa('wolframio_bruto', weight=3, functions=[cuantos(1, 2)]), cosa('lingote_titanio', weight=4, functions=[cuantos(1, 4)])),
    tirada((2, 4), cosa('voltaje:circuito', weight=6, functions=[cuantos(1, 3)]), cosa('minecraft:gold_ingot', weight=5, functions=[cuantos(2, 5)]), cosa('minecraft:redstone', weight=5, functions=[cuantos(4, 12)]),
           cosa('voltaje:bobina_cobre', weight=4, functions=[cuantos(1, 3)]), cosa('voltaje:panel_solar', weight=2), cosa('minecraft:spyglass'))]})

escribir(f'{MOD}/loot_table/chests/nido_selenita.json', {'type': 'minecraft:chest', 'pools': [
    tirada((2, 4), cosa('quitina', weight=6, functions=[cuantos(2, 6)]), cosa('gelatina_lunar', weight=6, functions=[cuantos(1, 4)]), cosa('titanio_bruto', weight=6, functions=[cuantos(2, 6)]),
           cosa('helio3', weight=4, functions=[cuantos(1, 3)]), cosa('minecraft:diamond', weight=3, functions=[cuantos(1, 3)]), cosa('voltaje:litio_crudo', weight=4, functions=[cuantos(2, 6)])),
    tirada((1, 2), cosa('bombona_oxigeno', weight=4, functions=[aire(600)]), cosa('huevo_alienigena', weight=2), cosa('bioluz', weight=3, functions=[cuantos(1, 3)]), cosa('casco_espacial'),
           cosa('minecraft:golden_apple', weight=2), cosa('minecraft:ancient_debris'))]})
escribir(f'{MOD}/loot_table/chests/crater_reina.json', {'type': 'minecraft:chest', 'pools': [
    tirada((3, 5), cosa('lingote_titanio', weight=6, functions=[cuantos(3, 8)]), cosa('helio3', weight=5, functions=[cuantos(2, 6)]), cosa('minecraft:diamond', weight=4, functions=[cuantos(2, 4)]),
           cosa('quitina', weight=5, functions=[cuantos(4, 9)]), cosa('minecraft:gold_ingot', weight=4, functions=[cuantos(4, 10)]), cosa('voltaje:superordenador', weight=2), cosa('minecraft:ancient_debris', weight=2)),
    tirada((1, 3), cosa('bombona_oxigeno', weight=4, functions=[aire(600)]), cosa('gelatina_lunar', weight=5, functions=[cuantos(2, 6)]), cosa('minecraft:enchanted_golden_apple'), cosa('minecraft:golden_apple', weight=3))]})
escribir(f'{MOD}/loot_table/chests/estacion.json', {'type': 'minecraft:chest', 'pools': [
    tirada((2, 3), cosa('bombona_oxigeno', weight=6, functions=[aire(600)]), cosa('casco_estacion', weight=5, functions=[cuantos(8, 24)]), cosa('puerto_acoplamiento', weight=4, functions=[cuantos(1, 2)]),
           cosa('cristal_base', weight=4, functions=[cuantos(4, 12)]), cosa('viga_estacion', weight=4, functions=[cuantos(6, 16)]), cosa('modulo_nudo', weight=2), cosa('modulo_cupula')),
    tirada((2, 4), cosa('lingote_titanio', weight=6, functions=[cuantos(2, 5)]), cosa('voltaje:circuito', weight=6, functions=[cuantos(2, 6)]), cosa('hielo_lunar', weight=6, functions=[cuantos(4, 12)]),
           cosa('helio3', weight=3, functions=[cuantos(1, 3)]), cosa('voltaje:bateria', weight=2), cosa('minecraft:dried_kelp', weight=4, functions=[cuantos(6, 16)]), cosa('minecraft:cooked_beef', weight=4, functions=[cuantos(3, 8)])),
    tirada((0, 1), cosa('casco_espacial'), cosa('mochila_espacial', functions=[aire(900)]), cosa('pantalones_espaciales'), cosa('botas_espaciales'), cosa('propulsores_espaciales'), cosa('minecraft:spyglass', weight=3))]})

# ------------------------------------------------------------ etiquetas
SUELOS = ['regolito', 'regolito_oscuro']
MENAS = ['mena_titanio', 'mena_hierro_lunar', 'mena_litio_lunar']
ARENAS = ['arena_marciana', 'arena_marciana_oscura']
ROJAS = ['roca_marciana', 'roca_marciana_clara', 'roca_marciana_oscura']
MENAS_M = ['mena_hematites', 'mena_wolframio', 'mena_olivino']
ROCAS = ['piedra_lunar', 'ladrillos_lunares', 'escaleras_ladrillos_lunares', 'losa_ladrillos_lunares', 'roca_helio', 'cristal_helio', 'roca_meteorito'] + MENAS + ROJAS + MENAS_M + [
    'ladrillos_marcianos', 'escaleras_ladrillos_marcianos', 'losa_ladrillos_marcianos']
METALES = ['bloque_titanio', 'panel_base', 'luz_base', 'cristal_base', 'bandera', 'generador_oxigeno', 'generador_gravedad', 'generador_helio', 'huerto_espacial', 'compuerta_esclusa',
           'bloque_wolframio', 'torre_carga', 'casco_estacion', 'lamina_dorada', 'viga_estacion', 'puerto_acoplamiento']
M = lambda l: [P(n) for n in l]
etiqueta(f'{MOD}/tags/block/suelo_lunar.json', *M(SUELOS + ['piedra_lunar', 'hielo_lunar'] + MENAS))
# donde se marcan las pisadas y las ruedas
etiqueta(f'{MOD}/tags/block/polvo_lunar.json', *M(SUELOS + ARENAS))
etiqueta(f'{MOD}/tags/block/arena_marciana.json', *M(ARENAS))
for t in ('block', 'item'):
    etiqueta(f'{MOD}/tags/{t}/roca_marciana.json', *M(ROJAS))
etiqueta(f'{MOD}/tags/block/suelo_marciano.json', *M(ARENAS + ROJAS + MENAS_M + ['hielo_seco']), 'minecraft:basalt', 'minecraft:packed_ice')
# para el aire de las habitaciones: lo que no lo deja pasar aunque no llene su hueco, lo que se cruza andando y también lo para,
# y las puertas, que cerradas unen las habitaciones de los dos lados
puede = lambda *l: [{'id': n, 'required': False} for n in l]
etiqueta(f'{MOD}/tags/block/estanco.json', *puede('#c:glass_panes', '#c:chests', '#c:barrels'), 'minecraft:hopper', P('compuerta_esclusa'),
         *(f'voltaje:{n}' for n in ('cable', 'cable_oro', 'cable_superconductor', 'tubo_objetos', 'tubo_objetos_oro', 'tubo_objetos_super', 'tubo_filtro', 'tubo_viaje', 'estacion_tubo', 'bomba_electrica')),
         *puede(*(f'create:{n}' for n in ('fluid_pipe', 'glass_fluid_pipe', 'smart_fluid_pipe', 'mechanical_pump', 'fluid_valve', 'shaft', 'cogwheel', 'large_cogwheel', 'gearbox', 'vertical_gearbox', 'clutch',
                                          'gearshift', 'belt', 'chute', 'smart_chute', 'andesite_tunnel', 'brass_tunnel', 'fluid_tank', 'item_vault')),
                  'voltaje_defensa:porton_blindado', 'voltaje_defensa:hoja_puente', 'voltaje_defensa:compuerta_silo'))
etiqueta(f'{MOD}/tags/block/cortina_de_aire.json', *puede('voltaje_defensa:campo_energia'))
etiqueta(f'{MOD}/tags/block/puertas.json', '#minecraft:doors', '#minecraft:trapdoors', P('compuerta_esclusa'), *puede('voltaje_defensa:porton_blindado'))
# lo que se quita al abrir el paso a un módulo nuevo de la estación
etiqueta(f'{MOD}/tags/block/pared_estacion.json', *M(['puerto_acoplamiento', 'casco_estacion', 'lamina_dorada', 'panel_base', 'cristal_base', 'luz_base', 'bloque_titanio']))
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *M(ROCAS + METALES + ['hielo_lunar', 'hielo_seco', 'bloque_quitina']))
etiqueta('minecraft/tags/block/mineable/hoe.json', *M(['resina_alienigena', 'bioluz', 'huevo_alienigena', 'capullo_real']))
etiqueta('minecraft/tags/block/mineable/shovel.json', *M(SUELOS + ARENAS))
etiqueta('minecraft/tags/block/needs_iron_tool.json', *M(['mena_titanio', 'roca_meteorito', 'bloque_titanio', 'cristal_helio', 'mena_olivino', 'torre_carga']))
etiqueta('minecraft/tags/block/needs_diamond_tool.json', *M(['mena_wolframio', 'bloque_wolframio']))
etiqueta('minecraft/tags/block/needs_stone_tool.json', *M(['mena_hierro_lunar', 'mena_litio_lunar', 'roca_helio', 'mena_hematites']))
# las rocas sueltas solo se posan sobre lo que está aquí
etiqueta('minecraft/tags/block/base_stone_overworld.json', *M(SUELOS + ['piedra_lunar'] + ARENAS + ROJAS))
etiqueta('minecraft/tags/block/impermeable.json', P('cristal_base'))
etiqueta('minecraft/tags/block/beacon_base_blocks.json', *M(['bloque_titanio', 'bloque_wolframio']))
etiqueta('minecraft/tags/item/beacon_payment_items.json', *M(['lingote_titanio', 'lingote_wolframio']))
for t in ('block', 'item'):
    etiqueta(f'minecraft/tags/{t}/stairs.json', *M(['escaleras_ladrillos_lunares', 'escaleras_ladrillos_marcianos']))
    etiqueta(f'minecraft/tags/{t}/slabs.json', *M(['losa_ladrillos_lunares', 'losa_ladrillos_marcianos']))
    etiqueta(f'c/tags/{t}/ores/titanium.json', P('mena_titanio'))
    etiqueta(f'c/tags/{t}/ores/iron.json', *M(['mena_hierro_lunar', 'mena_hematites']))
    etiqueta(f'c/tags/{t}/ores/tungsten.json', P('mena_wolframio'))
    etiqueta(f'c/tags/{t}/ores/litio.json', P('mena_litio_lunar'))
    etiqueta(f'c/tags/{t}/ores.json', *M(MENAS + MENAS_M))
    etiqueta(f'c/tags/{t}/storage_blocks/titanium.json', P('bloque_titanio'))
    etiqueta(f'c/tags/{t}/storage_blocks/tungsten.json', P('bloque_wolframio'))
    etiqueta(f'c/tags/{t}/storage_blocks.json', '#c:storage_blocks/titanium', '#c:storage_blocks/tungsten')
    etiqueta(f'c/tags/{t}/glass_blocks.json', P('cristal_base'))
etiqueta('c/tags/item/raw_materials/titanium.json', P('titanio_bruto'))
etiqueta('c/tags/item/raw_materials/tungsten.json', P('wolframio_bruto'))
etiqueta('c/tags/item/raw_materials.json', '#c:raw_materials/titanium', '#c:raw_materials/tungsten')
etiqueta('c/tags/item/ingots/titanium.json', P('lingote_titanio'))
etiqueta('c/tags/item/ingots/tungsten.json', P('lingote_wolframio'))
etiqueta('c/tags/item/ingots.json', '#c:ingots/titanium', '#c:ingots/tungsten')
etiqueta('c/tags/item/gems.json', P('olivino'))
for t, n in (('pickaxes', 'pico_titanio'), ('swords', 'espada_titanio'), ('axes', 'hacha_titanio'), ('shovels', 'pala_titanio'), ('hoes', 'azada_titanio'),
             ('head_armor', 'casco_espacial'), ('chest_armor', 'mochila_espacial'), ('leg_armor', 'pantalones_espaciales'), ('foot_armor', 'botas_espaciales')):
    etiqueta(f'minecraft/tags/item/{t}.json', P(n))


# ------------------------------------------------------------ recetas
def I(v):
    return {'tag': v[1:]} if v.startswith('#') else {'item': v if ':' in v else P(v)}


def R(n):
    return n if ':' in n else P(n)


def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()},
                               'result': {'id': R(nombre), 'count': n}})


CIR, BOB, ACE, BAT, HIE, TI = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:bateria', 'create:iron_sheet', '#c:ingots/titanium'
WO = '#c:ingots/tungsten'
forma('cohete_lunar', [' A ', 'GXG', 'CSC'], {'A': 'voltaje:bloque_acero', 'G': 'minecraft:glass', 'X': 'minecraft:saddle', 'C': 'voltaje:cohete', 'S': 'voltaje:superordenador'})
forma('cohete_marciano', ['PTP', 'GCG', 'PSP'], {'P': 'voltaje:cohete', 'T': 'bloque_titanio', 'G': 'cristal_base', 'C': 'cohete_lunar', 'S': 'voltaje:superordenador'})
forma('cohete_carga', [' X ', 'TCT', 'TPT'], {'X': CIR, 'T': TI, 'C': '#c:chests/wooden', 'P': 'voltaje:cohete'})
forma('torre_carga', ['AXA', 'HDH', 'ACA'], {'A': ACE, 'X': CIR, 'H': HIE, 'D': 'minecraft:dropper', 'C': '#c:chests/wooden'}, 'redstone', 2)
forma('casco_espacial', ['HHH', 'HGH', ' X '], {'H': HIE, 'G': 'minecraft:orange_stained_glass_pane', 'X': CIR}, 'equipment')
forma('mochila_espacial', ['BWB', 'WXW', 'WHW'], {'B': 'bombona_oxigeno', 'W': 'minecraft:white_wool', 'X': CIR, 'H': HIE}, 'equipment')
forma('pantalones_espaciales', ['WHW', 'W W', 'W W'], {'W': 'minecraft:white_wool', 'H': HIE}, 'equipment')
forma('botas_espaciales', ['W W', 'A A'], {'W': 'minecraft:white_wool', 'A': ACE}, 'equipment')
forma('bombona_oxigeno', [' P ', 'HGH', 'HHH'], {'P': 'create:fluid_pipe', 'H': HIE, 'G': 'minecraft:glass_bottle'}, 'equipment')
forma('generador_oxigeno', ['HPH', 'BXB', 'ATA'], {'H': HIE, 'P': 'create:propeller', 'B': BOB, 'X': CIR, 'A': ACE, 'T': 'create:fluid_tank'}, 'redstone')
forma('generador_gravedad', ['TBT', 'XEX', 'TAT'], {'T': TI, 'B': BOB, 'X': CIR, 'E': 'minecraft:ender_eye', 'A': 'voltaje:electroiman'}, 'redstone')
forma('generador_helio', ['TCT', 'XHX', 'TBT'], {'T': TI, 'C': 'cristal_base', 'X': CIR, 'H': 'helio3', 'B': BAT}, 'redstone')
forma('huerto_espacial', ['HLH', 'GDG', 'PXP'], {'H': HIE, 'L': 'minecraft:redstone_lamp', 'G': 'minecraft:glass', 'D': 'minecraft:dirt', 'P': 'create:fluid_pipe', 'X': CIR}, 'redstone')
forma('compuerta_esclusa', ['HQH', 'QXQ', 'HQH'], {'H': HIE, 'Q': 'panel_base', 'X': CIR}, 'redstone', 9)
forma('propulsores_espaciales', [' X ', 'TJT', 'T T'], {'T': TI, 'X': CIR, 'J': 'voltaje:jetpack'}, 'equipment')
forma('rover', ['SGC', 'TOT', 'MBM'], {'S': 'voltaje:panel_solar', 'G': 'cristal_base', 'C': CIR, 'T': TI, 'O': 'bombona_oxigeno', 'M': 'voltaje:motor_electrico', 'B': BAT})
forma('panel_base', ['HQH', 'QHQ', 'HQH'], {'H': HIE, 'Q': 'minecraft:white_concrete'}, 'building', 8)
forma('luz_base', ['HGH', 'GXG', 'HGH'], {'H': HIE, 'G': 'minecraft:glowstone_dust', 'X': 'minecraft:sea_lantern'}, 'building', 4)
forma('cristal_base', ['GHG', 'HGH', 'GHG'], {'G': 'minecraft:glass', 'H': HIE}, 'building', 8)
forma('bandera', ['IWW', 'IWW', 'I  '], {'I': 'minecraft:iron_nugget', 'W': 'minecraft:white_wool'})
forma('ladrillos_lunares', ['PP', 'PP'], {'P': 'piedra_lunar'}, 'building', 4)
forma('escaleras_ladrillos_lunares', ['L  ', 'LL ', 'LLL'], {'L': 'ladrillos_lunares'}, 'building', 4)
forma('losa_ladrillos_lunares', ['LLL'], {'L': 'ladrillos_lunares'}, 'building', 6)
forma('piedra_lunar', ['RR', 'RR'], {'R': 'regolito'}, 'building', archivo='piedra_lunar_desde_regolito')
forma('ladrillos_marcianos', ['PP', 'PP'], {'P': '#voltaje_espacio:roca_marciana'}, 'building', 4)
forma('escaleras_ladrillos_marcianos', ['L  ', 'LL ', 'LLL'], {'L': 'ladrillos_marcianos'}, 'building', 4)
forma('losa_ladrillos_marcianos', ['LLL'], {'L': 'ladrillos_marcianos'}, 'building', 6)
forma('roca_marciana', ['RR', 'RR'], {'R': 'arena_marciana'}, 'building', archivo='roca_marciana_desde_arena')
forma('roca_marciana_oscura', ['RR', 'RR'], {'R': 'arena_marciana_oscura'}, 'building', archivo='roca_marciana_oscura_desde_arena')
for de, a, n in (('piedra_lunar', 'ladrillos_lunares', 1), ('ladrillos_lunares', 'escaleras_ladrillos_lunares', 1), ('ladrillos_lunares', 'losa_ladrillos_lunares', 2),
                 ('piedra_lunar', 'escaleras_ladrillos_lunares', 1), ('piedra_lunar', 'losa_ladrillos_lunares', 2),
                 ('roca_marciana', 'ladrillos_marcianos', 1), ('ladrillos_marcianos', 'escaleras_ladrillos_marcianos', 1), ('ladrillos_marcianos', 'losa_ladrillos_marcianos', 2)):
    receta(f'{a}_cortando_{de}', {'type': 'minecraft:stonecutting', 'ingredient': I(de), 'result': {'id': P(a), 'count': n}})
forma('bloque_titanio', ['TTT', 'TTT', 'TTT'], {'T': TI}, 'building')
receta('lingote_titanio_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_titanio')], 'result': {'id': P('lingote_titanio'), 'count': 9}})
forma('bloque_wolframio', ['TTT', 'TTT', 'TTT'], {'T': WO}, 'building')
receta('lingote_wolframio_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_wolframio')], 'result': {'id': P('lingote_wolframio'), 'count': 9}})
# el traje blindado: la misma pieza, con todo lo que llevara, que además ya no se quema y dura como la netherita
for n, dura in (('casco_espacial', 407), ('mochila_espacial', 592), ('pantalones_espaciales', 555), ('botas_espaciales', 481)):
    receta(f'{n}_blindado', {'type': 'minecraft:smithing_transform', 'template': I('olivino'), 'base': I(n), 'addition': I(WO),
                             'result': {'id': P(n), 'count': 1, 'components': {P('blindado'): True, 'minecraft:max_damage': dura, 'minecraft:fire_resistant': {}}}})
PALO = {'T': TI, 'S': 'minecraft:stick'}
forma('pico_titanio', ['TTT', ' S ', ' S '], PALO, 'equipment')
forma('espada_titanio', ['T', 'T', 'S'], PALO, 'equipment')
forma('hacha_titanio', ['TT', 'TS', ' S'], PALO, 'equipment')
forma('pala_titanio', ['T', 'S', 'S'], PALO, 'equipment')
forma('azada_titanio', ['TT', ' S', ' S'], PALO, 'equipment')
# la estación: todos los módulos salen de un nudo, y cuestan por lo menos lo que llevan dentro
forma('casco_estacion', ['HWH', 'WQW', 'HWH'], {'H': HIE, 'W': 'minecraft:white_wool', 'Q': 'panel_base'}, 'building', 16)
forma('lamina_dorada', ['OHO', 'HOH', 'OHO'], {'O': 'minecraft:gold_nugget', 'H': HIE}, 'building', 16)
forma('viga_estacion', ['HIH', 'I I', 'HIH'], {'H': HIE, 'I': 'minecraft:iron_bars'}, 'building', 8)
forma('puerto_acoplamiento', ['QCQ', 'CXC', 'QCQ'], {'Q': 'casco_estacion', 'C': 'compuerta_esclusa', 'X': CIR})
forma('modulo_nudo', ['QPQ', 'POP', 'QTQ'], {'Q': 'casco_estacion', 'P': 'puerto_acoplamiento', 'O': 'generador_oxigeno', 'T': 'bloque_titanio'})
forma('modulo_vivienda', ['BNB', 'BMB', 'ATA'], {'B': '#minecraft:beds', 'N': 'voltaje:nevera', 'M': 'modulo_nudo', 'A': 'minecraft:barrel', 'T': 'minecraft:crafting_table'})
forma('modulo_invernadero', ['UGU', 'GMG', 'UGU'], {'U': 'huerto_espacial', 'G': 'cristal_base', 'M': 'modulo_nudo'})
forma('modulo_solar', ['SSS', 'SMS', 'SSS'], {'S': 'voltaje:panel_solar_gigante', 'M': 'modulo_nudo'})
forma('modulo_cupula', ['GGG', 'GMG', 'GGG'], {'G': 'cristal_base', 'M': 'modulo_nudo'})
forma('modulo_atraque', ['SLS', 'SMS', 'SSS'], {'S': 'voltaje:suelo_plataforma', 'L': 'voltaje:plataforma_lanzamiento', 'M': 'modulo_nudo'})
forma('bloque_quitina', ['QQ', 'QQ'], {'Q': 'quitina'}, 'building')
receta('quitina_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_quitina')], 'result': {'id': P('quitina'), 'count': 4}})
forma('pistola_gravedad', ['TB ', 'CRX', ' QA'], {'T': TI, 'B': 'bioluz', 'C': 'voltaje:electroiman', 'R': 'corazon_reina', 'X': 'voltaje:superordenador', 'Q': 'bloque_quitina', 'A': BAT}, 'equipment')
for metal, ingles in (('titanio', 'titanium'), ('wolframio', 'tungsten')):
    for de, corto in ((f'#c:ores/{ingles}', 'mena'), (f'{metal}_bruto', 'bruto')):
        for tipo, t in (('smelting', 200), ('blasting', 100)):
            receta(f'lingote_{metal}_{tipo}_{corto}', {'type': f'minecraft:{tipo}', 'category': 'misc', 'cookingtime': t, 'experience': 1.0, 'ingredient': I(de),
                                                       'result': {'id': P(f'lingote_{metal}')}})
for tipo, t in (('smelting', 200), ('blasting', 100)):
    receta(f'cristal_{tipo}_regolito', {'type': f'minecraft:{tipo}', 'category': 'blocks', 'cookingtime': t, 'experience': 0.1, 'ingredient': [I('regolito'), I('regolito_oscuro'), I('arena_marciana'), I('arena_marciana_oscura')],
                                        'result': {'id': 'minecraft:glass'}})
for metal, ingles, piedra in (('titanio', 'titanium', 'piedra_lunar'), ('wolframio', 'tungsten', 'roca_marciana')):
    receta(f'mena_{metal}_triturada', {'type': 'create:crushing', 'ingredients': [I(f'#c:ores/{ingles}')], 'processing_time': 300, 'results': [
        {'id': P(f'{metal}_bruto')}, {'chance': 0.75, 'id': P(f'{metal}_bruto')}, {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': P(piedra)}]})

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
ESTAR = lambda sitio: {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'structures': sitio}}}]}}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'cohete_lunar', 'task', ('Voltaje: Espacio', 'Voltaje: Space'), ('Un pequeño paso para ti', 'One small step for you'), {'trigger': 'minecraft:tick'}),
    ('traje', 'root', 'casco_espacial', 'task', ('Listo para salir', 'Suited Up'), ('Consigue las cuatro piezas del traje espacial', 'Get all four pieces of the space suit'),
     TENER('casco_espacial', 'mochila_espacial', 'pantalones_espaciales', 'botas_espaciales')),
    ('cohete', 'root', 'cohete_lunar', 'task', ('No es para satélites', 'Not for Satellites'), ('Fabrica un cohete lunar', 'Craft a Moon rocket'), TENER('cohete_lunar')),
    ('luna', 'cohete', 'regolito', 'goal', ('El águila ha aterrizado', 'The Eagle Has Landed'), ('Pósate en la Luna', 'Land on the Moon'), JUEGO),
    ('bandera', 'luna', 'bandera', 'task', ('Esto es mío', 'This Is Mine'), ('Planta una bandera en la Luna', 'Plant a flag on the Moon'), JUEGO),
    ('vuelta', 'luna', 'minecraft:grass_block', 'goal', ('Hogar, dulce hogar', 'Home Sweet Home'), ('Vuelve de la Luna de una pieza', 'Come back from the Moon in one piece'), JUEGO),
    ('titanio', 'luna', 'lingote_titanio', 'task', ('Duro y ligero', 'Hard and Light'), ('Consigue un lingote de titanio', 'Get a titanium ingot'), TENER('lingote_titanio')),
    ('esclusa', 'traje', 'compuerta_esclusa', 'task', ('Primero una y luego la otra', 'One Door at a Time'), ('Sal de la base por una esclusa sin perder aire', 'Leave your base through an airlock without losing air'), JUEGO),
    ('huerto', 'traje', 'huerto_espacial', 'task', ('Agricultura de altura', 'High-Altitude Farming'), ('Planta algo en un Huerto espacial', 'Plant something in a Space Garden'), JUEGO),
    ('propulsores', 'titanio', 'propulsores_espaciales', 'task', ('Paseo espacial', 'Spacewalk'), ('Vuela con los propulsores del traje', 'Fly with the suit thrusters'), JUEGO),
    ('rover', 'titanio', 'rover', 'goal', ('De paseo por los cráteres', 'Crater Cruise'), ('Conduce un Rover por la Luna', 'Drive a Rover on the Moon'), JUEGO),
    ('helio', 'luna', 'helio3', 'task', ('El combustible del futuro', 'Fuel of the Future'), ('Encuentra helio-3 en una geoda de la Luna', 'Find helium-3 in a Moon geode'), TENER('helio3')),
    ('base_lunar', 'luna', 'panel_base', 'goal', ('¿Hay alguien?', 'Anybody Here?'), ('Entra en una base abandonada de la Luna', 'Enter an abandoned Moon base'),
     ESTAR(ID)),
    ('carga', 'luna', 'cohete_carga', 'task', ('Mensajería espacial', 'Space Delivery'), ('Manda un cohete de carga a otra torre', 'Send a cargo rocket to another tower'), JUEGO),
    ('cohete_marciano', 'titanio', 'cohete_marciano', 'task', ('Uno más grande', 'We Need a Bigger Rocket'), ('Fabrica el cohete marciano', 'Craft the Mars rocket'), TENER('cohete_marciano')),
    ('marte', 'cohete_marciano', 'arena_marciana', 'goal', ('El planeta rojo', 'The Red Planet'), ('Pósate en Marte', 'Land on Mars'), JUEGO),
    ('tormenta', 'marte', 'arena_marciana_oscura', 'task', ('No se ve nada', 'Zero Visibility'), ('Sal en mitad de una tormenta de polvo', 'Be outside in the middle of a dust storm'), JUEGO),
    ('wolframio', 'marte', 'lingote_wolframio', 'task', ('Más duro que nada', 'Tough as Tungsten'), ('Consigue un lingote de wolframio', 'Get a tungsten ingot'), TENER('lingote_wolframio')),
    ('blindado', 'wolframio', 'casco_espacial', 'challenge', ('Hombre de hierro', 'Man of Tungsten'), ('Blinda las cuatro piezas del traje espacial', 'Plate all four pieces of the space suit'),
     {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': P(i), 'components': {P('blindado'): True}} for i in ('casco_espacial', 'mochila_espacial', 'pantalones_espaciales', 'botas_espaciales')]}}),
    ('colonia', 'marte', 'ladrillos_marcianos', 'goal', ('Los primeros marcianos', 'The First Martians'), ('Entra en la colonia abandonada de Marte', 'Enter the abandoned Mars colony'), ESTAR(COLONIA)),
    ('orbita', 'luna', 'casco_estacion', 'goal', ('La casa sobre el mundo', 'Home Above the World'), ('Llega a la estación espacial', 'Reach the space station'),
     {'trigger': 'minecraft:changed_dimension', 'conditions': {'to': P('orbita')}}),
    ('modulo', 'orbita', 'modulo_nudo', 'task', ('Con vistas', 'Room with a View'), ('Despliega un módulo nuevo en la estación', 'Deploy a new module on the station'), JUEGO),
    ('salto_orbital', 'orbita', 'minecraft:feather', 'challenge', ('Desde muy arriba', 'The Long Way Down'), ('Salta de la estación y llega vivo a la Tierra', 'Jump off the station and reach the ground alive'), JUEGO),
    ('selenita', 'luna', 'quitina', 'task', ('No estamos solos', 'We Are Not Alone'), ('Vence a un selenita en las cuevas de la Luna', 'Defeat a selenite in the caves of the Moon'),
     {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'type': P('selenita')}}]}}),
    ('reina', 'selenita', 'corazon_reina', 'challenge', ('Larga vida a la reina', 'Long Live the Queen'), ('Vence a la reina de los selenitas en su cráter', 'Defeat the selenite queen in her crater'), JUEGO),
    ('pistola_gravedad', 'reina', 'pistola_gravedad', 'goal', ('Que la fuerza te acompañe', 'Heavy Lifting'), ('Levanta algo con la pistola de gravedad', 'Lift something with the gravity gun'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False},
         'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/piedra_lunar.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
for k, v in {
    'itemGroup.voltaje_espacio': ('Voltaje: Espacio', 'Voltaje: Space'),
    'block.regolito': ('Regolito', 'Regolith'), 'block.regolito_oscuro': ('Regolito oscuro', 'Dark Regolith'), 'block.piedra_lunar': ('Piedra lunar', 'Moon Stone'),
    'block.ladrillos_lunares': ('Ladrillos lunares', 'Moon Stone Bricks'), 'block.escaleras_ladrillos_lunares': ('Escaleras de ladrillos lunares', 'Moon Stone Brick Stairs'),
    'block.losa_ladrillos_lunares': ('Losa de ladrillos lunares', 'Moon Stone Brick Slab'), 'block.hielo_lunar': ('Hielo lunar', 'Moon Ice'),
    'block.mena_titanio': ('Mena de titanio', 'Titanium Ore'), 'block.mena_hierro_lunar': ('Mena de hierro lunar', 'Moon Iron Ore'), 'block.mena_litio_lunar': ('Mena de litio lunar', 'Moon Lithium Ore'),
    'block.roca_helio': ('Roca de helio', 'Helium Rock'), 'block.cristal_helio': ('Cristal de helio-3', 'Helium-3 Cluster'), 'block.roca_meteorito': ('Roca de meteorito', 'Meteorite Rock'),
    'block.bloque_titanio': ('Bloque de titanio', 'Block of Titanium'), 'block.panel_base': ('Panel de base espacial', 'Space Base Panel'), 'block.luz_base': ('Luz de base espacial', 'Space Base Light'),
    'block.cristal_base': ('Cristal de base espacial', 'Space Base Glass'), 'block.bandera': ('Bandera espacial', 'Space Flag'),
    'block.generador_oxigeno': ('Generador de oxígeno', 'Oxygen Generator'), 'block.generador_gravedad': ('Generador de gravedad', 'Gravity Generator'),
    'block.generador_helio': ('Generador de helio-3', 'Helium-3 Generator'),
    'block.huerto_espacial': ('Huerto espacial', 'Space Garden'), 'block.compuerta_esclusa': ('Compuerta de esclusa', 'Airlock Door'),
    'item.rover': ('Rover lunar', 'Moon Rover'), 'entity.rover': ('Rover lunar', 'Moon Rover'), 'item.propulsores_espaciales': ('Propulsores del traje', 'Suit Thrusters'),
    'item.cohete_lunar': ('Cohete lunar', 'Moon Rocket'), 'item.casco_espacial': ('Casco espacial', 'Space Helmet'), 'item.mochila_espacial': ('Mochila espacial', 'Space Pack'),
    'item.pantalones_espaciales': ('Pantalones espaciales', 'Space Leggings'), 'item.botas_espaciales': ('Botas espaciales', 'Space Boots'), 'item.bombona_oxigeno': ('Bombona de oxígeno', 'Oxygen Tank'),
    'item.titanio_bruto': ('Titanio en bruto', 'Raw Titanium'), 'item.lingote_titanio': ('Lingote de titanio', 'Titanium Ingot'), 'item.helio3': ('Helio-3', 'Helium-3'),
    'item.pico_titanio': ('Pico de titanio', 'Titanium Pickaxe'), 'item.espada_titanio': ('Espada de titanio', 'Titanium Sword'), 'item.hacha_titanio': ('Hacha de titanio', 'Titanium Axe'),
    'item.pala_titanio': ('Pala de titanio', 'Titanium Shovel'), 'item.azada_titanio': ('Azada de titanio', 'Titanium Hoe'),
    'entity.cohete_lunar': ('Cohete lunar', 'Moon Rocket'), 'entity.meteorito_lunar': ('Meteorito', 'Meteorite'),
    'biome.mar_lunar': ('Mar lunar', 'Lunar Mare'), 'biome.tierras_altas': ('Tierras altas de la Luna', 'Lunar Highlands'),
    'subtitles.despegue': ('Un cohete se prepara para despegar', 'Rocket about to launch'), 'subtitles.motor_cohete': ('Rugen los motores de un cohete', 'Rocket engines roar'),
    'subtitles.aterrizaje': ('Un cohete se posa', 'Rocket lands'), 'subtitles.cuenta_cohete': ('Cuenta atrás', 'Countdown'), 'subtitles.aire': ('Sale aire', 'Air hisses'),
    'subtitles.poco_aire': ('Suena la alarma del traje', 'Suit alarm'), 'subtitles.gravedad': ('Zumba un generador de gravedad', 'Gravity generator hums'),
    'subtitles.helio': ('Zumba un generador de helio-3', 'Helium-3 generator hums'), 'subtitles.meteorito': ('Cae un meteorito', 'Meteorite hits'),
    'block.arena_marciana': ('Arena marciana', 'Martian Sand'), 'block.arena_marciana_oscura': ('Arena marciana oscura', 'Dark Martian Sand'), 'block.roca_marciana': ('Roca marciana', 'Martian Rock'),
    'block.roca_marciana_clara': ('Roca marciana clara', 'Pale Martian Rock'), 'block.roca_marciana_oscura': ('Roca marciana oscura', 'Dark Martian Rock'),
    'block.ladrillos_marcianos': ('Ladrillos marcianos', 'Martian Bricks'), 'block.escaleras_ladrillos_marcianos': ('Escaleras de ladrillos marcianos', 'Martian Brick Stairs'),
    'block.losa_ladrillos_marcianos': ('Losa de ladrillos marcianos', 'Martian Brick Slab'), 'block.hielo_seco': ('Hielo seco', 'Dry Ice'), 'block.mena_hematites': ('Mena de hematites', 'Hematite Ore'),
    'block.mena_wolframio': ('Mena de wolframio', 'Tungsten Ore'), 'block.mena_olivino': ('Mena de olivino', 'Olivine Ore'), 'block.bloque_wolframio': ('Bloque de wolframio', 'Block of Tungsten'),
    'block.torre_carga': ('Torre de carga', 'Cargo Tower'), 'item.wolframio_bruto': ('Wolframio en bruto', 'Raw Tungsten'), 'item.lingote_wolframio': ('Lingote de wolframio', 'Tungsten Ingot'),
    'item.olivino': ('Olivino', 'Olivine'), 'item.cohete_marciano': ('Cohete marciano', 'Mars Rocket'), 'entity.cohete_marciano': ('Cohete marciano', 'Mars Rocket'),
    'item.cohete_carga': ('Cohete de carga', 'Cargo Rocket'), 'entity.cohete_carga': ('Cohete de carga', 'Cargo Rocket'),
    'item.casco_espacial_blindado': ('Casco espacial blindado', 'Plated Space Helmet'), 'item.mochila_espacial_blindado': ('Mochila espacial blindada', 'Plated Space Pack'),
    'item.pantalones_espaciales_blindado': ('Pantalones espaciales blindados', 'Plated Space Leggings'), 'item.botas_espaciales_blindado': ('Botas espaciales blindadas', 'Plated Space Boots'),
    'biome.dunas_marcianas': ('Dunas de Marte', 'Martian Dunes'), 'biome.mesetas_marcianas': ('Mesetas de Marte', 'Martian Mesas'), 'biome.canon_marciano': ('Cañón de Marte', 'Martian Canyon'),
    'biome.volcan_marciano': ('Volcán de Marte', 'Martian Volcano'), 'biome.hielos_marcianos': ('Hielos de Marte', 'Martian Ice Fields'), 'subtitles.viento_marte': ('Sopla el viento de Marte', 'Martian wind howls'),
    'block.casco_estacion': ('Casco de la estación', 'Station Hull'), 'block.lamina_dorada': ('Lámina dorada', 'Gold Foil'), 'block.viga_estacion': ('Viga de la estación', 'Station Truss'),
    'block.puerto_acoplamiento': ('Puerto de acoplamiento', 'Docking Port'), 'block.resina_alienigena': ('Resina alienígena', 'Alien Resin'), 'block.bioluz': ('Bioluz', 'Bioluminescent Pod'),
    'block.bloque_quitina': ('Bloque de quitina', 'Block of Chitin'), 'block.huevo_alienigena': ('Huevo alienígena', 'Alien Egg'), 'block.capullo_real': ('Capullo real', 'Royal Cocoon'),
    'item.modulo_nudo': ('Módulo: nudo', 'Module: Node'), 'item.modulo_vivienda': ('Módulo: vivienda', 'Module: Quarters'), 'item.modulo_invernadero': ('Módulo: invernadero', 'Module: Greenhouse'),
    'item.modulo_solar': ('Módulo: paneles solares', 'Module: Solar Wings'), 'item.modulo_cupula': ('Módulo: cúpula', 'Module: Cupola'), 'item.modulo_atraque': ('Módulo: atraque', 'Module: Docking Bay'),
    'item.quitina': ('Quitina', 'Chitin'), 'item.gelatina_lunar': ('Gelatina lunar', 'Moon Jelly'), 'item.corazon_reina': ('Corazón de la reina', "Queen's Heart"),
    'item.pistola_gravedad': ('Pistola de gravedad', 'Gravity Gun'), 'item.larva_selenita_spawn_egg': ('Huevo de larva selenita', 'Selenite Larva Spawn Egg'),
    'item.selenita_spawn_egg': ('Huevo de selenita', 'Selenite Spawn Egg'), 'item.reina_selenita_spawn_egg': ('Huevo de reina selenita', 'Selenite Queen Spawn Egg'),
    'entity.larva_selenita': ('Larva selenita', 'Selenite Larva'), 'entity.selenita': ('Selenita', 'Selenite'), 'entity.reina_selenita': ('Reina de los selenitas', 'Selenite Queen'),
    'entity.acido_selenita': ('Ácido', 'Acid'), 'biome.orbita': ('Órbita de la Tierra', 'Earth Orbit'),
    'subtitles.selenita': ('Chasquea un selenita', 'Selenite clicks'), 'subtitles.selenita_dano': ('Chilla un selenita', 'Selenite shrieks'), 'subtitles.reina_rugido': ('Ruge la reina', 'Selenite queen roars'),
    'subtitles.escupir': ('Escupen ácido', 'Acid spits'), 'subtitles.rayo_gravedad': ('Zumba una pistola de gravedad', 'Gravity gun hums'), 'subtitles.lanzar_gravedad': ('Dispara una pistola de gravedad', 'Gravity gun launches'),
    'subtitles.compuerta': ('Se mueve una compuerta', 'Airlock door slides'), 'subtitles.propulsor': ('Soplan unos propulsores', 'Thrusters puff'), 'subtitles.rover': ('Zumba un rover', 'Rover hums'),
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[k if tipo == 'itemGroup' else f'{tipo}.{MOD}.{resto}'] = v

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'cohete_lunar': ('To the Moon by rocket', [
        'The rocket leaves from the Launch Pad from Voltaje: the one for satellites, 3x3 blocks',
        'Right-click with the rocket to place it on top. It needs open sky',
        'It fills up with gasoline from the pad by itself. It holds 12,000 mB, and each trip uses 5,000',
        'Right-click to get in: there are two seats. The left and right keys choose the Moon or the space station, and the jump key starts the countdown',
        'Stand back: the engine fire burns. At the very top, the rocket reaches the Moon',
        'On the way down it brakes by itself, and you choose where to land with the movement keys. To come back, press jump again',
        'Sneak and right-click puts it in your inventory with its gasoline']),
    'traje_espacial': ('The space suit and oxygen', [
        'There is no air on the Moon. You need all four pieces of the suit to breathe',
        'The pack holds 15 minutes of oxygen. What is left shows on screen, and it warns you when it is low',
        'An Oxygen Tank gives 10 more minutes: right-click with it in your hand',
        'You weigh six times less there: you jump very high and fall slowly, without getting hurt',
        'It also works underwater. It refills wherever the air of an Oxygen Generator reaches']),
    'generador_oxigeno': ('Breathing at your base with the Oxygen Generator', [
        'It needs energy, and water or ice. On the Moon there is ice in caves and at the bottom of deep craters',
        'In the open it only makes a small bubble, up to 6 blocks',
        'In a closed space it fills the whole room with air, whatever its shape',
        'Inside you can breathe without the suit, and the suits and tanks you carry fill up by themselves',
        'Each generator fills 200 blocks of air. If your base is bigger, add more: they share it out',
        'Rooms joined by closed doors count together. Cables and pipes can go through the walls',
        'If you leave a door to the outside open, or there is a hole, the air escapes in 10 seconds. To go out without losing any, use Airlock Doors',
        'Its screen shows how many blocks there are to fill, how many generators are missing and where the air is leaking',
        'It also protects your base from meteorites: they burn up as they get close']),
    'generador_gravedad': ('Change how much you weigh with the Gravity Generator', [
        'With energy it changes gravity in the whole closed room it is in, right to the corners. Outside you notice nothing',
        'In the open, or if you choose Sphere on its screen, it reaches up to 24 blocks around it. You can choose between four gravities',
        'Normal: on the Moon, to walk around your base like at home',
        'Lunar: on Earth, to jump really high',
        'Zero: you float. Jump takes you up and sneak takes you down',
        'Heavy: nobody can jump, and falling hurts more. Monsters too']),
    'generador_helio': ('Lots of energy from helium-3', [
        'Helium-3 grows as crystals inside the turquoise geodes under the surface of the Moon',
        'One crystal gives 2,500 FE/t for a minute: 3 million FE. Hoppers can feed it too',
        'It sends the energy to cables and to whatever touches it, and stores 4 million',
        'No smoke and no radiation. When its battery is full, it does not use crystals']),
    'compuerta_esclusa': ('Leaving the base without losing air: the airlock', [
        'Place Airlock Doors like a wall: a rectangle 2 to 5 blocks high and up to 5 wide. All together they are one door',
        'Place another one facing it, 10 blocks away at most, with a closed chamber in between',
        'They open by themselves when you come close: walk into the chamber',
        'The first one closes, steam comes out, and only then the other one opens. They are never both open',
        'The light above tells you: green, free; amber, wait; red, the other one is open',
        'Sneak and right-click to choose: opens by itself, only with a click or redstone, locked, or Interior: a plain door between two rooms with air']),
    'huerto_espacial': ('Oxygen from plants with the Space Garden', [
        'Right-click with wheat seeds, carrots, potatoes or beetroot seeds to plant them',
        'With energy and a plant it makes air for 100 blocks of the closed room it is in. It uses no water',
        'It adds up with other gardens and with Oxygen Generators',
        'When the plant is ripe it harvests and replants it by itself. Collect it on its screen or with a hopper']),
    'rover': ('Driving on the Moon with the Rover', [
        'The Rover seats two and has air inside: you do not need the suit',
        'It climbs one-block steps by itself, and the jump key gives it a boost to clear craters',
        'The panel on the roof charges it with sunlight. The Charging Post from Voltaje charges it too',
        'The air lasts half an hour for one person. It refills wherever there is air, or with an Oxygen Tank',
        'Sneak and right-click opens the trunk. Hit it to pick it up with everything inside']),
    'propulsores': ('Flying in space with the suit thrusters', [
        'With the space pack on, right-click with the thrusters to fit them to it',
        'The pack now holds energy: charge it like any electric item',
        'Jump twice to fly. With low gravity they use four times less']),
    'cohete_marciano': ('To Mars on the big rocket', [
        'The Mars rocket also leaves from the Launch Pad. It holds 40,000 mB of gasoline',
        'It has four seats. Inside, the left and right keys choose where to go: the station, the Moon or Mars',
        'Two boosters help it leave Earth: halfway up they drop off and fall. The pad gives it new ones when it comes back',
        'Sneak and right-click opens the hold: 54 slots. Hit it to pick it up with everything inside']),
    'torre_carga': ('Send items on their own with the cargo rocket', [
        'Place the Cargo Tower right next to a Launch Pad, with the cargo rocket on top',
        'Whatever you put in it, by hand, with hoppers or with tubes, goes into the rocket. It uses energy',
        'On its screen you give it a name, choose which other tower it goes to, and when it leaves',
        'It flies there on its own, even if nobody is there. The other tower unloads it, and hoppers take it from there',
        'It needs a tower and a pad at each end, and gasoline for the trip back']),
    'marte': ('What is on Mars', [
        'You weigh a third of what you do on Earth, and there is no air either: do not forget the suit',
        'Tungsten is only found there: deep down and in the volcanoes. Olivine and lots of iron too',
        'With olivine and tungsten you plate your suit on a smithing table: it protects like netherite',
        'Every so often a dust storm arrives: you can barely see, the wind pushes you and solar panels stop',
        'Look for the abandoned colony and the crashed probes. There is ice for your oxygen under the sand']),
    'estacion': ('Building your space station', [
        'The station waits for you in orbit: in the rocket, choose to go there with the left and right keys. It has air, power and a launch pad',
        'It grows from its Docking Ports. You can also place new ports on any wall',
        'Right-click with a module and it unfolds outwards on its own. When it is done, the way opens',
        'Each module brings its own oxygen, and takes power from the previous one through a cable along the bottom',
        'This is the node, with three more ports. There are five others: quarters, greenhouse, solar wings, cupola and docking bay',
        'You weigh nothing there: jump takes you up and sneak takes you down. A Gravity Generator fixes that',
        'If you drift too far down, Earth pulls you in: you cross the atmosphere on fire and fall from the sky']),
    'selenitas': ('Who lives on the Moon', [
        'Selenites live in the caves of the Moon. Larvae leap to bite, and the big ones slash and spit acid',
        'Their nests are lined with resin and hold a barrel or two. Break an egg without silk touch and a larva may come out',
        'They drop chitin and moon jelly: eating it lets you see in the dark and fall slowly',
        'Some craters hide a huge nest with a royal cocoon in the middle. Get close and it wakes up',
        'The queen! She leaps, calls her larvae and spits bursts of acid. At half health she goes berserk: wear the plated suit',
        "She drops the Queen's Heart, used to make the Gravity Gun"]),
    'pistola_gravedad': ('Lifting things with the Gravity Gun', [
        'Hold right-click to lift a creature, an item or a block, and carry it through the air',
        'Left-click launches it. Blocks too: they hit monsters really hard',
        'It uses energy while it holds something: charge it like any electric item']),
    'cinturon': ('The asteroid belt', [
        'Beyond Mars there are thousands of floating rocks. The Mars rocket takes you to a mining post for 12,000 mB. There is no air and no gravity',
        'Some are carbon, with diamonds; some are metal, with iron, gold and platinum; and some are ice, with water and helium-3',
        'At the centre of the biggest ones there is iridium, the rarest metal of all. It needs a diamond pickaxe',
        'Beware of the mining drones: they are still working and want nobody in their mine. When their eye turns red, they are about to shoot',
        'The exploration scanner also finds a broken freighter, full of platinum']),
    'nave_minera': ('Mining asteroids with the mining ship', [
        'The Mining ship flies where you look, and carries its own air. Jump goes up and sprint goes down',
        'Left click fires two lasers that dig a 3x3 tunnel. Everything goes straight into its 54-slot hold',
        'Its scanner marks nearby ores, even inside the rock',
        'It works on Earth too, but away from space it uses more energy and climbs slowly. It charges at a Charging post',
        'Fix it with titanium ingots, and hit it to pick it up with everything inside']),
    'terraformador': ('Turning Mars green', [
        'The Terraformer takes 3x3 blocks and is 7 tall, and it only works on Mars. It is placed all at once',
        'It needs energy, water (or ice) and plants: leaves, seeds, food or bone meal. Cables, pipes and hoppers work on any side',
        'It changes the ground from the inside out: grass, flowers, trees and lakes appear, and animals arrive. It reaches 48 blocks all around',
        'In the green zone you can breathe without a suit while it has energy: 500 FE/t. If it stops, the green stays, but the air does not',
        'On its screen you choose how far it goes, and whether you want lakes and trees. It never touches your buildings']),
    'portal_estelar': ('Walking from world to world', [
        'The Star Portal joins two places, whatever world they are in. Put one on each side: the recipe gives two',
        'Open it from its screen: give it a name, choose the destination and press Open. Redstone opens and closes it too',
        'Opening it costs 5 million FE, and then 5,000 FE/t. The caller pays for everything: the other one needs no energy',
        'When it opens, a wave bursts out and hurts a lot: do not stand in front',
        'Cross it walking, riding something or throwing items: everything comes out in front of the other one. The water has the colour of the world behind it',
        'It closes by itself after 45 seconds, or whenever you want. If you take someone to a world without air, make them wear the suit']),
    'europa': ('Europa, the ice moon', [
        'Europa is a moon of Jupiter made of ice. The Mars rocket gets you there: it uses 20,000 mB, so leave with a full tank to be able to come back',
        'Next to the reddish cracks there are geysers. When they smoke, they are about to blow',
        'Stand on top and you will be launched. With so little gravity, the fall will not hurt',
        'The ice is about 30 blocks thick, and below it there is a whole ocean. Get in through the open cracks, melting it with the bathyscaphe, or digging',
        'There are abandoned bases too: a hut with a shaft that goes down to the water. The exploration scanner finds them']),
    'batiscafo': ('Diving into the ocean by bathyscaphe', [
        'The Bathyscaphe carries two people with air inside, and withstands any pressure',
        'It goes where you look. The jump key goes up and the sprint key goes down',
        'It melts the ice in front of it: that is how you cross the crust down to the sea',
        'Left-click fires an electric harpoon, and its sonar shows what swims within 64 blocks',
        "Charge it at Voltaje's Charging Post, or on top of a hydrothermal vent",
        'Bites crack its hull: repair it with titanium ingots. Hit it to pick it up']),
    'generador_hidrotermal': ('Energy from the sea floor', [
        "On Europa's sea floor there are vents: chimneys of boiling water surrounded by tube worms. They burn, and cannot be carried away",
        'Place a Hydrothermal Generator on top: with water next to it, it gives 800 FE/t forever, using nothing. When dry, 200',
        'The energy goes out through cables, and it stores a little just in case',
        'In the mud there are metal nodules: mine them for iron, copper, gold, titanium and even tungsten',
        'And in the rock, abyssal crystals. You can see them from afar because they glow']),
    'oceano_europa': ("The dangers of Europa's ocean", [
        'Pressure crushes you. Without a suit you withstand 10 blocks below the ice, and with the space suit, 45',
        'With the Abyssal Visor on your helmet you can go all the way down, and see in the dark too. The plated suit also holds',
        'Jellyfish drop glowing essence, but they sting if you touch them without a suit. The abyssal angler bites, and hard',
        'In open water, give an abyssal crystal to a Sonar Beacon. At the fifth ping, the owner of the ocean answers',
        'The Leviathan! It charges, releases shocks and opens whirlpools. It opens its mouth as a warning: that is where it hurts most',
        'It drops its heart, its scales and a trident that launches you through the water']),
    'venus': ('Venus, the oven', [
        'You reach Venus with the Mars Rocket: it uses 18,000 mB and leaves you in a city floating above the clouds. You can breathe there',
        'Down below it is 465 degrees. With the space suit you last half a minute, and on cracked rock, a lot less',
        'At a smithing table, give each piece a Thermal Plate with a bismuth crystal. With all four you last ten minutes',
        'The crystals come from geodes and bismuth ore. In the cities you pay with them',
        'Some rocks have legs: slag crabs open up when you get close',
        'A Cold Capsule hurts them a lot, cools your suit and puts out the lava around you']),
    'cabrestante': ('Going down in the gondola', [
        'The Winch goes on an edge, with a drop of at least 4 blocks in front of it',
        'It hangs its own gondola. It fits four, and it is a closed place: no acid, no heat',
        "The jump key starts it, and stops it again. You can also control it from the winch's screen",
        'The cable reaches the ground, even 200 blocks below. While moving it uses 120 FE/t',
        'It works in any world: use it as a lift for a ravine or a mine']),
    'corazon_ciudad': ('A city in the clouds', [
        'The City Heart gives air and a good temperature around it, with no walls and on any planet',
        'Choose how far it reaches on its screen: 64 blocks at most. The further, the more energy',
        'The Cloud Condenser, outdoors and high up on Venus, gives water, sulfur and sometimes plankton',
        'The water flows into the tank below it, or out through pipes. The sulfur, through hoppers or tubes',
        'It also gives water on Earth, between heights 180 and 210']),
    'globo_venusiano': ('A ride through the clouds', [
        'The Balloon fits two. Charge it at a Charging Post, and hit it to pick it up',
        'Jumping lights the burner and goes up; the sprint key goes down. The walking keys take it where you look',
        "Venus's air is so thick that it floats by itself, even without energy. On Earth it does not",
        'Mantas glide above the clouds. Feed them plankton until they trust you',
        'And with a saddle you can ride them: they fly where you look and use nothing']),
    'la_luna': ('What is on the Moon', [
        'Titanium is only found there. It makes tools better than diamond ones, and the parts of space machines',
        'There is iron and lithium too, much more than on Earth',
        'Meteorites rain down now and then: take cover. Where they land they leave a rock with minerals',
        'And do not leave without planting your flag. Use a dye to change its colour',
        'Look for abandoned bases: they hold suits, oxygen and titanium']),
}
java = open(os.path.join(JAVA, 'ponder', 'EspacioPonderScenes.java'), encoding='utf-8').read()
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = [a or b for a, b in re.findall(r'texto(?:Moviendo)?\(scene, "((?:[^"\\]|\\.)*)"|\.text\("((?:[^"\\]|\\.)*)"\)', cuerpo)]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = par

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

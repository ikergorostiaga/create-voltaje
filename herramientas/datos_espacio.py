"""Datos de Voltaje: Espacio: la dimensión de la Luna, botín, etiquetas, recetas, logros y traducciones (con los textos de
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
VACIO = {k: [] for k in ('ambient', 'axolotls', 'creature', 'misc', 'monster', 'underground_water_creature', 'water_ambient', 'water_creature')}
PASOS = [[], [P('roca_suelta')], [P('geoda_helio')], [], [], [], [P('mena_titanio'), P('mena_titanio_honda'), P('mena_hierro_lunar'), P('mena_litio_lunar'), P('hielo_lunar')], [], [], [], []]
for n in ('mar_lunar', 'tierras_altas'):
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'fog_color': 0, 'sky_color': 0, 'water_color': 4159204, 'water_fog_color': 329011},
        'carvers': {'air': [P('cueva_lunar')]}, 'features': PASOS, 'spawners': VACIO, 'spawn_costs': {}})
U = lambda a, b: {'type': 'minecraft:uniform', 'min_inclusive': a, 'max_exclusive': b}
escribir(f'{MOD}/worldgen/configured_carver/cueva_lunar.json', {'type': 'minecraft:cave', 'config': {
    'probability': 0.13, 'y': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 8}, 'max_inclusive': {'absolute': 66}},
    'yScale': U(0.3, 0.9), 'lava_level': {'above_bottom': -10}, 'replaceable': f'#{P("suelo_lunar")}',
    'horizontal_radius_multiplier': U(0.9, 1.7), 'vertical_radius_multiplier': U(0.8, 1.4), 'floor_level': U(-1.0, -0.5)}})


def mena(n, bloque_, tam, blanco, veces, altura, comun=True, feature=None):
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
etiqueta('voltaje/tags/worldgen/structure/escaner/base_lunar.json', ID)

# ------------------------------------------------------------ botín
SOBREVIVE = [{'condition': 'minecraft:survives_explosion'}]
SEDA = [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]
SIMPLES = ['regolito', 'regolito_oscuro', 'piedra_lunar', 'ladrillos_lunares', 'escaleras_ladrillos_lunares', 'hielo_lunar', 'roca_helio', 'bloque_titanio', 'panel_base',
           'luz_base', 'cristal_base', 'bandera', 'generador_oxigeno', 'generador_gravedad', 'generador_helio', 'huerto_espacial', 'compuerta_esclusa']


def cosa(n, **mas):
    return {'type': 'minecraft:item', 'name': n if ':' in n else P(n), **mas}


def cuantos(a, b):
    return {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}


for n in SIMPLES:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n)], 'conditions': SOBREVIVE}]})
escribir(f'{MOD}/loot_table/blocks/losa_ladrillos_lunares.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa('losa_ladrillos_lunares', functions=[
    {'function': 'minecraft:set_count', 'count': 2, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': P('losa_ladrillos_lunares'), 'properties': {'type': 'double'}}]},
    {'function': 'minecraft:explosion_decay'}])]}]})
SUERTE = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}
for n, da, extra in (('mena_titanio', 'titanio_bruto', []), ('mena_hierro_lunar', 'minecraft:raw_iron', [cuantos(1, 2)]), ('mena_litio_lunar', 'voltaje:litio_crudo', [cuantos(1, 2)]),
                     ('cristal_helio', 'helio3', [cuantos(2, 4)])):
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

# ------------------------------------------------------------ etiquetas
SUELOS = ['regolito', 'regolito_oscuro']
MENAS = ['mena_titanio', 'mena_hierro_lunar', 'mena_litio_lunar']
ROCAS = ['piedra_lunar', 'ladrillos_lunares', 'escaleras_ladrillos_lunares', 'losa_ladrillos_lunares', 'roca_helio', 'cristal_helio', 'roca_meteorito'] + MENAS
METALES = ['bloque_titanio', 'panel_base', 'luz_base', 'cristal_base', 'bandera', 'generador_oxigeno', 'generador_gravedad', 'generador_helio', 'huerto_espacial', 'compuerta_esclusa']
M = lambda l: [P(n) for n in l]
etiqueta(f'{MOD}/tags/block/suelo_lunar.json', *M(SUELOS + ['piedra_lunar', 'hielo_lunar'] + MENAS))
etiqueta(f'{MOD}/tags/block/polvo_lunar.json', *M(SUELOS))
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
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *M(ROCAS + METALES + ['hielo_lunar']))
etiqueta('minecraft/tags/block/mineable/shovel.json', *M(SUELOS))
etiqueta('minecraft/tags/block/needs_iron_tool.json', *M(['mena_titanio', 'roca_meteorito', 'bloque_titanio', 'cristal_helio']))
etiqueta('minecraft/tags/block/needs_stone_tool.json', *M(['mena_hierro_lunar', 'mena_litio_lunar', 'roca_helio']))
# las rocas sueltas solo se posan sobre lo que está aquí
etiqueta('minecraft/tags/block/base_stone_overworld.json', *M(SUELOS + ['piedra_lunar']))
etiqueta('minecraft/tags/block/impermeable.json', P('cristal_base'))
etiqueta('minecraft/tags/block/beacon_base_blocks.json', P('bloque_titanio'))
etiqueta('minecraft/tags/item/beacon_payment_items.json', P('lingote_titanio'))
for t in ('block', 'item'):
    etiqueta(f'minecraft/tags/{t}/stairs.json', P('escaleras_ladrillos_lunares'))
    etiqueta(f'minecraft/tags/{t}/slabs.json', P('losa_ladrillos_lunares'))
    etiqueta(f'c/tags/{t}/ores/titanium.json', P('mena_titanio'))
    etiqueta(f'c/tags/{t}/ores/iron.json', P('mena_hierro_lunar'))
    etiqueta(f'c/tags/{t}/ores/litio.json', P('mena_litio_lunar'))
    etiqueta(f'c/tags/{t}/ores.json', *M(MENAS))
    etiqueta(f'c/tags/{t}/storage_blocks/titanium.json', P('bloque_titanio'))
    etiqueta(f'c/tags/{t}/storage_blocks.json', '#c:storage_blocks/titanium')
    etiqueta(f'c/tags/{t}/glass_blocks.json', P('cristal_base'))
etiqueta('c/tags/item/raw_materials/titanium.json', P('titanio_bruto'))
etiqueta('c/tags/item/raw_materials.json', '#c:raw_materials/titanium')
etiqueta('c/tags/item/ingots/titanium.json', P('lingote_titanio'))
etiqueta('c/tags/item/ingots.json', '#c:ingots/titanium')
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
forma('cohete_lunar', [' A ', 'GXG', 'CSC'], {'A': 'voltaje:bloque_acero', 'G': 'minecraft:glass', 'X': 'minecraft:saddle', 'C': 'voltaje:cohete', 'S': 'voltaje:superordenador'})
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
for de, a, n in (('piedra_lunar', 'ladrillos_lunares', 1), ('ladrillos_lunares', 'escaleras_ladrillos_lunares', 1), ('ladrillos_lunares', 'losa_ladrillos_lunares', 2),
                 ('piedra_lunar', 'escaleras_ladrillos_lunares', 1), ('piedra_lunar', 'losa_ladrillos_lunares', 2)):
    receta(f'{a}_cortando_{de}', {'type': 'minecraft:stonecutting', 'ingredient': I(de), 'result': {'id': P(a), 'count': n}})
forma('bloque_titanio', ['TTT', 'TTT', 'TTT'], {'T': TI}, 'building')
receta('lingote_titanio_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_titanio')], 'result': {'id': P('lingote_titanio'), 'count': 9}})
PALO = {'T': TI, 'S': 'minecraft:stick'}
forma('pico_titanio', ['TTT', ' S ', ' S '], PALO, 'equipment')
forma('espada_titanio', ['T', 'T', 'S'], PALO, 'equipment')
forma('hacha_titanio', ['TT', 'TS', ' S'], PALO, 'equipment')
forma('pala_titanio', ['T', 'S', 'S'], PALO, 'equipment')
forma('azada_titanio', ['TT', ' S', ' S'], PALO, 'equipment')
for de, corto in (('#c:ores/titanium', 'mena'), ('titanio_bruto', 'bruto')):
    for tipo, t in (('smelting', 200), ('blasting', 100)):
        receta(f'lingote_titanio_{tipo}_{corto}', {'type': f'minecraft:{tipo}', 'category': 'misc', 'cookingtime': t, 'experience': 1.0, 'ingredient': I(de),
                                                   'result': {'id': P('lingote_titanio')}})
for tipo, t in (('smelting', 200), ('blasting', 100)):
    receta(f'cristal_{tipo}_regolito', {'type': f'minecraft:{tipo}', 'category': 'blocks', 'cookingtime': t, 'experience': 0.1, 'ingredient': [I('regolito'), I('regolito_oscuro')],
                                        'result': {'id': 'minecraft:glass'}})
receta('mena_titanio_triturada', {'type': 'create:crushing', 'ingredients': [I('#c:ores/titanium')], 'processing_time': 300, 'results': [
    {'id': P('titanio_bruto')}, {'chance': 0.75, 'id': P('titanio_bruto')}, {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': P('piedra_lunar')}]})

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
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
     {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'structures': ID}}}]}}),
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
        'Right-click to get in: there are two seats. The jump key starts the countdown',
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
        'Sneak and right-click to choose: opens by itself, only with a click or redstone, or locked']),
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

"""Datos de Venus (Voltaje: Espacio 0.8.0): la dimensión, los biomas, lo que crece, las ciudades, botín, etiquetas, recetas, logros y
traducciones. Primero vuelve a hacer los de los demás mundos, así que basta con lanzar este.   python3 herramientas/datos_venus.py
"""
import json
import os

from datos_espacio import (ACE, B, BAT, CIR, HIE, JUEGO, LANG, MAS, MOD, P, R, SEDA, SOBREVIVE, SUERTE, TENER, TI, U, VACIO, WO, aire, bloque, cosa, cuantos, en, entre, escribir, etiqueta,
                           forma, manchas, mena, receta, seguido, si, tirada, I, ESTAR)
from datos_asteroides import M, capa, mas
from datos_europa import no

ROCAS = ['roca_venusiana', 'roca_cuarteada', 'ladrillos_venusianos', 'escaleras_ladrillos_venusianos', 'losa_ladrillos_venusianos', 'mena_bismuto', 'drusa_bismuto', 'bloque_bismuto', 'casco_ciudad', 'suelo_ciudad',
         'luz_ciudad', 'cristal_dorado', 'escarcha_metalica', 'cabrestante', 'corazon_ciudad', 'condensador_nubes']
BICHOS = ['cangrejo_escoria', 'manta_nubes', 'coloso', 'colono_venus']

# ------------------------------------------------------------ el mundo (venus/SueloVenus.java hace el terreno)
escribir(f'{MOD}/dimension_type/venus.json', {
    'ultrawarm': True, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.06, 'logical_height': 384, 'min_y': 0, 'height': 384,
    'effects': P('venus'), 'infiniburn': '#minecraft:infiniburn_nether', 'monster_spawn_light_level': 15, 'monster_spawn_block_light_limit': 15})
NO, SI, TODO = [-2, 0.5], [0.5, 2], [-2, 2]
escribir(f'{MOD}/dimension/venus.json', {'type': P('venus'), 'generator': {
    'type': 'minecraft:noise', 'settings': P('venus'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
        {'biome': P(n), 'parameters': {'temperature': t, 'humidity': h, 'continentalness': 0, 'erosion': 0, 'weirdness': 0, 'depth': 0, 'offset': 0}}
        for n, t, h in (('llanuras_venusianas', NO, NO), ('tierras_altas_venusianas', SI, NO), ('volcanes_venusianos', TODO, SI))]}}})
ROJO = lambda que: {'type': P('suelo_venus'), 'colinas': P('colinas'), 'zona': P('zona'), 'grietas': P('grietas'), 'que': que}
RIO = P('grietas')
sobre = lambda y: {'type': 'minecraft:y_above', 'anchor': {'absolute': y}, 'surface_depth_multiplier': 0, 'add_stone_depth': False}
escribir(f'{MOD}/worldgen/noise_settings/venus.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': False, 'legacy_random_source': False,
    'default_block': B('roca_venusiana'), 'default_fluid': {'Name': 'minecraft:lava', 'Properties': {'level': '0'}}, 'sea_level': 48, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 384, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'continents', 'erosion', 'ridges', 'depth', 'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': ROJO('alto'), 'vegetation': ROJO('volcan'),
                     'initial_density_without_jaggedness': ROJO('suelo'), 'final_density': ROJO('suelo')},
    'surface_rule': seguido(
        si({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0}, 'false_at_and_above': {'above_bottom': 5}},
           bloque('minecraft:bedrock')),
        si(capa(3), seguido(
            # en las cumbres nieva metal
            si(sobre(112), si(no({'type': 'minecraft:steep'}), si(capa(1), bloque('escarcha_metalica')))),
            # la orilla de la lava, abajo y dentro de los volcanes
            si(no(sobre(55)), seguido(si(manchas('minecraft:surface', -0.35, 2), bloque('roca_cuarteada')), bloque('minecraft:basalt'))),
            si(en('volcanes_venusianos'), seguido(si(manchas('minecraft:surface', 0.28, 2), bloque('minecraft:smooth_basalt')), si(manchas('minecraft:surface', -2, -0.42), bloque('roca_cuarteada')))),
            si(en('llanuras_venusianas'), seguido(
                si(manchas(RIO, -0.036, 0.036), si(manchas('minecraft:surface', 0.05, 2), bloque('roca_cuarteada'))),
                si(manchas('minecraft:surface', 0.34, 2), bloque('minecraft:smooth_basalt')))),
            si(no({'type': 'minecraft:steep'}), si(manchas('minecraft:surface', -2, 0.02), bloque('polvo_venusiano'))))))})
CANGREJOS = [{'type': P('cangrejo_escoria'), 'weight': 10, 'minCount': 1, 'maxCount': 3}]
CIELOS = {'llanuras_venusianas': 0xE0913C, 'tierras_altas_venusianas': 0xE8A54E, 'volcanes_venusianos': 0xC8702A}
for n, color in CIELOS.items():
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 2.0, 'downfall': 0.0,
        'effects': {'fog_color': color, 'sky_color': 0xF2C878, 'water_color': 0xB8A040, 'water_fog_color': 0x5A4A10},
        'carvers': {'air': [P('tubo_lava')]},
        'features': [[], [], [], [], [P('columnas_venus')] if n != 'tierras_altas_venusianas' else [], [], [P('mena_bismuto'), P('mena_bismuto_alta')], [], [P('drusas_hondas')],
                     [P('jardin_flotante')] + ([P('drusas_altas')] if n == 'tierras_altas_venusianas' else []), []],
        'spawners': {**VACIO, 'monster': CANGREJOS}, 'spawn_costs': {}, 'creature_spawn_probability': 0.0})
# los tubos de lava: túneles anchos y largos, con lava en el fondo
escribir(f'{MOD}/worldgen/configured_carver/tubo_lava.json', {'type': 'minecraft:cave', 'config': {
    'probability': 0.09, 'y': {'type': 'minecraft:uniform', 'min_inclusive': {'absolute': 46}, 'max_inclusive': {'absolute': 96}},
    'yScale': U(0.6, 1.1), 'lava_level': {'absolute': 47}, 'replaceable': f'#{P("suelo_venusiano")}',
    'horizontal_radius_multiplier': U(1.1, 2.0), 'vertical_radius_multiplier': U(1.0, 1.7), 'floor_level': U(-0.9, -0.5)}})
ROCA = {'predicate_type': 'minecraft:block_match', 'block': P('roca_venusiana')}
mena('mena_bismuto', 'mena_bismuto', 5, ROCA, 9, entre(8, 110))
mena('mena_bismuto_alta', 'mena_bismuto', 5, ROCA, 6, entre(70, 150, 'trapezoid'), feature='mena_bismuto')
escribir(f'{MOD}/worldgen/configured_feature/columnas_venus.json', {'type': 'minecraft:forest_rock', 'config': {'state': {'Name': 'minecraft:smooth_basalt'}}})
escribir(f'{MOD}/worldgen/placed_feature/columnas_venus.json', {'feature': P('columnas_venus'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 6}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'}, {'type': 'minecraft:biome'}]})
escribir(f'{MOD}/worldgen/configured_feature/jardin_flotante.json', {'type': P('jardin_flotante'), 'config': {}})
escribir(f'{MOD}/worldgen/placed_feature/jardin_flotante.json', {'feature': P('jardin_flotante'), 'placement': [{'type': 'minecraft:rarity_filter', 'chance': 14}, {'type': 'minecraft:in_square'}]})
# las drusas: en el suelo de las cumbres, y en el suelo y el techo de los tubos
AIRE = {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}
drusa = lambda cara: {'type': 'minecraft:simple_block', 'config': {'to_place': {'type': 'minecraft:simple_state_provider', 'state': B('drusa_bismuto', facing=cara, waterlogged='false')}}}
for n, cara in (('drusa_suelo', 'up'), ('drusa_techo', 'down')):
    d = -1 if cara == 'up' else 1
    escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': 'minecraft:random_patch', 'config': {'tries': 26, 'xz_spread': 4, 'y_spread': 2, 'feature': {
        'feature': drusa(cara), 'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:all_of', 'predicates': [
            AIRE, {'type': 'minecraft:matching_block_tag', 'offset': [0, d, 0], 'tag': P('suelo_venusiano')}]}}]}}})
escribir(f'{MOD}/worldgen/configured_feature/drusas.json', {'type': 'minecraft:random_boolean_selector', 'config': {'feature_true': {'feature': P('drusa_suelo'), 'placement': []}, 'feature_false': {'feature': P('drusa_techo'), 'placement': []}}})
escribir(f'{MOD}/worldgen/placed_feature/drusas_hondas.json', {'feature': P('drusas'), 'placement': [
    {'type': 'minecraft:count', 'count': 12}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': entre(49, 100)}, {'type': 'minecraft:biome'}]})
escribir(f'{MOD}/worldgen/placed_feature/drusas_altas.json', {'feature': P('drusa_suelo'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 3}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]})

# ------------------------------------------------------------ las estructuras (los .nbt los hace herramientas/estructuras/venus.py)
CIUDAD, SONDA, TRONO = P('ciudad_flotante'), P('sonda_perdida'), P('trono_coloso')


def piscina(nombre, pieza):
    escribir(f'{MOD}/worldgen/template_pool/{nombre}.json', {'fallback': 'minecraft:empty', 'elements': [
        {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': P(pieza), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})


piscina('ciudad/centro', 'ciudad_centro')
for n in ('hangar', 'mercado', 'invernadero', 'casas'):
    piscina('ciudad/' + n, 'ciudad_' + n)
escribir(f'{MOD}/worldgen/structure/ciudad_flotante.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/ciudad_flotante")}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none',
    'start_pool': P('ciudad/centro'), 'start_jigsaw_name': P('pista'), 'size': 2, 'start_height': {'absolute': 236}, 'max_distance_from_center': 80, 'use_expansion_hack': False, 'liquid_settings': 'ignore_waterlogging'})
escribir(f'{MOD}/worldgen/structure_set/ciudad_flotante.json', {'structures': [{'structure': CIUDAD, 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': 26, 'separation': 12, 'salt': 1610010801}})
for n, paso, aparte, sal, hondo in (('sonda_perdida', 18, 7, 1610010802, 0), ('trono_coloso', 34, 14, 1610010803, -4)):
    piscina(n, n)
    escribir(f'{MOD}/worldgen/structure/{n}.json', {
        'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/" + n)}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'beard_thin',
        'start_pool': P(n), 'size': 1, 'start_height': {'absolute': hondo}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
    escribir(f'{MOD}/worldgen/structure_set/{n}.json', {'structures': [{'structure': P(n), 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': paso, 'separation': aparte, 'salt': sal}})
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/ciudad_flotante.json', *[P(n) for n in CIELOS])
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/sonda_perdida.json', P('llanuras_venusianas'), P('tierras_altas_venusianas'))
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/trono_coloso.json', P('llanuras_venusianas'))
mas('voltaje/tags/worldgen/structure/escaner/base_lunar.json', TRONO, SONDA)

for n, alcance in (('calor_venus', 0.0), ('acido_venus', 0.0)):
    escribir(f'{MOD}/damage_type/{n}.json', {'message_id': n, 'scaling': 'never', 'exhaustion': alcance, **({'effects': 'burning'} if n == 'calor_venus' else {})})
    for t in ('bypasses_armor', 'no_knockback', 'bypasses_shield'):
        mas(f'minecraft/tags/damage_type/{t}.json', P(n))

# ------------------------------------------------------------ botín
for n in ('roca_venusiana', 'polvo_venusiano', 'ladrillos_venusianos', 'escaleras_ladrillos_venusianos', 'escarcha_metalica', 'bloque_bismuto', 'casco_ciudad', 'suelo_ciudad', 'luz_ciudad', 'cristal_dorado', 'lona_globo', 'vejiga',
          'alga_aerea', 'cabrestante', 'corazon_ciudad', 'condensador_nubes'):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n)], 'conditions': SOBREVIVE}]})
n = 'losa_ladrillos_venusianos'
escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n, functions=[
    {'function': 'minecraft:set_count', 'count': 2, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': P(n), 'properties': {'type': 'double'}}]}, {'function': 'minecraft:explosion_decay'}])]}]})
EXPLOTA = {'function': 'minecraft:explosion_decay'}
for n, da, a, b in (('mena_bismuto', 'cristal_bismuto', 2, 4), ('drusa_bismuto', 'cristal_bismuto', 3, 5), ('roca_cuarteada', 'azufre', 1, 3)):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        cosa(n, conditions=SEDA), cosa(da, functions=[cuantos(a, b), SUERTE, EXPLOTA])]}]}]})
for n, cosas in (('cangrejo_escoria', [('caparazon_escoria', 0, 2), ('azufre', 1, 3), ('minecraft:magma_cream', 0, 1)]), ('manta_nubes', [('plancton_nubes', 1, 3), ('minecraft:phantom_membrane', 0, 2)]), ('colono_venus', []),
                 ('coloso', [('corazon_magma', 1, 1), ('martillo_volcanico', 1, 1), ('cristal_bismuto', 16, 28), ('caparazon_escoria', 6, 10), ('minecraft:netherite_scrap', 2, 4), ('minecraft:diamond', 3, 6)])):
    escribir(f'{MOD}/loot_table/entities/{n}.json', {'type': 'minecraft:entity', 'pools': [{'rolls': 1, 'entries': [cosa(q, functions=[cuantos(a, b)] + ([] if a == b else [MAS(1)]))]} for q, a, b in cosas]})
cofre = lambda n, *t: escribir(f'{MOD}/loot_table/chests/{n}.json', {'type': 'minecraft:chest', 'pools': list(t)})
X = lambda n, a=1, b=1, w=5: cosa(n, weight=w, **({'functions': [cuantos(a, b)]} if (a, b) != (1, 1) else {}))
COMIDA = (X('minecraft:bread', 3, 8), X('minecraft:golden_carrot', 2, 6, 3), X('plancton_nubes', 3, 8), X('minecraft:honey_bottle', 1, 3, 3), X('minecraft:cookie', 4, 12), X('minecraft:golden_apple', 1, 1, 2))
cofre('anden_venus', tirada((3, 3), X('capsula_frio', 2, 4, 8), X('capsula_frio', 3, 5, 4), cosa('bombona_oxigeno', weight=5, functions=[aire(600)]), X('minecraft:torch', 8, 16, 3)), tirada((1, 2), *COMIDA))
cofre('ciudad_venus', tirada((2, 4), X('cristal_bismuto', 2, 6, 8), X('capsula_frio', 2, 4, 6), X('casco_ciudad', 6, 16, 3), X('cristal_dorado', 4, 12, 3), X('lona_globo', 3, 8, 3), X('placa_termica', 1, 1, 2), X('voltaje:circuito', 1, 4, 4)),
      tirada((2, 4), *COMIDA), tirada((0, 1), cosa('bombona_oxigeno', functions=[aire(600)]), X('minecraft:name_tag'), X('minecraft:saddle'), X('minecraft:music_disc_relic', 1, 1, 1)))
cofre('sonda_perdida', tirada((3, 5), X('voltaje:circuito', 2, 6, 6), X('lingote_titanio', 2, 6, 6), X('cristal_bismuto', 3, 8, 6), X('voltaje:bobina_cobre', 2, 5, 5), X('lingote_wolframio', 1, 3, 3), X('voltaje:bateria', 1, 1, 2), X('voltaje:superordenador', 1, 1, 1)),
      tirada((1, 2), X('placa_termica', 1, 1, 3), X('capsula_frio', 2, 5, 6), X('minecraft:diamond', 1, 3, 3)))
cofre('trono_coloso', tirada((3, 5), X('cristal_bismuto', 6, 14, 6), X('lingote_bismuto', 2, 6, 5), X('capsula_frio', 4, 8, 6), X('minecraft:diamond', 2, 4, 3), X('minecraft:netherite_scrap', 1, 1, 2), X('placa_termica', 1, 2, 3)),
      tirada((1, 2), X('minecraft:enchanted_golden_apple', 1, 1, 1), X('minecraft:golden_apple', 1, 2, 4), X('minecraft:obsidian', 4, 8, 5)))

# ------------------------------------------------------------ etiquetas
etiqueta(f'{MOD}/tags/block/arde_venus.json', P('roca_cuarteada'), 'minecraft:magma_block')
etiqueta(f'{MOD}/tags/block/suelo_venusiano.json', *M(['roca_venusiana', 'polvo_venusiano', 'roca_cuarteada', 'mena_bismuto', 'escarcha_metalica']), 'minecraft:basalt', 'minecraft:smooth_basalt')
mas(f'{MOD}/tags/block/polvo_lunar.json', P('polvo_venusiano'), P('escarcha_metalica'))
mas('minecraft/tags/block/mineable/pickaxe.json', *M(ROCAS))
mas('minecraft/tags/block/mineable/shovel.json', P('polvo_venusiano'), P('escarcha_metalica'))
mas('minecraft/tags/block/mineable/hoe.json', P('alga_aerea'), P('vejiga'), P('lona_globo'))
mas('minecraft/tags/block/needs_iron_tool.json', P('mena_bismuto'), P('drusa_bismuto'), P('bloque_bismuto'))
mas('minecraft/tags/block/base_stone_overworld.json', P('roca_venusiana'))
for t in ('block', 'item'):
    mas(f'minecraft/tags/{t}/stairs.json', P('escaleras_ladrillos_venusianos')); mas(f'minecraft/tags/{t}/slabs.json', P('losa_ladrillos_venusianos')); mas(f'c/tags/{t}/ores.json', P('mena_bismuto'))
mas('c/tags/item/gems.json', P('cristal_bismuto')); etiqueta('c/tags/item/ingots/bismuth.json', P('lingote_bismuto')); mas('c/tags/item/ingots.json', P('lingote_bismuto')); etiqueta('c/tags/item/dusts/sulfur.json', P('azufre'))
mas('minecraft/tags/item/beacon_payment_items.json', P('lingote_bismuto')); mas('minecraft/tags/block/beacon_base_blocks.json', P('bloque_bismuto'))
mas('minecraft/tags/entity_type/fall_damage_immune.json', *M(BICHOS[:3])); mas('c/tags/entity_type/bosses.json', P('coloso'))
mas('voltaje/tags/entity_type/no_atrapable.json', P('coloso'), P('gondola'), P('globo_venusiano'))
mas('minecraft/tags/item/enchantable/durability.json', P('martillo_volcanico')); mas('minecraft/tags/item/enchantable/mace.json', P('martillo_volcanico'))

# ------------------------------------------------------------ recetas
BI = 'lingote_bismuto'
forma('cabrestante', ['BMB', 'CPC', 'BXB'], {'B': BI, 'M': 'voltaje:motor_electrico', 'C': 'casco_ciudad', 'P': 'create:rope_pulley', 'X': CIR}, 'redstone')
forma('condensador_nubes', ['BHB', 'FTF', 'BXB'], {'B': BI, 'H': 'minecraft:hopper', 'F': 'create:encased_fan', 'T': 'create:fluid_tank', 'X': CIR}, 'redstone')
forma('corazon_ciudad', ['BMB', 'BOB', 'CXC'], {'B': BI, 'M': 'corazon_magma', 'O': 'generador_oxigeno', 'C': 'casco_ciudad', 'X': 'voltaje:superordenador'}, 'redstone')
forma('globo_venusiano', ['LLL', 'LQL', 'SAS'], {'L': 'lona_globo', 'Q': 'minecraft:campfire', 'S': 'minecraft:string', 'A': 'minecraft:barrel'}, 'misc')
forma('lona_globo', ['WWW', 'WAW', 'WWW'], {'W': '#minecraft:wool', 'A': 'minecraft:gold_ingot'}, 'building', 8)
forma('casco_ciudad', ['AQA', 'Q Q', 'AQA'], {'A': HIE, 'Q': 'minecraft:quartz'}, 'building', 12)
forma('suelo_ciudad', ['NAN', 'A A', 'NAN'], {'A': HIE, 'N': 'minecraft:gold_nugget'}, 'building', 12)
forma('luz_ciudad', ['CGC', 'GLG', 'CGC'], {'C': 'casco_ciudad', 'G': 'cristal_dorado', 'L': 'minecraft:glowstone'}, 'building', 8)
forma('cristal_dorado', ['GGG', 'GNG', 'GGG'], {'G': 'minecraft:glass', 'N': 'minecraft:gold_ingot'}, 'building', 8)
forma('placa_termica', ['BOB', 'OCO', 'BOB'], {'B': BI, 'O': 'minecraft:gold_ingot', 'C': 'caparazon_escoria'}, 'equipment')
forma('capsula_frio', [' N ', 'IAI', ' N '], {'N': 'minecraft:iron_nugget', 'I': 'minecraft:packed_ice', 'A': 'azufre'}, 'equipment', 4)
forma('martillo_volcanico', ['CMC', 'CBC', ' W '], {'C': 'caparazon_escoria', 'M': 'corazon_magma', 'B': 'bloque_bismuto', 'W': WO}, 'equipment')
forma('bloque_bismuto', ['BBB', 'BBB', 'BBB'], {'B': BI}, 'building')
receta('lingote_bismuto_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_bismuto')], 'result': {'id': P(BI), 'count': 9}})
receta('polvora_de_azufre', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('azufre'), I('azufre'), I('#minecraft:coals')], 'result': {'id': 'minecraft:gunpowder', 'count': 4}})
for tipo, t in (('smelting', 200), ('blasting', 100)):
    receta(f'lingote_bismuto_{tipo}', {'type': f'minecraft:{tipo}', 'category': 'misc', 'ingredient': I('cristal_bismuto'), 'result': {'id': P(BI)}, 'experience': 0.7, 'cookingtime': t})
forma('ladrillos_venusianos', ['PP', 'PP'], {'P': 'roca_venusiana'}, 'building', 4)
forma('escaleras_ladrillos_venusianos', ['L  ', 'LL ', 'LLL'], {'L': 'ladrillos_venusianos'}, 'building', 4)
forma('losa_ladrillos_venusianos', ['LLL'], {'L': 'ladrillos_venusianos'}, 'building', 6)
for de, a, n in (('roca_venusiana', 'ladrillos_venusianos', 1), ('ladrillos_venusianos', 'escaleras_ladrillos_venusianos', 1), ('ladrillos_venusianos', 'losa_ladrillos_venusianos', 2)):
    receta(f'{a}_cortando_{de}', {'type': 'minecraft:stonecutting', 'ingredient': I(de), 'result': {'id': P(a), 'count': n}})
receta('mena_bismuto_triturada', {'type': 'create:crushing', 'ingredients': [I('mena_bismuto')], 'processing_time': 250, 'results': [
    {'id': P('cristal_bismuto'), 'count': 5}, {'chance': 0.5, 'id': P('cristal_bismuto'), 'count': 2}, {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': P('roca_venusiana')}]})
# el traje térmico: la misma pieza con todo lo que llevara (también si ya era la blindada), forrada
for n in ('casco_espacial', 'mochila_espacial', 'pantalones_espaciales', 'botas_espaciales'):
    receta(f'{n}_termico', {'type': 'minecraft:smithing_transform', 'template': I('cristal_bismuto'), 'base': I(n), 'addition': I('placa_termica'),
                            'result': {'id': P(n), 'count': 1, 'components': {P('termico'): True, 'minecraft:fire_resistant': {}}}})

# ------------------------------------------------------------ logros
NUEVOS = [
    ('venus', 'marte', 'casco_ciudad', 'goal', ('Ciudades en las nubes', 'Cities in the Clouds'), ('Aterriza en una ciudad flotante de Venus', 'Land on a floating city of Venus'), JUEGO),
    ('tendero_venus', 'venus', 'cristal_bismuto', 'task', ('Aquí se paga en cristal', 'We Take Crystals'), ('Comercia con alguien de la ciudad', 'Trade with one of the colonists'), JUEGO),
    ('traje_termico', 'venus', 'placa_termica', 'goal', ('Vestido de oro', 'Dressed in Gold'), ('Fabrica una placa térmica para tu traje', 'Craft a thermal plate for your suit'), TENER('placa_termica')),
    ('gondola', 'venus', 'cabrestante', 'task', ('Agárrate a algo', 'Hold On to Something'), ('Baja en góndola a través de las nubes', 'Ride the gondola down through the clouds'), JUEGO),
    ('suelo_venus', 'gondola', 'roca_cuarteada', 'goal', ('465 grados a la sombra', '465 Degrees in the Shade'), ('Pisa el suelo de Venus', 'Set foot on the surface of Venus'), JUEGO),
    ('sonda_perdida', 'suelo_venus', 'voltaje:panel_solar', 'task', ('Todavía transmite', 'Still Transmitting'), ('Encuentra una sonda perdida en Venus', 'Find a lost probe on Venus'), ESTAR(SONDA)),
    ('globo', 'venus', 'globo_venusiano', 'task', ('Más ligero que el ácido', 'Lighter Than Acid'), ('Vuela en globo por Venus', 'Fly a balloon on Venus'), JUEGO),
    ('manta', 'globo', 'plancton_nubes', 'goal', ('Un paseo por las nubes', 'A Walk in the Clouds'), ('Monta una manta de las nubes', 'Ride a cloud manta'), JUEGO),
    ('coloso', 'suelo_venus', 'corazon_magma', 'challenge', ('No era una montaña', 'That Was No Mountain'), ('Vence al coloso de Venus', 'Defeat the Colossus of Venus'), JUEGO),
    ('corazon_ciudad', 'coloso', 'corazon_ciudad', 'challenge', ('Tu propia ciudad', 'A City of Your Own'), ('Fabrica un corazón de ciudad', 'Craft a city heart'), TENER('corazon_ciudad')),
]
TEXTOS = {}
for lid, padre, icono, marco, titulo, desc, criterio in NUEVOS:
    escribir(f'{MOD}/advancement/{lid}.json', {
        'parent': P(padre), 'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                                        'frame': marco, 'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': criterio}, 'requirements': [['hecho']]})
    TEXTOS[f'advancements.{MOD}.{lid}.title'] = titulo
    TEXTOS[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
for k, v in {
    'block.roca_venusiana': ('Roca de Venus', 'Venusian Rock'), 'block.polvo_venusiano': ('Polvo de Venus', 'Venusian Dust'), 'block.roca_cuarteada': ('Roca cuarteada', 'Cracked Lava Crust'),
    'block.escarcha_metalica': ('Escarcha de metal', 'Metal Frost'), 'block.ladrillos_venusianos': ('Ladrillos de Venus', 'Venusian Bricks'), 'block.escaleras_ladrillos_venusianos': ('Escaleras de ladrillos de Venus', 'Venusian Brick Stairs'),
    'block.losa_ladrillos_venusianos': ('Losa de ladrillos de Venus', 'Venusian Brick Slab'), 'block.mena_bismuto': ('Mena de bismuto', 'Bismuth Ore'), 'block.drusa_bismuto': ('Drusa de bismuto', 'Bismuth Cluster'),
    'block.bloque_bismuto': ('Bloque de bismuto', 'Block of Bismuth'), 'block.casco_ciudad': ('Casco de ciudad flotante', 'Floating City Hull'), 'block.suelo_ciudad': ('Suelo de ciudad flotante', 'Floating City Floor'),
    'block.luz_ciudad': ('Luz de ciudad flotante', 'Floating City Light'), 'block.cristal_dorado': ('Cristal dorado', 'Gilded Glass'), 'block.lona_globo': ('Lona de globo', 'Balloon Canvas'), 'block.vejiga': ('Vejiga de gas', 'Gas Bladder'),
    'block.alga_aerea': ('Alga aérea', 'Sky Kelp'), 'block.cabrestante': ('Cabrestante de góndola', 'Gondola Winch'), 'block.corazon_ciudad': ('Corazón de ciudad', 'City Heart'), 'block.condensador_nubes': ('Condensador de nubes', 'Cloud Condenser'),
    'item.globo_venusiano': ('Globo', 'Hot Air Balloon'), 'item.cristal_bismuto': ('Cristal de bismuto', 'Bismuth Crystal'), 'item.lingote_bismuto': ('Lingote de bismuto', 'Bismuth Ingot'), 'item.azufre': ('Azufre', 'Sulfur'),
    'item.plancton_nubes': ('Plancton de las nubes', 'Cloud Plankton'), 'item.caparazon_escoria': ('Caparazón de escoria', 'Slag Shell'), 'item.placa_termica': ('Placa térmica', 'Thermal Plate'), 'item.capsula_frio': ('Cápsula de frío', 'Cold Capsule'),
    'item.corazon_magma': ('Corazón de magma', 'Magma Heart'), 'item.martillo_volcanico': ('Martillo volcánico', 'Volcanic Hammer'),
    'item.casco_espacial_termico': ('Casco espacial térmico', 'Thermal Space Helmet'), 'item.mochila_espacial_termico': ('Mochila espacial térmica', 'Thermal Space Backpack'),
    'item.pantalones_espaciales_termico': ('Pantalones espaciales térmicos', 'Thermal Space Trousers'), 'item.botas_espaciales_termico': ('Botas espaciales térmicas', 'Thermal Space Boots'),
    'item.cangrejo_escoria_spawn_egg': ('Huevo de cangrejo de escoria', 'Slag Crab Spawn Egg'), 'item.manta_nubes_spawn_egg': ('Huevo de manta de las nubes', 'Cloud Manta Spawn Egg'), 'item.colono_venus_spawn_egg': ('Huevo de colono de Venus', 'Venus Colonist Spawn Egg'),
    'item.coloso_spawn_egg': ('Huevo de coloso', 'Colossus Spawn Egg'),
    'entity.cangrejo_escoria': ('Cangrejo de escoria', 'Slag Crab'), 'entity.manta_nubes': ('Manta de las nubes', 'Cloud Manta'), 'entity.colono_venus': ('Colono de Venus', 'Venus Colonist'), 'entity.coloso': ('Coloso de Venus', 'Colossus of Venus'),
    'entity.pedrusco': ('Pedrusco al rojo', 'Red-Hot Boulder'), 'entity.gondola': ('Góndola', 'Gondola'), 'entity.globo_venusiano': ('Globo', 'Hot Air Balloon'),
    'biome.llanuras_venusianas': ('Llanuras de Venus', 'Venusian Plains'), 'biome.tierras_altas_venusianas': ('Tierras altas de Venus', 'Venusian Highlands'), 'biome.volcanes_venusianos': ('Volcanes de Venus', 'Venusian Volcanoes'),
    'subtitles.gondola': ('Zumba una góndola', 'Gondola hums'), 'subtitles.quemador': ('Ruge un quemador', 'Burner roars'), 'subtitles.condensador': ('Gira un condensador', 'Condenser whirs'), 'subtitles.cangrejo': ('Chasquea un cangrejo', 'Crab clacks'),
    'subtitles.manta': ('Canta una manta', 'Manta sings'), 'subtitles.coloso': ('Ruge el coloso', 'Colossus roars'), 'subtitles.coloso_golpe': ('El coloso golpea el suelo', 'Colossus slams'), 'subtitles.coloso_lanza': ('El coloso lanza una roca', 'Colossus hurls a boulder'),
    'subtitles.viento_venus': ('Sopla el viento de Venus', 'Venusian wind howls'), 'subtitles.trueno_venus': ('Truena en las nubes', 'Thunder in the clouds'),
}.items():
    tipo, _, resto = k.partition('.')
    TEXTOS[f'{tipo}.{MOD}.{resto}'] = v
for n, es, en_ in (('calor_venus', 'El calor de Venus coció a %1$s', '%1$s was cooked by the heat of Venus'), ('acido_venus', 'Las nubes de ácido se comieron a %1$s', '%1$s was dissolved by acid clouds')):
    TEXTOS[f'death.attack.{n}'] = (es, en_); TEXTOS[f'death.attack.{n}.player'] = (es + ' mientras huía de %2$s', en_ + ' whilst trying to escape %2$s')
for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    d.update({k: v[idx] for k, v in TEXTOS.items()})
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('Venus:', len(TEXTOS), 'textos,', len(NUEVOS), 'logros')

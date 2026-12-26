"""Datos de Europa (Voltaje: Espacio 0.6.0): la dimensión, los biomas, lo que crece y lo que nada, botín, etiquetas, recetas, logros y
traducciones. Primero vuelve a hacer los de datos_espacio.py, así que basta con lanzar este.   python3 herramientas/datos_europa.py
"""
import json
import os

from datos_espacio import (ACE, B, BAT, BOB, CIR, DATA, HIE, JUEGO, LANG, MAS, MOD, P, R, SEDA, SOBREVIVE, SUERTE, TENER, TI, U, VACIO, WO, aire, bloque, cosa, cuantos, desde, en,
                           entre, escribir, etiqueta, forma, hondo, manchas, mena, receta, seguido, si, tirada, I, ESTAR, LOGROS)


def mas(ruta, *valores):
    """Añade valores a una etiqueta que ya existe (o la hace nueva)."""
    p = os.path.join(DATA, ruta)
    ya = json.load(open(p, encoding='utf-8'))['values'] if os.path.exists(p) else []
    escribir(ruta, {'values': ya + [v for v in valores if v not in ya]})


M = lambda l: [P(n) for n in l]
HIELOS = ['hielo_europeo', 'hielo_rojizo', 'escarcha_europea', 'geiser']
PIEDRAS = ['roca_europea', 'ladrillos_europeos', 'escaleras_ladrillos_europeos', 'losa_ladrillos_europeos', 'nodulo_metalico', 'roca_fumarola', 'fumarola', 'mena_cristal_abisal']
PLANTAS = ['gusano_tubo', 'coral_luminoso', 'alga_luminosa']
BICHOS = ['medusa_europa', 'rape_abisal', 'leviatan']

# ------------------------------------------------------------ el mundo (europa/SueloEuropa.java hace el terreno)
escribir(f'{MOD}/dimension_type/europa.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.03, 'logical_height': 320, 'min_y': 0, 'height': 320,
    'effects': P('europa'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
NO, SI, TODO = [-2, 0.5], [0.5, 2], [-2, 2]
escribir(f'{MOD}/dimension/europa.json', {'type': P('europa'), 'generator': {
    'type': 'minecraft:noise', 'settings': P('europa'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
        {'biome': P(n), 'parameters': {'temperature': t, 'humidity': 0, 'continentalness': 0, 'erosion': 0, 'weirdness': 0, 'depth': d, 'offset': 0}}
        for n, t, d in (('llanuras_heladas', NO, NO), ('caos_europeo', SI, NO), ('oceano_europeo', TODO, SI))]}}})
escribir(f'{MOD}/worldgen/noise/grietas.json', {'firstOctave': -9, 'amplitudes': [1.0, 0.45, 0.2]})
HELADO = lambda que: {'type': P('suelo_europa'), 'colinas': P('colinas'), 'zona': P('zona'), 'grietas': P('grietas'), 'que': que}
techo = lambda n: {'type': 'minecraft:stone_depth', 'offset': n, 'surface_type': 'ceiling', 'add_surface_depth': False, 'secondary_depth_range': 0}
capa = lambda n: {'type': 'minecraft:stone_depth', 'offset': n, 'surface_type': 'floor', 'add_surface_depth': False, 'secondary_depth_range': 0}
no = lambda c: {'type': 'minecraft:not', 'invert': c}
# de aquí para arriba, hielo; para abajo, roca (el fondo del mar no pasa de 109 y el hielo no baja de 113)
arriba = {'type': 'minecraft:y_above', 'anchor': {'absolute': 111}, 'surface_depth_multiplier': 0, 'add_stone_depth': False}
RAJA = P('grietas')
escribir(f'{MOD}/worldgen/noise_settings/europa.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': True, 'legacy_random_source': False,
    'default_block': B('roca_europea'), 'default_fluid': {'Name': 'minecraft:water', 'Properties': {'level': '0'}}, 'sea_level': 150, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 320, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'vegetation', 'continents', 'erosion', 'ridges',
                                         'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': HELADO('caos'), 'depth': HELADO('hondo'),
                     'initial_density_without_jaggedness': HELADO('suelo'), 'final_density': HELADO('suelo')},
    'surface_rule': seguido(
        si({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0}, 'false_at_and_above': {'above_bottom': 5}},
           bloque('minecraft:bedrock')),
        si(arriba, seguido(
            si(capa(3), seguido(
                # el surco de las grietas, manchado por las sales, y salpicaduras a los lados
                si(manchas(RAJA, -0.0105, 0.0105), bloque('hielo_rojizo')),
                si(manchas(RAJA, -0.024, 0.024), si(manchas('minecraft:surface', 0.12, 2), bloque('hielo_rojizo'))),
                si(en('caos_europeo'), si(manchas('minecraft:surface', 0.3, 2), bloque('hielo_rojizo'))),
                si(no({'type': 'minecraft:steep'}), si(capa(0), si(manchas('minecraft:surface', -0.22, 2), bloque('escarcha_europea')))))),
            # por debajo, el techo del mar: hielo azul, que es el más viejo
            si(techo(1), bloque('minecraft:blue_ice')),
            si(capa(9), bloque('hielo_europeo')),
            si(techo(7), seguido(si(manchas('minecraft:surface', 0.1, 2), bloque('minecraft:blue_ice')), bloque('minecraft:packed_ice'))),
            si(manchas('minecraft:surface', 0.35, 2), bloque('minecraft:packed_ice')),
            bloque('hielo_europeo'))))})
COMUNES = [P('mena_cristal_abisal'), P('mena_cristal_honda')]
FONDO = [{'type': P('rape_abisal'), 'weight': 10, 'minCount': 1, 'maxCount': 2}]
MEDUSAS = [{'type': P('medusa_europa'), 'weight': 10, 'minCount': 2, 'maxCount': 4}]
for n, mar in (('llanuras_heladas', False), ('caos_europeo', False), ('oceano_europeo', True)):
    # lo del fondo va solo en el océano: cada cosa se hace una vez por trozo de mundo
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'fog_color': 0, 'sky_color': 0, 'water_color': 0x2C6C9E if mar else 0x3F86B5, 'water_fog_color': 0x04182C if mar else 0x0B3350},
        'carvers': {'air': [P('cueva_europea')]},
        'features': [[], [] if mar else [P('hielo_suelto')], [], [], [P('geiser')] if not mar else [], [], COMUNES if mar else [], [], [],
                     [P('fondo_europa')] if mar else [P('penitentes')], []],
        'spawners': {**VACIO, 'monster': FONDO, 'water_creature': MEDUSAS} if mar else VACIO, 'spawn_costs': {}})
# las cuevas del fondo salen ya llenas de agua, y son anchas para que quepa el batiscafo
escribir(f'{MOD}/worldgen/configured_carver/cueva_europea.json', {'type': 'minecraft:cave', 'config': {
    'probability': 0.1, 'y': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 9}, 'max_inclusive': {'absolute': 62}},
    'yScale': U(0.4, 1.0), 'lava_level': {'above_bottom': -10}, 'replaceable': f'#{P("suelo_europeo")}',
    'horizontal_radius_multiplier': U(1.5, 2.6), 'vertical_radius_multiplier': U(1.2, 2.0), 'floor_level': U(-1.0, -0.6)}})
ROCA = {'predicate_type': 'minecraft:block_match', 'block': P('roca_europea')}
mena('mena_cristal_abisal', 'mena_cristal_abisal', 5, ROCA, 6, entre(8, 100))
mena('mena_cristal_honda', 'mena_cristal_abisal', 5, ROCA, 7, entre(-20, 40, 'trapezoid'), feature='mena_cristal_abisal')
escribir(f'{MOD}/worldgen/configured_feature/hielo_suelto.json', {'type': 'minecraft:forest_rock', 'config': {'state': B('hielo_europeo')}})
escribir(f'{MOD}/worldgen/placed_feature/hielo_suelto.json', {'feature': P('hielo_suelto'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 5}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]})
for n in ('geiser', 'fondo_europa', 'penitentes'):
    escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': P(n), 'config': {}})
escribir(f'{MOD}/worldgen/placed_feature/geiser.json', {'feature': P('geiser'), 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 3}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'}, {'type': 'minecraft:biome'}]})
# estos dos recorren el trozo entero ellos solos
escribir(f'{MOD}/worldgen/placed_feature/fondo_europa.json', {'feature': P('fondo_europa'), 'placement': []})
escribir(f'{MOD}/worldgen/placed_feature/penitentes.json', {'feature': P('penitentes'), 'placement': []})
# la base bajo el hielo (el .nbt lo hace herramientas/estructuras/europa.py): cuelga de un pozo, así que empieza muy por debajo del suelo
BASE, HUNDIDA = P('base_europa'), 60
escribir(f'{MOD}/worldgen/template_pool/base_europa.json', {'fallback': 'minecraft:empty', 'elements': [
    {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': BASE, 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir(f'{MOD}/worldgen/structure/base_europa.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/base_europa")}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none',
    'start_pool': BASE, 'start_jigsaw_name': P('suelo'), 'size': 1, 'start_height': {'absolute': -HUNDIDA}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False,
    'liquid_settings': 'ignore_waterlogging'})
escribir(f'{MOD}/worldgen/structure_set/base_europa.json', {'structures': [{'structure': BASE, 'weight': 1}],
                                                             'placement': {'type': 'minecraft:random_spread', 'spacing': 17, 'separation': 7, 'salt': 1610010700}})
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/base_europa.json', P('llanuras_heladas'))
mas('voltaje/tags/worldgen/structure/escaner/base_lunar.json', BASE)

escribir(f'{MOD}/damage_type/presion.json', {'message_id': 'presion', 'scaling': 'never', 'exhaustion': 0.0})
mas('minecraft/tags/damage_type/bypasses_armor.json', P('presion'))
mas('minecraft/tags/damage_type/no_knockback.json', P('presion'))

# ------------------------------------------------------------ botín
for n in ('hielo_europeo', 'hielo_rojizo', 'escarcha_europea', 'geiser', 'roca_europea', 'ladrillos_europeos', 'escaleras_ladrillos_europeos', 'sedimento_abisal', 'roca_fumarola',
          'gusano_tubo', 'coral_luminoso', 'alga_luminosa', 'generador_hidrotermal', 'baliza_sonar', 'lampara_abisal'):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n)], 'conditions': SOBREVIVE}]})
n = 'losa_ladrillos_europeos'
escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n, functions=[
    {'function': 'minecraft:set_count', 'count': 2, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': P(n), 'properties': {'type': 'double'}}]},
    {'function': 'minecraft:explosion_decay'}])]}]})
# la fumarola no se puede llevar uno: hay que poner el generador donde esté
escribir(f'{MOD}/loot_table/blocks/fumarola.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa('roca_fumarola')], 'conditions': SOBREVIVE}]})
escribir(f'{MOD}/loot_table/blocks/mena_cristal_abisal.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    cosa('mena_cristal_abisal', conditions=SEDA), cosa('cristal_abisal', functions=[cuantos(1, 2), SUERTE, {'function': 'minecraft:explosion_decay'}])]}]}]})
escribir(f'{MOD}/loot_table/blocks/nodulo_metalico.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    cosa('nodulo_metalico', conditions=SEDA),
    {'type': 'minecraft:group', 'children': [cosa('minecraft:raw_iron', weight=8, functions=[cuantos(3, 6)]), cosa('minecraft:raw_copper', weight=8, functions=[cuantos(5, 10)]),
                                             cosa('minecraft:raw_gold', weight=5, functions=[cuantos(2, 5)]), cosa('titanio_bruto', weight=5, functions=[cuantos(1, 3)]),
                                             cosa('voltaje:litio_crudo', weight=5, functions=[cuantos(2, 5)]), cosa('wolframio_bruto', weight=2), cosa('minecraft:diamond', weight=1)]}]}]}]})
for n, cosas in (('medusa_europa', [('esencia_luminosa', 0, 2)]), ('rape_abisal', [('esencia_luminosa', 1, 2), ('minecraft:cod', 1, 3), ('cristal_abisal', 0, 1)]),
                 ('leviatan', [('corazon_leviatan', 1, 1), ('tridente_leviatan', 1, 1), ('escama_abisal', 12, 18), ('cristal_abisal', 6, 12), ('esencia_luminosa', 4, 8), ('minecraft:diamond', 3, 6)])):
    escribir(f'{MOD}/loot_table/entities/{n}.json', {'type': 'minecraft:entity', 'pools': [
        {'rolls': 1, 'entries': [cosa(q, functions=[cuantos(a, b)] + ([] if a == b else [MAS(1)]))]} for q, a, b in cosas]})
escribir(f'{MOD}/loot_table/chests/base_europa.json', {'type': 'minecraft:chest', 'pools': [
    tirada((2, 3), cosa('cristal_abisal', weight=6, functions=[cuantos(2, 5)]), cosa('esencia_luminosa', weight=5, functions=[cuantos(2, 5)]), cosa('lampara_abisal', weight=4, functions=[cuantos(2, 6)]),
           cosa('visor_abisal', weight=2), cosa('arpon_electrico', weight=2), cosa('nodulo_metalico', weight=4, functions=[cuantos(1, 3)])),
    tirada((2, 4), cosa('lingote_titanio', weight=6, functions=[cuantos(2, 6)]), cosa('lingote_wolframio', weight=4, functions=[cuantos(1, 3)]), cosa('voltaje:circuito', weight=6, functions=[cuantos(2, 6)]),
           cosa('minecraft:diamond', weight=3, functions=[cuantos(1, 3)]), cosa('helio3', weight=4, functions=[cuantos(2, 5)]), cosa('voltaje:bateria', weight=2), cosa('voltaje:superordenador')),
    tirada((2, 4), cosa('bombona_oxigeno', weight=5, functions=[aire(600)]), cosa('cristal_base', weight=4, functions=[cuantos(4, 12)]), cosa('panel_base', weight=4, functions=[cuantos(6, 16)]),
           cosa('minecraft:cooked_cod', weight=5, functions=[cuantos(3, 9)]), cosa('minecraft:dried_kelp', weight=4, functions=[cuantos(6, 16)]), cosa('minecraft:golden_apple', weight=2),
           cosa('compuerta_esclusa', weight=3, functions=[cuantos(4, 9)]))]})

# ------------------------------------------------------------ etiquetas
etiqueta(f'{MOD}/tags/block/hielo_europa.json', *M(HIELOS), 'minecraft:ice', 'minecraft:packed_ice', 'minecraft:blue_ice')
etiqueta(f'{MOD}/tags/block/vida_abisal.json', *M(PLANTAS))
etiqueta(f'{MOD}/tags/block/suelo_europeo.json', *M(['roca_europea', 'sedimento_abisal', 'mena_cristal_abisal']))
mas(f'{MOD}/tags/block/polvo_lunar.json', P('escarcha_europea'))
mas('minecraft/tags/block/mineable/pickaxe.json', *M(PIEDRAS + ['hielo_europeo', 'hielo_rojizo', 'geiser', 'generador_hidrotermal', 'baliza_sonar', 'lampara_abisal']))
mas('minecraft/tags/block/mineable/shovel.json', *M(['escarcha_europea', 'sedimento_abisal']))
mas('minecraft/tags/block/mineable/hoe.json', *M(PLANTAS))
mas('minecraft/tags/block/needs_iron_tool.json', *M(['mena_cristal_abisal', 'fumarola']))
mas('minecraft/tags/block/needs_stone_tool.json', *M(['nodulo_metalico']))
mas('minecraft/tags/block/base_stone_overworld.json', *M(['hielo_europeo', 'hielo_rojizo', 'escarcha_europea', 'roca_europea']))
mas('minecraft/tags/block/ice.json', *M(['hielo_europeo', 'hielo_rojizo']))
for t in ('block', 'item'):
    mas(f'minecraft/tags/{t}/stairs.json', P('escaleras_ladrillos_europeos'))
    mas(f'minecraft/tags/{t}/slabs.json', P('losa_ladrillos_europeos'))
    mas(f'c/tags/{t}/ores.json', P('mena_cristal_abisal'))
mas('c/tags/item/gems.json', P('cristal_abisal'))
mas('minecraft/tags/item/beacon_payment_items.json', P('cristal_abisal'))
for t in ('can_breathe_under_water', 'aquatic', 'not_scary_for_pufferfish'):
    mas(f'minecraft/tags/entity_type/{t}.json', *M(BICHOS))
mas('minecraft/tags/entity_type/fall_damage_immune.json', *M(BICHOS))
mas('c/tags/entity_type/bosses.json', P('leviatan'))
mas('voltaje/tags/entity_type/no_atrapable.json', P('leviatan'), P('batiscafo'))

# ------------------------------------------------------------ recetas
forma('batiscafo', ['LGL', 'WOW', 'MBM'], {'L': 'luz_base', 'G': 'cristal_base', 'W': WO, 'O': 'bombona_oxigeno', 'M': 'voltaje:motor_electrico', 'B': BAT})
forma('visor_abisal', ['CXC', 'CEC'], {'C': 'cristal_abisal', 'X': CIR, 'E': 'esencia_luminosa'}, 'equipment')
forma('arpon_electrico', [' TT', 'XBT', 'A X'], {'T': TI, 'X': CIR, 'B': BAT, 'A': ACE}, 'equipment')
forma('generador_hidrotermal', ['TBT', 'CHC', 'TPT'], {'T': TI, 'B': BOB, 'C': 'cristal_abisal', 'H': 'create:propeller', 'P': 'create:fluid_pipe'}, 'redstone')
forma('baliza_sonar', [' L ', 'EXE', 'ABA'], {'L': 'lampara_abisal', 'E': 'esencia_luminosa', 'X': CIR, 'A': ACE, 'B': BAT}, 'redstone')
forma('lampara_abisal', ['HGH', 'GEG', 'HGH'], {'H': HIE, 'G': 'minecraft:glass', 'E': 'esencia_luminosa'}, 'building', 4)
forma('ladrillos_europeos', ['PP', 'PP'], {'P': 'roca_europea'}, 'building', 4)
forma('escaleras_ladrillos_europeos', ['L  ', 'LL ', 'LLL'], {'L': 'ladrillos_europeos'}, 'building', 4)
forma('losa_ladrillos_europeos', ['LLL'], {'L': 'ladrillos_europeos'}, 'building', 6)
forma('hielo_europeo', ['EE', 'EE'], {'E': 'escarcha_europea'}, 'building', archivo='hielo_europeo_desde_escarcha')
forma('minecraft:conduit', ['EEE', 'ECE', 'EEE'], {'E': 'escama_abisal', 'C': 'corazon_leviatan'}, archivo='conducto_leviatan')
for de, a, n in (('roca_europea', 'ladrillos_europeos', 1), ('ladrillos_europeos', 'escaleras_ladrillos_europeos', 1), ('ladrillos_europeos', 'losa_ladrillos_europeos', 2)):
    receta(f'{a}_cortando_{de}', {'type': 'minecraft:stonecutting', 'ingredient': I(de), 'result': {'id': P(a), 'count': n}})
receta('mena_cristal_abisal_triturada', {'type': 'create:crushing', 'ingredients': [I('mena_cristal_abisal')], 'processing_time': 250, 'results': [
    {'id': P('cristal_abisal'), 'count': 2}, {'chance': 0.75, 'id': P('cristal_abisal')}, {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': P('roca_europea')}]})
receta('nodulo_triturado', {'type': 'create:crushing', 'ingredients': [I('nodulo_metalico')], 'processing_time': 300, 'results': [
    {'id': 'minecraft:raw_iron', 'count': 3}, {'id': 'minecraft:raw_copper', 'count': 3}, {'chance': 0.5, 'id': 'minecraft:raw_gold', 'count': 2}, {'chance': 0.5, 'id': P('titanio_bruto')},
    {'chance': 0.15, 'id': P('wolframio_bruto')}]})

# ------------------------------------------------------------ logros
NUEVOS = [
    ('europa', 'marte', 'hielo_rojizo', 'goal', ('Intentad no aterrizar aquí', 'Attempt No Landing There'), ('Pósate en Europa, la luna de hielo', 'Land on Europa, the ice moon'), JUEGO),
    ('geiser', 'europa', 'geiser', 'task', ('Ascensor de hielo', 'Ice Elevator'), ('Deja que un géiser te lance por los aires', 'Let a geyser launch you into the sky'), JUEGO),
    ('base_europa', 'europa', 'ladrillos_europeos', 'goal', ('Bajo el hielo', 'Under the Ice'), ('Entra en la base abandonada de Europa', 'Enter the abandoned Europa base'), ESTAR(BASE)),
    ('batiscafo', 'europa', 'batiscafo', 'goal', ('Veinte mil leguas', 'Twenty Thousand Leagues'), ('Baja al océano de Europa en batiscafo', "Dive into Europa's ocean in a bathyscaphe"), JUEGO),
    ('fondo', 'batiscafo', 'coral_luminoso', 'task', ('Hay luz ahí abajo', 'Lights Down There'), ('Llega al fondo del océano de Europa', "Reach the bottom of Europa's ocean"), JUEGO),
    ('hidrotermal', 'fondo', 'generador_hidrotermal', 'task', ('Agua caliente gratis', 'Free Hot Water'), ('Fabrica un generador hidrotermal', 'Craft a hydrothermal generator'), TENER('generador_hidrotermal')),
    ('leviatan', 'fondo', 'corazon_leviatan', 'challenge', ('No estaba dormido', 'It Was Not Asleep'), ('Vence al leviatán de Europa', 'Defeat the Leviathan of Europa'), JUEGO),
]
TEXTOS = {}
for lid, padre, icono, marco, titulo, desc, criterio in NUEVOS:
    escribir(f'{MOD}/advancement/{lid}.json', {
        'parent': P(padre), 'display': {
            'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
            'frame': marco, 'show_toast': True, 'announce_to_chat': True, 'hidden': False},
        'criteria': {'hecho': criterio}, 'requirements': [['hecho']]})
    TEXTOS[f'advancements.{MOD}.{lid}.title'] = titulo
    TEXTOS[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
for k, v in {
    'block.hielo_europeo': ('Hielo de Europa', 'Europan Ice'), 'block.hielo_rojizo': ('Hielo rojizo', 'Reddish Ice'), 'block.escarcha_europea': ('Escarcha de Europa', 'Europan Frost'),
    'block.geiser': ('Géiser de hielo', 'Ice Geyser'), 'block.roca_europea': ('Roca de Europa', 'Europan Rock'), 'block.ladrillos_europeos': ('Ladrillos de Europa', 'Europan Bricks'),
    'block.escaleras_ladrillos_europeos': ('Escaleras de ladrillos de Europa', 'Europan Brick Stairs'), 'block.losa_ladrillos_europeos': ('Losa de ladrillos de Europa', 'Europan Brick Slab'),
    'block.sedimento_abisal': ('Barro abisal', 'Abyssal Mud'), 'block.nodulo_metalico': ('Nódulo metálico', 'Metal Nodule'), 'block.roca_fumarola': ('Roca de fumarola', 'Vent Rock'),
    'block.fumarola': ('Fumarola', 'Hydrothermal Vent'), 'block.gusano_tubo': ('Gusanos de tubo', 'Tube Worms'), 'block.coral_luminoso': ('Coral luminoso', 'Glowing Coral'),
    'block.alga_luminosa': ('Alga luminosa', 'Glowing Kelp'), 'block.mena_cristal_abisal': ('Mena de cristal abisal', 'Abyssal Crystal Ore'),
    'block.generador_hidrotermal': ('Generador hidrotermal', 'Hydrothermal Generator'), 'block.baliza_sonar': ('Baliza de sónar', 'Sonar Beacon'), 'block.lampara_abisal': ('Lámpara abisal', 'Abyssal Lamp'),
    'item.batiscafo': ('Batiscafo', 'Bathyscaphe'), 'entity.batiscafo': ('Batiscafo', 'Bathyscaphe'), 'item.visor_abisal': ('Visor abisal', 'Abyssal Visor'),
    'item.arpon_electrico': ('Arpón eléctrico', 'Electric Harpoon Gun'), 'entity.arpon': ('Arpón', 'Harpoon'), 'item.tridente_leviatan': ('Tridente del leviatán', "Leviathan's Trident"),
    'item.cristal_abisal': ('Cristal abisal', 'Abyssal Crystal'), 'item.esencia_luminosa': ('Esencia luminosa', 'Glowing Essence'), 'item.escama_abisal': ('Escama de leviatán', 'Leviathan Scale'),
    'item.corazon_leviatan': ('Corazón del leviatán', "Leviathan's Heart"), 'item.medusa_europa_spawn_egg': ('Huevo de medusa de Europa', 'Europan Jellyfish Spawn Egg'),
    'item.rape_abisal_spawn_egg': ('Huevo de rape abisal', 'Abyssal Angler Spawn Egg'), 'item.leviatan_spawn_egg': ('Huevo de leviatán', 'Leviathan Spawn Egg'),
    'entity.medusa_europa': ('Medusa de Europa', 'Europan Jellyfish'), 'entity.rape_abisal': ('Rape abisal', 'Abyssal Angler'), 'entity.leviatan': ('Leviatán de Europa', 'Leviathan of Europa'),
    'biome.llanuras_heladas': ('Llanuras de hielo de Europa', 'Europan Ice Plains'), 'biome.caos_europeo': ('Hielo roto de Europa', 'Europan Chaos Terrain'),
    'biome.oceano_europeo': ('Océano de Europa', "Europa's Ocean"),
    'subtitles.geiser': ('Revienta un géiser', 'Geyser erupts'), 'subtitles.batiscafo': ('Zumba un batiscafo', 'Bathyscaphe hums'), 'subtitles.sonar': ('Suena un sónar', 'Sonar pings'),
    'subtitles.arpon': ('Sale un arpón', 'Harpoon fires'), 'subtitles.calambre': ('Salta un calambrazo', 'Electric shock'), 'subtitles.rape': ('Gruñe un rape abisal', 'Angler growls'),
    'subtitles.leviatan': ('Canta el leviatán', 'Leviathan calls'), 'subtitles.leviatan_carga': ('El leviatán embiste', 'Leviathan charges'),
}.items():
    tipo, _, resto = k.partition('.')
    TEXTOS[f'{tipo}.{MOD}.{resto}'] = v
TEXTOS['death.attack.presion'] = ('La presión del océano aplastó a %1$s', '%1$s was crushed by the ocean')
TEXTOS['death.attack.presion.player'] = ('La presión del océano aplastó a %1$s mientras huía de %2$s', '%1$s was crushed by the ocean whilst trying to escape %2$s')
for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    d.update({k: v[idx] for k, v in TEXTOS.items()})
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('Europa:', len(TEXTOS), 'textos,', len(NUEVOS), 'logros')

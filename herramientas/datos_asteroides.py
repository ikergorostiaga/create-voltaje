"""Datos de Voltaje: Espacio 0.7.0: el cinturón de asteroides, el terraformador y el portal estelar. Primero vuelve a hacer los de
datos_europa.py (y esos, los de datos_espacio.py), así que basta con lanzar este.   python3 herramientas/datos_asteroides.py
"""
import json
import os

from datos_espacio import (ACE, B, BAT, CIR, HIE, JUEGO, LANG, MAS, MOD, P, R, SEDA, SOBREVIVE, SUERTE, TENER, TI, U, VACIO, WO, aire, bloque, cosa, cuantos, en, entre, escribir,
                           etiqueta, forma, manchas, receta, seguido, si, tirada, I, ESTAR)
from datos_europa import M, capa, mas

# ------------------------------------------------------------ el mundo (asteroides/SueloAsteroides.java hace las rocas)
escribir(f'{MOD}/dimension_type/asteroides.json', {
    'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': True,
    'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.1, 'fixed_time': 6000, 'logical_height': 320, 'min_y': 0, 'height': 320,
    'effects': P('asteroides'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
CLASES = {'asteroides_carbono': [-2, -0.5], 'asteroides_metal': [-0.5, 0.5], 'asteroides_hielo': [0.5, 2]}
escribir(f'{MOD}/dimension/asteroides.json', {'type': P('asteroides'), 'generator': {
    'type': 'minecraft:noise', 'settings': P('asteroides'), 'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
        {'biome': P(n), 'parameters': {'temperature': t, 'humidity': 0, 'continentalness': 0, 'erosion': 0, 'weirdness': 0, 'depth': 0, 'offset': 0}} for n, t in CLASES.items()]}}})
ROCAS_DE = lambda que: {'type': P('suelo_asteroides'), 'colinas': P('colinas'), 'que': que}
escribir(f'{MOD}/worldgen/noise_settings/asteroides.json', {
    'aquifers_enabled': False, 'ore_veins_enabled': False, 'disable_mob_generation': True, 'legacy_random_source': False,
    'default_block': B('roca_asteroide'), 'default_fluid': {'Name': 'minecraft:air'}, 'sea_level': 0, 'spawn_target': [],
    'noise': {'min_y': 0, 'height': 320, 'size_horizontal': 1, 'size_vertical': 2},
    'noise_router': {**{k: 0.0 for k in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'vegetation', 'continents', 'erosion', 'depth', 'ridges',
                                         'vein_toggle', 'vein_ridged', 'vein_gap')},
                     'temperature': ROCAS_DE('clase'), 'initial_density_without_jaggedness': ROCAS_DE('suelo'), 'final_density': ROCAS_DE('suelo')},
    'surface_rule': seguido(
        si(en('asteroides_hielo'), seguido(si(capa(0), si(manchas('minecraft:surface', 0.25, 2), bloque('regolito_asteroide'))), bloque('hielo_cometa'))),
        # el polvo se queda en lo que mira para arriba, y más en los de carbono
        si(capa(1), si({'type': 'minecraft:not', 'invert': {'type': 'minecraft:steep'}}, seguido(
            si(en('asteroides_carbono'), bloque('regolito_asteroide')), si(manchas('minecraft:surface', -0.1, 2), bloque('regolito_asteroide'))))))})


def veta(n, cosa_, tam, donde, veces, y=(20, 300), expuesta=0.0):
    """Vetas por todo lo alto del cinturón: casi todas caen en el vacío, así que se intentan muchas."""
    escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': 'minecraft:ore', 'config': {
        'size': tam, 'discard_chance_on_air_exposure': expuesta, 'targets': [{'state': B(cosa_), 'target': {'predicate_type': 'minecraft:tag_match', 'tag': P('asteroide')}}]}})
    escribir(f'{MOD}/worldgen/placed_feature/{n}.json', {'feature': P(n), 'placement': [
        {'type': 'minecraft:count', 'count': veces}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': entre(*y)}, {'type': 'minecraft:biome'}]})


veta('manchas_hierro', 'hierro_meteorico', 30, 'metal', 60)
veta('manchas_hielo_azul', 'minecraft:blue_ice', 26, 'hielo', 36)
veta('manchas_roca', 'roca_asteroide', 33, 'hielo', 46)
veta('vetas_diamante', 'mena_diamante_asteroide', 6, 'carbono', 44)
veta('vetas_oro', 'mena_oro_asteroide', 9, 'metal', 60)
veta('vetas_platino', 'mena_platino', 7, 'metal', 60)
veta('vetas_platino_raras', 'mena_platino', 5, 'todos', 22)
veta('vetas_iridio', 'mena_iridio', 3, 'todos', 20)
veta('vetas_helio', 'roca_helio', 8, 'hielo', 40)
escribir(f'{MOD}/worldgen/configured_feature/corazon_asteroide.json', {'type': P('corazon_asteroide'), 'config': {}})
escribir(f'{MOD}/worldgen/placed_feature/corazon_asteroide.json', {'feature': P('corazon_asteroide'), 'placement': []})
VETAS = {'asteroides_carbono': ['vetas_diamante', 'vetas_platino_raras', 'vetas_iridio'], 'asteroides_metal': ['manchas_hierro', 'vetas_oro', 'vetas_platino', 'vetas_iridio'],
         'asteroides_hielo': ['manchas_hielo_azul', 'manchas_roca', 'vetas_helio', 'vetas_platino_raras', 'vetas_iridio']}
for n, vetas in VETAS.items():
    escribir(f'{MOD}/worldgen/biome/{n}.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'fog_color': 0, 'sky_color': 0, 'water_color': 4159204, 'water_fog_color': 329011},
        'carvers': {}, 'features': [[], [], [], [], [], [], M(vetas), [P('corazon_asteroide')], [], [], []],
        'spawners': {**VACIO, 'monster': [{'type': P('dron_minero'), 'weight': 10, 'minCount': 1, 'maxCount': 2}]}, 'spawn_costs': {}})
# el carguero partido (lo hace herramientas/estructuras/asteroides.py), a la deriva entre las rocas
PECIO = P('pecio_minero')
escribir(f'{MOD}/worldgen/template_pool/pecio_minero.json', {'fallback': 'minecraft:empty', 'elements': [
    {'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': PECIO, 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
escribir(f'{MOD}/worldgen/structure/pecio_minero.json', {
    'type': 'minecraft:jigsaw', 'biomes': f'#{P("has_structure/pecio_minero")}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none',
    'start_pool': PECIO, 'size': 1, 'start_height': entre(130, 205), 'max_distance_from_center': 80, 'use_expansion_hack': False})
escribir(f'{MOD}/worldgen/structure_set/pecio_minero.json', {'structures': [{'structure': PECIO, 'weight': 1}],
                                                              'placement': {'type': 'minecraft:random_spread', 'spacing': 18, 'separation': 9, 'salt': 1801010101}})
etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/pecio_minero.json', *M(CLASES))
mas('voltaje/tags/worldgen/structure/escaner/base_lunar.json', PECIO)

# ------------------------------------------------------------ lo que va dejando el terraformador
bicho = lambda n, peso, a, b: {'type': f'minecraft:{n}', 'weight': peso, 'minCount': a, 'maxCount': b}
escribir(f'{MOD}/worldgen/biome/marte_verde.json', {
    'has_precipitation': False, 'temperature': 0.8, 'downfall': 0.6,
    'effects': {'fog_color': 0xC0D8FF, 'sky_color': 0x6FA8FF, 'water_color': 0x3FA0E8, 'water_fog_color': 0x0B3A5C, 'grass_color': 0x6CC04A, 'foliage_color': 0x57B03A,
                'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0}},
    'carvers': {}, 'features': [], 'spawn_costs': {},
    'spawners': {**VACIO, 'creature': [bicho('sheep', 12, 2, 4), bicho('cow', 8, 2, 4), bicho('chicken', 10, 2, 4), bicho('rabbit', 6, 1, 3)]}})
etiqueta(f'{MOD}/tags/block/terraformable.json', *M(['arena_marciana', 'arena_marciana_oscura', 'roca_marciana', 'roca_marciana_clara', 'roca_marciana_oscura', 'mena_hematites', 'hielo_seco']),
         'minecraft:basalt', 'minecraft:packed_ice')

# ------------------------------------------------------------ botín
MENAS = ['mena_platino', 'mena_iridio', 'mena_diamante_asteroide', 'mena_oro_asteroide']
GIGANTES = ['terraformador', 'portal_estelar']
SUELTOS = ['roca_asteroide', 'regolito_asteroide', 'hielo_cometa', 'bloque_platino', 'bloque_iridio'] + GIGANTES
for n in SUELTOS:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [cosa(n)], 'conditions': SOBREVIVE}]})
for n, da, veces in (('mena_platino', 'platino_bruto', [cuantos(1, 2)]), ('mena_iridio', 'iridio_bruto', []), ('mena_diamante_asteroide', 'minecraft:diamond', [cuantos(1, 2)]),
                     ('mena_oro_asteroide', 'minecraft:raw_gold', [cuantos(1, 3)]), ('hierro_meteorico', 'minecraft:raw_iron', [cuantos(2, 4)])):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        cosa(n, conditions=SEDA), cosa(da, functions=veces + [SUERTE, {'function': 'minecraft:explosion_decay'}])]}]}]})
for n, cosas in (('dron_minero', [('voltaje:circuito', 0, 2), ('voltaje:bobina_cobre', 0, 2), ('platino_bruto', 0, 1), ('minecraft:redstone', 1, 3)]),):
    escribir(f'{MOD}/loot_table/entities/{n}.json', {'type': 'minecraft:entity', 'pools': [
        {'rolls': 1, 'entries': [cosa(q, functions=[cuantos(a, b), MAS(1)])]} for q, a, b in cosas]})
escribir(f'{MOD}/loot_table/chests/puesto_minero.json', {'type': 'minecraft:chest', 'pools': [
    tirada((1, 2), cosa('platino_bruto', weight=5, functions=[cuantos(2, 5)]), cosa('hierro_meteorico', weight=5, functions=[cuantos(3, 9)]), cosa('lingote_titanio', weight=4, functions=[cuantos(2, 6)])),
    tirada((2, 4), cosa('bombona_oxigeno', weight=5, functions=[aire(600)]), cosa('voltaje:circuito', weight=5, functions=[cuantos(2, 5)]), cosa(BAT, weight=2),
           cosa('minecraft:cooked_beef', weight=5, functions=[cuantos(3, 9)]), cosa('panel_base', weight=4, functions=[cuantos(6, 16)]), cosa('helio3', weight=3, functions=[cuantos(1, 3)]),
           cosa('hielo_cometa', weight=4, functions=[cuantos(4, 12)]))]})
escribir(f'{MOD}/loot_table/chests/pecio_minero.json', {'type': 'minecraft:chest', 'pools': [
    tirada((2, 3), cosa('platino_bruto', weight=8, functions=[cuantos(3, 9)]), cosa('iridio_bruto', weight=4, functions=[cuantos(1, 3)]), cosa('minecraft:raw_gold', weight=6, functions=[cuantos(4, 12)]),
           cosa('hierro_meteorico', weight=6, functions=[cuantos(4, 12)]), cosa('minecraft:diamond', weight=4, functions=[cuantos(2, 5)])),
    tirada((2, 4), cosa('lingote_titanio', weight=6, functions=[cuantos(3, 8)]), cosa('voltaje:circuito', weight=6, functions=[cuantos(2, 6)]), cosa('voltaje:superordenador', weight=1),
           cosa('helio3', weight=4, functions=[cuantos(2, 6)]), cosa('voltaje:motor_electrico', weight=2), cosa('bombona_oxigeno', weight=4, functions=[aire(600)]),
           cosa('viga_estacion', weight=4, functions=[cuantos(6, 16)]), cosa('minecraft:tnt', weight=3, functions=[cuantos(2, 6)]))]})

# ------------------------------------------------------------ etiquetas
CON_PICO = ['roca_asteroide', 'hierro_meteorico', 'hielo_cometa', 'bloque_platino', 'bloque_iridio'] + MENAS
etiqueta(f'{MOD}/tags/block/asteroide.json', *M(['roca_asteroide', 'regolito_asteroide', 'hierro_meteorico', 'hielo_cometa']), 'minecraft:blue_ice')
mas('minecraft/tags/block/mineable/pickaxe.json', *M(CON_PICO + GIGANTES + ['pieza_gigante']))
mas('minecraft/tags/block/mineable/shovel.json', P('regolito_asteroide'))
mas(f'{MOD}/tags/block/polvo_lunar.json', P('regolito_asteroide'))
mas('minecraft/tags/block/needs_iron_tool.json', *M(['mena_platino', 'mena_diamante_asteroide', 'mena_oro_asteroide', 'bloque_platino']))
mas('minecraft/tags/block/needs_stone_tool.json', P('hierro_meteorico'))
mas('minecraft/tags/block/needs_diamond_tool.json', *M(['mena_iridio', 'bloque_iridio']))
mas('minecraft/tags/block/beacon_base_blocks.json', *M(['bloque_platino', 'bloque_iridio']))
mas('minecraft/tags/item/beacon_payment_items.json', *M(['lingote_platino', 'lingote_iridio']))
mas('minecraft/tags/block/ice.json', P('hielo_cometa'))
mas('minecraft/tags/entity_type/fall_damage_immune.json', P('dron_minero'))
mas('voltaje/tags/entity_type/no_atrapable.json', P('nave_minera'))
for t in ('block', 'item'):
    etiqueta(f'c/tags/{t}/ores/platinum.json', P('mena_platino'))
    etiqueta(f'c/tags/{t}/ores/iridium.json', P('mena_iridio'))
    mas(f'c/tags/{t}/ores/diamond.json', P('mena_diamante_asteroide'))
    mas(f'c/tags/{t}/ores/gold.json', P('mena_oro_asteroide'))
    mas(f'c/tags/{t}/ores.json', *M(MENAS))
    etiqueta(f'c/tags/{t}/storage_blocks/platinum.json', P('bloque_platino'))
    etiqueta(f'c/tags/{t}/storage_blocks/iridium.json', P('bloque_iridio'))
    mas(f'c/tags/{t}/storage_blocks.json', '#c:storage_blocks/platinum', '#c:storage_blocks/iridium')
for metal, ingles in (('platino', 'platinum'), ('iridio', 'iridium')):
    etiqueta(f'c/tags/item/raw_materials/{ingles}.json', P(f'{metal}_bruto'))
    etiqueta(f'c/tags/item/ingots/{ingles}.json', P(f'lingote_{metal}'))
    mas('c/tags/item/raw_materials.json', f'#c:raw_materials/{ingles}')
    mas('c/tags/item/ingots.json', f'#c:ingots/{ingles}')

# ------------------------------------------------------------ recetas
PL, IR = '#c:ingots/platinum', '#c:ingots/iridium'
forma('nave_minera', ['GOG', 'WSW', 'LBL'], {'G': 'cristal_base', 'O': 'bombona_oxigeno', 'W': 'bloque_titanio', 'S': 'voltaje:superordenador', 'L': 'voltaje:excavadora', 'B': 'voltaje:bateria_litio'})
forma('terraformador', ['CHC', 'PSP', 'TKT'], {'C': 'cristal_base', 'H': 'huerto_espacial', 'P': 'bloque_platino', 'S': 'voltaje:superordenador', 'T': 'bloque_titanio', 'K': 'voltaje:controlador_clima'})
# salen dos: uno solo no lleva a ninguna parte
forma('portal_estelar', ['IRI', 'PSP', 'ILI'], {'I': IR, 'R': 'corazon_reina', 'P': 'bloque_platino', 'S': 'voltaje:superordenador', 'L': 'corazon_leviatan'}, n=2)
for metal, ingles, clave in (('platino', 'platinum', PL), ('iridio', 'iridium', IR)):
    forma(f'bloque_{metal}', ['TTT', 'TTT', 'TTT'], {'T': clave}, 'building')
    receta(f'lingote_{metal}_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I(f'bloque_{metal}')], 'result': {'id': P(f'lingote_{metal}'), 'count': 9}})
    for de, corto in ((f'#c:ores/{ingles}', 'mena'), (f'{metal}_bruto', 'bruto')):
        # el iridio no se funde en un horno normal
        for tipo, t in (('smelting', 200), ('blasting', 100)) if metal == 'platino' else (('blasting', 300),):
            receta(f'lingote_{metal}_{tipo}_{corto}', {'type': f'minecraft:{tipo}', 'category': 'misc', 'cookingtime': t, 'experience': 1.5, 'ingredient': I(de), 'result': {'id': P(f'lingote_{metal}')}})
    receta(f'mena_{metal}_triturada', {'type': 'create:crushing', 'ingredients': [I(f'#c:ores/{ingles}')], 'processing_time': 400, 'results': [
        {'id': P(f'{metal}_bruto')}, {'chance': 0.75, 'id': P(f'{metal}_bruto')}, {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': P('roca_asteroide')}]})
receta('roca_asteroide_triturada', {'type': 'create:crushing', 'ingredients': [I('roca_asteroide')], 'processing_time': 200, 'results': [
    {'id': P('regolito_asteroide')}, {'chance': 0.1, 'id': 'minecraft:iron_nugget', 'count': 2}, {'chance': 0.01, 'id': P('platino_bruto')}]})
receta('hierro_meteorico_triturado', {'type': 'create:crushing', 'ingredients': [I('hierro_meteorico')], 'processing_time': 250, 'results': [
    {'id': 'create:crushed_raw_iron', 'count': 4}, {'chance': 0.25, 'id': 'create:crushed_raw_nickel'}, {'chance': 0.75, 'id': 'create:experience_nugget'}]})

# ------------------------------------------------------------ logros
NUEVOS = [
    ('asteroides', 'marte', 'roca_asteroide', 'goal', ('Entre piedras', 'Between Rocks'), ('Llega al cinturón de asteroides', 'Reach the asteroid belt'), JUEGO),
    ('nave_minera', 'asteroides', 'nave_minera', 'goal', ('Pico y propulsor', 'Pick and Thruster'), ('Pica un asteroide con la nave minera', 'Mine an asteroid with the mining ship'), JUEGO),
    ('pecio_minero', 'asteroides', 'viga_estacion', 'goal', ('Turno 44', 'Shift 44'), ('Encuentra el carguero perdido', 'Find the lost freighter'), ESTAR(PECIO)),
    ('iridio', 'nave_minera', 'lingote_iridio', 'goal', ('El corazón de la roca', 'Heart of the Rock'), ('Consigue un lingote de iridio', 'Get an iridium ingot'), TENER('lingote_iridio')),
    ('terraformador', 'marte', 'terraformador', 'goal', ('Un respiro', 'A Breath of Air'), ('Haz crecer una zona verde en Marte con el terraformador', 'Grow a green zone on Mars with the terraformer'), JUEGO),
    ('marte_verde', 'terraformador', 'minecraft:oak_sapling', 'challenge', ('Planeta B', 'Planet B'), ('Lleva el terraformador hasta el final: 48 bloques a la redonda', 'Bring the terraformer to the very end: 48 blocks all around'), JUEGO),
    ('portal_estelar', 'iridio', 'portal_estelar', 'challenge', ('A un paso', 'One Step Away'), ('Cruza un portal estelar a otro mundo', 'Walk through a star portal into another world'), JUEGO),
]
TEXTOS = {}


def logros(lista):
    for lid, padre, icono, marco, titulo, desc, criterio in lista:
        escribir(f'{MOD}/advancement/{lid}.json', {
            'parent': P(padre), 'display': {
                'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                'frame': marco, 'show_toast': True, 'announce_to_chat': True, 'hidden': False},
            'criteria': {'hecho': criterio}, 'requirements': [['hecho']]})
        TEXTOS[f'advancements.{MOD}.{lid}.title'] = titulo
        TEXTOS[f'advancements.{MOD}.{lid}.description'] = desc


# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.terraformador': ('Terraformador', 'Terraformer'), 'block.pieza_gigante': ('Pieza de una máquina gigante', 'Giant Machine Part'), 'biome.marte_verde': ('Marte verde', 'Green Mars'),
    'block.portal_estelar': ('Portal estelar', 'Star Portal'),
    'block.roca_asteroide': ('Roca de asteroide', 'Asteroid Rock'), 'block.regolito_asteroide': ('Polvo de asteroide', 'Asteroid Dust'), 'block.hierro_meteorico': ('Hierro meteórico', 'Meteoric Iron'),
    'block.hielo_cometa': ('Hielo de cometa', 'Comet Ice'), 'block.mena_platino': ('Mena de platino', 'Platinum Ore'), 'block.mena_iridio': ('Mena de iridio', 'Iridium Ore'),
    'block.mena_diamante_asteroide': ('Mena de diamante de asteroide', 'Asteroid Diamond Ore'), 'block.mena_oro_asteroide': ('Mena de oro de asteroide', 'Asteroid Gold Ore'),
    'block.bloque_platino': ('Bloque de platino', 'Block of Platinum'), 'block.bloque_iridio': ('Bloque de iridio', 'Block of Iridium'),
    'item.platino_bruto': ('Platino en bruto', 'Raw Platinum'), 'item.lingote_platino': ('Lingote de platino', 'Platinum Ingot'), 'item.iridio_bruto': ('Iridio en bruto', 'Raw Iridium'),
    'item.lingote_iridio': ('Lingote de iridio', 'Iridium Ingot'), 'item.nave_minera': ('Nave minera', 'Mining Ship'), 'entity.nave_minera': ('Nave minera', 'Mining Ship'),
    'entity.dron_minero': ('Dron minero rebelde', 'Rogue Mining Drone'), 'item.dron_minero_spawn_egg': ('Huevo de dron minero rebelde', 'Rogue Mining Drone Spawn Egg'),
    'biome.asteroides_carbono': ('Asteroides de carbono', 'Carbon Asteroids'), 'biome.asteroides_metal': ('Asteroides de metal', 'Metal Asteroids'), 'biome.asteroides_hielo': ('Asteroides de hielo', 'Ice Asteroids'),
    'subtitles.nave_minera': ('Zumba una nave minera', 'Mining ship hums'), 'subtitles.laser_nave': ('Láser de picar', 'Mining laser'), 'subtitles.dron_rebelde': ('Zumba un dron rebelde', 'Rogue drone whirs'),
    'subtitles.terraformador': ('Sopla un terraformador', 'Terraformer breathes'), 'subtitles.portal_giro': ('Gira un portal estelar', 'Star portal spins'),
    'subtitles.portal_cierre': ('Encaja un cierre', 'Chevron locks'), 'subtitles.portal_abrir': ('Se abre un portal estelar', 'Star portal opens'), 'subtitles.portal': ('Ondula un portal estelar', 'Star portal ripples'),
    'subtitles.portal_pasar': ('Alguien cruza un portal', 'Someone crosses a portal'), 'subtitles.portal_cerrar': ('Se cierra un portal estelar', 'Star portal closes'),
    'subtitles.dron_apunta': ('Un dron rebelde apunta', 'Rogue drone aims'), 'subtitles.dron_dispara': ('Un dron rebelde dispara', 'Rogue drone fires'),
}
logros(NUEVOS)
for k, v in NOMBRES.items():
    tipo, _, resto = k.partition('.')
    TEXTOS[f'{tipo}.{MOD}.{resto}'] = v
for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    d.update({k: v[idx] for k, v in TEXTOS.items()})
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('Asteroides:', len(TEXTOS), 'textos')

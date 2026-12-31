"""Datos de Voltaje: Jurásico: recetas, botín, etiquetas, fósiles en el mundo, estructuras, logros y traducciones (con los textos de Ponder, que se leen
de JurasicoPonderScenes.java para que sean iguales).   python3 herramientas/datos_jurasico.py
"""
import json
import os
import re

MOD = 'voltaje_jurasico'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'jurasico', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'jurasico')
os.makedirs(LANG, exist_ok=True)
ESPECIES = {'trex': ('Tiranosaurio', 'Tyrannosaurus'), 'raptor': ('Velociraptor', 'Velociraptor'), 'dilofosaurio': ('Dilofosaurio', 'Dilophosaurus'), 'triceratops': ('Triceratops', 'Triceratops'),
            'estegosaurio': ('Estegosaurio', 'Stegosaurus'), 'anquilosaurio': ('Anquilosaurio', 'Ankylosaurus'), 'braquiosaurio': ('Braquiosaurio', 'Brachiosaurus'), 'pteranodon': ('Pteranodon', 'Pteranodon'),
            'mosasaurio': ('Mosasaurio', 'Mosasaurus')}


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def etiqueta(ruta, *valores):
    escribir(ruta, {'values': list(valores)})


P = lambda n: f'{MOD}:{n}'
R = lambda n: n if ':' in n else P(n)
I = lambda v: {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': R(nombre), 'count': n}})


CIR, BOB, ACE, BAT = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:bateria_portatil'
forma('limpiadora_fosiles', ['AGA', 'GBG', 'AXA'], {'A': ACE, 'G': 'minecraft:glass', 'B': 'minecraft:brush', 'X': CIR}, 'redstone')
forma('secuenciador_adn', ['PDG', 'XSX', 'ABA'], {'P': 'minecraft:glass_pane', 'D': 'minecraft:diamond', 'G': 'minecraft:glass', 'X': CIR, 'S': 'voltaje:jeringuilla', 'A': ACE, 'B': BOB}, 'redstone')
forma('incubadora_dinos', ['AGA', 'BHB', 'AXA'], {'A': ACE, 'G': 'minecraft:glass', 'B': BOB, 'H': 'minecraft:hay_block', 'X': CIR}, 'redstone')
forma('poste_contencion', ['L', 'A', 'B'], {'L': 'minecraft:redstone_lamp', 'A': ACE, 'B': BOB}, 'building', n=2)
forma('puerta_parque', ['TST', 'MAM', 'MXM'], {'T': 'minecraft:torch', 'S': '#minecraft:signs', 'M': '#minecraft:logs', 'A': ACE, 'X': CIR}, 'redstone')
forma('comedero_dinos', ['P P', 'PHP', 'NPN'], {'P': '#minecraft:planks', 'H': 'minecraft:wheat', 'N': 'minecraft:iron_nugget'}, 'misc')
forma('rifle_dardos', ['  S', 'AAX', 'PB '], {'S': 'minecraft:spyglass', 'A': ACE, 'X': CIR, 'P': '#minecraft:planks', 'B': BAT}, 'equipment')
forma('dardo', ['N', 'E', 'F'], {'N': 'minecraft:iron_nugget', 'E': 'minecraft:fermented_spider_eye', 'F': 'minecraft:feather'}, 'equipment', n=4)
forma('dardo', ['NNN', 'NVN', 'FFF'], {'N': 'minecraft:iron_nugget', 'V': 'veneno_dilo', 'F': 'minecraft:feather'}, 'equipment', n=16, archivo='dardo_veneno')
forma('silla_dino', ['LSL', 'C C', 'N N'], {'L': 'minecraft:leather', 'S': 'minecraft:saddle', 'C': 'minecraft:string', 'N': 'minecraft:gold_nugget'}, 'equipment')
for tipo, t in (('smelting', 200), ('smoking', 100), ('campfire_cooking', 600)):
    receta(f'carne_dino_asada_{tipo}', {'type': f'minecraft:{tipo}', 'category': 'food', 'ingredient': I('carne_dino'), 'result': {'id': P('carne_dino_asada')}, 'experience': 0.5, 'cookingtime': t})

# ------------------------------------------------------------ etiquetas
FOSILES = ['fosil_piedra', 'fosil_pizarra', 'fosil_arenisca', 'fosil_fondo']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in FOSILES[:3] + ['mena_ambar', 'limpiadora_fosiles', 'secuenciador_adn', 'incubadora_dinos', 'poste_contencion', 'cable_valla', 'puerta_parque', 'hoja_puerta', 'comedero_dinos']])
etiqueta('minecraft/tags/block/mineable/shovel.json', P('fosil_fondo'))
etiqueta('minecraft/tags/block/mineable/axe.json', P('puerta_parque'), P('hoja_puerta'), P('comedero_dinos'))
etiqueta('minecraft/tags/item/meat.json', P('carne_dino'), P('carne_dino_asada'))
etiqueta('minecraft/tags/entity_type/can_breathe_under_water.json', P('mosasaurio'))
etiqueta('minecraft/tags/entity_type/aquatic.json', P('mosasaurio'))
etiqueta('minecraft/tags/entity_type/fall_damage_immune.json', P('pteranodon'))
etiqueta('voltaje/tags/entity_type/sin_adn.json', *[P(e) for e in ESPECIES])
etiqueta('voltaje/tags/item/no_replicable.json', P('huevo_dino'), P('adn_dino'), P('ambar'))

# ------------------------------------------------------------ botín
vive = [{'condition': 'minecraft:survives_explosion'}]


def suelta(n, *cond, que=None):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(que or n)}], 'conditions': vive + list(cond)}]})


SEDA = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}


def mena(n, que, lo=1, hi=1):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        {'type': 'minecraft:item', 'name': P(n), 'conditions': [SEDA]},
        {'type': 'minecraft:item', 'name': P(que), 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}},
                                                                  {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'function': 'minecraft:explosion_decay'}]}]}]}]})


for f in FOSILES[:3]:
    mena(f, 'fosil', 1, 2)
mena('fosil_fondo', 'fosil_marino', 1, 2); mena('mena_ambar', 'ambar')
for m in ('limpiadora_fosiles', 'secuenciador_adn', 'incubadora_dinos', 'puerta_parque', 'comedero_dinos'):
    suelta(m)
suelta('poste_contencion', {'condition': 'minecraft:block_state_property', 'block': P('poste_contencion'), 'properties': {'parte': '0'}})

n_ = lambda lo, hi: {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}
SAQUEO = lambda hi: {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': hi}}
ASAR = {'function': 'minecraft:furnace_smelt', 'conditions': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'flags': {'is_on_fire': True}}}]}
for e, (carne, hueso, mas) in {'trex': (9, 5, None), 'raptor': (2, 2, ('minecraft:feather', 0, 3)), 'dilofosaurio': (2, 2, ('veneno_dilo', 1, 3)), 'triceratops': (7, 4, ('minecraft:leather', 2, 5)), 'estegosaurio': (6, 4, ('minecraft:leather', 2, 4)),
                                'anquilosaurio': (5, 5, ('minecraft:armadillo_scute', 2, 5)), 'braquiosaurio': (16, 8, ('minecraft:leather', 4, 9)), 'pteranodon': (2, 2, ('minecraft:phantom_membrane', 0, 2)), 'mosasaurio': (9, 5, ('minecraft:prismarine_shard', 0, 4))}.items():
    pools = [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P('carne_dino'), 'functions': [n_(max(1, carne // 2), carne), ASAR, SAQUEO(1)]}]}, {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone', 'functions': [n_(hueso // 2, hueso), SAQUEO(1)]}]}]
    if mas:
        pools.append({'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': R(mas[0]), 'functions': [n_(mas[1], mas[2]), SAQUEO(1)]}]})
    escribir(f'{MOD}/loot_table/entities/{e}.json', {'type': 'minecraft:entity', 'random_sequence': P(f'entities/{e}'), 'pools': pools})


def ob(n, peso, cuantos=None, **comp):
    f = ([n_(*cuantos)] if cuantos else []) + ([{'function': 'minecraft:set_components', 'components': {P(k): v for k, v in comp.items()}}] if comp else [])
    return {'type': 'minecraft:item', 'name': R(n), 'weight': peso, **({'functions': f} if f else {})}


def cofre(n, *tandas, tipo='chest', carpeta='chests'):
    escribir(f'{MOD}/loot_table/{carpeta}/{n}.json', {'type': f'minecraft:{tipo}', 'random_sequence': P(f'{carpeta}/{n}'), 'pools': [
        {'rolls': t[0] if isinstance(t[0], int) else {'type': 'minecraft:uniform', 'min': t[0][0], 'max': t[0][1]}, 'entries': list(t[1])} for t in tandas]})


nada = lambda peso: {'type': 'minecraft:empty', 'weight': peso}
ADNS = lambda peso, *q: [ob('adn_dino', peso, None, especie=e, genoma=g) for e, g in q]
cofre('coche', ((3, 5), [ob('minecraft:iron_ingot', 14, (1, 5)), ob('voltaje:circuito', 10, (1, 2)), ob('dardo', 16, (2, 8)), ob('minecraft:bread', 14, (1, 4)), ob('minecraft:map', 6), ob('voltaje:bateria_portatil', 4), ob('fosil', 14, (1, 3)), ob('minecraft:lantern', 8, (1, 2))]))
cofre('laboratorio', ((3, 5), [ob('ambar', 16, (1, 2)), ob('fosil', 20, (2, 5)), ob('minecraft:glass_bottle', 12, (1, 4)), ob('voltaje:jeringuilla', 10), ob('voltaje:circuito', 14, (1, 4)), ob('voltaje:lingote_acero', 14, (2, 6)), ob('minecraft:egg', 10, (1, 3))]),
      ((1, 2), ADNS(6, ('raptor', 45), ('dilofosaurio', 45), ('triceratops', 40), ('estegosaurio', 40), ('anquilosaurio', 40), ('trex', 30), ('braquiosaurio', 30))), (1, [nada(70), *[ob('huevo_dino', 8, None, especie=e, tono=t) for t, e in enumerate(('raptor', 'dilofosaurio', 'triceratops'))]]))
cofre('torre', (1, [ob('rifle_dardos', 1)]), (1, [ob('dardo', 1, (8, 20))]), ((2, 3), [ob('silla_dino', 10), ob('veneno_dilo', 12, (1, 3)), ob('minecraft:cooked_beef', 14, (2, 6)), ob('voltaje:bateria_portatil', 8), ob('minecraft:spyglass', 8), ob('poste_contencion', 14, (2, 6))]))
cofre('yacimiento', ((4, 6), [ob('fosil', 24, (1, 4)), ob('ambar', 10, (1, 2)), ob('fosil_marino', 6, (1, 2)), ob('minecraft:brush', 10), ob('minecraft:bone', 14, (2, 7)), ob('minecraft:bread', 12, (1, 4)), ob('minecraft:map', 8), ob('minecraft:iron_pickaxe', 5), ob('minecraft:emerald', 8, (1, 4)), ob('minecraft:lead', 5)]))
escribir(f'{MOD}/loot_table/archaeology/yacimiento.json', {'type': 'minecraft:archaeology', 'random_sequence': P('archaeology/yacimiento'), 'pools': [{'rolls': 1, 'entries': [
    ob('fosil', 30), ob('ambar', 10), ob('fosil_marino', 6), ob('minecraft:bone', 14), ob('minecraft:flint', 8), ob('minecraft:emerald', 4), *ADNS(2, ('raptor', 30), ('triceratops', 30), ('estegosaurio', 30), ('trex', 20))]}]})

# ------------------------------------------------------------ los fósiles por el mundo
T_ = lambda t: {'predicate_type': 'minecraft:tag_match', 'tag': t}
B_ = lambda b: {'predicate_type': 'minecraft:block_match', 'block': b}
S_ = lambda n: {'Name': P(n)}
BIOMAS = {'fosiles': '#minecraft:is_overworld', 'fosiles_arena': ['minecraft:desert', 'minecraft:badlands', 'minecraft:eroded_badlands', 'minecraft:wooded_badlands', 'minecraft:beach'], 'fosiles_mar': '#minecraft:is_ocean', 'ambar': '#minecraft:is_overworld',
          'ambar_selva': ['minecraft:jungle', 'minecraft:sparse_jungle', 'minecraft:bamboo_jungle', 'minecraft:mangrove_swamp', 'minecraft:swamp', 'minecraft:dark_forest']}
for n, tam, cuantas, lo, hi, blancos in (
        ('fosiles', 5, 5, -30, 110, [(T_('minecraft:stone_ore_replaceables'), 'fosil_piedra'), (T_('minecraft:deepslate_ore_replaceables'), 'fosil_pizarra')]),
        ('fosiles_arena', 6, 14, 48, 100, [(B_('minecraft:sandstone'), 'fosil_arenisca'), (B_('minecraft:red_sandstone'), 'fosil_arenisca'), (B_('minecraft:terracotta'), 'fosil_arenisca'), (B_('minecraft:orange_terracotta'), 'fosil_arenisca')]),
        ('fosiles_mar', 5, 16, 20, 62, [(B_('minecraft:gravel'), 'fosil_fondo'), (B_('minecraft:sand'), 'fosil_fondo'), (B_('minecraft:sandstone'), 'fosil_fondo')]),
        ('ambar', 3, 2, -10, 70, [(T_('minecraft:stone_ore_replaceables'), 'mena_ambar')]), ('ambar_selva', 4, 6, 20, 90, [(T_('minecraft:stone_ore_replaceables'), 'mena_ambar')])):
    escribir(f'{MOD}/worldgen/configured_feature/{n}.json', {'type': 'minecraft:ore', 'config': {'size': tam, 'discard_chance_on_air_exposure': 0.0, 'targets': [{'target': t, 'state': S_(b)} for t, b in blancos]}})
    escribir(f'{MOD}/worldgen/placed_feature/{n}.json', {'feature': P(n), 'placement': [{'type': 'minecraft:count', 'count': cuantas}, {'type': 'minecraft:in_square'},
                                                                                     {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:uniform', 'min_inclusive': {'absolute': lo}, 'max_inclusive': {'absolute': hi}}}, {'type': 'minecraft:biome'}]})
    escribir(f'{MOD}/neoforge/biome_modifier/{n}.json', {'type': 'neoforge:add_features', 'biomes': BIOMAS[n], 'features': P(n), 'step': 'underground_ores'})

# ------------------------------------------------------------ el parque y los yacimientos
for n, hondo, conjunto, separa, junto, sal, tierra, biomas in (
        ('parque_abandonado', 1, 'parques', 34, 12, 1993061101, 'beard_thin', 'jungle sparse_jungle bamboo_jungle forest flower_forest birch_forest plains sunflower_plains savanna taiga meadow old_growth_birch_forest'),
        ('yacimiento', 5, 'yacimientos', 22, 8, 1993061117, 'none', 'desert badlands eroded_badlands savanna savanna_plateau plains')):
    escribir(f'{MOD}/worldgen/template_pool/{n}.json', {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {'element_type': 'minecraft:single_pool_element', 'location': P(n), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
    escribir(f'{MOD}/worldgen/structure/{n}.json', {'type': 'minecraft:jigsaw', 'biomes': f'#{MOD}:has_structure/{n}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': tierra, 'start_pool': P(n), 'size': 1,
                                                    'start_height': {'absolute': -hondo}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
    escribir(f'{MOD}/worldgen/structure_set/{conjunto}.json', {'structures': [{'structure': P(n), 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': separa, 'separation': junto, 'salt': sal}})
    etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/{n}.json', *['minecraft:' + b for b in biomas.split()])

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
SITIO = lambda n: {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'structures': P(n)}}}]}}
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'fosil', 'task', ('Voltaje: Jurásico', 'Voltaje: Jurassic'), ('Hace 65 millones de años...', '65 million years ago...'), {'trigger': 'minecraft:tick'}),
    ('fosil', 'root', 'fosil', 'task', ('Cavando hondo', 'Digging Deep'), ('Encuentra un fósil en la piedra, en la arenisca o en el fondo del mar', 'Find a fossil in stone, in sandstone or on the sea floor'), {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': [P('fosil'), P('fosil_marino')]}]}}),
    ('ambar', 'fosil', 'ambar', 'task', ('Un mosquito con suerte', 'One Lucky Mosquito'), ('Consigue un trozo de ámbar', 'Get a piece of amber'), TENER('ambar')),
    ('adn', 'fosil', 'adn_dino', 'task', ('Sangre de hace 65 millones de años', '65-Million-Year-Old Blood'), ('Saca ADN de un fósil con la Limpiadora', 'Extract DNA from a fossil with the Cleaner'), TENER('adn_dino')),
    ('huevo', 'adn', 'huevo_dino', 'goal', ('La vida se abre camino', 'Life Finds a Way'), ('Monta un huevo entero en el Secuenciador', 'Assemble a whole egg in the Sequencer'), TENER('huevo_dino')),
    ('nacer', 'huevo', 'incubadora_dinos', 'goal', ('¡Ha nacido!', "It's Hatching!"), ('Incuba tu primer dinosaurio', 'Hatch your first dinosaur'), JUEGO),
    ('adulto', 'nacer', 'carne_dino', 'task', ('Cómo crecen', 'They Grow So Fast'), ('Cría un dinosaurio hasta que sea adulto', 'Raise a dinosaur to adulthood'), JUEGO),
    ('montar', 'adulto', 'silla_dino', 'goal', ('Agárrate fuerte', 'Hold On Tight'), ('Móntate en un dinosaurio', 'Ride a dinosaur'), JUEGO),
    ('montar_trex', 'montar', 'silla_dino', 'challenge', ('El rey a tus pies', 'The King Beneath You'), ('Móntate en un tiranosaurio', 'Ride a tyrannosaurus'), JUEGO),
    ('huevo_propio', 'adulto', 'huevo_dino', 'goal', ('Sin ayuda del laboratorio', 'No Lab Required'), ('Consigue que tus dinosaurios pongan un huevo', 'Get your dinosaurs to lay an egg'), JUEGO),
    ('vallas', 'root', 'poste_contencion', 'task', ('Diez mil voltios', 'Ten Thousand Volts'), ('Fabrica un Poste de contención', 'Craft a Containment Post'), TENER('poste_contencion')),
    ('puerta', 'vallas', 'puerta_parque', 'goal', ('Bienvenidos al parque', 'Welcome to the Park'), ('Fabrica la Puerta del parque', 'Craft the Park Gate'), TENER('puerta_parque')),
    ('domar', 'vallas', 'rifle_dardos', 'goal', ('Dulces sueños', 'Sweet Dreams'), ('Doma a un dinosaurio salvaje: duérmelo y dale de comer', 'Tame a wild dinosaur: put it to sleep and feed it'), JUEGO),
    ('parque', 'root', 'minecraft:jungle_sapling', 'goal', ('No reparamos en gastos', 'We Spared No Expense'), ('Encuentra el parque abandonado', 'Find the abandoned park'), SITIO('parque_abandonado')),
    ('todos', 'huevo', 'secuenciador_adn', 'challenge', ('El arca', 'The Ark'), ('Consigue el ADN o el huevo de los nueve dinosaurios', 'Get the DNA or the egg of all nine dinosaurs'), None),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}}
    if criterio:
        d.update(criteria={'hecho': criterio}, requirements=[['hecho']])
    else:
        d.update(criteria={e: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': [P('adn_dino'), P('huevo_dino')], 'components': {P('especie'): e}}]}} for e in ESPECIES}, requirements=[[e] for e in ESPECIES])
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/jl_sillar.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'trex': ('Tiranosaurio gruñe', 'Tyrannosaurus growls'), 'trex_rugido': ('¡Tiranosaurio ruge!', 'Tyrannosaurus roars!'), 'raptor': ('Velociraptor ladra', 'Velociraptor barks'), 'raptor_ataque': ('Velociraptor chilla', 'Velociraptor screeches'),
       'dilofosaurio': ('Dilofosaurio arrulla', 'Dilophosaurus coos'), 'herbivoro': ('Dinosaurio muge', 'Dinosaur bellows'), 'braquiosaurio': ('Braquiosaurio canta', 'Brachiosaurus sings'), 'pteranodon': ('Pteranodon grita', 'Pteranodon shrieks'),
       'mosasaurio': ('Mosasaurio gime', 'Mosasaurus moans'), 'paso_gigante': ('Algo enorme camina', 'Something huge walks'), 'mordisco': ('Dinosaurio muerde', 'Dinosaur bites'), 'escupitajo': ('Dilofosaurio escupe', 'Dilophosaurus spits'),
       'rifle_dardos': ('Rifle de dardos dispara', 'Dart rifle fires'), 'valla_chispazo': ('Valla da calambre', 'Fence zaps'), 'alarma_parque': ('Alarma del parque', 'Park alarm'), 'porton': ('Puerta del parque se mueve', 'Park gate moves'),
       'huevo_rompe': ('Huevo se rompe', 'Egg cracks'), 'limpiar_fosil': ('Cepillo limpia', 'Brush cleans'), 'secuenciar': ('Secuenciador lee', 'Sequencer reads')}
for k, v in {
    'itemGroup.voltaje_jurasico': ('Voltaje: Jurásico', 'Voltaje: Jurassic'),
    'block.fosil_piedra': ('Fósil en piedra', 'Fossil in Stone'), 'block.fosil_pizarra': ('Fósil en pizarra profunda', 'Fossil in Deepslate'), 'block.fosil_arenisca': ('Fósil en arenisca', 'Fossil in Sandstone'), 'block.fosil_fondo': ('Fósil del fondo del mar', 'Sea Floor Fossil'),
    'block.mena_ambar': ('Ámbar en piedra', 'Amber in Stone'), 'block.limpiadora_fosiles': ('Limpiadora de fósiles', 'Fossil Cleaner'), 'block.secuenciador_adn': ('Secuenciador de ADN', 'DNA Sequencer'), 'block.incubadora_dinos': ('Incubadora de dinosaurios', 'Dinosaur Incubator'),
    'block.poste_contencion': ('Poste de contención', 'Containment Post'), 'block.cable_valla': ('Cable de la valla', 'Fence Wire'), 'block.puerta_parque': ('Puerta del parque', 'Park Gate'), 'block.hoja_puerta': ('Hoja de la puerta', 'Gate Door'),
    'block.comedero_dinos': ('Comedero de dinosaurios', 'Dinosaur Feeder'),
    'item.fosil': ('Fósil', 'Fossil'), 'item.fosil_marino': ('Fósil marino', 'Marine Fossil'), 'item.ambar': ('Ámbar', 'Amber'), 'item.adn_dino': ('ADN de dinosaurio', 'Dinosaur DNA'), 'item.adn_dino.de': ('ADN de %s', '%s DNA'),
    'item.huevo_dino': ('Huevo de dinosaurio', 'Dinosaur Egg'), 'item.huevo_dino.de': ('Huevo de %s', '%s Egg'), 'item.silla_dino': ('Silla de dinosaurio', 'Dinosaur Saddle'), 'item.rifle_dardos': ('Rifle de dardos', 'Dart Rifle'),
    'item.dardo': ('Dardo tranquilizante', 'Tranquilizer Dart'), 'item.veneno_dilo': ('Veneno de dilofosaurio', 'Dilophosaurus Venom'), 'item.carne_dino': ('Carne de dinosaurio', 'Raw Dinosaur Meat'), 'item.carne_dino_asada': ('Chuletón de dinosaurio', 'Dinosaur Steak'),
    'entity.escupitajo': ('Escupitajo', 'Venom Spit'), 'entity.dardo': ('Dardo tranquilizante', 'Tranquilizer Dart'),
    **{f'entity.{e}': n for e, n in ESPECIES.items()}, **{f'item.{e}_spawn_egg': (f'Generar {n[0].lower()}', f'{n[1]} Spawn Egg') for e, n in ESPECIES.items()},
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'laboratorio_dinos': ('From fossil to egg', [
        'The Fossil Cleaner takes the DNA out of fossils and amber. It needs energy',
        'The Sequencer collects samples of one species until the genome is complete',
        'What is missing, up to 40 %, can be filled with samples from other animals, taken with a Syringe',
        'At 100 %, put in a chicken, turtle or sniffer egg and out comes the dinosaur egg',
        'The Incubator warms up to three eggs at once. Four minutes later, they hatch',
        'The hatchling is yours. Feed it, and it will grow']),
    'recinto': ('Fences that must never lose power', [
        'Place Containment Posts in line, up to nine blocks apart: the wires stretch by themselves',
        'With power, no dinosaur dares to touch them. The current goes from post to post',
        'Without power, a big one will knock them down sooner or later, and the alarm sounds',
        'To fix a broken section, right-click the post with copper cable or a chain',
        'The Park Gate opens with right-click or redstone. It needs energy to move',
        'Fill the Feeder: they come by themselves when they are hungry']),
    'domar_dinos': ('Taming and riding a wild one', [
        'The Dart Rifle puts them to sleep. The bigger they are, the more darts they need: from 2 to 9',
        'While it sleeps, feed it what it likes until it trusts you',
        'With a Saddle, you can ride any adult that is yours',
        'Left-click to bite, and space for its special power',
        'Right-click while sneaking opens its card: free, follow or stay. The Whistle also calls them']),
}
ruta = os.path.join(JAVA, 'ponder', 'JurasicoPonderScenes.java')
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', open(ruta, encoding='utf-8').read(), re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = [a or b for a, b in re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"|\.text\("((?:[^"\\]|\\.)*)"\)', cuerpo)]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        # Ponder pasa sus textos por String.format: un % suelto da "Format error"
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = tuple(x.replace('%', '%%') for x in par)

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

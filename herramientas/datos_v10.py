"""Datos de la v0.10.0: botín, etiquetas, recetas, generación del mineral de litio y traducciones.
    python3 herramientas/datos_v10.py
"""
import json, os

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
DATA = os.path.join(RAIZ, 'data')
LANG = os.path.join(RAIZ, 'assets', 'voltaje', 'lang')


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')


def anadir_tag(ruta, valores):
    p = os.path.join(DATA, ruta)
    d = json.load(open(p)) if os.path.exists(p) else {'values': []}
    for v in valores:
        if v not in d['values']:
            d['values'].append(v)
    escribir(ruta, d)


MAQUINAS = ['cargador_chunks', 'enriquecedora', 'cargador_inalambrico', 'autocrafteo', 'matadero', 'electrolizador',
            'generador_hidrogeno', 'teletransportador']
CON_DATOS = ['almacen', 'bateria_litio']
MINERALES = ['mineral_litio', 'mineral_litio_profundo']

# ------------------------------------------------------------ botín
def bloque_simple(n):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'voltaje:{n}'}],
                                                  'conditions': [{'condition': 'minecraft:survives_explosion'}]}]}


def bloque_con_datos(n):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{
        'type': 'minecraft:item', 'name': f'voltaje:{n}',
        'functions': [{'function': 'minecraft:copy_components', 'source': 'block_entity',
                       'include': ['minecraft:block_entity_data']}]}],
        'conditions': [{'condition': 'minecraft:survives_explosion'}]}]}


def bloque_mineral(n):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{
        'type': 'minecraft:alternatives', 'children': [
            {'type': 'minecraft:item', 'name': f'voltaje:{n}',
             'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {
                 'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]},
            {'type': 'minecraft:item', 'name': 'voltaje:litio_crudo',
             'functions': [{'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'},
                           {'function': 'minecraft:explosion_decay'}]}]}]}],
        'random_sequence': f'voltaje:blocks/{n}'}


for n in MAQUINAS:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
for n in CON_DATOS:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_con_datos(n))
for n in MINERALES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_mineral(n))

# ------------------------------------------------------------ etiquetas
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in MAQUINAS + CON_DATOS + MINERALES])
anadir_tag('minecraft/tags/block/needs_stone_tool.json', [f'voltaje:{n}' for n in MINERALES])
for tipo in ('block', 'item'):
    anadir_tag(f'c/tags/{tipo}/ores/litio.json', [f'voltaje:{n}' for n in MINERALES])
    anadir_tag(f'c/tags/{tipo}/ores.json', ['#c:ores/litio'])
    anadir_tag(f'c/tags/{tipo}/ores_in_ground/stone.json', ['voltaje:mineral_litio'])
    anadir_tag(f'c/tags/{tipo}/ores_in_ground/deepslate.json', ['voltaje:mineral_litio_profundo'])
anadir_tag('c/tags/item/raw_materials/litio.json', ['voltaje:litio_crudo'])
anadir_tag('c/tags/item/raw_materials.json', ['#c:raw_materials/litio'])
anadir_tag('c/tags/item/ingots/litio.json', ['voltaje:lingote_litio'])
anadir_tag('c/tags/item/ingots.json', ['#c:ingots/litio'])
anadir_tag('minecraft/tags/item/head_armor.json', ['voltaje:casco_electrico'])
anadir_tag('minecraft/tags/item/leg_armor.json', ['voltaje:pantalones_electricos'])
anadir_tag('minecraft/tags/item/foot_armor.json', ['voltaje:botas_electricas'])

# ------------------------------------------------------------ recetas
def I(x):
    return {'tag': x[1:]} if x.startswith('#') else {'item': x}


def forma(nombre, patron, clave, cat='redstone', n=1):
    escribir(f'voltaje/recipe/{nombre}.json', {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron,
                                               'key': {k: I(v) for k, v in clave.items()},
                                               'result': {'id': f'voltaje:{nombre}', 'count': n}})


CIR, BOB = 'voltaje:circuito', 'voltaje:bobina_cobre'
LIT = '#c:ingots/litio'
forma('cargador_chunks', ['SES', 'BCB', 'SXS'], {'S': 'create:brass_sheet', 'E': 'minecraft:ender_eye', 'B': BOB,
                                                  'C': 'create:brass_casing', 'X': CIR})
forma('enriquecedora', ['SPS', 'BTB', 'SXS'], {'S': 'create:iron_sheet', 'P': 'create:spout', 'B': BOB,
                                                'T': 'voltaje:trituradora', 'X': CIR})
forma('cargador_inalambrico', ['SES', 'BCB', 'SXS'], {'S': 'create:brass_sheet', 'E': 'minecraft:ender_pearl', 'B': BOB,
                                                       'C': 'voltaje:cargador', 'X': CIR})
forma('autocrafteo', ['SXS', 'TCT', 'SMS'], {'S': 'create:brass_sheet', 'X': CIR, 'T': 'minecraft:crafting_table',
                                              'C': 'create:brass_casing', 'M': 'create:mechanical_crafter'})
forma('almacen', ['SXS', 'VCV', 'SBS'], {'S': 'create:iron_sheet', 'X': CIR, 'V': 'create:item_vault',
                                          'C': 'create:brass_casing', 'B': BOB})
forma('matadero', ['SWS', 'BCB', 'SXS'], {'S': 'create:iron_sheet', 'W': 'create:mechanical_saw', 'B': BOB,
                                           'C': 'create:andesite_casing', 'X': CIR})
forma('electrolizador', ['SXS', 'BTB', 'SCS'], {'S': '#c:plates/copper', 'X': CIR, 'B': BOB, 'T': 'create:fluid_tank',
                                                 'C': 'create:copper_casing'})
forma('generador_hidrogeno', ['SGS', 'BTB', 'SCS'], {'S': '#c:plates/copper', 'G': 'voltaje:generador_combustion', 'B': BOB,
                                                      'T': 'create:fluid_tank', 'C': 'create:copper_casing'})
forma('teletransportador', ['SES', 'XCX', 'SLS'], {'S': 'create:brass_sheet', 'E': 'minecraft:ender_eye', 'X': CIR,
                                                    'C': 'create:brass_casing', 'L': LIT})
forma('bateria_litio', ['LXL', 'LBL', 'LXL'], {'L': LIT, 'X': CIR, 'B': 'voltaje:bateria'})
forma('casco_electrico', ['LXL', 'LGL'], {'L': LIT, 'X': CIR, 'G': 'create:goggles'}, 'equipment')
forma('pantalones_electricos', ['LXL', 'B B', 'L L'], {'L': LIT, 'X': CIR, 'B': BOB}, 'equipment')
forma('botas_electricas', ['B B', 'LXL'], {'L': LIT, 'X': CIR, 'B': BOB}, 'equipment')
forma('lanzarrayos', ['  R', 'LX ', 'PL '], {'R': 'minecraft:lightning_rod', 'L': LIT, 'X': CIR,
                                             'P': 'voltaje:bateria_portatil'}, 'equipment')

for tipo, t in (('smelting', 200), ('blasting', 100)):
    for nom, ing in (('litio_crudo', '#c:raw_materials/litio'), ('mineral_litio', '#c:ores/litio')):
        escribir(f'voltaje/recipe/lingote_litio_{tipo}_{nom}.json', {
            'type': f'minecraft:{tipo}', 'category': 'misc', 'cookingtime': t, 'experience': 0.7,
            'ingredient': I(ing), 'result': {'id': 'voltaje:lingote_litio'}})
escribir('voltaje/recipe/litio_crudo_triturado.json', {
    'type': 'create:crushing', 'ingredients': [{'tag': 'c:ores/litio'}], 'processing_time': 250,
    'results': [{'id': 'voltaje:litio_crudo'}, {'chance': 0.75, 'id': 'voltaje:litio_crudo'},
                {'chance': 0.75, 'id': 'create:experience_nugget'}, {'chance': 0.125, 'id': 'minecraft:cobblestone'}]})

# ------------------------------------------------------------ generación del mineral
escribir('voltaje/worldgen/configured_feature/mineral_litio.json', {'type': 'minecraft:ore', 'config': {
    'size': 8, 'discard_chance_on_air_exposure': 0.0, 'targets': [
        {'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:stone_ore_replaceables'},
         'state': {'Name': 'voltaje:mineral_litio'}},
        {'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:deepslate_ore_replaceables'},
         'state': {'Name': 'voltaje:mineral_litio_profundo'}}]}})
escribir('voltaje/worldgen/placed_feature/mineral_litio.json', {'feature': 'voltaje:mineral_litio', 'placement': [
    {'type': 'minecraft:count', 'count': 7}, {'type': 'minecraft:in_square'},
    {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:uniform', 'min_inclusive': {'absolute': -48},
                                                   'max_inclusive': {'absolute': 48}}},
    {'type': 'minecraft:biome'}]})
escribir('voltaje/neoforge/biome_modifier/mineral_litio.json', {
    'type': 'neoforge:add_features', 'biomes': '#minecraft:is_overworld', 'features': 'voltaje:mineral_litio',
    'step': 'underground_ores'})

# ------------------------------------------------------------ traducciones
NOMBRES = {
    'block.voltaje.cargador_chunks': ('Cargador de chunks', 'Chunk Loader'),
    'block.voltaje.enriquecedora': ('Enriquecedora de minerales', 'Ore Enricher'),
    'block.voltaje.cargador_inalambrico': ('Cargador inalámbrico', 'Wireless Charger'),
    'block.voltaje.autocrafteo': ('Autocrafteo eléctrico', 'Electric Autocrafter'),
    'block.voltaje.almacen': ('Almacén eléctrico', 'Electric Storage'),
    'block.voltaje.matadero': ('Matadero de monstruos', 'Mob Grinder'),
    'block.voltaje.electrolizador': ('Electrolizador', 'Electrolyzer'),
    'block.voltaje.generador_hidrogeno': ('Generador de hidrógeno', 'Hydrogen Generator'),
    'block.voltaje.teletransportador': ('Teletransportador', 'Teleporter'),
    'block.voltaje.mineral_litio': ('Mineral de litio', 'Lithium Ore'),
    'block.voltaje.mineral_litio_profundo': ('Mineral de litio de pizarra profunda', 'Deepslate Lithium Ore'),
    'block.voltaje.bateria_litio': ('Batería de litio', 'Lithium Battery'),
    'item.voltaje.casco_electrico': ('Casco eléctrico', 'Electric Helmet'),
    'item.voltaje.pantalones_electricos': ('Pantalones eléctricos', 'Electric Leggings'),
    'item.voltaje.botas_electricas': ('Botas eléctricas', 'Electric Boots'),
    'item.voltaje.lanzarrayos': ('Lanzarrayos', 'Lightning Gun'),
    'item.voltaje.litio_crudo': ('Litio en bruto', 'Raw Lithium'),
    'item.voltaje.lingote_litio': ('Lingote de litio', 'Lithium Ingot'),
    'fluid_type.voltaje.hidrogeno': ('Hidrógeno', 'Hydrogen'),
}

# Escenas Ponder: (id, título, [textos]) en español e inglés. Los textos en español son los de VoltajePonderScenes.java
PONDER = {
    'cargador_chunks': (
        ('Mantener chunks cargados', 'Keeping chunks loaded'),
        [('El Cargador de chunks mantiene cargados los chunks de su alrededor aunque no haya nadie cerca, así las máquinas y granjas siguen funcionando',
          'The Chunk Loader keeps the chunks around it loaded even with nobody nearby, so machines and farms keep running'),
         ('Clic derecho con la mano vacía: cambiar el tamaño, desde solo su chunk hasta 5x5 chunks',
          'Right-click with an empty hand: change the size, from just its own chunk up to 5x5 chunks'),
         ('Gasta 10 FE/t por cada chunk cargado (un 5x5 son 250 FE/t). Sin energía o con una señal de redstone se apaga',
          'Uses 10 FE/t per loaded chunk (5x5 is 250 FE/t). Without energy or with a redstone signal it turns off')]),
    'enriquecedora': (
        ('Más lingotes con la Enriquecedora', 'More ingots with the Ore Enricher'),
        [('La Enriquecedora lava los minerales y saca muchos más lingotes que un horno',
          'The Ore Enricher washes ores and gets many more ingots than a furnace'),
         ('Cada bloque de mineral da 3 lingotes, y cada mineral en bruto (hierro en bruto, oro en bruto...) da 2',
          'Each ore block gives 3 ingots, and each raw ore (raw iron, raw gold...) gives 2'),
         ('Mete los minerales con un tubo, una tolva o a mano. Los lingotes van al inventario que tenga pegado. Gasta 60 FE/t',
          'Insert ores with a pipe, a hopper or by hand. Ingots go to the attached inventory. Uses 60 FE/t')]),
    'cargador_inalambrico': (
        ('Cargar sin cables', 'Charging without cables'),
        [('El Cargador inalámbrico carga las cosas eléctricas de los jugadores que estén a 16 bloques o menos',
          'The Wireless Charger charges the electric items of players within 16 blocks'),
         ('Carga la armadura eléctrica, el taladro, la motosierra, el jetpack, el lanzarrayos... hasta 1.000 FE/t a cada uno',
          'It charges the electric armor, drill, chainsaw, jetpack, lightning gun... up to 1,000 FE/t each')]),
    'autocrafteo': (
        ('Fabricar solo con el Autocrafteo', 'Automatic crafting with the Autocrafter'),
        [('El Autocrafteo fabrica solo cualquier receta de la mesa de crafteo',
          'The Autocrafter crafts any crafting table recipe by itself'),
         ('En su pantalla pon la receta en la cuadrícula de la izquierda (uno de cada, no se gastan)',
          'In its screen, put the recipe in the left grid (one of each, they are not used up)'),
         ('Los ingredientes van en los huecos de la derecha: mételos a mano o con tubos, tolvas y embudos',
          'Ingredients go in the right slots: put them in by hand or with pipes, hoppers and funnels'),
         ('Fabrica cada medio segundo mientras tenga ingredientes. El resultado va al inventario pegado. 200 FE por crafteo',
          'It crafts every half second while it has ingredients. The result goes to the attached inventory. 200 FE per craft')]),
    'almacen': (
        ('Guardar mucho con el Almacén', 'Storing lots with the Electric Storage'),
        [('El Almacén eléctrico guarda hasta 64 objetos distintos, con 32.768 de cada uno',
          'The Electric Storage holds up to 64 different items, with 32,768 of each'),
         ('Clic derecho abre su pantalla, con un buscador arriba. Clic: coger un montón. Clic derecho: coger uno. Mayúsculas + clic: al inventario',
          'Right-click opens its screen, with a search box on top. Click: take a stack. Right-click: take one. Shift-click: to your inventory'),
         ('Los tubos, tolvas y embudos también meten y sacan cosas. Necesita 5 FE/t para funcionar',
          'Pipes, hoppers and funnels can also insert and extract. It needs 5 FE/t to work'),
         ('Al romperlo no pierdes nada: se lleva todo dentro',
          'Breaking it loses nothing: it keeps everything inside')]),
    'matadero': (
        ('Granja de monstruos con el Matadero', 'Mob farm with the Mob Grinder'),
        [('El Matadero golpea a los monstruos que tiene encima (5x5) como si fuera un jugador, así sueltan todo y dan experiencia',
          'The Mob Grinder hits the monsters above it (5x5) as if it were a player, so they drop everything and give experience'),
         ('Recoge lo que sueltan y lo mete en el inventario pegado, o lo guarda dentro',
          'It collects the drops and puts them into the attached inventory, or keeps them inside'),
         ('También guarda la experiencia: clic derecho para cogerla. Gasta 300 FE por golpe',
          'It also stores the experience: right-click to take it. Uses 300 FE per hit')]),
    'hidrogeno': (
        ('Energía con hidrógeno', 'Hydrogen power'),
        [('El Electrolizador convierte agua en hidrógeno gastando 100 FE/t',
          'The Electrolyzer turns water into hydrogen using 100 FE/t'),
         ('El agua le puede llegar por tuberías de Create, o ponle una fuente de agua al lado y la coge sola',
          'Water can come through Create pipes, or place a water source next to it and it takes it by itself'),
         ('El hidrógeno sale solo al Generador de hidrógeno que tenga pegado, o a tuberías y tanques de Create',
          'Hydrogen flows by itself into an attached Hydrogen Generator, or into Create pipes and tanks'),
         ('El Generador lo quema y da 120 FE/t. Sirve para guardar energía en tanques y llevarla lejos por tuberías',
          'The Generator burns it for 120 FE/t. Great for storing energy in tanks and moving it far through pipes')]),
    'teletransportador': (
        ('Viajar con el Teletransportador', 'Travelling with the Teleporter'),
        [('Pon dos Teletransportadores en el mismo canal y haz clic derecho en uno para viajar al otro',
          'Place two Teleporters on the same channel and right-click one to travel to the other'),
         ('Agachado + clic derecho: cambiar de canal (hay 16). Si hay más de dos en un canal, vas al siguiente',
          'Sneak + right-click: change channel (there are 16). With more than two on a channel, you go to the next one'),
         ('Cada viaje gasta 5.000 FE más 20 FE por bloque. A otra dimensión cuesta 100.000 FE',
          'Each trip uses 5,000 FE plus 20 FE per block. To another dimension it costs 100,000 FE')]),
}

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    for k, v in NOMBRES.items():
        d[k] = v[idx]
    for sid, (titulo, textos) in PONDER.items():
        d[f'voltaje.ponder.{sid}.header'] = titulo[idx]
        for i, t in enumerate(textos):
            d[f'voltaje.ponder.{sid}.text_{i + 1}'] = t[idx]
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')

if __name__ == '__main__':
    print('hecho')

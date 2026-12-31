"""Datos de Voltaje: Cocina: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
CocinaPonderScenes.java para que sean iguales).   python3 herramientas/datos_cocina.py
"""
import json
import os
import re

MOD = 'voltaje_cocina'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'cocina', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'cocina')
os.makedirs(LANG, exist_ok=True)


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
M = lambda s: [f'minecraft:{x}' for x in s.split()]
I = lambda v: {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None, mas=None):
    receta(archivo or nombre.split(':')[-1], {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': R(nombre), 'count': n, **(mas or {})}})


CIR, BOB, ACE, MOT = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:motor_electrico'
forma('encimera', ['III', 'PCP', 'PPP'], {'I': 'minecraft:iron_ingot', 'P': '#minecraft:planks', 'C': '#c:chests/wooden'}, 'building')
forma('cocina_electrica', ['NGN', 'BBB', 'AXA'], {'N': 'minecraft:iron_ingot', 'G': 'minecraft:glass', 'B': BOB, 'X': CIR, 'A': ACE}, 'redstone')
forma('freidora', ['NRN', 'BCB', 'AXA'], {'N': 'minecraft:iron_ingot', 'R': 'minecraft:iron_bars', 'C': 'minecraft:cauldron', 'B': BOB, 'X': CIR, 'A': ACE}, 'redstone')
forma('horno_pizza', ['LLL', 'LBL', 'APA'], {'L': 'minecraft:bricks', 'B': BOB, 'P': 'minecraft:campfire', 'A': ACE}, 'redstone')
forma('pase', ['FFF', 'N N', 'AXA'], {'F': 'minecraft:redstone_lamp', 'N': 'minecraft:iron_ingot', 'X': CIR, 'A': ACE}, 'redstone')
forma('robot_cocinero', ['WMW', 'MXM', 'AEA'], {'W': 'minecraft:white_wool', 'M': MOT, 'X': CIR, 'A': ACE, 'E': 'encimera'}, 'redstone')
forma('caja_registradora', ['GPG', 'NXN', 'TCT'], {'G': 'minecraft:gold_ingot', 'P': 'minecraft:glass_pane', 'N': 'minecraft:iron_ingot', 'X': CIR, 'T': '#minecraft:planks', 'C': '#c:chests/wooden'}, 'redstone')
forma('pantalla_pedidos', ['NNN', 'PXP', 'NNN'], {'N': 'minecraft:iron_ingot', 'P': 'minecraft:glass_pane', 'X': CIR}, 'redstone')
forma('mesa', ['WWW', 'TTT', ' N '], {'W': '#minecraft:wool', 'T': '#minecraft:planks', 'N': 'minecraft:iron_ingot'}, 'building', n=2)
forma('silla', ['T  ', 'TWT', 'S S'], {'W': '#minecraft:wool', 'T': '#minecraft:planks', 'S': 'minecraft:stick'}, 'building', n=2)
forma('lampara_comedor', ['K', 'C', 'G'], {'K': 'minecraft:chain', 'C': 'minecraft:copper_ingot', 'G': 'minecraft:glowstone'}, 'building', n=2)
forma('campana_extractora', [' N ', 'NMN', 'AFA'], {'N': 'minecraft:iron_ingot', 'M': MOT, 'F': 'minecraft:redstone_lamp', 'A': ACE}, 'building')
forma('azulejo_cocina', ['LLL', 'LDL', 'LLL'], {'L': 'minecraft:bricks', 'D': 'minecraft:white_dye'}, 'building', n=8)
forma('suelo_damero', ['BWB', 'WBW', 'BWB'], {'B': 'minecraft:black_concrete', 'W': 'minecraft:white_concrete'}, 'building', n=9)
receta('recetario', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('minecraft:book'), I('minecraft:wheat')], 'result': {'id': P('recetario'), 'count': 1}})
forma('cuchillo', [' N', 'S '], {'N': 'minecraft:iron_ingot', 'S': 'minecraft:stick'}, 'equipment')
forma('plato', ['BBB'], {'B': 'minecraft:brick'}, 'misc', n=6)
forma('sarten', [' NN', ' NN', 'S  '], {'N': 'minecraft:iron_ingot', 'S': 'minecraft:stick'}, 'equipment')
forma('olla', ['C C', 'N N', 'NNN'], {'N': 'minecraft:iron_ingot', 'C': 'minecraft:copper_ingot'}, 'misc')
forma('gorro_chef', ['WWW', 'WSW'], {'W': 'minecraft:white_wool', 'S': 'minecraft:string'}, 'equipment')
forma('robot_camarero', ['PXP', 'TNT', 'MBM'], {'P': 'minecraft:glass_pane', 'X': CIR, 'T': '#minecraft:wooden_slabs', 'N': 'minecraft:iron_ingot', 'M': MOT, 'B': 'voltaje:bateria_litio'}, 'equipment')

# ------------------------------------------------------------ etiquetas
METAL = ['encimera', 'cocina_electrica', 'freidora', 'horno_pizza', 'pase', 'robot_cocinero', 'caja_registradora', 'pantalla_pedidos', 'campana_extractora', 'estrella_voltaje', 'azulejo_cocina', 'suelo_damero', 'lampara_comedor']
MADERA = ['mesa', 'silla']
PLANTAS = {'tomatera': ('tomate', 'semillas_tomate'), 'lechugas': ('lechuga', 'semillas_lechuga'), 'cebollas': ('cebolla', 'cebolla'), 'arrozal': ('arroz', 'arroz')}
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in METAL])
etiqueta('minecraft/tags/block/mineable/axe.json', *[P(b) for b in MADERA])
etiqueta('minecraft/tags/block/crops.json', *[P(b) for b in PLANTAS])
etiqueta('voltaje/tags/item/no_replicable.json', P('estrella_voltaje'))
etiqueta('minecraft/tags/item/swords.json', P('cuchillo'))
for n, i in (('tomato', 'tomate'), ('lettuce', 'lechuga'), ('onion', 'cebolla'), ('rice', 'arroz')):
    etiqueta(f'c/tags/item/crops/{n}.json', P(i))
etiqueta('c/tags/item/foods/vegetable.json', P('tomate'), P('lechuga'), P('cebolla'))
escribir('neoforge/data_maps/item/compostables.json', {'values': {P(i): {'chance': k} for i, k in (('tomate', 0.65), ('lechuga', 0.65), ('cebolla', 0.65), ('arroz', 0.3), ('semillas_tomate', 0.3), ('semillas_lechuga', 0.3), ('comida_quemada', 0.5))}})

# ------------------------------------------------------------ botín
for b in METAL + MADERA:
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
for b, (fruto, semilla) in PLANTAS.items():
    madura = {'condition': 'minecraft:block_state_property', 'block': P(b), 'properties': {'age': '7'}}
    suerte = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:binomial_with_bonus_count', 'parameters': {'extra': 3, 'probability': 0.5714286}}
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'functions': [{'function': 'minecraft:explosion_decay'}], 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(semilla)}]},
        {'rolls': 1, 'conditions': [madura], 'entries': [{'type': 'minecraft:item', 'name': P(fruto), 'functions': [suerte]}]}]})
# las semillas salen al segar hierba, y los tentáculos de los calamares
tijeras = {'condition': 'minecraft:inverted', 'term': {'condition': 'minecraft:match_tool', 'predicate': {'items': 'minecraft:shears'}}}
escribir(f'{MOD}/loot_table/extra/semillas.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'conditions': [tijeras, {'condition': 'minecraft:random_chance', 'chance': 0.14}], 'entries': [{'type': 'minecraft:item', 'name': P(i)} for i in ('semillas_tomate', 'semillas_lechuga', 'cebolla', 'arroz')]}]})
escribir(f'{MOD}/loot_table/extra/tentaculo.json', {'type': 'minecraft:entity', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P('tentaculo'), 'functions': [
    {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 2}}, {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]})
SUMA = {'hierba': ('minecraft:blocks/short_grass', 'semillas'), 'hierba_alta': ('minecraft:blocks/tall_grass', 'semillas'), 'calamar': ('minecraft:entities/squid', 'tentaculo'), 'calamar_brillante': ('minecraft:entities/glow_squid', 'tentaculo')}
for n, (a, t) in SUMA.items():
    escribir(f'{MOD}/loot_modifiers/{n}.json', {'type': 'neoforge:add_table', 'conditions': [{'condition': 'neoforge:loot_table_id', 'loot_table_id': a}], 'table': P(f'extra/{t}')})
escribir('neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': [P(n) for n in SUMA]})

# ------------------------------------------------------------ logros
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'gorro_chef', 'task', ('Voltaje: Cocina', 'Voltaje: Kitchen'), ('Que no se te queme', "Don't let it burn"), {'trigger': 'minecraft:tick'}),
    ('corte', 'root', 'cuchillo', 'task', ('Cuidado con los dedos', 'Mind Your Fingers'), ('Corta algo en la Encimera', 'Chop something on the Countertop'), JUEGO),
    ('cocinero', 'corte', 'sarten', 'task', ('¡Oído, cocina!', 'Yes, Chef!'), ('Haz tu primer plato', 'Make your first dish'), JUEGO),
    ('perfecto', 'cocinero', 'tortilla', 'goal', ('En su punto', 'Cooked to Perfection'), ('Sirve un plato con tres estrellas', 'Plate a three-star dish'), JUEGO),
    ('quemado', 'cocinero', 'comida_quemada', 'task', ('Se me fue el santo al cielo', 'I Got Distracted'), ('Deja que algo se queme', 'Let something burn'), JUEGO),
    ('gigante', 'cocinero', 'hamburguesa', 'goal', ('¡Qué estirón!', 'Growth Spurt'), ('Cómete una Hamburguesa XXL', 'Eat an XXL Burger'), JUEGO),
    ('dragon', 'cocinero', 'curry', 'goal', ('Aliento de dragón', "Dragon's Breath"), ('Cómete un Curry de blaze', 'Eat a Blaze Curry'), JUEGO),
    ('gases', 'cocinero', 'cocido', 'goal', ('No he sido yo', "It Wasn't Me"), ('Vuelve a saltar en el aire gracias al Cocido explosivo', 'Jump again in mid-air thanks to the Explosive Stew'), JUEGO),
    ('carta', 'perfecto', 'recetario', 'challenge', ('La carta entera', 'The Whole Menu'), ('Cocina con tus manos los 17 platos', 'Cook all 17 dishes with your own hands'), JUEGO),
    ('gourmet', 'carta', 'plato', 'challenge', ('Paladar de oro', 'Golden Palate'), ('Prueba los 17 platos', 'Taste all 17 dishes'), JUEGO),
    ('cliente', 'root', 'mesa', 'task', ('Buen provecho', 'Bon Appétit'), ('Sirve a un cliente', 'Serve a customer'), JUEGO),
    ('negocio', 'cliente', 'caja_registradora', 'goal', ('La cuenta, por favor', 'Check, Please'), ('Recoge 50 esmeraldas o más de golpe de la caja', 'Collect 50 emeralds or more at once from the register'), JUEGO),
    ('lleno', 'cliente', 'silla', 'goal', ('No cabe un alma', 'Full House'), ('Sirve a 25 clientes en un restaurante', 'Serve 25 customers in one restaurant'), JUEGO),
    ('critico', 'cliente', 'estrella_voltaje', 'challenge', ('Sublime', 'Sublime'), ('Gana una Estrella Voltaje', 'Earn a Voltaje Star'), JUEGO),
    ('tres_estrellas', 'critico', 'estrella_voltaje', 'challenge', ('Alta cocina', 'Haute Cuisine'), ('Gana las tres Estrellas Voltaje', 'Earn all three Voltaje Stars'), JUEGO),
    ('cinco', 'lleno', 'minecraft:nether_star', 'challenge', ('Hay lista de espera', 'There Is a Waiting List'), ('Llega a cuatro estrellas y media de opinión', 'Reach a rating of four and a half stars'), JUEGO),
    ('camarero', 'cliente', 'robot_camarero', 'task', ('Miau, su pedido', 'Meow, Your Order'), ('Que un Robot camarero sirva un plato', 'Have a Robot Waiter serve a dish'), JUEGO),
    ('robot', 'camarero', 'robot_cocinero', 'goal', ('El chef no duerme', 'The Chef Never Sleeps'), ('Que un Robot cocinero deje un plato en el pase', 'Have a Robot Chef leave a dish on the pass'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/suelo_damero.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'corte': ('Un cuchillo corta', 'Knife chops'), 'sarten': ('Algo cae en la sartén', 'Pan sizzles'), 'frie': ('Se fríe algo', 'Food fries'), 'hierve': ('Hierve una olla', 'Pot boils'), 'timbre': ('¡Ding! Ya está', 'Kitchen bell dings'), 'plato': ('Suena un plato', 'Plate clinks'), 'caja': ('Suena la caja registradora', 'Cash register rings'),
       'pedido': ('Un cliente pide', 'Customer orders'), 'estrella': ('Una Estrella Voltaje', 'Voltaje Star awarded'), 'robot': ('El robot camarero maúlla', 'Robot waiter meows'), 'ruedas': ('Ruedas del robot', 'Robot rolls'), 'servo': ('Se mueve un brazo robótico', 'Robot arm whirs'), 'aliento': ('Una bocanada de fuego', 'Fire breath roars'),
       'gas': ('Alguien ha comido cocido', 'Someone had the stew'), 'chispazo': ('Salta un rayo', 'Lightning arcs'), 'pisoton': ('Pisotón de gigante', 'Giant stomps'), 'bonk': ('¡Bonk!', 'Bonk!')}
PLATOS = {'ensalada': ('Ensalada de la huerta', 'Garden Salad'), 'hamburguesa': ('Hamburguesa XXL', 'XXL Burger'), 'tacos': ('Tacos de obra', "Builder's Tacos"), 'sushi': ('Sushi', 'Sushi'), 'helado': ('Helado polar', 'Polar Ice Cream'), 'tortilla': ('Tortilla de patatas', 'Spanish Omelette'), 'paella': ('Paella', 'Paella'),
          'pulpo': ('Pulpo a la gallega', 'Galician Octopus'), 'crema_setas': ('Crema de setas brillantes', 'Glowing Mushroom Cream'), 'curry': ('Curry de blaze', 'Blaze Curry'), 'cocido': ('Cocido explosivo', 'Explosive Stew'), 'patatas_fritas': ('Patatas fritas', 'French Fries'), 'churros': ('Churros con chocolate', 'Churros with Chocolate'),
          'alitas': ('Alitas voladoras', 'Flying Wings'), 'pizza': ('Pizza', 'Pizza'), 'tarta_tesla': ('Tarta Tesla', 'Tesla Cake'), 'macarons': ('Macarons encogedores', 'Shrinking Macarons')}
for p, (es, _) in PLATOS.items():       # que el nombre sea el mismo que en el código
    assert f'("{p}", "{es}"' in open(os.path.join(JAVA, 'carta', 'Plato.java'), encoding='utf-8').read(), p
for k, v in {
    f'itemGroup.{MOD}': ('Voltaje: Cocina', 'Voltaje: Kitchen'),
    'block.encimera': ('Encimera', 'Countertop'), 'block.cocina_electrica': ('Cocina eléctrica', 'Electric Stove'), 'block.freidora': ('Freidora', 'Deep Fryer'), 'block.horno_pizza': ('Horno de pizza', 'Pizza Oven'), 'block.pase': ('Pase', 'Kitchen Pass'),
    'block.robot_cocinero': ('Robot cocinero', 'Robot Chef'), 'block.caja_registradora': ('Caja registradora', 'Cash Register'), 'block.pantalla_pedidos': ('Pantalla de pedidos', 'Order Screen'), 'block.mesa': ('Mesa', 'Table'), 'block.silla': ('Silla', 'Chair'),
    'block.lampara_comedor': ('Lámpara de comedor', 'Dining Lamp'), 'block.campana_extractora': ('Campana extractora', 'Range Hood'), 'block.estrella_voltaje': ('Estrella Voltaje', 'Voltaje Star'), 'block.azulejo_cocina': ('Azulejo de cocina', 'Kitchen Tile'), 'block.suelo_damero': ('Suelo de damero', 'Checkered Floor'),
    'block.tomatera': ('Tomatera', 'Tomato Plant'), 'block.lechugas': ('Lechugas', 'Lettuces'), 'block.cebollas': ('Cebollas', 'Onions'), 'block.arrozal': ('Arrozal', 'Rice Plant'),
    'item.recetario': ('Recetario', 'Cookbook'), 'item.cuchillo': ('Cuchillo de cocina', 'Kitchen Knife'), 'item.plato': ('Plato', 'Plate'), 'item.sarten': ('Sartén', 'Frying Pan'), 'item.olla': ('Olla', 'Cooking Pot'), 'item.gorro_chef': ('Gorro de chef', 'Chef Hat'), 'item.robot_camarero': ('Robot camarero', 'Robot Waiter'),
    'item.tomate': ('Tomate', 'Tomato'), 'item.lechuga': ('Lechuga', 'Lettuce'), 'item.cebolla': ('Cebolla', 'Onion'), 'item.arroz': ('Arroz', 'Rice'), 'item.semillas_tomate': ('Semillas de tomate', 'Tomato Seeds'), 'item.semillas_lechuga': ('Semillas de lechuga', 'Lettuce Seeds'), 'item.tentaculo': ('Tentáculo', 'Tentacle'),
    'item.queso': ('Queso', 'Cheese'), 'item.tomate_rodajas': ('Tomate en rodajas', 'Sliced Tomato'), 'item.lechuga_troceada': ('Lechuga troceada', 'Chopped Lettuce'), 'item.cebolla_picada': ('Cebolla picada', 'Diced Onion'), 'item.patatas_cortadas': ('Patatas cortadas', 'Cut Potatoes'), 'item.queso_lonchas': ('Queso en lonchas', 'Sliced Cheese'),
    'item.pan_cortado': ('Pan cortado', 'Sliced Bun'), 'item.carne_picada': ('Carne picada', 'Minced Meat'), 'item.carne_burger': ('Carne de hamburguesa', 'Burger Patty'), 'item.filete_pescado': ('Filete de pescado', 'Fish Fillet'), 'item.masa_estirada': ('Masa estirada', 'Rolled Dough'), 'item.comida_quemada': ('Comida quemada', 'Burnt Food'),
    **{f'item.{p}': n for p, n in PLATOS.items()},
    'entity.cliente': ('Cliente', 'Customer'), 'entity.asiento': ('Asiento', 'Seat'), 'entity.robot_camarero': ('Robot camarero', 'Robot Waiter'),
    'effect.gigante': ('Gigante', 'Giant'), 'effect.diminuto': ('Diminuto', 'Tiny'), 'effect.volar': ('Alitas', 'Little Wings'), 'effect.aliento_fuego': ('Aliento de fuego', 'Fire Breath'), 'effect.gases': ('Gases', 'Gas'), 'effect.electrico': ('Electrizado', 'Electrified'), 'effect.helador': ('Helador', 'Freezing'), 'effect.trepa': ('Ventosas', 'Suction Cups'), 'effect.eco': ('Vista de seta', 'Mushroom Sight'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity', 'effect') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'encimera': ('Chopping and assembling dishes', [
        'Put something on the board and hit it with the knife. A few strokes and it is chopped',
        'Cold dishes are assembled here too: salad, burger, tacos, sushi and ice cream. Add the ingredients one by one',
        'When everything is there, click with an empty plate. The Cookbook tells you what goes in each one']),
    'fuego': ('The stoves', [
        'The Electric Stove needs a Frying Pan or a Cooking Pot on top. It only uses power while cooking',
        'Add the ingredients one by one. With the last one, it starts by itself',
        'When the bell rings it is just right. Plate it now and it comes out with three stars',
        'If you get distracted it overcooks, and after seventeen seconds it burns. Wearing the Chef Hat you get twice the time',
        'The Deep Fryer and the Pizza Oven work the same way, each one with its own dishes']),
    'restaurante': ('Your own restaurant', [
        'Place tables with chairs facing them within 20 blocks of the register. Each table seats four',
        'At the register you choose the menu and the prices, and you open. Only pick dishes you have ingredients for',
        'Customers come, sit down and order. The bar is the patience they have left: if it runs out, they leave without paying',
        'The Order Screen shows the same in the kitchen, with the table number',
        'Give them the dish with a click. The more stars it has and the sooner it arrives, the more they pay and the better they speak of you',
        'Every ten customers a critic comes, dressed up. If the dish is perfect and on time, you get a Voltaje Star. You can earn three']),
    'robots': ('The automatic kitchen', [
        'The Robot Chef takes the ingredients and the plates from chests and fridges within 3 blocks',
        'It chops, cooks and assembles everything. On its screen you choose whether it makes what people order or always the same dish',
        'It leaves the dish on the pass, which keeps it warm. You can leave yours there too',
        'The Robot Waiter takes from the pass what someone is waiting for...',
        '...and brings it to the table. On the way back it picks up the empty plates, and when the battery is low it charges by itself next to the pass']),
}
ruta = os.path.join(JAVA, 'ponder', 'CocinaPonderScenes.java')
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

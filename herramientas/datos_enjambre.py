"""Datos de Voltaje: Enjambre: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
EnjambrePonderScenes.java para que sean iguales).   python3 herramientas/datos_enjambre.py
"""
import json
import os
import re

MOD = 'voltaje_enjambre'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'enjambre', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'enjambre')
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


CIR, ACE = 'voltaje:circuito', 'voltaje:lingote_acero'
forma('nanites', ['IRI', 'RAR', 'IRI'], {'I': '#c:nuggets/iron', 'R': '#c:dusts/redstone', 'A': 'minecraft:amethyst_shard'}, n=4)
forma('aleacion_viva', ['NN', 'NN'], {'N': 'nanites'}, 'building')
receta('nanites_de_aleacion', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('aleacion_viva')], 'result': {'id': P('nanites'), 'count': 4}})
forma('semilla_nanites', ['ANA', 'NDN', 'ANA'], {'A': 'minecraft:amethyst_shard', 'N': 'aleacion_viva', 'D': 'minecraft:diamond'}, 'equipment')
forma('nido', ['ANA', 'NSN', 'ABA'], {'A': 'aleacion_viva', 'N': 'nanites', 'S': ACE, 'B': 'voltaje:bateria'}, 'building')
forma('modulo_cazador', ['HRH', 'CNC', 'HRH'], {'H': '#c:ingots/copper', 'R': '#c:dusts/redstone', 'C': CIR, 'N': 'nanites'})
for n in ('costra', 'vena'):
    receta(f'nanites_de_{n}', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I(n)], 'result': {'id': P('nanites'), 'count': 1 if n == 'costra' else 2}})

EDIFICIOS = ['extractor', 'manantial', 'fabrica', 'estomago', 'hormiguero', 'tentaculo', 'escupidor', 'trono']
forma('feromona', [' N ', 'NAN', ' N '], {'N': 'nanites', 'A': 'minecraft:sugar'})
# ------------------------------------------------------------ los edificios: el bloque no se ve (lo dibuja EdificioRenderer) y el objeto lo dibuja EdificioObjeto
for n in EDIFICIOS:
    for ruta, d in ((f'blockstates/{n}', {'variants': {'': {'model': f'{MOD}:block/edificio'}}}), (f'models/item/{n}', {'parent': f'{MOD}:item/edificio'})):
        with open(os.path.join(LANG, '..', ruta + '.json'), 'w', encoding='utf-8') as f:
            json.dump(d, f, indent=2)
            f.write('\n')
# la puerta y el brote también se dibujan aparte, pero sus bloques tienen su propio estado (lo hace arte_enjambre.py)
for n in ('puerta_viva', 'brote_rival'):
    with open(os.path.join(LANG, '..', f'models/item/{n}.json'), 'w', encoding='utf-8') as f:
        json.dump({'parent': f'{MOD}:item/edificio'}, f, indent=2)
        f.write('\n')
V = lambda t, g, e: {'translation': t, 'rotation': g, 'scale': [e] * 3}
for ruta, d in (('models/block/edificio', {'textures': {'particle': f'{MOD}:block/en_metal'}}),
                ('models/item/edificio', {'parent': 'minecraft:builtin/entity', 'gui_light': 'front', 'textures': {'particle': f'{MOD}:block/en_metal'}, 'display': {
                    'gui': V([0, 0, 0], [0, 0, 0], 1), 'ground': V([0, 2, 0], [0, 0, 0], 0.5), 'fixed': V([0, 0, 0], [0, 0, 0], 0.9), 'head': V([0, 10, 0], [0, 0, 0], 1),
                    'thirdperson_righthand': V([0, 1.5, 0], [70, 45, 0], 0.5), 'thirdperson_lefthand': V([0, 1.5, 0], [70, 45, 0], 0.5),
                    'firstperson_righthand': V([0, 2, 0], [0, 45, 0], 0.55), 'firstperson_lefthand': V([0, 2, 0], [0, 45, 0], 0.55)}})):
    with open(os.path.join(LANG, '..', ruta + '.json'), 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2)
        f.write('\n')

# ------------------------------------------------------------ etiquetas y botín
BLOQUES = ['capsula_estrellada', 'aleacion_viva', 'costra', 'vena', 'corazon_colmena', *EDIFICIOS, 'muro_vivo', 'membrana_viva', 'puerta_viva']
SIN_BOTIN = ['nido', 'manto', 'manto_rival', 'brote_rival']   # el nido se lleva puesto lo que ha crecido, del manto no queda nada y lo del brote va aparte
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in BLOQUES], P('nido'), P('brote_rival'))
etiqueta('voltaje/tags/item/no_replicable.json', *[P(x) for x in ('semilla_nanites', 'nido', 'nucleo_reina', 'corazon_colmena', 'trono', 'brote_rival')])
etiqueta('minecraft/tags/entity_type/can_breathe_under_water.json', *[P(x) for x in ('replica', 'cria', 'hija', 'rival', 'reina')])
etiqueta('minecraft/tags/entity_type/fall_damage_immune.json', *[P(x) for x in ('cria', 'hija', 'rival', 'reina', 'cazador')])
etiqueta('c/tags/entity_type/bosses.json', P('reina'))
etiqueta('minecraft/tags/block/wither_immune.json', P('corazon_colmena'))
etiqueta('minecraft/tags/block/dragon_immune.json', P('corazon_colmena'))
# la electricidad de los cazadores no mira la armadura: es el punto flaco del enjambre
escribir(f'{MOD}/damage_type/electrico.json', {'message_id': f'{MOD}.electrico', 'scaling': 'when_caused_by_living_non_player', 'exhaustion': 0.1})
etiqueta('minecraft/tags/damage_type/bypasses_armor.json', P('electrico'))
# los barriles que hay entre las paredes de la colmena
CARGA = lambda x, a, b, peso=1: {'type': 'minecraft:item', 'name': R(x), 'weight': peso, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]}
escribir(f'{MOD}/loot_table/colmena.json', {'type': 'minecraft:chest', 'random_sequence': P('colmena'), 'pools': [
    {'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 5}, 'entries': [CARGA('nanites', 6, 18, 10), CARGA('aleacion_viva', 2, 5, 6), CARGA(ACE, 3, 9, 6), CARGA(CIR, 1, 4, 5), CARGA('minecraft:iron_ingot', 5, 14, 6), CARGA('minecraft:redstone', 8, 20, 5)]},
    {'rolls': 1, 'entries': [CARGA('minecraft:diamond', 2, 5, 5), CARGA('minecraft:netherite_scrap', 1, 2, 3), CARGA('minecraft:ender_pearl', 2, 5, 4), CARGA('minecraft:echo_shard', 1, 3, 2)]}]})
for b in BLOQUES:
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

# lo que se saca al arrancar un brote de la otra colmena
escribir(f'{MOD}/loot_table/blocks/brote_rival.json', {'type': 'minecraft:block', 'random_sequence': P('blocks/brote_rival'), 'pools': [
    {'rolls': 1, 'entries': [CARGA('nanites', 8, 16)]}, {'rolls': 2, 'entries': [CARGA('aleacion_viva', 2, 4, 5), CARGA(ACE, 3, 8, 5), CARGA('minecraft:gold_ingot', 3, 7, 4), CARGA('minecraft:diamond', 1, 2, 2), CARGA('minecraft:netherite_scrap', 1, 1, 1)]}]})

# ------------------------------------------------------------ logros
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'semilla_nanites', 'task', ('Voltaje: Enjambre', 'Voltaje: Swarm'), ('Algo ha caído del cielo. Y se mueve', 'Something fell from the sky. And it is moving'), {'trigger': 'minecraft:tick'}),
    ('alien', 'root', 'semilla_nanites', 'task', ('Somos muchos', 'We Are Many'), ('Conviértete en un enjambre de nanites', 'Become a swarm of nanites'), JUEGO),
    ('absorber', 'alien', 'nanites', 'task', ('Ñam', 'Nom'), ('Absorbe algo que enseñe una materia', 'Absorb something that teaches a material'), JUEGO),
    ('ocho', 'absorber', 'minecraft:iron_ingot', 'goal', ('De todo un poco', 'A Bit of Everything'), ('Conoce ocho materias', 'Know eight materials'), JUEGO),
    ('todas', 'ocho', 'minecraft:netherite_ingot', 'challenge', ('Paladar fino', 'Refined Palate'), ('Conoce las dieciséis materias', 'Know all sixteen materials'), JUEGO),
    ('evolucion', 'absorber', 'aleacion_viva', 'task', ('Primer paso', 'First Step'), ('Aprende algo en el árbol de evolución', 'Learn something in the evolution tree'), JUEGO),
    ('perfecto', 'evolucion', 'minecraft:nether_star', 'challenge', ('El ser perfecto', 'The Perfect Being'), ('Completa todo el árbol de evolución', 'Complete the whole evolution tree'), JUEGO),
    ('crecer', 'absorber', 'minecraft:stone', 'task', ('Ya nos tenemos en pie', 'Standing Tall'), ('Llega a 100 de masa', 'Reach 100 mass'), JUEGO),
    ('enorme', 'crecer', 'minecraft:obsidian', 'goal', ('Ni por la puerta', 'Barely Fits the Door'), ('Llega a 400 de masa', 'Reach 400 mass'), JUEGO),
    ('poca_cosa', 'alien', 'minecraft:iron_nugget', 'task', ('Somos... poquitos', 'We Are... Few'), ('Quédate con menos de 8 de masa', 'Drop below 8 mass'), JUEGO),
    ('arbol', 'evolucion', 'minecraft:oak_log', 'goal', ('Termitas de metal', 'Metal Termites'), ('Devora un árbol entero de una vez', 'Devour a whole tree at once'), JUEGO),
    ('tunel', 'evolucion', 'minecraft:deepslate', 'goal', ('Por aquí, en línea recta', 'Straight Through'), ('Devora un túnel de siete bloques de fondo', 'Devour a tunnel seven blocks deep'), JUEGO),
    ('energia', 'evolucion', 'minecraft:copper_ingot', 'goal', ('Enchúfame', 'Plug Me In'), ('Bebe energía de una máquina con la mano', 'Drink power from a machine by hand'), JUEGO),
    ('rayo', 'energia', 'minecraft:lightning_rod', 'goal', ('Cosquillas', 'That Tickles'), ('Que te caiga un rayo y te siente bien', 'Get struck by lightning and enjoy it'), JUEGO),
    ('pinchos', 'evolucion', 'minecraft:pointed_dripstone', 'goal', ('Cuidado dónde pisas', 'Watch Your Step'), ('Alcanza a tres con la misma fila de pinchos', 'Hit three with the same row of spikes'), JUEGO),
    ('tentaculo', 'evolucion', 'minecraft:lead', 'task', ('Ven aquí', 'Come Here'), ('Agarra a alguien con el tentáculo', 'Grab someone with the tentacle'), JUEGO),
    ('lanzar', 'tentaculo', 'minecraft:feather', 'goal', ('Lanzamiento de zombi', 'Zombie Throw'), ('Lanza por los aires lo que tengas agarrado', 'Throw what you are holding'), JUEGO),
    ('martillo', 'pinchos', 'minecraft:anvil', 'goal', ('Aplastante', 'Crushing'), ('Golpea a tres o más con un solo martillazo', 'Hit three or more with one hammer blow'), JUEGO),
    ('nube', 'tentaculo', 'nanites', 'goal', ('No queda ni el hueso', 'Not Even the Bones'), ('Cómete a un enemigo entero con la nube', 'Eat a whole enemy with the cloud'), JUEGO),
    ('piel', 'evolucion', 'minecraft:gold_ingot', 'task', ('Traje a medida', 'Made to Measure'), ('Cúbrete de una materia', 'Cover yourself in a material'), JUEGO),
    ('adaptado', 'piel', 'minecraft:shield', 'goal', ('Eso ya no duele', 'That No Longer Hurts'), ('Adáptate solo a lo que te está haciendo daño', 'Adapt by yourself to what is hurting you'), JUEGO),
    ('liquido', 'evolucion', 'minecraft:slime_ball', 'task', ('Somos un charco', 'We Are a Puddle'), ('Vuélvete líquido', 'Turn into liquid'), JUEGO),
    ('rendija', 'liquido', 'minecraft:iron_bars', 'goal', ('¿Por dónde ha entrado?', 'How Did It Get In?'), ('Cuélate por una puerta, una valla o unas rejas', 'Seep through a door, a fence or iron bars'), JUEGO),
    ('copiar', 'piel', 'minecraft:egg', 'task', ('Copia y pega', 'Copy and Paste'), ('Aprende a ser una criatura', 'Learn to be a creature'), JUEGO),
    ('criatura', 'copiar', 'minecraft:carved_pumpkin', 'task', ('Uno más del rebaño', 'One of the Herd'), ('Conviértete en una criatura', 'Turn into a creature'), JUEGO),
    ('volar', 'criatura', 'minecraft:feather', 'goal', ('Ahora tenemos alas', 'Now We Have Wings'), ('Conviértete en algo que vuele', 'Turn into something that flies'), JUEGO),
    ('explotar', 'criatura', 'minecraft:tnt', 'goal', ('Aaaaaah... ¡pum!', 'Sssss... Boom!'), ('Explota hecho un creeper y vuelve a juntarte', 'Explode as a creeper and pull yourself together'), JUEGO),
    ('zoo', 'copiar', 'minecraft:spawner', 'challenge', ('Zoológico', 'Zoo'), ('Aprende a ser diez criaturas distintas', 'Learn to be ten different creatures'), JUEGO),
    ('cria', 'evolucion', 'minecraft:spider_eye', 'task', ('Papá enjambre', 'Proud Parent'), ('Suelta tu primera cría', 'Release your first spawnling'), JUEGO),
    ('cria_lucha', 'cria', 'minecraft:iron_sword', 'task', ('Ataca, pequeñín', 'Get Them, Little One'), ('Que una cría acabe con un enemigo', 'Have a spawnling finish off an enemy'), JUEGO),
    ('cria_mina', 'cria', 'minecraft:iron_pickaxe', 'task', ('Minería en familia', 'Family Mining'), ('Que una cría te traiga mineral', 'Have a spawnling bring you ore'), JUEGO),
    ('cria_recoge', 'cria', 'minecraft:hopper', 'task', ('Ordena tu cuarto', 'Tidy Your Room'), ('Que una cría recoja algo del suelo', 'Have a spawnling pick something up'), JUEGO),
    ('camada', 'cria', 'aleacion_viva', 'goal', ('Familia numerosa', 'Big Family'), ('Ten seis crías a la vez', 'Have six spawnlings at once'), JUEGO),
    ('nido', 'cria', 'nido', 'task', ('Hogar, pegajoso hogar', 'Home, Sticky Home'), ('Planta tu nido', 'Plant your nest'), JUEGO),
    ('refinar', 'nido', 'minecraft:raw_iron', 'task', ('Digestión de minerales', 'Ore Digestion'), ('Refina un mineral en el nido', 'Refine an ore in the nest'), JUEGO),
    ('nido_grande', 'nido', 'minecraft:beacon', 'challenge', ('La torre viva', 'The Living Tower'), ('Haz crecer el nido hasta el tercer nivel', 'Grow the nest to level three'), JUEGO),
    ('edificio', 'nido', 'manto', 'task', ('Esto crece solo', 'It Grows by Itself'), ('Haz crecer un edificio sobre el manto del nido', 'Grow a building on the nest carpet'), JUEGO),
    ('extractor', 'edificio', 'extractor', 'task', ('Raíces profundas', 'Deep Roots'), ('Planta un extractor', 'Plant an extractor'), JUEGO),
    ('manantial', 'edificio', 'manantial', 'task', ('Agua va', 'Here Comes the Water'), ('Planta un manantial', 'Plant a spring'), JUEGO),
    ('fabrica', 'edificio', 'fabrica', 'goal', ('Cuatro manos mejor que dos', 'Four Hands Are Better'), ('Planta una fábrica viva', 'Plant a living factory'), JUEGO),
    ('fabricar', 'fabrica', 'minecraft:crafting_table', 'task', ('Dicho y hecho', 'Said and Done'), ('Pide algo a la fábrica y que lo termine', 'Order something from the factory and have it finished'), JUEGO),
    ('fabricar_mucho', 'fabricar', 'create:precision_mechanism', 'challenge', ('De la piedra al mecanismo', 'From Stone to Mechanism'), ('Que la fábrica haga algo que lleve cinco pasos o más', 'Have the factory make something that takes five steps or more'), JUEGO),
    ('estomago', 'edificio', 'estomago', 'task', ('Nada se tira', 'Nothing Goes to Waste'), ('Planta un estómago', 'Plant a stomach'), JUEGO),
    ('digerir', 'estomago', 'minecraft:rotten_flesh', 'task', ('Buen provecho', 'Bon Appetit'), ('Que el estómago digiera algo', 'Have the stomach digest something'), JUEGO),
    ('hormiguero', 'edificio', 'hormiguero', 'task', ('En fila india', 'Single File'), ('Planta un hormiguero', 'Plant an anthill'), JUEGO),
    ('hormigas', 'hormiguero', 'feromona', 'goal', ('Así se trabaja', 'That Is How You Work'), ('Que tus hormigas lleven algo de un sitio a otro', 'Have your ants carry something from place to place'), JUEGO),
    ('planta_tentaculo', 'edificio', 'tentaculo', 'task', ('No te acerques', 'Stay Back'), ('Planta un tentáculo que defienda la base', 'Plant a tentacle to defend the base'), JUEGO),
    ('escupidor', 'planta_tentaculo', 'escupidor', 'goal', ('Escupitajo certero', 'Spitting Image'), ('Planta un escupidor', 'Plant a spitter'), JUEGO),
    ('muro', 'nido', 'muro_vivo', 'task', ('Paredes con vida', 'Walls Alive'), ('Ten veinte trozos de muro vivo cerca del nido', 'Have twenty pieces of living wall near the nest'), JUEGO),
    ('curar', 'muro', 'minecraft:tnt', 'goal', ('Aquí no ha pasado nada', 'Nothing Happened Here'), ('Que un muro vivo roto vuelva a crecer solo', 'Have a broken living wall grow back by itself'), JUEGO),
    ('puerta', 'muro', 'puerta_viva', 'task', ('Ábrete, sésamo', 'Open Sesame'), ('Que una puerta viva se abra al verte llegar', 'Have a living door open when it sees you coming'), JUEGO),
    ('cazados', 'alien', 'minecraft:ender_eye', 'task', ('Nos han visto', 'They Have Seen Us'), ('Llama tanto la atención que vengan a por ti', 'Draw so much attention that they come for you'), JUEGO),
    ('cazador', 'cazados', 'modulo_cazador', 'task', ('El cazador cazado', 'The Hunter Hunted'), ('Acaba con un cazador', 'Defeat a hunter'), JUEGO),
    ('patrulla', 'cazador', 'minecraft:iron_helmet', 'goal', ('Patrulla perdida', 'Patrol Lost'), ('Acaba con una patrulla entera', 'Defeat a whole patrol'), JUEGO),
    ('borrar', 'cazador', 'modulo_cazador', 'goal', ('Aquí no hay nadie', 'Nobody Here'), ('Borra tu rastro con un módulo de cazador', 'Erase your trail with a hunter module'), JUEGO),
    ('buscar', 'nido_grande', 'minecraft:compass', 'task', ('No estamos solos', 'We Are Not Alone'), ('Encuentra la colmena rival desde el nido', 'Find the rival hive from your nest'), JUEGO),
    ('colmena', 'buscar', 'corazon_colmena', 'goal', ('En la boca del lobo', 'Into the Lion\'s Den'), ('Llega a la colmena rival', 'Reach the rival hive'), JUEGO),
    ('reina', 'colmena', 'nucleo_reina', 'challenge', ('Jaque a la reina', 'Queen Down'), ('Vence a la reina de la colmena', 'Defeat the hive queen'), JUEGO),
    ('nido_gigante', 'nido_grande', 'nido', 'challenge', ('Somos la colmena', 'We Are the Hive'), ('Haz crecer el nido hasta el quinto nivel', 'Grow the nest to level five'), JUEGO),
    ('muralla', 'muro', 'muro_vivo', 'goal', ('De aquí no pasa nadie', 'None Shall Pass'), ('Que el nido levante una muralla alrededor de la base', 'Have the nest raise a wall around the base'), JUEGO),
    ('cupula', 'nido_gigante', 'membrana_viva', 'challenge', ('Dentro de la colmena', 'Inside the Hive'), ('Levanta la colmena gigante y entra en ella', 'Raise the giant hive and walk in'), JUEGO),
    ('trono', 'reina', 'trono', 'goal', ('Larga vida a la reina', 'Long Live the Queen'), ('Planta el trono con el núcleo de una reina', 'Plant the throne with a queen core'), JUEGO),
    ('hija', 'trono', 'minecraft:spider_eye', 'task', ('Ya es madre', 'She Is a Mother'), ('Que tu reina ponga su primera hija', 'Have your queen lay her first daughter'), JUEGO),
    ('hija_mina', 'hija', 'minecraft:diamond_pickaxe', 'task', ('Sale a su madre', 'Just Like Her Mother'), ('Que una minera traiga mineral al nido', 'Have a miner bring ore to the nest'), JUEGO),
    ('corte', 'hija', 'minecraft:golden_helmet', 'goal', ('La corte entera', 'The Whole Court'), ('Ten a la vez minera, constructora y soldado', 'Have a miner, a builder and a soldier at once'), JUEGO),
    ('asalto', 'buscar', 'minecraft:iron_sword', 'goal', ('Primera oleada', 'First Wave'), ('Aguanta un ataque de la otra colmena', 'Survive an attack from the other hive'), JUEGO),
    ('asalto5', 'asalto', 'minecraft:netherite_sword', 'challenge', ('Hueso duro de roer', 'A Tough Nut'), ('Aguanta cinco ataques de la otra colmena', 'Survive five attacks from the other hive'), JUEGO),
    ('brote', 'asalto', 'brote_rival', 'task', ('De raíz', 'Root and All'), ('Arranca un brote de la otra colmena', 'Tear out a sprout of the other hive'), JUEGO),
    ('conquista', 'reina', 'corazon_colmena', 'challenge', ('Cambio de dueño', 'Under New Management'), ('Quédate con una colmena que ya no tiene reina', 'Take over a hive that has no queen'), JUEGO),
    ('conquista3', 'conquista', 'corazon_colmena', 'challenge', ('El imperio', 'The Empire'), ('Ten tres colmenas conquistadas', 'Own three conquered hives'), JUEGO),
    ('andante', 'nido_grande', 'minecraft:saddle', 'challenge', ('La casa a cuestas', 'Home on the Move'), ('Haz que la base se levante y eche a andar', 'Make the base stand up and walk'), JUEGO),
    ('andante_lejos', 'andante', 'minecraft:compass', 'goal', ('Mudanza', 'Moving Day'), ('Lleva la base a más de 400 bloques', 'Take the base more than 400 blocks away'), JUEGO),
    ('plantar', 'andante', 'manto', 'task', ('Aquí estamos bien', 'This Will Do'), ('Planta la base en un sitio nuevo', 'Plant the base somewhere new'), JUEGO),
    ('titan', 'reina', 'minecraft:netherite_block', 'challenge', ('Ahora somos ENORMES', 'Now We Are HUGE'), ('Conviértete en titán', 'Become a titan'), JUEGO),
    ('aplastar', 'titan', 'minecraft:leather_boots', 'goal', ('Perdón, no te había visto', 'Sorry, Did Not See You'), ('Aplasta a un enemigo de un pisotón, siendo titán', 'Crush an enemy underfoot as a titan'), JUEGO),
    ('renacer', 'evolucion', 'minecraft:totem_of_undying', 'challenge', ('No es tan fácil matarnos', 'We Do Not Die That Easily'), ('Rehaz tu cuerpo desde el segundo núcleo', 'Rebuild your body from the second core'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/en_metal.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'formar': ('Las nanites se juntan', 'Nanites assemble'), 'absorber': ('Las nanites mastican', 'Nanites chew'), 'devorar': ('Algo se deshace', 'Something dissolves'), 'aprender': ('El enjambre aprende', 'Swarm learns'), 'evolucion': ('El enjambre evoluciona', 'Swarm evolves'), 'pincho': ('Salen pinchos del suelo', 'Spikes burst out'),
       'tentaculo': ('Un tentáculo de metal', 'Metal tentacle lashes'), 'martillo': ('Un martillazo', 'Hammer slams'), 'dolor': ('Saltan nanites', 'Nanites scatter'), 'vacio': ('El enjambre se queda sin masa', 'Swarm runs dry'), 'caida': ('Algo cae del cielo', 'Something falls from the sky'), 'impacto': ('Un impacto enorme', 'Huge impact'), 'voz': ('El enjambre susurra', 'Swarm whispers'),
       'capsula': ('La cápsula se vacía', 'Pod drains'), 'nube': ('Una nube de nanites', 'Nanite cloud swarms'), 'piel': ('La piel cambia', 'Skin shifts'), 'liquido': ('El enjambre se derrite', 'Swarm melts'), 'transformar': ('El enjambre cambia de forma', 'Swarm changes shape'), 'nucleo': ('El cuerpo revienta', 'Body bursts'),
       'cria': ('Una cría chasquea', 'Spawnling clicks'), 'nido': ('El nido crece', 'Nest grows'), 'carga': ('Un arma se carga', 'Weapon charges'), 'rayo': ('Una descarga', 'Electric discharge'), 'red': ('Lanzan una red', 'Net launches'), 'radio': ('Voces por radio', 'Radio chatter'), 'alarma': ('Una alarma', 'Alarm blares'),
       'reina': ('La reina chilla', 'Queen screeches'), 'titan': ('El titán se levanta', 'Titan rises')}
MATERIAS = {   # nombre y de dónde sale
    'aleacion': (('Aleación', 'Alloy'), ('Trozos de tu nave y nanites hechas a mano', 'Pieces of your ship and crafted nanites')), 'piedra': (('Piedra', 'Stone'), ('Casi cualquier roca', 'Almost any rock')), 'organico': (('Orgánico', 'Organic'), ('Madera, plantas, comida y lo que caces', 'Wood, plants, food and your prey')),
    'hierro': (('Hierro', 'Iron'), ('Hierro y zinc, en mena, lingote o bloque', 'Iron and zinc: ore, ingot or block')), 'cobre': (('Cobre', 'Copper'), ('Cobre en mena, lingote o bloque', 'Copper: ore, ingot or block')), 'carbon': (('Carbón', 'Coal'), ('Carbón mineral o vegetal', 'Coal or charcoal')),
    'redstone': (('Redstone', 'Redstone'), ('Redstone en mena, polvo o bloque', 'Redstone: ore, dust or block')), 'oro': (('Oro', 'Gold'), ('Oro y latón', 'Gold and brass')), 'cristal': (('Cristal', 'Crystal'), ('Amatista, cuarzo, lapislázuli, esmeralda y vidrio', 'Amethyst, quartz, lapis, emerald and glass')),
    'slime': (('Slime', 'Slime'), ('Slime, miel y esponjas', 'Slime, honey and sponges')), 'acero': (('Acero', 'Steel'), ('Acero, volframio, titanio y máquinas de Voltaje', 'Steel, tungsten, titanium and Voltaje machines')), 'diamante': (('Diamante', 'Diamond'), ('Diamantes', 'Diamonds')),
    'obsidiana': (('Obsidiana', 'Obsidian'), ('Obsidiana', 'Obsidian')), 'fuego': (('Fuego', 'Fire'), ('Blaze, magma, pólvora y cubos de lava', 'Blaze, magma, gunpowder and lava buckets')), 'ender': (('Ender', 'Ender'), ('Perlas de ender y cosas del End', 'Ender pearls and things from the End')),
    'netherita': (('Netherita', 'Netherite'), ('Restos antiguos y netherita', 'Ancient debris and netherite'))}
HABILIDADES = {   # nombre y lo que hace en cada nivel
    'densidad': (('Densidad', 'Density'), [('Cabe más masa: 150. Y te empujan menos', 'Holds more mass: 150. Less knockback'), ('Masa máxima 210', 'Max mass 210'), ('Masa máxima 290', 'Max mass 290'), ('Masa máxima 390', 'Max mass 390'), ('Masa máxima 500. Casi no hay quien te mueva', 'Max mass 500. Hardly anything moves you')]),
    'metabolismo': (('Metabolismo', 'Metabolism'), [('Lo orgánico da un 35% más de masa, y correr y saltar gastan menos', 'Organic matter gives 35% more mass; running and jumping cost less'), ('Lo orgánico da un 70% más, y te cansas aún menos', 'Organic matter gives 70% more, and you tire even less'), ('Lo orgánico da el doble. Moverte casi no gasta', 'Organic matter gives double. Moving costs almost nothing')]),
    'regenera': (('Regeneración', 'Regeneration'), [('Si tienes menos de media barra, recuperas masa poco a poco', 'Below half the bar, you slowly regain mass'), ('La masa vuelve el doble de rápido', 'Mass returns twice as fast'), ('Recuperas un punto de masa por segundo, hasta media barra', 'Regain one mass per second, up to half the bar')]),
    'conductor': (('Conductor', 'Conductor'), [('Mantén la R en una batería o una máquina y conviertes su energía en masa. Los rayos te curan', 'Hold R on a battery or machine to turn its power into mass. Lightning heals you'), ('Bebes energía el triple de rápido', 'Drink power three times faster')]),
    'garra': (('Garra', 'Claw'), [('Picas con la mano como con un pico de piedra. Ya puedes sacar hierro', 'Mine by hand like a stone pickaxe. You can get iron'), ('Como un pico de hierro. Ya puedes sacar diamantes', 'Like an iron pickaxe. You can get diamonds'), ('Como un pico de diamante. Ya puedes sacar obsidiana', 'Like a diamond pickaxe. You can get obsidian'), ('Como un pico de netherita, y aún más rápido', 'Like a netherite pickaxe, and even faster')]),
    'area': (('Mordisco', 'Big Bite'), [('Modo nuevo: absorbes o picas un hueco de tres por tres', 'New mode: absorb or mine a three by three hole')]), 'veta': (('Vetas', 'Veins'), [('Modo nuevo: absorbes o picas la veta entera', 'New mode: absorb or mine the whole vein')]),
    'tunel': (('Túnel', 'Tunnel'), [('Modo nuevo: un túnel de tres por tres y siete bloques de fondo, de una vez', 'New mode: a three by three tunnel, seven blocks deep, at once')]),
    'voracidad': (('Voracidad', 'Voracity'), [('Absorbes un 45% más rápido', 'Absorb 45% faster'), ('Absorbes casi el doble de rápido', 'Absorb almost twice as fast'), ('Absorbes más del doble de rápido', 'Absorb more than twice as fast')]),
    'arbol': (('Talador', 'Lumberjack'), [('Modo nuevo: un árbol entero, con sus hojas', 'New mode: a whole tree, leaves and all')]), 'alcance': (('Alcance', 'Reach'), [('Llegas un bloque y medio más lejos', 'Reach one and a half blocks further'), ('Llegas tres bloques más lejos', 'Reach three blocks further'), ('Llegas cuatro bloques y medio más lejos', 'Reach four and a half blocks further')]),
    'filo': (('Filo', 'Edge'), [('La mano se vuelve cuchilla: 6 de daño', 'Your hand turns into a blade: 6 damage'), ('Cuchilla de acero: 9 de daño', 'Steel blade: 9 damage'), ('Cuchilla de diamante: 12 de daño', 'Diamond blade: 12 damage')]),
    'pinchos': (('Pinchos', 'Spikes'), [('Una fila de púas sale del suelo hacia donde miras. 8 de daño', 'A row of spikes bursts out where you look. 8 damage'), ('Tres filas en abanico, más largas. 13 de daño', 'Three longer rows in a fan. 13 damage')]),
    'tentaculo': (('Tentáculo', 'Tentacle'), [('Agarra a un enemigo a 14 bloques, lo estruja y luego lo lanzas', 'Grab an enemy 14 blocks away, squeeze it and then throw it'), ('Llega a 22 bloques, y si coge una pared tira de ti', 'Reaches 22 blocks, and if it grabs a wall it pulls you')]),
    'martillo': (('Brazo martillo', 'Hammer Arm'), [('El brazo crece y aplasta a todos los que haya delante. 13 de daño', 'Your arm grows and crushes everyone ahead. 13 damage'), ('Golpe más ancho, 24 de daño y una corona de pinchos', 'Wider blow, 24 damage and a crown of spikes')]),
    'agil': (('Agilidad', 'Agility'), [('Corres un 12% más y pegas más rápido', 'Run 12% faster and strike quicker'), ('Corres un 24% más y subes bloques sin saltar', 'Run 24% faster and step up blocks without jumping'), ('Corres un 36% más y pegas muy rápido', 'Run 36% faster and strike very quickly')]),
    'resorte': (('Resorte', 'Spring'), [('Saltas más alto y caes mejor', 'Jump higher and land better'), ('Saltas casi tres bloques y las caídas no te hacen nada', 'Jump almost three blocks and falls do nothing to you')]), 'vision': (('Visión', 'Vision'), [('Ves de noche y en las cuevas. Se quita y se pone en la rueda', 'See at night and in caves. Toggle it on the wheel')]),
    'nucleo': (('Segundo núcleo', 'Second Core'), [('Lo que pasa del 60% de la barra se guarda aparte, hasta 60. Si te destrozan con 20 o más, te rehaces con eso', 'What you have above 60% of the bar is stored apart, up to 60. If you are destroyed with 20 or more stored, you rebuild instead of dying'), ('Guarda 120, y al reventar le haces daño a los de alrededor', 'Stores 120, and bursting hurts everyone around'), ('Guarda 200, revienta mucho más fuerte y te rehaces en la mitad de tiempo', 'Stores 200, bursts much harder and rebuilds in half the time')]),
    'piel': (('Piel adaptable', 'Adaptive Skin'), [('Cúbrete de una materia que conozcas: haz clic en ella aquí abajo. Cada una hace algo distinto', 'Cover yourself in a material you know: click it below. Each one does something different'), ('Cuando algo te hace daño, tu piel cambia sola a la que mejor lo aguanta', 'When something hurts you, your skin switches by itself to the one that resists it best')]),
    'copia': (('Copiar criaturas', 'Copy Creatures'), [('Mantén la R mirando a un animal o a un monstruo y aprendes a ser como él. Luego elígelo en la rueda', 'Hold R on an animal or a monster to learn to be like it. Then pick it on the wheel'), ('Aprendes el doble de rápido y puedes ser las criaturas muy grandes', 'Learn twice as fast and become the very large creatures')]),
    'crias': (('Crías', 'Spawnlings'), [('Gasta 20 de masa y suelta una cría que te sigue, pelea, mina o recoge. Dos a la vez', 'Spend 20 mass to release a spawnling that follows, fights, mines or collects. Two at once'), ('Cuatro a la vez, y una más por cada nivel de tu nido', 'Four at once, plus one per level of your nest'), ('Seis a la vez, y una más por cada nivel de tu nido', 'Six at once, plus one per level of your nest')]),
    'titan': (('Titán', 'Titan'), [('Solo con el núcleo de una reina. Casi seis bloques de alto: el clic derecho revienta el suelo y agachado da un pisotón', 'Needs a queen core. Almost six blocks tall: right-click smashes the ground and sneaking stomps'), ('Aguantas de titán casi el doble, y pegas un 40% más', 'Stay a titan almost twice as long and hit 40% harder')]),
    'nube': (('Nube de nanites', 'Nanite Cloud'), [('Sale de tu cuerpo, va sola a por un enemigo, se lo come y te trae su masa', 'Leaves your body, chases an enemy, eats it and brings you its mass'), ('Come más deprisa y salta a otros dos enemigos', 'Eats faster and jumps to two more enemies'), ('Salen tres nubes a la vez y saltan hasta cinco veces', 'Three clouds at once, and they jump up to five times')]),
    'liquido': (('Forma líquida', 'Liquid Form'), [('Agáchate dos veces: un charco que cabe por media rendija y sube paredes. El clic derecho sale de golpe con pinchos', 'Sneak twice quickly: you are a puddle that fits through half a gap and climbs walls. Right-click bursts out with spikes'), ('Te cuelas por puertas, vallas, rejas y hojas', 'Seep through doors, fences, bars and leaves')]),
}
PIELES = {   # nombre de la piel y lo que hace (los números están en ser/Piel y ser/CuerpoEventos)
    'aleacion': (('Piel de siempre', 'Usual Skin'), ('Nada especial', 'Nothing special')),
    'piedra': (('Piel de piedra', 'Stone Skin'), ('Aguanta un poco los golpes, las flechas y las bombas. Cuesta más moverte', 'Resists blows, arrows and bombs a little. Harder to push')),
    'organico': (('Piel viva', 'Living Skin'), ('Al sol recuperas masa sola. Arde con facilidad', 'Regain mass in the sun. Burns easily')),
    'hierro': (('Piel de hierro', 'Iron Skin'), ('Los golpes y las flechas hacen un 28% menos', 'Blows and arrows deal 28% less')),
    'cobre': (('Piel de cobre', 'Copper Skin'), ('Los rayos no te hacen nada y tus golpes dan calambre', 'Lightning does nothing and your hits shock')),
    'carbon': (('Piel de carbón', 'Coal Skin'), ('En lo oscuro casi no te ven. Arde con facilidad', 'Hard to spot in the dark. Burns easily')),
    'redstone': (('Piel de redstone', 'Redstone Skin'), ('Corres un 22% más y pegas más rápido', 'Run 22% faster and strike quicker')),
    'oro': (('Piel de oro', 'Golden Skin'), ('La magia hace un 70% menos y los piglins te dejan en paz', 'Magic deals 70% less and piglins leave you alone')),
    'cristal': (('Piel de cristal', 'Crystal Skin'), ('Muchas flechas rebotan. Los golpes duelen un poco más', 'Many arrows bounce off. Blows hurt a bit more')),
    'slime': (('Piel de slime', 'Slime Skin'), ('Las caídas no duelen y quien te pega sale rebotado', 'Falls do not hurt and attackers bounce back')),
    'acero': (('Piel de acero', 'Steel Skin'), ('Golpes y flechas, un 38% menos. Y quien te pega se pincha', 'Blows and arrows deal 38% less. Attackers get pricked')),
    'diamante': (('Piel de diamante', 'Diamond Skin'), ('Los golpes y las flechas hacen la mitad', 'Blows and arrows deal half')),
    'obsidiana': (('Piel de obsidiana', 'Obsidian Skin'), ('Las explosiones no te hacen nada y el fuego muy poco. Vas un 10% más lento', 'Explosions do nothing and fire very little. You move 10% slower')),
    'fuego': (('Piel de fuego', 'Fire Skin'), ('Ni el fuego ni la lava te queman, y prendes a quien te toca. El agua te quita masa', 'Fire and lava do not burn you, and you ignite whoever touches you. Water drains mass')),
    'ender': (('Piel de ender', 'Ender Skin'), ('A veces esquivas el golpe apareciendo en otro lado. El agua te quita masa', 'Sometimes dodge a blow by blinking away. Water drains mass')),
    'netherita': (('Piel de netherita', 'Netherite Skin'), ('No ardes, todo duele casi la mitad y nada te mueve', 'You do not burn, everything hurts almost half and nothing moves you')),
}
DONES = {
    'vuela': ('Vuela: dos saltos seguidos', 'Flies: jump twice'), 'trepa': ('Trepa por las paredes', 'Climbs walls'), 'nada': ('Nada y respira bajo el agua', 'Swims and breathes underwater'), 'ignifuga': ('El fuego no le hace nada', 'Immune to fire'),
    'planea': ('Planea al caer', 'Glides when falling'), 'monstruo': ('Los monstruos la creen suya', 'Monsters take it for one of theirs'), 've': ('Ve en la oscuridad', 'Sees in the dark'), 'sin_caida': ('No le duelen las caídas', 'No fall damage'),
    'corre': ('Corre mucho', 'Runs fast'), 'salta': ('Salta mucho', 'Jumps high'), 'fuerte': ('Pega muy fuerte', 'Hits very hard'),
}
BOTONES = {
    'voz': (('Hacer su ruido', 'Make Its Noise'), ('Nada más. Pero queda genial', 'That is all. But it looks great')), 'eco': (('Sentidos', 'Senses'), ('Ves brillar a través de las paredes a todos los de alrededor', 'See everyone around glow through walls')),
    'teleporte': (('Teletransporte', 'Teleport'), ('Apareces donde estés mirando, hasta a 40 bloques', 'Appear where you look, up to 40 blocks away')), 'fuego': (('Bolas de fuego', 'Fireballs'), ('Tres de golpe', 'Three at once')),
    'bola': (('Bola explosiva', 'Explosive Fireball'), ('Una grande que revienta al chocar', 'A big one that bursts on impact')), 'explota': (('Explotar', 'Explode'), ('Revientas con todo alrededor y te vuelves a juntar', 'Blow up everything around and pull yourself together')),
    'sonico': (('Rayo sónico', 'Sonic Ray'), ('Atraviesa a todos los que pille en línea', 'Goes through everyone in line')), 'embestida': (('Embestida', 'Charge'), ('Sales disparado y te llevas por delante lo que haya', 'Dash forward and ram whatever is ahead')),
    'lanza': (('Lanzar por los aires', 'Fling'), ('Al que tengas delante lo mandas al cielo', 'Send whoever is in front of you skyward')), 'tela': (('Telaraña', 'Web'), ('Deja pegado al que le des', 'Sticks whoever it hits')),
    'huevo': (('Lanzar un huevo', 'Throw an Egg'), ('Con suerte sale un pollito', 'With luck, a chick hatches')), 'tinta': (('Tinta', 'Ink'), ('Ciega a todos los de alrededor y te pierden de vista', 'Blinds everyone around and they lose you')),
    'mordisco': (('Mordisco', 'Bite'), ('Duele, y te da un poco de masa', 'It hurts, and gives you a little mass')), 'veneno': (('Veneno', 'Poison'), ('Un mordisco que envenena', 'A poisonous bite')),
    'pasta': (('Pastar', 'Graze'), ('Come hierba, flores y hojas: dan masa', 'Eats grass, flowers and leaves for mass')), 'flecha': (('Disparar', 'Shoot'), ('Una flecha, sin gastar flechas', 'An arrow, without using arrows')),
}
MODOS = {'uno': (('Un bloque', 'One Block'), ('Solo el bloque que miras', 'Only the block you look at')), 'area': (('Tres por tres', 'Three by Three'), ('Un hueco de nueve bloques. Agachado, solo uno', 'A nine-block hole. Sneak for just one')), 'veta': (('Veta', 'Vein'), ('Todos los bloques iguales que se toquen', 'All touching blocks of the same kind')),
         'arbol': (('Árbol', 'Tree'), ('Mira un tronco: cae el árbol entero', 'Look at a log: the whole tree goes')), 'tunel': (('Túnel', 'Tunnel'), ('Tres por tres y siete bloques de fondo', 'Three by three and seven blocks deep'))}
OTROS = {
    f'itemGroup.{MOD}': ('Voltaje: Enjambre', 'Voltaje: Swarm'), f'key.categories.{MOD}': ('Voltaje: Enjambre', 'Voltaje: Swarm'), f'key.{MOD}.absorber': ('Absorber (mantener)', 'Absorb (hold)'), f'key.{MOD}.evolucion': ('Evolución (toque) y rueda (mantener)', 'Evolution (tap) and wheel (hold)'),
    'gamerule.voltajeEnjambreElegir': ('Voltaje: preguntar si quieren ser humano o alien', 'Voltaje: ask whether to be human or alien'), 'gamerule.voltajeEnjambreElegir.description': ('A los jugadores que entran por primera vez en el mundo', 'To players joining the world for the first time'),
    'block.capsula_estrellada': ('Cápsula estrellada', 'Crashed Pod'), 'block.aleacion_viva': ('Aleación viva', 'Living Alloy'), 'item.nanites': ('Nanites', 'Nanites'), 'item.semilla_nanites': ('Semilla de nanites', 'Nanite Seed'), 'entity.capsula': ('Cápsula', 'Pod'), 'entity.replica': ('Enjambre', 'Swarm'),
    f'elegir.{MOD}.titulo': ('¿Qué quieres ser?', 'What do you want to be?'), f'elegir.{MOD}.humano': ('HUMANO', 'HUMAN'), f'elegir.{MOD}.humano.que': ('Minecraft de siempre: hambre, corazones y herramientas', 'Regular Minecraft: hunger, hearts and tools'), f'elegir.{MOD}.humano.boton': ('Quiero ser humano', 'Be human'),
    f'elegir.{MOD}.alien': ('ENJAMBRE', 'SWARM'), f'elegir.{MOD}.alien.que': ('Un alien de nanites. Caes del cielo sin nada, absorbes materiales y evolucionas', 'A nanite alien. You fall from the sky with nothing, absorb materials and evolve'), f'elegir.{MOD}.alien.boton': ('Quiero ser el alien', 'Be the alien'),
    f'rueda.{MOD}.titulo': ('El enjambre', 'The Swarm'), f'rueda.{MOD}.ataque': ('Ataque del clic derecho con la mano vacía. Gasta %s de masa', 'Right-click attack with an empty hand. Costs %s mass'), f'rueda.{MOD}.sin': ('Todavía no lo sabes hacer: mira en la evolución', 'You cannot do this yet: check the evolution tree'),
    f'rueda.{MOD}.quitar': ('Está puesta. Elígela para quitarla', 'It is on. Pick it to turn it off'), f'rueda.{MOD}.poner': ('Elígela para ver en la oscuridad', 'Pick it to see in the dark'), f'rueda.{MOD}.evolucion': ('Evolución', 'Evolution'),
    f'evolucion.{MOD}.titulo': ('Evolución', 'Evolution'), f'evolucion.{MOD}.llevas': ('%s de %s mejoras', '%s of %s upgrades'), f'evolucion.{MOD}.masa': ('Masa', 'Mass'), f'evolucion.{MOD}.luz': ('Luz', 'Glow'), f'evolucion.{MOD}.metal': ('Metal', 'Metal'),
    f'evolucion.{MOD}.cuerpo': ('CUERPO', 'BODY'), f'evolucion.{MOD}.garra': ('GARRA', 'CLAW'), f'evolucion.{MOD}.comer': ('COMER', 'FEED'), f'evolucion.{MOD}.ataque': ('ATAQUE', 'ATTACK'), f'evolucion.{MOD}.moverse': ('MOVERSE', 'MOVE'),
    f'evolucion.{MOD}.completa': ('Completa', 'Complete'), f'evolucion.{MOD}.antes': ('Antes necesitas %s %s', 'First you need %s %s'), f'evolucion.{MOD}.falta_nucleo': ('Vence a una reina y coge su núcleo', 'Defeat a queen and take her core'),
    f'evolucion.{MOD}.usa_nucleo': ('Clic derecho con el núcleo en la mano', 'Right-click with the core in hand'), f'evolucion.{MOD}.aprender': ('Aprender', 'Learn'), f'evolucion.{MOD}.mejorar': ('Mejorar', 'Upgrade'),
    f'jei.{MOD}.absorber': ('Absorber', 'Absorb'), f'jei.{MOD}.masa': ('+%s de masa', '+%s mass'), f'tooltip.{MOD}.da': ('Absorber: +%s de masa', 'Absorb: +%s mass'), f'tooltip.{MOD}.materia': (', +%s %s', ', +%s %s'),
    'entity.nube': ('Nube de nanites', 'Nanite Cloud'), f'hud.{MOD}.rehaciendo': ('Rehaciendo el cuerpo', 'Rebuilding the body'), f'evolucion.{MOD}.criaturas': ('Criaturas', 'Creatures'),
    f'piel.{MOD}.como': ('%s', '%s'), f'piel.{MOD}.quitar': ('La llevas puesta. Clic para quitarla', 'You are wearing it. Click to remove'), f'piel.{MOD}.poner': ('Clic para ponértela: gasta %s y %s de masa', 'Click to wear it: costs %s and %s mass'),
    f'criaturas.{MOD}.titulo': ('Criaturas', 'Creatures'), f'criaturas.{MOD}.sabes': ('Sabes ser %s', 'You can be %s'), f'criaturas.{MOD}.ninguna': ('Todavía no sabes ser ninguna. Mantén la R mirando a un animal o a un monstruo, o cómetelo con la nube', 'You cannot be any yet. Hold R on an animal or a monster, or eat it with the cloud'),
    f'criaturas.{MOD}.evolucion': ('Evolución', 'Evolution'), f'criaturas.{MOD}.volver': ('Volver a tu cuerpo', 'Back to your body'), f'criaturas.{MOD}.grande': ('Muy grande: mejora Copiar', 'Too big: upgrade Copy'), f'criaturas.{MOD}.ser': ('Ser esta (8 de masa)', 'Be this one (8 mass)'),
    f'rueda.{MOD}.liquido': ('Vuélvete un charco. También con dos toques de agacharte', 'Turn into a puddle. Also by sneaking twice'), f'rueda.{MOD}.seco': ('Vuelve a ponerte de pie', 'Stand up again'), f'rueda.{MOD}.criaturas': ('Criaturas', 'Creatures'), f'rueda.{MOD}.criaturas.que': ('Elige en cuál convertirte', 'Pick one to turn into'),
    f'rueda.{MOD}.volver': ('Volver a tu cuerpo', 'Back to your body'), f'rueda.{MOD}.volver.que': ('Deja de ser esa criatura', 'Stop being that creature'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
    'gamerule.voltajeEnjambreCazadores': ('Voltaje: los cazadores van a por los aliens', 'Voltaje: hunters go after aliens'), 'gamerule.voltajeEnjambreCazadores.description': ('Cuando un alien llama mucho la atención, cae una patrulla', 'A patrol drops in when an alien draws too much attention'),
    'block.nido': ('Nido de nanites', 'Nanite Nest'), 'block.manto': ('Manto de nanites', 'Nanite Carpet'), 'block.costra': ('Costra de colmena', 'Hive Crust'), 'block.vena': ('Vena de colmena', 'Hive Vein'), 'block.corazon_colmena': ('Corazón de colmena', 'Hive Heart'),
    'item.modulo_cazador': ('Módulo de cazador', 'Hunter Module'), 'item.nucleo_reina': ('Núcleo de reina', 'Queen Core'),
    'entity.cria': ('Cría', 'Spawnling'), 'entity.rival': ('Cría rival', 'Rival Spawnling'), 'entity.red': ('Red electrificada', 'Electric Net'), 'entity.reina': ('Reina de la colmena', 'Hive Queen'), 'entity.cazador': ('Cazador', 'Hunter'),
    'entity.cazador.porra': ('Cazador con porra', 'Baton Hunter'), 'entity.cazador.rifle': ('Cazador con rifle', 'Rifle Hunter'), 'entity.cazador.capitan': ('Capitán de los cazadores', 'Hunter Captain'),
    f'tooltip.{MOD}.nido': ('Nivel %s', 'Level %s'), f'tooltip.{MOD}.modulo': ('Clic derecho: borra tu rastro y los cazadores te pierden', 'Right-click: erases your trail and hunters lose you'), f'tooltip.{MOD}.nucleo_reina': ('Clic derecho: absórbelo y sabrás ser un titán', 'Right-click: absorb it and learn to be a titan'),
    f'death.attack.{MOD}.electrico': ('%1$s se ha quedado frito', '%1$s got fried'), f'death.attack.{MOD}.electrico.player': ('%2$s ha frito a %1$s', '%1$s was fried by %2$s'),
    f'hud.{MOD}.colmena': ('Colmena: %s m', 'Hive: %s m'), f'evolucion.{MOD}.crias': ('Crías', 'Spawnlings'),
    f'rueda.{MOD}.crias': ('Haz crías y mándales trabajo', 'Make spawnlings and give them jobs'), f'rueda.{MOD}.titan': ('Crece hasta casi seis bloques. Hacen falta %s de masa, y se gasta sin parar', 'Grow to almost six blocks. Needs %s mass, which drains constantly'), f'rueda.{MOD}.encoger': ('Vuelve a tu tamaño', 'Return to your size'),
    f'crias.{MOD}.titulo': ('Tus crías', 'Your Spawnlings'), f'crias.{MOD}.hacer': ('Hacer una cría', 'Make a spawnling'), f'crias.{MOD}.cuesta': ('Gasta %s de masa', 'Costs %s mass'), f'crias.{MOD}.llenas': ('No caben más', 'No room for more'), f'crias.{MOD}.todas': ('Todas a la vez:', 'All at once:'),
    f'crias.{MOD}.ayuda': ('Mejora la habilidad o haz crecer el nido y podrás tener más', 'Upgrade the skill or grow your nest to have more'), f'crias.{MOD}.ninguna': ('No tienes ninguna cría cerca. Haz una y dile en qué trabajar', 'You have no spawnlings nearby. Make one and give it a job'),
    f'crias.{MOD}.seguir': ('Te sigue', 'Following'), f'crias.{MOD}.luchar': ('Pelea', 'Fighting'), f'crias.{MOD}.minar': ('Mina', 'Mining'), f'crias.{MOD}.recoger': ('Recoge', 'Collecting'),
    f'crias.{MOD}.seguir.que': ('Seguirme', 'Follow me'), f'crias.{MOD}.luchar.que': ('Pelear: ataca a los monstruos que se acerquen', 'Fight: attacks monsters that come close'), f'crias.{MOD}.minar.que': ('Minar: busca minerales alrededor y te los trae', 'Mine: looks for ores around and brings them to you'), f'crias.{MOD}.recoger.que': ('Recoger: te trae lo que haya por el suelo', 'Collect: brings you whatever is on the ground'), f'crias.{MOD}.adentro.que': ('Volver a mi cuerpo: recuperas su masa', 'Back into my body: regain its mass'),
    f'crias.{MOD}.seguir.todas': ('Que me sigan todas', 'Everyone follow me'), f'crias.{MOD}.luchar.todas': ('Todas a pelear', 'Everyone fight'), f'crias.{MOD}.minar.todas': ('Todas a minar', 'Everyone mine'), f'crias.{MOD}.recoger.todas': ('Todas a recoger', 'Everyone collect'), f'crias.{MOD}.adentro.todas': ('Todas a mi cuerpo', 'Everyone back into my body'),
    f'nido.{MOD}.titulo': ('Nido de nanites', 'Nanite Nest'), f'nido.{MOD}.nivel': ('Nivel %s', 'Level %s'), f'nido.{MOD}.ajeno': ('Es de %s', 'Belongs to %s'), f'nido.{MOD}.masa': ('Masa', 'Mass'), f'nido.{MOD}.energia': ('Energía', 'Power'), f'nido.{MOD}.dar': ('Dar 25', 'Give 25'), f'nido.{MOD}.coger': ('Coger 50', 'Take 50'),
    f'nido.{MOD}.refina': ('Refina: da por %s', 'Refines: times %s'), f'nido.{MOD}.meter': ('Meter', 'Insert'), f'nido.{MOD}.sacar': ('Sacar', 'Take out'), f'nido.{MOD}.sin_energia': ('Le falta energía', 'Needs power'), f'nido.{MOD}.refinando': ('Refinando…', 'Refining…'),
    f'nido.{MOD}.siguiente': ('Si crece:', 'If it grows:'), f'nido.{MOD}.completo': ('Está completo', 'Fully grown'), f'nido.{MOD}.masa_nido': ('Masa', 'Mass'), f'nido.{MOD}.crecer': ('Hacer crecer', 'Grow'), f'nido.{MOD}.buscar': ('Buscarla', 'Find it'), f'nido.{MOD}.otra': ('Buscar otra vez', 'Search again'),
    f'nido.{MOD}.colmena': ('Colmena rival en:', 'Rival hive at:'), f'nido.{MOD}.radio': ('Te recarga a %s bloques', 'Recharges you within %s blocks'),
    f'nido.{MOD}.gana1': ('Pincha a los monstruos, vuelves aquí al morir, caben 400 de masa y una cría más', 'Spikes monsters, you return here when you die, holds 400 mass and one more spawnling'), f'nido.{MOD}.gana2': ('Refina casi el doble de rápido, caben 800 de masa y encuentra la colmena rival', 'Refines almost twice as fast, holds 800 mass and finds the rival hive'),
    f'nido.{MOD}.gana3': ('Echa unas costillas enormes, caben 1600 de masa y la base puede levantarse y echar a andar', 'Grows huge ribs, holds 1600 mass and the base can stand up and walk'),
    f'nido.{MOD}.gana4': ('Le sale la corona, caben 3200 de masa y puede levantar la colmena gigante, para entrar en ella', 'Grows its crown, holds 3200 mass and can raise the giant hive, which you can walk into'),
    f'nido.{MOD}.gana5': ('Ya no puede crecer más. Ahora es la colmena más grande de todas', 'It cannot grow further. It is now the greatest hive of all'),
}

# ------------------------------------------------------------ la base: edificios, despensa y fábrica
def _t(grupo, d):
    for k, v in d.items():
        k = f'{grupo}.{MOD}.{k}'
        assert k not in OTROS, k   # una clave repetida se come la de antes sin avisar
        OTROS[k] = v


OTROS.update({'block.extractor': ('Extractor de minerales', 'Mineral Extractor'), 'block.manantial': ('Manantial', 'Spring'), 'block.fabrica': ('Fábrica viva', 'Living Factory')})
_t('edificio', {
    'extractor': ('Su raíz baja hasta el fondo y trae el mineral que elijas, sin dejar agujeros', 'Its root goes all the way down and brings up the mineral you choose, leaving no holes'),
    'manantial': ('Saca agua, lava o petróleo de debajo de la tierra y llena los tanques y tuberías que toque', 'Draws water, lava or oil from underground and fills any tanks and pipes it touches'),
    'fabrica': ('Pídele un objeto y lo hace entero, con todos sus pasos. También los de Create', 'Ask for an item and it makes it from scratch, with every step. Create ones too'),
    'sobre_manto': ('Se planta sobre el manto del nido', 'Plant it on the nest carpet'), 'creciendo': ('Creciendo: %s%%', 'Growing: %s%%'), 'suelto': ('El manto no llega al nido', 'The carpet does not reach the nest'),
    'sin_energia': ('El nido no tiene energía', 'The nest is out of power'), 'lleno': ('La despensa está llena', 'The pantry is full'), 'trabajando': ('Trabajando', 'Working'), 'quieto': ('Parado', 'Idle'),
    'gasta': ('Gasta', 'Uses'), 'pide_nivel': ('Nido nivel %s', 'Nest level %s')})
_t('extractor', {
    'elige': ('¿Qué traemos?', 'What shall we bring?'), 'busca': ('Busca: %s', 'Looking for: %s'), 'mirando': ('Buscando vetas', 'Looking for veins'), 'honda': ('Raíz honda', 'Deep root'), 'vetas': ('Vetas cerca: %s', 'Veins nearby: %s'),
    'no_hay': ('Aquí no hay de eso', 'None of that here'), 'cada': ('Tarda', 'Takes'), 'alcance': ('Alcance', 'Reach'),
    'nota': ('Se lleva las vetas que tiene debajo y deja roca en su sitio.', 'Takes the veins below it and leaves rock in their place.'),
    'nota_honda': ('No quedan vetas cerca: lo saca de lo más hondo, más despacio. No se acaba.', 'No veins left nearby: it pulls from the very deep, slower. It never runs out.')})
_t('mineral', {'todo': ('Lo que salga', 'Anything'), 'piedra': ('Piedra', 'Stone'), 'carbon': ('Carbón', 'Coal'), 'cobre': ('Cobre', 'Copper'), 'hierro': ('Hierro', 'Iron'), 'zinc': ('Zinc', 'Zinc'), 'redstone': ('Redstone', 'Redstone'),
    'lapis': ('Lapislázuli', 'Lapis Lazuli'), 'oro': ('Oro', 'Gold'), 'litio': ('Litio', 'Lithium'), 'uranio': ('Uranio', 'Uranium'), 'esmeralda': ('Esmeralda', 'Emerald'), 'diamante': ('Diamante', 'Diamond'), 'cuarzo': ('Cuarzo', 'Quartz'),
    'netherita': ('Restos ancestrales', 'Ancient Debris')})
_t('liquido', {'agua': ('Agua', 'Water'), 'lava': ('Lava', 'Lava'), 'petroleo': ('Petróleo', 'Oil')})
_t('manantial', {'elige': ('¿Qué bebemos?', 'What shall we drink?'), 'dentro': ('Cubos', 'Buckets'), 'saca': ('Cubos por segundo', 'Buckets per second'),
    'nota': ('Llena solo lo que tenga pegado. También puedes llenar un cubo con clic derecho.', 'Fills whatever touches it. You can also fill a bucket with right-click.')})
_t('modo', {'mesa': ('Montando', 'Crafting'), 'horno': ('Fundiendo', 'Smelting'), 'prensa': ('Prensando', 'Pressing'), 'mezcla': ('Mezclando', 'Mixing'), 'corte': ('Cortando', 'Cutting'), 'tritura': ('Triturando', 'Crushing'), 'lava': ('Lavando', 'Washing'),
    'monta': ('Colocando piezas', 'Deploying'), 'grande': ('Montando en grande', 'Mechanical crafting'), 'serie': ('Montando en serie', 'Sequenced assembly')})
_t('fabrica', {
    'buscar': ('Escribe para buscar', 'Type to search'), 'cuantos': ('¿Cuántos?', 'How many?'), 'elige': ('Elige a la izquierda lo que quieres.', 'Pick what you want on the left.'), 'hacer': ('Hacer %s', 'Make %s'), 'mantener': ('Mantener %s', 'Keep %s'),
    'mantener_que': ('Hace más cada vez que bajen de ahí en la despensa', 'Makes more whenever the pantry drops below that'), 'encargos': ('Encargos %s/%s', 'Orders %s/%s'), 'nada': ('Sin encargos', 'No orders'),
    'nada_largo': ('No hay encargos. Trabaja con lo que haya en la despensa del nido y guarda allí lo que hace.', 'No orders. It works with what is in the nest pantry and stores what it makes there.'),
    'falta': ('Falta en la despensa:', 'Missing in the pantry:'), 'paso': ('Paso %s de %s', 'Step %s of %s'), 'toca': ('Esperando su turno', 'Waiting its turn'), 'cumplido': ('Ya hay de sobra', 'Plenty in stock'), 'espera': ('Espera líquido', 'Waiting for fluid')})
_t('nido', {
    'hoja_nido': ('Nido', 'Nest'), 'hoja_edificios': ('Edificios', 'Buildings'), 'hoja_despensa': ('Despensa', 'Pantry'), 'nivel_corto': ('Nivel %s', 'Level %s'), 'baldosas': ('Manto: %s', 'Carpet: %s'), 'lejos': ('Llega a %s bloques', 'Reaches %s blocks'),
    'levantados': ('Edificios: %s', 'Buildings: %s'), 'levantar': ('Hacer crecer', 'Grow it'), 'pide_nivel': ('Pide nido nivel %s', 'Needs nest level %s'), 'busca_cosa': ('Escribe para buscar', 'Type to search'), 'guardado': ('Guardado', 'Stored'),
    'guardar_todo': ('Guardar mi mochila', 'Store my backpack'), 'ajuste_refina': ('Refinar el mineral', 'Refine the ore'), 'ajuste_guarda': ('Guardar lo refinado', 'Store refined items'), 'ajuste_abierto': ('Abierta a los tubos', 'Pipes can take out'),
    'ajuste_crece': ('El manto se extiende', 'Carpet spreads'), 'nota_despensa': ('Clic: coge una pila. Clic derecho: uno.', 'Click: take a stack. Right-click: one.')})

# ------------------------------------------------------------ la base, segunda parte: estómago, hormigas, defensas, muros, puertas y el mapa
OTROS.update({'block.estomago': ('Estómago', 'Stomach'), 'block.hormiguero': ('Hormiguero', 'Anthill'), 'block.tentaculo': ('Tentáculo guardián', 'Guardian Tentacle'), 'block.escupidor': ('Escupidor', 'Spitter'),
              'block.muro_vivo': ('Muro vivo', 'Living Wall'), 'block.puerta_viva': ('Puerta viva', 'Living Door'), 'item.feromona': ('Feromona', 'Pheromone')})
_t('edificio', {
    'estomago': ('Échale lo que no quieras: lo convierte en masa y energía para el nido, y en materias para ti', 'Throw in whatever you do not want: it becomes mass and power for the nest, and materials for you'),
    'hormiguero': ('Filas de hormigas de nanites que llevan cosas entre cofres y máquinas, sin tubos', 'Rows of nanite ants that carry things between chests and machines, without pipes'),
    'tentaculo': ('Sale del suelo y aplasta a los monstruos que se acerquen', 'Rises from the ground and crushes monsters that come close'),
    'escupidor': ('Dispara desde lejos pegotes que hacen daño y frenan', 'Shoots blobs from afar that hurt and slow down'),
    'muro': ('Aguanta mucho, y si lo rompen vuelve a crecer solo', 'Very tough, and it grows back by itself if broken'),
    'puerta': ('Se abre solo para ti y para tus crías. Pon varias juntas y serán una puerta grande', 'Opens only for you and your spawnlings. Place several together for one big door'),
    'parado': ('Parado por ti', 'Stopped by you'), 'parar': ('Parar', 'Stop'), 'seguir': ('Seguir', 'Resume')})
_t('defensa', {'sin_masa': ('El nido no tiene masa', 'The nest is out of mass'), 'ataca': ('Atacando', 'Attacking'), 'vigila': ('Vigila a %s bloques', 'Guarding %s blocks'), 'nadie': ('Ningún enemigo', 'No enemies'), 'hay': ('Enemigos a tiro: %s', 'Enemies in range: %s'),
    'alcance': ('Alcance', 'Reach'), 'bloques': ('%s bloques', '%s blocks'), 'dano': ('Daño', 'Damage'), 'cuesta': ('Cada golpe gasta', 'Each hit uses')})
_t('estomago', {'vacio': ('Tiene hambre', 'It is hungry'), 'come': ('Digiere %s', 'Digesting %s'), 'dentro': ('Dentro', 'Inside'), 'masa': ('Masa para el nido', 'Mass for the nest'), 'energia': ('Energía para el nido', 'Power for the nest'),
    'nota': ('Tira cosas encima o mételas con un tubo. Lo que da materias te las guarda a ti.', 'Drop things on it or pipe them in. Anything with materials gives them to you.'),
    'traga': ('Tragar lo que caiga cerca', 'Swallow nearby items'), 'muerde': ('Morder a los monstruos', 'Bite monsters')})
_t('hormiguero', {'sin_filas': ('Sin filas', 'No rows'), 'filas': ('Filas: %s de %s', 'Rows: %s of %s'), 'nueva': ('Nueva fila', 'New row'),
    'nota': ('Te da una feromona: clic en el cofre de donde cogen y clic en donde lo dejan.', 'Gives you a pheromone: click the chest they take from, then where they drop it.'),
    'vacio': ('Todavía no hay filas. Pulsa «Nueva fila» y marca dos cofres o máquinas: las hormigas buscan solas el camino.', 'No rows yet. Press "New row" and mark two chests or machines: the ants find the way by themselves.'),
    'minuto': ('%s por minuto', '%s per minute'), 'parada': ('Parada', 'Stopped'), 'estado0': ('Andando', 'Walking'), 'estado1': ('Nada que llevar', 'Nothing to carry'), 'estado2': ('Destino lleno', 'Target full'), 'estado3': ('Camino cortado', 'Path blocked'),
    'estado4': ('Falta un cofre', 'Chest missing'), 'girar': ('Darle la vuelta', 'Turn it around'), 'parar': ('Parar', 'Stop'), 'seguir': ('Seguir', 'Resume'), 'quitar': ('Quitar esta fila', 'Remove this row'), 'todo': ('Lleva de todo', 'Carries everything'),
    'quitar_filtro': ('Clic derecho: que lleve de todo', 'Right-click: carry everything'), 'de': ('Coge de %s (%s, %s, %s)', 'Takes from %s (%s, %s, %s)'), 'a': ('Lo deja en %s (%s, %s, %s)', 'Drops it in %s (%s, %s, %s)'),
    'que_llevan': ('Qué llevan', 'What they carry'), 'elige': ('Qué lleva la fila %s (clic para elegir)', 'What row %s carries (click to pick)')})
_t('feromona', {'no_guarda': ('Ahí no se pueden guardar cosas', 'Nothing can be stored there'), 'desde': ('De aquí cogen. Ahora, clic en donde lo dejan', 'They take from here. Now click where they drop it'),
    'sin_hormiguero': ('No hay ningún hormiguero tuyo cerca con sitio para otra fila', 'No anthill of yours nearby has room for another row'), 'llenas': ('Ese hormiguero ya no puede con más filas', 'That anthill cannot handle more rows'),
    'mismo': ('Es el mismo sitio', 'That is the same place'), 'lejos': ('Demasiado lejos del hormiguero', 'Too far from the anthill'), 'sin_camino': ('No encuentran camino entre los dos sitios', 'They cannot find a way between the two places'),
    'hecho': ('¡Las hormigas se ponen en marcha!', 'The ants are on the move!'), 'humano': ('Huele raro. Solo un enjambre sabe usarla', 'It smells odd. Only a swarm can use it'), 'marcado': ('Cogen de %s, %s, %s', 'They take from %s, %s, %s'),
    'nota': ('Clic en el cofre de donde cogen y luego en donde lo dejan. Agachado y al aire, se borra', 'Click the chest they take from, then where they drop it. Sneak and click the air to clear')})
_t('puerta', {'ajena': ('Esta puerta no es tuya', 'This door is not yours'), 'modo0': ('Se abre sola cuando llegas', 'Opens by itself when you arrive'), 'modo1': ('Siempre abierta', 'Always open'), 'modo2': ('Cerrada para todos', 'Closed to everyone')})
_t('muro', {'lejos': ('Lejos del nido no se cura solo', 'Too far from the nest to heal')})
_t('extractor', {'informe': ('%s, %s por minuto', '%s, %s per minute')})
_t('manantial', {'informe': ('%s, %s cubos por minuto', '%s, %s buckets per minute'), 'lleno': ('%s: está lleno', '%s: full')})
_t('fabrica', {'haciendo': ('Haciendo %s', 'Making %s'), 'esperando': ('Espera materiales', 'Waiting for materials')})
_t('nido', {'hoja_mapa': ('Mapa', 'Map'), 'ajuste_puas': ('Pinchos en el manto', 'Carpet spikes'), 'mapa_hay': ('Edificios: %s · Muros: %s', 'Buildings: %s · Walls: %s'), 'mapa_lejos': ('Está lejos', 'Too far away'), 'mapa_abrir': ('Abrir', 'Open'),
    'mapa_nota': ('Pulsa un edificio, aquí o en el mapa, para darle órdenes desde donde estés. La rueda acerca y aleja.', 'Click a building, here or on the map, to give it orders from wherever you are. The wheel zooms.')})

OTROS.update({'block.trono': ('Trono de la reina', 'Queen Throne'), 'block.membrana_viva': ('Membrana viva', 'Living Membrane'), 'block.brote_rival': ('Brote de colmena', 'Hive Sprout'), 'block.manto_rival': ('Manto rival', 'Rival Carpet'),
              'entity.hija': ('Hija de la reina', 'Queen Daughter'), 'entity.base_andante': ('Base andante', 'Walking Base')})
_t('edificio', {
    'trono': ('Tu propia reina. Pone crías con oficio: mineras, constructoras y soldados. Pide el núcleo de una reina vencida', 'Your own queen. She lays spawnlings with a trade: miners, builders and soldiers. Needs the core of a defeated queen'),
    'membrana': ('Deja ver y pasar la luz. También vuelve a crecer si la rompen', 'Lets you see and light through. It also grows back if broken'),
    'muralla': ('El nido levanta él solo una muralla redonda, con almenas y cuatro puertas', 'The nest raises a round wall by itself, with battlements and four doors'),
    'cupula': ('La colmena gigante: una cúpula de costillas y membrana alrededor del nido, con sitio para vivir dentro', 'The giant hive: a dome of ribs and membrane around the nest, with room to live inside'),
    'muralla.nombre': ('Muralla', 'Great Wall'), 'cupula.nombre': ('Colmena gigante', 'Giant Hive')})
_t('trono', {'corte': ('La corte', 'The court'), 'van': ('%s de %s', '%s of %s'), 'casta0': ('Mineras', 'Miners'), 'casta1': ('Constructoras', 'Builders'), 'casta2': ('Soldados', 'Soldiers'),
    'hace0': ('Buscan vetas y traen el mineral', 'Find veins and bring the ore'), 'hace1': ('Curan muros y aceleran las obras', 'Heal walls and speed up works'), 'hace2': ('Patrullan y te defienden', 'Patrol and defend you'),
    'pone0': ('Está poniendo una minera', 'Laying a miner'), 'pone1': ('Está poniendo una constructora', 'Laying a builder'), 'pone2': ('Está poniendo una soldado', 'Laying a soldier'), 'tiene': ('Hijas: %s de %s', 'Daughters: %s of %s'),
    'nota': ('Dile cuántas quieres de cada. Si cae alguna, pone otra.', 'Tell her how many of each. If one falls, she lays another.')})
_t('nido', {'colmena_no': ('Sin encontrar', 'Not found'), 'guerra_falta': ('Atacan en %s', 'Attack in %s'), 'guerra_quedan': ('¡Quedan %s!', '%s left!'),
    'guerra_ayuda': ('Ataques aguantados: %s. Brotes plantados cerca: %s. Cada ataque es más fuerte, y los brotes traen más gente. Si su reina cae, se acaba.', 'Attacks survived: %s. Sprouts nearby: %s. Each attack is stronger, and sprouts bring more of them. It ends when their queen falls.'),
    'brote': ('Brote rival en X %s, Z %s', 'Rival sprout at X %s, Z %s'), 'radio_muralla': ('Radio: %s', 'Radius: %s'), 'obra_va': ('Levantando: %s %%', 'Building: %s %%'), 'obra_recoge': ('Recogiendo: %s %%', 'Taking down: %s %%'),
    'obra_seca': ('Falta masa (%s %%)', 'Needs mass (%s %%)'), 'obra_ocupado': ('Hay otra obra', 'Busy building'), 'recoger': ('Recoger', 'Take down'), 'andar': ('Echar a andar', 'Make it walk'),
    'andar_ayuda': ('La base entera se levanta sobre seis patas y te lleva encima, con todo lo que hay dentro de los edificios. La muralla se queda aquí.', 'The whole base stands up on six legs and carries you, with everything inside its buildings. The great wall stays here.')})
_t('guerra', {'llega': ('La otra colmena ataca en %s', 'The other hive attacks in %s'), 'quedan': ('Ataque al nido: quedan %s', 'Nest under attack: %s left')})
_t('colmena', {'de': ('Esta colmena es de %s. Manda un tributo a su nido cada minuto', 'This hive belongs to %s. It sends tribute to their nest every minute')})
_t('andante', {'titulo': ('Base andante (%s)', 'Walking base (%s)'), 'tecla0': ('Clic: pisotón', 'Click: stomp'), 'tecla1': ('Mayús: bajarse', 'Shift: get off'), 'tecla2': ('Abajo, Mayús+clic: plantar', 'On foot, Shift+click: plant'),
    'ayuda': ('WASD para andar, clic para pisar. Abajo, agachado y clic derecho, se planta', 'WASD to walk, click to stomp. On the ground, sneak and right-click to plant it'),
    'seca': ('Sin energía ni masa no puede andar', 'It cannot walk without power or mass'), 'no_sitio': ('Aquí no hay sitio para plantarla', 'There is no room to plant it here'), 'no_nivel': ('El nido tiene que ser de nivel 4', 'The nest must be level 4'),
    'no_masa': ('El nido necesita 60 de masa para levantarse', 'The nest needs 60 mass to stand up'), 'no_cupula': ('Dentro de la colmena gigante no cabe de pie. Recógela antes', 'It cannot stand up inside the giant hive. Take it down first'),
    'no_obra': ('Espera a que acabe la obra', 'Wait until the work is finished'), 'no_ataque': ('¡En mitad de un ataque, no!', 'Not in the middle of an attack!'), 'no_techo': ('Hay algo encima que no la deja levantarse', 'Something above keeps it from standing up')})

for m, (n, q) in PIELES.items():
    OTROS[f'piel.{MOD}.{m}'] = n; OTROS[f'piel.{MOD}.{m}.que'] = tuple(x.replace('%', '%%') for x in q)
for d, n in DONES.items():
    OTROS[f'don.{MOD}.{d}'] = n
for b, (n, q) in BOTONES.items():
    OTROS[f'boton.{MOD}.{b}'] = n; OTROS[f'boton.{MOD}.{b}.que'] = q
for m, (n, de) in MATERIAS.items():
    OTROS[f'materia.{MOD}.{m}'] = n; OTROS[f'materia.{MOD}.{m}.de'] = de
for h, (n, niveles) in HABILIDADES.items():
    OTROS[f'habilidad.{MOD}.{h}'] = n
    for i, t in enumerate(niveles):
        OTROS[f'habilidad.{MOD}.{h}.{i + 1}'] = t
for m, (n, q) in MODOS.items():
    OTROS[f'devorar.{MOD}.{m}'] = n; OTROS[f'devorar.{MOD}.{m}.que'] = q
for k, v in OTROS.items():
    # en estos textos un % suelto rompe la traducción: solo valen %s y %%
    if k.startswith('habilidad'):
        v = tuple(x.replace('%', '%%') for x in v)
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity', 'effect') else k] = v
# los mismos que en el código, con sus niveles
en = lambda f: open(os.path.join(JAVA, 'ser', f), encoding='utf-8').read()
assert list(MATERIAS) == re.findall(r'[A-Z]+\("([a-z]+)", 0x', en('Materia.java'))
_h = {m[0]: m[1].count('c(') for m in re.findall(r'^    [A-Z]+\("([a-z]+)", \d, \d, (.*)\)[,;]$', en('Habilidad.java'), re.M)}
assert _h == {h: len(n) for h, (_, n) in HABILIDADES.items()}, (_h, {h: len(n) for h, (_, n) in HABILIDADES.items()})
assert list(PIELES) == list(MATERIAS)
assert set(re.findall(r'\b[A-Z]+\((?=\d+, \d+\))', en('Forma.java').split('public enum Boton')[1].split(';')[0])) == {b.upper() + '(' for b in BOTONES}
assert set(re.findall(r'"([a-z_]+)"', re.search(r'DONES = \{(.*?)\}', en('Forma.java')).group(1))) <= set(DONES)
assert list(MODOS) == re.findall(r'[A-Z]+\("([a-z]+)", ', en('Devorar.java'))

# ------------------------------------------------------------ Ponder
INGLES = {
    'despertar': ('Being a swarm', [
        'If you choose to be the alien when a world starts, you arrive in this pod. It stores mass: take it with an empty hand',
        'Give it power with a cable and it makes more mass by itself',
        'In an existing world, hold the Nanite Seed and you turn into one. Use it again to be human',
        'Mass is your life, your food and your ammo. If you have little left, you shrink',
        'And the more you have, the bigger you are and the more hits you take']),
    'absorber': ('Absorbing and evolving', [
        'With an empty hand, hold R while looking at a block: the nanites cover it and take it apart',
        'Each block gives you mass and a material. Materials show on your body',
        'You can also absorb what you hold in your hand and what lies on the ground',
        'Tap C to open the evolution tree and spend materials to learn',
        'There are modes to eat a three by three hole, a vein, a tree or a tunnel at once. Hold C to change them']),
    'ataques': ('Attacking with your body', [
        'With an empty hand, right-click launches the chosen attack. Each one costs a little mass',
        'Spikes burst out of the ground in a row, wherever you look',
        'The tentacle grabs an enemy and brings it to you. Click again to throw it through the air',
        'The hammer arm crushes and pushes everyone around',
        'Hold C to choose the attack on the wheel']),
    'formas': ('Changing shape', [
        'With Adaptive Skin you cover yourself in a material: open the evolution tree and click it',
        'Each one does something: obsidian takes explosions, slime takes falls and fire burns whoever hits you',
        'Sneak twice quickly and you turn into liquid. That way you fit through half a gap',
        'You also climb walls. And with the second level you seep through doors, fences and bars',
        'With Copy Creatures, hold R on an animal or a monster and you learn to be like it',
        'Hold C and choose which one to turn into. You fly, climb or swim like it, and right-click does its thing']),
    'nube': ('The cloud and the second core', [
        'The nanite cloud leaves your body, goes after the enemy by itself and eats it',
        'Then it returns with its mass. Upgraded, it jumps from one enemy to another',
        'With Second Core, whatever you have above 60% of the bar is stored apart',
        'If you are destroyed you do not die: the core remains, you can move, and the body rebuilds from that reserve']),
    'crias': ('The offspring', [
        'Once you learn to have offspring, you take them out of your own mass: hold C and choose Offspring',
        'They follow and defend you. On that same screen you give each one a job, or the same job to all',
        'Mine: they look for ore nearby, eat it and bring you the mass and the materials',
        'Collect: they bring you everything lying on the ground',
        'Fight: they go after monsters. If something blocks the way, they melt into a cloud and go through it',
        'And if you call them back in, you recover almost all their mass']),
    'nido': ('The nest', [
        'The nest is your home. Click it once and it is yours',
        'With power from a cable it makes mass, and it recharges you when you are close',
        'It refines ore: two ingots from each, and three once it has grown. Pipes can feed and empty it',
        'Open it to make it grow. At level two it defends itself with spikes, and you come back here if you die',
        'And once complete it senses where the other hive is hiding']),
    'base': ('A living base', [
        'The nest spreads its carpet over the ground. Whatever you plant on it is connected, without cables or pipes',
        'To take it further, right-click with Nanites on the edge',
        'Buildings are bought in the nest, in the Buildings tab. Plant one on the carpet and it grows by itself',
        'The extractor sends its root down and brings up the mineral you choose. It reaches the nest through the vein',
        'The nest refines it and stores it in its pantry. Everything uses the power of the nest',
        'The spring draws water, lava or oil, and fills the tanks and pipes it touches']),
    'fabrica': ('The living factory', [
        'The living factory makes whatever you ask for with what is in the nest pantry',
        'Open it, find the item and say how many. It works out every step by itself: smelting, pressing, mixing, assembling',
        'It also knows the Create recipes. If one needs water or lava, plant a spring nearby',
        'If something is missing, it tells you in red what and how many. What it makes is stored in the nest',
        'With Keep, it makes more whenever you run low']),
    'hormigas': ('The stomach and the anthill', [
        'The stomach eats whatever falls nearby: it gives mass and power to the nest, and keeps the materials for you',
        'You can also fill it with pipes. And if a monster comes close, it takes a bite',
        'The anthill carries things from one place to another without pipes',
        'With the Pheromone, right-click the chest they take things from...',
        '... and click again on the chest or machine where they drop them',
        'They find the way by themselves: they climb walls and go around whatever is in between',
        'On its screen you choose what each row carries, stop it or turn it around']),
    'defensas': ('Defending the base', [
        'The living wall is bought in the nest. Place it wherever you want, close to it',
        'If someone breaks it, the nest remembers and it grows back by itself. Each piece uses a little mass',
        'The living door only opens for you and your spawnlings. Several together make one big door',
        'Right-click it to keep it always open, or closed to everyone',
        'The tentacle rises from the ground and crushes monsters that come close',
        'The spitter hits from afar and slows down whoever it hits. It needs a level 2 nest',
        'On the Map tab of the nest you see the whole base and give orders to every building from there']),
    'cazadores': ('The hunters', [
        'The more you eat, the more you are noticed: that is the eye next to your mass. Underground you are noticed less',
        'When it fills up, hunters drop from the sky. Their weapons are electric, and that is what hurts us most',
        'The rifleman gives a warning before shooting: a line lights up. Get behind something',
        'The captain throws a net that pins you down. As a puddle you slip out of it',
        'Copper skin takes the electricity to the ground. And in the shape of an animal they lose your trail',
        'The captain drops a radio module. Use it and you erase your trail for a day']),
    'reina': ('The queen and the titan', [
        'The other hive is far away. Your complete nest sets the marker. Its heart beats in the middle',
        'If you get close or hit it, the queen comes out. Go full of mass: she hits hard, leaps and releases offspring',
        'Lightning and electricity hurt her twice as much, just like you',
        'When she falls she drops her core. Absorb it with right-click and you can learn to be a titan',
        'With 160 mass, choose it on the C wheel. You grow to almost six metres and your blows lift the ground',
        'It spends mass all the time: when little is left, you return to your size']),
    'trono': ('Your own queen', [
        'The throne is bought in the nest. It needs a level 3 nest and the core of a defeated queen',
        'On her screen you choose how many daughters of each trade you want. Each one uses mass from the nest',
        'Miners look for veins under the base and bring the ore to the nest',
        'Builders speed up works and growing buildings, and spread the carpet',
        'Soldiers patrol and charge at any monster that comes near',
        'If one falls, the queen lays another. The higher the nest level, the more daughters fit']),
    'gigante': ('The giant hive', [
        'At level 4 the nest grows ribs, and at level 5 its crown. It holds up to 3200 mass',
        'At level 5, in the Buildings tab you can raise the giant hive',
        'It grows by itself, piece by piece, using mass. With builders it takes much less time',
        'It has four living doors that only open for your own',
        'There is room to live inside, with a ramp and a gallery above. The nest and your buildings stay in the middle',
        'It is made of living wall: if someone breaks it, it grows back. The same button takes it down',
        'The great wall is raised the same way, but around the whole base. You choose the radius, and it needs level 2']),
    'guerra': ('The war of the hives', [
        'Once you find the other hive, it also knows where you live, and attacks your nest every so often',
        'An alarm sounds a minute before. They come to eat the mass of the nest: if they finish it, you lose',
        'From the second attack on, brutes come: they are huge and bite through walls',
        'Afterwards they plant a sprout nearby, which turns the ground red. Tear it out: while it lives, more will come',
        'The war ends at their home. Defeat their queen and right-click the dead heart',
        'Now it is yours. Every minute it sends ore, mass and power to your nest, wherever you are']),
    'andante': ('The walking base', [
        'With a level 4 nest, its screen has a new button: Make it walk',
        'The whole base climbs onto six legs and carries you, with everything inside its buildings',
        'It moves with the walking keys, and steps over houses, rivers and ravines',
        'Click to stomp where you look. Spitters shoot, and the extractor keeps bringing up ore',
        'Get off, then sneak and right-click to plant it right there',
        'Walking uses power from the nest or, if there is none, mass. The great wall stays where it was']),
}
ruta = os.path.join(JAVA, 'ponder', 'EnjambrePonderScenes.java')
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

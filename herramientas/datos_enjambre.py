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

# ------------------------------------------------------------ etiquetas y botín
BLOQUES = ['capsula_estrellada', 'aleacion_viva']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in BLOQUES])
etiqueta('voltaje/tags/item/no_replicable.json', P('semilla_nanites'))
etiqueta('minecraft/tags/entity_type/can_breathe_under_water.json', P('replica'))
for b in BLOQUES:
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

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
       'capsula': ('La cápsula se vacía', 'Pod drains')}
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
    f'evolucion.{MOD}.titulo': ('Evolución del enjambre', 'Swarm Evolution'), f'evolucion.{MOD}.llevas': ('%s de %s mejoras', '%s of %s upgrades'), f'evolucion.{MOD}.masa': ('Masa', 'Mass'), f'evolucion.{MOD}.luz': ('Luz', 'Glow'), f'evolucion.{MOD}.metal': ('Metal', 'Metal'),
    f'evolucion.{MOD}.cuerpo': ('CUERPO', 'BODY'), f'evolucion.{MOD}.garra': ('GARRA', 'CLAW'), f'evolucion.{MOD}.comer': ('COMER', 'FEED'), f'evolucion.{MOD}.ataque': ('ATAQUE', 'ATTACK'), f'evolucion.{MOD}.moverse': ('MOVERSE', 'MOVE'),
    f'evolucion.{MOD}.completa': ('Completa', 'Complete'), f'evolucion.{MOD}.antes': ('Antes necesitas %s %s', 'First you need %s %s'), f'evolucion.{MOD}.aprender': ('Aprender', 'Learn'), f'evolucion.{MOD}.mejorar': ('Mejorar', 'Upgrade'),
    f'jei.{MOD}.absorber': ('Absorber', 'Absorb'), f'jei.{MOD}.masa': ('+%s de masa', '+%s mass'), f'tooltip.{MOD}.da': ('Absorber: +%s de masa', 'Absorb: +%s mass'), f'tooltip.{MOD}.materia': (', +%s %s', ', +%s %s'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}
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

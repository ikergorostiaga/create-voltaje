"""Datos de Voltaje: Defensa: tipo de daño, botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder, que
se leen de DefensaPonderScenes.java para que sean iguales).   python3 herramientas/datos_defensa.py
"""
import json
import os
import re

MOD = 'voltaje_defensa'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'defensa', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'defensa')


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def etiqueta(ruta, valores):
    escribir(ruta, {'values': valores})


def propio(*nombres):
    return [f'{MOD}:{n}' for n in nombres]


# ------------------------------------------------------------ daño de las torretas
escribir(f'{MOD}/damage_type/torreta.json', {'message_id': 'torreta', 'scaling': 'never', 'exhaustion': 0.0})
etiqueta('minecraft/tags/damage_type/no_knockback.json', propio('torreta'))

# ------------------------------------------------------------ botín
TORRETAS = ['torreta_ametralladora', 'torreta_lanzallamas', 'torreta_mortero', 'torreta_criogenica', 'torreta_antiaerea']
MINAS = ['mina_explosiva', 'mina_electrica', 'mina_humo']
MAQUINAS = ['nucleo_base', 'radar_base', 'centro_mando', 'fabrica_municion'] + TORRETAS
NORMALES = MAQUINAS + ['muro_blindado', 'alambrada_electrica'] + MINAS
SOBREVIVE = [{'condition': 'minecraft:survives_explosion'}]


def botin(n, **entrada):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:{n}', **entrada}],
                                                  'conditions': SOBREVIVE}]}


for n in NORMALES:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', botin(n))
escribir(f'{MOD}/loot_table/blocks/puerta_blindada.json', botin('puerta_blindada', conditions=[
    {'condition': 'minecraft:block_state_property', 'block': f'{MOD}:puerta_blindada', 'properties': {'half': 'lower'}}]))


def cantidad(a, b):
    return [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]


escribir(f'{MOD}/loot_table/entities/coloso_asedio.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:chatarra_asedio', 'functions': cantidad(8, 14)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:mejora_dano'}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:lingote_acero', 'functions': cantidad(4, 8)}]}]})

# ------------------------------------------------------------ etiquetas
etiqueta('minecraft/tags/block/mineable/pickaxe.json', propio(*NORMALES, 'puerta_blindada'))
etiqueta('minecraft/tags/block/needs_iron_tool.json', propio('muro_blindado', 'puerta_blindada', 'nucleo_base', *TORRETAS))
etiqueta('minecraft/tags/block/doors.json', propio('puerta_blindada'))
etiqueta('minecraft/tags/item/doors.json', propio('puerta_blindada'))
# así el matadero de Voltaje y otros mods lo tratan como un jefe
etiqueta('c/tags/entity_type/bosses.json', propio('coloso_asedio'))


# ------------------------------------------------------------ recetas
def I(v):
    return {'tag': v[1:]} if v.startswith('#') else {'item': v}


def forma(nombre, patron, clave, cat='redstone', n=1):
    escribir(f'{MOD}/recipe/{nombre}.json', {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron,
                                             'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': f'{MOD}:{nombre}', 'count': n}})


CIR, BOB, CAB, ACE, BAT = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:cable', 'voltaje:lingote_acero', 'voltaje:bateria'
HIE, LAT, HI, POL = 'create:iron_sheet', 'create:brass_sheet', 'minecraft:iron_ingot', 'minecraft:gunpowder'
DIS, PLA = 'minecraft:dispenser', 'minecraft:stone_pressure_plate'

forma('nucleo_base', ['GDG', 'XBX', 'AAA'], {'G': 'minecraft:amethyst_block', 'D': 'minecraft:diamond', 'X': CIR, 'B': BAT, 'A': ACE})
forma('radar_base', [' N ', 'XCX', 'HHH'], {'N': 'voltaje:antena', 'X': CIR, 'C': BOB, 'H': HIE})
forma('centro_mando', ['GGG', 'XTX', 'AAA'], {'G': 'minecraft:glass_pane', 'X': CIR, 'T': 'voltaje:terminal', 'A': ACE})
forma('torreta_ametralladora', [' SS', 'EXE', 'ABA'], {'S': 'create:shaft', 'E': 'create:cogwheel', 'X': CIR, 'A': ACE, 'B': BOB})
forma('torreta_lanzallamas', [' MD', 'TXT', 'ABA'], {'M': 'minecraft:flint_and_steel', 'D': DIS, 'T': 'create:fluid_pipe', 'X': CIR,
                                                     'A': ACE, 'B': BOB})
forma('torreta_mortero', ['A A', 'ADA', 'XBX'], {'A': ACE, 'D': DIS, 'X': CIR, 'B': BOB})
forma('torreta_criogenica', [' II', 'IXI', 'ABA'], {'I': 'minecraft:packed_ice', 'X': CIR, 'A': ACE, 'B': BOB})
forma('torreta_antiaerea', ['DND', 'EXE', 'ABA'], {'D': DIS, 'N': 'voltaje:antena', 'E': 'minecraft:ender_pearl', 'X': CIR, 'A': ACE, 'B': BOB})
forma('fabrica_municion', ['HPH', 'EXE', 'ABA'], {'H': HIE, 'P': 'create:mechanical_press', 'E': 'create:cogwheel', 'X': CIR, 'A': ACE, 'B': BOB})
forma('muro_blindado', ['HAH', 'AOA', 'HAH'], {'H': HIE, 'A': ACE, 'O': 'minecraft:obsidian'}, 'building', 8)
forma('puerta_blindada', ['HA', 'HA', 'HA'], {'H': HIE, 'A': ACE}, n=2)
forma('alambrada_electrica', ['R R', ' C ', 'R R'], {'R': 'minecraft:iron_bars', 'C': CAB}, n=4)
forma('mina_explosiva', ['P', 'T', 'H'], {'P': PLA, 'T': 'minecraft:tnt', 'H': HIE}, n=4)
forma('mina_electrica', ['P', 'X', 'B'], {'P': PLA, 'X': CIR, 'B': BOB}, n=2)
forma('mina_humo', ['P', 'C', 'H'], {'P': PLA, 'C': 'minecraft:campfire', 'H': HIE}, n=4)
# la munición a mano sale más cara que en la fábrica
forma('balas', ['I', 'G'], {'I': HI, 'G': POL}, 'equipment', 3)
forma('proyectil_mortero', ['IG', 'GI'], {'I': HI, 'G': POL}, 'equipment', 2)
forma('misil', [' A ', 'GXG'], {'A': ACE, 'G': POL, 'X': CIR}, 'equipment')
forma('mejora_dano', ['SCS', 'CMC', 'SCS'], {'S': LAT, 'C': f'{MOD}:chatarra_asedio', 'M': 'create:precision_mechanism'}, 'misc')

# ------------------------------------------------------------ logros
TIENE = 'tiene'
LOGROS = [
    # id, padre, icono, marco, título, descripción, qué hace falta (lista = todo eso; TIENE + lista = cualquiera; None = lo da el código)
    ('root', None, 'torreta_ametralladora', 'task', ('Voltaje: Defensa', 'Voltaje: Defense'),
     ('Fabrica tu primera defensa', 'Craft your first defense'), (TIENE, NORMALES + ['puerta_blindada'])),
    ('nucleo', 'root', 'nucleo_base', 'task', ('Venid a por mí', 'Come and Get Me'),
     ('Fabrica un núcleo de la base', 'Craft a base core'), ['nucleo_base']),
    ('primera_oleada', 'nucleo', 'chatarra_asedio', 'task', ('Aguanta la posición', 'Hold the Line'),
     ('Supera una oleada', 'Survive a wave'), None),
    ('coloso', 'primera_oleada', 'coloso_asedio_spawn_egg', 'goal', ('Cuanto más grande es...', 'The Bigger They Are...'),
     ('Derrota a un Coloso de asedio', 'Defeat a Siege Colossus'), 'coloso_asedio'),
    ('oleada_10', 'coloso', 'muro_blindado', 'challenge', ('Inexpugnable', 'Unbreakable'),
     ('Supera la oleada 10', 'Survive wave 10'), None),
    ('mejora_dano', 'primera_oleada', 'mejora_dano', 'task', ('Más potencia', 'More Power'),
     ('Fabrica una mejora de daño', 'Craft a damage upgrade'), ['mejora_dano']),
    ('fabrica', 'root', 'fabrica_municion', 'task', ('Economía de guerra', 'War Economy'),
     ('Fabrica una fábrica de munición', 'Craft an ammo factory'), ['fabrica_municion']),
    ('arsenal', 'fabrica', 'torreta_antiaerea', 'challenge', ('Arsenal completo', 'Full Arsenal'),
     ('Fabrica las cinco torretas', 'Craft all five turrets'), TORRETAS),
    ('muralla', 'root', 'muro_blindado', 'task', ('De aquí no pasas', 'You Shall Not Pass'),
     ('Fabrica muros blindados', 'Craft armored walls'), ['muro_blindado']),
    ('minas', 'root', 'mina_explosiva', 'task', ('Mira dónde pisas', 'Watch Your Step'),
     ('Fabrica los tres tipos de mina', 'Craft all three kinds of mine'), MINAS),
    ('radar', 'root', 'radar_base', 'task', ('Los veo venir', 'I See Them Coming'),
     ('Fabrica un radar de base', 'Craft a base radar'), ['radar_base']),
    ('mando', 'radar', 'centro_mando', 'goal', ('Mi general', 'Yes, General'),
     ('Fabrica un centro de mando', 'Craft a command center'), ['centro_mando']),
]


def con(objetos):
    v = propio(*objetos)
    return {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': v if len(v) > 1 else v[0]}]}}


for (lid, padre, icono, marco, titulo, desc, pide) in LOGROS:
    if pide is None:
        crit = {'hecho': {'trigger': 'minecraft:impossible'}}
    elif isinstance(pide, str):
        crit = {'muerto': {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': [
            {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'type': f'{MOD}:{pide}'}}]}}}
    elif isinstance(pide, tuple):
        crit = {TIENE: con(pide[1])}
    else:
        crit = {o: con([o]) for o in pide}
    d = {} if padre is None else {'parent': f'{MOD}:{padre}'}
    d['display'] = {'icon': {'id': f'{MOD}:{icono}'}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'},
                    'description': {'translate': f'advancements.{MOD}.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False}
    if padre is None:
        d['display']['background'] = f'{MOD}:textures/block/muro_blindado.png'
    d['criteria'] = crit
    d['requirements'] = [[c] for c in crit]
    escribir(f'{MOD}/advancement/{lid}.json', d)

# ------------------------------------------------------------ traducciones
NOMBRES = {
    f'itemGroup.{MOD}': ('Voltaje: Defensa', 'Voltaje: Defense'),
    'block.nucleo_base': ('Núcleo de la base', 'Base Core'),
    'block.radar_base': ('Radar de base', 'Base Radar'),
    'block.centro_mando': ('Centro de mando', 'Command Center'),
    'block.torreta_ametralladora': ('Torreta ametralladora', 'Machine Gun Turret'),
    'block.torreta_lanzallamas': ('Torreta lanzallamas', 'Flamethrower Turret'),
    'block.torreta_mortero': ('Torreta mortero', 'Mortar Turret'),
    'block.torreta_criogenica': ('Torreta criogénica', 'Cryo Turret'),
    'block.torreta_antiaerea': ('Torreta antiaérea', 'Anti-Air Turret'),
    'block.fabrica_municion': ('Fábrica de munición', 'Ammo Factory'),
    'block.muro_blindado': ('Muro blindado', 'Armored Wall'),
    'block.puerta_blindada': ('Puerta blindada', 'Armored Door'),
    'block.alambrada_electrica': ('Alambrada eléctrica', 'Electric Razor Wire'),
    'block.mina_explosiva': ('Mina explosiva', 'Explosive Mine'),
    'block.mina_humo': ('Mina de humo', 'Smoke Mine'),
    'block.mina_electrica': ('Mina eléctrica', 'Shock Mine'),
    'item.balas': ('Caja de balas', 'Bullet Box'),
    'item.proyectil_mortero': ('Proyectil de mortero', 'Mortar Shell'),
    'item.misil': ('Misil', 'Missile'),
    'item.chatarra_asedio': ('Chatarra de asedio', 'Siege Scrap'),
    'item.mejora_dano': ('Mejora de daño', 'Damage Upgrade'),
    'item.coloso_asedio_spawn_egg': ('Generar Coloso de asedio', 'Siege Colossus Spawn Egg'),
    'entity.coloso_asedio': ('Coloso de asedio', 'Siege Colossus'),
    'entity.proyectil_mortero': ('Proyectil de mortero', 'Mortar Shell'),
    'entity.misil': ('Misil', 'Missile'),
    'subtitles.ametralladora': ('Una ametralladora dispara', 'Machine gun fires'),
    'subtitles.criogenica': ('Rayo helado', 'Cryo beam'),
    'subtitles.lanzallamas': ('Un lanzallamas ruge', 'Flamethrower roars'),
    'subtitles.mortero': ('Un mortero dispara', 'Mortar fires'),
    'subtitles.misil': ('Un misil despega', 'Missile launches'),
    'subtitles.cuerno_oleada': ('Suena el cuerno de guerra', 'War horn blares'),
    'subtitles.nucleo_golpe': ('Golpean el núcleo', 'Core is hit'),
    'subtitles.calambre': ('Descarga eléctrica', 'Electric shock'),
    'subtitles.mina_humo': ('Humo a presión', 'Smoke hisses'),
    'death.attack.torreta': ('%1$s se acercó demasiado a una torreta', '%1$s got too close to a turret'),
    'death.attack.torreta.player': ('%1$s se acercó demasiado a una torreta mientras huía de %2$s',
                                    '%1$s got too close to a turret while trying to escape %2$s'),
}
NOMBRES = {(k.replace('.', f'.{MOD}.', 1) if k.split('.')[0] in ('block', 'item', 'entity', 'subtitles') else k): v for k, v in NOMBRES.items()}
for (lid, _, _, _, titulo, desc, _) in LOGROS:
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# Textos de Ponder: el español se lee del código; el inglés va aquí, en el mismo orden
INGLES = {
    'nucleo_base': ('Defending your base with the Core', [
        'The Base Core attracts waves of enemies. Place it in the middle of what you want to defend',
        'On its screen you choose whether they come on their own every night, or start one right away. A redstone pulse works too',
        'Enemies arrive from about 30 blocks away and go for it. Each wave is tougher, and every 5 waves a Colossus comes',
        'If they take all its health you lose and the next wave drops one level. The core itself never breaks',
        'With energy it heals itself. Defeat them all and it leaves the loot on top: steel, siege scrap, experience...']),
    'torreta_ametralladora': ('How turrets work', [
        'Turrets need energy and ammo. The machine gun uses bullets: right-click with them, or use a hopper or a tube',
        'It fires 5 times per second at the monsters it sees within 20 blocks',
        'On its screen you turn it on or off and choose who it shoots: only monsters, or strange players too',
        'All turrets take upgrades: damage, plus the speed, area (more range) and efficiency ones from Voltaje']),
    'torreta_lanzallamas': ('Burning everything with the Flamethrower Turret', [
        'The Flamethrower uses biofuel or gasoline from Voltaje. Gasoline burns more',
        'It burns everyone in front of it at once, but only reaches 8 blocks: place it at the entrances',
        'Fill it with a bucket or connect a Create pipe']),
    'torreta_mortero': ('Shelling from inside with the Mortar', [
        'The Mortar lobs shells through the air, over the walls. It does not need to see the enemy',
        'It reaches from 6 to 40 blocks and needs open sky above. Enemies under a roof are safe',
        'The explosion hurts every monster within 4 blocks, but breaks nothing and does not hurt you']),
    'torreta_criogenica': ('Slowing enemies with the Cryo Turret', [
        'The Cryo Turret freezes monsters: they move very slowly for 4 seconds',
        'It does little damage, but it keeps switching enemies to slow them all. Place it next to other turrets',
        'It uses no ammo, only energy: 150 FE per shot. It reaches 16 blocks']),
    'torreta_antiaerea': ('Clearing the sky with the Anti-Air Turret', [
        'The Anti-Air Turret launches missiles that chase flying things: phantoms, blazes, ghasts, vexes...',
        'It reaches 48 blocks. It does not shoot at what walks: the other turrets are for that']),
    'muro_blindado': ('Closing the base with the Armored Wall and Door', [
        'Explosions do not break the Armored Wall, they only crack it. So do the blows of the Colossus',
        'It takes three hits and falls on the fourth',
        'Repair it with an iron or steel ingot in your hand',
        'The Armored Door opens by hand or with redstone. Zombies cannot break it down, and neither can explosions']),
    'alambrada_electrica': ('Slowing and shocking with Electric Razor Wire', [
        'Razor Wire greatly slows the monsters that go through it',
        'With energy it also shocks them: 50 FE each time',
        'Touching wires pass energy along: one cable or battery at one end is enough']),
    'minas': ('Surprises on the floor: the three mines', [
        'Mines go off when a monster steps on them. You and your animals can walk over them safely',
        'The explosive one hurts all nearby monsters without breaking blocks. It is single use',
        'The shock one stuns them for 3 seconds and recharges itself with energy (2,000 FE)',
        'The smoke one leaves a cloud that slows them, weakens them and makes them glow so you can see them']),
    'radar_base': ('Seeing enemies coming with the Base Radar', [
        'The Base Radar shows on its screen the monsters in the open within 96 blocks',
        'If there is a Core nearby it also tells how long until night, which wave is next and how many are left',
        'It gives a stronger redstone signal the more enemies it sees: use it for sirens, doors or lights']),
    'centro_mando': ('Running every turret from the Command Center', [
        'The Command Center gathers on one screen all the turrets within 48 blocks',
        'You see how they are doing and turn them on, off or change who they shoot, one by one or all at once',
        'If any of them lacks energy or ammo, it gives a redstone signal to warn you']),
    'fabrica_municion': ('Endless ammo with the Ammo Factory', [
        'The Ammo Factory makes bullets, shells or missiles. Choose which with the arrows on its screen',
        'The same materials give many more than by hand. You can feed it iron and gunpowder with tubes or hoppers',
        'What it makes goes to the chest or tube next to it: with tubes you can reach every turret']),
}
java = open(os.path.join(JAVA, 'ponder', 'DefensaPonderScenes.java'), encoding='utf-8').read()
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"', cuerpo)
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = par

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

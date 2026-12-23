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
escribir(f'{MOD}/damage_type/perforante.json', {'message_id': 'perforante', 'scaling': 'never', 'exhaustion': 0.0})
etiqueta('minecraft/tags/damage_type/no_knockback.json', propio('torreta', 'perforante'))
etiqueta('minecraft/tags/damage_type/bypasses_armor.json', propio('perforante'))

# ------------------------------------------------------------ botín
TORRETAS = ['torreta_ametralladora', 'torreta_lanzallamas', 'torreta_mortero', 'torreta_criogenica', 'torreta_antiaerea']
NUEVAS = ['torreta_francotiradora', 'torreta_sonica', 'torreta_reparadora', 'torreta_tripulada', 'canon_pesado']
MINAS = ['mina_explosiva', 'mina_electrica', 'mina_humo']
MAQUINAS = ['nucleo_base', 'radar_base', 'centro_mando', 'fabrica_municion', 'hangar_dron', 'senuelo', 'poste_energia', 'pinchos_electricos', 'base_canon'] + TORRETAS + NUEVAS
NORMALES = MAQUINAS + ['muro_blindado', 'alambrada_electrica', 'porton_blindado'] + MINAS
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

escribir(f'{MOD}/loot_table/entities/dirigible.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:chatarra_asedio', 'functions': cantidad(12, 20)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:mejora_dano', 'functions': cantidad(1, 2)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:obus', 'functions': cantidad(4, 8)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:lingote_acero', 'functions': cantidad(8, 14)}]}]})
escribir(f'{MOD}/loot_table/entities/taladrador.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:iron_ingot', 'functions': cantidad(0, 2)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:chatarra_asedio', 'functions': cantidad(0, 1)}]}]})
escribir(f'{MOD}/loot_table/entities/escudero.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:lingote_acero', 'functions': cantidad(0, 2)}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:circuito', 'functions': cantidad(0, 1)}]}]})

# ------------------------------------------------------------ etiquetas
etiqueta('minecraft/tags/block/mineable/pickaxe.json', propio(*NORMALES, 'puerta_blindada'))
etiqueta('minecraft/tags/block/needs_iron_tool.json', propio('muro_blindado', 'puerta_blindada', 'nucleo_base', 'porton_blindado', *TORRETAS, *NUEVAS))
etiqueta('minecraft/tags/block/doors.json', propio('puerta_blindada'))
etiqueta('minecraft/tags/item/doors.json', propio('puerta_blindada'))
# así el matadero de Voltaje y otros mods lo tratan como un jefe
etiqueta('c/tags/entity_type/bosses.json', propio('coloso_asedio', 'dirigible'))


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

# 0.2.0
forma('torreta_francotiradora', ['SSA', 'EXE', 'ABA'], {'S': 'minecraft:spyglass', 'E': 'create:precision_mechanism', 'X': CIR, 'A': ACE, 'B': BOB})
forma('torreta_sonica', ['ANA', 'NXN', 'ABA'], {'N': 'minecraft:note_block', 'X': CIR, 'A': ACE, 'B': BOB})
forma('torreta_reparadora', [' G ', 'LXL', 'ABA'], {'G': 'minecraft:golden_apple', 'L': 'create:brass_hand', 'X': CIR, 'A': ACE, 'B': BOB})
forma('torreta_tripulada', ['T T', 'EXE', 'ABA'], {'T': f'{MOD}:torreta_ametralladora', 'E': 'create:cogwheel', 'X': 'minecraft:saddle', 'A': ACE, 'B': BOB})
forma('base_canon', ['HHH', 'ACA', 'AAA'], {'H': HIE, 'C': CAB, 'A': ACE}, n=3)
forma('canon_pesado', ['MMM', 'PTP', 'SXS'], {'M': 'voltaje:bloque_acero', 'P': 'create:precision_mechanism', 'T': f'{MOD}:torreta_mortero',
                                              'S': f'{MOD}:chatarra_asedio', 'X': CIR})
forma('mando_orbital', [' N ', 'XTX', 'SBS'], {'N': 'voltaje:antena', 'X': CIR, 'T': 'voltaje:tableta', 'S': f'{MOD}:chatarra_asedio',
                                               'B': 'voltaje:bateria_portatil'}, 'equipment')
forma('poste_energia', ['AGA', 'AVA', 'AXA'], {'G': 'minecraft:amethyst_shard', 'V': 'voltaje:valla_electrica', 'X': CIR, 'A': ACE}, n=2)
forma('porton_blindado', ['HAH', 'HEH', 'HAH'], {'H': HIE, 'A': ACE, 'E': 'create:cogwheel'}, n=6)
forma('pinchos_electricos', ['SSS', 'HCH', 'HPH'], {'S': 'minecraft:pointed_dripstone', 'H': HIE, 'C': CAB, 'P': 'minecraft:piston'}, n=3)
forma('hangar_dron', ['HDH', 'XCX', 'ABA'], {'H': HIE, 'D': 'voltaje:dron', 'X': CIR, 'C': 'voltaje:torreta_laser', 'A': ACE, 'B': BAT})
forma('senuelo', [' G ', 'LXL', 'ABA'], {'G': 'minecraft:armor_stand', 'L': 'minecraft:amethyst_shard', 'X': CIR, 'A': ACE, 'B': BOB})
forma('bala_perforante', ['A', 'G', 'L'], {'A': ACE, 'G': POL, 'L': LAT}, 'equipment', 2)
forma('obus', [' A ', 'GGG', ' L '], {'A': ACE, 'G': POL, 'L': LAT}, 'equipment')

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
    # 0.2.0
    ('dirigible', 'coloso', 'dirigible_spawn_egg', 'challenge', ('Se acabó el vuelo', 'Flight Cancelled'),
     ('Derriba un Dirigible de guerra', 'Shoot down a War Airship'), None),
    ('francotiradora', 'fabrica', 'torreta_francotiradora', 'task', ('Un disparo, una baja', 'One Shot, One Kill'),
     ('Fabrica una torreta francotiradora', 'Craft a sniper turret'), ['torreta_francotiradora']),
    ('tripulada', 'root', 'torreta_tripulada', 'task', ('Ya lo hago yo', "I'll Do It Myself"),
     ('Fabrica una torreta tripulada', 'Craft a manned turret'), ['torreta_tripulada']),
    ('canon_pesado', 'mejora_dano', 'canon_pesado', 'goal', ('Pegando fuerte', 'Big Bang'),
     ('Fabrica el cañón pesado y sus nueve bases', 'Craft the heavy cannon and its base blocks'), ['canon_pesado', 'base_canon']),
    ('orbital', 'canon_pesado', 'mando_orbital', 'challenge', ('Desde el cielo', 'From Above'),
     ('Dispara un rayo orbital', 'Fire an orbital strike'), None),
    ('porton', 'muralla', 'porton_blindado', 'task', ('¡Abrid las puertas!', 'Open the Gates!'),
     ('Abre un portón blindado de 3x3 o más', 'Open an armored gate of 3x3 or more'), None),
    ('muro_energia', 'muralla', 'poste_energia', 'task', ('Campo de fuerza', 'Force Field'),
     ('Fabrica postes de energía', 'Craft energy posts'), ['poste_energia']),
    ('dron_centinela', 'mando', 'hangar_dron', 'goal', ('El ojo que todo lo ve', 'Eye in the Sky'),
     ('Fabrica el hangar del dron centinela', 'Craft the sentry drone hangar'), ['hangar_dron']),
    ('senuelo', 'minas', 'senuelo', 'task', ('Por aquí, tontos', 'Over Here, Fools'),
     ('Fabrica un señuelo', 'Craft a decoy'), ['senuelo']),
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
    'block.torreta_francotiradora': ('Torreta francotiradora', 'Sniper Turret'),
    'block.torreta_sonica': ('Torreta sónica', 'Sonic Turret'),
    'block.torreta_reparadora': ('Torreta reparadora', 'Repair Turret'),
    'block.torreta_tripulada': ('Torreta tripulada', 'Manned Turret'),
    'block.canon_pesado': ('Cañón pesado', 'Heavy Cannon'),
    'block.base_canon': ('Base del cañón pesado', 'Heavy Cannon Base'),
    'block.poste_energia': ('Poste de energía', 'Energy Post'),
    'block.campo_energia': ('Campo de energía', 'Energy Field'),
    'block.porton_blindado': ('Portón blindado', 'Armored Gate'),
    'block.pinchos_electricos': ('Pinchos eléctricos', 'Electric Spikes'),
    'block.hangar_dron': ('Hangar del dron centinela', 'Sentry Drone Hangar'),
    'block.senuelo': ('Señuelo', 'Decoy'),
    'item.bala_perforante': ('Balas perforantes', 'Piercing Rounds'),
    'item.obus': ('Obús', 'Heavy Shell'),
    'item.mando_orbital': ('Mando orbital', 'Orbital Remote'),
    'item.taladrador_spawn_egg': ('Generar Taladrador', 'Driller Spawn Egg'),
    'item.escudero_spawn_egg': ('Generar Escudero', 'Shieldbearer Spawn Egg'),
    'item.dirigible_spawn_egg': ('Generar Dirigible de guerra', 'War Airship Spawn Egg'),
    'entity.taladrador': ('Taladrador', 'Driller'),
    'entity.escudero': ('Escudero', 'Shieldbearer'),
    'entity.dirigible': ('Dirigible de guerra', 'War Airship'),
    'entity.dron_centinela': ('Dron centinela', 'Sentry Drone'),
    'entity.asiento_torreta': ('Torreta tripulada', 'Manned Turret'),
    'entity.rayo_orbital': ('Rayo orbital', 'Orbital Beam'),
    'entity.obus': ('Obús', 'Heavy Shell'),
    'entity.bomba_dirigible': ('Bomba del Dirigible', 'Airship Bomb'),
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
    'subtitles.francotiradora': ('Una francotiradora dispara', 'Sniper fires'),
    'subtitles.sonica': ('Onda sónica', 'Sonic wave'),
    'subtitles.reparadora': ('Una reparadora trabaja', 'Repair beam hums'),
    'subtitles.tripulada': ('Una torreta tripulada dispara', 'Manned turret fires'),
    'subtitles.canon_pesado': ('Un cañón pesado retumba', 'Heavy cannon booms'),
    'subtitles.rayo_orbital': ('Cae un rayo orbital', 'Orbital beam strikes'),
    'subtitles.orbital_carga': ('Un satélite apunta', 'Satellite takes aim'),
    'subtitles.campo_energia': ('Campo de energía', 'Energy field hums'),
    'subtitles.porton': ('Un portón se mueve', 'Armored gate moves'),
    'subtitles.pinchos': ('Saltan los pinchos', 'Spikes pop out'),
    'subtitles.dron_laser': ('Un dron dispara', 'Drone zaps'),
    'subtitles.taladro': ('Un taladro muerde la pared', 'Drill grinds'),
    'subtitles.burbuja': ('Un golpe rebota en la burbuja', 'Shot bounces off a bubble'),
    'subtitles.bomba_cae': ('Cae una bomba', 'Bomb falls'),
    'subtitles.dirigible': ('Suena la sirena de un Dirigible', 'Airship horn'),
    'death.attack.perforante': ('A %1$s le acertaron desde muy lejos', '%1$s was shot from very far away'),
    'death.attack.perforante.player': ('A %1$s le acertaron desde muy lejos mientras huía de %2$s',
                                       '%1$s was shot from very far away while trying to escape %2$s'),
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
        'Enemies arrive from about 30 blocks away and go for it. Each wave is tougher, and every 5 waves a boss comes',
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
    'torreta_francotiradora': ('Hitting from far away with the Sniper Turret', [
        'The Sniper uses piercing rounds and reaches 80 blocks. Place it at the highest point of your base',
        'It does huge damage and goes through armor, but it only fires every 5 seconds',
        'It always picks the enemy with the most health: perfect against bosses and Shieldbearers']),
    'torreta_sonica': ('Pushing enemies with the Sonic Turret', [
        'The Sonic Turret fires a wave that pushes back every enemy in front of it',
        'It does little damage and uses no ammo, only energy: 400 FE per wave. It reaches 10 blocks',
        'Use it to throw them into a pit, or back onto the spikes and mines again and again']),
    'torreta_reparadora': ('Walls always whole with the Repair Turret', [
        'The Repair Turret does not attack: it looks for cracked armored walls within 12 blocks and fixes them',
        'It also heals you, your team, your pets and iron golems: one heart per second',
        'On its screen you choose whether it does both things or just one. It uses 500 FE each time']),
    'torreta_tripulada': ('Shooting yourself with the Manned Turret', [
        'Right-click to sit down. You aim by looking and fire by holding left click',
        'It uses bullet boxes and energy. If it runs out, it takes the ones in your inventory',
        'Sneak to get off. Sneak and right-click to open its screen and load it']),
    'canon_pesado': ('Building the Heavy Cannon', [
        'The Heavy Cannon needs a 3x3 platform of cannon bases',
        'Place the cannon on the middle base and they all join into a single machine',
        'Energy and shells can go in through any of the nine bases',
        'It fires every 6 seconds up to 64 blocks away and prefers bosses. The explosion breaks nothing',
        'It cannot hit what is closer than 7 blocks: protect it with other turrets']),
    'mando_orbital': ('Shooting from space with the Orbital Remote', [
        'First launch a satellite with the rocket from Voltaje, and charge the remote: each shot uses 250,000 FE',
        'Right-click while looking at the spot, up to 160 blocks away. You have three seconds to get clear',
        'The beam lasts five seconds, chases enemies and opens a crater. It does nothing to players, and armored blocks hold',
        'Sneak and right-click to switch the remote to a beam that breaks no blocks']),
    'poste_energia': ('Closing the way with the Energy Wall', [
        'Place two energy posts facing each other, 10 blocks apart or less',
        'With energy a field appears between them. Stack more posts to make it taller',
        'Enemies and their arrows cannot pass, and get shocked if they touch it. You and your turrets can',
        'A redstone signal on a post turns it off. The Colossus cannot break it, but its blows drain energy']),
    'porton_blindado': ('A big entrance with the Armored Gate', [
        'Place armored gates in a rectangle: 2 to 5 blocks tall and up to 5 wide',
        'Right-click or give it a redstone signal and it all goes up. The top row does not move: the rest is stored there',
        'When it comes down it pushes aside anyone below, and also hurts monsters. Explosions do not break it']),
    'pinchos_electricos': ('A floor with a surprise: Electric Spikes', [
        'Electric Spikes are a floor block. With energy, they pop out when a monster steps on them',
        'They hurt quite a lot and leave it almost stopped. They use 150 FE each time',
        'Touching ones share energy. You and your animals can walk on them safely']),
    'hangar_dron': ('Air watch with the Sentry Drone', [
        'Give the Hangar energy and it brings out its Sentry Drone by itself',
        'It circles around and attacks the enemies it sees with its laser, flying ones too',
        'When its battery is low it goes back to recharge. Right-click the hangar to call it home']),
    'senuelo': ('Fooling enemies with the Decoy', [
        'The Decoy projects a person made of light. Enemies within 24 blocks go for it instead of you',
        'It does not break, but each hit drains energy. When it runs out, it turns off',
        'Surround it with mines, spikes and turrets. Bosses are not fooled']),
    'enemigos': ('The special enemies in the waves', [
        'The Driller comes from wave 7. It goes in a straight line and drills through everything, walls included',
        'The Shieldbearer, from wave 9, stops shots with its bubble. The Sniper goes through it',
        'Every 5 waves a boss comes: first a Colossus, then the War Airship, which bombs from the air']),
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

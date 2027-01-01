"""Datos de Voltaje: Héroe: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
HeroePonderScenes.java para que sean iguales).   python3 herramientas/datos_heroe.py
"""
import json
import os
import re

MOD = 'voltaje_heroe'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'heroe', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'heroe')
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
PLA, ARC, INE = 'placa_blindada', 'nucleo_arco', 'nucleo_inestable'
forma('placa_blindada', ['AAA', 'AOA', 'AAA'], {'A': ACE, 'O': 'minecraft:gold_ingot'}, 'misc', n=4)
forma('nucleo_arco', ['CGC', 'BDB', 'CXC'], {'C': 'minecraft:copper_ingot', 'G': 'minecraft:glowstone', 'B': BOB, 'D': 'minecraft:diamond', 'X': CIR})
forma('plataforma_montaje', ['MXM', 'AGA', 'AAA'], {'M': MOT, 'X': CIR, 'A': ACE, 'G': 'minecraft:redstone_block'}, 'redstone')
forma('vitrina_traje', ['ALA', 'G G', 'AAA'], {'A': ACE, 'L': 'minecraft:redstone_lamp', 'G': 'minecraft:glass'}, 'building')
forma('central_emergencias', ['TPT', 'XNX', 'AAA'], {'T': 'minecraft:redstone_torch', 'P': 'minecraft:glass_pane', 'X': CIR, 'N': 'minecraft:note_block', 'A': ACE}, 'redstone')
forma('estatua_heroe', ['CPC', 'QQQ', 'QQQ'], {'C': 'minecraft:copper_ingot', 'P': PLA, 'Q': 'minecraft:quartz_block'}, 'building')
forma('brazalete', ['AEA', 'X X', 'AOA'], {'A': ACE, 'E': 'minecraft:ender_pearl', 'X': CIR, 'O': 'minecraft:gold_ingot'}, 'equipment')
forma('traje_chatarra', ['IXI', 'CMC', 'I I'], {'I': 'minecraft:iron_ingot', 'X': CIR, 'C': 'minecraft:copper_ingot', 'M': MOT}, 'equipment')
forma('traje_clasico', ['PXP', 'PNP', 'MPM'], {'P': PLA, 'X': CIR, 'N': ARC, 'M': MOT}, 'equipment')
forma('traje_sombra', ['PEP', 'PNP', 'MPM'], {'P': PLA, 'E': 'minecraft:ender_eye', 'N': ARC, 'M': MOT}, 'equipment')
forma('traje_coloso', ['PUP', 'UNU', 'MPM'], {'P': PLA, 'U': INE, 'N': ARC, 'M': MOT}, 'equipment')
for _n, _q in (('misiles', 'minecraft:tnt'), ('unirrayo', ARC), ('escudo', 'minecraft:shield'), ('turbo', 'minecraft:blaze_rod'), ('centinela', 'minecraft:ender_eye'), ('reparacion', 'minecraft:anvil')):
    forma('modulo_' + _n, ['OXO', 'AQA', 'OAO'], {'O': 'minecraft:gold_nugget', 'X': CIR, 'A': ACE, 'Q': _q})

# ------------------------------------------------------------ etiquetas
BLOQUES = ['plataforma_montaje', 'vitrina_traje', 'central_emergencias', 'estatua_heroe']
TRAJES = ['traje_chatarra', 'traje_clasico', 'traje_sombra', 'traje_coloso']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in BLOQUES])
etiqueta('voltaje/tags/item/no_replicable.json', *[P(t) for t in TRAJES], P(INE))
etiqueta('minecraft/tags/entity_type/can_breathe_under_water.json', P('centinela'), P('villano'))
etiqueta('minecraft/tags/entity_type/fall_damage_immune.json', P('centinela'), P('villano'))
etiqueta('c/tags/entity_type/bosses.json', P('meteorito'))

# ------------------------------------------------------------ botín
for b in BLOQUES:
    cond = [{'condition': 'minecraft:survives_explosion'}]
    if b == 'vitrina_traje':
        cond.append({'condition': 'minecraft:block_state_property', 'block': P(b), 'properties': {'half': 'lower'}})
    escribir(f'{MOD}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{b}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': cond}]})

# ------------------------------------------------------------ logros
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'nucleo_arco', 'task', ('Voltaje: Héroe', 'Voltaje: Hero'), ('Todo gran traje empieza en un taller', 'Every great suit starts in a workshop'), {'trigger': 'minecraft:tick'}),
    ('plataforma', 'root', 'plataforma_montaje', 'task', ('El garaje', 'The Garage'), ('Que la Plataforma de montaje te ponga un traje', 'Have the Assembly Platform put a suit on you'), JUEGO),
    ('heroe', 'plataforma', 'brazalete', 'task', ('Cada pieza en su sitio', 'Piece by Piece'), ('Ponte tu primer traje', 'Put on your first suit'), JUEGO),
    ('traje_chatarra', 'heroe', 'traje_chatarra', 'task', ('Mark I', 'Mark I'), ('Vístete con el Traje de chatarra', 'Wear the Scrap Suit'), JUEGO),
    ('traje_clasico', 'traje_chatarra', 'traje_clasico', 'goal', ('Visto y no visto', 'In a Flash'), ('Vístete con el Traje Relámpago', 'Wear the Lightning Suit'), JUEGO),
    ('traje_sombra', 'traje_clasico', 'traje_sombra', 'goal', ('Nadie me ha visto', 'Nobody Saw Me'), ('Vístete con el Traje Sombra', 'Wear the Shadow Suit'), JUEGO),
    ('traje_coloso', 'traje_clasico', 'traje_coloso', 'challenge', ('Talla XXL', 'Size XXL'), ('Vístete con el Traje Coloso', 'Wear the Colossus Suit'), JUEGO),
    ('llamada', 'heroe', 'brazalete', 'goal', ('Ven aquí, guapo', 'Come to Me'), ('Llama al traje y póntelo sin estar en la plataforma', 'Call the suit and wear it away from the platform'), JUEGO),
    ('pintado', 'plataforma', 'minecraft:red_dye', 'task', ('Con mis colores', 'In My Colors'), ('Pinta un traje a tu gusto', 'Paint a suit your way'), JUEGO),
    ('modulos', 'plataforma', 'modulo_escudo', 'goal', ('No cabe ni uno más', 'Fully Loaded'), ('Llena de módulos un traje de cuatro huecos', 'Fill a four-slot suit with modules'), JUEGO),
    ('a_tope', 'traje_clasico', 'nucleo_arco', 'task', ('Háblale a mi mano', 'Talk to the Hand'), ('Dispara un rayo cargado a tope', 'Fire a fully charged beam'), JUEGO),
    ('rayo', 'heroe', 'minecraft:lightning_rod', 'goal', ('Gracias por la carga', 'Thanks for the Charge'), ('Que te caiga un rayo con el traje puesto', 'Get struck by lightning while wearing the suit'), JUEGO),
    ('unirrayo', 'modulos', 'modulo_unirrayo', 'goal', ('Lo que sale del corazón', 'From the Heart'), ('Dispara el Unirrayo del pecho', 'Fire the chest Unibeam'), JUEGO),
    ('misiles', 'modulos', 'modulo_misiles', 'goal', ('Uno para cada uno', 'One for Each of You'), ('Lanza los Micromisiles con cuatro monstruos o más delante', 'Launch the Micro Missiles with four or more monsters in front of you'), JUEGO),
    ('centinela', 'modulos', 'modulo_centinela', 'goal', ('Tú solo puedes', 'You Got This'), ('Sal del traje y déjalo luchando', 'Step out and let the suit fight'), JUEGO),
    ('aterrizaje', 'heroe', 'minecraft:cracked_stone_bricks', 'goal', ('Aterrizaje de héroe', 'Hero Landing'), ('Cae desde muy alto y aterriza con el puño. Malo para las rodillas', 'Land fist-first from way up high. Hard on the knees'), JUEGO),
    ('sonido', 'heroe', 'modulo_turbo', 'challenge', ('¡BOOM!', 'BOOM!'), ('Rompe la barrera del sonido', 'Break the sound barrier'), JUEGO),
    ('roto', 'heroe', 'placa_blindada', 'task', ('Tenía seguro, ¿no?', 'It Was Insured, Right?'), ('Quédate sin chapa en plena faena', 'Run out of plating mid-fight'), JUEGO),
    ('emergencia', 'root', 'central_emergencias', 'task', ('Alguien tenía que hacerlo', 'Someone Had to Do It'), ('Resuelve tu primera emergencia', 'Resolve your first emergency'), JUEGO),
    ('meteorito', 'emergencia', 'minecraft:magma_block', 'goal', ('Lluvia de grava', 'Gravel Shower'), ('Destruye un meteorito antes de que caiga', 'Destroy a meteor before it lands'), JUEGO),
    ('avion', 'emergencia', 'minecraft:feather', 'goal', ('Abróchense los cinturones', 'Fasten Your Seatbelts'), ('Sujeta un avión y déjalo en el suelo de una pieza', 'Catch a plane and set it down in one piece'), JUEGO),
    ('atraco', 'emergencia', 'minecraft:gold_block', 'goal', ('Manos arriba', 'Hands Up'), ('Para un atraco', 'Stop a robbery'), JUEGO),
    ('fama_vecino', 'emergencia', 'minecraft:emerald', 'task', ('Vecino ejemplar', 'Model Neighbor'), ('Consigue 25 de fama', 'Reach 25 fame'), JUEGO),
    ('fama_heroe', 'fama_vecino', 'estatua_heroe', 'goal', ('Me han hecho una estatua', 'They Built Me a Statue'), ('Consigue 60 de fama', 'Reach 60 fame'), JUEGO),
    ('fama_leyenda', 'fama_heroe', 'minecraft:emerald_block', 'goal', ('Leyenda viva', 'Living Legend'), ('Consigue 140 de fama', 'Reach 140 fame'), JUEGO),
    ('fama_super', 'fama_leyenda', 'minecraft:nether_star', 'challenge', ('No todos llevan capa', 'Not All Wear Capes'), ('Consigue 300 de fama', 'Reach 300 fame'), JUEGO),
    ('doctor', 'fama_vecino', 'nucleo_inestable', 'challenge', ('Se te han cruzado los cables', 'Crossed Wires'), ('Vence al Doctor Cortocircuito', 'Defeat Doctor Short Circuit'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/he_rojop.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'pieza': ('Encaja una pieza', 'Suit piece clicks in'), 'maleta': ('Se despliega una maleta', 'Suitcase unfolds'), 'listo': ('Se enciende un reactor', 'Reactor powers up'), 'quitar': ('Un traje se desmonta', 'Suit comes off'), 'llamada': ('El brazalete llama al traje', 'Bracelet calls the suit'),
       'propulsor': ('Propulsores', 'Thrusters hum'), 'despegue': ('Un traje despega', 'Suit takes off'), 'boom': ('Un estampido sónico', 'Sonic boom'), 'aterrizaje': ('Aterrizaje de héroe', 'Hero landing'), 'carga': ('Se carga un rayo', 'Beam charges'), 'rayo': ('Un rayo', 'Beam fires'), 'rayo_fuerte': ('Un rayo cargado', 'Charged beam fires'),
       'llama': ('Un lanzallamas', 'Flamethrower roars'), 'unirrayo_carga': ('Se carga el Unirrayo', 'Unibeam charges'), 'unirrayo': ('¡Unirrayo!', 'Unibeam!'), 'misil': ('Sale un micromisil', 'Micro missile launches'), 'estalla': ('Una explosión', 'Explosion'), 'golpe': ('Un puñetazo de metal', 'Metal punch lands'), 'escudo': ('Un escudo de energía', 'Energy shield hums'),
       'aviso': ('El casco avisa', 'Helmet beeps'), 'visera': ('Una visera', 'Visor snaps'), 'roto': ('Un traje se rompe', 'Suit breaks down'), 'brazo': ('Se mueve un brazo robótico', 'Robot arm whirs'), 'alarma': ('Suena la alarma', 'Alarm blares'), 'meteorito': ('Cae un meteorito', 'Meteor roars'), 'avion': ('Un avión en apuros', 'Plane in trouble'),
       'villano': ('Alguien se ríe a carcajadas', 'Someone cackles'), 'fama': ('La gente te aclama', 'The crowd cheers')}
for k, v in {
    f'itemGroup.{MOD}': ('Voltaje: Héroe', 'Voltaje: Hero'), f'key.categories.{MOD}': ('Voltaje: Héroe', 'Voltaje: Hero'),
    f'key.{MOD}.llamar': ('Llamar al traje o quitárselo', 'Call or take off the suit'), f'key.{MOD}.unirrayo': ('Unirrayo (mantener)', 'Unibeam (hold)'), f'key.{MOD}.misiles': ('Micromisiles', 'Micro missiles'), f'key.{MOD}.centinela': ('Modo centinela', 'Sentry mode'), f'key.{MOD}.visor': ('Abrir o cerrar la visera', 'Open or close the visor'),
    'block.plataforma_montaje': ('Plataforma de montaje', 'Assembly Platform'), 'block.vitrina_traje': ('Vitrina de traje', 'Suit Display Case'), 'block.central_emergencias': ('Central de emergencias', 'Emergency Center'), 'block.estatua_heroe': ('Estatua de héroe', 'Hero Statue'),
    'item.traje_chatarra': ('Traje de chatarra', 'Scrap Suit'), 'item.traje_clasico': ('Traje Relámpago', 'Lightning Suit'), 'item.traje_sombra': ('Traje Sombra', 'Shadow Suit'), 'item.traje_coloso': ('Traje Coloso', 'Colossus Suit'), 'item.brazalete': ('Brazalete de llamada', 'Summoning Bracelet'),
    'item.modulo_misiles': ('Módulo de micromisiles', 'Micro Missile Module'), 'item.modulo_unirrayo': ('Módulo de unirrayo', 'Unibeam Module'), 'item.modulo_escudo': ('Módulo de escudo', 'Shield Module'), 'item.modulo_turbo': ('Módulo turbo', 'Turbo Module'), 'item.modulo_centinela': ('Módulo centinela', 'Sentry Module'), 'item.modulo_reparacion': ('Módulo de nanorreparación', 'Nano Repair Module'),
    'item.nucleo_arco': ('Núcleo de arco', 'Arc Core'), 'item.placa_blindada': ('Placa blindada', 'Armor Plate'), 'item.nucleo_inestable': ('Núcleo inestable', 'Unstable Core'),
    'entity.misil': ('Micromisil', 'Micro Missile'), 'entity.centinela': ('Centinela', 'Sentry'), 'entity.villano': ('Ladrón con traje', 'Suited Robber'), 'entity.meteorito': ('Meteorito', 'Meteor'), 'entity.avion': ('Avión en apuros', 'Plane in Trouble'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity', 'effect') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'plataforma': ('The Assembly Platform', [
        'Keep up to four suits here. The platform charges them with the power its cable brings',
        'If the plating is damaged, add steel ingots and the arms weld it',
        'Its screen opens with an empty hand: paint the suit, fit modules and press Ponérmelo to wear it',
        'The arms put the pieces on you one by one. To take it off, step on it and press the call key (Y)',
        'With the Bracelet on you, that same key calls it from afar: the pieces come flying']),
    'traje': ('Flying and shooting', [
        'The suit does not use your armor slots: its plating takes the hits until it runs out',
        'Press the space bar twice to take off. Hovering uses little power',
        'Sprint forward and it leans over and flies at full speed wherever you look',
        'With an empty hand, right-click fires a beam. Hold it to charge: fully charged, it also explodes',
        'Falls do no harm: come from high up and you land on one knee, knocking down nearby monsters']),
    'modulos': ('The suit modules', [
        'Modules are fitted on the platform screen. The Scrap Suit holds only one; the Lightning and the Colossus, four',
        'Unibeam (hold U): charges for a second and fires a beam from the chest that pierces everyone',
        'Micro missiles (I): six come out of the shoulders, each one after a monster in front of you',
        'Sentry (O): you step out and the suit fights alone. Right-click to get back in',
        'Shield, turbo and nano repair work by themselves: sneak, fly fast or wait']),
    'emergencias': ('The Emergency Center', [
        'Give it power and switch it on from its screen. While it is off, nothing happens',
        'Now and then the siren sounds: meteors, planes in trouble or robberies, always more than 50 blocks away',
        'With the suit on, the helmet marks the place and the time left',
        'Each one you solve gives you fame, and fame brings gifts: even a statue',
        'With 40 fame you can challenge Doctor Short Circuit. He drops Unstable Cores, needed for the Colossus']),
}
ruta = os.path.join(JAVA, 'ponder', 'HeroePonderScenes.java')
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

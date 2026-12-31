"""Datos de Voltaje: Planeta: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
PlanetaPonderScenes.java para que sean iguales).   python3 herramientas/datos_planeta.py
"""
import json
import os
import re

MOD = 'voltaje_planeta'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'planeta', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'planeta')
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
I = lambda v: {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': R(nombre), 'count': n}})


CIR, BOB, ACE = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero'
COLORES = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
etiqueta(f'{MOD}/tags/item/hormigon.json', *[f'minecraft:{c}_concrete' for c in COLORES])
forma('estacion_alertas', ['YVL', 'AXA', 'ABA'], {'Y': 'minecraft:lightning_rod', 'V': 'minecraft:spyglass', 'L': 'minecraft:redstone_lamp', 'A': ACE, 'X': CIR, 'B': BOB}, 'redstone')
forma('sismografo', ['ANA', 'PPP', 'AXA'], {'N': 'minecraft:iron_nugget', 'P': 'minecraft:paper', 'A': ACE, 'X': CIR}, 'redstone')
forma('hormigon_armado', ['CBC', 'BCB', 'CBC'], {'C': f'#{MOD}:hormigon', 'B': 'minecraft:iron_bars'}, 'building', n=8)
forma('escaleras_hormigon_armado', ['H  ', 'HH ', 'HHH'], {'H': 'hormigon_armado'}, 'building', n=4)
forma('losa_hormigon_armado', ['HHH'], {'H': 'hormigon_armado'}, 'building', n=6)
for q, n in (('escaleras_hormigon_armado', 1), ('losa_hormigon_armado', 2)):
    receta(q + '_cortapiedras', {'type': 'minecraft:stonecutting', 'ingredient': I('hormigon_armado'), 'result': {'id': P(q), 'count': n}})
forma('sonda_tornados', ['RCR', 'AXA', 'ABA'], {'R': 'minecraft:redstone', 'C': 'minecraft:compass', 'X': CIR, 'A': ACE, 'B': 'minecraft:barrel'}, 'equipment')
forma('estabilizador', ['CDC', 'BNB', 'AXA'], {'C': 'cristal_sismico', 'D': 'minecraft:diamond', 'B': BOB, 'N': 'minecraft:compass', 'A': ACE, 'X': CIR}, 'redstone')
forma('generador_desastres', ['CTC', 'BDB', 'AXA'], {'C': 'cristal_sismico', 'T': 'datos_tormenta', 'B': BOB, 'D': 'minecraft:diamond_block', 'A': ACE, 'X': CIR}, 'redstone')
forma('tornado_embotellado', ['FGF', 'GTG', 'FGF'], {'F': 'minecraft:feather', 'G': 'minecraft:glass_bottle', 'T': 'datos_tormenta'}, 'equipment', n=4)

# ------------------------------------------------------------ etiquetas
MAQUINAS = ['estacion_alertas', 'sismografo', 'estabilizador', 'generador_desastres']
HORMIGON = ['hormigon_armado', 'escaleras_hormigon_armado', 'losa_hormigon_armado']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in MAQUINAS + HORMIGON + ['cumulo_sismico']])
etiqueta('minecraft/tags/block/mineable/axe.json', P('caja_naufragio'))
for t in ('block', 'item'):
    etiqueta(f'minecraft/tags/{t}/stairs.json', P('escaleras_hormigon_armado'))
    etiqueta(f'minecraft/tags/{t}/slabs.json', P('losa_hormigon_armado'))
# lo que ningún desastre rompe: el hormigón armado, y lo blindado de Voltaje: Defensa si está instalado
BLINDADO = ['muro_blindado', 'cristal_blindado', 'puerta_blindada', 'trampilla_blindada', 'porton_blindado', 'rejilla_blindada', 'casco_bunker', 'puerta_bunker', 'carcasa_silo', 'compuerta_silo', 'estacion_blindada', 'campo_energia', 'aspillera',
            'puente_levadizo', 'hoja_puente']
etiqueta(f'{MOD}/tags/block/resiste_desastres.json', *[P(b) for b in HORMIGON], 'minecraft:obsidian', 'minecraft:crying_obsidian', 'minecraft:reinforced_deepslate', 'minecraft:end_portal_frame',
         *[{'id': f'voltaje_defensa:{b}', 'required': False} for b in BLINDADO])
etiqueta('voltaje/tags/item/no_replicable.json', P('cristal_sismico'), P('datos_tormenta'), P('tornado_embotellado'))
escribir(f'{MOD}/damage_type/escombros.json', {'message_id': f'{MOD}.escombros', 'scaling': 'never', 'exhaustion': 0.1})

# ------------------------------------------------------------ botín
vive = [{'condition': 'minecraft:survives_explosion'}]


def suelta(n):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(n)}], 'conditions': vive}]})


for b in MAQUINAS + HORMIGON[:2]:
    suelta(b)
n_ = lambda lo, hi: {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}
escribir(f'{MOD}/loot_table/blocks/losa_hormigon_armado.json', {'type': 'minecraft:block', 'random_sequence': P('blocks/losa_hormigon_armado'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P('losa_hormigon_armado'), 'functions': [
    {'function': 'minecraft:set_count', 'count': 2, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': P('losa_hormigon_armado'), 'properties': {'type': 'double'}}]}, {'function': 'minecraft:explosion_decay'}]}]}]})
SEDA = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}
escribir(f'{MOD}/loot_table/blocks/cumulo_sismico.json', {'type': 'minecraft:block', 'random_sequence': P('blocks/cumulo_sismico'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    {'type': 'minecraft:item', 'name': P('cumulo_sismico'), 'conditions': [SEDA]},
    {'type': 'minecraft:item', 'name': P('cristal_sismico'), 'functions': [n_(1, 3), {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'function': 'minecraft:explosion_decay'}]}]}]}]})


def ob(n, peso, lo=1, hi=1):
    return {'type': 'minecraft:item', 'name': R(n), 'weight': peso, **({'functions': [n_(lo, hi)]} if hi > 1 else {})}


M = 'minecraft:'
escribir(f'{MOD}/loot_table/blocks/caja_naufragio.json', {'type': 'minecraft:block', 'random_sequence': P('blocks/caja_naufragio'), 'pools': [
    {'rolls': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}, 'entries': [ob(M + 'cod', 14, 1, 4), ob(M + 'salmon', 10, 1, 3), ob(M + 'kelp', 14, 2, 7), ob(M + 'oak_planks', 12, 3, 8), ob(M + 'string', 10, 1, 5), ob(M + 'iron_ingot', 14, 1, 5),
                                                                            ob(M + 'gold_ingot', 8, 1, 3), ob(M + 'emerald', 8, 1, 4), ob(M + 'prismarine_shard', 10, 2, 6), ob(M + 'prismarine_crystals', 8, 1, 5), ob(M + 'coal', 10, 2, 6), ob('voltaje:lingote_acero', 8, 1, 4)]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:empty', 'weight': 70}, ob(M + 'nautilus_shell', 12, 1, 2), ob(M + 'diamond', 8, 1, 2), ob(M + 'golden_apple', 5), ob(M + 'heart_of_the_sea', 3), ob(M + 'trident', 2), ob('voltaje:bateria_portatil', 4)]}]})

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'estacion_alertas', 'task', ('Voltaje: Planeta', 'Voltaje: Planet'), ('El suelo tiembla, el cielo ruge y el mar se levanta', 'The ground shakes, the sky roars and the sea rises'), {'trigger': 'minecraft:tick'}),
    ('estacion', 'root', 'estacion_alertas', 'task', ('Parte del tiempo', 'Weather Report'), ('Fabrica una Estación de alertas', 'Craft a Warning Station'), TENER('estacion_alertas')),
    ('aviso', 'estacion', 'minecraft:bell', 'task', ('Esto no es un simulacro', 'This Is Not a Drill'), ('Recibe el aviso de un desastre', 'Get a disaster warning'), JUEGO),
    ('tornado', 'aviso', 'minecraft:feather', 'task', ('Tenemos una vaca', 'We Got Cows'), ('Ve un tornado a menos de setenta bloques', 'See a tornado less than seventy blocks away'), JUEGO),
    ('volar', 'tornado', 'minecraft:elytra', 'goal', ('No estamos en Kansas', "We're Not in Kansas Anymore"), ('Sube más de doce bloques dentro de un tornado', 'Rise more than twelve blocks inside a tornado'), JUEGO),
    ('ef5', 'tornado', 'minecraft:mace', 'challenge', ('El dedo de Dios', 'The Finger of God'), ('Ve de cerca un tornado EF5', 'See an EF5 tornado up close'), JUEGO),
    ('sonda', 'tornado', 'sonda_tornados', 'goal', ('Cazatormentas', 'Storm Chaser'), ('Mete una Sonda en un tornado y consigue sus datos', 'Get a Probe inside a tornado and collect its data'), JUEGO),
    ('embotellado', 'sonda', 'tornado_embotellado', 'goal', ('Tormenta en un vaso de agua', 'Tempest in a Teapot'), ('Lanza un Tornado embotellado', 'Throw a Bottled Tornado'), JUEGO),
    ('sismografo', 'estacion', 'sismografo', 'task', ('Buen pulso', 'Steady Hand'), ('Fabrica un Sismógrafo', 'Craft a Seismograph'), TENER('sismografo')),
    ('terremoto', 'sismografo', 'minecraft:cracked_stone_bricks', 'goal', ('Escala de Richter', 'Richter Scale'), ('Sobrevive a un terremoto de magnitud 7 o más', 'Survive an earthquake of magnitude 7 or more'), JUEGO),
    ('cristal', 'sismografo', 'cristal_sismico', 'task', ('Lo que esconde la tierra', 'What the Earth Hides'), ('Recoge un Cristal sísmico de una grieta', 'Collect a Seismic Crystal from a crack'), TENER('cristal_sismico')),
    ('tsunami', 'aviso', 'minecraft:water_bucket', 'goal', ('A lo más alto', 'Higher Ground'), ('Sobrevive a un tsunami', 'Survive a tsunami'), JUEGO),
    ('estabilizador', 'cristal', 'estabilizador', 'goal', ('El ojo del huracán', 'The Eye of the Storm'), ('Aguanta un desastre dentro de la zona de un Estabilizador', 'Ride out a disaster inside the zone of a Stabilizer'), JUEGO),
    ('generador', 'cristal', 'generador_desastres', 'challenge', ('¿Qué puede salir mal?', 'What Could Go Wrong?'), ('Fabrica un Generador de desastres', 'Craft a Disaster Generator'), TENER('generador_desastres')),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/hormigon_armado.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'tornado': ('El tornado brama', 'Tornado roars'), 'ola': ('El mar ruge', 'The sea roars'), 'terremoto': ('Tiembla la tierra', 'The earth shakes'), 'crujido': ('El suelo se abre', 'The ground cracks open'), 'alerta': ('Suena una alerta', 'Warning sounds'),
       'estabilizador': ('Estabilizador aguanta', 'Stabilizer holds'), 'generador_desastres': ('Generador de desastres carga', 'Disaster generator charges')}
for k, v in {
    f'itemGroup.{MOD}': ('Voltaje: Planeta', 'Voltaje: Planet'),
    'block.estacion_alertas': ('Estación de alertas', 'Warning Station'), 'block.sismografo': ('Sismógrafo', 'Seismograph'), 'block.estabilizador': ('Estabilizador', 'Stabilizer'), 'block.generador_desastres': ('Generador de desastres', 'Disaster Generator'),
    'block.hormigon_armado': ('Hormigón armado', 'Reinforced Concrete'), 'block.escaleras_hormigon_armado': ('Escaleras de hormigón armado', 'Reinforced Concrete Stairs'), 'block.losa_hormigon_armado': ('Losa de hormigón armado', 'Reinforced Concrete Slab'),
    'block.cumulo_sismico': ('Cúmulo sísmico', 'Seismic Cluster'), 'block.caja_naufragio': ('Caja de naufragio', 'Shipwreck Crate'), 'block.agua_riada': ('Agua de riada', 'Flood Water'),
    'item.sonda_tornados': ('Sonda de tornados', 'Tornado Probe'), 'item.datos_tormenta': ('Datos de tormenta', 'Storm Data'), 'item.cristal_sismico': ('Cristal sísmico', 'Seismic Crystal'), 'item.tornado_embotellado': ('Tornado embotellado', 'Bottled Tornado'),
    'entity.tornado': ('Tornado', 'Tornado'), 'entity.ola': ('Tsunami', 'Tsunami'), 'entity.sonda_tornados': ('Sonda de tornados', 'Tornado Probe'), 'entity.tornado_embotellado': ('Tornado embotellado', 'Bottled Tornado'),
    f'death.attack.{MOD}.escombros': ('A %1$s se le vino encima un desastre', '%1$s was caught in a disaster'), f'death.attack.{MOD}.escombros.player': ('A %1$s se le vino encima un desastre mientras luchaba con %2$s', '%1$s was caught in a disaster while fighting %2$s'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'alertas': ('Knowing what is coming', [
        'The Warning Station warns you of tornadoes, earthquakes and tsunamis before they arrive. It needs energy',
        'Natural disasters only happen near a working station. On its screen you can turn them off or change how often they come',
        'When one is coming, it sounds every siren within 64 blocks and gives a redstone signal',
        'With a Seismograph next to it, you will know about earthquakes from much farther away',
        'It draws every tremor and every explosion, and a comparator reads how strong it is']),
    'cazatornados': ('Chasing tornadoes', [
        'Leave the Tornado Probe on the ground, in the path of a tornado, and get away',
        'After a few seconds inside, it sends you its data. The stronger the tornado, the more data',
        'Storm Data is used to craft a Bottled Tornado: throw it, and a small one comes out',
        'It chases monsters and throws them into the air, and it does not break any blocks']),
    'refugio': ('A safe place', [
        'A tornado tears off roofs, glass and everything that is loose',
        'Reinforced Concrete withstands any disaster: it is the best thing for a shelter',
        'The Stabilizer protects everything in its zone. Its screen changes the radius, from 8 to 48 blocks',
        'While it holds back a disaster it uses six times more energy. Keep a battery nearby']),
    'generador_desastres': ('Calling a disaster', [
        'The Disaster Generator stores 6,000,000 FE. Choose on its screen which one you want, its strength and how far away it starts',
        'Launch it with its button, or with a redstone pulse',
        'Earthquakes open cracks. Seismic Crystals grow on their walls, and they are used to craft these machines',
        'A tsunami needs open sea nearby, and when it retreats it leaves crates on the shore']),
}
ruta = os.path.join(JAVA, 'ponder', 'PlanetaPonderScenes.java')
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

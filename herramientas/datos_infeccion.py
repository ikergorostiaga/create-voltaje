"""Datos de Voltaje: Infección: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de
InfeccionPonderScenes.java para que sean iguales).   python3 herramientas/datos_infeccion.py
"""
import json
import os
import re

MOD = 'voltaje_infeccion'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'infeccion', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'infeccion')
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


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre.split(':')[-1], {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()}, 'result': {'id': R(nombre), 'count': n}})


CIR, BOB, ACE = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero'
forma('microscopio', ['AV ', 'PXL', 'AAA'], {'V': 'minecraft:spyglass', 'L': 'minecraft:redstone_lamp', 'P': 'minecraft:glass_pane', 'A': ACE, 'X': CIR}, 'redstone')
forma('centrifugadora', ['AGA', 'BCB', 'AXA'], {'G': 'minecraft:glass', 'C': 'minecraft:cauldron', 'B': BOB, 'A': ACE, 'X': CIR}, 'redstone')
forma('biorreactor', ['AGA', 'GSG', 'AXA'], {'G': 'minecraft:glass', 'S': 'minecraft:brewing_stand', 'A': ACE, 'X': CIR}, 'redstone')
forma('difusor_cura', ['DBD', 'GCG', 'AXA'], {'D': 'minecraft:dispenser', 'C': 'cura', 'G': 'minecraft:glass', 'B': BOB, 'A': ACE, 'X': CIR}, 'redstone')
forma('arco_descontaminacion', ['ALA', 'D D', 'AXA'], {'D': 'minecraft:dispenser', 'L': 'minecraft:redstone_lamp', 'A': ACE, 'X': CIR}, 'redstone')
forma('kit_muestras', ['SPS', 'GGG'], {'S': 'minecraft:stick', 'P': 'minecraft:paper', 'G': 'minecraft:glass_bottle'}, 'equipment', n=4)
forma('mascara_gas', ['LLL', 'GLG', 'CNC'], {'L': 'minecraft:leather', 'G': 'minecraft:glass_pane', 'C': 'minecraft:charcoal', 'N': 'minecraft:iron_ingot'}, 'equipment')
forma('escaner_biologico', ['RCR', 'PXP', ' A '], {'R': 'minecraft:redstone', 'C': 'minecraft:compass', 'P': 'minecraft:glass_pane', 'A': ACE, 'X': CIR}, 'equipment')
forma('pulverizador_cura', ['GBG', 'AXA', ' PA'], {'G': 'minecraft:glass_bottle', 'B': 'minecraft:bucket', 'P': 'minecraft:lever', 'A': ACE, 'X': CIR}, 'equipment')
forma('granada_cura', ['NPN', 'NCN', ' N '], {'N': 'minecraft:iron_nugget', 'P': 'minecraft:gunpowder', 'C': 'cura'}, 'equipment', n=4)
forma('vial_mutante', ['ETE', 'TGT', 'ETE'], {'E': 'bola_esporas', 'T': 'tejido_infectado', 'G': 'minecraft:glass_bottle'}, 'misc')
forma('brazo_mutante', ['MTM', 'TCT', 'MTM'], {'M': 'masa_mutante', 'T': 'tejido_infectado', 'C': 'corazon_cero'}, 'equipment')
forma('pared_laboratorio', ['CCC', 'CNC', 'CCC'], {'C': 'minecraft:white_concrete', 'N': 'minecraft:iron_ingot'}, 'building', n=8)
forma('suelo_laboratorio', ['CGC', 'GCG'], {'C': 'minecraft:white_concrete', 'G': 'minecraft:light_gray_concrete'}, 'building', n=6)
forma('luz_laboratorio', ['NQN', 'QGQ', 'NQN'], {'N': 'minecraft:iron_nugget', 'Q': 'minecraft:quartz', 'G': 'minecraft:glowstone'}, 'building', n=4)
forma('cristal_contencion', ['GNG', 'NGN', 'GNG'], {'G': 'minecraft:glass', 'N': 'minecraft:iron_nugget'}, 'building', n=5)
forma('pantalla_laboratorio', ['NNN', 'PXP', 'NNN'], {'N': 'minecraft:iron_nugget', 'P': 'minecraft:glass_pane', 'X': CIR}, 'building', n=3)
forma('cartel_biologico', ['YKY', 'NNN'], {'Y': 'minecraft:yellow_dye', 'K': 'minecraft:black_dye', 'N': 'minecraft:iron_nugget'}, 'building', n=3)
forma('minecraft:oak_planks', ['#'], {'#': 'madera_infectada'}, 'building', n=3, archivo='tablas_de_madera_infectada')

# ------------------------------------------------------------ etiquetas
MAQUINAS = ['microscopio', 'centrifugadora', 'biorreactor', 'difusor_cura', 'arco_descontaminacion']
LABO = ['pared_laboratorio', 'suelo_laboratorio', 'luz_laboratorio', 'cristal_contencion', 'pantalla_laboratorio', 'cartel_biologico', 'consola_contencion']
CARNE = ['biomasa', 'membrana', 'venas', 'tentaculo', 'pustula', 'saco']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', *[P(b) for b in MAQUINAS + LABO])
etiqueta('minecraft/tags/block/mineable/axe.json', P('madera_infectada'))
etiqueta('minecraft/tags/block/mineable/hoe.json', *[P(b) for b in CARNE])
etiqueta('minecraft/tags/block/needs_iron_tool.json', P('consola_contencion'))
etiqueta('minecraft/tags/block/sword_efficient.json', *[P(b) for b in ('venas', 'tentaculo', 'pustula', 'saco', 'membrana')])
etiqueta(f'{MOD}/tags/block/infeccion.json', *[P(b) for b in CARNE + ['madera_infectada', 'corazon_mutante']])
etiqueta(f'{MOD}/tags/block/se_infecta.json', '#minecraft:dirt', '#minecraft:sand', '#minecraft:base_stone_overworld', '#minecraft:badlands_terracotta', *M('gravel clay snow_block mycelium podzol mud moss_block calcite dripstone_block'))
etiqueta(f'{MOD}/tags/block/laboratorio.json', P('pared_laboratorio'), P('suelo_laboratorio'), *(f'minecraft:{c}_concrete' for c in ('yellow', 'black', 'white', 'light_gray')))
etiqueta(f'{MOD}/tags/entity_type/contagiable.json', *M('villager wandering_trader pillager vindicator witch cow mooshroom pig sheep goat chicken rabbit wolf cat ocelot fox horse donkey mule llama trader_llama camel polar_bear panda'))
etiqueta(f'{MOD}/tags/item/tapa_la_boca.json', P('mascara_gas'), 'voltaje:traje_casco', *[{'id': f'voltaje_espacio:{c}', 'required': False} for c in ('casco_espacial', 'casco_espacial_blindado', 'casco_espacial_termico')])
etiqueta('voltaje/tags/item/no_replicable.json', *[P(i) for i in ('masa_mutante', 'corazon_cero', 'cura_concentrada', 'vial_mutante', 'formula_cura', 'brazo_mutante')])
escribir(f'{MOD}/damage_type/mutacion.json', {'message_id': f'{MOD}.mutacion', 'scaling': 'never', 'exhaustion': 0.0})
etiqueta('minecraft/tags/damage_type/bypasses_armor.json', P('mutacion'))

# ------------------------------------------------------------ botín
vive = [{'condition': 'minecraft:survives_explosion'}]
SEDA = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}
n_ = lambda lo, hi: {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}
suerte = lambda p: {'condition': 'minecraft:random_chance', 'chance': p}


def tabla(n, *pozos):
    escribir(f'{MOD}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': list(pozos)})


for b in MAQUINAS + LABO + ['madera_infectada']:
    tabla(b, {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(b)}], 'conditions': vive})


def carne(n, da, lo=1, hi=1, p=1.0, mas=()):
    """Con toque de seda, el bloque; si no, lo que lleva dentro."""
    otro = {'type': 'minecraft:item', 'name': R(da), 'functions': [n_(lo, hi)], **({'conditions': [suerte(p), *mas]} if p < 1 or mas else {})}
    tabla(n, {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': P(n), 'conditions': [SEDA]}, otro]}]})


carne('biomasa', 'tejido_infectado', p=0.25)
carne('membrana', 'minecraft:slime_ball', p=0.08)
carne('venas', 'minecraft:string', p=0.12)
carne('tentaculo', 'tejido_infectado', p=0.5)
carne('saco', 'bola_esporas', 1, 3)
carne('pustula', 'bola_esporas', 1, 2, mas=({'condition': 'minecraft:block_state_property', 'block': P('pustula'), 'properties': {'llena': 'true'}},))

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'cartel_biologico', 'task', ('Voltaje: Infección', 'Voltaje: Infection'), ('Algo se ha escapado de un laboratorio', 'Something got out of a laboratory'), {'trigger': 'minecraft:tick'}),
    ('mascara', 'root', 'mascara_gas', 'task', ('No respires', "Don't Breathe"), ('Fabrica una Máscara de gas', 'Craft a Gas Mask'), TENER('mascara_gas')),
    ('muestra', 'root', 'kit_muestras', 'task', ('No te muevas', 'Hold Still'), ('Coge una muestra de un infectado vivo', 'Take a sample from a living infected'), JUEGO),
    ('microscopio', 'muestra', 'microscopio', 'task', ('Caza mayor, presa menor', 'Big Hunt, Tiny Prey'), ('Aísla una cepa cazando sus virus en el Microscopio', 'Isolate a strain by hunting its viruses in the Microscope'), JUEGO),
    ('formula', 'microscopio', 'formula_cura', 'goal', ('Eureka', 'Eureka'), ('Imprime la Fórmula de la cura', 'Print the Cure Formula'), JUEGO),
    ('cura', 'formula', 'cura', 'goal', ('Premio Nobel', 'Nobel Prize'), ('Fabrica la Cura en el Biorreactor', 'Make the Cure in the Bioreactor'), JUEGO),
    ('curado', 'cura', 'minecraft:golden_apple', 'goal', ('Bienvenido de vuelta', 'Welcome Back'), ('Devuelve a un infectado a lo que era', 'Turn an infected back into who it was'), JUEGO),
    ('vacuna', 'cura', 'vacuna', 'goal', ('Un pinchacito de nada', 'Just a Little Pinch'), ('Fabrica una Vacuna', 'Make a Vaccine'), TENER('vacuna')),
    ('difusor', 'cura', 'difusor_cura', 'goal', ('Aire fresco', 'Fresh Air'), ('Limpia más de trescientos bloques con un Difusor', 'Clean more than three hundred blocks with a Diffuser'), JUEGO),
    ('escaner', 'root', 'escaner_biologico', 'task', ('Late por ahí', 'It Beats Over There'), ('Encuentra un Corazón mutante con el Escáner', 'Find a Mutant Heart with the Scanner'), JUEGO),
    ('brazo', 'root', 'tejido_infectado', 'task', ('Esto no tiene buena pinta', "That Doesn't Look Good"), ('Llega al 75 % de infección: ya no tienes brazo, tienes una garra', "Reach 75% infection: that's not an arm anymore, it's a claw"), JUEGO),
    ('mutado', 'brazo', 'minecraft:rotten_flesh', 'task', ('Uno de los nuestros', 'One of Us'), ('Conviértete en un infectado', 'Turn into an infected'), JUEGO),
    ('consola', 'root', 'consola_contencion', 'task', ('No toques el botón rojo', "Don't Touch the Red Button"), ('Rompe la contención de un laboratorio', 'Break the containment of a laboratory'), JUEGO),
    ('mutante', 'escaner', 'masa_mutante', 'goal', ('Demasiado músculo', 'Too Much Muscle'), ('Acaba con un Mutante', 'Defeat a Mutant'), JUEGO),
    ('dentro', 'mutante', 'minecraft:totem_of_undying', 'challenge', ('Había alguien ahí dentro', 'There Was Someone in There'), ('Salva a quien era el Mutante, curándolo cuando está a punto de caer', 'Save who the Mutant used to be, by curing it when it is about to fall'), JUEGO),
    ('corazon', 'mutante', 'cura_concentrada', 'goal', ('Al corazón', 'Straight to the Heart'), ('Ponle una Cura concentrada a un Corazón mutante', 'Inject a Concentrated Cure into a Mutant Heart'), JUEGO),
    ('cero', 'corazon', 'corazon_cero', 'challenge', ('Paciente Cero', 'Patient Zero'), ('Acaba con el primero de todos', 'Defeat the first of them all'), JUEGO),
    ('brazo_arma', 'cero', 'brazo_mutante', 'challenge', ('Con mis propias manos', 'With My Own Hands'), ('Lanza por los aires a tres de un puñetazo del Brazo mutante', 'Send three flying with one punch of the Mutant Arm'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False}, 'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/pared_laboratorio.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
SUB = {'latido': ('Late un corazón', 'Heart beats'), 'tos': ('Alguien tose', 'Someone coughs'), 'gemido': ('Un infectado gime', 'Infected moans'), 'chillido': ('Un infectado chilla', 'Infected shrieks'), 'bestia': ('Una bestia gruñe', 'Beast growls'),
       'revienta': ('Algo revienta', 'Something bursts'), 'rugido': ('Un mutante ruge', 'Mutant roars'), 'golpe': ('El suelo retumba', 'The ground rumbles'), 'tentaculo': ('Sale un tentáculo', 'Tentacle emerges'), 'biomasa': ('La infección crece', 'Infection grows'),
       'centrifuga': ('Centrifugadora gira', 'Centrifuge spins'), 'burbujas': ('Biorreactor burbujea', 'Bioreactor bubbles'), 'difusor': ('Difusor echa niebla', 'Diffuser sprays mist'), 'rocio': ('Arco rocía', 'Arch sprays'), 'alarma': ('Suena una alarma', 'Alarm sounds')}
for k, v in {
    f'itemGroup.{MOD}': ('Voltaje: Infección', 'Voltaje: Infection'),
    'block.biomasa': ('Biomasa', 'Biomass'), 'block.madera_infectada': ('Madera infectada', 'Infected Wood'), 'block.membrana': ('Membrana', 'Membrane'), 'block.venas': ('Venas', 'Veins'), 'block.tentaculo': ('Tentáculo', 'Tentacle'),
    'block.pustula': ('Pústula', 'Pustule'), 'block.saco': ('Saco de esporas', 'Spore Sac'), 'block.corazon_mutante': ('Corazón mutante', 'Mutant Heart'),
    'block.microscopio': ('Microscopio', 'Microscope'), 'block.centrifugadora': ('Centrifugadora', 'Centrifuge'), 'block.biorreactor': ('Biorreactor', 'Bioreactor'), 'block.difusor_cura': ('Difusor de cura', 'Cure Diffuser'),
    'block.arco_descontaminacion': ('Arco de descontaminación', 'Decontamination Arch'), 'block.pared_laboratorio': ('Pared de laboratorio', 'Laboratory Wall'), 'block.suelo_laboratorio': ('Suelo de laboratorio', 'Laboratory Floor'),
    'block.luz_laboratorio': ('Luz de laboratorio', 'Laboratory Light'), 'block.cristal_contencion': ('Cristal de contención', 'Containment Glass'), 'block.pantalla_laboratorio': ('Pantalla de laboratorio', 'Laboratory Screen'),
    'block.cartel_biologico': ('Cartel de peligro biológico', 'Biohazard Sign'), 'block.consola_contencion': ('Consola de contención', 'Containment Console'),
    'item.kit_muestras': ('Kit de muestras', 'Sampling Kit'), 'item.muestra_virus': ('Muestra de virus', 'Virus Sample'), 'item.tejido_infectado': ('Tejido infectado', 'Infected Tissue'), 'item.bola_esporas': ('Bola de esporas', 'Spore Ball'),
    'item.masa_mutante': ('Masa mutante', 'Mutant Mass'), 'item.corazon_cero': ('Corazón del Paciente Cero', "Patient Zero's Heart"), 'item.anticuerpos': ('Anticuerpos', 'Antibodies'), 'item.formula_cura': ('Fórmula de la cura', 'Cure Formula'),
    'item.antiviral': ('Antiviral', 'Antiviral'), 'item.cura': ('Cura', 'Cure'), 'item.vacuna': ('Vacuna', 'Vaccine'), 'item.cura_concentrada': ('Cura concentrada', 'Concentrated Cure'), 'item.granada_cura': ('Granada de cura', 'Cure Grenade'),
    'item.mascara_gas': ('Máscara de gas', 'Gas Mask'), 'item.escaner_biologico': ('Escáner biológico', 'Biological Scanner'), 'item.pulverizador_cura': ('Pulverizador de cura', 'Cure Sprayer'), 'item.brazo_mutante': ('Brazo mutante', 'Mutant Arm'),
    'item.vial_mutante': ('Vial mutante', 'Mutant Vial'),
    'entity.infectado': ('Infectado', 'Infected'), 'entity.bestia': ('Bestia infectada', 'Infected Beast'), 'entity.trepador': ('Trepador', 'Crawler'), 'entity.hinchado': ('Hinchado', 'Bloater'), 'entity.mutante': ('Mutante', 'Mutant'),
    'entity.paciente_cero': ('Paciente Cero', 'Patient Zero'), 'entity.espora': ('Bola de esporas', 'Spore Ball'), 'entity.trozo': ('Trozo de suelo', 'Chunk of Ground'), 'entity.tentaculo': ('Tentáculo', 'Tentacle'),
    'entity.granada_cura': ('Granada de cura', 'Cure Grenade'),
    'item.infectado_spawn_egg': ('Huevo de Infectado', 'Infected Spawn Egg'), 'item.bestia_spawn_egg': ('Huevo de Bestia infectada', 'Infected Beast Spawn Egg'), 'item.trepador_spawn_egg': ('Huevo de Trepador', 'Crawler Spawn Egg'),
    'item.hinchado_spawn_egg': ('Huevo de Hinchado', 'Bloater Spawn Egg'), 'item.mutante_spawn_egg': ('Huevo de Mutante', 'Mutant Spawn Egg'), 'item.paciente_cero_spawn_egg': ('Huevo de Paciente Cero', 'Patient Zero Spawn Egg'),
    f'effect.{MOD}.esporas': ('Esporas', 'Spores'),
    f'death.attack.{MOD}.mutacion': ('%1$s se ha convertido en uno de ellos', '%1$s turned into one of them'), f'death.attack.{MOD}.mutacion.player': ('%1$s se ha convertido en uno de ellos por culpa de %2$s', '%1$s turned into one of them because of %2$s'),
    'gamerule.voltajeInfeccionCrece': ('Infección: se extiende sola', 'Infection: spreads on its own'), 'gamerule.voltajeInfeccionRadio': ('Infección: hasta cuántos bloques llega', 'Infection: how many blocks it reaches'),
    **{f'subtitles.{MOD}.{e}': n for e, n in SUB.items()},
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'infeccion': ('The mutant infection', [
        'It all comes from a Mutant Heart. There is a sleeping one in every abandoned laboratory, and you can also plant one with a Mutant Vial',
        'The infection eats grass, dirt, sand and trees. The more it grows, the more infected come out, and the stronger they are. It does not touch what you build',
        'A bite or a cloud of spores infects you. You will see how much to the right of your hotbar. If you reach 100%, you become one of them',
        'With the Gas Mask, spores do nothing to you. It wears out, and it is repaired with coal',
        'The Biological Scanner points to the nearest heart, and tells you how sick whoever is in front of you is']),
    'hacer_cura': ('Making the cure', [
        'Use the Sampling Kit on a living infected to get a sample of its strain. You need the human, animal, crawler and spore strains',
        'Look at the sample in the Microscope and hunt all the viruses with the mouse before time runs out. Watch out for healthy cells',
        'With all four strains isolated, print the Cure Formula',
        'The Centrifuge gets two Antibodies out of each sample, whatever its strain',
        'The Bioreactor turns them into medicine. The antiviral needs no formula: it lowers the infection and stops it for five minutes',
        'With the formula inside it makes the cure, which also turns the infected back into what they were, and the vaccine, which protects you for three days']),
    'limpiar_zona': ('Cleaning an area', [
        'The Diffuser sprays a mist of cure: it cleans the ground, helps the sick and cures the infected inside it',
        'It uses one cure every five minutes. Its screen changes how far it reaches, from 8 to 40 blocks',
        'For whatever is left over, there are the Cure Sprayer and the Cure Grenades',
        'The Decontamination Arch sprays you as you walk through and removes a recent infection, up to 40%. Put it at the entrance of your base']),
    'matar_corazon': ('Killing the heart', [
        'Only a Concentrated Cure kills the heart. To make it you need Mutant Mass, dropped by the Mutant',
        'If the outbreak is small, it dies at once. From its third stage on, it defends itself: Patient Zero comes out',
        'With its ribs closed, hits barely hurt it. Hit it with cure: the sprayer, grenades or syringes',
        'When it is full of cure its chest opens for a few seconds. Hit its heart then',
        'When it falls, a wave of cure leaves everything as it was, and the infected become who they used to be',
        'Its heart is used to craft the Mutant Arm: a whip that hooks, and a punch that lifts the ground']),
}
ruta = os.path.join(JAVA, 'ponder', 'InfeccionPonderScenes.java')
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

# el laboratorio y el puesto de cuarentena van aparte, en su archivo
try:
    import datos_laboratorio
    datos_laboratorio.poner(escribir, etiqueta, NOMBRES)
except ImportError:
    pass

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

"""Datos de la v0.13.0: botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder).
    python3 herramientas/datos_v13.py
"""
import json, os
from datos_v12 import escribir, anadir_tag, bloque_simple, I, LANG, forma, sin_forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa

BLOQUES = ['torre_alta_tension', 'celosia_acero', 'turbina_hidraulica', 'panel_solar_avanzado', 'panel_solar_gigante',
           'controlador_clima', 'sirena', 'sensor_movimiento', 'encantadora', 'clonadora', 'fermentador',
           'generador_biocombustible']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
escribir('voltaje/loot_table/blocks/puerta_electrica.json', {'type': 'minecraft:block', 'pools': [{
    'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:puerta_electrica', 'conditions': [{
        'condition': 'minecraft:block_state_property', 'block': 'voltaje:puerta_electrica', 'properties': {'half': 'lower'}}]}],
    'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
escribir('voltaje/loot_table/blocks/panel_solar_gigante_parte.json', {'type': 'minecraft:block', 'pools': []})

TODOS = BLOQUES + ['puerta_electrica']
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in TODOS + ['panel_solar_gigante_parte']])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', ['voltaje:encantadora', 'voltaje:clonadora', 'voltaje:controlador_clima'])
anadir_tag('minecraft/tags/block/doors.json', ['voltaje:puerta_electrica'])
anadir_tag('minecraft/tags/item/doors.json', ['voltaje:puerta_electrica'])
escribir('voltaje/tags/entity_type/no_atrapable.json', {'values': [
    'minecraft:player', 'minecraft:ender_dragon', 'minecraft:wither', 'minecraft:warden', 'minecraft:elder_guardian',
    'voltaje:robot', 'voltaje:patinete']})

# ------------------------------------------------------------ recetas
CORO, BPOR = 'voltaje:cable_oro', 'voltaje:bateria_portatil'
forma('torre_alta_tension', ['TCT', ' A ', 'AAA'], {'T': 'minecraft:terracotta', 'C': CORO, 'A': ACE})
forma('celosia_acero', ['A A', ' C ', 'A A'], {'A': ACE, 'C': CORO}, 'building', n=4)
forma('bobina_alta_tension', ['CCC', 'CAC', 'CCC'], {'C': CAB, 'A': ACE}, 'misc', n=4)
forma('turbina_hidraulica', ['SPS', 'BDB', 'STS'], {'S': HIE, 'P': 'create:propeller', 'B': BOB, 'D': 'voltaje:dinamo',
                                                  'T': 'create:fluid_pipe'})
forma('patinete_electrico', ['  A', ' A ', 'WBW'], {'A': ACE, 'B': BPOR, 'W': 'create:belt_connector'}, 'transportation')
forma('robot_ayudante', [' O ', 'APA', 'ABA'], {'O': 'minecraft:observer', 'A': ACE, 'P': 'create:precision_mechanism',
                                              'B': BPOR}, 'misc')
forma('encantadora', [' L ', 'AEA', 'SXS'], {'L': 'minecraft:book', 'A': ACE, 'E': 'minecraft:enchanting_table', 'S': HIE,
                                             'X': CIR})
forma('jaula_captura', ['SBS', 'B B', 'SBS'], {'S': HIE, 'B': 'minecraft:iron_bars'}, 'misc', n=2)
forma('clonadora', ['AGA', 'PJP', 'AXA'], {'A': ACE, 'G': 'minecraft:glass', 'P': 'create:precision_mechanism',
                                           'J': 'voltaje:jaula_captura', 'X': CIR})
forma('controlador_clima', ['ARA', 'DXD', 'ACA'], {'A': ACE, 'R': 'minecraft:lightning_rod', 'D': 'minecraft:daylight_detector',
                                                   'X': CIR, 'C': 'minecraft:clock'})
forma('sensor_movimiento', ['SOS', 'SRS'], {'S': HIE, 'O': 'minecraft:observer', 'R': 'minecraft:redstone'})
forma('sirena', [' G ', 'SNS', 'SBS'], {'G': 'minecraft:red_stained_glass', 'S': HIE, 'N': 'minecraft:note_block', 'B': BOB})
forma('puerta_electrica', ['SS', 'OB', 'SS'], {'S': HIE, 'O': 'minecraft:observer', 'B': BOB}, n=2)
forma('panel_solar_avanzado', ['PPP', 'AXA'], {'P': 'voltaje:panel_solar', 'A': ACE, 'X': CIR})
forma('panel_solar_gigante', ['PPP', 'AXA', ' A '], {'P': 'voltaje:panel_solar_avanzado', 'A': ACE, 'X': CIR})
forma('fermentador', ['SCS', 'GTG', 'SXS'], {'S': HIE, 'C': 'minecraft:composter', 'G': 'minecraft:glass',
                                             'T': 'create:fluid_tank', 'X': CIR})
forma('generador_biocombustible', ['SPS', 'BGB', 'SXS'], {'S': HIE, 'P': 'create:fluid_pipe', 'B': BOB,
                                                          'G': 'voltaje:generador_combustion', 'X': CIR})

# ------------------------------------------------------------ logros
LOGROS = [
    ('torre', 'cable', 'voltaje:torre_alta_tension', 'task', ('Alta tensión', 'High Voltage'),
     ('Fabrica una torre de alta tensión', 'Craft a high-voltage tower')),
    ('turbina', 'root', 'voltaje:turbina_hidraulica', 'task', ('La fuerza del agua', 'Water Power'),
     ('Fabrica una turbina hidráulica', 'Craft a water turbine')),
    ('patinete', 'bateria', 'voltaje:patinete_electrico', 'task', ('Sobre ruedas', 'On Wheels'),
     ('Fabrica un patinete eléctrico', 'Craft an electric scooter')),
    ('robot', 'acero', 'voltaje:robot_ayudante', 'goal', ('Mi amigo de metal', 'My Metal Friend'),
     ('Fabrica un robot ayudante', 'Craft a helper robot')),
    ('encantadora', 'acero', 'voltaje:encantadora', 'task', ('Magia con enchufe', 'Plugged-In Magic'),
     ('Fabrica una mesa de encantar eléctrica', 'Craft an electric enchanter')),
    ('clonadora', 'encantadora', 'voltaje:clonadora', 'goal', ('Otra vez tú', 'You Again'),
     ('Fabrica una clonadora de monstruos', 'Craft a mob cloner')),
    ('clima', 'reactor', 'voltaje:controlador_clima', 'challenge', ('Hombre del tiempo', 'Weatherman'),
     ('Fabrica un controlador del clima', 'Craft a weather controller')),
    ('alarma', 'cable', 'voltaje:sensor_movimiento', 'task', ('Intruso detectado', 'Intruder Alert'),
     ('Fabrica un sensor de movimiento', 'Craft a motion sensor')),
    ('solar_gigante', 'solar', 'voltaje:panel_solar_gigante', 'goal', ('Granja solar', 'Solar Farm'),
     ('Fabrica un panel solar gigante', 'Craft a giant solar panel')),
    ('biocombustible', 'root', 'voltaje:fermentador', 'task', ('De la huerta al enchufe', 'Farm to Socket'),
     ('Fabrica un fermentador', 'Craft a fermenter')),
]
for (lid, padre, obj, marco, titulo, desc) in LOGROS:
    d = {'parent': f'voltaje:{padre}',
         'display': {'icon': {'id': obj}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                     'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                     'show_toast': True, 'announce_to_chat': True, 'hidden': False},
         'criteria': {'tiene': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': obj}]}}},
         'requirements': [['tiene']]}
    escribir(f'voltaje/advancement/{lid}.json', d)

NOMBRES = {
    'block.voltaje.torre_alta_tension': ('Torre de alta tensión', 'High-Voltage Tower'),
    'block.voltaje.celosia_acero': ('Celosía de acero', 'Steel Lattice'),
    'item.voltaje.bobina_alta_tension': ('Bobina de cable de alta tensión', 'High-Voltage Cable Spool'),
    'block.voltaje.turbina_hidraulica': ('Turbina hidráulica', 'Water Turbine'),
    'item.voltaje.patinete_electrico': ('Patinete eléctrico', 'Electric Scooter'),
    'entity.voltaje.patinete': ('Patinete eléctrico', 'Electric Scooter'),
    'item.voltaje.robot_ayudante': ('Robot ayudante', 'Helper Robot'),
    'entity.voltaje.robot': ('Robot ayudante', 'Helper Robot'),
    'block.voltaje.encantadora': ('Mesa de encantar eléctrica', 'Electric Enchanter'),
    'block.voltaje.clonadora': ('Clonadora de monstruos', 'Mob Cloner'),
    'item.voltaje.jaula_captura': ('Jaula de captura', 'Capture Cage'),
    'block.voltaje.controlador_clima': ('Controlador del clima', 'Weather Controller'),
    'block.voltaje.sensor_movimiento': ('Sensor de movimiento', 'Motion Sensor'),
    'block.voltaje.sirena': ('Sirena', 'Siren'),
    'block.voltaje.puerta_electrica': ('Puerta automática', 'Automatic Door'),
    'block.voltaje.panel_solar_avanzado': ('Panel solar avanzado', 'Advanced Solar Panel'),
    'block.voltaje.panel_solar_gigante': ('Panel solar gigante', 'Giant Solar Panel'),
    'block.voltaje.panel_solar_gigante_parte': ('Panel solar gigante', 'Giant Solar Panel'),
    'block.voltaje.fermentador': ('Fermentador', 'Fermenter'),
    'block.voltaje.generador_biocombustible': ('Generador de biocombustible', 'Biofuel Generator'),
    'fluid_type.voltaje.biocombustible': ('Biocombustible', 'Biofuel'),
}
for (lid, _, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

PONDER = {
    'torre': (
        ('Llevar energía lejos con Torres de alta tensión', 'Carrying power far with High-Voltage Towers'),
        [('Las Torres de alta tensión llevan la energía por el aire, con cables colgantes de hasta 32 bloques',
          'High-Voltage Towers carry energy through the air, with hanging cables up to 32 blocks long'),
         ('Haz clic derecho en una torre con la Bobina de cable y luego en otra: se tiende un cable entre las dos',
          'Right-click a tower with the Cable Spool and then another one: a cable is strung between them'),
         ('La energía que entra en una torre sale por las demás torres de la línea, hacia lo que tengan pegado',
          'Energy that goes into a tower comes out of the other towers on the line, into whatever is next to them'),
         ('Ponlas encima de Celosías de acero para hacerlas altas. Agachado + clic derecho con la mano vacía quita sus cables',
          'Put them on top of Steel Lattices to make them tall. Sneak + right-click with an empty hand removes their cables')]),
    'turbina': (
        ('Energía del agua con la Turbina hidráulica', 'Energy from water with the Water Turbine'),
        [('La Turbina hidráulica genera energía con el agua que corre a su lado',
          'The Water Turbine makes energy from water flowing next to it'),
         ('Cada lado con agua corriendo da 8 FE/t, y con agua cayendo (una cascada) da 24 FE/t',
          'Each side with flowing water gives 8 FE/t, and with falling water (a waterfall) 24 FE/t'),
         ('Las fuentes de agua quietas no cuentan: tiene que moverse',
          'Still water sources do not count: it has to be moving')]),
    'encantadora': (
        ('Elegir encantamientos con la Mesa de encantar eléctrica', 'Choosing enchantments with the Electric Enchanter'),
        [('La Mesa de encantar eléctrica deja elegir exactamente qué encantamiento poner',
          'The Electric Enchanter lets you choose exactly which enchantment to apply'),
         ('Pon el objeto (o un libro) y lapislázuli. Con las flechas eliges el encantamiento y el nivel',
          'Put in the item (or a book) and lapis lazuli. Use the arrows to choose the enchantment and level'),
         ('No gasta experiencia: gasta 60.000 FE y un lapislázuli por cada nivel',
          'It uses no experience: it costs 60,000 FE and one lapis lazuli per level')]),
    'clonadora': (
        ('Clonar monstruos con la Clonadora', 'Cloning mobs with the Mob Cloner'),
        [('Con la Jaula de captura haz clic derecho en un bicho para guardarlo dentro',
          'Right-click a mob with the Capture Cage to store it inside'),
         ('Mete la jaula llena en la Clonadora: cada 20 segundos crea una copia del bicho por 40.000 FE',
          'Put the filled cage in the Mob Cloner: every 20 seconds it creates a copy of the mob for 40,000 FE'),
         ('Para cuando ya hay 6 iguales cerca, así no se llena el mundo. Con redstone se apaga',
          'It stops when there are already 6 of them nearby, so the world does not fill up. Redstone turns it off')]),
    'clima': (
        ('Mandar en el tiempo con el Controlador del clima', 'Controlling the weather with the Weather Controller'),
        [('El Controlador del clima cambia el tiempo o la hora del día',
          'The Weather Controller changes the weather or the time of day'),
         ('Clic derecho para elegir: despejar, lluvia, tormenta, hacer de día o hacer de noche',
          'Right-click to choose: clear, rain, thunderstorm, make it day or make it night'),
         ('Agachado + clic derecho (o una señal de redstone) lo hace. El tiempo cuesta 500.000 FE y la hora 1.000.000 FE',
          'Sneak + right-click (or a redstone signal) does it. Weather costs 500,000 FE and time 1,000,000 FE')]),
    'alarma': (
        ('Montar una alarma: sensor y sirena', 'Building an alarm: sensor and siren'),
        [('El Sensor de movimiento da señal de redstone cuando algo se mueve delante de él (hasta 6 bloques)',
          'The Motion Sensor gives a redstone signal when something moves in front of it (up to 6 blocks)'),
         ('Clic derecho cambia lo que detecta: todo, jugadores, monstruos o animales',
          'Right-click changes what it detects: everything, players, monsters or animals'),
         ('La Sirena suena y se ilumina mientras le llega redstone. Los dos gastan un poco de energía',
          'The Siren sounds and lights up while it gets redstone. Both use a little energy'),
         ('La Puerta automática se abre sola cuando te acercas, o con redstone. No gasta energía',
          'The Automatic Door opens by itself when you get close, or with redstone. It uses no energy')]),
    'solar_gigante': (
        ('Más sol: paneles avanzado y gigante', 'More sun: advanced and giant panels'),
        [('El Panel solar avanzado da 80 FE/t a pleno sol, cuatro veces más que el normal',
          'The Advanced Solar Panel gives 80 FE/t in full sun, four times the normal one'),
         ('El Panel solar gigante ocupa 3x3 bloques y da 300 FE/t. Necesita sitio libre alrededor para ponerlo',
          'The Giant Solar Panel takes up 3x3 blocks and gives 300 FE/t. It needs free space around it to be placed'),
         ('La energía sale por debajo del poste del centro: pon el cable justo debajo',
          'Energy comes out under the post in the middle: put the cable right below it')]),
    'biocombustible': (
        ('Energía de las plantas: el Biocombustible', 'Energy from plants: Biofuel'),
        [('El Fermentador convierte lo que se puede compostar (semillas, hojas, cultivos...) en Biocombustible',
          'The Fermenter turns anything compostable (seeds, leaves, crops...) into Biofuel'),
         ('Saca el líquido solo al bloque de al lado, o se puede llevar con tuberías de Create',
          'It pushes the liquid into the block next to it, or it can be moved with Create pipes'),
         ('El Generador de biocombustible lo quema: 2 mB por tick dan 120 FE/t',
          'The Biofuel Generator burns it: 2 mB per tick gives 120 FE/t')]),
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

"""Datos de la v0.14.0 (multibloques): botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder).
    python3 herramientas/datos_v14.py
"""
import json, os
from datos_v12 import escribir, anadir_tag, bloque_simple, I, LANG, forma, sin_forma, CIR, BOB, CAB, HIE, LAT, ACE  # noqa
from datos_v10 import bloque_con_datos

BLOQUES = ['bateria_gigante_carcasa', 'bateria_gigante_cristal', 'bateria_gigante_puerto', 'celda_bateria', 'celda_antimateria',
           'receptor_solar', 'heliostato', 'mastil_aerogenerador', 'gondola_aerogenerador', 'controlador_presa', 'muro_presa',
           'compuerta_presa', 'fundicion', 'carcasa_fundicion', 'mesa_colada', 'iman_acelerador', 'inyector_acelerador',
           'bobina_tesla_gigante', 'espira_tesla', 'toroide_tesla', 'generador_cupula', 'amplificador_cupula', 'bomba_petroleo',
           'torre_destilacion', 'seccion_destilacion', 'generador_gasolina', 'proyector_planos']
for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
escribir('voltaje/loot_table/blocks/bateria_gigante.json', bloque_con_datos('bateria_gigante'))

TODOS = BLOQUES + ['bateria_gigante']
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in TODOS])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', [f'voltaje:{n}' for n in (
    'bateria_gigante', 'celda_antimateria', 'inyector_acelerador', 'bobina_tesla_gigante', 'generador_cupula', 'fundicion')])

# ------------------------------------------------------------ recetas
CORO, PLA, ANT = 'voltaje:cable_oro', 'voltaje:plastico', 'voltaje:antimateria'
forma('bateria_gigante', ['ACA', 'BXB', 'ACA'], {'A': ACE, 'C': CIR, 'B': 'voltaje:bateria', 'X': 'minecraft:comparator'})
forma('bateria_gigante_carcasa', ['AIA', 'I I', 'AIA'], {'A': ACE, 'I': HIE}, 'building', n=8)
forma('bateria_gigante_cristal', [' I ', 'IGI', ' I '], {'I': HIE, 'G': 'minecraft:glass'}, 'building', n=4)
sin_forma('bateria_gigante_puerto', ['voltaje:bateria_gigante_carcasa', CORO, CIR])
forma('celda_bateria', ['ALA', 'LBL', 'ALA'], {'A': HIE, 'L': 'voltaje:lingote_litio', 'B': 'voltaje:bateria'})
forma('celda_antimateria', ['PAP', 'ACA', 'PAP'], {'P': PLA, 'A': ANT, 'C': 'voltaje:celda_bateria'})
forma('receptor_solar', ['ACA', 'CPC', 'ACA'], {'A': ACE, 'C': 'minecraft:copper_block', 'P': 'voltaje:panel_solar_avanzado'})
forma('heliostato', ['GGG', ' A ', 'SKS'], {'G': 'minecraft:glass_pane', 'A': ACE, 'S': HIE, 'K': 'create:cogwheel'}, n=2)
forma('mastil_aerogenerador', ['A', 'C', 'A'], {'A': HIE, 'C': CAB}, 'building', n=4)
forma('gondola_aerogenerador', ['AAA', 'DBX', 'AAA'], {'A': HIE, 'D': 'voltaje:dinamo', 'B': BOB, 'X': CIR})
forma('controlador_presa', ['SCS', 'TXT', 'SSS'], {'S': 'minecraft:smooth_stone', 'C': CORO, 'T': 'voltaje:turbina_hidraulica',
                                                   'X': CIR})
forma('muro_presa', ['SSS', 'SIS', 'SSS'], {'S': 'minecraft:smooth_stone', 'I': 'minecraft:iron_ingot'}, 'building', n=8)
forma('compuerta_presa', ['MBM'], {'M': 'voltaje:muro_presa', 'B': 'minecraft:iron_bars'}, 'building', n=2)
forma('fundicion', ['BKB', 'HXH', 'BKB'], {'B': 'minecraft:bricks', 'K': 'create:basin', 'H': 'voltaje:horno_electrico', 'X': CIR})
forma('carcasa_fundicion', ['BIB', 'I I', 'BIB'], {'B': 'minecraft:bricks', 'I': HIE}, 'building', n=4)
forma('mesa_colada', ['SKS', 'I I'], {'S': HIE, 'K': 'create:basin', 'I': 'minecraft:iron_bars'})
forma('iman_acelerador', ['ABA', 'B B', 'ABA'], {'A': ACE, 'B': BOB}, n=4)
forma('inyector_acelerador', ['ACA', 'MEM', 'ACA'], {'A': ACE, 'C': CIR, 'M': 'voltaje:iman_acelerador', 'E': 'minecraft:ender_eye'})
forma('bobina_tesla_gigante', ['ACA', 'TXT', 'AAA'], {'A': ACE, 'C': CIR, 'T': 'voltaje:bobina_tesla', 'X': 'minecraft:copper_block'})
forma('espira_tesla', ['B', 'K', 'B'], {'B': BOB, 'K': 'minecraft:copper_block'})
forma('toroide_tesla', [' A ', 'AKA', ' A '], {'A': ACE, 'K': 'minecraft:copper_block'})
forma('generador_cupula', ['DAD', 'PXP', 'DCD'], {'D': 'minecraft:diamond', 'A': ANT, 'P': 'voltaje:escudo', 'X': CIR,
                                                  'C': 'voltaje:bobina_tesla'})
forma('amplificador_cupula', ['AGA', 'GDG', 'AGA'], {'A': ACE, 'G': 'minecraft:light_blue_stained_glass', 'D': 'minecraft:diamond'})
forma('bomba_petroleo', [' A ', 'ABA', 'PMP'], {'A': ACE, 'B': 'voltaje:bomba_electrica', 'P': 'create:fluid_pipe',
                                               'M': 'voltaje:motor_electrico'})
forma('torre_destilacion', ['ATA', 'KXK', 'ACA'], {'A': ACE, 'T': 'create:fluid_tank', 'K': BOB, 'X': CIR, 'C': 'voltaje:calentador'})
forma('seccion_destilacion', ['A', 'T', 'A'], {'A': ACE, 'T': 'create:fluid_tank'}, n=2)
forma('generador_gasolina', ['SPS', 'BGB', 'SXS'], {'S': HIE, 'P': 'create:fluid_pipe', 'B': BOB,
                                                    'G': 'voltaje:generador_biocombustible', 'X': CIR})
forma('proyector_planos', [' G ', 'PXP', 'PPP'], {'G': 'minecraft:light_blue_stained_glass', 'P': PLA, 'X': CIR}, 'misc')

# ------------------------------------------------------------ logros
LOGROS = [
    ('bateria_gigante', 'bateria', 'voltaje:bateria_gigante', 'goal', ('Pila de las grandes', 'A Really Big Battery'),
     ('Fabrica el controlador de una batería gigante', 'Craft a giant battery controller')),
    ('torre_solar', 'solar', 'voltaje:heliostato', 'task', ('Espejito, espejito', 'Mirror, Mirror'),
     ('Fabrica un heliostato para tu torre solar', 'Craft a heliostat for your solar tower')),
    ('aerogenerador', 'turbina', 'voltaje:gondola_aerogenerador', 'task', ('Lo que el viento se llevó', 'Gone with the Wind'),
     ('Fabrica la góndola de un aerogenerador', 'Craft a wind turbine nacelle')),
    ('presa', 'turbina', 'voltaje:controlador_presa', 'goal', ('Castor industrial', 'Industrial Beaver'),
     ('Fabrica el controlador de una presa', 'Craft a dam controller')),
    ('fundicion', 'acero', 'voltaje:fundicion', 'task', ('Metal líquido', 'Liquid Metal'),
     ('Fabrica una fundición industrial', 'Craft an industrial smeltery')),
    ('antimateria', 'reactor', 'voltaje:antimateria', 'challenge', ('Lo contrario de todo', 'The Opposite of Everything'),
     ('Consigue antimateria con el acelerador de partículas', 'Get antimatter from the particle accelerator')),
    ('tesla_gigante', 'cable', 'voltaje:bobina_tesla_gigante', 'goal', ('Nikola estaría orgulloso', 'Nikola Would Be Proud'),
     ('Fabrica una bobina Tesla gigante', 'Craft a giant Tesla coil')),
    ('cupula', 'escudo', 'voltaje:generador_cupula', 'challenge', ('Nadie pasa', 'None Shall Pass'),
     ('Fabrica un generador de cúpula de fuerza', 'Craft a force dome generator')),
    ('petroleo', 'root', 'voltaje:bomba_petroleo', 'task', ('Oro negro', 'Black Gold'),
     ('Fabrica una bomba de petróleo', 'Craft an oil pumpjack')),
    ('plastico', 'petroleo', 'voltaje:plastico', 'goal', ('Fantástico plástico', 'Fantastic Plastic'),
     ('Consigue plástico en la torre de destilación', 'Get plastic from the distillation tower')),
    ('proyector', 'root', 'voltaje:proyector_planos', 'task', ('Instrucciones de montaje', 'Assembly Instructions'),
     ('Fabrica un proyector de planos', 'Craft a blueprint projector')),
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
    'block.voltaje.bateria_gigante': ('Controlador de batería gigante', 'Giant Battery Controller'),
    'block.voltaje.bateria_gigante_carcasa': ('Carcasa de batería gigante', 'Giant Battery Casing'),
    'block.voltaje.bateria_gigante_cristal': ('Cristal de batería gigante', 'Giant Battery Glass'),
    'block.voltaje.bateria_gigante_puerto': ('Puerto de batería gigante', 'Giant Battery Port'),
    'block.voltaje.celda_bateria': ('Celda de batería', 'Battery Cell'),
    'block.voltaje.celda_antimateria': ('Celda de antimateria', 'Antimatter Cell'),
    'block.voltaje.receptor_solar': ('Receptor solar', 'Solar Receiver'),
    'block.voltaje.heliostato': ('Heliostato', 'Heliostat'),
    'block.voltaje.mastil_aerogenerador': ('Mástil de aerogenerador', 'Wind Turbine Mast'),
    'block.voltaje.gondola_aerogenerador': ('Góndola de aerogenerador', 'Wind Turbine Nacelle'),
    'block.voltaje.controlador_presa': ('Controlador de presa', 'Dam Controller'),
    'block.voltaje.muro_presa': ('Muro de presa', 'Dam Wall'),
    'block.voltaje.compuerta_presa': ('Compuerta de presa', 'Dam Sluice Gate'),
    'block.voltaje.fundicion': ('Fundición industrial', 'Industrial Smeltery'),
    'block.voltaje.carcasa_fundicion': ('Carcasa de fundición', 'Smeltery Casing'),
    'block.voltaje.mesa_colada': ('Mesa de colada', 'Casting Table'),
    'block.voltaje.iman_acelerador': ('Imán del acelerador', 'Accelerator Magnet'),
    'block.voltaje.inyector_acelerador': ('Inyector del acelerador de partículas', 'Particle Accelerator Injector'),
    'block.voltaje.bobina_tesla_gigante': ('Base de bobina Tesla gigante', 'Giant Tesla Coil Base'),
    'block.voltaje.espira_tesla': ('Espira Tesla', 'Tesla Coil Winding'),
    'block.voltaje.toroide_tesla': ('Toroide Tesla', 'Tesla Toroid'),
    'block.voltaje.generador_cupula': ('Generador de cúpula de fuerza', 'Force Dome Generator'),
    'block.voltaje.amplificador_cupula': ('Amplificador de cúpula', 'Dome Amplifier'),
    'block.voltaje.bomba_petroleo': ('Bomba de petróleo', 'Oil Pumpjack'),
    'block.voltaje.torre_destilacion': ('Torre de destilación', 'Distillation Tower'),
    'block.voltaje.seccion_destilacion': ('Sección de destilación', 'Distillation Section'),
    'block.voltaje.generador_gasolina': ('Generador de gasolina', 'Gasoline Generator'),
    'block.voltaje.proyector_planos': ('Proyector de planos', 'Blueprint Projector'),
    'item.voltaje.antimateria': ('Antimateria', 'Antimatter'),
    'item.voltaje.plastico': ('Plástico', 'Plastic'),
    'fluid_type.voltaje.hierro_fundido': ('Hierro fundido', 'Molten Iron'),
    'fluid_type.voltaje.oro_fundido': ('Oro fundido', 'Molten Gold'),
    'fluid_type.voltaje.cobre_fundido': ('Cobre fundido', 'Molten Copper'),
    'fluid_type.voltaje.zinc_fundido': ('Zinc fundido', 'Molten Zinc'),
    'fluid_type.voltaje.acero_fundido': ('Acero fundido', 'Molten Steel'),
    'fluid_type.voltaje.laton_fundido': ('Latón fundido', 'Molten Brass'),
    'fluid_type.voltaje.petroleo': ('Petróleo', 'Crude Oil'),
    'fluid_type.voltaje.gasolina': ('Gasolina', 'Gasoline'),
}
for (lid, _, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

PONDER = {
    'reactor': (
        ('El reactor de fusión', 'The fusion reactor'),
        [('El Reactor de fusión es un cubo hueco de 3x3x3 hecho de Carcasa del reactor (o Cristal del reactor)',
          'The Fusion Reactor is a hollow 3x3x3 cube made of Reactor Casing (or Reactor Glass)'),
         ('En el centro de una cara va el Controlador, mirando hacia fuera. El hueco del centro tiene que quedar vacío',
          'The Controller goes in the middle of one face, facing out. The hole in the middle must stay empty'),
         ('Al montarse bien, todos sus bloques cambian de aspecto y se ven como una sola máquina grande',
          'Once built correctly, all its blocks change look and appear as one big machine'),
         ('Para encenderlo necesita una chispa: 1.000.000 FE guardados, que le llegan por cables a cualquier carcasa',
          'To start it needs a spark: 1,000,000 FE stored, which reaches it through cables on any casing'),
         ('El hidrógeno entra por la carcasa: de un Electrolizador pegado o con tuberías de Create',
          'Hydrogen goes in through the casing: from an Electrolyzer next to it or with Create pipes'),
         ('Encendido quema 20 mB de hidrógeno por tick y da 4.000 FE/t, que salen por todos sus lados a cables y máquinas',
          'Running, it burns 20 mB of hydrogen per tick and gives 4,000 FE/t, which goes out of all its sides to cables and machines'),
         ('Si se queda sin hidrógeno o le llega una señal de redstone, se apaga y hay que darle la chispa otra vez',
          'If it runs out of hydrogen or gets a redstone signal, it stops and needs the spark again')]),
    'bateria_gigante': (
        ('Guardar muchísima energía: la Batería gigante', 'Storing loads of energy: the Giant Battery'),
        [('La Batería gigante es una caja hueca de 3x3x3 hasta 9x9x9 hecha de Carcasa, Cristal y Puertos',
          'The Giant Battery is a hollow box from 3x3x3 up to 9x9x9 made of Casing, Glass and Ports'),
         ('El Controlador va en una de las paredes, mirando hacia fuera. Al montarse, toda la caja se ve como una sola batería',
          'The Controller goes in one of the walls, facing out. Once built, the whole box looks like a single battery'),
         ('Dentro van las Celdas: cada Celda de batería guarda 4.000.000 FE y cada Celda de antimateria 64.000.000 FE',
          'Cells go inside: each Battery Cell stores 4,000,000 FE and each Antimatter Cell 64,000,000 FE'),
         ('La energía entra y sale por los Puertos. Clic derecho en un puerto lo cambia entre meter y sacar (hasta 1.000.000 FE/t)',
          'Energy goes in and out through the Ports. Right-click a port to switch between input and output (up to 1,000,000 FE/t)'),
         ('La pantalla del controlador enseña la carga. Si rompes el controlador, la energía se queda guardada en él',
          'The controller screen shows the charge. If you break the controller, the energy stays stored in it')]),
    'torre_solar': (
        ('Concentrar el sol: la Torre solar', 'Concentrating sunlight: the Solar Tower'),
        [('Pon el Receptor solar en alto, encima de una torre', 'Put the Solar Receiver up high, on top of a tower'),
         ('Los Heliostatos giran sus espejos para mandarle la luz del sol al receptor que tengan cerca y más alto (hasta 16 bloques)',
          'Heliostats turn their mirrors to bounce sunlight to the nearest receiver that is higher up (up to 16 blocks)'),
         ('Necesitan ver el cielo y el receptor, de día y sin lluvia. Cada espejo da 40 FE/t (hasta 64 espejos)',
          'They need to see the sky and the receiver, by day and without rain. Each mirror gives 40 FE/t (up to 64 mirrors)'),
         ('La energía sale del receptor hacia los bloques que tenga pegados',
          'Energy comes out of the receiver into the blocks touching it')]),
    'aerogenerador': (
        ('Energía del viento: el Aerogenerador', 'Wind power: the Wind Turbine'),
        [('Apila al menos 8 Mástiles de aerogenerador y pon la Góndola arriba del todo',
          'Stack at least 8 Wind Turbine Masts and put the Nacelle on the very top'),
         ('Las aspas miden 6 bloques: delante de la góndola tiene que haber sitio libre',
          'The blades are 6 blocks long: there must be free space in front of the nacelle'),
         ('Cuanto más alto, más energía (hasta 600 FE/t a la altura 160). Con lluvia o tormenta da todavía más',
          'The higher, the more energy (up to 600 FE/t at height 160). Rain or thunderstorms give even more'),
         ('El mástil hace de cable: la energía baja por él hasta lo que pongas pegado abajo',
          'The mast works as a cable: energy goes down it to whatever you put next to the bottom')]),
    'presa': (
        ('Energía del agua embalsada: la Presa', 'Energy from stored water: the Dam'),
        [('La Presa es un muro plano de 3x3 hasta 15x15 hecho de Muro de presa, con al menos una Compuerta',
          'The Dam is a flat wall from 3x3 up to 15x15 made of Dam Wall, with at least one Sluice Gate'),
         ('El Controlador va metido en el muro, mirando hacia donde sale el agua. Al montarse, el muro se ve como una sola presa',
          'The Controller goes inside the wall, facing where the water comes out. Once built, the wall looks like a single dam'),
         ('Detrás tiene que haber agua quieta (fuentes). Cada compuerta da 10 FE/t por cada bloque de agua que tenga detrás hacia arriba',
          'There must be still water (sources) behind it. Each gate gives 10 FE/t for every block of water stacked behind it'),
         ('Delante de las compuertas tiene que haber sitio libre. La energía sale por delante del controlador',
          'There must be free space in front of the gates. Energy comes out of the front of the controller')]),
    'fundicion': (
        ('Fundir metal: la Fundición industrial', 'Melting metal: the Industrial Smeltery'),
        [('La Fundición es un cubo hueco de 3x3x3 de Carcasa de fundición, con el Controlador en el centro de una cara',
          'The Smeltery is a hollow 3x3x3 cube of Smeltery Casing, with the Controller in the middle of one face'),
         ('Mete minerales, metal en bruto, lingotes, pepitas o bloques de hierro, oro, cobre, zinc, acero o latón (clic derecho o con tolvas)',
          'Put in ores, raw metal, ingots, nuggets or blocks of iron, gold, copper, zinc, steel or brass (right-click or with hoppers)'),
         ('Los funde con 200 FE/t. Los minerales dan el doble de metal. Cobre y zinc se mezclan en latón, y hierro con carbón da acero',
          'It melts them with 200 FE/t. Ores give double metal. Copper and zinc mix into brass, and iron with coal makes steel'),
         ('Pon una Mesa de colada pegada a la fundición: el metal cae en ella y se enfría en lingotes',
          'Put a Casting Table next to the smeltery: the metal pours into it and cools into ingots'),
         ('Los lingotes caen al cofre de debajo de la mesa, o los coges con clic derecho',
          'Ingots drop into the chest under the table, or you take them with right-click')]),
    'acelerador': (
        ('Hacer antimateria: el Acelerador de partículas', 'Making antimatter: the Particle Accelerator'),
        [('Haz un anillo cerrado y plano de Imanes del acelerador (de 16 a 256 bloques) que pase por el Inyector',
          'Build a closed, flat ring of Accelerator Magnets (16 to 256 blocks) that goes through the Injector'),
         ('Clic derecho en el inyector para comprobar el anillo. Los imanes se unen en un tubo',
          'Right-click the injector to check the ring. The magnets join into a tube'),
         ('Con 4.000 FE/t las partículas dan vueltas. Cuanto más grande el anillo, antes sale la Antimateria',
          'With 4,000 FE/t the particles go round. The bigger the ring, the sooner Antimatter comes out'),
         ('La antimateria sale a un cofre pegado al inyector, o la coges con clic derecho',
          'Antimatter goes into a chest next to the injector, or you take it with right-click')]),
    'tesla_gigante': (
        ('Rayos por todas partes: la Bobina Tesla gigante', 'Lightning everywhere: the Giant Tesla Coil'),
        [('Pon la Base, encima al menos 3 Espiras Tesla y arriba del todo el Toroide',
          'Put the Base, at least 3 Tesla Windings on top and the Toroid at the very top'),
         ('Cada espira más le da 4 bloques de alcance (8 + 4 por espira, hasta 8 espiras)',
          'Each extra winding adds 4 blocks of range (8 + 4 per winding, up to 8 windings)'),
         ('Lanza rayos a los monstruos cercanos (2.000 FE por rayo) y carga los objetos con energía de los jugadores',
          'It zaps nearby monsters (2,000 FE per bolt) and charges the energy items of players'),
         ('Con una señal de redstone se apaga', 'A redstone signal turns it off')]),
    'cupula': (
        ('Protegerlo todo: la Cúpula de fuerza', 'Protecting everything: the Force Dome'),
        [('El Generador de cúpula crea una cúpula azul que echa a los monstruos y para las flechas y bolas de fuego',
          'The Dome Generator creates a blue dome that pushes monsters out and stops arrows and fireballs'),
         ('Mide 8 bloques de radio. Cada Amplificador pegado alrededor (en la misma altura) suma 2 bloques, hasta 8 amplificadores',
          'It has a radius of 8 blocks. Each Amplifier around it (at the same height) adds 2 blocks, up to 8 amplifiers'),
         ('Gasta 10 FE/t por cada bloque de radio. Sin energía o con redstone se apaga',
          'It uses 10 FE/t per block of radius. Without energy or with redstone it turns off')]),
    'petroleo': (
        ('Del petróleo a la gasolina', 'From crude oil to gasoline'),
        [('La Bomba de petróleo saca petróleo del suelo (40 FE/t). Clic derecho dice cuánto hay en ese chunk: en algunos no hay nada',
          'The Oil Pumpjack pulls crude oil from the ground (40 FE/t). Right-click tells how much there is in that chunk: some have none'),
         ('El petróleo pasa a la Torre de destilación: la base con 2 a 6 Secciones encima',
          'The oil goes into the Distillation Tower: the base with 2 to 6 Sections on top'),
         ('Cada sección destila 5 mB por tick. Sale Gasolina, y cada 1.000 mB de petróleo también un Plástico',
          'Each section distills 5 mB per tick. Gasoline comes out, and every 1,000 mB of oil also a piece of Plastic'),
         ('El Generador de gasolina la quema: 2 mB por tick dan 300 FE/t',
          'The Gasoline Generator burns it: 2 mB per tick gives 300 FE/t')]),
    'proyector': (
        ('Construir sin equivocarse: el Proyector de planos', 'Building without mistakes: the Blueprint Projector'),
        [('El Proyector de planos dibuja delante un holograma del multibloque que elijas',
          'The Blueprint Projector draws a hologram of the multiblock you choose in front of it'),
         ('Clic derecho cambia de plano (reactor, batería, fundición, presa, acelerador...). Agachado + clic derecho lo apaga',
          'Right-click changes the blueprint (reactor, battery, smeltery, dam, accelerator...). Sneak + right-click turns it off'),
         ('Cada bloque que falta sale en azul, y en rojo si hay algo estorbando. Al ponerlo bien, desaparece del holograma',
          'Every missing block shows in blue, and in red if something is in the way. Once placed correctly, it disappears from the hologram')]),
}

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    p = os.path.join(LANG, archivo)
    d = json.load(open(p, encoding='utf-8'))
    for k, v in NOMBRES.items():
        d[k] = v[idx]
    for sid, (titulo, textos) in PONDER.items():
        for k in [k for k in d if k.startswith(f'voltaje.ponder.{sid}.text_')]:
            del d[k]
        d[f'voltaje.ponder.{sid}.header'] = titulo[idx]
        for i, t in enumerate(textos):
            d[f'voltaje.ponder.{sid}.text_{i + 1}'] = t[idx]
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')

if __name__ == '__main__':
    print('hecho')

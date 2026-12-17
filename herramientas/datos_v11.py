"""Datos de la v0.11.0: botín, etiquetas, recetas y traducciones (con los textos de Ponder).
    python3 herramientas/datos_v11.py
"""
import json, os
from datos_v10 import escribir, anadir_tag, bloque_simple, I, LANG  # al importarse vuelve a escribir lo de la v0.10

BLOQUES = ['rail_ascensor', 'motor_ascensor', 'sensor_piso', 'botonera', 'reactor_controlador', 'reactor_carcasa',
           'reactor_cristal', 'invernadero', 'reciclador', 'escudo', 'terminal']

for n in BLOQUES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))
anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in BLOQUES])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', ['voltaje:reactor_controlador', 'voltaje:reactor_carcasa',
                                                         'voltaje:reactor_cristal'])
anadir_tag('minecraft/tags/item/swords.json', ['voltaje:espada_electrica'])
anadir_tag('minecraft/tags/item/sword_enchantable.json', ['voltaje:espada_electrica'])
anadir_tag('minecraft/tags/item/sharp_weapon_enchantable.json', ['voltaje:espada_electrica'])
anadir_tag('minecraft/tags/item/weapon_enchantable.json', ['voltaje:espada_electrica'])


def forma(nombre, patron, clave, cat='redstone', n=1):
    escribir(f'voltaje/recipe/{nombre}.json', {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron,
                                               'key': {k: I(v) for k, v in clave.items()},
                                               'result': {'id': f'voltaje:{nombre}', 'count': n}})


CIR, BOB = 'voltaje:circuito', 'voltaje:bobina_cobre'
LAT, HIE, DURA = 'create:brass_sheet', 'create:iron_sheet', 'create:sturdy_sheet'
LIT = '#c:ingots/litio'

forma('mejora_velocidad', ['SRS', 'RXR', 'SRS'], {'S': LAT, 'R': 'minecraft:redstone', 'X': 'create:precision_mechanism'}, 'misc')
forma('mejora_area', ['STS', 'TXT', 'STS'], {'S': LAT, 'T': 'create:electron_tube', 'X': CIR}, 'misc')
forma('mejora_eficiencia', ['SLS', 'LXL', 'SLS'], {'S': LAT, 'L': LIT, 'X': CIR}, 'misc')
forma('espada_electrica', ['B', 'S', 'P'], {'B': BOB, 'S': 'minecraft:diamond_sword', 'P': 'voltaje:bateria_portatil'}, 'equipment')
forma('radar_minerales', ['SAS', 'GXG', 'SPS'], {'S': HIE, 'A': 'minecraft:compass', 'G': 'minecraft:glass_pane', 'X': CIR,
                                                  'P': 'voltaje:bateria_portatil'}, 'equipment')
forma('iman_bolsillo', ['I I', 'I I', 'BPB'], {'I': 'minecraft:iron_ingot', 'B': BOB, 'P': 'voltaje:bateria_portatil'}, 'equipment')
forma('caja_chatarra', ['CCC', 'CCC', 'CCC'], {'C': 'voltaje:chatarra'}, 'misc')
forma('rail_ascensor', ['S S', 'SCS', 'S S'], {'S': HIE, 'C': 'create:cogwheel'}, n=8)
forma('motor_ascensor', ['SBS', 'GMG', 'SXS'], {'S': HIE, 'B': BOB, 'G': 'create:large_cogwheel', 'M': 'voltaje:motor_electrico',
                                                 'X': CIR})
forma('sensor_piso', ['SRS', 'SOS', 'SRS'], {'S': HIE, 'R': 'minecraft:redstone', 'O': 'minecraft:observer'}, n=2)
forma('botonera', ['SB', 'SB'], {'S': HIE, 'B': 'minecraft:stone_button'})
forma('reactor_carcasa', ['SOS', 'OLO', 'SOS'], {'S': DURA, 'O': 'minecraft:obsidian', 'L': LIT}, n=4)
forma('reactor_cristal', ['SGS', 'GOG', 'SGS'], {'S': DURA, 'G': 'create:framed_glass', 'O': 'minecraft:obsidian'}, n=4)
forma('reactor_controlador', ['SXS', 'BCB', 'SDS'], {'S': DURA, 'X': CIR, 'B': BOB, 'C': 'voltaje:reactor_carcasa',
                                                      'D': 'voltaje:bateria_litio'})
forma('invernadero', ['GLG', 'BCB', 'SXS'], {'G': 'minecraft:glass', 'L': 'voltaje:lampara_electrica', 'B': 'minecraft:bone_block',
                                              'C': 'create:andesite_casing', 'S': HIE, 'X': CIR})
forma('reciclador', ['SHS', 'BTB', 'SXS'], {'S': HIE, 'H': 'minecraft:hopper', 'B': BOB, 'T': 'voltaje:trituradora', 'X': CIR})
forma('escudo', ['SES', 'BTB', 'SXS'], {'S': LAT, 'E': 'minecraft:ender_eye', 'B': BOB, 'T': 'voltaje:bobina_tesla', 'X': CIR})
forma('terminal', ['SGS', 'SXS', 'SCS'], {'S': HIE, 'G': 'minecraft:glass_pane', 'X': CIR, 'C': 'voltaje:cable'})

NOMBRES = {
    'item.voltaje.mejora_velocidad': ('Mejora de velocidad', 'Speed Upgrade'),
    'item.voltaje.mejora_area': ('Mejora de área', 'Area Upgrade'),
    'item.voltaje.mejora_eficiencia': ('Mejora de eficiencia', 'Efficiency Upgrade'),
    'item.voltaje.espada_electrica': ('Espada eléctrica', 'Electric Sword'),
    'item.voltaje.radar_minerales': ('Radar de minerales', 'Ore Radar'),
    'item.voltaje.iman_bolsillo': ('Imán de bolsillo', 'Pocket Magnet'),
    'item.voltaje.chatarra': ('Chatarra', 'Scrap'),
    'item.voltaje.caja_chatarra': ('Caja de chatarra', 'Scrap Box'),
    'block.voltaje.rail_ascensor': ('Raíl de ascensor', 'Elevator Rail'),
    'block.voltaje.motor_ascensor': ('Motor de ascensor', 'Elevator Motor'),
    'block.voltaje.sensor_piso': ('Sensor de piso', 'Floor Sensor'),
    'block.voltaje.botonera': ('Botonera de ascensor', 'Elevator Panel'),
    'block.voltaje.reactor_controlador': ('Controlador del reactor de fusión', 'Fusion Reactor Controller'),
    'block.voltaje.reactor_carcasa': ('Carcasa del reactor', 'Reactor Casing'),
    'block.voltaje.reactor_cristal': ('Cristal del reactor', 'Reactor Glass'),
    'block.voltaje.invernadero': ('Invernadero eléctrico', 'Electric Greenhouse'),
    'block.voltaje.reciclador': ('Reciclador', 'Recycler'),
    'block.voltaje.escudo': ('Escudo de energía', 'Energy Shield'),
    'block.voltaje.terminal': ('Terminal de energía', 'Energy Terminal'),
    'entity.voltaje.ascensor': ('Ascensor', 'Elevator'),
}

PONDER = {
    'ascensor': (
        ('Montar un ascensor', 'Building an elevator'),
        [('Pon el Raíl de ascensor en una pared, de abajo arriba, por toda la altura que tenga que subir',
          'Place the Elevator Rail on a wall, bottom to top, along the whole height it has to climb'),
         ('Delante del raíl va el Motor de ascensor, y a su alrededor se monta la cabina',
          'The Elevator Motor goes in front of the rail, and the cabin is built around it'),
         ('Une la cabina al motor con el Pegamento de Create: todo lo pegado viaja con el motor arriba y abajo',
          'Attach the cabin to the motor with Create Super Glue: everything glued travels up and down with the motor'),
         ('En cada piso pon un Sensor de piso al lado del raíl, a la altura a la que tiene que parar el motor',
          'On each floor place a Floor Sensor next to the rail, at the height where the motor must stop'),
         ('Un botón, una palanca o cualquier señal de redstone en el sensor llama al ascensor a ese piso',
          'A button, a lever or any redstone signal on the sensor calls the elevator to that floor'),
         ('Al llegar, el sensor de ese piso da señal de redstone: sirve para abrir puertas o encender luces',
          'On arrival, that floor sensor emits a redstone signal: use it to open doors or turn on lights'),
         ('En la cabina va la Botonera: clic derecho sube un piso y agachado + clic derecho baja uno',
          'The Elevator Panel goes in the cabin: right-click goes up a floor, sneak + right-click goes down one'),
         ('Cada viaje gasta 500 FE más 50 FE por bloque. El motor se recarga por cable mientras está parado',
          'Each trip uses 500 FE plus 50 FE per block. The motor recharges through cables while parked')]),
    'reactor': (
        ('El reactor de fusión', 'The fusion reactor'),
        [('El Reactor de fusión es un cubo hueco de 3x3x3 hecho de Carcasa del reactor (o Cristal del reactor)',
          'The Fusion Reactor is a hollow 3x3x3 cube made of Reactor Casing (or Reactor Glass)'),
         ('En el centro de una cara va el Controlador, mirando hacia fuera. El hueco del centro tiene que quedar vacío',
          'The Controller goes in the centre of one face, facing outwards. The middle space must stay empty'),
         ('Para encenderlo necesita una chispa: 1.000.000 FE guardados, que le llegan por cables a cualquier carcasa',
          'It needs a spark to ignite: 1,000,000 FE stored, delivered by cables to any casing'),
         ('El hidrógeno entra por la carcasa: de un Electrolizador pegado o con tuberías de Create',
          'Hydrogen goes in through the casing: from an attached Electrolyzer or with Create pipes'),
         ('Encendido quema 20 mB de hidrógeno por tick y da 4.000 FE/t, que salen por todos sus lados a cables y máquinas',
          'While running it burns 20 mB of hydrogen per tick and gives 4,000 FE/t, sent out on every side to cables and machines'),
         ('Si se queda sin hidrógeno o le llega una señal de redstone, se apaga y hay que darle la chispa otra vez',
          'If it runs out of hydrogen or gets a redstone signal it shuts down and needs the spark again')]),
    'invernadero': (
        ('Cultivar con el Invernadero', 'Growing with the Greenhouse'),
        [('El Invernadero eléctrico cultiva sin tierra ni sol: pon semillas, brotes o plantas en sus 3 huecos',
          'The Electric Greenhouse grows without soil or sun: put seeds, saplings or plants in its 3 slots'),
         ('No se gastan: cada 30 segundos da la cosecha de cada una (trigo, zanahorias, calabazas, madera de los brotes...)',
          'They are not used up: every 30 seconds it gives the harvest of each one (wheat, carrots, pumpkins, wood from saplings...)'),
         ('La cosecha va al inventario pegado. Gasta 40 FE/t y acepta mejoras de velocidad y eficiencia',
          'The harvest goes to the attached inventory. It uses 40 FE/t and accepts speed and efficiency upgrades')]),
    'reciclador': (
        ('Reciclar la basura', 'Recycling junk'),
        [('El Reciclador se come cualquier objeto que le sobre: tierra, piedra, flechas, carne podrida...',
          'The Recycler eats any item you do not need: dirt, stone, arrows, rotten flesh...'),
         ('De cada objeto hay un 50% de sacar Chatarra. Con 9 de chatarra se fabrica una Caja de chatarra',
          'Each item has a 50% chance to give Scrap. 9 scrap craft a Scrap Box'),
         ('Clic derecho con la Caja de chatarra en la mano para abrirla: sale un material al azar (hierro, cobre, oro... ¡y a veces un diamante!)',
          'Right-click with the Scrap Box in hand to open it: you get a random material (iron, copper, gold... and sometimes a diamond!)')]),
    'escudo': (
        ('Protegerse con el Escudo de energía', 'Staying safe with the Energy Shield'),
        [('Mientras tiene energía, el Escudo de energía no deja que aparezcan monstruos a 16 bloques de él',
          'While powered, the Energy Shield stops monsters from spawning within 16 blocks'),
         ('Y a los que entran los echa a empujones (50 FE cada uno). Encendido gasta 50 FE/t',
          'And it pushes out the ones that walk in (50 FE each). It uses 50 FE/t while on'),
         ('Con mejoras de área llega más lejos. Una señal de redstone lo apaga',
          'Area upgrades make it reach further. A redstone signal turns it off')]),
    'terminal': (
        ('Vigilar la energía con el Terminal', 'Watching your power with the Terminal'),
        [('El Terminal de energía se pone pegado a un cable y te enseña toda esa red',
          'Place the Energy Terminal next to a cable and it shows you that whole network'),
         ('Clic derecho: una pantalla con la carga de las baterías, lo que entra y sale, y cuánto falta para llenarse o vaciarse',
          'Right-click: a screen with the battery charge, what goes in and out, and how long until full or empty'),
         ('Con las gafas de Create también ves el resumen',
          'With Create goggles you also see a summary')]),
    'mejoras': (
        ('Mejoras para las máquinas', 'Machine upgrades'),
        [('Las mejoras se ponen haciendo clic derecho con ellas en una máquina (hasta 4 de cada tipo)',
          'Install upgrades by right-clicking a machine with them (up to 4 of each type)'),
         ('Velocidad: trabaja una vez más por tick. Área: amplía su zona de trabajo. Eficiencia: gasta un 20% menos de energía',
          'Speed: works one more time per tick. Area: enlarges its working area. Efficiency: uses 20% less energy'),
         ('Al romper la máquina recuperas las mejoras. Con las gafas ves cuáles tiene puestas',
          'Breaking the machine gives the upgrades back. Goggles show which ones are installed')]),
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

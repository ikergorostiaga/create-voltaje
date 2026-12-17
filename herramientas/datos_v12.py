"""Datos de la v0.12.0: botín, etiquetas, recetas, logros y traducciones (con los textos de Ponder).
    python3 herramientas/datos_v12.py
"""
import json, os
from datos_v10 import escribir, anadir_tag, bloque_simple, I, LANG  # al importarse vuelve a escribir lo de la v0.10

COLORES = {'white': 'blanco', 'orange': 'naranja', 'magenta': 'magenta', 'light_blue': 'azul_claro', 'yellow': 'amarillo',
           'lime': 'lima', 'pink': 'rosa', 'gray': 'gris', 'light_gray': 'gris_claro', 'cyan': 'cian', 'purple': 'morado',
           'blue': 'azul', 'brown': 'marron', 'green': 'verde', 'red': 'rojo', 'black': 'negro'}
NOMBRE_COLOR = {'blanco': ('blanco', 'White'), 'naranja': ('naranja', 'Orange'), 'magenta': ('magenta', 'Magenta'),
                'azul_claro': ('azul claro', 'Light Blue'), 'amarillo': ('amarillo', 'Yellow'), 'lima': ('lima', 'Lime'),
                'rosa': ('rosa', 'Pink'), 'gris': ('gris', 'Gray'), 'gris_claro': ('gris claro', 'Light Gray'),
                'cian': ('cian', 'Cyan'), 'morado': ('morado', 'Purple'), 'azul': ('azul', 'Blue'), 'marron': ('marrón', 'Brown'),
                'verde': ('verde', 'Green'), 'rojo': ('rojo', 'Red'), 'negro': ('negro', 'Black')}
NEONES = [f'neon_{c}' for c in COLORES.values()]

MAQUINAS = ['horno_arco', 'congelador', 'replicador', 'bloque_acero', 'rele', 'disyuntor', 'torreta_laser', 'plataforma_drones']
for n in MAQUINAS + NEONES:
    escribir(f'voltaje/loot_table/blocks/{n}.json', bloque_simple(n))

anadir_tag('minecraft/tags/block/mineable/pickaxe.json', [f'voltaje:{n}' for n in MAQUINAS])
anadir_tag('minecraft/tags/block/needs_iron_tool.json', ['voltaje:bloque_acero', 'voltaje:torreta_laser', 'voltaje:replicador'])
anadir_tag('minecraft/tags/block/beacon_base_blocks.json', ['voltaje:bloque_acero'])
anadir_tag('c/tags/item/ingots/steel.json', ['voltaje:lingote_acero'])
anadir_tag('c/tags/item/ingots.json', ['#c:ingots/steel'])
anadir_tag('c/tags/item/storage_blocks/steel.json', ['voltaje:bloque_acero'])
anadir_tag('c/tags/block/storage_blocks/steel.json', ['voltaje:bloque_acero'])
anadir_tag('voltaje/tags/block/mineable/multiherramienta.json', ['#minecraft:mineable/pickaxe', '#minecraft:mineable/axe',
                                                                 '#minecraft:mineable/shovel', '#minecraft:mineable/hoe'])
anadir_tag('voltaje/tags/item/neon.json', [f'voltaje:{n}' for n in NEONES])
anadir_tag('minecraft/tags/item/pickaxes.json', ['voltaje:multiherramienta'])
anadir_tag('minecraft/tags/item/axes.json', ['voltaje:multiherramienta'])
anadir_tag('minecraft/tags/item/shovels.json', ['voltaje:multiherramienta'])
anadir_tag('minecraft/tags/item/hoes.json', ['voltaje:multiherramienta'])
anadir_tag('minecraft/tags/item/mining_enchantable.json', ['voltaje:multiherramienta'])

# Lo que el replicador no copia (los de otros mods, opcionales por si no existen)
NO_REPLICABLE = ['voltaje:replicador', 'voltaje:bateria_creativa', 'minecraft:bedrock', 'minecraft:barrier',
                 'minecraft:command_block', 'minecraft:chain_command_block', 'minecraft:repeating_command_block',
                 'minecraft:command_block_minecart', 'minecraft:structure_block', 'minecraft:structure_void', 'minecraft:jigsaw',
                 'minecraft:light', 'minecraft:debug_stick', 'minecraft:knowledge_book', 'minecraft:spawner',
                 'minecraft:trial_spawner', 'minecraft:vault', 'minecraft:end_portal_frame', 'minecraft:reinforced_deepslate']
OPCIONALES = ['create:creative_motor', 'create:creative_fluid_tank', 'create:creative_crate', 'create:creative_blaze_cake',
              'create:handheld_worldshaper']
escribir('voltaje/tags/item/no_replicable.json',
         {'values': NO_REPLICABLE + [{'id': x, 'required': False} for x in OPCIONALES]})


def forma(nombre, patron, clave, cat='redstone', n=1, archivo=None):
    escribir(f'voltaje/recipe/{archivo or nombre}.json', {'type': 'minecraft:crafting_shaped', 'category': cat,
                                                          'pattern': patron, 'key': {k: I(v) for k, v in clave.items()},
                                                          'result': {'id': f'voltaje:{nombre}', 'count': n}})


def sin_forma(nombre, ingredientes, cat='misc', n=1, archivo=None):
    escribir(f'voltaje/recipe/{archivo or nombre}.json', {'type': 'minecraft:crafting_shapeless', 'category': cat,
                                                          'ingredients': [I(v) for v in ingredientes],
                                                          'result': {'id': f'voltaje:{nombre}', 'count': n}})


CIR, BOB, CAB = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:cable'
HIE, LAT = 'create:iron_sheet', 'create:brass_sheet'
ACE = 'voltaje:lingote_acero'

forma('horno_arco', ['SCS', 'BFB', 'SXS'], {'S': HIE, 'C': CAB, 'B': BOB, 'F': 'minecraft:blast_furnace', 'X': CIR})
forma('bloque_acero', ['AAA', 'AAA', 'AAA'], {'A': ACE}, 'building')
sin_forma('lingote_acero', ['voltaje:bloque_acero'], n=9, archivo='lingote_acero_desde_bloque')
forma('rele', ['SRS', 'CBC', 'SSS'], {'S': HIE, 'R': 'minecraft:redstone', 'C': CAB, 'B': BOB}, n=2)
forma('disyuntor', ['SLS', 'CBC', 'SSS'], {'S': HIE, 'L': 'minecraft:lever', 'C': CAB, 'B': BOB}, n=2)
forma('torreta_laser', ['ATA', 'RXR', 'ABA'], {'A': ACE, 'T': 'create:electron_tube', 'R': 'minecraft:redstone_block',
                                               'X': CIR, 'B': 'voltaje:bateria'})
forma('congelador', ['SIS', 'BTB', 'SXS'], {'S': HIE, 'I': 'minecraft:packed_ice', 'B': BOB, 'T': 'create:fluid_tank', 'X': CIR})
forma('replicador', ['AEA', 'PXP', 'ABA'], {'A': ACE, 'E': 'minecraft:nether_star', 'P': 'create:precision_mechanism', 'X': CIR,
                                            'B': 'voltaje:bateria_litio'})
forma('dron', ['PAP', 'AXA', 'PBP'], {'P': 'create:propeller', 'A': ACE, 'X': CIR, 'B': 'voltaje:bateria_portatil'}, 'misc')
forma('plataforma_drones', ['ADA', 'SXS'], {'A': ACE, 'D': 'voltaje:dron', 'S': HIE, 'X': CIR})
forma('multiherramienta', ['TAH', ' S ', ' B '], {'T': 'voltaje:taladro_electrico', 'A': 'minecraft:diamond_axe',
                                                  'H': 'minecraft:diamond_hoe', 'S': ACE, 'B': 'voltaje:bateria_portatil'}, 'equipment')
forma('gancho_electrico', [' AH', ' KA', 'B  '], {'A': ACE, 'H': 'minecraft:tripwire_hook', 'K': BOB,
                                                  'B': 'voltaje:bateria_portatil'}, 'equipment')
for en, es in COLORES.items():
    sin_forma(f'neon_{es}', ['minecraft:glass_pane'] * 4 + ['minecraft:glowstone_dust', f'minecraft:{en}_dye', BOB],
              'building', n=8)
    sin_forma(f'neon_{es}', ['#voltaje:neon', f'minecraft:{en}_dye'], 'building', archivo=f'neon_{es}_tenir')

# ------------------------------------------------------------ logros
LOGROS = [
    # (id, padre, objeto, marco, título es/en, descripción es/en)
    ('root', None, 'voltaje:dinamo', 'task', ('Create: Voltaje', 'Create: Voltaje'),
     ('Fabrica una dínamo: convierte el giro en electricidad', 'Craft a dynamo: turn rotation into electricity')),
    ('cable', 'root', 'voltaje:cable', 'task', ('Bajo tensión', 'Live Wire'),
     ('Fabrica un cable de cobre', 'Craft a copper cable')),
    ('bateria', 'cable', 'voltaje:bateria', 'task', ('Para luego', 'Saving It For Later'),
     ('Guarda energía en una batería', 'Store energy in a battery')),
    ('motor', 'root', 'voltaje:motor_electrico', 'task', ('Al revés también funciona', 'It Works Backwards Too'),
     ('Fabrica un motor eléctrico', 'Craft an electric motor')),
    ('solar', 'cable', 'voltaje:panel_solar', 'task', ('Energía limpia', 'Clean Energy'),
     ('Fabrica un panel solar', 'Craft a solar panel')),
    ('superconductor', 'bateria', 'voltaje:cable_superconductor', 'goal', ('Sin resistencia', 'Zero Resistance'),
     ('Fabrica un cable superconductor', 'Craft a superconductor cable')),
    ('taladro', 'bateria', 'voltaje:taladro_electrico', 'task', ('Agujeros por todas partes', 'Holes Everywhere'),
     ('Fabrica un taladro eléctrico', 'Craft an electric drill')),
    ('jetpack', 'taladro', 'voltaje:jetpack', 'goal', ('Despegue', 'Liftoff'),
     ('Fabrica un jetpack', 'Craft a jetpack')),
    ('litio', 'bateria', 'voltaje:lingote_litio', 'task', ('El metal del futuro', 'Metal of the Future'),
     ('Consigue un lingote de litio', 'Get a lithium ingot')),
    ('acero', 'root', 'voltaje:lingote_acero', 'task', ('Forjado en el arco', 'Forged in the Arc'),
     ('Funde acero en el horno de arco', 'Smelt steel in the arc furnace')),
    ('cosechadora', 'motor', 'voltaje:cosechadora', 'task', ('Granja automática', 'Automatic Farm'),
     ('Fabrica una cosechadora', 'Craft a harvester')),
    ('ascensor', 'motor', 'voltaje:motor_ascensor', 'goal', ('Sube y baja', 'Going Up'),
     ('Fabrica un motor de ascensor', 'Craft an elevator motor')),
    ('electrolizador', 'litio', 'voltaje:electrolizador', 'task', ('H2O', 'H2O'),
     ('Fabrica un electrolizador para sacar hidrógeno del agua', 'Craft an electrolyzer to get hydrogen from water')),
    ('reactor', 'electrolizador', 'voltaje:reactor_controlador', 'challenge', ('Un sol en una caja', 'A Sun in a Box'),
     ('Fabrica el controlador del reactor de fusión', 'Craft the fusion reactor controller')),
    ('torreta', 'acero', 'voltaje:torreta_laser', 'task', ('Defensa automática', 'Automated Defense'),
     ('Fabrica una torreta láser', 'Craft a laser turret')),
    ('drones', 'acero', 'voltaje:plataforma_drones', 'goal', ('Reparto aéreo', 'Air Delivery'),
     ('Fabrica una plataforma de drones', 'Craft a drone pad')),
    ('multiherramienta', 'acero', 'voltaje:multiherramienta', 'goal', ('Todo en uno', 'All in One'),
     ('Fabrica la multiherramienta eléctrica', 'Craft the electric multitool')),
    ('replicador', 'reactor', 'voltaje:replicador', 'challenge', ('Copia exacta', 'Exact Copy'),
     ('Fabrica un replicador', 'Craft a replicator')),
    ('neon', 'cable', '#voltaje:neon', 'task', ('Luces de la ciudad', 'City Lights'),
     ('Fabrica tubos de neón', 'Craft neon tubes')),
    ('escudo', 'torreta', 'voltaje:escudo', 'task', ('Zona segura', 'Safe Zone'),
     ('Fabrica un escudo de energía', 'Craft an energy shield')),
]

for (lid, padre, obj, marco, titulo, desc) in LOGROS:
    icono = 'voltaje:neon_rojo' if obj.startswith('#') else obj
    items = obj if obj.startswith('#') else obj
    d = {}
    if padre:
        d['parent'] = f'voltaje:{padre}'
    d['display'] = {'icon': {'id': icono}, 'title': {'translate': f'advancements.voltaje.{lid}.title'},
                    'description': {'translate': f'advancements.voltaje.{lid}.description'}, 'frame': marco,
                    'show_toast': True, 'announce_to_chat': True, 'hidden': False}
    if not padre:
        d['display']['background'] = 'voltaje:textures/block/terminal_fondo.png'
    d['criteria'] = {'tiene': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': items}]}}}
    d['requirements'] = [['tiene']]
    escribir(f'voltaje/advancement/{lid}.json', d)

NOMBRES = {
    'block.voltaje.horno_arco': ('Horno de arco', 'Arc Furnace'),
    'item.voltaje.lingote_acero': ('Lingote de acero', 'Steel Ingot'),
    'block.voltaje.bloque_acero': ('Bloque de acero', 'Block of Steel'),
    'block.voltaje.rele': ('Relé de cable', 'Cable Relay'),
    'block.voltaje.disyuntor': ('Disyuntor', 'Circuit Breaker'),
    'block.voltaje.torreta_laser': ('Torreta láser', 'Laser Turret'),
    'block.voltaje.congelador': ('Congelador', 'Freezer'),
    'block.voltaje.replicador': ('Replicador', 'Replicator'),
    'block.voltaje.plataforma_drones': ('Plataforma de drones', 'Drone Pad'),
    'item.voltaje.dron': ('Dron de transporte', 'Delivery Drone'),
    'entity.voltaje.dron': ('Dron de transporte', 'Delivery Drone'),
    'item.voltaje.multiherramienta': ('Multiherramienta eléctrica', 'Electric Multitool'),
    'item.voltaje.gancho_electrico': ('Gancho eléctrico', 'Electric Grappling Hook'),
}
for c, (es, en) in NOMBRE_COLOR.items():
    NOMBRES[f'block.voltaje.neon_{c}'] = (f'Tubo de neón {es}', f'{en} Neon Tube')
for (lid, _, _, _, titulo, desc) in LOGROS:
    NOMBRES[f'advancements.voltaje.{lid}.title'] = titulo
    NOMBRES[f'advancements.voltaje.{lid}.description'] = desc

PONDER = {
    'horno_arco': (
        ('Hacer acero en el Horno de arco', 'Making steel in the Arc Furnace'),
        [('El Horno de arco funde hierro con carbón usando un arco eléctrico', 'The Arc Furnace melts iron with coal using an electric arc'),
         ('Arriba va el lingote de hierro y abajo el carbón (o carbón vegetal). Cada pareja da un Lingote de acero',
          'Iron ingot goes on top and coal (or charcoal) below. Each pair gives a Steel Ingot'),
         ('Gasta 80 FE/t y tarda 10 segundos por lingote. Los embudos y tubos meten cada cosa en su hueco',
          'It uses 80 FE/t and takes 10 seconds per ingot. Funnels and pipes put each item in its slot'),
         ('El acero se usa para las máquinas más avanzadas: torreta, replicador, drones...',
          'Steel is used for the most advanced machines: turret, replicator, drones...')]),
    'interruptores': (
        ('Controlar los cables: relé y disyuntor', 'Controlling cables: relay and breaker'),
        [('El Relé y el Disyuntor se ponen en medio de un cable. La energía entra por detrás y sale por delante',
          'The Relay and the Breaker go in the middle of a cable. Energy goes in at the back and out at the front'),
         ('El Relé solo deja pasar la energía mientras le llega una señal de redstone',
          'The Relay only lets energy through while it gets a redstone signal'),
         ('El Disyuntor deja pasar hasta un límite. Clic derecho para cambiarlo (de 100 a 1.000.000 FE/t)',
          'The Breaker lets energy through up to a limit. Right-click to change it (100 to 1,000,000 FE/t)'),
         ('Si se le pide más que el límite durante 2 segundos, salta y corta. Clic derecho para rearmarlo',
          'If more than the limit is asked for 2 seconds, it trips and cuts the power. Right-click to reset it')]),
    'torreta': (
        ('Defenderse con la Torreta láser', 'Defending with the Laser Turret'),
        [('La Torreta láser dispara a los monstruos que ve a menos de 16 bloques',
          'The Laser Turret shoots monsters it can see within 16 blocks'),
         ('Cada disparo gasta 400 FE y quita 3 corazones. Nunca dispara a jugadores ni animales',
          'Each shot uses 400 FE and deals 3 hearts. It never shoots players or animals'),
         ('Necesita ver al monstruo: las paredes la tapan. Con una señal de redstone se apaga',
          'It needs to see the monster: walls block it. A redstone signal turns it off')]),
    'congelador': (
        ('Hacer hielo con el Congelador', 'Making ice with the Freezer'),
        [('El Congelador hace hielo con agua: de una fuente de agua pegada o por tuberías de Create',
          'The Freezer makes ice from water: from an attached water source or through Create pipes'),
         ('Lo que pongas en su hueco lo congela más: hielo → hielo compacto → hielo azul',
          'Whatever you put in its slot gets frozen further: ice → packed ice → blue ice'),
         ('También: cubo de agua → cubo de nieve en polvo, bola de nieve → bloque de nieve y cubo de lava → obsidiana',
          'Also: water bucket → powder snow bucket, snowball → snow block and lava bucket → obsidian')]),
    'replicador': (
        ('Copiar objetos con el Replicador', 'Copying items with the Replicator'),
        [('El Replicador copia el objeto de su hueco de muestra, que no se gasta',
          'The Replicator copies the item in its sample slot, which is not used up'),
         ('Cada copia de un objeto normal cuesta 500.000 FE. Los raros cuestan 4, 10 o 40 veces más',
          'Each copy of a normal item costs 500,000 FE. Rare ones cost 4, 10 or 40 times more'),
         ('Copia el objeto limpio: sin encantamientos ni contenido. Lo creativo no se puede copiar',
          'It copies the plain item: no enchantments or contents. Creative items cannot be copied')]),
    'drones': (
        ('Repartir con Drones de transporte', 'Delivering with Drones'),
        [('Pon una Plataforma de drones emisora (luz roja) al lado de un cofre con lo que quieras mandar',
          'Place a sending Drone Pad (red light) next to a chest with what you want to send'),
         ('Y una receptora (luz verde) donde lo quieras recibir. Agachado + clic derecho cambia entre las dos',
          'And a receiving one (green light) where you want it. Sneak + right-click switches between them'),
         ('Las dos tienen que estar en el mismo canal: clic derecho para cambiarlo (1 a 16)',
          'Both must be on the same channel: right-click to change it (1 to 16)'),
         ('Un dron sale volando con hasta 64 objetos, los deja en la receptora y vuelve. Cuesta 200 FE más 10 FE por bloque',
          'A drone flies off with up to 64 items, drops them at the receiver and comes back. It costs 200 FE plus 10 FE per block')]),
    'neon': (
        ('Decorar con Tubos de neón', 'Decorating with Neon Tubes'),
        [('Los Tubos de neón se encienden con energía: 1 FE/t cada uno',
          'Neon Tubes light up with energy: 1 FE/t each'),
         ('Se pasan la energía de uno a otro, así que un letrero entero se enciende con un solo cable',
          'They pass energy to each other, so a whole sign lights up with a single cable'),
         ('Hay 16 colores, y un tubo se puede teñir de otro color en la mesa de trabajo',
          'There are 16 colours, and a tube can be re-dyed at the crafting table')]),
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

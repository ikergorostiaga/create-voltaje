"""Datos de Voltaje: Cromo: recetas, botín, etiquetas, logros y traducciones (con los textos de Ponder, que se leen de CromoPonderScenes.java para
que sean iguales).   python3 herramientas/datos_cromo.py
"""
import json
import os
import re

MOD = 'voltaje_cromo'
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'cromo', 'src', 'main')
DATA = os.path.join(BASE, 'resources', 'data')
LANG = os.path.join(BASE, 'resources', 'assets', MOD, 'lang')
JAVA = os.path.join(BASE, 'java', 'com', 'voltaje', 'cromo')
os.makedirs(LANG, exist_ok=True)


def escribir(ruta, d):
    p = os.path.join(DATA, ruta)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def etiqueta(ruta, *valores):
    escribir(ruta, {'values': list(valores)})


def P(n):
    return f'{MOD}:{n}'


def I(v):
    return {'tag': v[1:]} if v.startswith('#') else {'item': R(v)}


def R(n):
    return n if ':' in n else P(n)


# ------------------------------------------------------------ recetas
def receta(nombre, d):
    escribir(f'{MOD}/recipe/{nombre}.json', d)


def forma(nombre, patron, clave, cat='misc', n=1, archivo=None):
    receta(archivo or nombre, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': patron, 'key': {k: I(v) for k, v in clave.items()},
                               'result': {'id': R(nombre), 'count': n}})


IMPLANTES = ('ojo_nocturno', 'ojo_tactico', 'branquias', 'segundo_corazon', 'digestor', 'nanobots', 'piel_blindada', 'camuflaje', 'columna_bateria', 'piernas_resorte', 'piernas_titanio',
             'cuchillas_mantis', 'brazos_gorila', 'latigo_energia', 'lanzamisiles', 'acelerador', 'berserker', 'cubierta_hackeo')
CIR, BOB, ACE, BAT, DIA = 'voltaje:circuito', 'voltaje:bobina_cobre', 'voltaje:lingote_acero', 'voltaje:bateria_portatil', 'minecraft:diamond'
PL, CH, CP = 'placa_cromo', 'chasis_implante', 'chip_neural'
CC = {'C': CH, 'X': CP}

receta('lingote_cromo', {'type': 'create:mixing', 'heat_requirement': 'heated', 'ingredients': [I(ACE), I(ACE), I('minecraft:quartz')], 'results': [{'id': P('lingote_cromo'), 'count': 2}]})
receta('placa_cromo', {'type': 'create:pressing', 'ingredients': [I('#c:ingots/chromium')], 'results': [{'id': P('placa_cromo')}]})
forma('bloque_cromo', ['LLL', 'LLL', 'LLL'], {'L': '#c:ingots/chromium'}, 'building')
receta('lingote_cromo_desde_bloque', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I('bloque_cromo')], 'result': {'id': P('lingote_cromo'), 'count': 9}})
forma(CH, [' P ', 'PBP', ' P '], {'P': PL, 'B': BOB})
forma(CP, ['OXO', 'RAR', 'OXO'], {'O': '#c:nuggets/gold', 'X': CIR, 'R': 'minecraft:redstone', 'A': 'minecraft:amethyst_shard'}, n=2)
forma('sillon_operaciones', ['LPB', 'WWA', 'PXP'], {'L': 'minecraft:redstone_lamp', 'P': PL, 'B': 'create:mechanical_arm', 'W': 'minecraft:black_wool', 'A': ACE, 'X': CIR}, 'redstone')
forma('inyector', ['P  ', 'GBG', ' N '], {'P': PL, 'G': 'minecraft:glass', 'B': BAT, 'N': 'minecraft:iron_nugget'}, 'equipment')
forma('ojo_nocturno', [' V ', 'GCG', ' X '], {'V': 'minecraft:golden_carrot', 'G': 'minecraft:glass', **CC}, 'equipment')
forma('ojo_tactico', [' S ', 'ECE', ' X '], {'S': 'minecraft:spyglass', 'E': 'minecraft:ender_eye', **CC}, 'equipment')
forma('branquias', ['BHB', 'KCK', ' X '], {'B': 'minecraft:glass_bottle', 'H': 'create:propeller', 'K': 'minecraft:kelp', **CC}, 'equipment')
forma('segundo_corazon', ['RMR', 'BCB', ' X '], {'R': 'minecraft:redstone_block', 'M': 'minecraft:golden_apple', 'B': BAT, **CC}, 'equipment')
forma('digestor', [' G ', 'MCM', ' X '], {'G': 'minecraft:golden_carrot', 'M': 'create:millstone', **CC}, 'equipment')
forma('nanobots', ['SIS', 'ICI', ' X '], {'S': 'minecraft:glistering_melon_slice', 'I': CIR, **CC}, 'equipment')
forma('piel_blindada', ['PDP', 'PCP', 'PXP'], {'P': PL, 'D': DIA, **CC}, 'equipment')
forma('camuflaje', ['AEA', 'GCG', 'AXA'], {'A': 'minecraft:amethyst_shard', 'E': 'minecraft:ender_pearl', 'G': 'minecraft:tinted_glass', **CC}, 'equipment')
forma('columna_bateria', ['BPB', 'BCB', 'PXP'], {'B': BAT, 'P': PL, **CC}, 'equipment')
forma('piernas_resorte', ['PCP', 'SXS', 'S S'], {'P': 'minecraft:piston', 'S': 'minecraft:slime_ball', **CC}, 'equipment')
forma('piernas_titanio', ['DJD', 'PCP', 'PXP'], {'D': DIA, 'J': 'piernas_resorte', 'P': PL, **CC}, 'equipment')
forma('cuchillas_mantis', ['S S', 'PCP', ' X '], {'S': 'minecraft:diamond_sword', 'P': PL, **CC}, 'equipment')
forma('brazos_gorila', ['PAP', 'BCB', 'PXP'], {'P': PL, 'A': 'minecraft:anvil', 'B': 'minecraft:piston', **CC}, 'equipment')
forma('latigo_energia', ['RLR', 'BCB', ' X '], {'R': 'minecraft:blaze_rod', 'L': 'minecraft:lead', 'B': BAT, **CC}, 'equipment')
forma('lanzamisiles', ['TDT', 'PCP', 'IXI'], {'T': 'minecraft:tnt', 'D': 'minecraft:dispenser', 'P': PL, 'I': CIR, **CC}, 'equipment')
forma('acelerador', ['DKD', 'ECE', 'IXI'], {'D': DIA, 'K': 'minecraft:clock', 'E': 'minecraft:ender_eye', 'I': CIR, **CC}, 'equipment')
forma('berserker', ['ZNZ', 'RCR', 'IXI'], {'Z': 'minecraft:blaze_powder', 'N': 'minecraft:netherite_scrap', 'R': 'minecraft:redstone_block', 'I': CIR, **CC}, 'equipment')
forma('cubierta_hackeo', ['EOE', 'ICI', 'IXI'], {'E': 'minecraft:ender_pearl', 'O': 'minecraft:observer', 'I': CIR, **CC}, 'equipment')
forma('inhibidor', [' P ', 'GMG', ' N '], {'P': PL, 'G': 'minecraft:glass', 'M': 'minecraft:milk_bucket', 'N': 'minecraft:iron_nugget'}, 'equipment', n=4)
forma('firmware_raro', ['LIL', 'IXI', 'LIL'], {'L': 'minecraft:lapis_lazuli', 'I': CIR, 'X': CP})
forma('firmware_legendario', ['GDG', 'NFN', 'GDG'], {'G': 'minecraft:gold_ingot', 'D': DIA, 'N': 'minecraft:netherite_scrap', 'F': 'firmware_raro'})
forma('moto_neon', ['LNP', 'MAP', 'RBR'], {'L': 'minecraft:redstone_lamp', 'N': 'voltaje:neon_magenta', 'P': 'bloque_cromo', 'M': 'voltaje:motor_potente', 'A': 'minecraft:saddle', 'R': 'create:belt_connector', 'B': BAT}, 'equipment')
forma('pistola_inteligente', ['PPE', 'IXB', '  P'], {'P': PL, 'E': 'minecraft:ender_eye', 'I': CIR, 'X': CP, 'B': BAT}, 'equipment')
forma('katana_neon', [' PN', ' PN', 'XB '], {'P': PL, 'N': 'voltaje:neon_cian', 'X': CP, 'B': BAT}, 'equipment')
sueltos = lambda n, *que: receta(n, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [I(x) for x in que], 'result': {'id': P(n), 'count': 1}})
sueltos('contacto', 'minecraft:compass', CP, 'minecraft:paper')
sueltos('contrato', 'minecraft:paper', CP, 'minecraft:red_dye', 'minecraft:iron_sword')
# la ciudad
NEONES = {'cian': 'cyan', 'rosa': 'pink', 'morado': 'purple', 'amarillo': 'yellow', 'verde': 'lime', 'naranja': 'orange', 'rojo': 'red', 'blanco': 'white'}
for n, t in NEONES.items():
    forma(f'luz_neon_{n}', ['GTG', 'TBT', 'GTG'], {'G': 'minecraft:glass', 'T': 'minecraft:glowstone_dust', 'B': f'minecraft:{t}_dye'}, 'building', n=8)
PIEDRA, NEGRO_, PIZ = 'minecraft:gray_concrete', 'minecraft:black_concrete', 'minecraft:deepslate_tiles'
forma('ventana_oficina', ['AVA', 'VLV', 'AVA'], {'A': ACE, 'V': 'minecraft:glass', 'L': 'minecraft:glowstone_dust'}, 'building', n=16)
forma('ventana_vivienda', ['HVH', 'VLV', 'HVH'], {'H': 'hormigon_ciudad', 'V': 'minecraft:glass', 'L': 'minecraft:glowstone_dust'}, 'building', n=8)
forma('ventana_nave', ['HVH', 'VLV', 'HVH'], {'H': 'chapa_oxidada', 'V': 'minecraft:glass', 'L': 'minecraft:glowstone_dust'}, 'building', n=8)
forma('panel_ciudad', ['HH', 'HA'], {'A': ACE, 'H': PIZ}, 'building', n=16)
forma('hormigon_ciudad', ['HG', 'GH'], {'H': PIEDRA, 'G': 'minecraft:gravel'}, 'building', n=8)
forma('chapa_oxidada', ['CIC'], {'C': 'minecraft:copper_ingot', 'I': 'minecraft:iron_ingot'}, 'building', n=12)
forma('acera_ciudad', ['HH', 'HH'], {'H': 'hormigon_ciudad'}, 'building', n=4)
forma('asfalto', ['NGN', 'GNG', 'NGN'], {'N': NEGRO_, 'G': 'minecraft:gravel'}, 'building', n=16)
forma('rejilla_vapor', ['BBB', 'BCB', 'BBB'], {'B': 'minecraft:iron_bars', 'C': 'minecraft:campfire'}, 'building', n=2)
forma('anuncio', ['NVN', 'VXV', 'APA'], {'N': 'voltaje:neon_magenta', 'V': 'minecraft:glass_pane', 'X': CIR, 'A': ACE, 'P': PL}, 'building', n=2)
forma('maquina_bebidas', ['AVA', 'RVX', 'ADA'], {'A': ACE, 'V': 'minecraft:glass_pane', 'R': 'minecraft:red_dye', 'X': CIR, 'D': 'minecraft:dispenser'}, 'redstone')
forma('cajero', ['PVP', 'EXE', 'PHP'], {'P': PL, 'V': 'minecraft:glass_pane', 'E': 'minecraft:emerald', 'X': CP, 'H': 'minecraft:hopper'}, 'redstone')
forma('placa_elevadora', ['PLP', 'FXF', 'PBP'], {'P': PL, 'L': 'luz_neon_cian', 'F': 'minecraft:feather', 'X': CIR, 'B': BOB}, 'redstone', n=2)
forma('telefono', ['PVP', 'PXP', 'PBP'], {'P': PL, 'V': 'minecraft:glass_pane', 'X': CP, 'B': 'minecraft:redstone'}, 'equipment')
forma('paraguas_neon', ['GGG', ' N ', ' I '], {'G': 'minecraft:light_blue_stained_glass_pane', 'N': 'voltaje:neon_cian', 'I': 'minecraft:iron_ingot'}, 'equipment')
sueltos('fideos_neon', 'minecraft:bowl', 'minecraft:wheat', 'minecraft:wheat', 'minecraft:egg', 'minecraft:dried_kelp', 'minecraft:glow_berries')
receta('refresco', {'type': 'minecraft:crafting_shapeless', 'category': 'food', 'ingredients': [I(x) for x in ('minecraft:iron_nugget', 'minecraft:sugar', 'minecraft:sugar', 'minecraft:sweet_berries', 'minecraft:water_bucket')], 'result': {'id': P('refresco'), 'count': 4}})
MOT, CRI = 'voltaje:motor_potente', 'minecraft:glass'
for modelo, patron, clave in ((0, ['PVP', 'MAM', 'BXB'], {'V': CRI, 'A': 'minecraft:saddle'}), (1, ['PVP', 'MAM', 'BXB'], {'V': CRI, 'A': 'minecraft:minecart'}), (2, ['PVP', 'MAM', 'BXB'], {'V': CRI, 'A': 'minecraft:chest_minecart'})):
    receta(f'aerocoche_{modelo}', {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': patron, 'key': {k: I(v) for k, v in {'P': 'bloque_cromo', 'M': MOT, 'B': BAT, 'X': CP, **clave}.items()},
                                   'result': {'id': P('aerocoche'), 'count': 1, 'components': {'voltaje:modo': modelo}}})
# el ciberespacio
TONOS = {'azul': 'cyan', 'roja': 'red', 'ambar': 'orange', 'morada': 'purple'}
for n, t in TONOS.items():
    forma(f'red_{n}', ['NNN', 'NTN', 'NNN'], {'N': NEGRO_, 'T': f'minecraft:{t}_dye'}, 'building', n=8)
    forma(f'luz_red_{n}', ['GRG', 'RVR', 'GRG'], {'G': 'minecraft:glowstone_dust', 'R': f'red_{n}', 'V': 'minecraft:glass'}, 'building', n=4)
forma('cubo_datos', ['NRN', 'RXR', 'NRN'], {'N': NEGRO_, 'R': 'minecraft:redstone', 'X': CIR}, 'building', n=8)
forma('sillon_inmersion', ['PXP', 'LWL', 'BAB'], {'P': PL, 'X': CP, 'L': 'luz_neon_cian', 'W': 'minecraft:black_wool', 'B': BAT, 'A': ACE}, 'redstone')
forma('cubierta', ['PVP', 'XDX', 'BPB'], {'P': PL, 'V': 'minecraft:glass_pane', 'X': CP, 'D': 'disco_datos', 'B': BAT}, 'equipment')
for i in IMPLANTES:
    for de, a in (('comun', 'raro'), ('raro', 'legendario')):
        receta(f'{i}_{a}', {'type': 'minecraft:smithing_transform', 'template': I(f'firmware_{a}'),
                            'base': {'type': 'neoforge:components', 'items': P(i), 'components': {P('calidad'): de}}, 'addition': I(PL),
                            'result': {'id': P(i), 'count': 1, 'components': {P('calidad'): a}}})

# ------------------------------------------------------------ etiquetas y botín
CIUDAD = ['ventana_oficina', 'ventana_vivienda', 'ventana_nave', 'panel_ciudad', 'hormigon_ciudad', 'chapa_oxidada', 'acera_ciudad', 'asfalto', 'rejilla_vapor', 'anuncio', 'maquina_bebidas', 'cajero', 'placa_elevadora']
RED = [*[f'red_{n}' for n in TONOS], *[f'luz_red_{n}' for n in TONOS], 'cubo_datos']
PROGRAMAS = ['filo_datos', 'pulso', 'salto_paquete', 'parche']
DE_LA_RED = ['virus', 'rastreador', 'centinela', 'troyano', 'ancla', 'daemon', 'cuerpo_conectado', 'virus_domesticado']
etiqueta('minecraft/tags/block/mineable/pickaxe.json', P('sillon_operaciones'), P('bloque_cromo'), *[P(n) for n in CIUDAD], P('sillon_inmersion'), *[P(n) for n in RED])
etiqueta('minecraft/tags/block/needs_iron_tool.json', P('bloque_cromo'))
etiqueta('c/tags/item/ingots/chromium.json', P('lingote_cromo'))
etiqueta('c/tags/item/ingots.json', '#c:ingots/chromium')
etiqueta('c/tags/item/plates/chromium.json', P('placa_cromo'))
etiqueta('c/tags/item/plates.json', '#c:plates/chromium')
for t in ('item', 'block'):
    etiqueta(f'c/tags/{t}/storage_blocks/chromium.json', P('bloque_cromo'))
    etiqueta(f'c/tags/{t}/storage_blocks.json', '#c:storage_blocks/chromium')
etiqueta('voltaje/tags/item/no_replicable.json', *[P(i) for i in IMPLANTES], P('firmware_raro'), P('firmware_legendario'), P('contrato'), P('credito'), P('chip_datos'), P('paquete'), P('aerocoche'), P('disco_datos'), P('virus_domesticado'), *[P(n) for n in PROGRAMAS])
etiqueta('voltaje/tags/entity_type/no_atrapable.json', *[P(x) for x in ('voluntario', 'ciberpsicopata', 'jefe_banda', 'cirujano', 'ciudadano', 'agente', 'aerocoche', *DE_LA_RED)])
etiqueta('c/tags/entity_type/bosses.json', P('ciberpsicopata'), P('jefe_banda'), P('daemon'))

suelta = lambda n, *cond: {'type': 'minecraft:block', 'random_sequence': P(f'blocks/{n}'), 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P(n)}],
                                                                                                    'conditions': [{'condition': 'minecraft:survives_explosion'}, *cond]}]}
for n in ['bloque_cromo', *RED, *CIUDAD, *[f'luz_neon_{c}' for c in NEONES]]:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', suelta(n))
escribir(f'{MOD}/loot_table/blocks/sillon_operaciones.json', suelta('sillon_operaciones', {'condition': 'minecraft:block_state_property', 'block': P('sillon_operaciones'), 'properties': {'parte': 'pies'}}))
escribir(f'{MOD}/loot_table/blocks/sillon_inmersion.json', suelta('sillon_inmersion', {'condition': 'minecraft:block_state_property', 'block': P('sillon_inmersion'), 'properties': {'parte': 'pies'}}))

# en los cofres de las ruinas, de vez en cuando
objeto = lambda n, peso, cuantos=None: {'type': 'minecraft:item', 'name': P(n), 'weight': peso, **({'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': cuantos[0], 'max': cuantos[1]}}]} if cuantos else {})}
escribir(f'{MOD}/loot_table/chests/ruinas.json', {'type': 'minecraft:chest', 'random_sequence': P('chests/ruinas'), 'pools': [
    {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.4}], 'entries': [
        objeto('chip_neural', 30, (1, 2)), objeto('placa_cromo', 30, (2, 5)), objeto('chasis_implante', 14), objeto('firmware_raro', 14), objeto('firmware_legendario', 3), objeto('inyector', 6), objeto('inhibidor', 14, (1, 2)),
        *[objeto(i, 1) for i in IMPLANTES]]}]})
RUINAS = [f'minecraft:chests/{n}' for n in ('simple_dungeon', 'abandoned_mineshaft', 'stronghold_corridor', 'stronghold_library', 'ancient_city', 'end_city_treasure', 'bastion_treasure', 'pillager_outpost', 'woodland_mansion',
                                            'trial_chambers/reward', 'ruined_portal')]
RUINAS += [f'voltaje:chests/{n}' for n in ('central_amarilla', 'central_roja', 'central_argos')] + [f'voltaje_espacio:chests/{n}' for n in ('base_lunar', 'colonia_marciana', 'estacion', 'pecio_minero')]
escribir(f'{MOD}/loot_modifiers/ruinas.json', {'type': 'neoforge:add_table', 'table': P('chests/ruinas'),
                                               'conditions': [{'condition': 'minecraft:any_of', 'terms': [{'condition': 'neoforge:loot_table_id', 'loot_table_id': r} for r in RUINAS]}]})
escribir('neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': [P('ruinas')]})

# en la clínica y en las guaridas
M = lambda n, peso, cuantos=None: {**objeto('x', peso, cuantos), 'name': n}
nada = lambda peso: {'type': 'minecraft:empty', 'weight': peso}


def cofre(n, *tandas, en='chests'):
    escribir(f'{MOD}/loot_table/{en}/{n}.json', {'type': 'minecraft:chest', 'random_sequence': P(f'{en}/{n}'), 'pools': [
        {'rolls': t[0] if isinstance(t[0], int) else {'type': 'minecraft:uniform', 'min': t[0][0], 'max': t[0][1]}, 'entries': list(t[1])} for t in tandas]})


cofre('fideos', ((4, 7), [M('minecraft:wheat', 20, (2, 6)), M('minecraft:dried_kelp', 20, (2, 8)), M('minecraft:egg', 14, (1, 4)), M('minecraft:cooked_porkchop', 14, (1, 3)), M('minecraft:mushroom_stew', 8), M('minecraft:bowl', 14, (1, 4)),
                             M('minecraft:cooked_cod', 12, (1, 3)), M('minecraft:emerald', 8, (1, 3))]))
cofre('clinica', ((3, 5), [objeto('chip_neural', 20, (1, 2)), objeto('placa_cromo', 24, (2, 6)), objeto('chasis_implante', 14), objeto('inhibidor', 16, (1, 2)), M('voltaje:circuito', 16, (1, 4)), M('minecraft:emerald', 14, (2, 6)),
                              M('minecraft:golden_apple', 5), M('minecraft:rotten_flesh', 10, (1, 4)), objeto('inyector', 5)]),
      (1, [nada(60), objeto('firmware_raro', 20), *[objeto(i, 1) for i in IMPLANTES]]))
cofre('guarida', ((4, 6), [objeto('placa_cromo', 22, (2, 5)), objeto('chip_neural', 14, (1, 2)), M('minecraft:emerald', 16, (3, 9)), M('voltaje:lingote_acero', 16, (2, 6)), M('voltaje:circuito', 14, (1, 4)), M('minecraft:gold_ingot', 12, (2, 6)),
                              M('minecraft:gunpowder', 10, (2, 6)), M('voltaje:bateria_portatil', 5), objeto('inhibidor', 10), M('minecraft:cooked_beef', 12, (2, 5)), M('minecraft:music_disc_cat', 3), objeto('contacto', 4)]),
      (1, [nada(55), objeto('firmware_raro', 16), objeto('pistola_inteligente', 6), *[objeto(i, 1) for i in IMPLANTES]]))
CALIDAD = lambda i, q: {**objeto(i, 1), 'functions': [{'function': 'minecraft:set_components', 'components': {P('calidad'): q}}]}
cofre('guarida_jefe', (1, [CALIDAD(i, 'raro') for i in IMPLANTES]), (1, [objeto('firmware_raro', 60, (1, 2)), objeto('firmware_legendario', 40)]), (1, [objeto('pistola_inteligente', 1), objeto('contrato', 1, (1, 2)), objeto('katana_neon', 1)]),
      ((3, 5), [M('minecraft:emerald', 20, (8, 20)), M('minecraft:diamond', 14, (2, 5)), objeto('bloque_cromo', 14, (1, 3)), M('minecraft:netherite_scrap', 6, (1, 2)), objeto('chip_neural', 14, (2, 4)), M('minecraft:golden_apple', 10, (1, 3))]))

# en los pisos y en las cajas fuertes de la ciudad (los créditos de la caja los pone el código)
cofre('piso', ((2, 4), [objeto('credito', 26, (3, 12)), objeto('refresco', 14, (1, 3)), objeto('fideos_neon', 8), M('minecraft:cooked_chicken', 14, (1, 4)), M('minecraft:book', 8, (1, 2)), M('minecraft:redstone', 12, (2, 8)), M('voltaje:circuito', 8, (1, 3)),
                           objeto('placa_cromo', 8, (1, 3)), M('minecraft:emerald', 8, (1, 4)), objeto('paraguas_neon', 3), objeto('inhibidor', 4), M('minecraft:music_disc_cat', 1)]))
cofre('caja_fuerte', ((2, 4), [objeto('chip_datos', 24, (1, 2)), M('minecraft:diamond', 16, (1, 4)), M('minecraft:gold_ingot', 18, (3, 9)), M('minecraft:emerald', 14, (4, 12)), objeto('chip_neural', 14, (1, 3)), M('minecraft:netherite_scrap', 5, (1, 2)), objeto('bloque_cromo', 7, (1, 2))]),
      (1, [nada(62), objeto('firmware_raro', 20), objeto('firmware_legendario', 4), *[CALIDAD(i, 'raro') for i in IMPLANTES]]))

# lo que sale de la red: al terminar cada servidor y al leer un disco
cofre('disco', ((1, 2), [objeto('credito', 30, (8, 20)), objeto('chip_neural', 16, (1, 2)), objeto('placa_cromo', 14, (2, 5)), M('minecraft:emerald', 14, (3, 8)), M('voltaje:circuito', 14, (2, 5)), M('minecraft:diamond', 8, (1, 2)), objeto('firmware_raro', 7),
                          objeto('contrato', 3)]), en='ciber')
cofre('servidor_0', (1, [objeto('credito', 1, (12, 24))]), ((1, 2), [objeto('chip_neural', 20, (1, 2)), objeto('disco_datos', 14), M('voltaje:circuito', 16, (2, 5)), objeto('placa_cromo', 14, (2, 5)), M('minecraft:emerald', 14, (3, 8))]), en='ciber')
cofre('servidor_1', (1, [objeto('credito', 1, (24, 48))]), ((2, 3), [objeto('chip_neural', 20, (1, 3)), objeto('disco_datos', 16, (1, 2)), M('minecraft:diamond', 14, (1, 3)), M('minecraft:gold_ingot', 12, (4, 10)), objeto('bloque_cromo', 8)]),
      (1, [nada(50), objeto('firmware_raro', 40), *[objeto(i, 1) for i in IMPLANTES]]), en='ciber')
cofre('servidor_2', (1, [objeto('credito', 1, (48, 64))]), ((2, 4), [objeto('chip_neural', 18, (2, 4)), objeto('disco_datos', 18, (1, 2)), M('minecraft:diamond', 16, (2, 5)), objeto('bloque_cromo', 12, (1, 2)), M('minecraft:netherite_scrap', 8, (1, 2))]),
      (1, [objeto('firmware_raro', 60), objeto('firmware_legendario', 12), *[CALIDAD(i, 'raro') for i in IMPLANTES]]), en='ciber')
cofre('servidor_3', (1, [objeto('credito', 1, (64, 64))]), (1, [objeto('credito', 1, (32, 64))]), (1, [objeto('virus_domesticado', 45), objeto('firmware_legendario', 55)]), ((3, 5), [objeto('chip_neural', 16, (3, 6)), objeto('disco_datos', 18, (2, 3)), M('minecraft:diamond', 16, (4, 9)),
      objeto('bloque_cromo', 12, (2, 4)), M('minecraft:netherite_ingot', 8), M('minecraft:enchanted_golden_apple', 3)]), (1, [CALIDAD(i, 'legendario' if k % 3 == 0 else 'raro') for k, i in enumerate(IMPLANTES)]), en='ciber')

# el mundo digital
escribir(f'{MOD}/dimension/ciberespacio.json', {'type': P('ciberespacio'), 'generator': {'type': P('ciberespacio'), 'biome_source': {'type': 'minecraft:fixed', 'biome': P('ciberespacio')}}})
escribir(f'{MOD}/dimension_type/ciberespacio.json', {'ultrawarm': False, 'natural': False, 'piglin_safe': True, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': False, 'has_skylight': False, 'has_ceiling': False, 'coordinate_scale': 1.0,
    'ambient_light': 0.55, 'fixed_time': 18000, 'logical_height': 256, 'min_y': 0, 'height': 256, 'effects': P('ciberespacio'), 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
escribir(f'{MOD}/worldgen/biome/ciberespacio.json', {'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0, 'effects': {'fog_color': 0x05060E, 'sky_color': 0x05060E, 'water_color': 0x2A5BB8, 'water_fog_color': 0x0A0620,
    'music': {'sound': P('musica_ciber'), 'min_delay': 20, 'max_delay': 60, 'replace_current_music': True}}, 'carvers': {}, 'features': [],
    'spawners': {k: [] for k in ('ambient', 'axolotls', 'creature', 'misc', 'monster', 'underground_water_creature', 'water_ambient', 'water_creature')}, 'spawn_costs': {}})

# ------------------------------------------------------------ la clínica y las guaridas por el mundo
COMUNES = 'plains sunflower_plains savanna savanna_plateau desert snowy_plains meadow forest flower_forest birch_forest taiga'
for n, hondo, conjunto, separa, junto, sal, biomas in (('clinica', 8, 'clinicas', 26, 9, 2077012901, COMUNES + ' cherry_grove snowy_taiga'), ('guarida_neon', 2, 'guaridas_neones', 32, 12, 2077012917, 'plains sunflower_plains snowy_plains meadow forest flower_forest birch_forest taiga cherry_grove'),
                                                        ('guarida_oxido', 2, 'guaridas_oxidados', 32, 12, 2077012933, 'plains savanna savanna_plateau desert badlands sunflower_plains taiga')):
    escribir(f'{MOD}/worldgen/template_pool/{n}.json', {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {
        'element_type': 'minecraft:single_pool_element', 'location': P(n), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
    escribir(f'{MOD}/worldgen/structure/{n}.json', {
        'type': 'minecraft:jigsaw', 'biomes': f'#{MOD}:has_structure/{n}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none', 'start_pool': P(n), 'size': 1,
        'start_height': {'absolute': -hondo}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
    escribir(f'{MOD}/worldgen/structure_set/{conjunto}.json', {'structures': [{'structure': P(n), 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': separa, 'separation': junto, 'salt': sal}})
    etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/{n}.json', *['minecraft:' + b for b in biomas.split()])
etiqueta(f'{MOD}/tags/worldgen/structure/clinica.json', P('clinica'))
etiqueta(f'{MOD}/tags/worldgen/structure/guarida.json', P('guarida_neon'), P('guarida_oxido'))

# ------------------------------------------------------------ logros
TENER = lambda *n: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': R(i)} for i in n]}}
JUEGO = {'trigger': 'minecraft:impossible'}
LOGROS = [
    # id, padre, icono, marco, título, descripción, cómo se consigue
    ('root', None, 'ojo_tactico', 'task', ('Voltaje: Cromo', 'Voltaje: Chrome'), ('La carne es débil', 'The flesh is weak'), {'trigger': 'minecraft:tick'}),
    ('cromo', 'root', 'lingote_cromo', 'task', ('Brilla como un espejo', 'Shiny and Chrome'), ('Haz un lingote de cromo: acero y cuarzo en una mezcladora con calor', 'Make a chrome ingot: steel and quartz in a heated mixer'), TENER('lingote_cromo')),
    ('sillon', 'cromo', 'sillon_operaciones', 'task', ('Siéntese, por favor', 'Please Take a Seat'), ('Fabrica un Sillón de operaciones', 'Craft an Operating Chair'), TENER('sillon_operaciones')),
    ('primer_implante', 'sillon', 'chasis_implante', 'goal', ('Ya no hay vuelta atrás', 'No Going Back'), ('Ponte tu primer implante', 'Install your first implant'), JUEGO),
    ('ojos_nuevos', 'primer_implante', 'ojo_nocturno', 'task', ('Unos ojos nuevos', 'New Pair of Eyes'), ('Lleva un ojo nocturno y otro táctico a la vez', 'Wear a night eye and a tactical eye at once'), JUEGO),
    ('firmware', 'primer_implante', 'firmware_raro', 'task', ('Actualización disponible', 'Update Available'), ('Consigue un Firmware raro', 'Get a Rare Firmware'), TENER('firmware_raro')),
    ('legendario', 'firmware', 'firmware_legendario', 'goal', ('Cromo de leyenda', 'Legendary Chrome'), ('Ponte un implante legendario', 'Install a legendary implant'), JUEGO),
    ('brazos_nuevos', 'primer_implante', 'cuchillas_mantis', 'task', ('Armado hasta los dientes', 'Armed to the Teeth'), ('Ponte un implante en los brazos', 'Install an arm implant'), JUEGO),
    ('camara_lenta', 'brazos_nuevos', 'acelerador', 'goal', ('Más rápido que una bala', 'Faster Than a Bullet'), ('Usa la cámara lenta del Acelerador neural', 'Use the slow motion of the Neural Accelerator'), JUEGO),
    ('hackeo', 'brazos_nuevos', 'cubierta_hackeo', 'goal', ('Contraseña: 1234', 'Password: 1234'), ('Hackea algo con la Cubierta de hackeo', 'Hack something with the Hacking Deck'), JUEGO),
    ('psicosis', 'brazos_nuevos', 'inhibidor', 'challenge', ('Se te ha ido la cabeza', "You've Lost It"), ('Sufre un ataque de ciberpsicosis', 'Suffer a cyberpsychosis attack'), JUEGO),
    ('psicopata', 'brazos_nuevos', 'contrato', 'goal', ('Se busca', 'Wanted'), ('Vence a un ciberpsicópata', 'Defeat a cyberpsycho'), JUEGO),
    ('clinica', 'sillon', 'contacto', 'task', ('Unos fideos, por favor', 'Some Noodles, Please'), ('Habla con el cirujano de una clínica clandestina', 'Talk to the surgeon of a hidden clinic'), JUEGO),
    ('jefe_banda', 'clinica', 'katana_neon', 'challenge', ('La calle es tuya', 'The Street Is Yours'), ('Vence al jefe de una banda', 'Defeat a gang boss'), JUEGO),
    ('moto', 'cromo', 'moto_neon', 'goal', ('Nacido para correr', 'Born to Ride'), ('Súbete a una moto de neón', 'Get on a neon motorbike'), JUEGO),
    ('moto_robada', 'moto', 'moto_neon', 'goal', ('Tomada prestada', 'Borrowed'), ('Llévate la moto de una banda', 'Take a motorbike from a gang'), JUEGO),
    ('ciudad', 'root', 'telefono', 'goal', ('La gran ciudad', 'The Big City'), ('Coge un taxi volador a la Ciudad de Neón', 'Take a flying taxi to Neon City'), JUEGO),
    ('encargo', 'ciudad', 'paquete', 'task', ('Trabajo a destajo', 'Gig Economy'), ('Termina un encargo de la calle', 'Finish a street job'), JUEGO),
    ('diez_encargos', 'encargo', 'credito', 'goal', ('Autónomo del mes', 'Freelancer of the Month'), ('Termina diez encargos', 'Finish ten street jobs'), JUEGO),
    ('de_los_nuestros', 'encargo', 'contacto', 'goal', ('Ya eres de los nuestros', 'One of Us'), ('Llega a 25 de fama con una banda', 'Reach 25 fame with a gang'), JUEGO),
    ('leyenda', 'de_los_nuestros', 'katana_neon', 'challenge', ('Leyenda de la calle', 'Street Legend'), ('Llega a 100 de fama con una banda', 'Reach 100 fame with a gang'), JUEGO),
    ('caja_fuerte', 'ciudad', 'caja_fuerte', 'task', ('Clic, clic, clic', 'Click, Click, Click'), ('Fuerza una caja fuerte', 'Crack a safe'), JUEGO),
    ('robo', 'caja_fuerte', 'chip_datos', 'goal', ('El golpe', 'The Heist'), ('Termina un encargo de robo', 'Finish a robbery job'), JUEGO),
    ('cajero', 'ciudad', 'cajero', 'goal', ('Retirada de efectivo', 'Cash Withdrawal'), ('Hackea un cajero', 'Hack an ATM'), JUEGO),
    ('cinco_estrellas', 'ciudad', 'refresco', 'challenge', ('Servicio de cinco estrellas', 'Five-Star Service'), ('Consigue que te busque toda la policía', 'Get the whole police force after you'), JUEGO),
    ('aerocoche', 'ciudad', 'aerocoche', 'goal', ('Donde vamos no hacen falta calles', "Where We're Going, We Don't Need Roads"), ('Compra o fabrica un aerocoche', 'Buy or build a flying car'), JUEGO),
    ('robar_coche', 'ciudad', 'aerocoche', 'goal', ('Lo trajo la grúa', 'It Fell Off a Tow Truck'), ('Roba un aerocoche', 'Steal a flying car'), JUEGO),
    ('conectado', 'root', 'sillon_inmersion', 'goal', ('Al otro lado', 'The Other Side'), ('Conéctate a la red', 'Connect to the net'), JUEGO),
    ('primer_nodo', 'conectado', 'disco_datos', 'task', ('Acceso concedido', 'Access Granted'), ('Rompe el código de un nodo de datos', 'Crack the code of a data node'), JUEGO),
    ('codigo_perfecto', 'primer_nodo', 'chip_neural', 'challenge', ('Hacker de verdad', 'Real Hacker'), ('Mete todas las claves de un nodo difícil a la vez', 'Enter every key of a hard node at once'), JUEGO),
    ('mil_datos', 'primer_nodo', 'disco_datos', 'goal', ('Mil datos', 'A Thousand Data'), ('Junta 1.000 datos fuera de la red', 'Hold 1,000 data outside the net'), JUEGO),
    ('programa_mejor', 'primer_nodo', 'filo_datos', 'task', ('Versión 2.0', 'Version 2.0'), ('Mejora un programa', 'Upgrade a program'), JUEGO),
    ('daemon', 'conectado', 'pulso', 'goal', ('Exorcismo digital', 'Digital Exorcism'), ('Destruye a un Daemon', 'Destroy a Daemon'), JUEGO),
    ('servidor_0', 'daemon', 'red_azul', 'task', ('Quiosco de barrio', 'Corner Kiosk'), ('Sal del primer servidor con el botín', 'Leave the first server with the loot'), JUEGO),
    ('servidor_1', 'servidor_0', 'red_ambar', 'task', ('Banco Kilovatio', 'Kilowatt Bank'), ('Sal del segundo servidor con el botín', 'Leave the second server with the loot'), JUEGO),
    ('servidor_2', 'servidor_1', 'red_roja', 'goal', ('Argos Seguridad', 'Argos Security'), ('Sal del tercer servidor con el botín', 'Leave the third server with the loot'), JUEGO),
    ('servidor_3', 'servidor_2', 'red_morada', 'challenge', ('La Bóveda Negra', 'The Black Vault'), ('Sal del último servidor con el botín', 'Leave the last server with the loot'), JUEGO),
    ('mascota', 'servidor_3', 'virus_domesticado', 'challenge', ('¡Buen virus!', 'Good Virus!'), ('Consigue un Virus domesticado', 'Get a Tame Virus'), TENER('virus_domesticado')),
    ('todo_cromo', 'legendario', 'bloque_cromo', 'challenge', ('Más máquina que persona', 'More Machine Than Human'), ('Llena de cromo todas las partes de tu cuerpo', 'Fill every part of your body with chrome'), JUEGO),
]
NOMBRES = {}
for lid, padre, icono, marco, titulo, desc, criterio in LOGROS:
    d = {'display': {'icon': {'id': R(icono)}, 'title': {'translate': f'advancements.{MOD}.{lid}.title'}, 'description': {'translate': f'advancements.{MOD}.{lid}.description'},
                     'frame': marco, 'show_toast': lid != 'root', 'announce_to_chat': lid != 'root', 'hidden': False},
         'criteria': {'hecho': criterio}, 'requirements': [['hecho']]}
    if padre:
        d = {'parent': P(padre), **d}
    else:
        d['display']['background'] = f'{MOD}:textures/block/chapa_negra.png'
    escribir(f'{MOD}/advancement/{lid}.json', d)
    NOMBRES[f'advancements.{MOD}.{lid}.title'] = titulo
    NOMBRES[f'advancements.{MOD}.{lid}.description'] = desc

# ------------------------------------------------------------ traducciones
for k, v in {
    'itemGroup.voltaje_cromo': ('Voltaje: Cromo', 'Voltaje: Chrome'),
    'block.sillon_operaciones': ('Sillón de operaciones', 'Operating Chair'), 'block.bloque_cromo': ('Bloque de cromo', 'Chrome Block'),
    'item.ojo_nocturno': ('Ojo nocturno', 'Night Eye'), 'item.ojo_tactico': ('Ojo táctico', 'Tactical Eye'), 'item.branquias': ('Pulmones sintéticos', 'Synthetic Lungs'),
    'item.segundo_corazon': ('Segundo corazón', 'Second Heart'), 'item.digestor': ('Digestor automático', 'Auto Digester'), 'item.nanobots': ('Nanobots', 'Nanobots'),
    'item.piel_blindada': ('Piel blindada', 'Armored Skin'), 'item.camuflaje': ('Camuflaje óptico', 'Optical Camouflage'), 'item.columna_bateria': ('Columna de baterías', 'Battery Spine'),
    'item.piernas_resorte': ('Piernas de resorte', 'Spring Legs'), 'item.piernas_titanio': ('Piernas de titanio', 'Titanium Legs'), 'item.inyector': ('Inyector de energía', 'Energy Injector'),
    'item.lingote_cromo': ('Lingote de cromo', 'Chrome Ingot'), 'item.placa_cromo': ('Placa de cromo', 'Chrome Plate'), 'item.chasis_implante': ('Chasis de implante', 'Implant Chassis'),
    'item.chip_neural': ('Chip neural', 'Neural Chip'), 'item.firmware_raro': ('Firmware raro', 'Rare Firmware'), 'item.firmware_legendario': ('Firmware legendario', 'Legendary Firmware'),
    'item.cuchillas_mantis': ('Cuchillas mantis', 'Mantis Blades'), 'item.brazos_gorila': ('Brazos de gorila', 'Gorilla Arms'), 'item.latigo_energia': ('Látigo de energía', 'Energy Whip'),
    'item.lanzamisiles': ('Lanzamisiles de antebrazo', 'Forearm Missile Launcher'), 'item.acelerador': ('Acelerador neural', 'Neural Accelerator'), 'item.berserker': ('Módulo berserker', 'Berserker Module'),
    'item.cubierta_hackeo': ('Cubierta de hackeo', 'Hacking Deck'), 'item.inhibidor': ('Inhibidor', 'Inhibitor'), 'entity.micromisil': ('Micromisil', 'Micro Missile'),
    'item.moto_neon': ('Moto de neón', 'Neon Motorbike'), 'item.pistola_inteligente': ('Pistola inteligente', 'Smart Pistol'), 'item.katana_neon': ('Katana de neón', 'Neon Katana'),
    'item.contacto': ('Contacto de la calle', 'Street Contact'), 'item.contrato': ('Contrato', 'Contract'),
    'entity.ciberpsicopata': ('Ciberpsicópata', 'Cyberpsycho'), 'entity.pandillero': ('Pandillero', 'Gang Member'), 'entity.jefe_banda': ('Jefe de banda', 'Gang Boss'), 'entity.cirujano': ('Cirujano clandestino', 'Black Market Surgeon'),
    'entity.bala_inteligente': ('Bala inteligente', 'Smart Bullet'), 'entity.moto_neon': ('Moto de neón', 'Neon Motorbike'),
    'subtitles.voltaje_cromo.pistola_inteligente': ('Pistola inteligente dispara', 'Smart pistol fires'), 'subtitles.voltaje_cromo.katana': ('Katana corta', 'Katana slashes'),
    'subtitles.voltaje_cromo.moto_arranca': ('Moto arranca', 'Motorbike starts'), 'subtitles.voltaje_cromo.moto_motor': ('Moto ruge', 'Motorbike roars'), 'subtitles.voltaje_cromo.moto_turbo': ('Turbo de la moto', 'Motorbike boost'),
    'entity.asiento_sillon': ('Sillón de operaciones', 'Operating Chair'), 'entity.voluntario': ('Voluntario', 'Volunteer'),
    'key.categories.voltaje_cromo': ('Voltaje: Cromo', 'Voltaje: Chrome'), 'key.voltaje_cromo.panel': ('Ver tu cuerpo', 'Open body panel'), 'key.voltaje_cromo.zoom': ('Zoom del ojo táctico', 'Tactical eye zoom'),
    'key.voltaje_cromo.camuflaje': ('Camuflaje óptico', 'Optical camouflage'),
    'key.voltaje_cromo.misiles': ('Apuntar y disparar misiles', 'Aim and fire missiles'), 'key.voltaje_cromo.lento': ('Cámara lenta', 'Slow motion'), 'key.voltaje_cromo.furia': ('Modo berserker', 'Berserker mode'),
    'key.voltaje_cromo.hackeo': ('Hackear', 'Hack'),
    'subtitles.voltaje_cromo.cuchillas': ('Cuchillas cortan', 'Blades slash'), 'subtitles.voltaje_cromo.cuchillas_salir': ('Arma sale del brazo', 'Arm weapon unfolds'), 'subtitles.voltaje_cromo.gorila': ('Puño de gorila golpea', 'Gorilla fist hits'),
    'subtitles.voltaje_cromo.gorila_suelo': ('Puños sacuden el suelo', 'Fists shake the ground'), 'subtitles.voltaje_cromo.latigo': ('Látigo de energía restalla', 'Energy whip cracks'),
    'subtitles.voltaje_cromo.misil_brazo': ('Micromisil sale disparado', 'Micro missile launches'), 'subtitles.voltaje_cromo.misil_brazo_estalla': ('Micromisil explota', 'Micro missile explodes'),
    'subtitles.voltaje_cromo.camara_lenta': ('Tiempo se frena', 'Time slows down'), 'subtitles.voltaje_cromo.camara_lenta_fin': ('Tiempo vuelve a correr', 'Time speeds back up'),
    'subtitles.voltaje_cromo.berserker': ('Alguien entra en furia', 'Someone goes berserk'), 'subtitles.voltaje_cromo.hackeo': ('Virus sube', 'Virus uploads'), 'subtitles.voltaje_cromo.hackeado': ('Hackeo completado', 'Hack completed'),
    'subtitles.voltaje_cromo.hackeo_fallo': ('Hackeo cortado', 'Hack interrupted'), 'subtitles.voltaje_cromo.psicosis': ('Ataque de ciberpsicosis', 'Cyberpsychosis attack'),
    'subtitles.voltaje_cromo.glitch': ('Cromo falla', 'Chrome glitches'), 'subtitles.voltaje_cromo.susurro': ('¿Quién anda ahí?', "Who's there?"), 'subtitles.voltaje_cromo.inhibidor': ('Inhibidor calma', 'Inhibitor soothes'),
    'tag.item.c.ingots.chromium': ('Lingotes de cromo', 'Chrome Ingots'), 'tag.item.c.plates.chromium': ('Placas de cromo', 'Chrome Plates'), 'tag.item.c.storage_blocks.chromium': ('Bloques de cromo', 'Chrome Blocks'),
    'subtitles.voltaje_cromo.operacion': ('Brazos robot operan', 'Robot arms operate'), 'subtitles.voltaje_cromo.implante_encender': ('Implante se enciende', 'Implant turns on'),
    'subtitles.voltaje_cromo.implante_apagar': ('Implante se apaga', 'Implant turns off'), 'subtitles.voltaje_cromo.arranque': ('Cromo arranca', 'Chrome boots up'),
    'subtitles.voltaje_cromo.camuflaje': ('Alguien se desvanece', 'Someone fades away'), 'subtitles.voltaje_cromo.camuflaje_fin': ('Alguien reaparece', 'Someone reappears'),
    'subtitles.voltaje_cromo.supersalto': ('Supersalto', 'Super jump'), 'subtitles.voltaje_cromo.caida_titanio': ('Piernas de titanio aterrizan', 'Titanium legs land'),
    'subtitles.voltaje_cromo.segundo_corazon': ('Segundo corazón arranca', 'Second heart kicks in'), 'subtitles.voltaje_cromo.golpe_placa': ('Piel blindada para un golpe', 'Armored skin blocks a hit'),
    'subtitles.voltaje_cromo.zoom': ('Ojo enfoca', 'Eye focuses'), 'subtitles.voltaje_cromo.digestor': ('Digestor tritura', 'Digester grinds'), 'subtitles.voltaje_cromo.inyector': ('Inyector descarga', 'Injector discharges'),
    # la ciudad
    'block.luz_neon_cian': ('Luz de neón cian', 'Cyan Neon Light'), 'block.luz_neon_rosa': ('Luz de neón rosa', 'Pink Neon Light'), 'block.luz_neon_morado': ('Luz de neón morada', 'Purple Neon Light'), 'block.luz_neon_amarillo': ('Luz de neón amarilla', 'Yellow Neon Light'), 'block.luz_neon_verde': ('Luz de neón verde', 'Green Neon Light'), 'block.luz_neon_naranja': ('Luz de neón naranja', 'Orange Neon Light'), 'block.luz_neon_rojo': ('Luz de neón roja', 'Red Neon Light'), 'block.luz_neon_blanco': ('Luz de neón blanca', 'White Neon Light'),
    'block.ventana_oficina': ('Ventana de oficina', 'Office Window'), 'block.ventana_vivienda': ('Ventana de vivienda', 'Apartment Window'), 'block.ventana_nave': ('Ventana de nave', 'Warehouse Window'), 'block.panel_ciudad': ('Panel de rascacielos', 'Skyscraper Panel'),
    'block.hormigon_ciudad': ('Hormigón de la ciudad', 'City Concrete'), 'block.chapa_oxidada': ('Chapa oxidada', 'Rusty Sheet Metal'), 'block.acera_ciudad': ('Acera', 'Sidewalk'), 'block.asfalto': ('Asfalto mojado', 'Wet Asphalt'),
    'block.rejilla_vapor': ('Rejilla de vapor', 'Steam Grate'), 'block.anuncio': ('Anuncio gigante', 'Giant Advert'), 'block.maquina_bebidas': ('Máquina de bebidas', 'Vending Machine'), 'block.cajero': ('Cajero', 'ATM'),
    'block.caja_fuerte': ('Caja fuerte', 'Safe'), 'block.placa_elevadora': ('Placa elevadora', 'Lift Pad'),
    'item.telefono': ('Teléfono', 'Phone'), 'item.credito': ('Crédito', 'Credit'), 'item.aerocoche': ('Aerocoche', 'Flying Car'), 'item.paraguas_neon': ('Paraguas de neón', 'Neon Umbrella'), 'item.fideos_neon': ('Fideos de Don Ohmio', "Don Ohmio's Noodles"),
    'item.refresco': ('Volta-Cola', 'Volta-Cola'), 'item.paquete': ('Paquete sellado', 'Sealed Package'), 'item.chip_datos': ('Chip de datos', 'Data Chip'),
    'entity.ciudadano': ('Vecino de la ciudad', 'Citizen'), 'entity.agente': ('Agente de policía', 'Police Officer'), 'entity.aerocoche': ('Aerocoche', 'Flying Car'),
    'subtitles.voltaje_cromo.aerocoche': ("Aerocoche se enciende", "Flying car starts"), 'subtitles.voltaje_cromo.aerocoche_motor': ("Aerocoche zumba", "Flying car hums"), 'subtitles.voltaje_cromo.puerta_coche': ("Puerta de coche", "Car door"), 'subtitles.voltaje_cromo.claxon': ("Claxon", "Car horn"), 'subtitles.voltaje_cromo.sirena': ("Sirena de la policía", "Police siren"), 'subtitles.voltaje_cromo.buscado': ("La policía te busca", "Police are after you"), 'subtitles.voltaje_cromo.alarma': ("Alarma", "Alarm"), 'subtitles.voltaje_cromo.cajero': ("Dinero", "Cash register"), 'subtitles.voltaje_cromo.lata': ("Lata cae", "Can drops"), 'subtitles.voltaje_cromo.forzar_caja': ("Taladro contra la caja", "Drilling a safe"), 'subtitles.voltaje_cromo.abrir_caja': ("Caja fuerte se abre", "Safe opens"), 'subtitles.voltaje_cromo.elevador': ("Placa elevadora", "Lift pad"), 'subtitles.voltaje_cromo.encargo': ("Mensaje en el teléfono", "Phone message"), 'subtitles.voltaje_cromo.encargo_hecho': ("Encargo cumplido", "Job done"), 'subtitles.voltaje_cromo.emboscada': ("¡Emboscada!", "Ambush!"), 'subtitles.voltaje_cromo.ambiente_ciudad': ("Ciudad de fondo", "City hum"), 'subtitles.voltaje_cromo.musica_ciudad': ("Música", "Music"), 'subtitles.voltaje_cromo.musica_ciber': ("Música", "Music"),
    # el ciberespacio
    'block.red_azul': ('Losa de red azul', 'Blue Net Tile'), 'block.red_roja': ('Losa de red roja', 'Red Net Tile'), 'block.red_ambar': ('Losa de red ámbar', 'Amber Net Tile'),
    'block.red_morada': ('Losa de red morada', 'Purple Net Tile'), 'block.luz_red_azul': ('Luz de red azul', 'Blue Net Light'), 'block.luz_red_roja': ('Luz de red roja', 'Red Net Light'),
    'block.luz_red_ambar': ('Luz de red ámbar', 'Amber Net Light'), 'block.luz_red_morada': ('Luz de red morada', 'Purple Net Light'), 'block.cubo_datos': ('Cubo de datos', 'Data Cube'),
    'block.muro_fuego': ('Muro de fuego', 'Firewall'), 'block.salida_red': ('Salida de la red', 'Net Exit'), 'block.nodo_datos': ('Nodo de datos', 'Data Node'), 'block.sillon_inmersion': ('Sillón de inmersión', 'Immersion Chair'),
    'item.filo_datos': ('Filo de datos', 'Data Blade'), 'item.pulso': ('Pulso', 'Pulse'), 'item.salto_paquete': ('Salto de paquete', 'Packet Jump'), 'item.parche': ('Parche', 'Patch'),
    'item.cubierta': ('Cubierta de inmersión', 'Immersion Deck'), 'item.disco_datos': ('Disco de datos', 'Data Disk'), 'item.virus_domesticado': ('Virus domesticado', 'Tame Virus'), 'entity.virus': ('Virus', 'Virus'),
    'entity.rastreador': ('Rastreador', 'Tracer'), 'entity.centinela': ('Centinela', 'Sentinel'), 'entity.troyano': ('Troyano', 'Trojan'), 'entity.ancla': ('Ancla del Daemon', 'Daemon Anchor'),
    'entity.daemon': ('Daemon', 'Daemon'), 'entity.pulso_red': ('Pulso', 'Pulse'), 'entity.cuerpo_conectado': ('Cuerpo conectado', 'Connected Body'), 'entity.virus_domesticado': ('Virus domesticado', 'Tame Virus'),
    'subtitles.voltaje_cromo.inmersion': ('Alguien se conecta a la red', 'Someone connects to the net'), 'subtitles.voltaje_cromo.desconexion': ('Alguien vuelve de la red', 'Someone returns from the net'),
    'subtitles.voltaje_cromo.expulsado': ('Conexión cortada', 'Connection cut'), 'subtitles.voltaje_cromo.pulso': ('Pulso de datos', 'Data pulse'), 'subtitles.voltaje_cromo.salto_paquete': ('Salto de paquete', 'Packet jump'),
    'subtitles.voltaje_cromo.parche': ('Parche aplicado', 'Patch applied'), 'subtitles.voltaje_cromo.muro_cae': ('Muro de fuego cae', 'Firewall falls'), 'subtitles.voltaje_cromo.laser_red': ('Láser quema', 'Laser burns'),
    'subtitles.voltaje_cromo.rastro': ('Te han localizado', 'You have been traced'), 'subtitles.voltaje_cromo.codigo_tecla': ('Casilla marcada', 'Cell selected'),
    'subtitles.voltaje_cromo.codigo_bien': ('Código aceptado', 'Code accepted'), 'subtitles.voltaje_cromo.codigo_mal': ('Código rechazado', 'Code rejected'), 'subtitles.voltaje_cromo.virus': ('Virus chilla', 'Virus shrieks'),
    'subtitles.voltaje_cromo.virus_golpe': ('Programa recibe un golpe', 'Program is hit'), 'subtitles.voltaje_cromo.virus_muere': ('Programa se borra', 'Program is deleted'),
    'subtitles.voltaje_cromo.rastreador': ('Rastreador gruñe', 'Tracer growls'), 'subtitles.voltaje_cromo.troyano': ('Troyano se abre', 'Trojan opens'), 'subtitles.voltaje_cromo.daemon': ('Daemon ruge', 'Daemon roars'),
    'subtitles.voltaje_cromo.daemon_escudo': ('Escudo del Daemon', 'Daemon shield'), 'subtitles.voltaje_cromo.daemon_onda': ('Onda del Daemon', 'Daemon shockwave'),
    'subtitles.voltaje_cromo.daemon_carga': ('Daemon carga el rayo', 'Daemon charges its beam'), 'subtitles.voltaje_cromo.daemon_rayo': ('Rayo del Daemon', 'Daemon beam'),
}.items():
    tipo, _, resto = k.partition('.')
    NOMBRES[f'{tipo}.{MOD}.{resto}' if tipo in ('block', 'item', 'entity') else k] = v

# ------------------------------------------------------------ Ponder
INGLES = {
    'sillon_operaciones': ('Getting chromed in the Operating Chair', [
        'The Operating Chair takes two blocks: the feet go where you click, and the head goes behind',
        'It needs energy: 10,000 FE per operation. Cables connect to either of the two blocks',
        'Right-click it to lie down. The screen with the parts of your body opens',
        'Choose a part and the implant you want from your inventory. The robot arms do the rest',
        'The implant shows on your body: silver if common, blue if rare and gold if legendary',
        'To remove it or swap it, do the same: the old one goes back to your inventory',
        "And while you are lying down, the chair fills your body's battery"]),
    'vivir_con_cromo': ('Living with chrome', [
        "Implants run on your body's battery. It holds 25,000 FE, and a lot more with the Battery Spine",
        'It recharges in the chair, next to a Charging Post, or anywhere with an Energy Injector',
        'Press K to see your body and its battery, and to turn off what you are not using',
        'With a Tactical Eye, hold Z: you see up close, and enemies and chests through walls',
        'Implants do not take up your armor slots: you can wear both',
        'With the Optical Camouflage, press V: you vanish for a few seconds and monsters lose sight of you']),
    'piernas_titanio': ('Jumping and running with Titanium Legs', [
        'Sneak for a second to charge the legs, and jump',
        'You go up to 20 blocks high, depending on the quality',
        'Landing does not hurt: the legs absorb it with energy, and if you fall from very high you push away whoever is near',
        'Run along a wall and you will climb onto it. Jump to push off, and look up to climb',
        'Spring Legs are simpler: you always jump one to three blocks higher']),
    'armas_brazos': ('Blades, fists, whip and missiles', [
        'Arm weapons are used with an empty hand. Hit with left click, as always',
        'The Mantis Blades cut everyone around. Right-click to leap onto your prey',
        'The Gorilla Arms punch through stone and collect it, no pickaxe needed',
        'Right-click to grab an enemy, and again to throw it at the others',
        'While sneaking, right-click pounds the ground and sends everyone around into the air',
        'The Energy Whip cuts everyone in front of you, up to 8 blocks away. Right-click to hook one and pull it to you',
        'The Missile Launcher goes separately, on the forearm. Hold G to aim and release it to fire',
        'Each missile chases its target. It takes a few seconds to reload']),
    'cerebro': ('Brain implants', [
        'Your head has room for two of these three: the Accelerator, the Berserker and the Hacking Deck',
        'With the Accelerator, press X: slow motion. Monsters, arrows and everything that falls slow down except you',
        'With the Berserker, press N: you hit and run much harder, and every hit heals you. When it ends you are weak for a while',
        'With the Hacking Deck, look at a monster and press H: it turns on its own kind, and its virus can spread',
        'It also opens iron doors, and turns off the turrets of others for a while']),
    'ciberpsicosis': ('Humanity and cyberpsychosis', [
        'You start with 100 humanity, and each implant takes some of it. You can see it on your body screen, with K',
        'Below 50 you become unstable: you see and hear things that are not there',
        'Below 25 your arms act on their own, and hit whoever is in front of you',
        'And below 8 you suffer cyberpsychosis attacks: you lose control and go for the nearest one, whoever it is',
        'An Inhibitor calms you for 20 minutes, no matter how much chrome you have',
        'Rare and legendary implants take less humanity than common ones']),
    'moto_neon': ('The Neon Motorbike', [
        'Place it on the ground and right-click to ride. There is room for someone else behind you',
        'Use a dye to change the color of the paint and the neon lights',
        'Drive it with your movement keys. It is very fast, and climbs one-block steps by itself',
        'Hold the space bar: boost. It leaves a wall of light behind',
        'The wall lasts a few seconds and cuts the monsters that touch it',
        'You can also run them over: the faster you go, the further they fly',
        'It recharges next to a Charging Post. To pick it up, hit it once']),
    'calle': ('The street: clinic, gangs and cyberpsychos', [
        'A Street Contact tells you where the nearest hidden clinic is. Sneak to change the question: it also knows where the gangs hide',
        'Under a noodle stand there is a surgeon. They buy parts and sell implants for emeralds, and bring new ones every three days',
        'The Neones and the Oxidados hate each other, and you too. Each gang has its hideout, with a boss who drops rare implants',
        'With a Contract, a cyberpsycho comes after you. If you win, you keep the chrome they were wearing',
        'If you already have chrome, some nights they come on their own: a cyberpsycho, or a patrol with a biker']),
    'aerocoche': ('The Flying Car', [
        'Place it on the ground and right-click to get in. The sports car is the fastest, and has two seats',
        'Use a dye to paint it any color you like',
        'Drive it with your movement keys and it goes where you look. Hold the space bar to go up, and the sprint key to go down',
        'The saloon has room for four',
        'And the van has a trunk: open it with right click while sneaking',
        'Hits damage it. Repair it with iron ingots, and recharge it next to a Charging Post',
        'To pick it up, get out and hit it once']),
    'ciudad_neon': ('Neon City', [
        'With a Phone you can call a flying taxi from anywhere under the open sky. It takes you to Neon City, and the first ride is free',
        'There, the taxi takes you from one district to another, and also home: that one is always free',
        'You pay with credits. An ATM trades them for emeralds, and the other way around',
        'The Phone offers you street jobs: deliveries, robberies, escorts, settling scores and cars to steal. They give credits and fame with a gang',
        'With fame they give you gifts and leave you alone. But the rival gang hears about everything',
        'If you steal, hurt someone or crack a safe, the police come after you: from one to five stars',
        'Hide until they forget about you, or pay the fine from the Phone']),
    'sillon_inmersion': ('Connecting to the net', [
        'The Immersion Chair puts you to sleep and takes your mind into the net. It takes two blocks and needs energy',
        'Right-click it and choose a server. Connecting costs 40,000 FE, and more the better it is. Inside, it uses 150 FE per tick',
        'Your body stays here, and so do your things: inside you only carry the four programs',
        'Protect it. If someone hits it, you wake up at once and lose almost everything you stole',
        "With the data you get out, you upgrade the programs on the chair's screen, or burn it to disks that open with a prize",
        'With an Immersion Deck you can connect anywhere. But your body is left lying on the ground']),
    'servidor_red': ('Inside a server', [
        'A server is a line of rooms hanging in the void. A firewall closes each one until you clear it',
        'In some you have to finish off the viruses: the Blade cuts, the Pulse shoots and the Jump gets you out of the way',
        'Others have nodes. Right-click and crack their code: pick a cell from the row, then one from its column, and so on',
        'With the room clear, the wall falls and you can go on',
        'The longer you take, the higher the trace. If it reaches 100%%, tracers keep coming after you',
        'The Daemon waits in the last room. Break its anchors to take down its shield, and then go for it',
        'Leave through the circle of light and you keep it all, plus a prize. If you fall before that, you only keep a third of the data']),
    'calidades': ('Rare and legendary implants', [
        'All implants are crafted common. There are three qualities, and each one improves their numbers',
        'At a smithing table, combine a Rare Firmware, the implant and a chrome plate: out comes the rare implant',
        'With a Legendary Firmware and the rare implant, you get the legendary one: the best of all',
        'Hover over an implant to see what it does at its quality']),
}
java = open(os.path.join(JAVA, 'ponder', 'CromoPonderScenes.java'), encoding='utf-8').read()
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = [a or b for a, b in re.findall(r'texto\(scene, "((?:[^"\\]|\\.)*)"|\.text\("((?:[^"\\]|\\.)*)"\)', cuerpo)]
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = par

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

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
escribir(f'{MOD}/damage_type/disparo.json', {'message_id': 'disparo', 'scaling': 'never', 'exhaustion': 0.1})
etiqueta('minecraft/tags/damage_type/no_knockback.json', propio('torreta', 'perforante', 'disparo'))
etiqueta('minecraft/tags/damage_type/bypasses_armor.json', propio('perforante'))

# ------------------------------------------------------------ botín
TORRETAS = ['torreta_ametralladora', 'torreta_lanzallamas', 'torreta_mortero', 'torreta_criogenica', 'torreta_antiaerea']
NUEVAS = ['torreta_francotiradora', 'torreta_sonica', 'torreta_reparadora', 'torreta_tripulada', 'canon_pesado']
MINAS = ['mina_explosiva', 'mina_electrica', 'mina_humo']
NUEVAS3 = ['torreta_tren', 'cuartel_robots', 'silo_misiles', 'carcasa_silo', 'compuerta_silo', 'estacion_blindada', 'camara_vigilancia', 'monitor_camaras']
BUNKER = ['cristal_blindado', 'aspillera', 'rejilla_blindada', 'trampilla_blindada']
GRANADAS = ['granada_explosiva', 'granada_congelante', 'granada_electrica', 'granada_gravedad']
MAQUINAS = ['nucleo_base', 'radar_base', 'centro_mando', 'fabrica_municion', 'hangar_dron', 'senuelo', 'poste_energia', 'pinchos_electricos', 'base_canon'] + TORRETAS + NUEVAS
NUEVAS4 = ['boton_panico', 'suelo_falso', 'prensa_trampa', 'puente_levadizo', 'torreta_enemiga', 'transmisor', 'nucleo_guerra']
NORMALES = MAQUINAS + NUEVAS4 + ['muro_blindado', 'alambrada_electrica', 'porton_blindado'] + MINAS + NUEVAS3 + BUNKER
SOBREVIVE = [{'condition': 'minecraft:survives_explosion'}]


def botin(n, **entrada):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:{n}', **entrada}],
                                                  'conditions': SOBREVIVE}]}


for n in NORMALES:
    escribir(f'{MOD}/loot_table/blocks/{n}.json', botin(n))
escribir(f'{MOD}/loot_table/blocks/puerta_blindada.json', botin('puerta_blindada', conditions=[
    {'condition': 'minecraft:block_state_property', 'block': f'{MOD}:puerta_blindada', 'properties': {'half': 'lower'}}]))
# la torreta enemiga solo se puede coger entera cuando ya es tuya
escribir(f'{MOD}/loot_table/blocks/torreta_enemiga.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'conditions': SOBREVIVE, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    {'type': 'minecraft:item', 'name': f'{MOD}:torreta_enemiga', 'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'{MOD}:torreta_enemiga', 'properties': {'activa': 'true'}}]},
    {'type': 'minecraft:item', 'name': f'{MOD}:chatarra_asedio'}]}]}]})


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



def suelta(entidad, *cosas):
    """cosas: (objeto, mínimo, máximo)"""
    escribir(f'{MOD}/loot_table/entities/{entidad}.json', {'type': 'minecraft:entity', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': o if ':' in o else f'{MOD}:{o}', 'functions': cantidad(a, b)}]} for o, a, b in cosas]})


suelta('medico_asedio', ('minecraft:golden_apple', 0, 1), ('voltaje:circuito', 0, 1), ('chatarra_asedio', 0, 1))
suelta('saboteador', ('minecraft:ender_pearl', 0, 2), ('voltaje:circuito', 0, 2))
suelta('gusano_acero', ('chatarra_asedio', 16, 26), ('mejora_dano', 1, 2), ('voltaje:bloque_acero', 2, 4), ('minecraft:diamond', 1, 3))
suelta('soldado_robot', ('voltaje:lingote_acero', 1, 3))
suelta('soldado_asalto', ('balas', 0, 6), ('chatarra_asedio', 0, 1), ('minecraft:iron_ingot', 0, 1))
suelta('comandante', ('chatarra_asedio', 10, 16), ('mejora_dano', 1, 1), ('granada_explosiva', 2, 5), ('voltaje:lingote_acero', 4, 9), ('minecraft:diamond', 1, 3))
suelta('titan', ('corazon_titan', 1, 1), ('chatarra_asedio', 40, 60), ('mejora_dano', 3, 4), ('voltaje:bloque_acero', 6, 10), ('minecraft:netherite_scrap', 2, 4), ('minecraft:diamond', 4, 8))
suelta('marciano', ('aleacion_alienigena', 0, 1), ('minecraft:glowstone_dust', 0, 2))
suelta('nave_nodriza', ('cerebro_nodriza', 1, 1), ('aleacion_alienigena', 10, 16), ('nucleo_plasma', 2, 3), ('mejora_dano', 1, 2), ('chatarra_asedio', 16, 26), ('minecraft:diamond', 3, 6))
# los platillos llevan un núcleo de plasma, pero casi siempre se rompe con el golpe
escribir(f'{MOD}/loot_table/entities/ovni.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:aleacion_alienigena', 'functions': cantidad(1, 2)}]},
    {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.15}], 'entries': [{'type': 'minecraft:item', 'name': f'{MOD}:nucleo_plasma'}]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'voltaje:circuito', 'functions': cantidad(0, 1)}]}]})


def cofre(ruta, *partes, carpeta='base_enemiga/'):
    """partes: (tiradas mínimas, máximas, [(objeto, peso, mínimo, máximo)...])"""
    escribir(f'{MOD}/loot_table/{carpeta}{ruta}.json', {'type': 'minecraft:chest', 'pools': [
        {'rolls': {'type': 'minecraft:uniform', 'min': a, 'max': b}, 'entries': [
            {'type': 'minecraft:item', 'name': o if ':' in o else f'{MOD}:{o}', 'weight': p, 'functions': cantidad(c, d)} for o, p, c, d in l]} for a, b, l in partes]})


cofre('cofre', (2, 4, [('balas', 10, 8, 24), ('misil', 4, 2, 5), ('proyectil_mortero', 5, 3, 8), ('bala_perforante', 4, 4, 10), ('obus', 2, 1, 3), ('granada_explosiva', 5, 1, 3), ('granada_electrica', 3, 1, 2)]),
      (2, 4, [('voltaje:lingote_acero', 10, 3, 9), ('minecraft:iron_ingot', 8, 3, 8), ('voltaje:circuito', 6, 1, 4), ('minecraft:redstone', 6, 4, 12), ('minecraft:gunpowder', 6, 2, 8), ('minecraft:gold_ingot', 4, 2, 6),
              ('minecraft:diamond', 2, 1, 2)]),
      (1, 3, [('minecraft:bread', 8, 2, 5), ('minecraft:cooked_beef', 6, 2, 4), ('minecraft:golden_carrot', 3, 1, 3), ('chatarra_asedio', 6, 1, 4), ('minecraft:golden_apple', 2, 1, 1)]))
cofre('nucleo', (1, 1, [('chatarra_asedio', 1, 14, 24)]), (1, 1, [('mejora_dano', 3, 1, 2), ('placa_nucleo', 2, 1, 1), ('baliza_refuerzos', 3, 1, 2)]),
      (2, 2, [('pistola', 3, 1, 1), ('fusil', 3, 1, 1), ('escopeta', 3, 1, 1), ('lanzacohetes', 1, 1, 1), ('capsula_bunker', 3, 1, 1), ('escudo_electrico', 2, 1, 1)]),
      (3, 5, [('voltaje:bloque_acero', 6, 1, 3), ('minecraft:diamond', 5, 2, 5), ('minecraft:emerald', 5, 3, 8), ('minecraft:netherite_scrap', 1, 1, 1), ('voltaje:circuito', 5, 3, 6)]))

# los piratas y sus barcos
suelta('pirata', ('minecraft:gold_nugget', 0, 4), ('balas', 0, 4), ('minecraft:emerald', 0, 1))
suelta('capitan_pirata', ('cofre_pirata', 1, 1), ('trabuco', 1, 1), ('minecraft:gold_ingot', 4, 9), ('minecraft:emerald', 2, 5))
suelta('balandra_pirata', ('cofre_pirata', 1, 1), ('minecraft:oak_planks', 6, 14), ('minecraft:string', 2, 6), ('chatarra_asedio', 2, 5))
suelta('galeon_pirata', ('cofre_pirata', 3, 4), ('bandera_pirata', 1, 1), ('mejora_dano', 1, 2), ('chatarra_asedio', 12, 20), ('minecraft:gold_block', 1, 3))
cofre('cofre_pirata', (1, 1, [('minecraft:gold_ingot', 1, 4, 10)]), (2, 3, [('minecraft:gold_nugget', 6, 6, 20), ('minecraft:emerald', 6, 2, 6), ('minecraft:lapis_lazuli', 4, 4, 10), ('minecraft:prismarine_crystals', 3, 2, 6),
      ('minecraft:amethyst_shard', 3, 3, 8), ('voltaje:lingote_acero', 5, 2, 6), ('balas', 5, 8, 20), ('obus', 3, 1, 3)]),
      (1, 2, [('minecraft:diamond', 8, 1, 3), ('minecraft:golden_apple', 5, 1, 2), ('minecraft:experience_bottle', 5, 4, 10), ('trabuco', 2, 1, 1), ('minecraft:spyglass', 3, 1, 1), ('minecraft:nautilus_shell', 4, 1, 2),
              ('minecraft:heart_of_the_sea', 1, 1, 1), ('minecraft:netherite_scrap', 1, 1, 1), ('minecraft:music_disc_otherside', 1, 1, 1), ('minecraft:trident', 1, 1, 1)]), carpeta='')

# ------------------------------------------------------------ etiquetas
etiqueta('minecraft/tags/block/mineable/pickaxe.json', propio(*NORMALES, 'puerta_blindada', 'casco_bunker', 'puerta_bunker', 'nucleo_enemigo'))
etiqueta('minecraft/tags/block/needs_iron_tool.json', propio('muro_blindado', 'puerta_blindada', 'nucleo_base', 'porton_blindado', *TORRETAS, *NUEVAS, *BUNKER, 'silo_misiles', 'carcasa_silo', 'compuerta_silo', 'torreta_tren'))
etiqueta('minecraft/tags/block/doors.json', propio('puerta_blindada', 'puerta_bunker'))
etiqueta('minecraft/tags/item/doors.json', propio('puerta_blindada'))
etiqueta('minecraft/tags/block/trapdoors.json', propio('trampilla_blindada'))
etiqueta('minecraft/tags/item/trapdoors.json', propio('trampilla_blindada'))
# así el matadero de Voltaje y otros mods lo tratan como un jefe
etiqueta('c/tags/entity_type/bosses.json', propio('coloso_asedio', 'dirigible', 'gusano_acero', 'titan', 'comandante', 'nave_nodriza', 'galeon_pirata'))
etiqueta('voltaje/tags/worldgen/structure/escaner/base_enemiga.json', propio('base_enemiga'))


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

# 0.3.0
FER, OBS, TNT = 'minecraft:iron_bars', 'minecraft:obsidian', 'minecraft:tnt'
forma('granada_explosiva', [' L ', 'HTH', ' H '], {'L': 'minecraft:lever', 'H': HIE, 'T': TNT}, 'equipment', 4)
forma('granada_congelante', [' L ', 'HTH', ' H '], {'L': 'minecraft:lever', 'H': HIE, 'T': 'minecraft:packed_ice'}, 'equipment', 4)
forma('granada_electrica', [' L ', 'HTH', ' R '], {'L': 'minecraft:lever', 'H': HIE, 'T': BOB, 'R': 'minecraft:redstone_block'}, 'equipment', 4)
forma('granada_gravedad', [' L ', 'HTH', ' X '], {'L': 'minecraft:lever', 'H': HIE, 'T': 'minecraft:ender_pearl', 'X': CIR}, 'equipment', 2)
forma('escudo_electrico', ['AXA', 'AEA', ' B '], {'A': ACE, 'X': CIR, 'E': 'minecraft:shield', 'B': 'voltaje:bateria_portatil'}, 'equipment')
forma('cristal_blindado', ['GAG', 'GOG', 'GAG'], {'G': 'minecraft:glass', 'A': ACE, 'O': OBS}, 'building', 8)
forma('aspillera', ['MFM'], {'M': f'{MOD}:muro_blindado', 'F': FER}, 'building', 2)
forma('rejilla_blindada', ['FFF', 'AAA', 'FFF'], {'F': FER, 'A': ACE}, 'building', 8)
forma('trampilla_blindada', ['HAH', 'HAH'], {'H': HIE, 'A': ACE}, n=2)
forma('estacion_blindada', ['XCX', 'HHH', 'ABA'], {'X': CIR, 'C': 'voltaje:cargador', 'H': HIE, 'A': ACE, 'B': BAT})
forma('mecha', ['GXM', 'PRP', 'ABA'], {'G': f'{MOD}:torreta_ametralladora', 'X': CIR, 'M': f'{MOD}:torreta_antiaerea', 'P': 'create:precision_mechanism',
                                       'R': 'voltaje:robot_ayudante', 'A': 'voltaje:bloque_acero', 'B': BAT}, 'equipment')
forma('tanque', ['ATA', 'BCB', 'OOO'], {'A': 'voltaje:bloque_acero', 'T': f'{MOD}:torreta_tripulada', 'B': BAT, 'C': 'voltaje:coche_electrico',
                                        'O': 'create:belt_connector'}, 'equipment')
forma('camara_vigilancia', [' H ', 'GXC'], {'H': HIE, 'G': 'minecraft:amethyst_shard', 'X': CIR, 'C': CAB}, n=2)
forma('monitor_camaras', ['GGG', 'XPX', 'ACA'], {'G': 'minecraft:glass_pane', 'X': CIR, 'P': 'voltaje:pantalla_led', 'A': ACE, 'C': CAB})
forma('cuartel_robots', ['HXH', 'PRP', 'ABA'], {'H': HIE, 'X': CIR, 'P': 'create:mechanical_arm', 'R': 'voltaje:robot_ayudante', 'A': ACE, 'B': BAT})
forma('plano_patrulla', ['T', 'P', 'X'], {'T': 'minecraft:blue_dye', 'P': 'minecraft:paper', 'X': CIR}, 'equipment')
forma('carcasa_silo', ['CAC', 'AIA', 'CAC'], {'C': 'minecraft:gray_concrete', 'A': ACE, 'I': 'minecraft:iron_block'}, 'building', 8)
forma('compuerta_silo', ['PAP', 'HEH', 'PAP'], {'P': 'minecraft:piston', 'A': ACE, 'H': HIE, 'E': 'create:cogwheel'})
forma('silo_misiles', ['ANA', 'XTX', 'ABA'], {'A': ACE, 'N': 'voltaje:antena', 'X': CIR, 'T': 'voltaje:tableta', 'B': BAT})
forma('misil_explosivo', [' A ', 'TTT', 'HXH'], {'A': ACE, 'T': TNT, 'H': HIE, 'X': CIR}, 'equipment')
forma('misil_incendiario', [' A ', 'FTF', 'HXH'], {'A': ACE, 'F': 'minecraft:fire_charge', 'T': TNT, 'H': HIE, 'X': CIR}, 'equipment')
forma('misil_nuclear', ['AUA', 'UTU', 'HXH'], {'A': ACE, 'U': 'voltaje:lingote_uranio', 'T': TNT, 'H': HIE, 'X': CIR}, 'equipment')
forma('torreta_tren', [' T ', 'LXL', ' C '], {'T': f'{MOD}:torreta_ametralladora', 'L': LAT, 'X': CIR, 'C': 'create:railway_casing'})

# 0.4.0
PREC, BAP = 'create:precision_mechanism', 'voltaje:bateria_portatil'
CHA = f'{MOD}:chatarra_asedio'
CUE, LAN = 'minecraft:leather', 'minecraft:green_wool'
forma('helicoptero', ['PPP', 'GXM', 'ABA'], {'P': 'create:propeller', 'G': f'{MOD}:torreta_ametralladora', 'X': PREC, 'M': f'{MOD}:torreta_antiaerea',
                                             'A': 'voltaje:bloque_acero', 'B': BAT}, 'equipment')
forma('submarino', ['LGL', 'TXP', 'ABA'], {'L': LAT, 'G': f'{MOD}:cristal_blindado', 'T': DIS, 'X': PREC, 'P': 'create:propeller', 'A': 'voltaje:bloque_acero', 'B': BAT}, 'equipment')
forma('torpedo', ['A', 'M', 'P'], {'A': ACE, 'M': f'{MOD}:misil', 'P': 'create:propeller'}, 'equipment', 3)
forma('pistola', ['AA', ' X'], {'A': ACE, 'X': CIR}, 'equipment')
forma('fusil', ['LAA', 'CXH', ' C '], {'L': 'minecraft:spyglass', 'A': ACE, 'X': PREC, 'H': HIE, 'C': CUE}, 'equipment')
forma('escopeta', ['AAA', 'TXH'], {'A': ACE, 'T': '#minecraft:planks', 'X': CIR, 'H': HIE}, 'equipment')
forma('lanzacohetes', ['HAA', ' XC', 'HAA'], {'H': HIE, 'A': ACE, 'X': PREC, 'C': CUE}, 'equipment')
forma('camuflaje_capucha', ['TXT', 'TGT'], {'T': LAN, 'X': CIR, 'G': 'minecraft:glass_pane'}, 'equipment')
forma('camuflaje_chaqueta', ['TBT', 'TXT', 'TET'], {'T': LAN, 'B': BAP, 'X': CIR, 'E': 'minecraft:ender_eye'}, 'equipment')
forma('camuflaje_pantalones', ['TXT', 'T T', 'T T'], {'T': LAN, 'X': CIR}, 'equipment')
forma('camuflaje_botas', ['T T', 'C C'], {'T': LAN, 'C': CUE}, 'equipment')
forma('boton_panico', [' R ', 'AXA', 'HNH'], {'R': 'minecraft:red_concrete', 'A': ACE, 'X': CIR, 'H': HIE, 'N': 'voltaje:sirena'})
forma('suelo_falso', ['HHH', 'PRP', 'HAH'], {'H': HIE, 'P': 'minecraft:piston', 'R': 'minecraft:iron_trapdoor', 'A': ACE}, n=6)
forma('prensa_trampa', ['HXH', 'PSP', 'AAA'], {'H': HIE, 'X': CIR, 'P': 'minecraft:piston', 'S': 'create:mechanical_press', 'A': ACE})
forma('puente_levadizo', ['CSC', 'PPP', 'AEA'], {'C': 'minecraft:chain', 'S': 'create:shaft', 'P': 'minecraft:dark_oak_planks', 'A': ACE, 'E': 'create:cogwheel'}, n=6)
forma('capsula_bunker', ['MCM', 'PXP', 'MBM'], {'M': f'{MOD}:muro_blindado', 'C': f'{MOD}:cristal_blindado', 'P': f'{MOD}:puerta_blindada', 'X': PREC, 'B': BAT}, 'equipment')

# 0.5.0
ALE, NUP = f'{MOD}:aleacion_alienigena', f'{MOD}:nucleo_plasma'
forma('transmisor', [' N ', 'XEX', 'ABA'], {'N': 'voltaje:antena', 'X': CIR, 'E': 'minecraft:ender_eye', 'A': ACE, 'B': BAT})
forma('fusil_plasma', ['LAA', 'CNX', ' C '], {'L': 'minecraft:spyglass', 'A': ALE, 'C': CUE, 'N': NUP, 'X': PREC}, 'equipment')
forma('platillo', ['AGA', 'NCN', 'ABA'], {'A': ALE, 'G': f'{MOD}:cristal_blindado', 'N': NUP, 'C': f'{MOD}:cerebro_nodriza', 'B': 'voltaje:bateria_litio'}, 'equipment')

# 0.6.0
forma('barco_guerra', ['GTG', 'AXA', 'ABA'], {'G': f'{MOD}:canon_pesado', 'T': f'{MOD}:torreta_antiaerea', 'A': 'voltaje:bloque_acero', 'X': 'create:propeller', 'B': 'voltaje:bateria_litio'}, 'equipment')

forma('nucleo_guerra', ['DND', 'AXA', 'BAB'], {'D': 'minecraft:diamond', 'N': f'{MOD}:nucleo_base', 'A': BAT, 'X': PREC, 'B': 'voltaje:bloque_acero'})
forma('bandera_pirata', ['SBB', 'SHB', 'S  '], {'S': 'minecraft:stick', 'B': 'minecraft:black_wool', 'H': 'minecraft:bone_block'}, 'misc')
forma('trabuco', ['AAO', 'TXG', ' T '], {'A': ACE, 'O': 'minecraft:gold_ingot', 'T': '#minecraft:planks', 'X': 'minecraft:flint_and_steel', 'G': POL}, 'equipment')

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
    # 0.3.0
    ('granadas', 'minas', 'granada_explosiva', 'task', ('¡Granada va!', 'Fire in the Hole!'),
     ('Fabrica las cuatro granadas', 'Craft all four grenades'), GRANADAS),
    ('escudo', 'tripulada', 'escudo_electrico', 'task', ('Devuélvelo a su dueño', 'Return to Sender'),
     ('Devuelve un disparo con el escudo eléctrico', 'Reflect a shot with the electric shield'), None),
    ('mecha', 'tripulada', 'mecha', 'goal', ('Más grande que tú', 'Bigger Than You'),
     ('Fabrica un mecha', 'Craft a mech'), ['mecha']),
    ('tanque', 'mecha', 'tanque', 'goal', ('Aparca donde quieras', 'Park Anywhere'),
     ('Fabrica un tanque', 'Craft a tank'), ['tanque']),
    ('camaras', 'radar', 'camara_vigilancia', 'task', ('Sonríe a la cámara', 'Smile for the Camera'),
     ('Fabrica una cámara y su monitor', 'Craft a camera and its monitor'), ['camara_vigilancia', 'monitor_camaras']),
    ('bunker', 'muralla', 'aspillera', 'task', ('A cubierto', 'Take Cover'),
     ('Fabrica las cuatro piezas de búnker', 'Craft all four bunker pieces'), BUNKER),
    ('peloton', 'mando', 'cuartel_robots', 'goal', ('¡Firmes!', 'Attention!'),
     ('Ten cuatro soldados robot en un cuartel', 'Have four robot soldiers in one barracks'), None),
    ('torreta_tren', 'fabrica', 'torreta_tren', 'task', ('Tren blindado', 'Armored Train'),
     ('Fabrica una torreta para trenes', 'Craft a train turret'), ['torreta_tren']),
    ('noche_especial', 'primera_oleada', 'medico_asedio_spawn_egg', 'task', ('Mala noche', 'Rough Night'),
     ('Supera una noche especial', 'Survive a special night'), None),
    ('tienda', 'primera_oleada', 'baliza_refuerzos', 'task', ('Chatarrero', 'Scrap Dealer'),
     ('Compra algo en la tienda del núcleo', 'Buy something from the core shop'), None),
    ('gusano', 'coloso', 'gusano_acero_spawn_egg', 'challenge', ('Pesca mayor', 'Big Game Fishing'),
     ('Derrota al Gusano de acero', 'Defeat the Steel Worm'), 'gusano_acero'),
    ('pesadilla', 'oleada_10', 'medalla_defensor', 'challenge', ('Dulces sueños', 'Sweet Dreams'),
     ('Supera una oleada en Pesadilla', 'Survive a wave on Nightmare'), None),
    ('misil_silo', 'canon_pesado', 'silo_misiles', 'goal', ('Diez, nueve, ocho...', 'Ten, Nine, Eight...'),
     ('Lanza un misil desde un silo', 'Launch a missile from a silo'), None),
    ('misil_nuclear', 'misil_silo', 'misil_nuclear', 'challenge', ('Me he convertido en la muerte', 'Now I Am Become Death'),
     ('Lanza un misil nuclear', 'Launch a nuclear missile'), None),
    # 0.4.0
    ('helicoptero', 'tanque', 'helicoptero', 'goal', ('Desde las alturas', 'Get to the Chopper'),
     ('Fabrica un helicóptero de combate', 'Craft a combat helicopter'), ['helicoptero']),
    ('submarino', 'tanque', 'submarino', 'goal', ('Inmersión, inmersión', 'Dive, Dive!'),
     ('Fabrica un submarino', 'Craft a submarine'), ['submarino']),
    ('armas', 'tripulada', 'fusil', 'task', ('Armado hasta los dientes', 'Armed to the Teeth'),
     ('Fabrica las cuatro armas de mano', 'Craft all four handheld weapons'), ['pistola', 'fusil', 'escopeta', 'lanzacohetes']),
    ('camuflaje', 'armas', 'camuflaje_capucha', 'goal', ('Ahora me ves...', 'Now You See Me...'),
     ('Haz que tres enemigos te pierdan de vista a la vez', 'Make three enemies lose sight of you at once'), None),
    ('panico', 'mando', 'boton_panico', 'task', ('¡Que no cunda el pánico!', "Don't Panic!"),
     ('Pulsa el botón del pánico', 'Press the panic button'), None),
    ('trampas', 'minas', 'prensa_trampa', 'task', ('Solo en casa', 'Home Alone'),
     ('Fabrica un suelo falso y una prensa aplastadora', 'Craft a false floor and a crusher'), ['suelo_falso', 'prensa_trampa']),
    ('puente', 'porton', 'puente_levadizo', 'task', ('Señor del castillo', 'Lord of the Castle'),
     ('Levanta un puente levadizo de al menos 4 bloques', 'Raise a drawbridge at least 4 blocks long'), None),
    ('capsula', 'bunker', 'capsula_bunker', 'goal', ('Búnker de bolsillo', 'Pocket Bunker'),
     ('Despliega una cápsula búnker', 'Deploy a bunker capsule'), None),
    ('titan', 'gusano', 'titan_spawn_egg', 'challenge', ('Cuanto más grande es...', 'The Bigger They Are...'),
     ('Derrota al Titán', 'Defeat the Titan'), 'titan'),
    ('base_enemiga', 'armas', 'torreta_enemiga', 'goal', ('Ahora es mía', "It's Mine Now"),
     ('Captura una base enemiga', 'Capture an enemy base'), None),
    # 0.5.0
    ('ovni', 'noche_especial', 'ovni_spawn_egg', 'task', ('Derribo certificado', 'Certified Shootdown'),
     ('Derriba un platillo volante', 'Shoot down a flying saucer'), None),
    ('abducido', 'ovni', 'marciano_spawn_egg', 'task', ('Encuentros en la tercera fase', 'Close Encounters'),
     ('Deja que un abductor te suba por su rayo', 'Let an abductor lift you with its beam'), None),
    ('invasion', 'ovni', 'transmisor', 'goal', ('No venimos en son de paz', 'We Do Not Come in Peace'),
     ('Supera una invasión ovni', 'Survive a UFO invasion'), None),
    ('nodriza', 'invasion', 'nave_nodriza_spawn_egg', 'challenge', ('Día de la independencia', 'Independence Day'),
     ('Derriba la nave nodriza', 'Bring down the mothership'), None),
    ('fusil_plasma', 'ovni', 'fusil_plasma', 'goal', ('Tecnología punta', 'Out of This World'),
     ('Fabrica un fusil de plasma', 'Craft a plasma rifle'), ['fusil_plasma']),
    ('platillo', 'nodriza', 'platillo', 'challenge', ('Ahora el marciano soy yo', "I'm the Alien Now"),
     ('Fabrica tu propio platillo volante', 'Craft your own flying saucer'), ['platillo']),
    # 0.6.0
    ('barco_guerra', 'submarino', 'barco_guerra', 'goal', ('¡Capitán en el puente!', 'Captain on the Bridge!'),
     ('Fabrica un barco de guerra', 'Craft a warship'), ['barco_guerra']),
    ('noche_pirata', 'noche_especial', 'bandera_pirata', 'goal', ('¡Al abordaje!', 'Prepare to Be Boarded!'),
     ('Supera una noche pirata', 'Survive a pirate night'), None),
    ('galeon', 'noche_pirata', 'galeon_pirata_spawn_egg', 'challenge', ('Tocado y hundido', 'You Sank My Battleship'),
     ('Hunde un galeón pirata', 'Sink a pirate galleon'), None),
    ('trabuco', 'noche_pirata', 'trabuco', 'task', ('Pólvora vieja', 'Old Gunpowder'),
     ('Consigue un trabuco', 'Get a blunderbuss'), ['trabuco']),
    ('nucleo_guerra', 'root', 'nucleo_guerra', 'task', ('Declaración de guerra', 'Declaration of War'),
     ('Fabrica un núcleo de guerra', 'Craft a war core'), ['nucleo_guerra']),
    ('guerra_maquina', 'nucleo_guerra', 'torreta_enemiga', 'goal', ('Hombre contra máquina', 'Man Versus Machine'),
     ('Gana una guerra de bases contra la Máquina', 'Win a base war against the Machine'), None),
    ('guerra_dificil', 'guerra_maquina', 'corazon_titan', 'challenge', ('Desenchufada', 'Unplugged'),
     ('Gana a la Máquina en difícil o en pesadilla', 'Beat the Machine on hard or nightmare'), None),
    ('guerra_rival', 'nucleo_guerra', 'nucleo_guerra', 'challenge', ('Vecinos ruidosos', 'Noisy Neighbours'),
     ('Gana una guerra de bases contra otros jugadores', 'Win a base war against other players'), None),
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
    # 0.3.0
    'block.torreta_tren': ('Torreta para trenes', 'Train Turret'),
    'block.cuartel_robots': ('Cuartel de robots', 'Robot Barracks'),
    'block.silo_misiles': ('Silo de misiles', 'Missile Silo'),
    'block.carcasa_silo': ('Carcasa del silo', 'Silo Casing'),
    'block.compuerta_silo': ('Compuerta del silo', 'Silo Hatch'),
    'block.estacion_blindada': ('Estación blindada', 'Armored Station'),
    'block.camara_vigilancia': ('Cámara de vigilancia', 'Security Camera'),
    'block.monitor_camaras': ('Monitor de cámaras', 'Camera Monitor'),
    'block.cristal_blindado': ('Cristal blindado', 'Armored Glass'),
    'block.aspillera': ('Aspillera', 'Embrasure'),
    'block.rejilla_blindada': ('Rejilla blindada', 'Armored Grate'),
    'block.trampilla_blindada': ('Trampilla blindada', 'Armored Trapdoor'),
    'item.granada_explosiva': ('Granada explosiva', 'Frag Grenade'),
    'item.granada_congelante': ('Granada congelante', 'Freeze Grenade'),
    'item.granada_electrica': ('Granada eléctrica', 'Shock Grenade'),
    'item.granada_gravedad': ('Granada de gravedad', 'Gravity Grenade'),
    'item.escudo_electrico': ('Escudo eléctrico', 'Electric Shield'),
    'item.mecha': ('Mecha', 'Mech'),
    'item.tanque': ('Tanque', 'Tank'),
    'item.plano_patrulla': ('Plano de patrulla', 'Patrol Plan'),
    'item.misil_explosivo': ('Misil explosivo', 'Explosive Missile'),
    'item.misil_incendiario': ('Misil incendiario', 'Incendiary Missile'),
    'item.misil_nuclear': ('Misil nuclear', 'Nuclear Missile'),
    'item.baliza_refuerzos': ('Baliza de refuerzos', 'Reinforcement Beacon'),
    'item.placa_nucleo': ('Placa de refuerzo', 'Core Plating'),
    'item.medalla_defensor': ('Medalla del defensor', "Defender's Medal"),
    'item.medico_asedio_spawn_egg': ('Generar Médico de asedio', 'Siege Medic Spawn Egg'),
    'item.saboteador_spawn_egg': ('Generar Saboteador', 'Saboteur Spawn Egg'),
    'item.gusano_acero_spawn_egg': ('Generar Gusano de acero', 'Steel Worm Spawn Egg'),
    'item.soldado_asalto_spawn_egg': ('Generar Soldado de asalto', 'Assault Trooper Spawn Egg'),
    'item.comandante_spawn_egg': ('Generar Comandante', 'Commander Spawn Egg'),
    'item.titan_spawn_egg': ('Generar Titán', 'Titan Spawn Egg'),
    'item.corazon_titan': ('Corazón del Titán', 'Titan Heart'),
    'entity.soldado_asalto': ('Soldado de asalto', 'Assault Trooper'),
    'entity.comandante': ('El Comandante', 'The Commander'),
    'entity.titan': ('El Titán', 'The Titan'),
    'block.nucleo_enemigo': ('Núcleo enemigo', 'Enemy Core'),
    'block.torreta_enemiga': ('Torreta capturada', 'Captured Turret'),
    'structure.base_enemiga': ('Base enemiga', 'Enemy Base'),
    'entity.granada': ('Granada', 'Grenade'),
    'entity.pozo_gravedad': ('Pozo de gravedad', 'Gravity Well'),
    'entity.mecha': ('Mecha', 'Mech'),
    'entity.tanque': ('Tanque', 'Tank'),
    'entity.cohete': ('Cohete', 'Rocket'),
    'entity.soldado_robot': ('Soldado robot', 'Robot Soldier'),
    'entity.medico_asedio': ('Médico de asedio', 'Siege Medic'),
    'entity.saboteador': ('Saboteador', 'Saboteur'),
    'entity.gusano_acero': ('Gusano de acero', 'Steel Worm'),
    'entity.meteorito': ('Meteorito', 'Meteorite'),
    'entity.misil_silo': ('Misil', 'Missile'),
    'entity.explosion_misil': ('Explosión', 'Explosion'),
    'subtitles.gravedad': ('Un pozo de gravedad traga aire', 'Gravity well pulls'),
    'subtitles.paso_mecha': ('Un mecha camina', 'Mech stomps'),
    'subtitles.orugas': ('Un tanque avanza', 'Tank rolls'),
    'subtitles.gusano': ('El Gusano de acero ruge', 'Steel Worm roars'),
    'subtitles.alarma_silo': ('Suena la alarma del silo', 'Silo alarm wails'),
    'subtitles.lanzamiento': ('Un misil despega del silo', 'Silo missile lifts off'),
    'subtitles.estallido': ('Una explosión enorme', 'Huge explosion'),
    'subtitles.nuclear': ('Una explosión nuclear', 'Nuclear explosion'),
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
    # 0.4.0
    'key.categories.voltaje_defensa': ('Voltaje: Defensa', 'Voltaje: Defense'),
    'key.voltaje_defensa.bajar': ('Bajar (helicóptero, submarino y platillo)', 'Descend (helicopter, submarine and saucer)'),
    'key.voltaje_defensa.recargar': ('Recargar el arma', 'Reload weapon'),
    'item.helicoptero': ('Helicóptero de combate', 'Combat Helicopter'),
    'item.submarino': ('Submarino', 'Submarine'),
    'item.torpedo': ('Torpedo', 'Torpedo'),
    'item.pistola': ('Pistola', 'Pistol'),
    'item.fusil': ('Fusil de asalto', 'Assault Rifle'),
    'item.escopeta': ('Escopeta', 'Shotgun'),
    'item.lanzacohetes': ('Lanzacohetes', 'Rocket Launcher'),
    'item.camuflaje_capucha': ('Capucha de camuflaje', 'Camouflage Hood'),
    'item.camuflaje_chaqueta': ('Chaqueta de camuflaje', 'Camouflage Jacket'),
    'item.camuflaje_pantalones': ('Pantalones de camuflaje', 'Camouflage Pants'),
    'item.camuflaje_botas': ('Botas de camuflaje', 'Camouflage Boots'),
    'block.boton_panico': ('Botón del pánico', 'Panic Button'),
    'block.suelo_falso': ('Suelo falso', 'False Floor'),
    'block.prensa_trampa': ('Prensa aplastadora', 'Crusher'),
    'block.puente_levadizo': ('Puente levadizo', 'Drawbridge'),
    'block.hoja_puente': ('Puente levadizo', 'Drawbridge'),
    'block.casco_bunker': ('Búnker de la cápsula', 'Capsule Bunker'),
    'block.puerta_bunker': ('Puerta del búnker', 'Bunker Door'),
    'block.consola_bunker': ('Consola del búnker', 'Bunker Console'),
    'item.capsula_bunker': ('Cápsula búnker', 'Bunker Capsule'),
    'entity.capsula_bunker': ('Cápsula búnker', 'Bunker Capsule'),
    'entity.helicoptero': ('Helicóptero de combate', 'Combat Helicopter'),
    'entity.submarino': ('Submarino', 'Submarine'),
    'entity.torpedo': ('Torpedo', 'Torpedo'),
    'subtitles.helicoptero': ('Un helicóptero vuela', 'Helicopter flies'),
    'subtitles.submarino': ('Un submarino navega', 'Submarine hums'),
    'subtitles.sonar': ('Suena el sonar', 'Sonar pings'),
    'subtitles.torpedo': ('Sale un torpedo', 'Torpedo launches'),
    'subtitles.pistola': ('Disparo de pistola', 'Pistol fires'),
    'subtitles.fusil': ('Disparos de fusil', 'Rifle fires'),
    'subtitles.escopeta': ('Disparo de escopeta', 'Shotgun fires'),
    'subtitles.recarga': ('Alguien recarga un arma', 'Weapon reloads'),
    'subtitles.prensa_trampa': ('Una prensa aplasta', 'Crusher slams'),
    'subtitles.suelo_falso': ('Un suelo falso se abre', 'False floor opens'),
    'subtitles.puente': ('Un puente levadizo se mueve', 'Drawbridge moves'),
    'subtitles.alarma_panico': ('Suena la alarma', 'Alarm blares'),
    'subtitles.boton_panico': ('Pulsan el botón del pánico', 'Panic button pressed'),
    'subtitles.capsula': ('Se despliega un búnker', 'Bunker unfolds'),
    'subtitles.paracaidas': ('Se abre un paracaídas', 'Parachute opens'),
    'subtitles.titan': ('El Titán ruge', 'Titan roars'),
    'subtitles.titan_paso': ('El Titán camina', 'Titan stomps'),
    'subtitles.titan_rayo': ('El Titán dispara su rayo', 'Titan fires its beam'),
    'subtitles.torreta_enemiga': ('Dispara una torreta enemiga', 'Enemy turret fires'),
    # 0.5.0
    'block.transmisor': ('Transmisor', 'Transmitter'),
    'item.aleacion_alienigena': ('Aleación alienígena', 'Alien Alloy'),
    'item.nucleo_plasma': ('Núcleo de plasma', 'Plasma Core'),
    'item.cerebro_nodriza': ('Cerebro de la nodriza', 'Mothership Brain'),
    'item.fusil_plasma': ('Fusil de plasma', 'Plasma Rifle'),
    'item.platillo': ('Platillo volante', 'Flying Saucer'),
    'item.ovni_spawn_egg': ('Generar Platillo enemigo', 'Enemy Saucer Spawn Egg'),
    'item.marciano_spawn_egg': ('Generar Marciano', 'Martian Spawn Egg'),
    'item.nave_nodriza_spawn_egg': ('Generar Nave nodriza', 'Mothership Spawn Egg'),
    'entity.ovni': ('Platillo enemigo', 'Enemy Saucer'),
    'entity.marciano': ('Marciano', 'Martian'),
    'entity.nave_nodriza': ('La nave nodriza', 'The Mothership'),
    'entity.platillo': ('Platillo volante', 'Flying Saucer'),
    'entity.plasma': ('Plasma', 'Plasma'),
    'subtitles.plasma': ('Disparo de plasma', 'Plasma fires'),
    'subtitles.plasma_golpe': ('El plasma chisporrotea', 'Plasma sizzles'),
    'subtitles.ovni': ('Un platillo zumba', 'Saucer hums'),
    'subtitles.ovni_cae': ('Un platillo cae', 'Saucer falls'),
    'subtitles.platillo': ('Tu platillo zumba', 'Your saucer hums'),
    'subtitles.rayo_tractor': ('Se enciende un rayo tractor', 'Tractor beam hums'),
    'subtitles.abducido': ('Se llevan algo por el rayo', 'Something is abducted'),
    'subtitles.marciano': ('Un marciano parlotea', 'Martian chatters'),
    'subtitles.nave_nodriza': ('Llega la nave nodriza', 'Mothership arrives'),
    'subtitles.nodriza_rayo': ('La nave nodriza dispara su rayo', 'Mothership fires its beam'),
    'subtitles.transmisor': ('Un transmisor llama al espacio', 'Transmitter calls into space'),
    'gui.voltaje_defensa.barco': ('Barco', 'Warship'),
    'item.barco_guerra': ('Barco de guerra', 'Warship'),
    'item.trabuco': ('Trabuco', 'Blunderbuss'),
    'item.bandera_pirata': ('Bandera pirata', 'Pirate Flag'),
    'item.cofre_pirata': ('Cofre pirata', 'Pirate Chest'),
    'item.pirata_spawn_egg': ('Generar Pirata', 'Pirate Spawn Egg'),
    'item.balandra_pirata_spawn_egg': ('Generar Balandra pirata', 'Pirate Sloop Spawn Egg'),
    'item.galeon_pirata_spawn_egg': ('Generar Galeón pirata', 'Pirate Galleon Spawn Egg'),
    'entity.pirata': ('Pirata', 'Pirate'),
    'entity.balandra_pirata': ('Balandra pirata', 'Pirate Sloop'),
    'entity.galeon_pirata': ('El galeón pirata', 'The Pirate Galleon'),
    'entity.bola_canon': ('Bala de cañón', 'Cannonball'),
    'entity.barco_guerra': ('Barco de guerra', 'Warship'),
    'subtitles.barco': ('Un barco navega', 'Ship engine rumbles'),
    'subtitles.bocina': ('Suena la bocina de un barco', "Ship's horn blares"),
    'subtitles.canon_pirata': ('Un cañón pirata dispara', 'Pirate cannon fires'),
    'subtitles.trabuco': ('Un trabuco dispara', 'Blunderbuss fires'),
    'subtitles.pirata': ('Un pirata gruñe', 'Pirate growls'),
    'subtitles.campana': ("Suena la campana de un barco", "Ship's bell rings"),
    'subtitles.hundirse': ('Un barco se hunde', 'Ship sinks'),
    'block.nucleo_guerra': ('Núcleo de guerra', 'War Core'),
    'subtitles.escudo_guerra': ('Un escudo para un golpe', 'Shield absorbs a hit'),
    'subtitles.guerra': ('Suenan trompetas de guerra', 'War horns sound'),
    'death.attack.disparo': ('%1$s recibió un disparo', '%1$s was shot'),
    'death.attack.disparo.player': ('%1$s recibió un disparo de %2$s', '%1$s was shot by %2$s'),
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
    'silo_misiles': ('Building and using the Missile Silo', [
        'The Silo is hollow: a 3x3 base, 4 to 6 blocks tall, with casing walls. The Missile Silo block goes in the middle of one side',
        'And the hatch, in the middle of the top, under open sky',
        'Load missiles with right-click or tubes: explosive, incendiary or nuclear. Each launch uses 100,000 FE',
        'Its screen has a map: click the target, up to 512 blocks away, choose the warhead and press Launch',
        'The explosive and incendiary ones only hurt enemies. The nuclear one hurts everyone and leaves radiation: stay over 50 blocks away',
        'With "Break: yes" the missile opens a real crater. A redstone pulse launches it too']),
    'vehiculos': ('The Mech, the Tank and their station', [
        'Right-click the ground to place the Mech, and again on it to climb in. Sneak and right-click picks it up',
        'Load it with bullets and missiles. Left click fires the machine gun and right click the rockets',
        'On top of the Armored Station, or next to it, its battery charges and its armor gets repaired',
        'The Tank is for two: the first one drives and the second one aims the cannon, which uses heavy shells. You can also do it all alone',
        'The armor takes the hits, not you. If it runs out the vehicle breaks down but is not lost: repair it with steel']),
    'cuartel_robots': ('Robot soldiers from the Barracks', [
        'The Barracks builds robot soldiers: each uses 6 steel, 1 circuit and energy. It can have up to 4',
        'With a Patrol Plan you mark the points by right-clicking the ground, up to 8. Then give it to the Barracks',
        'They patrol that route and shoot the enemies they see. On the screen you can also put them on guard, or have them follow you',
        'When they are low on health they go back for repairs. You can also do it yourself with steel in your hand']),
    'camaras': ('Watching the base with cameras', [
        'The camera goes on a wall, the ceiling or the floor. Name it in an anvil to tell it apart',
        'Right-click the monitor to see live what every camera within 64 blocks sees',
        'Switch cameras with the arrows and move them with the mouse. While you watch, your body stays where it was',
        'If a camera sees an enemy its red light turns on, and the monitor gives a redstone signal']),
    'granadas': ('The four grenades', [
        'Throw them with right-click. They bounce, and go off after a second and a half or when they hit an enemy. They do not hurt you',
        'The explosive one does a lot of damage within 4 blocks, without breaking anything',
        'The freezing one leaves them stuck for 8 seconds',
        'The shock one sends a spark to each enemy: it stuns them for a moment and weakens them',
        'The gravity one pulls them to one point for 5 seconds and then goes off. Perfect before a mortar or a missile']),
    'torreta_tren': ('An armed train', [
        'The Train Turret works on the ground like the others, but also riding a train or anything that moves',
        'On the move it uses no energy. It takes bullets from the chests and barrels the train carries',
        'It fires at monsters within 24 blocks without the train having to stop']),
    'bunker': ('Pieces for your bunker', [
        'The Embrasure has a slit at eye level: you shoot from inside and nobody can get in',
        'You can see through Armored Glass, and neither explosions nor Drillers break it',
        'The Grate stops enemies but lets bullets and arrows through. Turrets see and shoot through it',
        'The Trapdoor opens by hand or with redstone. Monsters cannot open it']),
    'nucleo_tienda': ('Difficulty, special nights and shop', [
        'On the Core screen you choose the level, from Easy to Nightmare. The harder, the more enemies and the better loot',
        'From wave 3 a special night may come: fog, a meteor shower or a red moon. The Core warns you before',
        'In the Shop you trade Siege Scrap for ammo, grenades and upgrades',
        "The Reinforcement Beacon, the Core Plating and the Defender's Medal can only be found there"]),
    'enemigos_nuevos': ('Medics, Saboteurs and the Steel Worm', [
        'The Medic, from wave 6, heals the others from behind. Go for it first',
        'The Saboteur, from wave 8, sneaks up almost invisible and turns off a turret for 15 seconds. Turrets only see it within 8 blocks',
        'The Steel Worm is a boss that moves underground. When the earth shakes and dust comes out, get away: it comes up right there',
        'You can only hurt it while it is out. Shoot it as it comes up and while it bites']),
    'helicoptero': ('The combat helicopter', [
        'Right-click the ground to place the helicopter, and right-click it to get in. It seats 4',
        'Jump to climb and Control to descend. It goes where you look',
        'Left-click fires the machine gun, with bullets. Right-click fires rockets, with missiles',
        'If it runs out of power it does not drop: it comes down slowly. Charge and repair it at the Armored station']),
    'submarino': ('Underwater with the submarine', [
        'Right-click the water to place the submarine. It seats 2, and you can breathe inside',
        'Jump to climb and Control to descend. Its lights show the sea floor, and the sonar marks water monsters',
        'Left-click, the machine gun. Right-click, torpedoes that chase their target']),
    'armas': ('Hand weapons', [
        'They use the same ammo as the turrets: bullets and, for the rocket launcher, missiles',
        'Left-click shoots and right-click aims. Press R to reload',
        'The pistol is accurate, the rifle keeps firing and the shotgun wrecks things up close',
        'Rockets explode without breaking blocks or hurting you']),
    'camuflaje': ('Going unseen', [
        'With all four pieces on and some charge, monsters do not see you until they are right next to you',
        'Sneak to become completely invisible',
        'Shooting or hitting gives you away for a few seconds. The battery is in the jacket: charge it in a charger']),
    'boton_panico': ('Here they come! The Panic button', [
        'Under a surprise attack? Hit the Panic button',
        'It closes doors, trapdoors and gates within 48 blocks, and raises drawbridges',
        'Sirens sound and spotlights turn red for a minute and a half, even without power',
        'A redstone pulse presses it too. Hit it again and everything goes back to how it was']),
    'suelo_falso': ('A pit nobody sees', [
        'The False floor is a trapdoor in disguise. When placed it copies the floor around it',
        'You can also click it with a block to disguise it as that block. The block is not used up',
        'When a monster steps on it, it snaps open, and so do the ones next to it. Put spikes or lava below',
        'Then it closes on its own. It does not open for you or for animals']),
    'prensa_trampa': ('The Crusher press', [
        'It goes on a ceiling, a wall or the floor, and needs power',
        'When a monster gets in front, it shoots out up to 3 blocks and crushes it',
        'Each hit uses 600 FE. It does nothing to you, and redstone turns it off']),
    'puente_levadizo': ('A bridge that lifts', [
        'Place it like a floor: a rectangle up to 5 wide and 8 long is a single bridge',
        'Raise it with right-click, redstone or the Panic button. Monsters standing on it are flung away',
        'Raised, it is a wall. Coming down, it crushes whatever is below']),
    'capsula_bunker': ('A bunker in your pocket', [
        'Throw the Capsule where there is room: it needs 7x7 blocks and 4 of height',
        'In a moment it builds an armored bunker with a bed, a barrel and a crafting table',
        'You heal inside. You can shoot through the slits, and nobody gets in',
        'Sneak and right-click its console to fold it: you get the capsule back and the ground is as it was']),
    'base_enemiga': ('Raiding an enemy base', [
        'There are enemy bases in the world. Find them with the Exploration scanner from Voltaje, in Enemy base mode',
        'They are defended by soldiers, turrets and a Commander who calls for reinforcements by parachute',
        'Enemy turrets can be destroyed with gunfire and explosions',
        'When nobody is left, shut down their core with right-click: it gives great loot',
        'Any turrets still standing become yours. They use no power, and you can take them with you']),
    'titan': ('Paratroopers and the Titan', [
        'From wave 8, paratroopers drop inside your base, over the walls',
        'In wave 30 comes the Titan, the final boss. Its armor stops almost everything: shoot its knees',
        'It stomps, throws bombs and fires a beam from its eyes. Jump right as it stomps and it hurts much less',
        'Each broken knee brings it down and opens its chest. Now, hit the reactor!',
        'It drops the Titan heart: right-click to stomp like it does']),
    'ovnis': ('The UFOs are coming!', [
        'The Transmitter calls the UFOs: an invasion starts at the nearest core, always with the mothership',
        'They also come without it: from wave 5, some special nights are a UFO invasion. The hunters fire plasma that shuts turrets down',
        'Abductors lower martians through their beam and then steal your animals. Shoot them down and you get them back',
        'The mothership has a shield that stops everything. Break the four generators hanging from its belly',
        'Then it drops, half stunned. Its weak spot is the cannon that shows when the hatch below opens',
        'Watch out for its beam: before firing, it marks on the ground where it will hit',
        'It drops its brain, alien alloy and plasma cores. With all that you can craft your own saucer']),
    'platillo': ('Your own flying saucer', [
        'Right-click the ground to place the saucer, and right-click it to get in',
        'Jump to go up and Control to go down. It flies sideways as well as forward, and hovers in place',
        'Left click fires plasma. It needs no ammo: everything comes from its 1,000,000 FE battery',
        'Right click turns on the tractor beam: it lifts animals, monsters and items, and they come with you',
        'It is charged and repaired in the Armored station, like the other vehicles. Sneak and right-click to pick it up']),
    'barco_guerra': ('The warship', [
        'Right-click water, with enough room, to launch the warship: it is 19 blocks long and carries 6 people',
        'The captain steers and shoots: left click for the machine gun, right click for a salvo from the four bow guns',
        'Each salvo uses 4 shells. Load them with right click, like the bullets. The battery is charged like that of the other vehicles',
        'The second one handles the stern gun. And both anti-aircraft guns shoot by themselves at anything that flies']),
    'piratas': ('Pirate night', [
        'If your base is by the sea, from wave 4 on some special night will be a pirate night',
        'Or call them yourself: right-click the core with the pirate flag, and in the next wave they will come with their galleon',
        'The ships circle around your base and fire broadsides: they crack the walls and stun the turrets',
        'They also launch pirates through the air, who come down with parachutes. And when the galleon is badly hurt, the captain jumps',
        'Sink the ships with heavy cannons, shells, missiles or your own warship',
        'When they sink they drop pirate chests. The galleon carries the best loot']),
    'nucleo_guerra': ('Base war', [
        "The war core is the heart of your team. On its screen you join, choose the color and let your friends in",
        'From there you challenge another core more than 32 blocks away, or the Machine, which raises an enemy fort nearby',
        'When the battle starts its shield turns on and stops the hits. Energy recharges it: 500 FE per point',
        'Without a shield, every hit takes health. Shots, explosives, vehicles and even hitting it by hand all count',
        "Whoever takes down the other core within 10 minutes wins. The beaten core does not break: it is ready for a rematch",
        'Whoever falls in battle comes back at their core with everything they had. And when it ends, the Machine fort leaves and the land stays as it was']),
}
java = open(os.path.join(JAVA, 'ponder', 'DefensaPonderScenes.java'), encoding='utf-8').read()
escenas = re.findall(r'scene\.title\("([a-z0-9_]+)", "([^"]*)"\);(.*?)\n    }\n', java, re.S)
assert {e[0] for e in escenas} == set(INGLES), {e[0] for e in escenas} ^ set(INGLES)
for sid, titulo_es, cuerpo in escenas:
    titulo_en, textos_en = INGLES[sid]
    textos_es = re.findall(r'texto(?:Moviendo)?\(scene, "((?:[^"\\]|\\.)*)"', cuerpo)
    assert len(textos_es) == len(textos_en), (sid, len(textos_es), len(textos_en))
    NOMBRES[f'{MOD}.ponder.{sid}.header'] = (titulo_es, titulo_en)
    for i, par in enumerate(zip(textos_es, textos_en)):
        NOMBRES[f'{MOD}.ponder.{sid}.text_{i + 1}'] = par

for idx, archivo in ((0, 'es_es.json'), (1, 'en_us.json')):
    with open(os.path.join(LANG, archivo), 'w', encoding='utf-8') as f:
        json.dump({k: v[idx] for k, v in NOMBRES.items()}, f, indent=2, ensure_ascii=False)
        f.write('\n')
print('hecho:', len(NOMBRES), 'textos,', len(escenas), 'escenas,', len(LOGROS), 'logros')

"""Estructuras de las escenas Ponder de Voltaje: Defensa.  python3 herramientas/ponder/estructuras_defensa.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import bat, cofre  # noqa: E402

SALIDA = os.path.abspath(os.path.join(AQUI, '..', '..', 'defensa', 'src', 'main', 'resources', 'assets', 'voltaje_defensa', 'ponder'))
os.makedirs(SALIDA, exist_ok=True)
e10.out = SALIDA


# la batería va detrás: así no tapa la máquina desde la cámara de Ponder
def d(n, **p):
    return ('voltaje_defensa:' + n, {'activa': 'false', **p})


e10.build('nucleo_base', 3, {(2, 1, 3): bat('north'), (2, 1, 2): d('nucleo_base')})
for t in ('ametralladora', 'lanzallamas', 'mortero', 'criogenica'):
    e10.build('torreta_' + t, 4, {(2, 1, 3): bat('north'), (2, 1, 2): d('torreta_' + t)})
e10.build('torreta_antiaerea', 6, {(2, 1, 3): bat('north'), (2, 1, 2): d('torreta_antiaerea')})

# muro de lado a lado con la puerta en el centro
muro = ('voltaje_defensa:muro_blindado', {'grietas': '0'})
b = {(x, y, 2): muro for x in range(5) for y in (1, 2, 3) if x != 2 or y == 3}
for y, mitad in ((1, 'lower'), (2, 'upper')):
    b[(2, y, 2)] = ('voltaje_defensa:puerta_blindada', {'facing': 'south', 'half': mitad, 'hinge': 'left', 'open': 'false', 'powered': 'false'})
e10.build('muro_blindado', 4, b)

b = {(0, 1, 2): bat('east')}
for x in range(1, 5):
    b[(x, 1, 2)] = d('alambrada_electrica')
e10.build('alambrada_electrica', 3, b)

e10.build('minas', 3, {(1, 1, 1): ('voltaje_defensa:mina_explosiva',), (3, 1, 1): d('mina_electrica'), (2, 1, 3): ('voltaje_defensa:mina_humo',)})
e10.build('radar_base', 3, {(2, 1, 3): bat('north'), (2, 1, 2): d('radar_base'), (3, 1, 2): ('minecraft:redstone_lamp', {'lit': 'false'})})
e10.build('centro_mando', 3, {(2, 1, 4): bat('north'), (2, 1, 3): d('centro_mando'), (1, 1, 1): d('torreta_ametralladora'),
                              (3, 1, 1): d('torreta_mortero')})
e10.build('fabrica_municion', 3, {(2, 1, 3): bat('north'), (2, 1, 2): d('fabrica_municion'), (3, 1, 2): cofre('west')})

# ------------------------------------------------------------ 0.2.0
for t in ('torreta_francotiradora', 'torreta_sonica', 'torreta_tripulada', 'hangar_dron', 'senuelo'):
    e10.build(t, 4 if t != 'torreta_tripulada' else 5, {(2, 1, 3): bat('north'), (2, 1, 2): d(t)})
b = {(4, 1, 1): bat('west'), (3, 1, 1): d('torreta_reparadora')}
for x in range(3):
    for y in (1, 2):
        b[(x, y, 3)] = ('voltaje_defensa:muro_blindado', {'grietas': '3' if (x, y) == (1, 1) else '0'})
e10.build('torreta_reparadora', 4, b)
b = {(1 + i % 3, 1, 1 + i // 3): ('voltaje_defensa:base_canon', {'pieza': '9'}) for i in range(9)}
b[(2, 2, 2)] = d('canon_pesado'); b[(2, 1, 4)] = bat('north')
e10.build('canon_pesado', 6, b)
e10.build('mando_orbital', 6, {})
e10.build('enemigos', 4, {})
e10.build('poste_energia', 4, {**{(x, y, 2): d('poste_energia') for x in (0, 4) for y in (1, 2)}, (4, 1, 3): bat('north')})
b = {}
for x in range(5):
    for y in (1, 2, 3, 4):
        if x in (0, 4) or y == 4:
            b[(x, y, 2)] = muro
        else:
            p = (1 if x > 1 else 0) | (2 if x < 3 else 0) | (4 if y > 1 else 0) | (8 if y < 3 else 0)
            b[(x, y, 2)] = ('voltaje_defensa:porton_blindado', {'axis': 'x', 'fase': 'cerrado', 'pieza': str(p)})
e10.build('porton_blindado', 5, b)
e10.build('pinchos_electricos', 4, {(2, 1, 3): bat('north'), **{(x, 1, 2): d('pinchos_electricos') for x in (1, 2, 3)}})

# ------------------------------------------------------------ 0.3.0
b = {(x, y, z): ('voltaje_defensa:carcasa_silo', {'parte': '64'}) for x in (1, 2, 3) for y in (1, 2, 3, 4) for z in (1, 2, 3)
     if (x, z) != (2, 2) or y in (1, 4)}
b[(2, 4, 2)] = ('voltaje_defensa:compuerta_silo', {'formada': 'false', 'abierta': 'false'})
b[(2, 2, 1)] = d('silo_misiles', facing='north', formado='false'); b[(2, 1, 4)] = bat('north')
e10.build('silo_misiles', 6, b)
e10.build('vehiculos', 6, {(2, 1, 3): d('estacion_blindada'), (2, 1, 4): bat('north')})
e10.build('cuartel_robots', 4, {(2, 1, 3): d('cuartel_robots'), (2, 1, 4): bat('north')})
b = {(x, y, 3): muro for x in (0, 1, 2) for y in (1, 2, 3)}
b.update({(1, 3, 2): d('camara_vigilancia', facing='north'), (3, 1, 2): d('monitor_camaras', facing='north'), (3, 1, 3): bat('north'),
          (4, 1, 2): ('minecraft:redstone_lamp', {'lit': 'false'})})
e10.build('camaras', 5, b)
e10.build('granadas', 5, {})
e10.build('enemigos_nuevos', 4, {})
cofre_tren = ('minecraft:barrel', {'facing': 'up', 'open': 'false'})
e10.build('torreta_tren', 5, {**{(x, 1, 2): ('create:railway_casing',) for x in (1, 2, 3)}, (2, 2, 2): d('torreta_tren'), (3, 2, 2): cofre_tren})
b = {(x, y, 2): muro for x in range(5) for y in (1, 2, 3)}
b[(1, 2, 2)] = ('voltaje_defensa:aspillera', {'facing': 'north'})
for x in (3, 4):
    for y in (2, 3):
        b[(x, y, 2)] = ('voltaje_defensa:cristal_blindado',)
for y in (1, 2):
    b[(0, y, 2)] = ('voltaje_defensa:rejilla_blindada', {'north': 'false', 'south': 'false', 'east': 'true', 'west': 'false', 'waterlogged': 'false'})
b[(2, 0, 0)] = ('voltaje_defensa:trampilla_blindada', {'facing': 'south', 'half': 'top', 'open': 'false', 'powered': 'false', 'waterlogged': 'false'})
e10.build('bunker', 4, b)
e10.build('nucleo_tienda', 5, {(2, 1, 3): bat('north'), (2, 1, 2): d('nucleo_base')})

# ------------------------------------------------------------ 0.4.0
ladrillo, vidrio = ('minecraft:stone_bricks',), ('minecraft:glass',)
e10.build('helicoptero', 8, {})
agua = ('minecraft:water', {'level': '0'})
# el agua tapa lo que va dentro (en Ponder, los bichos se dibujan después): solo hay agua por detrás, como en un acuario abierto
b = {(x, 0, z): ('minecraft:sand',) for x in range(7) for z in range(7)}
b.update({(x, y, z): agua for x in range(7) for z in range(7) for y in (1, 2, 3, 4) if x == 6 or z == 6})
seco = {'waterlogged': 'false'}
for x, z, c in ((5, 5, 'tube'), (5, 1, 'horn'), (0, 5, 'brain'), (1, 5, 'fire')):
    b[(x, 1, z)] = (f'minecraft:{c}_coral_block',)
    if c != 'fire':
        b[(x, 2, z)] = (f'minecraft:{c}_coral', seco)
b[(5, 1, 3)] = ('minecraft:prismarine',); b[(5, 1, 4)] = ('minecraft:bubble_coral_block',); b[(5, 2, 4)] = ('minecraft:bubble_coral_fan', seco)
b[(0, 1, 2)] = ('minecraft:fire_coral_fan', seco); b[(5, 2, 3)] = ('minecraft:sea_lantern',)
e10.build('submarino', 6, b, 7)
e10.build('armas', 4, {})
e10.build('camuflaje', 4, {})
b = {(x, y, 3): muro for x in range(4) for y in (1, 2, 3) if x != 1 or y == 3}
for y, mitad in ((1, 'lower'), (2, 'upper')):
    b[(1, y, 3)] = ('voltaje_defensa:puerta_blindada', {'facing': 'south', 'half': mitad, 'hinge': 'left', 'open': 'true', 'powered': 'false'})
b.update({(3, 4, 3): ('voltaje:sirena', {'activa': 'false'}), (0, 4, 3): ('voltaje:foco', {'activa': 'false', 'facing': 'up'}), (2, 1, 1): d('boton_panico', facing='up'),
          (4, 0, 1): ('voltaje_defensa:trampilla_blindada', {'facing': 'south', 'half': 'top', 'open': 'true', 'powered': 'false', 'waterlogged': 'false'})})
e10.build('boton_panico', 9, b)
b = {(x, y, z): (ladrillo if y == 3 or z == 4 or x == 4 else vidrio) for x in range(5) for y in (1, 2, 3) for z in range(5) if y == 3 or x in (0, 4) or z in (0, 4)}
for x in (1, 2, 3):
    for z in (1, 2, 3):
        b[(x, 3, z)] = ('voltaje_defensa:suelo_falso', {'facing': 'north', 'abierto': 'false', 'disfraz': 'false'})
        b[(x, 1, z)] = d('pinchos_electricos')
e10.build('suelo_falso', 6, b)
b = {(x, y, 3): muro for x in range(5) for y in (1, 2, 3, 4)}
b.update({(x, 4, 2): muro for x in (0, 1, 3, 4)})
b[(2, 4, 2)] = d('prensa_trampa', facing='down'); b[(2, 5, 2)] = bat('north')
e10.build('prensa_trampa', 6, b)
b = {(x, 0, z): agua for x in range(5) for z in (1, 2)}
b.update({(x, 1, z): ladrillo for x in range(5) for z in (0, 4)})
b.update({(x, 1, 3): ladrillo for x in (0, 4)})
for x in (1, 2, 3):
    for z in (1, 2, 3):
        p = (1 if z < 3 else 0) | (2 if z > 1 else 0) | (4 if x > 1 else 0) | (8 if x < 3 else 0)
        b[(x, 1, z)] = ('voltaje_defensa:puente_levadizo', {'facing': 'north', 'alzado': 'false', 'pieza': str(p)})
e10.build('puente_levadizo', 5, b)
e10.build('capsula_bunker', 7, {(8, 5, 8): ('minecraft:air',)}, 9)   # Ponder no deja poner bloques fuera de lo que ocupa la estructura
b = {(x, 1, z): muro for x, z in ((0, 4), (1, 4), (3, 4), (4, 4), (4, 3), (0, 3))}
b.update({(0, 2, 4): muro, (4, 2, 4): muro, (4, 3, 4): d('torreta_enemiga'), (0, 3, 4): d('torreta_enemiga'), (2, 1, 3): d('nucleo_enemigo')})
e10.build('base_enemiga', 6, b)
e10.build('titan', 9, {})

# ------------------------------------------------------------ 0.5.0
e10.build('ovnis', 9, {(3, 1, 3): bat('north'), (3, 1, 2): d('transmisor'), (1, 1, 3): d('nucleo_base'), (1, 1, 1): d('torreta_ametralladora')})
e10.build('platillo', 7, {})

# ------------------------------------------------------------ 0.6.0
def mar(tierra=lambda x, z: False):
    b = {}
    for x in range(21):
        for z in range(21):
            b[(x, 0, z)] = ('minecraft:sand',)
            b[(x, 1, z)] = ('minecraft:grass_block', {'snowy': 'false'}) if tierra(x, z) == 2 else ('minecraft:sand',) if tierra(x, z) else agua
    return b
e10.build('barco_guerra', 16, mar(), 21)
# una isla en la esquina, con su núcleo, sus muros y dos torretas
def isla(x, z):
    d = ((x - 3.5) / 7) ** 2 + ((z - 17) / 5) ** 2
    return 2 if d < 0.72 else 1 if d < 1.15 else 0
b = mar(isla)
b[(4, 2, 17)] = d('nucleo_base')
for x in range(1, 8):
    if x != 4:
        b[(x, 2, 14)] = d('muro_blindado')
        if x % 2: b[(x, 3, 14)] = d('muro_blindado')
b[(1, 2, 16)] = d('torreta_antiaerea'); b[(7, 2, 17)] = d('canon_pesado')
e10.build('piratas', 18, b, 21)
b = {(2, 1, 8): d('nucleo_guerra'), (8, 1, 2): d('nucleo_guerra')}
for x, z in ((1, 10), (2, 10), (3, 10), (0, 7), (0, 8), (0, 9)):
    b[(x, 1, z)] = d('muro_blindado')
for x, z in ((7, 0), (8, 0), (9, 0), (10, 1), (10, 2), (10, 3)):
    b[(x, 1, z)] = d('muro_blindado')
b[(0, 1, 10)] = b[(10, 1, 0)] = d('muro_blindado')
b[(0, 2, 10)] = b[(10, 2, 0)] = d('torreta_ametralladora')
e10.build('nucleo_guerra', 6, b, 11)
print('ok', len(os.listdir(SALIDA)))

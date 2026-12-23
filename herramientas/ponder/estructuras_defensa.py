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
print('ok', len(os.listdir(SALIDA)))

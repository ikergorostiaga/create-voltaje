"""Estructuras de las escenas Ponder de Voltaje: Infección.  python3 herramientas/ponder/estructuras_infeccion.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'infeccion', 'src', 'main', 'resources', 'assets', 'voltaje_infeccion', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_infeccion:'
maq = lambda n, **k: (P + n, {'facing': 'north', 'activa': 'false', **k}, {'id': P + n})
hierba = lambda n: {(x, 0, z): ('minecraft:grass_block', {'snowy': 'false'}) for x in range(n) for z in range(n)}

# la infección: hierba, y un roble al fondo
b = hierba(11)
hoja = ('minecraft:oak_leaves', {'distance': '1', 'persistent': 'true', 'waterlogged': 'false'})
for y in range(4, 8):
    r = 2 if y < 6 else 1
    for x in range(8 - r, 8 + r + 1):
        for z in range(8 - r, 8 + r + 1):
            if abs(x - 8) + abs(z - 8) < r * 2:
                b[(x, y, z)] = hoja
for y in range(1, 6):
    b[(8, y, 8)] = ('minecraft:oak_log', {'axis': 'y'})
b[(10, 8, 10)] = ('minecraft:air',)
build('infeccion', 9, b, lado=11)

# la cura: el suelo del laboratorio y las tres máquinas en fila
b = {(x, 0, z): (P + 'suelo_laboratorio',) for x in range(7) for z in range(7)}
b[(5, 1, 3)], b[(3, 1, 3)], b[(1, 1, 3)] = maq('microscopio'), maq('centrifugadora'), maq('biorreactor')
b[(6, 4, 6)] = ('minecraft:air',)
build('hacer_cura', 5, b, lado=7)

# limpiar: un suelo de biomasa
b = {(x, 0, z): (P + 'biomasa',) for x in range(11) for z in range(11)}
b[(5, 1, 6)], b[(3, 1, 1)] = maq('difusor_cura'), maq('arco_descontaminacion')
b[(10, 5, 10)] = ('minecraft:air',)
build('limpiar_zona', 6, b, lado=11)

# el corazón, ya crecido
b = {(x, 0, z): (P + 'biomasa',) for x in range(13) for z in range(13)}
b[(6, 1, 6)] = (P + 'corazon_mutante', {'dormido': 'false'}, {'id': P + 'corazon_mutante'})
for x, z, q in ((1, 9, 'saco'), (10, 11, 'pustula'), (11, 3, 'venas'), (2, 3, 'venas'), (9, 9, 'venas'), (4, 11, 'pustula'), (8, 1, 'venas')):
    b[(x, 1, z)] = (P + q, {'llena': 'true'}) if q == 'pustula' else (P + q,)
b[(12, 8, 12)] = ('minecraft:air',)
build('matar_corazon', 9, b, lado=13)

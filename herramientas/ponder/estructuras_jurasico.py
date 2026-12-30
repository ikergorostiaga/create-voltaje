"""Estructuras de las escenas Ponder de Voltaje: Jurásico.  python3 herramientas/ponder/estructuras_jurasico.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import I, build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'jurasico', 'src', 'main', 'resources', 'assets', 'voltaje_jurasico', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
J = 'voltaje_jurasico:'
maq = lambda n: (J + n, {'facing': 'north', 'activa': 'false'}, {'id': J + n})
hierba = lambda n: {(x, 0, z): ('minecraft:grass_block', {'snowy': 'false'}) if (x * 7 + z * 13 + x * z) % 5 else ('minecraft:moss_block',) for x in range(n) for z in range(n)}
build('laboratorio_dinos', 5, {(5, 1, 1): maq('limpiadora_fosiles'), (2, 1, 1): maq('secuenciador_adn'), (3, 1, 5): maq('incubadora_dinos'), (6, 4, 6): ('minecraft:air',)}, lado=7)
b = hierba(11)
for x in (1, 9):
    for y in range(5):
        b[(x, 1 + y, 2)] = (J + 'poste_contencion', {'parte': str(y), 'viva': 'true'}, *([{'id': J + 'poste_contencion'}] if y == 0 else []))
for x in range(2, 9):
    for y in range(5):
        b[(x, 1 + y, 2)] = (J + 'cable_valla', {'axis': 'x', 'viva': 'true'})
b[(9, 1, 8)] = (J + 'puerta_parque', {'facing': 'north'}, {'id': J + 'puerta_parque', 'Nombre': 'PARQUE JURÁSICO'})
b[(3, 1, 4)] = (J + 'comedero_dinos', {'facing': 'north'}, {'id': J + 'comedero_dinos'})
b[(10, 10, 10)] = ('minecraft:air',)
build('recinto', 11, b, lado=11)
b = hierba(7); b[(6, 5, 6)] = ('minecraft:air',)
build('domar_dinos', 6, b, lado=7)

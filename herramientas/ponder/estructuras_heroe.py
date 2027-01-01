"""Estructuras de las escenas Ponder de Voltaje: Héroe.  python3 herramientas/ponder/estructuras_heroe.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'heroe', 'src', 'main', 'resources', 'assets', 'voltaje_heroe', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_heroe:'
maq = lambda n, cara='north': (P + n, {'facing': cara, 'activa': 'false'}, {'id': P + n})
AIRE = ('minecraft:air',)


def suelo(lado, a='minecraft:polished_andesite', b='minecraft:smooth_stone'):
    return {(x, 0, z): ((a if (x + z) % 2 else b),) for x in range(lado) for z in range(lado)}


b = suelo(5)
b[(2, 1, 2)] = maq('plataforma_montaje')
b[(4, 4, 4)] = AIRE
build('plataforma', 5, b, lado=5)
for n in ('traje', 'modulos'):
    b = suelo(7)
    b[(6, 5, 6)] = AIRE
    build(n, 6, b, lado=7)
b = suelo(7)
b[(3, 1, 4)] = maq('central_emergencias')
b[(6, 5, 6)] = AIRE
build('emergencias', 6, b, lado=7)

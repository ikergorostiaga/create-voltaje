"""Estructuras de las escenas Ponder de Voltaje: Feria.  python3 herramientas/ponder/estructuras_feria.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import build  # noqa: E402

e10.out = os.path.abspath(os.path.join(AQUI, '..', '..', 'feria', 'src', 'main', 'resources', 'assets', 'voltaje_feria', 'ponder'))
os.makedirs(e10.out, exist_ok=True)
P = 'voltaje_feria:'
maq = lambda n, **k: (P + n, {'facing': 'north', 'activa': 'false', **k}, {'id': P + n})
HIERBA = ('minecraft:grass_block', {'snowy': 'false'})
CAMINO = lambda x, z: ('minecraft:smooth_stone',) if (x + z) % 2 else ('minecraft:polished_andesite',)
AIRE = ('minecraft:air',)


def suelo(an, la, camino=lambda x, z: False):
    return {(x, 0, z): CAMINO(x, z) if camino(x, z) else HIERBA for x in range(an) for z in range(la)}


# la montaña: césped, y un paseo delante de la estación
b = suelo(57, 25, lambda x, z: z < 3 and 16 <= x < 41)
b[(24, 1, 2)] = maq('estacion_montana')
b[(56, 20, 24)] = AIRE
b.update({(x, 0, z): AIRE for x in range(57) for z in range(25, 57)})      # build lo hace cuadrado: lo que sobra, vacío
build('montana', 21, b, lado=57)

# la noria
b = suelo(21, 21, lambda x, z: z < 7 or 7 <= x <= 13 and z < 12)
b[(10, 1, 7)] = maq('noria')
b[(20, 20, 20)] = AIRE
build('noria', 21, b, lado=21)

# los coches de choque: la pista en la capa 1, con su borde encima
b = {(x, 0, z): ('minecraft:smooth_stone',) for x in range(11) for z in range(11)}
for x in range(11):
    for z in range(11):
        dentro = 2 <= x <= 9 and 3 <= z <= 9
        b[(x, 1, z)] = (P + 'pista_choque',) if dentro else ('minecraft:red_concrete',) if (x + z) % 2 else ('minecraft:white_concrete',)
        if not dentro and 1 <= x <= 10 and 2 <= z <= 10:
            b[(x, 2, z)] = ('minecraft:smooth_quartz_slab', {'type': 'bottom', 'waterlogged': 'false'})
b[(1, 2, 1)] = maq('cabina_choque')
b[(10, 5, 10)] = AIRE
build('choque', 6, b, lado=11)

# el parque: la taquilla, los puestos y dos filas de postes
b = suelo(13, 13, lambda x, z: 4 <= x <= 8 or 6 <= z <= 8)
b[(6, 1, 3)], b[(3, 1, 7)], b[(9, 1, 7)] = maq('taquilla'), maq('puesto_algodon'), maq('martillo_feria')
for x in (1, 11):
    for z in (1, 6, 11):
        for y in (1, 2, 3):
            b[(x, y, z)] = (P + 'poste_luces', {'punta': 'true' if y == 3 else 'false'}, *([{'id': P + 'poste_luces'}] if y == 3 else []))
b[(12, 7, 12)] = AIRE
build('parque', 8, b, lado=13)

# las carreras: la torre de meta en un anillo de césped, el mismo ya asfaltado y con barreras, y el taller
import math  # noqa: E402
torre = (P + 'torre_meta', {'facing': 'south', 'activa': 'false'}, {'id': P + 'torre_meta'})
b = suelo(25, 25)
b[(12, 1, 1)] = torre
b[(11, 1, 1)] = ('minecraft:chest', {'facing': 'south', 'type': 'single', 'waterlogged': 'false'}, {'id': 'minecraft:chest'})
b[(24, 8, 24)] = AIRE
build('circuito', 9, b, lado=25)
del b[(11, 1, 1)]
for x in range(25):
    for z in range(25):
        r = math.hypot(x - 12, z - 12)
        if 5.5 <= r <= 10.6:
            b[(x, 0, z)] = (P + ('linea_meta' if x == 12 and z < 12 else 'piano' if r < 6.3 or r > 9.8 else 'asfalto'),)
for g in list(range(30, 65, 6)) + list(range(120, 155, 6)) + list(range(210, 245, 6)) + list(range(300, 335, 6)):
    b[(math.floor(12.5 + 11.6 * math.sin(math.radians(g))), 1, math.floor(12.5 - 11.6 * math.cos(math.radians(g))))] = (P + 'barrera_neumaticos',)
for x in range(10, 15):
    b[(x, 1, 24)] = (P + 'valla_anuncios', {'facing': 'north'})
for x, c in ((11, 'plata'), (12, 'oro'), (13, 'bronce')):
    b[(x, 1, 12)] = ('minecraft:smooth_quartz',)
    b[(x, 2, 12)] = (P + 'copa_' + c, {'facing': 'north'})
build('carrera', 9, b, lado=25)
b = {(x, 0, z): (P + 'asfalto',) if 1 <= z <= 5 else ('minecraft:polished_andesite',) for x in range(9) for z in range(9)}
b[(4, 1, 6)] = maq('taller_carreras')
b[(1, 1, 7)] = b[(7, 1, 7)] = (P + 'barrera_neumaticos',)
b[(8, 5, 8)] = AIRE
build('taller', 6, b, lado=9)

"""Estructuras de las escenas Ponder de Voltaje: Espacio.  python3 herramientas/ponder/estructuras_espacio.py
(al importar estructuras_v10 se vuelven a escribir las de Voltaje v0.10: luego hay que dejarlas como estaban con git checkout)"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
if len(sys.argv) < 2:
    sys.argv.append(os.path.join(AQUI, '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje', 'ponder'))
import estructuras_v10 as e10  # noqa: E402
from estructuras_v10 import bat  # noqa: E402

SALIDA = os.path.abspath(os.path.join(AQUI, '..', '..', 'espacio', 'src', 'main', 'resources', 'assets', 'voltaje_espacio', 'ponder'))
os.makedirs(SALIDA, exist_ok=True)
e10.out = SALIDA


def e(n, **p):
    return (f'voltaje_espacio:{n}', p)


def maquina(n):
    return e(n, activa='false')


# el suelo de la Luna en vez del ajedrezado blanco
LUNA = {(x, 0, z): e('regolito' if (x * 7 + z * 5) % 9 else 'regolito_oscuro') for x in range(5) for z in range(5)}
# Ponder no pone nada fuera del tamaño de la estructura: un aire en la esquina de arriba lo agranda
AIRE = lambda alto: {(4, alto - 1, 4): ('minecraft:air',)}

pista = {(x, 1, z): ('voltaje:suelo_plataforma', {'parte': '64'}) for x in (1, 2, 3) for z in (1, 2, 3)}
pista[(2, 1, 2)] = ('voltaje:plataforma_lanzamiento', {'formado': 'false'})
e10.build('cohete_lunar', 12, {**pista, **AIRE(12)})
e10.build('traje_espacial', 4, {**LUNA, **AIRE(4)})
# una habitación con las paredes de atrás de paneles, y las de delante (norte y oeste, donde mira la cámara) y el techo de
# cristal normal para que se vea dentro (detrás del de base, que es translúcido, Ponder no enseña a nadie). Con una puerta de hierro
sala = {(x, y, z): e('panel_base') if y < 4 and (x == 4 or z == 4) and not (y == 2 and 0 < x + z - 4 < 4) else ('minecraft:glass',)
        for x in range(5) for z in range(5) for y in range(1, 5) if x in (0, 4) or z in (0, 4) or y == 4}
for y, mitad in ((1, 'lower'), (2, 'upper')):
    sala[(1, y, 0)] = ('minecraft:iron_door', {'facing': 'south', 'half': mitad, 'hinge': 'left', 'open': 'false', 'powered': 'false'})
e10.build('generador_oxigeno', 6, {**LUNA, **sala, (2, 1, 3): maquina('generador_oxigeno'), (3, 1, 3): bat('west'), **AIRE(6)})
e10.build('generador_gravedad', 5, {(2, 1, 2): maquina('generador_gravedad'), (2, 1, 3): bat('north'), **AIRE(5)})
geoda = {(0, 1, 3): e('roca_helio'), (0, 1, 4): e('roca_helio'), (1, 1, 4): e('roca_helio'), (0, 2, 4): e('roca_helio'), (0, 2, 3): e('cristal_helio', facing='up', waterlogged='false'),
         (1, 2, 4): e('cristal_helio', facing='up', waterlogged='false'), (0, 1, 2): e('cristal_helio', facing='north', waterlogged='false')}
e10.build('generador_helio', 4, {**geoda, (2, 1, 2): maquina('generador_helio'), (3, 1, 2): bat('west')})
menas = {(1, 1, 3): e('mena_titanio'), (2, 1, 3): e('mena_hierro_lunar'), (3, 1, 3): e('mena_litio_lunar'), **{(x, 1, 4): e('piedra_lunar') for x in range(5)}, (0, 1, 3): e('piedra_lunar'),
         (4, 1, 3): e('piedra_lunar'), (1, 2, 4): e('piedra_lunar'), (2, 2, 4): e('regolito'), (3, 2, 4): e('regolito')}
e10.build('la_luna', 6, {**LUNA, **menas, (3, 1, 1): e('bandera', facing='north'), **AIRE(6)})
# la esclusa: dos compuertas de 3x3 una enfrente de la otra; el pasillo, de cristal normal para que se vea dentro
c = {(x, y, z): e('compuerta_esclusa', axis='x', open='false') for x in (1, 2, 3) for y in (1, 2, 3) for z in (0, 4)}
c.update({(x, y, z): e('panel_base') for x in (0, 4) for y in (1, 2, 3, 4) for z in (0, 4)}); c.update({(x, 4, z): e('panel_base') for x in (1, 2, 3) for z in (0, 4)})
c.update({(4, y, z): e('panel_base') for y in (1, 2, 3, 4) for z in (1, 2, 3)})
c.update({(0, y, z): ('minecraft:glass',) for y in (1, 2, 3, 4) for z in (1, 2, 3)}); c.update({(x, 4, z): ('minecraft:glass',) for x in (1, 2, 3) for z in (1, 2, 3)})
e10.build('compuerta_esclusa', 6, {**LUNA, **c, **AIRE(6)})
e10.build('huerto_espacial', 4, {(1, 1, 2): maquina('huerto_espacial'), (3, 1, 2): maquina('huerto_espacial'), (2, 1, 2): bat('west'), **AIRE(4)})
e10.build('rover', 6, {**LUNA, (0, 1, 0): e('piedra_lunar'), (0, 1, 1): e('regolito'), (4, 1, 4): e('regolito'), **AIRE(6)})
# lo de Marte: el cohete grande, el de carga con su torre (de cuatro bloques) y los minerales
e10.build('cohete_marciano', 18, {**pista, **AIRE(18)})
torre = {(4, 1 + n, 2): e('torre_carga', facing='west', parte=str(n)) for n in range(4)}
e10.build('torre_carga', 11, {**pista, **torre, (4, 1, 1): ('minecraft:hopper', {'enabled': 'true', 'facing': 'south'}), (4, 2, 1): ('minecraft:barrel', {'facing': 'up', 'open': 'false'}), **AIRE(11)})
MARTE = {(x, 0, z): e('arena_marciana' if (x * 7 + z * 5) % 9 else 'arena_marciana_oscura') for x in range(5) for z in range(5)}
menas = {(1, 1, 3): e('mena_wolframio'), (2, 1, 3): e('mena_olivino'), (3, 1, 3): e('mena_hematites'), **{(x, 1, 4): e('roca_marciana') for x in range(5)}, (0, 1, 3): e('roca_marciana_oscura'),
         (4, 1, 3): e('roca_marciana_oscura'), **{(x, 2, 4): e('roca_marciana_clara') for x in (1, 2, 3, 4)}, (3, 3, 4): e('roca_marciana'), (4, 3, 4): e('roca_marciana'), (4, 2, 3): e('roca_marciana_clara')}
e10.build('marte', 6, {**MARTE, **menas, (3, 1, 1): ('minecraft:smithing_table',), **AIRE(6)})
print('hecho')

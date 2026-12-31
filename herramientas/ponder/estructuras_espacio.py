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
# la estación: el final del núcleo (al sur) y un nudo, dado la vuelta para que la cámara, que mira desde el noroeste, vea el puerto
sys.path.insert(0, os.path.join(AQUI, '..', 'estructuras'))
import estacion as est  # noqa: E402

OTRA = {'north': 'south', 'south': 'north'}


def modulo(hacer):
    hecho = []
    guardar, est.Modulo.guardar = est.Modulo.guardar, lambda m: hecho.append(m)
    hacer()
    est.Modulo.guardar = guardar
    return hecho[0]


b = {(x, 0, z): ('minecraft:air',) for x in range(11) for z in range(11)}
for (x, y, z), (n, p, _) in modulo(est.nudo).b.items():
    b[(x + 2, y + 1, 6 - z)] = (n, {k: OTRA.get(v, v) for k, v in p.items()})
for (x, y, z), (n, p, _) in modulo(est.nucleo).b.items():
    # del núcleo, las cuatro últimas rebanadas, sin lo de arriba
    if z >= 22 and 7 <= x <= 13 and y < 7:
        b[(x - 5, y + 1, 7 + 25 - z)] = (n, {k: OTRA.get(v, v) for k, v in p.items()})
b[(10, 9, 10)] = ('minecraft:air',)
e10.build('estacion', 10, b, 11)
nido = {(x, 0, z): e('resina_alienigena' if (x * 7 + z * 5) % 11 else 'bioluz') for x in range(5) for z in range(5)}
nido.update({(4, 1, 3): e('huevo_alienigena'), (3, 1, 4): e('huevo_alienigena'), (0, 1, 4): e('bloque_quitina'), (0, 2, 4): e('bloque_quitina'), (4, 1, 4): e('resina_alienigena'), (4, 2, 4): e('bioluz')})
e10.build('selenitas', 7, {**nido, **AIRE(7)})
# Europa: el hielo con su grieta y un géiser; el fondo para el batiscafo, la fumarola con lo que crece alrededor, y el barro para los bichos
raja = {(0, 2), (1, 2), (2, 2), (2, 1), (3, 1), (4, 0), (4, 1)}
HELADO = {(x, 0, z): e('hielo_rojizo' if (x, z) in raja else 'escarcha_europea' if (x * 7 + z * 5) % 9 < 6 else 'hielo_europeo') for x in range(5) for z in range(5)}
planta = lambda n, punta=True: e(n, waterlogged='false', punta='true' if punta else 'false')
e10.build('europa', 8, {**HELADO, (2, 1, 2): e('geiser'), (4, 1, 4): e('hielo_europeo'), (3, 1, 4): e('hielo_europeo'), (4, 2, 4): e('escarcha_europea'), (4, 1, 3): e('escarcha_europea'), (0, 1, 4): e('escarcha_europea'), **AIRE(8)})
BARRO = {(x, 0, z): e('sedimento_abisal' if (x * 7 + z * 5) % 8 else 'roca_europea') for x in range(5) for z in range(5)}
e10.build('batiscafo', 7, {**BARRO, (2, 1, 2): e('fumarola'), (0, 1, 4): planta('alga_luminosa', False), (0, 2, 4): planta('alga_luminosa', False), (0, 3, 4): planta('alga_luminosa'), (4, 1, 4): planta('coral_luminoso'),
                          (4, 1, 0): planta('coral_luminoso'), (0, 1, 1): planta('gusano_tubo'), **AIRE(7)})
e10.build('generador_hidrotermal', 6, {**BARRO, (2, 1, 2): e('roca_fumarola'), (2, 2, 2): e('fumarola'), (3, 1, 2): e('roca_fumarola'), (2, 1, 3): e('roca_fumarola'), (1, 1, 3): planta('gusano_tubo'), (3, 1, 1): planta('gusano_tubo'),
                                      (0, 1, 2): planta('gusano_tubo', False), (0, 2, 2): planta('gusano_tubo'), (1, 1, 1): e('nodulo_metalico'), (4, 1, 3): e('mena_cristal_abisal'), (4, 1, 4): e('roca_europea'), (3, 1, 4): e('roca_europea'),
                                      (4, 2, 4): e('mena_cristal_abisal'), (0, 1, 4): planta('coral_luminoso'), **AIRE(6)})
e10.build('oceano_europa', 6, {**BARRO, (0, 1, 4): planta('alga_luminosa', False), (0, 2, 4): planta('alga_luminosa', False), (0, 3, 4): planta('alga_luminosa'), (4, 1, 4): planta('coral_luminoso'), (4, 1, 2): planta('coral_luminoso'), **AIRE(6)})
# el cinturón: una roca con sus tres clases de mineral; la pared que pica la nave; la explanada del terraformador y la del portal
ROCA = {(x, 0, z): e('regolito_asteroide' if (x * 7 + z * 5) % 3 else 'roca_asteroide') for x in range(5) for z in range(5)}
r = {(x, y, z): e('roca_asteroide') for x in range(2, 5) for y in (1, 2, 3) for z in (3, 4)}
r.update({(2, 1, 4): e('mena_platino'), (3, 1, 4): e('mena_iridio'), (4, 1, 4): e('hierro_meteorico'), (2, 2, 4): e('mena_diamante_asteroide'), (3, 2, 4): e('mena_platino'), (4, 2, 4): e('hielo_cometa'), (2, 2, 3): e('mena_oro_asteroide'),
          (4, 3, 4): e('hielo_cometa'), (4, 2, 3): e('hierro_meteorico'), (1, 1, 4): e('roca_asteroide'), (0, 1, 4): e('hielo_cometa')})
del r[(2, 3, 3)], r[(3, 3, 3)]
e10.build('cinturon', 6, {**ROCA, **r, **AIRE(6)})
r = {(x, y, z): e('mena_platino' if (x, y, z) in ((3, 2, 1), (3, 3, 2), (4, 2, 3)) else 'hierro_meteorico' if (x * 5 + y * 3 + z * 7) % 6 == 0 else 'roca_asteroide') for x in (3, 4) for y in (1, 2, 3, 4) for z in range(5)}
r[(4, 1, 0)] = e('mena_iridio')
e10.build('nave_minera', 6, {**{(x, 0, z): e('casco_estacion' if (x + z) % 2 else 'panel_base') for x in range(5) for z in range(5)}, **r, **AIRE(6)})
G = range(9)
e10.build('terraformador', 10, {**{(x, 0, z): e('arena_marciana' if (x * 7 + z * 5) % 9 else 'arena_marciana_oscura') for x in G for z in G}, (4, 1, 4): e('terraformador', activa='false', facing='north'), (8, 9, 8): ('minecraft:air',)}, 9)
e10.build('portal_estelar', 9, {**{(x, 0, z): e('panel_base' if (x + z) % 2 else 'ladrillos_lunares') for x in G for z in G}, (4, 1, 4): e('portal_estelar', activa='false', facing='north'), (8, 8, 8): ('minecraft:air',)}, 9)
# Venus: el suelo que quema con su drusa y una mesa de herrería; el borde con su cabrestante; una esquina de ciudad; y la pista del globo
SUELOV = {(x, 0, z): e('roca_cuarteada' if (x * 7 + z * 5) % 11 == 0 else 'polvo_venusiano' if (x * 5 + z * 3) % 4 == 0 else 'roca_venusiana') for x in range(5) for z in range(5)}
e10.build('venus', 6, {**SUELOV, (3, 1, 1): ('minecraft:smithing_table',), (3, 1, 3): e('mena_bismuto'), (2, 1, 4): e('drusa_bismuto', facing='up', waterlogged='false'), (4, 1, 4): e('roca_venusiana'), (3, 1, 4): e('roca_venusiana'),
                       (3, 2, 3): e('drusa_bismuto', facing='up', waterlogged='false'), (4, 1, 3): e('roca_venusiana'), (4, 2, 4): e('mena_bismuto'), (4, 3, 4): e('drusa_bismuto', facing='up', waterlogged='false'), (3, 2, 4): e('roca_venusiana'),
                       **AIRE(6)})
borde = {(x, y, z): e('suelo_ciudad' if y == 6 else 'casco_ciudad') for x in range(5) for y in range(1, 7) for z in (3, 4)}
e10.build('cabrestante', 13, {**SUELOV, **borde, (2, 7, 3): e('cabrestante', activa='false', facing='north'), (3, 7, 4): bat('north'), (2, 7, 4): ('voltaje:cable',), (4, 7, 4): e('luz_ciudad'), **AIRE(13)})
CIUDAD = {(x, 0, z): e('suelo_ciudad') for x in range(5) for z in range(5)}
e10.build('corazon_ciudad', 6, {**CIUDAD, (1, 1, 2): e('corazon_ciudad', activa='false', facing='north'), (3, 1, 2): ('create:fluid_tank', {'bottom': 'true', 'top': 'true', 'shape': 'window'}),
                                (3, 2, 2): e('condensador_nubes', activa='false', facing='north'), (1, 1, 3): bat('north'), (4, 1, 4): e('luz_ciudad'), (0, 1, 4): e('luz_ciudad'), **AIRE(6)})
e10.build('globo_venusiano', 14, {**CIUDAD, (0, 1, 0): e('luz_ciudad'), (4, 1, 4): e('luz_ciudad'), **AIRE(14)})
print('hecho')

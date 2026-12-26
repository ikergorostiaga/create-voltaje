"""Las estructuras del cinturón de asteroides: el puesto minero al que se llega (una pista, el taller con aire, la torre de perforación y
las patas clavadas en la roca) y el pecio, un carguero partido en dos que flota a la deriva.     python3 herramientas/estructuras/asteroides.py
"""
import json
import math

from marte import NADA, Estructura, azar, mio

PANEL, CRISTAL, LUZ, TITANIO, VIGA, CASCO, ORO, COMPUERTA, ROCA = (mio(n) for n in (
    'panel_base', 'cristal_base', 'luz_base', 'bloque_titanio', 'viga_estacion', 'casco_estacion', 'lamina_dorada', 'compuerta_esclusa', 'roca_asteroide'))
CABLE = 'voltaje:cable_oro'
S = 14                          # la altura del suelo del puesto dentro de la estructura (Asteroides.PUESTO)
C = 15                          # la x del centro; la pista tiene el suyo en z = 8
DIARIO = [
    'Puesto minero Ceres\n\nTurno 1. La roca de abajo es casi toda metal. En dos semanas hemos sacado más hierro que en un año en la Tierra.',
    'Turno 14. Los de carbono parecen feos, pero dentro llevan diamantes. Los de hielo no valen nada... hasta que se te acaba el agua.',
    'Turno 30. Los grandes de verdad tienen corazón: una cueva en el centro forrada de iridio. Hay que llegar con la nave: a pico no acabas nunca.',
    'Turno 41. Dos drones de perforación no contestan. Uno ha cortado la antena con el láser.',
    'Turno 43. Han sido todos. Disparan a lo que se mueve. Avisan con una raya roja antes de tirar: si la ves, quítate de en medio.',
    'Turno 44. Nos vamos en el carguero. Dejo la luz encendida por si alguien llega.',
]


def libro():
    return {'id': 'minecraft:lectern', 'Page': ('int', 0), 'Book': {'id': 'minecraft:written_book', 'count': ('int', 1), 'components': {'minecraft:written_book_content': {
        'title': {'raw': 'Diario del puesto'}, 'author': 'Capataz Ruiz', 'pages': ('list', 10, [{'raw': json.dumps(p, ensure_ascii=False)} for p in DIARIO])}}}}


def puesto():
    e = Estructura('puesto_minero', 31, 34, 31)
    pon = e.pon

    # ------------------------------------------------------------ las patas, clavadas en el asteroide
    for x, z in ((C - 5, 5), (C + 5, 5), (C - 6, 18), (C + 6, 18), (C - 6, 27), (C + 6, 27), (C, 12)):
        for y in range(S):
            pon(x, y, z, VIGA)
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            pon(x + a, S - 1, z + b, VIGA)
            if (x, z) != (C, 12):
                pon(x + a, 0, z + b, TITANIO)
    # ------------------------------------------------------------ la pista
    for x in range(C - 7, C + 8):
        for z in range(1, 16):
            d = math.hypot(x - C, z - 8)
            if d > 7.3:
                continue
            borde = d > 6.3
            raya = 4.4 < d <= 5.4
            pon(x, S, z, ('yellow_concrete' if (math.floor(math.atan2(z - 8, x - C) / math.pi * 12)) % 2 else 'black_concrete') if borde else 'white_concrete' if raya else PANEL if d > 5.4 else CASCO)
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        pon(C + round(6.7 * math.cos(a)), S, 8 + round(6.7 * math.sin(a)), LUZ)
    for x in range(C - 1, C + 2):
        for z in range(7, 10):
            pon(x, S, z, 'voltaje:suelo_plataforma')
    pon(C, S, 8, 'voltaje:plataforma_lanzamiento', {'id': 'voltaje:plataforma_lanzamiento', 'Gasolina': {'Fluid': {'id': 'voltaje:gasolina', 'amount': ('int', 8000)}}})
    # ------------------------------------------------------------ el taller: 13 de ancho, 11 de fondo y 6 de alto, con el techo en bisel
    x0, x1, z0, z1, alto = C - 6, C + 6, 17, 28, S + 6
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            pon(x, S, z, PANEL if (x - x0) % 4 and (z - z0) % 4 else CASCO)
            pon(x, S - 1, z, CASCO)
            for y in range(S + 1, alto + 1):
                lado = x in (x0, x1)
                fondo = z in (z0, z1)
                techo = y == alto
                if techo and (lado or fondo):
                    continue
                if lado or fondo or techo:
                    esquina = lado and fondo
                    b = CASCO
                    if esquina:
                        b = VIGA
                    elif y == S + 1 or y == S + 5:
                        b = PANEL
                    elif lado and y in (S + 3, S + 4) and (z - z0) % 4 in (1, 2, 3):
                        b = CRISTAL
                    elif z == z1 and y in (S + 3, S + 4) and abs(x - C) <= 3:
                        b = CRISTAL
                    elif techo:
                        b = LUZ if (x - x0) % 4 == 2 and (z - z0) % 4 == 2 else CASCO
                    pon(x, y, z, b)
                else:
                    pon(x, y, z, 'air')
            if x in (x0, x1) or z in (z0, z1):
                pon(x, alto, z, ORO if (x + z) % 5 else CASCO)
    # la esclusa: dos compuertas de 3x3 y un pasillo corto hacia la pista
    for z in (z0, z0 + 3):
        for x in range(C - 2, C + 3):
            for y in range(S + 1, S + 5):
                puerta = abs(x - C) <= 1 and y <= S + 3
                pon(x, y, z, COMPUERTA if puerta else CASCO, {'id': COMPUERTA, 'Modo': ('int', 0)} if puerta else None, **({'axis': 'x'} if puerta else {}))
    for z in (z0 + 1, z0 + 2):
        for x in range(C - 2, C + 3):
            for y in range(S + 1, S + 5):
                pon(x, y, z, 'air' if abs(x - C) <= 1 and y <= S + 3 else LUZ if y == S + 4 and x == C else CASCO)
    # dentro: aire, corriente, el taller, dos literas y el diario
    aire = lambda x, z: pon(x, S + 1, z, mio('generador_oxigeno'), {'id': mio('generador_oxigeno'), 'Energia': ('int', 20000),
                            'Hielo': {'Size': ('int', 1), 'Items': ('list', 10, [{'id': mio('hielo_cometa'), 'count': ('int', 32), 'Slot': ('int', 0)}])}}, activa=False)
    aire(x0 + 1, z0 + 5); aire(x0 + 1, z0 + 7); aire(x0 + 1, z0 + 9)
    for z in range(z0 + 4, z1):         # el cable va por debajo del suelo
        pon(x0 + 1, S, z, CABLE)
    for x in range(x0 + 1, x1):
        pon(x, S, z1 - 1, CABLE)
    pon(x0 + 3, S + 1, z1 - 1, mio('generador_helio'), {'id': mio('generador_helio'), 'Energia': ('int', 200000),
        'Cristales': {'Size': ('int', 1), 'Items': ('list', 10, [{'id': mio('helio3'), 'count': ('int', 8), 'Slot': ('int', 0)}])}}, activa=False)
    pon(x0 + 5, S + 1, z1 - 1, 'voltaje:bateria', {'id': 'voltaje:bateria', 'Energy': ('int', 100000)}, facing='north', carga=4)
    pon(x1 - 1, S + 1, z1 - 1, 'voltaje:poste_carga', None, activa=False)
    pon(x1 - 1, S + 1, z0 + 5, 'crafting_table'); pon(x1 - 1, S + 1, z0 + 6, 'smithing_table')
    pon(x1 - 1, S + 1, z0 + 7, 'blast_furnace', None, facing='west', lit=False)
    e.barril(x1 - 1, S + 1, z0 + 8, 'puesto_minero', 'west'); e.barril(x1 - 1, S + 2, z0 + 8, 'puesto_minero', 'west'); e.barril(x1 - 1, S + 1, z0 + 9, 'puesto_minero', 'west')
    pon(C, S + 1, z1 - 1, 'lectern', libro(), facing='north', has_book=True, powered=False)
    for x, color in ((C + 2, 'orange'), (C - 2, 'gray')):
        for parte, z in (('head', z1 - 1), ('foot', z1 - 2)):
            pon(x, S + 1, z, color + '_bed', {'id': 'minecraft:bed'}, facing='south', part=parte, occupied=False)
    # el techo: la antena cortada y dos rejillas
    for y in range(alto + 1, alto + 4):
        pon(x0 + 3, y, z1 - 3, VIGA)
    pon(x0 + 3, alto + 4, z1 - 3, 'lightning_rod', None, facing='up', powered=False, waterlogged=False)
    for a, b in ((1, 0), (2, 1)):
        pon(x0 + 3 + a, alto + 1 + b, z1 - 3, 'iron_bars', None, **{**NADA, 'west': True})
    # ------------------------------------------------------------ la torre de perforación, al este de la pista
    tx, tz = C + 11, 9
    for y in range(3, 31):
        ancho = 2 if y < S + 6 else 1
        for a in (-ancho, ancho):
            for b in (-ancho, ancho):
                pon(tx + a, y, tz + b, VIGA)
        if y % 4 == 2 or y == S:
            for t in range(-ancho, ancho + 1):
                for a, b in ((t, -ancho), (t, ancho), (-ancho, t), (ancho, t)):
                    pon(tx + a, y, tz + b, VIGA)
        if y < 28:
            pon(tx, y, tz, TITANIO if y % 5 else 'yellow_concrete')
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            pon(tx + a, 31, tz + b, CASCO)
            pon(tx + a, 28, tz + b, 'yellow_concrete' if a or b else TITANIO)
    pon(tx, 32, tz, LUZ); pon(tx, 33, tz, 'redstone_torch', None, lit=True)
    for x in range(C + 7, tx - 1):      # la pasarela
        for z in (8, 9, 10):
            pon(x, S, z, VIGA if z != 9 else PANEL)
    # material tirado por la pista
    e.barril(C + 6, S + 1, 4, None, 'up'); e.barril(C + 5, S + 1, 3, 'puesto_minero', 'south')
    pon(C - 6, S + 1, 11, mio('mena_platino')); pon(C - 5, S + 1, 12, mio('hierro_meteorico')); pon(C - 6, S + 1, 12, mio('hierro_meteorico'))
    pon(C + 4, S + 1, 14, mio('bandera'), {'id': mio('bandera')}, facing='north')
    # el cable que baja de la batería a un poste de carga en la pista, para la nave
    for z in range(12, z0 + 1):
        pon(C - 3, S - 1, z, CABLE)
    for z in range(z0, z1):
        pon(C - 3, S - 1, z, CABLE)
    pon(C - 3, S, z1 - 1, CABLE); pon(C - 3, S, 12, CABLE)
    pon(C - 3, S + 1, 12, 'voltaje:poste_carga', None, activa=False)
    e.guardar()


def pecio():
    """El carguero: la proa con la cabina por un lado, la popa con los motores por el otro, y entre las dos la carga flotando."""
    e = Estructura('pecio_minero', 17, 15, 43)
    pon, cx, cy = e.pon, 8, 7

    def tubo(z, r, hueco, rota=0.0, piel=CASCO):
        for x in range(17):
            for y in range(15):
                d = math.hypot((x - cx) * 0.86, y - cy)
                if d > r + 0.4:
                    continue
                if d > r - 0.7:
                    if azar(x, y, z, 5) < rota:
                        continue
                    ang = abs(x - cx)
                    ventana = piel == CASCO and ang >= r - 0.2 and abs(y - cy) <= 1 and z % 4 in (1, 2)
                    pon(x, y, z, CRISTAL if ventana else ORO if z % 6 == 0 else 'orange_concrete' if y == cy + 2 and ang > 2 else piel)
                elif y == cy - 3 and hueco:
                    pon(x, y, z, PANEL)
                elif not hueco:
                    pon(x, y, z, TITANIO if (x + y) % 3 else 'air')

    # la popa: motores, sala de máquinas y media bodega
    for i, (dx, dy) in enumerate(((-3, 0), (3, 0), (0, 3), (0, -3))):
        for z in range(0, 4):
            r = 1.9 if z == 0 else 1.5
            for x in range(-2, 3):
                for y in range(-2, 3):
                    d = math.hypot(x, y)
                    if d <= r and (z > 1 or d > 0.8):
                        pon(cx + dx + x, cy + dy + y, z, 'netherite_block' if z == 0 else TITANIO)
        pon(cx + dx, cy + dy, 1, 'magma_block')
    for z in range(4, 20):
        tubo(z, 5.4 if z > 5 else 4.6, z > 5, 0 if z < 12 else (z - 11) * 0.09)
    for x in range(cx - 4, cx + 5):     # el mamparo, con su hueco
        for y in range(cy - 4, cy + 5):
            if math.hypot((x - cx) * 0.86, y - cy) < 4.8 and not (x == cx and cy - 2 <= y <= cy - 1):
                pon(x, y, 11, PANEL)
    pon(cx - 2, cy - 2, 7, mio('generador_helio'), None, activa=False); pon(cx + 2, cy - 2, 7, 'voltaje:bateria', None, facing='south', carga=0)
    e.barril(cx + 3, cy - 2, 9, 'pecio_minero', 'west'); e.barril(cx - 3, cy - 2, 9, 'pecio_minero', 'east')
    pon(cx, cy - 2, 9, 'spawner', {'id': 'minecraft:mob_spawner', 'Delay': ('short', 40), 'MinSpawnDelay': ('short', 300), 'MaxSpawnDelay': ('short', 700), 'SpawnCount': ('short', 1),
                                   'MaxNearbyEntities': ('short', 3), 'RequiredPlayerRange': ('short', 24), 'SpawnRange': ('short', 4),
                                   'SpawnData': {'entity': {'id': mio('dron_minero')}, 'custom_spawn_rules': {'block_light_limit': ('list', 3, [('int', 0), ('int', 15)]), 'sky_light_limit': ('list', 3, [('int', 0), ('int', 15)])}}})
    # la carga, a la deriva
    for i in range(16):
        x, y, z = cx - 4 + int(azar(i, 1) * 9), cy - 5 + int(azar(i, 2) * 11), 16 + int(azar(i, 3) * 11)
        if e.es(x, y, z) in (None, 'minecraft:air'):
            q = azar(i, 4)
            if q < 0.3:
                e.barril(x, y, z, 'pecio_minero' if i % 2 else None, ('up', 'north', 'east')[i % 3])
            else:
                pon(x, y, z, mio('hierro_meteorico') if q < 0.55 else mio('mena_platino') if q < 0.7 else CASCO if q < 0.85 else PANEL)
    # la proa, torcida respecto a la popa (sube dos bloques), con la cabina
    cy2 = cy + 1
    for z in range(25, 42):
        r = 5.4 if z < 34 else 5.4 - (z - 33) * 0.52
        for x in range(17):
            for y in range(15):
                d = math.hypot((x - cx - 1) * 0.86, y - cy2)
                if d > r + 0.4 or r < 1:
                    continue
                if d > r - 0.75:
                    if azar(x, y, z, 9) < (0.75 - (z - 25) * 0.13):
                        continue
                    pon(x, y, z, CRISTAL if z > 35 and y >= cy2 and z < 40 else ORO if z % 6 == 0 else 'orange_concrete' if y == cy2 + 2 and abs(x - cx - 1) > 2 and z < 34 else CASCO)
                elif y == cy2 - 3:
                    pon(x, y, z, PANEL)
    px, py = cx + 1, cy2 - 2
    pon(px - 1, py, 36, 'create:orange_seat'); pon(px + 1, py, 36, 'create:orange_seat')
    for x in (px - 1, px, px + 1):
        pon(x, py, 38, TITANIO)
    pon(px, py + 1, 38, 'lever', None, face='floor', facing='north', powered=False)
    e.barril(px - 3, py, 34, 'pecio_minero', 'east'); e.barril(px + 3, py, 33, 'pecio_minero', 'west')
    pon(px + 3, py, 34, 'crafting_table')
    pon(px, cy2 + 4, 33, LUZ); pon(cx, cy + 4, 8, LUZ)
    e.guardar()


puesto()
pecio()

"""La base abandonada de Europa: una caseta sobre el hielo, un pozo con escalera que lo atraviesa y, colgando en el océano, una estación
con piscina, sala de control y cuatro cúpulas (una, inundada).     python3 herramientas/estructuras/europa.py [corte]
"""
import json
import math
import sys

from marte import NADA, Estructura, azar, mio

PANEL, CRISTAL, LUZ, LADRILLO, HIELO, TITANIO, LAMPARA, VIGA = (mio(n) for n in (
    'panel_base', 'cristal_base', 'luz_base', 'ladrillos_europeos', 'hielo_europeo', 'bloque_titanio', 'lampara_abisal', 'viga_estacion'))
SUELO = 60                      # el suelo de la caseta, a ras del hielo (HUNDIDA en datos_europa.py)
C, PZ = 17, 14                  # el centro de la estación y la z del pozo
DIARIO = [
    'Diario de la base Clarke\n\nDía 1. Treinta metros de hielo, y debajo un mar entero. Hemos colgado la estación del pozo. Nadie duerme: miramos por las ventanas.',
    'Día 9. Hay luz ahí abajo. Algas, corales, medusas. Donde salen fumarolas el agua quema, y la vida se amontona alrededor.',
    'Día 23. El traje cruje a partir de 45 metros. Con los cristales del fondo he hecho un visor que aguanta cualquier presión.',
    'Día 31. Los rapes llevan un farolillo colgando de la frente. Si una luz amarilla viene hacia ti, no es un alga.',
    'Día 40. He puesto en marcha la baliza de sónar con uno de los cristales. Cinco pitidos.\n\nAlgo ha contestado.',
    'Día 41. Se ha llevado la cúpula norte de un bocado. Abre la boca justo antes de embestir: ahí es donde le duele.\n\nNo volváis a encender la baliza.',
]


def libro():
    paginas = ('list', 10, [{'raw': json.dumps(p, ensure_ascii=False)} for p in DIARIO])
    return {'id': 'minecraft:lectern', 'Page': ('int', 0), 'Book': {'id': 'minecraft:written_book', 'count': ('int', 1), 'components': {
        'minecraft:written_book_content': {'title': {'raw': 'Diario de la base'}, 'author': 'Dra. Clarke', 'pages': paginas}}}}


def base():
    e = Estructura('base_europa', 35, 74, 35)
    pon = e.pon

    # ------------------------------------------------------------ el cuerpo central: abajo la piscina, arriba la sala de control
    piscina = lambda x, z: abs(x - C) <= 2 and abs(z - 18) <= 2 and not (abs(x - C) == 2 and abs(z - 18) == 2)
    for x in range(C - 6, C + 7):
        for z in range(C - 6, C + 7):
            d = math.hypot(x - C, z - C)
            if d > 5.55:
                continue
            muro = d > 4.5
            nervio = min(abs(x - C), abs(z - C)) < 1 or abs(abs(x - C) - abs(z - C)) < 1
            for y in range(7, 19):
                if y == 7:
                    if d < 5.2 and not piscina(x, z):
                        pon(x, y, z, LUZ if max(abs(x - C), abs(z - 18)) == 3 and (x + z) % 2 else PANEL)
                elif y == 8:
                    pon(x, y, z, 'water', None, level=0) if piscina(x, z) else pon(x, y, z, 'yellow_concrete' if max(abs(x - C), abs(z - 18)) <= 3 and not muro and z > 15 and (x + z) % 2 else PANEL)
                elif y == 13:
                    pon(x, y, z, TITANIO if muro else CRISTAL if math.hypot(x - C, z - 18) < 2.3 else PANEL)
                elif y == 17:
                    pon(x, y, z, LUZ if (abs(x - C), abs(z - C)) in ((3, 0), (0, 3), (2, 2)) else PANEL)
                elif y == 18:
                    if d < 3.6:
                        pon(x, y, z, PANEL)
                elif muro:
                    ventana = (y in (14, 15) or y == 10) and not nervio
                    pon(x, y, z, CRISTAL if ventana else PANEL)
                else:
                    pon(x, y, z, 'air')
    for y in (9, 11):       # luces de la sala de la piscina, en las cuatro esquinas del muro
        for a, b in ((4, 3), (-4, 3), (4, -3), (-4, -3)):
            if e.es(C + a, y, C + b) == PANEL:
                pon(C + a, y, C + b, LUZ)

    # ------------------------------------------------------------ las cuatro cúpulas y sus pasillos
    for nombre, dx, dz in (('invernadero', 1, 0), ('dormitorio', -1, 0), ('laboratorio', 0, 1), ('inundada', 0, -1)):
        cx, cz, rota = C + dx * 12, C + dz * 12, nombre == 'inundada'
        dentro = ('water', None) if rota else ('air', None)
        agua = {'level': 0} if rota else {}
        for x in range(cx - 5, cx + 6):
            for z in range(cz - 5, cz + 6):
                for y in range(6, 16):
                    d = math.dist((x, y * 1.05, z), (cx, 10 * 1.05, cz))
                    if d > 4.5 or not (0 <= x < 35 and 0 <= z < 35):
                        continue
                    lejos = math.dist((x, y, z), (cx + dx * 4, 11, cz + dz * 4))
                    if y <= 8:
                        pon(x, y, z, PANEL if y < 8 or d > 3.5 or (x + z) % 5 else LUZ)
                        if rota and lejos < 2.4 + azar(x, y, z):
                            pon(x, y, z, *dentro, **agua)
                    elif d > 3.5:
                        costilla = min(abs(x - cx), abs(z - cz)) < 1 or abs(abs(x - cx) - abs(z - cz)) < 1 and y < 13
                        if rota and lejos < 3.6 + azar(x, y, z, 2) * 0.9:
                            pon(x, y, z, *dentro, **agua)
                        else:
                            pon(x, y, z, PANEL if costilla or y == 9 else CRISTAL)
                    else:
                        pon(x, y, z, *dentro, **agua)
        for k in range(5, 10):
            for lado in range(-2, 3):
                for y in range(8, 13):
                    x, z = C + dx * k + dz * lado, C + dz * k + dx * lado
                    canto = abs(lado) == 2 or y in (8, 12)
                    if abs(lado) == 2 and y in (8, 12):
                        continue
                    if canto:
                        if k <= 8 and not (y in (8,) and k == 9):
                            pon(x, y, z, PANEL if y in (8, 12) and lado else LUZ if y == 12 and k == 7 else PANEL if y in (8, 12) or k in (5, 8) else CRISTAL)
                    elif rota and k == 6:
                        pon(x, y, z, CRISTAL)          # el mamparo que salvó al resto
                    elif rota and k > 6:
                        pon(x, y, z, *dentro, **agua)
                    elif rota and k == 5:
                        pon(x, y, z, 'air')
                    else:
                        pon(x, y, z, 'air')
        # el foco de cada cúpula por fuera, arriba y abajo, y la viga que la sujeta al pozo
        pon(cx, 15, cz, LAMPARA)
        pon(cx, 5, cz, LAMPARA)
        for k in range(6, 12):
            pon(C + dx * k, 16 + (11 - k) // 3, C + dz * k, VIGA)
    # lo de dentro. El invernadero:
    gx, gz = C + 12, C
    for x, z in ((gx - 1, gz - 2), (gx, gz - 2), (gx + 1, gz - 2), (gx - 1, gz + 2), (gx, gz + 2), (gx + 1, gz + 2)):
        pon(x, 8, z, 'coarse_dirt')
        pon(x, 9, z, *(('dead_bush',) if azar(x, z, 5) < 0.6 else ('air',)))
    pon(gx + 2, 9, gz - 1, mio('huerto_espacial'), None, activa=False); pon(gx + 2, 9, gz + 1, mio('huerto_espacial'), None, activa=False)
    e.barril(gx + 2, 9, gz, 'base_europa')
    # el dormitorio, con el diario
    bx, bz = C - 12, C
    for z in (bz - 2, bz + 2):
        pon(bx, 9, z, 'cyan_bed', {'id': 'minecraft:bed'}, facing='west', part='foot', occupied=False)
        pon(bx - 1, 9, z, 'cyan_bed', {'id': 'minecraft:bed'}, facing='west', part='head', occupied=False)
    pon(bx - 2, 9, bz, 'lectern', libro(), facing='east', has_book=True, powered=False)
    e.barril(bx - 2, 9, bz + 1, 'base_europa'); e.barril(bx - 2, 9, bz - 1); pon(bx - 2, 10, bz - 1, 'lantern', hanging=False, waterlogged=False)
    # el laboratorio, con la baliza
    lx, lz = C, C + 12
    pon(lx, 9, lz + 2, mio('baliza_sonar'), None, pitidos=0)
    pon(lx + 2, 9, lz - 1, mio('generador_oxigeno'), None, activa=False)
    pon(lx - 2, 9, lz + 1, 'smithing_table'); pon(lx - 2, 9, lz, 'crafting_table'); pon(lx + 2, 9, lz, mio('mena_cristal_abisal')); pon(lx + 2, 10, lz, mio('lampara_abisal'))
    e.barril(lx + 2, 9, lz + 1, 'base_europa')
    pon(lx - 2, 9, lz - 1, 'brewing_stand', {'id': 'minecraft:brewing_stand'}, has_bottle_0=False, has_bottle_1=False, has_bottle_2=False)
    # y en la inundada, lo que no les dio tiempo a sacar
    e.barril(C - 2, 9, C - 13, 'base_europa'); e.barril(C - 2, 9, C - 12); e.barril(C + 2, 9, C - 13, 'base_europa')
    for x, z in ((C + 1, C - 14), (C - 1, C - 11), (C + 2, C - 11)):
        pon(x, 9, z, mio('alga_luminosa'), None, waterlogged=True, punta=False); pon(x, 10, z, mio('alga_luminosa'), None, waterlogged=True, punta=True)
    # la sala de la piscina y la de control
    pon(C - 4, 9, C + 1, mio('generador_oxigeno'), None, activa=False); e.barril(C + 4, 9, C + 1); e.barril(C + 4, 10, C + 1)
    pon(C - 3, 9, C - 2, 'voltaje:bateria')
    for x, z, cara in ((C - 1, C + 4, 'south'), (C, C + 4, 'south'), (C + 1, C + 4, 'south')):
        pon(x, 14, z, 'smooth_quartz_stairs', None, facing='south', half='top', shape='straight', waterlogged=False)
        pon(x, 15, z, 'light_gray_carpet' if x != C else 'daylight_detector', *((None,) if x != C else ({'id': 'minecraft:daylight_detector'},)), **({} if x != C else {'inverted': False, 'power': 0}))
    pon(C, 14, C + 2, 'cyan_terracotta'); e.barril(C - 4, 14, C, 'base_europa', 'east'); pon(C + 4, 14, C, 'jukebox', {'id': 'minecraft:jukebox'}, has_record=False)
    pon(C + 4, 14, C - 1, 'voltaje:bateria')

    # ------------------------------------------------------------ el pozo, desde la caseta hasta la piscina
    for y in range(18, SUELO + 1):
        anillo = (y - 18) % 7 == 0
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                x, z = C + dx, PZ + dz
                if abs(dx) == 2 and abs(dz) == 2:
                    continue
                if abs(dx) + abs(dz) <= 1:
                    if y < SUELO:
                        pon(x, y, z, 'air')
                    continue
                if y == SUELO:
                    continue
                ventana = y < 36 and not anillo and dz != -2 and (dx == 0 or dz == 0)
                pon(x, y, z, TITANIO if anillo and (dx == 0 or dz == 0) and dz != -2 else LUZ if anillo and dz == 1 and abs(dx) == 2 else CRISTAL if ventana else PANEL)
        if anillo and 20 < y < 40:
            for a, b in ((3, 0), (-3, 0), (0, 3)):
                pon(C + a, y, PZ + b, LAMPARA)

    # ------------------------------------------------------------ la caseta y la pista, sobre el hielo
    for x in range(C - 6, C + 7):
        for z in range(PZ - 6, 33):
            d, p = math.hypot(x - C, z - PZ), math.hypot(x - C, z - 27)
            pozo = abs(x - C) <= 2 and abs(z - PZ) <= 2 and not (abs(x - C) == 2 and abs(z - PZ) == 2)
            if (d < 5.5 or p < 5 or abs(x - C) < 2 and PZ < z < 27):
                for y in range(SUELO - 3, SUELO):
                    if not pozo:
                        pon(x, y, z, HIELO)
                pon(x, SUELO, z, PANEL if d < 5.5 else LUZ if 3.9 < p < 5 and (x == C or z == 27) else 'cyan_concrete' if abs(p - 3) < 0.5 else 'black_concrete' if p > 4.1 else 'gray_concrete' if p < 5 else PANEL)
                for y in range(SUELO + 1, SUELO + 8):
                    pon(x, y, z, 'air')
            if d < 5.5:
                for y in range(SUELO + 1, SUELO + 7):
                    f = math.hypot(d, max(0, y - SUELO - 1.4))
                    if f > 5.0 or f <= 4.0:
                        continue
                    puerta = z > PZ + 2 and abs(x - C) <= 1 and y <= SUELO + 3
                    if not puerta:
                        costilla = min(abs(x - C), abs(z - PZ)) < 1 or abs(abs(x - C) - abs(z - PZ)) < 1
                        pon(x, y, z, PANEL if costilla or y in (SUELO + 1, SUELO + 3) else CRISTAL)
    for y in range(9, SUELO + 1):
        pon(C, y, PZ - 1, 'ladder', facing='south', waterlogged=False)
        if y in (13, 17) or y < 17:
            pon(C, y, PZ - 2, PANEL)
    # la trampilla que cierra la estación: por el pozo, que da a la caseta, se iría el aire
    pon(C, 17, PZ - 1, 'waxed_copper_trapdoor', facing='south', half='top', open=False, powered=False, waterlogged=False)
    pon(C + 2, SUELO, PZ + 2, LUZ); pon(C - 2, SUELO, PZ + 2, LUZ)
    e.barril(C + 3, SUELO + 1, PZ, 'base_europa'); e.barril(C - 3, SUELO + 1, PZ); e.barril(C - 3, SUELO + 1, PZ + 1)
    # la antena del techo, los paneles y la bandera
    y0 = max(y for (x, y, z) in e.b if (x, z) == (C, PZ) and e.es(x, y, z) in (PANEL, CRISTAL))
    pon(C, y0 + 1, PZ, TITANIO)
    for y in range(y0 + 2, y0 + 5):
        pon(C, y, PZ, 'iron_bars', **NADA)
    pon(C, y0 + 5, PZ, 'lightning_rod', facing='up', powered=False, waterlogged=False)
    for i in range(3):
        for y in range(SUELO - 2, SUELO + 1):
            pon(C + 8 + i * 2, y, PZ, HIELO if y < SUELO else PANEL)
        pon(C + 8 + i * 2, SUELO + 1, PZ, 'voltaje:panel_solar')
    pon(C - 5, SUELO + 1, 22, mio('bandera'), {'id': mio('bandera')}, facing='north')
    for y in range(SUELO - 2, SUELO + 1):
        pon(C - 5, y, 22, HIELO)
    # el punto que dice dónde está el suelo: con él, el juego mira qué bioma hay arriba y no abajo, en el mar
    pon(C, SUELO, 21, 'jigsaw', {'id': 'minecraft:jigsaw', 'name': mio('suelo'), 'pool': 'minecraft:empty', 'target': 'minecraft:empty', 'joint': 'aligned', 'final_state': PANEL,
                                 'placement_priority': ('int', 0), 'selection_priority': ('int', 0)}, orientation='north_up')
    e.guardar()
    if 'corte' in sys.argv:
        L = {'panel_base': 'P', 'cristal_base': 'c', 'luz_base': 'L', 'air': '.', 'water': '~', 'hielo_europeo': 'i', 'bloque_titanio': 'T', 'lampara_abisal': '*', 'viga_estacion': '/', 'ladder': 'H'}
        for y in range(73, -1, -1):
            print(f'{y:3d}', ''.join(L.get(k := (e.es(C, y, z) or ':-').split(':')[1], k[0]) for z in range(35)), ' ', ''.join(L.get(k := (e.es(x, y, C) or ':-').split(':')[1], k[0]) for x in range(35)))
        for y in (8, 9, 14):
            print('planta', y)
            for z in range(35):
                print(''.join(L.get(k := (e.es(x, y, z) or ':-').split(':')[1], k[0]) for x in range(35)))


if __name__ == '__main__':
    base()

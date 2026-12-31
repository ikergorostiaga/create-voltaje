"""El Centro de la Tierra (Voltaje: Planeta): el campamento de una expedición perdida, con su tuneladora vieja, y el nido del Escorpión de
cristal. Escribe las estructuras (.nbt); lo que las pone en el mundo está en datos_centro.py.     python3 herramientas/estructuras/centro.py
"""
import json
import math
import os

import marte
from marte import NADA, Estructura, azar

marte.MOD = 'voltaje_planeta'
marte.DATA = os.path.abspath(os.path.join(marte.AQUI, '..', '..', 'planeta', 'src', 'main', 'resources', 'data'))
mio = lambda n: 'voltaje_planeta:' + n
GEMAS = ('rosa', 'azul', 'verde', 'ambar')
DIARIO = [
    'Cuaderno de Axel\n\nHemos roto la piedra base. Debajo no hay fuego: hay un cielo de roca, y bosques que brillan solos.',
    'La tuneladora vieja no da más de sí. Le falta batería y le sobran golpes. Alguien tendrá que venir con otra a por nosotros.',
    'Los topos son buena gente. Les gustan las flores farol. Si se fían de ti, cavan y te traen lo que encuentran.',
    'Los geodones se hacen una bola y ruedan. Ponte delante de una pared y quítate en el último momento: se quedan abiertos y mareados.',
    'En las cavernas de cristal hay un círculo de columnas de colores. En el centro, un capullo. Lo toqué. No lo toques.',
    'Su rayo rebota en los cristales. Su coraza lo para todo. Pero cuando acaba de disparar no puede ni con la cola: entonces.',
    'El carbonado está abajo del todo, cerca del magma. Con él se hace una broca que abre el doble de sitio.',
]


def libro(titulo, autor, textos):
    paginas = ('list', 10, [{'raw': json.dumps(p, ensure_ascii=False)} for p in textos])
    return {'id': 'minecraft:lectern', 'Page': ('int', 0), 'Book': {'id': 'minecraft:written_book', 'count': ('int', 1), 'components': {'minecraft:written_book_content': {'title': {'raw': titulo}, 'author': autor, 'pages': paginas}}}}


def brote(e, x, y, z, color=None):
    e.pon(x, y, z, mio('brote_' + (color or GEMAS[int(azar(x, z, 5) * 3.99)])), None, facing='up', waterlogged=False)


def farol(e, x, z, alto=3):
    for y in range(1, alto + 1):
        e.pon(x, y, z, 'spruce_fence', None, **NADA)
    e.pon(x, alto + 1, z, 'lantern', None, hanging=False, waterlogged=False)


def tienda(e, x0, z0, a, b, largo=5):
    """Una tienda de campaña de dos aguas, a lo largo de z, con la boca al norte."""
    for z in range(z0, z0 + largo):
        lana = a if (z - z0) % 2 == 0 else b
        for dx, y in ((0, 1), (1, 2), (2, 3)):
            for x in (x0 + dx, x0 + 4 - dx):
                e.pon(x, y, z, lana)
        for x in range(x0 + 1, x0 + 4):
            e.pon(x, 1, z, 'air'); e.pon(x, 0, z, 'spruce_planks')
        e.pon(x0 + 2, 2, z, 'air')
    for dx in range(1, 4):      # la tela de atrás
        for y in range(1, 4 - abs(dx - 2)):
            e.pon(x0 + dx, y, z0 + largo - 1, b)


def campamento():
    n, c = 23, 11; e = Estructura('campamento_explorador', n, 12, n)
    for x in range(n):
        for z in range(n):
            d = math.hypot(x - c, z - c) + azar(x, z, 1) * 1.5
            if d < 11.2:
                r = azar(x, z, 2)
                e.pon(x, 0, z, 'gravel' if d < 4 and r < 0.5 else 'coarse_dirt' if d < 7 and r < 0.6 else mio('roca_manto') if r < 0.55 else mio('musgo_luz'))
                for y in range(1, 7 if d < 9 else 5):
                    e.pon(x, y, z, 'air')
    # el fuego, con sus troncos para sentarse
    e.pon(c, 1, c, 'campfire', None, facing='north', lit=True, signal_fire=False, waterlogged=False)
    for dx, dz, eje in ((-3, -1, 'z'), (-3, 0, 'z'), (-3, 1, 'z'), (-1, 3, 'x'), (0, 3, 'x'), (1, 3, 'x')):
        e.pon(c + dx, 1, c + dz, 'stripped_spruce_log', None, axis=eje)
    # dos tiendas, con lo que se dejaron dentro
    tienda(e, 2, 13, 'orange_wool', 'white_wool'); tienda(e, 9, 16, 'white_wool', 'light_gray_wool')
    for x, z, que in ((3, 15, 'red'), (10, 18, 'cyan')):
        e.pon(x, 1, z, que + '_bed', {'id': 'minecraft:bed'}, facing='south', part='foot', occupied=False); e.pon(x, 1, z + 1, que + '_bed', {'id': 'minecraft:bed'}, facing='south', part='head', occupied=False)
    e.barril(5, 1, 16, 'campamento', 'north'); e.barril(12, 1, 19, 'campamento', 'north'); e.pon(5, 1, 14, 'lantern', None, hanging=False, waterlogged=False)
    # la mesa de trabajo: el cuaderno, los mapas y las muestras de cristal
    e.pon(15, 1, 15, 'lectern', libro('Viaje al centro', 'Axel', DIARIO), facing='north', has_book=True, powered=False); e.pon(16, 1, 15, 'cartography_table'); e.pon(17, 1, 15, 'crafting_table'); e.pon(18, 1, 14, 'spruce_planks'); brote(e, 18, 2, 14, 'rosa')
    e.pon(18, 1, 13, 'spruce_planks'); brote(e, 18, 2, 13, 'azul'); e.barril(18, 1, 12, 'campamento', 'up')
    for x, z in ((4, 9), (15, 18), (17, 7), (7, 4)):
        farol(e, x, z)
    # la tuneladora vieja, de tres por tres, con el morro clavado en el suelo
    O, V, X = 'voltaje:plancha_oxidada', 'voltaje:rejilla_metal', 'create:industrial_iron_block'
    for z in range(3, 9):
        for x in range(9, 14):
            fuera = x in (9, 13)
            for y in range(1, 5):
                if fuera and y > 1:
                    continue
                que = 'polished_deepslate' if fuera else O if azar(x, y, z, 4) < 0.55 else X
                if not fuera and y == 4:
                    que = None if z > 5 or azar(x, z, 9) < 0.3 else V
                if not fuera and y == 3 and z in (6, 7):
                    que = 'glass' if azar(x, z, 6) < 0.5 else 'air'
                if x == 11 and y == 2 and z in (6, 7):
                    que = 'air'
                if que:
                    e.pon(x, y, z, que)
    for x in range(10, 13):
        for y in range(1, 4):
            if (x, y) != (10, 3):
                e.pon(x, y, 2, 'create:mechanical_drill', None, facing='north', waterlogged=False)
    for x, y, z in ((9, 2, 4), (13, 2, 7), (12, 4, 4)):
        e.pon(x, y, z, mio('musgo_luz'))
    e.pon(9, 1, 1, mio('roca_manto')); e.pon(12, 1, 1, mio('roca_manto')); e.pon(8, 1, 3, 'gravel'); e.pon(14, 1, 4, 'gravel')
    # raíles hasta un agujero que empezaron a hacer
    for z in range(5, 10):
        e.pon(19, 0, z, 'gravel'); e.pon(19, 1, z, 'rail', None, shape='north_south', waterlogged=False)
    e.barril(20, 1, 9, None, 'west')
    for x, z in ((6, 8), (15, 10), (3, 11), (14, 20), (17, 18), (8, 13)):
        if e.es(x, 0, z) == mio('musgo_luz') and e.es(x, 1, z) == 'minecraft:air':
            e.pon(x, 1, z, mio('flor_farol'))
    e.guardar(); return e


def nido():
    n, c, S = 37, 18, 2; e = Estructura('nido_escorpion', n, 18, n)
    for x in range(n):
        for z in range(n):
            d = math.hypot(x - c, z - c); a = math.degrees(math.atan2(z - c, x - c))
            if d > 17.6 + azar(x, z, 1) * 0.8:
                continue
            paso = abs((a + 45) % 90 - 45) < 11        # cuatro entradas
            # el fondo del nido: anillos de calcita y basalto liso
            anillo = 'calcite' if 4.5 < d < 6 or 9.6 < d < 10.8 else 'smooth_basalt' if azar(x, z, 3) < 0.4 else mio('roca_manto')
            borde = 0 if d < 14 or paso else int(1.5 + 2.6 * math.sin(math.pi * min(1, (d - 13.6) / 4)) + azar(x, z, 4) * 1.4)
            for y in range(S):
                e.pon(x, y, z, mio('roca_manto'))
            for y in range(S, S + borde + 1):
                e.pon(x, y, z, anillo if d < 14 or paso else mio('roca_manto') if azar(x, y, z, 6) < 0.8 else 'calcite')
            for y in range(S + borde + 1, 18 if d < 14 else S + 9):
                e.pon(x, y, z, 'air')
    # las columnas de cristal, inclinadas hacia fuera: en ellas rebota el rayo
    for k in range(8):
        a = (k + 0.5) * math.tau / 8; color = mio('cristal_' + GEMAS[k % 4]); alto = 8 + int(azar(k, 9) * 5)
        for y in range(-1, alto + 1):
            q = min(1, (alto - y) / 3.2); r = 11.4 + y * 0.17; px, pz = c + math.cos(a) * r, c + math.sin(a) * r
            for x in range(int(px) - 3, int(px) + 4):
                for z in range(int(pz) - 3, int(pz) + 4):
                    if math.hypot(x - px, z - pz) < 1.55 * q + 0.15 and 0 <= x < n and 0 <= z < n and S + 1 + y < 18:
                        e.pon(x, S + 1 + y, z, color)
        for dx, dz in ((2, 1), (-2, 1), (1, -2), (-1, -2)):
            x, z = round(c + math.cos(a) * 11.4) + dx, round(c + math.sin(a) * 11.4) + dz
            if e.es(x, S + 1, z) == 'minecraft:air':
                brote(e, x, S + 1, z, GEMAS[k % 4])
    # lo que queda de los que vinieron antes: costillas y cajas
    for x0, z0 in ((c - 8, c - 2), (c + 6, c + 3)):
        for i in range(3):
            for dz, y in ((-2, 1), (-2, 2), (-1, 3), (1, 3), (2, 2), (2, 1)):
                if azar(x0, i, dz, y) < 0.86:
                    e.pon(x0 + i * 2 - 1, S + y, z0 + dz, 'bone_block', None, axis='y' if y < 3 else 'z')
    e.barril(c - 9, S + 1, c + 6, 'nido', 'up'); e.barril(c + 7, S + 1, c - 8, 'nido', 'up'); e.barril(c + 2, S + 1, c + 11, 'nido', 'up')
    e.pon(c, S + 1, c, mio('capullo_cristal'))
    e.guardar(); return e


if __name__ == '__main__':
    campamento(); nido()

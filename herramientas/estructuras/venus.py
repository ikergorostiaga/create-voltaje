"""Venus: la ciudad flotante, por piezas (la pista del centro, el hangar de la góndola, el mercado, el invernadero y las casas), la sonda
perdida y el trono del coloso.     python3 herramientas/estructuras/venus.py [ver]
"""
import json
import math
import sys

from marte import NADA, Estructura, azar, mio

CASCO, SUELO, LUZ, CRISTAL, LONA, LAD, ESCAL, LOSA = (mio(n) for n in ('casco_ciudad', 'suelo_ciudad', 'luz_ciudad', 'cristal_dorado', 'lona_globo', 'ladrillos_venusianos', 'escaleras_ladrillos_venusianos', 'losa_ladrillos_venusianos'))
VEJIGA, ALGA, ROCA, POLVO, CUARTEADA, BISMUTO = (mio(n) for n in ('vejiga', 'alga_aerea', 'roca_venusiana', 'polvo_venusiano', 'roca_cuarteada', 'bloque_bismuto'))
F = 10                                   # la altura del suelo dentro de cada pieza
PUERTA = mio('puente')
DIARIO = [
    'Cuaderno de Vesta\n\nEstamos a cincuenta kilómetros del suelo. Aquí arriba se está a 27 grados y el aire de casa pesa menos que el de fuera: la ciudad entera es un globo.',
    'El corazón limpia el aire. Mientras lata, nadie necesita traje. El día que se pare, tendremos una hora.',
    'Abajo hace 465 grados. El plomo se derrite. Bajamos en góndola con el traje dorado, y nunca más de un rato: el calor siempre gana.',
    'En los montes nieva metal. Los cristales de colores que crecen en la roca son bismuto. Aquí se paga con ellos.',
    'Los cangrejos parecen piedras. Si una piedra respira, no la pises. Y si se cierra, un poco de frío la abre.',
    'Hay un círculo de columnas en las llanuras. Dentro, un montón de rocas del tamaño de una casa. Ayer juraría que se movió.',
]


def libro(titulo, autor, textos):
    paginas = ('list', 10, [{'raw': json.dumps(p, ensure_ascii=False)} for p in textos])
    return {'id': 'minecraft:lectern', 'Page': ('int', 0), 'Book': {'id': 'minecraft:written_book', 'count': ('int', 1), 'components': {'minecraft:written_book_content': {'title': {'raw': titulo}, 'author': autor, 'pages': paginas}}}}


def union(e, x, z, mira, pool='minecraft:empty', nombre=PUERTA, y=F, fin=SUELO):
    e.pon(x, y, z, 'jigsaw', {'id': 'minecraft:jigsaw', 'name': nombre, 'pool': pool, 'target': PUERTA, 'joint': 'aligned', 'final_state': fin, 'placement_priority': ('int', 0), 'selection_priority': ('int', 0)}, orientation=mira + '_up')


def plataforma(e, cx, cz, r, hueco=None, dibujo=None):
    """El suelo redondo, con su bordillo y su barandilla, y por debajo el casco: media esfera hueca con un aro dorado y luces."""
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            if d > r + 0.35:
                continue
            borde = d > r - 0.75
            if hueco and hueco(x, z):
                continue
            t = (dibujo and dibujo(x - cx, z - cz, d)) or (SUELO if (int(d) % 4) != 3 else CASCO)
            e.pon(x, F, z, CASCO if borde else t)
            for y in range(1, F):
                rr = (r + 0.35) * math.sqrt(max(0, 1 - (y / (F - 0.2)) ** 2)); dentro = (r + 0.35) * math.sqrt(max(0, 1 - ((y + 1) / (F - 0.2)) ** 2))
                if d <= rr and (d > dentro - 0.9 or y == F - 1):
                    a = math.degrees(math.atan2(z - cz, x - cx)) % 45
                    e.pon(x, F - y, z, SUELO if y == 3 and d > dentro - 0.9 else LUZ if y == 5 and min(a, 45 - a) < 4 else CASCO)


def pasarela(e, cx, z0, z1):
    """El puente, tres de ancho, con barandilla y luces por debajo."""
    for z in range(z0, z1 + 1):
        for dx in range(-2, 3):
            if e.es(cx + dx, F, z) in (None, CASCO):
                e.pon(cx + dx, F, z, SUELO if abs(dx) < 2 else CASCO)
            if e.es(cx + dx, F - 1, z) is None:
                e.pon(cx + dx, F - 1, z, LUZ if dx == 0 and (z - z0) % 3 == 1 else CASCO)


def barandilla(e, cx, cz, r, pasos):
    """Alrededor del borde; pasos: hacia dónde se abre."""
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            if r - 0.75 < d <= r + 0.35 and e.es(x, F, z) == CASCO and e.es(x, F + 1, z) in (None, 'minecraft:air'):
                if any((x - cx) * a + (z - cz) * b > r * 0.7 and abs((x - cx) * b) + abs((z - cz) * a) < 2 for a, b in pasos):
                    continue
                a = math.degrees(math.atan2(z - cz, x - cx)) % 30
                poste = min(a, 30 - a) < 180 / (math.pi * r) * 0.6
                e.pon(x, F + 1, z, CASCO if poste else CRISTAL)
                if poste:
                    e.pon(x, F + 2, z, 'lantern', hanging=False, waterlogged=False)


def farola(e, x, z, alto=3):
    for y in range(1, alto + 1):
        e.pon(x, F + y, z, 'waxed_cut_copper' if y == 1 else 'lightning_rod', None, **({} if y == 1 else dict(facing='up', powered=False, waterlogged=False)))
    e.pon(x, F + alto + 1, z, LUZ)


def aire(e, cx, cz, r, alto):
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            if math.hypot(x - cx, z - cz) <= r + 0.35:
                for y in range(F + 1, F + alto):
                    if e.es(x, y, z) is None:
                        e.pon(x, y, z, 'air')


def cupula(e, cx, cz, r, alto, puertas, muro=CASCO, cada=45, base=2, luz=True):
    """Una cúpula de cristal con costillas, y un muro bajo; puertas: hacia dónde hay entrada."""
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            if d > r + 0.4:
                continue
            a = math.degrees(math.atan2(z - cz, x - cx)) % cada
            costilla = min(a, cada - a) < 180 / (math.pi * max(1, d)) * 0.62
            for y in range(1, alto + 1):
                h = max(0, y - base); f = math.hypot(d / r, h / (alto - base + 0.4))
                f1 = math.hypot((d + 1) / r, h / (alto - base + 0.4)); f2 = math.hypot(d / r, (h + 1) / (alto - base + 0.4))
                dentro = d <= r - 0.6 if y <= base else f <= 1
                fuera = d > r - 0.6 if y <= base else f <= 1.02 and (f1 > 1.02 or f2 > 1.02)
                if y <= base and fuera:
                    if any((x - cx) * p + (z - cz) * q > 0 and abs((x - cx) * q) + abs((z - cz) * p) <= 1 for p, q in puertas):
                        e.pon(x, F + y, z, 'air'); continue
                    e.pon(x, F + y, z, muro if y == 1 or costilla else CRISTAL)
                elif y > base and fuera:
                    if y == base + 1 and any((x - cx) * p + (z - cz) * q > 0 and abs((x - cx) * q) + abs((z - cz) * p) <= 1 for p, q in puertas):
                        e.pon(x, F + y, z, SUELO); continue
                    e.pon(x, F + y, z, SUELO if costilla or d < 1.2 else CRISTAL)
                elif dentro:
                    e.pon(x, F + y, z, 'air')
    if luz:
        e.pon(cx, F + alto + 1, cz, LUZ)


def cama(e, x, z, color, cara):
    dx, dz = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}[cara]
    e.pon(x, F + 1, z, color + '_bed', {'id': 'minecraft:bed'}, facing=cara, part='foot', occupied=False); e.pon(x + dx, F + 1, z + dz, color + '_bed', {'id': 'minecraft:bed'}, facing=cara, part='head', occupied=False)


def persona(e, oficio, x, z, giro=0.0, nombre=None):
    e.ser('colono_venus', x + 0.5, F + 1, z + 0.5, giro, Oficio=('int', oficio), **({'Nombre': ('int', nombre)} if nombre is not None else {}))


def maceta(e, x, z, y=1):
    """Un jardinero con una vejiga flotando encima y sus algas."""
    e.pon(x, F + y, z, LAD); e.pon(x, F + y + 1, z, ALGA, None, punta=True); e.pon(x, F + y + 2, z, VEJIGA)


def centro():
    C, R = 13, 13
    e = Estructura('ciudad_centro', 27, 24, 27)

    def dibujo(x, z, d):
        if d < 6.4:
            return LUZ if 5.4 < d and min(abs(x), abs(z)) == 3 else 'yellow_concrete' if abs(d - 4.5) < 0.5 else 'black_concrete' if d > 5.4 else SUELO if d < 1.5 else 'white_concrete' if min(abs(x), abs(z)) == 0 and d < 3.6 else 'gray_concrete'
        return SUELO if min(abs(x), abs(z)) <= 1 else CASCO if int(d) in (7, 11) else LAD
    plataforma(e, C, C, R, None, dibujo); barandilla(e, C, C, R, ((1, 0), (-1, 0), (0, 1), (0, -1))); aire(e, C, C, R, 14)
    for x, z in ((8, 8), (-8, 8), (8, -8), (-8, -8)):
        for a, b in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)):
            if (x, z) != (-8, -8):
                e.pon(C + x + a, F, C + z + b, LAD)
    # el corazón, en su templete
    hx, hz = C - 8, C - 8
    for a in range(-2, 3):
        for b in range(-2, 3):
            if abs(a) + abs(b) < 4:
                e.pon(hx + a, F, hz + b, SUELO)
            if abs(a) == 1 and abs(b) == 1:
                for y in range(1, 5):
                    e.pon(hx + a, F + y, hz + b, CASCO if y in (1, 4) else 'lightning_rod', None, **({} if y in (1, 4) else dict(facing='up', powered=False, waterlogged=False)))
            if abs(a) + abs(b) < 3:
                e.pon(hx + a, F + 5, hz + b, SUELO if a and b else CRISTAL)
    e.pon(hx, F + 6, hz, LUZ)
    e.pon(hx, F + 1, hz, LAD); e.pon(hx, F + 2, hz, mio('corazon_ciudad'), {'id': mio('corazon_ciudad'), 'Propio': ('byte', 1), 'Radio': ('int', 60)}, facing='south')
    # los jardines de las otras tres esquinas
    for x, z in ((C + 8, C - 8), (C - 8, C + 8)):
        maceta(e, x, z)
        for a, b, c in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south')):
            e.pon(x + a, F + 1, z + b, ESCAL, None, facing=c, half='bottom', shape='straight', waterlogged=False)
    # la fuente
    x, z = C + 8, C + 8
    for a in range(-1, 2):
        for b in range(-1, 2):
            if a or b:
                e.pon(x + a, F + 1, z + b, LOSA, None, type='bottom', waterlogged=False)
    e.pon(x, F + 1, z, 'water_cauldron', None, level=3); e.pon(x, F, z, LUZ)
    for x, z in ((C + 11, C - 4), (C - 11, C + 4), (C + 4, C + 11), (C - 4, C - 11)):
        farola(e, x, z)
    # la sala de máquinas, debajo, con su trampilla
    S = F - 6
    for x in range(C - 9, C + 10):
        for z in range(C - 9, C + 10):
            d = math.hypot(x - C, z - C)
            if d < 7.4:
                e.pon(x, S, z, SUELO if (x + z) % 4 else LUZ)
                for y in range(S + 1, F - 1):
                    e.pon(x, y, z, 'air')
    tx, tz = C + 7, C
    for x in range(tx - 1, tx + 2):
        for y in range(S, F):
            for z in range(tz - 1, tz + 2):
                if e.es(x, y, z) is None and x == tx + 1:
                    e.pon(x, y, z, CASCO)
    for y in range(S + 1, F):
        e.pon(tx, y, tz, 'ladder', facing='west', waterlogged=False); e.pon(tx + 1, y, tz, CASCO)
    e.pon(tx, F, tz, 'waxed_copper_trapdoor', facing='west', half='top', open=False, powered=False, waterlogged=False); e.pon(tx - 1, S, tz, SUELO)
    e.pon(tx, S, tz, SUELO)
    for i, (a, b) in enumerate(((-5, -2), (-5, 0), (-5, 2), (0, -5), (2, -5), (-2, -5))):
        e.pon(C + a, S + 1, C + b, 'voltaje:bateria')
    e.pon(C, S + 1, C + 5, mio('condensador_nubes'), None, facing='north'); e.barril(C + 2, S + 1, C + 5, 'ciudad_venus'); e.barril(C - 2, S + 1, C + 5)
    e.pon(C + 3, S + 1, C + 4, 'crafting_table'); e.pon(C - 3, S + 1, C + 4, 'smithing_table')
    persona(e, 1, C - 2, C - 10, 0.0, 1); persona(e, 3, C + 7, C + 3, 90.0, 3)
    union(e, C, C, 'north', nombre=mio('pista'), fin=SUELO)
    for x, z, m, q in ((C, 0, 'north', 'mercado'), (C, 26, 'south', 'hangar'), (26, C, 'east', 'invernadero'), (0, C, 'west', 'casas')):
        union(e, x, z, m, mio('ciudad/' + q))
    e.guardar(); return e


def brazo(nombre, r, alto=24):
    """Una pieza que se engancha por el norte: el puente y, detrás, su plataforma."""
    e = Estructura(nombre, 2 * r + 1, alto, 2 * r + 6); return e, r, 5 + r


def rematar(e, cx, r):
    pasarela(e, cx, 0, 5)
    for z in range(0, 5):
        for dx in (-2, 2):
            e.pon(cx + dx, F + 1, z, CRISTAL if z % 4 else CASCO)
        for dx in (-1, 0, 1):
            for y in range(1, 5):
                if e.es(cx + dx, F + y, z) is None:
                    e.pon(cx + dx, F + y, z, 'air')
    union(e, cx, 0, 'north')
    e.guardar(); return e


def hangar():
    e, cx, cz = brazo('ciudad_hangar', 9)
    hz = cz + 3                             # el agujero por el que baja la góndola
    hueco = lambda x, z: abs(x - cx) <= 1 and abs(z - hz) <= 1
    def dibujo(x, z, d):
        a, b = abs(x), abs(z - 3)
        return LUZ if a == 2 and b == 2 else ('yellow_concrete' if (x + z) % 2 else 'black_concrete') if max(a, b) == 2 else None
    plataforma(e, cx, cz, 9, hueco, dibujo); barandilla(e, cx, cz, 9, ((0, -1),)); aire(e, cx, cz, 9, 9)
    for y in range(0, F + 1):               # el pozo, forrado, atraviesa el casco
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if max(abs(dx), abs(dz)) == 2 and e.es(cx + dx, y, hz + dz) is None and y >= 2 and y < F:
                    e.pon(cx + dx, y, hz + dz, SUELO if y == 2 else CASCO)
                elif max(abs(dx), abs(dz)) < 2:
                    e.pon(cx + dx, y, hz + dz, 'air')
    for a in range(-2, 3):                  # la valla del agujero: abierta por el lado del cabrestante
        for x, z in ((cx + a, hz + 2), (cx - 2, hz + a), (cx + 2, hz + a)):
            if z > hz - 2:
                e.pon(x, F + 1, z, CRISTAL if (a % 2 == 0) else CASCO)
    e.pon(cx, F + 1, hz - 3, mio('cabrestante'), {'id': mio('cabrestante'), 'Propia': ('byte', 1)}, facing='south')
    # la marquesina del fondo y el taller
    for x in range(cx - 7, cx + 8):
        for z in range(cz - 8, cz + 9):
            d = math.hypot(x - cx, z - cz)
            if d < 8.3 and abs(x - cx) >= 4:
                e.pon(x, F + 5, z, SUELO if d > 7.2 or abs(x - cx) == 4 else LONA)
                if abs(x - cx) == 4 and abs(z - cz) in (6,) or abs(x - cx) == 7 and abs(z - cz) == 3:
                    for y in range(1, 5):
                        e.pon(x, F + y, z, CASCO)
    e.pon(cx - 6, F + 5, cz, LUZ); e.pon(cx + 6, F + 5, cz, LUZ)
    e.pon(cx - 6, F + 1, cz - 2, 'smithing_table'); e.pon(cx - 7, F + 1, cz - 1, 'crafting_table'); e.barril(cx - 7, F + 1, cz, 'ciudad_venus', 'east'); e.barril(cx - 7, F + 1, cz + 1, None, 'east'); e.barril(cx - 7, F + 2, cz, None, 'east')
    e.pon(cx - 6, F + 1, cz + 3, 'cauldron'); e.pon(cx + 7, F + 1, cz, 'anvil', facing='north')
    for z in (cz - 1, cz + 1, cz + 2):
        e.pon(cx + 7, F + 1, z, 'armor_stand' if False else LAD)
    e.pon(cx + 6, F + 1, cz + 3, 'voltaje:bateria'); e.pon(cx + 6, F + 2, cz + 3, 'voltaje:bateria')
    farola(e, cx - 3, cz - 7); farola(e, cx + 3, cz - 7)
    e.pon(cx + 3, F + 1, hz - 3, 'lectern', libro('Antes de bajar', 'El hangar', ['ANTES DE BAJAR\n\n1. Traje dorado puesto. Con el blanco duras un minuto.\n\n2. Cápsulas de frío a mano.\n\n3. La palanca está dentro: salto para subir, bajar o parar.',
                                                                                  'Abajo:\n\nNo pises la roca cuarteada.\n\nSi la barra del calor llega arriba, el traje empieza a arder.\n\nVuelve antes: la góndola tarda.']), facing='north', has_book=True, powered=False)
    persona(e, 1, cx - 5, cz + 1, 270.0); persona(e, 3, cx + 5, cz - 1, 90.0)
    return rematar(e, cx, 9)


def puesto(e, x, z, dx, dz, color, oficio, giro):
    """Un puesto del mercado: el mostrador hacia (dx, dz), el toldo a rayas y quien vende detrás."""
    lx, lz = abs(dz), abs(dx)
    for a in range(-2, 3):
        px, pz = x + lx * a, z + lz * a
        for b in range(-1, 2):
            t = 'white_wool' if a % 2 else color + '_wool'
            e.pon(px + dx * b, F + 4, pz + dz * b, t)
        e.pon(px + dx * 2, F + 3, pz + dz * 2, 'white_wool' if a % 2 else color + '_wool')
        e.pon(px + dx, F + 1, pz + dz, 'barrel' if abs(a) == 2 else LAD, {'id': 'minecraft:barrel'} if abs(a) == 2 else None, **(dict(facing='up', open=False) if abs(a) == 2 else {}))
        if abs(a) == 2:
            for y in (2, 3):
                e.pon(px + dx, F + y, pz + dz, 'dark_oak_fence', None, **NADA)
            for y in (1, 2, 3):
                e.pon(px - dx, F + y, pz - dz, 'dark_oak_fence', None, **NADA)
        else:
            e.pon(px + dx, F + 2, pz + dz, 'cut_copper_slab' if False else LOSA, None, type='bottom', waterlogged=False)
    e.pon(x, F + 3, z, 'lantern', hanging=True, waterlogged=False)
    persona(e, oficio, x, z, giro)


def mercado():
    e, cx, cz = brazo('ciudad_mercado', 11)
    plataforma(e, cx, cz, 11, None, lambda x, z, d: SUELO if abs(x) <= 1 or d < 3.4 else CASCO if int(d) in (4, 8) else LAD); barandilla(e, cx, cz, 11, ((0, -1),)); aire(e, cx, cz, 11, 10)
    puesto(e, cx - 7, cz - 3, 1, 0, 'purple', 4, 270.0); puesto(e, cx + 7, cz - 3, -1, 0, 'yellow', 0, 90.0); puesto(e, cx - 6, cz + 5, 1, 0, 'orange', 2, 270.0); puesto(e, cx + 6, cz + 5, -1, 0, 'red', 4, 90.0)
    # el escenario del fondo, con música
    for a in range(-3, 4):
        for b in range(3):
            e.pon(cx + a, F + 1, cz + 8 + b - 1, LOSA if b == 0 else LAD, None, **(dict(type='bottom', waterlogged=False) if b == 0 else {})) if math.hypot(a, 7 + b) < 10.2 else None
    e.pon(cx, F + 2, cz + 9, 'jukebox', {'id': 'minecraft:jukebox'}, has_record=False); e.pon(cx - 2, F + 2, cz + 8, 'note_block', None, instrument='harp', note=0, powered=False); e.pon(cx + 2, F + 2, cz + 8, 'bell', {'id': 'minecraft:bell'}, attachment='floor', facing='north', powered=False)
    # la fuente del centro, con un globo pequeño encima
    for a in range(-2, 3):
        for b in range(-2, 3):
            d = math.hypot(a, b)
            if d < 2.5:
                e.pon(cx + a, F + 1, cz + b, LAD if d > 1.5 else 'water', None, **({} if d > 1.5 else {'level': 0}))
    for y in range(2, 6):
        e.pon(cx, F + y, cz, 'lightning_rod', facing='up', powered=False, waterlogged=False)
    e.pon(cx, F + 1, cz, LUZ)
    for a in range(-2, 3):
        for b in range(-2, 3):
            for y in range(6, 11):
                d = math.dist((a, y, b), (0, 8.2, 0))
                if d < 2.4:
                    e.pon(cx + a, F + y, cz + b, LONA if (a + b) % 2 else 'yellow_wool')
    for x, z in ((cx - 3, cz - 9), (cx + 3, cz - 9), (cx - 9, cz + 1), (cx + 9, cz + 1)):
        farola(e, x, z)
    e.barril(cx - 9, F + 1, cz - 4, 'ciudad_venus', 'east')
    return rematar(e, cx, 11)


def invernadero():
    e, cx, cz = brazo('ciudad_invernadero', 11)
    plataforma(e, cx, cz, 11, None, lambda x, z, d: SUELO if d > 9.4 or abs(x) <= 1 or abs(z) <= 1 else None); aire(e, cx, cz, 11, 4); cupula(e, cx, cz, 10, 10, ((0, -1),))
    cultivos = (('wheat', 'age', 7), ('carrots', 'age', 7), ('potatoes', 'age', 7), ('beetroots', 'age', 3))
    for i, (sx, sz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        n, p, v = cultivos[i]
        for a in range(2, 8):
            for b in range(2, 8):
                x, z = cx + sx * a, cz + sz * b
                if math.hypot(a, b) > 8.4 or (i == 3 and a > 3 and b > 3):
                    continue
                if (a, b) == (4, 4):
                    e.pon(x, F, z, 'water', level=0); e.pon(x, F + 1, z, 'lily_pad'); e.pon(x, F - 1, z, CASCO)
                elif max(a, b) <= 7 and min(a, b) >= 2:
                    e.pon(x, F, z, 'farmland', moisture=7); e.pon(x, F + 1, z, n, None, **{p: v if azar(x, z) > 0.25 else v - 2})
    # el laboratorio, en una esquina
    lx, lz = cx + 5, cz + 5
    for x, z, b, k in ((lx, lz + 1, 'brewing_stand', dict(has_bottle_0=False, has_bottle_1=False, has_bottle_2=False)), (lx + 1, lz, 'cartography_table', {}), (lx - 1, lz + 1, mio('casco_ciudad'), {})):
        e.pon(x, F, z, SUELO); e.pon(x, F + 1, z, b, {'id': 'minecraft:brewing_stand'} if b == 'brewing_stand' else None, **k)
    for x, z in ((lx, lz), (lx - 1, lz), (lx, lz - 1), (lx - 1, lz - 1)):
        e.pon(x, F, z, SUELO)
    e.pon(lx - 1, F + 2, lz + 1, mio('drusa_bismuto'), None, facing='up', waterlogged=False); e.barril(lx + 1, F + 1, lz - 1, 'ciudad_venus')
    # el árbol del centro
    for y in range(1, 5):
        e.pon(cx, F + y, cz, 'cherry_log', None, axis='y')
    e.pon(cx, F, cz, 'grass_block', None, snowy=False)
    for a in range(-3, 4):
        for b in range(-3, 4):
            for y in range(4, 8):
                d = math.dist((a, y * 1.2, b), (0, 6.6, 0))
                if d < 3.0 + azar(a, b, y) * 0.5 and (a or b or y > 4):
                    e.pon(cx + a, F + y, cz + b, 'cherry_leaves', None, distance=1, persistent=True, waterlogged=False)
    persona(e, 0, cx - 1, cz - 3, 0.0); persona(e, 2, lx - 1, lz, 270.0)
    return rematar(e, cx, 11)


def casas():
    e, cx, cz = brazo('ciudad_casas', 12)
    plataforma(e, cx, cz, 12, None, lambda x, z, d: SUELO if abs(x) <= 1 and z < 0 or d < 3 else LAD if int(d) % 5 else CASCO); barandilla(e, cx, cz, 12, ((0, -1),)); aire(e, cx, cz, 12, 12)
    for hx, hz, r, alto, cara, color in ((cx - 7, cz - 1, 4, 6, (1, 0), 'orange'), (cx + 7, cz - 1, 4, 6, (-1, 0), 'purple')):
        cupula(e, hx, hz, r, alto, (cara,), LAD, 90, 3)
        for x in range(hx - r, hx + r + 1):       # el techo de las casas es de lona
            for z in range(hz - r, hz + r + 1):
                for y in range(4, alto + 2):
                    if e.es(x, F + y, z) == CRISTAL:
                        e.pon(x, F + y, z, LONA)
                if math.hypot(x - hx, z - hz) < r - 0.7:
                    e.pon(x, F, z, 'spruce_planks')
        s = -cara[0]
        cama(e, hx, hz - 2, color, 'east' if s > 0 else 'west'); cama(e, hx, hz + 2, color, 'east' if s > 0 else 'west')
        e.barril(hx + s * 3, F + 1, hz, 'ciudad_venus', 'up'); e.pon(hx + s * 3, F + 2, hz, 'lantern', hanging=False, waterlogged=False)
        e.pon(hx + s * 2, F + 1, hz - 1, 'furnace', {'id': 'minecraft:furnace'}, facing='west' if s > 0 else 'east', lit=False)
        e.pon(hx, F + 1, hz, color + '_carpet'); e.pon(hx - s, F + 1, hz, color + '_carpet')
    # el observatorio del fondo: una cúpula con telescopio
    ox, oz = cx, cz + 6
    cupula(e, ox, oz, 4, 7, ((0, -1),), CASCO, 45, 3)
    for i, (y, z) in enumerate(((2, 1), (3, 1), (4, 0), (5, 0), (6, -1))):
        e.pon(ox, F + y, oz + z, 'waxed_cut_copper' if i < 4 else CRISTAL)
    e.pon(ox, F + 1, oz + 1, 'waxed_cut_copper'); e.pon(ox - 2, F + 1, oz + 1, 'lectern', libro('Cuaderno de Vesta', 'Vesta', DIARIO), facing='north', has_book=True, powered=False)
    e.pon(ox + 2, F + 1, oz + 1, 'bookshelf'); e.pon(ox + 2, F + 2, oz + 1, 'bookshelf'); e.barril(ox + 2, F + 1, oz, 'ciudad_venus')
    # la plazuela
    e.pon(cx, F + 1, cz, LAD); maceta(e, cx, cz)
    for x, z, c in ((cx - 2, cz, 'east'), (cx + 2, cz, 'west')):
        e.pon(x, F + 1, z, ESCAL, None, facing=c if False else {'east': 'west', 'west': 'east'}[c], half='bottom', shape='straight', waterlogged=False)
    farola(e, cx - 3, cz - 8); farola(e, cx + 3, cz - 8); persona(e, 2, cx + 1, cz + 3, 180.0); persona(e, 0, cx - 3, cz - 3, 0.0)
    return rematar(e, cx, 12)


def sonda():
    """Una sonda de las que mandó la Tierra hace mucho: la bola, su aro y las patas, medio fundida."""
    e = Estructura('sonda_perdida', 9, 9, 9); C = 4
    for x in range(9):
        for z in range(9):
            d = math.hypot(x - C, z - C)
            if d < 4.6 - azar(x, z) * 0.9:
                e.pon(x, 0, z, ROCA if azar(x, z, 1) < 0.7 else POLVO)
                for y in range(1, 9):
                    e.pon(x, y, z, 'air')
            if 2.4 < d < 3.5:
                e.pon(x, 1, z, 'waxed_oxidized_cut_copper' if azar(x, z, 2) < 0.75 else ROCA)
    for x in range(9):
        for z in range(9):
            for y in range(2, 9):
                d = math.dist((x, y, z), (C, 4.6, C))
                if d < 2.6:
                    roto = math.dist((x, y, z), (C + 2, 6, C - 1)) < 1.6
                    e.pon(x, y, z, 'air' if roto or d < 1.6 else 'waxed_weathered_copper' if (y == 5) else 'iron_block' if azar(x, y, z) < 0.6 else 'waxed_exposed_copper')
    e.barril(C, 3, C, 'sonda_perdida'); e.pon(C, 4, C, 'voltaje:bateria'); e.pon(C, 8, C, 'lightning_rod', facing='up', powered=False, waterlogged=False)
    e.pon(C, 7, C, 'waxed_weathered_copper')
    for a, b in ((3, 3), (-3, 3), (3, -3), (-3, -3)):
        e.pon(C + a, 1, C + b, 'iron_bars', None, **NADA); e.pon(C + a // 3 * 2, 2, C + b // 3 * 2, 'iron_bars', None, **NADA)
    e.guardar(); return e


def trono():
    """El círculo de columnas de basalto donde duerme el coloso."""
    e = Estructura('trono_coloso', 35, 20, 35); C, S = 17, 5
    for x in range(35):
        for z in range(35):
            d = math.hypot(x - C, z - C)
            if d > 17 - azar(x, z) * 1.2:
                continue
            hondo = 2 if d < 12 else 1
            for y in range(S - hondo + 1 if d > 14 else 1, S + 1):
                raya = abs(math.sin(math.atan2(z - C, x - C) * 4 + d * 0.25)) < 0.16 and 3 < d < 12
                e.pon(x, y, z, CUARTEADA if y == S and raya else ('smooth_basalt' if azar(x, z, 3) < 0.55 else ROCA) if y == S else ROCA)
            for y in range(S + 1, 20):
                e.pon(x, y, z, 'air')
    # las columnas: grupos de prismas de distinta altura, con cuatro entradas
    for k in range(28):
        a = k * math.tau / 28
        if min(abs((math.degrees(a) % 90) - 45), 45) > 38:
            continue
        r = 13.4 + azar(k, 1) * 1.6; x, z = round(C + math.cos(a) * r), round(C + math.sin(a) * r); alto = int(5 + azar(k, 2) * 8)
        for dx, dz, h in ((0, 0, 0), (1, 0, -2), (0, 1, -3), (-1, 0, -1), (0, -1, -4)):
            if 0 <= x + dx < 35 and 0 <= z + dz < 35:
                for y in range(S, S + max(2, alto + h) + 1):
                    if y < 20:
                        e.pon(x + dx, y, z + dz, 'basalt', None, axis='y')
        if alto > 10 and S + alto + 1 < 20:
            e.pon(x, S + alto + 1, z, mio('drusa_bismuto'), None, facing='up', waterlogged=False)
    for a, b in ((8, 8), (-8, 8), (8, -8), (-8, -8)):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                e.pon(C + a + dx, S + 1, C + b + dz, 'blackstone' if dx or dz else BISMUTO)
        e.pon(C + a, S + 2, C + b, mio('drusa_bismuto'), None, facing='up', waterlogged=False)
    e.barril(C - 8, S + 1, C - 9, 'trono_coloso', 'north'); e.barril(C + 8, S + 1, C + 9, 'trono_coloso', 'south')
    e.ser('coloso', C + 0.5, S + 1, C + 0.5, 0.0, Despierto=('byte', 0))
    e.guardar(); return e


if __name__ == '__main__':
    for f in (centro, hangar, mercado, invernadero, casas, sonda, trono):
        f()

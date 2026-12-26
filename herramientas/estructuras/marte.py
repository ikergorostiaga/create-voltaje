"""Las estructuras abandonadas de Marte: la colonia (una cúpula de ladrillo, el invernadero, el almacén, la pista y la antena, medio
enterradas en la arena) y la sonda estrellada con su paracaídas.     python3 herramientas/estructuras/marte.py
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'ponder'))
import nbt  # noqa: E402

MOD = 'voltaje_espacio'
DATA = os.path.abspath(os.path.join(AQUI, '..', '..', 'espacio', 'src', 'main', 'resources', 'data'))
NADA = dict(north=False, south=False, east=False, west=False, waterlogged=False)
mio = lambda n: f'{MOD}:{n}'
PANEL, CRISTAL, LUZ, LADRILLO, ARENA, OSCURA, TITANIO = (mio(n) for n in ('panel_base', 'cristal_base', 'luz_base', 'ladrillos_marcianos', 'arena_marciana', 'arena_marciana_oscura', 'bloque_titanio'))


def azar(*k):
    """Un azar que siempre sale igual."""
    n = 1469598103934665603
    for v in k:
        n = ((n ^ (int(v) & 0xFFFFFFFF)) * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    n ^= n >> 29
    return (n * 0xBF58476D1CE4E5B9 & 0xFFFFFFFFFFFFFFFF) / 2 ** 64


class Estructura:
    def __init__(self, nombre, ancho, alto, largo):
        self.nombre, self.tam, self.b, self.seres = nombre, (ancho, alto, largo), {}, []

    def pon(self, x, y, z, bloque, datos=None, **p):
        self.b[(x, y, z)] = (bloque if ':' in bloque else 'minecraft:' + bloque, {k: str(v).lower() for k, v in p.items()}, datos)

    def barril(self, x, y, z, botin=None, cara='up'):
        self.pon(x, y, z, 'barrel', {'id': 'minecraft:barrel', **({'LootTable': mio('chests/' + botin)} if botin else {})}, facing=cara, open=False)

    def ser(self, tipo, x, y, z, giro=0.0, **mas):
        """Un bicho que ya está ahí cuando aparece la estructura."""
        self.seres.append({'pos': ('list', 6, [('double', float(x)), ('double', float(y)), ('double', float(z))]), 'blockPos': ('list', 3, [('int', int(x)), ('int', int(y)), ('int', int(z))]),
                           'nbt': {'id': mio(tipo), 'PersistenceRequired': ('byte', 1), 'Rotation': ('list', 5, [('float', float(giro)), ('float', 0.0)]), **mas}})

    def es(self, x, y, z):
        return self.b.get((x, y, z), (None,))[0]

    def guardar(self):
        paleta, indice, bloques = [], {}, []
        for (x, y, z), (n, p, d) in sorted(self.b.items(), key=lambda k: (k[0][1], k[0][2], k[0][0])):
            assert all(0 <= a < t for a, t in zip((x, y, z), self.tam)), (self.nombre, x, y, z, n)
            k = (n, tuple(sorted(p.items())))
            if k not in indice:
                indice[k] = len(paleta)
                paleta.append({'Name': n, **({'Properties': dict(sorted(p.items()))} if p else {})})
            e = {'pos': ('list', 3, [('int', x), ('int', y), ('int', z)]), 'state': ('int', indice[k])}
            if d:
                e['nbt'] = dict(d)
            bloques.append(e)
        sal = os.path.join(DATA, MOD, 'structure')
        os.makedirs(sal, exist_ok=True)
        nbt.save(os.path.join(sal, self.nombre + '.nbt'), {'DataVersion': ('int', 3955), 'size': ('list', 3, [('int', t) for t in self.tam]),
                                                          'palette': ('list', 10, paleta), 'blocks': ('list', 10, bloques), 'entities': ('list', 10, self.seres)})
        print(self.nombre, len(bloques), 'bloques,', len(paleta), 'distintos')


def colonia():
    e = Estructura('colonia_marciana', 37, 13, 29)
    pon = e.pon
    # ---- la cúpula de ladrillo, de radio 6, con un óculo de cristal arriba y otro en cada lado
    cx, cz, r = 18, 9, 6
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            if d > r + 0.5:
                continue
            pon(x, 0, z, LUZ if abs(d - 4) < 0.45 and (x + z) % 3 == 0 else PANEL if d < r - 0.6 else LADRILLO)
            for y in range(1, 9):
                f = math.sqrt(d * d + (max(0, y - 1.2)) ** 2)
                if f > r + 0.5:
                    continue
                if f <= r - 0.55:
                    pon(x, y, z, 'air')
                else:
                    ojo = d < 2.2 or (y == 2 or y == 3) and min(abs(x - cx), abs(z - cz)) < 1.5
                    pon(x, y, z, CRISTAL if ojo else LADRILLO)
    # la grieta por la que se coló la arena
    for (x, y, z), v in list(e.b.items()):
        if y > 0 and v[0] in (LADRILLO, CRISTAL) and math.dist((x, y, z), (cx - 4, 5, cz + 3.4)) < 2.2 + azar(x, y, z) * 0.9:
            pon(x, y, z, 'air')
    for x in range(cx - 5, cx):
        for z in range(cz, cz + 6):
            for y in range(1, 4):
                if math.dist((x, y * 1.5, z), (cx - 4, 0, cz + 3.6)) < 3.9 and e.es(x, y, z) == 'minecraft:air':
                    pon(x, y, z, ARENA)
    pon(cx, 1, cz, mio('generador_oxigeno'), None, activa=False)
    pon(cx + 2, 1, cz - 4, 'crafting_table'); e.barril(cx + 3, 1, cz - 3, 'colonia_marciana'); e.barril(cx + 4, 1, cz - 2)
    pon(cx + 1, 1, cz - 4, 'smithing_table'); pon(cx, 1, cz - 4, 'lectern', None, facing='south', has_book=False, powered=False)
    for x in (cx + 3, cx + 4):
        pon(x, 1, cz + 2, 'orange_bed', {'id': 'minecraft:bed'}, facing='east', part='foot' if x == cx + 3 else 'head', occupied=False)
    pon(cx + 3, 1, cz + 3, 'lantern', hanging=False, waterlogged=False)

    # ---- el invernadero: medio cilindro de cristal hacia el este, con los cultivos secos
    x0, x1, gz = cx + r, cx + r + 11, cz
    for x in range(x0, x1 + 1):
        nervio = (x - x0) % 4 == 3 or x in (x0, x1)
        for z in range(gz - 4, gz + 5):
            for y in range(0, 6):
                d = math.hypot(z - gz, max(0, y - 0.6))
                if d > 4.45:
                    continue
                if y == 0:
                    pon(x, 0, z, PANEL if abs(z - gz) in (0, 4) or x in (x0, x1) else 'coarse_dirt' if azar(x, z) < 0.7 else ARENA)
                elif d > 3.4 or x == x1:
                    puerta = x == x1 and abs(z - gz) == 0 and y < 3
                    roto = azar(x, y, z, 5) < 0.16 and not nervio
                    pon(x, y, z, 'air' if puerta or roto else PANEL if nervio else CRISTAL)
                else:
                    pon(x, y, z, 'air')
                if y == 1 and 1 < abs(z - gz) < 4 and x0 < x < x1 and e.es(x, 0, z) == 'minecraft:coarse_dirt' and azar(x, z, 7) < 0.55:
                    pon(x, 1, z, 'dead_bush')
    for y in (1, 2):
        for z in (gz - 1, gz, gz + 1):
            for x in range(x0 - 2, x0 + 1):
                pon(x, y, z, 'air')
    pon(x0 + 5, 0, gz, LUZ); pon(x0 + 9, 0, gz, LUZ)
    pon(x0 + 6, 1, gz - 2, mio('huerto_espacial'), None, activa=False)
    e.barril(x1 - 1, 1, gz + 3, 'colonia_marciana')

    # ---- el almacén, al oeste: un pasillo y una nave de paneles con el techo hundido
    for x in range(cx - r - 3, cx - r + 1):
        for z in range(cz - 1, cz + 2):
            pon(x, 0, z, PANEL)
            for y in (1, 2, 3):
                pon(x, y, z, PANEL if y == 3 else 'air')
        for y in (1, 2, 3):
            for z in (cz - 2, cz + 2):
                pon(x, y, z, CRISTAL if y == 2 else LADRILLO)
        pon(x, 0, cz - 2, LADRILLO); pon(x, 0, cz + 2, LADRILLO)
    for x in range(1, 10):
        for z in range(cz - 5, cz + 6):
            canto = x in (1, 9) or z in (cz - 5, cz + 5)
            pon(x, 0, z, PANEL)
            for y in range(1, 6):
                if y == 5:
                    hundido = math.hypot(x - 4, z - (cz + 1)) < 2.6 + azar(x, z, 9)
                    pon(x, y, z, 'air' if hundido else LUZ if (x, z) in ((3, cz - 3), (7, cz - 3), (7, cz + 3)) else PANEL)
                elif canto:
                    pon(x, y, z, 'air' if x == 9 and abs(z - cz) < 2 and y < 3 else LADRILLO if y == 1 else CRISTAL if y == 3 and (x + z) % 3 else PANEL)
                else:
                    pon(x, y, z, 'air')
    # las estanterías de barriles, y lo que se cayó del techo
    for z in (cz - 4, cz - 3):
        for x in (2, 3, 5, 6, 7):
            e.barril(x, 1, z, 'colonia_marciana' if (x, z) in ((3, cz - 4), (6, cz - 3)) else None, 'south')
            if azar(x, z, 3) < 0.5 and z == cz - 4:
                e.barril(x, 2, z, None, 'south')
    for x in range(2, 7):
        for z in range(cz - 1, cz + 4):
            d = math.hypot(x - 4, z - (cz + 1))
            for y in range(1, 4):
                if d + y * 1.1 < 3.2 + azar(x, z, 4):
                    pon(x, y, z, ARENA)
    pon(4, 1, cz + 1, PANEL); pon(5, 2, cz + 1, PANEL)
    e.barril(8, 1, cz + 4, 'colonia_marciana')

    # ---- la pista, al sur, con el cohete de carga tumbado, y la torre de comunicaciones
    px, pz = 27, 22
    for x in range(px - 5, px + 6):
        for z in range(pz - 5, pz + 6):
            d = math.hypot(x - px, z - pz)
            if d < 5.4:
                pon(x, 0, z, 'black_concrete' if d > 4.5 else 'orange_concrete' if abs(d - 3) < 0.5 else 'gray_concrete' if azar(x, z, 2) < 0.8 else ARENA)
                for y in range(1, 7):
                    pon(x, y, z, 'air')
    for x in range(px - 4, px + 5):
        gordo = 1 if px - 3 <= x <= px + 2 else 0
        for z in range(pz - gordo, pz + gordo + 1):
            for y in range(1, 2 + 2 * gordo):
                if gordo and y == 2 and z == pz:
                    pon(x, y, z, 'air')
                else:
                    pon(x, y, z, 'polished_basalt' if x == px - 4 else 'white_concrete' if (x - px) % 3 else 'yellow_concrete', **({'axis': 'x'} if x == px - 4 else {}))
    pon(px + 4, 1, pz, 'orange_concrete'); pon(px, 3, pz, 'air'); pon(px + 1, 3, pz, 'air'); pon(px, 3, pz + 1, 'air')
    e.barril(px, 2, pz, 'colonia_marciana'); e.barril(px + 1, 2, pz)
    tx, tz = 13, 22
    for x in range(tx - 1, tx + 2):
        for z in range(tz - 1, tz + 2):
            pon(x, 0, z, PANEL)
    pon(tx, 1, tz, TITANIO)
    for y in range(2, 10):
        pon(tx, y, tz, 'iron_bars', **NADA)
    for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        pon(tx + a, 1, tz + b, 'iron_bars', **NADA)
    pon(tx, 10, tz, LUZ); pon(tx, 11, tz, 'lightning_rod', facing='up', powered=False, waterlogged=False)
    # ---- los paneles solares, algunos ya tapados
    for i in range(4):
        x = 16 + i * 2
        pon(x, 0, 27, PANEL); pon(x, 1, 27, 'voltaje:panel_solar')
        if i in (1, 2):
            pon(x, 2, 27, ARENA)
    pon(20, 1, 18, mio('bandera'), {'id': f'{MOD}:bandera'}, facing='north'); pon(20, 0, 18, ARENA)

    # ---- la arena que el viento ha ido amontonando por el oeste y el sur de cada pared
    for x in range(0, 37):
        for z in range(0, 29):
            for y in range(1, 5):
                if (x, y, z) in e.b:
                    continue
                pared = min((k + 0.45 * abs(j) for k in range(1, 5) for j in range(-1, 2)
                             if e.es(x + k, y, z + j) in (LADRILLO, PANEL, CRISTAL)), default=9)
                pared = min(pared, min((k + 0.6 for k in range(1, 4) if e.es(x, y, z - k) in (LADRILLO, PANEL, CRISTAL)), default=9))
                if pared + (y - 1) * 1.25 < 3.1 + azar(x // 2, z // 2, 6) * 1.4 and (y == 1 or (x, y - 1, z) in e.b):
                    pon(x, y, z, ARENA)
            if (x, 1, z) in e.b and (x, 0, z) not in e.b:
                pon(x, 0, z, ARENA)
    e.guardar()


def sonda():
    e = Estructura('sonda_marciana', 15, 7, 11)
    pon = e.pon
    cx, cz = 4, 5
    for x in range(0, 9):
        for z in range(1, 10):
            d = math.hypot(x - cx, z - cz)
            if d < 3.9 + azar(x, z) * 0.7:
                pon(x, 0, z, OSCURA if d < 3 else ARENA)
                for y in range(1, 6):
                    pon(x, y, z, 'air')
                if d > 3 and azar(x, z, 1) < 0.6:
                    pon(x, 1, z, ARENA)
    # el cuerpo, clavado de lado
    for x in (cx - 1, cx, cx + 1):
        for z in (cz - 1, cz, cz + 1):
            esquina = x != cx and z != cz
            pon(x, 1, z, 'iron_bars' if esquina else 'polished_basalt', **(NADA if esquina else {'axis': 'y'}))
            pon(x, 2, z, 'gold_block' if (x, z) == (cx, cz) else 'orange_terracotta' if not esquina else 'white_concrete')
    e.barril(cx, 1, cz, 'sonda_marciana'); pon(cx, 3, cz, TITANIO); pon(cx + 1, 3, cz, 'iron_trapdoor', facing='east', half='bottom', open=True, powered=False, waterlogged=False)
    pon(cx, 4, cz, 'lightning_rod', facing='up', powered=False, waterlogged=False); pon(cx - 1, 3, cz + 1, 'iron_bars', **NADA)
    pon(cx - 2, 1, cz - 2, 'voltaje:panel_solar'); pon(cx - 2, 0, cz - 2, OSCURA)
    # el paracaídas, tirado hacia el este: gajos naranjas y blancos, y las cuerdas
    for x in range(8, 15):
        for z in range(1, 10):
            d = math.hypot((x - 11.4) * 1.1, z - cz)
            if d < 3.9:
                g = int((math.atan2(z - cz, x - 11.4) + math.pi) / (math.pi / 4) + 1e-6) % 2
                alto = 2 if d < 1.6 and azar(x, z, 8) < 0.7 else 1
                pon(x, 0, z, ARENA)
                for y in range(1, alto + 1):
                    pon(x, y, z, 'orange_wool' if g else 'white_wool')
    for x in (cx + 2, cx + 3):
        pon(x, 1, cz, 'chain', axis='x', waterlogged=False)
    e.guardar()


if __name__ == '__main__':
    colonia()
    sonda()

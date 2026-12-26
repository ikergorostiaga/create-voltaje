"""La central nuclear abandonada: escribe la estructura (.nbt). Los datos que la ponen en el mundo están en datos_v23.py.
    python3 herramientas/estructuras/central_nuclear.py [dibujo.png]      (con un nombre, además la dibuja en 3D y por pisos)

Arriba: el patio con su valla, la torre de refrigeración rota, el edificio del reactor hundido y el de control. Abajo: el sótano, un
pasillo en U con barreras láser que lleva a la tarjeta amarilla, de ahí al laboratorio con la roja, y de ahí al balcón de la sala de Argos.
"""
import math
import os
import sys

import marte
from marte import Estructura, azar

marte.MOD = 'voltaje'
marte.DATA = os.path.abspath(os.path.join(marte.AQUI, '..', '..', 'src', 'main', 'resources', 'data'))
v = lambda n: 'voltaje:' + n
HOR, GRI, FRA, BAL, ROT, OXI, REJ, COR, BID = (v(n) for n in ('hormigon_central', 'hormigon_central_agrietado', 'hormigon_franjas', 'baldosa_central', 'baldosa_central_rota', 'plancha_oxidada', 'rejilla_metal', 'corio', 'bidon_residuos'))
ANCHO, ALTO, LARGO = 48, 48, 50
G = 22              # la altura del suelo del patio dentro de la estructura
S = 10              # el suelo del sótano
F = 2               # el suelo de la sala de Argos
UNE = ('iron_bars', 'glass_pane')


class Central(Estructura):
    def caja(self, x0, y0, z0, x1, y1, z1, f, *a, **k):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    n = f(x, y, z) if callable(f) else f
                    if n:
                        self.pon(x, y, z, n, *a, **k)

    def bombilla(self, x, y, z, rota=0.25):
        self.pon(x, y, z, 'waxed_exposed_copper_bulb', lit=azar(x, y, z, 5) > rota, powered=False)

    def alarma(self, x, y, z, cara, on=False):
        self.pon(x, y, z, v('luz_emergencia'), {'id': v('luz_emergencia')}, facing=cara, lit=on, powered=False)

    def laser(self, x, y, z, cara, ritmo=0, fase=0):
        self.pon(x, y, z, v('barrera_laser'), {'id': v('barrera_laser'), 'Energy': ('int', 0), 'Largo': ('int', 0), 'Ritmo': ('int', ritmo), 'Fase': ('int', fase), 'Propia': ('byte', 1)}, facing=cara, lit=ritmo == 0, triggered=False)

    def puerta(self, color, x, y, z, cara, bisagra='left'):
        for i, h in enumerate(('lower', 'upper')):
            self.pon(x, y + i, z, v('puerta_tarjeta_' + color), facing=cara, half=h, hinge=bisagra, open=False, powered=False)

    def jaula(self, x, y, z, bicho='zombi_irradiado', cada=500):
        self.pon(x, y, z, 'spawner', {'id': 'minecraft:mob_spawner', 'SpawnData': {'entity': {'id': v(bicho)}, 'custom_spawn_rules': {'block_light_limit': {'min_inclusive': ('int', 0), 'max_inclusive': ('int', 15)}}},
                                      'Delay': ('short', 60), 'MinSpawnDelay': ('short', cada), 'MaxSpawnDelay': ('short', cada * 2), 'SpawnCount': ('short', 2), 'MaxNearbyEntities': ('short', 4), 'RequiredPlayerRange': ('short', 11), 'SpawnRange': ('short', 3)})

    def escalera(self, x, y, z, cara, mitad='bottom', b='stone_brick_stairs'):
        self.pon(x, y, z, b, facing=cara, half=mitad, shape='straight', waterlogged=False)

    def cartel(self, x, y, z, cara, *lineas, color='black'):
        t = list(lineas) + [''] * (4 - len(lineas)); vacio = {'messages': ('list', 8, ['""'] * 4), 'color': 'black', 'has_glowing_text': ('byte', 0)}
        self.pon(x, y, z, 'birch_wall_sign', {'id': 'minecraft:sign', 'is_waxed': ('byte', 1), 'front_text': {'messages': ('list', 8, ['"%s"' % q for q in t]), 'color': color, 'has_glowing_text': ('byte', 0)}, 'back_text': vacio},
                 facing=cara, waterlogged=False)

    def conectar(self):
        """Une los barrotes y los cristales finos con lo que tienen al lado."""
        for (x, y, z), (n, p, d) in list(self.b.items()):
            n = n.split(':')[1]
            if n in UNE:
                q = {'waterlogged': 'false'}
                for c, dx, dz in (('north', 0, -1), ('south', 0, 1), ('west', -1, 0), ('east', 1, 0)):
                    o = self.es(x + dx, y, z + dz); o = o.split(':')[1] if o else 'air'
                    q[c] = str(o in UNE or o in LLENOS).lower()
                self.b[(x, y, z)] = ('minecraft:' + n, q, d)


LLENOS = {q.split(':')[1] for q in (HOR, GRI, FRA, BAL, ROT, OXI, COR)} | {'panel_control', 'waxed_exposed_copper_bulb', 'polished_basalt', 'stone_bricks', 'smooth_stone'}
muro = lambda x, y, z: GRI if azar(x, y, z, 11) > 0.84 else HOR
piso = lambda x, y, z: None if False else ROT if azar(x, y, z, 12) > 0.8 else BAL


def patio(x, y, z):
    a = azar(x, z, 21) * 0.5 + azar(x // 3, z // 3, 22) * 0.5
    return 'gravel' if a < 0.3 else 'coarse_dirt' if a < 0.45 else GRI if a < 0.6 else 'andesite' if a < 0.68 else HOR if a < 0.76 else 'moss_block' if a > 0.88 else 'coarse_dirt'


def superficie(e):
    pon, caja = e.pon, e.caja
    # el terreno: un muro de contención alrededor, tierra por debajo y el cielo despejado
    caja(0, G + 1, 0, ANCHO - 1, G + 9, LARGO - 1, 'air')
    caja(1, G - 1, 1, ANCHO - 2, G - 1, LARGO - 2, 'dirt'); caja(1, G, 1, ANCHO - 2, G, LARGO - 2, patio)
    for x in range(ANCHO):
        for z in range(LARGO):
            if x in (0, ANCHO - 1) or z in (0, LARGO - 1):
                caja(x, G - 7, z, x, G, z, muro)
    # el camino de la puerta al edificio de control y al reactor
    for x in range(1, ANCHO - 1):
        for z in range(1, LARGO - 1):
            if x in (14, 15, 16, 17) and z < 24 or z in (17, 18, 19) and 14 <= x <= 38:
                pon(x, G, z, 'gray_concrete' if azar(x, z, 31) > 0.3 else 'cracked_stone_bricks' if azar(x, z, 32) > 0.5 else 'gravel')
                if (x == 15 and z % 4 < 2 and z < 16) and azar(x, z, 33) > 0.3:
                    pon(x, G, z, 'yellow_concrete')
    # la valla, con sus huecos
    for i in range(max(ANCHO, LARGO)):
        for x, z in {(i, 0), (i, LARGO - 1), (0, i), (ANCHO - 1, i)}:
            if x >= ANCHO or z >= LARGO or z == 0 and 13 <= x <= 18:
                continue
            if i % 6 == 0:
                caja(x, G + 1, z, x, G + 3, z, FRA if i % 12 == 0 else HOR)
            elif azar(x // 3, z // 3, 41) > 0.2:
                for y in (1, 2, 3):
                    if azar(x, y, z, 42) > 0.1 * y:
                        pon(x, G + y, z, 'iron_bars')
    # la entrada
    for x in (13, 18):
        caja(x, G + 1, 0, x, G + 5, 0, FRA); e.alarma(x, G + 6, 0, 'up', True)
    caja(13, G + 5, 0, 18, G + 5, 0, OXI); pon(18, G + 5, 0, FRA); pon(13, G + 5, 0, FRA)
    e.cartel(13, G + 3, 1, 'south', 'CENTRAL', 'NUCLEAR', 'ARGOS-3'); pon(12, G + 1, 0, HOR); pon(12, G + 2, 0, HOR); pon(12, G + 3, 0, HOR)
    # la garita
    caja(20, G + 1, 2, 23, G + 3, 5, 'air'); caja(20, G, 2, 23, G, 5, OXI); caja(20, G + 4, 2, 23, G + 4, 5, OXI)
    for x, z in ((20, 2), (23, 2), (20, 5), (23, 5)):
        caja(x, G + 1, z, x, G + 3, z, HOR)
    for x in (21, 22):
        for z in (2, 5):
            pon(x, G + 1, z, OXI); pon(x, G + 2, z, 'glass_pane') if azar(x, z, 44) > 0.4 else None
    pon(23, G + 1, 3, OXI); pon(23, G + 1, 4, OXI); pon(23, G + 2, 4, 'glass_pane'); e.barril(22, G + 1, 3, 'central_patio')
    # un poste de alta tensión, partido
    for y in range(1, 17):
        r = 2 if y < 6 else 1
        for x, z in ((6 - r, 7 - r), (6 + r, 7 - r), (6 - r, 7 + r), (6 + r, 7 + r)):
            if y < 15 or (x, z) == (5, 6):
                pon(x, G + y, z, 'iron_bars')
        if y in (5, 6, 11):
            caja(6 - r, G + y, 7 - r, 6 + r, G + y, 7 + r, lambda x, yy, z: OXI if azar(x, yy, z, 51) > 0.25 else None)
    for x in range(1, 12):
        pon(x, G + 12, 7, OXI)
        if x in (1, 3, 9, 11):
            for q in range(1, 3 + (x == 11) * 5):
                pon(x, G + 12 - q, 7, 'chain', axis='y', waterlogged=False)
    # bidones tirados por el patio
    for k in range(16):
        x, z = 2 + int(azar(k, 61) * 44), 2 + int(azar(k, 62) * 46)
        if (e.es(x, G + 1, z) or '').endswith('air') and not (13 <= x <= 18 and z < 24):
            pon(x, G + 1, z, BID); pon(x, G, z, GRI)


def torre(e):
    """La torre de refrigeración: ancha abajo, estrecha a dos tercios, y con un buen bocado arriba."""
    cx, cz, H = 36, 33, 25
    for y in range(-1, H + 1):
        r = 6.6 + 3.6 * (abs(y - 17) / 18) ** 1.7 if y < 17 else 6.6 + 1.1 * ((y - 17) / 8) ** 2
        for x in range(cx - 11, cx + 12):
            for z in range(cz - 11, cz + 12):
                d, a = math.hypot(x - cx, z - cz), math.atan2(z - cz, x - cx)
                if not (0 < x < ANCHO - 1 and 0 < z < LARGO - 1):
                    continue
                if y <= 0:
                    if d < r + 0.6:
                        e.pon(x, G + y, z, muro(x, y, z) if d > r - 1.2 or y < 0 else 'water' if d < r - 1.6 and azar(x, z, 71) > 0.06 else GRI, **({'level': 0} if False else {}))
                    continue
                if abs(d - r) < 0.62:
                    corte = 25 - 13 * max(0, math.cos(a - 2.5)) ** 3 - 2.2 * azar(int(a * 5), 72)      # el bocado, hacia el suroeste
                    if y > corte:
                        continue
                    if y <= 3:      # las patas en zigzag
                        if int((a + math.pi) * r / 1.6 + y * 0.8) % 3 == 0 or y == 3:
                            e.pon(x, G + y, z, HOR)
                        else:
                            e.pon(x, G + y, z, 'air')
                    else:
                        e.pon(x, G + y, z, FRA if y in (20, 21) else 'mossy_cobblestone' if y < 7 and azar(x, y, z, 73) > 0.85 else muro(x, y, z))
                elif d < r and y <= 9:
                    e.pon(x, G + y, z, 'air')
    # los cascotes del bocado
    for k in range(34):
        a, d = 2.5 + (azar(k, 74) - 0.5) * 1.6, 11 + azar(k, 75) * 4.5
        x, z = int(cx + math.cos(a) * d), int(cz + math.sin(a) * d)
        if 1 < x < ANCHO - 2 and 1 < z < LARGO - 2 and (e.es(x, G + 1, z) or '').endswith('air'):
            for y in range(1, 2 + int(azar(k, 76) * 2.4)):
                e.pon(x, G + y, z, GRI if azar(k, y, 77) > 0.4 else 'cobblestone')
    # la isla del centro, con lo que esconde
    for x in range(cx - 1, cx + 2):
        for z in range(cz - 1, cz + 2):
            e.pon(x, G, z, OXI)
    e.barril(cx, G + 1, cz, 'central_patio'); e.pon(cx + 1, G + 1, cz, BID); e.pon(cx - 1, G + 1, cz + 1, BID)
    for i in range(1, 9):       # la pasarela que llega hasta ella
        e.pon(cx - 1 - i, G, cz, OXI if azar(i, 78) > 0.2 else REJ)
    for y in (1, 2):
        for z in (cz - 1, cz, cz + 1):
            for x in (cx - 11, cx - 10, cx - 9):
                if x > 0:
                    e.pon(x, G + y, z, 'air')


def reactor(e):
    """El edificio del reactor: un cilindro con su cúpula reventada."""
    cx, cz, R = 15.5, 33.5, 9.2
    for x in range(5, 27):
        for z in range(23, 45):
            d, a = math.hypot(x - cx, z - cz), math.atan2(z - cz, x - cx)
            if d > R + 0.5:
                continue
            e.pon(x, G, z, muro(x, 0, z) if d > R - 0.6 else piso(x, 0, z)); e.pon(x, G - 1, z, HOR)
            for y in range(1, 19):
                f = d if y <= 9 else math.hypot(d, (y - 9) * 1.05)
                if f > R + 0.5:
                    continue
                roto = 15.5 - 9 * max(0, math.cos(a - 1.1)) ** 2 - 2.5 * azar(int(a * 4), 81) if y > 7 else 99
                if f > R - 0.55 and y <= roto and not (d < 4.4 and y > 12):
                    e.pon(x, G + y, z, FRA if y == 8 else muro(x, y, z))
                elif y <= 12 or f <= R - 0.55:
                    e.pon(x, G + y, z, 'air')
    # la puerta, al norte
    for x in (14, 15, 16, 17):
        for y in (1, 2, 3, 4):
            for z in (23, 24, 25):
                if e.es(x, G + y, z):
                    e.pon(x, G + y, z, 'air')
    for x in (13, 18):
        for y in (1, 2, 3, 4):
            e.pon(x, G + y, 24, FRA)
    for x in range(13, 19):
        e.pon(x, G + 5, 24, FRA)
    e.cartel(12, G + 3, 24, 'north', '', 'REACTOR 3', 'Solo personal', 'autorizado', color='red'); e.alarma(18, G + 3, 23, 'north', True)
    # la tapa del reactor, reventada: corio, las barras de control torcidas y fuego verde
    for x in range(10, 22):
        for z in range(28, 40):
            d = math.hypot(x - cx, z - cz)
            if d < 5.2:
                e.pon(x, G, z, OXI if d > 4 else COR if azar(x, z, 82) > 0.45 else REJ if azar(x, z, 83) > 0.5 else GRI)
                if 4.2 < d and azar(x, z, 84) > 0.45:
                    e.pon(x, G + 1, z, FRA)
                elif d < 3.4 and azar(x, z, 85) > 0.62:
                    for y in range(1, 2 + int(azar(x, z, 86) * 5)):
                        e.pon(x, G + y, z, 'polished_basalt', axis='y')
                elif d < 4 and azar(x, z, 87) > 0.8:
                    e.pon(x, G + 1, z, COR)
    e.barril(8, G + 1, 36, 'central_patio'); e.jaula(22, G + 1, 38); e.pon(9, G + 1, 37, BID); e.pon(8, G + 1, 35, BID)
    for k in range(18):
        a, d = 1.1 + (azar(k, 88) - 0.5) * 2, 5.6 + azar(k, 89) * 3
        x, z = int(cx + math.cos(a) * d), int(cz + math.sin(a) * d)
        if (e.es(x, G + 1, z) or '').endswith('air'):
            e.pon(x, G + 1, z, GRI if azar(k, 90) > 0.5 else 'cobblestone')


def control(e):
    """El edificio de control, con la escalera que baja al sótano."""
    x0, x1, z0, z1, H = 27, 46, 3, 14, 6
    e.caja(x0, G, z0, x1, G, z1, lambda x, y, z: piso(x, y, z) if x0 < x < x1 and z0 < z < z1 else HOR); e.caja(x0, G - 1, z0, x1, G - 1, z1, HOR)
    for y in range(1, H + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                borde = x in (x0, x1) or z in (z0, z1); esq = x in (x0, x1) and z in (z0, z1)
                if y == H:
                    e.pon(x, G + y, z, muro(x, y, z) if azar(x // 2, z // 2, 91) > 0.1 or borde else 'air')
                elif borde:
                    ventana = y in (2, 3) and not esq and ((x - x0) % 5 in (1, 2, 3) if z in (z0, z1) else z in (6, 7, 10, 11))
                    e.pon(x, G + y, z, (('glass_pane' if azar(x, y, z, 92) > 0.45 else 'air') if ventana else FRA if y == 5 else muro(x, y, z)))
                else:
                    e.pon(x, G + y, z, 'air')
    # la puerta: al sur, hacia el camino
    e.caja(33, G + 1, z1, 34, G + 3, z1, 'air'); e.pon(32, G + 3, z1 + 1, 'air'); e.cartel(32, G + 3, z1 + 1, 'south', '', 'SALA DE', 'CONTROL'); e.alarma(35, G + 3, z1 + 1, 'south', True)
    e.caja(33, G, 15, 34, G, 16, 'gray_concrete')
    # el tejado: una antena y los aparatos del aire
    e.caja(29, G + H + 1, 6, 31, G + H + 2, 8, OXI); e.caja(35, G + H + 1, 9, 36, G + H + 1, 11, OXI)
    for y in range(1, 7):
        e.pon(44, G + H + y, 5, 'iron_bars' if y < 6 else 'lightning_rod', **({} if y < 6 else dict(facing='up', powered=False, waterlogged=False)))
    # la sala de mandos: los armarios en la pared del norte y dos filas de mesas
    for x in range(28, 38):
        if x != 33:
            e.pon(x, G + 1, 4, v('panel_control'), facing='south')
            if azar(x, 93) > 0.3:
                e.pon(x, G + 2, 4, v('panel_control'), facing='south')
    for x in (29, 30, 32, 33, 35, 36):
        e.escalera(x, G + 1, 8, 'north', 'top', 'smooth_quartz_stairs' if False else 'polished_andesite_stairs')
        if azar(x, 94) > 0.4:
            e.pon(x, G + 2, 8, 'stone_pressure_plate' if azar(x, 95) > 0.5 else 'heavy_weighted_pressure_plate', **({'powered': False} if azar(x, 95) > 0.5 else {'power': 0}))
    e.barril(28, G + 1, 12, 'central_patio'); e.barril(28, G + 1, 13, 'central_sotano'); e.pon(29, G + 1, 13, OXI); e.pon(37, G + 1, 13, BID)
    e.bombilla(33, G + H - 0, 7, 0); e.bombilla(33, G + H, 11, 0); e.alarma(33, G + 4, 4, 'south', True)
    # la caja de la escalera: por fuera x 39..46, z 3..14
    for y in range(S, G + H):
        for x in range(39, 47):
            for z in range(3, 15):
                if y > G and x > 39:
                    continue
                if x == 39:
                    if y > G:
                        e.pon(x, y, z, muro(x, y, z)) if 3 < z < 14 else None
                    elif z < 14:
                        e.pon(x, y, z, muro(x, y, z))
                elif x == 46 or z in (3, 14):
                    e.pon(x, y, z, muro(x, y, z))
                elif z > 12:
                    e.pon(x, y, z, HOR)
                elif y > S:
                    e.pon(x, y, z, 'air')
    e.caja(39, G + 1, 4, 39, G + 3, 5, 'air'); e.caja(40, G, 4, 42, G, 4, piso); e.caja(43, G, 4, 45, G, 4, piso)
    for x in (40, 41, 42):
        for z in range(5, 13):
            if azar(x, z, 96) > 0.12 and z > 11:
                e.pon(x, G, z, REJ)
    for i in range(6):          # el primer tramo baja hacia el sur; el segundo vuelve
        for x in (43, 44, 45):
            e.escalera(x, G - i, 5 + i, 'north')
            e.caja(x, S, 5 + i, x, G - i - 1, 5 + i, HOR)
        for x in (40, 41, 42):
            e.escalera(x, S + 6 - i, 10 - i, 'south')
            e.caja(x, S, 10 - i, x, S + 5 - i, 10 - i, HOR)
    e.caja(40, S, 11, 45, G - 6, 12, HOR); e.caja(40, G - 6, 11, 45, G - 6, 12, piso); e.caja(40, S, 4, 42, S, 4, piso); e.caja(43, S, 4, 45, G - 1, 4, HOR)
    e.caja(43, G, 4, 45, G, 4, piso)
    for z in range(5, 11):      # el muro bajo entre los dos tramos
        y = G - (z - 5)
        e.pon(42, y + 1, z, 'iron_bars') if y + 1 > S + 6 - (10 - z) + 2 else None
    e.alarma(42, G - 3, 12, 'north', True); e.bombilla(43, G - 1, 13, 0); e.pon(45, G - 5, 12, BID)
    e.cartel(40, G + 2, 6, 'east', 'SÓTANO', 'Nivel de', 'radiación:', 'ALTO', color='red')


def sotano(e):
    """El pasillo en U: hacia el oeste por el norte, y de vuelta por el sur."""
    X0, X1 = 2, 47
    techo = S + 5
    # todo macizo y luego los huecos
    e.caja(X0, S, 3, 39, techo, 19, muro); e.caja(29, S, 13, 47, techo, 21, muro)
    suelo = lambda a, b, c, d: (e.caja(a, S, b, c, S, d, piso), e.caja(a, S + 1, b, c, S + 4, d, 'air'))
    suelo(3, 4, 39, 6)          # A, el pasillo del norte
    suelo(3, 7, 8, 13)          # la vuelta
    suelo(3, 14, 28, 16)        # B, el del sur
    suelo(30, 8, 38, 12); suelo(20, 8, 28, 12); suelo(10, 8, 18, 12)       # vestuario, residuos y máquinas
    suelo(30, 14, 45, 20)       # el laboratorio
    for x, z in ((32, 7), (24, 7), (14, 7), (12, 13)):
        for y in (1, 2):
            e.pon(x, S + y, z, 'air')
        e.pon(x, S, z, piso(x, 0, z)); e.pon(x, S + 3, z, FRA)
    # la franja de peligro por las paredes de los pasillos, las bombillas y los tubos
    for x in range(3, 39):
        for z in (3, 7, 13, 17):
            if (e.es(x, S + 3, z) in (HOR, GRI)) and (z in (3, 7) or x < 29):
                e.pon(x, S + 3, z, OXI if azar(x, z, 101) > 0.6 else HOR)
        if x % 5 == 0:
            e.bombilla(x, techo, 5, 0.35)
            if x < 29:
                e.bombilla(x, techo, 15, 0.35)
        if x < 38:
            e.pon(x, S + 4, 4, 'polished_basalt', axis='x')
            if 3 < x < 28:
                e.pon(x, S + 4, 16, 'polished_basalt', axis='x')
    # las barreras del pasillo A: una baja para aprender (se salta), una doble a pulsos y tres seguidas con ritmo
    e.laser(36, S + 1, 3, 'south')
    for y in (1, 2):
        e.laser(29, S + y, 3, 'south', 40)
        e.laser(20, S + y, 7, 'north', 30); e.laser(18, S + y, 3, 'south', 30, 20); e.laser(16, S + y, 7, 'north', 30, 40)
        e.laser(9, S + y, 11, 'west', 36); e.laser(9, S + y, 9, 'west', 36, 36)
        e.laser(19, S + y, 17, 'north', 44); e.laser(22, S + y, 13, 'south', 44, 22)
    e.laser(8, S + 1, 3, 'south'); e.laser(25, S + 1, 17, 'north'); e.laser(26, S + 2, 17, 'north', 50)
    for x, z, c in ((34, 3, 'south'), (13, 3, 'south'), (6, 17, 'north'), (27, 13, 'south')):
        e.alarma(x, S + 3, z + (1 if c == 'south' else -1), c, True)
    # el vestuario: taquillas, un banco y algo que vive dentro
    for x in range(33, 39):
        for y in (1, 2):
            e.pon(x, S + y, 12, OXI)
    e.barril(34, S + 1, 12, 'central_sotano', 'north'); e.barril(37, S + 2, 12, 'central_sotano', 'north')
    for x in (34, 35, 36):
        e.escalera(x, S + 1, 9, 'south', 'top', 'polished_andesite_stairs')
    e.jaula(30, S + 1, 12); e.bombilla(34, techo, 10, 0); e.pon(38, S + 1, 8, 'cobweb'); e.pon(30, S + 4, 8, 'cobweb'); e.pon(38, S + 4, 12, 'cobweb')
    # los residuos: hileras de bidones, uno reventado, y la tarjeta amarilla al fondo
    for x in range(20, 29):
        for z in (8, 10, 12):
            if x not in (23, 24, 25) and azar(x, z, 111) > 0.22:
                e.pon(x, S + 1, z, BID)
                if azar(x, z, 112) > 0.6:
                    e.pon(x, S + 2, z, BID)
    for x, z in ((21, 9), (22, 9), (21, 11), (27, 11), (26, 12), (22, 12)):
        e.pon(x, S, z, COR); (e.pon(x, S + 1, z, 'air') if z in (9, 11) else None)
    e.barril(24, S + 1, 12, 'central_amarilla', 'up'); e.pon(23, S + 1, 12, FRA); e.pon(25, S + 1, 12, FRA); e.bombilla(24, techo, 10, 0); e.alarma(24, S + 3, 12, 'north', True)
    e.cartel(23, S + 2, 6, 'north', 'RESIDUOS', 'Usa el traje', 'antirradiación', color='red')
    # las máquinas: los generadores oxidados y los rodadores que las cuidan
    for x0 in (10, 16):
        e.caja(x0, S + 1, 9, x0 + 1, S + 2, 11, OXI)
        e.pon(x0, S + 3, 10, 'polished_basalt', axis='y'); e.pon(x0, S + 4, 10, 'polished_basalt', axis='y')
    for x in (13, 14, 15):
        e.pon(x, S + 1, 12, v('panel_control'), facing='north')
    e.barril(18, S + 1, 8, 'central_sotano'); e.bombilla(14, techo, 10, 0)
    # la vuelta: escombros y hongos que brillan
    for x, z in ((8, 13), (7, 13), (8, 12), (3, 13)):
        e.pon(x, S + 1, z, GRI)
    e.pon(8, S + 2, 13, 'cobblestone'); e.barril(8, S + 1, 7, 'central_sotano'); e.bombilla(6, techo, 10, 0)
    # las puertas: la amarilla cierra el pasillo B y la roja da a la sala
    for y in (1, 2, 3, 4):
        for z in (14, 15, 16):
            e.pon(29, S + y, z, FRA if y == 3 else HOR)
    e.pon(29, S, 15, BAL); e.puerta('amarilla', 29, S + 1, 15, 'east')
    e.cartel(28, S + 3, 14, 'west', '', 'LABORATORIO', 'Tarjeta amarilla')
    # el laboratorio: mesas, tanques verdes y, en la vitrina, la tarjeta roja
    for x in (33, 36, 39):
        e.pon(x, S, 20, 'sea_lantern'); e.caja(x, S + 1, 20, x, S + 3, 20, 'lime_stained_glass'); e.pon(x, S + 4, 20, OXI)
        for q in (-1, 1):
            e.caja(x + q, S + 1, 20, x + q, S + 4, 20, OXI if q < 0 else FRA) if x + q < 41 else None
    for x in range(32, 42, 1):
        if x not in (35, 38):
            e.escalera(x, S + 1, 17, 'north', 'top', 'polished_andesite_stairs')
    for x, b in ((32, 'brewing_stand'), (34, 'lantern'), (36, 'potted_red_mushroom'), (39, 'brewing_stand'), (41, 'potted_brown_mushroom')):
        e.pon(x, S + 2, 17, b, **({'has_bottle_0': True, 'has_bottle_1': False, 'has_bottle_2': x > 35} if b == 'brewing_stand' else {'hanging': False, 'waterlogged': False} if b == 'lantern' else {}))
    e.barril(45, S + 1, 17, 'central_roja', 'west'); e.pon(45, S, 16, FRA); e.pon(45, S, 18, FRA)
    for z in (16, 18):
        e.caja(45, S + 1, z, 45, S + 3, z, FRA)
    e.alarma(45, S + 3, 17, 'west', True); e.barril(30, S + 1, 20, 'central_sotano'); e.jaula(43, S + 1, 20)
    for x in (32, 37, 42):
        e.bombilla(x, techo, 16, 0.15)
    for x in range(41, 45):
        e.pon(x, S + 1, 14, v('panel_control'), facing='south')
    # los guardias
    for x, z, g in ((22.5, 5.5, 270), (12.5, 15.5, 270), (24.5, 15.5, 90), (37.5, 15.5, 90), (43.5, 18.5, 90)):
        e.ser('rodador', x, S + 1, z, g)
    for x, z in ((14.5, 9.5), (6.5, 9.5), (34.5, 11)):
        e.ser('zombi_irradiado', x, S + 1, z, 180)


def sala(e):
    """La sala de Argos: 26 por 26, con su balcón, cuatro columnas, tres válvulas y la consola que lo despierta."""
    x0, x1, z0, z1, T = 2, 29, 20, 47, 18
    e.caja(x0, F, z0, x1, T + 1, z1, lambda x, y, z: muro(x, y, z) if x in (x0, x1) or z in (z0, z1) or y >= T else 'air')
    cx, cz = 15.5, 33.5
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            d = math.hypot(x - cx, z - cz)
            e.pon(x, F, z, FRA if 6.6 < d < 7.6 else REJ if d <= 6.6 and (x + z) % 5 and d > 3 else OXI if d <= 6.6 else GRI if azar(x, z, 121) > 0.8 else HOR)
            if d <= 6.6:
                e.pon(x, F - 1, z, 'magma_block' if azar(x, z, 122) > 0.5 else COR if azar(x, z, 123) > 0.6 else 'smooth_basalt'); e.pon(x, F - 2, z, HOR)
    # la banda de peligro, las vigas del techo y las bombillas
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                e.pon(x, F + 3, z, FRA); e.pon(x, F + 12, z, OXI)
            elif x in (8, 9, 22, 23) or z in (26, 27, 40, 41):
                e.pon(x, T - 1, z, OXI if (x + z) % 7 else HOR)
    for x in (5, 12, 19, 26):
        for z in (23, 30, 37, 44):
            e.bombilla(x, T, z, 0.12)
            if e.es(x, T - 1, z) == 'minecraft:air' and azar(x, z, 124) > 0.5:
                e.pon(x, T - 1, z, 'chain', axis='y', waterlogged=False); e.pon(x, T - 2, z, 'chain', axis='y', waterlogged=False); e.pon(x, T - 3, z, 'lantern', hanging=True, waterlogged=False)
    # las columnas, para cubrirse
    for px in (7, 22):
        for pz in (26, 39):
            e.caja(px, F + 1, pz, px + 2, T - 1, pz + 2, lambda x, y, z: FRA if y in (F + 1, F + 2) else GRI if azar(x, y, z, 125) > 0.6 else HOR)
            e.alarma(px + 1, F + 8, pz - 1, 'north'); e.alarma(px + 1, F + 8, pz + 3, 'south')
    # penumbra, pero que se vea venir a Argos: luz invisible repartida por el aire
    for x in (5, 11, 16, 20, 26):
        for z in (24, 30, 34, 38, 44):
            for y, luz in ((F + 5, 9), (F + 10, 8)):
                if e.es(x, y, z) == 'minecraft:air':
                    e.pon(x, y, z, 'light', level=luz, waterlogged=False)
    # el balcón con sus dos escaleras
    for x in range(12, 20):
        for z in (21, 22, 23):
            e.pon(x, S, z, REJ if z == 22 else OXI)
        e.pon(x, S + 1, 23, 'iron_bars'); e.pon(x, S - 1, 23, FRA)
    for x in (12, 19):
        e.caja(x, F + 1, 23, x, S - 2, 23, HOR)
    for i in range(8):
        for z in (21, 22, 23):
            for x, c in ((11 - i, 'east'), (20 + i, 'west')):
                e.escalera(x, S - i, z, c); e.caja(x, F + 1, z, x, S - i - 1, z, muro)
    # la puerta roja, doble
    for x in (15, 16):
        for z in (17, 18, 19, 20):
            e.pon(x, S, z, BAL)
            for y in (1, 2):
                e.pon(x, S + y, z, 'air')
        for z in (17, 20):
            e.pon(x, S + 3, z, FRA)
    e.puerta('roja', 15, S + 1, 18, 'south', 'right'); e.puerta('roja', 16, S + 1, 18, 'south', 'left')
    for x in (14, 17):
        for y in (1, 2, 3):
            e.pon(x, S + y, 17, FRA)
    e.cartel(17, S + 2, 16, 'north', 'SALA DE ARGOS', 'Tarjeta roja', '', 'No encender', color='red'); e.alarma(14, S + 3, 16, 'north', True)
    # las válvulas con sus tubos, y las alarmas alrededor
    for x, z, c in ((3, 33, 'east'), (28, 34, 'west'), (16, 46, 'north')):
        e.pon(x, F + 2, z, v('valvula_refrigerante'), facing=c, enabled=True)
        e.pon(x, F + 1, z, 'polished_basalt', axis='y'); e.caja(x, F + 3, z, x, T - 1, z, 'polished_basalt', axis='y')
        for q in (-2, 2):
            ax, az = (x, z + q) if c != 'north' else (x + q, z)
            e.alarma(ax, F + 5, az, c)
    # la consola, delante de él, sobre su tarima
    e.caja(13, F, 25, 18, F, 27, OXI)
    e.pon(16, F + 1, 26, v('consola_central'), {'id': v('consola_central')}, facing='north')
    for x in (14, 15, 17, 18):
        e.pon(x, F + 1, 26, v('panel_control'), facing='north')
    # las esquinas: corio, bidones y el botín bajo el balcón
    for px, pz in ((3, 46), (28, 46), (3, 44), (28, 43)):
        for ax in range(-2, 3):
            for az in range(-2, 3):
                x, z = px + ax, pz + az
                if x0 < x < x1 and z0 < z < z1 and azar(x, z, 131) > 0.35 and (e.es(x, F + 1, z) or '').endswith('air'):
                    e.pon(x, F, z, COR)
                    if azar(x, z, 132) > 0.75:
                        e.pon(x, F + 1, z, BID if azar(x, z, 133) > 0.5 else COR)
    for x in (13, 18):
        e.barril(x, F + 1, 21, 'central_argos', 'south')
    e.bombilla(15, S - 1, 22, 0); e.bombilla(16, S - 1, 22, 0)
    e.ser('argos', 16.0, F + 1, 34.0, 180)


def central():
    e = Central('central_nuclear', ANCHO, ALTO, LARGO)
    superficie(e); torre(e); reactor(e); control(e); sotano(e); sala(e)
    e.conectar()
    # el agua y la lava llevan su nivel
    for k, (n, p, d) in list(e.b.items()):
        if n == 'minecraft:water':
            e.b[k] = (n, {'level': '0'}, d)
    e.guardar()
    return e


def dibujar(e, salida):
    """Una vista en 3D por fuera, otra cortada, y los pisos desde arriba."""
    from PIL import Image, ImageDraw
    tex = os.path.join(marte.DATA, '..', 'assets', 'voltaje', 'textures', 'block'); media = {}
    FIJOS = {'air': None, 'gravel': (128, 122, 120), 'coarse_dirt': (110, 80, 55), 'dirt': (120, 85, 60), 'moss_block': (90, 110, 45), 'andesite': (136, 136, 137), 'gray_concrete': (55, 58, 62), 'yellow_concrete': (240, 175, 20), 'water': (50, 80, 200), 'iron_bars': (150, 155, 150),
             'glass_pane': (190, 220, 225), 'polished_basalt': (90, 90, 95), 'barrel': (170, 120, 60), 'spawner': (30, 50, 70), 'waxed_exposed_copper_bulb': (255, 220, 120), 'chain': (60, 65, 80), 'lantern': (255, 200, 90), 'stone_brick_stairs': (120, 120, 120), 'lime_stained_glass': (120, 230, 40), 'magma_block': (190, 80, 20)}
    OTROS = {'puerta_tarjeta_amarilla': (255, 210, 0), 'puerta_tarjeta_roja': (255, 40, 40), 'barrera_laser': (255, 0, 90), 'luz_emergencia': (255, 60, 60), 'consola_central': (0, 255, 90), 'valvula_refrigerante': (0, 160, 255), 'bidon_residuos': (220, 190, 20)}
    def color(n):
        s, q = n.split(':')
        if s == 'minecraft':
            return FIJOS.get(q, (150, 110, 150))
        if q in OTROS:
            return OTROS[q]
        if q not in media:
            media[q] = Image.open(os.path.join(tex, q + '.png')).convert('RGB').crop((0, 0, 16, 16)).resize((1, 1), 4).getpixel((0, 0))
        return media[q]
    im = Image.new('RGB', (2000, 2350), (150, 185, 225)); dr = ImageDraw.Draw(im); L = 9
    def iso(ox, oy, vale):
        for (x, y, z) in sorted(e.b, key=lambda k: (k[0] + k[2] + k[1], k[1])):     # desde el noreste... mirando a (+x, +z)
            c = color(e.b[(x, y, z)][0])
            if c is None or not vale(x, y, z):
                continue
            px, py = ox + (x - z) * L, oy + (x + z) * L // 2 - y * L
            dr.polygon([(px, py - L), (px + L, py - L // 2), (px, py), (px - L, py - L // 2)], fill=tuple(min(255, int(q * 1.12)) for q in c))
            dr.polygon([(px - L, py - L // 2), (px, py), (px, py + L), (px - L, py + L // 2)], fill=tuple(int(q * 0.8) for q in c)); dr.polygon([(px + L, py - L // 2), (px, py), (px, py + L), (px + L, py + L // 2)], fill=tuple(int(q * 0.62) for q in c))
    iso(490, 640, lambda x, y, z: y >= G)
    iso(1490, 640, lambda x, y, z: not (y > S + 4 and z > 2) and not (z > 19 and y > S + 4) and not (x > 16 and z > 34))
    def plano(ox, oy, y, c=13):
        for x in range(ANCHO):
            for z in range(LARGO):
                for yy in (y, y - 1):
                    n = e.es(x, yy, z); q = color(n) if n else None
                    if q:
                        q = q if yy == y else tuple(int(a * 0.55) for a in q); dr.rectangle([ox + x * c, oy + z * c, ox + x * c + c - 2, oy + z * c + c - 2], fill=q); break
        for s in e.seres:
            x, yy, z = (a[1] for a in s['pos'][2])
            if abs(yy - y) < 1:
                dr.ellipse([ox + x * c - 6, oy + z * c - 6, ox + x * c + 6, oy + z * c + 6], fill=(255, 0, 255))
    plano(10, 1010, G + 1); plano(650, 1010, S + 1); plano(1290, 1010, F + 1); plano(10, 1680, S + 2); plano(650, 1680, G + 2); plano(1290, 1680, F + 2)
    im.save(salida)


if __name__ == '__main__':
    c = central()
    if len(sys.argv) > 1:
        dibujar(c, sys.argv[1])

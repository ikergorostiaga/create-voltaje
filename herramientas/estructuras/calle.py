"""La clínica clandestina y las guaridas de las dos bandas (Voltaje: Cromo 0.3.0): escribe las estructuras (.nbt). Lo que las pone en el mundo está
en datos_cromo.py.    python3 herramientas/estructuras/calle.py [carpeta para los dibujos]
En los tres sitios el sur (+z) es la calle.
"""
import os
import sys

import marte
from marte import Estructura, azar

marte.MOD = 'voltaje_cromo'
marte.DATA = os.path.abspath(os.path.join(marte.AQUI, '..', '..', 'cromo', 'src', 'main', 'resources', 'data'))
v = lambda n: 'voltaje:' + n
NEON = {'C': 'neon_cian', 'M': 'neon_magenta', 'Y': 'neon_amarillo', 'R': 'neon_rojo', 'O': 'neon_naranja', 'W': 'neon_blanco', 'V': 'neon_verde', 'P': 'neon_rosa', 'A': 'neon_azul'}

LISO = {'C': 'cyan_concrete', 'M': 'magenta_concrete', 'Y': 'yellow_concrete', 'O': 'orange_concrete'}


class Calle(Estructura):
    def caja(self, x0, y0, z0, x1, y1, z1, f, *a, **k):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    n = f(x, y, z) if callable(f) else f
                    if n:
                        self.pon(x, y, z, n, *a, **k)

    def neon(self, x, y, z, color, eje='x'):
        """Pinchado en la red: alumbra siempre."""
        self.pon(x, y, z, v(NEON[color]), {'id': v('neon'), 'Pinchado': ('byte', 1)}, axis=eje, encendido=True)

    def raya(self, x0, y0, z0, x1, y1, z1, color):
        eje = 'x' if x1 > x0 else 'y' if y1 > y0 else 'z'
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.neon(x, y, z, color, eje)

    def cartel(self, x0, y1, z, filas, vertical='', fondo=True):
        """Un letrero mirando al sur. La primera fila, arriba. Los colores de «vertical» van de pie."""
        for j, f in enumerate(filas):
            for i, c in enumerate(f):
                if c != '.':
                    # detrás, la pared del mismo color, para que de lejos se lea el dibujo
                    if fondo and c.upper() in LISO:
                        self.pon(x0 + i, y1 - j, z - 1, LISO[c.upper()])
                    self.neon(x0 + i, y1 - j, z, c.upper(), 'y' if c.islower() or c in vertical else 'x')

    def puerta(self, x, y, z, cara, tipo='iron_door', bisagra='left'):
        for i, m in enumerate(('lower', 'upper')):
            self.pon(x, y + i, z, tipo, facing=cara, half=m, hinge=bisagra, open=False, powered=False)

    def farol(self, x, y, z, color, alto=4):
        for i in range(alto):
            self.pon(x, y + i, z, v('celosia_acero') if i else 'polished_blackstone_bricks')
        self.neon(x, y + alto, z, color, 'y')

    def pandillero(self, x, y, z, banda, clase, giro=0.0):
        self.ser('pandillero', x, y, z, giro, Banda=('int', banda), Clase=('int', clase))

    def moto(self, x, y, z, color, giro):
        self.ser('moto_neon', x, y, z, giro, Energia=('int', 60000 + 1000 * int(100 * azar(int(x), int(z), 7))), Color=('int', color), Aparcada=('byte', 1))


AIRE = 'air'


# ====================================================================== la clínica: un puesto de fideos con un quirófano debajo
def clinica():
    G = 8
    e = Calle('clinica', 17, 22, 20)
    e.caja(0, G + 1, 0, 16, 21, 19, AIRE)
    # el suelo de la calle y los cimientos
    e.caja(0, G - 3, 0, 16, G - 1, 19, 'cobbled_deepslate')
    e.caja(0, G, 0, 16, G, 19, lambda x, y, z: 'gray_concrete' if azar(x, z, 3) > 0.25 else 'cyan_terracotta' if azar(x, z, 4) > 0.5 else 'polished_andesite')
    # ---------------------------------------------------------------- el sótano: la caja, el suelo y el techo
    e.caja(1, 0, 1, 15, 7, 15, lambda x, y, z: 'deepslate_bricks' if azar(x, y, z) > 0.2 else 'cracked_deepslate_bricks')
    e.caja(2, 2, 2, 14, 6, 14, AIRE)
    e.caja(2, 1, 2, 14, 1, 14, lambda x, y, z: v('baldosa_central') if azar(x, z, 9) > 0.18 else v('baldosa_central_rota'))
    # la escalera baja de este a oeste, entre dos muros
    e.caja(5, 2, 5, 14, 6, 5, 'deepslate_tiles'); e.caja(5, 2, 8, 14, 6, 8, 'deepslate_tiles'); e.caja(12, 2, 6, 14, 7, 7, 'deepslate_tiles')
    for i in range(7):
        x, y = 5 + i, 2 + i
        for z in (6, 7):
            for yy in range(2, y):
                e.pon(x, yy, z, 'deepslate_tiles')
            e.pon(x, y, z, 'deepslate_tile_stairs', facing='east', half='bottom', shape='straight', waterlogged=False)
            for yy in range(y + 1, 9):
                e.pon(x, yy, z, AIRE)
    e.raya(5, 6, 5, 11, 6, 5, 'M')
    # el recibidor de abajo, con la entrada al quirófano, y el almacén de detrás
    e.raya(5, 2, 9, 5, 5, 9, 'C'); e.raya(1, 4, 12, 1, 4, 13, 'C')
    for x, z in ((3, 3), (3, 12), (8, 10), (12, 10), (12, 13), (10, 3)):
        e.pon(x, 7, z, 'sea_lantern')
    e.caja(5, 2, 2, 5, 6, 4, 'deepslate_tiles'); e.pon(5, 2, 3, AIRE); e.pon(5, 3, 3, AIRE)
    for x in (7, 8, 9, 11, 12, 13):
        e.barril(x, 2, 2, 'clinica' if x in (8, 12) else None, 'south'); e.barril(x, 3, 2, 'clinica' if x == 13 else None, 'south')
    e.pon(14, 2, 4, v('bidon_residuos')); e.pon(14, 2, 3, v('bidon_residuos')); e.pon(14, 3, 4, v('bidon_residuos')); e.pon(6, 6, 3, 'chain', axis='y', waterlogged=False)
    e.pon(10, 2, 4, 'crafting_table'); e.pon(8, 2, 4, 'smithing_table')
    # el quirófano: dos sillones, el lavabo, la mesa del material y el tanque
    for x, luz in ((7, 200000), (11, 60000)):
        e.pon(x, 2, 12, 'voltaje_cromo:sillon_operaciones', {'id': 'voltaje_cromo:sillon_operaciones', 'Energia': ('int', luz)}, facing='south', parte='pies')
        e.pon(x, 2, 13, 'voltaje_cromo:sillon_operaciones', facing='south', parte='cabecera')
    e.raya(2, 6, 14, 14, 6, 14, 'C'); e.raya(6, 6, 9, 14, 6, 9, 'M')
    for x in (2, 14):
        e.raya(x, 2, 14, x, 5, 14, 'M')
    e.caja(13, 2, 9, 14, 2, 9, 'smooth_quartz'); e.pon(12, 2, 9, 'water_cauldron', level=3); e.pon(13, 3, 9, 'brewing_stand', has_bottle_0=True, has_bottle_1=True, has_bottle_2=False)
    e.pon(14, 3, 9, 'potted_warped_fungus'); e.barril(14, 2, 11, 'clinica', 'west'); e.barril(14, 3, 11, None, 'west'); e.pon(14, 2, 12, 'voltaje_cromo:bloque_cromo')
    for y in (2, 3, 4):
        for x, z in ((2, 10), (3, 10), (2, 11), (3, 11)):
            e.pon(x, y, z, 'light_blue_stained_glass' if (x, z) != (2, 10) else 'water')
        e.pon(2, y, 9, 'light_blue_stained_glass'); e.pon(3, y, 9, 'light_blue_stained_glass')
    e.pon(2, 2, 10, 'sea_lantern'); e.pon(2, 5, 10, 'iron_block'); e.pon(3, 5, 10, 'smooth_stone_slab', type='bottom', waterlogged=False); e.pon(2, 5, 11, 'smooth_stone_slab', type='bottom', waterlogged=False); e.pon(3, 5, 11, 'smooth_stone_slab', type='bottom', waterlogged=False)
    for x, z in ((8, 11), (6, 12), (10, 13), (12, 11)):
        e.pon(x, 2, z, 'redstone_wire', power=0, north='none', south='none', east='none', west='none')
    e.ser('cirujano', 9.5, 2, 11.5, 180.0)
    # ---------------------------------------------------------------- arriba: el puesto de fideos
    pared = lambda x, y, z: 'black_concrete' if y == G + 4 else 'polished_blackstone_bricks' if azar(x, y, z, 2) > 0.16 else 'cracked_polished_blackstone_bricks'
    for x in range(2, 15):
        for y in range(G + 1, G + 5):
            for z in (3, 9):
                e.pon(x, y, z, pared(x, y, z))
    for z in range(3, 14):
        for y in range(G + 1, G + 5):
            for x in (2, 14):
                e.pon(x, y, z, pared(x, y, z))
    e.caja(2, G + 5, 3, 14, G + 5, 13, 'smooth_stone_slab', type='bottom', waterlogged=False)
    e.caja(2, G + 5, 3, 14, G + 5, 3, 'black_concrete'); e.caja(2, G + 5, 13, 14, G + 5, 13, 'black_concrete')
    e.caja(3, G, 10, 13, G, 13, lambda x, y, z: 'polished_deepslate' if (x + z) % 2 else 'deepslate_tiles')
    e.caja(3, G, 4, 13, G, 8, lambda x, y, z: None if z in (6, 7) and x <= 11 else 'polished_deepslate')
    # la barra, con sitio para pasar por la derecha
    for x in range(3, 13):
        e.pon(x, G + 1, 13, 'polished_blackstone'); e.pon(x, G + 2, 13, 'crimson_slab', type='bottom', waterlogged=False)
    e.pon(3, G + 2, 13, 'lantern', hanging=False, waterlogged=False); e.pon(8, G + 3, 13, AIRE); e.pon(6, G + 2, 13, 'flower_pot'); e.pon(10, G + 2, 13, 'cake', bites=2)
    for x in (4, 6, 8, 10):
        e.pon(x, G + 1, 15, 'crimson_fence', north=False, south=False, east=False, west=False, waterlogged=False); e.pon(x, G + 2, 15, 'heavy_weighted_pressure_plate', power=0)
    # la cocina, y la puerta de hierro del fondo
    e.pon(3, G + 1, 10, 'smoker', facing='south', lit=True); e.pon(4, G + 1, 10, 'smoker', facing='south', lit=True); e.pon(5, G + 1, 10, 'water_cauldron', level=3); e.pon(3, G + 1, 11, 'barrel', facing='up', open=False)
    e.barril(3, G + 1, 12, 'fideos'); e.pon(4, G + 2, 10, 'heavy_weighted_pressure_plate', power=0); e.pon(5, G + 4, 10, 'lantern', hanging=True, waterlogged=False)
    e.puerta(11, G + 1, 9, 'south'); e.pon(10, G + 2, 10, 'polished_blackstone_button', face='wall', facing='south', powered=False); e.pon(12, G + 2, 8, 'polished_blackstone_button', face='wall', facing='north', powered=False)
    e.neon(11, G + 3, 10, 'R'); e.pandillero(9.5, G + 1, 11.5, 2, 2, 0.0)
    e.pon(7, G + 4, 12, 'lantern', hanging=True, waterlogged=False); e.pon(11, G + 4, 11, 'lantern', hanging=True, waterlogged=False)
    # el cuarto de detrás: cajas y la escalera
    e.barril(13, G + 1, 4, 'fideos'); e.pon(12, G + 1, 4, 'barrel', facing='up', open=False); e.pon(13, G + 2, 4, 'barrel', facing='west', open=False); e.pon(13, G + 4, 6, 'soul_lantern', hanging=True, waterlogged=False)
    e.pon(4, G + 4, 7, 'soul_lantern', hanging=True, waterlogged=False)
    e.caja(3, G + 1, 5, 11, G + 1, 5, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False); e.caja(3, G + 1, 8, 10, G + 1, 8, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
    e.caja(3, G, 6, 4, G, 7, 'deepslate_tiles')
    # el toldo, con farolillos
    for x in range(2, 15):
        e.pon(x, G + 4, 14, 'red_wool' if x % 2 else 'white_wool'); e.pon(x, G + 3, 15, 'red_carpet' if False else ('crimson_slab' if x % 2 else 'smooth_quartz_slab'), type='top', waterlogged=False)
    for x in (3, 7, 11):
        e.pon(x, G + 3, 14, 'lantern', hanging=True, waterlogged=False)
    # el letrero: un tazón de fideos humeando
    e.caja(2, G + 6, 12, 14, G + 13, 12, lambda x, y, z: 'black_concrete' if 2 < x < 14 else v('celosia_acero'))
    for x in (4, 12):
        e.caja(x, G + 6, 10, x, G + 9, 11, lambda x, y, z: v('celosia_acero') if y - (G + 6) == 2 * (z - 10) or z == 11 and y < G + 8 else None)
    e.cartel(3, G + 13, 13, ['...w...w...', '....w...w..', '...w...w...', 'YYYYYYYYYYY', '.MMMMMMMMM.', '..MMMMMMM..', '....MMM....'])
    e.raya(2, G + 5, 14, 14, G + 5, 14, 'C')
    # los lados: aparatos de aire, tuberías y una farola
    for z in (5, 8):
        e.pon(15, G + 3, z, v('rejilla_metal')); e.pon(1, G + 2, z + 1, v('rejilla_metal'))
    e.caja(15, G + 1, 11, 15, G + 6, 11, 'chain', axis='y', waterlogged=False)
    e.farol(0, G + 1, 18, 'M'); e.farol(16, G + 1, 18, 'C')
    e.pon(1, G + 1, 16, v('bidon_residuos')); e.pon(15, G + 1, 15, 'barrel', facing='up', open=False); e.moto(13.5, G + 1, 17.5, 9, 70.0)
    e.guardar()
    return e


# ====================================================================== los Neones: un club
def guarida_neon():
    G = 2
    e = Calle('guarida_neon', 27, 17, 27)
    e.caja(0, G + 1, 0, 26, 16, 26, AIRE)
    e.caja(0, 0, 0, 26, G - 1, 26, 'cobbled_deepslate')
    e.caja(0, G, 0, 26, G, 26, lambda x, y, z: 'black_concrete' if azar(x, z, 3) > 0.3 else 'gray_concrete')
    X0, X1, Z0, Z1, T = 2, 24, 2, 18, G + 8
    negro = lambda x, y, z: 'black_concrete' if azar(x, y, z) > 0.12 else 'polished_blackstone_bricks'
    e.caja(X0, G + 1, Z0, X1, T, Z1, negro); e.caja(X0 + 1, G + 1, Z0 + 1, X1 - 1, T - 1, Z1 - 1, AIRE)
    # la pista: cristal de colores con la luz debajo
    e.caja(X0 + 1, G, Z0 + 1, X1 - 1, G, Z1 - 1, 'polished_deepslate')
    for x in range(8, 19):
        for z in range(8, 15):
            e.pon(x, G - 1, z, 'sea_lantern'); e.pon(x, G, z, ('magenta_stained_glass', 'cyan_stained_glass', 'black_stained_glass', 'purple_stained_glass')[int(azar(x, z, 11) * 3.99)])
    # el escenario del jefe, con los altavoces
    e.caja(8, G + 1, 3, 18, G + 1, 6, 'polished_blackstone'); e.caja(8, G + 1, 7, 18, G + 1, 7, 'polished_blackstone_stairs', facing='north', half='bottom', shape='straight', waterlogged=False)
    for x in (8, 18):
        for y in (2, 3):
            e.pon(x, G + y, 4, v('altavoz'), {'id': v('altavoz')}, activa=False, facing='south')
    e.pon(13, G + 2, 5, v('equipo_sonido'), {'id': v('equipo_sonido')}, activa=False, facing='south'); e.caja(12, G + 2, 5, 12, G + 2, 5, 'quartz_block'); e.caja(14, G + 2, 5, 14, G + 2, 5, 'quartz_block')
    e.cartel(10, G + 7, 3, ['..C.C..', '.C.C...', 'CCCCC..', '..CCCCC', '...C.C.', '..C.C..'][:4])
    e.raya(8, G + 2, 3, 8, G + 6, 3, 'M'); e.raya(18, G + 2, 3, 18, G + 6, 3, 'M'); e.raya(8, G + 7, 3, 9, G + 7, 3, 'M'); e.raya(17, G + 7, 3, 18, G + 7, 3, 'M')
    # la barra, a la izquierda, y el reservado, a la derecha
    for z in range(6, 15):
        e.pon(6, G + 1, z, 'polished_blackstone'); e.pon(6, G + 2, z, 'smooth_quartz_slab', type='bottom', waterlogged=False)
        e.pon(3, G + 1, z, 'barrel', facing='east', open=False)
        if z % 2:
            e.pon(7, G + 1, z, 'warped_fence', north=False, south=False, east=False, west=False, waterlogged=False); e.pon(7, G + 2, z, 'light_weighted_pressure_plate', power=0)
        e.pon(3, G + 3, z, 'dark_oak_slab', type='bottom', waterlogged=False)
        e.pon(3, G + 4, z, ('brewing_stand' if z % 3 == 0 else 'potted_crimson_fungus' if z % 3 == 1 else 'candle'), **({'has_bottle_0': True, 'has_bottle_1': True, 'has_bottle_2': True} if z % 3 == 0 else {} if z % 3 == 1 else {'candles': 3, 'lit': True, 'waterlogged': False}))
    e.barril(3, G + 1, 8, 'guarida', 'east'); e.barril(3, G + 1, 12, 'guarida', 'east')
    e.raya(3, G + 6, 5, 3, G + 6, 15, 'M'); e.raya(23, G + 6, 5, 23, G + 6, 15, 'C')
    for z in (6, 10, 14):
        e.caja(22, G + 1, z, 23, G + 1, z, 'purple_wool'); e.caja(23, G + 2, z, 23, G + 2, z, 'purple_wool'); e.caja(20, G + 1, z, 20, G + 1, z, 'warped_fence', north=False, south=False, east=False, west=False, waterlogged=False)
        e.pon(20, G + 2, z, 'polished_blackstone_slab', type='bottom', waterlogged=False); e.pon(20, G + 3, z, 'candle', candles=2, lit=True, waterlogged=False)
        if z < 14:
            e.caja(21, G + 1, z + 2, 23, G + 3, z + 2, 'tinted_glass')
    # la pasarela de arriba: desde ahí disparan
    e.caja(3, G + 5, 16, 23, G + 5, 17, v('rejilla_metal')); e.caja(3, G + 6, 15, 23, G + 6, 15, 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
    e.caja(3, G + 5, 15, 23, G + 5, 15, v('rejilla_metal'))
    for y in range(G + 1, G + 6):
        e.pon(22, y, 17, 'ladder', facing='north', waterlogged=False)
    # las luces del techo
    for x in range(5, 23, 4):
        e.raya(x, T - 1, 4, x, T - 1, 14, 'M' if (x // 4) % 2 else 'C')
    # detrás del escenario, lo bueno
    e.caja(20, G + 1, 3, 20, G + 4, 5, 'tinted_glass'); e.caja(21, G + 1, 5, 23, G + 4, 5, 'polished_blackstone_bricks'); e.puerta(22, G + 1, 5, 'north'); e.pon(21, G + 2, 6, AIRE)
    e.pon(21, G + 2, 4, 'polished_blackstone_button', face='wall', facing='north', powered=False)
    e.barril(23, G + 1, 3, 'guarida_jefe', 'west'); e.barril(23, G + 2, 3, 'guarida', 'west'); e.pon(21, G + 1, 3, 'voltaje_cromo:bloque_cromo'); e.pon(22, G + 4, 4, 'soul_lantern', hanging=True, waterlogged=False)
    e.pon(23, G + 2, 6, 'polished_blackstone_button', face='wall', facing='south', powered=False)
    # la fachada: la puerta, las rayas y el rayo
    e.caja(11, G + 1, Z1, 15, G + 4, Z1, AIRE)
    e.raya(10, G + 1, Z1 + 1, 10, G + 5, Z1 + 1, 'C'); e.raya(16, G + 1, Z1 + 1, 16, G + 5, Z1 + 1, 'C'); e.raya(11, G + 5, Z1 + 1, 15, G + 5, Z1 + 1, 'C')
    for y, c in ((G + 2, 'M'), (G + 7, 'C')):
        e.raya(2, y, Z1 + 1, 8, y, Z1 + 1, c); e.raya(18, y, Z1 + 1, 24, y, Z1 + 1, c)
    for z in (2, 18):
        for x in (1, 25):
            e.raya(x, G + 1, z, x, T, z, 'M')
    e.caja(8, T, Z1, 18, T + 6, Z1, 'black_concrete')
    e.cartel(9, T + 6, Z1 + 1, ['.....MMM.', '....MMM..', '..CCCCCC.', '....MMM..', '...MMM...', '..MM.....'])
    # la calle: farolas y las motos
    for x, c in ((1, 'M'), (25, 'C')):
        e.farol(x, G + 1, 25, c)
    e.moto(5.5, G + 1, 22.5, 9, 150.0); e.moto(8.5, G + 1, 22.5, 2, 150.0); e.moto(19.5, G + 1, 23.5, 3, 200.0)
    e.barril(23, G + 1, 21, 'guarida'); e.pon(22, G + 1, 21, 'barrel', facing='up', open=False); e.pon(3, G + 1, 20, v('bidon_residuos'))
    # la banda
    for x, y, z, clase, giro in ((12.5, G + 1, 10.5, 0, 0), (15.5, G + 1, 12.5, 2, 90), (5.5, G + 1, 10.5, 0, -90), (18.5, G + 1, 8.5, 2, 90), (6.5, G + 6, 16.5, 1, 180), (19.5, G + 6, 16.5, 1, 180), (9.5, G + 1, 20.5, 1, 0), (17.5, G + 1, 21.5, 0, 0)):
        e.pandillero(x, y, z, 0, clase, float(giro))
    e.ser('jefe_banda', 13.5, G + 2, 6.5, 0.0, Banda=('int', 0), Clase=('int', 2))
    e.guardar()
    return e


# ====================================================================== los Oxidados: un desguace
def guarida_oxido():
    G = 2
    e = Calle('guarida_oxido', 29, 20, 29)
    CH, RE, CE, BI = v('plancha_oxidada'), v('rejilla_metal'), v('celosia_acero'), v('bidon_residuos')
    e.caja(0, G + 1, 0, 28, 19, 28, AIRE)
    e.caja(0, 0, 0, 28, G - 1, 28, 'coarse_dirt')
    e.caja(0, G, 0, 28, G, 28, lambda x, y, z: ('coarse_dirt', 'gravel', 'coarse_dirt', CH, 'brown_concrete_powder')[int(azar(x, z, 5) * 4.99)])
    # la valla, hecha de lo que había
    for x in range(29):
        for z in range(29):
            if x in (1, 27) and 1 <= z <= 26 or z in (1, 26) and 1 <= x <= 27:
                k, alto = azar(x // 3, z // 3, 17), 3 + int(azar(x // 2, z // 2, 19) * 2.6)
                if z == 26 and 11 <= x <= 17:
                    continue
                for y in range(alto):
                    if k > 0.82:
                        e.pon(x, G + 1 + y, z, 'iron_bars', north=x in (1, 27), south=x in (1, 27), east=z in (1, 26), west=z in (1, 26), waterlogged=False)
                    else:
                        e.pon(x, G + 1 + y, z, CH if k > 0.4 else 'exposed_cut_copper' if k > 0.25 else 'waxed_weathered_copper' if k > 0.12 else 'brown_concrete')
    # la entrada: dos torres, el cartel de la calavera y el portón abierto
    for x in (10, 18):
        e.caja(x - 1, G + 1, 25, x, G + 9, 26, lambda a, y, z: CE if (a + z) % 2 else CH)
        e.raya(x - 1 if x == 10 else x, G + 1, 27, x - 1 if x == 10 else x, G + 8, 27, 'O')
    e.caja(9, G + 6, 26, 18, G + 13, 26, CH)
    e.cartel(10, G + 13, 27, ['.OOOOOO.', 'OOOOOOOO', 'O..OO..O', 'O..OO..O', '.OOOOOO.', '..O.OO..', '..OO.O..'])
    # los contenedores, apilados
    def contenedor(x, y, z, largo, eje, bloque, abierto=True, botin=None):
        a, b = (largo, 4) if eje == 'x' else (4, largo)
        e.caja(x, y, z, x + a - 1, y + 3, z + b - 1, bloque); e.caja(x + 1, y + 1, z + 1, x + a - 2, y + 2, z + b - 2, AIRE)
        for i in range(0, largo, 2):
            for y2 in (y + 3,):
                e.pon(x + (i if eje == 'x' else 1), y2, z + (1 if eje == 'x' else i), CH)
        if abierto:
            if eje == 'x':
                e.caja(x, y + 1, z + 1, x, y + 2, z + 2, AIRE)
            else:
                e.caja(x + 1, y + 1, z + b - 1, x + 2, y + 2, z + b - 1, AIRE)
        if botin:
            if eje == 'x':
                e.barril(x + a - 2, y + 1, z + 1, botin, 'west'); e.pon(x + a - 2, y + 2, z + 2, 'lantern', hanging=True, waterlogged=False)
            else:
                e.barril(x + 1, y + 1, z + 1, botin, 'south'); e.pon(x + 2, y + 2, z + 1, 'lantern', hanging=True, waterlogged=False)
    contenedor(3, G, 12, 9, 'z', 'orange_terracotta', botin='guarida'); contenedor(3, G + 4, 11, 8, 'z', 'cyan_terracotta', botin='guarida'); contenedor(3, G, 4, 7, 'z', 'green_terracotta')
    contenedor(22, G, 14, 9, 'z', 'red_terracotta', botin='guarida'); contenedor(22, G, 4, 8, 'z', 'yellow_terracotta'); contenedor(22, G + 4, 5, 8, 'z', 'orange_terracotta', botin='guarida')
    # para subir al contenedor de arriba
    for i in range(4):
        e.pon(7, G + 1 + i, 13, 'ladder', facing='east', waterlogged=False); e.pon(21, G + 1 + i, 9, 'ladder', facing='west', waterlogged=False)
    # montones de chatarra
    for cx, cz, r in ((9, 21, 3), (20, 24, 2), (10, 7, 2), (18, 8, 3)):
        for x in range(cx - r, cx + r + 1):
            for z in range(cz - r, cz + r + 1):
                alto = int(r + 0.6 - ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5 + azar(x, z, 23) * 1.3)
                for y in range(max(0, alto)):
                    if e.es(x, G + 1 + y, z) == 'minecraft:air':
                        e.pon(x, G + 1 + y, z, (CH, 'exposed_cut_copper', 'cobbled_deepslate', CH, RE, 'weathered_cut_copper')[int(azar(x, y, z, 29) * 5.99)])
    # los bidones ardiendo
    for x, z in ((12, 19), (16, 14), (8, 25), (19, 19)):
        e.pon(x, G + 1, z, BI); e.pon(x, G + 2, z, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    # la grúa: la torre, la pluma y el gancho con un coche hecho un cubo
    e.caja(13, G + 1, 4, 14, G + 14, 5, lambda x, y, z: CE); e.caja(12, G + 12, 3, 15, G + 12, 6, RE); e.caja(13, G + 15, 4, 14, G + 15, 20, lambda x, y, z: CE if x == 13 or z % 3 == 0 else None)
    for y in range(G + 8, G + 15):
        e.pon(13, y, 18, 'chain', axis='y', waterlogged=False)
    e.caja(12, G + 6, 17, 14, G + 7, 19, lambda x, y, z: (CH, 'iron_block', 'red_concrete')[int(azar(x, y, z, 31) * 2.99)])
    e.raya(13, G + 16, 4, 13, G + 16, 20, 'Y')
    # el trono
    e.caja(11, G + 1, 7, 16, G + 1, 11, CH); e.caja(12, G + 2, 7, 15, G + 2, 9, CH); e.caja(12, G + 1, 12, 15, G + 1, 12, 'exposed_cut_copper_stairs', facing='north', half='bottom', shape='straight', waterlogged=False)
    e.caja(13, G + 3, 7, 14, G + 6, 7, CH); e.pon(12, G + 3, 7, 'iron_bars', north=False, south=False, east=True, west=False, waterlogged=False); e.pon(15, G + 3, 7, 'iron_bars', north=False, south=False, east=False, west=True, waterlogged=False)
    e.pon(13, G + 3, 8, 'exposed_cut_copper_stairs', facing='north', half='bottom', shape='straight', waterlogged=False); e.pon(14, G + 3, 8, 'exposed_cut_copper_stairs', facing='north', half='bottom', shape='straight', waterlogged=False)
    e.raya(12, G + 4, 7, 12, G + 6, 7, 'O'); e.raya(15, G + 4, 7, 15, G + 6, 7, 'O'); e.neon(13, G + 7, 7, 'Y'); e.neon(14, G + 7, 7, 'Y')
    e.barril(11, G + 2, 8, 'guarida_jefe', 'south'); e.barril(16, G + 2, 8, 'guarida', 'south'); e.pon(11, G + 2, 10, 'voltaje_cromo:bloque_cromo')
    # las motos y la banda
    e.moto(12.5, G + 1, 23.5, 1, 20.0); e.moto(16.5, G + 1, 22.5, 14, -30.0)
    for x, y, z, clase, giro in ((12.5, G + 1, 16.5, 0, 0), (17.5, G + 1, 16.5, 2, 45), (9.5, G + 1, 13.5, 0, -90), (19.5, G + 1, 12.5, 2, 90), (5.5, G + 8, 15.5, 1, -90), (23.5, G + 8, 9.5, 1, 90), (10.5, G + 1, 24.5, 1, 0), (17.5, G + 1, 24.5, 0, 0)):
        e.pandillero(x, y, z, 1, clase, float(giro))
    e.ser('jefe_banda', 14, G + 2, 10.5, 0.0, Banda=('int', 1), Clase=('int', 2))
    e.guardar()
    return e


if __name__ == '__main__':
    for f in (clinica, guarida_neon, guarida_oxido):
        q = f()
        for (x, y, z), (n, p, d) in q.b.items():
            for s in q.seres:
                a, b, c = (int(k[1]) for k in s['pos'][2])
                assert (x, z) != (a, c) or y not in (b, b + 1) or n in ('minecraft:air', 'minecraft:redstone_wire'), (q.nombre, 'un bicho dentro de un bloque', s['nbt']['id'], x, y, z, n)

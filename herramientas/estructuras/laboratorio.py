"""El laboratorio X-13 (Voltaje: Infección): arriba, un puesto de cuarentena abandonado; abajo, el laboratorio, con un corazón dormido en su
tanque. Escribe la estructura (.nbt); lo que la pone en el mundo está en datos_laboratorio.py.   python3 herramientas/estructuras/laboratorio.py [dibujo.png]
"""
import json
import os
import sys

import marte
from marte import NADA, Estructura, azar

marte.MOD = 'voltaje_infeccion'
marte.DATA = os.path.abspath(os.path.join(marte.AQUI, '..', '..', 'infeccion', 'src', 'main', 'resources', 'data'))
mio = lambda n: 'voltaje_infeccion:' + n
PARED, SUELO, LUZ, CRISTAL = (mio(n) for n in ('pared_laboratorio', 'suelo_laboratorio', 'luz_laboratorio', 'cristal_contencion'))
ANCHO, ALTO, LARGO = 41, 27, 31
G, F = 18, 3            # el suelo de fuera y el del laboratorio
UNE = ('iron_bars', 'glass_pane')

ENTRADA = [
    'AVISO\n\nZona de cuarentena. Prohibido el paso.\n\nSi tose, no entre.\nSi ha entrado, no salga.',
    'Turno de noche.\n\nHan dejado de contestar los de abajo. El teniente dice que esperemos. Se oye algo por la ventilación, como un corazón.',
    'No es el viento.\n\nMe voy. Dejo las máscaras en el barril por si viene alguien. Dios nos pille respirando poco.',
]
DOCTORA = [
    'Cuaderno de la Dra. Vela\n\nDía 1. El tejido del pozo sigue vivo. No tiene edad: crece, se para, y vuelve a crecer.',
    'Día 9. Son cuatro cepas a la vez: la humana, la animal, la que trepa y la de las esporas. Con el microscopio se pueden aislar, si una tiene buen pulso.',
    'Día 16. Con las cuatro he escrito la fórmula. Los anticuerpos salen de la centrifugadora, y el biorreactor hace el resto.',
    'Día 20. ¡Funciona! Marcos llevaba dos días gritando y hoy me ha pedido un café.',
    'Día 23. La cura no mata al corazón. Hace falta una mucho más fuerte, y para eso necesito tejido de uno de los grandes.',
    'Día 24. Marcos tiene fiebre otra vez. No, no es Marcos. Soy yo.',
]
PROTOCOLO = [
    'PROTOCOLO DE CONTENCIÓN\n\n1. El espécimen X-13 duerme mientras su tanque esté cerrado.\n\n2. NO pulse el botón rojo.',
    '3. En serio.\n\n4. Si el espécimen despierta, se come el edificio y luego sale a la superficie. No toca lo que construye la gente, pero sí la hierba, la tierra y los árboles.',
    '5. Un corazón joven muere con una dosis de cura concentrada. Uno crecido se defiende. El primero que lo intentó sigue dentro. Lo llamamos el Paciente Cero.',
]


def libro(titulo, autor, textos):
    paginas = ('list', 10, [{'raw': json.dumps(p, ensure_ascii=False)} for p in textos])
    return {'id': 'minecraft:lectern', 'Page': ('int', 0), 'Book': {'id': 'minecraft:written_book', 'count': ('int', 1), 'components': {'minecraft:written_book_content': {'title': {'raw': titulo}, 'author': autor, 'pages': paginas}}}}


class Laboratorio(Estructura):
    def caja(self, x0, y0, z0, x1, y1, z1, f, *a, **k):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    n = f(x, y, z) if callable(f) else f
                    if n:
                        self.pon(x, y, z, n, *a, **k)

    def sala(self, x0, z0, x1, z1, alto):
        """Una habitación: el suelo en F, las paredes y el techo."""
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                borde = x in (x0, x1) or z in (z0, z1); self.pon(x, F, z, PARED if borde else SUELO); self.pon(x, F + alto + 1, z, PARED)
                for y in range(F + 1, F + alto + 1):
                    self.pon(x, y, z, PARED if borde else 'air')

    def maquina(self, x, y, z, n, cara):
        self.pon(x, y, z, mio(n), {'id': mio(n)}, facing=cara, activa=False)

    def luz(self, x, y, z):
        self.pon(x, y, z, LUZ, None, alarma=False)

    def pared(self, x, y, z, n, cara):
        self.pon(x, y, z, mio(n), None, facing=cara)

    def atril(self, x, y, z, cara, datos):
        self.pon(x, y, z, 'lectern', datos, facing=cara, has_book=True, powered=False)

    def mesa(self, x, y, z):
        self.pon(x, y, z, 'smooth_quartz_slab', None, type='top', waterlogged=False)

    def escalon(self, x, y, z, cara, mitad='bottom'):
        self.pon(x, y, z, 'smooth_quartz_stairs', None, facing=cara, half=mitad, shape='straight', waterlogged=False)

    def conectar(self):
        """Une los barrotes y los cristales finos con lo que tienen al lado."""
        for (x, y, z), (n, p, d) in list(self.b.items()):
            n = n.split(':')[1]
            if n in UNE:
                q = {'waterlogged': 'false'}
                for c, dx, dz in (('north', 0, -1), ('south', 0, 1), ('west', -1, 0), ('east', 1, 0)):
                    o = self.es(x + dx, y, z + dz) or 'a:air'; q[c] = str(o.split(':')[1] in UNE or o in (PARED, LUZ, CRISTAL, 'minecraft:iron_block')).lower()
                self.b[(x, y, z)] = ('minecraft:' + n, q, d)


def fuera(e):
    """El puesto de cuarentena: la caseta de la bajada, la valla, las tiendas y los carteles."""
    pon, caja = e.pon, e.caja
    tierra = lambda x, y, z: 'gravel' if azar(x, z, 11) > 0.7 else 'coarse_dirt' if azar(x, z, 12) > 0.4 else 'grass_block'
    caja(15, G + 1, 6, 33, G + 7, 26, 'air'); caja(15, G - 3, 6, 33, G - 1, 26, 'dirt')
    for x in range(15, 34):
        for z in range(6, 27):
            b = tierra(x, 0, z); pon(x, G, z, b, None, **({'snowy': False} if b == 'grass_block' else {}))
    # la valla, con huecos
    for i in range(21):
        for x, z in {(15 + i, 6), (15 + i, 26), (15, 6 + i), (33, 6 + i)}:
            if x > 33 or z == 26 and 21 <= x <= 27:
                continue
            if i % 6 == 0:
                caja(x, G + 1, z, x, G + 3, z, 'iron_block' if i % 12 == 0 else 'light_gray_concrete')
            elif azar(x // 2, z // 2, 21) > 0.22:
                for y in (1, 2):
                    pon(x, G + y, z, 'iron_bars')
    # la caseta: paredes de laboratorio alrededor del hueco de la escalera
    caja(20, G, 11, 28, G, 19, PARED); caja(20, G + 1, 11, 28, G + 4, 19, lambda x, y, z: PARED if x in (20, 28) or z in (11, 19) else 'air'); caja(20, G + 5, 11, 28, G + 5, 19, PARED)
    for x in (20, 28):
        for z in (11, 19):
            caja(x, G + 1, z, x, G + 5, z, 'iron_block')
    for x, z in ((20, 14), (20, 16), (28, 14), (28, 16), (22, 11), (26, 11)):
        pon(x, G + 3, z, CRISTAL)
    for x, z in ((22, 13), (26, 13), (22, 17), (26, 17)):
        e.luz(x, G + 5, z)
    for i, h in enumerate(('lower', 'upper')):
        pon(24, G + 1 + i, 19, 'iron_door', None, facing='north', half=h, hinge='left', open=azar(1, 1, 1) > 2, powered=False)
    pon(25, G + 2, 20, 'stone_button', None, face='wall', facing='south', powered=False); pon(25, G + 2, 18, 'stone_button', None, face='wall', facing='north', powered=False)
    e.pared(22, G + 3, 20, 'cartel_biologico', 'south'); e.pared(26, G + 3, 20, 'cartel_biologico', 'south'); e.pared(24, G + 4, 20, 'cartel_biologico', 'south'); e.pared(19, G + 3, 15, 'cartel_biologico', 'west'); e.pared(29, G + 3, 15, 'cartel_biologico', 'east')
    caja(21, G + 6, 12, 23, G + 6, 14, 'iron_block'); pon(22, G + 7, 13, 'iron_bars')     # el aire acondicionado del tejado
    # dos tiendas de campaña y su mesa
    for x0, z0, tela in ((16, 21, 'white_wool'), (29, 20, 'light_gray_wool')):
        for z in range(z0, z0 + 4):
            for x, y in ((x0, 1), (x0 + 3, 1), (x0, 2), (x0 + 3, 2), (x0 + 1, 3), (x0 + 2, 3)):
                if azar(x, y * 7 + z, 31) > 0.12:
                    pon(x, G + y, z, tela)
        for x in (x0 + 1, x0 + 2):
            pon(x, G + 1, z0, tela); pon(x, G + 2, z0, tela)
    e.barril(17, G + 1, 22, 'lab_entrada'); e.barril(31, G + 1, 21, 'lab_entrada'); e.atril(30, G + 1, 25, 'south', libro('Turno de noche', 'Cabo Rey', ENTRADA))
    for x, z in ((18, 9), (30, 8)):      # los focos
        caja(x, G + 1, z, x, G + 4, z, 'iron_bars'); e.luz(x, G + 5, z)
    for x, z in ((23, 24), (25, 24), (22, 25), (26, 25)):
        pon(x, G + 1, z, 'yellow_concrete' if (x + z) % 2 else 'black_concrete')
    for x, z, n in ((17, 10, 'venas'), (18, 13, 'venas'), (31, 12, 'pustula'), (32, 16, 'venas'), (16, 17, 'venas')):
        pon(x, G + 1, z, mio(n), None, **({'llena': True} if n == 'pustula' else {})); pon(x, G, z, mio('biomasa'))


def bajada(e):
    """La escalera de caracol: quince escalones alrededor de una columna de luz."""
    pon, caja = e.pon, e.caja
    caja(21, F, 12, 27, G - 1, 18, lambda x, y, z: PARED if x in (21, 27) or z in (12, 18) else 'air'); caja(22, F, 13, 26, F, 17, SUELO); caja(23, F, 14, 25, G, 16, PARED)
    for y in (F + 3, F + 8, F + 13):
        for x, z in ((24, 14), (24, 16), (23, 15), (25, 15)):
            e.luz(x, y, z)
    lados = [('west', [(23, 13), (24, 13), (25, 13)], (26, 13)), ('north', [(26, 14), (26, 15), (26, 16)], (26, 17)), ('east', [(25, 17), (24, 17), (23, 17)], (22, 17)), ('south', [(22, 16), (22, 15), (22, 14)], (22, 13)), ('west', [(23, 13), (24, 13), (25, 13)], (26, 13))]
    y = G; pon(22, G, 13, SUELO)
    for cara, pasos, esquina in lados:
        for x, z in pasos:
            e.escalon(x, y, z, cara)
            if (e.es(x, y - 1, z) or 'minecraft:air').endswith('air') and y - 1 > F:
                pon(x, y - 1, z, 'smooth_quartz_stairs', None, facing={'west': 'east', 'east': 'west', 'north': 'south', 'south': 'north'}[cara], half='top', shape='straight', waterlogged=False)
            y -= 1
        pon(esquina[0], y, esquina[1], SUELO)
    # arriba, una rejilla tapa el hueco menos por donde se baja
    for x in range(22, 27):
        for z in range(13, 18):
            if z > 13 and not (23 <= x <= 25 and 14 <= z <= 16):
                pon(x, G, z, 'iron_trapdoor', None, facing='north', half='top', open=False, powered=False, waterlogged=False)
    for x in (21, 27):
        caja(x, F + 1, 15, x, F + 2, 15, 'air')
    e.pared(22, F + 3, 15, 'cartel_biologico', 'east'); pon(24, F + 2, 18, PARED)


def salas(e):
    pon, caja = e.pon, e.caja
    # el vestíbulo
    e.sala(27, 12, 39, 18, 5); caja(27, F + 1, 15, 27, F + 2, 15, 'air')
    for x in (30, 34, 38):
        e.luz(x, F + 6, 15)
    for x in range(34, 38):
        e.mesa(x, F + 1, 15)
    e.mesa(34, F + 1, 16); e.pared(35, F + 3, 13, 'pantalla_laboratorio', 'south'); e.pared(37, F + 3, 13, 'pantalla_laboratorio', 'south'); e.pared(38, F + 3, 15, 'pantalla_laboratorio', 'west'); e.pared(29, F + 3, 13, 'cartel_biologico', 'south')
    pon(36, F + 2, 15, 'potted_dead_bush'); pon(29, F + 1, 17, 'potted_dead_bush'); e.barril(38, F + 1, 13, 'lab_entrada')
    # la sala de análisis, al norte: las tres máquinas de la cura, para quien baje sin nada
    e.sala(22, 2, 39, 12, 5); caja(32, F + 1, 12, 33, F + 3, 12, 'air')
    for x in (25, 30, 36):
        for z in (5, 9):
            e.luz(x, F + 6, z)
    for x in range(23, 39):
        if x not in (28, 33):
            e.mesa(x, F + 1, 3)
    e.maquina(25, F + 2, 3, 'microscopio', 'south'); e.maquina(31, F + 2, 3, 'centrifugadora', 'south'); e.pared(27, F + 4, 3, 'pantalla_laboratorio', 'south'); e.pared(29, F + 4, 3, 'pantalla_laboratorio', 'south'); e.pared(35, F + 4, 3, 'pantalla_laboratorio', 'south')
    for x, q in ((23, 'brewing_stand'), (36, 'potted_crimson_fungus'), (38, 'potted_warped_fungus')):
        pon(x, F + 2, 3, q, {'id': 'minecraft:brewing_stand'} if q == 'brewing_stand' else None, **({'has_bottle_0': True, 'has_bottle_1': False, 'has_bottle_2': True} if q == 'brewing_stand' else {}))
    for x in range(26, 31):          # la isla del centro
        for z in (7, 8):
            e.mesa(x, F + 1, z)
    e.atril(33, F + 1, 7, 'south', libro('Cuaderno de la Dra. Vela', 'Dra. Vela', DOCTORA)); pon(27, F + 2, 7, 'flower_pot'); pon(29, F + 2, 8, 'candle', None, candles=2, lit=False, waterlogged=False)
    e.barril(23, F + 1, 10, 'lab_analisis'); e.barril(24, F + 1, 10, 'lab_analisis'); e.barril(23, F + 2, 10, 'lab_analisis')
    for z in (5, 8):                 # las jaulas de los animales
        caja(37, F + 1, z, 38, F + 3, z + 1, 'air'); caja(36, F + 1, z - 1, 36, F + 3, z + 2, 'iron_bars'); caja(37, F + 1, z + 2, 38, F + 3, z + 2, 'iron_bars'); caja(37, F + 1, z - 1, 38, F + 3, z - 1, 'iron_bars')
    e.ser('bestia', 37.9, F + 1, 6, 90, Variante=('int', 1)); pon(37, F + 1, 9, mio('venas')); pon(38, F, 9, mio('biomasa')); pon(38, F + 1, 9, mio('saco'))
    # la clínica, al sur: camas, y dos enfermos encerrados detrás del cristal
    e.sala(22, 18, 39, 28, 5); caja(32, F + 1, 18, 33, F + 3, 18, 'air')
    for x in (25, 30, 36):
        for z in (21, 25):
            e.luz(x, F + 6, z)
    for x in (24, 27, 30):
        pon(x, F + 1, 27, 'white_bed', {'id': 'minecraft:bed'}, facing='south', part='head', occupied=False); pon(x, F + 1, 26, 'white_bed', {'id': 'minecraft:bed'}, facing='south', part='foot', occupied=False)
        caja(x + 1, F + 1, 26, x + 1, F + 2, 27, 'white_wool' if x != 27 else 'air'); e.pared(x, F + 3, 27, 'pantalla_laboratorio', 'north')
    caja(34, F + 1, 22, 34, F + 5, 27, CRISTAL); caja(35, F + 1, 22, 38, F + 5, 22, CRISTAL); pon(34, F + 1, 24, 'iron_bars'); caja(34, F + 1, 22, 34, F + 5, 22, 'iron_block')
    e.ser('infectado', 36.5, F + 1, 24.5, 90, Variante=('int', 1)); e.ser('infectado', 37.5, F + 1, 26.5, 60, Variante=('int', 3)); pon(36, F, 26, mio('biomasa')); pon(36, F + 1, 26, mio('venas'))
    e.barril(23, F + 1, 19, 'lab_clinica'); e.barril(38, F + 1, 20, 'lab_clinica'); pon(24, F + 1, 19, 'cauldron'); e.mesa(26, F + 1, 21); e.mesa(27, F + 1, 21); pon(26, F + 2, 21, 'flower_pot')
    e.ser('trepador', 28.5, F + 1, 23.5, 0)


def camara(e):
    """La cámara del corazón: grande y alta, con el tanque en medio, la consola delante y un tragaluz justo encima."""
    pon, caja = e.pon, e.caja
    e.sala(0, 5, 18, 25, 8)
    # las esquinas, achaflanadas
    for x, z in ((1, 6), (17, 6), (1, 24), (17, 24)):
        caja(x, F + 1, z, x, F + 8, z, 'iron_block')
    # el pasillo con su arco
    caja(18, F, 13, 21, F + 5, 17, PARED); caja(18, F + 1, 14, 21, F + 3, 16, 'air'); caja(18, F, 14, 21, F, 16, SUELO); e.maquina(19, F + 1, 15, 'arco_descontaminacion', 'east'); caja(21, F + 1, 14, 21, F + 3, 14, PARED); caja(21, F + 1, 16, 21, F + 3, 16, PARED); pon(21, F + 3, 15, PARED)
    # el suelo: una franja de aviso alrededor del tanque
    for x in range(1, 18):
        for z in range(6, 25):
            d = max(abs(x - 9), abs(z - 15))
            if d == 4:
                pon(x, F, z, 'yellow_concrete' if (x + z) % 4 < 2 else 'black_concrete')
    # el tanque: el corazón en su pedestal, agua alrededor y el cristal
    caja(7, F + 1, 13, 11, F + 1, 17, lambda x, y, z: 'iron_block' if x in (7, 11) and z in (13, 17) else 'sea_lantern' if x in (8, 10) and z in (14, 16) else PARED)
    for y in range(F + 2, F + 7):
        for x in range(7, 12):
            for z in range(13, 18):
                b = x in (7, 11) or z in (13, 17); esq = x in (7, 11) and z in (13, 17)
                pon(x, y, z, 'iron_block' if esq else CRISTAL if b else 'water', None, **({'level': 0} if not b else {}))
    pon(9, F + 2, 15, mio('corazon_mutante'), {'id': mio('corazon_mutante')}, dormido=True); caja(7, F + 7, 13, 11, F + 7, 17, lambda x, y, z: 'iron_block' if x in (7, 11) or z in (13, 17) else PARED)
    for x, z in ((8, 14), (10, 14), (8, 16), (10, 16)):     # los tubos que suben al techo
        pon(x, F + 8, z, 'lightning_rod', None, facing='up', powered=False, waterlogged=False)
    # el tragaluz
    caja(5, G + 1, 11, 13, G + 8, 19, 'air')     # si el terreno sube, se queda al fondo de un hoyo, pero siempre al aire
    caja(6, F + 9, 12, 12, G, 18, lambda x, y, z: PARED if x in (6, 12) or z in (12, 18) else 'air'); caja(7, F + 9, 13, 11, F + 9, 17, lambda x, y, z: 'iron_bars' if x in (7, 11) or z in (13, 17) else 'air'); caja(6, G, 12, 12, G, 18, lambda x, y, z: PARED if x in (6, 12) or z in (12, 18) else CRISTAL)
    # la consola y lo de alrededor
    pon(13, F + 1, 15, mio('consola_contencion'), None, facing='east', estado=0); e.atril(13, F + 1, 13, 'east', libro('Protocolo X-13', 'Dirección', PROTOCOLO)); e.barril(16, F + 1, 7, 'lab_camara'); e.barril(16, F + 1, 23, 'lab_camara')
    for z in (8, 11, 19, 22):
        e.pared(1, F + 4, z, 'pantalla_laboratorio', 'east')
    e.pared(1, F + 5, 15, 'cartel_biologico', 'east')
    for x in (4, 9, 14):
        e.pared(x, F + 4, 6, 'pantalla_laboratorio', 'south'); e.pared(x, F + 4, 24, 'pantalla_laboratorio', 'north')
    for z in (9, 21):
        e.pared(17, F + 4, z, 'pantalla_laboratorio', 'west')
    for x, z in ((3, 8), (3, 15), (3, 22), (9, 8), (9, 22), (15, 8), (15, 22)):
        e.luz(x, F + 9, z)
    # algo se está escapando ya por una esquina
    for x, z in ((2, 22), (2, 23), (3, 23), (4, 23), (3, 22), (2, 21)):
        pon(x, F, z, mio('biomasa'))
    pon(2, F + 1, 23, mio('saco')); pon(3, F + 1, 23, mio('venas')); pon(3, F + 1, 22, mio('venas')); pon(2, F + 1, 21, mio('pustula'), None, llena=True)


def laboratorio():
    e = Laboratorio('laboratorio_x13', ANCHO, ALTO, LARGO)
    # primero lo de abajo, luego la bajada: así las puertas quedan abiertas en las paredes que comparten
    camara(e); salas(e); bajada(e); caja = e.caja
    caja(21, F + 1, 15, 21, F + 2, 15, 'air'); caja(27, F + 1, 15, 27, F + 2, 15, 'air')
    fuera(e)
    # la caseta ha tapado el hueco de la escalera: se vuelve a abrir
    for x in range(22, 27):
        for z in range(13, 18):
            if not (23 <= x <= 25 and 14 <= z <= 16):
                e.pon(x, G, z, 'air')
    bajada(e); e.conectar(); e.guardar(); return e


if __name__ == '__main__':
    laboratorio()

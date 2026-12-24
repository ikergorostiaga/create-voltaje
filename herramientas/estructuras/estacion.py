"""La estación espacial: el núcleo, que ya está en órbita la primera vez que alguien llega, y los seis módulos que se le acoplan.
Son tubos de 7x7 con las esquinas cortadas. La boca de cada módulo es el centro de su primera rebanada y se despliega hacia el sur;
los cables van por abajo, así que un módulo coge la corriente del anterior.     python3 herramientas/estructuras/estacion.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from marte import CRISTAL, LUZ, PANEL, Estructura, mio  # noqa: E402

CASCO, ORO, VIGA, PUERTO, COMPUERTA = (mio(n) for n in ('casco_estacion', 'lamina_dorada', 'viga_estacion', 'puerto_acoplamiento', 'compuerta_esclusa'))
CABLE, BATERIA, GIGANTE = 'voltaje:cable_oro', 'voltaje:bateria', 'voltaje:panel_solar_gigante'
SECCION = [(a, b) for a in range(-3, 4) for b in range(-3, 4) if abs(a) + abs(b) <= 5]


class Modulo(Estructura):
    """Con el centro del tubo en (cx, cy): dx hacia el este, dy hacia arriba y z hacia fuera."""

    def __init__(self, nombre, largo, ancho=7, alto=7, cx=None, cy=3):
        super().__init__(nombre, ancho, alto, largo)
        self.cx, self.cy = ancho // 2 if cx is None else cx, cy

    def p(self, dx, dy, z, bloque, datos=None, **q):
        self.pon(self.cx + dx, self.cy + dy, z, bloque, datos, **q)

    def quita(self, dx, dy, z):
        self.b.pop((self.cx + dx, self.cy + dy, z), None)

    def tubo(self, z0, z1, piel=lambda dx, dy, z: CASCO, suelo=lambda dx, z: PANEL):
        for z in range(z0, z1 + 1):
            for dx, dy in SECCION:
                if max(abs(dx), abs(dy)) == 3:
                    self.p(dx, dy, z, piel(dx, dy, z))
                elif dy == -2:
                    self.p(dx, dy, z, suelo(dx, z))

    def tapa(self, z, que=lambda dx, dy: CASCO):
        """Una pared entera: el fondo de un tubo o la que lleva una puerta."""
        for dx, dy in SECCION:
            self.p(dx, dy, z, que(dx, dy))

    def puerta(self, z, interior=False):
        self.tapa(z, lambda dx, dy: PANEL if max(abs(dx), abs(dy)) == 2 else CASCO)
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                self.p(dx, dy, z, COMPUERTA, {'id': COMPUERTA, 'Modo': ('int', 3 if interior else 0)}, axis='x')

    def cables(self, *donde):
        for dx, dy, z in donde:
            self.p(dx, dy, z, CABLE)

    def rama(self, dx, z, subir=False):
        """Un cable desde el del medio hasta dx, por debajo del suelo (o hasta el suelo mismo)."""
        s = 1 if dx > 0 else -1
        self.cables(*((s * i, -3, z) for i in range(1, abs(dx) + 1)))
        if subir:
            self.p(dx, -2, z, CABLE)

    def aire(self, dx, z, dy=-2):
        """Un generador de oxígeno con hielo para un buen rato."""
        self.p(dx, dy, z, mio('generador_oxigeno'), {'id': mio('generador_oxigeno'), 'Energia': ('int', 20000),
                                                    'Hielo': {'Size': ('int', 1), 'Items': ('list', 10, [{'id': mio('hielo_lunar'), 'count': ('int', 32), 'Slot': ('int', 0)}])}}, activa=False)

    def luces(self, *zs, dy=3):
        for z in zs:
            for dx in (-1, 1):
                self.p(dx, dy, z, LUZ)

    def ventana(self, lado, zs, dys=(0, 1)):
        for z in zs:
            for dy in dys:
                self.p(3 * lado, dy, z, CRISTAL)

    def cama(self, dx, dy, z, color):
        for parte, n in (('foot', 0), ('head', 1)):
            self.p(dx, dy, z + n, color + '_bed', {'id': 'minecraft:bed'}, facing='south', part=parte, occupied=False)


def nucleo():
    # z de la estructura = z del mundo + 18, y el suelo de la estructura es y = 125
    e = Modulo('nucleo_estacion', 26, 21, 13)
    Z = 18
    # ---- la plataforma, con gasolina para volver, y la pasarela
    for dx in range(-1, 2):
        for z in range(-15, -12):
            e.p(dx, -2, Z + z, 'voltaje:suelo_plataforma')
    e.p(0, -2, Z - 14, 'voltaje:plataforma_lanzamiento', {'id': 'voltaje:plataforma_lanzamiento', 'Gasolina': {'Fluid': {'id': 'voltaje:gasolina', 'amount': ('int', 8000)}}})
    for z in range(-15, -8):
        e.p(0, -3, Z + z, VIGA)
    for dx in (-1, 1):
        e.p(dx, -3, Z - 14, VIGA)
    for z in range(-12, -8):
        for dx in range(-1, 2):
            e.p(dx, -2, Z + z, VIGA if dx or z % 2 else PANEL)
    for dx in (-2, 2):
        e.p(dx, -2, Z - 12, LUZ); e.p(dx, -2, Z - 9, LUZ)
    # ---- la esclusa, forrada de oro
    e.puerta(Z - 8)
    e.tubo(Z - 7, Z - 6, lambda dx, dy, z: ORO)
    e.ventana(-1, (Z - 7, Z - 6)); e.ventana(1, (Z - 7, Z - 6))
    e.luces(Z - 7)
    e.puerta(Z - 5)

    # ---- el cuerpo
    def piel(dx, dy, z):
        z -= Z
        if z in (-4, 7):
            return ORO
        if abs(dx) == 3 and dy in (0, 1) and z in (-3, -2, 5, 6):
            return CRISTAL
        if dy == -3 and dx and -3 <= z <= -1:
            return CRISTAL
        return CASCO
    e.tubo(Z - 4, Z + 7, piel, lambda dx, z: CRISTAL if -3 <= z - Z <= -1 else PANEL)
    e.tapa(Z + 7, lambda dx, dy: ORO if max(abs(dx), abs(dy)) == 3 else CASCO)
    e.p(0, 0, Z + 7, PUERTO, facing='south')
    e.p(-3, 0, Z + 1, PUERTO, facing='west')
    e.p(3, 0, Z + 1, PUERTO, facing='east')
    e.luces(Z - 3, Z, Z + 3, Z + 6)
    # ---- los cables: abajo, para las máquinas y los módulos; arriba, lo que viene de los paneles, y se juntan en la pared de la puerta
    e.cables(*((0, -3, Z + z) for z in range(-5, 8)))
    e.rama(-3, Z + 1); e.rama(3, Z + 1)
    e.cables(*((0, 3, Z + z) for z in range(-5, 2)), (1, 3, Z - 5), *((2, dy, Z - 5) for dy in range(-3, 4)), (1, -3, Z - 5))
    e.rama(-2, Z + 5); e.rama(2, Z + 5); e.rama(-2, Z + 3)
    e.aire(-2, Z + 5); e.aire(2, Z + 5); e.aire(-2, Z + 3)
    # ---- dentro
    e.p(2, -1, Z + 6, 'crafting_table')
    e.barril(e.cx + 2, e.cy - 1, Z - 3, 'estacion', 'west'); e.barril(e.cx + 2, e.cy - 1, Z - 2, 'estacion', 'west'); e.barril(e.cx - 2, e.cy + 2, Z + 6, 'estacion', 'east')
    e.p(-2, -1, Z - 3, 'create:light_blue_seat'); e.p(-2, -1, Z - 2, 'create:light_blue_seat')
    # ---- arriba: la batería, el mástil y la viga con cuatro paneles solares gigantes
    e.p(0, 4, Z + 1, BATERIA, {'id': 'voltaje:bateria', 'Energy': ('int', 100000)}, facing='down', carga=4)
    for dx, z in ((-1, 1), (1, 1), (0, 0), (0, 2)):
        e.p(dx, 4, Z + z, VIGA)
    e.cables((0, 5, Z + 1), *((dx, 6, Z + 1) for dx in range(-7, 8)))
    for dx in range(-9, 10):
        for z in (0, 2):
            e.p(dx, 6, Z + z, VIGA)
    for dx in (-9, -8, 8, 9):
        e.p(dx, 6, Z + 1, LUZ if abs(dx) == 9 else VIGA)
    for dx in (-7, -4, 4, 7):
        e.p(dx, 7, Z + 1, GIGANTE, activa=False)
    e.p(0, 4, Z + 6, VIGA); e.p(0, 5, Z + 6, VIGA); e.p(0, 6, Z + 6, 'lightning_rod', facing='up', powered=False, waterlogged=False)
    e.guardar()


def nudo():
    e = Modulo('modulo_nudo', 7)
    e.puerta(0, True)
    e.tubo(1, 5, lambda dx, dy, z: CRISTAL if dy == 3 and abs(dx) <= 1 and 2 <= z <= 4 else ORO if abs(dx) + abs(dy) == 5 else CASCO)
    e.tapa(6)
    e.p(0, 0, 6, PUERTO, facing='south'); e.p(-3, 0, 3, PUERTO, facing='west'); e.p(3, 0, 3, PUERTO, facing='east')
    e.cables(*((0, -3, z) for z in range(7)))
    e.rama(-3, 3); e.rama(3, 3); e.rama(2, 1)
    e.aire(2, 1)
    e.luces(1, 5)
    e.guardar()


def vivienda():
    e = Modulo('modulo_vivienda', 11)
    e.puerta(0, True)
    e.tubo(1, 9, lambda dx, dy, z: ORO if z == 5 or abs(dx) + abs(dy) == 5 and z % 4 == 1 else CASCO)
    e.tapa(10)
    e.p(0, 0, 10, PUERTO, facing='south')
    e.cables(*((0, -3, z) for z in range(11)))
    # las literas, a los dos lados; el fondo es la cocina, con un banco delante de la ventana
    for dx in (-2, 2):
        e.cama(dx, -1, 2, 'light_blue'); e.cama(dx, 1, 2, 'orange')
    e.ventana(1, (6, 7, 8)); e.ventana(-1, (6, 7))
    e.p(2, -1, 6, 'create:orange_seat'); e.p(2, -1, 7, 'create:orange_seat'); e.p(2, -1, 8, 'create:orange_seat')
    e.rama(-2, 8, True)
    for mitad, dy in (('lower', -1), ('upper', 0)):
        e.p(-2, dy, 8, 'voltaje:nevera', None, facing='east', half=mitad, activa=False)
    e.p(-2, -1, 7, 'crafting_table')
    for z in (6, 5):
        e.p(-2, -1, z, 'barrel', {'id': 'minecraft:barrel'}, facing='east', open=False)
    e.p(2, -1, 5, 'barrel', {'id': 'minecraft:barrel'}, facing='west', open=False)
    e.rama(2, 5)
    e.aire(2, 5)
    e.quita(2, -1, 5)
    e.luces(1, 4, 8)
    e.guardar()


def invernadero():
    e = Modulo('modulo_invernadero', 11)
    e.puerta(0, True)
    e.tubo(1, 9, lambda dx, dy, z: CRISTAL if dy >= 0 and z not in (1, 5, 9) else ORO if dy < -1 and z in (5,) else CASCO,
           lambda dx, z: 'moss_block' if abs(dx) == 2 and z in (2, 4, 5, 6, 8) else PANEL)
    e.tapa(10)
    e.p(0, 0, 10, PUERTO, facing='south')
    e.cables(*((0, -3, z) for z in range(11)))
    for (dx, z), que in zip(((-2, 3), (2, 3), (-2, 7), (2, 7)), ('wheat_seeds', 'carrot', 'potato', 'beetroot_seeds')):
        e.rama(dx, z, True)
        e.p(dx, -1, z, mio('huerto_espacial'), {'id': mio('huerto_espacial'), 'Energia': ('int', 10000),
                                               'Semilla': {'Size': ('int', 1), 'Items': ('list', 10, [{'id': 'minecraft:' + que, 'count': ('int', 1), 'Slot': ('int', 0)}])}}, activa=False)
    for dx, z, que in ((-2, 5, 'flowering_azalea'), (2, 5, 'azalea'), (-2, 8, 'fern'), (2, 8, 'azure_bluet'), (-2, 2, 'moss_carpet'), (2, 2, 'oxeye_daisy'), (-2, 4, 'fern'), (2, 6, 'moss_carpet')):
        e.p(dx, -1, z, que)
    e.luces(1, 5, 9)
    e.guardar()


def solar():
    e = Modulo('modulo_solar', 6, 33)
    e.puerta(0, True)
    e.tubo(1, 3)
    e.tapa(4, lambda dx, dy: CRISTAL if abs(dx) in (1, 2) and dy in (1, 2) and abs(dx) + dy < 4 else CASCO)
    e.cables(*((0, -3, z) for z in range(5)), *((0, dy, 4) for dy in range(-2, 1)), *((dx, 0, 4) for dx in range(-14, 15)))
    for lado in (-1, 1):
        for n in range(4, 17):
            for z in (3, 5):
                e.p(lado * n, 0, z, VIGA)
        e.p(lado * 15, 0, 4, VIGA); e.p(lado * 16, 0, 4, LUZ)
        for n in (5, 8, 11, 14):
            e.p(lado * n, 1, 4, GIGANTE, activa=False)
    for dx in range(-3, 4):
        e.p(dx, 0, 5, VIGA)
    e.luces(2)
    e.guardar()


def cupula():
    e = Modulo('modulo_cupula', 8)
    e.puerta(0, True)
    dentro = {3: (3, 5), 4: (3, 5), 5: (3, 5), 6: (3, 4), 7: (2, 3)}
    e.tubo(1, 2)
    cabe = lambda dx, dy, z: z < 3 and max(abs(dx), abs(dy)) <= 3 or z in dentro and max(abs(dx), abs(dy)) <= dentro[z][0] and abs(dx) + abs(dy) <= dentro[z][1]
    for z in dentro:
        for dx, dy in SECCION:
            if not cabe(dx, dy, z):
                continue
            borde = any(not cabe(dx + a, dy + b, z + c) for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1)))
            if borde:
                e.p(dx, dy, z, CRISTAL)
            elif dy == -2 and z <= 5:
                e.p(dx, dy, z, CRISTAL)
    e.cables(*((0, -3, z) for z in range(3)))
    e.rama(2, 1)
    e.aire(2, 1)
    for dx in (-1, 1):
        e.p(dx, -1, 4, 'create:white_seat')
    e.luces(1)
    e.guardar()


def atraque():
    e = Modulo('modulo_atraque', 11)
    e.puerta(0)
    e.tubo(1, 2, lambda dx, dy, z: ORO)
    e.ventana(-1, (1, 2)); e.ventana(1, (1, 2))
    e.luces(1)
    e.puerta(3)
    e.cables(*((0, -3, z) for z in range(4)))
    for z in range(4, 8):
        for dx in range(-1, 2):
            e.p(dx, -2, z, VIGA)
    for dx in (-2, 2):
        e.p(dx, -2, 4, LUZ); e.p(dx, -2, 7, LUZ)
    for z in range(8, 11):
        for dx in range(-1, 2):
            e.p(dx, -2, z, 'voltaje:suelo_plataforma')
        e.p(0, -3, z, VIGA)
    e.p(0, -2, 9, 'voltaje:plataforma_lanzamiento')
    e.guardar()


if __name__ == '__main__':
    nucleo()
    for f in (nudo, vivienda, invernadero, solar, cupula, atraque):
        f()

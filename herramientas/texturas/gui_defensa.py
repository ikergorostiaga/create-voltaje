"""Fondos de pantalla de Voltaje: Defensa. python3 gui_defensa.py
Las de las torretas y la fábrica llevan ya la flecha naranja del progreso en x=180 (como hace gui_progreso.py en Voltaje)."""
import math
import os
from PIL import Image
from px import STEEL, HAZ, R, h2
from gui_v10 import base, slot, flecha
from gui_v13 import hundido

SAL = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'defensa', 'src', 'main', 'resources',
                                   'assets', 'voltaje_defensa', 'textures', 'gui')) + '/'
PANT = (24, 32, 40, 255)


def pantalla(im, x0, y0, x1, y1, fondo=PANT):
    """Una pantallita oscura con el borde hundido."""
    hundido(im, x0, y0, x1, y1, fondo)
    for y in range(y0 + 1, y1):
        for x in range(x0 + 1, x1):
            if y % 2 == 0:
                im.putpixel((x, y), tuple(int(c * 1.12) for c in fondo[:3]) + (255,))


def limpia():
    """La base sin la flecha naranja que trae la de la trituradora."""
    im = base()
    im.paste((0, 0, 0, 0), (177, 0, 256, 256))
    return im


def torreta(nombre, municion=None, tanque=False):
    im = limpia()
    pantalla(im, 62, 16, 168, 53)
    if municion:
        slot(im, 36, 35, municion)
    if tanque:
        hundido(im, 35, 17, 52, 68, (55, 55, 60, 255))
        for y in (30, 43, 56):                               # rayitas del nivel
            for x in range(48, 52):
                im.putpixel((x, y), (120, 120, 126, 255))
    im.save(SAL + nombre + '.png')


def fabrica():
    im = limpia()
    hundido(im, 42, 15, 59, 32, (150, 160, 180, 255))        # lo que se fabrica
    pantalla(im, 82, 15, 168, 32, (150, 150, 150, 255))      # lo que necesita
    for x, y in ((44, 35), (62, 35), (44, 53), (62, 53)):
        slot(im, x, y)
    flecha(im, 88, 44)
    for x in (122, 140):
        slot(im, x, 44, (190, 170, 120, 255))
    # copia naranja de la flecha
    color = im.getpixel((89, 51))
    dentro = {(x, y) for x in range(26) for y in range(17) if im.getpixel((88 + x, 44 + y)) == color}
    for x, y in dentro:
        im.putpixel((180 + x, y), (255, 214, 130, 255) if (x, y - 1) not in dentro else (214, 118, 22, 255) if (x, y + 1) not in dentro
                    else (255, 165, 48, 255))
    im.save(SAL + 'fabrica_municion.png')


# ---------------------------------------------------------------- pantallas propias (acero oscuro)
def panel(w, h, seed=0):
    im = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    for y in range(h):
        fila = h2(y, 3, seed)
        for x in range(w):
            k = 3 + (-1 if fila < 0.12 else 1 if fila > 0.92 else 0)
            c = R(STEEL, k)
            d = min(x, y, w - 1 - x, h - 1 - y)
            if d < 3:
                clara = x == d or y == d
                c = R(STEEL, [1, 9 if clara else 5, 7 if clara else 3][d])
            elif d == 3:
                c = R(STEEL, 1)
            im.putpixel((x, y), c)
    # esquinas redondeadas y tornillos
    for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        im.putpixel((x, y), (0, 0, 0, 0))
    for x, y in ((5, 5), (w - 7, 5), (5, h - 7), (w - 7, h - 7)):
        for dx, dy, k in ((0, 0, 11), (1, 0, 8), (0, 1, 8), (1, 1, 4)):
            im.putpixel((x + dx, y + dy), R(STEEL, k))
    return im


def hueco(im, x0, y0, x1, y1, c=(13, 17, 22, 255), rayas=False):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            k = c
            if x == x0 or y == y0:
                k = R(STEEL, 0)
            elif x == x1 or y == y1:
                k = R(STEEL, 7)
            elif rayas and y % 2 == 0:
                k = tuple(min(255, int(v * 1.25)) for v in c[:3]) + (255,)
            im.putpixel((x, y), k)


def nucleo():
    im = panel(208, 186, 1)
    hueco(im, 57, 22, 196, 32); hueco(im, 57, 36, 196, 46)
    hueco(im, 9, 52, 198, 84, (14, 28, 34, 255), rayas=True)
    hueco(im, 9, 102, 198, 126, (22, 26, 32, 255))
    # franja de aviso debajo del título
    for x in range(10, 198):
        im.putpixel((x, 17), R(HAZ, 4) if (x // 4) % 2 else R(STEEL, 1))
    im.save(SAL + 'nucleo_base.png')


def radar():
    w, h, cx, cy, r = 176, 220, 88, 98, 74
    im = panel(w, h, 2)
    for y in range(h):
        for x in range(w):
            d = math.hypot(x + 0.5 - cx - 0.5, y + 0.5 - cy - 0.5)
            if d <= r + 4:
                if d > r + 3:
                    c = R(STEEL, 1)
                elif d > r:
                    c = R(STEEL, 9 if x + y < cx + cy else 4)
                else:
                    k = 1 - d / r
                    c = (6, int(22 + 16 * k), int(12 + 6 * k), 255)
                    if any(abs(d - r * q) < 0.5 for q in (0.333, 0.667)):
                        c = (18, 78, 40, 255)
                    if x == cx or y == cy:
                        c = (14, 60, 32, 255)
                im.putpixel((x, y), c)
    # rayitas de los grados
    for i in range(36):
        a = i * math.pi / 18
        for q in range(4 if i % 9 == 0 else 2):
            im.putpixel((int(round(cx + math.sin(a) * (r - 1 - q))), int(round(cy - math.cos(a) * (r - 1 - q)))), (60, 190, 100, 255))
    # letras de los puntos cardinales
    L = {'N': ['#.#', '###', '###', '###', '#.#'], 'S': ['###', '#..', '###', '..#', '###'], 'E': ['###', '#..', '##.', '#..', '###'],
         'O': ['###', '#.#', '#.#', '#.#', '###']}
    for k, x, y in (('N', cx - 1, cy - r + 6), ('S', cx - 1, cy + r - 10), ('E', cx + r - 9, cy - 2), ('O', cx - r + 7, cy - 2)):
        for j, f in enumerate(L[k]):
            for i, ch in enumerate(f):
                if ch == '#':
                    im.putpixel((x + i, y + j), (110, 240, 150, 255))
    hueco(im, 8, 179, 167, 193, (22, 26, 32, 255)); hueco(im, 8, 197, 167, 212, (14, 28, 34, 255), rayas=True)
    im.save(SAL + 'radar_base.png')


def mando():
    im = panel(248, 200, 3)
    hueco(im, 9, 37, 239, 192, (18, 23, 29, 255))
    im.save(SAL + 'centro_mando.png')


def aviso(im, x0, x1, y):
    for x in range(x0, x1):
        im.putpixel((x, y), R(HAZ, 4) if (x // 4) % 2 else R(STEEL, 1))


def cuartel():
    im = limpia()
    pantalla(im, 62, 16, 168, 65)
    slot(im, 36, 22, (170, 160, 120, 255)); slot(im, 36, 46, (120, 140, 190, 255))
    # las siluetas: una placa de hierro arriba y un plano abajo
    for x in range(40, 49):
        for y in range(28, 33):
            if x - 40 >= 32 - y and 48 - x >= y - 28:
                im.putpixel((x, y), (120, 114, 88, 255))
    for x in range(40, 49):
        for y in range(50, 59):
            if x in (40, 48) or y in (50, 58) or (x == 44 and y == 54):
                im.putpixel((x, y), (84, 98, 138, 255))
    im.save(SAL + 'cuartel_robots.png')


def tienda():
    im = panel(208, 186, 4)
    hueco(im, 8, 34, 199, 165, (13, 17, 22, 255))
    aviso(im, 10, 198, 17)
    im.save(SAL + 'tienda_nucleo.png')


def silo():
    im = panel(252, 184, 5)
    aviso(im, 10, 242, 18)
    hueco(im, 8, 22, 149, 163, (8, 20, 12, 255))
    # esquinas del mapa
    for x, y, dx, dy in ((6, 20, 1, 1), (151, 20, -1, 1), (6, 165, 1, -1), (151, 165, -1, -1)):
        for i in range(8):
            im.putpixel((x + dx * i, y), R(HAZ, 5)); im.putpixel((x, y + dy * i), R(HAZ, 5))
    hueco(im, 155, 86, 243, 110, (14, 28, 34, 255), rayas=True); hueco(im, 155, 155, 243, 176, (22, 26, 32, 255))
    im.save(SAL + 'silo_misiles.png')


def transmisor():
    im = panel(176, 164, 6)
    hueco(im, 10, 20, 165, 79, (6, 22, 12, 255), rayas=True)
    # la cuadrícula del osciloscopio
    for x in range(11, 165):
        for y in range(21, 79):
            if (x - 88) % 22 == 0 or y == 50:
                im.putpixel((x, y), (18, 74, 38, 255))
            elif (y - 50) % 14 == 0 and x % 2:
                im.putpixel((x, y), (12, 50, 26, 255))
    hueco(im, 10, 87, 165, 97)
    hueco(im, 10, 101, 165, 130, (22, 26, 32, 255))
    im.save(SAL + 'transmisor.png')


def nucleo_guerra():
    im = panel(236, 204, 6)
    hueco(im, 8, 20, 107, 117, (18, 24, 32, 255), rayas=True)       # tu equipo
    hueco(im, 8, 122, 107, 171, (22, 26, 32, 255))                   # vida, escudo y energía
    hueco(im, 112, 20, 227, 171, (18, 24, 32, 255), rayas=True)      # los rivales, o la batalla
    for y in (125, 140, 155):
        hueco(im, 12, y + 9, 103, y + 14)
    im.save(SAL + 'nucleo_guerra.png')


if __name__ == '__main__':
    torreta('torreta_ametralladora', (170, 160, 120, 255)); torreta('torreta_mortero', (140, 155, 110, 255))
    torreta('torreta_antiaerea', (175, 130, 130, 255)); torreta('torreta_lanzallamas', tanque=True); torreta('torreta_criogenica')
    torreta('torreta_francotiradora', (200, 175, 120, 255)); torreta('torreta_sonica'); torreta('torreta_reparadora')
    torreta('torreta_tripulada', (170, 160, 120, 255)); torreta('canon_pesado', (190, 130, 110, 255))
    fabrica(); nucleo(); radar(); mando(); cuartel(); tienda(); silo(); transmisor(); nucleo_guerra()
    print('ok')

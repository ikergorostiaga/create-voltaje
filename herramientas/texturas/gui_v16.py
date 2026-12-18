"""Fondos de pantalla de la v0.16: terminal de la red, reparador, banco de experiencia, aspiradora, generador de bloques
y alquimista. python3 gui_v16.py  (después: python3 herramientas/texturas/gui_progreso.py desde la raíz del repo)"""
from PIL import Image
from gui_v10 import BASE, base, slot, flecha, rejilla, D, W, G, P, K
from gui_v13 import hundido


def reparador():
    im = base()
    slot(im, 56, 35, (150, 130, 120, 255))
    flecha(im, 80, 35)
    slot(im, 116, 35)
    # llave inglesa dibujada encima de la flecha
    for (x, y) in ((86, 24), (87, 25), (88, 26), (89, 27), (90, 28), (91, 29), (85, 23), (85, 25), (87, 23)):
        im.putpixel((x, y), (110, 110, 110, 255))
    im.save(BASE + 'reparador.png')


def banco():
    im = base(energia=False)
    # cristal con la experiencia (decorado)
    hundido(im, 112, 17, 128, 70, (30, 60, 20, 255))
    for y in range(19, 69):
        for x in range(114, 127):
            if (x + y) % 7 == 0:
                im.putpixel((x, y), (90, 170, 50, 255))
    slot(im, 134, 17, (170, 190, 200, 255))
    # flecha hacia abajo
    for j in range(36, 46):
        for i in range(140, 143):
            im.putpixel((i, j), (85, 85, 85, 255))
    for k in range(5):
        for i in range(141 - k, 142 + k):
            im.putpixel((i, 50 - k), (85, 85, 85, 255))
    slot(im, 134, 53, (120, 170, 90, 255))
    im.save(BASE + 'banco_experiencia.png')


def aspiradora():
    im = base()
    slot(im, 44, 35, (120, 150, 190, 255))           # el filtro, en azul
    # embudo dibujado encima del filtro
    for k in range(6):
        for i in range(52 - 6 + k, 52 + 7 - k):
            im.putpixel((i - 9, 22 + k), (110, 110, 110, 255))
    for (x, y) in rejilla(98):
        slot(im, x, y)
    im.save(BASE + 'aspiradora.png')


def generador_bloques():
    im = base()
    slot(im, 46, 16, (60, 70, 90, 255))               # el bloque elegido (solo se enseña)
    # agua y lava pintadas debajo
    hundido(im, 29, 39, 66, 52, (40, 40, 40, 255))
    for x in range(30, 66):
        for y in range(40, 52):
            if x < 47:
                c = (40, 90, 200, 255) if (x + y) % 5 else (90, 140, 230, 255)
            elif x > 48:
                c = (230, 110, 20, 255) if (x * 3 + y) % 7 else (255, 200, 60, 255)
            else:
                c = (110, 110, 110, 255)
            im.putpixel((x, y), c)
    flecha(im, 72, 35)
    for (x, y) in rejilla(98):
        slot(im, x, y)
    im.save(BASE + 'generador_bloques.png')


def alquimista():
    im = base()
    morado = (175, 140, 200, 255)
    for i, x in enumerate((30, 48, 66, 84)):
        slot(im, x, 17, morado)
    # números 1-4 debajo de los ingredientes (puntos)
    for i, x in enumerate((30, 48, 66, 84)):
        for k in range(i + 1):
            im.putpixel((x + 7 - i + 2 * k, 38), (90, 60, 120, 255))
    for x in (30, 48, 66):
        slot(im, x, 53, (170, 190, 200, 255))
    flecha(im, 89, 53)
    for x in (116, 134, 152):
        slot(im, x, 53)
    hundido(im, 116, 17, 169, 44, (20, 24, 40, 255))
    im.save(BASE + 'alquimista.png')


def terminal_red():
    """194 x 256: lista 9x5 en (8,18), mesa de crafteo 3x3 en (30,114), resultado en (124,132), inventario en 174/232."""
    src = Image.open(BASE + 'trituradora.png').convert('RGBA')
    W_, H_ = 194, 256
    im = Image.new('RGBA', (256, 256), (0, 0, 0, 0))

    def fila(y_dst, y_src):
        for x in range(W_):
            c = src.getpixel((x if x < 170 else x - (W_ - 176), y_src))
            im.putpixel((x, y_dst), c)
    for y in range(0, 4):
        fila(y, y)
    for y in range(4, H_ - 4):
        fila(y, 40)
    for y in range(H_ - 4, H_):
        fila(y, 166 - (H_ - y))
    for x in range(4, W_ - 4):
        for y in range(4, H_ - 4):
            im.putpixel((x, y), P)
    # lista de la red (fondo oscuro)
    for c in range(9):
        for r in range(5):
            x0, y0 = 8 + c * 18, 18 + r * 18
            for i in range(18):
                for j in range(18):
                    col = (52, 58, 66, 255)
                    if i == 0 or j == 0:
                        col = (28, 31, 36, 255)
                    if i == 17 or j == 17:
                        col = (120, 126, 136, 255)
                    im.putpixel((x0 + i, y0 + j), col)
    # carril de la barra de desplazamiento
    for x in range(174, 188):
        for y in range(18, 108):
            col = (60, 63, 70, 255)
            if x == 174 or y == 18:
                col = D
            if x == 187 or y == 107:
                col = W
            im.putpixel((x, y), col)
    # buscador
    for x in range(97, 173):
        for y in range(3, 16):
            col = K
            if x == 97 or y == 3:
                col = D
            if x == 172 or y == 15:
                col = W
            if 98 <= x <= 171 and 4 <= y <= 14:
                col = (20, 20, 24, 255)
            im.putpixel((x, y), col)
    # mesa de crafteo, flecha y resultado grande
    for r in range(3):
        for c in range(3):
            slot(im, 30 + c * 18, 114 + r * 18)
    flecha(im, 92, 132)
    x0, y0 = 119, 127
    for i in range(26):
        for j in range(26):
            col = G
            if i == 0 or j == 0:
                col = D
            if i == 25 or j == 25:
                col = W
            im.putpixel((x0 + i, y0 + j), col)
    # inventario del jugador
    for r in range(3):
        for c in range(9):
            slot(im, 8 + c * 18, 174 + r * 18)
    for c in range(9):
        slot(im, 8 + c * 18, 232)
    # línea que separa la mesa del inventario
    for x in range(8, 186):
        im.putpixel((x, 168), (160, 160, 160, 255))
        im.putpixel((x, 169), W)
    im.save(BASE + 'terminal_red.png')


if __name__ == '__main__':
    reparador(); banco(); aspiradora(); generador_bloques(); alquimista(); terminal_red()

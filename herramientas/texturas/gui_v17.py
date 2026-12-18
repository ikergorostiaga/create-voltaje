"""Fondos de pantalla de la v0.17: pescador, desencantador, comerciante, importador y exportador de la red e iluminador.
python3 gui_v17.py  (después: python3 herramientas/texturas/gui_progreso.py desde la raíz del repo)"""
from PIL import Image
from gui_v10 import BASE, base, slot, flecha, rejilla, D, W, G, P, K
from gui_v13 import hundido

AZUL = (130, 160, 200, 255)
MORADO = (175, 140, 200, 255)
MARRON = (170, 140, 110, 255)
VERDE = (130, 185, 140, 255)
CIAN = (130, 190, 200, 255)
AMARILLO = (210, 190, 120, 255)


def pescador():
    im = base()
    slot(im, 44, 35, AZUL)                             # la caña
    # olas debajo de la caña
    for x in range(30, 72):
        for y in range(57, 64):
            ola = (x + (y - 57) * 3) % 8
            c = (60, 110, 190, 255) if y > 58 else ((110, 160, 230, 255) if ola < 3 else (60, 110, 190, 255))
            if y == 57 and ola >= 3:
                c = P
            im.putpixel((x, y), c)
    flecha(im, 66, 35)
    for (x, y) in rejilla(98):
        slot(im, x, y)
    im.save(BASE + 'pescador.png')


def desencantador():
    im = base()
    slot(im, 44, 26, MORADO)                           # objeto encantado
    slot(im, 44, 44, MARRON)                           # libros
    flecha(im, 68, 35)
    for (x, y) in ((98, 26), (116, 26), (98, 44), (116, 44)):
        slot(im, x, y, MORADO)
    slot(im, 148, 35)                                  # el objeto ya limpio
    # flechita pequeña de los libros al objeto limpio
    for j in range(-2, 3):
        for i in range(0, 3 - abs(j)):
            im.putpixel((140 + i, 43 + j), (85, 85, 85, 255))
    im.save(BASE + 'desencantador.png')


def comerciante():
    im = base()
    slot(im, 30, 17, VERDE)                            # la jaula con el aldeano
    hundido(im, 63, 16, 134, 33, (150, 150, 150, 255))  # el trato elegido
    for x in (30, 48, 66):
        for y in (35, 53):
            slot(im, x, y, AMARILLO)                   # el pago
    flecha(im, 89, 44)
    for x in (116, 134, 152):
        for y in (35, 53):
            slot(im, x, y)
    im.save(BASE + 'comerciante.png')


def importador():
    im = base()
    for (x, y) in rejilla(62):
        slot(im, x, y, CIAN)
    # flecha hacia la red (a la derecha)
    for i in range(122, 140):
        for j in range(41, 44):
            im.putpixel((i, j), (85, 85, 85, 255))
    for k in range(5):
        for j in range(-k, k + 1):
            im.putpixel((144 - k, 42 + j), (85, 85, 85, 255))
    hundido(im, 148, 33, 166, 51, (40, 70, 80, 255))
    for x in range(152, 163, 3):
        for y in range(37, 48, 3):
            im.putpixel((x, y), (90, 200, 210, 255))
    im.save(BASE + 'importador_red.png')


def exportador():
    im = base()
    for (x, y) in rejilla(30):
        slot(im, x, y, CIAN)
    hundido(im, 98, 16, 168, 40, (170, 170, 170, 255))  # cuántos mantener
    im.save(BASE + 'exportador_red.png')


def iluminador():
    im = base()
    for (x, y) in rejilla(62):
        slot(im, x, y, AMARILLO)
    # bombilla dibujada a la derecha
    cx, cy = 140, 40
    for x in range(cx - 7, cx + 8):
        for y in range(cy - 8, cy + 12):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if y <= cy + 3 and d < 7:
                im.putpixel((x, y), (255, 220, 110, 255) if d < 5 else (230, 170, 60, 255))
            elif cy + 4 <= y <= cy + 9 and abs(x - cx) <= 3:
                im.putpixel((x, y), (120, 120, 120, 255) if y % 2 else (90, 90, 90, 255))
    im.save(BASE + 'iluminador.png')


if __name__ == '__main__':
    pescador(); desencantador(); comerciante(); importador(); exportador(); iluminador()
    print('ok')

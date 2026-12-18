"""Fondos de pantalla de la v0.18: yunque eléctrico, apicultor, hormigonera, compactador y cultivador de amatista.
python3 gui_v18.py  (después: python3 herramientas/texturas/gui_progreso.py desde la raíz del repo)"""
from PIL import Image
from gui_v10 import BASE, base, slot, flecha, rejilla, D, W, G, P, K
from gui_v13 import hundido

MORADO = (175, 140, 200, 255)
AMARILLO = (210, 190, 120, 255)
GRIS = (165, 165, 170, 255)
AZUL = (130, 160, 200, 255)


def yunque():
    im = base()
    slot(im, 30, 35)                                   # el objeto
    # signo + entre los dos huecos
    for i in range(-2, 3):
        im.putpixel((51 + i, 43), (85, 85, 85, 255))
        im.putpixel((51, 43 + i), (85, 85, 85, 255))
    slot(im, 56, 35, MORADO)                           # el libro encantado
    flecha(im, 80, 35)
    slot(im, 116, 35)
    im.save(BASE + 'yunque_electrico.png')


def apicultor():
    im = base()
    slot(im, 44, 35, AZUL)                             # frascos vacíos
    # panal dibujado debajo del frasco
    for x in range(30, 76):
        for y in range(57, 66):
            col = (x - 30) // 5
            yy = y - 57 + (2 if col % 2 else 0)
            borde = (x - 30) % 5 == 4 or yy % 4 == 3
            im.putpixel((x, y), (150, 100, 30, 255) if borde else (235, 175, 50, 255))
    for (x, y) in rejilla(98):
        slot(im, x, y, AMARILLO)
    im.save(BASE + 'apicultor.png')


def hormigonera():
    im = base()
    for (x, y) in rejilla(30):
        slot(im, x, y, GRIS)
    flecha(im, 88, 35)
    hundido(im, 89, 54, 112, 69, (55, 55, 60, 255))   # depósito de agua
    for (x, y) in rejilla(116):
        slot(im, x, y)
    im.save(BASE + 'hormigonera.png')


def compactador():
    im = base()
    for (x, y) in rejilla(30):
        slot(im, x, y)
    hundido(im, 86, 17, 113, 31, (150, 150, 150, 255))  # el modo
    flecha(im, 88, 35)
    for (x, y) in rejilla(116):
        slot(im, x, y)
    im.save(BASE + 'compactador.png')


def amatista():
    im = base()
    for (x, y) in rejilla(62):
        slot(im, x, y, MORADO)
    # cristal de amatista dibujado a la derecha
    for (x0, h) in ((134, 10), (139, 16), (144, 12), (149, 7)):
        for y in range(62 - h, 62):
            for dx in range(4):
                c = (200, 150, 235, 255) if dx < 2 else (140, 90, 190, 255)
                if y == 62 - h and dx in (0, 3):
                    continue
                im.putpixel((x0 + dx, y), c)
    im.save(BASE + 'cultivador_amatista.png')


if __name__ == '__main__':
    yunque(); apicultor(); hormigonera(); compactador(); amatista()
    print('ok')

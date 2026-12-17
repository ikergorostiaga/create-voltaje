"""Fondos de pantalla de la v0.11: invernadero y reciclador. python3 gui_v11.py"""
from gui_v10 import BASE, base, slot, flecha, rejilla


def invernadero():
    im = base()
    planta = (150, 178, 132, 255)  # huecos de las plantas, en verde
    for y in (17, 35, 53):
        slot(im, 44, y, planta)
    for (x, y) in rejilla(98):
        slot(im, x, y)
    flecha(im, 68, 35)
    im.save(BASE + 'invernadero.png')


def reciclador():
    im = base()
    slot(im, 44, 35)
    for (x, y) in rejilla(98):
        slot(im, x, y)
    flecha(im, 66, 35)
    im.save(BASE + 'reciclador.png')


if __name__ == '__main__':
    invernadero(); reciclador()

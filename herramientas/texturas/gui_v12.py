"""Fondos de pantalla de la v0.12: horno de arco, congelador y replicador. python3 gui_v12.py"""
from gui_v10 import BASE, base, slot, flecha, rejilla


def horno_arco():
    im = base()
    slot(im, 56, 26)                                   # hierro
    slot(im, 56, 44, (120, 120, 120, 255))             # carbón (un poco más oscuro)
    slot(im, 116, 35)
    flecha(im, 80, 35)
    im.save(BASE + 'horno_arco.png')


def congelador():
    im = base()
    slot(im, 44, 35, (150, 178, 196, 255))             # en azul hielo
    for (x, y) in rejilla(98):
        slot(im, x, y)
    flecha(im, 66, 35)
    im.save(BASE + 'congelador.png')


def replicador():
    im = base()
    slot(im, 56, 35, (172, 150, 196, 255))             # la muestra, en morado
    slot(im, 116, 35)
    flecha(im, 80, 35)
    im.save(BASE + 'replicador.png')


if __name__ == '__main__':
    horno_arco(); congelador(); replicador()

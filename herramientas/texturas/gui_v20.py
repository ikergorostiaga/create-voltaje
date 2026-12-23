"""Fondo de pantalla de la v0.20: el equipo de sonido.
python3 gui_v20.py  (después: python3 herramientas/texturas/gui_progreso.py desde la raíz del repo)"""
from gui_v10 import BASE, base, slot, rejilla
from gui_v13 import hundido


def equipo_sonido():
    im = base()
    for (x, y) in rejilla(30):
        slot(im, x, y, (120, 132, 150, 255))
        # el surco de un disco, para que se sepa qué va ahí
        for i in range(16):
            for j in range(16):
                d = ((i - 7.5) ** 2 + (j - 7.5) ** 2) ** 0.5
                if 5.2 < d < 6.4 or 1.4 < d < 2.4:
                    im.putpixel((x + i, y + j), (96, 108, 126, 255))
    hundido(im, 89, 15, 168, 42, (10, 24, 30, 255))    # la pantallita
    im.save(BASE + 'equipo_sonido.png')


if __name__ == '__main__':
    equipo_sonido()

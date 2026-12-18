"""Fondos de pantalla de la v0.15: impresora 3D y superordenador. python3 gui_v15.py
Después hay que ejecutar gui_progreso.py (copia naranja de la flecha)."""
from gui_v10 import BASE, base, slot, flecha, D, W, G, P
from gui_v13 import hundido


def impresora():
    im = base()
    slot(im, 46, 16, (60, 70, 90, 255))               # la pieza elegida (solo se enseña)
    slot(im, 70, 44, (215, 210, 200, 255))            # el plástico, en blanco
    flecha(im, 100, 44)
    slot(im, 134, 44)
    # una bobina de filamento dibujada al lado del plástico
    for (x, y) in ((50, 48), (51, 47), (52, 47), (53, 47), (54, 48), (50, 49), (54, 49), (50, 50), (54, 50),
                   (51, 51), (52, 51), (53, 51), (52, 49)):
        im.putpixel((x, y), (120, 120, 120, 255))
    im.save(BASE + 'impresora_3d.png')


def superordenador():
    im = base()
    flecha(im, 80, 35)
    slot(im, 116, 35, (110, 170, 130, 255))           # la esmeralda, en verde
    # pantalla con "código" verde
    hundido(im, 30, 18, 74, 70, (10, 24, 16, 255))
    import random
    rnd = random.Random(15)
    for fila, y in enumerate(range(21, 68, 4)):
        x = 33
        while x < 71:
            largo = rnd.randint(1, 5)
            c = (60, 200, 110, 255) if rnd.random() > 0.3 else (30, 110, 60, 255)
            for i in range(largo):
                if x + i < 72:
                    im.putpixel((x + i, y), c)
            x += largo + rnd.randint(1, 3)
    im.save(BASE + 'superordenador.png')


if __name__ == '__main__':
    impresora()
    superordenador()

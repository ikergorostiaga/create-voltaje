"""Fondos de pantalla de la v0.13: mesa de encantar eléctrica, clonadora y fermentador. python3 gui_v13.py"""
from gui_v10 import BASE, base, slot, flecha, D, W, G, P


def hundido(im, x0, y0, x1, y1, fondo):
    """Un recuadro hundido (borde oscuro arriba/izquierda, claro abajo/derecha)."""
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            c = fondo
            if x == x0 or y == y0:
                c = D
            if x == x1 or y == y1:
                c = W
            if (x == x1 and y == y0) or (x == x0 and y == y1):
                c = G
            im.putpixel((x, y), c)


def encantadora():
    im = base()
    slot(im, 34, 24, (150, 120, 190, 255))            # el objeto, en morado
    slot(im, 34, 48, (70, 90, 170, 255))              # el lapislázuli, en azul
    # panel donde se escribe el encantamiento
    hundido(im, 56, 15, 171, 48, (34, 26, 48, 255))
    # unas runas tenues de adorno
    for i, x in enumerate(range(74, 154, 6)):
        im.putpixel((x, 31), (70, 52, 96, 255))
        im.putpixel((x + 1, 30 + (i % 2)), (70, 52, 96, 255))
    im.save(BASE + 'encantadora.png')


def clonadora():
    im = base()
    slot(im, 56, 35, (120, 170, 120, 255))            # la jaula, en verde
    flecha(im, 80, 35)
    # ventana con la silueta de un bicho
    hundido(im, 110, 17, 160, 68, (24, 40, 30, 255))
    sil = ["..XXXX..", "..XXXX..", "..XXXX..", "...XX...", ".XXXXXX.", "X.XXXX.X", "X.XXXX.X", "..XXXX..",
           "..X..X..", "..X..X..", "..X..X.."]
    for j, row in enumerate(sil):
        for i, ch in enumerate(row):
            if ch == 'X':
                for a in range(3):
                    for b in range(3):
                        im.putpixel((123 + i * 3 + a, 26 + j * 3 + b), (60, 110, 70, 255))
    im.save(BASE + 'clonadora.png')


def fermentador():
    im = base()
    slot(im, 56, 35, (150, 175, 110, 255))            # las plantas, en verde
    flecha(im, 80, 35)
    hundido(im, 116, 17, 133, 68, (40, 40, 30, 255))  # el depósito (TipoGui.tanque)
    for y in range(22, 66, 8):
        for x in range(128, 132):
            im.putpixel((x, y), (90, 90, 80, 255))
    im.save(BASE + 'fermentador.png')


if __name__ == '__main__':
    encantadora(); clonadora(); fermentador()

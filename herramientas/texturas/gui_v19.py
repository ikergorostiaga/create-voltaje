"""Fondos de pantalla de la v0.19: ventilador, prensa y mezcladora eléctricos, rompedor, colocador y papelera.
python3 gui_v19.py  (después: python3 herramientas/texturas/gui_progreso.py desde la raíz del repo)"""
from PIL import Image
from gui_v10 import BASE, base, slot, flecha, rejilla, D, W, G, P, K
from gui_v13 import hundido

NARANJA = (220, 150, 90, 255)
CIAN = (120, 190, 200, 255)
ROJO = (200, 120, 120, 255)
AZUL = (130, 160, 200, 255)


def tres_por_tres(nombre, entrada_col=None, tanque=False, modo=False):
    im = base()
    for (x, y) in rejilla(30):
        slot(im, x, y, entrada_col)
    if modo:
        hundido(im, 86, 17, 113, 31, (150, 150, 150, 255))   # el modo del ventilador
    flecha(im, 88, 35)
    if tanque:
        hundido(im, 89, 54, 112, 69, (55, 55, 60, 255))     # depósito de líquido
    for (x, y) in rejilla(116):
        slot(im, x, y)
    im.save(BASE + nombre + '.png')


def rompedor():
    im = base()
    slot(im, 44, 35, NARANJA)                               # la herramienta
    # pico dibujado debajo de la herramienta
    for i in range(9):
        im.putpixel((40 + i, 58 + abs(i - 4) // 2), (170, 175, 185, 255))
        im.putpixel((40 + i, 59 + abs(i - 4) // 2), (120, 125, 135, 255))
    for y in range(59, 70):
        im.putpixel((44, y), (150, 100, 50, 255)); im.putpixel((45, y), (110, 70, 35, 255))
    for (x, y) in rejilla(98):
        slot(im, x, y)
    im.save(BASE + 'rompedor_bloques.png')


def colocador():
    im = base()
    for (x, y) in rejilla(62):
        slot(im, x, y, CIAN)
    im.save(BASE + 'colocador_bloques.png')


def papelera():
    im = base()
    slot(im, 80, 35, ROJO)                                  # el filtro
    # papelera dibujada a la izquierda
    for y in range(30, 56):
        ancho = 9 - (y - 30) // 8
        for x in range(56 - ancho, 56 + ancho):
            borde = x in (56 - ancho, 56 + ancho - 1) or y in (30, 55) or (x - 56) % 4 == 0
            im.putpixel((x - 20, y), (90, 90, 95, 255) if borde else (140, 140, 148, 255))
    im.save(BASE + 'papelera_electrica.png')


if __name__ == '__main__':
    tres_por_tres('ventilador_electrico', CIAN, modo=True)
    tres_por_tres('prensa_electrica', NARANJA)
    tres_por_tres('mezcladora_electrica', AZUL, tanque=True)
    rompedor(); colocador(); papelera()
    print('ok')

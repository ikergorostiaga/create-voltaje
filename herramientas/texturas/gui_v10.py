"""Fondos de pantalla de la v0.10 (parten de trituradora.png). python3 gui_v10.py"""
from PIL import Image
BASE = '/home/user/create-voltaje/src/main/resources/assets/voltaje/textures/gui/'
P = (198, 198, 198, 255); D = (55, 55, 55, 255); G = (139, 139, 139, 255); W = (255, 255, 255, 255); DD = (85, 85, 85, 255)
K = (0, 0, 0, 255)


def slot(im, x, y, fondo=G):
    # x,y = posición del objeto (como en TipoGui); el hueco empieza en x-1,y-1
    x0, y0 = x - 1, y - 1; n = 18
    for i in range(n):
        for j in range(n):
            c = fondo
            if i == 0 or j == 0: c = D
            if i == n - 1 or j == n - 1: c = W
            if (i == n - 1 and j == 0) or (i == 0 and j == n - 1): c = G
            im.putpixel((x0 + i, y0 + j), c)


def flecha(im, x, y, largo=22):
    for i in range(0, largo - 7):
        for j in range(6, 9): im.putpixel((x + i, y + j), DD)
    for k in range(7):
        for j in range(-k, k + 1): im.putpixel((x + largo - 1 - k, y + 7 + j), DD)


def base(energia=True):
    im = Image.open(BASE + 'trituradora.png').convert('RGBA')
    x0 = 24 if energia else 7
    for x in range(x0, 170):
        for y in range(15, 78): im.putpixel((x, y), P)
    return im


def rejilla(x): return [(x + 18 * c, 17 + 18 * r) for r in range(3) for c in range(3)]


def enriquecedora():
    im = base()
    for (x, y) in ((56, 35), (116, 35), (134, 35)): slot(im, x, y)
    flecha(im, 80, 35)
    im.save(BASE + 'enriquecedora.png')


def matadero():
    im = base()
    for (x, y) in rejilla(62): slot(im, x, y)
    im.save(BASE + 'matadero.png')


def autocrafteo():
    im = base()
    receta = (160, 170, 190, 255)
    for (x, y) in rejilla(30): slot(im, x, y, receta)
    for (x, y) in rejilla(116): slot(im, x, y)
    slot(im, 94, 35)
    # flechitas: receta -> resultado <- ingredientes
    for j in range(-3, 4):
        for i in range(0, 4 - abs(j)):
            im.putpixel((86 + i, 43 + j), DD)
            im.putpixel((114 - i, 43 + j), DD)
    im.save(BASE + 'autocrafteo.png')


def almacen():
    """176+18 de ancho (barra de desplazamiento) x 222 de alto. Rejilla 9x6 en (8,18), inventario en 140/198."""
    src = Image.open(BASE + 'trituradora.png').convert('RGBA')
    W_, H_ = 194, 222
    im = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    def col_borde(y_src):
        return [src.getpixel((x, y_src)) for x in range(176)]
    # cuerpo: estirar la trituradora a 194 de ancho (copiando la parte central)
    def fila(y_dst, y_src):
        row = col_borde(y_src)
        for x in range(W_):
            if x < 170:
                c = row[x]
            else:
                c = row[x - (W_ - 176)]
            im.putpixel((x, y_dst), c)
    for y in range(0, 4): fila(y, y)
    for y in range(4, H_ - 4): fila(y, 40)
    for y in range(H_ - 4, H_): fila(y, 166 - (H_ - y))
    # parte de abajo: inventario del jugador (trituradora: 84/142 -> aquí 140/198)
    for y in range(76, 166 - 4):
        for x in range(4, 172):
            im.putpixel((x, y + 56), src.getpixel((x, y)))
    for x in range(4, 172):
        for y in range(4, 132): im.putpixel((x, y), P)
    for x in range(172, W_ - 4):
        for y in range(4, H_ - 4): im.putpixel((x, y), P)
    # rejilla del almacén (fondo oscuro)
    for c in range(9):
        for r in range(6):
            x0, y0 = 8 + c * 18, 18 + r * 18
            for i in range(18):
                for j in range(18):
                    col = (60, 63, 70, 255)
                    if i == 0 or j == 0: col = (32, 34, 38, 255)
                    if i == 17 or j == 17: col = (120, 124, 132, 255)
                    im.putpixel((x0 + i, y0 + j), col)
    # carril de la barra de desplazamiento
    for x in range(174, 188):
        for y in range(18, 126):
            col = (60, 63, 70, 255)
            if x == 174 or y == 18: col = D
            if x == 187 or y == 125: col = W
            im.putpixel((x, y), col)
    # caja del buscador
    for x in range(97, 188):
        for y in range(3, 16):
            col = K
            if x == 97 or y == 3: col = D
            if x == 187 or y == 15: col = W
            if 98 <= x <= 186 and 4 <= y <= 14: col = (20, 20, 24, 255)
            im.putpixel((x, y), col)
    im.save(BASE + 'almacen.png')


if __name__ == '__main__':
    enriquecedora(); matadero(); autocrafteo(); almacen()

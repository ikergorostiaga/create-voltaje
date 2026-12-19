"""Dibujos de progreso de las pantallas (v0.14.2).

Antes la flecha se rellenaba con un rectángulo naranja que no tenía la forma de la flecha
(la punta se quedaba gris y la barra se salía por debajo). Ahora cada pantalla lleva, fuera
de la parte visible (x >= 180), una copia naranja de su propia flecha, y VoltajeScreen va
enseñando trozos de esa copia de izquierda a derecha. Igual con la llama del generador:
hueco gris con forma de llama y la llama encendida al lado, que se dibuja de abajo arriba.

Hay que volver a ejecutarlo si se rehace alguna pantalla con gui_*.py.
Uso: python3 herramientas/texturas/gui_progreso.py
"""
from PIL import Image

G = 'src/main/resources/assets/voltaje/textures/gui/'
# (pantalla, x, y) de la flecha, igual que en TipoGui.java
FLECHAS = [('horno_electrico', 80, 35), ('trituradora', 66, 35), ('enriquecedora', 80, 35),
           ('invernadero', 68, 35), ('reciclador', 66, 35), ('horno_arco', 80, 35),
           ('congelador', 66, 35), ('replicador', 80, 35), ('clonadora', 80, 35),
           ('fermentador', 80, 35), ('impresora_3d', 100, 44), ('superordenador', 80, 35),
           ('reparador', 80, 35), ('generador_bloques', 72, 35), ('alquimista', 89, 53),
           ('pescador', 66, 35), ('desencantador', 68, 35), ('comerciante', 89, 44),
           ('yunque_electrico', 80, 35), ('hormigonera', 88, 35), ('compactador', 88, 35),
           ('ventilador_electrico', 88, 35), ('prensa_electrica', 88, 35), ('mezcladora_electrica', 88, 35)]
FLECHA_U, FLECHA_V, FW, FH = 180, 0, 26, 17
LLAMA_U, LLAMA_V = 180, 20

NARANJA = (255, 165, 48, 255)
CLARO = (255, 214, 130, 255)
OSCURO = (214, 118, 22, 255)
NADA = (0, 0, 0, 0)


def flecha(nombre, x0, y0):
    im = Image.open(G + nombre + '.png').convert('RGBA')
    color = im.getpixel((x0 + 1, y0 + 7))
    dentro = {(x, y) for x in range(FW) for y in range(FH) if im.getpixel((x0 + x, y0 + y)) == color}
    for x in range(FW):
        for y in range(FH):
            c = NADA
            if (x, y) in dentro:
                c = NARANJA
                if (x, y - 1) not in dentro:
                    c = CLARO
                elif (x, y + 1) not in dentro:
                    c = OSCURO
            im.putpixel((FLECHA_U + x, FLECHA_V + y), c)
    im.save(G + nombre + '.png')
    return max(x for x, _ in dentro) + 1


# Llama de 14x14, ancha abajo y con la punta un poco torcida
LLAMA = [
    "......#.......",
    "......##......",
    ".....###......",
    ".....####.....",
    "....#####.....",
    "....######.#..",
    "...#########..",
    "...##########.",
    "..###########.",
    ".############.",
    ".#############",
    ".#############",
    "..###########.",
    "...########...",
]
FONDO_GRIS = (139, 139, 139, 255)
PANEL = (198, 198, 198, 255)
FUEGO = [(255, 138, 30, 255), (255, 186, 60, 255), (255, 228, 112, 255), (255, 250, 200, 255)]


def llama(nombre, x0, y0):
    im = Image.open(G + nombre + '.png').convert('RGBA')
    llena = {(x, y) for y, fila in enumerate(LLAMA) for x, ch in enumerate(fila) if ch == '#'}

    def borde(x, y):
        return sum((x + dx, y + dy) not in llena for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) )

    for x in range(14):
        for y in range(14):
            # el hueco gris de la pantalla
            im.putpixel((x0 + x, y0 + y), FONDO_GRIS if (x, y) in llena else PANEL)
            # la llama encendida: más clara cuanto más dentro y más abajo
            if (x, y) not in llena:
                im.putpixel((LLAMA_U + x, LLAMA_V + y), NADA)
                continue
            hondo = 0
            while all((x + dx * k, y + dy * k) in llena for k in range(1, hondo + 2) for dx, dy in ((1, 0), (-1, 0), (0, -1))):
                hondo += 1
            nivel = min(3, hondo + (1 if y >= 9 else 0)) if hondo > 0 else 0
            im.putpixel((LLAMA_U + x, LLAMA_V + y), FUEGO[nivel])
    im.save(G + nombre + '.png')


if __name__ == '__main__':
    for n, x, y in FLECHAS:
        print(n, 'flecha de', flecha(n, x, y), 'px')
    llama('generador_combustion', 81, 35)
    print('generador_combustion llama')

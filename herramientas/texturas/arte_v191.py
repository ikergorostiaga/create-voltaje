"""Texturas y modelos de la v0.19.1: el patinete eléctrico nuevo (tabla, manillar que gira y ruedas redondas).
    python3 arte_v191.py
"""
from px import *
from geo import *
from arte_maq import V
from arte_v11 import dist
from piezas import pieza, rueda, giro


def patinete_texturas():
    # chasis: acero oscuro satinado con el canto claro
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 4 + (1 if y < 2 else 0) - (1 if y > 12 else 0) + (1 if h2(x, y, 31) > 0.93 else 0)))
    save(t, 'patinete_chasis')
    # tubo: aluminio con brillo a lo largo
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, (7, 9, 11, 9, 8, 7)[x % 6] - (1 if y % 8 == 7 else 0)))
    save(t, 'patinete_tubo')
    # lija de la tabla: 6 de ancho x 15 de largo, con rayas de aviso detrás y el rayo de Voltaje
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x, y, 77)
            t.px(x, y, R(RUBBER, 2 + (1 if n > 0.6 else 0) + (1 if n > 0.9 else 0)))
    for y in range(16):
        t.px(0, y, R(STEEL, 6)); t.px(5, y, R(STEEL, 5))
    for y in (0, 1, 13, 14):
        for x in range(1, 5):
            t.px(x, y, R(HAZ, 5) if (x + y) % 4 < 2 else R(RUBBER, 1))
    for (x, y) in ((3, 4), (2, 5), (3, 5), (2, 6), (1, 7), (2, 7), (3, 7), (4, 7), (3, 8), (2, 9), (3, 9), (2, 10)):
        t.px(x, y, R(CYAN, 7))
    save(t, 'patinete_lija')
    # puños de goma con anillos
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 5 if x % 2 == 0 else 2))
    save(t, 'patinete_goma')
    # rueda: goma, llanta clara y radios; fuera del círculo, transparente
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            ang = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
            if d > 8.05:
                continue
            if d > 5.6:
                c = R(RUBBER, 3 if d > 7 else 1)
            elif d > 4.6:
                c = R(STEEL, 11)
            elif d < 1.7:
                c = R(BRASS, 7)
            else:
                c = R(STEEL, 9) if math.cos(ang * 5) > 0.45 else R(STEEL, 2)
            t.px(x, y, c)
    save(t, 'patinete_rueda')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 1 if y % 2 == 0 and x % 2 == 0 else 3))
    save(t, 'patinete_banda')
    # luces: columna 0-3 azul (tira), 4-7 blanca (faro), 8-11 roja (piloto), 12-15 amarilla
    t = Tex()
    for y in range(16):
        for x in range(16):
            c = (R(CYAN, 8 if y % 4 else 9), (255, 250, 224, 255), R(RED, 6), R(AMBER, 7))[x // 4]
            t.px(x, y, c)
    save(t, 'patinete_luz')
    # pantalla del manillar: batería y velocidad
    t = Tex()
    t.rect(0, 0, 15, 15, (8, 18, 24, 255))
    t.border(0, 0, 15, 15, R(STEEL, 2))
    for i in range(4):
        t.rect(2 + i * 3, 10, 3 + i * 3, 13, R(GREEN, 7) if i < 3 else R(GREEN, 3))
    for (x, y) in ((2, 2), (3, 2), (4, 2), (4, 3), (4, 4), (3, 5), (2, 5), (4, 6), (4, 7), (3, 8), (2, 8),
                   (7, 2), (8, 2), (9, 2), (7, 3), (7, 4), (7, 5), (8, 5), (9, 5), (9, 6), (9, 7), (8, 8), (7, 8)):
        t.px(x, y, R(CYAN, 9))
    t.rect(11, 6, 13, 7, R(CYAN, 5))
    save(t, 'patinete_pantalla')


TX = {'particle': V('patinete_chasis'), 'c': V('patinete_chasis'), 't': V('patinete_tubo'), 'l': V('patinete_lija'),
      'g': V('patinete_goma'), 'r': V('patinete_rueda'), 'b': V('patinete_banda'), 'z': V('patinete_luz'),
      'p': V('patinete_pantalla'), 'o': 'create:block/brass_block'}


def build_patinete():
    patinete_texturas()
    luz = lambda col, w, h: fc('#z', uv=[col * 4, 0, col * 4 + min(4, w), min(16, h)], glow=True)
    # mira hacia +z (sur). La tabla y la rueda de atrás; la de delante va con el manillar
    els = [
        pieza((5, 2.6, -0.5), (11, 4.2, 14.5), '#c'),
        pieza((5.2, 4.2, -0.3), (10.8, 4.5, 14.3), '#c', up=fc('#l', uv=[0, 0, 6, 15])),
        pieza((5.8, 1.9, 2.5), (10.2, 2.6, 11.5), '#t'),
        # tira de luz a los lados
        box((4.9, 3.2, 1), (11.1, 3.7, 13), {'east': luz(0, 4, 0.5), 'west': luz(0, 4, 0.5)}),
        # cuello que sube hasta la dirección
        pieza((6.8, 3, 13.4), (9.2, 5, 19), '#c', rot=giro('x', -45, (8, 3.5, 14))),
        # horquilla, guardabarros y piloto de atrás
        pieza((5.9, 2.4, -4.2), (6.7, 3.8, 0), '#t'), pieza((9.3, 2.4, -4.2), (10.1, 3.8, 0), '#t'),
        pieza((6.7, 6.3, -5.4), (9.3, 6.8, -0.4), '#c'),
        pieza((6.7, 4.2, -0.9), (9.3, 6.8, -0.4), '#c'),
        pieza((6.7, 5.0, -7.2), (9.3, 5.5, -4.6), '#c', rot=giro('x', -22.5, (8, 6.5, -5.4))),
        pieza((7, 5.6, -6.6), (9, 6.6, -6.1), '#c', north=luz(2, 2, 1)),
        # caballete
        pieza((5, 0.9, 4), (5.6, 2.6, 4.8), '#t'),
    ]
    model('patinete', block_model(TX, els, render_type='minecraft:cutout'))
    model('patinete_rueda', block_model(TX, rueda(8, 3, 8, 3, 2, '#r', '#b')
                                        + [pieza((6.4, 2.5, 7.5), (9.6, 3.5, 8.5), '#o')], render_type='minecraft:cutout'))
    # lo que gira con el manillar. El eje de la rueda de delante está en (8, 3, 8)
    els = [
        pieza((5.9, 2.2, 7.3), (6.7, 7.2, 8.7), '#t'), pieza((9.3, 2.2, 7.3), (10.1, 7.2, 8.7), '#t'),
        pieza((5.9, 6.6, 6.2), (10.1, 7.4, 10.2), '#c'),
        pieza((6.7, 5.9, 10), (9.3, 6.5, 12), '#c', rot=giro('x', 22.5, (8, 7, 10))),
        # la articulación para plegarlo, el tubo y su abrazadera
        pieza((6.8, 7.4, 6.8), (9.2, 9.6, 9.2), '#o'),
        pieza((7.2, 9.6, 7.2), (8.8, 18, 8.8), '#t'),
        pieza((6.9, 13, 6.9), (9.1, 13.8, 9.1), '#c'),
        # faro
        pieza((7, 15, 8.8), (9, 17, 9.8), '#c', south=luz(1, 2, 2)),
        # manillar, puños, manetas y pantalla
        pieza((1.5, 18, 7.4), (14.5, 19.2, 8.6), '#t'),
        pieza((-0.5, 17.8, 7.2), (3.5, 19.4, 8.8), '#g'), pieza((12.5, 17.8, 7.2), (16.5, 19.4, 8.8), '#g'),
        pieza((3.5, 17.9, 7.3), (4.1, 19.3, 8.7), '#o'), pieza((11.9, 17.9, 7.3), (12.5, 19.3, 8.7), '#o'),
        pieza((1.4, 18.3, 9.4), (4.6, 18.8, 9.8), '#c'), pieza((11.4, 18.3, 9.4), (14.6, 18.8, 9.8), '#c'),
        pieza((4.1, 18.3, 8.6), (4.6, 18.8, 9.4), '#c'), pieza((11.4, 18.3, 8.6), (11.9, 18.8, 9.4), '#c'),
        pieza((6.2, 19.2, 6.4), (9.8, 19.9, 9.2), '#c', up=fc('#p', uv=[0, 0, 16, 16], glow=True, rot=180)),
    ]
    model('patinete_manillar', block_model(TX, els, render_type='minecraft:cutout'))


if __name__ == '__main__':
    build_patinete()
    print('hecho')

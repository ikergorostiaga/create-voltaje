"""Texturas y modelos de Voltaje: Defensa 0.3.0. Mismo estilo que lo demás: acero, paneles hundidos, brillos.
    python3 arte_defensa_v3.py
"""
from arte_defensa import *
from arte_defensa_v2 import *
from piezas import pieza, rueda, giro


# ====================================================================== mecha y tanque
def plancha(r, base, seed, rayas=False):
    """Plancha de blindaje: canto claro, tornillos en las esquinas, juntas y algún arañazo."""
    t = metal(r, base, seed)
    t.border(0, 0, 15, 15, R(r, base + 3), R(r, base - 2))
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        bolt(t, x, y, STEEL, 8)
    t.hline(1, 14, 8, R(r, base - 2)); t.hline(1, 14, 9, R(r, base + 1))
    for i in range(5):
        x, y = int(h2(i, 1, seed) * 11) + 2, int(h2(i, 2, seed) * 11) + 2
        t.px(x, y, R(r, base + 3)); t.px(x + 1, y + 1, R(r, base + 2))
    if rayas:
        for y in range(4, 8):
            for x in range(5, 11):
                t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(GRAPH, 1))
    return t


def camu_acero():
    """Camuflaje de manchas en verde y gris, para el tanque."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2((x + (y // 3)) // 3, y // 3, 1201) * 0.7 + h2(x // 2, y // 2, 1202) * 0.3
            r, k = (OLIVA, 5) if n < 0.42 else (OLIVA, 3) if n < 0.66 else (GRAPH, 5)
            t.px(x, y, R(r, k + (1 if h2(x, y, 1203) > 0.92 else 0)))
    t.border(0, 0, 15, 15, R(OLIVA, 7), R(OLIVA, 2))
    return t


def oruga_tex():
    """Los eslabones: la textura corre a lo largo (hacia abajo en la imagen) para que parezca que anda."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = (1, 5, 6, 3)[y % 4]
            t.px(x, y, R(GRAPH, k + (1 if x in (3, 12) else 0) - (2 if x in (0, 15) else 0)))
            if y % 4 in (1, 2) and x in (7, 8):
                t.px(x, y, R(STEEL, 6 if y % 4 == 1 else 4))
    return t


def rueda_tanque():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d > 8.05:
                continue
            ang = math.atan2(y - 7.5, x - 7.5)
            c = R(RUBBER, 2) if d > 6.6 else R(OLIVA, 7) if d > 5.8 else R(STEEL, 9) if d < 1.6 else R(STEEL, 3) if d < 2.6 else R(OLIVA, 5)
            if 3.4 < d < 5.2 and math.cos(ang * 6) > 0.6:
                c = R(GRAPH, 1)
            t.px(x, y, c)
    return t


def cristal_cabina():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, (120, 220, 235, 70 if (x + y) % 9 else 130))
    t.border(0, 0, 15, 15, (160, 240, 250, 190))
    return t


def panel_mandos():
    """El salpicadero: dos pantallas y luces."""
    t = metal(GRAPH, 3, 1210)
    t.rect(1, 2, 6, 7, (6, 20, 26, 255)); t.rect(9, 2, 14, 7, (6, 20, 26, 255))
    for i, a in enumerate((2, 4, 3, 5, 2)):
        t.vline(2 + i, 7 - a, 6, R(CYAN, 8))
    for x, y in ((10, 5), (11, 4), (12, 4), (13, 3), (11, 6)):
        t.px(x, y, R(GREEN, 8))
    for i, r in enumerate((RED, AMBER, GREEN, CYAN, AMBER, RED)):
        t.rect(2 + i * 2, 10, 2 + i * 2, 11, R(r, 7))
    t.hline(1, 14, 14, R(STEEL, 6))
    return t


def tubos_cohete():
    """Boca del lanzacohetes: seis tubos con la punta roja asomando."""
    t = metal(GRAPH, 4, 1212)
    for i in range(3):
        for j in range(2):
            x, y = 1 + i * 5, 2 + j * 7
            t.rect(x, y, x + 3, y + 4, R(GRAPH, 0))
            t.rect(x + 1, y + 1, x + 2, y + 3, R(RED, 5)); t.px(x + 1, y + 1, R(RED, 8))
            t.hline(x, x + 3, y - 1, R(STEEL, 7))
    return t


VEH = {'blin': 'vehiculo_blindaje', 'osc': 'vehiculo_oscuro', 'aviso': 'aviso', 'graf': 'grafito', 'acero': 'acero', 'aosc': 'acero_oscuro',
       'tubo': 'tubo', 'tubo_a': 'tubo_acero', 'boca': 'boca', 'mandos': 'vehiculo_mandos', 'cristal': 'vehiculo_cristal', 'cian': 'luz_cian',
       'roja': 'luz_roja', 'cohetes': 'vehiculo_cohetes', 'cuero': 'cuero', 'camu': 'vehiculo_camuflaje', 'rueda': 'vehiculo_rueda',
       'banda': 'vehiculo_banda', 'faro': 'vehiculo_faro', 'laton': 'create:block/brass_block', 'particle': 'vehiculo_blindaje'}


def rueda2(cx, cy, cz, r, ancho, lado='#rueda', banda='#banda'):
    return rueda(cx, cy, cz, r, ancho, lado, banda)


def build_vehiculos_tex():
    save(plancha(OLIVA, 6, 1200, rayas=False), 'vehiculo_blindaje'); save(plancha(GRAPH, 5, 1204), 'vehiculo_oscuro')
    save(camu_acero(), 'vehiculo_camuflaje'); save(oruga_tex(), 'vehiculo_oruga'); save(rueda_tanque(), 'vehiculo_rueda')
    save(cristal_cabina(), 'vehiculo_cristal'); save(panel_mandos(), 'vehiculo_mandos'); save(tubos_cohete(), 'vehiculo_cohetes')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 1 if (x + y) % 3 == 0 else 3))
    save(t, 'vehiculo_banda')
    t = Tex(); t.rect(0, 0, 15, 15, (255, 246, 214, 255)); t.border(0, 0, 15, 15, (255, 224, 150, 255)); save(t, 'vehiculo_faro')


def build_mecha():
    """Medidas (en píxeles, el suelo es el 0): cadera a 24, cabina de 22 a 56. Cada pieza lleva su articulación en (8, 8, 8)."""
    g = 1
    # --- muslo: de la cadera (8, 8, 8) hacia abajo 12
    els = [pieza((5.6, 5.6, 5.6), (10.4, 10.4, 10.4), '#acero'), pieza((5, 6.6, 6.6), (11, 9.4, 9.4), '#laton'),
           pieza((5.4, -3.4, 5.4), (10.6, 6.4, 10.8), '#blin'), pieza((5, -1, 10.4), (11, 5, 11.6), '#osc'),
           pieza((6.6, -4.4, 6.6), (9.4, 9, 9.4), '#graf'), pieza((4.8, 0.6, 6.4), (5.4, 3.4, 9.8), '#tubo_a'), pieza((10.6, 0.6, 6.4), (11.2, 3.4, 9.8), '#tubo_a')]
    modelo('mecha_muslo', VEH, els)
    # --- espinilla y pie: rodilla en (8, 8, 8), el suelo 12 más abajo
    els = [pieza((5.8, 6, 6), (10.2, 10, 10), '#acero'), pieza((5.2, 7, 7), (10.8, 9, 9), '#laton'),
           pieza((5.6, -1.6, 6.2), (10.4, 6.6, 10.4), '#blin'), pieza((5.2, 1, 10), (10.8, 9.6, 11.4), '#osc'),
           pieza((6.4, -2, 3.4), (7.6, 6, 4.6), '#tubo_a', rot=giro('x', 22.5, (7, 2, 4))), pieza((8.4, -2, 3.4), (9.6, 6, 4.6), '#tubo_a', rot=giro('x', 22.5, (9, 2, 4))),
           pieza((4, -4, 3.4), (12, -1.4, 13), '#osc'), pieza((4.4, -1.4, 5), (11.6, 0, 11.6), '#blin'),
           pieza((4, -4, 13), (6.4, -2, 16), '#acero'), pieza((6.9, -4, 13), (9.1, -2, 16.4), '#acero'), pieza((9.6, -4, 13), (12, -2, 16), '#acero'),
           pieza((5.6, -4, 1.4), (10.4, -2.2, 3.4), '#acero'), pieza((4, -3, 5), (4.02, -2, 11), '#aviso')]
    modelo('mecha_pierna', VEH, els)
    # --- cuerpo: su suelo (y = 0) está a 19 píxeles del suelo de verdad; el piloto se sienta a 11,4
    c = []
    # cadera y cintura
    c += [pieza((1.4, 2.6, 4.6), (14.6, 7.2, 11.4), '#osc'), pieza((4, 7.2, 4), (12, 9.4, 12), '#tubo'), pieza((5, 1.6, 5), (11, 2.6, 11), '#graf')]
    # bañera: suelo, laterales, morro
    c += [pieza((-4, 9.4, -4), (20, 11.4, 19), '#osc'),
          pieza((-4.6, 11.4, -4), (-2.6, 21, 16), '#blin'), pieza((18.6, 11.4, -4), (20.6, 21, 16), '#blin'),
          pieza((-4, 11.4, 16), (20, 18.4, 19), '#blin'), pieza((-3, 18.4, 15), (19, 20, 18), '#osc'),
          pieza((-2, 13, 19), (4, 16.4, 20), '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)),
          pieza((12, 13, 19), (18, 16.4, 20), '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)),
          pieza((5, 11.6, 19), (11, 17.4, 19.8), '#aviso')]
    # espalda: el motor, con escapes y rejilla
    c += [pieza((-4, 9.4, -7), (20, 30, -4), '#osc'), pieza((-2, 15, -12), (18, 28, -7), '#blin'),
          pieza((0, 17, -12.6), (7, 26, -12), '#graf'), pieza((9, 17, -12.6), (16, 26, -12), '#graf'),
          pieza((7.4, 16, -12.8), (8.6, 27, -12), '#cian', brillo='todo')]
    for y in (18.4, 20.6, 22.8):
        c += [pieza((0.6, y, -12.9), (6.4, y + 0.9, -12.6), '#acero'), pieza((9.6, y, -12.9), (15.4, y + 0.9, -12.6), '#acero')]
    c += [pieza((-1, 28, -11), (2, 32, -8), '#tubo_a'), pieza((14, 28, -11), (17, 32, -8), '#tubo_a')]
    # asiento y salpicadero
    c += [pieza((4, 11.4, -1), (12, 12, 7), '#cuero'), pieza((4, 11.4, -3), (12, 23, -1), '#cuero'),
          pieza((1, 16.6, 12.6), (15, 19.4, 15), '#graf', up=fc('#mandos', uv=[0, 0, 16, 16], glow=True), north=fc('#mandos', uv=[0, 0, 16, 16], glow=True)),
          pieza((-0.6, 11.4, 8), (0.8, 19, 9.4), '#graf'), pieza((15.2, 11.4, 8), (16.6, 19, 9.4), '#graf'), pieza((-0.8, 19, 7.8), (1, 20.4, 9.6), '#roja'), pieza((15, 19, 7.8), (16.8, 20.4, 9.6), '#roja')]
    # jaula: pilares y techo
    c += [pieza((-4.6, 21, 14), (-2.9, 31, 15.8), '#osc'), pieza((18.9, 21, 14), (20.6, 31, 15.8), '#osc'),
          pieza((-4.6, 21, -4), (-2.9, 31, -2), '#osc'), pieza((18.9, 21, -4), (20.6, 31, -2), '#osc'),
          pieza((-4.8, 30, -7), (20.8, 31.9, 16), '#blin'),
          pieza((1, 31.2, 16), (15, 31.8, 16.6), '#cian', brillo='todo')]
    # hombros
    c += [pieza((-8, 18.6, 3), (-4.6, 24, 11), '#osc'), pieza((20.6, 18.6, 3), (24, 24, 11), '#osc'),
          pieza((-9, 23.4, 1), (-2.8, 26, 13), '#blin', rot=giro('z', 22.5, (-4, 24, 7))), pieza((18.8, 23.4, 1), (25, 26, 13), '#blin', rot=giro('z', -22.5, (20, 24, 7)))]
    modelo('mecha_cuerpo', VEH, c)
    # --- brazo de la ametralladora: el hombro en (8, 8, 8), apunta al sur (+z)
    els = [pieza((5, 5, 5), (11, 11, 11), '#acero'), pieza((4.4, 4, 10), (11.6, 12, 20), '#blin'), pieza((5, 3, 11), (11, 4, 19), '#osc'),
           pieza((11.6, 5, 12), (13.6, 10.6, 18), '#camu'), pieza((5.2, 12, 11), (10.8, 13, 18), '#osc'), pieza((4.2, 7, 12), (4.4, 9, 18), '#cian', brillo='todo'),
           pieza((5.4, 5.4, 20), (10.6, 10.6, 21.4), '#graf')]
    modelo('mecha_ametralladora', VEH, els)
    els = []
    for x, y in ((6.3, 6.3), (8.5, 6.3), (6.3, 8.5), (8.5, 8.5)):
        els.append(pieza((x, y, 21.2), (x + 1.2, y + 1.2, 31), '#tubo_a', south=fc('#boca', uv=[2, 2, 14, 14])))
    els += [pieza((5.8, 5.8, 24), (10.2, 10.2, 25), '#acero'), pieza((5.8, 5.8, 29), (10.2, 10.2, 30), '#acero')]
    modelo('mecha_canones', VEH, els)
    # --- brazo de los cohetes
    els = [pieza((5, 5, 5), (11, 11, 11), '#acero'), pieza((3.6, 3.4, 9), (12.4, 12.6, 21), '#blin', south=fc('#cohetes', uv=[0, 0, 16, 16])),
           pieza((3, 11.6, 10), (13, 13.4, 20), '#osc'), pieza((3, 2.6, 10), (13, 4.4, 20), '#osc'), pieza((3.4, 6, 11), (3.6, 10, 19), '#aviso'), pieza((12.4, 6, 11), (12.6, 10, 19), '#aviso'),
           pieza((4.4, 4.2, 7.4), (11.6, 11.8, 9), '#graf')]
    modelo('mecha_cohetes', VEH, els)


def build_tanque():
    """El casco mide 34 x 44 píxeles. (8, 0, 8) es el centro del suelo; mira al sur (+z)."""
    c = []
    # bajos y casco
    c += [pieza((-3, 5, -12), (19, 12, 26), '#osc'), pieza((-3, 12, -12), (19, 16, 22), '#camu'),
          pieza((-3, 8, 22), (19, 16.2, 24.6), '#camu', rot=giro('x', -22.5, (8, 16, 22))),
          pieza((-3, 5, 24), (19, 10, 27), '#blin'), pieza((-2.4, 6, 27), (18.4, 7.4, 27.8), '#aviso')]
    # guardabarros con cajas
    for x0, x1 in ((-9.6, -3), (19, 25.6)):
        c += [pieza((x0, 13, -14), (x1, 14.2, 26), '#blin'), pieza((x0, 11.6, 25), (x1, 14.2, 27), '#osc'), pieza((x0, 11.6, -15), (x1, 14.2, -13), '#osc'),
              pieza((x0 + 1, 14.2, -9), (x1 - 1, 17, -2), '#camu'), pieza((x0 + 1, 14.2, 0), (x1 - 1, 16.2, 6), '#blin')]
    # faldones
    c += [pieza((-9.8, 9, -11), (-9.2, 13, 23), '#blin'), pieza((25.2, 9, -11), (25.8, 13, 23), '#blin')]
    # faros, visor del centro y rejilla del motor
    c += [pieza((-1.6, 11, 25), (2, 13.6, 27.4), '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)), pieza((14, 11, 25), (17.6, 13.6, 27.4), '#osc', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)),
          # el visor, en el centro y por debajo del cañón
          pieza((3.4, 11, 21), (12.6, 16, 26), '#blin'), pieza((2.8, 16, 20), (13.2, 17, 26.8), '#osc'), pieza((4.4, 13.6, 26), (11.6, 14.8, 26.2), '#cian', brillo='todo')]
    for z in (-11, -9, -7, -5):
        c.append(pieza((-1, 16, z), (17, 16.8, z + 1), '#graf'))
    c += [pieza((-2.6, 13, -15), (0.4, 16, -12), '#tubo_a', north=fc('#boca', uv=[2, 2, 14, 14])), pieza((15.6, 13, -15), (18.6, 16, -12), '#tubo_a', north=fc('#boca', uv=[2, 2, 14, 14])),
          pieza((2, 7, -12.6), (14, 11, -12), '#graf'), pieza((-3, 14, -12.4), (-1, 15, -12), '#roja', brillo='todo')]
    modelo('tanque_casco', VEH, c)
    # las ruedas y los eslabones los coloca TanqueRenderer
    modelo('tanque_rueda', VEH, rueda2(8, 8, 8, 4, 4.6)); modelo('tanque_rueda_chica', VEH, rueda2(8, 8, 8, 3.4, 4.6))
    # la torre: eje en (8, 0, 8); el cañón gira en (8, 4.5, 14)
    t = [pieza((-1.4, 0, -3), (17.4, 8, 15), '#camu'), pieza((1, 0, 15), (15, 7.4, 18), '#blin'), pieza((-3.4, 1, -1), (-1.4, 7, 12), '#blin'),
         pieza((17.4, 1, -1), (19.4, 7, 12), '#blin'), pieza((0, 1, -8), (16, 6.6, -3), '#osc'), pieza((1, 2, -9), (15, 5.6, -8), '#graf'),
         # escotilla (abierta, tan ancha como los hombros del que se asoma), mirilla y antena
         pieza((-1, 8, -1.8), (17, 9.6, -0.6), '#osc'), pieza((-1, 8, 10.4), (17, 9.6, 11.6), '#osc'), pieza((-1, 8, -0.6), (0.2, 9.6, 10.4), '#osc'), pieza((15.8, 8, -0.6), (17, 9.6, 10.4), '#osc'),
         pieza((0.2, 8, -0.6), (15.8, 8.1, 10.4), '#graf'),
         pieza((0.6, 9, -3.4), (15.4, 18, -2.2), '#camu', rot=giro('x', -22.5, (8, 9, -2))), pieza((5, 11, -2.3), (11, 16, -1.9), '#graf', rot=giro('x', -22.5, (8, 9, -2))),
         pieza((13.4, 8, 12), (15.8, 10.4, 14.4), '#graf', south=fc('#cian', uv=[4, 4, 12, 12], glow=True)),
         pieza((0.6, 6.6, -7.4), (1.2, 26, -6.8), '#acero'), pieza((0.4, 25, -7.6), (1.4, 26, -6.6), '#roja', brillo='todo')]
    # botes de humo a los lados
    for i in range(3):
        t += [pieza((-4.6, 3 + i * 1.6, 9.4 - i), (-3.4, 4.2 + i * 1.6, 13 - i), '#tubo_a'), pieza((19.4, 3 + i * 1.6, 9.4 - i), (20.6, 4.2 + i * 1.6, 13 - i), '#tubo_a')]
    modelo('tanque_torre', VEH, t)
    # el cañón: gira en (8, 8, 8) y sale hacia +z
    k = [pieza((3.4, 4.6, 6), (12.6, 11.4, 11), '#osc'), pieza((5.6, 5.6, 11), (10.4, 10.4, 14), '#blin'), pieza((6.4, 6.4, 14), (9.6, 9.6, 30), '#tubo_a'),
         pieza((6, 6, 20), (10, 10, 24), '#camu'),
         # la ametralladora, al lado
         pieza((11, 7, 11), (12, 8, 19), '#tubo', south=fc('#boca', uv=[2, 2, 14, 14]))]
    modelo('tanque_canon', VEH, k)
    modelo('tanque_boca', VEH, [pieza((5.6, 5.6, 8), (10.4, 10.4, 12), '#graf', south=fc('#boca', uv=[1, 1, 15, 15])), pieza((5.2, 7, 9), (10.8, 9, 11), '#osc')])
    # la cinta: un eslabón
    modelo('tanque_eslabon', dict(VEH, oruga='vehiculo_oruga'), [box((4.6, 7.2, 6.3), (11.4, 8.4, 9.7), {
        'up': fc('#oruga', uv=[4, 0, 11, 4]), 'down': fc('#oruga', uv=[4, 0, 11, 4]), 'north': fc('#oruga', uv=[4, 0, 11, 1]), 'south': fc('#oruga', uv=[4, 0, 11, 1]),
        'east': fc('#oruga', uv=[0, 0, 4, 1]), 'west': fc('#oruga', uv=[0, 0, 4, 1])}), pieza((7.2, 8.4, 7.4), (8.8, 9.2, 8.6), '#aosc')])


def build_v3():
    build_vehiculos_tex(); build_mecha(); build_tanque()


if __name__ == '__main__':
    build_v3()
    print('hecho')

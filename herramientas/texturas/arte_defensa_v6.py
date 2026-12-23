"""Texturas y modelos de Voltaje: Defensa 0.4.0 (primera parte): el helicóptero y el submarino.
    python3 arte_defensa_v6.py
"""
from arte_defensa_v5 import *

MARINO = ramp('#0a1017', '#111a24', '#1a2734', '#243645', '#304759', '#3e596e', '#4e6d84', '#61839b', '#7a9cb3', '#9ab8cc')


def en(dx, dy, dz):
    """Para escribir las piezas en píxeles desde el centro del suelo del vehículo: les suma dónde cae ese punto en el modelo."""
    d = (dx, dy, dz)

    def p(f, t, tex, rot=None, **otras):
        if rot:
            rot = dict(rot, origin=[round(rot['origin'][i] + d[i], 3) for i in range(3)])
        return pieza(tuple(f[i] + d[i] for i in range(3)), tuple(t[i] + d[i] for i in range(3)), tex, rot=rot, **otras)
    return p


def dos(p, f, t, tex, rot=None, **otras):
    """La misma pieza a los dos lados (x y -x)."""
    f2, t2 = (-t[0], f[1], f[2]), (-f[0], t[1], t[2])
    r2 = None
    if rot:
        o = rot['origin']
        r2 = dict(rot, origin=[-o[0], o[1], o[2]], angle=rot['angle'] if rot['axis'] == 'x' else -rot['angle'])
    return [p(f, t, tex, rot=rot, **otras), p(f2, t2, tex, rot=r2, **otras)]


# ====================================================================== helicóptero
def rejilla_motor():
    t = metal(GRAPH, 3, 1500)
    for y in range(2, 14, 3):
        t.hline(1, 14, y, R(GRAPH, 0)); t.hline(1, 14, y + 1, R(STEEL, 6))
    t.border(0, 0, 15, 15, R(STEEL, 6), R(GRAPH, 1))
    return t


def pala_tex():
    """Una pala: gris oscuro con el canto claro y la punta amarilla (arriba en la textura)."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAPH, 4 if x < 11 else 2))
        t.px(0, y, R(STEEL, 7)); t.px(1, y, R(STEEL, 5)); t.px(15, y, R(GRAPH, 1))
    for y in range(0, 3):
        t.hline(0, 15, y, R(HAZ, 5 if y else 6))
    t.hline(0, 15, 3, R(GRAPH, 1))
    return t


HEL = dict(VEH, ventana='vehiculo_ventana', rejilla='helicoptero_rejilla', palas='helicoptero_pala', verde='luz_verde', blanca='luz_blanca')


def ventana():
    """Cristal casi transparente, con un par de reflejos: desde dentro hay que ver lo de fuera."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            t.px(x, y, (190, 240, 250, 92) if d in (5, 6) else (190, 240, 250, 70) if d == 8 else (120, 205, 225, 36))
    return t


def build_helicoptero():
    """El suelo es y = 0 y mira a +z. La cabina va de z = -16 a 32; la cola, detrás; el rotor, a 47 píxeles de alto."""
    save(ventana(), 'vehiculo_ventana'); save(rejilla_motor(), 'helicoptero_rejilla'); save(pala_tex(), 'helicoptero_pala')
    p = en(8, -4, 0)
    c = [p((-13, 8, -16), (13, 10, 22), '#osc'), p((-11, 6, -14), (11, 8, 20), '#camu'),
         # el morro, con la bola de cámaras y el salpicadero
         p((-12, 8, 22), (12, 17, 27), '#camu'), p((-9.4, 8.6, 27), (9.4, 15.4, 30.4), '#camu'), p((-6, 9.4, 30.4), (6, 14, 31.8), '#blin'),
         p((-11, 15, 19.6), (11, 21, 22.4), '#osc', north=fc('#mandos', uv=[0, 0, 16, 9], glow=True)),
         p((-3.2, 10, 31), (3.2, 13.4, 32), '#graf', south=fc('#cian', uv=[4, 6, 12, 10], glow=True)),
         ]
    # el parabrisas, inclinado, con sus tres montantes. Los cristales van en su propio modelo, que se dibuja transparente
    v = [p((-12, 17, 25), (-0.6, 31.6, 25.4), '#ventana', rot=giro('x', -22.5, (0, 17, 25))), p((0.6, 17, 25), (12, 31.6, 25.4), '#ventana', rot=giro('x', -22.5, (0, 17, 25)))]
    v += dos(p, (12.3, 18, 8.6), (12.7, 31, 19.4), '#ventana') + dos(p, (13.9, 19, -14), (14.1, 27, -7), '#ventana')
    modelo('helicoptero_cristal', HEL, v, rt='minecraft:translucent')
    for x in (-13, -0.6, 12):
        c.append(p((x, 16.6, 24.6), (x + (1.2 if x == -0.6 else 1), 32.4, 25.9), '#osc', rot=giro('x', -22.5, (0, 17, 25))))
    c += [p((-13, 31, -16), (13, 33, 20.4), '#camu'), p((-13, 10, -16), (13, 31, -14.4), '#camu'),
          p((-10, 33, 14), (10, 33.6, 19.6), '#osc')]
    # las puertas de delante, con su ventanilla, y el hueco abierto de los pasajeros con la puerta corrida hacia atrás
    c += dos(p, (12, 10, 8), (13, 18, 23), '#camu') + dos(p, (11.9, 10, 6.6), (13.1, 31, 8.6), '#osc')
    c += dos(p, (12.1, 16.4, 10), (13.4, 17.2, 13), '#acero') + dos(p, (12, 10, -16), (13, 31, -8), '#camu')
    c += dos(p, (13, 9.6, -16), (13.9, 30, -5), '#blin') + dos(p, (13, 30, -16), (14.4, 31, 7), '#acero')
    c += dos(p, (12.4, 9.6, -5), (15.4, 10.4, 7), '#aviso')
    # asientos: dos delante y el banco de atrás
    c += dos(p, (2.4, 10, 5.6), (10, 11.8, 13.6), '#cuero') + dos(p, (2.4, 11.8, 4), (10, 25, 5.8), '#cuero') + dos(p, (3.6, 25, 4.2), (8.8, 29, 5.6), '#cuero')
    c += [p((-11, 10, -13.4), (11, 11.8, -5), '#cuero'), p((-11, 11.8, -14.4), (11, 24, -13), '#cuero'),
          p((-1.2, 10, 8), (1.2, 14, 19.6), '#osc', up=fc('#mandos', uv=[2, 9, 4, 16], glow=True))]
    # patines con sus tirantes
    c += dos(p, (12.6, 0, -15), (14.4, 1.8, 21), '#tubo_a') + dos(p, (12.6, 0.2, 20.4), (14.4, 2, 26), '#tubo_a', rot=giro('x', -22.5, (13.5, 1, 20.6)))
    c += dos(p, (10.6, 0.6, -9), (12.2, 7.6, -7), '#graf', rot=giro('z', 22.5, (10.4, 7.6, -8))) + dos(p, (10.6, 0.6, 13), (12.2, 7.6, 15), '#graf', rot=giro('z', 22.5, (10.4, 7.6, 14)))
    # alitas con los lanzacohetes
    c += dos(p, (13, 7.8, -3.4), (22.4, 9.4, 3.8), '#osc') + dos(p, (16, 2.2, -8), (22.8, 8.4, 8.6), '#camu', south=fc('#cohetes', uv=[0, 0, 16, 16]), north=fc('#boca', uv=[1, 1, 15, 15]))
    c += dos(p, (15.8, 2, 6), (23, 8.6, 7.2), '#aviso') + dos(p, (17.4, 8.4, -2), (21.4, 9, 2.6), '#acero')
    # luces de posición (roja a la izquierda y verde a la derecha), faro y número
    c += [p((22.4, 7.8, -0.6), (23.2, 9.2, 1), '#roja', brillo='todo'), p((-23.2, 7.8, -0.6), (-22.4, 9.2, 1), '#verde', brillo='todo'),
          p((-2.2, 5, 15.4), (2.2, 7.4, 20), '#osc', south=fc('#faro', uv=[2, 4, 14, 12], glow=True))]
    modelo('helicoptero_cabina', HEL, c)
    # el techo: dos motores, la caja del rotor y el mástil. Su punto (8, 0, 8) va a 33 píxeles del suelo
    p = en(8, 0, 8)
    t = [p((-4.6, 0, -8), (4.6, 7, 9), '#osc'), p((-3.4, 0, 9), (3.4, 4.6, 12.6), '#camu', rot=giro('x', 22.5, (0, 0, 9))), p((-3, 7, -4), (3, 9, 4), '#graf'), p((-1.4, 8, -1.4), (1.4, 14.4, 1.4), '#tubo_a'),
         p((-2.2, 10, -2.2), (2.2, 11, 2.2), '#laton')]
    t += dos(p, (4.6, 0, -13), (11, 6, 8), '#camu', south=fc('#rejilla', uv=[0, 0, 16, 16])) + dos(p, (5, 0.4, 8), (10.6, 5.4, 9.2), '#graf', south=fc('#rejilla', uv=[0, 0, 16, 16]))
    t += dos(p, (5.8, 1, -17), (10, 5, -13), '#tubo_a', north=fc('#boca', uv=[1, 1, 15, 15])) + [p((-11, 0, -16), (11, 1, 12), '#blin')]
    modelo('helicoptero_techo', HEL, t)
    # la cola: su punto (8, 8, 32) va a (0, 25, -16)
    p = en(8, 8, 32)
    k = [p((-10, -11, -5), (10, 7.4, 0), '#camu'), p((-6.6, -6, -12), (6.6, 6.6, -5), '#camu'), p((-4.6, -3.4, -26), (4.6, 5.4, -12), '#camu'),
         p((-3.2, -1.8, -42), (3.2, 4.4, -26), '#camu'), p((-3.4, -2, -28), (3.4, 4.6, -26.4), '#aviso'), p((-2, 5.4, -30), (2, 6.4, -6), '#osc'),
         p((-1.1, 2, -47), (1.1, 19, -39), '#camu', rot=giro('x', -22.5, (0, 2, -42))), p((-1.3, 17.4, -47.2), (1.3, 19.2, -38.8), '#aviso', rot=giro('x', -22.5, (0, 2, -42))),
         p((-14, 1.2, -36), (14, 2.4, -30.4), '#camu'), p((-14.6, 0, -36.4), (-14, 5, -30), '#blin'), p((14, 0, -36.4), (14.6, 5, -30), '#blin'),
         p((-0.8, -8, -40), (0.8, -1, -38.6), '#graf', rot=giro('x', 22.5, (0, -1, -39))), p((-0.8, 0, -43.6), (0.8, 2.4, -42), '#roja', brillo='todo'),
         p((0.8, 10.6, -47.8), (3, 13, -45.4), '#osc')]
    modelo('helicoptero_cola', HEL, k)
    modelo('helicoptero_rotor', HEL, [pieza((4.6, 7, 4.6), (11.4, 9.2, 11.4), '#acero'), pieza((4.6, 7.1, 4.6), (11.4, 9.1, 11.4), '#acero', rot=giro('y', 45, (8, 8, 8))),
                                      pieza((6, 9.2, 6), (10, 11, 10), '#laton'), pieza((7, 7.4, -3), (9, 8.8, 19), '#graf'), pieza((-3, 7.4, 7), (19, 8.8, 9), '#graf')])
    # una pala, del eje (8, 8, -16) hacia +z
    cara_pala = lambda a, b: fc('#palas', uv=[0, a, 16, b])
    els = []
    for i, z in enumerate((-10, 4, 18)):
        z1 = z + 14
        # el dibujo va a lo largo: la punta amarilla solo en la última
        v = (0, 16) if i == 2 else (4, 16)
        els.append(box([5.6, 7.7, z], [10.4, 8.4, z1], {'up': fc('#palas', uv=[0, v[0], 16, v[1]], rot=180), 'down': fc('#palas', uv=[0, v[0], 16, v[1]]),
                                                       'east': fc('#graf', uv=[0, 0, 14, 1]), 'west': fc('#acero', uv=[0, 0, 14, 1]), 'south': fc('#graf', uv=[0, 0, 5, 1])}))
    modelo('helicoptero_pala', HEL, els)
    modelo('helicoptero_rotor_cola', HEL, [pieza((7.2, 6.8, 6.8), (8.8, 9.2, 9.2), '#acero')] + [pieza((7.7, 8.6, 7.2), (8.3, 17.4, 8.8), '#graf', rot=None), pieza((7.7, -1.4, 7.2), (8.3, 7.4, 8.8), '#graf'),
           pieza((7.7, 7.2, 8.6), (8.3, 8.8, 17.4), '#graf'), pieza((7.7, 7.2, -1.4), (8.3, 8.8, 7.4), '#graf'), pieza((7.6, 15.8, 7.1), (8.4, 17.5, 8.9), '#aviso'), pieza((7.6, -1.5, 7.1), (8.4, 0.2, 8.9), '#aviso'),
           pieza((7.6, 7.1, 15.8), (8.4, 8.9, 17.5), '#aviso'), pieza((7.6, 7.1, -1.5), (8.4, 8.9, 0.2), '#aviso')])
    # la ametralladora del morro: cuelga de (8, 8, 8) y apunta a +z
    modelo('helicoptero_ametralladora', HEL, [
        pieza((5, 5, 5), (11, 9.4, 11), '#osc'), pieza((6.2, 9.4, 6.2), (9.8, 11, 9.8), '#acero'), pieza((5.8, 4.4, 8), (10.2, 7.6, 14), '#blin'),
        pieza((7.4, 6.4, 14), (8.6, 7.6, 23), '#tubo'), pieza((6.4, 4.8, 14), (7.6, 6, 23), '#tubo'), pieza((8.4, 4.8, 14), (9.6, 6, 23), '#tubo'),
        pieza((6, 4.4, 20), (10, 7.9, 21), '#acero'), pieza((10.2, 4.8, 8.4), (11.6, 7.2, 12.4), '#laton')])


# ====================================================================== submarino
def casco_sub():
    """Planchas azul oscuro con remaches y, abajo, una franja más clara."""
    t = metal(MARINO, 5, 1520)
    t.border(0, 0, 15, 15, R(MARINO, 7), R(MARINO, 3))
    for x in range(2, 16, 4):
        t.px(x, 1, R(MARINO, 9)); t.px(x, 14, R(MARINO, 8))
    t.vline(7, 1, 14, R(MARINO, 3)); t.vline(8, 1, 14, R(MARINO, 6))
    for i in range(6):
        x, y = int(h2(i, 1, 1521) * 12) + 2, int(h2(i, 2, 1521) * 11) + 2
        t.px(x, y, R(MARINO, 7))
    return t


def amarillo_sub():
    t = metal(HAZ, 4, 1522)
    t.border(0, 0, 15, 15, R(HAZ, 6), R(HAZ, 2))
    for x in range(2, 16, 4):
        t.px(x, 1, R(HAZ, 1)); t.px(x, 14, R(HAZ, 1))
    t.hline(1, 14, 8, R(HAZ, 2))
    for i in range(5):
        x, y = int(h2(i, 1, 1523) * 12) + 2, int(h2(i, 2, 1523) * 11) + 2
        t.px(x, y, R(HAZ, 2)); t.px(x + 1, y, R(GRAPH, 5))
    return t


SUB = dict(VEH, ventana='vehiculo_ventana', casco='submarino_casco', amar='submarino_amarillo', rejilla='helicoptero_rejilla', verde='luz_verde')


def octo(r, z0, z1, tex, cy=8, **otras):
    """Como octogono(), con el eje a la altura que se quiera."""
    s = r * math.tan(math.pi / 8)
    els = []
    for g in (0, 45):
        rot = giro('z', g, (8, cy, 8)) if g else None
        els += [pieza((8 - r, cy - s, z0), (8 + r, cy + s, z1), tex, rot=rot, **otras), pieza((8 - s, cy - r, z0), (8 + s, cy + r, z1), tex, rot=rot, **otras)]
    return els


def tubo_octo(r, z0, z1, tex, grueso=0.8, cy=8):
    """Un tubo hueco de ocho lados: ocho planchas."""
    s = r * math.tan(math.pi / 8) + 0.05
    els = []
    for g in (0, 45):
        rot = giro('z', g, (8, cy, 8)) if g else None
        els += [pieza((8 - s, cy + r - grueso, z0), (8 + s, cy + r, z1), tex, rot=rot), pieza((8 - s, cy - r, z0), (8 + s, cy - r + grueso, z1), tex, rot=rot),
                pieza((8 + r - grueso, cy - s, z0), (8 + r, cy + s, z1), tex, rot=rot), pieza((8 - r, cy - s, z0), (8 - r + grueso, cy + s, z1), tex, rot=rot)]
    return els


def build_submarino():
    """El eje del casco va a 18 píxeles del suelo y mide 15 de radio. Las piezas grandes llevan su punto (8, 8, 8) a (0, 18, z)."""
    save(casco_sub(), 'submarino_casco'); save(amarillo_sub(), 'submarino_amarillo')
    # --- la mitad de delante: (8, 8, 8) va a (0, 18, 8). Es hueca, con la cúpula de cristal
    a = tubo_octo(15, -16, 13, '#casco') + tubo_octo(15.5, 12, 15.4, '#amar', 1.6) + tubo_octo(15.4, -6, -3.4, '#amar', 1)
    # el morro va en trozos que no se pisan: dos cristales uno encima de otro se verían más oscuros
    v = tubo_octo(14.2, 15.4, 21.6, '#ventana', 0.3) + tubo_octo(11.4, 22.6, 26, '#ventana', 0.3)
    v += [pieza((-3, 3.4, 26), (19, 12.6, 26.3), '#ventana')]
    for y0, y1, y2 in ((12.6, 15.8, 19), (3.4, 0.2, -3)):
        v += [pieza((0.2, min(y0, y1), 26), (15.8, max(y0, y1), 26.3), '#ventana'), pieza((3.4, min(y1, y2), 26), (12.6, max(y1, y2), 26.3), '#ventana')]
    modelo('submarino_cristal', SUB, v, rt='minecraft:translucent')
    for g in (0, 45, 22.5, -22.5):
        rot = giro('z', g, (8, 8, 8)) if g else None
        a += [pieza((7.6, 21.4, 15), (8.4, 22.6, 22.2), '#osc', rot=rot), pieza((7.6, -6.6, 15), (8.4, -5.4, 22.2), '#osc', rot=rot)]
        if g in (0, 45):
            a += [pieza((21.4, 7.6, 15), (22.6, 8.4, 22.2), '#osc', rot=rot), pieza((-6.6, 7.6, 15), (-5.4, 8.4, 22.2), '#osc', rot=rot)]
    s = 14.2 * math.tan(math.pi / 8)
    a += tubo_octo(14.6, 21.6, 22.6, '#osc', 3.4) + tubo_octo(11.7, 26, 26.9, '#osc', 1.4)
    # por dentro: suelo, asientos y mandos
    a += [pieza((-3, -3.6, -16), (19, -2.6, 15), '#osc'), pieza((2, -2.6, 0), (14, -0.6, 9), '#cuero'), pieza((2, -0.6, -1.6), (14, 13, 0.4), '#cuero'), pieza((4, 13, -1.4), (12, 17, 0.2), '#cuero'),
          pieza((0.6, -2.6, 13.6), (15.4, 3, 16.4), '#osc', up=fc('#mandos', uv=[0, 0, 16, 9], glow=True), north=fc('#mandos', uv=[0, 0, 16, 9], glow=True)),
          *octo(14.4, -16, -15.5, '#osc')]
    # faros a los lados de la cúpula y tubos de los torpedos debajo
    for x in (-9.4, 20.6):
        a += [pieza((x, 13, 9), (x + 4.8, 17.8, 15), '#amar', south=fc('#faro', uv=[0, 0, 16, 16], glow=True)), pieza((x - 0.3, 12.7, 14), (x + 5.1, 18.1, 15.4), '#osc', sin=('south', 'north'))]
    for x in (-5.4, 14.4):
        a += [pieza((x, -10, -14), (x + 7, -3.4, 15), '#casco', south=fc('#boca', uv=[1, 1, 15, 15])), pieza((x - 0.3, -10.3, 10), (x + 7.3, -3.1, 12), '#aviso'),
              pieza((x + 1.8, -8.2, 13), (x + 5.2, -5.2, 15.6), '#roja')]
    a += [pieza((-7.4, 7, -14), (-7, 9, 11), '#cian', brillo='todo'), pieza((23, 7, -14), (23.4, 9, 11), '#cian', brillo='todo')]
    modelo('submarino_proa', SUB, a)
    # --- la mitad de atrás: (8, 8, 8) va a (0, 18, -26). Se va estrechando hasta la hélice
    b = octo(15, 10, 18, '#casco') + octo(15.4, 11.4, 13.8, '#amar') + octo(12.6, 3, 10, '#casco') + octo(9.6, -4, 3, '#casco') + octo(6.4, -9, -4, '#osc') + octo(9.9, 0, 1.6, '#amar')
    b += [pieza((7, 14, -8), (9, 27, 2), '#amar', rot=giro('x', -22.5, (8, 14, -2))), pieza((7, -11, -8), (9, 2, 2), '#amar', rot=giro('x', 22.5, (8, 2, -2))),
          pieza((14, 7, -7), (30, 9, 2), '#amar', rot=giro('y', 22.5, (14, 8, -2))), pieza((-14, 7, -7), (2, 9, 2), '#amar', rot=giro('y', -22.5, (2, 8, -2))),
          pieza((7.4, 26, -6), (8.6, 27.6, -4), '#roja', brillo='todo', rot=giro('x', -22.5, (8, 14, -2))), pieza((7, 7, -12), (9, 9, -8), '#tubo_a')]
    modelo('submarino_popa', SUB, b)
    # --- la torreta con la escotilla y el periscopio: (8, 0, 8) va a (0, 32, 0)
    p = en(8, 0, 8)
    t = [p((-6, 0, -11), (6, 7, 5), '#casco'), p((-4, 0, 5), (4, 6, 8), '#casco'), p((-4.6, 0, -15), (4.6, 6, -11), '#casco'), p((-6.3, 2, -11.3), (6.3, 3.4, 5.3), '#amar'), p((-6.6, 7, -11.6), (6.6, 8, 5.6), '#osc'),
         p((-4, 8, -5), (4, 9.6, 3), '#acero'), p((-2.4, 9.6, -3.4), (2.4, 10.2, 1.4), '#aviso'), p((-1, 7, -9.6), (1, 19, -7.6), '#tubo_a'), p((-1.6, 18, -10), (1.6, 21, -5.6), '#osc', south=fc('#cian', uv=[4, 4, 12, 12], glow=True)),
         p((3.6, 7, -9.4), (4.2, 23, -8.8), '#graf'), p((3.4, 22.4, -9.6), (4.4, 23.4, -8.6), '#roja', brillo='todo'), p((-8.4, 3.6, -4), (-6, 5, 2), '#amar'), p((6, 3.6, -4), (8.4, 5, 2), '#amar'),
         p((-2.4, 3, 8), (2.4, 5, 8.3), '#faro', brillo='todo')]
    modelo('submarino_torre', SUB, t)
    # --- la hélice, con el eje en z: seis palas dentro de un aro
    h = octo(2.4, 5, 10, '#laton')
    for i, g in enumerate((0, 45, 22.5, -22.5)):
        rot = giro('z', g, (8, 8, 8)) if g else None
        h += [pieza((6.4, 9, 6.6), (9.6, 19, 7.4), '#laton', rot=rot), pieza((6.4, -3, 6.6), (9.6, 7, 7.4), '#laton', rot=rot)] if i < 2 else []
        h += [pieza((9, 6.4, 7.6), (19, 9.6, 8.4), '#laton', rot=rot), pieza((-3, 6.4, 7.6), (7, 9.6, 8.4), '#laton', rot=rot)] if i < 2 else []
    modelo('submarino_helice', SUB, h)
    modelo('submarino_aro', SUB, tubo_octo(13, 5, 10, '#osc', 1) + tubo_octo(13.3, 9, 10.4, '#amar', 1.4))
    # patas para cuando toca fondo: (8, 0, 8) va al suelo
    p = en(8, 0, 8)
    modelo('submarino_patas', SUB, dos(p, (7, 0, -14), (10, 1.6, 14), '#osc') + dos(p, (7.6, 1.6, -9), (9.4, 6, -6.6), '#graf') + dos(p, (7.6, 1.6, 6.6), (9.4, 6, 9), '#graf'))
    # el torpedo, volando hacia +z, y su objeto
    e = octo(2.6, -3, 14, '#osc') + octo(2.2, 14, 16.4, '#roja') + octo(1.4, 16.4, 17.8, '#roja') + octo(2.8, 10, 11.4, '#amar') + octo(1.8, -5.6, -3, '#acero')
    e += [pieza((7.6, 4, -5), (8.4, 12, -1.6), '#amar'), pieza((4, 7.6, -5), (12, 8.4, -1.6), '#amar'), pieza((5.6, 7.2, -7), (10.4, 8.8, -6.2), '#laton'), pieza((7.2, 5.6, -7), (8.8, 10.4, -6.2), '#laton'), pieza((7.4, 7.4, -7.4), (8.6, 8.6, -5.6), '#acero')]
    modelo('torpedo_volando', SUB, e)


# ====================================================================== armas de mano: el cañón hacia +z y la empuñadura cerca de (8, 6, 6)
def cachas():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RUBBER, 4 if (x + y) % 3 == 0 else 2 if (x - y) % 3 == 0 else 3))
    t.border(0, 0, 15, 15, R(RUBBER, 5), R(RUBBER, 1))
    return t


ARM = dict(VEH, cachas='arma_cachas', verde='luz_verde', ambar='luz_ambar')


def en_diagonal(ladeo=32, baja=14, gira=-66):
    """Los tres ángulos del juego (X·Y·Z) para ver el arma de lado, con el cañón hacia arriba a la izquierda."""
    a, b, c = (math.radians(v) for v in (baja, gira, -ladeo))
    rx = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    ry = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    rz = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    m = rz @ rx @ ry
    return [round(math.degrees(v), 2) for v in (math.atan2(-m[1, 2], m[2, 2]), math.asin(m[0, 2]), math.atan2(-m[0, 1], m[0, 0]))]


def en_mano(largo, gui=1.0, alto=0, lado=0, mano=(0, 0, 0)):
    """Cómo se coge el arma. El modelo mira a +z y el juego quiere que el cañón vaya hacia -z: media vuelta."""
    k = 0.62
    return {'firstperson_righthand': {'rotation': [0, 180, 0], 'translation': [0 + mano[0], 2.2 + mano[1], 1 + mano[2]], 'scale': [k, k, k]},
            'firstperson_lefthand': {'rotation': [0, 180, 0], 'translation': [0 + mano[0], 2.2 + mano[1], 1 + mano[2]], 'scale': [k, k, k]},
            'thirdperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 1.5 + mano[1] * 0.4, 0.6 + mano[2] * 0.4], 'scale': [0.72, 0.72, 0.72]},
            'thirdperson_lefthand': {'rotation': [0, 180, 0], 'translation': [0, 1.5 + mano[1] * 0.4, 0.6 + mano[2] * 0.4], 'scale': [0.72, 0.72, 0.72]},
            'gui': {'rotation': en_diagonal(), 'translation': [lado, alto, 0], 'scale': [gui, gui, gui]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
            'fixed': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': [gui, gui, gui]}}


def arma(nombre, els, **como):
    """El modelo va directamente en el objeto."""
    item_model(nombre, block_model({k: V(v) for k, v in ARM.items()}, arreglar_uv(els), parent='minecraft:block/block', display=en_mano(**como)))


def build_armas():
    save(cachas(), 'arma_cachas')
    # pistola
    arma('pistola', [
        pieza((6.6, 8.6, 2), (9.4, 11.4, 16), '#acero', off=(2, 3)), pieza((6.4, 9, 11), (9.6, 9.5, 15), '#graf'), pieza((6.8, 7, 3.4), (9.2, 8.6, 14.6), '#osc'),
        pieza((7.3, 9.2, 16), (8.7, 10.6, 17.6), '#graf', south=fc('#boca', uv=[2, 2, 14, 14])), pieza((6.8, 7.4, 14.6), (9.2, 8.4, 15.4), '#graf'),
        pieza((6.8, 0.4, 2.4), (9.2, 7.4, 6.2), '#cachas', rot=giro('x', 22.5, (8, 7.4, 4.4))), pieza((6.6, 0, 2.2), (9.4, 1, 6.4), '#acero', rot=giro('x', 22.5, (8, 7.4, 4.4))),
        pieza((7.4, 4.4, 6), (8.6, 5, 10), '#graf'), pieza((7.4, 5, 9.4), (8.6, 7, 10), '#graf'), pieza((7.6, 5.4, 7), (8.4, 7, 7.7), '#acero'),
        pieza((6.5, 9.7, 4), (6.62, 10.3, 10), '#cian', brillo='todo'), pieza((9.38, 9.7, 4), (9.5, 10.3, 10), '#cian', brillo='todo'),
        pieza((7.6, 11.4, 14.4), (8.4, 12.2, 15.2), '#roja', brillo='todo'), pieza((6.8, 11.4, 2.6), (7.5, 12.2, 3.6), '#graf'), pieza((8.5, 11.4, 2.6), (9.2, 12.2, 3.6), '#graf'),
        pieza((7, 9, 1), (9, 10.6, 2), '#graf')], largo=18, gui=0.96, alto=0.4, lado=0.2)
    # fusil de asalto
    arma('fusil', [
        pieza((6.6, 7.6, 1), (9.4, 11.2, 12), '#blin'), pieza((6.8, 11.2, 0), (9.2, 11.9, 16), '#osc'), pieza((6.5, 8.6, 3), (6.62, 10, 8), '#osc'), pieza((9.38, 8.6, 3), (9.5, 10, 8), '#osc'),
        # culata
        pieza((7.3, 8.6, -5), (8.7, 10.4, 1), '#tubo_a'), pieza((6.9, 5.4, -10), (9.1, 11, -5), '#osc'), pieza((6.7, 5, -10.8), (9.3, 11.3, -10), '#cachas'),
        # guardamanos, cañón y bocacha
        pieza((6.5, 7.8, 12), (9.5, 11, 21), '#osc'), pieza((6.35, 8.6, 13), (6.5, 9.2, 20), '#cian', brillo='todo'), pieza((9.5, 8.6, 13), (9.65, 9.2, 20), '#cian', brillo='todo'),
        pieza((7.4, 8.8, 21), (8.6, 10, 27), '#tubo'), pieza((7, 8.4, 27), (9, 10.4, 30), '#graf', south=fc('#boca', uv=[1, 1, 15, 15])), pieza((7.5, 10.9, 22), (8.5, 12.6, 23), '#osc'),
        # cargador curvo, empuñadura y gatillo
        pieza((7, 1.6, 8), (9, 7.8, 11.4), '#acero', rot=giro('x', -22.5, (8, 7.8, 9.6))), pieza((6.9, 1.2, 7.9), (9.1, 2.2, 11.5), '#aviso', rot=giro('x', -22.5, (8, 7.8, 9.6))),
        pieza((7, 1.6, 1.4), (9, 7.8, 4.4), '#cachas', rot=giro('x', 22.5, (8, 7.8, 3))), pieza((7.4, 5, 4.4), (8.6, 5.6, 7.6), '#graf'), pieza((7.6, 5.6, 5.4), (8.4, 7.6, 6.1), '#acero'),
        # empuñadura de delante y visor
        pieza((7.2, 4.4, 16), (8.8, 7.8, 18), '#cachas'), pieza((7.2, 11.9, 4), (8.8, 12.6, 9), '#osc'), pieza((6.7, 12.6, 3.6), (9.3, 13, 9.4), '#osc'), pieza((6.7, 13, 3.6), (7.1, 15.2, 9.4), '#osc'),
        pieza((8.9, 13, 3.6), (9.3, 15.2, 9.4), '#osc'), pieza((6.7, 15.2, 3.6), (9.3, 15.6, 9.4), '#osc'), pieza((7.1, 13, 8.8), (8.9, 15.2, 9), '#cristal'), pieza((7.85, 13.95, 8.7), (8.15, 14.25, 8.8), '#roja', brillo='todo')],
         largo=40, gui=0.6, alto=0.2, lado=0.4, mano=(0, -0.4, -1))
    # escopeta
    arma('escopeta', [
        pieza((6.6, 7.4, 1), (9.4, 11, 10), '#acero', off=(3, 2)), pieza((6.5, 8.4, 4), (6.62, 10, 8.4), '#graf'), pieza((9.38, 8.4, 4), (9.5, 10, 8.4), '#roja'),
        pieza((6.8, 5.6, -10), (9.2, 9.6, -3), '#cuero'), pieza((7, 7, -3), (9, 10.2, 1), '#cuero', rot=giro('x', 0, (8, 8, 0))), pieza((6.6, 5, -10.8), (9.4, 10, -10), '#graf'),
        pieza((7.1, 9.2, 10), (8.9, 11, 27), '#tubo'), pieza((6.9, 9, 26), (9.1, 11.2, 27.6), '#graf', south=fc('#boca', uv=[1, 1, 15, 15])), pieza((7.3, 7.2, 10), (8.7, 8.6, 24), '#tubo_a'),
        pieza((7, 6.9, 24), (9, 11.1, 25), '#laton'), pieza((6.4, 6.4, 13.4), (9.6, 9.1, 20), '#cuero'), pieza((6.3, 7, 14.4), (9.7, 7.5, 19), '#graf'),
        pieza((7.1, 2.4, 0), (8.9, 7.4, 2.8), '#cuero', rot=giro('x', 22.5, (8, 7.4, 1.6))), pieza((7.4, 4.8, 2.6), (8.6, 5.4, 6), '#graf'), pieza((7.4, 5.4, 5.4), (8.6, 7.4, 6), '#graf'), pieza((7.6, 5.6, 3.6), (8.4, 7.4, 4.3), '#acero'),
        pieza((7.6, 11, 25), (8.4, 11.9, 25.8), '#ambar', brillo='todo'),
        # cartuchos a un lado
        *[pieza((9.4, 7.8, 0.6 - i * 1.7 - 1), (10.4, 10.2, 0.6 - i * 1.7), '#roja') for i in range(3)], *[pieza((9.35, 7.4, 0.6 - i * 1.7 - 1.05), (10.45, 8, 0.6 - i * 1.7 + 0.05), '#laton') for i in range(3)]],
         largo=38, gui=0.62, alto=0.6, lado=0.4, mano=(0, -0.2, -1))
    # lanzacohetes
    els = octo(3, -9, 22, '#camu', cy=11) + octo(3.6, 21, 24, '#osc', cy=11) + octo(3.4, -4, -2.4, '#aviso', cy=11) + octo(3.4, 12, 13.6, '#aviso', cy=11) + octo(3.9, -13, -9, '#osc', cy=11, north=fc('#boca', uv=[1, 1, 15, 15]))
    els += octo(1.7, 24, 25.4, '#roja', cy=11) + octo(0.9, 25.4, 26.6, '#roja', cy=11)
    els += [pieza((7, 2.6, 5), (9, 8.2, 8), '#cachas', rot=giro('x', 22.5, (8, 8.2, 6.6))), pieza((7, 3.6, 14), (9, 8.2, 16.4), '#cachas'), pieza((7.4, 5.2, 8), (8.6, 5.8, 11), '#graf'), pieza((7.6, 5.8, 9), (8.4, 8, 9.7), '#acero'),
            pieza((4, 11.4, 7), (5.4, 14.6, 12), '#osc', north=fc('#cian', uv=[4, 4, 12, 12], glow=True), south=fc('#cristal', uv=[0, 0, 16, 16])), pieza((4.4, 10.6, 8), (5.4, 11.4, 11), '#acero'),
            pieza((6.8, 13.6, 2), (9.2, 14.6, 6), '#osc'), pieza((7.6, 14.6, 3), (8.4, 15, 5), '#verde', brillo='todo')]
    arma('lanzacohetes', els, largo=40, gui=0.58, alto=-1.2, lado=0, mano=(1.4, -0.6, -0.4))


# ====================================================================== traje de camuflaje
def tela_camu(x, y, seed=1540):
    n = h2(x // 2, y // 2, seed) * 0.6 + h2((x + y // 3) // 3, y // 3, seed + 1) * 0.4
    r, k = (OLIVA, 5) if n < 0.36 else (OLIVA, 3) if n < 0.58 else (ARENA, 4) if n < 0.72 else (GRAPH, 4)
    return R(r, k + (1 if h2(x, y, seed + 2) > 0.86 else -1 if h2(x, y, seed + 3) > 0.9 else 0))


CAPUCHA = ["................", ".....KKKKKK.....", "....KccccccK....", "...KccccccccK...", "..KccccccccccK..", "..KcccKKKKcccK..", "..KccKvvvvKccK..", "..KccKvVVvKccK..",
           "..KccKKKKKKccK..", "..KcckkkkkkccK..", "..KccckkkkcccK..", "...KccccccccK...", "...KcccccccccK..", "....KKccccKKK...", "......KKKK......", "................"]
CHAQUETA = ["................", "..KKK......KKK..", ".KcccKKKKKKcccK.", ".KccccckkcccccK.", "KccccccggccccccK", "KccKcccggcccKccK", "KccKccpggpccKccK", "KccKccpggpccKccK",
            ".KKKccpggpccKKK.", "...KcccggcccK...", "...KcccggcccK...", "...KkkkkkkkkK...", "...KcccggcccK...", "...KcccggcccK...", "...KKKKKKKKKK...", "................"]
PANTALON = ["................", "...KKKKKKKKKK...", "...KkkkmmkkkK...", "...KccccccccK...", "...KccccccccK...", "...KcccKKcccK...", "...KcccKKcccK...", "...KpccKKccpK...",
            "...KpccKKccpK...", "...KcccKKcccK...", "...KgggKKgggK...", "...KcccKKcccK...", "...KcccKKcccK...", "...KcccKKcccK...", "...KKKKKKKKKK...", "................"]
BOTAS = ["................", "................", "................", "..KKKK....KKKK..", "..KccK....KccK..", "..KccK....KccK..", "..KkkK....KkkK..", "..KccK....KccK..",
         "..KccK....KccK..", ".KKccK....KccKK.", "KcccgK....KgcccK", "KccccK....KccccK", "KgggggK..KgggggK", "KKKKKKK..KKKKKKK", "................", "................"]


def icono_camu(filas, seed):
    t = Tex()
    claro = {'K': R(GRAPH, 0), 'k': R(GRAPH, 2), 'g': R(GRAPH, 4), 'v': R(CYAN, 5), 'V': R(CYAN, 9), 'm': R(BRASS, 6), 'p': R(OLIVA, 2)}
    for y, f in enumerate(filas):
        for x, c in enumerate(f):
            if c == 'c':
                t.px(x, y, tela_camu(x, y, seed))
            elif c != '.':
                t.px(x, y, claro[c])
    return t


def build_camuflaje():
    for n, f, sd in (('camuflaje_capucha', CAPUCHA, 1540), ('camuflaje_chaqueta', CHAQUETA, 1541), ('camuflaje_pantalones', PANTALON, 1542), ('camuflaje_botas', BOTAS, 1543)):
        save(icono_camu(f, sd), n, 'item'); objeto(n)
    # lo que se ve puesto: las dos capas de 64x32 de siempre
    from PIL import Image
    carpeta = f'{px.OUT}/textures/models/armor'
    os.makedirs(carpeta, exist_ok=True)
    for capa in (1, 2):
        im = Image.new('RGBA', (64, 32))

        def parte(u, v, w, h, d, pinta):
            """Pinta una caja de w x h x d desplegada en (u, v), como las del jugador."""
            for cara, x0, y0, an, al in (('arriba', u + d, v, w, d), ('abajo', u + d + w, v, w, d), ('der', u, v + d, d, h), ('frente', u + d, v + d, w, h), ('izq', u + d + w, v + d, d, h), ('atras', u + d + w + d, v + d, w, h)):
                for y in range(al):
                    for x in range(an):
                        c = pinta(cara, x, y, an, al)
                        if c is None:
                            continue
                        im.putpixel((x0 + x, y0 + y), tuple(c) if c != 1 else tuple(tela_camu(x0 + x, y0 + y, 1545)))
        if capa == 1:
            def capucha(cara, x, y, an, al):
                if cara == 'abajo':
                    return None
                if cara == 'frente':
                    if 3 <= y <= 4 and 1 <= x <= 6:
                        return R(CYAN, 9 if y == 3 else 6)
                    return R(GRAPH, 3 if y in (2, 5) else 2) if y >= 2 else 1
                return R(GRAPH, 3) if y == al - 1 and cara != 'arriba' else 1

            def chaqueta(cara, x, y, an, al):
                if cara == 'frente':
                    if x in (3, 4):
                        return R(GRAPH, 4 if x == 3 else 3)
                    if 5 <= y <= 7 and x in (1, 2, 5, 6):
                        return R(OLIVA, 2 if y == 5 else 4)
                if cara == 'atras' and 2 <= y <= 8 and 2 <= x <= 5:
                    return R(CYAN, 7) if y in (4, 6) and x in (3, 4) else R(GRAPH, 4 if y > 2 else 6)
                return R(GRAPH, 2) if y == al - 2 and cara not in ('arriba', 'abajo') else 1

            def manga(cara, x, y, an, al):
                return R(GRAPH, 3) if cara not in ('arriba', 'abajo') and y in (al - 1, al - 2, 5) else 1

            def bota(cara, x, y, an, al):
                if cara == 'arriba':
                    return None
                if cara == 'abajo':
                    return R(RUBBER, 3)
                return None if y < 7 else R(RUBBER, 2) if y == al - 1 else R(GRAPH, 3) if y == 7 or cara == 'frente' and y in (9,) else 1
            parte(0, 0, 8, 8, 8, capucha); parte(16, 16, 8, 12, 4, chaqueta); parte(40, 16, 4, 12, 4, manga); parte(0, 16, 4, 12, 4, bota)
        else:
            def cintura(cara, x, y, an, al):
                return None if cara == 'arriba' or y < 7 and cara != 'abajo' else R(BRASS, 6) if cara == 'frente' and x in (3, 4) and y == 8 else R(GRAPH, 2) if y == 8 else 1

            def pernera(cara, x, y, an, al):
                if cara in ('arriba', 'abajo'):
                    return 1 if cara == 'arriba' else None
                return None if y > 9 else R(GRAPH, 3) if cara == 'frente' and y in (5, 6) and 0 < x < 3 else R(OLIVA, 2) if cara in ('der', 'izq') and y in (2, 4) else 1
            parte(16, 16, 8, 12, 4, cintura); parte(0, 16, 4, 12, 4, pernera)
        im.save(f'{carpeta}/camuflaje_layer_{capa}.png')


def build_objetos4():
    for n in ('helicoptero', 'submarino'):
        icono_vehiculo(n); objeto(n)
    save(icono_torpedo(), 'torpedo', 'item'); objeto('torpedo')


TORPEDO = ["................", ".............rR.", "............rRRr", "...........hrRr.", "..........hHhr..", ".........gGhh...", "........gGGg....", ".......gGGg.....",
           "......gGGg......", ".....gGGg.......", "..h.gGGg........", "..hhGGg.........", "..Hhhg..........", ".lLHhh..........", ".Ll.............", "................"]


def icono_torpedo():
    t = Tex()
    pal = {'r': R(RED, 4), 'R': R(RED, 6), 'h': R(HAZ, 3), 'H': R(HAZ, 5), 'g': R(MARINO, 3), 'G': R(MARINO, 6), 'l': R(BRASS, 4), 'L': R(BRASS, 7)}
    for y, f in enumerate(TORPEDO):
        for x, c in enumerate(f):
            if c != '.':
                t.px(x, y, pal[c])
    return t


def build_v6():
    build_helicoptero(); build_submarino(); build_armas(); build_camuflaje(); build_objetos4()


if __name__ == '__main__':
    build_v6()
    print('hecho')

"""Texturas y modelos de Voltaje: Defensa 0.3.0 (segunda parte): personajes, gusano, silo, búnker, cámaras, granadas y objetos.
    python3 arte_defensa_v4.py
"""
from arte_defensa_v3 import *
from arte_v14 import cara, trocear, c3, grande, cepillado
from piezas import pieza, giro

HUESO = CERAM
MORADO = ramp('#0a0810', '#14101e', '#1e182d', '#2a223e', '#372d50', '#463a64', '#574a7a', '#6b5e90', '#8478a8')


# ====================================================================== personajes (la articulación de cada pieza, en (8, 8, 8))
def visor(r):
    """La visera: una banda de luz con el centro más vivo."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(r, 9 if 5 < x < 10 else 7 if 2 < x < 13 else 5))
    return t


def cruz_medica():
    t = metal(HUESO, 5, 1320)
    t.border(0, 0, 15, 15, R(HUESO, 7), R(HUESO, 2))
    t.rect(6, 2, 9, 13, R(GREEN, 6)); t.rect(2, 6, 13, 9, R(GREEN, 6))
    t.hline(6, 9, 2, R(GREEN, 8)); t.hline(2, 13, 6, R(GREEN, 8)); t.rect(7, 3, 8, 12, R(GREEN, 8)); t.rect(3, 7, 12, 8, R(GREEN, 8))
    return t


def aparato_sabotaje():
    """La caja del saboteador: pantalla morada, teclas y cables."""
    t = metal(GRAPH, 3, 1321)
    t.border(0, 0, 15, 15, R(GRAPH, 6), R(GRAPH, 1))
    t.rect(2, 2, 13, 7, R(PURPLE, 1))
    for i, a in enumerate((1, 4, 2, 5, 3, 1, 4, 2, 3, 1)):
        t.vline(3 + i, 7 - a, 6, R(PURPLE, 7 + i % 2))
    for x in range(3, 13, 3):
        for y in (10, 12):
            t.rect(x, y, x + 1, y, R(PURPLE if (x + y) % 2 else STEEL, 6))
    return t


def build_personajes_tex():
    save(plancha(OLIVA, 5, 1300), 'soldado_blindaje'); save(plancha(GRAPH, 4, 1301), 'soldado_oscuro')
    save(plancha(HUESO, 5, 1302), 'medico_blindaje'); save(plancha(MORADO, 3, 1303), 'saboteador_blindaje')
    save(visor(CYAN), 'visor_cian'); save(visor(GREEN), 'visor_verde'); save(visor(PURPLE), 'visor_morado'); save(visor(RED), 'visor_rojo')
    save(cruz_medica(), 'medico_cruz'); save(aparato_sabotaje(), 'saboteador_aparato')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GRAPH, 2 + (1 if (x + y) % 4 == 0 else 0) + (1 if h2(x, y, 1304) > 0.9 else 0)))
    save(t, 'tela_oscura')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(MORADO, 2 + (1 if (x * 2 + y) % 5 == 0 else 0) + (1 if h2(x, y, 1305) > 0.88 else 0)))
    save(t, 'tela_morada')


def tex_personaje(blin, osc, tela, luz, **mas):
    return {'blin': blin, 'osc': osc, 'tela': tela, 'luz': luz, 'graf': 'grafito', 'acero': 'acero', 'aosc': 'acero_oscuro', 'tubo': 'tubo',
            'tubo_a': 'tubo_acero', 'boca': 'boca', 'laton': 'laton', 'cian': 'luz_cian', 'roja': 'luz_roja', 'aviso': 'aviso',
            'particle': blin, **mas}


SOLDADO = tex_personaje('soldado_blindaje', 'soldado_oscuro', 'tela_oscura', 'visor_cian')
MEDICO = tex_personaje('medico_blindaje', 'soldado_oscuro', 'tela_oscura', 'visor_verde', cruz='medico_cruz', verde='luz_verde')
SABOT = tex_personaje('saboteador_blindaje', 'soldado_oscuro', 'tela_morada', 'visor_morado', caja='saboteador_aparato')


def pierna(rodillera='#blin', ancho=1.9):
    """La cadera en (8, 8, 8) y el suelo en y = -5."""
    a = ancho
    return [pieza((8 - a + 0.3, 1.6, 6.4), (8 + a - 0.3, 8.6, 9.6), '#tela'), pieza((8 - a, 2.6, 6), (8 + a, 7, 9), '#blin', sin=('up', 'down')),
            pieza((8 - a + 0.2, 0.4, 6.2), (8 + a - 0.2, 2.4, 10.2), '#graf'), pieza((8 - a - 0.1, 0.2, 9), (8 + a + 0.1, 3, 10.8), rodillera),
            pieza((8 - a + 0.3, -3, 6.2), (8 + a - 0.3, 0.6, 9.2), '#tela'), pieza((8 - a, -2.6, 8), (8 + a, 0.2, 9.9), '#blin'),
            pieza((8 - a - 0.2, -5, 5.6), (8 + a + 0.2, -2.8, 11.6), '#osc'), pieza((8 - a - 0.2, -5, 11.6), (8 + a + 0.2, -3.8, 12.4), '#acero')]


def torso(espalda):
    """La cadera en (8, 8, 8); los hombros, en y = 17."""
    return [pieza((4.6, 6.8, 5.6), (11.4, 9.4, 10.4), '#osc'), pieza((7, 6.6, 10.4), (9, 9, 11), '#laton'),
            pieza((5, 9.4, 6), (11, 11.6, 10), '#tela'), pieza((3.6, 11.4, 5.2), (12.4, 18.6, 10.8), '#blin'),
            pieza((4.4, 12.4, 10.8), (7.6, 17.4, 11.6), '#blin', off=(3, 2)), pieza((8.4, 12.4, 10.8), (11.6, 17.4, 11.6), '#blin', off=(3, 2)),
            pieza((7.5, 13, 10.8), (8.5, 17, 11.3), '#luz', brillo='todo'),
            pieza((5.4, 18.6, 6), (10.6, 19.6, 10), '#graf'), pieza((4.4, 9.2, 10), (6.2, 11, 11.2), '#osc'), pieza((9.8, 9.2, 10), (11.6, 11, 11.2), '#osc'),
            ] + espalda


def brazos_arma(arma, hombrera='#blin'):
    """Los hombros en (8, 8, 8), el arma cogida con las dos manos y apuntando a +z."""
    return [pieza((1, 5.6, 5.6), (3.8, 10.2, 10.4), hombrera), pieza((12.2, 5.6, 5.6), (15, 10.2, 10.4), hombrera),
            pieza((0.8, 9.4, 5.2), (4, 11, 10.8), '#osc'), pieza((12, 9.4, 5.2), (15.2, 11, 10.8), '#osc'),
            # el derecho, doblado, y el izquierdo, que cruza hasta la punta
            pieza((1.6, 3.4, 6.6), (3.6, 7, 9.4), '#tela'), pieza((1.8, 3, 8), (3.8, 5.2, 14), '#blin'), pieza((2.2, 2.8, 13), (5.4, 5.2, 15.4), '#graf'),
            pieza((12.4, 3.6, 7), (14.4, 7, 9.6), '#tela'), pieza((11.6, 3.2, 8.4), (13.6, 5.4, 16), '#blin', rot=giro('y', -22.5, (12.6, 4, 9))),
            pieza((6.6, 2.6, 17.4), (10.2, 5, 20), '#graf')] + arma


def build_soldado():
    modelo('soldado_pierna', SOLDADO, pierna())
    mochila = [pieza((4.6, 11.8, 2.4), (11.4, 18, 5.2), '#osc'), pieza((5.4, 12.6, 1.8), (7.4, 16.8, 2.4), '#tubo_a'), pieza((8.6, 12.6, 1.8), (10.6, 16.8, 2.4), '#tubo_a'),
               pieza((10.4, 18, 3.4), (11, 25, 4), '#graf'), pieza((10.2, 25, 3.2), (11.2, 26, 4.2), '#cian', brillo='todo')]
    modelo('soldado_cuerpo', SOLDADO, torso(mochila))
    modelo('soldado_cabeza', SOLDADO, [
        pieza((6.4, 7.4, 6.4), (9.6, 9, 9.6), '#graf'), pieza((5, 8.6, 5), (11, 13.6, 10.8), '#osc'), pieza((4.4, 11.6, 4.4), (11.6, 15.2, 11.2), '#blin'),
        pieza((4.8, 15.2, 4.8), (11.2, 15.9, 10.6), '#blin'), pieza((5.4, 10.9, 10.8), (10.6, 12.5, 11.4), '#luz', brillo='todo'),
        pieza((5.6, 8.8, 10.8), (10.4, 10.7, 11.5), '#graf'), pieza((4.1, 10, 6.6), (5, 13, 9.4), '#acero'), pieza((11, 10, 6.6), (11.9, 13, 9.4), '#acero'),
        pieza((7, 15.4, 4), (9, 16.4, 11.6), '#aviso')])
    fusil = [pieza((4, 4.2, 10), (6, 7, 19), '#graf'), pieza((4.2, 4.6, 5.6), (5.8, 6.6, 10), '#osc'), pieza((4.5, 5, 19), (5.5, 6, 27), '#tubo', south=fc('#boca', uv=[2, 2, 14, 14])),
             pieza((4.2, 4.7, 24), (5.8, 6.3, 26), '#acero'), pieza((4.4, 2, 14), (5.6, 4.2, 16), '#osc'), pieza((4.6, 7, 12), (5.4, 8.2, 16), '#acero'),
             pieza((3.9, 5.2, 12), (4, 6, 18), '#cian', brillo='todo'), pieza((6, 5.2, 12), (6.1, 6, 18), '#cian', brillo='todo')]
    modelo('soldado_brazos', SOLDADO, brazos_arma(fusil))


def build_medico():
    save(luz_plana(GREEN, 7), 'luz_verde')
    modelo('medico_pierna', MEDICO, pierna())
    mochila = [pieza((4, 11.4, 1.8), (12, 19, 5.2), '#blin', north=fc('#cruz', uv=[0, 0, 16, 16])), pieza((2.6, 12, 2.2), (4, 18.4, 4.8), '#verde', brillo='todo'),
               pieza((12, 12, 2.2), (13.4, 18.4, 4.8), '#verde', brillo='todo'), pieza((2.4, 18.4, 2), (4.2, 19.4, 5), '#acero'), pieza((11.8, 18.4, 2), (13.6, 19.4, 5), '#acero'),
               pieza((2.4, 11, 2), (4.2, 12, 5), '#acero'), pieza((11.8, 11, 2), (13.6, 12, 5), '#acero'), pieza((7.6, 19, 3), (8.4, 23, 3.8), '#graf'), pieza((6.6, 23, 2.4), (9.4, 24, 4.4), '#verde', brillo='todo')]
    c = torso(mochila)
    c += [pieza((5, 12.6, 11.6), (7.4, 15, 11.8), '#cruz', south=fc('#cruz', uv=[0, 0, 16, 16]))]
    modelo('medico_cuerpo', MEDICO, c)
    modelo('medico_cabeza', MEDICO, [
        pieza((6.4, 7.4, 6.4), (9.6, 9, 9.6), '#graf'), pieza((5, 8.6, 5), (11, 13.8, 10.8), '#blin'), pieza((4.5, 13, 4.5), (11.5, 15.6, 11.3), '#blin'),
        pieza((5.2, 10.4, 10.8), (10.8, 12.4, 11.4), '#luz', brillo='todo'), pieza((6, 8.6, 10.8), (10, 10, 12), '#graf'), pieza((5.2, 8.4, 11), (6.6, 9.8, 12.4), '#acero'), pieza((9.4, 8.4, 11), (10.8, 9.8, 12.4), '#acero'),
        pieza((6.5, 13.4, 11.3), (9.5, 15.4, 11.5), '#cruz', south=fc('#cruz', uv=[0, 0, 16, 16])), pieza((7, 15.6, 5), (9, 16.2, 10.8), '#verde', brillo='todo')])
    # el emisor: un aro con el rayo que sale del centro
    emisor = [pieza((4.6, 4.2, 9), (7.4, 7, 19), '#blin'), pieza((4.4, 4, 13), (7.6, 7.2, 14), '#verde', brillo='todo'), pieza((5.2, 4.8, 19), (6.8, 6.4, 22), '#tubo_a'),
              pieza((3.6, 3.2, 21), (8.4, 8, 22.4), '#acero', south=fc('#boca', uv=[1, 1, 15, 15])), pieza((5.3, 4.9, 22.4), (6.7, 6.3, 23.4), '#verde', brillo='todo'),
              pieza((5, 7, 10), (7, 9, 15), '#verde', brillo='todo'), pieza((4.8, 9, 9.6), (7.2, 9.5, 15.4), '#acero')]
    modelo('medico_brazos', MEDICO, brazos_arma(emisor))


def build_saboteador():
    modelo('saboteador_pierna', SABOT, pierna(ancho=1.6))
    capa = [pieza((4, 5, 4.2), (12, 18.6, 5.2), '#tela', rot=giro('x', 0, (8, 18, 5))), pieza((4.6, 0.6, 3.6), (11.4, 5, 4.4), '#tela'),
            pieza((6, 13, 3), (10, 17, 4.2), '#graf'), pieza((6.6, 14, 2.8), (9.4, 16, 3), '#luz', brillo='todo'),
            pieza((3, 16.6, 5), (4.2, 18.8, 10.6), '#tela'), pieza((11.8, 16.6, 5), (13, 18.8, 10.6), '#tela')]
    modelo('saboteador_cuerpo', SABOT, torso(capa))
    # la capucha, con la visera en sombra
    modelo('saboteador_cabeza', SABOT, [
        pieza((6.4, 7.4, 6.4), (9.6, 9, 9.6), '#graf'), pieza((5.2, 8.4, 5.4), (10.8, 13.4, 10.6), '#osc'),
        pieza((4.4, 13, 4), (11.6, 15, 11.6), '#tela'), pieza((4.4, 8, 4), (5.4, 13, 11.6), '#tela'), pieza((10.6, 8, 4), (11.6, 13, 11.6), '#tela'),
        pieza((5.4, 8, 3.6), (10.6, 13, 5.4), '#tela'), pieza((5.4, 14.6, 3), (10.6, 15.8, 9), '#tela', rot=giro('x', -22.5, (8, 15, 9))),
        pieza((5.8, 10.6, 10.6), (7.4, 11.8, 11), '#luz', brillo='todo'), pieza((8.6, 10.6, 10.6), (10.2, 11.8, 11), '#luz', brillo='todo'),
        pieza((6.2, 8.4, 10.6), (9.8, 9.8, 11.2), '#graf')])
    # el aparato, con dos antenas de horquilla
    ap = [pieza((3.6, 3.6, 13), (12.4, 6.4, 20), '#osc', up=fc('#caja', uv=[0, 0, 16, 16], glow=True)), pieza((4.4, 6.4, 19), (11.6, 9.6, 20), '#graf', north=fc('#caja', uv=[1, 1, 15, 8], glow=True)),
          pieza((5, 5, 20), (5.8, 5.8, 26), '#laton'), pieza((10.2, 5, 20), (11, 5.8, 26), '#laton'), pieza((4.7, 4.7, 24), (6.1, 6.1, 25.2), '#luz', brillo='todo'), pieza((9.9, 4.7, 24), (11.3, 6.1, 25.2), '#luz', brillo='todo'),
          pieza((7.6, 6.4, 13.6), (8.4, 13, 14.4), '#graf'), pieza((7.2, 13, 13.2), (8.8, 14.2, 14.8), '#roja', brillo='todo')]
    modelo('saboteador_brazos', SABOT, brazos_arma(ap, hombrera='#tela'))


# ====================================================================== el gusano de acero (cada pieza centrada en (8, 8, 8), hacia +z)
def anillo_tex(seed=1330):
    """Placa del gusano: acero oscuro, un canto gastado y una junta por la que se ve el fuego de dentro."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x, y, seed)
            t.px(x, y, R(GRAPH, 5 + (1 if n > 0.85 else -1 if n < 0.12 else 0)))
    t.hline(0, 15, 0, R(STEEL, 9)); t.hline(0, 15, 1, R(STEEL, 6)); t.hline(0, 15, 15, R(GRAPH, 1)); t.hline(0, 15, 14, R(GRAPH, 2))
    for x in (2, 12):
        bolt(t, x, 4, STEEL, 8); bolt(t, x, 10, STEEL, 8)
    for i in range(7):
        x, y = int(h2(i, 3, seed) * 13) + 1, int(h2(i, 4, seed) * 9) + 3
        t.px(x, y, R(COPPER, 4)); t.px(x + 1, y, R(COPPER, 3))
    for x in range(4, 12):
        t.px(x, 7, R(FIRE, 7 if x % 2 else 6)); t.px(x, 8, R(FIRE, 4))
    return t


def brasas_tex(fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x // 2, (y + fr * 2) // 2, 1331) * 0.6 + h2(x, y + fr * 2, 1332) * 0.4
            t.px(x, y, R(FIRE, 3 + int(n * 7)))
    return t


GUS = {'anillo': 'gusano_anillo', 'brasas': 'gusano_brasas', 'osc': 'vehiculo_oscuro', 'graf': 'grafito', 'acero': 'acero', 'aosc': 'acero_oscuro',
       'aviso': 'aviso', 'tubo': 'tubo_acero', 'boca': 'boca', 'roja': 'visor_rojo', 'particle': 'gusano_anillo'}


def octogono(r, z0, z1, tex, **otras):
    """Un prisma de ocho lados con el eje en z: dos cajas alargadas cruzadas y otras dos giradas 45 grados."""
    s = r * math.tan(math.pi / 8)
    els = []
    for g in (0, 45):
        rot = giro('z', g, (8, 8, 8)) if g else None
        els += [pieza((8 - r, 8 - s, z0), (8 + r, 8 + s, z1), tex, rot=rot, **otras), pieza((8 - s, 8 - r, z0), (8 + s, 8 + r, z1), tex, rot=rot, **otras)]
    return els


def build_gusano():
    save(anillo_tex(), 'gusano_anillo'); save(strip([brasas_tex(i) for i in range(8)]), 'gusano_brasas', anim={'frametime': 3})
    # un anillo: por dentro arde, por fuera la placa, y dos aletas
    a = octogono(12.4, -4, 20, '#osc') + octogono(12.9, 14.6, 17.4, '#brasas', brillo='todo') + octogono(15.4, -1, 13.6, '#anillo')
    for g in (0, 45):
        rot = giro('z', g, (8, 8, 8)) if g else None
        a += [pieza((7, 23, 2), (9, 25.4, 8), '#acero', rot=rot), pieza((7, -9.4, 2), (9, -7, 8), '#acero', rot=rot)]
    modelo('gusano_anillo', GUS, a)
    c = octogono(9, 6, 20, '#osc') + octogono(11.8, 9, 17, '#anillo') + octogono(6.4, -2, 7, '#anillo') + octogono(9.3, 7, 8.6, '#brasas', brillo='todo')
    c += [pieza((6.4, 6.4, -14), (9.6, 9.6, -2), '#tubo'), pieza((7.2, 7.2, -16), (8.8, 8.8, -14), '#acero')]
    modelo('gusano_cola', GUS, c)
    # la cabeza: una boca redonda en llamas, dientes alrededor, cuatro ojos y una cresta
    h = octogono(13, -8, 6, '#osc') + octogono(16.4, -5, 8, '#anillo') + octogono(14.4, 8, 14, '#osc') + octogono(12.2, 13.6, 14.3, '#brasas', brillo='todo') + octogono(15.6, 11, 13.4, '#aviso')
    for g in (-22.5, 22.5):
        rot = giro('z', g, (8, 8, 8))
        h += [pieza((3.4, 22.6, 6.4), (6.4, 25, 9.6), '#osc', rot=rot, south=fc('#roja', uv=[0, 0, 16, 16], glow=True)), pieza((9.6, 22.6, 6.4), (12.6, 25, 9.6), '#osc', rot=rot, south=fc('#roja', uv=[0, 0, 16, 16], glow=True))]
    h += [pieza((7, 24, -6), (9, 29, 2), '#acero', rot=giro('x', 22.5, (8, 24, -2))), pieza((7.2, 24, -10), (8.8, 27.4, -5), '#acero', rot=giro('x', 22.5, (8, 24, -8)))]
    modelo('gusano_cabeza', GUS, h)
    # la mandíbula: sale hacia +z y se curva hacia dentro
    modelo('gusano_mandibula', GUS, [
        pieza((4.4, 6, 4), (11.6, 11, 12), '#osc'), pieza((5, 7, 12), (11, 11, 20), '#anillo'), pieza((5.8, 6.4, 19), (10.2, 10, 25), '#acero', rot=giro('x', 22.5, (8, 8, 19))),
        pieza((6.8, 3.4, 23), (9.2, 6.4, 29), '#acero', rot=giro('x', 22.5, (8, 6, 23))), pieza((4.2, 7.4, 5), (4.4, 9.6, 11), '#brasas', brillo='todo'), pieza((11.6, 7.4, 5), (11.8, 9.6, 11), '#brasas', brillo='todo'),
        pieza((6.4, 4.6, 13), (9.6, 7, 15), '#acero'), pieza((6.4, 5, 17), (9.6, 7, 18.6), '#acero')])
    # la broca, un cono de discos girados
    b = []
    for i, (r, z) in enumerate(((7, 4), (6, 7), (5, 10), (4, 13), (3, 16), (2, 19), (1, 22))):
        ang = (0, 22.5, 45, -22.5)[i % 4]
        b.append(pieza((8 - r, 8 - r * 0.72, z), (8 + r, 8 + r * 0.72, z + 3), '#acero' if i % 2 else '#aosc', rot=giro('z', ang, (8, 8, 8)) if ang else None))
        ang2 = (45, -22.5, 0, 22.5)[i % 4]
        b.append(pieza((8 - r * 0.8, 8 - r * 0.8, z + 0.3), (8 + r * 0.8, 8 + r * 0.8, z + 2.6), '#tubo', rot=giro('z', ang2, (8, 8, 8)) if ang2 else None))
    modelo('gusano_broca', GUS, b)


def roca_ardiente(fr=0):
    """Roca negra con las grietas al rojo."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            a = abs(h2((x + 1) // 3, y // 3, 1340) - h2(x // 3, (y + 1) // 3, 1340))
            g = abs(math.sin(x * 0.9 + 2.2 * math.sin(y * 0.7)) + math.cos(y * 0.8 + x * 0.35))
            if g < 0.26:
                t.px(x, y, R(FIRE, 8 + (x + y + fr) % 3))
            elif g < 0.5:
                t.px(x, y, R(FIRE, 4 + (x + fr) % 2))
            else:
                t.px(x, y, R(GRAPH, 1 + int(h2(x, y, 1341) * 3) + (1 if a > 0.5 else 0)))
    return t


def build_meteorito():
    save(strip([roca_ardiente(i) for i in range(3)]), 'meteorito', anim={'frametime': 4})
    r = {'r': 'meteorito', 'particle': 'meteorito'}
    modelo('meteorito', r, [pieza((1, 2, 1), (15, 14, 15), '#r', brillo='todo'), pieza((2.6, 0.4, 2), (13, 15.8, 13.6), '#r', brillo='todo', rot=giro('y', 45, (8, 8, 8))),
                            pieza((0, 4, 3), (16, 12.6, 12), '#r', brillo='todo', rot=giro('z', 22.5, (8, 8, 8))), pieza((3, 3, -0.4), (12, 13, 16.4), '#r', brillo='todo', rot=giro('x', 22.5, (8, 8, 8)))])


def build_v4():
    build_personajes_tex(); build_soldado(); build_medico(); build_saboteador(); build_gusano(); build_meteorito()


if __name__ == '__main__':
    build_v4()
    print('hecho')

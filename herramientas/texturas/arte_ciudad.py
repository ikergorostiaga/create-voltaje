"""Los bloques de la Ciudad de Neón (Voltaje: Cromo 0.4.0): fachadas, calles, luces, y las máquinas de la calle.
    python3 arte_ciudad.py [ver X.png]
Los coches están en coches_ciudad.py; los anuncios y el horizonte, en anuncios_ciudad.py; la gente, en pieles_cromo.py.
"""
import math
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import arte_cromo as ac
from arte_cromo import B, CIAN, CROMO, NEGRO, ROSA, blockstate, modelo, objeto, pieza
from geo import box, fc
from piezas import giro
import px
from px import AMBER, GREEN, HAZ, PURPLE, R, RED, STEEL, Tex, h2, lerpc, ramp, save as _save

HORM = ramp('#15171c', '#1c1f26', '#242830', '#2c313a', '#353b45', '#3f4650', '#4a525d', '#57606b')
ACERO = ramp('#0c1018', '#121823', '#19212f', '#212b3c', '#2a364a', '#35435a', '#42526b', '#51637e')
ASFA = ramp('#0a0b10', '#0f1117', '#14171e', '#1a1d26', '#21252f', '#2a2f3b', '#363d4b', '#4a5365')
OXIDO = ramp('#1a0d08', '#2c150c', '#432011', '#5c2d17', '#77401f', '#92562a', '#a96e3c', '#c08b55')
AMAR = ramp('#4a3a05', '#7d6208', '#b38d0c', '#e0b414', '#ffd52e', '#ffe877', '#fff6c4', '#ffffff')
VERD = ramp('#06381b', '#0a5f2c', '#0f9443', '#1ec860', '#3cff8a', '#93ffbd', '#d8ffe6', '#ffffff')
NARA = ramp('#47200a', '#7a350b', '#b4500c', '#e67414', '#ff9a2e', '#ffc07a', '#ffe4c4', '#ffffff')
ROJO = ramp('#3c060a', '#6d0a12', '#a8101e', '#de1f30', '#ff4252', '#ff8d96', '#ffd3d7', '#ffffff')
MORA = ramp('#200a48', '#3a1280', '#5a1ebc', '#7d34ea', '#a05cff', '#c59aff', '#e8d8ff', '#ffffff')
BLAN = ramp('#5d6a7a', '#8795a6', '#aebaca', '#ccd6e2', '#e4ecf5', '#f2f7fc', '#fbfdff', '#ffffff')
NEONES = {'cian': CIAN, 'rosa': ROSA, 'morado': MORA, 'amarillo': AMAR, 'verde': VERD, 'naranja': NARA, 'rojo': ROJO, 'blanco': BLAN}


def save(t, nombre, anim=None):
    _save(t, nombre.split('/')[1], anim=anim)


def giros(nombre):
    """Las cuatro orientaciones de una máquina: el modelo mira al sur."""
    return {f: {'model': B(nombre), **({'y': y} if y else {})} for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270))}


def cubo(nombre, lado, tapa=None, luz=None):
    """Un cubo: la misma textura en los cuatro lados y otra arriba y abajo. Con luz: una capa que brilla encima."""
    t = {'lado': lado, 'tapa': tapa or lado, 'particle': lado}
    els = [box((0, 0, 0), (16, 16, 16), {c: fc('#lado' if c in ac.LADOS else '#tapa', c) for c in (*ac.LADOS, 'up', 'down')})]
    if luz:
        t['luz'] = luz
        els.append(box((0, 0, 0), (16, 16, 16), {c: fc('#luz', c, glow=True) for c in ac.LADOS}, shade=False))
    modelo(nombre, t, els)


def variantes(nombre, lista):
    """lista: [(modelo, peso)]."""
    blockstate(nombre, {'variants': {'': [{'model': B(m), 'weight': p} for m, p in lista]}})


# ====================================================================== las fachadas
def muro(r, k, semilla, manchas=0.5):
    t = Tex()
    for y in range(16):
        for x in range(16):
            v = k + (h2(x, y, semilla) - 0.5) * 1.1 - (0.8 if h2(x, 0, semilla + 3) < 0.16 and h2(x, y // 5, semilla + 4) < manchas else 0)
            t.px(x, y, R(r, int(v + 0.5)))
    return t


def marco(t, x0, y0, x1, y1, r, k):
    """Un marco hundido: sombra arriba y a la izquierda, luz abajo y a la derecha."""
    t.border(x0, y0, x1, y1, R(r, k - 2), R(r, k + 2))


def cristal(t, x0, y0, x1, y1):
    """Una ventana apagada: el cielo morado reflejado, y una raya de luz."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            f = (y - y0) / max(1, y1 - y0)
            c = lerpc((38, 22, 62, 255), (10, 12, 22, 255), f)
            d = (x - x0) + (y - y0)
            if d in (6, 7):
                c = lerpc(c, (96, 110, 160, 255), 0.45)
            elif d == 10:
                c = lerpc(c, (96, 110, 160, 255), 0.2)
            t.px(x, y, c)


SILUETA = ('..xx..', '..xx..', '.xxxx.', '.xxxx.', '.xxxx.', '.xxxx.')
PLANTA = ('x..x.', '.xx.x', 'x.xx.', '.xxx.', '..x..', '.xxx.')


def pon(t, filas, x0, y0, c):
    for y, f in enumerate(filas):
        for x, k in enumerate(f):
            if k == 'x':
                t.px(x0 + x, y0 + y, c)


def interior(x0, y0, x1, y1, arriba, abajo):
    """La luz de dentro: más fuerte arriba, donde está la lámpara."""
    t = Tex()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            f = (y - y0) / (y1 - y0)
            borde = 0.12 if x in (x0, x1) else 0
            t.px(x, y, lerpc(arriba, abajo, min(1, f * 0.9 + borde)))
    return t


def ventanas():
    save(muro(HORM, 3, 11), 'block/tejado_ciudad')
    # la oficina: de lado a lado, para que las de al lado se junten en una cinta de cristal
    def base_oficina():
        t = muro(ACERO, 3, 21, 0.2)
        t.hline(0, 15, 0, R(ACERO, 6)); t.hline(0, 15, 1, R(ACERO, 4)); t.hline(0, 15, 2, R(ACERO, 1)); t.hline(0, 15, 13, R(ACERO, 6)); t.hline(0, 15, 14, R(ACERO, 4)); t.hline(0, 15, 15, R(ACERO, 2))
        cristal(t, 0, 3, 15, 12)
        t.vline(0, 3, 12, R(ACERO, 2)); t.vline(15, 3, 12, R(ACERO, 5)); t.vline(8, 3, 12, R(ACERO, 1))
        return t
    save(base_oficina(), 'block/ventana_oficina')
    osc = lambda c: lerpc(c, (8, 10, 20, 255), 0.82)
    luces = [((214, 240, 255, 255), (120, 178, 214, 255)), ((255, 244, 214, 255), (214, 170, 108, 255)), ((186, 236, 255, 255), (70, 136, 190, 255)), ((236, 246, 255, 255), (150, 178, 200, 255))]
    for n, (a, b) in enumerate(luces):
        t = interior(1, 3, 14, 12, a, b)
        for x in (3, 4, 5, 10, 11, 12):     # los fluorescentes del techo
            t.px(x, 3, (255, 255, 255, 255))
        if n == 0:      # dos mesas con su pantalla
            for x in (3, 10):
                t.rect(x, 8, x + 2, 9, osc(b)); t.px(x + 1, 8, (90, 230, 255, 255)); t.hline(x - 1, x + 3, 11, osc(b)); t.px(x + 1, 10, osc(b))
            t.hline(1, 14, 12, osc(b))
        elif n == 1:    # uno que se queda hasta tarde
            pon(t, SILUETA, 9, 6, osc(b)); t.hline(1, 14, 12, osc(b)); t.rect(2, 9, 5, 9, osc(b)); t.vline(3, 10, 11, osc(b))
        elif n == 2:    # los servidores: filas de luces
            for y in range(4, 12, 2):
                t.hline(1, 14, y, osc(b))
                for x in range(2, 14, 2):
                    t.px(x, y, (60, 255, 150, 255) if h2(x, y, 33) > 0.4 else (255, 70, 90, 255))
        else:           # la persiana
            for y in range(4, 10, 2):
                t.hline(1, 14, y, lerpc(b, (40, 50, 70, 255), 0.55))
        t.vline(8, 3, 12, R(ACERO, 1))
        save(t, f'block/ventana_oficina_{n}')
        cubo(f'ventana_oficina_{n}', 'ventana_oficina', 'tejado_ciudad', f'ventana_oficina_{n}')
    cubo('ventana_oficina', 'ventana_oficina', 'tejado_ciudad')
    variantes('ventana_oficina', [('ventana_oficina', 9), ('ventana_oficina_0', 4), ('ventana_oficina_1', 2), ('ventana_oficina_2', 1), ('ventana_oficina_3', 3)])

    # la vivienda: hormigón, ventana con marco, y debajo el aire acondicionado o la ropa
    def base_vivienda(debajo):
        t = muro(HORM, 4, 41)
        t.hline(0, 15, 0, R(HORM, 6)); t.hline(0, 15, 15, R(HORM, 1))
        t.rect(2, 2, 13, 11, R(HORM, 2)); marco(t, 2, 2, 13, 11, HORM, 4)
        cristal(t, 3, 3, 12, 10)
        t.vline(7, 3, 10, R(HORM, 2)); t.vline(8, 3, 10, R(HORM, 5))
        if debajo:
            t.rect(4, 12, 10, 14, R(CROMO, 4)); t.hline(4, 10, 12, R(CROMO, 6)); t.hline(4, 10, 14, R(CROMO, 2))
            for x in (5, 7, 9):
                t.px(x, 13, R(NEGRO, 3))
            t.px(11, 13, R(NARA, 4)); t.vline(12, 12, 15, R(HORM, 1))
        else:
            t.hline(1, 14, 12, R(HORM, 7)); t.hline(1, 14, 13, R(HORM, 1))
        return t
    save(base_vivienda(True), 'block/ventana_vivienda'); save(base_vivienda(False), 'block/ventana_vivienda_b')
    luces = [((255, 224, 160, 255), (226, 134, 62, 255)), ((255, 196, 120, 255), (190, 96, 44, 255)), ((120, 200, 255, 255), (40, 70, 170, 255)), ((255, 150, 226, 255), (170, 40, 150, 255)), ((255, 240, 200, 255), (232, 180, 110, 255))]
    for n, (a, b) in enumerate(luces):
        t = interior(3, 3, 12, 10, a, b)
        if n == 0:      # las cortinas abiertas
            for y in range(3, 11):
                for x in (3, 4, 11, 12):
                    t.px(x, y, lerpc((210, 60, 80, 255), (120, 26, 50, 255), (y - 3) / 8 + (0.2 if x in (4, 11) else 0)))
        elif n == 1:    # alguien mirando
            pon(t, SILUETA, 6, 5, osc(b))
        elif n == 2:    # la tele
            t.rect(9, 6, 12, 8, (226, 246, 255, 255)); t.hline(9, 12, 9, osc(b)); pon(t, ('.xx.', '.xx.', 'xxxx'), 3, 8, osc(b))
        elif n == 3:    # una planta y luces de colores
            pon(t, PLANTA, 3, 5, osc(b)); [t.px(x, 3 + (x % 2), (255, 240, 120, 255)) for x in range(4, 12, 2)]
        else:           # el estor a medio bajar
            for y in range(3, 7):
                t.hline(3, 12, y, lerpc(a, (170, 120, 70, 255), 0.25 + 0.3 * (y % 2)))
        t.vline(7, 3, 10, R(HORM, 2)); t.vline(8, 3, 10, R(HORM, 4))
        save(t, f'block/ventana_vivienda_{n}')
        cubo(f'ventana_vivienda_{n}', 'ventana_vivienda' if n % 2 else 'ventana_vivienda_b', 'tejado_ciudad', f'ventana_vivienda_{n}')
    cubo('ventana_vivienda', 'ventana_vivienda', 'tejado_ciudad'); cubo('ventana_vivienda_b', 'ventana_vivienda_b', 'tejado_ciudad')
    variantes('ventana_vivienda', [('ventana_vivienda', 4), ('ventana_vivienda_b', 5), ('ventana_vivienda_0', 2), ('ventana_vivienda_1', 1), ('ventana_vivienda_2', 2), ('ventana_vivienda_3', 1), ('ventana_vivienda_4', 2)])

    # la nave: chapa ondulada con un ventanal de cuadros sucios
    t = oxidada(61, 0.35)
    t.rect(1, 3, 14, 11, R(OXIDO, 1)); cristal(t, 2, 4, 13, 10)
    for x in (5, 6, 9, 10):
        t.vline(x, 4, 10, R(OXIDO, 1 if x in (5, 9) else 3)) if x in (5, 9) else None
    t.hline(2, 13, 7, R(OXIDO, 2)); t.hline(1, 14, 12, R(OXIDO, 6))
    save(t, 'block/ventana_nave')
    for n, (a, b) in enumerate((((255, 190, 96, 255), (200, 88, 24, 255)), ((190, 255, 180, 255), (50, 140, 80, 255)))):
        t = interior(2, 4, 13, 10, a, b)
        for x in (5, 9):
            t.vline(x, 4, 10, R(OXIDO, 1))
        t.hline(2, 13, 7, R(OXIDO, 1))
        for x, y in ((3, 5), (11, 9), (7, 8)):      # cristales rotos y tapados
            t.px(x, y, osc(b)); t.px(x + 1, y, osc(b))
        save(t, f'block/ventana_nave_{n}'); cubo(f'ventana_nave_{n}', 'ventana_nave', 'chapa_oxidada', f'ventana_nave_{n}')
    cubo('ventana_nave', 'ventana_nave', 'chapa_oxidada')
    variantes('ventana_nave', [('ventana_nave', 6), ('ventana_nave_0', 2), ('ventana_nave_1', 1)])


def oxidada(semilla, limpio=0.5):
    """Chapa ondulada: cada onda con su luz y su sombra, y el óxido que chorrea."""
    t = Tex()
    onda = (1.4, 0.7, -0.9, -1.6)
    for y in range(16):
        for x in range(16):
            ox = h2(x // 2, y // 3, semilla) * 0.6 + h2(x, y, semilla + 1) * 0.4 + (0.25 if h2(x, 3, semilla) < 0.3 else 0)
            c = R(OXIDO, int(4 + onda[x % 4] + (h2(x, y, semilla + 2) - 0.5) * 1.4))
            if ox < limpio:
                c = lerpc(c, R(CROMO, int(3 + onda[x % 4])), 0.72)
            t.px(x, y, c)
    t.hline(0, 15, 15, R(OXIDO, 1)); t.hline(0, 15, 0, R(OXIDO, 6))
    for x in (1, 9):
        t.px(x, 1, R(CROMO, 7)); t.px(x, 2, R(OXIDO, 0))
    return t


def muros():
    # el panel de los rascacielos
    def panel(n):
        t = muro(ACERO, 3, 71 + n, 0.15)
        t.hline(0, 15, 0, R(ACERO, 6)); t.vline(0, 0, 15, R(ACERO, 5)); t.hline(0, 15, 15, R(ACERO, 0)); t.vline(15, 0, 15, R(ACERO, 1))
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            t.px(x, y, R(ACERO, 7)); t.px(x, y + 1, R(ACERO, 0))
        if n == 1:
            t.hline(1, 14, 7, R(ACERO, 0)); t.hline(1, 14, 8, R(ACERO, 6))
        if n == 2:
            t.rect(4, 4, 11, 11, R(ACERO, 1)); marco(t, 4, 4, 11, 11, ACERO, 3)
            for y in (5, 7, 9):
                t.hline(5, 10, y, R(ACERO, 5)); t.hline(5, 10, y + 1, R(ACERO, 0))
        return t
    for n in range(3):
        save(panel(n), 'block/panel_ciudad' + (f'_{n}' if n else '')); cubo('panel_ciudad' + (f'_{n}' if n else ''), 'panel_ciudad' + (f'_{n}' if n else ''))
    variantes('panel_ciudad', [('panel_ciudad', 6), ('panel_ciudad_1', 3), ('panel_ciudad_2', 1)])

    def hormigon(n):
        t = muro(HORM, 4, 81 + 7 * n, 0.8)
        t.hline(0, 15, 0, R(HORM, 5)); t.hline(0, 15, 15, R(HORM, 2))
        if n == 3:      # los agujeros del encofrado
            for x, y in ((3, 4), (12, 4), (3, 11), (12, 11)):
                t.px(x, y, R(HORM, 1)); t.px(x, y + 1, R(HORM, 6))
        if n == 1:
            for x, y in ((5, 1), (5, 2), (6, 3), (6, 4), (7, 5), (7, 6), (8, 7), (7, 8), (7, 9), (8, 10)):
                t.px(x, y, R(HORM, 0)); t.px(x + 1, y, R(HORM, 5))
        if n == 2:      # una pintada
            for k, f in enumerate(('.xx..x..x', 'x....x..x', '.xx..xxxx', '...x.x..x', 'xxx..x..x')):
                for x, c in enumerate(f):
                    if c == 'x':
                        t.px(3 + x, 5 + k, R(ROSA if k < 3 else CIAN, 3))
        return t
    for n in range(4):
        s = f'_{n}' if n else ''
        save(hormigon(n), 'block/hormigon_ciudad' + s); cubo('hormigon_ciudad' + s, 'hormigon_ciudad' + s, 'hormigon_ciudad')
    variantes('hormigon_ciudad', [('hormigon_ciudad', 24), ('hormigon_ciudad_1', 4), ('hormigon_ciudad_2', 1), ('hormigon_ciudad_3', 9)])
    save(oxidada(91), 'block/chapa_oxidada'); save(oxidada(97, 0.25), 'block/chapa_oxidada_1')
    cubo('chapa_oxidada', 'chapa_oxidada'); cubo('chapa_oxidada_1', 'chapa_oxidada_1')
    variantes('chapa_oxidada', [('chapa_oxidada', 1), ('chapa_oxidada_1', 1)])


# ====================================================================== el suelo
def charco(t, semilla, manchas, luz):
    """Un charco hecho de varias manchas redondas: el cielo oscuro reflejado, y un neón que se alarga en el agua."""
    for y in range(16):
        for x in range(16):
            q = sum(math.exp(-(((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2)) for cx, cy, rx, ry in manchas)
            if q > 0.42:
                cx, cy = manchas[0][:2]
                k = math.exp(-((x - cx) / 1.7) ** 2) * (0.62 if y % 3 else 0.38) * min(1, (q - 0.42) * 2.4)
                t.px(x, y, lerpc((17, 20, 34, 255), (*luz, 255), k * 0.62))
            elif q > 0.36:
                t.px(x, y, lerpc(t.get(x, y), (6, 7, 12, 255), 0.5))


def suelo():
    def firme(semilla):
        t = Tex()
        for y in range(16):
            for x in range(16):
                q = h2(x, y, semilla)
                t.px(x, y, R(ASFA, 1 if q < 0.2 else 5 if q > 0.95 else 4 if q > 0.86 else 2 if q < 0.6 else 3))
        return t
    for n in range(4):
        t = firme(101 + n)
        if n == 1:
            charco(t, 111, ((6, 7, 4.6, 3), (10, 9.5, 3.6, 2.6), (4, 10, 2.4, 2)), (70, 214, 255))
        if n == 2:
            charco(t, 112, ((9, 6, 3.4, 4), (6, 9.5, 3.6, 2.8), (11.5, 10, 2.2, 2.4)), (255, 76, 200))
        if n == 3:      # una grieta y un remiendo
            t.rect(8, 9, 14, 13, R(ASFA, 1)); t.border(8, 9, 14, 13, R(ASFA, 4), R(ASFA, 0))
            for x, y in ((1, 3), (2, 3), (3, 4), (4, 4), (5, 5), (6, 5)):
                t.px(x, y, R(ASFA, 0))
        s = f'_{n}' if n else ''
        save(t, 'block/asfalto' + s); cubo('asfalto' + s, 'asfalto', 'asfalto' + s)

    def gasta(t, x, y, c, semilla):
        """La pintura, comida por las ruedas."""
        if h2(x, y, semilla) > 0.16:
            t.px(x, y, lerpc(c, t.get(x, y), 0.1 + 0.25 * h2(x, y, semilla + 1)))
    t = firme(131)
    for x in range(16):
        for y in (6, 7, 8, 9):
            gasta(t, x, y, R(AMAR, 3 if y != 9 else 2), 132)
    save(t, 'block/asfalto_raya')
    t = firme(135)
    for x in range(16):
        for y in range(16):
            if 2 <= y % 8 <= 5:
                gasta(t, x, y, R(BLAN, 2 if y % 8 != 5 else 1), 136)
    save(t, 'block/asfalto_cebra')
    t0 = {'lado': 'asfalto', 'particle': 'asfalto'}
    for n in ('raya', 'cebra'):
        modelo(f'asfalto_{n}', {**t0, 'dib': f'asfalto_{n}'}, [box((0, 0, 0), (16, 16, 16), {**{c: fc('#lado', c) for c in (*ac.LADOS, 'down')}, 'up': fc('#dib', 'up')})])
    # la raya corre a lo largo de x, y las bandas del paso de cebra también (la calle va en x y la gente cruza en z)
    blockstate('asfalto', {'variants': {'dibujo=0': [{'model': B('asfalto'), 'weight': 10}, {'model': B('asfalto'), 'y': 90, 'weight': 10}, {'model': B('asfalto_1'), 'weight': 1}, {'model': B('asfalto_1'), 'y': 180, 'weight': 1},
                                                             {'model': B('asfalto_2'), 'weight': 1}, {'model': B('asfalto_2'), 'y': 180, 'weight': 1}, {'model': B('asfalto_3'), 'weight': 2}],
                                        'dibujo=1': {'model': B('asfalto_raya')}, 'dibujo=2': {'model': B('asfalto_raya'), 'y': 90}, 'dibujo=3': {'model': B('asfalto_cebra')}, 'dibujo=4': {'model': B('asfalto_cebra'), 'y': 90}}})

    # la acera: losas de medio bloque, alguna mojada
    def losa(n):
        t = Tex()
        for y in range(16):
            for x in range(16):
                cual = h2(x // 8, y // 8, 141 + n)
                k = 4.4 + (cual - 0.5) * 1.6 + (h2(x, y, 142 + n) - 0.5) * 1.1
                if x % 8 == 0 or y % 8 == 0:
                    k = 1.4
                elif x % 8 == 1 or y % 8 == 1:
                    k += 1
                elif x % 8 == 7 or y % 8 == 7:
                    k -= 0.8
                t.px(x, y, R(HORM, int(k + 0.5)))
        if n == 1:
            charco(t, 145, ((9.5, 9, 3.6, 2.4), (6, 10.5, 2.8, 1.8)), (170, 100, 255))
        if n == 2:      # la tapa de registro
            t.rect(9, 9, 15, 15, R(ACERO, 3)); t.border(9, 9, 15, 15, R(ACERO, 6), R(ACERO, 0)); [t.hline(10, 14, y, R(ACERO, 1)) for y in (11, 13)]
        return t
    for n in range(3):
        s = f'_{n}' if n else ''
        save(losa(n), 'block/acera_ciudad' + s); cubo('acera_ciudad' + s, 'hormigon_ciudad', 'acera_ciudad' + s)
    blockstate('acera_ciudad', {'variants': {'': [{'model': B('acera_ciudad'), 'weight': 12}, {'model': B('acera_ciudad'), 'y': 90, 'weight': 12}, {'model': B('acera_ciudad_1'), 'weight': 2}, {'model': B('acera_ciudad_2'), 'weight': 1}]}})

    # la rejilla: barras de acero, y debajo el calor
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, lerpc((255, 120, 30, 255), (70, 16, 10, 255), min(1, math.hypot(x - 7.5, y - 7.5) / 9)))
    save(t, 'block/rejilla_fuego')
    t = Tex()
    t.border(0, 0, 15, 15, R(CROMO, 5), R(CROMO, 2)); t.border(1, 1, 14, 14, R(CROMO, 1), R(CROMO, 3))
    for y in range(3, 13, 3):
        t.hline(2, 13, y, R(CROMO, 5)); t.hline(2, 13, y + 1, R(CROMO, 2))
    for x in (5, 10):
        t.vline(x, 2, 13, R(CROMO, 4))
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)):
        t.px(x, y, R(CROMO, 8))
    save(t, 'block/rejilla_vapor')
    modelo('rejilla_vapor', {'lado': 'asfalto', 'reja': 'rejilla_vapor', 'fuego': 'rejilla_fuego', 'particle': 'rejilla_vapor'}, [
        box((0, 0, 0), (16, 14, 16), {**{c: fc('#lado', c, uv=[0, 2, 16, 16]) for c in ac.LADOS}, 'down': fc('#lado', 'down'), 'up': fc('#fuego', glow=True)}),
        box((0, 14, 0), (16, 16, 16), {**{c: fc('#reja', c, uv=[0, 0, 16, 2]) for c in ac.LADOS}, 'up': fc('#reja', 'up'), 'down': fc('#reja')})])
    blockstate('rejilla_vapor', {'variants': {'': {'model': B('rejilla_vapor')}}})


# ====================================================================== las luces de neón
def neones():
    for n, r in NEONES.items():
        t = Tex()
        for y in range(16):
            for x in range(16):
                # el tubo de dentro: blanco en el centro de cada cara, y el color hacia el borde
                d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
                k = 5.9 - 1.9 * d ** 2.2 + (0.35 if (x + y) % 16 < 4 else 0)
                i = max(0, min(6.999, k)); t.px(x, y, lerpc(r[int(i)], r[int(i) + 1], i % 1))
        save(t, f'block/luz_neon_{n}')
        modelo(f'luz_neon_{n}', {'a': f'luz_neon_{n}', 'particle': f'luz_neon_{n}'}, [box((0, 0, 0), (16, 16, 16), {c: fc('#a', c, glow=True) for c in (*ac.LADOS, 'up', 'down')}, shade=False)])
        blockstate(f'luz_neon_{n}', {'variants': {'': {'model': B(f'luz_neon_{n}')}}})


# ====================================================================== las máquinas de la calle
def fuente(px_, negra=True):
    return ImageFont.truetype('/usr/share/fonts/opentype/inter/InterDisplay-%s.otf' % ('Black' if negra else 'Bold'), px_)


def lienzo(w, h, f, ss=6, sale=None):
    """Dibuja grande con PIL y lo reduce: f(dibujo, escala). sale: el tamaño de la textura, que tiene que ser múltiplo de 16 por los dos lados
    (si no, el juego les quita calidad de lejos a todas las demás)."""
    im = Image.new('RGBA', (w * ss, h * ss), (0, 0, 0, 0))
    f(ImageDraw.Draw(im), ss, im)
    if sale:
        w, h = sale
        im = im.resize((w * ss, h * ss), Image.LANCZOS)
    assert w % 16 == h % 16 == 0, (w, h)
    t = Tex(w, h)
    a = np.asarray(im).reshape(h, ss, w, ss, 4).astype(float)
    al = a[..., 3].mean((1, 3))
    rgb = (a[..., :3] * a[..., 3:4]).sum((1, 3)) / np.maximum(a[..., 3:4].sum((1, 3)), 1)
    t.a = np.dstack([rgb, np.where(al > 110, 255, 0)]).clip(0, 255).astype(np.uint8)
    return t


def bebidas():
    LATAS = [(230, 40, 60), (40, 200, 240), (250, 190, 30), (240, 60, 190), (70, 220, 110), (150, 90, 250)]

    def frente(d, s, im):
        d.rectangle((0, 0, 32 * s, 64 * s), (150, 14, 34)); d.rectangle((0, 0, 32 * s, s), (255, 110, 120)); d.rectangle((0, 62 * s, 32 * s, 64 * s), (60, 6, 16))
        # el rótulo
        d.rounded_rectangle((2 * s, 2 * s, 30 * s, 11 * s), s, (255, 236, 240)); d.text((16 * s, 6.6 * s), 'VOLTA', font=fuente(8 * s), fill=(214, 16, 44), anchor='mm')
        # el escaparate con sus baldas
        d.rounded_rectangle((2 * s, 13 * s, 23 * s, 44 * s), s, (8, 12, 26)); d.rounded_rectangle((3 * s, 14 * s, 22 * s, 43 * s), s, (178, 226, 255))
        for f in range(4):
            y = 14.5 + f * 7.2
            for c in range(4):
                x = 4.2 + c * 4.6
                col = LATAS[(f * 4 + c * 3 + f) % 6]
                d.rectangle((x * s, (y + 0.7) * s, (x + 3) * s, (y + 5.4) * s), col); d.rectangle((x * s, (y + 0.2) * s, (x + 3) * s, (y + 1) * s), (222, 230, 240)); d.rectangle(((x + 0.3) * s, (y + 1.2) * s, (x + 1) * s, (y + 5) * s), tuple(min(255, k + 90) for k in col))
                d.rectangle((x * s, (y + 2.7) * s, (x + 3) * s, (y + 3.7) * s), (255, 255, 255))
            d.rectangle((3 * s, (y + 5.4) * s, 22 * s, (y + 6.3) * s), (70, 96, 130))
        # el mando: pantalla, teclas, ranura
        d.rectangle((25 * s, 14 * s, 30 * s, 19 * s), (6, 20, 26)); d.rectangle((25.6 * s, 14.8 * s, 29.4 * s, 18 * s), (60, 255, 190))
        for f in range(4):
            for c in range(2):
                d.rectangle(((25.4 + c * 2.6) * s, (21 + f * 3) * s, (27.2 + c * 2.6) * s, (22.8 + f * 3) * s), (240, 220, 226) if (f + c) % 3 else (255, 200, 60))
        d.rectangle((25.4 * s, 35 * s, 29.6 * s, 36 * s), (20, 4, 8)); d.rectangle((25 * s, 39 * s, 30 * s, 42 * s), (20, 4, 8)); d.rectangle((25.6 * s, 39.6 * s, 29.4 * s, 41.4 * s), (56, 232, 255))
        # la boca por donde caen
        d.rounded_rectangle((3 * s, 47 * s, 29 * s, 58 * s), s, (20, 4, 10)); d.rounded_rectangle((4 * s, 48 * s, 28 * s, 57 * s), s, (44, 48, 60)); d.rectangle((5 * s, 49 * s, 27 * s, 50.4 * s), (110, 120, 140))
        d.text((16 * s, 54 * s), 'PUSH', font=fuente(5 * s), fill=(150, 160, 180), anchor='mm')
    t = lienzo(32, 64, frente); save(t, 'block/maquina_bebidas_frente')
    # lo que brilla: el rótulo, el escaparate y la pantalla
    g = t.copy(); m = np.zeros((64, 32), bool)
    m[2:11, 2:30] = m[14:43, 3:22] = m[14:19, 25:30] = m[39:42, 25:30] = True
    g.a[~m] = 0; save(g, 'block/maquina_bebidas_luz')
    c = Tex()
    for y in range(16):
        for x in range(16):
            c.px(x, y, R(ROJO, int(1.9 + (0.9 if (x + y * 2) % 16 < 4 else 0) - y * 0.05 + (h2(x, y, 161) - 0.5) * 0.8)))
    c.vline(0, 0, 15, R(ROJO, 3)); c.vline(15, 0, 15, R(ROJO, 0)); save(c, 'block/maquina_bebidas')
    T = {'c': 'maquina_bebidas', 'f': 'maquina_bebidas_frente', 'l': 'maquina_bebidas_luz', 'n': 'chapa_negra', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'neon': 'neon_cian', 'particle': 'maquina_bebidas'}
    els = [box((0.5, 1, 1), (15.5, 30, 14.5), {'east': fc('#c', uv=[0, 0, 13.5, 16]), 'west': fc('#c', uv=[0, 0, 13.5, 16]), 'north': fc('#n', uv=[0, 0, 15, 16]), 'up': fc('#c', uv=[0, 0, 15, 13.5]), 'down': fc('#n', uv=[0, 0, 15, 13.5]), 'south': fc('#f', uv=[0, 0, 16, 16])}),
           box((0.5, 1, 1), (15.5, 30, 14.52), {'south': fc('#l', uv=[0, 0, 16, 16], glow=True)}, shade=False),
           pieza((1, 0, 1.5), (15, 1, 14), '#n'), pieza((0.5, 30, 1), (15.5, 31, 15.5), '#cromo'),
           # el marco que sobresale, con su tubo de neón
           pieza((0.2, 1, 14.5), (1, 30, 15.5), '#cromo_v'), pieza((15, 1, 14.5), (15.8, 30, 15.5), '#cromo_v'), pieza((1, 24.7, 14.5), (15, 25.1, 15), '#cromo'), pieza((1, 8.4, 14.5), (15, 9, 15.4), '#cromo'),
           pieza((1, 29.4, 15), (15, 30, 15.4), '#neon', brillo='todo'), pieza((1, 24.4, 14.6), (15, 24.7, 14.9), '#neon', brillo='todo')]
    modelo('maquina_bebidas', T, els, display=ALTO)
    blockstate('maquina_bebidas', {'variants': {f'facing={f}': m for f, m in giros('maquina_bebidas').items()}})


ALTO = {'gui': {'rotation': [22, 215, 0], 'translation': [0, -3.4, 0], 'scale': [0.43, 0.43, 0.43]}, 'ground': {'translation': [0, 1, 0], 'scale': [0.2, 0.2, 0.2]}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -4, 0], 'scale': [0.45, 0.45, 0.45]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1, 0], 'scale': [0.28, 0.28, 0.28]}, 'firstperson_righthand': {'rotation': [0, 215, 0], 'translation': [0, -2, 0], 'scale': [0.3, 0.3, 0.3]}}


def cajero():
    def pantalla(d, s, im):
        d.rectangle((0, 0, 32 * s, 24 * s), (4, 26, 22)); d.rectangle((0, 0, 32 * s, 5 * s), (30, 220, 140)); d.text((16 * s, 2.7 * s), 'BANCO KW', font=fuente(5 * s), fill=(2, 30, 20), anchor='mm')
        d.text((9 * s, 13 * s), '₭', font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 13 * s), fill=(80, 255, 180), anchor='mm')
        for i, w in enumerate((11, 8, 10)):
            d.rectangle((17 * s, (8.5 + i * 3.6) * s, (17 + w) * s, (10.5 + i * 3.6) * s), (40, 170, 120))
        d.rectangle((2 * s, 20.5 * s, 30 * s, 22.5 * s), (20, 110, 80)); d.rectangle((2 * s, 20.5 * s, 21 * s, 22.5 * s), (110, 255, 200))
    save(lienzo(32, 24, pantalla, sale=(32, 32)), 'block/cajero_pantalla')

    def letrero(d, s, im):
        d.rectangle((0, 0, 32 * s, 12 * s), (4, 40, 30)); d.rectangle((s, s, 31 * s, 11 * s), (40, 255, 170)); d.text((16 * s, 6.3 * s), 'ATM 24H', font=fuente(7 * s), fill=(3, 44, 32), anchor='mm')
    save(lienzo(32, 12, letrero, sale=(32, 16)), 'block/cajero_letrero')

    def teclas(d, s, im):
        d.rectangle((0, 0, 16 * s, 16 * s), (26, 32, 42))
        for f in range(4):
            for c in range(4):
                col = ((235, 70, 80), (250, 200, 60), (60, 220, 130), (90, 110, 130))[f] if c == 3 else (176, 188, 202)
                d.rounded_rectangle(((1 + c * 3.7) * s, (1 + f * 3.7) * s, (3.8 + c * 3.7) * s, (3.8 + f * 3.7) * s), s * 0.5, col)
    save(lienzo(16, 16, teclas), 'block/cajero_teclas')
    T = {'n': 'chapa_negra', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'p': 'cajero_pantalla', 'l': 'cajero_letrero', 't': 'cajero_teclas', 'neon': 'luz_neon_verde', 'panel': 'panel_ciudad', 'j': 'junta', 'particle': 'panel_ciudad'}
    b = dict(brillo='todo')
    els = [pieza((1, 0, 1), (15, 13, 13), '#panel'), pieza((1, 13, 1), (15, 28, 8), '#panel'), pieza((0.6, 28, 0.8), (15.4, 30, 13.5), '#n'), pieza((0.6, 0, 0.8), (15.4, 1, 14), '#n'),
           # los costados, que tapan la pantalla de las miradas
           pieza((1, 13, 8), (2, 28, 12.6), '#n'), pieza((14, 13, 8), (15, 28, 12.6), '#n'),
           # la pantalla, inclinada; el letrero encima; la repisa con las teclas
           pieza((2.4, 14.6, 8.6), (13.6, 23.4, 9.2), '#n', south=fc('#p', uv=[0, 0, 16, 16], glow=True), rot=giro('x', -22.5, (8, 15, 9))),
           pieza((1.6, 24.4, 11.4), (14.4, 28, 13), '#n', south=fc('#l', uv=[0, 0, 16, 16], glow=True)),
           pieza((2, 12.6, 8.4), (14, 13.6, 14.6), '#cromo'), pieza((3, 13.6, 9.6), (8.2, 13.9, 13.8), '#n', up=fc('#t', uv=[0, 0, 16, 16])),
           # la ranura de la tarjeta y la del dinero
           pieza((9.4, 13.6, 10), (13.2, 14.4, 11.4), '#j'), pieza((9.8, 14.4, 10.4), (12.8, 14.5, 11), '#neon', **b), pieza((3.4, 7, 13), (12.6, 10, 13.8), '#cromo'), pieza((4.2, 7.9, 13.8), (11.8, 9.1, 13.9), '#j'), pieza((4.2, 9.2, 13.82), (11.8, 9.5, 13.95), '#neon', **b),
           pieza((3, 2.4, 13), (13, 5.4, 13.3), '#n')]
    for x in (0.7, 14.9):
        els.append(pieza((x, 1, 12.9), (x + 0.4, 28, 13.3), '#neon', **b))
    modelo('cajero', T, els, display=ALTO)
    blockstate('cajero', {'variants': {f'facing={f}': m for f, m in giros('cajero').items()}})


def caja_fuerte():
    def puerta(d, s, im):
        d.rectangle((0, 0, 32 * s, 64 * s), (70, 80, 92)); d.rectangle((0, 0, 32 * s, s), (170, 182, 194)); d.rectangle((0, 0, s, 64 * s), (150, 162, 176)); d.rectangle((31 * s, 0, 32 * s, 64 * s), (30, 36, 44)); d.rectangle((0, 63 * s, 32 * s, 64 * s), (24, 30, 38))
        d.rectangle((3 * s, 3 * s, 29 * s, 61 * s), (34, 40, 50)); d.rectangle((4 * s, 4 * s, 29 * s, 61 * s), (104, 116, 130)); d.rectangle((4 * s, 4 * s, 28 * s, 60 * s), (82, 93, 107))
        for y in range(4, 60):
            k = 12 * math.sin(y * 1.7) * math.sin(y * 0.6)
            d.rectangle((4 * s, y * s, 28 * s, (y + 1) * s), tuple(int(v + k) for v in (82, 93, 107)))
        for x in (6, 25):
            for y in (7, 18, 31, 45, 56):
                d.ellipse((x * s, y * s, (x + 2) * s, (y + 2) * s), (30, 36, 44)); d.ellipse((x * s, y * s, (x + 1.5) * s, (y + 1.5) * s), (190, 202, 214))
        for i in range(-8, 40, 6):      # el aviso de abajo
            d.polygon([(i * s, 54 * s), ((i + 3) * s, 54 * s), ((i + 7) * s, 50 * s), ((i + 4) * s, 50 * s)], (236, 184, 30))
        d.rectangle((0, 49 * s, 32 * s, 50 * s), (82, 93, 107)); d.rectangle((0, 50 * s, 4 * s, 55 * s), (34, 40, 50)); d.rectangle((28 * s, 50 * s, 32 * s, 55 * s), (70, 80, 92))
    save(lienzo(32, 64, puerta), 'block/caja_fuerte_puerta')

    def panel(d, s, im, c):
        d.rectangle((0, 0, 16 * s, 16 * s), (12, 16, 24)); d.rectangle((s, s, 15 * s, 5 * s), c)
        for f in range(3):
            for k in range(3):
                d.rectangle(((2 + k * 4.4) * s, (6.6 + f * 3) * s, (5 + k * 4.4) * s, (8.8 + f * 3) * s), (150, 164, 180))
    save(lienzo(16, 16, lambda d, s, im: panel(d, s, im, (255, 60, 70))), 'block/caja_fuerte_panel'); save(lienzo(16, 16, lambda d, s, im: panel(d, s, im, (70, 255, 140))), 'block/caja_fuerte_panel_ok')

    def dentro(d, s, im):
        d.rectangle((0, 0, 32 * s, 64 * s), (16, 18, 26))
        for f, y in enumerate((16, 32, 48, 63)):
            d.rectangle((0, y * s, 32 * s, (y + 1) * s), (96, 108, 122))
            for k in range(4):
                x = 2 + k * 7.4
                if (f + k) % 3 == 0:        # lingotes
                    for j in range(3):
                        d.rectangle((x * s, (y - 3 - j * 3) * s, (x + 6) * s, (y - 0.6 - j * 3) * s), (246, 190, 50)); d.rectangle((x * s, (y - 3 - j * 3) * s, (x + 6) * s, (y - 2.3 - j * 3) * s), (255, 236, 150))
                elif (f + k) % 3 == 1:      # fajos de créditos
                    for j in range(2):
                        d.rectangle((x * s, (y - 4 - j * 4) * s, (x + 6) * s, (y - 0.6 - j * 4) * s), (40, 180, 130)); d.rectangle(((x + 2) * s, (y - 4 - j * 4) * s, (x + 4) * s, (y - 0.6 - j * 4) * s), (200, 255, 226))
                else:                       # un chip que brilla
                    d.rectangle(((x + 1) * s, (y - 5) * s, (x + 5) * s, (y - 1) * s), (30, 60, 90)); d.rectangle(((x + 2) * s, (y - 4) * s, (x + 4) * s, (y - 2) * s), (56, 232, 255))
    save(lienzo(32, 64, dentro), 'block/caja_fuerte_dentro')
    T = {'c': 'panel_ciudad', 'p': 'caja_fuerte_puerta', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'n': 'chapa_negra', 'j': 'junta', 'neon': 'neon_rosa', 'ok': 'luz_neon_verde', 'panel': 'caja_fuerte_panel', 'panel_ok': 'caja_fuerte_panel_ok', 'd': 'caja_fuerte_dentro', 'particle': 'panel_ciudad'}

    def cuerpo():
        # el marco de acero, con el hueco delante
        return [pieza((0.5, 0, 0.5), (15.5, 31, 2), '#c'), pieza((0.5, 0, 2), (2, 31, 13), '#c'), pieza((14, 0, 2), (15.5, 31, 13), '#c'), pieza((2, 29.5, 2), (14, 31, 13), '#c'), pieza((2, 0, 2), (14, 1.5, 13), '#c'),
                *[pieza((x, y, z), (x + 1.2, y + 1.2, z + 1.2), '#cromo') for x in (0.3, 14.5) for y in (0, 29.9) for z in (0.3, 12)]]

    def hoja(ok):
        """La puerta, de 12 x 28, con la rueda, los pestillos y el teclado. Cerrada, entre z=13 y z=15."""
        els = [pieza((2, 1.5, 12), (14, 29.5, 13.6), '#n', south=fc('#p', uv=[0, 0, 16, 16]), north=fc('#n', uv=[0, 0, 12, 16]))]
        # la rueda de radios
        cy, cx = 17, 8
        for a in (0, 45, 90, -45):
            g = None if a in (0, 90) else giro('z', a, (cx, cy, 14))
            m = (0.5, 3.6) if a != 90 else (3.6, 0.5)
            els.append(pieza((cx - m[0], cy - m[1], 14.2), (cx + m[0], cy + m[1], 14.8), '#cromo_v' if a != 90 else '#cromo', rot=g))
        els += [pieza((cx - 1.1, cy - 1.1, 13.6), (cx + 1.1, cy + 1.1, 15.2), '#cromo'), pieza((cx - 0.5, cy - 0.5, 15.2), (cx + 0.5, cy + 0.5, 15.3), '#ok' if ok else '#neon', brillo='todo')]
        els += [pieza((5.6, 22.4, 13.6), (10.4, 27, 14.2), '#n', south=fc('#panel_ok' if ok else '#panel', uv=[0, 0, 16, 16], glow=True))]
        els += [pieza((14, y, 12.3), (14.6, y + 2, 13.3), '#cromo') for y in (6, 14, 22)] if ok else []
        els += [pieza((1.4, y, 13), (2.6, y + 3, 14.4), '#cromo_v') for y in (4, 23.5)]
        return els
    modelo('caja_fuerte', T, cuerpo() + hoja(False) + [pieza((3, 29.9, 13), (13, 30.4, 13.2), '#neon', brillo='todo')], display=ALTO)
    # abierta: la hoja girada 90 grados alrededor de su bisagra (x=2, z=13), y dentro las baldas llenas
    els = cuerpo() + [box((2, 1.5, 2), (14, 29.5, 2.2), {'south': fc('#d', uv=[0, 0, 16, 16], glow=True)}), pieza((3, 29.9, 13), (13, 30.4, 13.2), '#ok', brillo='todo')]
    for y in (8.5, 15.5, 22.5):
        els.append(pieza((2, y, 2), (14, y + 0.5, 9), '#cromo'))
    for x, y, m in ((3, 9, '#oro'), (8, 9, '#oro'), (4, 16, '#oro'), (9.5, 16, '#cred'), (3, 23, '#cred'), (8, 2, '#cred'), (3.4, 1.5, '#oro')):
        els.append(pieza((x, y, 3), (x + 3.4, y + (1.6 if m == '#oro' else 2.2), 7.4), m))
    T2 = dict(T, oro='lingotes', cred='fajos')
    g = Tex()
    for y in range(16):
        for x in range(16):
            g.px(x, y, R(px.GOLD, int(5 + (1.5 if y % 4 == 0 else -1.6 if y % 4 == 3 else 0) + (1 if x % 8 == 1 else 0) + (h2(x, y, 171) - 0.5))))
    save(g, 'block/lingotes')
    g = Tex()
    for y in range(16):
        for x in range(16):
            g.px(x, y, R(BLAN, 5) if x % 8 in (3, 4) else R(VERD, int(2.6 + (0.9 if y % 2 else -0.4) + (h2(x, y, 172) - 0.5))))
    save(g, 'block/fajos')
    for e in hoja(True):
        els.append(abrir(e))
    modelo('caja_fuerte_abierta', T2, els)
    blockstate('caja_fuerte', {'variants': {f'abierta={"true" if a else "false"},facing={f}': m for a in (0, 1) for f, m in giros('caja_fuerte_abierta' if a else 'caja_fuerte').items()}})


def abrir(e, bx=2, bz=13):
    """Gira una pieza 90 grados (de mirar al sur a mirar al este... la bisagra a la izquierda de quien mira) alrededor de (bx, bz)."""
    # (x, z) -> (bx - (z - bz), bz + (x - bx)): lo que estaba a la derecha pasa a estar hacia quien mira
    def g(x, z):
        return bx - (z - bz), bz + (x - bx)
    f, t = e['from'], e['to']
    a, b = g(f[0], f[2]), g(t[0], t[2])
    nueva = {'south': 'west', 'west': 'north', 'north': 'east', 'east': 'south', 'up': 'up', 'down': 'down'}
    r = {'from': [round(min(a[0], b[0]), 3), f[1], round(min(a[1], b[1]), 3)], 'to': [round(max(a[0], b[0]), 3), t[1], round(max(a[1], b[1]), 3)], 'faces': {nueva[c]: dict(v) for c, v in e['faces'].items()}}
    for k in ('shade', 'neoforge_data'):
        if k in e:
            r[k] = e[k]
    if 'rotation' in e:
        o = e['rotation']['origin']
        x, z = g(o[0], o[2])
        eje = e['rotation']['axis']
        # el eje z pasa a ser -x... y el x pasa a ser z
        r['rotation'] = {'origin': [x, o[1], z], 'axis': {'z': 'x', 'x': 'z', 'y': 'y'}[eje], 'angle': -e['rotation']['angle'] if eje == 'z' else e['rotation']['angle']}
    return r


def elevador():
    fr = []
    for f in range(8):
        t = Tex()
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(NEGRO, 3 + (1 if (x + y) % 4 == 0 else 0)))
        t.border(0, 0, 15, 15, R(CROMO, 7), R(CROMO, 3)); t.border(1, 1, 14, 14, R(CROMO, 3), R(CROMO, 5)); t.border(2, 2, 13, 13, R(CIAN, 3))
        for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)):
            t.px(x, y, R(CROMO, 9))
        # la flecha que sube
        for k in range(2):
            y0 = 11 - (f + k * 4) % 8
            for i in range(4):
                for x in (7 - i, 8 + i):
                    if 3 <= y0 + i <= 12:
                        t.px(x, y0 + i, R(CIAN, 6 - i // 2)); t.px(x, y0 + i + 1, R(CIAN, 2)) if y0 + i + 1 <= 12 else None
        fr.append(t)
    save(px.strip(fr), 'block/placa_elevadora', anim=dict(frametime=2))
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CROMO, int(3.4 + (h2(x, y, 181) - 0.5) + (1.6 if y in (0, 11) else -1.4 if y in (15, 4) else 0))))
    t.rect(0, 5, 15, 9, R(NEGRO, 2)); t.hline(0, 15, 6, R(CIAN, 3)); t.hline(0, 15, 7, R(CIAN, 6)); t.hline(0, 15, 8, R(CIAN, 3))
    for x in (0, 7, 8, 15):
        t.vline(x, 5, 9, R(CROMO, 5))
    save(t, 'block/placa_elevadora_lado')
    g = t.copy(); m = np.zeros((16, 16), bool); m[6:9] = True; m[:, [0, 7, 8, 15]] = False; g.a[~m] = 0; save(g, 'block/placa_elevadora_luz')
    modelo('placa_elevadora', {'a': 'placa_elevadora', 'l': 'placa_elevadora_lado', 'g': 'placa_elevadora_luz', 'n': 'chapa_negra', 'particle': 'placa_elevadora_lado'}, [
        box((0, 0, 0), (16, 16, 16), {**{c: fc('#l', c) for c in ac.LADOS}, 'up': fc('#a', 'up', glow=True), 'down': fc('#n', 'down')}), box((0, 0, 0), (16, 16, 16), {c: fc('#g', c, glow=True) for c in ac.LADOS}, shade=False)])
    blockstate('placa_elevadora', {'variants': {'': {'model': B('placa_elevadora')}}})


def anuncio():
    T = {'n': 'chapa_negra', 'cromo': 'cromado', 'cromo_v': 'cromado_v', 'neon': 'neon_cian', 'rosa': 'neon_rosa', 'j': 'junta', 'particle': 'chapa_negra'}
    b = dict(brillo='todo')
    # en la pared: el soporte y los dos focos que iluminan la pantalla desde abajo
    els = [pieza((2, 0.6, 0), (14, 3.4, 2.2), '#n'), pieza((3, 1.2, 2.2), (13, 2.8, 2.6), '#cromo'), pieza((3.6, 1.7, 2.6), (12.4, 2.3, 2.8), '#neon', **b)]
    for x in (3, 11):
        els += [pieza((x, 0, 1), (x + 2, 1.2, 4), '#cromo'), pieza((x + 0.3, 1.2, 2.6), (x + 1.7, 1.5, 3.8), '#rosa', **b)]
    modelo('anuncio', T, els)
    # en el suelo: el proyector redondo
    els = [pieza((3, 0, 3), (13, 1.4, 13), '#n'), pieza((2, 0, 5), (14, 1, 11), '#n'), pieza((5, 0, 2), (11, 1, 14), '#n'), pieza((4.4, 1.4, 4.4), (11.6, 2.6, 11.6), '#cromo'), pieza((5.4, 2.6, 5.4), (10.6, 3, 10.6), '#j'),
           pieza((6.4, 3, 6.4), (9.6, 3.6, 9.6), '#neon', **b), pieza((3.4, 1.4, 7.4), (4.4, 1.8, 8.6), '#rosa', **b), pieza((11.6, 1.4, 7.4), (12.6, 1.8, 8.6), '#rosa', **b), pieza((7.4, 1.4, 3.4), (8.6, 1.8, 4.4), '#rosa', **b), pieza((7.4, 1.4, 11.6), (8.6, 1.8, 12.6), '#rosa', **b)]
    for x, z in ((2.6, 2.6), (12, 2.6), (2.6, 12), (12, 12)):
        els.append(pieza((x, 0, z), (x + 1.4, 2, z + 1.4), '#cromo'))
    modelo('anuncio_suelo', T, els)
    blockstate('anuncio', {'variants': {f'facing={f},suelo={"true" if s else "false"}': m for s in (0, 1) for f, m in giros('anuncio_suelo' if s else 'anuncio').items()}})


def objetos():
    for n in [f'luz_neon_{c}' for c in NEONES] + ['ventana_oficina', 'ventana_vivienda', 'ventana_nave', 'panel_ciudad', 'hormigon_ciudad', 'chapa_oxidada', 'acera_ciudad', 'asfalto', 'rejilla_vapor', 'maquina_bebidas', 'cajero', 'caja_fuerte', 'placa_elevadora']:
        objeto(n, {'ventana_oficina': 'ventana_oficina_0', 'ventana_vivienda': 'ventana_vivienda_0', 'ventana_nave': 'ventana_nave_0'}.get(n, n))
    objeto('anuncio', 'anuncio_suelo')


def build():
    ventanas(); muros(); suelo(); neones(); bebidas(); cajero(); caja_fuerte(); elevador(); anuncio(); objetos()


def ver(ruta):
    import render
    r = lambda ms, **k: Image.fromarray(np.asarray(render.render(ms, **k))[..., :3].astype(np.uint8))
    w = Image.new('RGB', (1500, 1180), (40, 44, 52))
    # una pared de cada fachada
    import random
    import json
    rnd = random.Random(4)
    for i, (n, alto) in enumerate((('ventana_oficina', 4), ('ventana_vivienda', 4), ('ventana_nave', 2), ('panel_ciudad', 3), ('hormigon_ciudad', 3), ('chapa_oxidada', 3))):
        v = json.load(open(f'{px.OUT}/blockstates/{n}.json'))['variants']['']
        q = Image.new('RGBA', (16 * 6, 16 * 4))
        for y in range(4):
            for x in range(6):
                m = rnd.choices(v, [k['weight'] for k in v])[0]['model'].split('/')[1]
                d = json.load(open(f'{px.OUT}/models/block/{m}.json'))['textures']
                for k in ('lado', 'luz'):
                    if k in d:
                        im = Image.open(f'{px.OUT}/textures/block/{d[k].split("/")[1]}.png').convert('RGBA'); q.alpha_composite(im, (x * 16, y * 16))
        w.paste(q.resize((16 * 6 * 5, 16 * 4 * 5), 0).convert('RGB'), (i % 3 * 500 + 10, i // 3 * 330 + 5))
    q = Image.new('RGBA', (16 * 18, 16 * 4))
    for x in range(18):
        for y in range(4):
            n = 'acera_ciudad' + rnd.choice(['', '', '', '_1', '_2']) if x < 4 else 'asfalto_raya' if y == 3 and x < 12 else 'asfalto_cebra' if 13 <= x < 16 else 'asfalto' + rnd.choice(['', '', '', '_1', '_2', '_3'])
            q.paste(Image.open(f'{px.OUT}/textures/block/{n}.png'), (x * 16, y * 16))
    for i, n in enumerate(NEONES):
        q.paste(Image.open(f'{px.OUT}/textures/block/luz_neon_{n}.png'), (i * 16 + 160, 0))
    w.paste(q.resize((16 * 18 * 5, 16 * 4 * 5), 0).convert('RGB'), (10, 665 - 5))
    for i, (n, yaw) in enumerate((('maquina_bebidas', 28), ('cajero', 28), ('caja_fuerte', 28), ('caja_fuerte_abierta', 20), ('anuncio', 30), ('anuncio_suelo', 30), ('placa_elevadora', 30), ('rejilla_vapor', 30))):
        w.paste(r([('voltaje_cromo:block/' + n, 0, 0)], size=185, yaw=yaw, pitch=20 if i < 4 else 32, scale=5.2 if i < 4 else 7, centro=(8, 15.5 if i < 4 else 6, 8)), (i * 187, 990))
    w.save(ruta)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2])
    print('hecho')

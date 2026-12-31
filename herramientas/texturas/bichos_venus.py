"""Los bichos de Venus: el cangrejo de escoria, la manta de las nubes y el coloso. Como en bichos.py, las medidas están solo aquí y de aquí
sale MallasVenus.java.
    python3 herramientas/texturas/bichos_venus.py            (con "ver carpeta" al final, además los dibuja)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

import bichos
from bichos import azar, dibujar, empaquetar, lados, mezcla, pintar

# ------------------------------------------------------------ las formas
CANGREJO = lados([
    ('cuerpo', None, (0, 16, 0), (0, 0, 0), [('escoria', -7, -4, -6, 14, 7, 13), ('escoria', -5, -7, -4, 10, 3, 9), ('escoria', -3, -9, -1, 5, 2, 5), ('panza', -5, 3, -5, 10, 1, 10), ('cara', -4, 0, -7, 8, 3, 1)]),
    ('ojo_d', 'cuerpo', (-2, -4, -5), (0.15, 0, -0.15), [('fino', -0.5, -5, -0.5, 1, 5, 1), ('ojo', -1, -7, -1, 2, 2, 2)]),
    ('pinza_d', 'cuerpo', (-5, 1, -5), (0, 0.65, 0), [('fino', -1.5, -1.5, -6, 3, 3, 7)]),
    ('mano_d', 'pinza_d', (0, 0, -5), (0, -0.8, 0), [('escoria', -4, -3, -8, 7, 6, 8), ('filo', -4, -2, -14, 2, 4, 6)]),
    ('dedo_d', 'mano_d', (2, 0, -7), (0, 0, 0), [('filo', -1, -1.5, -7, 2, 3, 7)]),
    *[(f'pata{i}_d', 'cuerpo', (-6, 1, z), (0, g, 0.42), [('fino', -7, -1.5, -1.5, 8, 3, 3)]) for i, z, g in ((1, -2, -0.4), (2, 1.5, 0), (3, 5, 0.4))],
    *[(f'tibia{i}_d', f'pata{i}_d', (-6.5, 0, 0), (0, 0, -0.24), [('garra', -1, -1.4, -1, 2, 11, 2)]) for i in (1, 2, 3)],
])
MANTA = lados([
    ('cuerpo', None, (0, 16, 0), (0, 0, 0), [('lomo', -7, -3, -12, 14, 6, 24), ('lomo', -5, -4, -10, 10, 1, 20), ('morro', -6, -2, -16, 12, 4, 4)]),
    ('ojo_d', 'cuerpo', (-6.6, -0.5, -12.5), (0, 0, 0), [('ojo', -1, -1, -1, 2, 2, 3)]),
    ('cuerno_d', 'cuerpo', (-5, 0, -14), (0.15, 0.12, 0), [('cuerno', -1.5, -1, -8, 3, 3, 8)]),
    ('ala1_d', 'cuerpo', (-6, 0, -1), (0, 0, 0), [('ala', -13, -2, -10, 13, 4, 21)]),
    ('ala2_d', 'ala1_d', (-13, 0, 1), (0, 0, 0), [('ala', -11, -1.5, -7, 11, 3, 15)]),
    ('ala3_d', 'ala2_d', (-11, 0, 1), (0, 0, 0), [('punta', -11, -1, -4, 11, 2, 9)]),
    ('cola1', 'cuerpo', (0, 0, 11), (0, 0, 0), [('cola', -1.5, -1.5, 0, 3, 3, 12)]),
    ('cola2', 'cola1', (0, 0, 12), (0, 0, 0), [('cola', -1, -1, 0, 2, 2, 13)]),
    ('cola3', 'cola2', (0, 0, 13), (0, 0, 0), [('cola', -0.5, -0.5, 0, 1, 1, 13), ('timon', -0.5, -4, 8, 1, 8, 6)]),
    ('silla', 'cuerpo', (0, -4, 0), (0, 0, 0), [('cuero', -5, -1, -9, 10, 1, 21), ('cuero', -5, -4, -1, 10, 3, 2), ('cuero', -5, -4, 11, 10, 3, 2), ('cincha', -8, 0, -6, 16, 8, 2), ('cincha', -8, 0, 7, 16, 8, 2), ('asa', -4, -4, -9, 8, 1, 1), ('asa', -4, -3, -9, 1, 3, 1), ('asa', 3, -3, -9, 1, 3, 1)]),
])
COLOSO = lados([
    ('cadera', None, (0, 4, 0), (0, 0, 0), [('basalto', -7, -4, -5, 14, 8, 10)]),
    ('torso', 'cadera', (0, -3, 0), (0, 0, 0), [('basalto', -7, -7, -5, 14, 8, 10), ('basalto', -13, -25, -7, 26, 19, 14), ('costra', -11, -27, -6, 22, 2, 12), ('hueco', -7, -22, -7.4, 14, 15, 1)]),
    ('nucleo', 'torso', (0, -14.5, -7), (0, 0, 0), [('lava', -4, -4, -2, 8, 8, 4), ('lava', -3, -5, -1.5, 6, 10, 3)]),
    ('placa_d', 'torso', (-9, -14.5, -7), (0, 0, 0), [('placa', 0, -9, -3, 9, 18, 3)]),
    ('cabeza', 'torso', (0, -24, -4), (0, 0, 0), [('basalto', -5, -9, -6, 10, 8, 10), ('costra', -6, -10, -7, 12, 3, 6), ('ojo', -4, -6, -6.5, 3, 2, 1), ('ojo', 1, -6, -6.5, 3, 2, 1), ('boca', -4, -1, -5, 8, 1, 7)]),
    ('cresta1', 'cabeza', (0, -9, 1), (-0.5, 0, 0), [('columna', -2, -7, -2, 4, 8, 4)]),
    ('cresta2_d', 'cabeza', (-4, -8, 1), (-0.45, 0, -0.45), [('columna', -1.5, -6, -1.5, 3, 7, 3)]),
    ('mandibula', 'cabeza', (0, -1, -1), (0, 0, 0), [('basalto', -5, 0, -6, 10, 4, 8), ('dientes', -5, -2, -6, 10, 2, 1)]),
    ('col1', 'torso', (0, -22, 5), (-0.85, 0, 0), [('columna', -3, -16, -3, 6, 18, 6)]),
    ('col2_d', 'torso', (-7, -20, 5), (-0.95, 0.1, -0.35), [('columna', -3, -14, -3, 6, 16, 6)]),
    ('col3_d', 'torso', (-3, -14, 6), (-1.15, 0, -0.15), [('columna', -2.5, -12, -2.5, 5, 14, 5)]),
    ('col4_d', 'torso', (-9, -12, 5), (-1.2, 0.2, -0.45), [('columna', -2.5, -9, -2.5, 5, 11, 5)]),
    ('brazo_d', 'torso', (-14, -19, 0), (0, 0, 0), [('basalto', -8, -7, -7, 10, 12, 14), ('costra', -9, -9, -6, 9, 3, 12), ('basalto', -6, 4, -4, 8, 10, 8)]),
    ('hombro_d', 'brazo_d', (-5, -8, 0), (0, 0, -0.5), [('columna', -2.5, -9, -2.5, 5, 10, 5)]),
    ('antebrazo_d', 'brazo_d', (-2, 13, 0), (0, 0, 0), [('basalto', -5, 0, -5, 10, 13, 10), ('puno', -6, 12, -6, 12, 9, 12)]),
    ('pierna_d', None, (-6, 4, 0), (0, 0, 0), [('basalto', -5, -1, -5, 9, 12, 10)]),
    ('pie_d', 'pierna_d', (-0.5, 10, 0), (0, 0, 0), [('basalto', -5, 0, -5, 10, 7, 10), ('puno', -6, 6, -8, 12, 4, 14)]),
])
BICHOS = {'cangrejo': ('cangrejo_escoria', CANGREJO, 128, 64), 'manta': ('manta_nubes', MANTA, 256, 128), 'coloso': ('coloso', COLOSO, 256, 256)}

# ------------------------------------------------------------ los colores
ESCORIA = {'oscuro': (24, 19, 21), 'medio': (62, 50, 50), 'claro': (122, 101, 92), 'luz': (255, 128, 28), 'panza': (128, 82, 58), 'hueso': (214, 186, 150), 'carne': (150, 66, 34), 'piel': (0, 0, 0)}
NUBE = {'oscuro': (46, 22, 78), 'medio': (104, 48, 142), 'claro': (188, 108, 200), 'luz': (255, 214, 110), 'panza': (246, 226, 214), 'hueso': (255, 236, 200), 'carne': (232, 120, 168), 'piel': (0, 0, 0)}
BASALTO = {'oscuro': (17, 16, 20), 'medio': (50, 47, 54), 'claro': (106, 99, 104), 'luz': (255, 112, 20), 'panza': (92, 44, 26), 'hueso': (190, 176, 164), 'carne': (120, 40, 14), 'piel': (0, 0, 0)}


def grietas(s, x, y, g):
    """A cuánto está de la raja más cercana (0 encima), y el número de su trozo de roca."""
    d = []
    for i in range(-1, 2):
        for j in range(-1, 2):
            a, b = x // g + i, y // g + j
            d.append((math.hypot(x + 0.5 - (a + 0.15 + 0.7 * azar(s, a, b, 1)) * g, y + 0.5 - (b + 0.15 + 0.7 * azar(s, a, b, 2)) * g), a * 31 + b * 57))
    d.sort()
    return d[1][0] - d[0][0], d[0][1]


def cara(mat, w, h, lado, s, c):
    img, glow = np.zeros((h, w, 4), np.uint8), np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.16, 'abajo': 0.6, 'frente': 1.0, 'atras': 0.85, 'der': 0.93, 'izq': 0.93}[lado]
    pared = lado not in ('arriba', 'abajo')
    for y in range(h):
        for x in range(w):
            r, borde = azar(s, x, y, 7), x == 0 or y == 0 or x == w - 1 or y == h - 1
            brilla, col, a = 0, None, 255
            if mat in ('basalto', 'escoria', 'costra', 'puno'):
                g = {'basalto': 5, 'escoria': 4, 'costra': 4, 'puno': 5}[mat]
                d, n = grietas(s, x, y, g)
                tono = azar(s, n, 3)
                col = mezcla(c['medio'], c['oscuro'], 0.15 + 0.6 * tono) if tono < 0.7 else mezcla(c['medio'], c['claro'], (tono - 0.7) * 1.7)
                if d < 1.0:         # la raja: negra, y en unas cuantas se ve lo de dentro
                    viva = math.sin(x * 0.45 + s) + math.sin(y * 0.38 + s * 2) + {'puno': 1.0, 'basalto': 0.25, 'escoria': 0.45, 'costra': -1.2}[mat] + (0.5 * y / max(1, h) if pared else 0)
                    if viva > 0.95:
                        k = min(1, (viva - 0.95) * 1.2)
                        col, brilla = mezcla(mezcla(c['carne'], c['luz'], k), (255, 236, 150), max(0, k - 0.7) * 1.1), 0.55 + 0.45 * k
                    else:
                        col = mezcla(c['oscuro'], (0, 0, 0), 0.45)
                elif d < 1.9:
                    col = mezcla(col, c['claro'], 0.34 if (y == 0 or grietas(s, x, y - 1, g)[1] != n) else 0.05)
                if mat == 'escoria' and azar(s, x, y, 13) < 0.07 and not brilla:
                    col = mezcla(c['oscuro'], (0, 0, 0), 0.3)     # los poros
                if mat == 'costra' and not brilla:                # ceniza clara por encima
                    col = mezcla(col, c['claro'], (0.55 if lado == 'arriba' else 0.35 * (1 - y / h)) * (0.6 + 0.4 * r))
                if mat == 'escoria' and lado == 'arriba' and azar(s, x // 2, y // 2, 21) < 0.16 and not brilla:
                    col = mezcla(col, (206, 168, 70), 0.5)          # azufre pegado
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.08)
            elif mat == 'columna':
                # la columna de basalto: caras largas partidas en rodajas; la punta, recién rota
                k = x % 3 if w > 4 else x
                col = mezcla(c['medio'], c['claro'], 0.35 - 0.3 * k)
                if pared and (y + int(azar(s, x // 3) * 5)) % 6 == 0:
                    col = mezcla(c['oscuro'], (0, 0, 0), 0.3)
                if not pared:
                    f = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2) / (w / 2)
                    col = mezcla(c['claro'], c['medio'], min(1, f))
                    if f < 0.5 and w > 4:
                        col, brilla = c['luz'], 0.9
                elif y < 2:
                    col = mezcla(col, c['claro'], 0.5)
                elif y > h * 0.72 and azar(s, x, y // 2, 5) < (y / h - 0.6):
                    col, brilla = mezcla(c['carne'], c['luz'], 0.6 * r + 0.3), 0.7
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.07)
            elif mat == 'placa':
                # las dos puertas del pecho: losas con un canto claro y una junta que se enciende
                d, n = grietas(s, x, y, 6)
                col = mezcla(c['medio'], c['claro'], 0.12 + 0.35 * azar(s, n, 3))
                if d < 0.9:
                    col = mezcla(c['oscuro'], (0, 0, 0), 0.35)
                if borde:
                    col = mezcla(c['claro'], (255, 255, 255), 0.12) if y == 0 or x == 0 else mezcla(c['oscuro'], c['medio'], 0.4)
                if lado == 'frente' and x == w - 1 or lado == 'atras':
                    col, brilla = mezcla(c['carne'], c['luz'], 0.5 + 0.5 * math.sin(y * 0.9) ** 2), 0.85
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.06)
            elif mat == 'hueco':
                f = math.hypot((x - (w - 1) / 2) / w, (y - (h - 1) / 2) / h)
                col, brilla = mezcla(mezcla(c['luz'], (255, 226, 130), 0.4), c['carne'], min(1, f * 2.1)), max(0.3, 1 - f)
            elif mat in ('lava', 'boca'):
                d, n = grietas(s, x, y, 4)
                col, brilla = mezcla((255, 244, 176), c['luz'], min(1, d * 0.5 + 0.25 * azar(s, n))), 1
                if d > 2.2:
                    col, brilla = mezcla(c['luz'], c['carne'], 0.45), 0.9
            elif mat == 'dientes':
                k = x % 3 if w > 1 else 0
                if k == 2 and w > 1 or (y == 0 and k == 1 and w > 1):
                    continue
                col = mezcla(c['hueso'], c['medio'], 0.25 + 0.2 * r)
            elif mat == 'ojo':
                f = math.hypot((x - (w - 1) * 0.4) / w, (y - (h - 1) * 0.35) / h)
                col, brilla = mezcla((255, 250, 210), c['luz'], min(1, f * 1.7)), 1
            elif mat in ('fino', 'garra'):
                largo, k = (h, y) if h >= w else (w, x)
                col = mezcla(c['medio'], c['oscuro'], 0.3 + 0.4 * (k % 4 == 3) + 0.2 * r)
                if k % 4 == 0:
                    col = mezcla(col, c['claro'], 0.35)
                if mat == 'garra' and y > h - 5:
                    col = mezcla(c['hueso'], c['claro'], (h - 1 - y) / 4)
                if mat == 'fino' and k == largo // 2 and r > 0.45:
                    col, brilla = c['luz'], 0.6
            elif mat == 'filo':
                col = mezcla(c['hueso'], c['medio'], 0.15 + 0.3 * r + 0.35 * (1 if h > 2 and y in (0, h - 1) else 0))
                if (x if w >= h else y) % 3 == 1 and lado in ('izq', 'der', 'arriba'):
                    col = mezcla(col, c['carne'], 0.35)
            elif mat == 'cara':
                col = mezcla(c['oscuro'], c['panza'], 0.35 * r)
                if y == h - 1 and x % 2:
                    col = c['hueso']
            elif mat == 'panza':
                col = mezcla(c['panza'], c['oscuro'], 0.25 * (y % 3 == 0) + 0.25 * r)
            # ---------------- la manta
            elif mat in ('lomo', 'ala', 'punta', 'morro', 'cuerno', 'cola'):
                arriba = lado == 'arriba'
                if lado == 'abajo':       # la barriga clara, con las agallas
                    col = mezcla(c['panza'], c['carne'], 0.12 + 0.12 * r)
                    if mat == 'lomo' and 5 < y < h - 8 and y % 3 == 0 and abs(x - (w - 1) / 2) > 2:
                        col = mezcla(c['carne'], c['medio'], 0.5)
                    if mat in ('ala', 'punta') and (y in (0, h - 1)):
                        col = c['medio']
                else:
                    m = math.sin(x * 0.55 + s) * math.sin(y * 0.42 + s * 0.7) * 0.5 + 0.5
                    col = mezcla(c['oscuro'], c['medio'], 0.35 + 0.5 * m)
                    if arriba:
                        if mat in ('ala', 'punta'):
                            # el borde de delante claro; hacia atrás, radios que brillan
                            t = y / max(1, h - 1)             # 0 atrás... según cae la textura, los dos bordes se marcan
                            col = mezcla(col, c['claro'], 0.55 * abs(t * 2 - 1) ** 3)
                            if x % 5 == 2 and 1 < y < h - 2:
                                col = mezcla(col, c['claro'], 0.30)
                                if (y + x // 5) % 4 == 0:
                                    col, brilla = c['luz'], 0.9
                        elif mat == 'lomo':
                            f = abs(x - (w - 1) / 2) / (w / 2)
                            col = mezcla(c['oscuro'], col, 0.35 + 0.65 * f)
                            if abs(f - 0.62) < 0.1 and y % 4 != 0:
                                col, brilla = mezcla(c['luz'], c['carne'], 0.25), 0.8
                        if azar(s, x // 2, y // 2, 9) < 0.07 and not brilla:
                            col = mezcla(col, c['claro'], 0.6)
                    elif mat in ('lomo', 'ala', 'punta', 'morro'):
                        col = mezcla(col, c['panza'], max(0, (y + 1) / h - 0.55) * 1.8)
                    if mat == 'cola' and (y if arriba else x) % 5 == 0:
                        col, brilla = c['luz'], 0.6
                    if mat == 'cuerno' and (y if arriba else x) % 4 == 0:
                        col = mezcla(col, c['claro'], 0.6)
                    if mat == 'morro' and lado == 'frente':
                        col = mezcla(c['oscuro'], c['carne'], 0.5) if 0 < y < h - 1 and 0 < x < w - 1 else c['claro']
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.06)
            elif mat == 'timon':
                t = x / max(1, w - 1)
                col, brilla = (c['luz'], 0.7) if borde else (mezcla(c['medio'], c['claro'], t), 0)
            elif mat == 'cuero':
                col = mezcla((142, 74, 34), (92, 44, 20), 0.35 * r + (0.4 if borde else 0))
                if lado == 'arriba' and (x in (1, w - 2)) and y % 2 == 0:
                    col = (232, 196, 128)
            elif mat == 'cincha':
                if lado in ('arriba', 'abajo') or w > 4:
                    if lado == 'arriba':
                        continue
                col = mezcla((74, 40, 26), (44, 24, 16), 0.6 * r)
                if y == h // 2 and lado in ('der', 'izq'):
                    col = (240, 190, 70)
            elif mat == 'asa':
                col = mezcla((196, 204, 212), (120, 130, 142), 0.6 * r)
            if col is None:
                continue
            if borde and mat in ('basalto', 'escoria', 'costra', 'puno', 'columna') and not brilla:
                col = mezcla(col, c['claro'], 0.2) if (y == 0 or x == 0) else mezcla(col, (0, 0, 0), 0.22)
            col = tuple(max(0, min(255, v * (base if brilla < 0.5 else 1))) for v in col)
            img[y, x] = (*map(int, col), a)
            if brilla > 0.05:
                glow[y, x] = (*[int(v * brilla) for v in col], 255)
    return img, glow


if __name__ == '__main__':
    os.makedirs(bichos.TEX, exist_ok=True)
    bichos.java(BICHOS, 'MallasVenus', 'Las formas de los bichos de Venus. Este archivo lo escribe herramientas/texturas/bichos_venus.py: los cambios, allí.')
    for que, (archivo, partes, W, H) in BICHOS.items():
        sitios = empaquetar(partes, W, H)
        img, glow = pintar(partes, sitios, W, H, {'cangrejo': ESCORIA, 'manta': NUBE, 'coloso': BASALTO}[que], cara)
        Image.fromarray(img).save(os.path.join(bichos.TEX, archivo + '.png'))
        Image.fromarray(glow).save(os.path.join(bichos.TEX, archivo + '_brillo.png'))
        if 'ver' in sys.argv:
            e = {'cangrejo': 17, 'manta': 6.5, 'coloso': 8.5}[que]
            vistas = [dibujar(partes, sitios, img, glow, y, e, noche=n) for y, n in ((30, False), (100, False), (200, False), (30, True))]
            hoja = Image.new('RGB', (640 * 4, 640))
            for i, v in enumerate(vistas):
                hoja.paste(v, (640 * i, 0))
            hoja.save(os.path.join(sys.argv[-1], que + '.png'))

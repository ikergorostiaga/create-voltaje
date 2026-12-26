"""Los bichos del mar de Europa: la medusa, el rape abisal y el leviatán (cabeza, cuerpo y cola por separado). Como en bichos.py, las
medidas están solo aquí y de aquí sale MallasEuropa.java.
    python3 herramientas/texturas/bichos_europa.py            (con "ver carpeta" al final, además los dibuja)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

import bichos
from bichos import azar, dibujar, empaquetar, lados, mezcla, pintar

# ------------------------------------------------------------ las formas
A8 = [(math.cos(k * math.pi / 4), math.sin(k * math.pi / 4), k) for k in range(8)]
MEDUSA = [
    ('campana', None, (0, 6, 0), (0, 0, 0), [('gel', -7, -9, -7, 14, 8, 14), ('gel', -5, -12, -5, 10, 3, 10), ('borde', -8, -2, -8, 16, 3, 16)]),
    ('nucleo', None, (0, 6, 0), (0, 0, 0), [('luz', -3, -7, -3, 6, 6, 6)]),
    *[(f'tentaculo{k}', None, (round(x * 6.6, 2), 6.5, round(z * 6.6, 2)), (0, round(-k * math.pi / 4 + math.pi / 2, 3), 0), [('hilo', -0.5, 0, -0.5, 1, 18, 1)]) for x, z, k in A8],
    *[(f'brazo{k}', None, (round(math.cos(k * math.pi / 2 + 0.78) * 2, 2), 6, round(math.sin(k * math.pi / 2 + 0.78) * 2, 2)), (0, round(-k * math.pi / 2 + 0.78, 3), 0), [('cinta', -1.5, 0, -0.5, 3, 13, 1)]) for k in range(4)],
]
RAPE = lados([
    ('cuerpo', None, (0, 15, 0), (0, 0, 0), [('piel', -6, -7, -5, 12, 13, 12), ('piel', -5, -9, -2, 10, 2, 8), ('panza', -5, 6, -3, 10, 2, 9)]),
    ('frente', 'cuerpo', (0, -1, -5), (0.12, 0, 0), [('piel', -5.5, -5, -4, 11, 6, 5), ('dientes', -5, 1, -4, 10, 3, 1), ('ojo', -6, -4, -4.4, 3, 3, 2), ('ojo', 3, -4, -4.4, 3, 3, 2)]),
    ('mandibula', 'cuerpo', (0, 4, -3), (0.5, 0, 0), [('piel', -6, 0, -9, 12, 3, 10), ('colmillos', -6, -4, -9, 12, 4, 1), ('boca', -5, -1, -7, 10, 1, 8)]),
    ('cola', 'cuerpo', (0, 0, 7), (0, 0, 0), [('piel', -3.5, -5, 0, 7, 9, 5), ('piel', -2, -3, 5, 4, 6, 4)]),
    ('aleta_cola', 'cola', (0, 0, 8), (0, 0, 0), [('aleta', -0.5, -8, 0, 1, 16, 9)]),
    ('dorsal', 'cuerpo', (0, -9, 1), (-0.25, 0, 0), [('aleta', -0.5, -6, 0, 1, 7, 9)]),
    ('aleta_d', 'cuerpo', (-6, 2, 1), (0, 0.55, 0.25), [('aleta', -7, 0, -1, 7, 1, 6)]),
    ('cana', 'cuerpo', (0, -8, -3), (0.95, 0, 0), [('hilo', -0.5, -11, -0.5, 1, 11, 1)]),
    ('farol', 'cana', (0, -11, 0), (-0.95, 0, 0), [('luz', -2, -2, -2, 4, 4, 4)]),
])
CABEZA = lados([
    ('craneo', None, (0, 0, 0), (0, 0, 0), [('escamas', -10, -10, -24, 20, 14, 28), ('placa', -7, -13, -20, 14, 3, 24), ('panza', -8, 4, -10, 16, 5, 14)]),
    ('morro', 'craneo', (0, -2, -23), (0.10, 0, 0), [('escamas', -8, -6, -20, 16, 9, 21), ('placa', -5, -8, -17, 10, 2, 18), ('colmillos', -8, 3, -20, 16, 6, 1), ('colmillos', -8, 3, -12, 1, 5, 12), ('colmillos', 7, 3, -12, 1, 5, 12)]),
    ('mandibula', 'craneo', (0, 5, -8), (0.25, 0, 0), [('escamas', -8, 0, -33, 16, 5, 35), ('boca', -7, -1, -31, 14, 1, 30), ('dientes', -8, -6, -33, 16, 6, 1), ('dientes', -8, -4, -26, 1, 4, 18), ('dientes', 7, -4, -26, 1, 4, 18)]),
    ('ojo1_d', 'craneo', (-10, -5, -17), (0, 0, 0), [('ojo', -1, -2.5, -3, 2, 5, 6)]),
    ('ojo2_d', 'craneo', (-10, -6, -8), (0, 0, 0), [('ojo', -1, -1.5, -2, 2, 3, 4)]),
    ('cuerno1_d', 'craneo', (-7, -11, 0), (-0.85, 0.25, -0.35), [('hueso', -2, -4, -2, 4, 24, 4)]),
    ('cuerno2_d', 'craneo', (-9, -5, 3), (-1.1, 0.35, -0.7), [('hueso', -1.5, -3, -1.5, 3, 17, 3)]),
    ('aleta_d', 'craneo', (-9, 1, -2), (0.0, 0.45, 0.35), [('aleta', -20, -9, 0, 20, 18, 1)]),
    ('bigote_d', 'morro', (-7, 1, -15), (0.35, 0.35, 0.5), [('hilo', -0.5, 0, -0.5, 1, 22, 1)]),
])
for i in range(len(CABEZA)):
    # los cuernos crecen hacia atrás: con el giro de arriba quedaban hacia delante
    n, padre, p, g, c = CABEZA[i]
    if n.startswith('cuerno'):
        CABEZA[i] = (n, padre, p, (math.pi / 2 + g[0] * 0.35, g[1], g[2] * 0.5), c)
CUERPO = lados([
    ('anillo', None, (0, 0, 0), (0, 0, 0), [('escamas', -9, -9, -12, 18, 18, 24), ('placa', -6, -11, -11, 12, 2, 22), ('panza', -7, 9, -11, 14, 2, 22), ('linea', -9.5, -2, -11, 1, 3, 22), ('linea', 8.5, -2, -11, 1, 3, 22)]),
    ('cresta', 'anillo', (0, -11, -4), (-0.3, 0, 0), [('aleta', -0.5, -13, -4, 1, 14, 17)]),
    ('pincho_d', 'anillo', (-8, 5, 0), (0, 0, 0.7), [('hueso', -9, -1, -1, 10, 2, 2)]),
])
COLA = lados([
    ('base', None, (0, 0, 0), (0, 0, 0), [('escamas', -6, -6, -12, 12, 12, 18), ('escamas', -4, -4, 6, 8, 8, 14), ('linea', -6.5, -1, -11, 1, 2, 17), ('linea', 5.5, -1, -11, 1, 2, 17)]),
    ('cresta', 'base', (0, -6, -6), (-0.25, 0, 0), [('aleta', -0.5, -11, -4, 1, 12, 18)]),
    ('pala_d', 'base', (-2, 0, 16), (0, -0.45, 0.08), [('aleta', -26, 0, -3, 26, 1, 20)]),
    ('timon', 'base', (0, 0, 16), (0, 0, 0), [('aleta', -0.5, -15, 0, 1, 30, 18)]),
])
BICHOS = {'medusa': ('medusa_europa', MEDUSA, 128, 64), 'rape': ('rape_abisal', RAPE, 128, 64), 'cabeza': ('leviatan_cabeza', CABEZA, 256, 256), 'cuerpo': ('leviatan_cuerpo', CUERPO, 256, 128),
          'cola': ('leviatan_cola', COLA, 128, 128)}

# ------------------------------------------------------------ los colores
MAR = {'oscuro': (22, 34, 64), 'medio': (58, 98, 160), 'claro': (150, 210, 250), 'luz': (110, 235, 255), 'panza': (150, 190, 220), 'hueso': (220, 236, 240), 'aleta': (96, 160, 230), 'boca': (60, 40, 90)}
FONDO = {'oscuro': (26, 20, 30), 'medio': (74, 54, 62), 'claro': (134, 104, 100), 'luz': (190, 255, 120), 'panza': (120, 96, 96), 'hueso': (226, 222, 196), 'aleta': (120, 84, 84), 'boca': (92, 22, 34)}
ABISMO = {'oscuro': (10, 22, 38), 'medio': (26, 66, 92), 'claro': (74, 146, 166), 'luz': (70, 240, 255), 'panza': (142, 172, 176), 'hueso': (214, 222, 206), 'aleta': (40, 120, 150), 'boca': (104, 26, 48)}


def cara(mat, w, h, lado, s, c):
    img, glow = np.zeros((h, w, 4), np.uint8), np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.12, 'abajo': 0.66, 'frente': 1.0, 'atras': 0.86, 'der': 0.94, 'izq': 0.94}[lado]
    for y in range(h):
        for x in range(w):
            r, borde = azar(s, x, y, 7), x == 0 or y == 0 or x == w - 1 or y == h - 1
            brilla, col, a = 0, None, 255
            if mat in ('escamas', 'placa'):
                # escamas en filas alternas, con el canto claro
                e = 4 if mat == 'escamas' else 6
                fila = y // (e - 1)
                u, v = (x + (fila % 2) * e // 2) % e, y % (e - 1)
                d = abs(u - (e - 1) / 2) / (e / 2)
                hunde = v / (e - 1) + d * d * 0.7
                col = mezcla(c['medio'], c['oscuro'], min(1, 0.25 + hunde * 0.75)) if mat == 'escamas' else mezcla(c['claro'], c['medio'], min(1, 0.3 + hunde * 0.6))
                if v == 0 and d < 0.6:
                    col = mezcla(col, c['claro'], 0.45)
                # más claro hacia abajo por los lados
                if lado in ('der', 'izq', 'frente', 'atras') and mat == 'escamas':
                    col = mezcla(col, c['panza'], max(0, y / h - 0.7) * 1.2)
                if mat == 'escamas' and azar(s, (x + (fila % 2) * 2) // 4, fila, 5) < 0.06:
                    col, brilla = mezcla(c['luz'], col, 0.35), 0.55
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.08)
            elif mat == 'piel':
                m = math.sin(x * 0.9 + s) * math.sin(y * 0.8 + s * 2) * 0.5 + 0.5
                col = mezcla(c['oscuro'], c['medio'], 0.3 + 0.7 * m * (1 - 0.4 * y / h))
                if azar(s, x // 2, y // 2, 9) < 0.12:
                    col = mezcla(col, c['claro'], 0.5)
                if azar(s, x, y, 4) < 0.018:
                    col, brilla = c['luz'], 0.7
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.08)
            elif mat == 'panza':
                col = mezcla(c['panza'], c['oscuro'], 0.12 + 0.35 * (y % 4 == 3) + 0.2 * r)
            elif mat == 'aleta':
                # radios de hueso, y la piel entre ellos más clara hacia el borde de fuera
                radio = (x + y // 3) % 4 == 0 if h >= w or lado in ('der', 'izq') else (y + x // 5) % 4 == 0
                t = max(x / max(1, w - 1), y / max(1, h - 1)) if lado in ('der', 'izq', 'arriba', 'abajo', 'frente', 'atras') else 0
                col = mezcla(c['medio'], c['claro'], 0.35) if radio else mezcla(c['oscuro'], c['aleta'], 0.35 + 0.6 * t)
                if borde and min(w, h) > 3:
                    col, brilla = mezcla(c['luz'], c['aleta'], 0.35), 0.45
                elif radio and r > 0.86:
                    brilla, col = 0.6, c['luz']
            elif mat == 'hueso':
                col = mezcla(c['hueso'], c['oscuro'], 0.12 + 0.6 * max(0, 1 - y / max(1, h) * 1.4) * (h > w) + 0.12 * r)
            elif mat in ('dientes', 'colmillos'):
                # triángulos con hueco entre medias
                arriba = mat == 'colmillos' and s % 2 == 0
                lar = w if w >= h else w
                p = 3 if lar > 6 else 2
                k = (x % p) if w > 1 else 0
                alto = h * (0.55 + 0.45 * azar(s, x // p, 1))
                yy = y if mat == 'colmillos' and base else y
                desde = h - 1 - y if mat == 'dientes' or lado == 'x' else y
                if mat == 'colmillos' and h == 4:
                    desde = h - 1 - y
                punta = desde > alto - 1.5
                if (w > 1 and k == p - 1) or desde > alto or (punta and k != (p - 1) // 2 and w > 1):
                    continue
                col = mezcla(c['hueso'], (120, 110, 80), 0.35 * (desde == 0) + 0.1 * r)
            elif mat == 'boca':
                col = mezcla(c['boca'], (20, 4, 12), 0.5 * (x % 3 == 0) + 0.25 * r)
            elif mat == 'ojo':
                f = math.hypot((x - (w - 1) * 0.5) / max(1, w), (y - (h - 1) * 0.45) / max(1, h))
                pupila = abs(x - (w - 1) / 2) < 0.6 and h > 3
                col = (8, 14, 18) if pupila else mezcla(mezcla(c['luz'], (255, 255, 255), 0.7), mezcla(c['luz'], (0, 30, 40), 0.35), min(1, f * 1.8))
                brilla = 0.1 if pupila else 1
            elif mat == 'luz':
                f = math.hypot((x - (w - 1) / 2) / w, (y - (h - 1) / 2) / h)
                col, brilla = mezcla((255, 255, 255), c['luz'], min(1, f * 2.2)), 1
            elif mat == 'linea':
                on = (x // 3) % 3 != 2
                col, brilla = (mezcla(c['luz'], (255, 255, 255), 0.25 * r), 1) if on else (c['oscuro'], 0)
            elif mat == 'gel':
                cx, cy = (w - 1) / 2, (h - 1) / 2
                f = math.hypot((x - cx) / (w / 2), (y - cy) / (h / 2)) if lado in ('arriba', 'abajo') else 0.35 + 0.6 * y / h
                vena = (lado in ('arriba', 'abajo') and abs(math.sin(math.atan2(y - cy, x - cx) * 4)) < 0.22) or (lado not in ('arriba', 'abajo') and x % 4 == 1)
                col = mezcla(mezcla(c['claro'], c['medio'], min(1, f)), (255, 255, 255), 0.1 * r)
                a = int(120 + 70 * min(1, f))
                brilla = 0.16 + 0.12 * (1 - min(1, f))
                if vena:
                    col, brilla, a = mezcla(c['luz'], col, 0.3), 0.6, 200
            elif mat == 'borde':
                col, brilla, a = (mezcla(c['luz'], (255, 255, 255), 0.4), 0.95, 235) if (x + y * 2) % 4 == 0 else (mezcla(c['claro'], c['medio'], 0.3), 0.3, 190)
            elif mat == 'hilo':
                t = y / max(1, h - 1)
                col, brilla = mezcla(c['luz'], c['medio'], 0.25 + 0.5 * t), 0.75 if y % 3 == 0 else 0.35
                a = 230
            elif mat == 'cinta':
                col, brilla, a = mezcla(c['claro'], c['luz'], 0.5 * r), 0.35 + 0.3 * (y % 3 == 0), 200 if (x + y) % 3 else 150
            if col is None:
                continue
            if borde and mat in ('escamas', 'piel') and not brilla:
                col = mezcla(col, (0, 0, 0), 0.18)
            col = tuple(max(0, min(255, v * (base if brilla < 0.5 else 1))) for v in col)
            img[y, x] = (*map(int, col), a)
            if brilla > 0.05:
                glow[y, x] = (*[int(v * brilla) for v in col], 255)
    return img, glow


if __name__ == '__main__':
    os.makedirs(bichos.TEX, exist_ok=True)
    bichos.java(BICHOS, 'MallasEuropa', 'Las formas de los bichos de Europa. Este archivo lo escribe herramientas/texturas/bichos_europa.py: los cambios, allí.')
    for que, (archivo, partes, W, H) in BICHOS.items():
        sitios = empaquetar(partes, W, H)
        img, glow = pintar(partes, sitios, W, H, MAR if que == 'medusa' else FONDO if que == 'rape' else ABISMO, cara)
        Image.fromarray(img).save(os.path.join(bichos.TEX, archivo + '.png'))
        Image.fromarray(glow).save(os.path.join(bichos.TEX, archivo + '_brillo.png'))
        if 'ver' in sys.argv:
            e = {'medusa': 14, 'rape': 17, 'cabeza': 7, 'cuerpo': 10, 'cola': 9}[que]
            vistas = [dibujar(partes, sitios, img, glow, y, e, noche=n) for y, n in ((30, False), (100, False), (200, False), (30, True))]
            hoja = Image.new('RGB', (640 * 4, 640))
            for i, v in enumerate(vistas):
                hoja.paste(v, (640 * i, 0))
            hoja.save(os.path.join(sys.argv[-1], que + '.png'))

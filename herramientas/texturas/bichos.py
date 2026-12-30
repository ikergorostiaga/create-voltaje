"""Los selenitas: sus modelos, sus texturas y lo que les brilla. Las medidas están solo aquí: de aquí sale también MallasAlien.java.
    python3 herramientas/texturas/bichos.py            (con "ver carpeta" al final, además los dibuja de lado)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
ESP = os.path.abspath(os.path.join(AQUI, '..', '..', 'espacio', 'src', 'main'))
TEX = os.path.join(ESP, 'resources', 'assets', 'voltaje_espacio', 'textures', 'entity')


def azar(*k):
    n = 1469598103934665603
    for v in k:
        n = ((n ^ (int(v) & 0xFFFFFFFF)) * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    n ^= n >> 29
    return (n * 0xBF58476D1CE4E5B9 & 0xFFFFFFFFFFFFFFFF) / 2 ** 64


# ------------------------------------------------------------ las formas
# parte: (nombre, padre, dónde gira, giro, cajas); caja: (material, x, y, z, ancho, alto, fondo)
def lados(partes, *nombres):
    """Las partes de la derecha (acabadas en _d), también al otro lado (_i), con el dibujo al revés."""
    r = list(partes)
    for n, padre, p, g, cajas in partes:
        if n.endswith('_d') or n[-3:-1] == '_d':
            otro = lambda s: s.replace('_d', '_i')
            r.append((otro(n), otro(padre) if padre and '_d' in padre else padre, (-p[0], p[1], p[2]), (g[0], -g[1], -g[2]), [(m, -x - w, y, z, w, h, d, True) for m, x, y, z, w, h, d in cajas]))
    return r


SELENITA = lados([
    ('cuerpo', None, (0, 3, 0), (0.18, 0, 0), [('placas', -4, -7, -3, 8, 9, 6), ('caparazon', -5, -8, 1, 10, 7, 3), ('vena', -1, -6, -4, 2, 7, 1)]),
    ('abdomen', 'cuerpo', (0, 1, 1), (0.75, 0, 0), [('placas', -3, 0, -1, 6, 7, 6), ('saco', -4, 5, 0, 8, 7, 7), ('caparazon', -2, 11, 2, 4, 4, 4)]),
    ('cabeza', 'cuerpo', (0, -7, -1), (0, 0, 0), [('craneo', -4, -7, -6, 8, 7, 8), ('caparazon', -3, -10, -3, 6, 4, 10), ('ojo', -5, -6, -7, 4, 4, 3), ('ojo', 1, -6, -7, 4, 4, 3), ('mandibula', -2, -1, -8, 4, 2, 4)]),
    ('antena_d', 'cabeza', (-2, -9, -2), (-0.5, 0, -0.35), [('fino', -0.5, -8, -0.5, 1, 8, 1), ('luz', -1, -10, -1, 2, 2, 2)]),
    ('brazo_d', 'cuerpo', (-5, -5, -1), (-0.55, 0, 0.35), [('fino', -1, -1, -1, 2, 8, 2), ('caparazon', -2, -2, -2, 3, 4, 4)]),
    ('guadana_d', 'brazo_d', (0, 7, 0), (-1.25, 0, -0.2), [('fino', -1, 0, -1, 2, 9, 2), ('hoja', -0.5, 2, 1, 1, 10, 2)]),
    ('bracito_d', 'cuerpo', (-3, 0, -3), (-1, 0.3, 0.2), [('fino', -0.5, 0, -0.5, 1, 6, 1)]),
    ('pierna_d', None, (-3, 5, 1), (-0.6, 0, 0.08), [('placas', -1.5, -1, -1.5, 3, 9, 3)]),
    ('espinilla_d', 'pierna_d', (0, 7, 0), (1.3, 0, 0), [('fino', -1, 0, -1, 2, 9, 2)]),
    ('pie_d', 'espinilla_d', (0, 8, 0), (-0.7, 0, -0.08), [('fino', -1, 0, -1, 2, 7, 2), ('caparazon', -1.5, 5.6, -4, 3, 1, 5)]),
])
LARVA = lados([
    ('cabeza', None, (0, 20.5, -4), (0, 0, 0), [('craneo', -3, -3, -4, 6, 5, 4), ('ojo', -3, -3, -5, 2, 2, 2), ('ojo', 1, -3, -5, 2, 2, 2)]),
    ('pinza_d', 'cabeza', (-2, 1, -4), (0, -0.3, 0), [('hoja', -1, -0.5, -3, 1, 1, 3)]),
    ('seg1', None, (0, 20, -4), (0, 0, 0), [('caparazon', -4, -4, 0, 8, 7, 4)]),
    ('seg2', 'seg1', (0, 0.5, 4), (0, 0, 0), [('placas', -3, -3, 0, 6, 6, 4)]),
    ('seg3', 'seg2', (0, 0.5, 4), (0, 0, 0), [('saco', -2, -2, 0, 4, 4, 4)]),
    ('pata1_d', None, (-3, 21.5, -3), (0, 0, 0.5), [('fino', -1, 0, -0.5, 1, 3, 1)]),
    ('pata2_d', None, (-3, 21.5, -1), (0, 0, 0.5), [('fino', -1, 0, -0.5, 1, 3, 1)]),
    ('pata3_d', None, (-3, 21.5, 2), (0, 0, 0.5), [('fino', -1, 0, -0.5, 1, 3, 1)]),
])
REINA = lados([
    ('cuerpo', None, (0, -8, 0), (-0.12, 0, 0), [('placas', -9, -9, -9, 18, 16, 15), ('caparazon', -11, -12, -5, 22, 8, 12), ('vena', -3, -6, -10, 6, 11, 1)]),
    ('abdomen', 'cuerpo', (0, -2, 5), (-0.18, 0, 0), [('placas', -8, -7, 0, 16, 14, 5), ('saco', -12, -11, 4, 24, 22, 20), ('caparazon', -9, -14, 5, 18, 4, 18), ('placas', -7, -6, 23, 14, 13, 6), ('caparazon', -3, -3, 28, 6, 7, 5)]),
    ('cuello', 'cuerpo', (0, -8, -7), (0.35, 0, 0), [('placas', -5, -12, -5, 10, 14, 9)]),
    ('cabeza', 'cuello', (0, -11, -1), (-0.1, 0, 0), [('craneo', -7, -11, -13, 14, 12, 15), ('caparazon', -10, -15, -3, 20, 7, 11), ('ojo', -8, -7, -14, 5, 4, 4), ('ojo', 3, -7, -14, 5, 4, 4), ('ojo', -5, -10, -14, 3, 2, 2), ('ojo', 2, -10, -14, 3, 2, 2)]),
    ('mandibula', 'cabeza', (0, 0, -4), (0.18, 0, 0), [('mandibula', -5, 0, -10, 10, 3, 11)]),
    ('colmillo_d', 'cabeza', (-5, 0, -12), (0.2, 0.25, 0.1), [('hoja', -1, -1, -5, 2, 6, 3)]),
    ('cuerno1_d', 'cabeza', (-8, -13, 3), (-0.5, 0, -0.55), [('hoja', -1.5, -15, -1.5, 3, 15, 3)]),
    ('cuerno2_d', 'cabeza', (-4, -14, 4), (-0.35, 0, -0.2), [('hoja', -1.5, -19, -1.5, 3, 19, 3)]),
    ('cuerno3', 'cabeza', (0, -14, 4), (-0.3, 0, 0), [('hoja', -1.5, -22, -1.5, 3, 22, 3)]),
    ('brazo1_d', 'cuerpo', (-10, -7, -6), (-0.5, 0, 0.6), [('caparazon', -4, -4, -4, 6, 8, 8), ('placas', -2, 0, -2, 4, 18, 4)]),
    ('hoja1_d', 'brazo1_d', (0, 17, 0), (-1.5, 0, -0.35), [('placas', -2, -1, -2, 4, 20, 4), ('hoja', -0.5, 4, 2, 1, 24, 5)]),
    ('brazo2_d', 'cuerpo', (-7, 2, -8), (-0.6, 0, 0.35), [('fino', -1.5, -1, -1.5, 3, 13, 3)]),
    ('hoja2_d', 'brazo2_d', (0, 11, 0), (-1.2, 0, -0.2), [('fino', -1.5, 0, -1.5, 3, 11, 3), ('hoja', -0.5, 3, 1, 1, 14, 3)]),
    *[(f'pata{i}_d', None, (-8, -6, z), (0, g, 0.62), [('placas', -17, -2.5, -2.5, 18, 5, 5)]) for i, z, g in ((1, -5, -0.55), (2, 1, 0.05), (3, 6, 0.6))],
    *[(f'tibia{i}_d', f'pata{i}_d', (-16, 0, 0), (0, 0, -0.42), [('caparazon', -3, -3, -3, 5, 6, 6), ('fino', -1.5, 2, -1.5, 3, 39, 3)]) for i in (1, 2, 3)],
])
BICHOS = {'larva': ('larva_selenita', LARVA, 64, 32), 'selenita': ('selenita', SELENITA, 128, 64), 'reina': ('reina_selenita', REINA, 256, 256)}


# ------------------------------------------------------------ los materiales: devuelven color y brillo de una cara
def mezcla(a, b, t):
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))


FRIO = {'oscuro': (34, 42, 66), 'medio': (66, 82, 118), 'claro': (128, 150, 186), 'carne': (92, 106, 132), 'luz': (92, 255, 206), 'saco': (52, 190, 160), 'hueso': (206, 214, 206)}
REAL = {'oscuro': (30, 24, 52), 'medio': (66, 52, 104), 'claro': (142, 120, 190), 'carne': (92, 78, 122), 'luz': (198, 122, 255), 'saco': (120, 236, 176), 'hueso': (226, 214, 232)}


def cara(mat, w, h, lado, s, c):
    """lado: 'arriba', 'abajo', 'frente', 'atras', 'der', 'izq'."""
    img = np.zeros((h, w, 4), np.uint8)
    glow = np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.16, 'abajo': 0.62, 'frente': 1.0, 'atras': 0.86, 'der': 0.93, 'izq': 0.93}[lado]
    for y in range(h):
        for x in range(w):
            r = azar(s, x, y, 7)
            borde = x == 0 or y == 0 or x == w - 1 or y == h - 1
            brilla, col = 0, None
            if mat in ('placas', 'fino', 'craneo', 'caparazon', 'mandibula'):
                paso = {'placas': 5, 'fino': 4, 'craneo': 99, 'caparazon': 4, 'mandibula': 3}[mat]
                k = y % paso
                col = mezcla(c['oscuro'], c['medio'], 0.35 + 0.5 * (1 - k / paso)) if mat != 'craneo' else mezcla(c['medio'], c['oscuro'], y / max(1, h) * 0.8)
                if mat == 'caparazon':
                    col = mezcla(c['medio'], c['claro'], 0.35 * (1 - k / paso))
                    # las costillas del caparazón, y su cresta en medio
                    if abs(x - (w - 1) / 2) < 0.8 and w > 4:
                        col = mezcla(col, c['claro'], 0.7)
                if k == paso - 1 and h > 3:
                    col = mezcla(col, (8, 8, 16), 0.62)
                elif k == 0 and h > 3:
                    col = mezcla(col, c['claro'], 0.45)
                if mat in ('placas', 'caparazon') and w > 4 and h > 4 and azar(s, x // 2, y // 3, 3) < 0.07:
                    brilla, col = 0.8, mezcla(c['luz'], col, 0.15)
                if mat == 'craneo' and lado in ('arriba', 'atras', 'der', 'izq') and (x + int(3 * math.sin(y * 0.9 + s))) % 5 == 0:
                    col = mezcla(col, (10, 10, 20), 0.35)
                if mat == 'mandibula' and lado == 'frente':
                    col = c['hueso'] if x % 2 == 0 and y == 0 else mezcla(c['oscuro'], (0, 0, 0), 0.4)
                col = mezcla(col, (255, 255, 255), (r - 0.5) * 0.09 + 0.02)
                if borde and not brilla:
                    col = mezcla(col, c['claro'], 0.28) if y == 0 or x == 0 else mezcla(col, (0, 0, 0), 0.25)
            elif mat == 'hoja':
                f = x / max(1, w - 1) if w > 1 else 0.5
                col = mezcla(c['hueso'], c['medio'], min(1, y / max(1, h - 1)) ** 2 * 0.35 if lado in ('der', 'izq', 'frente', 'atras') else 0.2)
                col = mezcla(col, c['oscuro'], 0.55 * abs(math.sin((x + y) * 0.7 + s)) * (r > 0.5))
                filo = lado in ('der', 'izq') and (x == w - 1 or x == 0) and w > 1
                if filo or (lado == 'atras' and w == 1):
                    col, brilla = mezcla(c['luz'], (255, 255, 255), 0.35), 0.75
            elif mat == 'ojo':
                f = math.hypot((x - (w - 1) * 0.38) / max(1, w), (y - (h - 1) * 0.35) / max(1, h))
                col = mezcla(mezcla(c['luz'], (255, 255, 255), 0.65), mezcla(c['luz'], (0, 20, 30), 0.45), min(1, f * 1.9))
                brilla = 1
            elif mat == 'luz':
                col, brilla = mezcla(c['luz'], (255, 255, 255), 0.4 * r), 1
            elif mat == 'vena':
                col = c['luz'] if (y + x) % 3 else mezcla(c['luz'], c['oscuro'], 0.6)
                brilla = 0.9 if (y + x) % 3 else 0.2
            elif mat == 'saco':
                # celdas translúcidas: una luz en el centro de cada una y la piel oscura entre ellas
                g = 5 if min(w, h) > 8 else 3
                mejor, segundo = 9, 9
                for i in range(-1, 2):
                    for j in range(-1, 2):
                        ci, cj = x // g + i, y // g + j
                        d = math.hypot(x - (ci + azar(s, ci, cj, 1)) * g, y - (cj + azar(s, ci, cj, 2)) * g)
                        if d < mejor:
                            mejor, segundo = d, mejor
                        elif d < segundo:
                            segundo = d
                piel = segundo - mejor < 0.9
                t = max(0, 1 - mejor / g)
                col = mezcla(c['medio'], c['oscuro'], 0.4) if piel else mezcla(mezcla(c['saco'], c['oscuro'], 0.45), mezcla(c['saco'], (255, 255, 255), 0.45), t)
                brilla = 0 if piel else 0.3 + 0.6 * t
            col = tuple(max(0, min(255, v * (base if brilla < 0.5 else 1))) for v in col)
            img[y, x] = (*map(int, col), 255)
            if brilla > 0.05:
                glow[y, x] = (*[int(v * brilla) for v in col], 255)
    return img, glow


def empaquetar(partes, W, H):
    """El sitio de cada caja en la textura. Las del otro lado usan el de su pareja."""
    cajas, sitios = [], {}
    for n, _, _, _, cs in partes:
        for i, c in enumerate(cs):
            if len(c) == 7:
                w, h, d = c[4:7]
                cajas.append((d + h, 2 * (d + w), n, i))
    cajas.sort(reverse=True)
    estantes = []  # y, alto, x libre
    for alto, ancho, n, i in cajas:
        for e in estantes:
            if e[1] >= alto and e[2] + ancho <= W:
                break
        else:
            y = sum(e[1] for e in estantes)
            assert y + alto <= H, ('no cabe', n, y + alto)
            e = [y, alto, 0]
            estantes.append(e)
        sitios[(n, i)] = (e[2], e[0])
        e[2] += ancho
    for n, _, _, _, cs in partes:
        for i, c in enumerate(cs):
            if len(c) == 8:
                sitios[(n, i)] = sitios[(n.replace('_i', '_d'), i)]
    return sitios


CARAS = lambda w, h, d: {'arriba': (d, 0, w, d), 'abajo': (d + w, 0, w, d), 'der': (0, d, d, h), 'frente': (d, d, w, h), 'izq': (d + w, d, d, h), 'atras': (2 * d + w, d, w, h)}


def pintar(partes, sitios, W, H, c, cara=cara):
    img, glow = np.zeros((H, W, 4), np.uint8), np.zeros((H, W, 4), np.uint8)
    for n, _, _, _, cs in partes:
        for i, caja in enumerate(cs):
            if len(caja) != 7:
                continue
            mat, _, _, _, w, h, d = caja
            u, v = sitios[(n, i)]
            for lado, (x, y, a, b) in CARAS(w, h, d).items():
                g, l = cara(mat, a, b, lado, u * 31 + v * 7 + len(lado), c)
                img[v + y:v + y + b, u + x:u + x + a] = g
                glow[v + y:v + y + b, u + x:u + x + a] = l
    return img, glow


# ------------------------------------------------------------ el código
num = lambda v: (str(int(v)) if float(v).is_integer() else f'{v:g}f')


def java(BICHOS=BICHOS, clase='MallasAlien', doc='Las formas de los selenitas. Este archivo lo escribe herramientas/texturas/bichos.py: los cambios, allí.'):
    s = ['package com.voltaje.espacio.client;', '', 'import net.minecraft.client.model.geom.PartPose;', 'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
         'import net.minecraft.client.model.geom.builders.LayerDefinition;', 'import net.minecraft.client.model.geom.builders.MeshDefinition;', 'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
         f'/** {doc} */', f'final class {clase} {{', '', f'    private {clase}() {{', '    }']
    for que, (_, partes, W, H) in BICHOS.items():
        sitios = empaquetar(partes, W, H)
        s += ['', f'    static LayerDefinition {que}() {{', '        MeshDefinition malla = new MeshDefinition();', '        PartDefinition raiz = malla.getRoot();']
        padres = {p for _, p, *_ in partes}
        for n, padre, p, g, cs in partes:
            l = 'CubeListBuilder.create()'
            for i, c in enumerate(cs):
                u, v = sitios[(n, i)]
                l += f'{".mirror()" if len(c) == 8 and i == 0 else ""}.texOffs({u}, {v}).addBox({", ".join(num(k) for k in c[1:7])})'
            pose = f'PartPose.offset({", ".join(map(num, p))})' if not any(g) else f'PartPose.offsetAndRotation({", ".join(map(num, p + g))})'
            s.append(f'        {f"PartDefinition {n} = " if n in padres else ""}{padre or "raiz"}.addOrReplaceChild("{n}", {l}, {pose});')
        s += [f'        return LayerDefinition.create(malla, {W}, {H});', '    }']
    open(os.path.join(ESP, 'java', 'com', 'voltaje', 'espacio', 'client', clase + '.java'), 'w').write('\n'.join(s + ['}', '']))


# ------------------------------------------------------------ verlos sin abrir el juego
def giro(rx, ry, rz):
    c, s = math.cos, math.sin
    X = np.array([[1, 0, 0], [0, c(rx), -s(rx)], [0, s(rx), c(rx)]])
    Y = np.array([[c(ry), 0, s(ry)], [0, 1, 0], [-s(ry), 0, c(ry)]])
    Z = np.array([[c(rz), -s(rz), 0], [s(rz), c(rz), 0], [0, 0, 1]])
    return Z @ Y @ X


def dibujar(partes, sitios, img, glow, yaw, escala, T=640, noche=False):
    mats = {None: (np.eye(3), np.zeros(3))}
    caras = []
    V = giro(math.radians(-18), 0, 0) @ giro(0, math.radians(yaw), 0)
    for n, padre, p, g, cs in partes:
        A, t = mats[padre]
        mats[n] = (A @ giro(*g), t + A @ np.array(p, float))
        A, t = mats[n]
        for i, c in enumerate(cs):
            x, y, z, w, h, d = c[1:7]
            u, v = sitios[(n, i)]
            esp = len(c) == 8
            # cada cara: su esquina, y hacia dónde van su x y su y en la textura
            F = {'arriba': ((x, y, z + d), (w, 0, 0), (0, 0, -d)), 'abajo': ((x, y + h, z + d), (w, 0, 0), (0, 0, -d)), 'der': ((x, y, z + d), (0, 0, -d), (0, h, 0)), 'frente': ((x, y, z), (w, 0, 0), (0, h, 0)),
                 'izq': ((x + w, y, z), (0, 0, d), (0, h, 0)), 'atras': ((x + w, y, z + d), (-w, 0, 0), (0, h, 0))}
            N = {'arriba': (0, -1, 0), 'abajo': (0, 1, 0), 'der': (-1, 0, 0), 'frente': (0, 0, -1), 'izq': (1, 0, 0), 'atras': (0, 0, 1)}
            for lado, (a, b, k, l) in CARAS(w, h, d).items():
                o, ex, ey = (np.array(q, float) for q in F['izq' if lado == 'der' and esp else 'der' if lado == 'izq' and esp else lado])
                if esp:
                    o, ex = o + ex, -ex
                nn = V @ A @ np.array(N['izq' if lado == 'der' and esp else 'der' if lado == 'izq' and esp else lado], float)
                if nn[2] >= -1e-6 or k * l == 0:
                    continue
                P, X, Y = V @ (t + A @ o), V @ A @ ex, V @ A @ ey
                caras.append(((P + X / 2 + Y / 2)[2], P, X, Y, (u + a, v + b, k, l), 0.62 + 0.38 * max(0, -nn[1] * 0.7 - nn[2] * 0.6)))
    lienzo = Image.new('RGB', (T, T), (20, 22, 30) if noche else (112, 116, 124))
    tex, luz = Image.fromarray(img), Image.fromarray(glow)
    for _, P, X, Y, (a, b, k, l), br in sorted(caras, key=lambda q: -q[0]):
        o = np.array([P[0], P[1]]) * escala + np.array([T / 2, T * 0.86 - 24 * escala])
        M = np.array([[X[0] / k, Y[0] / l], [X[1] / k, Y[1] / l]]) * escala
        if abs(np.linalg.det(M)) < 1e-4:
            continue
        I = np.linalg.inv(M)
        d = -I @ o
        esq = np.array([o, o + M @ [k, 0], o + M @ [0, l], o + M @ [k, l]])
        x0, y0 = np.floor(esq.min(0)).astype(int) - 1
        x1, y1 = np.ceil(esq.max(0)).astype(int) + 1
        x0, y0, x1, y1 = max(0, x0), max(0, y0), min(T, x1), min(T, y1)
        if x1 <= x0 or y1 <= y0:
            continue
        yy, xx = np.mgrid[y0:y1, x0:x1] + 0.5
        uu, vv = I[0, 0] * xx + I[0, 1] * yy + d[0], I[1, 0] * xx + I[1, 1] * yy + d[1]
        ok = (uu >= 0) & (uu < k) & (vv >= 0) & (vv < l)
        ui, vi = np.clip(uu.astype(int), 0, k - 1) + a, np.clip(vv.astype(int), 0, l - 1) + b
        c = img[vi, ui, :3].astype(float) * br * (0.16 if noche else 1)
        g = glow[vi, ui]
        c = np.where(g[..., 3:] > 0, np.minimum(255, c + g[..., :3]), c)
        ok = ok & (img[vi, ui, 3] > 40)
        trozo = np.array(lienzo.crop((x0, y0, x1, y1)))
        trozo[ok] = c[ok]
        lienzo.paste(Image.fromarray(trozo), (x0, y0))
    return lienzo


if __name__ == '__main__':
    os.makedirs(TEX, exist_ok=True)
    java()
    for que, (archivo, partes, W, H) in BICHOS.items():
        sitios = empaquetar(partes, W, H)
        img, glow = pintar(partes, sitios, W, H, REAL if que == 'reina' else FRIO)
        Image.fromarray(img).save(os.path.join(TEX, archivo + '.png'))
        Image.fromarray(glow).save(os.path.join(TEX, archivo + '_brillo.png'))
        if 'ver' in sys.argv:
            e = {'larva': 22, 'selenita': 13, 'reina': 6}[que]
            vistas = [dibujar(partes, sitios, img, glow, y, e, noche=n) for y, n in ((30, False), (100, False), (200, False), (30, True))]
            hoja = Image.new('RGB', (640 * 4, 640))
            for i, v in enumerate(vistas):
                hoja.paste(v, (640 * i, 0))
            hoja.save(os.path.join(sys.argv[-1], que + '.png'))

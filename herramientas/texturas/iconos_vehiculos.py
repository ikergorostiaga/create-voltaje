"""Iconos del mecha y del tanque: se dibujan los modelos montados y se reducen a 32x32.
    python3 iconos_vehiculos.py [carpeta]     (sin carpeta, guarda los iconos del mod)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

from render import render, rot_matrix

P = (8, 8, 8)
D = 'voltaje_defensa:block/'


def colocar(modelo, pivote, destino, m=np.eye(3)):
    """Gira el modelo alrededor de su pivote y lleva el pivote a destino."""
    c = np.array([8, 8, 8.])
    piv, d = np.array(pivote, float), np.array(destino, float)
    return modelo, 0, 0, tuple(d - c + m @ (c - piv)), m


def mecha(a=18, b=-14, apunta=-6):
    m = [colocar(D + 'mecha_cuerpo', P, (0, 27, 0))]
    for s, g in ((-1, a), (1, b)):
        h = rot_matrix('x', -g)
        rodilla = np.array([0, -12, 0]) @ h.T + np.array([s * 6, 24, 0])
        m += [colocar(D + 'mecha_muslo', P, (s * 6, 24, 0), h), colocar(D + 'mecha_pierna', P, rodilla, h @ rot_matrix('x', max(0, -g) * 1.2 + 8))]
    arma = rot_matrix('x', -apunta)
    return m + [colocar(D + 'mecha_ametralladora', P, (-21, 40, -1), arma), colocar(D + 'mecha_canones', P, (-21, 40, -1), arma),
                colocar(D + 'mecha_cohetes', P, (21, 40, -1), arma)]


def oruga(n):
    """Los eslabones a lo largo del recorrido de la cinta: (y, z, giro)."""
    v = [(-13.6, 0.2), (9.4, 0.2), (17.6, 5.2), (17.9, 8.6), (15, 11), (-20, 11), (-22.9, 8.6), (-22.6, 5.2)]
    tramos = [(v[i], v[(i + 1) % len(v)], math.dist(v[i], v[(i + 1) % len(v)])) for i in range(len(v))]
    total, out = sum(t[2] for t in tramos), []
    for k in range(n):
        d = total * k / n
        for a, b, l in tramos:
            if d <= l:
                break
            d -= l
        f = d / l
        out.append((a[1] + (b[1] - a[1]) * f, a[0] + (b[0] - a[0]) * f, 180 - math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))))
    return out


def tanque(giro=25, sube=8):
    t = rot_matrix('y', giro)
    c = t @ rot_matrix('x', -sube)
    q = np.array([0, 4.6, 6]) @ t.T + np.array([0, 16.4, 0])
    m = [colocar(D + 'tanque_casco', (8, 0, 8), (0, 0, 0)), colocar(D + 'tanque_torre', (8, 0, 8), (0, 16.4, 0), t),
         colocar(D + 'tanque_canon', P, q, c), colocar(D + 'tanque_boca', (8, 8, -14), q, c)]
    for s in (-1, 1):
        m += [colocar(D + 'tanque_rueda', P, (s * 14.3, 4.2, -13 + 7.5 * i)) for i in range(4)]
        m += [colocar(D + 'tanque_rueda_chica', P, (s * 14.3, 7.4, z)) for z in (14, -19)]
        m += [colocar(D + 'tanque_eslabon', (8, 7.2, 8), (s * 14.3, y, z), rot_matrix('x', g)) for y, z, g in oruga(44)]
    return m


def helicoptero(giro=20, arma=0):
    m = [colocar(D + 'helicoptero_cabina', (8, -4, 0), (0, 0, 0)), colocar(D + 'helicoptero_cristal', (8, -4, 0), (0, 0, 0)), colocar(D + 'helicoptero_techo', (8, 0, 8), (0, 33, 0)),
         colocar(D + 'helicoptero_cola', (8, 8, 32), (0, 25, -16)), colocar(D + 'helicoptero_rotor', P, (0, 47, 0), rot_matrix('y', giro)),
         colocar(D + 'helicoptero_rotor_cola', P, (3.6, 36.8, -62.6), rot_matrix('x', giro)),
         colocar(D + 'helicoptero_ametralladora', (8, 11, 8), (0, 8, 22), rot_matrix('x', -arma))]
    return m + [colocar(D + 'helicoptero_pala', (8, 8, -16), (0, 47, 0), rot_matrix('y', giro + 90 * i)) for i in range(4)]


def submarino(giro=20):
    return [colocar(D + 'submarino_proa', P, (0, 18, 8)), colocar(D + 'submarino_cristal', P, (0, 18, 8)), colocar(D + 'submarino_popa', P, (0, 18, -26)), colocar(D + 'submarino_torre', (8, 0, 8), (0, 32, 0)),
            colocar(D + 'submarino_helice', P, (0, 18, -46), rot_matrix('z', giro)), colocar(D + 'submarino_aro', P, (0, 18, -46)), colocar(D + 'submarino_patas', (8, 0, 8), (0, 0, 0))]


def avioneta(giro=20, tren=0, mandos=0, diedro=4):
    """tren: grados que se han recogido las ruedas; mandos: grados de alerones, timón y elevadores."""
    A = 'voltaje:block/avioneta_'
    m = [colocar(A + 'cabina', (8, -4, 8), (0, 0, 0)), colocar(A + 'cristal', (8, -4, 8), (0, 0, 0)), colocar(A + 'morro', (8, 8, 0), (0, 17, 14)), colocar(A + 'cola', (8, 8, 32), (0, 17, -22)),
         colocar(A + 'buje', P, (0, 16.6, 41), rot_matrix('z', giro)), colocar(A + 'timon', P, (0, 28, -62.8), rot_matrix('x', -22.5) @ rot_matrix('y', mandos))]
    m += [colocar(A + 'helice', P, (0, 16.6, 41), rot_matrix('z', giro + 120 * i)) for i in range(3)]
    m += [colocar(A + 'elevador', (0, 8, 8), (s * 10.6, 20.4, -59), rot_matrix('x', mandos)) for s in (-1, 1)]
    for s, n in ((1, 'i'), (-1, 'd')):
        g = rot_matrix('z', s * diedro)
        raiz = np.array([s * 8, 13, -6])
        m.append(colocar(A + 'ala_' + n, (-12 if s > 0 else 28, 8, 8), raiz + np.array([0, 0, 8 - 8]), g))
        for x0, ang in ((9, 0), (27, mandos * s)):
            m.append(colocar(A + 'aleron', P, raiz + g @ np.array([s * (x0 + 0), 0, [-9, -7.8][x0 > 20]]), g @ rot_matrix('x', ang)))
        pie = rot_matrix('z', s * tren)
        q = raiz + g @ np.array([s * 14, -1.4, 2])
        m += [colocar(A + 'pata', (8, 16, 8), q, pie), colocar(A + 'rueda', P, q + pie @ np.array([s * 2.4, -9.2, 0]), pie)]
    pie = rot_matrix('x', -tren)
    q = np.array([0, 9.6, 29])
    return m + [colocar(A + 'pata', (8, 16, 8), q, pie), colocar(A + 'rueda', P, q + pie @ np.array([2.6, -6.2, 0]), pie)]


def guardar(cual, ruta, lado=32):
    if cual == 'mecha':
        im = render(mecha(), 512, yaw=30, pitch=18, scale=8.6, centro=(0, 27, 2), bg=(0, 0, 0, 0))
    elif cual == 'helicoptero':
        im = render(helicoptero(), 512, yaw=50, pitch=24, scale=4.6, centro=(0, 24, -10), bg=(0, 0, 0, 0))
    elif cual == 'submarino':
        im = render(submarino(), 512, yaw=50, pitch=16, scale=6, centro=(0, 22, -8), bg=(0, 0, 0, 0))
    elif cual == 'avioneta_electrica':
        im = render(avioneta(), 512, yaw=48, pitch=26, scale=4.0, centro=(0, 18, -8), bg=(0, 0, 0, 0))
    else:
        im = render(tanque(), 512, yaw=40, pitch=24, scale=8.2, centro=(0, 13, 3), bg=(0, 0, 0, 0))
    im = im.convert('RGBA')
    caja = im.getchannel('A').getbbox()
    im = im.crop(caja)
    k = lado / max(im.size)
    im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX)
    a = np.array(im)
    a[..., 3] = np.where(a[..., 3] > 110, 255, 0)
    # un poco más de contraste, que en pequeño se apaga
    a[..., :3] = np.clip((a[..., :3].astype(float) - 60) * 1.25 + 75, 0, 255).astype(np.uint8)
    im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (lado, lado))
    w.paste(im, ((lado - im.width) // 2, (lado - im.height) // 2))
    w.save(ruta)


if __name__ == '__main__':
    destino = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'defensa', 'src', 'main',
                                                                 'resources', 'assets', 'voltaje_defensa', 'textures', 'item')
    for n in ('mecha', 'tanque', 'helicoptero', 'submarino'):
        guardar(n, os.path.join(destino, n + '.png'))
    guardar('avioneta_electrica', os.path.join(destino if len(sys.argv) > 1 else destino.replace(os.path.join('defensa', 'src'), 'src').replace('voltaje_defensa', 'voltaje'), 'avioneta_electrica.png'))

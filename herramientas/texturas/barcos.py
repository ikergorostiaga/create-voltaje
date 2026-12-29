"""Los cascos de los barcos: sus texturas (los dibuja client/Casco.java) y un visor que los monta con sus piezas de cajas.
Las cuadernas se leen de client/Casco.java, así que el dibujo siempre cae en su sitio.
    python3 barcos.py             guarda las texturas
    python3 barcos.py ver x.png   además, una hoja con los tres barcos montados
"""
import math
import os
import re
import sys

import numpy as np
from PIL import Image, ImageDraw

AQUI = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(AQUI, '../../defensa/src/main/java/com/voltaje/defensa/client/Casco.java')
SALIDA = os.path.join(AQUI, '../../defensa/src/main/resources/assets/voltaje_defensa/textures/entity/barco')
AGUA, GRUESO, BARANDA = 1, 0.14, 12


def leer():
    s = open(JAVA, encoding='utf-8').read()
    out = {}
    for n, b, p in re.findall(r'new Casco\("(\w+)", (\w+), new float\[\]\[\] \{(.*?)\}\s*\}\);', s, re.S):
        k = [float(x) for x in re.findall(r'-?[\d.]+(?=f)', p)]
        out[n] = (b == 'true', [k[i:i + 7] for i in range(0, len(k), 7)])
    return out


FORMAS = leer()


def rampa(*hs):
    return np.array([[int(h[i:i + 2], 16) for i in (1, 3, 5)] for h in hs], float)


NAVAL = rampa('#2b333a', '#39434b', '#48545e', '#586671', '#687784', '#788896', '#8999a6', '#9babb7', '#afbdc8', '#c6d1da')
ROJO = rampa('#2a0b09', '#3d100d', '#541712', '#6c1e18', '#842720', '#9b3329', '#b04436', '#c25a49')
NEGRO = rampa('#07090b', '#0d1013', '#14181c', '#1b2026', '#232a31', '#2c343c', '#37414a', '#444f59')
CUBIERTA = rampa('#23282a', '#2c3335', '#363f41', '#414b4d', '#4c5759', '#586465', '#667273', '#758182')
ROBLE = rampa('#1c110a', '#291a0f', '#382415', '#48301c', '#593c24', '#6b4a2d', '#7e5937', '#926a43', '#a67c52', '#bb9166')
CLARA = rampa('#3b2a19', '#4d3821', '#60472a', '#745735', '#886842', '#9c7a50', '#af8c60', '#c19e72', '#d2b187')
EBANO = rampa('#0b0807', '#130e0c', '#1c1512', '#261c18', '#31251f', '#3d2f27', '#4a3a31')
ORO = rampa('#4a2f07', '#6e480c', '#946413', '#b8821e', '#d6a233', '#ecc35a', '#fbe297')
SANGRE = rampa('#2b0707', '#440b0b', '#611010', '#801717', '#9f2222')


def azar(*k):
    """Ruido fijo entre 0 y 1 para matrices de enteros."""
    h = np.zeros(np.broadcast(*k).shape, np.uint64) + np.uint64(1469598103934665603)
    for x in k:
        h = (h ^ (np.asarray(x).astype(np.int64).astype(np.uint64) & np.uint64(0xFFFFFFFF))) * np.uint64(1099511628211)
        h ^= h >> np.uint64(29)
    return (h % np.uint64(100003)).astype(float) / 100003


def nube(u, v, tam, semilla):
    """Manchas suaves, entre 0 y 1."""
    x, y = u / tam, v / tam
    a, b = np.floor(x).astype(int), np.floor(y).astype(int)
    f, g = x - a, y - b
    f, g = f * f * (3 - 2 * f), g * g * (3 - 2 * g)
    q = lambda i, j: azar(a + i, b + j, semilla)
    return (q(0, 0) * (1 - f) + q(1, 0) * f) * (1 - g) + (q(0, 1) * (1 - f) + q(1, 1) * f) * g


class Casco:
    """Las medidas de un barco y su textura. Cada píxel sabe dónde cae: zona 0 el costado, 1 la cubierta, 2 la baranda, 3 el espejo de popa."""

    def __init__(self, nombre):
        self.nombre = nombre
        self.baranda, self.c = FORMAS[nombre]
        c = self.c
        self.z0, self.largo = c[0][0], c[-1][0] - c[0][0]
        self.alto, self.bajo, self.manga = max(q[4] for q in c), min(q[6] for q in c), max(q[1] for q in c)
        self.C, self.T = int((self.alto - self.bajo) * 16 + 0.5), int(self.manga * 32 + 0.5)
        self.L, self.P = round(self.largo * 16), round(self.manga * 32)
        W, H = self.L + self.P, self.C + self.T + BARANDA
        v, u = np.mgrid[0:H, 0:W]
        self.u, self.v = u, v
        self.zona = np.where(v >= self.C + self.T, 2, np.where(v >= self.C, 1, np.where(u >= self.L, 3, 0)))
        self.z = self.z0 + (1 - (u + 0.5) / self.L) * self.largo
        self.y = self.alto - (v + 0.5) / 16
        self.x = np.where(self.zona == 3, self.manga - (u - self.L + 0.5) / 16, (v - self.C + 0.5) / 16 - self.manga)
        zs = [q[0] for q in c]
        self.borda, self.piso = np.interp(self.z, zs, [q[4] for q in c]), np.interp(self.z, zs, [q[5] for q in c])
        self.ancho = np.interp(self.z, zs, [q[1] for q in c])
        self.im = np.zeros((H, W, 4)); self.im[..., 3] = 255

    def pinta(self, donde, rampa_, k):
        """Colorea con una rampa; k: el escalón (con decimales, se tira a suertes)."""
        k = np.floor(k + azar(self.u, self.v, 77) * 0.55).astype(int).clip(0, len(rampa_) - 1)
        self.im[..., :3] = np.where(donde[..., None], rampa_[k], self.im[..., :3])

    def color(self, donde, rgb, mezcla=1.0):
        self.im[..., :3] = np.where(donde[..., None], self.im[..., :3] * (1 - mezcla) + np.array(rgb, float) * mezcla, self.im[..., :3])

    def claro(self, donde, f):
        self.im[..., :3] = np.where(donde[..., None], np.clip(self.im[..., :3] * f, 0, 255), self.im[..., :3])

    def rotulo(self, texto, z, y, alto=11, rgb=(236, 240, 244), sombra=(20, 24, 28), zona=0):
        """Letras cuadradas centradas en (z, y) del costado (o en x, y si es el espejo de popa)."""
        px = letras(texto, alto)
        h, w = px.shape
        cu = (1 - (z - self.z0) / self.largo) * self.L if zona == 0 else self.L + (self.manga - z) * 16
        a, b = round(cu - w / 2), round((self.alto - y) * 16 - h / 2)
        for dx, dy, c in ((1, 1, sombra), (0, 0, rgb)):
            for j, i in zip(*np.nonzero(px)):
                if 0 <= b + j + dy < self.C and 0 <= a + i + dx < self.im.shape[1]:
                    self.im[b + j + dy, a + i + dx, :3] = c

    def guardar(self):
        os.makedirs(SALIDA, exist_ok=True)
        Image.fromarray(np.clip(self.im, 0, 255).astype(np.uint8), 'RGBA').save(f'{SALIDA}/{self.nombre}.png')


GLIFOS = {'V': '10001 10001 10001 10001 10001 01010 00100', '-': '00000 00000 00000 11111 00000 00000 00000', '1': '00100 01100 00100 00100 00100 00100 01110', '0': '01110 10001 10001 10001 10001 10001 01110',
          '8': '01110 10001 10001 01110 10001 10001 01110', '7': '11111 00001 00010 00100 01000 01000 01000', 'O': '01110 10001 10001 10001 10001 10001 01110', 'L': '10000 10000 10000 10000 10000 10000 11111', 'T': '11111 00100 00100 00100 00100 00100 00100',
          'A': '01110 10001 10001 11111 10001 10001 10001', 'J': '00111 00010 00010 00010 00010 10010 01100', 'E': '11111 10000 10000 11110 10000 10000 11111', 'M': '10001 11011 10101 10101 10001 10001 10001',
          'R': '11110 10001 10001 11110 10100 10010 10001', 'G': '01110 10001 10000 10111 10001 10001 01111', 'N': '10001 11001 10101 10011 10001 10001 10001', ' ': '00000 00000 00000 00000 00000 00000 00000'}


def letras(texto, alto):
    f = max(1, round(alto / 7)); filas = []
    for j in range(7):
        filas.append(''.join(GLIFOS[c].split()[j] + '0' for c in texto))
    return np.kron(np.array([[int(q) for q in r] for r in filas]), np.ones((f, f), int))


# ====================================================================== el barco de guerra
def guerra():
    t = Casco('guerra')
    u, v, y, z, x = t.u, t.v, t.y, t.z, t.x
    lado, piso, popa = t.zona == 0, t.zona == 1, t.zona == 3
    casco = lado | popa
    s = np.where(popa, u + 900, u)
    # planchas de 2 por 0,75 bloques, a matajuntas
    fila = np.floor((v + 3) / 12).astype(int); sx = s + (fila % 2) * 16
    k = 5 + (nube(s, v, 26, 1) - 0.5) * 2 + (azar(sx // 32, fila, 2) - 0.5) * 1.1
    k = k - ((v + 3) % 12 == 0) * 1.4 + ((v + 3) % 12 == 1) * 0.8 - (sx % 32 == 0) * 1.1 + (sx % 32 == 1) * 0.5
    k = k + (((v + 3) % 12 == 2) & (sx % 4 == 2)) * 0.9
    # más oscuro hacia abajo, y chorretones que bajan de la cubierta
    k = k - np.clip(2.1 - y, 0, 1.2) * 0.9 - (nube(s, v * 0.12, 3, 3) > 0.74) * 0.9
    t.pinta(casco, NAVAL, k)
    oxido = casco & (nube(s, v * 0.2, 4, 5) > 0.82) & (y < 2.3) & (y > 1.1)
    t.color(oxido, (120, 74, 44), 0.28)
    # la franja negra del agua y el rojo de abajo
    t.pinta(casco & (y < 1.36) & (y >= 1.02), NEGRO, 3 + (nube(s, v, 9, 6) - 0.5) * 2.4 + ((v % 2 == 0) & (azar(s // 3, v, 7) > 0.86)) * 2)
    t.pinta(casco & (y < 1.02), ROJO, 4 + (nube(s, v, 11, 8) - 0.5) * 3 - (azar(s, v, 9) > 0.93) * 1.5)
    t.color(casco & (y < 0.98) & (nube(s, v, 5, 10) > 0.78), (70, 88, 52), 0.5)
    # la borda: un filo claro y una raya cian de la casa
    cerca = t.borda - y
    t.pinta(lado & (cerca >= 0) & (cerca < 0.09), NAVAL, np.full(y.shape, 8.4))
    t.pinta(lado & (cerca >= 0.09) & (cerca < 0.16), NAVAL, np.full(y.shape, 2.4))
    raya = lado & (cerca >= 0.36) & (cerca < 0.49) & (z < 3.9) & (z > -8.6)
    t.color(raya, (46, 176, 200)); t.claro(raya & (azar(u // 2, v, 11) > 0.8), 0.8)
    # ojos de buey con su aro
    for cz in (-7.3, -6.2, -5.1, -3.2, -2.1, 3.1, 4.2):
        d = np.hypot((z - cz) * 16, (y - 1.62) * 16)
        t.pinta(lado & (d < 3.1), NAVAL, np.where(y > 1.62, 8.6, 3.0)); t.color(lado & (d < 2.1), (18, 34, 44)); t.color(lado & (d < 2.1) & (y > 1.66) & ((z - cz) > 0.02), (92, 150, 168))
    # el escobén del ancla, con su chorro de óxido
    d = np.hypot((z - 7.15) * 16, (y - 2.42) * 16)
    t.pinta(lado & (d < 4.2), NAVAL, np.full(y.shape, 3.4)); t.color(lado & (d < 2.6), (12, 14, 16))
    t.color(lado & (np.abs(z - 7.15) < 0.1) & (y < 2.2) & (y > 1.3) & (azar(u, v, 12) > 0.35), (112, 62, 34), 0.55)
    # las marcas del calado
    for i, h in enumerate((1.45, 1.75, 2.05)):
        t.color(lado & (np.abs(z - 8.1) < 0.1) & (np.abs(y - h) < 0.05), (232, 236, 240))
    t.rotulo('808', 5.3, 1.98, 14)      # se lee igual del derecho que del revés: los dos lados usan el mismo dibujo
    # ---- popa: el nombre, dos escobenes y una franja de peligro
    t.pinta(popa & (np.abs(np.abs(x) - 1.15) < 0.17) & (np.abs(y - 1.95) < 0.11), NEGRO, np.full(y.shape, 1.0))
    t.rotulo('VOLTAJE', 0, 1.7, 7, zona=3)
    # ---- la cubierta: antideslizante con planchas, el círculo de las torres y los pasillos marcados
    zz = np.floor(-z * 16).astype(int); xx = np.floor(x * 16).astype(int)
    k = 3.6 + (nube(zz, xx, 22, 20) - 0.5) * 1.4 + (azar(zz // 28, (xx + 200) // 20, 21) - 0.5) * 0.8 + ((zz + xx) % 4 == 0) * 0.5 - ((zz % 28 == 0) | ((xx + 200) % 20 == 0)) * 1.3
    t.pinta(piso, CUBIERTA, k)
    borde = t.ancho - GRUESO - np.abs(x)
    t.pinta(piso & (borde < 0.22), CUBIERTA, 1.6 + (azar(zz // 9, 3, 22) > 0.7) * 0.6)
    t.color(piso & (borde >= 0.22) & (borde < 0.29) & (z < 6.6), (196, 202, 206), 0.8)
    for cz, r in ((4.6, 1.45), (2.0, 1.45), (-6.8, 1.5)):
        d = np.hypot(z - cz, x)
        t.color(piso & (np.abs(d - r) < 0.06), (222, 178, 48)); t.color(piso & (d < r - 0.06) & (d > r - 0.2) & ((np.arctan2(x, z - cz) * 180 / math.pi) % 24 < 12), (222, 178, 48), 0.85)
        t.claro(piso & (d < r - 0.2), 0.78)
    # escotillas y cáncamos
    for cz, cx in ((7.2, 0), (-8.1, 0.9), (-8.1, -0.9), (0.9, 1.75), (0.9, -1.75)):
        a, b = np.abs(z - cz), np.abs(x - cx)
        t.pinta(piso & (a < 0.3) & (b < 0.3), NAVAL, np.where((a > 0.23) | (b > 0.23), 6.5, 4.4)); t.color(piso & (np.hypot(z - cz, x - cx) < 0.09), (40, 46, 50))
    t.color(piso & (azar(zz // 2, xx // 2, 23) > 0.985), (108, 74, 50), 0.6)
    # ---- la baranda: postes y tres cables, y se acaba en la proa
    b, h = t.zona == 2, v - t.C - t.T
    poste = u % 16 < 1
    ve = b & ((poste) | (h == 1) | (h == 5) | (h == 9)) & (u > 8)
    t.im[..., 3] = np.where(b & ~ve, 0, 255)
    t.pinta(ve, NAVAL, np.where(poste, 6.6, np.where(h == 1, 7.6, 5.2)))
    t.guardar()


# ====================================================================== los barcos piratas
def tablas(t, donde, rampa_, base, s, v, alto=5, largo=46, semilla=30):
    """Tablones a lo largo, con sus juntas, clavos y vetas."""
    f = np.floor(v / alto).astype(int); sx = s + (azar(f, semilla) * largo).astype(int)
    n = np.floor(sx / largo).astype(int)
    k = base + (azar(f, n, semilla + 1) - 0.5) * 2 + (nube(s * 0.25, v * 2.2, 3, semilla + 2) - 0.5) * 1.6
    k = k - (v % alto == 0) * 2 + (v % alto == 1) * 0.7 - (sx % largo == 0) * 1.7 - (((sx % largo == 2) | (sx % largo == largo - 2)) & (v % alto == alto // 2)) * 1.6
    t.pinta(donde, rampa_, k)


def pirata(nombre, galeon):
    t = Casco(nombre)
    u, v, y, z, x = t.u, t.v, t.y, t.z, t.x
    lado, piso, popa = t.zona == 0, t.zona == 1, t.zona == 3
    casco = lado | popa
    s = np.where(popa, u + 700, u)
    cerca = t.borda - y
    tablas(t, casco, ROBLE, 4.4 - np.clip(1.7 - y, 0, 1.2) * 1.3, s, v)
    # de media altura para arriba, pintado: negro y rojo oscuro
    arriba = 0.95 if galeon else 0.62
    tablas(t, lado & (cerca < arriba) & (cerca >= 0), EBANO, np.full(y.shape, 3.4), s, v, semilla=40)
    tablas(t, casco & (y < 1.02), EBANO, 2.6 + (nube(s, v, 8, 41) - 0.5) * 2, s, v, semilla=42)
    t.color(casco & (y < 1.1) & (nube(s, v, 5, 43) > 0.66), (58, 78, 44), 0.55)
    t.color(casco & (y < 1.5) & (azar(s // 2, v // 2, 44) > 0.965), (150, 148, 132), 0.6)
    # los cintones: tablas gruesas que recorren el casco, con el filo dorado
    for d, a in (((0, 0.12), (arriba, 0.13), (arriba + 1.0, 0.13), (arriba + 1.75, 0.12)) if galeon else ((0, 0.1), (arriba, 0.12))):
        q = lado & (cerca >= d) & (cerca < d + a) & (y > 1.1)
        t.pinta(q, ROBLE, np.where(cerca < d + 0.05, 7.6, 5.4)); t.pinta(lado & (cerca >= d + a) & (cerca < d + a + 0.06) & (y > 1.1), EBANO, np.full(y.shape, 0.6))
    raya = lado & (cerca >= arriba - 0.16) & (cerca < arriba - 0.06) & (y > 1.1)
    t.pinta(raya, ORO, 3.4 + (azar(u // 3, 1, 45) - 0.5) * 1.6)
    # las portas de los cañones, con el hueco oscuro y la tapa roja levantada
    portas = [(q, 2.55) for q in (-5.6, -3.2, -1.6, 0, 1.6, 3.2)] if galeon else [(q, 1.98) for q in (-1.6, 0, 1.6)]
    for cz, cy in portas:
        a, b = np.abs(z - cz), y - cy
        t.pinta(lado & (a < 0.34) & (np.abs(b) < 0.34), ROBLE, np.where(np.abs(b) > 0.27, 7.2, 6)); t.color(lado & (a < 0.27) & (np.abs(b) < 0.27), (10, 7, 6))
        t.pinta(lado & (a < 0.32) & (b >= 0.3) & (b < 0.56), SANGRE, np.where(b > 0.5, 4.2, 3) + (a > 0.27) * -1)
    if galeon:
        # ventanas del castillo de popa, encendidas
        for cz in (-9.2, -8.2, -7.2, -5.6, -4.4):
            cy = 4.9 if cz < -6.55 else 3.75
            a, b = np.abs(z - cz), np.abs(y - cy)
            t.pinta(lado & (a < 0.3) & (b < 0.36), ORO, np.full(y.shape, 3.2)); t.color(lado & (a < 0.22) & (b < 0.28), (255, 196, 92)); t.color(lado & (a < 0.22) & (b < 0.28) & ((a < 0.035) | (b < 0.035)), (70, 44, 20))
        t.pinta(popa & (y > 3.1), EBANO, 3.2 + (nube(s, v, 9, 47) - 0.5) * 1.5)
        for cy in (3.3, 4.55, 5.75):
            t.pinta(popa & (np.abs(y - cy) < 0.09), ORO, 3.6 + (u % 5 == 0) * 1.4)
        for cy, xs in ((3.95, (-1.25, -0.42, 0.42, 1.25)), (5.15, (-0.95, 0, 0.95))):
            for cx in xs:
                a, b = np.abs(x - cx), np.abs(y - cy)
                t.pinta(popa & (a < 0.34) & (b < 0.42), ORO, np.full(y.shape, 3)); t.color(popa & (a < 0.27) & (b < 0.34), (255, 190, 84)); t.color(popa & (a < 0.27) & (b < 0.34) & ((a < 0.035) | (np.abs(b - 0.12) < 0.035)), (66, 40, 18))
        t.rotulo('LA MAREA', 0, 2.75, 7, rgb=(236, 195, 90), sombra=(40, 24, 8), zona=3)
    else:
        t.pinta(popa & (np.abs(y - 2.35) < 0.07), ORO, np.full(y.shape, 3.4))
        for cx in (-0.62, 0.62):
            a, b = np.abs(x - cx), np.abs(y - 1.95)
            t.pinta(popa & (a < 0.32) & (b < 0.26), ORO, np.full(y.shape, 3)); t.color(popa & (a < 0.25) & (b < 0.19), (255, 190, 84)); t.color(popa & (a < 0.25) & (b < 0.19) & (a < 0.035), (66, 40, 18))
    # ---- la cubierta: tablas claras, gastadas, con el borde más oscuro
    zz, xx = np.floor(-z * 16).astype(int) + 1000, np.floor(x * 16).astype(int) + 200
    tablas(t, piso, CLARA, np.full(y.shape, 4.0), zz, xx, 4, 40, 50)
    t.pinta(piso & (t.ancho - GRUESO - np.abs(x) < 0.16), ROBLE, 3.4 + (azar(zz // 16, 5, 51) - 0.5))
    a, b = np.abs(z - (1.4 if galeon else 1.9)), np.abs(x)
    boca = piso & (a < 0.75) & (b < 0.75)
    t.pinta(boca, ROBLE, np.where((a > 0.65) | (b > 0.65), 6.4, 1.0)); t.pinta(boca & (a < 0.65) & (b < 0.65) & ((zz % 5 == 0) | (xx % 5 == 0)), ROBLE, np.full(y.shape, 5.6))
    t.color(piso & (azar(zz // 3, xx // 3, 52) > 0.99), (60, 20, 16), 0.45)
    t.im[..., 3] = np.where(t.zona == 2, 0, 255)
    t.guardar()


def hacer():
    guerra(); pirata('balandra', False); pirata('galeon', True)


# ====================================================================== el visor
def perfil(q, lado):
    d = max(0, q[1] - GRUESO)
    return [(0, q[5]), (d * lado, q[5]), (d * lado, q[4]), (q[1] * lado, q[4]), (q[2] * lado, AGUA), (q[3] * lado, q[6] + (AGUA - q[6]) * 0.3), (0, q[6])]


def caras_casco(nombre):
    """Las planchas del casco como las hace client/Casco.java: [(4 puntos, 4 uv, textura, brillo)]."""
    t = Casco(nombre); im = np.asarray(Image.open(f'{SALIDA}/{nombre}.png').convert('RGBA')).astype(float)
    H = t.C + t.T + BARANDA; v1, v2, up = t.C / H, (t.C + t.T) / H, t.largo / (t.largo + 2 * t.manga)
    costado, tabla = lambda q: (t.alto - q[1]) / (t.alto - t.bajo) * v1, lambda q: v1 + min(0.995, max(0.005, (q[0] / t.manga + 1) / 2)) * (v2 - v1)
    out = []
    for a, b in zip(t.c, t.c[1:]):
        ua, ub = (1 - (a[0] - t.z0) / t.largo) * up, (1 - (b[0] - t.z0) / t.largo) * up
        for lado in (-1, 1):
            pa, pb = perfil(a, lado), perfil(b, lado)
            for k in range(6):
                f = tabla if k < 2 else costado
                out.append(([(*pa[k], a[0]), (*pb[k], b[0]), (*pb[k + 1], b[0]), (*pa[k + 1], a[0])], [(ua, f(pa[k])), (ub, f(pb[k])), (ub, f(pb[k + 1])), (ua, f(pa[k + 1]))], im, 0))
            if t.baranda:
                xa, xb, h = max(0, a[1] - 0.07) * lado, max(0, b[1] - 0.07) * lado, BARANDA / 16
                out.append(([(xa, a[4] + h, a[0]), (xb, b[4] + h, b[0]), (xb, b[4], b[0]), (xa, a[4], a[0])], [(ua, v2), (ub, v2), (ub, 1), (ua, 1)], im, 0))
    d, pop = perfil(t.c[0], 1), lambda x: up + (1 - up) * (1 - x / t.manga) / 2
    for q, r in zip(d[3:], d[4:]):
        out.append(([(q[0], q[1], t.z0), (-q[0], q[1], t.z0), (-r[0], r[1], t.z0), (r[0], r[1], t.z0)], [(pop(q[0]), costado(q)), (pop(-q[0]), costado(q)), (pop(-r[0]), costado(r)), (pop(r[0]), costado(r))], im, 0))
    return out


ESQUINAS = {'up': ((0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)), 'down': ((0, 0, 1), (1, 0, 1), (1, 0, 0), (0, 0, 0)), 'north': ((1, 1, 0), (0, 1, 0), (0, 0, 0), (1, 0, 0)),
            'south': ((0, 1, 1), (1, 1, 1), (1, 0, 1), (0, 0, 1)), 'west': ((0, 1, 0), (0, 1, 1), (0, 0, 1), (0, 0, 0)), 'east': ((1, 1, 1), (1, 1, 0), (1, 0, 0), (1, 0, 1))}


def caras_modelo(nombre, pivote, destino, m=np.eye(3)):
    """Un modelo de cajas con su pivote (píxeles) llevado a destino (bloques), girado con m."""
    from render import load_model, load_tex, resolve, rot_matrix
    tex, els = load_model('voltaje_defensa:block/' + nombre)
    out = []
    for e in els:
        f, a = np.array(e['from'], float), np.array(e['to'], float); r = e.get('rotation')
        for cara, d in e['faces'].items():
            p = np.array([[(f, a)[q[i]][i] for i in range(3)] for q in ESQUINAS[cara]])
            if r:
                o = np.array(r['origin'], float); p = (p - o) @ rot_matrix(r['axis'], r['angle']).T + o
            p = (p - np.array(pivote, float)) / 16 @ m.T + np.array(destino, float)
            im = np.asarray(load_tex(resolve(tex, d['texture']))).astype(float); im = im * 255 if im.max() <= 1 else im
            u0, v0, u1, v1 = [q / 16 for q in d['uv']]
            out.append((p.tolist(), [(u0, v0), (u1, v0), (u1, v1), (u0, v1)], im, 1 if d.get('neoforge_data', {}).get('block_light') or e.get('neoforge_data', {}).get('block_light') else 0))
    return out


def pintar(caras, ancho=900, alto=600, yaw=30, pitch=20, escala=40, centro=(0, 2, 0), fondo=(46, 66, 88), agua=True):
    yw, pt = math.radians(yaw), math.radians(pitch)
    cam = np.array([math.cos(pt) * math.sin(yw), math.sin(pt), math.cos(pt) * math.cos(yw)])
    right = np.cross(-cam, (0, 1, 0)); right /= np.linalg.norm(right)
    up = np.cross(right, -cam)
    col = np.zeros((alto, ancho, 3)); col[:] = fondo
    zb = np.full((alto, ancho), -1e9); sol = np.array([0.45, 0.8, 0.4]); sol /= np.linalg.norm(sol)
    if agua:
        azul = np.zeros((2, 2, 4)); azul[:] = (38, 78, 132, 255)
        caras = caras + [([(-40, 1, -40), (40, 1, -40), (40, 1, 40), (-40, 1, 40)], [(0, 0), (1, 0), (1, 1), (0, 1)], azul, 0)]
    for P, U, im, brillo in caras:
        P = np.array(P) - np.array(centro); X, Y, Z = P @ right * escala + ancho / 2, alto / 2 - P @ up * escala, P @ cam
        n = np.cross(P[1] - P[0], P[3] - P[0]); m = np.linalg.norm(n)
        if m < 1e-9:
            n = np.cross(P[2] - P[1], P[3] - P[1]); m = np.linalg.norm(n)
        if m < 1e-9:
            continue
        n = n / m; n = n if n @ cam > 0 else -n
        luz = 1 if brillo else 0.45 + 0.6 * max(0, n @ sol) + 0.08 * max(0, n @ -sol)
        H, W = im.shape[:2]
        for i in ((0, 1, 2), (0, 2, 3)):
            x, y, z = X[list(i)], Y[list(i)], Z[list(i)]
            a0, a1, b0, b1 = max(0, int(x.min())), min(ancho, int(x.max()) + 2), max(0, int(y.min())), min(alto, int(y.max()) + 2)
            det = (x[1] - x[0]) * (y[2] - y[0]) - (x[2] - x[0]) * (y[1] - y[0])
            if a0 >= a1 or b0 >= b1 or abs(det) < 1e-9:
                continue
            gy, gx = np.mgrid[b0:b1, a0:a1] + 0.5
            w1 = ((gx - x[0]) * (y[2] - y[0]) - (x[2] - x[0]) * (gy - y[0])) / det
            w2 = ((x[1] - x[0]) * (gy - y[0]) - (gx - x[0]) * (y[1] - y[0])) / det
            w0 = 1 - w1 - w2; d = w0 * z[0] + w1 * z[1] + w2 * z[2]
            ok = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6) & (d > zb[b0:b1, a0:a1] + 1e-6)
            if not ok.any():
                continue
            uu = np.clip(((w0 * U[i[0]][0] + w1 * U[i[1]][0] + w2 * U[i[2]][0]) * W).astype(int), 0, W - 1); vv = np.clip(((w0 * U[i[0]][1] + w1 * U[i[1]][1] + w2 * U[i[2]][1]) * H).astype(int), 0, H - 1)
            c = im[vv, uu]; ok &= c[..., 3] > 25
            col[b0:b1, a0:a1] = np.where(ok[..., None], c[..., :3] * luz, col[b0:b1, a0:a1]); zb[b0:b1, a0:a1] = np.where(ok, d, zb[b0:b1, a0:a1])
    return Image.fromarray(np.clip(col, 0, 255).astype(np.uint8))


def montado(cual):
    """Un barco con todas sus piezas, como lo pone su dibujo en el juego."""
    try:
        import arte_defensa_v10
        return caras_casco(cual) + arte_defensa_v10.piezas_de(cual)
    except ImportError:
        return caras_casco(cual)


if __name__ == '__main__':
    hacer()
    if len(sys.argv) > 2:
        o = Image.new('RGB', (1800, 1500))
        for i, (n, e) in enumerate((('guerra', 42), ('balandra', 60), ('galeon', 38))):
            q = montado(n)
            o.paste(pintar(q, 1000, 500, 52, 22, e, (0, 2.4 if i < 1 else 3.4, 0)), (0, i * 500)); o.paste(pintar(q, 800, 500, 205, 26, e * 0.85, (0, 2.4 if i < 1 else 3.4, 0)), (1000, i * 500))
        o.save(sys.argv[2])

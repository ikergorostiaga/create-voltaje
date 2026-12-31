"""Los 29 anuncios de la Ciudad de Neón (carteles de pie, tumbados, hologramas y rótulos de los locales) y los rascacielos del horizonte.
    python3 anuncios_ciudad.py [ver X.png] [números]
"""
import math
import os
import random
import sys

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

import arte_cromo as ac
import cromo_iconos as ci
from cromo_iconos import aro, bola, caja, cilindro, corte, curva, fundir, girada, huevo, menos, tubo, union
import px

OUT = os.path.join(px.OUT, 'textures', 'anuncio')
os.makedirs(OUT, exist_ok=True)
SS = 3
F = '/usr/share/fonts/'
FUENTES = {'negra': F + 'opentype/inter/InterDisplay-Black.otf', 'media': F + 'opentype/inter/InterDisplay-SemiBold.otf', 'fina': F + 'opentype/inter/InterDisplay-Medium.otf', 'inclinada': F + 'opentype/inter/InterDisplay-BlackItalic.otf',
           'letra': F + 'truetype/crosextra/Caladea-BoldItalic.ttf', 'dejavu': F + 'truetype/dejavu/DejaVuSans-Bold.ttf'}
CI, RO, AM, VE, NA, MO, BL, RJ = (56, 232, 255), (255, 60, 190), (255, 210, 50), (70, 255, 150), (255, 150, 50), (160, 100, 255), (240, 248, 255), (255, 60, 80)


def fuente(cual, t):
    return ImageFont.truetype(FUENTES[cual], int(round(t * SS)))


class Cartel:
    """Un lienzo en píxeles del dibujo final (por dentro, tres veces más grande)."""

    def __init__(self, w, h, arriba=(0, 0, 0), abajo=None):
        self.w, self.h = w, h
        abajo = abajo or arriba
        t = np.linspace(0, 1, h * SS)[:, None, None]
        a = np.array(arriba) * (1 - t) + np.array(abajo) * t
        self.im = Image.fromarray(np.broadcast_to(a, (h * SS, w * SS, 3)).clip(0, 255).astype(np.uint8), 'RGB')

    def suma(self, capa, k=1.0):
        """Luz encima de lo que haya."""
        if k != 1:
            capa = capa.point(lambda v: int(min(255, v * k)))
        self.im = ImageChops.add(self.im, capa)

    def capa(self):
        return Image.new('RGB', self.im.size)

    def brillo(self, x, y, r, c, k=1.0):
        yy, xx = np.mgrid[0:self.h * SS, 0:self.w * SS]
        d = np.clip(1 - np.hypot(xx - x * SS, yy - y * SS) / (r * SS), 0, 1) ** 2 * k
        self.suma(Image.fromarray((d[..., None] * np.array(c)).clip(0, 255).astype(np.uint8), 'RGB'))

    def rayos(self, x, y, n, c, k=0.5):
        yy, xx = np.mgrid[0:self.h * SS, 0:self.w * SS]
        a = np.arctan2(yy - y * SS, xx - x * SS)
        d = np.hypot(xx - x * SS, yy - y * SS) / (max(self.w, self.h) * SS)
        f = (np.sin(a * n) > 0) * np.clip(1.1 - d, 0, 1) * k
        self.suma(Image.fromarray((f[..., None] * np.array(c)).clip(0, 255).astype(np.uint8), 'RGB'))

    def poli(self, pts, c):
        ImageDraw.Draw(self.im).polygon([(x * SS, y * SS) for x, y in pts], c)

    def rect(self, x0, y0, x1, y1, c, r=0):
        ImageDraw.Draw(self.im).rounded_rectangle((x0 * SS, y0 * SS, x1 * SS, y1 * SS), r * SS, c)

    def texto(self, x, y, s, cual, t, c, ancla='mm', borde=0, cb=(0, 0, 0), ancho=None):
        f = fuente(cual, t)
        while ancho and f.getlength(s) > ancho * SS:
            t *= 0.97
            f = fuente(cual, t)
        ImageDraw.Draw(self.im).text((x * SS, y * SS), s, font=f, fill=c, anchor=ancla, stroke_width=int(borde * SS), stroke_fill=cb)

    def neon(self, dibuja, c, g=2.0, fuerza=1.0):
        """Un tubo de neón: dibuja(d, color, grosor) se llama para el halo, el color y el alma blanca."""
        for r, k in ((9, 0.8), (4, 0.75), (1.6, 0.6)):
            l = self.capa(); dibuja(ImageDraw.Draw(l), c, g * SS)
            self.suma(l.filter(ImageFilter.GaussianBlur(r * SS)), k * fuerza)
        l = self.capa(); dibuja(ImageDraw.Draw(l), c, g * SS); self.im = ImageChops.lighter(self.im, l)
        l = self.capa(); dibuja(ImageDraw.Draw(l), tuple(int(255 - (255 - v) * 0.22) for v in c), g * SS * 0.42); self.im = ImageChops.lighter(self.im, l.filter(ImageFilter.GaussianBlur(0.35 * SS)))

    def neon_texto(self, x, y, s, cual, t, c, g=1.5, ancho=None):
        f = fuente(cual, t)
        while ancho and f.getlength(s) > ancho * SS:
            t *= 0.97
            f = fuente(cual, t)

        def d(dr, col, gr):
            dr.text((x * SS, y * SS), s, font=f, fill=col, anchor='mm')
            if gr < g * SS:     # el alma: se come el borde de la letra
                m = Image.new('L', self.im.size); ImageDraw.Draw(m).text((x * SS, y * SS), s, font=f, fill=255, anchor='mm')
                m = m.filter(ImageFilter.MinFilter(max(3, int(0.55 * SS) * 2 + 1)))
                caja_ = (0, 0, *self.im.size); dr._image.paste((0, 0, 0), caja_); dr._image.paste(col, caja_, m)
        self.neon(d, c, g)

    def pega(self, im, x, y, ancho, sombra=True):
        """Pega un dibujo con transparencia, centrado en (x, y)."""
        k = ancho * SS / im.width
        im = im.resize((int(im.width * k), int(im.height * k)), Image.LANCZOS)
        p = (int(x * SS - im.width / 2), int(y * SS - im.height / 2))
        if sombra:
            m = Image.new('L', self.im.size); m.paste(im.getchannel('A'), p)
            self.im = Image.composite(Image.new('RGB', self.im.size), self.im, m.filter(ImageFilter.GaussianBlur(3 * SS)).point(lambda v: int(v * 0.55)))
        self.im.paste(im, p, im)

    def acaba(self, trama=0.10):
        """A su tamaño, con la trama de los puntos de luz de una pantalla."""
        a = np.asarray(self.im.resize((self.w, self.h), Image.LANCZOS)).astype(float)
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        a *= (1 - trama * ((yy % 2) == 1) - trama * 0.5 * ((xx % 2) == 1))[..., None]
        # las esquinas, un poco más apagadas
        d = np.hypot((xx - self.w / 2) / (self.w / 2), (yy - self.h / 2) / (self.h / 2))
        a *= (1 - 0.22 * np.clip(d - 0.75, 0, 1) / 0.66)[..., None]
        return Image.fromarray(np.dstack([a.clip(0, 255), np.full((self.h, self.w), 255)]).astype(np.uint8), 'RGBA')


def solido(formas, lado=150, ss=3, **k):
    return ci.pintar(formas, lado=lado, ss=ss, **k)[0]


def bloque(modelos, tam=700, escala=13, colores=None, **k):
    """Un modelo del juego, con el fondo transparente. colores: {trozo del nombre de la textura: color}."""
    import render
    lee = render.load_tex
    if colores:
        def t(ref, frame=0):
            a = lee(ref, frame)
            for n, c in colores.items():
                if n in ref:
                    a = np.array(a, copy=True); a[..., :3] = a[..., :3] * np.array(c) / 255
            return a
        render.load_tex = t
    try:
        a = np.array(render.render([(f'voltaje_cromo:block/{m}', 0, 0) for m in modelos], size=tam, scale=escala, bg=(1, 2, 3, 255), **k))
    finally:
        render.load_tex = lee
    if a.shape[2] == 3:
        a = np.dstack([a, np.full(a.shape[:2], 255)])
    fondo = (a[..., 0] == 1) & (a[..., 1] == 2) & (a[..., 2] == 3)
    a[..., 3] = np.where(fondo, 0, 255)
    im = Image.fromarray(a.astype(np.uint8), 'RGBA')
    return im.crop(im.getbbox())


# ====================================================================== de pie (160 x 240)
PIE = (160, 240)


def cola():
    c = Cartel(*PIE, (196, 12, 40), (92, 0, 22)); c.rayos(80, 128, 14, (255, 60, 60), 0.55); c.brillo(80, 128, 90, (255, 130, 90), 0.8)
    lata = [(cilindro((0, 0, 0), 0.5, 0.78, 1, 0.08), '#d8102c'), (cilindro((0, 0.80, 0), 0.43, 0.05), 'cromo'), (cilindro((0, -0.80, 0), 0.43, 0.05), 'cromo'), (menos(cilindro((0, 0, 0), 0.512, 0.24, 1, 0.01), cilindro((0, 0, 0), 0.49, 0.5)), '#fff4f4'),
            (tubo((0.1, 0.87, 0.05), (0.1, 0.87, 0.24), 0.05), 'cromo')]
    # el rayo de la lata
    for a, b in (((0.12, 0.2, 0.5), (-0.1, 0.0, 0.53)), ((-0.1, 0.0, 0.53), (0.1, 0.0, 0.53)), ((0.1, 0.0, 0.53), (-0.12, -0.2, 0.5))):
        lata.append((tubo(a, b, 0.04), '!ff2040'))
    c.pega(solido([(girada(f, 2, -13), m) for f, m in lata], yaw=0, pitch=14, zoom=0.98), 82, 134, 138)
    rnd = random.Random(3)
    for _ in range(26):     # gotas y chispas
        x, y = rnd.uniform(6, 154), rnd.uniform(66, 200)
        c.brillo(x, y, rnd.uniform(2, 5), (255, 220, 190), 0.9)
    c.texto(80, 30, 'VOLTA', 'inclinada', 47, (255, 255, 255), borde=2, cb=(110, 0, 20), ancho=146); c.texto(80, 62, 'COLA', 'inclinada', 34, (255, 226, 120), borde=1.6, cb=(110, 0, 20))
    c.texto(80, 218, '¡DALE CHISPA!', 'negra', 19, (255, 255, 255), ancho=144)
    return c


def mano():
    c = Cartel(*PIE, (6, 16, 34), (16, 40, 64)); c.brillo(80, 120, 110, (30, 150, 190), 0.7)
    d = ImageDraw.Draw(c.im)
    for i in range(0, 240, 12):
        d.line((0, i * SS, 160 * SS, i * SS), (14, 44, 66), 1)
    for i in range(0, 160, 12):
        d.line((i * SS, 0, i * SS, 240 * SS), (14, 44, 66), 1)
    f = [(fundir(0.12, caja((0, -0.28, 0), (0.3, 0.3, 0.1), 0.09), tubo((0, -0.6, 0), (0, -1.05, 0), 0.17)), 'cromo'), (aro((0, -0.72, 0), 0.2, 0.035), '!38e8ff'), (aro((0, -0.88, 0), 0.19, 0.03), '!ff3cbe')]
    for i, (x, l, ab) in enumerate(((-0.24, 0.62, -7), (-0.08, 0.74, -2), (0.08, 0.70, 3), (0.24, 0.56, 9))):
        s, k = math.sin(math.radians(ab)), math.cos(math.radians(ab))
        p = [(x + s * l * t, 0.0 + k * l * t, 0.03 + 0.10 * t * t) for t in (0, 0.42, 0.74, 1)]
        for a, b, r in zip(p, p[1:], (0.074, 0.068, 0.06)):
            f.append((tubo(a, b, r, r * 0.93), 'cromo'))
        for q in p[:3]:
            f.append((bola((q[0], q[1], q[2] + 0.03), 0.062), 'oscuro'))
        f.append((bola((p[3][0], p[3][1] + 0.02, p[3][2] + 0.045), 0.028), '!38e8ff'))
    p = [(-0.26, -0.36, 0.04), (-0.48, -0.14, 0.1), (-0.58, 0.1, 0.15)]
    f += [(tubo(p[0], p[1], 0.085, 0.075), 'cromo'), (tubo(p[1], p[2], 0.072, 0.06), 'cromo'), (bola(p[1], 0.078), 'oscuro'), (bola((-0.58, 0.12, 0.2), 0.028), '!38e8ff'), (cilindro((0, -0.28, 0.1), 0.12, 0.03, 2), 'oscuro'), (cilindro((0, -0.28, 0.12), 0.07, 0.03, 2), '!38e8ff')]
    for x in (-0.16, 0.16):
        f.append((tubo((x, -0.5, 0.11), (x * 0.9, -0.08, 0.11), 0.014), '!38e8ff'))
    c.pega(solido(f, yaw=14, pitch=6, zoom=0.92, centro=(-0.06, -0.14, 0), lado=190), 80, 124, 178)
    c.texto(80, 24, 'CROMO & CÍA', 'negra', 23, (240, 250, 255), ancho=146); c.rect(30, 38, 130, 39.4, CI)
    c.texto(80, 208, 'TU CUERPO,', 'fina', 16, (170, 220, 236)); c.texto(80, 226, 'PERO MEJOR', 'negra', 20, CI, ancho=144)
    return c


def taxi():
    c = Cartel(*PIE, (255, 206, 30), (246, 150, 10)); c.rayos(80, 140, 12, (60, 40, 10), 0.7)
    for i in range(-1, 12):     # la franja de damas
        for j in range(3):
            if (i + j) % 2:
                c.rect(i * 14, 66 + j * 8, i * 14 + 14, 74 + j * 8, (20, 18, 20))
            else:
                c.rect(i * 14, 66 + j * 8, i * 14 + 14, 74 + j * 8, (250, 250, 250))
    c.pega(bloque(('coche_berlina', 'coche_berlina_pintado', 'coche_berlina_neon', 'coche_berlina_cristal', 'coche_taxi'), colores={'moto_pintura': (255, 200, 30), 'moto_neon_luz': (120, 240, 255)}, yaw=36, pitch=16, centro=(8, 20, 8)), 80, 142, 150)
    c.texto(80, 24, 'TAXI', 'negra', 48, (24, 20, 16), ancho=140); c.texto(80, 54, 'AÉREO 24 H', 'negra', 20, (24, 20, 16), ancho=140)
    c.rect(10, 196, 150, 232, (24, 20, 16), 6); c.texto(80, 206, 'LA PRIMERA CARRERA,', 'media', 11, (255, 226, 120), ancho=130); c.texto(80, 221, '¡GRATIS!', 'negra', 17, (255, 255, 255))
    return c


def perfume():
    c = Cartel(*PIE, (58, 16, 96), (14, 6, 34)); c.brillo(80, 120, 100, (190, 70, 255), 0.75); c.brillo(110, 80, 60, (90, 140, 255), 0.5)
    f = [(caja((0, -0.2, 0), (0.46, 0.56, 0.24), 0.12), '#7a3cc8'), (caja((0, -0.3, 0.04), (0.38, 0.4, 0.24), 0.08), '!c88cff'), (cilindro((0, 0.42, 0), 0.15, 0.08), 'oro'), (caja((0, 0.66, 0), (0.22, 0.2, 0.2), 0.05), 'cromo'), (caja((0, -0.2, 0.26), (0.24, 0.13, 0.03), 0.02), 'oro')]
    c.pega(solido(f, yaw=24, pitch=12, zoom=0.98), 80, 132, 140)
    rnd = random.Random(8)

    def rayo(d, col, g):        # la tormenta de dentro
        for x0, y0, x1, y1 in ((20, 60, 58, 104), (146, 66, 104, 100), (150, 176, 112, 156), (14, 180, 50, 160)):
            r = random.Random(x0); pts = [(x0 + (x1 - x0) * t / 6 + (r.uniform(-5, 5) if 0 < t < 6 else 0), y0 + (y1 - y0) * t / 6 + (r.uniform(-5, 5) if 0 < t < 6 else 0)) for t in range(7)]
            d.line([(a * SS, b * SS) for a, b in pts], col, int(g), joint='curve')
    c.neon(rayo, (190, 150, 255), 1.4)
    for _ in range(30):
        c.brillo(rnd.uniform(0, 160), rnd.uniform(50, 205), rnd.uniform(1.5, 4), (255, 220, 255), 0.8)
    c.texto(80, 30, 'Ion', 'letra', 54, (255, 240, 255)); c.texto(80, 212, 'agua de tormenta', 'letra', 19, (236, 200, 255), ancho=140); c.texto(80, 230, 'PARA ELLA, ÉL Y SU ROBOT', 'fina', 9, (190, 150, 230), ancho=140)
    return c


def pelicula():
    c = Cartel(*PIE, (20, 6, 60), (230, 40, 130))
    d = ImageDraw.Draw(c.im)
    for y in range(74, 172):        # el sol a rayas
        r2 = 46 ** 2 - (y - 122) ** 2
        if r2 > 0 and not (y > 118 and (y - 118) % 9 < (y - 118) / 14 + 1.5):
            w = math.sqrt(r2); t = (y - 74) / 98
            d.rectangle(((80 - w) * SS, y * SS, (80 + w) * SS, (y + 1) * SS), (255, int(236 - 170 * t), int(70 + 70 * t)))
    rnd = random.Random(5)
    x = 0
    while x < 160:
        w, h = rnd.randint(9, 18), rnd.randint(18, 62) + (24 if abs(x - 80) > 44 else 0)
        c.rect(x, 172 - h, x + w, 176, (18, 6, 40))
        for yy in range(int(174 - h), 172, 5):
            for xx in range(x + 2, x + w - 2, 4):
                if rnd.random() < 0.34:
                    c.rect(xx, yy, xx + 1.6, yy + 2, rnd.choice((CI, (255, 220, 120), RO)))
        x += w + rnd.randint(0, 2)
    c.rect(0, 175, 160, 240, (14, 4, 34))
    for i in range(-10, 11):        # la carretera de rejilla
        d.line((80 * SS + i * 9 * SS, 176 * SS, 80 * SS + i * 34 * SS, 240 * SS), (220, 40, 200), SS)
    for k in range(7):
        y = 176 + 64 * (k / 6.5) ** 2; d.line((0, y * SS, 160 * SS, y * SS), (220, 40, 200), SS)
    c.pega(bloque(('moto_item',), colores={'moto_pintura': (40, 44, 60), 'moto_neon_luz': (60, 240, 255), 'moto_aro': (60, 240, 255)}, yaw=62, pitch=8, escala=16, centro=(8, 2, 8)), 80, 186, 104)
    c.neon_texto(80, 36, 'NEÓN', 'inclinada', 58, CI, 1.6, ancho=146); c.texto(80, 66, 'LA PELÍCULA', 'negra', 14, (255, 255, 255)); c.texto(80, 231, 'YA EN TU NERVIO ÓPTICO', 'negra', 10, (255, 236, 140), ancho=150)
    return c


def yogur():
    c = Cartel(*PIE, (150, 236, 214), (60, 178, 214)); c.rayos(80, 136, 10, (255, 255, 255), 0.25)
    f = [(cilindro((0, -0.18, 0), 0.5, 0.42, 1, 0.1), '#f4f8ff'), (menos(cilindro((0, -0.2, 0), 0.512, 0.2, 1, 0.01), cilindro((0, 0, 0), 0.49, 1)), '#ff5aa8'), (huevo((0, 0.28, 0), (0.46, 0.2, 0.46)), '#fff0f6'), (huevo((0.06, 0.46, 0.05), (0.26, 0.16, 0.26)), '#fff0f6'), (bola((0.08, 0.66, 0.08), 0.13), '#e81e50'),
         (tubo((0.1, 0.76, 0.08), (0.2, 0.9, 0.08), 0.022), '#3c9040')]
    # los nanobots que asoman
    for x, y, z, col in ((-0.34, 0.5, 0.3, '#38c8ff'), (0.42, 0.44, 0.24, '#ffc830'), (-0.66, -0.42, 0.42, '#8cdc50'), (0.7, -0.44, 0.36, '#a878ff')):
        f += [(caja((x, y, z), (0.15, 0.13, 0.13), 0.06), col), (bola((x - 0.06, y + 0.02, z + 0.12), 0.042), '!ffffff'), (bola((x + 0.06, y + 0.02, z + 0.12), 0.042), '!ffffff'), (bola((x - 0.055, y + 0.02, z + 0.155), 0.02), '#101418'), (bola((x + 0.065, y + 0.02, z + 0.155), 0.02), '#101418'),
              (tubo((x, y + 0.13, z), (x, y + 0.24, z), 0.016), '#506070'), (bola((x, y + 0.26, z), 0.032), '!ff4060'), (tubo((x - 0.17, y, z), (x - 0.24, y + 0.08, z), 0.028), '#506070'), (tubo((x + 0.17, y, z), (x + 0.24, y + 0.08, z), 0.028), '#506070')]
    c.pega(solido(f, yaw=6, pitch=14, zoom=0.92, centro=(0, 0.05, 0), lado=190), 80, 132, 166)
    c.texto(80, 26, 'NANOYOGUR', 'negra', 27, (255, 255, 255), borde=2, cb=(20, 100, 140), ancho=148); c.texto(80, 51, 'con bichitos buenos', 'letra', 16, (14, 80, 120))
    c.rect(12, 206, 148, 230, (255, 90, 168), 11); c.texto(80, 218, '¡TE ARREGLAN POR DENTRO!', 'negra', 11, (255, 255, 255), ancho=126)
    return c


# ====================================================================== tumbados (256 x 128)
LARGO = (256, 128)


def banco():
    c = Cartel(*LARGO, (6, 22, 60), (12, 60, 120)); c.brillo(62, 64, 90, (60, 170, 255), 0.6)
    d = ImageDraw.Draw(c.im)
    rnd = random.Random(2)
    pts = [(100 + i * 11, 122 - i * 1.7 + rnd.uniform(-4, 4)) for i in range(15)]     # la gráfica que sube
    d.polygon([((100) * SS, 128 * SS)] + [(a * SS, b * SS) for a, b in pts] + [(254 * SS, 128 * SS)], (14, 82, 120)); d.line([(a * SS, b * SS) for a, b in pts], (70, 255, 180), int(1.6 * SS))
    f = [(cilindro((0, 0, 0), 0.8, 0.09, 2, 0.05), 'oro'), (cilindro((0, 0, 0.06), 0.66, 0.06, 2, 0.02), '#d89a20')]
    for a, b in (((-0.22, -0.4, 0.14), (-0.22, 0.4, 0.14)), ((-0.2, 0, 0.14), (0.26, 0.4, 0.14)), ((-0.2, 0, 0.14), (0.28, -0.4, 0.14)), ((-0.4, -0.12, 0.14), (0.16, -0.12, 0.14))):
        f.append((tubo(a, b, 0.065), 'oro'))
    c.pega(solido(f, yaw=-22, pitch=8, zoom=1.08), 58, 62, 112)
    c.texto(182, 30, 'BANCO', 'fina', 23, (200, 226, 255)); c.texto(182, 54, 'KILOVATIO', 'negra', 25, (255, 255, 255), ancho=140); c.texto(182, 80, 'Tu energía, nuestro interés.', 'letra', 13, (255, 224, 130), ancho=140)
    return c


def fideos():
    c = Cartel(*LARGO, (120, 12, 20), (40, 2, 12)); c.brillo(70, 74, 90, (255, 140, 40), 0.75)
    f = [(menos(corte(bola((0, 0.06, 0), 0.74), lambda p: p[..., 1] - 0.06), bola((0, 0.1, 0), 0.66)), '#c01830'), (cilindro((0, -0.66, 0), 0.26, 0.07), '#8a1020'), (cilindro((0, 0.0, 0), 0.65, 0.04), '#e8a040'), (aro((0, 0.06, 0), 0.71, 0.035), 'oro')]
    r = random.Random(4)
    for i in range(16):     # los fideos
        a = r.uniform(0, 6.3); q = r.uniform(0.12, 0.42); x, z = q * math.cos(a), q * math.sin(a)
        f.append((aro((x * 0.7, 0.06 + r.uniform(0, 0.09), z * 0.7), r.uniform(0.16, 0.3), 0.034), '#ffdc7c'))
    f += [(huevo((0.3, 0.17, 0.26), (0.17, 0.07, 0.13)), '#fffaf0'), (bola((0.3, 0.2, 0.28), 0.075), '#ff9a20'), (caja((-0.32, 0.26, -0.1), (0.16, 0.2, 0.02), 0.01), '#1c4830'), (tubo((-0.1, 0.1, 0.1), (0.62, 0.86, -0.1), 0.03, 0.045), '#5a2a14'), (tubo((0.02, 0.1, 0.1), (0.76, 0.8, -0.1), 0.03, 0.045), '#5a2a14'),
          (cilindro((-0.12, 0.17, 0.36), 0.12, 0.03, 1), '#ffffff'), (cilindro((-0.12, 0.19, 0.36), 0.06, 0.025, 1), '#ff5aa0')]
    c.pega(solido(f, yaw=10, pitch=30, zoom=1.12, lado=170), 68, 76, 128)
    c.texto(182, 28, 'FIDEOS', 'fina', 24, (255, 226, 190)); c.texto(182, 55, 'DON OHMIO', 'negra', 25, (255, 214, 70), ancho=136); c.texto(182, 82, 'Ricos sin resistencia', 'letra', 15, (255, 240, 226), ancho=132); c.neon_texto(182, 107, 'Ω  Ω  Ω', 'dejavu', 15, RJ)
    return c


def argos():
    c = Cartel(*LARGO, (24, 4, 8), (4, 2, 6)); c.brillo(64, 64, 80, (255, 30, 40), 0.6)
    d = ImageDraw.Draw(c.im)
    for r in range(20, 260, 14):
        d.ellipse(((64 - r) * SS, (64 - r) * SS, (64 + r) * SS, (64 + r) * SS), outline=(60, 8, 14), width=SS)
    f = [(menos(bola((0, 0, 0), 0.78), caja((0, 0, 0.8), (1, 0.26, 0.5), 0.04)), 'oscuro'), (bola((0, 0, 0.02), 0.66), '#14060a'), (aro((0, 0, 0.56), 0.24, 0.05, 2), 'cromo'), (bola((0, 0, 0.5), 0.22), '!ff2030'), (bola((0, 0, 0.66), 0.09), '!ffd0c0')]
    for a in range(0, 360, 60):
        s, k = math.sin(math.radians(a)), math.cos(math.radians(a)); f.append((tubo((0.72 * s, 0.72 * k, 0), (0.96 * s, 0.96 * k, -0.05), 0.06, 0.03), 'cromo'))
    c.pega(solido(f, yaw=16, pitch=4, zoom=0.98, lado=170), 64, 64, 122)
    c.texto(186, 40, 'ARGOS', 'negra', 40, (255, 255, 255), ancho=126); c.texto(186, 68, 'SEGURIDAD', 'fina', 20, (255, 110, 110), ancho=126); c.texto(186, 98, 'Tranquilo. Te vemos.', 'letra', 15, (230, 200, 200), ancho=128)
    return c


def moto():
    c = Cartel(*LARGO, (30, 8, 60), (6, 4, 20)); c.brillo(96, 74, 110, (255, 60, 190), 0.55)
    d = ImageDraw.Draw(c.im)
    r = random.Random(6)
    for _ in range(46):     # la velocidad
        y, x, l = r.uniform(0, 128), r.uniform(-60, 220), r.uniform(20, 90); d.line((x * SS, y * SS, (x + l) * SS, y * SS), r.choice(((90, 20, 110), (20, 80, 120), (150, 30, 120))), r.choice((SS, 2 * SS)))
    c.pega(bloque(('moto_item',), colores={'moto_pintura': (230, 60, 180), 'moto_neon_luz': (60, 240, 255), 'moto_aro': (60, 240, 255)}, yaw=80, pitch=6, escala=16, centro=(8, 2, 8)), 92, 74, 168)
    c.neon_texto(204, 32, 'NEÓN', 'inclinada', 32, RO, 1.3, ancho=96); c.texto(206, 98, 'Siente', 'letra', 17, (255, 255, 255)); c.texto(206, 114, 'el calambre', 'letra', 17, CI, ancho=92)
    return c


def hotel():
    c = Cartel(*LARGO, (16, 24, 66), (40, 18, 70)); c.brillo(226, 28, 34, (255, 240, 200), 0.4)
    c.rect(4, 6, 118, 122, (24, 30, 52), 6)
    r = random.Random(11)
    for f in range(4):
        for k in range(4):
            x, y = 10 + k * 26.6, 12 + f * 27
            luz = r.choice(((255, 200, 110), (120, 220, 255), (255, 130, 210), (40, 46, 70), (255, 220, 160)))
            c.rect(x, y, x + 23, y + 22, (120, 134, 160), 8); c.rect(x + 2, y + 2, x + 21, y + 20, luz, 6.5)
            if sum(luz) > 200:
                c.rect(x + 4, y + 13.5, x + 19, y + 17.5, tuple(int(v * 0.45) for v in luz), 2); c.rect(x + 14, y + 10.5, x + 18.6, y + 14, tuple(int(v * 0.3) for v in luz), 2)
    m = Image.new('L', c.im.size); dm = ImageDraw.Draw(m)
    dm.ellipse((214 * SS, 14 * SS, 240 * SS, 40 * SS), 255); dm.ellipse((221 * SS, 9 * SS, 245 * SS, 33 * SS), 0)
    c.im.paste((255, 244, 206), (0, 0, *c.im.size), m)
    c.texto(164, 28, 'HOTEL', 'fina', 24, (210, 220, 255)); c.texto(187, 58, 'CÁPSULA', 'negra', 29, (255, 255, 255), ancho=126); c.texto(187, 84, 'Dormir de pie está pasado', 'letra', 11.5, (255, 190, 230), ancho=126); c.texto(187, 106, '2 ₭ LA NOCHE', 'dejavu', 14, (120, 240, 255), ancho=126)
    return c


def dinamo():
    c = Cartel(*LARGO, (10, 14, 24), (40, 50, 74)); c.brillo(128, 100, 130, (120, 170, 255), 0.35)
    d = ImageDraw.Draw(c.im)
    for i in range(-14, 15):
        d.line((128 * SS + i * 8 * SS, 92 * SS, 128 * SS + i * 26 * SS, 128 * SS), (50, 90, 130), SS)
    d.line((0, 92 * SS, 256 * SS, 92 * SS), (90, 170, 220), SS)
    c.pega(bloque(('coche_deportivo', 'coche_deportivo_pintado', 'coche_deportivo_neon', 'coche_deportivo_cristal'), colores={'moto_pintura': (230, 30, 50), 'moto_neon_luz': (60, 240, 255)}, yaw=52, pitch=12, centro=(8, 16, 8)), 126, 74, 158)
    c.texto(74, 20, 'DÍNAMO', 'inclinada', 27, (255, 255, 255), ancho=134); c.texto(196, 21, 'SPORT', 'inclinada', 21, (255, 60, 80)); c.texto(128, 120, '500.000 FE DE PURO MORRO', 'negra', 10, (150, 230, 255), ancho=200)
    return c


# ====================================================================== los hologramas (126 x 180): luz sobre negro
HOLO = (126, 180)


def fantasma(im, c, ancho, y, extra=None, k=1.15):
    """Un sólido convertido en luz: su color, más fuerte en los bordes, a rayas."""
    c2 = Cartel(*HOLO)
    q = im.resize((int(ancho * SS), int(im.height * ancho * SS / im.width)), Image.LANCZOS)
    a = np.asarray(q).astype(float)
    luz = a[..., :3].max(-1) / 255 * (a[..., 3] > 128)
    m = Image.fromarray(((a[..., 3] > 128) * 255).astype(np.uint8))
    dentro = np.asarray(m.filter(ImageFilter.GaussianBlur(1.6 * SS))).astype(float) / 255
    borde = np.clip(1 - dentro, 0, 1) * (a[..., 3] > 128) * 2
    col = np.array(c, float)
    rgb = a[..., :3] * (a[..., 3:4] > 128) * 0.62 + col * (0.18 * luz + 0.85 * borde)[..., None]
    capa = Image.new('RGB', c2.im.size)
    p = (int(HOLO[0] * SS / 2 - q.width / 2), int(y * SS - q.height / 2))
    capa.paste(Image.fromarray(rgb.clip(0, 255).astype(np.uint8)), p)
    c2.suma(capa.filter(ImageFilter.GaussianBlur(5 * SS)), 0.55); c2.suma(capa, k)
    if extra:
        extra(c2)
    return c2


def carpa():
    f, na, bl = [], '!ff6a1e', '!ffe6d2'
    pts = [(-0.10 + 0.34 * math.sin(t * 3.6), 0.86 - 1.42 * t, 0.10 * math.cos(t * 3)) for t in np.linspace(0, 1, 9)]
    rs = (0.15, 0.225, 0.26, 0.265, 0.24, 0.20, 0.155, 0.11, 0.075)
    f.append((fundir(0.16, *[bola(p, r) for p, r in zip(pts, rs)]), bl))
    for i in (1, 3, 4, 6):      # las manchas naranjas, por encima
        x, y, z = pts[i]; f.append((fundir(0.1, bola((x + 0.05, y + 0.04, z + 0.06), rs[i] * 0.93), bola((x - 0.05, y - 0.05, z + 0.07), rs[i] * 0.82)), na))
    x, y, z = pts[-1]
    for lado in (-1, 1):
        f.append((girada(huevo((0, -0.28, 0), (0.13, 0.36, 0.03)), 2, lado * 24), na)); f[-1] = (lambda g, a=x, b=y, c=z: (lambda p: g(p - ci.V(a, b, c))))(f[-1][0]), na
        x2, y2, z2 = pts[2]; g = girada(huevo((lado * 0.34, -0.06, 0), (0.24, 0.12, 0.025)), 2, lado * -34); f.append(((lambda g, a=x2, b=y2, c=z2: (lambda p: g(p - ci.V(a, b, c))))(g), bl))
        x0, y0, z0 = pts[0]; f += [(bola((x0 + lado * 0.1, y0 + 0.05, z0 + 0.1), 0.035), '#05070b'), (curva([(x0 + lado * 0.08, y0 + 0.12, z0), (x0 + lado * 0.17, y0 + 0.2, z0 + 0.03), (x0 + lado * 0.2, y0 + 0.27, z0)], 0.014), bl)]
    x, y, z = pts[4]; f.append((huevo((x - 0.02, y, z + 0.2), (0.03, 0.26, 0.12)), na))

    def agua(c):
        r = random.Random(1)
        for _ in range(34):
            c.brillo(r.uniform(4, 122), r.uniform(6, 176), r.uniform(1, 3.2), (90, 200, 255), 0.8)
    return fantasma(solido(f, yaw=14, pitch=8, zoom=0.92, centro=(-0.02, -0.02, 0), lado=220), (255, 120, 60), 172, 92, agua)


def bailarina():
    """Una bailarina de ballet en arabesco, con su tutú."""
    P, T, C = '!ff9ade', '!ff3cbe', '!8fe8ff'
    f = [(bola((0.02, 0.62, 0), 0.115), P), (bola((-0.05, 0.735, -0.03), 0.065), C), (tubo((0.02, 0.5, 0), (0.0, 0.42, 0), 0.04), P), (fundir(0.08, tubo((0.0, 0.38, 0), (0.0, 0.16, 0), 0.105, 0.08), tubo((-0.09, 0.38, 0), (0.09, 0.38, 0), 0.05)), T)]
    f += [(huevo((0.0, 0.04, 0), (0.44, 0.045, 0.44)), T), (huevo((0.0, 0.085, 0), (0.32, 0.04, 0.32)), C), (huevo((0, 0.06, 0), (0.12, 0.13, 0.11)), T)]
    f += [(curva([(0.03, 0.0, 0), (0.03, -0.42, 0.01), (0.02, -0.80, 0)], 0.068, 0.036), P), (tubo((0.02, -0.80, 0), (0.025, -0.93, 0.02), 0.036, 0.018), C), (curva([(-0.05, 0.0, 0), (-0.42, 0.08, -0.04), (-0.80, 0.26, -0.06)], 0.066, 0.034), P), (tubo((-0.80, 0.26, -0.06), (-0.94, 0.34, -0.07), 0.034, 0.016), C)]
    f += [(curva([(0.1, 0.38, 0), (0.30, 0.50, 0.05), (0.46, 0.68, 0.04), (0.56, 0.86, 0)], 0.036, 0.022), P), (curva([(-0.1, 0.38, 0), (-0.32, 0.42, 0.04), (-0.52, 0.54, 0.05)], 0.036, 0.022), P)]

    def cintas(c):
        def d(dr, col, g):
            for k in (0, 1):
                dr.line([((63 + (46 + 6 * k) * math.cos(t / 9 + k * 3.1)) * SS, (150 - t * 1.05 + 9 * math.sin(t / 9 + k * 3.1)) * SS) for t in range(0, 122)], col, int(g), joint='curve')
        c.neon(d, (120, 60, 255), 0.9, 0.8)
        for a in range(0, 360, 6):      # el suelo donde gira
            c.brillo(63 + 48 * math.cos(math.radians(a)), 168 + 6 * math.sin(math.radians(a)), 2.2, CI, 0.9)
    return fantasma(solido(f, yaw=10, pitch=6, zoom=0.94, centro=(-0.12, -0.03, 0), lado=220), RO, 166, 92, cintas)


def corazon():
    c = Cartel(*HOLO)
    w, h = c.im.size
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    x, y = (xx / SS - 63) / 46, -(yy / SS - 84) / 46
    v = (x * x + y * y - 1) ** 3 - x * x * y ** 3
    dentro = v < 0
    hondo = np.clip(-v, 0, 1) ** 0.35
    luz = np.clip(0.35 + 0.5 * y - 0.25 * x, 0, 1)
    a = (np.where(dentro, 0.30 + 0.55 * luz * hondo + 0.75 * (1 - hondo) ** 1.2, 0))[..., None] * np.array((255, 40, 84))
    # los circuitos
    im = Image.fromarray(a.clip(0, 255).astype(np.uint8)); d = ImageDraw.Draw(im)
    for pts in (((63, 60), (63, 132)), ((63, 76), (44, 76), (34, 66)), ((63, 76), (82, 76), (92, 66)), ((63, 94), (50, 94), (42, 102)), ((63, 94), (76, 94), (84, 102)), ((63, 112), (56, 118)), ((63, 112), (70, 118))):
        d.line([(p[0] * SS, p[1] * SS) for p in pts], (255, 190, 200), int(1.5 * SS)); q = pts[-1]; d.ellipse(((q[0] - 2.6) * SS, (q[1] - 2.6) * SS, (q[0] + 2.6) * SS, (q[1] + 2.6) * SS), (255, 220, 224))
    c.suma(im.filter(ImageFilter.GaussianBlur(7 * SS)), 0.8); c.suma(im, 1.1)

    def pulso(dr, col, g):
        dr.line([(p[0] * SS, p[1] * SS) for p in ((2, 156), (34, 156), (40, 150), (46, 160), (54, 132), (62, 174), (69, 152), (76, 156), (124, 156))], col, int(g), joint='curve')
    c.neon(pulso, CI, 1.5)
    return c


MAPA = ("..........................................................",
        "......xxxxx..xxxx..............x...xxxxxxxxx.............",
        ".xxxxxxxxxxx..xxx.........xx.xxxxxxxxxxxxxxxxxxxxxxxxx...",
        "..xxxxxxxxxxx..x........xxxxxxxxxxxxxxxxxxxxxxxxxxxx.....",
        "......xxxxxxxxx........x.xxxxxxxxxxxxxxxxxxxxxxxxx.......",
        ".......xxxxxxx..........xxxx.xx.xxxxxxxxxxxxxxxx.x.......",
        ".......xxxxxx...........xx..xxxxxxxxxxxxxxxxxx.x.........",
        "........xxxx............xxxxxxxxxx.xxxxxxxxxx............",
        "..........xx...x.......xxxxxxxxxxx..xxx.xxx..x...........",
        "............xx..........xxxxxxxxxx...x..xx..x............",
        ".............xxxxx.......xxxxxxxxx......x..x.............",
        ".............xxxxxxx.........xxxxx.......xx.xx.x.........",
        ".............xxxxxxxx........xxxx...........x..xx........",
        "..............xxxxxxx........xxxx.x...........xxxx.......",
        "..............xxxxxx.........xxx..x..........xxxxxx......",
        "...............xxxx...........xx.............xxxxxx......",
        "...............xxx............x................xxx....x..",
        "...............xx.....................................x..",
        "...............x.........................................",
        "..........................................................",
        "....xxxxx..xxxxx..xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx.....",
        "..xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx.")


def tierra():
    c = Cartel(*HOLO)
    w, h = c.im.size
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    x, y = (xx / SS - 63) / 50, -(yy / SS - 88) / 50
    r2 = x * x + y * y
    z = np.sqrt(np.clip(1 - r2, 0, 1))
    inc = math.radians(20)
    y2, z2 = y * math.cos(inc) + z * math.sin(inc) * 0.6, z * math.cos(inc) - y * math.sin(inc) * 0.6
    lat, lon = np.arcsin(np.clip(y2, -1, 1)), np.arctan2(x, z2) + 0.12
    fi = np.clip(((90 - np.degrees(lat)) / 180 * len(MAPA)), 0, len(MAPA) - 1)
    co = ((np.degrees(lon) + 180) % 360) / 360 * 57
    m = np.array([[ch == 'x' for ch in f.ljust(58, '.')[:58]] for f in MAPA], float)
    i0, j0 = np.clip(fi - 0.5, 0, 20.99), np.clip(co - 0.5, 0, 56.99)
    a, b = i0.astype(int), j0.astype(int); u, v = i0 - a, j0 - b
    tierra_ = (m[a, b] * (1 - u) * (1 - v) + m[a + 1, b] * u * (1 - v) + m[a, b + 1] * (1 - u) * v + m[a + 1, b + 1] * u * v) > 0.5
    d = r2 < 1
    borde = np.clip(r2, 0, 1) ** 3
    meridiano = ((np.degrees(lat) % 15 < 1.1) | (np.degrees(lon) % 15 < 1.1 / np.maximum(np.cos(lat), 0.2))) * 0.35
    rgb = np.zeros((h, w, 3))
    rgb += (d * (0.16 + 0.55 * borde + meridiano))[..., None] * np.array((40, 150, 255))
    rgb += (d & tierra_)[..., None] * (0.45 + 0.4 * z)[..., None] * np.array((60, 255, 170))
    im = Image.fromarray(rgb.clip(0, 255).astype(np.uint8))
    c.suma(im.filter(ImageFilter.GaussianBlur(6 * SS)), 0.7); c.suma(im)

    def orbita(dr, col, g):
        p = [((63 + 60 * math.cos(t / 40) * 0.98 - 9 * math.sin(t / 40)) * SS, (88 + 16 * math.sin(t / 40) - 20 * math.cos(t / 40)) * SS, t / 40) for t in range(0, 253)]
        for q, k in zip(p, p[1:]):
            if math.sin(q[2]) > -0.05 or abs(math.cos(q[2])) > 0.84:
                dr.line((q[0], q[1], k[0], k[1]), col, int(g))
    c.neon(orbita, RO, 1.1); c.brillo(111, 82, 9, (255, 255, 255), 1.2)
    return c


# ====================================================================== los rótulos de los locales (192 x 48)
ROTULO = (192, 48)


def L(*p):
    """Una línea quebrada, para los dibujitos de neón: puntos en una caja de 32 x 32."""
    return lambda d, c, g, x, y: d.line([((x + a) * SS, (y + b) * SS) for a, b in p], c, int(g), joint='curve')


def O(cx, cy, rx, ry, a0=0, a1=360):
    return lambda d, c, g, x, y: d.arc(((x + cx - rx) * SS, (y + cy - ry) * SS, (x + cx + rx) * SS, (y + cy + ry) * SS), a0, a1, c, int(g))


ICONOS = {
    'cuenco': (O(16, 14, 12, 13, 0, 180), L((3, 14), (29, 14)), L((11, 28), (21, 28)), L((13, 13), (22, 2)), L((17, 13), (27, 3)), O(9, 7, 2.5, 3, 90, 270), O(9, 2, 2.5, 3, 270, 90)),
    'pistola': (L((3, 9), (28, 9), (28, 15), (15, 15), (12, 27), (6, 27), (8, 15), (3, 15), (3, 9)), L((15, 15), (17, 20), (21, 20), (21, 15)), L((8, 12), (22, 12))),
    'chip': (L((8, 8), (24, 8), (24, 24), (8, 24), (8, 8)), O(16, 16, 4, 4), *[L((k, 8), (k, 3)) for k in (12, 16, 20)], *[L((k, 24), (k, 29)) for k in (12, 16, 20)], *[L((8, k), (3, k)) for k in (12, 16, 20)], *[L((24, k), (29, k)) for k in (12, 16, 20)]),
    'nota': (O(9, 25, 5, 4), O(23, 22, 5, 4), L((14, 25), (14, 6), (28, 3), (28, 22)), L((14, 11), (28, 8))),
    'cruz': (L((12, 4), (20, 4), (20, 12), (28, 12), (28, 20), (20, 20), (20, 28), (12, 28), (12, 20), (4, 20), (4, 12), (12, 12), (12, 4)),),
    'bolsa': (L((6, 11), (26, 11), (28, 29), (4, 29), (6, 11)), O(16, 11, 6, 8, 180, 360), L((12, 18), (20, 18))),
    'coche': (L((2, 20), (4, 14), (9, 13), (13, 7), (21, 7), (25, 13), (30, 15), (30, 20), (2, 20)), O(9, 24, 4, 2.4), O(23, 24, 4, 2.4), L((11, 13), (24, 13))),
    'jarra': (L((6, 9), (21, 9), (21, 28), (6, 28), (6, 9)), O(21, 18, 6, 6, 270, 90), L((11, 14), (11, 24)), L((16, 14), (16, 24)), O(9, 7, 4, 4, 180, 360), O(16, 6, 4, 4, 180, 360)),
    'moneda': (O(16, 16, 13, 13), L((12, 8), (12, 24)), L((21, 8), (12, 16), (21, 24)), L((8, 19), (18, 19))),
    'fantasma': (L((5, 28), (5, 14)), O(16, 14, 11, 11, 180, 360), L((27, 14), (27, 28), (23, 24), (19.5, 28), (16, 24), (12.5, 28), (9, 24), (5, 28)), O(12, 14, 2, 3), O(20, 14, 2, 3)),
    'cesta': (L((3, 13), (29, 13), (25, 28), (7, 28), (3, 13)), L((9, 13), (15, 4)), L((23, 13), (17, 4)), L((12, 17), (13, 24)), L((20, 17), (19, 24)), L((16, 17), (16, 24))),
    'p': (L((4, 4), (28, 4), (28, 28), (4, 28), (4, 4)), L((12, 24), (12, 9)), O(15, 13, 6, 4.6, 270, 90), L((12, 8.6), (16, 8.6)), L((12, 17.4), (16, 17.4))),
}


def rotulo(texto, icono, c1, c2, letra='media', fondo=(10, 10, 20)):
    c = Cartel(*ROTULO, tuple(int(v * 1.5) for v in fondo), fondo)
    d = ImageDraw.Draw(c.im)
    for x in range(0, 192, 24):
        d.line((x * SS, 0, x * SS, 48 * SS), tuple(int(v * 0.5) for v in fondo), SS)
    c.neon(lambda dr, col, g: dr.rounded_rectangle((3.4 * SS, 3.4 * SS, 188.6 * SS, 44.6 * SS), 7 * SS, outline=col, width=int(g)), c2, 1.7, 0.55)
    c.neon(lambda dr, col, g: [f(dr, col, g, 11, 8) for f in ICONOS[icono]], c2, 1.9, 0.8)
    c.neon_texto(117, 24.5, texto, letra, 31, c1, 1.5, ancho=130)
    return c


ROTULOS = (('Fideos', 'cuenco', AM, RJ), ('Armería', 'pistola', RJ, NA), ('Electrónica', 'chip', CI, MO), ('CLUB NEÓN', 'nota', RO, CI), ('Clínica', 'cruz', VE, BL), ('Tienda 24 h', 'bolsa', BL, VE), ('Concesionario', 'coche', CI, RO), ('Bar Óxido', 'jarra', NA, AM),
           ('Empeños', 'moneda', AM, VE), ('Recreativos', 'fantasma', MO, AM), ('TAXI', 'coche', AM, BL), ('Mercado', 'cesta', VE, NA), ('Aparcamiento', 'p', BL, CI))
TODOS = [cola, mano, taxi, perfume, pelicula, yogur, banco, fideos, argos, moto, hotel, dinamo, carpa, bailarina, corazon, tierra] + [lambda r=r: rotulo(*r) for r in ROTULOS]


# ====================================================================== el horizonte
def horizonte(nombre, w, h, semilla, alto, luz, borroso):
    """Una fila de rascacielos que se repite por los lados: negros, con sus ventanas, y transparente por encima."""
    r = random.Random(semilla)
    a = np.zeros((h, w, 4))
    x = 0
    while x < w:
        an = r.randint(*((14, 34) if not borroso else (20, 44))); an = min(an, w - x) if w - x > an + 8 else w - x
        al = int(h * r.uniform(*alto) * (1 if r.random() < 0.8 else 1.28)); al = min(al, h - 12)
        y0 = h - al
        base = np.array(r.choice(((16, 10, 32), (22, 12, 40), (14, 14, 36), (26, 10, 38))), float) * (1.0 if not borroso else 1.7)
        yy = np.arange(y0, h)[:, None, None]
        t = (yy - y0) / max(1, al)
        cuerpo = base * (1 - t) + np.array((44, 18, 62)) * t      # abajo, la bruma
        a[y0:h, x:x + an, :3] = cuerpo; a[y0:h, x:x + an, 3] = 255
        a[y0:h, x, :3] *= 1.5
        tipo = r.random()
        if tipo < 0.3:       # la aguja con su luz roja
            m = x + an // 2; q = r.randint(6, 11); a[max(0, y0 - q):y0, m, :] = (*base, 255); a[max(0, y0 - q), m, :] = (255, 60, 70, 255)
        elif tipo < 0.5:      # remate escalonado
            q = an // 4; a[max(0, y0 - 5):y0, x + q:x + an - q, :3] = base; a[max(0, y0 - 5):y0, x + q:x + an - q, 3] = 255
        c = r.choice(((255, 214, 140), (150, 220, 255), (255, 214, 140), (255, 150, 220)))
        paso = r.choice((3, 4)); prob = r.uniform(0.14, 0.46)
        for y in range(y0 + 3, h - 2, 3):
            fila = r.random() < 0.06
            for xx in range(x + 2, x + an - 1, paso):
                if fila or r.random() < prob * (1 - 0.6 * (y - y0) / al):
                    k = r.uniform(0.35, 1) * luz
                    a[y, xx:xx + (paso - 1 if fila else 1), :3] = np.array(c) * k
        if r.random() < 0.34 and an > 16:       # un cartel o una franja de neón
            c = np.array(r.choice((CI, RO, AM, MO, RJ))) * luz
            if r.random() < 0.5:
                y1 = y0 + r.randint(6, max(7, al // 3)); a[y1:y1 + 16, x + 4:x + 11, :3] = c * 0.55; a[y1 + 2:y1 + 14:3, x + 5:x + 10, :3] = c
            else:
                a[y0 + 1:h - 8, x + an - 2, :3] = c * 0.85
        x += an
    im = Image.fromarray(a.clip(0, 255).astype(np.uint8), 'RGBA')
    if borroso:
        # da la vuelta: se desenfoca con los bordes repetidos
        g = Image.new('RGBA', (w * 3, h)); [g.paste(im, (i * w, 0)) for i in range(3)]
        im = g.filter(ImageFilter.GaussianBlur(0.7)).crop((w, 0, 2 * w, h))
    im.save(f'{px.OUT}/textures/luz/{nombre}.png')
    return im


def build(solo=None):
    r = {}
    for i, f in enumerate(TODOS):
        if solo is None or i in solo:
            r[i] = f().acaba(0.10 if i < 12 else 0.0 if i < 16 else 0.06)
            r[i].save(f'{OUT}/{i}.png')
    if solo is None or 99 in solo:
        r['h'] = horizonte('horizonte', 768, 96, 21, (0.34, 0.72), 1.0, False); r['l'] = horizonte('horizonte_lejos', 768, 96, 7, (0.45, 0.84), 0.62, True)
    return r


if __name__ == '__main__':
    a = sys.argv[1:]
    solo = [int(v) for v in a if v.isdigit()] or None
    r = build(solo)
    if 'ver' in a:
        x = y = fila = 0
        w = Image.new('RGB', (1680, 1600), (40, 44, 52))
        for n, im in r.items():
            q = im if isinstance(n, int) else im.crop((0, 0, 768, 96)); k = 1.5 if isinstance(n, int) else 1
            q = q.resize((int(q.width * k), int(q.height * k)), Image.LANCZOS)
            if x + q.width > 1680:
                x, y, fila = 0, y + fila + 6, 0
            w.paste(q, (x, y), q); x += q.width + 6; fila = max(fila, q.height)
        w.crop((0, 0, 1680, min(1600, y + fila + 6))).save(a[a.index('ver') + 1])
    print('hecho')

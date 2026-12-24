"""La Tierra vista desde la estación: el suelo, las nubes y las luces de las ciudades, y la Luna.

Cada textura es la franja del mapa entre 67,5 grados sur y 67,5 norte (la estación no pasa de ahí), así cunde más.
Uso: python3 herramientas/texturas/orbita.py          (escribe las texturas)
     python3 herramientas/texturas/orbita.py ver X    (además, X_*.png con cómo se ve desde la estación)
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OUT = os.path.join(RAIZ, 'espacio/src/main/resources/assets/voltaje_espacio/textures/luz')
W, H, LAT = 2560, 960, 67.5
az = np.random.default_rng(1961)

# las costas, a mano alzada: longitud, latitud
TIERRAS = {
    'eurasia': [(-9, 43.5), (-1.8, 43.4), (-1.2, 46), (-4.7, 48.4), (-1.5, 48.7), (2, 51), (4.5, 52.5), (8, 54), (8.2, 57), (10.6, 57.6), (10.2, 55), (12, 54.2), (19, 54.4),
                (21, 57), (24, 59.2), (30, 60), (23, 60), (21.5, 63), (25, 65.6), (22, 65.8), (17.3, 61), (18.5, 60), (16.5, 57), (14.2, 55.4), (12.5, 56.2), (10.8, 59.2), (7, 58),
                (5, 60), (6, 63), (12, 66.5), (18, 70), (40, 71), (180, 71), (180, 66), (178, 63), (164, 60), (163, 57), (157, 51), (155.6, 57), (163, 61.5), (155, 59.3), (142, 59),
                (136, 54.6), (141, 52), (140, 47), (131, 43), (127.6, 40), (129.4, 36), (126.5, 34.4), (126.4, 37.5), (124.5, 40), (121.5, 39), (118, 39.2), (122.4, 37.2),
                (119.5, 35), (121.8, 31), (120, 26.5), (114, 22.4), (108.5, 21.6), (106, 19), (109, 13), (106.6, 10), (104.8, 9), (102.5, 12.3), (100.5, 13.4), (99.6, 10),
                (103.4, 4), (104, 1.4), (101, 3), (98.4, 8), (98, 15), (94.4, 16), (92, 21.5), (88, 21.8), (82, 16.5), (80, 13), (79.6, 10), (77.5, 8.1), (74, 14.5), (72.7, 20),
                (70, 21), (69, 22.5), (66.5, 25.2), (57.5, 25.6), (56, 27), (51, 28.5), (48.3, 30), (51, 25.5), (54.5, 24.2), (56.3, 26.2), (59.6, 22.5), (55, 17.5), (45, 12.8),
                (43, 14), (39.2, 21), (35, 28), (34.6, 31.4), (36, 36.6), (30.5, 36.4), (27.4, 37), (26.2, 39.6), (29, 41), (35, 42), (41.4, 41.6), (37, 45), (39.5, 47.2),
                (34.6, 45), (33, 46), (30.5, 46), (28, 43), (28.5, 41.2), (24, 40.8), (24, 38), (22.8, 36.6), (19.4, 41), (13.4, 45.6), (12.4, 44), (18.4, 40), (16, 38), (15.6, 40),
                (10.4, 43), (8.8, 44.4), (3.2, 43.2), (3, 41.8), (0, 39.6), (-0.6, 37.7), (-2.2, 36.7), (-5.6, 36.1), (-8.9, 37), (-9.4, 38.8)],
    'africa': [(-5.9, 35.8), (10, 37.2), (10.6, 34.4), (15, 32.4), (20, 31), (23, 32.6), (32, 31.2), (34.2, 27.6), (37.2, 20.6), (39.4, 15.4), (43.2, 11.6), (51.2, 11.8),
               (47, 4), (41, -2), (39, -6), (40.6, -14.6), (35, -20), (35.4, -24), (32.6, -27.6), (27, -33.6), (18.6, -34.3), (15, -27), (11.8, -17), (13.6, -10), (9, -1), (9.6, 4),
               (4.4, 6.3), (-7.6, 4.4), (-13, 8.6), (-17.2, 14.6), (-16.4, 20), (-13, 27.6), (-9.8, 30)],
    'norteamerica': [(-168, 66), (-160, 71), (-125, 71), (-95, 72), (-82, 68), (-88, 64), (-94, 60), (-92, 57), (-82, 55), (-80, 51.4), (-78.6, 57), (-77.5, 62), (-70, 61),
                     (-64.6, 60.2), (-56, 52), (-66, 50), (-65, 47.6), (-60.4, 46), (-66, 43.6), (-70.6, 43), (-70, 41.6), (-74, 40.4), (-76, 37), (-75.6, 35.2), (-81.2, 31),
                     (-80.2, 25.4), (-82.6, 28), (-84.2, 30), (-90, 29.4), (-97, 27.6), (-97.6, 22), (-94.6, 18.2), (-90.6, 21), (-87, 21.4), (-88.6, 16), (-83.4, 15), (-83.6, 11),
                     (-79.6, 9.4), (-77.6, 8), (-81, 7.4), (-85.6, 10), (-91.6, 14), (-96, 15.8), (-105.4, 20), (-109.4, 25.6), (-113, 31), (-114.7, 31.4), (-109.6, 23.2),
                     (-115, 29), (-117.4, 33), (-122.6, 37.4), (-124.2, 43), (-124, 48.4), (-131, 55), (-140, 59.8), (-150, 60), (-162, 55), (-158, 58.6), (-164, 60.5), (-165.6, 64.4)],
    'sudamerica': [(-77.4, 8), (-71.6, 12), (-62, 10.6), (-52, 5), (-50, 0), (-44, -2.6), (-35.2, -6), (-39, -13), (-40.4, -21), (-48.4, -26), (-53.6, -34), (-57.4, -36),
                   (-57.6, -38.2), (-62.2, -39), (-65, -42), (-67.6, -46), (-69, -51), (-68.4, -54.6), (-74, -51), (-73.6, -41), (-71.6, -30), (-70.2, -18.4), (-76.4, -13.6),
                   (-81.2, -5), (-80, 0), (-77.4, 4)],
    'australia': [(114, -22), (122, -18), (129.6, -14.8), (131, -12), (136.6, -12.2), (135.6, -15), (139.4, -17.4), (142.4, -10.9), (146, -19), (153, -25), (152, -32.6),
                  (150, -37.4), (144, -38.4), (139.6, -36.4), (137.6, -33), (131, -31.6), (124, -33), (118, -35), (115, -34), (115.6, -30)],
    'groenlandia': [(-44, 60), (-22, 70), (-18, 76), (-60, 76), (-54, 70), (-52, 64)], 'antartida': [(-180, -66), (-60, -66), (-57, -63.4), (-62, -66), (0, -69), (50, -66), (180, -66), (180, -80), (-180, -80)],
    'gran bretana': [(-5.4, 50.1), (1.2, 51.2), (1.6, 52.8), (-1.6, 55.4), (-2, 57.6), (-5, 58.5), (-5.6, 56), (-3, 54.4), (-4.6, 52.6), (-3, 51.4)], 'irlanda': [(-10, 52), (-6.4, 52.2), (-5.8, 54.6), (-8.4, 55.2)],
    'islandia': [(-24, 65.6), (-22, 64), (-18.4, 63.5), (-13.8, 65), (-16, 66.4)], 'madagascar': [(49.2, -12), (50.2, -16), (47, -25), (44, -24), (44.4, -17)],
    'sumatra': [(95.4, 5.4), (104, -2), (105.8, -5.8), (102, -4)], 'java': [(105.4, -6.6), (114.4, -7.8), (114.4, -8.7), (106, -7.6)], 'borneo': [(109, 1.6), (115.6, 5), (118.6, 1), (116, -4), (110.4, -2.8)],
    'celebes': [(119, -5), (120, 0.4), (125, 1.4), (121, -1), (122.6, -4.6)], 'nueva guinea': [(131, -0.8), (141, -2.6), (147.6, -6), (150.6, -10.4), (143, -9), (138, -8.2), (133, -4)],
    'filipinas': [(120.4, 18.4), (122.2, 18.2), (121.6, 14), (126.2, 8), (124, 6.6), (122, 10), (120, 14.6)], 'japon': [(130, 32), (131.6, 34), (136, 35.6), (139.6, 38.4), (141, 41.4), (141.8, 39.6), (140.8, 35.8), (135.6, 33.6)],
    'hokkaido': [(140, 42), (141.6, 45.4), (145.4, 43.4)], 'sajalin': [(142, 46), (142.2, 54), (143.6, 50)], 'taiwan': [(120.2, 23), (121.6, 25.2), (121, 22)], 'ceilan': [(79.9, 7), (80.2, 9.6), (81.8, 7)],
    'nueva zelanda n': [(172.8, -34.5), (178.4, -37.8), (175.4, -41.5), (174, -39)], 'nueva zelanda s': [(172.6, -40.6), (174.2, -41.8), (169, -46.6), (166.6, -45.8)], 'tasmania': [(144.8, -40.8), (148.2, -40.9), (146.8, -43.5)],
    'cuba': [(-84.8, 21.9), (-80, 23), (-74.2, 20.2), (-78, 20.6)], 'espanola': [(-74.4, 18.4), (-73, 19.9), (-68.6, 18.6), (-71, 17.8)], 'terranova': [(-59.2, 47.8), (-55.6, 51.5), (-53, 47)],
    'baffin': [(-80, 73), (-62, 67), (-65, 62.6), (-73, 65)], 'victoria': [(-117, 71), (-105, 72), (-102, 69), (-116, 69)],
    'sicilia': [(12.5, 38), (15.5, 38.2), (15.1, 36.7)], 'cerdena': [(8.2, 41), (9.7, 41), (9.5, 39.1), (8.5, 39)], 'corcega': [(8.6, 42.6), (9.5, 42.8), (9.2, 41.5)], 'creta': [(23.6, 35.5), (26.2, 35.2), (25, 34.9)],
    'chipre': [(32.4, 35), (34.4, 35.6), (33.2, 34.6)], 'mallorca': [(2.4, 39.7), (3.4, 39.8), (3, 39.3)], 'canarias': [(-16.8, 28.3), (-16.2, 28.5), (-16.5, 28)], 'gran canaria': [(-15.8, 28.1), (-15.4, 28.1), (-15.6, 27.7)],
    'fuerteventura': [(-14.4, 28.1), (-13.8, 28.8), (-14, 28.1)], 'hawai': [(-156, 20), (-155, 19.6), (-155.7, 19)],
}
LAGOS = [[(47, 45), (51.6, 47), (53, 45), (51, 41), (54, 37.6), (50, 37.4), (49, 41)], [(28, 41.6), (34, 44), (40, 43.4), (41, 41.8), (35, 42)], [(-92, 47), (-85, 48.6), (-84.6, 46.6)], [(-87.6, 42), (-85.4, 45.8), (-86.4, 42)],
         [(-83.6, 43.8), (-80, 45.6), (-82, 43)], [(-82.6, 41.7), (-79, 42.7), (-81, 41.5)], [(-79.6, 43.4), (-76.4, 44), (-78, 43.3)], [(32, 0), (34, 0), (33, -2.4)], [(104, 51.6), (109.6, 55.4), (106, 52)], [(58.6, 45), (61, 46), (59.6, 44)]]
# cordilleras: por dónde van, lo anchas y lo altas que son
SIERRAS = [([(72, 37), (78, 33), (84, 29), (92, 28.5), (97, 29)], 3.4, 1.0), ([(80, 35), (88, 34), (96, 34)], 5.5, .75), ([(70, 40), (80, 42), (88, 43)], 2.2, .7), ([(-72, 8), (-77, 0), (-78, -8), (-70, -17), (-69, -28), (-71, -38), (-73, -48)], 2.0, .95),
           ([(-150, 62), (-135, 60), (-122, 52), (-114, 45), (-107, 38), (-105, 32)], 2.8, .75), ([(-121, 47), (-120, 38)], 1.2, .6), ([(-1, 42.7), (2, 42.5)], .6, .7), ([(6, 45), (10, 46.6), (14, 47)], 1.0, .95), ([(42, 43), (47, 41.6)], 1, .9),
           ([(48, 34), (56, 29)], 2, .5), ([(-8, 31), (0, 33.6), (8, 35.6)], 1, .5), ([(37, 11), (39, 8)], 2.4, .5), ([(8, 61), (15, 66)], 1.6, .6), ([(59, 52), (60, 64)], 1.2, .4), ([(20, 48), (25, 46)], 1, .4), ([(147, -36.5), (148, -30)], .9, .3),
           ([(137, -4), (145, -6.5)], 1, .7), ([(168, -45), (172, -42.6)], .8, .8), ([(-103, 26), (-100, 19)], 1.8, .4), ([(-3.4, 37.1), (-2.6, 37.2)], .4, .5), ([(-6, 43), (-4, 43.1)], .4, .4)]
# las ciudades: longitud, latitud, tamaño
CIUDADES = [(-3.7, 40.4, 6), (2.2, 41.4, 5), (-0.4, 39.5, 3), (-6, 37.4, 3), (-2.9, 43.3, 3), (-1, 41.6, 2), (-8.4, 43.3, 2), (-4.4, 36.7, 2), (-9.1, 38.7, 4), (-8.6, 41.2, 3), (2.3, 48.9, 7), (4.8, 45.8, 3), (5.4, 43.3, 3), (-0.6, 44.8, 2),
            (-0.1, 51.5, 7), (-2.2, 53.5, 4), (-4.2, 55.9, 2), (-6.3, 53.3, 3), (4.5, 52, 6), (4.4, 50.9, 4), (7, 51.4, 6), (13.4, 52.5, 5), (10, 53.5, 3), (11.6, 48.1, 4), (8.6, 50.1, 4), (16.4, 48.2, 3), (9.2, 45.5, 5), (12.5, 41.9, 4),
            (14.2, 40.8, 4), (21, 52.2, 4), (19, 47.5, 3), (26.1, 44.4, 3), (23.7, 38, 4), (29, 41, 7), (32.9, 39.9, 4), (30.5, 50.4, 4), (37.6, 55.8, 7), (30.3, 59.9, 5), (18, 59.3, 3), (24.9, 60.2, 3), (10.7, 59.9, 2), (12.6, 55.7, 3), (49, 55.8, 2),
            (60.6, 56.8, 2), (82.9, 55, 2), (31.2, 30, 8), (31, 31, 5), (32.6, 26, 3), (32.9, 24.1, 2), (36.8, -1.3, 3), (3.4, 6.5, 5), (-7.6, 33.6, 4), (3, 36.7, 3), (10.2, 36.8, 3), (28, -26.2, 6), (18.4, -33.9, 3), (31, -29.9, 3), (13.2, -8.8, 2), (15.3, -4.3, 3),
            (38.7, 9, 2), (34.8, 32.1, 5), (46.7, 24.7, 4), (39.2, 21.5, 3), (55.3, 25.2, 5), (51.5, 25.3, 3), (48, 29.4, 3), (44.4, 33.3, 4), (51.4, 35.7, 5), (67, 24.9, 5), (74.3, 31.5, 6), (77.2, 28.6, 8), (72.9, 19, 7), (88.4, 22.6, 6), (80.3, 13.1, 5),
            (77.6, 13, 4), (78.5, 17.4, 4), (90.4, 23.8, 5), (79.9, 6.9, 2), (96, 16.8, 2), (100.5, 13.8, 6), (106.7, 10.8, 5), (105.8, 21, 4), (103.8, 1.4, 5), (101.7, 3.1, 4), (106.8, -6.2, 7), (112.7, -7.3, 4), (121, 14.6, 6), (114.1, 22.5, 8), (113.3, 23.1, 7),
            (121.5, 25, 5), (121.5, 31.2, 8), (118.8, 32, 5), (116.4, 39.9, 8), (117.2, 39.1, 6), (123.4, 41.8, 4), (104, 30.6, 5), (106.5, 29.5, 4), (114.3, 30.6, 5), (108.9, 34.3, 4), (127, 37.5, 8), (129, 35.2, 5), (139.7, 35.7, 9), (135.5, 34.7, 7),
            (136.9, 35.2, 5), (130.4, 33.6, 4), (141.3, 43, 3), (151.2, -33.9, 5), (145, -37.8, 5), (153, -27.5, 3), (115.9, -32, 3), (138.6, -34.9, 2), (174.8, -36.9, 3), (-74, 40.7, 9), (-71.1, 42.4, 5), (-75.2, 40, 6), (-77, 38.9, 6), (-84.4, 33.7, 5),
            (-80.2, 25.8, 6), (-82.4, 28, 4), (-90.1, 30, 3), (-95.4, 29.8, 6), (-96.8, 32.8, 6), (-98.5, 29.4, 3), (-87.6, 41.9, 7), (-83, 42.3, 5), (-81.7, 41.5, 4), (-79.4, 43.7, 6), (-73.6, 45.5, 5), (-93.3, 45, 4), (-90.2, 38.6, 4), (-94.6, 39.1, 3), (-105, 39.7, 4),
            (-112, 33.4, 5), (-111.9, 40.8, 3), (-115.1, 36.2, 4), (-118.2, 34, 9), (-117.2, 32.7, 5), (-122.4, 37.8, 7), (-121.5, 38.6, 3), (-122.7, 45.5, 3), (-122.3, 47.6, 5), (-123.1, 49.3, 4), (-114, 51, 3), (-113.5, 53.5, 3), (-99.1, 19.4, 8), (-103.3, 20.7, 4),
            (-100.3, 25.7, 4), (-90.5, 14.6, 2), (-82.4, 23.1, 3), (-69.9, 18.5, 3), (-66.1, 18.4, 3), (-74.1, 4.7, 5), (-75.6, 6.2, 4), (-66.9, 10.5, 4), (-78.5, -0.2, 3), (-79.9, -2.2, 3), (-77, -12, 5), (-68.1, -16.5, 2), (-70.7, -33.5, 5), (-58.4, -34.6, 7), (-56.2, -34.9, 3),
            (-64.2, -31.4, 3), (-46.6, -23.6, 8), (-43.2, -22.9, 7), (-43.9, -19.9, 4), (-47.9, -15.8, 4), (-38.5, -13, 3), (-34.9, -8, 3), (-38.5, -3.7, 3), (-51.2, -30, 3), (-60, -3.1, 2), (-15.5, 28.1, 2), (-16.3, 28.4, 2), (2.7, 39.6, 2)]


def malla(w=W, h=H):
    lon = (np.arange(w) + .5) / w * 360 - 180
    lat = LAT - (np.arange(h) + .5) / h * 2 * LAT
    return np.meshgrid(lon, lat)


def ruido(w, h, base, octavas, semilla, persiste=.5, estira=1):
    """Ruido que da la vuelta de un lado al otro del mapa."""
    r, a, total, s = np.random.default_rng(semilla), 1.0, 0, np.zeros((h, w), np.float32)
    for o in range(octavas):
        nx, ny = max(2, int(base * 2 ** o / estira)), max(2, int(base * 2 ** o * h / w))
        g = r.random((ny + 1, nx), np.float32)
        g = np.concatenate([g, g[:, :1]], 1)
        s += a * np.asarray(Image.fromarray(g).resize((w, h), Image.BICUBIC, box=(0, 0, nx, ny)))
        total += a
        a *= persiste
    return s / total


def px(lon, lat, w=W, h=H):
    return ((lon + 180) / 360 * w, (LAT - lat) / (2 * LAT) * h)


def suave(a, x, y):
    t = np.clip((x - a) / (y - a), 0, 1)
    return t * t * (3 - 2 * t)


def deforma(im, fuerza, semilla):
    """Mueve cada punto un poco, para que las líneas a mano alzada parezcan costas."""
    h, w = im.shape
    dx = (ruido(w, h, 40, 6, semilla, .62) - .5) * fuerza
    dy = (ruido(w, h, 40, 6, semilla + 1, .62) - .5) * fuerza
    y, x = np.mgrid[0:h, 0:w]
    return im[np.clip((y + dy).astype(int), 0, h - 1), (x + dx).astype(int) % w]


def tierra():
    m = Image.new('L', (W, H), 0)
    d = ImageDraw.Draw(m)
    for p in TIERRAS.values():
        d.polygon([px(*q) for q in p], fill=255)
    for p in LAGOS:
        d.polygon([px(*q) for q in p], fill=0)
    suelo = deforma(np.asarray(m), 26, 11) > 127
    lon, lat = malla()
    n1, n2, n3 = ruido(W, H, 24, 7, 21, .58), ruido(W, H, 60, 6, 22, .6), ruido(W, H, 400, 3, 23, .7)
    # lo seco que es cada sitio
    seco = np.zeros((H, W), np.float32)
    for x, y, rx, ry, f in ((10, 23, 34, 9, 1.25), (46, 24, 14, 9, 1.15), (62, 32, 14, 7, .8), (76, 40, 16, 5, .8), (104, 42, 14, 5, .85), (62, 43, 12, 5, .6), (133, -25, 15, 8, 1.1), (-111, 32, 9, 8, .85), (-103, 24, 6, 6, .7), (21, -24, 9, 7, .85),
                            (-69, -23, 3.4, 8, 1.1), (-68, -42, 5, 9, .7), (45, 6, 7, 6, .7), (72, 27, 5, 4, .8), (-3, 38.5, 6, 2.6, .52), (35, 38, 9, 3, .45), (-42, -8, 6, 6, .4), (-104, 40, 8, 8, .35)):
        seco = np.maximum(seco, f * np.exp(-(((lon - x) / rx) ** 2 + ((lat - y) / ry) ** 2) ** 1.4))
    seco = seco + (n1 - .5) * .8
    humedo = np.exp(-((lat + 1) / 11) ** 2) + (n1 - .5) * .5
    frio = suave(50, np.abs(lat) + (n1 - .5) * 16, 66)
    c = np.zeros((H, W, 3), np.float32)
    c[:] = (92, 112, 58)
    def mezcla(color, k):
        c[:] = c * (1 - k[..., None]) + np.array(color, np.float32) * k[..., None]
    mezcla((122, 128, 72), suave(.25, n2, .8))
    mezcla((38, 84, 38), np.clip(humedo * 1.15, 0, 1))
    mezcla((70, 92, 54), suave(44, np.abs(lat), 56) * .8)
    mezcla((168, 140, 88), suave(.22, seco, .55))
    mezcla((216, 180, 122), suave(.5, seco, .95))
    mezcla((190, 128, 78), suave(.55, seco, 1) * np.exp(-((lon - 133) / 18) ** 2) * .9)
    mezcla((132, 128, 112), frio * .7)
    # las cordilleras, con su nieve
    alto = np.zeros((H, W), np.float32)
    for linea, ancho, f in SIERRAS:
        s = Image.new('L', (W // 2, H // 2), 0)
        ImageDraw.Draw(s).line([px(*q, W // 2, H // 2) for q in linea], fill=255, width=max(2, int(ancho * 1.5 / 360 * W / 2)), joint='curve')
        s = np.asarray(s.filter(ImageFilter.GaussianBlur(ancho * .55 / 360 * W / 2)).resize((W, H), Image.BILINEAR), np.float32) / 255
        alto = np.maximum(alto, s * f)
    picos = np.abs(ruido(W, H, 130, 5, 24, .6) - .5) * 2
    monte = deforma(alto, 22, 31) * (.35 + .75 * n2 + .75 * (1 - picos) ** 3)
    mezcla((118, 98, 76), suave(.12, monte, .5) * .85)
    sombra = np.roll(monte + n3 * .05, 1, 1) - np.roll(monte + n3 * .05, -1, 1) + np.roll(monte, 1, 0) - np.roll(monte, -1, 0)
    c *= (1 + np.clip(sombra * 5, -.45, .45))[..., None]
    mezcla((238, 243, 250), suave(.66, monte * (1 + frio * .6) + n3 * .08, .84) * .92)
    hielo = np.maximum(suave(60, lat + (n1 - .5) * 9, 65) * ((lon > -60) & (lon < -15)), suave(62, -lat, 64))
    mezcla((240, 245, 252), hielo)
    mezcla((226, 232, 238), suave(61, np.abs(lat) + (n2 - .5) * 14, 69) * .8)
    c *= (.84 + .32 * n3)[..., None]
    # el mar: más claro en las costas y en los bajíos
    costa = np.asarray(Image.fromarray(np.uint8(suelo) * 255).filter(ImageFilter.GaussianBlur(9)), np.float32) / 255
    orilla = np.asarray(Image.fromarray(np.uint8(suelo) * 255).filter(ImageFilter.GaussianBlur(2.4)), np.float32) / 255
    mar = np.zeros_like(c)
    mar[:] = (8, 30, 74)
    k = np.clip(costa * 1.5 * (.5 + n2), 0, 1)[..., None]
    mar = mar * (1 - k) + np.array((20, 78, 122), np.float32) * k
    bajio = np.zeros((H, W), np.float32)
    for x, y, rx, ry in ((-77, 24, 4, 2.6), (146.6, -17, 3, 6), (114, 4, 8, 6), (125, -10, 9, 4), (52, 26, 4, 2.4), (73, 3, 1.4, 5), (-88, 19, 2, 3), (11, 34, 2, 1.4)):
        bajio = np.maximum(bajio, np.exp(-(((lon - x) / rx) ** 2 + ((lat - y) / ry) ** 2)))
    k = (np.clip(orilla * 1.2, 0, .55) + bajio * suave(.42, n2, .62) * .8)[..., None].clip(0, .9)
    mar = mar * (1 - k) + np.array((48, 150, 164), np.float32) * k
    mar *= (.86 + .28 * n1)[..., None]
    banquisa = suave(60.5, np.abs(lat) + (n2 - .5) * 11, 66)[..., None] * .85
    mar = mar * (1 - banquisa) + np.array((214, 228, 240), np.float32) * banquisa
    c[~suelo] = mar[~suelo]
    return np.uint8(np.clip(c, 0, 255)), suelo


def nubes():
    w, h = W, H
    lon, lat = malla(w, h)
    n = ruido(w, h, 9, 8, 41, .6, 1.5)
    f = ruido(w, h, 70, 6, 42, .7, 1.3)
    # más donde llueve (el ecuador y los sesenta grados) y menos en los desiertos
    zona = .5 * np.exp(-((lat - 5) / 9) ** 2) + .62 * np.exp(-((np.abs(lat) - 54) / 15) ** 2) - .5 * np.exp(-((np.abs(lat) - 23) / 9) ** 2)
    v = n * .66 + f * .52 + zona * .15
    # borrascas y huracanes: el ruido, enroscado
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    sx, sy = x.copy(), y.copy()
    ojo = np.zeros((h, w), np.float32)
    sitios = [(-52, 24, 26, 5.5, 1), (138, 18, 30, 5.5, 1), (70, -17, 24, 5, 1)] + [(az.uniform(-180, 180), s * az.uniform(42, 58), az.uniform(45, 80), az.uniform(1.8, 3), 0) for s in (1, 1, 1, 1, -1, -1, -1, -1)]
    for a, b, r, vueltas, huracan in sitios:
        cx, cy = px(a, b)
        dx, dy = (x - cx + w / 2) % w - w / 2, y - cy
        q = np.hypot(dx, dy) + 1e-3
        g = np.exp(-(q / r) ** 2) * vueltas * np.sign(b)
        sx += np.cos(g) * dx - np.sin(g) * dy - dx
        sy += np.sin(g) * dx + np.cos(g) * dy - dy
        ang = np.arctan2(dy, dx) * np.sign(b)
        brazos = .5 + .5 * np.cos(2 * ang + 5.5 * np.log(q / r * 3 + .2))
        ojo += np.exp(-(q / (r * .9)) ** 2) * (brazos * (.2 + .22 * huracan) + .16 * huracan) - huracan * 1.2 * np.exp(-(q / 2.4) ** 2)
    v = v[np.clip(sy, 0, h - 1).astype(int), sx.astype(int) % w] + ojo
    a = suave(.655, v, .90)
    finas = suave(.52, ruido(w, h, 14, 7, 43, .66, 4), .8) * .3
    a = np.clip(np.maximum(a * (.45 + 1.0 * f), finas), 0, .97)
    tono = 226 + 29 * suave(.5, a, .95) - 26 * np.clip(np.roll(a, -2, 0) - np.roll(a, 2, 0), 0, 1)
    im = np.zeros((h, w, 4), np.uint8)
    im[..., 0], im[..., 1], im[..., 2] = np.clip(tono - 2, 0, 255), np.clip(tono, 0, 255), np.clip(tono + 5, 0, 255)
    im[..., 3] = np.uint8(a * 255) // 12 * 12
    return im


def luces(suelo):
    v = np.zeros((H, W), np.float32)
    r = np.random.default_rng(77)
    def punto(lon, lat, f):
        x, y = px(lon, lat)
        x, y = int(x) % W, int(y)
        if 0 <= y < H and suelo[y, x]:
            v[y, x] = max(v[y, x], f)
    for lon, lat, t in CIUDADES:
        e = 1 / np.cos(np.radians(lat))
        for _ in range(t * t * 3):
            a, q = r.uniform(0, 2 * np.pi), abs(r.normal()) * .16 * t
            punto(lon + np.cos(a) * q * e, lat + np.sin(a) * q, float(np.clip(1.25 - q / (.3 * t), .25, 1)))
        # los pueblos de alrededor, y las carreteras hacia las ciudades de al lado
        for _ in range(t * 7):
            punto(lon + r.normal() * 1.7 * e, lat + r.normal() * 1.7, r.uniform(.15, .5))
        cerca = sorted(CIUDADES, key=lambda c: (c[0] - lon) ** 2 + (c[1] - lat) ** 2)[1:4]
        for a, b, _t in cerca:
            largo = np.hypot(a - lon, b - lat)
            if largo < 9:
                for k in np.linspace(0, 1, int(largo * 5)):
                    if r.random() < .7:
                        punto(lon + (a - lon) * k + r.normal() * .1, lat + (b - lat) * k + r.normal() * .1, r.uniform(.12, .34))
    halo = np.asarray(Image.fromarray(np.uint8(v * 255)).filter(ImageFilter.GaussianBlur(2.2)), np.float32) / 255
    t = np.clip(v * 1.15 + halo * 1.5, 0, 1)
    im = np.stack([np.clip(t * 1.25, 0, 1), t * (.62 + .34 * t), t ** 1.5 * .72], -1) * 1.5
    return np.uint8(np.clip(im, 0, 1) * 255)


def luna(n=96):
    y, x = np.mgrid[0:n, 0:n]
    dx, dy = (x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1
    q = np.hypot(dx, dy) / .94
    g = ruido(n, n, 5, 5, 5, .6)
    v = 188 + (g - .5) * 90
    for a, b, r in ((-.25, -.4, .34), (.2, -.35, .26), (.42, -.08, .2), (-.45, .05, .3), (-.3, .4, .2), (.62, -.4, .12)):
        v -= 46 * np.exp(-(((dx - a) ** 2 + (dy - b) ** 2) / r ** 2) ** 2)
    r = np.random.default_rng(3)
    for _ in range(46):
        a, b, t = r.uniform(-.8, .8), r.uniform(-.8, .8), r.uniform(.03, .1)
        e = np.hypot(dx - a, dy - b) / t
        v += 26 * np.exp(-((e - 1) / .3) ** 2) - 20 * (e < .8)
    v *= np.sqrt(np.clip(1 - q * q * .55, 0, 1))
    im = np.zeros((n, n, 4), np.uint8)
    im[..., 0], im[..., 1], im[..., 2] = np.clip(v, 0, 255), np.clip(v * .99, 0, 255), np.clip(v * .96, 0, 255)
    im[..., 3] = np.where(q < 1, 255, 0)
    return im


def pocos(im, n):
    """Con una paleta, que pesa mucho menos."""
    return Image.fromarray(im).quantize(n, method=Image.Quantize.FASTOCTREE if im.shape[2] == 4 else Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)


def ver(prefijo, t, n, l):
    """Lo que dibuja CieloOrbital, hecho aquí con un rayo por punto."""
    aw, ah = 960, 540
    K, CC = .92, 250.0
    RR = K * CC
    def foto(nombre, yaw, pitch, fi, sol):
        sol = np.array(sol, float) / np.linalg.norm(sol)
        f = 1 / np.tan(np.radians(35))
        yy, xx = np.mgrid[0:ah, 0:aw]
        d = np.stack([(xx + .5 - aw / 2) / (ah / 2), -(yy + .5 - ah / 2) / (ah / 2), np.full((ah, aw), -f)], -1)
        d /= np.linalg.norm(d, axis=-1, keepdims=True)
        p, q = np.radians(-pitch), np.radians(yaw)
        y2, z2 = d[..., 1] * np.cos(p) + d[..., 2] * np.sin(p), -d[..., 1] * np.sin(p) + d[..., 2] * np.cos(p)
        x3, z3 = d[..., 0] * np.cos(q) + z2 * np.sin(q), -d[..., 0] * np.sin(q) + z2 * np.cos(q)
        d = np.stack([x3, y2, z3], -1)
        out = np.zeros((ah, aw, 3), np.float32)
        b = d[..., 1] * CC
        disc = b * b - (CC * CC - RR * RR)
        toca = (disc > 0) & (b < 0)
        s = -b - np.sqrt(np.maximum(disc, 0))
        P = d * s[..., None]
        N = (P + np.array([0, CC, 0])) / RR
        i, a = np.radians(42), np.radians(fi)
        n0 = np.array([np.cos(a), np.sin(a) * np.sin(i), -np.sin(a) * np.cos(i)])
        f0 = np.array([-np.sin(a), np.cos(a) * np.sin(i), -np.cos(a) * np.cos(i)])
        s0 = np.cross(f0, n0)
        E = N[..., :1] * f0 + N[..., 1:2] * n0 + N[..., 2:] * s0
        u = (np.arctan2(-E[..., 2], E[..., 0]) / 2 / np.pi + .5 - 94 / 360) % 1
        v = np.clip(.5 - np.degrees(np.arcsin(np.clip(E[..., 1], -1, 1))) / 2 / LAT, 0, .9999)
        def tex(im, w=0):
            return im[(v * im.shape[0]).astype(int), (((u + w) % 1) * im.shape[1]).astype(int) % im.shape[1]].astype(np.float32) / 255
        dot = (N * sol).sum(-1)
        L = suave(-.06, dot, .30)
        tinte = np.stack([np.ones_like(dot), .72 + .28 * suave(0, dot, .34), .5 + .5 * suave(.02, dot, .42)], -1)
        luz = np.maximum(L[..., None] * tinte, .012)
        c = tex(t) * luz
        c += np.array([.010, .016, .034]) * (1 - L)[..., None]
        c += tex(l) * suave(.08, -dot, .22)[..., None]
        nb = tex(n, .013)
        k = nb[..., 3:]
        k = k * (.45 + .55 * L[..., None])
        c = c * (1 - k) + nb[..., :3] * np.maximum(luz, .03) * k
        V = -P / np.maximum(np.linalg.norm(P, axis=-1, keepdims=True), 1e-6)
        fr = (1 - np.clip((N * V).sum(-1), 0, 1)) ** 3
        c += fr[..., None] * L[..., None] * np.array([.32, .56, .95]) * .85
        H2 = (V + sol)
        H2 /= np.linalg.norm(H2, axis=-1, keepdims=True)
        c += (np.clip((N * H2).sum(-1), 0, 1) ** 220 * L)[..., None] * np.array([1, .9, .7]) * .5
        out[toca] = c[toca]
        # el anillo de aire
        ang = np.degrees(np.arccos(np.clip(-d[..., 1], -1, 1)))
        borde = np.degrees(np.arcsin(K))
        e = ang - borde
        hh = np.stack([d[..., 0], np.zeros_like(e), d[..., 2]], -1)
        hh /= np.maximum(np.linalg.norm(hh, axis=-1, keepdims=True), 1e-6)
        g = np.arccos(K)
        nb2 = hh * np.sin(g) + np.array([0, np.cos(g), 0])
        ds = (nb2 * sol).sum(-1)
        Lr = suave(-.22, ds, .25)[..., None]
        rojo = np.exp(-((ds - .0) / .13) ** 2)[..., None]
        aire = np.exp(-np.clip(e, 0, 99) / 1.5)[..., None] * np.array([.42, .68, 1.0]) + np.exp(-np.clip(e, 0, 99) / .5)[..., None] * np.array([.5, .4, .25])
        alba = np.exp(-np.clip(e, 0, 99) / .9)[..., None] * np.array([1.1, .42, .10])
        noche = np.exp(-((e - 1.7) / .35) ** 2)[..., None] * np.array([.10, .26, .13]) * (1 - Lr)
        fuera = ~toca
        out[fuera] += (aire * Lr * (1 - rojo * .55) + alba * rojo + noche)[fuera]
        cs = (d * sol).sum(-1)
        out += np.where(fuera, np.clip((cs - .9985) * 2000, 0, 1) + np.clip((cs - .96) / .04, 0, 1) ** 3 * .6, 0)[..., None]
        Image.fromarray(np.uint8(np.clip(out, 0, 1) * 255)).save(f'{prefijo}_{nombre}.png')
    # fi: en qué punto de su vuelta va la estación (en 90 está encima de España)
    foto('dia', 0, -35, 84, (.3, .9, .2))
    foto('abajo', 0, -80, 90, (.4, .8, .3))
    foto('horizonte', 90, -18, 60, (-.2, .9, .2))
    foto('alba', -90, -18, 95, (.98, -.30, 0))
    foto('noche', 0, -50, 92, (-.6, -.8, .1))
    foto('ocaso', 60, -30, 130, (-.95, -.05, -.2))
    foto('america', 0, -45, 10, (.3, .9, .2))
    foto('asia', 0, -40, 140, (-.6, .7, .2))


if __name__ == '__main__':
    t, suelo = tierra()
    n, l = nubes(), luces(suelo)
    pocos(t, 256).save(os.path.join(OUT, 'orbita_tierra.png'), optimize=True)
    pocos(n, 128).save(os.path.join(OUT, 'orbita_nubes.png'), optimize=True)
    pocos(l, 64).save(os.path.join(OUT, 'orbita_luces.png'), optimize=True)
    Image.fromarray(luna()).save(os.path.join(OUT, 'luna.png'), optimize=True)
    for f in ('orbita_tierra', 'orbita_nubes', 'orbita_luces', 'luna'):
        print(f, os.path.getsize(os.path.join(OUT, f + '.png')) // 1024, 'KB')
    if len(sys.argv) > 2:
        ver(sys.argv[2], *(np.asarray(Image.open(os.path.join(OUT, f'orbita_{f}.png')).convert(m)) for f, m in (('tierra', 'RGB'), ('nubes', 'RGBA'), ('luces', 'RGB'))))

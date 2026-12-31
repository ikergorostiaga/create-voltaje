"""Sonidos de Voltaje: Feria, hechos con matemáticas: la vía, la cadena que sube, la gente que grita, el organillo de la noria y la campana del martillo.

    python3 herramientas/sonidos/sonidos_feria.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_feria/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_feria.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, paso_alto, paso_bajo, ruido, t_
from sonidos_infeccion import garganta, sobre
from sonidos_planeta import color, desde, en_bucle, golpe, lento

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'feria', 'src', 'main', 'resources', 'assets', 'voltaje_feria')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(1231)
NOTA = lambda m: 440 * 2 ** ((m - 69) / 12)


def metalico(t, t0, f, cae, k=1.0, parciales=((1, 1), (2.76, 0.5), (5.4, 0.3), (8.9, 0.15))):
    u = desde(t, t0); return (t > t0) * k * sum(a * np.sin(2 * np.pi * f * p * u) * np.exp(-u * cae * (0.7 + p * 0.3)) for p, a in parciales)


def clic(t, t0, f, ancho, cae, k=1.0):
    u = desde(t, t0); return (t > t0) * k * np.exp(-u * cae) * color(len(t), (f, ancho, 1))


def tubo(t, t0, dura, f, k=1.0, tiembla=5.5):
    """Un tubo de órgano de feria: flauta con su soplo al empezar."""
    u = desde(t, t0); e = np.clip(u / 0.025, 0, 1) * np.clip((t0 + dura - t) / 0.05, 0, 1) * (t > t0); v = 1 + 0.006 * np.sin(2 * np.pi * tiembla * u); fa = 2 * np.pi * f * u * v
    return e * k * (np.sin(fa) + 0.42 * np.sin(2 * fa) + 0.22 * np.sin(3 * fa) + 0.12 * np.sin(4 * fa) + 0.07 * np.sin(6 * fa))


# ---------------------------------------------------------------- la montaña
def rail():
    """El rugido de las ruedas por los tubos: grave, con el traqueteo de las juntas."""
    d = 2.0; t = t_(d + 0.4); n = len(t); x = color(n, (150, 0.8, 1), (420, 0.6, 0.7), (1150, 0.5, 0.35)) * (0.8 + lento(n, 9, 0.10)) + 0.16 * np.sin(2 * np.pi * 96 * t) + 0.08 * np.sin(2 * np.pi * 193 * t)
    for i in range(24):
        x += clic(t, i / 10, 900 if i % 2 else 700, 0.6, 70, 0.30) + golpe(t, i / 10, 82, 40, 0.1) * 0.16
    return np.tanh(en_bucle(x, d) * 1.1)


def cadena():
    """El clac-clac-clac de la cuesta."""
    d = 1.5; t = t_(d + 0.25); x = color(len(t), (300, 0.8, 1)) * 0.07 + 0.05 * np.sin(2 * np.pi * 58 * t)
    for i in range(15):
        t0 = i * 0.125 + 0.002; k = 1 if i % 2 == 0 else 0.78; x += clic(t, t0, 2300, 0.6, 95, 0.55 * k) + metalico(t, t0, 610 if i % 2 == 0 else 540, 60, 0.28 * k) + golpe(t, t0 + 0.012, 130, 45, 0.2) * 0.35 * k
    return np.tanh(en_bucle(x, d) * 1.3)


def viento():
    d = 3.0; t = t_(d + 0.6); n = len(t); x = color(n, (520, 0.9, 1), (1700, 0.7, 0.45), (200, 0.6, 0.5)) * (0.65 + lento(n, 4, 0.13)); return np.tanh(en_bucle(x, d) * 0.95)


def impulso():
    """Los imanes que lanzan el tren: un zumbido que sube de golpe."""
    t = t_(1.5); n = len(t); f = 70 + 760 * (1 - np.exp(-t * 2.4)); fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.02, 0, 1) * np.exp(-desde(t, 0.45) * 4.2)
    return fundido(np.tanh((np.sin(fa) + 0.6 * np.sin(2 * fa + 1) + 0.35 * np.sin(5 * fa) + color(n, (2600, 0.8, 1)) * 0.6) * e * 1.1 + golpe(t, 0.01, 48, 7, 0.5) * 0.8), 0.002, 0.2)


def aire(t, t0, dura, k=1.0):
    """Un soplido de aire comprimido, de los frenos."""
    u = desde(t, t0); return (t > t0) * k * np.clip(u / 0.01, 0, 1) * np.exp(-u * 3.4 / dura) * color(len(t), (4600, 0.8, 1), (2100, 0.6, 0.5))


def salida():
    """Dos campanitas y el tren que se suelta."""
    t = t_(1.8); x = metalico(t, 0.01, NOTA(76), 5, 0.4) + metalico(t, 0.22, NOTA(83), 4.5, 0.45) + aire(t, 0.55, 0.9, 0.55) + golpe(t, 0.56, 66, 10, 0.4) * 0.7 + clic(t, 0.60, 1500, 0.6, 40, 0.4)
    return fundido(np.tanh(x * 1.2), 0.001, 0.3)


def llegada():
    t = t_(2.0); x = aire(t, 0.02, 1.3, 0.7) + golpe(t, 0.35, 60, 9, 0.4) * 0.6 + metalico(t, 0.7, NOTA(83), 4.5, 0.36) + metalico(t, 0.92, NOTA(79), 4, 0.36) + metalico(t, 1.14, NOTA(76), 3.4, 0.4)
    return fundido(np.tanh(x * 1.2), 0.002, 0.35)


def pitido():
    t = t_(0.22); return fundido(np.tanh(np.sign(np.sin(2 * np.pi * 880 * t)) * 0.18 + np.sin(2 * np.pi * 880 * t) * 0.5) * np.clip((0.2 - t) / 0.03, 0, 1), 0.003, 0.02)


def grito():
    """Los de los vagones en la bajada: tres voces que chillan a la vez, cada una a lo suyo."""
    t = t_(1.7); n = len(t); x = np.zeros(n)
    for t0, f0, k in ((0.0, 560, 1), (0.10, 720, 0.7), (0.05, 405, 0.6)):
        u = desde(t, t0); f = f0 * (1 + 0.30 * np.clip(u / 0.25, 0, 1) - 0.20 * np.clip((u - 0.5) / 1.0, 0, 1)) * (1 + 0.022 * np.sin(2 * np.pi * (6.2 + f0 / 900) * u))
        x += k * garganta(t, f, ((880, 150, 1), (1350, 170, 0.9), (2900, 300, 0.45)), 0.10, 0.10) * sobre(u, 0.07, 0.85, 0.6)
    return fundido(np.tanh(x * 1.1), 0.004, 0.25)


def pieza():
    """Un tramo que encaja: hierro contra hierro y la tuerca."""
    t = t_(0.7); x = clic(t, 0.003, 1600, 0.8, 60, 0.8) + metalico(t, 0.003, 330, 13, 0.6) + golpe(t, 0.003, 95, 16, 0.3) * 0.7 + sum(clic(t, 0.18 + i * 0.045, 3000, 0.4, 130, 0.35) for i in range(4)) + metalico(t, 0.36, 940, 24, 0.22)
    return fundido(np.tanh(x * 1.3), 0.001, 0.12)


def quita():
    t = t_(0.6); x = sum(clic(t, 0.004 + i * 0.045, 2700, 0.4, 130, 0.35) for i in range(4)) + clic(t, 0.2, 1200, 0.8, 50, 0.7) + metalico(t, 0.2, 250, 15, 0.5) + golpe(t, 0.22, 80, 16, 0.3) * 0.6; return fundido(np.tanh(x * 1.3), 0.001, 0.12)


def fanfarria():
    """La montaña está completa: tachán."""
    t = t_(2.6); x = np.zeros(len(t))
    for t0, d, ms in ((0, 0.14, (60, 64, 67)), (0.17, 0.14, (60, 64, 67)), (0.34, 0.14, (62, 65, 69)), (0.52, 1.6, (64, 67, 72, 76))):
        for m in ms:
            u = desde(t, t0); e = np.clip(u / 0.02, 0, 1) * np.clip((t0 + d - t) / 0.08, 0, 1) * (t > t0) * (0.75 + 0.25 * np.exp(-u * 5)); f = NOTA(m) * (1 + 0.004 * np.sin(2 * np.pi * 5 * u) * np.clip(u - 0.2, 0, 1))
            x += e * sum(np.sin(2 * np.pi * f * h * u) / h ** 0.9 for h in range(1, 9)) * 0.14
    x += clic(t, 0.52, 7000, 0.7, 2.4, 0.35) + golpe(t, 0.52, 62, 6, 0.2) * 0.5; return fundido(np.tanh(x * 1.2), 0.002, 0.3)


# ---------------------------------------------------------------- la noria
def organillo():
    """Un vals de feria propio, tocado por un órgano de tubos: dieciséis compases, con su bajo, sus acordes y un triángulo."""
    neg = 0.36; compas = neg * 3; t = t_(compas * 16 + 0.6); x = np.zeros(len(t)); n = int(SR * 1.6)
    acordes = {'C': (48, 60, 64, 67), 'G': (43, 59, 62, 65), 'F': (41, 57, 60, 65), 'a': (45, 57, 60, 64), 'd': (50, 57, 62, 65)}
    orden = 'C C G G G G C C C C F F d G C C'.split()
    mel = (((76, 1), (79, 1), (84, 1)), ((83, 0.5), (84, 0.5), (83, 0.5), (81, 0.5), (79, 1)), ((74, 1), (77, 1), (83, 1)), ((81, 0.5), (83, 0.5), (81, 0.5), (79, 0.5), (77, 1)), ((79, 1), (77, 1), (74, 1)), ((71, 0.5), (74, 0.5), (77, 0.5), (81, 0.5), (79, 1)), ((76, 2), (79, 1)), ((84, 2), (None, 1)),
           ((76, 1), (79, 1), (84, 1)), ((86, 0.5), (84, 0.5), (82, 0.5), (79, 0.5), (76, 1)), ((81, 1.5), (84, 0.5), (81, 1)), ((77, 1), (81, 1), (84, 1)), ((86, 1), (84, 0.5), (81, 0.5), (77, 1)), ((79, 0.5), (81, 0.5), (83, 0.5), (86, 0.5), (83, 1)), ((84, 1), (79, 1), (76, 1)), ((72, 1.6), (None, 1.4)))
    def suma(t0, dura, f, k, tiembla=5.5):
        i = int(t0 * SR); m = min(len(x) - i, int((dura + 0.1) * SR)); u = np.arange(m) / SR; x[i:i + m] += tubo(u, 0, dura, f, k, tiembla) if t0 >= 0 else 0
    for c, (a, frase) in enumerate(zip(orden, mel)):
        t0 = c * compas + 0.01; b, *r = acordes[a]; suma(t0, neg * 0.8, NOTA(b), 0.30, 0)
        for j in (1, 2):
            for m in r:
                suma(t0 + j * neg, neg * 0.42, NOTA(m), 0.085)
            i = int((t0 + j * neg) * SR); u = np.arange(int(0.25 * SR)) / SR; x[i:i + len(u)] += 0.05 * np.sin(2 * np.pi * 4900 * u) * np.exp(-u * 18)
        q = t0
        for m, d in frase:
            if m:
                suma(q, d * neg * 0.92, NOTA(m), 0.24); suma(q, d * neg * 0.92, NOTA(m - 12) * 1.003, 0.10)
            q += d * neg
    return fundido(np.tanh(paso_alto(x, 3) * 0.95), 0.005, 0.4)


# ---------------------------------------------------------------- los coches y los puestos
def choque():
    """Goma contra goma, con la carrocería que retumba."""
    t = t_(0.55); return fundido(np.tanh(golpe(t, 0.002, 88, 13, 0.9) * 1.3 + clic(t, 0.002, 700, 0.8, 30, 0.8) + metalico(t, 0.01, 210, 17, 0.35) + clic(t, 0.05, 2400, 0.7, 26, 0.18)), 0.001, 0.12)


def bocina():
    t = t_(1.15); f = np.where(t < 0.02, 300, 311) * (1 - 0.03 * np.clip((t - 0.9) / 0.2, 0, 1)); fa = np.cumsum(f) / SR; x = sum(np.sin(2 * np.pi * fa * r * h + h) * a / h ** 0.7 for r, a in ((1, 0.32), (1.26, 0.26)) for h in range(1, 10))
    return fundido(np.tanh(x * 0.9) * np.clip(t / 0.015, 0, 1) * np.clip((1.08 - t) / 0.06, 0, 1), 0.003, 0.05)


def caja():
    """La caja registradora: la tecla, el cajón y su campanilla."""
    t = t_(1.0); x = clic(t, 0.004, 2100, 0.6, 80, 0.6) + clic(t, 0.09, 1300, 0.7, 40, 0.6) + golpe(t, 0.1, 120, 24, 0.3) * 0.5 + metalico(t, 0.13, NOTA(93), 6, 0.45, ((1, 1), (2.01, 0.35), (3.02, 0.2))) + sum(metalico(t, 0.2 + i * 0.037 * (1 + i * 0.1), 3100 + 600 * (i % 3), 40, 0.10) for i in range(6))
    return fundido(np.tanh(x * 1.1), 0.001, 0.25)


def mazo():
    t = t_(0.7); return fundido(np.tanh(golpe(t, 0.004, 62, 10, 0.8) * 1.5 + clic(t, 0.004, 480, 0.8, 34, 0.9) + clic(t, 0.05, 1500, 0.8, 22, 0.16)), 0.001, 0.15)


def campana():
    """¡DING! La de arriba del todo."""
    t = t_(2.6); x = metalico(t, 0.003, 1240, 1.5, 0.55, ((1, 1), (2.0, 0.45), (2.41, 0.4), (3.0, 0.22), (4.5, 0.18), (6.3, 0.10))) * (1 + 0.12 * np.sin(2 * np.pi * 4.3 * t)) + clic(t, 0.003, 4200, 0.8, 90, 0.7); return fundido(np.tanh(x * 1.2), 0.0005, 0.6)


def peluche():
    """El pito de dentro, al apretarlo: cuic."""
    t = t_(0.42); f = 1000 + 620 * np.sin(np.pi * np.clip(t / 0.30, 0, 1)) ** 0.8; fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.02, 0, 1) * np.clip((0.34 - t) / 0.08, 0, 1)
    return fundido(np.tanh((np.sin(fa) + 0.5 * np.sin(2 * fa) + 0.3 * np.sin(3 * fa) + color(len(t), (2400, 0.7, 1)) * 0.3) * e * 0.8), 0.003, 0.05)


# ---------------------------------------------------------------- las carreras
def bolido():
    """El motor eléctrico de carreras a medio gas: un zumbido lleno de dientes de engranaje y el silbido por encima. El juego le cambia el tono con la velocidad."""
    d = 2.0; t = t_(d + 0.4); n = len(t); tiembla = 1 + 0.004 * np.sin(2 * np.pi * 7 * t) + 0.002 * np.sin(2 * np.pi * 23 * t); fa = 2 * np.pi * 118 * np.cumsum(tiembla) / SR
    x = sum(np.sin(fa * k + k * k * 0.7) * a for k, a in ((1, 0.5), (2, 0.62), (3, 0.40), (4, 0.42), (5, 0.26), (6, 0.30), (8, 0.24), (9, 0.12), (12, 0.20), (16, 0.10)))
    x = np.tanh(x * 1.5) * 0.5 + 0.13 * np.sin(fa * 14.5) * (1 + 0.4 * np.sin(fa / 4)) + 0.07 * np.sin(fa * 21.7) + color(n, (900, 0.8, 1), (2600, 0.6, 0.5)) * 0.09 * (1 + 0.6 * np.sin(fa / 2)); return np.tanh(en_bucle(x, d) * 1.1)


def semaforo():
    """El pitido de las luces: el de verde es el mismo, una octava más arriba."""
    t = t_(0.5); e = np.clip(t / 0.004, 0, 1) * np.clip((0.34 - t) / 0.05, 0, 1); return fundido(np.tanh((np.sin(2 * np.pi * 620 * t) + 0.35 * np.sin(2 * np.pi * 1240 * t) + 0.22 * np.sin(2 * np.pi * 1860 * t)) * e * 0.95), 0.001, 0.04)


def goma():
    """Contra los neumáticos: blando y hueco."""
    t = t_(0.6); return fundido(np.tanh(golpe(t, 0.004, 88, 11, 0.55) * 1.3 + clic(t, 0.004, 340, 0.9, 24, 0.7) + clic(t, 0.07, 240, 0.8, 18, 0.35) + golpe(t, 0.10, 70, 14, 0.4) * 0.5), 0.001, 0.12)


def derrape():
    """La goma chillando en la curva."""
    t = t_(0.62); n = len(t); f = 930 + 70 * lento(n, 14, 1.0) + 50 * np.sin(2 * np.pi * 6 * t); fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.05, 0, 1) * np.clip((0.58 - t) / 0.2, 0, 1)
    x = (np.sin(fa) + 0.5 * np.sin(2.02 * fa) + 0.32 * np.sin(3.05 * fa)) * (0.55 + 0.45 * np.abs(np.sin(2 * np.pi * 46 * t))) * 0.5 + color(n, (1150, 0.5, 1), (2500, 0.6, 0.6)) * 0.55; return fundido(np.tanh(x * e * 1.1), 0.01, 0.1)


def llave():
    """La pistola neumática de los mecánicos: brrrrrt, y suelta el aire."""
    t = t_(0.95); n = len(t); x = np.zeros(n)
    for i in range(17):
        t0 = 0.02 + i / 33; x += metalico(t, t0, 940 + 60 * (i % 3), 70, 0.42) + clic(t, t0, 2600, 0.7, 120, 0.5) + golpe(t, t0, 150, 60, 0.2) * 0.4
    zum = np.clip(t / 0.03, 0, 1) * np.clip((0.56 - t) / 0.03, 0, 1); x += zum * (0.22 * np.sin(2 * np.pi * 310 * t) + 0.12 * np.sin(2 * np.pi * 622 * t) + color(n, (3200, 0.7, 1)) * 0.14); u = desde(t, 0.58); x += (t > 0.58) * np.exp(-u * 11) * color(n, (4800, 0.7, 1)) * 0.5
    return fundido(np.tanh(x * 0.9), 0.002, 0.12)


LISTA = {'rail': (rail, 40), 'cadena': (cadena, 40), 'viento': (viento, 16), 'impulso': (impulso, 48), 'salida': (salida, 40), 'llegada': (llegada, 32), 'pitido': (pitido, 24), 'grito': (grito, 56), 'pieza': (pieza, 32), 'quita': (quita, 24), 'fanfarria': (fanfarria, 48), 'organillo': (organillo, 48),
         'choque': (choque, 24), 'bocina': (bocina, 40), 'caja': (caja, 20), 'mazo': (mazo, 24), 'campana': (campana, 56), 'peluche': (peluche, 16),
         'bolido': (bolido, 48), 'semaforo': (semaforo, 64), 'goma': (goma, 24), 'derrape': (derrape, 32), 'llave': (llave, 32)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_feria:{nombre}', 'attenuation_distance': dist} | ({'stream': True} if nombre == 'organillo' else {})], 'subtitle': f'subtitles.voltaje_feria.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

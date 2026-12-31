"""Sonidos de Voltaje: Infección, hechos con matemáticas como los de Voltaje (sonidos.py): el latido, los gemidos, los rugidos y las máquinas de la cura.

    python3 herramientas/sonidos/sonidos_infeccion.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_infeccion/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_infeccion.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, paso_alto, paso_bajo, ruido, t_
from sonidos_planeta import color, desde, en_bucle, golpe, lento

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'infeccion', 'src', 'main', 'resources', 'assets', 'voltaje_infeccion')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(2808)


def garganta(t, f, formantes, aspera=0.35, aire=0.25):
    """Una voz: pulsos de la garganta con esa nota (una curva), pasados por una boca con esas resonancias (frecuencia, ancho, fuerza)."""
    n = len(t); f = f * (1 + lento(n, 24, 0.03 * aspera + 0.004)); fase = np.cumsum(f) / SR
    pulso = ((fase % 1) < 0.12).astype(float) + 0.5 * ((fase * 0.5 % 1) < 0.07) * aspera * 2; pulso = pulso - pulso.mean() + ruido(n) * aire
    q = np.fft.rfftfreq(n, 1 / SR); g = 0.03 / (1 + (q / 900) ** 2)
    for c, a, k in formantes:
        g = g + k / (1 + ((q - c) / a) ** 2)
    x = np.fft.irfft(np.fft.rfft(pulso) * g, n); return x / (np.abs(x).max() + 1e-9)


def sobre(t, sube, dura, baja):
    return np.clip(t / sube, 0, 1) * np.clip((sube + dura + baja - t) / baja, 0, 1)


def mojado(t, n, a, b, cuantos, k):
    """Burbujas y chasquidos húmedos repartidos entre a y b segundos."""
    x = np.zeros(n)
    for t0 in s.rng.uniform(a, b, cuantos):
        u = desde(t, t0); f = s.rng.uniform(180, 700); x += (t > t0) * np.sin(2 * np.pi * (f * u + f * 2.2 * u ** 2 * 6)) * np.exp(-u * s.rng.uniform(26, 70)) * s.rng.uniform(0.3, 1) * k
    return x


def latido():
    """Bum-bum: dos golpes blandos y graves, con la carne que se mueve."""
    t = t_(1.0); n = len(t); x = golpe(t, 0.03, 50, 9, 0.15) * 1.2 + golpe(t, 0.27, 42, 8, 0.12) * 0.85
    return fundido(np.tanh(x * 1.5 + mojado(t, n, 0.05, 0.5, 9, 0.05) + color(n, (90, 0.6, 1)) * 0.10 * (golpe(t, 0.03, 1, 6, 0) ** 2 > 0)), 0.002, 0.2)


def tos():
    t = t_(0.95); n = len(t); x = np.zeros(n)
    for t0, k in ((0.02, 1), (0.34, 0.8), (0.56, 0.55)):
        u = desde(t, t0); e = (t > t0) * np.clip(u / 0.006, 0, 1) * np.exp(-u * 15); x += k * e * (color(n, (620, 0.7, 1), (1500, 0.6, 0.8), (3000, 0.7, 0.35)) + 0.5 * np.sin(2 * np.pi * (170 * u - 90 * u ** 2)))
    return fundido(np.tanh(x * 1.7 + mojado(t, n, 0.1, 0.7, 8, 0.07)), 0.001, 0.15)


def gemido():
    """Un infectado: un quejido ronco que baja."""
    t = t_(1.9); f = 118 * 2 ** (0.22 * np.sin(np.pi * t / 1.5) - 0.18 * t)
    x = garganta(t, f, ((430, 90, 1), (980, 130, 0.5), (2300, 260, 0.14)), 0.9, 0.35) * sobre(t, 0.18, 0.9, 0.75) * (0.8 + 0.2 * np.sin(2 * np.pi * 17 * t))
    return fundido(np.tanh(x * 1.9), 0.01, 0.2)


def chillido():
    """El grito con el que avisa a los demás."""
    t = t_(1.4); n = len(t); f = 330 * 2 ** (0.9 * np.clip(t / 0.22, 0, 1) - 0.8 * np.clip((t - 0.6) / 0.8, 0, 1))
    x = garganta(t, f, ((1100, 160, 1), (2100, 220, 0.9), (3500, 350, 0.5)), 1.2, 0.5) * sobre(t, 0.04, 0.62, 0.62) * (0.72 + 0.28 * np.sign(np.sin(2 * np.pi * 34 * t + lento(n, 9, 1))))
    return fundido(np.tanh(x * 2.4), 0.004, 0.15)


def bestia():
    """El gruñido de un animal al que se le ha abierto la cara."""
    t = t_(1.3); n = len(t); f = 74 * 2 ** (0.35 * np.sin(np.pi * t / 1.1))
    x = garganta(t, f, ((320, 90, 1), (760, 150, 0.7), (1900, 300, 0.3)), 1.3, 0.6) * sobre(t, 0.05, 0.6, 0.6) * (0.6 + 0.4 * np.sin(2 * np.pi * 26 * t)) + mojado(t, n, 0.05, 1.0, 22, 0.13)
    return fundido(np.tanh(x * 2.2), 0.005, 0.15)


def revienta():
    """Un saco de esporas que estalla: un golpe hueco, el chof y el aire que se escapa."""
    t = t_(1.2); n = len(t); u = desde(t, 0.02); x = golpe(t, 0.01, 74, 13, 0.6) * 1.3 + color(n, (480, 0.8, 1), (1700, 0.7, 0.6)) * np.exp(-u * 13) * 1.2 + color(n, (3600, 0.8, 1)) * np.exp(-u * 4) * 0.35
    return fundido(np.tanh(x + mojado(t, n, 0.03, 0.7, 26, 0.2)), 0.001, 0.25)


def rugido():
    """El rugido de los grandes: dos voces a la vez, una muy grave, que hacen temblar el pecho."""
    t = t_(3.2); n = len(t); f = 58 * 2 ** (0.5 * np.sin(np.pi * np.clip(t / 2.4, 0, 1)) - 0.15 * t); e = sobre(t, 0.12, 1.5, 1.5)
    x = garganta(t, f, ((260, 80, 1), (640, 130, 0.8), (1500, 260, 0.35)), 1.4, 0.5) + 0.7 * garganta(t, f * 2.03, ((520, 120, 1), (1250, 200, 0.7), (2700, 350, 0.3)), 1.4, 0.4)
    x = x * e * (0.7 + 0.3 * np.sin(2 * np.pi * 21 * t + lento(n, 7, 1))) + color(n, (46, 0.6, 1)) * e * 0.7
    return fundido(np.tanh(x * 2.0 + mojado(t, n, 0.2, 2.6, 26, 0.08)), 0.01, 0.4)


def golpe_():
    """Un puñetazo enorme contra el suelo."""
    t = t_(1.5); n = len(t); u = desde(t, 0.01); x = golpe(t, 0.01, 40, 5, 0.9) * 1.6 + color(n, (900, 0.8, 1)) * np.exp(-u * 16) * 0.9
    for t0 in s.rng.uniform(0.08, 0.9, 20):
        v = desde(t, t0); x = x + (t > t0) * np.sin(2 * np.pi * s.rng.uniform(300, 1300) * v) * np.exp(-v * 60) * 0.16
    return fundido(np.tanh(x), 0.001, 0.3)


def tentaculo():
    """Sale del suelo: la tierra que se rompe, un latigazo y mucha baba."""
    t = t_(1.1); n = len(t); u = desde(t, 0.04); lat = desde(t, 0.22)
    x = golpe(t, 0.02, 60, 12, 0.7) + color(n, (300, 0.8, 1)) * np.exp(-u * 7) * 0.7 + (t > 0.22) * color(n, (2400, 0.5, 1)) * np.exp(-lat * 26) * 1.2 + (t > 0.22) * np.sin(2 * np.pi * (900 * lat - 1500 * lat ** 2)) * np.exp(-lat * 20) * 0.4
    return fundido(np.tanh(x + mojado(t, n, 0.05, 0.9, 30, 0.17)), 0.001, 0.2)


def biomasa():
    """La carne que crece: un crujido blando y húmedo."""
    t = t_(1.0); n = len(t); x = color(n, (240, 0.7, 1), (700, 0.6, 0.5)) * np.sin(np.pi * np.clip(t / 0.9, 0, 1)) ** 2 * 0.5 + mojado(t, n, 0.02, 0.85, 34, 0.24)
    return fundido(np.tanh(x * 1.4), 0.01, 0.15)


def centrifuga():
    """Un motor pequeño a muchas vueltas."""
    d = 2.0; t = t_(d + 0.4); n = len(t); fase = 2 * np.pi * np.cumsum(196 * (1 + lento(n, 4, 0.006))) / SR
    x = np.sin(fase) * 0.4 + 0.25 * np.sin(2 * fase + 0.7 * np.sin(fase / 4)) + 0.16 * np.sin(5 * fase) + 0.1 * np.sin(8 * fase + 1) + color(n, (1300, 0.7, 1), (3400, 0.6, 0.5)) * 0.24 * (0.85 + 0.15 * np.sin(fase / 8))
    return np.tanh(en_bucle(x, d) * 0.8)


def burbujas():
    d = 2.5; t = t_(d + 0.4); n = len(t); return np.tanh(en_bucle(mojado(t, n, 0, d + 0.3, 58, 0.34) + color(n, (160, 0.6, 1)) * 0.12 + 0.05 * np.sin(2 * np.pi * 100 * t), d))


def difusor():
    """Un siseo ancho, de aerosol, con un poco de campanilla limpia."""
    d = 3.0; t = t_(d + 0.5); n = len(t); x = color(n, (3300, 0.7, 1), (1200, 0.8, 0.5)) * (0.6 + 0.2 * np.sin(2 * np.pi * t * 4 / 3) + lento(n, 3, 0.08)) + sum(np.sin(2 * np.pi * f * t) * 0.03 for f in (528, 792, 1056)) + color(n, (110, 0.5, 1)) * 0.2
    return np.tanh(en_bucle(x, d) * 0.75)


def rocio():
    t = t_(0.8); n = len(t); return fundido(np.tanh(color(n, (4200, 0.7, 1), (1800, 0.6, 0.5)) * sobre(t, 0.02, 0.3, 0.45) * 0.9 + mojado(t, n, 0.1, 0.6, 10, 0.05)), 0.003, 0.1)


def alarma():
    """La sirena del laboratorio: sube y baja, por un altavoz viejo."""
    t = t_(2.0); f = 420 + 380 * (0.5 - 0.5 * np.cos(2 * np.pi * t / 2)); fase = 2 * np.pi * np.cumsum(f) / SR; x = np.tanh(3 * np.sin(fase)) * 0.6 + 0.3 * np.sin(3 * fase)
    return fundido(np.tanh(paso_alto(paso_bajo(x, 3), 10) * 1.6) * 0.9, 0.01, 0.05)


LISTA = {'latido': (latido, 24), 'tos': (tos, 16), 'gemido': (gemido, 20), 'chillido': (chillido, 40), 'bestia': (bestia, 24), 'revienta': (revienta, 28), 'rugido': (rugido, 64), 'golpe': (golpe_, 40), 'tentaculo': (tentaculo, 24), 'biomasa': (biomasa, 16),
         'centrifuga': (centrifuga, 16), 'burbujas': (burbujas, 16), 'difusor': (difusor, 20), 'rocio': (rocio, 16), 'alarma': (alarma, 48)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_infeccion:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_infeccion.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

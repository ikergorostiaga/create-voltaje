"""Sonidos de Voltaje: Planeta, hechos con matemáticas como los de Voltaje (sonidos.py): el bramido del tornado, el terremoto, la ola y las máquinas.

    python3 herramientas/sonidos/sonidos_planeta.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_planeta/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_planeta.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, paso_alto, paso_bajo, ruido, t_

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'planeta', 'src', 'main', 'resources', 'assets', 'voltaje_planeta')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(1512)


def color(n, *bandas):
    """Ruido con esas bandas: (frecuencia, ancho en octavas, fuerza)."""
    f = np.fft.rfftfreq(n, 1 / SR) + 1e-6; g = np.zeros_like(f)
    for c, a, k in bandas:
        g += k * np.exp(-0.5 * (np.log2(f / c) / a) ** 2)
    x = np.fft.irfft(np.fft.rfft(ruido(n)) * g, n); return x / (np.abs(x).max() + 1e-9)


def lento(n, cada, fuerza):
    m = int(n / SR * cada) + 3
    return np.interp(np.arange(n) / SR * cada, np.arange(m), s.rng.normal(0, 1, m)) * fuerza


def en_bucle(x, dur):
    """Funde la cola con el principio, para que al repetirse no se note el corte."""
    n = int(SR * dur); m = len(x) - n; k = np.linspace(0, 1, m); y = x[:n].copy()
    y[:m] = x[:m] * np.sqrt(k) + x[n:n + m] * np.sqrt(1 - k); return y


def desde(t, t0):
    return np.clip(t - t0, 0, 99)


def golpe(t, t0, f=46, cae=7, ruidoso=0.4):
    u = desde(t, t0); n = len(t)
    return (t > t0) * (np.sin(2 * np.pi * (f * u + f * 0.09 * (1 - np.exp(-u * 26)))) * np.exp(-u * cae) + paso_bajo(ruido(n), 16) * 3 * ruidoso * np.exp(-u * cae * 1.5))


def tornado():
    """Como un tren de mercancías: un rugido grave que late, y el viento que silba por encima."""
    d = 6.0; t = t_(d + 1.2); n = len(t)
    late = 0.75 + 0.25 * np.sin(2 * np.pi * 7.5 * t + lento(n, 3, 0.8))
    x = color(n, (58, 0.55, 1), (130, 0.6, 0.55)) * late * 1.5 + color(n, (420, 0.8, 1)) * (0.55 + lento(n, 2.2, 0.12)) + color(n, (1500, 0.5, 1)) * np.clip(0.18 + lento(n, 1.4, 0.09), 0.03, 1)
    f = 520 + lento(n, 1.6, 90); x = x + np.sin(2 * np.pi * np.cumsum(f) / SR + color(n, (30, 1, 1)) * 2) * 0.05
    return np.tanh(en_bucle(x, d) * 0.9)


def ola():
    """Agua, muchísima: un trueno que no se acaba y la espuma que rompe."""
    d = 6.0; t = t_(d + 1.2); n = len(t); v = 0.8 + 0.2 * np.sin(2 * np.pi * t / 3 + lento(n, 1, 0.4))
    x = color(n, (48, 0.7, 1), (150, 0.7, 0.5)) * 1.2 * v + color(n, (700, 1.1, 1)) * 0.55 * (1.1 - 0.3 * v) + color(n, (3600, 0.8, 1)) * np.clip(0.2 + lento(n, 3, 0.07), 0.05, 1)
    return np.tanh(en_bucle(x, d) * 0.95)


def terremoto():
    t = t_(5.5); n = len(t); sube = np.clip(t / 0.5, 0, 1) * np.clip((5.5 - t) / 2.6, 0, 1)
    x = color(n, (34, 0.6, 1), (75, 0.5, 0.6)) * 1.7 * (0.8 + 0.2 * np.sign(np.sin(2 * np.pi * 9 * t + lento(n, 4, 1)))) + color(n, (260, 0.9, 1)) * 0.4
    for t0 in np.sort(s.rng.uniform(0.3, 4.2, 16)):       # piedras y vigas que caen
        u = desde(t, t0); x = x + (t > t0) * color(n, (s.rng.uniform(500, 2200), 0.4, 1)) * np.exp(-u * s.rng.uniform(9, 26)) * s.rng.uniform(0.3, 0.9)
    return fundido(np.tanh(x * sube * 1.1), 0.02, 0.4)


def crujido():
    """La tierra que se abre: un chasquido seco, varios más y los cascotes."""
    t = t_(1.9); n = len(t); x = golpe(t, 0.02, 52, 6, 0.8) * 1.1
    for t0, k in ((0.02, 1), (0.09, 0.6), (0.21, 0.8), (0.34, 0.45), (0.52, 0.5)):
        u = desde(t, t0); x = x + (t > t0) * paso_alto(ruido(n), 6) * np.exp(-u * 48) * k + (t > t0) * color(n, (900, 0.7, 1)) * np.exp(-u * 13) * k * 0.6
    for t0 in s.rng.uniform(0.4, 1.6, 22):
        u = desde(t, t0); x = x + (t > t0) * np.sin(2 * np.pi * s.rng.uniform(700, 2400) * u) * np.exp(-u * 90) * 0.18
    return fundido(np.tanh(x), 0.001, 0.25)


def alerta():
    """El aviso de emergencias: dos tonos a la vez, en ráfagas cortas."""
    t = t_(0.9); x = 0
    for i in range(3):
        a = 0.02 + i * 0.28; e = np.clip((t - a) / 0.006, 0, 1) * np.clip((a + 0.2 - t) / 0.012, 0, 1); x = x + (np.sin(2 * np.pi * 853 * t) + np.sin(2 * np.pi * 960 * t) + 0.25 * np.sign(np.sin(2 * np.pi * 853 * t))) * e
    return fundido(np.tanh(x * 0.55) * 0.8, 0.002, 0.05)


def estabilizador():
    """El giróscopo que empuja: un zumbido que sube y baja y su quinta."""
    t = t_(1.7); n = len(t); k = np.sin(np.pi * np.clip(t / 1.65, 0, 1)) ** 1.2; f = 92 + 26 * k; fase = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(fase) + 0.6 * np.sin(1.5 * fase + 0.6 * np.sin(fase / 2)) + 0.28 * np.sin(6 * fase + 2 * np.sin(2 * np.pi * 11 * t)) + color(n, (2400, 0.6, 1)) * 0.14
    return fundido(np.tanh(x * k * 0.7), 0.05, 0.1)


def generador():
    """Carga cada vez más aguda, un silencio, y el trueno."""
    t = t_(5.2); n = len(t); u = np.clip(t / 2.3, 0, 1); f = 60 * 2 ** (u * 4.2); fase = 2 * np.pi * np.cumsum(f) / SR
    x = (np.sin(fase) + 0.5 * np.sin(2.01 * fase) + 0.3 * np.sign(np.sin(fase / 2))) * u ** 1.5 * (t < 2.3) * 0.6 + color(n, (1800, 1, 1)) * u ** 3 * (t < 2.3) * 0.4
    v = desde(t, 2.42); x = x + (t > 2.42) * (paso_alto(ruido(n), 4) * np.exp(-v * 20) * 1.4 + color(n, (70, 0.9, 1), (260, 0.9, 0.5)) * np.exp(-v * 1.5) * 2.2 * (0.7 + 0.3 * np.sin(2 * np.pi * 5 * v + lento(n, 4, 1)))) + golpe(t, 2.42, 38, 3, 0.5)
    return fundido(np.tanh(x), 0.02, 0.6)


LISTA = {'tornado': (tornado, 160), 'ola': (ola, 160), 'terremoto': (terremoto, 160), 'crujido': (crujido, 40), 'alerta': (alerta, 32), 'estabilizador': (estabilizador, 32), 'generador_desastres': (generador, 64)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_planeta:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_planeta.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

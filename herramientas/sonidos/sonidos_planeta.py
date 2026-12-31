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


# ---------------------------------------------------------------- el Centro de la Tierra
def motor():
    """El motor de la Tuneladora: un gasóleo gordo al ralentí, con su silbido de turbina."""
    d = 3.0; t = t_(d + 0.5); n = len(t); f = 34 * (1 + lento(n, 5, 0.012)); fase = 2 * np.pi * np.cumsum(f) / SR
    pistones = np.maximum(0, np.sin(fase)) ** 5 + 0.7 * np.maximum(0, np.sin(fase * 0.5 + 0.8)) ** 7 + 0.5 * np.maximum(0, np.sin(fase * 1.5 + 2)) ** 5
    x = (pistones - pistones.mean()) * (0.9 + 0.5 * color(n, (180, 1, 1))) * 0.5 + 0.10 * np.sin(fase) + 0.22 * np.sin(4 * fase + 0.4) + 0.16 * np.sin(7 * fase) * np.maximum(0, np.sin(fase)) + color(n, (150, 0.7, 1), (520, 0.8, 0.8)) * (0.35 + 0.65 * np.maximum(0, np.sin(fase)) ** 3) * 0.7 + color(n, (2600, 0.4, 1)) * 0.14 + 0.05 * np.sin(2 * np.pi * 1180 * t + lento(n, 4, 0.6))
    return np.tanh(en_bucle(x, d) * 0.85)


def broca():
    """La broca comiéndose la roca: un molino de piedras, con dientes que muerden a golpes y chispas."""
    d = 3.0; t = t_(d + 0.5); n = len(t); muerde = 0.62 + 0.38 * np.abs(np.sin(2 * np.pi * 6.6 * t + lento(n, 5, 0.7)))
    x = color(n, (110, 0.7, 1), (320, 0.7, 0.8), (1150, 0.7, 0.55)) * muerde * 1.3 + color(n, (3900, 0.5, 1)) * np.clip(0.12 + lento(n, 14, 0.09), 0, 1) + 0.16 * np.sin(2 * np.pi * 98 * t + 3 * np.sin(2 * np.pi * 13.2 * t))
    for t0 in s.rng.uniform(0, d, 46):      # piedras que saltan
        u = desde(t, t0); x = x + (t > t0) * np.sin(2 * np.pi * s.rng.uniform(260, 1500) * u) * np.exp(-u * s.rng.uniform(40, 110)) * s.rng.uniform(0.15, 0.5)
    return np.tanh(en_bucle(x, d) * 0.9)


def cristales(t, n, a, b, cuantos, k):
    """Tintineos de cristal repartidos entre a y b segundos."""
    x = np.zeros(n)
    for t0 in s.rng.uniform(a, b, cuantos):
        u = desde(t, t0); f = s.rng.choice([1318, 1568, 1976, 2349, 2637, 3136]) * s.rng.uniform(0.98, 1.02)
        x += (t > t0) * (np.sin(2 * np.pi * f * u) + 0.5 * np.sin(2 * np.pi * f * 2.76 * u) + 0.3 * np.sin(2 * np.pi * f * 5.4 * u)) * np.exp(-u * s.rng.uniform(7, 18)) * s.rng.uniform(0.3, 1) * k
    return x


def escorpion():
    """El chillido del escorpión: un siseo que chasquea, un bramido por debajo y el cristal que vibra."""
    t = t_(1.9); n = len(t); k = np.clip(t / 0.12, 0, 1) * np.clip((1.75 - t) / 0.9, 0, 1)
    f = 150 * (1 + 0.5 * np.exp(-t * 3)) * (1 + lento(n, 18, 0.03)); fase = 2 * np.pi * np.cumsum(f) / SR
    x = np.sign(np.sin(fase)) * 0.35 * (0.6 + 0.4 * np.sin(2 * np.pi * 31 * t)) + 0.5 * np.sin(fase * 0.5) + color(n, (2800, 0.7, 1), (900, 0.6, 0.7)) * (0.55 + 0.45 * np.sign(np.sin(2 * np.pi * 27 * t)))
    return fundido(np.tanh(paso_bajo(x, 3) * k * 1.5 + cristales(t, n, 0.05, 1.2, 16, 0.16)), 0.004, 0.2)


def rayo():
    """El rayo del aguijón: carga subiendo, y luego un acorde de cristal que quema."""
    t = t_(5.2); n = len(t); u = np.clip(t / 1.4, 0, 1); f = 220 * 2 ** (u * 2.2); fase = 2 * np.pi * np.cumsum(f) / SR
    x = (np.sin(fase) + 0.4 * np.sin(1.5 * fase)) * u ** 2 * (t < 1.4) * 0.5
    v = desde(t, 1.4); k = (t > 1.4) * np.clip(v / 0.02, 0, 1) * np.clip((5.0 - t) / 0.35, 0, 1); vib = 1 + 0.004 * np.sin(2 * np.pi * 9 * t)
    x = x + k * (sum(np.sin(2 * np.pi * h * vib * t + 1.2 * np.sin(2 * np.pi * 55 * t)) * g for h, g in ((330, 0.34), (495, 0.26), (660, 0.22), (1320, 0.14), (1980, 0.09))) + color(n, (2100, 0.8, 1), (160, 0.7, 0.8)) * 0.5)
    return fundido(np.tanh(x * 1.1 + golpe(t, 1.4, 60, 6, 0.3) * 0.7), 0.01, 0.2)


def geodon():
    """Un gruñido de piedra: dos resoplidos graves con cascotes y un tintineo dentro."""
    t = t_(1.0); n = len(t); x = np.zeros(n)
    for t0, f0, k in ((0.02, 92, 1), (0.42, 74, 0.8)):
        u = desde(t, t0); e = (t > t0) * np.clip(u / 0.03, 0, 1) * np.exp(-u * 7); fase = 2 * np.pi * f0 * (u - 0.22 * u ** 2)
        x += e * k * (np.sign(np.sin(fase)) * 0.4 + np.sin(fase * 0.5) * 0.6 + color(n, (420, 0.7, 1)) * 0.8 * (0.6 + 0.4 * np.sin(2 * np.pi * 38 * t)))
    return fundido(np.tanh(paso_bajo(x, 4) * 1.6 + cristales(t, n, 0.05, 0.6, 6, 0.12)), 0.003, 0.15)


LISTA = {'tornado': (tornado, 160), 'ola': (ola, 160), 'terremoto': (terremoto, 160), 'crujido': (crujido, 40), 'alerta': (alerta, 32), 'estabilizador': (estabilizador, 32), 'generador_desastres': (generador, 64), 'tuneladora_motor': (motor, 32), 'tuneladora_broca': (broca, 48), 'escorpion': (escorpion, 48),
         'escorpion_rayo': (rayo, 48), 'geodon': (geodon, 20)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_planeta:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_planeta.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

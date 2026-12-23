"""Sonidos de Voltaje: Defensa, hechos con matemáticas como los de Voltaje (sonidos.py).

    python3 herramientas/sonidos/sonidos_defensa.py      (necesita numpy y ffmpeg)

Escribe assets/voltaje_defensa/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_defensa.py.
"""
import json
import os

import numpy as np

import sonidos as s
from sonidos import SR, barrido, fundido, marron, paso_alto, paso_bajo, ruido, t_

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'defensa', 'src', 'main', 'resources', 'assets', 'voltaje_defensa')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(2024)


def ametralladora():
    """Un disparo seco: chasquido, golpe grave y el casquillo que cae."""
    t = t_(0.28)
    x = paso_alto(ruido(len(t)), 5) * np.exp(-t * 90) * 1.1
    x += paso_bajo(ruido(len(t)), 14) * np.exp(-t * 32) * 1.3
    x += np.sin(2 * np.pi * (95 * t + 1.6 * (1 - np.exp(-t * 45)))) * np.exp(-t * 26) * 0.9
    i = int(0.13 * SR)
    c = t_(0.12)
    x[i:i + len(c)] += np.sin(2 * np.pi * 3900 * c) * np.exp(-c * 60) * 0.09
    return fundido(np.tanh(x * 1.6), 0, 0.04)


def criogenica():
    """Soplido helado con cristalitos."""
    t = t_(0.8)
    x = paso_alto(ruido(len(t)), 5) * np.exp(-t * 5) * 0.45
    x += paso_bajo(ruido(len(t)), 30) * np.exp(-t * 7) * 0.8
    x += barrido(1900, 700, 0.8) * np.exp(-t * 7) * 0.16
    for _ in range(12):
        i = int(s.rng.uniform(0.02, 0.6) * SR)
        c = t_(0.15)
        f = s.rng.uniform(2600, 5200)
        x[i:i + len(c)] += np.sin(2 * np.pi * f * c) * np.exp(-c * 45) * 0.12
    return fundido(x, 0.01, 0.15)


def lanzallamas():
    """Un segundo y pico de fuego a presión."""
    t = t_(1.2)
    x = marron(len(t)) * 0.9 + paso_bajo(ruido(len(t)), 9) * 0.8
    aire = paso_bajo(ruido(len(t)), 1500)
    x *= 1 + 5 * aire
    x += paso_alto(ruido(len(t)), 8) * 0.14
    return fundido(x, 0.12, 0.35)


def mortero():
    """El "tunc" hueco del tubo al disparar."""
    t = t_(0.9)
    x = np.sin(2 * np.pi * (62 * t + 3.2 * (1 - np.exp(-t * 28)))) * np.exp(-t * 9)
    x += np.sin(2 * np.pi * 185 * t) * np.exp(-t * 20) * 0.45
    x += paso_bajo(ruido(len(t)), 22) * np.exp(-t * 18) * 1.2
    x += paso_bajo(ruido(len(t)), 8) * np.exp(-t * 4.5) * 0.12
    return fundido(np.tanh(x * 1.4), 0.002, 0.2)


def misil():
    """Encendido y el silbido del cohete alejándose."""
    t = t_(1.5)
    e = np.minimum(1, t * 14) * np.exp(-np.maximum(0, t - 0.25) * 2.4)
    x = (marron(len(t)) * 0.9 + paso_alto(ruido(len(t)), 6) * 0.35) * e
    x += barrido(900, 260, 1.5) * e * 0.16
    x[:int(0.05 * SR)] += paso_alto(ruido(int(0.05 * SR)), 4) * np.exp(-t_(0.05) * 90)[:int(0.05 * SR)]
    return fundido(x, 0.005, 0.3)


def cuerno_oleada():
    """Cuerno de guerra: dos notas graves con mucho metal y algo de eco."""
    def nota(f, dur):
        t = t_(dur)
        vib = f * t + 0.35 * np.sin(2 * np.pi * 5.2 * t) * np.minimum(1, t)
        brillo = np.minimum(1, t * 3)
        y = sum(np.sin(2 * np.pi * k * vib) / k ** (1.9 - 0.8 * brillo) for k in range(1, 14))
        return fundido(y, 0.14, 0.3)
    x = np.zeros(int(4.6 * SR))
    a, b = nota(98, 1.1), nota(146.8, 2.3)
    x[:len(a)] += a
    x[int(0.95 * SR):int(0.95 * SR) + len(b)] += b * 1.1
    x += marron(len(x)) * 0.05 * (np.abs(x) > 0.05)
    for d, g in ((0.23, 0.35), (0.47, 0.22), (0.81, 0.13)):
        k = int(d * SR)
        x[k:] += x[:-k] * g
    return fundido(np.tanh(x * 0.8), 0.02, 0.6)


def nucleo_golpe():
    """Cristal golpeado: campana rota y grave."""
    t = t_(1.0)
    x = sum(np.sin(2 * np.pi * f * t) * np.exp(-t * d) * g for f, d, g in
            ((420, 5, 0.6), (631, 7, 0.45), (1130, 9, 0.35), (1787, 13, 0.25), (2643, 18, 0.18)))
    x += np.sin(2 * np.pi * 70 * t) * np.exp(-t * 14) * 0.9
    x += paso_alto(ruido(len(t)), 4) * np.exp(-t * 45) * 0.7
    return fundido(x, 0.001, 0.2)


def calambre():
    """Chispazo corto de alta tensión."""
    n = int(SR * 0.45)
    t = np.arange(n) / SR
    puertas = np.repeat(s.rng.uniform(0, 1, n // 160 + 1) > 0.4, 160)[:n]
    x = paso_alto(ruido(n), 5) * puertas * 0.9
    x += np.sign(np.sin(2 * np.pi * 100 * t)) * puertas * 0.35
    x += np.sin(2 * np.pi * 2200 * t) * puertas * 0.12
    return fundido(x * np.exp(-t * 6), 0.002, 0.08)


def mina_humo():
    """Clic y el bote soltando humo."""
    t = t_(1.8)
    x = paso_alto(ruido(len(t)), 4) * 0.5 * np.exp(-t * 1.8) + paso_bajo(ruido(len(t)), 16) * 0.5 * np.exp(-t * 2.2)
    x *= np.minimum(1, np.maximum(0, t - 0.06) * 18)
    c = t_(0.04)
    x[:len(c)] += np.sin(2 * np.pi * 1500 * c) * np.exp(-c * 130) * 0.8
    return fundido(x, 0.001, 0.4)


LISTA = {'ametralladora': (ametralladora, 40), 'criogenica': (criogenica, 24), 'lanzallamas': (lanzallamas, 24), 'mortero': (mortero, 64),
         'misil': (misil, 64), 'cuerno_oleada': (cuerno_oleada, 96), 'nucleo_golpe': (nucleo_golpe, 48), 'calambre': (calambre, 20),
         'mina_humo': (mina_humo, 24)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_defensa:{nombre}', 'attenuation_distance': dist}],
                      'subtitle': f'subtitles.voltaje_defensa.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

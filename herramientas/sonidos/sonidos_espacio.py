"""Sonidos de Voltaje: Espacio, hechos con matemáticas como los de Voltaje (sonidos.py).

    python3 herramientas/sonidos/sonidos_espacio.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_espacio/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_espacio.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, marron, paso_alto, paso_bajo, ruido, t_

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'espacio', 'src', 'main', 'resources', 'assets', 'voltaje_espacio')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(1969)


def despegue():
    """Diez segundos: las bombas que cogen velocidad y el vapor, el chispazo a los cuatro, y el rugido que se aleja."""
    t = t_(10)
    n = len(t)
    sube = np.clip(t / 3.6, 0, 1)
    bombas = np.sin(2 * np.pi * np.cumsum(60 + 340 * sube ** 2) / SR) * 0.16 * sube * np.clip((4.6 - t) * 1.6, 0, 1)
    vapor = paso_alto(ruido(n), 6) * 0.16 * np.clip(t * 2, 0, 1) * np.clip((4.2 - t) * 2, 0, 1) * (1 + 0.5 * np.sin(2 * np.pi * 0.8 * t))
    e = np.clip((t - 3.9) / 0.5, 0, 1) * np.clip((10 - t) / 4.2, 0, 1) ** 1.2
    fuego = marron(n) * 1.3 + paso_bajo(ruido(n), 5) * 0.7
    crep = (s.rng.uniform(0, 1, n) > 0.9965) * ruido(n) * 2.6
    fuego += np.convolve(crep, np.exp(-np.arange(420) / 85), mode='same')
    golpe = np.sin(2 * np.pi * (34 * t + 2.5 * (1 - np.exp(-np.clip(t - 4, 0, 9) * 6)))) * np.exp(-np.clip(t - 4, 0, 9) * 2.2) * (t > 4)
    return fundido(np.tanh(bombas + vapor + fuego * e + golpe * 0.9), 0.05, 0.4)


def en_bucle(f, dur, cruce=1.0):
    """Un sonido que se puede repetir sin que se note: el final se funde con el principio."""
    x = f(t_(dur + cruce))
    n, c = int(SR * dur), int(SR * cruce)
    k = np.linspace(0, 1, c)
    y = x[:n].copy()
    y[:c] = x[:c] * np.sqrt(k) + x[n:n + c] * np.sqrt(1 - k)
    return y


def motor_cohete():
    """Los motores a tope: grave, ronco y con crepitar."""
    def f(t):
        n = len(t)
        x = marron(n) * 1.2 + paso_bajo(ruido(n), 7) * 0.8 + paso_alto(ruido(n), 9) * 0.07
        crep = (s.rng.uniform(0, 1, n) > 0.997) * ruido(n) * 2
        x += np.convolve(crep, np.exp(-np.arange(300) / 60), mode='same')
        return np.tanh(x * (1 + 0.15 * np.sin(2 * np.pi * 11 * t)))
    return en_bucle(f, 4)


def aterrizaje():
    """El motor que se apaga, el golpe de las patas y el vapor."""
    t = t_(3.2)
    n = len(t)
    x = (marron(n) + paso_bajo(ruido(n), 6) * 0.5) * np.exp(-t * 4) * 0.9
    x += np.sin(2 * np.pi * (48 * t + 1.8 * (1 - np.exp(-t * 20)))) * np.exp(-t * 7) * 1.1
    for f, a in ((310, 0.16), (523, 0.1), (877, 0.07)):
        x += np.sin(2 * np.pi * f * t) * np.exp(-t * 9) * a
    for i, a in ((0.35, 0.5), (0.52, 0.35)):
        k = int(i * SR)
        c = t[:n - k]
        x[k:] += np.sin(2 * np.pi * (70 * c + (1 - np.exp(-c * 30)))) * np.exp(-c * 16) * a
    x += paso_alto(ruido(n), 7) * 0.3 * np.clip((t - 0.6) * 5, 0, 1) * np.exp(-np.clip(t - 0.7, 0, 9) * 1.7)
    return fundido(np.tanh(x), 0, 0.4)


def cuenta_cohete():
    """Un pitido de radio, con su eco."""
    t = t_(0.55)
    x = (np.sin(2 * np.pi * 740 * t) + 0.35 * np.sin(2 * np.pi * 1480 * t)) * (t < 0.16)
    x = paso_bajo(x, 3)
    y = x.copy()
    for k, a in ((0.11, 0.3), (0.22, 0.12)):
        i = int(k * SR)
        y[i:] += x[:len(x) - i] * a
    return fundido(y + paso_alto(ruido(len(t)), 8) * 0.03 * np.exp(-t * 6), 0.004, 0.1)


def aire():
    """Un soplido de aire a presión que se va cerrando."""
    t = t_(1.4)
    x = paso_alto(ruido(len(t)), 9) * 0.5 + paso_bajo(ruido(len(t)), 4) * 0.5
    x *= np.minimum(1, t * 14) * np.exp(-t * 2.6)
    x += np.sin(2 * np.pi * np.cumsum(900 - 300 * t) / SR) * 0.03 * np.exp(-t * 3)
    return fundido(x, 0.01, 0.3)


def poco_aire():
    """La alarma del casco: tres pitidos dobles."""
    t = t_(1.5)
    x = np.zeros(len(t))
    for i in range(3):
        for j, f in enumerate((1180, 880)):
            a = 0.46 * i + 0.13 * j
            m = (t >= a) & (t < a + 0.11)
            c = t[m] - a
            x[m] += (np.sin(2 * np.pi * f * c) + 0.25 * np.sign(np.sin(2 * np.pi * f * c))) * np.minimum(1, c * 200) * np.minimum(1, (0.11 - c) * 200)
    return fundido(paso_bajo(x, 2), 0, 0.1)


def gravedad():
    """Un zumbido hondo que da vueltas."""
    t = t_(4.4)
    x = sum(np.sin(2 * np.pi * f * t + 1.4 * np.sin(2 * np.pi * v * t)) * a for f, v, a in ((55, 0.5, 0.9), (82.5, 0.7, 0.5), (110.4, 1.1, 0.35), (221, 0.4, 0.12), (443, 0.9, 0.05)))
    x *= 0.75 + 0.25 * np.sin(2 * np.pi * 1.6 * t)
    return fundido(x + paso_bajo(ruido(len(t)), 40) * 0.4, 0.5, 0.6)


def helio():
    """El plasma: un coro agudo y suave con chisporroteo."""
    t = t_(3.4)
    x = sum(np.sin(2 * np.pi * f * t + 0.8 * np.sin(2 * np.pi * (0.6 + i * 0.23) * t)) / (i + 1.3) for i, f in enumerate((146.8, 220, 293.7, 440, 587.3)))
    chisp = (s.rng.uniform(0, 1, len(t)) > 0.9991) * 1.0
    x += np.convolve(chisp, np.exp(-np.arange(260) / 40), mode='same') * paso_alto(ruido(len(t)), 4) * 0.7
    x += paso_alto(ruido(len(t)), 5) * 0.05
    return fundido(x, 0.4, 0.5)


def meteorito():
    """El golpe contra el suelo: seco, muy grave, y las piedras que caen después."""
    t = t_(3.4)
    n = len(t)
    x = np.sin(2 * np.pi * (30 * t + 3.4 * (1 - np.exp(-t * 16)))) * np.exp(-t * 3.2) * 1.3
    x += marron(n) * np.exp(-t * 2.6) * 1.5 + paso_bajo(ruido(n), 4) * np.exp(-t * 13) * 1.2
    for _ in range(26):
        i = int(s.rng.uniform(0.35, 2.4) * SR)
        c = t_(0.12)
        f = s.rng.uniform(170, 620)
        x[i:i + len(c)] += (np.sin(2 * np.pi * f * c) * 0.5 + paso_bajo(ruido(len(c)), 6)) * np.exp(-c * 55) * s.rng.uniform(0.08, 0.3)
    return fundido(np.tanh(x * 1.3), 0, 0.5)


def compuerta():
    """La esclusa: el soplido del aire, las hojas que corren por su carril y el golpe del cierre."""
    t = t_(1.15)
    n = len(t)
    x = paso_alto(ruido(n), 7) * 0.34 * np.exp(-t * 9)
    corre = np.clip(t * 14, 0, 1) * np.clip((0.74 - t) * 16, 0, 1)
    f = 118 + 60 * np.sin(np.clip(t / 0.74, 0, 1) * np.pi)
    x += (np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.3 + np.sin(2 * np.pi * np.cumsum(f * 3.02) / SR) * 0.1 + paso_bajo(ruido(n), 9) * 0.45) * corre
    k = int(0.7 * SR)
    c = t[:n - k]
    x[k:] += (np.sin(2 * np.pi * (62 * c + 1.2 * (1 - np.exp(-c * 34)))) * 0.95 + paso_bajo(ruido(n - k), 5) * 0.4) * np.exp(-c * 15)
    x[k:] += np.sin(2 * np.pi * 417 * c) * np.exp(-c * 26) * 0.14
    return fundido(np.tanh(x * 1.2), 0.004, 0.12)


def propulsor():
    """Un chorrito de gas frío, corto y suave."""
    t = t_(0.8)
    n = len(t)
    x = (paso_alto(ruido(n), 5) * 0.4 + paso_bajo(ruido(n), 6) * 0.5) * np.minimum(1, t * 30) * np.exp(-t * 4.2)
    return fundido(x, 0.01, 0.25)


def rover():
    """Los seis motores eléctricos y las ruedas de malla, en bucle."""
    def f(t):
        n = len(t)
        x = sum(np.sin(2 * np.pi * g * t + 0.9 * np.sin(2 * np.pi * v * t)) * a for g, v, a in ((92, 0.5, 0.5), (185, 1, 0.28), (277, 1.5, 0.16), (554, 0.5, 0.05)))
        rueda = 0.6 + 0.4 * np.sin(2 * np.pi * 6 * t) ** 2
        return np.tanh((x + paso_bajo(ruido(n), 12) * 0.5 * rueda + paso_alto(ruido(n), 6) * 0.05 * rueda) * 0.9)
    return en_bucle(f, 2, 0.5)


def viento_marte():
    """El viento de Marte, en bucle: grave y ronco, con aullidos que suben y bajan y la arena que raspa."""
    def f(t):
        n = len(t)
        racha = 0.62 + 0.24 * np.sin(2 * np.pi * t / 8 * 2) + 0.14 * np.sin(2 * np.pi * t / 8 * 5 + 1)
        x = marron(n) * 1.15 * racha + paso_bajo(ruido(n), 10) * 0.5 * racha
        # los aullidos: un silbido con mucho aire, que se pasea entre dos notas
        aire_ = paso_bajo(ruido(n), 60)
        aire_ = aire_ / (np.abs(aire_).max() + 1e-9)
        for base, vaga, v, a in ((310, 90, 1, 0.2), (205, 45, 2, 0.24), (468, 130, 3, 0.08)):
            tono = base + vaga * np.sin(2 * np.pi * t / 8 * v + base)
            x += np.sin(2 * np.pi * np.cumsum(tono * (1 + 0.05 * aire_)) / SR) * a * np.clip(np.sin(2 * np.pi * t / 8 * v + base * 0.7) * 0.7 + 0.3, 0, 1) ** 2
        x += paso_alto(ruido(n), 6) * 0.1 * racha ** 2
        return np.tanh(x * 0.9)
    return en_bucle(f, 8, 1.5)


LISTA = {'despegue': (despegue, 96), 'motor_cohete': (motor_cohete, 80), 'aterrizaje': (aterrizaje, 48), 'cuenta_cohete': (cuenta_cohete, 32), 'aire': (aire, 16), 'poco_aire': (poco_aire, 16),
         'gravedad': (gravedad, 16), 'helio': (helio, 16), 'meteorito': (meteorito, 24), 'compuerta': (compuerta, 20), 'propulsor': (propulsor, 20), 'rover': (rover, 32),
         'viento_marte': (viento_marte, 16)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_espacio:{nombre}', 'attenuation_distance': dist}],
                      'subtitle': f'subtitles.voltaje_espacio.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

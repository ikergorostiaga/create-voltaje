"""Sonidos de Voltaje: Cromo, hechos con matemáticas como los de Voltaje (sonidos.py).

    python3 herramientas/sonidos/sonidos_cromo.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_cromo/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_cromo.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, marron, paso_alto, paso_bajo, ruido, t_

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cromo', 'src', 'main', 'resources', 'assets', 'voltaje_cromo')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(2077)


def fm(f, t, ratio=1.5, ind=2.0):
    """Un tono con otro dentro; f puede ser un número o una curva."""
    fase = 2 * np.pi * np.cumsum(np.broadcast_to(f, t.shape)) / SR
    return np.sin(fase + ind * np.sin(fase * ratio))


def desde(t, t0):
    return np.clip(t - t0, 0, 99)


def golpe(t, t0, f=70, cae=14, ruidoso=0.4):
    u = desde(t, t0)
    return (t > t0) * (np.sin(2 * np.pi * (f * u + f * 0.06 * (1 - np.exp(-u * 30)))) * np.exp(-u * cae) + ruido(len(t)) * ruidoso * np.exp(-u * cae * 6))


def metal(t, t0, f=1800, cae=9):
    """Un golpe de metal: varios tonos que no casan."""
    u = desde(t, t0)
    return (t > t0) * sum(a * np.sin(2 * np.pi * f * k * u) * np.exp(-u * cae * (0.7 + i * 0.35)) for i, (k, a) in enumerate(((1, 0.5), (1.483, 0.34), (2.31, 0.24), (3.17, 0.14))))


def servo(t, t0, dur, f0, f1):
    """Un motor pequeño que se mueve y se para."""
    u = np.clip((t - t0) / dur, 0, 1)
    env = np.clip(np.sin(np.pi * u) * 4, 0, 1) * (t > t0) * (t < t0 + dur)
    f = f0 + (f1 - f0) * np.sin(np.pi * u) ** 0.5
    return (np.sign(np.sin(2 * np.pi * np.cumsum(f) / SR)) * 0.25 + fm(f * 2.01, t, 2, 1.2) * 0.4) * env


def pitido(t, t0, f, dur=0.07):
    return np.sin(2 * np.pi * f * t) * ((t > t0) & (t < t0 + dur)) * np.clip((t0 + dur - t) * 60, 0, 1)


def operacion():
    """Cinco segundos: los brazos se colocan, el láser corta, el chasquido al encajar la pieza y el cromo que se enciende."""
    t = t_(5.2)
    n = len(t)
    x = servo(t, 0.05, 0.6, 190, 420) * 0.4 + servo(t, 0.75, 0.42, 260, 520) * 0.36 + servo(t, 1.25, 0.3, 330, 480) * 0.32
    corta = np.clip((t - 1.6) * 14, 0, 1) * np.clip((3.5 - t) * 14, 0, 1) * (0.55 + 0.45 * (np.sin(2 * np.pi * 2.6 * t) > -0.35))
    crep = (s.rng.uniform(0, 1, n) > 0.993) * ruido(n) * 2.2
    x += corta * (fm(118, t, 7.02, 3) * 0.2 + paso_alto(ruido(n), 5) * 0.16 + np.convolve(crep, np.exp(-np.arange(200) / 40), mode='same') * 0.5)
    x += servo(t, 3.5, 0.35, 420, 240) * 0.36 + golpe(t, 3.9, 84, 13) * 0.7 + metal(t, 3.9, 1500, 11) * 0.4 + metal(t, 4.0, 2300, 16) * 0.24
    sube = np.clip((t - 4.05) / 0.8, 0, 1)
    x += fm(140 + 620 * sube ** 2, t, 1.003, 1.2) * 0.3 * (t > 4.05) * np.clip((5.1 - t) * 3, 0, 1)
    for i, f in enumerate((880, 1318, 1760)):
        x += pitido(t, 4.6 + i * 0.11, f, 0.1) * 0.22
    return fundido(np.tanh(x), 0.01, 0.2)


def implante_encender():
    t = t_(0.5)
    x = fm(300 + 900 * np.clip(t / 0.16, 0, 1) ** 1.6, t, 1.5, 1.4) * np.exp(-t * 8) * 0.5 + pitido(t, 0.13, 1480, 0.2) * 0.3 * np.exp(-t * 5) + metal(t, 0.0, 2600, 30) * 0.3
    return fundido(np.tanh(x), 0.002, 0.1)


def implante_apagar():
    t = t_(0.5)
    x = fm(1100 * np.exp(-t * 6) + 130, t, 1.5, 1.4) * np.exp(-t * 7) * 0.55 + pitido(t, 0.02, 740, 0.12) * 0.24 + metal(t, 0.0, 1700, 30) * 0.3
    return fundido(np.tanh(x), 0.002, 0.1)


def arranque():
    """El cromo se despierta: un acorde que sube y los pitidos del sistema."""
    t = t_(1.9)
    n = len(t)
    k = np.clip(t / 1.0, 0, 1)
    x = sum(fm(f * (0.5 + 0.5 * k ** 0.6), t, r, 1.6 * (1 - k * 0.6)) * a for f, r, a in ((110, 2.0, 0.34), (220, 1.004, 0.26), (329.6, 1.5, 0.18), (440, 2.01, 0.12))) * np.clip(t * 5, 0, 1) * np.clip((1.9 - t) * 1.5, 0, 1)
    x += paso_alto(ruido(n), 5) * 0.12 * k ** 3 * np.exp(-desde(t, 1.0) * 9)
    for i, f in enumerate((988, 1319, 988, 1976)):
        x += pitido(t, 0.7 + i * 0.09, f, 0.06) * 0.2
    return fundido(np.tanh(x + golpe(t, 1.0, 62, 6, 0.1) * 0.6), 0.02, 0.4)


def camuflaje():
    """La luz se dobla alrededor: un silbido que se hunde con chispas de cristal."""
    t = t_(1.1)
    n = len(t)
    x = fm(1500 * np.exp(-t * 3.2) + 90, t, 0.5, 2.4) * np.exp(-t * 2.6) * 0.42 + paso_alto(paso_bajo(ruido(n), 4), 7) * np.clip(t * 9, 0, 1) * np.exp(-t * 4) * 0.7
    for i in range(9):
        x += metal(t, 0.05 + i * 0.075, 3000 + 700 * s.rng.uniform(-1, 1), 26) * 0.12
    return fundido(np.tanh(x), 0.004, 0.25)


def camuflaje_fin():
    t = t_(0.9)
    n = len(t)
    x = fm(110 + 1500 * (t / 0.9) ** 2, t, 0.5, 2.4) * np.clip(t * 5, 0, 1) * np.clip((0.75 - t) * 6, 0, 1) * 0.42 + paso_alto(ruido(n), 6) * 0.3 * (t / 0.9) ** 2 * np.clip((0.75 - t) * 12, 0, 1)
    crep = (s.rng.uniform(0, 1, n) > 0.994) * ruido(n) * 2 * np.exp(-t * 3)
    return fundido(np.tanh(x + np.convolve(crep, np.exp(-np.arange(200) / 40), mode='same') * 0.4 + metal(t, 0.72, 2400, 22) * 0.4), 0.004, 0.1)


def supersalto():
    """La descarga de los pistones y el aire que se queda atrás."""
    t = t_(1.3)
    n = len(t)
    aire = paso_bajo(ruido(n), 5) * np.clip(t * 20, 0, 1) * np.exp(-t * 3.2) * 1.1
    x = golpe(t, 0.0, 54, 7, 0.8) + fm(90 + 700 * np.clip(t / 0.35, 0, 1), t, 1.01, 2) * np.exp(-t * 6) * 0.45 + aire + metal(t, 0.01, 900, 14) * 0.4
    return fundido(np.tanh(x * 1.2), 0.001, 0.3)


def caida_titanio():
    """Dos piernas de titanio que se clavan en el suelo y los amortiguadores que sueltan aire."""
    t = t_(1.2)
    n = len(t)
    x = golpe(t, 0.0, 46, 8, 1.0) * 1.2 + metal(t, 0.0, 620, 9) * 0.55 + metal(t, 0.03, 940, 13) * 0.3
    x += paso_alto(ruido(n), 5) * 0.34 * np.clip((t - 0.14) * 20, 0, 1) * np.exp(-desde(t, 0.14) * 5) + servo(t, 0.16, 0.34, 260, 170) * 0.22
    return fundido(np.tanh(x * 1.2), 0.001, 0.25)


def segundo_corazon():
    """Un latido, el pitido plano, la descarga y el corazón que vuelve cada vez más deprisa."""
    t = t_(3.0)
    n = len(t)
    x = golpe(t, 0.0, 48, 11, 0.1) * 0.8 + golpe(t, 0.2, 42, 13, 0.1) * 0.6 + np.sin(2 * np.pi * 960 * t) * ((t > 0.35) & (t < 0.95)) * 0.16
    u = desde(t, 0.98)
    crep = (s.rng.uniform(0, 1, n) > 0.988) * ruido(n) * 2.4 * np.exp(-u * 4) * (t > 0.98)
    x += (t > 0.98) * (fm(1200 * np.exp(-u * 7) + 60, t, 1.41, 3) * np.exp(-u * 5) + ruido(n) * np.exp(-u * 18)) * 0.8 + np.convolve(crep, np.exp(-np.arange(200) / 40), mode='same') * 0.5
    for t0, k in ((1.5, 0.7), (1.68, 0.5), (2.02, 0.85), (2.18, 0.6), (2.46, 1), (2.6, 0.7)):
        x += golpe(t, t0, 50, 12, 0.12) * k
    x += fm(110 + 330 * np.clip((t - 1.4) / 1.2, 0, 1), t, 1.5, 1) * 0.16 * np.clip((t - 1.4) * 2, 0, 1) * np.clip((3 - t) * 2.5, 0, 1)
    return fundido(np.tanh(x), 0.002, 0.2)


def golpe_placa():
    t = t_(0.55)
    x = metal(t, 0.0, 1350, 13) * 0.8 + golpe(t, 0, 130, 26, 0.7) * 0.6 + metal(t, 0.012, 3100, 24) * 0.25
    return fundido(np.tanh(x * 1.2), 0.001, 0.12)


def zoom():
    """El motorcito de una lente."""
    t = t_(0.26)
    x = servo(t, 0.0, 0.2, 620, 1150) * 0.6 + metal(t, 0.19, 3600, 60) * 0.4
    return fundido(np.tanh(x), 0.004, 0.03)


def digestor():
    """Un gorgoteo con motor: la comida que baja y se tritura."""
    t = t_(1.0)
    n = len(t)
    x = servo(t, 0.0, 0.7, 90, 150) * 0.34 + paso_bajo(ruido(n), 9) * (0.5 + 0.5 * np.sin(2 * np.pi * 9 * t)) * np.exp(-t * 3) * 0.6
    for i in range(7):
        t0 = 0.08 + i * 0.11 + s.rng.uniform(-0.02, 0.02)
        u = desde(t, t0)
        x += (t > t0) * np.sin(2 * np.pi * (170 + 60 * (i % 3)) * u * (1 + u * 5)) * np.exp(-u * 26) * 0.5
    return fundido(np.tanh(x + pitido(t, 0.82, 1175, 0.1) * 0.24), 0.004, 0.08)


def inyector():
    """El pinchazo, la carga que entra y el clic."""
    t = t_(0.95)
    n = len(t)
    k = np.clip((t - 0.07) / 0.6, 0, 1)
    x = paso_alto(ruido(n), 6) * np.exp(-t * 28) * 0.8 + (fm(160 + 900 * k, t, 2, 1.8) * 0.36 + paso_alto(ruido(n), 7) * 0.2) * (k > 0) * np.clip((0.7 - t) * 14, 0, 1)
    return fundido(np.tanh(x + metal(t, 0.72, 2100, 26) * 0.5 + golpe(t, 0.72, 150, 30) * 0.3), 0.002, 0.08)


LISTA = {'operacion': (operacion, 24), 'implante_encender': (implante_encender, 12), 'implante_apagar': (implante_apagar, 12), 'arranque': (arranque, 20), 'camuflaje': (camuflaje, 16), 'camuflaje_fin': (camuflaje_fin, 16),
         'supersalto': (supersalto, 32), 'caida_titanio': (caida_titanio, 32), 'segundo_corazon': (segundo_corazon, 32), 'golpe_placa': (golpe_placa, 20), 'zoom': (zoom, 8), 'digestor': (digestor, 12), 'inyector': (inyector, 12)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_cromo:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_cromo.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

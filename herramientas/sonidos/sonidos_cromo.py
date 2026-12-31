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


def silba(t, t0, dur, f0, f1, res=0.6):
    """Aire que se corta: ruido con un tono dentro que sube y baja."""
    u = np.clip((t - t0) / dur, 0, 1)
    env = np.sin(np.pi * u) ** 1.5 * (t > t0) * (t < t0 + dur)
    return (paso_alto(paso_bajo(ruido(len(t)), 3), 5) * 0.9 + fm(f0 + (f1 - f0) * u, t, 1.01, 1.5) * res * 0.4) * env


def chispa(t, prob, cae):
    n = len(t)
    c = (s.rng.uniform(0, 1, n) > prob) * ruido(n) * 2.2
    return np.convolve(c, np.exp(-np.arange(200) / 40), mode='same') * np.exp(-t * cae)


def cuchillas():
    """Un tajo: el aire que se abre y la hoja que canta."""
    t = t_(0.55)
    x = silba(t, 0, 0.2, 2600, 900, 0.8) * 1.1 + metal(t, 0.06, 3300, 11) * 0.35 + metal(t, 0.07, 4700, 15) * 0.18
    return fundido(np.tanh(x * 1.2), 0.001, 0.12)


def cuchillas_salir():
    """Las hojas que se despliegan: motor, dos chasquidos y el filo."""
    t = t_(0.8)
    x = servo(t, 0, 0.16, 300, 900) * 0.45 + metal(t, 0.12, 1900, 18) * 0.6 + metal(t, 0.2, 2800, 9) * 0.5 + golpe(t, 0.12, 180, 30) * 0.4 + silba(t, 0.12, 0.2, 1400, 4200, 1) * 0.6
    return fundido(np.tanh(x), 0.002, 0.2)


def gorila():
    """Un puñetazo de media tonelada."""
    t = t_(0.8)
    x = golpe(t, 0, 58, 11, 1.1) * 1.3 + metal(t, 0, 480, 12) * 0.5 + paso_alto(ruido(len(t)), 5) * 0.3 * np.clip((t - 0.1) * 20, 0, 1) * np.exp(-desde(t, 0.1) * 9)
    return fundido(np.tanh(x * 1.3), 0.001, 0.2)


def gorila_suelo():
    t = t_(1.8)
    n = len(t)
    x = golpe(t, 0, 38, 4.5, 1.2) * 1.4 + golpe(t, 0.03, 62, 7, 0.8) * 0.7 + paso_bajo(marron(n), 2) * 1.6 * np.exp(-t * 2.6) + metal(t, 0, 330, 7) * 0.4
    for i in range(12):
        x += golpe(t, 0.15 + i * 0.08 + s.rng.uniform(0, 0.05), 190 + 90 * s.rng.uniform(), 40, 0.9) * 0.24 * (1 - i / 14)
    return fundido(np.tanh(x * 1.2), 0.001, 0.4)


def latigo():
    """El zumbido del hilo que se enrosca y el chasquido de la punta."""
    t = t_(0.75)
    n = len(t)
    x = silba(t, 0, 0.24, 300, 1900, 1.2) * 0.8 + (t > 0.2) * (ruido(n) * np.exp(-desde(t, 0.2) * 60) * 1.3 + fm(2300 * np.exp(-desde(t, 0.2) * 14) + 120, t, 1.41, 3) * np.exp(-desde(t, 0.2) * 9) * 0.6)
    return fundido(np.tanh(x + chispa(t, 0.99, 4) * 0.5 + fm(110, t, 3.01, 2) * 0.12 * np.exp(-t * 4)), 0.003, 0.15)


def misil_brazo():
    t = t_(0.9)
    n = len(t)
    x = golpe(t, 0, 120, 20, 0.9) * 0.7 + paso_bajo(paso_alto(ruido(n), 4), 3) * np.clip(t * 30, 0, 1) * np.exp(-t * 4.5) * 1.3 + fm(700 * np.exp(-t * 3) + 160, t, 1.5, 2) * np.exp(-t * 6) * 0.25
    return fundido(np.tanh(x * 1.1), 0.001, 0.25)


def misil_brazo_estalla():
    t = t_(1.2)
    n = len(t)
    x = golpe(t, 0, 66, 7, 1.4) * 1.2 + paso_bajo(ruido(n), 6) * np.exp(-t * 6) * 1.5 + paso_bajo(marron(n), 2) * np.exp(-t * 3.4) * 1.1 + chispa(t, 0.996, 3) * 0.3
    return fundido(np.tanh(x * 1.3), 0.001, 0.35)


def camara_lenta():
    """El mundo se frena: todo se hunde de tono y queda un latido grave."""
    t = t_(2.2)
    n = len(t)
    f = 60 + 1500 * np.exp(-t * 3.4)
    x = fm(f, t, 0.5, 2.2) * 0.4 * np.exp(-t * 1.1) + fm(f * 1.5, t, 1.01, 1) * 0.2 * np.exp(-t * 2) + paso_alto(ruido(n), 5) * 0.4 * np.exp(-t * 7) + metal(t, 0, 2400, 5) * 0.25
    for t0 in (0.75, 1.35):
        x += golpe(t, t0, 44, 9, 0.08) * 0.9 + golpe(t, t0 + 0.17, 40, 11, 0.05) * 0.6
    return fundido(np.tanh(x * 1.1), 0.004, 0.5)


def camara_lenta_fin():
    t = t_(1.0)
    k = np.clip(t / 0.7, 0, 1)
    x = fm(70 + 1500 * k ** 2.4, t, 0.5, 2.2) * 0.4 * np.clip(t * 6, 0, 1) * np.clip((0.75 - t) * 9, 0, 1) + paso_alto(ruido(len(t)), 5) * 0.35 * k ** 4 * np.clip((0.75 - t) * 14, 0, 1) + golpe(t, 0.72, 70, 14, 0.3) * 0.6
    return fundido(np.tanh(x * 1.1), 0.01, 0.15)


def berserker():
    """Un rugido con motor dentro."""
    t = t_(1.9)
    n = len(t)
    f = 78 + 46 * np.sin(np.pi * np.clip(t / 1.4, 0, 1)) + 5 * np.sin(2 * np.pi * 23 * t)
    env = np.clip(t * 9, 0, 1) * np.clip((1.7 - t) * 2.2, 0, 1)
    x = (fm(f, t, 1.0, 4) * 0.5 + fm(f * 2.02, t, 1.5, 3) * 0.3 + paso_bajo(ruido(n), 4) * 0.7 * (0.6 + 0.4 * np.sin(2 * np.pi * 27 * t))) * env
    return fundido(np.tanh(x * 1.7 + golpe(t, 0, 52, 6, 0.6) + golpe(t, 1.2, 46, 9, 0.1) * 0.7), 0.004, 0.25)


def hackeo():
    """Datos que suben: pitidos rápidos sin orden, cada vez más agudos."""
    t = t_(1.3)
    x = fm(170, t, 2.01, 1.5) * 0.1 * np.clip((1.2 - t) * 6, 0, 1)
    for i in range(26):
        x += np.sign(pitido(t, i * 0.046, 500 + i * 38 + 700 * s.rng.uniform(), 0.034)) * 0.13
    return fundido(np.tanh(x), 0.004, 0.08)


def hackeado():
    t = t_(0.95)
    x = sum(pitido(t, i * 0.075, f, 0.07) for i, f in enumerate((1046, 1568, 2093))) * 0.3 + (t > 0.24) * (fm(1300 * np.exp(-desde(t, 0.24) * 7) + 90, t, 1.41, 4) * np.exp(-desde(t, 0.24) * 6) * 0.6)
    return fundido(np.tanh(x + chispa(t, 0.992, 3) * 0.5 * (t > 0.24)), 0.003, 0.15)


def hackeo_fallo():
    t = t_(0.6)
    x = np.sign(pitido(t, 0, 320, 0.13)) * 0.3 + np.sign(pitido(t, 0.18, 210, 0.24)) * 0.32 + chispa(t, 0.994, 5) * 0.4
    return fundido(np.tanh(x), 0.003, 0.1)


def psicosis():
    """Todo a la vez: el grito, las interferencias y un corazón desbocado."""
    t = t_(2.4)
    n = len(t)
    rota = np.repeat(s.rng.uniform(0, 1, n // 900 + 1), 900)[:n]
    x = fm(320 + 900 * rota, t, 1.41, 5) * 0.32 * (rota > 0.35) + paso_alto(ruido(n), 4) * 0.4 * (rota > 0.6) + fm(66, t, 1.0, 5) * 0.35
    x *= np.clip(t * 12, 0, 1) * np.clip((2.3 - t) * 1.4, 0, 1)
    for i in range(6):
        x += golpe(t, 0.1 + i * 0.36, 48, 11, 0.1) * 0.8
    return fundido(np.tanh(x * 1.2), 0.002, 0.3)


def glitch():
    t = t_(0.5)
    n = len(t)
    rota = np.repeat(s.rng.uniform(0, 1, n // 700 + 1), 700)[:n]
    x = np.sign(np.sin(2 * np.pi * np.cumsum(200 + 2400 * rota) / SR)) * 0.3 * (rota > 0.4) + paso_alto(ruido(n), 4) * 0.5 * (rota < 0.25)
    return fundido(np.tanh(x * np.exp(-t * 3)), 0.002, 0.08)


def susurro():
    """Una voz que no dice nada, del revés."""
    t = t_(1.7)
    n = len(t)
    silabas = sum(np.exp(-((t - c) / a) ** 2) for c, a in ((0.2, 0.09), (0.42, 0.07), (0.62, 0.11), (0.95, 0.08), (1.12, 0.06), (1.35, 0.12)))
    r = ruido(n)
    x = (paso_alto(paso_bajo(r, 3), 6) + 0.6 * paso_alto(paso_bajo(r, 7), 12) * np.sin(2 * np.pi * 5 * t)) * silabas * 1.3
    x = x + 0.4 * np.roll(x, int(0.13 * SR)) + fm(52, t, 1.01, 2) * 0.12 * np.clip((1.6 - t) * 2, 0, 1)
    return fundido(np.tanh(x[::-1]), 0.05, 0.3)


def inhibidor():
    """El pinchazo, un suspiro y un acorde tranquilo."""
    t = t_(1.8)
    n = len(t)
    x = paso_alto(ruido(n), 6) * np.exp(-t * 26) * 0.8 + paso_bajo(ruido(n), 6) * 0.5 * np.exp(-((t - 0.45) / 0.2) ** 2)
    x += sum(np.sin(2 * np.pi * f * t) * a for f, a in ((196, 0.2), (246.9, 0.16), (293.7, 0.14), (392, 0.1))) * np.clip((t - 0.3) * 2, 0, 1) * np.exp(-desde(t, 0.8) * 2.4)
    return fundido(np.tanh(x), 0.002, 0.4)


def pistola_inteligente():
    """Un disparo de energía: chasquido seco, un silbido que cae y la bobina que se recarga."""
    t = t_(0.42)
    n = len(t)
    x = golpe(t, 0, 150, 26, 1) * 0.9 + fm(2600 * np.exp(-t * 22) + 260, t, 1.5, 3) * np.exp(-t * 13) * 0.8 + paso_alto(ruido(n), 5) * np.exp(-t * 34) * 0.7
    x += fm(500 + 1500 * t, t, 2, 0.8) * 0.09 * np.clip((t - 0.1) * 20, 0, 1) * np.exp(-desde(t, 0.25) * 18)
    return fundido(np.tanh(x * 1.2), 0.001, 0.08)


def katana():
    """La estocada: el aire que se parte en dos y el acero que se queda cantando."""
    t = t_(1.1)
    x = silba(t, 0, 0.3, 900, 3800, 1.1) * 1.2 + metal(t, 0.12, 4100, 5) * 0.4 + metal(t, 0.13, 5230, 7) * 0.2 + fm(180, t, 2.01, 2) * 0.18 * np.exp(-t * 6)
    return fundido(np.tanh(x * 1.1), 0.001, 0.3)


def moto_arranca():
    """Se enciende: un golpe grave, los condensadores que suben y el ronroneo."""
    t = t_(1.5)
    f = 70 + 260 * (1 - np.exp(-t * 3)) + 60 * np.exp(-((t - 0.5) / 0.15) ** 2)
    x = golpe(t, 0, 60, 12, 0.6) * 0.7 + fm(f, t, 2, 1.6) * 0.45 * np.clip(t * 6, 0, 1) * np.exp(-desde(t, 0.7) * 2.2) + fm(f * 6, t, 1.5, 0.6) * 0.1 * np.clip(t * 4, 0, 1) * np.exp(-desde(t, 0.6) * 3) + pitido(t, 0.1, 1250, 0.05) * 0.2 + pitido(t, 0.2, 1870, 0.08) * 0.2
    return fundido(np.tanh(x), 0.002, 0.35)


def moto_motor():
    """El motor en bucle: solo tonos que dan vueltas enteras en dos segundos, para que no se note el corte."""
    t = t_(2.0)
    x = np.zeros(len(t))
    for f, a in ((82, 0.42), (164, 0.3), (246.5, 0.2), (328, 0.16), (656.5, 0.1), (985, 0.06), (1312.5, 0.05), (1970, 0.03)):
        x += a * np.sin(2 * np.pi * f * t + 0.8 * np.sin(2 * np.pi * 41 * t) + 0.5 * np.sin(2 * np.pi * 3 * t))
    x *= 1 + 0.16 * np.sin(2 * np.pi * 12.5 * t)
    return np.tanh(x * 1.3) * 0.75


def moto_turbo():
    """El turbo: una succión y el empujón."""
    t = t_(1.6)
    n = len(t)
    x = paso_alto(paso_bajo(ruido(n), 4), 4) * np.clip(t * 5, 0, 1) ** 2 * np.exp(-desde(t, 0.2) * 2.6) * 1.1 + golpe(t, 0.2, 48, 5, 0.8) * 1.1
    x += fm(200 + 1100 * (1 - np.exp(-desde(t, 0.15) * 4)), t, 1.5, 2) * 0.32 * np.clip(t * 6, 0, 1) * np.exp(-desde(t, 0.3) * 2.8) + chispa(t, 0.994, 2) * 0.3
    return fundido(np.tanh(x * 1.1), 0.004, 0.4)


NUEVOS = {'cuchillas': (cuchillas, 20), 'cuchillas_salir': (cuchillas_salir, 16), 'gorila': (gorila, 24), 'gorila_suelo': (gorila_suelo, 40), 'latigo': (latigo, 24), 'misil_brazo': (misil_brazo, 32), 'misil_brazo_estalla': (misil_brazo_estalla, 40),
          'camara_lenta': (camara_lenta, 24), 'camara_lenta_fin': (camara_lenta_fin, 24), 'berserker': (berserker, 32), 'hackeo': (hackeo, 16), 'hackeado': (hackeado, 16), 'hackeo_fallo': (hackeo_fallo, 12),
          'psicosis': (psicosis, 24), 'glitch': (glitch, 12), 'susurro': (susurro, 8), 'inhibidor': (inhibidor, 12),
          'pistola_inteligente': (pistola_inteligente, 32), 'katana': (katana, 24), 'moto_arranca': (moto_arranca, 24), 'moto_motor': (moto_motor, 40), 'moto_turbo': (moto_turbo, 48)}
LISTA = {'operacion': (operacion, 24), 'implante_encender': (implante_encender, 12), 'implante_apagar': (implante_apagar, 12), 'arranque': (arranque, 20), 'camuflaje': (camuflaje, 16), 'camuflaje_fin': (camuflaje_fin, 16),
         'supersalto': (supersalto, 32), 'caida_titanio': (caida_titanio, 32), 'segundo_corazon': (segundo_corazon, 32), 'golpe_placa': (golpe_placa, 20), 'zoom': (zoom, 8), 'digestor': (digestor, 12), 'inyector': (inyector, 12), **NUEVOS}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_cromo:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_cromo.{nombre}'}
    # los de la ciudad los escribe sonidos_ciudad.py; aquí solo se apuntan
    from sonidos_ciudad import CIUDAD
    for nombre, (_, dist) in CIUDAD.items():
        js[nombre] = {'sounds': [{'name': f'voltaje_cromo:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_cromo.{nombre}'}
    from sonidos_ciber import CIBER
    for nombre, (_, dist) in CIBER.items():
        js[nombre] = {'sounds': [{'name': f'voltaje_cromo:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_cromo.{nombre}'}
    for nombre in ('musica_ciudad', 'musica_ciber'):
        js[nombre] = {'sounds': [{'name': f'voltaje_cromo:{nombre}', 'stream': True}]}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(js))

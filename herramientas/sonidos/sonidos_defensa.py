"""Sonidos de Voltaje: Defensa, hechos con matemáticas como los de Voltaje (sonidos.py).

    python3 herramientas/sonidos/sonidos_defensa.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_defensa/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_defensa.py.
"""
import json
import os
import sys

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


def francotiradora():
    """Latigazo de rifle grande y el eco que vuelve."""
    t = t_(1.6)
    x = paso_alto(ruido(len(t)), 4) * np.exp(-t * 70) * 1.4 + paso_bajo(ruido(len(t)), 10) * np.exp(-t * 20) * 1.5
    x += np.sin(2 * np.pi * (58 * t + 2.4 * (1 - np.exp(-t * 40)))) * np.exp(-t * 14) * 1.1
    for d, g in ((0.19, 0.28), (0.41, 0.17), (0.7, 0.09)):
        k = int(d * SR)
        x[k:] += paso_bajo(x[:-k], 14) * g * 1.6
    return fundido(np.tanh(x * 1.5), 0, 0.4)


def sonica():
    """Golpe grave que sube y baja, como un altavoz enorme."""
    t = t_(0.9)
    f = 48 + 70 * np.exp(-t * 7)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 4.5) * 1.2
    x += np.sin(2 * np.pi * np.cumsum(f * 3.01) / SR) * np.exp(-t * 8) * 0.4
    x *= 1 + 0.35 * np.sin(2 * np.pi * 23 * t)
    x += paso_bajo(ruido(len(t)), 40) * np.exp(-t * 10) * 0.6
    return fundido(np.tanh(x * 1.5), 0.004, 0.2)


def reparadora():
    """Zumbido dulce con tres notas que suben."""
    x = np.zeros(int(0.7 * SR))
    for i, f in enumerate((660, 880, 1320)):
        c = t_(0.35)
        k = int(i * 0.09 * SR)
        x[k:k + len(c)] += (np.sin(2 * np.pi * f * c) + 0.3 * np.sin(4 * np.pi * f * c)) * np.exp(-c * 11) * 0.4
    t = t_(0.7)
    x += np.sin(2 * np.pi * (220 * t + 0.6 * np.sin(2 * np.pi * 14 * t))) * np.exp(-t * 4) * 0.25
    return fundido(x, 0.005, 0.15)


def tripulada():
    """Cañón automático: más grave que la ametralladora."""
    t = t_(0.32)
    x = paso_alto(ruido(len(t)), 7) * np.exp(-t * 80) * 0.9 + paso_bajo(ruido(len(t)), 20) * np.exp(-t * 26) * 1.6
    x += np.sin(2 * np.pi * (72 * t + 1.9 * (1 - np.exp(-t * 50)))) * np.exp(-t * 19) * 1.2
    return fundido(np.tanh(x * 1.7), 0, 0.05)


def canon_pesado():
    """Un estampido enorme que se queda rodando."""
    t = t_(2.6)
    x = np.sin(2 * np.pi * (34 * t + 4.5 * (1 - np.exp(-t * 18)))) * np.exp(-t * 4) * 1.5
    x += paso_bajo(ruido(len(t)), 9) * np.exp(-t * 15) * 1.6
    x += paso_bajo(marron(len(t)), 30) * np.exp(-t * 1.8) * 1.1
    c = t_(0.5)
    k = int(0.55 * SR)                       # el cerrojo que se abre
    x[k:k + len(c)] += (np.sin(2 * np.pi * 610 * c) + np.sin(2 * np.pi * 947 * c) * 0.7) * np.exp(-c * 22) * 0.12
    return fundido(np.tanh(x * 1.6), 0, 0.7)


def orbital_carga():
    """Tres segundos de carga: un zumbido que sube, pitidos cada vez más seguidos y un silencio justo antes del golpe."""
    n = 3.0
    t = t_(n)
    f = t / n
    sube = f ** 1.5
    fase = 2 * np.pi * np.cumsum(60 + 900 * f ** 3) / SR
    x = (np.sin(fase) + 0.5 * np.sin(2.01 * fase) + 0.3 * np.sin(3.02 * fase)) * sube * 0.45
    x += np.sin(2 * np.pi * 45 * t + 3 * np.sin(2 * np.pi * 7 * t)) * f * 0.5
    x += paso_alto(ruido(len(t)), 7) * sube * 0.16
    p, i = 0.05, 0
    while p < n - 0.25:
        k = int(p * SR)
        c = t_(0.07)
        x[k:k + len(c)] += np.sin(2 * np.pi * (1250 + 60 * i) * c) * np.exp(-c * 40) * 0.5
        p += max(0.07, 0.42 * (1 - p / n))
        i += 1
    x *= np.minimum(1, np.maximum(0, (n - 0.1 - t) * 30))
    return fundido(np.tanh(x * 1.2), 0.05, 0.02)


def rayo_orbital():
    """El golpe, muy grave, y cinco segundos de columna de plasma rugiendo que se apaga de repente."""
    t = t_(6.6)
    golpe = np.sin(2 * np.pi * (34 * t + 9 * (1 - np.exp(-t * 9)))) * np.exp(-t * 1.6) * 1.7
    golpe += paso_bajo(ruido(len(t)), 10) * np.exp(-t * 5) * 2.2 + paso_alto(ruido(len(t)), 4) * np.exp(-t * 26) * 0.9
    e = np.minimum(1, t * 20) * np.where(t < 5.0, 1, np.exp(-(t - 5.0) * 4.5))
    rugido = marron(len(t)) * 1.5 + paso_bajo(ruido(len(t)), 5) * 0.7
    rugido *= 0.75 + 0.25 * np.sin(2 * np.pi * 11 * t + 2 * np.sin(2 * np.pi * 1.7 * t))
    zumba = np.sin(2 * np.pi * 55 * t + 3 * np.sin(2 * np.pi * 27.5 * t)) * 0.55 + np.sin(2 * np.pi * 110.6 * t) * 0.25
    chispas = paso_alto(ruido(len(t)), 5) * (np.repeat(s.rng.uniform(0, 1, len(t) // 220 + 1), 220)[:len(t)] > 0.8) * 0.4
    x = golpe + (rugido + zumba + chispas) * e * 0.8
    # al apagarse, un silbido que cae
    k = int(5.0 * SR)
    c = t[k:] - 5.0
    x[k:] += np.sin(2 * np.pi * np.cumsum(900 * np.exp(-c * 3) + 60) / SR) * np.exp(-c * 3.5) * 0.35
    return fundido(np.tanh(x * 1.25), 0.001, 0.5)


def campo_energia():
    """Se enciende el campo: zumbido que sube y se queda."""
    t = t_(1.0)
    f = 90 + 160 * (1 - np.exp(-t * 6))
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * fase) / k for k in (1, 2, 3, 5, 7)) * np.exp(-t * 3.2) * 0.6
    x += paso_alto(ruido(len(t)), 5) * np.exp(-t * 12) * 0.3
    return fundido(x, 0.02, 0.25)


def porton():
    """Motor pesado, cadena y el golpe del final."""
    t = t_(1.7)
    x = marron(len(t)) * 0.5 + np.sign(np.sin(2 * np.pi * 47 * t)) * 0.12
    x += np.sin(2 * np.pi * (118 * t + 0.5 * np.sin(2 * np.pi * 9 * t))) * 0.25
    x *= np.minimum(1, t * 8) * (t < 1.35)
    for i in range(12):                      # eslabones
        k = int((0.06 + i * 0.105) * SR)
        c = t_(0.06)
        x[k:k + len(c)] += np.sin(2 * np.pi * (1250 + 90 * (i % 3)) * c) * np.exp(-c * 85) * 0.35
    k = int(1.33 * SR)
    c = t_(0.35)
    x[k:k + len(c)] += np.sin(2 * np.pi * 64 * c) * np.exp(-c * 16) * 1.3 + paso_bajo(ruido(len(c)), 18) * np.exp(-c * 25)
    return fundido(np.tanh(x * 1.3), 0.01, 0.1)


def pinchos():
    """Chas: metal que sale de golpe."""
    t = t_(0.5)
    x = paso_alto(ruido(len(t)), 5) * np.exp(-t * 32) * 0.8
    x += sum(np.sin(2 * np.pi * f * t) * np.exp(-t * d) * g for f, d, g in ((2350, 16, 0.4), (3730, 22, 0.3), (5210, 28, 0.2)))
    x += np.sin(2 * np.pi * 130 * t) * np.exp(-t * 30) * 0.8
    return fundido(x, 0, 0.1)


def dron_laser():
    """Piu corto."""
    t = t_(0.25)
    f = 2600 * np.exp(-t * 9) + 300
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 12) * 0.8
    return fundido(x + paso_alto(ruido(len(t)), 5) * np.exp(-t * 60) * 0.3, 0.001, 0.04)


def taladro():
    """Un mordisco del taladro en la pared."""
    t = t_(0.6)
    e = np.minimum(1, t * 25) * np.exp(-t * 3)
    x = np.sign(np.sin(2 * np.pi * (145 * t + 0.8 * np.sin(2 * np.pi * 21 * t)))) * 0.3 * e
    x += paso_bajo(ruido(len(t)), 6) * (0.6 + 0.6 * np.sign(np.sin(2 * np.pi * 38 * t))) * e * 0.8
    return fundido(x, 0.01, 0.12)


def burbuja():
    """Un golpe que rebota en la burbuja del Escudero."""
    t = t_(0.5)
    f = 380 + 520 * np.exp(-t * 18)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR + 1.8 * np.sin(2 * np.pi * 190 * t)) * np.exp(-t * 9) * 0.7
    return fundido(x + paso_alto(ruido(len(t)), 4) * np.exp(-t * 50) * 0.35, 0.001, 0.12)


def bomba_cae():
    """El silbido de una bomba que cae."""
    t = t_(1.3)
    f = 1500 - 900 * (t / 1.3) ** 1.4
    x = np.sin(2 * np.pi * np.cumsum(f) / SR + 0.4 * np.sin(2 * np.pi * 7 * t)) * np.minimum(1, t * 6) * 0.45
    return fundido(x + paso_alto(ruido(len(t)), 9) * 0.04, 0.03, 0.2)


def dirigible():
    """Motores lentos y una sirena ronca a lo lejos."""
    t = t_(3.2)
    x = marron(len(t)) * 0.35 + sum(np.sin(2 * np.pi * f * t) for f in (41, 43.5, 82)) * 0.2 * (1 + 0.6 * np.sin(2 * np.pi * 6.5 * t))
    vib = 92 * t + 0.4 * np.sin(2 * np.pi * 4.6 * t)
    e = np.clip((t - 0.5) * 3, 0, 1) * np.clip((2.6 - t) * 2.5, 0, 1)
    x += sum(np.sin(2 * np.pi * k * vib) / k ** 1.3 for k in range(1, 9)) * e * 0.35
    return fundido(np.tanh(x), 0.25, 0.5)


def gravedad():
    """Un agujero que traga aire: barrido grave al revés, con un temblor."""
    t = t_(2.2)
    f = 38 + 95 * (t / 2.2) ** 2
    x = np.sin(2 * np.pi * np.cumsum(f) / SR + 1.4 * np.sin(2 * np.pi * 5.5 * t)) * 0.8
    x += np.sin(2 * np.pi * np.cumsum(f * 2.02) / SR) * 0.3
    aire = paso_bajo(ruido(len(t)), 16) * (0.3 + 0.7 * (t / 2.2) ** 2)
    x = x * (0.55 + 0.45 * np.sin(2 * np.pi * 8 * t) ** 2) + aire * 0.7
    x += np.sin(2 * np.pi * np.cumsum(1400 - 1100 * np.exp(-t * 1.2)) / SR) * 0.07
    return fundido(np.tanh(x), 0.15, 0.35)


def paso_mecha():
    """Una pata de hierro que cae: golpe grave, chapa y el soplido del pistón."""
    t = t_(0.7)
    x = np.sin(2 * np.pi * (52 * t + 1.6 * (1 - np.exp(-t * 35)))) * np.exp(-t * 15) * 1.4
    x += paso_bajo(ruido(len(t)), 18) * np.exp(-t * 28) * 1.1
    x += sum(np.sin(2 * np.pi * f * t) * np.exp(-t * d) * g for f, d, g in ((312, 20, 0.22), (537, 26, 0.16), (1210, 38, 0.1)))
    k = int(0.16 * SR)
    c = t_(0.4)
    x[k:k + len(c)] += paso_alto(ruido(len(c)), 6) * np.minimum(1, c * 40) * np.exp(-c * 11) * 0.16
    return fundido(np.tanh(x * 1.3), 0, 0.12)


def orugas():
    """Medio segundo de motor diésel y eslabones, para repetir."""
    t = t_(0.9)
    pistones = np.sin(2 * np.pi * 31 * t) + 0.6 * np.sin(2 * np.pi * 62 * t + 0.7) + 0.35 * np.sign(np.sin(2 * np.pi * 15.5 * t))
    x = pistones * 0.45 + marron(len(t)) * 0.5
    for i in range(9):
        k = int(i * 0.1 * SR)
        c = t_(0.07)
        f = 900 + 160 * (i % 3)
        x[k:k + len(c)] += (np.sin(2 * np.pi * f * c) + 0.6 * np.sin(2 * np.pi * f * 1.47 * c)) * np.exp(-c * 70) * 0.22
    return fundido(np.tanh(x), 0.06, 0.12)


def gusano():
    """El rugido del Gusano: chapa que se retuerce, un gruñido de motor y la tierra que tiembla."""
    t = t_(3.0)
    e = np.minimum(1, t * 5) * np.clip((3.0 - t) * 1.4, 0, 1)
    f = 62 + 46 * np.sin(np.pi * np.clip(t / 2.4, 0, 1)) + 5 * np.sin(2 * np.pi * 13 * t)
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * fase + 0.5 * k) / k ** 0.85 for k in range(1, 15)) * 0.42
    x *= 0.7 + 0.3 * np.sign(np.sin(2 * np.pi * 27 * t))
    chirrido = np.sin(2 * np.pi * np.cumsum(880 + 420 * np.sin(2 * np.pi * 0.9 * t) + 60 * np.sin(2 * np.pi * 31 * t)) / SR)
    x += chirrido * 0.17 * np.clip((t - 0.3) * 3, 0, 1)
    x += paso_bajo(marron(len(t)), 20) * 0.9 + np.sin(2 * np.pi * 29 * t) * 0.35
    return fundido(np.tanh(x * e * 1.4), 0.03, 0.4)


def alarma_silo():
    """Dos vueltas de sirena de base militar."""
    t = t_(2.0)
    f = 430 + 330 * np.abs(np.sin(np.pi * t)) ** 0.8
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * fase) / k for k in (1, 3, 5, 7)) * 0.5
    y = x.copy()
    for d, g in ((0.11, 0.3), (0.27, 0.18)):
        k = int(d * SR)
        y[k:] += x[:-k] * g
    return fundido(np.tanh(y), 0.04, 0.15)


def lanzamiento():
    """El misil del silo: el soplete que prende, cuatro segundos de rugido y se va alejando."""
    t = t_(5.0)
    e = np.clip(t * 2.2, 0, 1) * np.where(t < 1.8, 1, np.exp(-(t - 1.8) * 0.95))
    x = marron(len(t)) * 1.6 + paso_bajo(ruido(len(t)), 6) * 0.9
    x *= 0.8 + 0.2 * np.sin(2 * np.pi * 19 * t + 2 * np.sin(2 * np.pi * 3.1 * t))
    petardeo = paso_alto(ruido(len(t)), 4) * (np.repeat(s.rng.uniform(0, 1, len(t) // 300 + 1), 300)[:len(t)] > 0.7) * 0.35
    x = (x + petardeo + np.sin(2 * np.pi * 38 * t) * 0.6) * e
    k = int(0.12 * SR)
    x[:k] += paso_alto(ruido(k), 5) * np.exp(-t[:k] * 25) * 0.8
    return fundido(np.tanh(x * 1.4), 0.02, 1.0)


def estallido():
    """Una explosión grande de verdad: el latigazo, el puñetazo grave y los cascotes."""
    t = t_(3.4)
    x = paso_alto(ruido(len(t)), 4) * np.exp(-t * 30) * 1.0 + paso_bajo(ruido(len(t)), 8) * np.exp(-t * 6) * 2.0
    x += np.sin(2 * np.pi * (30 * t + 6 * (1 - np.exp(-t * 11)))) * np.exp(-t * 2.6) * 1.6
    x += paso_bajo(marron(len(t)), 24) * np.exp(-t * 1.3) * 1.3
    for _ in range(26):
        k = int(s.rng.uniform(0.35, 2.4) * SR)
        c = t_(0.08)
        x[k:k + len(c)] += paso_bajo(ruido(len(c)), int(s.rng.uniform(5, 16))) * np.exp(-c * 60) * s.rng.uniform(0.1, 0.35)
    return fundido(np.tanh(x * 1.4), 0, 0.9)


def nuclear():
    """El fogonazo, un hueco de silencio, el golpe que llega y ocho segundos de trueno que sube y baja."""
    t = t_(9.0)
    x = paso_alto(ruido(len(t)), 3) * np.exp(-t * 18) * 0.7 + np.sin(2 * np.pi * 2400 * t) * np.exp(-t * 9) * 0.12
    c = np.maximum(0, t - 0.55)
    golpe = (np.sin(2 * np.pi * (24 * c + 11 * (1 - np.exp(-c * 6)))) * np.exp(-c * 0.9) * 1.9 + paso_bajo(ruido(len(t)), 9) * np.exp(-c * 3.2) * 2.4) * (t > 0.55)
    trueno = paso_bajo(marron(len(t)), 40) * 2.0 + paso_bajo(ruido(len(t)), 60) * 1.4
    olas = 0.6 + 0.4 * np.sin(2 * np.pi * 0.55 * t + 1.2 * np.sin(2 * np.pi * 0.21 * t))
    trueno *= np.clip((t - 0.6) * 1.6, 0, 1) * np.exp(-np.maximum(0, t - 2.5) * 0.42) * olas
    viento = paso_alto(ruido(len(t)), 12) * np.exp(-((t - 1.7) / 0.7) ** 2) * 0.28
    return fundido(np.tanh((x + golpe + trueno + viento) * 1.3), 0, 2.2)


LISTA = {'ametralladora': (ametralladora, 40), 'criogenica': (criogenica, 24), 'lanzallamas': (lanzallamas, 24), 'mortero': (mortero, 64),
         'misil': (misil, 64), 'cuerno_oleada': (cuerno_oleada, 96), 'nucleo_golpe': (nucleo_golpe, 48), 'calambre': (calambre, 20),
         'mina_humo': (mina_humo, 24),
         # 0.2.0
         'francotiradora': (francotiradora, 96), 'sonica': (sonica, 40), 'reparadora': (reparadora, 20), 'tripulada': (tripulada, 56),
         'canon_pesado': (canon_pesado, 128), 'rayo_orbital': (rayo_orbital, 200), 'orbital_carga': (orbital_carga, 160), 'campo_energia': (campo_energia, 20), 'porton': (porton, 32),
         'pinchos': (pinchos, 20), 'dron_laser': (dron_laser, 32), 'taladro': (taladro, 32), 'burbuja': (burbuja, 28),
         'bomba_cae': (bomba_cae, 48), 'dirigible': (dirigible, 96),
         # 0.3.0
         'gravedad': (gravedad, 40), 'paso_mecha': (paso_mecha, 32), 'orugas': (orugas, 32), 'gusano': (gusano, 128),
         'alarma_silo': (alarma_silo, 96), 'lanzamiento': (lanzamiento, 160), 'estallido': (estallido, 200), 'nuclear': (nuclear, 400)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_defensa:{nombre}', 'attenuation_distance': dist}],
                      'subtitle': f'subtitles.voltaje_defensa.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

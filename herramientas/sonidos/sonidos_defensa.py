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


def _bucle(x, mezcla=0.12):
    """Hace que el final case con el principio, para poder repetirlo sin que se note."""
    n = int(mezcla * SR)
    r = np.linspace(0, 1, n)
    y = x[:-n].copy()
    y[:n] = y[:n] * r + x[-n:] * (1 - r)
    return y


def helicoptero():
    """Un segundo de rotor (diez palas) con la turbina de fondo, para repetir."""
    t = t_(1.12)
    p = (t * 10) % 1
    golpe = np.exp(-p * 9) * np.minimum(1, p * 30)
    x = np.sin(2 * np.pi * (58 * p / 10 + 0.5 * (1 - np.exp(-p * 7)))) * golpe * 1.5
    x += paso_bajo(ruido(len(t)), 26) * golpe * 2.2 + paso_alto(ruido(len(t)), 5) * golpe * 0.14
    x += (np.sin(2 * np.pi * 620 * t) * 0.035 + np.sin(2 * np.pi * 1240 * t) * 0.02) + marron(len(t)) * 0.22
    return _bucle(np.tanh(x * 1.2))


def submarino():
    """Motor eléctrico bajo el agua: zumbido grave y borboteo."""
    t = t_(2.12)
    x = sum(np.sin(2 * np.pi * f * t + f) * g for f, g in ((48, 0.5), (96, 0.3), (145, 0.12), (192, 0.08))) * (0.85 + 0.15 * np.sin(2 * np.pi * 3 * t))
    x += paso_bajo(marron(len(t)), 40) * 0.8
    for _ in range(16):
        i = int(s.rng.uniform(0.0, 1.9) * SR)
        c = t_(0.09)
        f = s.rng.uniform(260, 620)
        x[i:i + len(c)] += np.sin(2 * np.pi * (f * c + 1400 * c * c)) * np.exp(-c * 45) * 0.1
    return _bucle(np.tanh(x * 0.8))


def sonar():
    """El "ping" de los submarinos, con su eco."""
    t = t_(2.4)
    x = np.zeros(len(t))
    for k, g in ((0, 1), (0.42, 0.22), (0.9, 0.1)):
        i = int(k * SR)
        c = t[:len(t) - i]
        x[i:] += (np.sin(2 * np.pi * 1180 * c) + 0.3 * np.sin(2 * np.pi * 1184 * c) + 0.12 * np.sin(2 * np.pi * 2360 * c)) * np.minimum(1, c * 200) * np.exp(-c * 3.4) * g * 0.5
    return fundido(x, 0.002, 0.5)


def torpedo():
    """El aire comprimido que lo empuja y la hélice que arranca."""
    t = t_(1.5)
    x = paso_bajo(ruido(len(t)), 14) * np.minimum(1, t * 60) * np.exp(-t * 6) * 2.2
    x += np.sin(2 * np.pi * (70 * t + 2 * (1 - np.exp(-t * 18)))) * np.exp(-t * 7) * 0.9
    f = 120 + 160 * np.clip(t / 0.8, 0, 1)
    x += np.sin(2 * np.pi * np.cumsum(f) / SR) * np.clip(t * 3, 0, 1) * np.exp(-np.maximum(0, t - 0.4) * 3) * 0.35
    return fundido(np.tanh(x), 0.002, 0.4)


def _tiro(dur, chasquido, cuerpo, grave, cola, f=90):
    t = t_(dur)
    x = paso_alto(ruido(len(t)), 5) * np.exp(-t * 85) * chasquido
    x += paso_bajo(ruido(len(t)), 11) * np.exp(-t * 26) * cuerpo
    x += np.sin(2 * np.pi * (f * t + 1.9 * (1 - np.exp(-t * 40)))) * np.exp(-t * 20) * grave
    x += paso_bajo(ruido(len(t)), 20) * np.exp(-t * 5.5) * cola
    return fundido(np.tanh(x * 1.7), 0, dur * 0.4)


def pistola():
    return _tiro(0.4, 1.3, 1.0, 0.6, 0.12, 130)


def fusil():
    return _tiro(0.42, 1.2, 1.4, 0.9, 0.16, 95)


def escopeta():
    """El tiro y, después, la corredera: chac-chac."""
    x = _tiro(0.95, 1.1, 2.2, 1.5, 0.35, 68)
    for k, f in ((0.45, 1500), (0.6, 1150)):
        i = int(k * SR)
        c = t_(0.09)
        x[i:i + len(c)] += (paso_alto(ruido(len(c)), 5) * 0.5 + np.sin(2 * np.pi * f * c) * 0.3) * np.exp(-c * 55) * 0.5
    return x


def recarga():
    """Cargador fuera, cargador dentro y el cerrojo."""
    x = np.zeros(int(1.1 * SR))
    for k, f, g, d in ((0.02, 900, 0.5, 60), (0.42, 520, 0.8, 45), (0.46, 1300, 0.4, 60), (0.78, 1750, 0.45, 55), (0.88, 1200, 0.7, 50)):
        i = int(k * SR)
        c = t_(0.14)
        x[i:i + len(c)] += (paso_alto(ruido(len(c)), 4) * 0.7 + np.sin(2 * np.pi * f * c) * 0.5 + np.sin(2 * np.pi * f * 1.6 * c) * 0.2) * np.exp(-c * d) * g
    return fundido(np.tanh(x), 0, 0.1)


def prensa_trampa():
    """El golpe de la prensa: gas a presión y dos planchas que chocan."""
    t = t_(1.0)
    x = paso_alto(ruido(len(t)), 7) * np.minimum(1, t * 60) * np.exp(-t * 14) * 0.5
    k = int(0.08 * SR)
    c = t[:len(t) - k]
    x[k:] += np.sin(2 * np.pi * (44 * c + 2.2 * (1 - np.exp(-c * 30)))) * np.exp(-c * 9) * 1.5 + paso_bajo(ruido(len(c)), 14) * np.exp(-c * 24) * 1.6
    x[k:] += sum(np.sin(2 * np.pi * f * c) * np.exp(-c * d) * g for f, d, g in ((270, 9, 0.25), (446, 12, 0.2), (812, 16, 0.14), (1490, 24, 0.1)))
    return fundido(np.tanh(x * 1.2), 0.002, 0.2)


def suelo_falso():
    """Un pestillo y dos hojas que caen."""
    t = t_(0.6)
    x = paso_alto(ruido(len(t)), 4) * np.exp(-t * 120) * 0.9
    for k, g in ((0.12, 1.0), (0.17, 0.7)):
        i = int(k * SR)
        c = t[:len(t) - i]
        x[i:] += (np.sin(2 * np.pi * 140 * c) * 0.7 + np.sin(2 * np.pi * 390 * c) * 0.25 + paso_bajo(ruido(len(c)), 12)) * np.exp(-c * 22) * g
    return fundido(np.tanh(x), 0, 0.15)


def puente():
    """Cadenas y un motor lento."""
    t = t_(1.9)
    x = (np.sin(2 * np.pi * 46 * t) + 0.5 * np.sin(2 * np.pi * 92 * t)) * 0.3 * np.minimum(1, t * 6) + marron(len(t)) * 0.35
    for i in range(19):
        k = int((0.05 + i * 0.092) * SR)
        c = t_(0.1)
        f = s.rng.uniform(1500, 2600)
        x[k:k + len(c)] += (np.sin(2 * np.pi * f * c) + 0.6 * np.sin(2 * np.pi * f * 1.51 * c)) * np.exp(-c * 42) * 0.2
    return fundido(np.tanh(x), 0.05, 0.3)


def alarma_panico():
    """La sirena de emergencia: sube, aguanta y baja, dos veces por segundo."""
    t = t_(2.0)
    f = 520 + 420 * (0.5 - 0.5 * np.cos(2 * np.pi * t))
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * fase) / k for k in (1, 3, 5, 7)) * 0.42
    x = paso_bajo(x, 6)
    return fundido(np.tanh(x * 1.5), 0.01, 0.03)


def boton_panico():
    t = t_(0.35)
    x = paso_bajo(ruido(len(t)), 9) * np.exp(-t * 60) * 1.6 + np.sin(2 * np.pi * 180 * t) * np.exp(-t * 30) * 0.7
    k = int(0.09 * SR)
    c = t[:len(t) - k]
    x[k:] += paso_alto(ruido(len(c)), 5) * np.exp(-c * 80) * 0.5
    return fundido(np.tanh(x), 0, 0.1)


def capsula():
    """El refugio que se despliega: pistones, chapas que encajan y el cierre."""
    t = t_(3.0)
    x = paso_alto(ruido(len(t)), 8) * (0.12 + 0.1 * np.sin(2 * np.pi * 2.5 * t) ** 2) + marron(len(t)) * 0.3
    x += np.sin(2 * np.pi * np.cumsum(60 + 40 * t / 3) / SR) * 0.25
    for i in range(12):
        k = int((0.1 + i * 0.2) * SR)
        c = t_(0.25)
        f = 300 + 70 * i
        x[k:k + len(c)] += (np.sin(2 * np.pi * f * c) * 0.35 + np.sin(2 * np.pi * f * 2.3 * c) * 0.2 + paso_bajo(ruido(len(c)), 9) * 0.9) * np.exp(-c * 28)
    k = int(2.55 * SR)
    c = t[:len(t) - k]
    x[k:] += np.sin(2 * np.pi * (60 * c + 1.5 * (1 - np.exp(-c * 30)))) * np.exp(-c * 9) * 1.5
    return fundido(np.tanh(x), 0.05, 0.25)


def paracaidas():
    """La tela que se abre de golpe."""
    t = t_(0.8)
    x = paso_bajo(ruido(len(t)), 7) * (np.minimum(1, t * 9) * np.exp(-np.maximum(0, t - 0.12) * 11)) * 1.8
    x += np.sin(2 * np.pi * 85 * t) * np.exp(-np.abs(t - 0.13) * 30) * 0.7
    x += paso_alto(ruido(len(t)), 5) * np.exp(-np.abs(t - 0.12) * 40) * 0.4
    return fundido(np.tanh(x), 0.01, 0.2)


def titan():
    """El Titán se enfada: una bocina enorme de barco con la turbina que sube."""
    t = t_(4.2)
    e = np.minimum(1, t * 3) * np.clip((4.2 - t) * 0.9, 0, 1)
    f = 41 + 5 * np.sin(np.pi * np.clip(t / 3.6, 0, 1))
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * fase + 0.3 * k * k) / k ** 0.75 for k in range(1, 22)) * 0.36
    x += sum(np.sin(k * fase * 1.498) / k for k in range(1, 12)) * 0.24
    x *= 0.8 + 0.2 * np.sign(np.sin(2 * np.pi * 11 * t))
    x += np.sin(2 * np.pi * np.cumsum(300 + 900 * (t / 4.2) ** 2) / SR) * 0.08 + paso_bajo(marron(len(t)), 30) * 0.7
    return fundido(np.tanh(x * e * 1.5), 0.03, 0.8)


def titan_paso():
    """Una pisada que tiembla."""
    t = t_(1.3)
    x = np.sin(2 * np.pi * (31 * t + 2.4 * (1 - np.exp(-t * 22)))) * np.exp(-t * 5.5) * 1.8
    x += paso_bajo(ruido(len(t)), 24) * np.exp(-t * 11) * 1.8 + paso_bajo(marron(len(t)), 20) * np.exp(-t * 4) * 0.8
    x += sum(np.sin(2 * np.pi * g * t) * np.exp(-t * d) * h for g, d, h in ((158, 9, 0.25), (263, 12, 0.18), (590, 20, 0.1)))
    return fundido(np.tanh(x * 1.3), 0, 0.3)


def titan_rayo():
    """El rayo de la cabeza: carga aguda y chorro grueso."""
    t = t_(3.4)
    carga = np.clip(t / 1.2, 0, 1)
    x = np.sin(2 * np.pi * np.cumsum(180 + 1500 * carga ** 2) / SR) * (t < 1.2) * carga * 0.35
    c = np.maximum(0, t - 1.2)
    chorro = sum(np.sin(2 * np.pi * f * t + 2 * np.sin(2 * np.pi * 7 * t)) for f in (58, 87, 174, 349)) * 0.28 + paso_bajo(ruido(len(t)), 8) * 0.9 + paso_alto(ruido(len(t)), 6) * 0.14
    x += chorro * (t >= 1.2) * np.minimum(1, c * 30) * np.clip((3.3 - t) * 4, 0, 1)
    return fundido(np.tanh(x * 1.3), 0.02, 0.2)


def torreta_enemiga():
    """El láser de las torretas del enemigo: un "piu" ronco."""
    t = t_(0.45)
    x = np.sin(2 * np.pi * np.cumsum(260 + 1500 * np.exp(-t * 16)) / SR) * np.exp(-t * 10) * 0.8
    x += np.sign(np.sin(2 * np.pi * np.cumsum(130 + 700 * np.exp(-t * 14)) / SR)) * np.exp(-t * 14) * 0.25 + paso_bajo(ruido(len(t)), 10) * np.exp(-t * 30) * 0.7
    return fundido(np.tanh(x), 0, 0.12)



# ------------------------------------------------------------ 0.5.0: los ovnis
def _voz(f, armonicos=(1, 0.35, 0.18, 0.08)):
    """Una voz de theremín: el tono f (una matriz) con unos pocos armónicos."""
    fase = 2 * np.pi * np.cumsum(f) / SR
    return sum(a * np.sin((k + 1) * fase) for k, a in enumerate(armonicos))


def plasma():
    """El disparo: un "tiuu" redondo con chispa al principio."""
    t = t_(0.42)
    x = _voz(420 + 1500 * np.exp(-t * 11) + 60 * np.sin(2 * np.pi * 38 * t), (1, 0.5, 0.25, 0.2)) * np.exp(-t * 9) * 0.75
    x += paso_alto(ruido(len(t)), 5) * np.exp(-t * 55) * 0.5 + np.sin(2 * np.pi * (110 * t + 1.2 * (1 - np.exp(-t * 40)))) * np.exp(-t * 20) * 0.6
    return fundido(np.tanh(x * 1.2), 0, 0.12)


def plasma_golpe():
    """Una salpicadura que chisporrotea."""
    t = t_(0.5)
    x = paso_bajo(ruido(len(t)), 7) * np.exp(-t * 20) * 1.3 + _voz(900 * np.exp(-t * 14) + 120) * np.exp(-t * 14) * 0.6
    chispas = (s.rng.random(len(t)) > 0.9985) * s.rng.uniform(0.4, 1, len(t))
    x += np.convolve(chispas, np.exp(-t_(0.008) * 700), 'same') * np.exp(-t * 6) * 0.8
    return fundido(np.tanh(x), 0, 0.15)


def ovni():
    """El platillo que pasa: theremín que sube y baja, con un zumbido debajo."""
    t = t_(3)
    e = np.sin(np.pi * t / 3) ** 0.8
    f = 520 + 170 * np.sin(2 * np.pi * 0.62 * t) + 16 * np.sin(2 * np.pi * 6.2 * t)
    x = _voz(f) * 0.34 + _voz(f * 1.503) * 0.1
    x += _voz(92 + 8 * np.sin(2 * np.pi * 0.62 * t), (1, 0.6, 0.5, 0.3)) * (0.7 + 0.3 * np.sin(2 * np.pi * 13 * t)) * 0.4
    return fundido(np.tanh(x * e * 1.2), 0.1, 0.3)


def ovni_cae():
    """Pierde altura: el tono cae a tirones y acaba en ruido."""
    t = t_(3.2)
    f = 900 * np.exp(-t * 0.75) + 90 * np.sin(2 * np.pi * (5 + 3 * t) * t) * np.exp(-t * 0.5)
    corte = 0.55 + 0.45 * np.sign(np.sin(2 * np.pi * (6 * t + 1.6 * t * t)))
    x = _voz(f, (1, 0.6, 0.4, 0.3)) * corte * 0.45 + paso_bajo(marron(len(t)), 16) * (t / 3.2) * 1.1
    x += paso_alto(ruido(len(t)), 6) * (np.sin(2 * np.pi * 9 * t) > 0.7) * 0.18
    return fundido(np.tanh(x * 1.3), 0.02, 0.5)


def platillo():
    """El zumbido limpio de tu platillo, para repetir."""
    t = t_(2.12)
    giro = 2 * np.pi * 4 * t
    x = _voz(98 + 0 * t, (1, 0.5, 0.4, 0.25)) * (0.75 + 0.25 * np.sin(giro)) * 0.5
    x += _voz(294 + 5 * np.sin(2 * np.pi * 2 * t), (1, 0.3)) * (0.6 + 0.4 * np.sin(giro + 1)) * 0.2 + _voz(588 + 7 * np.sin(2 * np.pi * 3 * t), (1,)) * 0.08
    x += paso_bajo(ruido(len(t)), 14) * 0.12
    return _bucle(np.tanh(x * 1.2))


def rayo_tractor():
    """Se enciende el rayo: un acorde tembloroso que sube."""
    t = t_(2.6)
    e = np.minimum(1, t * 4) * np.clip((2.6 - t) * 1.6, 0, 1)
    sube = 1 + 0.5 * np.clip(t / 2.2, 0, 1)
    x = sum(_voz(f * sube + 6 * np.sin(2 * np.pi * 7 * t + f), (1, 0.4, 0.2)) for f in (196, 294, 392)) * 0.22
    x *= 0.7 + 0.3 * np.sin(2 * np.pi * 14 * t)
    x += paso_alto(ruido(len(t)), 4) * (0.5 + 0.5 * np.sin(2 * np.pi * 14 * t)) * 0.07
    return fundido(np.tanh(x * e * 1.4), 0.03, 0.3)


def abducido():
    """Algo desaparece dentro de la nave: sube muy deprisa y hace "plop"."""
    t = t_(1.1)
    x = _voz(260 * 2 ** (np.clip(t / 0.75, 0, 1) * 3) + 25 * np.sin(2 * np.pi * 11 * t)) * (t < 0.75) * np.minimum(1, t * 8) * 0.45
    c = np.maximum(0, t - 0.75)
    x += np.sin(2 * np.pi * (180 * c + 5 * (1 - np.exp(-c * 25)))) * np.exp(-c * 16) * (t >= 0.75) * 0.9
    return fundido(np.tanh(x * 1.2), 0.01, 0.1)


def marciano():
    """"Ac, ac-ac": sílabas gangosas y agudas."""
    t = t_(0.85)
    x = np.zeros(len(t))
    for i0, dur, f in ((0.0, 0.17, 330), (0.24, 0.12, 400), (0.4, 0.12, 370), (0.56, 0.22, 300)):
        c = t_(dur)
        fase = 2 * np.pi * np.cumsum(f * (1 + 0.16 * np.sin(np.pi * c / dur)) + 14 * np.sin(2 * np.pi * 31 * c)) / SR
        voz = sum(np.sin(k * fase) * np.exp(-((k * f - 1150) / 420) ** 2) + np.sin(k * fase) * 0.6 * np.exp(-((k * f - 2500) / 500) ** 2) for k in range(1, 12))
        i = int(i0 * SR)
        x[i:i + len(c)] += voz * np.minimum(1, c * 90) * np.clip((dur - c) * 40, 0, 1) * 0.5
    return fundido(np.tanh(x * 1.5), 0, 0.05)


def nave_nodriza():
    """Llega la nodriza: cinco notas enormes y graves, con el cielo temblando."""
    t = t_(6)
    x = np.zeros(len(t))
    for i, f in enumerate((73.4, 82.4, 65.4, 32.7, 49)):
        c = np.maximum(0, t - 0.2 - i * 0.85)
        e = np.minimum(1, c * 14) * np.exp(-c * (1.5 if i < 4 else 0.7)) * (c > 0)
        fase = 2 * np.pi * np.cumsum(f * (1 + 0.004 * np.sin(2 * np.pi * 5 * t))) / SR
        x += sum(np.sin(k * fase + 0.2 * k * k) / k ** 0.8 for k in range(1, 14)) * e * 0.34
    x += _voz(700 + 260 * np.sin(2 * np.pi * 0.35 * t), (1, 0.2)) * np.sin(np.pi * t / 6) ** 2 * 0.09
    x += paso_bajo(marron(len(t)), 34) * np.sin(np.pi * t / 6) * 1.2
    return fundido(np.tanh(x * 1.35), 0.05, 1.2)


def nodriza_rayo():
    """La carga (2,8 s, lo que tarda en disparar) y la columna de plasma (4 s)."""
    t = t_(7.2)
    carga = np.clip(t / 2.8, 0, 1)
    x = _voz(90 + 1100 * carga ** 2.4 + 20 * np.sin(2 * np.pi * (4 + 14 * carga) * t), (1, 0.6, 0.4, 0.3)) * (t < 2.8) * (0.15 + 0.85 * carga) * 0.45
    x += paso_alto(ruido(len(t)), 5) * (t < 2.8) * carga ** 2 * 0.16
    c = np.maximum(0, t - 2.8)
    chorro = sum(np.sin(2 * np.pi * f * t + 2.2 * np.sin(2 * np.pi * g * t)) for f, g in ((44, 6), (66, 9), (131, 7), (262, 11), (523, 5))) * 0.24
    chorro += paso_bajo(ruido(len(t)), 9) * 0.85 + paso_alto(ruido(len(t)), 6) * 0.12 + np.sin(2 * np.pi * (36 * c + 3 * (1 - np.exp(-c * 12)))) * np.exp(-c * 2.4) * 1.2
    x += chorro * (t >= 2.8) * np.minimum(1, c * 40) * np.clip((7 - t) * 3, 0, 1)
    return fundido(np.tanh(x * 1.3), 0.03, 0.25)


def transmisor():
    """La llamada: pitidos de módem que se van acelerando y un tono que se escapa hacia arriba (5 s)."""
    t = t_(5.4)
    x = np.zeros(len(t))
    i, k = 0.05, 0
    while i < 3.9:
        dur = 0.2 * (1 - i / 6)
        f = (660, 880, 990, 740, 1320, 1110)[k % 6]
        c = t_(dur)
        j = int(i * SR)
        n = min(len(c), len(x) - j)
        x[j:j + n] += (np.sin(2 * np.pi * f * c) + 0.3 * np.sign(np.sin(2 * np.pi * f * c)))[:n] * (np.minimum(1, c * 200) * np.clip((dur - c) * 90, 0, 1))[:n] * 0.34
        i += dur * 1.25
        k += 1
    c = np.maximum(0, t - 3.7)
    x += _voz(500 * 2 ** (c * 1.9), (1, 0.4, 0.2)) * (c > 0) * np.minimum(1, c * 5) * np.exp(-c * 1.4) * 0.5
    x += _voz(110 + 0 * t, (1, 0.5, 0.3)) * np.minimum(1, t * 2) * np.clip((5.2 - t) * 2, 0, 1) * 0.16
    return fundido(np.tanh(x * 1.2), 0.01, 0.4)


# ====================================================================== 0.6.0: barcos, piratas y guerra
def _eco(x, *golpes):
    for d, g in golpes:
        k = int(d * SR)
        x[k:] += x[:-k] * g
    return x


def barco():
    """Los motores de un barco grande: un latido grave y el agua que pasa por el casco."""
    t = t_(2.12)
    p = (t * 6) % 1
    x = np.sin(2 * np.pi * (36 * p / 6 + 0.7 * (1 - np.exp(-p * 6)))) * np.exp(-p * 5) * np.minimum(1, p * 25) * 0.9
    x += sum(np.sin(2 * np.pi * f * t + f) * g for f, g in ((42, 0.4), (84, 0.3), (126, 0.16), (252, 0.05)))
    agua = paso_bajo(ruido(len(t)), 7) * (0.7 + 0.3 * np.sin(2 * np.pi * 0.5 * t))
    x += agua * 0.55 + paso_bajo(marron(len(t)), 30) * 0.5
    return _bucle(np.tanh(x * 0.8))


def bocina():
    """La sirena de niebla: tres tonos graves a la vez, muy larga y con eco de puerto."""
    t = t_(4.4)
    e = np.clip(t * 7, 0, 1) * np.clip((2.5 - t) * 6, 0, 1)
    x = np.zeros(len(t))
    for f, g in ((92.5, 1), (116.5, 0.8), (139, 0.55)):
        v = f * t + 0.05 * np.sin(2 * np.pi * 4 * t)
        x += sum(np.sin(2 * np.pi * k * v + k) / k ** 1.25 for k in range(1, 12)) * g
    x = np.tanh(x * 0.55 + paso_bajo(ruido(len(t)), 9) * 0.35) * e
    return fundido(np.tanh(_eco(x, (0.31, 0.4), (0.67, 0.26), (1.13, 0.17)) * 0.9), 0.01, 0.8)


def canon_pirata():
    """Un cañón de pólvora: fogonazo sordo, trueno que rueda y chisporroteo."""
    t = t_(2.6)
    x = np.sin(2 * np.pi * (34 * t + 4.5 * (1 - np.exp(-t * 16)))) * np.exp(-t * 6) * 1.6
    x += paso_bajo(ruido(len(t)), 22) * np.exp(-t * 8) * 2.6 + paso_alto(ruido(len(t)), 4) * np.exp(-t * 40) * 0.7
    x += paso_bajo(marron(len(t)), 60) * np.exp(-t * 1.7) * 1.7
    return fundido(np.tanh(_eco(x, (0.27, 0.22), (0.58, 0.12)) * 1.2), 0, 1)


def trabuco():
    """Un trabuco: la chispa de la llave y, un instante después, un escopetazo ronco y largo."""
    t = t_(1.3)
    x = paso_alto(ruido(len(t)), 7) * np.exp(-t * 70) * 0.5
    c = np.maximum(0, t - 0.035)
    on = c > 0
    x += on * (paso_bajo(ruido(len(t)), 9) * np.exp(-c * 15) * 2 + paso_alto(ruido(len(t)), 4) * np.exp(-c * 32) + np.sin(2 * np.pi * (52 * c + 2.6 * (1 - np.exp(-c * 26)))) * np.exp(-c * 10) * 1.4)
    x += on * paso_bajo(ruido(len(t)), 30) * np.exp(-c * 3.4) * 0.6
    return fundido(np.tanh(x * 1.4), 0, 0.5)


def pirata():
    """Un "¡arrr!": garganta rasposa con tres formantes que se cierran."""
    t = t_(0.95)
    f = 118 - 26 * t + 5 * np.sin(2 * np.pi * 7 * t)
    fase = np.cumsum(f) / SR
    # la fuente: pulsos de garganta, con la aspereza de la erre
    y = ((fase % 1) - 0.5) * (1 + 0.55 * np.sign(np.sin(2 * np.pi * 27 * t)) * np.clip((t - 0.25) * 6, 0, 1)) + ruido(len(t)) * 0.12
    out = np.zeros(len(t))
    for f0, f1, b, g in ((760, 470, 90, 1.0), (1180, 1290, 120, 0.7), (2500, 1650, 180, 0.35)):
        fr = np.linspace(f0, f1, len(t)); r = np.exp(-np.pi * b / SR)
        a = b_ = 0.0
        co = 2 * r * np.cos(2 * np.pi * fr / SR); s_ = np.empty(len(t))
        for i in range(len(t)):
            z = y[i] + co[i] * a - r * r * b_
            b_ = a; a = z; s_[i] = z
        out += s_ / np.abs(s_).max() * g
    return fundido(np.tanh(out * 1.6) * np.minimum(1, t * 14) * np.clip((0.95 - t) * 4, 0, 1), 0.01, 0.1)


def campana():
    """La campana de un barco: tres toques."""
    x = np.zeros(int(3.6 * SR))
    for k in (0, 0.42, 1.1):
        c = t_(2.4); i = int(k * SR)
        y = sum(np.sin(2 * np.pi * 760 * m * c) * np.exp(-c * d) * g for m, d, g in ((1, 1.7, 0.7), (2.01, 2.6, 0.42), (2.76, 3.4, 0.36), (4.07, 5, 0.2), (5.4, 8, 0.14), (0.5, 1.3, 0.3)))
        x[i:i + len(c)] += (y + paso_alto(ruido(len(c)), 5) * np.exp(-c * 200) * 0.4)[:len(x) - i]
    return fundido(np.tanh(x * 0.8), 0, 0.5)


def hundirse():
    """Un barco de madera que se va a pique: crujidos, tablas que parten y mucha agua."""
    t = t_(4.8)
    x = paso_bajo(marron(len(t)), 25) * 1.1 * np.clip(t * 1.5, 0, 1) + paso_bajo(ruido(len(t)), 10) * 0.7 * np.clip((t - 0.8) * 0.6, 0, 1)
    for k in range(9):
        i = int((0.1 + k * 0.42 + s.rng.uniform(-0.12, 0.12)) * SR); d = s.rng.uniform(0.25, 0.6); c = t_(d)
        f = np.linspace(s.rng.uniform(150, 260), s.rng.uniform(90, 150), len(c)) * (1 + 0.1 * np.sin(2 * np.pi * 11 * c))
        cr = np.sign(np.sin(2 * np.pi * np.cumsum(f) / SR)) * (paso_bajo(np.abs(ruido(len(c))), 40)) * np.sin(np.pi * c / d)
        n = min(len(c), len(x) - i); x[i:i + n] += paso_bajo(cr, 6)[:n] * 1.3
        if k % 2:
            x[i:i + n] += (paso_alto(ruido(len(c)), 3) * np.exp(-c * 40))[:n] * 0.8
    for _ in range(40):
        i = int(s.rng.uniform(1.6, 4.4) * SR); c = t_(0.12); f = s.rng.uniform(140, 480)
        x[i:i + len(c)] += np.sin(2 * np.pi * (f * c + 900 * c * c)) * np.exp(-c * 26) * 0.24
    return fundido(np.tanh(x * 1.05), 0.02, 0.9)


def guerra():
    """Trompetas y un tambor: empieza la guerra de bases."""
    x = np.zeros(int(4.6 * SR))
    for k, f, d in ((0, 196, 0.22), (0.26, 196, 0.22), (0.52, 261.6, 0.5), (1.1, 329.6, 0.24), (1.38, 392, 1.5)):
        t = t_(d + 0.25); e = np.minimum(1, t * 30) * np.clip((d + 0.2 - t) * 7, 0, 1); i = int(k * SR)
        for q, g in ((1, 1), (1.4983, 0.6), (0.5, 0.7)):
            v = f * q * t + 0.1 * np.sin(2 * np.pi * 5.5 * t) * np.minimum(1, t * 2)
            x[i:i + len(t)] += sum(np.sin(2 * np.pi * n * v) / n ** (1.7 - 0.6 * np.minimum(1, t * 9)) for n in range(1, 11)) * e * g * 0.42
    for k in (0, 0.26, 0.52, 1.1, 1.38, 1.9, 2.4, 2.65, 2.9):
        c = t_(0.6); i = int(k * SR)
        x[i:i + len(c)] += np.sin(2 * np.pi * (58 * c + 1.6 * (1 - np.exp(-c * 30)))) * np.exp(-c * 9) * 1.5 + paso_bajo(ruido(len(c)), 12) * np.exp(-c * 22) * 0.8
    return fundido(np.tanh(_eco(x, (0.21, 0.24), (0.43, 0.14)) * 0.8), 0.005, 0.8)


def escudo_guerra():
    """Un golpe contra un campo de energía: un pum corto y un tintineo que tiembla."""
    t = t_(0.7)
    x = np.sin(2 * np.pi * (90 * t + 3 * (1 - np.exp(-t * 28)))) * np.exp(-t * 16) * 0.9 + paso_bajo(ruido(len(t)), 5) * np.exp(-t * 45) * 0.5
    for f, g, k in ((620, 0.5, 7), (931, 0.36, 9), (1493, 0.24, 12), (2210, 0.13, 15)):
        x += np.sin(2 * np.pi * f * t + 2.2 * np.sin(2 * np.pi * 37 * t)) * np.exp(-t * k) * g
    return fundido(np.tanh(_eco(x, (0.07, 0.3), (0.15, 0.16)) * 0.9), 0.003, 0.2)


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
         'alarma_silo': (alarma_silo, 96), 'lanzamiento': (lanzamiento, 160), 'estallido': (estallido, 200), 'nuclear': (nuclear, 400),
         # 0.4.0
         'helicoptero': (helicoptero, 72), 'submarino': (submarino, 24), 'sonar': (sonar, 32), 'torpedo': (torpedo, 48), 'pistola': (pistola, 48), 'fusil': (fusil, 64),
         'escopeta': (escopeta, 64), 'recarga': (recarga, 12), 'prensa_trampa': (prensa_trampa, 32), 'suelo_falso': (suelo_falso, 20), 'puente': (puente, 32),
         'alarma_panico': (alarma_panico, 64), 'boton_panico': (boton_panico, 16), 'capsula': (capsula, 40), 'paracaidas': (paracaidas, 40), 'titan': (titan, 200),
         'titan_paso': (titan_paso, 72), 'titan_rayo': (titan_rayo, 128), 'torreta_enemiga': (torreta_enemiga, 48),
         # 0.5.0
         'plasma': (plasma, 48), 'plasma_golpe': (plasma_golpe, 24), 'ovni': (ovni, 64), 'ovni_cae': (ovni_cae, 96), 'platillo': (platillo, 32), 'rayo_tractor': (rayo_tractor, 48),
         'abducido': (abducido, 48), 'marciano': (marciano, 24), 'nave_nodriza': (nave_nodriza, 200), 'nodriza_rayo': (nodriza_rayo, 160), 'transmisor': (transmisor, 64),
         # 0.6.0
         'barco': (barco, 56), 'bocina': (bocina, 240), 'canon_pirata': (canon_pirata, 140), 'trabuco': (trabuco, 72), 'pirata': (pirata, 24), 'campana': (campana, 160),
         'hundirse': (hundirse, 96), 'guerra': (guerra, 200), 'escudo_guerra': (escudo_guerra, 64)}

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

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


def chasquidos(t, cuando, tono, dura=0.012, eco=0.35):
    """Golpes secos de quitina: un ruido cortísimo que resuena en dos cavidades."""
    x = np.zeros(len(t))
    for i, c in enumerate(cuando):
        k = int(c * SR)
        u = t[:len(t) - k]
        f = tono * (1 + 0.13 * np.sin(i * 2.4))
        x[k:] += (paso_alto(ruido(len(u)), 5) * 0.5 * np.exp(-u / dura) + np.sin(2 * np.pi * f * u) * np.exp(-u / (dura * 1.6)) * 0.7
                  + np.sin(2 * np.pi * f * 2.34 * u) * np.exp(-u / dura) * eco)
    return x


def selenita():
    """Un chasquido que se acelera y se frena, con un ronroneo húmedo debajo."""
    t = t_(1.1)
    cuando, c = [], 0.02
    for i in range(15):
        cuando.append(c)
        c += 0.105 - 0.075 * np.sin(np.pi * i / 14)
    x = chasquidos(t, cuando, 1150)
    x += np.sin(2 * np.pi * np.cumsum(140 + 40 * np.sin(2 * np.pi * 2 * t)) / SR) * paso_bajo(np.abs(ruido(len(t))), 40) * 0.8 * np.sin(np.pi * np.clip(t / 1.1, 0, 1)) ** 2
    return fundido(np.tanh(x * 1.1), 0.002, 0.15)


def selenita_dano():
    """Un chillido que cae, roto, y dos chasquidos."""
    t = t_(0.6)
    f = 1900 * np.exp(-t * 2.6) + 420 + 160 * np.sin(2 * np.pi * 38 * t)
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = (np.sin(fase + 1.8 * np.sin(fase * 0.503)) * 0.6 + paso_alto(ruido(len(t)), 5) * 0.22) * np.minimum(1, t * 90) * np.exp(-t * 6)
    return fundido(np.tanh(x * 1.3 + chasquidos(t, (0.27, 0.34), 900) * 0.6), 0.002, 0.12)


def reina_rugido():
    """Un rugido enorme de insecto: tres gargantas desafinadas, el aire que sale y las guadañas que chocan al final."""
    t = t_(3.2)
    n = len(t)
    e = np.minimum(1, t * 5) * np.clip((3.1 - t) / 1.6, 0, 1) ** 1.3
    sube = 1 + 0.5 * np.sin(np.pi * np.clip(t / 2.2, 0, 1)) - 0.25 * np.clip(t - 1.6, 0, 9)
    x = np.zeros(n)
    for f, a in ((58, 0.8), (87.7, 0.55), (131, 0.4)):
        fase = 2 * np.pi * np.cumsum(f * sube * (1 + 0.02 * np.sin(2 * np.pi * 5.3 * t + f))) / SR
        x += np.sin(fase + 2.6 * np.sin(fase * 0.5) * (0.6 + 0.4 * np.sin(2 * np.pi * 23 * t))) * a
    chillido = 2 * np.pi * np.cumsum(920 * sube + 90 * np.sin(2 * np.pi * 31 * t)) / SR
    x += np.sin(chillido + np.sin(chillido * 0.51) * 2) * 0.24 * np.clip(np.sin(np.pi * np.clip(t / 2.4, 0, 1)), 0, 1) ** 2
    x += marron(n) * 0.9 + paso_alto(ruido(n), 6) * 0.14
    x = np.tanh(x * 1.5) * e + chasquidos(t, (2.35, 2.47, 2.56, 2.63, 2.7), 640, 0.02) * 0.55
    return fundido(x, 0.01, 0.3)


def escupir():
    """Una gárgara corta y el escupitajo."""
    t = t_(0.5)
    n = len(t)
    f = 260 + 90 * np.sin(2 * np.pi * 27 * t)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.6 * np.exp(-((t - 0.09) / 0.06) ** 2)
    x += (paso_alto(ruido(n), 4) * 0.6 + paso_bajo(ruido(n), 6) * 0.6) * np.exp(-np.clip(t - 0.17, 0, 9) * 13) * np.clip((t - 0.15) * 60, 0, 1)
    return fundido(np.tanh(x * 1.3), 0.003, 0.1)


def rayo_gravedad():
    """Lo que zumba el rayo mientras sujeta algo, en bucle: notas muy graves que baten entre ellas y un brillo que da vueltas."""
    def f(t):
        x = sum(np.sin(2 * np.pi * g * t + 1.4 * np.sin(2 * np.pi * v * t)) * a for g, v, a in ((55, 1, 0.6), (110.5, 0.5, 0.35), (165, 1.5, 0.22)))
        x += np.sin(2 * np.pi * 880 * t + 5 * np.sin(2 * np.pi * 2 * t)) * 0.06 * (0.5 + 0.5 * np.sin(2 * np.pi * 4 * t))
        return np.tanh(x + paso_bajo(ruido(len(t)), 14) * 0.18)
    return en_bucle(f, 2, 0.5)


def lanzar_gravedad():
    """El empujón: el rayo se encoge hacia agudo y suelta un golpe hondo que se aleja."""
    t = t_(1.1)
    n = len(t)
    carga = np.sin(2 * np.pi * np.cumsum(180 + 2400 * np.clip(t / 0.12, 0, 1) ** 2) / SR) * 0.35 * np.clip((0.14 - t) * 30, 0, 1)
    u = np.clip(t - 0.12, 0, 9)
    golpe = np.sin(2 * np.pi * np.cumsum(40 + 260 * np.exp(-u * 16)) / SR) * np.exp(-u * 5) * (t > 0.12)
    aire_ = paso_bajo(ruido(n), 5) * np.exp(-u * 9) * (t > 0.12) * 0.8
    cola = np.sin(2 * np.pi * np.cumsum(620 * np.exp(-u * 1.6) + 60) / SR + 2 * np.sin(2 * np.pi * 9 * t)) * np.exp(-u * 4) * 0.16 * (t > 0.12)
    return fundido(np.tanh((carga + golpe + aire_ + cola) * 1.3), 0.004, 0.25)


def burbujas(n, cuantas, a, b, vol=0.3):
    """Burbujas que suben: cada una es una nota cortísima que se va hacia agudo."""
    x = np.zeros(n)
    for _ in range(cuantas):
        c = t_(s.rng.uniform(0.03, 0.1))
        i = int(s.rng.uniform(0, 1) * max(1, n - len(c) - 1))
        f = s.rng.uniform(a, b)
        x[i:i + len(c)] += np.sin(2 * np.pi * np.cumsum(f * (1 + c * 7)) / SR) * np.sin(np.pi * c / c[-1]) ** 2 * vol * s.rng.uniform(0.3, 1)
    return x


def geiser():
    """El hielo que cruje, el reventón y la columna de vapor que se va apagando."""
    t = t_(5.2)
    n = len(t)
    x = np.zeros(n)
    for c, f, a in ((0.02, 900, 0.5), (0.2, 640, 0.6), (0.33, 1240, 0.4), (0.45, 520, 0.8)):
        i = int(c * SR)
        u = t[:n - i]
        x[i:] += (paso_alto(ruido(n - i), 5) * np.exp(-u * 70) + np.sin(2 * np.pi * f * u * (1 - 0.3 * u)) * np.exp(-u * 26) * 0.4) * a
    u = np.clip(t - 0.55, 0, 9)
    e = (t > 0.55) * np.minimum(1, u * 9) * np.exp(-np.clip(u - 2.2, 0, 9) * 1.5)
    x += np.sin(2 * np.pi * (36 * u + 2.6 * (1 - np.exp(-u * 9)))) * np.exp(-u * 3) * (t > 0.55) * 1.2
    x += (paso_bajo(ruido(n), 5) * 0.8 + paso_alto(ruido(n), 7) * 0.5 + marron(n) * 0.7) * e * (0.85 + 0.15 * np.sin(2 * np.pi * 7 * t))
    return fundido(np.tanh(x * 1.1), 0.002, 0.8)


def batiscafo():
    """Dentro del batiscafo, en bucle: los motores, el agua que corre por el casco y alguna burbuja."""
    def f(t):
        n = len(t)
        x = sum(np.sin(2 * np.pi * g * t + 0.7 * np.sin(2 * np.pi * v * t)) * a for g, v, a in ((68, 0.5, 0.55), (136, 1, 0.26), (204.5, 0.5, 0.13), (408, 1.5, 0.05)))
        agua = paso_bajo(ruido(n), 26) * (0.8 + 0.2 * np.sin(2 * np.pi * 0.5 * t))
        return np.tanh(x + agua * 0.9 + burbujas(n, int(9 * t[-1]), 260, 620, 0.12))
    return en_bucle(f, 4, 1)


def sonar():
    """El «ping» de los submarinos, con el eco que vuelve del fondo."""
    t = t_(3.2)
    n = len(t)
    f = 1046 - 14 * np.clip(t, 0, 0.3)
    nota = (np.sin(2 * np.pi * np.cumsum(f) / SR) + 0.3 * np.sin(2 * np.pi * np.cumsum(f * 2.004) / SR)) * np.minimum(1, t * 160) * np.exp(-t * 3.4) * 0.6
    x = nota.copy()
    for cuando, a, k in ((0.62, 0.3, 6), (1.18, 0.16, 12), (1.66, 0.09, 20)):
        i = int(cuando * SR)
        x[i:] += paso_bajo(nota[:n - i], k) * a * 2
    return fundido(x + paso_bajo(ruido(n), 50) * 0.12 * np.exp(-t * 1.4), 0.002, 0.6)


def arpon():
    """El muelle que se suelta, el chorro de aire y el hierro que sale."""
    t = t_(0.8)
    n = len(t)
    x = np.sin(2 * np.pi * np.cumsum(90 + 420 * np.exp(-t * 26)) / SR) * np.exp(-t * 11) * 0.9
    x += paso_alto(ruido(n), 6) * 0.6 * np.exp(-t * 14) + paso_bajo(ruido(n), 5) * 0.6 * np.exp(-t * 8) * np.minimum(1, t * 60)
    for f, a in ((1310, 0.18), (2090, 0.12), (3170, 0.07)):
        x += np.sin(2 * np.pi * f * t) * np.exp(-t * 12) * a
    return fundido(np.tanh(x * 1.2 + burbujas(n, 16, 380, 900, 0.16)), 0.001, 0.15)


def calambre():
    """La descarga del arpón: un latigazo eléctrico y las chispas que quedan."""
    t = t_(0.9)
    n = len(t)
    red = np.sign(np.sin(2 * np.pi * 100 * t)) * 0.5 + np.sin(2 * np.pi * 50 * t)
    roto = np.clip(paso_bajo(np.abs(ruido(n)), 90) * 2.6 - 0.6, 0, 1.4)
    x = (red * 0.45 + paso_alto(ruido(n), 4) * 0.75) * roto * np.exp(-t * 4.6)
    chisp = (s.rng.uniform(0, 1, n) > 0.9984) * ruido(n) * 2.2
    x += np.convolve(chisp, np.exp(-np.arange(150) / 26), mode='same') * np.exp(-t * 2.2)
    x += paso_alto(ruido(n), 5) * np.exp(-t * 60) * 0.9
    return fundido(np.tanh(x * 1.3), 0.001, 0.2)


def rape():
    """Un gruñido de tripas bajo el agua, con burbujas."""
    t = t_(1.3)
    n = len(t)
    f = 74 + 30 * np.sin(np.pi * np.clip(t / 1.1, 0, 1)) + 7 * np.sin(2 * np.pi * 17 * t)
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(fase + 2.8 * np.sin(fase * 0.5) + 0.7 * np.sin(fase * 3)) * np.sin(np.pi * np.clip(t / 1.25, 0, 1)) ** 0.8
    x = paso_bajo(x, 12) * 1.2 + paso_bajo(ruido(n), 30) * 0.6 * np.sin(np.pi * np.clip(t / 1.2, 0, 1))
    return fundido(np.tanh(x * 1.4) + burbujas(n, 14, 190, 480, 0.24), 0.02, 0.2)


def lejos(x, cuanto=0.42, veces=5, apagado=9):
    """El eco del océano: varias vueltas, cada una más apagada."""
    n, y = len(x), x.copy()
    for k in range(1, veces + 1):
        i = int(cuanto * k * (1 + 0.07 * k) * SR)
        if i < n:
            y[i:] += paso_bajo(x[:n - i], apagado * k) * 0.62 ** k * 1.3
    return y


def leviatan():
    """Un canto de ballena enorme y triste, que se retuerce al final."""
    t = t_(6.4)
    n = len(t)
    e = np.minimum(1, t * 1.6) * np.clip((3.9 - t) / 1.3, 0, 1)
    tono = 96 + 64 * np.sin(np.pi * np.clip(t / 2.1, 0, 1)) ** 2 - 38 * np.clip(t - 2, 0, 1.6) + 5 * np.sin(2 * np.pi * 4.6 * t)
    fase = 2 * np.pi * np.cumsum(tono) / SR
    x = np.sin(fase + 1.2 * np.sin(fase * 0.5)) * 0.75 + np.sin(fase * 2.01 + 0.8 * np.sin(fase)) * 0.3 + np.sin(fase * 4.98) * 0.07
    x += np.sin(2 * np.pi * 31 * t + 2 * np.sin(2 * np.pi * 0.7 * t)) * 0.5
    x += paso_bajo(ruido(n), 24) * 0.5
    return fundido(np.tanh(lejos(x * e) * 0.95), 0.05, 0.9)


def leviatan_carga():
    """El rugido con el que embiste: corto, sucio y con toda el agua que empuja."""
    t = t_(3)
    n = len(t)
    e = np.minimum(1, t * 9) * np.clip((2 - t) / 1.2, 0, 1) ** 1.1
    x = np.zeros(n)
    for f, a in ((47, 0.8), (71.5, 0.6), (118, 0.4), (236, 0.14)):
        fase = 2 * np.pi * np.cumsum(f * (1.25 - 0.3 * np.clip(t, 0, 2)) * (1 + 0.03 * np.sin(2 * np.pi * 19 * t + f))) / SR
        x += np.sin(fase + 2.4 * np.sin(fase * 0.5) * (0.6 + 0.4 * np.sin(2 * np.pi * 27 * t))) * a
    x = np.tanh((x + marron(n) * 0.9) * 1.7) * e
    x += paso_bajo(ruido(n), 7) * 1.1 * np.minimum(1, t * 2) * np.clip((2.4 - t) / 1.6, 0, 1)
    return fundido(np.tanh(lejos(x, 0.3, 4) * 0.9), 0.01, 0.6)


def nave_minera():
    """Los propulsores de iones de la nave: un zumbido eléctrico limpio, con un batido lento."""
    def f(t):
        n = len(t)
        x = sum(np.sin(2 * np.pi * h * t + h) * a for h, a in ((62, 0.5), (124.6, 0.32), (187, 0.14), (311, 0.07), (623, 0.03)))
        return np.tanh(x * (1 + 0.12 * np.sin(2 * np.pi * 1.5 * t)) + marron(n) * 0.45 + paso_alto(ruido(n), 7) * 0.05)
    return en_bucle(f, 3)


def laser_nave():
    """El láser de picar: un chorro agudo y rasposo que tiembla, con la piedra saltando."""
    def f(t):
        n = len(t)
        fase = 2 * np.pi * np.cumsum(420 + 9 * np.sin(2 * np.pi * 31 * t)) / SR
        x = np.sin(fase + 1.8 * np.sin(fase * 2.003)) * 0.32 + np.sign(np.sin(fase * 0.25)) * 0.12 + np.sin(2 * np.pi * 1260 * t) * 0.05
        x *= 0.8 + 0.2 * np.sin(2 * np.pi * 47 * t)
        crep = (s.rng.uniform(0, 1, n) > 0.9975) * ruido(n) * 2.4
        return np.tanh(x + np.convolve(crep, np.exp(-np.arange(260) / 45), mode='same') * 0.7 + marron(n) * 0.4)
    return en_bucle(f, 2)


def dron_rebelde():
    """Un zumbido averiado: sube y baja a trompicones, y se le escapa un pitido."""
    t = t_(1.5)
    n = len(t)
    tono = 150 + 40 * np.sin(2 * np.pi * 2.2 * t) + 26 * np.sign(np.sin(2 * np.pi * 7.3 * t))
    fase = 2 * np.pi * np.cumsum(tono) / SR
    x = np.tanh(np.sin(fase) * 1.4 + 0.5 * np.sin(fase * 3.02)) * 0.4 + paso_alto(ruido(n), 8) * 0.06
    pip = (np.sin(2 * np.pi * 1480 * t) * (t > 0.62) * (t < 0.7) + np.sin(2 * np.pi * 1110 * t) * (t > 0.76) * (t < 0.9)) * 0.22
    return fundido(x * np.clip(t * 5, 0, 1) + pip, 0.03, 0.4)


def dron_apunta():
    """Un segundo de aviso: pitidos que se juntan y un tono que sube."""
    t = t_(1.25)
    pasos = np.floor((t / 1.25) ** 1.7 * 11)
    pip = np.sin(2 * np.pi * (900 + 60 * pasos) * t) * ((((t / 1.25) ** 1.7 * 11) % 1) < 0.45) * 0.3
    sube = np.sin(2 * np.pi * np.cumsum(180 + 620 * (t / 1.25) ** 2.4) / SR) * 0.3 * (t / 1.25) ** 1.5
    return fundido(np.tanh(pip + sube), 0.01, 0.03)


def dron_dispara():
    """El disparo: un latigazo que cae y el eco del metal."""
    t = t_(0.8)
    n = len(t)
    fase = 2 * np.pi * np.cumsum(220 + 2600 * np.exp(-t * 17)) / SR
    x = np.tanh(np.sin(fase + np.sin(fase * 0.5)) * 2) * np.exp(-t * 8) + ruido(n) * np.exp(-t * 38) * 0.8 + np.sin(2 * np.pi * 62 * t) * np.exp(-t * 9) * 0.6
    return fundido(np.tanh(x), 0.001, 0.2)


def terraformador():
    """Un soplido enorme y hondo, como un fuelle, con un acorde que respira por debajo."""
    def f(t):
        n = len(t)
        sopla = 0.5 + 0.5 * np.sin(2 * np.pi * 0.5 * t - 1)
        x = paso_bajo(ruido(n), 9) * (0.35 + 0.9 * sopla) + marron(n) * 0.6
        x += sum(np.sin(2 * np.pi * h * t) * a for h, a in ((55, 0.34), (82.5, 0.2), (110, 0.18), (164.5, 0.1), (220.5, 0.05))) * (0.7 + 0.3 * sopla)
        return np.tanh(x * 0.8)
    return en_bucle(f, 4)


def portal_giro():
    """El anillo de dentro girando: piedra y metal, muy pesado."""
    def f(t):
        n = len(t)
        x = marron(n) * 1.1 * (1 + 0.5 * np.sin(2 * np.pi * 13 * t)) + paso_bajo(ruido(n), 14) * 0.5
        clac = np.zeros(n)
        for k in np.arange(0, len(t) / SR, 0.25):
            i = int(k * SR)
            m = min(n - i, 2600)
            clac[i:i + m] += np.sin(2 * np.pi * 240 * t[:m]) * np.exp(-t[:m] * 60) * 0.35
        return np.tanh(x + clac + np.sin(2 * np.pi * 73 * t) * 0.24)
    return en_bucle(f, 2)


def portal_cierre():
    """Un cierre que encaja: el cerrojo, el golpe y una nota que se queda sonando."""
    t = t_(1.6)
    n = len(t)
    x = ruido(n) * np.exp(-t * 55) * 0.9 + np.sin(2 * np.pi * (58 * t + 3 * (1 - np.exp(-t * 20)))) * np.exp(-t * 7)
    d = np.clip(t - 0.16, 0, 9)
    x += (t > 0.16) * (np.sin(2 * np.pi * 392 * d) + 0.6 * np.sin(2 * np.pi * 587.5 * d) + 0.3 * np.sin(2 * np.pi * 1176 * d)) * np.exp(-d * 3.6) * 0.32
    x += (t > 0.16) * ruido(n) * np.exp(-d * 80) * 0.7
    return fundido(np.tanh(x), 0.001, 0.4)


def portal_abrir():
    """El estallido: todo se recoge hacia dentro, sale el chorro como una ola, y se calma."""
    t = t_(4.6)
    n = len(t)
    traga = np.clip(t / 0.7, 0, 1) ** 3 * (t < 0.7)
    x = traga * (paso_alto(ruido(n), 5) * 0.4 + np.sin(2 * np.pi * np.cumsum(90 + 700 * np.clip(t / 0.7, 0, 1) ** 2) / SR) * 0.4)
    d = np.clip(t - 0.7, 0, 9)
    ola = (t > 0.7) * (paso_bajo(ruido(n), 6) * 1.5 * np.exp(-d * 1.5) + marron(n) * 1.5 * np.exp(-d * 1.2) + np.sin(2 * np.pi * (42 * d + 5 * (1 - np.exp(-d * 5)))) * np.exp(-d * 1.8))
    agua = (t > 0.7) * sum(np.sin(2 * np.pi * np.cumsum(f * (1 + 0.05 * np.sin(2 * np.pi * r * t + f))) / SR) * a for f, r, a in ((311, 3.1, 0.16), (466, 2.3, 0.12), (622, 4.2, 0.07))) * np.exp(-d * 0.8)
    return fundido(np.tanh(x + ola + agua), 0.02, 1.2)


def portal():
    """El portal abierto: agua que brilla, un acorde quieto que ondula."""
    def f(t):
        n = len(t)
        x = sum(np.sin(2 * np.pi * h * t + 1.6 * np.sin(2 * np.pi * r * t + h)) * a for h, r, a in ((78, 0.5, 0.4), (117, 0.75, 0.26), (234.5, 1, 0.12), (351, 1.25, 0.07), (702, 1.5, 0.03)))
        return np.tanh(x + paso_bajo(ruido(n), 16) * 0.5 * (1 + 0.4 * np.sin(2 * np.pi * 0.75 * t)))
    return en_bucle(f, 4)


def portal_pasar():
    """Cruzarlo: un chapuzón que se estira hasta desaparecer."""
    t = t_(1.7)
    n = len(t)
    fase = 2 * np.pi * np.cumsum(160 + 1500 * (t / 1.7) ** 2) / SR
    x = paso_bajo(ruido(n), 5) * np.exp(-t * 5) * 1.3 + np.sin(fase + 2 * np.sin(fase * 0.51)) * 0.34 * np.clip(t * 6, 0, 1) * np.clip((1.6 - t) * 1.6, 0, 1)
    x += paso_alto(ruido(n), 6) * 0.16 * np.clip(t, 0, 1) * np.clip((1.7 - t) * 2, 0, 1)
    return fundido(np.tanh(x), 0.004, 0.35)


def portal_cerrar():
    """Se apaga de golpe: el acorde se cae y chisporrotea lo que queda."""
    t = t_(1.5)
    n = len(t)
    fase = 2 * np.pi * np.cumsum(300 * np.exp(-t * 2.6) + 34) / SR
    crep = (s.rng.uniform(0, 1, n) > 0.996) * ruido(n) * 2 * np.exp(-t * 2.6)
    x = np.sin(fase + np.sin(fase * 2.01)) * np.exp(-t * 2.8) * 0.8 + ruido(n) * np.exp(-t * 26) * 0.7 + np.convolve(crep, np.exp(-np.arange(300) / 50), mode='same') * 0.5
    return fundido(np.tanh(x), 0.002, 0.3)


# ---------------------------------------------------------------- Venus
def gondola():
    """La góndola bajando, en bucle: el motor eléctrico, el cable que vibra y un clac cada vez que pasa un tramo."""
    def f(t):
        n = len(t)
        x = np.sin(2 * np.pi * 88 * t + 0.8 * np.sin(2 * np.pi * 44 * t)) * 0.42 + np.sin(2 * np.pi * 264 * t + 1.4 * np.sin(2 * np.pi * 3 * t)) * 0.1 + paso_bajo(ruido(n), 14) * 0.5
        x += np.sin(2 * np.pi * 612 * t + 2 * np.sin(2 * np.pi * 6 * t)) * 0.03
        for k in range(12):
            u = t - (0.25 + k * 0.5)
            x += (u > 0) * (np.sin(2 * np.pi * 190 * u) * np.exp(-np.clip(u, 0, 9) * 40) * 0.5 + np.sin(2 * np.pi * 1430 * u) * np.exp(-np.clip(u, 0, 9) * 60) * 0.16)
        return np.tanh(x)
    return en_bucle(f, 4)


def quemador():
    """La llamarada del globo: un chorro de gas ronco que se corta."""
    t = t_(1.5)
    n = len(t)
    e = np.minimum(1, t * 14) * np.clip((1.35 - t) * 3, 0, 1)
    return fundido(np.tanh((marron(n) * 1.3 + paso_bajo(ruido(n), 4) * 0.9 + paso_alto(ruido(n), 7) * 0.12) * (1 + 0.25 * np.sin(2 * np.pi * 17 * t)) * e + np.sin(2 * np.pi * 900 * t) * np.exp(-t * 60) * 0.4), 0.004, 0.2)


def condensador():
    """Cuatro ventiladores y, de vez en cuando, una gota."""
    def f(t):
        n = len(t)
        x = paso_bajo(ruido(n), 9) * 0.55 * (1 + 0.35 * np.sin(2 * np.pi * 14 * t)) + np.sin(2 * np.pi * 112 * t) * 0.2 + np.sin(2 * np.pi * 113.5 * t) * 0.2
        for c, g in ((0.6, 900), (1.7, 1240), (2.3, 1050), (3.4, 780)):
            u = t - c
            x += (u > 0) * np.sin(2 * np.pi * np.cumsum(g * (1 + 1.4 * np.exp(-np.clip(u, 0, 9) * 34))) / SR) * np.exp(-np.clip(u, 0, 9) * 24) * 0.4
        return np.tanh(x)
    return en_bucle(f, 4)


def cangrejo():
    """Pinzas de piedra que chocan, y un siseo de brasas."""
    t = t_(0.9)
    n = len(t)
    return fundido(np.tanh(chasquidos(t, (0.02, 0.13, 0.2, 0.42, 0.49), 420, 0.022, 0.5) * 1.1 + paso_alto(ruido(n), 6) * 0.13 * np.sin(np.pi * np.clip(t / 0.9, 0, 1)) + marron(n) * 0.3 * np.exp(-t * 5)), 0.002, 0.15)


def manta():
    """Un canto agudo y dulce, de tres notas que se enlazan, con eco de cielo abierto."""
    t = t_(3.6)
    e = np.minimum(1, t * 4) * np.clip((2.3 - t) / 0.9, 0, 1)
    tono = 392 + 131 * np.clip((t - 0.5) * 3, 0, 1) - 78 * np.clip((t - 1.3) * 2.4, 0, 1) + 6 * np.sin(2 * np.pi * 5.2 * t)
    fase = 2 * np.pi * np.cumsum(tono) / SR
    x = np.sin(fase + 0.7 * np.sin(fase * 0.5)) * 0.6 + np.sin(fase * 2 + 0.5 * np.sin(fase)) * 0.18 + np.sin(fase * 1.5) * 0.12 + paso_bajo(ruido(len(t)), 40) * 0.25
    return fundido(np.tanh(lejos(x * e, 0.33, 6, 5) * 0.9), 0.03, 0.8)


def coloso():
    """El rugido del coloso: una montaña que arrastra piedras y un horno abierto por dentro."""
    t = t_(4.2)
    n = len(t)
    e = np.minimum(1, t * 3) * np.clip((3.4 - t) / 1.7, 0, 1) ** 1.2
    baja = 1.15 - 0.2 * np.clip(t, 0, 3)
    x = np.zeros(n)
    for f, a in ((38, 0.9), (57.3, 0.7), (76.8, 0.45), (153, 0.2)):
        fase = 2 * np.pi * np.cumsum(f * baja * (1 + 0.03 * np.sin(2 * np.pi * 9 * t + f))) / SR
        x += np.sin(fase + 3 * np.sin(fase * 0.5) * (0.55 + 0.45 * np.sin(2 * np.pi * 17 * t))) * a
    grava = (s.rng.uniform(0, 1, n) > 0.995) * ruido(n) * 3
    x += marron(n) * 1.4 + np.convolve(grava, np.exp(-np.arange(700) / 150), mode='same') * 0.6
    return fundido(np.tanh(lejos(np.tanh(x * 1.6) * e, 0.36, 4, 12)), 0.01, 0.8)


def coloso_golpe():
    """Los dos puños contra el suelo: el golpe, el suelo que se raja y los cascotes que caen."""
    t = t_(3)
    n = len(t)
    x = np.sin(2 * np.pi * (30 * t + 5 * (1 - np.exp(-t * 11)))) * np.exp(-t * 2.4) * 1.3 + ruido(n) * np.exp(-t * 20) * 0.9 + marron(n) * 1.7 * np.exp(-t * 2.2)
    raja = (s.rng.uniform(0, 1, n) > 0.994 + 0.0055 * np.clip(t / 2.4, 0, 1)) * ruido(n) * 2.6
    x += np.convolve(raja, np.exp(-np.arange(500) / 90), mode='same') * np.exp(-t * 1.1) * 0.7
    return fundido(np.tanh(x * 1.2), 0.001, 0.7)


def coloso_lanza():
    """Arranca la piedra del suelo y la suelta: un crujido y un zumbido que se va."""
    t = t_(2)
    n = len(t)
    cruje = (s.rng.uniform(0, 1, n) > 0.993) * ruido(n) * 2.4 * (t < 0.7)
    x = np.convolve(cruje, np.exp(-np.arange(500) / 100), mode='same') + marron(n) * 0.9 * np.clip(1 - t / 0.9, 0, 1)
    u = np.clip(t - 0.8, 0, 9)
    x += (t > 0.8) * (paso_bajo(ruido(n), 7) * 1.6 * np.sin(np.pi * np.clip(u / 0.9, 0, 1)) + np.sin(2 * np.pi * np.cumsum(130 - 70 * np.clip(u, 0, 1)) / SR) * 0.4 * np.exp(-u * 3))
    return fundido(np.tanh(x), 0.004, 0.3)


def viento_venus():
    """El viento de Venus, en bucle: aire tan espeso que ruge como un mar, con el horno de abajo zumbando."""
    def f(t):
        n = len(t)
        racha = 0.7 + 0.2 * np.sin(2 * np.pi * t / 8) + 0.1 * np.sin(2 * np.pi * t / 8 * 3 + 2)
        x = marron(n) * 1.5 * racha + paso_bajo(ruido(n), 20) * 0.9 * racha
        x += np.sin(2 * np.pi * 43 * t + 1.5 * np.sin(2 * np.pi * t / 4)) * 0.22 + np.sin(2 * np.pi * 64.5 * t + 2 * np.sin(2 * np.pi * t / 8)) * 0.14
        aire_ = paso_bajo(ruido(n), 80); aire_ = aire_ / (np.abs(aire_).max() + 1e-9)
        for base, vaga, v, a in ((148, 30, 1, 0.2), (221, 40, 2, 0.12)):
            x += np.sin(2 * np.pi * np.cumsum((base + vaga * np.sin(2 * np.pi * t / 8 * v)) * (1 + 0.04 * aire_)) / SR) * a * np.clip(np.sin(2 * np.pi * t / 8 * v + base) * 0.7 + 0.3, 0, 1)
        return np.tanh(x * 0.9)
    return en_bucle(f, 8, 1.5)


def trueno_venus():
    """Un trueno dentro de las nubes: largo, sordo, que rueda varias veces."""
    t = t_(5.5)
    n = len(t)
    x = ruido(n) * np.exp(-t * 30) * 0.5
    for c, a, k in ((0, 1.3, 2.2), (0.55, 0.9, 1.8), (1.4, 0.8, 1.3), (2.5, 0.5, 1.1)):
        u = np.clip(t - c, 0, 9)
        x += (t >= c) * np.minimum(1, u * 14) * np.exp(-u * k) * a * (marron(n) * 1.5 + np.sin(2 * np.pi * (33 * u + 2 * (1 - np.exp(-u * 5)))) * 0.5)
    return fundido(np.tanh(x), 0.002, 1.2)


LISTA = {'gondola': (gondola, 32), 'quemador': (quemador, 40), 'condensador': (condensador, 16), 'cangrejo': (cangrejo, 16), 'manta': (manta, 64), 'coloso': (coloso, 96), 'coloso_golpe': (coloso_golpe, 80),
         'coloso_lanza': (coloso_lanza, 64), 'viento_venus': (viento_venus, 16), 'trueno_venus': (trueno_venus, 128),
         'despegue': (despegue, 96), 'motor_cohete': (motor_cohete, 80), 'aterrizaje': (aterrizaje, 48), 'cuenta_cohete': (cuenta_cohete, 32), 'aire': (aire, 16), 'poco_aire': (poco_aire, 16),
         'gravedad': (gravedad, 16), 'helio': (helio, 16), 'meteorito': (meteorito, 24), 'compuerta': (compuerta, 20), 'propulsor': (propulsor, 20), 'rover': (rover, 32),
         'viento_marte': (viento_marte, 16), 'selenita': (selenita, 16), 'selenita_dano': (selenita_dano, 16), 'reina_rugido': (reina_rugido, 64), 'escupir': (escupir, 20),
         'rayo_gravedad': (rayo_gravedad, 16), 'lanzar_gravedad': (lanzar_gravedad, 32),
         'geiser': (geiser, 48), 'batiscafo': (batiscafo, 24), 'sonar': (sonar, 48), 'arpon': (arpon, 24), 'calambre': (calambre, 24), 'rape': (rape, 20),
         'leviatan': (leviatan, 128), 'leviatan_carga': (leviatan_carga, 96),
         'nave_minera': (nave_minera, 32), 'laser_nave': (laser_nave, 40), 'dron_rebelde': (dron_rebelde, 16), 'dron_apunta': (dron_apunta, 32), 'dron_dispara': (dron_dispara, 40),
         'terraformador': (terraformador, 48), 'portal_giro': (portal_giro, 48), 'portal_cierre': (portal_cierre, 64), 'portal_abrir': (portal_abrir, 96), 'portal': (portal, 32),
         'portal_pasar': (portal_pasar, 32), 'portal_cerrar': (portal_cerrar, 48)}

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

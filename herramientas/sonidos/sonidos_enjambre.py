"""Sonidos de Voltaje: Enjambre, hechos con matemáticas: miles de piezas que se mueven, mastican, se juntan y golpean.

    python3 herramientas/sonidos/sonidos_enjambre.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_enjambre/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_enjambre.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, t_
from sonidos_feria import clic, metalico
from sonidos_infeccion import garganta
from sonidos_planeta import color, desde, golpe, lento

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'enjambre', 'src', 'main', 'resources', 'assets', 'voltaje_enjambre')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
os.makedirs(s.SONIDOS, exist_ok=True)
s.rng = np.random.default_rng(2701)
r = s.rng
PIEZA = ((1, 1), (2.1, 0.5), (3.7, 0.3), (5.9, 0.15))


def granos(t, n, a, b, f0, f1, k=0.3, cae=(150, 420)):
    """Muchas piezas diminutas que chocan: n clics repartidos entre a y b segundos."""
    x = np.zeros(len(t))
    for t0 in r.uniform(a, b, n):
        i = int(t0 * SR); m = min(len(t) - i, int(0.05 * SR)); u = np.arange(m) / SR; f = r.uniform(f0, f1)
        x[i:i + m] += k * r.uniform(0.3, 1) * np.exp(-u * r.uniform(*cae)) * np.sin(2 * np.pi * f * u + r.uniform(0, 6))
    return x


def tono(t, t0, d, f0, f1, k=1.0, curva=1.0):
    """Un zumbido que va de un tono a otro."""
    u = np.clip((t - t0) / d, 0, 1) ** curva; fa = 2 * np.pi * np.cumsum(f0 + (f1 - f0) * u) / SR; e = np.clip((t - t0) / 0.02, 0, 1) * np.clip((t0 + d - t) / min(0.1, d / 3), 0, 1)
    return k * e * (np.sin(fa) + 0.4 * np.sin(2.01 * fa) + 0.2 * np.sin(3.02 * fa))


def nota(t, t0, f, cae, k):
    u = desde(t, t0); return (t > t0) * k * np.clip(u / 0.006, 0, 1) * np.exp(-u * cae) * (np.sin(2 * np.pi * f * u) + 0.4 * np.sin(4 * np.pi * f * u) + 0.2 * np.sin(6 * np.pi * f * u))


def formar():
    """Se juntan: un chorro de piezas que sube de tono y encaja."""
    t = t_(3.2); n = len(t); x = tono(t, 0.02, 2.5, 48, 190, 0.5, 1.6) + color(n, (3200, 0.9, 1)) * np.clip(t / 2, 0, 1) * np.clip((2.7 - t) / 0.3, 0, 1) * 0.25
    for i in range(6):
        x += granos(t, 60 + i * 30, 0.05 + i * 0.4, 0.5 + i * 0.42, 900 + i * 260, 3200 + i * 500, 0.16)
    x += golpe(t, 2.62, 74, 9, 0.3) * 0.8 + metalico(t, 2.62, 310, 7, 0.5, PIEZA)
    for f, k in ((196, 0.3), (294, 0.22), (392, 0.18)):
        x += nota(t, 2.64, f, 5, k)
    return fundido(np.tanh(x * 1.2), 0.02, 0.25)


def absorber(v):
    """Mastican: un enjambre de clics que gira."""
    t = t_(0.62); n = len(t); g = 0.6 + 0.4 * np.sin(2 * np.pi * (9 + v) * t)
    x = (granos(t, 130, 0.0, 0.55, 1400 + 250 * v, 5200, 0.22) + color(n, (2100 + 300 * v, 0.7, 1)) * 0.2) * g + tono(t, 0.0, 0.62, 96 + 11 * v, 118 + 9 * v, 0.24)
    return fundido(np.tanh(x * 1.4), 0.03, 0.12)


def devorar(v):
    """¡Glup! El bloque se deshace y entra."""
    t = t_(0.5); f = (210, 180, 240)[v]; x = tono(t, 0.02, 0.2, f, f * 2.7, 0.6, 0.6) + granos(t, 90, 0.0, 0.22, 700, 3600, 0.3) + golpe(t, 0.004, 95, 26, 0.3) * 0.5 + metalico(t, 0.2, 620 + 90 * v, 30, 0.3, PIEZA)
    return fundido(np.tanh(x * 1.4), 0.002, 0.12)


def aprender():
    """Algo nuevo: las piezas repiten un acorde raro que sube."""
    t = t_(1.9); x = granos(t, 120, 0.0, 0.5, 2200, 6400, 0.1)
    for i, f in enumerate((233, 349, 466, 622, 932)):
        x += nota(t, 0.02 + i * 0.1, f, 3.4, 0.3 - i * 0.03) * (1 + 0.25 * np.sin(2 * np.pi * 13 * t))
    return fundido(np.tanh(x * 1.2), 0.003, 0.4)


def evolucion():
    """Evoluciona: el cuerpo entero se recoloca y estalla en luz."""
    t = t_(2.6); n = len(t); x = tono(t, 0.02, 1.0, 60, 320, 0.45, 2) + granos(t, 320, 0.05, 1.0, 800, 5200, 0.15) + color(n, (4200, 0.9, 1)) * np.clip(t, 0, 1) ** 2 * (t < 1.02) * 0.4
    x += golpe(t, 1.02, 58, 6, 0.4)
    for i, f in enumerate((196, 294, 392, 587, 784, 1175)):
        x += nota(t, 1.02 + i * 0.035, f, 2.1, 0.27 - i * 0.025) * (1 + 0.2 * np.sin(2 * np.pi * (7 + i) * t))
    return fundido(np.tanh(x * 1.15), 0.01, 0.5)


def pincho(v):
    """¡Shhk! Una púa que atraviesa el suelo."""
    t = t_(0.5); n = len(t); f = (520, 610, 460)[v]; e = (t > 0.01) * np.exp(-desde(t, 0.01) * 24)
    x = color(n, (4600, 0.9, 1), (1500, 0.8, 0.7)) * e * 1.1 + metalico(t, 0.012, f, 15, 0.7, ((1, 1), (2.76, 0.6), (5.4, 0.45), (8.9, 0.25))) + golpe(t, 0.004, 120, 30, 0.6) * 0.7
    return fundido(np.tanh(x * 1.3), 0.001, 0.1)


def tentaculo():
    """Un latigazo de metal: eslabones que pasan deprisa y el chasquido."""
    t = t_(0.8); n = len(t); u = np.clip(t / 0.22, 0, 1); x = color(n, (1900, 0.9, 1)) * np.sin(np.pi * np.clip(t / 0.3, 0, 1)) * 0.6 + tono(t, 0.0, 0.26, 130, 520, 0.3, 1.5)
    for i in range(16):
        x += metalico(t, 0.01 + 0.24 * (i / 16) ** 0.8, 500 + i * 42, 60, 0.2, PIEZA)
    x += clic(t, 0.25, 2600, 0.9, 60, 1.1) + metalico(t, 0.25, 380, 13, 0.5, PIEZA) + 0 * u
    return fundido(np.tanh(x * 1.4), 0.004, 0.2)


def martillo():
    """El yunque cae: un golpe sordo que lo mueve todo, y el metal que vibra."""
    t = t_(1.8); n = len(t); x = golpe(t, 0.003, 38, 4.5, 0.7) * 1.5 + golpe(t, 0.003, 90, 16, 0.5) + metalico(t, 0.004, 176, 4.4, 0.7, ((1, 1), (2.4, 0.5), (3.9, 0.4), (6.6, 0.2))) + color(n, (420, 1, 1)) * np.exp(-t * 5) * 0.7 + granos(t, 160, 0.03, 0.9, 500, 2600, 0.2)
    return fundido(np.tanh(x * 1.5), 0.001, 0.5)


def dolor(v):
    """Le arrancan piezas: un chasquido y una lluvia que tintinea."""
    t = t_(0.55); f = (330, 290, 370)[v]; x = metalico(t, 0.002, f, 22, 0.7, PIEZA) + granos(t, 60, 0.0, 0.3, 1800, 6200, 0.3, (60, 160)) + tono(t, 0.0, 0.22, f * 1.3, f * 0.6, 0.35)
    return fundido(np.tanh(x * 1.4), 0.001, 0.15)


def vacio():
    """Sin fuerzas: el zumbido se apaga."""
    t = t_(0.8); x = tono(t, 0.0, 0.5, 210, 70, 0.5, 0.7) + granos(t, 26, 0.0, 0.5, 900, 2400, 0.25) + nota(t, 0.5, 92, 9, 0.4)
    return fundido(np.tanh(x * 1.3), 0.004, 0.2)


def caida():
    """La cápsula entrando en la atmósfera: un rugido que no deja de crecer."""
    t = t_(6.6); n = len(t); k = np.clip(t / 6.4, 0, 1); x = color(n, (150, 1, 1), (520, 0.9, 0.7), (2600, 0.9, 0.35)) * (0.25 + 0.9 * k ** 1.6) * (1 + 0.3 * lento(n, 0.07, 1))
    f = 900 - 620 * k ** 1.3; x += 0.2 * k * np.sin(2 * np.pi * np.cumsum(f) / SR) + 0.25 * k * np.sin(2 * np.pi * np.cumsum(46 + 20 * k) / SR)
    for t0 in np.arange(3.0, 6.2, 0.6):
        u = desde(t, t0); x += (t > t0) * (u < 0.26) * 0.16 * np.sign(np.sin(2 * np.pi * 740 * u)) * np.clip((0.26 - u) / 0.03, 0, 1)
    return fundido(np.tanh(x * 1.2), 0.5, 0.12)


def impacto():
    """El choque: el mundo entero cruje y luego llueven piedras."""
    t = t_(4.6); n = len(t); x = golpe(t, 0.003, 27, 1.7, 0.8) * 1.9 + golpe(t, 0.01, 61, 5, 0.7) + color(n, (120, 1, 1), (700, 1, 0.6)) * np.exp(-t * 1.5) * 1.3 + metalico(t, 0.02, 128, 2.2, 0.6, ((1, 1), (2.3, 0.6), (3.8, 0.4), (6.1, 0.2)))
    for t0 in r.uniform(0.5, 3.4, 46):
        x += golpe(t, t0, r.uniform(70, 190), r.uniform(24, 60), 0.8) * r.uniform(0.05, 0.22)
    x += granos(t, 200, 1.0, 4.0, 700, 3000, 0.07)
    return fundido(np.tanh(x * 1.4), 0.001, 1.0)


def voz(v):
    """Muchas voces a la vez, bajito: no se entiende, se siente."""
    t = t_(1.1); n = len(t); x = np.zeros(n)
    for i, t0 in enumerate(r.uniform(0.0, 0.5, 5)):
        d = r.uniform(0.3, 0.5); u = desde(t, t0); e = (t > t0) * np.clip(u / 0.05, 0, 1) * np.clip((d - u) / 0.12, 0, 1); f = (96, 121, 144, 81, 192)[i] * (1 + 0.05 * np.sin(2 * np.pi * r.uniform(3, 7) * u))
        x += e * garganta(t, f * np.ones(n), ((r.uniform(300, 700), 0.3, 1), (r.uniform(900, 1700), 0.25, 0.7), (2700, 0.3, 0.3)), 0.6, 0.6) * 0.5
    x += granos(t, 50, 0.0, 0.9, 2400, 6000, 0.05); eco = np.zeros(n); q = int(0.11 * SR); eco[q:] = x[:-q] * 0.5
    return fundido(np.tanh((x + eco) * 1.3), 0.03, 0.3)


def capsula():
    """La cápsula suelta su masa: la válvula y un chorro de piezas."""
    t = t_(1.3); n = len(t); x = clic(t, 0.01, 1800, 0.8, 90, 0.8) + metalico(t, 0.012, 240, 12, 0.5, PIEZA) + color(n, (2800, 0.9, 1)) * np.exp(-desde(t, 0.05) * 3.5) * (t > 0.05) * 0.4 + granos(t, 260, 0.08, 1.0, 900, 4200, 0.2) + tono(t, 0.08, 0.9, 300, 120, 0.2)
    return fundido(np.tanh(x * 1.3), 0.002, 0.25)


def nube():
    """Una nube que sale disparada: un zumbido de avispas de metal que pasa de largo."""
    t = t_(1.3); n = len(t); e = np.clip(t / 0.08, 0, 1) * np.exp(-np.clip(t - 0.35, 0, None) * 3.2); x = np.zeros(n)
    for i in range(9):
        f = r.uniform(150, 330) * (1 + 0.25 * np.exp(-t * 2.5) + 0.04 * np.sin(2 * np.pi * r.uniform(9, 23) * t + r.uniform(0, 6))); x += 0.13 * np.sign(np.sin(2 * np.pi * np.cumsum(f) / SR)) * (0.6 + 0.4 * np.sin(2 * np.pi * r.uniform(14, 30) * t))
    x = (x + color(n, (2600, 0.8, 1)) * 0.4) * e + granos(t, 170, 0.0, 0.9, 1600, 5600, 0.16)
    return fundido(np.tanh(x * 1.1), 0.01, 0.3)


def piel():
    """Las chapas se dan la vuelta una detrás de otra, como una persiana, y la última encaja."""
    t = t_(0.95); x = tono(t, 0.0, 0.6, 140, 260, 0.2)
    for i in range(26):
        t0 = 0.02 + 0.56 * (i / 26) ** 0.85; x += metalico(t, t0, 620 + i * 26, 70, 0.22, PIEZA) + clic(t, t0, 3000 + 60 * i, 0.9, 130, 0.25)
    x += metalico(t, 0.62, 350, 12, 0.7, PIEZA) + golpe(t, 0.62, 120, 26, 0.5) * 0.5
    return fundido(np.tanh(x * 1.3), 0.003, 0.2)


def liquido():
    """Se derrite: burbujas que bajan de tono y un chapoteo espeso."""
    t = t_(0.9); n = len(t); x = color(n, (620, 0.8, 1)) * np.sin(np.pi * np.clip(t / 0.5, 0, 1)) * 0.5
    for i in range(15):
        t0 = 0.02 + 0.55 * r.uniform(); u = desde(t, t0); f0 = r.uniform(170, 520); x += (t > t0) * 0.34 * np.exp(-u * 26) * np.sin(2 * np.pi * (f0 * u + f0 * 3.2 * u * u))
    x += tono(t, 0.0, 0.5, 210, 64, 0.4, 0.8) + granos(t, 60, 0.0, 0.5, 900, 2600, 0.1)
    return fundido(np.tanh(x * 1.4), 0.006, 0.2)


def transformar():
    """Todo el cuerpo se recoloca: un torbellino de piezas que sube, un vacío y el golpe de encajar."""
    t = t_(1.25); n = len(t); u = np.clip(t / 0.55, 0, 1); x = (color(n, (1700, 0.9, 1)) * 0.5 + granos(t, 260, 0.0, 0.56, 900, 4600, 0.2)) * u ** 1.5 * (t < 0.56) + tono(t, 0.0, 0.56, 80, 420, 0.4, 1.8)
    x += (golpe(t, 0.6, 82, 11, 0.5) + metalico(t, 0.6, 265, 8, 0.6, PIEZA)) + nota(t, 0.6, 220, 6, 0.2) + nota(t, 0.6, 330, 6, 0.15)
    for i in range(7):
        x += metalico(t, 0.62 + 0.03 * i, 500 + 90 * i, 50, 0.14, PIEZA)
    return fundido(np.tanh(x * 1.3), 0.006, 0.3)


def nucleo():
    """El cuerpo revienta, llueven piezas, y queda el latido del núcleo."""
    t = t_(2.6); n = len(t); x = golpe(t, 0.003, 46, 6, 0.8) * 1.5 + color(n, (900, 1, 1), (3600, 0.9, 0.6)) * np.exp(-t * 7) * 1.1 + metalico(t, 0.01, 210, 6, 0.6, PIEZA) + granos(t, 300, 0.05, 1.5, 1100, 5200, 0.2, (60, 220))
    for t0 in (0.9, 1.12, 1.7, 1.92):
        x += golpe(t, t0, 56, 15, 0.4) * 0.8 + nota(t, t0, 168, 12, 0.18)
    return fundido(np.tanh(x * 1.3), 0.001, 0.4)


def cria(v):
    """Una cría: patitas que repiquetean y un gorjeo de metal que pregunta."""
    t = t_(0.5); x = granos(t, 34, 0.0, 0.3, 2600, 6400, 0.14); f = (720, 880, 640)[v]
    for i in range(3 + v % 2):
        t0 = 0.03 + i * 0.085; x += tono(t, t0, 0.07, f * (1 + 0.14 * i), f * (1.35 + 0.16 * i), 0.34)
    for i in range(7):
        x += metalico(t, 0.01 + 0.045 * i, 1500 + 130 * (i % 3), 90, 0.12, PIEZA)
    return fundido(np.tanh(x * 1.3), 0.002, 0.15)


def nido():
    """El nido respira y crece: algo enorme y blando que se estira, y costillas que encajan."""
    t = t_(2.2); n = len(t); x = tono(t, 0.0, 1.7, 52, 112, 0.5, 1.4) * (1 + 0.3 * np.sin(2 * np.pi * 5 * t)) + color(n, (460, 0.9, 1)) * np.sin(np.pi * np.clip(t / 1.8, 0, 1)) * 0.5 + granos(t, 300, 0.1, 1.6, 700, 3600, 0.14)
    for i in range(8):
        t0 = 0.3 + 1.2 * (i / 8) ** 0.8; x += metalico(t, t0, 190 + 24 * i, 14, 0.34, PIEZA) + golpe(t, t0, 92, 26, 0.5) * 0.3
    for f, k in ((147, 0.3), (220, 0.22), (330, 0.16)):
        x += nota(t, 1.6, f, 5, k)
    return fundido(np.tanh(x * 1.25), 0.02, 0.4)


def carga():
    """El rifle se carga: un silbido que sube y chispas cada vez más juntas."""
    t = t_(1.3); n = len(t); k = np.clip(t / 1.2, 0, 1); x = tono(t, 0.0, 1.28, 180, 1500, 0.34, 1.7) * (0.3 + 0.7 * k) + color(n, (5200, 0.8, 1)) * k ** 2 * 0.22
    for t0 in 1.2 * np.sqrt(r.uniform(0, 1, 60)):
        x += clic(t, t0, r.uniform(2400, 5200), 0.9, 160, 0.3)
    return fundido(np.tanh(x * 1.2), 0.02, 0.04)


def rayo(v):
    """¡Zzzak! Una descarga que restalla y se queda crepitando."""
    t = t_(0.75); n = len(t); u = np.exp(-t * (11 + 2 * v)); f = 118 + 14 * v; z = np.sign(np.sin(2 * np.pi * f * t + 3 * np.sin(2 * np.pi * 37 * t))) * (0.4 + 0.6 * (np.sin(2 * np.pi * (61 + 9 * v) * t) > 0))
    x = color(n, (6200, 1, 1), (2300, 1, 0.9)) * u * 1.3 + 0.34 * z * np.exp(-t * 6) + golpe(t, 0.002, 130, 26, 0.7) * 0.8
    for t0 in r.uniform(0.05, 0.55, 26):
        x += clic(t, t0, r.uniform(3000, 7000), 0.9, 190, 0.5 * np.exp(-t0 * 3))
    return fundido(np.tanh(x * 1.5), 0.001, 0.15)


def red():
    """El lanzador: un corcho de aire y la red que se abre silbando."""
    t = t_(0.8); n = len(t); x = golpe(t, 0.003, 105, 18, 0.7) * 1.2 + color(n, (900, 0.9, 1)) * np.exp(-t * 16) * 1.1 + color(n, (2700, 0.7, 1)) * np.sin(np.pi * np.clip((t - 0.06) / 0.45, 0, 1)) * (0.6 + 0.4 * np.sin(2 * np.pi * 27 * t)) * 0.5
    for i in range(6):
        x += metalico(t, 0.1 + 0.05 * i, 900 + 160 * i, 40, 0.14, PIEZA)
    return fundido(np.tanh(x * 1.4), 0.001, 0.2)


def radio():
    """Un walkie: el pitido, estática y una voz que no se entiende."""
    t = t_(1.5); n = len(t); x = tono(t, 0.0, 0.08, 1250, 1250, 0.4) + tono(t, 1.34, 0.1, 980, 980, 0.4) + color(n, (1900, 0.6, 1)) * (t > 0.08) * (t < 1.34) * 0.14
    for i, t0 in enumerate((0.16, 0.34, 0.5, 0.74, 0.9, 1.08)):
        d = 0.13 + 0.05 * (i % 2); u = desde(t, t0); e = (t > t0) * np.clip(u / 0.02, 0, 1) * np.clip((d - u) / 0.04, 0, 1); f = (128, 118, 134, 126, 112, 104)[i] * np.ones(n)
        x += e * garganta(t, f, (((520, 700, 400, 640, 480, 560)[i], 0.25, 1), ((1500, 1150, 1900, 1300, 1700, 1000)[i], 0.2, 0.9), (2600, 0.3, 0.3)), 0.5, 0.5) * 0.9
    # por un altavoz pequeño: sin graves y roto
    x = np.clip(np.tanh(x * 2.4), -0.72, 0.72); b = np.zeros(n); q = 14
    suma = np.cumsum(np.concatenate([np.zeros(q), x])); b = (suma[q:] - suma[:-q]) / q
    return fundido((x - b) * 0.9, 0.002, 0.03)


def alarma():
    """La alarma de los cazadores: dos tonos que se clavan, cada vez más encima."""
    t = t_(2.2); n = len(t); x = np.zeros(n)
    for i, t0 in enumerate(np.arange(0.0, 2.0, 0.34)):
        u = desde(t, t0); f = 620 if i % 2 == 0 else 466; e = (t > t0) * np.clip(u / 0.01, 0, 1) * np.clip((0.3 - u) / 0.04, 0, 1); x += 0.3 * e * (np.sign(np.sin(2 * np.pi * f * u)) * 0.6 + np.sin(2 * np.pi * f * 2 * u) * 0.5 + 0.4 * np.sin(2 * np.pi * f * 0.5 * u)) * (0.65 + 0.06 * i)
    eco = np.zeros(n); q = int(0.17 * SR); eco[q:] = x[:-q] * 0.4
    return fundido(np.tanh((x + eco) * 1.2), 0.003, 0.2)


def reina():
    """El chillido de la reina: una garganta de metal enorme, con miles de piezas temblando dentro."""
    t = t_(2.6); n = len(t); u = np.clip(t / 2.3, 0, 1); f = 88 + 150 * np.sin(np.pi * np.clip(u * 1.1, 0, 1)) ** 2 + 7 * np.sin(2 * np.pi * 31 * t); e = np.clip(t / 0.06, 0, 1) * np.clip((2.4 - t) / 0.7, 0, 1)
    x = garganta(t, f, ((760, 0.25, 1), (1650, 0.2, 1), (3300, 0.25, 0.8)), 0.8, 0.7) * e * 1.1 + 0.26 * e * np.sin(2 * np.pi * np.cumsum(f * 6.3) / SR) * (0.5 + 0.5 * np.sin(2 * np.pi * 43 * t)) + 0.3 * e * np.sin(2 * np.pi * np.cumsum(f * 0.5) / SR)
    x += granos(t, 420, 0.0, 2.1, 1500, 6200, 0.12) + golpe(t, 0.003, 52, 7, 0.6) * 0.7; eco = np.zeros(n); q = int(0.19 * SR); eco[q:] = x[:-q] * 0.42
    return fundido(np.tanh((x + eco) * 1.3), 0.004, 0.45)


def titan():
    """El titán se pone en pie: placas enormes que suben, un rugido grave y el pie que cae."""
    t = t_(3.0); n = len(t); u = np.clip(t / 1.7, 0, 1); x = tono(t, 0.0, 1.8, 34, 96, 0.6, 1.5) + color(n, (210, 1, 1), (900, 0.9, 0.5)) * u * (t < 1.75) * 0.6 + granos(t, 420, 0.0, 1.7, 500, 3200, 0.16)
    for i in range(11):
        t0 = 0.1 + 1.5 * (i / 11) ** 0.8; x += metalico(t, t0, 120 + 17 * i, 9, 0.4, PIEZA) + golpe(t, t0, 74, 20, 0.6) * 0.35
    e = np.clip((t - 0.9) / 0.2, 0, 1) * np.clip((2.6 - t) / 0.7, 0, 1); x += e * garganta(t, (62 + 22 * np.sin(np.pi * np.clip((t - 0.9) / 1.6, 0, 1))) * np.ones(n), ((330, 0.3, 1), (780, 0.25, 0.8), (1900, 0.3, 0.3)), 0.7, 0.6) * 1.0
    x += golpe(t, 1.78, 30, 3.2, 0.8) * 1.8 + color(n, (380, 1, 1)) * np.exp(-desde(t, 1.78) * 5) * (t > 1.78) * 0.9 + metalico(t, 1.78, 96, 3, 0.6, PIEZA)
    return fundido(np.tanh(x * 1.35), 0.01, 0.6)


VARIOS = {'cria': (cria, 3), 'rayo': (rayo, 2), 'absorber': (absorber, 3), 'devorar': (devorar, 3), 'pincho': (pincho, 3), 'dolor': (dolor, 3), 'voz': (voz, 3)}
TODOS = {f'{n}_{i}': (lambda f=f, i=i: f(i)) for n, (f, c) in VARIOS.items() for i in range(c)}
LISTA = {n: [f'{n}_{i}' for i in range(c)] for n, (f, c) in VARIOS.items()}
SUELTOS = {'nido': nido, 'carga': carga, 'red': red, 'radio': radio, 'alarma': alarma, 'reina': reina, 'titan': titan, 'formar': formar, 'aprender': aprender, 'evolucion': evolucion, 'tentaculo': tentaculo, 'martillo': martillo, 'vacio': vacio, 'caida': caida, 'impacto': impacto, 'capsula': capsula, 'nube': nube, 'piel': piel, 'liquido': liquido, 'transformar': transformar, 'nucleo': nucleo}
TODOS.update(SUELTOS); LISTA.update({n: [n] for n in SUELTOS})
LEJOS = {'carga': 28, 'rayo': 40, 'red': 32, 'radio': 20, 'alarma': 64, 'reina': 64, 'titan': 64, 'nido': 24, 'formar': 24, 'caida': 96, 'impacto': 128, 'martillo': 32, 'pincho': 24, 'tentaculo': 24, 'nube': 24, 'transformar': 24, 'nucleo': 40}


if __name__ == '__main__':
    for nombre, f in TODOS.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
    json.dump({n: {'sounds': [{'name': f'voltaje_enjambre:{a}', 'attenuation_distance': LEJOS.get(n, 16)} for a in l], 'subtitle': f'subtitles.voltaje_enjambre.{n}'} for n, l in LISTA.items()}, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(TODOS))

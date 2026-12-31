"""Los sonidos del Ciberespacio (Cromo 0.5.0) y su música, hechos con matemáticas.
    python3 herramientas/sonidos/sonidos_ciber.py [nombres]
sonidos_cromo.py los mete en sounds.json.
"""
import os
import sys

import numpy as np

import sonidos as s
import sonidos_ciudad as ciu
import sonidos_cromo as sc
from sonidos import SR, fundido, paso_alto, paso_bajo, ruido, t_
from sonidos_ciudad import env, hz, mete, sierra, tono
from sonidos_cromo import chispa, desde, fm, golpe, pitido

TAU = 2 * np.pi


def bits(x, cada=8, niveles=12):
    """Lo estropea a propósito: menos muestras y menos escalones, que suene a ordenador."""
    y = np.repeat(x[::cada], cada)[:len(x)]
    return np.round(y * niveles) / niveles


def cuadrada(f, t):
    return np.sign(np.sin(TAU * np.cumsum(np.broadcast_to(f, t.shape)) / SR))


def inmersion():
    """La caída: el tono se hunde, un túnel de aire y cuatro notas al otro lado."""
    t = t_(3.4); n = len(t)
    baja = 60 + 700 * np.exp(-t * 1.5)
    x = (fm(baja, t, 1.01, 2.2) * 0.34 + fm(baja * 0.5, t, 2.01, 1.6) * 0.3) * np.clip(t * 5, 0, 1) * np.clip((2.4 - t) * 2, 0, 1)
    x += paso_alto(paso_bajo(ruido(n), 5), 40) * np.clip(t / 1.5, 0, 1) ** 2 * np.clip((1.95 - t) * 6, 0, 1) * 1.1
    x += bits(fm(1400 - 500 * t, t, 3.01, 3), 14, 5) * np.clip(np.sin(TAU * 9 * t), 0, 1) * np.clip((1.8 - t) * 2, 0, 1) * 0.1
    x += golpe(t, 1.9, 44, 3.5, 0.6) * 1.1
    for i, m in enumerate((62, 69, 74, 81)):
        x += tono(t, 1.95 + i * 0.11, hz(m), 1.4, 2.6) * 0.17
    return fundido(np.tanh(x * 1.1), 0.01, 0.5)


def desconexion():
    """La vuelta: sube, y un acorde limpio."""
    t = t_(2.2); n = len(t)
    sube = 80 + 900 * np.clip(t / 0.8, 0, 1) ** 2
    x = fm(sube, t, 1.5, 1.6) * 0.32 * np.clip(t * 8, 0, 1) * np.clip((0.85 - t) * 14, 0, 1) + paso_alto(paso_bajo(ruido(n), 4), 30) * np.clip(t / 0.8, 0, 1) ** 2 * np.clip((0.88 - t) * 12, 0, 1) * 0.6
    x += golpe(t, 0.85, 62, 9, 0.4) * 0.7
    for i, m in enumerate((67, 74, 79)):
        x += tono(t, 0.88 + i * 0.05, hz(m), 1.2, 3) * 0.2
    return fundido(np.tanh(x), 0.01, 0.3)


def expulsado():
    """Te echan: el sonido se rompe a trozos y se apaga de golpe."""
    t = t_(1.9); n = len(t)
    x = bits(fm(320 * np.exp(-t * 1.6) + 40, t, 1.41, 5), 18, 4) * 0.5 + bits(ruido(n), 26, 3) * 0.35 * (np.sin(TAU * 13 * t) > 0.1)
    x *= np.clip((1.15 - t) * 9, 0, 1) * (1 - 0.85 * ((t * 11 % 1) > 0.72))
    x += golpe(t, 1.12, 40, 6, 1.0) * 1.0 + pitido(t, 1.25, 2900, 0.5) * 0.12 * np.exp(-desde(t, 1.25) * 5)
    return fundido(np.tanh(x * 1.2), 0.002, 0.2)


def pulso():
    t = t_(0.34)
    x = fm(1700 * np.exp(-t * 16) + 190, t, 1.5, 1.8) * np.exp(-t * 11) * 0.7 + cuadrada(880 * np.exp(-t * 9) + 110, t) * np.exp(-t * 18) * 0.2 + golpe(t, 0, 120, 30, 0.5) * 0.4
    return fundido(np.tanh(x * 1.2), 0.001, 0.06)


def salto_paquete():
    t = t_(0.55); n = len(t)
    x = bits(fm(260 + 2600 * np.clip(t / 0.16, 0, 1) ** 2, t, 2.01, 1.4), 5, 9) * np.clip((0.18 - t) * 30, 0, 1) * 0.5
    x += paso_alto(ruido(n), 4) * np.clip(t / 0.15, 0, 1) ** 2 * np.exp(-desde(t, 0.15) * 14) * 0.5 + fm(2300 * np.exp(-desde(t, 0.18) * 6) + 160, t, 1.01, 1.5) * (t > 0.18) * np.exp(-desde(t, 0.18) * 12) * 0.5 + golpe(t, 0.18, 88, 18, 0.4) * 0.6
    return fundido(np.tanh(x * 1.1), 0.002, 0.08)


def parche():
    t = t_(1.1)
    x = sum(tono(t, i * 0.07, hz(m), 0.9, 4.5) * 0.24 for i, m in enumerate((72, 76, 79, 84, 88))) + fm(420 + 500 * t, t, 2, 0.8) * 0.1 * np.sin(np.pi * np.clip(t / 0.7, 0, 1))
    return fundido(np.tanh(x), 0.004, 0.2)


def muro_cae():
    """El cortafuegos se deshace: cristales y un bajón."""
    t = t_(1.7); n = len(t)
    x = golpe(t, 0, 50, 5, 0.9) * 0.9 + fm(900 * np.exp(-t * 2.6) + 50, t, 1.41, 3) * np.exp(-t * 2.6) * 0.4
    r = np.random.default_rng(31)
    for _ in range(26):
        t0 = r.uniform(0.02, 1.0); x += tono(t, t0, r.uniform(1400, 5200), 0.4, r.uniform(9, 20), ((1, 1), (2.7, 0.3))) * r.uniform(0.04, 0.13) * (1.2 - t0)
    x += bits(ruido(n), 10, 6) * np.exp(-t * 4) * 0.22
    return fundido(np.tanh(x * 1.1), 0.002, 0.3)


def laser_red():
    t = t_(0.6)
    x = (cuadrada(118, t) * 0.24 + fm(236, t, 5.02, 3) * 0.4 + chispa(t, 0.99, 2) * 0.4) * np.exp(-t * 6)
    return fundido(np.tanh(x * 1.5), 0.001, 0.12)


def rastro():
    """La alarma de que te están siguiendo la pista."""
    t = t_(1.5)
    x = np.zeros(len(t))
    for i in range(3):
        u = desde(t, i * 0.42); on = (t > i * 0.42) * np.clip((0.34 - u) * 30, 0, 1) * np.clip(u * 200, 0, 1)
        x += on * (cuadrada(740 - 230 * np.clip(u / 0.3, 0, 1), t) * 0.22 + fm(370 - 115 * np.clip(u / 0.3, 0, 1), t, 1.01, 1.5) * 0.4)
    return fundido(np.tanh(paso_bajo(x, 2) * 1.2), 0.002, 0.1)


def codigo_tecla():
    t = t_(0.13)
    return fundido(pitido(t, 0, 1320, 0.05) * 0.35 + golpe(t, 0, 300, 60, 0.8) * 0.5, 0.001, 0.03)


def codigo_bien():
    t = t_(0.9)
    return fundido(np.tanh(sum(tono(t, i * 0.08, hz(m), 0.6, 6) * 0.3 for i, m in enumerate((74, 78, 81, 86))) + golpe(t, 0.24, 90, 18, 0.3) * 0.35), 0.002, 0.15)


def codigo_mal():
    t = t_(0.7)
    x = (cuadrada(155, t) + cuadrada(164, t)) * 0.24 * ((t < 0.2) | ((t > 0.27) & (t < 0.6)))
    return fundido(np.tanh(paso_bajo(x, 4) * 1.6), 0.002, 0.08)


def virus():
    """Un chillido de datos: tres sílabas que no se entienden."""
    t = t_(0.62)
    x = np.zeros(len(t))
    for i, (t0, f0, f1, d) in enumerate(((0, 620, 980, 0.13), (0.16, 1100, 540, 0.12), (0.31, 700, 1500, 0.2))):
        u = np.clip((t - t0) / d, 0, 1); x += bits(fm(f0 + (f1 - f0) * u, t, 1.5 + i * 0.7, 2.6), 9, 6) * np.sin(np.pi * u) * 0.5
    return fundido(x, 0.002, 0.08)


def virus_golpe():
    t = t_(0.24)
    return fundido(np.tanh(bits(fm(900 * np.exp(-t * 14) + 180, t, 2.3, 4), 8, 6) * np.exp(-t * 15) * 0.7 + golpe(t, 0, 170, 34, 0.8) * 0.5), 0.001, 0.05)


def virus_muere():
    t = t_(0.9); n = len(t)
    x = bits(fm(1300 * np.exp(-t * 4) + 60, t, 1.41, 4), 12, 5) * np.exp(-t * 3.4) * 0.5 * (1 - 0.7 * ((t * 17 % 1) > 0.6)) + bits(ruido(n), 14, 4) * np.exp(-t * 7) * 0.3
    for i, f in enumerate((1568, 1175, 784, 523)):
        x += pitido(t, 0.12 + i * 0.09, f, 0.07) * 0.18
    return fundido(np.tanh(x * 1.1), 0.002, 0.15)


def rastreador():
    """Un gruñido de máquina con un radar detrás."""
    t = t_(1.0)
    x = np.tanh(3 * fm(74 + 22 * np.sin(TAU * 1.4 * t), t, 1.01, 3)) * (0.6 + 0.4 * np.sin(TAU * 31 * t)) * 0.4 * np.sin(np.pi * np.clip(t / 0.95, 0, 1)) ** 0.5
    x += tono(t, 0.08, 1960, 0.7, 7) * 0.2
    return fundido(bits(x, 4, 20), 0.01, 0.15)


def troyano():
    """La caja se abre: un engaño alegre que se tuerce."""
    t = t_(1.4)
    x = sum(tono(t, i * 0.1, hz(m), 0.3, 7) * 0.25 for i, m in enumerate((76, 79, 84)))
    x += np.tanh(3 * fm(220 * np.exp(-desde(t, 0.36) * 1.5) + 40, t, 1.06, 4)) * (t > 0.36) * np.exp(-desde(t, 0.36) * 2.6) * 0.5 + golpe(t, 0.36, 58, 8, 0.8) * 0.7
    return fundido(np.tanh(x * 1.1), 0.002, 0.2)


def daemon():
    """El rugido del jefe: un coro de voces graves rotas."""
    t = t_(2.8); n = len(t)
    e = np.clip(t * 7, 0, 1) * np.clip((2.6 - t) * 1.2, 0, 1)
    f = 52 * (1 + 0.22 * np.sin(TAU * 0.55 * t) - 0.1 * t / 2.8)
    x = sum(np.tanh(4 * fm(f * k, t, r, i)) * a for k, r, i, a in ((1, 1.005, 3, 0.36), (1.5, 2.01, 2.2, 0.22), (2.02, 1.41, 3, 0.18), (3.97, 1.5, 2, 0.1)))
    # la boca: se abre y se cierra
    boca = 0.5 + 0.5 * np.sin(TAU * 0.9 * t - 1.2)
    x = paso_bajo(x, 9) * (1 - boca) + paso_bajo(x, 2) * boca
    x += bits(paso_alto(ruido(n), 6), 16, 4) * 0.16 * boca
    return fundido(np.tanh(x * e * 1.7), 0.01, 0.3) * 0.95


def daemon_escudo():
    t = t_(1.5)
    x = golpe(t, 0, 66, 8, 0.6) * 0.7 + sum(a * np.sin(TAU * f * t + 2 * np.sin(TAU * 7 * t)) * np.exp(-t * c) for f, a, c in ((311, 0.3, 2.4), (467, 0.22, 3), (698, 0.18, 3.6), (1244, 0.1, 5))) + chispa(t, 0.996, 3) * 0.25 * np.exp(-t * 3)
    return fundido(np.tanh(x * 1.2), 0.002, 0.3)


def daemon_onda():
    t = t_(1.6); n = len(t)
    x = golpe(t, 0, 38, 3, 1.2) * 1.2 + np.tanh(3 * fm(150 * np.exp(-t * 2.6) + 34, t, 1.01, 3)) * np.exp(-t * 2.4) * 0.5 + paso_alto(paso_bajo(ruido(n), 7), 50) * np.exp(-t * 2.2) * 0.8
    return fundido(np.tanh(x * 1.3), 0.002, 0.3)


def daemon_carga():
    """Coge fuerza para el rayo."""
    t = t_(1.5)
    k = np.clip(t / 1.4, 0, 1)
    x = (fm(110 + 1500 * k ** 2.4, t, 1.01, 2.4) * 0.4 + cuadrada(55 + 750 * k ** 2.4, t) * 0.1) * k ** 0.7 * (0.6 + 0.4 * np.sin(TAU * np.cumsum(8 + 30 * k) / SR)) + chispa(t, 0.993, 2) * k * 0.4
    return fundido(np.tanh(x * 1.2), 0.02, 0.04)


def daemon_rayo():
    t = t_(2.4); n = len(t)
    e = np.clip(t * 60, 0, 1) * np.clip((2.1 - t) * 3, 0, 1)
    x = golpe(t, 0, 42, 4, 1) * 0.9 + (np.tanh(4 * fm(92, t, 1.007, 4)) * 0.36 + fm(1380, t, 0.5, 5) * 0.14 + paso_alto(ruido(n), 5) * 0.2 + chispa(t, 0.985, 2) * 0.3) * e * (0.85 + 0.15 * np.sin(TAU * 27 * t))
    return fundido(np.tanh(x * 1.4), 0.002, 0.25)


BPM = 138
NEGRA = 60 / BPM
COMPAS = 4 * NEGRA


def musica_ciber():
    """Rápida y oscura, en re menor: bajo de semicorcheas, ritmo partido y pitidos de ordenador. 68 compases (casi dos minutos)."""
    COMPASES = 68
    n = int((COMPASES * COMPAS + 5) * SR)
    seco, eco, mojado = np.zeros((2, n)), np.zeros((2, n)), np.zeros((2, n))
    A = [(38, (57, 62, 65, 69)), (38, (57, 62, 65, 72)), (34, (58, 62, 65, 70)), (36, (55, 60, 64, 67))]       # Dm Dm Bb C
    B = [(31, (55, 58, 62, 67)), (34, (58, 62, 65, 70)), (38, (57, 62, 65, 69)), (33, (57, 61, 64, 69))]       # Gm Bb Dm A
    acorde = lambda c: (B if 28 <= c < 36 or 52 <= c < 60 else A)[c % 4]
    calma = lambda c: 36 <= c < 44
    vistos = {}

    def nota(clase, m, f):
        if (clase, m) not in vistos:
            vistos[(clase, m)] = f()
        return vistos[(clase, m)]
    S = NEGRA / 4
    PATRON = (0, 0, 12, 0, 0, 12, 0, 10, 0, 0, 12, 0, 7, 0, 12, 10)
    r = np.random.default_rng(138)
    for c in range(COMPASES):
        t0 = c * COMPAS
        bajo, notas = acorde(c)
        # el colchón, ancho y muy filtrado
        for i, m in enumerate(notas):
            L = int(COMPAS * 1.1 * SR)
            for lado, des in ((-0.7, 0.995), (0.7, 1.005)):
                x = nota(('col', lado), m, lambda: sierra(hz(m) * des, L, 1500, i) * env(L, 0.3, 2, 0.8, 0.4))
                mete(mojado, x, t0, 0.1 * (1.15 if calma(c) or c < 4 else 0.7), lado)
        # el bajo, en semicorcheas, que se va abriendo
        if 4 <= c < 64 and not calma(c):
            abre = 380 + 900 * (0.5 - 0.5 * np.cos(TAU * (c % 8) / 8))
            for k in range(16):
                m = bajo + PATRON[k]; L = int(S * 0.94 * SR)
                x = nota(('bajo', int(abre)), m, lambda: np.tanh((sierra(hz(m), L, abre, 0, 9) + 0.8 * np.sin(TAU * hz(m) * np.arange(L) / SR)) * 2) * env(L, 0.003, 0.08, 0.4, 0.015))
                mete(seco, x, t0 + k * S, 0.15 if k % 4 else 0.18)
        else:
            L = int(COMPAS * SR)
            mete(seco, nota('grave', bajo, lambda: np.sin(TAU * hz(bajo) * np.arange(L) / SR) * env(L, 0.05, 3, 0.7, 0.3)), t0, 0.1)
        # la batería: ritmo partido
        if 8 <= c < 64 and not calma(c):
            bombo = nota('bombo', 0, lambda: (lambda u: np.tanh(2 * np.sin(TAU * (45 * u + 11 * (1 - np.exp(-u * 40))))) * np.exp(-u * 9) + ruido(len(u)) * np.exp(-u * 260) * 0.3)(t_(0.32)))
            caja = nota('caja', 0, lambda: (lambda u: paso_alto(ruido(len(u)), 7) * np.exp(-u * 16) * 0.9 + np.sin(TAU * 205 * u) * np.exp(-u * 26) * 0.6)(t_(0.28)))
            plato = nota('plato', 0, lambda: (lambda u: paso_alto(ruido(len(u)), 3) * np.exp(-u * 80))(t_(0.08)))
            for k in (0, 6, 10) if c % 2 == 0 else (0, 3, 10, 14):
                mete(seco, bombo, t0 + k * S, 0.36)
            for k in (4, 12):
                mete(seco, caja, t0 + k * S, 0.27); mete(mojado, caja, t0 + k * S, 0.24)
            if c % 4 == 3:
                for k in (13, 14, 15):
                    mete(seco, caja, t0 + k * S, 0.1 + 0.05 * (k - 13), 0.2)
            for k in range(0, 16, 1 if c >= 20 else 2):
                mete(seco, plato, t0 + k * S, 0.10 if k % 4 == 2 else 0.05, -0.3)
        elif calma(c):      # solo el pulso
            bombo = nota('latido', 0, lambda: (lambda u: np.sin(TAU * (42 * u + 6 * (1 - np.exp(-u * 26)))) * np.exp(-u * 7))(t_(0.4)))
            for k in (0, 3):
                mete(seco, bombo, t0 + k * S, 0.3)
        # los pitidos: un arpegio cuadrado que salta
        if c >= 2 and c < 66:
            esc = [notas[0] + 12, notas[2] + 12, notas[1] + 12, notas[3] + 12, notas[1] + 24, notas[2] + 12]
            for k in range(16):
                if (c < 12 or calma(c)) and k % 4 == 1 or r.random() < 0.14:
                    continue
                m = esc[(k * 5 + c) % 6]; L = int(0.16 * SR)
                x = nota('pit', m, lambda: paso_bajo(np.sign(np.sin(TAU * hz(m) * np.arange(L) / SR) + 0.35), 3) * env(L, 0.002, 0.05, 0.06, 0.03))
                mete(eco, x, t0 + k * S, 0.075 if k % 4 else 0.1, 0.55 if k % 2 else -0.55)
        if c in (7, 19, 43, 51):
            u = t_(COMPAS); mete(mojado, paso_alto(paso_bajo(ruido(len(u)), 3), 20) * (u / COMPAS) ** 3 + fm(200 + 1400 * (u / COMPAS) ** 2, u, 1.01, 1) * (u / COMPAS) ** 2 * 0.3, t0, 0.17)
        if c in (8, 20, 28, 36, 44, 52, 60):
            u = t_(2.4); mete(mojado, paso_alto(ruido(len(u)), 3) * np.exp(-u * 2) * 0.8 + np.sin(TAU * 36 * u) * np.exp(-u * 2.4), t0, 0.16)
    # la melodía: (compás, golpe, nota, cuánto dura en negras)
    M1 = ((0, 0, 74, 1.5), (0, 1.5, 77, 0.5), (0, 2, 76, 1), (0, 3, 72, 1), (1, 0, 74, 3), (1, 3, 72, 0.5), (1, 3.5, 74, 0.5), (2, 0, 77, 1.5), (2, 1.5, 79, 0.5), (2, 2, 77, 1), (2, 3, 74, 1), (3, 0, 76, 2), (3, 2, 72, 2))
    M2 = ((0, 0, 79, 1.5), (0, 1.5, 77, 0.5), (0, 2, 74, 2), (1, 0, 77, 1.5), (1, 1.5, 74, 0.5), (1, 2, 70, 2), (2, 0, 74, 1), (2, 1, 76, 1), (2, 2, 77, 2), (3, 0, 76, 1), (3, 1, 73, 1), (3, 2, 69, 2))
    for c0, mel, vol in ((20, M1, 1), (24, M1, 1), (28, M2, 1), (32, M2, 1), (36, M1, 0.55), (40, M1, 0.65), (44, M1, 1.05), (48, M1, 1.05), (52, M2, 1.05), (56, M2, 1.05), (60, M1, 0.9)):
        for c, g, m, d in mel:
            L = int((d * NEGRA + 0.1) * SR); t = np.arange(L) / SR
            f = hz(m) * (1 + 0.005 * np.sin(TAU * 6 * t) * np.clip(t * 3 - 0.4, 0, 1)); fase = TAU * np.cumsum(f) / SR
            x = np.tanh(sum(np.sin(fase * k * q) / k * np.exp(-k * hz(m) / 3000) for k in range(1, 12) for q in (1, 1.006)) * 0.7) * 0.6 * env(L, 0.012, 1, 0.65, 0.08)
            mete(eco, x, (c0 + c) * COMPAS + g * NEGRA, 0.15 * vol, 0.1); mete(mojado, x, (c0 + c) * COMPAS + g * NEGRA, 0.09 * vol, -0.1)
    d = int(S * 3 * SR)
    for k in range(1, 5):
        q = eco[::-1] if k % 2 else eco
        seco[:, k * d:] += q[:, :-k * d] * 0.4 ** k
    seco += eco; mojado += eco * 0.35
    u = np.arange(int(2.2 * SR)) / SR
    N = 1
    while N < n + len(u):
        N *= 2
    for i in range(2):
        ir = paso_bajo(np.random.default_rng(17 + i).normal(size=len(u)), 4) * np.exp(-u * 2.8) * np.clip(u * 90, 0, 1); ir /= np.sqrt((ir ** 2).sum())
        seco[i] += np.fft.irfft(np.fft.rfft(mojado[i], N) * np.fft.rfft(ir, N), N)[:n] * 0.7 + mojado[i] * 0.7
    fin = int(5 * SR); seco[:, -fin:] *= np.linspace(1, 0, fin) ** 1.5
    return np.tanh(seco * 1.5 / np.percentile(np.abs(seco), 99.6)) * 0.72


CIBER = {'inmersion': (inmersion, 20), 'desconexion': (desconexion, 20), 'expulsado': (expulsado, 20), 'pulso': (pulso, 24), 'salto_paquete': (salto_paquete, 20), 'parche': (parche, 16), 'muro_cae': (muro_cae, 40), 'laser_red': (laser_red, 24),
         'rastro': (rastro, 24), 'codigo_tecla': (codigo_tecla, 8), 'codigo_bien': (codigo_bien, 16), 'codigo_mal': (codigo_mal, 16), 'virus': (virus, 20), 'virus_golpe': (virus_golpe, 20), 'virus_muere': (virus_muere, 24), 'rastreador': (rastreador, 28),
         'troyano': (troyano, 28), 'daemon': (daemon, 64), 'daemon_escudo': (daemon_escudo, 48), 'daemon_onda': (daemon_onda, 64), 'daemon_carga': (daemon_carga, 48), 'daemon_rayo': (daemon_rayo, 64)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    s.rng = np.random.default_rng(138)
    for nombre, (f, _) in CIBER.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            x = f(); assert np.isfinite(x).all(), nombre
            s.guardar_ogg(nombre, x)
    if len(sys.argv) < 2 or 'musica_ciber' in sys.argv[1:]:
        ciu.guardar_estereo('musica_ciber', musica_ciber())
    print('hecho')

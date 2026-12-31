"""Los sonidos de la Ciudad de Neón (Cromo 0.4.0) y su música, hechos con matemáticas.
    python3 herramientas/sonidos/sonidos_ciudad.py [nombres]
sonidos_cromo.py los mete en sounds.json.
"""
import os
import subprocess
import sys
import tempfile
import wave

import numpy as np

import sonidos as s
import sonidos_cromo as sc
from sonidos import SR, fundido, marron, paso_alto, paso_bajo, ruido, t_
from sonidos_cromo import chispa, desde, fm, golpe, metal, pitido, servo, silba

TAU = 2 * np.pi


def tono(t, t0, f, dur, cae=4, arm=((1, 1), (2, 0.35), (3, 0.16))):
    """Una nota de campana suave."""
    u = desde(t, t0)
    return (t > t0) * np.clip(u * 200, 0, 1) * np.exp(-u * cae) * np.clip((t0 + dur - t) * 40, 0, 1) * sum(a * np.sin(TAU * f * k * u) for k, a in arm)


def aerocoche():
    """Se enciende: el golpe del contacto, las cuatro turbinas que cogen vueltas y se levanta."""
    t = t_(2.2); n = len(t)
    f = 60 + 240 * (1 - np.exp(-t * 1.6))
    x = golpe(t, 0.02, 55, 9, 0.5) * 0.7 + (fm(f, t, 2, 1.1) * 0.35 + fm(f * 5.02, t, 1.01, 0.7) * 0.12) * np.clip(t * 2.4, 0, 1) * np.exp(-desde(t, 1.3) * 2.4)
    x += paso_alto(paso_bajo(ruido(n), 6), 60) * np.clip(t * 1.4, 0, 1) ** 2 * np.exp(-desde(t, 1.2) * 2.6) * 0.9 + pitido(t, 0.12, 1480, 0.06) * 0.15 + pitido(t, 0.24, 1976, 0.1) * 0.15
    return fundido(np.tanh(x * 1.1), 0.002, 0.4)


def aerocoche_motor():
    """En bucle: turbina grave con aire. Todo da vueltas enteras en dos segundos."""
    t = t_(2.0); n = len(t)
    x = np.zeros(n)
    for f, a in ((58, 0.5), (116, 0.34), (174.5, 0.2), (232, 0.16), (464.5, 0.1), (929, 0.05), (1394, 0.035)):
        x += a * np.sin(TAU * f * t + 0.5 * np.sin(TAU * 29 * t) + 0.4 * np.sin(TAU * 2 * t))
    # el aire: ruido hecho de tonos enteros, que se cierra sobre sí mismo
    esp = np.zeros(n // 2 + 1, complex); k = np.arange(300, 9000)
    esp[k] = s.rng.normal(size=len(k)) * np.exp(1j * s.rng.uniform(0, TAU, len(k))) / (1 + (k / 1800.0) ** 1.5)
    aire = np.fft.irfft(esp, n); aire /= np.abs(aire).max()
    return np.tanh(x * 1.1 + aire * 0.55 * (1 + 0.12 * np.sin(TAU * 7 * t))) * 0.7


def puerta_coche():
    t = t_(0.75); n = len(t)
    x = paso_alto(ruido(n), 5) * np.exp(-t * 9) * np.clip(t * 80, 0, 1) * 0.55 + servo(t, 0.05, 0.3, 240, 420) * 0.25 + golpe(t, 0.4, 85, 24, 0.7) * 0.9 + metal(t, 0.4, 900, 26) * 0.3
    return fundido(x, 0.002, 0.1)


def claxon():
    """Dos tonos a la vez, con algo de altavoz viejo."""
    t = t_(0.75)
    e = np.clip(t * 60, 0, 1) * np.clip((0.62 - t) * 30, 0, 1) * (1 - 0.65 * ((t > 0.22) & (t < 0.28)))
    x = sum(np.tanh(3 * np.sin(TAU * f * t)) * a for f, a in ((392, 0.5), (494, 0.42), (784, 0.12)))
    return fundido(paso_bajo(x, 7) * e, 0.002, 0.05)


def sirena():
    """La de la policía: sube y baja deprisa y luego los dos tonos, y se repite cada tres segundos y medio."""
    t = t_(3.5)
    f = np.where(t < 1.75, 640 + 520 * np.abs(((t * 2.2857) % 2) - 1), np.where((t * 4.571).astype(int) % 2 == 0, 760, 1010))
    fase = TAU * np.cumsum(f) / SR
    x = np.sin(fase) + 0.35 * np.sin(2 * fase) + 0.2 * np.sin(3 * fase)
    eco = np.zeros_like(x); d = int(0.13 * SR); eco[d:] = x[:-d]
    return fundido(np.tanh(paso_bajo(x + 0.35 * eco, 4)) * 0.8, 0.02, 0.08)


def buscado():
    """Una estrella más: golpe grave, aviso de radio y su crepitar."""
    t = t_(1.3); n = len(t)
    x = golpe(t, 0, 48, 6, 0.5) * 0.9 + tono(t, 0.05, 440, 0.2, 5, ((1, 1), (3, 0.4))) * 0.45 + tono(t, 0.27, 349.2, 0.7, 4, ((1, 1), (3, 0.4))) * 0.5
    x += paso_alto(ruido(n), 5) * ((t > 0.55) & (t < 1.1)) * (0.5 + 0.5 * np.sign(np.sin(TAU * 17 * t))) * 0.09
    return fundido(np.tanh(x), 0.002, 0.2)


def alarma():
    t = t_(2.4)
    x = np.sign(np.sin(TAU * (880 + 260 * ((t * 5) % 1 < 0.5)) * t)) * 0.4 + np.sin(TAU * 1760 * t) * 0.2 * ((t * 5) % 1 < 0.5)
    return fundido(paso_bajo(x, 9) * (0.75 + 0.25 * np.sin(TAU * 2.5 * t)), 0.01, 0.15)


def cajero():
    """Los billetes que salen y un «gracias» de dos notas."""
    t = t_(0.95); n = len(t)
    x = paso_alto(paso_bajo(ruido(n), 3), 12) * (np.sin(TAU * 21 * t) > 0.1) * np.clip((0.45 - t) * 20, 0, 1) * 0.35 + tono(t, 0.46, 1318.5, 0.2, 9) * 0.4 + tono(t, 0.58, 1760, 0.36, 9) * 0.45
    return fundido(x, 0.003, 0.08)


def lata():
    """La moneda, la lata que baja rodando y el golpe en la bandeja."""
    t = t_(1.25)
    x = metal(t, 0.01, 3900, 22) * 0.35 + metal(t, 0.07, 3300, 22) * 0.25 + sum(golpe(t, 0.32 + i * 0.09, 170 - i * 12, 34, 0.5) * 0.3 + metal(t, 0.32 + i * 0.09, 1200 + 90 * i, 40) * 0.16 for i in range(5)) + golpe(t, 0.84, 110, 18, 0.8) * 0.9 + metal(t, 0.84, 1480, 15) * 0.35
    return fundido(np.tanh(x), 0.001, 0.15)


def forzar_caja():
    """El taladro mordiendo el acero, con chispas."""
    t = t_(1.02); n = len(t)
    f = 210 + 40 * np.sin(TAU * 1.7 * t) + 18 * np.sin(TAU * 31 * t)
    x = np.sign(np.sin(TAU * np.cumsum(f) / SR)) * 0.22 + fm(f * 7.3, t, 1.4, 2.4) * 0.22 + paso_alto(ruido(n), 4) * 0.2 * (0.6 + 0.4 * np.sin(TAU * 26 * t)) + chispa(t, 0.996, 2) * 0.3
    return fundido(np.tanh(x * 1.2), 0.03, 0.06)


def abrir_caja():
    """Los pestillos, el aire y la puerta de media tonelada."""
    t = t_(2.0); n = len(t)
    x = sum(golpe(t, 0.02 + i * 0.12, 120, 26, 0.6) * 0.5 + metal(t, 0.02 + i * 0.12, 700 + i * 130, 14) * 0.4 for i in range(3)) + paso_alto(ruido(n), 6) * np.exp(-desde(t, 0.45) * 5) * (t > 0.45) * 0.35
    f = 95 + 30 * np.sin(TAU * 1.1 * t) + 14 * np.sin(TAU * 13 * t)
    x += np.sin(TAU * np.cumsum(f) / SR + 2.4 * np.sin(TAU * np.cumsum(f * 3.02) / SR)) * np.clip((t - 0.55) * 4, 0, 1) * np.clip((1.5 - t) * 5, 0, 1) * 0.35 + golpe(t, 1.5, 52, 7, 0.5) * 0.8 + tono(t, 1.0, 1568, 0.8, 4) * 0.12 + tono(t, 1.12, 2093, 0.8, 4) * 0.12
    return fundido(np.tanh(x), 0.001, 0.25)


def elevador():
    t = t_(0.6)
    f = 260 + 700 * (t / 0.6) ** 1.3
    return fundido((fm(f, t, 1.5, 0.8) * 0.4 + fm(f * 2.01, t, 1, 0.4) * 0.2 + paso_alto(paso_bajo(ruido(len(t)), 5), 30) * 0.4) * np.sin(np.pi * np.clip(t / 0.6, 0, 1)) ** 0.6, 0.01, 0.1)


def encargo():
    """El mensaje del teléfono."""
    t = t_(1.0)
    x = sum(tono(t, a, f, 0.6, 7) * 0.4 for a, f in ((0, 659.3), (0.1, 987.8), (0.2, 1318.5))) + np.sin(TAU * 158 * t) * 0.22 * (((t > 0.42) & (t < 0.56)) | ((t > 0.64) & (t < 0.8)))
    return fundido(x, 0.002, 0.15)


def encargo_hecho():
    """Trabajo hecho: el acorde, y las fichas que caen."""
    t = t_(2.3)
    x = sum(tono(t, a, f, 1.8, 2.2, ((1, 1), (2, 0.5), (3, 0.3), (4, 0.15))) * 0.3 for a, f in ((0, 440), (0.09, 554.4), (0.18, 659.3), (0.27, 880), (0.45, 1108.7))) + golpe(t, 0, 55, 5, 0.3) * 0.5
    x += sum(metal(t, 0.62 + i * 0.075, 3300 + 420 * (i % 4), 16) * 0.13 for i in range(9))
    return fundido(np.tanh(x), 0.002, 0.5)


def emboscada():
    """Frenazo, golpe y una nota que no anuncia nada bueno."""
    t = t_(1.9)
    x = silba(t, 0, 0.45, 2600, 1500, 0.9) * 0.5 + golpe(t, 0.42, 42, 3.4, 0.7) * 1.1 + sum(np.tanh(2 * np.sin(TAU * f * t)) * 0.13 for f in (55, 58.3, 82.4, 110.6)) * np.exp(-desde(t, 0.42) * 1.8) * (t > 0.42)
    return fundido(np.tanh(x * 1.1), 0.004, 0.5)


def ambiente_ciudad():
    """Doce segundos en bucle: el rumor de millones, el tráfico que pasa por encima, un pitido lejos."""
    n = SR * 12
    k = np.arange(1, n // 2 + 1)
    f = k / 12
    esp = np.zeros(n // 2 + 1, complex)
    esp[k] = np.exp(1j * s.rng.uniform(0, TAU, len(k))) * (1 / (1 + (f / 130) ** 1.7) * (f > 28) + 0.05 / (1 + (f / 1500) ** 2) * (f > 300))
    x = np.fft.irfft(esp, n); x /= np.abs(x).max()
    t = np.arange(n) / SR
    d = lambda c: np.abs((t - c + 6) % 12 - 6)
    pasa = np.zeros(n)
    for c, ff, a in ((1.6, 210, 0.16), (4.7, 164, 0.2), (7.9, 247, 0.14), (10.4, 185, 0.18)):      # coches que pasan
        fase = TAU * np.cumsum(ff * (1 - 0.09 * np.tanh(((t - c + 6) % 12 - 6) * 2.2))) / SR
        pasa += (np.sin(fase) + 0.5 * np.sin(2.01 * fase)) * np.exp(-(d(c) / 0.75) ** 2) * a
    lejos = sum(np.sin(TAU * g * t) * np.clip(1 - np.abs(t - c) * 6, 0, 1) for c, g in ((3.1, 392), (3.42, 392), (9.0, 466))) * 0.035
    zumba = (np.sin(TAU * 50 * t) + 0.5 * np.sin(TAU * 100 * t) + 0.24 * np.sin(TAU * 200 * t)) * 0.05
    return x * 0.75 + paso_bajo(pasa, 12) + paso_bajo(lejos, 9) + zumba


# ====================================================================== la música: 96 golpes por minuto, fa sostenido menor
BPM = 96
NEGRA = 60 / BPM
COMPAS = 4 * NEGRA


def hz(m):
    return 440 * 2 ** ((m - 69) / 12)


def sierra(f, n, corte, fase=0.0, cierra=0.0):
    """Diente de sierra hecho de armónicos, con un filtro que se puede ir cerrando."""
    t = np.arange(n) / SR
    x = np.zeros(n)
    for k in range(1, max(2, int(min(corte * 3.2, 9000) / f)) + 1):
        x += np.sin(TAU * k * f * t + fase * k) / k * np.exp(-k * f / corte * (1 + cierra * t))
    return x * 0.6


def mete(pista, x, donde, vol=1.0, pan=0.0):
    i = int(donde * SR); j = min(pista.shape[1], i + len(x))
    if i < j:
        pista[0, i:j] += x[:j - i] * vol * (1 - max(0, pan)); pista[1, i:j] += x[:j - i] * vol * (1 + min(0, pan))


def env(n, a, d, sos, r):
    t = np.arange(n) / SR
    dur = n / SR
    return np.clip(t / a, 0, 1) * (sos + (1 - sos) * np.exp(-t / d)) * np.clip((dur - t) / r, 0, 1)


def musica_ciudad():
    """Sintetizadores, bajo de ochavas, caja con eco y un arpegio de lluvia. 56 compases (dos minutos y veinte)."""
    COMPASES = 56
    n = int((COMPASES * COMPAS + 5) * SR)
    seco, eco, mojado = np.zeros((2, n)), np.zeros((2, n)), np.zeros((2, n))
    A = [(42, (54, 57, 61, 66)), (38, (54, 57, 62, 66)), (45, (52, 57, 61, 64)), (40, (52, 56, 59, 64))]        # F#m D A E
    B = [(35, (54, 59, 62, 66)), (38, (54, 57, 62, 66)), (42, (54, 57, 61, 66)), (37, (53, 56, 59, 61))]        # Bm D F#m C#
    acorde = lambda c: (B if 24 <= c < 32 or 40 <= c < 44 else A)[c % 4]
    vistos = {}

    def nota(clase, m, dur, f):
        k = (clase, m, round(dur, 4))
        if k not in vistos:
            vistos[k] = f()
        return vistos[k]
    for c in range(COMPASES):
        t0 = c * COMPAS
        bajo, notas = acorde(c)
        fuerza = 0.55 if c < 8 else 0.8 if c < 44 else 0.7
        # el colchón: cuatro voces, dos sierras desafinadas cada una y abiertas a los lados
        for i, m in enumerate(notas):
            L = int(COMPAS * 1.12 * SR)
            for lado, des in ((-0.6, 0.9965), (0.6, 1.0035)):
                x = nota(('col', lado), m, COMPAS, lambda: sierra(hz(m) * des, L, 2100, i) * env(L, 0.35, 2, 0.8, 0.4))
                mete(mojado, x, t0, 0.105 * fuerza, lado)
        # el arpegio de semicorcheas
        if c >= 2:
            esc = [notas[0] + 12, notas[1] + 12, notas[2] + 12, notas[3] + 12, notas[2] + 12, notas[1] + 12]
            for k in range(16):
                if c < 4 and k % 2:
                    continue
                m = esc[(k + c) % 6] + (12 if k in (6, 14) and c >= 16 else 0)
                x = nota('arp', m, 0.2, lambda: (sierra(hz(m), int(0.3 * SR), 4400, 0, 9) + 0.4 * np.sin(TAU * hz(m) * np.arange(int(0.3 * SR)) / SR)) * env(int(0.3 * SR), 0.003, 0.08, 0.05, 0.05))
                mete(eco, x, t0 + k * NEGRA / 4, (0.16 if k % 4 == 0 else 0.12) * (0.6 if 40 <= c < 44 else 1), 0.35 if k % 2 else -0.35)
        # el bajo, en corcheas y saltando de octava
        if c >= 6 and not 40 <= c < 44 and c < 54:
            for k in range(8):
                m = bajo + (12 if k in (3, 6) else 0)
                x = nota('bajo', m, NEGRA / 2, lambda: np.tanh((sierra(hz(m), int(NEGRA / 2 * SR), 620, 0, 5) + 0.7 * np.sin(TAU * hz(m) * np.arange(int(NEGRA / 2 * SR)) / SR)) * 1.6) * env(int(NEGRA / 2 * SR), 0.004, 0.18, 0.45, 0.03))
                mete(seco, x, t0 + k * NEGRA / 2, 0.135)
        elif c < 6 or c >= 54 or 40 <= c < 44:
            x = nota('grave', bajo, COMPAS, lambda: np.sin(TAU * hz(bajo) * np.arange(int(COMPAS * SR)) / SR) * env(int(COMPAS * SR), 0.05, 3, 0.7, 0.3)); mete(seco, x, t0, 0.07)
        # la batería
        if 8 <= c < 40 or 44 <= c < 54:
            bombo = nota('bombo', 0, 0, lambda: (lambda u: np.sin(TAU * (46 * u + 9 * (1 - np.exp(-u * 32)))) * np.exp(-u * 8) + ruido(len(u)) * np.exp(-u * 220) * 0.25)(t_(0.4)))
            caja = nota('caja', 0, 0, lambda: (lambda u: paso_alto(ruido(len(u)), 9) * np.exp(-u * 13) * 0.8 + np.sin(TAU * 190 * u) * np.exp(-u * 24) * 0.6)(t_(0.35)))
            plato = nota('plato', 0, 0, lambda: (lambda u: paso_alto(ruido(len(u)), 3) * np.exp(-u * 70))(t_(0.09)))
            abierto = nota('abierto', 0, 0, lambda: (lambda u: paso_alto(ruido(len(u)), 3) * np.exp(-u * 13))(t_(0.28)))
            for k in (0, 1, 2, 3):
                if k in (0, 2) or c >= 16:
                    mete(seco, bombo, t0 + k * NEGRA, 0.34)
            if c % 4 == 3:
                mete(seco, bombo, t0 + 3.5 * NEGRA, 0.27)
            for k in (1, 3):
                mete(seco, caja, t0 + k * NEGRA, 0.26); mete(mojado, caja, t0 + k * NEGRA, 0.30)
            for k in range(8):
                mete(seco, abierto if k % 2 and c >= 16 else plato, t0 + k * NEGRA / 2, 0.10 if k % 2 else 0.07, 0.25)
        if c in (7, 15, 31, 43):        # la subida antes de cada parte
            u = t_(COMPAS); mete(mojado, paso_alto(paso_bajo(ruido(len(u)), 3), 20) * (u / COMPAS) ** 3, t0, 0.16)
        if c in (8, 16, 24, 32, 44):
            u = t_(2.2); mete(mojado, paso_alto(ruido(len(u)), 3) * np.exp(-u * 2.2), t0, 0.12)
    # la melodía: (compás, golpe, nota, cuánto dura en negras)
    M1 = ((0, 0, 73, 1.5), (0, 1.5, 71, 0.5), (0, 2, 69, 1), (0, 3, 66, 1), (1, 0, 69, 2.5), (1, 3, 71, 1), (2, 0, 73, 1.5), (2, 1.5, 76, 0.5), (2, 2, 73, 1), (2, 3, 69, 1), (3, 0, 71, 3), (3, 3, 68, 1))
    M2 = ((0, 0, 74, 1.5), (0, 1.5, 73, 0.5), (0, 2, 71, 2), (1, 0, 69, 1), (1, 1, 71, 1), (1, 2, 74, 2), (2, 0, 73, 1.5), (2, 1.5, 71, 0.5), (2, 2, 69, 1), (2, 3, 66, 1), (3, 0, 68, 2), (3, 2, 65, 2))
    M3 = ((0, 0, 78, 2), (0, 2, 76, 1), (0, 3, 73, 1), (1, 0, 74, 3), (1, 3, 73, 1), (2, 0, 76, 1.5), (2, 1.5, 73, 0.5), (2, 2, 69, 2), (3, 0, 71, 2), (3, 2, 68, 2))
    for c0, mel, vol in ((16, M1, 1), (20, M1, 1), (24, M2, 1), (28, M2, 1), (32, M3, 1.05), (36, M1, 1), (40, M2, 0.6), (44, M3, 1.05), (48, M1, 1)):
        for c, g, m, d in mel:
            L = int((d * NEGRA + 0.12) * SR); t = np.arange(L) / SR
            f = hz(m) * (1 + 0.0045 * np.sin(TAU * 5.4 * t) * np.clip(t * 2 - 0.4, 0, 1))
            fase = TAU * np.cumsum(f) / SR
            x = sum(np.sin(fase * k * q) / k * np.exp(-k * hz(m) / 3600) for k in range(1, 12) for q in (1, 1.004)) * 0.4 * env(L, 0.02, 1.2, 0.7, 0.1)
            mete(eco, x, (c0 + c) * COMPAS + g * NEGRA, 0.17 * vol, 0.08); mete(mojado, x, (c0 + c) * COMPAS + g * NEGRA, 0.09 * vol, -0.08)
    # el eco, de tres corcheas y cruzando de lado; y la sala
    d = int(NEGRA * 0.75 * SR)
    for k in range(1, 5):
        g = 0.42 ** k; q = eco[::-1] if k % 2 else eco
        seco[:, k * d:] += q[:, :-k * d] * g
    seco += eco; mojado += eco * 0.4
    u = np.arange(int(2.6 * SR)) / SR
    N = 1
    while N < n + len(u):
        N *= 2
    for i in range(2):
        ir = paso_bajo(np.random.default_rng(7 + i).normal(size=len(u)), 4) * np.exp(-u * 2.4) * np.clip(u * 90, 0, 1); ir /= np.sqrt((ir ** 2).sum())
        seco[i] += np.fft.irfft(np.fft.rfft(mojado[i], N) * np.fft.rfft(ir, N), N)[:n] * 0.75 + mojado[i] * 0.7
    fin = int(5 * SR); seco[:, -fin:] *= np.linspace(1, 0, fin) ** 1.5
    return np.tanh(seco * 1.5 / np.percentile(np.abs(seco), 99.6)) * 0.72


def guardar_estereo(nombre, x, q='3'):
    d = (np.clip(x, -1, 1).T * 32767).astype(np.int16)
    with tempfile.TemporaryDirectory() as tmp:
        w = os.path.join(tmp, 'a.wav')
        with wave.open(w, 'wb') as f:
            f.setnchannels(2); f.setsampwidth(2); f.setframerate(SR); f.writeframes(d.tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-c:a', 'libvorbis', '-q:a', q, os.path.join(s.SONIDOS, nombre + '.ogg')], check=True)


CIUDAD = {'aerocoche': (aerocoche, 40), 'aerocoche_motor': (aerocoche_motor, 40), 'puerta_coche': (puerta_coche, 16), 'claxon': (claxon, 40), 'sirena': (sirena, 72), 'buscado': (buscado, 16), 'alarma': (alarma, 56), 'cajero': (cajero, 12), 'lata': (lata, 16), 'forzar_caja': (forzar_caja, 28), 'abrir_caja': (abrir_caja, 28),
          'elevador': (elevador, 16), 'encargo': (encargo, 12), 'encargo_hecho': (encargo_hecho, 16), 'emboscada': (emboscada, 32), 'ambiente_ciudad': (ambiente_ciudad, 16)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    for nombre, (f, _) in CIUDAD.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
    if len(sys.argv) < 2 or 'musica_ciudad' in sys.argv[1:]:
        guardar_estereo('musica_ciudad', musica_ciudad())
    print('hecho')

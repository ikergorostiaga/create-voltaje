"""Sonidos de Voltaje: Jurásico, hechos con matemáticas como los de Voltaje (sonidos.py): voces de bichos grandes, pasos, la valla, la puerta y el laboratorio.

    python3 herramientas/sonidos/sonidos_jurasico.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_jurasico/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_jurasico.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, marron, paso_alto, paso_bajo, ruido, t_

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'jurasico', 'src', 'main', 'resources', 'assets', 'voltaje_jurasico')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
s.rng = np.random.default_rng(6500)


def desde(t, t0):
    return np.clip(t - t0, 0, 99)


def sobre(t, sube, baja, fin):
    """Sube, se mantiene y baja hasta callarse en fin."""
    return np.clip(t / sube, 0, 1) ** 1.3 * np.clip((fin - t) / baja, 0, 1) ** 1.4


def boca(x, *formantes):
    """El tamaño de la garganta: (frecuencia, ancho, fuerza) de cada resonancia."""
    f = np.fft.rfftfreq(len(x), 1 / SR); g = 0.02 / (1 + (f / 900) ** 2)
    for c, a, k in formantes:
        g = g + k / (1 + ((f - c) / a) ** 2)
    return np.fft.irfft(np.fft.rfft(x) * g, len(x))


def lento(n, cada, fuerza):
    """Un temblor irregular y suave, para que nada suene a máquina."""
    m = int(n / SR * cada) + 3
    return np.interp(np.arange(n) / SR * cada, np.arange(m), s.rng.normal(0, 1, m)) * fuerza


def cuerdas(f, t, aspera=0.5, aire=0.3):
    """La garganta: pulsos a la frecuencia f (una curva), con una voz más grave mezclada (lo que hace que gruña) y aire."""
    n = len(t); f = np.broadcast_to(f, t.shape) * (1 + lento(n, 26, 0.035) + lento(n, 90, 0.03 * aspera))
    fase = np.cumsum(f) / SR; p = fase % 1
    pulso = np.where(p < 0.4, np.sin(np.pi * p / 0.4) ** 2, 0) - 0.2
    grave = 0.5 + 0.5 * np.sin(np.pi * fase + 0.7 * np.sin(2 * np.pi * fase / 3))
    x = pulso * (1 - aspera + aspera * 1.7 * grave ** 2)
    return x + ruido(n) * aire * (0.3 + 0.7 * (p < 0.5)) * 0.6


def normal(x, k=1.4):
    return np.tanh(x / (np.abs(x).max() + 1e-9) * k)


def golpe(t, t0, f=50, cae=9, ruidoso=0.4):
    u = desde(t, t0); n = len(t)
    return (t > t0) * (np.sin(2 * np.pi * (f * u + f * 0.09 * (1 - np.exp(-u * 26)))) * np.exp(-u * cae) + paso_bajo(ruido(n), 14) * 3 * ruidoso * np.exp(-u * cae * 1.6))


def chasquidos(n, cuantos, r=120):
    x = (s.rng.uniform(0, 1, n) < cuantos / n) * s.rng.uniform(0.3, 1, n) * np.sign(ruido(n))
    return np.convolve(x, np.exp(-np.arange(r * 4) / r) * np.sin(np.arange(r * 4) * 0.7), mode='same')


# ---------------------------------------------------------------------- las voces
def trex():
    """Respira hondo y gruñe por lo bajo."""
    t = t_(1.9); n = len(t)
    f = 34 + 10 * np.sin(np.pi * np.clip(t / 1.6, 0, 1)) + lento(n, 5, 1.6)
    x = boca(cuerdas(f, t, 0.85, 0.25), (110, 50, 1), (260, 80, 0.7), (520, 160, 0.3)) * sobre(t, 0.35, 0.7, 1.7)
    return fundido(normal(x + paso_bajo(marron(n), 3) * 0.05 * sobre(t, 0.5, 0.7, 1.8), 1.5), 0.02, 0.2)


def trex_rugido():
    """El rugido: el grito agudo de dentro, el bramido grave de debajo y la cola que se rompe."""
    t = t_(3.6); n = len(t)
    a = np.interp(t, [0, 0.25, 0.7, 1.7, 2.6, 3.4], [150, 330, 390, 340, 210, 90]); b = np.interp(t, [0, 0.3, 1.2, 2.4, 3.4], [46, 70, 78, 58, 34])
    e = np.interp(t, [0, 0.12, 0.4, 1.9, 2.7, 3.5], [0, 0.5, 1, 0.9, 0.45, 0])
    x = boca(cuerdas(a, t, 0.75, 0.9), (520, 170, 1), (980, 260, 0.8), (1900, 500, 0.45), (3000, 700, 0.2)) * e * 1.1
    x = x / np.abs(x).max() + 1.15 * normal(boca(cuerdas(b, t, 0.95, 0.5), (90, 45, 1), (230, 90, 0.9), (430, 120, 0.5))) * np.interp(t, [0, 0.35, 2.2, 3.5], [0, 1, 0.9, 0])
    x += paso_alto(paso_bajo(ruido(n), 4), 5) * 0.35 * e * (0.6 + 0.4 * np.sin(2 * np.pi * 31 * t))
    eco = np.zeros(n)
    for d, k in ((0.21, 0.28), (0.37, 0.18), (0.61, 0.1)):
        m = int(d * SR); eco[m:] += paso_bajo(x[:-m], 6) * k
    return fundido(np.tanh((x + eco) * 1.25), 0.01, 0.35)


def raptor():
    """Un ladrido ronco y dos chasquidos."""
    t = t_(0.9)
    x = 0
    for t0, f0, d in ((0.0, 210, 0.2), (0.27, 260, 0.26)):
        u = desde(t, t0); f = f0 * (1 + 0.7 * np.sin(np.pi * np.clip(u / d, 0, 1)))
        x = x + (t > t0) * boca(cuerdas(f, t, 0.55, 0.6), (720, 180, 1), (1500, 260, 0.8), (2700, 420, 0.4)) * sobre(u, 0.02, 0.12, d)
    return fundido(normal(x + chasquidos(len(t), 14) * 0.012 * np.exp(-t * 2), 1.4), 0.004, 0.1)


def raptor_ataque():
    t = t_(1.2); n = len(t)
    f = np.interp(t, [0, 0.1, 0.35, 0.8, 1.1], [420, 900, 1250, 980, 480])
    x = boca(cuerdas(f, t, 0.4, 1.0), (1200, 300, 1), (2400, 500, 0.9), (3900, 800, 0.5)) * sobre(t, 0.03, 0.4, 1.1) * (0.7 + 0.3 * np.sin(2 * np.pi * 38 * t))
    return fundido(normal(x, 1.7), 0.004, 0.15)


def dilofosaurio():
    """Un arrullo que sube, casi de pájaro."""
    t = t_(1.2)
    f = 330 + 240 * np.clip((t - 0.35) / 0.4, 0, 1) ** 1.5 + 60 * np.sin(2 * np.pi * 21 * t) * (t < 0.6)
    x = boca(cuerdas(f, t, 0.15, 0.35), (640, 160, 1), (1300, 220, 0.5), (2300, 400, 0.2)) * sobre(t, 0.06, 0.3, 1.1) * (0.65 + 0.35 * np.sin(2 * np.pi * 21 * t) * (t < 0.65) + 0.35 * (t >= 0.65))
    return fundido(normal(x, 1.1), 0.01, 0.12)


def herbivoro():
    """Un mugido grande y tranquilo, con un resoplido al final."""
    t = t_(1.9); n = len(t)
    f = np.interp(t, [0, 0.3, 0.9, 1.4], [72, 104, 96, 66])
    x = normal(boca(cuerdas(f, t, 0.4, 0.2), (210, 70, 1), (430, 100, 0.7), (900, 200, 0.25))) * sobre(t, 0.18, 0.5, 1.4)
    return fundido(np.tanh(x * 1.2 + paso_alto(paso_bajo(ruido(n), 5), 9) * 0.7 * sobre(desde(t, 1.35), 0.05, 0.3, 0.45) * (t > 1.35)), 0.02, 0.15)


def braquiosaurio():
    """Casi un canto de ballena: largo, de abajo arriba y con su eco."""
    t = t_(3.4); n = len(t)
    f = np.interp(t, [0, 0.8, 1.6, 2.3, 3.0], [110, 150, 236, 212, 150]) * (1 + 0.012 * np.sin(2 * np.pi * 5.2 * t))
    x = normal(boca(cuerdas(f, t, 0.12, 0.12), (190, 90, 1), (420, 130, 0.7), (800, 200, 0.3)) + 0.02 * np.sin(2 * np.pi * np.cumsum(f) / SR)) * sobre(t, 0.5, 0.9, 2.9)
    for d, k in ((0.33, 0.3), (0.58, 0.2)):
        m = int(d * SR); y = np.zeros(n); y[m:] = x[:-m] * k; x = x + y
    return fundido(np.tanh(x), 0.03, 0.4)


def pteranodon():
    t = t_(1.0)
    f = np.interp(t, [0, 0.08, 0.3, 0.75, 0.95], [700, 1500, 1750, 1300, 800])
    x = boca(cuerdas(f, t, 0.3, 1.1), (1700, 400, 1), (3300, 700, 0.8)) * sobre(t, 0.02, 0.35, 0.95) * (0.75 + 0.25 * np.sin(2 * np.pi * 47 * t))
    return fundido(normal(x, 1.5), 0.004, 0.12)


def mosasaurio():
    """Debajo del agua: un gemido muy grave, con burbujas."""
    t = t_(2.4); n = len(t)
    f = np.interp(t, [0, 0.7, 1.5, 2.3], [58, 92, 70, 44])
    x = normal(paso_bajo(boca(cuerdas(f, t, 0.6, 0.2), (130, 60, 1), (300, 90, 0.6)), 5)) * sobre(t, 0.3, 0.8, 2.3)
    for _ in range(16):
        t0 = s.rng.uniform(0.3, 1.9); u = desde(t, t0); g = s.rng.uniform(260, 700); x = x + (t > t0) * np.sin(2 * np.pi * (g * u + 900 * u ** 2)) * np.exp(-u * 30) * 0.16
    return fundido(np.tanh(x * 1.2), 0.03, 0.25)


# ---------------------------------------------------------------------- lo demás
def paso_gigante():
    """Lo que hace temblar el vaso de agua."""
    t = t_(0.95); n = len(t)
    return fundido(np.tanh(golpe(t, 0.0, 36, 6.5, 0.7) * 1.3 + golpe(t, 0.03, 62, 12, 0.3) * 0.5 + paso_bajo(marron(n), 3) * 0.2 * np.exp(-t * 4) + chasquidos(n, 30, 60) * 0.05 * np.exp(-t * 7)), 0.002, 0.25)


def mordisco():
    t = t_(0.42); n = len(t)
    return fundido(np.tanh(golpe(t, 0.05, 120, 24, 0.9) + chasquidos(n, 26, 50) * 0.35 * np.exp(-desde(t, 0.05) * 14) * (t > 0.04) + paso_alto(ruido(n), 5) * 0.25 * np.exp(-((t - 0.03) / 0.02) ** 2)), 0.002, 0.08)


def escupitajo():
    t = t_(0.6); n = len(t)
    x = paso_alto(paso_bajo(ruido(n), 3), 5) * np.exp(-desde(t, 0.05) * 11) * np.clip(t * 40, 0, 1) * 1.6 + np.sin(2 * np.pi * np.cumsum(500 * np.exp(-t * 9) + 120) / SR) * np.exp(-t * 13) * 0.5
    return fundido(np.tanh(x + chasquidos(n, 20, 40) * 0.12 * np.exp(-t * 6)), 0.003, 0.12)


def rifle_dardos():
    """El soplido del gas y el cerrojo."""
    t = t_(0.7); n = len(t)
    x = paso_alto(ruido(n), 4) * np.exp(-t * 22) * 0.9 + golpe(t, 0.0, 150, 30, 0.5) * 0.8 + np.sin(2 * np.pi * np.cumsum(900 * np.exp(-t * 20) + 200) / SR) * np.exp(-t * 26) * 0.4
    for t0, f in ((0.32, 2100), (0.41, 1500)):
        u = desde(t, t0); x = x + (t > t0) * (np.sin(2 * np.pi * f * u) + 0.6 * np.sin(2 * np.pi * f * 1.51 * u)) * np.exp(-u * 60) * 0.32
    return fundido(np.tanh(x), 0.001, 0.12)


def valla_chispazo():
    """El calambrazo: un zumbido de alta tensión que se rompe."""
    t = t_(0.75); n = len(t)
    z = np.sign(np.sin(2 * np.pi * 100 * t)) * (0.5 + 0.5 * np.sin(2 * np.pi * 50 * t)); crep = (s.rng.uniform(0, 1, n) > 0.985) * ruido(n) * 2.4
    x = z * 0.3 * np.exp(-t * 4) + np.convolve(crep, np.exp(-np.arange(160) / 30), mode='same') * 0.6 * np.exp(-t * 4.5) + golpe(t, 0, 90, 16, 0.9) + paso_alto(ruido(n), 5) * 0.4 * np.exp(-t * 16)
    return fundido(np.tanh(x * 1.2), 0.001, 0.2)


def alarma_parque():
    """La sirena de cuando se escapa uno: dos tonos que suben y bajan."""
    t = t_(3.0)
    f = 440 + 230 * (0.5 - 0.5 * np.cos(2 * np.pi * t / 1.5)); fase = 2 * np.pi * np.cumsum(f) / SR
    x = np.tanh(2.4 * np.sin(fase)) * 0.5 + np.tanh(2 * np.sin(fase * 1.5)) * 0.2
    return fundido(paso_bajo(x, 3) * 0.8, 0.03, 0.2)


def porton():
    """La puerta: el motor, las bisagras que se quejan y la madera."""
    t = t_(3.5); n = len(t); e = sobre(t, 0.2, 0.5, 3.4)
    f = 48 + 6 * np.clip(t, 0, 1); motor = np.tanh(2 * np.sin(2 * np.pi * np.cumsum(np.broadcast_to(f, t.shape)) / SR)) * 0.2 + paso_bajo(marron(n), 3) * 0.35
    g = 260 + 90 * np.sin(2 * np.pi * 0.42 * t) + lento(n, 7, 26); queja = boca(cuerdas(g, t, 0.6, 0.2), (700, 160, 1), (1500, 260, 0.7), (2600, 420, 0.4)) * np.clip(np.sin(2 * np.pi * 0.62 * t - 0.4), 0, 1) ** 0.7
    x = motor * e + queja / np.abs(queja).max() * 0.4 * e + chasquidos(n, 40, 90) * 0.06 * e + golpe(t, 0.02, 55, 9, 0.8) * 0.9
    return fundido(np.tanh(x), 0.004, 0.2)


def huevo_rompe():
    t = t_(1.1); n = len(t); x = 0
    for t0, k in ((0.02, 0.5), (0.3, 0.6), (0.46, 0.45), (0.72, 1)):
        u = desde(t, t0); x = x + (t > t0) * (paso_alto(ruido(n), 4) * np.exp(-u * 60) + np.sin(2 * np.pi * 1350 * u) * np.exp(-u * 90) * 0.6) * k + (t > t0) * chasquidos(n, 60, 26) * 0.2 * np.exp(-u * 16) * k
    # y el primer grito
    u = desde(t, 0.78); f = 900 + 500 * np.sin(np.pi * np.clip(u / 0.22, 0, 1)); c = boca(cuerdas(f, t, 0.2, 0.4), (1400, 300, 1), (2700, 500, 0.5)) * (t > 0.78) * sobre(u, 0.02, 0.12, 0.26)
    return fundido(np.tanh(x + c / np.abs(c).max() * 0.6), 0.001, 0.06)


def limpiar_fosil():
    t = t_(1.2); n = len(t)
    v = np.clip(np.sin(2 * np.pi * 3.4 * t), 0, 1) ** 0.6 + 0.6 * np.clip(-np.sin(2 * np.pi * 3.4 * t), 0, 1) ** 0.6
    return fundido(np.tanh(paso_alto(paso_bajo(ruido(n), 3), 4) * v * 0.7 + chasquidos(n, 70, 30) * 0.08), 0.03, 0.15)


def secuenciar():
    """El láser que lee, y las letras que van saliendo."""
    t = t_(1.9); n = len(t); x = np.sin(2 * np.pi * 180 * t + 2 * np.sin(2 * np.pi * 0.8 * t)) * 0.08 + np.sin(2 * np.pi * 361 * t) * 0.04
    for i in range(18):
        t0 = 0.05 + i * 0.1; f = s.rng.choice([660, 784, 880, 988, 1175]); x = x + ((t > t0) & (t < t0 + 0.05)) * np.sin(2 * np.pi * f * t) * 0.2 * np.clip((t0 + 0.05 - t) * 60, 0, 1)
    return fundido(x * sobre(t, 0.05, 0.2, 1.88), 0.01, 0.1)


LISTA = {'trex': (trex, 28), 'trex_rugido': (trex_rugido, 80), 'raptor': (raptor, 20), 'raptor_ataque': (raptor_ataque, 24), 'dilofosaurio': (dilofosaurio, 20), 'herbivoro': (herbivoro, 26), 'braquiosaurio': (braquiosaurio, 56),
         'pteranodon': (pteranodon, 32), 'mosasaurio': (mosasaurio, 40), 'paso_gigante': (paso_gigante, 36), 'mordisco': (mordisco, 16), 'escupitajo': (escupitajo, 16), 'rifle_dardos': (rifle_dardos, 24),
         'valla_chispazo': (valla_chispazo, 20), 'alarma_parque': (alarma_parque, 80), 'porton': (porton, 40), 'huevo_rompe': (huevo_rompe, 14), 'limpiar_fosil': (limpiar_fosil, 10), 'secuenciar': (secuenciar, 10)}

if __name__ == '__main__':
    os.makedirs(s.SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, dist) in LISTA.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje_jurasico:{nombre}', 'attenuation_distance': dist}], 'subtitle': f'subtitles.voltaje_jurasico.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(LISTA))

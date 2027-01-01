"""Sonidos de Voltaje: Héroe, hechos con matemáticas: las piezas que encajan, los propulsores, el estampido, los rayos, los misiles, la alarma y los villanos.

    python3 herramientas/sonidos/sonidos_heroe.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_heroe/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_heroe.py.
"""
import json
import os
import sys

import numpy as np

import sonidos as s
from sonidos import SR, fundido, t_
from sonidos_feria import NOTA, aire, clic, metalico
from sonidos_infeccion import garganta, sobre
from sonidos_planeta import color, desde, en_bucle, golpe, lento

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'heroe', 'src', 'main', 'resources', 'assets', 'voltaje_heroe')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
os.makedirs(s.SONIDOS, exist_ok=True)
s.rng = np.random.default_rng(1201)
CHAPA = ((1, 1), (1.83, 0.6), (2.71, 0.5), (4.3, 0.3), (6.1, 0.15))


def servo(t, t0, dura, f0, f1, k=0.3):
    """Un motorcito que gira: sube o baja de tono, con su zumbido de engranajes."""
    u = np.clip((t - t0) / dura, 0, 1); f = f0 + (f1 - f0) * u; fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip((t - t0) / 0.012, 0, 1) * np.clip((t0 + dura - t) / 0.02, 0, 1)
    return k * e * (np.sin(fa) + 0.5 * np.sin(fa * 2.02) + 0.35 * np.sign(np.sin(fa * 0.5)) + 0.3 * color(len(t), (f1 * 3, 0.8, 1)))


def pieza(v):
    """Un servo corto y ¡clanc!, la pieza encaja."""
    t = t_(0.5); d = (0.10, 0.13, 0.08, 0.12)[v]; f = (560, 470, 660, 395)[v]
    x = servo(t, 0.001, d, f * 0.9, f * 1.9, 0.22) + metalico(t, d, f, 24, 0.6, CHAPA) + clic(t, d, 3600, 0.9, 110, 0.9) + golpe(t, d, 120, 34, 0.2) * 0.7 + clic(t, d + 0.045, 5200, 0.6, 160, 0.4)
    return fundido(np.tanh(x * 1.5), 0.0005, 0.08)


def maleta():
    """La maleta golpea el suelo, saltan los cierres y se despliega."""
    t = t_(1.3); x = golpe(t, 0.002, 92, 20, 0.3) + metalico(t, 0.004, 300, 18, 0.5, CHAPA) + clic(t, 0.22, 4200, 0.7, 130, 0.8) + clic(t, 0.3, 4600, 0.7, 130, 0.8) + servo(t, 0.34, 0.6, 180, 620, 0.28)
    for i in range(7):
        x += metalico(t, 0.42 + i * 0.085, 420 + 90 * (i * 5 % 7), 34, 0.28, CHAPA) + clic(t, 0.42 + i * 0.085, 3800, 0.8, 150, 0.35)
    return fundido(np.tanh(x * 1.2), 0.0005, 0.15)


def nota_(t, t0, f, cae, k):
    u = desde(t, t0); return (t > t0) * k * np.clip(u / 0.008, 0, 1) * np.exp(-u * cae) * (np.sin(2 * np.pi * f * u) + 0.35 * np.sin(4 * np.pi * f * u) + 0.15 * np.sin(6 * np.pi * f * u))


def listo():
    """El reactor se enciende: un grave que sube y un acorde limpio."""
    t = t_(1.9); n = len(t); f = 55 + 190 * np.clip(t / 0.55, 0, 1) ** 2; fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.05, 0, 1) * np.exp(-desde(t, 0.5) * 3.4)
    x = (np.sin(fa) + 0.5 * np.sin(fa * 2) + 0.25 * np.sin(fa * 3)) * e * 0.55 + color(n, (2600, 0.8, 1)) * e * 0.15
    for t0, g, k in ((0.5, 392, 0.34), (0.56, 587, 0.3), (0.62, 784, 0.28), (0.7, 1175, 0.2)):
        x += nota_(t, t0, g, 3.2, k)
    return fundido(np.tanh(x * 1.2), 0.002, 0.3)


def quitar():
    """El aire que se escapa y las piezas que se sueltan."""
    t = t_(0.9); x = aire(t, 0.002, 0.6, 0.9) + servo(t, 0.03, 0.35, 700, 260, 0.2)
    for i in range(5):
        x += metalico(t, 0.05 + i * 0.07, 620 - i * 66, 30, 0.3, CHAPA)
    return fundido(np.tanh(x * 1.2), 0.001, 0.15)


def llamada():
    """El brazalete: tres pitidos que suben y el eco de la señal que se va."""
    t = t_(1.3); x = np.zeros(len(t))
    for i, f in enumerate((880, 1175, 1760)):
        for e, k in ((0, 1), (0.16, 0.4), (0.32, 0.16)):
            x += nota_(t, 0.004 + i * 0.1 + e, f, 16, 0.34 * k)
    u = desde(t, 0.32); return fundido(np.tanh(x + (t > 0.32) * 0.18 * np.sin(2 * np.pi * (1760 * u + 900 * u * u)) * np.exp(-u * 5)), 0.001, 0.2)


def propulsor():
    """El chorro de los propulsores, en bucle: aire, rugido y un silbido de turbina."""
    d = 2.0; t = t_(d + 0.5); n = len(t); m = 1 + lento(n, 16, 0.14)
    x = color(n, (180, 0.9, 1), (620, 0.8, 0.8), (1900, 0.8, 0.45), (5200, 0.9, 0.2)) * m + 0.16 * np.sin(2 * np.pi * 96 * t) * m + 0.05 * np.sin(2 * np.pi * 1410 * t + 2 * np.sin(2 * np.pi * 3 * t))
    return en_bucle(np.tanh(x * 1.1), d)


def despegue():
    t = t_(1.5); n = len(t); e = np.clip(t / 0.05, 0, 1) * np.exp(-desde(t, 0.25) * 2.6)
    x = (color(n, (160, 1.0, 1.2), (700, 0.9, 1), (2600, 0.9, 0.6)) * (1 + lento(n, 24, 0.25))) * e + golpe(t, 0.002, 58, 7, 0.5) * 0.9; f = 300 + 900 * np.clip(t / 0.9, 0, 1)
    return fundido(np.tanh((x + 0.12 * np.sin(2 * np.pi * np.cumsum(f) / SR) * e) * 1.4), 0.001, 0.4)


def boom():
    """La barrera del sonido: dos golpes secos casi juntos y un trueno que rueda."""
    t = t_(2.6); n = len(t); x = np.zeros(n)
    for t0, k in ((0.002, 1.2), (0.07, 1)):
        u = desde(t, t0); x += k * (golpe(t, t0, 44, 5, 0.7) + (t > t0) * color(n, (1500, 1.2, 1), (4200, 1, 0.6)) * np.exp(-u * 38) * 1.3)
    x += color(n, (70, 0.9, 1), (190, 0.8, 0.5)) * np.exp(-t * 1.7) * (1 + lento(n, 7, 0.45)) * 0.9; return fundido(np.tanh(x * 1.5), 0.0005, 0.8)


def aterrizaje():
    """Cae de rodillas con el puño por delante: el suelo cruje y salta la grava."""
    t = t_(1.9); n = len(t); r = np.random.default_rng(3); x = golpe(t, 0.002, 40, 5, 0.9) * 1.5 + metalico(t, 0.003, 210, 12, 0.5, CHAPA) + color(n, (900, 0.9, 1), (300, 0.8, 1)) * np.exp(-t * 11) * 1.1
    for t0 in r.uniform(0.08, 1.1, 26):
        x += clic(t, t0, r.uniform(900, 3200), 0.7, r.uniform(50, 130), 0.5 * np.exp(-t0 * 1.6))
    return fundido(np.tanh(x * 1.4), 0.0005, 0.4)


def carga():
    """El rayo que se carga en la palma: un silbido que sube durante un segundo largo."""
    t = t_(1.2); n = len(t); u = t / 1.2; f = 220 * 2 ** (u * 2.6); fa = 2 * np.pi * np.cumsum(f) / SR
    return fundido((np.sin(fa) * 0.5 + np.sin(fa * 1.5) * 0.25 + np.sin(fa * 3.01) * 0.14 + color(n, (3400, 0.6, 1)) * 0.12) * (0.25 + 0.75 * u) * (1 + 0.25 * np.sin(2 * np.pi * (8 + 22 * u) * t)), 0.03, 0.05)


def rayo(v, grande=False):
    """El disparo de la palma: un latigazo agudo que cae, con un golpe de aire."""
    d = 1.3 if grande else 0.6; t = t_(d); n = len(t); f0 = (1500, 1750, 1320)[v] * (0.62 if grande else 1); f = 120 + f0 * np.exp(-t * (9 if grande else 17)); fa = 2 * np.pi * np.cumsum(f) / SR; e = np.exp(-t * (3.6 if grande else 8.5))
    x = (np.sin(fa) + 0.5 * np.sign(np.sin(fa * 1.005)) + 0.4 * np.sin(fa * 2.01)) * e * 0.6 + color(n, (2800, 1, 1), (7000, 0.8, 0.5)) * np.exp(-t * (11 if grande else 26)) * 0.9 + golpe(t, 0.001, 62 if grande else 110, 8 if grande else 24, 0.5) * (1.3 if grande else 0.6)
    if grande:
        x += color(n, (240, 0.9, 1)) * np.exp(-t * 3.2) * 0.7
    return fundido(np.tanh(x * 1.4), 0.0005, d * 0.3)


def llama():
    t = t_(0.55); n = len(t); return fundido(np.tanh(color(n, (260, 0.9, 1), (760, 0.9, 0.9), (2600, 0.9, 0.5)) * (0.8 + 0.5 * np.abs(lento(n, 26, 0.5))) * 1.3), 0.06, 0.22)


def unirrayo_carga():
    """El pecho coge fuerza: un grave que sube, el aire que se mete hacia dentro y el silencio de antes."""
    t = t_(1.15); n = len(t); u = np.clip(t / 1.05, 0, 1); f = 60 * 2 ** (u * 3.2); fa = 2 * np.pi * np.cumsum(f) / SR; e = u ** 1.6 * np.clip((1.08 - t) / 0.03, 0, 1)
    return fundido(np.tanh((np.sin(fa) + 0.6 * np.sin(fa * 2.01) + 0.4 * np.sin(fa * 4.02) + color(n, (1200, 1.1, 1), (4200, 0.8, 0.6)) * 0.8) * e * 1.3), 0.02, 0.03)


def unirrayo():
    """El chorro del pecho: dos segundos de energía pura."""
    t = t_(2.4); n = len(t); e = np.clip(t / 0.01, 0, 1) * np.clip((2.35 - t) / 0.5, 0, 1); m = 1 + lento(n, 30, 0.2); fa = 2 * np.pi * 82 * t
    x = (np.sin(fa) + 0.6 * np.sign(np.sin(fa * 1.01)) * 0.6 + 0.5 * np.sin(fa * 6.02 + 3 * np.sin(2 * np.pi * 11 * t)) + 0.3 * np.sin(fa * 13.1)) * 0.5 * m + color(n, (420, 1, 1), (2300, 1, 0.9), (6400, 0.9, 0.4)) * m * 0.9 + golpe(t, 0.001, 50, 6, 0.6) * 1.2
    return fundido(np.tanh(x * e * 1.4), 0.001, 0.4)


def misil(v):
    t = t_(0.95); n = len(t); u = np.clip(t / 0.9, 0, 1); ruido_ = color(n, ((1500, 1900)[v], 0.9, 1), (420, 0.8, 0.8), (5200, 0.8, 0.4)); e = np.clip(t / 0.012, 0, 1) * np.exp(-t * 3.6); f = 900 + 1100 * (1 - u)
    return fundido(np.tanh((ruido_ * e * (1 + lento(n, 40, 0.3)) + clic(t, 0.001, 2400, 0.9, 70, 0.8) + 0.12 * np.sin(2 * np.pi * np.cumsum(f) / SR) * e + golpe(t, 0.001, 140, 26, 0.3) * 0.5) * 1.4), 0.0005, 0.25)


def estalla():
    t = t_(1.6); n = len(t); x = golpe(t, 0.001, 52, 5, 0.9) * 1.3 + color(n, (380, 1.2, 1.2), (1500, 1.1, 0.8)) * np.exp(-t * 7) * 1.5 + color(n, (4200, 1, 0.8)) * np.exp(-t * 20) + color(n, (110, 0.9, 1)) * np.exp(-t * 2.4) * 0.6
    return fundido(np.tanh(x * 1.5), 0.0005, 0.45)


def puno(v):
    """Un puño de metal contra algo."""
    t = t_(0.55); f = (250, 215, 290)[v]; return fundido(np.tanh((golpe(t, 0.001, 86, 20, 0.6) * 1.2 + metalico(t, 0.002, f, 17, 0.55, CHAPA) + clic(t, 0.001, 1900, 0.9, 60, 0.9)) * 1.5), 0.0005, 0.12)


def escudo():
    """La cúpula que se hincha: un acorde de cristal con una onda."""
    t = t_(1.5); n = len(t); x = sum(nota_(t, 0.002 + i * 0.02, f, 3.4, 0.24) for i, f in enumerate((330, 495, 660, 990, 1485))); w = 0.5 + 0.5 * np.sin(2 * np.pi * 9 * t)
    return fundido(np.tanh((x * (0.6 + 0.4 * w) + color(n, (2200, 1, 1)) * np.exp(-t * 9) * 0.5 + golpe(t, 0.001, 72, 11, 0.2) * 0.6) * 1.2), 0.001, 0.4)


def aviso():
    """El casco protesta: dos pitidos."""
    t = t_(0.5); return fundido(np.tanh(nota_(t, 0.002, 988, 14, 0.5) + nota_(t, 0.17, 740, 12, 0.5)), 0.001, 0.1)


def visera():
    """La visera baja: servo cortito y cierre."""
    t = t_(0.42); return fundido(np.tanh((servo(t, 0.001, 0.16, 900, 1500, 0.24) + clic(t, 0.165, 3000, 0.8, 110, 1) + metalico(t, 0.166, 830, 34, 0.5, CHAPA) + nota_(t, 0.2, 1568, 20, 0.16)) * 1.3), 0.0005, 0.08)


def roto():
    """El traje se queda sin chapa: crujidos, chispas y el motor que se para."""
    t = t_(1.8); n = len(t); r = np.random.default_rng(7); f = 320 * np.exp(-t * 1.7) + 30; fa = 2 * np.pi * np.cumsum(f) / SR; x = (np.sign(np.sin(fa)) * 0.3 + np.sin(fa * 2) * 0.3) * np.exp(-t * 1.5) + metalico(t, 0.001, 180, 8, 0.7, CHAPA) + golpe(t, 0.001, 70, 10, 0.6)
    for t0 in r.uniform(0.02, 1.1, 18):
        x += clic(t, t0, r.uniform(2400, 6200), 0.6, r.uniform(60, 160), 0.6)
    return fundido(np.tanh(x * 1.2), 0.0005, 0.4)


def brazo(v):
    """Los brazos de la plataforma."""
    t = t_(0.75); a, b = ((210, 420), (360, 190))[v]; return fundido(np.tanh(servo(t, 0.005, 0.55, a, b, 0.4) + aire(t, 0.52, 0.2, 0.5) + metalico(t, 0.56, 300, 30, 0.35, CHAPA)), 0.004, 0.1)


def alarma():
    """La central: una sirena que sube y baja dos veces y media."""
    t = t_(3.2); f = 620 + 330 * (0.5 - 0.5 * np.cos(2 * np.pi * t / 1.25)); fa = 2 * np.pi * np.cumsum(f) / SR; x = np.sin(fa) + 0.5 * np.sin(fa * 2) + 0.34 * np.sin(fa * 3) + 0.2 * np.sin(fa * 5)
    return fundido(np.tanh(x * 0.8), 0.03, 0.5)


def meteorito():
    """Algo enorme que cae ardiendo: un rugido que tiembla."""
    t = t_(2.6); n = len(t); x = (color(n, (64, 0.9, 1.3), (180, 0.9, 1), (700, 1, 0.5)) * (1 + lento(n, 13, 0.35)) + 0.25 * np.sin(2 * np.pi * 47 * t)); r = np.random.default_rng(11)
    for t0 in r.uniform(0.05, 2.1, 22):
        x += clic(t, t0, r.uniform(700, 2200), 0.8, r.uniform(40, 90), 0.5)
    return fundido(np.tanh(x * 1.3), 0.3, 0.7)


def avion():
    """Los reactores de un avión de pasajeros que no va bien: silbido con tos."""
    t = t_(2.6); n = len(t); tos = 1 - 0.55 * (np.sin(2 * np.pi * 2.3 * t) > 0.72); x = color(n, (210, 1, 1), (900, 0.9, 0.7), (3000, 0.9, 0.35)) + 0.2 * np.sin(2 * np.pi * (1180 * t + 14 * np.sin(2 * np.pi * 0.7 * t))) + 0.14 * np.sin(2 * np.pi * (1770 * t + 20 * np.sin(2 * np.pi * 0.7 * t)))
    return fundido(np.tanh(x * tos * 1.1), 0.3, 0.7)


def villano():
    """La carcajada del malo, por un altavoz."""
    t = t_(2.1); n = len(t); x = np.zeros(n)
    for i, t0 in enumerate((0.03, 0.27, 0.5, 0.72, 0.95, 1.2)):
        d = 0.19 + 0.03 * i; u = desde(t, t0); e = (t > t0) * np.clip(u / 0.02, 0, 1) * np.clip((d - u) / 0.06, 0, 1); f = (150 - i * 9) * (1 - 0.16 * np.clip(u / d, 0, 1))
        x += e * garganta(t, f * np.ones(n), ((720, 0.25, 1), (1180, 0.22, 0.7), (2600, 0.3, 0.35)), 0.5, 0.3) * (1 - i * 0.06)
    eco = np.zeros(n); q = int(0.16 * SR); eco[q:] = x[:-q] * 0.35; return fundido(np.tanh((x + eco) * 1.8), 0.002, 0.3)


def fama():
    """La fanfarria del héroe: cuatro notas de metales y un platillo."""
    t = t_(2.3); n = len(t); x = color(n, (7000, 0.9, 1)) * np.exp(-desde(t, 0.48) * 3.4) * (t > 0.48) * 0.22
    for t0, fs, d in ((0.002, (392,), 0.14), (0.16, (392,), 0.14), (0.32, (523,), 0.14), (0.48, (392, 523, 659, 784), 1.5)):
        for f in fs:
            u = desde(t, t0); e = (t > t0) * np.clip(u / 0.02, 0, 1) * np.clip((d - u) / (0.05 if d < 1 else 0.9), 0, 1); v = 1 + 0.004 * np.sin(2 * np.pi * 5.5 * u)
            x += e * sum(np.sin(2 * np.pi * f * k * u * v) / k ** 1.1 for k in range(1, 8)) * 0.3 / len(fs) ** 0.6
    return fundido(np.tanh(x * 1.2), 0.002, 0.3)


VARIOS = {'pieza': (pieza, 4), 'rayo': (rayo, 3), 'misil': (misil, 2), 'golpe': (puno, 3), 'brazo': (brazo, 2)}
TODOS = {f'{n}_{i}': (lambda f=f, i=i: f(i)) for n, (f, c) in VARIOS.items() for i in range(c)}
LISTA = {n: [f'{n}_{i}' for i in range(c)] for n, (f, c) in VARIOS.items()}
SUELTOS = {'maleta': maleta, 'listo': listo, 'quitar': quitar, 'llamada': llamada, 'propulsor': propulsor, 'despegue': despegue, 'boom': boom, 'aterrizaje': aterrizaje, 'carga': carga, 'rayo_fuerte': lambda: rayo(0, True), 'llama': llama, 'unirrayo_carga': unirrayo_carga,
           'unirrayo': unirrayo, 'estalla': estalla, 'escudo': escudo, 'aviso': aviso, 'visera': visera, 'roto': roto, 'alarma': alarma, 'meteorito': meteorito, 'avion': avion, 'villano': villano, 'fama': fama}
TODOS.update(SUELTOS); LISTA.update({n: [n] for n in SUELTOS})
LEJOS = {'propulsor': 32, 'despegue': 40, 'boom': 96, 'aterrizaje': 40, 'rayo': 32, 'rayo_fuerte': 48, 'unirrayo': 48, 'unirrayo_carga': 32, 'misil': 32, 'estalla': 64, 'alarma': 48, 'meteorito': 64, 'avion': 64, 'villano': 48, 'fama': 32, 'listo': 24}


if __name__ == '__main__':
    for nombre, f in TODOS.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
    json.dump({n: {'sounds': [{'name': f'voltaje_heroe:{a}', 'attenuation_distance': LEJOS.get(n, 16)} for a in l], 'subtitle': f'subtitles.voltaje_heroe.{n}'} for n, l in LISTA.items()}, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(TODOS))

"""Sonidos de Voltaje: Cocina, hechos con matemáticas: el cuchillo en la tabla, el aceite, la olla, el timbre de la comanda, los robots y lo que hacen algunos platos.

    python3 herramientas/sonidos/sonidos_cocina.py [nombres]     (necesita numpy y ffmpeg; sin nombres, los hace todos)

Escribe assets/voltaje_cocina/sounds/*.ogg y sounds.json. Los subtítulos los pone datos_cocina.py.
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

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cocina', 'src', 'main', 'resources', 'assets', 'voltaje_cocina')
s.SONIDOS = os.path.join(RAIZ, 'sounds')
os.makedirs(s.SONIDOS, exist_ok=True)
s.rng = np.random.default_rng(1101)


def burbujas(t, cuantas, f0, f1, k, r):
    """Gotas que suben de tono, como el agua o el aceite al hervir."""
    x = np.zeros(len(t)); d = t[-1]
    for _ in range(cuantas):
        t0 = r.uniform(0, d - 0.08); f = r.uniform(f0, f1); u = desde(t, t0); x += (t > t0) * k * r.uniform(0.4, 1) * np.sin(2 * np.pi * f * u * (1 + u * 9)) * np.exp(-u * 48)
    return x


def corte(v):
    """El golpe seco del cuchillo contra la madera."""
    t = t_(0.22); f = (330, 300, 356)[v]; x = metalico(t, 0.002, f, 48, 0.7, ((1, 1), (2.3, 0.45), (3.9, 0.2))) + clic(t, 0.001, 3400, 0.8, 120, 0.8) + golpe(t, 0.002, 150, 50, 0.1) * 0.7 + metalico(t, 0.004, 3900 + v * 260, 60, 0.10)
    return fundido(np.tanh(x * 1.4), 0.0005, 0.05)


def chisporroteo(n, r, k=1.0):
    """Aceite caliente: un siseo con chasquidos sueltos."""
    x = color(n, (6200, 0.9, 1), (3300, 0.7, 0.6)) * (0.35 + 0.3 * np.abs(lento(n, 14, 0.3))); q = np.zeros(n)
    for i in r.integers(0, n - 400, int(n / SR * 46)):
        m = 260; q[i:i + m] += r.uniform(0.3, 1) * r.standard_normal(m) * np.exp(-np.arange(m) / 40)
    return (x + q * 0.5) * k


def sarten():
    """Algo cae en la sartén caliente."""
    r = np.random.default_rng(5); t = t_(0.9); n = len(t); return fundido(np.tanh(metalico(t, 0.002, 620, 26, 0.25) + chisporroteo(n, r) * np.exp(-t * 3) * 1.1), 0.001, 0.2)


def frie():
    r = np.random.default_rng(6); t = t_(1.0); return fundido(chisporroteo(len(t), r, 0.8), 0.12, 0.3)


def hierve():
    r = np.random.default_rng(7); t = t_(1.0); return fundido(np.tanh(burbujas(t, 34, 260, 760, 0.5, r) + color(len(t), (900, 0.8, 1)) * 0.08), 0.1, 0.25)


def timbre():
    """¡Ding! El timbre del mostrador, dos veces."""
    t = t_(1.5); x = sum(metalico(t, t0, 2093, 4.6, k, ((1, 1), (2.0, 0.4), (2.98, 0.3), (4.2, 0.12))) for t0, k in ((0.002, 0.6), (0.17, 0.75))); return fundido(np.tanh(x + clic(t, 0.001, 4200, 0.6, 150, 0.2)), 0.0005, 0.3)


def plato(v):
    t = t_(0.5); f = (1480, 1660)[v]; x = metalico(t, 0.002, f, 13, 0.5, ((1, 1), (1.58, 0.7), (2.71, 0.5), (4.1, 0.25))) + metalico(t, 0.07, f * 1.02, 17, 0.25) + golpe(t, 0.002, 210, 40, 0.1) * 0.3; return fundido(np.tanh(x * 1.2), 0.0005, 0.12)


def caja():
    """La caja registradora: las teclas, el cajón y la campanilla."""
    t = t_(1.2); x = clic(t, 0.002, 1900, 0.6, 90, 0.5) + clic(t, 0.07, 2300, 0.6, 90, 0.4) + metalico(t, 0.16, NOTA(96), 6, 0.55) + golpe(t, 0.16, 120, 20, 0.2) * 0.6 + color(len(t), (1500, 0.7, 1)) * np.clip((t - 0.17) / 0.02, 0, 1) * np.exp(-desde(t, 0.17) * 11) * 0.35
    for i in range(7):
        x = x + metalico(t, 0.36 + i * 0.055 + 0.01 * (i % 3), 2600 + (i * 577) % 1500, 24, 0.13)
    return fundido(np.tanh(x * 1.2), 0.0005, 0.2)


def pedido():
    """«¡Oiga!»: dos notas de xilófono."""
    t = t_(0.6); par = ((1, 1), (3.93, 0.3), (9.2, 0.08)); return fundido(np.tanh(metalico(t, 0.002, NOTA(79), 11, 0.6, par) + metalico(t, 0.13, NOTA(84), 9, 0.7, par)), 0.0005, 0.15)


def estrella():
    """La Estrella Voltaje: un arpegio que sube, un acorde de metales y polvo de campanillas."""
    t = t_(3.4); x = np.zeros(len(t))
    for i, m in enumerate((67, 71, 74, 79, 83, 86)):
        x += metalico(t, 0.002 + i * 0.085, NOTA(m + 12), 3.6, 0.22)
    e = np.clip(desde(t, 0.55) / 0.04, 0, 1) * np.exp(-desde(t, 0.55) * 1.3) * (t > 0.55)
    for m in (55, 62, 67, 71, 74):
        fa = 2 * np.pi * NOTA(m) * t * (1 + 0.0012 * np.sin(2 * np.pi * 5.4 * t)); x += e * 0.12 * sum(np.sin(fa * h) / h ** 1.1 for h in range(1, 7))
    r = np.random.default_rng(8)
    for i in range(26):
        x += metalico(t, 0.6 + r.uniform(0, 1.8), NOTA(int(r.choice((91, 95, 98, 103, 107)))), 9, 0.07)
    return fundido(np.tanh(x * 1.1), 0.001, 0.6)


def robot(v):
    """El robot camarero: un «miau» de sintetizador."""
    t = t_(0.55); f = (520, 600)[v] * (1 + 0.55 * np.sin(np.pi * np.clip(t / 0.42, 0, 1)) ** 1.4); fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.03, 0, 1) * np.clip((0.5 - t) / 0.14, 0, 1)
    abre = np.sin(np.pi * np.clip(t / 0.46, 0, 1)); return fundido(np.tanh((np.sin(fa) + abre * (0.7 * np.sin(2 * fa) + 0.5 * np.sin(3 * fa) + 0.25 * np.sin(5 * fa))) * e * 0.5), 0.004, 0.06)


def ruedas():
    t = t_(0.4); return fundido(color(len(t), (520, 0.8, 1), (1700, 0.5, 0.25)) * 0.4 + 0.06 * np.sin(2 * np.pi * 310 * t), 0.08, 0.16)


def servo():
    """Un brazo que se mueve: el motor sube y baja."""
    t = t_(0.42); f = 240 + 300 * np.sin(np.pi * np.clip(t / 0.36, 0, 1)); fa = 2 * np.pi * np.cumsum(f) / SR; e = np.clip(t / 0.02, 0, 1) * np.clip((0.4 - t) / 0.06, 0, 1)
    return fundido(np.tanh((np.sin(fa) + 0.5 * np.sin(3 * fa) + 0.3 * np.sin(7 * fa) + color(len(t), (2400, 0.6, 1)) * 0.25) * e * 0.5), 0.002, 0.05)


def aliento():
    """Una bocanada de fuego."""
    t = t_(0.7); n = len(t); x = color(n, (240, 0.9, 1), (700, 0.8, 0.8), (2300, 0.7, 0.35)) * (0.7 + 0.5 * lento(n, 22, 0.3)) * np.clip(t / 0.05, 0, 1) * np.exp(-desde(t, 0.2) * 5); return fundido(np.tanh(x * 1.6), 0.004, 0.2)


def gas(v):
    """El cocido explosivo. No hace falta explicar más."""
    d = (0.75, 0.5, 1.0)[v]; t = t_(d + 0.1); n = len(t); f = (92, 128, 78)[v] * (1 + 0.22 * lento(n, 9, 0.4) - 0.25 * t / d); fa = np.cumsum(f) / SR; p = fa % 1; pulso = np.exp(-p * 7) * (0.7 + 0.5 * lento(n, 30, 0.4))
    x = pulso * (np.sin(2 * np.pi * 230 * p / f * 1.6) + 0.5 * color(n, (420, 0.8, 1), (1100, 0.6, 0.4))); e = np.clip(t / 0.015, 0, 1) * np.clip((d - t) / 0.16, 0, 1); return fundido(np.tanh((x - x.mean()) * e * 2.2 + color(n, (900, 0.8, 1)) * e * 0.12), 0.003, 0.05)


def chispazo():
    r = np.random.default_rng(9); t = t_(0.7); n = len(t); x = np.zeros(n)
    for i in range(13):
        t0 = r.uniform(0, 0.22) if i else 0.002; x += clic(t, t0, r.uniform(1800, 5200), 0.7, r.uniform(30, 90), r.uniform(0.3, 0.9))
    fa = 2 * np.pi * 118 * t; return fundido(np.tanh((x + (np.sign(np.sin(fa)) * 0.3 + np.sin(fa * 7) * 0.2) * np.exp(-t * 9) + golpe(t, 0.002, 90, 14, 0.4) * 0.5) * 1.2), 0.0005, 0.15)


def pisoton():
    t = t_(1.1); n = len(t); return fundido(np.tanh((golpe(t, 0.002, 46, 6, 0.6) * 1.2 + golpe(t, 0.004, 95, 16, 0.4) * 0.6 + color(n, (260, 0.8, 1), (900, 0.7, 0.4)) * np.exp(-t * 6) * 0.6) * 1.3), 0.0005, 0.3)


def bonk():
    """El sartenazo."""
    t = t_(1.0); return fundido(np.tanh(metalico(t, 0.002, 415, 5.5, 0.7, ((1, 1), (1.47, 0.8), (2.09, 0.6), (2.95, 0.4), (4.4, 0.2))) + golpe(t, 0.002, 130, 26, 0.3) * 0.8 + clic(t, 0.001, 2600, 0.7, 90, 0.5)), 0.0005, 0.25)


TODOS = {**{f'corte_{i}': (lambda i=i: corte(i)) for i in range(3)}, 'sarten': sarten, 'frie': frie, 'hierve': hierve, 'timbre': timbre, 'plato_0': lambda: plato(0), 'plato_1': lambda: plato(1), 'caja': caja, 'pedido': pedido, 'estrella': estrella, 'robot_0': lambda: robot(0), 'robot_1': lambda: robot(1),
         'ruedas': ruedas, 'servo': servo, 'aliento': aliento, **{f'gas_{i}': (lambda i=i: gas(i)) for i in range(3)}, 'chispazo': chispazo, 'pisoton': pisoton, 'bonk': bonk}
LISTA = {n: [n] for n in ('sarten', 'frie', 'hierve', 'timbre', 'caja', 'pedido', 'estrella', 'ruedas', 'servo', 'aliento', 'chispazo', 'pisoton', 'bonk')}
LISTA.update(corte=['corte_0', 'corte_1', 'corte_2'], plato=['plato_0', 'plato_1'], robot=['robot_0', 'robot_1'], gas=['gas_0', 'gas_1', 'gas_2'])
LEJOS = {'timbre': 24, 'estrella': 48, 'pisoton': 32, 'frie': 10, 'hierve': 10, 'ruedas': 8, 'servo': 10, 'robot': 14}


if __name__ == '__main__':
    for nombre, f in TODOS.items():
        if len(sys.argv) < 2 or nombre in sys.argv[1:]:
            s.guardar_ogg(nombre, f())
    json.dump({n: {'sounds': [{'name': f'voltaje_cocina:{a}', 'attenuation_distance': LEJOS.get(n, 16)} for a in l], 'subtitle': f'subtitles.voltaje_cocina.{n}'} for n, l in LISTA.items()}, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    print('sonidos:', len(TODOS), {n: round(len(f()) / SR, 2) for n, f in TODOS.items()} if 'ver' in sys.argv else '')

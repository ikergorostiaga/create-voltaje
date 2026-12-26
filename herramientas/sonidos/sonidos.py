"""Sonidos propios de Create: Voltaje. Se hacen con matemáticas (ondas y ruido), sin grabaciones,
y se guardan como .ogg (mono, que es lo que Minecraft necesita para que suenen desde un sitio).

    python3 herramientas/sonidos/sonidos.py [nombre...]      (necesita numpy y ffmpeg; con nombres, solo se rehacen esos)

Escribe assets/voltaje/sounds/*.ogg y assets/voltaje/sounds.json (con los subtítulos).
"""
import json
import os
import subprocess
import sys
import tempfile
import wave

import numpy as np

SR = 44100
RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje')
SONIDOS = os.path.join(RAIZ, 'sounds')
rng = np.random.default_rng(1234)


def t_(dur):
    return np.arange(int(SR * dur)) / SR


def ruido(n):
    return rng.uniform(-1, 1, n)


def marron(n):
    """Ruido grave (como un rugido): ruido blanco acumulado."""
    x = np.cumsum(ruido(n))
    x -= np.convolve(x, np.ones(2000) / 2000, mode='same')
    return x / (np.max(np.abs(x)) + 1e-9)


def paso_bajo(x, k):
    return np.convolve(x, np.ones(k) / k, mode='same')


def paso_alto(x, k):
    return x - paso_bajo(x, k)


def fundido(x, entra=0.05, sale=0.1):
    n = len(x)
    e = np.ones(n)
    a, b = int(SR * entra), int(SR * sale)
    if a:
        e[:a] = np.linspace(0, 1, a)
    if b:
        e[n - b:] = np.linspace(1, 0, b)
    return x * e


def barrido(f0, f1, dur):
    t = t_(dur)
    f = np.linspace(f0, f1, len(t))
    return np.sin(2 * np.pi * np.cumsum(f) / SR)


def normal(x, pico=0.8):
    return x / (np.max(np.abs(x)) + 1e-9) * pico


# ---------------------------------------------------------------- cada sonido
def motor_zumbido():
    t = t_(2.0)
    x = (np.sin(2 * np.pi * 100 * t) * 0.6 + np.sin(2 * np.pi * 200 * t) * 0.35 + np.sin(2 * np.pi * 300 * t) * 0.15
         + np.sin(2 * np.pi * 1450 * t + 2 * np.sin(2 * np.pi * 6 * t)) * 0.06)
    x += paso_bajo(ruido(len(t)), 20) * 0.25
    x *= 1 + 0.08 * np.sin(2 * np.pi * 3 * t)
    return fundido(x, 0.25, 0.25)


def bateria_zumbido():
    t = t_(2.0)
    x = sum(np.sin(2 * np.pi * 120 * k * t) / k ** 1.3 for k in range(1, 8))
    chisp = (rng.uniform(0, 1, len(t)) > 0.9993) * 1.0
    x += np.convolve(chisp, np.exp(-np.arange(200) / 30), mode='same') * ruido(len(t)) * 0.8
    return fundido(x, 0.3, 0.3)


def tesla_chispazo():
    n = int(SR * 0.7)
    t = t_(0.7)
    puertas = np.repeat(rng.uniform(0, 1, n // 220 + 1) > 0.45, 220)[:n]
    x = paso_alto(ruido(n), 6) * puertas
    x += np.sign(np.sin(2 * np.pi * 120 * t)) * 0.25 * puertas
    x *= np.exp(-t * 4.5)
    x[:300] *= np.linspace(0, 1, 300)
    return x


def reactor_rugido():
    t = t_(3.0)
    x = marron(len(t)) * 0.8
    x += (np.sin(2 * np.pi * 42 * t) + np.sin(2 * np.pi * 44.5 * t)) * 0.45
    x += np.sin(2 * np.pi * 84 * t) * 0.15
    x += paso_bajo(ruido(len(t)), 6) * 0.08
    return fundido(x, 0.6, 0.6)


def refineria():
    t = t_(3.0)
    x = paso_alto(ruido(len(t)), 4) * 0.12
    for _ in range(26):
        ini = rng.uniform(0, 2.8)
        dur = rng.uniform(0.05, 0.12)
        f0 = rng.uniform(180, 420)
        b = barrido(f0, f0 * 2.2, dur) * np.exp(-t_(dur) * 25)
        i = int(ini * SR)
        x[i:i + len(b)] += b * 0.6
    x += marron(len(t)) * 0.3
    return fundido(x, 0.4, 0.4)


def geiger():
    n = int(SR * 0.03)
    x = ruido(n) * np.exp(-np.arange(n) / 60)
    x[:3] = [1, -0.9, 0.7]
    return x


def cohete():
    t = t_(7.0)
    x = marron(len(t)) * 1.0 + paso_bajo(ruido(len(t)), 3) * 0.5
    crep = (rng.uniform(0, 1, len(t)) > 0.996) * ruido(len(t)) * 2.0
    x += np.convolve(crep, np.exp(-np.arange(400) / 80), mode='same')
    env = np.clip(t / 1.2, 0, 1) * np.clip((7.0 - t) / 3.5, 0, 1)
    return x * env


def cuenta_atras():
    t = t_(0.22)
    x = np.sin(2 * np.pi * 880 * t) + np.sin(2 * np.pi * 1760 * t) * 0.3
    return fundido(x, 0.005, 0.05)


def railgun_carga():
    x = barrido(180, 2200, 1.3) * 0.7 + barrido(360, 4400, 1.3) * 0.2
    t = t_(1.3)
    x *= 0.4 + 0.6 * t / 1.3
    x += paso_alto(ruido(len(t)), 5) * 0.05 * t
    return fundido(x, 0.05, 0.05)


def railgun_disparo():
    t = t_(0.9)
    x = np.zeros(len(t))
    c = int(SR * 0.03)
    x[:c] += ruido(c) * np.linspace(1, 0.2, c) * 1.4
    z = barrido(3200, 160, 0.5) * np.exp(-t_(0.5) * 6)
    x[:len(z)] += z * 0.8
    x += np.sin(2 * np.pi * 55 * t) * np.exp(-t * 7) * 0.9
    x += marron(len(t)) * np.exp(-t * 5) * 0.5
    return x


def coche():
    t = t_(1.0)
    vib = 4 * np.sin(2 * np.pi * 5 * t)
    x = np.sin(2 * np.pi * (420 * t) + vib) * 0.5 + np.sin(2 * np.pi * (840 * t) + vib) * 0.25
    x += np.sin(2 * np.pi * 70 * t) * 0.25 + paso_bajo(ruido(len(t)), 30) * 0.4
    return fundido(x, 0.15, 0.15)


def alarma():
    t = t_(1.0)
    f = np.where((t * 4).astype(int) % 2 == 0, 900, 620)
    fase = np.cumsum(f) / SR
    x = np.tanh(3 * np.sin(2 * np.pi * fase)) * 0.7
    return fundido(x, 0.01, 0.05)


def superordenador():
    t = t_(3.0)
    x = paso_bajo(ruido(len(t)), 12) * 0.6 + np.sin(2 * np.pi * 60 * t) * 0.1
    for _ in range(9):
        ini = rng.uniform(0.1, 2.7)
        f = rng.choice([1200, 1500, 1800, 2400])
        b = np.sin(2 * np.pi * f * t_(0.06)) * 0.35
        i = int(ini * SR)
        x[i:i + len(b)] += fundido(b, 0.003, 0.01)
    return fundido(x, 0.4, 0.4)


def impresora():
    x = np.zeros(0)
    for f in (300, 450, 380, 600, 520, 300, 700, 450, 380, 520):
        tt = t_(0.18)
        paso = np.sign(np.sin(2 * np.pi * f * tt)) * 0.3 + np.sin(2 * np.pi * f * 2 * tt) * 0.2
        x = np.concatenate([x, fundido(paso, 0.01, 0.02), np.zeros(int(SR * 0.02))])
    return fundido(x + paso_bajo(ruido(len(x)), 20) * 0.15, 0.05, 0.1)


def varita():
    t = t_(0.55)
    x = sum(np.sin(2 * np.pi * f * t) * a for f, a in ((1200, 0.5), (1800, 0.35), (2400, 0.25), (3600, 0.1)))
    x *= np.exp(-t * 7)
    br = (rng.uniform(0, 1, len(t)) > 0.995) * ruido(len(t))
    x += np.convolve(br, np.exp(-np.arange(100) / 15), mode='same') * 0.6 * np.exp(-t * 4)
    x[:200] *= np.linspace(0, 1, 200)
    return x


def tubo_salida():
    """El tapón que se abre, y el aire que se te lleva."""
    t = t_(1.1)
    aire = paso_bajo(ruido(len(t)), 10) * np.interp(t, [0, 0.1, 0.45, 1.1], [0, 1, 0.55, 0])
    x = aire * (0.6 + 0.4 * np.sin(2 * np.pi * np.cumsum(np.linspace(30, 90, len(t))) / SR)) * 2.2
    x += barrido(140, 900, 1.1) * 0.22 * np.exp(-((t - 0.35) / 0.2) ** 2)
    x += np.sin(2 * np.pi * 190 * t * (1 - 0.5 * t)) * np.exp(-t * 26) * 1.1      # el «pop»
    return fundido(x, 0.004, 0.2)


def tubo_llegada():
    """Frena, y te suelta de golpe."""
    t = t_(1.0)
    aire = paso_bajo(ruido(len(t)), 14) * np.interp(t, [0, 0.35, 0.5, 1.0], [0.15, 1, 0.4, 0])
    x = aire * 2.0 + barrido(760, 120, 1.0) * 0.2 * np.exp(-((t - 0.25) / 0.2) ** 2)
    k = int(0.42 * SR)
    g = t[:len(t) - k]
    x[k:] += np.sin(2 * np.pi * (95 + 60 * np.exp(-g * 30)) * g) * np.exp(-g * 14) * 1.2
    x[k:] += paso_alto(ruido(len(g)), 8) * np.exp(-g * 9) * 0.35      # el aire que sobra
    return fundido(x, 0.02, 0.2)


def tubo_viento():
    """El aire por dentro del tubo, en bucle: acaba como empieza."""
    n = SR * 3
    t = np.arange(n) / SR
    r = paso_bajo(ruido(n * 2), 26)
    f = np.linspace(0, 1, n)
    x = r[:n] * np.sqrt(f) + r[n:] * np.sqrt(1 - f)
    x *= 1 + 0.35 * np.sin(2 * np.pi * t * 2 / 3) + 0.15 * np.sin(2 * np.pi * t * 7 / 3)
    silbido = paso_bajo(ruido(n * 2), 5)
    silbido = silbido[:n] * np.sqrt(f) + silbido[n:] * np.sqrt(1 - f)
    return x * 3 + silbido * 0.25 + 0.06 * np.sin(2 * np.pi * 220 * t + 3 * np.sin(2 * np.pi * t / 3))


def avioneta():
    """Un segundo de motor eléctrico con la hélice de tres palas (60 golpes por segundo), para repetir sin que se note."""
    n, cola = SR, int(SR * 0.12)
    t = np.arange(n + cola) / SR
    x = sum(np.sin(2 * np.pi * f * t + i) * g for i, (f, g) in enumerate(((60, 0.55), (120, 0.5), (180, 0.3), (240, 0.2), (300, 0.1), (420, 0.06))))
    p = (t * 60) % 1
    x += paso_bajo(ruido(len(t)), 14) * np.exp(-p * 5) * 1.5
    x *= 1 + 0.12 * np.sin(2 * np.pi * 5 * t)
    x += np.sin(2 * np.pi * 880 * t + 1.5 * np.sin(2 * np.pi * 6 * t)) * 0.07 + np.sin(2 * np.pi * 1760 * t) * 0.03
    x = np.tanh(x * 1.1)
    # la cola se funde con el principio
    k = np.linspace(0, 1, cola)
    x[:cola] = x[:cola] * k + x[n:] * (1 - k)
    return x[:n]


def argos():
    """El rugido de una máquina enorme: una bocina grave que se rompe, con engranajes que rozan."""
    dur = 2.2
    t = t_(dur)
    f = 58 * (1 + 0.25 * np.exp(-((t - 0.5) / 0.3) ** 2)) * np.where(t > 1.3, 1 - 0.28 * (t - 1.3), 1)
    fase = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(fase * k + 0.7 * k) / k ** 0.8 for k in range(1, 14))
    x *= 1 + 0.55 * np.sin(2 * np.pi * 23 * t) * np.clip(t * 2, 0, 1)
    x = np.tanh(x * 0.9)
    roce = paso_alto(ruido(len(t)), 20) * (np.sin(2 * np.pi * 9 * t) > 0.3) * 0.22
    x += paso_bajo(roce, 3) + np.sin(2 * np.pi * 311 * t + 3 * np.sin(2 * np.pi * 41 * t)) * 0.12 * np.exp(-t * 1.2)
    # un poco de sala: el eco de la nave del reactor
    for d, g in ((0.09, 0.35), (0.17, 0.25), (0.29, 0.16)):
        k = int(SR * d)
        x[k:] += x[:-k] * g
    return fundido(x, 0.12, 0.7)


def argos_paso():
    """Una pata de varias toneladas: el golpe, la chapa que resuena y el siseo del pistón."""
    t = t_(0.7)
    x = np.sin(2 * np.pi * (48 - 14 * np.clip(t * 5, 0, 1)) * t) * np.exp(-t * 11) * 1.4
    x += sum(np.sin(2 * np.pi * q * t) * np.exp(-t * (13 + i * 5)) * 0.24 / (i + 1) for i, q in enumerate((233, 411, 677, 1130)))
    x += paso_bajo(ruido(len(t)), 9) * np.exp(-t * 26) * 0.9
    x += paso_alto(ruido(len(t)), 6) * np.exp(-((t - 0.34) / 0.09) ** 2) * 0.09
    return fundido(np.tanh(x * 1.3), 0.002, 0.2)


def argos_rayo():
    """Segundo y medio cargando, cada vez más agudo, y luego el chorro."""
    carga, chorro = 1.5, 2.9
    t = t_(carga)
    f = 90 * (9 ** (t / carga))
    x = np.sin(2 * np.pi * np.cumsum(f) / SR + 1.6 * np.sin(2 * np.pi * np.cumsum(f * 1.5) / SR)) * (0.12 + 0.6 * (t / carga) ** 2)
    x *= 1 - 0.3 * (np.sin(2 * np.pi * (6 + 18 * t / carga) * t) > 0)
    u = t_(chorro)
    y = sum(np.sin(2 * np.pi * q * u + 2.2 * np.sin(2 * np.pi * q * 0.51 * u)) * g for q, g in ((74, 0.8), (111, 0.6), (222, 0.35), (890, 0.12)))
    y += paso_alto(ruido(len(u)), 5) * 0.28 + marron(len(u)) * 0.5
    y *= 1 + 0.2 * np.sin(2 * np.pi * 31 * u)
    y = np.tanh(y * 1.3) * (1 + 0.8 * np.exp(-u * 14))
    return fundido(np.concatenate((x, y)), 0.05, 0.3)


def rodador():
    t = t_(0.28)
    f = 240 + 1900 * np.exp(-t * 17)
    x = np.sign(np.sin(2 * np.pi * np.cumsum(f) / SR)) * 0.5 + np.sin(2 * np.pi * np.cumsum(f * 0.5) / SR) * 0.6
    return fundido(paso_bajo(x, 5) * np.exp(-t * 10) + paso_alto(ruido(len(t)), 8) * np.exp(-t * 60) * 0.5, 0.002, 0.06)


LISTA = {
    # nombre: (función, subtítulo es, subtítulo en, distancia a la que se deja de oír)
    'motor_zumbido': (motor_zumbido, 'Motor eléctrico zumba', 'Electric motor hums', 16),
    'bateria_zumbido': (bateria_zumbido, 'Batería zumba', 'Battery hums', 12),
    'tesla_chispazo': (tesla_chispazo, 'Chispazo', 'Electric zap', 24),
    'reactor_rugido': (reactor_rugido, 'Reactor ruge', 'Reactor rumbles', 32),
    'refineria': (refineria, 'Refinería burbujea', 'Refinery bubbles', 20),
    'geiger': (geiger, 'Contador Geiger', 'Geiger counter clicks', 8),
    'cohete': (cohete, 'Cohete despega', 'Rocket launches', 128),
    'cuenta_atras': (cuenta_atras, 'Cuenta atrás', 'Countdown beeps', 48),
    'railgun_carga': (railgun_carga, 'Cañón de riel se carga', 'Railgun charges', 16),
    'railgun_disparo': (railgun_disparo, 'Disparo del cañón de riel', 'Railgun fires', 48),
    'coche': (coche, 'Coche eléctrico', 'Electric car', 16),
    'alarma': (alarma, 'Alarma del reactor', 'Reactor alarm', 48),
    'superordenador': (superordenador, 'Superordenador calcula', 'Supercomputer computes', 16),
    'impresora': (impresora, 'Impresora 3D trabaja', 'Printer whirs', 12),
    'varita': (varita, 'Varita de construcción', 'Building wand', 16),
    'tubo_salida': (tubo_salida, 'Un tubo se lleva a alguien', 'Travel tube launches', 24),
    'tubo_llegada': (tubo_llegada, 'Alguien sale de un tubo', 'Travel tube arrives', 24),
    'tubo_viento': (tubo_viento, 'Viento en el tubo', 'Wind in the tube', 16),
    'avioneta': (avioneta, 'Avioneta eléctrica', 'Electric plane', 48),
    'argos': (argos, 'Argos ruge', 'Argos roars', 64),
    'argos_paso': (argos_paso, 'Argos camina', 'Argos stomps', 40),
    'argos_rayo': (argos_rayo, 'Argos carga el láser', 'Argos charges its laser', 64),
    'rodador': (rodador, 'Disparo láser', 'Laser shot', 24),
}


def guardar_ogg(nombre, x):
    x = normal(np.asarray(x, dtype=np.float64))
    s = (x * 32767).astype(np.int16)
    with tempfile.TemporaryDirectory() as d:
        w = os.path.join(d, 'a.wav')
        with wave.open(w, 'wb') as f:
            f.setnchannels(1)
            f.setsampwidth(2)
            f.setframerate(SR)
            f.writeframes(s.tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-ac', '1', '-c:a', 'libvorbis', '-q:a', '3',
                        os.path.join(SONIDOS, nombre + '.ogg')], check=True)


def main(solo=()):
    os.makedirs(SONIDOS, exist_ok=True)
    js = {}
    for nombre, (f, _, _, dist) in LISTA.items():
        if not solo or nombre in solo:
            guardar_ogg(nombre, f())
        js[nombre] = {'sounds': [{'name': f'voltaje:{nombre}', 'attenuation_distance': dist}],
                      'subtitle': f'subtitles.voltaje.{nombre}'}
    json.dump(js, open(os.path.join(RAIZ, 'sounds.json'), 'w'), indent=2)
    # subtítulos en los idiomas
    for idx, archivo in ((1, 'es_es.json'), (2, 'en_us.json')):
        p = os.path.join(RAIZ, 'lang', archivo)
        d = json.load(open(p, encoding='utf-8'))
        for nombre, datos in LISTA.items():
            d[f'subtitles.voltaje.{nombre}'] = datos[idx]
        json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
        open(p, 'a').write('\n')
    print('sonidos:', len(LISTA))


if __name__ == '__main__':
    main(sys.argv[1:])

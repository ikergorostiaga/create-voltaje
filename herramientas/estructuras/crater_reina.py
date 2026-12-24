"""El cráter de la reina de los selenitas: una hondonada redonda forrada de resina, con costillas de quitina, huevos, pinchos y, en
medio, el capullo real. El suelo de la Luna queda a la altura 14.     python3 herramientas/estructuras/crater_reina.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from marte import Estructura, azar, mio  # noqa: E402

RESINA, BIOLUZ, QUITINA, HUEVO, PIEDRA, POLVO = (mio(n) for n in ('resina_alienigena', 'bioluz', 'bloque_quitina', 'huevo_alienigena', 'piedra_lunar', 'regolito_oscuro'))
N, SUELO, FONDO = 47, 14, 3
C = N // 2


def suave(a, b, x):
    x = max(0, min(1, (x - a) / (b - a)))
    return x * x * (3 - 2 * x)


def ruido(ang, s):
    return math.sin(ang * 3 + s) * 0.5 + math.sin(ang * 7 + s * 2.3) * 0.3 + math.sin(ang * 13 + s * 0.7) * 0.2


def crater():
    e = Estructura('crater_reina', N, 27, N)
    alto = {}
    for x in range(N):
        for z in range(N):
            ang, r = math.atan2(z - C, x - C), math.hypot(x - C, z - C)
            # la hondonada llana, la pared y el borde levantado, que no es un círculo perfecto
            f = r / (1 + 0.05 * ruido(ang, 1.7))
            if f > 22.6:
                continue
            h = FONDO + (SUELO + 2 - FONDO) * suave(10.5, 18.5, f) - 2.6 * suave(19.5, 22.6, f)
            h += 0.7 * (azar(x // 2, z // 2, 5) - 0.5) if f > 10 else 0
            h = int(round(h))
            alto[x, z] = h
            veta = math.sin(ang * 6 + r * 0.35) + 0.5 * math.sin(ang * 11 - r * 0.2)
            for y in range(max(0, min(h, SUELO) - (3 if r > 11 else 2)), h + 1):
                honda = y < h
                if r < 11.5 or f < 19 and veta > 0.35:
                    q = BIOLUZ if azar(x, y, z, 9) > (0.93 if r < 11 else 0.9) else RESINA
                else:
                    q = PIEDRA if honda or f > 14 and azar(x, z, 3) > 0.5 else POLVO
                e.pon(x, y, z, q)
            for y in range(h + 1, 27):
                if f < 21 or y > SUELO:
                    e.pon(x, y, z, 'air')
    # el altar, con tres escalones, y el capullo encima
    for x in range(C - 4, C + 5):
        for z in range(C - 4, C + 5):
            r = math.hypot(x - C, z - C)
            for y, t in ((FONDO + 1, 4.3), (FONDO + 2, 2.6)):
                if r <= t:
                    e.pon(x, y, z, BIOLUZ if abs(r - t) < 0.8 and (x + z) % 3 == 0 else QUITINA if y > FONDO + 1 else RESINA)
    e.pon(C, FONDO + 3, C, mio('capullo_real'))
    # ocho costillas que salen de la pared y se curvan sobre el centro
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        for i in range(70):
            t = i / 69
            r = 15.5 - 11.5 * t ** 1.6
            y = FONDO + 2 + 17.5 * math.sin(t * math.pi / 2) ** 0.9
            ancho = 1.15 * (1 - t) + 0.45
            px, pz = C + math.cos(a) * r, C + math.sin(a) * r
            for x in range(int(px - 2), int(px + 3)):
                for yy in range(int(y - 2), int(y + 3)):
                    for z in range(int(pz - 2), int(pz + 3)):
                        if 0 <= yy < 27 and math.dist((x, yy, z), (px, y, pz)) <= ancho:
                            e.pon(x, yy, z, BIOLUZ if i > 66 else QUITINA)
    # pinchos de resina por las cuestas, y huevos por todas partes
    for k in range(17):
        a, r = azar(k, 71) * 6.283, 12 + azar(k, 72) * 6
        x, z = int(round(C + math.cos(a) * r)), int(round(C + math.sin(a) * r))
        for i in range(2 + int(azar(k, 73) * 5)):
            y = alto[x, z] + 1 + i
            if e.es(x, y, z) == 'minecraft:air':
                e.pon(x, y, z, RESINA)
            if i == 0:
                for ax, az in ((1, 0), (0, 1), (-1, 0), (0, -1)):
                    if azar(k, ax + 5, az + 9) > 0.45 and e.es(x + ax, alto[x + ax, z + az] + 1, z + az) == 'minecraft:air':
                        e.pon(x + ax, alto[x + ax, z + az] + 1, z + az, RESINA)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - C, z - C)
            if (x, z) in alto and 5.5 < r < 16 and azar(x, z, 41) > 0.93:
                y = alto[x, z]
                if e.es(x, y, z) in (RESINA, BIOLUZ) and e.es(x, y + 1, z) == 'minecraft:air':
                    e.pon(x, y + 1, z, HUEVO)
    # lo que han ido guardando
    for k, giro in enumerate((0.35, 2.4, 4.5)):
        x, z = int(round(C + math.cos(giro) * 9.4)), int(round(C + math.sin(giro) * 9.4))
        e.barril(x, FONDO + 1, z, 'crater_reina')
        for ax, az in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if azar(k, ax + 2, az + 2) > 0.4:
                e.pon(x + ax, FONDO + 1, z + az, RESINA)
    e.guardar()
    return e


if __name__ == '__main__':
    crater()

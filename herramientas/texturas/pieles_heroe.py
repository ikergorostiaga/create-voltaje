"""Las dos caras de los villanos (solo se les ve la cabeza: el resto es el traje): el ladrón del antifaz y el Doctor Cortocircuito.   python3 pieles_heroe.py [ver X.png]"""
import math
import os
import sys

import pieles_cromo as pc
from arte_cromo import CIAN, NEGRO
from arte_ciudad import AMAR, MORA, ROJO
from pieles_cromo import BLANCA, PIEL, Piel, cara, liso, pelo, ropa, ver
from pieles_feria import PALIDA
from px import R, h2, ramp

pc.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'heroe', 'src', 'main', 'resources', 'assets', 'voltaje_heroe', 'textures', 'entity'))
os.makedirs(pc.OUT, exist_ok=True)
LANA = ramp('#0c0e12', '#161a20', '#222831', '#303844', '#414b59', '#566272', '#70808f')
ELECTRICO = ramp('#4a4e58', '#767c88', '#a0a8b4', '#c6ced8', '#e2e8ee', '#f6fafc', '#ffffff')


def ladron():
    """Gorro de lana calado, antifaz negro, barba de tres días y media sonrisa."""
    p = Piel(); cara(p, PIEL, (70, 60, 50), NEGRO, 1)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(NEGRO, 1.4 + h2(x, y, 3) * 0.8) if y in (3, 4) and x not in (1, 2, 5, 6) or y == 3 else None)
    for x, c in ((1, (250, 250, 250)), (2, (60, 50, 40)), (5, (60, 50, 40)), (6, (250, 250, 250))):
        p.punto('cabeza', 'frente', x, 4, c)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, *_: R(NEGRO, 1.6) if y in (3, 4) else None)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(PIEL, 2.2) if y >= 6 and h2(x, y, 9) < 0.55 else None)
    for x in (3, 4, 5):
        p.punto('cabeza', 'frente', x, 6, R(ROJO, 1.4))
    p.punto('cabeza', 'frente', 6, 5, R(ROJO, 1.6))
    lana = lambda x, y, lado, w, h: R(LANA, (4.6 if (x + y // 2) % 2 else 3.2) + (h2(x, y, 4) - 0.5) * 0.6) if lado == 'arriba' or y < 2 else R(ROJO, 3.4 if x % 2 else 2.6) if y == 2 else None
    p.pinta('cabeza', ('frente', 'derecha', 'izquierda', 'espalda', 'arriba'), lana, 1)
    ropa(p, PIEL, LANA, NEGRO, None, None)
    return p


def doctor():
    """El Doctor Cortocircuito: pelo blanco de punta por los calambrazos, gafas de soldar moradas, cejas enormes, perilla y una cicatriz."""
    p = Piel(); cara(p, PALIDA, (190, 90, 255), ELECTRICO, 4)
    for x in (1, 2, 5, 6):
        p.punto('cabeza', 'frente', x, 2, R(ELECTRICO, 4.6))
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(NEGRO, 2.4) if y == 3 or (y == 4 and x in (0, 3, 4, 7)) or y == 5 and x in (1, 2, 5, 6) else R(MORA, 5.4 if x in (1, 5) else 4) if y == 4 else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda', 'espalda'), lambda x, y, *_: R(NEGRO, 1.8 + (x % 2) * 0.6) if y == 4 else None, 1)
    for x, y in ((2, 6), (3, 6), (4, 6), (5, 6)):
        p.punto('cabeza', 'frente', x, y, R(ROJO, 1) if 2 < x < 5 else R(ELECTRICO, 2.6))
    for x, y in ((3, 7), (4, 7)):
        p.punto('cabeza', 'frente', x, y, R(ELECTRICO, 4))
    for x, y in ((6, 5), (6, 6), (7, 7)):
        p.punto('cabeza', 'frente', x, y, R(MORA, 4.4))
    def mechon(x, y, lado, w, h):
        if lado == 'arriba':
            return R(ELECTRICO, 3 + 2 * abs(math.sin(x * 1.9 + y * 1.3)))
        largo = (2 + (x * 5 % 3 == 0)) if lado == 'frente' else 4 + (x * 7 % 4)
        return R(ELECTRICO, 4.6 - y * 0.4 + (x % 2) * 0.9) if y < largo - (lado == 'frente') * 1 else None
    p.pinta('cabeza', ('frente', 'derecha', 'izquierda', 'espalda', 'arriba'), mechon)
    p.pinta('cabeza', ('derecha', 'izquierda', 'espalda', 'arriba'), lambda x, y, lado, w, h: mechon(x, y, lado, w, h) if (x + y * (lado == 'arriba')) % 2 == 0 and (lado == 'arriba' or y < 4) else None, 1)
    ropa(p, PALIDA, BLANCA, NEGRO, BLANCA, MORA)
    return p


def todo():
    for n, f in (('ladron', ladron), ('doctor', doctor)):
        f().guardar(n)


if __name__ == '__main__':
    todo()
    if len(sys.argv) > 2:
        ver(sys.argv[2], ['ladron', 'doctor'])

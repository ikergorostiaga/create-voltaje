"""La gente de las ciudades flotantes de Venus: cinco oficios con dos caras cada uno. Los uniformes son claros con ribetes dorados.
    python3 pieles_venus.py [ver X.png]
"""
import os
import sys

import pieles_cromo
from pieles_ciudad import (ALREDEDOR, AZUL, BLANCA, CANA, CASTANO, CUERO_VIEJO, GRIS, KAKI, NARA, NEGRO, OSCURA, PALIDA, PIEL, RUBIO, VERD, Piel, barba, cara, delantal, dibujo, faldon, gafas, gorra, liso, pelo, ropa)
from arte_cromo import CIAN, CROMO
from px import R, ramp

pieles_cromo.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'espacio', 'src', 'main', 'resources', 'assets', 'voltaje_espacio', 'textures', 'entity'))
DORADO = ramp('#4a2c06', '#74480b', '#a36b12', '#cf931f', '#efb938', '#fcd96a', '#fff1b4')
CREMA = ramp('#7c7060', '#998b76', '#b7a88f', '#d0c3aa', '#e4dac5', '#f3ecdc', '#fdfaf2')
LILA = ramp('#241238', '#381d55', '#502c76', '#6c3f9a', '#8a58ba', '#ab7cd6', '#d2b2ee')
SOL = ('..o..', '.ooo.', 'ooooo', '.ooo.', '..o..')


def uniforme(p, piel, tela, ribete=DORADO, pantalon=None, k=3.4):
    """El mono de la colonia: cuello, hombreras y puños con ribete, y el sol de la ciudad en el pecho."""
    ropa(p, piel, tela, pantalon or tela, None, None, True, CUERO_VIEJO)
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: R(ribete, 3 + x % 2) if y == 0 and not (lado == 'frente' and x in (3, 4)) or y == 9 else None)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(tela, 1) if x == 4 and 1 <= y < 9 else R(ribete, 4) if x == 5 and y in (2, 3) else None)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR + ('arriba',), lambda x, y, lado, w, h: R(ribete, 3 + (x + y) % 2) if lado == 'arriba' or y in (0, 8) else None)


def colono(oficio, n):
    p = Piel(); piel = (PIEL, OSCURA, PALIDA, PIEL, OSCURA)[oficio] if n == 0 else (OSCURA, PIEL, PIEL, PALIDA, PALIDA)[oficio]; ojos = ((60, 110, 70), (70, 50, 30), (70, 110, 160), (90, 70, 40), (50, 90, 110))[(oficio + n * 2) % 5]
    if oficio == 0:         # quien lleva el invernadero
        r = CASTANO if n == 0 else NEGRO; cara(p, piel, ojos, r); pelo(p, 'largo' if n == 0 else 'coleta', r, 3); uniforme(p, piel, CREMA, VERD, KAKI); delantal(p, VERD, 3, ('.x..', 'xxx.', '.xxx', '..x.'), {'x': R(VERD, 5)})
    elif oficio == 1:       # quien cuida las máquinas
        r = RUBIO if n else CASTANO; cara(p, piel, ojos, r); pelo(p, 'rapado' if n == 0 else 'coleta', r, 3); uniforme(p, piel, NARA, CROMO, AZUL); gorra(p, DORADO, 4)
        p.pinta('cuerpo', ('frente', 'espalda'), lambda x, y, *_: R(AZUL, 4) if x in (1, 6) and y < 9 else None, 1)
    elif oficio == 2:       # la bata y las gafas del laboratorio
        r = CANA if n == 0 else NEGRO; cara(p, piel, ojos, r); pelo(p, 'punta' if n == 0 else 'largo', r, 3); uniforme(p, piel, LILA, DORADO, GRIS); gafas(p, CIAN, 4)
        p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: None if lado == 'frente' and x in (3, 4) else liso(BLANCA, 4.6, 71)(x, y, lado, w, h), 1); faldon(p, BLANCA, 4.4, 6)
        for b in ('brazo_d', 'brazo_i'):
            p.pinta(b, ALREDEDOR + ('arriba',), lambda x, y, lado, w, h: liso(BLANCA, 4.4, 72)(x, y, lado, w, h) if y < 9 else None, 1)
    elif oficio == 3:       # quien pilota: cazadora de cuero, bufanda y gafas en la frente
        r = NEGRO if n == 0 else RUBIO; cara(p, piel, ojos, r); pelo(p, 'punta', r, 3); uniforme(p, piel, CREMA, DORADO, AZUL)
        p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: None if lado == 'frente' and x in (3, 4) or y > 8 else R(CREMA, 5) if y == 8 else liso(CUERO_VIEJO, 3.2, 73)(x, y, lado, w, h), 1)
        p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: R(DORADO, 4 - y) if y < 2 or lado == 'frente' and x in (5, 6) and y < 7 else None, 1)
        for b in ('brazo_d', 'brazo_i'):
            p.pinta(b, ALREDEDOR + ('arriba',), lambda x, y, lado, w, h: R(CREMA, 5) if y == 8 and lado != 'arriba' else liso(CUERO_VIEJO, 3.4, 74)(x, y, lado, w, h) if y < 8 else None, 1)
        p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(CIAN, 4 + x % 2) if y == 1 and lado == 'frente' and x in (1, 2, 5, 6) else R(CUERO_VIEJO, 1 + y) if y in (1, 2) else None, 1)
    else:                   # quien lleva la tienda: túnica dorada y barba o moño
        r = CANA if n else CASTANO; cara(p, piel, ojos, r); pelo(p, 'coleta' if n == 0 else 'rapado', r, 3); uniforme(p, piel, LILA, DORADO, LILA); faldon(p, DORADO, 3, 7, None, False)
        if n:
            barba(p, r, 4, True)
        p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: R(DORADO, 3 + (x + y) % 2) if lado in ('derecha', 'izquierda') or x in (0, 1, 6, 7) or y == 10 else None, 1)
    if oficio != 0:
        p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(DORADO, 5) if 1 <= x <= 5 and 3 <= y <= 7 and SOL[y - 3][x - 1] == 'o' else None, 1 if oficio in (2, 3) else 0)
    p.guardar(f'colono_{oficio}_{n}')
    return p


if __name__ == '__main__':
    for o in range(5):
        for k in range(2):
            colono(o, k)
    if len(sys.argv) > 2:
        pieles_cromo.ver(sys.argv[2], [f'colono_{o}_{k}' for o in range(5) for k in range(2)])

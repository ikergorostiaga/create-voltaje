"""Los visitantes del parque: diez personas vestidas de día de feria.   python3 pieles_feria.py [ver X.png]"""
import os
import sys

import pieles_cromo as pc
from arte_cromo import CIAN, NEGRO, ROSA
from arte_ciudad import AMAR, NARA, ROJO, VERD, MORA
from pieles_ciudad import AZUL, CANA, CASTANO, CIELO, GRIS, KAKI, RUBIO, barba, faldon, gafas, gorra
from pieles_cromo import ALREDEDOR, BLANCA, CUERO_VIEJO, OSCURA, PIEL, TELA, VAQUERO, Piel, cara, dibujo, liso, pelo, ropa, ver
from px import R, h2, ramp

pc.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'feria', 'src', 'main', 'resources', 'assets', 'voltaje_feria', 'textures', 'entity'))
BRAZOS, PIERNAS = ('brazo_d', 'brazo_i'), ('pierna_d', 'pierna_i')
PALIDA = ramp('#8a5a48', '#ab7862', '#c9967e', '#e0b196', '#efc8ae', '#f8dac4', '#fdeadb')      # rosada, no gris como la de la ciudad
CORAL = ramp('#4a1410', '#74241c', '#a23a2c', '#d05642', '#ee7a62', '#fba08a', '#ffc8ba')


def camiseta(p, f, manga=4):
    """Una camiseta con dibujo propio: f(x, y, lado) da el color."""
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: f(x, y, lado) if y < 11 else None)
    for b in BRAZOS:
        p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: f(x, y, lado) if y < manga else None); p.pinta(b, 'arriba', lambda x, y, *_: f(x, 0, 'frente'))


def corto(p, piel, hasta=6):
    """Pantalón corto: por debajo se ve la pierna, el calcetín y la zapatilla."""
    for b in PIERNAS:
        p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: None if y < hasta else liso(piel, 4.2, 21)(x, y, lado, w, h) if y < 9 else R(BLANCA, 5) if y == 9 else R(ROJO, 4) if y == 10 else R(BLANCA, 6))


def sonrisa(p, r=ROJO):
    p.punto('cabeza', 'frente', 2, 5, R(r, 3)); p.punto('cabeza', 'frente', 5, 5, R(r, 3))
    for x in (3, 4):
        p.punto('cabeza', 'frente', x, 6, (250, 246, 240))


def visitante(n):
    p = Piel(); ruido = lambda x, y, s: (h2(x, y, s) - 0.5)
    if n == 0:      # camiseta de rayas
        cara(p, PIEL, (70, 100, 60), CASTANO); pelo(p, 'punta', CASTANO, 2); ropa(p, PIEL, BLANCA, VAQUERO, None, None, botas=ROJO); camiseta(p, lambda x, y, l: R(ROJO, 4) if y % 4 < 2 else R(BLANCA, 5)); sonrisa(p)
    elif n == 1:    # vestido amarillo con lunares
        cara(p, OSCURA, (60, 40, 20), NEGRO); pelo(p, 'largo', NEGRO, 3); ropa(p, OSCURA, AMAR, AMAR, None, None); camiseta(p, lambda x, y, l: R(BLANCA, 6) if (x + 2 * (y // 3 % 2)) % 4 == 1 and y % 3 == 1 else R(AMAR, 4.4 + ruido(x, y, 3)), 3); corto(p, OSCURA, 5)
        for b in PIERNAS:
            p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: (R(BLANCA, 6) if x % 3 == 1 and y % 3 == 1 else R(AMAR, 4 + ruido(x, y, 4))) if y < 6 else None, 1)
        sonrisa(p, CORAL)
    elif n == 2:    # camisa hawaiana
        cara(p, PALIDA, (60, 130, 190), RUBIO); pelo(p, 'rapado', RUBIO); barba(p, RUBIO, 3); ropa(p, PALIDA, CIELO, KAKI, None, None)
        flor = lambda x, y, l: R(AMAR, 6) if (x % 4, y % 5) == (1, 2) else R(CORAL, 4) if (x % 4, y % 5) in ((0, 2), (2, 2), (1, 1), (1, 3)) else R(VERD, 3) if (x % 4, y % 5) == (3, 4) else R(CIELO, 4); camiseta(p, flor, 5); corto(p, PALIDA, 7); gafas(p, NEGRO, 1)
    elif n == 3:    # sudadera morada con un rayo
        cara(p, PIEL, (90, 60, 30), NEGRO); pelo(p, 'punta', NEGRO, 4); ropa(p, PIEL, MORA, TELA, None, None, botas=BLANCA); camiseta(p, lambda x, y, l: R(MORA, 4 + ruido(x, y, 5) * 1.4 - (y > 9)), 11); dibujo(p, 'cuerpo', 'frente', ('..xx', '.xx.', 'xxxx', '.xx.', 'xx..'), {'x': R(AMAR, 5)}, 2, 3); p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(MORA, 2 + (y < 3)) if y < 4 and 1 <= x <= 6 else None, 1)
    elif n == 4:    # la abuela
        cara(p, PALIDA, (80, 110, 150), CANA, 2); pelo(p, 'coleta', CANA, 4); ropa(p, PALIDA, CORAL, CORAL, CIELO, None); faldon(p, CORAL, 3, 8, None, False); gafas(p, BLANCA, 4, RUBIO); sonrisa(p, CORAL)
    elif n == 5:    # con la gorra del parque
        cara(p, OSCURA, (50, 30, 20), NEGRO); pelo(p, 'rapado', NEGRO); ropa(p, OSCURA, BLANCA, AZUL, None, None, botas=BLANCA); camiseta(p, lambda x, y, l: R(BLANCA, 5 + ruido(x, y, 6)) if y > 3 else R(CIAN, 4), 5); dibujo(p, 'cuerpo', 'frente', ('.xx.', 'xyyx', 'xyyx', '.xx.'), {'x': R(ROSA, 4), 'y': R(AMAR, 5)}, 2, 5); gorra(p, ROSA, 4); corto(p, OSCURA); sonrisa(p)
    elif n == 6:    # peto vaquero
        cara(p, PIEL, (70, 140, 90), NARA, 2); pelo(p, 'coleta', NARA, 3); ropa(p, PIEL, AMAR, VAQUERO, None, None, botas=ROJO); camiseta(p, lambda x, y, l: R(AMAR, 5) if y % 3 else R(BLANCA, 6), 4); p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: R(VAQUERO, 5 + ruido(x, y, 8)) if y >= 5 or lado in ('frente', 'espalda') and x in (1, 6) else None, 1); p.punto('cuerpo', 'frente', 1, 5, R(AMAR, 6), 1); p.punto('cuerpo', 'frente', 6, 5, R(AMAR, 6), 1); sonrisa(p)
        for x in (1, 2, 5, 6):
            p.punto('cabeza', 'frente', x, 5, R(CORAL, 4)) if x in (1, 6) else None
    elif n == 7:    # el padre con mochila
        cara(p, PIEL, (90, 60, 30), CASTANO); barba(p, CASTANO, 3, True); pelo(p, 'punta', CASTANO, 2); ropa(p, PIEL, VERD, KAKI, None, None, botas=CUERO_VIEJO); camiseta(p, lambda x, y, l: R(VERD, 3 + ((x // 2 + y // 2) % 2)), 5); p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(NARA, 3 + (y == 2) + (y == 6)) if 1 <= x <= 6 and 2 <= y <= 9 else None, 1); p.pinta('cuerpo', 'frente', lambda x, y, *_: R(NARA, 2) if x in (1, 6) and y < 8 else None, 1)
    elif n == 8:    # pelo rosa y falda
        cara(p, PALIDA, (190, 70, 200), ROSA, 2); pelo(p, 'largo', ROSA, 4); ropa(p, PALIDA, TELA, TELA, None, None); camiseta(p, lambda x, y, l: R(TELA, 5) if (x, y) not in ((3, 4), (4, 4), (2, 5), (5, 5), (3, 6), (4, 6)) else R(CIAN, 5), 4); faldon(p, ROSA, 3, 4, None, False)
        for b in PIERNAS:
            p.pinta(b, ALREDEDOR, lambda x, y, *_: R(BLANCA, 5) if y % 2 and y > 4 and y < 10 else None)
    else:           # el turista, con sombrero de paja
        cara(p, PALIDA, (70, 120, 170), CANA, 2); ropa(p, PALIDA, BLANCA, GRIS, None, None, botas=CUERO_VIEJO); camiseta(p, lambda x, y, l: R(CIELO, 5) if x % 3 == 0 else R(BLANCA, 5), 5); corto(p, PALIDA, 7); sonrisa(p); pelo(p, 'rapado', CANA)
        p.pinta('cabeza', 'arriba', lambda x, y, *_: R(RUBIO, 5 + (x + y) % 2), 1); p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(ROJO, 4) if y == 1 else R(RUBIO, 5 + (x + y) % 2) if y in (0, 2) else None, 1); p.pinta('cuerpo', 'frente', lambda x, y, *_: R(NEGRO, 3) if 2 <= x <= 5 and 5 <= y <= 7 and (x, y) != (3, 6) else R(CIAN, 6) if (x, y) == (3, 6) else R(NEGRO, 2) if y < 5 and x in (1 + y // 3, 6 - y // 3) else None, 1)
    p.guardar(f'visitante_{n}')


def build():
    for n in range(10):
        visitante(n)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2], [f'visitante_{n}' for n in range(10)])
    print('hecho')

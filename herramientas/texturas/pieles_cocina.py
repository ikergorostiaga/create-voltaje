"""Los clientes del restaurante: doce personas y el crítico gastronómico, de traje.   python3 pieles_cocina.py [ver X.png]"""
import os
import sys

import pieles_cromo as pc
from arte_cromo import CIAN, NEGRO, ROSA
from arte_ciudad import AMAR, MORA, NARA, ROJO, VERD
from pieles_ciudad import AZUL, CANA, CASTANO, CIELO, GRIS, KAKI, RUBIO, barba, corbata, delantal, faldon, gafas, gorra
from pieles_cromo import ALREDEDOR, BLANCA, CUERO_VIEJO, OSCURA, PIEL, TELA, VAQUERO, Piel, cara, dibujo, liso, pelo, ropa, ver
from pieles_feria import BRAZOS, CORAL, PALIDA, PIERNAS, camiseta, corto, sonrisa
from px import R, h2, ramp

pc.OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'cocina', 'src', 'main', 'resources', 'assets', 'voltaje_cocina', 'textures', 'entity'))
os.makedirs(pc.OUT, exist_ok=True)
VINO = ramp('#22060e', '#3a0c1a', '#581428', '#7a1e38', '#a0304c', '#c44c68', '#e07c92')
ESMERALDA = ramp('#04201a', '#083a2e', '#0e5a46', '#148062', '#24a880', '#54cca4', '#9ceccc')
MARINO = ramp('#080c1c', '#101830', '#1a2648', '#263664', '#364a84', '#5068a8', '#7c94cc')


def solapas(p, r, k=2):
    """La chaqueta abierta: solapas en uve y los botones."""
    for y in range(6):
        for x in (3 - (5 - y) // 3 - 1, 4 + (5 - y) // 3 + 1):
            p.punto('cuerpo', 'frente', x, y, R(r, k), 1)
    for y in (7, 9):
        p.punto('cuerpo', 'frente', 3, y, R(AMAR, 4), 1)


def cliente(n):
    p = Piel(); ruido = lambda x, y, s: (h2(x, y, s) - 0.5)
    if n == 0:      # camisa de leñador
        cara(p, PIEL, (80, 60, 40), CASTANO, 2); pelo(p, 'punta', CASTANO, 3); barba(p, CASTANO, 3, True); ropa(p, PIEL, ROJO, VAQUERO, None, None, botas=CUERO_VIEJO)
        camiseta(p, lambda x, y, l: R(ROJO, 4 if x % 4 < 2 else 2) if y % 4 < 2 else R(NEGRO, 3) if x % 4 >= 2 else R(ROJO, 2), 10); sonrisa(p)
    elif n == 1:    # vestido verde de noche
        cara(p, PALIDA, (60, 130, 90), ROJO); pelo(p, 'largo', NARA, 2); ropa(p, PALIDA, ESMERALDA, ESMERALDA, None, None, botas=NEGRO); camiseta(p, lambda x, y, l: R(ESMERALDA, 4 + ruido(x, y, 2)) if y > 1 or 2 > x or x > 5 or l != 'frente' else liso(PALIDA, 4.2, 21)(x, y, l, 8, 12), 2); faldon(p, ESMERALDA, 3, 7, None, False); sonrisa(p, ROJO)
        for x in range(2, 6):
            p.punto('cuerpo', 'frente', x, 2, R(AMAR, 6))
    elif n == 2:    # oficinista con corbata
        cara(p, OSCURA, (50, 30, 20), NEGRO); pelo(p, 'rapado', NEGRO); ropa(p, OSCURA, BLANCA, MARINO, None, None, botas=NEGRO); camiseta(p, lambda x, y, l: R(BLANCA, 5 + ruido(x, y, 3) * 0.6), 11); corbata(p, ROJO, 4); gafas(p, NEGRO, 1); sonrisa(p)
    elif n == 3:    # la abuela del collar
        cara(p, PALIDA, (90, 110, 140), CANA, 2); pelo(p, 'coleta', CANA, 5); ropa(p, PALIDA, MORA, MORA, None, None); camiseta(p, lambda x, y, l: R(MORA, 3 + (x + y) % 2 * 0.7), 9); faldon(p, MORA, 2, 9, None, False); sonrisa(p, CORAL); gafas(p, BLANCA, 5, AMAR)
        for x, y in ((1, 0), (2, 1), (3, 2), (4, 2), (5, 1), (6, 0)):
            p.punto('cuerpo', 'frente', x, y, (250, 250, 255), 1)
    elif n == 4:    # albañil con chaleco
        cara(p, PIEL, (70, 90, 60), NEGRO, 2); barba(p, NEGRO, 2); pelo(p, 'rapado', NEGRO); ropa(p, PIEL, BLANCA, KAKI, None, None, botas=CUERO_VIEJO); camiseta(p, lambda x, y, l: R(AMAR, 6) if y in (4, 5, 8) else R(NARA, 4 + ruido(x, y, 4)), 0); gorra(p, AMAR, 5)
    elif n == 5:    # estudiante con sudadera
        cara(p, OSCURA, (70, 40, 20), NEGRO); pelo(p, 'largo', MORA, 4); ropa(p, OSCURA, CIELO, VAQUERO, None, None, botas=BLANCA); camiseta(p, lambda x, y, l: R(CIELO, 4 + ruido(x, y, 5)) if y < 9 else R(CIELO, 2), 11); dibujo(p, 'cuerpo', 'frente', ('x..x', '.xx.', '.xx.', 'x..x'), {'x': R(BLANCA, 6)}, 2, 3); sonrisa(p)
    elif n == 6:    # señor de traje gris
        cara(p, PALIDA, (80, 110, 150), CANA); pelo(p, 'rapado', CANA); barba(p, CANA, 4); ropa(p, PALIDA, BLANCA, GRIS, GRIS, None, botas=NEGRO); solapas(p, GRIS, 1); corbata(p, AZUL, 3)
    elif n == 7:    # turista de rayas marineras
        cara(p, PIEL, (60, 120, 160), RUBIO); pelo(p, 'coleta', RUBIO, 4); ropa(p, PIEL, BLANCA, ROJO, None, None, botas=BLANCA); camiseta(p, lambda x, y, l: R(MARINO, 3) if y % 3 == 1 else R(BLANCA, 6), 8); corto(p, PIEL, 6); sonrisa(p, ROJO)
    elif n == 8:    # el cocinero de la competencia, de paisano: delantal vaquero
        cara(p, PIEL, (90, 60, 30), NARA, 2); barba(p, NARA, 3, True); pelo(p, 'punta', NARA, 3); ropa(p, PIEL, TELA, VAQUERO, None, None, botas=NEGRO); camiseta(p, lambda x, y, l: R(TELA, 4 + ruido(x, y, 6)), 4); delantal(p, VAQUERO, 4)
    elif n == 9:    # vestido rojo de lunares
        cara(p, OSCURA, (80, 50, 20), NEGRO); pelo(p, 'coleta', NEGRO, 3); ropa(p, OSCURA, ROJO, ROJO, None, None, botas=ROJO); lun = lambda x, y, l: R(BLANCA, 6) if (x + 2 * (y // 3 % 2)) % 4 == 1 and y % 3 == 1 else R(ROJO, 4 + ruido(x, y, 7)); camiseta(p, lun, 3); faldon(p, ROJO, 4, 8, None, False); sonrisa(p, CORAL)
    elif n == 10:   # abrigo mostaza y bufanda
        cara(p, PALIDA, (110, 80, 50), CASTANO); pelo(p, 'punta', CASTANO, 4); ropa(p, PALIDA, AMAR, GRIS, None, None, botas=CUERO_VIEJO); camiseta(p, lambda x, y, l: R(CASTANO, 2) if x in (3, 4) and l == 'frente' and y > 2 else R(AMAR, 3 + ruido(x, y, 8)), 12); p.pinta('cuerpo', ALREDEDOR, lambda x, y, *_: R(CORAL, 3 + (x + y) % 2) if y < 2 else None, 1); gafas(p, NEGRO, 1); sonrisa(p)
    elif n == 11:   # rockero
        cara(p, PIEL, (60, 60, 70), NEGRO, 2); pelo(p, 'largo', NEGRO, 2); ropa(p, PIEL, NEGRO, NEGRO, NEGRO, None, botas=NEGRO); dibujo(p, 'cuerpo', 'frente', ('..xx', '.xx.', 'xxxx', '.xx.', 'xx..'), {'x': R(AMAR, 6)}, 2, 3); barba(p, NEGRO, 2)
    else:           # el crítico: esmoquin, pajarita, bigote fino y el pelo engominado
        cara(p, PALIDA, (40, 40, 60), NEGRO, 1); pelo(p, 'rapado', NEGRO); ropa(p, PALIDA, BLANCA, NEGRO, NEGRO, None, botas=NEGRO); solapas(p, VINO, 3)
        for x, y in ((2, 0), (5, 0), (2, 1), (5, 1), (3, 1), (4, 1)):
            p.punto('cuerpo', 'frente', x, y, R(VINO, 4), 1)
        for x in (1, 2, 5, 6):
            p.punto('cabeza', 'frente', x, 5 if x in (2, 5) else 6, R(NEGRO, 1), 1)
        for x, y in ((4, 3), (7, 3), (5, 2), (6, 2), (4, 4), (7, 4), (5, 5), (6, 5)):       # el monóculo
            p.punto('cabeza', 'frente', x, y, R(AMAR, 5), 1) if (x, y) not in ((5, 5), (6, 5)) else None
        p.punto('cuerpo', 'frente', 6, 3, R(VINO, 6), 1); p.punto('cuerpo', 'frente', 6, 2, R(VINO, 5), 1)
        p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(NEGRO, 4 if x == 5 else 2) if y < 1 or (y < 3 and lado != 'frente') else None)
    p.guardar(f'cliente_{n}')


def build():
    for n in range(13):
        cliente(n)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2], [f'cliente_{n}' for n in range(13)])
    print('hecho')

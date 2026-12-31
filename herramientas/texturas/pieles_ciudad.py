"""La gente de la Ciudad de Neón: doce vecinos, los de las tiendas, los contactos de las bandas y la policía.
    python3 pieles_ciudad.py [ver X.png]
"""
import sys

from arte_cromo import CIAN, CROMO, NEGRO, ROSA
from arte_ciudad import AMAR, NARA, ROJO as RUBI, VERD, MORA
from pieles_cromo import (ALREDEDOR, BLANCA, CALAVERA, CUERO_VIEJO, OSCURA, OXIDO, PALIDA, PIEL, RAYO, TELA, VAQUERO, Piel, cara, dibujo, liso, mascara, pelo, ropa, ver, visor)
from px import R, h2, ramp

RUBIO = ramp('#4a3210', '#6e4c18', '#966a24', '#bd8a34', '#dcab4e', '#f0cb78', '#fbe6ac')
CASTANO = ramp('#1c100a', '#2c1a10', '#402618', '#563422', '#6e452e', '#875a3e', '#a07252')
CANA = ramp('#4c5058', '#686c76', '#868b95', '#a4a9b2', '#c2c6cd', '#dcdfe4', '#f2f4f6')
AZUL = ramp('#070c1a', '#0c1428', '#121e3a', '#192a50', '#223868', '#2d4a84', '#3b60a4', '#5480c8')
GRIS = ramp('#14161a', '#1e2126', '#2a2e35', '#383d46', '#484e59', '#5a616e', '#6f7785')
BURDEOS = ramp('#1a060c', '#2a0a14', '#40101e', '#5a182a', '#761f36', '#942a46', '#b43c5a')
KAKI = ramp('#1c1a10', '#2a2718', '#3b3722', '#4e492e', '#645e3c', '#7c754e', '#968f66')
CIELO = ramp('#0a2a3a', '#10425a', '#18607e', '#2482a4', '#38a4c4', '#66c6de', '#a4e4f0')
TODO = ALREDEDOR + ('arriba',)


def gorra(p, r, k=3, luz=None):
    """Gorra: tapa la cabeza por arriba y la visera sale por delante."""
    p.pinta('cabeza', 'arriba', liso(r, k + 0.6, 51), 1)
    p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(r, k - y * 0.6 + (h2(x, y, 52) - 0.5)) if y < 2 else R(r, 1) if y == 2 and lado == 'frente' else None, 1)
    if luz:
        for x in (3, 4):
            p.punto('cabeza', 'frente', x, 1, R(luz, 5), 1)


def faldon(p, r, k=3, hasta=6, luz=None, abierto=True):
    """Lo que un abrigo o una falda baja por las piernas."""
    for b in ('pierna_d', 'pierna_i'):
        dentro = 3 if b == 'pierna_d' else 0
        p.pinta(b, ALREDEDOR, lambda x, y, lado, w, h: None if abierto and lado == 'frente' and x == dentro or y > hasta else R(luz, 4) if luz and y == hasta else liso(r, k, 53)(x, y, lado, w, h), 1)


def delantal(p, r, k=4, dib=None, col=None):
    p.pinta('cuerpo', 'frente', lambda x, y, *_: liso(r, k, 54)(x, y, 'frente', 8, 12) if y >= 3 and 1 <= x <= 6 or y < 3 and x in (1, 6) else None, 1)
    p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(r, k - 1) if y == 7 or y < 7 and x in (1 + y // 3, 6 - y // 3) else None, 1)
    faldon(p, r, k, 3, None, False)
    if dib:
        dibujo(p, 'cuerpo', 'frente', dib, col, 2, 5, 1)


def corbata(p, r, k=3):
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(r, k + (x == 3)) if x in (3, 4) and y <= 1 or x == 3 and 2 <= y <= 8 else None)


def gafas(p, r, k=4, montura=NEGRO):
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(r, k + (x in (1, 5))) if y == 4 and x in (1, 2, 5, 6) else R(montura, 2) if y == 4 or y == 3 and x in (1, 2, 5, 6) else None, 1)
    p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: R(montura, 2) if y == 4 and (x > 3 if lado == 'derecha' else x < 4) else None, 1)


def barba(p, r, k=3, larga=False):
    p.pinta('cabeza', ('frente', 'derecha', 'izquierda'), lambda x, y, lado, w, h: R(r, k + (x + y) % 2) if y >= (5 if lado != 'frente' or x in (0, 7) else 6) and not (lado == 'frente' and y == 6 and x in (3, 4)) and (lado != 'derecha' or x > 4) and (lado != 'izquierda' or x < 3) else None)
    if larga:
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(r, k + 1) if y == 7 and 1 <= x <= 6 else None, 1)


def brazo_cromo(p, b, luz):
    p.pinta(b, TODO + ('abajo',), lambda x, y, lado, w, h: R(luz, 5) if y in (4, 8) and lado not in ('arriba', 'abajo') else R(NEGRO, 2) if y in (3, 5, 7, 9) and lado not in ('arriba', 'abajo') and x % 3 else R(CROMO, (4, 7, 5, 3)[x % 4] - (y > 8)))


def puerto(p, luz, lado='izquierda'):
    """La marca de los de aquí: un conector en la sien, con su línea de luz."""
    for x, y in ((2, 3), (3, 3), (2, 4)):
        p.punto('cabeza', lado, x, y, R(CROMO, 6 - (y == 4)))
    p.punto('cabeza', lado, 3, 4, R(luz, 5))


def vecino(n):
    p = Piel()
    if n == 0:      # el de la oficina
        cara(p, PIEL, (70, 100, 60), CASTANO); pelo(p, 'punta', CASTANO, 2); ropa(p, PIEL, BLANCA, AZUL, AZUL); corbata(p, RUBI, 2); puerto(p, CIAN)
    elif n == 1:    # la ejecutiva
        cara(p, OSCURA, (60, 40, 20), NEGRO); pelo(p, 'largo', NEGRO, 3); ropa(p, OSCURA, BLANCA, GRIS, GRIS); gafas(p, CIAN, 3); faldon(p, GRIS, 3, 5, None, False); puerto(p, ROSA)
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(RUBI, 2) if y == 6 and x in (3, 4) else None)
    elif n == 2:    # la de la cresta
        cara(p, PALIDA, (255, 60, 190), ROSA, 2); pelo(p, 'cresta', ROSA, 3); ropa(p, PALIDA, TELA, TELA, NEGRO, ROSA); brazo_cromo(p, 'brazo_i', ROSA)
        dibujo(p, 'cuerpo', 'frente', ('.xx.', 'xxxx', '.xx.'), {'x': R(BLANCA, 4)}, 2, 3)
    elif n == 3:    # el del chubasquero transparente
        cara(p, PIEL, (40, 80, 120), CASTANO); pelo(p, 'rapado', CASTANO); ropa(p, PIEL, VAQUERO, VAQUERO, AMAR, None); faldon(p, AMAR, 2.6, 5)
        p.pinta('cabeza', ('arriba', 'espalda', 'derecha', 'izquierda'), lambda x, y, lado, w, h: R(AMAR, 2 + (x + y) % 2) if lado in ('arriba', 'espalda') or (x < 6 if lado == 'derecha' else x > 1) else None, 1)
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(AMAR, 3) if y == 0 or x in (0, 7) else None, 1)
    elif n == 4:    # el obrero
        cara(p, OSCURA, (50, 30, 20), NEGRO); barba(p, NEGRO, 3); ropa(p, OSCURA, GRIS, KAKI, NARA, AMAR, mangas=False, botas=CUERO_VIEJO); gorra(p, AMAR, 4)
        p.pinta('cuerpo', ('espalda', 'derecha', 'izquierda'), lambda x, y, *_: R(BLANCA, 5) if y in (4, 5) else None, 1)
    elif n == 5:    # la estudiante, con sus cascos
        cara(p, PALIDA, (90, 60, 160), CASTANO); pelo(p, 'coleta', CASTANO, 3); ropa(p, PALIDA, MORA, VAQUERO, MORA, None)
        dibujo(p, 'cuerpo', 'espalda', RAYO, {'x': R(AMAR, 5)}, 1, 2, 1)
        p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: R(CIAN, 4 + (x + y) % 2) if 3 <= x <= 5 and 3 <= y <= 5 and lado == 'derecha' or lado == 'izquierda' and 2 <= x <= 4 and 3 <= y <= 5 else R(NEGRO, 5) if x == 4 - (lado == 'izquierda') and y < 3 else None, 1)
        p.pinta('cabeza', 'arriba', lambda x, y, *_: R(NEGRO, 5) if y == 4 else None, 1)
    elif n == 6:    # la abuela
        cara(p, PALIDA, (80, 110, 150), CANA, 2); pelo(p, 'punta', CANA, 3); ropa(p, PALIDA, BURDEOS, GRIS, BURDEOS, None); faldon(p, BURDEOS, 3, 8, None, False); gafas(p, BLANCA, 4, RUBIO)
        p.pinta('cuerpo', 'frente', lambda x, y, *_: R(RUBIO, 5) if y == 1 and 2 <= x <= 5 else None)
    elif n == 7:    # el jugador de los recreativos
        cara(p, PIEL, (60, 200, 120), RUBIO); pelo(p, 'punta', VERD, 1); ropa(p, PIEL, TELA, TELA, GRIS, VERD); visor(p, VERD, 3)
        dibujo(p, 'cuerpo', 'espalda', ('.xxxx.', 'x.xx.x', 'xxxxxx', 'x.x.x.'), {'x': R(VERD, 4)}, 1, 3, 1)
    elif n == 8:    # el monje de la máquina
        cara(p, PALIDA, (255, 90, 60), NEGRO); pelo(p, 'calvo', NEGRO); ropa(p, PALIDA, NARA, NARA, None, None); faldon(p, NARA, 2, 9, None, False)
        p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: R(BURDEOS, 3 + (x + y) % 2) if lado in ('frente', 'espalda') and 0 <= (x if lado == 'frente' else 7 - x) - y * 0.6 + 1.5 < 3 else None, 1)
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(RUBI, 5) if (x, y) in ((3, 1), (4, 1)) else None)
    elif n == 9:    # la de la fiesta: chaqueta plateada
        cara(p, OSCURA, (255, 200, 60), RUBIO, 3); pelo(p, 'largo', RUBIO, 4); ropa(p, OSCURA, ROSA, NEGRO, CROMO, CIAN)
        p.pinta('cabeza', 'frente', lambda x, y, *_: R(ROSA, 3) if y == 6 and x in (3, 4) else R(CIAN, 5) if (x, y) in ((1, 5), (6, 5)) else None)
    elif n == 10:   # el repartidor
        cara(p, PIEL, (90, 60, 30), CASTANO); pelo(p, 'rapado', CASTANO); ropa(p, PIEL, BLANCA, VAQUERO, CIELO, None); gorra(p, CIELO, 3, AMAR); barba(p, CASTANO, 3)
        p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(NARA, 3 + (y == 2)) if 1 <= x <= 6 and 2 <= y <= 9 else None, 1); dibujo(p, 'cuerpo', 'espalda', ('.xx.', 'x..x', '.xx.'), {'x': R(BLANCA, 5)}, 2, 4, 1)
    else:           # el de la gabardina y la mascarilla
        cara(p, PALIDA, (120, 140, 160), NEGRO); pelo(p, 'punta', NEGRO, 4); ropa(p, PALIDA, TELA, TELA, KAKI, None); faldon(p, KAKI, 3, 8); mascara(p, NEGRO, CIAN); puerto(p, AMAR)
    p.guardar(f'ciudadano_{n}')


def fideero():
    p = Piel(); cara(p, PIEL, (60, 40, 30), NEGRO); barba(p, NEGRO, 3, True); pelo(p, 'rapado', NEGRO); ropa(p, PIEL, BLANCA, TELA, None, None); delantal(p, RUBI, 2, ('.xx.', 'x..x', 'x..x', '.xx.', 'x..x'), {'x': R(AMAR, 5)})
    p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(RUBI, 5) if lado == 'frente' and x in (3, 4) and y == 1 else R(BLANCA, 5) if y in (1, 2) else None, 1)
    p.guardar('fideero')


def armero():
    p = Piel(); cara(p, OSCURA, (255, 60, 60), NEGRO); barba(p, NEGRO, 4, True); pelo(p, 'calvo', NEGRO); ropa(p, OSCURA, KAKI, TELA, CUERO_VIEJO, None, mangas=False, botas=CUERO_VIEJO); brazo_cromo(p, 'brazo_d', RUBI)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(RUBI, 6) if (x, y) == (6, 4) else R(NEGRO, 2) if 5 <= x <= 7 and 3 <= y <= 5 else R(NEGRO, 1) if y == 3 - (x < 3) and x < 5 else None, 1)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(AMAR, 3 + y % 2) if x - 1 == (y * 5) // 9 or x == (y * 5) // 9 and y % 2 else None, 1)      # la canana
    p.guardar('armero')


def tecnico():
    p = Piel(); cara(p, PALIDA, (56, 232, 255), CASTANO); pelo(p, 'coleta', CIAN, 1); ropa(p, PALIDA, TELA, NARA, None, None, botas=NEGRO)
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, lado, w, h: liso(NARA, 2.6, 55)(x, y, lado, w, h) if y >= 4 or lado in ('frente', 'espalda') and x in (1, 6) else None, 1)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(CROMO, 7) if (x, y) in ((1, 4), (6, 4)) else R(NARA, 1) if y == 6 and 2 <= x <= 5 else R(CIAN, 4) if (x, y) == (3, 5) else None, 1)
    p.pinta('cabeza', ALREDEDOR, lambda x, y, lado, w, h: R(CIAN, 5 - (y == 2)) if lado == 'frente' and y in (1, 2) and x in (1, 2, 5, 6) else R(CUERO_VIEJO, 3) if y == 2 or lado == 'frente' and y == 1 else None, 1)       # las gafas, en la frente
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR + ('abajo',), lambda x, y, lado, w, h: R(NEGRO, 4 + (x + y) % 2) if lado == 'abajo' or y >= 8 else None)
    p.guardar('tecnico')


def tendera():
    p = Piel(); cara(p, PIEL, (90, 60, 40), NEGRO); pelo(p, 'largo', NEGRO, 3); ropa(p, PIEL, BLANCA, VAQUERO, None, None); delantal(p, VERD, 2, ('x..x', '.xx.', '.xx.', 'x..x'), {'x': R(BLANCA, 5)}); gorra(p, VERD, 2)
    p.guardar('tendera')


def vendedor():
    p = Piel(); cara(p, PIEL, (60, 90, 130), CASTANO); pelo(p, 'punta', CASTANO, 1); ropa(p, PIEL, BLANCA, BLANCA, BLANCA, None); corbata(p, ROSA, 3); gafas(p, NEGRO, 1)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(BLANCA, 6) if y == 6 and 2 <= x <= 5 else None); p.punto('cuerpo', 'frente', 6, 3, R(AMAR, 5), 1); p.punto('cuerpo', 'frente', 6, 4, R(AMAR, 3), 1)
    p.guardar('vendedor')


def prestamista():
    p = Piel(); cara(p, PALIDA, (120, 90, 40), CANA, 3); barba(p, CANA, 3, True); pelo(p, 'calvo', NEGRO); ropa(p, PALIDA, BLANCA, GRIS, BURDEOS, None, mangas=False)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: R(AMAR, 4 + (x % 2)) if y == 2 and 2 <= x <= 5 or y == 3 and x in (3, 4) or y == 6 and 4 <= x <= 6 else None, 1)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(AMAR, 4) if (x, y) in ((4, 4), (7, 4), (5, 3), (6, 3), (5, 5), (6, 5), (7, 5), (7, 6)) else R(CIAN, 6) if (x, y) == (6, 4) else None, 1)      # el monóculo con su cadena
    p.guardar('prestamista')


def recreativos():
    p = Piel(); cara(p, PIEL, (255, 60, 190), NEGRO); pelo(p, 'punta', MORA, 2); ropa(p, PIEL, NEGRO, NEGRO, None, None)
    p.pinta('cuerpo', ALREDEDOR, lambda x, y, *_: R(CIAN if y % 4 < 2 else ROSA, 3) if y < 10 else None); p.pinta('cuerpo', 'frente', lambda x, y, *_: R(AMAR, 5) if (x, y) in ((1, 3), (2, 3), (1, 4), (2, 4)) else None, 1)
    for b in ('brazo_d', 'brazo_i'):
        p.pinta(b, ALREDEDOR, lambda x, y, *_: R(CIAN if y % 4 < 2 else ROSA, 3) if y < 4 else R(AMAR, 4) if y == 9 else None)
    visor(p, AMAR, 4); p.guardar('recreativos')


def recepcion():
    p = Piel(); cara(p, OSCURA, (70, 50, 30), NEGRO); pelo(p, 'coleta', NEGRO, 4); ropa(p, OSCURA, BLANCA, TELA, BURDEOS, AMAR); p.pinta('cuerpo', 'frente', lambda x, y, *_: R(AMAR, 5) if x in (3, 4) and y in (0, 1) else None)
    p.pinta('cabeza', 'arriba', lambda x, y, *_: R(BURDEOS, 4) if 2 <= x <= 5 and 2 <= y <= 5 else None, 1); p.pinta('cabeza', 'frente', lambda x, y, *_: R(AMAR, 4) if y == 0 and 2 <= x <= 5 else None, 1); p.guardar('recepcion')


def contacto_neon():
    p = Piel(); cara(p, PALIDA, tuple(R(ROSA, 5))[:3], ROSA, 2); pelo(p, 'punta', ROSA, 3); ropa(p, PALIDA, NEGRO, NEGRO, NEGRO, CIAN); faldon(p, NEGRO, 3, 8, CIAN); visor(p, CIAN, 4)
    dibujo(p, 'cuerpo', 'espalda', RAYO, {'x': R(ROSA, 5)}, 1, 2, 1); brazo_cromo(p, 'brazo_d', CIAN); p.guardar('contacto_neon')


def contacto_oxido():
    p = Piel(); cara(p, PIEL, tuple(R(AMAR, 5))[:3], OXIDO, 3); pelo(p, 'cresta', OXIDO, 4); ropa(p, PIEL, CUERO_VIEJO, VAQUERO, OXIDO, None, mangas=False, botas=OXIDO); brazo_cromo(p, 'brazo_i', NARA)
    dibujo(p, 'cuerpo', 'espalda', CALAVERA, {'x': R(BLANCA, 4)}, 1, 3, 1)
    # la careta de soldar, subida
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(CROMO, 3 + (x in (0, 7))) if y < 3 and not (y == 1 and 2 <= x <= 5) else R(NARA, 4) if y == 1 else None, 1); p.pinta('cabeza', ('derecha', 'izquierda'), lambda x, y, lado, w, h: R(CROMO, 3) if y < 3 and (x > 4 if lado == 'derecha' else x < 3) else None, 1)
    p.guardar('contacto_oxido')


def casco(p, r, k, luz, alto=(3, 4)):
    p.pinta('cabeza', ('arriba', 'espalda', 'derecha', 'izquierda'), lambda x, y, lado, w, h: R(luz, 4) if y in alto and lado != 'arriba' and lado != 'espalda' and (x > 3 if lado == 'derecha' else x < 4) else liso(r, k, 56)(x, y, lado, w, h), 1)
    p.pinta('cabeza', 'frente', lambda x, y, *_: R(luz, 5 if y == alto[0] else 4) if y in alto and 0 < x < 7 else R(r, k - 1 + (y < 2) + (x in (3, 4) and y > 5)), 1)


def policia(nombre, r, k, luz, placas, letras):
    """Uniforme acorazado: casco con visera, peto, hombreras, rodilleras y la luz de su cuerpo."""
    p = Piel(); cara(p, PIEL, tuple(R(luz, 5))[:3], NEGRO); ropa(p, PIEL, r, r, r, None, botas=NEGRO); casco(p, r, k, luz)
    p.pinta('cuerpo', 'frente', lambda x, y, *_: None if y > 9 else R(luz, 5) if y == 2 and 5 <= x <= 6 else R(placas, 4 + (y in (0, 5)) - (y in (4, 9)) - (x in (0, 7))) if y < 5 or 1 <= x <= 6 else None, 1)
    p.pinta('cuerpo', 'espalda', lambda x, y, *_: R(BLANCA, 5) if letras and y in (3, 5) and 1 <= x <= 6 and (x + y) % 5 else R(placas, 3 + (y == 0)) if y < 9 else None, 1)
    for b in ('brazo_d', 'brazo_i'):
        fuera = 'derecha' if b == 'brazo_d' else 'izquierda'
        p.pinta(b, TODO, lambda x, y, lado, w, h: R(placas, 5 - (y == 3) - (y > 6)) if lado == 'arriba' or y < 4 or 7 <= y <= 9 and lado != 'espalda' else liso(r, k, 57)(x, y, lado, w, h) if y < 10 else None, 1)
        p.pinta(b, fuera, lambda x, y, *_: R(luz, 5) if y == 5 else None, 1); p.pinta(b, ALREDEDOR + ('abajo',), lambda x, y, lado, w, h: R(NEGRO, 3) if lado == 'abajo' or y >= 10 else None)
    for b in ('pierna_d', 'pierna_i'):
        p.pinta(b, ('frente', 'derecha', 'izquierda'), lambda x, y, lado, w, h: R(placas, 5 - (y == 6)) if lado == 'frente' and 4 <= y <= 6 else R(placas, 3) if lado == 'frente' and 1 <= y <= 2 else None, 1)
    p.guardar(nombre)


NOMBRES = [f'ciudadano_{n}' for n in range(12)] + ['fideero', 'armero', 'tecnico', 'tendera', 'vendedor', 'prestamista', 'recreativos', 'recepcion', 'contacto_neon', 'contacto_oxido', 'agente', 'guardia', 'antidisturbios']


def build():
    for n in range(12):
        vecino(n)
    for f in (fideero, armero, tecnico, tendera, vendedor, prestamista, recreativos, recepcion, contacto_neon, contacto_oxido):
        f()
    policia('agente', AZUL, 3, CIAN, AZUL, True); policia('guardia', GRIS, 3, AMAR, GRIS, False); policia('antidisturbios', NEGRO, 4, RUBI, CROMO, True)


if __name__ == '__main__':
    build()
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        ver(sys.argv[2], NOMBRES)
    print('hecho')

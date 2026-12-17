"""Texturas y modelos de la v0.14.0: multibloques.

Lo más importante es la "textura unida": cuando un multibloque se forma, cada pieza recibe la propiedad
"parte" (0..63) que dice en qué borde de la estructura está, y aquí se generan 64 modelos por pieza para que
toda la estructura se vea como una sola máquina grande (marco solo en los bordes de fuera, sin juntas
entre bloques). parte=64 es el bloque suelto, con el estilo de siempre.

Además: batería gigante, torre solar (receptor + heliostato), aerogenerador, presa, fundición y mesa de
colada, acelerador de partículas, bobina Tesla gigante, cúpula de fuerza, petróleo (bomba, torre de
destilación, generador de gasolina), proyector de planos, metales fundidos y objetos nuevos.
    python3 arte_v14.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, hazard_band, round_grille
from arte_granja import maquina, fondo, led, blockstate, LADOS
from arte_items import from_ascii, outline
from arte_v11 import dist, icono, PAL, girar, ctrl_frente
from arte_v12 import ACERO
import json, math, os

NAVY = ramp('#070b14', '#0c1220', '#121a2e', '#18233d', '#1f2d4d', '#28395f', '#324672', '#3f5687', '#52699c', '#6a80b0')
LADRILLO = ramp('#1f0906', '#33100a', '#4a180e', '#622113', '#7a2b19', '#913720', '#a8462a', '#bd5836', '#d06d46', '#e0875c')
HORMIGON = ramp('#2c2b28', '#3a3935', '#4a4843', '#5a5852', '#6b6862', '#7c7972', '#8e8a83', '#a09c94', '#b2aea6', '#c4c0b8', '#d6d3cc')
BLANCO = ramp('#5e6266', '#7a7e83', '#969a9f', '#b0b4b8', '#c8ccd0', '#dcdfe2', '#eceef0', '#f8f9fa')
PETRO = ramp('#050403', '#0b0907', '#13100c', '#1c1812', '#262118', '#312a1f', '#3d3427', '#4a3f30')
GASOL = ramp('#2b1a02', '#4a2e04', '#6e4507', '#93600b', '#b77c12', '#d69a1f', '#eab73a', '#f6d062', '#fde494')
ANTI = PURPLE
FLIP = {0: 2, 1: 1, 2: 0, 3: 3}


def rot_facing():
    return {'north': 0, 'east': 90, 'south': 180, 'west': 270}


# ====================================================================== textura unida (parte)
def cara(face, cx, cy, cz):
    """Para una cara de una pieza: (¿da al exterior?, tipo de cara, columna, fila) en clases 0..3.
    En las teselas: columna 0 = borde izquierdo de la cara grande, 2 = derecho; fila 0 = arriba, 2 = abajo;
    3 = los dos bordes a la vez (la estructura solo tiene 1 bloque en ese eje)."""
    if face == 'north':
        return cz in (0, 3), 'lado', FLIP[cx], FLIP[cy]
    if face == 'south':
        return cz in (2, 3), 'lado', cx, FLIP[cy]
    if face == 'west':
        return cx in (0, 3), 'lado', cz, FLIP[cy]
    if face == 'east':
        return cx in (2, 3), 'lado', FLIP[cz], FLIP[cy]
    if face == 'up':
        return cy in (2, 3), 'top', cx, cz
    return cy in (0, 3), 'bottom', cx, FLIP[cz]


def parte_bloque(nombre, tile, interior, suelto, cristal=False, brillo=None, item=True):
    """64 modelos <nombre>_p<i> + blockstate parte=0..64.
    tile(tipo, col, fila) -> nombre de textura; brillo(tipo, col, fila) -> textura de brillo o None."""
    for i in range(64):
        cx, cy, cz = i % 4, (i // 4) % 4, i // 16
        tex = {'particle': V(tile('lado', 1, 1))}
        caras, brillos = {}, {}
        for f in FACES:
            ext, tipo, a, b = cara(f, cx, cy, cz)
            if ext:
                k = f'{tipo}{a}{b}'
                tex[k] = V(tile(tipo, a, b))
                caras[f] = fc('#' + k, f)
                if brillo:
                    g = brillo(tipo, a, b)
                    if g:
                        tex['g' + k] = V(g)
                        brillos[f] = fc('#g' + k, f, glow=True)
            elif not cristal:
                tex['dentro'] = V(interior)
                caras[f] = fc('#dentro', f)
        els = [box((0, 0, 0), (16, 16, 16), caras)]
        if brillos:
            els.append(box((0, 0, 0), (16, 16, 16), brillos))
        rt = 'minecraft:translucent' if cristal else ('minecraft:cutout' if brillos else None)
        model(f'{nombre}_p{i}', block_model(tex, els, render_type=rt))
    v = {f'parte={i}': {'model': f'voltaje:block/{nombre}_p{i}'} for i in range(64)}
    v['parte=64'] = {'model': f'voltaje:block/{suelto}'}
    blockstate(nombre, {'variants': v})
    if item:
        item_model(nombre, {'parent': f'voltaje:block/{suelto}'})


def tesela(a, b, relleno, borde=STEEL, base=6, ancho=3, pernos=True, seed=0):
    """Una tesela de 16x16: relleno(t) pinta el centro; luego se pintan los bordes de la estructura grande
    (izquierda si a en 0/3, derecha si a en 2/3, arriba si b en 0/3, abajo si b en 2/3)."""
    t = Tex()
    relleno(t)
    izq, der, arr, aba = a in (0, 3), a in (2, 3), b in (0, 3), b in (2, 3)
    w = ancho

    def viga(x, y, d):
        # d = distancia al borde de fuera (0 = el canto)
        k = {0: 2, 1: 0, 2: -1}.get(d, -1)
        t.px(x, y, R(borde, base + k + (1 if h2(x, y, seed) > 0.9 else 0)))

    for y in range(16):
        for x in range(16):
            ds = []
            if izq and x < w: ds.append(x)
            if der and x > 15 - w: ds.append(15 - x)
            if arr and y < w: ds.append(y)
            if aba and y > 15 - w: ds.append(15 - y)
            if ds:
                viga(x, y, min(ds))
    # canto oscuro abajo/derecha y sombra del panel junto a la viga
    for i in range(16):
        if der: t.px(15, i, R(borde, base - 3))
        if aba: t.px(i, 15, R(borde, base - 3))
        if izq: t.px(w, i, shade(t.get(w, i), -0.28))
        if arr: t.px(i, w, shade(t.get(i, w), -0.28))
        if der: t.px(15 - w, i, shade(t.get(15 - w, i), -0.15))
        if aba: t.px(i, 15 - w, shade(t.get(i, 15 - w), -0.15))
    if pernos:
        # pernos en las esquinas de la estructura y a lo largo de las vigas
        for (cond, xs, ys) in ((izq, [1], range(4, 16, 8)), (der, [14], range(4, 16, 8)),
                               (arr, range(4, 16, 8), [1]), (aba, range(4, 16, 8), [14])):
            if cond:
                for x in xs:
                    for y in ys:
                        t.px(x, y, R(borde, base + 4)); t.px(x + 1 if x < 15 else x, y + 1 if y < 15 else y, R(borde, base - 3))
        for (c1, c2, x, y) in ((izq, arr, 1, 1), (der, arr, 13, 1), (izq, aba, 1, 13), (der, aba, 13, 13)):
            if c1 and c2:
                t.rect(x, y, x + 1, y + 1, R(borde, base + 3)); t.px(x + 1, y + 1, R(borde, base - 2))
    return t


def guardar_teselas(prefijo, tipos, hacer):
    """Guarda <prefijo>_<tipo><a><b> para las 16 combinaciones. hacer(tipo, a, b) -> Tex."""
    for tipo in tipos:
        for a in range(4):
            for b in range(4):
                save(hacer(tipo, a, b), f'{prefijo}_{tipo}{a}{b}')


def trocear(img48, prefijo, tipo, brillo_mask=None):
    """Corta una imagen de 48x48 en 3x3 teselas (clase 3 = la del medio)."""
    for a in range(3):
        for b in range(3):
            t = Tex()
            t.a = img48.a[b * 16:(b + 1) * 16, a * 16:(a + 1) * 16].copy()
            save(t, f'{prefijo}_{tipo}{a}{b}')
            if brillo_mask:
                g = Tex()
                for y in range(16):
                    for x in range(16):
                        if brillo_mask(a * 16 + x, b * 16 + y) and t.a[y, x, 3] > 0:
                            g.a[y, x] = t.a[y, x]
                save(g, f'{prefijo}_{tipo}{a}{b}_brillo')


def c3(v):
    return 1 if v == 3 else v


def grande(fondo_fn, ramp_marco=STEEL, base=7, ancho=4, seed=0):
    """Imagen 48x48 con un marco de acero alrededor y lo que pinte fondo_fn(t) dentro."""
    t = Tex(48, 48)
    fondo_fn(t)
    n = 47
    for y in range(48):
        for x in range(48):
            d = min(x, y, n - x, n - y)
            if d < ancho:
                k = {0: 2, 1: 1, 2: 0, 3: -1}.get(d, -1)
                if x == n or y == n:
                    k = -3
                t.px(x, y, R(ramp_marco, base + k + (1 if h2(x, y, seed) > 0.9 else 0)))
            elif d == ancho:
                t.px(x, y, shade(t.get(x, y), -0.3 if (x == ancho or y == ancho) else -0.15))
    for p in list(range(6, 44, 8)):
        for (x, y) in ((1, p), (p, 1), (n - 2, p), (p, n - 2)):
            t.px(x, y, R(ramp_marco, base + 4)); t.px(x + 1, y + 1, R(ramp_marco, base - 3))
    for (x, y) in ((1, 1), (n - 3, 1), (1, n - 3), (n - 3, n - 3)):
        t.rect(x, y, x + 2, y + 2, R(ramp_marco, base + 3)); t.px(x + 2, y + 2, R(ramp_marco, base - 3))
    return t


def cepillado(t, x0, y0, x1, y1, r, base, seed=0, periodo=16):
    """Metal cepillado que se repite cada 16 px (sin juntas entre teselas)."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            n = h2(x % periodo, y % periodo, seed)
            linea = h2(0, y % periodo, seed + 7)
            t.px(x, y, R(r, base + (1 if n > 0.86 else (-1 if n < 0.1 else 0)) + (1 if linea > 0.8 else 0) * (1 if n > 0.5 else 0)))


# ---------------------------------------------------------------------- reactor
def reactor_lado(cristal=False):
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 3, seed=500)
        # placas grandes con remaches
        for (x0, y0, x1, y1) in ((5, 5, 22, 17), (25, 5, 42, 17), (5, 30, 22, 42), (25, 30, 42, 42)):
            t.border(x0, y0, x1, y1, R(STEEL, 6), R(STEEL, 1))
            for (x, y) in ((x0 + 2, y0 + 2), (x1 - 2, y0 + 2), (x0 + 2, y1 - 2), (x1 - 2, y1 - 2)):
                t.px(x, y, R(STEEL, 9))
        # franja de plasma que rodea el reactor
        for x in range(4, 44):
            for y in range(20, 28):
                t.px(x, y, R(STEEL, 1) if y in (20, 27) else (R(CYAN, 6 + (1 if y in (23, 24) else 0)) if y in (22, 23, 24, 25) else R(STEEL, 2)))
        # anillo central (la mirilla del reactor)
        for y in range(48):
            for x in range(48):
                d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                if 10.5 < d < 13.5:
                    t.px(x, y, R(STEEL, 8 if d < 11.5 else (6 if d < 12.5 else 3)))
                elif d <= 10.5:
                    if cristal:
                        t.px(x, y, CLEAR)
                    else:
                        a = math.atan2(y + 0.5 - 24, x + 0.5 - 24)
                        t.px(x, y, R(STEEL, 4 + (1 if math.sin(a * 8) > 0.6 else 0)) if d > 3 else R(CYAN, 8))
        for k in range(8):
            a = k * math.pi / 4
            x, y = int(24 + math.cos(a) * 12), int(24 + math.sin(a) * 12)
            t.px(x, y, R(STEEL, 11))
        if cristal:
            # cristal: todo lo de dentro del marco se ve a través, salvo el anillo
            for y in range(48):
                for x in range(48):
                    d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                    if 10.5 < d < 13.5:
                        continue
                    if 4 <= x <= 43 and 4 <= y <= 43:
                        c = R(GLASS, 9); al = 60
                        if (x - y) % 24 in (3, 4) or (x - y) % 24 == 15:
                            c = R(CYAN, 11); al = 120
                        t.a[y, x] = (*c[:3], al)
    return grande(fondo_, STEEL, 7, 4, seed=501)


def reactor_top(cristal=False):
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 3, seed=502)
        for y in range(48):
            for x in range(48):
                d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                if 15 < d < 17:
                    # franja de peligro alrededor de la escotilla
                    ang = math.atan2(y + 0.5 - 24, x + 0.5 - 24)
                    t.px(x, y, R(HAZ, 4) if int((ang + math.pi) / (2 * math.pi) * 24) % 2 else R(STEEL, 1))
                elif 12 < d <= 15:
                    t.px(x, y, R(STEEL, 7 if d < 13 else 5))
                elif d <= 12:
                    if cristal:
                        c = R(GLASS, 9)
                        t.a[y, x] = (*c[:3], 60)
                    else:
                        t.px(x, y, R(STEEL, 4) if (x // 3 + y // 3) % 2 else R(STEEL, 3))
                        if d < 4:
                            t.px(x, y, R(CYAN, 7 if d < 2.5 else 5))
        for k in range(12):
            a = k * math.pi / 6
            t.px(int(24 + math.cos(a) * 13.5), int(24 + math.sin(a) * 13.5), R(STEEL, 11))
    return grande(fondo_, STEEL, 7, 4, seed=503)


def reactor_bottom():
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 2, seed=504)
        for i in range(4, 44):
            for j in (15, 16, 31, 32):
                t.px(i, j, R(STEEL, 1 if j in (15, 31) else 4)); t.px(j, i, R(STEEL, 1 if j in (15, 31) else 4))
    return grande(fondo_, STEEL, 6, 4, seed=505)


def reactor_interior():
    t = Tex()
    cepillado(t, 0, 0, 15, 15, STEEL, 2, seed=506)
    t.border(0, 0, 15, 15, R(STEEL, 1))
    return t


def es_cian(img):
    def m(x, y):
        c = img.get(x, y)
        return c[3] > 0 and c[2] > c[0] + 40 and c[1] > c[0] + 30
    return m


def build_reactor():
    for nombre, cr in (('reactor_carcasa', False), ('reactor_cristal', True)):
        l, tp = reactor_lado(cr), reactor_top(cr)
        trocear(l, f'{nombre}_u', 'lado', es_cian(l) if not cr else None)
        trocear(tp, f'{nombre}_u', 'top', es_cian(tp) if not cr else None)
        trocear(reactor_bottom() if not cr else reactor_top(True), f'{nombre}_u', 'bottom')
    save(reactor_interior(), 'reactor_interior')
    parte_bloque('reactor_carcasa', lambda tipo, a, b: f'reactor_carcasa_u_{tipo}{c3(a)}{c3(b)}', 'reactor_interior',
                 'reactor_carcasa', brillo=lambda tipo, a, b: (f'reactor_carcasa_u_{tipo}{c3(a)}{c3(b)}_brillo'
                                                               if tipo != 'bottom' else None))
    parte_bloque('reactor_cristal', lambda tipo, a, b: f'reactor_cristal_u_{tipo}{c3(a)}{c3(b)}', 'reactor_interior',
                 'reactor_cristal', cristal=True)
    # controlador formado: la tesela del centro con la pantalla encima, sin vigas
    n = 8
    for est in ('formado', 'activo'):
        frames = [ctrl_frente(est, f) for f in range(n)] if est == 'activo' else [ctrl_frente(est)]
        pant = []
        for fr in frames:
            t = Tex()
            t.a = reactor_lado().a[16:32, 16:32].copy()
            # la pantalla del controlador encaja en la mirilla
            for y in range(3, 13):
                for x in range(3, 13):
                    t.px(x, y, fr.get(x, y))
            t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 1))
            pant.append(t)
        anim = {'frametime': 2} if len(pant) > 1 else None
        save(strip(pant) if anim else pant[0], f'reactor_controlador_unido_{est}', anim=anim)
        mask = lambda x, y: 3 <= x <= 12 and 3 <= y <= 12 and dist(x, y) < (4.2 if est == 'activo' else 3.5) or (y == 13 and 4 <= x <= 5)
        save(anim_glow(pant, mask) if anim else only_glow(pant[0], mask), f'reactor_controlador_unido_{est}_brillo', anim=anim)
        tex = {'particle': V('reactor_carcasa'), 'frente': V(f'reactor_controlador_unido_{est}'),
               'brillo': V(f'reactor_controlador_unido_{est}_brillo'), 'dentro': V('reactor_interior')}
        caras = {f: fc('#dentro', f) for f in FACES}
        caras['north'] = fc('#frente', 'north')
        els = [box((0, 0, 0), (16, 16, 16), caras), box((0, 0, 0), (16, 16, 16), {'north': fc('#brillo', 'north', glow=True)})]
        model(f'reactor_controlador_unido_{est}', block_model(tex, els, render_type='minecraft:cutout'))
    v = {}
    for fo in ('false', 'true'):
        for ac in ('false', 'true'):
            m = 'reactor_controlador_off' if fo == 'false' else ('reactor_controlador_unido_activo' if ac == 'true'
                                                                  else 'reactor_controlador_unido_formado')
            v.update(girar('', m, f',activa={ac},formado={fo}'))
    blockstate('reactor_controlador', {'variants': v})


# ---------------------------------------------------------------------- batería gigante
def bat_relleno(tipo):
    def f(t):
        if tipo == 'lado':
            # aletas de refrigeración verticales (cada 4 px, siguen de un bloque al otro)
            for y in range(16):
                for x in range(16):
                    k = x % 4
                    t.px(x, y, R(NAVY, {0: 2, 1: 5, 2: 4, 3: 3}[k] + (1 if h2(x, y, 510) > 0.93 else 0)))
        else:
            # chapa lagrimada
            for y in range(16):
                for x in range(16):
                    t.px(x, y, R(STEEL, 3 + (1 if h2(x, y, 511) > 0.9 else 0)))
            for y in range(0, 16, 4):
                for x in range(0, 16, 4):
                    xx, yy = x + (2 if (y // 4) % 2 else 0), y + 1
                    t.px(xx % 16, yy, R(STEEL, 6)); t.px((xx + 1) % 16, yy + 1, R(STEEL, 1))
    return f


def bat_tesela(tipo, a, b):
    t = tesela(a, b, bat_relleno(tipo), STEEL, 6, seed=512 + a + 4 * b)
    if tipo == 'lado' and b in (2, 3):
        # franja de peligro a lo largo de la base de toda la batería
        for x in range(16):
            for y in (11, 12):
                if (a in (0, 3) and x < 3) or (a in (2, 3) and x > 12):
                    continue
                t.px(x, y, R(HAZ, 5) if ((x + y) // 2) % 2 else R(STEEL, 1))
    if tipo == 'lado' and b in (0, 3):
        # tira de luz cian bajo la viga de arriba
        for x in range(16):
            if (a in (0, 3) and x < 3) or (a in (2, 3) and x > 12):
                continue
            t.px(x, 4, R(CYAN, 7)); t.px(x, 5, R(CYAN, 4))
    return t


def bat_cristal(tipo, a, b):
    def f(t):
        for y in range(16):
            for x in range(16):
                c = R(GLASS, 9); al = 55
                if (x + y) % 16 in (5, 6) or (x + y) % 16 == 12:
                    c = R(CYAN, 11); al = 110
                t.a[y, x] = (*c[:3], al)
    return tesela(a, b, f, STEEL, 6, seed=520 + a + 4 * b)


def bat_brillo(tipo, a, b):
    if tipo != 'lado' or b not in (0, 3):
        return None
    return f'bateria_gigante_carcasa_u_{tipo}{a}{b}_brillo'


def bat_pantalla(carga, formado=True):
    t = bat_tesela('lado', 1, 1)
    t.rect(3, 2, 12, 13, R(STEEL, 1))
    t.border(2, 1, 13, 14, R(STEEL, 9), R(STEEL, 2))
    for y in range(3, 13):
        for x in range(4, 12):
            t.px(x, y, (8, 14, 22, 255))
    if not formado:
        for i in range(6):
            t.px(5 + i, 5 + i, R(RED, 7)); t.px(10 - i, 5 + i, R(RED, 7))
        return t
    # 8 barras de carga, de abajo arriba
    for i in range(8):
        y = 11 - i
        lleno = i < carga
        col = GREEN if carga > 2 else AMBER if carga > 0 else RED
        for x in range(5, 11):
            t.px(x, y, R(col, 7 if lleno else 1) if x not in (5, 10) else R(col, 5 if lleno else 1))
    t.px(5, 12, R(CYAN, 8)); t.px(6, 12, R(CYAN, 6))
    return t


def bat_celda(anti=False, fr=0):
    r = ANTI if anti else CYAN
    t = base_panel(STEEL, 3, 530 + anti, frame_base=7)
    for y in range(3, 13):
        for x in range(4, 12):
            p = (x - 4 + 0.5) / 8
            cyl = math.cos((p - 0.4) * math.pi * 0.9)
            t.px(x, y, R(NAVY if not anti else PURPLE, round(1 + cyl * 3)))
    # anillos y la carga brillando
    for y in (4, 8, 11):
        t.hline(4, 11, y, R(STEEL, 8))
    for y in range(5, 8):
        for x in range(5, 11):
            on = ((y + fr) % 3 != 0) if anti else True
            t.px(x, y, R(r, 8 if on else 6))
    t.px(7, 2, R(RED, 7)); t.px(8, 2, R(STEEL, 10))
    panel_shadow(t)
    return t


def bat_celda_top(anti=False):
    t = base_panel(STEEL, 4, 532 + anti, frame_base=7)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5:
                t.px(x, y, R(STEEL, 7 if d > 4 else 3))
            if d < 2.2:
                t.px(x, y, R(PURPLE if anti else CYAN, 8))
    panel_shadow(t)
    return t


def bat_puerto(salida):
    t = base_panel(STEEL, 4, 534 + salida, frame_base=7)
    col = AMBER if salida else GREEN
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.2:
                t.px(x, y, R(STEEL, 8 if d > 4.4 else (2 if d > 3.2 else 1)))
            if 2.0 < d < 3.2:
                t.px(x, y, R(col, 7))
            if d < 1.2:
                t.px(x, y, R(COPPER, 8))
    # flecha: hacia fuera (salida) o hacia dentro (entrada)
    ys = (2, 3) if salida else (13, 12)
    t.px(7, ys[0], R(col, 9)); t.px(8, ys[0], R(col, 9)); t.px(6, ys[1], R(col, 7)); t.px(9, ys[1], R(col, 7))
    panel_shadow(t)
    return t


def build_bateria():
    guardar_teselas('bateria_gigante_carcasa_u', ('lado', 'top'), bat_tesela)
    for a in range(4):
        save(only_glow(bat_tesela('lado', a, 0), lambda x, y: y in (4, 5)), f'bateria_gigante_carcasa_u_lado{a}0_brillo')
        save(only_glow(bat_tesela('lado', a, 3), lambda x, y: y in (4, 5)), f'bateria_gigante_carcasa_u_lado{a}3_brillo')
    guardar_teselas('bateria_gigante_cristal_u', ('lado',), bat_cristal)
    t = Tex(); bat_relleno('lado')(t); t.border(0, 0, 15, 15, R(NAVY, 1)); save(t, 'bateria_gigante_interior')
    # sueltas (estilo de siempre)
    suelta = base_panel(NAVY, 4, 540, frame_base=7)
    for y in range(3, 13):
        for x in range(3, 13):
            suelta.px(x, y, R(NAVY, {0: 2, 1: 5, 2: 4, 3: 3}[x % 4]))
    suelta.hline(3, 12, 4, R(CYAN, 7))
    panel_shadow(suelta)
    save(suelta, 'bateria_gigante_carcasa')
    framed_model('bateria_gigante_carcasa', {f: 'bateria_gigante_carcasa' for f in list(LADOS) + ['up', 'down']})
    cs = Tex()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                cs.px(x, y, R(STEEL, 7 if x == 0 or y == 0 else 4))
            elif x in (1, 14) or y in (1, 14):
                cs.px(x, y, R(STEEL, 5))
            else:
                c = R(GLASS, 9); al = 55
                if (x + y) % 16 in (5, 6):
                    c = R(CYAN, 11); al = 110
                cs.px(x, y, (*c[:3], al))
    save(cs, 'bateria_gigante_cristal')
    model('bateria_gigante_cristal', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent',
                                      'textures': {'all': V('bateria_gigante_cristal')}})
    parte_bloque('bateria_gigante_carcasa', lambda tipo, a, b: f'bateria_gigante_carcasa_u_{"top" if tipo != "lado" else "lado"}{a}{b}',
                 'bateria_gigante_interior', 'bateria_gigante_carcasa', brillo=bat_brillo)
    parte_bloque('bateria_gigante_cristal', lambda tipo, a, b: f'bateria_gigante_cristal_u_lado{a}{b}',
                 'bateria_gigante_interior', 'bateria_gigante_cristal', cristal=True)
    # controlador: pantalla de carga
    for c in range(9):
        p = bat_pantalla(c)
        save(p, f'bateria_gigante_c{c}')
        save(only_glow(p, lambda x, y: 4 <= x <= 11 and 3 <= y <= 12), f'bateria_gigante_c{c}_brillo')
        tex = {'particle': V('bateria_gigante_carcasa'), 'frente': V(f'bateria_gigante_c{c}'),
               'brillo': V(f'bateria_gigante_c{c}_brillo'), 'dentro': V('bateria_gigante_interior')}
        caras = {f: fc('#dentro', f) for f in FACES}
        caras['north'] = fc('#frente', 'north')
        model(f'bateria_gigante_c{c}', block_model(tex, [box((0, 0, 0), (16, 16, 16), caras),
                                                         box((0, 0, 0), (16, 16, 16), {'north': fc('#brillo', 'north', glow=True)})],
                                                   render_type='minecraft:cutout'))
    off = base_panel(NAVY, 4, 541, frame_base=7)
    p = bat_pantalla(0, False)
    for y in range(2, 14):
        for x in range(2, 14):
            off.px(x, y, p.get(x, y))
    save(off, 'bateria_gigante_off')
    caras = {f: 'bateria_gigante_carcasa' for f in list(LADOS) + ['up', 'down']}
    caras['north'] = 'bateria_gigante_off'
    framed_model('bateria_gigante_off', caras)
    v = {}
    for fo in ('false', 'true'):
        for c in range(9):
            v.update(girar('', 'bateria_gigante_off' if fo == 'false' else f'bateria_gigante_c{c}', f',carga={c},formado={fo}'))
    blockstate('bateria_gigante', {'variants': v})
    item_model('bateria_gigante', {'parent': 'voltaje:block/bateria_gigante_c6'})
    # puertos
    for s in (False, True):
        n = 'bateria_gigante_puerto' + ('_salida' if s else '')
        save(bat_puerto(s), n)
        framed_model(n, {f: n for f in list(LADOS) + ['up', 'down']})
    blockstate('bateria_gigante_puerto', {'variants': {'salida=false': {'model': V('bateria_gigante_puerto')},
                                                       'salida=true': {'model': V('bateria_gigante_puerto_salida')}}})
    item_model('bateria_gigante_puerto', {'parent': V('bateria_gigante_puerto')})
    # celdas
    for anti in (False, True):
        n = 'celda_antimateria' if anti else 'celda_bateria'
        frames = [bat_celda(anti, f) for f in range(3)] if anti else [bat_celda(anti)]
        save(strip(frames) if anti else frames[0], n, anim={'frametime': 4} if anti else None)
        save(bat_celda_top(anti), n + '_top')
        mask = lambda x, y: 5 <= x <= 10 and 5 <= y <= 7
        save(anim_glow(frames, mask) if anti else only_glow(frames[0], mask), n + '_brillo', anim={'frametime': 4} if anti else None)
        caras = {f: n for f in LADOS}
        caras['up'] = n + '_top'; caras['down'] = n + '_top'
        framed_model(n, caras, overlays={f: n + '_brillo' for f in LADOS})
        blockstate(n, {'variants': {'': {'model': V(n)}}})
        item_model(n, {'parent': V(n)})


# ---------------------------------------------------------------------- fundición
def ladrillos(t, x0, y0, x1, y1, seed=0):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            fila = y // 4
            xx = x + (4 if fila % 2 else 0)
            if y % 4 == 3 or xx % 8 == 7:
                t.px(x, y, R(HORMIGON, 3))
            else:
                n = h2(xx // 8, fila, seed)
                t.px(x, y, R(LADRILLO, 4 + round(n * 2) + (1 if y % 4 == 0 else 0) - (1 if h2(x, y, seed) > 0.9 else 0)))


def fund_lado():
    def fondo_(t):
        ladrillos(t, 0, 0, 47, 47, seed=550)
        for y in (15, 16, 31, 32):
            for x in range(48):
                t.px(x, y, R(STEEL, 6 if y in (15, 31) else 3))
        for x in range(6, 44, 6):
            t.px(x, 15, R(STEEL, 10)); t.px(x, 31, R(STEEL, 10))
    return grande(fondo_, STEEL, 6, 4, seed=551)


def fund_top(fr=0):
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 3, seed=552)
        for y in range(48):
            for x in range(48):
                d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                if d < 9:
                    if d < 7:
                        v = (math.sin((x + fr) * 0.7) + math.sin((y - fr * 0.5) * 0.9)) * 0.25 + 0.5
                        t.px(x, y, R(FIRE, 6 + round(v * 3)))
                        if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                            t.px(x, y, R(STEEL, 2))
                    else:
                        t.px(x, y, R(STEEL, 8 if d < 8 else 5))
                elif d < 13:
                    t.px(x, y, R(LADRILLO, 4 + (1 if h2(x, y, 553) > 0.6 else 0)))
    return grande(fondo_, STEEL, 6, 4, seed=554)


def fund_bottom():
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 2, seed=555)
    return grande(fondo_, STEEL, 5, 4, seed=556)


def fund_puerta(on, fr=0):
    t = Tex()
    t.a = fund_lado().a[16:32, 16:32].copy()
    t.rect(3, 3, 12, 13, R(STEEL, 4))
    t.border(3, 3, 12, 13, R(STEEL, 8), R(STEEL, 1))
    for y in range(6, 11):
        for x in range(5, 11):
            if on:
                v = math.sin(x * 0.9 + fr) * 0.5 + 0.5
                t.px(x, y, R(FIRE, 7 + round(v * 3) - (1 if y == 10 else 0)))
            else:
                t.px(x, y, R(STEEL, 1))
    t.hline(5, 10, 5, R(STEEL, 9)); t.hline(5, 10, 11, R(STEEL, 2))
    t.px(11, 8, R(BRASS, 8)); t.px(11, 9, R(BRASS, 5))
    led(t, 4, 12, GREEN if on else AMBER, True)
    return t


def build_fundicion():
    l, tp = fund_lado(), fund_top()
    trocear(l, 'carcasa_fundicion_u', 'lado')
    tops = [fund_top(f) for f in range(6)]
    for a in range(3):
        for b in range(3):
            fs = []
            for f in tops:
                t = Tex(); t.a = f.a[b * 16:(b + 1) * 16, a * 16:(a + 1) * 16].copy(); fs.append(t)
            save(strip(fs), f'carcasa_fundicion_u_top{a}{b}', anim={'frametime': 3})
            g = [only_glow(x, lambda xx, yy, a=a, b=b: math.hypot(a * 16 + xx + 0.5 - 24, b * 16 + yy + 0.5 - 24) < 7) for x in fs]
            if a == 1 and b == 1:
                save(strip(g), f'carcasa_fundicion_u_top{a}{b}_brillo', anim={'frametime': 3})
    trocear(fund_bottom(), 'carcasa_fundicion_u', 'bottom')
    t = Tex(); ladrillos(t, 0, 0, 15, 15, 557); save(t, 'carcasa_fundicion_interior')
    # suelta
    s = base_panel(STEEL, 4, 558, frame_base=7)
    ladrillos(s, 2, 2, 13, 13, 559)
    panel_shadow(s)
    save(s, 'carcasa_fundicion')
    framed_model('carcasa_fundicion', {f: 'carcasa_fundicion' for f in list(LADOS) + ['up', 'down']})
    parte_bloque('carcasa_fundicion', lambda tipo, a, b: f'carcasa_fundicion_u_{tipo}{c3(a)}{c3(b)}', 'carcasa_fundicion_interior',
                 'carcasa_fundicion', brillo=lambda tipo, a, b: 'carcasa_fundicion_u_top11_brillo' if (tipo, c3(a), c3(b)) == ('top', 1, 1) else None)
    # controlador
    save(fund_puerta(False), 'fundicion_unida')
    fr = [fund_puerta(True, f) for f in range(4)]
    save(strip(fr), 'fundicion_unida_on', anim={'frametime': 3})
    save(anim_glow(fr, lambda x, y: 5 <= x <= 10 and 6 <= y <= 10 or (y == 12 and 4 <= x <= 5)), 'fundicion_unida_on_brillo', anim={'frametime': 3})
    for on in (False, True):
        n = 'fundicion_unida' + ('_on' if on else '')
        tex = {'particle': V('carcasa_fundicion'), 'frente': V(n), 'dentro': V('carcasa_fundicion_interior')}
        caras = {f: fc('#dentro', f) for f in FACES}
        caras['north'] = fc('#frente', 'north')
        els = [box((0, 0, 0), (16, 16, 16), caras)]
        if on:
            tex['brillo'] = V(n + '_brillo')
            els.append(box((0, 0, 0), (16, 16, 16), {'north': fc('#brillo', 'north', glow=True)}))
        model(n, block_model(tex, els, render_type='minecraft:cutout' if on else None))
    # sin formar: máquina con marco
    f0 = base_panel(STEEL, 4, 560, frame_base=7)
    p = fund_puerta(False)
    for y in range(3, 14):
        for x in range(3, 13):
            f0.px(x, y, p.get(x, y))
    f0.px(4, 12, R(RED, 8)); f0.px(5, 12, R(RED, 6))
    panel_shadow(f0)
    save(f0, 'fundicion_frente')
    caras = {f: 'carcasa_fundicion' for f in list(LADOS) + ['up', 'down']}
    caras['north'] = 'fundicion_frente'
    framed_model('fundicion', caras)
    v = {}
    for fo in ('false', 'true'):
        for ac in ('false', 'true'):
            m = 'fundicion' if fo == 'false' else ('fundicion_unida_on' if ac == 'true' else 'fundicion_unida')
            v.update(girar('', m, f',activa={ac},formado={fo}'))
    blockstate('fundicion', {'variants': v})
    item_model('fundicion', {'parent': V('fundicion')})


# ---------------------------------------------------------------------- presa
def hormigon(t, seed=0):
    for y in range(16):
        for x in range(16):
            n = h2(x, y, seed)
            k = 5 + (1 if n > 0.8 else 0) - (1 if n < 0.15 else 0)
            if y in (7, 15):
                k -= 1
            t.px(x, y, R(HORMIGON, k))
    for (x, y) in ((3, 3), (11, 10), (6, 12)):
        t.px(x, y, R(HORMIGON, 3))


def presa_tesela(tipo, a, b):
    if tipo == 'top':
        def f(t):
            for y in range(16):
                for x in range(16):
                    t.px(x, y, R(HORMIGON, 6 + (1 if h2(x, y, 570) > 0.85 else 0)))
            for x in range(16):
                t.px(x, 7, R(HAZ, 5) if x % 4 < 2 else R(HORMIGON, 6))
        return tesela(a, b, f, HORMIGON, 7, ancho=2, pernos=False, seed=571)
    t = tesela(a, b, lambda t: hormigon(t, 572), HORMIGON, 7, ancho=3, pernos=False, seed=573)
    if b in (0, 3):
        # barandilla de acero en la coronación
        for x in range(16):
            t.px(x, 0, R(STEEL, 9)); t.px(x, 1, R(STEEL, 5))
    return t


def compuerta(tipo, a, b):
    t = presa_tesela(tipo, a, b)
    if tipo != 'lado':
        return t
    t.rect(4, 4, 11, 12, R(STEEL, 4))
    for x in range(4, 12):
        t.px(x, 4, R(STEEL, 8)); t.px(x, 12, R(STEEL, 2))
        if x % 2 == 0:
            for y in range(5, 12):
                t.px(x, y, R(STEEL, 6))
    t.vline(3, 3, 13, R(STEEL, 9)); t.vline(12, 3, 13, R(STEEL, 1))
    for y in range(5, 12, 3):
        t.px(3, y, R(STEEL, 11)); t.px(12, y, R(STEEL, 6))
    t.hline(5, 10, 13, R(AGUA, 6)); t.hline(6, 9, 14, R(AGUA, 4))
    return t


AGUA = ramp('#06142a', '#0a2142', '#0f305c', '#154178', '#1d5594', '#286bb0', '#3784c8', '#4f9edb', '#70b8e8', '#9ad2f2', '#c8e9fa')


def presa_ctrl(estado, fr=0):
    t = Tex(); hormigon(t, 574)
    t.rect(2, 2, 13, 13, R(STEEL, 3))
    t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 1))
    t.rect(4, 4, 11, 9, (8, 18, 28, 255))
    if estado != 'off':
        for x in range(4, 12):
            h = 2 + round((math.sin(x * 0.9 + fr * 0.8) + 1) * 1.5) if estado == 'activo' else 2
            for y in range(9 - h, 10):
                t.px(x, y, R(AGUA, 7 if y > 9 - h else 9))
    led(t, 4, 11, {'off': RED, 'formado': AMBER, 'activo': GREEN}[estado], True)
    t.hline(7, 11, 11, R(STEEL, 8))
    return t


def build_presa():
    guardar_teselas('muro_presa_u', ('lado', 'top'), presa_tesela)
    guardar_teselas('compuerta_presa_u', ('lado',), compuerta)
    t = Tex(); hormigon(t, 575); save(t, 'muro_presa_interior')
    tile = lambda tipo, a, b: f'muro_presa_u_{"top" if tipo != "lado" else "lado"}{a}{b}'
    # sueltos
    m = Tex(); hormigon(m, 576)
    m.border(0, 0, 15, 15, R(HORMIGON, 8), R(HORMIGON, 3))
    save(m, 'muro_presa')
    model('muro_presa', {'parent': 'minecraft:block/cube_all', 'textures': {'all': V('muro_presa')}})
    c = compuerta('lado', 3, 3)
    save(c, 'compuerta_presa')
    model('compuerta_presa', {'parent': 'minecraft:block/cube_column', 'textures': {'side': V('compuerta_presa'), 'end': V('muro_presa'),
                                                                                    'particle': V('muro_presa')}})
    parte_bloque('muro_presa', tile, 'muro_presa_interior', 'muro_presa')
    parte_bloque('compuerta_presa', lambda tipo, a, b: f'compuerta_presa_u_lado{a}{b}' if tipo == 'lado' else tile(tipo, a, b),
                 'muro_presa_interior', 'compuerta_presa')
    # controlador
    n = 6
    fr = [presa_ctrl('activo', f) for f in range(n)]
    save(presa_ctrl('off'), 'controlador_presa_off'); save(presa_ctrl('formado'), 'controlador_presa_formado')
    save(strip(fr), 'controlador_presa_activo', anim={'frametime': 3})
    mask = lambda x, y: 4 <= x <= 11 and 4 <= y <= 9 or (y == 11 and 4 <= x <= 5)
    save(anim_glow(fr, mask), 'controlador_presa_activo_brillo', anim={'frametime': 3})
    save(only_glow(presa_ctrl('formado'), mask), 'controlador_presa_formado_brillo')
    for est in ('off', 'formado', 'activo'):
        caras = {f: 'muro_presa' for f in FACES}
        tex = {'particle': V('muro_presa'), 'frente': V('controlador_presa_' + est), 'resto': V('muro_presa')}
        cs = {f: fc('#resto', f) for f in FACES}
        cs['south'] = fc('#frente', 'south')
        els = [box((0, 0, 0), (16, 16, 16), cs)]
        if est != 'off':
            tex['brillo'] = V(f'controlador_presa_{est}_brillo')
            els.append(box((0, 0, 0), (16, 16, 16), {'south': fc('#brillo', 'south', glow=True)}))
        model('controlador_presa_' + est, block_model(tex, els, render_type='minecraft:cutout' if est != 'off' else None))
    v = {}
    for fo in ('false', 'true'):
        for ac in ('false', 'true'):
            est = 'activo' if ac == 'true' and fo == 'true' else ('formado' if fo == 'true' else 'off')
            for f, r in rot_facing().items():
                # el modelo mira al sur (aguas abajo) cuando facing=south
                rr = (r + 180) % 360
                d = {'model': V('controlador_presa_' + est)}
                if rr:
                    d['y'] = rr
                v[f'activa={ac},facing={f},formado={fo}'] = d
    blockstate('controlador_presa', {'variants': v})
    item_model('controlador_presa', {'parent': V('controlador_presa_formado')})


# ====================================================================== máquinas sueltas
def uv_defecto(face, f, t):
    if face == 'down': return [f[0], 16 - t[2], t[0], 16 - f[2]]
    if face == 'up': return [f[0], f[2], t[0], t[2]]
    if face == 'north': return [16 - t[0], 16 - t[1], 16 - f[0], 16 - f[1]]
    if face == 'south': return [f[0], 16 - t[1], t[0], 16 - f[1]]
    if face == 'west': return [f[2], 16 - t[1], t[2], 16 - f[1]]
    return [16 - t[2], 16 - t[1], 16 - f[2], 16 - f[1]]


def arreglar_uv(els):
    """Las piezas que se salen del bloque tendrían UV fuera de 0..16 y cogerían trozos de otras texturas:
    se les pone una UV dentro de la textura del mismo tamaño."""
    for e in els:
        for face, fa in e['faces'].items():
            if 'uv' in fa:
                continue
            uv = uv_defecto(face, e['from'], e['to'])
            if min(uv) < 0 or max(uv) > 16:
                w, h = min(16, abs(uv[2] - uv[0])), min(16, abs(uv[3] - uv[1]))
                fa['uv'] = [0, 0, round(w, 3), round(h, 3)]
    return els


def simple_model(nombre, tex, els, rt=None, parent='minecraft:block/block', display=None):
    arreglar_uv(els)
    t = {k: (v if ':' in v else V(v)) for k, v in tex.items()}
    model(nombre, block_model(t, els, parent=parent, render_type=rt, display=display))


def todas(tex, uvs=None, cull=False, glow=False, solo=None):
    return {f: fc(tex, f if cull else None, uv=(uvs or {}).get(f), glow=glow) for f in (solo or FACES)}


# ---------------------------------------------------------------------- torre solar
def receptor_lado(on, fr=0, seed=600):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    for y in range(3, 13):
        for x in range(3, 13):
            v = (math.sin(x * 1.3 + fr * 0.7) + math.sin(y * 1.1 - fr * 0.5)) * 0.25 + 0.5
            t.px(x, y, R(FIRE, 5 + round(v * 4)) if on else R(STEEL, 1 + (x + y) % 2))
    for x in range(3, 13, 3):
        t.vline(x, 3, 12, R(STEEL, 6))
    t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 2))
    return t


def receptor_top(on, seed=601):
    t = base_panel(STEEL, 4, seed, frame_base=7)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.5:
                t.px(x, y, R(FIRE, 8 - round(d)) if on else R(STEEL, 7 - round(d * 0.6)))
    panel_shadow(t)
    return t


def helio_espejo():
    t = Tex()
    for y in range(16):
        for x in range(16):
            c = R(BLUE, 8 + (1 if (x + y) % 9 < 2 else 0) + (1 if (x - y) % 13 == 0 else 0))
            if x in (0, 15) or y in (0, 15):
                c = R(STEEL, 8)
            t.px(x, y, c)
    for i in range(3, 13, 5):
        t.vline(i, 1, 14, R(STEEL, 7)); t.hline(1, 14, i, R(STEEL, 7))
    return t


def build_solar():
    fr = [receptor_lado(True, f) for f in range(6)]
    maquina('receptor_solar', receptor_lado(False), strip(fr), receptor_top(False), receptor_top(True), fondo(602),
            glow_lado=anim_glow(fr, lambda x, y: 3 <= x <= 12 and 3 <= y <= 12), glow_top=only_glow(receptor_top(True), lambda x, y: dist(x, y) < 5.5),
            anim={'frametime': 3})
    save(helio_espejo(), 'heliostato_espejo')
    b = base_panel(STEEL, 4, 603, frame_base=7); save(b, 'heliostato_base')
    simple_model('heliostato', {'particle': 'heliostato_base', 'b': 'heliostato_base', 'm': 'marco'}, [
        box((3, 0, 3), (13, 2, 13), todas('#b', cull=False)),
        box((6.5, 2, 6.5), (9.5, 8.5, 9.5), todas('#m', {f: [0, 0, 3, 7] for f in FACES})),
        box((5.5, 8, 5.5), (10.5, 9.5, 10.5), todas('#b')),
    ])
    simple_model('heliostato_espejo', {'particle': 'heliostato_espejo', 'e': 'heliostato_espejo', 'm': 'marco'}, [
        box((1, 9.6, 1), (15, 10.4, 15), {'up': fc('#e'), 'down': fc('#m'), 'north': fc('#m', uv=[0, 0, 14, 1]), 'south': fc('#m', uv=[0, 0, 14, 1]),
                                         'east': fc('#m', uv=[0, 0, 14, 1]), 'west': fc('#m', uv=[0, 0, 14, 1])}),
        box((7, 9, 7), (9, 9.6, 9), todas('#m', {f: [0, 0, 2, 1] for f in FACES})),
    ])
    blockstate('heliostato', {'variants': {'activa=false': {'model': V('heliostato')}, 'activa=true': {'model': V('heliostato')}}})
    item_model('heliostato', {'parent': 'minecraft:block/block', 'textures': {'particle': V('heliostato_base'), 'b': V('heliostato_base'),
                                                                               'e': V('heliostato_espejo'), 'm': V('marco')},
                              'elements': [box((3, 0, 3), (13, 2, 13), todas('#b')), box((6.5, 2, 6.5), (9.5, 9, 9.5), todas('#m')),
                                           box((1, 9.6, 1), (15, 10.4, 15), {'up': fc('#e'), 'down': fc('#m'), 'north': fc('#m'), 'south': fc('#m'),
                                                                            'east': fc('#m'), 'west': fc('#m')})]})


# ---------------------------------------------------------------------- aerogenerador
def pintura_blanca(seed=0, lineas=True):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(BLANCO, 5 + (1 if h2(x, y, seed) > 0.85 else 0) - (1 if h2(x, y, seed + 1) > 0.93 else 0)))
    if lineas:
        t.hline(0, 15, 15, R(BLANCO, 3))
    return t


def build_aero():
    save(pintura_blanca(610), 'mastil_aerogenerador')
    simple_model('mastil_aerogenerador', {'particle': 'mastil_aerogenerador', 't': 'mastil_aerogenerador'}, [
        box((5, 0, 4), (11, 16, 12), {f: fc('#t', f if f in ('up', 'down') else None) for f in FACES}),
        box((4, 0, 5), (12, 16, 11), {f: fc('#t') for f in ('east', 'west', 'north', 'south')}),
    ])
    blockstate('mastil_aerogenerador', {'multipart': [{'apply': {'model': V('mastil_aerogenerador')}}]})
    item_model('mastil_aerogenerador', {'parent': V('mastil_aerogenerador')})
    g = pintura_blanca(611, False)
    for x in range(2, 14):
        g.px(x, 12, R(BLANCO, 2))
    for x in range(4, 12, 2):
        g.px(x, 6, R(STEEL, 3)); g.px(x, 7, R(STEEL, 2))
    save(g, 'gondola_aerogenerador')
    luz = Tex(); luz.rect(0, 0, 15, 15, R(RED, 7)); luz.rect(4, 4, 11, 11, R(RED, 9)); save(luz, 'gondola_luz')
    simple_model('gondola_aerogenerador', {'particle': 'gondola_aerogenerador', 'g': 'gondola_aerogenerador', 'l': 'gondola_luz',
                                           'm': 'mastil_aerogenerador'}, [
        box((5, 0, 5), (11, 3, 11), {f: fc('#m', 'down' if f == 'down' else None) for f in FACES}),
        box((3, 3, 0), (13, 12, 15), todas('#g')),
        box((4, 12, 2), (12, 13, 13), todas('#g')),
        box((5, 3.5, 15), (11, 10, 16.5), todas('#g')),
        box((10, 13, 11), (11.5, 14.5, 12.5), todas('#l', glow=True)),
    ], rt='minecraft:cutout')
    blockstate('gondola_aerogenerador', {'variants': {**girar('', 'gondola_aerogenerador', ',activa=false'),
                                                      **girar('', 'gondola_aerogenerador', ',activa=true')}})
    item_model('gondola_aerogenerador', {'parent': V('gondola_aerogenerador')})
    # buje (cono) y aspa (se estira en el juego)
    simple_model('gondola_buje', {'particle': 'gondola_aerogenerador', 'g': 'gondola_aerogenerador'}, [
        box((4.5, 4.5, -3), (11.5, 11.5, 0), todas('#g')),
        box((5.5, 5.5, -5), (10.5, 10.5, -3), todas('#g')),
        box((6.5, 6.5, -6), (9.5, 9.5, -5), todas('#g')),
    ])
    a = Tex()
    for y in range(16):
        for x in range(16):
            a.px(x, y, R(RED, 6) if y < 3 and y != 1 else (R(BLANCO, 6) if y != 1 else R(BLANCO, 7)))
            if x in (0, 15):
                a.px(x, y, shade(a.get(x, y), -0.2))
    save(a, 'gondola_aspa')
    simple_model('gondola_aspa', {'particle': 'gondola_aspa', 'a': 'gondola_aspa'}, [
        box((6.6, 9, -3.8), (9.4, 11, -2.2), todas('#a', {f: [0, 13, 16, 16] for f in FACES})),
        box((7, 11, -3.5), (9, 24, -2.5), {f: fc('#a', uv=([0, 0, 16, 16] if f in ('north', 'south') else [0, 0, 4, 16])) for f in FACES}),
    ])


# ---------------------------------------------------------------------- mesa de colada
def build_mesa():
    t = base_panel(STEEL, 4, 620, frame_base=7); save(t, 'mesa_colada')
    m = Tex()
    for y in range(16):
        for x in range(16):
            m.px(x, y, R(STEEL, 2 + (1 if h2(x, y, 621) > 0.8 else 0)))
    m.border(0, 0, 15, 15, R(STEEL, 1)); save(m, 'mesa_colada_molde')
    simple_model('mesa_colada', {'particle': 'mesa_colada', 't': 'mesa_colada', 'm': 'mesa_colada_molde', 'b': 'marco'}, [
        box((0, 6, 0), (16, 8, 16), {f: fc('#t', 'down' if f == 'down' else None, uv=None if f in ('up', 'down') else [0, 8, 16, 10]) for f in FACES}),
        box((0, 8, 0), (16, 10, 3), todas('#t', {f: [0, 0, 16, 2] for f in ('north', 'south', 'east', 'west')})),
        box((0, 8, 13), (16, 10, 16), todas('#t', {f: [0, 0, 16, 2] for f in ('north', 'south', 'east', 'west')})),
        box((0, 8, 3), (4, 10, 13), todas('#t', {f: [0, 0, 10, 2] for f in ('north', 'south', 'east', 'west')})),
        box((12, 8, 3), (16, 10, 13), todas('#t', {f: [0, 0, 10, 2] for f in ('north', 'south', 'east', 'west')})),
        box((4, 8, 3), (12, 8.01, 13), {'up': fc('#m')}),
        box((1, 0, 1), (3, 6, 3), todas('#b', {f: [0, 0, 2, 6] for f in FACES})),
        box((13, 0, 1), (15, 6, 3), todas('#b', {f: [0, 0, 2, 6] for f in FACES})),
        box((1, 0, 13), (3, 6, 15), todas('#b', {f: [0, 0, 2, 6] for f in FACES})),
        box((13, 0, 13), (15, 6, 15), todas('#b', {f: [0, 0, 2, 6] for f in FACES})),
    ])
    # boquilla que sale de la fundición (la dibuja el juego solo si hay una fundición pegada)
    simple_model('mesa_colada_boquilla', {'particle': 'mesa_colada', 't': 'mesa_colada', 'b': 'marco', 'l': 'carcasa_fundicion'}, [
        box((5, 10, 0), (11, 15, 0.8), todas('#t', {f: [5, 1, 11, 6] for f in FACES})),
        box((6.5, 11, 0.8), (9.5, 11.8, 5), todas('#b', {f: [0, 0, 3, 1] for f in FACES})),
        box((6, 11, 0.8), (6.5, 13, 5), todas('#b', {f: [0, 0, 4, 2] for f in FACES})),
        box((9.5, 11, 0.8), (10, 13, 5), todas('#b', {f: [0, 0, 4, 2] for f in FACES})),
        box((6.5, 10.4, 4.2), (9.5, 11, 5), todas('#b', {f: [0, 0, 3, 1] for f in FACES})),
    ])
    blockstate('mesa_colada', {'variants': {'': {'model': V('mesa_colada')}}})
    item_model('mesa_colada', {'parent': V('mesa_colada')})


# ---------------------------------------------------------------------- acelerador de partículas
def iman_lado(seed=630):
    t = base_panel(NAVY, 3, seed, frame_base=7)
    for y in range(3, 13):
        p = (y - 3 + 0.5) / 10
        cyl = math.cos((p - 0.35) * math.pi * 0.9)
        for x in range(3, 13):
            t.px(x, y, R(COPPER, round(3 + cyl * 4) + (1 if x % 2 else 0)))
    t.hline(3, 12, 7, R(STEEL, 3)); t.hline(3, 12, 8, R(STEEL, 5))
    panel_shadow(t)
    return t


def iman_puerto(on, seed=631):
    t = base_panel(NAVY, 4, seed, frame_base=7)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.5:
                t.px(x, y, R(STEEL, 9 if d > 4.6 else 3))
            if d < 3.6:
                t.px(x, y, R(BLUE, 9 if on and d < 1.8 else (6 if on else 2)))
    panel_shadow(t)
    return t


def iman_top(conex, on, seed=632):
    """conex: conjunto de lados ('n','s','e','w') por donde pasa el tubo; vista desde arriba (arriba = norte)."""
    t = base_panel(NAVY, 3, seed, frame_base=7)
    c = R(BLUE, 8) if on else R(STEEL, 6)
    bord = R(STEEL, 9)
    pts = set()
    for k in conex:
        if k == 'n': pts |= {(x, y) for x in range(6, 10) for y in range(0, 10)}
        if k == 's': pts |= {(x, y) for x in range(6, 10) for y in range(6, 16)}
        if k == 'e': pts |= {(x, y) for x in range(6, 16) for y in range(6, 10)}
        if k == 'w': pts |= {(x, y) for x in range(0, 10) for y in range(6, 10)}
    for (x, y) in pts:
        borde = any((x + dx, y + dy) not in pts and 0 <= x + dx < 16 and 0 <= y + dy < 16 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        t.px(x, y, bord if borde else c)
    if not conex:
        for y in range(4, 12):
            for x in range(4, 12):
                t.px(x, y, R(COPPER, 5 + (x + y) % 2))
    return t


FORMAS = {'suelto': '', 'x': 'ew', 'z': 'ns', 'ne': 'ne', 'nw': 'nw', 'se': 'se', 'sw': 'sw'}


def build_acelerador():
    save(iman_lado(), 'iman_acelerador_lado')
    for on in (False, True):
        s = '_on' if on else ''
        save(iman_puerto(on), 'iman_acelerador_puerto' + s)
        if on:
            save(only_glow(iman_puerto(True), lambda x, y: dist(x, y) < 3.6), 'iman_acelerador_puerto_brillo')
    save(fondo(633), 'iman_acelerador_bottom')
    v = {}
    for forma, conex in FORMAS.items():
        for on in (False, True):
            s = '_on' if on else ''
            n = f'iman_acelerador_{forma}{s}'
            save(iman_top(conex, on), f'iman_acelerador_top_{forma}{s}')
            dirs = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west'}
            caras = {f: 'iman_acelerador_lado' for f in LADOS}
            ov = {}
            for k in conex:
                caras[dirs[k]] = 'iman_acelerador_puerto' + s
                if on:
                    ov[dirs[k]] = 'iman_acelerador_puerto_brillo'
            caras['up'] = f'iman_acelerador_top_{forma}{s}'; caras['down'] = 'iman_acelerador_bottom'
            if on and conex:
                save(only_glow(iman_top(conex, True), lambda x, y: iman_top(conex, True).get(x, y) == R(BLUE, 8)), f'iman_acelerador_top_{forma}_brillo')
                ov['up'] = f'iman_acelerador_top_{forma}_brillo'
            framed_model(n, caras, overlays=ov or None)
            v[f'activa={"true" if on else "false"},forma={forma}'] = {'model': V(n)}
    blockstate('iman_acelerador', {'variants': v})
    item_model('iman_acelerador', {'parent': V('iman_acelerador_x')})
    # inyector
    def iny_lado(on, fr=0, seed=634):
        t = base_panel(PURPLE, 3, seed, frame_base=7)
        for y in range(16):
            for x in range(16):
                d = dist(x, y)
                if d < 5:
                    a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + fr * 0.6
                    t.px(x, y, R(PURPLE, (8 if math.sin(a * 3) > 0 else 6) if on else 3) if d > 1.8 else R(PURPLE, 10 if on else 4))
                if 5 <= d < 6:
                    t.px(x, y, R(STEEL, 8))
        panel_shadow(t)
        return t
    fr = [iny_lado(True, f) for f in range(6)]
    maquina('inyector_acelerador', iny_lado(False), strip(fr), iman_puerto(False), iman_puerto(True), fondo(635),
            glow_lado=anim_glow(fr, lambda x, y: dist(x, y) < 5), glow_top=only_glow(iman_puerto(True), lambda x, y: dist(x, y) < 3.6),
            anim={'frametime': 2})


# ---------------------------------------------------------------------- bobina Tesla gigante
def build_tesla():
    def base_lado(on, seed=640):
        t = base_panel(STEEL, 3, seed, frame_base=7)
        for y in range(4, 12):
            for x in range(4, 12):
                t.px(x, y, R(COPPER, 5 + (1 if y % 2 else -1)))
        t.border(3, 3, 12, 12, R(STEEL, 8), R(STEEL, 1))
        hazard_band(t, 2, 13, 13, 13)
        led(t, 4, 2, PURPLE, on)
        return t
    def base_top(on, seed=641):
        t = base_panel(STEEL, 4, seed, frame_base=7)
        for y in range(16):
            for x in range(16):
                d = dist(x, y)
                if d < 5:
                    t.px(x, y, R(CERAM, 6 - round(d)) if d > 2 else R(COPPER, 8 if on else 6))
        return t
    maquina('bobina_tesla_gigante', base_lado(False), base_lado(True), base_top(False), base_top(True), fondo(642),
            glow_lado=only_glow(base_lado(True), lambda x, y: y == 2 and 4 <= x <= 5))
    # espira: cilindro de cobre bobinado
    def espira(on, fr=0):
        t = Tex()
        for y in range(16):
            for x in range(16):
                p = (x + 0.5) / 16
                cyl = math.cos((p - 0.4) * math.pi * 0.95)
                k = round(2 + cyl * 5) + (1 if y % 2 == 0 else -1)
                t.px(x, y, R(COPPER, k))
                if on and y % 2 == 1 and (x + fr * 3 + y * 5) % 11 == 0:
                    t.px(x, y, R(PURPLE, 9))
        return t
    save(espira(False), 'espira_tesla')
    fr = [espira(True, f) for f in range(4)]
    save(strip(fr), 'espira_tesla_on', anim={'frametime': 2})
    save(anim_glow(fr, lambda x, y: True), 'espira_tesla_on_brillo', anim={'frametime': 2})
    tapa = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            tapa.px(x, y, R(CERAM, 4) if d < 3 else R(COPPER, 5 + (round(d) % 2)))
    save(tapa, 'espira_tesla_tapa')
    for on in (False, True):
        s = '_on' if on else ''
        els = [box((3, 0, 3), (13, 16, 13), {f: fc('#t' if f not in ('up', 'down') else '#c', f if f in ('up', 'down') else None,
                                                    uv=[3, 0, 13, 16] if f not in ('up', 'down') else [3, 3, 13, 13]) for f in FACES})]
        tex = {'particle': 'espira_tesla', 't': 'espira_tesla' + s, 'c': 'espira_tesla_tapa'}
        if on:
            tex['g'] = 'espira_tesla_on_brillo'
            els.append(box((2.95, 0, 2.95), (13.05, 16, 13.05), {f: fc('#g', uv=[3, 0, 13, 16], glow=True) for f in LADOS}))
        simple_model('espira_tesla' + s, tex, els, rt='minecraft:cutout')
    blockstate('espira_tesla', {'variants': {'activa=false': {'model': V('espira_tesla')}, 'activa=true': {'model': V('espira_tesla_on')}}})
    item_model('espira_tesla', {'parent': V('espira_tesla')})
    # toroide: anillo de aluminio pulido
    def alu(on, fr=0):
        t = Tex()
        for y in range(16):
            for x in range(16):
                p = (y + 0.5) / 16
                cyl = math.cos((p - 0.35) * math.pi * 0.95)
                t.px(x, y, R(STEEL, round(5 + cyl * 7)))
                if on and (x * 3 + y * 7 + fr * 5) % 23 == 0:
                    t.px(x, y, R(PURPLE, 10))
        return t
    save(alu(False), 'toroide_tesla')
    fr = [alu(True, f) for f in range(4)]
    save(strip(fr), 'toroide_tesla_on', anim={'frametime': 2})
    save(anim_glow(fr, lambda x, y: fr[0].get(x, y)[0] > 0), 'toroide_tesla_on_brillo', anim={'frametime': 2})
    for on in (False, True):
        s = '_on' if on else ''
        tex = {'particle': 'toroide_tesla', 't': 'toroide_tesla' + s}
        els = [
            box((0, 4, 3), (16, 12, 13), todas('#t', {f: [0, 4, 16, 12] for f in LADOS})),
            box((3, 4, 0), (13, 12, 16), todas('#t', {f: [0, 4, 16, 12] for f in LADOS})),
            box((1, 3, 1), (15, 13, 15), todas('#t', {f: [0, 3, 16, 13] for f in LADOS})),
            box((5, 13, 5), (11, 14, 11), todas('#t')),
        ]
        simple_model('toroide_tesla' + s, tex, els)
    blockstate('toroide_tesla', {'variants': {'activa=false': {'model': V('toroide_tesla')}, 'activa=true': {'model': V('toroide_tesla_on')}}})
    item_model('toroide_tesla', {'parent': V('toroide_tesla')})


# ---------------------------------------------------------------------- cúpula de fuerza
def build_cupula():
    def lado(on, fr=0, seed=650):
        t = base_panel(STEEL, 3, seed, frame_base=7)
        for y in range(3, 13):
            for x in range(4, 12):
                hexa = ((x + (y // 3) * 2) % 4 == 0) or (y % 3 == 0)
                t.px(x, y, R(BLUE, (7 + (1 if (y + fr) % 6 < 2 else 0)) if on and not hexa else (3 if not hexa else 5)))
        t.border(3, 2, 12, 13, R(STEEL, 9), R(STEEL, 1))
        return t
    def top(on, seed=651):
        t = base_panel(STEEL, 4, seed, frame_base=7)
        for y in range(16):
            for x in range(16):
                d = dist(x, y)
                if d < 5.5:
                    t.px(x, y, R(STEEL, 9) if d > 4.7 else R(CYAN, (10 - round(d)) if on else 3))
        return t
    fr = [lado(True, f) for f in range(6)]
    maquina('generador_cupula', lado(False), strip(fr), top(False), top(True), fondo(652),
            glow_lado=anim_glow(fr, lambda x, y: 4 <= x <= 11 and 3 <= y <= 12), glow_top=only_glow(top(True), lambda x, y: dist(x, y) < 4.7),
            anim={'frametime': 3})
    a = base_panel(STEEL, 3, 653, frame_base=7)
    for y in range(16):
        for x in range(16):
            d = abs(x + 0.5 - 8) + abs(y + 0.5 - 8)
            if d < 6:
                a.px(x, y, R(CYAN, 9 - round(d)))
    panel_shadow(a)
    save(a, 'amplificador_cupula')
    save(only_glow(a, lambda x, y: abs(x + 0.5 - 8) + abs(y + 0.5 - 8) < 6), 'amplificador_cupula_brillo')
    framed_model('amplificador_cupula', {f: 'amplificador_cupula' for f in list(LADOS) + ['up', 'down']},
                 overlays={f: 'amplificador_cupula_brillo' for f in list(LADOS) + ['up', 'down']})
    blockstate('amplificador_cupula', {'variants': {'': {'model': V('amplificador_cupula')}}})
    item_model('amplificador_cupula', {'parent': V('amplificador_cupula')})
    # textura de la esfera (hexágonos)
    t = Tex(32, 32)
    for y in range(32):
        for x in range(32):
            # rejilla hexagonal aproximada
            fila = y // 8
            xx = (x + (4 if fila % 2 else 0)) % 8
            yy = y % 8
            linea = yy == 0 or (xx == 0 and yy < 8)
            al = 200 if linea else 50 + round(h2(x // 8, fila, 654) * 40)
            t.px(x, y, (230, 245, 255, al))
    p = f'{OUT}/textures/entity/cupula.png'
    t.img().save(p)


# ---------------------------------------------------------------------- petróleo
def build_petroleo():
    b = base_panel(STEEL, 4, 660, frame_base=7); save(b, 'bomba_petroleo_base')
    neg = Tex()
    for y in range(16):
        for x in range(16):
            neg.px(x, y, R(RUBBER, 4 + (1 if h2(x, y, 661) > 0.85 else 0)))
    neg.hline(0, 15, 0, R(RUBBER, 7))
    save(neg, 'bomba_petroleo_pintura')
    ama = Tex()
    for y in range(16):
        for x in range(16):
            ama.px(x, y, R(HAZ, 4 + (1 if h2(x, y, 662) > 0.85 else 0)))
    save(ama, 'bomba_petroleo_amarillo')
    tx = {'particle': 'bomba_petroleo_base', 'b': 'bomba_petroleo_base', 'n': 'bomba_petroleo_pintura', 'a': 'bomba_petroleo_amarillo',
          'm': 'marco'}
    els = [
        box((1, 0, 1), (15, 1.5, 15), todas('#b', cull=False)),
        # caballete en A
        box((4.5, 1.5, 7), (5.5, 13, 9), todas('#a', {f: [0, 0, 1, 11] for f in FACES})),
        box((10.5, 1.5, 7), (11.5, 13, 9), todas('#a', {f: [0, 0, 1, 11] for f in FACES})),
        box((5, 12.5, 7.5), (11, 13.5, 8.5), todas('#a')),
        # reductora y motor atrás
        box((4, 1.5, 11), (12, 7, 15), todas('#n')),
        box((5, 7, 12), (11, 8, 14), todas('#m')),
        # cabeza de pozo y varilla
        box((6.5, 1.5, 1.5), (9.5, 4, 4.5), todas('#m')),
        box((7.6, 4, 2.6), (8.4, 9, 3.4), todas('#m', {f: [0, 0, 1, 5] for f in FACES})),
    ]
    simple_model('bomba_petroleo', tx, els)
    simple_model('bomba_petroleo_balancin', tx, [
        box((7, 13, 0), (9, 15, 18), todas('#n')),
        box((6.5, 8.5, -1), (9.5, 16, 2), todas('#n')),
        box((6, 10, 15), (10, 14, 19), todas('#a')),
        box((6.8, 13.3, 7), (9.2, 14.7, 9), todas('#m')),
    ])
    blockstate('bomba_petroleo', {'variants': {**girar('', 'bomba_petroleo', ',activa=false'), **girar('', 'bomba_petroleo', ',activa=true')}})
    item_model('bomba_petroleo', {'parent': 'minecraft:block/block', 'textures': {k: V(v) for k, v in tx.items()},
                                  'elements': arreglar_uv(els + [box((7, 13, 0), (9, 15, 18), todas('#n')), box((6.5, 8.5, -1), (9.5, 16, 2), todas('#n')),
                                                                 box((6, 10, 15), (10, 14, 19), todas('#a'))])})

    # torre de destilación (base) y secciones
    def dest_lado(on, fr=0, seed=663):
        t = base_panel(STEEL, 3, seed, frame_base=7)
        for y in range(3, 9):
            for x in range(3, 13):
                t.px(x, y, R(STEEL, 5 + (1 if x % 3 == 0 else 0)))
        t.hline(3, 12, 9, R(STEEL, 1))
        for x in range(4, 12):
            for y in range(10, 13):
                fl = on and (math.sin(x * 1.7 + fr * 1.3 + y) > -0.2)
                t.px(x, y, R(FIRE, 6 + (12 - y) + (1 if fl else 0)) if on else R(STEEL, 1))
        led(t, 11, 4, GREEN, on)
        return t
    def dest_top(seed=664):
        t = base_panel(STEEL, 4, seed, frame_base=7)
        for y in range(16):
            for x in range(16):
                d = dist(x, y)
                if d < 5.5:
                    t.px(x, y, R(STEEL, 8 if d > 4.6 else 3))
        return t
    fr = [dest_lado(True, f) for f in range(4)]
    maquina('torre_destilacion', dest_lado(False), strip(fr), dest_top(), dest_top(), fondo(665),
            glow_lado=anim_glow(fr, lambda x, y: 4 <= x <= 11 and 10 <= y <= 12 or (y == 4 and 11 <= x <= 12)), anim={'frametime': 2})

    def columna(tramo):
        t = Tex()
        for y in range(16):
            for x in range(16):
                p = (x + 0.5) / 16
                cyl = math.cos((p - 0.38) * math.pi * 0.95)
                t.px(x, y, R(STEEL, round(3 + cyl * 5)))
        # soldaduras de los platos (cada medio bloque)
        for y in (7, 15):
            if tramo == 0 or not (tramo == 3 and y == 15 and False):
                t.hline(0, 15, y, R(STEEL, 2))
        # bridas arriba y abajo según el tramo
        if tramo in (0, 1):
            t.hline(0, 15, 15, R(STEEL, 9)); t.hline(0, 15, 14, R(STEEL, 6))
        if tramo in (0, 3):
            t.hline(0, 15, 0, R(STEEL, 10)); t.hline(0, 15, 1, R(STEEL, 6))
        # escalera de mano
        for y in range(16):
            t.px(11, y, R(HAZ, 4)); t.px(14, y, R(HAZ, 4))
            if y % 3 == 0:
                t.hline(11, 14, y, R(HAZ, 5))
        if tramo == 2:
            t.rect(3, 9, 6, 12, R(STEEL, 8)); t.px(4, 10, R(GREEN, 8)); t.px(5, 10, R(STEEL, 2))
        return t
    tapa = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            tapa.px(x, y, R(STEEL, 9 - round(d * 0.8)) if d < 7 else R(STEEL, 3))
    save(tapa, 'seccion_destilacion_tapa')
    v = {}
    for tramo in range(4):
        n = f'seccion_destilacion_{tramo}'
        save(columna(tramo), n)
        caras = {}
        for f in FACES:
            if f in ('up', 'down'):
                abierta = (f == 'up' and tramo in (1, 2)) or (f == 'down' and tramo in (2, 3))
                caras[f] = fc('#c', f, uv=[2, 2, 14, 14])
            else:
                caras[f] = fc('#t', uv=[2, 0, 14, 16])
        els = [box((2, 0, 2), (14, 16, 14), caras)]
        if tramo in (0, 3):
            els.append(box((4, 16, 4), (12, 17.5, 12), todas('#c', {f: [4, 0, 12, 1.5] for f in LADOS})))
        simple_model(n, {'particle': n, 't': n, 'c': 'seccion_destilacion_tapa'}, els)
        v[f'tramo={tramo}'] = {'model': V(n)}
    blockstate('seccion_destilacion', {'variants': v})
    item_model('seccion_destilacion', {'parent': V('seccion_destilacion_0')})

    # generador de gasolina
    def gas_lado(on, fr=0, seed=666):
        t = base_panel(STEEL, 4, seed, frame_base=7)
        for y in range(3, 10):
            for x in range(3, 13):
                t.px(x, y, R(RED, 4 + (1 if y == 3 else 0)))
        t.border(3, 3, 12, 9, R(RED, 7), R(RED, 2))
        for i, x in enumerate(range(5, 12, 3)):
            up = on and ((fr + i) % 2 == 0)
            t.rect(x, 10 if up else 11, x + 1, 12, R(STEEL, 8))
        for x in range(4, 12):
            t.px(x, 6, R(GASOL, 7 if on else 3))
        led(t, 10, 4, AMBER, on)
        return t
    def gas_top(on, seed=667):
        t = base_panel(STEEL, 4, seed, frame_base=7)
        round_grille(t, 8, 8, 5, STEEL, rim=RED, seed=seed)
        if on:
            t.px(8, 8, R(FIRE, 9))
        return t
    fr = [gas_lado(True, f) for f in range(4)]
    maquina('generador_gasolina', gas_lado(False), strip(fr), gas_top(False), gas_top(True), fondo(668),
            glow_lado=anim_glow(fr, lambda x, y: (y == 6 and 4 <= x <= 11) or (y == 4 and 10 <= x <= 11)), anim={'frametime': 2})


# ---------------------------------------------------------------------- proyector de planos
def build_proyector():
    t = base_panel(STEEL, 4, 670, frame_base=7); save(t, 'proyector_planos')
    l = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            l.px(x, y, R(STEEL, 8) if d > 6 else R(CYAN, 11 - round(d * 1.2)))
    save(l, 'proyector_lente')
    tx = {'particle': 'proyector_planos', 'b': 'proyector_planos', 'l': 'proyector_lente', 'm': 'marco'}
    els = [
        box((2, 0, 2), (14, 3, 14), todas('#b', cull=False)),
        box((4, 3, 4), (12, 7, 12), todas('#b')),
        box((6, 7, 6), (10, 9, 10), todas('#m')),
        box((5, 4, 2), (11, 8, 4), {**todas('#m'), 'north': fc('#l', glow=True)}),
    ]
    simple_model('proyector_planos', tx, els, rt='minecraft:cutout')
    blockstate('proyector_planos', {'variants': girar('', 'proyector_planos')})
    item_model('proyector_planos', {'parent': V('proyector_planos')})


# ---------------------------------------------------------------------- líquidos y objetos
def build_liquidos():
    for nombre, ramp_, base, al in (('metal_fundido', None, 0, 255), ('petroleo', PETRO, 2, 245), ('gasolina', GASOL, 4, 200)):
        quieto, fluye = [], []
        for f in range(16):
            a, b = Tex(), Tex()
            for y in range(16):
                for x in range(16):
                    v = (math.sin((x + f * 0.5) * 0.6) + math.sin((y - f * 0.3) * 0.8 + x * 0.25)) * 0.25 + 0.5
                    v = v * 0.7 + h2(x, y, f // 4) * 0.3
                    yy = (y - f) % 16
                    w = (math.sin(x * 0.7 + yy * 0.4) * 0.5 + 0.5) * 0.7 + h2(x, yy, 5) * 0.3
                    if ramp_ is None:
                        g1, g2 = 120 + round(v ** 1.6 * 135), 120 + round(w ** 1.6 * 135)
                        if h2(x, y, f // 3 + 40) > 0.94: g1 = 255
                        if h2(x, yy, 41) > 0.94: g2 = 255
                        a.px(x, y, (g1, g1, g1, 255)); b.px(x, y, (g2, g2, g2, 255))
                    else:
                        a.px(x, y, (*R(ramp_, base + round(v * 3))[:3], al)); b.px(x, y, (*R(ramp_, base + round(w * 3))[:3], al))
            quieto.append(a); fluye.append(b)
        save(strip(quieto), nombre + '_quieto', anim={'frametime': 3})
        save(strip(fluye), nombre + '_fluyendo', anim={'frametime': 1})


ANTIMATERIA = ["................",
               "......kkkk......",
               "....kk....kk....",
               "...k..pPPp..k...",
               "..k..pPWWPp..k..",
               "..k.pPWWWWPp.k..",
               ".k..PWWWWWWP..k.",
               ".k..PWWWWWWP..k.",
               ".k..PWWWWWWP..k.",
               "..k.pPWWWWPp.k..",
               "..k..pPWWPp..k..",
               "...k..pPPp..k...",
               "....kk....kk....",
               "......kkkk......",
               "................",
               "................"]

PLASTICO = ["................",
            "................",
            "................",
            "...wwwwwwwwww...",
            "..wWWWWWWWWWWw..",
            "..wWHHHHHHHHWw..",
            "..wWWWWWWWWWWw..",
            "..wWWWWWWWWWWw..",
            "..wWWWWWWWWWWw..",
            "..wWWWWWWWWWWw..",
            "..wwWWWWWWWWww..",
            "...wwwwwwwwww...",
            "................",
            "................",
            "................",
            "................"]


def build_items():
    pal = dict(PAL)
    pal.update({'k': R(PURPLE, 7), 'p': R(PURPLE, 6), 'P': R(PURPLE, 8), 'W': R(PURPLE, 10)})
    save(icono(ANTIMATERIA, pal), 'antimateria', 'item')
    item_model('antimateria', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/antimateria'}})
    pal2 = dict(PAL)
    pal2.update({'w': R(CERAM, 4), 'W': R(CERAM, 6), 'H': R(CERAM, 7)})
    save(icono(PLASTICO, pal2), 'plastico', 'item')
    item_model('plastico', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/plastico'}})


def build():
    build_reactor(); build_bateria(); build_fundicion(); build_presa(); build_solar(); build_aero(); build_mesa()
    build_acelerador(); build_tesla(); build_cupula(); build_petroleo(); build_proyector(); build_liquidos(); build_items()


if __name__ == '__main__':
    build()

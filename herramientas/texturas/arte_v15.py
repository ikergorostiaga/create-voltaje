"""Texturas y modelos de la v0.15.0: fisión, cohetes, coche y más.

Reactor de fisión (textura unida como los multibloques de la v0.14), uranio y residuos, barras de
combustible y de control, plataforma de lanzamiento (textura unida 3x3) y cohete, antena de satélite,
coche eléctrico y poste de carga, impresora 3D, superordenador, controlador lógico, traje antirradiación
y los objetos nuevos (cañón de riel en 3D).
    python3 arte_v15.py
"""
from px import *
from geo import *
from arte_kin import base_panel
from arte_maq import V, framed_model, only_glow, anim_glow, cylx
from arte_granja import maquina, fondo, led, blockstate, LADOS
from arte_items import from_ascii, outline
from arte_v10 import roca, STONE, DEEP
from arte_nuevo import caja_uv
from arte_v11 import dist, icono, PAL, girar
from arte_v14 import (parte_bloque, tesela, guardar_teselas, trocear, c3, grande, cepillado, simple_model, todas,
                      HORMIGON, BLANCO)
import json, math, os

URANIO = ramp('#06170a', '#0b2a10', '#114218', '#185c20', '#20782a', '#2b9634', '#3cb43f', '#5ad04e', '#84e66a',
              '#b4f594', '#e0ffc8', '#f6fff0')
AMARILLO = ramp('#2d2002', '#4f3804', '#7a5707', '#a5780b', '#cc9810', '#e8b51c', '#f6cd3a', '#fde16c', '#fff0a8', '#fffbe0')
PINTURA = ramp('#061423', '#0a2238', '#0f3352', '#15466e', '#1c5b8c', '#2672aa', '#348bc4', '#4ea5d8', '#76c0e8', '#a8dcf4')
NEGRO = (14, 14, 16, 255)


# ====================================================================== ayudas
def trebol(t, cx, cy, r, fondo_c, simbolo_c, borde=None):
    """El símbolo de radiación (tres aspas y un punto) en un círculo de radio r."""
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            d = math.hypot(dx, dy)
            if d > r:
                continue
            a = (math.degrees(math.atan2(-dy, dx)) + 360) % 360
            aspa = (a - 90 + 30) % 120 < 60
            c = fondo_c
            if d < r * 0.2:
                c = simbolo_c
            elif r * 0.3 < d < r * 0.86 and aspa:
                c = simbolo_c
            if borde and d > r - 0.9:
                c = borde
            t.px(x, y, c)


def peligro(t, x0, y0, x1, y1, ancho=2, k1=5, k2=None):
    """Franja amarilla y negra en diagonal."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            t.px(x, y, R(HAZ, k1) if ((x + y) // ancho) % 2 == 0 else (k2 or NEGRO))


def textura_brillo(t, mask):
    g = Tex(t.w, t.h)
    for y in range(t.h):
        for x in range(t.w):
            if mask(x, y) and t.a[y, x, 3] > 0:
                g.a[y, x] = t.a[y, x]
    return g


def es_verde(img):
    def m(x, y):
        c = img.get(x, y)
        return c[3] > 0 and c[1] > c[0] + 50 and c[1] > c[2] + 40 and c[1] > 120
    return m


# ====================================================================== uranio y residuos
MOTAS = [(2, 3, 3), (10, 2, 2), (12, 8, 3), (3, 11, 2), (7, 7, 3), (11, 13, 2), (6, 1, 2), (1, 7, 2)]


def mineral_uranio(ramp_, seed, capas):
    t = roca(ramp_, seed, capas)
    g = Tex()
    for (x, y, s) in MOTAS:
        pts = [(x, y), (x + 1, y), (x, y + 1)] + ([(x + 1, y + 1), (x + 2, y + 1)] if s >= 3 else [])
        for (px_, py_) in pts:
            t.px(px_ + 1, py_ + 1, R(ramp_, 0))
        for i, (px_, py_) in enumerate(pts):
            c = R(URANIO, 8 if i == 0 else (6 if i % 2 else 7))
            t.px(px_, py_, c); g.px(px_, py_, c)
        t.px(x, y, R(URANIO, 10)); g.px(x, y, R(URANIO, 10))
    return t, g


def build_minerales():
    for nombre, rmp, seed, capas in (('mineral_uranio', STONE, 150, False), ('mineral_uranio_profundo', DEEP, 151, True)):
        t, g = mineral_uranio(rmp, seed, capas)
        save(t, nombre); save(g, nombre + '_brillo')
        els = [box((0, 0, 0), (16, 16, 16), {f: fc('#all', f) for f in FACES}),
               box((0, 0, 0), (16, 16, 16), {f: fc('#g', f, glow=True) for f in FACES})]
        model(nombre, block_model({'particle': V(nombre), 'all': V(nombre), 'g': V(nombre + '_brillo')}, els,
                                  render_type='minecraft:cutout'))
        blockstate(nombre, {'variants': {'': {'model': f'voltaje:block/{nombre}'}}})
        item_model(nombre, {'parent': f'voltaje:block/{nombre}'})


def residuos_lado(fr=0):
    t = base_panel(STEEL, 3, 700, frame_base=6)
    # bidón con una ventanilla de lodo verde que burbujea
    t.border(3, 2, 12, 13, R(STEEL, 8), R(STEEL, 1))
    for y in range(3, 13):
        for x in range(4, 12):
            t.px(x, y, R(STEEL, 4 + round(cylx(x, 4, 11, amp=1.5))))
    for y in (5, 10):
        t.hline(4, 11, y, R(STEEL, 2))
    for y in range(6, 10):
        for x in range(5, 11):
            v = 0.5 + 0.5 * math.sin(x * 1.4 + y * 0.9 + fr * 0.8)
            t.px(x, y, R(URANIO, 5 + round(v * 3)))
    t.px(6 + fr % 4, 9 - (fr // 2) % 3, R(URANIO, 10))
    trebol(t, 8, 3.5, 1.6, R(HAZ, 5), NEGRO)
    return t


def residuos_top(fr=0):
    t = base_panel(STEEL, 3, 701, frame_base=6)
    for y in range(3, 13):
        for x in range(3, 13):
            d = dist(x, y)
            if d < 5:
                v = 0.5 + 0.5 * math.sin(d * 1.6 - fr * 0.9)
                t.px(x, y, R(URANIO, 4 + round(v * 4)))
            elif d < 6:
                t.px(x, y, R(STEEL, 8))
    for x in range(3, 13, 2):
        t.px(x, 8, R(STEEL, 3))
    return t


def build_residuos():
    n = 8
    lados = [residuos_lado(f) for f in range(n)]
    tops = [residuos_top(f) for f in range(n)]
    save(strip(lados), 'bloque_residuos_lado', anim={'frametime': 3})
    save(strip(tops), 'bloque_residuos_top', anim={'frametime': 3})
    save(anim_glow(lados, lambda x, y: 5 <= x <= 10 and 6 <= y <= 9), 'bloque_residuos_lado_brillo', anim={'frametime': 3})
    save(anim_glow(tops, lambda x, y: dist(x, y) < 5), 'bloque_residuos_top_brillo', anim={'frametime': 3})
    save(fondo(702, 3), 'bloque_residuos_bottom')
    caras = {f: 'bloque_residuos_lado' for f in LADOS}
    caras.update({'up': 'bloque_residuos_top', 'down': 'bloque_residuos_bottom', 'particle': 'bloque_residuos_lado'})
    ov = {f: 'bloque_residuos_lado_brillo' for f in LADOS}
    ov['up'] = 'bloque_residuos_top_brillo'
    framed_model('bloque_residuos', caras, overlays=ov)
    blockstate('bloque_residuos', {'variants': {'': {'model': 'voltaje:block/bloque_residuos'}}})
    item_model('bloque_residuos', {'parent': 'voltaje:block/bloque_residuos'})


# ====================================================================== reactor de fisión
def fision_lado(cristal=False):
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 3, seed=710)
        # chapas atornilladas
        for (x0, y0, x1, y1) in ((5, 5, 22, 14), (25, 5, 42, 14), (5, 33, 22, 42), (25, 33, 42, 42)):
            t.border(x0, y0, x1, y1, R(STEEL, 6), R(STEEL, 1))
            for (x, y) in ((x0 + 2, y0 + 2), (x1 - 2, y0 + 2), (x0 + 2, y1 - 2), (x1 - 2, y1 - 2)):
                t.px(x, y, R(STEEL, 9))
        # franjas de peligro arriba y abajo de la mirilla
        peligro(t, 4, 16, 43, 18, ancho=3)
        peligro(t, 4, 29, 43, 31, ancho=3)
        # luces verdes a los lados
        for x in (7, 40):
            for y in (22, 23, 24, 25):
                t.px(x, y, R(URANIO, 8 if y in (23, 24) else 6))
            t.px(x - 1, 21, R(STEEL, 1)); t.px(x + 1, 26, R(STEEL, 8))
        # mirilla redonda con el símbolo
        for y in range(48):
            for x in range(48):
                d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                if 9.5 < d < 12.5:
                    t.px(x, y, R(STEEL, 8 if d < 10.5 else (6 if d < 11.5 else 2)))
                elif d <= 9.5:
                    if cristal:
                        t.px(x, y, CLEAR)
                    else:
                        t.px(x, y, R(HAZ, 5) if d > 1 else NEGRO)
        if not cristal:
            trebol(t, 24, 24, 9.5, R(HAZ, 5), NEGRO)
        for k in range(8):
            a = k * math.pi / 4 + math.pi / 8
            t.px(int(24 + math.cos(a) * 11), int(24 + math.sin(a) * 11), R(STEEL, 11))
        if cristal:
            # vidrio plomado, un poco verde, con reflejos
            for y in range(48):
                for x in range(48):
                    d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                    if 9.5 < d < 12.5:
                        continue
                    if 4 <= x <= 43 and 4 <= y <= 43:
                        c = R(URANIO, 3); al = 70
                        if (x - y) % 24 in (3, 4) or (x - y) % 24 == 15:
                            c = R(URANIO, 9); al = 120
                        t.a[y, x] = (*c[:3], al)
    return grande(fondo_, STEEL, 7, 4, seed=711)


def fision_top(cristal=False):
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 3, seed=712)
        # tapas de las barras: 3x3 escotillas redondas con luz verde
        for cy in (12, 24, 36):
            for cx in (12, 24, 36):
                for y in range(cy - 5, cy + 5):
                    for x in range(cx - 5, cx + 5):
                        d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                        if d < 4.6:
                            if cristal:
                                c = R(URANIO, 3)
                                t.a[y, x] = (*c[:3], 70)
                            else:
                                t.px(x, y, R(STEEL, 7 if d > 3.6 else 5))
                                if d < 1.6:
                                    t.px(x, y, R(URANIO, 8))
                        elif d < 5.2:
                            t.px(x, y, R(STEEL, 1))
        if cristal:
            for y in range(4, 44):
                for x in range(4, 44):
                    if t.a[y, x, 3] == 255 and (x - y) % 24 in (3, 4):
                        c = R(URANIO, 9)
                        t.a[y, x] = (*c[:3], 120)
    return grande(fondo_, STEEL, 7, 4, seed=713)


def fision_bottom():
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 2, seed=714)
        for i in range(4, 44):
            for j in (15, 16, 31, 32):
                t.px(i, j, R(STEEL, 1 if j in (15, 31) else 4)); t.px(j, i, R(STEEL, 1 if j in (15, 31) else 4))
    return grande(fondo_, STEEL, 6, 4, seed=715)


def fision_interior():
    t = Tex()
    cepillado(t, 0, 0, 15, 15, STEEL, 2, seed=716)
    t.border(0, 0, 15, 15, R(STEEL, 1))
    return t


def fision_pantalla(estado, fr=0):
    """La pantalla del controlador: 10x10 píxeles (de 3 a 12)."""
    t = Tex()
    for y in range(3, 13):
        for x in range(3, 13):
            t.px(x, y, (8, 18, 10, 255))
    if estado == 'off':
        t.px(4, 4, R(RED, 4))
        return t
    # barras de temperatura y potencia
    for i, x in enumerate((4, 6, 8, 10)):
        alto = 3 + round((math.sin(fr * 0.7 + i * 1.3) * 0.5 + 0.5) * 4) if estado == 'activo' else 2 + i % 2
        for y in range(11 - alto, 12):
            t.px(x, y, R(URANIO, 8 if y == 11 - alto else 6))
            t.px(x + 1, y, R(URANIO, 6 if y == 11 - alto else 4))
    t.hline(4, 11, 4, R(URANIO, 9 if estado == 'activo' and fr % 4 < 2 else 6))
    return t


def fision_frente_suelto(estado, fr=0):
    t = base_panel(STEEL, 3, 717, frame_base=7)
    t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 1))
    t.paste(fision_pantalla(estado, fr), 0, 0)
    return t


def fision_lado_suelto():
    t = base_panel(STEEL, 3, 718, frame_base=7)
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.px(x, y, R(STEEL, 9))
    trebol(t, 8, 8, 5.6, R(HAZ, 5), NEGRO, borde=R(STEEL, 1))
    return t


def build_fision():
    for nombre, cr in (('carcasa_fision', False), ('cristal_fision', True)):
        l, tp = fision_lado(cr), fision_top(cr)
        trocear(l, f'{nombre}_u', 'lado', es_verde(l) if not cr else None)
        trocear(tp, f'{nombre}_u', 'top', es_verde(tp) if not cr else None)
        trocear(fision_bottom() if not cr else fision_top(True), f'{nombre}_u', 'bottom')
    save(fision_interior(), 'fision_interior')
    # bloques sueltos (sin formar)
    save(fision_lado_suelto(), 'carcasa_fision')
    save(fondo(719, 4), 'carcasa_fision_top')
    framed_model('carcasa_fision', {**{f: 'carcasa_fision' for f in LADOS}, 'up': 'carcasa_fision_top',
                                    'down': 'carcasa_fision_top', 'particle': 'carcasa_fision'})
    cr = Tex()
    for y in range(16):
        for x in range(16):
            c = R(URANIO, 3); al = 70
            if (x - y) % 16 in (3, 4) or (x - y) % 16 == 11:
                c = R(URANIO, 9); al = 120
            cr.a[y, x] = (*c[:3], al)
    frame(cr, STEEL, 8, seed=720)
    save(cr, 'cristal_fision')
    model('cristal_fision', block_model({'particle': V('cristal_fision'), 'all': V('cristal_fision')},
                                        [box((0, 0, 0), (16, 16, 16), {f: fc('#all', f) for f in FACES})],
                                        render_type='minecraft:translucent'))
    parte_bloque('carcasa_fision', lambda tipo, a, b: f'carcasa_fision_u_{tipo}{c3(a)}{c3(b)}', 'fision_interior',
                 'carcasa_fision', brillo=lambda tipo, a, b: (f'carcasa_fision_u_{tipo}{c3(a)}{c3(b)}_brillo'
                                                              if tipo != 'bottom' else None))
    parte_bloque('cristal_fision', lambda tipo, a, b: f'cristal_fision_u_{tipo}{c3(a)}{c3(b)}', 'fision_interior',
                 'cristal_fision', cristal=True)

    # controlador: suelto (off), formado y activo (pantalla animada)
    n = 8
    save(fision_frente_suelto('off'), 'reactor_fision_frente')
    save(fision_lado_suelto(), 'reactor_fision_lado')
    save(fondo(721, 4), 'reactor_fision_top')
    framed_model('reactor_fision_off', {'north': 'reactor_fision_frente', 'south': 'reactor_fision_lado',
                                        'east': 'reactor_fision_lado', 'west': 'reactor_fision_lado',
                                        'up': 'reactor_fision_top', 'down': 'reactor_fision_top', 'particle': 'reactor_fision_lado'})
    centro = fision_lado().a[16:32, 16:32].copy()
    for est in ('formado', 'activo'):
        frames = [fision_pantalla(est, f) for f in range(n)] if est == 'activo' else [fision_pantalla(est)]
        pant = []
        for fr in frames:
            t = Tex()
            t.a = centro.copy()
            for y in range(2, 14):
                for x in range(2, 14):
                    t.px(x, y, R(STEEL, 2))
            t.paste(fr, 0, 0)
            t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 1))
            pant.append(t)
        anim = {'frametime': 3} if len(pant) > 1 else None
        save(strip(pant) if anim else pant[0], f'reactor_fision_unido_{est}', anim=anim)
        mask = lambda x, y: 3 <= x <= 12 and 3 <= y <= 12
        save(anim_glow(pant, mask) if anim else only_glow(pant[0], mask), f'reactor_fision_unido_{est}_brillo', anim=anim)
        tex = {'particle': V('carcasa_fision'), 'frente': V(f'reactor_fision_unido_{est}'),
               'brillo': V(f'reactor_fision_unido_{est}_brillo'), 'dentro': V('fision_interior')}
        caras = {f: fc('#dentro', f) for f in FACES}
        caras['north'] = fc('#frente', 'north')
        els = [box((0, 0, 0), (16, 16, 16), caras), box((0, 0, 0), (16, 16, 16), {'north': fc('#brillo', 'north', glow=True)})]
        model(f'reactor_fision_unido_{est}', block_model(tex, els, render_type='minecraft:cutout'))
    v = {}
    for fo in ('false', 'true'):
        for ac in ('false', 'true'):
            m = 'reactor_fision_off' if fo == 'false' else ('reactor_fision_unido_activo' if ac == 'true'
                                                             else 'reactor_fision_unido_formado')
            v.update(girar('', m, f',activa={ac},formado={fo}'))
    blockstate('reactor_fision', {'variants': v})
    item_model('reactor_fision', {'parent': V('reactor_fision_off')})


# ---------------------------------------------------------------------- barras
def barra_tex(control, on, fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x, 0, 15, amp=2.2))
            if control:
                # carburo de boro: casi negro con anillos rojos
                t.px(x, y, R(RUBBER, 3 + k) if y % 5 else R(RED, 4 + k))
            else:
                v = 0.5 + 0.5 * math.sin(y * 0.8 - fr * 0.9) if on else 0.3
                t.px(x, y, R(URANIO, (4 if not on else 6) + k + round(v * 2)))
    if not control:
        for y in range(0, 16, 4):
            t.hline(0, 15, y, R(STEEL, 5))
    return t


def build_barras():
    n = 8
    save(barra_tex(False, False), 'barra_combustible')
    on = [barra_tex(False, True, f) for f in range(n)]
    save(strip(on), 'barra_combustible_on', anim={'frametime': 2})
    save(barra_tex(True, False), 'barra_control')
    tapa = base_panel(STEEL, 6, 722, frame_base=8)
    save(tapa, 'barra_tapa')
    jaula = Tex()
    for y in range(16):
        for x in range(16):
            jaula.px(x, y, R(STEEL, 6 + (1 if x in (0, 15) else 0) - (1 if y % 4 == 0 else 0)))
    save(jaula, 'barra_jaula')
    for nombre, varillas in (('barra_combustible', ('barra_combustible',)), ('barra_combustible_on', ('barra_combustible_on',)),
                             ('barra_control', ('barra_control',))):
        glow = nombre.endswith('_on')
        tx = {'particle': varillas[0], 'v': varillas[0], 't': 'barra_tapa', 'j': 'barra_jaula'}
        els = [
            box((5, 0, 5), (11, 16, 11), {**{f: fc('#v', uv=[5, 0, 11, 16], glow=glow) for f in LADOS},
                                          'up': fc('#v', 'up', uv=[5, 5, 11, 11], glow=glow),
                                          'down': fc('#v', 'down', uv=[5, 5, 11, 11], glow=glow)}),
            box((3, 0, 3), (13, 2, 13), {**{f: fc('#t', uv=[3, 0, 13, 2]) for f in LADOS}, 'up': fc('#t', uv=[3, 3, 13, 13]),
                                         'down': fc('#t', 'down', uv=[3, 3, 13, 13])}),
            box((3, 14, 3), (13, 16, 13), {**{f: fc('#t', uv=[3, 14, 13, 16]) for f in LADOS},
                                           'up': fc('#t', 'up', uv=[3, 3, 13, 13]), 'down': fc('#t', uv=[3, 3, 13, 13])}),
        ]
        for (x, z) in ((3, 3), (12, 3), (3, 12), (12, 12)):
            els.append(box((x, 2, z), (x + 1, 14, z + 1), {f: fc('#j', uv=[0, 2, 1, 14]) for f in LADOS}))
        if nombre == 'barra_control':
            els.append(box((6, 16, 6), (10, 17, 10), {**{f: fc('#v', uv=[6, 0, 10, 1]) for f in LADOS},
                                                    'up': fc('#v', uv=[6, 6, 10, 10])}))
        simple_model(nombre, tx, els, rt='minecraft:cutout')
    blockstate('barra_combustible', {'variants': {'activa=false': {'model': 'voltaje:block/barra_combustible'},
                                                  'activa=true': {'model': 'voltaje:block/barra_combustible_on'}}})
    item_model('barra_combustible', {'parent': V('barra_combustible')})
    blockstate('barra_control', {'variants': {'': {'model': 'voltaje:block/barra_control'}}})
    item_model('barra_control', {'parent': V('barra_control')})


# ====================================================================== plataforma de lanzamiento
def chapa_lagrimada(t, x0, y0, x1, y1, base=4, seed=0):
    """Chapa antideslizante (las rayitas en diagonal de los suelos de fábrica), repetida cada 16 px."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            t.px(x, y, R(STEEL, base + (1 if h2(x % 16, y % 16, seed) > 0.9 else 0)))
            u, v = x % 4, y % 4
            if (x // 4 + y // 4) % 2 == 0:
                if (u, v) in ((1, 1), (2, 2)):
                    t.px(x, y, R(STEEL, base + 3))
                elif (u, v) == (2, 1):
                    t.px(x, y, R(STEEL, base - 2))
            else:
                if (u, v) in ((2, 1), (1, 2)):
                    t.px(x, y, R(STEEL, base + 3))
                elif (u, v) == (1, 1):
                    t.px(x, y, R(STEEL, base - 2))


def pad_top():
    def fondo_(t):
        chapa_lagrimada(t, 0, 0, 47, 47, 4, seed=730)
        # franja de peligro alrededor, por dentro del marco
        for y in range(48):
            for x in range(48):
                d = min(x, y, 47 - x, 47 - y)
                if 4 <= d <= 6:
                    t.px(x, y, R(HAZ, 5) if ((x + y) // 3) % 2 == 0 else NEGRO)
        # círculo amarillo y la rejilla del foso de llamas en el centro
        for y in range(48):
            for x in range(48):
                d = math.hypot(x + 0.5 - 24, y + 0.5 - 24)
                if 12.5 < d < 14:
                    t.px(x, y, R(HAZ, 6))
                elif d <= 7.5:
                    t.px(x, y, R(STEEL, 1) if (x + y) % 3 == 0 or (x - y) % 3 == 0 else R(STEEL, 4))
                elif d <= 8.5:
                    t.px(x, y, R(STEEL, 8))
        # marcas de dirección
        for k in range(4):
            a = k * math.pi / 2
            for s in range(3):
                x, y = 24 + math.cos(a) * (16.5 + s), 24 + math.sin(a) * (16.5 + s)
                t.px(int(x), int(y), R(HAZ, 6))
    return grande(fondo_, STEEL, 7, 4, seed=731)


def pad_bottom():
    def fondo_(t):
        cepillado(t, 0, 0, 47, 47, STEEL, 2, seed=732)
        for i in range(4, 44):
            for j in (15, 16, 31, 32):
                t.px(i, j, R(STEEL, 1 if j in (15, 31) else 4)); t.px(j, i, R(STEEL, 1 if j in (15, 31) else 4))
    return grande(fondo_, STEEL, 6, 4, seed=733)


def pad_lado_relleno(t):
    cepillado(t, 0, 0, 15, 15, STEEL, 3, seed=734)
    for x in range(16):
        t.px(x, 7, R(HAZ, 5) if (x // 2) % 2 == 0 else NEGRO)
        t.px(x, 8, R(HAZ, 4) if ((x + 1) // 2) % 2 == 0 else NEGRO)
    for x in (2, 13):
        t.px(x, 4, R(STEEL, 9)); t.px(x, 11, R(STEEL, 9))


def build_plataforma():
    trocear(pad_top(), 'plataforma_u', 'top')
    trocear(pad_bottom(), 'plataforma_u', 'bottom')
    guardar_teselas('plataforma_u', ['lado'], lambda tipo, a, b: tesela(a, b, pad_lado_relleno, seed=735))
    save(fision_interior(), 'plataforma_interior')
    # suelo suelto
    s = Tex()
    chapa_lagrimada(s, 0, 0, 15, 15, 4, seed=736)
    for i in range(16):
        for j in (2, 13):
            s.px(i, j, R(HAZ, 5) if ((i + j) // 2) % 2 == 0 else NEGRO)
    frame(s, STEEL, 8, seed=737)
    save(s, 'suelo_plataforma')
    l = Tex(); pad_lado_relleno(l); frame(l, STEEL, 8, seed=738); save(l, 'suelo_plataforma_lado')
    framed_model('suelo_plataforma', {**{f: 'suelo_plataforma_lado' for f in LADOS}, 'up': 'suelo_plataforma',
                                      'down': 'suelo_plataforma_lado', 'particle': 'suelo_plataforma'})
    parte_bloque('suelo_plataforma', lambda tipo, a, b: (f'plataforma_u_lado{a}{b}' if tipo == 'lado'
                                                         else f'plataforma_u_{tipo}{c3(a)}{c3(b)}'),
                 'plataforma_interior', 'suelo_plataforma')
    # el centro: suelto (con la rejilla) y formado (la tesela del centro de la estructura)
    c = Tex()
    c.a = pad_top().a[16:32, 16:32].copy()
    frame(c, STEEL, 8, seed=739)
    save(c, 'plataforma_lanzamiento_top')
    framed_model('plataforma_lanzamiento', {**{f: 'suelo_plataforma_lado' for f in LADOS}, 'up': 'plataforma_lanzamiento_top',
                                            'down': 'suelo_plataforma_lado', 'particle': 'plataforma_lanzamiento_top'})
    tex = {'particle': V('plataforma_u_top11'), 'up': V('plataforma_u_top11'), 'down': V('plataforma_u_bottom11'),
           'dentro': V('plataforma_interior')}
    caras = {f: fc('#dentro', f) for f in LADOS}
    caras['up'] = fc('#up', 'up'); caras['down'] = fc('#down', 'down')
    model('plataforma_lanzamiento_formada', block_model(tex, [box((0, 0, 0), (16, 16, 16), caras)]))
    blockstate('plataforma_lanzamiento', {'variants': {
        'formado=false': {'model': 'voltaje:block/plataforma_lanzamiento'},
        'formado=true': {'model': 'voltaje:block/plataforma_lanzamiento_formada'}}})
    item_model('plataforma_lanzamiento', {'parent': V('plataforma_lanzamiento')})


# ---------------------------------------------------------------------- cohete (modelos sueltos para el BER)
def cohete_cuerpo():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x, 0, 15, amp=2))
            t.px(x, y, R(BLANCO, 5 + k + (1 if h2(x, y, 740) > 0.93 else 0)))
    for x in range(16):
        t.px(x, 0, R(BLANCO, 2)); t.px(x, 8, R(BLANCO, 3))
    for y in range(16):
        t.px(0, y, R(BLANCO, 2))
    for (x, y) in ((3, 2), (12, 2), (3, 10), (12, 10)):
        t.px(x, y, R(BLANCO, 3))
    return t


def cohete_franja():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x, 0, 15, amp=2))
            t.px(x, y, R(RED, 5 + k) if 4 <= y <= 11 else R(BLANCO, 5 + k))
    # letras "V" en la franja
    for (x, y) in ((5, 5), (6, 6), (7, 7), (8, 8), (9, 7), (10, 6), (11, 5)):
        t.px(x, y, R(BLANCO, 7))
    return t


def cohete_ventana():
    t = cohete_cuerpo()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 4.5:
                t.px(x, y, R(GLASS, 5 + (2 if x - y > 2 and d < 3.5 else 0)))
            elif d < 5.6:
                t.px(x, y, R(STEEL, 9 if d < 5 else 5))
    t.px(6, 6, R(CYAN, 10)); t.px(7, 6, R(CYAN, 9))
    return t


def cohete_aleta():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(RED, 5 + (1 if y < 2 else 0) - (1 if x in (0, 15) else 0)))
    for y in range(0, 16, 5):
        t.hline(0, 15, y, R(RED, 3))
    return t


def cohete_motor():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(STEEL, 3 + round(cylx(x, 0, 15, amp=2.5)) + (1 if y % 4 == 0 else 0)))
    return t


def cohete_tobera():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            t.px(x, y, R(FIRE, 6) if d < 2 else (R(STEEL, 1) if d < 4.5 else R(STEEL, 4)))
    return t


def anillo(nombre_tex, x0, x1, y0, y1, uvy=None, glow=False, sin_tapas=False):
    """Una caja de x0..x1 (igual en z) de y0 a y1 con UV dentro de la textura."""
    h = y1 - y0
    v0 = uvy if uvy is not None else 0
    w = x1 - x0
    lados = {f: fc(nombre_tex, uv=[0, v0, min(16, w), min(16, v0 + h)], glow=glow) for f in LADOS}
    if not sin_tapas:
        lados['up'] = fc(nombre_tex, uv=[0, 0, min(16, w), min(16, w)])
        lados['down'] = fc(nombre_tex, uv=[0, 0, min(16, w), min(16, w)])
    return box((x0, y0, x0), (x1, y1, x1), lados)


def build_cohete():
    save(cohete_cuerpo(), 'cohete_cuerpo'); save(cohete_franja(), 'cohete_franja'); save(cohete_ventana(), 'cohete_ventana')
    save(cohete_aleta(), 'cohete_aleta'); save(cohete_motor(), 'cohete_motor'); save(cohete_tobera(), 'cohete_tobera')
    # base: tobera, cuerpo (dos bloques de alto) y cuatro aletas
    tx = {'particle': 'cohete_cuerpo', 'c': 'cohete_cuerpo', 'f': 'cohete_franja', 'a': 'cohete_aleta',
          'm': 'cohete_motor', 't': 'cohete_tobera'}
    els = [
        box((4, 0, 4), (12, 3, 12), {**{f: fc('#m', uv=[4, 0, 12, 3]) for f in LADOS}, 'down': fc('#t', uv=[4, 4, 12, 12])}),
        box((3, 3, 3), (13, 16, 13), {**{f: fc('#c', uv=[3, 0, 13, 13]) for f in LADOS}, 'down': fc('#m', uv=[3, 3, 13, 13])}),
        box((3, 16, 3), (13, 24, 13), {f: fc('#f', uv=[3, 4, 13, 12]) for f in LADOS}),
        box((3, 24, 3), (13, 32, 13), {f: fc('#c', uv=[3, 8, 13, 16]) for f in LADOS}),
    ]
    # aletas en cruz (finas), saliendo del cuerpo
    for (f0, t0) in (((-4, 0, 7.5), (3, 12, 8.5)), ((13, 0, 7.5), (20, 12, 8.5)),
                     ((7.5, 0, -4), (8.5, 12, 3)), ((7.5, 0, 13), (8.5, 12, 20))):
        w = max(t0[0] - f0[0], t0[2] - f0[2])
        caras = {f: fc('#a', uv=[0, 0, min(16, w), 12]) for f in LADOS}
        caras['up'] = fc('#a', uv=[0, 0, 1, min(16, w)]); caras['down'] = fc('#a', uv=[0, 0, 1, min(16, w)])
        els.append(box(f0, t0, caras))
    # punta de las aletas más baja (para que se vean en flecha)
    for (f0, t0) in (((-5, 0, 7.5), (-4, 6, 8.5)), ((20, 0, 7.5), (21, 6, 8.5)),
                     ((7.5, 0, -5), (8.5, 6, -4)), ((7.5, 0, 20), (8.5, 6, 21))):
        els.append(box(f0, t0, {f: fc('#a', uv=[0, 0, 1, 6]) for f in FACES}))
    simple_model('cohete_base', tx, els, rt='minecraft:cutout')
    # punta: cuerpo con ventana y el cono
    tx = {'particle': 'cohete_cuerpo', 'c': 'cohete_cuerpo', 'v': 'cohete_ventana', 'f': 'cohete_franja'}
    els = [
        box((3, 0, 3), (13, 12, 13), {'north': fc('#v', uv=[3, 2, 13, 14]), 'south': fc('#c', uv=[3, 2, 13, 14]),
                                      'east': fc('#c', uv=[3, 2, 13, 14]), 'west': fc('#c', uv=[3, 2, 13, 14])}),
        box((3.5, 12, 3.5), (12.5, 17, 12.5), {**{f: fc('#f', uv=[3, 7, 12, 12]) for f in LADOS}, 'up': fc('#c', uv=[3, 3, 12, 12])}),
        box((4.5, 17, 4.5), (11.5, 22, 11.5), {**{f: fc('#c', uv=[4, 0, 11, 5]) for f in LADOS}, 'up': fc('#c', uv=[4, 4, 11, 11])}),
        box((5.5, 22, 5.5), (10.5, 26, 10.5), {**{f: fc('#c', uv=[5, 5, 10, 9]) for f in LADOS}, 'up': fc('#c', uv=[5, 5, 10, 10])}),
        box((6.5, 26, 6.5), (9.5, 29, 9.5), {**{f: fc('#f', uv=[6, 4, 9, 7]) for f in LADOS}, 'up': fc('#f', uv=[6, 6, 9, 9])}),
        box((7.5, 29, 7.5), (8.5, 32, 8.5), {**{f: fc('#c', uv=[7, 0, 8, 3]) for f in LADOS}, 'up': fc('#c', uv=[7, 7, 8, 8])}),
    ]
    simple_model('cohete_punta', tx, els, rt='minecraft:cutout')


# ---------------------------------------------------------------------- antena de satélite
def build_antena():
    base = base_panel(STEEL, 4, 745, frame_base=7); save(base, 'antena_satelite_base')
    plato = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            plato.px(x, y, R(BLANCO, 6 - round(d / 3)) if d < 8 else R(BLANCO, 2))
            if abs(d - 4) < 0.5 or abs(d - 7) < 0.5:
                plato.px(x, y, R(BLANCO, 3))
    save(plato, 'antena_satelite_plato')
    atras = Tex()
    for y in range(16):
        for x in range(16):
            atras.px(x, y, R(STEEL, 5 + (1 if (x + y) % 6 == 0 else 0)))
    save(atras, 'antena_satelite_atras')
    for on in (False, True):
        rec = Tex()
        for y in range(16):
            for x in range(16):
                d = dist(x, y)
                rec.px(x, y, (R(CYAN, 9 - round(d)) if on else R(STEEL, 3 + (d < 2))) if d < 5 else R(STEEL, 7))
        save(rec, 'antena_satelite_receptor' + ('_on' if on else ''))
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'antena_satelite_base', 'b': 'antena_satelite_base', 'p': 'antena_satelite_plato',
              'a': 'antena_satelite_atras', 'r': 'antena_satelite_receptor' + s, 'm': 'marco'}
        rot = {'angle': -22.5, 'axis': 'x', 'origin': [8, 9, 8]}
        els = [
            box((3, 0, 3), (13, 2, 13), {**{f: fc('#b', uv=[3, 7, 13, 9]) for f in LADOS}, 'up': fc('#b', uv=[3, 3, 13, 13]),
                                         'down': fc('#b', 'down', uv=[3, 3, 13, 13])}),
            box((7, 2, 7), (9, 9, 9), {f: fc('#m', uv=[7, 2, 9, 9]) for f in LADOS}),
            # el plato, inclinado hacia el cielo
            box((1, 8, 1), (15, 9, 15), {'up': fc('#p'), 'down': fc('#a'), **{f: fc('#a', uv=[1, 7, 15, 8]) for f in LADOS}},
                rot=rot),
            box((2, 9, 0), (14, 10, 1), {f: fc('#a', uv=[2, 6, 14, 7]) for f in FACES}, rot=rot),
            box((2, 9, 15), (14, 10, 16), {f: fc('#a', uv=[2, 6, 14, 7]) for f in FACES}, rot=rot),
            box((0, 9, 2), (1, 10, 14), {f: fc('#a', uv=[2, 6, 14, 7]) for f in FACES}, rot=rot),
            box((15, 9, 2), (16, 10, 14), {f: fc('#a', uv=[2, 6, 14, 7]) for f in FACES}, rot=rot),
            # brazo y receptor en el foco
            box((7.5, 9, 7.5), (8.5, 14, 8.5), {f: fc('#m', uv=[7, 0, 8, 5]) for f in LADOS}, rot=rot),
            box((6.5, 14, 6.5), (9.5, 16, 9.5), {**{f: fc('#r', uv=[6, 6, 9, 8], glow=on) for f in LADOS},
                                                 'up': fc('#r', uv=[6, 6, 9, 9], glow=on), 'down': fc('#r', uv=[6, 6, 9, 9])},
                rot=rot),
        ]
        simple_model('antena_satelite' + s, tx, els, rt='minecraft:cutout')
    blockstate('antena_satelite', {'variants': {'activa=false': {'model': 'voltaje:block/antena_satelite'},
                                                'activa=true': {'model': 'voltaje:block/antena_satelite_on'}}})
    item_model('antena_satelite', {'parent': V('antena_satelite')})


# ---------------------------------------------------------------------- poste de carga
def poste_frente(on, fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GREEN, 3 + round(cylx(x, 0, 15, amp=1.5))))
    t.border(0, 0, 15, 15, R(GREEN, 5), R(GREEN, 1))
    # pantalla
    t.border(2, 2, 13, 7, R(STEEL, 1), R(STEEL, 8))
    for y in range(3, 7):
        for x in range(3, 13):
            t.px(x, y, (8, 20, 12, 255))
    if on:
        lleno = 3 + (fr % 9)
        for x in range(3, lleno + 1):
            for y in (4, 5):
                t.px(x, y, R(GREEN, 8 if y == 4 else 7))
        t.px(12, 3, R(GREEN, 10))
    # rayo
    for (x, y) in ((8, 9), (7, 10), (6, 11), (7, 11), (8, 11), (9, 11), (8, 12), (7, 13)):
        t.px(x, y, R(AMARILLO, 7 if on else 4))
    return t


def poste_lado():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GREEN, 3 + round(cylx(x, 0, 15, amp=1.5))))
    t.border(0, 0, 15, 15, R(GREEN, 5), R(GREEN, 1))
    for y in range(4, 13, 2):
        t.hline(3, 12, y, R(GREEN, 1))
    return t


def build_poste():
    save(poste_lado(), 'poste_carga_lado')
    save(poste_frente(False), 'poste_carga_frente')
    frames = [poste_frente(True, f) for f in range(9)]
    save(strip(frames), 'poste_carga_frente_on', anim={'frametime': 4})
    save(base_panel(STEEL, 5, 750, frame_base=7), 'poste_carga_base')
    manguera = Tex()
    for y in range(16):
        for x in range(16):
            manguera.px(x, y, R(RUBBER, 3 + round(cylx(x, 0, 15, amp=2))) if (y + x) % 4 else R(RUBBER, 2))
    save(manguera, 'poste_carga_manguera')
    for on in (False, True):
        s = '_on' if on else ''
        tx = {'particle': 'poste_carga_lado', 'l': 'poste_carga_lado', 'f': 'poste_carga_frente' + s, 'b': 'poste_carga_base',
              'h': 'poste_carga_manguera', 'm': 'marco'}
        els = [
            box((3, 0, 3), (13, 2, 13), {**{f: fc('#b', uv=[3, 7, 13, 9]) for f in LADOS}, 'up': fc('#b', uv=[3, 3, 13, 13]),
                                         'down': fc('#b', 'down', uv=[3, 3, 13, 13])}),
            box((4, 2, 5), (12, 15, 12), {'north': fc('#f', uv=[4, 1, 12, 14], glow=on), 'south': fc('#l', uv=[4, 1, 12, 14]),
                                          'east': fc('#l', uv=[5, 1, 12, 14]), 'west': fc('#l', uv=[5, 1, 12, 14]),
                                          'up': fc('#l', uv=[4, 5, 12, 12])}),
            box((3.5, 15, 4.5), (12.5, 16, 12.5), {**{f: fc('#m', uv=[0, 0, 9, 1]) for f in LADOS}, 'up': fc('#b', uv=[3, 4, 12, 12])}),
            # el conector colgado a un lado y su manguera
            box((12, 7, 7), (14, 11, 10), {f: fc('#h', uv=[0, 0, 3, 4]) for f in FACES}),
            box((12.5, 3, 7.5), (13.5, 7, 8.5), {f: fc('#h', uv=[0, 0, 1, 4]) for f in FACES}),
            box((12, 2.5, 7.5), (13.5, 3.5, 8.5), {f: fc('#h', uv=[0, 0, 1, 1]) for f in FACES}),
        ]
        simple_model('poste_carga' + s, tx, els, rt='minecraft:cutout')
    blockstate('poste_carga', {'variants': {'activa=false': {'model': 'voltaje:block/poste_carga'},
                                            'activa=true': {'model': 'voltaje:block/poste_carga_on'}}})
    item_model('poste_carga', {'parent': V('poste_carga')})


# ---------------------------------------------------------------------- coche eléctrico (modelos sueltos para el renderer)
def build_coche():
    carro = Tex()
    for y in range(16):
        for x in range(16):
            carro.px(x, y, R(PINTURA, 5 + (1 if y < 3 else 0) + (1 if h2(x, y, 760) > 0.94 else 0) - (1 if y > 13 else 0)))
    carro.hline(0, 15, 8, R(PINTURA, 3))
    save(carro, 'coche_carroceria')
    techo = Tex()
    for y in range(16):
        for x in range(16):
            techo.px(x, y, R(PINTURA, 6 + (1 if (x + y) % 7 == 0 else 0)))
    save(techo, 'coche_capo')
    chasis = Tex()
    for y in range(16):
        for x in range(16):
            chasis.px(x, y, R(STEEL, 2 + (1 if (x // 4 + y // 4) % 2 else 0)))
    save(chasis, 'coche_chasis')
    asiento = Tex()
    for y in range(16):
        for x in range(16):
            asiento.px(x, y, R(RUBBER, 4 + (1 if y % 4 == 1 else 0) + (1 if x in (0, 15) else 0)))
    save(asiento, 'coche_asiento')
    cristal = Tex()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                cristal.px(x, y, R(STEEL, 2))
            elif (x - y) % 9 in (0, 1):
                cristal.px(x, y, (190, 225, 240, 255))
    save(cristal, 'coche_cristal')
    faro = Tex()
    for y in range(16):
        for x in range(16):
            faro.px(x, y, (255, 248, 214, 255) if dist(x, y) < 5 else (230, 220, 190, 255))
    save(faro, 'coche_faro')
    piloto = Tex()
    for y in range(16):
        for x in range(16):
            piloto.px(x, y, R(RED, 7 if dist(x, y) < 5 else 5))
    save(piloto, 'coche_piloto')
    rueda = Tex()
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            rueda.px(x, y, R(STEEL, 9 if d < 2 else 7) if d < 4.5 else R(RUBBER, 3 + (1 if (x + y) % 3 == 0 else 0)))
    save(rueda, 'coche_rueda')
    banda = Tex()
    for y in range(16):
        for x in range(16):
            banda.px(x, y, R(RUBBER, 2 + (2 if (y % 3 == 0) else 0)))
    save(banda, 'coche_banda')

    tx = {'particle': 'coche_carroceria', 'c': 'coche_carroceria', 'k': 'coche_capo', 'h': 'coche_chasis',
          's': 'coche_asiento', 'v': 'coche_cristal', 'f': 'coche_faro', 'p': 'coche_piloto', 'm': 'marco'}
    els = [
        # chasis y bajos
        box((-2, 2, -14), (18, 4, 30), todas('#h')),
        # carrocería baja (con hueco para las piernas)
        box((-2, 4, -14), (18, 10, -4), {**todas('#c'), 'up': fc('#k')}),           # maletero (detrás)
        box((-2, 4, 18), (18, 10, 30), {**todas('#c'), 'up': fc('#k')}),            # capó (delante)
        box((-2, 4, -4), (0, 13, 18), todas('#c')),                                 # puerta izquierda
        box((16, 4, -4), (18, 13, 18), todas('#c')),                                # puerta derecha
        box((0, 4, -4), (16, 6, 18), {**todas('#h'), 'up': fc('#s')}),              # suelo
        box((0, 6, 15), (16, 11, 18), {**todas('#h'), 'south': fc('#h')}),          # salpicadero
        # asientos
        box((0.5, 6, 2), (6.5, 8, 9), todas('#s')),
        box((0.5, 8, 0), (6.5, 17, 2), todas('#s')),
        box((9.5, 6, 2), (15.5, 8, 9), todas('#s')),
        box((9.5, 8, 0), (15.5, 17, 2), todas('#s')),
        # volante
        box((2.5, 11, 13), (5.5, 14, 14), todas('#h')),
        box((3.5, 10, 14), (4.5, 12, 16), todas('#h')),
        # parabrisas y su marco
        box((-1, 10, 17), (17, 18, 18), {'north': fc('#v'), 'south': fc('#v'), 'up': fc('#h'), 'east': fc('#h'), 'west': fc('#h')}),
        # faros y pilotos
        box((-1.5, 8, 29.5), (2, 10.5, 30.2), {'south': fc('#f', glow=True), 'up': fc('#f'), 'east': fc('#f'), 'west': fc('#f')}),
        box((14, 8, 29.5), (17.5, 10.5, 30.2), {'south': fc('#f', glow=True), 'up': fc('#f'), 'east': fc('#f'), 'west': fc('#f')}),
        box((-1.5, 7.5, -14.2), (2, 9.5, -13.5), {'north': fc('#p', glow=True), 'up': fc('#p'), 'east': fc('#p'), 'west': fc('#p')}),
        box((14, 7.5, -14.2), (17.5, 9.5, -13.5), {'north': fc('#p', glow=True), 'up': fc('#p'), 'east': fc('#p'), 'west': fc('#p')}),
        # parachoques
        box((-2.5, 3, 30), (18.5, 5, 31), todas('#h')),
        box((-2.5, 3, -15), (18.5, 5, -14), todas('#h')),
    ]
    simple_model('coche', tx, els, rt='minecraft:cutout')
    tx = {'particle': 'coche_rueda', 'r': 'coche_rueda', 'b': 'coche_banda'}
    els = [box((6.5, 5, 5), (9.5, 11, 11), {'east': fc('#r', uv=[5, 5, 11, 11]), 'west': fc('#r', uv=[5, 5, 11, 11]),
                                                 **{f: fc('#b', uv=[0, 0, 3, 6]) for f in ('north', 'south', 'up', 'down')}}),
           box((6.5, 4, 6), (9.5, 5, 10), {f: fc('#b', uv=[0, 0, 3, 4]) for f in FACES}),
           box((6.5, 11, 6), (9.5, 12, 10), {f: fc('#b', uv=[0, 0, 3, 4]) for f in FACES}),
           box((6.5, 6, 4), (9.5, 10, 5), {f: fc('#b', uv=[0, 0, 3, 4]) for f in FACES}),
           box((6.5, 6, 11), (9.5, 10, 12), {f: fc('#b', uv=[0, 0, 3, 4]) for f in FACES})]
    simple_model('coche_rueda', tx, els, rt='minecraft:cutout')


# ====================================================================== impresora 3D
def imp_lado(on, fr=0, seed=770):
    t = base_panel(STEEL, 5, seed)
    # ventana de la cámara de impresión
    t.border(2, 2, 13, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(3, 12):
        for x in range(3, 13):
            t.px(x, y, R(GLASS, 2 + (1 if (x - y) % 7 == 0 else 0)))
    # cama caliente
    t.hline(3, 12, 11, R(RED, 5 if on else 3))
    # la pieza que se imprime (una rueda dentada que va creciendo)
    alto = (fr % 8) + 1 if on else 3
    for i in range(alto):
        y = 10 - i
        for x in range(5, 11):
            if y >= 4:
                t.px(x, y, R(BRASS, 6 + (1 if x in (5, 10) and i % 2 == 0 else 0)))
    # guía y boquilla que se mueve de lado a lado
    t.hline(3, 12, 4, R(STEEL, 8))
    bx = 4 + (fr * 3) % 8 if on else 7
    t.rect(bx, 4, bx + 1, 5, R(STEEL, 10))
    t.px(bx, 6, R(FIRE, 8) if on else R(STEEL, 4))
    led(t, 11, 13, GREEN, on)
    t.px(3, 13, R(STEEL, 9)); t.px(4, 13, R(STEEL, 9))
    panel_shadow(t)
    return t


def imp_top(on, fr=0, seed=771):
    t = base_panel(STEEL, 4, seed)
    # bobina de filamento
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.5:
                t.px(x, y, R(CERAM, 5 + (1 if round(d * 2 + (fr if on else 0)) % 3 == 0 else 0)) if d > 1.8 else R(STEEL, 8))
            elif d < 6.3:
                t.px(x, y, R(STEEL, 2))
    return t


def build_impresora():
    n = 8
    lados = [imp_lado(True, f) for f in range(n)]
    tops = [imp_top(True, f) for f in range(n)]
    maquina('impresora_3d', imp_lado(False), strip(lados), imp_top(False), strip(tops), fondo(772),
            glow_lado=anim_glow(lados, lambda x, y: (x, y) in ((11, 13), (12, 13)) or (y == 6 and 4 <= x <= 12) or y == 11),
            anim={'frametime': 3})


# ====================================================================== superordenador
def super_lado(on, fr=0, seed=780):
    t = base_panel(STEEL, 2, seed, frame_base=7)
    # tres bandejas de servidores con luces que parpadean
    for i, y0 in enumerate((3, 7, 11)):
        t.rect(3, y0, 12, y0 + 2, R(STEEL, 1))
        t.hline(3, 12, y0, R(STEEL, 4))
        for x in range(4, 12, 2):
            k = h2(x, y0, fr // 1) if on else 0
            c = (R(GREEN, 9) if k > 0.4 else R(GREEN, 4)) if on else R(GREEN, 2)
            if on and x == 10 and k > 0.75:
                c = R(AMBER, 8)
            t.px(x, y0 + 1, c)
        t.px(12, y0 + 2, R(CYAN, 8) if on else R(CYAN, 2))
    panel_shadow(t)
    return t


def super_top(on, fr=0, seed=781):
    t = base_panel(STEEL, 3, seed)
    # ventilador
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 5.5:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8) + (fr * 0.6 if on else 0)
                t.px(x, y, R(STEEL, 6 if math.sin(a * 5) > 0.2 and d > 1.5 else 2))
            elif d < 6.5:
                t.px(x, y, R(STEEL, 8))
    t.px(7, 7, R(EMERALD, 7)); t.px(8, 8, R(EMERALD, 7))
    return t


EMERALD = ramp('#022012', '#04381f', '#06552e', '#0a7340', '#0f9353', '#17b468', '#29d080', '#4fe69a', '#86f4bd', '#c4fbde')


def build_superordenador():
    n = 8
    lados = [super_lado(True, f) for f in range(n)]
    tops = [super_top(True, f) for f in range(n)]
    maquina('superordenador', super_lado(False), strip(lados), super_top(False), strip(tops), fondo(782, 2),
            glow_lado=anim_glow(lados, lambda x, y: (y in (4, 8, 12) and 4 <= x <= 11) or (x == 12 and y in (5, 9, 13))),
            anim={'frametime': 2})


# ====================================================================== controlador lógico
def logica_pantalla(seed):
    t = base_panel(STEEL, 3, seed, frame_base=7)
    t.border(2, 3, 13, 12, R(STEEL, 1), R(STEEL, 9))
    for y in range(4, 12):
        for x in range(3, 13):
            t.px(x, y, (8, 22, 14, 255))
    # "si ... < ... -> ..." dibujado con rayitas
    filas = [(4, 6, '<', 9, 11), (4, 7, '>', 9, 10), (4, 5, '<', 8, 11)]
    for i, (a0, a1, op, b0, b1) in enumerate(filas):
        y = 5 + i * 2
        t.hline(a0, a1, y, R(GREEN, 7))
        t.px(a1 + 2 if op == '<' else a1 + 1, y, R(AMBER, 8))
        t.hline(b0, b1, y, R(GREEN, 6))
    t.hline(4, 6, 11, R(RED, 6))
    return t


def logica_puerto(color, on, seed):
    t = base_panel(STEEL, 4, seed, frame_base=7)
    for y in range(16):
        for x in range(16):
            d = dist(x, y)
            if d < 3.2:
                t.px(x, y, R(color, 8 if on else 3) if d < 2 else R(color, 6 if on else 2))
            elif d < 4.4:
                t.px(x, y, R(STEEL, 9 if y < 8 else 2))
    return t


def logica_top(on, seed=792):
    t = base_panel(STEEL, 4, seed, frame_base=7)
    # flecha hacia la salida (norte = arriba en la textura)
    for y in range(4, 13):
        t.px(7, y, R(RED, 7 if on else 4)); t.px(8, y, R(RED, 6 if on else 3))
    for k in range(4):
        for x in range(7 - k, 9 + k):
            t.px(x, 4 + k, R(RED, 7 if on else 4))
    t.px(4, 12, R(BLUE, 7)); t.px(11, 12, R(BLUE, 7))
    return t


def build_logica():
    save(logica_pantalla(790), 'controlador_logico_lado')
    save(only_glow(logica_pantalla(790), lambda x, y: 3 <= x <= 12 and 4 <= y <= 11), 'controlador_logico_lado_brillo')
    for on in (False, True):
        s = '_on' if on else ''
        save(logica_puerto(RED, on, 791), 'controlador_logico_salida' + s)
        save(logica_top(on), 'controlador_logico_top' + s)
    save(logica_puerto(BLUE, True, 793), 'controlador_logico_entrada')
    save(fondo(794, 3), 'controlador_logico_bottom')
    save(only_glow(logica_puerto(RED, True, 791), lambda x, y: dist(x, y) < 3.2), 'controlador_logico_salida_brillo')
    for on in (False, True):
        s = '_on' if on else ''
        caras = {'north': 'controlador_logico_salida' + s, 'south': 'controlador_logico_entrada',
                 'east': 'controlador_logico_lado', 'west': 'controlador_logico_lado', 'up': 'controlador_logico_top' + s,
                 'down': 'controlador_logico_bottom', 'particle': 'controlador_logico_lado'}
        ov = {'east': 'controlador_logico_lado_brillo', 'west': 'controlador_logico_lado_brillo'}
        if on:
            ov['north'] = 'controlador_logico_salida_brillo'
        framed_model('controlador_logico' + s, caras, overlays=ov)
    v = {}
    for p, m in (('false', 'controlador_logico'), ('true', 'controlador_logico_on')):
        v.update(girar('', m, f',powered={p}'))
    blockstate('controlador_logico', {'variants': v})
    item_model('controlador_logico', {'parent': V('controlador_logico')})


# ====================================================================== objetos
URANIO_CRUDO = ["................",
                "................",
                "......gGg.......",
                "....ggGLGgg.....",
                "...gGGLWLGGg....",
                "...gGLGGGLGGg...",
                "..gGGGGLGGGGg...",
                "..gGLGGGGGLGgg..",
                "..ggGGGLGGGGGg..",
                "...gGGGGGLGGg...",
                "...ggGLGGGGgg...",
                ".....ggggggg....",
                "................",
                "................", "................", "................"]

LINGOTE = ["................",
           "................",
           "................",
           "................",
           ".....LLLLLLLL...",
           "....LWWWWWWWGg..",
           "...LGGGGGGGGGg..",
           "..LGGGGGGGGGgd..",
           "..GGGGGGGGGgdd..",
           "..gggggggggdd...",
           "..ddddddddddd...",
           "................",
           "................", "................", "................", "................"]

RESIDUO = ["................",
           "......ssss......",
           ".....sSSSSs.....",
           ".....sdddds.....",
           "....sGGGGGGs....",
           "....sGLGGGGs....",
           "....sGGGLGGs....",
           "....sGGGGGGs....",
           "....sGGLGGGs....",
           "....sGGGGLGs....",
           "....sGGGGGGs....",
           ".....ssssss.....",
           "................",
           "................", "................", "................"]

GEIGER = ["................",
          "................",
          "...yyyyyyyy.....",
          "..yYYYYYYYYy....",
          "..yYddddddYy....",
          "..yYdwwwwdYy....",
          "..yYdwkwwdYy....",
          "..yYdwwkwdYy....",
          "..yYddddddYy..s.",
          "..yYYYYYYYYy.sS.",
          "..yYrYYYYgYyss..",
          "..yYYYYYYYYyS...",
          "...yyyyyyyyss...",
          "................", "................", "................"]

CASCO = ["................",
         "................",
         ".....yyyyyy.....",
         "....yYYYYYYy....",
         "...yYYYYYYYYy...",
         "...yYddddddYy...",
         "...yYdccccdYy...",
         "...yYdcCccdYy...",
         "...yYddddddYy...",
         "...yYYYssYYYy...",
         "....yyYssYyy....",
         "......ssss......",
         "................",
         "................", "................", "................"]

PECHO = ["................",
         "................",
         "...yyy....yyy...",
         "..yYYYyyyyYYYy..",
         "..yYYYYYYYYYYy..",
         "..yYYYYddYYYYy..",
         "..yyYYYddYYYyy..",
         "...yYYYYYYYYy...",
         "...yYYYYYYYYy...",
         "...ysssssssssy..",
         "...yYYYYYYYYy...",
         "...yYYYYYYYYy...",
         "...yyyyyyyyyy...",
         "................", "................", "................"]

PANTALONES = ["................",
              "................",
              "...ssssssssss...",
              "...yYYYYYYYYy...",
              "...yYYYYYYYYy...",
              "...yYYYyyYYYy...",
              "...yYYy..yYYy...",
              "...yYYy..yYYy...",
              "...yYYy..yYYy...",
              "...ysYy..ysYy...",
              "...yYYy..yYYy...",
              "...yyyy..yyyy...",
              "................",
              "................", "................", "................"]

BOTAS = ["................",
         "................",
         "................",
         "................",
         "...yyy....yyy...",
         "...yYy....yYy...",
         "...yYy....yYy...",
         "...yYy....yYy...",
         "...ysy....ysy...",
         "...yYyy...yYyy..",
         "...yYYYy..yYYYy.",
         "...dddddd.dddddd",
         "................",
         "................", "................", "................"]

COHETE = ["................",
          "............RR..",
          "...........RWWR.",
          "..........RWWWR.",
          ".........WWWcW..",
          "........WWWWW...",
          ".......WWWWW....",
          "...RR.WWWWW.....",
          "...RRWWWWW......",
          "....WWWWW.......",
          "....RWWW........",
          "...RRRWRR.......",
          "..oRR..RR.......",
          ".oO.............",
          "oO..............",
          "................"]

SATELITE = ["................",
            "................",
            ".pppp......pppp.",
            ".pPpP......pPpP.",
            ".pppp......pppp.",
            ".pPpP.sSSs.pPpP.",
            ".ppppsSHHSsppppp",
            "sssssSHHHHSsssss",
            ".pPpPsSHHSspPpP.",
            ".pppp.sSSs.pppp.",
            ".pPpP..ss..pPpP.",
            ".pppp..cc..pppp.",
            "........c.......",
            "................", "................", "................"]

COCHE = ["................",
         "................",
         "................",
         "................",
         ".......cc.......",
         "......cCs.......",
         ".....cCss.......",
         "..PPPPPPPPPPPP..",
         ".PPPPPPPPPPPPPPa",
         ".PpPPPPPPPPPPpPa",
         ".PPPPPPPPPPPPPPP",
         "..rrr......rrr..",
         ".rrHrr....rrHrr.",
         "..rrr......rrr..",
         "................",
         "................"]

VARITA = ["................",
          "............cC..",
          "...........cCCc.",
          "..........cCCCc.",
          "...........cCc..",
          "..........bB....",
          ".........bB.....",
          "........sS......",
          ".......sS.......",
          "......sS........",
          ".....oO.........",
          "....oO..........",
          "...sS...........",
          "..sS............",
          "..d.............",
          "................"]


def build_items():
    pal = dict(PAL)
    pal.update({'g': R(URANIO, 3), 'G': R(URANIO, 5), 'L': R(URANIO, 8), 'W': R(URANIO, 10), 'd': R(URANIO, 2)})
    for nombre, filas in (('uranio_crudo', URANIO_CRUDO), ('lingote_uranio', LINGOTE)):
        save(icono(filas, pal), nombre, 'item')
    pal_r = dict(PAL)
    pal_r.update({'s': R(STEEL, 4), 'S': R(STEEL, 7), 'd': R(STEEL, 2), 'G': R(URANIO, 6), 'L': R(URANIO, 9)})
    save(icono(RESIDUO, pal_r), 'residuo_nuclear', 'item')
    pal_y = dict(PAL)
    pal_y.update({'y': R(AMARILLO, 4), 'Y': R(AMARILLO, 6), 'd': R(STEEL, 1), 'w': R(CERAM, 6), 'k': R(RED, 5),
                  'r': R(RED, 6), 'g': R(GREEN, 7), 's': R(RUBBER, 4), 'S': R(STEEL, 7), 'c': R(URANIO, 4), 'C': R(URANIO, 7)})
    save(icono(GEIGER, pal_y), 'contador_geiger', 'item')
    for nombre, filas in (('traje_casco', CASCO), ('traje_pecho', PECHO), ('traje_pantalones', PANTALONES), ('traje_botas', BOTAS)):
        save(icono(filas, pal_y), nombre, 'item')
    pal_c = dict(PAL)
    pal_c.update({'R': R(RED, 6), 'W': R(BLANCO, 6), 'c': R(CYAN, 8), 'o': R(FIRE, 7), 'O': R(FIRE, 9)})
    save(icono(COHETE, pal_c), 'cohete', 'item')
    pal_s = dict(PAL)
    pal_s.update({'p': R(BLUE, 4), 'P': R(BLUE, 7), 's': R(STEEL, 5), 'S': R(STEEL, 8), 'H': R(BRASS, 7), 'c': R(CYAN, 8)})
    save(icono(SATELITE, pal_s), 'satelite', 'item')
    pal_k = dict(PAL)
    pal_k.update({'P': R(PINTURA, 6), 'p': R(PINTURA, 3), 'c': R(GLASS, 7), 'C': R(GLASS, 9), 's': R(RUBBER, 4),
                  'r': R(RUBBER, 3), 'H': R(STEEL, 8), 'a': (255, 240, 200, 255)})
    save(icono(COCHE, pal_k), 'coche_electrico', 'item')
    pal_v = dict(PAL)
    pal_v.update({'c': R(CYAN, 7), 'C': R(CYAN, 10), 'b': R(BRASS, 6), 'B': R(BRASS, 8), 's': R(STEEL, 5), 'S': R(STEEL, 8),
                  'o': R(COPPER, 6), 'O': R(COPPER, 8), 'd': R(STEEL, 2)})
    save(icono(VARITA, pal_v), 'varita_construccion', 'item')
    for nombre in ('uranio_crudo', 'lingote_uranio', 'residuo_nuclear', 'contador_geiger', 'traje_casco', 'traje_pecho',
                   'traje_pantalones', 'traje_botas', 'cohete', 'satelite', 'coche_electrico'):
        item_model(nombre, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'voltaje:item/{nombre}'}})
    item_model('varita_construccion', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/varita_construccion'}})


# ---------------------------------------------------------------------- cañón de riel en 3D
def build_railgun():
    cuerpo = Tex()
    for y in range(16):
        for x in range(16):
            cuerpo.px(x, y, R(STEEL, 4 + (1 if y < 4 else 0) - (1 if y > 12 else 0) + (1 if h2(x, y, 800) > 0.92 else 0)))
    cuerpo.hline(0, 15, 8, R(STEEL, 2))
    save(cuerpo, 'canon_riel_cuerpo')
    riel = Tex()
    for y in range(16):
        for x in range(16):
            riel.px(x, y, R(COPPER, 6 + (1 if y % 2 == 0 else 0)))
    save(riel, 'canon_riel_riel')
    bobina = Tex()
    for y in range(16):
        for x in range(16):
            bobina.px(x, y, R(CYAN, 7 + (2 if x % 3 == 0 else 0)))
    save(bobina, 'canon_riel_bobina')
    culata = Tex()
    for y in range(16):
        for x in range(16):
            culata.px(x, y, R(RUBBER, 3 + (1 if (x + y) % 5 == 0 else 0)))
    save(culata, 'canon_riel_culata')
    tx = {'particle': V('canon_riel_cuerpo'), 'c': V('canon_riel_cuerpo'), 'r': V('canon_riel_riel'),
          'b': V('canon_riel_bobina'), 'k': V('canon_riel_culata')}
    # el cañón va a lo largo de x: la culata en x=0 y la boca en x=16
    els = [
        box((0, 5, 7), (4, 9, 9), todas('#k')),                    # culata
        box((3, 3, 7), (5, 7, 9), todas('#k')),                    # empuñadura
        box((4, 6, 6.5), (11, 10, 9.5), todas('#c')),              # cuerpo
        box((5, 10, 7), (9, 11, 9), todas('#c')),                  # mira
        box((7, 7, 6), (10, 9, 10), todas('#b', glow=True)),       # bobinas que brillan
        box((11, 6.5, 7), (16, 7.5, 9), todas('#r')),              # riel de abajo
        box((11, 8.5, 7), (16, 9.5, 9), todas('#r')),              # riel de arriba
        box((11, 7.5, 7.5), (16, 8.5, 8.5), todas('#c')),          # el hueco entre rieles
        box((15, 6, 6.5), (16, 10, 9.5), todas('#c')),             # boca
    ]
    for e in els:
        for face, fa in e['faces'].items():
            f, t = e['from'], e['to']
            w = {'north': t[0] - f[0], 'south': t[0] - f[0], 'east': t[2] - f[2], 'west': t[2] - f[2],
                 'up': t[0] - f[0], 'down': t[0] - f[0]}[face]
            h = {'up': t[2] - f[2], 'down': t[2] - f[2]}.get(face, t[1] - f[1])
            fa['uv'] = [0, 0, round(min(16, w), 3), round(min(16, h), 3)]
    display = {
        'thirdperson_righthand': {'rotation': [0, -90, 0], 'translation': [0, 1, -1], 'scale': [0.9, 0.9, 0.9]},
        'thirdperson_lefthand': {'rotation': [0, 90, 0], 'translation': [0, 1, -1], 'scale': [0.9, 0.9, 0.9]},
        'firstperson_righthand': {'rotation': [0, -90, 0], 'translation': [1.5, 2, 0], 'scale': [0.8, 0.8, 0.8]},
        'firstperson_lefthand': {'rotation': [0, 90, 0], 'translation': [1.5, 2, 0], 'scale': [0.8, 0.8, 0.8]},
        'gui': {'rotation': [20, 0, 35], 'translation': [0, 0, 0], 'scale': [1.0, 1.0, 1.0]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]},
        'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
    }
    item_model('canon_riel', {'gui_light': 'front', 'textures': tx,
                              'elements': els, 'display': display})


# ---------------------------------------------------------------------- traje antirradiación (capas de armadura)
def build_traje():
    l1, l2 = Tex(64, 32), Tex(64, 32)

    def goma(cara, x, y, w, h, k=0):
        base = {'arriba': 7, 'abajo': 3, 'delante': 6, 'detras': 5, 'oeste': 5, 'este': 5}[cara] + k
        if x == 0 or y == 0:
            base += 1
        if x == w - 1 or y == h - 1:
            base -= 1
        return R(AMARILLO, base - 1 + (1 if h2(x, y, w * 5 + h) > 0.9 else 0))

    def casco(cara, x, y, w, h):
        if cara == 'delante' and 1 <= x <= 6 and 2 <= y <= 5:
            # visera oscura con un reflejo
            if (x, y) in ((2, 2), (3, 2)):
                return R(GLASS, 9)
            return R(GLASS, 2 if y > 3 else 3)
        if cara == 'delante' and y == 7 and 3 <= x <= 4:
            return R(STEEL, 4)
        if cara in ('oeste', 'este') and y in (4, 5) and 3 <= x <= 4:
            return R(STEEL, 3)
        return goma(cara, x, y, w, h, 1)
    caja_uv(l1, 0, 0, 8, 8, 8, casco)

    def peto(cara, x, y, w, h):
        if cara == 'delante':
            if 2 <= x <= 5 and 2 <= y <= 5:
                c = R(HAZ, 5)
                d = math.hypot(x + 0.5 - 4, y + 0.5 - 4)
                if d < 0.8:
                    return NEGRO
                a = (math.degrees(math.atan2(-(y + 0.5 - 4), x + 0.5 - 4)) + 360) % 360
                if 1.2 < d < 2.1 and (a - 60) % 120 < 60:
                    return NEGRO
                return c
            if y == 8:
                return R(RUBBER, 4)
        if cara == 'detras' and 2 <= x <= 5 and 1 <= y <= 7:
            # botella de aire
            return R(STEEL, 6 if x in (3, 4) else 4) if y > 1 else R(STEEL, 8)
        if y == 8:
            return R(RUBBER, 4)
        return goma(cara, x, y, w, h)
    caja_uv(l1, 16, 16, 8, 12, 4, peto)

    def brazo(cara, x, y, w, h):
        if y >= 10 and cara != 'arriba':
            return R(RUBBER, 4 if y == 10 else 3)
        return goma(cara, x, y, w, h)
    caja_uv(l1, 40, 16, 4, 12, 4, brazo)

    def bota(cara, x, y, w, h):
        if cara == 'arriba':
            return None
        if cara == 'abajo':
            return R(RUBBER, 3)
        if y < 7:
            return None
        if y >= 10:
            return R(RUBBER, 4 if y == 10 else 3)
        return goma(cara, x, y, w, h, -1)
    caja_uv(l1, 0, 16, 4, 12, 4, bota)

    def cintura(cara, x, y, w, h):
        if y < 8 or cara in ('arriba', 'abajo'):
            return None
        if y == 8:
            return R(RUBBER, 4)
        return goma(cara, x, y, w, h)
    caja_uv(l2, 16, 16, 8, 12, 4, cintura)

    def pierna(cara, x, y, w, h):
        if cara in ('arriba', 'abajo') or y > 9:
            return None
        if y == 5 and cara in ('delante', 'oeste', 'este'):
            return R(HAZ, 4)
        return goma(cara, x, y, w, h)
    caja_uv(l2, 0, 16, 4, 12, 4, pierna)

    p = os.path.join(OUT, 'textures', 'models', 'armor'); os.makedirs(p, exist_ok=True)
    l1.img().save(os.path.join(p, 'antirradiacion_layer_1.png'))
    l2.img().save(os.path.join(p, 'antirradiacion_layer_2.png'))


def build():
    build_minerales(); build_residuos(); build_fision(); build_barras(); build_plataforma(); build_cohete()
    build_antena(); build_poste(); build_coche(); build_impresora(); build_superordenador(); build_logica()
    build_items(); build_railgun(); build_traje()


if __name__ == '__main__':
    build()
    print(len(WRITTEN), 'texturas')

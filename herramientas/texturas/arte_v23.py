"""Texturas y modelos de la v0.23: el laboratorio genético, las piezas que les crecen a las quimeras y los objetos.
    python3 arte_v23.py [ver X.png]
"""
import numpy as np
from arte_v22 import *
from piezas import pieza, giro

ADN = ramp('#170628', '#290c47', '#401570', '#5b219b', '#7a33c6', '#9b50e6', '#bb7af6', '#d9aefc', '#f3e2ff')
VERDEL = ramp('#06240f', '#0b3d1a', '#135c29', '#1f803a', '#36a951', '#5fce72', '#97eb9c', '#d6fcd2')
LAB = ramp('#2c3036', '#434950', '#5b636b', '#767f88', '#929ba4', '#adb5bc', '#c5ccd1', '#dae0e4', '#ebeff1', '#f9fbfc')


def bv(f, t, tex, rot=None, **k):
    """En píxeles desde el centro del suelo, mirando hacia +z."""
    q = lambda p: (p[0] + 8, p[1] - 8, p[2] + 8)
    return pieza(q(f), q(t), tex, rot=giro(rot[0], rot[1], q(rot[2])) if rot else None, **k)


def oct_y(r, y0, y1, tex, c=(0, 0), **k):
    w = r * math.tan(math.pi / 8) + 0.02; E = []; x, z = c
    for g in (0, 45):
        rot = ('y', g, (x, 0, z)) if g else None
        for f, t in (((x - r, y0, z - w), (x + r, y1, z + w)), ((x - w, y0, z - r), (x + w, y1, z + r))):
            E.append(bv(f, t, tex, rot=rot, **k))
    return E


def aro_y(r, y0, y1, grueso, tex, **k):
    s = r * math.tan(math.pi / 8) + 0.05; E = []
    for g in (0, 45):
        rot = ('y', g, (0, 0, 0)) if g else None
        for f, t in (((-s, y0, r - grueso), (s, y1, r)), ((-s, y0, -r), (s, y1, -r + grueso)), ((r - grueso, y0, -s), (r, y1, s)), ((-r, y0, -s), (-r + grueso, y1, s))):
            E.append(bv(f, t, tex, rot=rot, **k))
    return E


# ====================================================================== el laboratorio
def lab_chapa(tipo):
    t = metal(LAB, 6, 8000)
    t.hline(0, 15, 0, R(LAB, 9)); t.vline(0, 0, 15, R(LAB, 8)); t.hline(0, 15, 15, R(LAB, 3)); t.vline(15, 0, 15, R(LAB, 4))
    if tipo == 'banda':
        t.rect(0, 5, 15, 10, R(ADN, 4)); t.hline(0, 15, 5, R(ADN, 6)); t.hline(0, 15, 10, R(ADN, 2))
        for x in range(1, 16, 4):
            t.px(x, 7, R(ADN, 7)); t.px(x + 1, 8, R(ADN, 7)); t.px(x + 1, 7, R(ADN, 5)); t.px(x, 8, R(ADN, 5))
    elif tipo == 'panel':
        t.border(2, 2, 13, 13, R(LAB, 3), R(LAB, 9)); t.rect(3, 3, 12, 12, R(LAB, 5))
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            t.px(x, y, R(STEEL, 6))
        for y in (6, 8, 10):
            t.hline(5, 10, y, R(LAB, 3)); t.hline(5, 10, y + 1, R(LAB, 7))
        t.px(11, 4, R(VERDEL, 5))
    return t


def lab_pantalla(fr=0, n=8):
    """La doble hélice, girando, y dos listas de letras."""
    t = Tex(); t.rect(0, 0, 15, 15, R(ADN, 0)); t.border(0, 0, 15, 15, R(STEEL, 6), R(STEEL, 3))
    for x in range(2, 14):
        for y in (3, 7, 11):
            if h2(x, y, 8010) > 0.4:
                t.px(x, y + (0 if y < 11 else 2), R(ADN, 2 + (h2(x, y + (fr if y == 3 else 0), 8011) > 0.6)))
    for x in range(2, 14):
        a = x * 0.75 + fr * 2 * math.pi / n; y0, y1 = 7.5 + 3.6 * math.sin(a), 7.5 - 3.6 * math.sin(a)
        if x % 2 == 0:
            for y in range(int(min(y0, y1)) + 1, int(max(y0, y1)) + 1):
                t.px(x, y, R(ADN, 5))
        t.px(x, round(y0), R(CYAN, 9 if math.cos(a) > 0 else 6)); t.px(x, round(y1), R(ADN, 8 if math.cos(a) < 0 else 6))
    return t


def tira_de(fs):
    """Varias imágenes una debajo de otra, para animarlas."""
    im = Image.new('RGBA', (16, 16 * len(fs)))
    for i, f in enumerate(fs):
        im.paste(f.img(), (0, 16 * i))
    return im


def guardar_tira(fs, nombre, tiempo):
    p = f'{px.OUT}/textures/block/{nombre}.png'; tira_de(fs).save(p); json.dump({'animation': {'frametime': tiempo}}, open(p + '.mcmeta', 'w'), indent=2)


def liso(c, borde=None, ruido=0, seed=1):
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, shade(c, (h2(x, y, seed) - 0.5) * ruido))
    if borde:
        t.border(0, 0, 15, 15, borde)
    return t


def liquido(fr=0):
    """El líquido de la cápsula: casi transparente, con hilos más claros que suben."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = h2(x // 2, (y + fr * 2) % 16 // 4, 8020); c = R(ADN, 7 if k > 0.8 else 6 if k > 0.45 else 5)
            t.px(x, y, (c[0], c[1], c[2], 96 if k > 0.8 else 74))
    return t


LABT = dict(lisa='lab_lisa', banda='lab_banda', panel='lab_panel', pant='lab_pantalla', osc='avioneta_oscura', acero='avioneta_acero', graf='avioneta_grafito', aviso='avioneta_naranja', cian='lab_luz_cian',
            mora='lab_luz', verde='lab_luz_verde', cobre='lab_cobre', laton='create:block/brass_block', particle='lab_lisa')
ENT = dict(uv=[0, 0, 16, 16])


def bajar(e, s):
    """El mismo elemento, s píxeles más abajo."""
    e = dict(e, **{'from': [e['from'][0], e['from'][1] - s, e['from'][2]], 'to': [e['to'][0], e['to'][1] - s, e['to'][2]]})
    if 'rotation' in e:
        o = e['rotation']['origin']
        e['rotation'] = dict(e['rotation'], origin=[o[0], o[1] - s, o[2]])
    return e


def build_laboratorio():
    for n in ('lisa', 'banda', 'panel'):
        save(lab_chapa(n), 'lab_' + n)
    save(metal(COPPER, 6, 8001), 'lab_cobre')
    guardar_tira([lab_pantalla(i) for i in range(8)], 'lab_pantalla', 3)
    guardar_tira([liquido(i) for i in range(8)], 'lab_liquido', 4)
    save(luz(R(ADN, 6), R(ADN, 8)), 'lab_luz'); save(luz(R(CYAN, 8), R(CYAN, 10)), 'lab_luz_cian'); save(luz(R(VERDEL, 5), R(VERDEL, 7)), 'lab_luz_verde')
    t = Tex(); t.rect(0, 0, 15, 15, (190, 214, 236, 40)); t.border(0, 0, 15, 15, (225, 238, 250, 120))
    for i in range(5):
        t.px(3 + i, 11 - i, (255, 255, 255, 120)); t.px(4 + i, 11 - i, (255, 255, 255, 80))
    save(t, 'lab_cristal')
    # ------------------------------------------------ la base y la espalda, de 0 a 64
    E = []; a = E.append
    a(bv((-23.6, 0, -23.6), (23.6, 4, 23.6), '#osc', up='#graf'))
    for s in (-1, 1):
        a(bv((s * 23 - 1, 0, -24), (s * 23 + 1, 5, 24), '#acero')); a(bv((-24, 0, s * 23 - 1), (24, 5, s * 23 + 1), '#acero'))
    E += oct_y(18, 4, 7, '#lisa') + oct_y(18.6, 4, 5.4, '#acero') + oct_y(16.4, 7, 8, '#mora', brillo=('up',)) + oct_y(14.6, 8, 8.6, '#osc')
    # las dos columnas de atrás, con sus tubos de cristal, y el armario que las une
    a(bv((-12, 4, -24), (12, 50, -17), '#panel')); a(bv((-12.6, 4, -23.6), (12.6, 8, -16.4), '#acero')); a(bv((-12.6, 30, -23.6), (12.6, 33, -16.4), '#banda'))
    for x in (-6, 0, 6):
        a(bv((x - 1, 10, -17.4), (x + 1, 28, -16.6), '#mora' if x else '#cian', brillo='todo'))
    for s in (-1, 1):
        c = (s * 17, -17)
        E += oct_y(6.4, 4, 12, '#lisa', c) + oct_y(6.8, 5, 7, '#acero', c) + oct_y(6.8, 10.4, 12, '#banda', c) + oct_y(6.4, 46, 54, '#lisa', c) + oct_y(6.8, 46, 47.6, '#banda', c) + oct_y(6.8, 52, 54, '#acero', c)
        for g in (0, 90, 180, 270):
            dx, dz = 5.6 * math.cos(math.radians(g + 45)), 5.6 * math.sin(math.radians(g + 45))
            a(bv((c[0] + dx - 0.5, 12, c[1] + dz - 0.5), (c[0] + dx + 0.5, 46, c[1] + dz + 0.5), '#acero'))
        # el tubo grueso que va de cada columna a la tapa
        a(bv((s * 17 - 2, 54, -19), (s * 17 + 2, 59, -15), '#cobre')); a(bv((min(s * 17, s * 9), 56, -18.6), (max(s * 17, s * 9), 59.6, -15.4), '#cobre')); a(bv((s * 13 - 0.8, 55.4, -19.2), (s * 13 + 0.8, 60.2, -14.8), '#acero'))
        # las costillas de delante, que sujetan la tapa
        a(bv((s * 19 - 2, 4, 12), (s * 19 + 2, 52, 16), '#lisa')); a(bv((s * 19 - 2.5, 14, 11.5), (s * 19 + 2.5, 17, 16.5), '#banda')); a(bv((s * 19 - 2.5, 42, 11.5), (s * 19 + 2.5, 45, 16.5), '#banda'))
        a(bv((s * 19 - 0.7, 19, 15.8), (s * 19 + 0.7, 40, 16.4), '#mora', brillo='todo')); a(bv((s * 21 - 0.3, 19, 13.3), (s * 21 + 0.3, 40, 14.7), '#mora', brillo='todo'))
        a(bv((min(s * 21, s * 12), 50, 11), (max(s * 21, s * 12), 54, 17), '#acero'))
        a(bv((min(s * 21, s * 15), 4, 10), (max(s * 21, s * 15), 9, 18), '#osc'))
    # ------------------------------------------------ la tapa, de 50 a 64
    E += oct_y(17, 50, 53, '#acero') + oct_y(16.4, 53, 58, '#lisa') + oct_y(17, 57, 59, '#banda') + oct_y(13, 59, 62, '#osc') + oct_y(8, 62, 63.6, '#acero') + oct_y(13.6, 49.4, 50, '#mora', brillo=('down',))
    for s in (-1, 1):
        a(bv((s * 9 - 1.5, 59, -1.5), (s * 9 + 1.5, 63, 1.5), '#cobre')); a(bv((s * 10 - 0.8, 62, 6), (s * 10 + 0.8, 64, 7.6), '#mora' if s < 0 else '#cian', brillo='todo'))
    # ------------------------------------------------ la consola, delante, baja para no tapar la cápsula
    a(bv((-9, 4, 18), (9, 12, 23.4), '#lisa')); a(bv((-9.6, 4, 22.6), (9.6, 6, 24), '#aviso'))
    a(bv((-8, 11, 18.4), (8, 12.6, 24), '#osc', rot=('x', 22.5, (0, 12, 18.4)))); a(bv((-7, 12.6, 19), (1, 13, 23.9), '#osc', rot=('x', 22.5, (0, 12, 18.4)), up=fc('#pant', glow=True, **ENT)))
    for i in range(6):
        a(bv((2.4 + i % 3 * 1.9, 12.6, 19.8 + i // 3 * 2.4), (3.6 + i % 3 * 1.9, 13.1, 21.2 + i // 3 * 2.4), ('#cian', '#mora', '#verde')[(i * 2 + i // 3) % 3], rot=('x', 22.5, (0, 12, 18.4)), brillo='todo'))
    # las dos bandejas de las muestras
    for s in (-1, 1):
        a(bv((s * 13 - 3, 4, 17.6), (s * 13 + 3, 10, 22.6), '#panel')); a(bv((s * 13 - 2.4, 10, 18.2), (s * 13 + 2.4, 10.6, 22), '#osc')); a(bv((s * 13 - 0.8, 10.4, 19.2), (s * 13 + 0.8, 14.4, 20.8), '#mora' if s < 0 else '#cian', brillo='todo'))
        a(bv((s * 13 - 1, 14.4, 19), (s * 13 + 1, 15.2, 21), '#acero'))
    # un modelo solo puede ir de -16 a 32: la máquina mide 64 de alto, así que va en tres trozos, y los de arriba van bajados
    trozos = {0: [], 12: [], 24: []}
    for e in E:
        cae = next(k for k in trozos if e['from'][1] - k >= -16 and e['to'][1] - k <= 32)
        trozos[cae].append(bajar(e, cae))
    for s, n in ((0, 'base'), (12, 'medio'), (24, 'alto')):
        modelo('laboratorio_' + n, LABT, trozos[s])
    # el cristal: la cápsula y los dos tubos
    E = [bajar(e, 12) for e in oct_y(13.8, 8.6, 49.6, '#cristal', sin=('up', 'down'))]
    modelo('laboratorio_cristal', dict(cristal='lab_cristal', particle='lab_cristal'), E, rt='minecraft:translucent')
    modelo('laboratorio_tubo', dict(cristal='lab_cristal', particle='lab_cristal'), oct_y(5.2, 0, 34, '#cristal', sin=('up', 'down')), rt='minecraft:translucent')
    # el líquido, de un píxel de alto: se estira al dibujarlo
    modelo('laboratorio_liquido', dict(liq='lab_liquido', particle='lab_liquido'), oct_y(13.2, 0, 16, '#liq', sin=('down',)), rt='minecraft:translucent')
    # la doble hélice de los tubos: 34 de alto
    E = []; a = E.append
    for i in range(17):
        g = i * 22.5; k = round(g / 22.5) % 8; ang = (0, 22.5, 45, None, None, None, -45, -22.5)[k]
        y = i * 2
        dx, dz = 3.2 * math.cos(math.radians(g)), 3.2 * math.sin(math.radians(g))
        a(bv((dx - 0.8, y, dz - 0.8), (dx + 0.8, y + 2.2, dz + 0.8), '#mora', brillo='todo')); a(bv((-dx - 0.8, y, -dz - 0.8), (-dx + 0.8, y + 2.2, -dz + 0.8), '#cian', brillo='todo'))
        # el peldaño: siete daditos, que un giro de 67 grados no se puede en un modelo
        if i % 2 == 0:
            for j in (-0.6, -0.3, 0, 0.3, 0.6):
                a(bv((dx * j - 0.4, y + 0.7, dz * j - 0.4), (dx * j + 0.4, y + 1.3, dz * j + 0.4), '#blanca', brillo='todo'))
    modelo('laboratorio_helice', dict(LABT, blanca='avioneta_blanca'), E)
    # el anillo que repasa la cápsula de arriba abajo
    E = aro_y(17.4, -1.4, 1.4, 2, '#lisa') + aro_y(15.6, -0.5, 0.5, 0.5, '#mora', brillo='todo') + aro_y(17.8, -0.5, 0.5, 0.5, '#acero'); a = E.append
    for g in (0, 45):
        q = ('y', g, (0, 0, 0)) if g else None
        for s in (-1, 1):
            a(bv((s * 16.6 - 1.4, -2, -2), (s * 16.6 + 1.4, 2, 2), '#osc', rot=q)); a(bv((-2, -2, s * 16.6 - 1.4), (2, 2, s * 16.6 + 1.4), '#osc', rot=q))
    modelo('laboratorio_anillo', LABT, E)
    modelo('laboratorio_genetico', LABT, [pieza((0, 0, 0), (16, 16, 16), '#lisa')])
    blockstate('laboratorio_genetico', {'variants': {'': B('laboratorio_genetico')}})


# ====================================================================== lo que le crece a la quimera
# (8, 8, 8) es el centro de la espalda a la altura de los hombros; mira hacia -z y su medio cuerpo mide 5 de ancho.
PEL = ramp('#4a4a4a', '#6a6a6a', '#8a8a8a', '#a6a6a6', '#c0c0c0', '#d6d6d6', '#eaeaea', '#ffffff')
QUITINA = ramp('#0f1408', '#1d2610', '#2e3c19', '#435624', '#5c7532', '#7a9845', '#9fbf60', '#c9e08d')
CARNE = ramp('#2a0d10', '#451820', '#652633', '#873a49', '#a85564', '#c67a85', '#e2a9ae')
SCULK = ramp('#04090d', '#071318', '#0b1f26', '#103039', '#17454f', '#1f7a80', '#2fc4c4', '#8ff6ee')
HUESOQ = ramp('#5d5340', '#7d7159', '#9d9073', '#bcaf8f', '#d6cbad', '#ebe3ca', '#faf5e6')
MAD = ramp('#2b1a0d', '#432a16', '#5e3c20', '#7a502c', '#96673b', '#b2814f', '#cb9d6a')
JOYA = ramp('#1a0530', '#33105c', '#551c93', '#7d30c9', '#a552ec', '#cb86fb', '#efcaff')


def vp(f, t, tex, rot=None, tinte=False, **k):
    """Una pieza contada desde el hombro. rot: (eje, ángulo, punto)."""
    q = lambda p: tuple(c + 8 for c in p); e = pieza(q(f), q(t), tex, rot=giro(rot[0], rot[1], q(rot[2])) if rot else None, **k)
    if tinte:
        for c in e['faces'].values():
            c['tintindex'] = 0
    return e


def rugoso(r, base, seed, veta=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = base + (h2(x, y, seed) > 0.72) - (h2(x, y, seed + 1) > 0.78) + (veta and (y % veta == 0)) - (veta and (y % veta == veta - 1))
            t.px(x, y, R(r, max(0, min(len(r) - 1, int(k)))))
    return t


def membrana():
    """El ala: los dedos marcados y la piel fina entre ellos, en gris para poder teñirla. Hueca por el borde de atrás."""
    t = Tex(); hondo = lambda x: 15 - int(2.6 * abs(math.sin((x + 0.5) * math.pi / 5.4)))
    for y in range(16):
        for x in range(16):
            if y <= hondo(x):
                t.px(x, y, R(PEL, 3 + (h2(x // 2, y // 3, 8101) > 0.6) - (y > hondo(x) - 2)))
    for x in (0, 5, 10, 15):
        for y in range(16):
            t.px(x, y, R(PEL, 6)) if y <= 15 else None
    t.hline(0, 15, 0, R(PEL, 7)); t.hline(0, 15, 1, R(PEL, 5))
    return t


def aleta():
    t = Tex()
    for y in range(16):
        for x in range(16):
            if y >= 15 - int((x + 1) * 0.95 + 1.2 * math.sin(x * 1.4)):
                t.px(x, y, R(BLUE, 6 + (x % 3 == 0) * 2 - (x % 3 == 1)))
    return t


def build_piezas():
    save(membrana(), 'quimera_membrana'); save(rugoso(PEL, 4, 8110), 'quimera_hueso_gris'); save(aleta(), 'quimera_aleta'); save(rugoso(QUITINA, 4, 8111, 4), 'quimera_quitina'); save(rugoso(CARNE, 3, 8112, 5), 'quimera_carne')
    save(rugoso(SCULK, 2, 8113), 'quimera_sculk'); save(rugoso(HUESOQ, 4, 8114, 4), 'quimera_hueso'); save(rugoso(MAD, 3, 8115, 4), 'quimera_madera'); save(rugoso(JOYA, 3, 8116), 'quimera_joya')
    save(rugoso(HIELO, 6, 8117), 'quimera_hielo'); save(liso(R(SCULK, 6), R(SCULK, 7)), 'quimera_sonido'); save(rugoso(BLUE, 5, 8118), 'quimera_azul'); save(rugoso(HAZ, 4, 8119), 'quimera_amarilla')
    save(rugoso(RED, 5, 8120), 'quimera_roja'); save(rugoso(ramp('#1b1210', '#2c1d18', '#40291f', '#573626', '#70452d'), 2, 8121), 'quimera_piedra'); save(liso(R(AMBER, 6), R(AMBER, 8)), 'quimera_ascua')
    P = dict(mem='quimera_membrana', gris='quimera_hueso_gris', aleta='quimera_aleta', qui='quimera_quitina', carne='quimera_carne', sculk='quimera_sculk', hueso='quimera_hueso', mad='quimera_madera', joya='quimera_joya', hielo='quimera_hielo',
             son='quimera_sonido', azul='quimera_azul', ama='quimera_amarilla', roja='quimera_roja', piedra='quimera_piedra', ascua='quimera_ascua', acero='avioneta_acero', osc='avioneta_oscura', cuero='avioneta_cuero', laton='create:block/brass_block',
             fuego='minecraft:block/fire_0', fuego1='minecraft:block/fire_1', papel='avioneta_blanca', hierba='minecraft:block/moss_block', particle='quimera_hueso')
    quien = lambda n, E, rt='minecraft:cutout': modelo('quimera_' + n, P, E, rt=rt)
    ent = lambda t, **k: fc(t, uv=[0, 0, 16, 16], **k)
    # el ala izquierda (hacia +x) en dos partes: gira cada una por (8, 8, 8)
    E = [vp((0, -1, -1.2), (12, 0.8, 1), '#gris', tinte=True), vp((10.8, -1.5, -1.7), (13.2, 1.3, 1.5), '#gris', tinte=True)]
    m = vp((0, -0.15, 0), (12, 0.05, 15), '#mem', sin=('north', 'south', 'east', 'west'), tinte=True)
    for c in ('up', 'down'):
        m['faces'][c]['uv'] = [0, 0, 16, 16] if c == 'up' else [0, 16, 16, 0]
    quien('ala', E + [m])
    E = [vp((0, -0.8, -1), (14, 0.6, 0.8), '#gris', tinte=True), vp((13.4, -0.6, -2), (15, 0.4, 0.4), '#hueso')]
    m = vp((0, -0.15, 0), (14, 0.05, 15), '#mem', sin=('north', 'south', 'east', 'west'), tinte=True)
    for c in ('up', 'down'):
        m['faces'][c]['uv'] = [0, 0, 16, 16] if c == 'up' else [0, 16, 16, 0]
    quien('ala2', E + [m])
    ambos = lambda f: [e for s in (-1, 1) for e in f(s)]
    def lados(s, f, t):
        return (min(s * f[0], s * t[0]), f[1], f[2]), (max(s * f[0], s * t[0]), t[1], t[2])
    L = lambda s, f, t, tex, **k: vp(*lados(s, f, t), tex, **k)
    # salto: patas de saltamontes
    quien('salto', ambos(lambda s: [L(s, (4.6, -5, 5), (7, 1, 9), '#qui'), L(s, (5, -1, 6), (7.4, 12, 9.4), '#qui', rot=('x', 45, (0, 0, 7.6))), L(s, (5.4, 0, 15), (7, 1.6, 17.6), '#ama'),
                                    L(s, (5.6, -13, 14.6), (6.8, 8.4, 16), '#qui', rot=('x', -22.5, (0, 8, 15.4))), L(s, (5.2, -13, 16.4), (7.2, -11.4, 24), '#qui')]))
    # velocidad: una cresta echada hacia atrás y alerones
    quien('velocidad', [vp((-0.7, -1, z), (0.7, 5.6 - i * 0.7, z + 3.4), '#ama' if i % 2 == 0 else '#papel', rot=('x', -45, (0, 0, z + 1))) for i, z in enumerate((-4, 0, 4, 8, 12))]
          + ambos(lambda s: [L(s, (4.6, -4, 4), (5.6, -1, 14), '#ama'), L(s, (4.8, -3.4, 12), (5.8, 1.4, 17), '#ama', rot=('x', 22.5, (0, -2, 12))), L(s, (5, -7.4, 0), (5.7, -6, 12), '#papel')]))
    # acuático: la aleta de arriba y las de los lados
    al = vp((-0.2, -1, -4), (0.2, 12, 11), '#aleta', sin=('north', 'south', 'up', 'down'))
    al['faces']['east'] = ent('#aleta'); al['faces']['west'] = fc('#aleta', uv=[16, 0, 0, 16])
    def lateral(s):
        e = L(s, (4.6, -5.2, -1), (15, -4.8, 9), '#aleta', sin=('north', 'south', 'east', 'west'), rot=('z', -22.5 * s, (s * 4.6, -5, 0)))
        e['faces']['up'] = fc('#aleta', uv=[0, 16, 16, 0] if s > 0 else [16, 16, 0, 0]); e['faces']['down'] = fc('#aleta', uv=[0, 0, 16, 16] if s > 0 else [16, 0, 0, 16])
        return [e, L(s, (4.4, -5.8, -1.6), (12, -4.4, 0), '#azul', rot=('z', -22.5 * s, (s * 4.6, -5, 0)))]
    quien('acuatico', [al, vp((-0.8, -1, -5), (0.8, 1.6, 11), '#azul')] + ambos(lateral))
    # fuerza: placas de hueso y dos púas en los hombros
    quien('fuerza', [vp((s * 2.2 - 0.8, -1, z), (s * 2.2 + 0.8, h, z + 4), '#hueso', rot=('z', -22.5 * s, (s * 2.2, 0, 0))) for i, (z, h) in enumerate(((-5, 5), (0, 7.4), (5, 6.6), (10, 4.6))) for s in (-1, 1)]
          + ambos(lambda s: [L(s, (4, -4, -4), (8, 0.8, 1.6), '#hueso'), L(s, (6.8, -1.6, -2.6), (12.6, 0.6, 0.2), '#hueso', rot=('z', 22.5 * s, (s * 7, 0, 0))), L(s, (12, 1, -2), (15, 2.4, -0.4), '#papel', rot=('z', 22.5 * s, (s * 7, 0, 0)))]))
    # fuego: el lomo de piedra con ascuas, y llamas de verdad
    ll = []
    for z, tx, h in ((-3, '#fuego', 11), (3, '#fuego1', 15), (9, '#fuego', 12)):
        for g in (45, -45):
            e = vp((-5.5, 0.6, z - 0.05), (5.5, h, z + 0.05), tx, sin=('up', 'down', 'east', 'west'), rot=('y', g, (0, 0, z)), brillo='todo'); e['shade'] = False
            for c in ('north', 'south'):
                e['faces'][c]['uv'] = [0, 0, 16, 16]
            ll.append(e)
    quien('fuego', [vp((-3.6, -1, z), (3.6, 1.4 + i % 2 * 0.8, z + 3.6), '#piedra') for i, z in enumerate((-6, -2, 2, 6, 10))] + [vp((-2, 0.6, z), (2, 1.7, z + 1), '#ascua', brillo='todo') for z in (-2.6, 1.4, 5.4, 9.4)] + ll)
    # hielo: un ramo de cristales
    quien('hielo', [vp((x - w, -1, z - w), (x + w, h, z + w), '#hielo', rot=(eje, g, (x, 0, z)) if g else None) for x, z, w, h, eje, g in ((0, 0, 1.8, 13, 'y', 45), (-2.6, 2, 1.3, 9, 'z', 22.5), (2.8, -1, 1.2, 8.4, 'z', -22.5), (0.6, 5, 1.6, 11, 'x', 22.5),
                                                                                          (-1.6, -4, 1.1, 7, 'x', -22.5), (-3, 8, 1, 6.4, 'z', 45), (3, 7, 1.1, 7.6, 'z', -22.5), (0, 11, 1.2, 7, 'x', 22.5))])
    # portal: cristales que flotan y giran alrededor (se dibujan girando)
    quien('teletransporte', [vp((x - 0.9, y - 2.4, z - 0.9), (x + 0.9, y + 2.4, z + 0.9), '#joya', rot=('y', 45, (x, y, z)), brillo='todo') for x, y, z in ((10, 0, 0), (-10, 3, 0), (0, 1, 10), (0, 4, -10))]
          + [vp((x - 0.5, y - 1.2, z - 0.5), (x + 0.5, y + 1.2, z + 0.5), '#son', brillo='todo') for x, y, z in ((7, 5, 7), (-7, 0, 7), (7, 2, -7), (-7, 6, -7))])
    # explosivo: dos cartuchos atados y la mecha
    quien('explosivo', [e for x in (-2.6, 2.6) for e in (vp((x - 2.4, -0.6, -3), (x + 2.4, 4.2, 10), '#roja'), vp((x - 2.6, -0.8, -3.6), (x + 2.6, 4.4, -2.4), '#osc'), vp((x - 2.6, -0.8, 9.4), (x + 2.6, 4.4, 10.6), '#osc'))]
          + [vp((-5.6, -1, 0), (5.6, 4.8, 1.4), '#cuero'), vp((-5.6, -1, 6), (5.6, 4.8, 7.4), '#cuero'), vp((-5.2, 1, 1.6), (5.2, 2.6, 5.8), '#papel'), vp((-0.4, 4, 3), (0.4, 8.4, 3.8), '#mad', rot=('x', 22.5, (0, 4, 3))), vp((-0.9, 8, 4), (0.9, 9.8, 5.8), '#ascua', brillo='todo')])
    # sónico: dos cuernos de sculk que brillan
    quien('sonico', ambos(lambda s: [L(s, (1.6, -1, -4), (4.2, 6, -1.4), '#sculk', rot=('z', -22.5 * s, (s * 2, 0, 0))), L(s, (4.2, 5, -4), (6.8, 12, -1.4), '#sculk'), L(s, (6.6, 7, -3.6), (10.4, 9, -1.8), '#sculk'), L(s, (9, 8.6, -3.6), (10.6, 13.6, -1.8), '#sculk'),
                                     L(s, (4.8, 11.6, -3.4), (6.2, 13.4, -2), '#son', brillo='todo'), L(s, (9.2, 13.4, -3.3), (10.4, 15, -2.1), '#son', brillo='todo')])
          + [vp((-3.4, -1, z), (3.4, 0.9, z + 3), '#sculk') for z in (0, 5, 10)] + [vp((-1.6, 0.8, z + 0.8), (1.6, 1.2, z + 2.2), '#son', brillo='todo') for z in (0, 5, 10)])
    # veneno: la cola de escorpión, que se curva por encima
    quien('veneno', [vp((-1.8, -1.6, 10), (1.8, 2, 15), '#qui'), vp((-1.7, 0, 13.4), (1.7, 7, 16.8), '#qui'), vp((-1.6, 6, 13.8), (1.6, 13, 16.8), '#qui', rot=('x', 22.5, (0, 6.4, 15.4))), vp((-1.5, 13, 9.6), (1.5, 16, 17), '#qui', rot=('x', -22.5, (0, 14, 16))),
                       vp((-1.9, 11.6, 3.6), (1.9, 15.6, 9), '#qui'), vp((-0.8, 9, 1.6), (0.8, 13.4, 3.8), '#osc', rot=('x', 22.5, (0, 13, 3))), vp((-0.5, 7.4, 1.2), (0.5, 9.4, 2.4), '#son', brillo='todo')]
          + [vp((-2.6, -1, z), (2.6, 1, z + 3), '#qui') for z in (-3, 1, 5)])
    # trepador: cuatro patas de araña
    quien('trepar', [e for s in (-1, 1) for z, g in ((-2, 22.5), (5, -22.5)) for e in (L(s, (4, -2, z), (14, -0.4, z + 1.6), '#qui', rot=('z', 22.5 * s, (s * 4, -1, 0))), L(s, (12.4, -9, z), (13.8, 4, z + 1.4), '#qui', rot=('z', 22.5 * s, (s * 13, 3, 0))), L(s, (15.4, -13, z + 0.2), (16.4, -8, z + 1.2), '#osc'))]
          + [vp((-3, -1, -3), (3, 1.2, 8), '#qui'), vp((-1, 1, -1), (1, 1.6, 1), '#roja', brillo='todo'), vp((-0.6, 1, 2), (0.6, 1.5, 6), '#roja', brillo='todo')])
    # bodega: dos cofres y las correas
    quien('bodega', ambos(lambda s: [L(s, (4.8, -8, 0), (11, -1, 11), '#mad'), L(s, (4.7, -3.6, -0.3), (11.3, -2.8, 11.3), '#osc'), L(s, (11, -4.6, 4.4), (12, -1.8, 6.6), '#laton'), L(s, (4.8, -8.3, 1.4), (11.3, -0.7, 2.6), '#acero'), L(s, (4.8, -8.3, 8.4), (11.3, -0.7, 9.6), '#acero')])
          + [vp((-5.4, -0.9, 2.4), (5.4, 0.7, 4), '#cuero'), vp((-5.4, -0.9, 7.4), (5.4, 0.7, 9), '#cuero'), vp((-4, 0.4, 1.6), (4, 3.4, 9.6), '#papel'), vp((-4.2, 0.4, 3), (4.2, 3.7, 4), '#cuero'), vp((-4.2, 0.4, 7), (4.2, 3.7, 8), '#cuero')])
    # tirador: el carcaj, con las flechas asomando, y un arco cruzado
    quien('tirador', [vp((-3, -1, 0), (3, 4.6, 11), '#cuero', rot=('x', 22.5, (0, 0, 8))), vp((-3.4, -1.4, 0), (3.4, 5, 1.4), '#laton', rot=('x', 22.5, (0, 0, 8)))]
          + [e for x, y in ((-1.8, 0.4), (0, 2.6), (1.8, 0.6), (-0.8, 1.4), (1, 3.4)) for e in (vp((x - 0.3, y, -5), (x + 0.3, y + 0.6, 1), '#mad', rot=('x', 22.5, (0, 0, 8))), vp((x - 0.9, y - 0.3, -6), (x + 0.9, y + 0.9, -3.4), '#papel', rot=('x', 22.5, (0, 0, 8))))]
          + ambos(lambda s: [L(s, (4.8, -6, 1), (6, 3, 2.6), '#hueso'), L(s, (4.8, 2, 2), (6, 7, 3.4), '#hueso', rot=('x', 22.5, (0, 3, 2))), L(s, (4.8, -10, 2), (6, -5, 3.4), '#hueso', rot=('x', -22.5, (0, -6, 2)))]))
    # granja: un trozo de prado con flores
    cruz = lambda x, z, h, tx: [dict(vp((x - 4, 1, z - 0.02), (x + 4, 1 + h, z + 0.02), tx, sin=('up', 'down', 'east', 'west'), rot=('y', g, (x, 0, z))), shade=False) for g in (45, -45)]
    G = [vp((-5, -1.4, -5), (5, 1, 12), '#hierba'), vp((-6, -3, -2), (-4.6, 0.6, 5), '#hierba'), vp((4.6, -3.6, 2), (6, 0.6, 10), '#hierba')]
    for x, z, tx in ((-2, -2, '#flor'), (2.4, 2, '#seta'), (-2.2, 6, '#flor2'), (2, 9, '#flor3')):
        for e in cruz(x, z, 8, tx):
            for c in e['faces'].values():
                c['uv'] = [0, 0, 16, 16]
            G.append(e)
    P.update(flor='minecraft:block/poppy', seta='minecraft:block/red_mushroom', flor2='minecraft:block/dandelion', flor3='minecraft:block/cornflower'); quien('granja', G)
    # la silla de las monturas: su asiento está en (8, 8, 8)
    quien('silla', [vp((-5.4, -1.2, -5), (5.4, 0.8, 6), '#cuero'), vp((-3.4, 0.6, -4.4), (3.4, 1.6, 4.6), '#cuero'), vp((-3.4, 1, 4), (3.4, 3.4, 5.8), '#cuero'), vp((-1.2, 1, -5.4), (1.2, 4, -3.6), '#laton'), vp((-5.7, -7, -1), (-5, 0, 1.4), '#cuero'), vp((5, -7, -1), (5.7, 0, 1.4), '#cuero'),
                    vp((-6.4, -9, -1.6), (-4.6, -7, 2), '#laton'), vp((4.6, -9, -1.6), (6.4, -7, 2), '#laton')])


# ====================================================================== objetos
def objeto(nombre, capas=None, padre='generated'):
    item_model(nombre, {'parent': 'minecraft:item/' + padre, 'textures': {f'layer{i}': 'voltaje:item/' + c for i, c in enumerate(capas or [nombre])}})


def icono_de(m, nombre, yaw, pitch, esc, centro, tam=640, lado=32):
    from render import render
    im = render(m, tam, yaw=yaw, pitch=pitch, scale=esc, centro=centro, bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').point(lambda v: 255 if v > 60 else 0).getbbox()); k = lado / max(im.size); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 120, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (lado, lado)); w.paste(im, ((lado - im.width) // 2, (lado - im.height) // 2)); w.save(f'{px.OUT}/textures/item/{nombre}.png'); objeto(nombre)


def lab_montado(nivel=1.0):
    from iconos_vehiculos import colocar
    D = 'voltaje:block/laboratorio_'; m = [colocar(D + n, (8, -8, 8), (0, s, 0)) for n, s in (('base', 0), ('medio', 12), ('alto', 24))]
    for s in (-1, 1):
        m.append(colocar(D + 'helice', (8, -8, 8), (s * 17, 12, -17)))
    m.append(colocar(D + 'anillo', (8, -8, 8), (0, 36, 0)))
    m += [colocar(D + 'cristal', (8, -8, 8), (0, 12, 0))] + [colocar(D + 'tubo', (8, -8, 8), (s * 17, 12, -17)) for s in (-1, 1)]
    return m


def build_objetos23():
    pal = {'K': R(STEEL, 1), 's': R(STEEL, 6), 'S': R(STEEL, 10), 'w': R(STEEL, 12), 'v': R(ADN, 4), 'V': R(ADN, 6), 'L': R(ADN, 8), 'o': R(HAZ, 4), 'O': R(HAZ, 5), 'g': (196, 214, 230, 170), 'G': (235, 244, 252, 210), 'b': R(BRASS, 4), 'B': R(BRASS, 7), 'k': R(BRASS, 1)}
    pinta(['............KK..',
           '...........KSwK.',
           '..........KSwK..',
           '.........KKwKK..',
           '........KsSKwsK.',
           '.......KgVGKsK..',
           '......KgVLgGK...',
           '.....KgVLvgK....',
           '....KoVLvgK.....',
           '...KoOLvgK......',
           '...KgOvgK.......',
           '....KsOK........',
           '...KSKK.........',
           '..KSK...........',
           '.KS.............',
           'K...............'], pal, 'jeringuilla'); objeto('jeringuilla', padre='handheld')
    # el tubo de ensayo: el líquido va aparte, en gris, para teñirlo con el color del bicho
    pinta(['......KKKK......',
           '.....KssSwK.....',
           '.....KsSSwK.....',
           '......KKKK......',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '.....KG..gK.....',
           '......KggK......',
           '.......KK.......'], pal, 'muestra_adn')
    q = {'1': (150, 150, 150, 255), '2': (190, 190, 190, 255), '3': (225, 225, 225, 255), '4': (255, 255, 255, 255)}
    pinta(['................'] * 6 + ['......3443......',
           '......4231......',
           '......2142......',
           '......1324......',
           '......2432......',
           '......4231......',
           '......2142......',
           '......1321......',
           '.......21.......',
           '................'], q, 'muestra_adn_liquido')
    objeto('muestra_adn', ['muestra_adn_liquido', 'muestra_adn'])
    pinta(['................',
           '................',
           '...........KK...',
           '..........KvVK..',
           '.........K.KK.K.',
           '.........K....K.',
           '..KKKKKKKKK..K..',
           '.KBBBBBBBBBKK...',
           'KBwBBKkkKBBbK...',
           'KBBBbKkkKBBbK...',
           'KkkkBBBBBBbbK...',
           '.KKkBBBBBBbK....',
           '...KbBBBbbK.....',
           '....KbbbbK......',
           '.....KKKK.......',
           '................'], {**pal, 'w': R(BRASS, 9)}, 'silbato'); objeto('silbato', padre='handheld')


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    im = Image.new('RGBA', (1800, 1640), (40, 44, 52, 255))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    n = lab_montado()
    pon(n, 0, 0, 620, yaw=325, pitch=18, scale=7.4, centro=(0, 32, 0)); pon(n, 620, 0, 560, yaw=0, pitch=6, scale=7.4, centro=(0, 32, 0)); pon(n, 1200, 0, 560, yaw=205, pitch=20, scale=7, centro=(0, 32, 0))
    ps = ['ala', 'ala2', 'salto', 'velocidad', 'acuatico', 'fuerza', 'fuego', 'hielo', 'teletransporte', 'explosivo', 'sonico', 'veneno', 'trepar', 'bodega', 'tirador', 'granja', 'silla']
    cuerpo = {'textures': {'c': 'voltaje:block/quimera_hueso_gris'}, 'elements': [vp((-5, -9, -7), (5, 0, 14), '#c')]}
    for i, p in enumerate(ps):
        m = [('voltaje:block/quimera_' + p, 0, 0)] + ([(cuerpo, 0, 0)] if i > 1 else [])
        pon(m, (i % 6) * 300, 630 + (i // 6) * 300, 300, yaw=215, pitch=28, scale=7.4, centro=(8, 8, 10))
    for i, k in enumerate(('laboratorio_genetico', 'jeringuilla', 'muestra_adn_liquido', 'muestra_adn', 'silbato')):
        q = Image.open(f'{px.OUT}/textures/item/{k}.png').convert('RGBA').resize((110, 110), 0); im.paste(q, (20 + i * 120, 1525), q)
    im.convert('RGB').save(salida)


def build23():
    build_laboratorio(); build_piezas(); build_objetos23(); icono_de(lab_montado(), 'laboratorio_genetico', 325, 16, 7.4, (0, 32, 0))


if __name__ == '__main__':
    import sys
    build23()
    if len(sys.argv) > 2:
        ver(sys.argv[2])

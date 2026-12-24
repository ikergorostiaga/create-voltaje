"""Texturas y modelos de Voltaje: Espacio (tercera parte, 0.3.0): la compuerta de esclusa, el huerto, el rover, los propulsores
del traje y las rodadas.      python3 arte_espacio3.py
"""
from arte_espacio2 import *

NARANJA = ramp('#4a1d05', '#74300a', '#a4470e', '#cf6114', '#ec8024', '#fb9f45', '#ffc27a', '#ffe0b4')
HOJA = ramp('#0c2410', '#143a18', '#1f5523', '#2f7430', '#45943e', '#66b553', '#93d274', '#c5ec9f')


def espejo(els):
    """Lo mismo, visto en un espejo que parte el bloque por x = 8."""
    out = []
    for e in els:
        e = json.loads(json.dumps(e))
        a, b = e['from'][0], e['to'][0]
        e['from'][0], e['to'][0] = round(16 - b, 3), round(16 - a, 3)
        c = e['faces']
        for f in c.values():
            if 'uv' in f:
                u = f['uv']; f['uv'] = [u[2], u[1], u[0], u[3]]
        c2 = {k: v for k, v in c.items() if k not in ('east', 'west')}
        if 'east' in c:
            c2['west'] = c['east']
        if 'west' in c:
            c2['east'] = c['west']
        e['faces'] = c2
        if 'rotation' in e:
            r = e['rotation']; r['origin'][0] = 16 - r['origin'][0]
            if r['axis'] != 'x':
                r['angle'] = -r['angle']
        out.append(e)
    return out


# ====================================================================== la compuerta
def esclusa_hoja(tipo):
    """Un bloque de hoja: la mitad izquierda es lisa y la derecha acaba en el centro de la puerta, con su franja."""
    t = metal(BLANCO, 7, 1900)
    # dos paneles hundidos, uno en cada mitad
    for x0, x1 in ((0, 7), (8, 15)):
        t.vline(x0, 0, 15, R(BLANCO, 9)); t.vline(x1, 0, 15, R(BLANCO, 5))
    t.hline(0, 15, 0, R(BLANCO, 9)); t.hline(0, 15, 15, R(BLANCO, 4))
    for x0 in (1,):
        t.rect(x0 + 1, 3, x0 + 4, 12, R(BLANCO, 6)); t.border(x0, 2, x0 + 5, 13, R(BLANCO, 4), R(BLANCO, 9))
        for y in (5, 7, 9):
            t.hline(x0 + 1, x0 + 4, y, R(BLANCO, 4)); t.hline(x0 + 1, x0 + 4, y + 1, R(BLANCO, 8))
    # la franja de aviso junto al centro
    for y in range(16):
        for x in range(12, 15):
            t.px(x, y, R(NARANJA, 5) if (x + y) % 8 < 4 else R(GRAPH, 2))
    t.vline(15, 0, 15, R(RUBBER, 2)); t.vline(11, 0, 15, R(STEEL, 6))
    t.px(9, 2, R(STEEL, 10)); t.px(9, 13, R(STEEL, 10)); t.px(1, 1, R(STEEL, 9)); t.px(6, 1, R(STEEL, 9)); t.px(1, 14, R(STEEL, 6)); t.px(6, 14, R(STEEL, 6))
    if tipo == 'abajo':
        # el rodapié de goma con sus tornillos
        t.rect(0, 11, 15, 15, R(GRAPH, 4)); t.hline(0, 15, 11, R(STEEL, 8)); t.hline(0, 15, 15, R(GRAPH, 2))
        for x in range(1, 16, 4):
            t.px(x, 13, R(STEEL, 9)); t.px(x + 1, 13, R(GRAPH, 2))
        for y in range(12, 15):
            for x in range(12, 15):
                t.px(x, y, R(NARANJA, 5) if (x + y) % 8 < 4 else R(GRAPH, 2))
    return t


def esclusa_ventana():
    """El cristal del ventanuco: solo el canto y un reflejo; lo demás se ve a través."""
    t = Tex()
    for k in range(5):
        t.px(3 + k, 9 - k, (225, 245, 255, 255))
    t.px(5, 10, (200, 230, 250, 255)); t.px(6, 9, (200, 230, 250, 255))
    return t


def franja():
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(HAZ, 5 if (x + y) % 8 != 0 else 6) if (x + y) % 8 < 4 else R(GRAPH, 2 + (h2(x, y, 1903) > 0.85)))
    return t


ESC = dict(MAT, hoja='esclusa_hoja', abajo='esclusa_hoja_abajo', vid='esclusa_ventana', nar='naranja', franja='franja_aviso', verde='luz_verde', goma='grafito', particle='blanco')


def hoja(centro, tipo):
    """Medio bloque de puerta, de x = 0 a 8. centro: el lado que toca con la otra hoja."""
    tex = '#abajo' if tipo == 'abajo' else '#hoja'
    u = 8 if centro else 0
    cara = lambda x0, x1, y0, y1, vuelta: fc(tex, uv=[u + x0, 16 - y1, u + x1, 16 - y0] if not vuelta else [u + x1, 16 - y1, u + x0, 16 - y0])

    def trozo(x0, x1, y0, y1, z0=5, z1=11):
        f = {'south': cara(x0, x1, y0, y1, False), 'north': cara(x0, x1, y0, y1, True)}
        for k in ('up', 'down'):
            f[k] = fc('#acero', uv=[0, 0, x1 - x0, z1 - z0])
        for k in ('east', 'west'):
            f[k] = fc('#goma', uv=[0, 0, z1 - z0, min(16, y1 - y0)])
        return box((x0, y0, z0), (x1, y1, z1), f)

    if tipo == 'ventana':
        # el ventanuco, con su aro de acero saliente
        els = [trozo(0, 8, 0, 4), trozo(0, 8, 13, 16), trozo(0, 1, 4, 13), trozo(6, 8, 4, 13)]
        for a, b in (((0.4, 3.4, 4.6), (6.6, 4.6, 11.4)), ((0.4, 12.4, 4.6), (6.6, 13.6, 11.4)), ((0.4, 4.6, 4.6), (1.6, 12.4, 11.4)), ((5.4, 4.6, 4.6), (6.6, 12.4, 11.4))):
            els.append(pieza(a, b, '#acero'))
        els.append(box((1, 4, 7.9), (6, 13, 8.1), {'south': fc('#vid', uv=[2, 3, 9, 12]), 'north': fc('#vid', uv=[9, 3, 2, 12])}))
    else:
        els = [trozo(0, 8, 0, 16)]
        # un nervio de acero a lo largo de cada hoja
        els += [pieza((0, 13.6, 4.5), (8 if not centro else 4, 14.8, 11.5), '#acero', sin=('east', 'west') if not centro else ('west',))]
    if centro:
        els.append(pieza((7.3, 0, 4.7), (8, 16, 11.3), '#goma', sin=('up', 'down')))
    return els


def esclusa_lado():
    """El montante, con el canal por el que pasa la hoja, de x = 0 a 2."""
    els = []
    for z in ((2, 5), (11, 14)):
        els.append(pieza((0, 0, z[0]), (2, 16, z[1]), '#blanco', sin=('up', 'down')))
        fuera = z[0] - 0.4 if z[0] == 2 else z[1]
        els.append(pieza((0, 0, fuera), (1.4, 16, fuera + 0.4), '#acero', sin=('up', 'down')))
        els += [pieza((1.9, 6.6, z[0] + 0.9), (2.1, 9.4, z[1] - 0.9), '#cian', brillo='todo')]
        for y in (2, 13):
            els.append(pieza((0.4, y, fuera - 0.15), (1, y + 0.8, fuera + 0.55), '#oro'))
    return els


def dintel():
    els = [pieza((0, 14.4, 2), (16, 16, 14), '#osc', sin=('east', 'west'), up='#blanco')]
    for z in ((2, 5), (11, 14)):
        els.append(pieza((0, 12.6, z[0]), (16, 14.4, z[1]), '#blanco', sin=('east', 'west')))
        fuera = z[0] - 0.4 if z[0] == 2 else z[1]
        els += [pieza((0, 12.6, fuera), (16, 13.1, fuera + 0.4), '#acero', sin=('east', 'west')), pieza((0, 15.4, fuera), (16, 16, fuera + 0.4), '#acero', sin=('east', 'west')),
                pieza((2.6, 13.3, fuera), (13.4, 15.2, fuera + 0.4), '#graf')]
    return els


def piloto(tex):
    """La barra de luz del dintel, por los dos lados."""
    return [pieza((3.4, 13.7, z), (12.6, 14.8, z + 0.5), tex, brillo='todo') for z in (1.4, 14.1)]


def umbral():
    els = [box((0, 0, 2), (16, 0.6, 14), {'up': fc('#franja', uv=[0, 2, 16, 14]), 'north': fc('#acero', uv=[0, 0, 16, 1]), 'south': fc('#acero', uv=[0, 0, 16, 1])})]
    return els + [pieza((0, 0.3, 6.6), (16, 0.75, 9.4), '#graf', sin=('east', 'west', 'down'))]


def build_esclusa():
    save(esclusa_hoja('lisa'), 'esclusa_hoja'); save(esclusa_hoja('abajo'), 'esclusa_hoja_abajo'); save(esclusa_ventana(), 'esclusa_ventana'); save(franja(), 'franja_aviso'); save(metal(NARANJA, 4, 1901), 'naranja')
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(GREEN, 7 + (h2(x, y, 5) > 0.7)))
    save(t, 'luz_verde')
    for n, e in (('centro', hoja(True, 'lisa')), ('centro_abajo', hoja(True, 'abajo')), ('centro_ventana', hoja(True, 'ventana')), ('lisa', hoja(False, 'lisa')), ('lisa_abajo', hoja(False, 'abajo')),
                 ('lado', esclusa_lado()), ('dintel', dintel()), ('umbral', umbral()), ('verde', piloto('#verde')), ('ambar', piloto('#ambar')), ('roja', piloto('#roja'))):
        modelo('esclusa_' + n, ESC, e)
    # el bloque en sí lo dibuja el renderizador: solo hace falta la partícula
    model('compuerta_esclusa', {'textures': {'particle': V('blanco')}})
    blockstate('compuerta_esclusa', {'variants': {'': {'model': B('compuerta_esclusa')}}})
    v = hoja(True, 'ventana')
    modelo('compuerta_esclusa_objeto', ESC, v + espejo(v) + esclusa_lado() + espejo(esclusa_lado()) + dintel() + piloto('#verde') + umbral())
    objeto('compuerta_esclusa', 'compuerta_esclusa_objeto')


# ====================================================================== el huerto
def huerto_lado(on):
    t = lateral(1910)
    # la ventanita del agua, y una hoja
    t.rect(3, 11, 8, 13, R(BLUE, 4)); t.hline(3, 8, 11, R(BLUE, 7)); t.border(2, 10, 9, 14, R(STEEL, 5), R(STEEL, 9))
    for x, y, k in ((11, 13, 3), (11, 12, 4), (12, 12, 5), (12, 11, 6), (13, 11, 5), (13, 12, 4)):
        t.px(x, y, R(HOJA, k))
    return t


def huerto_tierra():
    """Fibra oscura con dos tubos de riego y sus goteros."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            n = h2(x, y, 1911)
            t.px(x, y, hexc('#3a2a20' if n < 0.3 else '#4a3628' if n < 0.75 else '#5d4634'))
    for x in (4, 11):
        t.vline(x, 1, 14, R(GRAPH, 4)); t.vline(x + 1, 1, 14, R(GRAPH, 2))
        for y in (3, 7, 11):
            t.px(x, y, R(CYAN, 9)); t.px(x + 1, y + 1, hexc('#2a1d16'))
    return t


def huerto_cristal():
    t = Tex()
    for x, y, n in ((3, 4, 4), (5, 5, 3), (10, 9, 3)):
        for k in range(n):
            t.px(x + n - k, y + k, (230, 246, 255, 255))
    return t


def huerto_lampara(on):
    t = metal(GRAPH, 3, 1912)
    for x in range(2, 14, 4):
        for y in range(2, 14, 4):
            t.rect(x, y, x + 2, y + 2, R(PURPLE, 8 if on else 3)); t.px(x + 1, y + 1, (255, 190, 235, 255) if on else R(PURPLE, 4))
    return t


def build_huerto():
    save(huerto_tierra(), 'huerto_tierra'); save(huerto_cristal(), 'huerto_cristal')
    top = Tex(); frame(top, seed=1913); brushed(top, 2, 2, 13, 13, BLANCO, 7, 1913); vents(top, 4, 4, 11, 11, STEEL, 5); save(top, 'huerto_top')
    save(huerto_lado(False), 'huerto_lado')
    for s in ('', '_on'):
        on = bool(s)
        save(huerto_lampara(on), 'huerto_lampara' + s)
        els = [box((0, 0, 0), (16, 5, 16), {**{f: fc('#lado', f, uv=[0, 11, 16, 16]) for f in LADOS}, 'down': fc('#bot', 'down', uv=[0, 0, 16, 16])}),
               box((1, 4.6, 1), (15, 4.8, 15), {'up': fc('#tierra', uv=[1, 1, 15, 15])})]
        # el canto de la bandeja
        for a, b in (((0, 4.6, 0), (16, 5.4, 1)), ((0, 4.6, 15), (16, 5.4, 16)), ((0, 4.6, 1), (1, 5.4, 15)), ((15, 4.6, 1), (16, 5.4, 15))):
            els.append(pieza(a, b, '#acero'))
        # los cuatro postes y la lámpara de arriba
        for x in (0.2, 14.4):
            for z in (0.2, 14.4):
                els.append(pieza((x, 5, z), (x + 1.4, 13, z + 1.4), '#blanco', sin=('up', 'down')))
        els += [box((0, 13, 0), (16, 16, 16), {**{f: fc('#lado', f, uv=[0, 0, 16, 3]) for f in LADOS}, 'up': fc('#top', 'up', uv=[0, 0, 16, 16]), 'down': fc('#lamp', uv=[0, 0, 16, 16], glow=on)}),
                pieza((3, 12.4, 3), (13, 13, 13), '#lamp', brillo=('down',) if on else ())]
        for x in (4.5, 10.5):
            els.append(pieza((x, 13.6, -0.15), (x + 1, 14.6, 0.05), '#morada' if on else '#apag', brillo='todo' if on else ()))
            els.append(pieza((x, 13.6, 15.95), (x + 1, 14.6, 16.15), '#morada' if on else '#apag', brillo='todo' if on else ()))
        # el cristal: solo los reflejos, para que se vean las plantas
        els += [box((1.6, 5.4, 0.9), (14.4, 13, 0.9), {'north': fc('#vid', uv=[0, 2, 16, 12])}), box((1.6, 5.4, 15.1), (14.4, 13, 15.1), {'south': fc('#vid', uv=[0, 2, 16, 12])}),
                box((0.9, 5.4, 1.6), (0.9, 13, 14.4), {'west': fc('#vid', uv=[0, 2, 16, 12])}), box((15.1, 5.4, 1.6), (15.1, 13, 14.4), {'east': fc('#vid', uv=[0, 2, 16, 12])})]
        modelo('huerto_espacial' + s, dict(MAT, lado='huerto_lado', top='huerto_top', bot='generador_bottom', tierra='huerto_tierra', vid='huerto_cristal', lamp='huerto_lampara' + s, apag='apagada_morada', particle='huerto_lado'), els)
    blockstate('huerto_espacial', {'variants': {f'activa={str(on).lower()}': {'model': B('huerto_espacial' + ('_on' if on else ''))} for on in (False, True)}})
    objeto('huerto_espacial', 'huerto_espacial_on')


# ====================================================================== el rover (0, 0, 0 es el centro, en el suelo; mira hacia +z)
def rv(f, t, tex, rot=None, **k):
    """Una caja del rover, en píxeles desde su centro y desde el suelo."""
    q = lambda p: (p[0] + 8, p[1] - 8, p[2] + 8)
    return pieza(q(f), q(t), tex, rot=giro(rot[0], rot[1], q(rot[2])) if rot else None, **k)


def rover_chapa(tipo):
    t = metal(BLANCO, 8, 1920)
    t.hline(0, 15, 0, R(BLANCO, 10)); t.hline(0, 15, 15, R(BLANCO, 4)); t.vline(0, 0, 15, R(BLANCO, 9)); t.vline(15, 0, 15, R(BLANCO, 5))
    if tipo == 'lado':
        t.rect(0, 9, 15, 11, R(NARANJA, 4)); t.hline(0, 15, 9, R(NARANJA, 6)); t.hline(0, 15, 11, R(NARANJA, 2))
        for x in range(3, 13, 2):
            t.vline(x, 3, 6, R(GRAPH, 3)); t.vline(x + 1, 3, 6, R(BLANCO, 9))
    elif tipo == 'puerta':
        t.border(1, 1, 14, 14, R(BLANCO, 4), R(BLANCO, 10)); t.rect(11, 4, 12, 5, R(GRAPH, 2)); t.hline(10, 12, 6, R(STEEL, 8))
        t.rect(0, 9, 15, 11, R(NARANJA, 4)); t.hline(0, 15, 9, R(NARANJA, 6)); t.hline(0, 15, 11, R(NARANJA, 2)); t.vline(1, 9, 11, R(NARANJA, 2)); t.vline(14, 9, 11, R(NARANJA, 6))
    elif tipo == 'atras':
        t.border(1, 1, 14, 14, R(BLANCO, 4), R(BLANCO, 10)); t.hline(5, 10, 13, R(GRAPH, 3)); t.hline(5, 10, 12, R(STEEL, 8))
        for y in range(16):
            for x in range(16):
                if math.hypot(x - 7.5, y - 6.5) < 4.6:
                    t.px(x, y, R(NARANJA, 4 if math.hypot(x - 7.5, y - 6.5) < 3.8 else 2))
        lightning(t, 6, 3, R(BLANCO, 10), R(NARANJA, 1))
    return t


def solar():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 3 + (x * 2 + y) % 11 // 5 + (h2(x // 4, y // 4, 1925) > 0.5)
            t.px(x, y, R(BLUE, k))
    for k in range(0, 16, 4):
        t.hline(0, 15, k, R(STEEL, 9)); t.vline(k, 0, 15, R(BLUE, 1))
    return t


def llanta():
    """La rueda de malla de los rover de verdad: la red de alambre, los radios y el buje naranja."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); a = math.degrees(math.atan2(y - 7.5, x - 7.5)) % 45
            if d > 7.9:
                continue
            c = R(TITANIO, 7 if d > 7 else 5) if d > 6 else R(TITANIO, 6 if (x + y) % 3 == 0 else 5 if (x - y) % 3 == 0 else 1)
            if d <= 6 and min(a, 45 - a) < 9:
                c = R(STEEL, 9 if x + y < 15 else 6)
            if d < 2.7:
                c = R(NARANJA, 5 if d < 1.7 else 3)
            t.px(x, y, c)
    return t


def banda():
    """Lo que toca el suelo: malla con tacos en punta de flecha."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(TITANIO, 5 if (x + y) % 3 == 0 or (x - y) % 3 == 0 else 2))
            if (y + abs(x - 7.5)) % 8 < 2.2:
                t.px(x, y, R(TITANIO, 8 if (y + abs(x - 7.5)) % 8 < 1.2 else 6))
    return t


ROV = dict(MAT, lado='rover_lado', puerta='rover_puerta', atras='rover_atras', chapa='rover_chapa', solar='rover_solar', nar='naranja', faro='luz_faro', mandos='cohete_mandos', cuero='cohete_asiento',
           llanta='rover_llanta', banda='rover_banda', cristal='cohete_cristal', cristald='cohete_cristal_dentro', particle='rover_chapa')


def build_rover():
    for n in ('chapa', 'lado', 'puerta', 'atras'):
        save(rover_chapa(n), 'rover_' + n)
    save(solar(), 'rover_solar'); save(llanta(), 'rover_llanta'); save(banda(), 'rover_banda')
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x % 4 - 1.5, y % 4 - 1.5); t.px(x, y, (255, 252, 236, 255) if d < 1.5 else (255, 232, 170, 255))
    save(t, 'luz_faro')
    E = []
    a = E.append
    # el bastidor
    a(rv((-10, 7, -21), (10, 10, 21), '#graf')); a(rv((-12.4, 8, -22), (-10, 11, 22), '#acero')); a(rv((10, 8, -22), (12.4, 11, 22), '#acero'))
    for z in (-17, 0, 17):
        a(rv((-12.6, 5.6, z - 2), (12.6, 8, z + 2), '#osc'))
    # la bañera de la cabina: el suelo, los lados con la puerta, y el morro
    a(rv((-13, 10, -4), (13, 11, 22), '#osc'))
    for s in (-1, 1):
        x0, x1 = (12.8, 14) if s > 0 else (-14, -12.8)
        a(rv((x0, 10, -4), (x1, 17.6, 4), '#chapa', off=(0, 4), **{('west' if s > 0 else 'east'): '#osc'}))
        a(rv((x0, 10, 4), (x1, 17.6, 19), '#puerta', off=(0, 6), **{('west' if s > 0 else 'east'): '#osc'}))
        a(rv((x0, 10, 19), (x1, 17.6, 22), '#chapa', off=(0, 4), **{('west' if s > 0 else 'east'): '#osc'}))
        # el guardabarros, con el canto naranja, y el estribo
        f0, f1 = (14, 20.2) if s > 0 else (-20.2, -14)
        a(rv((f0, 16.8, -23), (f1, 17.8, 23.4), '#chapa'))
        c0, c1 = (20.2, 21) if s > 0 else (-21, -20.2)
        a(rv((c0, 15.6, -23), (c1, 18, 23.4), '#nar'))
        a(rv((min(f0, f1), 15.2, 23.2), (max(f0, f1), 17.4, 23.9), '#nar'))
        a(rv((min(f0, f1), 15.2, -23.6), (max(f0, f1), 17.4, -22.8), '#nar'))
        # los montantes: el de delante, inclinado, y el de detrás
        p0, p1 = (12.9, 14.2) if s > 0 else (-14.2, -12.9)
        a(rv((p0, 17.4, 20.4), (p1, 35.4, 21.8), '#chapa', rot=('x', -22.5, (0, 17.4, 21.1))))
        a(rv((p0, 17.4, -4), (p1, 34.4, -2), '#chapa'))
        a(rv((p0, 17.4, 2.4), (p1, 34.4, 3.4), '#acero'))
        # los faros, con su aro
        h0, h1 = 7.8 * s, 12 * s
        a(rv((min(h0, h1), 10.4, 21.8), (max(h0, h1), 14.6, 23.2), '#osc'))
        a(rv((min(h0, h1) + 0.6, 11, 23.1), (max(h0, h1) - 0.6, 14, 23.5), '#faro', brillo='todo'))
        # los pilotos de atrás
        a(rv((min(h0, h1), 13, -22.5), (max(h0, h1), 15, -21.9), '#roja', brillo='todo'))
    a(rv((-14, 10, 20.8), (14, 17.6, 22), '#lado', off=(0, 7), north='#osc'))
    a(rv((-13, 16.6, 19.6), (13, 17.8, 22.4), '#acero'))
    a(rv((-6, 9.6, 21.8), (6, 14.4, 23.2), '#graf')); a(rv((-4.6, 10.6, 23), (4.6, 13.4, 24), '#acero')); a(rv((-1, 9, 23.4), (1, 11, 24), '#nar'))
    a(rv((-13.6, 6.4, 22), (13.6, 8.6, 23.8), '#nar'))
    # el techo y su barra de focos
    a(rv((-14.4, 34, -4.4), (14.4, 35.4, 15), '#chapa', down='#osc')); a(rv((-14.6, 34.2, 14), (14.6, 35.8, 15.6), '#nar'))
    a(rv((-9, 35.4, 12.8), (9, 36.4, 14.2), '#osc'))
    for x in (-8, -3.2, 1.6, 6.4 - 0.2):
        a(rv((x, 36, 12.6), (x + 2.4, 38, 14.4), '#osc', south='#faro', brillo=('south',)))
    # el panel solar, sobre cuatro patas
    for x in (-11, 9.6):
        for z in (-9, 8):
            a(rv((x, 35 if z > 0 else 22, z), (x + 1.4, 37, z + 1.4), '#acero'))
    a(rv((-13.4, 36.8, -13), (13.4, 37.6, 11.6), '#acero'))
    for z0 in (-12.4, -0.4):
        for x0 in (-12.8, 0.2):
            a(rv((x0, 37.5, z0), (x0 + 12.6, 37.9, z0 + 11.4), '#solar'))
    # la pared de detrás de la cabina, con una ventana corrida
    a(rv((-13, 11, -4), (13, 25, -2.8), '#chapa', south='#osc', off=(0, 1))); a(rv((-13, 31, -4), (13, 34, -2.8), '#chapa', south='#osc'))
    for x in (-13, -0.8, 11.4):
        a(rv((x, 25, -4), (x + 1.6, 31, -2.8), '#acero'))
    # el maletero, con su puerta, y encima las dos bombonas y una caja atada
    a(rv((-13, 10, -21.6), (13, 22, -4), '#lado', up='#osc'))
    a(rv((-8, 10.4, -22.4), (8, 21.6, -21.5), '#atras', off=(0, 1)))
    a(rv((-13.3, 21, -21.9), (13.3, 22.4, -20.4), '#acero')); a(rv((-13.3, 21, -5.4), (13.3, 22.4, -4), '#acero'))
    for z in (-7.6, -12.8):
        for g in (0, 45):
            for k in ((4.8, 2), (2, 4.8)):
                a(rv((-6, 25 - k[0] / 2, z - k[1] / 2), (11, 25 + k[0] / 2, z + k[1] / 2), '#blanco', rot=('x', g, (0, 25, z)) if g else None))
        a(rv((-7.4, 23.6, z - 1.4), (-6, 26.4, z + 1.4), '#acero')); a(rv((-8.6, 24.4, z - 0.6), (-7.4, 25.6, z + 0.6), '#roja'))
        for x, tex in ((-3, '#cian'), (7, '#osc')):
            for g in (0, 45):
                for k in ((5.3, 2.2), (2.2, 5.3)):
                    a(rv((x, 25 - k[0] / 2, z - k[1] / 2), (x + 1.4, 25 + k[0] / 2, z + k[1] / 2), tex, rot=('x', g, (0, 25, z)) if g else None))
    a(rv((2, 22.4, -20.6), (12, 28, -16), '#nar')); a(rv((3.6, 22.3, -20.8), (4.8, 28.2, -15.8), '#graf')); a(rv((9.2, 22.3, -20.8), (10.4, 28.2, -15.8), '#graf'))
    # el mástil de la antena
    a(rv((-10.2, 22, -16.6), (-7.4, 24, -13.8), '#osc')); a(rv((-9.4, 24, -15.8), (-8.2, 32.4, -14.6), '#acero'))
    # dentro: los asientos, los mandos y la palanca
    for x in (-6.4, 6.4):
        a(rv((x - 4.6, 11, 3), (x + 4.6, 13.4, 13), '#cuero', down='#osc')); a(rv((x - 4.6, 13.4, 1.4), (x + 4.6, 28, 3.6), '#cuero', north='#osc')); a(rv((x - 2.6, 28, 1.6), (x + 2.6, 31.6, 3.4), '#cuero', north='#osc'))
    a(rv((-12.8, 11, 18.4), (12.8, 18.4, 20.8), '#osc', north=fc('#mandos', uv=[0, 0, 16, 7], glow=True), up=fc('#mandos', uv=[0, 7, 16, 9], glow=True)))
    a(rv((-1.2, 11, 7), (1.2, 15.4, 14), '#osc', up=fc('#mandos', uv=[2, 7, 4, 14], glow=True))); a(rv((-0.4, 15.4, 11), (0.4, 18.6, 11.8), '#acero')); a(rv((-0.8, 18.4, 10.6), (0.8, 19.8, 12.2), '#nar'))
    modelo('rover', ROV, E)
    # los cristales: el parabrisas, inclinado como los montantes, y los de los lados
    C = []
    cr = lambda f, t, cara, rot=None: C.append(rv(f, t, '#cristald', rot=rot, sin=[c for c in FACES if c not in (cara, OPP[cara])], **{cara: '#cristal'}))
    cr((-12.9, 17.6, 21), (12.9, 35.4, 21.1), 'south', ('x', -22.5, (0, 17.4, 21.1)))
    cr((-12.9, 25, -3.5), (12.9, 31, -3.4), 'north')
    for s, cara in ((1, 'east'), (-1, 'west')):
        x = 13.5 * s
        cr((x, 17.6, -2), (x, 34, 2.4), cara); cr((x, 17.6, 3.4), (x, 34, 14.2), cara)
        # la cuña de delante, a escalones que tapa el montante
        for z0, z1, y1 in ((14.2, 15.8, 30.2), (15.8, 17.4, 26.3), (17.4, 19, 22.5), (19, 20.4, 19.1)):
            cr((x, 17.6, z0), (x, y1, z1), cara)
    modelo('rover_cristal', ROV, C, rt='minecraft:translucent')
    # la rueda: gira en (8, 8, 8), con la llanta hacia +x
    W = rueda(8, 8, 8, 6.4, 5.2, '#llanta', '#banda')
    for g in (0, 22.5, 45, -22.5):
        rot = giro('x', g, (8, 8, 8)) if g else None
        for f, t in (((5.2, 14.2, 7.4), (10.8, 14.75, 8.6)), ((5.2, 1.25, 7.4), (10.8, 1.8, 8.6)), ((5.2, 7.4, 14.2), (10.8, 8.6, 14.75)), ((5.2, 7.4, 1.25), (10.8, 8.6, 1.8))):
            W.append(pieza(f, t, '#acero', rot=rot))
    W += [pieza((10.4, 6.8, 6.8), (11.4, 9.2, 9.2), '#nar'), pieza((4.4, 6.4, 6.4), (5.6, 9.6, 9.6), '#cobre')]
    modelo('rover_rueda', ROV, W)
    modelo('rover_brazo', ROV, [pieza((0.6, 7, 6.9), (5, 9, 9.1), '#acero'), pieza((3.6, 6.2, 6.2), (5, 9.8, 9.8), '#osc'), pieza((1.6, 8.6, 7.3), (3, 14.4, 8.7), '#nar', rot=giro('z', 22.5, (2.3, 8.6, 8))),
                                pieza((1.9, 12, 7.6), (2.7, 17, 8.4), '#acero', rot=giro('z', 22.5, (2.3, 8.6, 8)))])
    # la antena: el plato inclinado hacia el cielo
    rot = giro('x', 45, (8, 3, 8))
    P = [pieza((7.4, 0, 7.4), (8.6, 3, 8.6), '#acero'), pieza((6.9, 1.4, 6.9), (9.1, 2.8, 9.1), '#osc'), pieza((4.8, 3, 3.6), (11.2, 3.5, 12.4), '#blanco', rot=rot), pieza((3.6, 3, 4.8), (12.4, 3.5, 11.2), '#blanco', rot=rot)]
    for f, t in (((4.8, 3.5, 3.6), (11.2, 4.3, 4.2)), ((4.8, 3.5, 11.8), (11.2, 4.3, 12.4)), ((3.6, 3.5, 4.8), (4.2, 4.3, 11.2)), ((11.8, 3.5, 4.8), (12.4, 4.3, 11.2))):
        P.append(pieza(f, t, '#acero', rot=rot))
    P += [pieza((7.7, 3.4, 7.7), (8.3, 7.6, 8.3), '#acero', rot=rot), pieza((7.3, 7.4, 7.3), (8.7, 8.6, 8.7), '#roja', rot=rot, brillo='todo')]
    modelo('rover_antena', ROV, P)


def rover_montado(suelos=(0, 0, 0, 0, 0, 0), volante=0, cristal=True):
    """El rover entero, para el icono y las pruebas."""
    from iconos_vehiculos import colocar
    from render import rot_matrix
    D = 'voltaje_espacio:block/'
    m = [colocar(D + 'rover', (8, -8, 8), (0, 0, 0))]
    for i, (x, z) in enumerate(((-17.2, -17), (17.2, -17), (-17.2, 0), (17.2, 0), (-17.2, 17), (17.2, 17))):
        g = rot_matrix('y', 0 if x > 0 else 180)
        m += [colocar(D + 'rover_brazo', (8, 8, 8), (x, 6.56 + suelos[i], z), g), colocar(D + 'rover_rueda', (8, 8, 8), (x, 6.56 + suelos[i], z), rot_matrix('y', volante * (i // 2 - 1)) @ g)]
    m.append(colocar(D + 'rover_antena', (8, 0, 8), (-8.8, 32.3, -15.2)))
    return m + [colocar(D + 'rover_cristal', (8, -8, 8), (0, 0, 0))] * cristal


def icono_rover():
    from render import render
    im = render(rover_montado(), 640, yaw=325, pitch=24, scale=11, centro=(0, 18, 0), bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').getbbox())
    k = 32 / max(im.size); im = im.resize((round(im.width * k), round(im.height * k)), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 110, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (32, 32)); w.paste(im, ((32 - im.width) // 2, 32 - im.height - 1))
    w.save(os.path.join(px.OUT, 'textures', 'item', 'rover.png')); objeto('rover')


# ====================================================================== los propulsores
def propulsores_traje():
    """Se pintan encima de la textura del traje, en la esquina que queda libre."""
    p = os.path.join(px.OUT, 'textures', 'models', 'armor', 'espacial_layer_1.png')
    a = np.array(Image.open(p).convert('RGBA'))
    a[24:64, 92:128] = 0
    t = Tex(128, 64); t.a[...] = a
    # las torres: blancas, con dos bandas naranjas
    for y in range(24, 41):
        for x in range(96, 108):
            k = y - 28
            t.px(x, y, R(STEEL, 8) if k < 0 else R(NARANJA, 4) if k in (2, 3, 10) else R(STEEL, 6) if k in (0, 12) else R(BLANCO, 7 - (x % 4 == 0)))
    for y in range(41, 47):
        for x in range(92, 126):
            t.px(x, y, R(BLANCO, 6 if y % 2 else 7))
    # las toberas, los reposabrazos y los mandos
    for y in range(24, 30):
        for x in range(108, 118):
            t.px(x, y, R(GRAPH, 2) if y < 27 else R(COPPER, 6 if y == 27 else 4))
    for y in range(47, 56):
        for x in range(92, 109):
            t.px(x, y, R(GRAPH, 4 if y < 54 else 3))
    for y in range(24, 27):
        for x in range(118, 122):
            t.px(x, y, R(RED, 6))
    t.img().save(p)


ICONOS3 = {
    'propulsores_espaciales': ['', ' kKk        kKk ', ' knk        knk ', '  wWgggggggwWg  ', '  wWSSSSSSSwWg  ', '  ff  sSd  ff   ', '  wWg sSd  wWg  ', '  wWg sSd  wWg  ', '  wWgggggggwWg  ', '  wWGGGGGGGwWg  ', '  ffg      ffg  ', '  wWg      wWg  ', '  kKKr    kKKr  ',
                               ' kKk        kKk ', ' knk        knk '],
}
PALETA['f'] = R(NARANJA, 5)


def rodada():
    """Lo que marca una rueda: los tacos en punta de flecha, oscuros, y el canto levantado."""
    t = Tex()
    for y in range(16):
        for x in range(4, 12):
            t.px(x, y, (40, 40, 44, 255) if (y + abs(x - 7.5)) % 4 < 2 else (82, 82, 86, 150))
        t.px(3, y, (190, 190, 192, 110)); t.px(12, y, (190, 190, 192, 110))
    return t


def build_objetos3():
    for n, f in ICONOS3.items():
        save(dibujo([k.ljust(16) for k in f]), n, 'item'); objeto(n)
    propulsores_traje()
    rodada().img().save(os.path.join(px.OUT, 'textures', 'particle', 'rodada.png'))
    json.dump({'textures': ['voltaje_espacio:rodada']}, open(os.path.join(px.OUT, 'particles', 'rodada.json'), 'w'), indent=2)


if __name__ == '__main__':
    build_esclusa(); build_huerto(); build_rover(); build_objetos3(); icono_rover()

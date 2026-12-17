"""Texturas y modelos de las máquinas de la v0.8.0 (mismo estilo que el resto)."""
from px import *
from geo import *
from arte_kin import base_panel, dinamo_front, kinetic_model
from arte_maq import V, framed_model, only_glow, anim_glow, cylx, port, hazard_band, round_grille
from arte_items import outline, from_ascii
import json, os

BS = os.path.join(OUT, 'blockstates')

def blockstate(name, data):
    json.dump(data, open(f'{BS}/{name}.json', 'w'), indent=2)

ROT = {'north': {}, 'south': {'y': 180}, 'east': {'y': 90}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}

# ------------------------------------------------------------ motor potente
def potente_side(seed=50):
    t = base_panel(STEEL, 4, seed)
    x0, y0, x1, y1 = 2, 3, 13, 12
    for y in range(y0, y1 + 1):
        ph = (y - y0) % 3
        for x in range(x0, x1 + 1):
            k = round(cylx(x, x0, x1, amp=2.5) - 0.5)
            c = R(BRASS, 7 + k) if ph == 0 else (R(BRASS, 5 + k) if ph == 1 else R(BRASS, 1 + max(0, k)))
            t.px(x, y, c)
    hazard_band(t, 2, 7, 13, 8)
    t.hline(2, 13, 2, R(STEEL, 3)); t.hline(2, 13, 13, R(STEEL, 3))
    panel_shadow(t)
    return t

def potente_back(seed=51):
    t = base_panel(STEEL, 4, seed)
    round_grille(t, rr=5.0, rim=BRASS, seed=seed)
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(HAZ, 5))
    panel_shadow(t)
    return t

def build_motor_potente():
    s = potente_side(); save(s, 'motor_potente_side'); save(s.rot90(1), 'motor_potente_top')
    save(potente_back(), 'motor_potente_back'); save(dinamo_front(accent=GOLD, seed=52), 'motor_potente_front')
    kinetic_model('motor_potente', 'motor_potente_side', 'motor_potente_top', 'motor_potente_back', 'motor_potente_front')
    blockstate('motor_potente', {'variants': {f'facing={f}': dict({'model': 'voltaje:block/motor_potente'}, **r) for f, r in ROT.items()}})

# ------------------------------------------------------------ bomba eléctrica
def flange(t, cx, cy, ring, arrow_out, seed=0):
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            lt = ((cx - x - 0.5) + (cy - y - 0.5)) / 7
            if d < 2.6: t.px(x, y, R(STEEL, 1))
            elif d < 3.8: t.px(x, y, R(COPPER, 6 + round(lt * 2.5)))
            elif d < 5.2: t.px(x, y, R(COPPER, 4 + round(lt * 2)))
            elif d < 5.9: t.px(x, y, R(STEEL, 2))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t.px(x, y, R(COPPER, 9))
    c = R(ring, 7)
    pts = [(7, 2), (8, 2), (6, 3), (7, 3), (8, 3), (9, 3)] if arrow_out else [(6, 2), (7, 2), (8, 2), (9, 2), (7, 3), (8, 3)]
    for p in pts: t.px(*p, c)

def bomba_cara(salida, seed=53):
    t = base_panel(STEEL, 5, seed)
    flange(t, 8, 8.5, CYAN if salida else BLUE, salida, seed)
    panel_shadow(t)
    return t

AGUA = ramp('#0b1d3a', '#10305c', '#154a86', '#1d64ad', '#2c80cc', '#4a9de0', '#79bdf0', '#b3dcfa')

def bomba_lado(on, fr=0, seed=54):
    t = base_panel(STEEL, 5, seed)
    # tubería de cobre que la atraviesa
    for x in range(2, 14):
        t.px(x, 3, R(COPPER, 8)); t.px(x, 4, R(COPPER, 5)); t.px(x, 12, R(COPPER, 7)); t.px(x, 13, R(COPPER, 4))
    for fx in (3, 12):
        for y in (3, 4, 12, 13): t.px(fx, y, R(BRASS, 6 if y in (3, 12) else 3))
    # ventana con el fluido
    t.border(3, 6, 12, 10, R(STEEL, 1), R(STEEL, 8))
    for y in range(7, 10):
        for x in range(4, 12):
            if on:
                w = math.sin((x - fr * 2) * 0.9 + y * 0.6) * 0.5 + 0.5
                t.px(x, y, R(AGUA, 3 + round(w * 2) + (1 if y == 7 else 0)))
            else:
                t.px(x, y, R(GLASS, 2 + (1 if y == 7 else 0)))
    if not on:
        t.px(10, 7, lerpc(t.get(10, 7), WHITE, 0.35))
    else:
        for x in range(4, 12):
            if (x + fr) % 4 == 0: t.px(x, 8, R(AGUA, 7))
    # piloto
    t.px(12, 11, R(GREEN, 8) if on else R(RED, 3))
    panel_shadow(t)
    return t

def build_bomba():
    save(bomba_cara(True), 'bomba_salida'); save(bomba_cara(False), 'bomba_entrada')
    save(bomba_lado(False), 'bomba_lado')
    fr = [bomba_lado(True, f) for f in range(4)]
    save(strip(fr), 'bomba_lado_on', anim={'frametime': 3})
    for on in (False, True):
        lado = 'bomba_lado_on' if on else 'bomba_lado'
        framed_model('bomba_electrica' + ('_on' if on else ''), {'north': 'bomba_salida', 'south': 'bomba_entrada',
                     'east': lado, 'west': lado, 'up': lado, 'down': lado, 'particle': 'bomba_lado'})
    v = {}
    for f, r in ROT.items():
        for on in ('false', 'true'):
            for w in ('false', 'true'):
                v[f'activa={on},facing={f},waterlogged={w}'] = dict({'model': 'voltaje:block/bomba_electrica' + ('_on' if on == 'true' else '')}, **r)
    blockstate('bomba_electrica', {'variants': v})

# ------------------------------------------------------------ pararrayos eléctrico
def para_lado(on, fr=0, seed=55):
    t = base_panel(STEEL, 5, seed)
    for tx in (3, 7, 11):
        t.border(tx - 1, 3, tx + 2, 12, R(STEEL, 1), R(STEEL, 8))
        for y in range(4, 12):
            for x in (tx, tx + 1):
                if on:
                    w = math.sin(y * 1.1 - fr * 1.6 + tx) * 0.5 + 0.5
                    t.px(x, y, R(CYAN, 6 + round(w * 3) + (1 if x == tx else 0)))
                else:
                    t.px(x, y, R(GLASS, 2 + (1 if x == tx else 0)))
        t.hline(tx - 1, tx + 2, 2, R(COPPER, 7)); t.hline(tx - 1, tx + 2, 13, R(COPPER, 4))
    t.vline(6, 3, 12, R(STEEL, 4)); t.vline(10, 3, 12, R(STEEL, 4))
    panel_shadow(t)
    return t

def para_top(seed=56):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 1.6: t.px(x, y, R(COPPER, 8))
            elif d < 2.8: t.px(x, y, R(COPPER, 5 + round(lt * 2)))
            elif d < 4.4: t.px(x, y, R(CERAM, 4 + round(lt * 2) + (1 if int(d * 2) % 2 else 0)))
            elif d < 5.0: t.px(x, y, R(STEEL, 2))
    hazard_band(t, 2, 2, 13, 2); hazard_band(t, 2, 13, 13, 13, off=1)
    panel_shadow(t)
    return t

def build_pararrayos():
    save(para_lado(False), 'pararrayos_lado')
    fr = [para_lado(True, f) for f in range(6)]
    save(strip(fr), 'pararrayos_lado_on', anim={'frametime': 3, 'interpolate': True})
    tubes = lambda x, y: x in (3, 4, 7, 8, 11, 12) and 4 <= y <= 11
    save(anim_glow(fr, tubes), 'pararrayos_lado_brillo', anim={'frametime': 3, 'interpolate': True})
    save(para_top(), 'pararrayos_top')
    b = base_panel(STEEL, 4, 57); panel_shadow(b); save(b, 'pararrayos_bottom')
    for on in (False, True):
        lado = 'pararrayos_lado_on' if on else 'pararrayos_lado'
        framed_model('pararrayos_electrico' + ('_on' if on else ''),
                     {'north': lado, 'south': lado, 'east': lado, 'west': lado, 'up': 'pararrayos_top', 'down': 'pararrayos_bottom'},
                     overlays={f: 'pararrayos_lado_brillo' for f in ('north', 'south', 'east', 'west')} if on else None)
    blockstate('pararrayos_electrico', {'variants': {'cargado=false': {'model': 'voltaje:block/pararrayos_electrico'},
                                                     'cargado=true': {'model': 'voltaje:block/pararrayos_electrico_on'}}})

# ------------------------------------------------------------ generador geotérmico
def geo_lado(on, fr=0, seed=58):
    t = base_panel(STEEL, 4, seed)
    # tubos verticales de cobre a los lados
    for x in (2, 3, 12, 13):
        for y in range(2, 14):
            t.px(x, y, R(COPPER, (7 if x in (2, 12) else 4) + (1 if h2(x, y, seed) > 0.9 else 0)))
    # rejilla con el brillo de la lava detrás
    t.border(4, 3, 11, 12, R(STEEL, 1), R(STEEL, 8))
    for y in range(4, 12):
        for x in range(5, 11):
            if y % 2 == 0:
                t.px(x, y, R(STEEL, 6))
            elif on:
                w = math.sin(x * 1.3 + y * 0.7 + fr * 1.7) * 0.5 + 0.5
                t.px(x, y, R(FIRE, 6 + round(w * 3) + (1 if y > 8 else 0)))
            else:
                t.px(x, y, R(FIRE, 2) if h2(x, y, seed) > 0.7 else R(STEEL, 1))
    panel_shadow(t)
    return t

def geo_top(on, seed=59):
    t = base_panel(STEEL, 5, seed)
    round_grille(t, rr=5.0, rim=COPPER, seed=seed)
    if on:
        for y in range(2, 14):
            for x in range(2, 14):
                d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if d < 5.0 and int(d) % 2 == 0:
                    t.px(x, y, R(FIRE, 6 - int(d / 2)))
    panel_shadow(t)
    return t

def build_geotermico():
    save(geo_lado(False), 'geotermico_lado')
    fr = [geo_lado(True, f) for f in range(6)]
    save(strip(fr), 'geotermico_lado_on', anim={'frametime': 3, 'interpolate': True})
    rej = lambda x, y: 5 <= x <= 10 and 4 <= y <= 11 and y % 2 == 1
    save(anim_glow(fr, rej), 'geotermico_lado_brillo', anim={'frametime': 3, 'interpolate': True})
    save(geo_top(False), 'geotermico_top'); save(geo_top(True), 'geotermico_top_on')
    tt = geo_top(True)
    save(only_glow(tt, lambda x, y: math.hypot(x + 0.5 - 8, y + 0.5 - 8) < 5.0 and int(math.hypot(x + 0.5 - 8, y + 0.5 - 8)) % 2 == 0), 'geotermico_top_brillo')
    for on in (False, True):
        s = '_on' if on else ''
        ov = None
        if on:
            ov = {f: 'geotermico_lado_brillo' for f in ('north', 'south', 'east', 'west')}
            ov['up'] = 'geotermico_top_brillo'
        framed_model('generador_geotermico' + s, {'north': 'geotermico_lado' + s, 'south': 'geotermico_lado' + s,
                     'east': 'geotermico_lado' + s, 'west': 'geotermico_lado' + s, 'up': 'geotermico_top' + s, 'down': 'geotermico_top'},
                     overlays=ov)
    blockstate('generador_geotermico', {'variants': {'lit=false': {'model': 'voltaje:block/generador_geotermico'},
                                                     'lit=true': {'model': 'voltaje:block/generador_geotermico_on'}}})

# ------------------------------------------------------------ valla eléctrica
WIRES = (3.5, 7.5, 11.5)   # altura (abajo) de cada cable

def valla_poste_tex():
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = round(cylx(x % 4 + 6, 6, 9, amp=2.2))
            t.px(x, y, R(STEEL, 7 + k + (1 if h2(x, y, 60) > 0.93 else 0)))
    return t

def valla_cable_tex(on, fr=0):
    t = Tex()
    for y in range(16):
        for x in range(16):
            if on:
                w = math.sin((x - fr * 2) * 0.8) * 0.5 + 0.5
                t.px(x, y, R(CYAN, 7 + round(w * 3)))
            else:
                t.px(x, y, R(COPPER, 6 + (1 if (x + y) % 3 == 0 else 0)))
    return t

def build_valla():
    save(valla_poste_tex(), 'valla_poste')
    save(valla_cable_tex(False), 'valla_cable')
    save(strip([valla_cable_tex(True, f) for f in range(8)]), 'valla_cable_on', anim={'frametime': 2, 'interpolate': True})
    c = Tex(); c.rect(0, 0, 15, 15, R(CERAM, 5)); c.hline(0, 15, 0, R(CERAM, 7)); c.hline(0, 15, 15, R(CERAM, 3)); save(c, 'valla_aislante')
    tex = {'particle': V('valla_poste'), 'poste': V('valla_poste'), 'aislante': V('valla_aislante'), 'tapa': V('marco')}
    post = [box((6, 0, 6), (10, 16, 10), {f: fc('#poste', uv=[6, 0, 10, 16]) for f in ('north', 'south', 'east', 'west')} |
                {'up': fc('#tapa', 'up', uv=[6, 6, 10, 10]), 'down': fc('#poste', 'down', uv=[6, 6, 10, 10])})]
    for y in WIRES:
        post.append(box((5.5, y - 0.25, 5.5), (10.5, y + 1.25, 10.5), {f: fc('#aislante', uv=[5, 0, 10, 2]) for f in ('north', 'south', 'east', 'west')} |
                        {'up': fc('#aislante', uv=[5, 5, 10, 10]), 'down': fc('#aislante', uv=[5, 5, 10, 10])}))
    post.append(box((5.5, 15, 5.5), (10.5, 16, 10.5), {f: fc('#poste', uv=[5, 0, 10, 1]) for f in ('north', 'south', 'east', 'west')} |
                    {'up': fc('#tapa', 'up', uv=[5, 5, 10, 10])}))
    model('valla_electrica_poste', block_model(tex, post))
    for on in (False, True):
        tx = {'particle': V('valla_poste'), 'cable': V('valla_cable_on' if on else 'valla_cable'), 'poste': V('valla_poste')}
        side = []
        for y in WIRES:
            side.append(box((7.5, y, 0), (8.5, y + 1, 5.5), {f: fc('#cable', uv=[0, 0, 5, 1], glow=on) for f in ('east', 'west', 'up', 'down')} |
                            {'north': fc('#cable', 'north', uv=[0, 0, 1, 1], glow=on)}))
        model('valla_electrica_lado' + ('_on' if on else ''), block_model(tx, side))
    mp = [{'apply': {'model': 'voltaje:block/valla_electrica_poste'}}]
    for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for on in ('false', 'true'):
            ap = {'model': 'voltaje:block/valla_electrica_lado' + ('_on' if on == 'true' else ''), 'uvlock': False}
            if y: ap['y'] = y
            mp.append({'when': {d: 'true', 'activa': on}, 'apply': ap})
    blockstate('valla_electrica', {'multipart': mp})
    # objeto: poste con dos tramos
    els = []
    p = json.load(open(f'{OUT}/models/block/valla_electrica_poste.json'))
    s = json.load(open(f'{OUT}/models/block/valla_electrica_lado.json'))
    els += p['elements']
    for e in s['elements']:
        els.append(e)
        e2 = json.loads(json.dumps(e))
        e2['from'], e2['to'] = [e['from'][0], e['from'][1], 16 - e['to'][2]], [e['to'][0], e['to'][1], 16 - e['from'][2]]
        f = e2['faces']
        if 'north' in f:
            f['south'] = f.pop('north'); f['south']['cullface'] = 'south'
            if 'south' in e['faces'] and 'cullface' not in e['faces']['south']:
                pass
        els.append(e2)
    t2 = dict(p['textures']); t2.update(s['textures'])
    item_model('valla_electrica', {'parent': 'minecraft:block/block', 'textures': t2, 'elements': els,
                                   'display': {'gui': {'rotation': [30, 135, 0], 'scale': [0.625, 0.625, 0.625]}}})

# ------------------------------------------------------------ objetos
def jetpack_icono():
    rows = [
        "................",
        "....bb....bb....",
        "...bBBb..bBBb...",
        "...bTTbbbbTTb...",
        "...bTtbSSbTtb...",
        "...bTtbSkbTtb...",
        "...bTtbSSbTtb...",
        "...bTtbbbbTtb...",
        "...bTtb..bTtb...",
        "...bTtb..bTtb...",
        "...bccb..bccb...",
        "....nn....nn....",
        "....ff....ff....",
        "....FF....FF....",
        ".....F.....F....",
        "................",
    ]
    pal = {'b': R(STEEL, 5), 'B': R(STEEL, 10), 'T': R(BRASS, 7), 't': R(BRASS, 4), 'S': R(STEEL, 3), 'k': R(CYAN, 8),
           'c': R(COPPER, 6), 'n': R(STEEL, 3), 'f': R(FIRE, 9), 'F': R(FIRE, 6)}
    return outline(from_ascii(rows, pal))

def motosierra_icono():
    t = Tex()
    # espada (barra) en diagonal hacia arriba a la derecha
    for i in range(9):
        cx, cy = 6 + i, 9 - i
        t.px(cx, cy, R(STEEL, 10)); t.px(cx + 1, cy, R(STEEL, 7)); t.px(cx, cy - 1, R(STEEL, 8)); t.px(cx + 1, cy + 1, R(STEEL, 4))
        if i % 2 == 0:
            t.px(cx - 1, cy - 1, R(STEEL, 6)); t.px(cx + 2, cy + 1, R(STEEL, 3))
    t.px(14, 1, R(STEEL, 9)); t.px(15, 1, R(STEEL, 5))
    # cuerpo amarillo con motor y luz
    for y in range(6, 12):
        for x in range(2, 9):
            if (x, y) in ((2, 6), (8, 11)): continue
            k = 6 if y < 8 else (4 if y < 10 else 2)
            t.px(x, y, R(HAZ, k + (1 if x == 3 else 0)))
    t.px(5, 8, R(CYAN, 8)); t.px(6, 8, R(CYAN, 6))
    t.hline(3, 7, 10, R(STEEL, 3))
    # asa trasera
    for (x, y) in ((1, 11), (1, 12), (1, 13), (2, 14), (3, 14), (4, 14), (5, 13), (5, 12), (2, 12), (3, 12)):
        t.px(x, y, R(RUBBER, 5))
    t.px(2, 13, R(RUBBER, 3)); t.px(1, 12, R(RUBBER, 7))
    return outline(t)

def caja_uv(t, u, v, w, h, d, pint):
    """Pinta la plantilla de un cubo de modelo de entidad (texOffs u,v; tamaño w,h,d).
    pint(cara, x, y, ancho, alto) devuelve el color de cada píxel de esa cara."""
    caras = {'arriba': (u + d, v, w, d), 'abajo': (u + d + w, v, w, d),
             'oeste': (u, v + d, d, h), 'delante': (u + d, v + d, w, h),
             'este': (u + d + w, v + d, d, h), 'detras': (u + 2 * d + w, v + d, w, h)}
    for cara, (x0, y0, cw, ch) in caras.items():
        for y in range(ch):
            for x in range(cw):
                c = pint(cara, x, y, cw, ch)
                if c is not None:
                    t.px(x0 + x, y0 + y, c)

def jetpack_armadura():
    """Textura del modelo 3D del jetpack (JetpackModelo.java): 64x64."""
    t = Tex(64, 64)

    def placa(cara, x, y, w, h):
        return R(STEEL, 3 + (1 if (x + y) % 5 == 0 else 0))

    def deposito(cara, x, y, w, h):
        if cara == 'arriba':
            return R(BRASS, 8) if (x, y) == (1, 1) else R(BRASS, 6)
        if cara == 'abajo':
            return R(STEEL, 2)
        k = {0: 7, 1: 5, 2: 3}[x] if cara in ('detras', 'delante') else {0: 4, 1: 5, 2: 6}[x]
        if y in (2, 7):
            return R(COPPER, k)
        if y == 0:
            return R(BRASS, k + 2)
        if y == h - 1:
            return R(BRASS, max(1, k - 2))
        return R(BRASS, k)

    def control(cara, x, y, w, h):
        if cara == 'detras':
            if y == 1 and x == 1:
                return R(CYAN, 9)
            if y == 1:
                return R(CYAN, 6)
            if y == 3 and x == 1:
                return R(GREEN, 7)
            if y >= 4:
                return R(STEEL, 3) if x % 2 == 0 else R(STEEL, 5)
            return R(STEEL, 7)
        if cara == 'arriba':
            return R(STEEL, 9)
        return R(STEEL, 5 + (1 if y == 0 else 0))

    def tobera(cara, x, y, w, h):
        if cara == 'abajo':
            return R(FIRE, 9 if (x + y) % 2 == 0 else 7)
        if cara == 'arriba':
            return R(STEEL, 2)
        return R(STEEL, 6) if y == 0 else R(STEEL, 3)

    def tapon(cara, x, y, w, h):
        return R(STEEL, 10) if cara == 'arriba' else R(STEEL, 7)

    def cinturon(cara, x, y, w, h):
        if cara == 'delante' and x in (3, 4):
            return R(BRASS, 8 if x == 3 else 6)
        return R(RUBBER, 5 if cara in ('arriba', 'abajo') else 4)

    def tirante(cara, x, y, w, h):
        if cara == 'delante' and y == 2:
            return R(BRASS, 7)
        return R(RUBBER, 4 + (1 if cara == 'arriba' else 0))

    caja_uv(t, 0, 0, 7, 9, 1, placa)
    caja_uv(t, 0, 16, 3, 10, 3, deposito)
    caja_uv(t, 16, 16, 3, 10, 3, deposito)
    caja_uv(t, 32, 0, 3, 6, 2, control)
    caja_uv(t, 0, 32, 2, 2, 2, tobera)
    caja_uv(t, 16, 32, 2, 1, 2, tapon)
    caja_uv(t, 32, 16, 8, 1, 4, cinturon)
    caja_uv(t, 32, 24, 1, 5, 4, tirante)
    p = os.path.join(OUT, 'textures', 'models', 'armor'); os.makedirs(p, exist_ok=True)
    t.img().save(os.path.join(p, 'jetpack_layer_1.png'))
    return t

def build_items():
    save(jetpack_icono(), 'jetpack', 'item'); save(motosierra_icono(), 'motosierra', 'item')
    item_model('jetpack', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'voltaje:item/jetpack'}})
    item_model('motosierra', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'voltaje:item/motosierra'}})
    jetpack_armadura()

def build_item_models():
    for n, m in (('motor_potente', None), ('bomba_electrica', 'bomba_electrica'), ('pararrayos_electrico', 'pararrayos_electrico'),
                 ('generador_geotermico', 'generador_geotermico')):
        if m: item_model(n, {'parent': f'voltaje:block/{m}'})

def build():
    build_motor_potente(); build_bomba(); build_pararrayos(); build_geotermico(); build_valla(); build_items(); build_item_models()

if __name__ == '__main__':
    build()

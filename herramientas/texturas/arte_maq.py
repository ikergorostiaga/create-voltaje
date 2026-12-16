from px import *
from geo import *
from arte_kin import base_panel

def V(n): return f'voltaje:block/{n}'

def framed_model(name, faces, extra_tex=None, overlays=None, extra_els=None, render_type=None, body=True, glow_faces=()):
    """faces: {'north': 'tex', ...} nombres de textura; overlays: {cara: textura_brillo}."""
    tex = {'particle': V(faces.get('particle', faces['east'])), 'marco': V('marco')}
    fm = {}
    for f in FACES:
        tex[f] = V(faces[f]); fm[f] = '#' + f
    if extra_tex: tex.update({k: V(v) for k, v in extra_tex.items()})
    els = framed(fm, glow_faces=glow_faces) if body else beams(fm)
    if extra_els: els += extra_els
    rt = render_type
    if overlays:
        ofaces = {}
        for f, tn in overlays.items():
            tex['g_' + f] = V(tn); ofaces[f] = '#g_' + f
        els.append(overlay((1, 1, 1), (15, 15, 15), ofaces))
        rt = rt or 'minecraft:cutout'
    model(name, block_model(tex, els, render_type=rt))

def only_glow(full, mask):
    """Textura de brillo: solo los píxeles marcados por mask(x,y)."""
    g = Tex(full.w, full.h)
    for y in range(full.h):
        for x in range(full.w):
            if mask(x, y % 16): g.a[y, x] = full.a[y, x]
    return g

def anim_glow(frames, mask):
    return strip([only_glow(f, mask) for f in frames])

def cylx(x, x0, x1, amp=2.5, off=0.35):
    p = (x - x0 + 0.5) / (x1 - x0 + 1)
    return math.cos((p - off) * math.pi * 0.9) * amp

# ------------------------------------------------------------ lado genérico
def machine_side(seed, accent=HAZ, abase=5):
    t = base_panel(STEEL, 5, seed)
    for y in (3, 5):
        t.hline(4, 11, y, R(STEEL, 1)); t.hline(4, 11, y + 1, R(STEEL, 8))
        t.px(3, y, R(STEEL, 3)); t.px(12, y, R(STEEL, 3))
    # escotilla de servicio
    bevel(t, 3, 8, 12, 12, STEEL, 6, up=2, down=-3, brush=True, seed=seed + 1)
    for (x, y) in ((4, 9), (11, 9), (4, 11), (11, 11)):
        t.px(x, y, R(STEEL, 10)); 
    t.hline(6, 9, 10, R(accent, abase)); t.px(6, 10, R(accent, abase + 1)); t.px(9, 10, R(accent, abase - 1))
    panel_shadow(t)
    return t

# ------------------------------------------------------------ batería
SEG = [(10, 11), (8, 9), (6, 7), (4, 5)]  # de abajo arriba
def bateria_side(level, seed=10):
    t = base_panel(STEEL, 5, seed)
    for y, k in ((2, 1), (13, -1)):
        for x in range(2, 14):
            t.px(x, y, R(BRASS, 5 + k + round(cylx(x, 2, 13))))
    # costillas laterales
    for x in list(range(2, 5)) + list(range(11, 14)):
        for y in range(3, 13):
            base = 7 if x in (3, 12) else (5 if x in (2, 11) else 4)
            t.px(x, y, R(STEEL, base + (1 if h2(x, y, seed) > 0.9 else 0)))
    # ventana del indicador
    t.border(5, 3, 10, 12, R(STEEL, 1), R(STEEL, 8))
    col = {1: RED, 2: AMBER, 3: GREEN, 4: GREEN}.get(level, GREEN)
    for i, (ya, yb) in enumerate(SEG):
        lit = i < level
        for x in range(6, 10):
            if lit:
                t.px(x, ya, R(col, 8 if x > 6 else 9)); t.px(x, yb, R(col, 6 if x > 6 else 7))
            else:
                t.px(x, ya, R(GLASS, 3)); t.px(x, yb, R(GLASS, 2))
    # reflejo del cristal
    t.px(9, 4, lerpc(t.get(9, 4), WHITE, 0.45)); t.px(9, 5, lerpc(t.get(9, 5), WHITE, 0.2))
    # tapón + y -
    t.px(7, 2, R(RED, 6)); t.px(8, 2, R(RED, 5)); t.px(7, 13, R(STEEL, 1)); t.px(8, 13, R(STEEL, 1))
    return t

def port(t, cx, cy, ring, rr=2.6, rbase=5):
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            lt = ((cx - x - 0.5) + (cy - y - 0.5)) / 6
            if d < rr - 1.1:
                t.px(x, y, R(STEEL, 1))
            elif d < rr:
                t.px(x, y, R(ring, rbase + round(lt * 2.5)))
            elif d < rr + 0.9:
                t.px(x, y, R(STEEL, 3 + round(lt * 2)))
    # contacto central
    t.px(int(cx - 0.5), int(cy - 0.5), R(COPPER, 8)); t.px(int(cx + 0.5), int(cy + 0.5), R(COPPER, 4))
    t.px(int(cx + 0.5), int(cy - 0.5), R(COPPER, 6)); t.px(int(cx - 0.5), int(cy + 0.5), R(COPPER, 6))

def bateria_salida(seed=11):
    t = base_panel(STEEL, 5, seed)
    port(t, 8, 8, BRASS, rr=4.4)
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.px(x, y, R(STEEL, 10)); t.px(x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1, R(STEEL, 3))
    # piloto cian encima de la toma
    t.hline(7, 8, 2, R(CYAN, 8))
    panel_shadow(t)
    return t

def build_bateria():
    save(bateria_salida(), 'bateria_salida')
    for lv in range(5):
        s = bateria_side(lv); save(s, f'bateria_{lv}')
        ov = None
        if lv > 0:
            segs = set()
            for i in range(lv):
                ya, yb = SEG[i]; segs |= {ya, yb}
            g = only_glow(s, lambda x, y: 6 <= x <= 9 and y in segs); save(g, f'bateria_{lv}_brillo')
            ov = {f: f'bateria_{lv}_brillo' for f in ('south', 'east', 'west', 'up', 'down')}
        framed_model(f'bateria_{lv}', {'north': 'bateria_salida', 'south': f'bateria_{lv}', 'east': f'bateria_{lv}',
                                       'west': f'bateria_{lv}', 'up': f'bateria_{lv}', 'down': f'bateria_{lv}'}, overlays=ov)

# ------------------------------------------------------------ batería creativa
def creativa_frames(n=8, seed=12):
    out = []
    for fr in range(n):
        t = base_panel(PURPLE, 3, seed, bolt_r=BRASS)
        t.border(3, 3, 12, 12, R(PURPLE, 1), R(PURPLE, 6))
        for y in range(4, 12):
            for x in range(4, 12):
                w = math.sin((x + y) * 0.9 - fr * 2 * math.pi / n) * 0.5 + 0.5
                w2 = math.sin((x - y) * 0.7 + fr * 2 * math.pi / n * 2) * 0.5 + 0.5
                k = 4 + round(w * 4 + w2 * 2)
                t.px(x, y, R(PURPLE, k))
        # símbolo infinito
        inf = [(5,7),(6,6),(7,7),(8,8),(9,7),(10,6),(11,7),(5,8),(6,9),(7,8),(8,7),(9,8),(10,9),(11,8)]
        for (x, y) in inf:
            if 4 <= x <= 11: t.px(x - 1, y, R(PURPLE, 10))
        out.append(t)
    return out

def build_creativa():
    fr = creativa_frames()
    save(strip(fr), 'bateria_creativa', anim={'frametime': 3, 'interpolate': True})
    save(anim_glow(fr, lambda x, y: 4 <= x <= 11 and 4 <= y <= 11), 'bateria_creativa_brillo', anim={'frametime': 3, 'interpolate': True})
    framed_model('bateria_creativa', {f: 'bateria_creativa' for f in FACES},
                 overlays={f: 'bateria_creativa_brillo' for f in FACES})

# ------------------------------------------------------------ medidor
def medidor_dial(level, seed=13):
    t = base_panel(STEEL, 4, seed)
    cx, cy = 8.0, 8.0
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            lt = ((cx - x - 0.5) + (cy - y - 0.5)) / 8
            if d < 4.9:
                t.px(x, y, R(CREAM, 5 if d < 4.0 else 4))
            elif d < 5.9:
                t.px(x, y, R(STEEL, 6 + round(lt * 3)))
            elif d < 6.4:
                t.px(x, y, R(STEEL, 1))
    # escala: verde - ámbar - rojo, pegada al borde
    for y in range(2, 9):
        for x in range(2, 14):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            d = math.hypot(dx, dy)
            if 3.6 <= d < 4.9 and dy < 0:
                ang = math.degrees(math.atan2(-dy, dx))
                col = GREEN if ang > 115 else (AMBER if ang > 60 else RED)
                t.px(x, y, R(col, 5 if col is GREEN else 6))
    # aguja
    ang = math.radians(180 - level * 45)
    for i in range(1, 10):
        r = i * 0.42
        x = cx + math.cos(ang) * r - 0.5; y = cy - math.sin(ang) * r - 0.5
        t.px(int(round(x)), int(round(y)), R(STEEL, 1) if r < 3.0 else R(RED, 4))
    t.px(7, 7, R(STEEL, 1)); t.px(8, 7, R(STEEL, 1)); t.px(7, 8, R(STEEL, 2)); t.px(8, 8, R(STEEL, 1))
    t.px(7, 7, R(STEEL, 5))
    # brillo del cristal
    t.px(5, 5, lerpc(t.get(5, 5), WHITE, 0.55)); t.px(4, 6, lerpc(t.get(4, 6), WHITE, 0.35)); t.px(6, 4, lerpc(t.get(6, 4), WHITE, 0.35))
    return t

def medidor_puerto(entrada, seed=14):
    t = base_panel(STEEL, 5, seed)
    ring = GREEN if entrada else AMBER
    port(t, 8, 8, ring, rr=3.6, rbase=5)
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.px(x, y, R(STEEL, 10)); t.px(x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1, R(STEEL, 3))
    # flecha: entrada hacia abajo (entra), salida hacia arriba (sale)
    c = R(ring, 7)
    if entrada: pts = [(6, 2), (7, 2), (8, 2), (9, 2), (7, 3), (8, 3)]
    else: pts = [(7, 2), (8, 2), (6, 3), (7, 3), (8, 3), (9, 3)]
    for p in pts: t.px(*p, c)
    panel_shadow(t)
    return t

def build_medidor():
    save(medidor_puerto(True), 'medidor_entrada'); save(medidor_puerto(False), 'medidor_salida')
    for lv in range(5):
        save(medidor_dial(lv), f'medidor_dial_{lv}')
        framed_model(f'medidor_{lv}', {'north': 'medidor_salida', 'south': 'medidor_entrada', 'east': f'medidor_dial_{lv}',
                                       'west': f'medidor_dial_{lv}', 'up': f'medidor_dial_{lv}', 'down': f'medidor_dial_{lv}',
                                       'particle': f'medidor_dial_{lv}'})

# ------------------------------------------------------------ horno eléctrico
def horno_front(on, flick=0, seed=15):
    t = base_panel(STEEL, 5, seed)
    # tira de control con dos mandos y piloto
    t.rect(3, 3, 12, 4, R(STEEL, 2)); t.hline(3, 12, 5, R(STEEL, 8))
    for kx in (4, 7):
        t.px(kx, 3, R(STEEL, 11)); t.px(kx + 1, 3, R(STEEL, 8)); t.px(kx, 4, R(STEEL, 8)); t.px(kx + 1, 4, R(STEEL, 5))
    t.px(11, 3, R(RED, 8) if on else R(RED, 2)); t.px(12, 3, R(RED, 6) if on else R(RED, 1))
    # puerta
    bevel(t, 3, 6, 12, 13, STEEL, 7, up=2, down=-3, brush=True, seed=seed)
    # asa
    t.hline(5, 10, 7, R(STEEL, 12)); t.hline(5, 10, 8, R(STEEL, 3))
    # ventana
    x0, y0, x1, y1 = 4, 9, 11, 12
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if on:
                k = 3 + (y - y0) + (1 if h2(x, y, seed + flick) > 0.8 else 0)
                t.px(x, y, R(FIRE, k))
            else:
                t.px(x, y, R(GLASS, 2 + (1 if y == y0 else 0)))
    # dos resistencias rectas
    for yy in (10, 12):
        for x in range(x0, x1 + 1):
            if on: t.px(x, yy, R(FIRE, 10 if (x + flick) % 4 else 9))
            else: t.px(x, yy, R(COPPER, 4 if x % 3 else 5))
    t.border(x0 - 1, y0 - 1, x1 + 1, y1 + 1, R(STEEL, 2), R(STEEL, 9))
    if not on:
        t.px(10, 9, lerpc(t.get(10, 9), WHITE, 0.35)); t.px(11, 9, lerpc(t.get(11, 9), WHITE, 0.2))
    panel_shadow(t)
    return t

def round_grille(t, cx=8, cy=8, rr=5.2, r=STEEL, rim=None, seed=0):
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            lt = ((cx - x - 0.5) + (cy - y - 0.5)) / 8
            if d < rr:
                ring = int(d * 1.0) % 2 == 0
                t.px(x, y, R(r, (1 if ring else 6) + round(lt * 2)))
            elif d < rr + 1:
                t.px(x, y, R(rim or r, 7 + round(lt * 3)))
    t.px(7, 7, R(r, 10)); t.px(8, 8, R(r, 4)); t.px(8, 7, R(r, 7)); t.px(7, 8, R(r, 7))

def horno_top(seed=16):
    t = base_panel(STEEL, 5, seed); round_grille(t, seed=seed); panel_shadow(t); return t

def build_horno():
    save(horno_front(False), 'horno_front')
    frames = [horno_front(True, f) for f in range(4)]
    save(strip(frames), 'horno_front_on', anim={'frametime': 4, 'interpolate': True})
    save(anim_glow(frames, lambda x, y: (4 <= x <= 11 and 9 <= y <= 12) or (x in (11, 12) and y == 3)), 'horno_front_brillo', anim={'frametime': 4, 'interpolate': True})
    save(machine_side(17, accent=RED, abase=5), 'horno_side'); save(horno_top(), 'horno_top')
    base = {'east': 'horno_side', 'west': 'horno_side', 'south': 'horno_side', 'up': 'horno_top', 'down': 'horno_top'}
    framed_model('horno_electrico', dict(base, north='horno_front'))
    framed_model('horno_electrico_on', dict(base, north='horno_front_on'), overlays={'north': 'horno_front_brillo'})

# ------------------------------------------------------------ trituradora
def hazard_band(t, x0, y0, x1, y1, off=0):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            yellow = ((x + y + off) // 2) % 2 == 0
            t.px(x, y, R(HAZ, 5 if y == y0 else 4) if yellow else R(STEEL, 1))

def tritu_front(on, seed=18):
    t = base_panel(STEEL, 5, seed)
    hazard_band(t, 2, 3, 13, 4)
    t.hline(2, 13, 5, R(STEEL, 8))
    # ventana de la cámara con dientes
    t.border(3, 6, 12, 9, R(STEEL, 1), R(STEEL, 8))
    for x in range(4, 12):
        t.px(x, 7, R(STEEL, 7 if x % 2 == 0 else 3)); t.px(x, 8, R(STEEL, 3 if x % 2 == 0 else 6))
    t.px(11, 7, lerpc(t.get(11, 7), WHITE, 0.3))
    # salida
    recess(t, 4, 10, 11, 13, STEEL, 2, depth=1)
    for (x, y) in ((5, 12), (7, 12), (8, 12), (10, 12), (6, 11), (9, 11)):
        t.px(x, y, R(CREAM, 3 + (x % 2)))
    # luz de estado
    t.px(12, 11, R(GREEN, 8) if on else R(RED, 2)); t.px(12, 12, R(GREEN, 5) if on else R(RED, 1))
    panel_shadow(t)
    return t

def tritu_top(seed=19):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            if (x in (2, 3, 12, 13)) or (y in (2, 3, 12, 13)):
                yellow = ((x + y) // 2) % 2 == 0
                t.px(x, y, R(HAZ, 4 + (1 if (x < 4 or y < 4) else 0)) if yellow else R(STEEL, 1))
    t.rect(4, 4, 11, 11, R(STEEL, 1))
    return t

def rodillos(phase=0):
    t = Tex(); t.rect(0, 0, 15, 15, R(STEEL, 1))
    for y in range(4, 12):
        top = y < 8
        ly = (y - 4) if top else (y - 8)
        k = {0: 0, 1: 2, 2: 1, 3: -1}[ly]
        for x in range(4, 12):
            ridge = ((ly + x // 2 * 0 + (phase if top else -phase)) % 3 == 0)
            base = 7 + k - (3 if ridge else 0)
            if x in (4, 11): base -= 2
            t.px(x, y, R(STEEL, base))
    # dientes que encajan en la junta
    for x in range(4, 12):
        if (x + phase) % 2 == 0: t.px(x, 8, R(STEEL, 9))
        else: t.px(x, 7, R(STEEL, 2))
    return t

def build_trituradora():
    save(tritu_front(False), 'trituradora_front'); save(tritu_front(True), 'trituradora_front_on')
    save(machine_side(20, accent=HAZ), 'trituradora_side'); save(tritu_top(), 'trituradora_top')
    save(rodillos(0), 'trituradora_rodillos')
    save(strip([rodillos(p) for p in range(3)]), 'trituradora_rodillos_on', anim={'frametime': 2})
    for on in (False, True):
        name = 'trituradora_on' if on else 'trituradora'
        tex = {'particle': V('trituradora_side'), 'marco': V('marco'), 'front': V('trituradora_front_on' if on else 'trituradora_front'),
               'side': V('trituradora_side'), 'top': V('trituradora_top'), 'bottom': V('horno_top'),
               'rodillos': V('trituradora_rodillos_on' if on else 'trituradora_rodillos'), 'interior': V('interior')}
        fm = {'north': '#front', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}
        els = beams(fm)
        # cuerpo hasta y=11, y borde de la tolva (4..12) de 11 a 15
        els.append(box((1, 1, 1), (15, 11, 15), {'north': fc('#front', 'north'), 'south': fc('#side', 'south'), 'east': fc('#side', 'east'),
                    'west': fc('#side', 'west'), 'down': fc('#bottom', 'down'), 'up': fc('#rodillos', uv=[4, 4, 12, 12])}))
        I = '#interior'
        rim = [((1, 11, 1), (15, 15, 4), {'north': fc('#front', 'north'), 'up': fc('#top', 'up'), 'east': fc('#side', 'east'), 'west': fc('#side', 'west'), 'south': fc(I, uv=[4, 0, 12, 4])}),
               ((1, 11, 12), (15, 15, 15), {'south': fc('#side', 'south'), 'up': fc('#top', 'up'), 'east': fc('#side', 'east'), 'west': fc('#side', 'west'), 'north': fc(I, uv=[4, 0, 12, 4])}),
               ((1, 11, 4), (4, 15, 12), {'west': fc('#side', 'west'), 'up': fc('#top', 'up'), 'east': fc(I, uv=[4, 0, 12, 4])}),
               ((12, 11, 4), (15, 15, 12), {'east': fc('#side', 'east'), 'up': fc('#top', 'up'), 'west': fc(I, uv=[4, 0, 12, 4])})]
        for f_, t_, fa in rim: els.append(box(f_, t_, fa))
        if on:
            tex['g_n'] = V('trituradora_front_brillo')
            els.append(overlay((1, 1, 1), (15, 15, 15), {'north': '#g_n'}))
        model(name, block_model(tex, els, render_type='minecraft:cutout' if on else None))
    g = only_glow(tritu_front(True), lambda x, y: x == 12 and y in (11, 12)); save(g, 'trituradora_front_brillo')

# ------------------------------------------------------------ generador de combustión
def gen_front(on, flick=0, seed=21):
    t = base_panel(STEEL, 5, seed)
    # manómetro pequeño
    for (x, y, c) in ((3, 3, CREAM[5]), (4, 3, CREAM[6]), (5, 3, CREAM[5]), (3, 4, CREAM[4]), (4, 4, RED[5]), (5, 4, CREAM[4])):
        t.px(x, y, c)
    t.hline(3, 5, 2, R(BRASS, 6)); t.hline(3, 5, 5, R(BRASS, 3))
    t.px(11, 3, R(AMBER, 8) if on else R(AMBER, 2)); t.px(12, 3, R(AMBER, 6) if on else R(AMBER, 1))
    t.hline(7, 9, 3, R(STEEL, 2)); t.hline(7, 9, 4, R(STEEL, 8))
    # boca del hogar con marco de latón
    bevel(t, 3, 6, 12, 13, BRASS, 5, up=2, down=-3, fill=False)
    t.border(4, 7, 11, 12, R(BRASS, 3), R(BRASS, 4))
    for y in range(8, 12):
        for x in range(5, 11):
            if on:
                hgt = (11 - y) / 4
                n = h2(x, y // 1, flick * 7 + seed)
                k = round(9 - hgt * 6 + n * 2.5)
                if y == 8 and n < 0.5: k = 3
                t.px(x, y, R(FIRE, k))
            else:
                t.px(x, y, R(STEEL, 1) if h2(x, y, seed) > 0.25 else R(FIRE, 3 if y > 9 else 2))
    # rejilla
    for x in (5, 7, 9):
        for y in range(8, 12):
            t.px(x + 1, y, R(STEEL, 6 if y == 8 else 4))
    t.hline(5, 10, 12, R(STEEL, 3))
    panel_shadow(t)
    return t

def gen_top(seed=22):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 3.2: t.px(x, y, R(STEEL, 0 if d < 2.2 else 1))
            elif d < 4.4: t.px(x, y, R(COPPER, 5 + round(lt * 3)))
            elif d < 5.6: t.px(x, y, lerpc(t.get(x, y), (20, 16, 14, 255), 0.45 + 0.1 * h2(x, y, seed)))
    t.hline(6, 9, 8, R(STEEL, 4)); t.vline(8, 6, 9, R(STEEL, 4))
    panel_shadow(t)
    return t

def gen_side(seed=23):
    t = base_panel(STEEL, 5, seed)
    for (ya, yb) in ((3, 5), (10, 12)):
        for y in range(ya, yb + 1):
            k = (1 if y == ya else (0 if y == ya + 1 else -2))
            for x in range(2, 14):
                t.px(x, y, R(COPPER, 6 + k + (1 if h2(x, y, seed) > 0.92 else 0)))
        for fx in (4, 11):
            t.vline(fx, ya, yb, R(BRASS, 6)); t.vline(fx + 1, ya, yb, R(BRASS, 3))
    vents(t, 3, 7, 12, 8, STEEL, 5, gap=2)
    panel_shadow(t)
    return t

def build_generador():
    save(gen_front(False), 'generador_front')
    frames = [gen_front(True, f) for f in range(5)]
    save(strip(frames), 'generador_front_on', anim={'frametime': 3, 'interpolate': True})
    save(anim_glow(frames, lambda x, y: (5 <= x <= 10 and 8 <= y <= 11) or (x in (11, 12) and y == 3)), 'generador_front_brillo', anim={'frametime': 3, 'interpolate': True})
    save(gen_top(), 'generador_top'); save(gen_side(), 'generador_side')
    base = {'east': 'generador_side', 'west': 'generador_side', 'south': 'generador_side', 'up': 'generador_top', 'down': 'horno_top'}
    framed_model('generador_combustion', dict(base, north='generador_front'))
    framed_model('generador_combustion_on', dict(base, north='generador_front_on'), overlays={'north': 'generador_front_brillo'})

# ------------------------------------------------------------ calentador
def spiral_pts():
    pts = []; x0, y0, x1, y1 = 3, 3, 12, 12
    while x0 <= x1 and y0 <= y1:
        for x in range(x0, x1 + 1): pts.append((x, y0))
        for y in range(y0 + 1, y1 + 1): pts.append((x1, y))
        if y0 + 2 > y1: break
        for x in range(x1 - 1, x0 + 1, -1): pts.append((x, y1))
        for y in range(y1, y0 + 1, -1): pts.append((x0 + 2 if False else x0, y))
        x0 += 2; y0 += 2; x1 -= 2; y1 -= 2
        pts.append((x0 - 1, y0)) if False else None
    return pts

def calentador_top(state, fr=0, seed=24):
    t = base_panel(STEEL, 3, seed)
    t.rect(3, 3, 12, 12, R(STEEL, 1))
    # espiral cuadrada continua
    grid = [[0] * 16 for _ in range(16)]
    x0, y0, x1, y1 = 3, 3, 12, 12
    path = []
    while x1 - x0 >= 0 and y1 - y0 >= 0:
        path += [(x, y0) for x in range(x0, x1 + 1)]
        path += [(x1, y) for y in range(y0 + 1, y1 + 1)]
        path += [(x, y1) for x in range(x1 - 1, x0 - 1, -1)]
        path += [(x0, y) for y in range(y1 - 1, y0 + 1, -1)]
        path += [(x0 + 1, y0 + 2)] if y0 + 2 <= y1 else []
        x0 += 2; y0 += 2; x1 -= 2; y1 -= 2
    for i, (x, y) in enumerate(path):
        if state == 'off': c = R(COPPER, 4 + (1 if (x + y) % 3 == 0 else 0))
        elif state == 'on': c = R(FIRE, 8 + round(math.sin(i * 0.5 - fr * 1.6) * 1.5))
        else: c = R(CYAN, 8 + round(math.sin(i * 0.5 - fr * 1.6) * 1.5))
        t.px(x, y, c)
    panel_shadow(t)
    return t, set(path)

def calentador_side(state, seed=25):
    t = base_panel(STEEL, 5, seed)
    for x in range(3, 13):
        for y in range(3, 9):
            t.px(x, y, R(STEEL, 8 if x % 2 == 1 else 3))
    t.hline(3, 12, 2, R(STEEL, 3))
    # ventanita
    t.border(5, 10, 10, 12, R(STEEL, 1), R(STEEL, 8))
    for x in range(6, 10):
        c = {'off': R(GLASS, 3), 'on': R(FIRE, 8 if x != 9 else 7), 'super': R(CYAN, 8 if x != 9 else 7)}[state]
        t.px(x, 11, c)
    panel_shadow(t)
    return t

def build_calentador():
    save(calentador_top('off')[0], 'calentador_top')
    for st, suf in (('on', '_on'), ('super', '_super')):
        fr = [calentador_top(st, f) for f in range(4)]
        frames = [f[0] for f in fr]; path = fr[0][1]
        save(strip(frames), 'calentador_top' + suf, anim={'frametime': 3, 'interpolate': True})
        save(anim_glow(frames, lambda x, y: (x, y) in path), 'calentador_top' + suf + '_brillo', anim={'frametime': 3, 'interpolate': True})
        s = calentador_side(st); save(s, 'calentador_side' + suf)
        save(only_glow(s, lambda x, y: 6 <= x <= 9 and y == 11), 'calentador_side' + suf + '_brillo')
    save(calentador_side('off'), 'calentador_side')
    b = base_panel(STEEL, 4, 26); vents(b, 4, 4, 11, 11, STEEL, 4, gap=2); panel_shadow(b); save(b, 'calentador_bottom')
    for name, suf in (('calentador', ''), ('calentador_on', '_on'), ('calentador_super', '_super')):
        faces = {'north': 'calentador_side' + suf, 'south': 'calentador_side' + suf, 'east': 'calentador_side' + suf,
                 'west': 'calentador_side' + suf, 'up': 'calentador_top' + suf, 'down': 'calentador_bottom'}
        ov = None
        if suf:
            ov = {f: 'calentador_side' + suf + '_brillo' for f in ('north', 'south', 'east', 'west')}
            ov['up'] = 'calentador_top' + suf + '_brillo'
        framed_model(name, faces, overlays=ov)

# ------------------------------------------------------------ cargador
def cargador_top(seed=27):
    t = base_panel(STEEL, 5, seed, bolt_r=BRASS)
    for y in range(3, 13):
        for x in range(3, 13):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 5.3:
                t.px(x, y, R(RUBBER, 3 + (1 if h2(x, y, seed) > 0.85 else 0)))
            if 3.0 <= d < 4.1: t.px(x, y, R(CYAN, 7 + (1 if (x + y) % 4 == 0 else 0)))
            if d < 1.2: t.px(x, y, R(CYAN, 9))
    t.border(2, 2, 13, 13, R(STEEL, 2), R(STEEL, 7))
    return t

def cargador_side(seed=28):
    t = base_panel(STEEL, 5, seed)
    vents(t, 4, 3, 11, 4, STEEL, 5, gap=2)
    t.border(3, 7, 12, 9, R(STEEL, 1), R(STEEL, 8))
    for x in range(4, 12): t.px(x, 8, R(CYAN, 7 if x % 3 else 9))
    vents(t, 4, 11, 11, 12, STEEL, 5, gap=2)
    panel_shadow(t)
    return t

def build_cargador():
    top = cargador_top(); side = cargador_side()
    save(top, 'cargador_top'); save(side, 'cargador_side')
    save(only_glow(top, lambda x, y: math.hypot(x + 0.5 - 8, y + 0.5 - 8) < 1.2 or 3.0 <= math.hypot(x + 0.5 - 8, y + 0.5 - 8) < 4.1), 'cargador_top_brillo')
    save(only_glow(side, lambda x, y: 4 <= x <= 11 and y == 8), 'cargador_side_brillo')
    b = base_panel(STEEL, 4, 29); panel_shadow(b); save(b, 'cargador_bottom')
    ov = {f: 'cargador_side_brillo' for f in ('north', 'south', 'east', 'west')}; ov['up'] = 'cargador_top_brillo'
    framed_model('cargador', {'north': 'cargador_side', 'south': 'cargador_side', 'east': 'cargador_side', 'west': 'cargador_side',
                              'up': 'cargador_top', 'down': 'cargador_bottom'}, overlays=ov)

# ------------------------------------------------------------ lámpara
def lampara(on, seed=30):
    t = Tex()
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8.5)
            if on:
                t.px(x, y, R(AMBER, 9 - round(d / 2.0)))
            else:
                t.px(x, y, R(GLASS, 8 - round(d / 2.4)))
    # soportes y filamento
    for y in range(9, 13):
        t.px(6, y, R(STEEL, 5 if on else 3)); t.px(9, y, R(STEEL, 5 if on else 3))
    fil = [(6, 8), (7, 7), (8, 8), (9, 7)]
    for (x, y) in fil:
        t.px(x, y, WHITE if on else R(STEEL, 2))
    if not on:
        t.px(4, 4, lerpc(t.get(4, 4), WHITE, 0.4)); t.px(5, 3, lerpc(t.get(5, 3), WHITE, 0.3))
    # rejilla protectora
    bar = R(STEEL, 6 if on else 7); sh = (0, 0, 0, 70)
    for x in (4, 11):
        for y in range(2, 14): t.px(x, y, bar); t.px(x + 1, y, sh)
    for y in (5, 11):
        for x in range(2, 14): t.px(x, y, bar)
        for x in range(2, 14): t.px(x, y + 1, sh) if x not in (4, 11) else None
    frame(t, STEEL, 8, seed=seed)
    panel_shadow(t, k=-0.12)
    return t

def build_lampara():
    off = lampara(False); on = lampara(True)
    save(off, 'lampara_off'); save(on, 'lampara_on')
    framed_model('lampara_electrica_off', {f: 'lampara_off' for f in FACES})
    framed_model('lampara_electrica_on', {f: 'lampara_on' for f in FACES}, glow_faces=FACES)

# ------------------------------------------------------------ electroimán
def iman_side(seed=31):
    t = base_panel(STEEL, 5, seed)
    for y in range(4, 12):
        for x in range(2, 14):
            k = round(cylx(x, 2, 13, amp=2.5))
            t.px(x, y, R(COPPER, (7 if y % 2 == 0 else 4) + k))
    for bx in (4, 11):
        for y in range(4, 12):
            t.px(bx, y, R(STEEL, 4 + round(cylx(bx, 2, 13, amp=2))))
    for y, b in ((3, 9), (12, 6)):
        for x in range(2, 14):
            t.px(x, y, R(STEEL, b + round(cylx(x, 2, 13))))
    t.hline(2, 13, 2, R(RED, 4)); t.hline(2, 13, 13, R(BLUE, 4))
    for x in (4, 11):
        t.px(x, 3, R(STEEL, 12)); t.px(x, 12, R(STEEL, 10))
    return t

def iman_top(seed=32):
    t = base_panel(STEEL, 5, seed)
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 8
            if d < 2.8: t.px(x, y, R(STEEL, 10 + round(lt * 2)))
            elif d < 5.3:
                k = 1 if int(d * 2) % 2 == 0 else -1
                t.px(x, y, R(COPPER, 5 + k + round(lt * 2)))
            elif d < 6.2: t.px(x, y, R(RED, 4 + round(lt * 2)))
    panel_shadow(t)
    return t

def build_iman():
    save(iman_side(), 'iman_side'); save(iman_top(), 'iman_top')
    framed_model('electroiman', {'north': 'iman_side', 'south': 'iman_side', 'east': 'iman_side', 'west': 'iman_side', 'up': 'iman_top', 'down': 'iman_top'})

def build():
    build_bateria(); build_creativa(); build_medidor(); build_horno(); build_trituradora()
    build_generador(); build_calentador(); build_cargador(); build_lampara(); build_iman()

if __name__ == '__main__':
    build()

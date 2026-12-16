from px import *
from geo import *

def marco():
    t = Tex()
    # pared interior del hueco: acero oscuro con vetas
    brushed(t, 0, 0, 15, 15, STEEL, 5, seed=3)
    t.hline(0, 15, 0, R(STEEL, 6))
    save(t, 'marco')

def base_panel(r=STEEL, base=6, seed=0, frame_base=8, bolt_r=None):
    t = Tex()
    brushed(t, 2, 2, 13, 13, r, base, seed=seed)
    frame(t, STEEL, frame_base, bolt_r=bolt_r, seed=seed)
    return t

def dinamo_side(accent=COPPER, seed=1):
    t = base_panel(STEEL, 5, seed)
    # ventana con el bobinado (hilos verticales, sombreado cilíndrico vertical)
    x0, y0, x1, y1 = 3, 4, 12, 11
    for y in range(y0, y1 + 1):
        p = (y - y0 + 0.5) / (y1 - y0 + 1)
        cyl = math.cos((p - 0.32) * math.pi * 0.95)
        k = cyl * 4 - 1.5
        for x in range(x0, x1 + 1):
            kk = k + (1 if (x - x0) % 2 == 0 else -1)
            if h2(x, y, seed) > 0.92: kk += 1
            t.px(x, y, R(accent, 5 + round(kk)))
    # abrazaderas de latón alrededor del bobinado
    for bx in (5, 10):
        for y in range(y0, y1 + 1):
            p = (y - y0 + 0.5) / (y1 - y0 + 1)
            k = round(math.cos((p - 0.32) * math.pi * 0.95) * 3 - 1)
            t.px(bx, y, R(STEEL, 5 + k))
    # marco de la ventana hundida
    t.hline(x0 - 1, x1 + 1, y0 - 1, R(STEEL, 2)); t.vline(x0 - 1, y0 - 1, y1 + 1, R(STEEL, 2))
    t.hline(x0 - 1, x1 + 1, y1 + 1, R(STEEL, 8)); t.vline(x1 + 1, y0, y1 + 1, R(STEEL, 7))
    # tornillos en la chapa
    for (x, y) in ((3, 2), (11, 2), (3, 12), (11, 12)):
        t.px(x, y, R(STEEL, 10)); t.px(x + 1, y, R(STEEL, 7)); t.px(x + 1, y + 1 if y + 1 < 14 else y, R(STEEL, 3))
    t.hline(6, 9, 2, R(STEEL, 3)); t.hline(6, 9, 13, R(STEEL, 3))  # rendija
    panel_shadow(t)
    return t

def dinamo_back(accent=COPPER, label=HAZ, seed=2):
    t = base_panel(STEEL, 5, seed)
    # tres ranuras de ventilación arriba
    for y in (3, 5):
        t.hline(4, 11, y, R(STEEL, 1)); t.hline(4, 11, y + 1, R(STEEL, 8))
        t.px(3, y, R(STEEL, 3)); t.px(12, y, R(STEEL, 3))
    # toma de salida: hueco con dos contactos de cobre
    recess(t, 4, 8, 11, 12, STEEL, 2, depth=2)
    t.rect(5, 9, 10, 11, R(STEEL, 1))
    for cx in (6, 9):
        t.vline(cx, 9, 11, R(accent, 6)); t.px(cx, 9, R(accent, 9)); t.vline(cx + 1, 9, 11, R(accent, 3))
    t.hline(4, 11, 12, R(STEEL, 7)); t.vline(11, 8, 12, R(STEEL, 6))
    # pegatina de aviso con rayo
    t.rect(12, 8, 13, 9, R(label, 5)); t.px(12, 8, R(label, 6)); t.px(13, 9, R(label, 3))
    panel_shadow(t)
    return t

def dinamo_front(accent=BRASS, seed=3):
    t = base_panel(STEEL, 6, seed)
    # collar del cojinete alrededor del agujero (agujero: 5..10)
    ring = []
    for y in range(3, 13):
        for x in range(3, 13):
            d = math.hypot(x - 7.5, y - 7.5)
            if 3.0 <= d < 5.4 and not (5 <= x <= 10 and 5 <= y <= 10):
                lt = ((7.5 - x) + (7.5 - y)) / 7.0  # luz desde arriba-izq
                t.px(x, y, R(accent, 5 + round(lt * 2.5) - (1 if d > 4.6 else 0)))
    # sombra fina fuera del collar
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.4 <= d < 6.0 and x + y > 15: t.px(x, y, shade(t.get(x, y), -0.25))
    # tornillos del collar
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t.px(x, y, R(accent, 9)); 
    t.rect(5, 5, 10, 10, R(STEEL, 1))
    panel_shadow(t)
    return t

def interior(seed=4):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 8
            t.px(x, y, R(STEEL, 1 + round(d * 2) + (1 if h2(x, y, seed) > 0.9 else 0)))
    return t

def motor_side(seed=5):
    """Carcasa azul con aletas de refrigeración horizontales."""
    t = base_panel(STEEL, 5, seed)
    x0, y0, x1, y1 = 2, 3, 13, 12
    for y in range(y0, y1 + 1):
        ph = (y - y0) % 3
        for x in range(x0, x1 + 1):
            p = (x - x0 + 0.5) / (x1 - x0 + 1)
            cyl = math.cos((p - 0.35) * math.pi * 0.9)
            k = round(cyl * 2.5 - 0.5)
            if ph == 0: c = R(BLUE, 7 + k)       # canto de la aleta (luz)
            elif ph == 1: c = R(BLUE, 5 + k)
            else: c = R(BLUE, 1 + max(0, k))     # hueco entre aletas
            if h2(x, y, seed) > 0.95 and ph != 2: c = R(BLUE, 8 + k)
            t.px(x, y, c)
    # banda central de acero con placa
    for y in (7, 8):
        for x in range(x0, x1 + 1):
            p = (x - x0 + 0.5) / (x1 - x0 + 1)
            k = round(math.cos((p - 0.35) * math.pi * 0.9) * 2.5)
            t.px(x, y, R(STEEL, (8 if y == 7 else 6) + k))
    for x in (3, 12):
        t.px(x, 7, R(STEEL, 11)); t.px(x, 8, R(STEEL, 4))
    t.rect(6, 7, 9, 8, R(CYAN, 2)); t.hline(6, 9, 7, R(CYAN, 3)); t.px(6, 7, R(CYAN, 5))
    t.hline(2, 13, 2, R(STEEL, 3)); t.hline(2, 13, 13, R(STEEL, 3))
    panel_shadow(t)
    return t

def motor_back(seed=6):
    t = base_panel(STEEL, 5, seed)
    # ventilador trasero: rejilla circular
    for y in range(2, 14):
        for x in range(2, 14):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5.6:
                ring = int(d) % 2 == 0
                lt = ((7.5 - x) + (7.5 - y)) / 10
                t.px(x, y, R(STEEL, (2 if ring else 7) + round(lt * 2)))
            elif d < 6.4:
                t.px(x, y, R(BLUE, 6 + round(((7.5 - x) + (7.5 - y)) / 5)))
    # aspas
    for (x, y) in ((7,7),(8,8),(7,8),(8,7)):
        t.px(x, y, R(STEEL, 10))
    for (x, y) in ((6,5),(5,6),(9,10),(10,9),(10,6),(9,5),(5,9),(6,10)):
        t.px(x, y, R(STEEL, 8))
    panel_shadow(t)
    return t

def motor_front(seed=7):
    return dinamo_front(accent=BLUE, seed=seed)

def kinetic_model(name, side, top, back, front):
    tex = {'particle': f'voltaje:block/{side}', 'side': f'voltaje:block/{side}', 'top': f'voltaje:block/{top}',
           'back': f'voltaje:block/{back}', 'front': f'voltaje:block/{front}',
           'interior': 'voltaje:block/interior', 'marco': 'voltaje:block/marco'}
    face = {'north': '#front', 'south': '#back', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#top'}
    els = beams(face)
    # cuerpo trasero (z 6..15)
    els.append(box((1, 1, 6), (15, 15, 15), {
        'north': fc('#interior'), 'south': fc('#back', 'south'), 'east': fc('#side', 'east'),
        'west': fc('#side', 'west'), 'up': fc('#top', 'up'), 'down': fc('#top', 'down')}))
    # placa frontal con agujero 6x6 (z 1..6)
    I = '#interior'
    els.append(box((1, 11, 1), (15, 15, 6), {'north': fc('#front', 'north'), 'up': fc('#top', 'up'), 'east': fc('#side', 'east'), 'west': fc('#side', 'west'), 'down': fc(I)}))
    els.append(box((1, 1, 1), (15, 5, 6), {'north': fc('#front', 'north'), 'down': fc('#top', 'down'), 'east': fc('#side', 'east'), 'west': fc('#side', 'west'), 'up': fc(I)}))
    els.append(box((1, 5, 1), (5, 11, 6), {'north': fc('#front', 'north'), 'west': fc('#side', 'west'), 'east': fc(I)}))
    els.append(box((11, 5, 1), (15, 11, 6), {'north': fc('#front', 'north'), 'east': fc('#side', 'east'), 'west': fc(I)}))
    model(name, block_model(tex, els))
    # objeto: el mismo modelo con un eje fijo de Create
    itex = dict(tex); itex['axis'] = 'create:block/axis'; itex['axis_top'] = 'create:block/axis_top'
    shaft = box((6, 6, 0), (10, 10, 8), {'north': fc('#axis_top', uv=[6, 6, 10, 10]), 'east': fc('#axis', uv=[6, 0, 10, 8], rot=90),
                                          'west': fc('#axis', uv=[6, 0, 10, 8], rot=270), 'up': fc('#axis', uv=[6, 0, 10, 8]), 'down': fc('#axis', uv=[6, 0, 10, 8], rot=180)})
    item_model(name, block_model(itex, els + [shaft]))

def build():
    marco()
    save(interior(), 'interior')
    s = dinamo_side(); save(s, 'dinamo_side'); save(s.rot90(1), 'dinamo_top')
    save(dinamo_back(), 'dinamo_back'); save(dinamo_front(), 'dinamo_front')
    kinetic_model('dinamo', 'dinamo_side', 'dinamo_top', 'dinamo_back', 'dinamo_front')
    s = motor_side(); save(s, 'motor_side'); save(s.rot90(1), 'motor_top')
    save(motor_back(), 'motor_back'); save(motor_front(), 'motor_front')
    kinetic_model('motor_electrico', 'motor_side', 'motor_top', 'motor_back', 'motor_front')

if __name__ == '__main__':
    build()

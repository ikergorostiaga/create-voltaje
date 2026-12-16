from px import *
from geo import *
from arte_maq import V, only_glow, anim_glow, cylx

def sidefaces(tex, cull_bottom=False):
    return {f: fc(tex) for f in ('north', 'south', 'east', 'west')}

# ------------------------------------------------------------ bobina Tesla
def tesla_lado():
    """Atlas lateral: la fila v = 16 - y, así cada pieza toma su franja con UV por defecto."""
    t = Tex()
    for x in range(16):
        c = cylx(x, 0, 15, amp=2.6, off=0.4)
        k = round(c)
        # fila 1: electrodo pulido
        t.px(x, 1, R(STEEL, 10 + k))
        # filas 2..4: toroide de aluminio
        t.px(x, 2, R(STEEL, 10 + k)); t.px(x, 3, R(STEEL, 12 + k)); t.px(x, 4, R(STEEL, 7 + k))
        # filas 5..8: bobinado fino
        for y in range(5, 9):
            t.px(x, y, R(COPPER, 6 + k + (1 if y % 2 == 1 else -1) + (1 if h2(x, y, 5) > 0.93 else 0)))
        # filas 9..10: primario grueso
        t.px(x, 9, R(COPPER, 8 + k)); t.px(x, 10, R(COPPER, 4 + k))
        # fila 11: aislante cerámico
        t.px(x, 11, R(CERAM, 5 + k))
        # filas 12..13: zócalo superior
        t.px(x, 12, R(BRASS, 6 + k // 2)); t.px(x, 13, R(STEEL, 4 + k // 2))
        # filas 14..15: franjas de peligro
        for y in (14, 15):
            yellow = ((x + y) // 2) % 2 == 0
            t.px(x, y, R(HAZ, 5 if y == 14 else 4) if yellow else R(STEEL, 1))
    t.px(0, 0, CLEAR)
    t.hline(0, 15, 0, R(STEEL, 9))
    return t

def tesla_top():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 10
            # brillo anular del toroide
            ring = math.exp(-((d - 4.2) ** 2) / 3.0)
            t.px(x, y, R(STEEL, 7 + round(ring * 4 + lt * 2)))
    return t

def tesla_base():
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 5, seed=40)
    for i in range(16):
        t.px(i, 1, R(STEEL, 8)); t.px(1, i, R(STEEL, 8)); t.px(i, 14, R(STEEL, 6)); t.px(14, i, R(STEEL, 6))
        t.px(i, 0, R(STEEL, 9)); t.px(0, i, R(STEEL, 9)); t.px(i, 15, R(STEEL, 4)); t.px(15, i, R(STEEL, 4))
    t.border(2, 2, 13, 13, R(BRASS, 6), R(BRASS, 4))
    for (x, y) in ((3, 3), (11, 3), (3, 11), (11, 11)):
        bolt(t, x, y)
    return t

def tesla_primario_top():
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = max(abs(x + 0.5 - 8), abs(y + 0.5 - 8))
            t.px(x, y, R(COPPER, 6 + (1 if int(d) % 2 == 0 else -1)))
    return t

def chispa(fr):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            k = 10.5 - d * 0.9 + math.sin(fr * 2 * math.pi / 6 + d) * 0.8
            t.px(x, y, R(CYAN, round(k)))
    return t

def build_tesla():
    save(tesla_lado(), 'tesla_coil'); save(tesla_top(), 'tesla_top'); save(tesla_base(), 'tesla_base')
    save(tesla_primario_top(), 'tesla_primario')
    save(strip([chispa(f) for f in range(6)]), 'tesla_chispa', anim={'frametime': 2, 'interpolate': True})
    tex = {'particle': V('tesla_coil'), 'lado': V('tesla_coil'), 'top': V('tesla_top'), 'base': V('tesla_base'),
           'primario': V('tesla_primario'), 'chispa': V('tesla_chispa')}
    S = lambda: {f: fc('#lado') for f in ('north', 'south', 'east', 'west')}
    els = []
    e = S(); [e[f].__setitem__('cullface', f) for f in e]; e['down'] = fc('#base', 'down'); e['up'] = fc('#base')
    els.append(box((1, 0, 1), (15, 2, 15), e))                                   # zócalo inferior
    e = S(); e['up'] = fc('#base'); els.append(box((2, 2, 2), (14, 4, 14), e))    # zócalo superior
    e = S(); els.append(box((4, 4, 4), (12, 5, 12), e))                           # aislante
    e = S(); e['up'] = fc('#primario'); els.append(box((4, 5, 4), (12, 7, 12), e))  # primario
    e = S(); els.append(box((5, 7, 5), (11, 11, 11), e))                          # secundario
    # toroide escalonado (sin solapes)
    for f_, t_ in (((3, 11, 3), (13, 14, 13)), ((2, 11, 4), (3, 14, 12)), ((13, 11, 4), (14, 14, 12)),
                   ((4, 11, 2), (12, 14, 3)), ((4, 11, 13), (12, 14, 14))):
        e = {k: fc('#lado') for k in ('north', 'south', 'east', 'west')}
        e['up'] = fc('#top'); e['down'] = fc('#top')
        # quitar caras interiores tapadas por la pieza central
        els.append(box(f_, t_, e))
    e = S(); e['up'] = fc('#top'); els.append(box((6, 14, 6), (10, 15, 10), e))  # electrodo
    g = {f: fc('#chispa', uv=[7, 7, 9, 9], glow=True) for f in ('north', 'south', 'east', 'west', 'up')}
    els.append(box((7, 15, 7), (9, 16, 9), g))                                    # chispa
    model('bobina_tesla', block_model(tex, els))

# ------------------------------------------------------------ panel solar
def solar_top():
    t = Tex()
    # marco de aluminio (índice 0 = borde del labio)
    for i in range(16):
        for (x, y) in ((i, 0), (0, i)): t.px(x, y, R(STEEL, 11))
        for (x, y) in ((i, 15), (15, i)): t.px(x, y, R(STEEL, 8))
    cells = [(1, 4), (6, 9), (11, 14)]
    for cy, (ya, yb) in enumerate(cells):
        for cx, (xa, xb) in enumerate(cells):
            for y in range(ya, yb + 1):
                for x in range(xa, xb + 1):
                    k = 3 if (y - ya) % 2 == 0 else 2
                    sheen = (x + y)
                    if 11 <= sheen <= 13: k += 2
                    elif sheen in (10, 14): k += 1
                    if (x - xa, y - ya) == (0, 0): k += 1
                    t.px(x, y, R(BLUE, k))
    for g in (5, 10):
        for i in range(1, 15):
            t.px(g, i, R(STEEL, 9)); t.px(i, g, R(STEEL, 9))
    for g in (5, 10):
        t.px(g, g, R(STEEL, 12))
    return t

def solar_side():
    t = Tex()
    for x in range(16):
        t.px(x, 10, R(STEEL, 12)); t.px(x, 11, R(STEEL, 9))
        for y in range(12, 16):
            t.px(x, y, R(STEEL, 4 if y < 15 else 2))
    # caja de conexiones
    t.rect(6, 12, 9, 14, R(STEEL, 6)); t.hline(6, 9, 12, R(STEEL, 8)); t.px(7, 13, R(CYAN, 7)); t.px(8, 13, R(STEEL, 3))
    for x in (1, 14): t.vline(x, 12, 14, R(STEEL, 6))
    return t

def build_solar():
    save(solar_top(), 'solar_top'); save(solar_side(), 'solar_side')
    b = Tex(); brushed(b, 0, 0, 15, 15, STEEL, 4, seed=41); save(b, 'solar_bottom')
    tex = {'particle': V('solar_side'), 'top': V('solar_top'), 'side': V('solar_side'), 'bottom': V('solar_bottom')}
    els = [box((0, 0, 0), (16, 4, 16), {'down': fc('#bottom', 'down'), 'north': fc('#side', 'north'), 'south': fc('#side', 'south'),
                                        'east': fc('#side', 'east'), 'west': fc('#side', 'west')}),
           box((1, 4, 1), (15, 5, 15), {'up': fc('#top')})]
    for f_, t_ in (((0, 4, 0), (16, 6, 1)), ((0, 4, 15), (16, 6, 16)), ((0, 4, 1), (1, 6, 15)), ((15, 4, 1), (16, 6, 15))):
        e = {'up': fc('#top')}
        for f in ('north', 'south', 'east', 'west'):
            e[f] = fc('#side', f if ((f == 'north' and f_[2] == 0 and t_[2] in (1, 16)) or (f == 'south' and t_[2] == 16) or
                                      (f == 'west' and f_[0] == 0) or (f == 'east' and t_[0] == 16)) else None)
        els.append(box(f_, t_, e))
    model('panel_solar', block_model(tex, els))

# ------------------------------------------------------------ antenas
def antena_lado(emisora):
    t = Tex()
    for x in range(16):
        c = round(cylx(x, 0, 15, amp=2.2, off=0.42))
        # mástil (filas 4..11)
        for y in range(4, 12):
            t.px(x, y, R(STEEL, 7 + c + (1 if (x % 4 == 0) else 0) * 0))
        # abrazaderas
        for y in (5, 9):
            t.px(x, y, R(BRASS, 6 + c))
        t.px(x, 12, R(STEEL, 9 + c // 2))
        t.px(x, 13, R(STEEL, 10)); t.px(x, 14, R(STEEL, 6)); t.px(x, 15, R(STEEL, 4))
        if emisora:
            t.px(x, 3, R(BRASS, 6 + c))
            t.px(x, 2, R(COPPER, 7 + c)); t.px(x, 1, R(COPPER, 5 + c))
            t.px(x, 0, R(RED, 6 + c))
        else:
            t.px(x, 3, R(STEEL, 8 + c)); t.px(x, 2, R(STEEL, 10 + c)); t.px(x, 1, R(STEEL, 11 + c))
            t.px(x, 0, R(GREEN, 6 + c))
    # tornillos en la base
    for x in (3, 7, 12): t.px(x, 14, R(STEEL, 11))
    return t

def antena_base_top():
    t = Tex()
    brushed(t, 0, 0, 15, 15, STEEL, 6, seed=42)
    t.border(2, 2, 13, 13, R(STEEL, 9), R(STEEL, 5))
    t.border(4, 4, 11, 11, R(STEEL, 4), R(STEEL, 8))
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)): t.px(x, y, R(STEEL, 11))
    return t

def antena_disco_top(emisora):
    t = Tex()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            lt = ((8 - x - 0.5) + (8 - y - 0.5)) / 12
            if emisora:
                t.px(x, y, R(BRASS, 5 + round(lt * 2) + (1 if int(d) % 3 == 0 else 0)))
            else:
                # plato cóncavo: más oscuro en el centro
                t.px(x, y, R(STEEL, 6 + round(d / 2.2) - round(lt * 2)))
    return t

def luz(col, fr, n):
    t = Tex()
    on = fr < n // 2
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            t.px(x, y, R(col, (9 if on else 4) - round(d / 3)))
    return t

def build_antena():
    for em, name in ((True, 'antena_emisora'), (False, 'antena_receptora')):
        save(antena_lado(em), name)
        save(antena_disco_top(em), name + '_top')
        col = RED if em else GREEN
        save(strip([luz(col, f, 8) for f in range(8)]), name + '_luz', anim={'frametime': 5, 'interpolate': True})
    save(antena_base_top(), 'antena_base')
    for em, name in ((True, 'antena_emisora'), (False, 'antena_receptora')):
        tex = {'particle': V('antena_base'), 'lado': V(name), 'base': V('antena_base'), 'disco': V(name + '_top'), 'luz': V(name + '_luz')}
        S = lambda: {f: fc('#lado') for f in ('north', 'south', 'east', 'west')}
        els = []
        e = S(); [e[f].__setitem__('cullface', f) for f in ('north',)] if False else None
        e['up'] = fc('#base'); e['down'] = fc('#base', 'down'); els.append(box((2, 0, 2), (14, 3, 14), e))
        e = S(); e['up'] = fc('#base'); els.append(box((5, 3, 5), (11, 4, 11), e))
        e = S(); els.append(box((7, 4, 7), (9, 12, 9), e))                       # mástil
        for y in (5, 9):
            e = S(); e['up'] = fc('#disco'); e['down'] = fc('#disco'); els.append(box((6, y - 1 if False else y, 6), (10, y + 1, 10), e))
        if em:
            e = S(); e['up'] = fc('#disco'); e['down'] = fc('#disco'); els.append(box((3, 12, 3), (13, 13, 13), e))   # disco
            e = S(); els.append(box((7, 13, 7), (9, 15, 9), e))                                                     # varilla
            for y in (13,):
                e = S(); e['up'] = fc('#disco'); e['down'] = fc('#disco'); els.append(box((5, y, 5), (11, y + 1, 11), e))
            g = {f: fc('#luz', uv=[7, 7, 9, 9], glow=True) for f in ('north', 'south', 'east', 'west', 'up')}
            els.append(box((7, 15, 7), (9, 16, 9), g))
        else:
            e = S(); e['up'] = fc('#disco'); e['down'] = fc('#disco'); els.append(box((3, 12, 3), (13, 13, 13), e))   # fondo del plato
            for f_, t_ in (((2, 12, 2), (14, 15, 3)), ((2, 12, 13), (14, 15, 14)), ((2, 12, 3), (3, 15, 13)), ((13, 12, 3), (14, 15, 13))):
                e = S(); e['up'] = fc('#disco'); e['down'] = fc('#disco'); els.append(box(f_, t_, e))               # borde
            e = S(); els.append(box((7, 13, 7), (9, 14, 9), e))
            g = {f: fc('#luz', uv=[7, 7, 9, 9], glow=True) for f in ('north', 'south', 'east', 'west', 'up')}
            els.append(box((7, 14, 7), (9, 15, 9), g))
        model(name, block_model(tex, els))

# ------------------------------------------------------------ cables
def cable_tex(r, base, dark=False):
    t = Tex()
    for x in range(16):
        for y in range(16):
            ly = (y - 6) % 4
            k = {0: 0, 1: 2, 2: 0, 3: -2}[ly]
            if (x + ly) % 4 == 0: k -= 1          # trenzado sutil
            if (x + ly) % 4 == 1 and ly == 1: k += 1
            t.px(x, y, R(r, base + k))
    return t

def cable_end_tex(r, base):
    t = Tex()
    t.rect(0, 0, 15, 15, R(r, base - 2))
    for y in range(6, 10):
        for x in range(6, 10):
            corner = (x in (6, 9)) and (y in (6, 9))
            t.px(x, y, R(r, base - 3) if corner else R(r, base + 1 + ((x + y) % 2)))
    t.px(7, 7, R(r, base + 3))
    return t

def super_tex(fr, n, glow_only=False):
    t = Tex()
    for x in range(16):
        for y in range(16):
            ly = (y - 6) % 4
            if ly in (1, 2):
                p = math.sin((x - fr * 16 / n) * 2 * math.pi / 8) * 0.5 + 0.5
                t.px(x, y, R(CYAN, 6 + round(p * 3) + (1 if ly == 1 else 0)))
            elif not glow_only:
                t.px(x, y, R(STEEL, 6 if ly == 0 else 2))
    if not glow_only:
        for x in range(0, 16, 4):
            for y in range(16):
                if (y - 6) % 4 in (0, 3): t.px(x, y, R(BRASS, 6 if (y - 6) % 4 == 0 else 3))
    return t

def cable_models(name, end, glow=None):
    tex = {'particle': V(name), 'cable': V(name), 'end': V(end)}
    rt = None
    def arm_faces(t):
        return {'north': fc('#' + ('end' if t == 'cable' else t + '_end'), 'north'),
                'east': fc('#' + t, uv=[10, 6, 16, 10]), 'west': fc('#' + t, uv=[0, 6, 6, 10]),
                'up': fc('#' + t, uv=[0, 6, 6, 10], rot=90), 'down': fc('#' + t, uv=[0, 6, 6, 10], rot=90)}
    arm = [box((6, 6, 0), (10, 10, 6), arm_faces('cable'))]
    core = [box((6, 6, 6), (10, 10, 10), {f: fc('#cable', uv=[6, 6, 10, 10]) for f in FACES})]
    if glow:
        tex['g'] = V(glow); rt = 'minecraft:cutout'
        g = {'east': fc('#g', uv=[10, 6, 16, 10], glow=True), 'west': fc('#g', uv=[0, 6, 6, 10], glow=True),
             'up': fc('#g', uv=[0, 6, 6, 10], rot=90, glow=True), 'down': fc('#g', uv=[0, 6, 6, 10], rot=90, glow=True)}
        arm.append(box((6, 6, 0), (10, 10, 6), g))
        core.append(box((6, 6, 6), (10, 10, 10), {f: fc('#g', uv=[6, 6, 10, 10], glow=True) for f in FACES}))
    model(name + '_arm', block_model(tex, arm, render_type=rt))
    model(name + '_core', block_model({k: v for k, v in tex.items() if k != 'end'}, core, render_type=rt))
    # objeto
    it = [box((6, 6, 0), (10, 10, 16), {'north': fc('#end'), 'south': fc('#end'), 'east': fc('#cable', uv=[0, 6, 16, 10]),
                                         'west': fc('#cable', uv=[0, 6, 16, 10]), 'up': fc('#cable', uv=[0, 6, 16, 10], rot=90),
                                         'down': fc('#cable', uv=[0, 6, 16, 10], rot=90)})]
    if glow:
        it.append(box((6, 6, 0), (10, 10, 16), {'east': fc('#g', uv=[0, 6, 16, 10], glow=True), 'west': fc('#g', uv=[0, 6, 16, 10], glow=True),
                                                 'up': fc('#g', uv=[0, 6, 16, 10], rot=90, glow=True), 'down': fc('#g', uv=[0, 6, 16, 10], rot=90, glow=True)}))
    d = block_model(tex, it, render_type=rt, display={'gui': {'rotation': [30, 45, 0], 'scale': [0.8, 0.8, 0.8]}})
    item_model(name, d)

def build_cables():
    save(cable_tex(COPPER, 6), 'cable'); save(cable_end_tex(COPPER, 6), 'cable_end')
    save(cable_tex(GOLD, 5), 'cable_oro'); save(cable_end_tex(GOLD, 5), 'cable_oro_end')
    n = 8
    save(strip([super_tex(f, n) for f in range(n)]), 'cable_superconductor', anim={'frametime': 2, 'interpolate': True})
    save(strip([super_tex(f, n, True) for f in range(n)]), 'cable_superconductor_brillo', anim={'frametime': 2, 'interpolate': True})
    e = cable_end_tex(STEEL, 6)
    for y in range(7, 9):
        for x in range(7, 9): e.px(x, y, R(CYAN, 9))
    save(e, 'cable_superconductor_end')
    cable_models('cable', 'cable_end'); cable_models('cable_oro', 'cable_oro_end')
    cable_models('cable_superconductor', 'cable_superconductor_end', glow='cable_superconductor_brillo')

def build():
    build_tesla(); build_solar(); build_antena(); build_cables()

if __name__ == '__main__':
    build()

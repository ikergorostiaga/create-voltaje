from px import *

OL = hexc('#15171b')

def from_ascii(rows, pal):
    t = Tex()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal: t.px(x, y, pal[ch])
    return t

def outline(t, c=OL):
    """Añade contorno oscuro alrededor de los píxeles opacos."""
    src = t.a.copy()
    for y in range(t.h):
        for x in range(t.w):
            if src[y, x, 3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < t.w and 0 <= yy < t.h and src[yy, xx, 3] > 0:
                        t.px(x, y, c); break
    return t

def bateria_portatil():
    t = Tex()
    # tapón
    t.rect(7, 1, 8, 2, R(BRASS, 6)); t.px(7, 1, R(BRASS, 8)); t.px(8, 2, R(BRASS, 4))
    for y in range(3, 15):
        for x in range(4, 12):
            k = round(cylx(x, 4, 11, amp=2.6))
            if y in (3, 14): c = R(COPPER, 6 + k - (1 if y == 14 else 0))
            elif y in (4, 13): c = R(COPPER, 4 + k)
            else: c = R(STEEL, 8 + k)
            t.px(x, y, c)
    # ventana con barras de carga
    t.border(5, 6, 10, 11, R(STEEL, 2), R(STEEL, 10))
    for y in range(7, 11):
        for x in range(6, 10):
            t.px(x, y, R(GREEN, 8 if x == 6 else (7 if y % 2 else 6)) if y > 7 else R(GLASS, 3))
    t.px(9, 7, lerpc(R(GLASS, 3), WHITE, 0.4))
    # rayo en la banda superior
    t.px(8, 3, R(HAZ, 6)); t.px(7, 4, R(HAZ, 6))
    return outline(t)

def cylx(x, x0, x1, amp=2.5, off=0.35):
    p = (x - x0 + 0.5) / (x1 - x0 + 1)
    return math.cos((p - off) * math.pi * 0.9) * amp

def taladro():
    rows = [
        "................",
        "................",
        "................",
        "..YYYYYYYY......",
        ".YyyyyyyyyCcc...",
        ".yyyyykyyyCCcsBs",
        ".yyyyyyyyyccc...",
        "..dddddgggd.....",
        "......ggr.......",
        ".....Ggr........",
        ".....Ggr........",
        "....Ggr.........",
        "....Ggr.........",
        "..bBBBBBb.......",
        "..bkkbbbb.......",
        "................",
    ]
    pal = {'b': R(STEEL, 4), 'B': R(STEEL, 7), 's': R(STEEL, 8),
           'c': R(STEEL, 6), 'C': R(STEEL, 10),
           'y': R(HAZ, 4), 'Y': R(HAZ, 6), 'd': R(HAZ, 2), 'k': R(CYAN, 8),
           'G': R(RUBBER, 7), 'g': R(RUBBER, 5), 'r': R(RUBBER, 3)}
    t = from_ascii(rows, pal)
    # punta en espiral
    t.px(13, 5, R(STEEL, 9)); t.px(14, 5, R(STEEL, 12)); t.px(15, 5, R(STEEL, 8))
    # rejillas del motor
    for x in (3, 5): t.px(x, 6, R(HAZ, 2))
    return outline(t)

def bobina_cobre():
    t = Tex()
    for x in range(3, 13):
        k = round(cylx(x, 3, 12, amp=2.5))
        t.px(x, 2, R(STEEL, 10 + k)); t.px(x, 3, R(STEEL, 7 + k))
        t.px(x, 12, R(STEEL, 9 + k)); t.px(x, 13, R(STEEL, 5 + k))
    for y in range(4, 12):
        for x in range(4, 12):
            k = round(cylx(x, 4, 11, amp=2.8))
            t.px(x, y, R(COPPER, (7 if y % 2 == 0 else 5) + k))
    # hilo suelto
    t.px(12, 6, R(COPPER, 6)); t.px(13, 7, R(COPPER, 5)); t.px(13, 8, R(COPPER, 4))
    return outline(t)

def circuito(completo=True):
    t = Tex()
    board = GREEN if completo else AMBER
    for y in range(3, 13):
        for x in range(2, 14):
            t.px(x, y, R(board, 3 if completo else 3))
    t.hline(2, 13, 3, R(board, 4 if completo else 5)); t.vline(2, 3, 12, R(board, 4 if completo else 5))
    t.hline(2, 13, 12, R(board, 2 if completo else 2))
    if completo:
        # pistas doradas
        for (x0, x1, y) in ((3, 6, 5), (9, 12, 5), (3, 6, 10), (9, 12, 10)):
            t.hline(x0, x1, y, R(GOLD, 5))
        t.vline(3, 5, 10, R(GOLD, 4)); t.vline(12, 5, 10, R(GOLD, 4))
        # chip
        t.rect(6, 6, 9, 9, R(STEEL, 1)); t.hline(6, 9, 6, R(STEEL, 3)); t.px(6, 6, R(STEEL, 5))
        for y in (6, 8): t.px(5, y + 0, R(STEEL, 10)); t.px(10, y + 1, R(STEEL, 10))
        for x in (7, 8): t.px(x, 5, R(STEEL, 10)); t.px(x, 10, R(STEEL, 10))
        # componentes
        t.px(4, 8, R(RED, 6)); t.px(11, 7, R(CYAN, 7)); t.px(4, 7, R(RED, 4))
    else:
        for (x, y) in ((5, 6), (9, 9), (11, 5), (4, 10), (7, 4)):
            t.px(x, y, R(BRASS, 3))
        t.rect(6, 6, 9, 9, R(AMBER, 2))
        t.hline(9, 12, 10, R(COPPER, 6)); t.px(5, 6, R(COPPER, 7))
    return outline(t)

def build():
    save(bateria_portatil(), 'bateria_portatil', 'item')
    save(taladro(), 'taladro_electrico', 'item')
    save(bobina_cobre(), 'bobina_cobre', 'item')
    save(circuito(True), 'circuito', 'item')
    save(circuito(False), 'circuito_incompleto', 'item')

if __name__ == '__main__':
    build()

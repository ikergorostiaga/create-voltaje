"""Texturas y modelos de Voltaje: Espacio (séptima parte, 0.7.0): los asteroides y sus minerales, la nave minera, los drones de perforación,
el terraformador y el portal estelar.
    python3 arte_espacio7.py [ver X.png]
"""
from arte_espacio6 import *

CARB = ramp('#0c0b0c', '#151315', '#1f1c1d', '#2a2626', '#363130', '#433d3a', '#524a45', '#645a53', '#7a6e65', '#94877c')
FERRO = ramp('#2a2a2f', '#3a3b41', '#4c4d54', '#5f6169', '#73757e', '#888b95', '#9fa2ac', '#b7bac3', '#d0d3da', '#e9ebf0')
PLATINO = ramp('#4a5a66', '#647986', '#8096a3', '#9db1bc', '#b9cad2', '#d2dfe5', '#e6eff3', '#f6fbfd', '#ffffff')
IRIDIO = ramp('#2c0b3d', '#4a1463', '#6d1f8c', '#9430b3', '#b94bd6', '#d873ee', '#eda4fa', '#f9d3ff', '#ffffff')
DIAM = ramp('#0f3a46', '#15606e', '#1f8b98', '#35b6bf', '#5cd9da', '#96f0ec', '#cdfcf8', '#ffffff')
OROM = ramp('#4a2a06', '#74450a', '#a4660f', '#d08d1c', '#eeb535', '#fbd866', '#fff0a6', '#ffffff')
AVISO = ramp('#3d2a04', '#6b4a08', '#a3730f', '#d29a18', '#efbb2a', '#fbd658', '#ffeb9a')


# ====================================================================== la roca
def roca_ast(seed):
    """Roca negra con poros y algún brillo de metal."""
    t = piedra(seed, CARB, 4)
    for i in range(6):
        x, y = int(h2(i, 1, seed + 3) * 16), int(h2(i, 2, seed + 3) * 16)
        t.px(x, y, R(CARB, 0)); t.px((x + 1) % 16, y, R(CARB, 1)); t.px((x + 1) % 16, (y + 1) % 16, R(CARB, 7))
    for i in range(3):
        t.px(int(h2(i, 8, seed) * 16), int(h2(i, 9, seed) * 16), R(FERRO, 7))
    return t


def hierro_met(seed):
    """El hierro de los meteoritos: láminas de cristal cruzadas en tres direcciones."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            k = 5 + (h2(x // 5, y // 5, seed) - 0.5) * 2
            for i, (a, b) in enumerate(((1, 1), (1, -1), (1, 0))):
                f = (x * a + y * b + i * 3) % 16
                largo = h2((x * b - y * a) % 16 // 5, f // 4, seed + i + 1)
                if f % 4 == 0 and largo > 0.35:
                    k = 6.9 if i < 2 else 6.2
                elif f % 4 == 1 and largo > 0.35:
                    k -= 0.8
            t.px(x, y, R(FERRO, pinta(10, k)))
    for i in range(4):          # inclusiones oscuras de grafito
        x, y = int(h2(i, 5, seed) * 15), int(h2(i, 6, seed) * 15)
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            t.px(x + dx, y + dy, R(CARB, 3))
    return t


def hielo_com(seed):
    """Hielo sucio de cometa: blanco azulado con vetas de polvo oscuro."""
    t, a, b = Tex(), suave(8, seed), suave(4, seed + 1)
    for y in range(16):
        for x in range(16):
            v = a(x, y) * 0.6 + b(x, y) * 0.4
            c = R(HIE, pinta(10, 6 + (v - 0.5) * 7)); s = b((x + 5) % 16, (y + 9) % 16)
            t.px(x, y, lerpc(c, R(CARB, 6), max(0, min(0.75, (s - 0.62) * 3.2))))
    for i in range(5):
        x, y = int(h2(i, 1, seed + 5) * 16), int(h2(i, 2, seed + 5) * 16)
        t.px(x, y, R(HIE, 9)); t.px((x + 1) % 16, y, R(HIE, 8))
    return t


def veta(r, fondo, sombra, brillo=False, seed=0):
    """El mineral encajado en la roca, en grumos con su sombra."""
    t, g = fondo, Tex()
    for i, (cx, cy) in enumerate(((3, 3), (11, 3), (7, 8), (13, 11), (3, 12), (9, 14))):
        forma = (((0, 0), (1, 0), (0, 1), (1, 1), (2, 1), (1, 2)), ((0, 0), (1, 0), (2, 0), (1, 1)), ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 1)))[(i + seed) % 3]
        for x, y in forma:
            t.px((cx + x + 1) % 16, (cy + y + 1) % 16, sombra)
        for k, (x, y) in enumerate(forma):
            c = R(r, len(r) - 2 - min(4, k)); q = ((cx + x) % 16, (cy + y) % 16)
            t.px(*q, c); g.px(*q, c)
        t.px(cx, cy, R(r, len(r) - 1)); g.px(cx, cy, R(r, len(r) - 1))
    return g if brillo else t


def bloque_metal(r, seed):
    t = Tex(); n = len(r)
    brushed(t, 0, 0, 15, 15, r, n - 4, seed)
    t.border(0, 0, 15, 15, R(r, n - 1), R(r, n - 7)); t.border(1, 1, 14, 14, R(r, n - 3), R(r, n - 6))
    t.border(3, 3, 12, 12, R(r, n - 6), R(r, n - 2)); t.rect(4, 4, 11, 11, R(r, n - 4))
    for i in range(6):
        t.px(5 + i, 10 - i, R(r, n - 1)); t.px(6 + i, 10 - i, R(r, n - 2)) if i < 5 else None
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t.px(x, y, R(r, n - 1))
    return t


def build_rocas():
    variado('roca_asteroide', [(roca_ast(7000), 4), (roca_ast(7010), 3), (roca_ast(7020), 2)], (0, 90, 180, 270))
    variado('regolito_asteroide', [(polvo(CARB, 5, 7030), 6), (polvo(CARB, 5, 7034, ((8, 8, 4.6),)), 1)])
    variado('hierro_meteorico', [(hierro_met(7040), 3), (hierro_met(7046), 2)], (0, 180))
    variado('hielo_cometa', [(hielo_com(7050), 3), (hielo_com(7056), 2)])
    save(veta(PLATINO, hierro_met(7040), R(FERRO, 1)), 'mena_platino'); cubo_entero('mena_platino')
    con_brillo('mena_iridio', veta(IRIDIO, roca_ast(7000), R(CARB, 0), seed=1), veta(IRIDIO, roca_ast(7000), R(CARB, 0), True, 1))
    save(veta(DIAM, roca_ast(7010), R(CARB, 0), seed=2), 'mena_diamante_asteroide'); cubo_entero('mena_diamante_asteroide')
    save(veta(OROM, hierro_met(7046), R(FERRO, 1), seed=1), 'mena_oro_asteroide'); cubo_entero('mena_oro_asteroide')
    save(bloque_metal(PLATINO, 7060), 'bloque_platino'); cubo_entero('bloque_platino')
    save(bloque_metal(IRIDIO, 7064), 'bloque_iridio'); cubo_entero('bloque_iridio')


# ====================================================================== la nave minera (0, 0, 0 es el centro, en el suelo; mira hacia +z)
def nave_chapa(tipo):
    t = metal(BLANCO, 7, 7100)
    t.hline(0, 15, 0, R(BLANCO, 10)); t.hline(0, 15, 15, R(BLANCO, 3)); t.vline(0, 0, 15, R(BLANCO, 9)); t.vline(15, 0, 15, R(BLANCO, 4))
    if tipo == 'aviso':         # franjas amarillas y negras
        for y in range(16):
            for x in range(16):
                t.px(x, y, R(AVISO, 4 - (h2(x, y, 7101) > 0.8)) if (x + y) % 8 < 4 else R(GRAPH, 2 + (h2(x, y, 7102) > 0.8)))
        t.hline(0, 15, 0, R(STEEL, 9)); t.hline(0, 15, 15, R(STEEL, 4))
    elif tipo == 'bodega':      # la caja de la carga: costillas y remaches
        for x in (1, 6, 11):
            t.rect(x, 1, x + 1, 14, R(AVISO, 3)); t.vline(x, 1, 14, R(AVISO, 5)); t.vline(x + 2, 1, 14, R(BLANCO, 4))
            t.px(x, 2, R(STEEL, 9)); t.px(x, 13, R(STEEL, 9))
    elif tipo == 'morro':
        t.rect(0, 10, 15, 12, R(AVISO, 4)); t.hline(0, 15, 10, R(AVISO, 6)); t.hline(0, 15, 12, R(AVISO, 2))
        for x in (3, 12):
            t.px(x, 3, R(STEEL, 5)); t.px(x, 7, R(STEEL, 5))
        for i in range(5):      # arañazos de las rocas
            x, y = int(h2(i, 1, 7105) * 13), int(h2(i, 2, 7105) * 9); t.px(x, y, R(BLANCO, 4)); t.px(x + 1, y + 1, R(BLANCO, 4)); t.px(x + 2, y + 1, R(BLANCO, 5))
    elif tipo == 'compuerta':   # la trasera de la bodega
        t.border(1, 1, 14, 14, R(STEEL, 4), R(STEEL, 9)); t.vline(7, 2, 13, R(GRAPH, 2)); t.vline(8, 2, 13, R(BLANCO, 10))
        for x in (3, 10):
            for y in (4, 8, 11):
                t.hline(x, x + 2, y, R(GRAPH, 3)); t.hline(x, x + 2, y + 1, R(BLANCO, 9))
    return t


def nave_mandos():
    """El salpicadero: el escáner de minerales, la bodega y los botones."""
    t = Tex(); t.rect(0, 0, 15, 15, R(GRAPH, 2))
    t.border(0, 0, 8, 7, R(STEEL, 5), R(STEEL, 8)); t.rect(1, 1, 7, 6, R(GREEN if 'GREEN' in globals() else TURQ, 1))
    for i, (x, y) in enumerate(((2, 2), (5, 3), (3, 5), (6, 5), (4, 2))):
        t.px(x, y, (R(IRIDIO, 6), R(PLATINO, 6), R(OROM, 5), R(DIAM, 5), R(TURQ, 6))[i])
    t.border(9, 0, 15, 7, R(STEEL, 5), R(STEEL, 8)); t.rect(10, 1, 14, 6, R(CYAN, 1))
    for y in range(2, 7):
        t.hline(10, 14 - (y % 3), y, R(AMBER, 6 + y % 2))
    for i in range(7):
        t.px(1 + i * 2, 9, R((RED, AMBER, CYAN, TURQ)[i % 4], 7)); t.px(1 + i * 2, 11, R(STEEL, 9)); t.px(1 + i * 2, 13, R((AMBER, RED)[i % 2], 6))
    return t


def build_nave():
    for n in ('chapa', 'aviso', 'bodega', 'morro', 'compuerta'):
        save(nave_chapa(n), 'nave_' + n)
    save(nave_mandos(), 'nave_mandos'); save(metal(AVISO, 4, 7110), 'nave_amarillo')
    M = dict(MAT, chapa='nave_chapa', aviso='nave_aviso', bodega='nave_bodega', morro='nave_morro', comp='nave_compuerta', mandos='nave_mandos', nar='naranja', ama='nave_amarillo', cuero='cohete_asiento', faro='luz_faro', particle='nave_chapa')
    E = []; a = E.append
    ent = dict(uv=[0, 0, 16, 16])
    # ---- la quilla y la panza
    a(bv((-9, 5, -22), (9, 8, 12), '#osc')); a(bv((-6, 3.6, -16), (6, 5, 8), '#graf')); a(bv((-4, 2.8, -4), (4, 3.6, 4), '#cian', brillo='todo'))
    # ---- la bodega, detrás: la caja con sus aristas de acero
    a(bv((-11, 8, -22), (11, 25, -5), '#bodega', north=fc('#comp', **ent), up='#chapa', down='#osc'))
    for s in (-1, 1):
        for y in (8, 24):
            a(bv((s * 11 - 1, y, -22.6), (s * 11 + 1, y + 2, -4.4), '#acero'))
        for z in (-22.8, -6):
            a(bv((s * 11 - 1.1, 8, z), (s * 11 + 1.1, 26, z + 1.8), '#acero'))
    a(bv((-11, 24.2, -22.8), (11, 26.2, -21), '#acero')); a(bv((-11, 7.8, -22.8), (11, 9.4, -21), '#acero')); a(bv((-12, 25.4, -6.4), (12, 27, -4.4), '#aviso'))
    a(bv((-7, 26, -19), (7, 27.4, -8), '#osc')); a(bv((-5.4, 27.4, -17), (5.4, 28, -10), '#graf'))
    for z in (-16, -13.6, -11.2):
        a(bv((-5, 28, z), (5, 28.6, z + 1), '#acero'))
    # ---- la cabina: el suelo, el morro en cuña y el marco del cristal
    a(bv((-9, 8, -5), (9, 9.4, 14), '#osc', up='#graf')); a(bv((-10, 8, -5), (-8.6, 15, 13), '#morro')); a(bv((8.6, 8, -5), (10, 15, 13), '#morro'))
    a(bv((-10, 7, 12.6), (10, 14, 17), '#morro')); a(bv((-8.6, 6, 17), (8.6, 12.6, 20.4), '#ama')); a(bv((-6.6, 6.4, 20.4), (6.6, 11, 22.6), '#aviso')); a(bv((-4, 7, 22.6), (4, 10, 23.6), '#acero'))
    for s in (-1, 1):
        x = lambda p, q: (min(s * p, s * q), max(s * p, s * q))
        def f(x0, y0, z0, x1, y1, z1, tex, **k):
            p, q = x(x0, x1); a(bv((p, y0, z0), (q, y1, z1), tex, **k))
        # montantes de la cabina
        f(8.8, 15, -5, 10.2, 30, -3.6, '#acero'); f(8.8, 15, 5.4, 10, 30, 6.6, '#acero'); f(9, 29, -4, 10.2, 30.2, 6.4, '#acero')
        a(bv((s * 9.4 - 0.7, 14, 13), (s * 9.4 + 0.7, 31.4, 14.2), '#acero', rot=('x', -22.5, (0, 14, 13.6))))
        # los focos del morro
        f(5.4, 13.6, 15, 8.6, 16, 17.6, '#osc', south=fc('#faro', uv=[0, 0, 3, 3], glow=True))
        # las tomas de los lados, los depósitos y la raíz del ala
        f(11, 11, -20, 15, 20, -7, '#chapa', south='#osc'); f(11.4, 12, -7, 14.6, 19, -5.8, '#osc'); f(12, 13, -5.8, 14, 18, -5.4, '#ambar', brillo='todo')
        for g in (0, 45):
            for k0, k1 in ((3, 1.25), (1.25, 3)):
                a(bv((s * 18.6 - k0, 17.4 - k1, -19), (s * 18.6 + k0, 17.4 + k1, -6), '#tit', rot=('z', g, (s * 18.6, 17.4, 0)) if g else None))
        f(15.4, 14.2, -17.4, 21.8, 20.6, -15.8, '#aviso'); f(15.4, 14.2, -9.6, 21.8, 20.6, -8, '#aviso')
        # el brazo que sujeta el láser
        f(9, 8, 2, 15, 11, 9, '#acero'); f(14, 7, 0.6, 18, 12, 10.4, '#ama'); f(14.4, 12, 2, 17.6, 13, 9, '#aviso')
        # el soporte del motor
        f(10, 10, -23.6, 16, 14, -20, '#acero')
        # las patas de aterrizaje, con sus pies
        f(8, 1.4, -17, 10, 6, -14, '#acero'); f(8, 1.4, 6, 10, 6, 9, '#acero'); f(6.8, 0, -18.6, 11.2, 1.4, -12.4, '#osc'); f(6.8, 0, 4.4, 11.2, 1.4, 10.6, '#osc')
        f(8.5, 3, -14, 9.5, 4.2, 6, '#acero')
        # luces de posición
        a(bv((s * 21.6 - 0.5, 16.6, -13.4), (s * 21.6 + 0.5, 18, -12), '#roja' if s < 0 else '#turq', brillo='todo'))
    a(bv((-9.4, 30, -4.6), (9.4, 31.4, 6.6), '#ama')); a(bv((-9.4, 29.4, 5.6), (9.4, 30.8, 7.2), '#acero'))
    # ---- dentro: el asiento, la palanca y el salpicadero
    a(bv((-4.4, 9.4, -3), (4.4, 11.6, 5), '#cuero')); a(bv((-4.4, 11.6, -4.6), (4.4, 24, -2.6), '#cuero')); a(bv((-2.6, 24, -4.4), (2.6, 25.4, -2.8), '#cuero'))
    a(bv((-8.4, 9.4, 9), (8.4, 14.6, 12.6), '#osc', north=fc('#mandos', uv=[0, 8, 16, 16], glow=True), up='#graf')); a(bv((-7.6, 14.2, 9.6), (7.6, 18, 10.8), '#graf', north=fc('#mandos', uv=[0, 0, 16, 8], glow=True)))
    a(bv((-7, 9.4, 2), (-6, 14, 3), '#acero')); a(bv((-7.4, 14, 1.4), (-5.6, 15.6, 3.6), '#nar')); a(bv((6, 9.4, 2), (7, 14, 3), '#acero')); a(bv((5.6, 14, 1.4), (7.4, 15.6, 3.6), '#nar'))
    # ---- la antena del escáner
    a(bv((-0.6, 31, -2), (0.6, 35, -0.8), '#acero')); a(bv((-3.4, 34.4, -2.4), (3.4, 36, -0.4), '#nar')); a(bv((-2.6, 35, -0.4), (2.6, 35.6, 0), '#morada', brillo='todo'))
    modelo('nave_minera', M, E)
    # el cristal de la cabina, aparte porque se dibuja al final
    G = [bv((-8.8, 15, 13), (8.8, 31, 13.5), '#cristal', rot=('x', -22.5, (0, 14, 13.6))), bv((-9.8, 15, -3.6), (-9.4, 29, 8), '#cristal'), bv((9.4, 15, -3.6), (9.8, 29, 8), '#cristal'), bv((-9.8, 15, 8), (-9.4, 23, 11), '#cristal'), bv((9.4, 15, 8), (9.8, 23, 11), '#cristal')]
    modelo('nave_minera_cristal', dict(cristal='cohete_cristal', particle='cohete_cristal'), G, rt='minecraft:translucent')
    # el motor: mira a +z, con la tobera hacia -z; (8, 8, 8) es por donde gira
    H = []
    for g in (0, 45):
        for r, w, z0, z1, tx in ((5, 2.1, -1, 5, '#ama'), (5.4, 2.25, 1.6, 3, '#osc'), (4.2, 1.75, 5, 7, '#acero'), (4.6, 1.9, -3, -1, '#acero'), (4, 1.65, -6, -3, '#osc'), (4.7, 1.95, -8.4, -6, '#graf')):
            for k0, k1 in ((r, w), (w, r)):
                H.append(pieza((8 - k0, 8 - k1, 8 + z0), (8 + k0, 8 + k1, 8 + z1), tx, rot=giro('z', g, (8, 8, 8)) if g else None))
    H += [pieza((5.4, 5.4, -0.6), (10.6, 10.6, -0.4), '#cian', brillo='todo'), pieza((6.6, 6.6, 15), (9.4, 9.4, 16.4), '#nar')]
    modelo('nave_minera_motor', M, H)
    # el láser: sale de (8, 8, 8) hacia +z
    L = []
    for g in (0, 45):
        for r, w, z0, z1, tx in ((3, 1.25, -5, 4, '#ama'), (3.4, 1.4, -2, 0, '#osc'), (2, 0.85, 4, 13, '#osc'), (2.6, 1.1, 6, 7, '#acero'), (2.6, 1.1, 9, 10, '#acero'), (2.6, 1.1, 12, 13, '#acero'), (1.4, 0.6, 13, 15, '#graf')):
            for k0, k1 in ((r, w), (w, r)):
                L.append(pieza((8 - k0, 8 - k1, 8 + z0), (8 + k0, 8 + k1, 8 + z1), tx, rot=giro('z', g, (8, 8, 8)) if g else None))
    L += [pieza((7.2, 7.2, 23), (8.8, 8.8, 23.6), '#roja', brillo='todo')]
    for y in (6.4, 9):
        L.append(pieza((6.4, y, 13), (9.6, y + 0.6, 21), '#roja', brillo='todo'))
    modelo('nave_minera_laser', M, L)


# dónde van las piezas sueltas (lo mismo en NaveMineraRenderer): los motores y los láseres
MOTOR, LASER = (13.4, 12, -27), (16, 9.4, 11)


def nave_montada():
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/'; m = [colocar(D + 'nave_minera', (8, -8, 8), (0, 0, 0))]
    for s in (-1, 1):
        m += [colocar(D + 'nave_minera_motor', (8, 8, 8), (s * MOTOR[0], *MOTOR[1:])), colocar(D + 'nave_minera_laser', (8, 8, 8), (s * LASER[0], *LASER[1:]))]
    return m + [colocar(D + 'nave_minera_cristal', (8, -8, 8), (0, 0, 0))]


def icono_de(m, nombre, yaw, pitch, esc, centro, tam=640, lado=32):
    from render import render
    im = render(m, tam, yaw=yaw, pitch=pitch, scale=esc, centro=centro, bg=(0, 0, 0, 0)).convert('RGBA')
    im = im.crop(im.getchannel('A').point(lambda v: 255 if v > 60 else 0).getbbox()); k = lado / max(im.size); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX)
    a = np.array(im); a[..., 3] = np.where(a[..., 3] > 120, 255, 0); im = Image.fromarray(a, 'RGBA')
    w = Image.new('RGBA', (lado, lado)); w.paste(im, ((lado - im.width) // 2, (lado - im.height) // 2)); w.save(os.path.join(px.OUT, 'textures', 'item', nombre + '.png')); objeto(nombre)


# ====================================================================== el dron de perforación: (8, 8, 8) es su centro, mira a +z
def build_dron():
    t = metal(AVISO, 3, 7200)
    for i in range(14):         # óxido y golpes
        x, y = int(h2(i, 1, 7201) * 16), int(h2(i, 2, 7201) * 16); t.px(x, y, R(OXI, 2 + i % 3)); t.px(x, min(15, y + 1), R(OXI, 1 + i % 2))
    t.border(0, 0, 15, 15, R(AVISO, 6), R(AVISO, 1)); save(t, 'dron_chapa')
    M = dict(MAT, ch='dron_chapa', particle='dron_chapa')
    E = [pieza((3.6, 4.6, 3), (12.4, 11.4, 12), '#ch', south='#osc'), pieza((4.6, 3.6, 4), (11.4, 12.4, 11), '#osc'), pieza((4.4, 5.4, 12), (11.6, 10.6, 13.4), '#graf'),
         pieza((6.2, 6.2, 13.4), (9.8, 9.8, 14.2), '#acero'), pieza((6.8, 6.8, 14.2), (9.2, 9.2, 14.8), '#roja', brillo='todo'), pieza((5, 11.6, 4.4), (11, 13, 9), '#ch'), pieza((7.6, 13, 6), (8.4, 17, 6.8), '#acero'),
         pieza((7.2, 17, 5.6), (8.8, 18, 7.2), '#roja', brillo='todo'), pieza((5, 5, 1), (11, 11, 3), '#graf'), pieza((6, 6, 0.4), (10, 10, 1), '#ambar', brillo='todo')]
    for s in (-1, 1):
        x = lambda p, q: (8 + min(s * p, s * q), 8 + max(s * p, s * q))
        for (p, q), y0, y1, z0, z1, tx in (((4.4, 6), 7, 9, 6.4, 8.6, '#acero'), ((6, 10), 4.8, 11.2, 4.6, 10.4, '#ch'), ((10, 10.8), 5.8, 10.2, 5.6, 9.4, '#osc'), ((6.8, 9.2), 3.6, 4.8, 5.4, 9.6, '#graf')):
            l, r = x(p, q); E.append(pieza((l, y0, z0), (r, y1, z1), tx))
        l, r = x(7.2, 8.8); E.append(pieza((l, 3.2, 6.6), (r, 3.6, 8.4), '#cian', brillo='todo'))
    modelo('dron_minero', M, E)
    # la broca, que gira debajo del ojo
    B_ = []
    for i, r in enumerate((2.2, 1.7, 1.2, 0.6)):
        B_.append(pieza((8 - r, 8 - r, 8 + i * 1.6), (8 + r, 8 + r, 9.6 + i * 1.6), '#acero' if i % 2 else '#tit', rot=giro('z', (0, 45, 22.5, 0)[i], (8, 8, 8))))
    modelo('dron_minero_broca', dict(MAT), B_)


def build_objetos7():
    cambia = lambda f, d: [''.join(d.get(c, c) for c in k).ljust(16) for k in f]
    for m, r in (('platino', PLATINO), ('iridio', IRIDIO)):
        n = len(r); PALETA.update({'1': R(r, n - 1), '2': R(r, n - 3), '3': R(r, n - 5), '4': R(r, n - 7), '5': R(r, n - 8)})
        for q, de in ((m + '_bruto', 'titanio_bruto'), ('lingote_' + m, 'lingote_titanio')):
            save(dibujo(cambia(ICONOS[de], {'v': '1', 't': '2', 'T': '3', 'u': '4'})), q, 'item'); objeto(q)


def ver(salida):
    from render import render
    from iconos_vehiculos import colocar
    D = 'voltaje_espacio:block/'; im = Image.new('RGBA', (1700, 1500), (40, 44, 52, 255))
    T = lambda n, c='block': Image.open(f'{px.OUT}/textures/{c}/{n}.png').convert('RGBA')
    for i, n in enumerate(('roca_asteroide', 'regolito_asteroide', 'hierro_meteorico', 'hielo_cometa', 'mena_platino', 'mena_iridio', 'mena_diamante_asteroide', 'mena_oro_asteroide', 'bloque_platino', 'bloque_iridio')):
        g = Image.new('RGBA', (48, 48)); t = T(n).crop((0, 0, 16, 16)); otra = T(n + '_1') if os.path.exists(f'{px.OUT}/textures/block/{n}_1.png') else t
        for x in range(3):
            for y in range(3):
                g.paste((otra if (x * 2 + y) % 4 == 1 else t).rotate(90 * ((x + y * 2) % 4) if i < 4 else 0), (x * 16, y * 16))
        im.paste(g.resize((160, 160), 0), (i * 168, 4))
    def pon(m, x, y, t, **k):
        r = render(m, t, bg=(0, 0, 0, 0), **k).convert('RGBA'); im.paste(r, (x, y), r)
    n = nave_montada()
    pon(n, 0, 180, 640, yaw=325, pitch=22, scale=8.6, centro=(0, 14, -4)); pon(n, 640, 180, 560, yaw=150, pitch=18, scale=8, centro=(0, 14, -4)); pon(n, 1200, 180, 480, yaw=0, pitch=6, scale=8, centro=(0, 14, 0))
    pon(n, 1200, 560, 480, yaw=270, pitch=4, scale=6, centro=(0, 14, -4))
    d = [colocar(D + 'dron_minero', (8, 8, 8), (0, 0, 0)), colocar(D + 'dron_minero_broca', (8, 8, 8), (0, -5.4, 3))]
    pon(d, 0, 800, 330, yaw=330, pitch=18, scale=12, centro=(0, 0, 0)); pon(d, 330, 800, 330, yaw=150, pitch=18, scale=12, centro=(0, 0, 0))
    for i, k in enumerate(('platino_bruto', 'lingote_platino', 'iridio_bruto', 'lingote_iridio', 'nave_minera')):
        t = T(k, 'item').resize((128, 128), 0); im.paste(t, (20 + i * 136, 1350), t)
    im.save(salida)


if __name__ == '__main__':
    import sys
    build_rocas(); build_nave(); icono_de(nave_montada(), 'nave_minera', 325, 22, 8.6, (0, 14, -4)); build_dron(); build_objetos7()
    if len(sys.argv) > 2:
        ver(sys.argv[2])

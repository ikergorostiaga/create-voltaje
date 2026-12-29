"""El núcleo de guerra (Voltaje: Defensa 0.6.0): la peana, las luces y el cristal que se tiñen del color del equipo, el aro y la bandera.
    python3 arte_guerra.py
"""
from arte_defensa_v10 import *

CLARO = ramp('#5d6670', '#76808b', '#8f99a4', '#a8b2bc', '#bec7d0', '#d1d9e0', '#e2e8ed', '#f0f4f7', '#ffffff')


def placa(on):
    """El costado: acero con dos remaches, una rejilla y la franja de avisos."""
    t = metal(OSCURO, 4, 2101)
    t.border(0, 0, 15, 15, R(STEEL, 8), R(STEEL, 2)); t.border(1, 1, 14, 14, R(OSCURO, 2), R(OSCURO, 7))
    for y in (4, 6, 8):
        t.hline(4, 11, y, R(OSCURO, 1)); t.hline(4, 11, y + 1, R(OSCURO, 7))
    for x in range(2, 14):
        t.px(x, 12, R(HAZ, 5) if (x // 2) % 2 else R(OSCURO, 1)); t.px(x, 13, R(HAZ, 4) if (x // 2) % 2 else R(OSCURO, 0))
    for x, y in ((2, 2), (13, 2), (2, 10), (13, 10)):
        t.px(x, y, R(STEEL, 10)); t.px(x, y + 1, R(OSCURO, 1))
    return t


def tapa():
    """La cubierta: gajos de acero oscuro alrededor de un pozo."""
    t = metal(STEEL, 4, 2102)
    for y in range(16):
        for x in range(16):
            d, a = dist(x, y), math.atan2(y - 7.5, x - 7.5)
            gajo = (a / math.pi * 4 + 8) % 1
            if d < 2.6:
                t.px(x, y, R(OSCURO, 0))
            elif d < 3.6:
                t.px(x, y, R(STEEL, 9 if x + y < 15 else 6))
            elif gajo < 0.13 or 5.6 < d < 6.3:
                t.px(x, y, R(OSCURO, 1))
            else:
                t.px(x, y, R(OSCURO, 5 + (1 if d > 6.3 else 0) + (1 if h2(x, y, 2103) > 0.8 else 0) + (1 if x + y < 13 else 0)))
    return t


def luz_tenida():
    """Casi blanca: el color se lo pone el equipo."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            t.px(x, y, R(CLARO, 7 + (1 if (x + y) % 5 < 2 else 0) - (1 if h2(x, y, 2104) > 0.85 else 0)))
    return t


def cristal_blanco():
    """Facetas: cada franja de una claridad, con brillos sueltos."""
    t = Tex()
    for y in range(16):
        for x in range(16):
            f = ((x + y // 3) // 4 + y // 5) % 3
            t.px(x, y, R(CLARO, 3 + f * 1.6 + (1.5 if (x + y // 3) % 4 == 0 else 0) + (3 if h2(x, y, 2105) > 0.95 else 0)))
    return t


def tenir(els):
    """Que el juego pueda teñir todas sus caras."""
    for e in els:
        for c in e['faces'].values():
            c['tintindex'] = 0
    return els


def garras(piezas_de_luz):
    """Cuatro garras que suben por los lados y se cierran sobre el cristal. Devuelve las de acero o solo sus luces."""
    els = []
    for lado in range(4):
        def g(f, t, tex, inclina=0, **k):
            # la garra se escribe mirando al sur (z grande) y se gira
            (x0, y0, z0), (x1, y1, z1) = f, t
            pts = [(x0, z0), (x1, z1)]
            for _ in range(lado):
                pts = [(16 - z, x) for x, z in pts]
            (ax, az), (bx, bz) = pts
            rot = None
            if inclina:
                eje = 'x' if lado % 2 == 0 else 'z'
                pz = z0 if inclina > 0 else z1
                px_, pz_ = 8, pz
                for _ in range(lado):
                    px_, pz_ = 16 - pz_, px_
                # inclinar hacia fuera es positivo mirando al sur
                s = {0: 1, 1: 1, 2: -1, 3: -1}[lado]
                rot = giro(eje, abs(inclina) * (1 if inclina > 0 else -1) * s, (px_, y0, pz_))
            els.append(pieza((min(ax, bx), y0, min(az, bz)), (max(ax, bx), y1, max(az, bz)), tex, rot=rot, **k))
        if not piezas_de_luz:
            g((5.4, 2, 12.4), (10.6, 9, 16), '#osc'); g((6, 9, 13), (10, 10.4, 15.6), '#acero')
            g((6.4, 10, 13.2), (9.6, 18.6, 15.2), '#aosc', 0); g((5.8, 12.6, 12.9), (10.2, 14, 15.5), '#acero')
            g((6.6, 18.2, 12.6), (9.4, 21.4, 14.8), '#osc'); g((7, 21, 11), (9, 23, 13.6), '#acero'); g((7.4, 22.4, 9.6), (8.6, 23.6, 11.6), '#aosc')
        else:
            g((7, 3.2, 16), (9, 8, 16.25), '#luz', brillo='todo'); g((7.3, 10.4, 15.2), (8.7, 12.4, 15.45), '#luz', brillo='todo'); g((7.3, 14.2, 15.2), (8.7, 18, 15.45), '#luz', brillo='todo')
            g((7.5, 21.3, 10.8), (8.5, 22.7, 11), '#luz', brillo='todo')
    return els


def base():
    els = [pieza((0, 0, 0), (16, 2, 16), '#osc', **{f: fc('#lado', uv=[0, 11, 16, 13]) for f in LADOS}),
           pieza((1, 2, 1), (15, 6, 15), '#osc', up=fc('#tapa', uv=[1, 1, 15, 15]), **{f: fc('#lado', uv=[1, 2, 15, 6]) for f in LADOS})]
    for x in (0.2, 12.8):
        for z in (0.2, 12.8):
            els += [pieza((x, 2, z), (x + 3, 7.4, z + 3), '#acero'), pieza((x + 0.6, 7.4, z + 0.6), (x + 2.4, 8.4, z + 2.4), '#aosc')]
    return els + prisma_y(3.4, 6, 7.2, '#acero') + prisma_y(2.4, 7.2, 8, '#aosc') + garras(False)


def luces():
    els = garras(True)
    for x in (0.2, 12.8):
        for z in (0.2, 12.8):
            els.append(pieza((x + 0.9, 8.4, z + 0.9), (x + 2.1, 9.6, z + 2.1), '#luz', brillo='todo'))
    for f, t in (((3.4, 4.2, 0.85), (5.2, 5, 1)), ((10.8, 4.2, 0.85), (12.6, 5, 1)), ((3.4, 4.2, 15), (5.2, 5, 15.15)), ((10.8, 4.2, 15), (12.6, 5, 15.15)),
                 ((0.85, 4.2, 3.4), (1, 5, 5.2)), ((0.85, 4.2, 10.8), (1, 5, 12.6)), ((15, 4.2, 3.4), (15.15, 5, 5.2)), ((15, 4.2, 10.8), (15.15, 5, 12.6))):
        els.append(pieza(f, t, '#luz', brillo='todo'))
    return els + prisma_y(1.7, 8, 8.4, '#luz', brillo='todo')


def cristal():
    """Una aguja doble, el triple de grande que la del otro núcleo. Su centro, en (8, 8, 8)."""
    els = []
    for i, (r, y0, y1) in enumerate(((2.9, 4, 12), (2.2, 1.4, 14.6), (1.4, -1.2, 17.2), (0.7, -3.2, 19.4))):
        els += [pieza((8 - r, y0, 8 - r), (8 + r, y1, 8 + r), '#c', brillo='todo', off=(i, 0)),
                pieza((8 - r * 0.96, y0 + 0.7, 8 - r * 0.96), (8 + r * 0.96, y1 - 0.7, 8 + r * 0.96), '#c', brillo='todo', off=(3, i), rot=giro('y', 45, (8, 8, 8)))]
    return els


def aro():
    """El aro que gira alrededor del cristal."""
    r, s = 9.6, 9.6 * math.tan(math.pi / 8) + 0.1
    els = []
    for g in (0, 45):
        rot = giro('y', g, (8, 8, 8)) if g else None
        for f, t in (((8 - s, 7.3, 8 + r - 1.5), (8 + s, 8.7, 8 + r)), ((8 - s, 7.3, 8 - r), (8 + s, 8.7, 8 - r + 1.5)),
                     ((8 + r - 1.5, 7.31, 8 - s), (8 + r, 8.71, 8 + s)), ((8 - r, 7.31, 8 - s), (8 - r + 1.5, 8.71, 8 + s))):
            els.append(pieza(f, t, '#acero' if g else '#aosc', rot=rot))
    return els


def tela_equipo():
    """La bandera del equipo, en grises: el juego la tiñe. Un escudo con un rayo, y los bordes gastados."""
    v, u = np.mgrid[0:32, 0:48].astype(float)
    k = 205 + 18 * np.sin(u * 0.5 + np.sin(v * 0.3) * 1.3) - (v % 3 == 0) * 6
    esc = (np.abs(u - 24) < 9) & (v > 5) & (v < 27) & (np.abs(u - 24) < 9 - np.maximum(0, v - 17) * 0.95)
    dentro = (np.abs(u - 24) < 7.4) & (v > 6.6) & (v < 25) & (np.abs(u - 24) < 7.4 - np.maximum(0, v - 17) * 0.95)
    k = np.where(esc, 70, k); k = np.where(dentro, 118, k)
    ray = ((v >= 8) & (v < 16) & (np.abs(u - (26.5 - (v - 8) * 0.45)) < 1.9)) | ((v >= 14) & (v < 23) & (np.abs(u - (25.4 - (v - 14) * 0.5)) < 1.7 - (v - 14) * 0.12)) | ((v >= 14) & (v < 16) & (u > 21) & (u < 28))
    k = np.where(ray & dentro, 255, k)
    k = np.where((v < 2) | (v > 29), k * 0.72, k)
    im = np.zeros((32, 48, 4), np.uint8)
    im[..., :3] = np.clip(k, 0, 255)[..., None]; im[..., 3] = 255
    im[..., 3] = np.where((u > 45) & (np.sin(v * 1.7) > 0.4), 0, im[..., 3])
    Image.fromarray(im, 'RGBA').save(f'{px.OUT}/textures/entity/barco/bandera_equipo.png')


def build_guerra():
    save(placa(True), 'nucleo_guerra_lado'); save(tapa(), 'nucleo_guerra_tapa'); save(luz_tenida(), 'nucleo_guerra_luz'); save(cristal_blanco(), 'nucleo_guerra_cristal')
    azul = Tex()
    for y in range(16):
        for x in range(16):
            azul.px(x, y, R(CYAN, 7 + (1 if (x + y) % 5 < 2 else 0)))
    T = {'lado': 'nucleo_guerra_lado', 'tapa': 'nucleo_guerra_tapa', 'osc': 'asalto_oscuro', 'acero': 'acero', 'aosc': 'acero_oscuro', 'particle': 'asalto_oscuro'}
    modelo('nucleo_guerra', T, base())
    modelo('nucleo_guerra_luces', {'luz': 'nucleo_guerra_luz', 'particle': 'nucleo_guerra_luz'}, tenir(luces()))
    modelo('nucleo_guerra_cristal', {'c': 'nucleo_guerra_cristal', 'particle': 'nucleo_guerra_cristal'}, tenir(cristal()))
    modelo('nucleo_guerra_aro', {'acero': 'acero', 'aosc': 'acero_oscuro', 'particle': 'acero'}, aro())
    sube = json.loads(json.dumps(cristal()))
    for e in sube:
        e['from'][1] += 9; e['to'][1] += 9
        if 'rotation' in e:
            e['rotation']['origin'][1] += 9
    modelo('nucleo_guerra_item', dict(T, luz='visor_cian', c='nucleo_cristal'), base() + luces() + sube,
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -2.6, 0], 'scale': [0.46, 0.46, 0.46]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.25, 0.25, 0.25]},
                    'fixed': {'translation': [0, -2, 0], 'scale': [0.42, 0.42, 0.42]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.32, 0.32, 0.32]},
                    'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.34, 0.34, 0.34]}})
    objeto('nucleo_guerra', 'nucleo_guerra_item')
    blockstate('nucleo_guerra', {'variants': {'activa=false': {'model': B('nucleo_guerra')}, 'activa=true': {'model': B('nucleo_guerra')}}})
    tela_equipo()


if __name__ == '__main__':
    build_guerra(); print('hecho')

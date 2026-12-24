"""Ayudas para modelos de vehículos hechos con muchas piezas: cajas con el dibujo a escala (1 píxel del modelo = 1 de la
textura), cajas inclinadas y ruedas redondas de verdad.
"""
from geo import box, fc, FACES
import math


def giro(eje, angulo, origen):
    return {'origin': list(origen), 'axis': eje, 'angle': angulo}


def medida(f, t, cara):
    dx, dy, dz = (t[i] - f[i] for i in range(3))
    return {'up': (dx, dz), 'down': (dx, dz), 'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy)}[cara]


def pieza(f, t, tex, rot=None, brillo=(), sin=(), off=(0, 0), **otras):
    """Una caja con la misma textura por todas partes. otras: textura distinta en una cara (up='#t') o un fc completo.
    off: desde qué píxel de la textura se empieza a leer."""
    caras = {}
    for c in FACES:
        if c in sin:
            continue
        x = otras.get(c, tex)
        if isinstance(x, dict):
            caras[c] = x
            continue
        w, h = medida(f, t, c)
        w, h = min(w, 16), min(h, 16)
        u, v = min(off[0], 16 - w), min(off[1], 16 - h)
        caras[c] = fc(x, uv=[round(k, 3) for k in (u, v, u + w, v + h)], glow=c in brillo or brillo == 'todo')
    return box([round(k, 3) for k in f], [round(k, 3) for k in t], caras, rot=rot)


def rueda(cx, cy, cz, r, ancho, lado, banda, detalle=True, uv=None):
    """Rueda de 16 lados con el eje a lo ancho (x). lado: textura redonda (con las esquinas transparentes)."""
    a = ancho / 2
    s = r * math.tan(math.pi / 16)
    uv = uv or [0, 0, 16, 16]
    els = [box([round(cx - a, 3), cy - r, cz - r], [round(cx + a, 3), cy + r, cz + r],
               {'east': fc(lado, uv=uv), 'west': fc(lado, uv=uv)})]
    r2 = r * 0.985
    for k, ang in enumerate((0, 22.5, 45, -22.5)):
        rot = None if ang == 0 else giro('x', ang, (cx, cy, cz))
        b = [0, 4 * k, min(16, ancho), 4 * k + min(4, 2 * s)]
        els.append(box([round(cx - a, 3), round(cy - r2, 3), round(cz - s, 3)], [round(cx + a, 3), round(cy + r2, 3), round(cz + s, 3)],
                       {'up': fc(banda, uv=b), 'down': fc(banda, uv=b)}, rot=rot))
        els.append(box([round(cx - a, 3), round(cy - s, 3), round(cz - r2, 3)], [round(cx + a, 3), round(cy + s, 3), round(cz + r2, 3)],
                       {'north': fc(banda, uv=b), 'south': fc(banda, uv=b)}, rot=rot))
    return els


def en(dx, dy, dz):
    """Para escribir las piezas en píxeles desde el centro del suelo del vehículo: les suma dónde cae ese punto en el modelo."""
    d = (dx, dy, dz)

    def p(f, t, tex, rot=None, **otras):
        if rot:
            rot = dict(rot, origin=[round(rot['origin'][i] + d[i], 3) for i in range(3)])
        return pieza(tuple(f[i] + d[i] for i in range(3)), tuple(t[i] + d[i] for i in range(3)), tex, rot=rot, **otras)
    return p


def dos(p, f, t, tex, rot=None, **otras):
    """La misma pieza a los dos lados (x y -x)."""
    f2, t2 = (-t[0], f[1], f[2]), (-f[0], t[1], t[2])
    r2 = None
    if rot:
        o = rot['origin']
        r2 = dict(rot, origin=[-o[0], o[1], o[2]], angle=rot['angle'] if rot['axis'] == 'x' else -rot['angle'])
    return [p(f, t, tex, rot=rot, **otras), p(f2, t2, tex, rot=r2, **otras)]

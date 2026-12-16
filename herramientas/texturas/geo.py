"""Ayudas para construir modelos de bloque con relieve."""
FACES = ['north', 'south', 'east', 'west', 'up', 'down']
OPP = {'north':'south','south':'north','east':'west','west':'east','up':'down','down':'up'}
GLOW = {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}

def box(f, t, faces, rot=None, shade=True, name=None, glow=False):
    e = {'from': list(f), 'to': list(t), 'faces': faces}
    if rot: e['rotation'] = rot
    if not shade: e['shade'] = False
    if glow: e['neoforge_data'] = dict(GLOW)
    if name: e['name'] = name
    return e

def fc(tex, cull=None, uv=None, rot=None, glow=False, tint=None):
    d = {'texture': tex}
    if uv: d['uv'] = uv
    if cull: d['cullface'] = cull
    if rot: d['rotation'] = rot
    if glow: d['neoforge_data'] = dict(GLOW)
    return d

WALL_UV = [0, 0, 16, 1]  # franja del marco para las paredes interiores

def beams(tex, marco='#marco', b=2, inset=1, skip=()):
    """12 vigas en las aristas. tex: textura por cara exterior."""
    els = []
    lo, hi = (0, b), (16 - b, 16)
    def wall(): return fc(marco, uv=[0, 0, 16, 1])
    # postes verticales (a lo largo de y)
    for xs, xn in ((lo, 'west'), (hi, 'east')):
        for zs, zn in ((lo, 'north'), (hi, 'south')):
            fa = {xn: fc(tex[xn], xn), zn: fc(tex[zn], zn), 'up': fc(tex['up'], 'up'), 'down': fc(tex['down'], 'down'),
                  OPP[xn]: wall(), OPP[zn]: wall()}
            els.append(box((xs[0], 0, zs[0]), (xs[1], 16, zs[1]), fa))
    # vigas a lo largo de x (arriba/abajo, norte/sur)
    for ys, yn in ((lo, 'down'), (hi, 'up')):
        for zs, zn in ((lo, 'north'), (hi, 'south')):
            fa = {yn: fc(tex[yn], yn), zn: fc(tex[zn], zn), OPP[yn]: wall(), OPP[zn]: wall()}
            els.append(box((b, ys[0], zs[0]), (16 - b, ys[1], zs[1]), fa))
    # vigas a lo largo de z (arriba/abajo, este/oeste)
    for ys, yn in ((lo, 'down'), (hi, 'up')):
        for xs, xn in ((lo, 'west'), (hi, 'east')):
            fa = {yn: fc(tex[yn], yn), xn: fc(tex[xn], xn), OPP[yn]: wall(), OPP[xn]: wall()}
            els.append(box((xs[0], ys[0], b), (xs[1], ys[1], 16 - b), fa))
    return els

def framed(tex, marco='#marco', inset=1, b=2, body=True, glow_faces=()):
    els = beams(tex, marco, b, inset)
    if body:
        i = inset
        els.append(box((i, i, i), (16 - i, 16 - i, 16 - i),
                       {f: fc(tex[f], f, glow=(f in glow_faces)) for f in FACES}))
    return els

def overlay(f, t, faces_tex, glow=True, cull=True, inflate=0.0):
    """Capa extra encima de un elemento (para brillos que no son toda la cara)."""
    ff = [v - inflate for v in f]; tt = [v + inflate for v in t]
    return box(ff, tt, {k: fc(v, k if cull else None, glow=glow) for k, v in faces_tex.items()})

def block_model(textures, elements, parent='minecraft:block/block', render_type=None, ao=None, display=None):
    d = {'parent': parent}
    if render_type: d['render_type'] = render_type
    if ao is not None: d['ambientocclusion'] = ao
    d['textures'] = textures
    d['elements'] = elements
    if display: d['display'] = display
    return d

"""Visor 3D sencillo para modelos de bloque de Minecraft (ortográfico, ray-casting con numpy)."""
import json, math, os
import numpy as np
from PIL import Image

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets')
CREATE = '/tmp/ref/create/src/main/resources/assets'
DEFENSA = ASSETS.replace(os.path.join('src', 'main'), os.path.join('defensa', 'src', 'main'))   # el segundo mod
ESPACIO = ASSETS.replace(os.path.join('src', 'main'), os.path.join('espacio', 'src', 'main'))   # el tercero
CROMO = ASSETS.replace(os.path.join('src', 'main'), os.path.join('cromo', 'src', 'main'))   # el cuarto
JURASICO = ASSETS.replace(os.path.join('src', 'main'), os.path.join('jurasico', 'src', 'main'))   # el quinto
PLANETA = ASSETS.replace(os.path.join("src", "main"), os.path.join("planeta", "src", "main"))   # el sexto
INFECCION = ASSETS.replace(os.path.join("src", "main"), os.path.join("infeccion", "src", "main"))   # el séptimo
FERIA = ASSETS.replace(os.path.join("src", "main"), os.path.join("feria", "src", "main"))   # el séptimo
COCINA = FERIA.replace("feria", "cocina").replace("voltaje_feria", "voltaje_cocina")
HEROE = FERIA.replace("feria", "heroe")

VANILLA = {
 'minecraft:block/block': {},
 'minecraft:block/cube': {'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{
   'down':{'texture':'#down','cullface':'down'},'up':{'texture':'#up','cullface':'up'},
   'north':{'texture':'#north','cullface':'north'},'south':{'texture':'#south','cullface':'south'},
   'west':{'texture':'#west','cullface':'west'},'east':{'texture':'#east','cullface':'east'}}}]},
 'minecraft:block/cube_all': {'parent':'minecraft:block/cube','textures':{'particle':'#all','down':'#all','up':'#all','north':'#all','south':'#all','west':'#all','east':'#all'}},
 'minecraft:block/cube_bottom_top': {'parent':'minecraft:block/cube','textures':{'particle':'#side','down':'#bottom','up':'#top','north':'#side','south':'#side','west':'#side','east':'#side'}},
 'minecraft:block/cube_column': {'parent':'minecraft:block/cube','textures':{'particle':'#side','down':'#end','up':'#end','north':'#side','south':'#side','west':'#side','east':'#side'}},
 'minecraft:block/cross': {'elements':[{'from':[0.8,0,8],'to':[15.2,16,8],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'shade':False,'faces':{'north':{'uv':[0,0,16,16],'texture':'#cross'},'south':{'uv':[0,0,16,16],'texture':'#cross'}}},{'from':[8,0,0.8],'to':[8,16,15.2],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'shade':False,'faces':{'west':{'uv':[0,0,16,16],'texture':'#cross'},'east':{'uv':[0,0,16,16],'texture':'#cross'}}}]},
 'minecraft:block/orientable': {'parent':'minecraft:block/orientable_with_bottom','textures':{'bottom':'#top'}},
 'minecraft:block/orientable_with_bottom': {'parent':'minecraft:block/cube','textures':{'particle':'#front','down':'#bottom','up':'#top','north':'#front','east':'#side','south':'#side','west':'#side'}},
}

def load_model(name, overrides=None):
    if isinstance(name, dict):
        d = name
    elif name in VANILLA:
        d = VANILLA[name]
    else:
        ns, p = name.split(':') if ':' in name else ('minecraft', name)
        d = json.load(open(f'{DEFENSA if ns == "voltaje_defensa" else ESPACIO if ns == "voltaje_espacio" else CROMO if ns == "voltaje_cromo" else JURASICO if ns == "voltaje_jurasico" else PLANETA if ns == "voltaje_planeta" else INFECCION if ns == "voltaje_infeccion" else FERIA if ns == "voltaje_feria" else COCINA if ns == "voltaje_cocina" else HEROE if ns == "voltaje_heroe" else ASSETS}/{ns}/models/{p}.json'))
    textures = {}
    elements = None
    if 'parent' in d:
        pt, pe = load_model(d['parent'])
        textures.update(pt); elements = pe
    textures.update(d.get('textures', {}))
    if 'elements' in d:
        elements = d['elements']
    return textures, elements

_texcache = {}
def load_tex(ref, frame=0):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    key = (ns, p, frame)
    if key in _texcache: return _texcache[key]
    for base in (ASSETS, DEFENSA, ESPACIO, CROMO, JURASICO, PLANETA, INFECCION, FERIA, COCINA, HEROE, CREATE):
        f = f'{base}/{ns}/textures/{p}.png'
        if os.path.exists(f):
            im = Image.open(f).convert('RGBA')
            w = im.width
            if im.height > w and os.path.exists(f + '.mcmeta'):
                n = im.height // w
                fr = frame % n
                im = im.crop((0, fr*w, w, fr*w+w))
            a = np.asarray(im).astype(np.float32) / 255.0
            _texcache[key] = a
            return a
    a = np.zeros((16,16,4),np.float32); a[...,0]=1; a[...,2]=1; a[...,3]=1
    a[::2, ::2, :3] = 0
    _texcache[key] = a
    return a

def resolve(textures, t):
    seen = 0
    while t.startswith('#') and seen < 20:
        t = textures.get(t[1:], 'missing'); seen += 1
    return t

SHADE = {'up':1.0,'down':0.5,'north':0.8,'south':0.8,'east':0.6,'west':0.6}
NORMALS = {'up':(0,1,0),'down':(0,-1,0),'north':(0,0,-1),'south':(0,0,1),'east':(1,0,0),'west':(-1,0,0)}

def default_uv(face, f, t):
    if face == 'north': return [16-t[0], 16-t[1], 16-f[0], 16-f[1]]
    if face == 'south': return [f[0], 16-t[1], t[0], 16-f[1]]
    if face == 'west':  return [f[2], 16-t[1], t[2], 16-f[1]]
    if face == 'east':  return [16-t[2], 16-t[1], 16-f[2], 16-f[1]]
    if face == 'up':    return [f[0], f[2], t[0], t[2]]
    if face == 'down':  return [f[0], 16-t[2], t[0], 16-f[2]]

def rot_matrix(axis, ang):
    a = math.radians(ang); c, s = math.cos(a), math.sin(a)
    if axis == 'x': return np.array([[1,0,0],[0,c,-s],[0,s,c]])
    if axis == 'y': return np.array([[c,0,s],[0,1,0],[-s,0,c]])
    return np.array([[c,-s,0],[s,c,0],[0,0,1]])

def state_matrix(x=0, y=0):
    # rotación de blockstate: primero x, luego y (en sentido horario visto desde arriba)
    return rot_matrix('y', -y) @ rot_matrix('x', -x)

def render(models, size=320, yaw=225, pitch=30, frame=0, scale=None, bg=(54,57,63,255), light=True, centro=(8, 8, 8)):
    """models: lista de (nombre_modelo, x_rot, y_rot) o nombre."""
    if isinstance(models, (str, dict)): models = [(models, 0, 0)]
    models = [(m, 0, 0) if isinstance(m, (str, dict)) else m for m in models]
    # cámara
    yw, pt = math.radians(yaw), math.radians(pitch)
    # dirección de visión (de la cámara hacia el bloque)
    cam = np.array([math.cos(pt)*math.sin(yw), math.sin(pt), math.cos(pt)*math.cos(yw)])
    d = -cam
    up_w = np.array([0,1,0.])
    right = np.cross(d, up_w); right /= np.linalg.norm(right)
    up = np.cross(right, d)
    sc = scale or (size / 28.0)
    ys, xs = np.mgrid[0:size, 0:size]
    sx = (xs + 0.5 - size/2) / sc
    sy = -(ys + 0.5 - size/2) / sc
    center = np.array([8,8,8.])
    O = np.array(centro, float)[None,None,:] + sx[...,None]*right + sy[...,None]*up - d*100
    O = O.reshape(-1,3); D = np.broadcast_to(d, O.shape)
    N = O.shape[0]
    best_t = np.full(N, np.inf); out = np.zeros((N,4))
    hits = []
    for m in models:
        mname, bx, by = m[:3]
        off = np.array(m[3], float) if len(m) > 3 else np.zeros(3)  # desplazamiento en píxeles (otro bloque)
        textures, elements = load_model(mname)
        Ms = m[4] if len(m) > 4 else state_matrix(bx, by)   # m[4]: giro cualquiera (piezas móviles), alrededor de (8, 8, 8)
        for el in elements or []:
            f = np.array(el['from'], float); t = np.array(el['to'], float)
            r = el.get('rotation')
            # solo los rayos que caen en el recuadro de la pieza en la pantalla
            q = np.array([(a, b, c) for a in (f[0], t[0]) for b in (f[1], t[1]) for c in (f[2], t[2])], float)
            if r:
                q = (q - np.array(r['origin'], float)) @ rot_matrix(r['axis'], r['angle']).T + np.array(r['origin'], float)
            q = (q - center) @ Ms.T + center + off - np.array(centro, float)
            px_, py_ = q @ right * sc + size / 2, -(q @ up) * sc + size / 2
            x0, x1 = max(0, int(px_.min()) - 1), min(size, int(px_.max()) + 2)
            y0, y1 = max(0, int(py_.min()) - 1), min(size, int(py_.max()) + 2)
            if x0 >= x1 or y0 >= y1: continue
            sel = (np.arange(y0, y1)[:, None] * size + np.arange(x0, x1)[None]).ravel()
            # transformar rayo a espacio local: primero deshacer rotación de blockstate (alrededor de 8,8,8)
            Ol = (O[sel] - off - center) @ Ms + center  # inversa de Ms es Ms.T => (Ms.T @ v) = v @ Ms
            Dl = D[sel] @ Ms
            if r:
                R = rot_matrix(r['axis'], r['angle']); org = np.array(r['origin'], float)
                Ol = (Ol - org) @ R + org
                Dl = Dl @ R
            with np.errstate(divide='ignore', invalid='ignore'):
                inv = 1.0 / Dl
                t1 = (f - Ol) * inv; t2 = (t - Ol) * inv
            tmin = np.minimum(t1, t2); tmax = np.maximum(t1, t2)
            tmin = np.nan_to_num(tmin, nan=-np.inf); tmax = np.nan_to_num(tmax, nan=np.inf)
            tn = tmin.max(1); tf = tmax.min(1)
            axis = tmin.argmax(1)
            hit = (tf >= tn) & (tf > 0)
            # para cajas planas (grosor 0) permitir golpe
            idx = np.nonzero(hit)[0]
            if len(idx) == 0: continue
            P = Ol[idx] + Dl[idx]*tn[idx,None]
            ax = axis[idx]
            dl = Dl[idx]
            faces = el['faces']
            col = np.zeros((len(idx),4))
            for fname, fd in faces.items():
                nx = NORMALS[fname]
                a = [i for i in range(3) if nx[i] != 0][0]; sgn = nx[a]
                m = (ax == a) & (np.sign(dl[:,a]) == -sgn)
                if not m.any(): continue
                Pm = P[m]
                uv = fd.get('uv') or default_uv(fname, f, t)
                # coordenadas normalizadas en la cara
                def nrm(v, lo, hi):
                    return (v - lo) / (hi - lo) if hi != lo else np.zeros_like(v)
                if fname == 'north': s_ = nrm(Pm[:,0], t[0], f[0]); t_ = nrm(Pm[:,1], t[1], f[1])
                elif fname == 'south': s_ = nrm(Pm[:,0], f[0], t[0]); t_ = nrm(Pm[:,1], t[1], f[1])
                elif fname == 'west': s_ = nrm(Pm[:,2], f[2], t[2]); t_ = nrm(Pm[:,1], t[1], f[1])
                elif fname == 'east': s_ = nrm(Pm[:,2], t[2], f[2]); t_ = nrm(Pm[:,1], t[1], f[1])
                elif fname == 'up': s_ = nrm(Pm[:,0], f[0], t[0]); t_ = nrm(Pm[:,2], f[2], t[2])
                else: s_ = nrm(Pm[:,0], f[0], t[0]); t_ = nrm(Pm[:,2], t[2], f[2])
                rot = fd.get('rotation', 0)
                for _ in range(rot // 90):
                    s_, t_ = t_, 1 - s_
                u = uv[0] + (uv[2]-uv[0]) * s_
                v = uv[1] + (uv[3]-uv[1]) * t_
                tex = load_tex(resolve(textures, fd['texture']), frame)
                th, tw = tex.shape[:2]
                ui = np.clip((u/16*tw).astype(int) - ((uv[2] < uv[0]) & False), 0, tw-1)
                # muestreo nearest con corrección de borde
                ui = np.clip(np.floor(u/16*tw - 1e-6*np.sign(uv[2]-uv[0]+1e-9)).astype(int), 0, tw-1)
                vi = np.clip(np.floor(v/16*th - 1e-6*np.sign(uv[3]-uv[1]+1e-9)).astype(int), 0, th-1)
                c = tex[vi, ui].copy()
                nd = fd.get('neoforge_data') or el.get('neoforge_data') or {}
                emis = nd.get('block_light', 0) >= 14
                if light and el.get('shade', True) and not emis:
                    # normal en mundo
                    nw = np.array(nx, float)
                    if r: nw = R @ nw
                    nw = Ms @ nw
                    k = int(np.argmax(np.abs(nw)))
                    wname = {(1,1):'up',(1,-1):'down',(2,-1):'north',(2,1):'south',(0,1):'east',(0,-1):'west'}[(k, int(np.sign(nw[k])))]
                    c[:,:3] *= SHADE[wname]
                col[m] = c
            hits.append((sel[idx], tn[idx], col))
    # componer: el golpe más cercano con alpha >= 0.1
    allidx = np.concatenate([h[0] for h in hits]) if hits else np.array([],int)
    allt = np.concatenate([h[1] for h in hits]) if hits else np.array([])
    allc = np.concatenate([h[2] for h in hits]) if hits else np.zeros((0,4))
    ok = allc[:,3] > 0.1
    allidx, allt, allc = allidx[ok], allt[ok], allc[ok]
    order = np.lexsort((allt, allidx))
    allidx, allt, allc = allidx[order], allt[order], allc[order]
    first = np.ones(len(allidx), bool); first[1:] = allidx[1:] != allidx[:-1]
    out[allidx[first]] = allc[first]
    img = np.zeros((N,4)); img[:] = np.array(bg)/255.0
    a = out[:,3:4] > 0.1
    img = np.where(a, np.concatenate([out[:,:3], np.ones((N,1))],1), img)
    return Image.fromarray((img.reshape(size,size,4)*255).astype(np.uint8))

def sheet(items, size=260, views=((225,30),(45,30)), path='/tmp/preview.png', cols=None, frame=0, labels=True):
    from PIL import ImageDraw
    cells = []
    for name, models in items:
        row = [render(models, size, yaw, pit, frame) for (yaw, pit) in views]
        cells.append((name, row))
    n = len(cells); cols = cols or min(n, 4)
    rows = (n + cols - 1)//cols
    W = size*len(views); H = size + 18
    S = Image.new('RGBA', (cols*W, rows*H), (30,32,36,255))
    dr = ImageDraw.Draw(S)
    for i, (name, row) in enumerate(cells):
        x0 = (i%cols)*W; y0 = (i//cols)*H
        for j, im in enumerate(row): S.paste(im, (x0+j*size, y0+18))
        if labels: dr.text((x0+4, y0+3), name, fill=(230,230,230,255))
    S.save(path)
    return path

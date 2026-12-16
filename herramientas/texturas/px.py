"""Herramientas de pixel art para las texturas de Create: Voltaje."""
import numpy as np, json, os, math
from PIL import Image

def hexc(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2],16), int(h[2:4],16), int(h[4:6],16), a)

def ramp(*hs): return [hexc(h) for h in hs]

# Rampas con desplazamiento de tono (oscuro -> claro)
STEEL  = ramp('#121519','#1a1e24','#232830','#2d343d','#39414c','#47515d','#57626e','#6a7581','#7e8a95','#95a0aa','#adb7bf','#c6ced4','#dfe5e9','#f3f6f8')
COPPER = ramp('#240e09','#3d170e','#5a2213','#7a3019','#9a3f1f','#b85226','#cf6730','#e1803f','#ec9d58','#f4bd80','#fad9ae','#fff0da')
BRASS  = ramp('#271a08','#40290c','#5e3e12','#7e5618','#9e701f','#bd8a28','#d6a537','#e8c04f','#f3d878','#fae9a8','#fff7d8')
GOLD   = ramp('#2e1f05','#4f3507','#7a520b','#a8730f','#cf9618','#ebb928','#f8d74a','#fdeb86','#fff8c6')
BLUE   = ramp('#0b1026','#111a3a','#182752','#20366c','#2a4888','#365ca4','#4774bd','#5f8fd3','#80ade3','#a9cbef','#d3e6f8')
CYAN   = ramp('#04161c','#062a33','#09404c','#0c5a69','#117787','#1797a6','#20b6c2','#38d2da','#66e6ea','#a0f4f4','#d6fdfc','#ffffff')
FIRE   = ramp('#1e0702','#3d0d03','#621505','#8c2006','#b8310a','#dd4a10','#f26c1a','#fb9128','#ffb53e','#ffd462','#ffeb9c','#fff9dc')
GREEN  = ramp('#071a0b','#0c2c13','#12431c','#195e26','#227c30','#2e9b3b','#40b949','#5fd25d','#8ae67c','#b9f5a6','#e3ffd6')
RED    = ramp('#1f0505','#3a0909','#5c0f0f','#821616','#a61f1f','#c92e2a','#e5463a','#f56d5c','#fd9e8c','#ffd0c4')
AMBER  = ramp('#2a1702','#4a2a04','#734306','#9c5e08','#c57b0b','#e69a12','#f7b82a','#fdd25a','#ffe797','#fff6d0')
HAZ    = ramp('#2e2204','#584107','#8a670a','#bb8d0d','#e2b112','#f6cc2b','#fde36a')
RUBBER = ramp('#0b0b0e','#121216','#19191e','#212128','#2a2a33','#35353f','#42424e','#525261')
PURPLE = ramp('#14061f','#240b38','#361154','#4b1873','#622293','#7b31b1','#9548c9','#ad68dc','#c792ea','#e0bff6','#f6e8ff')
CERAM  = ramp('#5d5348','#7a6f62','#988c7d','#b5aa9a','#cfc5b6','#e3dbcf','#f2ece3','#fbf8f3')
GLASS  = ramp('#0a0f14','#0f171f','#14202b','#1b2b38','#243848','#2f475a','#3d5a70','#557590','#7896b0','#a4bfd4','#d2e3ee')
CREAM  = ramp('#6b6152','#8a7f6c','#a99d88','#c7bca5','#ded5c0','#ece6d6','#f7f3ea')
WHITE = (255,255,255,255); CLEAR = (0,0,0,0)

def h2(x, y, s=0):
    n = (x * 374761393 + y * 668265263 + s * 2147483647) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffff) / 65535.0

class Tex:
    def __init__(self, w=16, h=16, fill=CLEAR):
        self.w, self.h = w, h
        self.a = np.zeros((h, w, 4), np.uint8); self.a[:] = fill
    def copy(self):
        t = Tex(self.w, self.h); t.a = self.a.copy(); return t
    def px(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h and c is not None:
            if len(c) == 4 and c[3] < 255 and c[3] > 0:
                base = self.a[y, x].astype(float); al = c[3] / 255.0
                if base[3] == 0:
                    self.a[y, x] = c
                else:
                    self.a[y, x, :3] = (base[:3] * (1 - al) + np.array(c[:3]) * al).astype(np.uint8)
            else:
                self.a[y, x] = c
    def get(self, x, y): return tuple(int(v) for v in self.a[y, x])
    def rect(self, x0, y0, x1, y1, c):  # inclusive
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): self.px(x, y, c)
    def hline(self, x0, x1, y, c):
        for x in range(x0, x1 + 1): self.px(x, y, c)
    def vline(self, x, y0, y1, c):
        for y in range(y0, y1 + 1): self.px(x, y, c)
    def border(self, x0, y0, x1, y1, tl, br=None, corner=None):
        br = br or tl
        self.hline(x0, x1, y0, tl); self.vline(x0, y0, y1, tl)
        self.hline(x0, x1, y1, br); self.vline(x1, y0, y1, br)
        if corner:
            self.px(x1, y0, corner); self.px(x0, y1, corner)
    def paste(self, other, ox, oy):
        for y in range(other.h):
            for x in range(other.w):
                c = tuple(int(v) for v in other.a[y, x])
                if c[3] > 0: self.px(ox + x, oy + y, c)
    def rot90(self, k=1):
        t = Tex(self.h, self.w) if k % 2 else Tex(self.w, self.h); t.a = np.rot90(self.a, k).copy(); t.w, t.h = t.a.shape[1], t.a.shape[0]; return t
    def flip_h(self):
        t = self.copy(); t.a = self.a[:, ::-1].copy(); return t
    def flip_v(self):
        t = self.copy(); t.a = self.a[::-1].copy(); return t
    def img(self): return Image.fromarray(self.a, 'RGBA')

def lerpc(c1, c2, t):
    return tuple(int(round(c1[i] + (c2[i] - c1[i]) * t)) for i in range(4))

def shade(c, k):
    """aclarar (k>0) u oscurecer (k<0) un color de forma simple."""
    if k >= 0: return tuple(int(c[i] + (255 - c[i]) * k) if i < 3 else c[i] for i in range(4))
    return tuple(int(c[i] * (1 + k)) if i < 3 else c[i] for i in range(4))

def R(r, i):
    return r[max(0, min(len(r) - 1, int(i)))]

def strip(frames):
    """Une varios fotogramas en una tira vertical (textura animada)."""
    w, h = frames[0].w, frames[0].h
    t = Tex(w, h * len(frames))
    for i, f in enumerate(frames): t.a[i * h:(i + 1) * h] = f.a
    return t

# ---------------------------------------------------------------- piezas
def brushed(t, x0, y0, x1, y1, r, base, seed=0, amount=1, vertical=False, density=0.1):
    """Metal cepillado: vetas finas en una dirección."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            a, b = (x, y) if vertical else (y, x)
            line = h2(a, 7, seed)  # cada fila/columna tiene un tono propio
            k = 0
            if line < 0.12: k = -amount
            elif line > 0.9: k = amount
            if h2(x, y, seed + 31) < density * 0.5: k += (1 if h2(x, y, seed + 5) > 0.5 else -1)
            t.px(x, y, R(r, base + k))

def speckle(t, x0, y0, x1, y1, r, base, seed=0, p=0.18):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            n = h2(x, y, seed); k = 0
            if n < p * 0.5: k = -1
            elif n > 1 - p * 0.5: k = 1
            t.px(x, y, R(r, base + k))

def bolt(t, x, y, r=STEEL, base=9):
    """Tornillo de 2x2 con brillo arriba-izquierda."""
    t.px(x, y, R(r, base + 2)); t.px(x + 1, y, R(r, base))
    t.px(x, y + 1, R(r, base - 1)); t.px(x + 1, y + 1, R(r, base - 4))

def rivet(t, x, y, r=STEEL, base=10):
    t.px(x, y, R(r, base)); t.px(x + 1, y + 1, R(r, base - 6)) if False else None

def bevel(t, x0, y0, x1, y1, r, base, up=2, down=-2, fill=True, seed=0, brush=False):
    """Placa con relieve: borde claro arriba/izq. y oscuro abajo/der."""
    if fill:
        if brush: brushed(t, x0, y0, x1, y1, r, base, seed)
        else: t.rect(x0, y0, x1, y1, R(r, base))
    t.hline(x0, x1, y0, R(r, base + up)); t.vline(x0, y0, y1, R(r, base + up - 1))
    t.hline(x0, x1, y1, R(r, base + down)); t.vline(x1, y0 + 1, y1, R(r, base + down + 1))
    t.px(x0, y0, R(r, base + up + 1))

def recess(t, x0, y0, x1, y1, r, base, depth=2, fill=True):
    """Hueco hundido: sombra arriba/izq., luz abajo/der."""
    if fill: t.rect(x0, y0, x1, y1, R(r, base))
    t.hline(x0, x1, y0, R(r, base - depth)); t.vline(x0, y0, y1, R(r, base - depth))
    t.hline(x0 + 1, x1, y1, R(r, base + 1)); t.vline(x1, y0 + 1, y1, R(r, base + 1))

def vents(t, x0, y0, x1, y1, r=STEEL, base=6, gap=2, vertical=False):
    """Rejilla de ventilación: ranuras oscuras con labio iluminado."""
    if not vertical:
        for y in range(y0, y1 + 1, gap):
            t.hline(x0, x1, y, R(r, base - 4))
            if y + 1 <= y1 + 1: t.hline(x0, x1, y + 1, R(r, base + 2)) if gap > 1 else None
            t.px(x0, y, R(r, base - 3)); t.px(x1, y, R(r, base - 3))
    else:
        for x in range(x0, x1 + 1, gap):
            t.vline(x, y0, y1, R(r, base - 4))
            if gap > 1: t.vline(x + 1, y0, y1, R(r, base + 2))

def coil_h(t, x0, y0, x1, y1, r=COPPER, base=6, seed=0):
    """Bobinado horizontal (hilos de cobre) con sombreado cilíndrico vertical."""
    hgt = y1 - y0 + 1
    for y in range(y0, y1 + 1):
        p = (y - y0 + 0.5) / hgt          # 0..1
        cyl = math.cos((p - 0.35) * math.pi) # más luz arriba del centro
        k = int(round(cyl * 3 - 1.2))
        alt = 1 if (y - y0) % 2 == 0 else -1
        for x in range(x0, x1 + 1):
            kk = k + (alt if alt > 0 else 0)
            # pequeños destellos y separación de hilos
            if (y - y0) % 2 == 1: kk -= 1
            if h2(x, y, seed) > 0.93: kk += 1
            t.px(x, y, R(r, base + kk))

def coil_v(t, x0, y0, x1, y1, r=COPPER, base=6, seed=0):
    w = x1 - x0 + 1
    for x in range(x0, x1 + 1):
        p = (x - x0 + 0.5) / w
        cyl = math.cos((p - 0.35) * math.pi)
        k = int(round(cyl * 3 - 1.2))
        for y in range(y0, y1 + 1):
            kk = k + (1 if (x - x0) % 2 == 0 else -1)
            if h2(x, y, seed) > 0.93: kk += 1
            t.px(x, y, R(r, base + kk))

def glass(t, x0, y0, x1, y1, r=GLASS, base=3, glint=True):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            k = (y - y0) / max(1, y1 - y0)
            t.px(x, y, R(r, base + 1 - int(k * 2)))
    if glint:
        # reflejo diagonal
        for i in range(0, 3):
            for d in (0, 1):
                xx, yy = x1 - 1 - i - d, y0 + 1 + i
                if x0 < xx < x1 and y0 <= yy < y1: t.px(xx, yy, lerpc(t.get(xx, yy), WHITE, 0.25 if d else 0.4))

def radial(t, cx, cy, rad, r, base_in, base_out, x0=0, y0=0, x1=None, y1=None, alpha=False):
    x1 = t.w - 1 if x1 is None else x1; y1 = t.h - 1 if y1 is None else y1
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy) / rad
            if d <= 1:
                t.px(x, y, R(r, round(base_in + (base_out - base_in) * d)))

def lightning(t, x, y, c, shadow=None):
    """Rayo pequeño (5x7) con sombra opcional."""
    pts = [(2,0),(3,0),(1,1),(2,1),(1,2),(0,3),(1,3),(2,3),(3,3),(2,4),(3,4),(1,5),(2,5),(1,6)]
    if shadow:
        for px_, py_ in pts: t.px(x + px_ + 1, y + py_ + 1, shadow)
    for px_, py_ in pts: t.px(x + px_, y + py_, c)

# ---------------------------------------------------------------- marco de máquina
def frame(t, r=STEEL, base=8, bolts=True, bolt_r=None, seed=0):
    """Marco exterior de 2 px (lo usan las vigas del modelo 3D) + sombra interior."""
    n = t.w - 1
    for i in range(t.w):
        for (x, y) in ((i, 0), (i, 1), (i, n), (i, n - 1), (0, i), (1, i), (n, i), (n - 1, i)):
            pass
    # anillo exterior (borde de la pieza): un tono medio y canto
    for i in range(t.w):
        # filas superior / inferior
        t.px(i, 0, R(r, base + 1)); t.px(i, 1, R(r, base + 2 + (1 if h2(i, 1, seed) > 0.85 else 0)))
        t.px(i, n, R(r, base - 2)); t.px(i, n - 1, R(r, base - 0))
        # columnas izquierda / derecha
    for i in range(t.h):
        t.px(0, i, R(r, base)); t.px(1, i, R(r, base + 2 + (1 if h2(1, i, seed) > 0.85 else 0)))
        t.px(n, i, R(r, base - 2)); t.px(n - 1, i, R(r, base - 0))
    # esquinas un poco más claras arriba-izq
    t.px(0, 0, R(r, base + 2))
    if bolts:
        br = bolt_r or r
        for (x, y) in ((0, 0), (n - 1, 0), (0, n - 1), (n - 1, n - 1)):
            t.px(x, y, R(br, base + 3)); t.px(x + 1, y, R(br, base + 1))
            t.px(x, y + 1, R(br, base + 1)); t.px(x + 1, y + 1, R(br, base - 2))

def panel_shadow(t, x0=2, y0=2, x1=13, y1=13, k=-0.18, k2=0.06):
    """Sombra de oclusión en el borde del panel hundido (todas las caras)."""
    for x in range(x0, x1 + 1):
        t.px(x, y0, shade(t.get(x, y0), k)); t.px(x, y1, shade(t.get(x, y1), k * 0.6))
    for y in range(y0 + 1, y1):
        t.px(x0, y, shade(t.get(x0, y), k)); t.px(x1, y, shade(t.get(x1, y), k * 0.6))

# ---------------------------------------------------------------- salida
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'voltaje')
WRITTEN = []
def save(t, name, kind='block', anim=None):
    p = f'{OUT}/textures/{kind}/{name}.png'
    t.img().save(p)
    mc = p + '.mcmeta'
    if anim:
        json.dump({'animation': anim}, open(mc, 'w'), indent=2)
    elif os.path.exists(mc):
        os.remove(mc)
    WRITTEN.append(name)

def model(name, data):
    json.dump(data, open(f'{OUT}/models/block/{name}.json', 'w'), indent=2)

def item_model(name, data):
    json.dump(data, open(f'{OUT}/models/item/{name}.json', 'w'), indent=2)

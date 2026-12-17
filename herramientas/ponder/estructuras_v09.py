"""Estructuras de las escenas Ponder de la v0.9: python3 estructuras_v09.py ../../src/main/resources/assets/voltaje/ponder"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
out = sys.argv[1]
def I(v): return ('int', v)
def build(name, height, blocks):
    palette, idx, entries = [], {}, []
    def sid(b):
        key = (b[0], tuple(sorted(b[1].items())) if len(b) > 1 else ())
        if key not in idx:
            idx[key] = len(palette)
            e = {'Name': b[0]}
            if len(b) > 1 and b[1]: e['Properties'] = dict(b[1])
            palette.append(e)
        return idx[key]
    for x in range(5):
        for z in range(5):
            if (x, 0, z) in blocks: continue
            blk = ('minecraft:white_concrete',) if (x + z) % 2 == 0 else ('minecraft:snow_block',)
            entries.append({'pos': ('list', 3, [I(x), I(0), I(z)]), 'state': I(sid(blk))})
    for (x, y, z), b in blocks.items():
        entries.append({'pos': ('list', 3, [I(x), I(y), I(z)]), 'state': I(sid(b))})
    d = {'size': ('list', 3, [I(5), I(height), I(5)]), 'entities': ('list', 10, []),
         'blocks': ('list', 10, entries), 'palette': ('list', 10, palette), 'DataVersion': I(3955)}
    nbt.save(f'{out}/{name}.nbt', d)
D6 = ['north', 'south', 'east', 'west', 'up', 'down']
def maq(n): return ('voltaje:' + n, {'activa': 'false'})
def tubo(n='tubo_objetos', **m):
    return ('voltaje:' + n, {d: m.get(d, 'nada') for d in D6})
cofre = lambda f='north': ('minecraft:chest', {'facing': f, 'type': 'single', 'waterlogged': 'false'})
farm = ('minecraft:farmland', {'moisture': '7'})
def cultivos(c, age, maquina):
    b = {}
    for x in range(5):
        for z in range(5):
            if (x, z) == (2, 2): continue
            b[(x, 0, z)] = farm
            b[(x, 1, z)] = (c, {'age': str(age)})
    b[(2, 1, 2)] = maq(maquina)
    return b
b = cultivos('minecraft:wheat', 7, 'cosechadora'); b[(2, 2, 2)] = cofre(); build('cosechadora', 3, b)
build('acelerador_cultivos', 2, cultivos('minecraft:carrots', 1, 'acelerador_cultivos'))
b = {(2, 1, 2): maq('criadora'), (2, 2, 2): cofre()}
build('criadora', 3, b)
b = {(2, 1, 2): maq('esquiladora'), (2, 2, 2): cofre()}
build('esquiladora', 3, b)
b = {(1, 1, 2): maq('taladora'), (1, 2, 2): cofre()}
for y in range(1, 5): b[(3, y, 2)] = ('minecraft:oak_log', {'axis': 'y'})
hoja = ('minecraft:oak_leaves', {'distance': '1', 'persistent': 'false', 'waterlogged': 'false'})
for (x, y, z) in [(2, 3, 2), (4, 3, 2), (3, 3, 1), (3, 3, 3), (2, 4, 2), (4, 4, 2), (3, 4, 1), (3, 4, 3), (3, 5, 2),
                  (2, 3, 1), (4, 3, 3), (2, 3, 3), (4, 3, 1)]:
    b[(x, y, z)] = hoja
b[(1, 1, 0)] = ('minecraft:oak_sapling', {'stage': '0'}); b[(0, 0, 0)] = ('minecraft:grass_block', {'snowy': 'false'})
b[(1, 0, 0)] = ('minecraft:grass_block', {'snowy': 'false'}); b[(3, 0, 2)] = ('minecraft:grass_block', {'snowy': 'false'})
build('taladora', 6, b)
build('tubos_objetos', 2, {
    (0, 1, 2): cofre('east'),
    (1, 1, 2): tubo(west='saca', east='conecta'),
    (2, 1, 2): tubo(west='conecta', east='conecta'),
    (3, 1, 2): tubo(west='conecta', east='conecta'),
    (4, 1, 2): cofre('west'),
})
build('antena_objetos', 2, {
    (0, 1, 1): cofre('east'),
    (1, 1, 1): tubo(west='saca', east='conecta'),
    (2, 1, 1): ('voltaje:antena_objetos', {'emisora': 'true'}),
    (2, 1, 3): ('voltaje:antena_objetos', {'emisora': 'false'}),
    (3, 1, 3): cofre('west'),
})
b = {(2, 2, 2): maq('excavadora'), (2, 3, 2): cofre()}
for x in range(5):
    for z in range(5):
        b[(x, 1, z)] = ('minecraft:stone',) if (x * 3 + z) % 4 else ('minecraft:iron_ore',)
build('excavadora', 4, b)
build('molino_viento', 3, {
    (2, 2, 2): ('voltaje:molino_viento', {'facing': 'south'}),
    (2, 1, 2): ('voltaje:cable', {d: ('true' if d in ('north', 'up') else 'false') for d in D6}),
    (2, 1, 1): ('voltaje:cable', {d: ('true' if d in ('north', 'south') else 'false') for d in D6}),
    (2, 1, 0): ('voltaje:lampara_electrica', {'lit': 'false'}),
})

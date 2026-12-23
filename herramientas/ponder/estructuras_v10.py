"""Estructuras de las escenas Ponder de la v0.10: python3 estructuras_v10.py ../../src/main/resources/assets/voltaje/ponder"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
out = sys.argv[1]
def I(v): return ('int', v)
def build(name, height, blocks, lado=5):
    palette, idx, entries = [], {}, []
    def sid(b):
        key = (b[0], tuple(sorted(b[1].items())) if len(b) > 1 else ())
        if key not in idx:
            idx[key] = len(palette)
            e = {'Name': b[0]}
            if len(b) > 1 and b[1]: e['Properties'] = dict(b[1])
            palette.append(e)
        return idx[key]
    for x in range(lado):
        for z in range(lado):
            if (x, 0, z) in blocks: continue
            blk = ('minecraft:white_concrete',) if (x + z) % 2 == 0 else ('minecraft:snow_block',)
            entries.append({'pos': ('list', 3, [I(x), I(0), I(z)]), 'state': I(sid(blk))})
    for (x, y, z), b in blocks.items():
        entries.append({'pos': ('list', 3, [I(x), I(y), I(z)]), 'state': I(sid(b))})
    d = {'size': ('list', 3, [I(lado), I(height), I(lado)]), 'entities': ('list', 10, []),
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

D6c = lambda *on: {d: ('true' if d in on else 'false') for d in D6}
bat = lambda f: ('voltaje:bateria', {'carga': '4', 'facing': f})
build('cargador_chunks', 2, {(2, 1, 2): maq('cargador_chunks'), (2, 1, 3): bat('north')})
build('enriquecedora', 3, {(2, 1, 2): maq('enriquecedora'), (2, 2, 2): cofre(), (2, 1, 3): bat('north')})
build('cargador_inalambrico', 2, {(2, 1, 2): maq('cargador_inalambrico'), (2, 1, 3): bat('north')})
build('autocrafteo', 3, {(2, 1, 2): maq('autocrafteo'), (2, 2, 2): cofre(), (2, 1, 3): bat('north'),
                         (0, 1, 2): cofre('east'), (1, 1, 2): tubo(west='saca', east='conecta')})
build('almacen', 2, {(2, 1, 2): maq('almacen'), (2, 1, 3): bat('north'),
                     (0, 1, 2): cofre('east'), (1, 1, 2): tubo(west='saca', east='conecta')})
build('matadero', 2, {(2, 1, 2): maq('matadero'), (2, 1, 3): cofre('north'), (2, 1, 1): bat('south')})
build('hidrogeno', 2, {(0, 1, 2): ('minecraft:water', {'level': '0'}), (1, 1, 2): maq('electrolizador'),
                       (2, 1, 2): maq('generador_hidrogeno'), (3, 1, 2): ('voltaje:lampara_electrica', {'lit': 'false'}),
                       (1, 1, 3): bat('north')})
build('teletransportador', 2, {(1, 1, 1): maq('teletransportador'), (3, 1, 3): maq('teletransportador'),
                               (1, 1, 2): bat('north'), (3, 1, 2): bat('south')})

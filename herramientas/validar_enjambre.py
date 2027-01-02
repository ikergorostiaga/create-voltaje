"""Revisa que en Voltaje: Enjambre no falte nada: estados, modelos, texturas, sonidos, botín, recetas, logros, traducciones
y las estructuras de Ponder.    python3 herramientas/validar_enjambre.py
"""
import glob
import json
import os
import re

from PIL import Image

MOD = 'voltaje_enjambre'
RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
ASSETS = {MOD: os.path.join(RAIZ, 'enjambre', 'src', 'main', 'resources', 'assets', MOD), 'voltaje': os.path.join(RAIZ, 'src', 'main', 'resources', 'assets', 'voltaje')}
A = ASSETS[MOD]
DATA = os.path.join(RAIZ, 'enjambre', 'src', 'main', 'resources', 'data')
errores = []
err = errores.append


def cargar(p):
    try:
        return json.load(open(p, encoding='utf-8'))
    except (OSError, ValueError) as e:
        err(f'no se puede leer {os.path.relpath(p, RAIZ)}: {e}')
        return {}


java = {p: open(p, encoding='utf-8').read() for p in glob.glob(os.path.join(RAIZ, 'enjambre', 'src', 'main', 'java', '**', '*.java'), recursive=True)}
todo = '\n'.join(java.values())
de = lambda n: next(t for p, t in java.items() if p.endswith(n))
bloques = set(re.findall(r'(?:block|bloque|aparato)\("([a-z0-9_]+)"', de('EnjambreBlocks.java')))
trajes, modulos = [], []
especies, CULTIVOS = set(), set()
objetos = set(re.findall(r'item\("([a-z0-9_]+)"', de('EnjambreItems.java'))) | {'traje_' + t for t in trajes} | {'modulo_' + m for m in modulos}
objetos -= {'traje_', 'modulo_'}
assert len(bloques) == 20, (bloques, trajes, modulos)
registros = set()
sonidos = set(re.findall(r'sonido\("([a-z0-9_]+)"\)', de('EnjambreRegistro.java')))
entidades = set(re.findall(r'ENTIDADES\.register\("([a-z0-9_]+)"', de('EnjambreRegistro.java'))) | especies
lang = {f: cargar(os.path.join(A, 'lang', f)) for f in ('es_es.json', 'en_us.json')}
vistos = set()


def textura(ref, donde):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns not in ASSETS:
        return
    f = os.path.join(ASSETS[ns], 'textures', p + '.png')
    if not os.path.exists(f):
        err(f'falta textura {ref} (en {donde})')
        return
    im = Image.open(f)
    if im.height % im.width:
        err(f'textura {ref}: el alto no es múltiplo del ancho')
    elif im.height > im.width and not os.path.exists(f + '.mcmeta'):
        err(f'textura {ref}: tira animada sin .mcmeta')


def modelo(ref, donde):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns not in ASSETS or ref in vistos:
        return
    vistos.add(ref)
    f = os.path.join(ASSETS[ns], 'models', p + '.json')
    if not os.path.exists(f):
        err(f'falta modelo {ref} (en {donde})')
        return
    d = cargar(f)
    if 'parent' in d:
        modelo(d['parent'], ref)
    tex = d.get('textures', {})
    for v in tex.values():
        if not v.startswith('#'):
            textura(v, ref)
    for e in d.get('elements', []):
        if any(c < -16 or c > 32 for c in e['from'] + e['to']):
            err(f'{ref}: elemento fuera de límites {e["from"]} {e["to"]}')
        if any(a > b for a, b in zip(e['from'], e['to'])):
            err(f'{ref}: elemento del revés {e["from"]} {e["to"]}')
        r = e.get('rotation')
        if r and r['angle'] not in (-45, -22.5, 0, 22.5, 45):
            err(f'{ref}: ángulo no válido {r["angle"]}')
        fuera = any(c < 0 or c > 16 for c in e['from'] + e['to'])
        for cara, fc in e.get('faces', {}).items():
            t = fc['texture']
            if t.startswith('#') and t[1:] not in tex:
                err(f'{ref}: la cara {cara} usa {t} sin definir')
            if fuera and 'uv' not in fc:
                err(f'{ref}: la cara {cara} se sale del bloque y no tiene uv')
            if any(u < 0 or u > 16 for u in fc.get('uv', [])):
                err(f'{ref}: uv fuera de la textura {fc["uv"]}')


ESTADOS = {n: 1 for n in bloques} | {"muro_vivo": 4, "membrana_viva": 4}
ESTADOS['corazon_colmena'] = 3
# el nido suelta lo suyo con lo que lleva dentro, el manto nada
SIN_BOTIN = {'nido', 'manto', 'manto_rival', 'corazon_colmena'}
for n in sorted(bloques):
    v = cargar(os.path.join(A, 'blockstates', n + '.json')).get('variants', {})
    if len(v) != ESTADOS.get(n, 1):
        err(f'{n}: {len(v)} variantes, tendrían que ser {ESTADOS.get(n, 1)}')
    for m in v.values():
        for q in m if isinstance(m, list) else [m]:
            modelo(q['model'], n)
    if n not in SIN_BOTIN and not os.path.exists(os.path.join(DATA, MOD, 'loot_table', 'blocks', n + '.json')):
        err(f'falta botín de {n}')
for n in sorted((bloques | objetos) - CULTIVOS):
    modelo(f'{MOD}:item/{n}', 'objeto')
for clave in ([f'block.{MOD}.{n}' for n in bloques] + [f'item.{MOD}.{n}' for n in objetos] + [f'entity.{MOD}.{n}' for n in entidades]
              + [f'subtitles.{MOD}.{n}' for n in sonidos] + [f'itemGroup.{MOD}']):
    for f, d in lang.items():
        if clave not in d:
            err(f'falta {clave} en {f}')

# lo que nombra el código
for n in re.findall(r'parte\("([a-z0-9_]+)"\)', de('EnjambrePartials.java')):
    modelo(f'{MOD}:block/{n}', 'EnjambrePartials')
for p in set(re.findall(r'"(textures/[a-z0-9_/]+\.png)"', todo)):
    if not os.path.exists(os.path.join(A, p)):
        err(f'falta {p} (la nombra el código)')

# sonidos
sj = cargar(os.path.join(A, 'sounds.json'))
if set(sj) != sonidos:
    err(f'sounds.json y el código no coinciden: {set(sj) ^ sonidos}')
for n in sj:
    for q in sj[n]['sounds']:
        if not os.path.exists(os.path.join(A, 'sounds', q['name'].split(':')[1] + '.ogg')):
            err(f'falta el sonido {q["name"]}')

# datos: que todo lo que nombran exista
# todos los modelos, también los que solo se nombran desde Java
for f in glob.glob(os.path.join(A, 'models', '**', '*.json'), recursive=True):
    for e in json.load(open(f)).get('elements', []):
        r = e.get('rotation')
        if min(e['from'] + e['to']) < -16 or max(e['from'] + e['to']) > 32 or r and r['angle'] not in (-45, -22.5, 0, 22.5, 45):
            err(f'{f}: el juego no carga este elemento {e["from"]} {e["to"]}')
            break
for k in json.load(open(os.path.join(A, 'lang', 'es_es.json'))):
    p = k.split('.')
    if len(p) == 3 and p[0] == 'item' and p[1] == MOD and not os.path.exists(os.path.join(A, 'models', 'item', p[2] + '.json')):
        err(f'falta el modelo del objeto {p[2]}')

voltaje = {os.path.splitext(os.path.basename(p))[0] for p in glob.glob(os.path.join(ASSETS['voltaje'], 'models', 'item', '*.json'))}
mundo = {os.path.splitext(os.path.basename(p))[0] for p in glob.glob(os.path.join(DATA, MOD, '**', '*.*'), recursive=True) if '/recipe/' not in p and '/advancement/' not in p}
con_receta = set()
for f in glob.glob(os.path.join(DATA, '**', '*.json'), recursive=True):
    rel = os.path.relpath(f, DATA)
    d = cargar(f)
    txt = json.dumps(d)
    if '/advancement/' in f:
        if 'parent' in d and not os.path.exists(os.path.join(os.path.dirname(f), d['parent'].split(':')[1] + '.json')):
            err(f'{rel}: no existe el logro {d["parent"]}')
        txt = json.dumps({k: v for k, v in d.items() if k != 'parent'})
        for t in ('title', 'description'):
            if d['display'][t]['translate'] not in lang['es_es.json']:
                err(f'{rel}: falta la traducción de {t}')
    if '/recipe/' in f:
        for r in [d['result']] if 'result' in d else d['results']:
            con_receta.add(r['id'].split(':')[1])
        if 'pattern' in d and ({c for fila in d['pattern'] for c in fila if c != ' '} != set(d['key']) or len({len(x) for x in d['pattern']}) != 1):
            err(f'{rel}: el patrón no cuadra con la clave')
    if '/campana/' in f.replace(os.sep, '/'):
        continue  # las misiones nombran logros y otras misiones: las revisa /voltaje_campana revisar
    for n in re.findall(rf'"#?{MOD}:([a-z0-9_/]+)"', txt):
        if n.split('/')[-1] not in bloques | objetos | entidades | mundo | registros | {'textures', 'color'} | especies and not n.startswith('textures'):
            err(f'{rel} nombra {MOD}:{n}, que no existe')
    for n in re.findall(r'"voltaje:([a-z0-9_]+)"', txt):
        if n not in voltaje:
            err(f'{rel} nombra voltaje:{n}, que no existe')
NATURALES = {'extractor', 'manantial', 'fabrica', 'estomago', 'hormiguero', 'tentaculo', 'escupidor', 'muro_vivo', 'puerta_viva', 'capsula_estrellada', 'corazon_colmena', 'costra', 'vena', 'manto', 'nucleo_reina', 'membrana_viva', 'trono', 'brote_rival', 'manto_rival'}      # caen del cielo, crecen solos o son de la otra colmena
for n in sorted((bloques | objetos) - con_receta - NATURALES):
    err(f'{n} no tiene receta')
for n in re.findall(r'Logros\.dar\(\w+, "([a-z0-9_]+)"', todo):
    if n.endswith('_'):
        continue
    if 'hecho' not in cargar(os.path.join(DATA, MOD, 'advancement', n + '.json')).get('criteria', {}):
        err(f'el logro {n} lo da el código pero no tiene el criterio "hecho"')

for n in re.findall(r'EFECTOS\.register\("([a-z0-9_]+)"|efecto\("([a-z0-9_]+)"', todo):
    n = n[0] or n[1]
    if not os.path.exists(os.path.join(A, 'textures', 'mob_effect', n + '.png')):
        err(f'falta el icono del efecto {n}')
    if f'effect.{MOD}.{n}' not in lang['es_es.json']:
        err(f'falta el nombre del efecto {n}')
for n in []:
    if not os.path.exists(os.path.join(DATA, MOD, 'advancement', n + '.json')):
        err(f'falta el logro {n}')
for t in trajes:
    if not os.path.exists(os.path.join(A, 'textures', 'entity', f'traje_{t}.png')):
        err(f'falta la piel del traje {t}')
for n in set(re.findall(r'luz\("([a-z_]+)"\)', de('LuzEnjambre.java'))) | {'brillo', 'llama', 'onda'}:
    if not os.path.exists(os.path.join(A, 'textures', 'luz', n + '.png')):
        err(f'falta la luz {n}')
for n in re.findall(r'KeyMapping\("([a-z0-9_.]+)"', todo) + ['key.categories.' + MOD]:
    if n not in lang['es_es.json']:
        err(f'falta la tecla {n}')
# los textos que el código pide por su clave
for k in set(re.findall(r'translatable\("([a-z0-9_.]+)"', todo)):
    if k.startswith((f'block.{MOD}', f'item.{MOD}', f'effect.{MOD}', MOD)) and k not in lang['es_es.json']:
        err(f'falta la traducción {k}')

# Ponder
for sid in set(re.findall(r'addStoryBoard\("([a-z0-9_]+)"', todo)):
    if not os.path.exists(os.path.join(A, 'ponder', sid + '.nbt')):
        err(f'falta la estructura ponder/{sid}.nbt')
for sid in re.findall(r'scene\.title\("([a-z0-9_]+)"', todo):
    if f'{MOD}.ponder.{sid}.header' not in lang['en_us.json']:
        err(f'falta la traducción de la escena {sid}')

# los objetos que piden y dan las misiones, de este mod y de los otros de la casa
CARPETAS = {'voltaje': '.', 'voltaje_enjambre': 'enjambre', 'voltaje_defensa': 'defensa', 'voltaje_espacio': 'espacio', 'voltaje_cromo': 'cromo'}
raiz = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
mision = json.load(open(os.path.join(raiz, 'enjambre/src/main/resources/data/voltaje_enjambre/campana/enjambre.json'), encoding='utf-8'))
cosas = {x['id'] for q in mision['misiones'] for x in q['tareas'] + q['premios'] if x.get('tipo') != 'logro' and ':' in x.get('id', '')} | {q['icono'] for q in mision['misiones']}
for m, n in sorted(c.split(':') for c in cosas):
    if m in CARPETAS:
        base = os.path.join(raiz, CARPETAS[m], 'src/main/resources/assets', m)
        if not any(os.path.exists(os.path.join(base, d, n + '.json')) for d in ('models/item', 'blockstates')):
            err(f'las misiones nombran {m}:{n}, que no existe')

# los dibujos de las habilidades y los modos
ids = lambda f: re.findall(r'^ +[A-Z]+\("([a-z]+)"|, [A-Z]+\("([a-z]+)"', de(f), re.M)
for n in [a or b for a, b in ids('ser/Habilidad.java')] + ['modo_' + (a or b) for a, b in ids('ser/Devorar.java')]:
    if not os.path.exists(os.path.join(A, 'textures', 'gui', 'icono', n + '.png')):
        err(f'falta el dibujo de {n}')
for k in set(re.findall(r'translatable\("((?:elegir|rueda|evolucion|jei|tooltip)[a-z0-9_.]+[a-z0-9])"', todo)):
    if k not in lang['es_es.json']:
        err(f'falta la traducción {k}')

for e in errores:
    print('ERROR', e)
print(f'{len(errores)} errores; {len(bloques)} bloques, {len(objetos)} objetos, {len(sonidos)} sonidos, {len(vistos)} modelos')

"""Revisa que no falte nada: estados de bloque, modelos, texturas, botín, traducciones y recetas.
    python3 herramientas/validar_assets.py
"""
import json, os, re, glob
from PIL import Image

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
RES = os.path.join(RAIZ, 'src', 'main', 'resources')
A = os.path.join(RES, 'assets', 'voltaje')
JAVA = os.path.join(RAIZ, 'src', 'main', 'java', 'com', 'voltaje')
errores = []


def err(m):
    errores.append(m)


def cargar(p):
    try:
        return json.load(open(p, encoding='utf-8'))
    except Exception as e:
        err(f'JSON roto: {p}: {e}')
        return None


# ids registrados en Java
fuente = open(os.path.join(JAVA, 'VoltajeBlocks.java')).read()
bloques = set(re.findall(r'\.block\("([a-z0-9_]+)"', fuente)) | set(re.findall(r'(?:maquina|tubo|interruptor|conBE|simple|cristal|puerto|orientada)\(\s*"([a-z0-9_]+)"', fuente))
# bloques sin objeto (como las partes del panel gigante)
sin_objeto = {m.group(1) for m in re.finditer(r'\.block\("([a-z0-9_]+)"(.*?)\.register\(\)', fuente, re.S) if 'item' not in m.group(2).lower()}
# tubos de neón: uno por color, registrados en un bucle
if '"neon_"' in fuente:
    bloques.discard('neon_')
    bloques |= {'neon_' + c for c in re.findall(r'case [A-Z_]+ -> "([a-z_]+)"', fuente)}
fuente_i = open(os.path.join(JAVA, 'VoltajeItems.java')).read()
objetos = set(re.findall(r'\.item\("([a-z0-9_]+)"', fuente_i))
todos = bloques | objetos
# entidades (patinete, robot, dron...)
entidades = set()
for raiz, _, archivos in os.walk(JAVA):
    for a in archivos:
        if a.endswith('.java'):
            entidades |= set(re.findall(r'register\(\s*"([a-z0-9_]+)",\s*\(\)\s*->\s*EntityType', open(os.path.join(raiz, a)).read()))

lang = {f: cargar(os.path.join(A, 'lang', f)) for f in ('es_es.json', 'en_us.json')}

vistos_modelos = set()


def textura(ref, de):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns != 'voltaje':
        return
    f = os.path.join(A, 'textures', p + '.png')
    if not os.path.exists(f):
        err(f'falta textura {ref} (en {de})')
        return
    im = Image.open(f)
    if im.height % im.width and not p.startswith('gui') and not p.startswith('models'):
        err(f'textura {ref} con alto que no es múltiplo del ancho')
    if im.height > im.width and not os.path.exists(f + '.mcmeta') and p.startswith(('block', 'item')):
        err(f'textura {ref} es una tira animada pero no tiene .mcmeta')


def modelo(ref, de):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns != 'voltaje' or ref in vistos_modelos:
        return
    vistos_modelos.add(ref)
    f = os.path.join(A, 'models', p + '.json')
    if not os.path.exists(f):
        err(f'falta modelo {ref} (en {de})')
        return
    d = cargar(f)
    if d is None:
        return
    if 'parent' in d:
        modelo(d['parent'], ref)
    tex = d.get('textures', {})
    for k, v in tex.items():
        if not v.startswith('#'):
            textura(v, ref)
    for e in d.get('elements', []):
        for c in e['from'] + e['to']:
            if c < -16 or c > 32:
                err(f'{ref}: elemento fuera de límites {e["from"]} {e["to"]}')
        r = e.get('rotation')
        if r and r['angle'] not in (-45, -22.5, 0, 22.5, 45):
            err(f'{ref}: ángulo no válido {r["angle"]}')
        for cara, fc in e.get('faces', {}).items():
            t = fc['texture']
            if t.startswith('#') and t[1:] not in tex and 'parent' not in d:
                err(f'{ref}: cara {cara} usa {t} sin definir')


# todos los modelos, también los que solo se nombran desde Java
for f in glob.glob(os.path.join(A, 'models', '**', '*.json'), recursive=True):
    for e in (cargar(f) or {}).get('elements', []):
        r = e.get('rotation')
        if min(e['from'] + e['to']) < -16 or max(e['from'] + e['to']) > 32 or r and r['angle'] not in (-45, -22.5, 0, 22.5, 45):
            err(f'{f}: el juego no carga este elemento {e["from"]} {e["to"]}')
            break

for n in sorted(bloques):
    bs = os.path.join(A, 'blockstates', n + '.json')
    if not os.path.exists(bs):
        err(f'falta blockstate de {n}')
    else:
        d = cargar(bs)
        if d:
            if 'variants' in d:
                for v in d['variants'].values():
                    for m in (v if isinstance(v, list) else [v]):
                        modelo(m['model'], bs)
            for part in d.get('multipart', []):
                ap = part['apply']
                for m in (ap if isinstance(ap, list) else [ap]):
                    modelo(m['model'], bs)
    if n != 'pieza_gigante' and not os.path.exists(os.path.join(RES, 'data', 'voltaje', 'loot_table', 'blocks', n + '.json')):
        err(f'falta botín de {n}')
    for f, d in lang.items():
        if d is not None and f'block.voltaje.{n}' not in d:
            err(f'falta traducción block.voltaje.{n} en {f}')

for n in sorted(todos):
    im = os.path.join(A, 'models', 'item', n + '.json')
    if not os.path.exists(im):
        if n not in ('circuito_incompleto',) and n not in sin_objeto:
            err(f'falta modelo de objeto {n}')
    else:
        modelo('voltaje:item/' + n, 'item')
for n in sorted(objetos):
    for f, d in lang.items():
        if d is not None and f'item.voltaje.{n}' not in d:
            err(f'falta traducción item.voltaje.{n} en {f}')

# recetas y etiquetas que nombran cosas del mod
for f in glob.glob(os.path.join(RES, 'data', '**', '*.json'), recursive=True):
    txt = open(f, encoding='utf-8').read()
    if '/campana/' in f.replace(os.sep, '/'):
        continue  # las misiones nombran logros y otras misiones: las revisa /voltaje_campana revisar
    if os.sep + 'advancement' + os.sep in f:
        logros = {os.path.splitext(x)[0] for x in os.listdir(os.path.dirname(f))}
        txt = re.sub(r'"parent"\s*:\s*"voltaje:([a-z0-9_]+)"', lambda m: '' if m.group(1) in logros else m.group(0), txt)
    # etiquetas propias del mod ("tag": "voltaje:x")
    def _etq(m):
        return '' if glob.glob(os.path.join(RES, 'data', 'voltaje', 'tags', '*', m.group(1) + '.json')) else m.group(0)
    txt = re.sub(r'"tag"\s*:\s*"voltaje:([a-z0-9_]+)"', _etq, txt)
    for ident in re.findall(r'"voltaje:([a-z0-9_/]+)"', txt):
        if '/' in ident:
            continue
        if ident not in todos and ident not in entidades and ident != 'central_nuclear' and 'worldgen' not in f and 'biome_modifier' not in f and not ident.startswith('mineral_litio'):
            err(f'{os.path.relpath(f, RES)} nombra voltaje:{ident}, que no existe')

# escenas Ponder: estructura y traducciones
ponder = open(os.path.join(JAVA, 'ponder', 'VoltajePonderPlugin.java')).read()
for sid in set(re.findall(r'addStoryBoard\("([a-z0-9_]+)"', ponder)):
    if not os.path.exists(os.path.join(A, 'ponder', sid + '.nbt')):
        err(f'falta estructura ponder {sid}.nbt')
escenas = open(os.path.join(JAVA, 'ponder', 'VoltajePonderScenes.java')).read()
for sid in re.findall(r'scene\.title\("([a-z0-9_]+)"', escenas):
    for f, d in lang.items():
        if d is not None and f'voltaje.ponder.{sid}.header' not in d:
            err(f'falta voltaje.ponder.{sid}.header en {f}')

for e in errores:
    print('ERROR', e)
print(f'{len(errores)} errores; {len(bloques)} bloques, {len(objetos)} objetos, {len(vistos_modelos)} modelos revisados')

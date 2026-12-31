"""Revisa que en Voltaje: Espacio no falte nada: estados, modelos, texturas, sonidos, botín, recetas, logros, traducciones,
los mundos y las estructuras de Ponder.    python3 herramientas/validar_espacio.py
"""
import glob
import json
import os
import re

from PIL import Image

MOD = 'voltaje_espacio'
RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
ASSETS = {MOD: os.path.join(RAIZ, 'espacio', 'src', 'main', 'resources', 'assets', MOD), 'voltaje': os.path.join(RAIZ, 'src', 'main', 'resources', 'assets', 'voltaje')}
A = ASSETS[MOD]
DATA = os.path.join(RAIZ, 'espacio', 'src', 'main', 'resources', 'data')
errores = []
err = errores.append


def cargar(p):
    try:
        return json.load(open(p, encoding='utf-8'))
    except (OSError, ValueError) as e:
        err(f'no se puede leer {os.path.relpath(p, RAIZ)}: {e}')
        return {}


java = {p: open(p, encoding='utf-8').read() for p in glob.glob(os.path.join(RAIZ, 'espacio', 'src', 'main', 'java', '**', '*.java'), recursive=True)}
todo = '\n'.join(java.values())
de = lambda n: next(t for p, t in java.items() if p.endswith(n))
bloques = set(re.findall(r'(?:\.block|= polvo|= piedra|= metal|= aparato)\(\s*"([a-z0-9_]+)"', de('EspacioBlocks.java')))
objetos = set(re.findall(r'(?:\.(?:<\w+>)?item|= traje)\("([a-z0-9_]+)"', de('EspacioItems.java')))
sonidos = set(re.findall(r'sonido\("([a-z0-9_]+)"\)', de('EspacioRegistro.java')))
entidades = set(re.findall(r'ENTIDADES\.register\("([a-z0-9_]+)"', de('EspacioRegistro.java')))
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


ESTADOS = {'alga_aerea': 2, 'drusa_bismuto': 12, 'escaleras_ladrillos_venusianos': 40, 'losa_ladrillos_venusianos': 3, 'puerto_acoplamiento': 4, 'escaleras_ladrillos_lunares': 40, 'losa_ladrillos_lunares': 3, 'cristal_helio': 6, 'bandera': 4, 'generador_oxigeno': 2, 'generador_gravedad': 2, 'generador_helio': 2, 'huerto_espacial': 2,
           'escaleras_ladrillos_marcianos': 40, 'losa_ladrillos_marcianos': 3, 'torre_carga': 16, 'baliza_sonar': 6, 'escaleras_ladrillos_europeos': 40,
           'losa_ladrillos_europeos': 3, 'generador_hidrotermal': 2}
for n in sorted(bloques):
    v = cargar(os.path.join(A, 'blockstates', n + '.json')).get('variants', {})
    if len(v) != ESTADOS.get(n, 1):
        err(f'{n}: {len(v)} variantes, tendrían que ser {ESTADOS.get(n, 1)}')
    for m in v.values():
        for q in m if isinstance(m, list) else [m]:
            modelo(q['model'], n)
    if not os.path.exists(os.path.join(DATA, MOD, 'loot_table', 'blocks', n + '.json')):
        err(f'falta botín de {n}')
for n in sorted(bloques | objetos):
    modelo(f'{MOD}:item/{n}', 'objeto')
biomas = {os.path.splitext(os.path.basename(p))[0] for p in glob.glob(os.path.join(DATA, MOD, 'worldgen', 'biome', '*.json'))}
for clave in ([f'block.{MOD}.{n}' for n in bloques] + [f'item.{MOD}.{n}' for n in objetos] + [f'entity.{MOD}.{n}' for n in entidades] + [f'biome.{MOD}.{n}' for n in biomas]
              + [f'subtitles.{MOD}.{n}' for n in sonidos] + [f'itemGroup.{MOD}']):
    for f, d in lang.items():
        if clave not in d:
            err(f'falta {clave} en {f}')

# lo que nombra el código
for n in re.findall(r'parte\("([a-z0-9_]+)"', de('EspacioPartials.java')):
    modelo(f'{MOD}:block/{n}', 'EspacioPartials')
for p in set(re.findall(r'"(textures/[a-z0-9_/]+\.png)"', todo)) | {f'textures/luz/{n}.png' for n in re.findall(r'(?:Luz\.textura|= de|, de|cuadro)\((?:m, )?"([a-z]+)"', todo)}:
    if not os.path.exists(os.path.join(A, p)):
        err(f'falta {p} (la nombra el código)')
for n in ('espacial_layer_1', 'espacial_layer_2', 'espacial_blindado_layer_1', 'espacial_blindado_layer_2', 'espacial_termico_layer_1', 'espacial_termico_layer_2'):
    if not os.path.exists(os.path.join(A, 'textures', 'models', 'armor', n + '.png')):
        err(f'falta la textura del traje {n}')
for p in glob.glob(os.path.join(A, 'particles', '*.json')):
    for t in cargar(p)['textures']:
        textura(t.replace(':', ':particle/'), os.path.basename(p))

# sonidos
sj = cargar(os.path.join(A, 'sounds.json'))
if set(sj) != sonidos:
    err(f'sounds.json y el código no coinciden: {set(sj) ^ sonidos}')
for n in sj:
    if not os.path.exists(os.path.join(A, 'sounds', n + '.ogg')):
        err(f'falta el sonido {n}.ogg')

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
        if n.split('/')[-1] not in bloques | objetos | entidades | mundo | {'oxigeno', 'gasolina', 'propulsores', 'blindado', 'textures', 'suelo_europa', 'suelo_venus', 'termico', 'pista', 'suelo_asteroides', 'suelo'} and not n.startswith('textures'):
            err(f'{rel} nombra {MOD}:{n}, que no existe')
    for n in re.findall(r'"voltaje:([a-z0-9_]+)"', txt):
        if n not in voltaje:
            err(f'{rel} nombra voltaje:{n}, que no existe')
NATURALES = {'alga_aerea', 'azufre', 'caparazon_escoria', 'corazon_magma', 'drusa_bismuto', 'escarcha_metalica', 'mena_bismuto', 'plancton_nubes', 'polvo_venusiano', 'roca_cuarteada', 'vejiga', 'hierro_meteorico', 'hielo_cometa', 'mena_platino', 'mena_iridio', 'mena_diamante_asteroide', 'mena_oro_asteroide', 'platino_bruto', 'iridio_bruto', 'corazon_leviatan', 'escama_abisal', 'escarcha_europea', 'esencia_luminosa', 'fumarola', 'geiser', 'mena_cristal_abisal', 'nodulo_metalico', 'roca_fumarola', 'sedimento_abisal',
              'tridente_leviatan', 'resina_alienigena', 'bioluz', 'huevo_alienigena', 'capullo_real', 'corazon_reina', 'gelatina_lunar', 'quitina', 'regolito', 'regolito_oscuro', 'hielo_lunar', 'mena_titanio', 'mena_hierro_lunar', 'mena_litio_lunar', 'roca_helio', 'cristal_helio', 'roca_meteorito', 'helio3', 'arena_marciana', 'arena_marciana_oscura',
             'roca_marciana_clara', 'hielo_seco', 'mena_hematites', 'mena_wolframio', 'mena_olivino', 'wolframio_bruto', 'olivino'}
for n in sorted((bloques | objetos) - con_receta - NATURALES):
    err(f'{n} no tiene receta')
for n in re.findall(r'Logro\.dar\(\w+, "([a-z0-9_]+)"', todo):
    if 'hecho' not in cargar(os.path.join(DATA, MOD, 'advancement', n + '.json')).get('criteria', {}):
        err(f'el logro {n} lo da el código pero no tiene el criterio "hecho"')

# Ponder
for sid in set(re.findall(r'addStoryBoard\("([a-z0-9_]+)"', todo)):
    if not os.path.exists(os.path.join(A, 'ponder', sid + '.nbt')):
        err(f'falta la estructura ponder/{sid}.nbt')
for sid in re.findall(r'scene\.title\("([a-z0-9_]+)"', todo):
    if f'{MOD}.ponder.{sid}.header' not in lang['en_us.json']:
        err(f'falta la traducción de la escena {sid}')

for e in errores:
    print('ERROR', e)
print(f'{len(errores)} errores; {len(bloques)} bloques, {len(objetos)} objetos, {len(sonidos)} sonidos, {len(vistos)} modelos')

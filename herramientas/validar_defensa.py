"""Revisa que en Voltaje: Defensa no falte nada: estados, modelos, texturas, pantallas, sonidos, botín, recetas, logros,
traducciones y estructuras de Ponder.    python3 herramientas/validar_defensa.py
"""
import glob
import json
import os
import re

from PIL import Image

MOD = 'voltaje_defensa'
RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
ASSETS = {MOD: os.path.join(RAIZ, 'defensa', 'src', 'main', 'resources', 'assets', MOD),
          'voltaje': os.path.join(RAIZ, 'src', 'main', 'resources', 'assets', 'voltaje')}
A = ASSETS[MOD]
DATA = os.path.join(RAIZ, 'defensa', 'src', 'main', 'resources', 'data')
errores = []
err = errores.append


def cargar(p):
    try:
        return json.load(open(p, encoding='utf-8'))
    except (OSError, ValueError) as e:
        err(f'no se puede leer {os.path.relpath(p, RAIZ)}: {e}')
        return {}


java = {p: open(p, encoding='utf-8').read() for p in glob.glob(os.path.join(RAIZ, 'defensa', 'src', 'main', 'java', '**', '*.java'), recursive=True)}
todo = '\n'.join(java.values())
fuente = next(t for p, t in java.items() if p.endswith('DefensaBlocks.java'))
bloques = set(re.findall(r'(?:\.block|torreta|aparato|mina)\(\s*"([a-z0-9_]+)"', fuente))
fuente = next(t for p, t in java.items() if p.endswith('DefensaItems.java'))
objetos = set(re.findall(r'(?:\.item|= texto|= granada|= misil|= arma)\("([a-z0-9_]+)"', fuente))
registro = next(t for p, t in java.items() if p.endswith('DefensaRegistro.java'))
sonidos = set(re.findall(r'sonido\("([a-z0-9_]+)"\)', registro))
entidades = set(re.findall(r'ENTIDADES\.register\("([a-z0-9_]+)"', registro))
lang = {f: cargar(os.path.join(A, 'lang', f)) for f in ('es_es.json', 'en_us.json')}
vistos = set()


def textura(ref, de):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns not in ASSETS:
        return
    f = os.path.join(ASSETS[ns], 'textures', p + '.png')
    if not os.path.exists(f):
        err(f'falta textura {ref} (en {de})')
        return
    im = Image.open(f)
    if p.startswith(('block', 'item')):
        if im.height % im.width:
            err(f'textura {ref}: el alto no es múltiplo del ancho')
        elif im.height > im.width and not os.path.exists(f + '.mcmeta'):
            err(f'textura {ref}: tira animada sin .mcmeta')


def modelo(ref, de):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns not in ASSETS or ref in vistos:
        return
    vistos.add(ref)
    f = os.path.join(ASSETS[ns], 'models', p + '.json')
    if not os.path.exists(f):
        err(f'falta modelo {ref} (en {de})')
        return
    d = cargar(f)
    if 'parent' in d:
        modelo(d['parent'], ref)
    tex = d.get('textures', {})
    for v in tex.values():
        if not v.startswith('#'):
            textura(v, ref)
    if d.get('elements') and 'particle' not in tex and 'parent' not in d:
        err(f'{ref}: sin textura de partículas')
    for e in d.get('elements', []):
        if any(c < -16 or c > 32 for c in e['from'] + e['to']):
            err(f'{ref}: elemento fuera de límites {e["from"]} {e["to"]}')
        fuera = any(c < 0 or c > 16 for c in e['from'] + e['to'])
        r = e.get('rotation')
        if r and r['angle'] not in (-45, -22.5, 0, 22.5, 45):
            err(f'{ref}: ángulo no válido {r["angle"]}')
        for cara, fc in e.get('faces', {}).items():
            t = fc['texture']
            if t.startswith('#') and t[1:] not in tex and 'parent' not in d:
                err(f'{ref}: la cara {cara} usa {t} sin definir')
            if fuera and 'uv' not in fc:
                err(f'{ref}: la cara {cara} se sale del bloque y no tiene uv')
            if any(u < 0 or u > 16 for u in fc.get('uv', [])):
                err(f'{ref}: uv fuera de la textura {fc["uv"]}')


ESTADOS = {'muro_blindado': 4, 'puerta_blindada': 32, 'mina_explosiva': 1, 'mina_humo': 1, 'base_canon': 10, 'campo_energia': 8, 'porton_blindado': 96, 'aspillera': 4,
           'camara_vigilancia': 12, 'monitor_camaras': 8, 'carcasa_silo': 65, 'compuerta_silo': 4, 'silo_misiles': 16, 'cristal_blindado': 1,
           'boton_panico': 12, 'suelo_falso': 4, 'prensa_trampa': 12, 'puente_levadizo': 64, 'hoja_puente': 4, 'casco_bunker': 8, 'puerta_bunker': 32, 'consola_bunker': 4,
           'trampilla_blindada': 16, 'rejilla_blindada': 0,
           # 0.5.0
           'transmisor': 2}
SIN_OBJETO = {'nucleo_enemigo', 'campo_energia', 'hoja_puente', 'casco_bunker', 'puerta_bunker', 'consola_bunker'}
for n in sorted(bloques):
    d = cargar(os.path.join(A, 'blockstates', n + '.json'))
    v = d.get('variants', {})
    if len(v) != ESTADOS.get(n, 2):
        err(f'{n}: {len(v)} variantes, tendrían que ser {ESTADOS.get(n, 2)}')
    for m in list(v.values()) + [p['apply'] for p in d.get('multipart', [])]:
        modelo(m['model'], n)
    if n not in SIN_OBJETO and not os.path.exists(os.path.join(DATA, MOD, 'loot_table', 'blocks', n + '.json')):
        err(f'falta botín de {n}')
for n in sorted((bloques - SIN_OBJETO) | objetos):
    modelo(f'{MOD}:item/{n}', 'objeto')
for clave in ([f'block.{MOD}.{n}' for n in bloques] + [f'item.{MOD}.{n}' for n in objetos] + [f'entity.{MOD}.{n}' for n in entidades]
              + [f'subtitles.{MOD}.{n}' for n in sonidos] + ['death.attack.torreta', 'death.attack.perforante', 'death.attack.disparo', f'itemGroup.{MOD}']):
    for f, d in lang.items():
        if clave not in d:
            err(f'falta {clave} en {f}')

# modelos y texturas que nombra el código
partials = next(t for p, t in java.items() if p.endswith('DefensaPartials.java'))
for n in re.findall(r'"([a-z0-9_]+)"', partials):
    modelo(f'{MOD}:block/{n}' if os.path.exists(os.path.join(A, 'models', 'block', n + '.json')) else f'{MOD}:{n}', 'DefensaPartials')
for p in set(re.findall(r'"(textures/[a-z0-9_/]+\.png)"', todo)):
    if not os.path.exists(os.path.join(A, p)):
        err(f'falta {p} (la nombra el código)')
for n in re.findall(r'\("((?:torreta|fabrica|canon|cuartel)_[a-z_]+)"', next(t for p, t in java.items() if p.endswith('TipoDefensa.java'))):
    if not os.path.exists(os.path.join(A, 'textures', 'gui', n + '.png')):
        err(f'falta la pantalla {n}.png')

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
con_receta = set()
# las estructuras (los .nbt y lo que las coloca en el mundo) también son nombres válidos
estructuras = {os.path.splitext(os.path.basename(p))[0] for p in glob.glob(os.path.join(DATA, MOD, 'structure', '*.nbt'))}
for f in glob.glob(os.path.join(DATA, '**', '*.json'), recursive=True):
    rel = os.path.relpath(f, DATA)
    d = cargar(f)
    txt = json.dumps(d)
    if '/advancement/' in f.replace(os.sep, '/'):
        if 'parent' in d and not os.path.exists(os.path.join(os.path.dirname(f), d['parent'].split(':')[1] + '.json')):
            err(f'{rel}: no existe el logro {d["parent"]}')
        txt = json.dumps({k: v for k, v in d.items() if k != 'parent'})
        for t in ('title', 'description'):
            if d['display'][t]['translate'] not in lang['es_es.json']:
                err(f'{rel}: falta la traducción de {t}')
    if '/recipe/' in f.replace(os.sep, '/'):
        con_receta.add(d['result']['id'].split(':')[1])
        usadas = {c for fila in d['pattern'] for c in fila if c != ' '}
        if usadas != set(d['key']) or len({len(x) for x in d['pattern']}) != 1:
            err(f'{rel}: el patrón no cuadra con la clave')
    if '/campana/' in f.replace(os.sep, '/'):
        continue  # las misiones nombran logros y otras misiones: las revisa /voltaje_campana revisar
    for n in re.findall(rf'"{MOD}:([a-z0-9_]+)"', txt):
        if n not in bloques | objetos | entidades | estructuras | {'torreta', 'perforante', 'disparo'}:
            err(f'{rel} nombra {MOD}:{n}, que no existe')
    for n in re.findall(r'"voltaje:([a-z0-9_]+)"', txt):
        if n not in voltaje:
            err(f'{rel} nombra voltaje:{n}, que no existe')
for n in sorted((bloques | objetos) - con_receta - {'chatarra_asedio', 'baliza_refuerzos', 'placa_nucleo', 'medalla_defensor', 'corazon_titan', 'torreta_enemiga', 'aleacion_alienigena', 'nucleo_plasma', 'cerebro_nodriza', 'cofre_pirata'} - SIN_OBJETO):
    if not n.endswith('_spawn_egg'):
        err(f'{n} no tiene receta')
for n in re.findall(r'DefensaLogros\.dar\(\w+, "([a-z0-9_]+)"', todo):
    if 'hecho' not in cargar(os.path.join(DATA, MOD, 'advancement', n + '.json')).get('criteria', {}):
        err(f'el logro {n} lo da el código pero no tiene el criterio "hecho"')
if not os.path.exists(os.path.join(DATA, MOD, 'damage_type', 'torreta.json')):
    err('falta el tipo de daño torreta')
for n in ('taladrador', 'escudero', 'dirigible', 'coloso_asedio', 'soldado_asalto', 'comandante', 'titan'):
    if not os.path.exists(os.path.join(DATA, MOD, 'loot_table', 'entities', n + '.json')):
        err(f'falta el botín de {n}')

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

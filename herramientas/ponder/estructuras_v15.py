"""Estructuras de las escenas Ponder de la v0.15: python3 estructuras_v15.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat  # noqa: E402

act = lambda n: ('voltaje:' + n, {'activa': 'false'})
lampara = ('voltaje:lampara_electrica', {'lit': 'false'})
suelta = lambda n: ('voltaje:' + n, {'parte': '64'})


def cubo(pared, extra):
    b = {}
    for x in range(1, 4):
        for y in range(1, 4):
            for z in range(1, 4):
                if (x, y, z) != (2, 2, 2):
                    b[(x, y, z)] = pared
    b.update(extra)
    return {k: v for k, v in b.items() if v is not None}


# Reactor de fisión 3x3x3: controlador al norte, cristal arriba, una barra de combustible dentro y una lámpara al este
build('reactor_fision', 4, cubo(suelta('carcasa_fision'), {
    (2, 2, 1): ('voltaje:reactor_fision', {'facing': 'north', 'formado': 'false', 'activa': 'false'}),
    (2, 3, 2): suelta('cristal_fision'), (1, 2, 2): suelta('cristal_fision'),
    (2, 2, 2): ('voltaje:barra_combustible', {'activa': 'false'}),
    (4, 2, 2): lampara}))

# Radiación: mineral de uranio, una barra encendida y un bloque de residuos
build('radiacion', 2, {(1, 1, 1): ('voltaje:mineral_uranio',), (2, 1, 3): ('voltaje:barra_combustible', {'activa': 'true'}),
                       (3, 1, 3): ('voltaje:bloque_residuos',), (3, 1, 1): ('voltaje:mineral_uranio_profundo',)})

# Plataforma de lanzamiento 3x3 y una antena de satélite con una lámpara
pla = {}
for x in range(1, 4):
    for z in range(1, 4):
        pla[(x, 1, z)] = suelta('suelo_plataforma')
pla[(2, 1, 2)] = ('voltaje:plataforma_lanzamiento', {'formado': 'false'})
pla[(4, 1, 0)] = act('antena_satelite')
pla[(4, 1, 1)] = lampara
build('plataforma_lanzamiento', 6, pla)

# Poste de carga con una batería detrás
build('coche', 3, {(0, 1, 1): bat('east'), (1, 1, 1): act('poste_carga')})

# Impresora 3D con un cofre debajo... al lado
build('impresora_3d', 2, {(2, 1, 2): act('impresora_3d'), (3, 1, 2): cofre('west')})

# Superordenador: batería al oeste y cofre al este
build('superordenador', 2, {(1, 1, 2): bat('east'), (2, 1, 2): act('superordenador'), (3, 1, 2): cofre('west')})

# Controlador lógico: mira la batería que tiene detrás (oeste) y da señal a la lámpara de redstone (este)
build('controlador_logico', 2, {(1, 1, 2): bat('north'), (2, 1, 2): ('voltaje:controlador_logico', {'facing': 'east', 'powered': 'false'}),
                                (3, 1, 2): ('minecraft:redstone_lamp', {'lit': 'false'})})

"""Estructuras de las escenas Ponder de la v0.14: python3 estructuras_v14.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, D6c  # noqa: E402

act = lambda n: ('voltaje:' + n, {'activa': 'false'})
lampara = ('voltaje:lampara_electrica', {'lit': 'false'})
agua = ('minecraft:water', {'level': '0'})


def cubo(pared, extra):
    b = {}
    for x in range(1, 4):
        for y in range(1, 4):
            for z in range(1, 4):
                if (x, y, z) != (2, 2, 2):
                    b[(x, y, z)] = pared
    b.update(extra)
    return {k: v for k, v in b.items() if v is not None}


# Batería gigante 3x3x3: controlador al norte, cristal arriba y al oeste, una celda dentro y un puerto de salida al este
build('bateria_gigante', 4, cubo(('voltaje:bateria_gigante_carcasa',), {
    (2, 2, 1): ('voltaje:bateria_gigante', {'facing': 'north', 'formado': 'false', 'carga': '0'}),
    (2, 3, 2): ('voltaje:bateria_gigante_cristal',), (1, 2, 2): ('voltaje:bateria_gigante_cristal',),
    (2, 2, 2): ('voltaje:celda_bateria',), (3, 2, 2): ('voltaje:bateria_gigante_puerto', {'salida': 'true'}),
    (4, 2, 2): lampara}))

# Torre solar: receptor en un poste y seis heliostatos alrededor
helio = {(2, 1, 2): ('minecraft:iron_block',), (2, 2, 2): ('minecraft:iron_block',), (2, 3, 2): act('receptor_solar'),
         (2, 4, 2): lampara}
for p in ((0, 1, 0), (4, 1, 0), (0, 1, 4), (4, 1, 4), (0, 1, 2), (4, 1, 2)):
    helio[p] = act('heliostato')
build('torre_solar', 5, helio)

# Aerogenerador: 8 mástiles, góndola arriba y una lámpara al pie
aero = {(2, y, 2): ('voltaje:mastil_aerogenerador', D6c('up', 'down') if y > 1 else D6c('up', 'east')) for y in range(1, 9)}
aero[(2, 9, 2)] = ('voltaje:gondola_aerogenerador', {'facing': 'north', 'activa': 'false'})
aero[(3, 1, 2)] = lampara
build('aerogenerador', 10, aero)

# Presa de 5x3 con dos compuertas, agua detrás (norte) y una lámpara delante del controlador
presa = {}
for x in range(5):
    for y in range(1, 4):
        presa[(x, y, 2)] = ('voltaje:muro_presa',)
        presa[(x, y, 1)] = agua
        presa[(x, y, 0)] = agua
presa[(1, 1, 2)] = ('voltaje:compuerta_presa',)
presa[(3, 1, 2)] = ('voltaje:compuerta_presa',)
presa[(2, 2, 2)] = ('voltaje:controlador_presa', {'facing': 'south', 'formado': 'false', 'activa': 'false'})
presa[(2, 2, 3)] = lampara
build('presa', 4, presa)

# Fundición 3x3x3 con la mesa de colada al este y un cofre debajo de la mesa
build('fundicion', 4, cubo(('voltaje:carcasa_fundicion',), {
    (2, 2, 2): None,
    (2, 2, 1): ('voltaje:fundicion', {'facing': 'north', 'formado': 'false', 'activa': 'false'}),
    (4, 1, 2): ('voltaje:mesa_colada',), (4, 0, 2): cofre()}))

# Acelerador: anillo de 16 imanes por el borde, el inyector en medio del lado norte y un cofre encima
ani = {}
for x in range(5):
    for z in range(5):
        if x in (0, 4) or z in (0, 4):
            ani[(x, 1, z)] = ('voltaje:iman_acelerador', {'forma': 'suelto', 'activa': 'false'})
ani[(2, 1, 0)] = act('inyector_acelerador')
ani[(2, 2, 0)] = cofre()
build('acelerador', 3, ani)

# Bobina Tesla gigante: base, 3 espiras y toroide, con una batería al lado
tes = {(2, 1, 2): act('bobina_tesla_gigante'), (2, 5, 2): act('toroide_tesla'), (1, 1, 2): bat('east')}
for y in (2, 3, 4):
    tes[(2, y, 2)] = act('espira_tesla')
build('tesla_gigante', 6, tes)

# Cúpula: generador encima de una batería, rodeado de amplificadores
cup = {(2, 1, 2): bat('up'), (2, 2, 2): act('generador_cupula')}
for x in (1, 2, 3):
    for z in (1, 2, 3):
        if (x, z) != (2, 2):
            cup[(x, 2, z)] = ('voltaje:amplificador_cupula',)
build('cupula', 3, cup)

# Petróleo: bomba -> torre (base + 2 secciones) -> generador de gasolina -> lámpara, cofre para el plástico
build('petroleo', 4, {(0, 1, 2): ('voltaje:bomba_petroleo', {'facing': 'east', 'activa': 'false'}),
                      (1, 1, 2): act('torre_destilacion'), (1, 2, 2): ('voltaje:seccion_destilacion', {'tramo': '0'}),
                      (1, 3, 2): ('voltaje:seccion_destilacion', {'tramo': '0'}), (1, 1, 3): cofre(),
                      (2, 1, 2): act('generador_gasolina'), (3, 1, 2): lampara})

# Proyector mirando al sur, con unas pocas carcasas del reactor ya puestas
pro = {(2, 1, 0): ('voltaje:proyector_planos', {'facing': 'south'})}
for x in (1, 2, 3):
    pro[(x, 1, 1)] = ('voltaje:reactor_carcasa',)
build('proyector', 4, pro)

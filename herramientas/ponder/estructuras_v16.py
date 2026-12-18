"""Estructuras de las escenas Ponder de la v0.16: python3 estructuras_v16.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, maq, tubo  # noqa: E402

# Red de almacenamiento: terminal en el centro, un cofre pegado, y por tubos un almacén y otro cofre
build('terminal_red', 2, {
    (2, 1, 2): maq('terminal_red'), (1, 1, 2): cofre('east'), (2, 1, 3): bat('north'),
    (3, 1, 2): tubo(west='conecta', east='conecta', south='conecta'), (4, 1, 2): maq('almacen'),
    (3, 1, 3): tubo(north='conecta', south='conecta'), (3, 1, 4): cofre('north')})

# Reparador: batería al oeste y cofre al este
build('reparador', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('reparador'), (3, 1, 2): cofre('west')})

# Banco de experiencia pegado a un matadero
build('banco_experiencia', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('matadero'), (3, 1, 2): maq('banco_experiencia')})

# Aspiradora con un cofre detrás y una batería
build('aspiradora', 2, {(2, 1, 2): maq('aspiradora'), (2, 1, 3): cofre('north'), (1, 1, 2): bat('east')})

# Generador de bloques con su batería y su cofre
build('generador_bloques', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('generador_bloques'), (3, 1, 2): cofre('west')})

# Inhibidor de explosiones con una batería
build('inhibidor_explosiones', 2, {(1, 1, 2): bat('east'), (2, 1, 2): maq('inhibidor_explosiones')})

# Alquimista: batería y fuente de agua al oeste... batería al norte, agua al oeste y cofre al este
build('alquimista', 2, {(2, 1, 1): bat('south'), (1, 1, 2): ('minecraft:water', {'level': '0'}), (2, 1, 2): maq('alquimista'),
                        (3, 1, 2): cofre('west')})

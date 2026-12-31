"""Los infectados: lo que les brota a las personas (y al jugador), la bestia, el trepador, el hinchado, el mutante, el Paciente Cero, los
tentáculos y el corazón. Como en bichos.py, las medidas están solo aquí y de aquí sale MallasInfeccion.java.
    python3 herramientas/texturas/bichos_infeccion.py            (con "ver X.png" al final, solo los dibuja)
"""
import math
import os
import sys

import numpy as np
from PIL import Image

import bichos
from bichos import azar, dibujar, empaquetar, lados, mezcla, pintar
from bichos_venus import grietas

INF = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'infeccion', 'src', 'main'))
TEX = os.path.join(INF, 'resources', 'assets', 'voltaje_infeccion', 'textures', 'entity')

# ------------------------------------------------------------ las formas
# lo que le sale a una persona: cada parte va pegada a la suya (cabeza, cuerpo y brazo derecho)
BROTE = [
    ('cabeza', None, (0, 0, 0), (0, 0, 0), [('carne', -4.7, -8.7, -2, 5, 6, 7), ('pus', -5.7, -6.5, 0, 2, 3, 3), ('pus', -3, -10, 1, 3, 2, 3), ('hueso', -4, -12, -1, 1, 4, 1), ('hueso', -1, -11, 4, 1, 3, 1)]),
    ('cuerpo', None, (0, 0, 0), (0, 0, 0), [('carne', -7, -1.4, -3, 7, 5, 6), ('pus', -6.4, -3.6, -1.5, 3, 3, 3), ('hueso', -3, -4, 1, 1, 4, 1), ('hueso', -5, -5, 2, 1, 5, 1), ('carne', -3, 4, 1.6, 4, 6, 1), ('pus', 0.6, 2, 1.8, 3, 3, 1)]),
    ('brazo', None, (0, 0, 0), (0, 0, 0), [('carne', -4.3, 2, -3, 6, 6, 6), ('carne', -3.8, 7.6, -2.6, 5, 5, 5), ('pus', -5.2, 3, -1.5, 2, 3, 3), ('hueso', -5, 7, 0.5, 2, 1, 1), ('hueso', -5.4, 9, -1, 2, 1, 1)]),
    ('dedo1', 'brazo', (-3, 12.4, -2), (-0.22, 0, 0.16), [('una', -0.5, 0, -0.5, 1, 6, 1)]),
    ('dedo2', 'brazo', (-1.3, 12.4, -2.2), (-0.25, 0, 0), [('una', -0.5, 0, -0.5, 1, 7, 1)]),
    ('dedo3', 'brazo', (0.5, 12.4, -2), (-0.22, 0, -0.16), [('una', -0.5, 0, -0.5, 1, 6, 1)]),
    ('dedo4', 'brazo', (-1.3, 12.2, 1.8), (0.4, 0, 0), [('una', -0.5, 0, -0.5, 1, 4, 1)]),
]
BESTIA = lados([
    ('cuerpo', None, (0, 12, 2), (0, 0, 0), [('piel', -5, -4, -9, 10, 9, 17), ('carne', -5.4, -2, -5, 1, 6, 9), ('hueso', -5.9, -3, -4, 1, 7, 1), ('hueso', -5.9, -3, -1, 1, 7, 1), ('hueso', -5.9, -3, 2, 1, 6, 1),
                                             ('hueso', -0.5, -7, -7, 1, 3, 2), ('hueso', -0.5, -6.5, -3, 1, 3, 2), ('hueso', -0.5, -6, 1, 1, 2, 2), ('pus', 1.5, -5.6, -1, 4, 3, 4), ('pus', 3, -5, 4, 3, 3, 3), ('pus', 4, 0, -7, 2, 3, 3)]),
    ('cuello', 'cuerpo', (0, -1, -8), (-0.25, 0, 0), [('carne', -3, -3, -6, 6, 6, 7)]),
    ('cabeza', 'cuello', (0, 0, -5), (0.35, 0, 0), [('piel', -3.5, -3.5, -3, 7, 7, 4)]),
    ('petalo_ar', 'cabeza', (0, -3.4, -2.6), (0, 0, 0), [('petalo_ar', -2.5, 0, -9, 5, 2, 9)]),
    ('petalo_ab', 'cabeza', (0, 3.4, -2.6), (0, 0, 0), [('petalo_ab', -2.5, -2, -8, 5, 2, 8)]),
    ('petalo_d', 'cabeza', (-3.4, 0, -2.6), (0, 0, 0), [('petalo_d', 0, -2.5, -8, 2, 5, 8)]),
    ('pata1_d', 'cuerpo', (-3.4, 2, -6), (0, 0, 0), [('piel', -2, -1, -2, 4, 6, 4)]),
    ('pie1_d', 'pata1_d', (0, 5, 0), (0, 0, 0), [('carne', -1.5, 0, -1.5, 3, 5, 3), ('una', -1.5, 4, -2.7, 1, 1, 2), ('una', 0.5, 4, -2.7, 1, 1, 2)]),
    ('pata2_d', 'cuerpo', (-3.4, 2, 5), (0, 0, 0), [('piel', -2, -1, -2, 4, 6, 5)]),
    ('pie2_d', 'pata2_d', (0, 5, 0.5), (0, 0, 0), [('carne', -1.5, 0, -1.5, 3, 5, 3), ('una', -1.5, 4, -2.7, 1, 1, 2), ('una', 0.5, 4, -2.7, 1, 1, 2)]),
    ('cola1', 'cuerpo', (0, -2, 8), (0.5, 0, 0), [('carne', -1.5, -1.5, -1, 3, 3, 7)]),
    ('cola2', 'cola1', (0, 0, 6), (0.35, 0, 0), [('carne', -1, -1, -1, 2, 2, 7), ('una', -0.5, -0.5, 5, 1, 1, 4)]),
], 'petalo_d')
TREPADOR = lados([
    ('cuerpo', None, (0, 20.5, 0), (0, 0, 0), [('carne', -4, -2, -4, 8, 4, 8), ('piel', -3, -3, -3, 6, 1, 6), ('hueso', -0.5, -4, -2, 1, 1, 5), ('pus', -3, -3.6, 1, 2, 2, 2), ('pus', 1.4, -3.4, -1, 2, 2, 2)]),
    ('cabeza', 'cuerpo', (0, 0, -4), (0, 0, 0), [('piel', -2.5, -2, -4, 5, 3, 4), ('ojo', -2, -1.6, -4.3, 1, 1, 1), ('ojo', 1, -1.6, -4.3, 1, 1, 1), ('ojo', -0.5, -2.3, -3.6, 1, 1, 1)]),
    ('colmillo_d', 'cabeza', (-1.4, 1, -3.4), (0.3, 0, 0), [('una', -0.5, 0, -0.5, 1, 3, 1)]),
    *[(f'pata{i}_d', 'cuerpo', (-3.6, 0, z), (0, g, 0.5), [('carne', -6, -1, -1, 6, 2, 2)]) for i, z, g in ((1, -2.6, -0.5), (2, 0, 0), (3, 2.6, 0.5))],
    *[(f'tibia{i}_d', f'pata{i}_d', (-5.6, 0, 0), (0, 0, -0.75), [('una', -0.5, -0.6, -0.5, 1, 7, 1)]) for i in (1, 2, 3)],
    ('cola1', 'cuerpo', (0, -1, 4), (0.4, 0, 0), [('carne', -1, -1, -1, 2, 2, 7)]),
    ('cola2', 'cola1', (0, 0, 6), (0.5, 0, 0), [('carne', -0.5, -0.5, -1, 1, 1, 7)]),
])
HINCHADO = lados([
    ('panza', None, (0, 12, 0), (0, 0, 0), [('panza', -8, -7, -7, 16, 14, 14), ('panza', -6, -9, -6, 12, 2, 12), ('pus', -9, -3, -3, 2, 5, 5), ('pus', 2, -4, -8.4, 5, 5, 2), ('pus', -6, 1, -8, 4, 4, 2), ('pus', 7.4, -1, 0, 2, 5, 5),
                                          ('pus', -5, -5, 6.4, 5, 5, 3), ('pus', 2, 0, 6.4, 4, 4, 2), ('pus', -7, -10.4, -1, 5, 4, 5), ('pus', 3, -11, 0, 4, 4, 4)]),
    ('cabeza', None, (0, 4, -4), (0, 0, 0), [('piel', -3.5, -6, -4, 7, 6, 7), ('pus', 1.6, -7, 0, 3, 3, 3), ('ojo', -2.6, -4, -4.3, 2, 1, 1), ('ojo', 0.8, -4, -4.3, 1, 1, 1)]),
    ('boca', 'cabeza', (0, -1, -2), (0.35, 0, 0), [('labio', -3, 0, -2.4, 6, 3, 4)]),
    ('brazo_d', None, (-8, 7, -1), (0.1, 0, 0.35), [('piel', -4, -2, -2, 4, 9, 4)]),
    ('mano_d', 'brazo_d', (-2, 7, 0), (-0.4, 0, -0.2), [('carne', -1.5, 0, -1.5, 3, 7, 3), ('una', -1.5, 6, -1.6, 1, 3, 1), ('una', 0.5, 6, -1.6, 1, 3, 1)]),
    ('pierna_d', None, (-4, 18, 0), (0, 0, 0), [('piel', -3, -1, -3, 6, 7, 6), ('una', -2.5, 5, -4, 2, 1, 1), ('una', 0.5, 5, -4, 2, 1, 1)]),
])
MUTANTE = lados([
    ('cintura', None, (0, 8, 2), (0.30, 0, 0), [('piel', -7, -10, -5, 14, 12, 9), ('carne', -5, -9, -5.6, 10, 10, 1)]),
    ('pecho', 'cintura', (0, -9, 0), (0.22, 0, 0), [('carne', -11, -13, -7, 22, 15, 13), ('costilla', -8, -9, -7.7, 16, 10, 1), ('hueso', -1, -15, 3, 2, 5, 3), ('hueso', -1, -10, 5, 2, 4, 4), ('hueso', -1, -4, 5, 2, 4, 3),
                                                    ('pus', 3, -15, -2, 6, 4, 6), ('pus', -8, -11, 5, 5, 6, 3), ('pus', 5, -7, 5, 4, 5, 2)]),
    ('cabeza', 'pecho', (0, -10, -7), (-0.45, 0, 0), [('piel', -3.5, -5, -6, 7, 6, 7), ('carne', -4, -6, -2, 5, 5, 5), ('ojo', -2.6, -3, -6.3, 2, 1, 1), ('ojo', 1, -3, -6.3, 1, 1, 1)]),
    ('mandibula', 'cabeza', (0, 1, -1), (0.25, 0, 0), [('labio', -3, -0.4, -5.4, 6, 3, 6)]),
    ('brazo_g', 'pecho', (-12, -8, 0), (-0.45, 0, 0.12), [('carne', -8, -5, -5, 10, 14, 10), ('pus', -9, -3, -3, 2, 5, 6), ('hueso', -6, -8, -1, 2, 4, 2), ('hueso', -3, -7, 1, 2, 3, 2)]),
    ('antebrazo_g', 'brazo_g', (-3, 8, 0), (-0.30, 0, -0.08), [('carne', -6, -1, -6, 12, 14, 12), ('placa', -7, 1, -5, 2, 10, 10), ('hueso', -9, 2, -1, 3, 2, 2), ('hueso', -9, 7, 1, 3, 2, 2)]),
    ('puno', 'antebrazo_g', (0, 12, 0), (0, 0, 0), [('placa', -7, 0, -7, 14, 8, 13), ('una', -6, 7, -8, 2, 4, 3), ('una', -2, 7, -8.4, 2, 5, 3), ('una', 2, 7, -8, 2, 4, 3), ('una', 5, 3, 3, 3, 5, 2)]),
    ('brazo_f', 'pecho', (11, -9, 0), (-0.55, 0, -0.18), [('piel', -2, -2, -3, 6, 13, 6)]),
    ('antebrazo_f', 'brazo_f', (1, 10, 0), (-0.75, 0, 0.1), [('carne', -2.5, -1, -2.5, 5, 13, 5), ('una', -1, 11, -2, 1, 13, 3), ('una', 1, 11, -1, 1, 9, 2), ('hueso', 1.5, 2, 1.6, 1, 6, 3)]),
    ('pierna_d', None, (-5, 8, 2), (-0.35, 0, 0.05), [('carne', -4, -2, -4, 8, 10, 8)]),
    ('pie_d', 'pierna_d', (0, 7, 0), (0.35, 0, -0.05), [('piel', -3, 0, -2.5, 6, 9, 6), ('una', -3, 7, -5, 2, 2, 3), ('una', -0.8, 7, -5.6, 2, 2, 4), ('una', 1.4, 7, -5, 2, 2, 3)]),
    ('lomo1', 'pecho', (-4, -11, 6), (0.9, 0, -0.5), [('carne', -1.5, -1.5, 0, 3, 3, 9)]), ('lomo1b', 'lomo1', (0, 0, 8), (0.5, 0, 0), [('carne', -1, -1, 0, 2, 2, 9), ('una', -0.5, -0.5, 8, 1, 1, 4)]),
    ('lomo2', 'pecho', (5, -9, 6), (0.6, 0, 0.6), [('carne', -1.5, -1.5, 0, 3, 3, 8)]), ('lomo2b', 'lomo2', (0, 0, 7), (0.6, 0, 0), [('carne', -1, -1, 0, 2, 2, 8), ('una', -0.5, -0.5, 7, 1, 1, 4)]),
])
_R = [(i * math.pi / 4) for i in range(8)]
CERO = lados([
    ('falda', None, (0, 24, 0), (0, 0, 0), [('masa', -11, -7, -11, 22, 7, 22), ('masa', -8, -12, -8, 16, 6, 16), ('pus', 5, -9, -9, 5, 4, 5), ('pus', -10, -9, 3, 5, 4, 5), ('pus', -9, -10, -8, 4, 4, 4)]),
    *[(f'raiz{i}', None, (round(math.sin(a) * 9, 2), 21, round(math.cos(a) * 9, 2)), (0.12, round(a, 3), 0), [('carne', -2, -2, -1, 4, 4, 11), ('carne', -1, -0.5, 9, 2, 3, 6)]) for i, a in enumerate(_R)],
    ('tronco', None, (0, 13, 0), (0, 0, 0), [('carne', -6, -13, -4, 12, 14, 9), ('hueso', -1, -12, 4, 2, 12, 2)]),
    ('pecho', 'tronco', (0, -12, 0), (0, 0, 0), [('dentro', -8, -13, 1, 16, 14, 4), ('carne', -13, -17, -4, 26, 5, 9), ('carne', -8, 0, -5, 16, 3, 9), ('hueso', -1, -16, 5, 2, 15, 3), ('hueso', -12, -21, -1, 2, 5, 2), ('hueso', -9, -20, 1, 2, 4, 2),
                                                ('hueso', 10, -21, -1, 2, 5, 2), ('hueso', 7, -20, 1, 2, 4, 2), ('pus', -13.6, -16, -3, 3, 4, 5), ('pus', 9, -18, -3, 4, 3, 4)]),
    ('costillar_d', 'pecho', (-8.6, -6, 2), (0, 0, 0), [('costilla', 0, -7, -8, 1, 13, 9), ('costilla', 0, -7, -8, 9, 13, 1)]),
    ('corazon', 'pecho', (0, -6, -2), (0, 0, 0), [('corazon', -4, -4, -3, 8, 8, 6), ('arteria', -3, -7, -1, 2, 4, 2), ('arteria', 1, -7, -1, 2, 4, 2), ('arteria', -1, 3, 0, 2, 4, 2)]),
    ('cuello', 'pecho', (0, -16, -1), (0.25, 0, 0), [('carne', -3, -5, -3, 6, 7, 6)]),
    ('cabeza', 'cuello', (0, -4, 0), (-0.25, 0, 0), [('calavera', -4, -9, -5, 8, 8, 8), ('carne', -4.6, -9.6, -2, 5, 6, 6), ('ojo', -3, -6, -5.3, 2, 2, 1), ('ojo', 1, -6, -5.3, 2, 2, 1)]),
    ('mandibula', 'cabeza', (0, -1.6, -1), (0.2, 0, 0), [('labio', -3.5, 0, -4, 7, 3, 6)]),
    ('cuerno1_d', 'cabeza', (-3, -8, -1), (-0.35, 0, -0.55), [('hueso', -1, -7, -1, 2, 8, 2)]),
    ('cuerno2_d', 'cabeza', (-4, -6, 1), (0.1, 0, -1.05), [('hueso', -1, -6, -1, 2, 7, 2)]),
    ('cuerno3', 'cabeza', (0, -9, 0), (-0.2, 0, 0), [('hueso', -1, -8, -1, 2, 9, 2)]),
    ('brazo_d', 'pecho', (-13, -13, 0), (0, 0, 0.30), [('carne', -4, -2, -3, 6, 14, 6), ('hueso', -5, -1, -1, 2, 6, 2), ('pus', -5, 6, -2, 2, 4, 4)]),
    ('antebrazo_d', 'brazo_d', (-1, 11, 0), (-0.55, 0, -0.18), [('carne', -3, -1, -3, 5, 15, 6), ('placa', -4, 2, -2, 2, 9, 4)]),
    ('mano_d', 'antebrazo_d', (-0.5, 13, 0), (0, 0, 0), [('placa', -4, 0, -4, 7, 5, 7)]),
    *[(f'dedo{i}_d', 'mano_d', (x, 4, z), (gx, 0, gz), [('una', -0.5, 0, -0.5, 1, 6, 1), ('una', -1, -1, -1, 2, 4, 2)]) for i, x, z, gx, gz in ((1, -3, -3, -0.3, 0.15), (2, -0.5, -3.4, -0.35, 0), (3, 2, -3, -0.3, -0.15), (4, 0, 2, 0.45, 0))],
    *[(f'cinta{i}_d', 'pecho', (x, y, 5), (g, h, 0), [('carne', -2, -2, 0, 4, 4, 12)]) for i, x, y, g, h in ((1, -6, -13, 0.75, -0.6), (2, -7, -4, 0.15, -0.9))],
    *[(f'cinta{i}b_d', f'cinta{i}_d', (0, 0, 11), (g, -0.2, 0), [('carne', -1.5, -1.5, 0, 3, 3, 12)]) for i, g in ((1, -0.7), (2, -0.5))],
    *[(f'cinta{i}c_d', f'cinta{i}b_d', (0, 0, 11), (g, 0.3, 0), [('carne', -1, -1, 0, 2, 2, 10), ('una', -1, -0.5, 9, 2, 1, 7)]) for i, g in ((1, -0.8), (2, -0.6))],
])
_T = [(6, 9), (5, 8), (4, 8), (3, 7), (2, 7)]
TENTACULO = [('seg0', None, (0, 24, 0), (0, 0, 0), [('ventosa', -3, -8, -3, 6, 9, 6)])] + [
    (f'seg{i}', f'seg{i - 1}', (0, -(_T[i - 1][1] - 1.0), 0), (0, 0, 0), [('ventosa', -a / 2, -(b - 1), -a / 2, a, b, a)] + ([('hueso', a / 2 - 1, -b / 2, -0.5, 2, 1, 1)] if i < 4 else [])) for i, (a, b) in enumerate(_T) if i] + [
    ('punta', 'seg4', (0, -6, 0), (0, 0, 0), [('una', -0.5, -7, -0.5, 1, 8, 1), ('una', -1, -3, -1, 2, 4, 2)])]
CORAZON = lados([
    ('bulto', None, (0, 15, 0), (0, 0, 0.12), [('corazon', -6, -6, -5, 12, 12, 11), ('corazon', -4, 5, -4, 8, 4, 8), ('corazon', -8, -5, -3, 3, 8, 8), ('corazon', 5, -6, -4, 4, 7, 8), ('corazon', -5, -8, -3, 6, 3, 7), ('pus', 2, 1, -6.4, 4, 4, 2), ('pus', -8.6, -1, 1, 2, 4, 4), ('pus', -1, -3, 5.4, 4, 4, 2)]),
    ('arteria1', 'bulto', (-2, -7, 1), (0.15, 0, -0.3), [('arteria', -2, -7, -2, 4, 8, 4)]), ('arteria2', 'bulto', (3, -5, -1), (-0.2, 0, 0.45), [('arteria', -1.5, -7, -1.5, 3, 8, 3)]), ('arteria3', 'bulto', (1, -6, 4), (0.65, 0, 0.1), [('arteria', -1.5, -6, -1.5, 3, 7, 3)]),
    *[(f'raiz{i}', None, (round(math.sin(a) * 4, 2), 22.5, round(math.cos(a) * 4, 2)), (0.10, round(a, 3), 0), [('carne', -1.5, -1.5, -1, 3, 3, 6), ('carne', -1, -0.5, 4, 2, 2, 5)]) for i, a in enumerate(_R)],
])
BICHOS = {'brote': ('brote', BROTE, 64, 64), 'bestia': ('bestia', BESTIA, 128, 64), 'trepador': ('trepador', TREPADOR, 64, 64), 'hinchado': ('hinchado', HINCHADO, 128, 128), 'mutante': ('mutante', MUTANTE, 256, 128),
          'cero': ('paciente_cero', CERO, 256, 256), 'tentaculo': ('tentaculo', TENTACULO, 64, 64), 'corazon': ('corazon', CORAZON, 128, 64)}

# ------------------------------------------------------------ los colores
CARNE = {'oscuro': (44, 10, 22), 'medio': (124, 30, 44), 'claro': (190, 74, 72), 'nervio': (228, 150, 128), 'hueso': (222, 208, 176), 'pus_h': (70, 88, 14), 'pus': (164, 206, 44), 'pus_l': (238, 255, 140), 'una': (30, 20, 26),
         'piel_o': (52, 58, 50), 'piel_m': (108, 118, 94), 'piel_c': (158, 164, 132), 'mancha': (92, 34, 60)}
PELAJE = [{**CARNE, 'piel_o': (40, 26, 20), 'piel_m': (92, 62, 44), 'piel_c': (142, 104, 78)}, {**CARNE, 'piel_o': (120, 66, 70), 'piel_m': (196, 124, 124), 'piel_c': (232, 170, 164)},
          {**CARNE, 'piel_o': (110, 104, 92), 'piel_m': (178, 170, 152), 'piel_c': (222, 214, 196)}, {**CARNE, 'piel_o': (38, 40, 46), 'piel_m': (82, 86, 94), 'piel_c': (132, 136, 144)}]
OSCURA = {**CARNE, 'oscuro': (30, 8, 22), 'medio': (92, 24, 46), 'claro': (156, 56, 72), 'piel_o': (44, 34, 44), 'piel_m': (96, 72, 82), 'piel_c': (146, 118, 118)}
NEGRA = {**CARNE, 'oscuro': (18, 6, 14), 'medio': (74, 16, 32), 'claro': (148, 42, 50), 'nervio': (226, 116, 84), 'hueso': (206, 192, 164)}


def fibra(s, x, y, w, h, c, k=0.0):
    """Músculo al aire: haces que bajan, con su brillo húmedo y venas."""
    haz = (x + int(1.6 * math.sin(y * 0.55 + s % 7))) % 4
    t = 0.35 + 0.4 * azar(s, x + int(1.6 * math.sin(y * 0.55 + s % 7)), y // 3, 2) + (0.28 if haz == 1 else -0.2 if haz == 3 else 0) + k
    col = mezcla(c['oscuro'], c['medio'], min(1, t * 1.5)) if t < 0.66 else mezcla(c['medio'], c['claro'], min(1, (t - 0.66) * 2.4))
    if azar(s, x, y, 5) > 0.955:
        col = mezcla(col, c['nervio'], 0.75)
    return col


def vena(s, x, y, g=7):
    """Si por aquí pasa una vena de las que brillan, y cuánto."""
    d, n = grietas(s + 5, x, y, g)
    return 0.8 if d < 0.55 and azar(s, n, 11) > 0.66 else 0


def cara(mat, w, h, lado, s, c):
    img, glow = np.zeros((h, w, 4), np.uint8), np.zeros((h, w, 4), np.uint8)
    base = {'arriba': 1.14, 'abajo': 0.6, 'frente': 1.0, 'atras': 0.86, 'der': 0.92, 'izq': 0.92}[lado]
    pared = lado not in ('arriba', 'abajo')
    for y in range(h):
        for x in range(w):
            r, borde = azar(s, x, y, 7), x == 0 or y == 0 or x == w - 1 or y == h - 1
            brilla, col, a = 0, None, 255
            if mat in ('carne', 'masa', 'ventosa'):
                col = fibra(s, x, y, w, h, c, -0.08 if mat == 'masa' else 0)
                v = vena(s, x, y, 8 if mat != 'ventosa' else 9)
                if v:
                    col, brilla = mezcla(c['pus_h'], c['pus'], 0.25 + 0.35 * r), 0.45
                if mat == 'ventosa' and lado == 'frente' and w >= 3:        # ventosas en fila
                    f = math.hypot(x - (w - 1) / 2, (y % 4) - 1.5) / (w * 0.36)
                    if f < 1:
                        col, brilla = (c['nervio'] if f > 0.55 else c['oscuro']), 0
            elif mat in ('piel', 'panza', 'labio'):
                t = 0.3 + 0.5 * azar(s, x // 2, y // 2, 3) + 0.2 * r - (0.18 * y / h if pared else 0)
                col = mezcla(c['piel_o'], c['piel_m'], min(1, t * 1.7)) if t < 0.6 else mezcla(c['piel_m'], c['piel_c'], (t - 0.6) * 2)
                d, n = grietas(s, x, y, 6)
                if azar(s, n, 4) > (0.62 if mat != 'panza' else 0.75):       # trozos en carne viva
                    col = mezcla(fibra(s, x, y, w, h, c), col, 0.15 if d > 1 else 0.55)
                elif d < 0.6:
                    col = mezcla(col, c['mancha'], 0.75)
                if mat == 'panza':                                           # tirante, con la luz de dentro
                    f = 1 - max(abs(x - (w - 1) / 2) / (w / 2), abs(y - (h - 1) / 2) / (h / 2))
                    col = mezcla(col, c['pus'], 0.30 * max(0, f))
                    brilla = 0.30 * max(0, f - 0.25) if d > 0.8 else 0
                    if d < 0.6:
                        col = mezcla(c['mancha'], c['oscuro'], 0.35)
                if mat == 'labio' and pared and y < 2 and x % 2 == 0:
                    col = c['hueso']
                elif mat == 'labio' and lado == 'arriba':
                    col = mezcla((36, 4, 10), c['medio'], 0.4 * r)
            elif mat in ('hueso', 'calavera', 'placa'):
                col = mezcla(c['hueso'], c['piel_o'], 0.12 + 0.3 * r + (0.22 * y / h if pared else 0))
                if azar(s, x, y // 3, 6) > 0.86:
                    col = mezcla(col, c['oscuro'], 0.55)
                if mat == 'placa':
                    d, n = grietas(s, x, y, 5)
                    col = mezcla(col, c['oscuro'], 0.42 + 0.2 * azar(s, n, 2)) if d >= 0.7 else mezcla(c['oscuro'], (0, 0, 0), 0.3)
                if mat == 'calavera' and lado == 'frente':
                    if 3 <= y <= 5 and (x in (1, 2) or x in (5, 6)):
                        col = (14, 4, 8)
                    elif y >= 6 and x in (3, 4) and y == 6:
                        col = (22, 8, 10)
            elif mat == 'costilla':
                if y % 3 == 1 or borde and lado == 'frente' and x == 0:
                    col = mezcla(c['hueso'], c['piel_o'], 0.15 + 0.3 * r)
                elif y % 3 == 2 and r > 0.72:
                    col = fibra(s, x, y, w, h, c)
                else:
                    col, a = (0, 0, 0), 0
            elif mat == 'dentro':
                col = mezcla((20, 2, 8), c['medio'], 0.25 + 0.4 * r)
                if vena(s, x, y, 5):
                    col, brilla = mezcla((180, 40, 20), (255, 130, 50), r), 0.6
            elif mat == 'pus':
                f = math.hypot((x - (w - 1) / 2) / max(1, w / 2), (y - (h - 1) / 2) / max(1, h / 2))
                t = max(0, 1 - f * 0.75)
                col = mezcla(c['pus_h'], c['pus'], min(1, t * 1.7)) if t < 0.6 else mezcla(c['pus'], c['pus_l'], (t - 0.6) * 2.2)
                brilla = 0.25 + 0.55 * t
                if azar(s, x, y, 12) > 0.86:
                    col, brilla = mezcla(c['pus_h'], c['mancha'], 0.5), 0.1
            elif mat == 'corazon':
                col = fibra(s, x, y, w, h, c, 0.06)
                d, n = grietas(s + 9, x, y, 6)
                if d < 0.6:
                    col, brilla = mezcla((190, 30, 20), (255, 150, 60), 0.3 + 0.6 * r), 0.85
                elif d < 1.3:
                    col = mezcla(col, (170, 26, 30), 0.5)
            elif mat == 'arteria':
                col = mezcla((86, 14, 34), (178, 48, 58), 0.3 + 0.35 * r + (0.25 if x == w // 2 else 0))
                if y % 4 == 0:
                    col = mezcla(col, c['oscuro'], 0.45)
                if lado == 'arriba':
                    col = (18, 2, 8) if not borde else (196, 84, 84)
            elif mat == 'una':
                t = y / max(1, h - 1) if pared else 0.5
                col = mezcla(mezcla(c['una'], c['hueso'], 0.28), c['una'], t * 0.8 + 0.2 * r)
                if x == 0 and pared:
                    col = mezcla(col, c['hueso'], 0.28)
            elif mat == 'ojo':
                col, brilla = mezcla(c['pus'], c['pus_l'], 0.5 + 0.5 * r), 1
            elif mat.startswith('petalo'):
                dentro = {'petalo_ar': 'abajo', 'petalo_ab': 'arriba', 'petalo_d': 'izq'}[mat]
                if lado == dentro:
                    # la boca por dentro: filas de dientes que miran al centro
                    u, v = (x, y) if lado in ('abajo', 'arriba') else (y, x)
                    ancho = w if lado in ('abajo', 'arriba') else h
                    col = mezcla((120, 12, 26), (206, 60, 62), 0.25 + 0.5 * r)
                    if u in (0, ancho - 1) and v % 2 == 0 or u == ancho // 2 and v % 3 == 1:
                        col = c['hueso']
                    elif u == ancho // 2:
                        col = (70, 6, 16)
                else:
                    t = 0.3 + 0.5 * azar(s, x // 2, y // 2, 3) + 0.2 * r
                    col = mezcla(c['piel_o'], c['piel_m'], min(1, t * 1.4))
                    if azar(s, x, y // 2, 8) > 0.8:
                        col = mezcla(col, c['mancha'], 0.6)
                    if borde and azar(s, x, y, 3) > 0.45:
                        col = mezcla(c['hueso'], c['medio'], 0.3)
            if mat not in ('ojo', 'pus'):
                col = tuple(int(min(255, k * base)) for k in col)
            img[y, x] = (*[int(k) for k in col], a)
            if brilla > 0.03:
                glow[y, x] = (*[int(min(255, k * brilla)) for k in col], 255)
    return img, glow


FICHAS = [('brote', '', CARNE, 17), ('bestia', '_0', PELAJE[0], 17), ('bestia', '_1', PELAJE[1], 17), ('bestia', '_2', PELAJE[2], 17), ('bestia', '_3', PELAJE[3], 17), ('trepador', '', CARNE, 26), ('hinchado', '_0', CARNE, 13),
          ('hinchado', '_1', {**CARNE, 'piel_o': (58, 44, 60), 'piel_m': (120, 96, 116), 'piel_c': (172, 146, 156)}, 13), ('hinchado', '_2', {**CARNE, 'piel_o': (70, 62, 34), 'piel_m': (142, 128, 74), 'piel_c': (188, 176, 116)}, 13),
          ('mutante', '', OSCURA, 9), ('cero', '', NEGRA, 7.4), ('tentaculo', '', CARNE, 11), ('corazon', '', NEGRA, 20)]


def abierta(partes):
    g = {'petalo_ar': (-0.8, 0, 0), 'petalo_ab': (0.8, 0, 0), 'petalo_d': (0, 0.8, 0), 'petalo_i': (0, -0.8, 0)}
    return [(n, p, o, g.get(n, r), cs) for n, p, o, r, cs in partes]


if __name__ == '__main__':
    ver = 'ver' in sys.argv
    solo = sys.argv[sys.argv.index('solo') + 1].split(',') if 'solo' in sys.argv else None
    hojas = []
    for que, cola, c, e in FICHAS:
        archivo, partes, W, H = BICHOS[que]
        if ver and (solo and que not in solo or cola not in ('', '_0', '_1') or cola == '_1' and que == 'hinchado'):
            continue
        sitios = empaquetar(partes, W, H)
        img, glow = pintar(partes, sitios, W, H, c, cara)
        if not ver:
            os.makedirs(TEX, exist_ok=True)
            Image.fromarray(img).save(os.path.join(TEX, archivo + cola + '.png'))
            Image.fromarray(glow).save(os.path.join(TEX, archivo + cola + '_brillo.png'))
            continue
        dib = abierta(partes) if que == 'bestia' and cola == '_1' else partes
        if que == 'brote':
            dib = [(n, p, (o[0], o[1] + 10, o[2]) if p is None else o, g, cs) for n, p, o, g, cs in partes]
        fila = Image.new('RGB', (440 * 4, 440))
        for i, (y, noche) in enumerate(((30, False), (100, False), (200, False), (30, True))):
            fila.paste(dibujar(dib, sitios, img, glow, y, e * 0.69, 440, noche), (440 * i, 0))
        hojas.append(fila)
    if ver:
        t = Image.new('RGB', (440 * 4, 440 * len(hojas)))
        for i, f in enumerate(hojas):
            t.paste(f, (0, 440 * i))
        t.save(sys.argv[-1])
    else:
        bichos.ESP = INF
        ruta = os.path.join(INF, 'java', 'com', 'voltaje', 'espacio', 'client')
        os.makedirs(ruta, exist_ok=True)
        bichos.java(BICHOS, 'MallasInfeccion', 'Las formas de los infectados. Este archivo lo escribe herramientas/texturas/bichos_infeccion.py: los cambios, allí.')
        malla = open(os.path.join(ruta, 'MallasInfeccion.java')).read().replace('package com.voltaje.espacio.client;', 'package com.voltaje.infeccion.client;')
        os.remove(os.path.join(ruta, 'MallasInfeccion.java'))
        for d in (ruta, os.path.dirname(ruta)):
            os.rmdir(d)
        open(os.path.join(INF, 'java', 'com', 'voltaje', 'infeccion', 'client', 'MallasInfeccion.java'), 'w').write(malla)

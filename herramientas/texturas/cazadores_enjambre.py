"""Los cazadores de Voltaje: Enjambre: las piezas en 3D del uniforme, las armas y su textura. Usa las herramientas de los trajes de Héroe. De aquí sale también MallasCazador.java.
    python3 herramientas/texturas/cazadores_enjambre.py [ver archivo.png]
"""
import os
import sys
import tempfile

from PIL import Image

import trajes_heroe as T
from trajes_heroe import sim, simg

ENJ = os.path.abspath(os.path.join(T.AQUI, '..', '..', 'enjambre', 'src', 'main'))
TEX = os.path.join(ENJ, 'resources', 'assets', 'voltaje_enjambre', 'textures', 'entity')
T.MIEMBRO.update({'pantalon_d': 'pierna_d', 'manga_d': 'brazo_d', 'rodilla_d': 'pierna_d', 'galones': 'cuerpo', 'faldon': 'cuerpo', 'antena': 'cabeza', 'rifle': 'brazo_d', 'porra': 'brazo_d', 'lanzador': 'brazo_i'})

CAZADOR = {
    'pantalon_d': [('m', 'negro', -2, 0, -2, 4, 10, 4, 0.12), ('b', 'seda', -2.9, 3, -1.4, 0.9, 3, 2.8, 0.1), ('m', 'negro', -2, 2.2, -2, 4, 0.7, 4, 0.25)],
    'bota_d': [('m', 'negro', -2, 8.4, -2, 4, 3.6, 4, 0.34), ('m', 'acero', -2, 10.6, -3.1, 4, 1.4, 1.4, 0.2), ('b', 'chapa', -2, 8.2, -2, 4, 0.9, 4, 0.45), ('m', 'negro', -2.1, 11.7, -3.2, 4.2, 0.5, 5.4, 0.2)],
    'rodilla_d': [('a', 'chapa', -1.6, 4.4, -3, 3.2, 3.2, 1, 0.1), ('b', 'chapa', -1, 7.4, -2.8, 2, 2.2, 0.7), ('m', 'acero', -0.5, 5.4, -3.3, 1, 1, 0.5)],
    'cadera': [('m', 'negro', -4, 9.4, -2, 8, 2.6, 4, 0.3), ('m', 'acero', -1.1, 9.7, -2.7, 2.2, 1.5, 0.5), ('b', 'seda', -3.9, 9.3, -3, 1.8, 2.2, 1, 0.05), ('b', 'seda', 1.6, 9.3, -3, 2.3, 1.8, 1, 0.05)] + sim('b', 'seda', -4.9, 9.4, -1, 0.9, 2.3, 2.2, 0.05),
    'torso': [('m', 'negro', -4, 0, -2, 8, 10, 4, 0.18), ('a', 'chapa', -3.9, 0.6, -3, 7.8, 5, 1.2, 0.1), ('b', 'chapa', -2.9, 5.9, -2.75, 5.8, 2.8, 0.8), ('l', 'luz', -2.9, 1.5, -3.25, 1.7, 0.6, 0.3), ('m', 'acero', 0.7, 1.3, -3.3, 2.3, 1.7, 0.4),
              ('m', 'negro', -0.5, -0.2, -3.05, 1, 5.8, 0.4), ('a', 'chapa', -3.2, -0.7, -2.3, 6.4, 1, 4.6, 0.1)] + sim('b', 'chapa', -4.6, 3.2, -1.9, 0.7, 4.6, 3.8, 0.08) + sim('m', 'negro', -3.3, -0.5, -2.45, 1.2, 9.6, 4.9, 0.05),
    # la mochila: un acumulador con dos bobinas de cobre y los propulsores debajo
    'espalda': [('b', 'chapa', -3.4, 0.2, 2.3, 6.8, 8, 2, 0.1), ('m', 'acero', -1, 0.6, 4.2, 2, 6.6, 1), ('l', 'luz', -0.5, 1.2, 5.1, 1, 5, 0.3), ('a', 'chapa', -3.4, -0.9, 2.4, 6.8, 1.1, 2.6, 0.1)]
               + sim('m', 'muelle', -3.3, -3.4, 3.2, 1.6, 7.6, 1.6) + sim('l', 'luz', -3.1, -4.1, 3.4, 1.2, 0.8, 1.2) + sim('m', 'negro', -3.5, 7.6, 3, 2.2, 2.2, 2.2, 0.05) + sim('l', 'luz', -3.1, 9.8, 3.4, 1.4, 0.3, 1.4),
    'manga_d': [('m', 'negro', -3, -2, -2, 4, 10, 4, 0.12), ('m', 'negro', -3, 9, -2, 4, 1.6, 4, 0.2)],
    'hombro_d': [('a', 'chapa', -3.9, -3, -2.5, 4.4, 3.4, 5, 0.15), ('b', 'chapa', -4.2, 0.3, -2.1, 1.1, 1.8, 4.2, 0.05), ('l', 'luz', -4.25, -1.6, -1.2, 0.3, 0.6, 2.4)],
    'antebrazo_d': [('a', 'chapa', -3.3, 4.6, -2.3, 4.4, 4, 4.6, 0.06), ('m', 'acero', -3.8, 5.2, -1, 0.6, 2.8, 2), ('b', 'chapa', -3.1, 8.3, -2.1, 4.2, 0.8, 4.2, 0.12)],
    'casco': [('a', 'chapa', -4, -8, -4, 8, 8, 8, 0.45), ('b', 'chapa', -4, -8.9, -2.6, 8, 0.8, 5.4, 0.15), ('m', 'negro', -3.6, -5.9, -4.9, 7.2, 3, 0.9, 0.05), ('l', 'ojo', -3.2, -5.5, -5.15, 6.4, 2.1, 0.5), ('m', 'negro', -2, -2.6, -5.9, 4, 2.6, 2, 0.1),
              ('m', 'acero', -1.1, -2.1, -6.3, 2.2, 1.6, 0.5), ('b', 'chapa', -4.1, -1.1, -4.1, 8.2, 1.2, 8.2, 0.4)] + sim('m', 'acero', -5.2, -5, -1.4, 0.9, 2.8, 2.8) + sim('m', 'muelle', -3.3, -2, -5.3, 1, 1.5, 1.6) + sim('l', 'luz', -4.9, -7.6, -3.6, 0.9, 1, 1.4),
    'antena': [('m', 'acero', 4.5, -12.5, 0.6, 0.5, 8, 0.5), ('l', 'luz', 4.35, -13.3, 0.45, 0.8, 0.8, 0.8), ('b', 'chapa', -0.7, -10.6, -3.4, 1.4, 2, 7.6, 0.1)],
    'galones': [('l', 'luz', 0.9, 3.6, -3.25, 2, 0.35, 0.3), ('l', 'luz', 0.9, 4.3, -3.25, 2, 0.35, 0.3), ('m', 'acero', -4.2, 0.4, -2.6, 8.4, 0.8, 0.6, 0.02)] + simg((-4, -1, 0), (0, 0, 24), [('b', 'chapa', -3.4, -0.5, -2.6, 3.6, 0.9, 5.2, 0.05)]),
    'faldon': [('g', (0, 10.5, 2.3), (9, 0, 0), [('a', 'seda', -4.2, 0, 0, 8.4, 9.5, 0.5), ('b', 'seda', -4.2, 8.7, -0.1, 8.4, 0.9, 0.7)])] + simg((-4.3, 10.5, 0), (0, 0, 7), [('a', 'seda', -0.4, 0, -1.8, 0.5, 8.5, 4.2)]),
    # las armas van a lo largo del brazo: con el brazo al frente, apuntan
    'rifle': [('b', 'chapa', -2.3, 7, -4, 2.6, 8.4, 3.2, 0.05), ('a', 'chapa', -2.5, 9, -4.2, 3, 3.4, 3.6), ('m', 'negro', -1.9, 0.8, -3.6, 1.8, 6.4, 2.6, 0.05), ('m', 'negro', -1.7, 9.4, -0.9, 1.4, 1.6, 2.6), ('m', 'muelle', -1.7, 15.2, -3.2, 1.4, 9, 1.6),
              ('m', 'acero', -2.2, 16, -3.7, 2.4, 0.8, 2.6), ('m', 'acero', -2.2, 18.8, -3.7, 2.4, 0.8, 2.6), ('m', 'acero', -2.2, 21.6, -3.7, 2.4, 0.8, 2.6), ('l', 'luz', -1.5, 24.2, -3, 1, 1, 1.2), ('l', 'luz', -1.8, 8, -5, 1.6, 5.6, 0.8), ('m', 'acero', -1.3, 12.6, -5.4, 0.6, 1.8, 1)],
    'porra': [('m', 'negro', -1.7, 8.7, -3, 1.5, 1.5, 5.4, 0.05), ('m', 'acero', -2, 8.4, -3.8, 2.1, 2.1, 0.8), ('l', 'luz', -1.45, 8.95, -13, 1, 1, 9.3), ('m', 'muelle', -1.65, 8.75, -11.6, 1.4, 1.4, 0.7), ('m', 'muelle', -1.65, 8.75, -8.8, 1.4, 1.4, 0.7),
              ('m', 'muelle', -1.65, 8.75, -6, 1.4, 1.4, 0.7), ('m', 'acero', -1.8, 8.6, -14, 1.7, 1.7, 1.1)],
    'lanzador': [('b', 'chapa', -0.6, 4.6, -5.6, 3.2, 6.6, 3.2, 0.05), ('m', 'negro', -0.2, 11.1, -5.2, 2.4, 1.2, 2.4), ('l', 'reactor', 0.1, 12.2, -4.9, 1.8, 0.4, 1.8), ('m', 'acero', -0.9, 5.6, -5.9, 3.8, 0.8, 3.8), ('m', 'acero', -0.9, 9.4, -5.9, 3.8, 0.8, 3.8)],
}
COLORES = {'porra': (0xE0861C, 0x4A525C, 0xFFC04A), 'rifle': (0x6A7684, 0xE0861C, 0x7CD0FF), 'capitan': (0xA8282C, 0x343A44, 0xFF6A3C)}
SIN = {'porra': ('antena', 'galones', 'faldon', 'rifle', 'lanzador'), 'rifle': ('antena', 'galones', 'faldon', 'porra', 'lanzador'), 'capitan': ('rifle',)}

if __name__ == '__main__':
    os.makedirs(TEX, exist_ok=True)
    sitios, img = T.armar(CAZADOR)
    Image.fromarray(img).save(os.path.join(TEX, 'cazador.png'), optimize=True)
    antes = T.HER
    with tempfile.TemporaryDirectory() as d:
        T.HER = d
        os.makedirs(os.path.join(d, 'java', 'com', 'voltaje', 'heroe', 'client'))
        T.java({'cazador': (CAZADOR, sitios)})
        s = open(os.path.join(d, 'java', 'com', 'voltaje', 'heroe', 'client', 'MallasHeroe.java')).read()
    T.HER = antes
    s = s.replace('com.voltaje.heroe.client', 'com.voltaje.enjambre.client').replace('MallasHeroe', 'MallasCazador').replace('trajes_heroe.py', 'cazadores_enjambre.py').replace('Las formas de los trajes', 'La forma de los cazadores')
    open(os.path.join(ENJ, 'java', 'com', 'voltaje', 'enjambre', 'client', 'MallasCazador.java'), 'w').write(s)
    if len(sys.argv) > 2 and sys.argv[1] == 'ver':
        poses = {'porra': {'brazo_d': (-70, 0, 0)}, 'rifle': {'brazo_d': (-88, -12, 0), 'brazo_i': (-80, 35, 0)}, 'capitan': {'brazo_d': (-20, 0, 6), 'brazo_i': (-85, 0, 0), 'pierna_d': (-14, 0, 0), 'pierna_i': (14, 0, 0)}}
        hoja = Image.new('RGB', (440 * 3, 620 * 2))
        for i, n in enumerate(COLORES):
            m = {p: c for p, c in CAZADOR.items() if p not in SIN[n]}
            # los sitios de la textura van por el nombre de la pieza
            for j, yaw in enumerate((32, 212)):
                hoja.paste(T.dibujar(m, sitios, img, COLORES[n], yaw, 10, 13, pose=poses[n]), (440 * i, 620 * j))
        hoja.save(sys.argv[2])

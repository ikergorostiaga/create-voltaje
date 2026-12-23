"""Estructuras de las escenas Ponder de la v0.20: python3 estructuras_v20.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)
La cámara mira desde el noroeste: lo que se quiera ver de frente, mirando al norte."""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, cofre, bat, D6c  # noqa: E402

FONDO = ('minecraft:polished_andesite',)


def frente(n, **mas):
    return ('voltaje:' + n, dict({'activa': 'false', 'facing': 'north'}, **mas))


def tubo(forma, *lados):
    return ('voltaje:tubo_viaje', dict({'forma': forma}, **D6c(*lados)))


# Dos estaciones y el tubo por encima
build('tubo_viaje', 5, {(0, 1, 3): bat('east'), (1, 1, 3): frente('estacion_tubo'), (3, 1, 3): frente('estacion_tubo'),
                        (1, 2, 3): tubo('y', 'up', 'down'), (1, 3, 3): tubo('nudo', 'down', 'east'), (2, 3, 3): tubo('x', 'east', 'west'),
                        (3, 3, 3): tubo('nudo', 'down', 'west'), (3, 2, 3): tubo('y', 'up', 'down')})
build('nevera', 4, {(3, 1, 2): bat('west'), (2, 1, 2): frente('nevera', half='lower'), (2, 2, 2): frente('nevera', half='upper')})
# La tele, de 3x2, en una pared al fondo. Vista de frente, la derecha es la x menor
b = {(x, y, 4): FONDO for x in range(5) for y in (1, 2, 3)}
for x in (1, 2, 3):
    for y in (1, 2):
        s = lambda c: 'true' if c else 'false'
        b[(x, y, 3)] = frente('tele', arriba=s(y < 2), abajo=s(y > 1), derecha=s(x > 1), izquierda=s(x < 3))
build('tele', 5, b)
build('equipo_sonido', 3, {(2, 1, 3): bat('north'), (2, 1, 2): frente('equipo_sonido'), (0, 1, 3): frente('altavoz'), (4, 1, 3): frente('altavoz')})

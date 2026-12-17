"""Estructuras de las escenas Ponder de la v0.13: python3 estructuras_v13.py ../../src/main/resources/assets/voltaje/ponder"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, maq, cofre, bat  # noqa: E402  (al importarse vuelve a escribir las de la v0.10)

act = lambda n: ('voltaje:' + n, {'activa': 'false'})
lampara = ('voltaje:lampara_electrica', {'lit': 'false'})
celosia = ('voltaje:celosia_acero',)
torre = ('voltaje:torre_alta_tension',)

# Dos torres en esquinas opuestas: batería en una y lámpara en la otra
build('torre', 5, {(0, 1, 0): celosia, (0, 2, 0): celosia, (0, 3, 0): torre, (1, 1, 0): bat('west'),
                   (4, 1, 4): celosia, (4, 2, 4): celosia, (4, 3, 4): torre, (3, 1, 4): lampara})

# Turbina con una cascada al oeste y agua corriendo al norte
build('turbina', 4, {(2, 1, 2): act('turbina_hidraulica'), (1, 3, 2): ('minecraft:water', {'level': '0'}),
                     (1, 2, 2): ('minecraft:water', {'level': '8'}), (1, 1, 2): ('minecraft:water', {'level': '8'}),
                     (2, 1, 1): ('minecraft:water', {'level': '2'}), (3, 1, 2): lampara})

build('encantadora', 3, {(2, 1, 2): maq('encantadora'), (2, 1, 3): bat('north')})
build('clonadora', 3, {(2, 1, 2): maq('clonadora'), (2, 1, 3): bat('north')})
build('clima', 3, {(2, 1, 2): act('controlador_clima'), (2, 1, 3): bat('north')})

# Alarma: sirena y sensor (mirando al este) con su batería; puerta automática al fondo
puerta = lambda half: ('voltaje:puerta_electrica', {'facing': 'west', 'half': half, 'hinge': 'left', 'open': 'false',
                                                    'powered': 'false'})
build('alarma', 4, {(0, 1, 2): act('sirena'), (0, 1, 3): bat('north'),
                    (1, 1, 2): ('voltaje:sensor_movimiento', {'facing': 'east', 'powered': 'false'}), (1, 1, 3): bat('north'),
                    (4, 1, 0): puerta('lower'), (4, 2, 0): puerta('upper')})

# Panel gigante (centro + 8 partes) con una lámpara debajo, y un panel avanzado en la esquina con otra
gig = {(2, 2, 2): act('panel_solar_gigante'), (2, 1, 2): lampara, (0, 1, 4): act('panel_solar_avanzado'), (0, 1, 3): lampara}
for i in range(9):
    if i != 4:
        gig[(2 + i % 3 - 1, 2, 2 + i // 3 - 1)] = ('voltaje:panel_solar_gigante_parte', {'parte': str(i)})
build('solar_gigante', 4, gig)

# Fermentador -> tubería de Create -> generador -> lámpara
tuberia = ('create:fluid_pipe', {'north': 'false', 'south': 'false', 'east': 'true', 'west': 'true', 'up': 'false',
                                 'down': 'false', 'waterlogged': 'false'})
build('biocombustible', 3, {(1, 1, 2): maq('fermentador'), (1, 1, 3): bat('north'), (1, 2, 2): cofre(),
                            (2, 1, 2): tuberia, (3, 1, 2): maq('generador_biocombustible'), (4, 1, 2): lampara})

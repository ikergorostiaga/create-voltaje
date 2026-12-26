"""Estructuras de las escenas Ponder de la v0.23: python3 estructuras_v23.py ../../src/main/resources/assets/voltaje/ponder
(al importar estructuras_v10 se vuelven a escribir las de la v0.10: luego hay que dejarlas como estaban con git checkout)
La cámara mira desde el noroeste: lo que se quiera ver de frente, mirando al norte."""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from estructuras_v10 import build, bat, I  # noqa: E402

AIRE = ('minecraft:air',)
# el laboratorio, con su batería al lado
build('laboratorio_genetico', 5, {(3, 1, 4): ('voltaje:laboratorio_genetico', {'activa': 'false', 'facing': 'north'}), (1, 1, 4): bat('east'), (6, 4, 6): AIRE}, lado=7)

# dos emisores, la pared donde dan y una luz encima
laser = lambda: ('voltaje:barrera_laser', {'facing': 'west', 'lit': 'false', 'triggered': 'false'}, {'id': 'voltaje:barrera_laser', 'Largo': I(3), 'Energy': I(20000)})
build('barrera_laser', 5, {(4, 1, 2): laser(), (4, 2, 2): laser(), (4, 3, 2): ('voltaje:luz_emergencia', {'facing': 'up', 'lit': 'false', 'powered': 'false'}, {'id': 'voltaje:luz_emergencia'}),
                           (4, 1, 3): ('voltaje:cable', {}), (4, 1, 4): bat('north'), (0, 1, 2): ('voltaje:hormigon_franjas',), (0, 2, 2): ('voltaje:hormigon_central',)})

# un trozo de la sala de Argos: la pared con la válvula, dos columnas y la consola
b = {(1, 1, 1): ('voltaje:consola_central', {'facing': 'north'}, {'id': 'voltaje:consola_central'}), (0, 1, 1): ('voltaje:panel_control', {'facing': 'north'}), (2, 1, 1): ('voltaje:panel_control', {'facing': 'north'}),
     (3, 2, 5): ('voltaje:valvula_refrigerante', {'facing': 'north', 'enabled': 'true'}), (3, 1, 5): ('minecraft:polished_basalt', {'axis': 'y'}), (3, 3, 5): ('minecraft:polished_basalt', {'axis': 'y'}), (3, 4, 5): ('minecraft:polished_basalt', {'axis': 'y'})}
for x in range(7):
    for y in range(1, 5):
        b[(x, y, 6)] = ('voltaje:hormigon_franjas',) if y == 3 else ('voltaje:hormigon_central_agrietado',) if (x * 5 + y * 3) % 7 == 0 else ('voltaje:hormigon_central',)
build('argos', 5, b, lado=7)

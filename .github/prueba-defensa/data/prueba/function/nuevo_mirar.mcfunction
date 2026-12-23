execute unless entity @e[tag=franco] run say OK la francotiradora atraviesa la armadura
execute if entity @e[tag=franco] run say FALLO la francotiradora atraviesa la armadura
execute unless entity @e[tag=franco_esc,nbt={Health:50.0f}] run say OK la francotiradora atraviesa la burbuja
execute if entity @e[tag=franco_esc,nbt={Health:50.0f}] run say FALLO la francotiradora atraviesa la burbuja
execute if block -101 -60 99 voltaje_defensa:base_canon[pieza=0] if block -99 -60 101 voltaje_defensa:base_canon[pieza=8] run say OK el cañón se monta
execute unless block -99 -60 101 voltaje_defensa:base_canon[pieza=8] run say FALLO el cañón se monta
execute unless entity @e[tag=canon] run say OK el cañón acierta
execute if entity @e[tag=canon] run say FALLO el cañón acierta
execute if entity @e[tag=canon_vaca,nbt={Health:10.0f}] run say OK el obús no hiere a la vaca
execute unless entity @e[tag=canon_vaca,nbt={Health:10.0f}] run say FALLO el obús no hiere a la vaca
execute if block 34 -60 -100 voltaje_defensa:muro_blindado[grietas=0] run say OK la reparadora arregla el muro
execute unless block 34 -60 -100 voltaje_defensa:muro_blindado[grietas=0] run say FALLO la reparadora arregla el muro
execute if entity @e[tag=golem,nbt={Health:100.0f}] run say OK la reparadora cura al gólem
execute unless entity @e[tag=golem,nbt={Health:100.0f}] run say FALLO la reparadora cura al gólem
execute if entity @e[tag=campo,x=57,y=-61,z=-104,dx=6,dy=5,dz=3] if entity @e[tag=aldeano] run say OK el campo no deja pasar al zombi
execute unless entity @e[tag=campo,x=57,y=-61,z=-104,dx=6,dy=5,dz=3] run say FALLO el campo no deja pasar al zombi
execute if entity @e[tag=campo,nbt={Health:200.0f}] run say (el zombi no ha tocado el campo)
execute if block 91 -60 -100 voltaje_defensa:porton_blindado[fase=abierto] if block 91 -59 -100 voltaje_defensa:porton_blindado[fase=abierto] if block 91 -58 -100 voltaje_defensa:porton_blindado[fase=cerrado] run say OK el portón se abre con redstone
execute unless block 91 -60 -100 voltaje_defensa:porton_blindado[fase=abierto] run say FALLO el portón se abre con redstone
execute unless entity @e[tag=pinchos] run say OK los pinchos matan
execute if entity @e[tag=pinchos] run say FALLO los pinchos matan
execute if entity @e[type=voltaje_defensa:dron_centinela] run say OK sale el dron
execute unless entity @e[type=voltaje_defensa:dron_centinela] run say FALLO sale el dron
execute unless entity @e[tag=dron] run say OK el dron acaba con el zombi
execute if entity @e[tag=dron] run say FALLO el dron acaba con el zombi
execute positioned 50 -60 0 if entity @e[tag=senuelo,distance=..4] run say OK el señuelo atrae
execute positioned 50 -60 0 unless entity @e[tag=senuelo,distance=..4] run say FALLO el señuelo atrae
execute unless entity @e[tag=orbital] if entity @e[tag=orbital_vaca] run say OK el rayo orbital
execute if entity @e[tag=orbital] run say FALLO el rayo orbital
execute unless entity @e[tag=orbital_vaca] run say FALLO el rayo orbital no hiere a la vaca
execute if block 62 -62 60 air run say OK el rayo orbital abre un cráter
execute unless block 62 -62 60 air run say FALLO el rayo orbital abre un cráter
execute if block 60 -61 63 voltaje_defensa:muro_blindado run say OK el muro blindado aguanta el rayo orbital
execute unless block 60 -61 63 voltaje_defensa:muro_blindado run say FALLO el muro blindado aguanta el rayo orbital
execute if block 30 -61 60 grass_block run say OK el rayo orbital sin romper bloques
execute unless block 30 -61 60 grass_block run say FALLO el rayo orbital sin romper bloques
setblock 89 -60 -100 air
# a romper el centro del cañón: las bases tienen que soltarse
setblock -100 -59 100 air
schedule function prueba:nuevo_fin 4s
execute if block 99 -60 -100 voltaje_defensa:porton_blindado[fase=abierto] run say OK el portón terminado con la señal puesta se abre
execute unless block 99 -60 -100 voltaje_defensa:porton_blindado[fase=abierto] run say FALLO el portón terminado con la señal puesta se abre

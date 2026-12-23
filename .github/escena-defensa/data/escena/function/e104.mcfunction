execute if block -18 -60 -177 voltaje_defensa:nucleo_enemigo[activa=true]{Estado:3} run say OK la base se captura
execute unless block -18 -60 -177 voltaje_defensa:nucleo_enemigo[activa=true]{Estado:3} run say FALLO la base se captura
execute if entity @e[type=item,x=-18,y=-60,z=-177,distance=..8] run say OK el núcleo enemigo deja su botín
execute unless entity @e[type=item,x=-18,y=-60,z=-177,distance=..8] run say FALLO el núcleo enemigo deja su botín
gamemode spectator @a
tp @a -36 -52 -160 -140 20
say ESCENA 104

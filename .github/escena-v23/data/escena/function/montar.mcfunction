# al abrir el mundo para las fotos se vuelve a cargar todo: que no lo monte otra vez encima
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
# la de fuera, con el patio a ras de suelo (lo de debajo no cabe en el mundo plano), y la de dentro, entera
place template voltaje:central_nuclear 0 -83 0
kill @e[type=voltaje:argos]
place template voltaje:central_nuclear 100 -60 0
fill 0 -61 100 47 -61 150 grass_block
# el laboratorio, con una quimera a medias
setblock 20 -60 120 voltaje:laboratorio_genetico[facing=north]
data merge block 20 -60 120 {Energy:400000,Comida:120,Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b,Progreso:500}
setblock 30 -60 120 voltaje:laboratorio_genetico[facing=north]
data merge block 30 -60 120 {Energy:400000,Comida:120,A:{id:"voltaje:muestra_adn",count:1,components:{"minecraft:custom_data":{Bicho:"minecraft:wolf"}}},B:{id:"voltaje:muestra_adn",count:1,components:{"minecraft:custom_data":{Bicho:"minecraft:blaze"}}}}
schedule function escena:montado 10s

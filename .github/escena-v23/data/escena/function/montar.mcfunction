# al abrir el mundo para las fotos se vuelve a cargar todo: que no lo monte otra vez encima
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
# en el mundo plano no cabe bajo tierra: se pone encima y se rodea de tierra, con el patio a ras de la hierba
gamerule commandModificationBlockLimit 2000000
fill 76 -60 -24 152 -40 74 dirt
fill 76 -39 -24 152 -39 74 grass_block
place template voltaje:central_nuclear 100 -60 0
fill 0 -61 100 47 -61 150 grass_block
# el laboratorio, con una quimera a medias
setblock 20 -60 120 voltaje:laboratorio_genetico[facing=north]
data merge block 20 -60 120 {Energy:400000,Comida:120,Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b,Progreso:500}
setblock 30 -60 120 voltaje:laboratorio_genetico[facing=north]
data merge block 30 -60 120 {Energy:400000,Comida:120,A:{id:"voltaje:muestra_adn",count:1,components:{"minecraft:custom_data":{Bicho:"minecraft:wolf"}}},B:{id:"voltaje:muestra_adn",count:1,components:{"minecraft:custom_data":{Bicho:"minecraft:blaze"}}}}
schedule function escena:montado 10s

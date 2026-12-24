fill 19 -60 -31 21 -60 -29 voltaje:suelo_plataforma
setblock 20 -60 -30 voltaje:plataforma_lanzamiento
data merge block 20 -60 -30 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:16000}}}
summon voltaje_espacio:cohete_marciano 20.5 -59 -29.5 {Tags:["grande"],Rotation:[180f,0f],Gasolina:40000}
summon voltaje_espacio:cohete_marciano 50.5 -60 -39.5 {Tags:["grande2"],Rotation:[180f,0f],Gasolina:40000,Passengers:[{Tags:["v"],id:"minecraft:villager",NoAI:1b}]}
fill 19 -60 29 21 -60 31 voltaje:suelo_plataforma
setblock 20 -60 30 voltaje:plataforma_lanzamiento
data merge block 20 -60 30 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:16000}}}
place template escena:torre_west 22 -60 30
data merge block 22 -60 30 {Torre:"Fábrica terrestre",Salida:0,Energia:90000}
summon voltaje_espacio:cohete_carga 20.5 -59 30.5 {Tags:["carga"],Rotation:[180f,0f],Gasolina:14000}
summon armor_stand -9.5 -60 -9.5 {Tags:["blinda"],ShowArms:1b,NoBasePlate:1b,Rotation:[0f,0f]}
summon armor_stand -7.5 -60 -9.5 {Tags:["blinda"],ShowArms:1b,NoBasePlate:1b,Rotation:[180f,0f]}
summon armor_stand -5.5 -60 -9.5 {Tags:["normal"],ShowArms:1b,NoBasePlate:1b,Rotation:[0f,0f]}
item replace entity @e[tag=normal] armor.head with voltaje_espacio:casco_espacial
item replace entity @e[tag=normal] armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @e[tag=normal] armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @e[tag=normal] armor.feet with voltaje_espacio:botas_espaciales
item replace entity @e[tag=blinda] armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:blindado=true]
item replace entity @e[tag=blinda] armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640,voltaje_espacio:blindado=true]
item replace entity @e[tag=blinda] armor.legs with voltaje_espacio:pantalones_espaciales[voltaje_espacio:blindado=true]
item replace entity @e[tag=blinda] armor.feet with voltaje_espacio:botas_espaciales[voltaje_espacio:blindado=true]
item replace entity @e[tag=blinda,limit=1] weapon.mainhand with voltaje_espacio:lingote_wolframio
setblock 10 -60 -12 voltaje_espacio:arena_marciana
setblock 12 -60 -12 voltaje_espacio:arena_marciana_oscura
setblock 14 -60 -12 voltaje_espacio:roca_marciana
setblock 16 -60 -12 voltaje_espacio:roca_marciana_clara
setblock 18 -60 -12 voltaje_espacio:roca_marciana_oscura
setblock 20 -60 -12 voltaje_espacio:ladrillos_marcianos
setblock 10 -58 -12 voltaje_espacio:hielo_seco
setblock 12 -58 -12 voltaje_espacio:mena_hematites
setblock 14 -58 -12 voltaje_espacio:mena_wolframio
setblock 16 -58 -12 voltaje_espacio:mena_olivino
setblock 18 -58 -12 voltaje_espacio:bloque_wolframio
execute in voltaje_espacio:marte run place structure voltaje_espacio:colonia_marciana -50 0 50
execute in voltaje_espacio:marte run place structure voltaje_espacio:sonda_marciana 50 0 50
execute unless data storage escena:x marte in voltaje_espacio:marte positioned 40 0 -40 positioned over motion_blocking run function escena:basemarte
execute unless data storage escena:x marte in voltaje_espacio:marte positioned 0 0 -50 positioned over motion_blocking run function escena:puerto
execute in voltaje_espacio:marte positioned 0 0 -50 positioned over motion_blocking run summon marker ~ ~-1 ~ {Tags:["pu"]}
execute in voltaje_espacio:marte positioned 40 0 -40 positioned over motion_blocking run summon marker ~ ~-4 ~ {Tags:["bm"]}
data modify storage escena:x marte set value 1b
gamerule sendCommandFeedback true
setblock -40 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:marte positioned 0 100 0 run locate biome voltaje_espacio:dunas_marcianas"}
setblock -39 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:marte positioned 0 100 0 run locate biome voltaje_espacio:mesetas_marcianas"}
setblock -38 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:marte positioned 0 100 0 run locate biome voltaje_espacio:canon_marciano"}
setblock -37 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:marte positioned 0 100 0 run locate biome voltaje_espacio:volcan_marciano"}
setblock -36 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:marte positioned 0 100 0 run locate biome voltaje_espacio:hielos_marcianos"}
schedule function escena:sitios 5s
function escena:montar5

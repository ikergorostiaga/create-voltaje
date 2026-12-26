# --- Voltaje: Espacio: la Luna, sus máquinas y el viaje en cohete
# una losa en el aire: burbuja de oxígeno en un lado, vacío en el otro
execute in voltaje_espacio:luna run fill 0 220 0 31 220 31 voltaje_espacio:regolito
execute in voltaje_espacio:luna run setblock 5 221 5 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block 5 221 5 {Energia:200000,Radio:6,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run summon villager 7 221 5 {NoAI:1b,Tags:["luna","aire"]}
execute in voltaje_espacio:luna run summon villager 25 221 25 {NoAI:1b,Tags:["luna","vacio"]}
execute in voltaje_espacio:luna run summon zombie 28 221 25 {NoAI:1b,Tags:["luna","muerto"]}
# el generador de helio da energía al de gravedad que tiene al lado
execute in voltaje_espacio:luna run setblock 24 221 5 voltaje_espacio:generador_helio
execute in voltaje_espacio:luna run data merge block 24 221 5 {Cristales:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:helio3",count:2}]}}
execute in voltaje_espacio:luna run setblock 25 221 5 voltaje_espacio:generador_gravedad
execute in voltaje_espacio:luna run data merge block 25 221 5 {Modo:0,Radio:5}
execute in voltaje_espacio:luna run summon armor_stand 27 221 5 {Tags:["luna","normal"]}
# en la Tierra: gravedad cero alrededor del aparato
setblock 244 -60 266 voltaje_espacio:generador_gravedad
data merge block 244 -60 266 {Energia:200000,Modo:2,Radio:6}
summon armor_stand 246 -60 266 {Tags:["luna","cero"]}
# caen a la vez en los dos mundos
execute in voltaje_espacio:luna run summon item 12 240 28 {Item:{id:"minecraft:stone",count:1},Tags:["luna","cae"]}
summon item 262 -40 262 {Item:{id:"minecraft:stone",count:1},Tags:["luna","caet"]}
execute in voltaje_espacio:luna run setblock 3 221 28 voltaje_espacio:bandera[facing=south]
# la plataforma con gasolina, y el cohete vacío encima
fill 251 -60 251 253 -60 253 voltaje:suelo_plataforma
setblock 252 -60 252 voltaje:plataforma_lanzamiento
data merge block 252 -60 252 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:14000}}}
summon voltaje_espacio:cohete_lunar 252.5 -59 252.5 {Tags:["luna","cohete"],Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","piloto"]}]}
# el suelo de la Luna, antes de tocarlo
# el mundo es al azar y en un sitio suelto puede haber otra cosa encima (una base abandonada, un nido...): se mira en cinco y vale con tres
scoreboard players set #regolito prueba 0
execute in voltaje_espacio:luna positioned 40 0 40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_lunar run scoreboard players add #regolito prueba 1
execute in voltaje_espacio:luna positioned 24 0 40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_lunar run scoreboard players add #regolito prueba 1
execute in voltaje_espacio:luna positioned 40 0 24 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_lunar run scoreboard players add #regolito prueba 1
execute in voltaje_espacio:luna positioned 8 0 40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_lunar run scoreboard players add #regolito prueba 1
execute in voltaje_espacio:luna positioned 40 0 8 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_lunar run scoreboard players add #regolito prueba 1
execute if score #regolito prueba matches 3.. run say OK el suelo de la Luna es de regolito
execute unless score #regolito prueba matches 3.. run say FALLO el suelo de la Luna es de regolito
# en un punto puede haber una cueva: vale con que haya roca en alguno de estos tres
scoreboard players set #r prueba 0
execute in voltaje_espacio:luna if block 40 20 40 #voltaje_espacio:suelo_lunar run scoreboard players set #r prueba 1
execute in voltaje_espacio:luna if block 30 12 44 #voltaje_espacio:suelo_lunar run scoreboard players set #r prueba 1
execute in voltaje_espacio:luna if block 48 8 34 #voltaje_espacio:suelo_lunar run scoreboard players set #r prueba 1
execute if score #r prueba matches 1 run say OK debajo del suelo hay roca lunar
execute unless score #r prueba matches 1 run say FALLO debajo del suelo hay roca lunar
execute in voltaje_espacio:luna if block 40 0 40 bedrock run say OK en el fondo hay piedra base
execute in voltaje_espacio:luna unless block 40 0 40 bedrock run say FALLO en el fondo hay piedra base
execute in voltaje_espacio:luna if biome 40 60 40 #voltaje_espacio:has_structure/base_lunar run say OK la Luna tiene sus biomas
execute in voltaje_espacio:luna unless biome 40 60 40 #voltaje_espacio:has_structure/base_lunar run say FALLO la Luna tiene sus biomas
schedule function prueba:luna_caer 1s
schedule function prueba:luna_mirar 14s
schedule function prueba:luna_meteoro 3s
schedule function prueba:luna_despegue 9s
schedule function prueba:aire 2s
schedule function prueba:base 2s

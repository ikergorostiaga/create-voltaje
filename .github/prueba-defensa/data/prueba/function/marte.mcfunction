# --- Voltaje: Espacio 0.4: Marte y el cohete de carga, que va solo de la Tierra a Marte y vuelve
scoreboard players set #rojo prueba 0
execute in voltaje_espacio:marte positioned 40 0 40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute in voltaje_espacio:marte positioned -40 0 40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute in voltaje_espacio:marte positioned 40 0 -40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute in voltaje_espacio:marte positioned -40 0 -40 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute in voltaje_espacio:marte positioned 0 0 0 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute in voltaje_espacio:marte positioned 20 0 -10 positioned over motion_blocking if block ~ ~-1 ~ #voltaje_espacio:suelo_marciano run scoreboard players add #rojo prueba 1
execute if score #rojo prueba matches 1.. run say OK el suelo de Marte es rojo
execute unless score #rojo prueba matches 1.. run say FALLO el suelo de Marte es rojo
execute in voltaje_espacio:marte if block 40 0 40 bedrock run say OK Marte tiene fondo
execute in voltaje_espacio:marte unless block 40 0 40 bedrock run say FALLO Marte tiene fondo
execute in voltaje_espacio:marte if biome 40 60 40 #voltaje_espacio:has_structure/sonda_marciana run say OK Marte tiene sus biomas
execute in voltaje_espacio:marte unless biome 40 60 40 #voltaje_espacio:has_structure/sonda_marciana run say FALLO Marte tiene sus biomas
execute in voltaje_espacio:marte run fill 32 290 32 63 290 63 voltaje_espacio:ladrillos_marcianos
execute in voltaje_espacio:marte run summon villager 60 291 60 {NoAI:1b,Tags:["luna","mvacio"]}
execute in voltaje_espacio:marte run summon armor_stand 58 291 60 {Tags:["luna","mpesa"]}
execute in voltaje_espacio:marte run fill 50 290 34 56 294 40 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:marte run setblock 51 291 35 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:marte run data merge block 51 291 35 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"minecraft:packed_ice",count:3}]}}
execute in voltaje_espacio:marte run summon villager 55 291 39 {NoAI:1b,Tags:["luna","mdentro"]}
execute in overworld run fill 309 -60 309 311 -60 311 voltaje:suelo_plataforma
execute in overworld run setblock 310 -60 310 voltaje:plataforma_lanzamiento
execute in overworld run data merge block 310 -60 310 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:16000}}}
execute in overworld run place template prueba:torre_west 312 -60 310
execute in voltaje_espacio:marte run fill 39 291 39 41 291 41 voltaje:suelo_plataforma
execute in voltaje_espacio:marte run setblock 40 291 40 voltaje:plataforma_lanzamiento
execute in voltaje_espacio:marte run data merge block 40 291 40 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:0}}}
execute in voltaje_espacio:marte run place template prueba:torre_north 40 291 42
execute in overworld run data merge block 312 -60 310 {Torre:"Tierra",Salida:1,Energia:50000,Entrada:{Size:27,Items:[{Slot:0,id:"minecraft:diamond",count:7},{Slot:5,id:"minecraft:bread",count:64}]}}
execute in voltaje_espacio:marte run data merge block 40 291 42 {Torre:"Marte",Salida:0,Energia:50000}
summon voltaje_espacio:cohete_carga 310.5 -59 310.5 {Tags:["luna","ccarga"]}
schedule function prueba:marte_carga 8s
schedule function prueba:marte_mirar 12s
schedule function prueba:marte_llega 66s
schedule function prueba:terraformador 1s

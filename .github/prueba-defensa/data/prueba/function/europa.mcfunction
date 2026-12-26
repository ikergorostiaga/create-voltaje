# --- Voltaje: Espacio 0.6: Europa. El terreno, lo que nada, el batiscafo, el leviatán y la base bajo el hielo
execute in voltaje_espacio:europa if block -40 0 40 bedrock run say OK Europa tiene fondo
execute in voltaje_espacio:europa unless block -40 0 40 bedrock run say FALLO Europa tiene fondo
execute in voltaje_espacio:europa if biome -40 60 40 voltaje_espacio:oceano_europeo run say OK debajo del hielo está el océano
execute in voltaje_espacio:europa unless biome -40 60 40 voltaje_espacio:oceano_europeo run say FALLO debajo del hielo está el océano
scoreboard players set #q prueba 0
execute in voltaje_espacio:europa if biome -40 200 40 voltaje_espacio:llanuras_heladas run scoreboard players set #q prueba 1
execute in voltaje_espacio:europa if biome -40 200 40 voltaje_espacio:caos_europeo run scoreboard players set #q prueba 1
execute if score #q prueba matches 1 run say OK y encima, llanuras o hielo roto
execute unless score #q prueba matches 1 run say FALLO y encima, llanuras o hielo roto
scoreboard players set #a prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 111 32 -33 111 63 voltaje_espacio:cristal_base replace minecraft:water
scoreboard players operation #a prueba += #q prueba
execute if score #a prueba matches 900.. run say OK a la altura 111 todo es agua
execute unless score #a prueba matches 900.. run say FALLO a la altura 111 todo es agua
execute in voltaje_espacio:europa run fill -64 111 32 -33 111 63 minecraft:water replace voltaje_espacio:cristal_base
scoreboard players set #a prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 142 32 -33 142 63 voltaje_espacio:cristal_base replace #voltaje_espacio:hielo_europa
scoreboard players operation #a prueba += #q prueba
execute if score #a prueba matches 250.. run say OK y a la 142, hielo
execute unless score #a prueba matches 250.. run say FALLO y a la 142, hielo
execute in voltaje_espacio:europa run fill -64 142 32 -33 142 63 voltaje_espacio:hielo_europeo replace voltaje_espacio:cristal_base
scoreboard players set #b prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -64 -33 33 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -64 -33 59 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -64 -33 85 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -64 -33 111 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -32 -33 33 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -32 -33 59 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -32 -33 85 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -32 -33 111 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -64 -1 33 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -64 -1 59 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -64 -1 85 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -64 -1 111 -33 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -32 -1 33 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -32 -1 59 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -32 -1 85 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -32 -1 111 -1 minecraft:gravel replace voltaje_espacio:sedimento_abisal
scoreboard players operation #b prueba += #q prueba
execute if score #b prueba matches 400.. run say OK el fondo es de barro
execute unless score #b prueba matches 400.. run say FALLO el fondo es de barro
scoreboard players set #c prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -64 -33 33 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -64 -33 59 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -64 -33 85 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -64 -33 111 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -32 -33 33 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -32 -33 59 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -32 -33 85 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -32 -33 111 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -64 -1 33 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -64 -1 59 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -64 -1 85 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -64 -1 111 -33 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -32 -1 33 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -32 -1 59 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -32 -1 85 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -32 -1 111 -1 voltaje_espacio:roca_europea replace voltaje_espacio:mena_cristal_abisal
scoreboard players operation #c prueba += #q prueba
execute if score #c prueba matches 10.. run say OK y en la roca hay cristal abisal
execute unless score #c prueba matches 10.. run say FALLO y en la roca hay cristal abisal
scoreboard players set #v prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -64 -33 33 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -64 -33 59 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -64 -33 85 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -64 -33 111 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 8 -32 -33 33 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 34 -32 -33 59 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 60 -32 -33 85 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -64 86 -32 -33 111 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -64 -1 33 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -64 -1 59 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -64 -1 85 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -64 -1 111 -33 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 8 -32 -1 33 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 34 -32 -1 59 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 60 -32 -1 85 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -32 86 -32 -1 111 -1 minecraft:water replace #voltaje_espacio:vida_abisal
scoreboard players operation #v prueba += #q prueba
execute store result storage prueba:europa barro int 1 run scoreboard players get #b prueba
execute store result storage prueba:europa cristal int 1 run scoreboard players get #c prueba
execute store result storage prueba:europa vida int 1 run scoreboard players get #v prueba
function prueba:europa_decir with storage prueba:europa
execute in voltaje_espacio:europa run fill 0 250 0 31 250 15 voltaje_espacio:hielo_rojizo
execute in voltaje_espacio:europa run place feature voltaje_espacio:geiser 8 251 8
scoreboard players set #a prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 0 250 0 15 255 15 air replace voltaje_espacio:geiser
scoreboard players operation #a prueba += #q prueba
execute if score #a prueba matches 1.. run say OK los géiseres salen en las grietas
execute unless score #a prueba matches 1.. run say FALLO los géiseres salen en las grietas
execute in voltaje_espacio:europa run fill 0 251 0 31 255 15 air
execute in voltaje_espacio:europa run setblock 20 251 8 voltaje_espacio:geiser
execute in voltaje_espacio:europa run summon pig 20.5 252 8.5 {Tags:["luna","ecerdo"]}
execute in voltaje_espacio:europa run fill 19 252 8 19 253 8 glass
execute in voltaje_espacio:europa run fill 21 252 8 21 253 8 glass
execute in voltaje_espacio:europa run fill 20 252 7 20 253 7 glass
execute in voltaje_espacio:europa run fill 20 252 9 20 253 9 glass
execute in voltaje_espacio:europa run setblock 26 251 8 voltaje_espacio:fumarola
execute in voltaje_espacio:europa run setblock 26 252 8 voltaje_espacio:generador_hidrotermal
execute in voltaje_espacio:europa run fill 27 251 7 29 252 9 glass
execute in voltaje_espacio:europa run setblock 27 252 8 water
execute in voltaje_espacio:europa run fill 38 95 38 61 107 61 glass hollow
execute in voltaje_espacio:europa run fill 39 96 39 60 106 60 water
execute in voltaje_espacio:europa run summon voltaje_espacio:batiscafo 50 100 50 {Tags:["luna","ebat"],Energia:400000,Casco:80,Aire:300,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","epas"]}]}
execute in voltaje_espacio:europa run summon voltaje_espacio:batiscafo 44 103 50 {Tags:["luna","ebat2"],Energia:0,Casco:80,Aire:300,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","epas2"]}]}
execute in voltaje_espacio:europa run summon voltaje_espacio:medusa_europa 42 100 42 {Tags:["luna","emed"]}
execute in voltaje_espacio:europa run summon voltaje_espacio:rape_abisal 57 100 42 {Tags:["luna","erape"]}
execute in voltaje_espacio:europa run summon pig 46.5 100 57.5 {NoAI:1b,NoGravity:1b,Tags:["luna","ediana"]}
execute in voltaje_espacio:europa run summon voltaje_espacio:arpon 41.5 100.5 57.5 {Tags:["luna"],Motion:[1.4d,0d,0d]}
execute in voltaje_espacio:europa run place template voltaje_espacio:base_europa -60 200 0
execute in voltaje_espacio:europa if block -47 209 18 voltaje_espacio:generador_oxigeno run say OK la base de Europa tiene su generador
execute in voltaje_espacio:europa unless block -47 209 18 voltaje_espacio:generador_oxigeno run say FALLO la base de Europa tiene su generador
execute in voltaje_espacio:europa run data merge block -47 209 18 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_europeo",count:3}]}}
execute store success score #q prueba run execute in voltaje_espacio:europa run place structure voltaje_espacio:base_europa 8 100 8
execute if score #q prueba matches 1 run say OK se puede poner la base bajo el hielo
execute unless score #q prueba matches 1 run say FALLO se puede poner la base bajo el hielo
scoreboard players set #a prueba 0
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 90 -40 -9 121 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 122 -40 -9 153 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 154 -40 -9 185 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 186 -40 -9 217 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 90 -8 -9 121 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 122 -8 -9 153 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 154 -8 -9 185 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 186 -8 -9 217 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 90 24 -9 121 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 122 24 -9 153 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 154 24 -9 185 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -40 186 24 -9 217 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 90 -40 23 121 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 122 -40 23 153 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 154 -40 23 185 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 186 -40 23 217 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 90 -8 23 121 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 122 -8 23 153 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 154 -8 23 185 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 186 -8 23 217 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 90 24 23 121 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 122 24 23 153 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 154 24 23 185 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill -8 186 24 23 217 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 90 -40 55 121 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 122 -40 55 153 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 154 -40 55 185 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 186 -40 55 217 -9 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 90 -8 55 121 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 122 -8 55 153 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 154 -8 55 185 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 186 -8 55 217 23 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 90 24 55 121 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 122 24 55 153 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 154 24 55 185 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:europa run fill 24 186 24 55 217 55 light_blue_stained_glass replace ladder[waterlogged=false]
scoreboard players operation #a prueba += #q prueba
execute store result storage prueba:europa pozo int 1 run scoreboard players get #a prueba
function prueba:europa_pozo with storage prueba:europa
execute if score #a prueba matches 45.. run say OK su pozo baja entero y seco
execute unless score #a prueba matches 45.. run say FALLO su pozo baja entero y seco
execute store success score #q prueba run execute in voltaje_espacio:europa run locate structure voltaje_espacio:base_europa
execute if score #q prueba matches 1 run say OK cerca hay una base abandonada de Europa
execute unless score #q prueba matches 1 run say FALLO cerca hay una base abandonada de Europa
execute in voltaje_espacio:europa run fill -47 98 -47 -43 104 -43 water
execute in voltaje_espacio:europa run setblock -45 100 -45 voltaje_espacio:baliza_sonar
execute store result score #q prueba run execute in voltaje_espacio:europa run voltaje_espacio leviatan -45 100 -45
execute if score #q prueba matches 1 run say OK la baliza llama
execute unless score #q prueba matches 1 run say FALLO la baliza llama
schedule function prueba:europa_vigila 5t
schedule function prueba:europa_mirar 14s
schedule function prueba:europa_presa 11s
scoreboard players set #caza prueba 0
schedule function prueba:europa_caza 52s
schedule function prueba:europa_fin 58s

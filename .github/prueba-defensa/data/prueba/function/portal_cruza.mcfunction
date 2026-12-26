execute in overworld run data get block 555 -60 555 Fase
execute in overworld if data block 555 -60 555 {Fase:3} run say OK el portal se abre con redstone
execute in overworld unless data block 555 -60 555 {Fase:3} run say FALLO el portal se abre con redstone
execute in voltaje_espacio:luna if data block -40 230 -40 {Fase:3} if block -40 230 -40 voltaje_espacio:portal_estelar[activa=true] run say OK y el de la Luna también
execute in voltaje_espacio:luna unless data block -40 230 -40 {Fase:3} run say FALLO y el de la Luna también
execute in overworld store result score #q prueba run data get block 555 -60 555 Energia
execute if score #q prueba matches 1..3000000 run say OK lo paga el que llama
execute unless score #q prueba matches 1..3000000 run say FALLO lo paga el que llama
execute in overworld run summon villager 555.5 -58.5 556.3 {NoAI:1b,Tags:["luna","pviaja"]}
execute in overworld run summon minecart 555.5 -58.5 555.5 {Tags:["luna","pcarro"],Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","ppasa"]}]}
execute in overworld run tp @e[tag=pviaja] 555.5 -58.5 555.6
schedule function prueba:portal_mirar 1s

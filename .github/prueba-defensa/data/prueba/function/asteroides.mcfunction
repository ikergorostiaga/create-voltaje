# --- Voltaje: Espacio 0.7: el cinturón de asteroides, la nave minera y los drones rebeldes
execute in overworld run fill 361 -60 361 363 -60 363 voltaje:suelo_plataforma
execute in overworld run setblock 362 -60 362 voltaje:plataforma_lanzamiento
summon voltaje_espacio:cohete_marciano 362.5 -59 362.5 {Tags:["luna","cast"],Gasolina:30000,Destino:5,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","cast"]}]}
execute store result score #q prueba run execute in voltaje_espacio:asteroides run fill -12 95 -12 12 95 12 voltaje_espacio:cristal_base replace #voltaje_espacio:asteroide
execute if score #q prueba matches 300.. run say OK debajo del puesto minero hay un asteroide
execute unless score #q prueba matches 300.. run say FALLO debajo del puesto minero hay un asteroide
scoreboard players set #platino prueba 0
scoreboard players set #iridio prueba 0
scoreboard players set #roca prueba 0
execute in voltaje_espacio:asteroides positioned -64 0 -64 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -64 0 -32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -64 0 0 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -64 0 32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -32 0 -64 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -32 0 -32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -32 0 0 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned -32 0 32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 0 0 -64 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 0 0 -32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 0 0 0 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 0 0 32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 32 0 -64 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 32 0 -32 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 32 0 0 run function prueba:asteroides_contar
execute in voltaje_espacio:asteroides positioned 32 0 32 run function prueba:asteroides_contar
execute store result storage prueba:asteroides platino int 1 run scoreboard players get #platino prueba
execute store result storage prueba:asteroides iridio int 1 run scoreboard players get #iridio prueba
execute store result storage prueba:asteroides roca int 1 run scoreboard players get #roca prueba
function prueba:asteroides_decir with storage prueba:asteroides
execute if score #roca prueba matches 2000.. run say OK hay asteroides alrededor
execute unless score #roca prueba matches 2000.. run say FALLO hay asteroides alrededor
execute if score #platino prueba matches 1.. run say OK y llevan platino
execute unless score #platino prueba matches 1.. run say FALLO y llevan platino
execute store success score #q prueba run execute in voltaje_espacio:asteroides run locate structure voltaje_espacio:pecio_minero
execute if score #q prueba matches 1 run say OK cerca hay un carguero perdido
execute unless score #q prueba matches 1 run say FALLO cerca hay un carguero perdido
execute in voltaje_espacio:asteroides run fill 38 238 38 46 248 44 air
execute in voltaje_espacio:asteroides run fill 38 238 44 46 248 46 voltaje_espacio:hielo_cometa
execute in voltaje_espacio:asteroides run summon voltaje_espacio:nave_minera 42.5 242 34.5 {Tags:["luna","anave"],Rotation:[0f,0f],Energia:600000,Aire:600,Pica:1b,Passengers:[{id:"minecraft:villager",NoAI:1b,Rotation:[0f,0f],Tags:["luna","anave_piloto"]}]}
execute in voltaje_espacio:asteroides run fill -50 238 -50 -30 238 -30 voltaje_espacio:casco_estacion
execute in voltaje_espacio:asteroides run summon voltaje_espacio:dron_minero -40 242 -46 {Tags:["luna","adron"]}
execute in voltaje_espacio:asteroides run summon iron_golem -40 239 -36 {NoAI:1b,NoGravity:1b,Tags:["luna","apresa"]}
schedule function prueba:asteroides_sale 1s
schedule function prueba:asteroides_mirar 12s
schedule function prueba:asteroides_llega 42s

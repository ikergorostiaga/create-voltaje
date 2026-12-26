gamemode spectator @a
clear @a
effect clear @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:visor=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
gamemode survival @a
time set 3500
execute at @e[tag=algas] run fill ~-8 111 ~-8 ~8 118 ~8 water replace #voltaje_espacio:hielo_europa
execute at @e[tag=algas] run summon voltaje_espacio:batiscafo ~-12 ~9 ~-12 {Energia:800000,Aire:600,Tags:["bat"],Rotation:[-45f,0f]}
execute as @a run ride @s mount @e[tag=bat,limit=1]
execute at @e[tag=bat] run tp @a ~ ~ ~ -45 10
execute as @a run ride @s mount @e[tag=bat,limit=1]
execute at @e[tag=bat] run summon voltaje_espacio:medusa_europa ^3 ^1 ^9
execute at @e[tag=bat] run summon voltaje_espacio:rape_abisal ^-5 ^ ^16
say ESCENA 319
schedule function escena:e320 46s

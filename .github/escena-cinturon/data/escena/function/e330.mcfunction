item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
gamemode survival @a
execute in voltaje_espacio:asteroides run summon voltaje_espacio:nave_minera 34 106 0 {Energia:1200000,Aire:1200,Tags:["nave"],Rotation:[90f,0f]}
execute in voltaje_espacio:asteroides run tp @a 34 106 0 90 0
execute as @a run ride @s mount @e[tag=nave,limit=1]
say ESCENA 330
schedule function escena:e331 44s

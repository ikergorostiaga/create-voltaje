gamemode survival @a
clear @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
execute at @e[tag=m,limit=1] run tp @a ~0.5 ~ ~4 180 18
say ESCENA 136
schedule function escena:e137 14s

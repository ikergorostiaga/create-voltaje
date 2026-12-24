gamemode survival @a
clear @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
execute at @e[tag=s,limit=1] run tp @a ~-3 ~ ~3 -100 4
say ESCENA 160
schedule function escena:e161 18s

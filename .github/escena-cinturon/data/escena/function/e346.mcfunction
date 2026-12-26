item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
gamemode survival @a
execute at @e[tag=casa] run tp @a ~0.5 ~ ~-5 0 -4
say ESCENA 346
schedule function escena:e347a 26s

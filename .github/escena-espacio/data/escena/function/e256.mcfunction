tag @e remove sigo
gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
effect give @a fire_resistance 60 0 true
effect give @a resistance 60 4 true
execute in voltaje_espacio:orbita run tp @a 30 12 -30 40 75
say ESCENA 256
schedule function escena:e257 34s

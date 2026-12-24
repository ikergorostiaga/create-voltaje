gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
execute in voltaje_espacio:orbita run tp @a 0 127.4 -2.5 0 4
say ESCENA 251
schedule function escena:e252 16s

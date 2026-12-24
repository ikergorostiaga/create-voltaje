gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:propulsores=true,voltaje_espacio:oxigeno=640,voltaje:energia=300000]
execute at @e[tag=r,limit=1] positioned ~8 ~ ~3.4 positioned over motion_blocking run tp @a ~ ~ ~ 180 8
say ESCENA 175
schedule function escena:e176 22s

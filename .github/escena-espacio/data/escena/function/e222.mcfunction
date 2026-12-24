gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
execute as @a run ride @s mount @e[tag=grande,limit=1]
item replace entity @a hotbar.0 with voltaje_espacio:bandera
say ESCENA 222
schedule function escena:e223 84s

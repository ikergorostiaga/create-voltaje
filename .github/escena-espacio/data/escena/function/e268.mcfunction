effect clear @a
gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:blindado=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640,voltaje_espacio:blindado=true]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales[voltaje_espacio:blindado=true]
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales[voltaje_espacio:blindado=true]
item replace entity @a hotbar.0 with voltaje_espacio:espada_titanio
effect give @a resistance 90 2 true
effect give @a night_vision infinite 0 true
execute at @e[tag=capullo,limit=1] run tp @a ~8 ~1 ~8 facing entity @e[type=voltaje_espacio:reina_selenita,limit=1,sort=nearest]
execute at @e[tag=capullo,limit=1] run tag @e[type=voltaje_espacio:reina_selenita,sort=nearest,limit=1] add mala
function escena:mira
say ESCENA 268
schedule function escena:e269 30s

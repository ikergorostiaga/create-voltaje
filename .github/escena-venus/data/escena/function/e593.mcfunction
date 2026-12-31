ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales[voltaje_espacio:termico=true]
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales[voltaje_espacio:termico=true]
item replace entity @a hotbar.0 with voltaje_espacio:martillo_volcanico
item replace entity @a hotbar.1 with voltaje_espacio:capsula_frio 16
voltaje_espacio venus ir @a[limit=1] coloso 0 1 12
schedule function escena:e593a 3s

ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode creative @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales[voltaje_espacio:termico=true]
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales[voltaje_espacio:termico=true]
item replace entity @a hotbar.0 with voltaje_espacio:capsula_frio 8
voltaje_espacio venus ir @a[limit=1] sonda_perdida 16 1 16
schedule function escena:e589a 12s

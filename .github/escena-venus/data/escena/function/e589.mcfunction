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
voltaje_espacio venus ir @a[limit=1] ciudad 30 -100 30
execute as @a at @s run spreadplayers ~ ~ 0 8 under 160 false @s
execute at @a run summon voltaje_espacio:cangrejo_escoria ^ ^1 ^4 {Tags:["foto"],Piedra:1b,PersistenceRequired:1b}
execute at @a run summon voltaje_espacio:cangrejo_escoria ^2 ^1 ^4.5 {Tags:["foto"],Piedra:1b,PersistenceRequired:1b}
execute as @a at @s run tp @s ~ ~ ~ ~ 20
schedule function escena:e589a 4s

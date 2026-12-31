ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in overworld run tp @a 4 -60 4 facing 4 -60 20
item replace entity @a hotbar.0 with voltaje_planeta:broca_carbonado
item replace entity @a hotbar.1 with voltaje_planeta:roca_manto
item replace entity @a hotbar.2 with voltaje_planeta:capullo_cristal
item replace entity @a hotbar.3 with voltaje_planeta:tuneladora
schedule function escena:e644a 4s

ride @a[limit=1] dismount
execute in voltaje_espacio:venus run kill @e[tag=foto]
ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode creative @a
voltaje_espacio venus ir @a[limit=1] ciudad 0 0.1 -9
execute as @a at @s run tp @s ~ ~ ~ 0 0
execute at @a run setblock ^ ^ ^3 voltaje_espacio:condensador_nubes{Energia:200000}
execute at @a run setblock ^2 ^ ^4 voltaje_espacio:corazon_ciudad{Energia:900000}
execute as @a at @s run tp @s ~ ~ ~ 0 27
schedule function escena:e598a 5s

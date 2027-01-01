ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
time set 12700
tp @a 0.5 -60 0.5 0 0
execute as @a run voltaje_enjambre ser @s nuevo
gamerule voltajeEnjambreElegir true
schedule function escena:e755a 3s
